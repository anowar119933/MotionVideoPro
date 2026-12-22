package com.example.graphics.politics.social_development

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
 * Folder 7: social_development/
 * Community development & social welfare icons: Education/School, Healthcare Camp,
 * Roads & Infrastructure, Disaster Relief, and Drug/Terror-Free Society.
 */
object SocialDevelopmentRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val r = RectF()
    private val path = Path()

    fun drawBoxedGlyph(canvas: Canvas, id: PoliticsAssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        val s = radius * 0.92f
        return when (id) {
            PoliticsAssetId.DEV_EDUCATION_SCHOOL -> { drawSchoolBook(canvas, s); true }
            PoliticsAssetId.DEV_HEALTHCARE_CAMP -> { drawHealthcare(canvas, s); true }
            PoliticsAssetId.DEV_ROAD_INFRASTRUCTURE -> { drawRoadBridge(canvas, s); true }
            PoliticsAssetId.DEV_DISASTER_RELIEF -> { drawDisasterRelief(canvas, s, t); true }
            PoliticsAssetId.DEV_DRUG_TERROR_FREE -> { drawNoDrugTerror(canvas, s); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: PoliticsAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            PoliticsAssetId.DEV_EDUCATION_SCHOOL -> "শিক্ষা ও স্কুল উন্নয়ন"
            PoliticsAssetId.DEV_HEALTHCARE_CAMP -> "চিকিৎসা ও ফ্রি স্বাস্থ্যসেবা"
            PoliticsAssetId.DEV_ROAD_INFRASTRUCTURE -> "রাস্তাঘাট ও অবকাঠামো"
            PoliticsAssetId.DEV_DISASTER_RELIEF -> "দুর্যোগে ত্রাণ ও সহায়তা"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFF15803D.toInt(), 0xFF052E16.toInt(), 0xFF4ADE80.toInt(), tf, label)
        val cx = bounds.centerX() - bounds.width() * 0.14f
        val cy = bounds.centerY() + bounds.height() * 0.10f
        val s = bounds.height() * 0.35f
        canvas.save()
        canvas.translate(cx, cy)
        when (id) {
            PoliticsAssetId.DEV_EDUCATION_SCHOOL -> drawSchoolBook(canvas, s * 1.15f)
            PoliticsAssetId.DEV_HEALTHCARE_CAMP -> drawHealthcare(canvas, s * 1.15f)
            PoliticsAssetId.DEV_ROAD_INFRASTRUCTURE -> drawRoadBridge(canvas, s * 1.15f)
            PoliticsAssetId.DEV_DISASTER_RELIEF -> drawDisasterRelief(canvas, s * 1.15f, t)
            else -> Unit
        }
        canvas.restore()
        val items = when (id) {
            PoliticsAssetId.DEV_EDUCATION_SCHOOL -> listOf("নতুন স্কুল ভবন", "বই ও কলম", "শিক্ষিত প্রজন্ম")
            PoliticsAssetId.DEV_HEALTHCARE_CAMP -> listOf("হাসপাতাল", "অ্যাম্বুলেন্স", "মেডিকেল ক্যাম্প")
            PoliticsAssetId.DEV_ROAD_INFRASTRUCTURE -> listOf("পাকা সড়ক", "নতুন ব্রিজ", "সোলার বাতি")
            else -> listOf("ত্রাণ সামগ্রী", "শীতবস্ত্র", "মানুষের পাশে")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, bounds, items, tf, 0xFF4ADE80.toInt())
        return true
    }

    private fun drawSchoolBook(c: Canvas, s: Float) {
        // School roof + building
        p.color = 0xFFFDE047.toInt()
        path.reset()
        path.moveTo(-s * 0.72f, -s * 0.08f)
        path.lineTo(0f, -s * 0.68f)
        path.lineTo(s * 0.72f, -s * 0.08f)
        path.close()
        c.drawPath(path, p)
        p.color = Color.WHITE
        c.drawRoundRect(RectF(-s * 0.58f, -s * 0.08f, s * 0.58f, s * 0.58f), s * 0.05f, s * 0.05f, p)
        p.color = 0xFF2563EB.toInt()
        c.drawRect(-s * 0.16f, s * 0.14f, s * 0.16f, s * 0.58f, p)
        c.drawRect(-s * 0.44f, s * 0.08f, -s * 0.24f, s * 0.28f, p)
        c.drawRect(s * 0.24f, s * 0.08f, s * 0.44f, s * 0.28f, p)
    }

    private fun drawHealthcare(c: Canvas, s: Float) {
        // Clinic box
        p.color = Color.WHITE
        c.drawRoundRect(RectF(-s * 0.66f, -s * 0.48f, s * 0.66f, s * 0.56f), s * 0.14f, s * 0.14f, p)
        // Bold red cross
        p.color = 0xFFEF4444.toInt()
        c.drawRoundRect(RectF(-s * 0.14f, -s * 0.30f, s * 0.14f, s * 0.38f), s * 0.04f, s * 0.04f, p)
        c.drawRoundRect(RectF(-s * 0.34f, -s * 0.10f, s * 0.34f, s * 0.18f), s * 0.04f, s * 0.04f, p)
    }

    private fun drawRoadBridge(c: Canvas, s: Float) {
        // Bridge arch
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.11f).coerceAtLeast(3f)
        c.drawArc(RectF(-s * 0.72f, -s * 0.06f, s * 0.72f, s * 0.78f), 180f, 180f, false, sp)
        // Road deck
        p.color = 0xFF1E293B.toInt()
        c.drawRect(-s * 0.80f, -s * 0.12f, s * 0.80f, s * 0.06f, p)
        // Dashed lane
        p.color = 0xFFFDE047.toInt()
        c.drawRect(-s * 0.60f, -s * 0.05f, -s * 0.24f, s * 0.01f, p)
        c.drawRect(s * 0.24f, -s * 0.05f, s * 0.60f, s * 0.01f, p)
        // Solar street light
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.055f).coerceAtLeast(2f)
        c.drawLine(0f, -s * 0.12f, 0f, -s * 0.68f, sp)
        p.color = 0xFFFEF08A.toInt()
        c.drawCircle(0f, -s * 0.68f, s * 0.12f, p)
    }

    private fun drawDisasterRelief(c: Canvas, s: Float, t: Float) {
        val bob = sin(t * 3f) * s * 0.05f
        c.save()
        c.translate(0f, bob)
        // Relief box
        p.color = 0xFFF59E0B.toInt()
        c.drawRoundRect(RectF(-s * 0.54f, -s * 0.18f, s * 0.54f, s * 0.56f), s * 0.08f, s * 0.08f, p)
        p.color = Color.WHITE
        c.drawRect(-s * 0.12f, -s * 0.18f, s * 0.12f, s * 0.56f, p)
        // Heart emblem above
        p.color = 0xFFEF4444.toInt()
        path.reset()
        path.moveTo(0f, -s * 0.24f)
        path.cubicTo(-s * 0.34f, -s * 0.44f, -s * 0.26f, -s * 0.78f, 0f, -s * 0.54f)
        path.cubicTo(s * 0.26f, -s * 0.78f, s * 0.34f, -s * 0.44f, 0f, -s * 0.24f)
        path.close()
        c.drawPath(path, p)
        c.restore()
    }

    private fun drawNoDrugTerror(c: Canvas, s: Float) {
        // Inner dark pill / hazard icon
        p.color = 0xFF94A3B8.toInt()
        c.save()
        c.rotate(45f)
        c.drawRoundRect(RectF(-s * 0.14f, -s * 0.48f, s * 0.14f, s * 0.48f), s * 0.10f, s * 0.10f, p)
        c.restore()
        // Red prohibition sign
        sp.color = 0xFFEF4444.toInt()
        sp.strokeWidth = (s * 0.14f).coerceAtLeast(3.5f)
        c.drawCircle(0f, 0f, s * 0.72f, sp)
        c.drawLine(-s * 0.50f, -s * 0.50f, s * 0.50f, s * 0.50f, sp)
    }
}
