package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import com.example.data.HomeActionTag
import com.example.data.HomeRoomSpec
import kotlin.math.min
import kotlin.math.sin

/**
 * 3D-feel procedural architectural & furniture art for Home Rooms 05–07:
 * 5. Study Room & Computer Workspace (desk, chair, PC/laptop, bookshelf, lamp, pen holder, router)
 * 6. Kitchen (gas stove with live flame, cabinet, sink & running tap, spice rack, fridge, kadai)
 * 7. Bathroom / Washroom (door, basin & mirror, towel rack, shower spray, bucket-mug, commode)
 */
internal object HomeScenesArtB {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    fun drawRoomBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        floorY: Float,
        spec: HomeRoomSpec,
        action: HomeActionTag,
        t: Float
    ) {
        val unit = min(w, h)
        val (wallTop, wallBot, floorA, floorB) = when (spec.roomId) {
            "HOME_STUDY_05" -> intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A5F.toInt(), 0xFF334155.toInt(), 0xFF0F172A.toInt())
            "HOME_KITCHEN_06" -> intArrayOf(0xFF78350F.toInt(), 0xFFB45309.toInt(), 0xFFCBD5E1.toInt(), 0xFF64748B.toInt())
            else -> intArrayOf(0xFF0E7490.toInt(), 0xFFCCFBF1.toInt(), 0xFF94A3B8.toInt(), 0xFF475569.toInt())
        }

        paint.shader = LinearGradient(0f, 0f, 0f, floorY, wallTop, wallBot, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, floorY, paint)
        paint.shader = LinearGradient(0f, floorY, 0f, h, floorA, floorB, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, floorY, w, h, paint)
        paint.shader = null

        when (spec.roomId) {
            "HOME_STUDY_05" -> drawStudyRoom(canvas, w, h, floorY, unit, action, t)
            "HOME_KITCHEN_06" -> drawKitchen(canvas, w, h, floorY, unit, action, t)
            "HOME_BATHROOM_07" -> drawBathroom(canvas, w, h, floorY, unit, action, t)
        }
    }

    private fun drawStudyRoom(canvas: Canvas, w: Float, h: Float, floorY: Float, unit: Float, action: HomeActionTag, t: Float) {
        // Wall bookshelf stocked with colorful books
        ShopScenesRenderer.drawWallShelves(canvas, w * 0.08f, floorY - unit * 0.46f, w * 0.46f, floorY - unit * 0.14f, 3, 0xFF451A03.toInt())
        val bookCols = intArrayOf(0xFFEF4444.toInt(), 0xFF3B82F6.toInt(), 0xFF10B981.toInt(), 0xFFFACC15.toInt(), 0xFFA855F7.toInt())
        for (r in 0..2) {
            val ry = floorY - unit * (0.19f + r * 0.10f)
            for (c in 0..8) {
                paint.color = bookCols[(r + c) % bookCols.size]
                canvas.drawRect(w * (0.10f + c * 0.036f), ry - 26f, w * (0.125f + c * 0.036f), ry, paint)
            }
        }

        // Wi-Fi Router on wall with animated blinking green LEDs
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(w * 0.72f, floorY - unit * 0.40f, w * 0.86f, floorY - unit * 0.35f, 6f, 6f, paint)
        strokePaint.color = 0xFF334155.toInt()
        strokePaint.strokeWidth = 3f
        canvas.drawLine(w * 0.75f, floorY - unit * 0.40f, w * 0.74f, floorY - unit * 0.46f, strokePaint)
        canvas.drawLine(w * 0.83f, floorY - unit * 0.40f, w * 0.84f, floorY - unit * 0.46f, strokePaint)
        val blink = sin(t * 6f) > 0f
        paint.color = if (blink) 0xFF22C55E.toInt() else 0xFF14532D.toInt()
        canvas.drawCircle(w * 0.76f, floorY - unit * 0.375f, 4f, paint)
        paint.color = 0xFF38BDF8.toInt()
        canvas.drawCircle(w * 0.80f, floorY - unit * 0.375f, 4f, paint)

        // Study lamp warm focus glow
        paint.shader = RadialGradient(w * 0.62f, floorY - unit * 0.24f, unit * 0.26f, 0x55FDE047, 0x00FDE047, Shader.TileMode.CLAMP)
        canvas.drawCircle(w * 0.62f, floorY - unit * 0.24f, unit * 0.26f, paint)
        paint.shader = null
    }

    private fun drawKitchen(canvas: Canvas, w: Float, h: Float, floorY: Float, unit: Float, action: HomeActionTag, t: Float) {
        // Upper kitchen cabinet + spice rack jars
        ShopScenesRenderer.drawWallShelves(canvas, w * 0.08f, floorY - unit * 0.48f, w * 0.66f, floorY - unit * 0.26f, 2, 0xFF78350F.toInt())
        val spiceCols = intArrayOf(0xFFEF4444.toInt(), 0xFFFACC15.toInt(), 0xFF22C55E.toInt(), 0xFFCBD5E1.toInt())
        for (c in 0..7) {
            val sx = w * (0.11f + c * 0.065f)
            paint.color = spiceCols[c % spiceCols.size]
            canvas.drawRoundRect(sx, floorY - unit * 0.34f, sx + 18f, floorY - unit * 0.28f, 4f, 4f, paint)
        }

        // Fridge (far right)
        paint.color = 0xFFE2E8F0.toInt()
        canvas.drawRoundRect(w * 0.78f, floorY - unit * 0.46f, w * 0.94f, floorY - 4f, 12f, 12f, paint)
        paint.color = 0xFF94A3B8.toInt()
        canvas.drawRect(w * 0.78f, floorY - unit * 0.29f, w * 0.94f, floorY - unit * 0.28f, paint)

        // Running sink tap animation (right-center)
        val sinkX = w * 0.62f
        strokePaint.color = 0xFFCBD5E1.toInt()
        strokePaint.strokeWidth = 6f
        canvas.drawLine(sinkX, floorY - unit * 0.14f, sinkX, floorY - unit * 0.21f, strokePaint)
        canvas.drawLine(sinkX, floorY - unit * 0.21f, sinkX + 18f, floorY - unit * 0.21f, strokePaint)
        if (action == HomeActionTag.KITCHEN_ACTION) {
            for (d in 0..4) {
                val py = floorY - unit * 0.20f + ((t * 95f + d * 18f) % (unit * 0.10f))
                paint.color = 0xAA7DD3FC.toInt()
                canvas.drawCircle(sinkX + 18f, py, 3.5f, paint)
            }
        }
    }

    private fun drawBathroom(canvas: Canvas, w: Float, h: Float, floorY: Float, unit: Float, action: HomeActionTag, t: Float) {
        // Bathroom wall tile grid
        strokePaint.color = 0x33FFFFFF
        strokePaint.strokeWidth = 2f
        for (i in 1..6) {
            val yy = floorY - i * unit * 0.085f
            canvas.drawLine(0f, yy, w, yy, strokePaint)
        }

        // Bathroom door (left)
        paint.color = 0xFF475569.toInt()
        canvas.drawRoundRect(w * 0.08f, floorY - unit * 0.44f, w * 0.28f, floorY - 4f, 8f, 8f, paint)
        paint.color = 0xFFFBBF24.toInt()
        canvas.drawCircle(w * 0.245f, floorY - unit * 0.22f, 6f, paint)

        // Basin & mirror (center)
        paint.color = 0xFFE0F2FE.toInt()
        canvas.drawRoundRect(w * 0.38f, floorY - unit * 0.40f, w * 0.58f, floorY - unit * 0.20f, 12f, 12f, paint)
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawRoundRect(w * 0.37f, floorY - unit * 0.16f, w * 0.59f, floorY - unit * 0.10f, 8f, 8f, paint)
        canvas.drawRect(w * 0.46f, floorY - unit * 0.10f, w * 0.50f, floorY, paint)

        // Towel rack (between basin & shower)
        strokePaint.color = 0xFFCBD5E1.toInt()
        strokePaint.strokeWidth = 4f
        canvas.drawLine(w * 0.62f, floorY - unit * 0.26f, w * 0.72f, floorY - unit * 0.26f, strokePaint)
        paint.color = 0xFFF43F5E.toInt()
        canvas.drawRoundRect(w * 0.635f, floorY - unit * 0.26f, w * 0.705f, floorY - unit * 0.14f, 6f, 6f, paint)

        // Shower spray & bucket-mug (right)
        paint.color = 0xFFCBD5E1.toInt()
        canvas.drawRoundRect(w * 0.78f, floorY - unit * 0.44f, w * 0.88f, floorY - unit * 0.41f, 6f, 6f, paint)
        for (d in 0..5) {
            val dx = w * (0.79f + d * 0.015f)
            val dy = floorY - unit * 0.40f + ((t * 140f + d * 24f) % (unit * 0.36f))
            paint.color = 0xAABAE6FD.toInt()
            canvas.drawCircle(dx, dy, 3.5f, paint)
        }
        // Plastic bucket + mug
        paint.color = 0xFF0284C7.toInt()
        canvas.drawRoundRect(w * 0.80f, floorY - unit * 0.10f, w * 0.90f, floorY, 8f, 8f, paint)
        paint.color = 0xFFF43F5E.toInt()
        canvas.drawRoundRect(w * 0.72f, floorY - unit * 0.06f, w * 0.77f, floorY, 5f, 5f, paint)
    }

    fun drawForegroundOverlay(
        canvas: Canvas,
        w: Float,
        h: Float,
        floorY: Float,
        spec: HomeRoomSpec,
        action: HomeActionTag,
        t: Float
    ) {
        val unit = min(w, h)
        when (spec.roomId) {
            "HOME_STUDY_05" -> {
                // Computer desk surface
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.12f, floorY - unit * 0.09f, w * 0.88f, floorY + unit * 0.07f, 0xFF92400E.toInt(), 0xFF451A03.toInt())
                // Glowing laptop / desktop monitor
                paint.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(w * 0.38f, floorY - unit * 0.22f, w * 0.62f, floorY - unit * 0.08f, 8f, 8f, paint)
                paint.shader = LinearGradient(w * 0.39f, floorY - unit * 0.21f, w * 0.61f, floorY - unit * 0.09f, 0xFF38BDF8.toInt(), 0xFF6366F1.toInt(), Shader.TileMode.CLAMP)
                canvas.drawRoundRect(w * 0.395f, floorY - unit * 0.205f, w * 0.605f, floorY - unit * 0.095f, 5f, 5f, paint)
                paint.shader = null
                // Coffee mug + pen holder
                paint.color = 0xFFF8FAFC.toInt()
                canvas.drawRoundRect(w * 0.22f, floorY - unit * 0.13f, w * 0.26f, floorY - unit * 0.08f, 4f, 4f, paint)
                paint.color = 0xFFEF4444.toInt()
                canvas.drawRoundRect(w * 0.72f, floorY - unit * 0.14f, w * 0.76f, floorY - unit * 0.08f, 4f, 4f, paint)
            }
            "HOME_KITCHEN_06" -> {
                // Granite kitchen counter slab
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.06f, floorY - unit * 0.10f, w * 0.75f, floorY + unit * 0.06f, 0xFF334155.toInt(), 0xFF0F172A.toInt())
                // Gas stove burner + animated blue flame + kadai + rising steam
                paint.color = 0xFF94A3B8.toInt()
                canvas.drawRoundRect(w * 0.20f, floorY - unit * 0.12f, w * 0.42f, floorY - unit * 0.09f, 5f, 5f, paint)
                val flameFlicker = 6f + sin(t * 14f) * 3f
                paint.color = 0xFF38BDF8.toInt()
                canvas.drawCircle(w * 0.31f, floorY - unit * 0.13f, flameFlicker + 4f, paint)
                paint.color = 0xFFFACC15.toInt()
                canvas.drawCircle(w * 0.31f, floorY - unit * 0.13f, flameFlicker * 0.65f, paint)
                // Kadai pot
                paint.color = 0xFF1E293B.toInt()
                canvas.drawOval(w * 0.24f, floorY - unit * 0.18f, w * 0.38f, floorY - unit * 0.12f, paint)
                // Steam puffs
                for (i in 0..3) {
                    val p = ((t * 0.65f + i * 0.25f) % 1f)
                    val alpha = ((1f - p) * 165).toInt().coerceIn(0, 165)
                    paint.color = Color.argb(alpha, 248, 250, 252)
                    canvas.drawCircle(w * 0.31f + sin(t * 2f + i) * 10f, floorY - unit * (0.20f + p * 0.18f), 8f + p * 16f, paint)
                }
            }
            else -> Unit
        }
    }
}
