package com.example.graphics.scenes

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.min

/**
 * 12 dedicated CASHFLOW (ক্যাশফ্লো) channel scenes covering Business Ideas,
 * Online Income, AI Tools, Digital Marketing, SEO, Freelancing, Creator Economy & Startups.
 * Styled around the channel's signature dark-emerald, gold, and high-contrast slate palette.
 */
internal object CashflowScenesPainter {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    fun draw(c: Canvas, w: Float, h: Float, id: WorldSceneId): Boolean {
        return when (id) {
            WorldSceneId.CASHFLOW_EMERALD_STUDIO -> { drawCashflowEmeraldStudio(c, w, h); true }
            WorldSceneId.STARTUP_PITCH_STAGE -> { drawStartupPitchStage(c, w, h); true }
            WorldSceneId.AI_AUTOMATION_LAB -> { drawAiAutomationLab(c, w, h); true }
            WorldSceneId.SEO_WAR_ROOM -> { drawSeoWarRoom(c, w, h); true }
            WorldSceneId.MARKETING_AD_AGENCY -> { drawMarketingAdAgency(c, w, h); true }
            WorldSceneId.DROPSHIPPING_HUB -> { drawDropshippingHub(c, w, h); true }
            WorldSceneId.FREELANCING_HOME_STUDIO -> { drawFreelancingHomeStudio(c, w, h); true }
            WorldSceneId.YOUTUBE_CREATOR_DESK -> { drawYoutubeCreatorDesk(c, w, h); true }
            WorldSceneId.POD_PRINT_WORKSHOP -> { drawPodPrintWorkshop(c, w, h); true }
            WorldSceneId.MICRO_BUSINESS_CART -> { drawMicroBusinessCart(c, w, h); true }
            WorldSceneId.PROFIT_LOSS_ACCOUNTING -> { drawProfitLossAccounting(c, w, h); true }
            WorldSceneId.SAAS_REMOTE_TEAM -> { drawSaasRemoteTeam(c, w, h); true }
            else -> false
        }
    }

    private fun drawFloorGrid(c: Canvas, w: Float, h: Float, lineColor: Int, horizonFrac: Float = 0.66f) {
        p.shader = LinearGradient(0f, h * horizonFrac, 0f, h, intArrayOf(0xFF041410.toInt(), 0xFF071E18.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, h * horizonFrac, w, h, p)
        p.shader = null
        stroke.color = lineColor
        stroke.strokeWidth = 1.6f
        for (i in 0..7) {
            val y = h * (horizonFrac + i * 0.05f)
            c.drawLine(0f, y, w, y, stroke)
        }
        val vanishX = w * 0.5f
        for (i in -6..6) {
            c.drawLine(vanishX + i * w * 0.05f, h * horizonFrac, vanishX + i * w * 0.19f, h, stroke)
        }
    }

    private fun drawCircuitLines(c: Canvas, w: Float, h: Float, color: Int) {
        stroke.color = color
        stroke.strokeWidth = 2f
        val nodes = listOf(
            floatArrayOf(0.04f, 0.18f, 0.16f, 0.18f, 0.22f, 0.28f),
            floatArrayOf(0.06f, 0.34f, 0.14f, 0.34f, 0.19f, 0.42f),
            floatArrayOf(0.96f, 0.20f, 0.84f, 0.20f, 0.78f, 0.30f),
            floatArrayOf(0.94f, 0.38f, 0.86f, 0.38f, 0.81f, 0.46f)
        )
        nodes.forEach { n ->
            path.reset()
            path.moveTo(w * n[0], h * n[1])
            path.lineTo(w * n[2], h * n[3])
            path.lineTo(w * n[4], h * n[5])
            c.drawPath(path, stroke)
            p.color = color
            c.drawCircle(w * n[4], h * n[5], 5f, p)
        }
    }

    private fun drawGrowthBars(c: Canvas, r: RectF, colorA: Int, colorB: Int, arrowColor: Int) {
        val barCount = 5
        val bw = r.width() / (barCount * 1.65f)
        val heights = floatArrayOf(0.28f, 0.40f, 0.56f, 0.72f, 0.90f)
        path.reset()
        for (i in 0 until barCount) {
            val bx = r.left + r.width() * 0.10f + i * bw * 1.55f
            val bh = r.height() * 0.76f * heights[i]
            val by = r.bottom - r.height() * 0.10f - bh
            p.shader = LinearGradient(bx, by, bx, r.bottom, intArrayOf(colorA, colorB), null, Shader.TileMode.CLAMP)
            c.drawRoundRect(RectF(bx, by, bx + bw, r.bottom - r.height() * 0.10f), 6f, 6f, p)
            p.shader = null
            if (i == 0) path.moveTo(bx + bw * 0.5f, by - 6f)
            else path.lineTo(bx + bw * 0.5f, by - 6f)
        }
        stroke.color = arrowColor
        stroke.strokeWidth = 4f
        c.drawPath(path, stroke)
    }

    private fun drawCashflowEmeraldStudio(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF021A14.toInt(), 0xFF064E3B.toInt(), 0xFF031914.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Radial golden spotlight halo
        p.shader = RadialGradient(w * 0.5f, h * 0.34f, min(w, h) * 0.52f, intArrayOf(0x55F59E0B.toInt(), 0x2210B981.toInt(), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        c.drawCircle(w * 0.5f, h * 0.34f, min(w, h) * 0.52f, p); p.shader = null
        drawCircuitLines(c, w, h, 0x55FDE047.toInt())
        drawFloorGrid(c, w, h, 0x3310B981.toInt(), 0.68f)

        // Central curved studio ring & CASHFLOW crest
        stroke.color = 0xFF10B981.toInt(); stroke.strokeWidth = 4f
        c.drawCircle(w * 0.5f, h * 0.35f, min(w, h) * 0.24f, stroke)
        stroke.color = 0xFFF59E0B.toInt(); stroke.strokeWidth = 2.5f
        c.drawCircle(w * 0.5f, h * 0.35f, min(w, h) * 0.265f, stroke)

        val chartRect = RectF(w * 0.35f, h * 0.21f, w * 0.65f, h * 0.49f)
        drawGrowthBars(c, chartRect, 0xFF10B981.toInt(), 0xFF064E3B.toInt(), 0xFFFDE047.toInt())

        // Studio anchor desk silhouette
        val desk = RectF(w * 0.14f, h * 0.64f, w * 0.86f, h * 0.77f)
        p.color = 0xFF0B2922.toInt()
        c.drawRoundRect(desk, 18f, 18f, p)
        stroke.color = 0xFFF59E0B.toInt(); stroke.strokeWidth = 3f
        c.drawLine(desk.left + 12f, desk.top + 2f, desk.right - 12f, desk.top + 2f, stroke)
    }

    private fun drawStartupPitchStage(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF09131F.toInt(), 0xFF064E3B.toInt(), 0xFF020B12.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Two dramatic stage spotlights
        p.shader = LinearGradient(w * 0.2f, 0f, w * 0.45f, h * 0.8f, intArrayOf(0x44FDE047.toInt(), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        path.reset(); path.moveTo(w * 0.15f, 0f); path.lineTo(w * 0.25f, 0f); path.lineTo(w * 0.52f, h * 0.85f); path.lineTo(w * 0.12f, h * 0.85f); path.close()
        c.drawPath(path, p); p.shader = null

        p.shader = LinearGradient(w * 0.8f, 0f, w * 0.55f, h * 0.8f, intArrayOf(0x4410B981.toInt(), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        path.reset(); path.moveTo(w * 0.75f, 0f); path.lineTo(w * 0.85f, 0f); path.lineTo(w * 0.88f, h * 0.85f); path.lineTo(w * 0.48f, h * 0.85f); path.close()
        c.drawPath(path, p); p.shader = null

        // LED Pitch Screen
        val screen = RectF(w * 0.12f, h * 0.13f, w * 0.88f, h * 0.56f)
        p.color = 0xEE041B1A.toInt()
        c.drawRoundRect(screen, 18f, 18f, p)
        stroke.color = 0xFFF59E0B.toInt(); stroke.strokeWidth = 3.5f
        c.drawRoundRect(screen, 18f, 18f, stroke)
        drawGrowthBars(c, RectF(screen.left + 28f, screen.top + 28f, screen.right - 28f, screen.bottom - 20f), 0xFFFDE047.toInt(), 0xFF047857.toInt(), 0xFF34D399.toInt())

        // Wooden stage deck
        p.color = 0xFF102A24.toInt()
        c.drawRect(0f, h * 0.68f, w, h, p)
        p.color = 0xFFF59E0B.toInt()
        c.drawRect(0f, h * 0.68f, w, h * 0.692f, p)
    }

    private fun drawAiAutomationLab(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF0F0828.toInt(), 0xFF1E1B4B.toInt(), 0xFF061626.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        drawCircuitLines(c, w, h, 0x6622D3EE.toInt())
        drawFloorGrid(c, w, h, 0x337C3AED.toInt(), 0.67f)

        // Neural node constellation across background
        val pts = listOf(
            w * 0.22f to h * 0.26f, w * 0.38f to h * 0.19f, w * 0.50f to h * 0.31f,
            w * 0.64f to h * 0.20f, w * 0.78f to h * 0.28f, w * 0.34f to h * 0.44f, w * 0.66f to h * 0.44f
        )
        stroke.color = 0x558B5CF6.toInt(); stroke.strokeWidth = 2.4f
        for (i in 0 until pts.size - 1) {
            c.drawLine(pts[i].first, pts[i].second, pts[i + 1].first, pts[i + 1].second, stroke)
        }
        c.drawLine(pts[1].first, pts[1].second, pts[5].first, pts[5].second, stroke)
        c.drawLine(pts[3].first, pts[3].second, pts[6].first, pts[6].second, stroke)
        pts.forEachIndexed { idx, (px, py) ->
            p.color = if (idx % 2 == 0) 0xFF22D3EE.toInt() else 0xFFA78BFA.toInt()
            c.drawCircle(px, py, 10f, p)
            p.color = 0xFFFFFFFF.toInt()
            c.drawCircle(px, py, 4f, p)
        }

        // Floating workflow cards (n8n / Zapier style)
        val cards = listOf(
            RectF(w * 0.08f, h * 0.46f, w * 0.28f, h * 0.59f),
            RectF(w * 0.40f, h * 0.44f, w * 0.60f, h * 0.58f),
            RectF(w * 0.72f, h * 0.46f, w * 0.92f, h * 0.59f)
        )
        cards.forEach { r ->
            p.color = 0xCC111827.toInt()
            c.drawRoundRect(r, 12f, 12f, p)
            stroke.color = 0xFF22D3EE.toInt(); stroke.strokeWidth = 2.5f
            c.drawRoundRect(r, 12f, 12f, stroke)
        }
        textPaint.color = 0xFF67E8F9.toInt(); textPaint.textSize = min(w, h) * 0.036f
        c.drawText("PROMPT", cards[0].centerX(), cards[0].centerY() + 6f, textPaint)
        c.drawText("AI AGENT", cards[1].centerX(), cards[1].centerY() + 6f, textPaint)
        c.drawText("AUTO", cards[2].centerX(), cards[2].centerY() + 6f, textPaint)
    }

    private fun drawSeoWarRoom(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF051326.toInt(), 0xFF0B2545.toInt(), 0xFF041D1A.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        drawFloorGrid(c, w, h, 0x3338BDF8.toInt(), 0.66f)

        // Wide SERP & Keyword dashboard wall
        val mainBoard = RectF(w * 0.08f, h * 0.14f, w * 0.68f, h * 0.54f)
        p.color = 0xDD0A192F.toInt()
        c.drawRoundRect(mainBoard, 16f, 16f, p)
        stroke.color = 0xFF10B981.toInt(); stroke.strokeWidth = 3f
        c.drawRoundRect(mainBoard, 16f, 16f, stroke)

        // Search bar mockup inside board
        val bar = RectF(mainBoard.left + 20f, mainBoard.top + 20f, mainBoard.right - 20f, mainBoard.top + 62f)
        p.color = 0xFF1E293B.toInt()
        c.drawRoundRect(bar, 24f, 24f, p)
        p.color = 0xFF10B981.toInt()
        c.drawCircle(bar.left + 28f, bar.centerY(), 11f, p)

        // #1 Ranking rows
        for (i in 0..2) {
            val ry = bar.bottom + 20f + i * 44f
            p.color = if (i == 0) 0x4410B981.toInt() else 0x331E293B.toInt()
            c.drawRoundRect(RectF(mainBoard.left + 20f, ry, mainBoard.right - 20f, ry + 32f), 8f, 8f, p)
            p.color = if (i == 0) 0xFFFDE047.toInt() else 0xFF64748B.toInt()
            c.drawRect(mainBoard.left + 34f, ry + 10f, mainBoard.left + (if (i == 0) 190f else 135f), ry + 22f, p)
        }

        // Side traffic graph card
        val side = RectF(w * 0.72f, h * 0.14f, w * 0.93f, h * 0.54f)
        p.color = 0xDD042F2E.toInt()
        c.drawRoundRect(side, 16f, 16f, p)
        stroke.color = 0xFFF59E0B.toInt(); stroke.strokeWidth = 3f
        c.drawRoundRect(side, 16f, 16f, stroke)
        drawGrowthBars(c, RectF(side.left + 12f, side.top + 28f, side.right - 12f, side.bottom - 16f), 0xFF34D399.toInt(), 0xFF065F46.toInt(), 0xFFFDE047.toInt())
    }

    private fun drawMarketingAdAgency(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF1F0A24.toInt(), 0xFF0F172A.toInt(), 0xFF062C23.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        drawFloorGrid(c, w, h, 0x33F43F5E.toInt(), 0.68f)

        // Left funnel panel
        val left = RectF(w * 0.08f, h * 0.16f, w * 0.44f, h * 0.56f)
        p.color = 0xDD1E1128.toInt()
        c.drawRoundRect(left, 16f, 16f, p)
        stroke.color = 0xFFF43F5E.toInt(); stroke.strokeWidth = 3f
        c.drawRoundRect(left, 16f, 16f, stroke)
        val funnelCols = intArrayOf(0xFFF43F5E.toInt(), 0xFFF59E0B.toInt(), 0xFF10B981.toInt())
        for (i in 0..2) {
            val fw = left.width() * (0.78f - i * 0.20f)
            val fy = left.top + 32f + i * (left.height() * 0.24f)
            p.color = funnelCols[i]
            c.drawRoundRect(RectF(left.centerX() - fw * 0.5f, fy, left.centerX() + fw * 0.5f, fy + left.height() * 0.17f), 10f, 10f, p)
        }

        // Right ROAS & Ad performance card
        val right = RectF(w * 0.50f, h * 0.16f, w * 0.92f, h * 0.56f)
        p.color = 0xDD0B1F24.toInt()
        c.drawRoundRect(right, 16f, 16f, p)
        stroke.color = 0xFFFDE047.toInt(); stroke.strokeWidth = 3f
        c.drawRoundRect(right, 16f, 16f, stroke)
        drawGrowthBars(c, RectF(right.left + 20f, right.top + 28f, right.right - 20f, right.bottom - 18f), 0xFFF59E0B.toInt(), 0xFFBE123C.toInt(), 0xFF34D399.toInt())
    }

    private fun drawDropshippingHub(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF0C1A24.toInt(), 0xFF1E293B.toInt(), 0xFF111827.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Warehouse shelves
        for (col in 0..2) {
            val sx = w * (0.06f + col * 0.31f)
            p.color = 0xFF334155.toInt()
            c.drawRect(sx, h * 0.14f, sx + w * 0.25f, h * 0.64f, p)
            for (row in 0..2) {
                val ry = h * (0.20f + row * 0.15f)
                p.color = 0xFF0F172A.toInt()
                c.drawRect(sx + 6f, ry, sx + w * 0.25f - 6f, ry + h * 0.02f, p)
                // Shipping boxes
                p.color = 0xFFD97706.toInt()
                c.drawRoundRect(RectF(sx + 14f, ry - h * 0.08f, sx + w * 0.11f, ry), 4f, 4f, p)
                p.color = 0xFFF59E0B.toInt()
                c.drawRoundRect(RectF(sx + w * 0.125f, ry - h * 0.095f, sx + w * 0.22f, ry), 4f, 4f, p)
            }
        }
        // Floor conveyor line
        p.color = 0xFF064E3B.toInt()
        c.drawRect(0f, h * 0.66f, w, h, p)
        p.color = 0xFFFDE047.toInt()
        c.drawRect(0f, h * 0.66f, w, h * 0.678f, p)
    }

    private fun drawFreelancingHomeStudio(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF051C1B.toInt(), 0xFF0F2F36.toInt(), 0xFF0A141D.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Warm night window with city lights
        val win = RectF(w * 0.08f, h * 0.12f, w * 0.42f, h * 0.48f)
        p.color = 0xFF020617.toInt()
        c.drawRoundRect(win, 10f, 10f, p)
        stroke.color = 0xFF10B981.toInt(); stroke.strokeWidth = 3f
        c.drawRoundRect(win, 10f, 10f, stroke)
        p.color = 0xFFFDE047.toInt()
        for (i in 0..5) {
            c.drawCircle(win.left + 26f + i * 36f, win.bottom - 24f - (i % 3) * 28f, 3.5f, p)
        }
        // Glowing ultrawide monitor + ring glow
        val mon = RectF(w * 0.48f, h * 0.24f, w * 0.90f, h * 0.50f)
        p.shader = RadialGradient(mon.centerX(), mon.centerY(), mon.width() * 0.6f, intArrayOf(0x5510B981.toInt(), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        c.drawCircle(mon.centerX(), mon.centerY(), mon.width() * 0.6f, p); p.shader = null
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(mon, 12f, 12f, p)
        stroke.color = 0xFF34D399.toInt(); stroke.strokeWidth = 3f
        c.drawRoundRect(mon, 12f, 12f, stroke)
        // Wooden desk
        p.color = 0xFF451A03.toInt()
        c.drawRect(0f, h * 0.66f, w, h, p)
        p.color = 0xFF78350F.toInt()
        c.drawRect(0f, h * 0.66f, w, h * 0.69f, p)
    }

    private fun drawYoutubeCreatorDesk(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF1F0A14.toInt(), 0xFF0F172A.toInt(), 0xFF062C22.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Acoustic foam panels
        for (i in 0..5) {
            p.color = if (i % 2 == 0) 0xFF1E293B.toInt() else 0xFF111827.toInt()
            c.drawRoundRect(RectF(w * (0.06f + i * 0.15f), h * 0.12f, w * (0.19f + i * 0.15f), h * 0.44f), 10f, 10f, p)
        }
        // Subtle YouTube red play plaque glow
        val plaque = RectF(w * 0.68f, h * 0.18f, w * 0.88f, h * 0.34f)
        p.color = 0xFFDC2626.toInt()
        c.drawRoundRect(plaque, 16f, 16f, p)
        p.color = Color.WHITE
        path.reset()
        path.moveTo(plaque.centerX() - 12f, plaque.centerY() - 14f)
        path.lineTo(plaque.centerX() + 18f, plaque.centerY())
        path.lineTo(plaque.centerX() - 12f, plaque.centerY() + 14f)
        path.close()
        c.drawPath(path, p)
        // Ring light halo on left
        stroke.color = 0xBBFDE047.toInt(); stroke.strokeWidth = 6f
        c.drawCircle(w * 0.22f, h * 0.30f, min(w, h) * 0.10f, stroke)
        // Studio desk
        p.color = 0xFF0B2520.toInt()
        c.drawRect(0f, h * 0.67f, w, h, p)
        p.color = 0xFF10B981.toInt()
        c.drawRect(0f, h * 0.67f, w, h * 0.685f, p)
    }

    private fun drawPodPrintWorkshop(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF0B1F33.toInt(), 0xFF1E293B.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Hanging printed apparel display
        val shirtColors = intArrayOf(0xFF059669.toInt(), 0xFFF59E0B.toInt(), 0xFF0EA5E9.toInt())
        for (i in 0..2) {
            val sx = w * (0.18f + i * 0.32f)
            p.color = shirtColors[i]
            c.drawRoundRect(RectF(sx - 44f, h * 0.20f, sx + 44f, h * 0.44f), 14f, 14f, p)
            p.color = Color.WHITE
            c.drawCircle(sx, h * 0.31f, 16f, p)
        }
        // Work table
        p.color = 0xFF334155.toInt()
        c.drawRect(0f, h * 0.65f, w, h, p)
    }

    private fun drawMicroBusinessCart(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF0B3B2E.toInt(), 0xFF134E4A.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Striped stall canopy
        val cartLeft = w * 0.16f
        val cartRight = w * 0.84f
        val stripes = 7
        val sw = (cartRight - cartLeft) / stripes
        for (i in 0 until stripes) {
            p.color = if (i % 2 == 0) 0xFF059669.toInt() else 0xFFFDE047.toInt()
            c.drawRect(cartLeft + i * sw, h * 0.20f, cartLeft + (i + 1) * sw, h * 0.31f, p)
        }
        // Warm pendant lights
        p.color = 0xFFFDE047.toInt()
        for (i in 0..3) {
            val lx = cartLeft + (i + 0.5f) * (cartRight - cartLeft) / 4f
            c.drawCircle(lx, h * 0.34f, 8f, p)
        }
        // Cart wooden counter
        p.color = 0xFF78350F.toInt()
        c.drawRect(cartLeft, h * 0.54f, cartRight, h * 0.72f, p)
        p.color = 0xFF0F172A.toInt()
        c.drawRect(0f, h * 0.70f, w, h, p)
    }

    private fun drawProfitLossAccounting(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF031F16.toInt(), 0xFF064E3B.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        drawFloorGrid(c, w, h, 0x33FDE047.toInt(), 0.67f)

        // Split Profit (Green) vs Loss/Cost (Red) board
        val left = RectF(w * 0.08f, h * 0.16f, w * 0.47f, h * 0.54f)
        val right = RectF(w * 0.53f, h * 0.16f, w * 0.92f, h * 0.54f)
        p.color = 0xDD022C22.toInt(); c.drawRoundRect(left, 16f, 16f, p)
        stroke.color = 0xFF10B981.toInt(); stroke.strokeWidth = 3.5f; c.drawRoundRect(left, 16f, 16f, stroke)
        drawGrowthBars(c, RectF(left.left + 16f, left.top + 38f, left.right - 16f, left.bottom - 14f), 0xFF34D399.toInt(), 0xFF047857.toInt(), 0xFFFDE047.toInt())

        p.color = 0xDD2C0B13.toInt(); c.drawRoundRect(right, 16f, 16f, p)
        stroke.color = 0xFFF43F5E.toInt(); stroke.strokeWidth = 3.5f; c.drawRoundRect(right, 16f, 16f, stroke)
        // Cost bars descending
        for (i in 0..3) {
            val bx = right.left + 28f + i * (right.width() * 0.21f)
            val bh = right.height() * (0.58f - i * 0.11f)
            p.color = 0xFFFB7185.toInt()
            c.drawRoundRect(RectF(bx, right.bottom - 20f - bh, bx + 26f, right.bottom - 20f), 6f, 6f, p)
        }
        textPaint.textSize = min(w, h) * 0.04f
        textPaint.color = 0xFF6EE7B7.toInt(); c.drawText("PROFIT +", left.centerX(), left.top + 30f, textPaint)
        textPaint.color = 0xFFFDA4AF.toInt(); c.drawText("COST -", right.centerX(), right.top + 30f, textPaint)
    }

    private fun drawSaasRemoteTeam(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF0A192F.toInt(), 0xFF172554.toInt(), 0xFF064E3B.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        drawCircuitLines(c, w, h, 0x4434D399.toInt())
        drawFloorGrid(c, w, h, 0x3338BDF8.toInt(), 0.67f)
        // Remote video tiles grid
        for (i in 0..2) {
            val r = RectF(w * (0.10f + i * 0.28f), h * 0.18f, w * (0.34f + i * 0.28f), h * 0.48f)
            p.color = 0xCC0F172A.toInt()
            c.drawRoundRect(r, 14f, 14f, p)
            stroke.color = if (i == 1) 0xFF10B981.toInt() else 0xFF38BDF8.toInt()
            stroke.strokeWidth = 3f
            c.drawRoundRect(r, 14f, 14f, stroke)
            p.color = 0xFF334155.toInt()
            c.drawCircle(r.centerX(), r.centerY() - 10f, r.width() * 0.18f, p)
            c.drawRoundRect(RectF(r.centerX() - r.width() * 0.26f, r.centerY() + 18f, r.centerX() + r.width() * 0.26f, r.bottom - 12f), 16f, 16f, p)
        }
    }
}
