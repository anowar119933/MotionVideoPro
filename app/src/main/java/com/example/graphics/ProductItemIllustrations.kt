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
import com.example.data.ProductCatalog.ProductItem
import com.example.data.ProductCatalog.ProductVisualShape
import kotlin.math.cos
import kotlin.math.sin

/**
 * 3D-feel vector illustrations and brand/monogram logo badges for all 48 grocery & homemade
 * product shapes in [ProductCatalog]. Uses bold ink outlines, specular highlights, and dynamic
 * packaging silhouettes so every item reads crisply at both hero and badge sizes.
 */
object ProductItemIllustrations {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val tmpRect = RectF()
    private val tmpPath = Path()

    fun drawProduct(
        canvas: Canvas,
        item: ProductItem,
        cx: Float,
        cy: Float,
        size: Float,
        tf: Typeface,
        t: Float = 0f
    ) {
        val bob = sin(t * 2.8f + item.key.hashCode() * 0.03f) * (size * 0.018f)
        val s = size.coerceAtLeast(24f)
        val ink = Color.rgb(18, 24, 38)
        val p1 = item.primaryHex
        val p2 = item.secondaryHex
        val acc = item.accentHex
        val inkW = (s * 0.032f).coerceIn(1.2f, 4.2f)

        canvas.save()
        canvas.translate(cx, cy + bob)

        // Ground shadow ellipse
        fill.shader = null
        fill.color = Color.argb(66, 0, 0, 0)
        tmpRect.set(-s * 0.34f, s * 0.36f, s * 0.34f, s * 0.45f)
        canvas.drawOval(tmpRect, fill)

        val badgeOffsetY = when (item.shape) {
            ProductVisualShape.RICE_SACK,
            ProductVisualShape.LENTIL_BAG,
            ProductVisualShape.FLOUR_GRAIN_PACK,
            ProductVisualShape.SPICE_POUCH -> drawBagOrSack(canvas, item.shape, s, p1, p2, acc, ink, inkW)

            ProductVisualShape.OIL_BOTTLE,
            ProductVisualShape.SODA_BOTTLE,
            ProductVisualShape.WATER_BOTTLE,
            ProductVisualShape.SAUCE_BOTTLE,
            ProductVisualShape.CLEANER_BOTTLE,
            ProductVisualShape.DISH_LIQUID,
            ProductVisualShape.COSMETIC_BOTTLE -> drawBottle(canvas, item.shape, s, p1, p2, acc, ink, inkW)

            ProductVisualShape.GHEE_JAR,
            ProductVisualShape.WHOLE_SPICE_JAR,
            ProductVisualShape.PASTE_JAR,
            ProductVisualShape.HEALTH_DRINK_JAR,
            ProductVisualShape.SPREAD_JAR,
            ProductVisualShape.PICKLE_JAR,
            ProductVisualShape.CREAM_JAR,
            ProductVisualShape.BABY_FOOD_JAR,
            ProductVisualShape.JAGGERY_POT -> drawJarOrPot(canvas, item.shape, s, p1, p2, acc, ink, inkW)

            ProductVisualShape.SALT_SUGAR_PACK,
            ProductVisualShape.MILK_PACK,
            ProductVisualShape.JUICE_CARTON,
            ProductVisualShape.TEA_COFFEE_PACK,
            ProductVisualShape.DETERGENT_BOX,
            ProductVisualShape.NOODLES_PACK,
            ProductVisualShape.BISCUIT_PACK,
            ProductVisualShape.CHIPS_BAG -> drawBoxOrPouch(canvas, item.shape, s, p1, p2, acc, ink, inkW)

            ProductVisualShape.BAKING_TIN,
            ProductVisualShape.CANNED_TIN,
            ProductVisualShape.COIL_SPRAY -> drawTinOrSpray(canvas, item.shape, s, p1, p2, acc, ink, inkW)

            ProductVisualShape.CHOCOLATE_BAR,
            ProductVisualShape.SOAP_BAR,
            ProductVisualShape.BREAD_LOAF,
            ProductVisualShape.ORAL_CARE,
            ProductVisualShape.GROOMING_PACK,
            ProductVisualShape.MEHEDI_CONE -> drawPersonalOrBakery(canvas, item.shape, s, p1, p2, acc, ink, inkW)

            ProductVisualShape.EGG_TRAY,
            ProductVisualShape.FRESH_VEG,
            ProductVisualShape.CAKE_DESSERT,
            ProductVisualShape.PITHA_SWEET,
            ProductVisualShape.FROZEN_SNACK -> drawFreshOrDessert(canvas, item.shape, s, p1, p2, acc, ink, inkW)

            ProductVisualShape.HOME_UTILITY,
            ProductVisualShape.HANDPAINTED_TEXTILE,
            ProductVisualShape.JEWELRY_CARD,
            ProductVisualShape.CRAFT_DECOR,
            ProductVisualShape.SCENTED_CANDLE,
            ProductVisualShape.GIFT_CARD_BOX -> drawCraftOrUtility(canvas, item.shape, s, p1, p2, acc, ink, inkW)
        }

        // Crisp product logo/monogram emblem centered on front label
        if (s >= 42f) {
            drawProductLogoBadge(
                canvas = canvas,
                item = item,
                cx = 0f,
                cy = badgeOffsetY,
                r = s * 0.145f,
                tf = tf
            )
        }

        canvas.restore()
    }

    /** Draws a sharp glossy circular logo emblem showing the product's short monogram tag. */
    fun drawProductLogoBadge(
        canvas: Canvas,
        item: ProductItem,
        cx: Float,
        cy: Float,
        r: Float,
        tf: Typeface
    ) {
        if (r < 6f) return
        fill.shader = RadialGradient(
            cx - r * 0.3f, cy - r * 0.3f, r * 1.4f,
            intArrayOf(lighten(item.accentHex, 0.35f), item.accentHex, darken(item.primaryHex, 0.25f)),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, r, fill)
        fill.shader = null

        stroke.color = Color.argb(235, 255, 255, 255)
        stroke.strokeWidth = (r * 0.16f).coerceIn(1f, 3f)
        canvas.drawCircle(cx, cy, r, stroke)

        val tag = item.logoTag.take(4)
        textPaint.typeface = tf
        textPaint.color = contrastInk(item.accentHex)
        textPaint.textSize = when {
            tag.length <= 2 -> r * 0.92f
            tag.length == 3 -> r * 0.72f
            else -> r * 0.58f
        }
        val fm = textPaint.fontMetrics
        val baseline = cy - (fm.ascent + fm.descent) * 0.5f
        canvas.drawText(tag, cx, baseline, textPaint)
    }

    private fun drawBagOrSack(
        canvas: Canvas,
        shape: ProductVisualShape,
        s: Float,
        p1: Int,
        p2: Int,
        acc: Int,
        ink: Int,
        inkW: Float
    ): Float {
        val w = if (shape == ProductVisualShape.RICE_SACK) s * 0.56f else s * 0.48f
        val h = s * 0.70f
        val top = -h * 0.46f
        val bot = h * 0.52f

        // Tied ears or crimp top
        tmpPath.reset()
        if (shape == ProductVisualShape.RICE_SACK) {
            tmpPath.moveTo(-w * 0.5f, top + h * 0.14f)
            tmpPath.quadTo(-w * 0.62f, top - h * 0.04f, -w * 0.34f, top)
            tmpPath.lineTo(w * 0.34f, top)
            tmpPath.quadTo(w * 0.62f, top - h * 0.04f, w * 0.5f, top + h * 0.14f)
            tmpPath.quadTo(w * 0.58f, bot * 0.25f, w * 0.48f, bot)
            tmpPath.quadTo(0f, bot + h * 0.07f, -w * 0.48f, bot)
            tmpPath.quadTo(-w * 0.58f, bot * 0.25f, -w * 0.5f, top + h * 0.14f)
        } else {
            tmpPath.moveTo(-w * 0.44f, top)
            tmpPath.lineTo(w * 0.44f, top)
            tmpPath.lineTo(w * 0.54f, bot - h * 0.04f)
            tmpPath.quadTo(w * 0.54f, bot + h * 0.05f, 0f, bot + h * 0.05f)
            tmpPath.quadTo(-w * 0.54f, bot + h * 0.05f, -w * 0.54f, bot - h * 0.04f)
        }
        tmpPath.close()

        fill.shader = LinearGradient(-w * 0.5f, top, w * 0.5f, bot, intArrayOf(lighten(p1, 0.18f), p1, darken(p2, 0.12f)), null, Shader.TileMode.CLAMP)
        canvas.drawPath(tmpPath, fill)
        fill.shader = null

        // Decorative bottom stripe / label band
        fill.color = withAlpha(p2, 235)
        tmpRect.set(-w * 0.45f, bot - h * 0.28f, w * 0.45f, bot - h * 0.08f)
        canvas.drawRoundRect(tmpRect, s * 0.04f, s * 0.04f, fill)

        // Small grain dots for rice/lentil packs
        if (shape == ProductVisualShape.RICE_SACK || shape == ProductVisualShape.LENTIL_BAG) {
            fill.color = withAlpha(acc, 210)
            for (i in -2..2) {
                canvas.drawCircle(i * s * 0.055f, bot - h * 0.18f, s * 0.018f, fill)
            }
        }

        // Top stitching / zipper
        stroke.color = Color.argb(190, 255, 255, 255)
        stroke.strokeWidth = inkW * 0.65f
        canvas.drawLine(-w * 0.36f, top + h * 0.10f, w * 0.36f, top + h * 0.10f, stroke)

        // Gloss highlight
        fill.color = Color.argb(62, 255, 255, 255)
        tmpRect.set(-w * 0.34f, top + h * 0.15f, -w * 0.18f, bot - h * 0.34f)
        canvas.drawRoundRect(tmpRect, s * 0.05f, s * 0.05f, fill)

        stroke.color = ink
        stroke.strokeWidth = inkW
        canvas.drawPath(tmpPath, stroke)
        return top + h * 0.45f
    }

    private fun drawBottle(
        canvas: Canvas,
        shape: ProductVisualShape,
        s: Float,
        p1: Int,
        p2: Int,
        acc: Int,
        ink: Int,
        inkW: Float
    ): Float {
        val w = when (shape) {
            ProductVisualShape.CLEANER_BOTTLE -> s * 0.44f
            ProductVisualShape.WATER_BOTTLE -> s * 0.34f
            ProductVisualShape.OIL_BOTTLE -> s * 0.42f
            else -> s * 0.38f
        }
        val capY = -s * 0.44f
        val shoulderY = -s * 0.17f
        val botY = s * 0.39f

        // Cap or pump nozzle
        fill.color = p2
        if (shape == ProductVisualShape.COSMETIC_BOTTLE || shape == ProductVisualShape.DISH_LIQUID) {
            tmpRect.set(-w * 0.22f, capY + s * 0.07f, w * 0.22f, shoulderY - s * 0.06f)
            canvas.drawRoundRect(tmpRect, s * 0.03f, s * 0.03f, fill)
            tmpRect.set(-w * 0.16f, capY, w * 0.32f, capY + s * 0.06f)
            canvas.drawRoundRect(tmpRect, s * 0.025f, s * 0.025f, fill)
            stroke.color = ink; stroke.strokeWidth = inkW * 0.85f
            canvas.drawRoundRect(tmpRect, s * 0.025f, s * 0.025f, stroke)
        } else {
            tmpRect.set(-w * 0.26f, capY, w * 0.26f, capY + s * 0.12f)
            canvas.drawRoundRect(tmpRect, s * 0.03f, s * 0.03f, fill)
            stroke.color = ink; stroke.strokeWidth = inkW * 0.85f
            canvas.drawRoundRect(tmpRect, s * 0.03f, s * 0.03f, stroke)
        }

        // Bottle silhouette
        tmpPath.reset()
        tmpPath.moveTo(-w * 0.19f, capY + s * 0.12f)
        tmpPath.lineTo(w * 0.19f, capY + s * 0.12f)
        if (shape == ProductVisualShape.CLEANER_BOTTLE) {
            // Angled toilet/floor cleaner neck
            tmpPath.quadTo(w * 0.48f, shoulderY, w * 0.50f, shoulderY + s * 0.16f)
            tmpPath.lineTo(w * 0.48f, botY - s * 0.05f)
        } else {
            tmpPath.quadTo(w * 0.52f, shoulderY - s * 0.02f, w * 0.50f, shoulderY + s * 0.12f)
            tmpPath.lineTo(w * 0.50f, botY - s * 0.05f)
        }
        tmpPath.quadTo(w * 0.50f, botY, w * 0.30f, botY)
        tmpPath.lineTo(-w * 0.30f, botY)
        tmpPath.quadTo(-w * 0.50f, botY, -w * 0.50f, botY - s * 0.05f)
        tmpPath.lineTo(-w * 0.50f, shoulderY + s * 0.12f)
        tmpPath.quadTo(-w * 0.52f, shoulderY - s * 0.02f, -w * 0.19f, capY + s * 0.12f)
        tmpPath.close()

        fill.shader = LinearGradient(-w * 0.5f, 0f, w * 0.5f, 0f, intArrayOf(darken(p1, 0.12f), lighten(p1, 0.25f), p1, darken(p1, 0.18f)), null, Shader.TileMode.CLAMP)
        canvas.drawPath(tmpPath, fill)
        fill.shader = null

        // Inner wrap label
        fill.color = withAlpha(lighten(acc, 0.4f), 225)
        tmpRect.set(-w * 0.48f, -s * 0.04f, w * 0.48f, s * 0.24f)
        canvas.drawRect(tmpRect, fill)

        // Side handle notch for oil jug
        if (shape == ProductVisualShape.OIL_BOTTLE) {
            fill.color = Color.argb(68, 255, 255, 255)
            tmpRect.set(w * 0.24f, -s * 0.14f, w * 0.36f, s * 0.04f)
            canvas.drawRoundRect(tmpRect, s * 0.04f, s * 0.04f, fill)
        }

        // Specular vertical shine
        fill.color = Color.argb(95, 255, 255, 255)
        tmpRect.set(-w * 0.34f, shoulderY + s * 0.06f, -w * 0.20f, botY - s * 0.08f)
        canvas.drawRoundRect(tmpRect, s * 0.05f, s * 0.05f, fill)

        stroke.color = ink
        stroke.strokeWidth = inkW
        canvas.drawPath(tmpPath, stroke)
        return s * 0.10f
    }

    private fun drawJarOrPot(
        canvas: Canvas,
        shape: ProductVisualShape,
        s: Float,
        p1: Int,
        p2: Int,
        acc: Int,
        ink: Int,
        inkW: Float
    ): Float {
        val w = if (shape == ProductVisualShape.CREAM_JAR) s * 0.56f else s * 0.48f
        val h = if (shape == ProductVisualShape.CREAM_JAR) s * 0.42f else s * 0.62f
        val top = -h * 0.42f
        val bot = s * 0.38f

        // Lid
        fill.shader = LinearGradient(-w * 0.4f, 0f, w * 0.4f, 0f, intArrayOf(darken(p2, 0.15f), lighten(p2, 0.25f), p2), null, Shader.TileMode.CLAMP)
        tmpRect.set(-w * 0.44f, top - s * 0.12f, w * 0.44f, top + s * 0.02f)
        canvas.drawRoundRect(tmpRect, s * 0.045f, s * 0.045f, fill)
        fill.shader = null
        stroke.color = ink; stroke.strokeWidth = inkW * 0.9f
        canvas.drawRoundRect(tmpRect, s * 0.045f, s * 0.045f, stroke)

        // Jar body
        val bodyRect = RectF(-w * 0.52f, top + s * 0.01f, w * 0.52f, bot)
        val rx = if (shape == ProductVisualShape.JAGGERY_POT) s * 0.22f else s * 0.11f
        fill.shader = LinearGradient(-w * 0.5f, 0f, w * 0.5f, 0f, intArrayOf(darken(p1, 0.12f), lighten(p1, 0.22f), p1, darken(p1, 0.2f)), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(bodyRect, rx, rx, fill)
        fill.shader = null

        // Front band label
        fill.color = withAlpha(lighten(acc, 0.38f), 232)
        tmpRect.set(-w * 0.48f, bodyRect.centerY() - h * 0.22f, w * 0.48f, bodyRect.centerY() + h * 0.26f)
        canvas.drawRoundRect(tmpRect, s * 0.04f, s * 0.04f, fill)

        // Gloss highlight
        fill.color = Color.argb(82, 255, 255, 255)
        tmpRect.set(-w * 0.37f, bodyRect.top + s * 0.04f, -w * 0.24f, bodyRect.bottom - s * 0.05f)
        canvas.drawRoundRect(tmpRect, s * 0.04f, s * 0.04f, fill)

        stroke.color = ink
        stroke.strokeWidth = inkW
        canvas.drawRoundRect(bodyRect, rx, rx, stroke)
        return bodyRect.centerY() + s * 0.01f
    }

    private fun drawBoxOrPouch(
        canvas: Canvas,
        shape: ProductVisualShape,
        s: Float,
        p1: Int,
        p2: Int,
        acc: Int,
        ink: Int,
        inkW: Float
    ): Float {
        val isWide = shape == ProductVisualShape.NOODLES_PACK || shape == ProductVisualShape.BISCUIT_PACK
        val w = if (isWide) s * 0.68f else s * 0.46f
        val h = if (isWide) s * 0.48f else s * 0.68f
        val top = -h * 0.48f
        val bot = top + h

        // Slight 3D top flap for cartons
        if (shape == ProductVisualShape.MILK_PACK || shape == ProductVisualShape.JUICE_CARTON || shape == ProductVisualShape.DETERGENT_BOX) {
            tmpPath.reset()
            tmpPath.moveTo(-w * 0.50f, top + s * 0.05f)
            tmpPath.lineTo(-w * 0.36f, top - s * 0.08f)
            tmpPath.lineTo(w * 0.52f, top - s * 0.08f)
            tmpPath.lineTo(w * 0.50f, top + s * 0.05f)
            tmpPath.close()
            fill.color = lighten(p1, 0.28f)
            canvas.drawPath(tmpPath, fill)
            stroke.color = ink; stroke.strokeWidth = inkW * 0.8f
            canvas.drawPath(tmpPath, stroke)
        }

        // Main box/pouch face
        val r = if (shape == ProductVisualShape.CHIPS_BAG || shape == ProductVisualShape.NOODLES_PACK) s * 0.06f else s * 0.07f
        tmpRect.set(-w * 0.5f, top, w * 0.5f, bot)
        fill.shader = LinearGradient(-w * 0.5f, top, w * 0.5f, bot, intArrayOf(lighten(p1, 0.16f), p1, darken(p2, 0.10f)), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(tmpRect, r, r, fill)
        fill.shader = null

        // Accent diagonal ribbon or bottom banner
        fill.color = withAlpha(p2, 235)
        tmpRect.set(-w * 0.48f, bot - h * 0.24f, w * 0.48f, bot - h * 0.04f)
        canvas.drawRoundRect(tmpRect, s * 0.03f, s * 0.03f, fill)

        // Small straw for juice carton
        if (shape == ProductVisualShape.JUICE_CARTON) {
            stroke.color = Color.WHITE
            stroke.strokeWidth = (s * 0.036f).coerceIn(2f, 5f)
            canvas.drawLine(w * 0.24f, top - s * 0.04f, w * 0.42f, top - s * 0.18f, stroke)
        }

        // Specular sheen
        fill.color = Color.argb(66, 255, 255, 255)
        tmpRect.set(-w * 0.42f, top + h * 0.08f, -w * 0.24f, bot - h * 0.26f)
        canvas.drawRoundRect(tmpRect, s * 0.04f, s * 0.04f, fill)

        stroke.color = ink
        stroke.strokeWidth = inkW
        tmpRect.set(-w * 0.5f, top, w * 0.5f, bot)
        canvas.drawRoundRect(tmpRect, r, r, stroke)
        return (top + bot) * 0.5f - h * 0.06f
    }

    private fun drawTinOrSpray(
        canvas: Canvas,
        shape: ProductVisualShape,
        s: Float,
        p1: Int,
        p2: Int,
        acc: Int,
        ink: Int,
        inkW: Float
    ): Float {
        val w = if (shape == ProductVisualShape.COIL_SPRAY) s * 0.34f else s * 0.48f
        val top = if (shape == ProductVisualShape.COIL_SPRAY) -s * 0.32f else -s * 0.28f
        val bot = s * 0.36f

        if (shape == ProductVisualShape.COIL_SPRAY) {
            // Aerosol nozzle dome
            fill.color = p2
            tmpRect.set(-w * 0.36f, top - s * 0.14f, w * 0.36f, top + s * 0.03f)
            canvas.drawRoundRect(tmpRect, s * 0.08f, s * 0.08f, fill)
            stroke.color = ink; stroke.strokeWidth = inkW * 0.85f
            canvas.drawRoundRect(tmpRect, s * 0.08f, s * 0.08f, stroke)
        }

        // Can body
        tmpRect.set(-w * 0.5f, top, w * 0.5f, bot)
        fill.shader = LinearGradient(-w * 0.5f, 0f, w * 0.5f, 0f, intArrayOf(darken(p1, 0.18f), lighten(p1, 0.26f), p1, darken(p1, 0.2f)), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(tmpRect, s * 0.06f, s * 0.06f, fill)
        fill.shader = null

        // Metal top & bottom rims
        fill.color = Color.rgb(220, 228, 236)
        tmpRect.set(-w * 0.52f, top - s * 0.03f, w * 0.52f, top + s * 0.05f)
        canvas.drawOval(tmpRect, fill)
        stroke.color = ink; stroke.strokeWidth = inkW * 0.8f
        canvas.drawOval(tmpRect, stroke)

        fill.color = withAlpha(acc, 220)
        tmpRect.set(-w * 0.48f, (top + bot) * 0.5f - s * 0.12f, w * 0.48f, (top + bot) * 0.5f + s * 0.14f)
        canvas.drawRect(tmpRect, fill)

        stroke.color = ink; stroke.strokeWidth = inkW
        tmpRect.set(-w * 0.5f, top, w * 0.5f, bot)
        canvas.drawRoundRect(tmpRect, s * 0.06f, s * 0.06f, stroke)
        return (top + bot) * 0.5f
    }

    private fun drawPersonalOrBakery(
        canvas: Canvas,
        shape: ProductVisualShape,
        s: Float,
        p1: Int,
        p2: Int,
        acc: Int,
        ink: Int,
        inkW: Float
    ): Float {
        return when (shape) {
            ProductVisualShape.MEHEDI_CONE -> {
                tmpPath.reset()
                tmpPath.moveTo(0f, -s * 0.42f)
                tmpPath.lineTo(s * 0.24f, s * 0.36f)
                tmpPath.quadTo(0f, s * 0.42f, -s * 0.24f, s * 0.36f)
                tmpPath.close()
                fill.shader = LinearGradient(-s * 0.22f, 0f, s * 0.22f, 0f, intArrayOf(darken(p1, 0.18f), lighten(p1, 0.2f), p2), null, Shader.TileMode.CLAMP)
                canvas.drawPath(tmpPath, fill); fill.shader = null
                stroke.color = ink; stroke.strokeWidth = inkW
                canvas.drawPath(tmpPath, stroke)
                s * 0.12f
            }
            ProductVisualShape.BREAD_LOAF -> {
                tmpRect.set(-s * 0.34f, -s * 0.16f, s * 0.34f, s * 0.34f)
                fill.shader = LinearGradient(0f, -s * 0.2f, 0f, s * 0.35f, intArrayOf(lighten(p1, 0.22f), p1, darken(p2, 0.15f)), null, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(tmpRect, s * 0.16f, s * 0.16f, fill); fill.shader = null
                stroke.color = ink; stroke.strokeWidth = inkW
                canvas.drawRoundRect(tmpRect, s * 0.16f, s * 0.16f, stroke)
                // Slice grooves
                stroke.color = withAlpha(darken(p2, 0.25f), 190)
                stroke.strokeWidth = inkW * 0.7f
                for (x in listOf(-0.14f, 0f, 0.14f)) {
                    canvas.drawLine(s * x, -s * 0.10f, s * x, s * 0.26f, stroke)
                }
                s * 0.10f
            }
            ProductVisualShape.ORAL_CARE -> {
                // Toothpaste tube
                tmpRect.set(-s * 0.38f, -s * 0.14f, s * 0.26f, s * 0.18f)
                fill.shader = LinearGradient(0f, -s * 0.15f, 0f, s * 0.18f, intArrayOf(lighten(p1, 0.2f), p1, darken(p2, 0.12f)), null, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(tmpRect, s * 0.08f, s * 0.08f, fill); fill.shader = null
                stroke.color = ink; stroke.strokeWidth = inkW
                canvas.drawRoundRect(tmpRect, s * 0.08f, s * 0.08f, stroke)
                fill.color = p2
                tmpRect.set(s * 0.25f, -s * 0.08f, s * 0.38f, s * 0.12f)
                canvas.drawRoundRect(tmpRect, s * 0.03f, s * 0.03f, fill)
                canvas.drawRoundRect(tmpRect, s * 0.03f, s * 0.03f, stroke)
                s * 0.02f
            }
            else -> {
                // Chocolate bar / soap bar / grooming pack
                val w = s * 0.62f
                val h = s * 0.42f
                tmpRect.set(-w * 0.5f, -h * 0.42f, w * 0.5f, h * 0.56f)
                fill.shader = LinearGradient(-w * 0.5f, -h * 0.4f, w * 0.5f, h * 0.5f, intArrayOf(lighten(p1, 0.2f), p1, darken(p2, 0.15f)), null, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(tmpRect, s * 0.11f, s * 0.11f, fill); fill.shader = null
                fill.color = withAlpha(acc, 220)
                tmpRect.set(-w * 0.42f, -h * 0.16f, w * 0.42f, h * 0.28f)
                canvas.drawRoundRect(tmpRect, s * 0.05f, s * 0.05f, fill)
                stroke.color = ink; stroke.strokeWidth = inkW
                tmpRect.set(-w * 0.5f, -h * 0.42f, w * 0.5f, h * 0.56f)
                canvas.drawRoundRect(tmpRect, s * 0.11f, s * 0.11f, stroke)
                h * 0.06f
            }
        }
    }

    private fun drawFreshOrDessert(
        canvas: Canvas,
        shape: ProductVisualShape,
        s: Float,
        p1: Int,
        p2: Int,
        acc: Int,
        ink: Int,
        inkW: Float
    ): Float {
        return when (shape) {
            ProductVisualShape.EGG_TRAY -> {
                tmpRect.set(-s * 0.36f, s * 0.02f, s * 0.36f, s * 0.32f)
                fill.color = Color.rgb(212, 198, 178)
                canvas.drawRoundRect(tmpRect, s * 0.06f, s * 0.06f, fill)
                stroke.color = ink; stroke.strokeWidth = inkW * 0.9f
                canvas.drawRoundRect(tmpRect, s * 0.06f, s * 0.06f, stroke)
                for (row in 0..1) {
                    for (col in -1..1) {
                        val ex = col * s * 0.20f
                        val ey = -s * 0.08f + row * s * 0.11f
                        fill.shader = RadialGradient(ex - s * 0.03f, ey - s * 0.04f, s * 0.14f, intArrayOf(lighten(p1, 0.32f), p1, p2), null, Shader.TileMode.CLAMP)
                        tmpRect.set(ex - s * 0.085f, ey - s * 0.11f, ex + s * 0.085f, ey + s * 0.11f)
                        canvas.drawOval(tmpRect, fill); fill.shader = null
                        stroke.color = ink; stroke.strokeWidth = inkW * 0.7f
                        canvas.drawOval(tmpRect, stroke)
                    }
                }
                s * 0.17f
            }
            ProductVisualShape.CAKE_DESSERT -> {
                // Tiered celebration cake with frosting wave
                tmpRect.set(-s * 0.32f, -s * 0.06f, s * 0.32f, s * 0.34f)
                fill.shader = LinearGradient(-s * 0.3f, 0f, s * 0.3f, 0f, intArrayOf(darken(p1, 0.12f), lighten(p1, 0.2f), p1), null, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(tmpRect, s * 0.08f, s * 0.08f, fill); fill.shader = null
                stroke.color = ink; stroke.strokeWidth = inkW
                canvas.drawRoundRect(tmpRect, s * 0.08f, s * 0.08f, stroke)
                // Top frosting & cherry
                fill.color = lighten(acc, 0.35f)
                tmpRect.set(-s * 0.33f, -s * 0.14f, s * 0.33f, s * 0.06f)
                canvas.drawRoundRect(tmpRect, s * 0.09f, s * 0.09f, fill)
                canvas.drawRoundRect(tmpRect, s * 0.09f, s * 0.09f, stroke)
                fill.color = Color.rgb(225, 29, 72)
                canvas.drawCircle(0f, -s * 0.22f, s * 0.08f, fill)
                canvas.drawCircle(0f, -s * 0.22f, s * 0.08f, stroke)
                s * 0.15f
            }
            else -> {
                // Fresh produce / pitha / frozen snack bowl/plate
                fill.shader = RadialGradient(-s * 0.08f, -s * 0.12f, s * 0.42f, intArrayOf(lighten(p1, 0.28f), p1, darken(p2, 0.16f)), null, Shader.TileMode.CLAMP)
                canvas.drawCircle(0f, 0f, s * 0.32f, fill); fill.shader = null
                stroke.color = ink; stroke.strokeWidth = inkW
                canvas.drawCircle(0f, 0f, s * 0.32f, stroke)
                // Leaf accent for fresh vegetables/fruits
                if (shape == ProductVisualShape.FRESH_VEG) {
                    fill.color = Color.rgb(34, 197, 94)
                    tmpPath.reset()
                    tmpPath.moveTo(0f, -s * 0.30f)
                    tmpPath.quadTo(s * 0.18f, -s * 0.48f, s * 0.24f, -s * 0.28f)
                    tmpPath.quadTo(s * 0.12f, -s * 0.22f, 0f, -s * 0.30f)
                    canvas.drawPath(tmpPath, fill)
                    canvas.drawPath(tmpPath, stroke)
                }
                s * 0.04f
            }
        }
    }

    private fun drawCraftOrUtility(
        canvas: Canvas,
        shape: ProductVisualShape,
        s: Float,
        p1: Int,
        p2: Int,
        acc: Int,
        ink: Int,
        inkW: Float
    ): Float {
        return when (shape) {
            ProductVisualShape.SCENTED_CANDLE -> {
                tmpRect.set(-s * 0.24f, -s * 0.08f, s * 0.24f, s * 0.36f)
                fill.shader = LinearGradient(-s * 0.24f, 0f, s * 0.24f, 0f, intArrayOf(darken(p1, 0.12f), lighten(p1, 0.25f), p2), null, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(tmpRect, s * 0.06f, s * 0.06f, fill); fill.shader = null
                stroke.color = ink; stroke.strokeWidth = inkW
                canvas.drawRoundRect(tmpRect, s * 0.06f, s * 0.06f, stroke)
                // Glowing flame
                fill.color = Color.rgb(254, 240, 138)
                tmpPath.reset()
                tmpPath.moveTo(0f, -s * 0.40f)
                tmpPath.quadTo(s * 0.12f, -s * 0.20f, 0f, -s * 0.12f)
                tmpPath.quadTo(-s * 0.12f, -s * 0.20f, 0f, -s * 0.40f)
                canvas.drawPath(tmpPath, fill)
                fill.color = Color.rgb(249, 115, 22)
                canvas.drawCircle(0f, -s * 0.19f, s * 0.04f, fill)
                s * 0.14f
            }
            ProductVisualShape.JEWELRY_CARD -> {
                // Backing card + hanging ring/earring ornament
                tmpRect.set(-s * 0.28f, -s * 0.30f, s * 0.28f, s * 0.34f)
                fill.shader = LinearGradient(0f, -s * 0.3f, 0f, s * 0.34f, intArrayOf(lighten(p1, 0.28f), p1, p2), null, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(tmpRect, s * 0.07f, s * 0.07f, fill); fill.shader = null
                stroke.color = ink; stroke.strokeWidth = inkW
                canvas.drawRoundRect(tmpRect, s * 0.07f, s * 0.07f, stroke)
                stroke.color = acc; stroke.strokeWidth = inkW * 1.4f
                canvas.drawCircle(0f, -s * 0.04f, s * 0.14f, stroke)
                s * 0.15f
            }
            ProductVisualShape.HANDPAINTED_TEXTILE -> {
                // Folded fabric swatch with ornamental border
                tmpRect.set(-s * 0.34f, -s * 0.24f, s * 0.34f, s * 0.32f)
                fill.shader = LinearGradient(-s * 0.34f, -s * 0.24f, s * 0.34f, s * 0.32f, intArrayOf(p1, lighten(p1, 0.15f), p2), null, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(tmpRect, s * 0.08f, s * 0.08f, fill); fill.shader = null
                stroke.color = withAlpha(acc, 240); stroke.strokeWidth = inkW * 0.9f
                tmpRect.set(-s * 0.26f, -s * 0.16f, s * 0.26f, s * 0.24f)
                canvas.drawRoundRect(tmpRect, s * 0.04f, s * 0.04f, stroke)
                stroke.color = ink; stroke.strokeWidth = inkW
                tmpRect.set(-s * 0.34f, -s * 0.24f, s * 0.34f, s * 0.32f)
                canvas.drawRoundRect(tmpRect, s * 0.08f, s * 0.08f, stroke)
                s * 0.04f
            }
            ProductVisualShape.GIFT_CARD_BOX -> {
                tmpRect.set(-s * 0.32f, -s * 0.22f, s * 0.32f, s * 0.34f)
                fill.color = p1
                canvas.drawRoundRect(tmpRect, s * 0.06f, s * 0.06f, fill)
                fill.color = acc
                canvas.drawRect(-s * 0.06f, -s * 0.22f, s * 0.06f, s * 0.34f, fill)
                canvas.drawRect(-s * 0.32f, s * 0.01f, s * 0.32f, s * 0.11f, fill)
                // Bow loops
                stroke.color = acc; stroke.strokeWidth = inkW * 1.4f
                canvas.drawCircle(-s * 0.10f, -s * 0.26f, s * 0.08f, stroke)
                canvas.drawCircle(s * 0.10f, -s * 0.26f, s * 0.08f, stroke)
                stroke.color = ink; stroke.strokeWidth = inkW
                canvas.drawRoundRect(tmpRect, s * 0.06f, s * 0.06f, stroke)
                s * 0.08f
            }
            else -> {
                // Craft decor / Home utility hexagon/medallion frame
                val r = s * 0.33f
                tmpPath.reset()
                for (i in 0..5) {
                    val a = Math.toRadians((i * 60 - 30).toDouble())
                    val px = (cos(a) * r).toFloat()
                    val py = (sin(a) * r).toFloat()
                    if (i == 0) tmpPath.moveTo(px, py) else tmpPath.lineTo(px, py)
                }
                tmpPath.close()
                fill.shader = LinearGradient(-r, -r, r, r, intArrayOf(lighten(p1, 0.2f), p1, p2), null, Shader.TileMode.CLAMP)
                canvas.drawPath(tmpPath, fill); fill.shader = null
                stroke.color = ink; stroke.strokeWidth = inkW
                canvas.drawPath(tmpPath, stroke)
                0f
            }
        }
    }

    private fun lighten(c: Int, amt: Float): Int {
        val r = (Color.red(c) + (255 - Color.red(c)) * amt).toInt().coerceIn(0, 255)
        val g = (Color.green(c) + (255 - Color.green(c)) * amt).toInt().coerceIn(0, 255)
        val b = (Color.blue(c) + (255 - Color.blue(c)) * amt).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun darken(c: Int, amt: Float): Int {
        val r = (Color.red(c) * (1f - amt)).toInt().coerceIn(0, 255)
        val g = (Color.green(c) * (1f - amt)).toInt().coerceIn(0, 255)
        val b = (Color.blue(c) * (1f - amt)).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun withAlpha(c: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(c), Color.green(c), Color.blue(c))

    private fun contrastInk(bg: Int): Int {
        val lum = 0.299 * Color.red(bg) + 0.587 * Color.green(bg) + 0.114 * Color.blue(bg)
        return if (lum > 155) Color.rgb(15, 23, 42) else Color.WHITE
    }
}
