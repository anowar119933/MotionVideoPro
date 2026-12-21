package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import com.example.R
import java.util.ArrayDeque
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders the user's real photo (`R.drawable.host_creator_photo`) as a clean transparent-cutout
 * Tech-Creator Host anchored flush to the very bottom-left corner of the video canvas.
 *
 * Updates per user request:
 * - NO lip-sync / mouth animation (original mouth stays 100% untouched).
 * - Natural periodic eye blinking + smooth breathing, head tilt & body sway.
 * - Larger photo anchored tightly at the bottom-left corner.
 * - Lower studio desk with a prominent laptop sitting on top of the desk.
 * - Desk front nameplate clearly displaying: "মো: আনোয়ার বকসী" and "WhatsApp: 01601188166".
 * - Animated waving/explaining/pointing hands gesturing toward the right-side scripts & slides.
 */
class CreatorDeskHostRenderer(private val context: Context) {

    private var cutoutBitmap: Bitmap? = null
    private var loadAttempted = false

    private val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rect = RectF()
    private val srcRect = Rect()
    private val dstRect = RectF()

    private companion object {
        // Photo eye landmark ratios measured directly on host_creator_photo.jpg after 2.2% frame crop
        const val LEFT_EYE_X = 0.422f
        const val RIGHT_EYE_X = 0.572f
        const val EYE_Y = 0.298f
        const val EYE_RX = 0.036f
        const val EYE_RY = 0.017f

        const val POLO_DARK = 0xFF0A3A31.toInt()
        const val POLO_BASE = 0xFF0F5246.toInt()
        const val POLO_LIGHT = 0xFF186E5E.toInt()

        const val SKIN_BASE = 0xFFC68862.toInt()
        const val SKIN_SHADOW = 0xFF9F6543.toInt()
        const val SKIN_HIGHLIGHT = 0xFFD99E78.toInt()

        const val HOST_NAME_BN = "মো: আনোয়ার বকসী"
        const val HOST_WHATSAPP = "WhatsApp: 01601188166"
    }

    /**
     * Returns the bounding box of the larger bottom-left creator desk host anchored flush to the
     * left edge and right down to `bottomY` so right-side scripts/slides never overlap.
     */
    fun getHostBounds(width: Float, height: Float, bottomY: Float, isPortrait: Boolean): RectF {
        val hostW = if (isPortrait) (width * 0.475f).coerceIn(210f, 540f) else (width * 0.31f).coerceIn(250f, 610f)
        val hostH = if (isPortrait) (height * 0.335f).coerceIn(280f, 660f) else (height * 0.59f).coerceIn(290f, 670f)
        val bottom = bottomY.coerceAtMost(height)
        return RectF(0f, (bottom - hostH).coerceAtLeast(height * 0.26f), hostW, bottom)
    }

    fun drawHostAtDesk(
        canvas: Canvas,
        width: Float,
        height: Float,
        bottomY: Float,
        isPortrait: Boolean,
        bengaliTypeface: Typeface,
        globalTimeSec: Float,
        beatLevel: Float
    ) {
        ensureCutoutLoaded()
        val bounds = getHostBounds(width, height, bottomY, isPortrait)
        val bx = bounds.left // 0f — flush to the very left corner
        val by = bounds.top
        val bw = bounds.width()
        val bh = bounds.height()
        val cx = bx + bw * 0.43f
        // Lower desk surface so much more of the host's portrait sits cleanly above the desk
        val deskTopY = by + bh * 0.80f
        val deskBottomY = bounds.bottom
        val safeBeat = beatLevel.coerceIn(0f, 1f)

        // Natural periodic eye blink (~every 3.4s)
        val blinkPhase = globalTimeSec % 3.4f
        val blink = when {
            blinkPhase in 2.85f..2.94f -> (blinkPhase - 2.85f) / 0.09f
            blinkPhase in 2.94f..3.03f -> 1f - (blinkPhase - 2.94f) / 0.09f
            else -> 0f
        }.coerceIn(0f, 1f)

        // Natural breathing, gentle head tilt & subtle body sway (NO lip-sync / mouth remains original)
        val bobY = sin(globalTimeSec * 2.15f) * (bh * 0.0085f) + sin(globalTimeSec * 1.1f) * (bh * 0.0045f)
        val leanDeg = sin(globalTimeSec * 1.35f) * 2.2f + sin(globalTimeSec * 2.65f) * 0.85f
        val breathScale = 1.0f + sin(globalTimeSec * 2.0f) * 0.015f

        canvas.save()
        canvas.clipRect(0f, (by - bh * 0.14f).coerceAtLeast(0f), (bx + bw * 1.16f).coerceAtMost(width), deskBottomY + 2f)

        // 1. Soft studio RGB backlight halo pulsing gently
        drawStudioHalo(canvas, cx, by + bh * 0.44f, bw * 0.64f, safeBeat, globalTimeSec)

        // 2. Subtle dark ergonomic studio chair backrest behind the host
        drawChairBackrest(canvas, cx, by + bh * 0.40f, bw * 0.58f, deskTopY - by)

        // 3. Back gesturing/waving arm (viewer's left side)
        drawGesturingArms(
            canvas = canvas,
            cx = cx,
            shoulderY = by + bh * 0.52f + bobY,
            bw = bw,
            bh = bh,
            deskTopY = deskTopY,
            globalTimeSec = globalTimeSec,
            beat = safeBeat,
            drawLeftOnly = true
        )

        // 4. Larger real user photo cutout anchored low & left — mouth completely untouched!
        val bmp = cutoutBitmap
        val imgAspect = if (bmp != null && bmp.height > 0) bmp.width.toFloat() / bmp.height.toFloat() else 0.90f
        val hostHeight = bh * 0.88f
        val hostWidth = hostHeight * imgAspect
        val drawW = hostWidth.coerceAtMost(bw * 0.98f)
        val drawH = drawW / imgAspect
        val imgLeft = (cx - drawW * 0.5f).coerceAtLeast(0f)
        val imgBottom = deskTopY + bh * 0.12f + bobY
        val imgTop = imgBottom - drawH

        canvas.save()
        canvas.translate(cx, imgBottom)
        canvas.rotate(leanDeg)
        canvas.scale(breathScale, 1f + (breathScale - 1f) * 0.7f)
        canvas.translate(-cx, -imgBottom)

        if (bmp != null) {
            srcRect.set(0, 0, bmp.width, bmp.height)
            dstRect.set(imgLeft, imgTop, imgLeft + drawW, imgBottom)
            // Soft cyan rim glow separating portrait cleanly from any background
            paint.color = Color.argb(95, 6, 182, 212)
            canvas.save()
            canvas.translate(-2.5f, 1f)
            paint.alpha = 50
            canvas.drawBitmap(bmp, srcRect, dstRect, paint)
            paint.alpha = 255
            canvas.restore()
            canvas.drawBitmap(bmp, srcRect, dstRect, bmpPaint)

            // Only natural eye blinking — ZERO lip-sync or mouth modification!
            drawEyeBlinkOverlay(canvas, imgLeft, imgTop, drawW, drawH, blink)
        } else {
            drawFallbackPortrait(canvas, cx, imgTop + drawH * 0.35f, drawW * 0.32f, blink)
        }
        canvas.restore()

        // 5. Right gesturing/explaining hand pointing smoothly toward the right-side scripts/slides
        drawGesturingArms(
            canvas = canvas,
            cx = cx,
            shoulderY = by + bh * 0.52f + bobY,
            bw = bw,
            bh = bh,
            deskTopY = deskTopY,
            globalTimeSec = globalTimeSec,
            beat = safeBeat,
            drawLeftOnly = false
        )

        // 6. Lower Foreground Tech Desk + Prominent Laptop on Top + Boom Mic + Nameplate
        drawTechStudioDesk(
            canvas = canvas,
            bx = bx,
            bw = bw,
            deskTopY = deskTopY,
            deskBottomY = deskBottomY,
            bengaliTypeface = bengaliTypeface,
            beat = safeBeat,
            t = globalTimeSec
        )

        canvas.restore()
    }

    private fun drawStudioHalo(canvas: Canvas, cx: Float, cy: Float, radius: Float, beat: Float, t: Float) {
        val pulseR = radius * (0.94f + 0.10f * beat + 0.04f * sin(t * 2.1f))
        paint.shader = RadialGradient(
            cx - radius * 0.12f, cy - radius * 0.1f, pulseR,
            intArrayOf(
                Color.argb((120 + (beat * 45).toInt()).coerceAtMost(180), 14, 165, 233),
                Color.argb(58, 99, 102, 241),
                Color.argb(0, 15, 23, 42)
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, pulseR, paint)
        paint.shader = null

        val rimR = radius * 0.62f
        paint.shader = RadialGradient(
            cx + radius * 0.25f, cy + radius * 0.05f, rimR,
            intArrayOf(Color.argb(72, 16, 185, 129), Color.argb(0, 16, 185, 129)),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx + radius * 0.2f, cy, rimR, paint)
        paint.shader = null
    }

    private fun drawChairBackrest(canvas: Canvas, cx: Float, topY: Float, w: Float, h: Float) {
        val cw = w * 0.66f
        rect.set(cx - cw * 0.5f, topY - h * 0.04f, cx + cw * 0.5f, topY + h * 0.72f)
        paint.shader = LinearGradient(
            rect.left, rect.top, rect.right, rect.bottom,
            intArrayOf(0xFF1F2937.toInt(), 0xFF0F172A.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(rect, cw * 0.24f, cw * 0.24f, paint)
        paint.shader = null

        strokePaint.color = Color.argb(120, 16, 185, 129)
        strokePaint.strokeWidth = max(1.6f, w * 0.008f)
        rect.inset(cw * 0.06f, cw * 0.06f)
        canvas.drawRoundRect(rect, cw * 0.20f, cw * 0.20f, strokePaint)
    }

    private fun drawEyeBlinkOverlay(
        canvas: Canvas,
        imgLeft: Float,
        imgTop: Float,
        drawW: Float,
        drawH: Float,
        blink: Float
    ) {
        if (blink <= 0.04f) return
        val rx = drawW * EYE_RX
        val ry = drawH * EYE_RY * (0.35f + 0.85f * blink)
        val eyeY = imgTop + drawH * EYE_Y

        listOf(LEFT_EYE_X, RIGHT_EYE_X).forEach { exRatio ->
            val ex = imgLeft + drawW * exRatio
            paint.color = SKIN_BASE
            paint.alpha = (238f * blink).toInt().coerceIn(0, 240)
            rect.set(ex - rx, eyeY - ry * 0.95f, ex + rx, eyeY + ry * 0.68f)
            canvas.drawOval(rect, paint)
            paint.alpha = 255

            if (blink > 0.35f) {
                strokePaint.color = Color.argb((215f * blink).toInt().coerceIn(0, 225), 20, 16, 14)
                strokePaint.strokeWidth = max(1.5f, drawW * 0.0085f)
                strokePaint.strokeCap = Paint.Cap.ROUND
                path.reset()
                path.moveTo(ex - rx * 0.88f, eyeY + ry * 0.1f)
                path.quadTo(ex, eyeY + ry * 0.65f, ex + rx * 0.88f, eyeY + ry * 0.1f)
                canvas.drawPath(path, strokePaint)
            }
        }
    }

    private fun drawGesturingArms(
        canvas: Canvas,
        cx: Float,
        shoulderY: Float,
        bw: Float,
        bh: Float,
        deskTopY: Float,
        globalTimeSec: Float,
        beat: Float,
        drawLeftOnly: Boolean
    ) {
        val armScale = min(bw, bh)
        val energy = 0.65f + 0.45f * beat

        if (drawLeftOnly) {
            val waveAngle = sin(globalTimeSec * 4.0f) * 14f * energy
            val elbowX = (cx - bw * 0.35f).coerceAtLeast(bw * 0.04f)
            val elbowY = deskTopY - bh * 0.03f
            val handX = (cx - bw * 0.25f).coerceAtLeast(bw * 0.08f) + sin(globalTimeSec * 2.9f) * bw * 0.032f * energy
            val handY = deskTopY - bh * 0.19f - abs(sin(globalTimeSec * 4.0f)) * bh * 0.045f * energy

            drawArmSegment(canvas, cx - bw * 0.28f, shoulderY + bh * 0.04f, elbowX, elbowY, armScale * 0.138f, POLO_DARK, POLO_BASE)
            drawArmSegment(canvas, elbowX, elbowY, handX, handY, armScale * 0.10f, SKIN_SHADOW, SKIN_BASE)
            drawAnimatedHand(
                canvas = canvas,
                wx = handX,
                wy = handY,
                size = armScale * 0.125f,
                angleDeg = -24f + waveAngle,
                isPointingRight = false,
                spread = 0.65f + 0.28f * abs(sin(globalTimeSec * 3.5f))
            )
        } else {
            val cycle = (globalTimeSec % 8f) / 8f
            val pointingMode = cycle in 0.45f..0.82f
            val swingX = sin(globalTimeSec * 3.4f) * bw * 0.042f * energy
            val swingY = sin(globalTimeSec * 4.8f) * bh * 0.038f * energy

            val elbowX = cx + bw * 0.34f
            val elbowY = deskTopY - bh * 0.02f
            val handX = if (pointingMode) cx + bw * 0.49f + swingX * 0.55f else cx + bw * 0.41f + swingX
            val handY = if (pointingMode) deskTopY - bh * 0.30f + swingY * 0.5f else deskTopY - bh * 0.23f - abs(sin(globalTimeSec * 3.8f)) * bh * 0.04f * energy + swingY * 0.4f

            drawArmSegment(canvas, cx + bw * 0.28f, shoulderY + bh * 0.04f, elbowX, elbowY, armScale * 0.135f, POLO_BASE, POLO_LIGHT)
            paint.color = POLO_DARK
            canvas.drawCircle(
                elbowX + (handX - elbowX) * 0.16f,
                elbowY + (handY - elbowY) * 0.16f,
                armScale * 0.07f,
                paint
            )
            drawArmSegment(canvas, elbowX, elbowY, handX, handY, armScale * 0.098f, SKIN_BASE, SKIN_HIGHLIGHT)
            val handAngle = if (pointingMode) 56f + sin(globalTimeSec * 4.6f) * 8f else 24f + sin(globalTimeSec * 5.0f) * 18f * energy
            drawAnimatedHand(
                canvas = canvas,
                wx = handX,
                wy = handY,
                size = armScale * 0.128f,
                angleDeg = handAngle,
                isPointingRight = pointingMode,
                spread = 0.72f + 0.22f * sin(globalTimeSec * 4.3f)
            )
        }
    }

    private fun drawArmSegment(
        canvas: Canvas,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        thickness: Float,
        colorA: Int,
        colorB: Int
    ) {
        strokePaint.shader = LinearGradient(x1, y1, x2, y2, colorA, colorB, Shader.TileMode.CLAMP)
        strokePaint.strokeWidth = thickness
        strokePaint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(x1, y1, x2, y2, strokePaint)
        strokePaint.shader = null
    }

    private fun drawAnimatedHand(
        canvas: Canvas,
        wx: Float,
        wy: Float,
        size: Float,
        angleDeg: Float,
        isPointingRight: Boolean,
        spread: Float
    ) {
        canvas.save()
        canvas.translate(wx, wy)
        canvas.rotate(angleDeg)

        paint.shader = RadialGradient(
            -size * 0.08f, -size * 0.18f, size * 0.55f,
            intArrayOf(SKIN_HIGHLIGHT, SKIN_BASE, SKIN_SHADOW),
            floatArrayOf(0f, 0.65f, 1f),
            Shader.TileMode.CLAMP
        )
        rect.set(-size * 0.30f, -size * 0.52f, size * 0.30f, size * 0.10f)
        canvas.drawRoundRect(rect, size * 0.24f, size * 0.24f, paint)
        paint.shader = null

        strokePaint.color = SKIN_BASE
        strokePaint.strokeCap = Paint.Cap.ROUND

        if (isPointingRight) {
            strokePaint.strokeWidth = size * 0.15f
            canvas.drawLine(size * 0.10f, -size * 0.36f, size * 0.14f, -size * 1.04f, strokePaint)
            strokePaint.color = SKIN_SHADOW
            strokePaint.strokeWidth = size * 0.135f
            canvas.drawLine(-size * 0.03f, -size * 0.38f, -size * 0.03f, -size * 0.62f, strokePaint)
            canvas.drawLine(-size * 0.15f, -size * 0.34f, -size * 0.15f, -size * 0.55f, strokePaint)
            canvas.drawLine(-size * 0.26f, -size * 0.28f, -size * 0.26f, -size * 0.46f, strokePaint)
        } else {
            val sp = spread.coerceIn(0.4f, 1.05f)
            strokePaint.strokeWidth = size * 0.13f
            canvas.drawLine(-size * 0.21f, -size * 0.38f, -size * (0.28f + 0.12f * sp), -size * 0.78f, strokePaint)
            canvas.drawLine(-size * 0.07f, -size * 0.44f, -size * (0.09f + 0.04f * sp), -size * 0.96f, strokePaint)
            canvas.drawLine(size * 0.07f, -size * 0.44f, size * (0.09f + 0.04f * sp), -size * 0.93f, strokePaint)
            canvas.drawLine(size * 0.20f, -size * 0.36f, size * (0.26f + 0.10f * sp), -size * 0.76f, strokePaint)
        }

        strokePaint.color = SKIN_HIGHLIGHT
        strokePaint.strokeWidth = size * 0.15f
        canvas.drawLine(size * 0.26f, -size * 0.12f, size * 0.48f, -size * 0.40f, strokePaint)

        canvas.restore()
    }

    private fun drawTechStudioDesk(
        canvas: Canvas,
        bx: Float,
        bw: Float,
        deskTopY: Float,
        deskBottomY: Float,
        bengaliTypeface: Typeface,
        beat: Float,
        t: Float
    ) {
        val deskRight = bx + bw * 1.08f
        val deskW = deskRight - bx
        val deskH = (deskBottomY - deskTopY).coerceAtLeast(48f)
        val topLipH = (deskH * 0.16f).coerceIn(7f, 16f)

        // Desk top surface (modern beveled dark slate-walnut tech finish)
        paint.shader = LinearGradient(
            bx, deskTopY, deskRight, deskTopY + topLipH,
            intArrayOf(0xFF1E293B.toInt(), 0xFF334155.toInt(), 0xFF0F172A.toInt()),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        path.reset()
        path.moveTo(bx, deskTopY)
        path.lineTo(deskRight - bw * 0.06f, deskTopY)
        path.lineTo(deskRight, deskTopY + topLipH)
        path.lineTo(bx, deskTopY + topLipH)
        path.close()
        canvas.drawPath(path, paint)
        paint.shader = null

        // Desk front fascia panel (deep navy-black so white/gold nameplate pops crisply)
        paint.shader = LinearGradient(
            bx, deskTopY + topLipH, bx, deskBottomY,
            intArrayOf(0xFF0F172A.toInt(), 0xFF05080F.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(bx, deskTopY + topLipH, deskRight, deskBottomY, paint)
        paint.shader = null

        // Glowing cyan-emerald-violet LED trim strip along desk edge
        val stripAlpha = (165 + (beat * 85).toInt()).coerceIn(155, 255)
        paint.shader = LinearGradient(
            bx, deskTopY, deskRight, deskTopY,
            intArrayOf(
                Color.argb(stripAlpha, 16, 185, 129),
                Color.argb(stripAlpha, 34, 211, 238),
                Color.argb(stripAlpha, 139, 92, 246)
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(bx, deskTopY + topLipH - 2.5f, deskRight, deskTopY + topLipH + 1.5f, paint)
        paint.shader = null

        // --- Prominent Laptop Sitting Clearly ON TOP of the Desk ---
        val lapW = bw * 0.36f
        val lapH = deskH * 0.96f
        val lapLeft = bx + bw * 0.58f
        val lapRight = lapLeft + lapW
        val lapTop = deskTopY - lapH * 0.84f

        // Soft blue glow cast onto desk surface from laptop
        paint.shader = RadialGradient(
            (lapLeft + lapRight) * 0.5f, deskTopY, lapW * 0.72f,
            intArrayOf(Color.argb(115, 56, 189, 248), Color.argb(0, 56, 189, 248)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawOval(lapLeft - lapW * 0.16f, deskTopY - lapW * 0.18f, lapRight + lapW * 0.16f, deskTopY + lapW * 0.2f, paint)
        paint.shader = null

        // Laptop outer lid chassis (aluminum dark-silver rim)
        paint.shader = LinearGradient(
            lapLeft, lapTop, lapRight, deskTopY,
            intArrayOf(0xFF1E293B.toInt(), 0xFF0F172A.toInt(), 0xFF1E293B.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        path.reset()
        path.moveTo(lapLeft + lapW * 0.08f, lapTop)
        path.lineTo(lapRight, lapTop + lapH * 0.04f)
        path.lineTo(lapRight - lapW * 0.05f, deskTopY + topLipH * 0.30f)
        path.lineTo(lapLeft, deskTopY + topLipH * 0.25f)
        path.close()
        canvas.drawPath(path, paint)
        paint.shader = null

        strokePaint.color = 0xFF38BDF8.toInt()
        strokePaint.strokeWidth = max(1.8f, bw * 0.0055f)
        canvas.drawPath(path, strokePaint)

        // Glowing tech logo emblem on back of laptop lid (pulsing gently)
        val logoCx = (lapLeft + lapRight) * 0.51f
        val logoCy = (lapTop + deskTopY) * 0.49f
        val glowAlpha = (165 + 75 * sin(t * 2.6f)).toInt().coerceIn(115, 245)
        paint.color = Color.argb(glowAlpha, 34, 211, 238)
        canvas.drawCircle(logoCx, logoCy, lapW * 0.105f, paint)
        paint.color = Color.argb(235, 224, 242, 254)
        canvas.drawCircle(logoCx, logoCy, lapW * 0.052f, paint)

        // Thin animated indicator bar on laptop bottom edge
        paint.color = Color.argb(220, 16, 185, 129)
        canvas.drawLine(lapLeft + lapW * 0.18f, deskTopY + topLipH * 0.08f, lapRight - lapW * 0.22f, deskTopY + topLipH * 0.12f, strokePaint)

        // Laptop sleek metallic base slab resting on desk
        paint.shader = LinearGradient(
            lapLeft - lapW * 0.10f, deskTopY, lapRight, deskTopY + topLipH * 0.58f,
            intArrayOf(0xFF94A3B8.toInt(), 0xFF475569.toInt(), 0xFF1E293B.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        rect.set(lapLeft - lapW * 0.10f, deskTopY + topLipH * 0.16f, lapRight + lapW * 0.01f, deskTopY + topLipH * 0.58f)
        canvas.drawRoundRect(rect, 5f, 5f, paint)
        paint.shader = null

        // --- Broadcast Condenser Microphone on Boom Arm (left edge) ---
        val armPivotX = bx + bw * 0.03f
        val armPivotY = deskTopY + topLipH * 0.1f
        val armElbowX = bx + bw * 0.10f
        val armElbowY = deskTopY - deskH * 1.45f
        val micX = bx + bw * 0.22f
        val micY = deskTopY - deskH * 0.90f

        strokePaint.color = 0xFF1E293B.toInt()
        strokePaint.strokeWidth = max(4.5f, bw * 0.018f)
        strokePaint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(armPivotX, armPivotY, armElbowX, armElbowY, strokePaint)
        canvas.drawLine(armElbowX, armElbowY, micX, micY, strokePaint)

        strokePaint.color = 0xFF64748B.toInt()
        strokePaint.strokeWidth = max(1.8f, bw * 0.007f)
        canvas.drawLine(armPivotX, armPivotY, armElbowX, armElbowY, strokePaint)
        canvas.drawLine(armElbowX, armElbowY, micX, micY, strokePaint)

        paint.color = 0xFF334155.toInt()
        canvas.drawCircle(armElbowX, armElbowY, max(3.5f, bw * 0.014f), paint)

        val micW = (bw * 0.062f).coerceIn(12f, 26f)
        val micH = micW * 2.1f
        canvas.save()
        canvas.translate(micX, micY)
        canvas.rotate(34f)
        paint.shader = LinearGradient(
            -micW * 0.5f, 0f, micW * 0.5f, 0f,
            intArrayOf(0xFF0F172A.toInt(), 0xFF334155.toInt(), 0xFF090D16.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        rect.set(-micW * 0.5f, -micH * 0.45f, micW * 0.5f, micH * 0.55f)
        canvas.drawRoundRect(rect, micW * 0.45f, micW * 0.45f, paint)
        paint.shader = null
        paint.color = 0xFF475569.toInt()
        rect.set(-micW * 0.44f, -micH * 0.44f, micW * 0.44f, micH * 0.08f)
        canvas.drawRoundRect(rect, micW * 0.42f, micW * 0.42f, paint)
        paint.color = Color.argb((190 + 65 * beat).toInt().coerceAtMost(255), 34, 197, 94)
        canvas.drawCircle(0f, micH * 0.28f, micW * 0.14f, paint)
        canvas.restore()

        // --- Front Desk Nameplate Card: "মো: আনোয়ার বকসী" + "WhatsApp: 01601188166" ---
        val plateMarginX = deskW * 0.045f
        val plateTop = deskTopY + topLipH + deskH * 0.08f
        val plateBottom = deskBottomY - deskH * 0.08f
        val plateLeft = bx + plateMarginX
        val plateRight = deskRight - plateMarginX
        val plateW = (plateRight - plateLeft).coerceAtLeast(100f)
        val plateH = (plateBottom - plateTop).coerceAtLeast(36f)

        // Sleek brushed dark-gold bordered desk nameplate
        rect.set(plateLeft, plateTop, plateRight, plateBottom)
        paint.shader = LinearGradient(
            plateLeft, plateTop, plateRight, plateBottom,
            intArrayOf(0xFF0B1120.toInt(), 0xFF132238.toInt(), 0xFF0B1120.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        val cornerR = (plateH * 0.18f).coerceIn(8f, 16f)
        canvas.drawRoundRect(rect, cornerR, cornerR, paint)
        paint.shader = null

        strokePaint.shader = LinearGradient(
            plateLeft, plateTop, plateRight, plateBottom,
            intArrayOf(0xFFF59E0B.toInt(), 0xFF22D3EE.toInt(), 0xFF10B981.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        strokePaint.strokeWidth = max(2f, deskW * 0.005f)
        canvas.drawRoundRect(rect, cornerR, cornerR, strokePaint)
        strokePaint.shader = null

        val plateCx = (plateLeft + plateRight) * 0.5f

        // Line 1: মো: আনোয়ার বকসী (Bold Bengali using bundled typeface!)
        textPaint.typeface = Typeface.create(bengaliTypeface, Typeface.BOLD)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = 0xFFFFFBEB.toInt()
        textPaint.setShadowLayer(4f, 0f, 1.5f, Color.argb(210, 0, 0, 0))
        val targetNameSize = (plateH * 0.36f).coerceIn(13f, 44f)
        textPaint.textSize = fitTextSize(textPaint, HOST_NAME_BN, plateW * 0.90f, targetNameSize)
        val nameFm = textPaint.fontMetrics
        val nameCenterY = plateTop + plateH * 0.36f - (nameFm.ascent + nameFm.descent) * 0.5f
        canvas.drawText(HOST_NAME_BN, plateCx, nameCenterY, textPaint)

        // Line 2: WhatsApp: 01601188166 (with crisp WhatsApp green phone dot badge!)
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.color = 0xFF4ADE80.toInt()
        val targetWaSize = (plateH * 0.27f).coerceIn(10f, 32f)
        textPaint.textSize = fitTextSize(textPaint, HOST_WHATSAPP, plateW * 0.80f, targetWaSize)
        val waTextW = textPaint.measureText(HOST_WHATSAPP)
        val waFm = textPaint.fontMetrics
        val waMidY = plateTop + plateH * 0.73f
        val waTextY = waMidY - (waFm.ascent + waFm.descent) * 0.5f
        val dotR = (plateH * 0.115f).coerceIn(5f, 12f)
        val gap = dotR * 0.9f
        val totalWaRowW = dotR * 2f + gap + waTextW
        val waStartX = plateCx - totalWaRowW * 0.5f

        // Green WhatsApp badge dot
        textPaint.clearShadowLayer()
        paint.color = 0xFF22C55E.toInt()
        canvas.drawCircle(waStartX + dotR, waMidY, dotR, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(waStartX + dotR, waMidY, dotR * 0.42f, paint)

        // Number text
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.setShadowLayer(3f, 0f, 1f, Color.argb(200, 0, 0, 0))
        canvas.drawText(HOST_WHATSAPP, waStartX + dotR * 2f + gap, waTextY, textPaint)
        textPaint.clearShadowLayer()
    }

    private fun fitTextSize(tp: TextPaint, text: String, maxWidth: Float, startSize: Float): Float {
        var sz = startSize
        tp.textSize = sz
        while (sz > 9f && tp.measureText(text) > maxWidth) {
            sz -= 1f
            tp.textSize = sz
        }
        return sz
    }

    private fun drawFallbackPortrait(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        blink: Float
    ) {
        paint.color = POLO_BASE
        rect.set(cx - r * 1.35f, cy + r * 0.7f, cx + r * 1.35f, cy + r * 2.8f)
        canvas.drawRoundRect(rect, r * 0.7f, r * 0.7f, paint)
        paint.color = SKIN_BASE
        canvas.drawCircle(cx, cy, r * 0.75f, paint)
        paint.color = 0xFF1A1715.toInt()
        if (blink < 0.5f) {
            canvas.drawCircle(cx - r * 0.25f, cy - r * 0.1f, r * 0.08f, paint)
            canvas.drawCircle(cx + r * 0.25f, cy - r * 0.1f, r * 0.08f, paint)
        }
    }

    private fun ensureCutoutLoaded() {
        if (loadAttempted) return
        loadAttempted = true
        cutoutBitmap = runCatching {
            val raw = BitmapFactory.decodeResource(context.resources, R.drawable.host_creator_photo) ?: return@runCatching null
            val cropX = (raw.width * 0.022f).toInt().coerceAtLeast(1)
            val cropY = (raw.height * 0.022f).toInt().coerceAtLeast(1)
            val cw = (raw.width - cropX * 2).coerceAtLeast(16)
            val ch = (raw.height - cropY * 2).coerceAtLeast(16)
            val cropped = Bitmap.createBitmap(raw, cropX, cropY, cw, ch)
            if (cropped !== raw) raw.recycle()

            val targetW = 480
            val targetH = ((cropped.height.toFloat() / cropped.width.toFloat()) * targetW).toInt().coerceAtLeast(16)
            val scaled = Bitmap.createScaledBitmap(cropped, targetW, targetH, true)
            if (scaled !== cropped) cropped.recycle()

            val mutable = scaled.copy(Bitmap.Config.ARGB_8888, true)
            if (mutable !== scaled) scaled.recycle()

            removeConnectedWhiteBackground(mutable)
            mutable
        }.getOrNull()
    }

    private fun removeConnectedWhiteBackground(bitmap: Bitmap) {
        val w = bitmap.width
        val h = bitmap.height
        val total = w * h
        val pixels = IntArray(total)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        val visited = BooleanArray(total)
        val removed = BooleanArray(total)
        val queue = ArrayDeque<Int>(w * 6)

        fun isBgCandidate(argb: Int): Boolean {
            val r = (argb shr 16) and 0xFF
            val g = (argb shr 8) and 0xFF
            val b = argb and 0xFF
            val maxC = max(r, max(g, b))
            val minC = min(r, min(g, b))
            val chroma = maxC - minC
            val lum = (r * 299 + g * 587 + b * 114) / 1000
            return (lum >= 218 && chroma <= 34) || (lum >= 238 && chroma <= 48)
        }

        fun trySeed(x: Int, y: Int) {
            val idx = y * w + x
            if (!visited[idx] && isBgCandidate(pixels[idx])) {
                visited[idx] = true
                queue.add(idx)
            }
        }

        for (x in 0 until w) trySeed(x, 0)
        for (y in 0 until h) {
            trySeed(0, y)
            trySeed(w - 1, y)
        }
        val cornerSpan = (w * 0.08f).toInt()
        for (x in 0 until cornerSpan) {
            trySeed(x, h - 1)
            trySeed(w - 1 - x, h - 1)
        }

        while (queue.isNotEmpty()) {
            val idx = queue.removeFirst()
            removed[idx] = true
            val x = idx % w
            val y = idx / w
            if (x > 0) {
                val n = idx - 1
                if (!visited[n] && isBgCandidate(pixels[n])) { visited[n] = true; queue.add(n) }
            }
            if (x + 1 < w) {
                val n = idx + 1
                if (!visited[n] && isBgCandidate(pixels[n])) { visited[n] = true; queue.add(n) }
            }
            if (y > 0) {
                val n = idx - w
                if (!visited[n] && isBgCandidate(pixels[n])) { visited[n] = true; queue.add(n) }
            }
            if (y + 1 < h) {
                val n = idx + w
                if (!visited[n] && isBgCandidate(pixels[n])) { visited[n] = true; queue.add(n) }
            }
        }

        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                val idx = rowOffset + x
                if (removed[idx]) {
                    pixels[idx] = Color.TRANSPARENT
                } else {
                    val touchesRemoved =
                        (x > 0 && removed[idx - 1]) ||
                            (x + 1 < w && removed[idx + 1]) ||
                            (y > 0 && removed[idx - w]) ||
                            (y + 1 < h && removed[idx + w])
                    if (touchesRemoved) {
                        val c = pixels[idx]
                        val r = (c shr 16) and 0xFF
                        val g = (c shr 8) and 0xFF
                        val b = c and 0xFF
                        val maxC = max(r, max(g, b))
                        val minC = min(r, min(g, b))
                        val lum = (r * 299 + g * 587 + b * 114) / 1000
                        if (lum > 180 && (maxC - minC) < 42) {
                            val alpha = ((245 - lum) * 3.4f).toInt().coerceIn(0, 185)
                            pixels[idx] = (alpha shl 24) or (c and 0x00FFFFFF)
                        } else {
                            pixels[idx] = (232 shl 24) or (c and 0x00FFFFFF)
                        }
                    }
                }
            }
        }

        bitmap.setPixels(pixels, 0, w, 0, 0, w, h)
    }
}
