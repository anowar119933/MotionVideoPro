package com.example.graphics

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.OnlinePromoCategory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Section 13: 3D-feel Vector Packaging, Boxes & Icons Renderer for all 14 Online Promotion Categories.
 * Features **3D Mockup Mapping**: if the user uploaded a real Product Image or Brand Logo via
 * Android Photo Picker, it automatically wraps onto the front face of the 3D jar, box, shirt,
 * phone screen, or poster frame!
 */
object OnlinePromo3DPackagingRenderer {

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
    private val rect = RectF()
    private val srcRect = Rect()
    private val path = Path()

    fun drawCategoryMockup(
        canvas: Canvas,
        category: OnlinePromoCategory,
        cx: Float,
        cy: Float,
        s: Float,
        tf: Typeface,
        t: Float,
        customProductBmp: Bitmap? = null,
        customLogoBmp: Bitmap? = null
    ) {
        val hoverY = sin(t * 2.7f) * s * 0.036f
        val tilt = sin(t * 1.6f) * 2.8f
        ink.strokeWidth = (s * 0.022f).coerceIn(1.5f, 3.4f)

        canvas.save()
        canvas.translate(cx, cy + hoverY)
        canvas.rotate(tilt)

        when (category) {
            OnlinePromoCategory.HERBAL_HEALTH -> {
                // Premium Green/Gold Herbal Jar + Leaf + 100% Natural seal
                drawShadedBox(-s * 0.24f, -s * 0.14f, s * 0.24f, s * 0.34f, s * 0.07f, 0xFF15803D.toInt(), canvas)
                drawShadedBox(-s * 0.18f, -s * 0.27f, s * 0.18f, -s * 0.12f, s * 0.04f, 0xFFFACC15.toInt(), canvas)
                drawLabelSurface(canvas, RectF(-s * 0.18f, -s * 0.04f, s * 0.18f, s * 0.24f), customProductBmp, customLogoBmp, "100% NATURAL", 0xFF064E3B.toInt(), tf)
                // Green botanical leaf beside jar
                p.color = 0xFF4ADE80.toInt()
                path.reset(); path.moveTo(s * 0.22f, s * 0.22f)
                path.quadTo(s * 0.42f, s * 0.02f, s * 0.34f, -s * 0.16f)
                path.quadTo(s * 0.14f, s * 0.02f, s * 0.22f, s * 0.22f); path.close()
                canvas.drawPath(path, p); canvas.drawPath(path, ink)
            }
            OnlinePromoCategory.COSMETICS_BEAUTY -> {
                // Luxury Serum Dropper + Cream Jar + Gloss sparkle
                drawShadedBox(-s * 0.26f, -s * 0.16f, s * 0.02f, s * 0.34f, s * 0.06f, 0xFFEC4899.toInt(), canvas)
                drawShadedBox(-s * 0.18f, -s * 0.34f, -s * 0.06f, -s * 0.16f, s * 0.03f, 0xFFFACC15.toInt(), canvas)
                drawShadedBox(s * 0.04f, s * 0.02f, s * 0.32f, s * 0.34f, s * 0.05f, 0xFFFCE7F3.toInt(), canvas)
                drawShadedBox(s * 0.02f, -s * 0.06f, s * 0.34f, s * 0.04f, s * 0.03f, 0xFFBE185D.toInt(), canvas)
                drawLabelSurface(canvas, RectF(-s * 0.22f, -s * 0.04f, -s * 0.02f, s * 0.24f), customProductBmp, customLogoBmp, "GLOW", 0xFF831843.toInt(), tf)
            }
            OnlinePromoCategory.ORGANIC_FOOD -> {
                // Golden Ghee Jar + Organic Oil Bottle
                drawShadedBox(-s * 0.24f, -s * 0.12f, s * 0.16f, s * 0.34f, s * 0.09f, 0xFFD97706.toInt(), canvas)
                drawShadedBox(-s * 0.18f, -s * 0.24f, s * 0.10f, -s * 0.10f, s * 0.03f, 0xFF92400E.toInt(), canvas)
                drawShadedBox(s * 0.14f, -s * 0.08f, s * 0.32f, s * 0.34f, s * 0.04f, 0xFFFACC15.toInt(), canvas)
                drawLabelSurface(canvas, RectF(-s * 0.19f, 0f, s * 0.11f, s * 0.24f), customProductBmp, customLogoBmp, "খাঁটি", 0xFF78350F.toInt(), tf)
            }
            OnlinePromoCategory.RESTAURANT_FASTFOOD -> {
                // Kacchi Biryani Handi Pot + Steam + Burger badge
                rect.set(-s * 0.30f, -s * 0.04f, s * 0.30f, s * 0.32f)
                p.color = 0xFFDC2626.toInt(); canvas.drawOval(rect, p); canvas.drawOval(rect, ink)
                drawShadedBox(-s * 0.24f, -s * 0.14f, s * 0.24f, -s * 0.02f, s * 0.04f, 0xFFFACC15.toInt(), canvas)
                drawLabelSurface(canvas, RectF(-s * 0.16f, s * 0.04f, s * 0.16f, s * 0.24f), customProductBmp, customLogoBmp, "HOT", 0xFF991B1B.toInt(), tf)
                sp.color = 0xDDFFFFFF.toInt(); sp.strokeWidth = 3f
                val sw = sin(t * 4f) * s * 0.04f
                canvas.drawLine(-s * 0.10f, -s * 0.18f, -s * 0.10f + sw, -s * 0.34f, sp)
                canvas.drawLine(s * 0.06f, -s * 0.18f, s * 0.06f - sw, -s * 0.36f, sp)
            }
            OnlinePromoCategory.CLOTHING_FASHION -> {
                // Hanger + Folded Boutique Saree/Panjabi Box with Mockup Window
                sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 3.5f
                canvas.drawArc(RectF(-s * 0.06f, -s * 0.38f, s * 0.06f, -s * 0.26f), 180f, 180f, false, sp)
                canvas.drawLine(0f, -s * 0.26f, -s * 0.24f, -s * 0.14f, sp)
                canvas.drawLine(0f, -s * 0.26f, s * 0.24f, -s * 0.14f, sp)
                drawShadedBox(-s * 0.30f, -s * 0.16f, s * 0.30f, s * 0.32f, s * 0.05f, 0xFF7C3AED.toInt(), canvas)
                drawLabelSurface(canvas, RectF(-s * 0.22f, -s * 0.06f, s * 0.22f, s * 0.22f), customProductBmp, customLogoBmp, "NEW", 0xFF4C1D95.toInt(), tf)
            }
            OnlinePromoCategory.GADGETS_ELECTRONICS -> {
                // Smartphone Box + Floating Smartwatch
                drawShadedBox(-s * 0.26f, -s * 0.30f, s * 0.12f, s * 0.32f, s * 0.05f, 0xFF0F172A.toInt(), canvas)
                drawLabelSurface(canvas, RectF(-s * 0.21f, -s * 0.22f, s * 0.07f, s * 0.22f), customProductBmp, customLogoBmp, "PRO", 0xFF0284C7.toInt(), tf)
                drawShadedBox(s * 0.10f, -s * 0.04f, s * 0.34f, s * 0.24f, s * 0.06f, 0xFF1E293B.toInt(), canvas)
                drawShadedBox(s * 0.14f, 0f, s * 0.30f, s * 0.20f, s * 0.04f, 0xFF38BDF8.toInt(), canvas)
            }
            OnlinePromoCategory.FURNITURE_DECOR -> {
                // Modern Luxury Sofa Set silhouette with plush gold cushions
                drawShadedBox(-s * 0.34f, -s * 0.08f, s * 0.34f, s * 0.18f, s * 0.06f, 0xFF92400E.toInt(), canvas)
                drawShadedBox(-s * 0.38f, s * 0.06f, s * 0.38f, s * 0.28f, s * 0.05f, 0xFFD97706.toInt(), canvas)
                drawShadedBox(-s * 0.26f, -s * 0.02f, -s * 0.04f, s * 0.14f, s * 0.04f, 0xFFFDE68A.toInt(), canvas)
                drawShadedBox(s * 0.04f, -s * 0.02f, s * 0.26f, s * 0.14f, s * 0.04f, 0xFFFDE68A.toInt(), canvas)
                drawLabelSurface(canvas, RectF(-s * 0.16f, s * 0.10f, s * 0.16f, s * 0.25f), customProductBmp, customLogoBmp, "VIP", 0xFF78350F.toInt(), tf)
            }
            OnlinePromoCategory.ONLINE_COURSES -> {
                // Open Laptop + Graduation Cap + Floating "$" badge
                drawShadedBox(-s * 0.30f, -s * 0.16f, s * 0.30f, s * 0.22f, s * 0.04f, 0xFF1E293B.toInt(), canvas)
                drawLabelSurface(canvas, RectF(-s * 0.24f, -s * 0.10f, s * 0.24f, s * 0.16f), customProductBmp, customLogoBmp, "COURSE", 0xFF4F46E5.toInt(), tf)
                drawShadedBox(-s * 0.36f, s * 0.20f, s * 0.36f, s * 0.28f, s * 0.03f, 0xFF94A3B8.toInt(), canvas)
                p.color = 0xFF16A34A.toInt(); canvas.drawCircle(s * 0.28f, -s * 0.24f, s * 0.12f, p)
                p.color = Color.WHITE; p.typeface = tf; p.isFakeBoldText = true; p.textSize = s * 0.15f; p.textAlign = Paint.Align.CENTER
                canvas.drawText("$", s * 0.28f, -s * 0.19f, p)
            }
            OnlinePromoCategory.WEBSITE_APP_TECH -> {
                // 3D Browser Window + Smartphone frame
                drawShadedBox(-s * 0.34f, -s * 0.24f, s * 0.26f, s * 0.24f, s * 0.05f, 0xFF0F172A.toInt(), canvas)
                drawShadedBox(-s * 0.34f, -s * 0.24f, s * 0.26f, -s * 0.14f, s * 0.04f, 0xFF0EA5E9.toInt(), canvas)
                drawLabelSurface(canvas, RectF(-s * 0.28f, -s * 0.10f, s * 0.18f, s * 0.18f), customProductBmp, customLogoBmp, "APP / WEB", 0xFF0369A1.toInt(), tf)
                drawShadedBox(s * 0.10f, -s * 0.06f, s * 0.36f, s * 0.34f, s * 0.05f, 0xFF1E293B.toInt(), canvas)
                p.color = 0xFF4ADE80.toInt(); canvas.drawCircle(s * 0.23f, s * 0.14f, s * 0.07f, p)
            }
            OnlinePromoCategory.GAMING_ENTERTAINMENT -> {
                // Neon Gamepad Controller + Golden Trophy Crown
                drawShadedBox(-s * 0.36f, -s * 0.06f, s * 0.36f, s * 0.24f, s * 0.14f, 0xFF581C87.toInt(), canvas)
                p.color = 0xFF22D3EE.toInt(); canvas.drawCircle(-s * 0.18f, s * 0.09f, s * 0.07f, p)
                p.color = 0xFFFACC15.toInt(); canvas.drawCircle(s * 0.16f, s * 0.05f, s * 0.04f, p)
                p.color = 0xFFEF4444.toInt(); canvas.drawCircle(s * 0.24f, s * 0.12f, s * 0.04f, p)
                // Golden crown hovering above controller
                path.reset(); path.moveTo(-s * 0.18f, -s * 0.12f); path.lineTo(-s * 0.22f, -s * 0.30f)
                path.lineTo(-s * 0.08f, -s * 0.20f); path.lineTo(0f, -s * 0.36f)
                path.lineTo(s * 0.08f, -s * 0.20f); path.lineTo(s * 0.22f, -s * 0.30f)
                path.lineTo(s * 0.18f, -s * 0.12f); path.close()
                p.color = 0xFFFACC15.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
            }
            OnlinePromoCategory.CREATOR_PAGE_BRANDING -> {
                // YouTube Play + Facebook Follow + Blue Verified Badge
                drawShadedBox(-s * 0.32f, -s * 0.18f, s * 0.08f, s * 0.16f, s * 0.07f, 0xFFDC2626.toInt(), canvas)
                path.reset(); path.moveTo(-s * 0.16f, -s * 0.08f); path.lineTo(-s * 0.16f, s * 0.06f); path.lineTo(-s * 0.04f, -s * 0.01f); path.close()
                p.color = Color.WHITE; canvas.drawPath(path, p)
                p.color = 0xFF1877F2.toInt(); canvas.drawCircle(s * 0.18f, s * 0.04f, s * 0.18f, p); canvas.drawCircle(s * 0.18f, s * 0.04f, s * 0.18f, ink)
                p.color = Color.WHITE; p.typeface = tf; p.isFakeBoldText = true; p.textSize = s * 0.20f; p.textAlign = Paint.Align.CENTER
                canvas.drawText("✓", s * 0.18f, s * 0.11f, p)
                drawLabelSurface(canvas, RectF(-s * 0.24f, s * 0.20f, s * 0.24f, s * 0.34f), null, customLogoBmp, "FOLLOW", 0xFF0F172A.toInt(), tf)
            }
            OnlinePromoCategory.LOCAL_BUSINESS_SHOP -> {
                // Shopfront Awning + Location Pin + Ribbon
                drawShadedBox(-s * 0.32f, -s * 0.12f, s * 0.32f, s * 0.32f, s * 0.04f, 0xFF0D9488.toInt(), canvas)
                drawShadedBox(-s * 0.36f, -s * 0.24f, s * 0.36f, -s * 0.08f, s * 0.04f, 0xFFFACC15.toInt(), canvas)
                drawLabelSurface(canvas, RectF(-s * 0.22f, -s * 0.02f, s * 0.22f, s * 0.22f), customProductBmp, customLogoBmp, "OPEN", 0xFF115E59.toInt(), tf)
                p.color = 0xFFEF4444.toInt(); canvas.drawCircle(s * 0.26f, -s * 0.26f, s * 0.11f, p)
                p.color = Color.WHITE; canvas.drawCircle(s * 0.26f, -s * 0.26f, s * 0.04f, p)
            }
            OnlinePromoCategory.ELECTION_CAMPAIGN -> {
                // Ballot Box + Election Symbol Placeholder Frame + Garland
                drawShadedBox(-s * 0.28f, -s * 0.12f, s * 0.28f, s * 0.32f, s * 0.04f, 0xFF059669.toInt(), canvas)
                drawShadedBox(-s * 0.16f, -s * 0.32f, s * 0.16f, -s * 0.08f, s * 0.02f, Color.WHITE, canvas)
                drawLabelSurface(canvas, RectF(-s * 0.20f, -s * 0.02f, s * 0.20f, s * 0.22f), customProductBmp, customLogoBmp, "প্রতীক", 0xFF064E3B.toInt(), tf)
            }
            OnlinePromoCategory.REAL_ESTATE_TRAVEL -> {
                // Modern Tower Building + Airplane silhouette
                drawShadedBox(-s * 0.30f, -s * 0.28f, s * 0.08f, s * 0.32f, s * 0.03f, 0xFF0369A1.toInt(), canvas)
                drawShadedBox(-s * 0.04f, -s * 0.08f, s * 0.32f, s * 0.32f, s * 0.03f, 0xFF0284C7.toInt(), canvas)
                drawLabelSurface(canvas, RectF(-s * 0.24f, -s * 0.16f, s * 0.02f, s * 0.16f), customProductBmp, customLogoBmp, "FLAT", 0xFF0C4A6E.toInt(), tf)
                p.color = 0xFFFDE047.toInt()
                path.reset(); path.moveTo(s * 0.06f, -s * 0.28f); path.lineTo(s * 0.36f, -s * 0.34f); path.lineTo(s * 0.20f, -s * 0.20f); path.close()
                canvas.drawPath(path, p); canvas.drawPath(path, ink)
            }
        }

        canvas.restore()
    }

    private fun drawShadedBox(l: Float, t: Float, r: Float, b: Float, cr: Float, color: Int, canvas: Canvas) {
        rect.set(l, t, r, b)
        p.shader = LinearGradient(l, t, r, b, intArrayOf(lighten(color), color, darken(color)), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, cr, cr, p)
        p.shader = null
        canvas.drawRoundRect(rect, cr, cr, ink)
    }

    private fun drawLabelSurface(
        canvas: Canvas,
        area: RectF,
        productBmp: Bitmap?,
        logoBmp: Bitmap?,
        fallbackText: String,
        bgHex: Int,
        tf: Typeface
    ) {
        val mappedBmp = productBmp?.takeIf { !it.isRecycled } ?: logoBmp?.takeIf { !it.isRecycled }
        if (mappedBmp != null) {
            p.color = Color.WHITE
            canvas.drawRoundRect(area, 8f, 8f, p)
            srcRect.set(0, 0, mappedBmp.width, mappedBmp.height)
            canvas.drawBitmap(mappedBmp, srcRect, area, p)
            sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 1.8f
            canvas.drawRoundRect(area, 8f, 8f, sp)
        } else {
            p.color = bgHex
            canvas.drawRoundRect(area, 8f, 8f, p)
            p.color = Color.WHITE; p.typeface = tf; p.isFakeBoldText = true
            p.textSize = (area.height() * 0.34f).coerceIn(8f, 13f)
            p.textAlign = Paint.Align.CENTER
            canvas.drawText(fallbackText, area.centerX(), area.centerY() + p.textSize * 0.34f, p)
        }
    }

    private fun lighten(color: Int): Int {
        val r = (Color.red(color) + 38).coerceAtMost(255)
        val g = (Color.green(color) + 38).coerceAtMost(255)
        val b = (Color.blue(color) + 38).coerceAtMost(255)
        return Color.rgb(r, g, b)
    }

    private fun darken(color: Int): Int {
        val r = (Color.red(color) - 28).coerceAtLeast(0)
        val g = (Color.green(color) - 28).coerceAtLeast(0)
        val b = (Color.blue(color) - 28).coerceAtLeast(0)
        return Color.rgb(r, g, b)
    }
}
