package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF

/**
 * Watermark overlay disabled — exports and previews are 100% watermark-free.
 * Kept as a lightweight helper so existing layout offset callers remain binary-compatible.
 */
object CashflowCornerLogoOverlay {

    fun getLogoBitmap(context: Context): Bitmap? = null

    fun computeBounds(width: Float, height: Float, globalTimeSec: Float = 0f): RectF =
        RectF(0f, 0f, 0f, 0f)

    fun draw(
        canvas: Canvas,
        context: Context,
        width: Float,
        height: Float,
        globalTimeSec: Float
    ) {
        // Intentionally no-op: watermark removed.
    }

    fun rightEdgeWithGap(width: Float, height: Float, extraGapRatio: Float = 0.018f): Float =
        width * 0.05f
}
