package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.AdScenePreset
import com.example.data.AdSlidePosition
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.ExplicitGender
import com.example.data.OnlinePromoCategory
import com.example.data.PromoAssetManager
import com.example.data.PromoProductType
import com.example.data.PromoShowcaseSpec
import com.example.data.ScriptGenderGuard
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Commercial-Grade Section 12 Product Promotion & Ad Scene Engine.
 * Supports:
 * - All 6 Ad Scene Presets (Showcase 3D Podium, Problem-Solution, Before vs After,
 *   Product in Action, Customer Review, Order & Delivery)
 * - All 6 Slide Positions (Left Char / Right Prod, Right Char / Left Prod,
 *   Center Hero Focus, Slide-in Feature Cards, PiP Presenter, CTA Ending Slide)
 * - Custom uploaded Product Image & Brand Logo (via Android Photo Picker)
 * - All Section 12 badges, live countdown timer, highlight arrows/circles & payment logos!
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
    private val srcRect = Rect()

    fun drawPromoScene(
        canvas: Canvas,
        zone: RectF,
        spec: PromoShowcaseSpec,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        presenterRoleId: String = "youth",
        showPresenter: Boolean = true,
        context: Context? = null,
        genderHint: ExplicitGender = ExplicitGender.NONE
    ) {
        canvas.save()
        canvas.clipRect(zone)

        val productBmp = if (spec.useCustomImage) {
            PromoAssetManager.getProductBitmapAt(context, spec.productImageIndex)
                ?: PromoAssetManager.getProductBitmap(context)
        } else null
        val preferRealCard = spec.productImageIndex >= 0 && productBmp != null
        val logoBmp = PromoAssetManager.getLogoBitmap(context)
        val rawRole = spec.characterPreset.roleId.ifBlank { presenterRoleId.ifBlank { "brand_ambassador_male" } }
        val effectiveRole = ScriptGenderGuard.enforceRoleGender(rawRole, genderHint)

        // Dispatch CTA Ending & PiP positions first; otherwise dispatch selected Ad Scene Preset!
        when {
            spec.slidePosition == AdSlidePosition.CTA_ENDING -> {
                drawCtaEndingSlide(canvas, zone, spec, tf, progress, t, productBmp, preferRealCard)
            }
            spec.slidePosition == AdSlidePosition.PIP_PRESENTER -> {
                drawPipPresenterSlide(canvas, zone, spec, tf, progress, t, beat, effectiveRole, productBmp, preferRealCard)
            }
            spec.slidePosition == AdSlidePosition.CENTER_HERO_FOCUS -> {
                drawCenterHeroZoomSlide(canvas, zone, spec, tf, progress, t, productBmp, preferRealCard)
            }
            spec.slidePosition == AdSlidePosition.SLIDE_IN_FEATURES -> {
                drawSlideInFeaturesScene(canvas, zone, spec, tf, progress, t, beat, effectiveRole, showPresenter, productBmp, preferRealCard)
            }
            spec.scenePreset == AdScenePreset.PROBLEM_SOLUTION -> {
                drawProblemSolutionScene(canvas, zone, spec, tf, progress, t, beat, productBmp, genderHint, effectiveRole)
            }
            spec.scenePreset == AdScenePreset.BEFORE_VS_AFTER -> {
                drawBeforeVsAfterScene(canvas, zone, spec, tf, progress, t, productBmp, preferRealCard)
            }
            spec.scenePreset == AdScenePreset.CUSTOMER_REVIEW -> {
                drawCustomerReviewScene(canvas, zone, spec, tf, progress, t, beat, genderHint, effectiveRole)
            }
            spec.scenePreset == AdScenePreset.ORDER_DELIVERY -> {
                drawOrderDeliveryScene(canvas, zone, spec, tf, progress, t, beat, genderHint, effectiveRole)
            }
            else -> {
                drawShowcaseAndActionScene(
                    canvas = canvas,
                    zone = zone,
                    spec = spec,
                    tf = tf,
                    progress = progress,
                    t = t,
                    beat = beat,
                    roleId = effectiveRole,
                    showPresenter = showPresenter,
                    flipLayout = spec.slidePosition == AdSlidePosition.RIGHT_CHAR_LEFT_PROD,
                    productBmp = productBmp,
                    preferRealCard = preferRealCard
                )
            }
        }

        // Custom uploaded Brand Logo positioned anywhere user chooses
        if (logoBmp != null) {
            AdOverlaysAndBadgesRenderer.drawCustomLogoOverlay(canvas, zone, logoBmp, spec.logoPosition)
        }

        canvas.restore()
    }

    private fun drawShowcaseAndActionScene(
        canvas: Canvas,
        zone: RectF,
        spec: PromoShowcaseSpec,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        roleId: String,
        showPresenter: Boolean,
        flipLayout: Boolean,
        productBmp: Bitmap?,
        preferRealCard: Boolean = false
    ) {
        val zw = zone.width()
        val zh = zone.height()
        val hasActor = showPresenter && zw >= 240f
        val prodCx = when {
            !hasActor -> zone.centerX()
            flipLayout -> zone.left + zw * 0.36f
            else -> zone.left + zw * 0.64f
        }
        val charCx = if (flipLayout) zone.left + zw * 0.78f else zone.left + zw * 0.22f
        val prodCy = zone.top + zh * 0.42f
        val prodSize = (min(if (hasActor) zw * 0.46f else zw * 0.62f, zh * 0.56f)).coerceIn(70f, 210f)

        drawSpotlightPedestal(canvas, prodCx, prodCy, prodSize, spec, t)
        drawProductHero(canvas, prodCx, prodCy, prodSize, spec.productType, productBmp, t, spec.onlineCategory, tf, preferRealCard)

        if (spec.showHighlightFx) {
            AdOverlaysAndBadgesRenderer.drawSparklesRing(canvas, prodCx, prodCy, prodSize * 0.62f, t)
            AdOverlaysAndBadgesRenderer.drawHighlightArrowAndCircle(canvas, prodCx, prodCy, prodSize * 0.46f, t)
        }

        // Presenter character (BIG articulated cinema actor!)
        if (hasActor) {
            val floorY = zone.bottom - 8f
            val charH = (zh * 0.88f).coerceIn(112f, zh * 0.96f)
            val charCy = floorY - charH * 0.46f
            val actorSpec = FullBodyCharacterRig.findById(roleId)
            canvas.save()
            if (flipLayout) canvas.scale(-1f, 1f, charCx, charCy)
            FullBodyCharacterRig.drawFullBody(
                canvas = canvas,
                spec = actorSpec,
                cx = charCx,
                cy = charCy,
                totalHeight = charH,
                t = t,
                beat = beat,
                expression = spec.characterPreset.defaultExpr,
                isWalking = false,
                isSpeaking = true,
                raisedGreetingHand = true,
                pose = if (spec.scenePreset == AdScenePreset.PRODUCT_IN_ACTION) CharacterPose.STANDING else CharacterPose.STANDING
            )
            canvas.restore()
        }

        // Discount Starburst Badge
        val badgeR = (prodSize * 0.28f).coerceIn(24f, 48f)
        val badgeCx = (prodCx + prodSize * 0.48f).coerceAtMost(zone.right - badgeR - 6f)
        val badgeCy = (prodCy - prodSize * 0.36f).coerceAtLeast(zone.top + badgeR + 6f)
        AdOverlaysAndBadgesRenderer.drawStarburstOfferBadge(canvas, badgeCx, badgeCy, badgeR, spec.offerType.badgeHex, spec.badgeTextBn, tf, t)

        // Trust badges strip at top
        AdOverlaysAndBadgesRenderer.drawTrustBadgesStrip(canvas, zone.left + 10f, zone.top + 8f, zw - 20f, spec.trustBadges, tf)

        // Countdown timer pill above card
        val cardW = (if (hasActor) zw * 0.58f else zw * 0.88f).coerceIn(160f, 340f)
        val cardH = (zh * 0.25f).coerceIn(58f, 92f)
        val cardLeft = (prodCx - cardW * 0.5f).coerceIn(zone.left + 6f, zone.right - cardW - 6f)
        val cardRect = RectF(cardLeft, zone.bottom - cardH - 8f, cardLeft + cardW, zone.bottom - 8f)
        if (spec.showCountdown) {
            AdOverlaysAndBadgesRenderer.drawLiveCountdownPill(canvas, cardRect.centerX(), cardRect.top - 26f, tf, t)
        }
        AdOverlaysAndBadgesRenderer.drawPriceAndCtaCard(canvas, cardRect, spec, tf, progress, t)
        if (spec.showPaymentLogos) {
            AdOverlaysAndBadgesRenderer.drawPaymentLogosRow(canvas, cardRect.left + 4f, cardRect.top - (if (spec.showCountdown) 49f else 24f), tf)
        }
    }

    private fun drawProblemSolutionScene(
        canvas: Canvas,
        zone: RectF,
        spec: PromoShowcaseSpec,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        productBmp: Bitmap?,
        genderHint: ExplicitGender = ExplicitGender.NONE,
        presenterRoleId: String = "brand_ambassador_male"
    ) {
        val midX = zone.centerX()
        // Left: Problem side (red/slate tint + Before worried customer)
        p.color = 0x557F1D1D
        canvas.drawRect(zone.left, zone.top, midX, zone.bottom, p)
        // Right: Solution side (emerald/gold glow + After happy customer + product)
        p.color = 0x44065F46
        canvas.drawRect(midX, zone.top, zone.right, zone.bottom, p)
        sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 3f
        canvas.drawLine(midX, zone.top, midX, zone.bottom, sp)

        val floorY = zone.bottom - 14f
        val actorH = (zone.height() * 0.72f).coerceIn(96f, zone.height() * 0.82f)
        val cy = floorY - actorH * 0.46f

        val useFemaleActors = genderHint == ExplicitGender.FEMALE_ONLY ||
            (genderHint == ExplicitGender.NONE && ScriptGenderGuard.isFemaleRoleId(presenterRoleId))
        val beforeRoleId = if (useFemaleActors) "young_woman" else "before_customer"
        val afterRoleId = if (useFemaleActors) "brand_ambassador_female" else "after_customer"

        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(beforeRoleId),
            zone.left + zone.width() * 0.25f, cy, actorH, t, beat * 0.3f,
            CharacterExpression.SAD_CRYING, isWalking = false, isSpeaking = true
        )

        val rightCx = zone.left + zone.width() * 0.76f
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(afterRoleId),
            rightCx, cy, actorH, t + 0.5f, beat,
            CharacterExpression.BUSINESS_VICTORY_TRIUMPH, isWalking = false, isSpeaking = true, raisedGreetingHand = true
        )

        val prodSize = min(zone.width() * 0.24f, zone.height() * 0.34f).coerceIn(48f, 96f)
        drawProductHero(canvas, midX + zone.width() * 0.14f, zone.top + zone.height() * 0.42f, prodSize, spec.productType, productBmp, t, spec.onlineCategory, tf)

        // Header pills
        drawPillLabel(canvas, zone.left + zone.width() * 0.25f, zone.top + 10f, "❌ আগে (সমস্যা)", 0xFFDC2626.toInt(), tf)
        drawPillLabel(canvas, zone.left + zone.width() * 0.75f, zone.top + 10f, "✅ সমাধান: ${spec.badgeTextBn}", 0xFF059669.toInt(), tf)
    }

    private fun drawBeforeVsAfterScene(
        canvas: Canvas,
        zone: RectF,
        spec: PromoShowcaseSpec,
        tf: Typeface,
        progress: Float,
        t: Float,
        productBmp: Bitmap?,
        preferRealCard: Boolean = false
    ) {
        val gap = 12f
        val boxW = (zone.width() - gap * 3f) * 0.5f
        val boxTop = zone.top + 38f
        val boxBot = zone.bottom - 58f
        val leftBox = RectF(zone.left + gap, boxTop, zone.left + gap + boxW, boxBot)
        val rightBox = RectF(leftBox.right + gap, boxTop, leftBox.right + gap + boxW, boxBot)

        // Ordinary Product box
        p.color = 0xD9334155.toInt()
        canvas.drawRoundRect(leftBox, 16f, 16f, p)
        sp.color = 0xFFEF4444.toInt(); sp.strokeWidth = 2.4f
        canvas.drawRoundRect(leftBox, 16f, 16f, sp)
        drawPillLabel(canvas, leftBox.centerX(), leftBox.top - 26f, "❌ সাধারণ পণ্য", 0xFFDC2626.toInt(), tf)
        val miniS = min(boxW, boxBot - boxTop) * 0.56f
        p.alpha = 140
        drawProductIllustration(canvas, PromoProductType.PREMIUM_BOX, miniS, leftBox.centerX(), leftBox.centerY())
        p.alpha = 255

        // Our Product box (glowing gold/emerald)
        p.color = 0xEE064E3B.toInt()
        canvas.drawRoundRect(rightBox, 16f, 16f, p)
        sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 2.8f
        canvas.drawRoundRect(rightBox, 16f, 16f, sp)
        drawPillLabel(canvas, rightBox.centerX(), rightBox.top - 26f, "✅ আমাদের পণ্য", 0xFF059669.toInt(), tf)
        drawProductHero(canvas, rightBox.centerX(), rightBox.centerY(), miniS * 1.15f, spec.productType, productBmp, t, spec.onlineCategory, tf, preferRealCard)
        if (spec.showHighlightFx) AdOverlaysAndBadgesRenderer.drawSparklesRing(canvas, rightBox.centerX(), rightBox.centerY(), miniS * 0.72f, t, 5)

        // VS circle badge in center
        p.color = 0xFFFACC15.toInt()
        canvas.drawCircle(zone.centerX(), (boxTop + boxBot) * 0.5f, 19f, p)
        p.typeface = tf; p.isFakeBoldText = true; p.color = 0xFF0F172A.toInt(); p.textSize = 13f; p.textAlign = Paint.Align.CENTER
        canvas.drawText("VS", zone.centerX(), (boxTop + boxBot) * 0.5f + 5f, p)

        // Bottom CTA strip
        val cardRect = RectF(zone.left + 12f, zone.bottom - 52f, zone.right - 12f, zone.bottom - 6f)
        AdOverlaysAndBadgesRenderer.drawPriceAndCtaCard(canvas, cardRect, spec, tf, progress, t)
    }

    private fun drawCustomerReviewScene(
        canvas: Canvas,
        zone: RectF,
        spec: PromoShowcaseSpec,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        genderHint: ExplicitGender = ExplicitGender.NONE,
        presenterRoleId: String = "brand_ambassador_male"
    ) {
        val zw = zone.width()
        val floorY = zone.bottom - 14f
        val actorH = (zone.height() * 0.68f).coerceIn(92f, zone.height() * 0.78f)
        val cy = floorY - actorH * 0.46f

        val reviewers = ScriptGenderGuard.reviewersForGender(genderHint, presenterRoleId)
        reviewers.forEachIndexed { idx, rId ->
            val rx = zone.left + zw * (0.20f + idx * 0.30f)
            val turn = ((t / 2.8f).toInt() % reviewers.size) == idx
            FullBodyCharacterRig.drawFullBody(
                canvas, FullBodyCharacterRig.findById(rId),
                rx, cy, actorH, t + idx * 0.6f, if (turn) beat else beat * 0.15f,
                CharacterExpression.HAPPY, isWalking = false, isSpeaking = turn, raisedGreetingHand = turn
            )
        }

        // Top 5-Star review testimonial banner
        val bRect = RectF(zone.left + 14f, zone.top + 8f, zone.right - 14f, zone.top + 60f)
        p.color = 0xE60F172A.toInt()
        canvas.drawRoundRect(bRect, 14f, 14f, p)
        sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 2f
        canvas.drawRoundRect(bRect, 14f, 14f, sp)
        p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.color = 0xFFFACC15.toInt(); p.textSize = 15f
        canvas.drawText("⭐⭐⭐⭐⭐  কাস্টমার রিভিউ", bRect.centerX(), bRect.top + 22f, p)
        p.color = Color.WHITE; p.textSize = 12f
        canvas.drawText("\"${spec.titleBn} — দারুণ মান, সবাই নিতে পারেন!\"", bRect.centerX(), bRect.top + 44f, p)
    }

    private fun drawOrderDeliveryScene(
        canvas: Canvas,
        zone: RectF,
        spec: PromoShowcaseSpec,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        genderHint: ExplicitGender = ExplicitGender.NONE,
        presenterRoleId: String = "brand_ambassador_male"
    ) {
        val zw = zone.width()
        val floorY = zone.bottom - 14f
        val actorH = (zone.height() * 0.72f).coerceIn(96f, zone.height() * 0.80f)
        val cy = floorY - actorH * 0.46f

        val useFemaleCustomer = genderHint == ExplicitGender.FEMALE_ONLY ||
            (genderHint == ExplicitGender.NONE && ScriptGenderGuard.isFemaleRoleId(presenterRoleId))
        val riderRoleId = if (genderHint == ExplicitGender.FEMALE_ONLY) "young_sister" else "delivery_rider"
        val customerRoleId = if (useFemaleCustomer) "brand_ambassador_female" else "after_customer"

        // Delivery person walking smoothly toward happy customer
        val approach = (progress * 1.4f).coerceIn(0f, 1f)
        val riderX = zone.left + zw * (0.18f + approach * 0.24f)
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(riderRoleId),
            riderX, cy, actorH, t, beat,
            CharacterExpression.HAPPY, isWalking = approach < 0.9f, isSpeaking = true
        )

        // Happy Customer receiving parcel
        val custX = zone.left + zw * 0.74f
        canvas.save()
        canvas.scale(-1f, 1f, custX, cy)
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(customerRoleId),
            custX, cy, actorH, t + 0.5f, beat * 0.4f,
            CharacterExpression.BUSINESS_VICTORY_TRIUMPH, isWalking = false, isSpeaking = true, raisedGreetingHand = true
        )
        canvas.restore()

        // Top Order & Payment badges
        drawPillLabel(canvas, zone.centerX(), zone.top + 10f, "🚚 দ্রুত হোম ডেলিভারি ও COD", 0xFF0284C7.toInt(), tf)
        if (spec.showPaymentLogos) {
            AdOverlaysAndBadgesRenderer.drawPaymentLogosRow(canvas, zone.left + 12f, zone.top + 40f, tf)
        }
    }

    private fun drawCenterHeroZoomSlide(
        canvas: Canvas,
        zone: RectF,
        spec: PromoShowcaseSpec,
        tf: Typeface,
        progress: Float,
        t: Float,
        productBmp: Bitmap?,
        preferRealCard: Boolean = false
    ) {
        // Soft blurred/darkened radial background spotlight focus
        p.color = 0xAA020617.toInt()
        canvas.drawRect(zone, p)
        val zoom = 1.0f + sin(progress * PI.toFloat()).coerceAtLeast(0f) * 0.14f
        val prodSize = (min(zone.width(), zone.height()) * 0.60f).coerceIn(90f, 240f) * zoom
        val cx = zone.centerX()
        val cy = zone.top + zone.height() * 0.44f
        drawSpotlightPedestal(canvas, cx, cy, prodSize, spec, t)
        drawProductHero(canvas, cx, cy, prodSize, spec.productType, productBmp, t, spec.onlineCategory, tf, preferRealCard)
        if (spec.showHighlightFx) {
            AdOverlaysAndBadgesRenderer.drawSparklesRing(canvas, cx, cy, prodSize * 0.66f, t, 8)
            AdOverlaysAndBadgesRenderer.drawHighlightArrowAndCircle(canvas, cx, cy, prodSize * 0.48f, t)
        }
        AdOverlaysAndBadgesRenderer.drawStarburstOfferBadge(canvas, cx + prodSize * 0.48f, cy - prodSize * 0.34f, (prodSize * 0.24f).coerceIn(28f, 48f), spec.offerType.badgeHex, spec.badgeTextBn, tf, t)
        AdOverlaysAndBadgesRenderer.drawPriceAndCtaCard(
            canvas, RectF(zone.left + 14f, zone.bottom - 72f, zone.right - 14f, zone.bottom - 8f), spec, tf, progress, t
        )
    }

    private fun drawSlideInFeaturesScene(
        canvas: Canvas,
        zone: RectF,
        spec: PromoShowcaseSpec,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        roleId: String,
        showPresenter: Boolean,
        productBmp: Bitmap?,
        preferRealCard: Boolean = false
    ) {
        val zw = zone.width()
        val floorY = zone.bottom - 10f
        if (showPresenter && zw >= 240f) {
            val charH = (zone.height() * 0.84f).coerceIn(106f, zone.height() * 0.92f)
            FullBodyCharacterRig.drawFullBody(
                canvas, FullBodyCharacterRig.findById(roleId),
                zone.left + zw * 0.22f, floorY - charH * 0.46f, charH, t, beat,
                CharacterExpression.EXPLAINING, isWalking = false, isSpeaking = true, raisedGreetingHand = true
            )
        }
        val featLeft = if (showPresenter && zw >= 240f) zone.left + zw * 0.44f else zone.left + 14f
        val featW = (zone.right - featLeft - 12f).coerceAtLeast(120f)
        drawPillLabel(canvas, featLeft + featW * 0.5f, zone.top + 8f, spec.titleBn, spec.productType.primaryHex, tf)
        AdOverlaysAndBadgesRenderer.drawSlidingFeatureCards(canvas, featLeft, zone.top + 42f, featW, spec.features, spec.productType.accentHex, tf, progress)
        if (productBmp != null) {
            drawProductHero(canvas, featLeft + featW * 0.5f, zone.bottom - 52f, 68f, spec.productType, productBmp, t, spec.onlineCategory, tf, preferRealCard)
        }
    }

    private fun drawPipPresenterSlide(
        canvas: Canvas,
        zone: RectF,
        spec: PromoShowcaseSpec,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        roleId: String,
        productBmp: Bitmap?,
        preferRealCard: Boolean = false
    ) {
        // Full-frame product hero showcase
        val prodSize = (min(zone.width(), zone.height()) * 0.62f).coerceIn(90f, 230f)
        drawSpotlightPedestal(canvas, zone.centerX(), zone.top + zone.height() * 0.42f, prodSize, spec, t)
        drawProductHero(canvas, zone.centerX(), zone.top + zone.height() * 0.42f, prodSize, spec.productType, productBmp, t, spec.onlineCategory, tf, preferRealCard)
        AdOverlaysAndBadgesRenderer.drawStarburstOfferBadge(
            canvas, zone.right - 46f, zone.top + 46f, 34f, spec.offerType.badgeHex, spec.badgeTextBn, tf, t
        )

        // Compact PiP presenter box anchored cleanly at bottom-left corner
        val pipW = (zone.width() * 0.30f).coerceIn(72f, 118f)
        val pipH = (zone.height() * 0.42f).coerceIn(82f, 128f)
        val pipRect = RectF(zone.left + 10f, zone.bottom - pipH - 10f, zone.left + 10f + pipW, zone.bottom - 10f)
        p.color = 0xEE0F172A.toInt()
        canvas.drawRoundRect(pipRect, 14f, 14f, p)
        sp.color = 0xFF38BDF8.toInt(); sp.strokeWidth = 2.4f
        canvas.drawRoundRect(pipRect, 14f, 14f, sp)
        canvas.save()
        canvas.clipRect(pipRect)
        val ch = pipH * 1.18f
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(roleId),
            pipRect.centerX(), pipRect.bottom - ch * 0.36f, ch, t, beat,
            CharacterExpression.HAPPY, isWalking = false, isSpeaking = true
        )
        canvas.restore()
    }

    private fun drawCtaEndingSlide(
        canvas: Canvas,
        zone: RectF,
        spec: PromoShowcaseSpec,
        tf: Typeface,
        progress: Float,
        t: Float,
        productBmp: Bitmap?,
        preferRealCard: Boolean = false
    ) {
        p.shader = LinearGradient(
            zone.left, zone.top, zone.right, zone.bottom,
            intArrayOf(0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFF020617.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(zone, p)
        p.shader = null

        val cx = zone.centerX()
        if (spec.showCountdown) {
            AdOverlaysAndBadgesRenderer.drawLiveCountdownPill(canvas, cx, zone.top + 8f, tf, t)
        }
        AdOverlaysAndBadgesRenderer.drawStarburstOfferBadge(
            canvas, zone.right - 44f, zone.top + 48f, 32f, spec.offerType.badgeHex, spec.badgeTextBn, tf, t
        )
        if (productBmp != null) {
            drawProductHero(canvas, zone.left + 60f, zone.top + 68f, 68f, spec.productType, productBmp, t, spec.onlineCategory, tf, preferRealCard)
        }

        // Dedicated Regular Price (strikethrough) vs Offer Price + XX% OFF comparison card
        val hasPriceCard = spec.oldPriceBn.isNotBlank() || spec.newPriceBn.isNotBlank()
        val btnCy: Float
        if (hasPriceCard) {
            val cardW = (zone.width() * 0.86f).coerceIn(200f, 360f)
            val cardH = (zone.height() * 0.28f).coerceIn(66f, 92f)
            val cardTop = (zone.centerY() - cardH * 0.82f).coerceAtLeast(zone.top + 86f)
            val pCard = RectF(cx - cardW * 0.5f, cardTop, cx + cardW * 0.5f, cardTop + cardH)
            p.color = 0xEE0B1220.toInt()
            canvas.drawRoundRect(pCard, 16f, 16f, p)
            sp.color = 0xFFFACC15.toInt()
            sp.strokeWidth = 2.4f
            canvas.drawRoundRect(pCard, 16f, 16f, sp)

            p.typeface = tf
            p.isFakeBoldText = true
            p.textAlign = Paint.Align.CENTER

            // Strikethrough Regular Price
            if (spec.oldPriceBn.isNotBlank()) {
                val oldText = "নিয়মিত মূল্য: ${spec.oldPriceBn}"
                p.textSize = (cardH * 0.21f).coerceIn(11f, 15f)
                p.color = 0xFFF87171.toInt()
                val oldW = p.measureText(spec.oldPriceBn)
                val fullW = p.measureText(oldText)
                val oldY = pCard.top + cardH * 0.36f
                canvas.drawText(oldText, cx, oldY, p)
                val strikeEnd = cx + fullW * 0.5f + 2f
                val strikeStart = strikeEnd - oldW - 4f
                sp.color = 0xFFEF4444.toInt()
                sp.strokeWidth = 2.6f
                canvas.drawLine(strikeStart, oldY - p.textSize * 0.32f, strikeEnd, oldY - p.textSize * 0.32f, sp)
            }

            // Large glowing Offer Price + XX% OFF pill inline
            val mainY = pCard.top + cardH * 0.78f
            val offerText = if (spec.newPriceBn.isNotBlank()) "অফার মূল্য: ${spec.newPriceBn}" else spec.badgeTextBn
            p.textSize = (cardH * 0.31f).coerceIn(15f, 22f)
            p.color = 0xFF4ADE80.toInt()
            canvas.drawText(offerText, cx, mainY, p)

            btnCy = (pCard.bottom + 34f).coerceAtMost(zone.bottom - 76f)
        } else {
            btnCy = zone.centerY() + 2f
        }

        // Big Pulsing Order Now CTA button
        val pulse = 1f + sin(t * 5f) * 0.045f
        val btnW = (zone.width() * 0.80f).coerceIn(180f, 330f)
        val btnH = 44f
        canvas.save()
        canvas.scale(pulse, pulse, cx, btnCy)
        val bRect = RectF(cx - btnW * 0.5f, btnCy - btnH * 0.5f, cx + btnW * 0.5f, btnCy + btnH * 0.5f)
        p.shader = LinearGradient(bRect.left, bRect.top, bRect.right, bRect.bottom,
            intArrayOf(0xFFF59E0B.toInt(), 0xFFEA580C.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(bRect, btnH * 0.5f, btnH * 0.5f, p)
        p.shader = null
        p.typeface = tf; p.isFakeBoldText = true; p.color = 0xFF0F172A.toInt(); p.textAlign = Paint.Align.CENTER; p.textSize = 15f
        val ctaBase = spec.ctaLabelText.ifBlank { "এখনই অর্ডার করুন" }
        val ctaText = if (spec.newPriceBn.isNotBlank()) "$ctaBase • ${spec.newPriceBn}" else ctaBase
        canvas.drawText(ctaText, cx, btnCy + 5.5f, p)
        canvas.restore()

        // Website + WhatsApp contact footer card
        val infoY = (btnCy + 36f).coerceAtMost(zone.bottom - 44f)
        p.color = 0xFFFDE047.toInt(); p.textSize = 12f
        canvas.drawText("🌐 ${spec.website}", cx, infoY, p)
        p.color = 0xFF4ADE80.toInt(); p.textSize = 12f
        canvas.drawText("📱 WhatsApp: ${spec.whatsapp}", cx, infoY + 17f, p)

        if (spec.showPaymentLogos) {
            AdOverlaysAndBadgesRenderer.drawPaymentLogosRow(canvas, cx - 98f, zone.bottom - 24f, tf)
        }
    }

    private fun drawSpotlightPedestal(canvas: Canvas, cx: Float, cy: Float, s: Float, spec: PromoShowcaseSpec, t: Float) {
        p.shader = RadialGradient(
            cx, cy, s * 1.15f,
            intArrayOf(
                Color.argb(145, Color.red(spec.productType.accentHex), Color.green(spec.productType.accentHex), Color.blue(spec.productType.accentHex)),
                Color.argb(60, Color.red(spec.productType.primaryHex), Color.green(spec.productType.primaryHex), Color.blue(spec.productType.primaryHex)),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, s * 1.15f, p)
        p.shader = null

        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(t * 14f)
        p.color = 0x26FACC15
        for (r in 0 until 8) {
            val a = (r * 45f) * PI / 180.0
            path.reset()
            path.moveTo(0f, 0f)
            path.lineTo((cos(a - 0.14) * s * 1.05f).toFloat(), (sin(a - 0.14) * s * 1.05f).toFloat())
            path.lineTo((cos(a + 0.14) * s * 1.05f).toFloat(), (sin(a + 0.14) * s * 1.05f).toFloat())
            path.close()
            canvas.drawPath(path, p)
        }
        canvas.restore()

        val pedY = cy + s * 0.44f
        p.shader = LinearGradient(cx - s * 0.5f, pedY, cx + s * 0.5f, pedY + s * 0.18f,
            intArrayOf(0xFF1E293B.toInt(), 0xFF334155.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(cx - s * 0.48f, pedY, cx + s * 0.48f, pedY + s * 0.17f)
        canvas.drawOval(rect, p)
        p.shader = null
        sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 2.2f
        canvas.drawOval(rect, sp)
    }

    private fun drawProductHero(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        type: PromoProductType,
        customBmp: Bitmap?,
        t: Float,
        onlineCategory: OnlinePromoCategory? = null,
        tf: Typeface = Typeface.DEFAULT_BOLD,
        preferRealPhotoCard: Boolean = false
    ) {
        if (onlineCategory != null && !preferRealPhotoCard) {
            OnlinePromo3DPackagingRenderer.drawCategoryMockup(
                canvas = canvas,
                category = onlineCategory,
                cx = cx,
                cy = cy,
                s = size,
                tf = tf,
                t = t,
                customProductBmp = customBmp,
                customLogoBmp = PromoAssetManager.getLogoBitmap()
            )
            return
        }
        val hoverY = sin(t * 2.8f) * size * 0.042f
        val tilt = sin(t * 1.8f) * 3.0f
        canvas.save()
        canvas.translate(cx, cy + hoverY)
        canvas.rotate(tilt)
        if (customBmp != null && !customBmp.isRecycled) {
            // Render user's real uploaded product photo inside glossy framed card!
            val half = size * 0.48f
            val aspect = customBmp.width.toFloat() / customBmp.height.coerceAtLeast(1).toFloat()
            val w = if (aspect >= 1f) half * 2f else half * 2f * aspect
            val h = if (aspect >= 1f) half * 2f / aspect else half * 2f
            rect.set(-w * 0.5f - 5f, -h * 0.5f - 5f, w * 0.5f + 5f, h * 0.5f + 5f)
            p.color = Color.WHITE
            canvas.drawRoundRect(rect, 14f, 14f, p)
            sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 2.6f
            canvas.drawRoundRect(rect, 14f, 14f, sp)
            srcRect.set(0, 0, customBmp.width, customBmp.height)
            rect.set(-w * 0.5f, -h * 0.5f, w * 0.5f, h * 0.5f)
            canvas.drawBitmap(customBmp, srcRect, rect, p)
        } else {
            drawProductIllustration(canvas, type, size, 0f, 0f)
        }
        canvas.restore()
    }

    private fun drawPillLabel(canvas: Canvas, cx: Float, top: Float, label: String, hex: Int, tf: Typeface) {
        p.typeface = tf; p.isFakeBoldText = true; p.textSize = 11.5f
        val tw = p.measureText(label) + 20f
        val th = 22f
        rect.set(cx - tw * 0.5f, top, cx + tw * 0.5f, top + th)
        p.color = hex
        canvas.drawRoundRect(rect, th * 0.5f, th * 0.5f, p)
        p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER
        canvas.drawText(label, cx, rect.centerY() + 4f, p)
    }

    private fun drawProductIllustration(canvas: Canvas, type: PromoProductType, s: Float, ox: Float, oy: Float) {
        canvas.save()
        canvas.translate(ox, oy)
        ink.strokeWidth = (s * 0.025f).coerceIn(1.6f, 3.8f)
        when (type) {
            PromoProductType.SKINCARE_COSMETIC -> {
                drawBox(canvas, -s * 0.17f, -s * 0.18f, s * 0.17f, s * 0.36f, s * 0.06f, type.primaryHex)
                drawBox(canvas, -s * 0.10f, -s * 0.34f, s * 0.10f, -s * 0.18f, s * 0.03f, 0xFFFACC15.toInt())
                drawBox(canvas, -s * 0.13f, -s * 0.02f, s * 0.13f, s * 0.22f, s * 0.03f, Color.WHITE)
            }
            PromoProductType.FASHION_APPAREL -> {
                drawBox(canvas, -s * 0.30f, -s * 0.22f, s * 0.30f, s * 0.30f, s * 0.05f, type.primaryHex)
                drawBox(canvas, -s * 0.32f, -s * 0.28f, s * 0.32f, -s * 0.12f, s * 0.04f, type.accentHex)
                p.color = Color.WHITE; canvas.drawRect(-s * 0.06f, -s * 0.28f, s * 0.06f, s * 0.30f, p)
            }
            PromoProductType.TECH_GADGET -> {
                drawBox(canvas, -s * 0.20f, -s * 0.34f, s * 0.14f, s * 0.34f, s * 0.05f, 0xFF0F172A.toInt())
                drawBox(canvas, -s * 0.16f, -s * 0.28f, s * 0.10f, s * 0.26f, s * 0.03f, 0xFF38BDF8.toInt())
                drawBox(canvas, s * 0.06f, -s * 0.06f, s * 0.30f, s * 0.22f, s * 0.06f, 0xFF1E293B.toInt())
                drawBox(canvas, s * 0.10f, -s * 0.02f, s * 0.26f, s * 0.18f, s * 0.04f, 0xFF10B981.toInt())
            }
            PromoProductType.FOOD_GROCERY -> {
                drawBox(canvas, -s * 0.22f, -s * 0.16f, s * 0.22f, s * 0.34f, s * 0.09f, 0xFFD97706.toInt())
                drawBox(canvas, -s * 0.18f, -s * 0.28f, s * 0.18f, -s * 0.14f, s * 0.04f, 0xFF92400E.toInt())
                drawBox(canvas, -s * 0.17f, 0f, s * 0.17f, s * 0.20f, s * 0.03f, 0xFFFEF3C7.toInt())
            }
            PromoProductType.HEALTH_CARE -> {
                drawBox(canvas, -s * 0.19f, -s * 0.16f, s * 0.19f, s * 0.34f, s * 0.06f, Color.WHITE)
                drawBox(canvas, -s * 0.14f, -s * 0.28f, s * 0.14f, -s * 0.14f, s * 0.04f, type.primaryHex)
                p.color = type.primaryHex
                canvas.drawRect(-s * 0.04f, -s * 0.02f, s * 0.04f, s * 0.20f, p)
                canvas.drawRect(-s * 0.11f, s * 0.05f, s * 0.11f, s * 0.13f, p)
            }
            PromoProductType.PREMIUM_BOX -> {
                drawBox(canvas, -s * 0.28f, -s * 0.16f, s * 0.28f, s * 0.32f, s * 0.05f, type.primaryHex)
                drawBox(canvas, -s * 0.31f, -s * 0.24f, s * 0.31f, -s * 0.08f, s * 0.04f, type.accentHex)
                p.color = 0xFFDC2626.toInt()
                canvas.drawRect(-s * 0.06f, -s * 0.24f, s * 0.06f, s * 0.32f, p)
                canvas.drawOval(RectF(-s * 0.20f, -s * 0.34f, 0f, -s * 0.22f), p)
                canvas.drawOval(RectF(0f, -s * 0.34f, s * 0.20f, -s * 0.22f), p)
            }
        }
        canvas.restore()
    }

    private fun drawBox(canvas: Canvas, l: Float, t: Float, r: Float, b: Float, cr: Float, color: Int) {
        rect.set(l, t, r, b)
        p.color = color
        canvas.drawRoundRect(rect, cr, cr, p)
        canvas.drawRoundRect(rect, cr, cr, ink)
    }
}
