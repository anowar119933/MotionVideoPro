package com.example.graphics.politics.bd_party_symbols

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.graphics.politics.PoliticsAssetId
import kotlin.math.cos
import kotlin.math.sin

/**
 * Folder 4: bd_party_symbols/
 * Neutral, clean vector drawings of official Bangladesh Election Commission symbols
 * for educational, news, and analytical video content.
 */
object BdPartySymbolsRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val r = RectF()
    private val path = Path()

    fun drawBoxedGlyph(canvas: Canvas, id: PoliticsAssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        val s = radius * 0.90f
        return when (id) {
            PoliticsAssetId.SYM_BNP_PADDY -> { drawPaddySheaf(canvas, s, t); true }
            PoliticsAssetId.SYM_AL_BOAT -> { drawBoat(canvas, s, t); true }
            PoliticsAssetId.SYM_JAMAAT_SCALE -> { drawScale(canvas, s); true }
            PoliticsAssetId.SYM_JP_PLOUGH -> { drawPlough(canvas, s); true }
            PoliticsAssetId.SYM_IAB_HANDFAN -> { drawHandFan(canvas, s, t); true }
            PoliticsAssetId.SYM_NCP_SHAPLA -> { drawShapla(canvas, s, t); true }
            PoliticsAssetId.SYM_GOP_TRUCK -> { drawTruck(canvas, s); true }
            PoliticsAssetId.SYM_LDP_UMBRELLA -> { drawUmbrella(canvas, s); true }
            PoliticsAssetId.SYM_CPB_SICKLE -> { drawSickle(canvas, s); true }
            PoliticsAssetId.SYM_JASOD_TORCH -> { drawTorch(canvas, s, t); true }
            else -> false
        }
    }

    private fun drawPaddySheaf(c: Canvas, s: Float, t: Float) {
        val sway = sin(t * 2.8f) * 3f
        c.save()
        c.rotate(sway)
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.2f)
        // Center + flanking stalks
        c.drawLine(0f, s * 0.72f, 0f, -s * 0.68f, sp)
        c.drawLine(0f, s * 0.44f, -s * 0.34f, -s * 0.50f, sp)
        c.drawLine(0f, s * 0.44f, s * 0.34f, -s * 0.50f, sp)
        c.drawLine(0f, s * 0.56f, -s * 0.52f, -s * 0.24f, sp)
        c.drawLine(0f, s * 0.56f, s * 0.52f, -s * 0.24f, sp)
        // Golden grain kernels
        p.color = 0xFFFACC15.toInt()
        for (y in -3..0) {
            val yy = y * s * 0.16f - s * 0.10f
            c.drawOval(RectF(-s * 0.14f, yy - s * 0.05f, s * 0.14f, yy + s * 0.05f), p)
        }
        for (ang in listOf(-26f, 26f)) {
            c.save()
            c.rotate(ang)
            for (y in -2..0) {
                val yy = y * s * 0.18f - s * 0.18f
                c.drawOval(RectF(-s * 0.12f, yy - s * 0.045f, s * 0.12f, yy + s * 0.045f), p)
            }
            c.restore()
        }
        // Tie band
        p.color = 0xFF16A34A.toInt()
        c.drawRoundRect(RectF(-s * 0.16f, s * 0.28f, s * 0.16f, s * 0.40f), s * 0.04f, s * 0.04f, p)
        c.restore()
    }

    private fun drawBoat(c: Canvas, s: Float, t: Float) {
        val bob = sin(t * 2.5f) * s * 0.04f
        c.save()
        c.translate(0f, bob)
        // Hull (classic Bangladeshi wooden boat)
        p.color = 0xFFF8FAFC.toInt()
        path.reset()
        path.moveTo(-s * 0.84f, -s * 0.08f)
        path.quadTo(0f, s * 0.08f, s * 0.84f, -s * 0.08f)
        path.quadTo(s * 0.56f, s * 0.50f, 0f, s * 0.50f)
        path.quadTo(-s * 0.56f, s * 0.50f, -s * 0.84f, -s * 0.08f)
        path.close()
        c.drawPath(path, p)
        // Canopy (chhoi)
        p.color = 0xFF1E293B.toInt()
        c.drawArc(RectF(-s * 0.42f, -s * 0.34f, s * 0.42f, s * 0.12f), 180f, 180f, true, p)
        // Water ripple lines
        sp.color = 0xFF38BDF8.toInt()
        sp.strokeWidth = (s * 0.06f).coerceAtLeast(2f)
        c.drawLine(-s * 0.68f, s * 0.62f, s * 0.68f, s * 0.62f, sp)
        c.restore()
    }

    private fun drawScale(c: Canvas, s: Float) {
        p.color = Color.WHITE
        c.drawRect(-s * 0.06f, -s * 0.56f, s * 0.06f, s * 0.58f, p)
        c.drawRoundRect(RectF(-s * 0.38f, s * 0.52f, s * 0.38f, s * 0.66f), s * 0.05f, s * 0.05f, p)
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.4f)
        c.drawLine(-s * 0.64f, -s * 0.44f, s * 0.64f, -s * 0.44f, sp)
        sp.strokeWidth = (s * 0.045f).coerceAtLeast(1.4f)
        c.drawLine(-s * 0.60f, -s * 0.44f, -s * 0.76f, s * 0.18f, sp)
        c.drawLine(-s * 0.60f, -s * 0.44f, -s * 0.44f, s * 0.18f, sp)
        c.drawLine(s * 0.60f, -s * 0.44f, s * 0.44f, s * 0.18f, sp)
        c.drawLine(s * 0.60f, -s * 0.44f, s * 0.76f, s * 0.18f, sp)
        c.drawArc(RectF(-s * 0.84f, s * 0.04f, -s * 0.36f, s * 0.38f), 0f, 180f, true, p)
        c.drawArc(RectF(s * 0.36f, s * 0.04f, s * 0.84f, s * 0.38f), 0f, 180f, true, p)
    }

    private fun drawPlough(c: Canvas, s: Float) {
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.11f).coerceAtLeast(3f)
        // Main beam
        c.drawLine(-s * 0.68f, -s * 0.28f, s * 0.56f, s * 0.38f, sp)
        // Handle
        c.drawLine(-s * 0.44f, -s * 0.58f, -s * 0.44f, s * 0.46f, sp)
        // Blade tip
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.66f, s * 0.44f)
        path.lineTo(s * 0.12f, s * 0.44f)
        path.lineTo(s * 0.34f, s * 0.64f)
        path.lineTo(-s * 0.36f, s * 0.64f)
        path.close()
        c.drawPath(path, p)
    }

    private fun drawHandFan(c: Canvas, s: Float, t: Float) {
        val wave = sin(t * 5f) * 10f
        c.save()
        c.translate(0f, s * 0.12f)
        c.rotate(wave)
        // Woven fan body
        p.color = 0xFFFDE68A.toInt()
        r.set(-s * 0.52f, -s * 0.70f, s * 0.52f, s * 0.18f)
        c.drawRoundRect(r, s * 0.22f, s * 0.22f, p)
        // Woven diagonal grid lines
        sp.color = 0xFFB45309.toInt()
        sp.strokeWidth = (s * 0.04f).coerceAtLeast(1.4f)
        c.drawLine(-s * 0.34f, -s * 0.56f, s * 0.34f, s * 0.04f, sp)
        c.drawLine(s * 0.34f, -s * 0.56f, -s * 0.34f, s * 0.04f, sp)
        // Handle
        p.color = 0xFF92400E.toInt()
        c.drawRoundRect(RectF(-s * 0.09f, s * 0.10f, s * 0.09f, s * 0.64f), s * 0.05f, s * 0.05f, p)
        c.restore()
    }

    private fun drawShapla(c: Canvas, s: Float, t: Float) {
        val bloom = 1f + sin(t * 3f) * 0.05f
        c.save()
        c.scale(bloom, bloom)
        // Green lily pad base
        p.color = 0xFF22C55E.toInt()
        c.drawOval(RectF(-s * 0.74f, s * 0.24f, s * 0.74f, s * 0.58f), p)
        // Petals radiating up
        p.color = Color.WHITE
        val angles = listOf(-48f, -24f, 0f, 24f, 48f)
        for (a in angles) {
            c.save()
            c.translate(0f, s * 0.28f)
            c.rotate(a)
            path.reset()
            path.moveTo(0f, 0f)
            path.quadTo(-s * 0.20f, -s * 0.42f, 0f, -s * 0.80f)
            path.quadTo(s * 0.20f, -s * 0.42f, 0f, 0f)
            path.close()
            c.drawPath(path, p)
            c.restore()
        }
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(0f, s * 0.18f, s * 0.14f, p)
        c.restore()
    }

    private fun drawTruck(c: Canvas, s: Float) {
        // Cargo body
        p.color = 0xFFF8FAFC.toInt()
        c.drawRoundRect(RectF(-s * 0.78f, -s * 0.34f, s * 0.18f, s * 0.28f), s * 0.06f, s * 0.06f, p)
        // Cab
        p.color = 0xFF38BDF8.toInt()
        path.reset()
        path.moveTo(s * 0.18f, -s * 0.22f)
        path.lineTo(s * 0.54f, -s * 0.22f)
        path.lineTo(s * 0.76f, s * 0.02f)
        path.lineTo(s * 0.76f, s * 0.28f)
        path.lineTo(s * 0.18f, s * 0.28f)
        path.close()
        c.drawPath(path, p)
        // Windshield
        p.color = 0xFF0F172A.toInt()
        c.drawRect(s * 0.32f, -s * 0.12f, s * 0.58f, s * 0.04f, p)
        // Wheels
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(-s * 0.44f, s * 0.34f, s * 0.18f, p)
        c.drawCircle(s * 0.44f, s * 0.34f, s * 0.18f, p)
        p.color = 0xFFCBD5E1.toInt()
        c.drawCircle(-s * 0.44f, s * 0.34f, s * 0.08f, p)
        c.drawCircle(s * 0.44f, s * 0.34f, s * 0.08f, p)
    }

    private fun drawUmbrella(c: Canvas, s: Float) {
        p.color = Color.WHITE
        c.drawArc(RectF(-s * 0.74f, -s * 0.58f, s * 0.74f, s * 0.48f), 180f, 180f, true, p)
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.09f).coerceAtLeast(2.6f)
        c.drawLine(0f, -s * 0.05f, 0f, s * 0.50f, sp)
        c.drawArc(RectF(-s * 0.26f, s * 0.36f, 0f, s * 0.64f), 0f, 180f, false, sp)
        // Scallop tips
        sp.color = 0xFF1E3A8A.toInt()
        sp.strokeWidth = (s * 0.04f).coerceAtLeast(1.4f)
        c.drawLine(-s * 0.28f, -s * 0.06f, 0f, -s * 0.58f, sp)
        c.drawLine(s * 0.28f, -s * 0.06f, 0f, -s * 0.58f, sp)
    }

    private fun drawSickle(c: Canvas, s: Float) {
        // Curved crescent blade
        p.color = 0xFFF1F5F9.toInt()
        path.reset()
        path.moveTo(-s * 0.16f, s * 0.24f)
        path.cubicTo(s * 0.74f, s * 0.26f, s * 0.76f, -s * 0.74f, -s * 0.26f, -s * 0.60f)
        path.cubicTo(s * 0.44f, -s * 0.50f, s * 0.44f, s * 0.06f, -s * 0.16f, s * 0.08f)
        path.close()
        c.drawPath(path, p)
        // Handle
        p.color = 0xFFEF4444.toInt()
        c.save()
        c.translate(-s * 0.22f, s * 0.22f)
        c.rotate(38f)
        c.drawRoundRect(RectF(-s * 0.10f, -s * 0.06f, s * 0.10f, s * 0.52f), s * 0.05f, s * 0.05f, p)
        c.restore()
    }

    private fun drawTorch(c: Canvas, s: Float, t: Float) {
        val flick = sin(t * 9f) * s * 0.06f
        // Torch handle
        p.color = 0xFFCBD5E1.toInt()
        path.reset()
        path.moveTo(-s * 0.22f, -s * 0.04f)
        path.lineTo(s * 0.22f, -s * 0.04f)
        path.lineTo(s * 0.10f, s * 0.72f)
        path.lineTo(-s * 0.10f, s * 0.72f)
        path.close()
        c.drawPath(path, p)
        // Outer flame
        p.color = 0xFFF97316.toInt()
        path.reset()
        path.moveTo(0f, -s * 0.78f + flick)
        path.quadTo(s * 0.36f, -s * 0.32f, 0f, -s * 0.02f)
        path.quadTo(-s * 0.36f, -s * 0.32f, 0f, -s * 0.78f + flick)
        path.close()
        c.drawPath(path, p)
        // Inner bright flame
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(0f, -s * 0.24f + flick * 0.5f, s * 0.14f, p)
    }
}
