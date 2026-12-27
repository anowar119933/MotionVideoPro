package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import com.example.data.HomeActionTag
import com.example.data.HomeRoomSpec
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 3D-feel procedural architectural & furniture art for Home Rooms 01–04:
 * 1. Main Gate, Stairs & Balcony (iron gate, pocket gate, bell, stairs, shoe rack, grill, chair, pots)
 * 2. Drawing Room (sofa set, center table, TV cabinet & LED TV, clock, bookshelf, curtained window, painting)
 * 3. Dining Room (dining table & chairs, basin & mirror, water filter, fridge, crockery cabinet)
 * 4. Bedroom (bed, pillows/blanket, wardrobe/almirah, dressing table & mirror, lamp, fan & AC)
 */
internal object HomeScenesArtA {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()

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
            "HOME_GATE_BALCONY_01" -> intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFF64748B.toInt(), 0xFF334155.toInt())
            "HOME_DRAWING_02" -> intArrayOf(0xFF1E293B.toInt(), 0xFF475569.toInt(), 0xFF78350F.toInt(), 0xFF451A03.toInt())
            "HOME_DINING_03" -> intArrayOf(0xFF0F766E.toInt(), 0xFF334155.toInt(), 0xFFCBD5E1.toInt(), 0xFF64748B.toInt())
            else -> intArrayOf(0xFF1E1B4B.toInt(), 0xFF312E81.toInt(), 0xFF3F3F46.toInt(), 0xFF18181B.toInt())
        }

        paint.shader = LinearGradient(0f, 0f, 0f, floorY, wallTop, wallBot, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, floorY, paint)
        paint.shader = LinearGradient(0f, floorY, 0f, h, floorA, floorB, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, floorY, w, h, paint)
        paint.shader = null

        // Perspective floor tile lines
        strokePaint.color = 0x22FFFFFF
        strokePaint.strokeWidth = 2f
        for (i in 0..8) {
            val fx = w * (i / 8f)
            canvas.drawLine(w * 0.5f + (fx - w * 0.5f) * 0.65f, floorY, fx + (fx - w * 0.5f) * 0.45f, h, strokePaint)
        }
        // Baseboard skirting
        paint.color = 0x33000000
        canvas.drawRect(0f, floorY - 10f, w, floorY + 2f, paint)

        when (spec.roomId) {
            "HOME_GATE_BALCONY_01" -> drawGateStairsBalcony(canvas, w, h, floorY, unit, action, t)
            "HOME_DRAWING_02" -> drawDrawingRoom(canvas, w, h, floorY, unit, action, t)
            "HOME_DINING_03" -> drawDiningRoom(canvas, w, h, floorY, unit, action, t)
            "HOME_BEDROOM_04" -> drawBedroom(canvas, w, h, floorY, unit, action, t)
        }
    }

    private fun drawGateStairsBalcony(canvas: Canvas, w: Float, h: Float, floorY: Float, unit: Float, action: HomeActionTag, t: Float) {
        // Brick boundary pillars + wrought iron gate (animates open on DOOR_ACTION)
        val pillarW = unit * 0.08f
        val gateLeft = w * 0.14f
        val gateRight = w * 0.56f
        val gateTop = floorY - unit * 0.44f
        val openFrac = if (action == HomeActionTag.DOOR_ACTION) (0.35f + 0.35f * sin(t * 1.4f)).coerceIn(0f, 0.8f) else 0f

        paint.color = 0xFF9A3412.toInt()
        canvas.drawRect(gateLeft - pillarW, gateTop - 16f, gateLeft, floorY, paint)
        canvas.drawRect(gateRight, gateTop - 16f, gateRight + pillarW, floorY, paint)
        // Calling bell indicator with gentle ripple
        paint.color = 0xFFFDE047.toInt()
        canvas.drawCircle(gateRight + pillarW * 0.5f, floorY - unit * 0.25f, 9f, paint)
        if (action == HomeActionTag.DOOR_ACTION) {
            val pulseR = 12f + ((t * 28f) % 28f)
            strokePaint.color = Color.argb((255 - pulseR * 5).toInt().coerceIn(0, 200), 253, 224, 71)
            strokePaint.strokeWidth = 3f
            canvas.drawCircle(gateRight + pillarW * 0.5f, floorY - unit * 0.25f, pulseR, strokePaint)
        }

        // Sliding/swinging iron gate bars
        val gateW = (gateRight - gateLeft) * (1f - openFrac * 0.45f)
        paint.color = 0xFF1E293B.toInt()
        canvas.drawRect(gateLeft, gateTop, gateLeft + gateW, floorY - 4f, paint)
        strokePaint.color = 0xFF475569.toInt()
        strokePaint.strokeWidth = 4f
        val bars = 7
        for (i in 0..bars) {
            val bx = gateLeft + (gateW * i / bars)
            canvas.drawLine(bx, gateTop, bx, floorY - 4f, strokePaint)
        }
        // Decorative gold spear tops
        paint.color = 0xFFFBBF24.toInt()
        for (i in 1 until bars) {
            val bx = gateLeft + (gateW * i / bars)
            canvas.drawCircle(bx, gateTop - 6f, 5f, paint)
        }

        // Stairs & railing leading right-up
        paint.color = 0xFFCBD5E1.toInt()
        for (s in 0..4) {
            val sx = w * (0.64f + s * 0.055f)
            val sy = floorY - s * unit * 0.06f
            canvas.drawRect(sx, sy - unit * 0.06f, w * 0.96f, sy, paint)
        }
        strokePaint.color = 0xFF334155.toInt()
        strokePaint.strokeWidth = 5f
        canvas.drawLine(w * 0.64f, floorY - unit * 0.19f, w * 0.94f, floorY - unit * 0.44f, strokePaint)

        // Balcony railing & flower pots with swaying leaves
        val potX = w * 0.86f
        paint.color = 0xFFC2410C.toInt()
        canvas.drawRoundRect(potX - 20f, floorY - 38f, potX + 20f, floorY, 6f, 6f, paint)
        val sway = sin(t * 2f) * 4f
        paint.color = 0xFF16A34A.toInt()
        canvas.drawCircle(potX + sway, floorY - 52f, 18f, paint)
        paint.color = 0xFFF43F5E.toInt()
        canvas.drawCircle(potX + sway - 8f, floorY - 58f, 6f, paint)
        canvas.drawCircle(potX + sway + 9f, floorY - 54f, 6f, paint)

        // Shoe rack near stair base
        paint.color = 0xFF78350F.toInt()
        canvas.drawRoundRect(w * 0.61f, floorY - unit * 0.11f, w * 0.78f, floorY, 6f, 6f, paint)
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(w * 0.63f, floorY - unit * 0.09f, w * 0.69f, floorY - unit * 0.06f, 4f, 4f, paint)
        paint.color = 0xFFEF4444.toInt()
        canvas.drawRoundRect(w * 0.71f, floorY - unit * 0.09f, w * 0.76f, floorY - unit * 0.06f, 4f, 4f, paint)
    }

    private fun drawDrawingRoom(canvas: Canvas, w: Float, h: Float, floorY: Float, unit: Float, action: HomeActionTag, t: Float) {
        // Curtained window (left) — animated rain streaks on WINDOW_ACTION!
        val wx = w * 0.08f
        val wy = floorY - unit * 0.44f
        val ww = unit * 0.28f
        val wh = unit * 0.26f
        paint.color = if (action == HomeActionTag.WINDOW_ACTION) 0xFF1E3A8A.toInt() else 0xFF7DD3FC.toInt()
        canvas.drawRoundRect(wx, wy, wx + ww, wy + wh, 8f, 8f, paint)
        if (action == HomeActionTag.WINDOW_ACTION) {
            strokePaint.color = 0xAABAE6FD.toInt()
            strokePaint.strokeWidth = 2.5f
            for (r in 0..7) {
                val rx = wx + 12f + (r * (ww - 24f) / 7f)
                val ry = wy + ((t * 140f + r * 31f) % (wh - 16f))
                canvas.drawLine(rx, ry, rx - 5f, ry + 16f, strokePaint)
            }
        }
        // Moving curtains
        val sway = if (action == HomeActionTag.WINDOW_ACTION) sin(t * 2.5f) * 8f else 0f
        paint.color = 0xFF9F1239.toInt()
        canvas.drawRoundRect(wx - 10f, wy - 6f, wx + ww * 0.22f + sway, wy + wh + 26f, 8f, 8f, paint)
        canvas.drawRoundRect(wx + ww * 0.78f - sway, wy - 6f, wx + ww + 10f, wy + wh + 26f, 8f, 8f, paint)

        // Wall clock (center-top)
        val ckX = w * 0.50f
        val ckY = floorY - unit * 0.46f
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawCircle(ckX, ckY, unit * 0.048f, paint)
        strokePaint.color = 0xFFFBBF24.toInt()
        strokePaint.strokeWidth = 4f
        canvas.drawCircle(ckX, ckY, unit * 0.048f, strokePaint)
        val secAng = t * 1.2f
        strokePaint.color = 0xFF0F172A.toInt()
        strokePaint.strokeWidth = 3f
        canvas.drawLine(ckX, ckY, ckX + cos(secAng) * unit * 0.036f, ckY + sin(secAng) * unit * 0.036f, strokePaint)

        // Wall painting frame
        paint.color = 0xFF78350F.toInt()
        canvas.drawRoundRect(w * 0.62f, floorY - unit * 0.43f, w * 0.80f, floorY - unit * 0.27f, 6f, 6f, paint)
        paint.shader = LinearGradient(w * 0.63f, floorY - unit * 0.42f, w * 0.79f, floorY - unit * 0.28f, 0xFFF59E0B.toInt(), 0xFFBE123C.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(w * 0.635f, floorY - unit * 0.415f, w * 0.785f, floorY - unit * 0.285f, paint)
        paint.shader = null

        // Bookshelf (far right)
        ShopScenesRenderer.drawWallShelves(canvas, w * 0.83f, floorY - unit * 0.44f, w * 0.96f, floorY - 4f, 4, 0xFF451A03.toInt())

        // Cozy carpet under sofa
        paint.color = 0xFF7F1D1D.toInt()
        canvas.drawOval(w * 0.14f, floorY - 6f, w * 0.82f, floorY + unit * 0.09f, paint)
        strokePaint.color = 0xFFFBBF24.toInt()
        strokePaint.strokeWidth = 3f
        canvas.drawOval(w * 0.18f, floorY, w * 0.78f, floorY + unit * 0.075f, strokePaint)

        // 3-seater Sofa back cushion
        paint.color = 0xFF1D4ED8.toInt()
        canvas.drawRoundRect(w * 0.20f, floorY - unit * 0.21f, w * 0.70f, floorY - unit * 0.04f, 18f, 18f, paint)
        paint.color = 0xFF3B82F6.toInt()
        canvas.drawRoundRect(w * 0.22f, floorY - unit * 0.13f, w * 0.68f, floorY - unit * 0.02f, 14f, 14f, paint)
        // Accent throw pillows
        paint.color = 0xFFFBBF24.toInt()
        canvas.drawRoundRect(w * 0.23f, floorY - unit * 0.18f, w * 0.30f, floorY - unit * 0.10f, 10f, 10f, paint)
        canvas.drawRoundRect(w * 0.60f, floorY - unit * 0.18f, w * 0.67f, floorY - unit * 0.10f, 10f, 10f, paint)
    }

    private fun drawDiningRoom(canvas: Canvas, w: Float, h: Float, floorY: Float, unit: Float, action: HomeActionTag, t: Float) {
        // Refrigerator (left) — glows bright when opened on DINING_ACTION!
        paint.color = 0xFFE2E8F0.toInt()
        canvas.drawRoundRect(w * 0.06f, floorY - unit * 0.44f, w * 0.22f, floorY - 4f, 12f, 12f, paint)
        paint.color = 0xFFCBD5E1.toInt()
        canvas.drawRect(w * 0.06f, floorY - unit * 0.28f, w * 0.22f, floorY - unit * 0.27f, paint)
        if (action == HomeActionTag.DINING_ACTION) {
            paint.shader = RadialGradient(w * 0.20f, floorY - unit * 0.20f, unit * 0.16f, 0x77FEF08A, 0x00FEF08A, Shader.TileMode.CLAMP)
            canvas.drawCircle(w * 0.20f, floorY - unit * 0.20f, unit * 0.16f, paint)
            paint.shader = null
        }

        // Basin & mirror (center-right)
        paint.color = 0xFFBAE6FD.toInt()
        canvas.drawRoundRect(w * 0.64f, floorY - unit * 0.42f, w * 0.80f, floorY - unit * 0.22f, 10f, 10f, paint)
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawRoundRect(w * 0.63f, floorY - unit * 0.19f, w * 0.81f, floorY - unit * 0.13f, 8f, 8f, paint)
        canvas.drawRect(w * 0.70f, floorY - unit * 0.13f, w * 0.74f, floorY, paint)

        // Crockery cabinet / dinner wagon (far right)
        ShopScenesRenderer.drawWallShelves(canvas, w * 0.84f, floorY - unit * 0.42f, w * 0.96f, floorY - 4f, 3, 0xFF78350F.toInt())

        // Dining chairs tucked behind table
        paint.color = 0xFF451A03.toInt()
        for (i in 0..3) {
            val cx = w * (0.28f + i * 0.10f)
            canvas.drawRoundRect(cx, floorY - unit * 0.22f, cx + unit * 0.06f, floorY - unit * 0.04f, 8f, 8f, paint)
        }
    }

    private fun drawBedroom(canvas: Canvas, w: Float, h: Float, floorY: Float, unit: Float, action: HomeActionTag, t: Float) {
        // Wall AC unit blowing subtle cool arcs
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawRoundRect(w * 0.10f, floorY - unit * 0.50f, w * 0.34f, floorY - unit * 0.43f, 8f, 8f, paint)
        strokePaint.color = 0x55BAE6FD
        strokePaint.strokeWidth = 3f
        val wave = (t * 25f) % 24f
        canvas.drawLine(w * 0.14f, floorY - unit * 0.42f + wave, w * 0.30f, floorY - unit * 0.40f + wave, strokePaint)

        // Spinning ceiling fan
        val fanCx = w * 0.54f
        val fanCy = floorY - unit * 0.52f
        val bladeLen = unit * 0.11f * cos(t * 7f)
        strokePaint.color = 0xFFE2E8F0.toInt()
        strokePaint.strokeWidth = 6f
        canvas.drawLine(fanCx - bladeLen, fanCy, fanCx + bladeLen, fanCy, strokePaint)
        paint.color = 0xFFCBD5E1.toInt()
        canvas.drawCircle(fanCx, fanCy, 8f, paint)

        // Wooden Almirah / Wardrobe (left)
        paint.color = 0xFF78350F.toInt()
        canvas.drawRoundRect(w * 0.06f, floorY - unit * 0.40f, w * 0.26f, floorY - 4f, 10f, 10f, paint)
        strokePaint.color = 0xFF451A03.toInt()
        strokePaint.strokeWidth = 3f
        canvas.drawLine(w * 0.16f, floorY - unit * 0.39f, w * 0.16f, floorY - 6f, strokePaint)
        paint.color = 0xFFFBBF24.toInt()
        canvas.drawCircle(w * 0.145f, floorY - unit * 0.20f, 4f, paint)
        canvas.drawCircle(w * 0.175f, floorY - unit * 0.20f, 4f, paint)

        // Dressing table & mirror (right)
        paint.color = 0xFF92400E.toInt()
        canvas.drawRoundRect(w * 0.78f, floorY - unit * 0.18f, w * 0.94f, floorY - 4f, 8f, 8f, paint)
        paint.color = 0xFFBAE6FD.toInt()
        canvas.drawRoundRect(w * 0.80f, floorY - unit * 0.40f, w * 0.92f, floorY - unit * 0.19f, 10f, 10f, paint)

        // Double Bed headboard + pillows
        paint.color = 0xFF451A03.toInt()
        canvas.drawRoundRect(w * 0.32f, floorY - unit * 0.24f, w * 0.72f, floorY - unit * 0.08f, 14f, 14f, paint)
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawRoundRect(w * 0.36f, floorY - unit * 0.18f, w * 0.50f, floorY - unit * 0.12f, 10f, 10f, paint)
        canvas.drawRoundRect(w * 0.54f, floorY - unit * 0.18f, w * 0.68f, floorY - unit * 0.12f, 10f, 10f, paint)

        // Warm bedside table lamp glow
        val lx = w * 0.29f
        val ly = floorY - unit * 0.22f
        paint.shader = RadialGradient(lx, ly, 58f, 0x77FDE047, 0x00FDE047, Shader.TileMode.CLAMP)
        canvas.drawCircle(lx, ly, 58f, paint)
        paint.shader = null
        paint.color = 0xFFFDE047.toInt()
        path.reset()
        path.moveTo(lx - 14f, ly + 8f)
        path.lineTo(lx - 8f, ly - 10f)
        path.lineTo(lx + 8f, ly - 10f)
        path.lineTo(lx + 14f, ly + 8f)
        path.close()
        canvas.drawPath(path, paint)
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
            "HOME_DRAWING_02" -> {
                // Center tea table with cup & plate
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.28f, floorY - unit * 0.04f, w * 0.64f, floorY + unit * 0.06f, 0xFFD97706.toInt(), 0xFF78350F.toInt())
                paint.color = 0xFFFFFFFF.toInt()
                canvas.drawRoundRect(w * 0.36f, floorY - unit * 0.07f, w * 0.40f, floorY - unit * 0.03f, 4f, 4f, paint)
                canvas.drawRoundRect(w * 0.50f, floorY - unit * 0.06f, w * 0.56f, floorY - unit * 0.03f, 6f, 6f, paint)
                // Glowing LED TV screen corner silhouette when SOFA_ACTION
                if (action == HomeActionTag.SOFA_ACTION) {
                    paint.color = 0xFF0F172A.toInt()
                    canvas.drawRoundRect(w * 0.78f, floorY - unit * 0.05f, w * 0.96f, floorY + unit * 0.08f, 8f, 8f, paint)
                    paint.color = 0xFF38BDF8.toInt()
                    canvas.drawRect(w * 0.80f, floorY - unit * 0.03f, w * 0.94f, floorY + unit * 0.06f, paint)
                }
            }
            "HOME_DINING_03" -> {
                // Dining table filled with plates, bowls & water jug
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.16f, floorY - unit * 0.08f, w * 0.84f, floorY + unit * 0.06f, 0xFF92400E.toInt(), 0xFF451A03.toInt())
                for (i in 0..3) {
                    val px = w * (0.25f + i * 0.15f)
                    paint.color = 0xFFF8FAFC.toInt()
                    canvas.drawOval(px - 22f, floorY - unit * 0.075f, px + 22f, floorY - unit * 0.055f, paint)
                    paint.color = 0xFFF59E0B.toInt()
                    canvas.drawCircle(px, floorY - unit * 0.068f, 9f, paint)
                }
            }
            "HOME_BEDROOM_04" -> {
                // Mattress & folded blanket in foreground
                paint.color = 0xFF6366F1.toInt()
                canvas.drawRoundRect(w * 0.30f, floorY - unit * 0.09f, w * 0.74f, floorY + unit * 0.06f, 16f, 16f, paint)
                paint.color = 0xFF4338CA.toInt()
                canvas.drawRoundRect(w * 0.30f, floorY - unit * 0.01f, w * 0.74f, floorY + unit * 0.06f, 12f, 12f, paint)
            }
        }
    }
}
