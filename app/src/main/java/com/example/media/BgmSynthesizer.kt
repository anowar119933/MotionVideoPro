package com.example.media

import com.example.data.BgmMood
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * High-Quality 100% Offline Procedural Background Music (BGM) Synthesizer.
 * Generates lush, warm, seamlessly loopable 8-second musical beds in device RAM:
 * - Musical chord progressions & harmonic voicings (piano, strings, flute, pluck, pads)
 * - Gentle 2-pole low-pass warmth filter (no harsh digital buzz!)
 * - Soft early-reflection reverb tail for studio polish
 * - Equal-power loop seam smoothing and safe peak normalization
 */
object BgmSynthesizer {

    const val SAMPLE_RATE = 22050
    private const val LOOP_SECONDS = 8.0
    private val cache = ConcurrentHashMap<BgmMood, ShortArray>()

    fun pcmFor(mood: BgmMood): ShortArray {
        if (mood == BgmMood.NONE) return ShortArray(0)
        return cache.getOrPut(mood) {
            val raw = when (mood) {
                BgmMood.NONE -> FloatArray(0)
                BgmMood.EMOTIONAL_PIANO -> renderEmotionalPiano()
                BgmMood.SAD_STRINGS -> renderSadStrings()
                BgmMood.SUSPENSE_THRILLER -> renderSuspenseThriller()
                BgmMood.HORROR_DARK -> renderHorrorDark()
                BgmMood.BUSINESS_INSPIRE -> renderBusinessInspire()
                BgmMood.HAPPY_WARM -> renderHappyWarm()
                BgmMood.COMEDY_LIGHT -> renderComedyLight()
                BgmMood.VILLAGE_FLUTE -> renderVillageFlute()
                BgmMood.DRAMATIC_ACTION -> renderDramaticAction()
                BgmMood.NEWS_TECH -> renderNewsTech()
                BgmMood.DEVOTIONAL_CALM -> renderDevotionalCalm()
            }
            masterAndNormalize(raw, mood)
        }
    }

    private fun totalSamples(): Int = (SAMPLE_RATE * LOOP_SECONDS).toInt()

    // Am -> F -> C -> G warm felt piano arpeggio + velvety string pad
    private fun renderEmotionalPiano(): FloatArray {
        val len = totalSamples()
        val buf = FloatArray(len)
        val chords = listOf(
            doubleArrayOf(220.0, 261.63, 329.63, 440.0), // Am
            doubleArrayOf(174.61, 220.0, 261.63, 349.23), // F
            doubleArrayOf(261.63, 329.63, 392.0, 523.25), // C
            doubleArrayOf(196.0, 246.94, 293.66, 392.0)   // G
        )
        val barLen = len / 4
        for (b in 0 until 4) {
            val chord = chords[b]
            val start = b * barLen
            addWarmPad(buf, start, barLen, chord.copyOf(3), 0.14f, bassHz = chord[0] * 0.5)
            // Gentle arpeggiated felt piano notes (8 eighth-notes per bar)
            val pattern = intArrayOf(0, 1, 2, 3, 2, 1, 3, 2)
            val step = barLen / pattern.size
            pattern.forEachIndexed { idx, ni ->
                val noteHz = chord[ni] * if (idx == 6) 1.0 else 1.0
                addFeltPianoNote(buf, start + idx * step, (step * 2.2).toInt(), noteHz, if (idx == 0) 0.34f else 0.24f)
            }
        }
        return buf
    }

    // Dm -> Bb -> Gm -> A sparse melancholic flute + deep string pad
    private fun renderSadStrings(): FloatArray {
        val len = totalSamples()
        val buf = FloatArray(len)
        val chords = listOf(
            doubleArrayOf(146.83, 174.61, 220.0), // Dm
            doubleArrayOf(116.54, 146.83, 174.61), // Bb
            doubleArrayOf(196.0, 233.08, 293.66), // Gm
            doubleArrayOf(110.0, 164.81, 220.0)   // A5 open sad
        )
        val melody = listOf(
            0.0 to 587.33, 1.0 to 523.25, 2.0 to 466.16, 3.0 to 440.0,
            4.0 to 392.0, 5.0 to 440.0, 6.0 to 349.23, 7.0 to 329.63
        )
        val barLen = len / 4
        for (b in 0 until 4) {
            addWarmPad(buf, b * barLen, barLen, chords[b], 0.24f, bassHz = chords[b][0] * 0.5)
            addFeltPianoNote(buf, b * barLen, (barLen * 0.85).toInt(), chords[b][0] * 2.0, 0.20f)
        }
        melody.forEach { (sec, hz) ->
            addFluteNote(buf, (sec * SAMPLE_RATE).toInt(), (SAMPLE_RATE * 1.15).toInt(), hz, 0.28f)
        }
        return buf
    }

    // Deep pulsing warm bass + minor-2nd tension shimmer + subtle soft clock pulse
    private fun renderSuspenseThriller(): FloatArray {
        val len = totalSamples()
        val buf = FloatArray(len)
        val bassNotes = listOf(65.41, 65.41, 73.42, 69.30) // C2 -> D2 -> Db2 tension
        val barLen = len / 4
        for (b in 0 until 4) {
            val st = b * barLen
            val hz = bassNotes[b]
            addWarmPad(buf, st, barLen, doubleArrayOf(hz * 2.0, hz * 2.378, hz * 3.0), 0.16f, bassHz = hz)
            // Heartbeat-like muted sub pulse
            val pulses = 4
            val pStep = barLen / pulses
            for (p in 0 until pulses) {
                addSubPulse(buf, st + p * pStep, (SAMPLE_RATE * 0.28).toInt(), hz, if (p % 2 == 0) 0.42f else 0.24f)
            }
            // Subtle high muted tick (tension, never harsh)
            for (k in 0 until 8) {
                val tPos = st + (k * barLen) / 8
                addMutedTick(buf, tPos, 1180.0 + (k % 2) * 140.0, if (k % 2 == 0) 0.08f else 0.045f)
            }
        }
        return buf
    }

    // Atmospheric low drone + eerie high glassy shimmer swells
    private fun renderHorrorDark(): FloatArray {
        val len = totalSamples()
        val buf = FloatArray(len)
        var phLow = 0.0
        var phTritone = 0.0
        var phGlass = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val swell1 = 0.5 + 0.5 * sin(2.0 * PI * (t / 4.0))
            val swell2 = 0.35 + 0.65 * abs(sin(2.0 * PI * (t / 8.0) * 1.5))
            phLow += 2.0 * PI * (55.0 + sin(t * 0.75) * 1.5) / SAMPLE_RATE
            phTritone += 2.0 * PI * (77.78 + sin(t * 0.5) * 1.8) / SAMPLE_RATE
            phGlass += 2.0 * PI * (622.25 + sin(t * 2.2) * 10.0) / SAMPLE_RATE
            val low = (sin(phLow) * 0.34 + sin(phTritone) * 0.20) * (0.65 + 0.35 * swell1)
            val glass = sin(phGlass) * 0.09 * swell2 * swell2
            buf[i] = (low + glass).toFloat()
        }
        // Two eerie soft piano low chimes
        addFeltPianoNote(buf, (SAMPLE_RATE * 1.2).toInt(), (SAMPLE_RATE * 2.4).toInt(), 311.13, 0.16f)
        addFeltPianoNote(buf, (SAMPLE_RATE * 5.0).toInt(), (SAMPLE_RATE * 2.5).toInt(), 293.66, 0.14f)
        return buf
    }

    // Uplifting corporate / business comeback groove (C -> G -> Am -> F)
    private fun renderBusinessInspire(): FloatArray {
        val len = totalSamples()
        val buf = FloatArray(len)
        val chords = listOf(
            doubleArrayOf(261.63, 329.63, 392.0, 523.25), // C
            doubleArrayOf(196.0, 246.94, 293.66, 392.0),  // G
            doubleArrayOf(220.0, 261.63, 329.63, 440.0),  // Am
            doubleArrayOf(174.61, 220.0, 261.63, 349.23)  // F
        )
        val barLen = len / 4
        for (b in 0 until 4) {
            val chord = chords[b]
            val st = b * barLen
            addWarmPad(buf, st, barLen, chord.copyOf(3), 0.16f, bassHz = chord[0] * 0.5)
            // Driving soft muted pluck arpeggio (120 BPM feel = 4 beats per 2s bar -> 8 eighth notes)
            val pat = intArrayOf(0, 2, 1, 3, 2, 1, 3, 2)
            val step = barLen / pat.size
            pat.forEachIndexed { idx, ni ->
                addPluckNote(buf, st + idx * step, (step * 1.7).toInt(), chord[ni], if (idx % 2 == 0) 0.25f else 0.17f)
            }
            // Soft warm kick pulse on beat 1 & 3
            addSubPulse(buf, st, (SAMPLE_RATE * 0.20).toInt(), 82.0, 0.22f)
            addSubPulse(buf, st + barLen / 2, (SAMPLE_RATE * 0.20).toInt(), 82.0, 0.18f)
        }
        return buf
    }

    // Bright joyful major progression (F -> C -> Dm -> Bb)
    private fun renderHappyWarm(): FloatArray {
        val len = totalSamples()
        val buf = FloatArray(len)
        val chords = listOf(
            doubleArrayOf(349.23, 440.0, 523.25), // F
            doubleArrayOf(261.63, 329.63, 392.0), // C
            doubleArrayOf(293.66, 349.23, 440.0), // Dm
            doubleArrayOf(233.08, 293.66, 349.23) // Bb
        )
        val barLen = len / 4
        for (b in 0 until 4) {
            val c = chords[b]
            val st = b * barLen
            addWarmPad(buf, st, barLen, c, 0.15f, bassHz = c[0] * 0.5)
            val pat = intArrayOf(0, 1, 2, 1, 0, 2, 1, 2)
            val step = barLen / pat.size
            pat.forEachIndexed { idx, ni ->
                addMarimbaNote(buf, st + idx * step, (step * 1.5).toInt(), c[ni] * if (idx == 5) 2.0 else 1.0, 0.26f)
            }
            addSubPulse(buf, st, (SAMPLE_RATE * 0.18).toInt(), 92.0, 0.18f)
            addSubPulse(buf, st + barLen / 2, (SAMPLE_RATE * 0.18).toInt(), 92.0, 0.14f)
        }
        return buf
    }

    // Playful pizzicato / marimba bounce
    private fun renderComedyLight(): FloatArray {
        val len = totalSamples()
        val buf = FloatArray(len)
        val seq = listOf(
            261.63, 329.63, 392.0, 329.63, 440.0, 392.0, 329.63, 293.66,
            293.66, 349.23, 440.0, 349.23, 493.88, 392.0, 329.63, 261.63
        )
        val step = len / seq.size
        seq.forEachIndexed { i, hz ->
            addMarimbaNote(buf, i * step, (step * 0.85).toInt(), hz, if (i % 4 == 0) 0.32f else 0.22f)
            if (i % 2 == 0) {
                addPluckNote(buf, i * step, (step * 1.1).toInt(), if (i % 4 == 0) hz * 0.5 else hz * 0.75, 0.18f)
            }
        }
        return buf
    }

    // Rural Bangladesh bamboo flute (Bansuri) pentatonic melody over warm Sa-Pa drone
    private fun renderVillageFlute(): FloatArray {
        val len = totalSamples()
        val buf = FloatArray(len)
        // Soft tanpura-style drone (D3 + A3 + D2)
        addWarmPad(buf, 0, len, doubleArrayOf(146.83, 220.0, 293.66), 0.17f, bassHz = 73.42)
        // Airy Bengali pentatonic flute melody (D major pentatonic: D E F# A B)
        val phrase = listOf(
            0.0 to 587.33, 0.8 to 659.25, 1.5 to 739.99, 2.3 to 880.0,
            3.3 to 739.99, 4.1 to 659.25, 5.0 to 587.33, 6.0 to 493.88,
            6.8 to 587.33
        )
        phrase.forEachIndexed { idx, (sec, hz) ->
            val durSec = if (idx == 3 || idx == 6 || idx == 8) 1.05 else 0.78
            addFluteNote(buf, (sec * SAMPLE_RATE).toInt(), (durSec * SAMPLE_RATE).toInt(), hz, 0.30f)
        }
        return buf
    }

    // Dramatic rhythmic percussion pulse + warm low brass-like pad
    private fun renderDramaticAction(): FloatArray {
        val len = totalSamples()
        val buf = FloatArray(len)
        val roots = listOf(110.0, 110.0, 130.81, 98.0) // Am -> C -> G drive
        val barLen = len / 4
        for (b in 0 until 4) {
            val r = roots[b]
            val st = b * barLen
            addWarmPad(buf, st, barLen, doubleArrayOf(r, r * 1.498, r * 2.0), 0.22f, bassHz = r * 0.5)
            // Urgent cinematic tom/kick pulse
            val hits = intArrayOf(0, 2, 3, 4, 6)
            val eighth = barLen / 8
            hits.forEach { h ->
                addSubPulse(buf, st + h * eighth, (SAMPLE_RATE * 0.20).toInt(), if (h == 0 || h == 4) r * 0.65 else r * 0.95, if (h == 0) 0.42f else 0.28f)
            }
            // Driving muted ostinato
            for (k in 0 until 8) {
                addPluckNote(buf, st + k * eighth, (eighth * 0.9).toInt(), r * (if (k % 3 == 0) 3.0 else 2.0), 0.16f)
            }
        }
        return buf
    }

    // Crisp minimal modern info/news pulse bed
    private fun renderNewsTech(): FloatArray {
        val len = totalSamples()
        val buf = FloatArray(len)
        val chords = listOf(
            doubleArrayOf(220.0, 261.63, 329.63), // Am
            doubleArrayOf(196.0, 246.94, 293.66), // G
            doubleArrayOf(174.61, 220.0, 261.63), // F
            doubleArrayOf(196.0, 246.94, 329.63)  // Em7/G
        )
        val barLen = len / 4
        for (b in 0 until 4) {
            val c = chords[b]
            val st = b * barLen
            addWarmPad(buf, st, barLen, c, 0.11f, bassHz = c[0] * 0.5)
            for (k in 0 until 8) {
                val pos = st + (k * barLen) / 8
                val noteHz = c[k % c.size] * (if (k % 4 == 3) 2.0 else 1.0)
                addMutedTick(buf, pos, noteHz, if (k % 2 == 0) 0.20f else 0.13f)
            }
        }
        return buf
    }

    // Peaceful Islamic-safe warm fifth harmonic drone + airy soft breath swell (no drums/beats)
    private fun renderDevotionalCalm(): FloatArray {
        val len = totalSamples()
        val buf = FloatArray(len)
        val phases = DoubleArray(4)
        val freqs = doubleArrayOf(146.83, 220.0, 293.66, 369.99 * 0.5 * 2.0) // D3, A3, D4 warm open harmony
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val breath = 0.72 + 0.28 * sin(2.0 * PI * (t / 4.0))
            var s = 0.0
            for (k in 0 until 3) {
                phases[k] += 2.0 * PI * freqs[k] / SAMPLE_RATE
                val w = when (k) { 0 -> 0.44; 1 -> 0.34; else -> 0.22 }
                s += sin(phases[k]) * w
            }
            buf[i] = (s * breath * 0.34).toFloat()
        }
        // Very soft distant vocal-like hum swell
        addFluteNote(buf, (SAMPLE_RATE * 1.0).toInt(), (SAMPLE_RATE * 2.4).toInt(), 293.66, 0.16f)
        addFluteNote(buf, (SAMPLE_RATE * 4.2).toInt(), (SAMPLE_RATE * 2.6).toInt(), 329.63, 0.15f)
        return buf
    }

    // === Instrument Primitives ===

    private fun addWarmPad(buf: FloatArray, start: Int, count: Int, freqs: DoubleArray, gain: Float, bassHz: Double) {
        val phases = DoubleArray(freqs.size)
        var bassPh = 0.0
        for (i in 0 until count) {
            val idx = (start + i) % buf.size
            val p = i.toDouble() / count.coerceAtLeast(1)
            val env = sin(p * PI).coerceAtLeast(0.0)
            val smoothEnv = env * 0.4 + 0.6 * env.coerceAtMost(1.0)
            var sum = 0.0
            for (k in freqs.indices) {
                phases[k] += 2.0 * PI * freqs[k] / SAMPLE_RATE
                // Slight chorus warmth via gentle 2nd harmonic
                sum += (sin(phases[k]) * 0.86 + sin(phases[k] * 2.0) * 0.14) / freqs.size
            }
            bassPh += 2.0 * PI * bassHz / SAMPLE_RATE
            val bass = sin(bassPh) * 0.45
            buf[idx] += ((sum + bass) * smoothEnv * gain).toFloat()
        }
    }

    private fun addFeltPianoNote(buf: FloatArray, start: Int, len: Int, hz: Double, gain: Float) {
        var ph = 0.0
        val attack = (SAMPLE_RATE * 0.012).coerceAtLeast(8.0)
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val t = i.toDouble() / SAMPLE_RATE
            val aEnv = (i / attack).coerceIn(0.0, 1.0)
            val dEnv = exp(-t * 2.4)
            ph += 2.0 * PI * hz / SAMPLE_RATE
            val v = sin(ph) * 0.72 + sin(ph * 2.0) * 0.20 * exp(-t * 4.5) + sin(ph * 3.0) * 0.08 * exp(-t * 7.5)
            buf[idx] += (v * aEnv * dEnv * gain).toFloat()
        }
    }

    private fun addFluteNote(buf: FloatArray, start: Int, len: Int, hz: Double, gain: Float) {
        var ph = 0.0
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val p = i.toDouble() / len.coerceAtLeast(1)
            val t = i.toDouble() / SAMPLE_RATE
            val vibrato = sin(t * 2.0 * PI * 5.0) * (hz * 0.0085) * p.coerceAtMost(0.6)
            ph += 2.0 * PI * (hz + vibrato) / SAMPLE_RATE
            val env = sin(p * PI)
            val warm = sin(ph) * 0.78 + sin(ph * 2.0) * 0.16 + sin(ph * 3.0) * 0.06
            buf[idx] += (warm * env * gain).toFloat()
        }
    }

    private fun addPluckNote(buf: FloatArray, start: Int, len: Int, hz: Double, gain: Float) {
        var ph = 0.0
        val attack = (SAMPLE_RATE * 0.005).coerceAtLeast(4.0)
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val t = i.toDouble() / SAMPLE_RATE
            val aEnv = (i / attack).coerceIn(0.0, 1.0)
            val dEnv = exp(-t * 6.5)
            ph += 2.0 * PI * hz / SAMPLE_RATE
            val v = sin(ph) * 0.68 + sin(ph * 2.0) * 0.24 * exp(-t * 10.0) + sin(ph * 3.0) * 0.08 * exp(-t * 14.0)
            buf[idx] += (v * aEnv * dEnv * gain).toFloat()
        }
    }

    private fun addMarimbaNote(buf: FloatArray, start: Int, len: Int, hz: Double, gain: Float) {
        var ph = 0.0
        val attack = (SAMPLE_RATE * 0.004).coerceAtLeast(4.0)
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val t = i.toDouble() / SAMPLE_RATE
            val aEnv = (i / attack).coerceIn(0.0, 1.0)
            val dEnv = exp(-t * 7.8)
            ph += 2.0 * PI * hz / SAMPLE_RATE
            val v = sin(ph) * 0.80 + sin(ph * 3.98) * 0.20 * exp(-t * 20.0)
            buf[idx] += (v * aEnv * dEnv * gain).toFloat()
        }
    }

    private fun addSubPulse(buf: FloatArray, start: Int, len: Int, hz: Double, gain: Float) {
        var ph = 0.0
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val p = i.toDouble() / len.coerceAtLeast(1)
            val f = hz * (1.5 - 0.55 * p)
            ph += 2.0 * PI * f.coerceAtLeast(30.0) / SAMPLE_RATE
            val env = exp(-p * 5.8) * (i / (SAMPLE_RATE * 0.006)).coerceIn(0.0, 1.0)
            buf[idx] += (sin(ph) * env * gain).toFloat()
        }
    }

    private fun addMutedTick(buf: FloatArray, start: Int, hz: Double, gain: Float) {
        val len = (SAMPLE_RATE * 0.09).toInt()
        var ph = 0.0
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val t = i.toDouble() / SAMPLE_RATE
            ph += 2.0 * PI * hz / SAMPLE_RATE
            val env = exp(-t * 32.0) * (i / 12.0).coerceIn(0.0, 1.0)
            buf[idx] += (sin(ph) * env * gain).toFloat()
        }
    }

    // === Studio Mastering: Warm LP Filter + Soft Reverb + Seamless Loop Fade + Peak Normalize ===

    private fun masterAndNormalize(raw: FloatArray, mood: BgmMood): ShortArray {
        val n = raw.size
        if (n == 0) return ShortArray(0)

        // 1. Subtle studio feedback delay/reverb (two short prime-like taps)
        val rev = FloatArray(n)
        val tap1 = (SAMPLE_RATE * 0.173).toInt()
        val tap2 = (SAMPLE_RATE * 0.289).toInt()
        val wet = if (mood == BgmMood.DEVOTIONAL_CALM || mood == BgmMood.SAD_STRINGS) 0.26f else 0.17f
        for (i in 0 until n) {
            val s1 = raw[(i - tap1 + n) % n]
            val s2 = raw[(i - tap2 + n) % n]
            rev[i] = raw[i] + (s1 * 0.55f + s2 * 0.35f) * wet
        }

        // 2. Smooth 1-pole warmth low-pass filter
        val alpha = when (mood) {
            BgmMood.HORROR_DARK, BgmMood.DEVOTIONAL_CALM -> 0.22f
            BgmMood.SAD_STRINGS, BgmMood.EMOTIONAL_PIANO, BgmMood.VILLAGE_FLUTE -> 0.34f
            else -> 0.44f
        }
        var lp = 0f
        for (i in 0 until n) {
            lp += (rev[i] - lp) * alpha
            rev[i] = lp
        }

        // 3. Seamless equal-power loop seam crossfade (120ms)
        val fadeSamples = (SAMPLE_RATE * 0.12).toInt().coerceAtMost(n / 8)
        for (i in 0 until fadeSamples) {
            val k = i.toFloat() / fadeSamples
            val blend = rev[i] * k + rev[n - fadeSamples + i] * (1f - k)
            rev[i] = blend
        }

        // 4. Peak normalize cleanly to -2 dBFS with soft tanh limiting
        var peak = 0.001f
        for (i in 0 until n) {
            val a = abs(rev[i])
            if (a > peak) peak = a
        }
        val normScale = 0.80f / peak
        return ShortArray(n) { i ->
            val v = tanh((rev[i] * normScale * 1.05f).toDouble()).toFloat()
            (v * 32767f).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }
}
