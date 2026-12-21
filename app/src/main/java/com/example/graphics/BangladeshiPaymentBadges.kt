package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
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
        BrandBadge("tap", "Tap", "T", 0xFF16A34A.toInt(), 0xFF14532D.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("tap", "ট্যাপ")),
        BrandBadge("mycash", "MyCash", "M", 0xFF0284C7.toInt(), 0xFF0369A1.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("mycash", "মাইক্যাশ")),
        BrandBadge("okwallet", "OK Wallet", "OK", 0xFFDC2626.toInt(), 0xFF991B1B.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("ok wallet", "ওকে ওয়ালেট")),
        BrandBadge("surecash", "SureCash", "S", 0xFFEA580C.toInt(), 0xFF9A3412.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("surecash", "শিওরক্যাশ")),
        BrandBadge("telecash", "TeleCash", "৳", 0xFF2563EB.toInt(), 0xFF1E3A8A.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("telecash", "টেলিক্যাশ")),
        BrandBadge("islamicwallet", "Islamic Wallet", "IW", 0xFF047857.toInt(), 0xFF064E3B.toInt(), 0xFFFDE047.toInt(), "MFS", listOf("islamic wallet", "ইসলামিক ওয়ালেট", "ইসলামিক ওয়ালেট")),
        BrandBadge("rupalicash", "Rupali Cash", "RC", 0xFF1D4ED8.toInt(), 0xFF1E3A8A.toInt(), 0xFFFDE047.toInt(), "MFS", listOf("rupali cash", "rupali bank cash", "রূপালী ব্যাংক ক্যাশ", "রূপালী ক্যাশ")),
        BrandBadge("firstcash", "FirstCash", "FC", 0xFF059669.toInt(), 0xFF14532D.toInt(), 0xFFFFFFFF.toInt(), "MFS", listOf("firstcash", "ফার্স্টক্যাশ")),
        BrandBadge("meghnapay", "MeghnaPay", "MP", 0xFF0284C7.toInt(), 0xFF0C4A6E.toInt(), 0xFF38BDF8.toInt(), "MFS", listOf("meghnapay", "মেঘনাপে")),
        BrandBadge("fastpay", "FastPay", "FP", 0xFFDC2626.toInt(), 0xFF7F1D1D.toInt(), 0xFFFDE047.toInt(), "MFS", listOf("fastpay", "ফাস্টপে")),
        BrandBadge("cellfin", "CellFin", "CF", 0xFF007A33.toInt(), 0xFF052E16.toInt(), 0xFFFACC15.toInt(), "Wallet", listOf("cellfin", "সেলফিন")),
        BrandBadge("citytouch", "Citytouch", "CT", 0xFFDC2626.toInt(), 0xFF0F172A.toInt(), 0xFFFFFFFF.toInt(), "Wallet", listOf("citytouch", "সিটিটাচ")),
        BrandBadge("nexuspay", "NexusPay", "NP", 0xFF005A32.toInt(), 0xFF022C22.toInt(), 0xFF34D399.toInt(), "Wallet", listOf("nexuspay", "নেক্সাসপে")),
        BrandBadge("banglaqr", "Bangla QR", "QR", 0xFF006A4E.toInt(), 0xFFF42A41.toInt(), 0xFFFFFFFF.toInt(), "QR", listOf("bangla qr", "banglaqr", "বাংলা কিউআর")),

        // Banks
        BrandBadge("sonali", "Sonali Bank", "SB", 0xFF006A4E.toInt(), 0xFF064E3B.toInt(), 0xFFFACC15.toInt(), "Bank", listOf("sonali", "সোনালী ব্যাংক")),
        BrandBadge("islami", "Islami Bank", "IB", 0xFF007A33.toInt(), 0xFF044720.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("islami bank", "ইসলামী ব্যাংক", "cellfin")),
        BrandBadge("dbbl", "Dutch-Bangla", "DB", 0xFF005A32.toInt(), 0xFF003B21.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("dbbl", "dutch-bangla", "ডাচ বাংলা", "ডাচ-বাংলা")),
        BrandBadge("city", "City Bank", "CB", 0xFFDC2626.toInt(), 0xFF7F1D1D.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("city bank", "citytouch", "সিটি ব্যাংক")),
        BrandBadge("brac", "BRAC Bank", "BB", 0xFF0054A6.toInt(), 0xFF003366.toInt(), 0xFFFACC15.toInt(), "Bank", listOf("brac bank", "ব্র্যাক ব্যাংক", "astha")),
        BrandBadge("bankasia", "Bank Asia", "BA", 0xFF004B87.toInt(), 0xFF002D54.toInt(), 0xFFFFFFFF.toInt(), "Bank", listOf("bank asia", "ব্যাংক এশিয়া")),
        BrandBadge("ebl", "EBL Bank", "EB", 0xFFFACC15.toInt(), 0xFFCA8A04.toInt(), 0xFF0F172A.toInt(), "Bank", listOf("ebl", "eastern bank", "ইবিএল")),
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

        // Left circular emblem chip
        val chipR = height * 0.30f
        val chipX = r.left + chipR + 14f
        paint.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(chipX, 0f, chipR, paint)
        paint.color = brand.primaryHex
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = chipR * 0.96f
        canvas.drawText(brand.shortMark, chipX, chipR * 0.34f, paint)

        // Official brand label
        paint.color = brand.textHex
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = (height * 0.38f).coerceIn(18f, 30f)
        canvas.drawText(brand.displayName, chipX + chipR + 12f, paint.textSize * 0.34f, paint)

        canvas.restore()
    }

    /**
     * Crisp, unclipped 1:1 brand emblem (no pulsing pill or extra badge border).
     */
    fun drawCleanLogoMark(canvas: Canvas, brand: BrandBadge, cx: Float, cy: Float, radius: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val r = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        val cr = radius * 0.42f

        paint.shader = LinearGradient(
            r.left, r.top, r.right, r.bottom,
            intArrayOf(brand.primaryHex, brand.secondaryHex), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(r, cr, cr, paint)
        paint.shader = null

        stroke.color = 0xAAFFFFFF.toInt()
        stroke.strokeWidth = (radius * 0.08f).coerceAtLeast(1.5f)
        canvas.drawRoundRect(r, cr, cr, stroke)

        when (brand.key) {
            "mastercard" -> {
                val cr2 = radius * 0.44f
                paint.color = 0xFFEB001B.toInt()
                canvas.drawCircle(cx - radius * 0.24f, cy, cr2, paint)
                paint.color = 0xCCF79E1B.toInt()
                canvas.drawCircle(cx + radius * 0.24f, cy, cr2, paint)
            }
            "bkash" -> {
                // Crisp white emblem mark
                paint.color = Color.WHITE
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = radius * 1.15f
                canvas.drawText("৳", cx, cy + paint.textSize * 0.34f, paint)
            }
            else -> {
                paint.color = brand.textHex
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = if (brand.shortMark.length >= 2) radius * 0.78f else radius * 1.05f
                canvas.drawText(brand.shortMark, cx, cy + paint.textSize * 0.34f, paint)
            }
        }
    }
}
