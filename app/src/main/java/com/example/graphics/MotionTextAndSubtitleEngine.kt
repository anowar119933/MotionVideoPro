package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.CardTextAnimMode
import com.example.data.MotionSlide
import com.example.data.VisualPresetTheme
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/**
 * Typography, Bengali Kinetic Karaoke Subtitles & Card Text Animation Engine (100% Offline Canvas):
 * - SaaS Typography Color System (#111827 charcoal title, #6B7280 muted gray sub-label, #FFFFFF pill text)
 * - Bengali Karaoke Subtitle Bar (highlights spoken word from gray to white / #EC4899 / #F5B82E)
 * - 3 Card Text Modes:
 *   1. TYPEWRITER_SYNC: progressive reveal with blinking cursor (|)
 *   2. WORD_POP_PILL: sliding green/red/gold pill box behind active word + animated wavy underline
 *   3. SLOT_MACHINE_SWAP: vertical slide swap from old label to new label (e.g. Tech A -> Tech B)
 * - Animated Strikethrough draw-over effect
 */
object MotionTextAndSubtitleEngine {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val rect = RectF()
    private val wavePath = Path()

    /** Renders text inside a card box using one of the 3 signature animation modes. */
    fun drawAnimatedCardText(
        canvas: Canvas,
        area: RectF,
        text: String,
        mode: CardTextAnimMode,
        textColor: Int,
        accentColor: Int,
        secondaryColor: Int,
        progress: Float,
        t: Float,
        tf: Typeface,
        isDarkCard: Boolean,
        enableStrikethrough: Boolean = false,
        slotSwapTarget: String = "",
        showHandCursor: Boolean = false
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val availW = area.width().toInt().coerceAtLeast(60)
        val fontSize = (min(area.height() * 0.38f, area.width() * 0.088f)).coerceIn(18f, 38f)

        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            isFakeBoldText = true
            color = textColor
            this.textSize = fontSize
        }

        when (mode) {
            CardTextAnimMode.TYPEWRITER_SYNC -> drawTypewriterSync(
                canvas, area, clean, tp, accentColor, progress, t, showHandCursor
            )
            CardTextAnimMode.SLOT_MACHINE_SWAP -> {
                val (fromTxt, toTxt) = parseSlotPair(clean, slotSwapTarget)
                drawSlotMachineSwap(canvas, area, fromTxt, toTxt, tp, accentColor, secondaryColor, progress)
            }
            CardTextAnimMode.WORD_POP_PILL -> drawWordPopPillAndWavy(
                canvas, area, clean, tp, accentColor, secondaryColor, progress, t, isDarkCard
            )
        }

        if (enableStrikethrough && progress > 0.42f) {
            val strikeP = ((progress - 0.42f) / 0.25f).coerceIn(0f, 1f)
            val sy = area.centerY()
            val sx0 = area.left + 8f
            val sx1 = sx0 + (area.width() - 16f) * strikeP
            strokePaint.color = 0xFFEF4444.toInt()
            strokePaint.strokeWidth = (fontSize * 0.14f).coerceIn(3.5f, 6.5f)
            canvas.drawLine(sx0, sy + 2f, sx1, sy - 2f, strokePaint)
        }
    }

    /** Mode 1: Typewriter Sync with blinking cursor | (preserves intact Bengali HarfBuzz shaping via clipRect). */
    private fun drawTypewriterSync(
        canvas: Canvas,
        area: RectF,
        text: String,
        tp: TextPaint,
        accentColor: Int,
        progress: Float,
        t: Float,
        showHandCursor: Boolean
    ) {
        val availW = area.width().toInt().coerceAtLeast(60)
        val layout = buildSafeLayout(text, tp, availW, area.height())
        val lineCount = layout.lineCount.coerceAtLeast(1)
        val ox = area.left
        val oy = area.top + ((area.height() - layout.height) * 0.5f).coerceAtLeast(2f)

        val revealT = (progress / 0.68f).coerceIn(0f, 1f)
        val scaled = revealT * lineCount
        val activeLine = scaled.toInt().coerceIn(0, lineCount - 1)
        val lineFrac = (scaled - activeLine).coerceIn(0f, 1f)

        var cursorX = ox
        var cursorY = oy
        var cursorH = tp.textSize * 1.15f

        for (i in 0 until lineCount) {
            val lTop = layout.getLineTop(i).toFloat()
            val lBot = layout.getLineBottom(i).toFloat() + 6f
            val lLeft = layout.getLineLeft(i).coerceAtLeast(0f)
            val lRight = layout.getLineRight(i).coerceAtMost(availW.toFloat())
            canvas.save()
            canvas.translate(ox, oy)
            when {
                i < activeLine || revealT >= 0.995f -> {
                    canvas.clipRect(0f, lTop - 6f, availW.toFloat() + 8f, lBot)
                    layout.draw(canvas)
                    if (i == lineCount - 1) {
                        cursorX = ox + lRight + 4f
                        cursorY = oy + lTop
                        cursorH = (layout.getLineBottom(i) - layout.getLineTop(i)).toFloat().coerceAtLeast(tp.textSize)
                    }
                }
                i == activeLine -> {
                    val clipR = lLeft + (lRight - lLeft) * lineFrac
                    canvas.clipRect(0f, lTop - 6f, clipR + 2f, lBot)
                    layout.draw(canvas)
                    cursorX = ox + clipR + 3f
                    cursorY = oy + lTop
                    cursorH = (layout.getLineBottom(i) - layout.getLineTop(i)).toFloat().coerceAtLeast(tp.textSize)
                }
            }
            canvas.restore()
        }

        // Blinking cursor (|)
        val blinkOn = ((t * 3.4f).toInt() % 2 == 0) || revealT < 0.98f
        if (blinkOn) {
            paint.color = accentColor
            canvas.drawRoundRect(
                RectF(cursorX, cursorY + 2f, cursorX + 4f, cursorY + cursorH - 2f),
                2f, 2f, paint
            )
        }
        if (showHandCursor && revealT < 0.98f) {
            VectorStrokeAndHandDrawEngine.drawMarkerDrawingHand(
                canvas, cursorX, cursorY + cursorH * 0.78f,
                scale = (area.height() / 160f).coerceIn(0.45f, 0.85f),
                markerColor = accentColor
            )
        }
    }

    /** Mode 2: Word-by-Word Pop with sliding colored pill box + animated wavy underline. */
    private fun drawWordPopPillAndWavy(
        canvas: Canvas,
        area: RectF,
        text: String,
        tp: TextPaint,
        accentColor: Int,
        secondaryColor: Int,
        progress: Float,
        t: Float,
        isDarkCard: Boolean
    ) {
        val words = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return

        // Shrink text until wrapped word rows fit cleanly inside box
        var fs = tp.textSize
        val minFs = 15f
        val spaceW: () -> Float = { tp.measureText(" ") * 1.1f }
        var lines: List<List<String>>
        val maxW = area.width().coerceAtLeast(60f)
        while (true) {
            tp.textSize = fs
            val rows = mutableListOf<MutableList<String>>()
            var cur = mutableListOf<String>()
            var curW = 0f
            words.forEach { w ->
                val ww = tp.measureText(w)
                val nextW = if (cur.isEmpty()) ww else curW + spaceW() + ww
                if (nextW > maxW && cur.isNotEmpty()) {
                    rows.add(cur)
                    cur = mutableListOf(w)
                    curW = ww
                } else {
                    cur.add(w)
                    curW = nextW
                }
            }
            if (cur.isNotEmpty()) rows.add(cur)
            lines = rows
            if (rows.size * fs * 1.48f <= area.height() || fs <= minFs) break
            fs -= 1.8f
        }

        val lineH = fs * 1.46f
        val totalH = lines.size * lineH
        val startY = area.top + ((area.height() - totalH) * 0.5f).coerceAtLeast(4f) + fs * 0.85f
        val activeIdx = (progress * words.size * 1.05f).toInt().coerceIn(0, words.lastIndex)

        var wordCounter = 0
        val pillPalette = intArrayOf(0xFF10B981.toInt(), 0xFFEF4444.toInt(), 0xFFF5B82E.toInt(), accentColor)
        val baseInk = tp.color
        val mutedInk = if (isDarkCard) 0xFF9CA3AF.toInt() else 0xFF6B7280.toInt()

        lines.forEachIndexed { rIdx, row ->
            var x = area.left
            val y = startY + rIdx * lineH
            row.forEach { word ->
                val ww = tp.measureText(word)
                val isCurrent = wordCounter == activeIdx
                val isPast = wordCounter < activeIdx

                if (isCurrent) {
                    val pillCol = pillPalette[wordCounter % pillPalette.size]
                    val popT = ((progress * words.size) - wordCounter).coerceIn(0f, 1f)
                    val pop = DynamicMotionWidgets.easeOutBack(popT.coerceAtLeast(0.45f))
                    val pRect = RectF(x - 6f, y - fs * 0.92f, x + ww + 6f, y + fs * 0.30f)
                    canvas.save()
                    canvas.scale(pop, pop, pRect.centerX(), pRect.centerY())
                    paint.color = pillCol
                    canvas.drawRoundRect(pRect, fs * 0.38f, fs * 0.38f, paint)
                    tp.color = if (pillCol == 0xFFF5B82E.toInt()) 0xFF111827.toInt() else Color.WHITE
                    canvas.drawText(word, x, y, tp)
                    canvas.restore()

                    // Animated wavy underline under highlighted keyword
                    drawWavyUnderline(canvas, x, x + ww, y + fs * 0.36f, secondaryColor, t)
                } else {
                    tp.color = if (isPast) baseInk else mutedInk
                    canvas.drawText(word, x, y, tp)
                }
                x += ww + spaceW()
                wordCounter++
            }
        }
        tp.color = baseInk
    }

    /** Mode 3: Slot-Machine Vertical Swap (old text slides up & out, new text slides up & locks in). */
    private fun drawSlotMachineSwap(
        canvas: Canvas,
        area: RectF,
        fromText: String,
        toText: String,
        tp: TextPaint,
        accentColor: Int,
        secondaryColor: Int,
        progress: Float
    ) {
        val availW = area.width().toInt().coerceAtLeast(60)
        val swapT = DynamicMotionWidgets.easeOutBack(((progress - 0.28f) / 0.36f).coerceIn(0f, 1f))
        val slideH = area.height()

        canvas.save()
        canvas.clipRect(area.left - 4f, area.top, area.right + 4f, area.bottom)

        // Small chip showing slot arrow swap status
        val oldColor = tp.color
        val fromLayout = buildSafeLayout(fromText, tp, availW, slideH * 0.85f)
        val fy = area.top + ((slideH - fromLayout.height) * 0.5f) - swapT * slideH
        canvas.save()
        canvas.translate(area.left, fy)
        tp.color = withAlpha(oldColor, ((1f - swapT) * 255f).toInt().coerceIn(0, 255))
        fromLayout.draw(canvas)
        canvas.restore()

        val toPaint = TextPaint(tp).apply { color = accentColor }
        val toLayout = buildSafeLayout(toText, toPaint, availW, slideH * 0.85f)
        val ty = area.top + ((slideH - toLayout.height) * 0.5f) + (1f - swapT) * slideH
        canvas.save()
        canvas.translate(area.left, ty)
        // Highlight bar behind incoming slot text
        if (swapT > 0.1f) {
            paint.color = withAlpha(secondaryColor, (swapT * 46f).toInt().coerceIn(0, 52))
            canvas.drawRoundRect(RectF(-6f, -4f, toLayout.width + 8f, toLayout.height + 6f), 12f, 12f, paint)
        }
        toPaint.color = withAlpha(accentColor, (swapT * 255f).toInt().coerceIn(0, 255))
        toLayout.draw(canvas)
        canvas.restore()

        canvas.restore()
        tp.color = oldColor
    }

    /**
     * Bengali Kinetic Karaoke Subtitle Bar anchored cleanly above the bottom CTA.
     * Unspoken words are muted gray; active spoken word glows bright white / magenta-pink #EC4899 / gold #F5B82E.
     */
    fun drawKaraokeSubtitleBar(
        canvas: Canvas,
        w: Float,
        bottomY: Float,
        preset: VisualPresetTheme,
        text: String,
        slideProgress: Float,
        tf: Typeface,
        isPortrait: Boolean
    ) {
        if (preset == VisualPresetTheme.EDITORIAL_TERRACOTTA_DARK) {
            EditorialTerracottaBackdropEngine.drawBottomFrostedSubtitleBar(
                canvas = canvas,
                w = w,
                bottomY = bottomY,
                text = text,
                slideProgress = slideProgress,
                tf = tf,
                isPortrait = isPortrait
            )
            return
        }

        val clean = text.trim()
        if (clean.isEmpty()) return
        val words = clean.split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return

        // Show sliding window of max 6 words so subtitle stays razor-sharp & readable
        val windowSize = if (isPortrait) 5 else 8
        val globalActive = (slideProgress * words.size).toInt().coerceIn(0, words.lastIndex)
        val windowStart = (globalActive / windowSize) * windowSize
        val windowEnd = (windowStart + windowSize).coerceAtMost(words.size)
        val visibleWords = words.subList(windowStart, windowEnd)
        val localActive = (globalActive - windowStart).coerceIn(0, visibleWords.lastIndex)

        val fontSize = (min(w, bottomY) * (if (isPortrait) 0.036f else 0.028f)).coerceIn(15f, 26f)
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textSize = fontSize
        val spaceW = paint.measureText(" ") * 1.15f
        val totalTextW = visibleWords.sumOf { paint.measureText(it).toDouble() }.toFloat() +
            spaceW * (visibleWords.size - 1).coerceAtLeast(0)

        val padX = 24f
        val barH = fontSize * 2.15f
        val barW = (totalTextW + padX * 2f).coerceAtMost(w * 0.92f)
        val barRect = RectF((w - barW) * 0.5f, bottomY - barH, (w + barW) * 0.5f, bottomY)

        // Theme-matched bar background
        val barBg = when (preset) {
            VisualPresetTheme.CARTOON_EXPLAINER_2D -> 0xEA111827.toInt()
            VisualPresetTheme.SAAS_GLASSMORPHISM -> 0xEB1E1B4B.toInt()
            VisualPresetTheme.DARK_TECH_GOLD -> 0xEE0F1117.toInt()
            VisualPresetTheme.WHITEBOARD_HAND_DRAW -> 0xEA111827.toInt()
            VisualPresetTheme.EDITORIAL_TERRACOTTA_DARK -> 0xE61E1614.toInt()
            VisualPresetTheme.LEGACY_AUTO -> 0xD90F172A.toInt()
        }
        val activeColor = when (preset) {
            VisualPresetTheme.SAAS_GLASSMORPHISM -> 0xFFEC4899.toInt()
            VisualPresetTheme.DARK_TECH_GOLD -> 0xFFF5B82E.toInt()
            VisualPresetTheme.CARTOON_EXPLAINER_2D -> 0xFF34D399.toInt()
            VisualPresetTheme.WHITEBOARD_HAND_DRAW -> 0xFFF5B82E.toInt()
            VisualPresetTheme.EDITORIAL_TERRACOTTA_DARK -> 0xFFE25B45.toInt()
            VisualPresetTheme.LEGACY_AUTO -> 0xFFFDE047.toInt()
        }

        paint.color = barBg
        canvas.drawRoundRect(barRect, barH * 0.38f, barH * 0.38f, paint)
        strokePaint.color = withAlpha(activeColor, 175)
        strokePaint.strokeWidth = 2.0f
        canvas.drawRoundRect(barRect, barH * 0.38f, barH * 0.38f, strokePaint)

        // Clip cleanly so long words never escape bar
        canvas.save()
        canvas.clipRect(barRect.left + 8f, barRect.top, barRect.right - 8f, barRect.bottom)
        val scaleFit = if (totalTextW > barW - padX * 1.4f) ((barW - padX * 1.4f) / totalTextW) else 1f
        val drawFs = fontSize * scaleFit
        paint.textSize = drawFs
        val drawSpace = paint.measureText(" ") * 1.15f
        val drawTotalW = visibleWords.sumOf { paint.measureText(it).toDouble() }.toFloat() +
            drawSpace * (visibleWords.size - 1).coerceAtLeast(0)
        var x = barRect.centerX() - drawTotalW * 0.5f
        val baselineY = barRect.centerY() + drawFs * 0.34f
        paint.textAlign = Paint.Align.LEFT

        visibleWords.forEachIndexed { idx, word ->
            val ww = paint.measureText(word)
            when {
                idx == localActive -> {
                    paint.color = withAlpha(activeColor, 62)
                    canvas.drawRoundRect(
                        RectF(x - 6f, baselineY - drawFs * 0.96f, x + ww + 6f, baselineY + drawFs * 0.28f),
                        drawFs * 0.32f, drawFs * 0.32f, paint
                    )
                    paint.color = activeColor
                }
                idx < localActive -> paint.color = Color.WHITE
                else -> paint.color = 0xFF9CA3AF.toInt()
            }
            canvas.drawText(word, x, baselineY, paint)
            x += ww + drawSpace
        }
        canvas.restore()
    }

    /** Animated wavy marker underline beneath a highlighted phrase. */
    fun drawWavyUnderline(canvas: Canvas, xStart: Float, xEnd: Float, y: Float, color: Int, t: Float) {
        if (xEnd <= xStart + 4f) return
        wavePath.reset()
        val amp = 3.2f
        val step = 6f
        var x = xStart
        wavePath.moveTo(x, y)
        while (x < xEnd) {
            x = (x + step).coerceAtMost(xEnd)
            val wy = y + sin(((x - xStart) * 0.32f + t * 5f).toDouble()).toFloat() * amp
            wavePath.lineTo(x, wy)
        }
        strokePaint.color = color
        strokePaint.strokeWidth = 2.8f
        canvas.drawPath(wavePath, strokePaint)
    }

    private fun parseSlotPair(clean: String, explicitTarget: String): Pair<String, String> {
        if (explicitTarget.contains("->")) {
            val parts = explicitTarget.split("->").map { it.trim() }
            if (parts.size >= 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                return parts[0] to parts[1]
            }
        }
        if (clean.contains("->")) {
            val parts = clean.split("->").map { it.trim() }
            if (parts.size >= 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                return parts[0] to parts[1]
            }
        }
        if (explicitTarget.isNotBlank()) return clean to explicitTarget.trim()
        val words = clean.split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.size >= 4) {
            val mid = words.size / 2
            return words.subList(0, mid).joinToString(" ") to words.subList(mid, words.size).joinToString(" ")
        }
        return "আগের পদ্ধতি" to clean
    }

    private fun buildSafeLayout(text: String, tp: TextPaint, width: Int, maxH: Float): StaticLayout {
        var fs = tp.textSize
        val minFs = 14f
        while (true) {
            tp.textSize = fs
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(fs * 0.14f, 1f)
                .setIncludePad(false)
                .build()
            if (layout.height <= maxH || fs <= minFs) return layout
            fs -= 1.8f
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
