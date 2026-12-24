package com.example.graphics

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.OverlayAnchorPosition
import com.example.data.PromoShowcaseSpec
import com.example.data.PromoTrustBadge
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Section 12 (ঘ): Commercial Ad Design Overlays, Badges, Countdown Timer,
 * Highlight Pointer Arrow & Circle, Payment Logos, Sliding Feature Cards,
 * and Custom Uploaded Brand Logo renderer.
 */
object AdOverlaysAndBadgesRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private val rect = RectF()
    private val srcRect = Rect()

    fun drawStarburstOfferBadge(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        fillHex: Int,
        labelBn: String,
        tf: Typeface,
        t: Float
    ) {
        val pulse = 1f + sin(t * 5.2f) * 0.06f
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(pulse, pulse)
        canvas.rotate(sin(t * 2.5f) * 5.5f)

        path.reset()
        val inner = radius * 0.78f
        val points = 12
        val total = points * 2
        for (i in 0 until total) {
            val ang = (i * 2.0 * PI / total) - PI / 2.0
            val rad = if (i % 2 == 0) radius else inner
            val x = (cos(ang) * rad).toFloat()
            val y = (sin(ang) * rad).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        p.color = fillHex
        canvas.drawPath(path, p)
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (radius * 0.07f).coerceAtLeast(2f)
        canvas.drawPath(path, sp)

        p.typeface = tf
        p.isFakeBoldText = true
        p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER
        p.textSize = (radius * 0.34f).coerceIn(9f, 15f)
        canvas.drawText(labelBn, 0f, p.textSize * 0.34f, p)
        canvas.restore()
    }

    fun drawTrustBadgesStrip(
        canvas: Canvas,
        left: Float,
        top: Float,
        maxWidth: Float,
        badges: Set<PromoTrustBadge>,
        tf: Typeface
    ) {
        if (badges.isEmpty()) return
        p.typeface = tf
        p.isFakeBoldText = true
        p.textSize = 11f
        p.textAlign = Paint.Align.LEFT

        var x = left
        val pillH = 22f
        val gap = 6f
        badges.take(3).forEach { badge ->
            val tw = p.measureText(badge.labelBn) + 16f
            if (x + tw > left + maxWidth && x > left) return
            rect.set(x, top, x + tw, top + pillH)
            p.color = badge.badgeHex
            canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, p)
            sp.color = 0xAAFFFFFF.toInt()
            sp.strokeWidth = 1.2f
            canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, sp)
            p.color = Color.WHITE
            canvas.drawText(badge.labelBn, x + 8f, top + pillH * 0.68f, p)
            x += tw + gap
        }
    }

    fun drawHighlightArrowAndCircle(
        canvas: Canvas,
        targetX: Float,
        targetY: Float,
        radius: Float,
        t: Float
    ) {
        // Pulsing highlight circle
        val pulse = 1f + sin(t * 5.0f) * 0.08f
        sp.color = 0xCCFACC15.toInt()
        sp.strokeWidth = (radius * 0.06f).coerceIn(2.2f, 4.5f)
        canvas.drawCircle(targetX, targetY, radius * pulse, sp)

        // Animated bouncing pointer arrow from top-left toward product highlight
        val bounce = sin(t * 6.0f) * (radius * 0.14f)
        val ax = targetX - radius * 1.15f + bounce
        val ay = targetY - radius * 0.85f + bounce * 0.6f
        sp.color = 0xFFEF4444.toInt()
        sp.strokeWidth = (radius * 0.08f).coerceIn(3f, 6f)
        canvas.drawLine(ax - radius * 0.45f, ay - radius * 0.25f, ax, ay, sp)
        // Arrowhead
        path.reset()
        path.moveTo(ax + 6f, ay + 4f)
        path.lineTo(ax - 12f, ay + 8f)
        path.lineTo(ax - 4f, ay - 10f)
        path.close()
        p.color = 0xFFEF4444.toInt()
        canvas.drawPath(path, p)
    }

    fun drawSparklesRing(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        baseRadius: Float,
        t: Float,
        count: Int = 6
    ) {
        for (i in 0 until count) {
            val ang = t * 1.3f + i * (2.0 * PI / count).toFloat()
            val rad = baseRadius * (0.94f + 0.12f * sin(t * 3.5f + i))
            val sx = cx + cos(ang) * rad
            val sy = cy + sin(ang) * rad * 0.66f
            val r = (baseRadius * (0.06f + 0.035f * sin(t * 5f + i * 2f))).coerceAtLeast(3f)
            drawSparkleStar(canvas, sx, sy, r, if (i % 2 == 0) 0xFFFDE047.toInt() else Color.WHITE)
        }
    }

    fun drawSparkleStar(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        path.reset()
        path.moveTo(cx, cy - r * 1.4f)
        path.lineTo(cx + r * 0.35f, cy - r * 0.35f)
        path.lineTo(cx + r * 1.4f, cy)
        path.lineTo(cx + r * 0.35f, cy + r * 0.35f)
        path.lineTo(cx, cy + r * 1.4f)
        path.lineTo(cx - r * 0.35f, cy + r * 0.35f)
        path.lineTo(cx - r * 1.4f, cy)
        path.lineTo(cx - r * 0.35f, cy - r * 0.35f)
        path.close()
        p.color = color
        canvas.drawPath(path, p)
    }

    fun drawSlidingFeatureCards(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        features: List<String>,
        accentHex: Int,
        tf: Typeface,
        progress: Float
    ) {
        val rowH = 30f
        val gap = 7f
        p.typeface = tf
        p.isFakeBoldText = true
        p.textSize = 12f
        p.textAlign = Paint.Align.LEFT

        features.take(4).forEachIndexed { idx, text ->
            val startP = (idx * 0.14f).coerceAtMost(0.6f)
            val enter = ((progress - startP) / 0.22f).coerceIn(0f, 1f)
            val slideX = (1f - enter) * (width * 0.65f)
            val alpha = (enter * 255).toInt().coerceIn(70, 255)
            val rowTop = top + idx * (rowH + gap)
            rect.set(left + slideX, rowTop, left + width + slideX, rowTop + rowH)

            p.color = Color.argb((alpha * 0.90f).toInt(), 15, 23, 42)
            canvas.drawRoundRect(rect, 10f, 10f, p)
            sp.color = Color.argb(alpha, Color.red(accentHex), Color.green(accentHex), Color.blue(accentHex))
            sp.strokeWidth = 1.6f
            canvas.drawRoundRect(rect, 10f, 10f, sp)

            // Green check badge
            p.color = Color.argb(alpha, 16, 185, 129)
            canvas.drawCircle(rect.left + 15f, rect.centerY(), 8.5f, p)
            p.color = Color.argb(alpha, 255, 255, 255)
            p.textAlign = Paint.Align.CENTER
            canvas.drawText("✓", rect.left + 15f, rect.centerY() + 4f, p)

            p.textAlign = Paint.Align.LEFT
            canvas.drawText(text, rect.left + 30f, rect.centerY() + 4.5f, p)
        }
    }

    fun drawLiveCountdownPill(
        canvas: Canvas,
        cx: Float,
        top: Float,
        tf: Typeface,
        t: Float
    ) {
        val totalSec = (3 * 3600 - (t.toInt() % (3 * 3600))).coerceAtLeast(0)
        val hh = totalSec / 3600
        val mm = (totalSec % 3600) / 60
        val ss = totalSec % 60
        val label = String.format("অফার শেষ: %02d:%02d:%02d", hh, mm, ss)

        p.typeface = tf
        p.isFakeBoldText = true
        p.textSize = 11f
        val tw = p.measureText(label) + 18f
        val th = 22f
        rect.set(cx - tw * 0.5f, top, cx + tw * 0.5f, top + th)
        p.color = 0xEEB91C1C.toInt()
        canvas.drawRoundRect(rect, th * 0.5f, th * 0.5f, p)
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = 1.4f
        canvas.drawRoundRect(rect, th * 0.5f, th * 0.5f, sp)
        p.color = 0xFFFDE047.toInt()
        p.textAlign = Paint.Align.CENTER
        canvas.drawText(label, cx, rect.centerY() + 4f, p)
    }

    fun drawPaymentLogosRow(canvas: Canvas, left: Float, top: Float, tf: Typeface) {
        val brands = listOf(
            "bKash" to 0xFFE2136E.toInt(),
            "Nagad" to 0xFFF26522.toInt(),
            "Rocket" to 0xFF8C3494.toInt(),
            "COD" to 0xFF0284C7.toInt()
        )
        p.typeface = tf
        p.isFakeBoldText = true
        p.textSize = 9.5f
        p.textAlign = Paint.Align.CENTER
        var x = left
        val h = 19f
        brands.forEach { (label, hex) ->
            val w = p.measureText(label) + 12f
            rect.set(x, top, x + w, top + h)
            p.color = hex
            canvas.drawRoundRect(rect, 6f, 6f, p)
            p.color = Color.WHITE
            canvas.drawText(label, rect.centerX(), rect.centerY() + 3.2f, p)
            x += w + 5f
        }
    }

    fun drawPriceAndCtaCard(
        canvas: Canvas,
        cardRect: RectF,
        spec: PromoShowcaseSpec,
        tf: Typeface,
        progress: Float,
        t: Float
    ) {
        p.color = 0xEB0F172A.toInt()
        canvas.drawRoundRect(cardRect, 16f, 16f, p)
        sp.color = spec.offerType.badgeHex
        sp.strokeWidth = 2.2f
        canvas.drawRoundRect(cardRect, 16f, 16f, sp)

        // Title
        p.typeface = tf
        p.isFakeBoldText = true
        p.color = 0xFFF8FAFC.toInt()
        p.textAlign = Paint.Align.LEFT
        p.textSize = (cardRect.height() * 0.22f).coerceIn(11f, 16f)
        canvas.drawText(spec.titleBn, cardRect.left + 12f, cardRect.top + p.textSize + 6f, p)

        // Old price (strikethrough) -> New price (glowing emerald) — only when actually provided!
        val priceY = cardRect.top + cardRect.height() * 0.64f
        var priceX = cardRect.left + 12f
        if (spec.oldPriceBn.isNotBlank()) {
            p.textSize = (cardRect.height() * 0.22f).coerceIn(11f, 15f)
            p.color = 0xFFF87171.toInt()
            val oldW = p.measureText(spec.oldPriceBn)
            canvas.drawText(spec.oldPriceBn, priceX, priceY, p)
            sp.color = 0xFFEF4444.toInt()
            sp.strokeWidth = 2.2f
            canvas.drawLine(priceX - 2f, priceY - p.textSize * 0.30f, priceX + 2f + oldW, priceY - p.textSize * 0.30f, sp)
            priceX += oldW + 8f
        }

        if (spec.newPriceBn.isNotBlank()) {
            p.color = 0xFF4ADE80.toInt()
            p.textSize = (cardRect.height() * 0.30f).coerceIn(14f, 21f)
            canvas.drawText(spec.newPriceBn, priceX, priceY + 2f, p)
        } else {
            p.color = 0xFFFACC15.toInt()
            p.textSize = (cardRect.height() * 0.23f).coerceIn(12f, 16f)
            canvas.drawText(spec.badgeTextBn, priceX, priceY + 1f, p)
        }

        // Pulsing CTA button
        val btnW = (cardRect.width() * 0.35f).coerceIn(72f, 120f)
        val btnH = (cardRect.height() * 0.42f).coerceIn(26f, 36f)
        val btnScale = 1f + sin(t * 4.5f) * 0.035f
        val btnCx = cardRect.right - btnW * 0.5f - 10f
        val btnCy = cardRect.centerY() - 2f
        canvas.save()
        canvas.scale(btnScale, btnScale, btnCx, btnCy)
        val bRect = RectF(btnCx - btnW * 0.5f, btnCy - btnH * 0.5f, btnCx + btnW * 0.5f, btnCy + btnH * 0.5f)
        p.shader = LinearGradient(
            bRect.left, bRect.top, bRect.right, bRect.bottom,
            intArrayOf(0xFFF59E0B.toInt(), 0xFFEA580C.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(bRect, btnH * 0.5f, btnH * 0.5f, p)
        p.shader = null
        p.color = 0xFF0F172A.toInt()
        p.textAlign = Paint.Align.CENTER
        p.textSize = (btnH * 0.38f).coerceIn(9.5f, 13.5f)
        canvas.drawText("অর্ডার করুন", btnCx, btnCy + p.textSize * 0.35f, p)
        canvas.restore()

        // Progress urgency bar
        val barH = 4f
        val barLeft = cardRect.left + 12f
        val barW = (cardRect.width() - 24f).coerceAtLeast(24f)
        val barTop = cardRect.bottom - 8f
        p.color = 0x44FFFFFF
        canvas.drawRoundRect(RectF(barLeft, barTop, barLeft + barW, barTop + barH), 3f, 3f, p)
        val frac = (1f - progress * 0.55f).coerceIn(0.28f, 0.96f)
        p.color = 0xFFFACC15.toInt()
        canvas.drawRoundRect(RectF(barLeft, barTop, barLeft + barW * frac, barTop + barH), 3f, 3f, p)
    }

    fun drawCustomLogoOverlay(
        canvas: Canvas,
        zone: RectF,
        logoBitmap: Bitmap,
        anchor: OverlayAnchorPosition
    ) {
        if (logoBitmap.isRecycled) return
        val maxDim = (min(zone.width(), zone.height()) * 0.22f).coerceIn(32f, 76f)
        val aspect = logoBitmap.width.toFloat() / logoBitmap.height.coerceAtLeast(1).toFloat()
        val drawW = if (aspect >= 1f) maxDim else maxDim * aspect
        val drawH = if (aspect >= 1f) maxDim / aspect else maxDim
        val pad = 10f
        val left = when (anchor) {
            OverlayAnchorPosition.TOP_LEFT, OverlayAnchorPosition.BOTTOM_LEFT -> zone.left + pad
            OverlayAnchorPosition.TOP_RIGHT, OverlayAnchorPosition.BOTTOM_RIGHT -> zone.right - drawW - pad
            OverlayAnchorPosition.CENTER -> zone.centerX() - drawW * 0.5f
        }
        val top = when (anchor) {
            OverlayAnchorPosition.TOP_LEFT, OverlayAnchorPosition.TOP_RIGHT -> zone.top + pad
            OverlayAnchorPosition.BOTTOM_LEFT, OverlayAnchorPosition.BOTTOM_RIGHT -> zone.bottom - drawH - pad
            OverlayAnchorPosition.CENTER -> zone.centerY() - drawH * 0.5f
        }
        rect.set(left - 4f, top - 4f, left + drawW + 4f, top + drawH + 4f)
        p.color = 0xCCF8FAFC.toInt()
        canvas.drawRoundRect(rect, 10f, 10f, p)
        srcRect.set(0, 0, logoBitmap.width, logoBitmap.height)
        rect.set(left, top, left + drawW, top + drawH)
        canvas.drawBitmap(logoBitmap, srcRect, rect, p)
    }
}
