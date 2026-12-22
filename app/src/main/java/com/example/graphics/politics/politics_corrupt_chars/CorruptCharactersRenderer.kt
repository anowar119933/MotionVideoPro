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
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0xFF1B1410.toInt()
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private fun drawBigEyes(c: Canvas, cx: Float, cy: Float, off: Float, rx: Float, ry: Float, pupilShiftX: Float = 0f, pupilShiftY: Float = 0f) {
        val prev = ink.strokeWidth
        ink.strokeWidth = (rx * 0.24f).coerceAtLeast(1.2f)
        p.color = Color.WHITE
        r.set(cx - off - rx, cy - ry, cx - off + rx, cy + ry)
        c.drawOval(r, p); c.drawOval(r, ink)
        r.set(cx + off - rx, cy - ry, cx + off + rx, cy + ry)
        c.drawOval(r, p); c.drawOval(r, ink)
        p.color = 0xFF1B1410.toInt()
        val pr = rx * 0.56f
        c.drawCircle(cx - off + pupilShiftX, cy + pupilShiftY, pr, p)
        c.drawCircle(cx + off + pupilShiftX, cy + pupilShiftY, pr, p)
        p.color = Color.WHITE
        c.drawCircle(cx - off + pupilShiftX + pr * 0.34f, cy + pupilShiftY - pr * 0.28f, pr * 0.32f, p)
        c.drawCircle(cx + off + pupilShiftX + pr * 0.34f, cy + pupilShiftY - pr * 0.28f, pr * 0.32f, p)
        ink.strokeWidth = prev
    }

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
        ink.strokeWidth = (s * 0.045f).coerceAtLeast(1.5f)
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
        c.drawPath(path, p); c.drawPath(path, ink)

        // White shirt & red tie
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.16f, -s * 0.02f)
        path.lineTo(0f, s * 0.36f)
        path.lineTo(s * 0.16f, -s * 0.02f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)
        p.color = 0xFFDC2626.toInt()
        path.reset()
        path.moveTo(-s * 0.06f, 0f)
        path.lineTo(s * 0.06f, 0f)
        path.lineTo(s * 0.08f, s * 0.50f)
        path.lineTo(0f, s * 0.62f)
        path.lineTo(-s * 0.08f, s * 0.50f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        // Cash bag on right hand
        p.color = 0xFF854D0E.toInt()
        r.set(s * 0.28f, s * 0.22f, s * 0.76f, s * 0.66f)
        c.drawRoundRect(r, s * 0.12f, s * 0.12f, p)
        c.drawRoundRect(r, s * 0.12f, s * 0.12f, ink)
        p.color = 0xFFFDE047.toInt()
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.28f
        p.isFakeBoldText = true
        c.drawText("৳", s * 0.52f, s * 0.53f, p)
        p.isFakeBoldText = false

        // Ears
        p.color = 0xFFD9A37C.toInt()
        c.drawCircle(-s * 0.30f, -s * 0.40f, s * 0.08f, p); c.drawCircle(-s * 0.30f, -s * 0.40f, s * 0.08f, ink)
        c.drawCircle(s * 0.30f, -s * 0.40f, s * 0.08f, p); c.drawCircle(s * 0.30f, -s * 0.40f, s * 0.08f, ink)

        // Head
        p.color = 0xFFD9A37C.toInt()
        c.drawCircle(0f, -s * 0.42f, s * 0.30f, p)
        c.drawCircle(0f, -s * 0.42f, s * 0.30f, ink)

        // Slicked hair
        p.color = 0xFF1B1410.toInt()
        path.reset()
        path.moveTo(-s * 0.31f, -s * 0.46f)
        path.quadTo(0f, -s * 0.86f, s * 0.31f, -s * 0.46f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        // Dark sunglasses with crisp ink border & glint
        p.color = 0xFF0F172A.toInt()
        r.set(-s * 0.26f, -s * 0.48f, -s * 0.03f, -s * 0.34f)
        c.drawRoundRect(r, s * 0.04f, s * 0.04f, p)
        c.drawRoundRect(r, s * 0.04f, s * 0.04f, ink)
        r.set(s * 0.03f, -s * 0.48f, s * 0.26f, -s * 0.34f)
        c.drawRoundRect(r, s * 0.04f, s * 0.04f, p)
        c.drawRoundRect(r, s * 0.04f, s * 0.04f, ink)
        p.color = 0xFF1B1410.toInt()
        c.drawRect(-s * 0.04f, -s * 0.44f, s * 0.04f, -s * 0.40f, p)
        sp.color = 0x99FFFFFF.toInt()
        sp.strokeWidth = (s * 0.025f).coerceAtLeast(1f)
        c.drawLine(-s * 0.21f, -s * 0.45f, -s * 0.14f, -s * 0.38f, sp)
        c.drawLine(s * 0.08f, -s * 0.45f, s * 0.15f, -s * 0.38f, sp)

        // Nose curve
        sp.color = 0xFF1B1410.toInt()
        sp.strokeWidth = (s * 0.03f).coerceAtLeast(1.2f)
        r.set(-s * 0.035f, -s * 0.36f, s * 0.035f, -s * 0.29f)
        c.drawArc(r, 10f, 160f, false, sp)

        // Sly smirk
        sp.color = 0xFF1B1410.toInt()
        sp.strokeWidth = (s * 0.04f).coerceAtLeast(1.5f)
        c.drawLine(-s * 0.10f, -s * 0.23f, s * 0.14f, -s * 0.27f, sp)
        c.restore()
    }

    private fun drawExtortionist(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val pulse = sin(t * 4f) * s * 0.03f
        ink.strokeWidth = (s * 0.045f).coerceAtLeast(1.5f)
        c.save()
        c.translate(cx, cy + pulse)

        // Silhouette crony in back
        p.color = 0x661F2937
        c.drawCircle(-s * 0.50f, -s * 0.28f, s * 0.19f, p)
        r.set(-s * 0.72f, -s * 0.06f, -s * 0.28f, s * 0.74f)
        c.drawRoundRect(r, s * 0.12f, s * 0.12f, p)

        // Bold dark jacket
        p.color = 0xFF450A0A.toInt()
        path.reset()
        path.moveTo(-s * 0.46f, s * 0.78f)
        path.lineTo(-s * 0.36f, -s * 0.02f)
        path.lineTo(s * 0.42f, -s * 0.02f)
        path.lineTo(s * 0.52f, s * 0.78f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        // Thick gold chain with dark outline
        sp.color = 0xFF1B1410.toInt()
        sp.strokeWidth = (s * 0.11f).coerceAtLeast(4f)
        r.set(-s * 0.26f, -s * 0.06f, s * 0.26f, s * 0.28f)
        c.drawArc(r, 15f, 150f, false, sp)
        sp.color = 0xFFFACC15.toInt()
        sp.strokeWidth = (s * 0.07f).coerceAtLeast(2.4f)
        c.drawArc(r, 15f, 150f, false, sp)

        // Smartphone on side
        p.color = 0xFF38BDF8.toInt()
        r.set(s * 0.34f, s * 0.18f, s * 0.58f, s * 0.52f)
        c.drawRoundRect(r, s * 0.04f, s * 0.04f, p)
        c.drawRoundRect(r, s * 0.04f, s * 0.04f, ink)

        // Ears
        p.color = 0xFFD29970.toInt()
        c.drawCircle(-s * 0.28f, -s * 0.38f, s * 0.075f, p); c.drawCircle(-s * 0.28f, -s * 0.38f, s * 0.075f, ink)
        c.drawCircle(s * 0.32f, -s * 0.38f, s * 0.075f, p); c.drawCircle(s * 0.32f, -s * 0.38f, s * 0.075f, ink)

        // Head
        p.color = 0xFFD29970.toInt()
        c.drawCircle(s * 0.02f, -s * 0.40f, s * 0.30f, p)
        c.drawCircle(s * 0.02f, -s * 0.40f, s * 0.30f, ink)

        // Spiky hair
        p.color = 0xFF1B1410.toInt()
        path.reset()
        path.moveTo(-s * 0.28f, -s * 0.46f)
        path.quadTo(-s * 0.22f, -s * 0.72f, -s * 0.06f, -s * 0.76f)
        path.lineTo(s * 0.02f, -s * 0.84f)
        path.lineTo(s * 0.12f, -s * 0.74f)
        path.quadTo(s * 0.28f, -s * 0.70f, s * 0.32f, -s * 0.46f)
        path.close()
        c.drawPath(path, p)

        // Big expressive cartoon eyes
        drawBigEyes(c, s * 0.02f, -s * 0.39f, s * 0.105f, s * 0.068f, s * 0.076f)

        // Angry brows
        sp.color = 0xFF1B1410.toInt()
        sp.strokeWidth = (s * 0.052f).coerceAtLeast(2f)
        c.drawLine(-s * 0.18f, -s * 0.51f, -s * 0.02f, -s * 0.46f, sp)
        c.drawLine(s * 0.22f, -s * 0.51f, s * 0.06f, -s * 0.46f, sp)

        // Nose & angry frown
        sp.strokeWidth = (s * 0.03f).coerceAtLeast(1.2f)
        r.set(-s * 0.015f, -s * 0.34f, s * 0.055f, -s * 0.28f)
        c.drawArc(r, 10f, 160f, false, sp)
        sp.strokeWidth = (s * 0.04f).coerceAtLeast(1.5f)
        r.set(-s * 0.09f, -s * 0.25f, s * 0.13f, -s * 0.13f)
        c.drawArc(r, 200f, 140f, false, sp)
        c.restore()
    }

    private fun drawOpportunist(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val shift = (sin(t * 2.2f) * 0.5f + 0.5f)
        ink.strokeWidth = (s * 0.045f).coerceAtLeast(1.5f)
        c.save()
        c.translate(cx, cy)

        // Left half of coat (blue), right half (red) shifting subtly
        p.color = if (shift > 0.5f) 0xFF2563EB.toInt() else 0xFF16A34A.toInt()
        c.drawRect(-s * 0.48f, s * 0.04f, 0f, s * 0.78f, p)
        c.drawRect(-s * 0.48f, s * 0.04f, 0f, s * 0.78f, ink)
        p.color = if (shift > 0.5f) 0xFFDC2626.toInt() else 0xFFD97706.toInt()
        c.drawRect(0f, s * 0.04f, s * 0.48f, s * 0.78f, p)
        c.drawRect(0f, s * 0.04f, s * 0.48f, s * 0.78f, ink)

        // Ears peeking behind mask
        p.color = 0xFFD9A37C.toInt()
        c.drawCircle(-s * 0.42f, -s * 0.32f, s * 0.08f, p); c.drawCircle(-s * 0.42f, -s * 0.32f, s * 0.08f, ink)
        c.drawCircle(s * 0.42f, -s * 0.32f, s * 0.08f, p); c.drawCircle(s * 0.42f, -s * 0.32f, s * 0.08f, ink)

        // Two-faced mask split down the middle with bold ink outline
        r.set(-s * 0.42f, -s * 0.72f, s * 0.42f, s * 0.08f)
        p.color = 0xFFFEF08A.toInt()
        c.drawArc(r, 90f, 180f, true, p)
        p.color = 0xFF64748B.toInt()
        c.drawArc(r, 270f, 180f, true, p)
        c.drawOval(r, ink)

        sp.color = 0xFF1B1410.toInt()
        sp.strokeWidth = (s * 0.045f).coerceAtLeast(1.6f)
        c.drawLine(0f, -s * 0.72f, 0f, s * 0.08f, sp)

        // Big expressive eyes on both halves
        drawBigEyes(c, 0f, -s * 0.38f, s * 0.16f, s * 0.072f, s * 0.080f)

        // Left happy mask mouth
        sp.color = 0xFF1B1410.toInt()
        sp.strokeWidth = (s * 0.04f).coerceAtLeast(1.5f)
        r.set(-s * 0.30f, -s * 0.28f, -s * 0.04f, -s * 0.08f)
        c.drawArc(r, 15f, 130f, false, sp)

        // Right cunning mask mouth
        sp.color = 0xFFFCA5A5.toInt()
        r.set(s * 0.04f, -s * 0.20f, s * 0.30f, -s * 0.02f)
        c.drawArc(r, 210f, 130f, false, sp)
        c.restore()
    }

    private fun drawVictimCitizen(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val sigh = sin(t * 2.1f) * s * 0.03f
        ink.strokeWidth = (s * 0.045f).coerceAtLeast(1.5f)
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
        c.drawPath(path, p); c.drawPath(path, ink)

        // V-collar & buttons
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.14f, 0f)
        path.lineTo(0f, s * 0.18f)
        path.lineTo(s * 0.14f, 0f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)
        p.color = Color.WHITE
        c.drawCircle(0f, s * 0.34f, s * 0.028f, p); c.drawCircle(0f, s * 0.34f, s * 0.028f, ink)
        c.drawCircle(0f, s * 0.54f, s * 0.028f, p); c.drawCircle(0f, s * 0.54f, s * 0.028f, ink)

        // Ears
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(-s * 0.29f, -s * 0.34f, s * 0.075f, p); c.drawCircle(-s * 0.29f, -s * 0.34f, s * 0.075f, ink)
        c.drawCircle(s * 0.29f, -s * 0.34f, s * 0.075f, p); c.drawCircle(s * 0.29f, -s * 0.34f, s * 0.075f, ink)

        // Head bowed slightly
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(0f, -s * 0.34f, s * 0.29f, p)
        c.drawCircle(0f, -s * 0.34f, s * 0.29f, ink)

        // Hair
        p.color = 0xFF1B1410.toInt()
        path.reset()
        path.moveTo(-s * 0.29f, -s * 0.40f)
        path.quadTo(0f, -s * 0.78f, s * 0.29f, -s * 0.40f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        // Big expressive sad eyes
        drawBigEyes(c, 0f, -s * 0.32f, s * 0.105f, s * 0.068f, s * 0.076f, pupilShiftY = s * 0.015f)

        // Worried eyebrows
        sp.color = 0xFF1B1410.toInt()
        sp.strokeWidth = (s * 0.042f).coerceAtLeast(1.5f)
        c.drawLine(-s * 0.18f, -s * 0.41f, -s * 0.04f, -s * 0.45f, sp)
        c.drawLine(s * 0.18f, -s * 0.41f, s * 0.04f, -s * 0.45f, sp)

        // Nose & sad mouth
        sp.strokeWidth = (s * 0.03f).coerceAtLeast(1.2f)
        r.set(-s * 0.03f, -s * 0.28f, s * 0.03f, -s * 0.22f)
        c.drawArc(r, 10f, 160f, false, sp)
        sp.strokeWidth = (s * 0.04f).coerceAtLeast(1.5f)
        r.set(-s * 0.10f, -s * 0.19f, s * 0.10f, -s * 0.07f)
        c.drawArc(r, 200f, 140f, false, sp)

        // Hand raised to forehead in distress (outlined rounded arm)
        sp.color = 0xFF1B1410.toInt()
        sp.strokeWidth = (s * 0.18f).coerceAtLeast(6f)
        c.drawLine(-s * 0.36f, s * 0.22f, -s * 0.18f, -s * 0.48f, sp)
        sp.color = 0xFFE5B58B.toInt()
        sp.strokeWidth = (s * 0.12f).coerceAtLeast(4f)
        c.drawLine(-s * 0.36f, s * 0.22f, -s * 0.18f, -s * 0.48f, sp)

        // Teardrop with crisp dark border
        p.color = 0xFF38BDF8.toInt()
        c.drawCircle(s * 0.16f, -s * 0.21f, s * 0.042f, p)
        c.drawCircle(s * 0.16f, -s * 0.21f, s * 0.042f, ink)
        c.restore()
    }
}
