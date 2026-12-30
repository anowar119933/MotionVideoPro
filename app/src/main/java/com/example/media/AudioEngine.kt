package com.example.media

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.example.data.AudioTrackInfo
import com.example.phpstudio.PhpStudioSyncHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

class AudioEngine(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var cachedAudioFile: File? = null
    private var cachedWaveform: FloatArray = FloatArray(0)
    private var cachedSpeechEnvelope: FloatArray = FloatArray(0)
    private var cachedDurationMs: Long = 0L
    private var currentVoiceGain: Float = 1.0f
    @Volatile private var pendingSeekMs: Long = -1L
    @Volatile private var pendingSeekSetAtMs: Long = 0L

    var loudnessReport: AudioMixProcessor.LoudnessReport? = null
        private set

    val cachedFile: File? get() = cachedAudioFile

    private val persistentAudioDir: File
        get() = File(context.applicationContext.filesDir, "persisted_audio").apply { if (!exists()) mkdirs() }

    suspend fun loadAudio(uri: Uri): Result<AudioTrackInfo> = withContext(Dispatchers.IO) {
        runCatching {
            release()

            // Try to persist SAF read permission so original URI stays valid across restarts
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

            // Query display filename & size from SAF ContentResolver
            var displayName = "audio_track.mp3"
            var fileSizeBytes = 0L
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0) {
                        displayName = cursor.getString(nameIdx) ?: displayName
                    }
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        fileSizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }

            val validation = PhpStudioSyncHelper.validateAudioFile(displayName, fileSizeBytes)
            require(validation.isValid) { validation.errorMessage }

            val ext = displayName.substringAfterLast('.', "mp3").lowercase()
                .filter { it.isLetterOrDigit() }.take(6).ifBlank { "mp3" }
            // Clear previous persisted copy so filesDir never accumulates old audio files
            persistentAudioDir.listFiles()?.forEach { runCatching { it.delete() } }
            val localFile = File(persistentAudioDir, "active_audio.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                var totalBytes = 0L
                val buf = ByteArray(16 * 1024)
                localFile.outputStream().use { output ->
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > PhpStudioSyncHelper.MAX_AUDIO_BYTES) {
                            output.close()
                            runCatching { localFile.delete() }
                            error("Audio file exceeds the 25MB maximum limit (mp3, wav, ogg, m4a).")
                        }
                        output.write(buf, 0, read)
                    }
                }
            } ?: error("Unable to open selected audio file.")

            prepareFromLocalFile(localFile, displayName, uri)
        }
    }

    /**
     * Reloads a previously persisted audio file from app storage (restart or project open).
     */
    suspend fun loadAudioFromFile(file: File, displayName: String, originalUri: Uri? = null): Result<AudioTrackInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(file.exists() && file.length() > 0L) { "Audio file not found." }
                release()
                val ext = displayName.substringAfterLast('.', file.extension.ifBlank { "mp3" })
                    .lowercase().filter { it.isLetterOrDigit() }.take(6).ifBlank { "mp3" }
                val dest = File(persistentAudioDir, "active_audio.$ext")
                val targetFile = if (file.absolutePath == dest.absolutePath) {
                    file
                } else {
                    persistentAudioDir.listFiles()?.forEach {
                        if (it.absolutePath != dest.absolutePath) runCatching { it.delete() }
                    }
                    file.copyTo(dest, overwrite = true)
                    dest
                }
                prepareFromLocalFile(targetFile, displayName, originalUri ?: Uri.fromFile(targetFile))
            }
        }

    private fun prepareFromLocalFile(localFile: File, displayName: String, displayUri: Uri): AudioTrackInfo {
        cachedAudioFile = localFile

        // Read duration safely
        val retriever = MediaMetadataRetriever()
        var durationMs = 0L
        try {
            retriever.setDataSource(localFile.absolutePath)
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
        } catch (_: Exception) {
            durationMs = 0L
        } finally {
            runCatching { retriever.release() }
        }

        // Prepare MediaPlayer from persistent local file with exact seek completion tracking
        val mp = MediaPlayer().apply {
            setDataSource(localFile.absolutePath)
            setOnSeekCompleteListener {
                pendingSeekMs = -1L
            }
            prepare()
        }
        if (durationMs <= 0L) durationMs = mp.duration.toLong().coerceAtLeast(1000L)
        mediaPlayer = mp
        cachedDurationMs = durationMs
        pendingSeekMs = -1L

        // Attach LoudnessEnhancer so users can boost quiet recordings up to 300% live
        loudnessEnhancer = runCatching {
            LoudnessEnhancer(mp.audioSessionId)
        }.getOrNull()
        applyVoiceGainInternal(currentVoiceGain)

        // Extract real PCM waveform, 50ms speech envelope, and loudness report in one pass
        val analysis = analyzeAudioFile(localFile, targetBars = 192)
        cachedWaveform = analysis.waveform
        cachedSpeechEnvelope = analysis.speechEnvelope
        loudnessReport = analysis.loudness

        return AudioTrackInfo(
            uri = displayUri,
            fileName = displayName,
            durationMs = durationMs,
            waveform = analysis.waveform,
            loudnessDb = analysis.loudness.rmsDb,
            recommendedBoostGain = analysis.loudness.recommendedBoostGain,
            isQuiet = analysis.loudness.isQuiet
        )
    }

    private data class AudioAnalysisResult(
        val waveform: FloatArray,
        val speechEnvelope: FloatArray,
        val loudness: AudioMixProcessor.LoudnessReport
    )

    private fun analyzeAudioFile(file: File, targetBars: Int): AudioAnalysisResult {
        val peaks = FloatArray(targetBars)
        var extractor: MediaExtractor? = null
        var decoder: MediaCodec? = null
        try {
            extractor = MediaExtractor().apply { setDataSource(file.absolutePath) }
            var audioTrackIndex = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    format = f
                    break
                }
            }
            if (audioTrackIndex < 0 || format == null) {
                return AudioAnalysisResult(
                    waveform = fallbackWaveform(targetBars),
                    speechEnvelope = FloatArray(0),
                    loudness = AudioMixProcessor.LoudnessReport(0f, 0f, -60f, 1.0f, false)
                )
            }
            extractor.selectTrack(audioTrackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return AudioAnalysisResult(
                waveform = fallbackWaveform(targetBars),
                speechEnvelope = FloatArray(0),
                loudness = AudioMixProcessor.LoudnessReport(0f, 0f, -60f, 1.0f, false)
            )
            var sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
            var channels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
            } else 1

            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(format, null, null, 0)
            decoder.start()

            val bufferInfo = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            val envRms = ArrayList<Float>(4096)

            // 50ms speech envelope bucket accumulation
            var bucketSumSq = 0.0
            var bucketCount = 0
            var samplesPer50Ms = ((sampleRate * 50) / 1000).coerceAtLeast(64)

            // Global loudness stats (active speech RMS & peak)
            var globalPeak = 0f
            var activeSumSq = 0.0
            var activeCount = 0

            val maxBuffers = 200_000
            var frameCounter = 0

            while (!outputDone && frameCounter < maxBuffers) {
                if (!inputDone) {
                    val inIdx = decoder.dequeueInputBuffer(5000)
                    if (inIdx >= 0) {
                        val inBuf = decoder.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val size = extractor.readSampleData(inBuf, 0)
                            if (size < 0) {
                                decoder.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                decoder.queueInputBuffer(inIdx, 0, size, extractor.sampleTime.coerceAtLeast(0L), 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                val outIdx = decoder.dequeueOutputBuffer(bufferInfo, 5000)
                if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    val of = decoder.outputFormat
                    if (of.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                        sampleRate = of.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
                        samplesPer50Ms = ((sampleRate * 50) / 1000).coerceAtLeast(64)
                    }
                    if (of.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                        channels = of.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
                    }
                } else if (outIdx >= 0) {
                    val outBuf = decoder.getOutputBuffer(outIdx)
                    if (outBuf != null && bufferInfo.size > 0) {
                        val safeLimit = (bufferInfo.offset + bufferInfo.size).coerceAtMost(outBuf.capacity())
                        outBuf.position(bufferInfo.offset)
                        outBuf.limit(safeLimit)
                        outBuf.order(ByteOrder.LITTLE_ENDIAN)
                        val bytesPerFrame = (channels * 2).coerceAtLeast(2)
                        val frameStep = 4
                        val strideBytes = bytesPerFrame * frameStep
                        val startPos = outBuf.position()
                        var pos = startPos
                        while (pos + 2 <= safeLimit) {
                            val sample = outBuf.getShort(pos)
                            val x = sample.toFloat() / 32768f
                            val ax = abs(x)
                            if (ax > globalPeak) globalPeak = ax
                            if (ax > 0.015f) {
                                activeSumSq += x.toDouble() * x.toDouble()
                                activeCount++
                            }
                            bucketSumSq += x.toDouble() * x.toDouble()
                            val nextPos = pos + strideBytes
                            val advancedFrames = ((min(nextPos, safeLimit) - pos) / bytesPerFrame).coerceAtLeast(1)
                            bucketCount += advancedFrames
                            if (bucketCount >= samplesPer50Ms) {
                                val sampleFrames = ((bucketCount + frameStep - 1) / frameStep).coerceAtLeast(1)
                                envRms.add(sqrt(bucketSumSq / sampleFrames).toFloat())
                                bucketSumSq = 0.0
                                bucketCount = 0
                            }
                            pos = nextPos
                        }
                    }
                    frameCounter++
                    decoder.releaseOutputBuffer(outIdx, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        outputDone = true
                    }
                } else if (outIdx == MediaCodec.INFO_TRY_AGAIN_LATER && inputDone) {
                    break
                }
            }

            if (bucketCount > 0) {
                val sampleFrames = ((bucketCount + 3) / 4).coerceAtLeast(1)
                envRms.add(sqrt(bucketSumSq / sampleFrames).toFloat())
            }

            // Build waveform from FULL-LENGTH 50ms envRms so even 30+ minute tracks stay 100% accurate!
            val waveform = if (envRms.isEmpty()) {
                fallbackWaveform(targetBars)
            } else {
                val maxEnvRaw = envRms.maxOrNull()?.coerceAtLeast(0.05f) ?: 1f
                for (i in 0 until targetBars) {
                    val start = (i * envRms.size) / targetBars
                    val end = (((i + 1) * envRms.size) / targetBars)
                        .coerceAtLeast(start + 1)
                        .coerceAtMost(envRms.size)
                    var bucketMax = 0f
                    for (j in start until end) {
                        if (envRms[j] > bucketMax) bucketMax = envRms[j]
                    }
                    peaks[i] = (bucketMax / maxEnvRaw).coerceIn(0.14f, 1.0f)
                }
                peaks
            }

            val maxEnv = envRms.maxOrNull()?.coerceAtLeast(0.02f) ?: 1f
            val speechEnvelope = FloatArray(envRms.size) { i ->
                (envRms[i] / maxEnv).coerceIn(0f, 1f)
            }

            val activeRms = if (activeCount > 0) sqrt(activeSumSq / activeCount).toFloat() else 0.001f
            val rmsDb = (20.0 * log10(activeRms.coerceAtLeast(0.0001f).toDouble())).toFloat()
            val rawBoost = if (activeRms > 0.008f) 0.19f / activeRms else 1.0f
            val recommended = rawBoost.coerceIn(1.0f, 3.0f)
            val loudness = AudioMixProcessor.LoudnessReport(
                peakLinear = globalPeak,
                rmsLinear = activeRms,
                rmsDb = rmsDb,
                recommendedBoostGain = recommended,
                isQuiet = rmsDb < -18.5f
            )

            return AudioAnalysisResult(waveform, speechEnvelope, loudness)
        } catch (_: Exception) {
            return AudioAnalysisResult(
                waveform = fallbackWaveform(targetBars),
                speechEnvelope = FloatArray(0),
                loudness = AudioMixProcessor.LoudnessReport(0f, 0f, -60f, 1.0f, false)
            )
        } finally {
            runCatching { decoder?.stop() }
            runCatching { decoder?.release() }
            runCatching { extractor?.release() }
        }
    }

    private fun fallbackWaveform(count: Int): FloatArray = FloatArray(count) { i ->
        val p = i.toFloat() / count
        (0.32f + 0.45f * abs(sin(p * 19f)) + 0.18f * abs(sin(p * 7f))).coerceIn(0.18f, 0.95f)
    }

    fun play() {
        runCatching {
            val mp = mediaPlayer ?: return
            if (!mp.isPlaying) mp.start()
        }
    }

    fun pause() {
        runCatching {
            val mp = mediaPlayer ?: return
            if (mp.isPlaying) mp.pause()
        }
    }

    fun seekTo(ms: Long) {
        runCatching {
            val mp = mediaPlayer ?: return
            val clamped = ms.coerceIn(0L, cachedDurationMs.coerceAtLeast(0L))
            pendingSeekMs = clamped
            pendingSeekSetAtMs = android.os.SystemClock.elapsedRealtime()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mp.seekTo(clamped, MediaPlayer.SEEK_CLOSEST)
            } else {
                mp.seekTo(clamped.toInt())
            }
        }
    }

    fun currentPositionMs(): Long = runCatching {
        val pending = pendingSeekMs
        if (pending >= 0L) {
            val age = android.os.SystemClock.elapsedRealtime() - pendingSeekSetAtMs
            // Avoid returning stale pre-seek frame position while async MediaPlayer seek settles
            if (age < 450L) return@runCatching pending
            pendingSeekMs = -1L
        }
        mediaPlayer?.currentPosition?.toLong() ?: 0L
    }.getOrDefault(0L)

    fun isPlaying(): Boolean = runCatching {
        mediaPlayer?.isPlaying == true
    }.getOrDefault(false)

    fun setVoiceGain(gain: Float) {
        currentVoiceGain = gain.coerceIn(0f, 3.0f)
        applyVoiceGainInternal(currentVoiceGain)
    }

    private fun applyVoiceGainInternal(gain: Float) {
        val mp = mediaPlayer ?: return
        val g = gain.coerceIn(0f, 3.0f)
        runCatching {
            if (g <= 1.0f) {
                mp.setVolume(g, g)
                loudnessEnhancer?.apply {
                    setTargetGain(0)
                    enabled = false
                }
            } else {
                mp.setVolume(1.0f, 1.0f)
                // Convert linear boost > 1.0 into millibels (mB): 20 * log10(g) * 100
                val mb = (20.0 * log10(g.toDouble()) * 100.0).toInt().coerceIn(0, 1100)
                loudnessEnhancer?.apply {
                    setTargetGain(mb)
                    enabled = true
                }
            }
        }
    }

    /**
     * Fine-grained 50ms speech energy [0f..1f] at playback timestamp for smooth
     * real-time BGM auto-ducking (swells louder on pauses, ducks softly during speech).
     */
    fun speechActivityAt(positionMs: Long): Float {
        if (cachedSpeechEnvelope.isNotEmpty() && cachedDurationMs > 0L) {
            val idx = (positionMs / 50L).toInt().coerceIn(0, cachedSpeechEnvelope.lastIndex)
            return cachedSpeechEnvelope[idx]
        }
        return amplitudeAt(positionMs)
    }

    fun amplitudeAt(positionMs: Long): Float {
        if (cachedWaveform.isEmpty() || cachedDurationMs <= 0L) {
            val t = positionMs / 1000f
            return (0.4f + 0.45f * abs(sin(t * 4.5f))).coerceIn(0.18f, 0.95f)
        }
        val ratio = (positionMs.toFloat() / cachedDurationMs.toFloat()).coerceIn(0f, 0.999f)
        val idx = (ratio * cachedWaveform.size).toInt().coerceIn(0, cachedWaveform.lastIndex)
        return cachedWaveform[idx]
    }

    /**
     * Detects quiet speech pauses / energy valleys in the FULL-LENGTH 50ms speech envelope
     * and returns N+1 monotonic boundary timestamps (ms) for aligning slides evenly.
     */
    fun detectSlideBoundariesMs(slideCount: Int, fallbackTotalMs: Long): List<Long> {
        val count = slideCount.coerceAtLeast(1)
        return detectWeightedSlideBoundariesMs(List(count) { 1.0 }, fallbackTotalMs)
    }

    /**
     * Long-script precision audio-visual aligner:
     * 1. Places each slide's target end proportionally by its spoken weight
     *    (word/character count + Bengali/English punctuation pause bonus).
     * 2. Snaps every interior boundary to the deepest natural speech pause
     *    in the FULL-LENGTH 50ms `cachedSpeechEnvelope` within a smart window,
     *    preventing cumulative drift even on 10–30+ minute scripts!
     */
    fun detectWeightedSlideBoundariesMs(slideWeights: List<Double>, fallbackTotalMs: Long): List<Long> {
        val count = slideWeights.size.coerceAtLeast(1)
        val totalMs = if (cachedDurationMs > 500L) cachedDurationMs else fallbackTotalMs.coerceAtLeast(count * 1500L)
        if (count == 1) return listOf(0L, totalMs)

        val safeWeights = slideWeights.map { it.coerceAtLeast(4.0) }
        val totalWeight = safeWeights.sum().coerceAtLeast(1.0)
        val cumWeights = DoubleArray(count + 1)
        for (i in 0 until count) {
            cumWeights[i + 1] = cumWeights[i] + safeWeights[i]
        }

        // Prefer high-resolution 50ms speech envelope; fall back to waveform bars if unavailable
        val env = when {
            cachedSpeechEnvelope.size >= count * 2 -> cachedSpeechEnvelope
            cachedWaveform.size >= count * 2 -> cachedWaveform
            else -> FloatArray(0)
        }
        val minStepMs = minOf(600L, (totalMs / (count * 2.2f)).toLong().coerceAtLeast(350L))

        val boundaries = mutableListOf(0L)
        var cursorTargetMs = 0L

        for (i in 1 until count) {
            val targetMs = ((cumWeights[i] / totalWeight) * totalMs).toLong()
            val expectedSegMs = (targetMs - cursorTargetMs).coerceAtLeast(minStepMs)
            cursorTargetMs = targetMs
            val prevMs = boundaries.last()

            if (env.isEmpty() || cachedDurationMs <= 500L) {
                val maxAllowed = (totalMs - (count - i) * minStepMs).coerceAtLeast(prevMs + minStepMs)
                boundaries.add(targetMs.coerceIn(prevMs + minStepMs, maxAllowed))
                continue
            }

            // Search locally around the text-weighted target (±28% of segment length, clamped 450ms..2200ms)
            // so cuts land cleanly inside natural speaker pauses without drifting away from spoken words!
            val searchHalfMs = (expectedSegMs * 0.28f).toLong().coerceIn(450L, 2200L)
            val winStartMs = (targetMs - searchHalfMs).coerceAtLeast(prevMs + minStepMs)
            val winEndMs = (targetMs + searchHalfMs).coerceAtMost(totalMs - (count - i) * minStepMs)

            if (winEndMs <= winStartMs) {
                val maxAllowed = (totalMs - (count - i) * minStepMs).coerceAtLeast(prevMs + minStepMs)
                boundaries.add(targetMs.coerceIn(prevMs + minStepMs, maxAllowed))
                continue
            }

            val startIdx = ((winStartMs.toDouble() / totalMs.toDouble()) * env.size).toInt().coerceIn(0, env.lastIndex)
            val endIdx = ((winEndMs.toDouble() / totalMs.toDouble()) * env.size).toInt().coerceIn(startIdx, env.lastIndex)
            val targetIdx = ((targetMs.toDouble() / totalMs.toDouble()) * env.size).toFloat()
            val windowSpan = (endIdx - startIdx).coerceAtLeast(1).toFloat()

            var bestIdx = ((startIdx + endIdx) / 2).coerceIn(0, env.lastIndex)
            var bestScore = Float.MAX_VALUE
            for (k in startIdx..endIdx) {
                val left = env[(k - 1).coerceAtLeast(0)]
                val mid = env[k]
                val right = env[(k + 1).coerceAtMost(env.lastIndex)]
                // 3-tap smoothed energy favors real breaths/pauses over single-frame glitches
                val smoothAmp = left * 0.25f + mid * 0.50f + right * 0.25f
                val distNorm = abs(k - targetIdx) / windowSpan
                val score = smoothAmp + distNorm * 0.24f
                if (score < bestScore) {
                    bestScore = score
                    bestIdx = k
                }
            }
            val chosenMs = ((bestIdx.toDouble() / env.size.toDouble()) * totalMs).toLong()
                .coerceIn(prevMs + minStepMs, (totalMs - (count - i) * minStepMs).coerceAtLeast(prevMs + minStepMs))
            boundaries.add(chosenMs)
        }
        boundaries.add(totalMs)
        return boundaries
    }

    fun getSpeechEnvelope(): FloatArray = cachedSpeechEnvelope

    fun getDurationMs(): Long = cachedDurationMs

    /**
     * Detects natural speech pauses/silences from the real 50ms PCM energy envelope
     * and returns proposed split timestamps (in ms) spaced by at least [minSegmentMs].
     */
    fun detectSilenceSplitsMs(
        minSilenceMs: Long = 450L,
        energyThreshold: Float = 0.14f,
        minSegmentMs: Long = 1800L
    ): List<Long> {
        val env = cachedSpeechEnvelope
        val totalMs = cachedDurationMs
        if (env.isEmpty() || totalMs < minSegmentMs * 2L) return emptyList()

        val frameMs = 50L
        val minQuietFrames = (minSilenceMs / frameMs).toInt().coerceAtLeast(3)
        val proposals = mutableListOf<Long>()
        var quietStart = -1
        var lastSplitMs = 0L

        for (i in env.indices) {
            val left = env[(i - 1).coerceAtLeast(0)]
            val right = env[(i + 1).coerceAtMost(env.lastIndex)]
            val smoothed = left * 0.25f + env[i] * 0.50f + right * 0.25f
            if (smoothed <= energyThreshold) {
                if (quietStart < 0) quietStart = i
            } else {
                if (quietStart >= 0) {
                    val runLen = i - quietStart
                    if (runLen >= minQuietFrames) {
                        val midFrame = (quietStart + i) / 2
                        val splitMs = ((midFrame.toDouble() / env.size.toDouble()) * totalMs).toLong()
                        if (splitMs - lastSplitMs >= minSegmentMs && totalMs - splitMs >= minSegmentMs) {
                            proposals.add(splitMs)
                            lastSplitMs = splitMs
                        }
                    }
                    quietStart = -1
                }
            }
        }
        return proposals
    }

    fun detectedSpeechPausesMs(): List<Long> {
        return PhpStudioSyncHelper.detectSpeechPauses(
            envelope = cachedSpeechEnvelope.toList(),
            totalDurationMs = cachedDurationMs
        )
    }

    fun release() {
        runCatching {
            loudnessEnhancer?.enabled = false
            loudnessEnhancer?.release()
        }
        loudnessEnhancer = null
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
        cachedAudioFile = null
        cachedWaveform = FloatArray(0)
        cachedSpeechEnvelope = FloatArray(0)
        loudnessReport = null
        cachedDurationMs = 0L
        pendingSeekMs = -1L
    }

    fun clearPersistedAudioFiles() {
        runCatching {
            persistentAudioDir.listFiles()?.forEach { it.delete() }
        }
    }
}
