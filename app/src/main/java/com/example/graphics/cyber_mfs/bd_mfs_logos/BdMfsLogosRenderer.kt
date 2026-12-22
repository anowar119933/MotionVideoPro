package com.example.graphics.cyber_mfs.bd_mfs_logos

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.graphics.cyber_mfs.CyberMfsAssetId
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import kotlin.math.sin

/**
 * Folder 1: bd_mfs_logos/
 * Brand-authentic vector logos (bKash, Nagad, Rocket, Upay, Bangladesh Bank)
 * plus rich animated MFS App UI mockup screens (Home, OTP/PIN, Balance ৳0.00 Alert).
 */
object BdMfsLogosRenderer {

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
            CyberMfsAssetId.MFS_BKASH_LOGO -> { drawBkashBird(canvas, s); true }
            CyberMfsAssetId.MFS_NAGAD_LOGO -> { drawNagadEmblem(canvas, s); true }
            CyberMfsAssetId.MFS_ROCKET_LOGO -> { drawRocketEmblem(canvas, s, t); true }
            CyberMfsAssetId.MFS_UPAY_LOGO -> { drawUpayEmblem(canvas, s); true }
            CyberMfsAssetId.MFS_BANGLADESH_BANK -> { drawBankEmblem(canvas, s); true }
            CyberMfsAssetId.MFS_UI_HOME_SCREEN -> { drawMiniAppPhone(canvas, s, 0xFFE2136E.toInt()); true }
            CyberMfsAssetId.MFS_UI_OTP_PIN_SCREEN -> { drawMiniOtp(canvas, s, t); true }
            CyberMfsAssetId.MFS_UI_BALANCE_ZERO -> { drawMiniZeroBalance(canvas, s); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: CyberMfsAssetId, tf: Typeface, t: Float): Boolean {
        return when (id) {
            CyberMfsAssetId.MFS_UI_HOME_SCREEN -> { drawHomeUiHero(canvas, bounds, tf, t); true }
            CyberMfsAssetId.MFS_UI_OTP_PIN_SCREEN -> { drawOtpPinHero(canvas, bounds, tf, t); true }
            CyberMfsAssetId.MFS_UI_BALANCE_ZERO -> { drawBalanceZeroHero(canvas, bounds, tf, t); true }
            else -> false
        }
    }

    private fun drawBkashBird(c: Canvas, s: Float) {
        // Stylized origami bird (magenta brand theme on white glyph)
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.72f, -s * 0.14f)
        path.lineTo(s * 0.08f, -s * 0.62f)
        path.lineTo(s * 0.22f, -s * 0.10f)
        path.close()
        c.drawPath(path, p)

        path.reset()
        path.moveTo(-s * 0.16f, -s * 0.06f)
        path.lineTo(s * 0.76f, -s * 0.24f)
        path.lineTo(s * 0.18f, s * 0.34f)
        path.close()
        c.drawPath(path, p)

        path.reset()
        path.moveTo(-s * 0.34f, s * 0.08f)
        path.lineTo(s * 0.16f, s * 0.34f)
        path.lineTo(-s * 0.42f, s * 0.64f)
        path.close()
        p.color = 0xFFFCE7F3.toInt()
        c.drawPath(path, p)
    }

    private fun drawNagadEmblem(c: Canvas, s: Float) {
        // Glowing orange-red circular badge
        p.color = Color.WHITE
        c.drawCircle(0f, 0f, s * 0.74f, p)
        p.shader = LinearGradient(-s * 0.6f, -s * 0.6f, s * 0.6f, s * 0.6f, intArrayOf(0xFFF7941D.toInt(), 0xFFED1C24.toInt()), null, Shader.TileMode.CLAMP)
        c.drawCircle(0f, 0f, s * 0.56f, p)
        p.shader = null
        // Dynamic flame/petal swirl
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.24f, s * 0.28f)
        path.cubicTo(-s * 0.18f, -s * 0.30f, s * 0.28f, -s * 0.36f, s * 0.30f, -s * 0.04f)
        path.cubicTo(s * 0.14f, -s * 0.06f, 0f, s * 0.12f, -s * 0.24f, s * 0.28f)
        path.close()
        c.drawPath(path, p)
    }

    private fun drawRocketEmblem(c: Canvas, s: Float, t: Float) {
        val lift = sin(t * 5f) * s * 0.05f
        c.save()
        c.translate(0f, lift)
        c.rotate(-35f)
        p.color = Color.WHITE
        path.reset()
        path.moveTo(0f, -s * 0.72f)
        path.quadTo(s * 0.30f, -s * 0.20f, s * 0.20f, s * 0.36f)
        path.lineTo(-s * 0.20f, s * 0.36f)
        path.quadTo(-s * 0.30f, -s * 0.20f, 0f, -s * 0.72f)
        path.close()
        c.drawPath(path, p)
        p.color = 0xFF8C3494.toInt()
        c.drawCircle(0f, -s * 0.16f, s * 0.12f, p)
        p.color = 0xFFFDE047.toInt()
        c.drawRect(-s * 0.12f, s * 0.36f, s * 0.12f, s * 0.62f, p)
        c.restore()
    }

    private fun drawUpayEmblem(c: Canvas, s: Float) {
        p.color = 0xFFFFD100.toInt()
        c.drawCircle(0f, 0f, s * 0.74f, p)
        p.color = 0xFF0054A6.toInt()
        c.drawCircle(-s * 0.24f, -s * 0.14f, s * 0.10f, p)
        c.drawCircle(s * 0.24f, -s * 0.14f, s * 0.10f, p)
        sp.color = 0xFF0054A6.toInt()
        sp.strokeWidth = (s * 0.11f).coerceAtLeast(3f)
        c.drawArc(RectF(-s * 0.36f, -s * 0.12f, s * 0.36f, s * 0.42f), 15f, 150f, false, sp)
    }

    private fun drawBankEmblem(c: Canvas, s: Float) {
        p.color = 0xFFFDE047.toInt()
        path.reset()
        path.moveTo(-s * 0.76f, -s * 0.18f)
        path.lineTo(0f, -s * 0.68f)
        path.lineTo(s * 0.76f, -s * 0.18f)
        path.close()
        c.drawPath(path, p)
        p.color = Color.WHITE
        for (i in -2..2 step 2) {
            c.drawRect(i * s * 0.22f - s * 0.08f, -s * 0.14f, i * s * 0.22f + s * 0.08f, s * 0.44f, p)
        }
        p.color = 0xFF34D399.toInt()
        c.drawRoundRect(RectF(-s * 0.76f, s * 0.44f, s * 0.76f, s * 0.62f), s * 0.04f, s * 0.04f, p)
    }

    private fun drawMiniAppPhone(c: Canvas, s: Float, accent: Int) {
        p.color = Color.WHITE
        c.drawRoundRect(RectF(-s * 0.44f, -s * 0.72f, s * 0.44f, s * 0.72f), s * 0.12f, s * 0.12f, p)
        p.color = accent
        c.drawRoundRect(RectF(-s * 0.36f, -s * 0.56f, s * 0.36f, -s * 0.20f), s * 0.06f, s * 0.06f, p)
        p.color = 0xFFCBD5E1.toInt()
        c.drawRect(-s * 0.34f, -s * 0.06f, -s * 0.04f, s * 0.20f, p)
        c.drawRect(s * 0.04f, -s * 0.06f, s * 0.34f, s * 0.20f, p)
        c.drawRect(-s * 0.34f, s * 0.30f, -s * 0.04f, s * 0.56f, p)
        c.drawRect(s * 0.04f, s * 0.30f, s * 0.34f, s * 0.56f, p)
    }

    private fun drawMiniOtp(c: Canvas, s: Float, t: Float) {
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(-s * 0.74f, -s * 0.42f, s * 0.74f, s * 0.42f), s * 0.12f, s * 0.12f, p)
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.06f).coerceAtLeast(2f)
        c.drawRoundRect(RectF(-s * 0.74f, -s * 0.42f, s * 0.74f, s * 0.42f), s * 0.12f, s * 0.12f, sp)
        for (i in 0..3) {
            val lit = ((t * 3f).toInt() % 4) >= i
            p.color = if (lit) 0xFFFDE047.toInt() else 0xFF475569.toInt()
            c.drawCircle(-s * 0.42f + i * s * 0.28f, 0f, s * 0.10f, p)
        }
    }

    private fun drawMiniZeroBalance(c: Canvas, s: Float) {
        p.color = 0xFFDC2626.toInt()
        c.drawRoundRect(RectF(-s * 0.74f, -s * 0.46f, s * 0.74f, s * 0.46f), s * 0.12f, s * 0.12f, p)
        p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER
        p.textSize = s * 0.42f
        p.isFakeBoldText = true
        c.drawText("৳0", 0f, s * 0.15f, p)
        p.isFakeBoldText = false
    }

    private fun drawHomeUiHero(c: Canvas, b: RectF, tf: Typeface, t: Float) {
        PoliticsCharactersRenderer.drawCardBackdrop(c, b, 0xFFE2136E.toInt(), 0xFF4C0519.toInt(), 0xFFF9A8D4.toInt(), tf, "মোবাইল ব্যাংকিং অ্যাপ ইন্টারফেস")
        val phone = RectF(b.left + 20f, b.top + b.height() * 0.25f, b.centerX() - 12f, b.bottom - 10f)
        p.color = 0xFFFFFFFF.toInt()
        c.drawRoundRect(phone, 16f, 16f, p)
        // Top magenta bar
        p.color = 0xFFE2136E.toInt()
        c.drawRoundRect(RectF(phone.left + 6f, phone.top + 6f, phone.right - 6f, phone.top + phone.height() * 0.34f), 10f, 10f, p)
        p.typeface = tf
        p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER
        p.textSize = (phone.height() * 0.11f).coerceIn(10f, 14f)
        c.drawText("Tap for Balance", phone.centerX(), phone.top + phone.height() * 0.24f, p)

        // 4 action buttons
        val labels = listOf("Send Money", "Cash Out", "Payment", "Mobile Recharge")
        val cols = listOf(0xFFE2136E.toInt(), 0xFFF7941D.toInt(), 0xFF8C3494.toInt(), 0xFF0054A6.toInt())
        val topY = phone.top + phone.height() * 0.42f
        val bh = (phone.bottom - topY - 12f) * 0.44f
        val bw = (phone.width() - 22f) * 0.5f
        for (i in 0..3) {
            val col = i % 2
            val row = i / 2
            val btn = RectF(
                phone.left + 8f + col * (bw + 6f),
                topY + row * (bh + 6f),
                phone.left + 8f + col * (bw + 6f) + bw,
                topY + row * (bh + 6f) + bh
            )
            p.color = cols[i]
            c.drawRoundRect(btn, 8f, 8f, p)
            p.color = Color.WHITE
            p.textSize = (bh * 0.32f).coerceIn(8f, 11f)
            c.drawText(labels[i], btn.centerX(), btn.centerY() + p.textSize * 0.34f, p)
        }

        // Right-side brand badges stack
        PoliticsCharactersRenderer.drawTraitPills(c, b, listOf("bKash / নগদ", "Rocket / upay", "সতর্ক থাকুন"), tf, 0xFFF9A8D4.toInt())
    }

    private fun drawOtpPinHero(c: Canvas, b: RectF, tf: Typeface, t: Float) {
        PoliticsCharactersRenderer.drawCardBackdrop(c, b, 0xFF0F766E.toInt(), 0xFF0F172A.toInt(), 0xFFFDE047.toInt(), tf, "OTP ও PIN সুরক্ষা সতর্কতা")
        val cx = b.centerX() - b.width() * 0.14f
        val card = RectF(b.left + 18f, b.top + b.height() * 0.28f, b.centerX() + 18f, b.bottom - 14f)
        p.color = 0xFF1E293B.toInt()
        c.drawRoundRect(card, 14f, 14f, p)
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = 2.5f
        c.drawRoundRect(card, 14f, 14f, sp)

        p.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.color = 0xFFFDE047.toInt()
        p.textSize = (card.height() * 0.28f).coerceIn(18f, 28f)
        c.drawText("OTP: 849201", card.centerX(), card.top + card.height() * 0.44f, p)

        // 5 PIN dot slots
        val startX = cx - 44f
        for (i in 0..4) {
            val active = ((t * 3f).toInt() % 6) > i
            p.color = if (active) 0xFFEF4444.toInt() else 0xFF475569.toInt()
            c.drawCircle(startX + i * 24f, card.bottom - card.height() * 0.24f, 8f, p)
        }
        PoliticsCharactersRenderer.drawTraitPills(c, b, listOf("PIN কাউকে নয়", "OTP গোপন রাখুন", "প্রতারণা রোধ"), tf, 0xFFFDE047.toInt())
    }

    private fun drawBalanceZeroHero(c: Canvas, b: RectF, tf: Typeface, t: Float) {
        PoliticsCharactersRenderer.drawCardBackdrop(c, b, 0xFF991B1B.toInt(), 0xFF2B0A0A.toInt(), 0xFFF87171.toInt(), tf, "সতর্কতা: অ্যাকাউন্ট ব্যালেন্স শূন্য!")
        val box = RectF(b.left + 18f, b.top + b.height() * 0.30f, b.centerX() + 14f, b.bottom - 14f)
        val blink = if (sin(t * 7f) > 0f) 0xFFDC2626.toInt() else 0xFF7F1D1D.toInt()
        p.color = blink
        c.drawRoundRect(box, 14f, 14f, p)
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = (box.height() * 0.40f).coerceIn(22f, 36f)
        c.drawText("৳ 0.00", box.centerX(), box.centerY() + p.textSize * 0.32f, p)
        PoliticsCharactersRenderer.drawTraitPills(c, b, listOf("টাকা উধাও", "তাত্ক্ষণিক অভিযোগ", "১৬২১৬ / হেল্পলাইন"), tf, 0xFFF87171.toInt())
    }
}
