package com.example.media

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.SfxCueType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

import kotlin.math.abs

/**
 * 100% Offline 5-Category Modern Studio SFX Engine (100 crisp 0.5s / 1.0s cues) in device RAM.
 * Features:
 * - Lazy in-memory caching with studio DSP mastering (DC removal, smooth fades, de-harshing, peak normalization)
 * - Auto-Ducking Mixer: keeps SFX crisp and balanced underneath active voiceover speech
 * - Supports 0%–150% volume boost with soft-knee limiting (zero harsh clipping)
 */
class SfxEngine {

    val sampleRate = 22050
    private val cache = ConcurrentHashMap<SfxCueType, ShortArray>()

    @Volatile
    var isEnabled: Boolean = true

    @Volatile
    var volume: Float = 0.80f

    /**
     * Auto-Ducking gain curve: when voiceover is actively playing, keeps SFX present and punchy
     * without drowning out dialogue; during silence allows full rich presence.
     */
    fun effectiveGain(hasVoiceover: Boolean, userVolume: Float = volume): Float {
        val v = userVolume.coerceIn(0f, 1.5f)
        if (v <= 0.01f) return 0f
        return if (hasVoiceover) {
            (0.24f + 0.32f * v).coerceIn(0f, 0.78f)
        } else {
            (v * 0.82f).coerceIn(0f, 1.15f)
        }
    }

    fun pcmFor(type: SfxCueType): ShortArray =
        cache.getOrPut(type) {
            val raw = SfxSynthesizers.synthesize(type, sampleRate)
            polishSfxPcm(raw, type, sampleRate)
        }

    /**
     * Studio DSP mastering pass applied once per cue in RAM:
     * 1. Removes DC offset
     * 2. Gentle 1-pole de-harshing low-pass filter on sharp digital/glitch/static/buzzer cues
     * 3. Snappy 3ms fade-in & smooth 18ms fade-out (preserves crisp punch, eliminates clicks)
     * 4. Consistent peak normalization with soft-knee limiting
     */
    private fun polishSfxPcm(raw: ShortArray, type: SfxCueType, sr: Int): ShortArray {
        if (raw.size < 32) return raw
        val n = raw.size
        val work = FloatArray(n)
        var sum = 0.0
        for (i in 0 until n) sum += raw[i]
        val dc = (sum / n).toFloat()

        // Gentle de-harshing only on sharp digital/static/electric/buzzer cues
        val isBrightHarsh = when (type) {
            SfxCueType.STATIC_WHOOSH,
            SfxCueType.CYBER_GLITCH_TEAR,
            SfxCueType.SHORT_STATIC_BURST,
            SfxCueType.BITCRUSH_ZAP,
            SfxCueType.ELECTRIC_SPARK,
            SfxCueType.ERROR_BUZZER,
            SfxCueType.RADIO_SQUELCH -> true
            else -> false
        }
        val lpAlpha = if (isBrightHarsh) 0.42f else 0.82f
        var prev = 0f
        var peak = 0f
        for (i in 0 until n) {
            val centered = (raw[i] - dc) / 32768f
            val filtered = prev + lpAlpha * (centered - prev)
            prev = filtered
            work[i] = filtered
            val a = abs(filtered)
            if (a > peak) peak = a
        }

        // Snappy edge fades (3ms in to preserve crisp transients, 18ms out)
        val fadeInLen = ((sr * 3) / 1000).coerceIn(1, n / 8)
        val fadeOutLen = ((sr * 18) / 1000).coerceIn(1, n / 4)
        for (i in 0 until fadeInLen) {
            val g = i.toFloat() / fadeInLen
            work[i] *= g
        }
        for (i in 0 until fadeOutLen) {
            val g = i.toFloat() / fadeOutLen
            work[n - 1 - i] *= g
        }

        // Normalize quiet cues up and loud cues down to consistent studio level
        val targetPeak = if (isBrightHarsh) 0.62f else 0.80f
        val normGain = if (peak > 0.02f) (targetPeak / peak).coerceIn(0.35f, 3.2f) else 1f
        return ShortArray(n) { i ->
            val limited = AudioMixProcessor.softLimit(work[i] * normGain)
            (limited * 32767f).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    suspend fun play(
        type: SfxCueType,
        duckForVoiceover: Boolean = false,
        gainScale: Float = 1f
    ) {
        if (!isEnabled || volume <= 0.01f) return
        val pcm = pcmFor(type)
        if (pcm.isEmpty()) return
        val gain = (effectiveGain(hasVoiceover = duckForVoiceover, userVolume = volume) * gainScale)
            .coerceIn(0f, 1.35f)
        if (gain <= 0.01f) return
        withContext(Dispatchers.Default) {
            runCatching {
                val scaled = ShortArray(pcm.size) { i ->
                    val s = AudioMixProcessor.softLimit((pcm[i] / 32768f) * gain)
                    (s * 32767f).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }
                val byteCount = scaled.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteCount.coerceAtLeast(2048))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(scaled, 0, scaled.size)
                track.play()
                val sleepMs = ((scaled.size.toLong() * 1000L) / sampleRate) + 45L
                Thread.sleep(sleepMs)
                track.stop()
                track.release()
            }
        }
    }
}
