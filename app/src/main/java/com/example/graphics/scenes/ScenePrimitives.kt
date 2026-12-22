package com.example.graphics.scenes

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * High-precision shared vector painting primitives used by all 94 procedural
 * 4K-crisp landscape & place scenes. Zero external image dependencies.
 */
internal object ScenePrimitives {

    fun sky(canvas: Canvas, w: Float, h: Float, colors: IntArray, p: Paint = Paint(Paint.ANTI_ALIAS_FLAG)) {
        p.shader = LinearGradient(0f, 0f, 0f, h, colors, null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, p)
        p.shader = null
    }

    fun sun(canvas: Canvas, cx: Float, cy: Float, radius: Float, coreColor: Int = 0xFFFFFBEB.toInt(), glowColor: Int = 0x88FDE047.toInt()) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = RadialGradient(cx, cy, radius * 3.0f, intArrayOf(coreColor, glowColor, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, radius * 3.0f, p)
        p.shader = null
        p.color = coreColor
        canvas.drawCircle(cx, cy, radius, p)
    }

    fun moon(canvas: Canvas, cx: Float, cy: Float, radius: Float, skyColor: Int = 0xFF0F172A.toInt()) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = RadialGradient(cx, cy, radius * 3.2f, intArrayOf(0x66E0F2FE, 0x2293C5FD, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, radius * 3.2f, p)
        p.shader = null
        p.color = 0xFFF8FAFC.toInt()
        canvas.drawCircle(cx, cy, radius, p)
        p.color = skyColor
        canvas.drawCircle(cx + radius * 0.32f, cy - radius * 0.22f, radius * 0.85f, p)
    }

    fun stars(canvas: Canvas, w: Float, h: Float, count: Int = 36, seedOffset: Int = 0) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            val k = i + seedOffset * 7
            val sx = ((k * 137.5f) % 100f) / 100f * w
            val sy = ((k * 73.1f) % 100f) / 100f * h * 0.50f
            val r = (1.2f + (k % 3) * 0.85f)
            p.color = Color.argb(140 + (k % 5) * 24, 248, 250, 252)
            canvas.drawCircle(sx, sy, r, p)
        }
    }

    fun clouds(canvas: Canvas, w: Float, h: Float, color: Int = 0x99FFFFFF.toInt(), count: Int = 4, yTopRatio: Float = 0.09f) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        val baseR = min(w, h) * 0.065f
        for (i in 0 until count) {
            val cx = w * ((0.14f + i * 0.25f) % 1.0f)
            val cy = h * (yTopRatio + (i % 3) * 0.055f)
            val r = baseR * (0.75f + (i % 3) * 0.25f)
            canvas.drawCircle(cx, cy, r * 0.55f, p)
            canvas.drawCircle(cx + r * 0.48f, cy - r * 0.16f, r * 0.48f, p)
            canvas.drawCircle(cx + r * 0.96f, cy, r * 0.42f, p)
            canvas.drawCircle(cx - r * 0.38f, cy + r * 0.06f, r * 0.36f, p)
        }
    }

    fun hillRange(canvas: Canvas, w: Float, h: Float, baseYRatio: Float, ampRatio: Float, color: Int, phase: Float = 0f) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        val path = Path()
        val baseY = h * baseYRatio
        path.moveTo(0f, h)
        path.lineTo(0f, baseY)
        val steps = 20
        for (i in 0..steps) {
            val x = w * i / steps.toFloat()
            val y = baseY - (abs(sin(i * 0.55f + phase)) * 0.65f + sin(i * 1.15f + phase * 1.7f) * 0.35f) * h * ampRatio
            path.lineTo(x, y)
        }
        path.lineTo(w, h)
        path.close()
        canvas.drawPath(path, p)
    }

    fun rockyMountains(canvas: Canvas, w: Float, h: Float, baseYRatio: Float, peakColor: Int, shadeColor: Int, snowCap: Boolean = false) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val peaks = floatArrayOf(0.12f, 0.32f, 0.52f, 0.72f, 0.90f)
        val heights = floatArrayOf(0.26f, 0.36f, 0.42f, 0.31f, 0.25f)
        val baseY = h * baseYRatio
        for (i in peaks.indices) {
            val px = w * peaks[i]
            val py = baseY - h * heights[i]
            val halfW = w * (0.20f + (i % 2) * 0.05f)
            // Main lit face
            p.color = peakColor
            val path = Path().apply {
                moveTo(px - halfW, baseY + h * 0.08f)
                lineTo(px, py)
                lineTo(px + halfW, baseY + h * 0.08f)
                close()
            }
            canvas.drawPath(path, p)
            // Shaded right slope
            p.color = shadeColor
            val sPath = Path().apply {
                moveTo(px, py)
                lineTo(px + halfW, baseY + h * 0.08f)
                lineTo(px + halfW * 0.1f, baseY + h * 0.08f)
                close()
            }
            canvas.drawPath(sPath, p)
            if (snowCap) {
                p.color = 0xFFF8FAFC.toInt()
                val cap = Path().apply {
                    moveTo(px, py)
                    lineTo(px - halfW * 0.36f, py + (baseY - py) * 0.36f)
                    lineTo(px - halfW * 0.10f, py + (baseY - py) * 0.28f)
                    lineTo(px + halfW * 0.08f, py + (baseY - py) * 0.40f)
                    lineTo(px + halfW * 0.36f, py + (baseY - py) * 0.34f)
                    close()
                }
                canvas.drawPath(cap, p)
            }
        }
    }

    fun perspectiveRoad(
        canvas: Canvas,
        w: Float,
        h: Float,
        horizonY: Float,
        topHalfW: Float,
        bottomHalfW: Float,
        roadColor: Int,
        stripeColor: Int = 0xFFFDE047.toInt(),
        dashed: Boolean = true,
        lanes: Int = 1
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = roadColor }
        val cx = w * 0.5f
        val path = Path().apply {
            moveTo(cx - topHalfW, horizonY)
            lineTo(cx + topHalfW, horizonY)
            lineTo(cx + bottomHalfW, h)
            lineTo(cx - bottomHalfW, h)
            close()
        }
        canvas.drawPath(path, p)

        // Edge shoulders
        val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(170, 248, 250, 252)
            style = Paint.Style.STROKE
            strokeWidth = (w * 0.005f).coerceAtLeast(2f)
        }
        canvas.drawLine(cx - topHalfW * 0.92f, horizonY, cx - bottomHalfW * 0.92f, h, edgePaint)
        canvas.drawLine(cx + topHalfW * 0.92f, horizonY, cx + bottomHalfW * 0.92f, h, edgePaint)

        // Center / lane markings
        val sPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = stripeColor }
        val segs = if (dashed) 9 else 1
        for (l in 1..lanes) {
            val frac = (l.toFloat() / (lanes + 1).toFloat()) * 2f - 1f
            for (i in 0 until segs) {
                val t0 = i.toFloat() / segs
                val t1 = if (dashed) t0 + 0.52f / segs else 1f
                val y0 = horizonY + (h - horizonY) * (t0 * t0)
                val y1 = horizonY + (h - horizonY) * (t1 * t1)
                val hw0 = (topHalfW + (bottomHalfW - topHalfW) * (t0 * t0)) * frac
                val hw1 = (topHalfW + (bottomHalfW - topHalfW) * (t1 * t1)) * frac
                sPaint.strokeWidth = (2f + 6f * t0)
                sPaint.style = Paint.Style.STROKE
                canvas.drawLine(cx + hw0, y0, cx + hw1, y1, sPaint)
            }
        }
    }

    fun tree(canvas: Canvas, x: Float, groundY: Float, hPx: Float, crownColor: Int = 0xFF15803D.toInt(), highlight: Int = 0xFF22C55E.toInt()) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = 0xFF713F12.toInt()
        val tw = (hPx * 0.14f).coerceAtLeast(4f)
        canvas.drawRect(x - tw * 0.5f, groundY - hPx * 0.52f, x + tw * 0.5f, groundY, p)
        p.color = crownColor
        canvas.drawCircle(x, groundY - hPx * 0.68f, hPx * 0.34f, p)
        canvas.drawCircle(x - hPx * 0.22f, groundY - hPx * 0.56f, hPx * 0.24f, p)
        canvas.drawCircle(x + hPx * 0.22f, groundY - hPx * 0.56f, hPx * 0.24f, p)
        p.color = highlight
        canvas.drawCircle(x - hPx * 0.08f, groundY - hPx * 0.78f, hPx * 0.20f, p)
    }

    fun palmTree(canvas: Canvas, x: Float, groundY: Float, hPx: Float, lean: Float = 0.16f, leafColor: Int = 0xFF166534.toInt()) {
        val trunkP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF5C4033.toInt()
            style = Paint.Style.STROKE
            strokeWidth = (hPx * 0.075f).coerceAtLeast(4f)
            strokeCap = Paint.Cap.ROUND
        }
        val topX = x + hPx * lean
        val topY = groundY - hPx
        val tPath = Path().apply {
            moveTo(x, groundY)
            quadTo(x + hPx * lean * 0.35f, groundY - hPx * 0.55f, topX, topY)
        }
        canvas.drawPath(tPath, trunkP)
        val leafP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = leafColor
            style = Paint.Style.STROKE
            strokeWidth = (hPx * 0.055f).coerceAtLeast(3f)
            strokeCap = Paint.Cap.ROUND
        }
        val angles = floatArrayOf(-2.6f, -2.0f, -1.3f, -0.7f, -0.1f, 0.45f)
        for (a in angles) {
            val len = hPx * 0.38f
            val ex = topX + cos(a.toDouble()).toFloat() * len
            val ey = topY + sin(a.toDouble()).toFloat() * len * 0.65f + len * 0.32f
            val lp = Path().apply {
                moveTo(topX, topY)
                quadTo(topX + (ex - topX) * 0.5f, topY - len * 0.25f, ex, ey)
            }
            canvas.drawPath(lp, leafP)
        }
    }

    fun tinShedHouse(canvas: Canvas, cx: Float, groundY: Float, bw: Float, bh: Float, wallColor: Int = 0xFFFEF3C7.toInt(), roofColor: Int = 0xFF64748B.toInt()) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        // Wall
        p.color = wallColor
        canvas.drawRect(cx - bw * 0.5f, groundY - bh, cx + bw * 0.5f, groundY, p)
        // Side shadow
        p.color = Color.argb(40, 0, 0, 0)
        canvas.drawRect(cx + bw * 0.20f, groundY - bh, cx + bw * 0.5f, groundY, p)
        // Pitched tin roof
        p.color = roofColor
        val roof = Path().apply {
            moveTo(cx - bw * 0.62f, groundY - bh + 4f)
            lineTo(cx, groundY - bh * 1.62f)
            lineTo(cx + bw * 0.62f, groundY - bh + 4f)
            close()
        }
        canvas.drawPath(roof, p)
        // Roof rib highlight
        val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x55FFFFFF
            strokeWidth = 2f
        }
        for (i in -3..3) {
            canvas.drawLine(cx + i * bw * 0.08f, groundY - bh * 1.2f, cx + i * bw * 0.16f, groundY - bh + 2f, s)
        }
        // Door & windows
        p.color = 0xFF78350F.toInt()
        canvas.drawRect(cx - bw * 0.11f, groundY - bh * 0.58f, cx + bw * 0.11f, groundY, p)
        p.color = 0xFFFEF08A.toInt()
        canvas.drawRect(cx - bw * 0.36f, groundY - bh * 0.66f, cx - bw * 0.20f, groundY - bh * 0.38f, p)
        canvas.drawRect(cx + bw * 0.20f, groundY - bh * 0.66f, cx + bw * 0.36f, groundY - bh * 0.38f, p)
    }

    fun skyscraper(canvas: Canvas, left: Float, bottom: Float, bw: Float, bh: Float, bodyColor: Int, winColor: Int, litChance: Int = 2) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = bodyColor
        canvas.drawRect(left, bottom - bh, left + bw, bottom, p)
        p.color = Color.argb(55, 255, 255, 255)
        canvas.drawRect(left, bottom - bh, left + bw * 0.12f, bottom, p)
        val cols = (bw / 16f).toInt().coerceIn(2, 7)
        val rows = (bh / 20f).toInt().coerceIn(4, 24)
        val padX = bw * 0.12f
        val cellW = (bw - padX * 2f) / cols
        val cellH = (bh - 20f) / rows
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if ((r * 3 + c * 5 + left.toInt()) % litChance == 0) {
                    p.color = winColor
                } else {
                    p.color = Color.argb(70, 15, 23, 42)
                }
                val wx = left + padX + c * cellW + 2f
                val wy = bottom - bh + 10f + r * cellH + 2f
                canvas.drawRect(wx, wy, wx + cellW - 4f, wy + cellH - 5f, p)
            }
        }
    }

    fun waterRipples(canvas: Canvas, w: Float, topY: Float, bottomY: Float, color: Int, t: Float = 0f, lines: Int = 14) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            strokeCap = Paint.Cap.ROUND
        }
        for (i in 0 until lines) {
            val frac = i.toFloat() / lines
            val y = topY + (bottomY - topY) * frac
            val len = w * (0.06f + frac * 0.14f)
            val x = ((w * ((i * 0.27f) % 1f) + t * (12f + i * 2f)) % (w + len)) - len * 0.5f
            canvas.drawLine(x, y, x + len, y, p)
        }
    }

    fun sailBoat(canvas: Canvas, cx: Float, waterY: Float, scale: Float, sailColor: Int = 0xFFDC2626.toInt()) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        // Hull
        p.color = 0xFF3F2305.toInt()
        val hull = Path().apply {
            moveTo(cx - 56f * scale, waterY - 6f * scale)
            quadTo(cx, waterY + 24f * scale, cx + 60f * scale, waterY - 12f * scale)
            lineTo(cx + 42f * scale, waterY + 12f * scale)
            lineTo(cx - 42f * scale, waterY + 12f * scale)
            close()
        }
        canvas.drawPath(hull, p)
        // Mast
        val s = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF78350F.toInt(); strokeWidth = 4f * scale }
        canvas.drawLine(cx, waterY - 4f * scale, cx, waterY - 82f * scale, s)
        // Sail
        p.color = sailColor
        val sail = Path().apply {
            moveTo(cx, waterY - 78f * scale)
            quadTo(cx + 50f * scale, waterY - 48f * scale, cx + 6f * scale, waterY - 14f * scale)
            close()
        }
        canvas.drawPath(sail, p)
    }

    fun mosqueSilhouette(canvas: Canvas, cx: Float, groundY: Float, scale: Float, domeColor: Int = 0xFFF8FAFC.toInt(), accentColor: Int = 0xFFFACC15.toInt()) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = domeColor }
        // Base hall
        canvas.drawRect(cx - 110f * scale, groundY - 62f * scale, cx + 110f * scale, groundY, p)
        // Center dome
        canvas.drawArc(RectF(cx - 54f * scale, groundY - 120f * scale, cx + 54f * scale, groundY - 18f * scale), 180f, 180f, true, p)
        // Side domes
        canvas.drawArc(RectF(cx - 98f * scale, groundY - 94f * scale, cx - 50f * scale, groundY - 46f * scale), 180f, 180f, true, p)
        canvas.drawArc(RectF(cx + 50f * scale, groundY - 94f * scale, cx + 98f * scale, groundY - 46f * scale), 180f, 180f, true, p)
        // Minarets
        canvas.drawRect(cx - 134f * scale, groundY - 148f * scale, cx - 114f * scale, groundY, p)
        canvas.drawRect(cx + 114f * scale, groundY - 148f * scale, cx + 134f * scale, groundY, p)
        p.color = accentColor
        canvas.drawCircle(cx, groundY - 126f * scale, 6f * scale, p)
        canvas.drawCircle(cx - 124f * scale, groundY - 156f * scale, 5f * scale, p)
        canvas.drawCircle(cx + 124f * scale, groundY - 156f * scale, 5f * scale, p)
        // Arched entrance
        p.color = 0xFF0F766E.toInt()
        canvas.drawArc(RectF(cx - 26f * scale, groundY - 54f * scale, cx + 26f * scale, groundY + 12f * scale), 180f, 180f, true, p)
    }

    fun streetLamp(canvas: Canvas, x: Float, groundY: Float, hPx: Float, glowColor: Int = 0x88FDE047.toInt()) {
        val s = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF334155.toInt(); strokeWidth = 5f }
        canvas.drawLine(x, groundY, x, groundY - hPx, s)
        canvas.drawLine(x, groundY - hPx, x + hPx * 0.22f, groundY - hPx, s)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val lx = x + hPx * 0.22f
        val ly = groundY - hPx
        p.shader = RadialGradient(lx, ly, hPx * 0.45f, intArrayOf(0xFFFFFFFF.toInt(), glowColor, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(lx, ly, hPx * 0.45f, p)
        p.shader = null
    }

    fun birds(canvas: Canvas, w: Float, h: Float, count: Int = 5, t: Float = 0f, color: Int = 0xCC1E293B.toInt()) {
        val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = 3f
            strokeCap = Paint.Cap.ROUND
        }
        val path = Path()
        for (i in 0 until count) {
            val bx = ((w * (0.14f + i * 0.18f) + t * (22f + i * 5f)) % (w + 90f)) - 45f
            val by = h * (0.14f + (i % 3) * 0.05f) + sin(t * 2.5f + i) * 7f
            val flap = sin(t * 7f + i * 1.3f) * 6f
            path.reset()
            path.moveTo(bx - 13f, by + flap)
            path.quadTo(bx - 6f, by - 7f, bx, by)
            path.quadTo(bx + 6f, by - 7f, bx + 13f, by + flap)
            canvas.drawPath(path, s)
        }
    }

    fun awningStripes(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float, c1: Int, c2: Int, stripes: Int = 8) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val sw = (right - left) / stripes
        for (i in 0 until stripes) {
            p.color = if (i % 2 == 0) c1 else c2
            canvas.drawRect(left + i * sw, top, left + (i + 1) * sw + 1f, bottom, p)
        }
    }
}
