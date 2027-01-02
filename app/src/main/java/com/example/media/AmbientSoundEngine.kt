package com.example.media

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * 100% Offline Studio-Grade Procedural Cinema Ambient Sound Engine.
 * Synthesizes rich, multi-layered, realistic environment room-tones (Bangladesh village breeze
 * with koel/dove/cricket layers, tin-roof rain with distinct droplet plinks & distant rumble,
 * formant-modulated market chatter with soft distant rickshaw bell, city night Doppler traffic
 * sweeps, and crisp newsroom studio bed). Works in BOTH live preview (via [AmbientPreviewPlayer])
 * and hardware MP4 export (via [VideoExporter]).
 */
object AmbientSoundEngine {

    const val SAMPLE_RATE = 22050
    private const val LOOP_SECONDS = 8

    enum class AmbientType(val key: String, val labelBn: String) {
        NONE("none", "অ্যাম্বিয়েন্স বন্ধ"),
        VILLAGE_NATURE("village", "গ্রামের বাতাস ও পাখি"),
        SOFT_RAIN("rain", "বৃষ্টি ও টিনের চাল"),
        MARKET_MURMUR("market", "বাজারের বাস্তব আবহ"),
        CITY_NIGHT("city", "শহরের রাতের আবহ"),
        NEWSROOM_TONE("newsroom", "নিউজরুম/স্টুডিও টোন");

        companion object {
            fun fromKey(raw: String?): AmbientType {
                val k = raw?.trim()?.lowercase() ?: return NONE
                return entries.firstOrNull { it.key == k || it.name.equals(k, true) } ?: when {
                    k.contains("rain") || k.contains("বৃষ্টি") || k.contains("বর্ষা") -> SOFT_RAIN
                    k.contains("village") || k.contains("nature") || k.contains("forest") || k.contains("গ্রাম") || k.contains("পাখি") || k.contains("নদী") -> VILLAGE_NATURE
                    k.contains("market") || k.contains("bazaar") || k.contains("crowd") || k.contains("বাজার") || k.contains("দোকান") -> MARKET_MURMUR
                    k.contains("city") || k.contains("traffic") || k.contains("night") || k.contains("শহর") || k.contains("রাত") -> CITY_NIGHT
                    k.contains("news") || k.contains("studio") || k.contains("tech") || k.contains("সংবাদ") || k.contains("অফিস") -> NEWSROOM_TONE
                    else -> NONE
                }
            }

            fun detectForScene(text: String, explicitKey: String? = null): AmbientType {
                val explicit = fromKey(explicitKey)
                if (explicit != NONE) return explicit
                val h = text.lowercase()
                return when {
                    listOf("বৃষ্টি", "বর্ষা", "বজ্র", "ঝড়", "ঝড়", "rain", "storm").any { h.contains(it) } -> SOFT_RAIN
                    listOf("গ্রাম", "নদী", "মাঠ", "কৃষক", "ফসল", "পাহাড়", "পাহাড়", "পাখি", "কোকিল", "village", "river", "farm").any { h.contains(it) } -> VILLAGE_NATURE
                    listOf("বাজার", "হাট", "দোকান", "মিছিল", "জনসভা", "রিকশা", "market", "bazaar", "shop", "crowd").any { h.contains(it) } -> MARKET_MURMUR
                    listOf("শহর", "ট্রাফিক", "রাত", "রাস্তা", "মেট্রোরেল", "গাড়ি", "গাড়ি", "city", "night", "metro", "street").any { h.contains(it) } -> CITY_NIGHT
                    listOf("নির্বাচন", "সংবাদ", "ব্রেকিং", "অফিস", "এআই", "news", "election", "office", "studio").any { h.contains(it) } -> NEWSROOM_TONE
                    else -> NONE
                }
            }
        }
    }

    private val cache = HashMap<AmbientType, ShortArray>()

    fun pcmFor(type: AmbientType): ShortArray {
        if (type == AmbientType.NONE) return ShortArray(0)
        synchronized(cache) {
            cache[type]?.let { return it }
        }
        val samples = synthesize(type)
        synchronized(cache) {
            cache[type] = samples
        }
        return samples
    }

    private fun synthesize(type: AmbientType): ShortArray {
        val total = SAMPLE_RATE * LOOP_SECONDS
        val out = FloatArray(total)
        val rnd = Random(2027 + type.ordinal * 419)

        when (type) {
            AmbientType.VILLAGE_NATURE -> {
                // Layer 1: Organic rustling breeze through bamboo/mango leaves (pink-shaped noise)
                var b0 = 0f; var b1 = 0f; var b2 = 0f
                for (i in 0 until total) {
                    val white = rnd.nextFloat() * 2f - 1f
                    b0 = 0.997f * b0 + white * 0.029f
                    b1 = 0.985f * b1 + white * 0.032f
                    b2 = 0.950f * b2 + white * 0.048f
                    val pink = (b0 + b1 + b2) * 0.65f
                    val t = i.toFloat() / total
                    val gust = 0.45f + 0.35f * sin(2.0 * PI * t).toFloat() + 0.20f * sin(2.0 * PI * t * 3.0 + 0.7).toFloat()
                    out[i] += pink * gust * 0.42f
                }
                // Layer 2: Soft distant crickets shimmer (high warm trill)
                for (i in 0 until total) {
                    val t = i.toFloat() / SAMPLE_RATE
                    val gate = (sin(2.0 * PI * 3.2 * t).coerceAtLeast(0.0) * sin(2.0 * PI * 0.4 * t + 0.8).coerceAtLeast(0.0)).toFloat()
                    val cricket = sin(2.0 * PI * 4180.0 * t).toFloat() * gate
                    out[i] += cricket * 0.018f
                }
                // Layer 3: Authentic Bangladesh Koel rising dual-call ("ku-u... ku-U!")
                addKoelCall(out, (SAMPLE_RATE * 1.1f).toInt(), 980f, 1480f, 0.36f, 0.085f)
                addKoelCall(out, (SAMPLE_RATE * 1.68f).toInt(), 1060f, 1660f, 0.42f, 0.105f)
                // Layer 4: Morning Bulbul cheerful short notes
                addBirdChirp(out, (SAMPLE_RATE * 3.85f).toInt(), 2180f, 2940f, 0.11f, 0.075f)
                addBirdChirp(out, (SAMPLE_RATE * 4.00f).toInt(), 2620f, 3180f, 0.09f, 0.068f)
                addBirdChirp(out, (SAMPLE_RATE * 4.16f).toInt(), 2340f, 2860f, 0.12f, 0.070f)
                // Layer 5: Soft distant dove coo
                addDoveCoo(out, (SAMPLE_RATE * 6.0f).toInt(), 520f, 440f, 0.52f, 0.070f)
                addDoveCoo(out, (SAMPLE_RATE * 6.65f).toInt(), 490f, 420f, 0.46f, 0.060f)
            }

            AmbientType.SOFT_RAIN -> {
                // Layer 1: Realistic pink-filtered steady rain sheet
                var lp = 0f; var hpPrev = 0f; var mid = 0f
                for (i in 0 until total) {
                    val white = rnd.nextFloat() * 2f - 1f
                    lp = lp * 0.68f + white * 0.32f
                    val sheet = lp - hpPrev * 0.80f
                    hpPrev = lp
                    mid = mid * 0.94f + white * 0.06f
                    val swell = 0.78f + 0.22f * sin(2.0 * PI * i / total).toFloat()
                    out[i] += (sheet * 0.26f + mid * 0.14f) * swell
                }
                // Layer 2: Distinct randomized tin-roof & leaf raindrop plinks (টিনের চালে টুপটাপ!)
                val drops = 110
                for (d in 0 until drops) {
                    val pos = rnd.nextInt(0, total - 1800)
                    val freq = rnd.nextFloat() * 1900f + 780f
                    val amp = rnd.nextFloat() * 0.085f + 0.025f
                    val decay = rnd.nextFloat() * 65f + 45f
                    addRainDroplet(out, pos, freq, decay, amp)
                }
                // Layer 3: Soft distant rolling thunder rumble around 5.0s
                addDistantThunder(out, (SAMPLE_RATE * 4.4f).toInt(), 2.8f, 0.14f, rnd)
            }

            AmbientType.MARKET_MURMUR -> {
                // Layer 1: Three slowly shifting human vocal-formant bands (realistic crowd chatter bed)
                var f1 = 0f; var f2 = 0f; var f3 = 0f
                var v1 = 0f; var v2 = 0f; var v3 = 0f
                for (i in 0 until total) {
                    val t = i.toFloat() / SAMPLE_RATE
                    val white = rnd.nextFloat() * 2f - 1f
                    val mod1 = 0.55f + 0.45f * sin(2.0 * PI * 1.9 * t).toFloat()
                    val mod2 = 0.55f + 0.45f * sin(2.0 * PI * 2.7 * t + 1.1).toFloat()
                    val mod3 = 0.50f + 0.50f * sin(2.0 * PI * 3.8 * t + 2.3).toFloat()

                    val a1 = bandFilter(white, 340f, 0.08f, f1, v1).also { f1 = it.first; v1 = it.second }.first
                    val a2 = bandFilter(white, 690f, 0.10f, f2, v2).also { f2 = it.first; v2 = it.second }.first
                    val a3 = bandFilter(white, 1280f, 0.12f, f3, v3).also { f3 = it.first; v3 = it.second }.first
                    out[i] += (a1 * mod1 * 0.42f + a2 * mod2 * 0.34f + a3 * mod3 * 0.24f) * 0.65f
                }
                // Layer 2: Soft authentic distant rickshaw bell ("tring-tring!")
                addRickshawBell(out, (SAMPLE_RATE * 2.4f).toInt(), 2840f, 0.055f)
                addRickshawBell(out, (SAMPLE_RATE * 2.60f).toInt(), 2840f, 0.048f)
            }

            AmbientType.CITY_NIGHT -> {
                // Layer 1: Warm low urban air-hum bed
                var lp = 0f
                for (i in 0 until total) {
                    val t = i.toFloat() / SAMPLE_RATE
                    val white = rnd.nextFloat() * 2f - 1f
                    lp = lp * 0.965f + white * 0.035f
                    val cityHum = sin(2.0 * PI * 86.0 * t).toFloat() * 0.05f + sin(2.0 * PI * 129.0 * t).toFloat() * 0.025f
                    out[i] += lp * 0.36f + cityHum
                }
                // Layer 2: Two smooth Doppler-like distant passing vehicle whooshes
                addTrafficPassBy(out, (SAMPLE_RATE * 1.2f).toInt(), 2.6f, 0.15f, rnd)
                addTrafficPassBy(out, (SAMPLE_RATE * 4.8f).toInt(), 2.4f, 0.12f, rnd)
                // Layer 3: Subtle night cricket depth
                for (i in 0 until total) {
                    val t = i.toFloat() / SAMPLE_RATE
                    val gate = sin(2.0 * PI * 2.6 * t + 0.5).coerceAtLeast(0.0).toFloat()
                    out[i] += sin(2.0 * PI * 4420.0 * t).toFloat() * gate * 0.012f
                }
            }

            AmbientType.NEWSROOM_TONE -> {
                // Layer 1: Clean broadcast studio air room tone
                var lp = 0f
                for (i in 0 until total) {
                    val t = i.toFloat() / SAMPLE_RATE
                    val white = rnd.nextFloat() * 2f - 1f
                    lp = lp * 0.94f + white * 0.06f
                    val warmPad = sin(2.0 * PI * 110.0 * t).toFloat() * 0.028f + sin(2.0 * PI * 165.0 * t).toFloat() * 0.018f
                    out[i] += lp * 0.16f + warmPad
                }
                // Layer 2: Subtle broadcast clock pulse every 1.0s (soft, tension-building documentary bed)
                for (sec in 0 until LOOP_SECONDS) {
                    addSoftTick(out, sec * SAMPLE_RATE, if (sec % 2 == 0) 1450f else 1180f, if (sec % 2 == 0) 0.036f else 0.024f)
                }
            }

            AmbientType.NONE -> Unit
        }

        // Seamless crossfade loop seam (0.35s) so continuous playback never clicks or pops
        val fade = (SAMPLE_RATE * 0.35f).toInt().coerceAtMost(total / 4)
        for (i in 0 until fade) {
            val f = i.toFloat() / fade
            val tailIdx = total - fade + i
            out[tailIdx] = out[tailIdx] * (1f - f) + out[i] * f
        }

        // Warm analog soft-limiter so peaks sound natural & cohesive
        val pcm = ShortArray(total)
        for (i in 0 until total) {
            val soft = tanh((out[i] * 1.15f).toDouble()).toFloat()
            pcm[i] = (soft.coerceIn(-0.98f, 0.98f) * 32767f).toInt().toShort()
        }
        return pcm
    }

    private fun bandFilter(x: Float, centerHz: Float, q: Float, prevLp: Float, prevBp: Float): Pair<Float, Float> {
        val f = (2f * sin(PI * centerHz / SAMPLE_RATE)).toFloat().coerceIn(0.01f, 0.85f)
        val hp = x - prevLp - q * prevBp
        val bp = f * hp + prevBp
        val lp = f * bp + prevLp
        return Pair(bp, lp)
    }

    private fun addKoelCall(buf: FloatArray, startIdx: Int, f1: Float, f2: Float, durSec: Float, amp: Float) {
        val len = (SAMPLE_RATE * durSec).toInt()
        var phase = 0.0
        for (i in 0 until len) {
            val idx = startIdx + i
            if (idx !in buf.indices) break
            val p = i.toFloat() / len
            val env = sin(PI * p).toFloat() * (0.85f + 0.15f * sin(2.0 * PI * 9.0 * p).toFloat())
            val hz = f1 + (f2 - f1) * p * p
            phase += 2.0 * PI * hz / SAMPLE_RATE
            val wave = sin(phase).toFloat() * 0.82f + sin(phase * 2.0).toFloat() * 0.18f
            buf[idx] += wave * env * amp
        }
    }

    private fun addBirdChirp(buf: FloatArray, startIdx: Int, startHz: Float, endHz: Float, durSec: Float, amp: Float) {
        val len = (SAMPLE_RATE * durSec).toInt()
        var phase = 0.0
        for (i in 0 until len) {
            val idx = startIdx + i
            if (idx !in buf.indices) break
            val p = i.toFloat() / len
            val env = sin(PI * p).toFloat()
            val hz = startHz + (endHz - startHz) * p
            phase += 2.0 * PI * hz / SAMPLE_RATE
            buf[idx] += sin(phase).toFloat() * env * amp
        }
    }

    private fun addDoveCoo(buf: FloatArray, startIdx: Int, startHz: Float, endHz: Float, durSec: Float, amp: Float) {
        val len = (SAMPLE_RATE * durSec).toInt()
        var phase = 0.0
        for (i in 0 until len) {
            val idx = startIdx + i
            if (idx !in buf.indices) break
            val p = i.toFloat() / len
            val env = sin(PI * p).toFloat() * (0.75f + 0.25f * sin(2.0 * PI * 6.5 * p).toFloat())
            val hz = startHz + (endHz - startHz) * p
            phase += 2.0 * PI * hz / SAMPLE_RATE
            buf[idx] += (sin(phase).toFloat() * 0.9f + sin(phase * 2.0).toFloat() * 0.1f) * env * amp
        }
    }

    private fun addRainDroplet(buf: FloatArray, startIdx: Int, freq: Float, decayRate: Float, amp: Float) {
        val len = (SAMPLE_RATE * 0.065f).toInt()
        var phase = 0.0
        for (i in 0 until len) {
            val idx = startIdx + i
            if (idx !in buf.indices) break
            val t = i.toFloat() / SAMPLE_RATE
            val env = exp((-t * decayRate).toDouble()).toFloat() * (1f - exp((-t * 480f).toDouble()).toFloat())
            val pitch = freq * (1f + 0.22f * env)
            phase += 2.0 * PI * pitch / SAMPLE_RATE
            buf[idx] += sin(phase).toFloat() * env * amp
        }
    }

    private fun addDistantThunder(buf: FloatArray, startIdx: Int, durSec: Float, amp: Float, rnd: Random) {
        val len = (SAMPLE_RATE * durSec).toInt()
        var lp1 = 0f; var lp2 = 0f
        for (i in 0 until len) {
            val idx = startIdx + i
            if (idx !in buf.indices) break
            val p = i.toFloat() / len
            val env = sin(PI * p).toFloat() * (0.65f + 0.35f * sin(2.0 * PI * 4.5 * p).toFloat())
            val white = rnd.nextFloat() * 2f - 1f
            lp1 = lp1 * 0.985f + white * 0.015f
            lp2 = lp2 * 0.965f + lp1 * 0.035f
            buf[idx] += lp2 * env * amp * 4.8f
        }
    }

    private fun addRickshawBell(buf: FloatArray, startIdx: Int, freq: Float, amp: Float) {
        val len = (SAMPLE_RATE * 0.19f).toInt()
        var p1 = 0.0; var p2 = 0.0
        for (i in 0 until len) {
            val idx = startIdx + i
            if (idx !in buf.indices) break
            val t = i.toFloat() / SAMPLE_RATE
            val env = exp((-t * 16.0)).toFloat()
            p1 += 2.0 * PI * freq / SAMPLE_RATE
            p2 += 2.0 * PI * (freq * 2.03) / SAMPLE_RATE
            buf[idx] += (sin(p1).toFloat() * 0.7f + sin(p2).toFloat() * 0.3f) * env * amp
        }
    }

    private fun addTrafficPassBy(buf: FloatArray, startIdx: Int, durSec: Float, amp: Float, rnd: Random) {
        val len = (SAMPLE_RATE * durSec).toInt()
        var lp = 0f
        for (i in 0 until len) {
            val idx = startIdx + i
            if (idx !in buf.indices) break
            val p = i.toFloat() / len
            val bell = sin(PI * p).toFloat()
            val coeff = 0.94f - bell * 0.14f
            val white = rnd.nextFloat() * 2f - 1f
            lp = lp * coeff + white * (1f - coeff)
            buf[idx] += lp * bell * bell * amp
        }
    }

    private fun addSoftTick(buf: FloatArray, startIdx: Int, freq: Float, amp: Float) {
        val len = (SAMPLE_RATE * 0.032f).toInt()
        var phase = 0.0
        for (i in 0 until len) {
            val idx = startIdx + i
            if (idx !in buf.indices) break
            val t = i.toFloat() / SAMPLE_RATE
            val env = exp((-t * 140.0)).toFloat()
            phase += 2.0 * PI * freq / SAMPLE_RATE
            buf[idx] += sin(phase).toFloat() * env * amp
        }
    }
}

/**
 * Lightweight live preview player for [AmbientSoundEngine] loops using AudioTrack.
 * Mirrors [BgmEngine] lifecycle (startLoop, updateScene, stopLoop, release) with smooth
 * voice-aware auto-ducking so users hear real environment sound right inside the app preview!
 */
class AmbientPreviewPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var playJob: Job? = null
    @Volatile var isEnabled: Boolean = true
    @Volatile private var targetType: AmbientSoundEngine.AmbientType = AmbientSoundEngine.AmbientType.NONE
    @Volatile private var voiceAmplitude: Float = 0f
    @Volatile private var hasVoiceover: Boolean = false

    fun updateScene(text: String, explicitAmbienceKey: String?, hasVoice: Boolean, voiceAmp: Float) {
        targetType = if (isEnabled) AmbientSoundEngine.AmbientType.detectForScene(text, explicitAmbienceKey)
        else AmbientSoundEngine.AmbientType.NONE
        hasVoiceover = hasVoice
        voiceAmplitude = voiceAmp.coerceIn(0f, 1f)
    }

    fun startLoop() {
        if (!isEnabled || playJob?.isActive == true) return
        playJob = scope.launch {
            var track: AudioTrack? = null
            var activeType: AmbientSoundEngine.AmbientType = AmbientSoundEngine.AmbientType.NONE
            var cursor = 0
            val chunkSize = 1024
            val scaledBuf = ShortArray(chunkSize)

            try {
                while (isActive && isEnabled) {
                    val desired = targetType
                    if (desired == AmbientSoundEngine.AmbientType.NONE) {
                        delay(120)
                        continue
                    }
                    if (track == null || desired != activeType) {
                        activeType = desired
                        cursor = 0
                        if (track == null) {
                            val minBuf = AudioTrack.getMinBufferSize(
                                AmbientSoundEngine.SAMPLE_RATE,
                                AudioFormat.CHANNEL_OUT_MONO,
                                AudioFormat.ENCODING_PCM_16BIT
                            ).coerceAtLeast(chunkSize * 4)
                            track = AudioTrack.Builder()
                                .setAudioAttributes(
                                    AudioAttributes.Builder()
                                        .setUsage(AudioAttributes.USAGE_MEDIA)
                                        .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                        .build()
                                )
                                .setAudioFormat(
                                    AudioFormat.Builder()
                                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                        .setSampleRate(AmbientSoundEngine.SAMPLE_RATE)
                                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                        .build()
                                )
                                .setBufferSizeInBytes(minBuf)
                                .setTransferMode(AudioTrack.MODE_STREAM)
                                .build()
                            track.play()
                        }
                    }

                    val pcm = AmbientSoundEngine.pcmFor(activeType)
                    if (pcm.isEmpty()) {
                        delay(120)
                        continue
                    }
                    val baseGain = if (hasVoiceover) 0.14f else 0.28f
                    val duck = if (hasVoiceover) (1f - (voiceAmplitude * 0.58f)).coerceIn(0.32f, 1f) else 1f
                    val g = baseGain * duck
                    for (i in 0 until chunkSize) {
                        val s = pcm[cursor]
                        scaledBuf[i] = (s * g).toInt().coerceIn(-32767, 32767).toShort()
                        cursor++
                        if (cursor >= pcm.size) cursor = 0
                    }
                    track?.write(scaledBuf, 0, chunkSize)
                }
            } catch (_: Throwable) {
                // Swallow safely if audio device is unavailable (e.g. headless/test env)
            } finally {
                runCatching {
                    track?.pause()
                    track?.flush()
                    track?.release()
                }
            }
        }
    }

    fun stopLoop() {
        playJob?.cancel()
        playJob = null
    }

    fun release() {
        stopLoop()
        scope.cancel()
    }
}
