package com.example.media

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.AudioTrackInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

class AudioEngine(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var cachedAudioFile: File? = null
    private var cachedWaveform: FloatArray = FloatArray(0)
    private var cachedDurationMs: Long = 0L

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

            // Extract real PCM waveform samples
            val waveform = extractWaveformSamples(tempFile, targetBars = 96)
            cachedWaveform = waveform

            AudioTrackInfo(
                uri = uri,
                fileName = displayName,
                durationMs = durationMs,
                waveform = waveform
            )
        }
    }

    private fun extractWaveformSamples(file: File, targetBars: Int): FloatArray {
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
            if (audioTrackIndex < 0 || format == null) return fallbackWaveform(targetBars)
            extractor.selectTrack(audioTrackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return fallbackWaveform(targetBars)

            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(format, null, null, 0)
            decoder.start()

            val bufferInfo = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            val rawAmps = ArrayList<Float>(512)
            var frameCounter = 0

            // Sample up to ~2000 decoded buffers for fast RAM extraction
            while (!outputDone && rawAmps.size < 1600) {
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
                if (outIdx >= 0) {
                    val outBuf = decoder.getOutputBuffer(outIdx)
                    if (outBuf != null && bufferInfo.size > 0 && frameCounter % 2 == 0) {
                        outBuf.position(bufferInfo.offset)
                        outBuf.limit(bufferInfo.offset + bufferInfo.size)
                        outBuf.order(ByteOrder.LITTLE_ENDIAN)
                        var sum = 0f
                        var count = 0
                        while (outBuf.remaining() >= 2 && count < 64) {
                            val sample = outBuf.short
                            sum += abs(sample.toFloat()) / 32768f
                            count++
                            val skip = min(outBuf.remaining(), 16)
                            if (skip > 0) outBuf.position(outBuf.position() + skip)
                        }
                        if (count > 0) rawAmps.add(sum / count)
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

            if (rawAmps.isEmpty()) return fallbackWaveform(targetBars)
            val maxAmp = rawAmps.maxOrNull()?.coerceAtLeast(0.05f) ?: 1f
            for (i in 0 until targetBars) {
                val start = (i * rawAmps.size) / targetBars
                val end = (((i + 1) * rawAmps.size) / targetBars).coerceAtLeast(start + 1).coerceAtMost(rawAmps.size)
                var bucketMax = 0f
                for (j in start until end) {
                    if (rawAmps[j] > bucketMax) bucketMax = rawAmps[j]
                }
                peaks[i] = (bucketMax / maxAmp).coerceIn(0.14f, 1.0f)
            }
            return peaks
        } catch (_: Exception) {
            return fallbackWaveform(targetBars)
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
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
        cachedAudioFile = null
        cachedWaveform = FloatArray(0)
        cachedDurationMs = 0L
    }
}
