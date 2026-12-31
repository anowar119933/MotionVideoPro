package com.example.phpstudio

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.graphics.ExactLogoResolver
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Authentic, frameless, custom-drawn original vector marks for:
 * - Mobile Banking (bKash, Nagad, Rocket, Upay, CellFin, Visa, Mastercard, PayPal, Payoneer)
 * - Social Media (YouTube, Facebook, Instagram, TikTok, WhatsApp, Telegram, LinkedIn, X)
 * - AI & Tech (ChatGPT, Gemini, Claude, Google, Canva, CapCut, Android, Apple, Fiverr, Upwork, Daraz, Amazon, Shopify)
 * - Bangladeshi Taka Banknotes (৳1000, ৳500, ৳200, ৳100, ৳50), US Dollar ($), Bitcoin (₿)
 * - Flags (Bangladesh waving flag matching reference style, USA, UK, Saudi, UAE)
 * - Gadgets & Devices (Mobile/Smartphone, Laptop, Desktop Computer, Headphones, Camera, Smartwatch, Tablet, Mic, Product Box, Cart, Delivery, Bank, Shield, Lock, Bulb, Trophy, Warning, Check, Cross, Chart)
 *
 * Rendered completely OPEN (no square container box forced around logos/gadgets).
 */
object AuthenticVectorAssets {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private const val OUTLINE = 0xFF1A1614.toInt()

    /**
     * Resolves a gadget/device/product/tool visual key from Bengali/English slide text.
     */
    fun resolveGadgetKey(haystack: String): String? {
        val h = haystack.lowercase()
        return when {
            listOf("laptop", "ল্যাপটপ", "notebook", "নোটবুক", "macbook").any { h.contains(it) } -> "laptop"
            listOf("computer", "কম্পিউটার", "desktop", "ডেস্কটপ", "pc ", " পিসি", "monitor", "মনিটর").any { h.contains(it) } -> "computer"
            listOf("smartphone", "স্মার্টফোন", "mobile", "মোবাইল", "phone", "ফোন", "android phone", "iphone", "আইফোন").any { h.contains(it) } -> "mobile"
            listOf("tablet", "ট্যাবলেট", "ipad").any { h.contains(it) } -> "tablet"
            listOf("headphone", "হেডফোন", "earphone", "ইয়ারফোন", "ইয়ারফোন", "airpod").any { h.contains(it) } -> "headphones"
            listOf("camera", "ক্যামেরা", "photo", "ফটো", "video camera", "dslr").any { h.contains(it) } -> "camera"
            listOf("smartwatch", "স্মার্টওয়াচ", "watch", "ঘড়ি", "ঘড়ি").any { h.contains(it) } -> "smartwatch"
            listOf("microphone", "মাইক্রোফোন", "mic ", "মাইক", "podcast", "ভয়েস", "ভয়েস").any { h.contains(it) } -> "mic"
            listOf("speaker", "স্পিকার", "audio box", "সাউন্ড বক্স").any { h.contains(it) } -> "speaker"
            listOf("delivery", "ডেলিভারি", "courier", "কুরিয়ার", "কুরিয়ার", "parcel", "পার্সেল").any { h.contains(it) } -> "delivery"
            listOf("product", "পণ্য", "প্রোডাক্ট", "box", "প্যাকেট", "item").any { h.contains(it) } -> "product_box"
            listOf("cart", "শপিং", "shopping", "order", "অর্ডার", "buy", "কিনুন").any { h.contains(it) } -> "cart"
            listOf("shop", "দোকান", "store", "স্টোর", "market", "মার্কেট").any { h.contains(it) } -> "shop"
            listOf("bank", "ব্যাংক", "atm", "এটিএম", "account", "অ্যাকাউন্ট").any { h.contains(it) } -> "bank"
            listOf("wallet", "ওয়ালেট", "ওয়ালেট", "মানিব্যাগ", "purse").any { h.contains(it) } -> "wallet"
            listOf("money", "cash", "নগদ টাকা", "বেতন", "salary", "income", "ইনকাম", "আয়", "আয়").any { h.contains(it) } -> "cash_bundle"
            listOf("wifi", "ওয়াইফাই", "ওয়াইফাই", "internet", "ইন্টারনেট", "router", "রাউটার").any { h.contains(it) } -> "wifi"
            listOf("website", "ওয়েবসাইট", "ওয়েবসাইট", "browser", "ব্রাউজার", "domain").any { h.contains(it) } -> "laptop"
            listOf("gadget", "গ্যাজেট", "device", "ডিভাইস").any { h.contains(it) } -> "mobile"
            else -> null
        }
    }

    /**
     * Draws an authentic, frameless original brand/MFS/social/AI/currency/flag emblem centered at (cx, cy).
     */
    fun drawOriginalBrandEmblem(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        brand: BrandSpec,
        timeSec: Float = 0f,
        customFont: Typeface? = null
    ) {
        if (size <= 4f) return
        text.typeface = Typeface.create(customFont ?: Typeface.DEFAULT_BOLD, Typeface.BOLD)
        canvas.save()
        canvas.translate(cx, cy)

        // Subtle soft ground shadow so open logo floats naturally above background
        fill.color = 0x42000000
        canvas.drawOval(RectF(-size * 0.40f, size * 0.44f, size * 0.40f, size * 0.56f), fill)

        val r = size * 0.46f
        when (brand.key) {
            // ===== Mobile Banking (MFS) =====
            "bkash" -> {
                // Authentic bKash origami flying bird emblem in signature magenta
                val bird = Path().apply {
                    moveTo(-r * 0.08f, -r * 0.06f)
                    lineTo(r * 0.04f, -r * 0.88f)
                    lineTo(r * 0.56f, -r * 0.16f)
                    close()
                }
                val wing = Path().apply {
                    moveTo(-r * 0.92f, -r * 0.40f)
                    lineTo(-r * 0.04f, -r * 0.14f)
                    lineTo(r * 0.14f, r * 0.34f)
                    close()
                }
                val tail = Path().apply {
                    moveTo(r * 0.14f, r * 0.34f)
                    lineTo(r * 0.78f, r * 0.18f)
                    lineTo(r * 0.56f, -r * 0.16f)
                    lineTo(-r * 0.04f, -r * 0.14f)
                    close()
                }
                val beak = Path().apply {
                    moveTo(r * 0.78f, r * 0.18f)
                    lineTo(r * 0.98f, -r * 0.04f)
                    lineTo(r * 0.56f, -r * 0.16f)
                    close()
                }
                val lower = Path().apply {
                    moveTo(-r * 0.18f, r * 0.78f)
                    lineTo(r * 0.14f, r * 0.34f)
                    lineTo(r * 0.62f, r * 0.24f)
                    close()
                }
                // Soft white glow silhouette behind open magenta mark
                fill.color = 0x33FFFFFF
                canvas.drawCircle(0f, 0f, r * 0.96f, fill)
                fill.color = 0xFFE2136E.toInt(); canvas.drawPath(bird, fill)
                fill.color = 0xFFCF1063.toInt(); canvas.drawPath(wing, fill)
                fill.color = 0xFFD91268.toInt(); canvas.drawPath(tail, fill)
                fill.color = 0xFFB50D57.toInt(); canvas.drawPath(beak, fill)
                fill.color = 0xFFEF2B82.toInt(); canvas.drawPath(lower, fill)
                stroke.color = 0xFFFFFFFF.toInt(); stroke.strokeWidth = max(2f, r * 0.045f)
                canvas.drawPath(bird, stroke); canvas.drawPath(wing, stroke); canvas.drawPath(tail, stroke)
            }
            "nagad" -> {
                // Authentic Nagad fiery orange-red double-ring coin emblem
                fill.shader = LinearGradient(-r, -r, r, r, 0xFFFF8C00.toInt(), 0xFFD9261C.toInt(), Shader.TileMode.CLAMP)
                canvas.drawCircle(0f, 0f, r * 0.88f, fill)
                fill.shader = null
                stroke.color = 0xFFFFFFFF.toInt(); stroke.strokeWidth = r * 0.11f
                canvas.drawCircle(0f, 0f, r * 0.64f, stroke)
                stroke.color = 0xFFFFC107.toInt(); stroke.strokeWidth = r * 0.07f
                canvas.drawArc(RectF(-r * 0.42f, -r * 0.42f, r * 0.42f, r * 0.42f), -130f, 240f, false, stroke)
                text.color = Color.WHITE; text.textSize = r * 0.56f
                drawCenteredText(canvas, "নগদ", 0f, r * 0.03f)
            }
            "rocket" -> {
                // Authentic DBBL Rocket purple shield with clean rocket glyph
                val diamond = Path().apply {
                    moveTo(0f, -r * 0.94f)
                    lineTo(r * 0.90f, 0f)
                    lineTo(0f, r * 0.94f)
                    lineTo(-r * 0.90f, 0f)
                    close()
                }
                fill.shader = LinearGradient(0f, -r, 0f, r, 0xFFAA3DB5.toInt(), 0xFF6B1E75.toInt(), Shader.TileMode.CLAMP)
                canvas.drawPath(diamond, fill)
                fill.shader = null
                stroke.color = Color.WHITE; stroke.strokeWidth = max(3f, r * 0.06f)
                canvas.drawPath(diamond, stroke)
                drawRocketSilhouette(canvas, 0f, 0f, r * 0.62f, Color.WHITE, 0xFFFACC15.toInt())
            }
            "upay" -> {
                // Authentic Upay yellow-blue shield mark
                fill.color = 0xFFFFD400.toInt()
                canvas.drawCircle(0f, 0f, r * 0.88f, fill)
                stroke.color = 0xFF0066B3.toInt(); stroke.strokeWidth = r * 0.14f
                canvas.drawArc(RectF(-r * 0.42f, -r * 0.36f, r * 0.42f, r * 0.42f), 0f, 180f, false, stroke)
                stroke.strokeWidth = r * 0.14f
                canvas.drawLine(-r * 0.42f, -r * 0.38f, -r * 0.42f, r * 0.06f, stroke)
                canvas.drawLine(r * 0.42f, -r * 0.38f, r * 0.42f, r * 0.06f, stroke)
                fill.color = 0xFF0066B3.toInt()
                canvas.drawCircle(0f, -r * 0.24f, r * 0.12f, fill)
            }
            "mastercard" -> {
                // Authentic overlapping red & amber-gold circles
                fill.color = 0xFFEB001B.toInt()
                canvas.drawCircle(-r * 0.34f, 0f, r * 0.58f, fill)
                fill.color = 0xFFF79E1B.toInt()
                canvas.drawCircle(r * 0.34f, 0f, r * 0.58f, fill)
                fill.color = 0xFFFF5F00.toInt()
                canvas.drawOval(RectF(-r * 0.24f, -r * 0.44f, r * 0.24f, r * 0.44f), fill)
            }
            "visa" -> {
                val card = RectF(-r * 0.98f, -r * 0.56f, r * 0.98f, r * 0.56f)
                fill.color = 0xFF1A1F71.toInt()
                canvas.drawRoundRect(card, r * 0.18f, r * 0.18f, fill)
                fill.color = 0xFFF7B600.toInt()
                canvas.drawRoundRect(RectF(card.left, card.bottom - r * 0.18f, card.right, card.bottom), r * 0.12f, r * 0.12f, fill)
                text.color = Color.WHITE; text.textSize = r * 0.62f
                drawCenteredText(canvas, "VISA", 0f, -r * 0.04f)
            }
            "paypal" -> {
                text.color = 0xFF003087.toInt(); text.textSize = r * 1.48f
                drawCenteredText(canvas, "P", -r * 0.14f, -r * 0.04f)
                text.color = 0xFF0079C1.toInt(); text.textSize = r * 1.38f
                drawCenteredText(canvas, "P", r * 0.16f, r * 0.14f)
            }

            // ===== Social Media =====
            "youtube" -> {
                val ytRect = RectF(-r * 0.98f, -r * 0.68f, r * 0.98f, r * 0.68f)
                fill.color = 0xFFFF0000.toInt()
                canvas.drawRoundRect(ytRect, r * 0.34f, r * 0.34f, fill)
                stroke.color = Color.WHITE; stroke.strokeWidth = max(2f, r * 0.04f)
                canvas.drawRoundRect(ytRect, r * 0.34f, r * 0.34f, stroke)
                val tri = Path().apply {
                    moveTo(-r * 0.24f, -r * 0.34f)
                    lineTo(r * 0.38f, 0f)
                    lineTo(-r * 0.24f, r * 0.34f)
                    close()
                }
                fill.color = Color.WHITE
                canvas.drawPath(tri, fill)
            }
            "facebook" -> {
                fill.color = 0xFF1877F2.toInt()
                canvas.drawCircle(0f, 0f, r * 0.88f, fill)
                text.color = Color.WHITE; text.textSize = r * 1.56f
                drawCenteredText(canvas, "f", r * 0.04f, r * 0.24f)
            }
            "instagram" -> {
                val ig = RectF(-r * 0.82f, -r * 0.82f, r * 0.82f, r * 0.82f)
                fill.shader = LinearGradient(-r, r, r, -r, intArrayOf(0xFFFEDA75.toInt(), 0xFFFA7E1E.toInt(), 0xFFD62976.toInt(), 0xFF962FBF.toInt(), 0xFF4F5BD5.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(ig, r * 0.44f, r * 0.44f, fill)
                fill.shader = null
                stroke.color = Color.WHITE; stroke.strokeWidth = r * 0.11f
                canvas.drawRoundRect(RectF(-r * 0.54f, -r * 0.54f, r * 0.54f, r * 0.54f), r * 0.28f, r * 0.28f, stroke)
                canvas.drawCircle(0f, 0f, r * 0.28f, stroke)
                fill.color = Color.WHITE
                canvas.drawCircle(r * 0.32f, -r * 0.32f, r * 0.08f, fill)
            }
            "tiktok" -> {
                fill.color = 0xFF0A0A0A.toInt()
                canvas.drawCircle(0f, 0f, r * 0.88f, fill)
                drawMusicNote(canvas, -r * 0.05f, -r * 0.03f, r * 0.72f, 0xFF25F4EE.toInt())
                drawMusicNote(canvas, r * 0.05f, r * 0.03f, r * 0.72f, 0xFFFE2C55.toInt())
                drawMusicNote(canvas, 0f, 0f, r * 0.72f, Color.WHITE)
            }
            "whatsapp" -> {
                fill.color = 0xFF25D366.toInt()
                canvas.drawCircle(0f, -r * 0.04f, r * 0.80f, fill)
                val tail = Path().apply {
                    moveTo(-r * 0.56f, r * 0.42f)
                    lineTo(-r * 0.78f, r * 0.84f)
                    lineTo(-r * 0.20f, r * 0.64f)
                    close()
                }
                canvas.drawPath(tail, fill)
                stroke.color = Color.WHITE; stroke.strokeWidth = r * 0.11f
                canvas.drawCircle(0f, -r * 0.04f, r * 0.74f, stroke)
                // Phone handset curve inside
                stroke.strokeWidth = r * 0.14f
                canvas.drawArc(RectF(-r * 0.38f, -r * 0.40f, r * 0.38f, r * 0.32f), 110f, 130f, false, stroke)
            }
            "telegram" -> {
                fill.color = 0xFF229ED9.toInt()
                canvas.drawCircle(0f, 0f, r * 0.88f, fill)
                val plane = Path().apply {
                    moveTo(-r * 0.54f, r * 0.04f)
                    lineTo(r * 0.52f, -r * 0.42f)
                    lineTo(r * 0.26f, r * 0.50f)
                    lineTo(-r * 0.06f, r * 0.16f)
                    close()
                }
                fill.color = Color.WHITE
                canvas.drawPath(plane, fill)
                val fold = Path().apply {
                    moveTo(-r * 0.06f, r * 0.16f)
                    lineTo(r * 0.52f, -r * 0.42f)
                    lineTo(r * 0.08f, r * 0.28f)
                    close()
                }
                fill.color = 0xFFCAE9F8.toInt()
                canvas.drawPath(fold, fill)
            }
            "linkedin" -> {
                val li = RectF(-r * 0.82f, -r * 0.82f, r * 0.82f, r * 0.82f)
                fill.color = 0xFF0A66C2.toInt()
                canvas.drawRoundRect(li, r * 0.22f, r * 0.22f, fill)
                text.color = Color.WHITE; text.textSize = r * 1.08f
                drawCenteredText(canvas, "in", 0f, r * 0.08f)
            }
            "x" -> {
                fill.color = 0xFF0F172A.toInt()
                canvas.drawCircle(0f, 0f, r * 0.86f, fill)
                stroke.color = Color.WHITE; stroke.strokeWidth = r * 0.15f
                canvas.drawLine(-r * 0.38f, -r * 0.38f, r * 0.38f, r * 0.38f, stroke)
                canvas.drawLine(r * 0.38f, -r * 0.38f, -r * 0.38f, r * 0.38f, stroke)
            }

            // ===== AI & Tech Tools =====
            "chatgpt" -> {
                fill.color = 0xFF10A37F.toInt()
                canvas.drawCircle(0f, 0f, r * 0.88f, fill)
                stroke.color = Color.WHITE; stroke.strokeWidth = r * 0.10f
                for (i in 0 until 6) {
                    val ang = i * 60.0 * PI / 180.0
                    val ox = (cos(ang) * r * 0.22f).toFloat()
                    val oy = (sin(ang) * r * 0.22f).toFloat()
                    canvas.drawCircle(ox, oy, r * 0.30f, stroke)
                }
            }
            "gemini" -> {
                val star = Path().apply {
                    moveTo(0f, -r * 0.94f)
                    quadTo(r * 0.10f, -r * 0.10f, r * 0.94f, 0f)
                    quadTo(r * 0.10f, r * 0.10f, 0f, r * 0.94f)
                    quadTo(-r * 0.10f, r * 0.10f, -r * 0.94f, 0f)
                    quadTo(-r * 0.10f, -r * 0.10f, 0f, -r * 0.94f)
                    close()
                }
                val shift = sin(timeSec * 2.2f) * r * 0.2f
                fill.shader = LinearGradient(-r + shift, -r, r + shift, r, intArrayOf(0xFF4285F4.toInt(), 0xFF9B72CB.toInt(), 0xFFD96570.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawPath(star, fill)
                fill.shader = null
            }
            "claude" -> {
                val rays = 12
                stroke.color = 0xFFD97757.toInt()
                stroke.strokeWidth = r * 0.15f
                for (i in 0 until rays) {
                    val a = i * (2.0 * PI / rays) + timeSec * 0.25
                    canvas.drawLine(0f, 0f, (cos(a) * r * 0.84f).toFloat(), (sin(a) * r * 0.84f).toFloat(), stroke)
                }
                fill.color = 0xFFD97757.toInt()
                canvas.drawCircle(0f, 0f, r * 0.28f, fill)
            }
            "google" -> {
                fill.color = Color.WHITE
                canvas.drawCircle(0f, 0f, r * 0.88f, fill)
                val arcRect = RectF(-r * 0.54f, -r * 0.54f, r * 0.54f, r * 0.54f)
                stroke.strokeWidth = r * 0.24f; stroke.strokeCap = Paint.Cap.BUTT
                stroke.color = 0xFFEA4335.toInt(); canvas.drawArc(arcRect, -135f, 95f, false, stroke)
                stroke.color = 0xFFFBBC05.toInt(); canvas.drawArc(arcRect, 145f, 80f, false, stroke)
                stroke.color = 0xFF34A853.toInt(); canvas.drawArc(arcRect, 45f, 100f, false, stroke)
                stroke.color = 0xFF4285F4.toInt(); canvas.drawArc(arcRect, -15f, 65f, false, stroke)
                canvas.drawLine(0f, 0f, r * 0.62f, 0f, stroke)
                stroke.strokeCap = Paint.Cap.ROUND
            }
            "canva" -> {
                fill.shader = LinearGradient(-r, -r, r, r, 0xFF00C4CC.toInt(), 0xFF7D2AE8.toInt(), Shader.TileMode.CLAMP)
                canvas.drawCircle(0f, 0f, r * 0.88f, fill); fill.shader = null
                text.color = Color.WHITE; text.textSize = r * 0.56f
                drawCenteredText(canvas, "Canva", 0f, r * 0.04f)
            }
            "capcut" -> {
                fill.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(RectF(-r * 0.82f, -r * 0.82f, r * 0.82f, r * 0.82f), r * 0.28f, r * 0.28f, fill)
                stroke.color = Color.WHITE; stroke.strokeWidth = r * 0.14f
                canvas.drawLine(-r * 0.42f, -r * 0.36f, r * 0.42f, r * 0.36f, stroke)
                canvas.drawLine(-r * 0.42f, r * 0.36f, r * 0.42f, -r * 0.36f, stroke)
                canvas.drawLine(r * 0.42f, -r * 0.36f, r * 0.42f, -r * 0.05f, stroke)
                canvas.drawLine(r * 0.42f, r * 0.36f, r * 0.42f, r * 0.05f, stroke)
            }
            "daraz" -> {
                fill.color = 0xFFF85606.toInt()
                canvas.drawRoundRect(RectF(-r * 0.84f, -r * 0.84f, r * 0.84f, r * 0.84f), r * 0.28f, r * 0.28f, fill)
                stroke.color = Color.WHITE; stroke.strokeWidth = r * 0.10f
                val tri = Path().apply {
                    moveTo(-r * 0.26f, -r * 0.38f)
                    lineTo(r * 0.42f, 0f)
                    lineTo(-r * 0.26f, r * 0.38f)
                    close()
                }
                canvas.drawPath(tri, stroke)
            }
            "amazon" -> {
                fill.color = 0xFF232F3E.toInt()
                canvas.drawCircle(0f, 0f, r * 0.86f, fill)
                text.color = Color.WHITE; text.textSize = r * 1.15f
                drawCenteredText(canvas, "a", 0f, -r * 0.12f)
                stroke.color = 0xFFFF9900.toInt(); stroke.strokeWidth = r * 0.11f
                canvas.drawArc(RectF(-r * 0.50f, -r * 0.10f, r * 0.50f, r * 0.52f), 20f, 140f, false, stroke)
            }
            "android" -> {
                // Cute clean Android robot head
                fill.color = 0xFF3DDC84.toInt()
                canvas.drawArc(RectF(-r * 0.72f, -r * 0.52f, r * 0.72f, r * 0.78f), 180f, 180f, true, fill)
                stroke.color = 0xFF3DDC84.toInt(); stroke.strokeWidth = r * 0.10f
                canvas.drawLine(-r * 0.32f, -r * 0.42f, -r * 0.54f, -r * 0.76f, stroke)
                canvas.drawLine(r * 0.32f, -r * 0.42f, r * 0.54f, -r * 0.76f, stroke)
                fill.color = Color.WHITE
                canvas.drawCircle(-r * 0.28f, -r * 0.14f, r * 0.09f, fill)
                canvas.drawCircle(r * 0.28f, -r * 0.14f, r * 0.09f, fill)
            }

            // ===== Authentic Bangladeshi Taka Banknotes & Currency =====
            "bdt_1000" -> drawTakaBanknote(canvas, r, "৳১০০০", 0xFF8E24AA.toInt(), 0xFFD81B60.toInt(), 0xFFFCE4EC.toInt())
            "bdt_500" -> drawTakaBanknote(canvas, r, "৳৫০০", 0xFF00796B.toInt(), 0xFF26A69A.toInt(), 0xFFE0F2F1.toInt())
            "bdt_200" -> drawTakaBanknote(canvas, r, "৳২০০", 0xFFE65100.toInt(), 0xFFFFB300.toInt(), 0xFFFFF8E1.toInt())
            "bdt_100" -> drawTakaBanknote(canvas, r, "৳১০০", 0xFF1565C0.toInt(), 0xFF42A5F5.toInt(), 0xFFE3F2FD.toInt())
            "bdt_50" -> drawTakaBanknote(canvas, r, "৳৫০", 0xFFBF360C.toInt(), 0xFFFF7043.toInt(), 0xFFFBE9E7.toInt())
            "bdt_note" -> drawTakaBanknote(canvas, r, "৳ টাকা", 0xFF00695C.toInt(), 0xFF10B981.toInt(), 0xFFECFDF5.toInt())
            "usd" -> drawTakaBanknote(canvas, r, "$100", 0xFF1B5E20.toInt(), 0xFF43A047.toInt(), 0xFFF1F8E9.toInt())
            "bitcoin" -> {
                fill.shader = LinearGradient(-r, -r, r, r, 0xFFFFD54F.toInt(), 0xFFEF6C00.toInt(), Shader.TileMode.CLAMP)
                canvas.drawCircle(0f, 0f, r * 0.86f, fill); fill.shader = null
                stroke.color = 0xFFFFF8E1.toInt(); stroke.strokeWidth = r * 0.08f
                canvas.drawCircle(0f, 0f, r * 0.70f, stroke)
                text.color = Color.WHITE; text.textSize = r * 1.15f
                drawCenteredText(canvas, "₿", 0f, r * 0.04f)
            }

            // ===== Authentic Waving Flags (matching Image 4 crisp dark-outlined style!) =====
            "flag_bd" -> drawBangladeshFlag(canvas, r, timeSec)
            "flag_usa" -> drawSimpleFlag(canvas, r, intArrayOf(0xFFB22234.toInt(), Color.WHITE, 0xFFB22234.toInt()), 0xFF3C3B6E.toInt())
            "flag_uk" -> drawSimpleFlag(canvas, r, intArrayOf(0xFF012169.toInt(), Color.WHITE, 0xFFC8102E.toInt()), 0xFFC8102E.toInt())
            "flag_sa" -> drawSimpleFlag(canvas, r, intArrayOf(0xFF006C35.toInt(), 0xFF006C35.toInt(), 0xFF006C35.toInt()), 0xFF006C35.toInt(), centerText = "🇸🇦")
            "flag_ae" -> drawSimpleFlag(canvas, r, intArrayOf(0xFF00732F.toInt(), Color.WHITE, Color.BLACK), 0xFFFF0000.toInt())

            // ===== Additional Authentic Social, Tech, AI, Payment & BD Brands =====
            "messenger" -> {
                fill.shader = LinearGradient(-r, r, r, -r, 0xFF0099FF.toInt(), 0xFFFF5280.toInt(), Shader.TileMode.CLAMP)
                canvas.drawCircle(0f, -r * 0.05f, r * 0.80f, fill); fill.shader = null
                val tail = Path().apply {
                    moveTo(-r * 0.42f, r * 0.56f); lineTo(-r * 0.46f, r * 0.90f); lineTo(-r * 0.12f, r * 0.68f); close()
                }
                fill.color = 0xFF0099FF.toInt(); canvas.drawPath(tail, fill)
                val bolt = Path().apply {
                    moveTo(-r * 0.42f, r * 0.10f); lineTo(-r * 0.08f, -r * 0.24f); lineTo(r * 0.10f, -r * 0.04f)
                    lineTo(r * 0.42f, -r * 0.20f); lineTo(r * 0.08f, r * 0.16f); lineTo(-r * 0.10f, -r * 0.04f); close()
                }
                fill.color = Color.WHITE; canvas.drawPath(bolt, fill)
            }
            "chrome" -> {
                fill.color = 0xFFEA4335.toInt()
                canvas.drawArc(RectF(-r * 0.85f, -r * 0.85f, r * 0.85f, r * 0.85f), 205f, 125f, true, fill)
                fill.color = 0xFFFBBC05.toInt()
                canvas.drawArc(RectF(-r * 0.85f, -r * 0.85f, r * 0.85f, r * 0.85f), 330f, 125f, true, fill)
                fill.color = 0xFF34A853.toInt()
                canvas.drawArc(RectF(-r * 0.85f, -r * 0.85f, r * 0.85f, r * 0.85f), 95f, 115f, true, fill)
                fill.color = Color.WHITE; canvas.drawCircle(0f, 0f, r * 0.40f, fill)
                fill.color = 0xFF4285F4.toInt(); canvas.drawCircle(0f, 0f, r * 0.30f, fill)
            }
            "gmail" -> {
                val er = RectF(-r * 0.86f, -r * 0.62f, r * 0.86f, r * 0.62f)
                fill.color = Color.WHITE; canvas.drawRoundRect(er, r * 0.16f, r * 0.16f, fill)
                stroke.color = 0xFFEA4335.toInt(); stroke.strokeWidth = r * 0.22f
                val m = Path().apply {
                    moveTo(-r * 0.66f, r * 0.44f); lineTo(-r * 0.66f, -r * 0.38f)
                    lineTo(0f, r * 0.14f); lineTo(r * 0.66f, -r * 0.38f); lineTo(r * 0.66f, r * 0.44f)
                }
                canvas.drawPath(m, stroke)
                stroke.color = 0xFF4285F4.toInt(); canvas.drawLine(-r * 0.66f, r * 0.44f, -r * 0.66f, -r * 0.38f, stroke)
                stroke.color = 0xFF34A853.toInt(); canvas.drawLine(r * 0.66f, r * 0.44f, r * 0.66f, -r * 0.38f, stroke)
            }
            "playstore" -> {
                val p1 = Path().apply { moveTo(-r * 0.60f, -r * 0.78f); lineTo(r * 0.78f, 0f); lineTo(-r * 0.60f, r * 0.78f); close() }
                fill.color = 0xFF4285F4.toInt(); canvas.drawPath(p1, fill)
                val pTop = Path().apply { moveTo(-r * 0.60f, -r * 0.78f); lineTo(r * 0.22f, -r * 0.32f); lineTo(0f, 0f); close() }
                fill.color = 0xFF34A853.toInt(); canvas.drawPath(pTop, fill)
                val pBot = Path().apply { moveTo(-r * 0.60f, r * 0.78f); lineTo(r * 0.22f, r * 0.32f); lineTo(0f, 0f); close() }
                fill.color = 0xFFEA4335.toInt(); canvas.drawPath(pBot, fill)
                val pTip = Path().apply { moveTo(r * 0.22f, -r * 0.32f); lineTo(r * 0.78f, 0f); lineTo(r * 0.22f, r * 0.32f); lineTo(0f, 0f); close() }
                fill.color = 0xFFFBBC05.toInt(); canvas.drawPath(pTip, fill)
            }
            "maps" -> {
                val pin = Path().apply {
                    moveTo(0f, r * 0.88f)
                    quadTo(-r * 0.68f, r * 0.08f, -r * 0.56f, -r * 0.26f)
                    arcTo(RectF(-r * 0.56f, -r * 0.84f, r * 0.56f, r * 0.28f), 180f, 180f, false)
                    quadTo(r * 0.68f, r * 0.08f, 0f, r * 0.88f); close()
                }
                fill.color = 0xFFEA4335.toInt(); canvas.drawPath(pin, fill)
                fill.color = Color.WHITE; canvas.drawCircle(0f, -r * 0.28f, r * 0.24f, fill)
            }
            "microsoft" -> {
                val s = r * 0.66f; val g = r * 0.08f
                fill.color = 0xFFF25022.toInt(); canvas.drawRect(-s, -s, -g / 2f, -g / 2f, fill)
                fill.color = 0xFF7FBA00.toInt(); canvas.drawRect(g / 2f, -s, s, -g / 2f, fill)
                fill.color = 0xFF00A4EF.toInt(); canvas.drawRect(-s, g / 2f, -g / 2f, s, fill)
                fill.color = 0xFFFFB900.toInt(); canvas.drawRect(g / 2f, g / 2f, s, s, fill)
            }
            "spotify" -> {
                fill.color = 0xFF1DB954.toInt(); canvas.drawCircle(0f, 0f, r * 0.84f, fill)
                stroke.color = 0xFF0F172A.toInt()
                stroke.strokeWidth = r * 0.13f; canvas.drawArc(RectF(-r * 0.52f, -r * 0.34f, r * 0.52f, r * 0.34f), 205f, 130f, false, stroke)
                stroke.strokeWidth = r * 0.11f; canvas.drawArc(RectF(-r * 0.44f, -r * 0.08f, r * 0.44f, r * 0.48f), 205f, 130f, false, stroke)
                stroke.strokeWidth = r * 0.09f; canvas.drawArc(RectF(-r * 0.35f, r * 0.16f, r * 0.35f, r * 0.62f), 205f, 130f, false, stroke)
            }
            "netflix" -> {
                fill.color = 0xFF141414.toInt()
                canvas.drawRoundRect(RectF(-r * 0.78f, -r * 0.78f, r * 0.78f, r * 0.78f), r * 0.24f, r * 0.24f, fill)
                fill.color = 0xFFE50914.toInt()
                canvas.drawRect(-r * 0.36f, -r * 0.52f, -r * 0.14f, r * 0.52f, fill)
                canvas.drawRect(r * 0.14f, -r * 0.52f, r * 0.36f, r * 0.52f, fill)
                val diag = Path().apply {
                    moveTo(-r * 0.36f, -r * 0.52f); lineTo(-r * 0.14f, -r * 0.52f)
                    lineTo(r * 0.36f, r * 0.52f); lineTo(r * 0.14f, r * 0.52f); close()
                }
                canvas.drawPath(diag, fill)
            }
            "zoom" -> {
                fill.color = 0xFF2D8CFF.toInt()
                canvas.drawRoundRect(RectF(-r * 0.84f, -r * 0.84f, r * 0.84f, r * 0.84f), r * 0.38f, r * 0.38f, fill)
                fill.color = Color.WHITE
                canvas.drawRoundRect(RectF(-r * 0.52f, -r * 0.30f, r * 0.18f, r * 0.30f), r * 0.12f, r * 0.12f, fill)
                val cam = Path().apply { moveTo(r * 0.22f, -r * 0.14f); lineTo(r * 0.54f, -r * 0.30f); lineTo(r * 0.54f, r * 0.30f); lineTo(r * 0.22f, r * 0.14f); close() }
                canvas.drawPath(cam, fill)
            }
            "snapchat" -> {
                fill.color = 0xFFFFFC00.toInt(); canvas.drawRoundRect(RectF(-r * 0.84f, -r * 0.84f, r * 0.84f, r * 0.84f), r * 0.36f, r * 0.36f, fill)
                val ghost = Path().apply {
                    moveTo(0f, -r * 0.54f)
                    quadTo(r * 0.42f, -r * 0.54f, r * 0.42f, -r * 0.08f)
                    quadTo(r * 0.48f, r * 0.36f, r * 0.56f, r * 0.46f)
                    quadTo(r * 0.24f, r * 0.54f, 0f, r * 0.54f)
                    quadTo(-r * 0.24f, r * 0.54f, -r * 0.56f, r * 0.46f)
                    quadTo(-r * 0.48f, r * 0.36f, -r * 0.42f, -r * 0.08f)
                    quadTo(-r * 0.42f, -r * 0.54f, 0f, -r * 0.54f); close()
                }
                fill.color = Color.WHITE; canvas.drawPath(ghost, fill)
                stroke.color = OUTLINE; stroke.strokeWidth = max(2f, r * 0.08f); canvas.drawPath(ghost, stroke)
            }
            "pinterest" -> {
                fill.color = 0xFFE60023.toInt(); canvas.drawCircle(0f, 0f, r * 0.84f, fill)
                text.color = Color.WHITE; text.textSize = r * 1.15f
                drawCenteredText(canvas, "P", 0f, r * 0.04f)
            }
            "binance" -> {
                fill.color = 0xFF181A20.toInt(); canvas.drawCircle(0f, 0f, r * 0.84f, fill)
                fill.color = 0xFFF3BA2F.toInt()
                val d = r * 0.42f
                val dia = Path().apply { moveTo(0f, -d); lineTo(d, 0f); lineTo(0f, d); lineTo(-d, 0f); close() }
                canvas.drawPath(dia, fill)
                fill.color = 0xFF181A20.toInt()
                val inner = Path().apply { moveTo(0f, -d * 0.50f); lineTo(d * 0.50f, 0f); lineTo(0f, d * 0.50f); lineTo(-d * 0.50f, 0f); close() }
                canvas.drawPath(inner, fill)
                fill.color = 0xFFF3BA2F.toInt()
                val core = Path().apply { moveTo(0f, -d * 0.24f); lineTo(d * 0.24f, 0f); lineTo(0f, d * 0.24f); lineTo(-d * 0.24f, 0f); close() }
                canvas.drawPath(core, fill)
            }
            "meta" -> {
                fill.color = Color.WHITE; canvas.drawCircle(0f, 0f, r * 0.84f, fill)
                stroke.shader = LinearGradient(-r * 0.6f, 0f, r * 0.6f, 0f, 0xFF0081FB.toInt(), 0xFF00C2FF.toInt(), Shader.TileMode.CLAMP)
                stroke.strokeWidth = r * 0.16f
                canvas.drawOval(RectF(-r * 0.58f, -r * 0.30f, r * 0.02f, r * 0.30f), stroke)
                canvas.drawOval(RectF(-r * 0.02f, -r * 0.30f, r * 0.58f, r * 0.30f), stroke)
                stroke.shader = null
            }
            "deepseek", "perplexity", "stripe", "github", "pathao", "foodpanda", "chaldal",
            "aliexpress", "shopify", "wordpress", "fiverr", "upwork", "payoneer", "cellfin",
            "surecash", "sonali", "brac", "grok", "copilot", "midjourney", "apple",
            "meta_ai", "huggingface", "deepl", "elevenlabs", "runway",
            "reddit", "discord", "phone_call", "viber", "imo", "skype",
            "google_meet", "facetime", "signal", "line", "tap", "ipay",
            "nexuspay", "citytouch", "ebl" -> {
                val resolved = ExactLogoResolver.matchStrictBrandOnly("", brand.key)
                    ?: ExactLogoResolver.matchStrictBrandOnly(brand.displayName, "")
                if (resolved != null) {
                    ExactLogoResolver.drawResolvedIcon(
                        canvas = canvas,
                        icon = resolved,
                        cx = 0f,
                        cy = 0f,
                        size = r * 2.02f,
                        tf = customFont ?: Typeface.DEFAULT_BOLD,
                        drawTileBg = true,
                        t = timeSec
                    )
                } else {
                    fill.shader = LinearGradient(-r, -r, r, r, brand.primaryColor, brand.secondaryColor, Shader.TileMode.CLAMP)
                    canvas.drawRoundRect(RectF(-r * 0.84f, -r * 0.84f, r * 0.84f, r * 0.84f), r * 0.42f, r * 0.42f, fill)
                    fill.shader = null
                    stroke.color = 0xCCFFFFFF.toInt(); stroke.strokeWidth = max(2.2f, r * 0.07f)
                    canvas.drawRoundRect(RectF(-r * 0.84f, -r * 0.84f, r * 0.84f, r * 0.84f), r * 0.42f, r * 0.42f, stroke)
                    val safeGlyph = GeminiCodeBlueprint.cleanToken(brand.shortGlyph).ifBlank { brand.displayName.take(2).uppercase() }.ifBlank { "★" }
                    text.color = brand.textColor
                    text.textSize = when {
                        safeGlyph.length <= 2 -> r * 0.84f
                        safeGlyph.length <= 4 -> r * 0.54f
                        else -> r * 0.42f
                    }
                    drawCenteredText(canvas, safeGlyph, 0f, r * 0.03f)
                }
            }

            // ===== Clean frameless circular emblem fallback (NEVER draws curly braces '{'!) =====
            else -> {
                fill.shader = LinearGradient(-r, -r, r, r, brand.primaryColor, brand.secondaryColor, Shader.TileMode.CLAMP)
                canvas.drawCircle(0f, 0f, r * 0.84f, fill); fill.shader = null
                stroke.color = Color.WHITE; stroke.strokeWidth = max(2.5f, r * 0.08f)
                canvas.drawCircle(0f, 0f, r * 0.84f, stroke)
                val cleanGlyph = GeminiCodeBlueprint.cleanToken(brand.shortGlyph)
                    .filterNot {
                        it == '{' || it == '}' || it == '[' || it == ']' ||
                            it == '"' || it == '\'' || it == '`' || it == '\\' || it == ':'
                    }
                    .trim()
                    .ifBlank {
                        GeminiCodeBlueprint.cleanToken(brand.displayName)
                            .filter { it.isLetterOrDigit() || it in '\u0980'..'\u09FF' }
                            .take(2)
                            .uppercase()
                    }
                    .ifBlank { "★" }
                text.color = brand.textColor
                text.textSize = when {
                    cleanGlyph.length <= 2 -> r * 0.86f
                    cleanGlyph.length <= 4 -> r * 0.54f
                    else -> r * 0.40f
                }
                drawCenteredText(canvas, cleanGlyph, 0f, r * 0.02f)
            }
        }
        canvas.restore()
    }

    /**
     * Draws an authentic, frameless, detailed vector illustration for gadgets, devices,
     * computers, mobiles, laptops, products, shops, banks, wallets & icons.
     */
    fun drawOriginalGadgetOrObject(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        key: String,
        accentColor: Int,
        timeSec: Float = 0f
    ) {
        val r = size * 0.46f
        canvas.save()
        canvas.translate(cx, cy)

        // Soft floating shadow underneath open illustration
        fill.color = 0x3D000000
        canvas.drawOval(RectF(-r * 0.68f, r * 0.78f, r * 0.68f, r * 0.96f), fill)

        val outlineW = max(3f, r * 0.065f)
        stroke.color = OUTLINE; stroke.strokeWidth = outlineW

        when (key) {
            "mobile", "phone" -> {
                val body = RectF(-r * 0.48f, -r * 0.88f, r * 0.48f, r * 0.88f)
                fill.color = 0xFF1E293B.toInt(); canvas.drawRoundRect(body, r * 0.16f, r * 0.16f, fill)
                canvas.drawRoundRect(body, r * 0.16f, r * 0.16f, stroke)
                val scr = RectF(-r * 0.40f, -r * 0.72f, r * 0.40f, r * 0.68f)
                fill.shader = LinearGradient(scr.left, scr.top, scr.right, scr.bottom, 0xFF38BDF8.toInt(), accentColor, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(scr, r * 0.09f, r * 0.09f, fill); fill.shader = null
                // Dynamic island notch
                fill.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(RectF(-r * 0.16f, -r * 0.82f, r * 0.16f, -r * 0.74f), r * 0.04f, r * 0.04f, fill)
                // Crisp app icon grid inside screen
                val cols = arrayOf(0xFFFFFFFF.toInt(), 0xFFFACC15.toInt(), 0xFF10B981.toInt(), 0xFFF43F5E.toInt())
                for (row in 0..2) for (col in 0..2) {
                    val ax = -r * 0.23f + col * r * 0.23f
                    val ay = -r * 0.44f + row * r * 0.24f
                    fill.color = cols[(row * 3 + col) % cols.size]
                    canvas.drawRoundRect(RectF(ax - r * 0.075f, ay - r * 0.075f, ax + r * 0.075f, ay + r * 0.075f), r * 0.025f, r * 0.025f, fill)
                }
                // Home bar
                fill.color = Color.WHITE
                canvas.drawRoundRect(RectF(-r * 0.18f, r * 0.75f, r * 0.18f, r * 0.80f), r * 0.03f, r * 0.03f, fill)
            }
            "laptop" -> {
                val lid = RectF(-r * 0.78f, -r * 0.62f, r * 0.78f, r * 0.36f)
                fill.color = 0xFF334155.toInt(); canvas.drawRoundRect(lid, r * 0.09f, r * 0.09f, fill)
                canvas.drawRoundRect(lid, r * 0.09f, r * 0.09f, stroke)
                val scr = RectF(-r * 0.68f, -r * 0.52f, r * 0.68f, r * 0.26f)
                fill.shader = LinearGradient(scr.left, scr.top, scr.right, scr.bottom, 0xFF0EA5E9.toInt(), 0xFF1E1B4B.toInt(), Shader.TileMode.CLAMP)
                canvas.drawRoundRect(scr, r * 0.04f, r * 0.04f, fill); fill.shader = null
                // Mini chart bars on screen
                val bars = floatArrayOf(0.28f, 0.48f, 0.36f, 0.68f, 0.56f)
                bars.forEachIndexed { idx, bh ->
                    val bx = -r * 0.44f + idx * r * 0.22f
                    fill.color = if (idx == 3) 0xFFFACC15.toInt() else 0xFF34D399.toInt()
                    canvas.drawRoundRect(RectF(bx - r * 0.06f, scr.bottom - r * 0.10f - bh * r * 0.70f, bx + r * 0.06f, scr.bottom - r * 0.10f), r * 0.02f, r * 0.02f, fill)
                }
                // Sleek aluminum keyboard base
                val base = Path().apply {
                    moveTo(-r * 0.80f, r * 0.36f)
                    lineTo(r * 0.80f, r * 0.36f)
                    lineTo(r * 0.98f, r * 0.60f)
                    lineTo(-r * 0.98f, r * 0.60f)
                    close()
                }
                fill.color = 0xFFCBD5E1.toInt(); canvas.drawPath(base, fill)
                canvas.drawPath(base, stroke)
                fill.color = 0xFF94A3B8.toInt()
                canvas.drawRoundRect(RectF(-r * 0.22f, r * 0.44f, r * 0.22f, r * 0.54f), r * 0.02f, r * 0.02f, fill)
            }
            "computer" -> {
                val mon = RectF(-r * 0.86f, -r * 0.66f, r * 0.86f, r * 0.32f)
                fill.color = 0xFF1E293B.toInt(); canvas.drawRoundRect(mon, r * 0.09f, r * 0.09f, fill)
                canvas.drawRoundRect(mon, r * 0.09f, r * 0.09f, stroke)
                val scr = RectF(-r * 0.76f, -r * 0.56f, r * 0.76f, r * 0.20f)
                fill.shader = LinearGradient(scr.left, scr.top, scr.right, scr.bottom, 0xFF38BDF8.toInt(), 0xFF6366F1.toInt(), Shader.TileMode.CLAMP)
                canvas.drawRoundRect(scr, r * 0.05f, r * 0.05f, fill); fill.shader = null
                fill.color = 0xFFFFFFFF.toInt()
                canvas.drawRoundRect(RectF(-r * 0.58f, -r * 0.40f, r * 0.14f, -r * 0.26f), r * 0.03f, r * 0.03f, fill)
                fill.color = 0xFFFACC15.toInt()
                canvas.drawCircle(r * 0.44f, -r * 0.18f, r * 0.16f, fill)
                fill.color = 0xFF34D399.toInt()
                canvas.drawRoundRect(RectF(-r * 0.58f, -r * 0.12f, r * 0.18f, r * 0.06f), r * 0.03f, r * 0.03f, fill)
                // Stand neck & base
                fill.color = 0xFF94A3B8.toInt()
                canvas.drawRect(RectF(-r * 0.12f, r * 0.32f, r * 0.12f, r * 0.56f), fill)
                canvas.drawRect(RectF(-r * 0.12f, r * 0.32f, r * 0.12f, r * 0.56f), stroke)
                canvas.drawRoundRect(RectF(-r * 0.44f, r * 0.54f, r * 0.44f, r * 0.66f), r * 0.06f, r * 0.06f, fill)
                canvas.drawRoundRect(RectF(-r * 0.44f, r * 0.54f, r * 0.44f, r * 0.66f), r * 0.06f, r * 0.06f, stroke)
            }
            "headphones" -> {
                stroke.color = OUTLINE; stroke.strokeWidth = r * 0.24f
                canvas.drawArc(RectF(-r * 0.68f, -r * 0.68f, r * 0.68f, r * 0.68f), 190f, 160f, false, stroke)
                stroke.color = accentColor; stroke.strokeWidth = r * 0.14f
                canvas.drawArc(RectF(-r * 0.68f, -r * 0.68f, r * 0.68f, r * 0.68f), 190f, 160f, false, stroke)
                fill.color = 0xFF1E293B.toInt(); stroke.color = OUTLINE; stroke.strokeWidth = outlineW
                val leftCup = RectF(-r * 0.80f, -r * 0.06f, -r * 0.40f, r * 0.66f)
                val rightCup = RectF(r * 0.40f, -r * 0.06f, r * 0.80f, r * 0.66f)
                canvas.drawRoundRect(leftCup, r * 0.18f, r * 0.18f, fill); canvas.drawRoundRect(leftCup, r * 0.18f, r * 0.18f, stroke)
                canvas.drawRoundRect(rightCup, r * 0.18f, r * 0.18f, fill); canvas.drawRoundRect(rightCup, r * 0.18f, r * 0.18f, stroke)
                fill.color = accentColor
                canvas.drawRoundRect(RectF(-r * 0.72f, r * 0.06f, -r * 0.56f, r * 0.54f), r * 0.08f, r * 0.08f, fill)
                canvas.drawRoundRect(RectF(r * 0.56f, r * 0.06f, r * 0.72f, r * 0.54f), r * 0.08f, r * 0.08f, fill)
            }
            "camera" -> {
                val body = RectF(-r * 0.82f, -r * 0.36f, r * 0.82f, r * 0.62f)
                fill.color = 0xFF334155.toInt(); canvas.drawRoundRect(body, r * 0.16f, r * 0.16f, fill)
                canvas.drawRoundRect(body, r * 0.16f, r * 0.16f, stroke)
                val bump = RectF(-r * 0.34f, -r * 0.60f, r * 0.24f, -r * 0.32f)
                canvas.drawRoundRect(bump, r * 0.08f, r * 0.08f, fill); canvas.drawRoundRect(bump, r * 0.08f, r * 0.08f, stroke)
                fill.color = 0xFF94A3B8.toInt(); canvas.drawCircle(0f, r * 0.14f, r * 0.36f, fill); canvas.drawCircle(0f, r * 0.14f, r * 0.36f, stroke)
                fill.color = 0xFF0EA5E9.toInt(); canvas.drawCircle(0f, r * 0.14f, r * 0.22f, fill)
                fill.color = Color.WHITE; canvas.drawCircle(-r * 0.08f, r * 0.06f, r * 0.07f, fill)
                fill.color = 0xFFF43F5E.toInt(); canvas.drawCircle(r * 0.56f, -r * 0.14f, r * 0.07f, fill)
            }
            "product_box", "box" -> {
                val front = RectF(-r * 0.68f, -r * 0.26f, r * 0.68f, r * 0.72f)
                val top = Path().apply {
                    moveTo(-r * 0.68f, -r * 0.26f)
                    lineTo(-r * 0.42f, -r * 0.68f)
                    lineTo(r * 0.42f, -r * 0.68f)
                    lineTo(r * 0.68f, -r * 0.26f)
                    close()
                }
                fill.color = 0xFFF59E0B.toInt(); canvas.drawPath(top, fill); canvas.drawPath(top, stroke)
                fill.color = 0xFFD97706.toInt(); canvas.drawRoundRect(front, r * 0.06f, r * 0.06f, fill); canvas.drawRoundRect(front, r * 0.06f, r * 0.06f, stroke)
                // Tape strip
                fill.color = 0xFFFEF3C7.toInt()
                canvas.drawRect(RectF(-r * 0.14f, -r * 0.68f, r * 0.14f, r * 0.16f), fill)
            }
            "shop" -> {
                val wall = RectF(-r * 0.74f, -r * 0.12f, r * 0.74f, r * 0.72f)
                fill.color = 0xFFFEF3C7.toInt(); canvas.drawRect(wall, fill); canvas.drawRect(wall, stroke)
                val awning = RectF(-r * 0.86f, -r * 0.54f, r * 0.86f, -r * 0.08f)
                fill.color = 0xFFEF4444.toInt(); canvas.drawRoundRect(awning, r * 0.10f, r * 0.10f, fill); canvas.drawRoundRect(awning, r * 0.10f, r * 0.10f, stroke)
                for (i in 0 until 3) {
                    val sx = -r * 0.56f + i * r * 0.56f
                    fill.color = Color.WHITE
                    canvas.drawRect(RectF(sx - r * 0.14f, -r * 0.52f, sx + r * 0.14f, -r * 0.10f), fill)
                }
                fill.color = 0xFF38BDF8.toInt()
                canvas.drawRect(RectF(-r * 0.56f, r * 0.12f, -r * 0.08f, r * 0.52f), fill)
                canvas.drawRect(RectF(-r * 0.56f, r * 0.12f, -r * 0.08f, r * 0.52f), stroke)
                fill.color = 0xFF78350F.toInt()
                canvas.drawRect(RectF(r * 0.10f, r * 0.14f, r * 0.54f, r * 0.72f), fill)
                canvas.drawRect(RectF(r * 0.10f, r * 0.14f, r * 0.54f, r * 0.72f), stroke)
            }
            "bank" -> {
                val roof = Path().apply {
                    moveTo(-r * 0.88f, -r * 0.24f)
                    lineTo(0f, -r * 0.80f)
                    lineTo(r * 0.88f, -r * 0.24f)
                    close()
                }
                fill.color = 0xFF0F766E.toInt(); canvas.drawPath(roof, fill); canvas.drawPath(roof, stroke)
                fill.color = 0xFFE2E8F0.toInt()
                for (i in 0 until 3) {
                    val px = -r * 0.56f + i * r * 0.56f
                    val col = RectF(px - r * 0.12f, -r * 0.22f, px + r * 0.12f, r * 0.50f)
                    canvas.drawRect(col, fill); canvas.drawRect(col, stroke)
                }
                fill.color = 0xFF0F766E.toInt()
                canvas.drawRoundRect(RectF(-r * 0.86f, r * 0.50f, r * 0.86f, r * 0.72f), r * 0.06f, r * 0.06f, fill)
                canvas.drawRoundRect(RectF(-r * 0.86f, r * 0.50f, r * 0.86f, r * 0.72f), r * 0.06f, r * 0.06f, stroke)
                text.color = 0xFFFACC15.toInt(); text.textSize = r * 0.36f
                drawCenteredText(canvas, "৳", 0f, -r * 0.42f)
            }
            "cash_bundle" -> drawTakaBanknote(canvas, r, "৳১০০০", 0xFF00796B.toInt(), 0xFF10B981.toInt(), 0xFFECFDF5.toInt())
            else -> {
                // Clean open rocket/wallet/cart/device fallback styled with crisp dark cartoon outline
                fill.color = accentColor
                canvas.drawCircle(0f, 0f, r * 0.72f, fill)
                canvas.drawCircle(0f, 0f, r * 0.72f, stroke)
                text.color = Color.WHITE
                text.textSize = r * 0.78f
                val emoji = when (key) {
                    "tablet" -> "📱"
                    "smartwatch" -> "⌚"
                    "mic" -> "🎙️"
                    "speaker" -> "🔊"
                    "delivery" -> "🚚"
                    "cart" -> "🛒"
                    "wallet" -> "👛"
                    "wifi" -> "📶"
                    else -> "✦"
                }
                drawCenteredText(canvas, emoji, 0f, r * 0.02f)
            }
        }
        canvas.restore()
    }

    private fun drawTakaBanknote(canvas: Canvas, r: Float, label: String, c1: Int, c2: Int, light: Int) {
        val nw = r * 1.88f
        val nh = r * 1.02f
        val outlineW = max(2.8f, r * 0.06f)

        // Back stacked notes for authentic cash feel
        canvas.save(); canvas.rotate(-6f); canvas.translate(-r * 0.08f, -r * 0.08f)
        fill.color = c1; canvas.drawRoundRect(RectF(-nw / 2f, -nh / 2f, nw / 2f, nh / 2f), r * 0.10f, r * 0.10f, fill)
        stroke.color = OUTLINE; stroke.strokeWidth = outlineW
        canvas.drawRoundRect(RectF(-nw / 2f, -nh / 2f, nw / 2f, nh / 2f), r * 0.10f, r * 0.10f, stroke)
        canvas.restore()

        // Front note
        val front = RectF(-nw / 2f, -nh / 2f, nw / 2f, nh / 2f)
        fill.shader = LinearGradient(front.left, front.top, front.right, front.bottom, c1, c2, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(front, r * 0.10f, r * 0.10f, fill); fill.shader = null
        stroke.color = OUTLINE; stroke.strokeWidth = outlineW
        canvas.drawRoundRect(front, r * 0.10f, r * 0.10f, stroke)

        // Ornamental inner frame
        val inner = RectF(front.left + r * 0.11f, front.top + r * 0.11f, front.right - r * 0.11f, front.bottom - r * 0.11f)
        stroke.color = light; stroke.strokeWidth = max(2f, r * 0.04f)
        canvas.drawRoundRect(inner, r * 0.06f, r * 0.06f, stroke)

        // Center oval medallion
        fill.color = 0x35FFFFFF
        canvas.drawOval(RectF(-r * 0.44f, -r * 0.36f, r * 0.44f, r * 0.36f), fill)

        text.color = Color.WHITE; text.textSize = r * 0.44f
        drawCenteredText(canvas, label, 0f, r * 0.02f)
    }

    private fun drawBangladeshFlag(canvas: Canvas, r: Float, timeSec: Float) {
        val wave = sin(timeSec * 3.8f) * r * 0.07f
        val poleX = -r * 0.72f
        val flagW = r * 1.44f
        val flagH = r * 0.90f
        val topY = -r * 0.72f

        // Pole
        stroke.color = 0xFFCBD5E1.toInt(); stroke.strokeWidth = r * 0.11f
        canvas.drawLine(poleX, topY - r * 0.12f, poleX, r * 0.88f, stroke)
        stroke.color = OUTLINE; stroke.strokeWidth = max(2.4f, r * 0.045f)
        canvas.drawLine(poleX - r * 0.055f, topY - r * 0.12f, poleX - r * 0.055f, r * 0.88f, stroke)
        fill.color = 0xFFFACC15.toInt()
        canvas.drawCircle(poleX, topY - r * 0.14f, r * 0.10f, fill)
        canvas.drawCircle(poleX, topY - r * 0.14f, r * 0.10f, stroke)

        // Crisp waving green flag cloth
        val flag = Path().apply {
            moveTo(poleX + r * 0.04f, topY)
            quadTo(poleX + flagW * 0.5f, topY + wave, poleX + flagW, topY - wave * 0.6f)
            lineTo(poleX + flagW, topY + flagH - wave * 0.6f)
            quadTo(poleX + flagW * 0.5f, topY + flagH + wave, poleX + r * 0.04f, topY + flagH)
            close()
        }
        fill.color = 0xFF006A4E.toInt(); canvas.drawPath(flag, fill)
        stroke.color = OUTLINE; stroke.strokeWidth = max(3f, r * 0.06f); canvas.drawPath(flag, stroke)

        // Exact Bangladesh red sun circle
        fill.color = 0xFFF42A41.toInt()
        canvas.drawCircle(poleX + flagW * 0.44f, topY + flagH * 0.5f + wave * 0.4f, flagH * 0.28f, fill)
    }

    private fun drawSimpleFlag(canvas: Canvas, r: Float, stripes: IntArray, cantonColor: Int, centerText: String = "") {
        val fw = r * 1.54f; val fh = r * 0.98f
        val rect = RectF(-fw / 2f, -fh / 2f, fw / 2f, fh / 2f)
        val sh = fh / stripes.size
        stripes.forEachIndexed { i, col ->
            fill.color = col
            canvas.drawRect(RectF(rect.left, rect.top + i * sh, rect.right, rect.top + (i + 1) * sh), fill)
        }
        fill.color = cantonColor
        canvas.drawRect(RectF(rect.left, rect.top, rect.left + fw * 0.36f, rect.top + fh * 0.52f), fill)
        stroke.color = OUTLINE; stroke.strokeWidth = max(3f, r * 0.06f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, stroke)
        if (centerText.isNotBlank()) {
            text.textSize = r * 0.48f; text.color = Color.WHITE
            drawCenteredText(canvas, centerText, 0f, 0f)
        }
    }

    private fun drawRocketSilhouette(canvas: Canvas, cx: Float, cy: Float, s: Float, bodyCol: Int, flameCol: Int) {
        canvas.save(); canvas.translate(cx, cy); canvas.rotate(45f)
        val flame = Path().apply {
            moveTo(-s * 0.18f, s * 0.42f); lineTo(0f, s * 0.88f); lineTo(s * 0.18f, s * 0.42f); close()
        }
        fill.color = flameCol; canvas.drawPath(flame, fill)
        val body = Path().apply {
            moveTo(0f, -s * 0.78f)
            quadTo(s * 0.34f, -s * 0.24f, s * 0.26f, s * 0.42f)
            lineTo(-s * 0.26f, s * 0.42f)
            quadTo(-s * 0.34f, -s * 0.24f, 0f, -s * 0.78f)
            close()
        }
        fill.color = bodyCol; canvas.drawPath(body, fill)
        fill.color = 0xFF8C3494.toInt(); canvas.drawCircle(0f, -s * 0.14f, s * 0.14f, fill)
        canvas.restore()
    }

    private fun drawMusicNote(canvas: Canvas, dx: Float, dy: Float, s: Float, color: Int) {
        fill.color = color; stroke.color = color; stroke.strokeWidth = s * 0.18f
        canvas.drawLine(dx + s * 0.08f, dy - s * 0.54f, dx + s * 0.08f, dy + s * 0.28f, stroke)
        canvas.drawArc(RectF(dx + s * 0.08f, dy - s * 0.78f, dx + s * 0.64f, dy - s * 0.18f), 180f, -90f, false, stroke)
        canvas.drawCircle(dx - s * 0.16f, dy + s * 0.32f, s * 0.24f, fill)
    }

    private fun drawCenteredText(canvas: Canvas, str: String, cx: Float, cy: Float) {
        val fm = text.fontMetrics
        canvas.drawText(str, cx, cy - (fm.ascent + fm.descent) / 2f, text)
    }
}
