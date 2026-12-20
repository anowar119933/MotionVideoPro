package com.example.media

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.SfxCueType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * 100% Offline 11-Category Procedural Sound Effects (SFX) Engine running in device RAM.
 * Features:
 * - Lazy in-memory caching for all 115+ synthesized cues (instant startup, low RAM)
 * - Auto-Ducking Mixer: keeps SFX balanced at 20%–35% when voiceover audio is playing
 */
class SfxEngine {

    val sampleRate = 22050
    private val cache = ConcurrentHashMap<SfxCueType, ShortArray>()

    @Volatile
    var isEnabled: Boolean = true

    @Volatile
    var volume: Float = 0.75f

    /**
     * Auto-Ducking gain curve: when voiceover is present, scales user's slider cleanly into
     * 0.20..0.35 so voice narration stays crystal clear! When silent, allows full volume.
     */
    fun effectiveGain(hasVoiceover: Boolean, userVolume: Float = volume): Float {
        val v = userVolume.coerceIn(0f, 1f)
        if (v <= 0.01f) return 0f
        return if (hasVoiceover) {
            0.20f + 0.15f * v
        } else {
            v * 0.85f
        }
    }

    fun pcmFor(type: SfxCueType): ShortArray =
        cache.getOrPut(type) { SfxSynthesizers.synthesize(type, sampleRate) }

    suspend fun play(type: SfxCueType, duckForVoiceover: Boolean = false) {
        if (!isEnabled || volume <= 0.01f) return
        val pcm = pcmFor(type)
        if (pcm.isEmpty()) return
        val gain = effectiveGain(hasVoiceover = duckForVoiceover, userVolume = volume)
        withContext(Dispatchers.Default) {
            runCatching {
                val scaled = ShortArray(pcm.size) { i ->
                    (pcm[i] * gain).toInt()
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
