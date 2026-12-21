package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Handcrafted animated 3D vector glyphs for:
 * - Category 3: Social Media & Apps (18 icons)
 * - Category 4: Mobile Banking, MFS & Banks (22 icons)
 */
object UniversalIconGlyphsB {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val rect = RectF()
    private val path = Path()

    fun draw(canvas: Canvas, id: UniversalIconId, r: Float, t: Float, beat: Float, accent: Int): Boolean {
        when (id) {
            // ==================== SOCIAL MEDIA & APPS ====================
            UniversalIconId.SOC_FACEBOOK -> drawLetterCircle(canvas, r, 0xFF1877F2.toInt(), "f", Color.WHITE, 1.40f)
            UniversalIconId.SOC_YOUTUBE -> drawYouTube(canvas, r)
            UniversalIconId.SOC_TIKTOK -> drawTikTok(canvas, r, t)
            UniversalIconId.SOC_INSTAGRAM -> drawInstagram(canvas, r)
            UniversalIconId.SOC_WHATSAPP -> drawWhatsApp(canvas, r)
            UniversalIconId.SOC_MESSENGER -> drawMessenger(canvas, r, t)
            UniversalIconId.SOC_TELEGRAM -> drawTelegram(canvas, r, t)
            UniversalIconId.SOC_IMO -> drawLetterCircle(canvas, r, 0xFF00AEEF.toInt(), "imo", Color.WHITE, 0.72f)
            UniversalIconId.SOC_TWITTER_X -> drawLetterCircle(canvas, r, 0xFF0F172A.toInt(), "𝕏", Color.WHITE, 1.25f, ring = Color.WHITE)
            UniversalIconId.SOC_LINKEDIN -> drawLetterRoundBox(canvas, r, 0xFF0A66C2.toInt(), "in", Color.WHITE, 1.05f)
            UniversalIconId.SOC_SNAPCHAT -> drawSnapchat(canvas, r)
            UniversalIconId.SOC_PINTEREST -> drawLetterCircle(canvas, r, 0xFFE60023.toInt(), "P", Color.WHITE, 1.25f)
            UniversalIconId.SOC_GOOGLE -> drawGoogle(canvas, r)
            UniversalIconId.SOC_PLAYSTORE -> drawPlayStore(canvas, r)
            UniversalIconId.SOC_GMAIL -> drawGmail(canvas, r)
            UniversalIconId.SOC_LIVE_STREAM -> drawLiveStream(canvas, r, t)
            UniversalIconId.SOC_VERIFIED -> drawVerifiedBadge(canvas, r, t)
            UniversalIconId.SOC_HASHTAG -> drawLetterCircle(canvas, r, 0xFF7C3AED.toInt(), "#", 0xFFFDE047.toInt(), 1.35f)

            // ==================== MOBILE BANKING, MFS & BANKS ====================
            UniversalIconId.MFS_BKASH -> drawBkash(canvas, r, t)
            UniversalIconId.MFS_NAGAD -> drawMfsMonogram(canvas, r, 0xFFF6921E.toInt(), 0xFFD9480F.toInt(), "নগদ", 0.56f, Color.WHITE)
            UniversalIconId.MFS_ROCKET -> drawMfsMonogram(canvas, r, 0xFF8C3494.toInt(), 0xFF4C1D95.toInt(), "R", 1.18f, Color.WHITE, rocketSpark = true)
            UniversalIconId.MFS_UPAY -> drawMfsMonogram(canvas, r, 0xFF0055A5.toInt(), 0xFF0C4A6E.toInt(), "U", 1.18f, 0xFFFACC15.toInt())
            UniversalIconId.MFS_MCASH -> drawMfsMonogram(canvas, r, 0xFF00843D.toInt(), 0xFF064E3B.toInt(), "m", 1.18f, Color.WHITE)
            UniversalIconId.MFS_TAP -> drawMfsMonogram(canvas, r, 0xFF16A34A.toInt(), 0xFF14532D.toInt(), "tap", 0.66f, Color.WHITE)
            UniversalIconId.MFS_MYCASH -> drawMfsMonogram(canvas, r, 0xFF0284C7.toInt(), 0xFF0C4A6E.toInt(), "MC", 0.78f, Color.WHITE)
            UniversalIconId.MFS_OKWALLET -> drawMfsMonogram(canvas, r, 0xFFDC2626.toInt(), 0xFF7F1D1D.toInt(), "OK", 0.88f, Color.WHITE)
            UniversalIconId.MFS_SURECASH -> drawMfsMonogram(canvas, r, 0xFFEA580C.toInt(), 0xFF7C2D12.toInt(), "SC", 0.84f, Color.WHITE)
            UniversalIconId.MFS_TELECASH -> drawMfsMonogram(canvas, r, 0xFF2563EB.toInt(), 0xFF1E3A8A.toInt(), "TC", 0.82f, Color.WHITE)
            UniversalIconId.MFS_ISLAMIC_WALLET -> drawMfsMonogram(canvas, r, 0xFF047857.toInt(), 0xFF064E3B.toInt(), "IW", 0.82f, 0xFFFDE047.toInt())
            UniversalIconId.MFS_RUPALI_CASH -> drawMfsMonogram(canvas, r, 0xFF1D4ED8.toInt(), 0xFF1E3A8A.toInt(), "RC", 0.82f, 0xFFFDE047.toInt())
            UniversalIconId.MFS_CELLFIN -> drawMfsMonogram(canvas, r, 0xFF007A33.toInt(), 0xFF052E16.toInt(), "CF", 0.82f, 0xFFFACC15.toInt())
            UniversalIconId.MFS_CITYTOUCH -> drawMfsMonogram(canvas, r, 0xFFDC2626.toInt(), 0xFF0F172A.toInt(), "CT", 0.82f, Color.WHITE)
            UniversalIconId.MFS_NEXUSPAY -> drawMfsMonogram(canvas, r, 0xFF005A32.toInt(), 0xFF022C22.toInt(), "NP", 0.82f, 0xFF34D399.toInt())
            UniversalIconId.MFS_BANGLA_QR -> drawBanglaQr(canvas, r, t)
            UniversalIconId.MFS_EKPAY -> drawMfsMonogram(canvas, r, 0xFF006A4E.toInt(), 0xFF064E3B.toInt(), "ek", 0.90f, 0xFFFDE047.toInt())
            UniversalIconId.FIN_BANK_BLDG -> drawBankBuilding(canvas, r)
            UniversalIconId.FIN_ATM_CARD -> drawAtmCard(canvas, r, accent)
            UniversalIconId.FIN_TAKA_CASH -> drawTakaCash(canvas, r, t)
            UniversalIconId.FIN_CASH_OUT -> drawCashOut(canvas, r, t)
            UniversalIconId.FIN_RECHARGE -> drawRecharge(canvas, r, t)

            else -> return false
        }
        return true
    }

    // ==================== SOCIAL HELPERS ====================

    private fun drawLetterCircle(canvas: Canvas, r: Float, bg: Int, label: String, fg: Int, scale: Float, ring: Int? = null) {
        p.color = bg
        canvas.drawCircle(0f, 0f, r * 0.88f, p)
        if (ring != null) {
            s.color = ring
            s.strokeWidth = r * 0.08f
            canvas.drawCircle(0f, 0f, r * 0.88f, s)
        }
        p.color = fg
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = r * scale
        canvas.drawText(label, 0f, p.textSize * 0.34f, p)
    }

    private fun drawLetterRoundBox(canvas: Canvas, r: Float, bg: Int, label: String, fg: Int, scale: Float) {
        p.color = bg
        rect.set(-r * 0.84f, -r * 0.84f, r * 0.84f, r * 0.84f)
        canvas.drawRoundRect(rect, r * 0.24f, r * 0.24f, p)
        p.color = fg
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = r * scale
        canvas.drawText(label, 0f, p.textSize * 0.34f, p)
    }

    private fun drawYouTube(canvas: Canvas, r: Float) {
        p.color = 0xFFFF0000.toInt()
        rect.set(-r * 0.92f, -r * 0.64f, r * 0.92f, r * 0.64f)
        canvas.drawRoundRect(rect, r * 0.32f, r * 0.32f, p)
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-r * 0.22f, -r * 0.30f)
        path.lineTo(r * 0.36f, 0f)
        path.lineTo(-r * 0.22f, r * 0.30f)
        path.close()
        canvas.drawPath(path, p)
    }

    private fun drawTikTok(canvas: Canvas, r: Float, t: Float) {
        val jit = sin(t * 9f) * r * 0.04f
        s.strokeWidth = r * 0.20f
        // Cyan offset
        s.color = 0xFF25F4EE.toInt()
        canvas.drawLine(-jit + r * 0.14f, -r * 0.62f, -jit + r * 0.14f, r * 0.44f, s)
        canvas.drawCircle(-jit - r * 0.16f, r * 0.44f, r * 0.28f, s)
        // Pink offset
        s.color = 0xFFFE2C55.toInt()
        canvas.drawLine(jit + r * 0.20f, -r * 0.58f, jit + r * 0.20f, r * 0.48f, s)
        canvas.drawCircle(jit - r * 0.10f, r * 0.48f, r * 0.28f, s)
        // White core note
        s.color = Color.WHITE
        canvas.drawLine(r * 0.17f, -r * 0.60f, r * 0.17f, r * 0.46f, s)
        canvas.drawArc(RectF(r * 0.17f, -r * 0.60f, r * 0.72f, -r * 0.14f), 90f, 90f, false, s)
        canvas.drawCircle(-r * 0.13f, r * 0.46f, r * 0.28f, s)
    }

    private fun drawInstagram(canvas: Canvas, r: Float) {
        s.color = Color.WHITE
        s.strokeWidth = r * 0.13f
        rect.set(-r * 0.78f, -r * 0.78f, r * 0.78f, r * 0.78f)
        canvas.drawRoundRect(rect, r * 0.40f, r * 0.40f, s)
        canvas.drawCircle(0f, 0f, r * 0.34f, s)
        p.color = Color.WHITE
        canvas.drawCircle(r * 0.42f, -r * 0.42f, r * 0.10f, p)
    }

    private fun drawWhatsApp(canvas: Canvas, r: Float) {
        p.color = 0xFF25D366.toInt()
        canvas.drawCircle(0f, -r * 0.04f, r * 0.80f, p)
        path.reset()
        path.moveTo(-r * 0.46f, r * 0.56f)
        path.lineTo(-r * 0.78f, r * 0.84f)
        path.lineTo(-r * 0.14f, r * 0.68f)
        path.close()
        canvas.drawPath(path, p)
        s.color = Color.WHITE
        s.strokeWidth = r * 0.11f
        canvas.drawCircle(0f, -r * 0.04f, r * 0.78f, s)
        s.strokeWidth = r * 0.18f
        canvas.drawArc(RectF(-r * 0.42f, -r * 0.42f, r * 0.42f, r * 0.34f), 25f, 160f, false, s)
    }

    private fun drawMessenger(canvas: Canvas, r: Float, t: Float) {
        val sc = 1f + 0.04f * sin(t * 6f)
        canvas.save()
        canvas.scale(sc, sc)
        p.color = 0xFF00B2FF.toInt()
        canvas.drawOval(RectF(-r * 0.82f, -r * 0.78f, r * 0.82f, r * 0.66f), p)
        path.reset()
        path.moveTo(-r * 0.42f, r * 0.52f)
        path.lineTo(-r * 0.56f, r * 0.86f)
        path.lineTo(-r * 0.08f, r * 0.64f)
        path.close()
        canvas.drawPath(path, p)
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-r * 0.46f, r * 0.16f)
        path.lineTo(-r * 0.08f, -r * 0.24f)
        path.lineTo(r * 0.12f, r * 0.02f)
        path.lineTo(r * 0.46f, -r * 0.24f)
        path.lineTo(r * 0.08f, r * 0.18f)
        path.lineTo(-r * 0.12f, -r * 0.08f)
        path.close()
        canvas.drawPath(path, p)
        canvas.restore()
    }

    private fun drawTelegram(canvas: Canvas, r: Float, t: Float) {
        val glide = sin(t * 5f) * r * 0.05f
        p.color = 0xFF26A5E4.toInt()
        canvas.drawCircle(0f, 0f, r * 0.86f, p)
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-r * 0.52f, -r * 0.02f + glide)
        path.lineTo(r * 0.52f, -r * 0.44f + glide)
        path.lineTo(r * 0.28f, r * 0.46f + glide)
        path.lineTo(-r * 0.08f, r * 0.18f + glide)
        path.close()
        canvas.drawPath(path, p)
    }

    private fun drawSnapchat(canvas: Canvas, r: Float) {
        p.color = 0xFFFACC15.toInt()
        canvas.drawRoundRect(RectF(-r * 0.82f, -r * 0.82f, r * 0.82f, r * 0.82f), r * 0.28f, r * 0.28f, p)
        p.color = Color.WHITE
        canvas.drawCircle(0f, -r * 0.16f, r * 0.36f, p)
        path.reset()
        path.moveTo(-r * 0.34f, -r * 0.12f)
        path.lineTo(-r * 0.52f, r * 0.48f)
        path.lineTo(r * 0.52f, r * 0.48f)
        path.lineTo(r * 0.34f, -r * 0.12f)
        path.close()
        canvas.drawPath(path, p)
        s.color = 0xFF0F172A.toInt()
        s.strokeWidth = r * 0.07f
        canvas.drawCircle(0f, -r * 0.16f, r * 0.36f, s)
    }

    private fun drawGoogle(canvas: Canvas, r: Float) {
        p.color = Color.WHITE
        canvas.drawCircle(0f, 0f, r * 0.86f, p)
        s.strokeWidth = r * 0.26f
        rect.set(-r * 0.52f, -r * 0.52f, r * 0.52f, r * 0.52f)
        s.color = 0xFFEA4335.toInt(); canvas.drawArc(rect, 210f, 110f, false, s)
        s.color = 0xFFFBBC05.toInt(); canvas.drawArc(rect, 130f, 85f, false, s)
        s.color = 0xFF34A853.toInt(); canvas.drawArc(rect, 35f, 100f, false, s)
        s.color = 0xFF4285F4.toInt(); canvas.drawArc(rect, -10f, 50f, false, s)
        canvas.drawLine(0f, 0f, r * 0.62f, 0f, s)
    }

    private fun drawPlayStore(canvas: Canvas, r: Float) {
        path.reset()
        path.moveTo(-r * 0.56f, -r * 0.72f)
        path.lineTo(r * 0.74f, 0f)
        path.lineTo(-r * 0.56f, r * 0.72f)
        path.close()
        p.color = 0xFF34D399.toInt()
        canvas.drawPath(path, p)
        p.color = 0xFF38BDF8.toInt()
        path.reset()
        path.moveTo(-r * 0.56f, -r * 0.72f)
        path.lineTo(r * 0.12f, 0f)
        path.lineTo(-r * 0.56f, r * 0.72f)
        path.close()
        canvas.drawPath(path, p)
    }

    private fun drawGmail(canvas: Canvas, r: Float) {
        p.color = Color.WHITE
        rect.set(-r * 0.86f, -r * 0.60f, r * 0.86f, r * 0.60f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        s.color = 0xFFEA4335.toInt()
        s.strokeWidth = r * 0.18f
        path.reset()
        path.moveTo(-r * 0.72f, r * 0.44f)
        path.lineTo(-r * 0.72f, -r * 0.40f)
        path.lineTo(0f, r * 0.12f)
        path.lineTo(r * 0.72f, -r * 0.40f)
        path.lineTo(r * 0.72f, r * 0.44f)
        canvas.drawPath(path, s)
    }

    private fun drawLiveStream(canvas: Canvas, r: Float, t: Float) {
        val pulse = 0.7f + 0.3f * sin(t * 9f)
        s.color = Color.argb((pulse * 220).toInt(), 255, 255, 255)
        s.strokeWidth = r * 0.10f
        canvas.drawArc(RectF(-r * 0.78f, -r * 0.78f, r * 0.78f, r * 0.78f), 140f, 80f, false, s)
        canvas.drawArc(RectF(-r * 0.78f, -r * 0.78f, r * 0.78f, r * 0.78f), -40f, 80f, false, s)
        p.color = 0xFFEF4444.toInt()
        canvas.drawCircle(0f, 0f, r * 0.44f, p)
        p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textSize = r * 0.34f
        canvas.drawText("LIVE", 0f, p.textSize * 0.34f, p)
    }

    private fun drawVerifiedBadge(canvas: Canvas, r: Float, t: Float) {
        val rot = t * 18f
        canvas.save()
        canvas.rotate(rot)
        p.color = 0xFF38BDF8.toInt()
        path.reset()
        val pts = 16
        for (i in 0 until pts) {
            val a = i * (2 * PI / pts)
            val rad = if (i % 2 == 0) r * 0.88f else r * 0.70f
            val px = (cos(a) * rad).toFloat()
            val py = (sin(a) * rad).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        canvas.drawPath(path, p)
        canvas.restore()
        s.color = Color.WHITE
        s.strokeWidth = r * 0.18f
        path.reset()
        path.moveTo(-r * 0.34f, r * 0.02f)
        path.lineTo(-r * 0.06f, r * 0.32f)
        path.lineTo(r * 0.40f, -r * 0.26f)
        canvas.drawPath(path, s)
    }

    // ==================== MOBILE BANKING HELPERS ====================

    private fun drawBkash(canvas: Canvas, r: Float, t: Float) {
        val flap = sin(t * 7f) * r * 0.05f
        // Iconic pink bKash origami bird mark
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-r * 0.62f, -r * 0.64f + flap)
        path.lineTo(r * 0.18f, -r * 0.12f)
        path.lineTo(-r * 0.24f, r * 0.36f)
        path.close()
        canvas.drawPath(path, p)
        p.color = 0xFFFCE7F3.toInt()
        path.reset()
        path.moveTo(r * 0.18f, -r * 0.12f)
        path.lineTo(r * 0.74f, -r * 0.26f - flap)
        path.lineTo(r * 0.38f, r * 0.50f)
        path.close()
        canvas.drawPath(path, p)
        p.color = 0xFFF9A8D4.toInt()
        path.reset()
        path.moveTo(-r * 0.24f, r * 0.36f)
        path.lineTo(r * 0.38f, r * 0.50f)
        path.lineTo(-r * 0.10f, r * 0.78f)
        path.close()
        canvas.drawPath(path, p)
    }

    private fun drawMfsMonogram(
        canvas: Canvas, r: Float, c1: Int, c2: Int,
        label: String, textScale: Float, fg: Int, rocketSpark: Boolean = false
    ) {
        p.color = c1
        rect.set(-r * 0.84f, -r * 0.84f, r * 0.84f, r * 0.84f)
        canvas.drawRoundRect(rect, r * 0.36f, r * 0.36f, p)
        p.color = c2
        rect.set(-r * 0.84f, r * 0.10f, r * 0.84f, r * 0.84f)
        canvas.drawRoundRect(rect, r * 0.30f, r * 0.30f, p)
        s.color = Color.WHITE
        s.strokeWidth = r * 0.08f
        rect.set(-r * 0.84f, -r * 0.84f, r * 0.84f, r * 0.84f)
        canvas.drawRoundRect(rect, r * 0.36f, r * 0.36f, s)
        p.color = fg
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = r * textScale
        canvas.drawText(label, 0f, p.textSize * 0.34f, p)
        if (rocketSpark) {
            p.color = 0xFFFDE047.toInt()
            canvas.drawCircle(r * 0.48f, -r * 0.48f, r * 0.14f, p)
        }
    }

    private fun drawBanglaQr(canvas: Canvas, r: Float, t: Float) {
        p.color = Color.WHITE
        rect.set(-r * 0.82f, -r * 0.82f, r * 0.82f, r * 0.82f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        p.color = 0xFF006A4E.toInt()
        canvas.drawRect(-r * 0.64f, -r * 0.64f, -r * 0.18f, -r * 0.18f, p)
        canvas.drawRect(r * 0.18f, -r * 0.64f, r * 0.64f, -r * 0.18f, p)
        canvas.drawRect(-r * 0.64f, r * 0.18f, -r * 0.18f, r * 0.64f, p)
        p.color = 0xFFF42A41.toInt()
        canvas.drawCircle(r * 0.40f, r * 0.40f, r * 0.24f, p)
        val scanY = sin(t * 5f) * r * 0.66f
        s.color = 0xFFEF4444.toInt()
        s.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.72f, scanY, r * 0.72f, scanY, s)
    }

    private fun drawBankBuilding(canvas: Canvas, r: Float) {
        p.color = 0xFFFDE68A.toInt()
        path.reset()
        path.moveTo(0f, -r * 0.82f)
        path.lineTo(r * 0.86f, -r * 0.30f)
        path.lineTo(-r * 0.86f, -r * 0.30f)
        path.close()
        canvas.drawPath(path, p)
        p.color = Color.WHITE
        for (i in -1..1) {
            canvas.drawRect(i * r * 0.44f - r * 0.12f, -r * 0.22f, i * r * 0.44f + r * 0.12f, r * 0.48f, p)
        }
        p.color = 0xFFFACC15.toInt()
        canvas.drawRoundRect(RectF(-r * 0.86f, r * 0.48f, r * 0.86f, r * 0.74f), r * 0.08f, r * 0.08f, p)
    }

    private fun drawAtmCard(canvas: Canvas, r: Float, accent: Int) {
        p.color = 0xFF0EA5E9.toInt()
        rect.set(-r * 0.88f, -r * 0.56f, r * 0.88f, r * 0.56f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawRect(-r * 0.88f, -r * 0.28f, r * 0.88f, -r * 0.02f, p)
        p.color = 0xFFFACC15.toInt()
        canvas.drawRoundRect(RectF(-r * 0.66f, r * 0.10f, -r * 0.30f, r * 0.36f), r * 0.06f, r * 0.06f, p)
        p.color = accent
        canvas.drawCircle(r * 0.42f, r * 0.24f, r * 0.16f, p)
        p.color = 0xFFEF4444.toInt()
        canvas.drawCircle(r * 0.60f, r * 0.24f, r * 0.16f, p)
    }

    private fun drawTakaCash(canvas: Canvas, r: Float, t: Float) {
        val sc = 1f + 0.05f * sin(t * 5f)
        canvas.save()
        canvas.scale(sc, sc)
        p.color = 0xFF22C55E.toInt()
        rect.set(-r * 0.90f, -r * 0.54f, r * 0.90f, r * 0.54f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        s.color = 0xFFDCFCE7.toInt()
        s.strokeWidth = r * 0.07f
        rect.set(-r * 0.72f, -r * 0.38f, r * 0.72f, r * 0.38f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, s)
        p.color = 0xFFFDE047.toInt()
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = r * 0.76f
        canvas.drawText("৳", 0f, p.textSize * 0.32f, p)
        canvas.restore()
    }

    private fun drawCashOut(canvas: Canvas, r: Float, t: Float) {
        val dy = sin(t * 6f) * r * 0.08f
        p.color = 0xFFFDE047.toInt()
        rect.set(-r * 0.68f, -r * 0.68f, r * 0.68f, r * 0.08f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        p.color = 0xFF0F172A.toInt()
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = r * 0.56f
        canvas.drawText("৳", 0f, -r * 0.10f, p)
        // Arrow down
        s.color = Color.WHITE
        s.strokeWidth = r * 0.14f
        canvas.drawLine(0f, r * 0.18f + dy, 0f, r * 0.72f + dy, s)
        canvas.drawLine(-r * 0.28f, r * 0.48f + dy, 0f, r * 0.74f + dy, s)
        canvas.drawLine(r * 0.28f, r * 0.48f + dy, 0f, r * 0.74f + dy, s)
    }

    private fun drawRecharge(canvas: Canvas, r: Float, t: Float) {
        p.color = Color.WHITE
        rect.set(-r * 0.48f, -r * 0.80f, r * 0.48f, r * 0.80f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        p.color = 0xFF7C3AED.toInt()
        rect.set(-r * 0.36f, -r * 0.60f, r * 0.36f, r * 0.52f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
        val sc = 0.9f + 0.15f * sin(t * 7f)
        canvas.save()
        canvas.scale(sc, sc)
        p.color = 0xFFFDE047.toInt()
        path.reset()
        path.moveTo(r * 0.06f, -r * 0.42f)
        path.lineTo(-r * 0.22f, r * 0.02f)
        path.lineTo(0f, r * 0.02f)
        path.lineTo(-r * 0.08f, r * 0.36f)
        path.lineTo(r * 0.22f, -r * 0.08f)
        path.lineTo(0f, -r * 0.08f)
        path.close()
        canvas.drawPath(path, p)
        canvas.restore()
    }
}
