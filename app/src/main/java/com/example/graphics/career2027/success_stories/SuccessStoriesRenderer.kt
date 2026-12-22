package com.example.graphics.career2027.success_stories

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.career2027.Career2027AssetId
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import kotlin.math.abs
import kotlin.math.sin

/**
 * Folder 3: success_stories_2027/
 * Emerald & gold success scenes: Focused freelancer, Zoom call, 5-star review,
 * order completion celebration, upward growth chart, golden trophy, money tree,
 * modern home office, and happy supported family.
 */
object SuccessStoriesRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()

    fun drawBoxedGlyph(canvas: Canvas, id: Career2027AssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        val s = radius * 0.90f
        return when (id) {
            Career2027AssetId.SUCC_FOCUSED_FREELANCER -> { drawFocusedFreelancer(canvas, s, t); true }
            Career2027AssetId.SUCC_CLIENT_ZOOM_CALL -> { drawZoomCall(canvas, s, t); true }
            Career2027AssetId.SUCC_FIVE_STAR_RATING -> { drawFiveStars(canvas, s, t); true }
            Career2027AssetId.SUCC_ORDER_COMPLETE_DOLLAR -> { drawCelebratingOrder(canvas, s, t); true }
            Career2027AssetId.SUCC_UPWARD_GROWTH -> { drawUpwardChart(canvas, s, t); true }
            Career2027AssetId.SUCC_GOLDEN_TROPHY -> { drawGoldenTrophy(canvas, s, t); true }
            Career2027AssetId.SUCC_MONEY_TREE -> { drawMoneyTree(canvas, s, t); true }
            Career2027AssetId.SUCC_HOME_OFFICE -> { drawHomeOffice(canvas, s); true }
            Career2027AssetId.SUCC_HAPPY_FAMILY -> { drawHappyFamily(canvas, s, t); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, b: RectF, id: Career2027AssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            Career2027AssetId.SUCC_FOCUSED_FREELANCER -> "মনোযোগী পরিশ্রম ও সাফল্য"
            Career2027AssetId.SUCC_CLIENT_ZOOM_CALL -> "বিদেশি ক্লায়েন্টের সাথে মিটিং"
            Career2027AssetId.SUCC_FIVE_STAR_RATING -> "ফাইভ-স্টার রিভিউ ও আস্থা"
            Career2027AssetId.SUCC_ORDER_COMPLETE_DOLLAR -> "অর্ডার কমপ্লিট ও ডলার ইনকাম!"
            Career2027AssetId.SUCC_UPWARD_GROWTH -> "দ্রুত আয় বৃদ্ধি ও উন্নতি"
            Career2027AssetId.SUCC_GOLDEN_TROPHY -> "সফলতার ট্রফি ও অর্জন"
            Career2027AssetId.SUCC_MONEY_TREE -> "প্যাসিভ ইনকাম ও আর্থিক মুক্তি"
            Career2027AssetId.SUCC_HOME_OFFICE -> "নিজের স্মার্ট হোম অফিস"
            Career2027AssetId.SUCC_HAPPY_FAMILY -> "পরিবারের মুখে হাসি"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, b, 0xFF059669.toInt(), 0xFF022C22.toInt(), 0xFFFDE047.toInt(), tf, label)
        canvas.save()
        canvas.translate(b.centerX() - b.width() * 0.14f, b.centerY() + b.height() * 0.11f)
        drawBoxedGlyph(canvas, id, b.height() * 0.36f, t, 0xFFFDE047.toInt())
        canvas.restore()
        val pills = when (id) {
            Career2027AssetId.SUCC_FIVE_STAR_RATING -> listOf("★★★★★ 5.0", "সন্তুষ্ট বায়ার", "ভালো ফিডব্যাক")
            Career2027AssetId.SUCC_ORDER_COMPLETE_DOLLAR -> listOf("Order Delivered", "ডলার রিসিভ", "সফলতা")
            Career2027AssetId.SUCC_HAPPY_FAMILY -> listOf("পরিবারকে সাপোর্ট", "আত্মনির্ভরশীল", "হাসিমুখ")
            else -> listOf("নিয়মিত প্র্যাকটিস", "আর্থিক স্বাধীনতা", "২০২৭ লক্ষ্য")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, b, pills, tf, 0xFFFDE047.toInt())
        return true
    }

    private fun drawFocusedFreelancer(c: Canvas, s: Float, t: Float) {
        // Warm lamp glow
        p.color = 0x33FDE047
        c.drawCircle(0f, -s * 0.18f, s * 0.72f, p)
        // Head + shirt
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(0f, -s * 0.28f, s * 0.26f, p)
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(-s * 0.44f, 0f, s * 0.44f, s * 0.48f), s * 0.12f, s * 0.12f, p)
        // Open laptop
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(-s * 0.56f, s * 0.16f, s * 0.56f, s * 0.62f), s * 0.08f, s * 0.08f, p)
        p.color = if (sin(t * 5f) > 0f) 0xFF34D399.toInt() else 0xFF6EE7B7.toInt()
        c.drawCircle(0f, s * 0.39f, s * 0.08f, p)
    }

    private fun drawZoomCall(c: Canvas, s: Float, t: Float) {
        // Video call monitor
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(-s * 0.72f, -s * 0.50f, s * 0.72f, s * 0.48f), s * 0.12f, s * 0.12f, p)
        // Split callers inside screen
        p.color = 0xFF2563EB.toInt()
        c.drawRoundRect(RectF(-s * 0.60f, -s * 0.36f, -s * 0.06f, s * 0.34f), s * 0.06f, s * 0.06f, p)
        p.color = 0xFF059669.toInt()
        c.drawRoundRect(RectF(s * 0.06f, -s * 0.36f, s * 0.60f, s * 0.34f), s * 0.06f, s * 0.06f, p)
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(-s * 0.33f, -s * 0.08f, s * 0.14f, p)
        c.drawCircle(s * 0.33f, -s * 0.08f, s * 0.14f, p)
        // Live dot
        p.color = if (sin(t * 6f) > 0f) 0xFF4ADE80.toInt() else Color.WHITE
        c.drawCircle(0f, -s * 0.42f, s * 0.07f, p)
    }

    private fun drawFiveStars(c: Canvas, s: Float, t: Float) {
        val bounce = abs(sin(t * 4f)) * s * 0.08f
        p.color = 0xFFFDE047.toInt()
        val xs = listOf(-0.64f, -0.32f, 0f, 0.32f, 0.64f)
        for ((i, xf) in xs.withIndex()) {
            val lift = if (i == 2) bounce * 1.4f else bounce * 0.6f
            c.drawCircle(xf * s, -lift, s * 0.14f, p)
        }
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.38f
        c.drawText("5.0 ★", 0f, s * 0.56f, p)
    }

    private fun drawCelebratingOrder(c: Canvas, s: Float, t: Float) {
        val jump = abs(sin(t * 5f)) * s * 0.10f
        c.save()
        c.translate(0f, -jump)
        // Golden sunburst
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(0f, 0f, s * 0.62f, p)
        p.color = 0xFF047857.toInt()
        c.drawCircle(0f, 0f, s * 0.48f, p)
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.12f).coerceAtLeast(3f)
        path.reset()
        path.moveTo(-s * 0.22f, 0f)
        path.lineTo(-s * 0.04f, s * 0.20f)
        path.lineTo(s * 0.28f, -s * 0.20f)
        c.drawPath(path, sp)
        c.restore()
    }

    private fun drawUpwardChart(c: Canvas, s: Float, t: Float) {
        val shift = sin(t * 3f) * s * 0.04f
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.12f).coerceAtLeast(3f)
        path.reset()
        path.moveTo(-s * 0.66f, s * 0.46f)
        path.lineTo(-s * 0.22f, s * 0.08f)
        path.lineTo(s * 0.12f, s * 0.24f)
        path.lineTo(s * 0.60f, -s * 0.48f + shift)
        c.drawPath(path, sp)
        // Arrow head
        p.color = 0xFFFDE047.toInt()
        path.reset()
        path.moveTo(s * 0.66f, -s * 0.56f + shift)
        path.lineTo(s * 0.34f, -s * 0.48f + shift)
        path.lineTo(s * 0.58f, -s * 0.22f + shift)
        path.close()
        c.drawPath(path, p)
    }

    private fun drawGoldenTrophy(c: Canvas, s: Float, t: Float) {
        val bob = sin(t * 3.5f) * s * 0.05f
        c.save()
        c.translate(0f, bob)
        p.color = 0xFFFACC15.toInt()
        c.drawArc(RectF(-s * 0.46f, -s * 0.62f, s * 0.46f, s * 0.18f), 0f, 180f, true, p)
        c.drawRect(-s * 0.46f, -s * 0.58f, s * 0.46f, -s * 0.20f, p)
        c.drawRect(-s * 0.10f, s * 0.14f, s * 0.10f, s * 0.48f, p)
        c.drawRoundRect(RectF(-s * 0.36f, s * 0.44f, s * 0.36f, s * 0.64f), s * 0.06f, s * 0.06f, p)
        c.restore()
    }

    private fun drawMoneyTree(c: Canvas, s: Float, t: Float) {
        val sway = sin(t * 2.5f) * 3f
        c.save()
        c.rotate(sway)
        p.color = 0xFF92400E.toInt()
        c.drawRoundRect(RectF(-s * 0.12f, s * 0.06f, s * 0.12f, s * 0.66f), s * 0.04f, s * 0.04f, p)
        p.color = 0xFF22C55E.toInt()
        c.drawCircle(0f, -s * 0.22f, s * 0.44f, p)
        p.color = 0xFFFDE047.toInt()
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.42f
        c.drawText("$", 0f, -s * 0.08f, p)
        c.restore()
    }

    private fun drawHomeOffice(c: Canvas, s: Float) {
        // Desk
        p.color = 0xFFB45309.toInt()
        c.drawRoundRect(RectF(-s * 0.72f, s * 0.22f, s * 0.72f, s * 0.38f), s * 0.05f, s * 0.05f, p)
        // Monitor
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(-s * 0.46f, -s * 0.46f, s * 0.46f, s * 0.14f), s * 0.08f, s * 0.08f, p)
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(-s * 0.38f, -s * 0.38f, s * 0.38f, s * 0.06f), s * 0.04f, s * 0.04f, p)
        p.color = Color.WHITE
        c.drawRect(-s * 0.08f, s * 0.14f, s * 0.08f, s * 0.24f, p)
    }

    private fun drawHappyFamily(c: Canvas, s: Float, t: Float) {
        val beat = 1f + sin(t * 4f) * 0.06f
        p.color = 0xFFFDE047.toInt()
        for (x in listOf(-0.42f, 0f, 0.42f)) {
            val rHead = if (x == 0f) s * 0.18f else s * 0.15f
            c.drawCircle(x * s, -s * 0.06f, rHead, p)
            c.drawRoundRect(RectF(x * s - rHead * 1.1f, rHead * 0.8f, x * s + rHead * 1.1f, s * 0.56f), s * 0.08f, s * 0.08f, p)
        }
        c.save()
        c.translate(0f, -s * 0.48f)
        c.scale(beat, beat)
        p.color = 0xFFEF4444.toInt()
        c.drawCircle(0f, 0f, s * 0.14f, p)
        c.restore()
    }
}
