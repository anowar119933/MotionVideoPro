package com.example.graphics.cyber_mfs.banking_hacking_shutdown

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.cyber_mfs.CyberMfsAssetId
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import kotlin.math.sin

/**
 * Folder 2: banking_hacking_shutdown/
 * Hacker character, Service Suspended / Server Down banner, Phishing Link / Scam SMS alert,
 * and Locked ATM / Bank shutter visuals.
 */
object BankingHackingShutdownRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()

    fun drawBoxedGlyph(canvas: Canvas, id: CyberMfsAssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        val s = radius * 0.90f
        return when (id) {
            CyberMfsAssetId.HACK_HACKER_CHARACTER -> { drawHacker(canvas, s, t); true }
            CyberMfsAssetId.HACK_SERVICE_SUSPENDED -> { drawServiceDown(canvas, s, t); true }
            CyberMfsAssetId.HACK_PHISHING_LINK_SMS -> { drawPhishingSms(canvas, s, t); true }
            CyberMfsAssetId.HACK_LOCKED_ATM_BANK -> { drawLockedAtm(canvas, s); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: CyberMfsAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            CyberMfsAssetId.HACK_HACKER_CHARACTER -> "সাইবার হামলা ও অ্যাকাউন্ট হ্যাকিং"
            CyberMfsAssetId.HACK_SERVICE_SUSPENDED -> "সেবা বন্ধ / সার্ভার ডাউন"
            CyberMfsAssetId.HACK_PHISHING_LINK_SMS -> "সতর্কতা: ভুয়া ফিশিং লিংক"
            CyberMfsAssetId.HACK_LOCKED_ATM_BANK -> "এটিএম ও ব্যাংক শাখা বন্ধ"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFF0F172A.toInt(), 0xFF020617.toInt(), 0xFFEF4444.toInt(), tf, label)
        val cx = bounds.centerX() - bounds.width() * 0.14f
        val cy = bounds.centerY() + bounds.height() * 0.10f
        val s = bounds.height() * 0.35f
        canvas.save()
        canvas.translate(cx, cy)
        when (id) {
            CyberMfsAssetId.HACK_HACKER_CHARACTER -> drawHacker(canvas, s * 1.15f, t)
            CyberMfsAssetId.HACK_SERVICE_SUSPENDED -> drawServiceDown(canvas, s * 1.15f, t)
            CyberMfsAssetId.HACK_PHISHING_LINK_SMS -> drawPhishingSmsHero(canvas, s * 1.15f, tf, t)
            CyberMfsAssetId.HACK_LOCKED_ATM_BANK -> drawLockedAtmHero(canvas, s * 1.15f, tf)
            else -> Unit
        }
        canvas.restore()
        val items = when (id) {
            CyberMfsAssetId.HACK_HACKER_CHARACTER -> listOf("হুডি ও ল্যাপটপ", "লক ব্রেক", "সতর্ক হোন")
            CyberMfsAssetId.HACK_SERVICE_SUSPENDED -> listOf("সার্ভার ডাউন", "লেনদেন বন্ধ", "সংযোগ বিচ্ছিন্ন")
            CyberMfsAssetId.HACK_PHISHING_LINK_SMS -> listOf("ভুয়া লিংক", "ক্লিক করবেন না", "পিন চুরি রোধ")
            else -> listOf("শাটার বন্ধ", "টাকা নেই", "Out of Service")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, bounds, items, tf, 0xFF22C55E.toInt())
        return true
    }

    private fun drawHacker(c: Canvas, s: Float, t: Float) {
        // Green cyber matrix aura
        p.color = 0x3322C55E
        c.drawCircle(0f, -s * 0.10f, s * 0.80f, p)
        // Hoodie silhouette
        p.color = 0xFF1E293B.toInt()
        path.reset()
        path.moveTo(-s * 0.56f, s * 0.56f)
        path.quadTo(-s * 0.52f, -s * 0.72f, 0f, -s * 0.72f)
        path.quadTo(s * 0.52f, -s * 0.72f, s * 0.56f, s * 0.56f)
        path.close()
        c.drawPath(path, p)
        // Shadowed face with glowing eyes
        p.color = 0xFF020617.toInt()
        c.drawCircle(0f, -s * 0.24f, s * 0.26f, p)
        p.color = 0xFF22C55E.toInt()
        c.drawCircle(-s * 0.10f, -s * 0.26f, s * 0.045f, p)
        c.drawCircle(s * 0.10f, -s * 0.26f, s * 0.045f, p)
        // Laptop lid with green terminal lines
        p.color = 0xFF334155.toInt()
        c.drawRoundRect(RectF(-s * 0.58f, s * 0.04f, s * 0.58f, s * 0.62f), s * 0.06f, s * 0.06f, p)
        val blink = if (sin(t * 8f) > 0f) 0xFF22C55E.toInt() else 0xFF4ADE80.toInt()
        p.color = blink
        c.drawRect(-s * 0.42f, s * 0.18f, s * 0.18f, s * 0.24f, p)
        c.drawRect(-s * 0.42f, s * 0.30f, s * 0.38f, s * 0.36f, p)
        c.drawRect(-s * 0.42f, s * 0.42f, -s * 0.04f, s * 0.48f, p)
    }

    private fun drawServiceDown(c: Canvas, s: Float, t: Float) {
        // Server rack box
        p.color = 0xFF334155.toInt()
        c.drawRoundRect(RectF(-s * 0.64f, -s * 0.52f, s * 0.64f, s * 0.56f), s * 0.10f, s * 0.10f, p)
        // LED status red blinking
        val led = if (sin(t * 6f) > 0f) 0xFFEF4444.toInt() else 0xFF7F1D1D.toInt()
        for (i in 0..2) {
            p.color = 0xFF0F172A.toInt()
            c.drawRect(-s * 0.50f, -s * 0.36f + i * s * 0.30f, s * 0.50f, -s * 0.18f + i * s * 0.30f, p)
            p.color = led
            c.drawCircle(-s * 0.34f, -s * 0.27f + i * s * 0.30f, s * 0.055f, p)
        }
        // Bold red X / lock badge
        p.color = 0xFFDC2626.toInt()
        c.drawCircle(s * 0.34f, s * 0.26f, s * 0.30f, p)
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.4f)
        c.drawLine(s * 0.20f, s * 0.12f, s * 0.48f, s * 0.40f, sp)
        c.drawLine(s * 0.48f, s * 0.12f, s * 0.20f, s * 0.40f, sp)
    }

    private fun drawPhishingSms(c: Canvas, s: Float, t: Float) {
        // Message bubble
        p.color = 0xFFF8FAFC.toInt()
        c.drawRoundRect(RectF(-s * 0.72f, -s * 0.42f, s * 0.72f, s * 0.36f), s * 0.12f, s * 0.12f, p)
        p.color = 0xFF2563EB.toInt()
        c.drawRect(-s * 0.52f, -s * 0.18f, s * 0.36f, -s * 0.06f, p)
        p.color = 0xFF94A3B8.toInt()
        c.drawRect(-s * 0.52f, s * 0.06f, s * 0.22f, s * 0.16f, p)
        // Pulsing warning triangle
        val pulse = 1f + sin(t * 7f) * 0.08f
        c.save()
        c.translate(s * 0.38f, -s * 0.28f)
        c.scale(pulse, pulse)
        p.color = 0xFFFACC15.toInt()
        path.reset()
        path.moveTo(0f, -s * 0.34f)
        path.lineTo(s * 0.34f, s * 0.24f)
        path.lineTo(-s * 0.34f, s * 0.24f)
        path.close()
        c.drawPath(path, p)
        p.color = 0xFF0F172A.toInt()
        c.drawRect(-s * 0.04f, -s * 0.12f, s * 0.04f, s * 0.08f, p)
        c.drawCircle(0f, s * 0.16f, s * 0.04f, p)
        c.restore()
    }

    private fun drawPhishingSmsHero(c: Canvas, s: Float, tf: Typeface, t: Float) {
        drawPhishingSms(c, s, t)
        p.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.color = 0xFFDC2626.toInt()
        p.textSize = s * 0.18f
        c.drawText("http://fake-link", 0f, s * 0.56f, p)
    }

    private fun drawLockedAtm(c: Canvas, s: Float) {
        // ATM outer booth
        p.color = 0xFF475569.toInt()
        c.drawRoundRect(RectF(-s * 0.62f, -s * 0.64f, s * 0.62f, s * 0.64f), s * 0.08f, s * 0.08f, p)
        // Closed shutter horizontal slats
        p.color = 0xFF1E293B.toInt()
        for (i in 0..4) {
            c.drawRect(-s * 0.50f, -s * 0.44f + i * s * 0.18f, s * 0.50f, -s * 0.30f + i * s * 0.18f, p)
        }
        // Padlock icon
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.4f)
        c.drawArc(RectF(-s * 0.22f, -s * 0.10f, s * 0.22f, s * 0.34f), 180f, 180f, false, sp)
        p.color = 0xFFEF4444.toInt()
        c.drawRoundRect(RectF(-s * 0.30f, s * 0.10f, s * 0.30f, s * 0.52f), s * 0.06f, s * 0.06f, p)
    }

    private fun drawLockedAtmHero(c: Canvas, s: Float, tf: Typeface) {
        drawLockedAtm(c, s)
        p.typeface = tf
        p.isFakeBoldText = true
        p.textAlign = Paint.Align.CENTER
        p.color = 0xFFFDE047.toInt()
        p.textSize = s * 0.22f
        c.drawText("টাকা নেই / বন্ধ", 0f, -s * 0.72f, p)
        p.isFakeBoldText = false
    }
}
