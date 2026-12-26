package com.example.media

import com.example.data.SfxCueType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * High-precision offline procedural DSP synthesizer for Categories 4 & 5:
 * - Sci-Fi, Glitch & Digital FX (61–80)
 * - Gaming Impacts, Power & Alerts (81–100)
 * Every cue strictly matches its 0.5s or 1.0s studio duration.
 */
internal object SfxSynthesizersExtra {

    fun synthesize(type: SfxCueType, sr: Int): ShortArray = when (type) {
        // === 4. Sci-Fi, Glitch & Digital FX (61–80) ===
        SfxCueType.CYBER_GLITCH_TEAR -> cyberGlitchTear(sr, 0.5f, 161)
        SfxCueType.SHORT_STATIC_BURST -> shortStaticBurst(sr, 0.5f, 162)
        SfxCueType.BITCRUSH_ZAP -> bitcrushZap(sr, 0.5f, 163)
        SfxCueType.TAPE_STOP -> tapeStop(sr, 1.0f, 164)
        SfxCueType.CRT_POWER_OFF -> crtPowerOff(sr, 1.0f, 165)
        SfxCueType.CRT_POWER_ON -> crtPowerOn(sr, 1.0f, 166)
        SfxCueType.LASER_SCAN_SWEEP -> laserScanSweep(sr, 1.0f)
        SfxCueType.HOLOGRAM_FLICKER -> hologramFlicker(sr, 0.5f, 168)
        SfxCueType.ELECTRIC_SPARK -> electricSpark(sr, 0.5f, 169)
        SfxCueType.PLASMA_ZAP -> plasmaZap(sr, 0.5f)
        SfxCueType.EMP_PULSE -> empPulse(sr, 1.0f, 171)
        SfxCueType.SIGNAL_DROP -> signalDrop(sr, 0.5f)
        SfxCueType.BINARY_BEEP -> binaryBeep(sr, 0.5f, 173)
        SfxCueType.MODEM_CHIRP_SHORT -> modemChirp(sr, 0.5f)
        SfxCueType.RADAR_PING -> radarPing(sr, 1.0f)
        SfxCueType.SERVO_WHIR -> servoWhir(sr, 0.5f, 176)
        SfxCueType.HYDRAULIC_HISS -> SfxSynthesizers.svfNoiseSweep(sr, 0.5f, 2200f, 4800f, 0.28f, 1.5f, 0.08f, 0.72f, 177)
        SfxCueType.BASS_GLITCH_DROP -> bassGlitchDrop(sr, 0.5f, 178)
        SfxCueType.DIAL_TONE_BLIP -> dialToneBlip(sr, 0.5f)
        SfxCueType.MATRIX_DECODE -> matrixDecode(sr, 1.0f, 180)

        // === 5. Gaming Impacts, Power & Alerts (81–100) ===
        SfxCueType.ARMOR_IMPACT -> armorImpact(sr, 0.5f, 181)
        SfxCueType.SWORD_CLASH -> swordClash(sr, 1.0f, 182)
        SfxCueType.PUNCH_THUD -> SfxSynthesizers.punchHit(sr, 0.5f, 180.0, 40.0, 14.0, 0.36f, 183)
        SfxCueType.LEVEL_UP_CHIME -> levelUpChime(sr, 1.0f)
        SfxCueType.POWER_UP_SWEEP -> powerSweep(sr, 1.0f, rising = true)
        SfxCueType.POWER_DOWN_DROP -> powerSweep(sr, 1.0f, rising = false)
        SfxCueType.COIN_COLLECT -> coinCollect(sr, 0.5f)
        SfxCueType.LOOT_DROP_SPARKLE -> lootDropSparkle(sr, 1.0f, 188)
        SfxCueType.SHIELD_RECHARGE -> shieldRecharge(sr, 1.0f)
        SfxCueType.CRITICAL_HIT -> criticalHit(sr, 0.5f, 190)
        SfxCueType.HEADSHOT_DING -> SfxSynthesizers.fmBell(sr, 0.5f, 2637.0, 2.52, 8.5, shimmer = false)
        SfxCueType.MENU_SCROLL_TICK -> SfxSynthesizers.softTick(sr, 0.5f, 920.0, 192)
        SfxCueType.ERROR_BUZZER -> errorBuzzer(sr, 0.5f)
        SfxCueType.WARNING_SIREN -> warningSiren(sr, 1.0f)
        SfxCueType.COUNTDOWN_BEEP -> SfxSynthesizers.pureToneSequence(sr, 0.5f, listOf(Triple(0.0f, 0.16f, 880.0)), 9.5, 0.9f)
        SfxCueType.GO_START_CHIME -> goStartChime(sr, 1.0f)
        SfxCueType.RELOAD_CLICK -> reloadClick(sr, 0.5f, 197)
        SfxCueType.EXPLOSION_PUNCH -> explosionPunch(sr, 1.0f, 198)
        SfxCueType.RADIO_SQUELCH -> radioSquelch(sr, 0.5f, 199)
        SfxCueType.CINEMATIC_BRAAM_SHORT -> SfxSynthesizers.dramaticBraamHit(sr, 1.0f, 65.41, bright = false, seed = 200)

        // === 6. Video-Matched Kinetic Motion FX (101–110) ===
        SfxCueType.TYPING_BURST_MECH -> typingBurstMech(sr, 0.5f, 201)
        SfxCueType.CURSOR_CLICK_POP -> cursorClickPop(sr, 0.5f, 202)
        SfxCueType.COIN_COUNTER_ROLL -> coinCounterRoll(sr, 1.0f, 203)
        SfxCueType.CHECKMARK_SPARKLE -> checkmarkSparkle(sr, 0.5f)
        SfxCueType.HAZARD_PULSE_WARN -> hazardPulseWarn(sr, 1.0f)
        SfxCueType.STOPWATCH_TICK_FAST -> stopwatchTickFast(sr, 0.5f, 206)
        SfxCueType.DOSSIER_STAMP_HIT -> dossierStampHit(sr, 0.5f, 207)
        SfxCueType.FOLLOW_BUTTON_CHIME -> followButtonChime(sr, 0.5f)
        SfxCueType.GLASS_CARD_SWOOSH -> SfxSynthesizers.svfNoiseSweep(sr, 0.5f, 900f, 4200f, 0.34f, 1.8f, 0.14f, 0.38f, 209)
        SfxCueType.INBOX_POP_PING -> inboxPopPing(sr, 0.5f)

        else -> SfxSynthesizers.synthesize(SfxCueType.FAST_AIR_WHOOSH, sr)
    }

    private fun cyberGlitchTear(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var hold = 0f
        for (i in 0 until n) {
            val u = i.toFloat() / n
            val slice = (u * 14f).toInt()
            val env = if (u < 0.78f && slice % 3 != 1) 1f else 0.15f
            if (i % (4 + (slice % 5) * 3) == 0) {
                hold = if (slice % 2 == 0) rng.nextFloat() * 2f - 1f else sin(2.0 * PI * (180 + slice * 140) * i / sr).toFloat()
            }
            buf[i] = hold * env * (1f - u * 0.55f)
        }
        return SfxSynthesizers.toShortPcm(buf, 0.80f)
    }

    private fun shortStaticBurst(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            val env = if (t < 0.24f) (t / 0.004f).coerceIn(0f, 1f) * (1f - ((t - 0.18f) / 0.06f).coerceIn(0f, 1f)) else 0f
            buf[i] = (rng.nextFloat() * 2f - 1f) * env
        }
        return SfxSynthesizers.toShortPcm(buf, 0.72f)
    }

    private fun bitcrushZap(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        var held = 0f
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val f = 180.0 + 1850.0 * exp(-t * 14.0)
            phase += 2.0 * PI * f / sr
            if (i % 6 == 0) {
                val raw = sin(phase).toFloat() + (rng.nextFloat() * 2f - 1f) * 0.22f
                held = (raw * 4f).roundToInt() / 4f
            }
            buf[i] = held * exp(-t * 8.5).toFloat()
        }
        return SfxSynthesizers.toShortPcm(buf, 0.80f)
    }

    private fun tapeStop(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val u = i.toFloat() / n
            val speed = (1f - u).pow(1.65f).coerceAtLeast(0.02f)
            val freq = 392.0 * speed
            phase += 2.0 * PI * freq / sr
            val tone = sin(phase) * 0.65 + sin(phase * 1.5) * 0.30 + sin(phase * 2.0) * 0.22
            val grit = (rng.nextFloat() * 2f - 1f) * 0.06f
            val env = (1f - (u - 0.82f).coerceAtLeast(0f) / 0.18f).coerceIn(0f, 1f)
            buf[i] = (tone.toFloat() + grit) * env
        }
        return SfxSynthesizers.toShortPcm(buf, 0.86f)
    }

    private fun crtPowerOff(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val u = i.toFloat() / n
            if (u < 0.72f) {
                val k = u / 0.72f
                val f = 5600.0 * (220.0 / 5600.0).pow(k.toDouble())
                phase += 2.0 * PI * f / sr
                val env = (1f - k * 0.65f) * (t / 0.01).coerceIn(0.0, 1.0).toFloat()
                buf[i] = sin(phase).toFloat() * env * 0.65f
            } else {
                val dt = (u - 0.72f) * durationSec
                buf[i] = ((rng.nextFloat() * 2f - 1f) * 0.7f + sin(2.0 * PI * 140.0 * dt).toFloat()) * exp(-dt * 85f)
            }
        }
        return SfxSynthesizers.toShortPcm(buf, 0.82f)
    }

    private fun crtPowerOn(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val u = i.toFloat() / n
            val f = 60.0 + 4800.0 * u.pow(2.2f)
            phase += 2.0 * PI * f / sr
            val hum = sin(2.0 * PI * 120.0 * t).toFloat() * (1f - u) * 0.48f
            val whine = sin(phase).toFloat() * u.pow(1.4f) * (1f - (u - 0.82f).coerceAtLeast(0f) / 0.18f) * 0.42f
            val snap = if (u in 0.78f..0.85f) (rng.nextFloat() * 2f - 1f) * exp(-(u - 0.78f) * 55f) * 0.85f else 0f
            buf[i] = hum + whine + snap
        }
        return SfxSynthesizers.toShortPcm(buf, 0.82f)
    }

    private fun laserScanSweep(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val u = i.toFloat() / n
            val tri = 1f - abs(u * 2f - 1f)
            val freq = 420.0 + 2800.0 * tri.pow(1.3f)
            phase += 2.0 * PI * freq / sr
            val env = sin(u * PI).toFloat().pow(0.7f)
            buf[i] = (sin(phase) * 0.78 + sin(phase * 2.0) * 0.25).toFloat() * env
        }
        return SfxSynthesizers.toShortPcm(buf, 0.80f)
    }

    private fun hologramFlicker(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val u = i.toFloat() / n
            val mod = 0.55f + 0.45f * sin(2.0 * PI * 32.0 * t).toFloat()
            val shimmer = (sin(2.0 * PI * 660.0 * t) + sin(2.0 * PI * 1320.0 * t) * 0.5 +
                sin(2.0 * PI * 2240.0 * t) * 0.3).toFloat()
            val buzz = (rng.nextFloat() * 2f - 1f) * 0.14f
            val env = sin(u * PI).toFloat()
            buf[i] = (shimmer * 0.36f + buzz) * mod * env
        }
        return SfxSynthesizers.toShortPcm(buf, 0.78f)
    }

    private fun electricSpark(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        val crackles = floatArrayOf(0.0f, 0.04f, 0.09f, 0.15f, 0.23f)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            var env = 0f
            for (c in crackles) {
                val dt = t - c
                if (dt >= 0f && dt < 0.045f) env += exp(-dt * 125f)
            }
            val buzz = sin(2.0 * PI * 120.0 * t).toFloat() * 0.28f
            val snap = rng.nextFloat() * 2f - 1f
            buf[i] = (snap * 0.85f + buzz) * env
        }
        return SfxSynthesizers.toShortPcm(buf, 0.80f)
    }

    private fun plasmaZap(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val f = 140.0 + 2900.0 * exp(-t * 18.0)
            phase += 2.0 * PI * f / sr
            val env = (t / 0.002).coerceIn(0.0, 1.0) * exp(-t * 9.5)
            buf[i] = ((sin(phase) + 0.4 * sin(phase * 3.0)) * env).toFloat()
        }
        return SfxSynthesizers.toShortPcm(buf, 0.84f)
    }

    private fun empPulse(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val f = 32.0 + 360.0 * exp(-t * 4.5)
            phase += 2.0 * PI * f / sr
            val sub = sin(phase) * exp(-t * 2.7)
            val wobble = 0.72 + 0.28 * sin(2.0 * PI * 18.0 * t)
            val air = (rng.nextFloat() * 2f - 1f) * exp(-t * 10.0).toFloat() * 0.25f
            buf[i] = (sub * wobble).toFloat() + air
        }
        return SfxSynthesizers.toShortPcm(buf, 0.90f)
    }

    private fun signalDrop(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val u = i.toFloat() / n
            val wob = sin(2.0 * PI * 28.0 * t) * 70.0
            val f = (1280.0 * (160.0 / 1280.0).pow(u.toDouble()) + wob).coerceAtLeast(60.0)
            phase += 2.0 * PI * f / sr
            val env = (1f - u.pow(1.6f)) * (t / 0.004).coerceIn(0.0, 1.0).toFloat()
            buf[i] = sin(phase).toFloat() * env
        }
        return SfxSynthesizers.toShortPcm(buf, 0.80f)
    }

    private fun binaryBeep(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        val freqs = doubleArrayOf(980.0, 1320.0, 1760.0, 2093.0, 2637.0)
        val step = (sr * 0.042f).toInt()
        var pos = 0
        while (pos < n - step) {
            val f = freqs[rng.nextInt(freqs.size)]
            val len = (step * 0.72f).toInt()
            for (j in 0 until len) {
                val t = j.toDouble() / sr
                buf[pos + j] = (sin(2.0 * PI * f * t) * exp(-t * 45.0) * 0.85).toFloat()
            }
            pos += step
        }
        return SfxSynthesizers.toShortPcm(buf, 0.78f)
    }

    private fun modemChirp(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val seq = listOf(1200.0, 2400.0, 1600.0, 2800.0, 1900.0, 3100.0)
        val step = (n * 0.78f / seq.size).toInt().coerceAtLeast(1)
        seq.forEachIndexed { idx, f ->
            val start = idx * step
            for (j in 0 until step) {
                if (start + j >= n) break
                val t = j.toDouble() / sr
                val env = (j / 30.0).coerceIn(0.0, 1.0) * ((step - j) / 40.0).coerceIn(0.0, 1.0)
                buf[start + j] = (sin(2.0 * PI * f * t) * env).toFloat()
            }
        }
        return SfxSynthesizers.toShortPcm(buf, 0.78f)
    }

    private fun radarPing(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val env = (t / 0.004).coerceIn(0.0, 1.0) * exp(-t * 3.1)
            buf[i] = ((sin(2.0 * PI * 1420.0 * t) + 0.18 * sin(2.0 * PI * 2840.0 * t)) * env).toFloat()
        }
        SfxSynthesizers.addEarlyReflection(buf, sr, 95f, 0.24f)
        return SfxSynthesizers.toShortPcm(buf, 0.84f)
    }

    private fun servoWhir(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val u = i.toFloat() / n
            val f = 220.0 + 480.0 * sin(u * PI)
            phase += 2.0 * PI * f / sr
            val env = sin(u * PI).toFloat().pow(0.8f)
            val nz = (rng.nextFloat() * 2f - 1f) * 0.12f
            buf[i] = ((sin(phase) * 0.6 + sin(phase * 3.0) * 0.22).toFloat() + nz) * env
        }
        return SfxSynthesizers.toShortPcm(buf, 0.80f)
    }

    private fun bassGlitchDrop(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val u = i.toFloat() / n
            val f = 38.0 + 180.0 * exp(-t * 11.0)
            phase += 2.0 * PI * f / sr
            val chop = if (((u * 12f).toInt() % 3) == 1 && u < 0.55f) 0.18f else 1f
            val sub = sin(phase).toFloat() * chop * exp(-t * 5.0).toFloat()
            val grit = (rng.nextFloat() * 2f - 1f) * exp(-t * 24.0).toFloat() * 0.25f * chop
            buf[i] = sub + grit
        }
        return SfxSynthesizers.toShortPcm(buf, 0.88f)
    }

    private fun dialToneBlip(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            if (t <= 0.26) {
                val env = (t / 0.005).coerceIn(0.0, 1.0) * (1.0 - ((t - 0.22) / 0.04).coerceIn(0.0, 1.0))
                buf[i] = ((sin(2.0 * PI * 350.0 * t) + sin(2.0 * PI * 440.0 * t)) * 0.5 * env).toFloat()
            }
        }
        return SfxSynthesizers.toShortPcm(buf, 0.78f)
    }

    private fun matrixDecode(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var tPos = 0.0f
        var idx = 0
        while (tPos < durationSec - 0.06f) {
            val start = (tPos * sr).toInt()
            val freq = 900.0 + (idx % 7) * 320.0 + rng.nextDouble(0.0, 260.0)
            val tickLen = (sr * 0.036f).toInt()
            for (j in 0 until tickLen) {
                if (start + j >= n) break
                val t = j.toDouble() / sr
                val env = exp(-t * 72.0)
                buf[start + j] += ((sin(2.0 * PI * freq * t) + 0.35 * sin(2.0 * PI * freq * 2.4 * t)) * env * 0.45).toFloat()
            }
            tPos += 0.038f
            idx++
        }
        SfxSynthesizers.addEarlyReflection(buf, sr, 34f, 0.16f)
        return SfxSynthesizers.toShortPcm(buf, 0.80f)
    }

    private fun armorImpact(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        val freqs = doubleArrayOf(310.0, 588.0, 940.0, 1460.0)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val subF = 55.0 + 130.0 * exp(-t * 28.0)
            phase += 2.0 * PI * subF / sr
            var metal = 0.0
            freqs.forEachIndexed { idx, f ->
                metal += sin(2.0 * PI * f * t) * exp(-t * (9.0 + idx * 3.5)) * 0.28
            }
            val clang = (rng.nextFloat() * 2f - 1f) * exp(-t * 58.0).toFloat() * 0.55f
            buf[i] = (sin(phase) * exp(-t * 12.0) * 0.72 + metal).toFloat() + clang
        }
        return SfxSynthesizers.toShortPcm(buf, 0.90f)
    }

    private fun swordClash(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        val steel = doubleArrayOf(1840.0, 2760.0, 4120.0, 5680.0)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val strike = (rng.nextFloat() * 2f - 1f) * exp(-t * 55.0).toFloat() * 0.65f
            var ring = 0.0
            steel.forEachIndexed { idx, f ->
                ring += sin(2.0 * PI * f * t) * exp(-t * (3.2 + idx * 1.4)) * (0.42 / (idx * 0.6 + 1))
            }
            buf[i] = strike + ring.toFloat()
        }
        SfxSynthesizers.addEarlyReflection(buf, sr, 42f, 0.20f)
        return SfxSynthesizers.toShortPcm(buf, 0.86f)
    }

    private fun levelUpChime(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val notes = listOf(0.0f to 523.25, 0.09f to 659.25, 0.18f to 783.99, 0.27f to 1046.5)
        for ((onset, freq) in notes) {
            val start = (sr * onset).toInt()
            for (i in start until n) {
                val t = (i - start).toDouble() / sr
                val env = (t / 0.004).coerceIn(0.0, 1.0) * exp(-t * 3.8)
                buf[i] += ((sin(2.0 * PI * freq * t) + 0.28 * sin(4.0 * PI * freq * t)) * env * 0.36).toFloat()
            }
        }
        SfxSynthesizers.addEarlyReflection(buf, sr, 44f, 0.18f)
        return SfxSynthesizers.toShortPcm(buf, 0.84f)
    }

    private fun powerSweep(sr: Int, durationSec: Float, rising: Boolean): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val u = i.toFloat() / n
            val f = if (rising) 140.0 * (1280.0 / 140.0).pow(u.toDouble()) else 1280.0 * (105.0 / 1280.0).pow(u.toDouble())
            phase += 2.0 * PI * f / sr
            val env = sin(u * PI).toFloat().pow(0.8f)
            val tone = sin(phase) * 0.65 + sin(phase * 1.5) * 0.30 + sin(phase * 2.0) * 0.22
            buf[i] = tone.toFloat() * env
        }
        return SfxSynthesizers.toShortPcm(buf, 0.84f)
    }

    private fun coinCollect(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val notes = listOf(0.0f to 987.77, 0.075f to 1318.51)
        for ((onset, freq) in notes) {
            val start = (sr * onset).toInt()
            for (i in start until n) {
                val t = (i - start).toDouble() / sr
                val env = (t / 0.002).coerceIn(0.0, 1.0) * exp(-t * 10.0)
                buf[i] += ((sin(2.0 * PI * freq * t) + 0.18 * sin(4.0 * PI * freq * t)) * env * 0.56).toFloat()
            }
        }
        return SfxSynthesizers.toShortPcm(buf, 0.84f)
    }

    private fun lootDropSparkle(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        val chord = doubleArrayOf(1174.66, 1567.98, 2093.0, 2637.02, 3135.96)
        for (k in 0 until 8) {
            val start = (k * sr * 0.052f).toInt()
            val f = chord[rng.nextInt(chord.size)]
            for (i in start until n) {
                val t = (i - start).toDouble() / sr
                buf[i] += (sin(2.0 * PI * f * t) * exp(-t * 6.5) * 0.28).toFloat()
            }
        }
        SfxSynthesizers.addEarlyReflection(buf, sr, 42f, 0.20f)
        return SfxSynthesizers.toShortPcm(buf, 0.84f)
    }

    private fun shieldRecharge(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        var p1 = 0.0
        var p2 = 0.0
        for (i in 0 until n) {
            val u = i.toFloat() / n
            val f1 = 180.0 + 520.0 * u.pow(1.2f)
            val f2 = f1 * 1.498
            p1 += 2.0 * PI * f1 / sr
            p2 += 2.0 * PI * f2 / sr
            val shimmer = 0.82f + 0.18f * sin(2.0 * PI * 24.0 * i / sr).toFloat()
            val env = sin(u * PI).toFloat().pow(0.75f)
            buf[i] = (sin(p1).toFloat() * 0.55f + sin(p2).toFloat() * 0.40f) * shimmer * env
        }
        return SfxSynthesizers.toShortPcm(buf, 0.82f)
    }

    private fun criticalHit(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val f = 52.0 + 240.0 * exp(-t * 36.0)
            phase += 2.0 * PI * f / sr
            val sub = sin(phase) * exp(-t * 14.0) * 0.78
            val ping = sin(2.0 * PI * 2240.0 * t) * exp(-t * 18.0) * 0.44
            val snap = (rng.nextFloat() * 2f - 1f) * exp(-t * 68.0).toFloat() * 0.52f
            buf[i] = (sub + ping).toFloat() + snap
        }
        return SfxSynthesizers.toShortPcm(buf, 0.90f)
    }

    private fun errorBuzzer(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            if (t <= 0.28) {
                val sq = if (sin(2.0 * PI * 148.0 * t) >= 0.0) 1.0 else -1.0
                val sq2 = if (sin(2.0 * PI * 155.0 * t) >= 0.0) 1.0 else -1.0
                val env = (t / 0.004).coerceIn(0.0, 1.0) * (1.0 - ((t - 0.22) / 0.06).coerceIn(0.0, 1.0))
                buf[i] = ((sq + sq2) * 0.35 * env).toFloat()
            }
        }
        return SfxSynthesizers.toShortPcm(buf, 0.78f)
    }

    private fun warningSiren(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val u = i.toFloat() / n
            val pulse = 0.5f + 0.5f * sin(2.0 * PI * 4.0 * u).toFloat()
            val f = 580.0 + 460.0 * pulse
            phase += 2.0 * PI * f / sr
            val env = sin(u * PI).toFloat().pow(0.55f) * (0.45f + 0.55f * pulse)
            buf[i] = (sin(phase) * 0.78 + sin(phase * 2.0) * 0.22).toFloat() * env
        }
        return SfxSynthesizers.toShortPcm(buf, 0.80f)
    }

    private fun goStartChime(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val chord = doubleArrayOf(880.0, 1108.73, 1318.51, 1760.0)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val env = (t / 0.004).coerceIn(0.0, 1.0) * exp(-t * 3.0)
            var s = 0.0
            for (f in chord) s += sin(2.0 * PI * f * t)
            buf[i] = ((s / chord.size) * env).toFloat()
        }
        SfxSynthesizers.addEarlyReflection(buf, sr, 42f, 0.20f)
        return SfxSynthesizers.toShortPcm(buf, 0.86f)
    }

    private fun reloadClick(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        val taps = listOf(0.0f to 1.0f, 0.075f to 0.78f, 0.17f to 0.92f)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            var sum = 0f
            for ((o, amp) in taps) {
                val dt = t - o
                if (dt >= 0f && dt < 0.055f) {
                    val metal = sin(2.0 * PI * (1350.0 + o * 2400.0) * dt).toFloat() * 0.45f
                    val nz = (rng.nextFloat() * 2f - 1f) * 0.65f
                    sum += (metal + nz) * exp(-dt * 125f) * amp
                }
            }
            buf[i] = sum
        }
        return SfxSynthesizers.toShortPcm(buf, 0.84f)
    }

    private fun explosionPunch(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        var lp = 0f
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val f = 34.0 + 145.0 * exp(-t * 14.0)
            phase += 2.0 * PI * f / sr
            val boom = sin(phase) * exp(-t * 3.8) * 0.82
            val noise = (rng.nextFloat() * 2f - 1f) * exp(-t * 5.2).toFloat()
            lp += 0.22f * (noise - lp)
            buf[i] = boom.toFloat() + lp * 0.78f
        }
        return SfxSynthesizers.toShortPcm(buf, 0.92f)
    }

    private fun radioSquelch(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            if (t < 0.075f) {
                buf[i] = sin(2.0 * PI * 1820.0 * t).toFloat() * 0.62f * exp(-t * 12f)
            } else if (t < 0.19f) {
                val dt = t - 0.075f
                buf[i] = (rng.nextFloat() * 2f - 1f) * exp(-dt * 28f) * 0.75f
            }
        }
        return SfxSynthesizers.toShortPcm(buf, 0.78f)
    }

    // === Video-Matched Kinetic Motion DSP ===

    private fun typingBurstMech(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        val offsets = listOf(0.01f, 0.068f, 0.122f, 0.185f, 0.24f, 0.30f, 0.37f)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            var sum = 0f
            for ((idx, o) in offsets.withIndex()) {
                val dt = t - o
                if (dt >= 0f && dt < 0.032f) {
                    val f = 1600.0 + (idx % 3) * 380.0
                    val click = (rng.nextFloat() * 2f - 1f) * 0.55f + sin(2.0 * PI * f * dt).toFloat() * 0.45f
                    sum += click * exp(-dt * 185f)
                }
            }
            buf[i] = sum
        }
        return SfxSynthesizers.toShortPcm(buf, 0.80f)
    }

    private fun cursorClickPop(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            val snap = if (t < 0.025f) ((rng.nextFloat() * 2f - 1f) * 0.5f + sin(2.0 * PI * 2400.0 * t).toFloat() * 0.5f) * exp(-t * 210f) else 0f
            val popF = 420.0 + 780.0 * (1f - exp(-t * 36f))
            val pop = sin(2.0 * PI * popF * t).toFloat() * exp(-t * 26f) * 0.58f
            buf[i] = snap + pop
        }
        return SfxSynthesizers.toShortPcm(buf, 0.84f)
    }

    private fun coinCounterRoll(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        val ticks = 9
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            var sum = 0f
            for (k in 0 until ticks) {
                val o = k * 0.068f
                val dt = t - o
                if (dt >= 0f && dt < 0.055f) {
                    val f = 1320.0 + k * 95.0
                    val nz = (rng.nextFloat() * 2f - 1f) * 0.14f
                    sum += (sin(2.0 * PI * f * dt).toFloat() * 0.5f + nz) * exp(-dt * 95f)
                }
            }
            if (t >= 0.62f) {
                val dt = t - 0.62f
                sum += (sin(2.0 * PI * 1567.98 * dt).toFloat() * 0.55f + sin(2.0 * PI * 2093.0 * dt).toFloat() * 0.45f) * exp(-dt * 7.5f)
            }
            buf[i] = sum
        }
        return SfxSynthesizers.toShortPcm(buf, 0.86f)
    }

    private fun checkmarkSparkle(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val notes = listOf(0.0f to 1046.5, 0.055f to 1318.5, 0.11f to 1760.0)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            var sum = 0f
            for ((o, f) in notes) {
                val dt = t - o
                if (dt >= 0f) {
                    sum += (sin(2.0 * PI * f * dt).toFloat() * 0.7f + sin(2.0 * PI * f * 2.0 * dt).toFloat() * 0.25f) * exp(-dt * 12f)
                }
            }
            buf[i] = sum
        }
        return SfxSynthesizers.toShortPcm(buf, 0.84f)
    }

    private fun hazardPulseWarn(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val pulses = listOf(0.0f, 0.34f, 0.68f)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            var sum = 0f
            for (o in pulses) {
                val dt = t - o
                if (dt >= 0f && dt < 0.26f) {
                    val f = 520.0 + 180.0 * sin(2.0 * PI * 6.0 * dt)
                    sum += (sin(2.0 * PI * f * dt).toFloat() * 0.72f + sin(2.0 * PI * 110.0 * dt).toFloat() * 0.28f) * exp(-dt * 7.5f)
                }
            }
            buf[i] = sum
        }
        return SfxSynthesizers.toShortPcm(buf, 0.82f)
    }

    private fun stopwatchTickFast(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        val ticks = listOf(0.0f, 0.11f, 0.22f, 0.33f, 0.42f)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            var sum = 0f
            for ((idx, o) in ticks.withIndex()) {
                val dt = t - o
                if (dt >= 0f && dt < 0.04f) {
                    val f = if (idx % 2 == 0) 2150.0 else 1680.0
                    sum += (sin(2.0 * PI * f * dt).toFloat() * 0.65f + (rng.nextFloat() * 2f - 1f) * 0.35f) * exp(-dt * 195f)
                }
            }
            buf[i] = sum
        }
        return SfxSynthesizers.toShortPcm(buf, 0.82f)
    }

    private fun dossierStampHit(sr: Int, durationSec: Float, seed: Int): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        val rng = Random(seed)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val f = 52.0 + 165.0 * exp(-t * 28.0)
            phase += 2.0 * PI * f / sr
            val thud = sin(phase).toFloat() * exp(-t * 14.0).toFloat() * 0.85f
            val smack = (rng.nextFloat() * 2f - 1f) * exp(-t * 72.0).toFloat() * 0.58f
            buf[i] = thud + smack
        }
        return SfxSynthesizers.toShortPcm(buf, 0.90f)
    }

    private fun followButtonChime(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            val click = if (t < 0.025f) sin(2.0 * PI * 1900.0 * t).toFloat() * exp(-t * 200f) * 0.6f else 0f
            val dt = (t - 0.03f).coerceAtLeast(0f)
            val chime = if (t >= 0.03f) {
                (sin(2.0 * PI * 880.0 * dt).toFloat() * 0.55f +
                    sin(2.0 * PI * 1318.5 * dt).toFloat() * 0.45f * (dt / 0.04f).coerceIn(0f, 1f)) * exp(-dt * 9.5f)
            } else 0f
            buf[i] = click + chime
        }
        return SfxSynthesizers.toShortPcm(buf, 0.85f)
    }

    private fun inboxPopPing(sr: Int, durationSec: Float): ShortArray {
        val n = (sr * durationSec).toInt()
        val buf = FloatArray(n)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            val env = exp(-t * 11.5f) * (t / 0.004f).coerceIn(0f, 1f)
            val n1 = sin(2.0 * PI * 1174.66 * t).toFloat() * 0.62f
            val n2 = if (t > 0.065f) sin(2.0 * PI * 1760.0 * (t - 0.065f)).toFloat() * exp(-(t - 0.065f) * 10f) * 0.58f else 0f
            buf[i] = n1 * env + n2
        }
        return SfxSynthesizers.toShortPcm(buf, 0.84f)
    }
}
