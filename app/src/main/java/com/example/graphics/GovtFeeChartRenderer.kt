package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.toBengaliDigits
import kotlin.math.sin

/**
 * Official Bangladesh Govt Service Fee & Cost Breakdown Cards with animated rolling
 * Taka (৳) counters and bKash / Nagad / Rocket / Ekpay / Bank payment badges.
 */
object GovtFeeChartRenderer {

    enum class FeeChartType(val titleBn: String, val accentHex: Int) {
        BRTA_DRIVING_LICENSE("BRTA ড্রাইভিং লাইসেন্স সরকারি ফি", 0xFF006A4E.toInt()),
        VEHICLE_REGISTRATION("মোটরযান রেজিস্ট্রেশন ও ট্যাক্স ফি", 0xFF0284C7.toInt()),
        EPASSPORT_FEE("ই-পাসপোর্ট সরকারি ফি তালিকা", 0xFF14532D.toInt()),
        NID_BDRIS_FEE("NID ও জন্ম/মৃত্যু নিবন্ধন ফি", 0xFF1E3A8A.toInt())
    }

    private data class FeeRow(val label: String, val amount: Int, val suffix: String = "", val displayOverride: String? = null)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    fun detectFeeChartType(text: String): FeeChartType? {
        val t = text.lowercase()
        val mentionsFee = listOf("ফি", "খরচ", "কত টাকা", "চার্জ", "মূল্য", "ভ্যাট", "চালান", "টাকা", "fee", "cost", "price", "vat", "charge").any { t.contains(it) }
        if (!mentionsFee) return null
        return when {
            listOf("মোটরসাইকেল", "বাইক", "গাড়ি", "গাড়ি", "মাইক্রোবাস", "রেজিস্ট্রেশন", "ব্লু বুক", "নাম্বার প্লেট", "নম্বরপ্লেট", "ট্যাক্স টোকেন", "ফিটনেস", "motorcycle", "car registration", "road tax", "number plate").any { t.contains(it) } ->
                FeeChartType.VEHICLE_REGISTRATION
            listOf("পাসপোর্ট", "ই-পাসপোর্ট", "epassport", "passport", "৪৮ পৃষ্ঠা", "৬৪ পৃষ্ঠা", "48 page", "64 page").any { t.contains(it) } ->
                FeeChartType.EPASSPORT_FEE
            listOf("এনআইডি", "ভোটার", "জন্ম নিবন্ধন", "মৃত্যু নিবন্ধন", "bdris", "nid", "birth", "death").any { t.contains(it) } ->
                FeeChartType.NID_BDRIS_FEE
            listOf("ড্রাইভিং", "লাইসেন্স", "লার্নার", "শিক্ষানবিশ", "নবায়ন", "নবায়ন", "brta", "bsp", "idp", "license", "renewal").any { t.contains(it) } ->
                FeeChartType.BRTA_DRIVING_LICENSE
            else -> null
        }
    }

    /**
     * Draws an animated official fee breakdown card inside [area] with rolling numbers
     * and payment channel chips (bKash, Nagad, Rocket, Ekpay, Bank).
     */
    fun drawFeeCard(
        canvas: Canvas,
        area: RectF,
        type: FeeChartType,
        typeface: Typeface,
        progress: Float,
        t: Float
    ) {
        if (area.width() < 120f || area.height() < 86f) return
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.24f).coerceIn(0.2f, 1f))
        val fillFrac = (progress / 0.72f).coerceIn(0.18f, 1f)

        canvas.save()
        canvas.scale(enter, enter, area.centerX(), area.centerY())

        val cr = 14f
        paint.color = 0x88000000.toInt()
        canvas.drawRoundRect(RectF(area.left + 4f, area.top + 6f, area.right + 4f, area.bottom + 8f), cr, cr, paint)

        paint.shader = LinearGradient(
            area.left, area.top, area.right, area.bottom,
            intArrayOf(0xFF0F172A.toInt(), 0xFF1E293B.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(area, cr, cr, paint)
        paint.shader = null
        stroke.color = 0xFFFACC15.toInt()
        stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(area, cr, cr, stroke)

        // Header bar
        val headH = (area.height() * 0.21f).coerceIn(22f, 34f)
        paint.color = type.accentHex
        canvas.drawRoundRect(RectF(area.left + 2f, area.top + 2f, area.right - 2f, area.top + headH), cr - 2f, cr - 2f, paint)
        paint.color = Color.WHITE; paint.typeface = typeface; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (headH * 0.48f).coerceIn(9f, 14f)
        canvas.drawText("৳ ${type.titleBn}", area.centerX(), area.top + headH * 0.5f + paint.textSize * 0.34f, paint)

        // Rows
        val rows = when (type) {
            FeeChartType.BRTA_DRIVING_LICENSE -> listOf(
                FeeRow("শিক্ষানবিশ (১ ক্যাটাগরি)", 518, ""),
                FeeRow("শিক্ষানবিশ (বাইক + কার)", 748, ""),
                FeeRow("স্মার্ট কার্ড (অপেশাদার ১০ বছর)", 4212, ""),
                FeeRow("স্মার্ট কার্ড (পেশাদার ৫ বছর)", 2542, ""),
                FeeRow("পেশাদার নবায়ন / IDP", 2427, "+")
            )
            FeeChartType.VEHICLE_REGISTRATION -> listOf(
                FeeRow("মোটরসাইকেল ১০০cc (২ বছর ট্যাক্স)", 10600, "+"),
                FeeRow("মোটরসাইকেল ১৫০cc+ (১০ বছর ট্যাক্স)", 21500, "+"),
                FeeRow("ডিজিটাল নম্বরপ্লেট ও ব্লু বুক", 2800, "+"),
                FeeRow("প্রাইভেট কার রেজি./ফিটনেস/ট্যাক্স", 45000, "+")
            )
            FeeChartType.EPASSPORT_FEE -> listOf(
                FeeRow("৪৮ পৃষ্ঠা • ৫ বছর (Regular)", 4025, ""),
                FeeRow("৪৮ পৃষ্ঠা • ১০ বছর (Express)", 8050, ""),
                FeeRow("৬৪ পৃষ্ঠা • ৫ বছর (Regular)", 6325, ""),
                FeeRow("৬৪ পৃষ্ঠা • ১০ বছর (Super Express)", 12075, "")
            )
            FeeChartType.NID_BDRIS_FEE -> listOf(
                FeeRow("জন্ম নিবন্ধন (৪৫ দিনের মধ্যে)", 0, "", "৳০ (ফ্রি)"),
                FeeRow("জন্ম/মৃত্যু সনদ সংশোধন", 100, ""),
                FeeRow("NID তথ্য সংশোধন", 230, "–৳৩৪৫"),
                FeeRow("স্মার্ট NID রি-ইস্যু (সাধারণ)", 345, "")
            )
        }

        val payBarH = (area.height() * 0.16f).coerceIn(18f, 26f)
        val rowsTop = area.top + headH + 4f
        val rowsBottom = area.bottom - payBarH - 6f
        val rowH = ((rowsBottom - rowsTop) / rows.size).coerceAtLeast(12f)

        rows.forEachIndexed { idx, row ->
            val ry = rowsTop + idx * rowH
            if (idx % 2 == 0) {
                paint.color = 0x18FFFFFF
                canvas.drawRect(area.left + 8f, ry + 1f, area.right - 8f, ry + rowH - 1f, paint)
            }
            paint.color = 0xFFE2E8F0.toInt(); paint.typeface = typeface; paint.isFakeBoldText = false; paint.textAlign = Paint.Align.LEFT
            paint.textSize = (rowH * 0.56f).coerceIn(7.5f, 12f)
            canvas.drawText(row.label, area.left + 12f, ry + rowH * 0.5f + paint.textSize * 0.34f, paint)

            val valueText = row.displayOverride ?: "৳${toBengaliDigits((row.amount * fillFrac).toLong())}${row.suffix}"
            paint.color = if (row.amount == 0) 0xFF4ADE80.toInt() else 0xFFFDE047.toInt()
            paint.isFakeBoldText = true; paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(valueText, area.right - 12f, ry + rowH * 0.5f + paint.textSize * 0.34f, paint)
        }

        // Bottom payment channels bar (bKash / Nagad / Rocket / Ekpay / Bank)
        val channels = listOf(
            "bKash" to 0xFFE2136E.toInt(),
            "Nagad" to 0xFFF6921E.toInt(),
            "Rocket" to 0xFF8C3494.toInt(),
            "Ekpay" to 0xFF006A4E.toInt(),
            "Bank" to 0xFF2563EB.toInt()
        )
        val chipGap = 5f
        val chipW = ((area.width() - 16f - chipGap * (channels.size - 1)) / channels.size).coerceAtLeast(20f)
        val py = area.bottom - payBarH - 4f
        channels.forEachIndexed { idx, (name, col) ->
            val cx = area.left + 8f + idx * (chipW + chipGap)
            val glow = if (((t * 3f).toInt() % channels.size) == idx) 1f else 0.88f
            canvas.save()
            canvas.scale(glow, glow, cx + chipW * 0.5f, py + payBarH * 0.5f)
            paint.color = col
            canvas.drawRoundRect(RectF(cx, py, cx + chipW, py + payBarH), 6f, 6f, paint)
            paint.color = Color.WHITE; paint.textAlign = Paint.Align.CENTER; paint.isFakeBoldText = true
            paint.textSize = (payBarH * 0.44f).coerceIn(6.5f, 10f)
            canvas.drawText(name, cx + chipW * 0.5f, py + payBarH * 0.5f + paint.textSize * 0.34f, paint)
            canvas.restore()
        }

        canvas.restore()
    }
}
