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
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.MotionSlide
import com.example.data.ShopSceneSpec
import com.example.data.ShopScenesCatalog
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 100% offline procedural 3D-feel Canvas renderer for all 25 Bangladeshi shops & street carts.
 *
 * - Uses layered perspective shadows, specular highlights, warm/cool/golden/dusk/clinical
 *   lighting glows, animated steam/fans/lights/sparkles/water drops, and Bengali conjunct-safe
 *   signboards via StaticLayout.
 * - Reuses FullBodyCharacterRig.drawFullBody for all actors (dynamic script role binding).
 * - Identical output between live Compose preview & MP4 export via SlideCanvasRenderer.
 */
object ShopScenesRenderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val path = Path()

    fun renderFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface?,
        beat: Float,
        showCharacters: Boolean = true
    ) {
        val spec = ShopScenesCatalog.findById(slide.motionStyle)
            ?: ShopScenesCatalog.detectStrictMatch(slide.text, slide.settingDetails)
            ?: return
        renderShopPreview(
            canvas = canvas,
            width = width,
            height = height,
            spec = spec,
            headline = slide.headline.ifBlank { spec.titleBn },
            subtitle = slide.text,
            progress = progress,
            t = t,
            tf = tf,
            beat = beat,
            showCharacters = showCharacters,
            isCompactPreview = false
        )
    }

    fun renderShopPreview(
        canvas: Canvas,
        width: Int,
        height: Int,
        spec: ShopSceneSpec,
        headline: String,
        subtitle: String,
        progress: Float,
        t: Float,
        tf: Typeface?,
        beat: Float,
        showCharacters: Boolean = true,
        isCompactPreview: Boolean = true
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val portrait = h > w * 1.1f
        val unit = min(w, h)
        val floorY = if (portrait) h * 0.68f else h * 0.74f
        val subLower = "$headline $subtitle".lowercase()

        // Gentle cinematic breathing zoom (smooth ease-in-out feel)
        val camZoom = 1.0f + 0.020f * sin(t * 0.55f)
        canvas.save()
        canvas.translate(w * 0.5f, h * 0.5f)
        canvas.scale(camZoom, camZoom)
        canvas.translate(-w * 0.5f, -h * 0.5f)

        // 1. Background room / sky / street environment + lighting
        if (spec.number <= 15) {
            ShopInteriorsArt.drawShopInterior(canvas, w, h, floorY, spec, t, subLower, tf)
        } else {
            ShopCartsArt.drawShopOrCart(canvas, w, h, floorY, spec, t, subLower, tf)
        }

        // 2. Authentic Bengali signboard header (no trademarked brands)
        if (!isCompactPreview) {
            val boardY = if (portrait) h * 0.165f else h * 0.135f
            drawShopSignboard(canvas, w, boardY, unit, spec, t, tf)
        }

        // 3. Dynamic character cast reusing FullBodyCharacterRig (zero duplicates)
        if (showCharacters) {
            drawShopCast(canvas, w, h, floorY, spec, t, beat, portrait, subLower)
        }

        // 4. Foreground 3D-feel counter, cart body, glass showcase, or workbench
        if (spec.number <= 15) {
            ShopInteriorsArt.drawForegroundCounter(canvas, w, h, floorY, spec, t, subLower)
        } else {
            ShopCartsArt.drawForegroundOverlay(canvas, w, h, floorY, spec, t, subLower)
        }

        // 5. Ambient floating dust/steam/sparkle lighting particles
        drawLightingAtmosphere(canvas, w, h, floorY, spec, t, subLower)

        canvas.restore()

        // 6. Conjunct-safe Bengali overlays in safe zones
        if (!isCompactPreview) {
            drawSceneOverlayText(canvas, w, h, portrait, spec, headline, subtitle, progress, tf)
        } else {
            drawCompactBadge(canvas, w, h, spec, tf)
        }
    }

    private fun drawShopSignboard(
        canvas: Canvas,
        w: Float,
        topY: Float,
        unit: Float,
        spec: ShopSceneSpec,
        t: Float,
        tf: Typeface?
    ) {
        val boardW = (w * 0.62f).coerceAtMost(unit * 0.92f)
        val boardH = (unit * 0.085f).coerceAtLeast(38f)
        val left = (w - boardW) * 0.5f

        val (bgA, bgB, accentHex) = when (spec.sceneId) {
            "SHOP_GROCERY_01" -> Triple(0xFF065F46.toInt(), 0xFF064E3B.toInt(), 0xFFFDE047.toInt())
            "SHOP_VEGETABLE_02" -> Triple(0xFF15803D.toInt(), 0xFF14532D.toInt(), 0xFFBEF264.toInt())
            "SHOP_FISH_MEAT_03" -> Triple(0xFF0369A1.toInt(), 0xFF0C4A6E.toInt(), 0xFF7DD3FC.toInt())
            "SHOP_FRUIT_04" -> Triple(0xFFC2410C.toInt(), 0xFF7C2D12.toInt(), 0xFFFDE047.toInt())
            "SHOP_BAKERY_05" -> Triple(0xFF92400E.toInt(), 0xFF451A03.toInt(), 0xFFFCD34D.toInt())
            "SHOP_CLOTHING_06" -> Triple(0xFF7E22CE.toInt(), 0xFF4C1D95.toInt(), 0xFFF9A8D4.toInt())
            "SHOP_TAILOR_07" -> Triple(0xFF1D4ED8.toInt(), 0xFF1E3A8A.toInt(), 0xFF93C5FD.toInt())
            "SHOP_FOOTWEAR_08" -> Triple(0xFF374151.toInt(), 0xFF111827.toInt(), 0xFFFBBF24.toInt())
            "SHOP_JEWELRY_09" -> Triple(0xFF831843.toInt(), 0xFF500724.toInt(), 0xFFFDE047.toInt())
            "SHOP_MOBILE_10" -> Triple(0xFF0284C7.toInt(), 0xFF0F172A.toInt(), 0xFF38BDF8.toInt())
            "SHOP_STATIONERY_11" -> Triple(0xFF0F766E.toInt(), 0xFF134E4A.toInt(), 0xFF5EEAD4.toInt())
            "SHOP_ELECTRONICS_12" -> Triple(0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), 0xFF60A5FA.toInt())
            "SHOP_HOTEL_13" -> Triple(0xFFB91C1C.toInt(), 0xFF7F1D1D.toInt(), 0xFFFDE047.toInt())
            "SHOP_CAFE_14" -> Triple(0xFF451A03.toInt(), 0xFF1C1917.toInt(), 0xFFF59E0B.toInt())
            "SHOP_SWEETS_15" -> Triple(0xFFB45309.toInt(), 0xFF78350F.toInt(), 0xFFFEF08A.toInt())
            "SHOP_PHARMACY_16" -> Triple(0xFF047857.toInt(), 0xFF064E3B.toInt(), 0xFFFFFFFF.toInt())
            "SHOP_SALON_17" -> Triple(0xFF6D28D9.toInt(), 0xFF1E1B4B.toInt(), 0xFFE879F9.toInt())
            "SHOP_HARDWARE_18" -> Triple(0xFFD97706.toInt(), 0xFF78350F.toInt(), 0xFFFEF3C7.toInt())
            "SHOP_GARAGE_19" -> Triple(0xFF334155.toInt(), 0xFF0F172A.toInt(), 0xFFFB923C.toInt())
            "SHOP_AGRO_20" -> Triple(0xFF166534.toInt(), 0xFF14532D.toInt(), 0xFFFDE047.toInt())
            "CART_STREETFOOD_21" -> Triple(0xFFBE123C.toInt(), 0xFF881337.toInt(), 0xFFFDE047.toInt())
            "CART_TEASTALL_22" -> Triple(0xFF78350F.toInt(), 0xFF451A03.toInt(), 0xFFFCD34D.toInt())
            "CART_SEASONAL_23" -> Triple(0xFF0E7490.toInt(), 0xFF164E63.toInt(), 0xFFFEF08A.toInt())
            "CART_HAWKER_24" -> Triple(0xFF3730A3.toInt(), 0xFF1E1B4B.toInt(), 0xFF38BDF8.toInt())
            else -> Triple(0xFF57534E.toInt(), 0xFF292524.toInt(), 0xFFFBBF24.toInt())
        }

        // Drop shadow for 3D board depth
        paint.shader = null
        paint.color = 0x66000000.toInt()
        rect.set(left + 5f, topY + 6f, left + boardW + 5f, topY + boardH + 6f)
        canvas.drawRoundRect(rect, 14f, 14f, paint)

        // Hanging rods
        strokePaint.color = 0xFF475569.toInt()
        strokePaint.strokeWidth = 4f
        canvas.drawLine(left + boardW * 0.16f, topY - 26f, left + boardW * 0.16f, topY, strokePaint)
        canvas.drawLine(left + boardW * 0.84f, topY - 26f, left + boardW * 0.84f, topY, strokePaint)

        // Gradient board face
        rect.set(left, topY, left + boardW, topY + boardH)
        paint.shader = LinearGradient(left, topY, left, topY + boardH, bgA, bgB, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, 14f, 14f, paint)
        paint.shader = null

        // Subtle glowing neon/trim border
        val pulse = (0.78f + 0.22f * sin(t * 2.8f))
        strokePaint.color = Color.argb((pulse * 240).toInt(), Color.red(accentHex), Color.green(accentHex), Color.blue(accentHex))
        strokePaint.strokeWidth = 3.2f
        canvas.drawRoundRect(rect, 14f, 14f, strokePaint)

        // Signboard text
        textPaint.typeface = Typeface.create(tf ?: Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = (boardH * 0.44f).coerceAtLeast(16f)
        textPaint.color = accentHex
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.setShadowLayer(6f, 0f, 2f, 0xAA000000.toInt())
        canvas.drawText(spec.signageBn, w * 0.5f, rect.centerY() + textPaint.textSize * 0.34f, textPaint)
        textPaint.clearShadowLayer()
        textPaint.textAlign = Paint.Align.LEFT
    }

    private fun drawShopCast(
        canvas: Canvas,
        w: Float,
        h: Float,
        floorY: Float,
        spec: ShopSceneSpec,
        t: Float,
        beat: Float,
        portrait: Boolean,
        subLower: String
    ) {
        val unit = min(w, h)
        val matchedFromScript = FullBodyCharacterRig.matchAllRolesFromText(subLower)
            .map { it.id }
            .distinct()
        val combinedIds = (spec.roleIds + matchedFromScript).distinct().take(if (portrait) 3 else 4)
        val count = combinedIds.size.coerceAtLeast(1)
        val baseHeight = if (portrait) unit * 0.50f else unit * 0.48f

        val positions: List<Float> = when (count) {
            1 -> listOf(w * 0.50f)
            2 -> listOf(w * 0.34f, w * 0.68f)
            3 -> listOf(w * 0.24f, w * 0.51f, w * 0.77f)
            else -> listOf(w * 0.18f, w * 0.40f, w * 0.62f, w * 0.83f)
        }

        val shopkeeperExpr = when (spec.sceneId) {
            "SHOP_PHARMACY_16", "SHOP_MOBILE_10", "SHOP_TAILOR_07" -> CharacterExpression.SERIOUS
            "CART_STREETFOOD_21", "SHOP_SWEETS_15", "SHOP_CAFE_14", "SHOP_JEWELRY_09" -> CharacterExpression.HAPPY
            else -> CharacterExpression.EXPLAINING
        }

        for (i in 0 until count) {
            val role = FullBodyCharacterRig.findById(combinedIds[i])
            val cx = positions[i]
            val isSeller = i == 0
            // Slight elevation behind counter so seller torso rises cleanly above wooden/glass desk
            val sellerLift = if (isSeller && !spec.isStreetCart && spec.sceneId != "SHOP_GARAGE_19" && spec.sceneId != "SHOP_FOOTWEAR_08") {
                -unit * 0.045f
            } else 0f
            val cobblerCrouch = if (spec.sceneId == "CART_COBBLER_25" && isSeller) unit * 0.05f else 0f
            val pose = when {
                spec.sceneId == "CART_COBBLER_25" && isSeller -> CharacterPose.SITTING
                spec.sceneId == "CART_TEASTALL_22" && i == 1 -> CharacterPose.DRINKING_TEA
                spec.sceneId == "SHOP_CAFE_14" && i >= 1 -> CharacterPose.SITTING
                spec.sceneId == "SHOP_HOTEL_13" && i >= 2 -> CharacterPose.SITTING
                spec.sceneId == "SHOP_SALON_17" && i == 1 -> CharacterPose.SITTING
                spec.sceneId == "SHOP_FOOTWEAR_08" && i == 1 -> CharacterPose.SITTING
                spec.sceneId == "SHOP_STATIONERY_11" && isSeller -> CharacterPose.SITTING
                else -> CharacterPose.STANDING
            }
            val depthScale = if (isSeller) 1.0f else 0.96f
            val bobY = sin(t * 2.2f + i * 1.1f) * 2.5f
            // Soft contact shadow on floor
            paint.color = 0x44000000.toInt()
            canvas.drawOval(
                cx - baseHeight * 0.19f,
                floorY + cobblerCrouch - 10f,
                cx + baseHeight * 0.19f,
                floorY + cobblerCrouch + 14f,
                paint
            )
            FullBodyCharacterRig.drawFullBody(
                canvas = canvas,
                spec = role,
                cx = cx,
                cy = floorY + sellerLift + cobblerCrouch + bobY - baseHeight * depthScale * 0.48f,
                totalHeight = baseHeight * depthScale,
                t = t + i * 0.55f,
                beat = beat,
                expression = if (isSeller) shopkeeperExpr else CharacterExpression.HAPPY,
                isWalking = false,
                isSpeaking = isSeller,
                raisedGreetingHand = (spec.sceneId == "CART_HAWKER_24" || spec.sceneId == "SHOP_CLOTHING_06") && isSeller,
                pose = pose
            )
        }
    }

    private fun drawLightingAtmosphere(
        canvas: Canvas,
        w: Float,
        h: Float,
        floorY: Float,
        spec: ShopSceneSpec,
        t: Float,
        subLower: String
    ) {
        // Hanging overhead warm/cool light glow cone for realism
        val bulbColor = when (spec.sceneId) {
            "SHOP_MOBILE_10", "SHOP_PHARMACY_16", "SHOP_FISH_MEAT_03", "SHOP_ELECTRONICS_12" -> 0x267DD3FC
            "SHOP_CAFE_14", "SHOP_BAKERY_05", "SHOP_SWEETS_15", "SHOP_JEWELRY_09" -> 0x33FBBF24
            "SHOP_SALON_17" -> 0x2AE879F9
            "CART_STREETFOOD_21", "CART_TEASTALL_22", "CART_HAWKER_24" -> 0x36FDE047
            else -> 0x24FEF3C7
        }
        paint.shader = RadialGradient(
            w * 0.5f, h * 0.24f, min(w, h) * 0.65f,
            bulbColor, 0x00000000, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, floorY + h * 0.10f, paint)
        paint.shader = null

        // Sparkle glints for jewelry/electronics/sweets
        if (spec.sceneId == "SHOP_JEWELRY_09" || spec.sceneId == "SHOP_MOBILE_10" || spec.sceneId == "SHOP_SWEETS_15") {
            for (k in 0..5) {
                val phase = (t * 1.9f + k * 1.27f) % 3.14f
                val alpha = (sin(phase) * 230f).toInt().coerceIn(0, 230)
                val sx = w * (0.16f + (k * 0.135f) % 0.72f)
                val sy = floorY - min(w, h) * (0.06f + (k % 3) * 0.08f)
                val r = 4f + sin(phase) * 6f
                paint.color = Color.argb(alpha, 255, 251, 200)
                canvas.drawLine(sx - r, sy, sx + r, sy, paint)
                canvas.drawLine(sx, sy - r, sx, sy + r, paint)
                canvas.drawCircle(sx, sy, r * 0.28f, paint)
            }
        }

        // Animated rising steam for hot food shops/carts
        val needsSteam = spec.sceneId in setOf("SHOP_HOTEL_13", "SHOP_CAFE_14", "CART_STREETFOOD_21", "CART_TEASTALL_22") ||
            (spec.sceneId == "CART_SEASONAL_23" && !isSummerSharbat(subLower))
        if (needsSteam) {
            for (i in 0..5) {
                val p = ((t * 0.45f) + i * 0.17f) % 1f
                val sx = w * (0.28f + (i % 3) * 0.14f) + sin(t * 2f + i) * 14f
                val sy = floorY - min(w, h) * (0.14f + p * 0.28f)
                val alpha = ((1f - p) * 145f).toInt().coerceIn(0, 145)
                paint.color = Color.argb(alpha, 248, 250, 252)
                canvas.drawCircle(sx, sy, 10f + p * 22f, paint)
            }
        }
    }

    internal fun isSummerSharbat(subLower: String): Boolean =
        listOf("শরবত", "আখের রস", "লেবু", "গ্রীষ্ম", "গরম", "sugarcane", "sharbat", "juice", "lemon", "summer")
            .any { subLower.contains(it) }

    internal fun isCosmeticsMode(subLower: String): Boolean =
        listOf("কসমেটিক", "লিপস্টিক", "পারফিউম", "ক্রিম", "সাজগোজ", "প্রসাধনী", "cosmetic", "lipstick", "perfume", "makeup")
            .any { subLower.contains(it) }

    internal fun isMobileRepairMode(subLower: String): Boolean =
        listOf("সার্ভিসিং", "মেরামত", "নষ্ট", "সোল্ডার", "স্ক্রিন", "ডিসপ্লে", "repair", "servicing", "solder", "fix")
            .any { subLower.contains(it) }

    internal fun isFurnitureMode(subLower: String): Boolean =
        listOf("ফার্নিচার", "আসবাব", "খাট", "সোফা", "আলমারি", "কাঠ", "furniture", "bed", "sofa", "almirah", "wood")
            .any { subLower.contains(it) }

    internal fun isHawkerVeggieMode(subLower: String): Boolean =
        listOf("সবজি", "আলু", "পটল", "বেগুন", "ফল", "আম", "কলা", "veggie", "vegetable", "fruit")
            .any { subLower.contains(it) }

    private fun drawSceneOverlayText(
        canvas: Canvas,
        w: Float,
        h: Float,
        portrait: Boolean,
        spec: ShopSceneSpec,
        headline: String,
        subtitle: String,
        progress: Float,
        tf: Typeface?
    ) {
        val safeX = w * 0.055f
        val safeW = (w - safeX * 2f).toInt().coerceAtLeast(100)
        val alpha = (progress * 3.8f).coerceIn(0f, 1f)

        // Category badge + Scene ID pill
        val pillTop = if (portrait) h * 0.048f else h * 0.040f
        val pillText = "${spec.category.titleBn} • ${spec.sceneId}"
        textPaint.typeface = tf ?: Typeface.DEFAULT_BOLD
        textPaint.textSize = min(w, h) * 0.026f
        val pillW = textPaint.measureText(pillText) + 34f
        val pillH = textPaint.textSize * 1.95f
        rect.set(safeX, pillTop, safeX + pillW, pillTop + pillH)
        paint.color = Color.argb((alpha * 225).toInt(), 11, 16, 32)
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, paint)
        strokePaint.color = Color.argb((alpha * 130).toInt(), 251, 191, 36)
        strokePaint.strokeWidth = 2f
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, strokePaint)
        textPaint.color = Color.argb((alpha * 255).toInt(), 251, 191, 36)
        canvas.drawText(pillText, rect.left + 17f, rect.centerY() + textPaint.textSize * 0.34f, textPaint)

        // Conjunct-safe headline
        textPaint.typeface = Typeface.create(tf ?: Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = if (portrait) w * 0.056f else h * 0.058f
        textPaint.color = Color.argb((alpha * 255).toInt(), 248, 250, 252)
        textPaint.setShadowLayer(12f, 0f, 4f, Color.argb((alpha * 190).toInt(), 0, 0, 0))
        val headLayout = StaticLayout.Builder
            .obtain(headline, 0, headline.length, textPaint, safeW)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate(safeX, pillTop + pillH + 10f)
        headLayout.draw(canvas)
        canvas.restore()
        textPaint.clearShadowLayer()

        // Frosted glass subtitle card at bottom safe zone
        if (subtitle.isNotBlank()) {
            val subSize = if (portrait) w * 0.036f else h * 0.041f
            textPaint.typeface = tf ?: Typeface.DEFAULT
            textPaint.textSize = subSize
            textPaint.color = Color.argb((alpha * 255).toInt(), 248, 250, 252)
            val padH = 26f
            val padV = 18f
            val subLayout = StaticLayout.Builder
                .obtain(subtitle, 0, subtitle.length, textPaint, (safeW - padH * 2).toInt().coerceAtLeast(80))
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setMaxLines(3)
                .build()
            val cardH = subLayout.height + padV * 2
            val cardBottom = h * 0.945f
            rect.set(safeX, cardBottom - cardH, w - safeX, cardBottom)
            paint.color = Color.argb((alpha * 212).toInt(), 11, 15, 29)
            canvas.drawRoundRect(rect, 22f, 22f, paint)
            strokePaint.color = Color.argb((alpha * 70).toInt(), 255, 255, 255)
            strokePaint.strokeWidth = 2f
            canvas.drawRoundRect(rect, 22f, 22f, strokePaint)
            canvas.save()
            canvas.translate(rect.left + padH, rect.top + padV)
            subLayout.draw(canvas)
            canvas.restore()
        }
    }

    private fun drawCompactBadge(canvas: Canvas, w: Float, h: Float, spec: ShopSceneSpec, tf: Typeface?) {
        val label = "${spec.number}. ${spec.signageBn}"
        textPaint.typeface = tf ?: Typeface.DEFAULT_BOLD
        textPaint.textSize = min(w, h) * 0.068f
        textPaint.color = 0xFFFDE047.toInt()
        val bw = textPaint.measureText(label) + 26f
        val bh = textPaint.textSize * 1.8f
        rect.set(12f, 12f, 12f + bw, 12f + bh)
        paint.color = 0xD40D1126.toInt()
        canvas.drawRoundRect(rect, bh * 0.5f, bh * 0.5f, paint)
        canvas.drawText(label, rect.left + 13f, rect.centerY() + textPaint.textSize * 0.34f, textPaint)
    }

    internal fun drawWallShelves(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float, rows: Int, shelfColor: Int) {
        val h = bottom - top
        paint.color = Color.argb(65, 0, 0, 0)
        canvas.drawRoundRect(left + 6f, top + 6f, right + 6f, bottom + 6f, 10f, 10f, paint)
        paint.color = shelfColor
        canvas.drawRoundRect(left, top, right, bottom, 10f, 10f, paint)
        val step = h / rows
        for (r in 1..rows) {
            val y = top + r * step
            paint.color = Color.argb(90, 0, 0, 0)
            canvas.drawRect(left + 4f, y - 4f, right - 4f, y + 4f, paint)
            paint.color = 0xFFCBD5E1.toInt()
            canvas.drawRect(left + 2f, y - 7f, right - 2f, y - 2f, paint)
        }
    }

    internal fun draw3DCounter(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        topColor: Int,
        frontColor: Int,
        glass: Boolean = false
    ) {
        val topH = (bottom - top) * 0.24f
        // Ground shadow
        paint.color = 0x55000000.toInt()
        canvas.drawRoundRect(left + 8f, bottom - 6f, right + 10f, bottom + 14f, 10f, 10f, paint)
        // Top bevel face
        paint.shader = LinearGradient(left, top, right, top + topH, topColor, darken(topColor, 0.85f), Shader.TileMode.CLAMP)
        path.reset()
        path.moveTo(left + 12f, top)
        path.lineTo(right - 12f, top)
        path.lineTo(right, top + topH)
        path.lineTo(left, top + topH)
        path.close()
        canvas.drawPath(path, paint)
        paint.shader = null
        // Front face
        paint.shader = LinearGradient(left, top + topH, left, bottom, frontColor, darken(frontColor, 0.72f), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(left, top + topH, right, bottom, 8f, 8f, paint)
        paint.shader = null
        // Optional glass reflection stripe
        if (glass) {
            paint.color = 0x38FFFFFF
            canvas.drawRect(left + 16f, top + topH + 8f, right - 16f, top + topH + 22f, paint)
            strokePaint.color = 0x88E0F2FE.toInt()
            strokePaint.strokeWidth = 3f
            canvas.drawRoundRect(left + 4f, top + topH + 4f, right - 4f, bottom - 4f, 6f, 6f, strokePaint)
        }
    }

    internal fun drawHangingBulb(canvas: Canvas, cx: Float, topY: Float, dropY: Float, color: Int, t: Float) {
        val sway = sin(t * 1.4f + cx * 0.01f) * 5f
        strokePaint.color = 0xFF1F2937.toInt()
        strokePaint.strokeWidth = 3f
        canvas.drawLine(cx, topY, cx + sway, dropY, strokePaint)
        paint.shader = RadialGradient(cx + sway, dropY + 8f, 44f, Color.argb(110, Color.red(color), Color.green(color), Color.blue(color)), 0x00000000, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx + sway, dropY + 8f, 44f, paint)
        paint.shader = null
        paint.color = color
        canvas.drawCircle(cx + sway, dropY + 6f, 10f, paint)
    }

    internal fun drawSpinningWheel(canvas: Canvas, cx: Float, cy: Float, r: Float, t: Float) {
        paint.color = 0xFF0F172A.toInt()
        canvas.drawCircle(cx, cy, r, paint)
        paint.color = 0xFF94A3B8.toInt()
        canvas.drawCircle(cx, cy, r * 0.56f, paint)
        strokePaint.color = 0xFF334155.toInt()
        strokePaint.strokeWidth = 3f
        for (i in 0..3) {
            val a = t * 1.8f + i * Math.PI.toFloat() * 0.25f
            canvas.drawLine(cx + cos(a) * r * 0.52f, cy + sin(a) * r * 0.52f, cx - cos(a) * r * 0.52f, cy - sin(a) * r * 0.52f, strokePaint)
        }
        paint.color = 0xFF0F172A.toInt()
        canvas.drawCircle(cx, cy, r * 0.14f, paint)
    }

    internal fun darken(color: Int, factor: Float): Int = Color.rgb(
        (Color.red(color) * factor).toInt().coerceIn(0, 255),
        (Color.green(color) * factor).toInt().coerceIn(0, 255),
        (Color.blue(color) * factor).toInt().coerceIn(0, 255)
    )
}
