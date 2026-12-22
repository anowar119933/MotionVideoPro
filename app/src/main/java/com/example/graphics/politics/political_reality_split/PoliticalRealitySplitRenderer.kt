package com.example.graphics.politics.political_reality_split

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.politics.PoliticsAssetId
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import kotlin.math.sin

/**
 * Folder 11: political_reality_split/
 * Split-screen editorial commentary illustrations:
 * 1) Leader on Facebook Live in AC room vs Grassroots worker on street
 * 2) Leader's child abroad vs Worker's child in protest
 * 3) Before election (humble greeting) vs After election (tinted SUV passing by)
 */
object PoliticalRealitySplitRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    fun drawBoxedGlyph(canvas: Canvas, id: PoliticsAssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        val s = radius * 0.90f
        return when (id) {
            PoliticsAssetId.SPLIT_LIVE_VS_STREET,
            PoliticsAssetId.SPLIT_CHILD_ABROAD_VS_STREET,
            PoliticsAssetId.SPLIT_BEFORE_VS_AFTER_ELECTION -> {
                drawSplitMiniIcon(canvas, s, id, t)
                true
            }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: PoliticsAssetId, tf: Typeface, t: Float): Boolean {
        val title = when (id) {
            PoliticsAssetId.SPLIT_LIVE_VS_STREET -> "ফেসবুক লাইভ বনাম রাজপথের কর্মী"
            PoliticsAssetId.SPLIT_CHILD_ABROAD_VS_STREET -> "বিদেশে সন্তান বনাম রাস্তায় কর্মী"
            PoliticsAssetId.SPLIT_BEFORE_VS_AFTER_ELECTION -> "নির্বাচনের আগে বনাম নির্বাচনের পরে"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFF5B21B6.toInt(), 0xFF1E1B4B.toInt(), 0xFFFDE047.toInt(), tf, title)

        val top = bounds.top + bounds.height() * 0.26f
        val bottom = bounds.bottom - 12f
        val leftHalf = RectF(bounds.left + 12f, top, bounds.centerX() - 8f, bottom)
        val rightHalf = RectF(bounds.centerX() + 8f, top, bounds.right - 12f, bottom)

        // Left & right panel backgrounds
        p.color = 0x551E3A8A
        canvas.drawRoundRect(leftHalf, 14f, 14f, p)
        p.color = 0x557F1D1D
        canvas.drawRoundRect(rightHalf, 14f, 14f, p)

        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = 2.5f
        canvas.drawLine(bounds.centerX(), top + 6f, bounds.centerX(), bottom - 6f, sp)

        // Center VS pill
        p.color = 0xFFDC2626.toInt()
        canvas.drawCircle(bounds.centerX(), (top + bottom) * 0.5f, 18f, p)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.color = Color.WHITE
        p.textSize = 13f
        canvas.drawText("VS", bounds.centerX(), (top + bottom) * 0.5f + 5f, p)

        when (id) {
            PoliticsAssetId.SPLIT_LIVE_VS_STREET -> {
                drawLiveLeaderPanel(canvas, leftHalf, tf, t)
                drawStreetWorkerPanel(canvas, rightHalf, tf, t)
            }
            PoliticsAssetId.SPLIT_CHILD_ABROAD_VS_STREET -> {
                drawAbroadChildPanel(canvas, leftHalf, tf, t)
                drawStreetWorkerPanel(canvas, rightHalf, tf, t)
            }
            PoliticsAssetId.SPLIT_BEFORE_VS_AFTER_ELECTION -> {
                drawBeforeElectionPanel(canvas, leftHalf, tf)
                drawAfterElectionPanel(canvas, rightHalf, tf, t)
            }
            else -> Unit
        }
        return true
    }

    private fun drawSplitMiniIcon(c: Canvas, s: Float, id: PoliticsAssetId, t: Float) {
        p.color = 0xFF38BDF8.toInt()
        c.drawRoundRect(RectF(-s * 0.72f, -s * 0.54f, -s * 0.04f, s * 0.54f), s * 0.08f, s * 0.08f, p)
        p.color = 0xFFEF4444.toInt()
        c.drawRoundRect(RectF(s * 0.04f, -s * 0.54f, s * 0.72f, s * 0.54f), s * 0.08f, s * 0.08f, p)
        // LIVE dot for scene 1
        if (id == PoliticsAssetId.SPLIT_LIVE_VS_STREET) {
            val pulse = if (sin(t * 7f) > 0f) 0xFFDC2626.toInt() else Color.WHITE
            p.color = pulse
            c.drawCircle(-s * 0.38f, -s * 0.24f, s * 0.14f, p)
        } else {
            p.color = 0xFFFDE047.toInt()
            c.drawCircle(-s * 0.38f, 0f, s * 0.16f, p)
        }
        p.color = Color.WHITE
        c.drawCircle(s * 0.38f, 0f, s * 0.16f, p)
    }

    private fun drawLiveLeaderPanel(c: Canvas, b: RectF, tf: Typeface, t: Float) {
        val cx = b.centerX()
        val cy = b.centerY() - b.height() * 0.08f
        val s = b.height() * 0.32f
        // Ring light circle
        sp.color = 0xFFFEF08A.toInt()
        sp.strokeWidth = 5f
        c.drawCircle(cx, cy, s * 0.95f, sp)
        // Leader avatar inside
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(cx, cy - s * 0.10f, s * 0.42f, p)
        // Pulsing LIVE badge
        p.color = if (sin(t * 6f) > 0f) 0xFFEF4444.toInt() else 0xFFB91C1C.toInt()
        c.drawRoundRect(RectF(cx - 28f, b.top + 8f, cx + 28f, b.top + 28f), 8f, 8f, p)
        p.color = Color.WHITE
        p.textSize = 11f
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("LIVE", cx, b.top + 22f, p)
        drawBottomCaption(c, b, tf, "এসি রুমে লাইভ")
    }

    private fun drawAbroadChildPanel(c: Canvas, b: RectF, tf: Typeface, t: Float) {
        val cx = b.centerX()
        val cy = b.centerY() - b.height() * 0.08f
        val drift = sin(t * 2f) * 8f
        // Skyline silhouette
        p.color = 0xFF60A5FA.toInt()
        c.drawRect(cx - 42f, cy - 12f, cx - 22f, cy + 32f, p)
        c.drawRect(cx - 18f, cy - 34f, cx + 8f, cy + 32f, p)
        c.drawRect(cx + 12f, cy - 18f, cx + 38f, cy + 32f, p)
        // Tiny airplane icon
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(cx + drift, b.top + 26f, 6f, p)
        drawBottomCaption(c, b, tf, "বিদেশে বিলাসী জীবন")
    }

    private fun drawStreetWorkerPanel(c: Canvas, b: RectF, tf: Typeface, t: Float) {
        val cx = b.centerX()
        val cy = b.centerY() - b.height() * 0.08f
        // Rain/dust diagonal streaks
        sp.color = 0x88E2E8F0.toInt()
        sp.strokeWidth = 2f
        val off = (t * 20f) % 14f
        c.drawLine(cx - 32f, b.top + 12f + off, cx - 40f, b.top + 36f + off, sp)
        c.drawLine(cx + 22f, b.top + 18f + off, cx + 14f, b.top + 42f + off, sp)
        // Worker figure with banner
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(cx, cy - 10f, 16f, p)
        p.color = 0xFF10B981.toInt()
        c.drawRoundRect(RectF(cx - 18f, cy + 8f, cx + 18f, cy + 38f), 8f, 8f, p)
        drawBottomCaption(c, b, tf, "রাজপথে কর্মী")
    }

    private fun drawBeforeElectionPanel(c: Canvas, b: RectF, tf: Typeface) {
        val cx = b.centerX()
        val cy = b.centerY() - b.height() * 0.08f
        // Two hugging/greeting silhouettes
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(cx - 14f, cy - 10f, 13f, p)
        c.drawRoundRect(RectF(cx - 26f, cy + 5f, cx - 2f, cy + 34f), 6f, 6f, p)
        p.color = Color.WHITE
        c.drawCircle(cx + 14f, cy - 10f, 13f, p)
        c.drawRoundRect(RectF(cx + 2f, cy + 5f, cx + 26f, cy + 34f), 6f, 6f, p)
        drawBottomCaption(c, b, tf, "আগে: বিনয় ও আলিঙ্গন")
    }

    private fun drawAfterElectionPanel(c: Canvas, b: RectF, tf: Typeface, t: Float) {
        val cx = b.centerX() + sin(t * 2f) * 5f
        val cy = b.centerY() - b.height() * 0.06f
        // Tinted black SUV silhouette
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(cx - 42f, cy - 8f, cx + 42f, cy + 24f), 8f, 8f, p)
        c.drawRoundRect(RectF(cx - 28f, cy - 26f, cx + 24f, cy - 6f), 6f, 6f, p)
        p.color = 0xFF64748B.toInt()
        c.drawCircle(cx - 24f, cy + 24f, 9f, p)
        c.drawCircle(cx + 24f, cy + 24f, 9f, p)
        drawBottomCaption(c, b, tf, "পরে: কালো গ্লাসের গাড়ি")
    }

    private fun drawBottomCaption(c: Canvas, b: RectF, tf: Typeface, text: String) {
        p.typeface = tf
        p.textAlign = Paint.Align.CENTER
        p.color = Color.WHITE
        p.textSize = (b.height() * 0.14f).coerceIn(11f, 15f)
        c.drawText(text, b.centerX(), b.bottom - 10f, p)
    }
}
