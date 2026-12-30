package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Renders the user's official Cashflow circular logo cleanly in the top-left corner
 * of every video frame (live preview & offline MP4 export).
 *
 * Features:
 * - Zero external network calls (reads bundled drawable-nodpi/cashflow_corner_logo.png).
 * - Small, crisp, non-intrusive badge size in both 9:16 portrait & 16:9 landscape.
 * - Calm presence most of the time, with a smooth periodic burst animation every ~4.8s
 *   (subtle elastic pop, gentle tilt wobble, expanding emerald/gold glow halo, rotating rim,
 *   and silky diagonal light sheen sweeping across the circular badge).
 * - Thread-safe rendering using local Canvas/Paint objects for multi-threaded MP4 encoding.
 */
object CashflowCornerLogoOverlay {

    @Volatile
    private var cachedLogoBitmap: Bitmap? = null

    fun getLogoBitmap(context: Context): Bitmap? {
        cachedLogoBitmap?.let { if (!it.isRecycled) return it }
        synchronized(this) {
            cachedLogoBitmap?.let { if (!it.isRecycled) return it }
            val loaded = runCatching {
                val opts = BitmapFactory.Options().apply {
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                BitmapFactory.decodeResource(context.resources, R.drawable.cashflow_corner_logo, opts)
                    ?.let { raw ->
                        // Scale cleanly to max 384px for ultra-sharp crisp edges & low RAM footprint
                        val target = 384
                        if (raw.width > target || raw.height > target) {
                            val scaled = Bitmap.createScaledBitmap(raw, target, target, true)
                            if (scaled !== raw) raw.recycle()
                            scaled
                        } else {
                            raw
                        }
                    }
            }.getOrNull()
            cachedLogoBitmap = loaded
            return loaded
        }
    }

    /** Exact bounds reserved for the top-left corner logo so header pills never overlap it. */
    fun computeBounds(width: Float, height: Float): RectF {
        val isPortrait = height > width * 1.05f
        val minDim = min(width, height)
        val size = if (isPortrait) {
            (minDim * 0.118f).coerceIn(54f, 132f)
        } else {
            (minDim * 0.128f).coerceIn(52f, 126f)
        }
        val left = if (isPortrait) width * 0.036f else width * 0.022f
        val top = if (isPortrait) height * 0.026f else height * 0.032f
        return RectF(left, top, left + size, top + size)
    }

    /**
     * Draws the small top-left Cashflow logo with periodic signature animation.
     * Safe to call on every frame from both UI thread preview and background export threads.
     */
    fun draw(
        canvas: Canvas,
        context: Context,
        width: Float,
        height: Float,
        globalTimeSec: Float
    ) {
        val bmp = getLogoBitmap(context) ?: return
        val bounds = computeBounds(width, height)
        val cx = bounds.centerX()
        val cy = bounds.centerY()
        val radius = bounds.width() * 0.5f

        // Periodic auto-pulse cycle: calm for ~1.7s, lively 1.5s pulse/shimmer burst every 3.2s
        val cycleSec = 3.2f
        val phase = ((globalTimeSec % cycleSec) + cycleSec) % cycleSec
        val burstActive = phase >= 1.7f
        val burstT = if (burstActive) ((phase - 1.7f) / 1.5f).coerceIn(0f, 1f) else 0f

        // Smooth bell curve (0 -> 1 -> 0) during pulse burst
        val bell = if (burstActive) sin(burstT * PI).toFloat().pow(1.05f) else 0f
        // Noticeable elastic scale pop & subtle tilt wobble during periodic pulse
        val scale = 1f + bell * 0.16f
        val tiltDeg = if (burstActive) sin(burstT * PI * 2.0).toFloat() * 5.5f * bell else 0f
        // Soft breathing alpha ripple when calm
        val idlePulse = 0.5f + 0.5f * sin(globalTimeSec * 2.4f)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        // 1. Expanding outer pulse halo ring during periodic animation
        if (burstActive && burstT > 0.05f) {
            val haloExpand = radius * (1.0f + burstT * 0.58f)
            val haloAlpha = ((1f - burstT) * 145f).toInt().coerceIn(0, 150)
            stroke.color = Color.argb(haloAlpha, 16, 245, 160) // Emerald glow
            stroke.strokeWidth = (radius * 0.075f * (1f - burstT * 0.5f)).coerceAtLeast(1.8f)
            canvas.drawCircle(cx, cy, haloExpand, stroke)

            if (burstT > 0.18f) {
                val t2 = ((burstT - 0.18f) / 0.82f).coerceIn(0f, 1f)
                stroke.color = Color.argb(((1f - t2) * 115f).toInt(), 250, 204, 21) // Gold inner ripple
                stroke.strokeWidth = (radius * 0.05f).coerceAtLeast(1.4f)
                canvas.drawCircle(cx, cy, radius * (1.0f + t2 * 0.40f), stroke)
            }
        }

        // 2. Transformed logo badge
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)
        if (tiltDeg != 0f) {
            canvas.rotate(tiltDeg)
        }

        // Soft ambient drop shadow for clean visibility on both bright & dark video frames
        paint.color = Color.argb((125 + bell * 45).toInt(), 0, 0, 0)
        canvas.drawCircle(0f, radius * 0.07f, radius * 1.03f, paint)

        // Subtle emerald/gold glowing rim behind logo border
        val rimGlowAlpha = (52 + idlePulse * 38 + bell * 125).toInt().coerceIn(0, 220)
        paint.color = Color.argb(rimGlowAlpha, 16, 185, 129)
        canvas.drawCircle(0f, 0f, radius * 1.09f, paint)

        // Dark backing circle
        paint.color = 0xFF041C1E.toInt()
        canvas.drawCircle(0f, 0f, radius, paint)

        // Clip strictly to crisp circular mask & render uploaded Cashflow logo
        val clipPath = Path().apply { addCircle(0f, 0f, radius * 0.96f, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clipPath)
        val dst = RectF(-radius * 0.98f, -radius * 0.98f, radius * 0.98f, radius * 0.98f)
        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bmp, null, dst, bmpPaint)

        // Silky diagonal specular gloss sweep across the badge face during animation burst
        if (burstActive) {
            val sweepX = (-radius * 2.1f) + burstT * (radius * 4.2f)
            val bandW = radius * 0.62f
            paint.shader = LinearGradient(
                sweepX - bandW, -radius, sweepX + bandW, radius,
                intArrayOf(
                    Color.argb(0, 255, 255, 255),
                    Color.argb((135 * bell).toInt(), 255, 255, 255),
                    Color.argb(0, 255, 255, 255)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(-radius, -radius, radius, radius, paint)
            paint.shader = null
        }
        canvas.restore()

        // Rotating champagne-gold & emerald premium border ring
        val rotMatrix = Matrix().apply {
            val angle = if (burstActive) burstT * 360f else (globalTimeSec * 22f) % 360f
            setRotate(angle, 0f, 0f)
        }
        val sweepShader = SweepGradient(
            0f, 0f,
            intArrayOf(
                0xFFFACC15.toInt(),
                0xFF10B981.toInt(),
                0xFFFEF08A.toInt(),
                0xFF047857.toInt(),
                0xFFFACC15.toInt()
            ),
            null
        )
        sweepShader.setLocalMatrix(rotMatrix)
        stroke.shader = sweepShader
        stroke.strokeWidth = (radius * 0.082f).coerceIn(2.0f, 5.2f)
        canvas.drawCircle(0f, 0f, radius * 0.97f, stroke)
        stroke.shader = null

        // Subtle crisp sparkle star on top-right rim at peak of periodic animation
        if (burstActive && bell > 0.35f) {
            val sx = radius * 0.72f
            val sy = -radius * 0.70f
            val sr = radius * 0.24f * bell
            drawSparkleStar(canvas, sx, sy, sr, Color.argb((240 * bell).toInt(), 254, 249, 195))
        }

        canvas.restore()
    }

    private fun drawSparkleStar(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        val sp = Path().apply {
            moveTo(cx, cy - r)
            quadTo(cx, cy, cx + r, cy)
            quadTo(cx, cy, cx, cy + r)
            quadTo(cx, cy, cx - r, cy)
            quadTo(cx, cy, cx, cy - r)
            close()
        }
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.drawPath(sp, p)
    }

    // Unused helper kept minimal if callers only need offset calculation
    fun rightEdgeWithGap(width: Float, height: Float, extraGapRatio: Float = 0.018f): Float {
        val b = computeBounds(width, height)
        return b.right + min(width, height) * extraGapRatio
    }

    @Suppress("unused")
    private fun unusedMathRef() = cos(0.0)
}
