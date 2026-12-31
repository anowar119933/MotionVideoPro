package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ads.AdMobConfig
import kotlin.math.min

/**
 * Animated Trial Watermark Overlay using the Cashflow circular logo.
 * Glides smoothly along the diagonal from top-left to bottom-right across every video frame
 * (both live Studio preview and exported MP4) so users can trial the full app while protecting
 * paid resale value.
 */
object CashflowCornerLogoOverlay {

    private const val CYCLE_DURATION_SEC = 14.0f
    private const val BASE_ALPHA = 0.72f
    private const val EDGE_FADE_FRACTION = 0.06f

    @Volatile
    private var cachedLogo: Bitmap? = null

    @Volatile
    private var cachedFont: Typeface? = null

    @Volatile
    private var loadAttempted = false

    fun getLogoBitmap(context: Context): Bitmap? {
        cachedLogo?.let { if (!it.isRecycled) return it }
        if (loadAttempted) return cachedLogo
        return synchronized(this) {
            cachedLogo?.let { if (!it.isRecycled) return it }
            loadAttempted = true
            runCatching {
                BitmapFactory.decodeResource(context.applicationContext.resources, R.drawable.ic_cashflow_watermark)
            }.getOrNull()?.also { cachedLogo = it }
        }
    }

    private fun getTypeface(context: Context): Typeface {
        cachedFont?.let { return it }
        return synchronized(this) {
            cachedFont ?: runCatching {
                ResourcesCompat.getFont(context.applicationContext, R.font.hind_siliguri)
            }.getOrNull() ?: Typeface.DEFAULT_BOLD.also { cachedFont = it }
        }
    }

    /**
     * Computes the diagonal position of the logo at [globalTimeSec],
     * smoothly traveling from the top-left corner to the bottom-right corner and looping.
     */
    fun computeBounds(width: Float, height: Float, globalTimeSec: Float = 0f): RectF {
        if (width <= 0f || height <= 0f) return RectF(0f, 0f, 0f, 0f)
        val minDim = min(width, height)
        val logoSize = (minDim * 0.22f).coerceIn(68f, 240f)
        val marginX = (width * 0.045f).coerceAtLeast(12f)
        val marginY = (height * 0.045f).coerceAtLeast(12f)
        val safeT = if (globalTimeSec.isFinite() && globalTimeSec >= 0f) globalTimeSec else 0f
        val p = ((safeT / CYCLE_DURATION_SEC) % 1f).coerceIn(0f, 1f)

        val pillAllowance = logoSize * 0.22f
        val startX = marginX
        val startY = marginY
        val endX = (width - logoSize - marginX).coerceAtLeast(startX)
        val endY = (height - logoSize - marginY - pillAllowance).coerceAtLeast(startY)

        val left = startX + (endX - startX) * p
        val top = startY + (endY - startY) * p
        return RectF(left, top, left + logoSize, top + logoSize)
    }

    fun draw(
        canvas: Canvas,
        context: Context,
        width: Float,
        height: Float,
        globalTimeSec: Float
    ) {
        if (width <= 0f || height <= 0f) return
        val safeT = if (globalTimeSec.isFinite() && globalTimeSec >= 0f) globalTimeSec else 0f
        val p = ((safeT / CYCLE_DURATION_SEC) % 1f).coerceIn(0f, 1f)

        // Smooth fade-in at top-left and fade-out at bottom-right so loop transition is seamless
        val edgeFade = when {
            p < EDGE_FADE_FRACTION -> (p / EDGE_FADE_FRACTION).coerceIn(0.25f, 1f)
            p > 1f - EDGE_FADE_FRACTION -> ((1f - p) / EDGE_FADE_FRACTION).coerceIn(0.25f, 1f)
            else -> 1f
        }
        val effectiveAlpha = (BASE_ALPHA * edgeFade).coerceIn(0f, 1f)
        val alphaInt = (effectiveAlpha * 255f).toInt().coerceIn(0, 255)

        val bounds = computeBounds(width, height, safeT)
        val cx = bounds.centerX()
        val cy = bounds.centerY()
        val radius = bounds.width() * 0.5f

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        // Soft outer shadow + subtle golden halo ring for visibility over both dark & light scenes
        paint.style = Paint.Style.FILL
        paint.color = Color.argb((alphaInt * 0.34f).toInt(), 0, 0, 0)
        canvas.drawCircle(cx, cy + radius * 0.04f, radius * 1.06f, paint)

        val bmp = getLogoBitmap(context)
        if (bmp != null && !bmp.isRecycled) {
            val clipPath = Path().apply {
                addCircle(cx, cy, radius, Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(clipPath)
            paint.alpha = alphaInt
            canvas.drawBitmap(bmp, null, bounds, paint)
            canvas.restore()
        } else {
            // Vector fallback if bitmap decoding is unavailable (e.g., headless JVM tests)
            paint.alpha = alphaInt
            paint.shader = LinearGradient(
                bounds.left, bounds.top, bounds.right, bounds.bottom,
                intArrayOf(0xFF0A3A3A.toInt(), 0xFF062124.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(cx, cy, radius, paint)
            paint.shader = null
            paint.color = Color.argb(alphaInt, 250, 204, 21)
            paint.textAlign = Paint.Align.CENTER
            paint.isFakeBoldText = true
            paint.textSize = radius * 0.42f
            canvas.drawText("CF", cx, cy + paint.textSize * 0.35f, paint)
        }

        // Crisp translucent golden border ring
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (radius * 0.055f).coerceAtLeast(1.8f)
            color = Color.argb((alphaInt * 0.85f).toInt(), 245, 208, 108)
        }
        canvas.drawCircle(cx, cy, radius, strokePaint)

        // Compact trial contact pill right below the circular logo
        val labelText = "TRIAL • ${AdMobConfig.WHATSAPP_DISPLAY_NUMBER}"
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = getTypeface(context)
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
            textSize = (radius * 0.24f).coerceIn(10f, 26f)
            color = Color.argb(alphaInt, 254, 240, 138)
        }
        val textW = textPaint.measureText(labelText)
        val pillH = textPaint.textSize * 1.55f
        val pillW = textW + textPaint.textSize * 1.15f
        val pillTop = bounds.bottom + (radius * 0.10f).coerceAtLeast(4f)
        val safePillTop = pillTop.coerceAtMost((height - pillH - 6f).coerceAtLeast(0f))
        val pillRect = RectF(cx - pillW * 0.5f, safePillTop, cx + pillW * 0.5f, safePillTop + pillH)

        val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb((alphaInt * 0.78f).toInt(), 4, 28, 30)
        }
        canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, pillBgPaint)
        val pillBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (pillH * 0.06f).coerceAtLeast(1f)
            color = Color.argb((alphaInt * 0.7f).toInt(), 245, 208, 108)
        }
        canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, pillBorderPaint)
        val fm = textPaint.fontMetrics
        val baseline = pillRect.centerY() - (fm.ascent + fm.descent) * 0.5f
        canvas.drawText(labelText, pillRect.centerX(), baseline, textPaint)
    }

    /**
     * Header pills no longer need to offset away from the top-left corner because the
     * trial watermark glides diagonally across the video frame.
     */
    fun rightEdgeWithGap(width: Float, height: Float, extraGapRatio: Float = 0.018f): Float =
        width * 0.05f
}
