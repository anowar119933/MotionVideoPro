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
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * 8 Additional High-Impact Documentary, Analytics, Business, Tech & Everyday Scenes:
 * - Data Analytics Control Room
 * - Finance & Stock Exchange Hall
 * - Modern Library & Research Hub
 * - Science & Tech Laboratory
 * - Podcast & Voiceover Studio
 * - E-Commerce & Parcel Delivery Hub
 * - Floodlit Sports Stadium Night
 * - Solar & Green Energy Field
 */
internal object ExtraScenesPainterB {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    fun draw(c: Canvas, w: Float, h: Float, id: WorldSceneId): Boolean {
        return when (id) {
            WorldSceneId.DATA_ANALYTICS_ROOM -> { drawDataAnalyticsRoom(c, w, h); true }
            WorldSceneId.FINANCE_STOCK_EXCHANGE -> { drawFinanceStockExchange(c, w, h); true }
            WorldSceneId.MODERN_LIBRARY -> { drawModernLibrary(c, w, h); true }
            WorldSceneId.SCIENCE_LAB -> { drawScienceLab(c, w, h); true }
            WorldSceneId.PODCAST_RECORDING_STUDIO -> { drawPodcastStudio(c, w, h); true }
            WorldSceneId.ECOMMERCE_DELIVERY_HUB -> { drawEcommerceHub(c, w, h); true }
            WorldSceneId.SPORTS_STADIUM_NIGHT -> { drawSportsStadiumNight(c, w, h); true }
            WorldSceneId.SOLAR_GREEN_ENERGY -> { drawSolarGreenEnergy(c, w, h); true }
            else -> false
        }
    }

    private fun drawDataAnalyticsRoom(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF060D1F.toInt(), 0xFF0C2340.toInt(), 0xFF091224.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Perspective cyber floor grid
        stroke.color = 0x3338BDF8; stroke.strokeWidth = 1.6f
        for (i in 0..8) {
            val y = h * (0.64f + i * 0.045f)
            c.drawLine(0f, y, w, y, stroke)
        }
        // Large panoramic analytics wall screens
        val panels = listOf(
            RectF(w * 0.06f, h * 0.16f, w * 0.34f, h * 0.50f),
            RectF(w * 0.36f, h * 0.13f, w * 0.64f, h * 0.52f),
            RectF(w * 0.66f, h * 0.16f, w * 0.94f, h * 0.50f)
        )
        panels.forEachIndexed { idx, r ->
            p.color = 0xDD0B192E.toInt()
            c.drawRoundRect(r, 14f, 14f, p)
            stroke.color = if (idx == 1) 0xFF22D3EE.toInt() else 0xFF0284C7.toInt()
            stroke.strokeWidth = 2.6f
            c.drawRoundRect(r, 14f, 14f, stroke)
            if (idx == 0) {
                val cols = intArrayOf(0xFF38BDF8.toInt(), 0xFF10B981.toInt(), 0xFFFACC15.toInt(), 0xFFA855F7.toInt())
                for (b in 0..3) {
                    val bx = r.left + r.width() * (0.16f + b * 0.21f)
                    val bh = r.height() * (0.24f + ((b * 3 + 1) % 4) * 0.14f)
                    p.color = cols[b]
                    c.drawRoundRect(RectF(bx - 12f, r.bottom - 24f - bh, bx + 12f, r.bottom - 24f), 6f, 6f, p)
                }
            } else if (idx == 1) {
                stroke.color = 0xFF10B981.toInt(); stroke.strokeWidth = 4f
                path.reset()
                path.moveTo(r.left + 16f, r.bottom - 34f)
                path.lineTo(r.left + r.width() * 0.32f, r.centerY() + 18f)
                path.lineTo(r.left + r.width() * 0.56f, r.centerY() - 8f)
                path.lineTo(r.left + r.width() * 0.78f, r.top + 54f)
                path.lineTo(r.right - 16f, r.top + 32f)
                c.drawPath(path, stroke)
                textPaint.color = 0xFF67E8F9.toInt(); textPaint.textSize = min(w, h) * 0.028f
                c.drawText("ANALYTICS", r.centerX(), r.top + 28f, textPaint)
            } else {
                val cx = r.centerX(); val cy = r.centerY() + 8f; val rad = min(r.width(), r.height()) * 0.28f
                stroke.color = 0xFF334155.toInt(); stroke.strokeWidth = 14f
                c.drawCircle(cx, cy, rad, stroke)
                stroke.color = 0xFFF59E0B.toInt()
                c.drawArc(RectF(cx - rad, cy - rad, cx + rad, cy + rad), -90f, 240f, false, stroke)
            }
        }
        // Dark control desk
        p.color = 0xFF0F172A.toInt()
        c.drawRoundRect(RectF(w * 0.14f, h * 0.68f, w * 0.86f, h * 0.84f), 20f, 20f, p)
        stroke.color = 0xFF38BDF8.toInt(); stroke.strokeWidth = 2f
        c.drawLine(w * 0.18f, h * 0.70f, w * 0.82f, h * 0.70f, stroke)
    }

    private fun drawFinanceStockExchange(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF09131F.toInt(), 0xFF0F2B2E.toInt(), 0xFF07111A.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Golden architectural columns
        for (i in 0..4) {
            val x = w * (0.04f + i * 0.22f)
            p.color = Color.argb(65, 251, 191, 36)
            c.drawRect(x, h * 0.08f, x + w * 0.03f, h * 0.68f, p)
        }
        // LED ticker strip
        p.color = 0xFF020617.toInt()
        c.drawRect(0f, h * 0.14f, w, h * 0.23f, p)
        textPaint.color = 0xFF10B981.toInt(); textPaint.textSize = min(w, h) * 0.028f
        c.drawText("▲ DSEX +2.4%    ▲ GOLD +1.8%    ▼ USD -0.3%    ▲ GDP +6.1%", w * 0.5f, h * 0.195f, textPaint)
        // Giant candlestick chart backdrop
        val candleCols = intArrayOf(0xFF10B981.toInt(), 0xFFEF4444.toInt(), 0xFF10B981.toInt(), 0xFF10B981.toInt(), 0xFFEF4444.toInt(), 0xFF10B981.toInt(), 0xFF22D3EE.toInt())
        for (i in candleCols.indices) {
            val cx = w * (0.12f + i * 0.125f)
            val cy = h * (0.54f - i * 0.035f + (if (candleCols[i] == 0xFFEF4444.toInt()) 0.04f else 0f))
            val ch = h * (0.08f + (i % 3) * 0.035f)
            stroke.color = candleCols[i]; stroke.strokeWidth = 3f
            c.drawLine(cx, cy - ch * 0.85f, cx, cy + ch * 0.85f, stroke)
            p.color = candleCols[i]
            c.drawRoundRect(RectF(cx - 14f, cy - ch * 0.48f, cx + 14f, cy + ch * 0.48f), 4f, 4f, p)
        }
        // Glossy floor
        p.shader = LinearGradient(0f, h * 0.66f, 0f, h, intArrayOf(0xFF0F172A.toInt(), 0xFF020617.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, h * 0.66f, w, h, p); p.shader = null
    }

    private fun drawModernLibrary(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF2B1D14.toInt(), 0xFF452C1E.toInt(), 0xFF1E140E.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Warm overhead pendant light
        p.shader = RadialGradient(w * 0.5f, h * 0.12f, min(w, h) * 0.6f, intArrayOf(0x66FDE68A, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h * 0.72f, p); p.shader = null
        // Tall wooden bookshelves packed with colorful books
        val bookColors = intArrayOf(0xFF0EA5E9.toInt(), 0xFF10B981.toInt(), 0xFFF59E0B.toInt(), 0xFFDC2626.toInt(), 0xFF8B5CF6.toInt(), 0xFFE2E8F0.toInt())
        for (shelf in 0..3) {
            val sy = h * (0.18f + shelf * 0.14f)
            p.color = 0xFF78350F.toInt()
            c.drawRect(w * 0.06f, sy + h * 0.10f, w * 0.94f, sy + h * 0.12f, p)
            var bx = w * 0.08f
            var bi = shelf * 5
            while (bx < w * 0.91f) {
                val bw = w * (0.022f + (bi % 3) * 0.008f)
                val bh = h * (0.065f + (bi % 4) * 0.009f)
                p.color = bookColors[bi % bookColors.size]
                c.drawRoundRect(RectF(bx, sy + h * 0.10f - bh, bx + bw, sy + h * 0.10f), 2f, 2f, p)
                bx += bw + 4f
                bi++
            }
        }
        // Wooden study desk
        p.color = 0xFF92400E.toInt()
        c.drawRoundRect(RectF(w * 0.10f, h * 0.74f, w * 0.90f, h * 0.84f), 10f, 10f, p)
    }

    private fun drawScienceLab(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF0B253A.toInt(), 0xFF0F4C5C.toInt(), 0xFF0A1929.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Glowing lab hexagon backdrop
        stroke.color = 0x3322D3EE; stroke.strokeWidth = 2f
        for (i in 0..5) {
            val cx = w * (0.14f + i * 0.15f)
            val cy = h * (0.28f + (i % 2) * 0.14f)
            c.drawCircle(cx, cy, min(w, h) * 0.07f, stroke)
        }
        // Lab counter surface
        p.color = 0xFFCBD5E1.toInt()
        c.drawRect(0f, h * 0.62f, w, h * 0.72f, p)
        p.color = 0xFF1E293B.toInt()
        c.drawRect(0f, h * 0.72f, w, h, p)
        // Beakers & flasks with glowing cyan/emerald liquid
        val flasks = listOf(Triple(0.22f, 0xFF22D3EE.toInt(), 0.18f), Triple(0.46f, 0xFF10B981.toInt(), 0.22f), Triple(0.74f, 0xFFA855F7.toInt(), 0.16f))
        flasks.forEach { (fx, col, fh) ->
            val cx = w * fx
            val baseY = h * 0.62f
            val fw = min(w, h) * 0.09f
            val topY = baseY - h * fh
            p.color = Color.argb(140, 224, 242, 254)
            path.reset()
            path.moveTo(cx - fw * 0.3f, topY); path.lineTo(cx + fw * 0.3f, topY)
            path.lineTo(cx + fw * 0.9f, baseY); path.lineTo(cx - fw * 0.9f, baseY); path.close()
            c.drawPath(path, p)
            p.color = col
            path.reset()
            path.moveTo(cx - fw * 0.56f, baseY - h * fh * 0.45f); path.lineTo(cx + fw * 0.56f, baseY - h * fh * 0.45f)
            path.lineTo(cx + fw * 0.86f, baseY - 3f); path.lineTo(cx - fw * 0.86f, baseY - 3f); path.close()
            c.drawPath(path, p)
        }
    }

    private fun drawPodcastStudio(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF170B2A.toInt(), 0xFF2D144E.toInt(), 0xFF0E0819.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Acoustic foam diamond panels
        p.color = Color.argb(80, 15, 23, 42)
        val pw = w / 8f; val ph = h * 0.09f
        for (row in 0..5) {
            for (col in 0..7) {
                val x = col * pw + 4f; val y = h * 0.12f + row * ph + 4f
                c.drawRoundRect(RectF(x, y, x + pw - 8f, y + ph - 8f), 8f, 8f, p)
            }
        }
        // Neon magenta & cyan rim lights
        p.shader = RadialGradient(w * 0.18f, h * 0.34f, w * 0.4f, intArrayOf(0x55EC4899, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p)
        p.shader = RadialGradient(w * 0.82f, h * 0.34f, w * 0.4f, intArrayOf(0x5522D3EE, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // "ON AIR" glowing sign
        p.color = 0xFFDC2626.toInt()
        c.drawRoundRect(RectF(w * 0.36f, h * 0.14f, w * 0.64f, h * 0.22f), 12f, 12f, p)
        textPaint.color = Color.WHITE; textPaint.textSize = min(w, h) * 0.036f
        c.drawText("● ON AIR", w * 0.5f, h * 0.194f, textPaint)
        // Boom arm & condenser microphone silhouette
        stroke.color = 0xFF94A3B8.toInt(); stroke.strokeWidth = 7f
        c.drawLine(w * 0.16f, h * 0.72f, w * 0.34f, h * 0.46f, stroke)
        c.drawLine(w * 0.34f, h * 0.46f, w * 0.48f, h * 0.48f, stroke)
        p.color = 0xFF1E293B.toInt()
        c.drawRoundRect(RectF(w * 0.46f, h * 0.40f, w * 0.54f, h * 0.55f), 20f, 20f, p)
        // Studio desk
        p.color = 0xFF1E1B4B.toInt()
        c.drawRect(0f, h * 0.68f, w, h, p)
    }

    private fun drawEcommerceHub(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF0F2942.toInt(), 0xFF1E3A5F.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Bright warehouse roof trusses
        stroke.color = 0xFF334155.toInt(); stroke.strokeWidth = 6f
        c.drawLine(0f, h * 0.16f, w, h * 0.16f, stroke)
        for (i in 0..5) {
            val x = w * (i / 5f)
            c.drawLine(x, 0f, x, h * 0.16f, stroke)
        }
        // Stacked parcel boxes
        val boxColors = intArrayOf(0xFFD97706.toInt(), 0xFFB45309.toInt(), 0xFFF59E0B.toInt())
        for (r in 0..2) {
            for (col in 0..4) {
                val bx = w * (0.06f + col * 0.18f)
                val by = h * (0.58f - r * 0.11f)
                p.color = boxColors[(r + col) % boxColors.size]
                c.drawRoundRect(RectF(bx, by, bx + w * 0.14f, by + h * 0.10f), 6f, 6f, p)
                p.color = 0xFFFEF3C7.toInt()
                c.drawRect(bx + w * 0.06f, by, bx + w * 0.08f, by + h * 0.10f, p)
            }
        }
        // Conveyor belt floor
        p.color = 0xFF334155.toInt()
        c.drawRect(0f, h * 0.68f, w, h * 0.80f, p)
        p.color = 0xFF0F172A.toInt()
        c.drawRect(0f, h * 0.80f, w, h, p)
    }

    private fun drawSportsStadiumNight(c: Canvas, w: Float, h: Float) {
        ScenePrimitives.sky(c, w, h, intArrayOf(0xFF020617.toInt(), 0xFF0F172A.toInt(), 0xFF1E3A8A.toInt()))
        // Stadium floodlight towers casting bright cones
        for (tx in listOf(0.14f, 0.86f)) {
            p.color = 0xFFE2E8F0.toInt()
            c.drawRect(w * tx - 8f, h * 0.14f, w * tx + 8f, h * 0.56f, p)
            p.color = 0xFFFFFBEB.toInt()
            c.drawRoundRect(RectF(w * tx - 38f, h * 0.09f, w * tx + 38f, h * 0.18f), 8f, 8f, p)
            p.shader = RadialGradient(w * tx, h * 0.14f, max(w, h) * 0.45f, intArrayOf(0x55FEF9C3, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
            c.drawCircle(w * tx, h * 0.14f, max(w, h) * 0.45f, p); p.shader = null
        }
        // Tiered crowd gallery bowl
        p.color = 0xFF1E293B.toInt()
        c.drawRect(0f, h * 0.42f, w, h * 0.62f, p)
        val dotColors = intArrayOf(0xFFEF4444.toInt(), 0xFF22C55E.toInt(), 0xFFFACC15.toInt(), 0xFF38BDF8.toInt())
        for (i in 0..42) {
            val dx = w * ((i * 29) % 100) / 100f
            val dy = h * (0.45f + ((i * 17) % 14) / 100f)
            p.color = dotColors[i % dotColors.size]
            c.drawCircle(dx, dy, 4f, p)
        }
        // Lush striped turf field
        for (s in 0..7) {
            p.color = if (s % 2 == 0) 0xFF15803D.toInt() else 0xFF16A34A.toInt()
            c.drawRect(0f, h * (0.62f + s * 0.05f), w, h * (0.67f + s * 0.05f), p)
        }
        stroke.color = 0xCCFFFFFF.toInt(); stroke.strokeWidth = 3f
        c.drawOval(RectF(w * 0.25f, h * 0.68f, w * 0.75f, h * 0.88f), stroke)
    }

    private fun drawSolarGreenEnergy(c: Canvas, w: Float, h: Float) {
        ScenePrimitives.sky(c, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF38BDF8.toInt(), 0xFFDCFCE7.toInt()))
        ScenePrimitives.sun(c, w * 0.80f, h * 0.18f, min(w, h) * 0.075f, 0xFFFEF08A.toInt(), 0x66FDE047)
        // Rolling green hills
        p.color = 0xFF16A34A.toInt()
        c.drawOval(RectF(-w * 0.15f, h * 0.44f, w * 0.72f, h * 0.90f), p)
        p.color = 0xFF15803D.toInt()
        c.drawOval(RectF(w * 0.28f, h * 0.42f, w * 1.15f, h * 0.90f), p)
        // Wind turbines on horizon
        for (tx in listOf(0.22f, 0.76f)) {
            val topY = h * 0.26f
            p.color = 0xFFF8FAFC.toInt()
            c.drawRect(w * tx - 4f, topY, w * tx + 4f, h * 0.56f, p)
            stroke.color = 0xFFF8FAFC.toInt(); stroke.strokeWidth = 5f
            for (b in 0..2) {
                val ang = b * (Math.PI * 2.0 / 3.0) + sin(tx * 10f)
                c.drawLine(
                    w * tx, topY,
                    w * tx + (kotlin.math.cos(ang) * 44f).toFloat(),
                    topY + (sin(ang) * 44f).toFloat(),
                    stroke
                )
            }
        }
        // Gleaming rows of blue solar panels
        for (row in 0..1) {
            for (col in 0..3) {
                val px = w * (0.08f + col * 0.22f)
                val py = h * (0.60f + row * 0.15f)
                p.color = 0xFF1E3A8A.toInt()
                path.reset()
                path.moveTo(px + 12f, py); path.lineTo(px + w * 0.19f, py)
                path.lineTo(px + w * 0.17f, py + h * 0.10f); path.lineTo(px, py + h * 0.10f); path.close()
                c.drawPath(path, p)
                stroke.color = 0xFF7DD3FC.toInt(); stroke.strokeWidth = 2f
                c.drawPath(path, stroke)
            }
        }
    }
}
