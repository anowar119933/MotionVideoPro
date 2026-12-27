package com.example.graphics.styles

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import com.example.data.AppScreenshotManager
import com.example.data.MotionSlide
import kotlin.math.min

/**
 * Style 3: light_tutorial
 * Crisp white base layered with soft pastel sky-blue, yellow, and mint radial gradients;
 * electric lime-yellow (#E6FA3C) & deep forest green (#06602F) accents;
 * top step indicator dots with checkmark on completed/final step;
 * left numbered badge + big ExtraBold title with yellow marker keyword highlight;
 * white rounded cards with soft ambient shadow popping sequentially with hand-drawn arrows;
 * phone/browser mockup slot with live typing & blinking cursor animation.
 */
object LightTutorialRenderer {

    private val GREEN_DARK = Color.parseColor("#06602F")
    private val YELLOW_NEON = Color.parseColor("#E6FA3C")
    private val INK_DARK = Color.parseColor("#11221B")
    private val SUB_TEXT = Color.parseColor("#3B4D45")
    private val CARD_BORDER = Color.parseColor("#E2ECE6")

    fun render(
        canvas: Canvas,
        context: Context,
        width: Float,
        height: Float,
        slide: MotionSlide,
        totalSlides: Int,
        progress: Float,
        t: Float,
        tf: Typeface,
        promoteApp: Boolean
    ) {
        val isPortrait = height > width * 1.05f
        val unit = min(width, height)

        // Soft pastel white canvas (sky-blue, lemon-yellow, mint radial blobs)
        drawPastelMeshBackdrop(canvas, width, height, t)

        // Top step bar with green checkmark on completed & final step
        val topPad = height * if (isPortrait) 0.055f else 0.065f
        val sidePad = width * 0.06f
        drawStepProgressBar(canvas, slide.index, totalSlides.coerceAtLeast(1), sidePad, topPad, width - sidePad * 2f, unit, tf)

        // Left-aligned numbered yellow badge + big ExtraBold title (lime marker behind key word)
        val badgeSize = (unit * 0.072f).coerceIn(34f, 68f)
        val titleTopY = topPad + badgeSize * 1.15f
        val titleWidth = width - sidePad * 2f - badgeSize - 18f
        drawNumberedCircle(canvas, slide.index + 1, sidePad, titleTopY + 2f, badgeSize, tf, progress)

        val title = NewStyleKit.resolveSmartTitle(slide)
        val titleH = NewStyleKit.drawBlurRevealTitle(
            canvas = canvas,
            title = title,
            slide = slide,
            x = sidePad + badgeSize + 18f,
            y = titleTopY,
            maxWidth = titleWidth,
            textSize = (unit * if (isPortrait) 0.068f else 0.064f).coerceIn(24f, 62f),
            baseColor = INK_DARK,
            accentColor = GREEN_DARK,
            tf = tf,
            progress = progress,
            align = Layout.Alignment.ALIGN_NORMAL,
            highlightAsMarkerBg = true,
            markerBgColor = YELLOW_NEON
        )

        // Main white rounded step cards popping in sequence with curved arrow connectors
        val cardsTop = (titleTopY + titleH + unit * 0.055f).coerceAtLeast(height * if (isPortrait) 0.25f else 0.30f)
        val cardsBottom = height * if (isPortrait) 0.80f else 0.78f
        val cardsArea = RectF(sidePad, cardsTop, width - sidePad, cardsBottom)

        drawSequentialCards(
            canvas = canvas,
            context = context,
            slide = slide,
            area = cardsArea,
            isPortrait = isPortrait,
            unit = unit,
            tf = tf,
            progress = progress,
            t = t,
            promoteApp = promoteApp
        )

        // Clean light subtitle capsule with bright yellow marker highlight behind active spoken word
        NewStyleKit.drawActiveWordSubtitle(
            canvas = canvas,
            text = slide.text,
            w = width,
            h = height,
            progress = progress,
            tf = tf,
            pillColor = Color.argb(242, 255, 255, 255),
            baseTextColor = INK_DARK,
            activeWordColor = YELLOW_NEON,
            borderColor = CARD_BORDER,
            markerHighlight = true,
            bottomMarginRatio = if (isPortrait) 0.062f else 0.048f
        )
    }

    private fun drawPastelMeshBackdrop(canvas: Canvas, w: Float, h: Float, t: Float) {
        canvas.drawColor(Color.WHITE)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val drift = kotlin.math.sin(t * 0.4f) * 28f

        // Soft sky-blue orb (top-left)
        p.shader = RadialGradient(w * 0.14f + drift, h * 0.18f, w * 0.56f, Color.argb(72, 165, 224, 255), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, p)

        // Soft warm yellow orb (center-right)
        p.shader = RadialGradient(w * 0.82f - drift, h * 0.34f, w * 0.52f, Color.argb(80, 238, 252, 130), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, p)

        // Soft mint orb (bottom-left)
        p.shader = RadialGradient(w * 0.25f, h * 0.86f, w * 0.62f, Color.argb(76, 152, 238, 198), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, p)
        p.shader = null
    }

    private fun drawStepProgressBar(
        canvas: Canvas,
        currentIndex: Int,
        totalSteps: Int,
        x: Float,
        y: Float,
        w: Float,
        unit: Float,
        tf: Typeface
    ) {
        val cappedTotal = totalSteps.coerceIn(1, 8)
        val activeStep = (currentIndex % cappedTotal)
        val dotR = (unit * 0.017f).coerceIn(8f, 16f)

        // Small green badge pill on top-left
        val pillRect = RectF(x, y, x + dotR * 5.2f, y + dotR * 2.4f)
        canvas.drawRoundRect(pillRect, dotR * 1.2f, dotR * 1.2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GREEN_DARK })
        val labelP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = YELLOW_NEON
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = dotR * 1.25f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "${NewStyleKit.toBengaliDigits(currentIndex + 1)}/${NewStyleKit.toBengaliDigits(totalSteps)}",
            pillRect.centerX(),
            pillRect.centerY() + labelP.textSize * 0.34f,
            labelP
        )

        // Step dots on top-right; completed & final step show green checkmark
        val gap = dotR * 2.9f
        val startX = x + w - gap * (cappedTotal - 1) - dotR
        val cy = pillRect.centerY()
        val fp = Paint(Paint.ANTI_ALIAS_FLAG)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = dotR * 1.2f
            textAlign = Paint.Align.CENTER
        }

        for (i in 0 until cappedTotal) {
            val cx = startX + i * gap
            val isCompleted = i < activeStep || (i == cappedTotal - 1 && activeStep == cappedTotal - 1)
            val isCurrent = i == activeStep
            when {
                isCompleted -> {
                    fp.color = GREEN_DARK
                    canvas.drawCircle(cx, cy, dotR * 1.1f, fp)
                    canvas.drawText("✓", cx, cy + tp.textSize * 0.35f, tp)
                }
                isCurrent -> {
                    fp.color = YELLOW_NEON
                    canvas.drawCircle(cx, cy, dotR * 1.2f, fp)
                    fp.color = GREEN_DARK
                    canvas.drawCircle(cx, cy, dotR * 0.48f, fp)
                }
                else -> {
                    fp.color = Color.argb(120, 6, 96, 47)
                    canvas.drawCircle(cx, cy, dotR * 0.56f, fp)
                }
            }
        }
    }

    private fun drawNumberedCircle(canvas: Canvas, num: Int, x: Float, y: Float, size: Float, tf: Typeface, progress: Float) {
        val pop = NewStyleKit.easeOutBack((progress / 0.24f).coerceIn(0f, 1f))
        val cx = x + size * 0.5f
        val cy = y + size * 0.5f
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(pop, pop)
        canvas.drawCircle(0f, 0f, size * 0.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = YELLOW_NEON })
        canvas.drawCircle(0f, 0f, size * 0.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GREEN_DARK
            style = Paint.Style.STROKE
            strokeWidth = 3f
        })
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GREEN_DARK
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = size * 0.52f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(NewStyleKit.toBengaliDigits(num), 0f, tp.textSize * 0.34f, tp)
        canvas.restore()
    }

    private fun drawSequentialCards(
        canvas: Canvas,
        context: Context,
        slide: MotionSlide,
        area: RectF,
        isPortrait: Boolean,
        unit: Float,
        tf: Typeface,
        progress: Float,
        t: Float,
        promoteApp: Boolean
    ) {
        val hasShot = promoteApp && slide.promoImages.isNotEmpty()
        val shotBmp = if (hasShot) AppScreenshotManager.getBitmap(slide.promoImages.first(), context) else null

        if (isPortrait) {
            val topCard = RectF(area.left, area.top, area.right, area.top + area.height() * 0.45f)
            val botCard = RectF(area.left, area.top + area.height() * 0.55f, area.right, area.bottom)
            drawWhiteSoftCard(canvas, topCard, NewStyleKit.easeOutBack(((progress - 0.10f) / 0.25f).coerceIn(0f, 1f))) {
                drawBrowserTypingContent(canvas, slide, topCard, tf, unit, progress, t, shotBmp)
            }
            if (progress > 0.24f) {
                drawCurvedArrow(
                    canvas,
                    topCard.centerX(),
                    topCard.bottom + 4f,
                    botCard.centerX(),
                    botCard.top - 4f,
                    ((progress - 0.24f) / 0.20f).coerceIn(0f, 1f)
                )
            }
            drawWhiteSoftCard(canvas, botCard, NewStyleKit.easeOutBack(((progress - 0.28f) / 0.26f).coerceIn(0f, 1f))) {
                drawResultSummaryCard(canvas, slide, botCard, tf, unit, progress)
            }
        } else {
            val leftCard = RectF(area.left, area.top, area.left + area.width() * 0.47f, area.bottom)
            val rightCard = RectF(area.right - area.width() * 0.46f, area.top, area.right, area.bottom)
            drawWhiteSoftCard(canvas, leftCard, NewStyleKit.easeOutBack(((progress - 0.10f) / 0.25f).coerceIn(0f, 1f))) {
                drawBrowserTypingContent(canvas, slide, leftCard, tf, unit, progress, t, shotBmp)
            }
            if (progress > 0.24f) {
                drawCurvedArrow(
                    canvas,
                    leftCard.right + 6f,
                    leftCard.centerY(),
                    rightCard.left - 6f,
                    rightCard.centerY(),
                    ((progress - 0.24f) / 0.20f).coerceIn(0f, 1f)
                )
            }
            drawWhiteSoftCard(canvas, rightCard, NewStyleKit.easeOutBack(((progress - 0.28f) / 0.26f).coerceIn(0f, 1f))) {
                drawResultSummaryCard(canvas, slide, rightCard, tf, unit, progress)
            }
        }
    }

    private fun drawWhiteSoftCard(canvas: Canvas, rect: RectF, pop: Float, content: () -> Unit) {
        if (pop <= 0.02f) return
        canvas.save()
        canvas.translate(rect.centerX(), rect.centerY())
        canvas.scale(pop, pop)
        canvas.translate(-rect.centerX(), -rect.centerY())

        // Ambient soft layered shadow
        for (i in 3 downTo 1) {
            val sr = RectF(rect.left - i * 2f, rect.top + i * 5f, rect.right + i * 2f, rect.bottom + i * 6f)
            canvas.drawRoundRect(sr, 26f, 26f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(12, 6, 40, 24) })
        }
        canvas.drawRoundRect(rect, 24f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        canvas.drawRoundRect(rect, 24f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = CARD_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 2f
        })
        content()
        canvas.restore()
    }

    private fun drawBrowserTypingContent(
        canvas: Canvas,
        slide: MotionSlide,
        rect: RectF,
        tf: Typeface,
        unit: Float,
        progress: Float,
        t: Float,
        shotBmp: android.graphics.Bitmap?
    ) {
        val barH = (rect.height() * 0.14f).coerceIn(26f, 44f)
        val dotR = (barH * 0.18f).coerceIn(4f, 8f)
        val dotColors = intArrayOf(Color.parseColor("#FF5F56"), Color.parseColor("#FFBD2E"), Color.parseColor("#27C93F"))
        dotColors.forEachIndexed { idx, col ->
            canvas.drawCircle(rect.left + 20f + idx * (dotR * 3.1f), rect.top + barH * 0.52f, dotR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col })
        }
        canvas.drawLine(rect.left + 12f, rect.top + barH, rect.right - 12f, rect.top + barH, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = CARD_BORDER
            strokeWidth = 1.6f
        })

        val bodyRect = RectF(rect.left + 18f, rect.top + barH + 14f, rect.right - 18f, rect.bottom - 18f)
        if (shotBmp != null) {
            canvas.save()
            canvas.clipPath(Path().apply { addRoundRect(bodyRect, 14f, 14f, Path.Direction.CW) })
            canvas.drawBitmap(shotBmp, null, bodyRect, Paint(Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
            return
        }

        // Word-by-word safe typing reveal with blinking vertical cursor (never breaks Bengali conjuncts)
        val words = NewStyleKit.splitWords(slide.text)
        val shownCount = ((progress / 0.72f).coerceIn(0f, 1f) * words.size).toInt().coerceIn(1, words.size.coerceAtLeast(1))
        val visibleText = words.take(shownCount).joinToString(" ")
        val cursorOn = ((t * 2.5f).toInt() % 2 == 0)
        val display = if (cursorOn) "$visibleText |" else visibleText

        val tp = android.text.TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK_DARK
            typeface = Typeface.create(tf, Typeface.NORMAL)
            textSize = (unit * 0.036f).coerceIn(16f, 34f)
        }
        val layout = android.text.StaticLayout.Builder.obtain(
            display,
            0,
            display.length,
            tp,
            bodyRect.width().toInt().coerceAtLeast(80)
        )
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(4)
            .setLineSpacing(0f, 1.24f)
            .build()

        canvas.save()
        canvas.translate(bodyRect.left, bodyRect.top + 4f)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawResultSummaryCard(
        canvas: Canvas,
        slide: MotionSlide,
        rect: RectF,
        tf: Typeface,
        unit: Float,
        progress: Float
    ) {
        val keywords = slide.highlightedKeywords.take(3).ifEmpty {
            NewStyleKit.splitWords(NewStyleKit.resolveSmartTitle(slide)).take(3)
        }
        val pad = 22f
        val rowCount = keywords.size.coerceAtLeast(1)
        val rowH = ((rect.height() - pad * 2f) / rowCount).coerceIn(38f, 92f)
        val emojis = NewStyleKit.extractMatchingEmojis(slide.text, 2)

        keywords.forEachIndexed { idx, kw ->
            val p = NewStyleKit.easeOutCubic(((progress - 0.30f - idx * 0.12f) / 0.22f).coerceIn(0f, 1f))
            if (p <= 0.02f) return@forEachIndexed
            val cy = rect.top + pad + rowH * idx + rowH * 0.5f
            val r = (rowH * 0.28f).coerceIn(12f, 24f)

            // Green checkmark badge
            val alpha = (255 * p).toInt()
            canvas.drawCircle(rect.left + pad + r, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NewStyleKit.withAlpha(GREEN_DARK, alpha) })
            val chk = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = NewStyleKit.withAlpha(YELLOW_NEON, alpha)
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = r * 1.25f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("✓", rect.left + pad + r, cy + chk.textSize * 0.34f, chk)

            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = NewStyleKit.withAlpha(INK_DARK, alpha)
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (unit * 0.036f).coerceIn(17f, 34f)
            }
            val label = if (idx == 0 && emojis.isNotEmpty()) "${emojis.first()} $kw" else kw
            canvas.drawText(label.take(26), rect.left + pad + r * 2.6f, cy + tp.textSize * 0.34f, tp)
        }
    }

    private fun drawCurvedArrow(canvas: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, drawP: Float) {
        val ap = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GREEN_DARK
            style = Paint.Style.STROKE
            strokeWidth = 5f
            strokeCap = Paint.Cap.ROUND
        }
        val ex = x1 + (x2 - x1) * drawP
        val ey = y1 + (y2 - y1) * drawP
        val path = Path().apply {
            moveTo(x1, y1)
            quadTo((x1 + ex) * 0.5f, (y1 + ey) * 0.5f - 18f, ex, ey)
        }
        canvas.drawPath(path, ap)
        if (drawP > 0.7f) {
            val dx = x2 - x1
            val dy = y2 - y1
            val len = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
            val ux = dx / len
            val uy = dy / len
            canvas.drawLine(ex, ey, ex - ux * 16f - uy * 9f, ey - uy * 16f + ux * 9f, ap)
            canvas.drawLine(ex, ey, ex - ux * 16f + uy * 9f, ey - uy * 16f - ux * 9f, ap)
        }
    }
}
