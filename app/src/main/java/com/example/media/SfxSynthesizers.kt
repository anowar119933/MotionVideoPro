package com.example.media

import com.example.data.SfxCueType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * High-precision offline procedural DSP synthesizer for the 100 studio-grade
 * short (0.5s / 1.0s) Promo/Ad, UI/Tech, Sci-Fi/Glitch, and Gaming SFX.
 * Runs 100% locally in RAM at 22,050 Hz mono 16-bit PCM.
 */
internal object SfxSynthesizers {

    fun synthesize(type: SfxCueType, sr: Int): ShortArray = when (type) {
        // === 1. Promo & Ad: Whooshes & Transitions (01–20) ===
        SfxCueType.FAST_AIR_WHOOSH -> svfNoiseSweep(sr, 0.5f, 380f, 3800f, 0.42f, 2.2f, 0.16f, 0.42f, 101)
        SfxCueType.WHIP_PAN_SWOOSH -> whipPan(sr, 0.5f, 102)
        SfxCueType.SUB_WHOOSH -> subWhoosh(sr, 1.0f, 103)
        SfxCueType.REVERSE_WHOOSH -> svfNoiseSweep(sr, 0.5f, 240f, 4400f, 0.80f, 2.8f, 0.04f, 0.96f, 104, reverse = true)
        SfxCueType.SOFT_SILK_SWISH -> svfNoiseSweep(sr, 0.5f, 650f, 2200f, 0.48f, 1.2f, 0.25f, 0.52f, 105)
        SfxCueType.ZOOM_IN_SWEEP -> pitchNoiseSweep(sr, 0.5f, 160.0, 1450.0, 0.30f, 500f, 3200f, rising = true, seed = 106)
        SfxCueType.ZOOM_OUT_SWEEP -> pitchNoiseSweep(sr, 0.5f, 1420.0, 145.0, 0.30f, 3200f, 450f, rising = false, seed = 107)
        SfxCueType.PAPER_FLICK -> paperFlick(sr, 0.5f, 108)
        SfxCueType.AIR_BURST -> airBurst(sr, 0.5f, 109)
        SfxCueType.DOUBLE_SWISH -> doubleSwish(sr, 1.0f, 110)
        SfxCueType.SHIMMER_WHOOSH -> shimmerWhoosh(sr, 1.0f, 111)
        SfxCueType.METAL_SWISH -> metalSwish(sr, 0.5f, 112)
        SfxCueType.SNAPPY_WIPE -> svfNoiseSweep(sr, 0.5f, 520f, 4600f, 0.32f, 3.0f, 0.14f, 0.34f, 113)
        SfxCueType.BASS_GLIDE -> bassGlide(sr, 1.0f, 114)
        SfxCueType.STATIC_WHOOSH -> svfNoiseSweep(sr, 0.5f, 1400f, 5200f, 0.42f, 1.6f, 0.18f, 0.44f, 115)
        SfxCueType.LIGHT_LEAK_SWEEP -> lightLeakSweep(sr, 1.0f, 116)
        SfxCueType.QUICK_REWIND -> quickRewind(sr, 0.5f, 117)
        SfxCueType.REVERSE_CYMBAL_SHORT -> reverseCymbal(sr, 1.0f, 118)
        SfxCueType.SNAP_TRANSITION -> snapTransition(sr, 0.5f, 119)
        SfxCueType.VELOCITY_WHOOSH -> svfNoiseSweep(sr, 0.5f, 220f, 5400f, 0.36f, 3.4f, 0.12f, 0.38f, 120)

        // === 2. Promo & Ad: Reveals, Impacts & Hits (21–40) ===
        SfxCueType.SUB_BASS_DROP -> subBassDrop(sr, 1.0f, 128.0, 34.0, 2.8)
        SfxCueType.CLEAN_LOGO_BOOM -> cleanLogoBoom(sr, 1.0f, 122)
        SfxCueType.SOFT_THUD -> punchHit(sr, 0.5f, 125.0, 44.0, 12.0, 0.10f, 123)
        SfxCueType.PUNCHY_KICK_HIT -> punchHit(sr, 0.5f, 175.0, 48.0, 18.0, 0.28f, 124)
        SfxCueType.GLASS_CHIME -> fmBell(sr, 1.0f, 1318.5, 2.756, 3.2, shimmer = true)
        SfxCueType.SPARKLE_DING -> sparkleDing(sr, 1.0f, 126)
        SfxCueType.BUBBLE_POP -> bubblePop(sr, 0.5f, 280.0, 920.0, 20.0)
        SfxCueType.CORK_POP -> corkPop(sr, 0.5f, 128)
        SfxCueType.CAMERA_SHUTTER -> cameraShutter(sr, 0.5f, 129)
        SfxCueType.FLASH_CHARGE_POP -> flashChargePop(sr, 0.5f, 130)
        SfxCueType.CASH_REGISTER_DING -> cashRegisterDing(sr, 1.0f)
        SfxCueType.COIN_FLIP_PING -> coinFlipPing(sr, 0.5f, 132)
        SfxCueType.SUCCESS_CHIME -> twoNoteChordChime(sr, 1.0f, 523.25, 659.25, 783.99, 1046.5)
        SfxCueType.DRAMATIC_HIT_SHORT -> dramaticBraamHit(sr, 1.0f, 110.0, bright = true, seed = 134)
        SfxCueType.WOODBLOCK_KNOCK -> woodblockKnock(sr, 0.5f, 760.0)
        SfxCueType.GLASS_CLINK -> fmBell(sr, 0.5f, 2480.0, 2.41, 14.0, shimmer = false)
        SfxCueType.BALLOON_POP -> balloonPop(sr, 0.5f, 137)
        SfxCueType.STAMP_SLAM -> stampSlam(sr, 0.5f, 138)
        SfxCueType.CRISP_CLAP -> crispClap(sr, 0.5f, 139)
        SfxCueType.CINEMATIC_SLAM -> cinematicSlam(sr, 1.0f, 140)

        // === 3. Tech, UI & HUD Clicks (41–60) ===
        SfxCueType.UI_TAP_CLEAN -> uiTap(sr, 0.5f, 680.0, 420.0, 38.0)
        SfxCueType.MOUSE_CLICK_CRISP -> mouseClick(sr, 0.5f, doubleTap = false, seed = 142)
        SfxCueType.DOUBLE_CLICK -> mouseClick(sr, 0.5f, doubleTap = true, seed = 143)
        SfxCueType.TOGGLE_SWITCH_ON -> toggleSwitch(sr, 0.5f, rising = true, seed = 144)
        SfxCueType.TOGGLE_SWITCH_OFF -> toggleSwitch(sr, 0.5f, rising = false, seed = 145)
        SfxCueType.SOFT_TICK -> softTick(sr, 0.5f, 1650.0, 146)
        SfxCueType.KEYBOARD_TAP -> mechKey(sr, 0.5f, pitch = 1.0f, seed = 147)
        SfxCueType.ENTER_KEY_THUMP -> mechKey(sr, 0.5f, pitch = 0.62f, seed = 148)
        SfxCueType.HOVER_BLIP -> pureToneSequence(sr, 0.5f, listOf(Triple(0.0f, 0.055f, 1320.0)), 26.0, 0.6f)
        SfxCueType.HUD_SELECT -> hudTone(sr, 0.5f, 880.0, 1318.5, 0.08f)
        SfxCueType.HUD_BACK -> hudTone(sr, 0.5f, 783.99, 493.88, 0.09f)
        SfxCueType.NOTIFICATION_PING -> notificationPing(sr, 1.0f)
        SfxCueType.ALERT_DOUBLE_BEEP -> pureToneSequence(sr, 0.5f, listOf(Triple(0.0f, 0.08f, 1180.0), Triple(0.11f, 0.09f, 1480.0)), 18.0, 0.9f)
        SfxCueType.ACCESS_GRANTED -> accessGranted(sr, 1.0f)
        SfxCueType.ACCESS_DENIED -> accessDenied(sr, 0.5f)
        SfxCueType.DATA_TICK_BURST -> dataTickBurst(sr, 0.5f, 156)
        SfxCueType.SCANNER_BEEP -> scannerBeep(sr, 0.5f)
        SfxCueType.LOADING_COMPLETE -> loadingComplete(sr, 1.0f)
        SfxCueType.APP_OPEN_POP -> bubblePop(sr, 0.5f, 360.0, 1120.0, 15.0)
        SfxCueType.APP_CLOSE_WHOOSH -> svfNoiseSweep(sr, 0.5f, 2400f, 320f, 0.25f, 1.6f, 0.08f, 0.30f, 160)

        // === 4 & 5. Sci-Fi/Glitch & Gaming/Power (61–100) ===
        else -> SfxSynthesizersExtra.synthesize(type, sr)
    }

    // ---- Shared DSP helpers (also reused by SfxSynthesizersExtra) ----

    internal fun toShortPcm(buf: FloatArray, peakTarget: Float = 0.88f): ShortArray {
        var maxA = 0f
        for (v in buf) {
            val a = abs(v)
            if (a > maxA) maxA = a
        }
        val gain = if (maxA > 1e-4f) peakTarget / maxA else 1f
        return ShortArray(buf.size) { i ->
            val s = tanh((buf[i] * gain).toDouble()).toFloat()
            (s * 32767f).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    internal fun addEarlyReflection(buf: FloatArray, sr: Int, delayMs: Float = 38f, mix: Float = 0.20f) {
        val d1 = ((sr * delayMs) / 1000f).toInt().coerceAtLeast(1)
        val d2 = ((sr * delayMs * 1.63f) / 1000f).toInt().coerceAtLeast(1)
        val src = buf.copyOf()
        for (i in src.indices) {
            var acc = 0f
            if (i >= d1) acc += src[i - d1] * mix
            if (i >= d2) acc += src[i - d2] * (mix * 0.55f)
            buf[i] += acc
        }
    }

    /**
     * State-variable bandpass filter sweep over deterministic white noise.
     */
    internal fun svfNoiseSweep(
        sr: Int,
        durationSec: Float,
        fStart: Float,
        fEnd: Float,
        peakAt: Float,
        q: Float,
        attackEnd: Float,
        envSpan: Float,
        seed: Int,
        reverse: Boolean = false
    ): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var low = 0f
        var band = 0f
        val damp = (1f / q).coerceIn(0.18f, 1.4f)

        for (i in 0 until n) {
            val u = i.toFloat() / n
            val freq = fStart * (fEnd / fStart).pow(u)
            val f = (2f * sin(PI * (freq.coerceIn(80f, sr * 0.42f)) / sr)).toFloat()
            val x = rng.nextFloat() * 2f - 1f
            low += f * band
            val high = x - low - damp * band
            band += f * high

            val env = if (reverse) {
                if (u < envSpan) (u / envSpan).pow(2.4f) else ((1f - u) / (1f - envSpan).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            } else {
                val win = (u / envSpan.coerceAtLeast(0.05f)).coerceIn(0f, 1f)
                if (u > envSpan) 0f else sin(win * PI).toFloat().pow(1.35f) *
                    (if (u < attackEnd) (u / attackEnd.coerceAtLeast(0.01f)) else 1f)
            }
            val shimmer = if (abs(u - peakAt) < 0.25f) 1.15f else 1f
            buf[i] = band * env * shimmer * 0.9f
        }
        return toShortPcm(buf, 0.85f)
    }

    private fun whipPan(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        var low = 0f
        var band = 0f
        for (i in 0 until n) {
            val u = i.toFloat() / n
            val active = (u / 0.28f).coerceIn(0f, 1f)
            if (u <= 0.28f) {
                val fTone = 980.0 * (120.0 / 980.0).pow(active.toDouble())
                phase += 2.0 * PI * fTone / sr
                val fNoise = 5200f * (380f / 5200f).pow(active)
                val f = (2f * sin(PI * fNoise.coerceIn(100f, sr * 0.42f) / sr)).toFloat()
                val x = rng.nextFloat() * 2f - 1f
                low += f * band
                val high = x - low - 0.34f * band
                band += f * high
                val env = sin(active * PI).toFloat().pow(0.95f)
                buf[i] = (band * 0.72f + sin(phase).toFloat() * 0.38f) * env
            }
        }
        return toShortPcm(buf, 0.90f)
    }

    private fun subWhoosh(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        var low = 0f
        var band = 0f
        for (i in 0 until n) {
            val u = i.toFloat() / n
            val env = sin(u * PI).toFloat().pow(1.4f)
            val subFreq = 42.0 + 75.0 * sin(u * PI)
            phase += 2.0 * PI * subFreq / sr
            val fNoise = 180f + 1900f * sin(u * PI).toFloat()
            val f = (2f * sin(PI * fNoise / sr)).toFloat()
            val x = rng.nextFloat() * 2f - 1f
            low += f * band
            val high = x - low - 0.55f * band
            band += f * high
            buf[i] = (sin(phase).toFloat() * 0.58f + band * 0.52f) * env
        }
        return toShortPcm(buf, 0.90f)
    }

    private fun pitchNoiseSweep(
        sr: Int,
        durationSec: Float,
        f0: Double,
        f1: Double,
        spanSec: Float,
        n0: Float,
        n1: Float,
        rising: Boolean,
        seed: Int
    ): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        var low = 0f
        var band = 0f
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            if (t <= spanSec) {
                val u = t / spanSec
                val freq = f0 * (f1 / f0).pow(u.toDouble())
                phase += 2.0 * PI * freq / sr
                val nf = n0 * (n1 / n0).pow(u)
                val f = (2f * sin(PI * nf.coerceIn(100f, sr * 0.42f) / sr)).toFloat()
                val x = rng.nextFloat() * 2f - 1f
                low += f * band
                val high = x - low - 0.45f * band
                band += f * high
                val env = if (rising) {
                    (u.pow(1.2f) * (1f - (u - 0.85f).coerceAtLeast(0f) / 0.15f)).coerceIn(0f, 1f)
                } else {
                    ((1f - u).pow(0.9f) * (u / 0.06f).coerceIn(0f, 1f)).coerceIn(0f, 1f)
                }
                buf[i] = (sin(phase).toFloat() * 0.48f + band * 0.62f) * env
            }
        }
        return toShortPcm(buf, 0.88f)
    }

    private fun paperFlick(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var lp = 0f
        val taps = listOf(0.0f to 0.9f, 0.055f to 1.0f, 0.12f to 0.55f)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            val x = rng.nextFloat() * 2f - 1f
            lp += 0.45f * (x - lp)
            val hp = x - lp
            var env = 0f
            for ((offset, amp) in taps) {
                val dt = t - offset
                if (dt >= 0f && dt < 0.07f) {
                    env += amp * exp(-dt * 68f)
                }
            }
            buf[i] = hp * env
        }
        return toShortPcm(buf, 0.80f)
    }

    private fun airBurst(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var low = 0f
        var band = 0f
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            val env = (t / 0.006f).coerceIn(0f, 1f) * exp(-t * 11.5f)
            val nf = 3600f - 2200f * (t / durationSec).coerceIn(0f, 1f)
            val f = (2f * sin(PI * nf.coerceIn(200f, sr * 0.42f) / sr)).toFloat()
            val x = rng.nextFloat() * 2f - 1f
            low += f * band
            val high = x - low - 0.65f * band
            band += f * high
            buf[i] = band * env * 1.1f
        }
        return toShortPcm(buf, 0.84f)
    }

    private fun doubleSwish(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val s1 = svfNoiseSweep(sr, 0.42f, 450f, 4100f, 0.35f, 2.5f, 0.14f, 0.65f, seed)
        val s2 = svfNoiseSweep(sr, 0.45f, 600f, 4800f, 0.35f, 2.6f, 0.14f, 0.68f, seed + 17)
        val offset2 = (sr * 0.24f).toInt()
        for (i in s1.indices) if (i < n) buf[i] += s1[i] / 32768f
        for (i in s2.indices) if (i + offset2 < n) buf[i + offset2] += s2[i] / 32768f * 1.08f
        return toShortPcm(buf, 0.86f)
    }

    private fun shimmerWhoosh(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val base = svfNoiseSweep(sr, durationSec, 480f, 4800f, 0.48f, 2.0f, 0.22f, 0.85f, seed)
        val notes = doubleArrayOf(1567.98, 2093.0, 2637.02, 3135.96)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val u = i.toFloat() / n
            var spark = 0.0
            notes.forEachIndexed { idx, f ->
                val center = 0.28f + idx * 0.11f
                val env = exp(-((u - center) * 7.5f).pow(2)).toDouble()
                spark += sin(2.0 * PI * f * t) * env * 0.18
            }
            buf[i] = base[i] / 32768f * 0.72f + spark.toFloat()
        }
        return toShortPcm(buf, 0.86f)
    }

    private fun metalSwish(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var p1 = 0.0
        var p2 = 0.0
        for (i in 0 until n) {
            val u = i.toFloat() / n
            if (u <= 0.34f) {
                val k = u / 0.34f
                val env = sin(k * PI).toFloat().pow(1.2f)
                val f1 = 1800.0 + 3600.0 * k
                val f2 = f1 * 2.41
                p1 += 2.0 * PI * f1 / sr
                p2 += 2.0 * PI * f2 / sr
                val noise = (rng.nextFloat() * 2f - 1f) * 0.25f
                buf[i] = (sin(p1).toFloat() * 0.42f + sin(p2).toFloat() * 0.26f + noise) * env
            }
        }
        addEarlyReflection(buf, sr, 24f, 0.22f)
        return toShortPcm(buf, 0.85f)
    }

    private fun bassGlide(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        var lp = 0f
        for (i in 0 until n) {
            val u = i.toFloat() / n
            val freq = 140.0 * (46.0 / 140.0).pow(u.toDouble())
            phase += 2.0 * PI * freq / sr
            val env = sin(u * PI).toFloat().pow(0.75f)
            val noise = (rng.nextFloat() * 2f - 1f) * 0.06f
            lp += 0.14f * (noise - lp)
            val tone = (sin(phase) * 0.85 + sin(phase * 2.0) * 0.22).toFloat()
            buf[i] = (tone + lp) * env
        }
        return toShortPcm(buf, 0.90f)
    }

    private fun lightLeakSweep(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val air = svfNoiseSweep(sr, durationSec, 320f, 2400f, 0.50f, 1.15f, 0.30f, 0.92f, seed)
        val padFreqs = doubleArrayOf(261.63, 392.0, 523.25)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val u = i.toFloat() / n
            val env = sin(u * PI).toFloat().pow(1.6f)
            var warm = 0.0
            for (f in padFreqs) warm += sin(2.0 * PI * f * t)
            buf[i] = air[i] / 32768f * 0.58f + (warm / padFreqs.size).toFloat() * env * 0.48f
        }
        return toShortPcm(buf, 0.84f)
    }

    private fun quickRewind(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val u = i.toFloat() / n
            if (u <= 0.36f) {
                val k = u / 0.36f
                val mod = sin(2.0 * PI * 36.0 * (i.toDouble() / sr)).toFloat()
                val freq = 320.0 + 1900.0 * k.pow(1.4f) + mod * 180.0
                phase += 2.0 * PI * freq / sr
                val env = sin(k * PI).toFloat() * (0.75f + 0.25f * abs(mod))
                val hiss = (rng.nextFloat() * 2f - 1f) * 0.14f
                buf[i] = (sin(phase).toFloat() * 0.65f + hiss) * env
            }
        }
        return toShortPcm(buf, 0.86f)
    }

    private fun reverseCymbal(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        val partials = doubleArrayOf(2890.0, 3920.0, 5140.0, 6480.0)
        var lp = 0f
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val u = i.toFloat() / n
            val env = if (u < 0.86f) (u / 0.86f).pow(3.0f) else ((1f - u) / 0.14f).pow(3.0f)
            val noise = rng.nextFloat() * 2f - 1f
            lp += 0.30f * (noise - lp)
            val hp = noise - lp
            var ring = 0.0
            for (f in partials) ring += sin(2.0 * PI * f * t)
            buf[i] = (hp * 0.72f + (ring / partials.size).toFloat() * 0.35f) * env
        }
        return toShortPcm(buf, 0.86f)
    }

    private fun snapTransition(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            phase += 2.0 * PI * 1920.0 / sr
            val snapClick = (rng.nextFloat() * 2f - 1f) * exp(-t * 95f) * 0.85f
            val body = sin(phase).toFloat() * exp(-t * 58f) * 0.60f
            buf[i] = snapClick + body
        }
        addEarlyReflection(buf, sr, 52f, 0.28f)
        return toShortPcm(buf, 0.86f)
    }

    private fun subBassDrop(sr: Int, durationSec: Float, fStart: Double, fEnd: Double, decay: Double): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val u = i.toFloat() / n
            val freq = fEnd + (fStart - fEnd) * exp(-t * 7.5)
            phase += 2.0 * PI * freq / sr
            val env = (t / 0.006).coerceIn(0.0, 1.0) * exp(-t * decay)
            val tailFade = if (u > 0.88f) ((1f - u) / 0.12f) else 1f
            val body = sin(phase) + 0.28 * sin(phase * 2.0) * exp(-t * 8.0)
            buf[i] = (body * env).toFloat() * tailFade
        }
        return toShortPcm(buf, 0.92f)
    }

    private fun cleanLogoBoom(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        var lp = 0f
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val f = 42.0 + 115.0 * exp(-t * 14.0)
            phase += 2.0 * PI * f / sr
            val attack = (t / 0.004).coerceIn(0.0, 1.0)
            val sub = sin(phase) * exp(-t * 3.4) * 0.82
            val transient = (rng.nextFloat() * 2f - 1f) * exp(-t * 32.0).toFloat()
            lp += 0.28f * (transient - lp)
            buf[i] = (sub.toFloat() + lp * 0.55f) * attack.toFloat()
        }
        addEarlyReflection(buf, sr, 42f, 0.20f)
        return toShortPcm(buf, 0.92f)
    }

    internal fun punchHit(sr: Int, durationSec: Float, fStart: Double, fEnd: Double, decay: Double, noiseAmt: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        var lp = 0f
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val f = fEnd + (fStart - fEnd) * exp(-t * 28.0)
            phase += 2.0 * PI * f / sr
            val env = (t / 0.0025).coerceIn(0.0, 1.0) * exp(-t * decay)
            val nz = (rng.nextFloat() * 2f - 1f) * exp(-t * 55.0).toFloat()
            lp += 0.36f * (nz - lp)
            buf[i] = (sin(phase) * env).toFloat() * 0.92f + lp * noiseAmt
        }
        return toShortPcm(buf, 0.90f)
    }

    internal fun fmBell(sr: Int, durationSec: Float, carrierHz: Double, modRatio: Double, decay: Double, shimmer: Boolean): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val modIdx = if (shimmer) 1.6 * exp(-t * 6.5) else 0.9 * exp(-t * 16.0)
            val mod = sin(2.0 * PI * carrierHz * modRatio * t)
            val env = (t / 0.003).coerceIn(0.0, 1.0) * exp(-t * decay)
            val tone = sin(2.0 * PI * carrierHz * t + modIdx * mod) +
                0.35 * sin(2.0 * PI * carrierHz * 2.0 * t) * exp(-t * (decay * 1.4))
            buf[i] = (tone * env * 0.65).toFloat()
        }
        if (shimmer) addEarlyReflection(buf, sr, 46f, 0.18f)
        return toShortPcm(buf, 0.84f)
    }

    private fun sparkleDing(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val notes = listOf(1567.98 to 0.0, 2093.0 to 0.055, 2637.02 to 0.11, 3135.96 to 0.17, 4186.01 to 0.24)
        for ((freq, onset) in notes) {
            val start = (sr * onset).toInt()
            for (i in start until n) {
                val t = (i - start).toDouble() / sr
                val env = (t / 0.004).coerceIn(0.0, 1.0) * exp(-t * 5.2)
                buf[i] += (sin(2.0 * PI * freq * t) * env * 0.34).toFloat()
            }
        }
        addEarlyReflection(buf, sr, 40f, 0.22f)
        return toShortPcm(buf, 0.84f)
    }

    private fun bubblePop(sr: Int, durationSec: Float, f0: Double, f1: Double, decay: Double): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val u = (t / 0.11).coerceIn(0.0, 1.0)
            val f = f0 * (f1 / f0).pow(u)
            phase += 2.0 * PI * f / sr
            val env = (t / 0.004).coerceIn(0.0, 1.0) * exp(-t * decay)
            buf[i] = (sin(phase) * env).toFloat()
        }
        return toShortPcm(buf, 0.84f)
    }

    private fun corkPop(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val u = (t / 0.065).coerceIn(0.0, 1.0)
            val f = 180.0 + 980.0 * u * u
            phase += 2.0 * PI * f / sr
            val env = (t / 0.002).coerceIn(0.0, 1.0) * exp(-t * 28.0)
            val burst = (rng.nextFloat() * 2f - 1f) * exp(-t * 90.0).toFloat() * 0.35f
            buf[i] = (sin(phase) * env).toFloat() + burst
        }
        return toShortPcm(buf, 0.86f)
    }

    private fun cameraShutter(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            val c1 = if (t < 0.055f) exp(-t * 115f) else 0f
            val dt2 = t - 0.068f
            val c2 = if (dt2 >= 0f && dt2 < 0.06f) exp(-dt2 * 130f) * 0.82f else 0f
            val nz = rng.nextFloat() * 2f - 1f
            val metal = sin(2.0 * PI * 2450.0 * t).toFloat() * 0.25f
            buf[i] = (nz * 0.78f + metal) * (c1 + c2)
        }
        return toShortPcm(buf, 0.84f)
    }

    private fun flashChargePop(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val pop = (rng.nextFloat() * 2f - 1f) * exp(-t * 68.0).toFloat() * 0.52f
            val whineF = 1850.0 + 3600.0 * (t / durationSec).coerceIn(0.0, 1.0)
            phase += 2.0 * PI * whineF / sr
            val whine = sin(phase).toFloat() * ((t / 0.08).coerceIn(0.0, 1.0) * exp(-t * 4.5)).toFloat() * 0.34f
            buf[i] = pop + whine
        }
        return toShortPcm(buf, 0.82f)
    }

    private fun cashRegisterDing(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val freqs = doubleArrayOf(2093.0, 2637.02, 3135.96, 4186.01, 5274.04)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val chink = if (t < 0.04) sin(2.0 * PI * 3800.0 * t) * exp(-t * 90.0) * 0.35 else 0.0
            val dt = (t - 0.045).coerceAtLeast(0.0)
            var bell = 0.0
            if (t >= 0.045) {
                freqs.forEachIndexed { idx, f ->
                    bell += sin(2.0 * PI * f * dt) * exp(-dt * (2.6 + idx * 0.9)) * (0.45 / (idx + 1))
                }
            }
            buf[i] = (chink + bell).toFloat()
        }
        addEarlyReflection(buf, sr, 36f, 0.16f)
        return toShortPcm(buf, 0.85f)
    }

    private fun coinFlipPing(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val flick = (rng.nextFloat() * 2f - 1f) * exp(-t * 140.0).toFloat() * 0.35f
            val ping = (sin(2.0 * PI * 2793.83 * t) * 0.55 +
                sin(2.0 * PI * 4186.01 * t) * 0.35 +
                sin(2.0 * PI * 5587.65 * t) * 0.18) * exp(-t * 9.5)
            buf[i] = flick + ping.toFloat()
        }
        return toShortPcm(buf, 0.84f)
    }

    private fun twoNoteChordChime(sr: Int, durationSec: Float, f1: Double, f2: Double, f3: Double, f4: Double): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val e1 = (t / 0.008).coerceIn(0.0, 1.0) * exp(-t * 3.8)
            val n1 = (sin(2.0 * PI * f1 * t) + 0.5 * sin(2.0 * PI * f2 * t)) * e1 * 0.42
            val n2 = if (t >= 0.14) {
                val dt = t - 0.14
                val e2 = (dt / 0.008).coerceIn(0.0, 1.0) * exp(-dt * 2.9)
                (sin(2.0 * PI * f3 * dt) + 0.6 * sin(2.0 * PI * f4 * dt)) * e2 * 0.48
            } else 0.0
            buf[i] = (n1 + n2).toFloat()
        }
        addEarlyReflection(buf, sr, 48f, 0.18f)
        return toShortPcm(buf, 0.84f)
    }

    internal fun dramaticBraamHit(sr: Int, durationSec: Float, rootHz: Double, bright: Boolean, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var lp = 0f
        val detunes = doubleArrayOf(0.994, 1.0, 1.006, 1.498, 2.0)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val env = (t / 0.012).coerceIn(0.0, 1.0) * exp(-t * 2.8)
            var brass = 0.0
            for (d in detunes) {
                val f = rootHz * d
                val s = sin(2.0 * PI * f * t) + 0.45 * sin(4.0 * PI * f * t) + 0.25 * sin(6.0 * PI * f * t)
                brass += s
            }
            brass /= detunes.size
            val nz = (rng.nextFloat() * 2f - 1f) * exp(-t * 26.0).toFloat() * 0.45f
            val raw = (brass * env).toFloat() * (if (bright) 1.25f else 1.0f) + nz
            val alpha = if (bright) 0.42f else 0.28f
            lp += alpha * (raw - lp)
            buf[i] = lp + sin(2.0 * PI * (rootHz * 0.5) * t).toFloat() * env.toFloat() * 0.45f
        }
        addEarlyReflection(buf, sr, 44f, 0.22f)
        return toShortPcm(buf, 0.90f)
    }

    private fun woodblockKnock(sr: Int, durationSec: Float, freq: Double): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val env = (t / 0.002).coerceIn(0.0, 1.0) * exp(-t * 36.0)
            val s = sin(2.0 * PI * freq * t) * 0.72 + sin(2.0 * PI * freq * 1.56 * t) * 0.35
            buf[i] = (s * env).toFloat()
        }
        return toShortPcm(buf, 0.86f)
    }

    private fun balloonPop(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            val env = exp(-t * 52f)
            val nz = rng.nextFloat() * 2f - 1f
            val crack = sin(2.0 * PI * 320.0 * t).toFloat() * exp(-t * 68f) * 0.5f
            buf[i] = (nz * 0.85f + crack) * env
        }
        return toShortPcm(buf, 0.88f)
    }

    private fun stampSlam(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val f = 58.0 + 170.0 * exp(-t * 35.0)
            phase += 2.0 * PI * f / sr
            val thud = sin(phase) * exp(-t * 18.0)
            val slap = (rng.nextFloat() * 2f - 1f) * exp(-t * 72.0).toFloat() * 0.58f
            buf[i] = (thud.toFloat() * 0.88f + slap) * (t / 0.002).coerceIn(0.0, 1.0).toFloat()
        }
        return toShortPcm(buf, 0.90f)
    }

    private fun crispClap(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var low = 0f
        var band = 0f
        val f = (2f * sin(PI * 1450.0 / sr)).toFloat()
        val bursts = floatArrayOf(0.0f, 0.011f, 0.022f, 0.032f)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            val x = rng.nextFloat() * 2f - 1f
            low += f * band
            val high = x - low - 0.55f * band
            band += f * high
            var env = 0f
            for (b in bursts) {
                val dt = t - b
                if (dt >= 0f) env += exp(-dt * 42f) * 0.45f
            }
            buf[i] = band * env
        }
        addEarlyReflection(buf, sr, 32f, 0.16f)
        return toShortPcm(buf, 0.86f)
    }

    private fun cinematicSlam(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val f = 38.0 + 135.0 * exp(-t * 16.0)
            phase += 2.0 * PI * f / sr
            val sub = sin(phase) * exp(-t * 3.1) * 0.85
            val metal = (sin(2.0 * PI * 420.0 * t) * 0.4 + sin(2.0 * PI * 693.0 * t) * 0.35 +
                sin(2.0 * PI * 1180.0 * t) * 0.25) * exp(-t * 6.0) * 0.45
            val crash = (rng.nextFloat() * 2f - 1f) * exp(-t * 18.0).toFloat() * 0.48f
            buf[i] = (sub + metal).toFloat() + crash
        }
        addEarlyReflection(buf, sr, 50f, 0.24f)
        return toShortPcm(buf, 0.92f)
    }

    private fun uiTap(sr: Int, durationSec: Float, f0: Double, f1: Double, decay: Double): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val f = f1 + (f0 - f1) * exp(-t * 60.0)
            phase += 2.0 * PI * f / sr
            val env = (t / 0.002).coerceIn(0.0, 1.0) * exp(-t * decay)
            buf[i] = (sin(phase) * env).toFloat()
        }
        return toShortPcm(buf, 0.78f)
    }

    private fun mouseClick(sr: Int, durationSec: Float, doubleTap: Boolean, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        val onsets = if (doubleTap) floatArrayOf(0.0f, 0.088f) else floatArrayOf(0.0f)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            var valSum = 0f
            for (o in onsets) {
                val dt = t - o
                if (dt >= 0f && dt < 0.04f) {
                    val click = (rng.nextFloat() * 2f - 1f) * exp(-dt * 260f) * 0.75f
                    val body = sin(2.0 * PI * 1850.0 * dt).toFloat() * exp(-dt * 180f) * 0.45f
                    val release = if (dt >= 0.018f) sin(2.0 * PI * 1120.0 * (dt - 0.018f)).toFloat() * exp(-(dt - 0.018f) * 240f) * 0.35f else 0f
                    valSum += click + body + release
                }
            }
            buf[i] = valSum
        }
        return toShortPcm(buf, 0.80f)
    }

    private fun toggleSwitch(sr: Int, durationSec: Float, rising: Boolean, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        val f0 = if (rising) 620.0 else 980.0
        val f1 = if (rising) 1180.0 else 480.0
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val u = (t / 0.075).coerceIn(0.0, 1.0)
            phase += 2.0 * PI * (f0 * (f1 / f0).pow(u)) / sr
            val snap = (rng.nextFloat() * 2f - 1f) * exp(-t * 170.0).toFloat() * 0.40f
            val tone = sin(phase).toFloat() * exp(-t * 32.0).toFloat() * 0.72f
            buf[i] = snap + tone
        }
        return toShortPcm(buf, 0.80f)
    }

    internal fun softTick(sr: Int, durationSec: Float, freq: Double, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val env = (t / 0.0015).coerceIn(0.0, 1.0) * exp(-t * 95.0)
            val tick = sin(2.0 * PI * freq * t) * 0.75 + (rng.nextFloat() * 2f - 1f) * 0.25
            buf[i] = (tick * env).toFloat()
        }
        return toShortPcm(buf, 0.72f)
    }

    private fun mechKey(sr: Int, durationSec: Float, pitch: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val env = (t / 0.0015).coerceIn(0.0, 1.0) * exp(-t * 58.0)
            val thump = sin(2.0 * PI * (240.0 * pitch) * t) * exp(-t * 38.0) * 0.65
            val clack = sin(2.0 * PI * (1950.0 * pitch) * t) * exp(-t * 165.0) * 0.42
            val nz = (rng.nextFloat() * 2f - 1f) * exp(-t * 140.0) * 0.45
            buf[i] = ((thump + clack + nz) * env.coerceAtLeast(exp(-t * 90.0))).toFloat()
        }
        return toShortPcm(buf, 0.80f)
    }

    internal fun pureToneSequence(
        sr: Int,
        durationSec: Float,
        notes: List<Triple<Float, Float, Double>>,
        decay: Double,
        gain: Float
    ): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        for ((onset, len, freq) in notes) {
            val start = (sr * onset).toInt()
            val end = ((onset + len) * sr).toInt().coerceAtMost(n)
            for (i in start until end) {
                val t = (i - start).toDouble() / sr
                val env = (t / 0.004).coerceIn(0.0, 1.0) * exp(-t * decay)
                buf[i] += (sin(2.0 * PI * freq * t) * env * gain).toFloat()
            }
        }
        return toShortPcm(buf, 0.80f)
    }

    private fun hudTone(sr: Int, durationSec: Float, f1: Double, f2: Double, stepSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val notes = listOf(0.0f to f1, stepSec to f2)
        for ((onset, freq) in notes) {
            val start = (sr * onset).toInt()
            for (i in start until n) {
                val t = (i - start).toDouble() / sr
                val env = (t / 0.004).coerceIn(0.0, 1.0) * exp(-t * 18.0)
                buf[i] += ((sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * freq * 2.0 * t)) * env * 0.55).toFloat()
            }
        }
        return toShortPcm(buf, 0.80f)
    }

    private fun notificationPing(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val tones = listOf(Triple(0.0f, 1046.5, 4.8), Triple(0.09f, 1567.98, 3.6))
        for ((onset, freq, dec) in tones) {
            val start = (sr * onset).toInt()
            for (i in start until n) {
                val t = (i - start).toDouble() / sr
                val env = (t / 0.005).coerceIn(0.0, 1.0) * exp(-t * dec)
                buf[i] += ((sin(2.0 * PI * freq * t) + 0.30 * sin(2.0 * PI * freq * 2.0 * t) * exp(-t * 8.0)) * env * 0.52).toFloat()
            }
        }
        addEarlyReflection(buf, sr, 42f, 0.16f)
        return toShortPcm(buf, 0.84f)
    }

    private fun accessGranted(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val chord = listOf(0.0f to 523.25, 0.09f to 659.25, 0.18f to 783.99, 0.28f to 1046.5)
        for ((onset, freq) in chord) {
            val start = (sr * onset).toInt()
            for (i in start until n) {
                val t = (i - start).toDouble() / sr
                val env = (t / 0.006).coerceIn(0.0, 1.0) * exp(-t * 4.2)
                buf[i] += ((sin(2.0 * PI * freq * t) + 0.22 * sin(4.0 * PI * freq * t)) * env * 0.35).toFloat()
            }
        }
        addEarlyReflection(buf, sr, 46f, 0.18f)
        return toShortPcm(buf, 0.84f)
    }

    private fun accessDenied(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val steps = listOf(0.0f to 246.94, 0.13f to 196.0)
        for ((onset, freq) in steps) {
            val start = (sr * onset).toInt()
            val end = (start + (sr * 0.11f).toInt()).coerceAtMost(n)
            for (i in start until end) {
                val t = (i - start).toDouble() / sr
                val env = (t / 0.004).coerceIn(0.0, 1.0) * exp(-t * 10.5)
                val tone = sin(2.0 * PI * freq * t) + 0.45 * sin(2.0 * PI * freq * 2.0 * t)
                buf[i] += (tone * env * 0.55).toFloat()
            }
        }
        return toShortPcm(buf, 0.80f)
    }

    private fun dataTickBurst(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var tCursor = 0.0f
        while (tCursor < durationSec - 0.08f) {
            val start = (tCursor * sr).toInt()
            val freq = 1400.0 + rng.nextDouble(0.0, 2200.0)
            val tickLen = (sr * 0.018f).toInt()
            for (j in 0 until tickLen) {
                if (start + j >= n) break
                val t = j.toDouble() / sr
                buf[start + j] += (sin(2.0 * PI * freq * t) * exp(-t * 140.0) * 0.65).toFloat()
            }
            tCursor += 0.032f + rng.nextFloat() * 0.022f
        }
        return toShortPcm(buf, 0.78f)
    }

    private fun scannerBeep(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            if (t <= 0.14) {
                val env = (t / 0.003).coerceIn(0.0, 1.0) * (1.0 - ((t - 0.11) / 0.03).coerceIn(0.0, 1.0))
                buf[i] = (sin(2.0 * PI * 2420.0 * t) * env).toFloat()
            }
        }
        return toShortPcm(buf, 0.80f)
    }

    private fun loadingComplete(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val notes = listOf(0.0f to 587.33, 0.10f to 880.0, 0.22f to 1174.66)
        for ((onset, freq) in notes) {
            val start = (sr * onset).toInt()
            for (i in start until n) {
                val t = (i - start).toDouble() / sr
                val env = (t / 0.006).coerceIn(0.0, 1.0) * exp(-t * 3.8)
                buf[i] += ((sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * freq * 2.0 * t)) * env * 0.42).toFloat()
            }
        }
        addEarlyReflection(buf, sr, 45f, 0.18f)
        return toShortPcm(buf, 0.84f)
    }
}
