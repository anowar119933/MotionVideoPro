package com.example.graphics.cyber_mfs.mobile_expressions

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.cyber_mfs.CyberMfsAssetId
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import kotlin.math.sin

/**
 * Folder 4: mobile_expressions/
 * Expressive phone-holding acting visuals: shocked reading SMS, angry on customer care call,
 * secret whispering call, and video call / screen-share warning.
 */
object MobileExpressionsRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    fun drawBoxedGlyph(canvas: Canvas, id: CyberMfsAssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        val s = radius * 0.90f
        return when (id) {
            CyberMfsAssetId.EXPR_SHOCKED_SMS -> { drawShockedSms(canvas, s, t); true }
            CyberMfsAssetId.EXPR_ANGRY_CUSTOMER_CARE -> { drawAngryCall(canvas, s, t); true }
            CyberMfsAssetId.EXPR_SECRET_WHISPER -> { drawSecretWhisper(canvas, s); true }
            CyberMfsAssetId.EXPR_VIDEO_CALL_SCREEN_SHARE -> { drawVideoScreenShare(canvas, s, t); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: CyberMfsAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            CyberMfsAssetId.EXPR_SHOCKED_SMS -> "টাকা কাটার এসএমএস দেখে আতঙ্ক!"
            CyberMfsAssetId.EXPR_ANGRY_CUSTOMER_CARE -> "কাস্টমার কেয়ারে ভোগান্তি ও ক্ষোভ"
            CyberMfsAssetId.EXPR_VIDEO_CALL_SCREEN_SHARE -> "ভিডিও কল ও স্ক্রিন শেয়ার ফাঁদ"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFFB45309.toInt(), 0xFF451A03.toInt(), 0xFFFDE047.toInt(), tf, label)
        canvas.save()
        canvas.translate(bounds.centerX() - bounds.width() * 0.14f, bounds.centerY() + bounds.height() * 0.12f)
        val s = bounds.height() * 0.35f
        when (id) {
            CyberMfsAssetId.EXPR_SHOCKED_SMS -> drawShockedSms(canvas, s * 1.15f, t)
            CyberMfsAssetId.EXPR_ANGRY_CUSTOMER_CARE -> drawAngryCall(canvas, s * 1.15f, t)
            CyberMfsAssetId.EXPR_VIDEO_CALL_SCREEN_SHARE -> drawVideoScreenShare(canvas, s * 1.15f, t)
            else -> Unit
        }
        canvas.restore()
        val items = when (id) {
            CyberMfsAssetId.EXPR_SHOCKED_SMS -> listOf("SMS সতর্কতা", "চোখ বড় হয়ে যাওয়া", "আতঙ্কিত মুখ")
            CyberMfsAssetId.EXPR_ANGRY_CUSTOMER_CARE -> listOf("দীর্ঘ অপেক্ষা", "সেবা না পাওয়া", "হতাশা ও ক্ষোভ")
            else -> listOf("ভিডিও কল", "স্ক্রিন শেয়ার", "পিন ফাঁস ঝুঁকি")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, bounds, items, tf, 0xFFFBBF24.toInt())
        return true
    }

    private fun drawShockedSms(c: Canvas, s: Float, t: Float) {
        val j = sin(t * 9f) * s * 0.03f
        // Shocked face
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(-s * 0.16f + j, -s * 0.08f, s * 0.42f, p)
        // Big wide eyes
        p.color = Color.WHITE
        c.drawCircle(-s * 0.30f + j, -s * 0.14f, s * 0.11f, p)
        c.drawCircle(-s * 0.02f + j, -s * 0.14f, s * 0.11f, p)
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(-s * 0.30f + j, -s * 0.14f, s * 0.045f, p)
        c.drawCircle(-s * 0.02f + j, -s * 0.14f, s * 0.045f, p)
        // Gasping mouth
        c.drawCircle(-s * 0.16f + j, s * 0.12f, s * 0.09f, p)
        // Phone with red alert SMS bubble
        p.color = 0xFF1E293B.toInt()
        c.drawRoundRect(RectF(s * 0.24f, -s * 0.26f, s * 0.72f, s * 0.56f), s * 0.08f, s * 0.08f, p)
        p.color = 0xFFEF4444.toInt()
        c.drawCircle(s * 0.48f, -s * 0.34f, s * 0.18f, p)
        p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.24f
        p.isFakeBoldText = true
        c.drawText("!", s * 0.48f, -s * 0.26f, p)
        p.isFakeBoldText = false
    }

    private fun drawAngryCall(c: Canvas, s: Float, t: Float) {
        val j = sin(t * 12f) * s * 0.03f
        p.color = 0xFFEF4444.toInt()
        c.drawCircle(j, 0f, s * 0.58f, p)
        // Angry slanted eyebrows
        sp.color = 0xFF0F172A.toInt()
        sp.strokeWidth = (s * 0.09f).coerceAtLeast(2.4f)
        c.drawLine(-s * 0.32f + j, -s * 0.24f, -s * 0.08f + j, -s * 0.08f, sp)
        c.drawLine(s * 0.32f + j, -s * 0.24f, s * 0.08f + j, -s * 0.08f, sp)
        // Eyes
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(-s * 0.18f + j, -s * 0.02f, s * 0.06f, p)
        c.drawCircle(s * 0.18f + j, -s * 0.02f, s * 0.06f, p)
        // Angry frown
        c.drawArc(RectF(-s * 0.24f + j, s * 0.18f, s * 0.24f + j, s * 0.46f), 200f, 140f, false, sp)
    }

    private fun drawSecretWhisper(c: Canvas, s: Float) {
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(0f, -s * 0.04f, s * 0.46f, p)
        // Eyes looking sideways
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(-s * 0.18f, -s * 0.12f, s * 0.055f, p)
        c.drawCircle(s * 0.10f, -s * 0.12f, s * 0.055f, p)
        // Shush finger over mouth
        p.color = 0xFFFDE68A.toInt()
        c.drawRoundRect(RectF(-s * 0.06f, s * 0.04f, s * 0.08f, s * 0.44f), s * 0.06f, s * 0.06f, p)
        // Tiny phone beside ear
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(s * 0.34f, -s * 0.30f, s * 0.58f, s * 0.16f), s * 0.06f, s * 0.06f, p)
    }

    private fun drawVideoScreenShare(c: Canvas, s: Float, t: Float) {
        // Smartphone screen frame
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(-s * 0.46f, -s * 0.68f, s * 0.46f, s * 0.68f), s * 0.12f, s * 0.12f, p)
        // Glowing screen
        p.color = 0xFF2563EB.toInt()
        c.drawRoundRect(RectF(-s * 0.38f, -s * 0.52f, s * 0.38f, s * 0.50f), s * 0.06f, s * 0.06f, p)
        // Share arrow pulsing out
        val dy = sin(t * 5f) * s * 0.08f
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.09f).coerceAtLeast(2.4f)
        c.drawLine(0f, s * 0.18f, 0f, -s * 0.24f + dy, sp)
        c.drawLine(-s * 0.20f, -s * 0.04f + dy, 0f, -s * 0.24f + dy, sp)
        c.drawLine(s * 0.20f, -s * 0.04f + dy, 0f, -s * 0.24f + dy, sp)
    }
}
