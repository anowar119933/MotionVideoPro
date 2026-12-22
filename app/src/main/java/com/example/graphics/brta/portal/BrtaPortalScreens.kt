package com.example.graphics.brta.portal

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.graphics.brta.BrtaAssetId
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Folder: brta_portal/
 * Renders all BRTA Service Portal (bsp.brta.gov.bd) website UI screens,
 * multi-step application forms, payment gateway popup, learner/e-DL preview card,
 * and the 5 official BRTA branding icons on Canvas.
 */
object BrtaPortalScreens {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val rect = RectF()
    private val path = Path()

    // ==================== FULL HERO PORTAL UI SCREENS ====================

    fun drawHeroScreen(
        canvas: Canvas,
        area: RectF,
        id: BrtaAssetId,
        tf: Typeface,
        progress: Float,
        t: Float
    ): Boolean {
        return when (id) {
            BrtaAssetId.PORTAL_HOME_LOGIN -> { drawHomeLoginPage(canvas, area, tf, progress, t); true }
            BrtaAssetId.PORTAL_DASHBOARD -> { drawDashboard(canvas, area, tf, t); true }
            BrtaAssetId.PORTAL_FORM_STEP1_PERSONAL -> { drawFormStep1(canvas, area, tf, progress); true }
            BrtaAssetId.PORTAL_FORM_STEP2_VEHICLE -> { drawFormStep2(canvas, area, tf, t); true }
            BrtaAssetId.PORTAL_FORM_STEP3_UPLOADS -> { drawFormStep3Uploads(canvas, area, tf, progress); true }
            BrtaAssetId.PORTAL_PAYMENT_GATEWAY -> { drawPaymentGateway(canvas, area, tf, t); true }
            BrtaAssetId.PORTAL_LEARNER_E_LICENSE -> { drawLearnerCardPreview(canvas, area, tf, t); true }
            BrtaAssetId.PORTAL_SMART_DL_CARD -> { drawSmartDlCardHero(canvas, area, tf, t); true }
            BrtaAssetId.PORTAL_BIOMETRIC_ATTENDANCE -> { drawBiometricHero(canvas, area, tf, t); true }
            else -> false
        }
    }

    private fun drawBrowserFrame(canvas: Canvas, area: RectF, tf: Typeface, showButtons: Boolean = true): RectF {
        val cr = (area.height() * 0.08f).coerceIn(10f, 18f)
        // Shadow
        p.color = 0x55000000
        rect.set(area.left + 3f, area.top + 5f, area.right + 3f, area.bottom + 6f)
        canvas.drawRoundRect(rect, cr, cr, p)
        // White page body
        p.color = 0xFFF8FAFC.toInt()
        canvas.drawRoundRect(area, cr, cr, p)
        // Top URL bar
        val urlH = (area.height() * 0.12f).coerceIn(18f, 26f)
        p.color = 0xFF0F172A.toInt()
        rect.set(area.left, area.top, area.right, area.top + urlH)
        canvas.drawRoundRect(rect, cr, cr, p)
        canvas.drawRect(area.left, area.top + cr * 0.6f, area.right, area.top + urlH, p)
        // Window dots
        val dotY = area.top + urlH * 0.5f
        val dotR = (urlH * 0.16f).coerceIn(2.5f, 4.5f)
        p.color = 0xFFEF4444.toInt(); canvas.drawCircle(area.left + 12f, dotY, dotR, p)
        p.color = 0xFFFACC15.toInt(); canvas.drawCircle(area.left + 23f, dotY, dotR, p)
        p.color = 0xFF22C55E.toInt(); canvas.drawCircle(area.left + 34f, dotY, dotR, p)
        // URL pill
        p.color = 0xFF1E293B.toInt()
        rect.set(area.left + 46f, area.top + urlH * 0.18f, area.right - 12f, area.top + urlH * 0.82f)
        canvas.drawRoundRect(rect, urlH * 0.3f, urlH * 0.3f, p)
        p.color = 0xFF86EFAC.toInt()
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = (urlH * 0.44f).coerceIn(8f, 12f)
        canvas.drawText("https://bsp.brta.gov.bd", rect.centerX(), rect.centerY() + p.textSize * 0.34f, p)

        // Official Green BRTA Portal Header Bar
        val headTop = area.top + urlH
        val headH = (area.height() * 0.16f).coerceIn(22f, 34f)
        p.shader = LinearGradient(area.left, headTop, area.right, headTop + headH, 0xFF006A4E.toInt(), 0xFF064E3B.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(area.left, headTop, area.right, headTop + headH, p)
        p.shader = null
        // Govt BD Seal + BRTA Logo on Left
        drawGovtSeal(canvas, area.left + headH * 0.65f, headTop + headH * 0.5f, headH * 0.34f)
        drawBrtaLogo(canvas, area.left + headH * 1.48f, headTop + headH * 0.5f, headH * 0.34f)
        p.color = Color.WHITE
        p.typeface = tf
        p.isFakeBoldText = true
        p.textAlign = Paint.Align.LEFT
        p.textSize = (headH * 0.42f).coerceIn(8f, 13f)
        canvas.drawText("BRTA সার্ভিস পোর্টাল", area.left + headH * 2.0f, headTop + headH * 0.64f, p)

        if (showButtons) {
            val bw = (area.width() * 0.15f).coerceIn(38f, 62f)
            val bh = headH * 0.62f
            val by = headTop + (headH - bh) * 0.5f
            // Register button
            p.color = 0xFFF42A41.toInt()
            rect.set(area.right - bw - 8f, by, area.right - 8f, by + bh)
            canvas.drawRoundRect(rect, bh * 0.35f, bh * 0.35f, p)
            p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER; p.textSize = (bh * 0.52f).coerceIn(7f, 10f)
            canvas.drawText("নিবন্ধন", rect.centerX(), rect.centerY() + p.textSize * 0.35f, p)
            // Login button
            p.color = 0xFF10B981.toInt()
            rect.set(area.right - bw * 2f - 14f, by, area.right - bw - 14f, by + bh)
            canvas.drawRoundRect(rect, bh * 0.35f, bh * 0.35f, p)
            p.color = Color.WHITE
            canvas.drawText("লগইন", rect.centerX(), rect.centerY() + p.textSize * 0.35f, p)
        }
        p.isFakeBoldText = false
        // Crisp border
        s.color = 0xFF006A4E.toInt(); s.strokeWidth = 2.5f
        canvas.drawRoundRect(area, cr, cr, s)
        return RectF(area.left + 8f, headTop + headH + 6f, area.right - 8f, area.bottom - 6f)
    }

    private fun drawHomeLoginPage(canvas: Canvas, area: RectF, tf: Typeface, progress: Float, t: Float) {
        val body = drawBrowserFrame(canvas, area, tf, showButtons = true)
        p.color = Color.WHITE
        canvas.drawRoundRect(body, 10f, 10f, p)
        s.color = 0xFFCBD5E1.toInt(); s.strokeWidth = 1.6f
        canvas.drawRoundRect(body, 10f, 10f, s)

        p.color = 0xFF065F46.toInt()
        p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.LEFT
        p.textSize = (body.height() * 0.115f).coerceIn(9f, 14f)
        canvas.drawText("নিবন্ধন ফর্ম (Registration)", body.left + 10f, body.top + p.textSize + 5f, p)

        val fieldTop = body.top + body.height() * 0.22f
        val fh = (body.height() * 0.17f).coerceIn(14f, 24f)
        val gap = (body.height() * 0.045f).coerceIn(4f, 8f)
        val labels = listOf(
            "জন্ম তারিখ (DOB): 15-08-1998",
            "জাতীয় পরিচয়পত্র (NID): 199826XXXX",
            "মোবাইল নম্বর: 017XX-XXXXXX"
        )
        labels.forEachIndexed { idx, txt ->
            val fy = fieldTop + idx * (fh + gap)
            p.color = 0xFFF1F5F9.toInt()
            rect.set(body.left + 10f, fy, body.right - 10f, fy + fh)
            canvas.drawRoundRect(rect, 6f, 6f, p)
            s.color = if (idx == (t * 0.8f).toInt() % 3) 0xFF006A4E.toInt() else 0xFF94A3B8.toInt()
            s.strokeWidth = 1.4f
            canvas.drawRoundRect(rect, 6f, 6f, s)
            p.color = 0xFF1E293B.toInt(); p.textAlign = Paint.Align.LEFT; p.isFakeBoldText = false
            p.textSize = (fh * 0.50f).coerceIn(7f, 11f)
            canvas.drawText(txt, rect.left + 8f, rect.centerY() + p.textSize * 0.34f, p)
        }
        // Search Button
        val btnH = (body.height() * 0.16f).coerceIn(14f, 22f)
        val pulse = 0.96f + 0.04f * sin(t * 6f)
        val btnRect = RectF(body.centerX() - body.width() * 0.26f, body.bottom - btnH - 6f, body.centerX() + body.width() * 0.26f, body.bottom - 6f)
        canvas.save()
        canvas.scale(pulse, pulse, btnRect.centerX(), btnRect.centerY())
        p.color = 0xFF006A4E.toInt()
        canvas.drawRoundRect(btnRect, btnH * 0.4f, btnH * 0.4f, p)
        p.color = Color.WHITE; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (btnH * 0.54f).coerceIn(8f, 11f)
        canvas.drawText("অনুসন্ধান (Search)", btnRect.centerX(), btnRect.centerY() + p.textSize * 0.34f, p)
        canvas.restore()
        p.isFakeBoldText = false
    }

    private fun drawDashboard(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        val body = drawBrowserFrame(canvas, area, tf, showButtons = false)
        val sideW = body.width() * 0.40f
        val sideRect = RectF(body.left, body.top, body.left + sideW, body.bottom)
        p.color = 0xFF064E3B.toInt()
        canvas.drawRoundRect(sideRect, 8f, 8f, p)

        val menuItems = listOf(
            "ড্রাইভিং লাইসেন্স",
            "শিক্ষানবিশ আবেদন",
            "স্মার্ট কার্ড আবেদন",
            "পেমেন্ট স্ট্যাটাস"
        )
        val activeIdx = (t * 0.7f).toInt() % menuItems.size
        val itemH = (sideRect.height() - 16f) / menuItems.size
        menuItems.forEachIndexed { idx, label ->
            val ir = RectF(sideRect.left + 5f, sideRect.top + 6f + idx * itemH, sideRect.right - 5f, sideRect.top + 6f + (idx + 1) * itemH - 3f)
            if (idx == activeIdx) {
                p.color = 0xFF10B981.toInt()
                canvas.drawRoundRect(ir, 5f, 5f, p)
            }
            p.color = Color.WHITE; p.typeface = tf; p.isFakeBoldText = (idx == activeIdx); p.textAlign = Paint.Align.LEFT
            p.textSize = (ir.height() * 0.42f).coerceIn(7f, 10.5f)
            canvas.drawText(label, ir.left + 6f, ir.centerY() + p.textSize * 0.34f, p)
        }
        // Right Main Panel
        val main = RectF(sideRect.right + 6f, body.top, body.right, body.bottom)
        p.color = Color.WHITE; canvas.drawRoundRect(main, 8f, 8f, p)
        s.color = 0xFFCBD5E1.toInt(); s.strokeWidth = 1.4f; canvas.drawRoundRect(main, 8f, 8f, s)
        p.color = 0xFF065F46.toInt(); p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (main.height() * 0.11f).coerceIn(8f, 13f)
        canvas.drawText(menuItems[activeIdx], main.centerX(), main.top + p.textSize + 8f, p)

        // Status tiles inside dashboard
        val tileW = (main.width() - 20f) * 0.5f
        val tileH = main.height() * 0.36f
        val tiles = listOf(Pair("আবেদন", 0xFF0284C7.toInt()), Pair("পেমেন্ট ✓", 0xFF059669.toInt()))
        tiles.forEachIndexed { idx, (lbl, col) ->
            val tr = RectF(main.left + 7f + idx * (tileW + 6f), main.centerY() - tileH * 0.35f, main.left + 7f + idx * (tileW + 6f) + tileW, main.centerY() + tileH * 0.65f)
            p.color = col; canvas.drawRoundRect(tr, 8f, 8f, p)
            p.color = Color.WHITE; p.textSize = (tr.height() * 0.28f).coerceIn(7f, 11f)
            canvas.drawText(lbl, tr.centerX(), tr.centerY() + p.textSize * 0.35f, p)
        }
        p.isFakeBoldText = false
    }

    private fun drawFormStep1(canvas: Canvas, area: RectF, tf: Typeface, progress: Float) {
        val body = drawBrowserFrame(canvas, area, tf, showButtons = false)
        drawStepHeader(canvas, body, tf, activeStep = 1, title = "ধাপ ১: ব্যক্তিগত তথ্য")
        val fields = listOf("নাম: মোঃ আনোয়ার হোসেন", "পিতা-মাতা: মোঃ রহমান / আমেনা", "রক্তের গ্রুপ: B+ (Blood Group)", "ঠিকানা: স্থায়ী ও বর্তমান ঠিকানা")
        val top = body.top + body.height() * 0.24f
        val fh = (body.height() * 0.15f).coerceIn(12f, 22f)
        fields.forEachIndexed { idx, txt ->
            val fy = top + idx * (fh + 5f)
            if (fy + fh <= body.bottom - 2f) {
                p.color = 0xFFFFFFFF.toInt()
                rect.set(body.left + 6f, fy, body.right - 6f, fy + fh)
                canvas.drawRoundRect(rect, 5f, 5f, p)
                s.color = 0xFF10B981.toInt(); s.strokeWidth = 1.4f
                canvas.drawRoundRect(rect, 5f, 5f, s)
                p.color = 0xFF0F172A.toInt(); p.typeface = tf; p.textAlign = Paint.Align.LEFT
                p.textSize = (fh * 0.50f).coerceIn(7f, 10.5f)
                canvas.drawText(txt, rect.left + 8f, rect.centerY() + p.textSize * 0.34f, p)
            }
        }
    }

    private fun drawFormStep2(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        val body = drawBrowserFrame(canvas, area, tf, showButtons = false)
        drawStepHeader(canvas, body, tf, activeStep = 2, title = "ধাপ ২: যানবাহনের শ্রেণি নির্বাচন")
        val top = body.top + body.height() * 0.28f
        val cardH = (body.height() * 0.28f).coerceIn(24f, 44f)
        val classes = listOf("মোটরসাইকেল (Motorcycle)", "হালকা মোটরযান (Light Motor Vehicle)")
        classes.forEachIndexed { idx, label ->
            val cy = top + idx * (cardH + 8f)
            rect.set(body.left + 10f, cy, body.right - 10f, cy + cardH)
            p.color = if (idx == 0 || sin(t * 2f) > 0f) 0xFFECFDF5.toInt() else Color.WHITE
            canvas.drawRoundRect(rect, 8f, 8f, p)
            s.color = 0xFF059669.toInt(); s.strokeWidth = 2f
            canvas.drawRoundRect(rect, 8f, 8f, s)
            // Checkbox tick
            val cb = RectF(rect.left + 10f, rect.centerY() - 8f, rect.left + 26f, rect.centerY() + 8f)
            p.color = 0xFF059669.toInt(); canvas.drawRoundRect(cb, 4f, 4f, p)
            s.color = Color.WHITE; s.strokeWidth = 2.4f
            canvas.drawLine(cb.left + 3f, cb.centerY(), cb.centerX() - 1f, cb.bottom - 4f, s)
            canvas.drawLine(cb.centerX() - 1f, cb.bottom - 4f, cb.right - 3f, cb.top + 4f, s)
            p.color = 0xFF0F172A.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.LEFT
            p.textSize = (cardH * 0.34f).coerceIn(8f, 12f)
            canvas.drawText(label, cb.right + 10f, rect.centerY() + p.textSize * 0.34f, p)
        }
        p.isFakeBoldText = false
    }

    private fun drawFormStep3Uploads(canvas: Canvas, area: RectF, tf: Typeface, progress: Float) {
        val body = drawBrowserFrame(canvas, area, tf, showButtons = false)
        drawStepHeader(canvas, body, tf, activeStep = 3, title = "ধাপ ৩: ডকুমেন্ট আপলোড (৫টি স্লট)")
        val slots = listOf("ছবি", "এনআইডি", "শিক্ষা সনদ", "মেডিকেল", "ইউটিলিটি বিল")
        val top = body.top + body.height() * 0.25f
        val rowH = ((body.bottom - top - 6f) / slots.size).coerceAtLeast(12f)
        slots.forEachIndexed { idx, name ->
            val ry = top + idx * rowH
            rect.set(body.left + 8f, ry + 1f, body.right - 8f, ry + rowH - 2f)
            p.color = Color.WHITE; canvas.drawRoundRect(rect, 4f, 4f, p)
            s.color = 0xFFCBD5E1.toInt(); s.strokeWidth = 1.2f; canvas.drawRoundRect(rect, 4f, 4f, s)
            p.color = 0xFF0F172A.toInt(); p.typeface = tf; p.textAlign = Paint.Align.LEFT
            p.textSize = (rowH * 0.48f).coerceIn(6.5f, 10f)
            canvas.drawText("✓ $name", rect.left + 8f, rect.centerY() + p.textSize * 0.35f, p)
            // Choose File button
            val bw = (rect.width() * 0.30f).coerceIn(50f, 84f)
            val br = RectF(rect.right - bw - 4f, rect.top + 2f, rect.right - 4f, rect.bottom - 2f)
            p.color = 0xFF0284C7.toInt(); canvas.drawRoundRect(br, 4f, 4f, p)
            p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER; p.textSize = (br.height() * 0.50f).coerceIn(6f, 8.5f)
            canvas.drawText("Choose File", br.centerX(), br.centerY() + p.textSize * 0.35f, p)
        }
    }

    private fun drawStepHeader(canvas: Canvas, body: RectF, tf: Typeface, activeStep: Int, title: String) {
        val h = (body.height() * 0.20f).coerceIn(18f, 28f)
        p.color = 0xFF0F172A.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.LEFT
        p.textSize = (h * 0.50f).coerceIn(8f, 12f)
        canvas.drawText(title, body.left + 8f, body.top + h * 0.65f, p)
        // Step pills 1-2-3
        for (i in 1..3) {
            val cx = body.right - (4 - i) * (h * 0.95f)
            val cy = body.top + h * 0.48f
            p.color = if (i <= activeStep) 0xFF059669.toInt() else 0xFFCBD5E1.toInt()
            canvas.drawCircle(cx, cy, h * 0.34f, p)
            p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER; p.textSize = h * 0.38f
            canvas.drawText("$i", cx, cy + p.textSize * 0.34f, p)
        }
        p.isFakeBoldText = false
    }

    private fun drawPaymentGateway(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        val body = drawBrowserFrame(canvas, area, tf, showButtons = false)
        // Gateway title
        p.color = 0xFF0F172A.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (body.height() * 0.12f).coerceIn(9f, 14f)
        canvas.drawText("অনলাইন পেমেন্ট গেটওয়ে (Payment)", body.centerX(), body.top + p.textSize + 2f, p)
        // 4 Payment logo tiles
        val methods = listOf(
            Triple("bKash", 0xFFE2136E.toInt(), Color.WHITE),
            Triple("Nagad", 0xFFF6921E.toInt(), Color.WHITE),
            Triple("Rocket", 0xFF8C3494.toInt(), Color.WHITE),
            Triple("VISA/MC", 0xFF1E3A8A.toInt(), 0xFFFACC15.toInt())
        )
        val mw = (body.width() - 28f) / 4f
        val mh = (body.height() * 0.28f).coerceIn(22f, 38f)
        val my = body.top + body.height() * 0.22f
        methods.forEachIndexed { i, (name, bg, fg) ->
            val r = RectF(body.left + 8f + i * (mw + 4f), my, body.left + 8f + i * (mw + 4f) + mw, my + mh)
            p.color = bg; canvas.drawRoundRect(r, 8f, 8f, p)
            p.color = fg; p.textSize = (mh * 0.32f).coerceIn(7f, 11f)
            canvas.drawText(name, r.centerX(), r.centerY() + p.textSize * 0.35f, p)
        }
        // Fee confirmation popup cards (518 & 748 Tk)
        val popTop = my + mh + 10f
        val popH = (body.bottom - popTop - 4f).coerceAtLeast(24f)
        val pw = (body.width() - 24f) * 0.5f
        val popPulse = 1f + 0.03f * sin(t * 5f)
        listOf(Pair("৳৫১৮ • ১ শ্রেণি", 0xFF059669.toInt()), Pair("৳৭৪৮ • ২ শ্রেণি", 0xFF0284C7.toInt())).forEachIndexed { idx, (label, col) ->
            val pr = RectF(body.left + 8f + idx * (pw + 8f), popTop, body.left + 8f + idx * (pw + 8f) + pw, popTop + popH)
            canvas.save()
            canvas.scale(if (idx == 0) popPulse else 1f, if (idx == 0) popPulse else 1f, pr.centerX(), pr.centerY())
            p.color = col; canvas.drawRoundRect(pr, 10f, 10f, p)
            p.color = Color.WHITE; p.textSize = (popH * 0.32f).coerceIn(8f, 13f)
            canvas.drawText(label, pr.centerX(), pr.centerY() - 2f, p)
            p.textSize = (popH * 0.22f).coerceIn(6.5f, 9.5f)
            canvas.drawText("✓ পেমেন্ট নিশ্চিত", pr.centerX(), pr.centerY() + popH * 0.28f, p)
            canvas.restore()
        }
        p.isFakeBoldText = false
    }

    private fun drawLearnerCardPreview(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        val cr = (area.height() * 0.08f).coerceIn(10f, 18f)
        p.color = Color.WHITE; canvas.drawRoundRect(area, cr, cr, p)
        // Red LEARNER DRIVING LICENSE banner
        val banH = (area.height() * 0.22f).coerceIn(22f, 34f)
        p.color = 0xFFDC2626.toInt()
        rect.set(area.left, area.top, area.right, area.top + banH)
        canvas.drawRoundRect(rect, cr, cr, p)
        canvas.drawRect(area.left, area.top + cr * 0.6f, area.right, area.top + banH, p)
        p.color = Color.WHITE; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER; p.textSize = (banH * 0.48f).coerceIn(9f, 14f)
        canvas.drawText("LEARNER DRIVING LICENSE", area.centerX(), area.top + banH * 0.66f, p)

        // Photo placeholder on left
        val phW = area.width() * 0.22f
        val phH = area.height() * 0.46f
        val phR = RectF(area.left + 12f, area.top + banH + 10f, area.left + 12f + phW, area.top + banH + 10f + phH)
        p.color = 0xFFCBD5E1.toInt(); canvas.drawRoundRect(phR, 8f, 8f, p)
        p.color = 0xFF64748B.toInt(); canvas.drawCircle(phR.centerX(), phR.top + phH * 0.34f, phW * 0.22f, p)
        canvas.drawArc(RectF(phR.left + 6f, phR.centerY() + 4f, phR.right - 6f, phR.bottom + 14f), 180f, 180f, true, p)

        // QR Code on right
        val qrSize = (area.height() * 0.40f).coerceIn(36f, 68f)
        val qrR = RectF(area.right - qrSize - 12f, area.top + banH + 10f, area.right - 12f, area.top + banH + 10f + qrSize)
        p.color = 0xFF0F172A.toInt(); canvas.drawRect(qrR, p)
        p.color = Color.WHITE
        val cell = qrSize / 5f
        for (ix in 0..4) for (iy in 0..4) {
            if ((ix + iy * 3) % 2 == 0) canvas.drawRect(qrR.left + ix * cell + 2f, qrR.top + iy * cell + 2f, qrR.left + (ix + 1) * cell - 2f, qrR.top + (iy + 1) * cell - 2f, p)
        }

        // Info lines in middle
        p.color = 0xFF0F172A.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.LEFT
        p.textSize = (area.height() * 0.085f).coerceIn(8f, 12f)
        val infoX = phR.right + 10f
        canvas.drawText("পরীক্ষার তারিখ: ১৫/০১/২০২৭", infoX, phR.top + p.textSize + 4f, p)
        canvas.drawText("কেন্দ্র: BRTA মিরপুর সার্কেল", infoX, phR.top + p.textSize * 2.5f + 6f, p)
        p.color = 0xFF059669.toInt()
        canvas.drawText("শ্রেণি: মোটরসাইকেল + হালকা", infoX, phR.top + p.textSize * 4.0f + 8f, p)

        // Print / Download PDF Button
        val btnH = (area.height() * 0.16f).coerceIn(16f, 26f)
        val btnR = RectF(area.centerX() - area.width() * 0.28f, area.bottom - btnH - 8f, area.centerX() + area.width() * 0.28f, area.bottom - 8f)
        p.color = 0xFF006A4E.toInt(); canvas.drawRoundRect(btnR, btnH * 0.4f, btnH * 0.4f, p)
        p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER; p.textSize = (btnH * 0.48f).coerceIn(7.5f, 11f)
        canvas.drawText("Print / Download PDF", btnR.centerX(), btnR.centerY() + p.textSize * 0.34f, p)
        s.color = 0xFFDC2626.toInt(); s.strokeWidth = 2.5f; canvas.drawRoundRect(area, cr, cr, s)
        p.isFakeBoldText = false
    }

    private fun drawSmartDlCardHero(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        val cw = (area.width() * 0.86f).coerceIn(160f, 320f)
        val ch = (area.height() * 0.86f).coerceIn(96f, 178f)
        val card = RectF(area.centerX() - cw * 0.5f, area.centerY() - ch * 0.5f, area.centerX() + cw * 0.5f, area.centerY() + ch * 0.5f)
        val cr = ch * 0.10f
        p.shader = LinearGradient(card.left, card.top, card.right, card.bottom, 0xFFFFFFFF.toInt(), 0xFFD1FAE5.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(card, cr, cr, p)
        p.shader = null
        p.color = 0xFF006A4E.toInt()
        canvas.drawRect(card.left, card.top, card.right, card.top + ch * 0.22f, p)
        p.color = Color.WHITE; p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.LEFT
        p.textSize = ch * 0.11f
        canvas.drawText("BANGLADESH DRIVING LICENSE", card.left + 12f, card.top + ch * 0.15f, p)
        // Gold EMV Chip
        p.color = 0xFFFACC15.toInt()
        canvas.drawRoundRect(RectF(card.left + 14f, card.top + ch * 0.34f, card.left + 14f + cw * 0.16f, card.top + ch * 0.56f), 6f, 6f, p)
        // Hologram circle shimmer
        val holo = (160 + 80 * sin(t * 5f)).toInt()
        p.color = Color.argb(holo, 56, 189, 248)
        canvas.drawCircle(card.right - cw * 0.18f, card.centerY() + ch * 0.08f, ch * 0.16f, p)
        // Barcode lines bottom
        p.color = 0xFF0F172A.toInt()
        for (i in 0..14) {
            val bx = card.left + 14f + i * (cw * 0.036f)
            canvas.drawRect(bx, card.bottom - ch * 0.18f, bx + (if (i % 2 == 0) 3f else 1.5f), card.bottom - ch * 0.06f, p)
        }
        s.color = 0xFF006A4E.toInt(); s.strokeWidth = 2.5f; canvas.drawRoundRect(card, cr, cr, s)
        p.isFakeBoldText = false
    }

    private fun drawBiometricHero(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(area, 16f, 16f, p)
        s.color = 0xFF38BDF8.toInt(); s.strokeWidth = 2.5f; canvas.drawRoundRect(area, 16f, 16f, s)
        val cx1 = area.left + area.width() * 0.32f
        val cx2 = area.right - area.width() * 0.32f
        val cy = area.centerY() - 8f
        val r = (area.height() * 0.28f).coerceIn(22f, 48f)
        // Fingerprint scanner
        s.color = 0xFF34D399.toInt(); s.strokeWidth = 3f
        for (i in 1..4) canvas.drawCircle(cx1, cy, r * (i / 4f), s)
        val scanY = cy + sin(t * 5f) * r
        s.color = 0xFFFDE047.toInt(); s.strokeWidth = 3.5f
        canvas.drawLine(cx1 - r, scanY, cx1 + r, scanY, s)
        // Webcam icon
        p.color = 0xFF38BDF8.toInt(); canvas.drawCircle(cx2, cy, r * 0.72f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(cx2, cy, r * 0.42f, p)
        p.color = 0xFFF43F5E.toInt(); canvas.drawCircle(cx2 + r * 0.50f, cy - r * 0.50f, r * 0.14f, p)
        // Labels
        p.color = Color.WHITE; p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (area.height() * 0.10f).coerceIn(9f, 13f)
        canvas.drawText("ডিজিটাল হাজিরা ও বায়োমেট্রিক", area.centerX(), area.bottom - 12f, p)
        p.isFakeBoldText = false
    }

    // ==================== COMPACT BOXED BRANDING ICONS ====================

    fun drawBoxedGlyph(canvas: Canvas, id: BrtaAssetId, r: Float, t: Float, accent: Int): Boolean {
        when (id) {
            BrtaAssetId.PORTAL_BRTA_LOGO -> drawBrtaLogo(canvas, 0f, 0f, r * 0.90f)
            BrtaAssetId.PORTAL_GOVT_SEAL -> drawGovtSeal(canvas, 0f, 0f, r * 0.90f)
            BrtaAssetId.PORTAL_SMART_DL_CARD -> drawMiniSmartDl(canvas, r)
            BrtaAssetId.PORTAL_LEARNER_L_SIGN -> drawLearnerLSticker(canvas, r)
            BrtaAssetId.PORTAL_BIOMETRIC_ATTENDANCE -> drawMiniBiometric(canvas, r, t)
            BrtaAssetId.PORTAL_HOME_LOGIN,
            BrtaAssetId.PORTAL_DASHBOARD,
            BrtaAssetId.PORTAL_FORM_STEP1_PERSONAL,
            BrtaAssetId.PORTAL_FORM_STEP2_VEHICLE,
            BrtaAssetId.PORTAL_FORM_STEP3_UPLOADS,
            BrtaAssetId.PORTAL_PAYMENT_GATEWAY,
            BrtaAssetId.PORTAL_LEARNER_E_LICENSE -> drawMiniPortalWindow(canvas, r, accent)
            else -> return false
        }
        return true
    }

    fun drawBrtaLogo(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        canvas.save()
        canvas.translate(cx, cy)
        p.color = 0xFF006A4E.toInt(); canvas.drawCircle(0f, 0f, r, p)
        p.color = 0xFFF42A41.toInt(); canvas.drawCircle(0f, 0f, r * 0.72f, p)
        s.color = Color.WHITE; s.strokeWidth = r * 0.14f
        canvas.drawCircle(0f, 0f, r * 0.86f, s)
        // Mini wheel/road symbol
        p.color = Color.WHITE; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER; p.textSize = r * 0.56f
        canvas.drawText("BRTA", 0f, p.textSize * 0.34f, p)
        canvas.restore()
    }

    fun drawGovtSeal(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        canvas.save()
        canvas.translate(cx, cy)
        p.color = 0xFF006A4E.toInt(); canvas.drawCircle(0f, 0f, r, p)
        s.color = 0xFFFACC15.toInt(); s.strokeWidth = r * 0.12f
        canvas.drawCircle(0f, 0f, r * 0.90f, s)
        p.color = 0xFFF42A41.toInt(); canvas.drawCircle(0f, 0f, r * 0.62f, p)
        // Stylized BD golden map silhouette + 4 stars
        p.color = 0xFFFACC15.toInt()
        path.reset()
        path.moveTo(-r * 0.14f, -r * 0.36f)
        path.lineTo(r * 0.22f, -r * 0.14f)
        path.lineTo(r * 0.10f, r * 0.36f)
        path.lineTo(-r * 0.20f, r * 0.18f)
        path.close()
        canvas.drawPath(path, p)
        for (i in 0..3) {
            val a = (-135 + i * 90) * PI / 180.0
            canvas.drawCircle((cos(a) * r * 0.74f).toFloat(), (sin(a) * r * 0.74f).toFloat(), r * 0.08f, p)
        }
        canvas.restore()
    }

    private fun drawLearnerLSticker(canvas: Canvas, r: Float) {
        p.color = Color.WHITE
        rect.set(-r * 0.78f, -r * 0.78f, r * 0.78f, r * 0.78f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        s.color = 0xFFDC2626.toInt(); s.strokeWidth = r * 0.10f
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, s)
        p.color = 0xFFDC2626.toInt()
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER; p.textSize = r * 1.28f
        canvas.drawText("L", 0f, p.textSize * 0.34f, p)
    }

    private fun drawMiniSmartDl(canvas: Canvas, r: Float) {
        p.color = Color.WHITE
        rect.set(-r * 0.88f, -r * 0.58f, r * 0.88f, r * 0.58f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        p.color = 0xFF006A4E.toInt()
        canvas.drawRect(-r * 0.88f, -r * 0.58f, r * 0.88f, -r * 0.22f, p)
        p.color = 0xFFFACC15.toInt()
        canvas.drawRoundRect(RectF(-r * 0.68f, -r * 0.08f, -r * 0.26f, r * 0.30f), r * 0.06f, r * 0.06f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawRect(r * 0.10f, -r * 0.06f, r * 0.72f, r * 0.08f, p)
        canvas.drawRect(r * 0.10f, r * 0.18f, r * 0.56f, r * 0.32f, p)
    }

    private fun drawMiniBiometric(canvas: Canvas, r: Float, t: Float) {
        s.color = 0xFF34D399.toInt(); s.strokeWidth = r * 0.10f
        for (i in 1..4) canvas.drawCircle(0f, 0f, r * (i * 0.20f), s)
        val scanY = sin(t * 6f) * r * 0.72f
        s.color = 0xFFFDE047.toInt(); s.strokeWidth = r * 0.12f
        canvas.drawLine(-r * 0.78f, scanY, r * 0.78f, scanY, s)
    }

    private fun drawMiniPortalWindow(canvas: Canvas, r: Float, accent: Int) {
        p.color = Color.WHITE
        rect.set(-r * 0.86f, -r * 0.66f, r * 0.86f, r * 0.66f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        p.color = 0xFF006A4E.toInt()
        canvas.drawRect(-r * 0.86f, -r * 0.66f, r * 0.86f, -r * 0.30f, p)
        p.color = accent
        canvas.drawRoundRect(RectF(-r * 0.64f, -r * 0.10f, r * 0.64f, r * 0.10f), r * 0.08f, r * 0.08f, p)
        canvas.drawRoundRect(RectF(-r * 0.64f, r * 0.22f, r * 0.24f, r * 0.42f), r * 0.08f, r * 0.08f, p)
    }
}
