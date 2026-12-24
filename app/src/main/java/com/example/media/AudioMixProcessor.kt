package com.example.media

import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Shared studio audio analysis & smart auto-ducking DSP helpers.
 * Used identically in BOTH real-time Preview and MP4 Export so what you hear
 * in Studio Preview is exactly what gets saved inside the exported video.
 */
object AudioMixProcessor {

    data class LoudnessReport(
        val peakLinear: Float,
        val rmsLinear: Float,
        val rmsDb: Float,
        val recommendedBoostGain: Float,
        val isQuiet: Boolean
    )

    /**
     * Soft-knee limiter using hyperbolic tangent above threshold so voice boost
     * up to 300% sounds loud, full, and crystal clear without harsh digital clipping.
     */
    fun softLimit(sample: Float): Float {
        val threshold = 0.78f
        val absX = abs(sample)
        if (absX <= threshold) return sample
        val sign = if (sample >= 0f) 1f else -1f
        val excess = (absX - threshold) / (1f - threshold)
        val limited = threshold + (1f - threshold) * tanh(excess.toDouble()).toFloat()
        return sign * limited.coerceIn(-0.995f, 0.995f)
    }

    /**
     * Analyzes peak & RMS loudness of decoded audio samples and computes a safe
     * automatic gain boost for quiet recordings (capped cleanly to 3.0x = 300%).
     */
    fun analyzeLoudness(pcm: ShortArray): LoudnessReport {
        if (pcm.isEmpty()) {
            return LoudnessReport(0f, 0f, -60f, 1.0f, false)
        }
        var peak = 0f
        var sumSq = 0.0
        var activeCount = 0
        val step = (pcm.size / 60_000).coerceAtLeast(1)
        var i = 0
        while (i < pcm.size) {
            val s = abs(pcm[i].toFloat()) / 32768f
            if (s > peak) peak = s
            // Gate out dead silence so pause length doesn't skew speech loudness
            if (s > 0.015f) {
                sumSq += s.toDouble() * s.toDouble()
                activeCount++
            }
            i += step
        }
        val rms = if (activeCount > 0) sqrt(sumSq / activeCount).toFloat() else 0.001f
        val rmsDb = (20.0 * log10(rms.coerceAtLeast(0.0001f).toDouble())).toFloat()
        // Target comfortable voiceover RMS ~ -14.5 dBFS (≈ 0.19 linear)
        val targetRms = 0.19f
        val rawBoost = if (rms > 0.008f) targetRms / rms else 1.0f
        val safeBoost = rawBoost.coerceIn(1.0f, 3.0f)
        val isQuiet = rmsDb < -18.5f
        return LoudnessReport(
            peakLinear = peak,
            rmsLinear = rms,
            rmsDb = rmsDb,
            recommendedBoostGain = safeBoost,
            isQuiet = isQuiet
        )
    }

    /**
     * Extracts a fine-grained normalized speech activity envelope (windowMs ≈ 50ms)
     * in range [0f..1f] where 0f = silence/pause and 1f = loud active speech.
     */
    fun extractSpeechEnvelope(pcm: ShortArray, sampleRate: Int, windowMs: Int = 50): FloatArray {
        if (pcm.isEmpty() || sampleRate <= 0) return FloatArray(0)
        val winSize = ((sampleRate * windowMs) / 1000).coerceAtLeast(16)
        val numFrames = ((pcm.size + winSize - 1) / winSize).coerceAtLeast(1)
        val rmsFrames = FloatArray(numFrames)
        var maxRms = 0.02f
        for (f in 0 until numFrames) {
            val st = f * winSize
            val en = minOf(st + winSize, pcm.size)
            var sumSq = 0.0
            var count = 0
            var j = st
            while (j < en) {
                val x = pcm[j].toFloat() / 32768f
                sumSq += x * x
                count++
                j += 4
            }
            val rms = if (count > 0) sqrt(sumSq / count).toFloat() else 0f
            rmsFrames[f] = rms
            if (rms > maxRms) maxRms = rms
        }
        return FloatArray(numFrames) { i ->
            (rmsFrames[i] / maxRms).coerceIn(0f, 1f)
        }
    }

    /**
     * Maps normalized speech energy [0f..1f] to a target BGM multiplier:
     * - Speech silent/paused (< 0.14): 1.00f (BGM swells up loudly!)
     * - Speech soft/quiet (0.14..0.42): smoothly blends between 1.00f and ~0.52f
     * - Speech active/loud (> 0.42): smoothly ducks down to [duckFloor] (e.g. 0.22f)
     */
    fun targetBgmDuckGain(speechEnergy: Float, duckFloor: Float = 0.24f, duckEnabled: Boolean = true): Float {
        if (!duckEnabled) return 1.0f
        val floor = duckFloor.coerceIn(0.06f, 0.70f)
        val mid = (floor + (1.0f - floor) * 0.40f).coerceIn(floor, 0.85f)
        return when {
            speechEnergy <= 0.12f -> 1.0f
            speechEnergy <= 0.36f -> {
                val k = (speechEnergy - 0.12f) / 0.24f
                1.0f + (mid - 1.0f) * k
            }
            speechEnergy <= 0.68f -> {
                val k = (speechEnergy - 0.36f) / 0.32f
                mid + (floor - mid) * k
            }
            else -> floor
        }
    }

    /**
     * Smoothly computes a per-sample (via 50ms block interpolated) BGM auto-ducking curve
     * with fast attack (~110ms duck down when speaking starts) and gentle musical release
     * (~420ms swell up when speaking pauses).
     */
    fun buildSmoothDuckCurve(
        speechEnv: FloatArray,
        windowMs: Int = 50,
        duckFloor: Float = 0.24f,
        duckEnabled: Boolean = true
    ): FloatArray {
        if (speechEnv.isEmpty()) return FloatArray(0)
        val out = FloatArray(speechEnv.size)
        var current = targetBgmDuckGain(speechEnv[0], duckFloor, duckEnabled)
        // Exponential smoothing coefficients per windowMs step
        val attackCoeff = (windowMs / 110f).coerceIn(0.18f, 0.70f)
        val releaseCoeff = (windowMs / 440f).coerceIn(0.05f, 0.30f)
        for (i in speechEnv.indices) {
            val target = targetBgmDuckGain(speechEnv[i], duckFloor, duckEnabled)
            val coeff = if (target < current) attackCoeff else releaseCoeff
            current += (target - current) * coeff
            out[i] = current.coerceIn(0.05f, 1.0f)
        }
        return out
    }
}
