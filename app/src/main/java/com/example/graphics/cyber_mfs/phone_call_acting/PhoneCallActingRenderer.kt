package com.example.graphics.cyber_mfs.phone_call_acting

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.cyber_mfs.CyberMfsAssetId
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import kotlin.math.abs
import kotlin.math.sin

/**
 * Folder 3: phone_call_acting/
 * Scammer ("Hello Party") caller, panicked victim phone user, and split-screen
 * live phone conversation with call timer & animated sound wave.
 */
object PhoneCallActingRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    fun drawBoxedGlyph(canvas: Canvas, id: CyberMfsAssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        val s = radius * 0.90f
        return when (id) {
            CyberMfsAssetId.CALL_SCAMMER_CALLER -> { drawScammerCaller(canvas, s, t); true }
            CyberMfsAssetId.CALL_PANICKED_USER -> { drawPanickedUser(canvas, s, t); true }
            CyberMfsAssetId.CALL_SPLIT_CONVERSATION -> { drawSplitWaveMini(canvas, s, t); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: CyberMfsAssetId, tf: Typeface, t: Float): Boolean {
        return when (id) {
            CyberMfsAssetId.CALL_SCAMMER_CALLER -> {
                PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFF7F1D1D.toInt(), 0xFF0F172A.toInt(), 0xFFF87171.toInt(), tf, "ভুয়া কাস্টমার কেয়ার / প্রতারক কল")
                canvas.save()
                canvas.translate(bounds.centerX() - bounds.width() * 0.14f, bounds.centerY() + bounds.height() * 0.12f)
                drawScammerCaller(canvas, bounds.height() * 0.35f, t)
                canvas.restore()
                PoliticsCharactersRenderer.drawTraitPills(canvas, bounds, listOf("হ্যালো পার্টি", "একাধিক সিম", "প্রতারণার ফাঁদ"), tf, 0xFFF87171.toInt())
                true
            }
            CyberMfsAssetId.CALL_PANICKED_USER -> {
                PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFF1D4ED8.toInt(), 0xFF0F172A.toInt(), 0xFFFDE047.toInt(), tf, "ভুক্তভোগী আতঙ্কিত গ্রাহক")
                canvas.save()
                canvas.translate(bounds.centerX() - bounds.width() * 0.14f, bounds.centerY() + bounds.height() * 0.12f)
                drawPanickedUser(canvas, bounds.height() * 0.35f, t)
                canvas.restore()
                PoliticsCharactersRenderer.drawTraitPills(canvas, bounds, listOf("ওটিপি ফাঁস", "টাকা হারানো", "মাথায় হাত"), tf, 0xFFFDE047.toInt())
                true
            }
            CyberMfsAssetId.CALL_SPLIT_CONVERSATION -> {
                drawSplitConversationHero(canvas, bounds, tf, t)
                true
            }
            else -> false
        }
    }

    private fun drawScammerCaller(c: Canvas, s: Float, t: Float) {
        // Multiple SIM cards floating behind
        p.color = 0xFFFDE047.toInt()
        c.drawRoundRect(RectF(-s * 0.72f, -s * 0.42f, -s * 0.44f, -s * 0.04f), s * 0.05f, s * 0.05f, p)
        p.color = 0xFFEF4444.toInt()
        c.drawRoundRect(RectF(s * 0.46f, -s * 0.50f, s * 0.74f, -s * 0.12f), s * 0.05f, s * 0.05f, p)

        // Torso
        p.color = 0xFF1E293B.toInt()
        c.drawRoundRect(RectF(-s * 0.48f, s * 0.04f, s * 0.48f, s * 0.70f), s * 0.16f, s * 0.16f, p)
        // Head
        p.color = 0xFFD9A37C.toInt()
        c.drawCircle(0f, -s * 0.28f, s * 0.30f, p)
        // Phone pressed to ear
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(s * 0.20f, -s * 0.42f, s * 0.44f, -s * 0.06f), s * 0.05f, s * 0.05f, p)
        // Ring waves
        sp.color = 0xFFEF4444.toInt()
        sp.strokeWidth = (s * 0.05f).coerceAtLeast(1.8f)
        val rWave = abs(sin(t * 5f)) * s * 0.16f
        c.drawArc(RectF(s * 0.40f, -s * 0.42f - rWave * 0.3f, s * 0.62f + rWave, -s * 0.06f + rWave * 0.3f), -50f, 100f, false, sp)
        // Sly smirk
        sp.color = 0xFF0F172A.toInt()
        c.drawLine(-s * 0.12f, -s * 0.16f, s * 0.10f, -s * 0.22f, sp)
    }

    private fun drawPanickedUser(c: Canvas, s: Float, t: Float) {
        val j = sin(t * 10f) * s * 0.025f
        c.save()
        c.translate(j, 0f)
        p.color = 0xFF3B82F6.toInt()
        c.drawRoundRect(RectF(-s * 0.48f, s * 0.04f, s * 0.48f, s * 0.70f), s * 0.16f, s * 0.16f, p)
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(0f, -s * 0.28f, s * 0.30f, p)
        // Wide worried eyes
        p.color = Color.WHITE
        c.drawCircle(-s * 0.10f, -s * 0.30f, s * 0.065f, p)
        c.drawCircle(s * 0.10f, -s * 0.30f, s * 0.065f, p)
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(-s * 0.10f, -s * 0.30f, s * 0.03f, p)
        c.drawCircle(s * 0.10f, -s * 0.30f, s * 0.03f, p)
        // Open O shocked mouth
        c.drawCircle(0f, -s * 0.13f, s * 0.065f, p)
        // Phone at ear
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(-s * 0.42f, -s * 0.42f, -s * 0.18f, -s * 0.06f), s * 0.05f, s * 0.05f, p)
        // Sweat drop
        p.color = 0xFF38BDF8.toInt()
        c.drawCircle(s * 0.24f, -s * 0.44f, s * 0.06f, p)
        c.restore()
    }

    private fun drawSplitWaveMini(c: Canvas, s: Float, t: Float) {
        p.color = 0xFF38BDF8.toInt()
        c.drawCircle(-s * 0.48f, 0f, s * 0.24f, p)
        p.color = 0xFFF87171.toInt()
        c.drawCircle(s * 0.48f, 0f, s * 0.24f, p)
        // Live sound bars between callers
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.07f).coerceAtLeast(2f)
        for (i in -1..1) {
            val h = (0.20f + 0.35f * abs(sin(t * 7f + i * 1.4f))) * s
            c.drawLine(i * s * 0.14f, -h, i * s * 0.14f, h, sp)
        }
    }

    private fun drawSplitConversationHero(c: Canvas, b: RectF, tf: Typeface, t: Float) {
        PoliticsCharactersRenderer.drawCardBackdrop(c, b, 0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), 0xFF38BDF8.toInt(), tf, "দুই প্রান্তের ফোনালাপ ও কল রেকর্ড")
        val top = b.top + b.height() * 0.27f
        val bottom = b.bottom - 12f
        val cy = (top + bottom) * 0.5f

        // Left caller bubble
        p.color = 0x55EF4444
        c.drawRoundRect(RectF(b.left + 12f, top, b.centerX() - 48f, bottom), 14f, 14f, p)
        c.save()
        c.translate((b.left + b.centerX() - 36f) * 0.5f, cy + 6f)
        drawScammerCaller(c, (bottom - top) * 0.36f, t)
        c.restore()

        // Right caller bubble
        p.color = 0x5538BDF8
        c.drawRoundRect(RectF(b.centerX() + 48f, top, b.right - 12f, bottom), 14f, 14f, p)
        c.save()
        c.translate((b.right + b.centerX() + 36f) * 0.5f, cy + 6f)
        drawPanickedUser(c, (bottom - top) * 0.36f, t)
        c.restore()

        // Center live call timer + animated soundwave
        val secs = ((t.toInt() + 105) % 3600)
        val mm = secs / 60
        val ss = secs % 60
        p.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.color = 0xFFFDE047.toInt()
        p.textSize = 15f
        c.drawText(String.format("%02d:%02d", mm, ss), b.centerX(), cy - 18f, p)

        sp.color = 0xFF22C55E.toInt()
        sp.strokeWidth = 3.5f
        for (i in -3..3) {
            val h = 6f + 16f * abs(sin(t * 7f + i * 0.9f))
            c.drawLine(b.centerX() + i * 9f, cy + 12f - h, b.centerX() + i * 9f, cy + 12f + h, sp)
        }
    }
}
