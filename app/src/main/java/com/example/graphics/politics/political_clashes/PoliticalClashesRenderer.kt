package com.example.graphics.politics.political_clashes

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
 * Folder 9: political_clashes/
 * Non-graphic, symbolic cautionary vector illustrations for road blockades,
 * vandalism/arson alerts, clashes, and water cannon/teargas scenes.
 */
object PoliticalClashesRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()

    fun drawBoxedGlyph(canvas: Canvas, id: PoliticsAssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        val s = radius * 0.90f
        return when (id) {
            PoliticsAssetId.CLASH_ROAD_BLOCKADE -> { drawRoadBlockade(canvas, s, t); true }
            PoliticsAssetId.CLASH_VEHICLE_ARSON -> { drawVehicleHazard(canvas, s, t); true }
            PoliticsAssetId.CLASH_TWO_PARTY -> { drawTwoPartyClash(canvas, s, t); true }
            PoliticsAssetId.CLASH_POLICE_VS_PUBLIC -> { drawPoliceVsPublic(canvas, s, t); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: PoliticsAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            PoliticsAssetId.CLASH_ROAD_BLOCKADE -> "অবরোধ ও রাস্তা বন্ধ (সতর্কতামূলক)"
            PoliticsAssetId.CLASH_VEHICLE_ARSON -> "যানবাহনে ভাঙচুর ও অগ্নিসংযোগ"
            PoliticsAssetId.CLASH_TWO_PARTY -> "রাজনৈতিক সংঘর্ষ ও উত্তেজনা"
            PoliticsAssetId.CLASH_POLICE_VS_PUBLIC -> "পুলিশ ও জনগণের সংঘর্ষ"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFFC2410C.toInt(), 0xFF431407.toInt(), 0xFFFB923C.toInt(), tf, label)
        val cx = bounds.centerX() - bounds.width() * 0.14f
        val cy = bounds.centerY() + bounds.height() * 0.10f
        val s = bounds.height() * 0.35f
        canvas.save()
        canvas.translate(cx, cy)
        when (id) {
            PoliticsAssetId.CLASH_ROAD_BLOCKADE -> drawRoadBlockade(canvas, s * 1.15f, t)
            PoliticsAssetId.CLASH_VEHICLE_ARSON -> drawVehicleHazard(canvas, s * 1.15f, t)
            PoliticsAssetId.CLASH_TWO_PARTY -> drawTwoPartyClash(canvas, s * 1.15f, t)
            PoliticsAssetId.CLASH_POLICE_VS_PUBLIC -> drawPoliceVsPublic(canvas, s * 1.15f, t)
            else -> Unit
        }
        canvas.restore()
        val items = when (id) {
            PoliticsAssetId.CLASH_ROAD_BLOCKADE -> listOf("টায়ার ও ধোঁয়া", "সড়ক অবরোধ", "জনদুর্ভোগ")
            PoliticsAssetId.CLASH_VEHICLE_ARSON -> listOf("ভাঙা কাঁচ", "অগ্নি সতর্কতা", "ক্ষয়ক্ষতি")
            PoliticsAssetId.CLASH_TWO_PARTY -> listOf("ধাওয়া-পাল্টা", "উত্তেজনা", "শান্তি কাম্য")
            else -> listOf("ঢাল ও হেলমেট", "টিয়ারশেল ধোঁয়া", "জলকামান")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, bounds, items, tf, 0xFFFB923C.toInt())
        return true
    }

    private fun drawRoadBlockade(c: Canvas, s: Float, t: Float) {
        val flick = sin(t * 8f) * s * 0.06f
        // Tree log barrier
        p.color = 0xFF78350F.toInt()
        c.drawRoundRect(RectF(-s * 0.78f, s * 0.18f, s * 0.78f, s * 0.44f), s * 0.08f, s * 0.08f, p)
        // Tire
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(0f, s * 0.14f, s * 0.28f, p)
        p.color = 0xFF475569.toInt()
        c.drawCircle(0f, s * 0.14f, s * 0.12f, p)
        // Stylized flame
        p.color = 0xFFF97316.toInt()
        path.reset()
        path.moveTo(0f, -s * 0.68f + flick)
        path.quadTo(s * 0.36f, -s * 0.20f, 0f, s * 0.02f)
        path.quadTo(-s * 0.36f, -s * 0.20f, 0f, -s * 0.68f + flick)
        path.close()
        c.drawPath(path, p)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(0f, -s * 0.18f + flick * 0.5f, s * 0.12f, p)
    }

    private fun drawVehicleHazard(c: Canvas, s: Float, t: Float) {
        val flick = sin(t * 7f) * s * 0.05f
        // Bus body
        p.color = 0xFF334155.toInt()
        c.drawRoundRect(RectF(-s * 0.76f, -s * 0.12f, s * 0.76f, s * 0.44f), s * 0.08f, s * 0.08f, p)
        // Windows (cracked look)
        p.color = 0xFF94A3B8.toInt()
        c.drawRect(-s * 0.60f, 0f, -s * 0.18f, s * 0.20f, p)
        c.drawRect(-s * 0.08f, 0f, s * 0.34f, s * 0.20f, p)
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.03f).coerceAtLeast(1.2f)
        c.drawLine(-s * 0.50f, 0f, -s * 0.30f, s * 0.20f, sp)
        // Wheels
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(-s * 0.42f, s * 0.46f, s * 0.14f, p)
        c.drawCircle(s * 0.42f, s * 0.46f, s * 0.14f, p)
        // Symbolic warning flame above roof
        p.color = 0xFFEF4444.toInt()
        path.reset()
        path.moveTo(-s * 0.16f, -s * 0.68f + flick)
        path.quadTo(s * 0.18f, -s * 0.32f, -s * 0.16f, -s * 0.12f)
        path.quadTo(-s * 0.50f, -s * 0.32f, -s * 0.16f, -s * 0.68f + flick)
        path.close()
        c.drawPath(path, p)
        // Smoke cloud
        p.color = 0x88CBD5E1.toInt()
        c.drawCircle(s * 0.28f, -s * 0.44f - flick * 0.4f, s * 0.20f, p)
    }

    private fun drawTwoPartyClash(c: Canvas, s: Float, t: Float) {
        val j = sin(t * 6f) * s * 0.04f
        // Left opposing silhouette
        p.color = 0xFF38BDF8.toInt()
        c.drawCircle(-s * 0.46f + j, -s * 0.22f, s * 0.17f, p)
        c.drawRoundRect(RectF(-s * 0.64f + j, -s * 0.02f, -s * 0.28f + j, s * 0.58f), s * 0.08f, s * 0.08f, p)
        // Right opposing silhouette
        p.color = 0xFFFB923C.toInt()
        c.drawCircle(s * 0.46f - j, -s * 0.22f, s * 0.17f, p)
        c.drawRoundRect(RectF(s * 0.28f - j, -s * 0.02f, s * 0.64f - j, s * 0.58f), s * 0.08f, s * 0.08f, p)
        // Center tension spark burst
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.4f)
        c.drawLine(-s * 0.18f, -s * 0.18f, s * 0.18f, s * 0.18f, sp)
        c.drawLine(s * 0.18f, -s * 0.18f, -s * 0.18f, s * 0.18f, sp)
    }

    private fun drawPoliceVsPublic(c: Canvas, s: Float, t: Float) {
        val spray = sin(t * 6f) * s * 0.04f
        // Shield silhouette on left
        p.color = 0xFF1E3A8A.toInt()
        c.drawRoundRect(RectF(-s * 0.70f, -s * 0.28f, -s * 0.26f, s * 0.46f), s * 0.10f, s * 0.10f, p)
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.05f).coerceAtLeast(1.8f)
        c.drawRoundRect(RectF(-s * 0.70f, -s * 0.28f, -s * 0.26f, s * 0.46f), s * 0.10f, s * 0.10f, sp)
        // Water cannon arc
        sp.color = 0xFF7DD3FC.toInt()
        sp.strokeWidth = (s * 0.09f).coerceAtLeast(2.5f)
        c.drawLine(-s * 0.24f, 0f, s * 0.24f, -s * 0.12f + spray, sp)
        // Smoke / mist puffs on right
        p.color = 0xAAE2E8F0.toInt()
        c.drawCircle(s * 0.36f, -s * 0.18f + spray, s * 0.22f, p)
        c.drawCircle(s * 0.52f, s * 0.08f, s * 0.24f, p)
        c.drawCircle(s * 0.24f, s * 0.22f, s * 0.18f, p)
    }
}
