package com.example.media

import android.content.ContentValues
import android.content.Context
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.data.AspectRatioMode
import com.example.data.FactCheckEngine
import com.example.data.MotionSlide
import com.example.data.SemanticSfxMatcher
import com.example.data.SfxCatalog
import com.example.data.SfxCueType
import com.example.data.TextRevealStyle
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
        showCharacters: Boolean = true,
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

            val width = aspectRatio.widthPx
            val height = aspectRatio.heightPx
            val fps = if (exportFps >= 60) 60 else 30
            val durationMs = totalDurationMs.coerceAtLeast(slides.maxOf { it.endMs }).coerceAtLeast(1000L)
            val totalFrames = ((durationMs / 1000.0) * fps).toInt().coerceAtLeast(fps)
            val renderer = SlideCanvasRenderer(context)

            val fileName = "MotionVideoPro_${System.currentTimeMillis()}.mp4"
            val tempMp4 = File(context.cacheDir, fileName)
            if (tempMp4.exists()) tempMp4.delete()

            // Step 1: Decode ANY voiceover format (MP3/WAV/M4A/OGG/etc.) to PCM + mix procedural SFX + encode AAC-LC
            onProgress(0.03f, "Mixing voiceover & SFX audio...")
            val mixedPcmResult = buildMixedPcmTrack(
                audioFile = audioFile,
                slides = slides,
                durationMs = durationMs,
                sfxEnabled = sfxEnabled,
                sfxVolume = sfxVolume
            )
            val mixedPcm = mixedPcmResult.first
            val frameEnvelope = computeFrameEnvelope(mixedPcm, totalFrames, targetSampleRate, fps)

            val encodedAudio: EncodedAudioTrack? = if (mixedPcmResult.second) {
                onProgress(0.09f, "Encoding synchronized AAC audio...")
                encodePcmToAac(mixedPcm, targetSampleRate)
            } else {
                null
            }

            onProgress(0.14f, "Initializing H.264 encoder...")

            val videoFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, if (width > height) 4_000_000 else 3_600_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = encoder.createInputSurface()
            encoder.start()

            val muxer = MediaMuxer(tempMp4.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var videoTrackIndex = -1
            var audioTrackIndex = -1
            var muxerStarted = false
            var audioCursor = 0
            val audioPackets = encodedAudio?.packets.orEmpty()
            val maxUs = durationMs * 1000L

            val bufferInfo = MediaCodec.BufferInfo()

            fun flushAudioUpTo(limitPtsUs: Long) {
                if (!muxerStarted || audioTrackIndex < 0) return
                val aInfo = MediaCodec.BufferInfo()
                while (audioCursor < audioPackets.size) {
                    val pkt = audioPackets[audioCursor]
                    if (pkt.ptsUs > limitPtsUs || pkt.ptsUs > maxUs) break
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
                while (true) {
                    val status = encoder.dequeueOutputBuffer(bufferInfo, 10_000)
                    when {
                        status == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                        }
                        status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            if (muxerStarted) error("Encoder output format changed twice")
                            videoTrackIndex = muxer.addTrack(encoder.outputFormat)
                            if (encodedAudio != null && audioPackets.isNotEmpty()) {
                                audioTrackIndex = muxer.addTrack(encodedAudio.format)
                            }
                            muxer.start()
                            muxerStarted = true
                        }
                        status >= 0 -> {
                            val outBuf = encoder.getOutputBuffer(status)
                            if (outBuf != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && bufferInfo.size > 0 && muxerStarted) {
                                outBuf.position(bufferInfo.offset)
                                outBuf.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(videoTrackIndex, outBuf, bufferInfo)
                                flushAudioUpTo(bufferInfo.presentationTimeUs)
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
                    val activeSlide = slides.firstOrNull { posMs in it.startMs until it.endMs }
                        ?: if (posMs >= slides.last().endMs) slides.last() else slides.first()
                    val slideProgress = ((posMs - activeSlide.startMs).toFloat() / activeSlide.durationMs.toFloat())
                        .coerceIn(0f, 1f)
                    val globalTimeSec = posMs / 1000f

                    val beatLevel = when {
                        frameIdx < frameEnvelope.size && mixedPcmResult.second -> frameEnvelope[frameIdx]
                        waveform.isNotEmpty() -> {
                            val ratio = (posMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 0.999f)
                            waveform[(ratio * waveform.size).toInt().coerceIn(0, waveform.lastIndex)]
                        }
                        else -> (0.4f + 0.45f * abs(sin(globalTimeSec * 4.5f))).coerceIn(0.2f, 0.95f)
                    }

                    val canvas = try {
                        inputSurface.lockHardwareCanvas()
                    } catch (_: Exception) {
                        inputSurface.lockCanvas(null)
                    }
                    try {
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
                    } finally {
                        inputSurface.unlockCanvasAndPost(canvas)
                    }

                    drainEncoder(false)

                    val progress = 0.16f + (frameIdx.toFloat() / totalFrames) * 0.74f
                    if (frameIdx % 4 == 0) {
                        onProgress(progress, "Rendering frame ${frameIdx + 1} / $totalFrames")
                    }
                }

                drainEncoder(true)
                // Flush any remaining encoded AAC audio frames up to video end
                if (muxerStarted && audioTrackIndex >= 0) {
                    onProgress(0.92f, "Finalizing audio & video mux...")
                    flushAudioUpTo(maxUs)
                }
            } finally {
                runCatching { encoder.stop() }
                runCatching { encoder.release() }
                runCatching { inputSurface.release() }
                runCatching {
                    if (muxerStarted) muxer.stop()
                }
                runCatching { muxer.release() }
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
                includesAudio = (audioTrackIndex >= 0 && audioPackets.isNotEmpty())
            )
        }
    }

    /**
     * Builds a 44.1kHz mono 16-bit PCM buffer containing decoded voiceover (MP3/WAV/M4A/OGG/etc.)
     * mixed with procedural SFX cues at exact slide timestamps.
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

        // Decode uploaded local audio file (MP3, WAV, M4A, AAC, OGG, FLAC...)
        if (audioFile != null && audioFile.exists()) {
            val decoded = decodeAudioFileToMonoPcm(audioFile, targetSampleRate, totalSamples)
            if (decoded != null && decoded.isNotEmpty()) {
                val copyLen = min(decoded.size, totalSamples)
                for (i in 0 until copyLen) {
                    mixFloat[i] += decoded[i] / 32768f
                }
                hasRealAudio = true
            }
        }

        // Mix procedural 11-category SFX cues with Auto-Ducking (20-35% under voiceover) & Anti-Repeat!
        if (sfxEnabled && sfxVolume > 0.01f) {
            val sfxEngine = SfxEngine()
            val gain = sfxEngine.effectiveGain(hasVoiceover = hasRealAudio, userVolume = sfxVolume)
            var lastExportCue: SfxCueType? = null
            slides.forEach { slide ->
                val isIslamic = SemanticSfxMatcher.isIslamicText(slide.text.lowercase())
                val cue = SfxCatalog.pickNonRepeating(
                    candidates = listOf(slide.sfxCue),
                    previousCue = lastExportCue,
                    isIslamicContext = isIslamic
                )
                lastExportCue = cue
                fun mixCueAtMs(cue: SfxCueType, startMs: Long, gainScale: Float = 1f) {
                    val cuePcm = sfxEngine.pcmFor(cue)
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

                // Text-reveal & writing sound effects synced to each phrase card appearance
                val phrasesForSfx = FactCheckEngine.splitPhrasesForVerdict(slide.text)
                phrasesForSfx.indices.forEach { pIdx ->
                    val boxDelayMs = (slide.durationMs * (pIdx * 0.14f)).toLong().coerceAtMost((slide.durationMs * 0.7f).toLong())
                    val txtCue = when {
                        pIdx == 0 && slide.textReveal == com.example.data.TextRevealStyle.PEN_WRITE -> SfxCueType.PEN_WRITING
                        pIdx % 2 == 1 -> SfxCueType.TEXT_POP
                        else -> SfxCueType.SOFT_TAP
                    }
                    mixCueAtMs(txtCue, slide.startMs + boxDelayMs, gainScale = 0.58f)
                }

                // Mandatory Right/Wrong Fact-Check SFX synced to each phrase (supports side-by-side comparison!)
                val verdictSeq = FactCheckEngine.sfxSequenceForSlide(slide)
                verdictSeq.forEach { (verdictCue, delayFrac) ->
                    val offsetMs = slide.startMs + (slide.durationMs * delayFrac).toLong()
                    mixCueAtMs(verdictCue, offsetMs, gainScale = 1.05f)
                }

                // Social engagement action pop-up SFX when requested in dialogue
                val lowerText = slide.text.lowercase()
                val hasSocialCue = listOf("ফলো", "কমেন্ট", "শেয়ার", "শেয়ার", "সাবস্ক্রাইব", "follow", "comment", "share", "subscribe")
                    .any { lowerText.contains(it) }
                if (hasSocialCue) {
                    val step = SocialActionStep.detectOrRotate(lowerText, slide.index)
                    mixCueAtMs(step.sfxCue, slide.startMs + (slide.durationMs * 0.70f).toLong(), gainScale = 0.85f)
                }
            }
        }

        // Soft limiter to prevent clipping when voiceover + SFX stack
        val outPcm = ShortArray(totalSamples) { i ->
            val v = mixFloat[i].coerceIn(-1.0f, 1.0f)
            (v * 32767f).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return Pair(outPcm, hasRealAudio)
    }

    private fun decodeAudioFileToMonoPcm(file: File, targetRate: Int, maxOutSamples: Int): ShortArray? {
        // First try standard MediaExtractor + MediaCodec (handles MP3, M4A, AAC, OGG, FLAC, WAV...)
        val viaCodec = decodeWithMediaCodec(file, targetRate, maxOutSamples)
        if (viaCodec != null && viaCodec.isNotEmpty()) return viaCodec
        // Fallback for uncompressed PCM WAV headers if codec refuses raw WAV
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
            val srcRateInit = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) format.getInteger(MediaFormat.KEY_SAMPLE_RATE) else targetRate
            val srcChannelsInit = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) format.getInteger(MediaFormat.KEY_CHANNEL_COUNT) else 1

            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(format, null, null, 0)
            decoder.start()

            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var srcRate = srcRateInit
            var srcChannels = srcChannelsInit.coerceAtLeast(1)
            val collected = ShortArray(maxOutSamples + targetRate)
            var collectedCount = 0
            val maxSrcSamples = ((maxOutSamples.toDouble() / targetRate) * srcRate * 1.1).toInt()
            var srcSeen = 0

            while (!outputDone && collectedCount < maxOutSamples && srcSeen < maxSrcSamples) {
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
                                decoder.queueInputBuffer(inIdx, 0, size, extractor.sampleTime, 0)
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
                                srcSeen += frameCount
                                val resampled = if (srcRate == targetRate) monoChunk else resampleLinear(monoChunk, srcRate, targetRate)
                                val toCopy = min(resampled.size, collected.size - collectedCount)
                                System.arraycopy(resampled, 0, collected, collectedCount, toCopy)
                                collectedCount += toCopy
                            }
                        }
                        decoder.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outputDone = true
                    }
                    outIdx == MediaCodec.INFO_TRY_AGAIN_LATER && inputDone -> break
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

    private fun encodePcmToAac(pcm: ShortArray, sampleRate: Int): EncodedAudioTrack? {
        var codec: MediaCodec? = null
        return try {
            val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, 1).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, 96_000)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16_384)
            }
            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()

            val info = MediaCodec.BufferInfo()
            val packets = ArrayList<EncodedPacket>()
            var outFormat: MediaFormat? = null
            var inputOffset = 0
            var inputDone = false
            var outputDone = false
            val chunkSamples = 1024

            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            inBuf.clear()
                            if (inputOffset >= pcm.size) {
                                codec.queueInputBuffer(inIdx, 0, 0, (inputOffset.toLong() * 1_000_000L) / sampleRate, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                val count = min(chunkSamples, min(pcm.size - inputOffset, inBuf.remaining() / 2))
                                inBuf.order(ByteOrder.LITTLE_ENDIAN)
                                for (i in 0 until count) {
                                    inBuf.putShort(pcm[inputOffset + i])
                                }
                                val ptsUs = (inputOffset.toLong() * 1_000_000L) / sampleRate
                                codec.queueInputBuffer(inIdx, 0, count * 2, ptsUs, 0)
                                inputOffset += count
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
                        // Allow draining a couple times before stopping
                        if (packets.isNotEmpty()) break
                    }
                }
            }
            val finalFmt = outFormat ?: codec.outputFormat
            if (packets.isEmpty()) null else EncodedAudioTrack(finalFmt, packets)
        } catch (_: Exception) {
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
            val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "MotionVideoPro")
            dir.mkdirs()
            val outFile = File(dir, fileName)
            source.copyTo(outFile, overwrite = true)
            Uri.fromFile(outFile)
        }
    }
}
