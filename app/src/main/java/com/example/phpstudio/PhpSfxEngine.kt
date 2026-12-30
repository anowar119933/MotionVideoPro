package com.example.phpstudio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Offline 44.1kHz 16-bit mono PCM synthesizer for the 13 exact motion_video.php SFX cues.
 * Zero external audio assets required. Used for both live preview (AudioTrack) and MP4 export mixing.
 */
object PhpSfxEngine {

    const val SAMPLE_RATE = 44100

    private val pcmCache = ConcurrentHashMap<PhpStudioSfx, ShortArray>()
    private val floatCache = ConcurrentHashMap<PhpStudioSfx, FloatArray>()

    fun getOrSynthesizeFloat(sfx: PhpStudioSfx): FloatArray {
        return floatCache.getOrPut(sfx) { synthesizeFloat(sfx) }
    }

    fun getOrSynthesizePcm16(sfx: PhpStudioSfx): ShortArray {
        return pcmCache.getOrPut(sfx) {
            val f = getOrSynthesizeFloat(sfx)
            ShortArray(f.size) { i ->
                (f[i].coerceIn(-1f, 1f) * 32767f).toInt().toShort()
            }
        }
    }

    /**
     * Mixes an exact 44.1kHz SFX into an interleaved PCM float buffer ([channels] = 1 or 2).
     */
    fun mixIntoFloatBuffer(
        mixBuffer: FloatArray,
        sampleRate: Int,
        offsetFrames: Int,
        sfx: PhpStudioSfx,
        gain: Float = 0.38f,
        channels: Int = 2
    ) {
        if (offsetFrames < 0 || mixBuffer.isEmpty()) return
        val src = getOrSynthesizeFloat(sfx)
        val totalFrames = mixBuffer.size / channels
        val ratio = SAMPLE_RATE.toFloat() / sampleRate.toFloat()
        val outLen = (src.size / ratio).toInt()
        for (i in 0 until outLen) {
            val dstFrame = offsetFrames + i
            if (dstFrame >= totalFrames) break
            val srcIdx = (i * ratio).toInt().coerceIn(0, src.lastIndex)
            val s = src[srcIdx] * gain
            val base = dstFrame * channels
            if (channels == 2) {
                mixBuffer[base] = (mixBuffer[base] + s).coerceIn(-1f, 1f)
                mixBuffer[base + 1] = (mixBuffer[base + 1] + s).coerceIn(-1f, 1f)
            } else {
                mixBuffer[base] = (mixBuffer[base] + s).coerceIn(-1f, 1f)
            }
        }
    }

    /**
     * Plays an exact 44.1kHz 16-bit mono SFX immediately via AudioTrack on a background dispatcher.
     */
    suspend fun play(
        sfx: PhpStudioSfx,
        volume: Float = 0.65f,
        duckForVoiceover: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val pcm = getOrSynthesizePcm16(sfx)
        val effectiveVol = (if (duckForVoiceover) volume * 0.62f else volume).coerceIn(0.05f, 1f)
        val byteSize = pcm.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteSize)
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        }.getOrNull() ?: return@withContext

        runCatching {
            track.write(pcm, 0, pcm.size)
            track.setVolume(effectiveVol)
            track.play()
            val waitMs = ((pcm.size.toFloat() / SAMPLE_RATE) * 1000f).toLong() + 45L
            kotlinx.coroutines.delay(waitMs)
        }
        runCatching {
            track.stop()
            track.release()
        }
    }

    private fun synthesizeFloat(sfx: PhpStudioSfx): FloatArray {
        val n = (sfx.durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1024)
        val out = FloatArray(n)
        val sr = SAMPLE_RATE.toFloat()
        val rng = Random(sfx.key.hashCode())
        var lpState = 0f
        var hpPrevX = 0f
        var hpPrevY = 0f
        var phase = 0.0
        var phase2 = 0.0

        for (i in 0 until n) {
            val t = i / sr
            val u = i.toFloat() / n.toFloat()
            val sample = when (sfx) {
                PhpStudioSfx.TITLE_IN -> {
                    // Punchy sub-boom + bright harmonic rise
                    val freq = 140.0 * exp(-t * 5.2) + 52.0
                    phase += 2.0 * PI * freq / sr
                    phase2 += 2.0 * PI * (320.0 + 480.0 * u) / sr
                    val boom = sin(phase).toFloat() * exp(-t * 8.5f) * 0.72f
                    val gleam = sin(phase2).toFloat() * sin(u * PI.toFloat()) * exp(-t * 4.8f) * 0.34f
                    val noise = (rng.nextFloat() * 2f - 1f) * exp(-t * 18f) * 0.16f
                    tanh((boom + gleam + noise).toDouble()).toFloat() * 0.85f
                }

                PhpStudioSfx.CARD_IN -> {
                    // Smooth glass card slide + soft thump
                    val freq = 260.0 + 180.0 * sin(u * PI * 0.65)
                    phase += 2.0 * PI * freq / sr
                    val white = rng.nextFloat() * 2f - 1f
                    val cut = 0.06f + 0.25f * sin(u * PI.toFloat())
                    lpState += cut * (white - lpState)
                    val air = lpState * sin(u * PI.toFloat()) * 0.48f
                    val body = sin(phase).toFloat() * exp(-t * 12f) * 0.40f
                    (air + body) * 0.78f
                }

                PhpStudioSfx.BADGE_POP -> {
                    // Snappy upward bubble pop
                    val freq = 280.0 + 680.0 * (1.0 - exp(-t * 28.0))
                    phase += 2.0 * PI * freq / sr
                    val env = exp(-t * 20f) * (1f - exp(-t * 180f))
                    sin(phase).toFloat() * env * 0.82f
                }

                PhpStudioSfx.CORRECT -> {
                    // Crisp dual-tone major chime (C6 -> E6 -> G6)
                    val f1 = 1046.50
                    val f2 = 1318.51
                    val f3 = 1567.98
                    val e1 = exp(-t * 6.0f) * (1f - exp(-t * 220f))
                    val e2 = if (t > 0.075f) exp(-(t - 0.075f) * 5.2f) * (1f - exp(-(t - 0.075f) * 200f)) else 0f
                    val e3 = if (t > 0.145f) exp(-(t - 0.145f) * 4.5f) * (1f - exp(-(t - 0.145f) * 200f)) else 0f
                    (sin(2.0 * PI * f1 * t).toFloat() * e1 * 0.36f +
                        sin(2.0 * PI * f2 * t).toFloat() * e2 * 0.36f +
                        sin(2.0 * PI * f3 * t).toFloat() * e3 * 0.34f) * 0.88f
                }

                PhpStudioSfx.WRONG -> {
                    // Low unmistakable warning double buzz
                    val env = when {
                        t < 0.19f -> (1f - exp(-t * 160f)) * exp(-t * 5.5f)
                        t in 0.22f..0.46f -> (1f - exp(-(t - 0.22f) * 160f)) * exp(-(t - 0.22f) * 6.2f)
                        else -> 0f
                    }
                    val f = if (t < 0.21f) 165.0 else 138.0
                    phase += 2.0 * PI * f / sr
                    val saw = ((phase / (2.0 * PI)) % 1.0 * 2.0 - 1.0).toFloat()
                    val tone = sin(phase).toFloat() * 0.52f + saw * 0.32f
                    lpState += 0.20f * (tone - lpState)
                    lpState * env * 0.85f
                }

                PhpStudioSfx.POP -> {
                    val freq = 190.0 + 420.0 * exp(-t * 32.0)
                    phase += 2.0 * PI * freq / sr
                    val env = exp(-t * 28f) * (1f - exp(-t * 320f))
                    sin(phase).toFloat() * env * 0.82f
                }

                PhpStudioSfx.UI_CLICK -> {
                    // Tight tactile capacitor click
                    val white = rng.nextFloat() * 2f - 1f
                    hpPrevY = 0.84f * (hpPrevY + white - hpPrevX)
                    hpPrevX = white
                    val clickEnv = exp(-t * 85f)
                    val ping = sin(2.0 * PI * 1450.0 * t).toFloat() * exp(-t * 55f)
                    (hpPrevY * 0.35f * clickEnv + ping * 0.60f) * 0.78f
                }

                PhpStudioSfx.TRANSITION_SWOOSH -> {
                    // Filtered stereo-feeling air sweep
                    val white = rng.nextFloat() * 2f - 1f
                    val sweep = sin(u * PI.toFloat())
                    val cut = 0.04f + 0.34f * sweep
                    lpState += cut * (white - lpState)
                    val sub = sin(2.0 * PI * (95.0 + 130.0 * sweep) * t).toFloat() * sweep * 0.16f
                    (lpState * sweep * 0.92f + sub).coerceIn(-0.9f, 0.9f)
                }

                PhpStudioSfx.DRAW_SKETCH -> {
                    // Subtle pencil/marker stroke texture
                    val white = rng.nextFloat() * 2f - 1f
                    hpPrevY = 0.78f * (hpPrevY + white - hpPrevX)
                    hpPrevX = white
                    val flutter = 0.55f + 0.45f * sin(2.0 * PI * 22.0 * t).toFloat()
                    val env = sin(u * PI.toFloat()) * flutter
                    lpState += 0.32f * (hpPrevY - lpState)
                    lpState * env * 0.58f
                }

                PhpStudioSfx.ARROW_WHOOSH -> {
                    // Fast zippy upward arrow whoosh
                    val white = rng.nextFloat() * 2f - 1f
                    val cut = 0.05f + 0.45f * u * u
                    lpState += cut * (white - lpState)
                    phase += 2.0 * PI * (240.0 + 960.0 * u * u) / sr
                    val env = sin(u * PI.toFloat())
                    (lpState * 0.68f + sin(phase).toFloat() * 0.25f) * env * 0.85f
                }

                PhpStudioSfx.SHIMMER -> {
                    // Sparkling glassy arpeggio shimmer
                    val freqs = doubleArrayOf(1318.5, 1568.0, 1975.5, 2637.0, 3136.0)
                    var sum = 0f
                    freqs.forEachIndexed { idx, f ->
                        val start = idx * 0.055f
                        if (t >= start) {
                            val dt = t - start
                            val e = exp(-dt * 5.0f) * (1f - exp(-dt * 120f))
                            sum += sin(2.0 * PI * f * dt).toFloat() * e * 0.20f
                        }
                    }
                    sum * 0.92f
                }

                PhpStudioSfx.MOUSE_CLICK -> {
                    // Authentic double-impulse mouse button down + release click
                    val down = exp(-t * 140f) * sin(2.0 * PI * 2100.0 * t).toFloat()
                    val up = if (t > 0.052f) exp(-(t - 0.052f) * 160f) * sin(2.0 * PI * 1650.0 * (t - 0.052f)).toFloat() * 0.65f else 0f
                    val noise = (rng.nextFloat() * 2f - 1f) * (exp(-t * 210f) + if (t > 0.052f) exp(-(t - 0.052f) * 230f) * 0.5f else 0f)
                    (down * 0.5f + up * 0.5f + noise * 0.25f) * 0.86f
                }

                PhpStudioSfx.TICK -> {
                    // Crisp wooden/digital metronome tick
                    val env = exp(-t * 90f)
                    val tone = sin(2.0 * PI * 1850.0 * t).toFloat() * 0.62f +
                        sin(2.0 * PI * 3700.0 * t).toFloat() * 0.28f
                    tone * env * 0.72f
                }
            }
            // Anti-click micro fade-in/out
            val fadeIn = (i / 48f).coerceAtMost(1f)
            val fadeOut = ((n - 1 - i) / 96f).coerceAtMost(1f)
            out[i] = (sample * fadeIn * fadeOut).coerceIn(-0.98f, 0.98f)
        }
        return out
    }
}
