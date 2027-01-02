package com.example.media

import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * 100% Offline Procedural Cinema Ambient Sound Bed Engine.
 * Synthesizes ultra-subtle, realistic environment room-tones (village breeze & distant birds,
 * soft rain, distant market murmur, city night hum, newsroom tone) mixed beneath voice & BGM
 * during MP4 export so scenes sound grounded and alive even with eyes closed.
 */
object AmbientSoundEngine {

    const val SAMPLE_RATE = 22050
    private const val LOOP_SECONDS = 6

    enum class AmbientType(val key: String, val labelBn: String) {
        NONE("none", "অ্যাম্বিয়েন্স বন্ধ"),
        VILLAGE_NATURE("village", "গ্রামের বাতাস ও পাখি"),
        SOFT_RAIN("rain", "হালকা বৃষ্টির শব্দ"),
        MARKET_MURMUR("market", "বাজারের হালকা কোলাহল"),
        CITY_NIGHT("city", "শহরের রাতের আবহ"),
        NEWSROOM_TONE("newsroom", "নিউজরুম/স্টুডিও টোন");

        companion object {
            fun fromKey(raw: String?): AmbientType {
                val k = raw?.trim()?.lowercase() ?: return NONE
                return entries.firstOrNull { it.key == k || it.name.equals(k, true) } ?: when {
                    k.contains("rain") || k.contains("বৃষ্টি") -> SOFT_RAIN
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
                    listOf("বৃষ্টি", "বর্ষা", "rain", "storm").any { h.contains(it) } -> SOFT_RAIN
                    listOf("গ্রাম", "নদী", "মাঠ", "কৃষক", "ফসল", "পাহাড়", "পাহাড়", "পাখি", "village", "river", "farm").any { h.contains(it) } -> VILLAGE_NATURE
                    listOf("বাজার", "হাট", "দোকান", "মিছিল", "জনসভা", "market", "bazaar", "shop", "crowd").any { h.contains(it) } -> MARKET_MURMUR
                    listOf("শহর", "ট্রাফিক", "রাত", "রাস্তা", "মেট্রোরেল", "city", "night", "metro", "street").any { h.contains(it) } -> CITY_NIGHT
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
        val rnd = Random(1009 + type.ordinal * 313)

        when (type) {
            AmbientType.VILLAGE_NATURE -> {
                // Soft rustling wind bed (double low-pass filtered noise)
                var lp1 = 0f
                var lp2 = 0f
                for (i in 0 until total) {
                    val white = rnd.nextFloat() * 2f - 1f
                    lp1 = lp1 * 0.96f + white * 0.04f
                    lp2 = lp2 * 0.92f + lp1 * 0.08f
                    val breeze = 0.55f + 0.45f * sin(2.0 * PI * i / total).toFloat()
                    out[i] = lp2 * breeze * 0.45f
                }
                // Two subtle distant bird chirps inside the 6-second loop
                addBirdChirp(out, (SAMPLE_RATE * 1.4f).toInt(), 2150f, 2680f, 0.14f, 0.12f)
                addBirdChirp(out, (SAMPLE_RATE * 4.2f).toInt(), 1920f, 2410f, 0.11f, 0.09f)
            }
            AmbientType.SOFT_RAIN -> {
                var lp = 0f
                var hpPrev = 0f
                for (i in 0 until total) {
                    val white = rnd.nextFloat() * 2f - 1f
                    lp = lp * 0.72f + white * 0.28f
                    val gentleHp = lp - hpPrev * 0.85f
                    hpPrev = lp
                    val swell = 0.82f + 0.18f * sin(2.0 * PI * i / total).toFloat()
                    out[i] = gentleHp * swell * 0.32f
                }
            }
            AmbientType.MARKET_MURMUR -> {
                var lp1 = 0f
                var lp2 = 0f
                for (i in 0 until total) {
                    val white = rnd.nextFloat() * 2f - 1f
                    lp1 = lp1 * 0.94f + white * 0.06f
                    lp2 = lp2 * 0.88f + lp1 * 0.12f
                    val ebb = 0.68f + 0.32f * sin(2.0 * PI * i * 2.0 / total).toFloat()
                    out[i] = lp2 * ebb * 0.42f
                }
            }
            AmbientType.CITY_NIGHT -> {
                var lp = 0f
                for (i in 0 until total) {
                    val t = i.toFloat() / SAMPLE_RATE
                    val white = rnd.nextFloat() * 2f - 1f
                    lp = lp * 0.97f + white * 0.03f
                    val hum = sin(2.0 * PI * 92.0 * t).toFloat() * 0.06f
                    out[i] = (lp * 0.35f + hum) * 0.42f
                }
            }
            AmbientType.NEWSROOM_TONE -> {
                var lp = 0f
                for (i in 0 until total) {
                    val t = i.toFloat() / SAMPLE_RATE
                    val white = rnd.nextFloat() * 2f - 1f
                    lp = lp * 0.95f + white * 0.05f
                    val air = sin(2.0 * PI * 120.0 * t).toFloat() * 0.035f
                    out[i] = (lp * 0.22f + air) * 0.38f
                }
            }
            AmbientType.NONE -> Unit
        }

        // Crossfade loop seam (last 0.25s -> start) so looping is seamless without clicks
        val fade = (SAMPLE_RATE * 0.25f).toInt().coerceAtMost(total / 4)
        for (i in 0 until fade) {
            val f = i.toFloat() / fade
            val tailIdx = total - fade + i
            val blended = out[tailIdx] * (1f - f) + out[i] * f
            out[tailIdx] = blended
        }

        val pcm = ShortArray(total)
        for (i in 0 until total) {
            pcm[i] = (out[i].coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
        return pcm
    }

    private fun addBirdChirp(
        buf: FloatArray,
        startIdx: Int,
        startHz: Float,
        endHz: Float,
        durationSec: Float,
        amp: Float
    ) {
        val len = (SAMPLE_RATE * durationSec).toInt()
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
}
