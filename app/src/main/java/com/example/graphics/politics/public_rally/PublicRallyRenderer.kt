package com.example.graphics.politics.public_rally

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.politics.PoliticsAssetId
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import kotlin.math.abs
import kotlin.math.sin

/**
 * Folder 5: public_rally/
 * Rally stage & podium, crowd/audience, peaceful procession, megaphone campaign,
 * and transparent ballot box voting scenes.
 */
object PublicRallyRenderer {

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
            PoliticsAssetId.RALLY_STAGE_PODIUM -> { drawPodiumGlyph(canvas, s); true }
            PoliticsAssetId.RALLY_CROWD_AUDIENCE -> { drawCrowdGlyph(canvas, s, t); true }
            PoliticsAssetId.RALLY_PEACEFUL_PROCESSION -> { drawProcessionGlyph(canvas, s, t); true }
            PoliticsAssetId.RALLY_MEGAPHONE_CAMPAIGN -> { drawMegaphoneGlyph(canvas, s, t); true }
            PoliticsAssetId.RALLY_BALLOT_BOX_VOTE -> { drawBallotBoxGlyph(canvas, s, t); true }
            else -> false
        }
    }

    fun drawHeroScene(canvas: Canvas, bounds: RectF, id: PoliticsAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            PoliticsAssetId.RALLY_STAGE_PODIUM -> "জনসভার মঞ্চ ও ভাষণ"
            PoliticsAssetId.RALLY_CROWD_AUDIENCE -> "বিশাল জনসমুদ্র ও সমর্থন"
            PoliticsAssetId.RALLY_PEACEFUL_PROCESSION -> "শান্তিপূর্ণ মিছিল ও র‍্যালি"
            PoliticsAssetId.RALLY_BALLOT_BOX_VOTE -> "স্বচ্ছ ব্যালট বক্স ও ভোটাধিকার"
            else -> return false
        }
        PoliticsCharactersRenderer.drawCardBackdrop(canvas, bounds, 0xFF1D4ED8.toInt(), 0xFF172554.toInt(), 0xFF38BDF8.toInt(), tf, label)
        val cx = bounds.centerX() - bounds.width() * 0.14f
        val cy = bounds.centerY() + bounds.height() * 0.12f
        val s = bounds.height() * 0.35f
        when (id) {
            PoliticsAssetId.RALLY_STAGE_PODIUM -> drawPodiumHero(canvas, cx, cy, s, t)
            PoliticsAssetId.RALLY_CROWD_AUDIENCE -> drawCrowdGlyph(canvas, s * 1.15f, t, cx, cy)
            PoliticsAssetId.RALLY_PEACEFUL_PROCESSION -> drawProcessionGlyph(canvas, s * 1.1f, t, cx, cy)
            PoliticsAssetId.RALLY_BALLOT_BOX_VOTE -> drawBallotBoxGlyph(canvas, s * 1.1f, t, cx, cy)
            else -> Unit
        }
        val items = when (id) {
            PoliticsAssetId.RALLY_STAGE_PODIUM -> listOf("ডায়াস ও মাইক", "জনতার মঞ্চ", "বক্তব্য")
            PoliticsAssetId.RALLY_CROWD_AUDIENCE -> listOf("হাজারো মানুষ", "করতালি", "জনসমর্থন")
            PoliticsAssetId.RALLY_PEACEFUL_PROCESSION -> listOf("জাতীয় পতাকা", "ব্যানার ও ফেস্টুন", "শান্তিপূর্ণ")
            else -> listOf("ব্যালট পেপার", "স্বচ্ছ বক্স", "অমোচনীয় কালি")
        }
        PoliticsCharactersRenderer.drawTraitPills(canvas, bounds, items, tf, 0xFF38BDF8.toInt())
        return true
    }

    private fun drawPodiumHero(c: Canvas, cx: Float, cy: Float, s: Float, t: Float) {
        c.save()
        c.translate(cx, cy)
        // Banner backdrop
        p.color = 0xFF006A4E.toInt()
        c.drawRoundRect(RectF(-s * 1.05f, -s * 0.72f, s * 1.05f, -s * 0.18f), s * 0.08f, s * 0.08f, p)
        // Speaker raising hand
        p.color = 0xFFE5B58B.toInt()
        c.drawCircle(0f, -s * 0.42f, s * 0.22f, p)
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.13f).coerceAtLeast(3f)
        c.drawLine(s * 0.18f, -s * 0.08f, s * 0.48f, -s * 0.56f + sin(t * 4f) * s * 0.08f, sp)
        // Podium
        p.color = 0xFF92400E.toInt()
        c.drawRoundRect(RectF(-s * 0.44f, -s * 0.08f, s * 0.44f, s * 0.76f), s * 0.06f, s * 0.06f, p)
        p.color = 0xFFFDE047.toInt()
        c.drawRect(-s * 0.48f, -s * 0.14f, s * 0.48f, -s * 0.02f, p)
        // Twin mics
        sp.color = 0xFF0F172A.toInt()
        sp.strokeWidth = (s * 0.05f).coerceAtLeast(2f)
        c.drawLine(-s * 0.16f, -s * 0.14f, -s * 0.08f, -s * 0.34f, sp)
        c.drawLine(s * 0.16f, -s * 0.14f, s * 0.08f, -s * 0.34f, sp)
        c.restore()
    }

    private fun drawPodiumGlyph(c: Canvas, s: Float) {
        p.color = 0xFFFDE047.toInt()
        c.drawRoundRect(RectF(-s * 0.50f, -s * 0.16f, s * 0.50f, -s * 0.02f), s * 0.04f, s * 0.04f, p)
        p.color = 0xFFB45309.toInt()
        c.drawRoundRect(RectF(-s * 0.38f, -s * 0.04f, s * 0.38f, s * 0.72f), s * 0.05f, s * 0.05f, p)
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.06f).coerceAtLeast(2f)
        c.drawLine(-s * 0.16f, -s * 0.16f, -s * 0.08f, -s * 0.46f, sp)
        c.drawLine(s * 0.16f, -s * 0.16f, s * 0.08f, -s * 0.46f, sp)
        p.color = 0xFF38BDF8.toInt()
        c.drawCircle(-s * 0.08f, -s * 0.50f, s * 0.09f, p)
        c.drawCircle(s * 0.08f, -s * 0.50f, s * 0.09f, p)
    }

    private fun drawCrowdGlyph(c: Canvas, s: Float, t: Float, cx: Float = 0f, cy: Float = 0f) {
        c.save()
        c.translate(cx, cy)
        val xs = listOf(-0.62f, -0.32f, 0f, 0.32f, 0.62f)
        for ((i, xf) in xs.withIndex()) {
            val bob = abs(sin(t * 4.5f + i)) * s * 0.08f
            p.color = when (i % 3) {
                0 -> 0xFFFDE047.toInt()
                1 -> 0xFF38BDF8.toInt()
                else -> Color.WHITE
            }
            c.drawCircle(xf * s, -s * 0.16f - bob, s * 0.16f, p)
            c.drawRoundRect(RectF(xf * s - s * 0.17f, s * 0.02f - bob, xf * s + s * 0.17f, s * 0.62f), s * 0.08f, s * 0.08f, p)
        }
        c.restore()
    }

    private fun drawProcessionGlyph(c: Canvas, s: Float, t: Float, cx: Float = 0f, cy: Float = 0f) {
        val wave = sin(t * 4f) * 6f
        c.save()
        c.translate(cx, cy)
        // Banner on poles
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.06f).coerceAtLeast(2f)
        c.drawLine(-s * 0.52f, s * 0.42f, -s * 0.52f, -s * 0.62f, sp)
        c.drawLine(s * 0.52f, s * 0.42f, s * 0.52f, -s * 0.62f, sp)
        p.color = 0xFF006A4E.toInt()
        c.drawRoundRect(RectF(-s * 0.52f, -s * 0.60f + wave * 0.5f, s * 0.52f, -s * 0.22f + wave * 0.5f), s * 0.05f, s * 0.05f, p)
        p.color = 0xFFF42A41.toInt()
        c.drawCircle(0f, -s * 0.41f + wave * 0.5f, s * 0.12f, p)
        // Marching row below
        p.color = Color.WHITE
        for (i in -1..1) {
            c.drawCircle(i * s * 0.40f, s * 0.14f, s * 0.14f, p)
            c.drawRoundRect(RectF(i * s * 0.40f - s * 0.14f, s * 0.30f, i * s * 0.40f + s * 0.14f, s * 0.68f), s * 0.06f, s * 0.06f, p)
        }
        c.restore()
    }

    private fun drawMegaphoneGlyph(c: Canvas, s: Float, t: Float) {
        val pulse = abs(sin(t * 5f)) * s * 0.14f
        c.save()
        // Cone
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.52f, -s * 0.12f)
        path.lineTo(s * 0.32f, -s * 0.52f)
        path.lineTo(s * 0.32f, s * 0.38f)
        path.lineTo(-s * 0.52f, s * 0.08f)
        path.close()
        c.drawPath(path, p)
        // Rim & handle
        p.color = 0xFFEF4444.toInt()
        c.drawRoundRect(RectF(-s * 0.38f, s * 0.10f, -s * 0.18f, s * 0.58f), s * 0.06f, s * 0.06f, p)
        // Sound waves
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = (s * 0.06f).coerceAtLeast(2f)
        c.drawArc(RectF(s * 0.32f, -s * 0.28f - pulse * 0.4f, s * 0.56f + pulse, s * 0.18f + pulse * 0.4f), -50f, 100f, false, sp)
        c.restore()
    }

    private fun drawBallotBoxGlyph(c: Canvas, s: Float, t: Float, cx: Float = 0f, cy: Float = 0f) {
        val drop = (t * 0.8f % 1f) * s * 0.22f
        c.save()
        c.translate(cx, cy)
        // Transparent ballot box
        p.color = 0x44FFFFFF
        r.set(-s * 0.58f, -s * 0.04f, s * 0.58f, s * 0.68f)
        c.drawRoundRect(r, s * 0.08f, s * 0.08f, p)
        sp.color = Color.WHITE
        sp.strokeWidth = (s * 0.06f).coerceAtLeast(2f)
        c.drawRoundRect(r, s * 0.08f, s * 0.08f, sp)
        // Slot
        p.color = 0xFF0F172A.toInt()
        c.drawRect(-s * 0.28f, -s * 0.04f, s * 0.28f, s * 0.05f, p)
        // Sliding ballot paper
        p.color = Color.WHITE
        c.drawRoundRect(RectF(-s * 0.22f, -s * 0.66f + drop, s * 0.22f, -s * 0.20f + drop), s * 0.04f, s * 0.04f, p)
        p.color = 0xFF22C55E.toInt()
        c.drawCircle(0f, -s * 0.42f + drop, s * 0.08f, p)
        // Inked mark inside box
        p.color = 0xFF38BDF8.toInt()
        c.drawRect(-s * 0.34f, s * 0.34f, s * 0.04f, s * 0.56f, p)
        c.restore()
    }
}
