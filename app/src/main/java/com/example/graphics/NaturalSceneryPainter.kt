package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.data.SceneBackdrop
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 9 Living, Animated Natural Scenery Backgrounds for Auto-Rotation across slides:
 * Lush Village, Golden Paddy Field, River & Sailboat, Misty Hills & Waterfall,
 * Sunset Horizon, Monsoon Rain, Starry Night & Fireflies, Sea Beach, Flower Garden.
 */
internal object NaturalSceneryPainter {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val rect = RectF()

    fun handles(backdrop: SceneBackdrop): Boolean = backdrop in NATURAL_ROTATION_POOL

    val NATURAL_ROTATION_POOL: List<SceneBackdrop> = listOf(
        SceneBackdrop.LUSH_VILLAGE,
        SceneBackdrop.GOLDEN_PADDY_FIELD,
        SceneBackdrop.RIVER_SAILBOAT,
        SceneBackdrop.MISTY_HILLS_WATERFALL,
        SceneBackdrop.SUNSET_HORIZON,
        SceneBackdrop.MONSOON_RAIN,
        SceneBackdrop.STARRY_NIGHT_FIREFLIES,
        SceneBackdrop.SEA_BEACH,
        SceneBackdrop.FLOWER_GARDEN
    )

    fun draw(canvas: Canvas, w: Float, h: Float, backdrop: SceneBackdrop, t: Float, beat: Float) {
        when (backdrop) {
            SceneBackdrop.LUSH_VILLAGE -> drawLushVillage(canvas, w, h, t)
            SceneBackdrop.GOLDEN_PADDY_FIELD -> drawGoldenPaddyField(canvas, w, h, t)
            SceneBackdrop.RIVER_SAILBOAT -> drawRiverSailboat(canvas, w, h, t)
            SceneBackdrop.MISTY_HILLS_WATERFALL -> drawMistyWaterfall(canvas, w, h, t)
            SceneBackdrop.SUNSET_HORIZON -> drawSunsetHorizon(canvas, w, h, t)
            SceneBackdrop.MONSOON_RAIN -> drawMonsoonRain(canvas, w, h, t)
            SceneBackdrop.STARRY_NIGHT_FIREFLIES -> drawStarryFireflies(canvas, w, h, t, beat)
            SceneBackdrop.SEA_BEACH -> drawSeaBeach(canvas, w, h, t)
            SceneBackdrop.FLOWER_GARDEN -> drawFlowerGarden(canvas, w, h, t)
            else -> {}
        }
    }

    private fun drawSky(canvas: Canvas, w: Float, h: Float, colors: IntArray) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, colors, null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
    }

    private fun drawCloud(canvas: Canvas, x: Float, y: Float, r: Float, color: Int = 0xAAFFFFFF.toInt()) {
        paint.color = color
        canvas.drawCircle(x, y, r * 0.56f, paint)
        canvas.drawCircle(x + r * 0.45f, y - r * 0.16f, r * 0.48f, paint)
        canvas.drawCircle(x + r * 0.90f, y, r * 0.42f, paint)
    }

    private fun drawFlyingBirds(canvas: Canvas, w: Float, h: Float, t: Float, count: Int = 4, color: Int = 0xAA1E293B.toInt()) {
        stroke.color = color
        stroke.strokeWidth = 3f
        stroke.strokeCap = Paint.Cap.ROUND
        for (i in 0 until count) {
            val bx = ((w * (0.15f + i * 0.22f) + t * (28f + i * 7f)) % (w + 80f)) - 40f
            val by = h * (0.14f + (i % 3) * 0.055f) + sin(t * 3.5f + i) * 8f
            val flap = sin(t * 10f + i * 1.4f) * 6f
            path.reset()
            path.moveTo(bx - 12f, by + flap)
            path.quadTo(bx - 5f, by - 7f, bx, by)
            path.quadTo(bx + 5f, by - 7f, bx + 12f, by + flap)
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawLushVillage(canvas: Canvas, w: Float, h: Float, t: Float) {
        drawSky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFF7DD3FC.toInt(), 0xFFD9F99D.toInt()))
        val sx = w * 0.80f; val sy = h * 0.18f
        paint.shader = RadialGradient(sx, sy, min(w, h) * 0.20f, intArrayOf(0xFFFFFBEB.toInt(), 0x66FDE047, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(sx, sy, min(w, h) * 0.20f, paint); paint.shader = null
        drawCloud(canvas, ((w * 0.2f + t * 14f) % (w + 160f)) - 80f, h * 0.16f, min(w, h) * 0.075f)
        drawCloud(canvas, ((w * 0.65f + t * 9f) % (w + 160f)) - 80f, h * 0.12f, min(w, h) * 0.055f)
        drawFlyingBirds(canvas, w, h, t, 4)

        // Lush layered green hills
        paint.color = 0xFF15803D.toInt()
        path.reset(); path.moveTo(0f, h * 0.56f); path.quadTo(w * 0.30f, h * 0.42f, w * 0.64f, h * 0.52f); path.quadTo(w * 0.86f, h * 0.44f, w, h * 0.53f); path.lineTo(w, h); path.lineTo(0f, h); path.close()
        canvas.drawPath(path, paint)
        paint.shader = LinearGradient(0f, h * 0.60f, 0f, h, intArrayOf(0xFF22C55E.toInt(), 0xFF14532D.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.60f, w, h, paint); paint.shader = null

        // Classic village tin hut & trees
        val hx = w * 0.24f; val hy = h * 0.50f; val hs = min(w, h) * 0.08f
        paint.color = 0xFF78350F.toInt()
        canvas.drawRect(hx - hs, hy, hx + hs, hy + hs * 0.8f, paint)
        paint.color = 0xFFCBD5E1.toInt()
        path.reset(); path.moveTo(hx - hs * 1.3f, hy + 4f); path.lineTo(hx, hy - hs * 0.65f); path.lineTo(hx + hs * 1.3f, hy + 4f); path.close()
        canvas.drawPath(path, paint)
        drawPalm(canvas, w * 0.86f, h * 0.62f, min(w, h) * 0.26f, t, 0xFF166534.toInt())
    }

    private fun drawGoldenPaddyField(canvas: Canvas, w: Float, h: Float, t: Float) {
        drawSky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFFFDE68A.toInt(), 0xFFF59E0B.toInt()))
        paint.shader = RadialGradient(w * 0.5f, h * 0.26f, min(w, h) * 0.34f, intArrayOf(0xFFFFFBEB.toInt(), 0x66FBBF24, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(w * 0.5f, h * 0.26f, min(w, h) * 0.34f, paint); paint.shader = null
        drawFlyingBirds(canvas, w, h, t * 0.9f, 5, 0x9978350F.toInt())

        // Distant emerald treeline
        paint.color = 0xFF166534.toInt()
        for (i in 0..9) {
            val tx = w * (i / 9f)
            canvas.drawCircle(tx, h * 0.52f, min(w, h) * (0.055f + (i % 3) * 0.015f), paint)
        }
        // Golden paddy field gradient
        paint.shader = LinearGradient(0f, h * 0.52f, 0f, h, intArrayOf(0xFFFACC15.toInt(), 0xFFD97706.toInt(), 0xFF92400E.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.53f, w, h, paint); paint.shader = null

        // Waving golden rice stalks
        stroke.color = 0xCCFEF08A.toInt()
        stroke.strokeWidth = 3f
        val stalkCount = 28
        for (i in 0..stalkCount) {
            val sx = (w / stalkCount) * i
            val sway = sin(t * 2.8f + i * 0.55f) * 14f
            canvas.drawLine(sx, h * 0.98f, sx + sway, h * (0.72f + (i % 3) * 0.05f), stroke)
        }
    }

    private fun drawRiverSailboat(canvas: Canvas, w: Float, h: Float, t: Float) {
        drawSky(canvas, w, h, intArrayOf(0xFF0369A1.toInt(), 0xFF38BDF8.toInt(), 0xFFE0F2FE.toInt()))
        drawCloud(canvas, ((w * 0.25f + t * 12f) % (w + 180f)) - 90f, h * 0.16f, min(w, h) * 0.08f)
        drawFlyingBirds(canvas, w, h, t, 4, 0xBB0C4A6E.toInt())

        // Distant river bank
        paint.color = 0xFF065F46.toInt()
        canvas.drawRect(0f, h * 0.44f, w, h * 0.49f, paint)
        // Sparkling river water
        paint.shader = LinearGradient(0f, h * 0.48f, 0f, h, intArrayOf(0xFF0284C7.toInt(), 0xFF0C4A6E.toInt(), 0xFF082F49.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.48f, w, h, paint); paint.shader = null
        stroke.color = 0x55E0F2FE
        stroke.strokeWidth = 3f
        for (r in 0..10) {
            val ry = h * (0.52f + r * 0.044f)
            val rx = ((w * (r * 0.17f) + t * (18f + r * 3f)) % w)
            canvas.drawLine(rx, ry, rx + 55f, ry, stroke)
        }
        // Traditional sailboat drifting across river
        val bx = ((w * 0.1f + t * 34f) % (w + 180f)) - 90f
        val by = h * 0.56f + sin(t * 3.0f) * 5f
        paint.color = 0xFF78350F.toInt()
        path.reset(); path.moveTo(bx - 52f, by); path.lineTo(bx + 52f, by); path.lineTo(bx + 36f, by + 20f); path.lineTo(bx - 36f, by + 20f); path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFFFFFBEB.toInt()
        path.reset(); path.moveTo(bx - 4f, by); path.lineTo(bx - 4f, by - 72f); path.quadTo(bx + 42f, by - 42f, bx + 28f, by - 6f); path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFFEF4444.toInt()
        canvas.drawRect(bx - 4f, by - 46f, bx + 18f, by - 36f, paint)
    }

    private fun drawMistyWaterfall(canvas: Canvas, w: Float, h: Float, t: Float) {
        drawSky(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF0E7490.toInt(), 0xFF99F6E4.toInt()))
        // Distant misty mountains
        paint.color = 0xFF134E4A.toInt()
        path.reset(); path.moveTo(0f, h * 0.62f); path.lineTo(w * 0.24f, h * 0.24f); path.lineTo(w * 0.48f, h * 0.52f); path.lineTo(w * 0.72f, h * 0.22f); path.lineTo(w, h * 0.58f); path.lineTo(w, h); path.lineTo(0f, h); path.close()
        canvas.drawPath(path, paint)
        // Animated waterfall ribbon
        val wfX = w * 0.46f; val wfW = w * 0.08f
        paint.shader = LinearGradient(wfX, h * 0.34f, wfX, h * 0.78f, intArrayOf(0xFFE0F2FE.toInt(), 0xFF38BDF8.toInt(), 0xAAFFFFFF.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(wfX, h * 0.34f, wfX + wfW, h * 0.78f, paint); paint.shader = null
        paint.color = 0xAAFFFFFF.toInt()
        for (i in 0..8) {
            val dropY = h * 0.34f + ((t * 170f + i * 52f) % (h * 0.44f))
            canvas.drawRoundRect(RectF(wfX + (i % 3) * (wfW * 0.3f), dropY, wfX + (i % 3) * (wfW * 0.3f) + 8f, dropY + 26f), 4f, 4f, paint)
        }
        // Misty pool & floating mist bands
        paint.shader = LinearGradient(0f, h * 0.72f, 0f, h, intArrayOf(0xFF0D9488.toInt(), 0xFF042F2E.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.72f, w, h, paint); paint.shader = null
        drawCloud(canvas, w * 0.42f + sin(t * 0.8f) * 28f, h * 0.72f, min(w, h) * 0.12f, 0x55FFFFFF)
    }

    private fun drawSunsetHorizon(canvas: Canvas, w: Float, h: Float, t: Float) {
        drawSky(canvas, w, h, intArrayOf(0xFF311042.toInt(), 0xFFBE123C.toInt(), 0xFFF97316.toInt(), 0xFFFDE047.toInt()))
        val sx = w * 0.50f; val sy = h * 0.46f + sin(t * 0.4f) * 6f
        paint.shader = RadialGradient(sx, sy, min(w, h) * 0.36f, intArrayOf(0xFFFFFBEB.toInt(), 0xBBFACC15.toInt(), 0x44F97316, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(sx, sy, min(w, h) * 0.36f, paint); paint.shader = null
        paint.color = 0xFFFFF7ED.toInt()
        canvas.drawCircle(sx, sy, min(w, h) * 0.095f, paint)
        // Horizon ocean reflection
        paint.shader = LinearGradient(0f, h * 0.54f, 0f, h, intArrayOf(0xFF7C2D12.toInt(), 0xFF1E1B4B.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.54f, w, h, paint); paint.shader = null
        paint.color = 0x88FDE047.toInt()
        for (i in 0..7) {
            val rw = (w * 0.28f) * (1f - i * 0.1f) + sin(t * 3f + i) * 10f
            val ry = h * (0.56f + i * 0.05f)
            canvas.drawRoundRect(RectF(sx - rw * 0.5f, ry, sx + rw * 0.5f, ry + 5f), 3f, 3f, paint)
        }
        drawFlyingBirds(canvas, w, h, t, 5, 0xCC1E1B4B.toInt())
    }

    private fun drawMonsoonRain(canvas: Canvas, w: Float, h: Float, t: Float) {
        drawSky(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFF334155.toInt(), 0xFF0F766E.toInt()))
        drawCloud(canvas, w * 0.18f, h * 0.12f, min(w, h) * 0.15f, 0xCC475569.toInt())
        drawCloud(canvas, w * 0.62f, h * 0.10f, min(w, h) * 0.17f, 0xCC334155.toInt())
        // Dark lush wet ground
        paint.color = 0xFF064E3B.toInt()
        canvas.drawRect(0f, h * 0.66f, w, h, paint)
        // Animated slanted raindrops
        stroke.color = 0x88BAE6FD.toInt()
        stroke.strokeWidth = 2.6f
        stroke.strokeCap = Paint.Cap.ROUND
        for (i in 0..42) {
            val rx = ((i * 73f + t * 140f) % (w + 60f)) - 30f
            val ry = ((i * 97f + t * 540f) % (h + 60f)) - 30f
            canvas.drawLine(rx, ry, rx - 10f, ry + 26f, stroke)
        }
        // Subtle water puddle ripples
        stroke.color = 0x55E0F2FE
        stroke.strokeWidth = 2f
        for (i in 0..4) {
            val px = w * (0.16f + i * 0.18f)
            val py = h * (0.76f + (i % 2) * 0.08f)
            val rad = 10f + ((t * 28f + i * 11f) % 28f)
            canvas.drawOval(RectF(px - rad, py - rad * 0.3f, px + rad, py + rad * 0.3f), stroke)
        }
    }

    private fun drawStarryFireflies(canvas: Canvas, w: Float, h: Float, t: Float, beat: Float) {
        drawSky(canvas, w, h, intArrayOf(0xFF020617.toInt(), 0xFF0F172A.toInt(), 0xFF1E1B4B.toInt(), 0xFF064E3B.toInt()))
        // Twinkling stars
        for (i in 0..34) {
            val sx = ((i * 137f) % w)
            val sy = ((i * 89f) % (h * 0.56f))
            val alpha = (110 + (145 * abs(sin(t * 2.2f + i)))).toInt().coerceIn(80, 255)
            paint.color = Color.argb(alpha, 255, 255, 235)
            canvas.drawCircle(sx, sy, 2f + (i % 3), paint)
        }
        // Glowing crescent moon
        val mx = w * 0.80f; val my = h * 0.16f; val mr = min(w, h) * 0.075f
        paint.color = 0xFFFEF08A.toInt(); canvas.drawCircle(mx, my, mr, paint)
        paint.color = 0xFF0F172A.toInt(); canvas.drawCircle(mx - mr * 0.32f, my - mr * 0.12f, mr * 0.88f, paint)
        // Dark meadow + drifting golden fireflies
        paint.color = 0xFF022C22.toInt()
        canvas.drawRect(0f, h * 0.64f, w, h, paint)
        for (i in 0..14) {
            val fx = w * ((i * 0.13f + 0.06f) % 1f) + sin(t * 1.4f + i) * 24f
            val fy = h * (0.45f + (i % 5) * 0.10f) + cos(t * 1.8f + i * 0.8f) * 18f
            val glowR = 14f + beat * 12f
            paint.shader = RadialGradient(fx, fy, glowR, intArrayOf(0xEEFEF08A.toInt(), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
            canvas.drawCircle(fx, fy, glowR, paint); paint.shader = null
            paint.color = 0xFFFFFBEB.toInt(); canvas.drawCircle(fx, fy, 3.5f, paint)
        }
    }

    private fun drawSeaBeach(canvas: Canvas, w: Float, h: Float, t: Float) {
        drawSky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF38BDF8.toInt(), 0xFFBAE6FD.toInt()))
        paint.shader = RadialGradient(w * 0.22f, h * 0.18f, min(w, h) * 0.22f, intArrayOf(0xFFFFFBEB.toInt(), 0x55FDE047, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(w * 0.22f, h * 0.18f, min(w, h) * 0.22f, paint); paint.shader = null
        // Turquoise ocean
        paint.shader = LinearGradient(0f, h * 0.44f, 0f, h * 0.68f, intArrayOf(0xFF0EA5E9.toInt(), 0xFF06B6D4.toInt(), 0xFF14B8A6.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.44f, w, h * 0.70f, paint); paint.shader = null
        // Warm sandy beach
        paint.shader = LinearGradient(0f, h * 0.66f, 0f, h, intArrayOf(0xFFFDE68A.toInt(), 0xFFF59E0B.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.66f, w, h, paint); paint.shader = null
        // Rolling white foam wave line
        val waveShift = sin(t * 2.1f) * 14f
        paint.color = 0xCCFFFFFF.toInt()
        path.reset(); path.moveTo(0f, h * 0.66f + waveShift)
        for (i in 0..8) {
            val wx = i * (w / 8f)
            path.quadTo(wx + w / 16f, h * 0.62f + waveShift + (if (i % 2 == 0) 8f else -8f), wx + w / 8f, h * 0.66f + waveShift)
        }
        path.lineTo(w, h * 0.69f + waveShift); path.lineTo(0f, h * 0.69f + waveShift); path.close()
        canvas.drawPath(path, paint)
        drawPalm(canvas, w * 0.90f, h * 0.74f, min(w, h) * 0.30f, t, 0xFF065F46.toInt())
    }

    private fun drawFlowerGarden(canvas: Canvas, w: Float, h: Float, t: Float) {
        drawSky(canvas, w, h, intArrayOf(0xFF38BDF8.toInt(), 0xFFBAE6FD.toInt(), 0xFFFCE7F3.toInt()))
        drawCloud(canvas, ((w * 0.3f + t * 11f) % (w + 160f)) - 80f, h * 0.14f, min(w, h) * 0.07f)
        // Lush rolling meadow
        paint.shader = LinearGradient(0f, h * 0.50f, 0f, h, intArrayOf(0xFF4ADE80.toInt(), 0xFF16A34A.toInt(), 0xFF14532D.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.50f, w, h, paint); paint.shader = null
        // Colorful blooming swaying flowers
        val petalColors = intArrayOf(0xFFEC4899.toInt(), 0xFFF43F5E.toInt(), 0xFFFACC15.toInt(), 0xFFA855F7.toInt(), 0xFFFB923C.toInt())
        for (i in 0..14) {
            val fx = (w / 14f) * i + 8f
            val baseY = h * (0.76f + (i % 3) * 0.07f)
            val sway = sin(t * 2.5f + i * 0.9f) * 7f
            val topY = baseY - (42f + (i % 3) * 14f)
            stroke.color = 0xFF14532D.toInt(); stroke.strokeWidth = 4f
            canvas.drawLine(fx, baseY, fx + sway, topY, stroke)
            paint.color = petalColors[i % petalColors.size]
            for (p in 0..4) {
                val ang = p * (2.0 * Math.PI / 5.0)
                canvas.drawCircle(fx + sway + (cos(ang) * 9f).toFloat(), topY + (sin(ang) * 9f).toFloat(), 6.5f, paint)
            }
            paint.color = 0xFFFEF08A.toInt(); canvas.drawCircle(fx + sway, topY, 5.5f, paint)
        }
    }

    private fun drawPalm(canvas: Canvas, bx: Float, by: Float, height: Float, t: Float, leafColor: Int) {
        val sway = sin(t * 1.4f) * 7f
        val tx = bx - height * 0.16f + sway; val ty = by - height
        stroke.color = 0xFF451A03.toInt(); stroke.strokeWidth = height * 0.065f; stroke.strokeCap = Paint.Cap.ROUND
        path.reset(); path.moveTo(bx, by); path.quadTo(bx - height * 0.04f, by - height * 0.55f, tx, ty)
        canvas.drawPath(path, stroke)
        stroke.color = leafColor; stroke.strokeWidth = height * 0.045f
        for (i in 0..5) {
            val ang = Math.toRadians(i * 60.0 + sin(t + i) * 5.0)
            canvas.drawLine(tx, ty, tx + (cos(ang) * height * 0.34f).toFloat(), ty + (sin(ang) * height * 0.20f).toFloat() + 12f, stroke)
        }
    }
}
