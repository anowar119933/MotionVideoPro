package com.example.graphics.politics.politics_characters

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.graphics.politics.PoliticsAssetId
import kotlin.math.sin

/**
 * Folder 1: politics_characters/
 * Honest & ideal political figures rendered in crisp editorial vector style.
 */
object PoliticsCharactersRenderer {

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

    private fun drawBigEyes(c: Canvas, cx: Float, cy: Float, off: Float, rx: Float, ry: Float) {
        val prev = ink.strokeWidth
        ink.strokeWidth = (rx * 0.24f).coerceAtLeast(1.2f)
        p.color = Color.WHITE
        c.drawOval(RectF(cx - off - rx, cy - ry, cx - off + rx, cy + ry), p)
        c.drawOval(RectF(cx - off - rx, cy - ry, cx - off + rx, cy + ry), ink)
        c.drawOval(RectF(cx + off - rx, cy - ry, cx + off + rx, cy + ry), p)
        c.drawOval(RectF(cx + off - rx, cy - ry, cx + off + rx, cy + ry), ink)
        p.color = 0xFF1B1410.toInt()
        val pr = rx * 0.56f
        c.drawCircle(cx - off, cy, pr, p)
        c.drawCircle(cx + off, cy, pr, p)
        p.color = Color.WHITE
        c.drawCircle(cx - off + pr * 0.34f, cy - pr * 0.28f, pr * 0.32f, p)
        c.drawCircle(cx + off + pr * 0.34f, cy - pr * 0.28f, pr * 0.32f, p)
        ink.strokeWidth = prev
    }

    fun drawBoxedGlyph(canvas: Canvas, id: PoliticsAssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        return when (id) {
            PoliticsAssetId.CHAR_HONEST_LEADER -> { drawHonestLeader(canvas, 0f, radius * 0.08f, radius * 0.92f, t); true }
            PoliticsAssetId.CHAR_FEMALE_LEADER -> { drawFemaleLeader(canvas, 0f, radius * 0.08f, radius * 0.92f, t); true }
            PoliticsAssetId.CHAR_YOUTH_LEADER -> { drawYouthLeader(canvas, 0f, radius * 0.08f, radius * 0.92f, t); true }
            PoliticsAssetId.CHAR_GRASSROOTS_WORKER -> { drawWorker(canvas, 0f, radius * 0.08f, radius * 0.92f, t); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: PoliticsAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            PoliticsAssetId.CHAR_HONEST_LEADER -> "সৎ ও আদর্শ জননেতা"
            PoliticsAssetId.CHAR_FEMALE_LEADER -> "নারী নেত্রী ও নেতৃত্ব"
            PoliticsAssetId.CHAR_YOUTH_LEADER -> "তরুণ ও যুব নেতৃত্ব"
            PoliticsAssetId.CHAR_GRASSROOTS_WORKER -> "তৃণমূল কর্মী ও স্বেচ্ছাসেবক"
            else -> return false
        }
        drawCardBackdrop(canvas, bounds, 0xFF064E3B.toInt(), 0xFF022C22.toInt(), 0xFF34D399.toInt(), tf, label)
        val cx = bounds.centerX() - bounds.width() * 0.14f
        val cy = bounds.centerY() + bounds.height() * 0.12f
        val s = bounds.height() * 0.36f

        when (id) {
            PoliticsAssetId.CHAR_HONEST_LEADER -> drawHonestLeader(canvas, cx, cy, s, t)
            PoliticsAssetId.CHAR_FEMALE_LEADER -> drawFemaleLeader(canvas, cx, cy, s, t)
            PoliticsAssetId.CHAR_YOUTH_LEADER -> drawYouthLeader(canvas, cx, cy, s, t)
            PoliticsAssetId.CHAR_GRASSROOTS_WORKER -> drawWorker(canvas, cx, cy, s, t)
            else -> Unit
        }

        // Right-side clean attribute pills
        val items = when (id) {
            PoliticsAssetId.CHAR_HONEST_LEADER -> listOf("সাদা পাঞ্জাবি", "বিনয়ী হাসি", "পকেটে কলম")
            PoliticsAssetId.CHAR_FEMALE_LEADER -> listOf("মার্জিত শাড়ি", "দৃঢ় মনোবল", "জনসেবা")
            PoliticsAssetId.CHAR_YOUTH_LEADER -> listOf("তরুণ প্রজন্ম", "ফাইল ও ব্যাগ", "উদ্যমী ভঙ্গি")
            else -> listOf("ব্যাচ ও পতাকা", "পরিশ্রমী কর্মী", "রাজপথের শক্তি")
        }
        drawTraitPills(canvas, bounds, items, tf, 0xFF34D399.toInt())
        return true
    }

    private fun drawHonestLeader(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val bob = sin(t * 2.8f) * s * 0.04f
        ink.strokeWidth = (s * 0.045f).coerceAtLeast(1.5f)
        c.save()
        c.translate(cx, cy + bob)

        // Subtle green halo
        p.color = 0x3334D399
        c.drawCircle(0f, -s * 0.15f, s * 0.95f, p)

        // White Panjabi torso
        p.color = 0xFFF8FAFC.toInt()
        path.reset()
        path.moveTo(-s * 0.62f, s * 0.78f)
        path.lineTo(-s * 0.48f, -s * 0.02f)
        path.lineTo(s * 0.48f, -s * 0.02f)
        path.lineTo(s * 0.62f, s * 0.78f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        // Dark charcoal vest (Mujib coat / waist coat variant)
        p.color = 0xFF1E293B.toInt()
        path.reset()
        path.moveTo(-s * 0.46f, s * 0.78f)
        path.lineTo(-s * 0.36f, -s * 0.02f)
        path.lineTo(-s * 0.12f, -s * 0.02f)
        path.lineTo(-s * 0.05f, s * 0.78f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)
        path.reset()
        path.moveTo(s * 0.46f, s * 0.78f)
        path.lineTo(s * 0.36f, -s * 0.02f)
        path.lineTo(s * 0.12f, -s * 0.02f)
        path.lineTo(s * 0.05f, s * 0.78f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        // Buttons on Panjabi placket
        p.color = 0xFFFACC15.toInt()
        for (i in 0..2) {
            c.drawCircle(0f, s * (0.14f + i * 0.18f), s * 0.036f, p)
            c.drawCircle(0f, s * (0.14f + i * 0.18f), s * 0.036f, ink)
        }

        // Pen tucked in chest pocket
        p.color = 0xFF0EA5E9.toInt()
        r.set(s * 0.18f, s * 0.10f, s * 0.25f, s * 0.32f)
        c.drawRoundRect(r, s * 0.02f, s * 0.02f, p); c.drawRoundRect(r, s * 0.02f, s * 0.02f, ink)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(s * 0.215f, s * 0.10f, s * 0.028f, p)

        // Neck & head with ears
        p.color = 0xFFE5B58B.toInt()
        r.set(-s * 0.11f, -s * 0.16f, s * 0.11f, s * 0.04f)
        c.drawRect(r, p); c.drawRect(r, ink)
        c.drawCircle(-s * 0.31f, -s * 0.40f, s * 0.075f, p); c.drawCircle(-s * 0.31f, -s * 0.40f, s * 0.075f, ink)
        c.drawCircle(s * 0.31f, -s * 0.40f, s * 0.075f, p); c.drawCircle(s * 0.31f, -s * 0.40f, s * 0.075f, ink)
        c.drawCircle(0f, -s * 0.42f, s * 0.32f, p); c.drawCircle(0f, -s * 0.42f, s * 0.32f, ink)

        // Hair
        p.color = 0xFF1F2937.toInt()
        path.reset()
        path.moveTo(-s * 0.32f, -s * 0.45f)
        path.quadTo(0f, -s * 0.88f, s * 0.32f, -s * 0.45f)
        path.quadTo(0f, -s * 0.62f, -s * 0.32f, -s * 0.45f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        drawBigEyes(c, 0f, -s * 0.42f, s * 0.12f, s * 0.068f, s * 0.074f)

        // Friendly glasses
        sp.color = 0xFF1B1410.toInt()
        sp.strokeWidth = (s * 0.036f).coerceAtLeast(1.4f)
        c.drawCircle(-s * 0.12f, -s * 0.42f, s * 0.095f, sp)
        c.drawCircle(s * 0.12f, -s * 0.42f, s * 0.095f, sp)
        c.drawLine(-s * 0.025f, -s * 0.42f, s * 0.025f, -s * 0.42f, sp)

        // Warm confident smile
        r.set(-s * 0.12f, -s * 0.34f, s * 0.12f, -s * 0.20f)
        c.drawArc(r, 15f, 150f, false, sp)

        // Small green badge dot
        p.color = 0xFF10B981.toInt()
        c.drawCircle(-s * 0.23f, s * 0.24f, s * 0.055f, p); c.drawCircle(-s * 0.23f, s * 0.24f, s * 0.055f, ink)
        c.restore()
    }

    private fun drawFemaleLeader(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val bob = sin(t * 2.6f) * s * 0.04f
        ink.strokeWidth = (s * 0.045f).coerceAtLeast(1.5f)
        c.save()
        c.translate(cx, cy + bob)

        p.color = 0x3334D399
        c.drawCircle(0f, -s * 0.12f, s * 0.92f, p)

        // Cotton saree torso (teal + gold border)
        p.color = 0xFF0F766E.toInt()
        path.reset()
        path.moveTo(-s * 0.56f, s * 0.78f)
        path.lineTo(-s * 0.42f, -s * 0.02f)
        path.lineTo(s * 0.42f, -s * 0.02f)
        path.lineTo(s * 0.56f, s * 0.78f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        // Aanchal / saree drape with gold trim
        p.color = 0xFF14B8A6.toInt()
        path.reset()
        path.moveTo(-s * 0.42f, -s * 0.02f)
        path.lineTo(s * 0.34f, s * 0.78f)
        path.lineTo(s * 0.04f, s * 0.78f)
        path.lineTo(-s * 0.48f, s * 0.18f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.048f).coerceAtLeast(1.8f)
        c.drawLine(-s * 0.39f, 0f, s * 0.32f, s * 0.74f, sp)

        // Modest head scarf / aanchal over head
        p.color = 0xFF0D9488.toInt()
        c.drawCircle(0f, -s * 0.42f, s * 0.38f, p); c.drawCircle(0f, -s * 0.42f, s * 0.38f, ink)

        // Face
        p.color = 0xFFECBF98.toInt()
        c.drawCircle(0f, -s * 0.39f, s * 0.28f, p); c.drawCircle(0f, -s * 0.39f, s * 0.28f, ink)

        drawBigEyes(c, 0f, -s * 0.41f, s * 0.10f, s * 0.058f, s * 0.064f)
        sp.color = 0xFF1B1410.toInt()
        sp.strokeWidth = (s * 0.036f).coerceAtLeast(1.4f)
        r.set(-s * 0.10f, -s * 0.34f, s * 0.10f, -s * 0.22f)
        c.drawArc(r, 15f, 150f, false, sp)

        // Small bindi
        p.color = 0xFFDC2626.toInt()
        c.drawCircle(0f, -s * 0.50f, s * 0.030f, p); c.drawCircle(0f, -s * 0.50f, s * 0.030f, ink)

        c.restore()
    }

    private fun drawYouthLeader(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val bob = sin(t * 3.6f) * s * 0.05f
        ink.strokeWidth = (s * 0.045f).coerceAtLeast(1.5f)
        c.save()
        c.translate(cx, cy + bob)

        p.color = 0x3338BDF8
        c.drawCircle(0f, -s * 0.1f, s * 0.92f, p)

        // Shirt torso
        p.color = 0xFF2563EB.toInt()
        path.reset()
        path.moveTo(-s * 0.54f, s * 0.78f)
        path.lineTo(-s * 0.42f, -s * 0.02f)
        path.lineTo(s * 0.42f, -s * 0.02f)
        path.lineTo(s * 0.54f, s * 0.78f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        // Collar
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.18f, -s * 0.02f)
        path.lineTo(0f, s * 0.18f)
        path.lineTo(s * 0.18f, -s * 0.02f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        // Shoulder bag strap
        sp.color = 0xFF78350F.toInt()
        sp.strokeWidth = (s * 0.09f).coerceAtLeast(3f)
        c.drawLine(-s * 0.30f, -s * 0.02f, s * 0.32f, s * 0.74f, sp)

        // Folder / file held on side
        p.color = 0xFFFDE047.toInt()
        r.set(s * 0.24f, s * 0.16f, s * 0.62f, s * 0.64f)
        c.drawRoundRect(r, s * 0.05f, s * 0.05f, p); c.drawRoundRect(r, s * 0.05f, s * 0.05f, ink)
        p.color = 0xFF1E293B.toInt()
        c.drawRect(s * 0.30f, s * 0.28f, s * 0.56f, s * 0.33f, p)
        c.drawRect(s * 0.30f, s * 0.40f, s * 0.52f, s * 0.44f, p)

        // Head & ears
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(-s * 0.30f, -s * 0.40f, s * 0.07f, p); c.drawCircle(-s * 0.30f, -s * 0.40f, s * 0.07f, ink)
        c.drawCircle(s * 0.30f, -s * 0.40f, s * 0.07f, p); c.drawCircle(s * 0.30f, -s * 0.40f, s * 0.07f, ink)
        c.drawCircle(0f, -s * 0.42f, s * 0.30f, p); c.drawCircle(0f, -s * 0.42f, s * 0.30f, ink)

        // Energetic swept hair
        p.color = 0xFF0F172A.toInt()
        path.reset()
        path.moveTo(-s * 0.32f, -s * 0.44f)
        path.quadTo(-s * 0.08f, -s * 0.90f, s * 0.35f, -s * 0.56f)
        path.quadTo(s * 0.18f, -s * 0.52f, -s * 0.32f, -s * 0.44f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        drawBigEyes(c, 0f, -s * 0.42f, s * 0.11f, s * 0.062f, s * 0.068f)
        sp.color = 0xFF1B1410.toInt()
        sp.strokeWidth = (s * 0.036f).coerceAtLeast(1.4f)
        r.set(-s * 0.12f, -s * 0.34f, s * 0.12f, -s * 0.20f)
        c.drawArc(r, 15f, 150f, false, sp)

        c.restore()
    }

    private fun drawWorker(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        val wave = sin(t * 4.2f) * 8f
        ink.strokeWidth = (s * 0.045f).coerceAtLeast(1.5f)
        c.save()
        c.translate(cx, cy)

        // Raised flag pole on right
        c.save()
        c.translate(s * 0.46f, s * 0.28f)
        c.rotate(wave)
        sp.color = 0xFF78350F.toInt()
        sp.strokeWidth = (s * 0.06f).coerceAtLeast(2.2f)
        c.drawLine(0f, s * 0.38f, 0f, -s * 0.85f, sp)
        p.color = 0xFF006A4E.toInt()
        r.set(0f, -s * 0.82f, s * 0.52f, -s * 0.48f)
        c.drawRect(r, p); c.drawRect(r, ink)
        p.color = 0xFFF42A41.toInt()
        c.drawCircle(s * 0.23f, -s * 0.65f, s * 0.095f, p)
        c.restore()

        // Simple t-shirt torso
        p.color = 0xFF10B981.toInt()
        path.reset()
        path.moveTo(-s * 0.52f, s * 0.78f)
        path.lineTo(-s * 0.40f, 0f)
        path.lineTo(s * 0.40f, 0f)
        path.lineTo(s * 0.52f, s * 0.78f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        // Volunteer badge
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(-s * 0.16f, s * 0.26f, s * 0.10f, p); c.drawCircle(-s * 0.16f, s * 0.26f, s * 0.10f, ink)
        p.color = 0xFFDC2626.toInt()
        c.drawCircle(-s * 0.16f, s * 0.26f, s * 0.045f, p)

        // Head & ears
        p.color = 0xFFE0AC82.toInt()
        c.drawCircle(-s * 0.31f, -s * 0.36f, s * 0.068f, p); c.drawCircle(-s * 0.31f, -s * 0.36f, s * 0.068f, ink)
        c.drawCircle(s * 0.27f, -s * 0.36f, s * 0.068f, p); c.drawCircle(s * 0.27f, -s * 0.36f, s * 0.068f, ink)
        c.drawCircle(-s * 0.02f, -s * 0.38f, s * 0.29f, p); c.drawCircle(-s * 0.02f, -s * 0.38f, s * 0.29f, ink)

        // Headband
        p.color = 0xFFDC2626.toInt()
        r.set(-s * 0.30f, -s * 0.54f, s * 0.26f, -s * 0.44f)
        c.drawRoundRect(r, s * 0.04f, s * 0.04f, p); c.drawRoundRect(r, s * 0.04f, s * 0.04f, ink)

        // Hair
        p.color = 0xFF111827.toInt()
        path.reset()
        path.moveTo(-s * 0.30f, -s * 0.52f)
        path.quadTo(-s * 0.02f, -s * 0.80f, s * 0.26f, -s * 0.52f)
        path.close()
        c.drawPath(path, p); c.drawPath(path, ink)

        drawBigEyes(c, -s * 0.02f, -s * 0.36f, s * 0.105f, s * 0.060f, s * 0.066f)
        sp.color = 0xFF1B1410.toInt()
        sp.strokeWidth = (s * 0.036f).coerceAtLeast(1.4f)
        r.set(-s * 0.12f, -s * 0.29f, s * 0.08f, -s * 0.17f)
        c.drawArc(r, 15f, 150f, false, sp)

        c.restore()
    }

    internal fun drawCardBackdrop(
        c: Canvas,
        b: RectF,
        topColor: Int,
        bottomColor: Int,
        accentColor: Int,
        tf: Typeface,
        title: String
    ) {
        p.shader = LinearGradient(b.left, b.top, b.right, b.bottom, intArrayOf(topColor, bottomColor), null, Shader.TileMode.CLAMP)
        c.drawRoundRect(b, 20f, 20f, p)
        p.shader = null
        sp.color = accentColor
        sp.strokeWidth = 3f
        c.drawRoundRect(b, 20f, 20f, sp)

        // Top header bar
        val hh = (b.height() * 0.21f).coerceIn(28f, 44f)
        p.color = 0x44000000
        c.drawRoundRect(RectF(b.left + 8f, b.top + 8f, b.right - 8f, b.top + hh), 12f, 12f, p)
        p.typeface = tf
        p.isFakeBoldText = true
        p.textAlign = Paint.Align.CENTER
        p.color = Color.WHITE
        p.textSize = (hh * 0.56f).coerceIn(13f, 21f)
        c.drawText(title, b.centerX(), b.top + hh * 0.72f + 2f, p)
        p.isFakeBoldText = false
    }

    internal fun drawTraitPills(c: Canvas, b: RectF, labels: List<String>, tf: Typeface, accent: Int) {
        val xStart = b.centerX() + b.width() * 0.06f
        val xEnd = b.right - 14f
        val yTop = b.top + b.height() * 0.28f
        val step = (b.height() * 0.22f).coerceIn(26f, 44f)
        p.typeface = tf
        p.textAlign = Paint.Align.CENTER
        p.textSize = (step * 0.44f).coerceIn(11f, 16f)
        for ((i, text) in labels.withIndex()) {
            val top = yTop + i * step
            val rect = RectF(xStart, top, xEnd, top + step * 0.78f)
            p.color = 0x550F172A
            c.drawRoundRect(rect, 10f, 10f, p)
            sp.color = accent
            sp.strokeWidth = 1.8f
            c.drawRoundRect(rect, 10f, 10f, sp)
            p.color = Color.WHITE
            c.drawText(text, rect.centerX(), rect.centerY() + p.textSize * 0.34f, p)
        }
    }
}
