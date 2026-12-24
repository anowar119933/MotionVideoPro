package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.PromoOfferType
import com.example.data.PromoProductType
import com.example.data.PromoShowcaseSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Commercial-Grade Product Promotion & Offer Showcase Renderer.
 * Renders a floating 3D-feel product pedestal, glowing spotlight halo, animated sparkles,
 * starburst offer badge (50% Off / BOGO / Free Delivery / COD / Flash Sale / Combo / Limited Stock),
 * strikethrough Old Price → glowing New Price, urgency bar, pulsing "অর্ডার করুন" CTA,
 * and an optional BIG excited presenter actor standing right beside the product!
 */
object ProductPromoRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0xFF141824.toInt()
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private val rect = RectF()

    fun drawPromoScene(
        canvas: Canvas,
        zone: RectF,
        spec: PromoShowcaseSpec,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        presenterRoleId: String = "youth",
        showPresenter: Boolean = true
    ) {
        canvas.save()
        canvas.clipRect(zone)

        val zw = zone.width()
        val zh = zone.height()
        val productCx = if (showPresenter && zw >= 260f) zone.left + zw * 0.62f else zone.centerX()
        val productCy = zone.top + zh * 0.44f
        val prodSize = (min(if (showPresenter) zw * 0.46f else zw * 0.62f, zh * 0.56f)).coerceIn(72f, 220f)

        // 1. Radiant Studio Spotlight Behind Product (NO ugly box trapping the promo!)
        p.shader = RadialGradient(
            productCx, productCy, prodSize * 1.15f,
            intArrayOf(
                Color.argb(150, Color.red(spec.productType.accentHex), Color.green(spec.productType.accentHex), Color.blue(spec.productType.accentHex)),
                Color.argb(65, Color.red(spec.productType.primaryHex), Color.green(spec.productType.primaryHex), Color.blue(spec.productType.primaryHex)),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(productCx, productCy, prodSize * 1.15f, p)
        p.shader = null

        // Rotating subtle golden sunburst rays
        canvas.save()
        canvas.translate(productCx, productCy)
        canvas.rotate(t * 14f)
        p.color = 0x26FACC15
        for (r in 0 until 8) {
            val a = (r * 45f) * PI / 180.0
            path.reset()
            path.moveTo(0f, 0f)
            path.lineTo((cos(a - 0.14) * prodSize * 1.05f).toFloat(), (sin(a - 0.14) * prodSize * 1.05f).toFloat())
            path.lineTo((cos(a + 0.14) * prodSize * 1.05f).toFloat(), (sin(a + 0.14) * prodSize * 1.05f).toFloat())
            path.close()
            canvas.drawPath(path, p)
        }
        canvas.restore()

        // 2. Floating 3D-feel Pedestal Base
        val pedY = productCy + prodSize * 0.44f
        p.shader = LinearGradient(
            productCx - prodSize * 0.52f, pedY, productCx + prodSize * 0.52f, pedY + prodSize * 0.18f,
            intArrayOf(0xFF1E293B.toInt(), 0xFF334155.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP
        )
        rect.set(productCx - prodSize * 0.50f, pedY, productCx + prodSize * 0.50f, pedY + prodSize * 0.18f)
        canvas.drawOval(rect, p)
        p.shader = null
        sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 2.4f
        canvas.drawOval(rect, sp)

        // Contact reflection shadow on pedestal
        p.color = 0x55000000
        rect.set(productCx - prodSize * 0.28f, pedY + prodSize * 0.02f, productCx + prodSize * 0.28f, pedY + prodSize * 0.11f)
        canvas.drawOval(rect, p)

        // 3. Floating 3D-feel Product Illustration
        val hoverY = sin(t * 2.8f) * prodSize * 0.045f
        val tiltDeg = sin(t * 1.8f) * 3.5f
        canvas.save()
        canvas.translate(productCx, productCy + hoverY)
        canvas.rotate(tiltDeg)
        drawProductIllustration(canvas, spec.productType, prodSize)
        canvas.restore()

        // Animated gold sparkles around product
        for (i in 0 until 6) {
            val ang = t * 1.2f + i * 1.047f
            val rad = prodSize * (0.58f + 0.08f * sin(t * 3.5f + i))
            val sx = productCx + (cos(ang) * rad).toFloat()
            val sy = productCy + (sin(ang) * rad * 0.65f).toFloat()
            val starR = (prodSize * (0.04f + 0.025f * sin(t * 5f + i * 2))).coerceAtLeast(3f)
            drawSparkleStar(canvas, sx, sy, starR, if (i % 2 == 0) 0xFFFDE047.toInt() else Color.WHITE)
        }

        // 4. Presenter Character (BIG scale, pointing excitedly at the product!)
        if (showPresenter && zw >= 260f) {
            val floorY = zone.bottom - 8f
            val presenterH = (zh * 0.86f).coerceIn(110f, zh * 0.94f)
            val presenterX = zone.left + zw * 0.23f
            val presenterCy = floorY - presenterH * 0.46f
            val presenterSpec = FullBodyCharacterRig.findById(presenterRoleId.ifBlank { "youth" })
            FullBodyCharacterRig.drawFullBody(
                canvas = canvas,
                spec = presenterSpec,
                cx = presenterX,
                cy = presenterCy,
                totalHeight = presenterH,
                t = t,
                beat = beat,
                expression = CharacterExpression.HAPPY,
                isWalking = false,
                isSpeaking = true,
                raisedGreetingHand = true,
                pose = CharacterPose.STANDING
            )
        }

        // 5. Animated Starburst Offer Badge (top-right of product!)
        val badgePulse = 1f + sin(t * 5.2f) * 0.06f
        val badgeR = (prodSize * 0.30f).coerceIn(26f, 52f)
        val badgeCx = (productCx + prodSize * 0.46f).coerceAtMost(zone.right - badgeR - 6f)
        val badgeCy = (productCy - prodSize * 0.38f).coerceAtLeast(zone.top + badgeR + 6f)
        canvas.save()
        canvas.translate(badgeCx, badgeCy)
        canvas.scale(badgePulse, badgePulse)
        canvas.rotate(sin(t * 2.6f) * 6f)
        drawStarburst(canvas, badgeR, 12, spec.offerType.badgeHex, 0xFFFDE047.toInt())
        p.typeface = tf; p.isFakeBoldText = true; p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER
        p.textSize = (badgeR * 0.36f).coerceIn(9f, 15f)
        canvas.drawText(spec.badgeTextBn, 0f, p.textSize * 0.34f, p)
        canvas.restore()

        // 6. Product Title + Price Drop Card + Urgency Bar + Pulsing "অর্ডার করুন" Button
        val cardW = (if (showPresenter && zw >= 260f) zw * 0.56f else zw * 0.86f).coerceIn(160f, 340f)
        val cardH = (zh * 0.25f).coerceIn(58f, 92f)
        val cardLeft = (productCx - cardW * 0.5f).coerceIn(zone.left + 6f, zone.right - cardW - 6f)
        val cardBottom = zone.bottom - 8f
        val cardTop = cardBottom - cardH
        rect.set(cardLeft, cardTop, cardLeft + cardW, cardBottom)
        p.color = 0xE60F172A.toInt()
        canvas.drawRoundRect(rect, 16f, 16f, p)
        sp.color = spec.offerType.badgeHex; sp.strokeWidth = 2.2f
        canvas.drawRoundRect(rect, 16f, 16f, sp)

        // Product Title
        p.typeface = tf; p.isFakeBoldText = true; p.color = 0xFFF8FAFC.toInt()
        p.textAlign = Paint.Align.LEFT
        p.textSize = (cardH * 0.23f).coerceIn(11f, 17f)
        canvas.drawText(spec.titleBn, rect.left + 12f, rect.top + p.textSize + 6f, p)

        // Old price (strikethrough red) → New price (glowing gold/emerald)
        val priceY = rect.top + cardH * 0.66f
        p.textSize = (cardH * 0.24f).coerceIn(11f, 16f)
        p.color = 0xFFF87171.toInt()
        val oldW = p.measureText(spec.oldPriceBn)
        canvas.drawText(spec.oldPriceBn, rect.left + 12f, priceY, p)
        sp.color = 0xFFEF4444.toInt(); sp.strokeWidth = 2.4f
        canvas.drawLine(rect.left + 10f, priceY - p.textSize * 0.30f, rect.left + 14f + oldW, priceY - p.textSize * 0.30f, sp)

        p.color = 0xFF4ADE80.toInt()
        p.textSize = (cardH * 0.32f).coerceIn(14f, 22f)
        canvas.drawText(spec.newPriceBn, rect.left + 22f + oldW, priceY + 2f, p)

        // Pulsing "অর্ডার করুন" CTA Pill
        val btnW = (cardW * 0.36f).coerceIn(68f, 118f)
        val btnH = (cardH * 0.44f).coerceIn(26f, 38f)
        val btnScale = 1f + sin(t * 4.5f) * 0.035f
        val btnCx = rect.right - btnW * 0.5f - 10f
        val btnCy = rect.centerY() - 2f
        canvas.save()
        canvas.scale(btnScale, btnScale, btnCx, btnCy)
        val bRect = RectF(btnCx - btnW * 0.5f, btnCy - btnH * 0.5f, btnCx + btnW * 0.5f, btnCy + btnH * 0.5f)
        p.shader = LinearGradient(bRect.left, bRect.top, bRect.right, bRect.bottom,
            intArrayOf(0xFFF59E0B.toInt(), 0xFFEA580C.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(bRect, btnH * 0.5f, btnH * 0.5f, p)
        p.shader = null
        p.color = 0xFF0F172A.toInt(); p.textAlign = Paint.Align.CENTER; p.isFakeBoldText = true
        p.textSize = (btnH * 0.40f).coerceIn(10f, 14f)
        canvas.drawText("অর্ডার করুন", btnCx, btnCy + p.textSize * 0.35f, p)
        canvas.restore()

        // Countdown Urgency Bar along bottom edge of card
        val barH = 4.5f
        val barLeft = rect.left + 12f
        val barW = rect.width() - 24f
        val barTop = rect.bottom - 9f
        p.color = 0x44FFFFFF
        canvas.drawRoundRect(RectF(barLeft, barTop, barLeft + barW, barTop + barH), 3f, 3f, p)
        val urgencyFrac = (1f - progress * 0.55f).coerceIn(0.28f, 0.96f)
        p.color = 0xFFFACC15.toInt()
        canvas.drawRoundRect(RectF(barLeft, barTop, barLeft + barW * urgencyFrac, barTop + barH), 3f, 3f, p)

        canvas.restore()
    }

    private fun drawProductIllustration(canvas: Canvas, type: PromoProductType, s: Float) {
        ink.strokeWidth = (s * 0.025f).coerceIn(1.6f, 3.8f)
        when (type) {
            PromoProductType.SKINCARE_COSMETIC -> {
                // Luxury Serum/Cream Bottle
                drawBox(canvas, -s * 0.17f, -s * 0.18f, s * 0.17f, s * 0.36f, s * 0.06f, type.primaryHex)
                drawBox(canvas, -s * 0.10f, -s * 0.34f, s * 0.10f, -s * 0.18f, s * 0.03f, 0xFFFACC15.toInt())
                drawBox(canvas, -s * 0.13f, -s * 0.02f, s * 0.13f, s * 0.22f, s * 0.03f, Color.WHITE)
                p.color = 0x55FFFFFF
                canvas.drawRoundRect(RectF(-s * 0.13f, -s * 0.14f, -s * 0.07f, s * 0.32f), 8f, 8f, p)
            }
            PromoProductType.FASHION_APPAREL -> {
                // Boutique Folded Panjabi / Gift Apparel Box
                drawBox(canvas, -s * 0.30f, -s * 0.22f, s * 0.30f, s * 0.30f, s * 0.05f, type.primaryHex)
                drawBox(canvas, -s * 0.32f, -s * 0.28f, s * 0.32f, -s * 0.12f, s * 0.04f, type.accentHex)
                p.color = Color.WHITE
                canvas.drawRect(-s * 0.06f, -s * 0.28f, s * 0.06f, s * 0.30f, p)
            }
            PromoProductType.TECH_GADGET -> {
                // Sleek Smartphone + Floating Smartwatch duo
                drawBox(canvas, -s * 0.20f, -s * 0.34f, s * 0.14f, s * 0.34f, s * 0.05f, 0xFF0F172A.toInt())
                drawBox(canvas, -s * 0.16f, -s * 0.28f, s * 0.10f, s * 0.26f, s * 0.03f, 0xFF38BDF8.toInt())
                drawBox(canvas, s * 0.06f, -s * 0.06f, s * 0.30f, s * 0.22f, s * 0.06f, 0xFF1E293B.toInt())
                drawBox(canvas, s * 0.10f, -s * 0.02f, s * 0.26f, s * 0.18f, s * 0.04f, 0xFF10B981.toInt())
            }
            PromoProductType.FOOD_GROCERY -> {
                // Golden Organic Honey / Ghee Jar
                drawBox(canvas, -s * 0.22f, -s * 0.16f, s * 0.22f, s * 0.34f, s * 0.09f, 0xFFD97706.toInt())
                drawBox(canvas, -s * 0.18f, -s * 0.28f, s * 0.18f, -s * 0.14f, s * 0.04f, 0xFF92400E.toInt())
                drawBox(canvas, -s * 0.17f, 0f, s * 0.17f, s * 0.20f, s * 0.03f, 0xFFFEF3C7.toInt())
            }
            PromoProductType.HEALTH_CARE -> {
                // Medical / Supplement Bottle with Green Cross
                drawBox(canvas, -s * 0.19f, -s * 0.16f, s * 0.19f, s * 0.34f, s * 0.06f, Color.WHITE)
                drawBox(canvas, -s * 0.14f, -s * 0.28f, s * 0.14f, -s * 0.14f, s * 0.04f, type.primaryHex)
                p.color = type.primaryHex
                canvas.drawRect(-s * 0.04f, -s * 0.02f, s * 0.04f, s * 0.20f, p)
                canvas.drawRect(-s * 0.11f, s * 0.05f, s * 0.11f, s * 0.13f, p)
            }
            PromoProductType.PREMIUM_BOX -> {
                // Luxury Delivery / Combo Gift Box with Bow
                drawBox(canvas, -s * 0.28f, -s * 0.16f, s * 0.28f, s * 0.32f, s * 0.05f, type.primaryHex)
                drawBox(canvas, -s * 0.31f, -s * 0.24f, s * 0.31f, -s * 0.08f, s * 0.04f, type.accentHex)
                p.color = 0xFFDC2626.toInt()
                canvas.drawRect(-s * 0.06f, -s * 0.24f, s * 0.06f, s * 0.32f, p)
                canvas.drawOval(RectF(-s * 0.20f, -s * 0.34f, 0f, -s * 0.22f), p)
                canvas.drawOval(RectF(0f, -s * 0.34f, s * 0.20f, -s * 0.22f), p)
            }
        }
    }

    private fun drawBox(canvas: Canvas, l: Float, t: Float, r: Float, b: Float, cr: Float, color: Int) {
        rect.set(l, t, r, b)
        p.color = color
        canvas.drawRoundRect(rect, cr, cr, p)
        canvas.drawRoundRect(rect, cr, cr, ink)
    }

    private fun drawStarburst(canvas: Canvas, r: Float, points: Int, fillHex: Int, rimHex: Int) {
        path.reset()
        val inner = r * 0.78f
        val total = points * 2
        for (i in 0 until total) {
            val ang = (i * 2.0 * PI / total) - PI / 2.0
            val rad = if (i % 2 == 0) r else inner
            val x = (cos(ang) * rad).toFloat()
            val y = (sin(ang) * rad).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        p.color = fillHex
        canvas.drawPath(path, p)
        sp.color = rimHex; sp.strokeWidth = 2.6f
        canvas.drawPath(path, sp)
    }

    private fun drawSparkleStar(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        path.reset()
        path.moveTo(cx, cy - r * 1.4f)
        path.lineTo(cx + r * 0.35f, cy - r * 0.35f)
        path.lineTo(cx + r * 1.4f, cy)
        path.lineTo(cx + r * 0.35f, cy + r * 0.35f)
        path.lineTo(cx, cy + r * 1.4f)
        path.lineTo(cx - r * 0.35f, cy + r * 0.35f)
        path.lineTo(cx - r * 1.4f, cy)
        path.lineTo(cx - r * 0.35f, cy - r * 0.35f)
        path.close()
        p.color = color
        canvas.drawPath(path, p)
    }
}
