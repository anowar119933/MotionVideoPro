package com.example.media

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.AudioTrackInfo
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

    var loudnessReport: AudioMixProcessor.LoudnessReport? = null
        private set

    val cachedFile: File? get() = cachedAudioFile

    suspend fun loadAudio(uri: Uri): Result<AudioTrackInfo> = withContext(Dispatchers.IO) {
        runCatching {
            release()

            // Query display filename from SAF ContentResolver
            var displayName = "audio_track.mp3"
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) {
                            displayName = cursor.getString(idx) ?: displayName
                        }
                    }
                }

            val ext = displayName.substringAfterLast('.', "audio").take(6)
            val tempFile = File(context.cacheDir, "loaded_audio_ram.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: error("Unable to open selected audio file.")

            cachedAudioFile = tempFile

            // Read duration safely
            val retriever = MediaMetadataRetriever()
            var durationMs = 0L
            try {
                retriever.setDataSource(tempFile.absolutePath)
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
            } catch (_: Exception) {
                durationMs = 0L
            } finally {
                runCatching { retriever.release() }
            }

            // Prepare MediaPlayer from cache file
            val mp = MediaPlayer().apply {
                setDataSource(tempFile.absolutePath)
                prepare()
            }
            if (durationMs <= 0L) durationMs = mp.duration.toLong().coerceAtLeast(1000L)
            mediaPlayer = mp
            cachedDurationMs = durationMs

            // Attach LoudnessEnhancer so users can boost quiet recordings up to 300% live
            loudnessEnhancer = runCatching {
                LoudnessEnhancer(mp.audioSessionId)
            }.getOrNull()
            applyVoiceGainInternal(currentVoiceGain)

            // Extract real PCM waveform, 50ms speech envelope, and loudness report in one pass
            val analysis = analyzeAudioFile(tempFile, targetBars = 96)
            cachedWaveform = analysis.waveform
            cachedSpeechEnvelope = analysis.speechEnvelope
            loudnessReport = analysis.loudness

            AudioTrackInfo(
                uri = uri,
                fileName = displayName,
                durationMs = durationMs,
                waveform = analysis.waveform,
                loudnessDb = analysis.loudness.rmsDb,
                recommendedBoostGain = analysis.loudness.recommendedBoostGain,
                isQuiet = analysis.loudness.isQuiet
            )
        }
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
            val rawAmps = ArrayList<Float>(1024)
            val envRms = ArrayList<Float>(2048)

            // 50ms speech envelope bucket accumulation
            var bucketSumSq = 0.0
            var bucketCount = 0
            var samplesPer50Ms = ((sampleRate * 50) / 1000).coerceAtLeast(64)

            // Global loudness stats (active speech RMS & peak)
            var globalPeak = 0f
            var activeSumSq = 0.0
            var activeCount = 0

            val maxBuffers = 12_000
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
                                decoder.queueInputBuffer(inIdx, 0, size, extractor.sampleTime, 0)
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
                        outBuf.position(bufferInfo.offset)
                        outBuf.limit(bufferInfo.offset + bufferInfo.size)
                        outBuf.order(ByteOrder.LITTLE_ENDIAN)
                        var bufSum = 0f
                        var bufCount = 0
                        val strideBytes = (channels * 2 * 4).coerceAtLeast(2) // subsample every 4th frame for speed
                        val frameStep = 4
                        while (outBuf.remaining() >= 2) {
                            val sample = outBuf.short
                            val x = sample.toFloat() / 32768f
                            val ax = abs(x)
                            if (ax > globalPeak) globalPeak = ax
                            if (ax > 0.015f) {
                                activeSumSq += x.toDouble() * x.toDouble()
                                activeCount++
                            }
                            bucketSumSq += x.toDouble() * x.toDouble()
                            bucketCount += frameStep
                            if (bucketCount >= samplesPer50Ms) {
                                val sampleFrames = (bucketCount / frameStep).coerceAtLeast(1)
                                envRms.add(sqrt(bucketSumSq / sampleFrames).toFloat())
                                bucketSumSq = 0.0
                                bucketCount = 0
                            }
                            bufSum += ax
                            bufCount++
                            val skip = min(outBuf.remaining(), strideBytes - 2)
                            if (skip > 0) outBuf.position(outBuf.position() + skip)
                        }
                        if (bufCount > 0 && rawAmps.size < 2400) {
                            rawAmps.add(bufSum / bufCount)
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
                val sampleFrames = (bucketCount / 4).coerceAtLeast(1)
                envRms.add(sqrt(bucketSumSq / sampleFrames).toFloat())
            }

            val waveform = if (rawAmps.isEmpty()) {
                fallbackWaveform(targetBars)
            } else {
                val maxAmp = rawAmps.maxOrNull()?.coerceAtLeast(0.05f) ?: 1f
                for (i in 0 until targetBars) {
                    val start = (i * rawAmps.size) / targetBars
                    val end = (((i + 1) * rawAmps.size) / targetBars)
                        .coerceAtLeast(start + 1)
                        .coerceAtMost(rawAmps.size)
                    var bucketMax = 0f
                    for (j in start until end) {
                        if (rawAmps[j] > bucketMax) bucketMax = rawAmps[j]
                    }
                    peaks[i] = (bucketMax / maxAmp).coerceIn(0.14f, 1.0f)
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
            mp.seekTo(clamped.toInt())
        }
    }

    fun currentPositionMs(): Long = runCatching {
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
     * Detects quiet speech pauses / energy valleys in the loaded audio waveform
     * and returns N+1 monotonic boundary timestamps (ms) for aligning slides.
     */
    fun detectSlideBoundariesMs(slideCount: Int, fallbackTotalMs: Long): List<Long> {
        val count = slideCount.coerceAtLeast(1)
        val totalMs = if (cachedDurationMs > 500L) cachedDurationMs else fallbackTotalMs.coerceAtLeast(count * 2000L)
        if (count == 1) return listOf(0L, totalMs)
        val wf = cachedWaveform
        if (wf.size < count * 3 || cachedDurationMs <= 500L) {
            return List(count + 1) { i -> (i * totalMs) / count }
        }

        val boundaries = mutableListOf(0L)
        val minStepMs = (totalMs / (count * 2.1f)).toLong().coerceAtLeast(800L)

        for (i in 1 until count) {
            val targetMs = (i * totalMs) / count
            val searchHalfMs = (totalMs / (count * 2.4f)).toLong().coerceAtLeast(600L)
            val prevMs = boundaries.last()
            val winStartMs = (targetMs - searchHalfMs).coerceAtLeast(prevMs + minStepMs)
            val winEndMs = (targetMs + searchHalfMs).coerceAtMost(totalMs - (count - i) * minStepMs)

            if (winEndMs <= winStartMs) {
                boundaries.add(targetMs.coerceIn(prevMs + 500L, totalMs - 500L))
                continue
            }

            val startIdx = ((winStartMs.toFloat() / totalMs) * wf.size).toInt().coerceIn(0, wf.lastIndex)
            val endIdx = ((winEndMs.toFloat() / totalMs) * wf.size).toInt().coerceIn(startIdx, wf.lastIndex)

            // Pick deepest speech pause (minimum smoothed local energy) near the target time
            var bestIdx = (startIdx + endIdx) / 2
            var bestScore = Float.MAX_VALUE
            for (k in startIdx..endIdx) {
                val left = wf[(k - 1).coerceAtLeast(0)]
                val mid = wf[k]
                val right = wf[(k + 1).coerceAtMost(wf.lastIndex)]
                val smoothAmp = left * 0.25f + mid * 0.50f + right * 0.25f
                val distPenalty = abs(k - ((targetMs.toFloat() / totalMs) * wf.size)) / wf.size.toFloat() * 0.35f
                val score = smoothAmp + distPenalty
                if (score < bestScore) {
                    bestScore = score
                    bestIdx = k
                }
            }
            val chosenMs = ((bestIdx.toFloat() / wf.size) * totalMs).toLong()
                .coerceIn(prevMs + 500L, totalMs - (count - i) * 500L)
            boundaries.add(chosenMs)
        }
        boundaries.add(totalMs)
        return boundaries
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
    }
}
