package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Ultra-Premium 4K-style Tech YouTube Creator Studio Backdrop Renderer.
 *
 * Includes:
 * - 3 distinct top studio lights with realistic metal housings & volumetric light beams:
 *     1. Top-left corner: Electric Cyan-Blue (#22D3EE)
 *     2. Top-center: Crisp Warm-Gold / White Key-Light (#FEF08A)
 *     3. Top-right corner: Vibrant Magenta-Violet (#E879F9)
 * - Backlit architectural studio wall logo plaque displaying:
 *     "মো: আনোয়ার বকসী" and "01601188166"
 * - Recessed walnut acoustic wood-slat wings with subtle brass trim rails
 * - Soundproof hexagonal acoustic center wall with depth shading
 * - Dual flanking RGB vertical LED light tubes
 * - Reflective dark slate perspective studio floor matching the 3 overhead light colors
 */
object TechStudioBackdropRenderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rect = RectF()

    const val DEFAULT_STUDIO_LOGO_NAME = "মো: আনোয়ার বকসী"
    const val DEFAULT_STUDIO_LOGO_PHONE = "01601188166"

    private var cachedBackdrop: Bitmap? = null
    private var cachedW = 0
    private var cachedH = 0
    private var cachedTypefaceHash = 0
    private var cachedBgVersion = -1
    private var cachedBrandName = ""
    private var cachedBrandPhone = ""
    private var cachedShowWallLogo = true

    @Synchronized
    private fun ensureStaticBackdrop(
        w: Int,
        h: Int,
        bengaliTypeface: Typeface,
        context: Context?,
        customBgVersion: Int,
        brandName: String,
        brandPhone: String,
        showWallLogo: Boolean,
        isPreview: Boolean
    ): Bitmap {
        val tfHash = System.identityHashCode(bengaliTypeface)
        val existing = cachedBackdrop
        if (
            existing != null && !existing.isRecycled &&
            cachedW == w && cachedH == h &&
            cachedTypefaceHash == tfHash &&
            cachedBgVersion == customBgVersion &&
            cachedBrandName == brandName &&
            cachedBrandPhone == brandPhone &&
            cachedShowWallLogo == showWallLogo
        ) {
            return existing
        }
        val customBgBmp = if (isPreview) {
            StudioBackgroundManager.getCachedCustomBackground()
        } else if (context != null) {
            StudioBackgroundManager.loadCustomBackground(context)
        } else null
        val bmp = Bitmap.createBitmap(w.coerceAtLeast(16), h.coerceAtLeast(16), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        drawStaticStudioLayers(
            canvas = c,
            w = w.toFloat(),
            h = h.toFloat(),
            bengaliTypeface = bengaliTypeface,
            customBgBmp = customBgBmp,
            brandName = brandName,
            brandPhone = brandPhone,
            showWallLogo = showWallLogo
        )
        cachedBackdrop = bmp
        cachedW = w
        cachedH = h
        cachedTypefaceHash = tfHash
        cachedBgVersion = customBgVersion
        cachedBrandName = brandName
        cachedBrandPhone = brandPhone
        cachedShowWallLogo = showWallLogo
        return bmp
    }

    fun drawStudioBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        t: Float,
        beat: Float,
        bengaliTypeface: Typeface = Typeface.SANS_SERIF,
        context: Context? = null,
        customBgVersion: Int = StudioBackgroundManager.currentVersion(),
        brandName: String = DEFAULT_STUDIO_LOGO_NAME,
        brandPhone: String = DEFAULT_STUDIO_LOGO_PHONE,
        showWallLogo: Boolean = true,
        isPreview: Boolean = false
    ) {
        val safeBeat = beat.coerceIn(0f, 1f)
        val isPortrait = h > w * 1.05f
        val horizonY = if (isPortrait) h * 0.72f else h * 0.68f
        val maxSide = if (isPreview) 640f else max(w, h)
        val scale = (maxSide / max(w, h).coerceAtLeast(1f)).coerceAtMost(1f)
        val iw = (w * scale).toInt().coerceAtLeast(16)
        val ih = (h * scale).toInt().coerceAtLeast(16)
        val cleanName = brandName.trim().ifBlank { DEFAULT_STUDIO_LOGO_NAME }
        val cleanPhone = brandPhone.trim().ifBlank { DEFAULT_STUDIO_LOGO_PHONE }

        // Always clear opaque base first so NO frame can ever carry alpha-black holes into MP4!
        canvas.drawColor(0xFF060C1A.toInt())

        // Blit the cached 4K studio (or custom background image + all 3 top studio lights!)
        val staticBmp = ensureStaticBackdrop(
            w = iw,
            h = ih,
            bengaliTypeface = bengaliTypeface,
            context = context,
            customBgVersion = customBgVersion,
            brandName = cleanName,
            brandPhone = cleanPhone,
            showWallLogo = showWallLogo,
            isPreview = isPreview
        )
        val blitPaint = Paint(Paint.FILTER_BITMAP_FLAG)
        if (iw != w.toInt() || ih != h.toInt()) {
            canvas.drawBitmap(staticBmp, null, RectF(0f, 0f, w, h), blitPaint)
        } else {
            canvas.drawBitmap(staticBmp, 0f, 0f, blitPaint)
        }

        // Lightweight animated overlays using local Paint/RectF (100% thread-safe!)
        val localPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val localRect = RectF()
        val tubePulse = (0.14f + 0.16f * safeBeat + 0.05f * sin(t * 1.4f)).coerceIn(0f, 0.35f)
        val tubeW = (w * 0.0085f).coerceIn(4f, 10f)
        val lx = if (isPortrait) w * 0.048f else w * 0.038f
        val rx = if (isPortrait) w * 0.952f else w * 0.962f
        val tubeTop = h * 0.10f
        val tubeBot = horizonY - h * 0.03f
        localPaint.color = Color.argb((tubePulse * 255).toInt(), 34, 211, 238)
        localRect.set(lx - tubeW * 0.75f, tubeTop, lx + tubeW * 0.75f, tubeBot)
        canvas.drawRoundRect(localRect, tubeW, tubeW, localPaint)
        localPaint.color = Color.argb((tubePulse * 240).toInt(), 232, 121, 249)
        localRect.set(rx - tubeW * 0.75f, tubeTop, rx + tubeW * 0.75f, tubeBot)
        canvas.drawRoundRect(localRect, tubeW, tubeW, localPaint)

        // Animated mini shelf EQ bars
        val shelfY = if (isPortrait) horizonY * 0.36f else horizonY * 0.44f
        val shelfLeft = if (isPortrait) w * 0.26f else w * 0.31f
        val shelfRight = if (isPortrait) w * 0.74f else w * 0.69f
        val shelfW = shelfRight - shelfLeft
        val eqBaseX = shelfRight - shelfW * 0.18f
        localPaint.color = Color.argb(95, 34, 211, 238)
        for (i in 0..3) {
            val bh = (10f + 10f * abs(sin(t * 1.4f + i * 0.9f)))
            localRect.set(eqBaseX + i * 8f, shelfY - bh, eqBaseX + i * 8f + 5f, shelfY)
            canvas.drawRoundRect(localRect, 2f, 2f, localPaint)
        }

        // Subtle breathing shimmer alpha across the 3 top studio light bulbs
        val bulbR = (min(w, h) * 0.024f).coerceIn(12f, 24f)
        val bPulse = (0.12f + 0.14f * sin(t * 1.8f)).coerceIn(0f, 0.30f)
        localPaint.color = Color.argb((bPulse * 255).toInt(), 255, 255, 255)
        canvas.drawCircle(w * 0.09f, h * 0.025f, bulbR, localPaint)
        canvas.drawCircle(w * 0.50f, h * 0.026f, bulbR * 1.25f, localPaint)
        canvas.drawCircle(w * 0.91f, h * 0.025f, bulbR, localPaint)
    }

    private fun drawCenterCropBitmap(canvas: Canvas, bmp: Bitmap, dstW: Float, dstH: Float) {
        val srcW = bmp.width.toFloat().coerceAtLeast(1f)
        val srcH = bmp.height.toFloat().coerceAtLeast(1f)
        val srcAspect = srcW / srcH
        val dstAspect = dstW / dstH.coerceAtLeast(1f)
        val srcRect = if (srcAspect > dstAspect) {
            val cropW = srcH * dstAspect
            val left = ((srcW - cropW) * 0.5f).toInt()
            Rect(left, 0, (left + cropW).toInt().coerceAtMost(bmp.width), bmp.height)
        } else {
            val cropH = srcW / dstAspect
            val top = ((srcH - cropH) * 0.5f).toInt()
            Rect(0, top, bmp.width, (top + cropH).toInt().coerceAtMost(bmp.height))
        }
        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bmp, srcRect, RectF(0f, 0f, dstW, dstH), bmpPaint)
    }

    private fun drawStaticStudioLayers(
        canvas: Canvas,
        w: Float,
        h: Float,
        bengaliTypeface: Typeface,
        customBgBmp: Bitmap?,
        brandName: String,
        brandPhone: String,
        showWallLogo: Boolean
    ) {
        val isPortrait = h > w * 1.05f
        val horizonY = if (isPortrait) h * 0.72f else h * 0.68f
        val hasCustomBg = customBgBmp != null && !customBgBmp.isRecycled

        if (hasCustomBg) {
            // Custom user-picked studio background image filled cleanly CENTER_CROP
            canvas.drawColor(0xFF040710.toInt())
            drawCenterCropBitmap(canvas, customBgBmp!!, w, h)
            // Subtle dark cinema scrim so scripts, slides & lights pop crisply
            paint.shader = LinearGradient(
                0f, 0f, 0f, h,
                intArrayOf(
                    Color.argb(128, 4, 8, 18),
                    Color.argb(72, 6, 12, 26),
                    Color.argb(140, 4, 7, 16)
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, paint)
            paint.shader = null
        } else {
            // 1. Deep 4K Cinema-Dark Studio Base Wall
            paint.shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(0xFF040710.toInt(), 0xFF0B1426.toInt(), 0xFF050914.toInt()),
                floatArrayOf(0f, 0.50f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, paint)
            paint.shader = null

            // 2. Recessed Walnut Acoustic Wood-Slat Wall Panels (Left & Right Wings)
            drawAcousticWoodSlats(canvas, w, horizonY, isPortrait)

            // 3. Center Soundproof Hexagonal Acoustic Tile Grid
            drawHexAcousticCenterWall(canvas, w, horizonY, isPortrait, 0f)

            // 4. Brushed Champagne-Gold Horizontal Wall Rail Trim (architectural polish)
            val railY = horizonY * 0.14f
            paint.shader = LinearGradient(
                0f, railY, w, railY,
                intArrayOf(
                    Color.argb(25, 251, 191, 36),
                    Color.argb(120, 251, 191, 36),
                    Color.argb(150, 255, 255, 255),
                    Color.argb(120, 251, 191, 36),
                    Color.argb(25, 251, 191, 36)
                ),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, railY, w, railY + 2f, paint)
            paint.shader = null
        }

        // 5. Dual Flanking Vertical RGB LED Tubes (Cyan left, Violet right — ALWAYS kept on!)
        drawVerticalLedTube(
            canvas = canvas,
            x = if (isPortrait) w * 0.048f else w * 0.038f,
            topY = h * 0.10f,
            bottomY = horizonY - h * 0.03f,
            tubeW = (w * 0.0085f).coerceIn(4f, 10f),
            coreColor = 0xFF22D3EE.toInt(),
            glowColor = 0xFF0284C7.toInt(),
            intensity = 0.88f,
            w = w
        )
        drawVerticalLedTube(
            canvas = canvas,
            x = if (isPortrait) w * 0.952f else w * 0.962f,
            topY = h * 0.10f,
            bottomY = horizonY - h * 0.03f,
            tubeW = (w * 0.0085f).coerceIn(4f, 10f),
            coreColor = 0xFFE879F9.toInt(),
            glowColor = 0xFFA21CAF.toInt(),
            intensity = 0.86f,
            w = w
        )

        // 6. Backlit Premium Studio Wall Logo Plaque (dynamic custom Name & Phone, optional ON/OFF!)
        if (showWallLogo) {
            drawStudioWallLogo(canvas, w, horizonY, isPortrait, bengaliTypeface, 0f, brandName, brandPhone)
        }

        // 7. Three Glowing Top Studio Spotlights + Volumetric Cones (ALWAYS kept on custom bg too!)
        drawTopSpotlightCone(
            canvas = canvas,
            srcX = w * 0.09f,
            srcY = h * 0.012f,
            targetX = w * 0.28f,
            targetY = horizonY + h * 0.06f,
            spreadW = w * 0.34f,
            coreColor = 0xFF22D3EE.toInt(),
            beamColor = 0xFF06B6D4.toInt(),
            intensity = 0.94f,
            fixtureRadius = (min(w, h) * 0.026f).coerceIn(14f, 28f)
        )
        drawTopSpotlightCone(
            canvas = canvas,
            srcX = w * 0.50f,
            srcY = h * 0.010f,
            targetX = w * 0.50f,
            targetY = horizonY + h * 0.08f,
            spreadW = w * 0.44f,
            coreColor = 0xFFFFFBEB.toInt(),
            beamColor = 0xFFFDE047.toInt(),
            intensity = 0.96f,
            fixtureRadius = (min(w, h) * 0.028f).coerceIn(15f, 30f),
            isCenterKeyLight = true
        )
        drawTopSpotlightCone(
            canvas = canvas,
            srcX = w * 0.91f,
            srcY = h * 0.012f,
            targetX = w * 0.72f,
            targetY = horizonY + h * 0.06f,
            spreadW = w * 0.34f,
            coreColor = 0xFFF0ABFC.toInt(),
            beamColor = 0xFFD946EF.toInt(),
            intensity = 0.94f,
            fixtureRadius = (min(w, h) * 0.026f).coerceIn(14f, 28f)
        )

        if (!hasCustomBg) {
            // 8. Studio Glass Shelf & Warm Accent Lamp
            drawBackgroundTechShelf(canvas, w, horizonY, isPortrait, 0f)

            // 9. Reflective Dark Slate Studio Floor matching the 3 Top Light Colors
            paint.shader = LinearGradient(
                0f, horizonY, 0f, h,
                intArrayOf(0xFF0C1424.toInt(), 0xFF04060C.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, horizonY, w, h, paint)
            paint.shader = null

            // Baseboard RGB Reflection Strip (Cyan -> Gold -> Magenta)
            paint.shader = LinearGradient(
                0f, horizonY - 2f, w, horizonY - 2f,
                intArrayOf(
                    Color.argb(150, 34, 211, 238),
                    Color.argb(165, 250, 204, 21),
                    Color.argb(150, 232, 121, 249)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, horizonY - 2f, w, horizonY + 2.5f, paint)
            paint.shader = null

            // Crisp subtle floor perspective grid lines
            val vpX = w * 0.5f
            strokePaint.strokeWidth = 1.25f
            for (i in -5..5) {
                strokePaint.color = Color.argb(30, 148, 163, 184)
                canvas.drawLine(vpX + i * (w * 0.042f), horizonY + 2f, vpX + i * (w * 0.148f), h, strokePaint)
            }
            val floorH = h - horizonY
            for (frac in floatArrayOf(0.14f, 0.34f, 0.58f, 0.84f)) {
                val gy = horizonY + floorH * frac
                strokePaint.color = Color.argb((28 * (1f - frac * 0.45f)).toInt(), 148, 163, 184)
                canvas.drawLine(0f, gy, w, gy, strokePaint)
            }

            // Soft floor light pools under the 3 overhead lights
            drawFloorLightPool(canvas, w * 0.25f, horizonY + floorH * 0.12f, w * 0.22f, Color.argb(36, 34, 211, 238))
            drawFloorLightPool(canvas, w * 0.50f, horizonY + floorH * 0.16f, w * 0.28f, Color.argb(32, 253, 224, 71))
            drawFloorLightPool(canvas, w * 0.75f, horizonY + floorH * 0.12f, w * 0.22f, Color.argb(36, 232, 121, 249))
        }

        // 10. Clean Cinema Edge Vignette
        paint.shader = RadialGradient(
            w * 0.50f, h * 0.44f, max(w, h) * 0.82f,
            intArrayOf(Color.argb(0, 0, 0, 0), Color.argb(if (hasCustomBg) 95 else 115, 2, 4, 10)),
            floatArrayOf(0.56f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
    }

    private fun drawTopSpotlightCone(
        canvas: Canvas,
        srcX: Float,
        srcY: Float,
        targetX: Float,
        targetY: Float,
        spreadW: Float,
        coreColor: Int,
        beamColor: Int,
        intensity: Float,
        fixtureRadius: Float,
        isCenterKeyLight: Boolean = false
    ) {
        val r = Color.red(beamColor)
        val g = Color.green(beamColor)
        val b = Color.blue(beamColor)

        // Volumetric light cone sweeping cleanly down from top fixture
        path.reset()
        path.moveTo(srcX - fixtureRadius * 0.9f, srcY + fixtureRadius * 0.45f)
        path.lineTo(srcX + fixtureRadius * 0.9f, srcY + fixtureRadius * 0.45f)
        path.lineTo(targetX + spreadW * 0.5f, targetY)
        path.lineTo(targetX - spreadW * 0.5f, targetY)
        path.close()

        paint.shader = LinearGradient(
            srcX, srcY, targetX, targetY,
            intArrayOf(
                Color.argb((118f * intensity).toInt().coerceIn(55, 145), r, g, b),
                Color.argb((42f * intensity).toInt().coerceIn(20, 62), r, g, b),
                Color.argb(0, r, g, b)
            ),
            floatArrayOf(0f, 0.46f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, paint)
        paint.shader = null

        // Bright soft halo directly around the lamp lens
        val haloR = fixtureRadius * (if (isCenterKeyLight) 4.4f else 3.8f)
        paint.shader = RadialGradient(
            srcX, srcY + fixtureRadius * 0.5f, haloR,
            intArrayOf(
                Color.argb((195f * intensity).toInt().coerceIn(120, 235), Color.red(coreColor), Color.green(coreColor), Color.blue(coreColor)),
                Color.argb((90f * intensity).toInt().coerceIn(40, 120), r, g, b),
                Color.argb(0, r, g, b)
            ),
            floatArrayOf(0f, 0.34f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(srcX, srcY + fixtureRadius * 0.5f, haloR, paint)
        paint.shader = null

        // Realistic metallic studio ceiling lamp housing / bar
        paint.color = 0xFF0F172A.toInt()
        if (isCenterKeyLight) {
            // Sleek rectangular overhead key-light softbox panel
            val pw = fixtureRadius * 3.8f
            val ph = fixtureRadius * 0.85f
            rect.set(srcX - pw * 0.5f, srcY - 2f, srcX + pw * 0.5f, srcY + ph)
            canvas.drawRoundRect(rect, ph * 0.4f, ph * 0.4f, paint)
            strokePaint.color = 0xFF475569.toInt()
            strokePaint.strokeWidth = 1.8f
            canvas.drawRoundRect(rect, ph * 0.4f, ph * 0.4f, strokePaint)

            // Glowing white-gold diffuser lens strip
            paint.color = coreColor
            rect.set(srcX - pw * 0.42f, srcY + ph * 0.38f, srcX + pw * 0.42f, srcY + ph * 0.96f)
            canvas.drawRoundRect(rect, ph * 0.3f, ph * 0.3f, paint)
        } else {
            // Sleek angled corner spotlight can
            val angleDeg = if (srcX < targetX) -22f else 22f
            canvas.save()
            canvas.translate(srcX, srcY + fixtureRadius * 0.3f)
            canvas.rotate(angleDeg)
            rect.set(-fixtureRadius * 0.95f, -fixtureRadius * 0.45f, fixtureRadius * 0.95f, fixtureRadius * 0.72f)
            canvas.drawRoundRect(rect, fixtureRadius * 0.42f, fixtureRadius * 0.42f, paint)
            strokePaint.color = 0xFF64748B.toInt()
            strokePaint.strokeWidth = 1.8f
            canvas.drawRoundRect(rect, fixtureRadius * 0.42f, fixtureRadius * 0.42f, strokePaint)

            // Glowing colored lens bulb
            paint.color = coreColor
            rect.set(-fixtureRadius * 0.72f, fixtureRadius * 0.35f, fixtureRadius * 0.72f, fixtureRadius * 0.78f)
            canvas.drawOval(rect, paint)
            canvas.restore()
        }
    }

    private fun buildCrestMonogram(name: String): String {
        val clean = name.trim()
        if (clean == DEFAULT_STUDIO_LOGO_NAME || clean.isBlank()) return "AB"
        val words = clean
            .replace(Regex("^(মো:|মোঃ|ডা:|ইঞ্জি:|Md\\.?|Mr\\.?|Ms\\.?)\\s*", RegexOption.IGNORE_CASE), "")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        return when {
            words.size >= 2 -> "${words[0].first()}${words[1].first()}".uppercase()
            words.size == 1 -> words[0].take(2).uppercase()
            else -> "AB"
        }
    }

    /**
     * Backlit glass/aluminum studio logo wall plaque displaying custom Name & Phone.
     */
    private fun drawStudioWallLogo(
        canvas: Canvas,
        w: Float,
        horizonY: Float,
        isPortrait: Boolean,
        bengaliTypeface: Typeface,
        t: Float,
        brandName: String,
        brandPhone: String
    ) {
        val plaqueW = if (isPortrait) (w * 0.56f).coerceIn(220f, 520f) else (w * 0.38f).coerceIn(260f, 520f)
        val plaqueH = if (isPortrait) (plaqueW * 0.25f).coerceIn(66f, 128f) else (plaqueW * 0.24f).coerceIn(68f, 120f)
        val cx = w * 0.50f
        val cy = if (isPortrait) horizonY * 0.145f else horizonY * 0.165f
        val left = cx - plaqueW * 0.5f
        val top = cy - plaqueH * 0.5f
        val right = cx + plaqueW * 0.5f
        val bottom = cy + plaqueH * 0.5f
        val corner = plaqueH * 0.22f

        val pulse = 0.78f + 0.22f * sin(t * 2.0f)

        // Subtle backlit cyan/gold halo directly behind the studio wall sign
        paint.shader = RadialGradient(
            cx, cy, plaqueW * 0.62f,
            intArrayOf(
                Color.argb((72 * pulse).toInt(), 34, 211, 238),
                Color.argb((32 * pulse).toInt(), 251, 191, 36),
                Color.argb(0, 0, 0, 0)
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawOval(left - plaqueW * 0.18f, top - plaqueH * 0.45f, right + plaqueW * 0.18f, bottom + plaqueH * 0.45f, paint)
        paint.shader = null

        // Brushed obsidian-glass studio sign plate
        rect.set(left, top, right, bottom)
        paint.shader = LinearGradient(
            left, top, right, bottom,
            intArrayOf(Color.argb(228, 10, 17, 32), Color.argb(232, 18, 28, 52), Color.argb(228, 10, 17, 32)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(rect, corner, corner, paint)
        paint.shader = null

        // Premium champagne-gold / cyan neon frame border
        strokePaint.shader = LinearGradient(
            left, top, right, bottom,
            intArrayOf(0xFF22D3EE.toInt(), 0xFFFBBF24.toInt(), 0xFFE879F9.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        strokePaint.strokeWidth = max(2f, plaqueH * 0.032f)
        canvas.drawRoundRect(rect, corner, corner, strokePaint)
        strokePaint.shader = null

        // Geometric circular tech logo crest on the left inside the plaque
        val crestR = plaqueH * 0.31f
        val crestCx = left + plaqueH * 0.46f
        val crestCy = cy
        paint.shader = LinearGradient(
            crestCx - crestR, crestCy - crestR, crestCx + crestR, crestCy + crestR,
            intArrayOf(0xFF06B6D4.toInt(), 0xFFF59E0B.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(crestCx, crestCy, crestR, paint)
        paint.shader = null
        paint.color = 0xFF0A1120.toInt()
        canvas.drawCircle(crestCx, crestCy, crestR * 0.78f, paint)

        val monogram = buildCrestMonogram(brandName)
        textPaint.typeface = Typeface.create(bengaliTypeface, Typeface.BOLD)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = 0xFFFDE047.toInt()
        textPaint.textSize = fitTextSize(textPaint, monogram, crestR * 1.32f, crestR * 0.88f)
        val abFm = textPaint.fontMetrics
        canvas.drawText(monogram, crestCx, crestCy - (abFm.ascent + abFm.descent) * 0.5f, textPaint)

        // Text area to the right of the circular crest
        val textLeft = crestCx + crestR + plaqueH * 0.18f
        val textMaxW = (right - textLeft - plaqueH * 0.20f).coerceAtLeast(60f)
        val textCx = textLeft + textMaxW * 0.5f

        // Dynamic Brand Name
        textPaint.typeface = Typeface.create(bengaliTypeface, Typeface.BOLD)
        textPaint.color = 0xFFFFFBEB.toInt()
        textPaint.setShadowLayer(4f, 0f, 1.5f, Color.argb(180, 0, 0, 0))
        textPaint.textSize = fitTextSize(textPaint, brandName, textMaxW, plaqueH * 0.34f)
        val nFm = textPaint.fontMetrics
        canvas.drawText(brandName, textCx, top + plaqueH * 0.38f - (nFm.ascent + nFm.descent) * 0.5f, textPaint)

        // Dynamic Brand Phone
        textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.color = 0xFF38BDF8.toInt()
        textPaint.textSize = fitTextSize(textPaint, brandPhone, textMaxW, plaqueH * 0.25f)
        val pFm = textPaint.fontMetrics
        canvas.drawText(brandPhone, textCx, top + plaqueH * 0.72f - (pFm.ascent + pFm.descent) * 0.5f, textPaint)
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

    private fun drawAcousticWoodSlats(canvas: Canvas, w: Float, horizonY: Float, isPortrait: Boolean) {
        val wingW = if (isPortrait) w * 0.19f else w * 0.22f
        val slatSpacing = (wingW / 9f).coerceAtLeast(10f)
        val slatW = slatSpacing * 0.58f

        val wings = arrayOf(0f to wingW, (w - wingW) to w)
        wings.forEach { (startX, endX) ->
            paint.color = Color.argb(228, 4, 7, 14)
            canvas.drawRect(startX, 0f, endX, horizonY, paint)

            var x = startX + slatSpacing * 0.25f
            while (x + slatW <= endX) {
                paint.shader = LinearGradient(
                    x, 0f, x + slatW, 0f,
                    intArrayOf(0xFF1F1612.toInt(), 0xFF3D2B22.toInt(), 0xFF160F0D.toInt()),
                    floatArrayOf(0f, 0.38f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(x, 0f, x + slatW, horizonY, paint)
                paint.shader = null

                paint.color = Color.argb(46, 251, 191, 36)
                canvas.drawRect(x + slatW - 1.3f, 0f, x + slatW, horizonY, paint)
                x += slatSpacing
            }

            // Recessed brushed metallic vertical trim border
            paint.color = Color.argb(145, 71, 85, 105)
            val borderX = if (startX == 0f) endX - 3.5f else startX
            canvas.drawRect(borderX, 0f, borderX + 3.5f, horizonY, paint)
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
                paint.color = Color.argb((14 + (shade * 18).toInt()), 30, 58, 108)
                canvas.drawPath(path, paint)

                strokePaint.color = Color.argb((24 + (shade * 26).toInt()), 56, 189, 248)
                canvas.drawPath(path, strokePaint)
                cx += dx
            }
            cy += dy
            row++
        }
        canvas.restore()
    }

    private fun drawBackgroundTechShelf(canvas: Canvas, w: Float, horizonY: Float, isPortrait: Boolean, t: Float) {
        val shelfY = if (isPortrait) horizonY * 0.36f else horizonY * 0.44f
        val shelfLeft = if (isPortrait) w * 0.26f else w * 0.31f
        val shelfRight = if (isPortrait) w * 0.74f else w * 0.69f
        val shelfW = shelfRight - shelfLeft

        paint.color = Color.argb(150, 15, 23, 42)
        rect.set(shelfLeft, shelfY, shelfRight, shelfY + 6f)
        canvas.drawRoundRect(rect, 3f, 3f, paint)
        paint.color = Color.argb(72, 251, 191, 36)
        canvas.drawRect(shelfLeft + 8f, shelfY + 6f, shelfRight - 8f, shelfY + 8f, paint)

        val lampX = shelfLeft + shelfW * 0.14f
        paint.color = Color.argb(145, 30, 41, 59)
        rect.set(lampX - 10f, shelfY - 26f, lampX + 10f, shelfY)
        canvas.drawRoundRect(rect, 4f, 4f, paint)
        paint.shader = RadialGradient(
            lampX, shelfY - 18f, 26f,
            intArrayOf(Color.argb(80, 251, 191, 36), Color.argb(0, 251, 191, 36)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(lampX, shelfY - 18f, 26f, paint)
        paint.shader = null

        val eqBaseX = shelfRight - shelfW * 0.18f
        for (i in 0..3) {
            val bh = (10f + 10f * abs(sin(t * 1.4f + i * 0.9f)))
            paint.color = Color.argb(70, 34, 211, 238)
            rect.set(eqBaseX + i * 8f, shelfY - bh, eqBaseX + i * 8f + 5f, shelfY)
            canvas.drawRoundRect(rect, 2f, 2f, paint)
        }
    }

    private fun drawFloorLightPool(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        paint.shader = RadialGradient(
            cx, cy, r,
            intArrayOf(color, Color.argb(0, 0, 0, 0)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawOval(cx - r, cy - r * 0.38f, cx + r, cy + r * 0.38f, paint)
        paint.shader = null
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
        val alpha = (95f * intensity).toInt().coerceIn(45, 138)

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

        paint.color = 0xFF0F172A.toInt()
        rect.set(x - tubeW * 0.85f, topY - 4f, x + tubeW * 0.85f, bottomY + 4f)
        canvas.drawRoundRect(rect, tubeW, tubeW, paint)

        paint.color = Color.argb((230 * intensity).toInt().coerceIn(165, 255), Color.red(coreColor), Color.green(coreColor), Color.blue(coreColor))
        rect.set(x - tubeW * 0.45f, topY, x + tubeW * 0.45f, bottomY)
        canvas.drawRoundRect(rect, tubeW * 0.5f, tubeW * 0.5f, paint)

        paint.color = Color.argb(220, 255, 255, 255)
        rect.set(x - tubeW * 0.16f, topY + 6f, x + tubeW * 0.16f, bottomY - 6f)
        canvas.drawRoundRect(rect, tubeW * 0.2f, tubeW * 0.2f, paint)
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
