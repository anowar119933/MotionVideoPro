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
     * Snaps slide start/end boundaries accurately to detected speech pauses and total audio duration.
     */
    fun autoSyncSlidesToPauses(
        slides: List<MotionSlide>,
        totalDurationMs: Long,
        speechPausesMs: List<Long>
    ): List<MotionSlide> {
        if (slides.isEmpty() || totalDurationMs <= 500L) return slides
        val count = slides.size
        if (count == 1) {
            return listOf(slides[0].copy(startMs = 0L, endMs = totalDurationMs))
        }

        val internalNeeded = count - 1
        val weights = slides.map {
            val txt = "${it.text} ${it.phpSubtitle}".trim()
            (txt.length.coerceAtLeast(10)).toFloat()
        }
        val totalWeight = weights.sum().coerceAtLeast(1f)
        val targetBoundaries = mutableListOf<Long>()
        var acc = 0f
        for (i in 0 until internalNeeded) {
            acc += weights[i]
            targetBoundaries.add(((acc / totalWeight) * totalDurationMs).toLong())
        }

        val chosen = mutableListOf<Long>()
        var prevBound = 0L
        for (i in 0 until internalNeeded) {
            val target = targetBoundaries[i]
            val remainingSlots = internalNeeded - i
            val minBound = prevBound + 900L
            val maxBound = totalDurationMs - remainingSlots * 900L
            val safeTarget = target.coerceIn(minBound, maxOf(minBound, maxBound))
            val snapCandidate = speechPausesMs
                .filter { it in minBound..maxOf(minBound, maxBound) && abs(it - safeTarget) <= 1800L }
                .minByOrNull { abs(it - safeTarget) }
            val next = (snapCandidate ?: safeTarget).coerceIn(minBound, maxOf(minBound, maxBound))
            chosen.add(next)
            prevBound = next
        }

        return slides.mapIndexed { idx, slide ->
            val s = if (idx == 0) 0L else chosen[idx - 1]
            val e = if (idx == count - 1) totalDurationMs else chosen[idx]
            slide.copy(index = idx, startMs = s, endMs = maxOf(s + 400L, e))
        }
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
