package com.example.graphics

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
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders a razor-sharp, 4K-style professional Tech YouTube Creator Studio backdrop on Canvas.
 *
 * Includes:
 * - Deep cinema-dark architectural studio room with subtle depth vignette
 * - Acoustic vertical wood-slat panels along left & right studio walls
 * - Center hexagonal sound-diffusion acoustic wall with subtle bevel lighting
 * - Dual flanking RGB vertical LED studio light tubes (cyan / emerald / violet rim glow)
 * - Soft overhead key-light beam & gentle animated volumetric light sweep
 * - Subtle blurred upper bokeh accents & glass shelf tech studio depth cues
 * - Clean perspective dark studio floor fading smoothly into the foreground
 */
object TechStudioBackdropRenderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val rect = RectF()

    fun drawStudioBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        t: Float,
        beat: Float
    ) {
        val safeBeat = beat.coerceIn(0f, 1f)
        val isPortrait = h > w * 1.05f
        val horizonY = if (isPortrait) h * 0.72f else h * 0.68f

        // 1. Deep 4K Cinema-Dark Studio Base Wall
        paint.shader = LinearGradient(
            0f, 0f, w, h,
            intArrayOf(0xFF050811.toInt(), 0xFF0B1324.toInt(), 0xFF060A14.toInt()),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // 2. Overhead Softbox Key-Light Ambient Halo
        paint.shader = RadialGradient(
            w * 0.50f, h * 0.08f, max(w, h) * 0.72f,
            intArrayOf(
                Color.argb(66, 30, 58, 138),
                Color.argb(32, 14, 116, 144),
                Color.argb(0, 5, 8, 17)
            ),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, horizonY + h * 0.08f, paint)
        paint.shader = null

        // 3. Recessed Acoustic Wood-Slat Wall Panels (Left & Right Wings)
        drawAcousticWoodSlats(canvas, w, horizonY, isPortrait)

        // 4. Center Soundproof Hexagonal Acoustic Tile Grid (subtle, 4K precision)
        drawHexAcousticCenterWall(canvas, w, horizonY, isPortrait, t)

        // 5. Subtle Glass Tech Studio Wall Shelf (depth-of-field low-contrast silhouette)
        drawBackgroundTechShelf(canvas, w, horizonY, isPortrait, t)

        // 6. Dual Vertical RGB Studio LED Light Tubes (Cyan left, Emerald/Violet right)
        val tubePulse = 0.78f + 0.22f * safeBeat + 0.08f * sin(t * 1.4f)
        drawVerticalLedTube(
            canvas = canvas,
            x = if (isPortrait) w * 0.055f else w * 0.045f,
            topY = h * 0.09f,
            bottomY = horizonY - h * 0.03f,
            tubeW = (w * 0.0085f).coerceIn(4f, 10f),
            coreColor = 0xFF22D3EE.toInt(),
            glowColor = 0xFF0284C7.toInt(),
            intensity = tubePulse,
            w = w
        )
        drawVerticalLedTube(
            canvas = canvas,
            x = if (isPortrait) w * 0.945f else w * 0.955f,
            topY = h * 0.09f,
            bottomY = horizonY - h * 0.03f,
            tubeW = (w * 0.0085f).coerceIn(4f, 10f),
            coreColor = 0xFFC084FC.toInt(),
            glowColor = 0xFF7C3AED.toInt(),
            intensity = 0.74f + 0.20f * safeBeat + 0.08f * cos(t * 1.2f),
            w = w
        )

        // Top Horizontal Studio Practical RGB Light Bar (thin razor-sharp accent)
        val barTopY = h * 0.025f
        paint.shader = LinearGradient(
            w * 0.14f, barTopY, w * 0.86f, barTopY,
            intArrayOf(
                Color.argb(0, 34, 211, 238),
                Color.argb(185, 34, 211, 238),
                Color.argb(215, 16, 185, 129),
                Color.argb(185, 168, 85, 247),
                Color.argb(0, 168, 85, 247)
            ),
            floatArrayOf(0f, 0.22f, 0.50f, 0.78f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(w * 0.14f, barTopY, w * 0.86f, barTopY + 3.5f, paint)
        paint.shader = null

        // 7. Gentle Animated Volumetric Cinema Light Sweep across back wall
        val sweepPos = ((t * 0.08f) % 1.4f) - 0.2f
        val sweepX = w * sweepPos
        val sweepW = w * 0.28f
        paint.shader = LinearGradient(
            sweepX - sweepW, 0f, sweepX + sweepW, horizonY,
            intArrayOf(
                Color.argb(0, 56, 189, 248),
                Color.argb(24, 56, 189, 248),
                Color.argb(0, 56, 189, 248)
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, horizonY, paint)
        paint.shader = null

        // 8. Studio Horizon Trim Glow + Reflective Dark Slate Floor with Subtle Perspective Lines
        paint.shader = LinearGradient(
            0f, horizonY, 0f, h,
            intArrayOf(0xFF0A111F.toInt(), 0xFF04060C.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, horizonY, w, h, paint)
        paint.shader = null

        // Subtle cyan floor reflection strip right along wall baseboard
        paint.shader = LinearGradient(
            0f, horizonY - 2f, w, horizonY - 2f,
            intArrayOf(
                Color.argb(95, 34, 211, 238),
                Color.argb(140, 16, 185, 129),
                Color.argb(95, 139, 92, 246)
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, horizonY - 1.5f, w, horizonY + 2f, paint)
        paint.shader = null

        // Crisp subtle perspective studio floor grid lines
        strokePaint.color = Color.argb(28, 148, 163, 184)
        strokePaint.strokeWidth = 1.2f
        val vpX = w * 0.5f
        for (i in -5..5) {
            val bottomX = vpX + i * (w * 0.145f)
            canvas.drawLine(vpX + i * (w * 0.042f), horizonY + 2f, bottomX, h, strokePaint)
        }
        val floorH = h - horizonY
        val hSteps = floatArrayOf(0.14f, 0.34f, 0.58f, 0.84f)
        for (frac in hSteps) {
            val gy = horizonY + floorH * frac
            strokePaint.color = Color.argb((26 * (1f - frac * 0.45f)).toInt(), 148, 163, 184)
            canvas.drawLine(0f, gy, w, gy, strokePaint)
        }

        // 9. Subtle Optical Bokeh Lights (soft out-of-focus studio depth, stationary/gentle pulse — NO flying icons!)
        drawSoftStudioBokeh(canvas, w, horizonY, t)

        // 10. Clean Cinema Edge Vignette pulling eye focus tightly to content & host desk
        paint.shader = RadialGradient(
            w * 0.52f, h * 0.44f, max(w, h) * 0.78f,
            intArrayOf(
                Color.argb(0, 0, 0, 0),
                Color.argb(120, 2, 4, 10)
            ),
            floatArrayOf(0.54f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
    }

    private fun drawAcousticWoodSlats(canvas: Canvas, w: Float, horizonY: Float, isPortrait: Boolean) {
        val wingW = if (isPortrait) w * 0.19f else w * 0.22f
        val slatSpacing = (wingW / 9f).coerceAtLeast(10f)
        val slatW = slatSpacing * 0.58f

        // Left recessed slat panel + right recessed slat panel
        val wings = arrayOf(
            0f to wingW,
            (w - wingW) to w
        )
        wings.forEach { (startX, endX) ->
            // Deep dark felt backing behind slats
            paint.color = Color.argb(220, 4, 7, 14)
            canvas.drawRect(startX, 0f, endX, horizonY, paint)

            var x = startX + slatSpacing * 0.25f
            while (x + slatW <= endX) {
                paint.shader = LinearGradient(
                    x, 0f, x + slatW, 0f,
                    intArrayOf(0xFF1A1412.toInt(), 0xFF332621.toInt(), 0xFF140F0E.toInt()),
                    floatArrayOf(0f, 0.38f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(x, 0f, x + slatW, horizonY, paint)
                paint.shader = null

                // Subtle rim edge highlight for 4K architectural depth
                paint.color = Color.argb(38, 251, 191, 36)
                canvas.drawRect(x + slatW - 1.2f, 0f, x + slatW, horizonY, paint)
                x += slatSpacing
            }

            // Inner vertical frame molding separating slat wing from center wall
            paint.color = Color.argb(115, 30, 41, 59)
            val borderX = if (startX == 0f) endX - 3f else startX
            canvas.drawRect(borderX, 0f, borderX + 3f, horizonY, paint)
        }
    }

    private fun drawHexAcousticCenterWall(canvas: Canvas, w: Float, horizonY: Float, isPortrait: Boolean, t: Float) {
        val leftBound = if (isPortrait) w * 0.20f else w * 0.23f
        val rightBound = if (isPortrait) w * 0.80f else w * 0.77f
        val hexR = (min(w, horizonY) * if (isPortrait) 0.068f else 0.075f).coerceIn(24f, 62f)
        val dx = hexR * 1.72f
        val dy = hexR * 1.50f

        canvas.save()
        canvas.clipRect(leftBound, 0f, rightBound, horizonY)
        strokePaint.strokeWidth = 1.4f

        var row = 0
        var cy = hexR * 0.6f
        while (cy - hexR < horizonY) {
            val offsetX = if (row % 2 == 1) dx * 0.5f else 0f
            var cx = leftBound + offsetX
            while (cx - hexR < rightBound) {
                buildHexPath(path, cx, cy, hexR * 0.88f)
                val shade = (sin(cx * 0.015f + cy * 0.012f + t * 0.45f) * 0.5f + 0.5f)
                paint.color = Color.argb((14 + (shade * 16).toInt()), 30, 58, 108)
                canvas.drawPath(path, paint)

                strokePaint.color = Color.argb((26 + (shade * 22).toInt()), 56, 189, 248)
                canvas.drawPath(path, strokePaint)
                cx += dx
            }
            cy += dy
            row++
        }
        canvas.restore()
    }

    private fun drawBackgroundTechShelf(canvas: Canvas, w: Float, horizonY: Float, isPortrait: Boolean, t: Float) {
        val shelfY = if (isPortrait) horizonY * 0.34f else horizonY * 0.42f
        val shelfLeft = if (isPortrait) w * 0.26f else w * 0.32f
        val shelfRight = if (isPortrait) w * 0.74f else w * 0.68f
        val shelfW = shelfRight - shelfLeft

        // Shelf plank (subtle low-contrast studio background depth)
        paint.color = Color.argb(145, 15, 23, 42)
        rect.set(shelfLeft, shelfY, shelfRight, shelfY + 6f)
        canvas.drawRoundRect(rect, 3f, 3f, paint)
        paint.color = Color.argb(65, 56, 189, 248)
        canvas.drawRect(shelfLeft + 8f, shelfY + 6f, shelfRight - 8f, shelfY + 8f, paint)

        // Subtle miniature glowing RGB accent cube / studio lamp on shelf
        val lampX = shelfLeft + shelfW * 0.14f
        paint.color = Color.argb(135, 30, 41, 59)
        rect.set(lampX - 10f, shelfY - 26f, lampX + 10f, shelfY)
        canvas.drawRoundRect(rect, 4f, 4f, paint)
        paint.shader = RadialGradient(
            lampX, shelfY - 18f, 24f,
            intArrayOf(Color.argb(72, 251, 191, 36), Color.argb(0, 251, 191, 36)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(lampX, shelfY - 18f, 24f, paint)
        paint.shader = null

        // Subtle vertical monitor/audio bar indicator on shelf right
        val eqBaseX = shelfRight - shelfW * 0.18f
        for (i in 0..3) {
            val bh = (10f + 10f * abs(sin(t * 1.4f + i * 0.9f)))
            paint.color = Color.argb(65, 34, 211, 238)
            rect.set(eqBaseX + i * 8f, shelfY - bh, eqBaseX + i * 8f + 5f, shelfY)
            canvas.drawRoundRect(rect, 2f, 2f, paint)
        }
    }

    private fun drawVerticalLedTube(
        canvas: Canvas,
        x: Float,
        topY: Float,
        bottomY: Float,
        tubeW: Float,
        coreColor: Int,
        glowColor: Int,
        intensity: Float,
        w: Float
    ) {
        val glowSpread = w * 0.14f
        val midY = (topY + bottomY) * 0.5f
        val alpha = (85f * intensity).toInt().coerceIn(40, 125)

        // Wide volumetric wall wash glow
        paint.shader = RadialGradient(
            x, midY, glowSpread,
            intArrayOf(
                Color.argb(alpha, Color.red(glowColor), Color.green(glowColor), Color.blue(glowColor)),
                Color.argb(0, Color.red(glowColor), Color.green(glowColor), Color.blue(glowColor))
            ),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(x - glowSpread, topY - glowSpread * 0.25f, x + glowSpread, bottomY + glowSpread * 0.25f, paint)
        paint.shader = null

        // Sleek black stand tube caps
        paint.color = 0xFF0F172A.toInt()
        rect.set(x - tubeW * 0.85f, topY - 4f, x + tubeW * 0.85f, bottomY + 4f)
        canvas.drawRoundRect(rect, tubeW, tubeW, paint)

        // Crisp glowing neon tube core
        paint.color = Color.argb((225 * intensity).toInt().coerceIn(160, 255), Color.red(coreColor), Color.green(coreColor), Color.blue(coreColor))
        rect.set(x - tubeW * 0.45f, topY, x + tubeW * 0.45f, bottomY)
        canvas.drawRoundRect(rect, tubeW * 0.5f, tubeW * 0.5f, paint)

        // Bright white filament center line
        paint.color = Color.argb(215, 255, 255, 255)
        rect.set(x - tubeW * 0.16f, topY + 6f, x + tubeW * 0.16f, bottomY - 6f)
        canvas.drawRoundRect(rect, tubeW * 0.2f, tubeW * 0.2f, paint)
    }

    private fun drawSoftStudioBokeh(canvas: Canvas, w: Float, horizonY: Float, t: Float) {
        val spots = arrayOf(
            floatArrayOf(0.26f, 0.20f, 0.045f, 0f),
            floatArrayOf(0.76f, 0.24f, 0.055f, 1f),
            floatArrayOf(0.38f, 0.60f, 0.038f, 2f),
            floatArrayOf(0.66f, 0.56f, 0.042f, 0f)
        )
        spots.forEach { sp ->
            val bx = w * sp[0]
            val by = horizonY * sp[1]
            val br = min(w, horizonY) * sp[2] * (0.94f + 0.06f * sin(t * 0.9f + sp[3] * 1.7f))
            val color = when (sp[3].toInt()) {
                0 -> Color.argb(28, 34, 211, 238)
                1 -> Color.argb(24, 168, 85, 247)
                else -> Color.argb(24, 16, 185, 129)
            }
            paint.shader = RadialGradient(
                bx, by, br,
                intArrayOf(color, Color.argb(0, 0, 0, 0)),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(bx, by, br, paint)
            paint.shader = null
        }
    }

    private fun buildHexPath(out: Path, cx: Float, cy: Float, r: Float) {
        out.reset()
        for (i in 0 until 6) {
            val angle = Math.toRadians((60 * i - 30).toDouble())
            val px = (cx + r * cos(angle)).toFloat()
            val py = (cy + r * sin(angle)).toFloat()
            if (i == 0) out.moveTo(px, py) else out.lineTo(px, py)
        }
        out.close()
    }
}
