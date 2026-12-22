package com.example.graphics.politics.public_interaction

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.politics.PoliticsAssetId
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import kotlin.math.sin

/**
 * Folder 6: public_interaction/
 * Public engagement & door-to-door scenes: Courtyard meeting, tea stall chat,
 * farmers/workers, caring for elderly, door-to-door leaflets, and complaint listening box.
 */
object PublicInteractionRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val r = RectF()
    private val path = Path()

    fun drawBoxedGlyph(canvas: Canvas, id: PoliticsAssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        val s = radius * 0.90f
        return when (id) {
            PoliticsAssetId.INTERACT_COURTYARD_MEETING -> { drawCourtyard(canvas, s); true }
            PoliticsAssetId.INTERACT_TEA_STALL -> { drawTeaStall(canvas, s, t); true }
            PoliticsAssetId.INTERACT_FARMERS_WORKERS -> { drawFarmersWorkers(canvas, s); true }
            PoliticsAssetId.INTERACT_CARING_ELDERLY -> { drawCaringElderly(canvas, s); true }
            PoliticsAssetId.INTERACT_DOOR_TO_DOOR -> { drawDoorToDoor(canvas, s); true }
            PoliticsAssetId.INTERACT_COMPLAINT_LISTENING -> { drawComplaintNotepad(canvas, s); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: PoliticsAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            PoliticsAssetId.INTERACT_COURTYARD_MEETING -> "উঠান বৈঠক ও জনমত"
            PoliticsAssetId.INTERACT_TEA_STALL -> "চায়ের দোকানে সাধারণ আড্ডা"
            PoliticsAssetId.INTERACT_FARMERS_WORKERS -> "কৃষক ও শ্রমিকের সাথে"
            PoliticsAssetId.INTERACT_CARING_ELDERLY -> "বয়স্ক ও অসুস্থদের খোঁজখবর"
            PoliticsAssetId.INTERACT_DOOR_TO_DOOR -> "বাড়ি বাড়ি গিয়ে গণসংযোগ"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFFB45309.toInt(), 0xFF451A03.toInt(), 0xFFFBBF24.toInt(), tf, label)
        val cx = bounds.centerX() - bounds.width() * 0.14f
        val cy = bounds.centerY() + bounds.height() * 0.10f
        val s = bounds.height() * 0.35f
        canvas.save()
        canvas.translate(cx, cy)
        when (id) {
            PoliticsAssetId.INTERACT_COURTYARD_MEETING -> drawCourtyard(canvas, s * 1.15f)
            PoliticsAssetId.INTERACT_TEA_STALL -> drawTeaStall(canvas, s * 1.15f, t)
            PoliticsAssetId.INTERACT_FARMERS_WORKERS -> drawFarmersWorkers(canvas, s * 1.15f)
            PoliticsAssetId.INTERACT_CARING_ELDERLY -> drawCaringElderly(canvas, s * 1.15f)
            PoliticsAssetId.INTERACT_DOOR_TO_DOOR -> drawDoorToDoor(canvas, s * 1.15f)
            else -> Unit
        }
        canvas.restore()
        val items = when (id) {
            PoliticsAssetId.INTERACT_COURTYARD_MEETING -> listOf("গ্রাম্য উঠান", "মাদুর ও আলোচনা", "সরাসরি কথা")
            PoliticsAssetId.INTERACT_TEA_STALL -> listOf("টং দোকান", "চায়ের কাপ", "মানুষের কষ্ট")
            PoliticsAssetId.INTERACT_FARMERS_WORKERS -> listOf("ফসলের মাঠ", "শ্রমিক কল্যাণ", "সহমর্মিতা")
            PoliticsAssetId.INTERACT_CARING_ELDERLY -> listOf("প্রবীণ মুরুব্বি", "সম্মান ও সেবা", "কুশল বিনিময়")
            else -> listOf("বাড়ির দরজা", "বিনয়ী আচরণ", "লিফলেট প্রদান")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, bounds, items, tf, 0xFFFBBF24.toInt())
        return true
    }

    private fun drawCourtyard(c: Canvas, s: Float) {
        // Mat circle
        p.color = 0xFFD97706.toInt()
        c.drawOval(RectF(-s * 0.78f, s * 0.18f, s * 0.78f, s * 0.64f), p)
        // Seated people arc
        for (i in -1..1) {
            p.color = if (i == 0) Color.WHITE else 0xFFFDE68A.toInt()
            c.drawCircle(i * s * 0.42f, -s * 0.16f, s * 0.16f, p)
            c.drawRoundRect(RectF(i * s * 0.42f - s * 0.16f, s * 0.04f, i * s * 0.42f + s * 0.16f, s * 0.42f), s * 0.08f, s * 0.08f, p)
        }
        // Discussion speech bubble
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(-s * 0.24f, -s * 0.66f, s * 0.24f, -s * 0.36f), s * 0.08f, s * 0.08f, p)
    }

    private fun drawTeaStall(c: Canvas, s: Float, t: Float) {
        val steam = sin(t * 4f) * s * 0.05f
        // Bench
        p.color = 0xFF92400E.toInt()
        c.drawRoundRect(RectF(-s * 0.74f, s * 0.34f, s * 0.74f, s * 0.48f), s * 0.04f, s * 0.04f, p)
        c.drawRect(-s * 0.58f, s * 0.48f, -s * 0.48f, s * 0.72f, p)
        c.drawRect(s * 0.48f, s * 0.48f, s * 0.58f, s * 0.72f, p)
        // Two steaming tea cups
        p.color = Color.WHITE
        c.drawRoundRect(RectF(-s * 0.42f, -s * 0.14f, -s * 0.08f, s * 0.28f), s * 0.05f, s * 0.05f, p)
        c.drawRoundRect(RectF(s * 0.08f, -s * 0.14f, s * 0.42f, s * 0.28f), s * 0.05f, s * 0.05f, p)
        // Tea surface
        p.color = 0xFFB45309.toInt()
        c.drawRect(-s * 0.38f, -s * 0.08f, -s * 0.12f, -s * 0.02f, p)
        c.drawRect(s * 0.12f, -s * 0.08f, s * 0.38f, -s * 0.02f, p)
        // Rising steam wisps
        sp.color = 0xCCFFFFFF.toInt()
        sp.strokeWidth = (s * 0.045f).coerceAtLeast(1.6f)
        c.drawLine(-s * 0.26f, -s * 0.22f, -s * 0.22f + steam, -s * 0.54f, sp)
        c.drawLine(s * 0.26f, -s * 0.22f, s * 0.22f - steam, -s * 0.54f, sp)
    }

    private fun drawFarmersWorkers(c: Canvas, s: Float) {
        // Green crop field horizon
        p.color = 0xFF16A34A.toInt()
        c.drawRoundRect(RectF(-s * 0.76f, s * 0.26f, s * 0.76f, s * 0.68f), s * 0.10f, s * 0.10f, p)
        // Farmer with straw hat (mathal)
        p.color = 0xFFFDE047.toInt()
        path.reset()
        path.moveTo(-s * 0.62f, -s * 0.26f)
        path.lineTo(-s * 0.30f, -s * 0.60f)
        path.lineTo(s * 0.02f, -s * 0.26f)
        path.close()
        c.drawPath(path, p)
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(-s * 0.30f, -s * 0.14f, s * 0.17f, p)
        p.color = Color.WHITE
        c.drawRoundRect(RectF(-s * 0.52f, s * 0.04f, -s * 0.08f, s * 0.44f), s * 0.08f, s * 0.08f, p)
        // Worker / leader side by side
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(s * 0.32f, -s * 0.16f, s * 0.17f, p)
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(s * 0.10f, s * 0.02f, s * 0.54f, s * 0.44f), s * 0.08f, s * 0.08f, p)
    }

    private fun drawCaringElderly(c: Canvas, s: Float) {
        // Warm heart glow above
        p.color = 0xFFEF4444.toInt()
        c.drawCircle(0f, -s * 0.54f, s * 0.12f, p)
        // Elder figure slightly hunched with cane
        p.color = 0xFFCBD5E1.toInt()
        c.drawCircle(-s * 0.30f, -s * 0.16f, s * 0.19f, p)
        p.color = Color.WHITE
        c.drawRoundRect(RectF(-s * 0.52f, s * 0.06f, -s * 0.08f, s * 0.62f), s * 0.09f, s * 0.09f, p)
        // Walking cane
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.06f).coerceAtLeast(2f)
        c.drawLine(-s * 0.60f, s * 0.12f, -s * 0.60f, s * 0.66f, sp)
        // Younger caring person beside
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(s * 0.28f, -s * 0.20f, s * 0.19f, p)
        p.color = 0xFF10B981.toInt()
        c.drawRoundRect(RectF(s * 0.06f, s * 0.02f, s * 0.50f, s * 0.62f), s * 0.09f, s * 0.09f, p)
    }

    private fun drawDoorToDoor(c: Canvas, s: Float) {
        // House roof & doorway
        p.color = 0xFFEF4444.toInt()
        path.reset()
        path.moveTo(-s * 0.72f, -s * 0.12f)
        path.lineTo(-s * 0.16f, -s * 0.66f)
        path.lineTo(s * 0.40f, -s * 0.12f)
        path.close()
        c.drawPath(path, p)
        p.color = 0xFFF8FAFC.toInt()
        c.drawRect(-s * 0.56f, -s * 0.12f, s * 0.24f, s * 0.62f, p)
        p.color = 0xFF92400E.toInt()
        c.drawRect(-s * 0.28f, s * 0.08f, s * 0.02f, s * 0.62f, p)
        // Leaflet in hand
        p.color = 0xFFFDE047.toInt()
        c.drawRoundRect(RectF(s * 0.28f, -s * 0.06f, s * 0.68f, s * 0.42f), s * 0.05f, s * 0.05f, p)
        p.color = 0xFF0F172A.toInt()
        c.drawRect(s * 0.36f, s * 0.06f, s * 0.60f, s * 0.12f, p)
        c.drawRect(s * 0.36f, s * 0.19f, s * 0.56f, s * 0.24f, p)
    }

    private fun drawComplaintNotepad(c: Canvas, s: Float) {
        // Notepad sheet
        p.color = Color.WHITE
        c.drawRoundRect(RectF(-s * 0.54f, -s * 0.64f, s * 0.44f, s * 0.64f), s * 0.08f, s * 0.08f, p)
        // Header bar
        p.color = 0xFF0F766E.toInt()
        c.drawRoundRect(RectF(-s * 0.54f, -s * 0.64f, s * 0.44f, -s * 0.38f), s * 0.08f, s * 0.08f, p)
        // Lines
        p.color = 0xFF64748B.toInt()
        for (i in 0..3) {
            val yy = -s * 0.18f + i * s * 0.20f
            c.drawRect(-s * 0.38f, yy, s * 0.26f, yy + s * 0.06f, p)
        }
        // Pen diagonal
        sp.color = 0xFFFACC15.toInt()
        sp.strokeWidth = (s * 0.11f).coerceAtLeast(3f)
        c.drawLine(s * 0.12f, s * 0.16f, s * 0.64f, -s * 0.44f, sp)
    }
}
