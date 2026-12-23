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
 * Renders specialized Bangladesh Govt & BRTA visual environments, animated vehicles,
 * official document/card pop-ups, and the bold Dalal (Broker) warning stamp:
 * - Driving Test Field (জিগজ্যাগ / 8-pattern orange cones + traffic signal + animated Bike/Car/CNG/Bus)
 * - BRTA Office & Biometric Booth (token display + fingerprint scanner glow + bank counter)
 * - Passport / Election / Union Parishad Office Exterior (national flag + citizen desks)
 * - Animated Document & Card Pop-ups (Smart DL, e-DL QR, Digital Number Plate, Blue Book, e-Passport, NID)
 * - Bold "❌ দালাল পরিহার করুন" Warning Stamp
 */
object BrtaOfficeAndTestFieldPainter {

    enum class GovtSceneType {
        DRIVING_TEST_FIELD,
        BRTA_OFFICE_BIOMETRIC,
        GOVT_OFFICE_EXTERIOR
    }

    enum class DocumentCardType(val titleBn: String, val subtitle: String, val primaryHex: Int) {
        SMART_DL("SMART DRIVING LICENSE", "BRTA • e-DL QR Verified", 0xFF006A4E.toInt()),
        DIGITAL_NUMBER_PLATE("ঢাকা মেট্রো-ল", "১২-৩৪৫৬ • ডিজিটাল নম্বরপ্লেট", 0xFFF8FAFC.toInt()),
        BLUE_BOOK_TAX("ব্লু বুক / ট্যাক্স টোকেন", "Registration & Fitness ✔", 0xFF0284C7.toInt()),
        EPASSPORT_BOOK("e-PASSPORT", "বাংলাদেশ গণপ্রজাতন্ত্রী", 0xFF14532D.toInt()),
        SMART_NID("SMART NID CARD", "নির্বাচন কমিশন বাংলাদেশ", 0xFF1E3A8A.toInt()),
        CHALLAN_RECEIPT("ই-চালান রসিদ", "Ekpay / bKash / Bank ✔", 0xFF7C3AED.toInt())
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()

    fun detectGovtScene(text: String): GovtSceneType? {
        val t = text.lowercase()
        val hasKw: (List<String>) -> Boolean = { kws ->
            kws.any { com.example.data.BengaliKeywordMatcher.containsSmartWord(t, it) }
        }
        return when {
            hasKw(listOf("পরীক্ষা মাঠ", "ড্রাইভিং পরীক্ষা", "ড্রাইভিং টেস্ট", "জিগজ্যাগ", "প্র্যাকটিক্যাল পরীক্ষা", "driving test", "test field", "zigzag")) ->
                GovtSceneType.DRIVING_TEST_FIELD
            hasKw(listOf("বায়োমেট্রিক", "বায়োমেট্রিক", "ফিঙ্গারপ্রিন্ট", "টোকেন নং", "biometric", "fingerprint", "brta অফিস", "বিআরটিএ অফিস")) ->
                GovtSceneType.BRTA_OFFICE_BIOMETRIC
            hasKw(listOf("পাসপোর্ট অফিস", "নির্বাচন অফিস", "ইউনিয়ন পরিষদ", "ইউনিয়ন পরিষদ", "পৌরসভা অফিস", "ডিজিটাল সেন্টার", "passport office", "election office", "union parishad")) ->
                GovtSceneType.GOVT_OFFICE_EXTERIOR
            else -> null
        }
    }

    fun detectDalalWarning(text: String): Boolean {
        val t = text.lowercase()
        return listOf("দালাল", "ব্রোকার", "অতিরিক্ত টাকা", "ঘুষ", "broker", "dalal", "middleman", "bribe").any { t.contains(it) }
    }

    fun detectDocumentCard(text: String): DocumentCardType? {
        val t = text.lowercase()
        return when {
            listOf("নম্বরপ্লেট", "নাম্বার প্লেট", "number plate", "ডিজিটাল প্লেট").any { t.contains(it) } -> DocumentCardType.DIGITAL_NUMBER_PLATE
            listOf("ব্লু বুক", "ট্যাক্স টোকেন", "ফিটনেস", "রেজিস্ট্রেশন সার্টিফিকেট", "blue book", "tax token", "fitness").any { t.contains(it) } -> DocumentCardType.BLUE_BOOK_TAX
            listOf("চালান", "রসিদ", "স্লিপ", "challan", "receipt", "deposit slip").any { t.contains(it) } -> DocumentCardType.CHALLAN_RECEIPT
            listOf("স্মার্ট কার্ড লাইসেন্স", "ই-ড্রাইভিং", "ড্রাইভিং লাইসেন্স কার্ড", "qr code", "smart license", "e-dl").any { t.contains(it) } -> DocumentCardType.SMART_DL
            listOf("পাসপোর্ট বই", "ই-পাসপোর্ট বুক", "epassport booklet").any { t.contains(it) } -> DocumentCardType.EPASSPORT_BOOK
            else -> null
        }
    }

    /**
     * Draws a detailed background scene layer for Driving Test Field, BRTA Biometric Office,
     * or BD Govt Office Exterior right behind characters inside [zone].
     */
    fun drawGovtSceneLayer(
        canvas: Canvas,
        zone: RectF,
        scene: GovtSceneType,
        slideText: String,
        typeface: Typeface,
        t: Float,
        beat: Float
    ) {
        if (zone.width() < 100f || zone.height() < 80f) return
        canvas.save()
        canvas.clipRect(zone)
        when (scene) {
            GovtSceneType.DRIVING_TEST_FIELD -> drawDrivingTestField(canvas, zone, slideText, typeface, t)
            GovtSceneType.BRTA_OFFICE_BIOMETRIC -> drawBrtaOfficeBiometric(canvas, zone, typeface, t, beat)
            GovtSceneType.GOVT_OFFICE_EXTERIOR -> drawGovtOfficeExterior(canvas, zone, typeface, t)
        }
        canvas.restore()
    }

    private fun drawDrivingTestField(canvas: Canvas, zone: RectF, text: String, tf: Typeface, t: Float) {
        val zw = zone.width()
        val zh = zone.height()
        // Sky & grass perimeter
        paint.shader = LinearGradient(zone.left, zone.top, zone.left, zone.bottom, intArrayOf(0xFF38BDF8.toInt(), 0xFF86EFAC.toInt(), 0xFF334155.toInt()), floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRect(zone, paint)
        paint.shader = null

        // Paved asphalt test track
        val roadTop = zone.top + zh * 0.46f
        val roadBot = zone.bottom - 4f
        paint.color = 0xFF1E293B.toInt()
        canvas.drawRect(zone.left, roadTop, zone.right, roadBot, paint)

        // Zebra crossing stripes on left
        paint.color = 0xFFF8FAFC.toInt()
        for (i in 0..3) {
            val zy = roadTop + 8f + i * ((roadBot - roadTop - 16f) / 4f)
            canvas.drawRect(zone.left + zw * 0.08f, zy, zone.left + zw * 0.17f, zy + 7f, paint)
        }

        // Traffic Signal Post (top-right inside field)
        val sigX = zone.right - 28f
        val sigY = zone.top + zh * 0.18f
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRect(sigX - 3f, sigY + 34f, sigX + 3f, roadTop + 8f, paint)
        canvas.drawRoundRect(RectF(sigX - 10f, sigY, sigX + 10f, sigY + 38f), 5f, 5f, paint)
        val activeLight = ((t * 0.8f).toInt()) % 3
        paint.color = if (activeLight == 0) 0xFFEF4444.toInt() else 0xFF450A0A.toInt(); canvas.drawCircle(sigX, sigY + 9f, 4f, paint)
        paint.color = if (activeLight == 1) 0xFFFACC15.toInt() else 0xFF422006.toInt(); canvas.drawCircle(sigX, sigY + 19f, 4f, paint)
        paint.color = if (activeLight == 2) 0xFF22C55E.toInt() else 0xFF052E16.toInt(); canvas.drawCircle(sigX, sigY + 29f, 4f, paint)

        // Zigzag Orange Traffic Cones
        for (i in 0..4) {
            val cx = zone.left + zw * (0.24f + i * 0.15f)
            val cy = roadTop + zh * (if (i % 2 == 0) 0.12f else 0.30f)
            paint.color = 0xFFF97316.toInt()
            path.reset()
            path.moveTo(cx, cy - 16f)
            path.lineTo(cx - 8f, cy + 4f)
            path.lineTo(cx + 8f, cy + 4f)
            path.close()
            canvas.drawPath(path, paint)
            paint.color = Color.WHITE
            canvas.drawRect(cx - 4f, cy - 7f, cx + 4f, cy - 3f, paint)
        }

        // Animated Test Vehicle weaving smoothly between cones (Motorcycle / Car / Microbus / CNG / Bus)
        val lower = text.lowercase()
        val isBike = lower.contains("মোটরসাইকেল") || lower.contains("বাইক") || lower.contains("bike") || lower.contains("motorcycle")
        val isCng = lower.contains("সিএনজি") || lower.contains("cng")
        val vx = zone.left + ((t * 0.24f) % 1.18f - 0.09f) * zw
        val vy = roadTop + (roadBot - roadTop) * 0.46f + sin(t * 4.2f) * 10f
        drawTestVehicle(canvas, vx, vy, isBike = isBike, isCng = isCng)

        // Crisp test field banner pill
        val banner = RectF(zone.centerX() - zw * 0.26f, zone.top + 8f, zone.centerX() + zw * 0.26f, zone.top + 28f)
        paint.color = 0xCC006A4E.toInt()
        canvas.drawRoundRect(banner, 10f, 10f, paint)
        paint.color = Color.WHITE; paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER; paint.textSize = 11f
        canvas.drawText("BRTA ড্রাইভিং পরীক্ষা মাঠ", banner.centerX(), banner.centerY() + 3.8f, paint)
    }

    private fun drawTestVehicle(canvas: Canvas, x: Float, y: Float, isBike: Boolean, isCng: Boolean) {
        canvas.save()
        canvas.translate(x, y)
        when {
            isBike -> {
                // Motorcycle silhouette
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-14f, 8f, 7f, paint)
                canvas.drawCircle(14f, 8f, 7f, paint)
                paint.color = 0xFFEF4444.toInt()
                canvas.drawRoundRect(RectF(-12f, -4f, 12f, 5f), 4f, 4f, paint)
                paint.color = 0xFFFACC15.toInt()
                canvas.drawCircle(2f, -12f, 5.5f, paint) // Helmeted rider
            }
            isCng -> {
                paint.color = 0xFF16A34A.toInt()
                canvas.drawRoundRect(RectF(-20f, -12f, 20f, 8f), 8f, 8f, paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-12f, 8f, 5.5f, paint)
                canvas.drawCircle(12f, 8f, 5.5f, paint)
                paint.color = 0xFFBAE6FD.toInt()
                canvas.drawRect(6f, -9f, 16f, -1f, paint)
            }
            else -> {
                // Private car
                paint.color = 0xFF0284C7.toInt()
                canvas.drawRoundRect(RectF(-26f, -4f, 26f, 10f), 6f, 6f, paint)
                canvas.drawRoundRect(RectF(-14f, -14f, 12f, -2f), 5f, 5f, paint)
                paint.color = 0xFFBAE6FD.toInt()
                canvas.drawRect(-10f, -12f, 8f, -4f, paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-14f, 10f, 6f, paint)
                canvas.drawCircle(14f, 10f, 6f, paint)
            }
        }
        canvas.restore()
    }

    private fun drawBrtaOfficeBiometric(canvas: Canvas, zone: RectF, tf: Typeface, t: Float, beat: Float) {
        val zw = zone.width()
        val zh = zone.height()
        paint.shader = LinearGradient(zone.left, zone.top, zone.left, zone.bottom, intArrayOf(0xFFE0F2FE.toInt(), 0xFFCBD5E1.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(zone, paint)
        paint.shader = null

        // Digital Queue Token LED board on left wall
        val board = RectF(zone.left + 12f, zone.top + 12f, zone.left + zw * 0.42f, zone.top + zh * 0.34f)
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(board, 8f, 8f, paint)
        paint.color = 0xFFEF4444.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (board.height() * 0.28f).coerceIn(8f, 12f)
        canvas.drawText("টোকেন নং", board.centerX(), board.top + board.height() * 0.38f, paint)
        val tokenNum = 104 + ((t * 0.6f).toInt() % 12)
        paint.color = 0xFFFDE047.toInt(); paint.textSize = (board.height() * 0.40f).coerceIn(11f, 18f)
        canvas.drawText("B-$tokenNum", board.centerX(), board.bottom - board.height() * 0.16f, paint)

        // Biometric Fingerprint Scanner Pad glow on right
        val bioX = zone.right - zw * 0.24f
        val bioY = zone.top + zh * 0.26f
        val glow = (110 + (110 * abs(sin(t * 4f)) + beat * 35)).toInt().coerceAtMost(255)
        paint.color = Color.argb(glow, 34, 197, 94)
        canvas.drawCircle(bioX, bioY, 22f, paint)
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(RectF(bioX - 18f, bioY - 14f, bioX + 18f, bioY + 14f), 6f, 6f, paint)
        stroke.color = 0xFF4ADE80.toInt(); stroke.strokeWidth = 2f
        canvas.drawOval(RectF(bioX - 9f, bioY - 10f, bioX + 9f, bioY + 10f), stroke)
        paint.color = 0xFF065F46.toInt(); paint.textSize = 9.5f
        canvas.drawText("বায়োমেট্রিক বুথ", bioX, bioY + 26f, paint)
    }

    private fun drawGovtOfficeExterior(canvas: Canvas, zone: RectF, tf: Typeface, t: Float) {
        val zw = zone.width()
        val zh = zone.height()
        paint.shader = LinearGradient(zone.left, zone.top, zone.left, zone.bottom, intArrayOf(0xFF60A5FA.toInt(), 0xFFDCFCE7.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(zone, paint)
        paint.shader = null
        // White & green govt building
        val bLeft = zone.left + zw * 0.10f
        val bRight = zone.right - zw * 0.10f
        val bTop = zone.top + zh * 0.24f
        val bBot = zone.bottom - zh * 0.14f
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawRect(bLeft, bTop, bRight, bBot, paint)
        paint.color = 0xFF006A4E.toInt()
        canvas.drawRect(bLeft - 6f, bTop - 10f, bRight + 6f, bTop + 8f, paint)
        // Pillars
        paint.color = 0xFFE2E8F0.toInt()
        for (i in 0..4) {
            val px = bLeft + 18f + i * ((bRight - bLeft - 36f) / 4f)
            canvas.drawRect(px - 4f, bTop + 14f, px + 4f, bBot, paint)
        }
        // Waving Bangladesh Flag
        val poleX = bRight - 18f
        stroke.color = 0xFF334155.toInt(); stroke.strokeWidth = 3f
        canvas.drawLine(poleX, bTop - 8f, poleX, zone.top + 8f, stroke)
        val wave = sin(t * 4f) * 3f
        paint.color = 0xFF006A4E.toInt()
        path.reset()
        path.moveTo(poleX, zone.top + 10f)
        path.quadTo(poleX + 18f, zone.top + 10f + wave, poleX + 34f, zone.top + 12f - wave)
        path.lineTo(poleX + 34f, zone.top + 28f - wave)
        path.quadTo(poleX + 18f, zone.top + 28f + wave, poleX, zone.top + 26f)
        path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFFF42A41.toInt()
        canvas.drawCircle(poleX + 15f, zone.top + 19f + wave * 0.4f, 5.5f, paint)

        paint.color = 0xFF0F172A.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER; paint.textSize = 10f
        canvas.drawText("সরকারি সেবা কেন্দ্র", zone.centerX(), bTop + 22f, paint)
    }

    /**
     * Draws a crisp animated document/card pop-up (Smart DL, Number Plate, Blue Book, e-Passport, Challan).
     */
    fun drawDocumentPropCard(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        width: Float,
        height: Float,
        doc: DocumentCardType,
        typeface: Typeface,
        t: Float
    ) {
        val bob = sin(t * 3.8f) * 4f
        canvas.save()
        canvas.translate(cx, cy + bob)
        val r = RectF(-width * 0.5f, -height * 0.5f, width * 0.5f, height * 0.5f)
        paint.color = 0x77000000
        canvas.drawRoundRect(RectF(r.left + 3f, r.top + 4f, r.right + 3f, r.bottom + 5f), 10f, 10f, paint)
        paint.color = if (doc == DocumentCardType.DIGITAL_NUMBER_PLATE) 0xFFF8FAFC.toInt() else doc.primaryHex
        canvas.drawRoundRect(r, 10f, 10f, paint)
        stroke.color = if (doc == DocumentCardType.DIGITAL_NUMBER_PLATE) 0xFF0F172A.toInt() else 0xFFFACC15.toInt()
        stroke.strokeWidth = 2.4f
        canvas.drawRoundRect(r, 10f, 10f, stroke)

        val textColor = if (doc == DocumentCardType.DIGITAL_NUMBER_PLATE) 0xFF0F172A.toInt() else Color.WHITE
        paint.color = textColor; paint.typeface = typeface; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (height * 0.28f).coerceIn(8f, 13f)
        canvas.drawText(doc.titleBn, 0f, -height * 0.08f, paint)
        paint.isFakeBoldText = false
        paint.textSize = (height * 0.21f).coerceIn(7f, 10.5f)
        canvas.drawText(doc.subtitle, 0f, height * 0.24f, paint)
        canvas.restore()
    }

    /**
     * Bold animated "❌ দালাল পরিহার করুন" stamp warning badge when broker/dalal keywords appear.
     */
    fun drawDalalWarningStamp(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        maxW: Float,
        typeface: Typeface,
        t: Float
    ) {
        val pulse = 1f + 0.06f * abs(sin(t * 7f))
        val w = maxW.coerceIn(150f, 250f)
        val h = 38f
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(-4f)
        canvas.scale(pulse, pulse)
        val r = RectF(-w * 0.5f, -h * 0.5f, w * 0.5f, h * 0.5f)
        paint.color = 0xEEB91C1C.toInt()
        canvas.drawRoundRect(r, 10f, 10f, paint)
        stroke.color = 0xFFFDE047.toInt(); stroke.strokeWidth = 3f
        canvas.drawRoundRect(r, 10f, 10f, stroke)
        paint.color = Color.WHITE; paint.typeface = typeface; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = 15f
        canvas.drawText("❌ দালাল পরিহার করুন", 0f, 5.5f, paint)
        canvas.restore()
    }
}
