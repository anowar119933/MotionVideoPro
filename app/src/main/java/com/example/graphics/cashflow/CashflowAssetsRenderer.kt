package com.example.graphics.cashflow

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import kotlin.math.cos
import kotlin.math.sin

/**
 * Vector glyph & hero-card renderer for all 45 CASHFLOW (ক্যাশফ্লো) assets:
 * Business/Income, AI Tools, Marketing/SEO, and Creator Monetization.
 */
object CashflowAssetsRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()

    fun drawBoxedGlyph(canvas: Canvas, id: CashflowAssetId, radius: Float, t: Float, glowHex: Int): Boolean {
        val s = radius * 0.90f
        when (id) {
            CashflowAssetId.CF_BRAND_BADGE -> drawCashflowCrest(canvas, s, t)
            CashflowAssetId.CF_LOW_BUDGET_STARTUP,
            CashflowAssetId.CF_MICRO_SAAS -> drawRocketArrow(canvas, s, 0xFFFDE047.toInt(), 0xFF10B981.toInt(), t)
            CashflowAssetId.CF_ROI_CALCULATOR -> drawCalculatorIcon(canvas, s)
            CashflowAssetId.CF_PROFIT_MARGIN,
            CashflowAssetId.CF_BREAK_EVEN,
            CashflowAssetId.CF_UNIT_ECONOMICS -> drawRisingBars(canvas, s, 0xFF34D399.toInt(), 0xFFFDE047.toInt())
            CashflowAssetId.CF_PASSIVE_INCOME,
            CashflowAssetId.CF_SUBSCRIPTION_MRR,
            CashflowAssetId.CF_FREELANCE_GIG -> drawDollarCoin(canvas, s, t)
            CashflowAssetId.CF_WHOLESALE_RETAIL,
            CashflowAssetId.CF_DROPSHIPPING -> drawParcelBox(canvas, s)
            CashflowAssetId.CF_PRINT_ON_DEMAND -> drawBadgeText(canvas, s, "POD", 0xFFFDE047.toInt())

            // AI Tools
            CashflowAssetId.AI_CHATGPT -> drawNeuralSwirl(canvas, s, t, 0xFF34D399.toInt())
            CashflowAssetId.AI_CLAUDE -> drawBadgeText(canvas, s, "C*", 0xFFFDBA74.toInt())
            CashflowAssetId.AI_GEMINI -> drawFourPointStar(canvas, s, t, 0xFF67E8F9.toInt())
            CashflowAssetId.AI_MIDJOURNEY -> drawBadgeText(canvas, s, "MJ", 0xFFFFFFFF.toInt())
            CashflowAssetId.AI_VIDEO_RUNWAY_SORA -> drawPlayFrame(canvas, s, 0xFF22D3EE.toInt())
            CashflowAssetId.AI_ELEVENLABS_VOICE -> drawWaveform(canvas, s, t, 0xFFFDE047.toInt())
            CashflowAssetId.AI_N8N_AUTOMATION -> drawWorkflowNodes(canvas, s, 0xFF22D3EE.toInt(), t)
            CashflowAssetId.AI_CURSOR_CODE -> drawBadgeText(canvas, s, "</>", 0xFF67E8F9.toInt())
            CashflowAssetId.AI_PERPLEXITY -> drawMagnifier(canvas, s, 0xFF67E8F9.toInt())
            CashflowAssetId.AI_SUNO_MUSIC -> drawWaveform(canvas, s, t, 0xFFF472B6.toInt())
            CashflowAssetId.AI_CANVA_AI -> drawBadgeText(canvas, s, "Ca", 0xFF67E8F9.toInt())
            CashflowAssetId.AI_CAPCUT_AI -> drawPlayFrame(canvas, s, 0xFFFFFFFF.toInt())

            // Marketing & SEO
            CashflowAssetId.SEO_GOOGLE_RANK_ONE -> drawRankOneBadge(canvas, s)
            CashflowAssetId.SEO_KEYWORD_RESEARCH -> drawMagnifier(canvas, s, 0xFF34D399.toInt())
            CashflowAssetId.SEO_ON_PAGE -> drawBadgeText(canvas, s, "SEO", 0xFF34D399.toInt())
            CashflowAssetId.SEO_BACKLINK_GRAPH -> drawWorkflowNodes(canvas, s, 0xFF38BDF8.toInt(), t)
            CashflowAssetId.SEO_LOCAL_GMB -> drawPinDot(canvas, s, 0xFF34D399.toInt())
            CashflowAssetId.SEO_CTR_BOOST -> drawRocketArrow(canvas, s, 0xFF34D399.toInt(), 0xFF38BDF8.toInt(), t)
            CashflowAssetId.MKT_META_ADS -> drawBadgeText(canvas, s, "∞", 0xFF60A5FA.toInt())
            CashflowAssetId.MKT_GOOGLE_ADS -> drawBadgeText(canvas, s, "Ad", 0xFFFDE047.toInt())
            CashflowAssetId.MKT_TIKTOK_ADS -> drawPlayFrame(canvas, s, 0xFFF472B6.toInt())
            CashflowAssetId.MKT_SALES_FUNNEL -> drawFunnel(canvas, s)
            CashflowAssetId.MKT_EMAIL_SEQUENCE -> drawEnvelope(canvas, s)
            CashflowAssetId.MKT_RETARGETING_PIXEL -> drawTargetRing(canvas, s, 0xFF38BDF8.toInt())
            CashflowAssetId.MKT_CONVERSION_RATE -> drawRisingBars(canvas, s, 0xFF38BDF8.toInt(), 0xFF34D399.toInt())
            CashflowAssetId.MKT_AB_TEST -> drawBadgeText(canvas, s, "A/B", 0xFFFDE047.toInt())

            // Creator Monetization
            CashflowAssetId.CR_YOUTUBE_ADSENSE -> drawPlayFrame(canvas, s, 0xFFFF3B30.toInt())
            CashflowAssetId.CR_FB_MONETIZATION -> drawDollarCoin(canvas, s, t)
            CashflowAssetId.CR_AFFILIATE_FUNNEL -> drawFunnel(canvas, s)
            CashflowAssetId.CR_DIGITAL_COURSE -> drawBadgeText(canvas, s, "PRO", 0xFFFDE047.toInt())
            CashflowAssetId.CR_SPONSORSHIP -> drawDollarCoin(canvas, s, t)
            CashflowAssetId.CR_VIRAL_HOOK -> drawRocketArrow(canvas, s, 0xFFF43F5E.toInt(), 0xFFFDE047.toInt(), t)
        }
        return true
    }

    fun drawHeroScene(canvas: Canvas, b: RectF, spec: CashflowAssetSpec, tf: Typeface, t: Float): Boolean {
        if (!spec.isHeroCard) return false
        PoliticsCharactersRenderer.drawCardBackdrop(
            canvas, b,
            spec.folder.topHex,
            spec.folder.bottomHex,
            spec.folder.rimHex,
            tf,
            spec.heroTitle
        )
        canvas.save()
        canvas.translate(b.centerX() - b.width() * 0.16f, b.centerY() + b.height() * 0.08f)
        drawBoxedGlyph(canvas, spec.id, b.height() * 0.34f, t, spec.folder.glowHex)
        canvas.restore()
        PoliticsCharactersRenderer.drawTraitPills(canvas, b, spec.traits, tf, spec.folder.rimHex)
        return true
    }

    private fun drawBadgeText(c: Canvas, s: Float, txt: String, color: Int) {
        p.color = color
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = when {
            txt.length == 1 -> s * 1.15f
            txt.length == 2 -> s * 0.85f
            else -> s * 0.56f
        }
        c.drawText(txt, 0f, s * 0.28f, p)
    }

    private fun drawCashflowCrest(c: Canvas, s: Float, t: Float) {
        val pulse = 1f + 0.04f * sin(t * 4f)
        p.shader = LinearGradient(-s, -s, s, s, intArrayOf(0xFF064E3B.toInt(), 0xFF022C22.toInt()), null, Shader.TileMode.CLAMP)
        c.drawCircle(0f, 0f, s * 0.88f, p)
        p.shader = null
        sp.color = 0xFFFDE047.toInt()
        sp.strokeWidth = s * 0.12f
        c.drawCircle(0f, 0f, s * 0.84f, sp)
        drawRisingBars(c, s * 0.68f * pulse, 0xFF10B981.toInt(), 0xFFFDE047.toInt())
    }

    private fun drawRisingBars(c: Canvas, s: Float, barCol: Int, arrowCol: Int) {
        val heights = floatArrayOf(0.45f, 0.72f, 1.0f, 1.32f)
        val bw = s * 0.28f
        path.reset()
        for (i in 0..3) {
            val x = -s * 0.76f + i * s * 0.42f
            val h = s * 0.82f * heights[i] / 1.32f
            p.color = barCol
            c.drawRoundRect(RectF(x, s * 0.52f - h, x + bw, s * 0.52f), 4f, 4f, p)
            if (i == 0) path.moveTo(x + bw * 0.5f, s * 0.40f - h)
            else path.lineTo(x + bw * 0.5f, s * 0.40f - h)
        }
        sp.color = arrowCol
        sp.strokeWidth = s * 0.13f
        c.drawPath(path, sp)
    }

    private fun drawRocketArrow(c: Canvas, s: Float, tipCol: Int, trailCol: Int, t: Float) {
        val bob = sin(t * 5f) * s * 0.06f
        sp.color = trailCol
        sp.strokeWidth = s * 0.22f
        c.drawLine(-s * 0.58f, s * 0.48f + bob, s * 0.42f, -s * 0.42f + bob, sp)
        p.color = tipCol
        path.reset()
        path.moveTo(s * 0.66f, -s * 0.62f + bob)
        path.lineTo(s * 0.08f, -s * 0.50f + bob)
        path.lineTo(s * 0.48f, -s * 0.06f + bob)
        path.close()
        c.drawPath(path, p)
    }

    private fun drawCalculatorIcon(c: Canvas, s: Float) {
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(-s * 0.62f, -s * 0.78f, s * 0.62f, s * 0.78f), 10f, 10f, p)
        sp.color = 0xFFFDE047.toInt(); sp.strokeWidth = s * 0.08f
        c.drawRoundRect(RectF(-s * 0.62f, -s * 0.78f, s * 0.62f, s * 0.78f), 10f, 10f, sp)
        p.color = 0xFF10B981.toInt()
        c.drawRoundRect(RectF(-s * 0.44f, -s * 0.58f, s * 0.44f, -s * 0.20f), 6f, 6f, p)
        p.color = 0xFFFDE047.toInt()
        for (r in 0..1) {
            for (col in 0..2) {
                val cx = -s * 0.30f + col * s * 0.30f
                val cy = s * 0.06f + r * s * 0.34f
                c.drawCircle(cx, cy, s * 0.11f, p)
            }
        }
    }

    private fun drawDollarCoin(c: Canvas, s: Float, t: Float) {
        val sx = 0.85f + 0.15f * cos(t * 3.5f)
        c.save()
        c.scale(sx, 1f)
        p.color = 0xFFF59E0B.toInt()
        c.drawCircle(0f, 0f, s * 0.80f, p)
        sp.color = 0xFFFEF08A.toInt(); sp.strokeWidth = s * 0.11f
        c.drawCircle(0f, 0f, s * 0.68f, sp)
        drawBadgeText(c, s * 0.85f, "$", 0xFF064E3B.toInt())
        c.restore()
    }

    private fun drawParcelBox(c: Canvas, s: Float) {
        p.color = 0xFFF59E0B.toInt()
        c.drawRoundRect(RectF(-s * 0.68f, -s * 0.46f, s * 0.68f, s * 0.68f), 10f, 10f, p)
        p.color = 0xFFFEF08A.toInt()
        c.drawRect(-s * 0.14f, -s * 0.46f, s * 0.14f, s * 0.68f, p)
        p.color = 0xFFD97706.toInt()
        c.drawRoundRect(RectF(-s * 0.74f, -s * 0.66f, s * 0.74f, -s * 0.36f), 8f, 8f, p)
    }

    private fun drawNeuralSwirl(c: Canvas, s: Float, t: Float, color: Int) {
        sp.color = color
        sp.strokeWidth = s * 0.14f
        c.save()
        c.rotate(t * 28f)
        for (i in 0..5) {
            c.rotate(60f)
            c.drawRoundRect(RectF(-s * 0.24f, -s * 0.76f, s * 0.24f, -s * 0.08f), s * 0.24f, s * 0.24f, sp)
        }
        c.restore()
    }

    private fun drawFourPointStar(c: Canvas, s: Float, t: Float, color: Int) {
        val sc = 0.92f + 0.08f * sin(t * 4f)
        p.color = color
        path.reset()
        path.moveTo(0f, -s * 0.86f * sc)
        path.quadTo(s * 0.14f, -s * 0.14f, s * 0.86f * sc, 0f)
        path.quadTo(s * 0.14f, s * 0.14f, 0f, s * 0.86f * sc)
        path.quadTo(-s * 0.14f, s * 0.14f, -s * 0.86f * sc, 0f)
        path.quadTo(-s * 0.14f, -s * 0.14f, 0f, -s * 0.86f * sc)
        path.close()
        c.drawPath(path, p)
    }

    private fun drawPlayFrame(c: Canvas, s: Float, color: Int) {
        p.color = color
        c.drawRoundRect(RectF(-s * 0.80f, -s * 0.56f, s * 0.80f, s * 0.56f), s * 0.24f, s * 0.24f, p)
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-s * 0.22f, -s * 0.28f)
        path.lineTo(s * 0.34f, 0f)
        path.lineTo(-s * 0.22f, s * 0.28f)
        path.close()
        c.drawPath(path, p)
    }

    private fun drawWaveform(c: Canvas, s: Float, t: Float, color: Int) {
        sp.color = color
        sp.strokeWidth = s * 0.16f
        for (i in -2..2) {
            val x = i * s * 0.32f
            val h = s * (0.28f + 0.44f * kotlin.math.abs(sin(t * 5f + i * 1.1f)))
            c.drawLine(x, -h, x, h, sp)
        }
    }

    private fun drawWorkflowNodes(c: Canvas, s: Float, color: Int, t: Float) {
        sp.color = Color.WHITE; sp.strokeWidth = s * 0.11f
        c.drawLine(-s * 0.56f, 0f, s * 0.56f, -s * 0.42f, sp)
        c.drawLine(-s * 0.56f, 0f, s * 0.56f, s * 0.42f, sp)
        val r = s * (0.22f + 0.03f * sin(t * 4f))
        p.color = color
        c.drawCircle(-s * 0.56f, 0f, r, p)
        c.drawCircle(s * 0.56f, -s * 0.42f, r, p)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(s * 0.56f, s * 0.42f, r, p)
    }

    private fun drawMagnifier(c: Canvas, s: Float, color: Int) {
        sp.color = color; sp.strokeWidth = s * 0.18f
        c.drawCircle(-s * 0.12f, -s * 0.12f, s * 0.48f, sp)
        c.drawLine(s * 0.24f, s * 0.24f, s * 0.68f, s * 0.68f, sp)
    }

    private fun drawRankOneBadge(c: Canvas, s: Float) {
        p.color = 0xFF10B981.toInt()
        c.drawCircle(0f, 0f, s * 0.80f, p)
        sp.color = 0xFFFDE047.toInt(); sp.strokeWidth = s * 0.12f
        c.drawCircle(0f, 0f, s * 0.72f, sp)
        drawBadgeText(c, s * 0.90f, "#1", 0xFFFDE047.toInt())
    }

    private fun drawPinDot(c: Canvas, s: Float, color: Int) {
        p.color = color
        c.drawCircle(0f, -s * 0.18f, s * 0.52f, p)
        path.reset()
        path.moveTo(-s * 0.36f, s * 0.14f)
        path.lineTo(s * 0.36f, s * 0.14f)
        path.lineTo(0f, s * 0.78f)
        path.close()
        c.drawPath(path, p)
        p.color = 0xFF0F172A.toInt()
        c.drawCircle(0f, -s * 0.18f, s * 0.22f, p)
    }

    private fun drawFunnel(c: Canvas, s: Float) {
        val cols = intArrayOf(0xFFF43F5E.toInt(), 0xFFF59E0B.toInt(), 0xFF10B981.toInt())
        for (i in 0..2) {
            val w = s * (1.40f - i * 0.38f)
            val y = -s * 0.62f + i * s * 0.44f
            p.color = cols[i]
            c.drawRoundRect(RectF(-w * 0.5f, y, w * 0.5f, y + s * 0.30f), 8f, 8f, p)
        }
    }

    private fun drawEnvelope(c: Canvas, s: Float) {
        p.color = 0xFFF8FAFC.toInt()
        c.drawRoundRect(RectF(-s * 0.78f, -s * 0.52f, s * 0.78f, s * 0.52f), 8f, 8f, p)
        sp.color = 0xFF10B981.toInt(); sp.strokeWidth = s * 0.12f
        path.reset()
        path.moveTo(-s * 0.74f, -s * 0.46f)
        path.lineTo(0f, s * 0.12f)
        path.lineTo(s * 0.74f, -s * 0.46f)
        c.drawPath(path, sp)
    }

    private fun drawTargetRing(c: Canvas, s: Float, color: Int) {
        sp.color = color; sp.strokeWidth = s * 0.14f
        c.drawCircle(0f, 0f, s * 0.72f, sp)
        c.drawCircle(0f, 0f, s * 0.40f, sp)
        p.color = 0xFFFDE047.toInt()
        c.drawCircle(0f, 0f, s * 0.16f, p)
    }
}
