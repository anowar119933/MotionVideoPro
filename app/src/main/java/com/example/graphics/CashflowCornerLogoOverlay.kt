package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF

/**
 * Watermark-free stub kept for binary/API compatibility with deck renderers.
 * All Cashflow corner logo assets and overlays have been removed for clean resale output.
 */
object CashflowCornerLogoOverlay {

    fun getLogoBitmap(context: Context): Bitmap? = null

    fun computeBounds(width: Float, height: Float): RectF = RectF(0f, 0f, 0f, 0f)

    fun draw(
        canvas: Canvas,
        context: Context,
        width: Float,
        height: Float,
        globalTimeSec: Float
    ) {
        // Watermark disabled intentionally for clean watermark-free video output.
    }

    fun rightEdgeWithGap(width: Float, height: Float, extraGapRatio: Float = 0.018f): Float = 0f
}
