package com.example.graphics.brta.exams

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.brta.BrtaAssetId
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Folder: brta_exams/
 * Animated Driving License Exam scenes for written, viva, motorcycle zigzag/braking,
 * car forward-reverse/parking/safety check, pass SMS popup, and fail/re-test fee.
 */
object BrtaExamScenes {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val rect = RectF()
    private val path = Path()

    fun drawHeroScene(canvas: Canvas, area: RectF, id: BrtaAssetId, tf: Typeface, t: Float): Boolean {
        return when (id) {
            BrtaAssetId.EXAM_WRITTEN_TEST -> { drawWrittenTest(canvas, area, tf, t); true }
            BrtaAssetId.EXAM_VIVA_BOARD -> { drawVivaBoard(canvas, area, tf, t); true }
            BrtaAssetId.EXAM_BIKE_ZIGZAG -> { drawBikeZigzag(canvas, area, tf, t); true }
            BrtaAssetId.EXAM_BIKE_BRAKING -> { drawBikeBraking(canvas, area, tf, t); true }
            BrtaAssetId.EXAM_CAR_FORWARD_REVERSE -> { drawCarForwardReverse(canvas, area, tf, t); true }
            BrtaAssetId.EXAM_CAR_PARKING_BOX -> { drawCarParkingBox(canvas, area, tf, t); true }
            BrtaAssetId.EXAM_SAFETY_CHECK -> { drawSafetyCheck(canvas, area, tf, t); true }
            BrtaAssetId.EXAM_RESULT_PASS -> { drawResultPass(canvas, area, tf, t); true }
            BrtaAssetId.EXAM_RESULT_FAIL_RETEST -> { drawResultFailRetest(canvas, area, tf, t); true }
            else -> false
        }
    }

    private fun drawCardBg(canvas: Canvas, area: RectF, topHex: Int, borderHex: Int) {
        p.color = 0x55000000
        rect.set(area.left + 3f, area.top + 5f, area.right + 3f, area.bottom + 6f)
        canvas.drawRoundRect(rect, 16f, 16f, p)
        p.color = topHex
        canvas.drawRoundRect(area, 16f, 16f, p)
        s.color = borderHex; s.strokeWidth = 2.6f
        canvas.drawRoundRect(area, 16f, 16f, s)
    }

    private fun drawWrittenTest(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        drawCardBg(canvas, area, 0xFF0F172A.toInt(), 0xFF38BDF8.toInt())
        // OMR Question Paper Sheet
        val shW = area.width() * 0.44f
        val shR = RectF(area.left + 14f, area.top + 14f, area.left + 14f + shW, area.bottom - 14f)
        p.color = Color.WHITE; canvas.drawRoundRect(shR, 8f, 8f, p)
        p.color = 0xFF0F172A.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (shR.height() * 0.11f).coerceIn(8f, 12f)
        canvas.drawText("OMR / লিখিত শিট", shR.centerX(), shR.top + p.textSize + 5f, p)
        // Bubbles grid
        for (row in 0..3) {
            val ry = shR.top + shR.height() * 0.28f + row * (shR.height() * 0.17f)
            for (col in 0..3) {
                val cx = shR.left + 18f + col * (shW * 0.22f)
                val filled = (row + col) % 4 == 1
                p.color = if (filled) 0xFF0F172A.toInt() else 0xFFCBD5E1.toInt()
                canvas.drawCircle(cx, ry, (shR.height() * 0.048f).coerceIn(4f, 7f), p)
            }
        }
        // Moving ballpoint pen
        val penY = shR.top + shR.height() * (0.35f + 0.30f * abs(sin(t * 2.5f)))
        s.color = 0xFF1D4ED8.toInt(); s.strokeWidth = 6f
        canvas.drawLine(shR.right - 22f, penY, shR.right + 16f, penY - 22f, s)

        // Wall Clock with 20 MIN badge
        val cx = area.right - area.width() * 0.25f
        val cy = area.top + area.height() * 0.34f
        val cr = (area.height() * 0.20f).coerceIn(18f, 34f)
        p.color = Color.WHITE; canvas.drawCircle(cx, cy, cr, p)
        s.color = 0xFFEF4444.toInt(); s.strokeWidth = 3f; canvas.drawCircle(cx, cy, cr, s)
        val a = t * 2.0f
        s.color = 0xFF0F172A.toInt(); s.strokeWidth = 2.6f
        canvas.drawLine(cx, cy, cx + sin(a) * cr * 0.6f, cy - cos(a) * cr * 0.6f, s)
        // Badges: 20 min & 12/20 pass mark
        val b1 = RectF(cx - cr * 1.4f, cy + cr + 6f, cx + cr * 1.4f, cy + cr + 26f)
        p.color = 0xFFF59E0B.toInt(); canvas.drawRoundRect(b1, 10f, 10f, p)
        p.color = 0xFF0F172A.toInt(); p.textSize = 10f
        canvas.drawText("সময়: ২০ মিনিট", b1.centerX(), b1.centerY() + 3.5f, p)
        val b2 = RectF(b1.left, b1.bottom + 5f, b1.right, b1.bottom + 25f)
        p.color = 0xFF059669.toInt(); canvas.drawRoundRect(b2, 10f, 10f, p)
        p.color = Color.WHITE
        canvas.drawText("পাশ নম্বর: ১২ / ২০", b2.centerX(), b2.centerY() + 3.5f, p)
        p.isFakeBoldText = false
    }

    private fun drawVivaBoard(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        drawCardBg(canvas, area, 0xFF1E293B.toInt(), 0xFF34D399.toInt())
        val floorY = area.bottom - 18f
        // Table
        p.color = 0xFF92400E.toInt()
        canvas.drawRoundRect(RectF(area.left + 20f, floorY - 34f, area.right - 20f, floorY - 18f), 6f, 6f, p)
        // Examiner on left holding traffic sign chart
        val exX = area.left + area.width() * 0.28f
        drawMiniAvatar(canvas, exX, floorY - 56f, 0xFF0284C7.toInt(), 0xFFFDE68A.toInt())
        // Sign Chart in center
        val chart = RectF(area.centerX() - 28f, area.top + 16f, area.centerX() + 28f, floorY - 36f)
        p.color = Color.WHITE; canvas.drawRoundRect(chart, 6f, 6f, p)
        p.color = 0xFFDC2626.toInt(); canvas.drawCircle(chart.centerX(), chart.top + 22f, 12f, p)
        p.color = 0xFFFACC15.toInt()
        path.reset(); path.moveTo(chart.centerX(), chart.bottom - 34f); path.lineTo(chart.centerX() + 14f, chart.bottom - 10f); path.lineTo(chart.centerX() - 14f, chart.bottom - 10f); path.close()
        canvas.drawPath(path, p)
        // Candidate on right
        val canX = area.right - area.width() * 0.26f
        val nod = sin(t * 4f) * 3f
        drawMiniAvatar(canvas, canX, floorY - 56f + nod, 0xFF059669.toInt(), 0xFFFDE68A.toInt())
        // Header badge
        p.color = 0xFF34D399.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (area.height() * 0.10f).coerceIn(9f, 13f)
        canvas.drawText("মৌখিক / ভাইভা বোর্ড (Viva Board)", area.centerX(), area.bottom - 5f, p)
        p.isFakeBoldText = false
    }

    private fun drawBikeZigzag(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        drawCardBg(canvas, area, 0xFF1F2937.toInt(), 0xFFF97316.toInt())
        // Road strip
        val ry = area.centerY() + 12f
        p.color = 0xFF374151.toInt()
        canvas.drawRect(area.left + 6f, ry - 44f, area.right - 6f, ry + 44f, p)
        // 5 Red-White Traffic Cones
        val coneCount = 5
        val span = area.width() - 64f
        for (i in 0 until coneCount) {
            val cx = area.left + 32f + i * (span / (coneCount - 1))
            val cy = ry + if (i % 2 == 0) -10f else 10f
            p.color = 0xFFEF4444.toInt()
            path.reset(); path.moveTo(cx, cy - 22f); path.lineTo(cx + 10f, cy + 4f); path.lineTo(cx - 10f, cy + 4f); path.close()
            canvas.drawPath(path, p)
            p.color = Color.WHITE; canvas.drawRect(cx - 6f, cy - 8f, cx + 6f, cy - 2f, p)
        }
        // Dashed sinusoidal path
        s.color = 0xFFFDE047.toInt(); s.strokeWidth = 3f
        s.pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
        path.reset()
        for (step in 0..40) {
            val f = step / 40f
            val px = area.left + 20f + f * (area.width() - 40f)
            val py = ry + sin(f * Math.PI * 4.0).toFloat() * 26f
            if (step == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        canvas.drawPath(path, s)
        s.pathEffect = null
        // Animated helmeted biker weaving through cones
        val f = (t * 0.25f) % 1f
        val bx = area.left + 20f + f * (area.width() - 40f)
        val by = ry + sin(f * Math.PI * 4.0).toFloat() * 26f
        p.color = 0xFF38BDF8.toInt(); canvas.drawCircle(bx, by - 12f, 10f, p) // helmet
        p.color = 0xFFF43F5E.toInt(); canvas.drawRoundRect(RectF(bx - 16f, by - 4f, bx + 16f, by + 10f), 6f, 6f, p)
        p.color = Color.WHITE; p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (area.height() * 0.11f).coerceIn(9f, 13f)
        canvas.drawText("মোটরসাইকেল জিগজ্যাগ টেস্ট (Zigzag)", area.centerX(), area.top + 20f, p)
        p.isFakeBoldText = false
    }

    private fun drawBikeBraking(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        drawCardBg(canvas, area, 0xFF1F2937.toInt(), 0xFFFACC15.toInt())
        val roadY = area.bottom - 38f
        p.color = 0xFF374151.toInt(); canvas.drawRect(area.left + 6f, roadY - 36f, area.right - 6f, roadY + 26f, p)
        // White STOP LINE
        val stopX = area.right - area.width() * 0.26f
        p.color = Color.WHITE; canvas.drawRect(stopX, roadY - 36f, stopX + 8f, roadY + 26f, p)
        p.textAlign = Paint.Align.CENTER; p.typeface = tf; p.isFakeBoldText = true; p.textSize = 10f
        canvas.drawText("STOP LINE", stopX, roadY - 42f, p)
        // Bike rolling in and braking smoothly before Stop Line
        val cycle = (t * 0.45f) % 1f
        val ease = 1f - (1f - cycle) * (1f - cycle)
        val bx = area.left + 32f + ease * (stopX - area.left - 62f)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(bx - 16f, roadY + 2f, 10f, p); canvas.drawCircle(bx + 18f, roadY + 2f, 10f, p)
        p.color = 0xFFEF4444.toInt(); canvas.drawRoundRect(RectF(bx - 18f, roadY - 14f, bx + 18f, roadY), 6f, 6f, p)
        p.color = 0xFF38BDF8.toInt(); canvas.drawCircle(bx - 2f, roadY - 26f, 9f, p)
        p.color = Color.WHITE; p.textSize = (area.height() * 0.11f).coerceIn(9f, 13f)
        canvas.drawText("ব্রেকিং টেস্ট • পা মাটিতে নয়", area.centerX(), area.top + 20f, p)
        p.isFakeBoldText = false
    }

    private fun drawCarForwardReverse(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        drawCardBg(canvas, area, 0xFF0F172A.toInt(), 0xFF38BDF8.toInt())
        val roadY = area.centerY() + 14f
        p.color = 0xFF334155.toInt(); canvas.drawRect(area.left + 8f, roadY - 26f, area.right - 8f, roadY + 36f, p)
        val dir = sin(t * 1.8f)
        val cx = area.centerX() + dir * (area.width() * 0.24f)
        p.color = 0xFFEF4444.toInt()
        canvas.drawRoundRect(RectF(cx - 32f, roadY - 18f, cx + 32f, roadY + 14f), 10f, 10f, p)
        p.color = 0xFFBAE6FD.toInt()
        canvas.drawRoundRect(RectF(cx - 18f, roadY - 30f, cx + 18f, roadY - 12f), 6f, 6f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(cx - 18f, roadY + 16f, 9f, p); canvas.drawCircle(cx + 18f, roadY + 16f, 9f, p)
        val modeTxt = if (cos(t * 1.8f) >= 0f) "FORWARD ➔" else "⬅ REVERSE"
        p.color = 0xFFFDE047.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (area.height() * 0.12f).coerceIn(10f, 14f)
        canvas.drawText(modeTxt, area.centerX(), area.top + 24f, p)
        p.color = Color.WHITE; p.textSize = (area.height() * 0.09f).coerceIn(8f, 11f)
        canvas.drawText("প্রাইভেট কার: ফরওয়ার্ড ও রিভার্স গিয়ার", area.centerX(), area.bottom - 10f, p)
        p.isFakeBoldText = false
    }

    private fun drawCarParkingBox(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        drawCardBg(canvas, area, 0xFF1F2937.toInt(), 0xFFFACC15.toInt())
        val box = RectF(area.centerX() - area.width() * 0.24f, area.centerY() - 26f, area.centerX() + area.width() * 0.24f, area.bottom - 20f)
        s.color = 0xFFFACC15.toInt(); s.strokeWidth = 4f
        canvas.drawRect(box, s)
        val slide = sin(t * 2f) * 14f
        val car = RectF(box.centerX() - 28f + slide * 0.4f, box.top + 12f, box.centerX() + 28f + slide * 0.4f, box.bottom - 12f)
        p.color = 0xFF38BDF8.toInt(); canvas.drawRoundRect(car, 12f, 12f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(RectF(car.left + 8f, car.top + 14f, car.right - 8f, car.bottom - 14f), 6f, 6f, p)
        p.color = 0xFFFACC15.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (area.height() * 0.11f).coerceIn(9f, 13f)
        canvas.drawText("পার্কিং বক্স টেস্ট (Parking Box)", area.centerX(), area.top + 22f, p)
        p.isFakeBoldText = false
    }

    private fun drawSafetyCheck(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        drawCardBg(canvas, area, 0xFF064E3B.toInt(), 0xFF34D399.toInt())
        val items = listOf("সিটবেল্ট ✓", "সাইড মিরর ✓", "ইন্ডিকেটর ✓")
        val rowW = (area.width() - 32f) / 3f
        val blink = ((t * 4f).toInt() % 2 == 0)
        items.forEachIndexed { idx, label ->
            val ir = RectF(area.left + 10f + idx * (rowW + 6f), area.centerY() - 28f, area.left + 10f + idx * (rowW + 6f) + rowW, area.centerY() + 34f)
            p.color = if (idx == 2 && blink) 0xFFF59E0B.toInt() else 0xFF047857.toInt()
            canvas.drawRoundRect(ir, 12f, 12f, p)
            s.color = 0xFF6EE7B7.toInt(); s.strokeWidth = 2f; canvas.drawRoundRect(ir, 12f, 12f, s)
            p.color = Color.WHITE; p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
            p.textSize = (ir.width() * 0.16f).coerceIn(8f, 12f)
            canvas.drawText(label, ir.centerX(), ir.centerY() + 4f, p)
        }
        p.color = 0xFFFDE047.toInt(); p.textSize = (area.height() * 0.12f).coerceIn(9f, 13f)
        canvas.drawText("গাড়ির সেফটি চেক", area.centerX(), area.top + 24f, p)
        p.isFakeBoldText = false
    }

    private fun drawResultPass(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        drawCardBg(canvas, area, 0xFF052E16.toInt(), 0xFF4ADE80.toInt())
        val sc = 1f + 0.05f * sin(t * 5f)
        // Phone SMS popup
        val ph = RectF(area.centerX() - area.width() * 0.34f, area.top + 16f, area.centerX() + area.width() * 0.34f, area.bottom - 14f)
        canvas.save(); canvas.scale(sc, sc, ph.centerX(), ph.centerY())
        p.color = Color.WHITE; canvas.drawRoundRect(ph, 14f, 14f, p)
        p.color = 0xFF16A34A.toInt(); canvas.drawCircle(ph.centerX(), ph.top + ph.height() * 0.28f, ph.height() * 0.16f, p)
        s.color = Color.WHITE; s.strokeWidth = 4f
        canvas.drawLine(ph.centerX() - 10f, ph.top + ph.height() * 0.28f, ph.centerX() - 2f, ph.top + ph.height() * 0.35f, s)
        canvas.drawLine(ph.centerX() - 2f, ph.top + ph.height() * 0.35f, ph.centerX() + 12f, ph.top + ph.height() * 0.21f, s)
        p.color = 0xFF059669.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (ph.height() * 0.14f).coerceIn(10f, 15f)
        canvas.drawText("Congratulations!", ph.centerX(), ph.centerY() + 10f, p)
        p.color = 0xFF0F172A.toInt(); p.textSize = (ph.height() * 0.11f).coerceIn(8f, 12f)
        canvas.drawText("আপনি পরীক্ষায় পাশ করেছেন ✓", ph.centerX(), ph.bottom - 18f, p)
        canvas.restore()
        p.isFakeBoldText = false
    }

    private fun drawResultFailRetest(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        drawCardBg(canvas, area, 0xFF450A0A.toInt(), 0xFFF87171.toInt())
        val cx = area.left + area.width() * 0.26f
        p.color = 0xFFDC2626.toInt(); canvas.drawCircle(cx, area.centerY(), (area.height() * 0.26f).coerceIn(20f, 38f), p)
        s.color = Color.WHITE; s.strokeWidth = 5f
        val d = (area.height() * 0.12f).coerceIn(9f, 16f)
        canvas.drawLine(cx - d, area.centerY() - d, cx + d, area.centerY() + d, s)
        canvas.drawLine(cx + d, area.centerY() - d, cx - d, area.centerY() + d, s)
        val rx = area.right - area.width() * 0.34f
        p.color = Color.WHITE; p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (area.height() * 0.12f).coerceIn(9f, 13f)
        canvas.drawText("ফেল • রি-টেস্ট আবেদন", rx, area.top + area.height() * 0.30f, p)
        val btn = RectF(rx - 68f, area.centerY() - 8f, rx + 68f, area.centerY() + 24f)
        p.color = 0xFFF59E0B.toInt(); canvas.drawRoundRect(btn, 10f, 10f, p)
        p.color = 0xFF0F172A.toInt(); p.textSize = 11f
        canvas.drawText("Re-test Apply", btn.centerX(), btn.centerY() + 4f, p)
        p.color = 0xFFFCA5A5.toInt(); p.textSize = 10f
        canvas.drawText("ফি: ১০০ - ১৫০ টাকা", rx, area.bottom - 14f, p)
        p.isFakeBoldText = false
    }

    private fun drawMiniAvatar(canvas: Canvas, cx: Float, cy: Float, shirt: Int, skin: Int) {
        p.color = shirt; canvas.drawArc(RectF(cx - 22f, cy + 12f, cx + 22f, cy + 56f), 180f, 180f, true, p)
        p.color = skin; canvas.drawCircle(cx, cy, 14f, p)
    }

    // ==================== COMPACT BOXED GLYPHS ====================

    fun drawBoxedGlyph(canvas: Canvas, id: BrtaAssetId, r: Float, t: Float, accent: Int): Boolean {
        when (id) {
            BrtaAssetId.EXAM_WRITTEN_TEST -> {
                p.color = Color.WHITE; canvas.drawRoundRect(RectF(-r * 0.62f, -r * 0.78f, r * 0.62f, r * 0.78f), r * 0.14f, r * 0.14f, p)
                p.color = 0xFF0F172A.toInt(); canvas.drawCircle(-r * 0.20f, -r * 0.22f, r * 0.12f, p); canvas.drawCircle(r * 0.20f, r * 0.18f, r * 0.12f, p)
                s.color = 0xFF059669.toInt(); s.strokeWidth = r * 0.14f; canvas.drawLine(-r * 0.30f, r * 0.50f, r * 0.30f, r * 0.50f, s)
            }
            BrtaAssetId.EXAM_VIVA_BOARD -> {
                p.color = 0xFFFDE68A.toInt(); canvas.drawCircle(-r * 0.34f, -r * 0.24f, r * 0.24f, p); canvas.drawCircle(r * 0.34f, -r * 0.24f, r * 0.24f, p)
                p.color = 0xFF38BDF8.toInt(); canvas.drawRect(-r * 0.72f, r * 0.16f, r * 0.72f, r * 0.52f, p)
            }
            BrtaAssetId.EXAM_BIKE_ZIGZAG -> {
                s.color = 0xFFFDE047.toInt(); s.strokeWidth = r * 0.14f
                path.reset(); path.moveTo(-r * 0.68f, r * 0.42f); path.lineTo(-r * 0.22f, -r * 0.42f); path.lineTo(r * 0.22f, r * 0.42f); path.lineTo(r * 0.68f, -r * 0.42f)
                canvas.drawPath(path, s)
                p.color = 0xFFEF4444.toInt(); canvas.drawCircle(-r * 0.22f, -r * 0.42f, r * 0.16f, p); canvas.drawCircle(r * 0.22f, r * 0.42f, r * 0.16f, p)
            }
            BrtaAssetId.EXAM_BIKE_BRAKING -> {
                p.color = Color.WHITE; canvas.drawRect(r * 0.36f, -r * 0.72f, r * 0.58f, r * 0.72f, p)
                p.color = 0xFFEF4444.toInt(); canvas.drawCircle(-r * 0.18f, 0f, r * 0.42f, p)
            }
            BrtaAssetId.EXAM_CAR_FORWARD_REVERSE -> {
                s.color = 0xFFFDE047.toInt(); s.strokeWidth = r * 0.16f
                canvas.drawLine(-r * 0.68f, -r * 0.24f, r * 0.68f, -r * 0.24f, s)
                canvas.drawLine(r * 0.36f, -r * 0.52f, r * 0.68f, -r * 0.24f, s)
                canvas.drawLine(-r * 0.68f, r * 0.26f, r * 0.68f, r * 0.26f, s)
                canvas.drawLine(-r * 0.36f, r * 0.54f, -r * 0.68f, r * 0.26f, s)
            }
            BrtaAssetId.EXAM_CAR_PARKING_BOX -> {
                s.color = 0xFFFACC15.toInt(); s.strokeWidth = r * 0.14f
                canvas.drawRect(-r * 0.66f, -r * 0.66f, r * 0.66f, r * 0.66f, s)
                p.color = 0xFF38BDF8.toInt(); canvas.drawRoundRect(RectF(-r * 0.36f, -r * 0.42f, r * 0.36f, r * 0.42f), r * 0.16f, r * 0.16f, p)
            }
            BrtaAssetId.EXAM_SAFETY_CHECK -> {
                p.color = 0xFF34D399.toInt(); canvas.drawCircle(0f, 0f, r * 0.80f, p)
                s.color = Color.WHITE; s.strokeWidth = r * 0.18f
                canvas.drawLine(-r * 0.34f, 0f, -r * 0.06f, r * 0.28f, s)
                canvas.drawLine(-r * 0.06f, r * 0.28f, r * 0.38f, -r * 0.24f, s)
            }
            BrtaAssetId.EXAM_RESULT_PASS -> {
                p.color = 0xFF22C55E.toInt(); canvas.drawCircle(0f, 0f, r * 0.82f, p)
                s.color = Color.WHITE; s.strokeWidth = r * 0.20f
                canvas.drawLine(-r * 0.36f, 0f, -r * 0.06f, r * 0.32f, s)
                canvas.drawLine(-r * 0.06f, r * 0.32f, r * 0.40f, -r * 0.26f, s)
            }
            BrtaAssetId.EXAM_RESULT_FAIL_RETEST -> {
                p.color = 0xFFEF4444.toInt(); canvas.drawCircle(0f, 0f, r * 0.82f, p)
                s.color = Color.WHITE; s.strokeWidth = r * 0.20f
                canvas.drawLine(-r * 0.34f, -r * 0.34f, r * 0.34f, r * 0.34f, s)
                canvas.drawLine(r * 0.34f, -r * 0.34f, -r * 0.34f, r * 0.34f, s)
            }
            else -> return false
        }
        return true
    }
}
