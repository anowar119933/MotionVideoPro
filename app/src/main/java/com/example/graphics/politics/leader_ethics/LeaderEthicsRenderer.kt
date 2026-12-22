package com.example.graphics.politics.leader_ethics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.politics.PoliticsAssetId
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import kotlin.math.sin

/**
 * Folder 3: leader_ethics/
 * 7 ethics & leadership virtue icons: Honesty, Anti-Corruption, Justice,
 * Patriotism, Sacrifice/Service, Keeping Promises, and Humility.
 */
object LeaderEthicsRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val r = RectF()
    private val path = Path()

    fun drawBoxedGlyph(canvas: Canvas, id: PoliticsAssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        return when (id) {
            PoliticsAssetId.ETHIC_HONESTY -> { drawHonestyDiamond(canvas, 0f, 0f, radius * 0.92f, t); true }
            PoliticsAssetId.ETHIC_ANTI_CORRUPTION -> { drawAntiCorruption(canvas, 0f, 0f, radius * 0.92f); true }
            PoliticsAssetId.ETHIC_JUSTICE_EQUALITY -> { drawJusticeScale(canvas, 0f, 0f, radius * 0.92f, t); true }
            PoliticsAssetId.ETHIC_PATRIOTISM -> { drawPatriotism(canvas, 0f, 0f, radius * 0.92f, t); true }
            PoliticsAssetId.ETHIC_SACRIFICE_SERVICE -> { drawServiceHeart(canvas, 0f, 0f, radius * 0.92f, t); true }
            PoliticsAssetId.ETHIC_KEEPING_PROMISE -> { drawPromiseHandshake(canvas, 0f, 0f, radius * 0.92f); true }
            PoliticsAssetId.ETHIC_HUMILITY -> { drawHumility(canvas, 0f, 0f, radius * 0.92f); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: PoliticsAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            PoliticsAssetId.ETHIC_ANTI_CORRUPTION -> "দুর্নীতি ও ঘুষকে না বলুন"
            PoliticsAssetId.ETHIC_PATRIOTISM -> "দেশপ্রেম ও মাতৃভূমির সেবা"
            PoliticsAssetId.ETHIC_HUMILITY -> "নিরহংকার ও সাধারণ জীবন"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFF0F766E.toInt(), 0xFF042F2E.toInt(), 0xFFFDE047.toInt(), tf, label)
        val cx = bounds.centerX() - bounds.width() * 0.14f
        val cy = bounds.centerY() + bounds.height() * 0.10f
        val s = bounds.height() * 0.34f
        when (id) {
            PoliticsAssetId.ETHIC_ANTI_CORRUPTION -> drawAntiCorruption(canvas, cx, cy, s)
            PoliticsAssetId.ETHIC_PATRIOTISM -> drawPatriotism(canvas, cx, cy, s, t)
            PoliticsAssetId.ETHIC_HUMILITY -> drawHumility(canvas, cx, cy, s)
            else -> Unit
        }
        val items = when (id) {
            PoliticsAssetId.ETHIC_ANTI_CORRUPTION -> listOf("ঘুষকে না", "স্বচ্ছ প্রশাসন", "চাঁদাবাজমুক্ত")
            PoliticsAssetId.ETHIC_PATRIOTISM -> listOf("লাল-সবুজ পতাকা", "দেশের স্বার্থ", "জনগণের পাশে")
            else -> listOf("বিনয়ী আচরণ", "অহংকারহীন", "মানুষের সাথে")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, bounds, items, tf, 0xFF2DD4BF.toInt())
        return true
    }

    private fun drawHonestyDiamond(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val pulse = 1f + sin(t * 4f) * 0.06f
        c.save()
        c.translate(cx, cy)
        c.scale(pulse, pulse)
        // Transparent glass cube aura
        p.color = 0x3367E8F9
        c.drawCircle(0f, -s * 0.05f, s * 0.85f, p)
        // Brilliant diamond
        p.color = 0xFF67E8F9.toInt()
        path.reset()
        path.moveTo(-s * 0.38f, -s * 0.42f)
        path.lineTo(s * 0.38f, -s * 0.42f)
        path.lineTo(s * 0.62f, -s * 0.06f)
        path.lineTo(0f, s * 0.56f)
        path.lineTo(-s * 0.62f, -s * 0.06f)
        path.close()
        c.drawPath(path, p)
        // Inner crystal facets
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.24f, -s * 0.42f)
        path.lineTo(s * 0.24f, -s * 0.42f)
        path.lineTo(0f, s * 0.52f)
        path.close()
        p.alpha = 140
        c.drawPath(path, p)
        p.alpha = 255
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.05f).coerceAtLeast(1.8f)
        c.drawLine(-s * 0.60f, -s * 0.06f, s * 0.60f, -s * 0.06f, sp)
        // Supporting palm curve below
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.4f)
        c.drawArc(RectF(-s * 0.72f, s * 0.26f, s * 0.72f, s * 0.84f), 20f, 140f, false, sp)
        c.restore()
    }

    private fun drawAntiCorruption(c: Canvas, cx: Float, cy: Float, s: Float) {
        c.save()
        c.translate(cx, cy)
        // Cash bundle / envelope
        p.color = 0xFF16A34A.toInt()
        r.set(-s * 0.64f, -s * 0.34f, s * 0.64f, s * 0.34f)
        c.drawRoundRect(r, s * 0.08f, s * 0.08f, p)
        p.color = 0xFFFDE047.toInt()
        c.drawRect(-s * 0.14f, -s * 0.34f, s * 0.14f, s * 0.34f, p)
        // Bold red prohibition circle + cross
        sp.color = 0xFFEF4444.toInt()
        sp.strokeWidth = (s * 0.14f).coerceAtLeast(3.5f)
        c.drawCircle(0f, 0f, s * 0.74f, sp)
        c.drawLine(-s * 0.50f, -s * 0.50f, s * 0.50f, s * 0.50f, sp)
        c.drawLine(s * 0.50f, -s * 0.50f, -s * 0.50f, s * 0.50f, sp)
        c.restore()
    }

    private fun drawJusticeScale(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val tilt = sin(t * 2f) * 2.5f
        c.save()
        c.translate(cx, cy)
        // Base pillar
        p.color = 0xFFFACC15.toInt()
        c.drawRect(-s * 0.07f, -s * 0.62f, s * 0.07f, s * 0.64f, p)
        c.drawRoundRect(RectF(-s * 0.44f, s * 0.56f, s * 0.44f, s * 0.72f), s * 0.05f, s * 0.05f, p)
        // Balanced crossbar
        c.save()
        c.translate(0f, -s * 0.50f)
        c.rotate(tilt)
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.09f).coerceAtLeast(2.6f)
        c.drawLine(-s * 0.68f, 0f, s * 0.68f, 0f, sp)
        // Left pan
        sp.strokeWidth = (s * 0.045f).coerceAtLeast(1.4f)
        c.drawLine(-s * 0.64f, 0f, -s * 0.80f, s * 0.56f, sp)
        c.drawLine(-s * 0.64f, 0f, -s * 0.48f, s * 0.56f, sp)
        p.color = 0xFFFACC15.toInt()
        c.drawArc(RectF(-s * 0.88f, s * 0.42f, -s * 0.40f, s * 0.76f), 0f, 180f, true, p)
        // Right pan
        c.drawLine(s * 0.64f, 0f, s * 0.48f, s * 0.56f, sp)
        c.drawLine(s * 0.64f, 0f, s * 0.80f, s * 0.56f, sp)
        c.drawArc(RectF(s * 0.40f, s * 0.42f, s * 0.88f, s * 0.76f), 0f, 180f, true, p)
        c.restore()
        c.restore()
    }

    private fun drawPatriotism(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val wave = sin(t * 4f) * s * 0.04f
        c.save()
        c.translate(cx, cy)
        // Bangladesh flag behind
        p.color = 0xFF006A4E.toInt()
        r.set(-s * 0.78f, -s * 0.62f + wave, s * 0.78f, s * 0.34f + wave)
        c.drawRoundRect(r, s * 0.08f, s * 0.08f, p)
        p.color = 0xFFF42A41.toInt()
        c.drawCircle(-s * 0.08f, -s * 0.14f + wave, s * 0.25f, p)
        // Hand over heart foreground badge
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(s * 0.10f, s * 0.38f, s * 0.28f, p)
        p.color = Color.WHITE
        c.drawCircle(s * 0.10f, s * 0.38f, s * 0.14f, p)
        c.restore()
    }

    private fun drawServiceHeart(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val beat = 1f + sin(t * 5f) * 0.07f
        c.save()
        c.translate(cx, cy)
        // Heart
        c.save()
        c.translate(0f, -s * 0.18f)
        c.scale(beat, beat)
        p.color = 0xFFEF4444.toInt()
        path.reset()
        path.moveTo(0f, s * 0.34f)
        path.cubicTo(-s * 0.56f, -s * 0.02f, -s * 0.42f, -s * 0.52f, 0f, -s * 0.18f)
        path.cubicTo(s * 0.42f, -s * 0.52f, s * 0.56f, -s * 0.02f, 0f, s * 0.34f)
        path.close()
        c.drawPath(path, p)
        c.restore()
        // Two helping hands cradling below
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.12f).coerceAtLeast(3.2f)
        c.drawArc(RectF(-s * 0.78f, s * 0.06f, 0f, s * 0.72f), 55f, 110f, false, sp)
        c.drawArc(RectF(0f, s * 0.06f, s * 0.78f, s * 0.72f), 15f, 110f, false, sp)
        c.restore()
    }

    private fun drawPromiseHandshake(c: Canvas, cx: Float, cy: Float, s: Float) {
        c.save()
        c.translate(cx, cy)
        // Left arm
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(-s * 0.80f, -s * 0.18f, -s * 0.12f, s * 0.22f), s * 0.08f, s * 0.08f, p)
        // Right arm
        p.color = 0xFF34D399.toInt()
        c.drawRoundRect(RectF(s * 0.12f, -s * 0.18f, s * 0.80f, s * 0.22f), s * 0.08f, s * 0.08f, p)
        // Clasp
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(0f, s * 0.02f, s * 0.28f, p)
        // Check badge above
        p.color = 0xFF22C55E.toInt()
        c.drawCircle(0f, -s * 0.48f, s * 0.20f, p)
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.07f).coerceAtLeast(2f)
        path.reset()
        path.moveTo(-s * 0.09f, -s * 0.48f)
        path.lineTo(-s * 0.01f, -s * 0.40f)
        path.lineTo(s * 0.11f, -s * 0.56f)
        c.drawPath(path, sp)
        c.restore()
    }

    private fun drawHumility(c: Canvas, cx: Float, cy: Float, s: Float) {
        c.save()
        c.translate(cx, cy)
        // Small wooden stool
        p.color = 0xFFB45309.toInt()
        c.drawRoundRect(RectF(-s * 0.62f, s * 0.34f, -s * 0.14f, s * 0.46f), s * 0.04f, s * 0.04f, p)
        c.drawRect(-s * 0.54f, s * 0.46f, -s * 0.46f, s * 0.72f, p)
        c.drawRect(-s * 0.30f, s * 0.46f, -s * 0.22f, s * 0.72f, p)
        // Two equal-level silhouettes (leader + citizen)
        p.color = 0xFFF8FAFC.toInt()
        c.drawCircle(-s * 0.36f, -s * 0.12f, s * 0.20f, p)
        c.drawRoundRect(RectF(-s * 0.56f, s * 0.10f, -s * 0.16f, s * 0.40f), s * 0.09f, s * 0.09f, p)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(s * 0.34f, -s * 0.12f, s * 0.20f, p)
        c.drawRoundRect(RectF(s * 0.14f, s * 0.10f, s * 0.54f, s * 0.48f), s * 0.09f, s * 0.09f, p)
        // Ground line
        sp.color = 0xFF34D399.toInt()
        sp.strokeWidth = (s * 0.06f).coerceAtLeast(2f)
        c.drawLine(-s * 0.78f, s * 0.72f, s * 0.78f, s * 0.72f, sp)
        c.restore()
    }
}
