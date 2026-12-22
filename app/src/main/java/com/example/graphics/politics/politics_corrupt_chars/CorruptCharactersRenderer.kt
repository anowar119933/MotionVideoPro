package com.example.graphics.politics.politics_corrupt_chars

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
 * Folder 2: politics_corrupt_chars/
 * Generic editorial vector archetypes representing corrupt, extortionist, opportunist,
 * and victim citizen figures (never targeting real individuals or parties).
 */
object CorruptCharactersRenderer {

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
            PoliticsAssetId.CHAR_CORRUPT_LEADER -> { drawCorruptLeader(canvas, 0f, radius * 0.08f, radius * 0.92f, t); true }
            PoliticsAssetId.CHAR_EXTORTIONIST -> { drawExtortionist(canvas, 0f, radius * 0.08f, radius * 0.92f, t); true }
            PoliticsAssetId.CHAR_OPPORTUNIST -> { drawOpportunist(canvas, 0f, radius * 0.08f, radius * 0.92f, t); true }
            PoliticsAssetId.CHAR_VICTIM_CITIZEN -> { drawVictimCitizen(canvas, 0f, radius * 0.08f, radius * 0.92f, t); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: PoliticsAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            PoliticsAssetId.CHAR_CORRUPT_LEADER -> "অসৎ ও স্বার্থপর চরিত্র"
            PoliticsAssetId.CHAR_EXTORTIONIST -> "চাঁদাবাজ ও দখলবাজ"
            PoliticsAssetId.CHAR_OPPORTUNIST -> "সুবিধাবাদী ও দলবদলকারী"
            PoliticsAssetId.CHAR_VICTIM_CITIZEN -> "ভুক্তভোগী সাধারণ মানুষ"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFF7F1D1D.toInt(), 0xFF1F0707.toInt(), 0xFFF87171.toInt(), tf, label)
        val cx = bounds.centerX() - bounds.width() * 0.14f
        val cy = bounds.centerY() + bounds.height() * 0.12f
        val s = bounds.height() * 0.36f
        when (id) {
            PoliticsAssetId.CHAR_CORRUPT_LEADER -> drawCorruptLeader(canvas, cx, cy, s, t)
            PoliticsAssetId.CHAR_EXTORTIONIST -> drawExtortionist(canvas, cx, cy, s, t)
            PoliticsAssetId.CHAR_OPPORTUNIST -> drawOpportunist(canvas, cx, cy, s, t)
            PoliticsAssetId.CHAR_VICTIM_CITIZEN -> drawVictimCitizen(canvas, cx, cy, s, t)
            else -> Unit
        }
        val items = when (id) {
            PoliticsAssetId.CHAR_CORRUPT_LEADER -> listOf("কালো সানগ্লাস", "টাকার ব্যাগ", "পাসপোর্ট")
            PoliticsAssetId.CHAR_EXTORTIONIST -> listOf("মোটা চেইন", "হুমকি ভঙ্গি", "চাঁদা দাবি")
            PoliticsAssetId.CHAR_OPPORTUNIST -> listOf("দুই মুখো মুখোশ", "রঙ বদল", "স্বার্থপর")
            else -> listOf("মাথায় হাত", "অসহায় দোকানি", "নীরব কান্না")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, bounds, items, tf, 0xFFF87171.toInt())
        return true
    }

    private fun drawCorruptLeader(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val sway = sin(t * 2.5f) * s * 0.04f
        c.save()
        c.translate(cx, cy + sway)

        // Expensive suit torso
        p.color = 0xFF111827.toInt()
        path.reset()
        path.moveTo(-s * 0.60f, s * 0.78f)
        path.lineTo(-s * 0.45f, -s * 0.02f)
        path.lineTo(s * 0.45f, -s * 0.02f)
        path.lineTo(s * 0.60f, s * 0.78f)
        path.close()
        c.drawPath(path, p)

        // White shirt & red tie
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.16f, -s * 0.02f)
        path.lineTo(0f, s * 0.36f)
        path.lineTo(s * 0.16f, -s * 0.02f)
        path.close()
        c.drawPath(path, p)
        p.color = 0xFFDC2626.toInt()
        path.reset()
        path.moveTo(-s * 0.06f, 0f)
        path.lineTo(s * 0.06f, 0f)
        path.lineTo(s * 0.08f, s * 0.50f)
        path.lineTo(0f, s * 0.62f)
        path.lineTo(-s * 0.08f, s * 0.50f)
        path.close()
        c.drawPath(path, p)

        // Cash bag on right hand
        p.color = 0xFF854D0E.toInt()
        r.set(s * 0.28f, s * 0.22f, s * 0.76f, s * 0.66f)
        c.drawRoundRect(r, s * 0.12f, s * 0.12f, p)
        p.color = 0xFFFDE047.toInt()
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.28f
        p.isFakeBoldText = true
        c.drawText("৳", s * 0.52f, s * 0.53f, p)
        p.isFakeBoldText = false

        // Head
        p.color = 0xFFD9A37C.toInt()
        c.drawCircle(0f, -s * 0.42f, s * 0.30f, p)

        // Slicked hair
        p.color = 0xFF0F172A.toInt()
        path.reset()
        path.moveTo(-s * 0.31f, -s * 0.46f)
        path.quadTo(0f, -s * 0.86f, s * 0.31f, -s * 0.46f)
        path.close()
        c.drawPath(path, p)

        // Dark sunglasses
        p.color = 0xFF020617.toInt()
        r.set(-s * 0.26f, -s * 0.48f, -s * 0.03f, -s * 0.34f)
        c.drawRoundRect(r, s * 0.04f, s * 0.04f, p)
        r.set(s * 0.03f, -s * 0.48f, s * 0.26f, -s * 0.34f)
        c.drawRoundRect(r, s * 0.04f, s * 0.04f, p)
        c.drawRect(-s * 0.04f, -s * 0.44f, s * 0.04f, -s * 0.40f, p)

        // Sly smirk
        sp.color = 0xFF0F172A.toInt()
        sp.strokeWidth = (s * 0.04f).coerceAtLeast(1.5f)
        c.drawLine(-s * 0.10f, -s * 0.24f, s * 0.14f, -s * 0.29f, sp)
        c.restore()
    }

    private fun drawExtortionist(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val pulse = sin(t * 4f) * s * 0.03f
        c.save()
        c.translate(cx, cy + pulse)

        // Silhouette crony in back
        p.color = 0x661F2937
        c.drawCircle(-s * 0.50f, -s * 0.28f, s * 0.19f, p)
        c.drawRoundRect(RectF(-s * 0.72f, -s * 0.06f, -s * 0.28f, s * 0.74f), s * 0.12f, s * 0.12f, p)

        // Bold dark jacket
        p.color = 0xFF450A0A.toInt()
        path.reset()
        path.moveTo(-s * 0.46f, s * 0.78f)
        path.lineTo(-s * 0.36f, -s * 0.02f)
        path.lineTo(s * 0.42f, -s * 0.02f)
        path.lineTo(s * 0.52f, s * 0.78f)
        path.close()
        c.drawPath(path, p)

        // Thick gold chain
        sp.color = 0xFFFACC15.toInt()
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.8f)
        r.set(-s * 0.26f, -s * 0.06f, s * 0.26f, s * 0.28f)
        c.drawArc(r, 15f, 150f, false, sp)

        // Smartphone on side
        p.color = 0xFF38BDF8.toInt()
        r.set(s * 0.34f, s * 0.18f, s * 0.58f, s * 0.52f)
        c.drawRoundRect(r, s * 0.04f, s * 0.04f, p)

        // Head
        p.color = 0xFFD29970.toInt()
        c.drawCircle(s * 0.02f, -s * 0.40f, s * 0.30f, p)

        // Angry brows
        sp.color = 0xFF0F172A.toInt()
        sp.strokeWidth = (s * 0.05f).coerceAtLeast(2f)
        c.drawLine(-s * 0.18f, -s * 0.49f, -s * 0.02f, -s * 0.44f, sp)
        c.drawLine(s * 0.22f, -s * 0.49f, s * 0.06f, -s * 0.44f, sp)

        // Eyes & frown
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(-s * 0.08f, -s * 0.39f, s * 0.032f, p)
        c.drawCircle(s * 0.12f, -s * 0.39f, s * 0.032f, p)
        r.set(-s * 0.10f, -s * 0.28f, s * 0.14f, -s * 0.14f)
        c.drawArc(r, 200f, 140f, false, sp)
        c.restore()
    }

    private fun drawOpportunist(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val shift = (sin(t * 2.2f) * 0.5f + 0.5f)
        c.save()
        c.translate(cx, cy)

        // Left half of coat (blue), right half (red) shifting subtly
        p.color = if (shift > 0.5f) 0xFF2563EB.toInt() else 0xFF16A34A.toInt()
        c.drawRect(-s * 0.48f, s * 0.04f, 0f, s * 0.78f, p)
        p.color = if (shift > 0.5f) 0xFFDC2626.toInt() else 0xFFD97706.toInt()
        c.drawRect(0f, s * 0.04f, s * 0.48f, s * 0.78f, p)

        // Two-faced mask split down the middle
        p.color = 0xFFFEF08A.toInt()
        c.drawArc(RectF(-s * 0.42f, -s * 0.72f, s * 0.42f, s * 0.08f), 90f, 180f, true, p)
        p.color = 0xFF64748B.toInt()
        c.drawArc(RectF(-s * 0.42f, -s * 0.72f, s * 0.42f, s * 0.08f), 270f, 180f, true, p)

        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.04f).coerceAtLeast(1.6f)
        c.drawLine(0f, -s * 0.72f, 0f, s * 0.08f, sp)

        // Left happy mask eye/mouth
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(-s * 0.16f, -s * 0.40f, s * 0.045f, p)
        sp.color = 0xFF0F172A.toInt()
        c.drawArc(RectF(-s * 0.30f, -s * 0.30f, -s * 0.04f, -s * 0.10f), 15f, 130f, false, sp)

        // Right cunning mask eye/mouth
        p.color = 0xFFFCA5A5.toInt()
        c.drawCircle(s * 0.16f, -s * 0.40f, s * 0.045f, p)
        sp.color = 0xFFFCA5A5.toInt()
        c.drawArc(RectF(s * 0.04f, -s * 0.22f, s * 0.30f, -s * 0.02f), 210f, 130f, false, sp)
        c.restore()
    }

    private fun drawVictimCitizen(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val sigh = sin(t * 2.1f) * s * 0.03f
        c.save()
        c.translate(cx, cy + sigh)

        // Simple worn shirt
        p.color = 0xFF64748B.toInt()
        path.reset()
        path.moveTo(-s * 0.56f, s * 0.78f)
        path.lineTo(-s * 0.44f, 0f)
        path.lineTo(s * 0.44f, 0f)
        path.lineTo(s * 0.56f, s * 0.78f)
        path.close()
        c.drawPath(path, p)

        // Head bowed slightly
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(0f, -s * 0.34f, s * 0.29f, p)

        // Hair
        p.color = 0xFF1F2937.toInt()
        path.reset()
        path.moveTo(-s * 0.29f, -s * 0.40f)
        path.quadTo(0f, -s * 0.78f, s * 0.29f, -s * 0.40f)
        path.close()
        c.drawPath(path, p)

        // Hand raised to forehead in distress
        sp.color = 0xFFE5B58B.toInt()
        sp.strokeWidth = (s * 0.14f).coerceAtLeast(4f)
        c.drawLine(-s * 0.36f, s * 0.22f, -s * 0.18f, -s * 0.48f, sp)

        // Sad eyes & mouth
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(-s * 0.10f, -s * 0.32f, s * 0.03f, p)
        c.drawCircle(s * 0.10f, -s * 0.32f, s * 0.03f, p)
        sp.color = 0xFF0F172A.toInt()
        sp.strokeWidth = (s * 0.04f).coerceAtLeast(1.5f)
        c.drawArc(RectF(-s * 0.11f, -s * 0.22f, s * 0.11f, -s * 0.08f), 200f, 140f, false, sp)

        // Teardrop
        p.color = 0xFF38BDF8.toInt()
        c.drawCircle(s * 0.14f, -s * 0.24f, s * 0.038f, p)
        c.restore()
    }
}
