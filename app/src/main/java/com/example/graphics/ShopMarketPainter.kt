package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.abs
import kotlin.math.sin

/**
 * Self-contained Canvas renderer for detailed Bangladeshi & Universal shops, markets,
 * and commercial storefronts. Draws recognizable interior shelves, signboards (with
 * crisp Bengali titles), striped awnings, hanging goods, steam/glow animations, and
 * low foreground counter accents directly inside the Visual/Character Zone.
 */
object ShopMarketPainter {

    enum class ShopType(val titleBn: String, val awningA: Int, val awningB: Int, val signBg: Int, val signText: Int) {
        GROCERY("মুদি দোকান", 0xFF16A34A.toInt(), 0xFFFFFFFF.toInt(), 0xFF14532D.toInt(), 0xFFFDE047.toInt()),
        TEA_STALL("চায়ের দোকান", 0xFFD97706.toInt(), 0xFFFEF3C7.toInt(), 0xFF78350F.toInt(), 0xFFFDE68A.toInt()),
        PHARMACY("ফার্মেসি • ওষুধ", 0xFF0284C7.toInt(), 0xFFFFFFFF.toInt(), 0xFF065F46.toInt(), 0xFFFFFFFF.toInt()),
        MOBILE_ELECTRONICS("মোবাইল ও ইলেকট্রনিক্স", 0xFF0EA5E9.toInt(), 0xFF0F172A.toInt(), 0xFF0C4A6E.toInt(), 0xFF38BDF8.toInt()),
        CLOTHING_SHOE_JEWELRY("কাপড় ও জুয়েলারি", 0xFFE11D48.toInt(), 0xFFFFE4E6.toInt(), 0xFF881337.toInt(), 0xFFFDE047.toInt()),
        RAW_FISH_MEAT_MARKET("কাঁচাবাজার ও মাছ", 0xFF059669.toInt(), 0xFFECFDF5.toInt(), 0xFF064E3B.toInt(), 0xFFBBF7D0.toInt()),
        FRUIT_SWEET_BAKERY("ফল ও মিষ্টি", 0xFFF97316.toInt(), 0xFFFFEDD5.toInt(), 0xFF9A3412.toInt(), 0xFFFEF08A.toInt()),
        SUPERSHOP_RESTAURANT("সুপারশপ ও হোটেল", 0xFF2563EB.toInt(), 0xFFDBEAFE.toInt(), 0xFF1E3A8A.toInt(), 0xFFFFFFFF.toInt()),
        SALON_HARDWARE_GARAGE_PUMP("সার্ভিস ও গ্যারেজ", 0xFF475569.toInt(), 0xFFEF4444.toInt(), 0xFF0F172A.toInt(), 0xFFFACC15.toInt())
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()
    private val path = Path()

    fun detectShopType(text: String): ShopType? {
        val t = text.lowercase()
        if (t.isBlank()) return null
        val isHospitalOrBedroom = listOf("হাসপাতাল", "আইসিইউ", "icu", "ক্লিনিক", "অসুস্থের বিছানা", "রোগীর বিছানা", "hospital", "sickbed")
            .any { com.example.data.BengaliKeywordMatcher.containsSmartWord(t, it) }
        val hasKw: (List<String>) -> Boolean = { kws ->
            kws.any { com.example.data.BengaliKeywordMatcher.containsSmartWord(t, it) }
        }
        return when {
            !isHospitalOrBedroom && hasKw(listOf("ফার্মেসি", "ফার্মেসী", "ওষুধের দোকান", "ঔষধালয়", "ঔষধালয়", "pharmacy", "drugstore")) ->
                ShopType.PHARMACY
            hasKw(listOf("চায়ের দোকান", "চায়ের দোকান", "চায়ের টং", "চায়ের টং", "টং দোকান", "টি স্টল", "চা স্টল", "এক কাপ চা", "চা-দোকান", "tea stall", "tea shop", "tong")) ->
                ShopType.TEA_STALL
            hasKw(listOf("মুদি দোকান", "মুদির দোকান", "মুদি", "grocery", "kirana", "mudi")) ->
                ShopType.GROCERY
            hasKw(listOf("মোবাইল দোকান", "মোবাইলের দোকান", "মোবাইল ফোনের দোকান", "ইলেকট্রনিক্স", "কম্পিউটার দোকান", "ফোন সার্ভিস", "mobile shop", "electronics shop", "gadget shop")) ->
                ShopType.MOBILE_ELECTRONICS
            hasKw(listOf("কাপড়ের দোকান", "কাপড়ের দোকান", "গার্মেন্টস দোকান", "বস্ত্রবিতান", "জুতার দোকান", "স্বর্ণের দোকান", "জুয়েলারি দোকান", "জুয়েলারি দোকান", "জুয়েলার্স", "জুয়েলার্স", "clothing shop", "shoe shop", "jewelry shop", "fashion house")) ->
                ShopType.CLOTHING_SHOE_JEWELRY
            hasKw(listOf("কাঁচাবাজার", "কাচাবাজার", "মাছের বাজার", "সবজি বাজার", "সবজির দোকান", "মাংসের দোকান", "fish market", "meat shop", "vegetable market", "kacha bazaar")) ->
                ShopType.RAW_FISH_MEAT_MARKET
            hasKw(listOf("ফলের দোকান", "ফল ভান্ডার", "ফলমূল", "মিষ্টির দোকান", "মিষ্টান্ন ভান্ডার", "বেকারি", "কনফেকশনারি", "fruit shop", "sweet shop", "bakery", "cake shop")) ->
                ShopType.FRUIT_SWEET_BAKERY
            hasKw(listOf("সুপারশপ", "সুপার শপ", "শপিং মল", "শপিং কমপ্লেক্স", "রেস্তোরাঁ", "রেস্টুরেন্ট", "খাবারের হোটেল", "বিরিয়ানি হাউস", "supershop", "shopping mall", "restaurant", "cafe")) ->
                ShopType.SUPERSHOP_RESTAURANT
            hasKw(listOf("সেলুন", "লন্ড্রি", "হার্ডওয়্যার দোকান", "হার্ডওয়্যারের দোকান", "গ্যারেজ", "ওয়ার্কশপ", "ওয়ার্কশপ", "পেট্রোল পাম্প", "salon", "laundry", "hardware shop", "garage", "petrol pump")) ->
                ShopType.SALON_HARDWARE_GARAGE_PUMP
            else -> null
        }
    }

    /**
     * Draws a full shop interior, awning, signboard & props behind the characters inside [zone].
     */
    fun drawShopBackdropLayer(
        canvas: Canvas,
        zone: RectF,
        shopType: ShopType,
        typeface: Typeface,
        t: Float,
        beat: Float
    ) {
        if (zone.width() < 80f || zone.height() < 80f) return
        canvas.save()
        canvas.clipRect(zone)

        val zw = zone.width()
        val zh = zone.height()
        val signTop = zone.top + zh * 0.03f
        val signH = (zh * 0.13f).coerceIn(28f, 52f)
        val awningTop = signTop + signH
        val awningH = (zh * 0.08f).coerceIn(18f, 34f)
        val wallTop = awningTop + awningH * 0.6f
        val floorY = zone.bottom - zh * 0.08f

        // 1. Interior back wall
        val wallTopHex = when (shopType) {
            ShopType.PHARMACY -> 0xFFF0FDF4.toInt()
            ShopType.MOBILE_ELECTRONICS -> 0xFF0F172A.toInt()
            ShopType.SUPERSHOP_RESTAURANT -> 0xFF1E293B.toInt()
            ShopType.TEA_STALL -> 0xFF451A03.toInt()
            else -> 0xFFFEF3C7.toInt()
        }
        val wallBotHex = when (shopType) {
            ShopType.PHARMACY -> 0xFFCCFBF1.toInt()
            ShopType.MOBILE_ELECTRONICS -> 0xFF1E293B.toInt()
            ShopType.SUPERSHOP_RESTAURANT -> 0xFF334155.toInt()
            ShopType.TEA_STALL -> 0xFF78350F.toInt()
            else -> 0xFFFDE68A.toInt()
        }
        paint.shader = LinearGradient(zone.left, wallTop, zone.left, floorY, intArrayOf(wallTopHex, wallBotHex), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(zone.left + 6f, wallTop, zone.right - 6f, floorY + 6f), 14f, 14f, paint)
        paint.shader = null

        // 2. Shop-specific shelves, displays & props
        when (shopType) {
            ShopType.GROCERY -> drawGroceryInterior(canvas, zone, wallTop, floorY, zw, zh)
            ShopType.TEA_STALL -> drawTeaStallInterior(canvas, zone, wallTop, floorY, zw, zh, t)
            ShopType.PHARMACY -> drawPharmacyInterior(canvas, zone, wallTop, floorY, zw, zh, t)
            ShopType.MOBILE_ELECTRONICS -> drawMobileInterior(canvas, zone, wallTop, floorY, zw, zh, t, beat)
            ShopType.CLOTHING_SHOE_JEWELRY -> drawClothingJewelryInterior(canvas, zone, wallTop, floorY, zw, zh, t)
            ShopType.RAW_FISH_MEAT_MARKET -> drawFishMeatInterior(canvas, zone, wallTop, floorY, zw, zh, t)
            ShopType.FRUIT_SWEET_BAKERY -> drawFruitSweetInterior(canvas, zone, wallTop, floorY, zw, zh)
            ShopType.SUPERSHOP_RESTAURANT -> drawSupershopInterior(canvas, zone, wallTop, floorY, zw, zh, t)
            ShopType.SALON_HARDWARE_GARAGE_PUMP -> drawServiceGarageInterior(canvas, zone, wallTop, floorY, zw, zh, t)
        }

        // 3. Striped awning canopy with scalloped edge
        val stripeCount = 10
        val sw = (zw - 4f) / stripeCount
        for (i in 0 until stripeCount) {
            paint.color = if (i % 2 == 0) shopType.awningA else shopType.awningB
            val sx = zone.left + 2f + i * sw
            canvas.drawRect(sx, awningTop, sx + sw, awningTop + awningH * 0.72f, paint)
            canvas.drawCircle(sx + sw * 0.5f, awningTop + awningH * 0.72f, sw * 0.5f, paint)
        }

        // 4. Crisp Signboard Header with Bengali title & pulsing bulb dots
        val signRect = RectF(zone.left + zw * 0.12f, signTop, zone.right - zw * 0.12f, signTop + signH)
        paint.color = shopType.signBg
        canvas.drawRoundRect(signRect, 12f, 12f, paint)
        stroke.color = 0xFFFDE047.toInt()
        stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(signRect, 12f, 12f, stroke)

        // Glowing corner bulbs
        val bulbGlow = (140 + 115 * abs(sin(t * 5f))).toInt()
        paint.color = Color.argb(bulbGlow, 254, 240, 138)
        canvas.drawCircle(signRect.left + 12f, signRect.centerY(), 4f, paint)
        canvas.drawCircle(signRect.right - 12f, signRect.centerY(), 4f, paint)

        paint.color = shopType.signText
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        var ts = (signH * 0.48f).coerceIn(13f, 22f)
        paint.textSize = ts
        while (paint.measureText(shopType.titleBn) > signRect.width() - 36f && ts > 10f) {
            ts -= 1f
            paint.textSize = ts
        }
        canvas.drawText(shopType.titleBn, signRect.centerX(), signRect.centerY() + ts * 0.35f, paint)

        // Subtle medical cross on Pharmacy signboard
        if (shopType == ShopType.PHARMACY) {
            val cr = signH * 0.24f
            val lx = signRect.left + 26f
            paint.color = 0xFFEF4444.toInt()
            canvas.drawRect(lx - cr * 0.34f, signRect.centerY() - cr, lx + cr * 0.34f, signRect.centerY() + cr, paint)
            canvas.drawRect(lx - cr, signRect.centerY() - cr * 0.34f, lx + cr, signRect.centerY() + cr * 0.34f, paint)
        }

        // 5. Floor strip
        paint.color = 0x99334155.toInt()
        canvas.drawRect(zone.left, floorY, zone.right, zone.bottom, paint)

        canvas.restore()
    }

    /**
     * Draws a low, unobtrusive foreground shop counter rail right near floor level so
     * characters look physically behind/in front of a real counter.
     */
    fun drawShopCounterOverlay(canvas: Canvas, zone: RectF, shopType: ShopType) {
        val zw = zone.width()
        val zh = zone.height()
        val top = zone.bottom - zh * 0.14f
        val left = zone.left + zw * 0.08f
        val right = zone.right - zw * 0.08f
        val counterColor = when (shopType) {
            ShopType.PHARMACY -> 0xCC0EA5E9.toInt()
            ShopType.MOBILE_ELECTRONICS -> 0xCC1E3A8A.toInt()
            ShopType.RAW_FISH_MEAT_MARKET -> 0xCC047857.toInt()
            else -> 0xCC78350F.toInt()
        }
        paint.color = counterColor
        canvas.drawRoundRect(RectF(left, top, right, top + 10f), 5f, 5f, paint)
        paint.color = 0x33FFFFFF
        canvas.drawRect(left + 6f, top + 2f, right - 6f, top + 5f, paint)
    }

    private fun drawGroceryInterior(canvas: Canvas, zone: RectF, wallTop: Float, floorY: Float, zw: Float, zh: Float) {
        // 3 horizontal shelf planks with colorful jars & oil bottles
        val jarColors = intArrayOf(0xFFDC2626.toInt(), 0xFF16A34A.toInt(), 0xFF2563EB.toInt(), 0xFFF59E0B.toInt(), 0xFF9333EA.toInt())
        for (r in 0..2) {
            val sy = wallTop + (floorY - wallTop) * (0.20f + r * 0.24f)
            paint.color = 0xFF92400E.toInt()
            canvas.drawRect(zone.left + 16f, sy, zone.right - 16f, sy + 7f, paint)
            val cols = 9
            val step = (zw - 48f) / cols
            for (c in 0 until cols) {
                paint.color = jarColors[(r * 3 + c) % jarColors.size]
                val jx = zone.left + 26f + c * step
                val jh = (16f + (c % 2) * 8f).coerceAtMost(zh * 0.14f)
                canvas.drawRoundRect(RectF(jx, sy - jh, jx + step * 0.62f, sy), 5f, 5f, paint)
            }
        }
        // Burlap rice sacks sitting along bottom edge
        for (s in 0..2) {
            val sx = zone.left + zw * (0.14f + s * 0.34f)
            paint.color = 0xFFA16207.toInt()
            canvas.drawOval(RectF(sx - 18f, floorY - 26f, sx + 18f, floorY + 2f), paint)
        }
    }

    private fun drawTeaStallInterior(canvas: Canvas, zone: RectF, wallTop: Float, floorY: Float, zw: Float, zh: Float, t: Float) {
        // Warm glowing bulb hanging from ceiling
        val bx = zone.centerX()
        val by = wallTop + zh * 0.12f
        stroke.color = 0xFF0F172A.toInt(); stroke.strokeWidth = 2.5f
        canvas.drawLine(bx, wallTop, bx, by, stroke)
        paint.color = 0x66FDE047
        canvas.drawCircle(bx, by + 6f, 26f + sin(t * 4f) * 3f, paint)
        paint.color = 0xFFFEF08A.toInt()
        canvas.drawCircle(bx, by + 6f, 8f, paint)

        // Shelf of biscuit jars
        val sy = wallTop + (floorY - wallTop) * 0.36f
        paint.color = 0xFF5C2D0C.toInt()
        canvas.drawRect(zone.left + 16f, sy, zone.right - 16f, sy + 7f, paint)
        for (i in 0..5) {
            val jx = zone.left + 26f + i * ((zw - 52f) / 6f)
            paint.color = 0x55FFFFFF
            canvas.drawRoundRect(RectF(jx, sy - 24f, jx + 18f, sy), 5f, 5f, paint)
            paint.color = if (i % 2 == 0) 0xFFF59E0B.toInt() else 0xFFDC2626.toInt()
            canvas.drawRect(jx + 2f, sy - 14f, jx + 16f, sy - 2f, paint)
        }
        // Boiling aluminum kettle with animated steam puffs
        val kx = zone.right - zw * 0.22f
        val ky = floorY - 18f
        paint.color = 0xFFCBD5E1.toInt()
        canvas.drawRoundRect(RectF(kx - 18f, ky - 22f, kx + 18f, ky + 6f), 10f, 10f, paint)
        for (i in 0..2) {
            val phase = (t * 0.9f + i * 0.33f) % 1f
            paint.color = Color.argb(((1f - phase) * 180).toInt(), 255, 255, 255)
            canvas.drawCircle(kx + sin(t * 4f + i) * 6f, ky - 26f - phase * 38f, 6f + phase * 7f, paint)
        }
    }

    private fun drawPharmacyInterior(canvas: Canvas, zone: RectF, wallTop: Float, floorY: Float, zw: Float, zh: Float, t: Float) {
        // Clean backlit medicine racks
        val boxColors = intArrayOf(0xFF38BDF8.toInt(), 0xFF10B981.toInt(), 0xFFF43F5E.toInt(), 0xFFFFFFFF.toInt(), 0xFF818CF8.toInt())
        for (r in 0..2) {
            val sy = wallTop + (floorY - wallTop) * (0.20f + r * 0.24f)
            paint.color = 0xFF0D9488.toInt()
            canvas.drawRect(zone.left + 16f, sy, zone.right - 16f, sy + 6f, paint)
            for (c in 0..9) {
                val bx = zone.left + 22f + c * ((zw - 48f) / 10f)
                paint.color = boxColors[(r + c) % boxColors.size]
                canvas.drawRoundRect(RectF(bx, sy - 16f, bx + (zw - 70f) / 12f, sy), 3f, 3f, paint)
            }
        }
        // Subtle pulsing green cross emblem on back wall
        val pulse = 1f + 0.08f * sin(t * 4f)
        val cx = zone.centerX()
        val cy = wallTop + (floorY - wallTop) * 0.42f
        val cr = (zh * 0.08f * pulse).coerceIn(14f, 26f)
        paint.color = 0x4410B981
        canvas.drawCircle(cx, cy, cr * 1.4f, paint)
        paint.color = 0xFF10B981.toInt()
        canvas.drawRect(cx - cr * 0.34f, cy - cr, cx + cr * 0.34f, cy + cr, paint)
        canvas.drawRect(cx - cr, cy - cr * 0.34f, cx + cr, cy + cr * 0.34f, paint)
    }

    private fun drawMobileInterior(canvas: Canvas, zone: RectF, wallTop: Float, floorY: Float, zw: Float, zh: Float, t: Float, beat: Float) {
        // Glowing neon strip along wall top
        paint.color = Color.argb((160 + beat * 90).toInt().coerceAtMost(255), 56, 189, 248)
        canvas.drawRect(zone.left + 14f, wallTop + 6f, zone.right - 14f, wallTop + 10f, paint)
        // Wall-mounted display phones & LED screens
        val count = 5
        val gap = (zw - 56f) / count
        for (i in 0 until count) {
            val px = zone.left + 32f + i * gap
            val py = wallTop + (floorY - wallTop) * 0.28f
            val pw = (gap * 0.62f).coerceIn(18f, 36f)
            val ph = (zh * 0.19f).coerceIn(28f, 52f)
            paint.color = 0xFF020617.toInt()
            canvas.drawRoundRect(RectF(px, py, px + pw, py + ph), 6f, 6f, paint)
            val glowHue = if ((i + (t * 2).toInt()) % 2 == 0) 0xFF38BDF8.toInt() else 0xFFA855F7.toInt()
            paint.color = glowHue
            canvas.drawRoundRect(RectF(px + 3f, py + 4f, px + pw - 3f, py + ph - 5f), 4f, 4f, paint)
        }
    }

    private fun drawClothingJewelryInterior(canvas: Canvas, zone: RectF, wallTop: Float, floorY: Float, zw: Float, zh: Float, t: Float) {
        // Hanging colorful sarees/shirts on rod
        val rodY = wallTop + (floorY - wallTop) * 0.18f
        stroke.color = 0xFF64748B.toInt(); stroke.strokeWidth = 4f
        canvas.drawLine(zone.left + 16f, rodY, zone.right - 16f, rodY, stroke)
        val clothColors = intArrayOf(0xFFE11D48.toInt(), 0xFF9333EA.toInt(), 0xFF2563EB.toInt(), 0xFFF59E0B.toInt(), 0xFF10B981.toInt(), 0xFFEC4899.toInt())
        for (i in 0..5) {
            val cx = zone.left + 26f + i * ((zw - 52f) / 6f)
            val sway = sin(t * 2.2f + i) * 3f
            paint.color = clothColors[i % clothColors.size]
            path.reset()
            path.moveTo(cx, rodY + 4f)
            path.lineTo(cx + 22f, rodY + 4f)
            path.lineTo(cx + 26f + sway, rodY + zh * 0.24f)
            path.lineTo(cx - 4f + sway, rodY + zh * 0.24f)
            path.close()
            canvas.drawPath(path, paint)
        }
        // Sparkling gold jewelry showcase box
        val jy = wallTop + (floorY - wallTop) * 0.56f
        paint.color = 0xFF450A0A.toInt()
        canvas.drawRoundRect(RectF(zone.centerX() - zw * 0.22f, jy, zone.centerX() + zw * 0.22f, jy + 26f), 8f, 8f, paint)
        stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 3f
        canvas.drawArc(RectF(zone.centerX() - 16f, jy + 4f, zone.centerX() + 16f, jy + 22f), 0f, 180f, false, stroke)
    }

    private fun drawFishMeatInterior(canvas: Canvas, zone: RectF, wallTop: Float, floorY: Float, zw: Float, zh: Float, t: Float) {
        // Bamboo/tarp stall table filled with green veggies & shiny fish tray
        val trayY = floorY - zh * 0.24f
        paint.color = 0xFFE0F2FE.toInt()
        canvas.drawRoundRect(RectF(zone.left + 16f, trayY, zone.centerX() - 8f, trayY + 28f), 10f, 10f, paint)
        // Silver fishes on ice
        paint.color = 0xFF64748B.toInt()
        for (i in 0..2) {
            val fx = zone.left + 32f + i * ((zw * 0.42f - 40f) / 3f)
            canvas.drawOval(RectF(fx, trayY + 7f, fx + 26f, trayY + 19f), paint)
        }
        // Fresh veggie baskets (green, red tomato, orange carrot)
        val vegColors = intArrayOf(0xFF16A34A.toInt(), 0xFFEF4444.toInt(), 0xFFF97316.toInt())
        for (i in 0..2) {
            val vx = zone.centerX() + 18f + i * ((zw * 0.44f) / 3f)
            paint.color = 0xFF92400E.toInt()
            canvas.drawArc(RectF(vx - 16f, trayY + 4f, vx + 16f, trayY + 32f), 0f, 180f, true, paint)
            paint.color = vegColors[i]
            canvas.drawCircle(vx, trayY + 4f + sin(t * 2f + i) * 1.2f, 12f, paint)
        }
    }

    private fun drawFruitSweetInterior(canvas: Canvas, zone: RectF, wallTop: Float, floorY: Float, zw: Float, zh: Float) {
        // Glass sweet & bakery showcase
        val caseTop = wallTop + (floorY - wallTop) * 0.36f
        paint.color = 0x55FFFFFF
        canvas.drawRoundRect(RectF(zone.left + 18f, caseTop, zone.right - 18f, floorY - 6f), 12f, 12f, paint)
        val treats = intArrayOf(0xFFFACC15.toInt(), 0xFFFB7185.toInt(), 0xFF4ADE80.toInt(), 0xFFF97316.toInt(), 0xFFFEF08A.toInt())
        for (i in 0..6) {
            val tx = zone.left + 32f + i * ((zw - 64f) / 7f)
            paint.color = treats[i % treats.size]
            canvas.drawCircle(tx, caseTop + 26f, 10f, paint)
            canvas.drawCircle(tx + 8f, caseTop + 26f, 8f, paint)
            // Mangoes/apples row below
            paint.color = if (i % 2 == 0) 0xFFEF4444.toInt() else 0xFFF59E0B.toInt()
            canvas.drawCircle(tx + 4f, floorY - 22f, 9f, paint)
        }
    }

    private fun drawSupershopInterior(canvas: Canvas, zone: RectF, wallTop: Float, floorY: Float, zw: Float, zh: Float, t: Float) {
        // Warm pendant ceiling lamps
        for (i in 0..2) {
            val lx = zone.left + zw * (0.22f + i * 0.28f)
            stroke.color = 0xFF94A3B8.toInt(); stroke.strokeWidth = 2f
            canvas.drawLine(lx, wallTop, lx, wallTop + 22f, stroke)
            paint.color = 0x44FDE047
            canvas.drawCircle(lx, wallTop + 28f, 22f + sin(t * 3f + i) * 2f, paint)
            paint.color = 0xFFFEF08A.toInt()
            canvas.drawCircle(lx, wallTop + 26f, 7f, paint)
        }
        // Clean glass aisle shelving
        val sy = wallTop + (floorY - wallTop) * 0.44f
        paint.color = 0xFF475569.toInt()
        canvas.drawRect(zone.left + 16f, sy, zone.right - 16f, sy + 6f, paint)
        canvas.drawRect(zone.left + 16f, sy + 28f, zone.right - 16f, sy + 34f, paint)
    }

    private fun drawServiceGarageInterior(canvas: Canvas, zone: RectF, wallTop: Float, floorY: Float, zw: Float, zh: Float, t: Float) {
        // Spinning barber/service pole on left wall
        val px = zone.left + 26f
        val py = wallTop + 24f
        paint.color = 0xFFFFFFFF.toInt()
        canvas.drawRoundRect(RectF(px - 8f, py, px + 8f, py + 46f), 8f, 8f, paint)
        val stripeOff = (t * 28f) % 16f
        for (i in 0..2) {
            paint.color = if (i % 2 == 0) 0xFFEF4444.toInt() else 0xFF2563EB.toInt()
            canvas.drawRect(px - 7f, py + 4f + ((i * 14f + stripeOff) % 36f), px + 7f, py + 10f + ((i * 14f + stripeOff) % 36f), paint)
        }
        // Red fuel pump / tool cabinet on right
        val rx = zone.right - 46f
        val ry = floorY - zh * 0.34f
        paint.color = 0xFFDC2626.toInt()
        canvas.drawRoundRect(RectF(rx, ry, rx + 30f, floorY), 8f, 8f, paint)
        paint.color = 0xFFFDE047.toInt()
        canvas.drawRect(rx + 5f, ry + 8f, rx + 25f, ry + 20f, paint)
    }
}
