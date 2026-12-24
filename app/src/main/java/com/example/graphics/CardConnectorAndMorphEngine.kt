package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.CardMorphMode
import com.example.data.ConnectorDiagramMode
import com.example.data.MotionSlide
import com.example.data.VisualPresetTheme
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Animated Diagram Connector Lines, Arrows, Loop-Back Glowing Dots, Card Morphs,
 * Camera Pan/Zoom, Circular Host Portrait Morph & Diagonal Wipe Engine (100% Offline Canvas).
 */
object CardConnectorAndMorphEngine {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val pathMeasure = PathMeasure()
    private val pos = FloatArray(2)
    private val tan = FloatArray(2)

    /**
     * Draws animated connector lines, curved arrows, loop-back glowing dots, horizontal timeline,
     * or callout markers connecting [cardRects] (2–4 boxes).
     */
    fun drawConnectors(
        canvas: Canvas,
        cardRects: List<RectF>,
        mode: ConnectorDiagramMode,
        accentColor: Int,
        secondaryColor: Int,
        progress: Float,
        t: Float,
        tf: Typeface,
        isWhiteboard: Boolean = false
    ) {
        if (mode == ConnectorDiagramMode.NONE || cardRects.isEmpty()) return

        when (mode) {
            ConnectorDiagramMode.HORIZONTAL_TIMELINE -> drawHorizontalTimeline(
                canvas, cardRects, accentColor, secondaryColor, progress, t, tf
            )
            ConnectorDiagramMode.CURVED_ARROWS -> drawCurvedArrowsBetweenCards(
                canvas, cardRects, accentColor, secondaryColor, progress, isWhiteboard
            )
            ConnectorDiagramMode.LOOP_BACK_GLOW -> {
                drawCurvedArrowsBetweenCards(canvas, cardRects, accentColor, secondaryColor, progress, isWhiteboard)
                drawLoopBackGlowingPath(canvas, cardRects, accentColor, secondaryColor, progress, t)
            }
            ConnectorDiagramMode.CALLOUT_MARKERS -> drawCalloutMarkers(
                canvas, cardRects.first(), accentColor, secondaryColor, progress, t, tf
            )
            ConnectorDiagramMode.NONE -> {}
        }
    }

    /** Horizontal left-to-right timeline rail with popping circular nodes & icons above each card. */
    private fun drawHorizontalTimeline(
        canvas: Canvas,
        cardRects: List<RectF>,
        accentColor: Int,
        secondaryColor: Int,
        progress: Float,
        t: Float,
        tf: Typeface
    ) {
        if (cardRects.isEmpty()) return
        val first = cardRects.first()
        val last = cardRects.last()
        val lineY = (first.top - 14f).coerceAtLeast(18f)
        val x0 = first.left + 12f
        val x1 = last.right - 12f
        if (x1 <= x0 + 20f) return

        val railPath = Path().apply {
            moveTo(x0, lineY)
            lineTo(x1, lineY)
        }
        // Faint track
        strokePaint.pathEffect = null
        strokePaint.color = withAlpha(accentColor, 65)
        strokePaint.strokeWidth = 5f
        canvas.drawPath(railPath, strokePaint)

        // Progressive drawn active timeline bar
        val activeP = (progress / 0.72f).coerceIn(0f, 1f)
        VectorStrokeAndHandDrawEngine.drawProgressivePath(
            canvas = canvas,
            sourcePath = railPath,
            progress = activeP,
            strokeColor = accentColor,
            strokeWidth = 5.5f,
            strokeEndFrac = 1f
        )

        // Popping node circles
        val count = cardRects.size
        cardRects.forEachIndexed { idx, r ->
            val nx = if (count == 1) r.centerX() else x0 + (x1 - x0) * (idx.toFloat() / (count - 1).coerceAtLeast(1))
            val nodeThreshold = idx.toFloat() / count.coerceAtLeast(1)
            val pop = DynamicMotionWidgets.easeOutBack(((progress - nodeThreshold * 0.55f) / 0.25f).coerceIn(0f, 1f))
            if (pop > 0.02f) {
                val nr = 12f * pop
                paint.color = if (idx % 2 == 0) accentColor else secondaryColor
                canvas.drawCircle(nx, lineY, nr, paint)
                strokePaint.color = Color.WHITE
                strokePaint.strokeWidth = 2.6f
                canvas.drawCircle(nx, lineY, nr, strokePaint)
                paint.color = Color.WHITE
                paint.textAlign = Paint.Align.CENTER
                paint.typeface = tf
                paint.isFakeBoldText = true
                paint.textSize = nr * 1.1f
                canvas.drawText("${idx + 1}", nx, lineY + paint.textSize * 0.34f, paint)
            }
        }

        // Moving glow bead along rail
        val beadX = x0 + (x1 - x0) * ((t * 0.45f) % 1f)
        paint.color = withAlpha(secondaryColor, 95)
        canvas.drawCircle(beadX, lineY, 9f, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(beadX, lineY, 4f, paint)
    }

    /** Draws smooth curved dashed/solid arrows between consecutive card boxes with stroke draw-in. */
    private fun drawCurvedArrowsBetweenCards(
        canvas: Canvas,
        cardRects: List<RectF>,
        accentColor: Int,
        secondaryColor: Int,
        progress: Float,
        isWhiteboard: Boolean
    ) {
        if (cardRects.size < 2) return
        val count = cardRects.size - 1
        for (i in 0 until count) {
            val a = cardRects[i]
            val b = cardRects[i + 1]
            val verticalStack = b.top >= a.bottom - 18f
            val arrowPath = Path()
            if (verticalStack) {
                val sideRight = i % 2 == 0
                val sx = if (sideRight) a.right - 16f else a.left + 16f
                val sy = a.centerY()
                val ex = if (sideRight) b.right - 16f else b.left + 16f
                val ey = b.centerY() - b.height() * 0.14f
                val ctrlX = if (sideRight) maxOf(a.right, b.right) + 28f else minOf(a.left, b.left) - 28f
                val ctrlY = (sy + ey) * 0.5f
                arrowPath.moveTo(sx, sy)
                arrowPath.quadTo(ctrlX, ctrlY, ex, ey)
            } else {
                val sx = a.right
                val sy = a.centerY()
                val ex = b.left
                val ey = b.centerY()
                val ctrlX = (sx + ex) * 0.5f
                val ctrlY = minOf(sy, ey) - 36f
                arrowPath.moveTo(sx, sy)
                arrowPath.quadTo(ctrlX, ctrlY, ex, ey)
            }

            val segStart = 0.16f + i * (0.45f / count)
            val segP = ((progress - segStart) / 0.28f).coerceIn(0f, 1f)
            if (segP <= 0.01f) continue

            strokePaint.pathEffect = if (i % 2 == 1) DashPathEffect(floatArrayOf(12f, 8f), 0f) else null
            val col = if (i % 2 == 0) accentColor else secondaryColor
            val tip = VectorStrokeAndHandDrawEngine.drawProgressivePath(
                canvas = canvas,
                sourcePath = arrowPath,
                progress = segP,
                strokeColor = col,
                strokeWidth = 4.2f,
                strokeEndFrac = 1f
            )
            strokePaint.pathEffect = null

            // Arrowhead at end of curve once drawn
            if (segP > 0.72f) {
                pathMeasure.setPath(arrowPath, false)
                val len = pathMeasure.length
                if (len > 2f && pathMeasure.getPosTan(len, pos, tan)) {
                    drawArrowHead(canvas, pos[0], pos[1], tan[0], tan[1], col, 13f)
                }
            }
            if (isWhiteboard && tip != null) {
                VectorStrokeAndHandDrawEngine.drawMarkerDrawingHand(
                    canvas, tip.first, tip.second, scale = 0.55f, markerColor = col
                )
            }
        }
    }

    /** Long curved return-loop arrow underneath cards with bright traveling glowing particle dots. */
    private fun drawLoopBackGlowingPath(
        canvas: Canvas,
        cardRects: List<RectF>,
        accentColor: Int,
        secondaryColor: Int,
        progress: Float,
        t: Float
    ) {
        if (cardRects.size < 2) return
        val first = cardRects.first()
        val last = cardRects.last()
        val loopX = minOf(first.left, last.left) - 18f
        val startX = last.centerX()
        val startY = last.bottom + 4f
        val endX = first.left - 2f
        val endY = first.centerY()

        val loopPath = Path().apply {
            moveTo(startX, startY)
            cubicTo(
                startX - 40f, startY + 34f,
                loopX - 24f, last.centerY(),
                loopX, (first.centerY() + last.centerY()) * 0.5f
            )
            cubicTo(
                loopX - 18f, first.centerY() + 10f,
                loopX - 6f, first.centerY(),
                endX, endY
            )
        }

        val lp = ((progress - 0.30f) / 0.35f).coerceIn(0f, 1f)
        if (lp <= 0.01f) return

        // Base loop stroke
        strokePaint.color = withAlpha(accentColor, 180)
        strokePaint.strokeWidth = 3.8f
        VectorStrokeAndHandDrawEngine.drawProgressivePath(
            canvas = canvas,
            sourcePath = loopPath,
            progress = lp,
            strokeColor = accentColor,
            strokeWidth = 3.8f,
            strokeEndFrac = 1f
        )

        // Glowing particle dots traveling continuously around loop back to Card 1
        pathMeasure.setPath(loopPath, false)
        val totalLen = pathMeasure.length
        if (totalLen > 10f && lp > 0.65f) {
            for (d in 0 until 3) {
                val frac = ((t * 0.55f + d * 0.33f) % 1f)
                if (pathMeasure.getPosTan(totalLen * frac, pos, tan)) {
                    paint.color = withAlpha(secondaryColor, 95)
                    canvas.drawCircle(pos[0], pos[1], 11f, paint)
                    paint.color = Color.WHITE
                    canvas.drawCircle(pos[0], pos[1], 4.8f, paint)
                }
            }
            if (pathMeasure.getPosTan(totalLen, pos, tan)) {
                drawArrowHead(canvas, pos[0], pos[1], tan[0], tan[1], secondaryColor, 12f)
            }
        }
    }

    /** Animated callout markers: marker-drawn circle around box, wavy underline & pointing finger (☞). */
    fun drawCalloutMarkers(
        canvas: Canvas,
        targetBox: RectF,
        accentColor: Int,
        secondaryColor: Int,
        progress: Float,
        t: Float,
        tf: Typeface
    ) {
        val circlePath = VectorStrokeAndHandDrawEngine.buildMarkerCirclePath(targetBox, pad = 10f)
        VectorStrokeAndHandDrawEngine.drawProgressivePath(
            canvas = canvas,
            sourcePath = circlePath,
            progress = ((progress - 0.18f) / 0.42f).coerceIn(0f, 1f),
            strokeColor = secondaryColor,
            strokeWidth = 4.2f,
            strokeEndFrac = 1f
        )
        // Animated underline below
        MotionTextAndSubtitleEngine.drawWavyUnderline(
            canvas, targetBox.left + 12f, targetBox.right - 12f, targetBox.bottom + 14f, accentColor, t
        )
        // Pointing finger icon bobbing gently on the left edge
        val bobX = sin(t * 5.2f) * 6f
        paint.typeface = tf
        paint.textSize = (min(targetBox.height() * 0.42f, 38f)).coerceIn(22f, 40f)
        paint.textAlign = Paint.Align.CENTER
        paint.color = accentColor
        canvas.drawText("☞", targetBox.left - 24f + bobX, targetBox.centerY() + paint.textSize * 0.34f, paint)
    }

    /** Draws a diagonal golden/purple wipe sweeping across the screen on section transition. */
    fun drawDiagonalWipeOverlay(
        canvas: Canvas,
        w: Float,
        h: Float,
        preset: VisualPresetTheme,
        progress: Float
    ) {
        if (progress >= 0.28f) return
        val u = (progress / 0.28f).coerceIn(0f, 1f)
        val eased = DynamicMotionWidgets.easeOutCubic(u)
        val slant = w * 0.28f
        val leadX = (w + slant * 2f) * eased - slant
        val bandW = w * 0.14f * (1f - eased * 0.65f)

        val p = Path().apply {
            moveTo(leadX, 0f)
            lineTo(leadX + bandW, 0f)
            lineTo(leadX + bandW - slant, h)
            lineTo(leadX - slant, h)
            close()
        }
        val (c1, c2) = when (preset) {
            VisualPresetTheme.DARK_TECH_GOLD -> 0xFFF5B82E.toInt() to 0xFFFDE047.toInt()
            VisualPresetTheme.SAAS_GLASSMORPHISM -> 0xFF8B5CF6.toInt() to 0xFFEC4899.toInt()
            VisualPresetTheme.CARTOON_EXPLAINER_2D -> 0xFF10B981.toInt() to 0xFFF59E0B.toInt()
            else -> 0xFF8B5CF6.toInt() to 0xFFF5B82E.toInt()
        }
        paint.shader = LinearGradient(
            leadX, 0f, leadX + bandW, h,
            intArrayOf(withAlpha(c1, 210), withAlpha(c2, 230)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawPath(p, paint)
        paint.shader = null
    }

    /**
     * Circular Host Portrait Morph: draws a glowing circular PIP frame with animated halo ring
     * so the host/speaker floats smoothly inside a circle over slides and pulses with audio beat.
     */
    fun drawCircularHostBadgeFrame(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        accentColor: Int,
        secondaryColor: Int,
        t: Float,
        beat: Float,
        label: String,
        tf: Typeface
    ) {
        val pulseR = radius * (1f + beat * 0.06f + sin(t * 3.5f) * 0.02f)
        // Outer neon halo
        strokePaint.color = withAlpha(accentColor, 140)
        strokePaint.strokeWidth = 6f
        canvas.drawCircle(cx, cy, pulseR + 6f, strokePaint)

        // Rotating gradient arc rim
        canvas.save()
        canvas.rotate(t * 48f, cx, cy)
        strokePaint.shader = LinearGradient(
            cx - pulseR, cy - pulseR, cx + pulseR, cy + pulseR,
            intArrayOf(accentColor, secondaryColor, accentColor),
            null, Shader.TileMode.CLAMP
        )
        strokePaint.strokeWidth = 5f
        canvas.drawCircle(cx, cy, pulseR, strokePaint)
        strokePaint.shader = null
        canvas.restore()

        // Name / role pill underneath circle
        if (label.isNotBlank()) {
            paint.typeface = tf
            paint.isFakeBoldText = true
            paint.textSize = (radius * 0.25f).coerceIn(11f, 16f)
            val txt = label.take(18)
            val pw = paint.measureText(txt) + 20f
            val ph = paint.textSize * 1.7f
            val pRect = RectF(cx - pw * 0.5f, cy + pulseR - ph * 0.35f, cx + pw * 0.5f, cy + pulseR + ph * 0.65f)
            paint.color = 0xEE111827.toInt()
            canvas.drawRoundRect(pRect, ph * 0.5f, ph * 0.5f, paint)
            strokePaint.color = accentColor
            strokePaint.strokeWidth = 1.8f
            canvas.drawRoundRect(pRect, ph * 0.5f, ph * 0.5f, strokePaint)
            paint.color = Color.WHITE
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(txt, pRect.centerX(), pRect.centerY() + paint.textSize * 0.34f, paint)
        }
    }

    /** Computes card transform for CARD_TO_PILL_MORPH & MERGE_SUMMARY animations. */
    fun applyCardMorphTransform(
        canvas: Canvas,
        rect: RectF,
        morphMode: CardMorphMode,
        idx: Int,
        count: Int,
        progress: Float
    ) {
        when (morphMode) {
            CardMorphMode.CARD_TO_PILL_MORPH -> {
                if (progress > 0.68f) {
                    val m = ((progress - 0.68f) / 0.25f).coerceIn(0f, 1f)
                    val sx = 1f - m * 0.08f
                    val sy = 1f - m * 0.16f
                    canvas.scale(sx, sy, rect.centerX(), rect.centerY())
                }
            }
            CardMorphMode.MERGE_SUMMARY -> {
                if (count >= 2 && progress > 0.72f) {
                    val m = DynamicMotionWidgets.easeOutCubic(((progress - 0.72f) / 0.24f).coerceIn(0f, 1f))
                    val targetShiftY = (0.5f - (idx.toFloat() / (count - 1).coerceAtLeast(1))) * rect.height() * 0.55f * m
                    canvas.translate(0f, targetShiftY)
                    canvas.scale(1f - m * 0.06f, 1f - m * 0.08f, rect.centerX(), rect.centerY())
                }
            }
            CardMorphMode.CAMERA_PAN_ZOOM -> {
                val zoomIn = 1f + sin(progress * PI.toFloat()) * 0.04f
                canvas.scale(zoomIn, zoomIn, rect.centerX(), rect.centerY())
            }
            else -> {}
        }
    }

    private fun drawArrowHead(
        canvas: Canvas,
        tipX: Float,
        tipY: Float,
        dx: Float,
        dy: Float,
        color: Int,
        size: Float
    ) {
        val angle = atan2(dy.toDouble(), dx.toDouble())
        val a1 = angle + Math.PI * 0.80
        val a2 = angle - Math.PI * 0.80
        val head = Path().apply {
            moveTo(tipX, tipY)
            lineTo(tipX + (cos(a1) * size).toFloat(), tipY + (sin(a1) * size).toFloat())
            lineTo(tipX + (cos(a2) * size).toFloat(), tipY + (sin(a2) * size).toFloat())
            close()
        }
        paint.color = color
        canvas.drawPath(head, paint)
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
