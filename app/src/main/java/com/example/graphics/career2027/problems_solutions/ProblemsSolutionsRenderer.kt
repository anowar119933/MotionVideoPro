package com.example.graphics.career2027.problems_solutions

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
 * Folder 5: problems_solutions_2027/
 * 5 common freelancing problems (crimson/amber) and 5 actionable solutions (emerald/gold).
 */
object ProblemsSolutionsRenderer {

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
            Career2027AssetId.PROB_NO_CLIENT_REPLY -> { drawNoReplyBubble(canvas, s); true }
            Career2027AssetId.PROB_LANGUAGE_BARRIER -> { drawLanguageBarrier(canvas, s); true }
            Career2027AssetId.PROB_ACCOUNT_WARNING -> { drawWarningTriangle(canvas, s, t); true }
            Career2027AssetId.PROB_SCAM_BUYER -> { drawScamAlert(canvas, s); true }
            Career2027AssetId.PROB_TECH_ERROR -> { drawTechError(canvas, s); true }
            Career2027AssetId.SOL_IDEA_LIGHTBULB -> { drawIdeaBulb(canvas, s, t); true }
            Career2027AssetId.SOL_MENTORSHIP_LEARN -> { drawMentorship(canvas, s); true }
            Career2027AssetId.SOL_PORTFOLIO_BUILD -> { drawPortfolio(canvas, s); true }
            Career2027AssetId.SOL_AI_TRANSLATOR -> { drawAiTranslator(canvas, s); true }
            Career2027AssetId.SOL_CONSISTENCY_STEPS -> { drawConsistencySteps(canvas, s, t); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, b: RectF, id: Career2027AssetId, tf: Typeface, t: Float): Boolean {
        val isProblem = id.name.startsWith("PROB_")
        val label = when (id) {
            Career2027AssetId.PROB_NO_CLIENT_REPLY -> "সমস্যা: ক্লায়েন্ট রিপ্লাই দিচ্ছে না"
            Career2027AssetId.PROB_LANGUAGE_BARRIER -> "সমস্যা: ইংরেজি বলার ভয়"
            Career2027AssetId.PROB_ACCOUNT_WARNING -> "সতর্কতা: অ্যাকাউন্ট সাসপেন্ড ঝুঁকি"
            Career2027AssetId.SOL_IDEA_LIGHTBULB -> "সমাধান: স্মার্ট আইডিয়া ও কৌশল"
            Career2027AssetId.SOL_MENTORSHIP_LEARN -> "সমাধান: সঠিক মেন্টর ও গাইড"
            Career2027AssetId.SOL_PORTFOLIO_BUILD -> "সমাধান: শক্তিশালী পোর্টফোলিও"
            Career2027AssetId.SOL_AI_TRANSLATOR -> "সমাধান: এআই ট্রান্সলেটর সহায়তা"
            Career2027AssetId.SOL_CONSISTENCY_STEPS -> "সমাধান: ধৈর্য ও ধারাবাহিকতা"
            else -> return false
        }
        val top = if (isProblem) 0xFFB91C1C.toInt() else 0xFF059669.toInt()
        val bot = if (isProblem) 0xFF2B0A0A.toInt() else 0xFF022C22.toInt()
        val acc = if (isProblem) 0xFFF87171.toInt() else 0xFFFDE047.toInt()
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, b, top, bot, acc, tf, label)
        canvas.save()
        canvas.translate(b.centerX() - b.width() * 0.14f, b.centerY() + b.height() * 0.11f)
        drawBoxedGlyph(canvas, id, b.height() * 0.36f, t, acc)
        canvas.restore()
        val pills = if (isProblem) {
            listOf("সাধারণ সমস্যা", "ভয় পাবেন না", "সমাধান জানুন")
        } else {
            listOf("কার্যকর সমাধান", "নিয়মিত চেষ্টা", "সফলতার পথ")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, b, pills, tf, acc)
        return true
    }

    private fun drawNoReplyBubble(c: Canvas, s: Float) {
        p.color = 0xFFF8FAFC.toInt()
        c.drawRoundRect(RectF(-s * 0.68f, -s * 0.44f, s * 0.68f, s * 0.32f), s * 0.14f, s * 0.14f, p)
        p.color = 0xFF94A3B8.toInt()
        c.drawCircle(-s * 0.28f, -s * 0.06f, s * 0.09f, p)
        c.drawCircle(0f, -s * 0.06f, s * 0.09f, p)
        c.drawCircle(s * 0.28f, -s * 0.06f, s * 0.09f, p)
    }

    private fun drawLanguageBarrier(c: Canvas, s: Float) {
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.56f
        c.drawText("A / ?", 0f, s * 0.18f, p)
    }

    private fun drawWarningTriangle(c: Canvas, s: Float, t: Float) {
        val pulse = 1f + sin(t * 7f) * 0.06f
        c.save()
        c.scale(pulse, pulse)
        p.color = 0xFFFACC15.toInt()
        path.reset()
        path.moveTo(0f, -s * 0.68f)
        path.lineTo(s * 0.68f, s * 0.52f)
        path.lineTo(-s * 0.68f, s * 0.52f)
        path.close()
        c.drawPath(path, p)
        p.color = 0xFF0F172A.toInt()
        c.drawRect(-s * 0.08f, -s * 0.24f, s * 0.08f, s * 0.18f, p)
        c.drawCircle(0f, s * 0.34f, s * 0.08f, p)
        c.restore()
    }

    private fun drawScamAlert(c: Canvas, s: Float) {
        p.color = 0xFFEF4444.toInt()
        c.drawCircle(0f, 0f, s * 0.66f, p)
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.80f
        c.drawText("!", 0f, s * 0.28f, p)
    }

    private fun drawTechError(c: Canvas, s: Float) {
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(-s * 0.68f, -s * 0.48f, s * 0.68f, s * 0.48f), s * 0.10f, s * 0.10f, p)
        sp.color = 0xFFEF4444.toInt()
        sp.strokeWidth = (s * 0.10f).coerceAtLeast(2.8f)
        c.drawLine(-s * 0.28f, -s * 0.24f, s * 0.28f, s * 0.24f, sp)
        c.drawLine(s * 0.28f, -s * 0.24f, -s * 0.28f, s * 0.24f, sp)
    }

    private fun drawIdeaBulb(c: Canvas, s: Float, t: Float) {
        val glow = 0.8f + sin(t * 5f) * 0.2f
        p.color = Color.argb((120 * glow).toInt(), 253, 224, 71)
        c.drawCircle(0f, -s * 0.14f, s * 0.72f, p)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(0f, -s * 0.18f, s * 0.42f, p)
        p.color = 0xFFCBD5E1.toInt()
        c.drawRoundRect(RectF(-s * 0.20f, s * 0.22f, s * 0.20f, s * 0.56f), s * 0.06f, s * 0.06f, p)
    }

    private fun drawMentorship(c: Canvas, s: Float) {
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(-s * 0.28f, -s * 0.18f, s * 0.22f, p)
        c.drawRoundRect(RectF(-s * 0.52f, s * 0.08f, -s * 0.04f, s * 0.58f), s * 0.10f, s * 0.10f, p)
        p.color = Color.WHITE
        c.drawCircle(s * 0.30f, -s * 0.06f, s * 0.18f, p)
        c.drawRoundRect(RectF(s * 0.10f, s * 0.16f, s * 0.50f, s * 0.58f), s * 0.10f, s * 0.10f, p)
    }

    private fun drawPortfolio(c: Canvas, s: Float) {
        p.color = 0xFFFDE047.toInt()
        c.drawRoundRect(RectF(-s * 0.64f, -s * 0.36f, s * 0.64f, s * 0.54f), s * 0.10f, s * 0.10f, p)
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(-s * 0.24f, -s * 0.56f, s * 0.24f, -s * 0.34f), s * 0.06f, s * 0.06f, p)
        c.drawRect(-s * 0.44f, -s * 0.08f, s * 0.44f, s * 0.04f, p)
        c.drawRect(-s * 0.44f, s * 0.16f, s * 0.20f, s * 0.28f, p)
    }

    private fun drawAiTranslator(c: Canvas, s: Float) {
        p.color = Color.WHITE
        c.drawRoundRect(RectF(-s * 0.66f, -s * 0.48f, s * 0.12f, s * 0.18f), s * 0.10f, s * 0.10f, p)
        p.color = 0xFFFDE047.toInt()
        c.drawRoundRect(RectF(-s * 0.12f, -s * 0.18f, s * 0.66f, s * 0.48f), s * 0.10f, s * 0.10f, p)
        p.color = 0xFF0F172A.toInt()
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.36f
        c.drawText("A", -s * 0.28f, -s * 0.04f, p)
        c.drawText("অ", s * 0.28f, s * 0.28f, p)
    }

    private fun drawConsistencySteps(c: Canvas, s: Float, t: Float) {
        p.color = 0xFFFDE047.toInt()
        c.drawRect(-s * 0.62f, s * 0.24f, -s * 0.22f, s * 0.56f, p)
        c.drawRect(-s * 0.22f, -s * 0.04f, s * 0.18f, s * 0.56f, p)
        c.drawRect(s * 0.18f, -s * 0.34f, s * 0.60f, s * 0.56f, p)
        val hop = sin(t * 4f) * s * 0.06f
        p.color = Color.WHITE
        c.drawCircle(s * 0.38f, -s * 0.52f + hop, s * 0.14f, p)
    }
}
