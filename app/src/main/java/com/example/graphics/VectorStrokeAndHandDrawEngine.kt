package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Offline SVG-equivalent PathMeasure stroke-dasharray / stroke-dashoffset engine.
 * - Line-by-line progressive stroke draw-in followed by smooth fill fade-in.
 * - Whiteboard Hand-Draw: animated marker pen hand following the active path tip,
 *   two-finger slide-in hand positioning cards/objects, and eraser hand wipe.
 */
object VectorStrokeAndHandDrawEngine {

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val pathMeasure = PathMeasure()
    private val partialPath = Path()
    private val pos = FloatArray(2)
    private val tan = FloatArray(2)

    /**
     * Draws [sourcePath] progressively (0..0.72 draws outline stroke like SVG stroke-dashoffset,
     * 0.55..1.0 fades in interior fill). Returns the active drawing pen tip (x, y) or null if finished.
     */
    fun drawProgressivePath(
        canvas: Canvas,
        sourcePath: Path,
        progress: Float,
        strokeColor: Int,
        strokeWidth: Float,
        fillColor: Int = Color.TRANSPARENT,
        strokeEndFrac: Float = 0.72f,
        fillStartFrac: Float = 0.52f
    ): Pair<Float, Float>? {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0.001f) return null

        // Fill fade-in after outline is mostly drawn
        if (fillColor != Color.TRANSPARENT && p >= fillStartFrac) {
            val fillT = ((p - fillStartFrac) / (1f - fillStartFrac).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            val easedFill = fillT * fillT * (3f - 2f * fillT)
            val baseA = Color.alpha(fillColor)
            fillPaint.color = Color.argb(
                (baseA * easedFill).toInt().coerceIn(0, 255),
                Color.red(fillColor),
                Color.green(fillColor),
                Color.blue(fillColor)
            )
            canvas.drawPath(sourcePath, fillPaint)
        }

        // Progressive line-by-line stroke draw across all contours
        val drawFrac = (p / strokeEndFrac.coerceAtLeast(0.05f)).coerceIn(0f, 1f)
        val totalLength = measureTotalLength(sourcePath)
        if (totalLength <= 0.5f) return null
        val targetLen = totalLength * drawFrac

        strokePaint.color = strokeColor
        strokePaint.strokeWidth = strokeWidth

        var remaining = targetLen
        var tip: Pair<Float, Float>? = null
        pathMeasure.setPath(sourcePath, false)
        do {
            val len = pathMeasure.length
            if (len > 0.1f && remaining > 0f) {
                val seg = min(len, remaining)
                partialPath.reset()
                pathMeasure.getSegment(0f, seg, partialPath, true)
                canvas.drawPath(partialPath, strokePaint)
                if (seg < len && drawFrac < 0.995f) {
                    if (pathMeasure.getPosTan(seg, pos, tan)) {
                        tip = pos[0] to pos[1]
                    }
                    break
                }
                remaining -= len
            }
        } while (pathMeasure.nextContour() && remaining > 0f)

        return tip
    }

    private fun measureTotalLength(path: Path): Float {
        var total = 0f
        pathMeasure.setPath(path, false)
        do {
            total += pathMeasure.length
        } while (pathMeasure.nextContour())
        return total
    }

    /** Builds a hand-sketched rounded box path with slight organic marker wobble. */
    fun buildSketchRoundRectPath(rect: RectF, radius: Float, wobble: Float = 2.4f, seed: Int = 1): Path {
        val p = Path()
        val r = radius.coerceAtMost(min(rect.width(), rect.height()) * 0.45f)
        val l = rect.left
        val t = rect.top
        val ri = rect.right
        val b = rect.bottom
        val w1 = sin(seed * 1.7f) * wobble
        val w2 = cos(seed * 2.3f) * wobble
        p.moveTo(l + r, t + w1 * 0.4f)
        p.quadTo(rect.centerX(), t - w2, ri - r, t + w2 * 0.5f)
        p.quadTo(ri + w1 * 0.5f, t - w1 * 0.3f, ri + w1 * 0.3f, t + r)
        p.quadTo(ri - w2, rect.centerY(), ri - w1 * 0.4f, b - r)
        p.quadTo(ri + w2 * 0.4f, b + w1 * 0.3f, ri - r, b + w2 * 0.5f)
        p.quadTo(rect.centerX(), b - w1, l + r, b - w2 * 0.4f)
        p.quadTo(l - w1 * 0.3f, b + w2 * 0.4f, l - w2 * 0.3f, b - r)
        p.quadTo(l + w1, rect.centerY(), l + w2 * 0.3f, t + r)
        p.quadTo(l - w2 * 0.3f, t - w1 * 0.2f, l + r, t + w1 * 0.4f)
        p.close()
        return p
    }

    /** Builds a playful hand-drawn thought cloud path surrounding [rect]. */
    fun buildThoughtCloudPath(rect: RectF): Path {
        val p = Path()
        val cx = rect.centerX()
        val cy = rect.centerY()
        val rx = rect.width() * 0.48f
        val ry = rect.height() * 0.44f
        val lobes = 10
        for (i in 0 until lobes) {
            val a0 = (i.toDouble() / lobes) * Math.PI * 2.0
            val aMid = ((i + 0.5) / lobes) * Math.PI * 2.0
            val a1 = ((i + 1.0) / lobes) * Math.PI * 2.0
            val x0 = cx + (cos(a0) * rx).toFloat()
            val y0 = cy + (sin(a0) * ry).toFloat()
            val xm = cx + (cos(aMid) * rx * 1.18f).toFloat()
            val ym = cy + (sin(aMid) * ry * 1.24f).toFloat()
            val x1 = cx + (cos(a1) * rx).toFloat()
            val y1 = cy + (sin(a1) * ry).toFloat()
            if (i == 0) p.moveTo(x0, y0)
            p.quadTo(xm, ym, x1, y1)
        }
        p.close()
        return p
    }

    /** Builds a marker-drawn speech bubble path with bottom-left or bottom-right pointer tail. */
    fun buildSpeechBubblePath(rect: RectF, radius: Float, tailLeft: Boolean): Path {
        val p = Path()
        val r = radius.coerceAtMost(min(rect.width(), rect.height()) * 0.32f)
        val tailH = min(rect.height() * 0.16f, 22f)
        val bodyBottom = rect.bottom - tailH * 0.65f
        p.moveTo(rect.left + r, rect.top)
        p.lineTo(rect.right - r, rect.top)
        p.quadTo(rect.right, rect.top, rect.right, rect.top + r)
        p.lineTo(rect.right, bodyBottom - r)
        p.quadTo(rect.right, bodyBottom, rect.right - r, bodyBottom)
        if (!tailLeft) {
            p.lineTo(rect.right - r - 28f, bodyBottom)
            p.lineTo(rect.right - r - 4f, rect.bottom + 4f)
            p.lineTo(rect.right - r - 52f, bodyBottom)
        }
        p.lineTo(rect.left + r + if (tailLeft) 48f else 0f, bodyBottom)
        if (tailLeft) {
            p.lineTo(rect.left + r + 8f, rect.bottom + 4f)
            p.lineTo(rect.left + r + 24f, bodyBottom)
        }
        p.lineTo(rect.left + r, bodyBottom)
        p.quadTo(rect.left, bodyBottom, rect.left, bodyBottom - r)
        p.lineTo(rect.left, rect.top + r)
        p.quadTo(rect.left, rect.top, rect.left + r, rect.top)
        p.close()
        return p
    }

    /** Builds a hand-drawn circle callout path slightly overshot like a human marker loop. */
    fun buildMarkerCirclePath(rect: RectF, pad: Float = 8f): Path {
        val p = Path()
        val cx = rect.centerX()
        val cy = rect.centerY()
        val rx = rect.width() * 0.5f + pad
        val ry = rect.height() * 0.5f + pad
        val steps = 36
        for (i in 0..steps) {
            val frac = i.toFloat() / steps
            val angle = frac * Math.PI * 2.12 - Math.PI * 0.65 // natural overshoot loop
            val jitter = 1f + sin(i * 1.4f) * 0.025f + (if (i > 30) 0.045f else 0f)
            val x = cx + (cos(angle) * rx * jitter).toFloat()
            val y = cy + (sin(angle) * ry * jitter).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        return p
    }

    /** Builds an animated thin-stroke vector icon path (bulb, rocket, chart, shield, check). */
    fun buildVectorIconPath(kind: Int, cx: Float, cy: Float, r: Float): Path {
        val p = Path()
        when (kind % 5) {
            0 -> { // Lightbulb outline
                p.addArc(RectF(cx - r * 0.62f, cy - r * 0.85f, cx + r * 0.62f, cy + r * 0.35f), 130f, 280f)
                p.lineTo(cx + r * 0.28f, cy + r * 0.52f)
                p.lineTo(cx - r * 0.28f, cy + r * 0.52f)
                p.close()
                p.moveTo(cx - r * 0.25f, cy + r * 0.72f)
                p.lineTo(cx + r * 0.25f, cy + r * 0.72f)
                p.moveTo(cx - r * 0.16f, cy + r * 0.90f)
                p.lineTo(cx + r * 0.16f, cy + r * 0.90f)
            }
            1 -> { // Growth chart
                p.moveTo(cx - r * 0.75f, cy + r * 0.65f)
                p.lineTo(cx - r * 0.75f, cy - r * 0.65f)
                p.moveTo(cx - r * 0.75f, cy + r * 0.65f)
                p.lineTo(cx + r * 0.78f, cy + r * 0.65f)
                p.moveTo(cx - r * 0.55f, cy + r * 0.35f)
                p.lineTo(cx - r * 0.10f, cy - r * 0.08f)
                p.lineTo(cx + r * 0.18f, cy + r * 0.14f)
                p.lineTo(cx + r * 0.66f, cy - r * 0.52f)
                p.moveTo(cx + r * 0.36f, cy - r * 0.52f)
                p.lineTo(cx + r * 0.66f, cy - r * 0.52f)
                p.lineTo(cx + r * 0.66f, cy - r * 0.22f)
            }
            2 -> { // Shield
                p.moveTo(cx, cy - r * 0.80f)
                p.lineTo(cx + r * 0.68f, cy - r * 0.45f)
                p.quadTo(cx + r * 0.62f, cy + r * 0.42f, cx, cy + r * 0.82f)
                p.quadTo(cx - r * 0.62f, cy + r * 0.42f, cx - r * 0.68f, cy - r * 0.45f)
                p.close()
                p.moveTo(cx - r * 0.28f, cy)
                p.lineTo(cx - r * 0.06f, cy + r * 0.22f)
                p.lineTo(cx + r * 0.32f, cy - r * 0.20f)
            }
            3 -> { // Target / Spark Star
                p.addCircle(cx, cy, r * 0.74f, Path.Direction.CW)
                p.addCircle(cx, cy, r * 0.36f, Path.Direction.CW)
                p.moveTo(cx, cy - r * 0.92f)
                p.lineTo(cx, cy + r * 0.92f)
                p.moveTo(cx - r * 0.92f, cy)
                p.lineTo(cx + r * 0.92f, cy)
            }
            else -> { // Gear / Flowchart Diamond
                p.moveTo(cx, cy - r * 0.78f)
                p.lineTo(cx + r * 0.78f, cy)
                p.lineTo(cx, cy + r * 0.78f)
                p.lineTo(cx - r * 0.78f, cy)
                p.close()
                p.addCircle(cx, cy, r * 0.24f, Path.Direction.CW)
            }
        }
        return p
    }

    /**
     * Draws an illustrated Whiteboard Marker Hand positioned so the marker nib lands exactly at (tipX, tipY).
     */
    fun drawMarkerDrawingHand(
        canvas: Canvas,
        tipX: Float,
        tipY: Float,
        scale: Float = 1f,
        markerColor: Int = 0xFF2563EB.toInt()
    ) {
        canvas.save()
        canvas.translate(tipX, tipY)
        canvas.scale(scale, scale)
        canvas.rotate(-28f)

        // Soft hand shadow
        fillPaint.color = 0x26000000
        canvas.drawOval(RectF(8f, 8f, 88f, 44f), fillPaint)

        // Marker nib
        fillPaint.color = markerColor
        val nib = Path().apply {
            moveTo(0f, 0f)
            lineTo(14f, -6f)
            lineTo(14f, 6f)
            close()
        }
        canvas.drawPath(nib, fillPaint)

        // Marker barrel
        fillPaint.shader = LinearGradient(
            14f, -9f, 14f, 9f,
            intArrayOf(0xFF1F2937.toInt(), 0xFF4B5563.toInt(), 0xFF111827.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(12f, -9f, 76f, 9f), 5f, 5f, fillPaint)
        fillPaint.shader = null
        // Color band
        fillPaint.color = markerColor
        canvas.drawRect(RectF(26f, -9f, 38f, 9f), fillPaint)

        // Cartoon fingers gripping marker
        fillPaint.color = 0xFFF3C39E.toInt()
        strokePaint.color = 0xFF8C5A3C.toInt()
        strokePaint.strokeWidth = 2.2f
        val palm = RectF(28f, -14f, 84f, 32f)
        canvas.drawRoundRect(palm, 18f, 18f, fillPaint)
        canvas.drawRoundRect(palm, 18f, 18f, strokePaint)

        // Thumb over marker
        val thumb = RectF(20f, -16f, 48f, -1f)
        canvas.drawRoundRect(thumb, 8f, 8f, fillPaint)
        canvas.drawRoundRect(thumb, 8f, 8f, strokePaint)

        // Cuff sleeve
        fillPaint.color = 0xFF1E293B.toInt()
        canvas.drawRoundRect(RectF(72f, -12f, 118f, 34f), 8f, 8f, fillPaint)
        fillPaint.color = 0xFF38BDF8.toInt()
        canvas.drawRect(RectF(72f, -12f, 79f, 34f), fillPaint)

        canvas.restore()
    }

    /**
     * Draws a Two-Finger Slide-In Hand gently dragging a card into place.
     */
    fun drawSlideInHand(canvas: Canvas, gripX: Float, gripY: Float, scale: Float = 1f) {
        canvas.save()
        canvas.translate(gripX, gripY)
        canvas.scale(scale, scale)

        fillPaint.color = 0x22000000
        canvas.drawOval(RectF(-18f, 6f, 54f, 44f), fillPaint)

        fillPaint.color = 0xFFF3C39E.toInt()
        strokePaint.color = 0xFF8C5A3C.toInt()
        strokePaint.strokeWidth = 2.2f

        // Two pinching fingers
        val f1 = RectF(-10f, -10f, 18f, 6f)
        val f2 = RectF(-6f, 6f, 22f, 22f)
        canvas.drawRoundRect(f1, 7f, 7f, fillPaint)
        canvas.drawRoundRect(f1, 7f, 7f, strokePaint)
        canvas.drawRoundRect(f2, 7f, 7f, fillPaint)
        canvas.drawRoundRect(f2, 7f, 7f, strokePaint)

        // Palm + wrist
        val palm = RectF(10f, -12f, 58f, 30f)
        canvas.drawRoundRect(palm, 16f, 16f, fillPaint)
        canvas.drawRoundRect(palm, 16f, 16f, strokePaint)
        fillPaint.color = 0xFF2563EB.toInt()
        canvas.drawRoundRect(RectF(48f, -10f, 88f, 28f), 8f, 8f, fillPaint)

        canvas.restore()
    }

    /**
     * Whiteboard Eraser Hand Wipe: wipes clean a horizontal region from left to right over [rect],
     * simulating erasing old text before writing new text.
     */
    fun drawEraserHandWipe(
        canvas: Canvas,
        rect: RectF,
        wipeProgress: Float,
        canvasBgColor: Int = Color.WHITE
    ) {
        val p = wipeProgress.coerceIn(0f, 1f)
        if (p <= 0.01f || p >= 0.99f) return
        val wipeX = rect.left + rect.width() * p
        val waveY = rect.centerY() + sin(p * Math.PI * 6.0).toFloat() * (rect.height() * 0.22f)

        // Clean white erased trail
        fillPaint.color = canvasBgColor
        canvas.drawRect(rect.left - 4f, rect.top - 4f, wipeX, rect.bottom + 4f, fillPaint)

        // Eraser block + subtle chalk crumbs
        canvas.save()
        canvas.translate(wipeX, waveY)
        canvas.rotate(-10f)
        fillPaint.color = 0x22000000
        canvas.drawRoundRect(RectF(-20f, -24f, 26f, 30f), 8f, 8f, fillPaint)
        fillPaint.color = 0xFFEC4899.toInt()
        strokePaint.color = 0xFF9D174D.toInt()
        strokePaint.strokeWidth = 2f
        val eraser = RectF(-22f, -26f, 22f, 24f)
        canvas.drawRoundRect(eraser, 8f, 8f, fillPaint)
        canvas.drawRoundRect(eraser, 8f, 8f, strokePaint)
        fillPaint.color = 0xFF1F2937.toInt()
        canvas.drawRect(RectF(-22f, 6f, 22f, 24f), fillPaint)

        // Small gripping hand
        fillPaint.color = 0xFFF3C39E.toInt()
        strokePaint.color = 0xFF8C5A3C.toInt()
        val hand = RectF(6f, -18f, 52f, 26f)
        canvas.drawRoundRect(hand, 16f, 16f, fillPaint)
        canvas.drawRoundRect(hand, 16f, 16f, strokePaint)
        canvas.restore()

        // Floating dust specks
        fillPaint.color = 0x6694A3B8
        for (i in 0..4) {
            val dx = wipeX - 18f - i * 9f
            val dy = waveY + sin(p * 18f + i * 2.1f) * 16f
            canvas.drawCircle(dx, dy, 2.5f + (i % 2) * 1.4f, fillPaint)
        }
    }
}
