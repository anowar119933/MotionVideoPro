package com.example.graphics.career2027.skills_career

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
 * Folder 1: career_skills_2027/
 * 2027 high-demand skills (AI/Automation, Digital Marketing, Creative/Tech)
 * plus 3 animated Career Roadmap hero scenes.
 */
object SkillsCareer2027Renderer {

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
            Career2027AssetId.SKILL_AI_AGENT -> { drawAiAgent(canvas, s, t); true }
            Career2027AssetId.SKILL_PROMPT_ENG -> { drawPromptBox(canvas, s, t); true }
            Career2027AssetId.SKILL_WORKFLOW_NODES -> { drawWorkflowNodes(canvas, s, t); true }
            Career2027AssetId.SKILL_NO_CODE_BLOCKS -> { drawNoCodeBlocks(canvas, s); true }
            Career2027AssetId.SKILL_AI_VOICE_VIDEO -> { drawAiVoiceVideo(canvas, s, t); true }
            Career2027AssetId.SKILL_SEO_ROCKET -> { drawSeoRocket(canvas, s, t); true }
            Career2027AssetId.SKILL_MONETIZATION_DOLLAR -> { drawDollarBadge(canvas, s, t); true }
            Career2027AssetId.SKILL_ADS_TARGET -> { drawTarget(canvas, s); true }
            Career2027AssetId.SKILL_AFFILIATE_LINK -> { drawChainLink(canvas, s); true }
            Career2027AssetId.SKILL_ECOMMERCE_CART -> { drawCart(canvas, s); true }
            Career2027AssetId.SKILL_VIDEO_EDITOR -> { drawTimeline(canvas, s, t); true }
            Career2027AssetId.SKILL_UI_UX_WIREFRAME -> { drawWireframe(canvas, s); true }
            Career2027AssetId.SKILL_WEB_DEV_CODE -> { drawCodeBrackets(canvas, s); true }
            Career2027AssetId.SKILL_DATA_ANALYTICS -> { drawAnalyticsBars(canvas, s, t); true }
            Career2027AssetId.SKILL_CYBER_SECURITY -> { drawShield(canvas, s); true }
            Career2027AssetId.ROADMAP_GOAL_2027 -> { draw2027Mini(canvas, s); true }
            Career2027AssetId.ROADMAP_SKILL_LEVEL_UP -> { drawLevelBarMini(canvas, s, t); true }
            Career2027AssetId.ROADMAP_GLOBAL_REMOTE -> { drawGlobeRemote(canvas, s, t); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, b: RectF, id: Career2027AssetId, tf: Typeface, t: Float): Boolean {
        return when (id) {
            Career2027AssetId.ROADMAP_GOAL_2027 -> {
                PoliticsCharactersRenderer.drawCardBackdrop(canvas, b, 0xFF047857.toInt(), 0xFF0F172A.toInt(), 0xFFFDE047.toInt(), tf, "২০২৭ ক্যারিয়ার রোডম্যাপ ও লক্ষ্য")
                val card = RectF(b.left + 20f, b.top + b.height() * 0.28f, b.centerX() + 14f, b.bottom - 14f)
                p.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(card, 16f, 16f, p)
                p.color = 0xFFFDE047.toInt()
                canvas.drawRoundRect(RectF(card.left, card.top, card.right, card.top + card.height() * 0.28f), 14f, 14f, p)
                p.typeface = tf
                p.isFakeBoldText = true
                p.textAlign = Paint.Align.CENTER
                p.color = 0xFF0F172A.toInt()
                p.textSize = (card.height() * 0.16f).coerceIn(12f, 18f)
                canvas.drawText("GOAL TARGET", card.centerX(), card.top + card.height() * 0.20f, p)
                p.color = 0xFF34D399.toInt()
                p.textSize = (card.height() * 0.40f).coerceIn(28f, 44f)
                canvas.drawText("2027", card.centerX(), card.centerY() + card.height() * 0.26f, p)
                p.isFakeBoldText = false
                PoliticsCharactersRenderer.drawTraitPills(canvas, b, listOf("এআই ও অটোমেশন", "হাই-ডিমান্ড স্কিল", "সফল ভবিষ্যৎ"), tf, 0xFFFDE047.toInt())
                true
            }
            Career2027AssetId.ROADMAP_SKILL_LEVEL_UP -> {
                PoliticsCharactersRenderer.drawCardBackdrop(canvas, b, 0xFF059669.toInt(), 0xFF022C22.toInt(), 0xFF4ADE80.toInt(), tf, "স্কিল আপগ্রেড ও লেভেল আপ")
                val left = b.left + 22f
                val right = b.centerX() + 18f
                val top = b.top + b.height() * 0.34f
                val h = (b.height() * 0.16f).coerceIn(18f, 26f)
                val prog = (sin(t * 1.8f) * 0.5f + 0.5f).coerceIn(0.35f, 0.98f)
                val labels = listOf("AI / Prompt", "Video / Design", "Marketing")
                p.typeface = tf
                p.textAlign = Paint.Align.LEFT
                p.textSize = (h * 0.56f).coerceIn(10f, 14f)
                for (i in 0..2) {
                    val yy = top + i * (h + 18f)
                    p.color = Color.WHITE
                    canvas.drawText(labels[i], left, yy - 4f, p)
                    p.color = 0x55000000
                    canvas.drawRoundRect(RectF(left, yy, right, yy + h * 0.65f), 8f, 8f, p)
                    val pct = (prog - i * 0.08f).coerceIn(0.25f, 1f)
                    p.color = if (i == 0) 0xFFFDE047.toInt() else 0xFF4ADE80.toInt()
                    canvas.drawRoundRect(RectF(left, yy, left + (right - left) * pct, yy + h * 0.65f), 8f, 8f, p)
                }
                PoliticsCharactersRenderer.drawTraitPills(canvas, b, listOf("প্রতিদিন শিখুন", "প্র্যাকটিস", "দক্ষতা বৃদ্ধি"), tf, 0xFF4ADE80.toInt())
                true
            }
            Career2027AssetId.ROADMAP_GLOBAL_REMOTE -> {
                PoliticsCharactersRenderer.drawCardBackdrop(canvas, b, 0xFF0284C7.toInt(), 0xFF082F49.toInt(), 0xFF7DD3FC.toInt(), tf, "রিমোট জব ও গ্লোবাল ক্লায়েন্ট")
                canvas.save()
                canvas.translate(b.centerX() - b.width() * 0.14f, b.centerY() + b.height() * 0.10f)
                drawGlobeRemote(canvas, b.height() * 0.36f, t)
                canvas.restore()
                PoliticsCharactersRenderer.drawTraitPills(canvas, b, listOf("ঘরে বসে কাজ", "বিদেশি ক্লায়েন্ট", "ডলার ইনকাম"), tf, 0xFF7DD3FC.toInt())
                true
            }
            else -> false
        }
    }

    private fun drawAiAgent(c: Canvas, s: Float, t: Float) {
        val pulse = 1f + sin(t * 4f) * 0.05f
        c.save()
        c.scale(pulse, pulse)
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(-s * 0.56f, -s * 0.42f, s * 0.56f, s * 0.46f), s * 0.18f, s * 0.18f, p)
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.07f).coerceAtLeast(2f)
        c.drawLine(0f, -s * 0.42f, 0f, -s * 0.68f, sp)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(0f, -s * 0.72f, s * 0.10f, p)
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(-s * 0.22f, -s * 0.02f, s * 0.12f, p)
        c.drawCircle(s * 0.22f, -s * 0.02f, s * 0.12f, p)
        p.color = 0xFF4ADE80.toInt()
        c.drawCircle(-s * 0.22f, -s * 0.02f, s * 0.05f, p)
        c.drawCircle(s * 0.22f, -s * 0.02f, s * 0.05f, p)
        c.drawRoundRect(RectF(-s * 0.22f, s * 0.22f, s * 0.22f, s * 0.30f), s * 0.04f, s * 0.04f, p)
        c.restore()
    }

    private fun drawPromptBox(c: Canvas, s: Float, t: Float) {
        p.color = Color.WHITE
        c.drawRoundRect(RectF(-s * 0.72f, -s * 0.44f, s * 0.72f, s * 0.44f), s * 0.12f, s * 0.12f, p)
        p.color = 0xFF0EA5E9.toInt()
        c.drawRect(-s * 0.56f, -s * 0.18f, s * 0.16f, -s * 0.04f, p)
        if (sin(t * 7f) > 0f) {
            p.color = 0xFF0F172A.toInt()
            c.drawRect(s * 0.22f, -s * 0.24f, s * 0.29f, s * 0.04f, p)
        }
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(s * 0.48f, s * 0.20f, s * 0.14f, p)
    }

    private fun drawWorkflowNodes(c: Canvas, s: Float, t: Float) {
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.06f).coerceAtLeast(2f)
        c.drawLine(-s * 0.52f, -s * 0.32f, 0f, 0f, sp)
        c.drawLine(0f, 0f, s * 0.52f, -s * 0.32f, sp)
        c.drawLine(0f, 0f, s * 0.46f, s * 0.44f, sp)
        c.drawLine(-s * 0.52f, -s * 0.32f, -s * 0.46f, s * 0.44f, sp)
        val pulse = 1f + sin(t * 5f) * 0.12f
        p.color = 0xFF34D399.toInt()
        c.drawCircle(0f, 0f, s * 0.20f * pulse, p)
        p.color = Color.WHITE
        c.drawCircle(-s * 0.52f, -s * 0.32f, s * 0.16f, p)
        c.drawCircle(s * 0.52f, -s * 0.32f, s * 0.16f, p)
        c.drawCircle(s * 0.46f, s * 0.44f, s * 0.16f, p)
        c.drawCircle(-s * 0.46f, s * 0.44f, s * 0.16f, p)
    }

    private fun drawNoCodeBlocks(c: Canvas, s: Float) {
        p.color = 0xFFFDE047.toInt()
        c.drawRoundRect(RectF(-s * 0.60f, -s * 0.56f, -s * 0.06f, -s * 0.04f), s * 0.10f, s * 0.10f, p)
        p.color = 0xFF34D399.toInt()
        c.drawRoundRect(RectF(s * 0.06f, -s * 0.56f, s * 0.60f, -s * 0.04f), s * 0.10f, s * 0.10f, p)
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(-s * 0.60f, s * 0.06f, s * 0.60f, s * 0.56f), s * 0.10f, s * 0.10f, p)
    }

    private fun drawAiVoiceVideo(c: Canvas, s: Float, t: Float) {
        p.color = 0xFFEF4444.toInt()
        c.drawRoundRect(RectF(-s * 0.66f, -s * 0.44f, s * 0.66f, s * 0.44f), s * 0.16f, s * 0.16f, p)
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.14f, -s * 0.24f)
        path.lineTo(s * 0.26f, 0f)
        path.lineTo(-s * 0.14f, s * 0.24f)
        path.close()
        c.drawPath(path, p)
        // Pulsing sound dot
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(-s * 0.40f, 0f, s * (0.08f + 0.04f * abs(sin(t * 6f))), p)
    }

    private fun drawSeoRocket(c: Canvas, s: Float, t: Float) {
        val lift = sin(t * 5f) * s * 0.05f
        c.save()
        c.translate(0f, lift)
        c.rotate(-35f)
        p.color = Color.WHITE
        path.reset()
        path.moveTo(0f, -s * 0.72f)
        path.quadTo(s * 0.30f, -s * 0.18f, s * 0.20f, s * 0.34f)
        path.lineTo(-s * 0.20f, s * 0.34f)
        path.quadTo(-s * 0.30f, -s * 0.18f, 0f, -s * 0.72f)
        path.close()
        c.drawPath(path, p)
        p.color = 0xFF22C55E.toInt()
        c.drawCircle(0f, -s * 0.16f, s * 0.12f, p)
        p.color = 0xFFF97316.toInt()
        c.drawRect(-s * 0.12f, s * 0.34f, s * 0.12f, s * 0.62f, p)
        c.restore()
    }

    private fun drawDollarBadge(c: Canvas, s: Float, t: Float) {
        val pulse = 1f + sin(t * 4f) * 0.06f
        c.save()
        c.scale(pulse, pulse)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(0f, 0f, s * 0.68f, p)
        p.color = 0xFF047857.toInt()
        c.drawCircle(0f, 0f, s * 0.54f, p)
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.72f
        c.drawText("$", 0f, s * 0.25f, p)
        c.restore()
    }

    private fun drawTarget(c: Canvas, s: Float) {
        p.color = Color.WHITE
        c.drawCircle(0f, 0f, s * 0.68f, p)
        p.color = 0xFFEF4444.toInt()
        c.drawCircle(0f, 0f, s * 0.46f, p)
        p.color = Color.WHITE
        c.drawCircle(0f, 0f, s * 0.24f, p)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(0f, 0f, s * 0.10f, p)
    }

    private fun drawChainLink(c: Canvas, s: Float) {
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.13f).coerceAtLeast(3f)
        c.drawRoundRect(RectF(-s * 0.62f, -s * 0.24f, s * 0.06f, s * 0.24f), s * 0.22f, s * 0.22f, sp)
        sp.color = Color.WHITE
        c.drawRoundRect(RectF(-s * 0.06f, -s * 0.24f, s * 0.62f, s * 0.24f), s * 0.22f, s * 0.22f, sp)
    }

    private fun drawCart(c: Canvas, s: Float) {
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.10f).coerceAtLeast(2.6f)
        path.reset()
        path.moveTo(-s * 0.66f, -s * 0.42f)
        path.lineTo(-s * 0.44f, -s * 0.42f)
        path.lineTo(-s * 0.28f, s * 0.28f)
        path.lineTo(s * 0.56f, s * 0.28f)
        path.lineTo(s * 0.70f, -s * 0.22f)
        path.lineTo(-s * 0.36f, -s * 0.22f)
        c.drawPath(path, sp)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(-s * 0.22f, s * 0.50f, s * 0.12f, p)
        c.drawCircle(s * 0.46f, s * 0.50f, s * 0.12f, p)
    }

    private fun drawTimeline(c: Canvas, s: Float, t: Float) {
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(-s * 0.72f, -s * 0.50f, s * 0.72f, s * 0.50f), s * 0.10f, s * 0.10f, p)
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(-s * 0.60f, -s * 0.34f, s * 0.10f, -s * 0.12f), s * 0.04f, s * 0.04f, p)
        p.color = 0xFF4ADE80.toInt()
        c.drawRoundRect(RectF(-s * 0.34f, 0f, s * 0.58f, s * 0.22f), s * 0.04f, s * 0.04f, p)
        val px = -s * 0.52f + ((t * 0.6f) % 1f) * s * 1.04f
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.06f).coerceAtLeast(2f)
        c.drawLine(px, -s * 0.48f, px, s * 0.48f, sp)
    }

    private fun drawWireframe(c: Canvas, s: Float) {
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.07f).coerceAtLeast(2f)
        c.drawRoundRect(RectF(-s * 0.68f, -s * 0.54f, s * 0.68f, s * 0.54f), s * 0.08f, s * 0.08f, sp)
        p.color = 0xFFFDE047.toInt()
        c.drawRect(-s * 0.54f, -s * 0.38f, s * 0.54f, -s * 0.16f, p)
        p.color = 0xFF38BDF8.toInt()
        c.drawRect(-s * 0.54f, -s * 0.04f, -s * 0.06f, s * 0.38f, p)
        p.color = 0xFF4ADE80.toInt()
        c.drawRect(s * 0.06f, -s * 0.04f, s * 0.54f, s * 0.38f, p)
    }

    private fun drawCodeBrackets(c: Canvas, s: Float) {
        p.color = 0xFFFDE047.toInt()
        p.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.72f
        c.drawText("</>", 0f, s * 0.25f, p)
    }

    private fun drawAnalyticsBars(c: Canvas, s: Float, t: Float) {
        val h1 = 0.36f + 0.08f * sin(t * 4f)
        val h2 = 0.60f + 0.08f * sin(t * 4f + 1f)
        val h3 = 0.88f + 0.08f * sin(t * 4f + 2f)
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(-s * 0.60f, s * (0.56f - h1), -s * 0.28f, s * 0.56f), s * 0.06f, s * 0.06f, p)
        p.color = 0xFF4ADE80.toInt()
        c.drawRoundRect(RectF(-s * 0.16f, s * (0.56f - h2), s * 0.16f, s * 0.56f), s * 0.06f, s * 0.06f, p)
        p.color = 0xFFFDE047.toInt()
        c.drawRoundRect(RectF(s * 0.28f, s * (0.56f - h3), s * 0.60f, s * 0.56f), s * 0.06f, s * 0.06f, p)
    }

    private fun drawShield(c: Canvas, s: Float) {
        p.color = 0xFF22C55E.toInt()
        path.reset()
        path.moveTo(0f, -s * 0.68f)
        path.lineTo(s * 0.58f, -s * 0.42f)
        path.lineTo(s * 0.46f, s * 0.18f)
        path.quadTo(0f, s * 0.68f, 0f, s * 0.72f)
        path.quadTo(0f, s * 0.68f, -s * 0.46f, s * 0.18f)
        path.lineTo(-s * 0.58f, -s * 0.42f)
        path.close()
        c.drawPath(path, p)
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.11f).coerceAtLeast(3f)
        path.reset()
        path.moveTo(-s * 0.22f, 0f)
        path.lineTo(-s * 0.04f, s * 0.18f)
        path.lineTo(s * 0.26f, -s * 0.18f)
        c.drawPath(path, sp)
    }

    private fun draw2027Mini(c: Canvas, s: Float) {
        p.color = 0xFFFDE047.toInt()
        c.drawRoundRect(RectF(-s * 0.72f, -s * 0.44f, s * 0.72f, s * 0.44f), s * 0.12f, s * 0.12f, p)
        p.color = 0xFF0F172A.toInt()
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.50f
        c.drawText("2027", 0f, s * 0.18f, p)
    }

    private fun drawLevelBarMini(c: Canvas, s: Float, t: Float) {
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(-s * 0.72f, -s * 0.20f, s * 0.72f, s * 0.20f), s * 0.18f, s * 0.18f, p)
        val pct = 0.45f + 0.45f * (sin(t * 3f) * 0.5f + 0.5f)
        p.color = 0xFF4ADE80.toInt()
        c.drawRoundRect(RectF(-s * 0.66f, -s * 0.14f, -s * 0.66f + s * 1.32f * pct, s * 0.14f), s * 0.14f, s * 0.14f, p)
    }

    private fun drawGlobeRemote(c: Canvas, s: Float, t: Float) {
        sp.color = 0xFF7DD3FC.toInt()
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.2f)
        c.drawCircle(0f, 0f, s * 0.62f, sp)
        c.drawOval(RectF(-s * 0.30f, -s * 0.62f, s * 0.30f, s * 0.62f), sp)
        c.drawLine(-s * 0.62f, 0f, s * 0.62f, 0f, sp)
        val ox = sin(t * 2.5f) * s * 0.48f
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(ox, -s * 0.28f, s * 0.12f, p)
    }
}
