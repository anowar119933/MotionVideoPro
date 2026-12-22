package com.example.graphics.career2027.failure_laziness

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.career2027.Career2027AssetId
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import kotlin.math.sin

/**
 * Folder 4: failure_laziness_2027/
 * Bold crimson/amber cautionary visuals for laziness, wasted time, empty wallet,
 * downward loss chart, rejected orders, replaced by AI, stressed character, and empty inbox.
 */
object FailureLazinessRenderer {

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
            Career2027AssetId.FAIL_ENDLESS_SCROLLING -> { drawEndlessScroll(canvas, s, t); true }
            Career2027AssetId.FAIL_WASTING_TIME_CLOCK -> { drawWastingClock(canvas, s, t); true }
            Career2027AssetId.FAIL_GAMING_GOSSIP -> { drawGamepadWaste(canvas, s); true }
            Career2027AssetId.FAIL_EMPTY_WALLET -> { drawEmptyWallet(canvas, s); true }
            Career2027AssetId.FAIL_DOWNWARD_LOSS -> { drawDownwardLoss(canvas, s, t); true }
            Career2027AssetId.FAIL_ORDER_REJECTED -> { drawOrderRejected(canvas, s); true }
            Career2027AssetId.FAIL_REPLACED_BY_AI -> { drawReplacedByAi(canvas, s, t); true }
            Career2027AssetId.FAIL_STRESSED_PERSON -> { drawStressedPerson(canvas, s, t); true }
            Career2027AssetId.FAIL_EMPTY_INBOX -> { drawEmptyInbox(canvas, s); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, b: RectF, id: Career2027AssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            Career2027AssetId.FAIL_ENDLESS_SCROLLING -> "অলসতা: অকারণে রিলস স্ক্রলিং"
            Career2027AssetId.FAIL_WASTING_TIME_CLOCK -> "দেরি ও মূল্যবান সময় নষ্ট"
            Career2027AssetId.FAIL_GAMING_GOSSIP -> "কাজের বদলে গেম ও আড্ডা"
            Career2027AssetId.FAIL_EMPTY_WALLET -> "খালি মানিব্যাগ ও আর্থিক সংকট"
            Career2027AssetId.FAIL_DOWNWARD_LOSS -> "ব্যর্থতা ও লাল ক্ষতির গ্রাফ"
            Career2027AssetId.FAIL_ORDER_REJECTED -> "অর্ডার বাতিল / রিজেক্টেড!"
            Career2027AssetId.FAIL_REPLACED_BY_AI -> "কাজ না শিখলে এআই ঝুঁকি"
            Career2027AssetId.FAIL_STRESSED_PERSON -> "হতাশা ও মানসিক চাপ"
            Career2027AssetId.FAIL_EMPTY_INBOX -> "শূন্য ইনবক্স: কোনো অর্ডার নেই"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, b, 0xFF991B1B.toInt(), 0xFF2B0A0A.toInt(), 0xFFF87171.toInt(), tf, label)
        canvas.save()
        canvas.translate(b.centerX() - b.width() * 0.14f, b.centerY() + b.height() * 0.11f)
        drawBoxedGlyph(canvas, id, b.height() * 0.36f, t, 0xFFF87171.toInt())
        canvas.restore()
        val pills = when (id) {
            Career2027AssetId.FAIL_ENDLESS_SCROLLING -> listOf("ঘণ্টার পর ঘণ্টা", "সময় অপচয়", "ভবিষ্যৎ ক্ষতি")
            Career2027AssetId.FAIL_REPLACED_BY_AI -> listOf("পুরোনো স্কিল", "AI রিপ্লেসমেন্ট", "এখনই শিখুন")
            Career2027AssetId.FAIL_EMPTY_INBOX -> listOf("0 মেসেজ", "কাজ না থাকা", "দক্ষতার অভাব")
            else -> listOf("সতর্কবার্তা", "অবহেলার ফল", "পরিবর্তন আনুন")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, b, pills, tf, 0xFFF87171.toInt())
        return true
    }

    private fun drawEndlessScroll(c: Canvas, s: Float, t: Float) {
        val scroll = (t * 2.2f % 1f) * s * 0.50f
        // Phone frame
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(-s * 0.44f, -s * 0.70f, s * 0.44f, s * 0.70f), s * 0.12f, s * 0.12f, p)
        // Scrolling feed cards
        p.color = 0xFFF87171.toInt()
        c.drawRoundRect(RectF(-s * 0.32f, -s * 0.48f + scroll, s * 0.32f, -s * 0.14f + scroll), s * 0.06f, s * 0.06f, p)
        p.color = 0xFFFDE047.toInt()
        c.drawRoundRect(RectF(-s * 0.32f, -s * 0.04f + scroll, s * 0.32f, s * 0.28f + scroll), s * 0.06f, s * 0.06f, p)
    }

    private fun drawWastingClock(c: Canvas, s: Float, t: Float) {
        p.color = Color.WHITE
        c.drawCircle(0f, 0f, s * 0.64f, p)
        sp.color = 0xFFEF4444.toInt()
        sp.strokeWidth = (s * 0.10f).coerceAtLeast(2.6f)
        c.drawCircle(0f, 0f, s * 0.64f, sp)
        c.save()
        c.rotate((t * 180f) % 360f)
        sp.color = 0xFF0F172A.toInt()
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.2f)
        c.drawLine(0f, 0f, 0f, -s * 0.42f, sp)
        c.restore()
        sp.color = 0xFFEF4444.toInt()
        c.drawLine(0f, 0f, s * 0.28f, s * 0.10f, sp)
    }

    private fun drawGamepadWaste(c: Canvas, s: Float) {
        p.color = 0xFF475569.toInt()
        c.drawRoundRect(RectF(-s * 0.72f, -s * 0.36f, s * 0.72f, s * 0.38f), s * 0.30f, s * 0.30f, p)
        p.color = Color.WHITE
        c.drawRect(-s * 0.46f, -s * 0.06f, -s * 0.22f, s * 0.06f, p)
        c.drawRect(-s * 0.38f, -s * 0.14f, -s * 0.30f, s * 0.14f, p)
        p.color = 0xFFEF4444.toInt()
        c.drawCircle(s * 0.34f, -s * 0.08f, s * 0.08f, p)
        c.drawCircle(s * 0.48f, s * 0.08f, s * 0.08f, p)
    }

    private fun drawEmptyWallet(c: Canvas, s: Float) {
        p.color = 0xFF78350F.toInt()
        c.drawRoundRect(RectF(-s * 0.68f, -s * 0.42f, s * 0.68f, s * 0.48f), s * 0.12f, s * 0.12f, p)
        sp.color = 0xFFEF4444.toInt()
        sp.strokeWidth = (s * 0.12f).coerceAtLeast(3f)
        c.drawLine(-s * 0.26f, -s * 0.18f, s * 0.26f, s * 0.24f, sp)
        c.drawLine(s * 0.26f, -s * 0.18f, -s * 0.26f, s * 0.24f, sp)
    }

    private fun drawDownwardLoss(c: Canvas, s: Float, t: Float) {
        val drop = sin(t * 4f) * s * 0.04f
        sp.color = 0xFFEF4444.toInt()
        sp.strokeWidth = (s * 0.12f).coerceAtLeast(3f)
        path.reset()
        path.moveTo(-s * 0.66f, -s * 0.46f)
        path.lineTo(-s * 0.20f, -s * 0.08f)
        path.lineTo(s * 0.12f, -s * 0.24f)
        path.lineTo(s * 0.58f, s * 0.48f + drop)
        c.drawPath(path, sp)
        p.color = 0xFFEF4444.toInt()
        path.reset()
        path.moveTo(s * 0.66f, s * 0.56f + drop)
        path.lineTo(s * 0.34f, s * 0.48f + drop)
        path.lineTo(s * 0.58f, s * 0.22f + drop)
        path.close()
        c.drawPath(path, p)
    }

    private fun drawOrderRejected(c: Canvas, s: Float) {
        sp.color = 0xFFEF4444.toInt()
        sp.strokeWidth = (s * 0.14f).coerceAtLeast(3.5f)
        c.drawCircle(0f, 0f, s * 0.64f, sp)
        c.drawLine(-s * 0.34f, -s * 0.34f, s * 0.34f, s * 0.34f, sp)
        c.drawLine(s * 0.34f, -s * 0.34f, -s * 0.34f, s * 0.34f, sp)
    }

    private fun drawReplacedByAi(c: Canvas, s: Float, t: Float) {
        val j = sin(t * 7f) * s * 0.03f
        // Robot side
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(-s * 0.66f, -s * 0.36f, -s * 0.08f, s * 0.36f), s * 0.12f, s * 0.12f, p)
        // Human side fading/red warning
        p.color = 0xFFEF4444.toInt()
        c.drawCircle(s * 0.38f + j, -s * 0.18f, s * 0.20f, p)
        c.drawRoundRect(RectF(s * 0.18f + j, s * 0.06f, s * 0.58f + j, s * 0.46f), s * 0.08f, s * 0.08f, p)
    }

    private fun drawStressedPerson(c: Canvas, s: Float, t: Float) {
        val j = sin(t * 9f) * s * 0.03f
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(j, 0f, s * 0.42f, p)
        sp.color = 0xFFE5B58B.toInt()
        sp.strokeWidth = (s * 0.14f).coerceAtLeast(3.5f)
        c.drawLine(-s * 0.56f, s * 0.42f, -s * 0.28f, -s * 0.30f, sp)
        c.drawLine(s * 0.56f, s * 0.42f, s * 0.28f, -s * 0.30f, sp)
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(-s * 0.14f + j, -s * 0.04f, s * 0.055f, p)
        c.drawCircle(s * 0.14f + j, -s * 0.04f, s * 0.055f, p)
        sp.color = 0xFF0F172A.toInt()
        sp.strokeWidth = (s * 0.06f).coerceAtLeast(2f)
        c.drawArc(RectF(-s * 0.16f + j, s * 0.12f, s * 0.16f + j, s * 0.32f), 200f, 140f, false, sp)
    }

    private fun drawEmptyInbox(c: Canvas, s: Float) {
        p.color = 0xFFCBD5E1.toInt()
        c.drawRoundRect(RectF(-s * 0.68f, -s * 0.38f, s * 0.68f, s * 0.48f), s * 0.10f, s * 0.10f, p)
        p.color = 0xFF0F172A.toInt()
        c.drawRect(-s * 0.46f, -s * 0.14f, s * 0.46f, s * 0.18f, p)
        p.color = 0xFFEF4444.toInt()
        c.drawCircle(s * 0.46f, -s * 0.36f, s * 0.22f, p)
        p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.28f
        p.isFakeBoldText = true
        c.drawText("0", s * 0.46f, -s * 0.27f, p)
        p.isFakeBoldText = false
    }
}
