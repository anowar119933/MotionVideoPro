package com.example.graphics.politics.july_revolution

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
 * Folder 8: july_revolution/
 * Dignified editorial vector tribute icons for the July 2024 student-public movement:
 * red cloth headband, raised fist, outstretched arms heroic silhouette, graffiti wall,
 * and Shaheed Minar candle memorial.
 */
object JulyRevolutionRenderer {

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
            PoliticsAssetId.JULY_RED_CLOTH_PROTEST -> { drawRedHeadbandFlag(canvas, s, t); true }
            PoliticsAssetId.JULY_RAISED_FIST -> { drawRaisedFist(canvas, s, t); true }
            PoliticsAssetId.JULY_ABU_SAYEED_TRIBUTE -> { drawOutstretchedSilhouette(canvas, s, t); true }
            PoliticsAssetId.JULY_GRAFFITI_WALL -> { drawGraffitiWall(canvas, s); true }
            PoliticsAssetId.JULY_MEMORIAL_CANDLES -> { drawShaheedMinarCandles(canvas, s, t); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: PoliticsAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            PoliticsAssetId.JULY_RED_CLOTH_PROTEST -> "জুলাই গণঅভ্যুত্থান ও ছাত্র-জনতা"
            PoliticsAssetId.JULY_RAISED_FIST -> "বৈষম্যবিরোধী প্রতিবাদী কণ্ঠ"
            PoliticsAssetId.JULY_ABU_SAYEED_TRIBUTE -> "বীরত্ব ও আত্মত্যাগের প্রতীক"
            PoliticsAssetId.JULY_GRAFFITI_WALL -> "দেয়াল লিখন ও ৩৬ জুলাই"
            PoliticsAssetId.JULY_MEMORIAL_CANDLES -> "শহীদ মিনার ও শ্রদ্ধাঞ্জলি"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFF991B1B.toInt(), 0xFF064E3B.toInt(), 0xFFFEF08A.toInt(), tf, label)
        val cx = bounds.centerX() - bounds.width() * 0.14f
        val cy = bounds.centerY() + bounds.height() * 0.10f
        val s = bounds.height() * 0.35f
        canvas.save()
        canvas.translate(cx, cy)
        when (id) {
            PoliticsAssetId.JULY_RED_CLOTH_PROTEST -> drawRedHeadbandFlag(canvas, s * 1.15f, t)
            PoliticsAssetId.JULY_RAISED_FIST -> drawRaisedFist(canvas, s * 1.15f, t)
            PoliticsAssetId.JULY_ABU_SAYEED_TRIBUTE -> drawOutstretchedSilhouette(canvas, s * 1.15f, t)
            PoliticsAssetId.JULY_GRAFFITI_WALL -> drawGraffitiWallHero(canvas, s * 1.15f, tf)
            PoliticsAssetId.JULY_MEMORIAL_CANDLES -> drawShaheedMinarCandles(canvas, s * 1.15f, t)
            else -> Unit
        }
        canvas.restore()
        val items = when (id) {
            PoliticsAssetId.JULY_RED_CLOTH_PROTEST -> listOf("লাল কাপড়", "জাতীয় পতাকা", "ছাত্র-জনতা")
            PoliticsAssetId.JULY_RAISED_FIST -> listOf("মুষ্টিবদ্ধ হাত", "বৈষম্যবিরোধী", "ন্যায়ের দাবি")
            PoliticsAssetId.JULY_ABU_SAYEED_TRIBUTE -> listOf("অসীম সাহস", "বুক পেতে দাঁড়ানো", "চিরস্মরণীয়")
            PoliticsAssetId.JULY_GRAFFITI_WALL -> listOf("স্বাধীনতা", "৩৬ জুলাই", "দেয়াল শিল্প")
            else -> listOf("মোমবাতি", "পুষ্পার্ঘ্য", "বিনম্র শ্রদ্ধা")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, bounds, items, tf, 0xFFFEF08A.toInt())
        return true
    }

    private fun drawRedHeadbandFlag(c: Canvas, s: Float, t: Float) {
        val wave = sin(t * 4f) * 5f
        // Student head silhouette with red cloth band
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(-s * 0.20f, -s * 0.14f, s * 0.26f, p)
        p.color = 0xFFDC2626.toInt()
        c.drawRoundRect(RectF(-s * 0.46f, -s * 0.28f, s * 0.06f, -s * 0.16f), s * 0.04f, s * 0.04f, p)
        // Fluttering ribbon tails
        sp.color = 0xFFDC2626.toInt()
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.4f)
        c.drawLine(-s * 0.46f, -s * 0.22f, -s * 0.72f, -s * 0.08f + wave * 0.4f, sp)
        // Bangladesh flag on right
        c.save()
        c.translate(s * 0.28f, -s * 0.10f)
        c.rotate(wave)
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.055f).coerceAtLeast(2f)
        c.drawLine(0f, s * 0.70f, 0f, -s * 0.60f, sp)
        p.color = 0xFF006A4E.toInt()
        c.drawRect(0f, -s * 0.56f, s * 0.52f, -s * 0.20f, p)
        p.color = 0xFFF42A41.toInt()
        c.drawCircle(s * 0.24f, -s * 0.38f, s * 0.10f, p)
        c.restore()
    }

    private fun drawRaisedFist(c: Canvas, s: Float, t: Float) {
        val push = sin(t * 4.5f) * s * 0.06f
        c.save()
        c.translate(0f, push)
        // Red halo
        p.color = 0x44EF4444
        c.drawCircle(0f, -s * 0.18f, s * 0.66f, p)
        // Forearm
        p.color = 0xFFFDE68A.toInt()
        c.drawRoundRect(RectF(-s * 0.18f, s * 0.06f, s * 0.18f, s * 0.72f), s * 0.06f, s * 0.06f, p)
        // Clenched fist
        c.drawRoundRect(RectF(-s * 0.32f, -s * 0.48f, s * 0.32f, s * 0.14f), s * 0.14f, s * 0.14f, p)
        // Knuckle dividers
        sp.color = 0xFF78350F.toInt()
        sp.strokeWidth = (s * 0.045f).coerceAtLeast(1.6f)
        c.drawLine(-s * 0.16f, -s * 0.44f, -s * 0.16f, -s * 0.14f, sp)
        c.drawLine(0f, -s * 0.44f, 0f, -s * 0.14f, sp)
        c.drawLine(s * 0.16f, -s * 0.44f, s * 0.16f, -s * 0.14f, sp)
        // Red wristband
        p.color = 0xFFDC2626.toInt()
        c.drawRect(-s * 0.22f, s * 0.28f, s * 0.22f, s * 0.44f, p)
        c.restore()
    }

    private fun drawOutstretchedSilhouette(c: Canvas, s: Float, t: Float) {
        val glow = 0.85f + sin(t * 2.5f) * 0.15f
        // Glowing golden-red sun circle behind
        p.color = Color.argb((180 * glow).toInt(), 244, 42, 65)
        c.drawCircle(0f, -s * 0.16f, s * 0.68f, p)
        // Heroic dignified dark silhouette with outstretched arms
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(0f, -s * 0.46f, s * 0.16f, p)
        c.drawRoundRect(RectF(-s * 0.16f, -s * 0.28f, s * 0.16f, s * 0.24f), s * 0.07f, s * 0.07f, p)
        sp.color = 0xFF0F172A.toInt()
        sp.strokeWidth = (s * 0.11f).coerceAtLeast(3f)
        c.drawLine(-s * 0.72f, -s * 0.18f, s * 0.72f, -s * 0.18f, sp)
        c.drawLine(-s * 0.10f, s * 0.24f, -s * 0.22f, s * 0.72f, sp)
        c.drawLine(s * 0.10f, s * 0.24f, s * 0.22f, s * 0.72f, sp)
    }

    private fun drawGraffitiWall(c: Canvas, s: Float) {
        p.color = 0xFFE2E8F0.toInt()
        c.drawRoundRect(RectF(-s * 0.72f, -s * 0.56f, s * 0.72f, s * 0.56f), s * 0.08f, s * 0.08f, p)
        // Vibrant spray accent stripes
        p.color = 0xFF006A4E.toInt()
        c.drawRect(-s * 0.60f, -s * 0.36f, s * 0.16f, -s * 0.12f, p)
        p.color = 0xFFDC2626.toInt()
        c.drawCircle(s * 0.36f, -s * 0.16f, s * 0.18f, p)
        p.color = 0xFF1E293B.toInt()
        c.drawRect(-s * 0.56f, s * 0.08f, s * 0.54f, s * 0.24f, p)
    }

    private fun drawGraffitiWallHero(c: Canvas, s: Float, tf: Typeface) {
        p.color = 0xFFF1F5F9.toInt()
        c.drawRoundRect(RectF(-s * 0.92f, -s * 0.58f, s * 0.92f, s * 0.58f), s * 0.10f, s * 0.10f, p)
        p.color = 0xFFDC2626.toInt()
        c.drawCircle(s * 0.54f, -s * 0.24f, s * 0.20f, p)
        p.typeface = tf
        p.isFakeBoldText = true
        p.textAlign = Paint.Align.CENTER
        p.color = 0xFF006A4E.toInt()
        p.textSize = s * 0.34f
        c.drawText("৩৬ জুলাই", -s * 0.08f, -s * 0.02f, p)
        p.color = 0xFF0F172A.toInt()
        p.textSize = s * 0.26f
        c.drawText("স্বাধীনতা", -s * 0.04f, s * 0.36f, p)
        p.isFakeBoldText = false
    }

    private fun drawShaheedMinarCandles(c: Canvas, s: Float, t: Float) {
        val flick = sin(t * 7f) * s * 0.04f
        // Base plinth
        p.color = 0xFFCBD5E1.toInt()
        c.drawRect(-s * 0.72f, s * 0.44f, s * 0.72f, s * 0.58f, p)
        // Red sun behind pillars
        p.color = 0xFFDC2626.toInt()
        c.drawCircle(0f, -s * 0.08f, s * 0.34f, p)
        // Iconic 5 white pillars
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.08f).coerceAtLeast(2.4f)
        c.drawLine(-s * 0.48f, s * 0.44f, -s * 0.48f, -s * 0.10f, sp)
        c.drawLine(-s * 0.24f, s * 0.44f, -s * 0.24f, -s * 0.28f, sp)
        c.drawLine(0f, s * 0.44f, 0f, -s * 0.44f, sp)
        c.drawLine(s * 0.24f, s * 0.44f, s * 0.24f, -s * 0.28f, sp)
        c.drawLine(s * 0.48f, s * 0.44f, s * 0.48f, -s * 0.10f, sp)
        // Glowing tribute candles on plinth
        for (x in listOf(-0.34f, 0f, 0.34f)) {
            p.color = 0xFFFDE047.toInt()
            c.drawCircle(x * s, s * 0.32f + flick * 0.4f, s * 0.08f, p)
        }
    }
}
