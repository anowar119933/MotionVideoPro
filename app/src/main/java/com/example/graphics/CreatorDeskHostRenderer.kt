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
import com.example.R
import java.util.ArrayDeque
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders the user's real photo (`R.drawable.host_creator_photo`) as a clean transparent-cutout
 * Tech-Creator Host seated at a modern studio desk in the bottom-left corner of the video canvas.
 *
 * Features:
 * - Zero-dependency edge-seeded BFS background removal (strips black frame + solid white backdrop
 *   with smooth anti-halo feathering around hair, ears, and shoulders).
 * - Audio & script-synced articulated lip-sync mouth overlay calibrated to the real photo's mouth.
 * - Natural periodic eye-blinking & subtle breathing / head-bob cadence.
 * - Expressive animated arms & waving/pointing hands gesturing toward the right-side script/slides.
 * - Studio tech desk with RGB backlight halo, chair backrest, boom-arm condenser mic with live
 *   green LED, glowing laptop with code/timeline bars, and mini live audio equalizer.
 */
class CreatorDeskHostRenderer(private val context: Context) {

    private var cutoutBitmap: Bitmap? = null
    private var loadAttempted = false

    private val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val rect = RectF()
    private val srcRect = Rect()
    private val dstRect = RectF()

    // Photo landmark ratios measured directly on host_creator_photo.jpg after 2% frame crop
    private companion object {
        const val LEFT_EYE_X = 0.422f
        const val RIGHT_EYE_X = 0.572f
        const val EYE_Y = 0.298f
        const val EYE_RX = 0.036f
        const val EYE_RY = 0.017f

        const val MOUTH_CX = 0.498f
        const val MOUTH_CY = 0.436f
        const val MOUTH_HALF_W = 0.056f

        const val POLO_DARK = 0xFF0A3A31.toInt()
        const val POLO_BASE = 0xFF0F5246.toInt()
        const val POLO_LIGHT = 0xFF186E5E.toInt()

        const val SKIN_BASE = 0xFFC68862.toInt()
        const val SKIN_SHADOW = 0xFF9F6543.toInt()
        const val SKIN_HIGHLIGHT = 0xFFD99E78.toInt()
    }

    /**
     * Returns the bounding box of the bottom-left creator desk host so callers can keep
     * right-side text scripts, scene slides, and icons 100% clear and readable.
     */
    fun getHostBounds(width: Float, height: Float, ctaTopY: Float, isPortrait: Boolean): RectF {
        val hostW = if (isPortrait) (width * 0.415f).coerceIn(190f, 470f) else (width * 0.265f).coerceIn(220f, 520f)
        val hostH = if (isPortrait) (height * 0.265f).coerceIn(230f, 520f) else (height * 0.485f).coerceIn(230f, 540f)
        val bottom = ctaTopY - 2f
        return RectF(0f, (bottom - hostH).coerceAtLeast(height * 0.35f), hostW, bottom)
    }

    fun drawHostAtDesk(
        canvas: Canvas,
        width: Float,
        height: Float,
        ctaTopY: Float,
        isPortrait: Boolean,
        isSpeaking: Boolean,
        scriptText: String,
        globalTimeSec: Float,
        beatLevel: Float
    ) {
        ensureCutoutLoaded()
        val bounds = getHostBounds(width, height, ctaTopY, isPortrait)
        val bx = bounds.left
        val by = bounds.top
        val bw = bounds.width()
        val bh = bounds.height()
        val cx = bx + bw * 0.46f
        val deskTopY = by + bh * 0.77f
        val safeBeat = beatLevel.coerceIn(0f, 1f)

        // Derive realistic speech lip-sync envelope from audio beat + Bengali/English syllable cadence
        val syllableCount = scriptText.length.coerceAtLeast(8)
        val speedFactor = (11.5f + (syllableCount % 5) * 1.1f)
        val cadence = (sin(globalTimeSec * speedFactor) * 0.55f +
            sin(globalTimeSec * (speedFactor * 1.63f) + 1.1f) * 0.30f +
            cos(globalTimeSec * 5.7f) * 0.15f)
        val speechActive = isSpeaking && (safeBeat > 0.08f || cadence > -0.25f)
        val mouthOpen = if (speechActive) {
            ((safeBeat * 0.80f + (cadence + 0.55f) * 0.42f)).coerceIn(0.08f, 1f)
        } else {
            0f
        }
        val mouthWide = (0.5f + 0.5f * sin(globalTimeSec * 8.4f)).coerceIn(0f, 1f)

        // Subtle periodic eye blink (~every 3.4s)
        val blinkPhase = globalTimeSec % 3.4f
        val blink = when {
            blinkPhase in 2.85f..2.94f -> (blinkPhase - 2.85f) / 0.09f
            blinkPhase in 2.94f..3.03f -> 1f - (blinkPhase - 2.94f) / 0.09f
            else -> 0f
        }.coerceIn(0f, 1f)

        canvas.save()
        // Clip cleanly to left-bottom studio corner with generous top/right margin for waving hand
        canvas.clipRect(0f, (by - bh * 0.14f).coerceAtLeast(0f), (bx + bw * 1.18f).coerceAtMost(width), ctaTopY + 4f)

        // 1. Soft Tech-YouTuber RGB studio backlight halo pulsing gently with voice beat
        drawStudioHalo(canvas, cx, by + bh * 0.48f, bw * 0.62f, safeBeat, globalTimeSec)

        // 2. Subtle dark ergonomic studio chair backrest peeking behind the host
        drawChairBackrest(canvas, cx, by + bh * 0.44f, bw * 0.56f, deskTopY - by)

        // 3. Soft rounded studio stage plinth glow behind shoulders
        val bobY = sin(globalTimeSec * 2.4f) * (bh * 0.008f) - safeBeat * (bh * 0.011f)
        val leanDeg = sin(globalTimeSec * 1.45f) * 1.6f + (if (speechActive) sin(globalTimeSec * 4.2f) * 0.9f else 0f)
        val shoulderScale = 1.0f + sin(globalTimeSec * 2.0f) * 0.012f

        // 4. Back gesturing/waving arm (viewer's left side)
        drawGesturingArms(
            canvas = canvas,
            cx = cx,
            shoulderY = by + bh * 0.53f + bobY,
            bw = bw,
            bh = bh,
            deskTopY = deskTopY,
            globalTimeSec = globalTimeSec,
            beat = safeBeat,
            isSpeaking = speechActive,
            drawLeftOnly = true
        )

        // 5. Real user photo cutout with natural breathing, tilt, lip-sync & blink overlays
        val bmp = cutoutBitmap
        val imgAspect = if (bmp != null && bmp.height > 0) bmp.width.toFloat() / bmp.height.toFloat() else 0.90f
        val hostHeight = bh * 0.78f
        val hostWidth = hostHeight * imgAspect
        val drawW = hostWidth.coerceAtMost(bw * 0.92f)
        val drawH = drawW / imgAspect
        val imgLeft = cx - drawW * 0.5f
        val imgBottom = deskTopY + bh * 0.14f + bobY
        val imgTop = imgBottom - drawH

        canvas.save()
        canvas.translate(cx, imgBottom)
        canvas.rotate(leanDeg)
        canvas.scale(shoulderScale, 1f + (shoulderScale - 1f) * 0.6f)
        canvas.translate(-cx, -imgBottom)

        if (bmp != null) {
            srcRect.set(0, 0, bmp.width, bmp.height)
            dstRect.set(imgLeft, imgTop, imgLeft + drawW, imgBottom)
            // Soft cyan rim shadow around cutout for crisp pop on any slide background
            paint.color = Color.argb(95, 6, 182, 212)
            canvas.save()
            canvas.translate(-2.5f, 1f)
            paint.alpha = 55
            canvas.drawBitmap(bmp, srcRect, dstRect, paint)
            paint.alpha = 255
            canvas.restore()
            canvas.drawBitmap(bmp, srcRect, dstRect, bmpPaint)

            // Calibrated lip-sync & eye-blink overlays locked directly onto the real photo face
            drawEyeBlinkOverlay(canvas, imgLeft, imgTop, drawW, drawH, blink)
            drawLipSyncOverlay(canvas, imgLeft, imgTop, drawW, drawH, mouthOpen, mouthWide, globalTimeSec)
        } else {
            drawFallbackPortrait(canvas, cx, imgTop + drawH * 0.35f, drawW * 0.32f, mouthOpen, blink)
        }
        canvas.restore()

        // 6. Right gesturing/pointing/waving hand (viewer's right, pointing cleanly toward right-side text!)
        drawGesturingArms(
            canvas = canvas,
            cx = cx,
            shoulderY = by + bh * 0.53f + bobY,
            bw = bw,
            bh = bh,
            deskTopY = deskTopY,
            globalTimeSec = globalTimeSec,
            beat = safeBeat,
            isSpeaking = speechActive,
            drawLeftOnly = false
        )

        // 7. Sleek Foreground Tech-Creator Desk + Laptop + Boom Mic + Live Audio Equalizer
        drawTechStudioDesk(canvas, bx, bw, deskTopY, ctaTopY, safeBeat, globalTimeSec)

        // 8. Tiny live "HOST" studio pill badge at desk edge (subtle & clean, zero watermark)
        drawLiveStudioBadge(canvas, bx + bw * 0.04f, deskTopY + (ctaTopY - deskTopY) * 0.24f, bw, safeBeat, globalTimeSec)

        canvas.restore()
    }

    private fun drawStudioHalo(canvas: Canvas, cx: Float, cy: Float, radius: Float, beat: Float, t: Float) {
        val pulseR = radius * (0.95f + 0.12f * beat + 0.04f * sin(t * 2.2f))
        paint.shader = RadialGradient(
            cx - radius * 0.16f, cy - radius * 0.1f, pulseR,
            intArrayOf(
                Color.argb((125 + (beat * 55).toInt()).coerceAtMost(195), 14, 165, 233),
                Color.argb(65, 99, 102, 241),
                Color.argb(0, 15, 23, 42)
            ),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, pulseR, paint)
        paint.shader = null

        // Subtle emerald rim glow on right shoulder separating host cleanly from scene backdrop
        val rimR = radius * 0.65f
        paint.shader = RadialGradient(
            cx + radius * 0.28f, cy + radius * 0.04f, rimR,
            intArrayOf(
                Color.argb(75, 16, 185, 129),
                Color.argb(0, 16, 185, 129)
            ),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx + radius * 0.22f, cy, rimR, paint)
        paint.shader = null
    }

    private fun drawChairBackrest(canvas: Canvas, cx: Float, topY: Float, w: Float, h: Float) {
        val cw = w * 0.62f
        rect.set(cx - cw * 0.5f, topY - h * 0.05f, cx + cw * 0.5f, topY + h * 0.65f)
        paint.shader = LinearGradient(
            rect.left, rect.top, rect.right, rect.bottom,
            intArrayOf(0xFF1F2937.toInt(), 0xFF0F172A.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(rect, cw * 0.24f, cw * 0.24f, paint)
        paint.shader = null

        // Subtle chair accent stitching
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
            // Upper eyelid skin patch sweeping smoothly downward
            paint.color = SKIN_BASE
            paint.alpha = (238f * blink).toInt().coerceIn(0, 240)
            rect.set(ex - rx, eyeY - ry * 0.95f, ex + rx, eyeY + ry * 0.68f)
            canvas.drawOval(rect, paint)
            paint.alpha = 255

            // Crisp curved lash line when closed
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

    private fun drawLipSyncOverlay(
        canvas: Canvas,
        imgLeft: Float,
        imgTop: Float,
        drawW: Float,
        drawH: Float,
        mouthOpen: Float,
        mouthWide: Float,
        t: Float
    ) {
        if (mouthOpen <= 0.05f) return
        val mx = imgLeft + drawW * MOUTH_CX
        val my = imgTop + drawH * MOUTH_CY + drawH * 0.004f * mouthOpen
        val hw = drawW * MOUTH_HALF_W * (0.82f + 0.24f * mouthWide + 0.10f * sin(t * 16f))
        val hh = drawH * (0.008f + 0.029f * mouthOpen)

        // Outer soft lip contour blending smoothly into the beard/mustache
        paint.color = Color.argb(190, 130, 74, 62)
        rect.set(mx - hw * 1.12f, my - hh * 1.16f, mx + hw * 1.12f, my + hh * 1.24f)
        canvas.drawOval(rect, paint)

        // Inner dark mouth cavity
        paint.color = 0xFF280D0F.toInt()
        path.reset()
        path.moveTo(mx - hw, my - hh * 0.15f)
        path.quadTo(mx, my - hh * 1.05f, mx + hw, my - hh * 0.15f)
        path.quadTo(mx, my + hh * 1.28f, mx - hw, my - hh * 0.15f)
        path.close()
        canvas.drawPath(path, paint)

        canvas.save()
        canvas.clipPath(path)

        // Upper teeth gleam when visibly speaking
        if (mouthOpen > 0.22f) {
            paint.color = Color.argb((220f * mouthOpen.coerceAtMost(0.9f)).toInt(), 246, 240, 232)
            rect.set(mx - hw * 0.72f, my - hh * 1.05f, mx + hw * 0.72f, my - hh * 0.10f)
            canvas.drawRoundRect(rect, hh * 0.25f, hh * 0.25f, paint)
        }

        // Subtle tongue warmth on lower inside of mouth
        if (mouthOpen > 0.36f) {
            paint.color = Color.argb(215, 196, 92, 96)
            rect.set(mx - hw * 0.56f, my + hh * 0.22f, mx + hw * 0.56f, my + hh * 1.38f)
            canvas.drawOval(rect, paint)
        }
        canvas.restore()

        // Lower lip soft highlight
        strokePaint.color = Color.argb(145, 186, 112, 98)
        strokePaint.strokeWidth = max(1.1f, drawW * 0.006f)
        path.reset()
        path.moveTo(mx - hw * 0.65f, my + hh * 0.92f)
        path.quadTo(mx, my + hh * 1.32f, mx + hw * 0.65f, my + hh * 0.92f)
        canvas.drawPath(path, strokePaint)
    }

    /**
     * Draws articulated left waving hand and right explaining/pointing hand (towards right-side scripts!).
     */
    private fun drawGesturingArms(
        canvas: Canvas,
        cx: Float,
        shoulderY: Float,
        bw: Float,
        bh: Float,
        deskTopY: Float,
        globalTimeSec: Float,
        beat: Float,
        isSpeaking: Boolean,
        drawLeftOnly: Boolean
    ) {
        val armScale = min(bw, bh)
        val energy = if (isSpeaking) (0.65f + 0.55f * beat) else 0.30f

        if (drawLeftOnly) {
            // Viewer's LEFT arm: gentle waving / rhythm beat just above desk left edge
            val waveAngle = sin(globalTimeSec * 4.4f) * 16f * energy
            val elbowX = cx - bw * 0.34f
            val elbowY = deskTopY - bh * 0.03f
            val handX = cx - bw * 0.26f + sin(globalTimeSec * 3.1f) * bw * 0.045f * energy
            val handY = deskTopY - bh * 0.20f - abs(sin(globalTimeSec * 4.4f)) * bh * 0.055f * energy

            drawArmSegment(canvas, cx - bw * 0.28f, shoulderY + bh * 0.03f, elbowX, elbowY, armScale * 0.145f, POLO_DARK, POLO_BASE)
            drawArmSegment(canvas, elbowX, elbowY, handX, handY, armScale * 0.105f, SKIN_SHADOW, SKIN_BASE)
            drawAnimatedHand(
                canvas = canvas,
                wx = handX,
                wy = handY,
                size = armScale * 0.13f,
                angleDeg = -28f + waveAngle,
                isPointingRight = false,
                spread = 0.65f + 0.3f * abs(sin(globalTimeSec * 3.8f))
            )
        } else {
            // Viewer's RIGHT arm: expressive tech-creator explainer + waving + pointing RIGHT to the text scripts!
            val cycle = (globalTimeSec % 8f) / 8f
            val pointingMode = cycle in 0.48f..0.82f
            val swingX = sin(globalTimeSec * 3.6f) * bw * 0.055f * energy
            val swingY = sin(globalTimeSec * 5.2f) * bh * 0.045f * energy

            val elbowX = cx + bw * 0.35f
            val elbowY = deskTopY - bh * 0.01f
            val handX = if (pointingMode) {
                cx + bw * 0.49f + swingX * 0.6f
            } else {
                cx + bw * 0.40f + swingX
            }
            val handY = if (pointingMode) {
                deskTopY - bh * 0.31f + swingY * 0.55f
            } else {
                deskTopY - bh * 0.24f - abs(sin(globalTimeSec * 4.0f)) * bh * 0.05f * energy + swingY * 0.4f
            }

            drawArmSegment(canvas, cx + bw * 0.28f, shoulderY + bh * 0.03f, elbowX, elbowY, armScale * 0.14f, POLO_BASE, POLO_LIGHT)
            // Short polo sleeve cuff transition
            paint.color = POLO_DARK
            canvas.drawCircle(
                elbowX + (handX - elbowX) * 0.16f,
                elbowY + (handY - elbowY) * 0.16f,
                armScale * 0.072f,
                paint
            )
            drawArmSegment(canvas, elbowX, elbowY, handX, handY, armScale * 0.102f, SKIN_BASE, SKIN_HIGHLIGHT)
            val handAngle = if (pointingMode) {
                58f + sin(globalTimeSec * 5.0f) * 9f
            } else {
                26f + sin(globalTimeSec * 5.4f) * 20f * energy
            }
            drawAnimatedHand(
                canvas = canvas,
                wx = handX,
                wy = handY,
                size = armScale * 0.135f,
                angleDeg = handAngle,
                isPointingRight = pointingMode,
                spread = 0.72f + 0.25f * sin(globalTimeSec * 4.6f)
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

        // Palm oval with soft highlight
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
            // Extended index finger clearly pointing toward the right-side scripts/slides
            strokePaint.strokeWidth = size * 0.15f
            canvas.drawLine(size * 0.10f, -size * 0.36f, size * 0.14f, -size * 1.06f, strokePaint)
            // Curled middle/ring/pinky fingers
            strokePaint.color = SKIN_SHADOW
            strokePaint.strokeWidth = size * 0.135f
            canvas.drawLine(-size * 0.03f, -size * 0.38f, -size * 0.03f, -size * 0.62f, strokePaint)
            canvas.drawLine(-size * 0.15f, -size * 0.34f, -size * 0.15f, -size * 0.55f, strokePaint)
            canvas.drawLine(-size * 0.26f, -size * 0.28f, -size * 0.26f, -size * 0.46f, strokePaint)
        } else {
            // Open waving/explaining 4 fingers
            val sp = spread.coerceIn(0.4f, 1.05f)
            strokePaint.strokeWidth = size * 0.13f
            canvas.drawLine(-size * 0.21f, -size * 0.38f, -size * (0.28f + 0.12f * sp), -size * 0.80f, strokePaint)
            canvas.drawLine(-size * 0.07f, -size * 0.44f, -size * (0.09f + 0.04f * sp), -size * 0.98f, strokePaint)
            canvas.drawLine(size * 0.07f, -size * 0.44f, size * (0.09f + 0.04f * sp), -size * 0.95f, strokePaint)
            canvas.drawLine(size * 0.20f, -size * 0.36f, size * (0.26f + 0.10f * sp), -size * 0.78f, strokePaint)
        }

        // Thumb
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
        beat: Float,
        t: Float
    ) {
        val deskRight = bx + bw * 1.06f
        val deskH = (deskBottomY - deskTopY).coerceAtLeast(36f)
        val topLipH = (deskH * 0.20f).coerceIn(8f, 18f)

        // Desk top surface with modern carbon/walnut tech gradient
        paint.shader = LinearGradient(
            bx, deskTopY, deskRight, deskTopY + topLipH,
            intArrayOf(0xFF1E293B.toInt(), 0xFF334155.toInt(), 0xFF0F172A.toInt()),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        path.reset()
        path.moveTo(bx, deskTopY)
        path.lineTo(deskRight - bw * 0.08f, deskTopY)
        path.lineTo(deskRight, deskTopY + topLipH)
        path.lineTo(bx, deskTopY + topLipH)
        path.close()
        canvas.drawPath(path, paint)
        paint.shader = null

        // Desk front fascia panel
        paint.shader = LinearGradient(
            bx, deskTopY + topLipH, bx, deskBottomY,
            intArrayOf(0xFF111827.toInt(), 0xFF06090F.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(bx, deskTopY + topLipH, deskRight, deskBottomY, paint)
        paint.shader = null

        // Glowing cyan-emerald RGB desk LED strip pulsing subtly with audio beat
        val stripAlpha = (155 + (beat * 90).toInt()).coerceIn(140, 255)
        paint.shader = LinearGradient(
            bx, deskTopY, deskRight, deskTopY,
            intArrayOf(
                Color.argb(stripAlpha, 16, 185, 129),
                Color.argb(stripAlpha, 6, 182, 212),
                Color.argb(stripAlpha, 139, 92, 246)
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(bx, deskTopY + topLipH - 2.5f, deskRight, deskTopY + topLipH + 1.5f, paint)
        paint.shader = null

        // --- Mini live audio equalizer bars on desk fascia ---
        val eqStartX = bx + bw * 0.34f
        val eqW = bw * 0.32f
        val eqBars = 12
        val barGap = eqW / eqBars
        val eqBaseY = deskBottomY - deskH * 0.16f
        val maxBarH = deskH * 0.50f
        for (i in 0 until eqBars) {
            val wave = abs(sin(t * 7.2f + i * 0.72f)) * 0.55f + beat * 0.45f
            val h = (maxBarH * wave * (0.55f + 0.45f * sin(i * 0.5f))).coerceIn(4f, maxBarH)
            paint.color = when {
                i % 3 == 0 -> Color.argb(230, 16, 185, 129)
                i % 3 == 1 -> Color.argb(235, 34, 211, 238)
                else -> Color.argb(220, 167, 139, 250)
            }
            rect.set(
                eqStartX + i * barGap + 1.5f,
                eqBaseY - h,
                eqStartX + (i + 1) * barGap - 2.5f,
                eqBaseY
            )
            canvas.drawRoundRect(rect, 3f, 3f, paint)
        }

        // --- Studio Laptop angled neatly on the right corner of the desk ---
        val lapLeft = bx + bw * 0.64f
        val lapRight = bx + bw * 0.99f
        val lapW = lapRight - lapLeft
        val lapH = deskH * 0.92f
        val lapTop = deskTopY - lapH * 0.78f

        // Soft blue glow cast by laptop screen onto desk
        paint.shader = RadialGradient(
            (lapLeft + lapRight) * 0.5f, deskTopY, lapW * 0.68f,
            intArrayOf(Color.argb(95, 56, 189, 248), Color.argb(0, 56, 189, 248)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawOval(lapLeft - lapW * 0.15f, deskTopY - lapW * 0.14f, lapRight + lapW * 0.15f, deskTopY + lapW * 0.2f, paint)
        paint.shader = null

        // Laptop lid (slightly tilted like a real creator desk angle)
        paint.color = 0xFF0F172A.toInt()
        path.reset()
        path.moveTo(lapLeft + lapW * 0.10f, lapTop)
        path.lineTo(lapRight, lapTop + lapH * 0.04f)
        path.lineTo(lapRight - lapW * 0.06f, deskTopY + topLipH * 0.35f)
        path.lineTo(lapLeft, deskTopY + topLipH * 0.28f)
        path.close()
        canvas.drawPath(path, paint)

        strokePaint.color = 0xFF38BDF8.toInt()
        strokePaint.strokeWidth = max(1.3f, bw * 0.005f)
        canvas.drawPath(path, strokePaint)

        // Subtle glowing laptop lid emblem + mini animated code/timeline lines
        val glowAlpha = (145 + 65 * sin(t * 2.5f)).toInt().coerceIn(90, 225)
        paint.color = Color.argb(glowAlpha, 34, 211, 238)
        canvas.drawCircle((lapLeft + lapRight) * 0.52f, (lapTop + deskTopY) * 0.5f, lapW * 0.09f, paint)

        // Laptop base lip
        paint.color = 0xFF475569.toInt()
        rect.set(lapLeft - lapW * 0.08f, deskTopY + topLipH * 0.12f, lapRight - lapW * 0.02f, deskTopY + topLipH * 0.48f)
        canvas.drawRoundRect(rect, 4f, 4f, paint)

        // --- Broadcast Condenser Microphone on Boom Arm (left side of desk, realistic tech YouTuber setup!) ---
        val armPivotX = bx + bw * 0.02f
        val armPivotY = deskTopY + topLipH * 0.1f
        val armElbowX = bx + bw * 0.11f
        val armElbowY = deskTopY - deskH * 1.48f
        val micX = bx + bw * 0.25f
        val micY = deskTopY - deskH * 0.92f

        strokePaint.color = 0xFF1E293B.toInt()
        strokePaint.strokeWidth = max(5f, bw * 0.020f)
        strokePaint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(armPivotX, armPivotY, armElbowX, armElbowY, strokePaint)
        canvas.drawLine(armElbowX, armElbowY, micX, micY, strokePaint)

        strokePaint.color = 0xFF64748B.toInt()
        strokePaint.strokeWidth = max(2f, bw * 0.008f)
        canvas.drawLine(armPivotX, armPivotY, armElbowX, armElbowY, strokePaint)
        canvas.drawLine(armElbowX, armElbowY, micX, micY, strokePaint)

        // Mic pivot joint cap
        paint.color = 0xFF334155.toInt()
        canvas.drawCircle(armElbowX, armElbowY, max(4f, bw * 0.016f), paint)

        // Condenser mic body tilted toward host's mouth
        val micW = (bw * 0.068f).coerceIn(13f, 28f)
        val micH = micW * 2.15f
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

        // Mesh grille top half
        paint.color = 0xFF475569.toInt()
        rect.set(-micW * 0.44f, -micH * 0.44f, micW * 0.44f, micH * 0.08f)
        canvas.drawRoundRect(rect, micW * 0.42f, micW * 0.42f, paint)

        // Subtle grille horizontal lines
        strokePaint.color = 0xFF0F172A.toInt()
        strokePaint.strokeWidth = 1.4f
        for (k in 0..4) {
            val gy = -micH * 0.34f + k * (micH * 0.085f)
            canvas.drawLine(-micW * 0.38f, gy, micW * 0.38f, gy, strokePaint)
        }

        // Glowing LIVE green LED indicator reacting to voice beat
        paint.color = Color.argb((190 + 65 * beat).toInt().coerceAtMost(255), 34, 197, 94)
        canvas.drawCircle(0f, micH * 0.28f, micW * 0.14f, paint)
        canvas.restore()
    }

    private fun drawLiveStudioBadge(
        canvas: Canvas,
        x: Float,
        y: Float,
        bw: Float,
        beat: Float,
        t: Float
    ) {
        val badgeW = (bw * 0.26f).coerceIn(54f, 102f)
        val badgeH = (badgeW * 0.36f).coerceIn(18f, 30f)
        rect.set(x, y, x + badgeW, y + badgeH)
        paint.color = Color.argb(215, 15, 23, 42)
        canvas.drawRoundRect(rect, badgeH * 0.5f, badgeH * 0.5f, paint)
        strokePaint.color = Color.argb(220, 16, 185, 129)
        strokePaint.strokeWidth = 1.5f
        canvas.drawRoundRect(rect, badgeH * 0.5f, badgeH * 0.5f, strokePaint)

        // Blinking live dot
        val dotAlpha = (145 + (110 * abs(sin(t * 4.5f)) + beat * 40).toInt()).coerceIn(120, 255)
        paint.color = Color.argb(dotAlpha, 239, 68, 68)
        canvas.drawCircle(x + badgeH * 0.45f, y + badgeH * 0.5f, badgeH * 0.19f, paint)

        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = badgeH * 0.46f
        val fm = paint.fontMetrics
        canvas.drawText("STUDIO", x + badgeH * 0.80f, y + badgeH * 0.5f - (fm.ascent + fm.descent) * 0.5f, paint)
    }

    private fun drawFallbackPortrait(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        mouthOpen: Float,
        blink: Float
    ) {
        // Fallback if resource decoding ever fails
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
        paint.color = 0xFF280D0F.toInt()
        rect.set(cx - r * 0.22f, cy + r * 0.25f, cx + r * 0.22f, cy + r * (0.29f + 0.18f * mouthOpen))
        canvas.drawOval(rect, paint)
    }

    private fun ensureCutoutLoaded() {
        if (loadAttempted) return
        loadAttempted = true
        cutoutBitmap = runCatching {
            val raw = BitmapFactory.decodeResource(context.resources, R.drawable.host_creator_photo) ?: return@runCatching null
            // Crop 2.0% from every edge first to strip the thin black rectangular outer frame cleanly
            val cropX = (raw.width * 0.022f).toInt().coerceAtLeast(1)
            val cropY = (raw.height * 0.022f).toInt().coerceAtLeast(1)
            val cw = (raw.width - cropX * 2).coerceAtLeast(16)
            val ch = (raw.height - cropY * 2).coerceAtLeast(16)
            val cropped = Bitmap.createBitmap(raw, cropX, cropY, cw, ch)
            if (cropped !== raw) raw.recycle()

            val targetW = 440
            val targetH = ((cropped.height.toFloat() / cropped.width.toFloat()) * targetW).toInt().coerceAtLeast(16)
            val scaled = Bitmap.createScaledBitmap(cropped, targetW, targetH, true)
            if (scaled !== cropped) cropped.recycle()

            val mutable = scaled.copy(Bitmap.Config.ARGB_8888, true)
            if (mutable !== scaled) scaled.recycle()

            removeConnectedWhiteBackground(mutable)
            mutable
        }.getOrNull()
    }

    /**
     * Fast edge-seeded BFS flood-fill removing connected solid white backdrop while keeping
     * hair, face, beard, ears, and dark teal-green polo shirt completely intact, followed by
     * a 1-pixel anti-halo feather pass.
     */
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

        // Seed top edge, left edge, right edge, and bottom corners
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

        // Apply transparency + 1-pass light-halo edge feathering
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
                            // Subtle edge anti-alias soften
                            pixels[idx] = (232 shl 24) or (c and 0x00FFFFFF)
                        }
                    }
                }
            }
        }

        bitmap.setPixels(pixels, 0, w, 0, 0, w, h)
    }
}
