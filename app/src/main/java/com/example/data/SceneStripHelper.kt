package com.example.data

/**
 * Pure helper for stripping `app_promo` scenes when `promote_app == false`.
 * Produces compacted [keptSlides] with contiguous timestamps plus merged
 * [excludedAudioRangesMs] so audio export cuts out the exact matching speech segments.
 */
data class StrippedPromoPlan(
    val keptSlides: List<MotionSlide>,
    val removedCount: Int,
    val excludedAudioRangesMs: List<Pair<Long, Long>>
)

object SceneStripHelper {

    fun stripAppPromoScenes(slides: List<MotionSlide>): StrippedPromoPlan {
        val promoSlides = slides.filter { it.isAppPromo }
        if (promoSlides.isEmpty()) {
            return StrippedPromoPlan(
                keptSlides = slides,
                removedCount = 0,
                excludedAudioRangesMs = emptyList()
            )
        }

        val rawRanges = promoSlides
            .map { it.startMs.coerceAtLeast(0L) to it.endMs.coerceAtLeast(it.startMs) }
            .filter { it.second > it.first }
            .sortedBy { it.first }

        val mergedRanges = mutableListOf<Pair<Long, Long>>()
        for (range in rawRanges) {
            if (mergedRanges.isEmpty() || range.first > mergedRanges.last().second) {
                mergedRanges.add(range)
            } else {
                val prev = mergedRanges.removeAt(mergedRanges.lastIndex)
                mergedRanges.add(prev.first to maxOf(prev.second, range.second))
            }
        }

        val keptRaw = slides.filterNot { it.isAppPromo }
        var cursorMs = 0L
        val compacted = keptRaw.mapIndexed { idx, slide ->
            val dur = (slide.endMs - slide.startMs).coerceAtLeast(500L)
            val newStart = cursorMs
            val newEnd = cursorMs + dur
            cursorMs = newEnd
            slide.copy(
                index = idx,
                startMs = newStart,
                endMs = newEnd,
                stepNumberLabel = toBengaliDigits(idx + 1)
            )
        }

        return StrippedPromoPlan(
            keptSlides = compacted,
            removedCount = promoSlides.size,
            excludedAudioRangesMs = mergedRanges
        )
    }

    /**
     * Given a total audio duration and sorted non-overlapping [excludedRangesMs],
     * returns the kept complementary ranges `[startMs, endMs)` to splice together.
     */
    fun computeKeptAudioRanges(
        totalDurationMs: Long,
        excludedRangesMs: List<Pair<Long, Long>>
    ): List<Pair<Long, Long>> {
        if (totalDurationMs <= 0L) return emptyList()
        if (excludedRangesMs.isEmpty()) return listOf(0L to totalDurationMs)

        val sorted = excludedRangesMs
            .map { it.first.coerceIn(0L, totalDurationMs) to it.second.coerceIn(0L, totalDurationMs) }
            .filter { it.second > it.first }
            .sortedBy { it.first }

        val kept = mutableListOf<Pair<Long, Long>>()
        var cursor = 0L
        for ((exStart, exEnd) in sorted) {
            if (exStart > cursor) kept.add(cursor to exStart)
            cursor = maxOf(cursor, exEnd)
        }
        if (cursor < totalDurationMs) kept.add(cursor to totalDurationMs)
        return kept
    }
}
