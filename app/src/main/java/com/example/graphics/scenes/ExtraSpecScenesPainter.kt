package com.example.graphics.scenes

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 10 Extra 3D-styled Bangladeshi Environments covering Section 7 requirements:
 * Pond Ghat, Slum Area, Rooftop Terrace, Inside Bus/Train, Jail/Prison,
 * TV News Studio, Temple & Church, Village Fair (Mela), Wedding Community Hall,
 * and Polling Center.
 */
internal object ExtraSpecScenesPainter {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val rect = RectF()
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    fun draw(c: Canvas, w: Float, h: Float, id: WorldSceneId): Boolean {
        return when (id) {
            WorldSceneId.POND_GHAT -> { drawPondGhat(c, w, h); true }
            WorldSceneId.SLUM_AREA -> { drawSlumArea(c, w, h); true }
            WorldSceneId.ROOFTOP_TERRACE -> { drawRooftopTerrace(c, w, h); true }
            WorldSceneId.INSIDE_BUS_TRAIN -> { drawInsideBusTrain(c, w, h); true }
            WorldSceneId.JAIL_PRISON -> { drawJailPrison(c, w, h); true }
            WorldSceneId.TV_NEWS_STUDIO -> { drawTvNewsStudio(c, w, h); true }
            WorldSceneId.TEMPLE_CHURCH -> { drawTempleChurch(c, w, h); true }
            WorldSceneId.VILLAGE_FAIR_MELA -> { drawVillageFair(c, w, h); true }
            WorldSceneId.WEDDING_COMMUNITY_HALL -> { drawWeddingHall(c, w, h); true }
            WorldSceneId.POLLING_CENTER_SCENE -> { drawPollingCenter(c, w, h); true }
            else -> false
        }
    }

    private fun drawPondGhat(c: Canvas, w: Float, h: Float) {
        ScenePrimitives.sky(c, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFF7DD3FC.toInt(), 0xFFFEF3C7.toInt()))
        ScenePrimitives.sun(c, w * 0.78f, h * 0.20f, min(w, h) * 0.065f, 0xFFFEF08A.toInt(), 0x55FDE047)
        ScenePrimitives.clouds(c, w, h, 0xEEFFFFFF.toInt(), 3)
        // Lush far tree line
        p.color = 0xFF15803D.toInt()
        for (i in 0..8) {
            c.drawCircle(w * (i / 8f), h * 0.44f, min(w, h) * (0.08f + (i % 2) * 0.025f), p)
        }
        // Calm pond water with reflections
        p.shader = LinearGradient(0f, h * 0.48f, 0f, h, intArrayOf(0xFF0284C7.toInt(), 0xFF0F766E.toInt(), 0xFF082F49.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, h * 0.48f, w, h, p); p.shader = null
        // Water lily pads
        for (i in 0..5) {
            val lx = w * (0.48f + i * 0.09f)
            val ly = h * (0.58f + (i % 3) * 0.09f)
            p.color = 0xFF16A34A.toInt()
            c.drawOval(RectF(lx - 26f, ly - 10f, lx + 26f, ly + 10f), p)
            if (i % 2 == 0) {
                p.color = 0xFFF472B6.toInt()
                c.drawCircle(lx, ly - 6f, 8f, p)
            }
        }
        // Concrete/brick stepped ghat descending into the pond
        for (s in 0..5) {
            val sy = h * 0.48f + s * h * 0.055f
            val sw = w * (0.36f + s * 0.045f)
            p.color = if (s % 2 == 0) 0xFFCBD5E1.toInt() else 0xFF94A3B8.toInt()
            c.drawRoundRect(RectF(0f, sy, sw, sy + h * 0.045f), 6f, 6f, p)
            stroke.color = 0xFF475569.toInt(); stroke.strokeWidth = 2f
            c.drawRect(0f, sy, sw, sy + h * 0.045f, stroke)
        }
        // Bamboo / coconut trees on right bank
        ScenePrimitives.palmTree(c, w * 0.90f, h * 0.56f, h * 0.36f, leafColor = 0xFF14532D.toInt())
    }

    private fun drawSlumArea(c: Canvas, w: Float, h: Float) {
        ScenePrimitives.sky(c, w, h, intArrayOf(0xFF64748B.toInt(), 0xFF94A3B8.toInt(), 0xFFCBD5E1.toInt()))
        // Narrow alley ground
        p.shader = LinearGradient(0f, h * 0.58f, 0f, h, intArrayOf(0xFF57534E.toInt(), 0xFF292524.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, h * 0.58f, w, h, p); p.shader = null
        // Tight row of tin-shed shanties
        val wallColors = intArrayOf(0xFF9CA3AF.toInt(), 0xFF78716C.toInt(), 0xFF6B7280.toInt(), 0xFFB45309.toInt(), 0xFF0E7490.toInt())
        val roofColors = intArrayOf(0xFF475569.toInt(), 0xFF7C2D12.toInt(), 0xFF334155.toInt(), 0xFF64748B.toInt(), 0xFF3F3F46.toInt())
        val bw = w / 5f
        for (i in 0..4) {
            val x = i * bw
            val topY = h * (0.30f + (i % 2) * 0.06f)
            p.color = wallColors[i]
            c.drawRect(x + 2f, topY, x + bw - 2f, h * 0.62f, p)
            // Slanted corrugated tin roof
            p.color = roofColors[i]
            path.reset()
            path.moveTo(x - 6f, topY + 6f); path.lineTo(x + bw * 0.5f, topY - 26f); path.lineTo(x + bw + 6f, topY + 6f); path.close()
            c.drawPath(path, p)
            // Dark doorway
            p.color = 0xFF1C1917.toInt()
            c.drawRect(x + bw * 0.30f, topY + 46f, x + bw * 0.70f, h * 0.62f, p)
        }
        // Clothesline strung across
        stroke.color = 0xFF0F172A.toInt(); stroke.strokeWidth = 2.5f
        c.drawLine(0f, h * 0.24f, w, h * 0.28f, stroke)
        val clothColors = intArrayOf(0xFFEF4444.toInt(), 0xFFFACC15.toInt(), 0xFF22C55E.toInt(), 0xFF3B82F6.toInt(), 0xFFEC4899.toInt())
        for (i in 0..5) {
            val cx = w * (0.10f + i * 0.16f)
            p.color = clothColors[i % clothColors.size]
            c.drawRoundRect(RectF(cx - 14f, h * 0.26f, cx + 14f, h * 0.35f), 4f, 4f, p)
        }
    }

    private fun drawRooftopTerrace(c: Canvas, w: Float, h: Float) {
        ScenePrimitives.sky(c, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF38BDF8.toInt(), 0xFFFDE68A.toInt()))
        ScenePrimitives.sun(c, w * 0.22f, h * 0.22f, min(w, h) * 0.06f, 0xFFFFFBEB.toInt(), 0x55FDE047)
        // Distant city skyline behind railing
        for (i in 0..10) {
            val bx = i * (w / 10f)
            val bh = h * (0.18f + (i * 37 % 5) * 0.045f)
            p.color = if (i % 2 == 0) 0xFF334155.toInt() else 0xFF475569.toInt()
            c.drawRect(bx, h * 0.50f - bh, bx + w / 10f - 4f, h * 0.54f, p)
            p.color = 0xAAFEF08A.toInt()
            for (wy in 0..3) {
                for (wx in 0..1) {
                    c.drawRect(bx + 10f + wx * 18f, h * 0.50f - bh + 12f + wy * 20f, bx + 20f + wx * 18f, h * 0.50f - bh + 22f + wy * 20f, p)
                }
            }
        }
        // Water tank & parapet wall
        p.color = 0xFF0284C7.toInt()
        c.drawRoundRect(RectF(w * 0.76f, h * 0.34f, w * 0.90f, h * 0.54f), 14f, 14f, p)
        p.color = 0xFFE2E8F0.toInt()
        c.drawRect(0f, h * 0.50f, w, h * 0.58f, p)
        // Tiled terrace floor
        p.shader = LinearGradient(0f, h * 0.58f, 0f, h, intArrayOf(0xFF94A3B8.toInt(), 0xFF64748B.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, h * 0.58f, w, h, p); p.shader = null
        // Potted rooftop plants
        for (px in listOf(0.10f, 0.24f, 0.86f)) {
            p.color = 0xFFB45309.toInt()
            c.drawRoundRect(RectF(w * px - 18f, h * 0.55f, w * px + 18f, h * 0.62f), 6f, 6f, p)
            p.color = 0xFF16A34A.toInt()
            c.drawCircle(w * px, h * 0.52f, 22f, p)
        }
    }

    private fun drawInsideBusTrain(c: Canvas, w: Float, h: Float) {
        // Cabin ceiling & wall shell
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF1E3A8A.toInt(), 0xFF334155.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Row of bright moving-sky windows
        for (i in 0..3) {
            val wx = w * (0.05f + i * 0.23f)
            val wy = h * 0.16f
            val ww = w * 0.20f
            val wh = h * 0.30f
            p.shader = LinearGradient(wx, wy, wx, wy + wh, intArrayOf(0xFF38BDF8.toInt(), 0xFFDCFCE7.toInt(), 0xFF16A34A.toInt()), null, Shader.TileMode.CLAMP)
            c.drawRoundRect(RectF(wx, wy, wx + ww, wy + wh), 14f, 14f, p); p.shader = null
            stroke.color = 0xFFE2E8F0.toInt(); stroke.strokeWidth = 5f
            c.drawRoundRect(RectF(wx, wy, wx + ww, wy + wh), 14f, 14f, stroke)
        }
        // Overhead grab rail & hanging straps
        stroke.color = 0xFFCBD5E1.toInt(); stroke.strokeWidth = 6f
        c.drawLine(0f, h * 0.12f, w, h * 0.12f, stroke)
        for (i in 0..6) {
            val sx = w * (0.10f + i * 0.13f)
            c.drawLine(sx, h * 0.12f, sx, h * 0.22f, stroke)
            c.drawCircle(sx, h * 0.235f, 10f, stroke)
        }
        // Blue passenger seats on both sides + central aisle
        p.color = 0xFF1D4ED8.toInt()
        c.drawRoundRect(RectF(w * 0.04f, h * 0.56f, w * 0.32f, h * 0.84f), 16f, 16f, p)
        c.drawRoundRect(RectF(w * 0.68f, h * 0.56f, w * 0.96f, h * 0.84f), 16f, 16f, p)
        p.color = 0xFF475569.toInt()
        c.drawRect(w * 0.34f, h * 0.64f, w * 0.66f, h, p)
    }

    private fun drawJailPrison(c: Canvas, w: Float, h: Float) {
        // Dark concrete cell walls & cold floor
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF1E293B.toInt(), 0xFF334155.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // High barred window casting cold beam
        p.color = 0xFF0284C7.toInt()
        c.drawRect(w * 0.36f, h * 0.10f, w * 0.64f, h * 0.26f, p)
        p.shader = RadialGradient(w * 0.5f, h * 0.18f, w * 0.45f, intArrayOf(0x44BAE6FD, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h * 0.72f, p); p.shader = null
        // Signboard
        p.color = 0xFF7F1D1D.toInt()
        c.drawRoundRect(RectF(w * 0.28f, h * 0.29f, w * 0.72f, h * 0.36f), 10f, 10f, p)
        textPaint.color = Color.WHITE; textPaint.textSize = min(w, h) * 0.036f
        c.drawText("হাজতখানা • JAIL CELL", w * 0.5f, h * 0.335f, textPaint)
        // Heavy vertical iron prison bars
        p.color = 0xFF090D16.toInt()
        val barCount = 11
        for (i in 0..barCount) {
            val bx = w * (i / barCount.toFloat())
            c.drawRect(bx - 6f, h * 0.04f, bx + 6f, h * 0.90f, p)
        }
        c.drawRect(0f, h * 0.38f, w, h * 0.41f, p)
        c.drawRect(0f, h * 0.76f, w, h * 0.79f, p)
    }

    private fun drawTvNewsStudio(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF0B1120.toInt(), 0xFF1E3A8A.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Glowing studio LED strips
        p.color = 0xFF38BDF8.toInt()
        c.drawRect(0f, h * 0.14f, w, h * 0.155f, p)
        p.color = 0xFFEF4444.toInt()
        c.drawRect(0f, h * 0.52f, w, h * 0.54f, p)
        // Giant world-map broadcast screen
        p.color = 0xFF0C4A6E.toInt()
        c.drawRoundRect(RectF(w * 0.10f, h * 0.18f, w * 0.90f, h * 0.49f), 16f, 16f, p)
        stroke.color = 0xFF38BDF8.toInt(); stroke.strokeWidth = 4f
        c.drawRoundRect(RectF(w * 0.10f, h * 0.18f, w * 0.90f, h * 0.49f), 16f, 16f, stroke)
        // LIVE badge
        p.color = 0xFFDC2626.toInt()
        c.drawRoundRect(RectF(w * 0.14f, h * 0.21f, w * 0.28f, h * 0.27f), 8f, 8f, p)
        textPaint.color = Color.WHITE; textPaint.textSize = min(w, h) * 0.030f
        c.drawText("● LIVE NEWS", w * 0.21f, h * 0.252f, textPaint)
        // Glossy curved news anchor desk
        p.shader = LinearGradient(0f, h * 0.62f, 0f, h * 0.85f, intArrayOf(0xFF1D4ED8.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRoundRect(RectF(w * 0.12f, h * 0.62f, w * 0.88f, h * 0.86f), 28f, 28f, p); p.shader = null
        stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 3f
        c.drawLine(w * 0.18f, h * 0.68f, w * 0.82f, h * 0.68f, stroke)
    }

    private fun drawTempleChurch(c: Canvas, w: Float, h: Float) {
        ScenePrimitives.sky(c, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFFDE68A.toInt(), 0xFFFED7AA.toInt()))
        ScenePrimitives.sun(c, w * 0.50f, h * 0.20f, min(w, h) * 0.07f, 0xFFFFFBEB.toInt(), 0x55FDBA74)
        // Warm stone courtyard
        p.color = 0xFFD6D3D1.toInt()
        c.drawRect(0f, h * 0.62f, w, h, p)
        // Left: Traditional terracotta Temple shikhara tower
        val tx = w * 0.28f
        p.color = 0xFFC2410C.toInt()
        c.drawRect(tx - w * 0.13f, h * 0.40f, tx + w * 0.13f, h * 0.64f, p)
        path.reset()
        path.moveTo(tx - w * 0.15f, h * 0.40f); path.lineTo(tx, h * 0.14f); path.lineTo(tx + w * 0.15f, h * 0.40f); path.close()
        c.drawPath(path, p)
        p.color = 0xFFFACC15.toInt()
        c.drawCircle(tx, h * 0.13f, 10f, p)
        // Arch doorway
        p.color = 0xFF431407.toInt()
        c.drawRoundRect(RectF(tx - w * 0.045f, h * 0.49f, tx + w * 0.045f, h * 0.64f), 20f, 20f, p)
        // Right: Serene white Church steeple with cross
        val cx = w * 0.72f
        p.color = 0xFFF8FAFC.toInt()
        c.drawRect(cx - w * 0.12f, h * 0.36f, cx + w * 0.12f, h * 0.64f, p)
        p.color = 0xFF991B1B.toInt()
        path.reset()
        path.moveTo(cx - w * 0.14f, h * 0.36f); path.lineTo(cx, h * 0.16f); path.lineTo(cx + w * 0.14f, h * 0.36f); path.close()
        c.drawPath(path, p)
        // Cross on spire
        stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 5f
        c.drawLine(cx, h * 0.08f, cx, h * 0.16f, stroke)
        c.drawLine(cx - 12f, h * 0.11f, cx + 12f, h * 0.11f, stroke)
        // Stained glass arch window
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(cx - w * 0.035f, h * 0.45f, cx + w * 0.035f, h * 0.64f), 18f, 18f, p)
    }

    private fun drawVillageFair(c: Canvas, w: Float, h: Float) {
        ScenePrimitives.sky(c, w, h, intArrayOf(0xFF1E1B4B.toInt(), 0xFF6D28D9.toInt(), 0xFFF59E0B.toInt()))
        // Festive ground
        p.color = 0xFF3F3F46.toInt()
        c.drawRect(0f, h * 0.64f, w, h, p)
        // Giant glowing Ferris wheel (নাগরদোলা)
        val fx = w * 0.50f; val fy = h * 0.38f; val fr = min(w, h) * 0.24f
        stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 5f
        c.drawCircle(fx, fy, fr, stroke)
        c.drawCircle(fx, fy, fr * 0.72f, stroke)
        for (i in 0..7) {
            val a = i * (Math.PI / 4.0)
            val gx = fx + (cos(a) * fr).toFloat()
            val gy = fy + (sin(a) * fr).toFloat()
            stroke.color = 0xAAFEF08A.toInt(); stroke.strokeWidth = 2.5f
            c.drawLine(fx, fy, gx, gy, stroke)
            p.color = if (i % 2 == 0) 0xFFEF4444.toInt() else 0xFF22C55E.toInt()
            c.drawRoundRect(RectF(gx - 12f, gy - 8f, gx + 12f, gy + 12f), 5f, 5f, p)
        }
        // Colorful bunting lights across sky
        val bulbColors = intArrayOf(0xFFFACC15.toInt(), 0xFFEF4444.toInt(), 0xFF22C55E.toInt(), 0xFF38BDF8.toInt(), 0xFFEC4899.toInt())
        for (i in 0..14) {
            val bx = w * (i / 14f)
            val by = h * 0.16f + sin(i * 0.7f) * 14f
            p.color = bulbColors[i % bulbColors.size]
            c.drawCircle(bx, by, 7f, p)
        }
        // Toy/flute fair stalls on left & right
        for (sx in listOf(0.06f, 0.70f)) {
            p.color = 0xFFFEF3C7.toInt()
            c.drawRect(w * sx, h * 0.50f, w * (sx + 0.24f), h * 0.68f, p)
            p.color = 0xFFDC2626.toInt()
            c.drawRoundRect(RectF(w * (sx - 0.02f), h * 0.45f, w * (sx + 0.26f), h * 0.52f), 10f, 10f, p)
        }
    }

    private fun drawWeddingHall(c: Canvas, w: Float, h: Float) {
        ScenePrimitives.sky(c, w, h, intArrayOf(0xFF450A0A.toInt(), 0xFF881337.toInt(), 0xFF1F2937.toInt()))
        // Golden marquee drapes
        p.color = 0xFFFDE68A.toInt()
        for (i in 0..5) {
            val x = i * (w / 6f)
            c.drawArc(RectF(x - 10f, 0f, x + w / 6f + 10f, h * 0.22f), 0f, 180f, true, p)
        }
        // Glowing fairy-light curtains
        for (i in 0..16) {
            val lx = w * (i / 16f)
            stroke.color = 0x55FEF08A; stroke.strokeWidth = 2f
            c.drawLine(lx, 0f, lx, h * 0.60f, stroke)
            for (j in 1..4) {
                p.color = if ((i + j) % 2 == 0) 0xFFFACC15.toInt() else 0xFFFFE4E6.toInt()
                c.drawCircle(lx, h * (j * 0.12f), 4f, p)
            }
        }
        // Grand floral wedding stage
        p.color = 0xFF9F1239.toInt()
        c.drawRect(w * 0.14f, h * 0.58f, w * 0.86f, h * 0.72f, p)
        // Red carpet aisle
        p.color = 0xFFDC2626.toInt()
        c.drawRect(w * 0.34f, h * 0.72f, w * 0.66f, h, p)
        // Floral arch & royal sofa
        stroke.color = 0xFFF472B6.toInt(); stroke.strokeWidth = 18f
        c.drawArc(RectF(w * 0.24f, h * 0.24f, w * 0.76f, h * 0.76f), 180f, 180f, false, stroke)
        p.color = 0xFFFACC15.toInt()
        c.drawRoundRect(RectF(w * 0.36f, h * 0.48f, w * 0.64f, h * 0.60f), 14f, 14f, p)
    }

    private fun drawPollingCenter(c: Canvas, w: Float, h: Float) {
        ScenePrimitives.sky(c, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFFBAE6FD.toInt(), 0xFFE2E8F0.toInt()))
        // School/Polling building facade
        p.color = 0xFFF8FAFC.toInt()
        c.drawRect(w * 0.06f, h * 0.26f, w * 0.94f, h * 0.62f, p)
        p.color = 0xFF065F46.toInt()
        c.drawRoundRect(RectF(w * 0.18f, h * 0.19f, w * 0.82f, h * 0.28f), 12f, 12f, p)
        textPaint.color = Color.WHITE; textPaint.textSize = min(w, h) * 0.036f
        c.drawText("ভোটকেন্দ্র • POLLING CENTER", w * 0.5f, h * 0.248f, textPaint)
        // Blue voting booth & ballot box
        p.color = 0xFF1E3A8A.toInt()
        c.drawRect(w * 0.14f, h * 0.40f, w * 0.36f, h * 0.62f, p)
        p.color = 0x9938BDF8.toInt()
        c.drawRoundRect(RectF(w * 0.44f, h * 0.46f, w * 0.58f, h * 0.62f), 8f, 8f, p)
        p.color = 0xFF64748B.toInt()
        c.drawRect(0f, h * 0.62f, w, h, p)
    }
}
