package com.example.media

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.BgmMood
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.min

/**
 * Real-Time Offline Background Music (BGM) Streaming Engine with:
 * - Smooth crossfading between scene moods (no pops or abrupt cuts)
 * - Smart Speech-Aware Auto-Ducking (swells louder when speech pauses,
 *   medium during quiet speech, ducks smoothly down during active talking)
 * - Safe soft-limiting up to 150% BGM volume
 */
class BgmEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var streamJob: Job? = null
    private var auditionJob: Job? = null

    @Volatile var isEnabled: Boolean = true
    @Volatile var volume: Float = 0.55f
    @Volatile var autoDucking: Boolean = true
    @Volatile var duckFloor: Float = 0.24f
    @Volatile private var targetMood: BgmMood = BgmMood.NONE
    @Volatile private var liveSpeechEnergy: Float = 0f
    @Volatile private var hasLoadedVoice: Boolean = false
    @Volatile private var isRunning: Boolean = false

    fun updateState(
        mood: BgmMood,
        speechEnergy: Float,
        hasVoice: Boolean
    ) {
        targetMood = mood
        liveSpeechEnergy = speechEnergy.coerceIn(0f, 1f)
        hasLoadedVoice = hasVoice
    }

    fun startLoop() {
        if (isRunning) return
        isRunning = true
        streamJob?.cancel()
        streamJob = scope.launch {
            val sr = BgmSynthesizer.SAMPLE_RATE
            val chunkSamples = 512 // ~23ms smooth control update
            val minBufBytes = AudioTrack.getMinBufferSize(
                sr,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(chunkSamples * 4)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sr)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufBytes * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: run {
                isRunning = false
                return@launch
            }

            runCatching { track.play() }

            var activeMood = targetMood
            var prevMood = BgmMood.NONE
            var activePcm = if (activeMood != BgmMood.NONE) BgmSynthesizer.pcmFor(activeMood) else ShortArray(0)
            var prevPcm = ShortArray(0)
            var activeCursor = 0
            var prevCursor = 0
            var xfadeProgress = 1f // 1f = finished crossfading
            var smoothDuck = 1.0f
            var smoothUserVol = 0f
            val outBuf = ShortArray(chunkSamples)

            try {
                while (isActive && isRunning) {
                    val desiredMood = if (isEnabled && volume > 0.01f) targetMood else BgmMood.NONE
                    if (desiredMood != activeMood) {
                        prevMood = activeMood
                        prevPcm = activePcm
                        prevCursor = activeCursor
                        activeMood = desiredMood
                        activePcm = if (activeMood != BgmMood.NONE) BgmSynthesizer.pcmFor(activeMood) else ShortArray(0)
                        activeCursor = 0
                        xfadeProgress = 0f
                    }

                    val targetDuck = if (hasLoadedVoice && autoDucking) {
                        AudioMixProcessor.targetBgmDuckGain(liveSpeechEnergy, duckFloor, duckEnabled = true)
                    } else {
                        1.0f
                    }
                    // Smooth attack (~110ms duck down) and gentle release (~420ms swell up)
                    val duckCoeff = if (targetDuck < smoothDuck) 0.22f else 0.06f
                    smoothDuck += (targetDuck - smoothDuck) * duckCoeff

                    val targetVol = if (isEnabled) (volume.coerceIn(0f, 1.5f) * 0.44f) else 0f
                    smoothUserVol += (targetVol - smoothUserVol) * 0.20f

                    val xfadeStep = 1f / 18f // ~420ms crossfade between moods
                    val startX = xfadeProgress
                    val endX = (xfadeProgress + xfadeStep).coerceAtMost(1f)

                    for (i in 0 until chunkSamples) {
                        val frac = i.toFloat() / chunkSamples
                        val xf = startX + (endX - startX) * frac
                        val sNew = if (activePcm.isNotEmpty()) {
                            val v = activePcm[activeCursor] / 32768f
                            activeCursor = (activeCursor + 1) % activePcm.size
                            v
                        } else 0f
                        val sOld = if (xf < 1f && prevPcm.isNotEmpty()) {
                            val v = prevPcm[prevCursor] / 32768f
                            prevCursor = (prevCursor + 1) % prevPcm.size
                            v
                        } else 0f

                        val blended = sOld * (1f - xf) + sNew * xf
                        val mixed = AudioMixProcessor.softLimit(blended * smoothUserVol * smoothDuck)
                        outBuf[i] = (mixed * 32767f).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    xfadeProgress = endX

                    track.write(outBuf, 0, chunkSamples)
                }
            } catch (_: Exception) {
                // Safe exit on cancellation
            } finally {
                runCatching { track.stop() }
                runCatching { track.release() }
                isRunning = false
            }
        }
    }

    fun stopLoop() {
        isRunning = false
        streamJob?.cancel()
        streamJob = null
    }

    /**
     * Quick 3.2-second preview audition when the user taps a BGM mood chip.
     */
    fun previewMood(mood: BgmMood) {
        auditionJob?.cancel()
        if (mood == BgmMood.NONE || volume <= 0.01f) return
        auditionJob = scope.launch {
            val sr = BgmSynthesizer.SAMPLE_RATE
            val pcm = BgmSynthesizer.pcmFor(mood)
            if (pcm.isEmpty()) return@launch
            val playLen = min(pcm.size, (sr * 3.2f).toInt())
            val fadeLen = (sr * 0.25f).toInt()
            val gain = (volume.coerceIn(0.1f, 1.5f) * 0.65f)
            val scaled = ShortArray(playLen) { i ->
                val fadeOut = if (i > playLen - fadeLen) (playLen - i).toFloat() / fadeLen else 1f
                val fadeIn = if (i < fadeLen / 2) i.toFloat() / (fadeLen / 2) else 1f
                val v = AudioMixProcessor.softLimit((pcm[i] / 32768f) * gain * fadeIn * fadeOut)
                (v * 32767f).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sr)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes((scaled.size * 2).coerceAtLeast(4096))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(scaled, 0, scaled.size)
                track.play()
                val sleepMs = ((scaled.size.toLong() * 1000L) / sr) + 60L
                Thread.sleep(sleepMs)
                track.stop()
                track.release()
            }
        }
    }

    fun release() {
        stopLoop()
        auditionJob?.cancel()
        auditionJob = null
    }
}
