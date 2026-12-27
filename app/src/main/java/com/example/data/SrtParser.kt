package com.example.data

/**
 * Offline `.srt` subtitle parser supporting UTF-8 / BOM, Bengali & English multi-line cues.
 * Standard SRT timing format: `HH:MM:SS,mmm --> HH:MM:SS,mmm` (also tolerates `.` millis separator).
 */
data class SrtCue(
    val index: Int,
    val startMs: Long,
    val endMs: Long,
    val text: String
)

object SrtParser {

    private val TIME_RANGE_REGEX = Regex(
        """(\d{1,2}):(\d{2}):(\d{2})[,.](\d{1,3})\s*-->\s*(\d{1,2}):(\d{2}):(\d{2})[,.](\d{1,3})"""
    )

    fun parse(rawInput: String): List<SrtCue> {
        val cleaned = rawInput
            .removePrefix("\uFEFF")
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .trim()
        if (cleaned.isEmpty()) return emptyList()

        val blocks = cleaned.split(Regex("""\n{2,}"""))
        val cues = mutableListOf<SrtCue>()
        var seq = 0

        for (block in blocks) {
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.size < 2) continue

            val timeLineIdx = lines.indexOfFirst { TIME_RANGE_REGEX.containsMatchIn(it) }
            if (timeLineIdx < 0) continue

            val match = TIME_RANGE_REGEX.find(lines[timeLineIdx]) ?: continue
            val startMs = toMillis(
                match.groupValues[1],
                match.groupValues[2],
                match.groupValues[3],
                match.groupValues[4]
            )
            val endMs = toMillis(
                match.groupValues[5],
                match.groupValues[6],
                match.groupValues[7],
                match.groupValues[8]
            )
            val textLines = lines.drop(timeLineIdx + 1)
                .map { it.replace(Regex("<[^>]+>"), "").trim() }
                .filter { it.isNotEmpty() }
            if (textLines.isEmpty()) continue

            val safeEnd = if (endMs > startMs) endMs else startMs + 1500L
            cues.add(
                SrtCue(
                    index = seq++,
                    startMs = startMs.coerceAtLeast(0L),
                    endMs = safeEnd,
                    text = textLines.joinToString(" ")
                )
            )
        }
        return cues.sortedBy { it.startMs }
    }

    /**
     * Applies SRT cues onto existing slides when counts match (preserving all user-authored
     * metadata, characters, promo_images, headline, icons, etc.), otherwise builds slides
     * directly from cues while reusing any matching index's metadata when available.
     */
    fun applyToSlides(cues: List<SrtCue>, existingSlides: List<MotionSlide>): List<MotionSlide> {
        if (cues.isEmpty()) return existingSlides
        if (existingSlides.isEmpty()) {
            return cues.mapIndexed { idx, cue ->
                val base = KeywordMatcher.parseScript(cue.text).firstOrNull()
                    ?: MotionSlide(index = idx, text = cue.text)
                base.copy(
                    index = idx,
                    startMs = cue.startMs,
                    endMs = cue.endMs.coerceAtLeast(cue.startMs + 500L),
                    text = cue.text,
                    stepNumberLabel = toBengaliDigits(idx + 1)
                )
            }
        }
        if (cues.size == existingSlides.size) {
            return existingSlides.mapIndexed { idx, slide ->
                val cue = cues[idx]
                slide.copy(
                    index = idx,
                    startMs = cue.startMs,
                    endMs = cue.endMs.coerceAtLeast(cue.startMs + 500L),
                    stepNumberLabel = toBengaliDigits(idx + 1)
                )
            }
        }
        return cues.mapIndexed { idx, cue ->
            val template = existingSlides.getOrNull(idx)
            if (template != null) {
                template.copy(
                    index = idx,
                    startMs = cue.startMs,
                    endMs = cue.endMs.coerceAtLeast(cue.startMs + 500L),
                    text = cue.text,
                    stepNumberLabel = toBengaliDigits(idx + 1)
                )
            } else {
                MotionSlide(
                    index = idx,
                    startMs = cue.startMs,
                    endMs = cue.endMs.coerceAtLeast(cue.startMs + 500L),
                    text = cue.text,
                    stepNumberLabel = toBengaliDigits(idx + 1),
                    sceneType = "content"
                )
            }
        }
    }

    private fun toMillis(h: String, m: String, s: String, ms: String): Long {
        val hours = h.toLongOrNull() ?: 0L
        val mins = m.toLongOrNull() ?: 0L
        val secs = s.toLongOrNull() ?: 0L
        val millis = ms.padEnd(3, '0').take(3).toLongOrNull() ?: 0L
        return hours * 3_600_000L + mins * 60_000L + secs * 1000L + millis
    }
}
