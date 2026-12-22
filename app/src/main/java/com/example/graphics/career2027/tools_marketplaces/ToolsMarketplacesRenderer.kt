package com.example.graphics.career2027.tools_marketplaces

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.career2027.Career2027AssetId
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import kotlin.math.cos
import kotlin.math.sin

/**
 * Folder 2: tools_marketplaces_2027/
 * Brand-colored vector logos for freelancing marketplaces, AI/productivity tools,
 * and international/local payment & Dollar Wallet systems.
 */
object ToolsMarketplacesRenderer {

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
            Career2027AssetId.TOOL_FIVERR -> { drawWordBadge(canvas, s, "fi", 0xFFFFFFFF.toInt()); true }
            Career2027AssetId.TOOL_UPWORK -> { drawWordBadge(canvas, s, "Up", 0xFFFFFFFF.toInt()); true }
            Career2027AssetId.TOOL_FREELANCER -> { drawPaperBird(canvas, s); true }
            Career2027AssetId.TOOL_LINKEDIN -> { drawWordBadge(canvas, s, "in", 0xFFFFFFFF.toInt()); true }
            Career2027AssetId.TOOL_TOPTAL -> { drawWordBadge(canvas, s, "T", 0xFFFFFFFF.toInt()); true }
            Career2027AssetId.TOOL_CHATGPT -> { drawOpenAiRing(canvas, s, t); true }
            Career2027AssetId.TOOL_GEMINI -> { drawSparkleStar(canvas, s, t, Color.WHITE); true }
            Career2027AssetId.TOOL_MIDJOURNEY -> { drawSailArt(canvas, s); true }
            Career2027AssetId.TOOL_CANVA -> { drawWordBadge(canvas, s, "C", 0xFFFFFFFF.toInt()); true }
            Career2027AssetId.TOOL_CAPCUT_PREMIERE -> { drawCapCutCut(canvas, s); true }
            Career2027AssetId.TOOL_NOTION_TRELLO -> { drawWordBadge(canvas, s, "N", 0xFFFFFFFF.toInt()); true }
            Career2027AssetId.PAY_PAYONEER -> { drawPayoneerRing(canvas, s); true }
            Career2027AssetId.PAY_WISE -> { drawWordBadge(canvas, s, "W", 0xFF163300.toInt()); true }
            Career2027AssetId.PAY_BD_MFS_TRIO -> { drawMfsTrio(canvas, s); true }
            Career2027AssetId.PAY_BANK_TRANSFER -> { drawBankTransfer(canvas, s); true }
            Career2027AssetId.PAY_DOLLAR_WALLET -> { drawDollarWallet(canvas, s, t); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, b: RectF, id: Career2027AssetId, tf: Typeface, t: Float): Boolean {
        if (id != Career2027AssetId.PAY_DOLLAR_WALLET) return false
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, b, 0xFF059669.toInt(), 0xFF022C22.toInt(), 0xFFFDE047.toInt(), tf, "ডলার ইনকাম ওয়ালেট ও পেমেন্ট")
        canvas.save()
        canvas.translate(b.centerX() - b.width() * 0.14f, b.centerY() + b.height() * 0.10f)
        drawDollarWallet(canvas, b.height() * 0.36f, t)
        canvas.restore()
        PoliticsCharactersRenderer.drawTraitPills(canvas, b, listOf("Payoneer / Wise", "ব্যাংক ট্রান্সফার", "bKash / নগদ"), tf, 0xFFFDE047.toInt())
        return true
    }

    private fun drawWordBadge(c: Canvas, s: Float, text: String, color: Int) {
        p.color = color
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = if (text.length == 1) s * 1.10f else s * 0.88f
        c.drawText(text, 0f, s * 0.34f, p)
    }

    private fun drawPaperBird(c: Canvas, s: Float) {
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.70f, -s * 0.24f)
        path.lineTo(s * 0.70f, -s * 0.42f)
        path.lineTo(s * 0.08f, s * 0.42f)
        path.close()
        c.drawPath(path, p)
        p.color = 0xFFBAE6FD.toInt()
        path.reset()
        path.moveTo(-s * 0.12f, s * 0.08f)
        path.lineTo(s * 0.08f, s * 0.42f)
        path.lineTo(-s * 0.56f, s * 0.52f)
        path.close()
        c.drawPath(path, p)
    }

    private fun drawOpenAiRing(c: Canvas, s: Float, t: Float) {
        c.save()
        c.rotate((t * 32f) % 360f)
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.10f).coerceAtLeast(2.6f)
        for (i in 0..5) {
            val ang = Math.toRadians((i * 60).toDouble())
            val cx = (cos(ang) * s * 0.24f).toFloat()
            val cy = (sin(ang) * s * 0.24f).toFloat()
            c.drawCircle(cx, cy, s * 0.28f, sp)
        }
        c.restore()
    }

    private fun drawSparkleStar(c: Canvas, s: Float, t: Float, color: Int) {
        val pulse = 1f + sin(t * 4f) * 0.09f
        c.save()
        c.scale(pulse, pulse)
        p.color = color
        path.reset()
        path.moveTo(0f, -s * 0.74f)
        path.quadTo(s * 0.14f, -s * 0.14f, s * 0.74f, 0f)
        path.quadTo(s * 0.14f, s * 0.14f, 0f, s * 0.74f)
        path.quadTo(-s * 0.14f, s * 0.14f, -s * 0.74f, 0f)
        path.quadTo(-s * 0.14f, -s * 0.14f, 0f, -s * 0.74f)
        path.close()
        c.drawPath(path, p)
        c.restore()
    }

    private fun drawSailArt(c: Canvas, s: Float) {
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.10f, -s * 0.60f)
        path.lineTo(s * 0.48f, s * 0.20f)
        path.lineTo(-s * 0.10f, s * 0.20f)
        path.close()
        c.drawPath(path, p)
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.2f)
        c.drawLine(-s * 0.60f, s * 0.36f, s * 0.60f, s * 0.36f, sp)
    }

    private fun drawCapCutCut(c: Canvas, s: Float) {
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.12f).coerceAtLeast(3f)
        c.drawLine(-s * 0.56f, -s * 0.38f, s * 0.56f, s * 0.38f, sp)
        c.drawLine(-s * 0.56f, s * 0.38f, s * 0.56f, -s * 0.38f, sp)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(0f, 0f, s * 0.12f, p)
    }

    private fun drawPayoneerRing(c: Canvas, s: Float) {
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.22f).coerceAtLeast(4f)
        c.drawCircle(0f, 0f, s * 0.48f, sp)
    }

    private fun drawMfsTrio(c: Canvas, s: Float) {
        p.color = 0xFFE2136E.toInt()
        c.drawCircle(-s * 0.36f, 0f, s * 0.28f, p)
        p.color = 0xFFF7941D.toInt()
        c.drawCircle(0f, -s * 0.24f, s * 0.28f, p)
        p.color = 0xFF8C3494.toInt()
        c.drawCircle(s * 0.36f, 0f, s * 0.28f, p)
    }

    private fun drawBankTransfer(c: Canvas, s: Float) {
        p.color = 0xFFFDE047.toInt()
        path.reset()
        path.moveTo(-s * 0.64f, -s * 0.18f)
        path.lineTo(0f, -s * 0.60f)
        path.lineTo(s * 0.64f, -s * 0.18f)
        path.close()
        c.drawPath(path, p)
        p.color = Color.WHITE
        c.drawRect(-s * 0.48f, -s * 0.14f, -s * 0.30f, s * 0.42f, p)
        c.drawRect(-s * 0.09f, -s * 0.14f, s * 0.09f, s * 0.42f, p)
        c.drawRect(s * 0.30f, -s * 0.14f, s * 0.48f, s * 0.42f, p)
        p.color = 0xFF4ADE80.toInt()
        c.drawRoundRect(RectF(-s * 0.64f, s * 0.42f, s * 0.64f, s * 0.56f), s * 0.04f, s * 0.04f, p)
    }

    private fun drawDollarWallet(c: Canvas, s: Float, t: Float) {
        val bob = sin(t * 3.5f) * s * 0.04f
        c.save()
        c.translate(0f, bob)
        p.color = 0xFF047857.toInt()
        c.drawRoundRect(RectF(-s * 0.68f, -s * 0.44f, s * 0.68f, s * 0.46f), s * 0.14f, s * 0.14f, p)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(s * 0.32f, 0f, s * 0.18f, p)
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.56f
        c.drawText("$", -s * 0.18f, s * 0.22f, p)
        c.restore()
    }
}
