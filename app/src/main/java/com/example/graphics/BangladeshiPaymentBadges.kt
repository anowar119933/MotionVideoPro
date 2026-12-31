package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.sin

/**
 * Branded vector badge renderer for Bangladeshi Mobile Banking (MFS),
 * commercial banks, and international/local payment gateways & cards.
 */
object BangladeshiPaymentBadges {

    data class BrandBadge(
        val key: String,
        val displayName: String,
        val shortMark: String,
        val primaryHex: Int,
        val secondaryHex: Int,
        val textHex: Int,
        val category: String,
        val keywords: List<String>
    )

    val BRANDS: List<BrandBadge> = listOf(
        // Mobile Financial Services (MFS)
        BrandBadge("bkash", "bKash", "৳", 0xFFE2136E.toInt(), 0xFFB00B55.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("bkash", "বিকাশ", "b-kash")),
        BrandBadge("nagad", "Nagad", "ন", 0xFFF6921E.toInt(), 0xFFD9480F.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("nagad", "নগদ")),
        BrandBadge("rocket", "Rocket", "R", 0xFF8C3494.toInt(), 0xFF5B1B61.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("rocket", "রকেট")),
        BrandBadge("upay", "Upay", "U", 0xFF0055A5.toInt(), 0xFFFACC15.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("upay", "উপায়", "উপায়")),
        BrandBadge("mcash", "mCash", "m", 0xFF00843D.toInt(), 0xFF005C2A.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("mcash", "এমক্যাশ")),
        BrandBadge("tap", "Tap", "T", 0xFFF97316.toInt(), 0xFF0284C7.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("tap app", "ট্যাপ অ্যাপ", "ট্যাপ পে", "ট্যাপ", "tap")),
        BrandBadge("ipay", "iPay", "iP", 0xFF00B49D.toInt(), 0xFFF97316.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("ipay", "i-pay", "আইপে", "আই-পে")),
        BrandBadge("mycash", "MyCash", "M", 0xFF0284C7.toInt(), 0xFF0369A1.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("mycash", "মাইক্যাশ")),
        BrandBadge("okwallet", "OK Wallet", "OK", 0xFFDC2626.toInt(), 0xFF991B1B.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("ok wallet", "ওকে ওয়ালেট")),
        BrandBadge("surecash", "SureCash", "S", 0xFFE11D48.toInt(), 0xFF0369A1.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("surecash", "শিওরক্যাশ", "সিওরক্যাশ")),
        BrandBadge("telecash", "TeleCash", "৳", 0xFF2563EB.toInt(), 0xFF1E3A8A.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("telecash", "টেলিক্যাশ")),
        BrandBadge("islamicwallet", "Islamic Wallet", "IW", 0xFF047857.toInt(), 0xFF064E3B.toInt(), 0xFFFDE047.toInt(), "MFS", listOf("islamic wallet", "ইসলামিক ওয়ালেট", "ইসলামিক ওয়ালেট")),
        BrandBadge("rupalicash", "Rupali Cash", "RC", 0xFF1D4ED8.toInt(), 0xFF1E3A8A.toInt(), 0xFFFDE047.toInt(), "MFS", listOf("rupali cash", "rupali bank cash", "রূপালী ব্যাংক ক্যাশ", "রূপালী ক্যাশ")),
        BrandBadge("firstcash", "FirstCash", "FC", 0xFF059669.toInt(), 0xFF14532D.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("firstcash", "ফার্স্টক্যাশ")),
        BrandBadge("meghnapay", "MeghnaPay", "MP", 0xFF0284C7.toInt(), 0xFF0C4A6E.toInt(), 0xFF38BDF8.toInt(), "MFS", listOf("meghnapay", "মেঘনাপে")),
        BrandBadge("fastpay", "FastPay", "FP", 0xFFDC2626.toInt(), 0xFF7F1D1D.toInt(), 0xFFFDE047.toInt(), "MFS", listOf("fastpay", "ফাস্টপে")),
        BrandBadge("cellfin", "CellFin", "CF", 0xFF10B981.toInt(), 0xFF047857.toInt(), 0xFFFFFFFF.toInt(), "Wallet", listOf("cellfin", "সেলফিন")),
        BrandBadge("citytouch", "Citytouch", "CT", 0xFF1E3A5F.toInt(), 0xFF16A34A.toInt(), 0xFFFFFFFF.toInt(), "Wallet", listOf("citytouch", "সিটিটাচ", "সিটি টাচ")),
        BrandBadge("nexuspay", "NexusPay", "NP", 0xFF172554.toInt(), 0xFF0284C7.toInt(), 0xFFFFFFFF.toInt(), "Wallet", listOf("nexuspay", "নেক্সাসপে", "নেক্সাস পে")),
        BrandBadge("banglaqr", "Bangla QR", "QR", 0xFF006A4E.toInt(), 0xFFF42A41.toInt(), 0xFFFFFFFF.toInt(), "QR", listOf("bangla qr", "banglaqr", "বাংলা কিউআর")),

        // Banks
        BrandBadge("sonali", "Sonali Bank", "SB", 0xFF006A4E.toInt(), 0xFF064E3B.toInt(), 0xFFFACC15.toInt(), "Bank", listOf("sonali", "সোনালী ব্যাংক")),
        BrandBadge("islami", "Islami Bank", "IB", 0xFF007A33.toInt(), 0xFF044720.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("islami bank", "ইসলামী ব্যাংক", "cellfin")),
        BrandBadge("dbbl", "Dutch-Bangla", "DB", 0xFF005A32.toInt(), 0xFF003B21.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("dbbl", "dutch-bangla", "ডাচ বাংলা", "ডাচ-বাংলা")),
        BrandBadge("city", "City Bank", "CB", 0xFFDC2626.toInt(), 0xFF7F1D1D.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("city bank", "citytouch", "সিটি ব্যাংক")),
        BrandBadge("brac", "BRAC Bank", "BB", 0xFF0054A6.toInt(), 0xFF003366.toInt(), 0xFFFACC15.toInt(), "Bank", listOf("brac bank", "ব্র্যাক ব্যাংক", "astha")),
        BrandBadge("bankasia", "Bank Asia", "BA", 0xFF004B87.toInt(), 0xFF002D54.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("bank asia", "ব্যাংক এশিয়া")),
        BrandBadge("ebl", "EBL Skybanking", "EB", 0xFF0284C7.toInt(), 0xFFFACC15.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("ebl skybanking", "skybanking", "ebl", "eastern bank", "ইবিএল", "স্কাইব্যাংকিং")),
        BrandBadge("prime", "Prime Bank", "PB", 0xFF0284C7.toInt(), 0xFF0C4A6E.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("prime bank", "প্রাইম ব্যাংক")),
        BrandBadge("pubali", "Pubali Bank", "PL", 0xFF15803D.toInt(), 0xFF14532D.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("pubali", "পূবালী ব্যাংক")),
        BrandBadge("agrani", "Agrani Bank", "AB", 0xFF047857.toInt(), 0xFF064E3B.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("agrani", "অগ্রণী ব্যাংক")),
        BrandBadge("janata", "Janata Bank", "JB", 0xFF0369A1.toInt(), 0xFF0C4A6E.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("janata", "জনতা ব্যাংক")),
        BrandBadge("rupali", "Rupali Bank", "RB", 0xFF1D4ED8.toInt(), 0xFF1E3A8A.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("rupali", "রূপালী ব্যাংক")),
        BrandBadge("alarafah", "Al-Arafah", "AA", 0xFF166534.toInt(), 0xFF052E16.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("al-arafah", "আল-আরাফাহ")),
        BrandBadge("national", "National Bank", "NB", 0xFF0F766E.toInt(), 0xFF134E4A.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("national bank", "ন্যাশনাল ব্যাংক")),
        BrandBadge("trust", "Trust Bank", "TB", 0xFF14532D.toInt(), 0xFF052E16.toInt(), 0xFFFDE047.toInt(), "Bank", listOf("trust bank", "ট্রাস্ট ব্যাংক")),
        BrandBadge("mtb", "MTB Bank", "MT", 0xFF10B981.toInt(), 0xFF047857.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("mtb", "mutual trust", "এমটিবি")),
        BrandBadge("ucb", "UCB Bank", "UC", 0xFFDC2626.toInt(), 0xFF0F172A.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("ucb", "ইউসিবি")),
        BrandBadge("scb", "Std Chartered", "SC", 0xFF0284C7.toInt(), 0xFF16A34A.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("standard chartered", "স্ট্যান্ডার্ড চার্টার্ড")),

        // Gateways & Cards
        BrandBadge("ekpay", "Ekpay", "EP", 0xFF006A4E.toInt(), 0xFF065F46.toInt(), 0xFFFDE047.toInt(), "Gateway", listOf("ekpay", "একপে", "এ-চালান", "ই-চালান", "echallan", "a-challan")),
        BrandBadge("uddoktapay", "UddoktaPay", "UP", 0xFF6366F1.toInt(), 0xFF4338CA.toInt(), 0xFFFFFFFF.toInt(), "Gateway", listOf("uddoktapay", "উদ্যোক্তাপে")),
        BrandBadge("sslcommerz", "SSLCommerz", "SS", 0xFF1E3A8A.toInt(), 0xFF0284C7.toInt(), 0xFFFFFFFF.toInt(), "Gateway", listOf("sslcommerz", "এসএসএলকমার্জ")),
        BrandBadge("shurjopay", "ShurjoPay", "SP", 0xFFF97316.toInt(), 0xFFEA580C.toInt(), 0xFFFFFFFF.toInt(), "Gateway", listOf("shurjopay", "সূর্যপে")),
        BrandBadge("aamarpay", "AamarPay", "AP", 0xFFEA580C.toInt(), 0xFF1E293B.toInt(), 0xFFFFFFFF.toInt(), "Gateway", listOf("aamarpay", "আমারপে")),
        BrandBadge("visa", "VISA", "V", 0xFF1A1F71.toInt(), 0xFF2563EB.toInt(), 0xFFFACC15.toInt(), "Card", listOf("visa", "ভিসা")),
        BrandBadge("mastercard", "Mastercard", "MC", 0xFFEB001B.toInt(), 0xFFF79E1B.toInt(), 0xFFFFFFFF.toInt(), "Card", listOf("mastercard", "মাস্টারকার্ড")),
        BrandBadge("redotpay", "RedotPay", "RP", 0xFFDC2626.toInt(), 0xFF0F172A.toInt(), 0xFFFFFFFF.toInt(), "Card", listOf("redotpay", "রেডটপে")),
        BrandBadge("paypal", "PayPal", "PP", 0xFF003087.toInt(), 0xFF009CDE.toInt(), 0xFFFFFFFF.toInt(), "Gateway", listOf("paypal", "পেপাল")),
        BrandBadge("binance", "Binance", "BN", 0xFFF3BA2F.toInt(), 0xFF0F172A.toInt(), 0xFF0F172A.toInt(), "Crypto", listOf("binance", "বাইনান্স", "crypto", "usdt"))
    )

    fun findByKey(key: String): BrandBadge? = BRANDS.firstOrNull { it.key == key }

    fun matchBrand(lowerText: String): BrandBadge? = BRANDS.firstOrNull { badge ->
        badge.keywords.any { kw -> lowerText.contains(kw.lowercase()) }
    }

    fun drawBadge(canvas: Canvas, brand: BrandBadge, cx: Float, cy: Float, width: Float, height: Float, t: Float) {
        val pulse = 1.0f + 0.045f * sin(t * 5.2f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(pulse, pulse)

        val r = RectF(-width / 2f, -height / 2f, width / 2f, height / 2f)
        val cr = height * 0.34f
        paint.color = 0x66000000
        canvas.drawRoundRect(RectF(r.left + 4f, r.top + 6f, r.right + 4f, r.bottom + 7f), cr, cr, paint)

        paint.shader = LinearGradient(
            r.left, r.top, r.right, r.bottom,
            intArrayOf(brand.primaryHex, brand.secondaryHex), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(r, cr, cr, paint)
        paint.shader = null

        stroke.color = 0xEEFFFFFF.toInt()
        stroke.strokeWidth = 3.5f
        canvas.drawRoundRect(r, cr, cr, stroke)

        // Left circular emblem chip with authentic mini brand mark
        val chipR = height * 0.32f
        val chipX = r.left + chipR + 12f
        paint.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(chipX, 0f, chipR, paint)
        drawAuthenticMarkOnly(canvas, brand, chipX, 0f, chipR * 0.86f)

        // Official brand label
        paint.color = brand.textHex
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = (height * 0.35f).coerceIn(14f, 28f)
        canvas.drawText(brand.displayName, chipX + chipR + 10f, paint.textSize * 0.34f, paint)

        canvas.restore()
    }

    /**
     * Crisp, unclipped 1:1 authentic brand emblem (white rounded card + real colorful vector mark).
     */
    fun drawCleanLogoMark(canvas: Canvas, brand: BrandBadge, cx: Float, cy: Float, radius: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val r = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        val cr = radius * 0.36f

        // Crisp white card base so colorful brand marks pop vibrantly just like official app badges
        paint.shader = null
        paint.color = 0xFFFCFDFF.toInt()
        canvas.drawRoundRect(r, cr, cr, paint)
        stroke.color = Color.argb(120, Color.red(brand.primaryHex), Color.green(brand.primaryHex), Color.blue(brand.primaryHex))
        stroke.strokeWidth = (radius * 0.08f).coerceAtLeast(1.6f)
        canvas.drawRoundRect(r, cr, cr, stroke)

        drawAuthenticMarkOnly(canvas, brand, cx, cy, radius * 0.80f)
    }

    private fun drawAuthenticMarkOnly(canvas: Canvas, brand: BrandBadge, cx: Float, cy: Float, r: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val path = android.graphics.Path()
        val rect = RectF()

        when (brand.key) {
            "bkash" -> {
                // Iconic pink origami flying bird mark
                val p1 = Path().apply {
                    moveTo(cx - r * 0.82f, cy - r * 0.56f)
                    lineTo(cx - r * 0.05f, cy - r * 0.14f)
                    lineTo(cx - r * 0.42f, cy + r * 0.22f)
                    close()
                }
                paint.color = 0xFFE2136E.toInt(); canvas.drawPath(p1, paint)
                val p2 = Path().apply {
                    moveTo(cx - r * 0.05f, cy - r * 0.14f)
                    lineTo(cx + r * 0.48f, cy - r * 0.48f)
                    lineTo(cx + r * 0.28f, cy + r * 0.18f)
                    close()
                }
                paint.color = 0xFFC51162.toInt(); canvas.drawPath(p2, paint)
                val p3 = Path().apply {
                    moveTo(cx - r * 0.42f, cy + r * 0.22f)
                    lineTo(cx + r * 0.28f, cy + r * 0.18f)
                    lineTo(cx - r * 0.24f, cy + r * 0.82f)
                    close()
                }
                paint.color = 0xFFF43F8C.toInt(); canvas.drawPath(p3, paint)
                val p4 = Path().apply {
                    moveTo(cx + r * 0.48f, cy - r * 0.48f)
                    lineTo(cx + r * 0.88f, cy - r * 0.22f)
                    lineTo(cx + r * 0.46f, cy + r * 0.04f)
                    close()
                }
                paint.color = 0xFFD81B60.toInt(); canvas.drawPath(p4, paint)
                val p5 = Path().apply {
                    moveTo(cx - r * 0.05f, cy - r * 0.14f)
                    lineTo(cx - r * 0.16f, cy - r * 0.84f)
                    lineTo(cx + r * 0.48f, cy - r * 0.48f)
                    close()
                }
                paint.color = 0xFFEC407A.toInt(); canvas.drawPath(p5, paint)
            }
            "nagad" -> {
                // Iconic Nagad orange-red sweeping swirl wheel + center flame
                paint.shader = LinearGradient(
                    cx - r, cy - r, cx + r, cy + r,
                    intArrayOf(0xFFEA1D25.toInt(), 0xFFF7941D.toInt()), null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, r * 0.88f, paint)
                paint.shader = null
                stroke.color = Color.WHITE
                stroke.strokeWidth = (r * 0.16f).coerceAtLeast(1.8f)
                rect.set(cx - r * 0.56f, cy - r * 0.56f, cx + r * 0.56f, cy + r * 0.56f)
                canvas.drawArc(rect, -60f, 110f, false, stroke)
                canvas.drawArc(rect, 110f, 120f, false, stroke)
                paint.color = Color.WHITE
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = r * 0.96f
                canvas.drawText("ন", cx, cy + paint.textSize * 0.34f, paint)
            }
            "rocket" -> {
                // Iconic Rocket purple diagonal paper plane + streak
                paint.color = 0xFF8C3494.toInt()
                canvas.drawCircle(cx, cy, r * 0.88f, paint)
                path.moveTo(cx - r * 0.58f, cy + r * 0.08f)
                path.lineTo(cx + r * 0.60f, cy - r * 0.52f)
                path.lineTo(cx + r * 0.18f, cy + r * 0.60f)
                path.lineTo(cx - r * 0.02f, cy + r * 0.12f)
                path.close()
                paint.color = Color.WHITE
                canvas.drawPath(path, paint)
                path.reset()
                path.moveTo(cx - r * 0.02f, cy + r * 0.12f)
                path.lineTo(cx + r * 0.42f, cy - r * 0.34f)
                path.lineTo(cx + r * 0.18f, cy + r * 0.60f)
                path.close()
                paint.color = 0xFFE9D5FF.toInt()
                canvas.drawPath(path, paint)
            }
            "upay" -> {
                // Iconic Upay yellow + blue dual-node smiling U
                stroke.color = 0xFFFACC15.toInt()
                stroke.strokeWidth = r * 0.28f
                rect.set(cx - r * 0.56f, cy - r * 0.46f, cx + r * 0.56f, cy + r * 0.68f)
                canvas.drawArc(rect, 0f, 180f, false, stroke)
                stroke.color = 0xFF0066B3.toInt()
                canvas.drawArc(rect, 0f, 92f, false, stroke)
                paint.color = 0xFFFACC15.toInt()
                canvas.drawCircle(cx - r * 0.54f, cy - r * 0.50f, r * 0.22f, paint)
                paint.color = 0xFF0066B3.toInt()
                canvas.drawCircle(cx + r * 0.54f, cy - r * 0.50f, r * 0.22f, paint)
            }
            "tap" -> {
                // Iconic Tap tapping hand + orange/blue contactless ripple arcs
                stroke.color = 0xFFEA580C.toInt()
                stroke.strokeWidth = (r * 0.11f).coerceAtLeast(1.6f)
                listOf(0.42f, 0.66f).forEach { f ->
                    rect.set(cx + r * 0.04f - r * f, cy - r * 0.24f - r * f, cx + r * 0.04f + r * f, cy - r * 0.24f + r * f)
                    canvas.drawArc(rect, -85f, 80f, false, stroke)
                }
                stroke.color = 0xFF0284C7.toInt()
                rect.set(cx + r * 0.04f - r * 0.88f, cy - r * 0.24f - r * 0.88f, cx + r * 0.04f + r * 0.88f, cy - r * 0.24f + r * 0.88f)
                canvas.drawArc(rect, -82f, 70f, false, stroke)
                // Tapping stylized hand silhouette
                paint.color = 0xFFF97316.toInt()
                path.moveTo(cx - r * 0.58f, cy + r * 0.18f)
                path.lineTo(cx - r * 0.06f, cy - r * 0.34f)
                path.lineTo(cx + r * 0.16f, cy - r * 0.12f)
                path.lineTo(cx - r * 0.20f, cy + r * 0.24f)
                path.lineTo(cx + r * 0.08f, cy + r * 0.52f)
                path.lineTo(cx - r * 0.34f, cy + r * 0.84f)
                path.lineTo(cx - r * 0.72f, cy + r * 0.44f)
                path.close()
                canvas.drawPath(path, paint)
            }
            "cellfin" -> {
                // Iconic CellFin emerald + teal swirl sphere
                paint.shader = LinearGradient(
                    cx - r, cy - r, cx + r, cy + r,
                    intArrayOf(0xFF22C55E.toInt(), 0xFF0D9488.toInt(), 0xFF065F46.toInt()), null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, r * 0.84f, paint)
                paint.shader = null
                stroke.color = Color.WHITE
                stroke.strokeWidth = r * 0.22f
                rect.set(cx - r * 0.46f, cy - r * 0.46f, cx + r * 0.46f, cy + r * 0.46f)
                canvas.drawArc(rect, -150f, 150f, false, stroke)
                canvas.drawArc(rect, 30f, 150f, false, stroke)
            }
            "ipay" -> {
                // Iconic iPay orange 'i' + teal 'Pay' bold lockup
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                paint.textAlign = Paint.Align.LEFT
                paint.textSize = r * 0.94f
                paint.color = 0xFFF97316.toInt()
                canvas.drawText("i", cx - r * 0.82f, cy + r * 0.32f, paint)
                paint.color = 0xFF00B49D.toInt()
                paint.textSize = r * 0.72f
                canvas.drawText("Pay", cx - r * 0.44f, cy + r * 0.28f, paint)
            }
            "surecash" -> {
                // Iconic SureCash red-yellow-blue interlocking swirl circle
                rect.set(cx - r * 0.84f, cy - r * 0.84f, cx + r * 0.84f, cy + r * 0.84f)
                paint.color = 0xFFE11D48.toInt()
                canvas.drawArc(rect, 180f, 180f, true, paint)
                paint.color = 0xFF1D4ED8.toInt()
                canvas.drawArc(rect, 0f, 180f, true, paint)
                stroke.color = 0xFFFACC15.toInt()
                stroke.strokeWidth = r * 0.24f
                canvas.drawLine(cx - r * 0.68f, cy + r * 0.14f, cx + r * 0.68f, cy - r * 0.14f, stroke)
                stroke.color = Color.WHITE
                stroke.strokeWidth = r * 0.12f
                canvas.drawLine(cx - r * 0.72f, cy + r * 0.28f, cx + r * 0.72f, cy - r * 0.02f, stroke)
            }
            "nexuspay" -> {
                // Iconic DBBL NexusPay navy card with sweeping red/green/white ribbon arcs
                rect.set(cx - r * 0.92f, cy - r * 0.62f, cx + r * 0.92f, cy + r * 0.62f)
                paint.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, 0xFF0F2958.toInt(), 0xFF1E3A8A.toInt(), Shader.TileMode.CLAMP)
                canvas.drawRoundRect(rect, r * 0.20f, r * 0.20f, paint)
                paint.shader = null
                stroke.color = 0xFFFFFFFF.toInt()
                stroke.strokeWidth = r * 0.10f
                canvas.drawArc(RectF(cx - r * 0.10f, cy - r * 0.42f, cx + r * 1.15f, cy + r * 1.05f), 175f, 95f, false, stroke)
                stroke.color = 0xFFEF4444.toInt()
                canvas.drawArc(RectF(cx + r * 0.04f, cy - r * 0.30f, cx + r * 1.25f, cy + r * 1.12f), 175f, 95f, false, stroke)
                stroke.color = 0xFF22C55E.toInt()
                canvas.drawArc(RectF(cx + r * 0.18f, cy - r * 0.18f, cx + r * 1.35f, cy + r * 1.20f), 175f, 95f, false, stroke)
                paint.color = Color.WHITE
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textAlign = Paint.Align.LEFT
                paint.textSize = r * 0.32f
                canvas.drawText("Nexus", cx - r * 0.78f, cy - r * 0.18f, paint)
                paint.color = 0xFF38BDF8.toInt()
                canvas.drawText("Pay", cx - r * 0.78f, cy + r * 0.18f, paint)
            }
            "citytouch" -> {
                // Iconic Citytouch dark navy rounded square with emerald corner & crisp white C
                rect.set(cx - r * 0.88f, cy - r * 0.88f, cx + r * 0.88f, cy + r * 0.88f)
                paint.color = 0xFF172554.toInt()
                canvas.drawRoundRect(rect, r * 0.38f, r * 0.38f, paint)
                path.moveTo(cx + r * 0.10f, cy + r * 0.88f)
                path.lineTo(cx + r * 0.88f, cy + r * 0.88f)
                path.lineTo(cx + r * 0.88f, cy + r * 0.10f)
                path.lineTo(cx + r * 0.25f, cy + r * 0.10f)
                path.close()
                paint.color = 0xFF22C55E.toInt()
                canvas.drawPath(path, paint)
                stroke.color = Color.WHITE
                stroke.strokeWidth = r * 0.24f
                rect.set(cx - r * 0.48f, cy - r * 0.48f, cx + r * 0.48f, cy + r * 0.48f)
                canvas.drawArc(rect, 45f, 270f, false, stroke)
            }
            "ebl" -> {
                // Iconic EBL Skybanking blue wing-cloud + bold label
                stroke.color = 0xFF0284C7.toInt()
                stroke.strokeWidth = r * 0.13f
                rect.set(cx - r * 0.62f, cy - r * 0.62f, cx + r * 0.62f, cy + r * 0.18f)
                canvas.drawArc(rect, 180f, 180f, false, stroke)
                paint.color = 0xFF0284C7.toInt()
                path.moveTo(cx - r * 0.12f, cy - r * 0.20f)
                path.quadTo(cx + r * 0.42f, cy - r * 0.56f, cx + r * 0.82f, cy - r * 0.72f)
                path.quadTo(cx + r * 0.56f, cy - r * 0.18f, cx - r * 0.12f, cy - r * 0.20f)
                path.close()
                canvas.drawPath(path, paint)
                paint.color = 0xFF0369A1.toInt()
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = r * 0.66f
                canvas.drawText("EBL", cx, cy + r * 0.58f, paint)
            }
            "brac" -> {
                // Iconic BRAC Bank gold square frame + blue diagonal split + golden 8-ray starburst
                rect.set(cx - r * 0.86f, cy - r * 0.86f, cx + r * 0.86f, cy + r * 0.86f)
                paint.color = 0xFF0072CE.toInt()
                canvas.drawRect(rect, paint)
                path.moveTo(cx + r * 0.86f, cy - r * 0.86f)
                path.lineTo(cx + r * 0.86f, cy + r * 0.86f)
                path.lineTo(cx - r * 0.86f, cy + r * 0.86f)
                path.close()
                paint.color = 0xFFEAB308.toInt()
                canvas.drawPath(path, paint)
                stroke.color = 0xFFFACC15.toInt()
                stroke.strokeWidth = r * 0.14f
                canvas.drawRect(rect, stroke)
                paint.color = 0xFFFEF08A.toInt()
                for (i in 0 until 8) {
                    val ang = i * Math.PI / 4.0
                    val rad = if (i % 2 == 0) r * 0.70f else r * 0.42f
                    canvas.save()
                    canvas.translate(cx, cy)
                    canvas.rotate((ang * 180.0 / Math.PI).toFloat())
                    val spike = Path().apply {
                        moveTo(0f, -rad); lineTo(r * 0.12f, 0f); lineTo(0f, rad * 0.25f); lineTo(-r * 0.12f, 0f); close()
                    }
                    canvas.drawPath(spike, paint)
                    canvas.restore()
                }
            }
            "mastercard" -> {
                val cr2 = r * 0.50f
                paint.color = 0xFFEB001B.toInt()
                canvas.drawCircle(cx - r * 0.28f, cy, cr2, paint)
                paint.color = 0xCCF79E1B.toInt()
                canvas.drawCircle(cx + r * 0.28f, cy, cr2, paint)
            }
            "visa" -> {
                paint.color = 0xFF1A1F71.toInt()
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = r * 0.86f
                canvas.drawText("VISA", cx, cy + paint.textSize * 0.34f, paint)
            }
            "paypal" -> {
                paint.color = 0xFF003087.toInt()
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = r * 1.25f
                canvas.drawText("P", cx - r * 0.14f, cy + paint.textSize * 0.32f, paint)
                paint.color = 0xFF009CDE.toInt()
                canvas.drawText("P", cx + r * 0.16f, cy + paint.textSize * 0.44f, paint)
            }
            "binance" -> {
                paint.color = 0xFF181A20.toInt()
                canvas.drawCircle(cx, cy, r * 0.90f, paint)
                paint.color = 0xFFF3BA2F.toInt()
                val d = r * 0.48f
                path.moveTo(cx, cy - d); path.lineTo(cx + d, cy); path.lineTo(cx, cy + d); path.lineTo(cx - d, cy); path.close()
                canvas.drawPath(path, paint)
                paint.color = 0xFF181A20.toInt()
                path.reset()
                path.moveTo(cx, cy - d * 0.50f); path.lineTo(cx + d * 0.50f, cy); path.lineTo(cx, cy + d * 0.50f); path.lineTo(cx - d * 0.50f, cy); path.close()
                canvas.drawPath(path, paint)
                paint.color = 0xFFF3BA2F.toInt()
                canvas.drawCircle(cx, cy, d * 0.22f, paint)
            }
            else -> {
                paint.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, brand.primaryHex, brand.secondaryHex, Shader.TileMode.CLAMP)
                canvas.drawCircle(cx, cy, r * 0.88f, paint)
                paint.shader = null
                paint.color = brand.textHex
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = if (brand.shortMark.length >= 2) r * 0.78f else r * 1.05f
                canvas.drawText(brand.shortMark, cx, cy + paint.textSize * 0.34f, paint)
            }
        }
    }
}
