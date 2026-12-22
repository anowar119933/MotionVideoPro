package com.example.graphics.politics.legal_cases

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.politics.PoliticsAssetId
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer

/**
 * Folder 10: legal_cases/
 * Handcuffs, prison iron bars, judge gavel, and FIR / legal case document folder.
 */
object LegalCasesRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    fun drawBoxedGlyph(canvas: Canvas, id: PoliticsAssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        val s = radius * 0.90f
        return when (id) {
            PoliticsAssetId.LEGAL_HANDCUFFS_ARREST -> { drawHandcuffs(canvas, s); true }
            PoliticsAssetId.LEGAL_PRISON_BARS -> { drawPrisonBars(canvas, s); true }
            PoliticsAssetId.LEGAL_COURT_GAVEL -> { drawGavel(canvas, s); true }
            PoliticsAssetId.LEGAL_FIR_CASE_FILE -> { drawFirFile(canvas, s); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: PoliticsAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            PoliticsAssetId.LEGAL_PRISON_BARS -> "কারাগার ও আটকাদেশ"
            PoliticsAssetId.LEGAL_FIR_CASE_FILE -> "মামলা, FIR ও আইনি প্রক্রিয়া"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFF334155.toInt(), 0xFF0F172A.toInt(), 0xFFCBD5E1.toInt(), tf, label)
        val cx = bounds.centerX() - bounds.width() * 0.14f
        val cy = bounds.centerY() + bounds.height() * 0.10f
        val s = bounds.height() * 0.35f
        canvas.save()
        canvas.translate(cx, cy)
        when (id) {
            PoliticsAssetId.LEGAL_PRISON_BARS -> drawPrisonBars(canvas, s * 1.15f)
            PoliticsAssetId.LEGAL_FIR_CASE_FILE -> drawFirFileHero(canvas, s * 1.15f, tf)
            else -> Unit
        }
        canvas.restore()
        val items = when (id) {
            PoliticsAssetId.LEGAL_PRISON_BARS -> listOf("লোহার শিক", "হাতকড়া", "আদালত")
            else -> listOf("FIR ফাইল", "আইনি লড়াই", "বিচার প্রক্রিয়া")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, bounds, items, tf, 0xFF94A3B8.toInt())
        return true
    }

    private fun drawHandcuffs(c: Canvas, s: Float) {
        sp.color = 0xFFE2E8F0.toInt()
        sp.strokeWidth = (s * 0.12f).coerceAtLeast(3f)
        c.drawCircle(-s * 0.40f, s * 0.12f, s * 0.28f, sp)
        c.drawCircle(s * 0.40f, s * 0.12f, s * 0.28f, sp)
        // Chain link
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.2f)
        c.drawLine(-s * 0.24f, -s * 0.12f, s * 0.24f, -s * 0.12f, sp)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(0f, -s * 0.12f, s * 0.08f, p)
    }

    private fun drawPrisonBars(c: Canvas, s: Float) {
        // Dark cell background
        p.color = 0xFF020617.toInt()
        c.drawRoundRect(RectF(-s * 0.66f, -s * 0.60f, s * 0.66f, s * 0.60f), s * 0.08f, s * 0.08f, p)
        // Vertical iron bars
        sp.color = 0xFFCBD5E1.toInt()
        sp.strokeWidth = (s * 0.09f).coerceAtLeast(2.6f)
        for (i in -2..2) {
            c.drawLine(i * s * 0.26f, -s * 0.56f, i * s * 0.26f, s * 0.56f, sp)
        }
        // Horizontal crossbars
        c.drawLine(-s * 0.66f, -s * 0.20f, s * 0.66f, -s * 0.20f, sp)
        c.drawLine(-s * 0.66f, s * 0.22f, s * 0.66f, s * 0.22f, sp)
    }

    private fun drawGavel(c: Canvas, s: Float) {
        c.save()
        c.rotate(-32f)
        p.color = 0xFFB45309.toInt()
        c.drawRoundRect(RectF(-s * 0.08f, -s * 0.10f, s * 0.08f, s * 0.68f), s * 0.05f, s * 0.05f, p)
        p.color = 0xFFD97706.toInt()
        c.drawRoundRect(RectF(-s * 0.42f, -s * 0.42f, s * 0.42f, -s * 0.06f), s * 0.08f, s * 0.08f, p)
        p.color = 0xFFFDE047.toInt()
        c.drawRect(-s * 0.42f, -s * 0.36f, -s * 0.32f, -s * 0.12f, p)
        c.drawRect(s * 0.32f, -s * 0.36f, s * 0.42f, -s * 0.12f, p)
        c.restore()
        // Sound block base
        p.color = 0xFF92400E.toInt()
        c.drawRoundRect(RectF(-s * 0.48f, s * 0.54f, s * 0.48f, s * 0.68f), s * 0.05f, s * 0.05f, p)
    }

    private fun drawFirFile(c: Canvas, s: Float) {
        p.color = 0xFFF8FAFC.toInt()
        c.drawRoundRect(RectF(-s * 0.54f, -s * 0.62f, s * 0.54f, s * 0.62f), s * 0.08f, s * 0.08f, p)
        p.color = 0xFFDC2626.toInt()
        c.drawRoundRect(RectF(-s * 0.54f, -s * 0.62f, s * 0.54f, -s * 0.32f), s * 0.08f, s * 0.08f, p)
        p.color = 0xFF334155.toInt()
        for (i in 0..3) {
            val yy = -s * 0.12f + i * s * 0.18f
            c.drawRect(-s * 0.36f, yy, s * 0.36f, yy + s * 0.06f, p)
        }
    }

    private fun drawFirFileHero(c: Canvas, s: Float, tf: Typeface) {
        drawFirFile(c, s)
        p.typeface = tf
        p.isFakeBoldText = true
        p.textAlign = Paint.Align.CENTER
        p.color = Color.WHITE
        p.textSize = s * 0.22f
        c.drawText("FIR", 0f, -s * 0.40f, p)
        p.isFakeBoldText = false
    }
}
