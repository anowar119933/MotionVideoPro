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
 * 100% Offline 11-Category Procedural Sound Effects (SFX) Engine running in device RAM.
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
            (0.26f + 0.34f * v).coerceIn(0f, 0.82f)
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
     * 2. Gentle 1-pole de-harshing low-pass filter on overly bright synthetic cues
     * 3. Smooth 8ms fade-in & 24ms fade-out (eliminates clicks/pops)
     * 4. Consistent peak normalization (-1.5 dBFS) with soft-knee limiting
     */
    private fun polishSfxPcm(raw: ShortArray, type: SfxCueType, sr: Int): ShortArray {
        if (raw.size < 32) return raw
        val n = raw.size
        val work = FloatArray(n)
        var sum = 0.0
        for (i in 0 until n) sum += raw[i]
        val dc = (sum / n).toFloat()

        // Determine gentle de-harshing alpha for bright/sharp cues
        val isBrightHarsh = when (type) {
            SfxCueType.TYPEWRITER,
            SfxCueType.KEYBOARD_TYPING,
            SfxCueType.PEN_WRITING,
            SfxCueType.PENCIL_SCRIBBLE,
            SfxCueType.CHALK_WRITING,
            SfxCueType.DATA_TELEMETRY,
            SfxCueType.DIGITAL_GLITCH,
            SfxCueType.SCIFI_BEEP,
            SfxCueType.WRONG_BUZZ,
            SfxCueType.ERROR_BEEP,
            SfxCueType.MEGAPHONE_FEEDBACK,
            SfxCueType.LIGHTNING_CRACK -> true
            else -> false
        }
        val lpAlpha = if (isBrightHarsh) 0.34f else 0.72f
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

        // Smooth edge fades (8ms in, 24ms out)
        val fadeInLen = ((sr * 8) / 1000).coerceIn(1, n / 4)
        val fadeOutLen = ((sr * 24) / 1000).coerceIn(1, n / 3)
        for (i in 0 until fadeInLen) {
            val g = i.toFloat() / fadeInLen
            work[i] *= g * g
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
