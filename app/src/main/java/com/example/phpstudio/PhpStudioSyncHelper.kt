package com.example.phpstudio

import com.example.data.MotionSlide
import com.example.data.SfxCueType
import kotlin.math.abs

/**
 * Audio validation (mp3/wav/ogg/m4a, max 25MB), speech pause detection,
 * Auto-Sync boundary snapping, and PhpStudioSlide <-> MotionSlide conversion.
 */
object PhpStudioSyncHelper {

    const val MAX_AUDIO_BYTES: Long = 25L * 1024L * 1024L
    const val MIN_SLIDE_MS: Long = 2000L
    const val MAX_SLIDE_MS: Long = 5000L
    const val TARGET_SLIDE_MS: Long = 3500L
    val ALLOWED_AUDIO_EXTENSIONS = setOf("mp3", "wav", "ogg", "m4a", "aac", "flac")

    data class AudioValidationResult(
        val isValid: Boolean,
        val errorMessage: String = ""
    )

    fun validateAudioFile(fileName: String, fileSizeBytes: Long): AudioValidationResult {
        if (fileSizeBytes > MAX_AUDIO_BYTES) {
            val mb = String.format("%.1f", fileSizeBytes / (1024f * 1024f))
            return AudioValidationResult(
                isValid = false,
                errorMessage = "Audio file is ${mb}MB. Max allowed is 25MB (mp3, wav, ogg, m4a)."
            )
        }
        val ext = fileName.substringAfterLast('.', "").lowercase()
        if (ext.isNotBlank() && ext !in ALLOWED_AUDIO_EXTENSIONS) {
            return AudioValidationResult(
                isValid = false,
                errorMessage = "Unsupported format .$ext — please choose mp3, wav, ogg, or m4a."
            )
        }
        return AudioValidationResult(isValid = true)
    }

    /**
     * Extracts normalized speech pause timestamps (ms) from a 50ms energy envelope.
     */
    fun detectSpeechPauses(
        envelope: List<Float>,
        totalDurationMs: Long,
        bucketMs: Long = 50L
    ): List<Long> {
        if (envelope.size < 8 || totalDurationMs <= 1200L) return emptyList()
        val sorted = envelope.sorted()
        val p25 = sorted[(sorted.size * 0.25f).toInt().coerceIn(0, sorted.lastIndex)]
        val p80 = sorted[(sorted.size * 0.80f).toInt().coerceIn(0, sorted.lastIndex)]
        val threshold = (p25 + (p80 - p25) * 0.16f).coerceIn(0.05f, 0.34f)

        val pauses = mutableListOf<Long>()
        var runStart = -1
        for (i in envelope.indices) {
            val quiet = envelope[i] <= threshold
            if (quiet && runStart == -1) {
                runStart = i
            } else if (!quiet && runStart != -1) {
                val runLen = i - runStart
                if (runLen >= 3) { // >= 150ms pause
                    val midMs = ((runStart + i) * 0.5f * bucketMs).toLong()
                    if (midMs in 600L..(totalDurationMs - 600L)) {
                        pauses.add(midMs)
                    }
                }
                runStart = -1
            }
        }
        // Keep well-spaced pauses (at least 550ms apart)
        val filtered = mutableListOf<Long>()
        for (p in pauses) {
            if (filtered.isEmpty() || p - filtered.last() >= 550L) {
                filtered.add(p)
            }
        }
        return filtered
    }

    /**
     * Snaps slide start/end boundaries accurately to detected speech pauses and total audio duration
     * while strictly keeping every slide inside 2 to 5 seconds (2000ms..5000ms).
     */
    fun autoSyncSlidesToPauses(
        slides: List<MotionSlide>,
        totalDurationMs: Long,
        speechPausesMs: List<Long>
    ): List<MotionSlide> {
        return enforceSlideDuration2To5Sec(slides, totalDurationMs, speechPausesMs)
    }

    /**
     * Guarantees every slide lasts between 2.0s and 5.0s:
     * - When audio duration is available (>= 2000ms), splits overly long slides and merges
     *   excessively short slides so count fits [ceil(total/5s), floor(total/2s)], then snaps
     *   every cut to detected speech pauses strictly within [2000ms, 5000ms].
     * - When no audio is loaded yet, splits any >5s slide into 2..5s segments sequentially.
     */
    fun enforceSlideDuration2To5Sec(
        slides: List<MotionSlide>,
        totalDurationMs: Long,
        speechPausesMs: List<Long> = emptyList()
    ): List<MotionSlide> {
        if (slides.isEmpty()) return slides

        // Tiny audio edge case (< 2s)
        if (totalDurationMs in 501L until MIN_SLIDE_MS) {
            val first = slides.first()
            return listOf(first.copy(index = 0, startMs = 0L, endMs = totalDurationMs))
        }

        // Case B: No audio loaded yet — enforce 2s..5s per slide sequentially
        if (totalDurationMs <= 500L) {
            val expanded = mutableListOf<MotionSlide>()
            for (s in slides) {
                val rawDur = (s.endMs - s.startMs).coerceAtLeast(0L)
                if (rawDur > MAX_SLIDE_MS) {
                    val parts = kotlin.math.ceil(rawDur.toDouble() / MAX_SLIDE_MS.toDouble()).toInt().coerceAtLeast(2)
                    val each = (rawDur / parts).coerceIn(MIN_SLIDE_MS, MAX_SLIDE_MS)
                    expanded.addAll(splitSlideIntoParts(s, parts, each))
                } else {
                    val clampedDur = if (rawDur >= MIN_SLIDE_MS) rawDur else MIN_SLIDE_MS
                    expanded.add(s.copy(startMs = 0L, endMs = clampedDur))
                }
            }
            var cursor = 0L
            return expanded.mapIndexed { idx, s ->
                val dur = (s.endMs - s.startMs).coerceIn(MIN_SLIDE_MS, MAX_SLIDE_MS)
                val out = s.copy(index = idx, startMs = cursor, endMs = cursor + dur)
                cursor += dur
                out
            }
        }

        // Case A: Audio duration >= 2000ms — strictly fit every slide inside 2s..5s summing to totalDurationMs
        val minCount = kotlin.math.ceil(totalDurationMs.toDouble() / MAX_SLIDE_MS.toDouble()).toInt().coerceAtLeast(1)
        val maxCount = (totalDurationMs / MIN_SLIDE_MS).toInt().coerceAtLeast(1)

        val working = slides.toMutableList()

        // Step 1: Split longest slides until count >= minCount AND no slide's weighted share > 5s
        var guard = 0
        while (guard++ < 120) {
            val weights = working.map { slideSpeechWeight(it) }
            val totalWeight = weights.sum().coerceAtLeast(1f)
            val estDurs = weights.map { (it / totalWeight) * totalDurationMs }
            val longestIdx = estDurs.indices.maxByOrNull { estDurs[it] } ?: break
            val needsMoreForMax = working.size < minCount
            val hasOver5s = estDurs[longestIdx] > MAX_SLIDE_MS + 150f && working.size < maxCount
            if (!needsMoreForMax && !hasOver5s) break

            val target = working[longestIdx]
            val pieces = splitSlideIntoParts(target, 2, TARGET_SLIDE_MS)
            working.removeAt(longestIdx)
            working.addAll(longestIdx, pieces)
        }

        // Step 2: Merge shortest adjacent pair if count > maxCount (so every slide can be >= 2s)
        guard = 0
        while (working.size > maxCount && working.size >= 2 && guard++ < 120) {
            val weights = working.map { slideSpeechWeight(it) }
            val mergeIdx = (0 until working.lastIndex).minByOrNull { weights[it] + weights[it + 1] } ?: break
            val a = working[mergeIdx]
            val b = working[mergeIdx + 1]
            val merged = a.copy(
                endMs = maxOf(a.endMs, b.endMs),
                text = listOf(a.text.trim(), b.text.trim()).filter { it.isNotEmpty() }.distinct().joinToString(" • "),
                phpSubtitle = listOf(a.phpSubtitle.trim(), b.phpSubtitle.trim()).filter { it.isNotEmpty() }.distinct().joinToString(" • ")
            )
            working[mergeIdx] = merged
            working.removeAt(mergeIdx + 1)
        }

        val count = working.size
        if (count == 1) {
            return listOf(working[0].copy(index = 0, startMs = 0L, endMs = totalDurationMs))
        }

        // Step 3: Text-weighted targets + mathematically feasible [2000ms, 5000ms] pause snapping
        val weights = working.map { slideSpeechWeight(it) }
        val totalWeight = weights.sum().coerceAtLeast(1f)
        val internalNeeded = count - 1
        val chosen = MutableList(internalNeeded) { 0L }
        var acc = 0f
        var prevBound = 0L

        for (i in 0 until internalNeeded) {
            acc += weights[i]
            val rawTarget = ((acc / totalWeight) * totalDurationMs).toLong()
            val remainingAfter = count - 1 - i // number of slides AFTER cut i
            val minBound = maxOf(prevBound + MIN_SLIDE_MS, totalDurationMs - remainingAfter * MAX_SLIDE_MS)
            val maxBound = minOf(prevBound + MAX_SLIDE_MS, totalDurationMs - remainingAfter * MIN_SLIDE_MS)
            val safeTarget = if (minBound <= maxBound) {
                rawTarget.coerceIn(minBound, maxBound)
            } else {
                // Only reachable if totalDurationMs < minCount * 2000ms (impossible for >= 2000ms)
                (prevBound + (totalDurationMs - prevBound) / (remainingAfter + 1))
            }
            val snapCandidate = if (minBound <= maxBound) {
                speechPausesMs
                    .filter { it in minBound..maxBound && abs(it - safeTarget) <= 1800L }
                    .minByOrNull { abs(it - safeTarget) }
            } else null
            val next = if (minBound <= maxBound) {
                (snapCandidate ?: safeTarget).coerceIn(minBound, maxBound)
            } else safeTarget
            chosen[i] = next
            prevBound = next
        }

        return working.mapIndexed { idx, slide ->
            val s = if (idx == 0) 0L else chosen[idx - 1]
            val e = if (idx == count - 1) totalDurationMs else chosen[idx]
            slide.copy(index = idx, startMs = s, endMs = maxOf(s + 400L, e))
        }
    }

    private fun slideSpeechWeight(slide: MotionSlide): Float {
        val txt = "${slide.headline} ${slide.phpSubtitle}".ifBlank { slide.text }.trim()
        val words = txt.split(Regex("""\s+""")).count { it.isNotBlank() }
        return (txt.length * 0.7f + words * 4.5f).coerceAtLeast(10f)
    }

    private fun splitSlideIntoParts(slide: MotionSlide, parts: Int, defaultDurMs: Long): List<MotionSlide> {
        val safeParts = parts.coerceAtLeast(2)
        val combinedBody = slide.phpSubtitle.trim().ifBlank { slide.text.trim() }
        val baseTitle = slide.headline.trim().ifBlank { slide.text.trim() }

        val phraseChunks = splitTextNaturally(
            if (slide.phpSubtitle.isNotBlank()) "${baseTitle} — ${slide.phpSubtitle.trim()}" else baseTitle,
            safeParts
        )

        val out = mutableListOf<MotionSlide>()
        for (p in 0 until safeParts) {
            val chunk = phraseChunks.getOrElse(p) { if (p == 0) baseTitle else combinedBody.ifBlank { baseTitle } }.trim()
            val (partTitle, partSub) = if (chunk.contains("—")) {
                val segs = chunk.split("—", limit = 2)
                segs[0].trim().ifBlank { baseTitle } to segs.getOrElse(1) { "" }.trim()
            } else if (chunk.length > 44) {
                val words = chunk.split(Regex("""\s+""")).filter { it.isNotBlank() }
                val cut = (words.size * 0.48f).toInt().coerceIn(2, (words.size - 1).coerceAtLeast(2))
                words.take(cut).joinToString(" ") to words.drop(cut).joinToString(" ")
            } else {
                chunk to ""
            }
            val finalTitle = partTitle.ifBlank { baseTitle }
            out.add(
                slide.copy(
                    startMs = 0L,
                    endMs = defaultDurMs,
                    headline = finalTitle,
                    phpSubtitle = partSub,
                    text = if (partSub.isNotBlank()) "$finalTitle — $partSub" else finalTitle,
                    phpSfxKey = if (p == 0) slide.phpSfxKey else "transition_swoosh"
                )
            )
        }
        return out
    }

    private fun splitTextNaturally(raw: String, parts: Int): List<String> {
        val clean = raw.replace(Regex("""\s+"""), " ").trim()
        if (clean.isEmpty() || parts <= 1) return List(parts.coerceAtLeast(1)) { clean }

        // Prefer natural clause separators (। ! ? ; — ,)
        val clauses = clean.split(Regex("""(?<=[।!?;—,])\s+"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (clauses.size >= parts) {
            val grouped = MutableList(parts) { mutableListOf<String>() }
            val totalChars = clauses.sumOf { it.length }.coerceAtLeast(1)
            val targetPerPart = totalChars.toFloat() / parts
            var bucket = 0
            var acc = 0
            clauses.forEachIndexed { idx, clause ->
                val remainingClauses = clauses.size - idx
                val remainingBuckets = parts - bucket
                if (bucket < parts - 1 && grouped[bucket].isNotEmpty() &&
                    (acc >= targetPerPart || remainingClauses <= remainingBuckets - 1)
                ) {
                    bucket++
                    acc = 0
                }
                grouped[bucket].add(clause)
                acc += clause.length
            }
            val nonEmpty = grouped.map { it.joinToString(" ").trim() }
            if (nonEmpty.all { it.isNotEmpty() }) return nonEmpty
        }

        // Word-balanced split
        val words = clean.split(" ").filter { it.isNotBlank() }
        if (words.size >= parts) {
            return (0 until parts).map { idx ->
                val from = (idx * words.size) / parts
                val to = ((idx + 1) * words.size) / parts
                words.subList(from, to.coerceAtLeast(from + 1).coerceAtMost(words.size)).joinToString(" ")
            }
        }

        // Very short label fallback: repeat cleanly so visual pacing stays 2..5s without blank titles
        return List(parts) { clean }
    }

    fun phpSlidesToMotionSlides(
        phpSlides: List<PhpStudioSlide>,
        theme: PhpStudioTheme = PhpStudioTheme.GOLD_DARK
    ): List<MotionSlide> {
        return phpSlides.mapIndexed { idx, ps ->
            val sfxEnum = PhpStudioSfx.fromKey(ps.sfx) ?: PhpStudioSfx.TRANSITION_SWOOSH
            val mappedSfxCue = when (sfxEnum) {
                PhpStudioSfx.TITLE_IN -> SfxCueType.FAST_AIR_WHOOSH
                PhpStudioSfx.CORRECT -> SfxCueType.SUCCESS_CHIME
                PhpStudioSfx.WRONG -> SfxCueType.ACCESS_DENIED
                PhpStudioSfx.MOUSE_CLICK, PhpStudioSfx.UI_CLICK -> SfxCueType.MOUSE_CLICK_CRISP
                PhpStudioSfx.POP, PhpStudioSfx.BADGE_POP -> SfxCueType.BUBBLE_POP
                PhpStudioSfx.SHIMMER -> SfxCueType.SPARKLE_DING
                PhpStudioSfx.TICK -> SfxCueType.SOFT_TICK
                else -> SfxCueType.SOFT_SILK_SWISH
            }
            val startMs = (ps.startSec * 1000f).toLong().coerceAtLeast(0L)
            val endMs = (ps.endSec * 1000f).toLong().coerceAtLeast(startMs + 800L)
            val backdrop = ps.backdropKey.ifBlank {
                StudioBackdrops.detectBackdropKey("${ps.title} ${ps.subtitle}", theme)
            }
            val showcase = PhpBrandCatalog.resolveShowcase(ps.title, ps.subtitle, ps.cardStyle)
            MotionSlide(
                index = idx,
                text = if (ps.subtitle.isNotBlank()) "${ps.title} — ${ps.subtitle}" else ps.title,
                headline = ps.title,
                startMs = startMs,
                endMs = endMs,
                emoji = showcase.contextIcons.firstOrNull()?.emoji ?: "✨",
                sfxCue = mappedSfxCue,
                brandLogoKey = showcase.primaryBrand?.key.orEmpty(),
                phpSubtitle = ps.subtitle,
                phpCardStyle = ps.cardStyle,
                phpBackdropKey = backdrop,
                phpSfxKey = sfxEnum.key,
                phpCustomCardColorsJson = ps.customCardColors?.toJsonString().orEmpty(),
                phpCustomSvgIcon = ps.customSvgIcon,
                phpVerdictHint = ps.verdictHint,
                phpUiHint = ps.uiHint
            )
        }
    }

    fun motionSlideToPhpSlide(
        slide: MotionSlide,
        theme: PhpStudioTheme = PhpStudioTheme.GOLD_DARK
    ): PhpStudioSlide {
        val title = slide.headline.ifBlank { slide.text }
        return PhpStudioSlide(
            startSec = slide.startMs / 1000f,
            endSec = slide.endMs / 1000f,
            title = title,
            subtitle = slide.phpSubtitle,
            cardStyle = slide.phpCardStyle.ifBlank { "spotlight" },
            sfx = slide.phpSfxKey.ifBlank { "transition_swoosh" },
            backdropKey = slide.phpBackdropKey.ifBlank { StudioBackdrops.detectBackdropKey("$title ${slide.phpSubtitle}", theme) },
            customCardColors = CustomCardColors.fromJsonString(slide.phpCustomCardColorsJson),
            customSvgIcon = slide.phpCustomSvgIcon,
            verdictHint = slide.phpVerdictHint,
            uiHint = slide.phpUiHint
        )
    }
}
