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
    const val MIN_SLIDE_MS: Long = 2200L
    const val IDEAL_MIN_SLIDE_MS: Long = 4000L
    const val TARGET_SLIDE_MS: Long = 6500L
    const val IDEAL_MAX_SLIDE_MS: Long = 10000L
    const val MAX_HARD_SPLIT_MS: Long = 18000L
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
        // Keep well-spaced pauses (at least 650ms apart)
        val filtered = mutableListOf<Long>()
        for (p in pauses) {
            if (filtered.isEmpty() || p - filtered.last() >= 650L) {
                filtered.add(p)
            }
        }
        return filtered
    }

    /**
     * Smart audio-visual sync researched for Bengali/English narration (~120 wpm):
     * Keeps the natural sentence/slide structure (average 4–10s per slide, ~6–8s ideal)
     * instead of cramming rapid 2–5s cuts, weights every slide by its real spoken word +
     * character + punctuation duration, and snaps cuts to actual detected speech pauses.
     */
    fun autoSyncSlidesToPauses(
        slides: List<MotionSlide>,
        totalDurationMs: Long,
        speechPausesMs: List<Long>
    ): List<MotionSlide> {
        return smartSyncSlidesToAudio(slides, totalDurationMs, speechPausesMs)
    }

    /**
     * Natural researched slide-duration calculation synced with audio pauses.
     * Assigns unique IDs whenever a genuinely massive multi-sentence slide (>18s) is split.
     */
    fun smartSyncSlidesToAudio(
        slides: List<MotionSlide>,
        totalDurationMs: Long,
        speechPausesMs: List<Long> = emptyList()
    ): List<MotionSlide> {
        if (slides.isEmpty()) return slides
        val uniqueSlides = ensureUniqueIds(slides)

        // No audio loaded yet: lay out sequentially using natural spoken-rate durations (3s..12s)
        if (totalDurationMs <= 500L) {
            var cursor = 0L
            return uniqueSlides.mapIndexed { idx, s ->
                val rawDur = (s.endMs - s.startMs).coerceAtLeast(0L)
                val naturalDur = if (rawDur in MIN_SLIDE_MS..12000L) {
                    rawDur
                } else {
                    estimateNaturalDurationMs(s).coerceIn(3000L, 12000L)
                }
                val out = s.copy(index = idx, startMs = cursor, endMs = cursor + naturalDur)
                cursor += naturalDur
                out
            }
        }

        if (uniqueSlides.size == 1) {
            return listOf(uniqueSlides[0].copy(index = 0, startMs = 0L, endMs = totalDurationMs))
        }

        val working = uniqueSlides.toMutableList()

        // Preserve accurate Gemini/script relative timing when slides already have varied real durations!
        val rawDurs = working.map { (it.endMs - it.startMs).coerceAtLeast(0L) }
        val rawSum = rawDurs.sum()
        val hasVariedExplicitTiming = rawSum > 1000L &&
            rawDurs.all { it >= 800L } &&
            rawDurs.distinct().size >= minOf(2, working.size) &&
            (rawDurs.maxOrNull() ?: 0L) - (rawDurs.minOrNull() ?: 0L) >= 400L

        // Only split genuinely massive multi-sentence blocks (> 18s weighted share) when NOT using explicit Gemini timestamps
        if (!hasVariedExplicitTiming) {
            val avgTargetMax = MAX_HARD_SPLIT_MS
            var guard = 0
            while (guard++ < 40) {
                val weights = working.map { slideSpeechWeight(it) }
                val totalWeight = weights.sum().coerceAtLeast(1f)
                val estDurs = weights.map { (it / totalWeight) * totalDurationMs }
                val longestIdx = estDurs.indices.maxByOrNull { estDurs[it] } ?: break
                val target = working[longestIdx]
                val spokenTxt = target.phpSubtitle.ifBlank { target.text }.ifBlank { target.headline }
                val hasMultipleSentences = spokenTxt.split(Regex("""(?<=[।!?])\s+""")).count { it.isNotBlank() } >= 2
                if (estDurs[longestIdx] <= avgTargetMax || !hasMultipleSentences) break

                val pieces = splitSlideIntoParts(target, 2, TARGET_SLIDE_MS)
                working.removeAt(longestIdx)
                working.addAll(longestIdx, pieces)
            }
        }

        val count = working.size
        if (count == 1) {
            return listOf(working[0].copy(index = 0, startMs = 0L, endMs = totalDurationMs))
        }

        val weights = if (hasVariedExplicitTiming && working.size == rawDurs.size) {
            rawDurs.map { it.toFloat().coerceAtLeast(800f) }
        } else {
            working.map { slideSpeechWeight(it) }
        }
        val totalWeight = weights.sum().coerceAtLeast(1f)
        val internalNeeded = count - 1
        val minStep = minOf(MIN_SLIDE_MS, (totalDurationMs / (count * 1.45f)).toLong().coerceAtLeast(750L))
        val chosen = MutableList(internalNeeded) { 0L }
        var acc = 0f
        var prevBound = 0L

        // Tighten pause snap window so snapping one boundary never yanks the next middle slide off beat
        val maxSnapWindowMs = if (hasVariedExplicitTiming) 750L else 1200L

        for (i in 0 until internalNeeded) {
            acc += weights[i]
            val rawTarget = ((acc / totalWeight) * totalDurationMs).toLong()
            val remainingAfter = count - 1 - i
            val minBound = prevBound + minStep
            val maxBound = (totalDurationMs - remainingAfter * minStep).coerceAtLeast(minBound)
            val safeTarget = rawTarget.coerceIn(minBound, maxBound)

            val segLen = (safeTarget - prevBound).coerceAtLeast(minStep)
            val adaptiveSnap = minOf(maxSnapWindowMs, (segLen * 0.22f).toLong().coerceAtLeast(300L))
            val snapCandidate = speechPausesMs
                .filter { it in minBound..maxBound && abs(it - safeTarget) <= adaptiveSnap }
                .minByOrNull { abs(it - safeTarget) }
            val next = (snapCandidate ?: safeTarget).coerceIn(minBound, maxBound)
            chosen[i] = next
            prevBound = next
        }

        return working.mapIndexed { idx, slide ->
            val s = if (idx == 0) 0L else chosen[idx - 1]
            val e = if (idx == count - 1) totalDurationMs else chosen[idx]
            slide.copy(index = idx, startMs = s, endMs = maxOf(s + 500L, e))
        }
    }

    /** Backwards-compatible alias kept for callers referencing the old helper name. */
    fun enforceSlideDuration2To5Sec(
        slides: List<MotionSlide>,
        totalDurationMs: Long,
        speechPausesMs: List<Long> = emptyList()
    ): List<MotionSlide> = smartSyncSlidesToAudio(slides, totalDurationMs, speechPausesMs)

    private fun ensureUniqueIds(slides: List<MotionSlide>): List<MotionSlide> {
        val seen = HashSet<String>(slides.size)
        return slides.map { slide ->
            if (slide.id.isNotBlank() && seen.add(slide.id)) {
                slide
            } else {
                val freshId = java.util.UUID.randomUUID().toString()
                seen.add(freshId)
                slide.copy(id = freshId)
            }
        }
    }

    private fun estimateRawSpokenDurationMs(slide: MotionSlide): Long {
        // Use ONLY the actual spoken text (never double-count headline + subtitle which drifts middle slides!)
        val txt = slide.phpSubtitle.trim()
            .ifBlank { slide.text.trim() }
            .ifBlank { slide.headline.trim() }
        if (txt.isEmpty()) return TARGET_SLIDE_MS
        val words = txt.split(Regex("""\s+""")).count { it.isNotBlank() }
        val chars = txt.count { !it.isWhitespace() }
        val sentencePauses = txt.count { it == '।' || it == '?' || it == '!' || it == '.' }
        val commaPauses = txt.count { it == ',' || it == ';' || it == '—' || it == '–' || it == ':' }
        // Researched natural Bengali explainer pace (~120 wpm / ~12 chars/sec)
        val byWords = words * 470L
        val byChars = chars * 75L
        val pauses = sentencePauses * 380L + commaPauses * 170L
        return (maxOf(byWords, byChars) + pauses + 420L).coerceAtLeast(1000L)
    }

    private fun estimateNaturalDurationMs(slide: MotionSlide): Long =
        estimateRawSpokenDurationMs(slide).coerceIn(2200L, 16000L)

    private fun slideSpeechWeight(slide: MotionSlide): Float {
        // Do NOT clamp to 3s..12s before summing ratios — preserves true short/long balance across the middle!
        return estimateRawSpokenDurationMs(slide).toFloat().coerceAtLeast(1000f)
    }

    private fun splitSlideIntoParts(slide: MotionSlide, parts: Int, defaultDurMs: Long): List<MotionSlide> {
        val safeParts = parts.coerceAtLeast(2)
        val combinedBody = slide.phpSubtitle.trim().ifBlank { slide.text.trim() }
        val baseTitle = slide.headline.trim().ifBlank { slide.text.trim() }

        val phraseChunks = splitTextNaturally(
            if (slide.phpSubtitle.isNotBlank()) "$baseTitle — ${slide.phpSubtitle.trim()}" else baseTitle,
            safeParts
        )

        val out = mutableListOf<MotionSlide>()
        for (p in 0 until safeParts) {
            val chunk = phraseChunks.getOrElse(p) { if (p == 0) baseTitle else combinedBody.ifBlank { baseTitle } }.trim()
            val (partTitle, partSub) = if (chunk.contains("—")) {
                val segs = chunk.split("—", limit = 2)
                segs[0].trim().ifBlank { baseTitle } to segs.getOrElse(1) { "" }.trim()
            } else if (chunk.length > 48) {
                val words = chunk.split(Regex("""\s+""")).filter { it.isNotBlank() }
                val cut = (words.size * 0.45f).toInt().coerceIn(2, (words.size - 1).coerceAtLeast(2))
                words.take(cut).joinToString(" ") to words.drop(cut).joinToString(" ")
            } else {
                chunk to ""
            }
            val finalTitle = partTitle.ifBlank { baseTitle }
            out.add(
                slide.copy(
                    id = if (p == 0) slide.id else java.util.UUID.randomUUID().toString(),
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

        // Prefer natural sentence boundaries (। ! ?)
        val sentences = clean.split(Regex("""(?<=[।!?])\s+"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (sentences.size >= parts) {
            val grouped = MutableList(parts) { mutableListOf<String>() }
            val totalChars = sentences.sumOf { it.length }.coerceAtLeast(1)
            val targetPerPart = totalChars.toFloat() / parts
            var bucket = 0
            var acc = 0
            sentences.forEachIndexed { idx, s ->
                val remaining = sentences.size - idx
                val remainingBuckets = parts - bucket
                if (bucket < parts - 1 && grouped[bucket].isNotEmpty() &&
                    (acc >= targetPerPart || remaining <= remainingBuckets - 1)
                ) {
                    bucket++
                    acc = 0
                }
                grouped[bucket].add(s)
                acc += s.length
            }
            val nonEmpty = grouped.map { it.joinToString(" ").trim() }
            if (nonEmpty.all { it.isNotEmpty() }) return nonEmpty
        }

        // Fall back to natural clause separators (; — ,)
        val clauses = clean.split(Regex("""(?<=[;—,])\s+"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (clauses.size >= parts) {
            val grouped = MutableList(parts) { mutableListOf<String>() }
            val totalChars = clauses.sumOf { it.length }.coerceAtLeast(1)
            val targetPerPart = totalChars.toFloat() / parts
            var bucket = 0
            var acc = 0
            clauses.forEachIndexed { idx, c ->
                val remaining = clauses.size - idx
                val remainingBuckets = parts - bucket
                if (bucket < parts - 1 && grouped[bucket].isNotEmpty() &&
                    (acc >= targetPerPart || remaining <= remainingBuckets - 1)
                ) {
                    bucket++
                    acc = 0
                }
                grouped[bucket].add(c)
                acc += c.length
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
            val inlineEmoji = GeminiCodeBlueprint.extractFirstEmoji(ps.title)
                .ifBlank { GeminiCodeBlueprint.extractFirstEmoji(ps.subtitle) }
            MotionSlide(
                index = idx,
                text = if (ps.subtitle.isNotBlank()) "${ps.title} — ${ps.subtitle}" else ps.title,
                headline = ps.title,
                startMs = startMs,
                endMs = endMs,
                emoji = inlineEmoji.ifBlank { showcase.contextIcons.firstOrNull()?.emoji ?: "✨" },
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
