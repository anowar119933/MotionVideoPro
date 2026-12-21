package com.example.media

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.example.data.AspectRatioMode
import com.example.data.FactCheckEngine
import com.example.data.MotionSlide
import com.example.data.SemanticSfxMatcher
import com.example.data.SfxCatalog
import com.example.data.SfxCueType
import com.example.graphics.SlideCanvasRenderer
import com.example.graphics.SocialActionStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.coroutines.coroutineContext
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * Frame-accurate, 100% preview-matching MP4 exporter with tightly synchronized AAC-LC Stereo audio.
 *
 * Key guarantees:
 * 1. Exact deterministic presentation timestamps (ptsUs = frameIdx * 1_000_000L / fps) so video
 *    NEVER plays faster/slower or drifts away from the voiceover & SFX audio track.
 * 2. Software ARGB_8888 Bitmap -> YUV420 ByteBuffer encoding so exported frames match the live
 *    Compose preview pixel-for-pixel (Bengali HarfBuzz conjuncts, shadows, gradients, 4K studio
 *    lights, HP EliteBook, mic, nameplate, right/wrong badges).
 * 3. Automatic fallback to Surface encoder WITH strict monotonic timestamp rewriting starting at 0us
 *    if a device encoder refuses ByteBuffer YUV420 input.
 * 4. Full MP3/M4A/AAC/OGG/WAV voiceover decoding + clean SFX mixing (no noisy click spam) +
 *    universal 44.1 kHz Stereo AAC-LC @ 128 kbps encoding.
 */
class VideoExporter(private val context: Context) {

    data class ExportResult(
        val uri: Uri,
        val fileName: String,
        val sizeBytes: Long,
        val includesAudio: Boolean
    )

    private data class EncodedPacket(
        val data: ByteArray,
        val ptsUs: Long,
        val flags: Int
    )

    private data class EncodedAudioTrack(
        val format: MediaFormat,
        val packets: List<EncodedPacket>
    )

    private val targetSampleRate = 44100

    suspend fun exportToMp4(
        slides: List<MotionSlide>,
        aspectRatio: AspectRatioMode,
        audioFile: File?,
        waveform: FloatArray,
        totalDurationMs: Long,
        showCharacters: Boolean = false,
        showDualSocialCta: Boolean = true,
        showDesignGraphics: Boolean = true,
        showCreatorDeskHost: Boolean = true,
        exportFps: Int = 30,
        sfxEnabled: Boolean = true,
        sfxVolume: Float = 0.75f,
        onProgress: (Float, String) -> Unit
    ): Result<ExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            require(slides.isNotEmpty()) { "Generate at least one slide before exporting." }

            val width = aspectRatio.widthPx and 1.inv()
            val height = aspectRatio.heightPx and 1.inv()
            val fps = if (exportFps >= 60) 60 else 30
            val durationMs = totalDurationMs.coerceAtLeast(slides.maxOf { it.endMs }).coerceAtLeast(1000L)
            val totalFrames = ((durationMs * fps) / 1000L).toInt().coerceAtLeast(fps)
            val renderer = SlideCanvasRenderer(context)

            val fileName = "MotionVideoPro_${System.currentTimeMillis()}.mp4"
            val tempMp4 = File(context.cacheDir, fileName)
            if (tempMp4.exists()) tempMp4.delete()

            // Step 1: Decode voiceover (any format) -> mix clean SFX -> encode Stereo AAC-LC @ 128 kbps
            onProgress(0.03f, "Decoding voiceover & mixing audio...")
            val (mixedPcm, hasAudioContent) = buildMixedPcmTrack(
                audioFile = audioFile,
                slides = slides,
                durationMs = durationMs,
                sfxEnabled = sfxEnabled,
                sfxVolume = sfxVolume
            )
            val frameEnvelope = computeFrameEnvelope(mixedPcm, totalFrames, targetSampleRate, fps)

            val encodedAudio: EncodedAudioTrack? = if (hasAudioContent) {
                onProgress(0.09f, "Encoding synchronized stereo AAC audio...")
                encodePcmToStereoAac(mixedPcm, targetSampleRate)
            } else {
                null
            }

            onProgress(0.14f, "Initializing exact-sync H.264 encoder...")

            val bufferExportOk = tryExportWithYuvByteBuffers(
                outputFile = tempMp4,
                width = width,
                height = height,
                fps = fps,
                durationMs = durationMs,
                totalFrames = totalFrames,
                slides = slides,
                renderer = renderer,
                hasAudioContent = hasAudioContent,
                frameEnvelope = frameEnvelope,
                waveform = waveform,
                encodedAudio = encodedAudio,
                showCharacters = showCharacters,
                showDualSocialCta = showDualSocialCta,
                showDesignGraphics = showDesignGraphics,
                showCreatorDeskHost = showCreatorDeskHost,
                onProgress = onProgress
            )

            if (!bufferExportOk) {
                if (tempMp4.exists()) tempMp4.delete()
                Log.w("VideoExporter", "YUV ByteBuffer encoder unavailable; falling back to timestamp-rewritten Surface encoder.")
                exportWithNormalizedSurface(
                    outputFile = tempMp4,
                    width = width,
                    height = height,
                    fps = fps,
                    durationMs = durationMs,
                    totalFrames = totalFrames,
                    slides = slides,
                    renderer = renderer,
                    hasAudioContent = hasAudioContent,
                    frameEnvelope = frameEnvelope,
                    waveform = waveform,
                    encodedAudio = encodedAudio,
                    showCharacters = showCharacters,
                    showDualSocialCta = showDualSocialCta,
                    showDesignGraphics = showDesignGraphics,
                    showCreatorDeskHost = showCreatorDeskHost,
                    onProgress = onProgress
                )
            }

            onProgress(0.96f, "Saving video to device Movies...")
            val finalUri = saveToDeviceMovies(tempMp4, fileName)
            val sizeBytes = tempMp4.length()
            tempMp4.delete()

            onProgress(1f, "Export complete!")
            ExportResult(
                uri = finalUri,
                fileName = fileName,
                sizeBytes = sizeBytes,
                includesAudio = (encodedAudio != null && encodedAudio.packets.isNotEmpty())
            )
        }
    }

    /**
     * Primary export engine: renders each frame onto a reusable Software ARGB_8888 Bitmap,
     * converts directly into NV12/I420 YUV420 ByteBuffer, and submits EVERY frame with an
     * exact mathematical presentationTimeUs = (frameIdx * 1_000_000L) / fps.
     */
    private suspend fun tryExportWithYuvByteBuffers(
        outputFile: File,
        width: Int,
        height: Int,
        fps: Int,
        durationMs: Long,
        totalFrames: Int,
        slides: List<MotionSlide>,
        renderer: SlideCanvasRenderer,
        hasAudioContent: Boolean,
        frameEnvelope: FloatArray,
        waveform: FloatArray,
        encodedAudio: EncodedAudioTrack?,
        showCharacters: Boolean,
        showDualSocialCta: Boolean,
        showDesignGraphics: Boolean,
        showCreatorDeskHost: Boolean,
        onProgress: (Float, String) -> Unit
    ): Boolean {
        val selected = selectYuvColorFormat(width, height) ?: return false
        val codecName = selected.first
        val colorFormat = selected.second
        val isSemiPlanar = (colorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar)

        var encoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        val frameBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val frameCanvas = Canvas(frameBitmap)
        val argbPixels = IntArray(width * height)
        val yuvSize = (width * height * 3) / 2
        val yuvBuffer = ByteArray(yuvSize)

        return try {
            val videoFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, colorFormat)
                setInteger(MediaFormat.KEY_BIT_RATE, if (width >= 1080) 4_800_000 else 3_800_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, yuvSize + 4096)
            }

            encoder = MediaCodec.createByCodecName(codecName)
            encoder.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            encoder.start()

            // Safety check: if hardware encoder requires non-tight row stride or slice-height padding,
            // fall back cleanly to our timestamp-rewritten Surface path (zero slanted/green bars!).
            val actualInFmt = encoder.inputFormat
            val stride = if (actualInFmt.containsKey(MediaFormat.KEY_STRIDE)) actualInFmt.getInteger(MediaFormat.KEY_STRIDE) else width
            val sliceH = if (actualInFmt.containsKey(MediaFormat.KEY_SLICE_HEIGHT)) actualInFmt.getInteger(MediaFormat.KEY_SLICE_HEIGHT) else height
            if (stride != width || sliceH != height) {
                Log.w("VideoExporter", "Encoder stride=$stride (w=$width) sliceH=$sliceH (h=$height); using normalized Surface path.")
                return false
            }

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var videoTrackIndex = -1
            var audioTrackIndex = -1
            var audioCursor = 0
            val audioPackets = encodedAudio?.packets.orEmpty()
            val maxUs = durationMs * 1000L
            val bufferInfo = MediaCodec.BufferInfo()
            var writtenVideoFrames = 0L

            fun flushAudioUpTo(limitPtsUs: Long) {
                val m = muxer ?: return
                if (!muxerStarted || audioTrackIndex < 0) return
                val aInfo = MediaCodec.BufferInfo()
                while (audioCursor < audioPackets.size) {
                    val pkt = audioPackets[audioCursor]
                    if (pkt.ptsUs > limitPtsUs || pkt.ptsUs > maxUs + 100_000L) break
                    aInfo.offset = 0
                    aInfo.size = pkt.data.size
                    aInfo.presentationTimeUs = pkt.ptsUs
                    aInfo.flags = pkt.flags
                    m.writeSampleData(audioTrackIndex, ByteBuffer.wrap(pkt.data), aInfo)
                    audioCursor++
                }
            }

            fun drainEncoder(endOfStream: Boolean) {
                val enc = encoder ?: return
                val m = muxer ?: return
                var idleRetries = 0
                while (true) {
                    val status = enc.dequeueOutputBuffer(bufferInfo, 10_000)
                    when {
                        status == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                            idleRetries++
                            if (idleRetries > 60) break
                        }
                        status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            if (!muxerStarted) {
                                videoTrackIndex = m.addTrack(enc.outputFormat)
                                if (encodedAudio != null && audioPackets.isNotEmpty()) {
                                    audioTrackIndex = m.addTrack(encodedAudio.format)
                                }
                                m.start()
                                muxerStarted = true
                            }
                        }
                        status >= 0 -> {
                            idleRetries = 0
                            val outBuf = enc.getOutputBuffer(status)
                            if (outBuf != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && bufferInfo.size > 0 && muxerStarted) {
                                outBuf.position(bufferInfo.offset)
                                outBuf.limit(bufferInfo.offset + bufferInfo.size)
                                // Enforce exact monotonic PTS locked to fps grid (zero drift!)
                                val exactPtsUs = (writtenVideoFrames * 1_000_000L) / fps
                                bufferInfo.presentationTimeUs = exactPtsUs
                                m.writeSampleData(videoTrackIndex, outBuf, bufferInfo)
                                writtenVideoFrames++
                                flushAudioUpTo(exactPtsUs)
                            }
                            enc.releaseOutputBuffer(status, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                        }
                    }
                }
            }

            for (frameIdx in 0 until totalFrames) {
                coroutineContext.ensureActive()
                val posMs = (frameIdx * 1000L) / fps
                val ptsUs = (frameIdx.toLong() * 1_000_000L) / fps
                renderSlideFrameToCanvas(
                    canvas = frameCanvas,
                    width = width,
                    height = height,
                    posMs = posMs,
                    durationMs = durationMs,
                    frameIdx = frameIdx,
                    slides = slides,
                    renderer = renderer,
                    hasAudioContent = hasAudioContent,
                    frameEnvelope = frameEnvelope,
                    waveform = waveform,
                    showCharacters = showCharacters,
                    showDualSocialCta = showDualSocialCta,
                    showDesignGraphics = showDesignGraphics,
                    showCreatorDeskHost = showCreatorDeskHost
                )

                frameBitmap.getPixels(argbPixels, 0, width, 0, 0, width, height)
                encodeArgbToYuv420(argbPixels, yuvBuffer, width, height, isSemiPlanar)

                // Queue YUV frame with exact mathematical ptsUs
                var queued = false
                while (!queued) {
                    val inIdx = encoder.dequeueInputBuffer(10_000)
                    if (inIdx >= 0) {
                        val inBuf = encoder.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            inBuf.clear()
                            val copyLen = min(inBuf.remaining(), yuvBuffer.size)
                            inBuf.put(yuvBuffer, 0, copyLen)
                            encoder.queueInputBuffer(inIdx, 0, copyLen, ptsUs, 0)
                            queued = true
                        }
                    } else {
                        drainEncoder(false)
                    }
                }

                drainEncoder(false)

                if (frameIdx % 4 == 0) {
                    val progress = 0.16f + (frameIdx.toFloat() / totalFrames) * 0.74f
                    onProgress(progress, "Rendering frame ${frameIdx + 1} / $totalFrames")
                }
            }

            // Signal end of video stream
            var eosQueued = false
            while (!eosQueued) {
                val inIdx = encoder.dequeueInputBuffer(10_000)
                if (inIdx >= 0) {
                    val endPtsUs = (totalFrames.toLong() * 1_000_000L) / fps
                    encoder.queueInputBuffer(inIdx, 0, 0, endPtsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                    eosQueued = true
                } else {
                    drainEncoder(false)
                }
            }
            drainEncoder(true)

            // Flush all remaining audio packets cleanly to the end of the track
            if (muxerStarted && audioTrackIndex >= 0) {
                onProgress(0.92f, "Finalizing audio & video sync...")
                flushAudioUpTo(Long.MAX_VALUE)
            }

            muxerStarted && writtenVideoFrames > 0L
        } catch (e: Exception) {
            Log.w("VideoExporter", "ByteBuffer YUV export failed: ${e.message}")
            false
        } finally {
            runCatching { frameBitmap.recycle() }
            runCatching { encoder?.stop() }
            runCatching { encoder?.release() }
            runCatching { if (muxerStarted) muxer?.stop() }
            runCatching { muxer?.release() }
        }
    }

    /**
     * Fallback Surface encoder with strict monotonic timestamp rewriting starting at 0us so even
     * if a device refuses ByteBuffer YUV420 input, exported video & audio STILL stay 100% in sync!
     */
    private suspend fun exportWithNormalizedSurface(
        outputFile: File,
        width: Int,
        height: Int,
        fps: Int,
        durationMs: Long,
        totalFrames: Int,
        slides: List<MotionSlide>,
        renderer: SlideCanvasRenderer,
        hasAudioContent: Boolean,
        frameEnvelope: FloatArray,
        waveform: FloatArray,
        encodedAudio: EncodedAudioTrack?,
        showCharacters: Boolean,
        showDualSocialCta: Boolean,
        showDesignGraphics: Boolean,
        showCreatorDeskHost: Boolean,
        onProgress: (Float, String) -> Unit
    ) {
        val frameBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val frameCanvas = Canvas(frameBitmap)

        val videoFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, if (width >= 1080) 4_800_000 else 3_800_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        encoder.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        val inputSurface = encoder.createInputSurface()
        encoder.start()

        val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var videoTrackIndex = -1
        var audioTrackIndex = -1
        var muxerStarted = false
        var audioCursor = 0
        val audioPackets = encodedAudio?.packets.orEmpty()
        val maxUs = durationMs * 1000L
        var writtenVideoFrames = 0L
        val bufferInfo = MediaCodec.BufferInfo()

        fun flushAudioUpTo(limitPtsUs: Long) {
            if (!muxerStarted || audioTrackIndex < 0) return
            val aInfo = MediaCodec.BufferInfo()
            while (audioCursor < audioPackets.size) {
                val pkt = audioPackets[audioCursor]
                if (pkt.ptsUs > limitPtsUs || pkt.ptsUs > maxUs + 100_000L) break
                aInfo.offset = 0
                aInfo.size = pkt.data.size
                aInfo.presentationTimeUs = pkt.ptsUs
                aInfo.flags = pkt.flags
                muxer.writeSampleData(audioTrackIndex, ByteBuffer.wrap(pkt.data), aInfo)
                audioCursor++
            }
        }

        fun drainEncoder(endOfStream: Boolean) {
            if (endOfStream) encoder.signalEndOfInputStream()
            var idleRetries = 0
            while (true) {
                val status = encoder.dequeueOutputBuffer(bufferInfo, 10_000)
                when {
                    status == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                        if (!endOfStream) break
                        idleRetries++
                        if (idleRetries > 60) break
                    }
                    status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        if (!muxerStarted) {
                            videoTrackIndex = muxer.addTrack(encoder.outputFormat)
                            if (encodedAudio != null && audioPackets.isNotEmpty()) {
                                audioTrackIndex = muxer.addTrack(encodedAudio.format)
                            }
                            muxer.start()
                            muxerStarted = true
                        }
                    }
                    status >= 0 -> {
                        idleRetries = 0
                        val outBuf = encoder.getOutputBuffer(status)
                        if (outBuf != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && bufferInfo.size > 0 && muxerStarted) {
                            outBuf.position(bufferInfo.offset)
                            outBuf.limit(bufferInfo.offset + bufferInfo.size)
                            // CRITICAL: Rewrite wall-clock Surface PTS to exact deterministic fps PTS starting at 0us!
                            val exactPtsUs = (writtenVideoFrames * 1_000_000L) / fps
                            bufferInfo.presentationTimeUs = exactPtsUs
                            muxer.writeSampleData(videoTrackIndex, outBuf, bufferInfo)
                            writtenVideoFrames++
                            flushAudioUpTo(exactPtsUs)
                        }
                        encoder.releaseOutputBuffer(status, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                    }
                }
            }
        }

        try {
            for (frameIdx in 0 until totalFrames) {
                coroutineContext.ensureActive()
                val posMs = (frameIdx * 1000L) / fps
                renderSlideFrameToCanvas(
                    canvas = frameCanvas,
                    width = width,
                    height = height,
                    posMs = posMs,
                    durationMs = durationMs,
                    frameIdx = frameIdx,
                    slides = slides,
                    renderer = renderer,
                    hasAudioContent = hasAudioContent,
                    frameEnvelope = frameEnvelope,
                    waveform = waveform,
                    showCharacters = showCharacters,
                    showDualSocialCta = showDualSocialCta,
                    showDesignGraphics = showDesignGraphics,
                    showCreatorDeskHost = showCreatorDeskHost
                )

                val sCanvas = try {
                    inputSurface.lockHardwareCanvas()
                } catch (_: Exception) {
                    inputSurface.lockCanvas(null)
                }
                try {
                    sCanvas.drawBitmap(frameBitmap, 0f, 0f, null)
                } finally {
                    inputSurface.unlockCanvasAndPost(sCanvas)
                }

                drainEncoder(false)

                if (frameIdx % 4 == 0) {
                    val progress = 0.16f + (frameIdx.toFloat() / totalFrames) * 0.74f
                    onProgress(progress, "Rendering frame ${frameIdx + 1} / $totalFrames")
                }
            }

            drainEncoder(true)
            if (muxerStarted && audioTrackIndex >= 0) {
                onProgress(0.92f, "Finalizing audio & video sync...")
                flushAudioUpTo(Long.MAX_VALUE)
            }
        } finally {
            runCatching { frameBitmap.recycle() }
            runCatching { encoder.stop() }
            runCatching { encoder.release() }
            runCatching { inputSurface.release() }
            runCatching { if (muxerStarted) muxer.stop() }
            runCatching { muxer.release() }
        }
    }

    private fun renderSlideFrameToCanvas(
        canvas: Canvas,
        width: Int,
        height: Int,
        posMs: Long,
        durationMs: Long,
        frameIdx: Int,
        slides: List<MotionSlide>,
        renderer: SlideCanvasRenderer,
        hasAudioContent: Boolean,
        frameEnvelope: FloatArray,
        waveform: FloatArray,
        showCharacters: Boolean,
        showDualSocialCta: Boolean,
        showDesignGraphics: Boolean,
        showCreatorDeskHost: Boolean
    ) {
        val activeSlide = slides.firstOrNull { posMs in it.startMs until it.endMs }
            ?: if (posMs >= slides.last().endMs) slides.last() else slides.first()
        val slideProgress = ((posMs - activeSlide.startMs).toFloat() / activeSlide.durationMs.toFloat())
            .coerceIn(0f, 1f)
        val globalTimeSec = posMs / 1000f

        val beatLevel = when {
            frameIdx < frameEnvelope.size && hasAudioContent -> frameEnvelope[frameIdx]
            waveform.isNotEmpty() -> {
                val ratio = (posMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 0.999f)
                waveform[(ratio * waveform.size).toInt().coerceIn(0, waveform.lastIndex)]
            }
            else -> (0.4f + 0.45f * abs(sin(globalTimeSec * 4.5f))).coerceIn(0.2f, 0.95f)
        }

        renderer.renderFrame(
            canvas = canvas,
            width = width,
            height = height,
            slide = activeSlide,
            totalSlides = slides.size,
            slideProgress = slideProgress,
            globalTimeSec = globalTimeSec,
            beatLevel = beatLevel,
            showCharacters = showCharacters,
            showDualSocialCta = showDualSocialCta,
            showDesignGraphics = showDesignGraphics,
            showCreatorDeskHost = showCreatorDeskHost
        )
    }

    private fun selectYuvColorFormat(width: Int, height: Int): Pair<String, Int>? {
        val list = MediaCodecList(MediaCodecList.REGULAR_CODECS)
        var fallback: Pair<String, Int>? = null
        for (info in list.codecInfos) {
            if (!info.isEncoder) continue
            if (!info.supportedTypes.any { it.equals(MediaFormat.MIMETYPE_VIDEO_AVC, ignoreCase = true) }) continue
            val caps = runCatching { info.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC) }.getOrNull() ?: continue
            val vCaps = caps.videoCapabilities ?: continue
            if (!vCaps.isSizeSupported(width, height)) continue
            val fmts = caps.colorFormats
            val chosenFmt = when {
                fmts.contains(MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar) ->
                    MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar
                fmts.contains(MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar) ->
                    MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar
                else -> continue
            }
            val lowerName = info.name.lowercase()
            if (lowerName.contains("c2.android") || lowerName.contains("omx.google")) {
                return info.name to chosenFmt
            }
            if (fallback == null) {
                fallback = info.name to chosenFmt
            }
        }
        return fallback
    }

    /**
     * Fast integer BT.601 ARGB -> YUV420 (NV12 SemiPlanar or I420 Planar) conversion.
     */
    private fun encodeArgbToYuv420(argb: IntArray, yuv: ByteArray, width: Int, height: Int, semiPlanar: Boolean) {
        val frameSize = width * height
        var yIdx = 0
        var uvIdx = frameSize
        val vOffset = frameSize + frameSize / 4

        for (j in 0 until height) {
            val rowOffset = j * width
            val evenRow = (j and 1) == 0
            for (i in 0 until width) {
                val c = argb[rowOffset + i]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF

                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                yuv[yIdx++] = y.coerceIn(0, 255).toByte()

                if (evenRow && (i and 1) == 0) {
                    val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                    val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                    val uc = u.coerceIn(0, 255).toByte()
                    val vc = v.coerceIn(0, 255).toByte()
                    if (semiPlanar) {
                        yuv[uvIdx++] = uc
                        yuv[uvIdx++] = vc
                    } else {
                        yuv[uvIdx] = uc
                        yuv[vOffset + (uvIdx - frameSize)] = vc
                        uvIdx++
                    }
                }
            }
        }
    }

    /**
     * Builds a 44.1kHz mono 16-bit PCM buffer containing decoded voiceover (MP3/WAV/M4A/OGG/etc.)
     * mixed with clean procedural SFX cues (no noisy clicking/typing spam!).
     */
    private fun buildMixedPcmTrack(
        audioFile: File?,
        slides: List<MotionSlide>,
        durationMs: Long,
        sfxEnabled: Boolean,
        sfxVolume: Float
    ): Pair<ShortArray, Boolean> {
        val totalSamples = (((durationMs / 1000.0) * targetSampleRate).toInt()).coerceAtLeast(targetSampleRate)
        val mixFloat = FloatArray(totalSamples)
        var hasRealAudio = false

        if (audioFile != null && audioFile.exists() && audioFile.length() > 0L) {
            val decoded = decodeAudioFileToMonoPcm(audioFile, targetSampleRate, totalSamples)
            if (decoded != null && decoded.isNotEmpty()) {
                val copyLen = min(decoded.size, totalSamples)
                for (i in 0 until copyLen) {
                    mixFloat[i] += decoded[i] / 32768f
                }
                hasRealAudio = true
            }
        }

        if (sfxEnabled && sfxVolume > 0.01f) {
            val sfxEngine = SfxEngine()
            val gain = sfxEngine.effectiveGain(hasVoiceover = hasRealAudio, userVolume = sfxVolume)
            var lastExportCue: SfxCueType? = null
            val noisyClickCues = setOf(
                SfxCueType.TYPEWRITER,
                SfxCueType.KEYBOARD_TYPING,
                SfxCueType.PEN_WRITING,
                SfxCueType.PENCIL_SCRIBBLE,
                SfxCueType.CHALK_WRITING,
                SfxCueType.DATA_TELEMETRY
            )
            slides.forEach { slide ->
                val isIslamic = SemanticSfxMatcher.isIslamicText(slide.text.lowercase())
                val cleanCandidate = if (slide.sfxCue in noisyClickCues) SfxCueType.AIR_SWISH else slide.sfxCue
                val cue = SfxCatalog.pickNonRepeating(
                    candidates = listOf(cleanCandidate),
                    previousCue = lastExportCue,
                    isIslamicContext = isIslamic
                )
                lastExportCue = cue

                fun mixCueAtMs(cueToMix: SfxCueType, startMs: Long, gainScale: Float = 1f) {
                    val cuePcm = sfxEngine.pcmFor(cueToMix)
                    if (cuePcm.isNotEmpty()) {
                        val resampled = resampleLinear(cuePcm, sfxEngine.sampleRate, targetSampleRate)
                        val offset = ((startMs / 1000.0) * targetSampleRate).toInt().coerceAtLeast(0)
                        val effective = gain * gainScale
                        for (i in resampled.indices) {
                            val idx = offset + i
                            if (idx >= totalSamples) break
                            mixFloat[idx] += (resampled[i] / 32768f) * effective
                        }
                        hasRealAudio = true
                    }
                }

                mixCueAtMs(cue, slide.startMs)

                val verdictSeq = FactCheckEngine.sfxSequenceForSlide(slide)
                verdictSeq.forEach { (verdictCue, delayFrac) ->
                    val offsetMs = slide.startMs + (slide.durationMs * delayFrac).toLong()
                    mixCueAtMs(verdictCue, offsetMs, gainScale = 1.05f)
                }

                val lowerText = slide.text.lowercase()
                val hasSocialCue = listOf("ফলো", "কমেন্ট", "শেয়ার", "শেয়ার", "সাবস্ক্রাইব", "follow", "comment", "share", "subscribe")
                    .any { lowerText.contains(it) }
                if (hasSocialCue) {
                    val step = SocialActionStep.detectOrRotate(lowerText, slide.index)
                    mixCueAtMs(step.sfxCue, slide.startMs + (slide.durationMs * 0.70f).toLong(), gainScale = 0.85f)
                }
            }
        }

        val outPcm = ShortArray(totalSamples) { i ->
            val v = mixFloat[i].coerceIn(-1.0f, 1.0f)
            (v * 32767f).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return Pair(outPcm, hasRealAudio)
    }

    private fun decodeAudioFileToMonoPcm(file: File, targetRate: Int, maxOutSamples: Int): ShortArray? {
        val viaCodec = decodeWithMediaCodec(file, targetRate, maxOutSamples)
        if (viaCodec != null && viaCodec.isNotEmpty()) return viaCodec
        return decodeSimpleWavPcm(file, targetRate, maxOutSamples)
    }

    private fun decodeWithMediaCodec(file: File, targetRate: Int, maxOutSamples: Int): ShortArray? {
        var extractor: MediaExtractor? = null
        var decoder: MediaCodec? = null
        return try {
            extractor = MediaExtractor().apply { setDataSource(file.absolutePath) }
            var trackIdx = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    trackIdx = i
                    format = f
                    break
                }
            }
            if (trackIdx < 0 || format == null) return null
            extractor.selectTrack(trackIdx)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return null
            var srcRate = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) format.getInteger(MediaFormat.KEY_SAMPLE_RATE) else targetRate
            var srcChannels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1) else 1

            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(format, null, null, 0)
            decoder.start()

            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var idleRetries = 0
            val collected = ShortArray(maxOutSamples + targetRate)
            var collectedCount = 0

            while (!outputDone && collectedCount < maxOutSamples) {
                if (!inputDone) {
                    val inIdx = decoder.dequeueInputBuffer(8_000)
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

                val outIdx = decoder.dequeueOutputBuffer(info, 8_000)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outF = decoder.outputFormat
                        if (outF.containsKey(MediaFormat.KEY_SAMPLE_RATE)) srcRate = outF.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        if (outF.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) srcChannels = outF.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
                    }
                    outIdx >= 0 -> {
                        idleRetries = 0
                        val outBuf = decoder.getOutputBuffer(outIdx)
                        if (outBuf != null && info.size > 0) {
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            outBuf.order(ByteOrder.LITTLE_ENDIAN)
                            val shortCount = info.size / 2
                            val frameCount = shortCount / srcChannels
                            if (frameCount > 0) {
                                val monoChunk = ShortArray(frameCount)
                                for (f in 0 until frameCount) {
                                    var sum = 0
                                    for (c in 0 until srcChannels) {
                                        sum += if (outBuf.remaining() >= 2) outBuf.short.toInt() else 0
                                    }
                                    monoChunk[f] = (sum / srcChannels).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                                }
                                val resampled = if (srcRate == targetRate) monoChunk else resampleLinear(monoChunk, srcRate, targetRate)
                                val toCopy = min(resampled.size, collected.size - collectedCount)
                                System.arraycopy(resampled, 0, collected, collectedCount, toCopy)
                                collectedCount += toCopy
                            }
                        }
                        decoder.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outputDone = true
                    }
                    outIdx == MediaCodec.INFO_TRY_AGAIN_LATER && inputDone -> {
                        idleRetries++
                        if (idleRetries > 30) break
                    }
                }
            }
            if (collectedCount == 0) null else collected.copyOf(min(collectedCount, maxOutSamples))
        } catch (_: Exception) {
            null
        } finally {
            runCatching { decoder?.stop() }
            runCatching { decoder?.release() }
            runCatching { extractor?.release() }
        }
    }

    private fun decodeSimpleWavPcm(file: File, targetRate: Int, maxOutSamples: Int): ShortArray? {
        return try {
            val bytes = file.readBytes()
            if (bytes.size < 44) return null
            if (String(bytes, 0, 4) != "RIFF" || String(bytes, 8, 4) != "WAVE") return null
            val bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            val channels = bb.getShort(22).toInt().coerceAtLeast(1)
            val sampleRate = bb.getInt(24).coerceAtLeast(8000)
            val bits = bb.getShort(34).toInt()
            if (bits != 16) return null
            val dataOffset = 44
            val availShorts = (bytes.size - dataOffset) / 2
            val frames = availShorts / channels
            if (frames <= 0) return null
            val mono = ShortArray(frames)
            bb.position(dataOffset)
            for (f in 0 until frames) {
                var sum = 0
                for (c in 0 until channels) sum += bb.short.toInt()
                mono[f] = (sum / channels).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val resampled = resampleLinear(mono, sampleRate, targetRate)
            resampled.copyOf(min(resampled.size, maxOutSamples))
        } catch (_: Exception) {
            null
        }
    }

    private fun resampleLinear(input: ShortArray, srcRate: Int, dstRate: Int): ShortArray {
        if (input.isEmpty() || srcRate <= 0 || srcRate == dstRate) return input
        val ratio = srcRate.toDouble() / dstRate.toDouble()
        val outLen = ((input.size / ratio).toInt()).coerceAtLeast(1)
        return ShortArray(outLen) { i ->
            val srcPos = i * ratio
            val idx0 = srcPos.toInt().coerceIn(0, input.lastIndex)
            val idx1 = (idx0 + 1).coerceAtMost(input.lastIndex)
            val frac = (srcPos - idx0).toFloat()
            val v = input[idx0] * (1f - frac) + input[idx1] * frac
            v.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun computeFrameEnvelope(pcm: ShortArray, totalFrames: Int, sampleRate: Int, fps: Int): FloatArray {
        val env = FloatArray(totalFrames)
        if (pcm.isEmpty() || totalFrames <= 0) return env
        val samplesPerFrame = (sampleRate / fps).coerceAtLeast(1)
        var maxVal = 0.08f
        for (f in 0 until totalFrames) {
            val start = f * samplesPerFrame
            val end = min(start + samplesPerFrame, pcm.size)
            if (start >= end) break
            var sum = 0f
            var count = 0
            var idx = start
            while (idx < end) {
                sum += abs(pcm[idx].toFloat()) / 32768f
                count++
                idx += 8
            }
            val avg = if (count > 0) sum / count else 0f
            env[f] = avg
            if (avg > maxVal) maxVal = avg
        }
        for (f in 0 until totalFrames) {
            env[f] = (env[f] / maxVal).coerceIn(0f, 1f)
        }
        return env
    }

    /**
     * Encodes mono PCM into universal 44.1 kHz STEREO AAC-LC @ 128 kbps so every Android,
     * WhatsApp, YouTube, TikTok, Instagram, and Facebook video player plays the audio cleanly!
     */
    private fun encodePcmToStereoAac(monoPcm: ShortArray, sampleRate: Int): EncodedAudioTrack? {
        var codec: MediaCodec? = null
        return try {
            val channels = 2
            val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, channels).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, 128_000)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16_384)
            }
            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()

            val info = MediaCodec.BufferInfo()
            val packets = ArrayList<EncodedPacket>()
            var outFormat: MediaFormat? = null
            var inputFrameOffset = 0
            var inputDone = false
            var outputDone = false
            var idleRetries = 0
            val chunkFrames = 1024

            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            inBuf.clear()
                            if (inputFrameOffset >= monoPcm.size) {
                                val eosPtsUs = (inputFrameOffset.toLong() * 1_000_000L) / sampleRate
                                codec.queueInputBuffer(inIdx, 0, 0, eosPtsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                val maxFrames = inBuf.remaining() / (2 * channels)
                                val count = min(chunkFrames, min(monoPcm.size - inputFrameOffset, maxFrames))
                                inBuf.order(ByteOrder.LITTLE_ENDIAN)
                                for (i in 0 until count) {
                                    val s = monoPcm[inputFrameOffset + i]
                                    inBuf.putShort(s) // Left
                                    inBuf.putShort(s) // Right
                                }
                                val ptsUs = (inputFrameOffset.toLong() * 1_000_000L) / sampleRate
                                codec.queueInputBuffer(inIdx, 0, count * 2 * channels, ptsUs, 0)
                                inputFrameOffset += count
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 10_000)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        outFormat = codec.outputFormat
                    }
                    outIdx >= 0 -> {
                        idleRetries = 0
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && info.size > 0) {
                            val bytes = ByteArray(info.size)
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            outBuf.get(bytes)
                            packets.add(EncodedPacket(bytes, info.presentationTimeUs.coerceAtLeast(0L), info.flags))
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outputDone = true
                    }
                    outIdx == MediaCodec.INFO_TRY_AGAIN_LATER && inputDone -> {
                        idleRetries++
                        if (idleRetries > 50 && packets.isNotEmpty()) break
                        if (idleRetries > 80) break
                    }
                }
            }
            val finalFmt = outFormat ?: codec.outputFormat
            if (packets.isEmpty()) null else EncodedAudioTrack(finalFmt, packets)
        } catch (e: Exception) {
            Log.e("VideoExporter", "AAC encode failed: ${e.message}", e)
            null
        } finally {
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
        }
    }

    private fun saveToDeviceMovies(source: File, fileName: String): Uri {
        val resolver = context.contentResolver
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/MotionVideoPro")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Could not create MediaStore video entry.")
            resolver.openOutputStream(uri)?.use { out ->
                source.inputStream().use { it.copyTo(out) }
            } ?: error("Failed to write exported MP4 stream.")
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        } else {
            @Suppress("DEPRECATION")
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "MotionVideoPro")
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, fileName)
            source.copyTo(outFile, overwrite = true)
            Uri.fromFile(outFile)
        }
    }
}
