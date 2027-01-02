package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * 2027-2028 Kinetic Karaoke Typography Renderer:
 * - Highlights the currently spoken word live in sync with slideProgress & audio beat energy
 * - Automatically detects & emphasizes numeric/taka/percent/date tokens with smooth live count-up
 * - Strictly preserves Bengali Unicode words & conjuncts (splits only on whitespace, never mid-grapheme)
 */
object KineticTypographyRenderer {

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val numberRegex = Regex("""([৳$€£]?)([0-9০-৯]+(?:,[0-9০-৯]+)*(?:\.[0-9০-৯]+)?)(%?)""")

    private val BENGALI_ZERO = '০'.code

    /**
     * Animates Bengali or ASCII numeric tokens counting smoothly from 0 to their target value
     * during the first 35% of a slide. Non-numeric words remain untouched.
     */
    fun animateNumbersInText(text: String, slideProgress: Float): String {
        val countP = (slideProgress / 0.34f).coerceIn(0f, 1f)
        if (countP >= 0.99f) return text
        val eased = 1f - (1f - countP) * (1f - countP) * (1f - countP)
        return numberRegex.replace(text) { m ->
            val prefix = m.groupValues[1]
            val rawNum = m.groupValues[2]
            val suffix = m.groupValues[3]
            val hasBengaliDigits = rawNum.any { it in '০'..'৯' }
            val ascii = buildString {
                for (ch in rawNum) {
                    when {
                        ch in '০'..'৯' -> append(('0'.code + (ch.code - BENGALI_ZERO)).toChar())
                        ch != ',' -> append(ch)
                    }
                }
            }
            val parsed = ascii.toDoubleOrNull() ?: return@replace m.value
            // Don't count up calendar years like 2026 / 2027 / 2028 awkwardly from 0
            if (prefix.isEmpty() && suffix.isEmpty() && parsed in 1900.0..2100.0) {
                return@replace m.value
            }
            val isDecimal = ascii.contains('.')
            val cur = parsed * eased
            val formattedAscii = if (isDecimal) {
                "%.1f".format(cur)
            } else {
                cur.toLong().toString()
            }
            val localized = if (hasBengaliDigits) {
                buildString {
                    for (ch in formattedAscii) {
                        if (ch in '0'..'9') append((BENGALI_ZERO + (ch - '0')).toChar()) else append(ch)
                    }
                }
            } else formattedAscii
            "$prefix$localized$suffix"
        }
    }

    /**
     * Checks whether a word contains money/percent/number tokens worth golden accent emphasis.
     */
    fun isNumericHighlightToken(word: String): Boolean = numberRegex.containsMatchIn(word)

    /**
     * Draws clean multi-line centered/left-aligned Bengali karaoke captions with live spoken-word
     * highlight pill, subtle beat pop, and automatic golden emphasis on numbers/currency.
     */
    fun drawKaraokeCaption(
        canvas: Canvas,
        rawText: String,
        rect: RectF,
        slideProgress: Float,
        beatLevel: Float,
        globalTimeSec: Float,
        accentColor: Int,
        baseTextColor: Int = Color.WHITE,
        maxTextSize: Float = 42f,
        minTextSize: Float = 18f,
        typeface: Typeface = Typeface.DEFAULT_BOLD,
        centered: Boolean = true
    ) {
        val animatedText = animateNumbersInText(rawText.replace('\n', ' ').trim(), slideProgress)
        val words = animatedText.split(Regex("""\s+""")).filter { it.isNotBlank() }
        if (words.isEmpty()) return

        val availW = rect.width().coerceAtLeast(40f)
        val availH = rect.height().coerceAtLeast(24f)

        textPaint.typeface = typeface
        textPaint.isFakeBoldText = true

        // Auto-fit font size so all words sit comfortably inside the box without clipping
        var textSize = maxTextSize.coerceAtLeast(minTextSize)
        var lines: List<List<Int>> = emptyList()
        var spaceW = 0f
        var lineH = 0f

        while (textSize >= minTextSize) {
            textPaint.textSize = textSize
            spaceW = textPaint.measureText(" ") * 1.25f
            lineH = textSize * 1.44f
            lines = wrapWordIndices(words, availW, spaceW, textPaint)
            val totalH = lines.size * lineH
            if (totalH <= availH * 0.98f) break
            textSize -= max(1.5f, (maxTextSize - minTextSize) * 0.08f)
        }
        textPaint.textSize = textSize.coerceAtLeast(minTextSize)
        spaceW = textPaint.measureText(" ") * 1.25f
        lineH = textPaint.textSize * 1.44f
        if (lines.isEmpty()) lines = wrapWordIndices(words, availW, spaceW, textPaint)

        // Active spoken word index tracks slideProgress smoothly (never flickers backwards!)
        val activeIdx = (slideProgress.coerceIn(0f, 0.999f) * words.size).toInt().coerceIn(0, words.lastIndex)
        val beat = beatLevel.coerceIn(0f, 1f)
        val totalBlockH = lines.size * lineH
        var baselineY = rect.top + (availH - totalBlockH) * 0.5f + textPaint.textSize * 0.98f

        val goldColor = 0xFFFFD54F.toInt()
        val pillPadX = textPaint.textSize * 0.24f
        val pillPadY = textPaint.textSize * 0.14f

        for (lineWordIndices in lines) {
            val lineW = lineWordIndices.sumOf { textPaint.measureText(words[it]).toDouble() }.toFloat() +
                spaceW * (lineWordIndices.size - 1).coerceAtLeast(0)
            var cursorX = if (centered) rect.centerX() - lineW * 0.5f else rect.left

            for (wIdx in lineWordIndices) {
                val word = words[wIdx]
                val wW = textPaint.measureText(word)
                val isCurrent = wIdx == activeIdx
                val isSpoken = wIdx < activeIdx
                val isNum = isNumericHighlightToken(word)

                if (isCurrent) {
                    val pop = 1.0f + 0.06f * (0.5f + 0.5f * abs(sin(globalTimeSec * 5.2f))) + beat * 0.05f
                    val pillRect = RectF(
                        cursorX - pillPadX,
                        baselineY - textPaint.textSize * 0.92f - pillPadY,
                        cursorX + wW + pillPadX,
                        baselineY + textPaint.textSize * 0.24f + pillPadY
                    )
                    canvas.save()
                    canvas.scale(pop, pop, pillRect.centerX(), pillRect.centerY())
                    pillPaint.color = if (isNum) goldColor else accentColor
                    canvas.drawRoundRect(pillRect, pillRect.height() * 0.34f, pillRect.height() * 0.34f, pillPaint)
                    textPaint.color = if (isColorDark(pillPaint.color)) Color.WHITE else 0xFF0F172A.toInt()
                    canvas.drawText(word, cursorX, baselineY, textPaint)
                    canvas.restore()
                } else {
                    textPaint.color = when {
                        isNum -> goldColor
                        isSpoken -> withAlpha(baseTextColor, 245)
                        else -> withAlpha(baseTextColor, 178)
                    }
                    canvas.drawText(word, cursorX, baselineY, textPaint)
                }

                cursorX += wW + spaceW
            }
            baselineY += lineH
        }
    }

    private fun wrapWordIndices(
        words: List<String>,
        maxWidth: Float,
        spaceW: Float,
        paint: Paint
    ): List<List<Int>> {
        val result = ArrayList<List<Int>>()
        var current = ArrayList<Int>()
        var currentW = 0f
        for (i in words.indices) {
            val wW = paint.measureText(words[i])
            val needed = if (current.isEmpty()) wW else currentW + spaceW + wW
            if (needed > maxWidth && current.isNotEmpty()) {
                result.add(current)
                current = ArrayList()
                current.add(i)
                currentW = wW
            } else {
                current.add(i)
                currentW = needed
            }
        }
        if (current.isNotEmpty()) result.add(current)
        return result
    }

    private fun isColorDark(color: Int): Boolean {
        val l = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0
        return l < 0.56
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
