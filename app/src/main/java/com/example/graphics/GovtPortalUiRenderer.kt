package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import kotlin.math.abs
import kotlin.math.sin

/**
 * Renders live, animated Browser / Smartphone Portal UI simulations for Bangladesh Govt
 * Digital Services:
 * - BRTA Service Portal (bsp.brta.gov.bd/v/) — Login, Learner, Smart Card DL, Renewal,
 *   Tax Token/Fitness, Ownership Transfer, Biometric Appointment, E-DL Download,
 *   plus Portal Troubleshooting Error Alerts & Solution Checklists.
 * - e-Passport Portal (epassport.gov.bd) — 5-step progress, 48/64-page, 5/10-year cards,
 *   Regular/Express/Super Express, Police Verification & Biometrics.
 * - NID Services (services.nidw.gov.bd) — Smart NID 3D mockup, correction/reissue & Face Scan.
 * - Birth & Death Registration (bdris.gov.bd) — 17-digit verification & digital certificate.
 */
object GovtPortalUiRenderer {

    enum class PortalMode(
        val url: String,
        val titleBn: String,
        val headerTopHex: Int,
        val headerBotHex: Int,
        val accentHex: Int
    ) {
        BRTA_BSP(
            url = "https://bsp.brta.gov.bd/v/",
            titleBn = "BRTA সার্ভিস পোর্টাল",
            headerTopHex = 0xFF006A4E.toInt(),
            headerBotHex = 0xFF064E3B.toInt(),
            accentHex = 0xFFF42A41.toInt()
        ),
        EPASSPORT(
            url = "https://epassport.gov.bd",
            titleBn = "ই-পাসপোর্ট পোর্টাল",
            headerTopHex = 0xFF14532D.toInt(),
            headerBotHex = 0xFF052E16.toInt(),
            accentHex = 0xFFFACC15.toInt()
        ),
        NID_SERVICES(
            url = "https://services.nidw.gov.bd",
            titleBn = "এনআইডি সার্ভিস",
            headerTopHex = 0xFF1E3A8A.toInt(),
            headerBotHex = 0xFF0F172A.toInt(),
            accentHex = 0xFF38BDF8.toInt()
        ),
        BDRIS_BIRTH_DEATH(
            url = "https://bdris.gov.bd",
            titleBn = "জন্ম ও মৃত্যু নিবন্ধন",
            headerTopHex = 0xFF0F766E.toInt(),
            headerBotHex = 0xFF134E4A.toInt(),
            accentHex = 0xFF34D399.toInt()
        )
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()
    private val path = Path()

    fun detectPortalMode(text: String): PortalMode? {
        val t = text.lowercase()
        if (t.isBlank()) return null
        return when {
            listOf("bsp", "brta", "বিআরটিএ", "ড্রাইভিং লাইসেন্স", "ড্রাইভিং", "লার্নার", "শিক্ষানবিশ", "স্মার্ট কার্ড লাইসেন্স", "ট্যাক্স টোকেন", "ফিটনেস", "মালিকানা পরিবর্তন", "e-driving", "driving license", "learner", "tax token", "fitness", "biometric", "বায়োমেট্রিক", "নবায়ন").any { t.contains(it) } ->
                PortalMode.BRTA_BSP
            listOf("ই-পাসপোর্ট", "ইপাসপোর্ট", "পাসপোর্ট", "epassport", "e-passport", "passport", "পুলিশ ভেরিফিকেশন", "police verification", "48 page", "64 page", "৪৮ পৃষ্ঠা", "৬৪ পৃষ্ঠা").any { t.contains(it) } ->
                PortalMode.EPASSPORT
            listOf("services.nidw", "nidw", "এনআইডি", "ভোটার", "জাতীয় পরিচয়পত্র", "স্মার্ট কার্ড", "face verification", "ফেস ভেরিফিকেশন", "জন্মতারিখ সংশোধন", "nid correction", "nid").any { t.contains(it) } ->
                PortalMode.NID_SERVICES
            listOf("bdris", "জন্ম নিবন্ধন", "মৃত্যু নিবন্ধন", "জন্ম সনদ", "মৃত্যু সনদ", "১৭ ডিজিট", "17 digit", "birth certificate", "death certificate", "birth registration").any { t.contains(it) } ->
                PortalMode.BDRIS_BIRTH_DEATH
            else -> null
        }
    }

    fun isPortalErrorSlide(text: String): Boolean {
        val t = text.lowercase()
        return listOf(
            "server busy", "সার্ভার ব্যস্ত", "সার্ভার ডাউন", "সার্ভার এরর", "সার্ভার সমস্যা",
            "nid mismatch", "মিসম্যাচ", "মিলছে না", "ভুল তথ্য",
            "upload error", "সাইজ", "ছবি আপলোড", "স্বাক্ষর", "photo error", "signature",
            "payment pending", "পেমেন্ট পেন্ডিং", "টাকা কেটেছে", "পেন্ডিং", "এরর", "সমস্যা", "error"
        ).any { t.contains(it) }
    }

    /**
     * Draws an authentic, animated browser/portal card inside [area] with URL bar,
     * auto-typing fields, green checkmarks, animated mouse cursor, and optional error->solution overlay.
     */
    fun drawPortalSimulation(
        canvas: Canvas,
        area: RectF,
        mode: PortalMode,
        slideText: String,
        typeface: Typeface,
        progress: Float,
        t: Float
    ) {
        if (area.width() < 110f || area.height() < 76f) return
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.22f).coerceIn(0.2f, 1f))
        canvas.save()
        canvas.scale(enter, enter, area.centerX(), area.centerY())

        val cr = 14f
        // Drop shadow
        paint.shader = null
        paint.color = 0x77000000
        rect.set(area.left + 4f, area.top + 6f, area.right + 4f, area.bottom + 8f)
        canvas.drawRoundRect(rect, cr, cr, paint)

        // Browser white shell
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawRoundRect(area, cr, cr, paint)

        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(area, cr, cr, Path.Direction.CW) })

        // Top chrome URL bar
        val chromeH = (area.height() * 0.17f).coerceIn(20f, 30f)
        paint.color = 0xFF1E293B.toInt()
        canvas.drawRect(area.left, area.top, area.right, area.top + chromeH, paint)
        // Traffic dots
        val dotR = (chromeH * 0.16f).coerceIn(2.5f, 4.5f)
        paint.color = 0xFFEF4444.toInt(); canvas.drawCircle(area.left + 12f, area.top + chromeH * 0.5f, dotR, paint)
        paint.color = 0xFFFACC15.toInt(); canvas.drawCircle(area.left + 23f, area.top + chromeH * 0.5f, dotR, paint)
        paint.color = 0xFF22C55E.toInt(); canvas.drawCircle(area.left + 34f, area.top + chromeH * 0.5f, dotR, paint)

        // URL pill
        val urlBox = RectF(area.left + 46f, area.top + chromeH * 0.18f, area.right - 10f, area.top + chromeH * 0.82f)
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(urlBox, 8f, 8f, paint)
        paint.color = 0xFF86EFAC.toInt()
        paint.typeface = Typeface.MONOSPACE
        paint.isFakeBoldText = false
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = (chromeH * 0.42f).coerceIn(7.5f, 12f)
        canvas.drawText(
            TextUtils.ellipsize("🔒 ${mode.url}", TextPaint(paint), urlBox.width() - 12f, TextUtils.TruncateAt.END).toString(),
            urlBox.left + 8f, urlBox.centerY() + paint.textSize * 0.34f, paint
        )

        // Official Govt Portal Banner
        val bannerTop = area.top + chromeH
        val bannerH = (area.height() * 0.18f).coerceIn(22f, 34f)
        paint.shader = LinearGradient(area.left, bannerTop, area.right, bannerTop + bannerH, intArrayOf(mode.headerTopHex, mode.headerBotHex), null, Shader.TileMode.CLAMP)
        canvas.drawRect(area.left, bannerTop, area.right, bannerTop + bannerH, paint)
        paint.shader = null
        // Small BD emblem disc
        val emR = bannerH * 0.32f
        paint.color = 0xFF006A4E.toInt()
        canvas.drawCircle(area.left + emR + 10f, bannerTop + bannerH * 0.5f, emR, paint)
        paint.color = 0xFFF42A41.toInt()
        canvas.drawCircle(area.left + emR + 10f, bannerTop + bannerH * 0.5f, emR * 0.46f, paint)

        paint.color = Color.WHITE
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textSize = (bannerH * 0.46f).coerceIn(9f, 16f)
        canvas.drawText(mode.titleBn, area.left + emR * 2f + 16f, bannerTop + bannerH * 0.5f + paint.textSize * 0.34f, paint)

        // Portal Body Area
        val body = RectF(area.left + 8f, bannerTop + bannerH + 6f, area.right - 8f, area.bottom - 8f)
        when (mode) {
            PortalMode.BRTA_BSP -> drawBrtaBody(canvas, body, slideText, typeface, progress, t)
            PortalMode.EPASSPORT -> drawEpassportBody(canvas, body, slideText, typeface, progress, t)
            PortalMode.NID_SERVICES -> drawNidBody(canvas, body, slideText, typeface, progress, t)
            PortalMode.BDRIS_BIRTH_DEATH -> drawBdrisBody(canvas, body, slideText, typeface, progress, t)
        }

        // Portal Error / Troubleshooting Modal flipping into Solution checklist
        if (isPortalErrorSlide(slideText)) {
            drawErrorOrSolutionOverlay(canvas, body, slideText, typeface, progress, t)
        }

        // Animated clicking cursor moving smoothly toward Submit/Action button
        val cursorT = ((progress * 1.4f) % 1f)
        val curX = body.left + body.width() * (0.30f + 0.52f * cursorT)
        val curY = body.top + body.height() * (0.34f + 0.44f * cursorT)
        val clickPress = if (cursorT > 0.80f) 1f else 0f
        SocialBrandIcons.drawPointerHand(canvas, curX, curY, (body.height() * 0.24f).coerceIn(16f, 28f), clickPress)

        canvas.restore()

        // Crisp border frame
        stroke.color = mode.accentHex
        stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(area, cr, cr, stroke)
        canvas.restore()
    }

    private fun drawBrtaBody(canvas: Canvas, body: RectF, text: String, tf: Typeface, progress: Float, t: Float) {
        val lower = text.lowercase()
        val subtitle = when {
            lower.contains("লার্নার") || lower.contains("শিক্ষানবিশ") || lower.contains("learner") -> "শিক্ষানবিশ লাইসেন্স আবেদন"
            lower.contains("নবায়ন") || lower.contains("নবায়ন") || lower.contains("renew") -> "লাইসেন্স নবায়ন আবেদন"
            lower.contains("মালিকানা") || lower.contains("transfer") -> "মালিকানা পরিবর্তন ফর্ম"
            lower.contains("ট্যাক্স") || lower.contains("ফিটনেস") || lower.contains("tax") || lower.contains("fitness") -> "ট্যাক্স টোকেন ও ফিটনেস"
            lower.contains("বায়োমেট্রিক") || lower.contains("বায়োমেট্রিক") || lower.contains("biometric") -> "বায়োমেট্রিক অ্যাপয়েন্টমেন্ট"
            lower.contains("ডাউনলোড") || lower.contains("pdf") || lower.contains("ই-লাইসেন্স") -> "ই-ড্রাইভিং লাইসেন্স PDF"
            else -> "লগইন • NID + DOB + OTP"
        }
        drawFormChipHeader(canvas, body, subtitle, 0xFF006A4E.toInt(), tf)
        val fields = listOf(
            "NID / নম্বর" to "১৯৯৫২৬XXXXXXXX",
            "জন্ম তারিখ" to "১৫-০৮-১৯৯৫",
            "মোবাইল OTP" to "৪৮২৯ ✔"
        )
        drawAutoTypingFields(canvas, RectF(body.left, body.top + body.height() * 0.22f, body.right, body.bottom - body.height() * 0.22f), fields, tf, progress, 0xFF006A4E.toInt())
        drawActionFooterBtn(canvas, body, if (lower.contains("ডাউনলোড") || lower.contains("pdf")) "⬇ E-DL ডাউনলোড" else "সাবমিট করুন • Submit", 0xFF006A4E.toInt(), tf, t)
    }

    private fun drawEpassportBody(canvas: Canvas, body: RectF, text: String, tf: Typeface, progress: Float, t: Float) {
        // 5-Step progress tracker dots
        val stepY = body.top + body.height() * 0.14f
        val activeStep = ((progress * 5f).toInt() + 1).coerceIn(1, 5)
        for (i in 0..4) {
            val sx = body.left + 16f + i * ((body.width() - 32f) / 4f)
            if (i < 4) {
                stroke.color = if (i < activeStep - 1) 0xFF10B981.toInt() else 0xFFCBD5E1.toInt()
                stroke.strokeWidth = 3f
                canvas.drawLine(sx, stepY, sx + ((body.width() - 32f) / 4f), stepY, stroke)
            }
            paint.color = if (i < activeStep) 0xFF14532D.toInt() else 0xFFCBD5E1.toInt()
            canvas.drawCircle(sx, stepY, 8f, paint)
            paint.color = Color.WHITE; paint.textAlign = Paint.Align.CENTER; paint.textSize = 9f; paint.isFakeBoldText = true
            canvas.drawText("${i + 1}", sx, stepY + 3.2f, paint)
        }

        // 48-Page vs 64-Page / 5Y vs 10Y selection cards
        val rowTop = body.top + body.height() * 0.30f
        val cardH = body.height() * 0.42f
        val halfW = (body.width() - 8f) * 0.5f
        val leftCard = RectF(body.left, rowTop, body.left + halfW, rowTop + cardH)
        val rightCard = RectF(leftCard.right + 8f, rowTop, body.right, rowTop + cardH)
        drawSelectionCard(canvas, leftCard, "৪৮ পৃষ্ঠা", "৫/১০ বছর • Regular", text.contains("48") || text.contains("৪৮") || !text.contains("৬৪"), 0xFF14532D.toInt(), tf)
        drawSelectionCard(canvas, rightCard, "৬৪ পৃষ্ঠা", "Express / Super", text.contains("64") || text.contains("৬৪") || text.lowercase().contains("express"), 0xFF0284C7.toInt(), tf)

        val lower = text.lowercase()
        val footerLabel = if (lower.contains("পুলিশ") || lower.contains("police")) "পুলিশ ভেরিফিকেশন চলমান ✔" else "আবেদন জমা দিন • Submit"
        drawActionFooterBtn(canvas, body, footerLabel, 0xFF14532D.toInt(), tf, t)
    }

    private fun drawNidBody(canvas: Canvas, body: RectF, text: String, tf: Typeface, progress: Float, t: Float) {
        // Smart NID Card mini mockup on left + face verification scan on right
        val nidW = body.width() * 0.56f
        val nidH = (body.height() * 0.58f).coerceAtLeast(38f)
        val nidRect = RectF(body.left, body.top + body.height() * 0.14f, body.left + nidW, body.top + body.height() * 0.14f + nidH)
        paint.shader = LinearGradient(nidRect.left, nidRect.top, nidRect.right, nidRect.bottom, intArrayOf(0xFFE0F2FE.toInt(), 0xFFBAE6FD.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(nidRect, 8f, 8f, paint)
        paint.shader = null
        stroke.color = 0xFF1E3A8A.toInt(); stroke.strokeWidth = 2f
        canvas.drawRoundRect(nidRect, 8f, 8f, stroke)
        // Gold Smart Chip
        paint.color = 0xFFFACC15.toInt()
        canvas.drawRoundRect(RectF(nidRect.left + 8f, nidRect.top + nidH * 0.34f, nidRect.left + 22f, nidRect.top + nidH * 0.60f), 3f, 3f, paint)
        paint.color = 0xFF0F172A.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.LEFT
        paint.textSize = (nidH * 0.17f).coerceIn(7f, 11f)
        canvas.drawText("SMART NID CARD", nidRect.left + 8f, nidRect.top + nidH * 0.22f, paint)
        paint.color = 0xFF1E3A8A.toInt(); paint.textSize = (nidH * 0.16f).coerceIn(7f, 10f)
        canvas.drawText("ID: 552 841 9021", nidRect.left + 28f, nidRect.top + nidH * 0.54f, paint)
        paint.color = 0xFF059669.toInt()
        canvas.drawText(if (text.contains("সংশোধন")) "সংশোধন যাচাই ✔" else "ভোটার যাচাইকৃত ✔", nidRect.left + 8f, nidRect.bottom - 8f, paint)

        // Face verification scanner box on right
        val scanRect = RectF(nidRect.right + 8f, nidRect.top, body.right, nidRect.bottom)
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(scanRect, 8f, 8f, paint)
        paint.color = 0xFF38BDF8.toInt()
        canvas.drawCircle(scanRect.centerX(), scanRect.centerY() - 4f, scanRect.width() * 0.22f, paint)
        val scanY = scanRect.top + 8f + ((abs(sin(t * 2.6f))) * (scanRect.height() - 16f))
        stroke.color = 0xFF22C55E.toInt(); stroke.strokeWidth = 2.5f
        canvas.drawLine(scanRect.left + 6f, scanY, scanRect.right - 6f, scanY, stroke)

        drawActionFooterBtn(canvas, body, "Face Verify • ${((progress * 100).toInt()).coerceIn(18, 100)}%", 0xFF1E3A8A.toInt(), tf, t)
    }

    private fun drawBdrisBody(canvas: Canvas, body: RectF, text: String, tf: Typeface, progress: Float, t: Float) {
        val isDeath = text.contains("মৃত্যু") || text.lowercase().contains("death")
        drawFormChipHeader(canvas, body, if (isDeath) "মৃত্যু সনদ যাচাই (Death)" else "১৭-ডিজিট জন্ম নিবন্ধন যাচাই", 0xFF0F766E.toInt(), tf)
        val fields = listOf(
            "১৭ ডিজিট নম্বর" to "20012690412345678",
            "জন্ম তারিখ" to "01-01-2001",
            "যাচাই স্ট্যাটাস" to "সঠিক ও বৈধ ✔"
        )
        drawAutoTypingFields(canvas, RectF(body.left, body.top + body.height() * 0.22f, body.right, body.bottom - body.height() * 0.22f), fields, tf, progress, 0xFF0F766E.toInt())
        drawActionFooterBtn(canvas, body, if (isDeath) "মৃত্যু সনদ ডাউনলোড" else "জন্ম সনদ যাচাই করুন", 0xFF0F766E.toInt(), tf, t)
    }

    private fun drawErrorOrSolutionOverlay(canvas: Canvas, body: RectF, text: String, tf: Typeface, progress: Float, t: Float) {
        val showSolution = progress >= 0.56f
        val boxH = body.height() * 0.44f
        val box = RectF(body.left + 4f, body.centerY() - boxH * 0.5f, body.right - 4f, body.centerY() + boxH * 0.5f)
        val bg = if (showSolution) 0xF2064E3B.toInt() else 0xF27F1D1D.toInt()
        val border = if (showSolution) 0xFF34D399.toInt() else 0xFFFCA5A5.toInt()
        val pulse = 1f + 0.03f * sin(t * 9f)
        canvas.save()
        canvas.scale(pulse, pulse, box.centerX(), box.centerY())
        paint.color = bg
        canvas.drawRoundRect(box, 10f, 10f, paint)
        stroke.color = border; stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(box, 10f, 10f, stroke)

        val lower = text.lowercase()
        val msg = if (showSolution) {
            "✅ সমাধান: সঠিক সাইজ আপলোড / পুনরায় যাচাই করুন"
        } else when {
            lower.contains("mismatch") || lower.contains("মিসম্যাচ") -> "⚠ NID Mismatch! তথ্য মিলছে না"
            lower.contains("pending") || lower.contains("পেন্ডিং") -> "⚠ Payment Pending! অপেক্ষা করুন"
            lower.contains("ছবি") || lower.contains("সাইজ") || lower.contains("signature") -> "⚠ Photo/Sign Size Error!"
            else -> "⚠ Server Busy! কিছুক্ষণ পর চেষ্টা করুন"
        }
        paint.color = Color.WHITE; paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (box.height() * 0.28f).coerceIn(8.5f, 14f)
        canvas.drawText(
            TextUtils.ellipsize(msg, TextPaint(paint), box.width() - 16f, TextUtils.TruncateAt.END).toString(),
            box.centerX(), box.centerY() + paint.textSize * 0.34f, paint
        )
        canvas.restore()
    }

    private fun drawFormChipHeader(canvas: Canvas, body: RectF, text: String, bgHex: Int, tf: Typeface) {
        val h = (body.height() * 0.18f).coerceIn(16f, 24f)
        paint.color = Color.argb(28, Color.red(bgHex), Color.green(bgHex), Color.blue(bgHex))
        canvas.drawRoundRect(RectF(body.left, body.top, body.right, body.top + h), 6f, 6f, paint)
        paint.color = bgHex; paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.LEFT
        paint.textSize = (h * 0.62f).coerceIn(8f, 12f)
        canvas.drawText(text, body.left + 8f, body.top + h * 0.5f + paint.textSize * 0.34f, paint)
    }

    private fun drawAutoTypingFields(canvas: Canvas, area: RectF, fields: List<Pair<String, String>>, tf: Typeface, progress: Float, accentHex: Int) {
        val rowH = area.height() / fields.size
        fields.forEachIndexed { idx, (label, value) ->
            val top = area.top + idx * rowH + 2f
            val rowRect = RectF(area.left, top, area.right, top + rowH - 4f)
            paint.color = Color.WHITE
            canvas.drawRoundRect(rowRect, 6f, 6f, paint)
            val rowP = ((progress - idx * 0.18f) / 0.26f).coerceIn(0f, 1f)
            stroke.color = if (rowP >= 0.99f) 0xFF10B981.toInt() else 0xFFCBD5E1.toInt()
            stroke.strokeWidth = 1.6f
            canvas.drawRoundRect(rowRect, 6f, 6f, stroke)

            paint.color = 0xFF475569.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.LEFT
            paint.textSize = (rowRect.height() * 0.44f).coerceIn(7.5f, 11f)
            canvas.drawText(label, rowRect.left + 7f, rowRect.centerY() + paint.textSize * 0.34f, paint)

            val showChars = (value.length * rowP).toInt().coerceAtLeast(0)
            val typed = value.take(showChars)
            paint.color = accentHex; paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(typed, rowRect.right - 8f, rowRect.centerY() + paint.textSize * 0.34f, paint)
        }
    }

    private fun drawSelectionCard(canvas: Canvas, r: RectF, title: String, sub: String, selected: Boolean, accentHex: Int, tf: Typeface) {
        paint.color = if (selected) Color.argb(32, Color.red(accentHex), Color.green(accentHex), Color.blue(accentHex)) else Color.WHITE
        canvas.drawRoundRect(r, 8f, 8f, paint)
        stroke.color = if (selected) accentHex else 0xFFCBD5E1.toInt()
        stroke.strokeWidth = if (selected) 2.4f else 1.4f
        canvas.drawRoundRect(r, 8f, 8f, stroke)
        paint.color = 0xFF0F172A.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (r.height() * 0.28f).coerceIn(8.5f, 13f)
        canvas.drawText(title, r.centerX(), r.centerY() - 2f, paint)
        paint.color = accentHex; paint.textSize = (r.height() * 0.20f).coerceIn(7f, 10f)
        canvas.drawText(sub, r.centerX(), r.centerY() + r.height() * 0.26f, paint)
        if (selected) {
            paint.color = 0xFF10B981.toInt(); paint.textSize = 11f
            canvas.drawText("✔", r.right - 10f, r.top + 12f, paint)
        }
    }

    private fun drawActionFooterBtn(canvas: Canvas, body: RectF, label: String, bgHex: Int, tf: Typeface, t: Float) {
        val btnH = (body.height() * 0.19f).coerceIn(18f, 26f)
        val btnRect = RectF(body.left + body.width() * 0.10f, body.bottom - btnH, body.right - body.width() * 0.10f, body.bottom)
        val pulse = 1f + 0.025f * sin(t * 6f)
        canvas.save()
        canvas.scale(pulse, pulse, btnRect.centerX(), btnRect.centerY())
        paint.color = bgHex
        canvas.drawRoundRect(btnRect, btnH * 0.5f, btnH * 0.5f, paint)
        paint.color = Color.WHITE; paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (btnH * 0.52f).coerceIn(8f, 12f)
        canvas.drawText(label, btnRect.centerX(), btnRect.centerY() + paint.textSize * 0.34f, paint)
        canvas.restore()
    }
}
