package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.MotionSlide
import com.example.data.VisualPresetTheme
import com.example.data.toBengaliDigits
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 4-Theme Premium Motion-Graphics Backdrop & Signature Card Engine (100% Offline Canvas):
 * (A) Modern SaaS Glassmorphism: off-white lavender dot-grid + glowing purple/pink orbs + dark indigo code card + lower-third glass pill
 * (B) Clean 2D Cartoon Explainer: cream/beige backdrop + dark subtitle bar + rotating green ring number badge + ChatGPT-style prompt box
 * (C) Dark Tech Gold: deep charcoal gradient + floating gold particles + top segmented gold progress bar + black glass #01/27 card
 * (D) Whiteboard Hand-Draw: pure white canvas + marker notebook frame + colorful rounded title banner
 */
object MotionThemeBackdropEngine {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()

    fun drawPresetBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        preset: VisualPresetTheme,
        slide: MotionSlide,
        totalSlides: Int,
        slideProgress: Float,
        t: Float,
        tf: Typeface
    ): Boolean {
        return when (preset) {
            VisualPresetTheme.LEGACY_AUTO -> false
            VisualPresetTheme.SAAS_GLASSMORPHISM -> {
                drawSaasGlassBackdrop(canvas, w, h, t)
                true
            }
            VisualPresetTheme.CARTOON_EXPLAINER_2D -> {
                drawCartoonExplainerBackdrop(canvas, w, h, slide, totalSlides, slideProgress, t, tf)
                true
            }
            VisualPresetTheme.DARK_TECH_GOLD -> {
                drawDarkTechGoldBackdrop(canvas, w, h, slide, totalSlides, slideProgress, t, tf)
                true
            }
            VisualPresetTheme.WHITEBOARD_HAND_DRAW -> {
                drawWhiteboardBackdrop(canvas, w, h, slide, slideProgress, t, tf)
                true
            }
            VisualPresetTheme.EDITORIAL_TERRACOTTA_DARK -> {
                EditorialTerracottaBackdropEngine.drawBackdrop(canvas, w, h, slide, totalSlides, slideProgress, t, tf)
                true
            }
        }
    }

    /** (A) Off-white/lavender #F8F7FC dot-grid + drifting purple #8B5CF6 & pink #EC4899 ambient orbs */
    private fun drawSaasGlassBackdrop(canvas: Canvas, w: Float, h: Float, t: Float) {
        paint.shader = LinearGradient(
            0f, 0f, w, h,
            intArrayOf(0xFFF8F7FC.toInt(), 0xFFF3F0FA.toInt(), 0xFFFDF2F8.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // Ambient drifting glowing orbs
        val orb1X = w * (0.20f + 0.08f * sin(t * 0.45f))
        val orb1Y = h * (0.22f + 0.06f * cos(t * 0.35f))
        val orb1R = min(w, h) * 0.48f
        paint.shader = RadialGradient(
            orb1X, orb1Y, orb1R,
            intArrayOf(0x558B5CF6, 0x228B5CF6, 0x008B5CF6),
            floatArrayOf(0f, 0.52f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawCircle(orb1X, orb1Y, orb1R, paint)

        val orb2X = w * (0.82f + 0.07f * cos(t * 0.40f))
        val orb2Y = h * (0.72f + 0.08f * sin(t * 0.32f))
        val orb2R = min(w, h) * 0.52f
        paint.shader = RadialGradient(
            orb2X, orb2Y, orb2R,
            intArrayOf(0x50EC4899, 0x1EEC4899, 0x00EC4899),
            floatArrayOf(0f, 0.50f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawCircle(orb2X, orb2Y, orb2R, paint)

        val orb3X = w * (0.55f + 0.10f * sin(t * 0.28f + 1.5f))
        val orb3Y = h * (0.14f + 0.05f * cos(t * 0.5f))
        val orb3R = min(w, h) * 0.34f
        paint.shader = RadialGradient(
            orb3X, orb3Y, orb3R,
            intArrayOf(0x2A38BDF8, 0x0038BDF8),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(orb3X, orb3Y, orb3R, paint)
        paint.shader = null

        // Subtle SaaS dot-grid canvas
        val step = (min(w, h) * 0.036f).coerceIn(20f, 36f)
        paint.color = 0x266B7280
        var y = step * 0.6f
        while (y < h) {
            var x = step * 0.6f
            while (x < w) {
                canvas.drawCircle(x, y, 1.8f, paint)
                x += step
            }
            y += step
        }
    }

    /** (B) Warm cream/beige #EFE6D5 + soft organic grid + rotating/pulsing green ring section badge */
    private fun drawCartoonExplainerBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        slide: MotionSlide,
        totalSlides: Int,
        slideProgress: Float,
        t: Float,
        tf: Typeface
    ) {
        paint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(0xFFF5EFE2.toInt(), 0xFFEFE6D5.toInt(), 0xFFE5D8BE.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // Subtle warm architectural dots & rounded vignette corners
        val step = (min(w, h) * 0.045f).coerceIn(26f, 44f)
        paint.color = 0x1A78350F
        var y = step * 0.5f
        while (y < h) {
            var x = step * 0.5f
            while (x < w) {
                canvas.drawCircle(x, y, 1.6f, paint)
                x += step
            }
            y += step
        }

        // Top-left rotating/pulsing green ring section number badge
        val badgeR = (min(w, h) * 0.042f).coerceIn(22f, 36f)
        val bx = w * 0.045f + badgeR
        val by = h * 0.042f + badgeR
        val pulse = 1f + sin(t * 3.8f) * 0.055f
        canvas.save()
        canvas.translate(bx, by)
        canvas.scale(pulse, pulse)

        // Rotating dashed green halo ring
        canvas.save()
        canvas.rotate(t * 38f)
        strokePaint.color = 0xAA10B981.toInt()
        strokePaint.strokeWidth = 3.2f
        val ringRect = RectF(-badgeR * 1.18f, -badgeR * 1.18f, badgeR * 1.18f, badgeR * 1.18f)
        for (i in 0 until 6) {
            canvas.drawArc(ringRect, i * 60f, 38f, false, strokePaint)
        }
        canvas.restore()

        paint.color = 0xFF10B981.toInt()
        canvas.drawCircle(0f, 0f, badgeR * 0.92f, paint)
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textSize = badgeR * 0.88f
        val numLabel = slide.sectionCounterLabel.ifBlank { toBengaliDigits(slide.index + 1) }.take(4)
        canvas.drawText(numLabel, 0f, paint.textSize * 0.34f, paint)
        canvas.restore()

        // Tiny progress pill top-right
        val total = totalSlides.coerceAtLeast(1)
        val pillTxt = "${slide.index + 1}/$total"
        paint.textSize = (min(w, h) * 0.022f).coerceIn(13f, 20f)
        val pw = paint.measureText(pillTxt) + 28f
        val ph = paint.textSize * 1.85f
        val pRect = RectF(w - w * 0.045f - pw, by - ph * 0.5f, w - w * 0.045f, by + ph * 0.5f)
        paint.color = 0xFF1F2937.toInt()
        canvas.drawRoundRect(pRect, ph * 0.5f, ph * 0.5f, paint)
        paint.color = 0xFF34D399.toInt()
        canvas.drawText(pillTxt, pRect.centerX(), pRect.centerY() + paint.textSize * 0.33f, paint)
    }

    /** (C) Deep charcoal gradient + softly drifting gold/cyan particles + top segmented golden progress bar */
    private fun drawDarkTechGoldBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        slide: MotionSlide,
        totalSlides: Int,
        slideProgress: Float,
        t: Float,
        tf: Typeface
    ) {
        paint.shader = LinearGradient(
            0f, 0f, w, h,
            intArrayOf(0xFF0A0C10.toInt(), 0xFF151923.toInt(), 0xFF090B10.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)

        // Subtle golden top radial spotlight
        paint.shader = RadialGradient(
            w * 0.5f, h * 0.12f, maxOf(w, h) * 0.65f,
            intArrayOf(0x2EF5B82E, 0x0BF5B82E, 0x00000000),
            floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // Floating golden tech particles
        for (i in 0 until 20) {
            val px = w * ((i * 0.173f + sin(t * 0.4f + i * 1.1f) * 0.03f) % 1f)
            val py = (h * (1f - ((i * 0.137f + t * 0.025f) % 1f)))
            val pr = 1.6f + (i % 3) * 1.2f
            val alpha = (70 + (sin(t * 2.2f + i) * 55f).toInt()).coerceIn(30, 170)
            paint.color = if (i % 4 == 0) Color.argb(alpha, 56, 189, 248) else Color.argb(alpha, 245, 184, 46)
            canvas.drawCircle(px, py, pr, paint)
        }

        // Top segmented golden progress bar
        val segCount = totalSlides.coerceIn(1, 16)
        val activeSeg = ((slide.index.toFloat() / totalSlides.coerceAtLeast(1)) * segCount).toInt().coerceIn(0, segCount - 1)
        val padX = w * 0.042f
        val barTop = h * 0.022f
        val barH = (min(w, h) * 0.0085f).coerceIn(5f, 9f)
        val gap = 6f
        val segW = (w - padX * 2f - gap * (segCount - 1)) / segCount
        for (i in 0 until segCount) {
            val left = padX + i * (segW + gap)
            rect.set(left, barTop, left + segW, barTop + barH)
            paint.color = 0x33FFFFFF
            canvas.drawRoundRect(rect, barH * 0.5f, barH * 0.5f, paint)
            if (i < activeSeg) {
                paint.color = 0xFFF5B82E.toInt()
                canvas.drawRoundRect(rect, barH * 0.5f, barH * 0.5f, paint)
            } else if (i == activeSeg) {
                rect.set(left, barTop, left + segW * slideProgress.coerceIn(0.08f, 1f), barTop + barH)
                paint.color = 0xFFFDE047.toInt()
                canvas.drawRoundRect(rect, barH * 0.5f, barH * 0.5f, paint)
            }
        }

        // Top-left gold pill counter (#01/27)
        val counterText = slide.sectionCounterLabel.ifBlank {
            "#%02d/%02d".format(slide.index + 1, totalSlides.coerceAtLeast(1))
        }
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textSize = (min(w, h) * 0.022f).coerceIn(13f, 20f)
        paint.textAlign = Paint.Align.CENTER
        val pw = paint.measureText(counterText) + 28f
        val ph = paint.textSize * 1.75f
        val cRect = RectF(padX, barTop + barH + 10f, padX + pw, barTop + barH + 10f + ph)
        paint.color = 0xCC111318.toInt()
        canvas.drawRoundRect(cRect, ph * 0.5f, ph * 0.5f, paint)
        strokePaint.color = 0xFFF5B82E.toInt()
        strokePaint.strokeWidth = 2f
        canvas.drawRoundRect(cRect, ph * 0.5f, ph * 0.5f, strokePaint)
        paint.color = 0xFFF5B82E.toInt()
        canvas.drawText(counterText, cRect.centerX(), cRect.centerY() + paint.textSize * 0.34f, paint)
    }

    /** (D) Infinite pure white canvas #FFFFFF + subtle notebook margin rule + colorful title pill banner */
    private fun drawWhiteboardBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        slide: MotionSlide,
        slideProgress: Float,
        t: Float,
        tf: Typeface
    ) {
        paint.color = Color.WHITE
        canvas.drawRect(0f, 0f, w, h, paint)

        // Very faint notebook horizontal guide lines
        strokePaint.color = 0x1694A3B8
        strokePaint.strokeWidth = 1.4f
        val lineGap = (h * 0.055f).coerceIn(32f, 56f)
        var y = lineGap
        while (y < h) {
            canvas.drawLine(w * 0.03f, y, w * 0.97f, y, strokePaint)
            y += lineGap
        }
        // Subtle red notebook margin
        strokePaint.color = 0x22EC4899
        strokePaint.strokeWidth = 2f
        canvas.drawLine(w * 0.06f, 0f, w * 0.06f, h, strokePaint)

        // Colorful rounded title pill banner drawn with progressive stroke
        val bannerTxt = slide.pillBadgeText.ifBlank { slide.motionText.ifBlank { "হোয়াইটবোর্ড লেসন" } }.take(26)
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textSize = (min(w, h) * 0.028f).coerceIn(16f, 28f)
        val bw = (paint.measureText(bannerTxt) + 56f).coerceAtMost(w * 0.72f)
        val bh = paint.textSize * 2.0f
        val bx = (w - bw) * 0.5f
        val by = h * 0.032f
        val bRect = RectF(bx, by, bx + bw, by + bh)
        val sketchPath = VectorStrokeAndHandDrawEngine.buildSketchRoundRectPath(bRect, bh * 0.45f, 1.8f, slide.index + 3)
        val fillCol = when (slide.index % 3) {
            0 -> 0xFF2563EB.toInt()
            1 -> 0xFFEC4899.toInt()
            else -> 0xFF059669.toInt()
        }
        VectorStrokeAndHandDrawEngine.drawProgressivePath(
            canvas = canvas,
            sourcePath = sketchPath,
            progress = (slideProgress / 0.25f).coerceIn(0f, 1f),
            strokeColor = 0xFF111827.toInt(),
            strokeWidth = 3.2f,
            fillColor = fillCol
        )
        if (slideProgress > 0.14f) {
            val ta = (((slideProgress - 0.14f) / 0.14f).coerceIn(0f, 1f) * 255).toInt()
            paint.color = Color.argb(ta, 255, 255, 255)
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(bannerTxt, bRect.centerX(), bRect.centerY() + paint.textSize * 0.34f, paint)
        }
    }

    /**
     * Signature (A) Dark Indigo #1E1B4B code / prompt window card with 3 colorful macOS dots
     * and progressive syntax-highlighted code lines animated line by line.
     */
    fun drawDarkIndigoCodeCard(
        canvas: Canvas,
        box: RectF,
        title: String,
        progress: Float,
        t: Float,
        tf: Typeface
    ) {
        val corner = min(box.height() * 0.12f, 22f)
        // Elevation shadow
        paint.color = 0x441E1B4B
        rect.set(box.left + 4f, box.top + 8f, box.right + 4f, box.bottom + 10f)
        canvas.drawRoundRect(rect, corner, corner, paint)

        // Window body (#1E1B4B)
        paint.shader = LinearGradient(
            box.left, box.top, box.right, box.bottom,
            intArrayOf(0xFF1E1B4B.toInt(), 0xFF0F172A.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(box, corner, corner, paint)
        paint.shader = null

        // Neon purple-pink border glow
        strokePaint.color = 0xCC8B5CF6.toInt()
        strokePaint.strokeWidth = 2.6f
        canvas.drawRoundRect(box, corner, corner, strokePaint)

        // Titlebar with 3 colorful macOS dots
        val barH = (box.height() * 0.22f).coerceIn(24f, 38f)
        val dotR = (barH * 0.20f).coerceIn(4f, 7f)
        val dotColors = intArrayOf(0xFFEF4444.toInt(), 0xFFF59E0B.toInt(), 0xFF10B981.toInt())
        dotColors.forEachIndexed { idx, col ->
            paint.color = col
            canvas.drawCircle(box.left + 18f + idx * (dotR * 3.1f), box.top + barH * 0.52f, dotR, paint)
        }
        paint.color = 0xFFC4B5FD.toInt()
        paint.typeface = tf
        paint.textSize = (barH * 0.44f).coerceIn(11f, 16f)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(title.take(24), box.right - 16f, box.top + barH * 0.64f, paint)

        // Divider
        strokePaint.color = 0x448B5CF6
        strokePaint.strokeWidth = 1.4f
        canvas.drawLine(box.left + 12f, box.top + barH, box.right - 12f, box.top + barH, strokePaint)

        // Animated colored code lines
        val codeAreaTop = box.top + barH + 14f
        val availH = (box.bottom - codeAreaTop - 12f).coerceAtLeast(30f)
        val lineCount = 5
        val lineGap = availH / lineCount
        val lineColors = intArrayOf(0xFFEC4899.toInt(), 0xFF38BDF8.toInt(), 0xFFA78BFA.toInt(), 0xFF34D399.toInt(), 0xFFFDE047.toInt())
        val widths = floatArrayOf(0.72f, 0.58f, 0.84f, 0.66f, 0.48f)
        for (i in 0 until lineCount) {
            val lp = ((progress - i * 0.12f) / 0.25f).coerceIn(0f, 1f)
            if (lp <= 0.01f) continue
            val ly = codeAreaTop + i * lineGap + lineGap * 0.35f
            val lw = (box.width() - 36f) * widths[i] * lp
            paint.color = lineColors[i]
            rect.set(box.left + 18f, ly - 5f, box.left + 18f + lw, ly + 5f)
            canvas.drawRoundRect(rect, 5f, 5f, paint)
            if (i == lineCount - 1 && ((t * 3f).toInt() % 2 == 0)) {
                paint.color = Color.WHITE
                canvas.drawRect(rect.right + 4f, ly - 7f, rect.right + 7f, ly + 7f, paint)
            }
        }
    }

    /**
     * Signature (A) Floating Lower-Third Translucent Glass Pill Badge (e.g., "2X EFFORT", "FORWARD THINKING")
     * with circular purple-pink gradient icon badge on the left.
     */
    fun drawGlassLowerThirdPill(
        canvas: Canvas,
        cx: Float,
        bottomY: Float,
        maxWidth: Float,
        label: String,
        progress: Float,
        tf: Typeface
    ) {
        if (label.isBlank()) return
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.26f).coerceIn(0f, 1f))
        val slideOffset = (1f - enter) * 44f
        val text = label.trim().take(28)

        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textSize = (maxWidth * 0.042f).coerceIn(14f, 22f)
        val tw = paint.measureText(text)
        val ph = (paint.textSize * 2.25f).coerceIn(36f, 54f)
        val iconR = ph * 0.36f
        val pw = (tw + iconR * 2f + 46f).coerceAtMost(maxWidth)
        val pRect = RectF(cx - pw * 0.5f, bottomY - ph + slideOffset, cx + pw * 0.5f, bottomY + slideOffset)

        // Frosted glass white/translucent pill
        paint.color = 0x268B5CF6
        rect.set(pRect.left, pRect.top + 5f, pRect.right, pRect.bottom + 6f)
        canvas.drawRoundRect(rect, ph * 0.5f, ph * 0.5f, paint)

        paint.color = 0xEAFFFFFF.toInt()
        canvas.drawRoundRect(pRect, ph * 0.5f, ph * 0.5f, paint)
        strokePaint.shader = LinearGradient(
            pRect.left, pRect.top, pRect.right, pRect.bottom,
            intArrayOf(0xFF8B5CF6.toInt(), 0xFFEC4899.toInt()),
            null, Shader.TileMode.CLAMP
        )
        strokePaint.strokeWidth = 2.6f
        canvas.drawRoundRect(pRect, ph * 0.5f, ph * 0.5f, strokePaint)
        strokePaint.shader = null

        // Left circular gradient icon badge
        val icx = pRect.left + iconR + 10f
        val icy = pRect.centerY()
        paint.shader = LinearGradient(
            icx - iconR, icy - iconR, icx + iconR, icy + iconR,
            intArrayOf(0xFF8B5CF6.toInt(), 0xFFEC4899.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(icx, icy, iconR, paint)
        paint.shader = null
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = iconR * 1.15f
        canvas.drawText("★", icx, icy + paint.textSize * 0.34f, paint)

        // Crisp dark charcoal label (#111827)
        paint.color = 0xFF111827.toInt()
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = (maxWidth * 0.042f).coerceIn(14f, 22f)
        canvas.drawText(text, icx + iconR + 12f, pRect.centerY() + paint.textSize * 0.34f, paint)
    }
}
