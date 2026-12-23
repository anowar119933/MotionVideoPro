package com.example.media

import com.example.data.SfxCueType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Modular offline procedural PCM synthesizer for all Section 11 (ক–জ) expanded sound effects
 * and 5 musical Background Music (BGM) mood loops.
 * Runs 100% locally in RAM at 22,050 Hz mono 16-bit PCM.
 */
internal object SfxSynthesizersExtra {

    fun synthesize(type: SfxCueType, sr: Int): ShortArray = when (type) {
        // ক) Transitions & UI
        SfxCueType.CAMERA_FLASH -> flashPop(sr)

        // খ) Human Emotions & Vocal SFX
        SfxCueType.LAUGH_LOUD -> multiBurstVocal(sr, 0.85f, 340.0, 0.13f, 0.22f, 16500f, 201)
        SfxCueType.CHUCKLE_SOFT -> multiBurstVocal(sr, 0.50f, 430.0, 0.09f, 0.12f, 11500f, 202)
        SfxCueType.SARCASTIC_LAUGH -> multiBurstVocal(sr, 0.72f, 280.0, 0.16f, 0.18f, 14500f, 203, descending = true)
        SfxCueType.WAIL_CRY -> wailTone(sr, 0.95f, 520.0, 340.0, 14500f)
        SfxCueType.PANTING -> breathCycles(sr, 0.90f, 4, 204, 11500f)
        SfxCueType.THROAT_CLEAR -> throatClear(sr, 205)
        SfxCueType.SNEEZE -> sneeze(sr, 206)
        SfxCueType.WHISPER_VOICE -> noiseEnvelope(sr, 0.75f, 0.32f, 6.5f, 9200f, 207)
        SfxCueType.CROWD_MURMUR -> noiseEnvelope(sr, 1.05f, 0.10f, 2.8f, 9800f, 208)
        SfxCueType.WHISTLE_CHEER -> sweepHarmonic(sr, 0.55f, 1180.0, 2120.0, 13000f, 1.4)

        // গ) Action, Fight & Movement
        SfxCueType.FOOTSTEPS_DIRT -> rhythmicNoiseSteps(sr, listOf(0.0f, 0.28f, 0.56f, 0.84f), 0.16f, 12800f, 209)
        SfxCueType.RUNNING_STEPS -> rhythmicNoiseSteps(sr, listOf(0.0f, 0.14f, 0.28f, 0.42f, 0.56f, 0.70f, 0.84f), 0.22f, 14800f, 210)
        SfxCueType.BODY_FALL_THUD -> thudBurst(sr, 0.42f, 130.0, 34.0, 22000f, 0.45f, 211)
        SfxCueType.DISH_BREAK -> ceramicBreak(sr, 0.58f, 212)
        SfxCueType.CHAIR_FALL -> clatterHits(sr, listOf(0.0f to 1.0f, 0.16f to 0.72f, 0.30f to 0.45f), 260.0, 19000f, 213)
        SfxCueType.DOOR_CREAK -> creakSweep(sr, 0.72f, 190.0, 340.0, 13500f, 214)
        SfxCueType.DOOR_SLAM -> thudBurst(sr, 0.38f, 145.0, 42.0, 23000f, 0.62f, 215)
        SfxCueType.DOOR_KNOCK -> clatterHits(sr, listOf(0.0f to 1.0f, 0.17f to 0.92f, 0.34f to 1.0f), 220.0, 18500f, 216)

        // ঘ) Village & Nature Ambience
        SfxCueType.FOX_HOWL -> foxCall(sr, 0.95f)
        SfxCueType.THUNDER_RUMBLE -> thunderRumble(sr, 1.35f, 217)
        SfxCueType.BOAT_PADDLE -> rhythmicNoiseSteps(sr, listOf(0.0f, 0.48f), 0.14f, 11800f, 218, softSplash = true)
        SfxCueType.WATER_SPLASH -> splashNoise(sr, 0.58f, 219)
        SfxCueType.TUBEWELL_PUMP -> tubewellPump(sr, 220)
        SfxCueType.DHEKI_POUND -> clatterHits(sr, listOf(0.0f to 1.0f, 0.48f to 0.95f, 0.96f to 1.0f), 118.0, 19500f, 221)

        // ঙ) City, Market & Vehicle SFX
        SfxCueType.BUS_HORN -> chordHorn(sr, 0.68f, listOf(293.7, 369.9, 440.0), 15500f)
        SfxCueType.TRUCK_HORN -> chordHorn(sr, 0.76f, listOf(185.0, 233.1, 277.2), 16500f)
        SfxCueType.MOTORCYCLE_REV -> motorRev(sr, 0.85f, 222)
        SfxCueType.RICKSHAW_BELL -> bellDouble(sr, 0.52f, listOf(1960.0, 2940.0, 3920.0), 13500f)
        SfxCueType.TRAIN_CHUG -> trainChug(sr, 1.15f, 223)
        SfxCueType.BAZAAR_CROWD -> noiseEnvelope(sr, 1.15f, 0.14f, 4.2f, 11200f, 224)
        SfxCueType.TEA_SPOON_STIR -> metalTinks(sr, listOf(0.0f, 0.14f, 0.28f, 0.42f, 0.58f), 2680.0, 11800f)
        SfxCueType.MONEY_COUNTING -> paperRiffle(sr, 0.68f, 7, 225)

        // চ) Political, Office & Official SFX
        SfxCueType.MIC_TEST_ECHO -> micTestEcho(sr)
        SfxCueType.FIRE_TRUCK_BELL -> bellDouble(sr, 0.78f, listOf(1240.0, 2480.0, 3120.0), 15000f, rapid = true)
        SfxCueType.HANDCUFF_CLICK -> metalTinks(sr, listOf(0.0f, 0.08f, 0.16f), 1920.0, 15500f)
        SfxCueType.COURT_GAVEL -> clatterHits(sr, listOf(0.0f to 1.0f, 0.34f to 0.96f), 320.0, 21500f, 226)
        SfxCueType.SCHOOL_BELL -> schoolBell(sr, 0.92f)
        SfxCueType.PHONE_RINGTONE -> phoneRingtone(sr, 0.88f)
        SfxCueType.AZAN_AMBIENCE -> azanSoftCall(sr, 1.35f)
        SfxCueType.TEMPLE_BELL -> resonantBell(sr, 1.15f, listOf(528.0, 1056.0, 1584.0), 13500f)

        // ছ) Animals, Birds & Insects
        SfxCueType.GOAT_BLEAT -> goatBleat(sr, 0.62f)
        SfxCueType.SNAKE_HISS -> noiseEnvelope(sr, 0.68f, 0.72f, 2.0f, 13000f, 227)
        SfxCueType.BAT_WINGS -> rhythmicNoiseSteps(sr, listOf(0.0f, 0.11f, 0.22f, 0.33f, 0.44f), 0.30f, 11800f, 228)
        SfxCueType.CUCKOO_KOOHU -> cuckooCall(sr, 0.82f)
        SfxCueType.DUCK_QUACK -> duckQuack(sr, 0.56f)
        SfxCueType.MOSQUITO_BUZZ -> mosquitoBuzz(sr, 0.82f)

        // জ) Background Music / Moods (BGM) — Musical 2.4s to 2.8s seamless loops!
        SfxCueType.BGM_SAD_FLUTE_PIANO -> bgmSadFlutePiano(sr, 2.6f)
        SfxCueType.BGM_SUSPENSE_THRILLER -> bgmSuspenseThriller(sr, 2.4f)
        SfxCueType.BGM_HORROR_SCARY -> bgmHorrorScary(sr, 2.6f)
        SfxCueType.BGM_FUNNY_COMEDY -> bgmFunnyComedy(sr, 2.2f)
        SfxCueType.BGM_ACTION_CHASE -> bgmActionChase(sr, 2.2f)

        else -> ShortArray(0)
    }

    private fun clampShort(v: Double): Short =
        v.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()

    private fun flashPop(sr: Int): ShortArray {
        val len = (sr * 0.32f).toInt()
        val rng = Random(301)
        var ph = 0.0
        return ShortArray(len) { i ->
            val t = i.toFloat() / sr
            val shutter = if (t < 0.04f) (rng.nextFloat() * 2f - 1f) * exp(-t * 95.0).toFloat() * 0.9f else 0f
            ph += 2.0 * PI * (1200.0 + t * 2400.0) / sr
            val whine = if (t > 0.03f) sin(ph) * exp(-(t - 0.03f) * 9.0) * 0.32 else 0.0
            clampShort((shutter + whine) * 16500.0)
        }
    }

    private fun multiBurstVocal(
        sr: Int, dur: Float, baseF: Double, seg: Float, grit: Float, amp: Float, seed: Int, descending: Boolean = false
    ): ShortArray {
        val len = (sr * dur).toInt()
        val rng = Random(seed)
        var ph = 0.0
        return ShortArray(len) { i ->
            val t = i.toFloat() / sr
            val p = t / dur
            val burstIdx = (t / seg).toInt()
            val lt = (t % seg) / seg
            val shift = if (descending) -burstIdx * 22.0 else (burstIdx % 3) * 42.0
            val f = (baseF + shift + sin(lt * PI) * 90.0).coerceAtLeast(110.0)
            ph += 2.0 * PI * f / sr
            val env = sin(lt * PI).toFloat() * (1f - p * 0.45f)
            val v = sin(ph) * 0.65 + sin(ph * 2.0) * 0.2 + (rng.nextFloat() * 2f - 1f) * grit
            clampShort(v * env * amp)
        }
    }

    private fun wailTone(sr: Int, dur: Float, fStart: Double, fEnd: Double, amp: Float): ShortArray {
        val len = (sr * dur).toInt()
        var ph = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val wave = abs(sin(t * 7.5))
            val f = fStart + (fEnd - fStart) * p + sin(t * 24.0) * 28.0
            ph += 2.0 * PI * f / sr
            val env = sin(p * PI).toFloat() * (0.45f + 0.55f * wave.toFloat())
            clampShort((sin(ph) * 0.78 + sin(ph * 2.0) * 0.22) * env * amp)
        }
    }

    private fun breathCycles(sr: Int, dur: Float, cycles: Int, seed: Int, amp: Float): ShortArray {
        val len = (sr * dur).toInt()
        val rng = Random(seed)
        var last = 0f
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val c = (p * cycles) % 1f
            val env = sin(c * PI).toFloat()
            last += ((rng.nextFloat() * 2f - 1f) - last) * 0.28f
            clampShort((last * env * amp * 1.6f).toDouble())
        }
    }

    private fun throatClear(sr: Int, seed: Int): ShortArray {
        val len = (sr * 0.36f).toInt()
        val rng = Random(seed)
        var ph = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val active = if (p < 0.40f) sin((p / 0.40f) * PI).toFloat() else if (p > 0.52f) sin(((p - 0.52f) / 0.48f) * PI).toFloat() else 0f
            ph += 2.0 * PI * 145.0 / sr
            val grit = (rng.nextFloat() * 2f - 1f) * 0.55 + sin(ph) * 0.45
            clampShort(grit * active * 15000.0)
        }
    }

    private fun sneeze(sr: Int, seed: Int): ShortArray {
        val len = (sr * 0.48f).toInt()
        val rng = Random(seed)
        var last = 0f
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val n = rng.nextFloat() * 2f - 1f
            if (p < 0.36f) {
                last += (n - last) * 0.16f
                clampShort(last * sin((p / 0.36f) * PI) * 8500.0)
            } else {
                val ep = (p - 0.36f) / 0.64f
                last += (n - last) * 0.72f
                clampShort(last * exp(-ep * 5.0) * 19500.0)
            }
        }
    }

    private fun noiseEnvelope(sr: Int, dur: Float, cut: Float, modHz: Float, amp: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt()
        val rng = Random(seed)
        var last = 0f
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val env = sin(p * PI).toFloat() * (0.55f + 0.45f * abs(sin(t * modHz)).toFloat())
            last += ((rng.nextFloat() * 2f - 1f) - last) * cut
            clampShort((last * env * amp).toDouble())
        }
    }

    private fun sweepHarmonic(sr: Int, dur: Float, f0: Double, f1: Double, amp: Float, decay: Double): ShortArray {
        val len = (sr * dur).toInt()
        var ph = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val f = f0 + (f1 - f0) * sin(p * PI * 0.85)
            ph += 2.0 * PI * f / sr
            val env = sin(p * PI).toFloat() * exp(-p * decay * 0.35).toFloat()
            clampShort((sin(ph) * 0.85 + sin(ph * 2.0) * 0.15) * env * amp)
        }
    }

    private fun rhythmicNoiseSteps(sr: Int, times: List<Float>, cut: Float, amp: Float, seed: Int, softSplash: Boolean = false): ShortArray {
        val dur = (times.maxOrNull() ?: 0f) + 0.32f
        val len = (sr * dur).toInt()
        val out = FloatArray(len)
        val rng = Random(seed)
        times.forEach { stSec ->
            val st = (stSec * sr).toInt()
            val hLen = (sr * if (softSplash) 0.28f else 0.12f).toInt()
            var last = 0f
            for (j in 0 until hLen) {
                val idx = st + j
                if (idx >= len) break
                val lt = j.toFloat() / hLen
                last += ((rng.nextFloat() * 2f - 1f) - last) * cut
                val env = if (softSplash) sin(lt * PI).toFloat() else exp(-lt * 9.0).toFloat()
                out[idx] += last * env
            }
        }
        return ShortArray(len) { clampShort((out[it].coerceIn(-1f, 1f) * amp).toDouble()) }
    }

    private fun thudBurst(sr: Int, dur: Float, f0: Double, f1: Double, amp: Float, grit: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt()
        val rng = Random(seed)
        var ph = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            ph += 2.0 * PI * (f0 + (f1 - f0) * p) / sr
            val env = exp(-p * 6.5).toFloat()
            val n = (rng.nextFloat() * 2f - 1f) * grit * exp(-p * 12.0).toFloat()
            clampShort((sin(ph) * 0.78 + n).coerceIn(-1.0, 1.0) * env * amp)
        }
    }

    private fun ceramicBreak(sr: Int, dur: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt()
        val rng = Random(seed)
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val env = exp(-p * 4.8).toFloat()
            val clink = sin(i * 0.85) * 0.35 + sin(i * 1.42) * 0.30
            clampShort(((rng.nextFloat() * 2f - 1f) * 0.45 + clink).coerceIn(-1.0, 1.0) * env * 16500.0)
        }
    }

    private fun clatterHits(sr: Int, hits: List<Pair<Float, Float>>, freq: Double, amp: Float, seed: Int): ShortArray {
        val dur = (hits.maxOfOrNull { it.first } ?: 0f) + 0.22f
        val len = (sr * dur).toInt()
        val out = FloatArray(len)
        val rng = Random(seed)
        for ((sec, g) in hits) {
            val st = (sec * sr).toInt()
            val hLen = (sr * 0.14f).toInt()
            var ph = 0.0
            for (j in 0 until hLen) {
                val idx = st + j
                if (idx >= len) break
                val lt = j.toFloat() / hLen
                ph += 2.0 * PI * (freq * (1.0 - lt * 0.35)) / sr
                val env = exp(-lt * 12.0).toFloat() * g
                out[idx] += (sin(ph) * 0.65 + (rng.nextFloat() * 2f - 1f) * 0.35).toFloat() * env
            }
        }
        return ShortArray(len) { clampShort((out[it].coerceIn(-1f, 1f) * amp).toDouble()) }
    }

    private fun creakSweep(sr: Int, dur: Float, f0: Double, f1: Double, amp: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt()
        val rng = Random(seed)
        var ph = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val pulse = 0.35 + 0.65 * abs(sin(t * 28.0))
            ph += 2.0 * PI * (f0 + (f1 - f0) * p + sin(t * 16.0) * 35.0) / sr
            val v = sin(ph) * 0.6 + sin(ph * 3.0) * 0.25 + (rng.nextFloat() * 2f - 1f) * 0.15
            clampShort(v * pulse * sin(p * PI) * amp)
        }
    }

    private fun foxCall(sr: Int, dur: Float): ShortArray {
        val len = (sr * dur).toInt()
        val notes = listOf(0.18f to 580.0, 0.20f to 820.0, 0.24f to 700.0, 0.32f to 980.0)
        val out = ShortArray(len)
        var cur = 0
        var ph = 0.0
        for ((d, f) in notes) {
            val nLen = (sr * d).toInt()
            for (j in 0 until nLen) {
                val idx = cur + j
                if (idx >= len) break
                val lt = j.toFloat() / nLen
                ph += 2.0 * PI * (f + sin(lt * PI) * 160.0) / sr
                out[idx] = clampShort(sin(ph) * sin(lt * PI) * 13500.0)
            }
            cur += nLen
        }
        return out
    }

    private fun thunderRumble(sr: Int, dur: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt()
        val rng = Random(seed)
        var last = 0f
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val env = sin(p * PI).toFloat() * (0.65f + 0.35f * sin(p * 18.0).toFloat())
            last += ((rng.nextFloat() * 2f - 1f) - last) * 0.055f
            clampShort(last * env * 24000.0)
        }
    }

    private fun splashNoise(sr: Int, dur: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt()
        val rng = Random(seed)
        var last = 0f
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val cut = (0.48f - p * 0.28f).coerceAtLeast(0.12f)
            last += ((rng.nextFloat() * 2f - 1f) - last) * cut
            val env = sin((p.coerceAtMost(0.25f) / 0.25f) * PI * 0.5).toFloat() * exp(-p * 3.8).toFloat()
            clampShort(last * env * 18500.0)
        }
    }

    private fun tubewellPump(sr: Int, seed: Int): ShortArray {
        val len = (sr * 0.96f).toInt()
        val rng = Random(seed)
        var ph = 0.0
        var last = 0f
        return ShortArray(len) { i ->
            val t = i.toFloat() / sr
            val c = (t / 0.32f) % 1f
            ph += 2.0 * PI * (180.0 + c * 95.0) / sr
            val sq = if (c < 0.38f) sin(ph) * 0.45 * sin((c / 0.38f) * PI) else 0.0
            last += ((rng.nextFloat() * 2f - 1f) - last) * 0.28f
            val water = if (c > 0.35f) last * 0.65 * sin(((c - 0.35f) / 0.65f) * PI) else 0.0
            clampShort((sq + water) * 16500.0)
        }
    }

    private fun chordHorn(sr: Int, dur: Float, freqs: List<Double>, amp: Float): ShortArray {
        val len = (sr * dur).toInt()
        val ph = DoubleArray(freqs.size)
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val env = if (p < 0.08f) p / 0.08f else if (p > 0.85f) (1f - p) / 0.15f else 1f
            var s = 0.0
            for (k in freqs.indices) {
                ph[k] += 2.0 * PI * freqs[k] / sr
                s += (sin(ph[k]) * 0.7 + sin(ph[k] * 2.0) * 0.3) / freqs.size
            }
            clampShort(s * env * amp)
        }
    }

    private fun motorRev(sr: Int, dur: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt()
        val rng = Random(seed)
        var ph = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val f = 58.0 + sin(p * PI) * 175.0
            ph += 2.0 * PI * f / sr
            val buzz = (sin(ph) * 0.55 + sin(ph * 2.0) * 0.30 + (rng.nextFloat() * 2f - 1f) * 0.15)
            clampShort(buzz * sin(p * PI) * 16500.0)
        }
    }

    private fun bellDouble(sr: Int, dur: Float, freqs: List<Double>, amp: Float, rapid: Boolean = false): ShortArray {
        val len = (sr * dur).toInt()
        val ph = DoubleArray(freqs.size)
        val hz = if (rapid) 11.0 else 4.2
        return ShortArray(len) { i ->
            val t = i.toFloat() / sr
            val pulse = exp(-((t % (1.0 / hz)) * 8.0))
            var s = 0.0
            for (k in freqs.indices) {
                ph[k] += 2.0 * PI * freqs[k] / sr
                s += sin(ph[k]) / freqs.size
            }
            clampShort(s * pulse * amp)
        }
    }

    private fun trainChug(sr: Int, dur: Float, seed: Int): ShortArray {
        val len = (sr * dur).toInt()
        val rng = Random(seed)
        var last = 0f
        return ShortArray(len) { i ->
            val t = i.toFloat() / sr
            val c = (t / 0.24f) % 1f
            val hit = if (c < 0.22f || (c > 0.30f && c < 0.46f)) 1.0 else 0.22
            last += ((rng.nextFloat() * 2f - 1f) - last) * 0.19f
            clampShort(last * hit * sin((t / dur) * PI) * 18500.0)
        }
    }

    private fun metalTinks(sr: Int, times: List<Float>, freq: Double, amp: Float): ShortArray {
        val dur = (times.maxOrNull() ?: 0f) + 0.20f
        val len = (sr * dur).toInt()
        val out = FloatArray(len)
        times.forEachIndexed { idx, sec ->
            val st = (sec * sr).toInt()
            val tLen = (sr * 0.14f).toInt()
            var ph = 0.0
            val f = freq + (idx % 3) * 210.0
            for (j in 0 until tLen) {
                val id = st + j
                if (id >= len) break
                val lt = j.toFloat() / sr
                ph += 2.0 * PI * f / sr
                out[id] += ((sin(ph) * 0.7 + sin(ph * 2.4) * 0.3) * exp(-lt * 22.0)).toFloat()
            }
        }
        return ShortArray(len) { clampShort((out[it].coerceIn(-1f, 1f) * amp).toDouble()) }
    }

    private fun paperRiffle(sr: Int, dur: Float, flicks: Int, seed: Int): ShortArray {
        val len = (sr * dur).toInt()
        val rng = Random(seed)
        var last = 0f
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val c = (p * flicks) % 1f
            val env = sin(c * PI).toFloat()
            last += ((rng.nextFloat() * 2f - 1f) - last) * 0.56f
            clampShort(last * env * 13500.0)
        }
    }

    private fun micTestEcho(sr: Int): ShortArray {
        val len = (sr * 0.88f).toInt()
        val rng = Random(229)
        var ph = 0.0
        return ShortArray(len) { i ->
            val t = i.toFloat() / sr
            val tap = if (t < 0.08f) exp(-t * 38.0) * 0.85 else 0.0
            ph += 2.0 * PI * (1280.0 + sin(t * 9.0) * 40.0) / sr
            val ring = if (t > 0.14f) sin(ph) * exp(-(t - 0.14f) * 3.4) * 0.38 else 0.0
            val breath = (rng.nextFloat() * 2f - 1f) * tap * 0.65
            clampShort((tap * sin(ph * 0.14) + ring + breath) * 16500.0)
        }
    }

    private fun schoolBell(sr: Int, dur: Float): ShortArray =
        bellDouble(sr, dur, listOf(980.0, 1960.0, 2940.0, 3420.0), 14500f, rapid = true)

    private fun phoneRingtone(sr: Int, dur: Float): ShortArray {
        val notes = listOf(0.11f to 659.25, 0.11f to 783.99, 0.11f to 987.77, 0.11f to 783.99, 0.20f to 1046.5, 0.22f to 987.77)
        val len = (sr * dur).toInt()
        val out = ShortArray(len)
        var cur = 0
        var ph = 0.0
        for ((d, f) in notes) {
            val nLen = (sr * d).toInt()
            for (j in 0 until nLen) {
                val id = cur + j
                if (id >= len) break
                val lt = j.toFloat() / sr
                ph += 2.0 * PI * f / sr
                out[id] = clampShort((sin(ph) * 0.8 + sin(ph * 2.0) * 0.2) * exp(-lt * 6.5) * 14500.0)
            }
            cur += nLen
        }
        return out
    }

    private fun azanSoftCall(sr: Int, dur: Float): ShortArray {
        val len = (sr * dur).toInt()
        var ph = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val freq = when {
                p < 0.35f -> 293.66
                p < 0.68f -> 329.63
                else -> 261.63
            } + sin(t * 5.2) * 5.0
            ph += 2.0 * PI * freq / sr
            val env = sin(p * PI).toFloat()
            val warm = sin(ph) * 0.68 + sin(ph * 2.0) * 0.20 + sin(ph * 3.0) * 0.08
            clampShort(warm * env * 9800.0)
        }
    }

    private fun resonantBell(sr: Int, dur: Float, freqs: List<Double>, amp: Float): ShortArray {
        val len = (sr * dur).toInt()
        val ph = DoubleArray(freqs.size)
        return ShortArray(len) { i ->
            val t = i.toFloat() / sr
            val env = exp(-t * 2.6).toFloat()
            var s = 0.0
            for (k in freqs.indices) {
                ph[k] += 2.0 * PI * freqs[k] / sr
                s += sin(ph[k]) / freqs.size
            }
            clampShort(s * env * amp)
        }
    }

    private fun goatBleat(sr: Int, dur: Float): ShortArray {
        val len = (sr * dur).toInt()
        var ph = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val trem = 0.45 + 0.55 * abs(sin(t * 26.0))
            ph += 2.0 * PI * (310.0 + sin(t * 14.0) * 28.0) / sr
            clampShort((sin(ph) * 0.6 + sin(ph * 2.0) * 0.3) * trem * sin(p * PI) * 14500.0)
        }
    }

    private fun cuckooCall(sr: Int, dur: Float): ShortArray {
        val len = (sr * dur).toInt()
        val out = ShortArray(len)
        val notes = listOf(0.0f to 698.46, 0.22f to 554.37, 0.46f to 698.46, 0.66f to 554.37)
        notes.forEach { (sec, f) ->
            val st = (sec * sr).toInt()
            val nLen = (sr * 0.16f).toInt()
            var ph = 0.0
            for (j in 0 until nLen) {
                val id = st + j
                if (id >= len) break
                val lt = j.toFloat() / nLen
                ph += 2.0 * PI * f / sr
                out[id] = clampShort(sin(ph) * sin(lt * PI) * 12500.0)
            }
        }
        return out
    }

    private fun duckQuack(sr: Int, dur: Float): ShortArray {
        val len = (sr * dur).toInt()
        var ph = 0.0
        return ShortArray(len) { i ->
            val t = i.toFloat() / sr
            val c = (t / 0.28f) % 1f
            ph += 2.0 * PI * (480.0 - c * 150.0) / sr
            val env = sin(c * PI).toFloat()
            clampShort((sin(ph) * 0.55 + sin(ph * 2.0) * 0.35 + sin(ph * 3.0) * 0.15) * env * 13500.0)
        }
    }

    private fun mosquitoBuzz(sr: Int, dur: Float): ShortArray {
        val len = (sr * dur).toInt()
        var ph = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val f = 540.0 + sin(t * 7.0) * 90.0
            ph += 2.0 * PI * f / sr
            val v = sin(ph) * 0.55 + sin(ph * 2.0) * 0.28
            clampShort(v * sin(p * PI) * (0.45 + 0.55 * sin(t * 4.5)) * 10500.0)
        }
    }

    // === জ) Musical Background Music (BGM) Mood Synthesizers ===
    private fun bgmSadFlutePiano(sr: Int, dur: Float): ShortArray {
        val len = (sr * dur).toInt()
        val melody = listOf(440.0, 392.0, 349.23, 329.63, 293.66, 329.63, 349.23, 261.63)
        val seg = dur / melody.size
        var phFlute = 0.0
        val bassPh = DoubleArray(2)
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val idx = (t / seg).toInt().coerceIn(0, melody.lastIndex)
            val lt = (t % seg) / seg
            val f = melody[idx] + sin(t * 5.2) * 3.0
            phFlute += 2.0 * PI * f / sr
            bassPh[0] += 2.0 * PI * 110.0 / sr
            bassPh[1] += 2.0 * PI * 164.81 / sr
            val flute = sin(phFlute) * sin(lt * PI) * 0.45
            val pad = (sin(bassPh[0]) + sin(bassPh[1]) * 0.7) * 0.16
            val fade = if (p < 0.08f) p / 0.08f else if (p > 0.90f) (1f - p) / 0.10f else 1f
            clampShort((flute + pad) * fade * 12500.0)
        }
    }

    private fun bgmSuspenseThriller(sr: Int, dur: Float): ShortArray {
        val len = (sr * dur).toInt()
        var ph1 = 0.0
        var ph2 = 0.0
        var phTick = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            ph1 += 2.0 * PI * 65.41 / sr
            ph2 += 2.0 * PI * 69.30 / sr
            phTick += 2.0 * PI * 220.0 / sr
            val pulse = 0.5 + 0.5 * sin(t * 6.0)
            val hit = exp(-((t % 0.40f) * 18.0))
            val fade = if (p < 0.06f) p / 0.06f else if (p > 0.90f) (1f - p) / 0.10f else 1f
            val v = (sin(ph1) * 0.4 + sin(ph2) * 0.35) * pulse + sin(phTick) * hit * 0.25
            clampShort(v * fade * 13000.0)
        }
    }

    private fun bgmHorrorScary(sr: Int, dur: Float): ShortArray {
        val len = (sr * dur).toInt()
        var phLow = 0.0
        var phHigh = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            phLow += 2.0 * PI * (55.0 + sin(t * 1.4) * 4.0) / sr
            phHigh += 2.0 * PI * (622.25 + sin(t * 2.8) * 18.0) / sr
            val swell = 0.45 + 0.55 * abs(sin(t * 1.2))
            val fade = if (p < 0.08f) p / 0.08f else if (p > 0.88f) (1f - p) / 0.12f else 1f
            val v = sin(phLow) * 0.55 + sin(phHigh) * 0.18 * swell
            clampShort(v * fade * 12500.0)
        }
    }

    private fun bgmFunnyComedy(sr: Int, dur: Float): ShortArray {
        val len = (sr * dur).toInt()
        val notes = listOf(261.63, 329.63, 392.0, 329.63, 293.66, 349.23, 440.0, 392.0)
        val seg = dur / notes.size
        var ph = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val idx = (t / seg).toInt().coerceIn(0, notes.lastIndex)
            val lt = (t % seg) / seg
            val bounceF = notes[idx] * (1.0 + if (lt < 0.12f) (0.12f - lt) * 1.8 else 0.0)
            ph += 2.0 * PI * bounceF / sr
            val env = exp(-lt * 5.2).toFloat()
            val fade = if (p < 0.04f) p / 0.04f else if (p > 0.90f) (1f - p) / 0.10f else 1f
            clampShort((sin(ph) * 0.72 + sin(ph * 2.0) * 0.25) * env * fade * 13500.0)
        }
    }

    private fun bgmActionChase(sr: Int, dur: Float): ShortArray {
        val len = (sr * dur).toInt()
        val bassSeq = listOf(110.0, 110.0, 130.81, 146.83, 110.0, 164.81, 146.83, 130.81)
        val seg = dur / bassSeq.size
        var ph = 0.0
        var phDrum = 0.0
        return ShortArray(len) { i ->
            val p = i.toFloat() / len
            val t = i.toFloat() / sr
            val idx = (t / seg).toInt().coerceIn(0, bassSeq.lastIndex)
            val lt = (t % seg) / seg
            ph += 2.0 * PI * bassSeq[idx] / sr
            phDrum += 2.0 * PI * (115.0 - lt * 70.0) / sr
            val env = exp(-lt * 4.0).toFloat()
            val drum = if (idx % 2 == 0) sin(phDrum) * exp(-lt * 10.0) * 0.55 else 0.0
            val fade = if (p < 0.04f) p / 0.04f else if (p > 0.90f) (1f - p) / 0.10f else 1f
            clampShort((sin(ph) * 0.65 * env + drum) * fade * 15000.0)
        }
    }
}
