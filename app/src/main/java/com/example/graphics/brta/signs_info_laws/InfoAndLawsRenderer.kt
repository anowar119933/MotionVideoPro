package com.example.graphics.brta.signs_info_laws

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.brta.BrtaAssetId
import kotlin.math.sin

/**
 * Folder: signs_info_laws/
 * - Informatory blue rectangular signs (Hospital, Parking, Fuel, First Aid, Bus Stop, One Way)
 * - Animated Traffic Signal Light (Red Stop, Yellow Get Ready, Green Go)
 * - Road Safety & Legal Docs (Helmet/Seatbelt, 4 Core Vehicle Docs, Traffic Police Hand Signals)
 */
object InfoAndLawsRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val rect = RectF()
    private val path = Path()

    fun drawHero(canvas: Canvas, area: RectF, id: BrtaAssetId, tf: Typeface, t: Float): Boolean {
        return when (id) {
            BrtaAssetId.LAW_SIGNAL_ALL -> { drawTrafficLightHero(canvas, area, tf, t); true }
            BrtaAssetId.LAW_FOUR_DOCS -> { drawFourDocsHero(canvas, area, tf); true }
            BrtaAssetId.LAW_HELMET_SEATBELT -> { drawHelmetSeatbeltHero(canvas, area, tf); true }
            BrtaAssetId.LAW_POLICE_SIGNAL_STOP,
            BrtaAssetId.LAW_POLICE_SIGNAL_TURN -> { drawPoliceSignalHero(canvas, area, tf, t, id == BrtaAssetId.LAW_POLICE_SIGNAL_TURN); true }
            BrtaAssetId.INFO_HOSPITAL,
            BrtaAssetId.INFO_PARKING_AREA,
            BrtaAssetId.INFO_FUEL_STATION,
            BrtaAssetId.INFO_FIRST_AID,
            BrtaAssetId.INFO_BUS_STOP,
            BrtaAssetId.INFO_ONE_WAY -> { drawInfoSignHero(canvas, area, id, tf); true }
            else -> false
        }
    }

    private fun drawInfoSignHero(canvas: Canvas, area: RectF, id: BrtaAssetId, tf: Typeface) {
        val label = when (id) {
            BrtaAssetId.INFO_HOSPITAL -> "হাসপাতাল (Hospital)"
            BrtaAssetId.INFO_PARKING_AREA -> "পার্কিং স্থান (Parking Area)"
            BrtaAssetId.INFO_FUEL_STATION -> "পেট্রোল পাম্প / ফুয়েল স্টেশন"
            BrtaAssetId.INFO_FIRST_AID -> "প্রাথমিক চিকিৎসা কেন্দ্র"
            BrtaAssetId.INFO_BUS_STOP -> "বাস স্টপ (Bus Stop)"
            BrtaAssetId.INFO_ONE_WAY -> "একমুখী রাস্তা (One Way)"
            else -> ""
        }
        p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(area, 16f, 16f, p)
        s.color = 0xFF38BDF8.toInt(); s.strokeWidth = 2.6f; canvas.drawRoundRect(area, 16f, 16f, s)
        val r = (area.height() * 0.34f).coerceIn(28f, 62f)
        canvas.save()
        canvas.translate(area.centerX(), area.centerY() - 10f)
        drawBoxedGlyph(canvas, id, r, 0f, 0xFF38BDF8.toInt())
        canvas.restore()
        p.color = Color.WHITE; p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (area.height() * 0.11f).coerceIn(10f, 14f)
        canvas.drawText(label, area.centerX(), area.bottom - 12f, p)
        p.isFakeBoldText = false
    }

    private fun drawTrafficLightHero(canvas: Canvas, area: RectF, tf: Typeface, t: Float) {
        p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(area, 16f, 16f, p)
        s.color = 0xFF34D399.toInt(); s.strokeWidth = 2.6f; canvas.drawRoundRect(area, 16f, 16f, s)
        val active = ((t * 0.8f).toInt() % 3)
        // Traffic light housing
        val lx = area.left + area.width() * 0.28f
        val bh = (area.height() * 0.82f).coerceIn(80f, 160f)
        val bw = bh * 0.42f
        val box = RectF(lx - bw * 0.5f, area.centerY() - bh * 0.5f, lx + bw * 0.5f, area.centerY() + bh * 0.5f)
        p.color = 0xFF1F2937.toInt(); canvas.drawRoundRect(box, bw * 0.3f, bw * 0.3f, p)
        s.color = 0xFF64748B.toInt(); s.strokeWidth = 3f; canvas.drawRoundRect(box, bw * 0.3f, bw * 0.3f, s)
        val lr = bw * 0.30f
        val colors = listOf(0xFFEF4444.toInt(), 0xFFFACC15.toInt(), 0xFF22C55E.toInt())
        val labels = listOf("লাল বাতি — থামুন (Stop)", "হলুদ বাতি — প্রস্তুত হোন", "সবুজ বাতি — চলুন (Go)")
        colors.forEachIndexed { idx, col ->
            val ly = box.top + bh * (0.20f + idx * 0.30f)
            p.color = if (active == idx) col else Color.argb(75, Color.red(col), Color.green(col), Color.blue(col))
            canvas.drawCircle(lx, ly, lr, p)
            // Meaning row on right
            p.color = if (active == idx) col else 0xFF94A3B8.toInt()
            p.typeface = tf; p.isFakeBoldText = (active == idx); p.textAlign = Paint.Align.LEFT
            p.textSize = (area.height() * 0.11f).coerceIn(9f, 14f)
            canvas.drawText(labels[idx], box.right + 18f, ly + p.textSize * 0.35f, p)
        }
        p.isFakeBoldText = false
    }

    private fun drawFourDocsHero(canvas: Canvas, area: RectF, tf: Typeface) {
        p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(area, 16f, 16f, p)
        s.color = 0xFFFACC15.toInt(); s.strokeWidth = 2.6f; canvas.drawRoundRect(area, 16f, 16f, s)
        p.color = 0xFFFDE047.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (area.height() * 0.11f).coerceIn(9f, 14f)
        canvas.drawText("গাড়ির ৪টি মূল কাগজপত্র", area.centerX(), area.top + 22f, p)
        val docs = listOf(
            Pair("ব্লু বুক", 0xFF0284C7.toInt()),
            Pair("ট্যাক্স টোকেন", 0xFF059669.toInt()),
            Pair("ফিটনেস", 0xFFD97706.toInt()),
            Pair("রুট পারমিট", 0xFF7C3AED.toInt())
        )
        val cw = (area.width() - 36f) / 4f
        val top = area.top + 34f
        val ch = (area.bottom - top - 14f).coerceAtLeast(42f)
        docs.forEachIndexed { idx, (name, col) ->
            val r = RectF(area.left + 10f + idx * (cw + 5f), top, area.left + 10f + idx * (cw + 5f) + cw, top + ch)
            p.color = col; canvas.drawRoundRect(r, 8f, 8f, p)
            p.color = Color.WHITE; p.textSize = (cw * 0.18f).coerceIn(7.5f, 11f)
            canvas.drawText(name, r.centerX(), r.centerY() + 4f, p)
        }
        p.isFakeBoldText = false
    }

    private fun drawHelmetSeatbeltHero(canvas: Canvas, area: RectF, tf: Typeface) {
        p.color = 0xFF064E3B.toInt(); canvas.drawRoundRect(area, 16f, 16f, p)
        s.color = 0xFF34D399.toInt(); s.strokeWidth = 2.6f; canvas.drawRoundRect(area, 16f, 16f, s)
        val hr = (area.height() * 0.28f).coerceIn(22f, 44f)
        // Helmet left
        p.color = 0xFFEF4444.toInt()
        canvas.drawArc(RectF(area.left + area.width() * 0.28f - hr, area.centerY() - hr, area.left + area.width() * 0.28f + hr, area.centerY() + hr), 180f, 200f, true, p)
        p.color = 0xFF38BDF8.toInt()
        canvas.drawRect(area.left + area.width() * 0.28f, area.centerY() - hr * 0.35f, area.left + area.width() * 0.28f + hr * 0.9f, area.centerY() + hr * 0.18f, p)
        // Seatbelt right
        val sx = area.right - area.width() * 0.28f
        s.color = 0xFFFACC15.toInt(); s.strokeWidth = 10f
        canvas.drawLine(sx - hr * 0.7f, area.centerY() - hr * 0.7f, sx + hr * 0.7f, area.centerY() + hr * 0.7f, s)
        p.color = Color.WHITE; p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (area.height() * 0.11f).coerceIn(9f, 14f)
        canvas.drawText("হেলমেট ও সিটবেল্ট • নিরাপদ সড়ক", area.centerX(), area.bottom - 12f, p)
        p.isFakeBoldText = false
    }

    private fun drawPoliceSignalHero(canvas: Canvas, area: RectF, tf: Typeface, t: Float, wave: Boolean) {
        p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(area, 16f, 16f, p)
        s.color = 0xFF38BDF8.toInt(); s.strokeWidth = 2.6f; canvas.drawRoundRect(area, 16f, 16f, s)
        val cx = area.centerX()
        val cy = area.centerY() - 8f
        // Traffic police silhouette
        p.color = 0xFF38BDF8.toInt(); canvas.drawRoundRect(RectF(cx - 22f, cy - 10f, cx + 22f, cy + 36f), 10f, 10f, p)
        p.color = 0xFFFDE68A.toInt(); canvas.drawCircle(cx, cy - 28f, 16f, p)
        p.color = 0xFF1D4ED8.toInt(); canvas.drawArc(RectF(cx - 18f, cy - 50f, cx + 18f, cy - 24f), 180f, 180f, true, p)
        // Animated hand signal
        val swing = if (wave) sin(t * 5f) * 20f else 0f
        s.color = Color.WHITE; s.strokeWidth = 8f
        canvas.drawLine(cx - 20f, cy - 2f, cx - 64f, cy - 24f + swing, s)
        canvas.drawLine(cx + 20f, cy - 2f, cx + 64f, cy - 18f - swing, s)
        p.color = 0xFFFDE047.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (area.height() * 0.11f).coerceIn(9f, 13f)
        canvas.drawText(if (wave) "ডানে-বামে যাওয়ার হাতের ইশারা" else "সামনে ও পেছন থেকে থামানোর সংকেত", cx, area.bottom - 12f, p)
        p.isFakeBoldText = false
    }

    // ==================== COMPACT BOXED GLYPHS ====================

    fun drawBoxedGlyph(canvas: Canvas, id: BrtaAssetId, r: Float, t: Float, accent: Int): Boolean {
        when (id) {
            BrtaAssetId.INFO_HOSPITAL -> drawBlueSquare(canvas, r, "H", Color.WHITE, redPlus = true)
            BrtaAssetId.INFO_PARKING_AREA -> drawBlueSquare(canvas, r, "P", Color.WHITE)
            BrtaAssetId.INFO_FUEL_STATION -> {
                drawBlueSquare(canvas, r, "", Color.WHITE)
                p.color = Color.WHITE; canvas.drawRoundRect(RectF(-r * 0.36f, -r * 0.44f, r * 0.24f, r * 0.50f), r * 0.10f, r * 0.10f, p)
                p.color = 0xFF0284C7.toInt(); canvas.drawRect(-r * 0.24f, -r * 0.30f, r * 0.12f, 0f, p)
                s.color = 0xFFFACC15.toInt(); s.strokeWidth = r * 0.10f; canvas.drawLine(r * 0.26f, -r * 0.18f, r * 0.48f, r * 0.34f, s)
            }
            BrtaAssetId.INFO_FIRST_AID -> {
                drawBlueSquare(canvas, r, "", Color.WHITE)
                p.color = Color.WHITE; canvas.drawRect(-r * 0.56f, -r * 0.56f, r * 0.56f, r * 0.56f, p)
                p.color = 0xFFDC2626.toInt()
                canvas.drawRect(-r * 0.14f, -r * 0.40f, r * 0.14f, r * 0.40f, p)
                canvas.drawRect(-r * 0.40f, -r * 0.14f, r * 0.40f, r * 0.14f, p)
            }
            BrtaAssetId.INFO_BUS_STOP -> drawBlueSquare(canvas, r, "BUS", 0xFFFDE047.toInt())
            BrtaAssetId.INFO_ONE_WAY -> {
                drawBlueSquare(canvas, r, "", Color.WHITE)
                s.color = Color.WHITE; s.strokeWidth = r * 0.20f
                canvas.drawLine(0f, r * 0.52f, 0f, -r * 0.46f, s)
                canvas.drawLine(-r * 0.32f, -r * 0.14f, 0f, -r * 0.48f, s)
                canvas.drawLine(r * 0.32f, -r * 0.14f, 0f, -r * 0.48f, s)
            }
            BrtaAssetId.LAW_SIGNAL_ALL -> drawMiniSignal(canvas, r, (t * 0.9f).toInt() % 3)
            BrtaAssetId.LAW_SIGNAL_RED -> drawMiniSignal(canvas, r, 0)
            BrtaAssetId.LAW_SIGNAL_YELLOW -> drawMiniSignal(canvas, r, 1)
            BrtaAssetId.LAW_SIGNAL_GREEN -> drawMiniSignal(canvas, r, 2)
            BrtaAssetId.LAW_HELMET_SEATBELT -> {
                p.color = 0xFFEF4444.toInt(); canvas.drawArc(RectF(-r * 0.72f, -r * 0.68f, r * 0.72f, r * 0.68f), 180f, 200f, true, p)
                p.color = 0xFF38BDF8.toInt(); canvas.drawRect(0f, -r * 0.20f, r * 0.68f, r * 0.22f, p)
            }
            BrtaAssetId.LAW_FOUR_DOCS -> {
                p.color = Color.WHITE; canvas.drawRoundRect(RectF(-r * 0.58f, -r * 0.72f, r * 0.58f, r * 0.72f), r * 0.14f, r * 0.14f, p)
                p.color = 0xFF0284C7.toInt(); canvas.drawRect(-r * 0.40f, -r * 0.46f, r * 0.40f, -r * 0.22f, p)
                p.color = 0xFF059669.toInt(); canvas.drawRect(-r * 0.40f, -r * 0.08f, r * 0.40f, r * 0.16f, p)
                p.color = 0xFFD97706.toInt(); canvas.drawRect(-r * 0.40f, r * 0.30f, r * 0.40f, r * 0.54f, p)
            }
            BrtaAssetId.LAW_POLICE_SIGNAL_STOP,
            BrtaAssetId.LAW_POLICE_SIGNAL_TURN -> {
                p.color = 0xFFFDE68A.toInt(); canvas.drawCircle(0f, -r * 0.36f, r * 0.26f, p)
                p.color = 0xFF38BDF8.toInt(); canvas.drawRoundRect(RectF(-r * 0.40f, -r * 0.04f, r * 0.40f, r * 0.64f), r * 0.16f, r * 0.16f, p)
                s.color = Color.WHITE; s.strokeWidth = r * 0.14f
                canvas.drawLine(-r * 0.40f, r * 0.06f, -r * 0.80f, -r * 0.24f, s)
                canvas.drawLine(r * 0.40f, r * 0.06f, r * 0.80f, -r * 0.24f, s)
            }
            else -> return false
        }
        return true
    }

    private fun drawBlueSquare(canvas: Canvas, r: Float, label: String, fg: Int, redPlus: Boolean = false) {
        p.color = 0xFF1D4ED8.toInt()
        rect.set(-r * 0.84f, -r * 0.84f, r * 0.84f, r * 0.84f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        s.color = Color.WHITE; s.strokeWidth = r * 0.09f; canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, s)
        if (label.isNotEmpty()) {
            p.color = fg; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            p.textAlign = Paint.Align.CENTER; p.textSize = if (label.length > 1) r * 0.56f else r * 1.05f
            canvas.drawText(label, 0f, p.textSize * 0.34f, p)
        }
        if (redPlus) {
            p.color = 0xFFEF4444.toInt()
            canvas.drawRect(r * 0.34f, -r * 0.62f, r * 0.52f, -r * 0.26f, p)
            canvas.drawRect(r * 0.25f, -r * 0.53f, r * 0.61f, -r * 0.35f, p)
        }
    }

    private fun drawMiniSignal(canvas: Canvas, r: Float, active: Int) {
        p.color = 0xFF1F2937.toInt()
        canvas.drawRoundRect(RectF(-r * 0.42f, -r * 0.86f, r * 0.42f, r * 0.86f), r * 0.22f, r * 0.22f, p)
        s.color = 0xFF94A3B8.toInt(); s.strokeWidth = r * 0.08f
        canvas.drawRoundRect(RectF(-r * 0.42f, -r * 0.86f, r * 0.42f, r * 0.86f), r * 0.22f, r * 0.22f, s)
        val cols = listOf(0xFFEF4444.toInt(), 0xFFFACC15.toInt(), 0xFF22C55E.toInt())
        cols.forEachIndexed { idx, col ->
            val ly = -r * 0.50f + idx * r * 0.50f
            p.color = if (idx == active) col else Color.argb(65, Color.red(col), Color.green(col), Color.blue(col))
            canvas.drawCircle(0f, ly, r * 0.20f, p)
        }
    }
}
