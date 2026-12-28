package com.example.graphics.styles

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import com.example.data.AppScreenshotManager
import com.example.data.MotionSlide
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Style 2: redblack_cine
 * Alternating Black (#0D0D0D) & Off-White (#F0EEEA) slides with signature Red (#E00000),
 * diagonal red-black striped wipe transition, red-shadow tilted cards entering with motion-blur ghosts,
 * ExtraBold title with red keyword & animated red strikethrough for rejected ideas,
 * hanging icon, target bullseye + magnifier, warning triangle, 01/02 numbered badges,
 * bullet list cards, subtle drifting circles/particles, and slow cinematic zoom.
 */
object RedBlackCineRenderer {

    private val RED = Color.parseColor("#E00000")
    private val BLACK = Color.parseColor("#0D0D0D")
    private val OFF_WHITE = Color.parseColor("#F0EEEA")
    private val MUTED_LIGHT = Color.parseColor("#CFCBC2")
    private val MUTED_DARK = Color.parseColor("#2A2A2E")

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
        val isDark = slide.index % 2 == 0
        val bgColor = if (isDark) BLACK else OFF_WHITE
        val fgColor = if (isDark) OFF_WHITE else BLACK
        val subtleRing = if (isDark) Color.argb(26, 255, 255, 255) else Color.argb(22, 13, 13, 13)
        val isNegated = NewStyleKit.hasNegation(slide.text)

        // Base background
        canvas.drawColor(bgColor)

        // Slow cinematic camera zoom
        val zoom = 1f + progress * 0.042f
        canvas.save()
        canvas.translate(width * 0.5f, height * 0.5f)
        canvas.scale(zoom, zoom)
        canvas.translate(-width * 0.5f, -height * 0.5f)

        // Subtle drifting rings & floating particles
        drawAtmosphereRings(canvas, width, height, unit, subtleRing, t, isDark)

        // Layout regions (portrait & landscape safe areas)
        val safePadX = width * 0.07f
        val topBadgeY = height * if (isPortrait) 0.085f else 0.09f

        // Top 01/02 numbered pill badge
        drawNumberBadge(canvas, slide.index + 1, safePadX, topBadgeY, unit, tf, isDark)

        // Content geometry split
        val textLeft = safePadX
        val textWidth = if (isPortrait) width - safePadX * 2f else width * 0.48f
        val titleTopY = if (isPortrait) height * 0.165f else height * 0.24f
        val titleSize = (unit * if (isPortrait) 0.082f else 0.076f).coerceIn(28f, 76f)

        val title = NewStyleKit.resolveSmartTitle(slide)
        NewStyleKit.drawBlurRevealTitle(
            canvas = canvas,
            title = title,
            slide = slide,
            x = textLeft,
            y = titleTopY,
            maxWidth = textWidth,
            textSize = titleSize,
            baseColor = fgColor,
            accentColor = RED,
            tf = tf,
            progress = progress,
            align = Layout.Alignment.ALIGN_NORMAL,
            drawStrikethrough = isNegated,
            strikeColor = RED
        )

        // Hero visual card / iconic motif region
        val visualRect = if (isPortrait) {
            RectF(width * 0.12f, height * 0.41f, width * 0.88f, height * 0.77f)
        } else {
            RectF(width * 0.56f, height * 0.19f, width * 0.92f, height * 0.75f)
        }

        // Slide-in motion blur entrance from left or right alternating per slide
        val enterDir = if (slide.index % 2 == 0) 1f else -1f
        val slideP = NewStyleKit.easeOutCubic((progress / 0.30f).coerceIn(0f, 1f))
        val remaining = (1f - slideP) * width * 0.45f * enterDir
        val cardMode = slide.index % 4

        when (cardMode) {
            0 -> drawTiltedRedShadowCard(canvas, context, slide, visualRect, remaining, enterDir, isDark, isNegated, tf, t, progress, promoteApp)
            1 -> drawTargetAndMagnifier(canvas, visualRect, remaining, isDark, unit, t, progress)
            2 -> drawBulletListCard(canvas, slide, visualRect, remaining, isDark, tf, unit, progress)
            else -> drawWarningOrHangingIcon(canvas, slide, visualRect, remaining, isDark, isNegated, unit, t, progress, tf)
        }

        canvas.restore()

        // Diagonal red-black striped wipe transition on entry (0.0 -> 0.19)
        if (progress < 0.20f) {
            drawDiagonalStripeWipe(canvas, width, height, (progress / 0.20f).coerceIn(0f, 1f))
        }

        // Bottom crisp dark capsule subtitle highlighting active spoken word
        NewStyleKit.drawActiveWordSubtitle(
            canvas = canvas,
            text = slide.text,
            w = width,
            h = height,
            progress = progress,
            tf = tf,
            pillColor = Color.argb(235, 18, 18, 22),
            baseTextColor = OFF_WHITE,
            activeWordColor = if (isNegated) Color.parseColor("#FF4D4D") else Color.parseColor("#FFD83D"),
            borderColor = NewStyleKit.withAlpha(RED, 160),
            bottomMarginRatio = if (isPortrait) 0.068f else 0.052f
        )
    }

    private fun drawAtmosphereRings(canvas: Canvas, w: Float, h: Float, unit: Float, ringColor: Int, t: Float, isDark: Boolean) {
        val rp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ringColor
            style = Paint.Style.STROKE
            strokeWidth = 2.4f
        }
        canvas.drawCircle(w * 0.85f + sin(t * 0.4f) * 18f, h * 0.22f, unit * 0.22f, rp)
        canvas.drawCircle(w * 0.14f + cos(t * 0.35f) * 14f, h * 0.78f, unit * 0.28f, rp)

        val dotP = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 14) {
            val px = ((i * 197f + t * (10f + i % 5 * 4f)) % w)
            val py = ((i * 131f + sin(t * 0.8f + i) * 24f) % h + h) % h
            dotP.color = if (i % 4 == 0) NewStyleKit.withAlpha(RED, 95) else ringColor
            canvas.drawCircle(px, py, 2.5f + (i % 3) * 1.4f, dotP)
        }
    }

    private fun drawNumberBadge(canvas: Canvas, number: Int, x: Float, y: Float, unit: Float, tf: Typeface, isDark: Boolean) {
        val r = (unit * 0.040f).coerceIn(18f, 38f)
        val badgeColor = if (isDark) RED else BLACK
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = badgeColor }
        canvas.drawCircle(x + r, y + r, r, fill)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = r * 0.82f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(NewStyleKit.toBengaliTwoDigit(number), x + r, y + r + tp.textSize * 0.34f, tp)

        // Subtle red accent rule right beside badge
        val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = RED
            strokeWidth = 4f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(x + r * 2.35f, y + r, x + r * 4.4f, y + r, lp)
    }

    private fun drawTiltedRedShadowCard(
        canvas: Canvas,
        context: Context,
        slide: MotionSlide,
        rect: RectF,
        dx: Float,
        dir: Float,
        isDark: Boolean,
        isNegated: Boolean,
        tf: Typeface,
        t: Float,
        progress: Float,
        promoteApp: Boolean
    ) {
        val tilt = -2.8f * dir + sin(t * 0.9f) * 0.8f
        // Motion blur ghost trail when sliding in
        val ghostCount = if (kotlin.math.abs(dx) > 8f) 3 else 0
        for (g in ghostCount downTo 1) {
            canvas.save()
            canvas.translate(dx + g * 18f * dir, 0f)
            canvas.rotate(tilt, rect.centerX(), rect.centerY())
            val gp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NewStyleKit.withAlpha(RED, 38 / g) }
            canvas.drawRoundRect(rect, 22f, 22f, gp)
            canvas.restore()
        }

        canvas.save()
        canvas.translate(dx, 0f)
        canvas.rotate(tilt, rect.centerX(), rect.centerY())

        // Solid red offset drop shadow
        val shadowRect = RectF(rect.left + 16f, rect.top + 18f, rect.right + 16f, rect.bottom + 18f)
        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = RED }
        canvas.drawRoundRect(shadowRect, 22f, 22f, sp)

        // Card surface
        val cp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (isDark) Color.parseColor("#1A1A1E") else Color.WHITE }
        canvas.drawRoundRect(rect, 22f, 22f, cp)
        val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isDark) MUTED_DARK else MUTED_LIGHT
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawRoundRect(rect, 22f, 22f, bp)

        // Show user promo screenshot when promoteApp == true (progress-synced across multiple screenshots)
        val shotBmp = if (promoteApp) {
            AppScreenshotManager.ensureInitialized(context)
            val explicit = slide.promoImages.map { it.trim() }.filter { it.isNotEmpty() }
            if (explicit.isNotEmpty()) {
                val pickIdx = (progress * explicit.size).toInt().coerceIn(0, explicit.lastIndex)
                AppScreenshotManager.getBitmap(explicit[pickIdx], context)
                    ?: explicit.firstNotNullOfOrNull { AppScreenshotManager.getBitmap(it, context) }
            } else if (slide.isAppPromo) {
                AppScreenshotManager.getBitmapAt(slide.index, context)
            } else null
        } else null

        if (shotBmp != null) {
            val inner = RectF(rect.left + 14f, rect.top + 14f, rect.right - 14f, rect.bottom - 14f)
            canvas.save()
            canvas.clipPath(Path().apply { addRoundRect(inner, 14f, 14f, Path.Direction.CW) })
            canvas.drawBitmap(shotBmp, null, inner, Paint(Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        } else {
            // Dynamic script icon + clean graphic bars derived from script keywords
            val emojis = NewStyleKit.extractMatchingEmojis(slide.text, 1)
            val centerGlyph = emojis.firstOrNull() ?: if (isNegated) "✖" else "◆"
            val ep = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isNegated) RED else (if (isDark) OFF_WHITE else BLACK)
                textSize = min(rect.width(), rect.height()) * 0.28f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(centerGlyph, rect.centerX(), rect.centerY() - rect.height() * 0.04f, ep)

            val kw = slide.highlightedKeywords.firstOrNull()
                ?: NewStyleKit.splitWords(NewStyleKit.resolveSmartTitle(slide)).lastOrNull().orEmpty()
            val kp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isDark) OFF_WHITE else BLACK
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = min(rect.width(), rect.height()) * 0.11f
                textAlign = Paint.Align.CENTER
            }
            if (kw.isNotBlank()) {
                canvas.drawText(kw, rect.centerX(), rect.bottom - rect.height() * 0.16f, kp)
            }
        }

        if (isNegated && progress > 0.30f) {
            val xp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = RED
                strokeWidth = 10f
                strokeCap = Paint.Cap.ROUND
            }
            val sp2 = NewStyleKit.easeOutCubic(((progress - 0.30f) / 0.22f).coerceIn(0f, 1f))
            canvas.drawLine(rect.left + 28f, rect.top + 28f, rect.left + 28f + (rect.width() - 56f) * sp2, rect.bottom - 28f, xp)
        }
        canvas.restore()
    }

    private fun drawTargetAndMagnifier(
        canvas: Canvas,
        rect: RectF,
        dx: Float,
        isDark: Boolean,
        unit: Float,
        t: Float,
        progress: Float
    ) {
        val cx = rect.centerX() + dx
        val cy = rect.centerY()
        val r = min(rect.width(), rect.height()) * 0.42f
        val pop = NewStyleKit.easeOutBack((progress / 0.32f).coerceIn(0f, 1f))
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(pop, pop)

        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        fill.color = RED; canvas.drawCircle(0f, 0f, r, fill)
        fill.color = if (isDark) BLACK else OFF_WHITE; canvas.drawCircle(0f, 0f, r * 0.72f, fill)
        fill.color = RED; canvas.drawCircle(0f, 0f, r * 0.44f, fill)
        fill.color = Color.WHITE; canvas.drawCircle(0f, 0f, r * 0.18f, fill)

        // Magnifying glass orbiting smoothly across bullseye
        val mx = cos(t * 1.4f) * r * 0.22f - r * 0.26f
        val my = sin(t * 1.4f) * r * 0.16f + r * 0.22f
        val mr = r * 0.36f
        val lensFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(60, 255, 255, 255) }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isDark) OFF_WHITE else BLACK
            style = Paint.Style.STROKE
            strokeWidth = (unit * 0.015f).coerceIn(6f, 14f)
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawCircle(mx, my, mr, lensFill)
        canvas.drawCircle(mx, my, mr, stroke)
        canvas.drawLine(mx + mr * 0.70f, my + mr * 0.70f, mx + mr * 1.38f, my + mr * 1.38f, stroke)
        canvas.restore()
    }

    private fun drawBulletListCard(
        canvas: Canvas,
        slide: MotionSlide,
        rect: RectF,
        dx: Float,
        isDark: Boolean,
        tf: Typeface,
        unit: Float,
        progress: Float
    ) {
        val rawItems = if (slide.highlightedKeywords.isNotEmpty()) {
            slide.highlightedKeywords.take(3)
        } else {
            NewStyleKit.splitWords(slide.text).chunked(3).take(3).map { it.joinToString(" ") }
        }
        val items = if (rawItems.isNotEmpty()) rawItems else listOf(NewStyleKit.resolveSmartTitle(slide))
        val rowH = (rect.height() * 0.26f).coerceIn(58f, 120f)
        val gap = (rect.height() - rowH * items.size) / (items.size + 1).coerceAtLeast(1)

        items.forEachIndexed { idx, label ->
            val appearP = NewStyleKit.easeOutCubic(((progress - idx * 0.12f) / 0.24f).coerceIn(0f, 1f))
            val top = rect.top + gap * (idx + 1) + rowH * idx
            val rowRect = RectF(rect.left + dx + (1f - appearP) * 48f, top, rect.right + dx + (1f - appearP) * 48f, top + rowH)
            val shadow = RectF(rowRect.left + 8f, rowRect.top + 8f, rowRect.right + 8f, rowRect.bottom + 8f)
            val alpha = (255 * appearP).toInt()
            canvas.drawRoundRect(shadow, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NewStyleKit.withAlpha(RED, (alpha * 0.85f).toInt()) })
            canvas.drawRoundRect(rowRect, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NewStyleKit.withAlpha(if (isDark) Color.parseColor("#1D1D22") else Color.WHITE, alpha) })

            // Red bullet dot
            canvas.drawCircle(rowRect.left + rowH * 0.38f, rowRect.centerY(), rowH * 0.13f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NewStyleKit.withAlpha(RED, alpha) })

            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = NewStyleKit.withAlpha(if (isDark) OFF_WHITE else BLACK, alpha)
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (unit * 0.036f).coerceIn(18f, 36f)
            }
            canvas.drawText(label.take(28), rowRect.left + rowH * 0.68f, rowRect.centerY() + tp.textSize * 0.34f, tp)
        }
    }

    private fun drawWarningOrHangingIcon(
        canvas: Canvas,
        slide: MotionSlide,
        rect: RectF,
        dx: Float,
        isDark: Boolean,
        isNegated: Boolean,
        unit: Float,
        t: Float,
        progress: Float,
        tf: Typeface
    ) {
        val cx = rect.centerX() + dx
        val topAnchor = rect.top - unit * 0.06f
        val swing = sin(t * 2.1f) * 6f
        val r = min(rect.width(), rect.height()) * 0.38f

        canvas.save()
        canvas.translate(cx, topAnchor)
        canvas.rotate(swing)

        // Hanging cord line
        val cordP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isDark) OFF_WHITE else BLACK
            strokeWidth = 4f
        }
        canvas.drawLine(0f, -unit * 0.12f, 0f, r * 0.30f, cordP)

        val cy = r * 1.10f
        if (isNegated) {
            // Bold red warning triangle
            val tri = Path().apply {
                moveTo(0f, cy - r)
                lineTo(r * 1.05f, cy + r * 0.78f)
                lineTo(-r * 1.05f, cy + r * 0.78f)
                close()
            }
            canvas.drawPath(tri, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = RED })
            val exP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = r * 0.95f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("!", 0f, cy + r * 0.50f, exP)
        } else {
            // Crisp circular hanging emblem showing script-matched icon
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (isDark) OFF_WHITE else BLACK }
            canvas.drawCircle(0f, cy, r * 0.85f, fill)
            val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = RED
                style = Paint.Style.STROKE
                strokeWidth = 8f
            }
            canvas.drawCircle(0f, cy, r * 0.85f, stroke)
            val glyph = NewStyleKit.extractMatchingEmojis(slide.text, 1).firstOrNull() ?: "?"
            val gp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isDark) BLACK else OFF_WHITE
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = r * 0.78f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(glyph, 0f, cy + r * 0.28f, gp)
        }
        canvas.restore()
    }

    private fun drawDiagonalStripeWipe(canvas: Canvas, w: Float, h: Float, p: Float) {
        val eased = NewStyleKit.easeInOutCubic(p)
        val offset = w * 1.6f * eased
        val redP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = RED }
        val blkP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BLACK }

        val stripeW = w * 0.36f
        val p1 = Path().apply {
            moveTo(-w * 0.2f + offset, 0f)
            lineTo(-w * 0.2f + stripeW + offset, 0f)
            lineTo(-w * 0.6f + stripeW + offset, h)
            lineTo(-w * 0.6f + offset, h)
            close()
        }
        val p2 = Path().apply {
            moveTo(-w * 0.2f + stripeW * 0.8f + offset, 0f)
            lineTo(-w * 0.2f + stripeW * 1.65f + offset, 0f)
            lineTo(-w * 0.6f + stripeW * 1.65f + offset, h)
            lineTo(-w * 0.6f + stripeW * 0.8f + offset, h)
            close()
        }
        canvas.drawPath(p1, blkP)
        canvas.drawPath(p2, redP)
    }
}
