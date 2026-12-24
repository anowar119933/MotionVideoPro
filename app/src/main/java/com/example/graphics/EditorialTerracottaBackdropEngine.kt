package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import com.example.data.EditorialVisualAutoDetector
import com.example.data.MotionSlide
import com.example.data.toBengaliDigits
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * "Warm Dark Editorial & Visual Storytelling" Backdrop, Persistent Header & Subtitle Bar Engine.
 * Palette:
 * - Deep Espresso / Charcoal: #140F0D
 * - Warm Terracotta / Coral Radial Glow: #D95D39
 * - Warm Cream Card Surface: #F2ECE1
 * - Active Coral-Red Highlight: #E25B45
 */
object EditorialTerracottaBackdropEngine {

    const val BG_ESPRESSO = 0xFF140F0D.toInt()
    const val BG_WARM_DARK = 0xFF211713.toInt()
    const val GLOW_TERRACOTTA = 0xFFD95D39.toInt()
    const val CORAL_RED = 0xFFE25B45.toInt()
    const val WARM_CREAM = 0xFFF2ECE1.toInt()
    const val INK_DARK = 0xFF1E1714.toInt()
    const val INK_MUTED = 0xFF7B6F67.toInt()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val emojiPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val rect = RectF()

    private val floatingIcons = listOf("🧠", "🚀", "📅", "📊", "💻", "🔔")

    fun drawBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        slide: MotionSlide,
        totalSlides: Int,
        slideProgress: Float,
        t: Float,
        tf: Typeface
    ) {
        // 1. Deep Espresso / Charcoal gradient base
        paint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(BG_WARM_DARK, BG_ESPRESSO, 0xFF0E0A09.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)

        // 2. Central Terracotta / Coral-Red radial glow breathing subtly
        val glowPulse = 0.94f + 0.08f * sin(t * 1.4f)
        val gx = w * 0.52f + sin(t * 0.4f) * w * 0.04f
        val gy = h * 0.48f + cos(t * 0.35f) * h * 0.03f
        val gr = maxOf(w, h) * 0.58f * glowPulse
        paint.shader = RadialGradient(
            gx, gy, gr,
            intArrayOf(0x4AD95D39, 0x1ED95D39, 0x00140F0D),
            floatArrayOf(0f, 0.48f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(gx, gy, gr, paint)
        paint.shader = null

        // 3. Subtle warm editorial dot texture
        val dotGap = (min(w, h) * 0.048f).coerceIn(24f, 44f)
        paint.color = 0x14F2ECE1
        var dy = dotGap * 0.6f
        while (dy < h) {
            var dx = dotGap * 0.6f
            while (dx < w) {
                canvas.drawCircle(dx, dy, 1.35f, paint)
                dx += dotGap
            }
            dy += dotGap
        }

        // 4. Floating low-opacity edge vector emojis (🧠, 🚀, 📅, 📊, 💻, 🔔)
        val anchors = listOf(
            0.08f to 0.34f,
            0.91f to 0.24f,
            0.09f to 0.70f,
            0.92f to 0.66f,
            0.84f to 0.44f,
            0.15f to 0.52f
        )
        val baseEmojiSize = (min(w, h) * 0.055f).coerceIn(24f, 48f)
        floatingIcons.forEachIndexed { idx, em ->
            val (ax, ay) = anchors[idx % anchors.size]
            val fx = w * ax + sin(t * 0.7f + idx * 1.4f) * 8f
            val fy = h * ay + cos(t * 0.85f + idx * 1.1f) * 10f
            val rot = sin(t * 0.6f + idx) * 8f
            canvas.save()
            canvas.translate(fx, fy)
            canvas.rotate(rot)
            emojiPaint.alpha = (38 + (sin(t * 1.8f + idx) * 14f).toInt()).coerceIn(24, 58)
            emojiPaint.textSize = baseEmojiSize * (if (idx % 2 == 0) 1.0f else 0.84f)
            canvas.drawText(em, 0f, emojiPaint.textSize * 0.35f, emojiPaint)
            canvas.restore()
        }
        emojiPaint.alpha = 255

        // 5. Slim coral-red top progress bar
        val padX = w * 0.042f
        val barH = 4.5f
        val barY = h * 0.018f
        val barW = w - padX * 2f
        val total = totalSlides.coerceAtLeast(1)
        val overallFrac = ((slide.index + slideProgress.coerceIn(0f, 1f)) / total).coerceIn(0.02f, 1f)
        paint.color = 0x2AF2ECE1
        rect.set(padX, barY, padX + barW, barY + barH)
        canvas.drawRoundRect(rect, barH, barH, paint)
        paint.color = CORAL_RED
        rect.set(padX, barY, padX + barW * overallFrac, barY + barH)
        canvas.drawRoundRect(rect, barH, barH, paint)

        // 6. Persistent Top-Left 2-Line Header ("— সাব-টাইটেল —" + white headline + coral-red wipe box on last word)
        drawPersistentTopLeftHeader(canvas, w, h, slide, totalSlides, slideProgress, tf)
    }

    private fun drawPersistentTopLeftHeader(
        canvas: Canvas,
        w: Float,
        h: Float,
        slide: MotionSlide,
        totalSlides: Int,
        progress: Float,
        tf: Typeface
    ) {
        val analysis = EditorialVisualAutoDetector.analyzeForEditorial(slide, slide.index)
        val isPortrait = h > w * 1.05f
        val leftX = w * 0.046f
        val topY = if (isPortrait) h * 0.036f else h * 0.040f
        val maxW = w * 0.82f

        val subSize = (min(w, h) * 0.022f).coerceIn(13f, 20f)
        paint.typeface = tf
        paint.isFakeBoldText = false
        paint.textSize = subSize
        paint.textAlign = Paint.Align.LEFT
        paint.color = CORAL_RED

        val slideNumStr = "${toBengaliDigits(slide.index + 1)}/${toBengaliDigits(totalSlides.coerceAtLeast(1))}"
        val subLine = "— ${analysis.subHeader}  •  $slideNumStr —"
        canvas.drawText(subLine, leftX, topY + subSize, paint)

        // Main title row: white lead words + coral-red rectangular wipe box behind highlight word
        val titleSize = (min(w, h) * (if (isPortrait) 0.040f else 0.034f)).coerceIn(20f, 34f)
        paint.isFakeBoldText = true
        paint.textSize = titleSize
        val cleanTitle = slide.text
            .replace(Regex("""\s+"""), " ")
            .trim()
            .take(if (isPortrait) 34 else 48)
        val words = cleanTitle.split(" ").filter { it.isNotBlank() }
        val lastWord = words.lastOrNull() ?: analysis.highlightWord
        val leadWords = if (words.size >= 2) words.dropLast(1).joinToString(" ") else ""

        val titleY = topY + subSize + titleSize * 1.38f
        var cursorX = leftX

        if (leadWords.isNotBlank()) {
            val maxLeadW = (maxW * 0.64f).coerceAtLeast(100f)
            val ellipLead = android.text.TextUtils.ellipsize(
                leadWords, TextPaint(paint), maxLeadW, android.text.TextUtils.TruncateAt.END
            ).toString()
            paint.color = WARM_CREAM
            canvas.drawText(ellipLead, cursorX, titleY, paint)
            cursorX += paint.measureText(ellipLead) + titleSize * 0.28f
        }

        // Coral-red wipe box animation behind the key last word
        val wipeT = DynamicMotionWidgets.easeOutCubic(((progress) / 0.34f).coerceIn(0f, 1f))
        val hw = paint.measureText(lastWord)
        val padH = 10f
        val boxRect = RectF(
            cursorX - padH * 0.5f,
            titleY - titleSize * 0.96f,
            (cursorX + hw + padH * 0.8f).coerceAtMost(w - leftX),
            titleY + titleSize * 0.26f
        )
        canvas.save()
        canvas.clipRect(
            boxRect.left,
            boxRect.top,
            boxRect.left + boxRect.width() * wipeT,
            boxRect.bottom
        )
        paint.color = CORAL_RED
        canvas.drawRoundRect(boxRect, 8f, 8f, paint)
        canvas.restore()

        paint.color = Color.WHITE
        val ellipLast = android.text.TextUtils.ellipsize(
            lastWord, TextPaint(paint), (boxRect.width() - padH * 0.6f).coerceAtLeast(36f),
            android.text.TextUtils.TruncateAt.END
        ).toString()
        canvas.drawText(ellipLast, cursorX + 2f, titleY, paint)
    }

    /**
     * Bottom dark frosted pill-box subtitle bar with vertical coral-red indicator bar (`|`)
     * on the left and sharp white Bengali/English caption highlighting the active spoken phrase.
     */
    fun drawBottomFrostedSubtitleBar(
        canvas: Canvas,
        w: Float,
        bottomY: Float,
        text: String,
        slideProgress: Float,
        tf: Typeface,
        isPortrait: Boolean
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val words = clean.split(Regex("""\s+""")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return

        val windowSize = if (isPortrait) 6 else 9
        val activeWordIdx = (slideProgress * words.size).toInt().coerceIn(0, words.lastIndex)
        val winStart = (activeWordIdx / windowSize) * windowSize
        val winEnd = (winStart + windowSize).coerceAtMost(words.size)
        val snippet = words.subList(winStart, winEnd)
        val localActive = (activeWordIdx - winStart).coerceIn(0, snippet.lastIndex)

        val fontSize = (min(w, bottomY) * (if (isPortrait) 0.034f else 0.026f)).coerceIn(15f, 24f)
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textSize = fontSize
        val spaceW = paint.measureText(" ") * 1.1f
        val textW = snippet.sumOf { paint.measureText(it).toDouble() }.toFloat() +
            spaceW * (snippet.size - 1).coerceAtLeast(0)

        val barH = fontSize * 2.25f
        val leftBarW = 6f
        val padLeft = 22f
        val padRight = 22f
        val barW = (textW + padLeft + padRight + leftBarW).coerceIn(180f, w * 0.92f)
        val barRect = RectF((w - barW) * 0.5f, bottomY - barH, (w + barW) * 0.5f, bottomY)

        // Dark frosted translucent pill container
        paint.color = 0xE61E1614.toInt()
        canvas.drawRoundRect(barRect, 14f, 14f, paint)
        strokePaint.color = 0x55F2ECE1
        strokePaint.strokeWidth = 1.4f
        canvas.drawRoundRect(barRect, 14f, 14f, strokePaint)

        // Left vertical coral-red indicator bar (`|`)
        paint.color = CORAL_RED
        val indRect = RectF(barRect.left + 10f, barRect.top + 8f, barRect.left + 10f + leftBarW, barRect.bottom - 8f)
        canvas.drawRoundRect(indRect, leftBarW * 0.5f, leftBarW * 0.5f, paint)

        // Draw crisp white / softly dimmed caption words
        canvas.save()
        canvas.clipRect(indRect.right + 6f, barRect.top, barRect.right - 10f, barRect.bottom)
        val availTextW = (barRect.right - 14f) - (indRect.right + 12f)
        val fitScale = if (textW > availTextW && textW > 0f) availTextW / textW else 1f
        val drawFs = fontSize * fitScale
        paint.textSize = drawFs
        val drawSpace = paint.measureText(" ") * 1.1f
        var x = indRect.right + 14f
        val baseline = barRect.centerY() + drawFs * 0.34f
        paint.textAlign = Paint.Align.LEFT

        snippet.forEachIndexed { i, word ->
            val ww = paint.measureText(word)
            paint.color = when {
                i == localActive -> Color.WHITE
                i < localActive -> WARM_CREAM
                else -> 0x99F2ECE1.toInt()
            }
            if (i == localActive) {
                // Soft coral-red underline pill for spoken word
                paint.color = 0x3CE25B45
                canvas.drawRoundRect(
                    RectF(x - 4f, baseline - drawFs * 0.90f, x + ww + 4f, baseline + drawFs * 0.24f),
                    6f, 6f, paint
                )
                paint.color = 0xFFFF8F7A.toInt()
            }
            canvas.drawText(word, x, baseline, paint)
            x += ww + drawSpace
        }
        canvas.restore()
    }
}
