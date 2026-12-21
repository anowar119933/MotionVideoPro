package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Camera
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders the user's real photo (`R.drawable.host_creator_photo`) as a clean transparent-cutout
 * Tech-Creator Host anchored flush to the very bottom-left corner of the video canvas.
 *
 * Updates per user request:
 * - NO extra animated cartoon arms/hands behind the photo!
 * - NO lip-sync / mouth animation (original mouth stays 100% untouched).
 * - Natural periodic eye blinking + smooth breathing, head tilt & body sway.
 * - Ultra-premium dark-walnut & obsidian-glass beveled studio desk with champagne-gold rails.
 * - Authentic SILVER metallic "HP EliteBook" laptop sitting clearly on top of the desk with "hp" logo.
 * - Crystal-clear broadcast condenser microphone on boom arm right in front of the host's mouth level
 *   with shock-mount ring, metallic mesh grille, and glowing live green LED.
 * - Front desk nameplate clearly displaying: "মো: আনোয়ার বকসী" and "WhatsApp: 01601188166".
 */
class CreatorDeskHostRenderer(private val context: Context) {

    private val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rect = RectF()
    private val srcRect = Rect()
    private val dstRect = RectF()
    private val headCamera = Camera()
    private val headMatrix = Matrix()

    private companion object {
        // Eye coordinates calibrated directly on host_creator_photo.jpg after 2.2% frame crop
        const val LEFT_EYE_X = 0.422f
        const val RIGHT_EYE_X = 0.572f
        const val EYE_Y = 0.298f
        const val EYE_RX = 0.036f
        const val EYE_RY = 0.017f

        // Mouth center coordinate for positioning the boom microphone cleanly in front of mouth/chin
        const val MOUTH_CY = 0.436f

        const val POLO_BASE = 0xFF0F5246.toInt()
        const val SKIN_BASE = 0xFFC68862.toInt()

        const val HOST_NAME_BN = "মো: আনোয়ার বকসী"
        const val HOST_WHATSAPP = "WhatsApp: 01601188166"
    }

    fun getHostBounds(width: Float, height: Float, bottomY: Float, isPortrait: Boolean): RectF {
        val hostW = if (isPortrait) (width * 0.475f).coerceIn(210f, 540f) else (width * 0.31f).coerceIn(250f, 610f)
        val hostH = if (isPortrait) (height * 0.335f).coerceIn(280f, 660f) else (height * 0.59f).coerceIn(290f, 670f)
        val bottom = bottomY.coerceAtMost(height)
        return RectF(0f, (bottom - hostH).coerceAtLeast(height * 0.26f), hostW, bottom)
    }

    private var cachedDeskBmp: Bitmap? = null
    private var cachedDeskKey: String = ""
    private var cachedChairBmp: Bitmap? = null
    private var cachedChairKey: String = ""

    private fun ensureChairBitmap(cw: Int, ch: Int): Bitmap {
        val key = "${cw}x$ch"
        val existing = cachedChairBmp
        if (existing != null && !existing.isRecycled && cachedChairKey == key) return existing
        val bmp = Bitmap.createBitmap(cw.coerceAtLeast(16), ch.coerceAtLeast(16), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        drawChairBackrest(c, cw * 0.5f, ch * 0.08f, cw * 1.45f, ch * 1.15f)
        cachedChairBmp = bmp
        cachedChairKey = key
        return bmp
    }

    private fun ensureDeskBitmap(
        widthPx: Int,
        heightPx: Int,
        bx: Float,
        bw: Float,
        deskTopY: Float,
        deskBottomY: Float,
        bengaliTypeface: Typeface,
        brandName: String,
        brandPhone: String
    ): Bitmap {
        val tfHash = System.identityHashCode(bengaliTypeface)
        val key = "${widthPx}x${heightPx}_${deskTopY.toInt()}_${deskBottomY.toInt()}_${tfHash}_${brandName}_${brandPhone}"
        val existing = cachedDeskBmp
        if (existing != null && !existing.isRecycled && cachedDeskKey == key) return existing
        val deskW = ((bx + bw * 1.14f) - bx).toInt().coerceAtLeast(32)
        val lapHeadroom = ((deskBottomY - deskTopY) * 1.25f).coerceAtLeast(60f)
        val offsetTopY = (deskTopY - lapHeadroom).coerceAtLeast(0f)
        val deskBmpH = (deskBottomY - offsetTopY + 4f).toInt().coerceAtLeast(64)
        val bmp = Bitmap.createBitmap(deskW, deskBmpH, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.translate(-bx, -offsetTopY)
        drawPremiumTechDesk(
            canvas = c,
            bx = bx,
            bw = bw,
            deskTopY = deskTopY,
            deskBottomY = deskBottomY,
            bengaliTypeface = bengaliTypeface,
            brandName = brandName,
            brandPhone = brandPhone,
            beat = 0.55f,
            t = 0f
        )
        cachedDeskBmp = bmp
        cachedDeskKey = key
        return bmp
    }

    fun drawHostAtDesk(
        canvas: Canvas,
        width: Float,
        height: Float,
        bottomY: Float,
        isPortrait: Boolean,
        bengaliTypeface: Typeface,
        globalTimeSec: Float,
        beatLevel: Float,
        brandName: String = HOST_NAME_BN,
        brandPhone: String = HOST_WHATSAPP,
        isPreview: Boolean = false
    ) {
        val hostCutout = if (isPreview) {
            HostPhotoProcessor.getReadyHostBitmap()
        } else {
            HostPhotoProcessor.loadActiveHostBitmap(context)
        }
        val bmp = hostCutout?.bitmap
        val isCustomPhoto = hostCutout?.isCustom == true

        val bounds = getHostBounds(width, height, bottomY, isPortrait)
        val bx = bounds.left
        val by = bounds.top
        val bw = bounds.width()
        val bh = bounds.height()
        val cx = bx + bw * 0.44f
        val deskTopY = by + bh * 0.80f
        val deskBottomY = bounds.bottom
        val safeBeat = beatLevel.coerceIn(0f, 1f)

        // Natural periodic eye blink (~every 3.4s) calibrated strictly for the default photo
        val blink = if (!isCustomPhoto) {
            val blinkPhase = globalTimeSec % 3.4f
            when {
                blinkPhase in 2.85f..2.94f -> (blinkPhase - 2.85f) / 0.09f
                blinkPhase in 2.94f..3.03f -> 1f - (blinkPhase - 2.94f) / 0.09f
                else -> 0f
            }.coerceIn(0f, 1f)
        } else 0f

        // Natural breathing + gentle 3D left/right head-turn looking toward the video slides!
        // Host sits bottom-left -> biases gaze smoothly RIGHT toward the slides (+yaw),
        // then glances back gently toward the viewer like a real tech creator presenting!
        val bobY = sin(globalTimeSec * 2.15f) * (bh * 0.0080f) + sin(globalTimeSec * 1.05f) * (bh * 0.0040f)
        val leanDeg = sin(globalTimeSec * 1.35f) * 1.9f + sin(globalTimeSec * 2.55f) * 0.6f
        val breathScale = 1.0f + sin(globalTimeSec * 2.0f) * 0.014f
        // Smooth head look cycle: 6.5s cycle looking toward slides (+10.5 deg) & viewer (-3.5 deg)
        val gazeWave = (sin(globalTimeSec * 1.05f) * 0.68f + sin(globalTimeSec * 2.18f + 0.8f) * 0.32f)
        val headYawDeg = (if (isPortrait) 4.2f else 5.8f) + gazeWave * (if (isPortrait) 6.5f else 8.2f)
        val headPitchDeg = (if (isPortrait) 2.6f else 0.9f) + sin(globalTimeSec * 1.45f) * 1.6f
        val glanceShiftX = (headYawDeg * bw * 0.0022f)

        canvas.save()
        canvas.clipRect(0f, (by - bh * 0.16f).coerceAtLeast(0f), (bx + bw * 1.15f).coerceAtMost(width), deskBottomY + 2f)

        // 1. Vibrant multi-layered PREMIUM STUDIO BACKLIGHT glowing cleanly behind the host's head!
        //    (Always stays luminous & colorful in BOTH live preview AND H.264 exported MP4 — zero black box!)
        val imgAspect = if (bmp != null && bmp.height > 0) bmp.width.toFloat() / bmp.height.toFloat() else 0.90f
        val hostHeight = bh * 0.88f
        val drawW = (hostHeight * imgAspect).coerceAtMost(bw * 0.98f)
        val drawH = drawW / imgAspect
        val imgLeft = (cx - drawW * 0.5f).coerceAtLeast(0f)
        val imgBottom = deskTopY + bh * 0.12f + bobY
        val imgTop = imgBottom - drawH
        val headLightCx = cx + glanceShiftX * 0.6f
        val headLightCy = imgTop + drawH * 0.31f

        drawStudioBacklightBehindHead(
            canvas = canvas,
            cx = headLightCx,
            cy = headLightCy,
            radius = max(drawW, drawH) * 0.64f,
            beat = safeBeat,
            t = globalTimeSec
        )

        // 2. Cached ergonomic studio chair backrest behind shoulders
        val chairW = (bw * 0.58f * 0.68f).toInt().coerceAtLeast(24)
        val chairH = ((deskTopY - by) * 0.78f).toInt().coerceAtLeast(24)
        val chairBmp = ensureChairBitmap(chairW, chairH)
        canvas.drawBitmap(chairBmp, cx - chairW * 0.5f, by + bh * 0.34f, null)

        // 3. Clean 4K-enhanced transparent-cutout photo with natural 3D head-turn gaze toward slides
        val mouthScreenY = imgTop + drawH * MOUTH_CY
        val neckPivotY = imgTop + drawH * 0.68f

        canvas.save()
        // Subtle 3D perspective head/upper-body rotation pivoted at chest/neck so body stays anchored!
        headCamera.save()
        headCamera.setLocation(0f, 0f, -14f)
        headCamera.rotateY(headYawDeg)
        headCamera.rotateX(headPitchDeg)
        headCamera.getMatrix(headMatrix)
        headCamera.restore()
        headMatrix.preTranslate(-cx, -neckPivotY)
        headMatrix.postTranslate(cx + glanceShiftX, neckPivotY)

        canvas.concat(headMatrix)
        canvas.translate(cx, imgBottom)
        canvas.rotate(leanDeg)
        canvas.scale(breathScale, 1f + (breathScale - 1f) * 0.65f)
        canvas.translate(-cx, -imgBottom)

        if (bmp != null && !bmp.isRecycled) {
            srcRect.set(0, 0, bmp.width, bmp.height)
            dstRect.set(imgLeft, imgTop, imgLeft + drawW, imgBottom)
            bmpPaint.alpha = 255
            bmpPaint.isFilterBitmap = true
            canvas.drawBitmap(bmp, srcRect, dstRect, bmpPaint)
            // Natural eye blink only on calibrated default photo — mouth stays 100% untouched!
            if (blink > 0.04f) {
                drawEyeBlinkOverlay(canvas, imgLeft, imgTop, drawW, drawH, blink)
            }
        } else {
            drawFallbackPortrait(canvas, cx, imgTop + drawH * 0.35f, drawW * 0.32f, blink)
        }
        canvas.restore()

        // 4. Cached Ultra-Premium Desk + Silver HP EliteBook Laptop + Front Nameplate
        val deskBmp = ensureDeskBitmap(
            width.toInt(),
            height.toInt(),
            bx,
            bw,
            deskTopY,
            deskBottomY,
            bengaliTypeface,
            brandName = brandName.trim().ifBlank { HOST_NAME_BN },
            brandPhone = brandPhone.trim().ifBlank { "01601188166" }
        )
        val lapHeadroom = ((deskBottomY - deskTopY) * 1.25f).coerceAtLeast(60f)
        val offsetTopY = (deskTopY - lapHeadroom).coerceAtLeast(0f)
        canvas.drawBitmap(deskBmp, bx, offsetTopY, null)

        // Subtle live pulsing RGB under-rail accent
        val deskRight = bx + bw * 1.08f
        val deskH = (deskBottomY - deskTopY).coerceAtLeast(52f)
        val topLipH = (deskH * 0.17f).coerceIn(8f, 18f)
        paint.shader = null
        paint.alpha = 255
        paint.color = Color.argb((55 + (safeBeat * 80).toInt()).coerceIn(45, 145), 34, 211, 238)
        canvas.drawRect(bx, deskTopY + topLipH + 1.5f, deskRight, deskTopY + topLipH + 5.5f, paint)

        // 5. Crystal-Clear Broadcast Condenser Microphone Positioned RIGHT IN FRONT OF MOUTH LEVEL
        drawForegroundBroadcastMic(
            canvas = canvas,
            bx = bx,
            bw = bw,
            deskTopY = deskTopY,
            mouthX = cx - bw * 0.08f,
            mouthY = mouthScreenY + bh * 0.03f,
            beat = safeBeat
        )

        canvas.restore()
    }

    /**
     * Multi-layered glowing studio backlight directly behind the host's head & shoulders:
     * vibrant cyan-blue outer key halo + warm golden-white crown rim + subtle magenta edge light.
     * Ensures zero dark/black background artifact after H.264 compression and gives true 4K studio depth.
     */
    private fun drawStudioBacklightBehindHead(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        beat: Float,
        t: Float
    ) {
        val pulse = 0.94f + 0.08f * beat + 0.04f * sin(t * 2.1f)
        val outerR = radius * 1.08f * pulse

        // Outer electric cyan-blue atmospheric glow
        paint.shader = RadialGradient(
            cx - radius * 0.08f, cy, outerR,
            intArrayOf(
                Color.argb((178 + (beat * 36).toInt()).coerceAtMost(220), 34, 211, 238),
                Color.argb(110, 14, 165, 233),
                Color.argb(46, 79, 70, 229),
                Color.argb(0, 6, 12, 26)
            ),
            floatArrayOf(0f, 0.34f, 0.68f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx - radius * 0.06f, cy, outerR, paint)
        paint.shader = null

        // Bright warm champagne-gold crown rim light directly behind top of head (cinematic hair-light!)
        val crownR = radius * 0.62f * pulse
        paint.shader = RadialGradient(
            cx, cy - radius * 0.14f, crownR,
            intArrayOf(
                Color.argb((195 + (beat * 30).toInt()).coerceAtMost(235), 255, 251, 235),
                Color.argb(135, 253, 224, 71),
                Color.argb(55, 34, 211, 238),
                Color.argb(0, 0, 0, 0)
            ),
            floatArrayOf(0f, 0.28f, 0.62f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy - radius * 0.14f, crownR, paint)
        paint.shader = null

        // Soft magenta accent kiss on right shoulder rim (matches right studio ceiling spotlight!)
        val rimR = radius * 0.56f
        paint.shader = RadialGradient(
            cx + radius * 0.28f, cy + radius * 0.14f, rimR,
            intArrayOf(
                Color.argb(95, 232, 121, 249),
                Color.argb(0, 232, 121, 249)
            ),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx + radius * 0.28f, cy + radius * 0.14f, rimR, paint)
        paint.shader = null
    }

    private fun drawStudioHalo(canvas: Canvas, cx: Float, cy: Float, radius: Float, beat: Float, t: Float) {
        val pulseR = radius * (0.94f + 0.10f * beat + 0.04f * sin(t * 2.1f))
        paint.shader = RadialGradient(
            cx - radius * 0.12f, cy - radius * 0.1f, pulseR,
            intArrayOf(
                Color.argb((125 + (beat * 45).toInt()).coerceAtMost(185), 14, 165, 233),
                Color.argb(62, 139, 92, 246),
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
            intArrayOf(Color.argb(75, 251, 191, 36), Color.argb(0, 251, 191, 36)),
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
            intArrayOf(0xFF1E293B.toInt(), 0xFF0F172A.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(rect, cw * 0.24f, cw * 0.24f, paint)
        paint.shader = null

        strokePaint.color = Color.argb(125, 251, 191, 36)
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

    /**
     * Ultra-premium dark-walnut & obsidian-glass studio desk with champagne-gold rails,
     * authentic SILVER "HP EliteBook" laptop on top, and gold-bordered nameplate card in front.
     */
    private fun drawPremiumTechDesk(
        canvas: Canvas,
        bx: Float,
        bw: Float,
        deskTopY: Float,
        deskBottomY: Float,
        bengaliTypeface: Typeface,
        brandName: String,
        brandPhone: String,
        beat: Float,
        t: Float
    ) {
        val deskRight = bx + bw * 1.08f
        val deskW = deskRight - bx
        val deskH = (deskBottomY - deskTopY).coerceAtLeast(52f)
        val topLipH = (deskH * 0.17f).coerceIn(8f, 18f)

        // Beveled dark-walnut / piano-black gloss tabletop
        paint.shader = LinearGradient(
            bx, deskTopY, deskRight, deskTopY + topLipH,
            intArrayOf(0xFF2B211B.toInt(), 0xFF47372D.toInt(), 0xFF1A1412.toInt()),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        path.reset()
        path.moveTo(bx, deskTopY)
        path.lineTo(deskRight - bw * 0.05f, deskTopY)
        path.lineTo(deskRight, deskTopY + topLipH)
        path.lineTo(bx, deskTopY + topLipH)
        path.close()
        canvas.drawPath(path, paint)
        paint.shader = null

        // Top gloss reflection sheen line
        paint.color = Color.argb(65, 255, 255, 255)
        canvas.drawRect(bx, deskTopY, deskRight - bw * 0.06f, deskTopY + 1.8f, paint)

        // Luxury deep obsidian-marble front fascia panel
        paint.shader = LinearGradient(
            bx, deskTopY + topLipH, deskRight, deskBottomY,
            intArrayOf(0xFF0A0F1D.toInt(), 0xFF141D32.toInt(), 0xFF060911.toInt()),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(bx, deskTopY + topLipH, deskRight, deskBottomY, paint)
        paint.shader = null

        // Champagne-gold anodized edge rail separating tabletop & front fascia
        paint.shader = LinearGradient(
            bx, deskTopY, deskRight, deskTopY,
            intArrayOf(0xFFB45309.toInt(), 0xFFFDE047.toInt(), 0xFFF59E0B.toInt(), 0xFF22D3EE.toInt()),
            floatArrayOf(0f, 0.35f, 0.68f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(bx, deskTopY + topLipH - 2.2f, deskRight, deskTopY + topLipH + 1.6f, paint)
        paint.shader = null

        // Subtle ambient RGB glow strip underneath the gold rail pulsing smoothly
        val glowAlpha = (95 + (beat * 65).toInt()).coerceIn(85, 165)
        paint.shader = LinearGradient(
            bx, deskTopY + topLipH, deskRight, deskTopY + topLipH,
            intArrayOf(Color.argb(glowAlpha, 34, 211, 238), Color.argb(glowAlpha, 251, 191, 36), Color.argb(glowAlpha, 232, 121, 249)),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(bx, deskTopY + topLipH + 1.6f, deskRight, deskTopY + topLipH + 5.5f, paint)
        paint.shader = null

        // --- Authentic SILVER Metallic HP EliteBook Laptop ON TOP of the Desk ---
        drawSilverHpEliteBook(canvas, bx, bw, deskTopY, topLipH, deskH, t)

        // --- Luxury Gold-Rimmed Front Desk Nameplate: "মো: আনোয়ার বকসী" + "WhatsApp: 01601188166" ---
        val plateMarginX = deskW * 0.04f
        val plateTop = deskTopY + topLipH + deskH * 0.10f
        val plateBottom = deskBottomY - deskH * 0.08f
        val plateLeft = bx + plateMarginX
        val plateRight = deskRight - plateMarginX
        val plateW = (plateRight - plateLeft).coerceAtLeast(100f)
        val plateH = (plateBottom - plateTop).coerceAtLeast(36f)
        val cornerR = (plateH * 0.20f).coerceIn(8f, 16f)

        rect.set(plateLeft, plateTop, plateRight, plateBottom)
        paint.shader = LinearGradient(
            plateLeft, plateTop, plateRight, plateBottom,
            intArrayOf(0xFF0A1020.toInt(), 0xFF172540.toInt(), 0xFF0A1020.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(rect, cornerR, cornerR, paint)
        paint.shader = null

        // Glossy top sheen across nameplate glass
        paint.color = Color.argb(30, 255, 255, 255)
        rect.set(plateLeft + 6f, plateTop + 2f, plateRight - 6f, plateTop + plateH * 0.36f)
        canvas.drawRoundRect(rect, cornerR * 0.6f, cornerR * 0.6f, paint)

        // Champagne-gold & cyan luxury frame border
        rect.set(plateLeft, plateTop, plateRight, plateBottom)
        strokePaint.shader = LinearGradient(
            plateLeft, plateTop, plateRight, plateBottom,
            intArrayOf(0xFFFDE047.toInt(), 0xFFF59E0B.toInt(), 0xFF38BDF8.toInt(), 0xFF10B981.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        strokePaint.strokeWidth = max(2.2f, deskW * 0.0055f)
        canvas.drawRoundRect(rect, cornerR, cornerR, strokePaint)
        strokePaint.shader = null

        // Tiny gold corner rivets
        paint.color = 0xFFFDE047.toInt()
        val rivetInset = cornerR * 0.6f
        val rivetR = (plateH * 0.04f).coerceIn(1.8f, 3.2f)
        canvas.drawCircle(plateLeft + rivetInset, plateTop + rivetInset, rivetR, paint)
        canvas.drawCircle(plateRight - rivetInset, plateTop + rivetInset, rivetR, paint)
        canvas.drawCircle(plateLeft + rivetInset, plateBottom - rivetInset, rivetR, paint)
        canvas.drawCircle(plateRight - rivetInset, plateBottom - rivetInset, rivetR, paint)

        val plateCx = (plateLeft + plateRight) * 0.5f

        // Dynamic Name on Desk Front Nameplate
        textPaint.typeface = Typeface.create(bengaliTypeface, Typeface.BOLD)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = 0xFFFFFBEB.toInt()
        textPaint.setShadowLayer(4f, 0f, 1.5f, Color.argb(220, 0, 0, 0))
        val targetNameSize = (plateH * 0.37f).coerceIn(13f, 44f)
        val displayName = brandName.trim().ifBlank { HOST_NAME_BN }
        textPaint.textSize = fitTextSize(textPaint, displayName, plateW * 0.88f, targetNameSize)
        val nameFm = textPaint.fontMetrics
        canvas.drawText(displayName, plateCx, plateTop + plateH * 0.36f - (nameFm.ascent + nameFm.descent) * 0.5f, textPaint)

        // Dynamic WhatsApp / Phone on Desk Front Nameplate
        val cleanPhone = brandPhone.trim().ifBlank { "01601188166" }
        val displayWa = if (cleanPhone.lowercase().contains("whatsapp")) cleanPhone else "WhatsApp: $cleanPhone"
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.color = 0xFF4ADE80.toInt()
        val targetWaSize = (plateH * 0.27f).coerceIn(10f, 32f)
        textPaint.textSize = fitTextSize(textPaint, displayWa, plateW * 0.78f, targetWaSize)
        val waTextW = textPaint.measureText(displayWa)
        val waFm = textPaint.fontMetrics
        val waMidY = plateTop + plateH * 0.73f
        val waTextY = waMidY - (waFm.ascent + waFm.descent) * 0.5f
        val dotR = (plateH * 0.115f).coerceIn(5f, 12f)
        val gap = dotR * 0.9f
        val waStartX = plateCx - (dotR * 2f + gap + waTextW) * 0.5f

        textPaint.clearShadowLayer()
        paint.color = 0xFF22C55E.toInt()
        canvas.drawCircle(waStartX + dotR, waMidY, dotR, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(waStartX + dotR, waMidY, dotR * 0.42f, paint)

        textPaint.textAlign = Paint.Align.LEFT
        textPaint.setShadowLayer(3f, 0f, 1f, Color.argb(200, 0, 0, 0))
        canvas.drawText(displayWa, waStartX + dotR * 2f + gap, waTextY, textPaint)
        textPaint.clearShadowLayer()
    }

    /**
     * Renders a sharp, sleek SILVER aluminum HP EliteBook laptop sitting cleanly on top of the desk.
     */
    private fun drawSilverHpEliteBook(
        canvas: Canvas,
        bx: Float,
        bw: Float,
        deskTopY: Float,
        topLipH: Float,
        deskH: Float,
        t: Float
    ) {
        val lapW = bw * 0.39f
        val lapH = deskH * 1.02f
        val lapLeft = bx + bw * 0.56f
        val lapRight = lapLeft + lapW
        val lapTop = deskTopY - lapH * 0.88f

        // Soft silver-cyan reflection onto tabletop right under laptop
        paint.shader = RadialGradient(
            (lapLeft + lapRight) * 0.5f, deskTopY, lapW * 0.72f,
            intArrayOf(Color.argb(95, 226, 232, 240), Color.argb(0, 226, 232, 240)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawOval(lapLeft - lapW * 0.14f, deskTopY - lapW * 0.14f, lapRight + lapW * 0.14f, deskTopY + lapW * 0.22f, paint)
        paint.shader = null

        // Brushed platinum-SILVER lid chassis (distinctive HP EliteBook look!)
        path.reset()
        path.moveTo(lapLeft + lapW * 0.08f, lapTop)
        path.lineTo(lapRight, lapTop + lapH * 0.03f)
        path.lineTo(lapRight - lapW * 0.045f, deskTopY + topLipH * 0.28f)
        path.lineTo(lapLeft, deskTopY + topLipH * 0.23f)
        path.close()

        paint.shader = LinearGradient(
            lapLeft, lapTop, lapRight, deskTopY,
            intArrayOf(0xFFF1F5F9.toInt(), 0xFFCBD5E1.toInt(), 0xFFE2E8F0.toInt(), 0xFF94A3B8.toInt()),
            floatArrayOf(0f, 0.35f, 0.68f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, paint)
        paint.shader = null

        // Diagonal subtle metallic specular sheen sweeping across the silver aluminum lid
        val sheenShift = (sin(t * 0.8f) * 0.5f + 0.5f) * lapW * 0.2f
        paint.color = Color.argb(48, 255, 255, 255)
        canvas.save()
        canvas.clipPath(path)
        canvas.drawRect(lapLeft + lapW * 0.18f + sheenShift, lapTop - 10f, lapLeft + lapW * 0.34f + sheenShift, deskTopY + 20f, paint)
        canvas.restore()

        // Crisp dark-silver chamfered rim border
        strokePaint.color = 0xFF64748B.toInt()
        strokePaint.strokeWidth = max(1.8f, bw * 0.005f)
        canvas.drawPath(path, strokePaint)

        // Subtle inner bright aluminum highlight edge along top of lid
        strokePaint.color = 0xFFFFFFFF.toInt()
        strokePaint.strokeWidth = 1.2f
        canvas.drawLine(lapLeft + lapW * 0.09f, lapTop + 1.5f, lapRight - 2f, lapTop + lapH * 0.03f + 1.5f, strokePaint)

        // Authentic polished chrome "hp" circular emblem centered on the silver lid
        val logoCx = (lapLeft + lapRight) * 0.51f
        val logoCy = (lapTop + deskTopY) * 0.44f
        val logoR = (lapW * 0.135f).coerceIn(10f, 26f)
        paint.shader = RadialGradient(
            logoCx - logoR * 0.25f, logoCy - logoR * 0.25f, logoR * 1.2f,
            intArrayOf(0xFF475569.toInt(), 0xFF0F172A.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(logoCx, logoCy, logoR, paint)
        paint.shader = null

        strokePaint.color = 0xFFFFFFFF.toInt()
        strokePaint.strokeWidth = max(1.2f, logoR * 0.09f)
        canvas.drawCircle(logoCx, logoCy, logoR, strokePaint)

        textPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = 0xFFF8FAFC.toInt()
        textPaint.textSize = logoR * 1.15f
        val hpFm = textPaint.fontMetrics
        canvas.drawText("hp", logoCx, logoCy - (hpFm.ascent + hpFm.descent) * 0.5f, textPaint)

        // Crisp subtle "ELITEBOOK" engraving near bottom center of silver lid
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.color = 0xFF334155.toInt()
        textPaint.textSize = fitTextSize(textPaint, "ELITEBOOK", lapW * 0.56f, (lapW * 0.068f).coerceIn(6f, 12f))
        canvas.drawText("ELITEBOOK", logoCx - lapW * 0.01f, deskTopY - topLipH * 0.35f, textPaint)

        // Sleek dark chrome hinge strip
        paint.color = 0xFF334155.toInt()
        canvas.drawRect(lapLeft + lapW * 0.08f, deskTopY + topLipH * 0.14f, lapRight - lapW * 0.12f, deskTopY + topLipH * 0.28f, paint)

        // Silver aluminum unibody base slab resting cleanly on the walnut tabletop
        paint.shader = LinearGradient(
            lapLeft - lapW * 0.09f, deskTopY, lapRight + lapW * 0.02f, deskTopY + topLipH * 0.58f,
            intArrayOf(0xFFF8FAFC.toInt(), 0xFFCBD5E1.toInt(), 0xFF64748B.toInt()),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        rect.set(lapLeft - lapW * 0.09f, deskTopY + topLipH * 0.22f, lapRight + lapW * 0.02f, deskTopY + topLipH * 0.60f)
        canvas.drawRoundRect(rect, 5f, 5f, paint)
        paint.shader = null
    }

    /**
     * Draws a crisp, unmistakable broadcast condenser podcast microphone on a sleek articulated
     * boom arm positioned directly in front of the host's mouth level (never blocking the eyes!).
     */
    private fun drawForegroundBroadcastMic(
        canvas: Canvas,
        bx: Float,
        bw: Float,
        deskTopY: Float,
        mouthX: Float,
        mouthY: Float,
        beat: Float
    ) {
        val armClampX = bx + bw * 0.025f
        val armClampY = deskTopY + 4f
        val armElbowX = bx + bw * 0.06f
        val armElbowY = mouthY - (deskTopY - mouthY) * 0.34f
        val micCx = (mouthX).coerceIn(bx + bw * 0.26f, bx + bw * 0.44f)
        val micCy = mouthY + (deskTopY - mouthY) * 0.16f

        // Articulated double-bar matte-black boom arm
        strokePaint.color = 0xFF090D16.toInt()
        strokePaint.strokeWidth = max(6f, bw * 0.024f)
        strokePaint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(armClampX, armClampY, armElbowX, armElbowY, strokePaint)
        canvas.drawLine(armElbowX, armElbowY, micCx - bw * 0.03f, micCy + bw * 0.025f, strokePaint)

        // Metallic silver spine highlight along boom arm so it stands out sharply on dark background
        strokePaint.color = 0xFF94A3B8.toInt()
        strokePaint.strokeWidth = max(2f, bw * 0.008f)
        canvas.drawLine(armClampX, armClampY, armElbowX, armElbowY, strokePaint)
        canvas.drawLine(armElbowX, armElbowY, micCx - bw * 0.03f, micCy + bw * 0.025f, strokePaint)

        // Brass pivot joint thumbscrew at elbow
        paint.color = 0xFF334155.toInt()
        canvas.drawCircle(armElbowX, armElbowY, max(5f, bw * 0.020f), paint)
        paint.color = 0xFFF59E0B.toInt()
        canvas.drawCircle(armElbowX, armElbowY, max(2.2f, bw * 0.009f), paint)

        // Condenser microphone body angled toward mouth
        val micW = (bw * 0.088f).coerceIn(18f, 36f)
        val micH = micW * 2.35f

        canvas.save()
        canvas.translate(micCx, micCy)
        canvas.rotate(24f)

        // Outer shock-mount circular cradle ring
        strokePaint.color = 0xFF64748B.toInt()
        strokePaint.strokeWidth = max(2.2f, micW * 0.08f)
        canvas.drawCircle(0f, micH * 0.08f, micW * 0.78f, strokePaint)

        // Matte black & brushed titanium body
        paint.shader = LinearGradient(
            -micW * 0.5f, 0f, micW * 0.5f, 0f,
            intArrayOf(0xFF090D16.toInt(), 0xFF475569.toInt(), 0xFF1E293B.toInt(), 0xFF090D16.toInt()),
            floatArrayOf(0f, 0.35f, 0.72f, 1f),
            Shader.TileMode.CLAMP
        )
        rect.set(-micW * 0.5f, -micH * 0.45f, micW * 0.5f, micH * 0.55f)
        canvas.drawRoundRect(rect, micW * 0.45f, micW * 0.45f, paint)
        paint.shader = null

        // Bright silver-gray mesh grille upper half (super crisp & unmistakable!)
        paint.shader = LinearGradient(
            -micW * 0.46f, 0f, micW * 0.46f, 0f,
            intArrayOf(0xFF64748B.toInt(), 0xFFE2E8F0.toInt(), 0xFF475569.toInt()),
            null, Shader.TileMode.CLAMP
        )
        rect.set(-micW * 0.46f, -micH * 0.44f, micW * 0.46f, micH * 0.08f)
        canvas.drawRoundRect(rect, micW * 0.42f, micW * 0.42f, paint)
        paint.shader = null

        // Crisp dark mesh cross-hatch lines
        strokePaint.color = 0xFF0F172A.toInt()
        strokePaint.strokeWidth = max(1.2f, micW * 0.04f)
        for (k in 0..5) {
            val gy = -micH * 0.36f + k * (micH * 0.072f)
            canvas.drawLine(-micW * 0.40f, gy, micW * 0.40f, gy, strokePaint)
        }

        // Gold collar trim ring between grille & chassis
        paint.color = 0xFFF59E0B.toInt()
        canvas.drawRect(-micW * 0.49f, micH * 0.06f, micW * 0.49f, micH * 0.12f, paint)

        // Glowing LIVE emerald-green LED indicator dot pulsing with audio level
        val ledR = micW * 0.15f
        paint.shader = RadialGradient(
            0f, micH * 0.30f, ledR * 2.2f,
            intArrayOf(Color.argb((170 + 75 * beat).toInt().coerceAtMost(245), 34, 197, 94), Color.argb(0, 34, 197, 94)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(0f, micH * 0.30f, ledR * 2.2f, paint)
        paint.shader = null
        paint.color = 0xFF4ADE80.toInt()
        canvas.drawCircle(0f, micH * 0.30f, ledR, paint)

        canvas.restore()
    }

    private fun fitTextSize(tp: TextPaint, text: String, maxWidth: Float, startSize: Float): Float {
        var sz = startSize
        tp.textSize = sz
        while (sz > 6f && tp.measureText(text) > maxWidth) {
            sz -= 0.7f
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

}
