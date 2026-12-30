package com.example.phpstudio

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.MotionSlide
import com.example.graphics.CashflowCornerLogoOverlay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Native 24 FPS Motion Graphics Canvas Renderer faithfully implementing motion_video.php primitives:
 * - drawPremiumStudioBackground & drawAiUniverseMosaic
 * - drawPremiumGraphicCard & drawSquareIconBadge
 * - drawOriginalBrandOrProduct (with safe custom SVG path parser — zero JS eval)
 * - drawSpotlightShowcase & drawAudioEqRing
 * - drawGlowingConnectorArrow & drawLogoDrawOnTrace
 * - drawAnimatedMouseCursor & drawInteractiveUiMockup
 * - drawFittedTypedText (Hind Siliguri Bengali shaping + auto-fit + typing animation)
 * - drawCashflowWatermark, drawChannelOutroOverlay & themed bottom progress bar
 * - easeOutBack spring animations
 */
class PhpCanvasRenderer(
    private val hindSiliguri: Typeface? = null
) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        isSubpixelText = true
        typeface = hindSiliguri ?: Typeface.DEFAULT_BOLD
    }
    private val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(hindSiliguri ?: Typeface.DEFAULT_BOLD, Typeface.BOLD)
    }

    fun easeOutBack(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        val c1 = 1.70158f
        val c3 = c1 + 1f
        return (1f + c3 * (t - 1f).pow(3) + c1 * (t - 1f).pow(2)).coerceAtLeast(0f)
    }

    fun easeOutCubic(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        return 1f - (1f - t).pow(3)
    }

    fun renderFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        slide: MotionSlide,
        slideProgress: Float,
        globalTimeSec: Float,
        beatLevel: Float,
        theme: PhpStudioTheme,
        brandName: String = "MotionVideoPro",
        showCashflowCornerLogo: Boolean = false,
        cornerLogoBitmap: Bitmap? = null,
        isFinalSlide: Boolean = false,
        slideIndex: Int = 0,
        totalSlides: Int = 1,
        overallProgress: Float = slideProgress,
        context: android.content.Context? = null,
        isEmptyState: Boolean = false
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val minDim = min(w, h)
        val isPortrait = h >= w * 1.15f
        val isSquare = kotlin.math.abs(w - h) < minDim * 0.16f

        if (isEmptyState) {
            drawEmptyBlueprintState(canvas, w, h, theme, globalTimeSec, minDim)
            return
        }

        val customSpec = BlueprintCustomSpec.fromJsonString(slide.phpCustomSpecJson)
        val title = slide.headline.ifBlank { slide.text }.trim()
        val subtitle = slide.phpSubtitle.trim()
        val cardStyle = slide.phpCardStyle.trim().lowercase().ifBlank { "spotlight" }
        val customColors = CustomCardColors.fromJsonString(slide.phpCustomCardColorsJson)
        val backdropKey = slide.phpBackdropKey.ifBlank {
            StudioBackdrops.detectBackdropKey("$title $subtitle", theme)
        }
        val baseBackdrop = StudioBackdrops.resolve(backdropKey, theme)
        val customTop = parseSafeColor(customSpec?.sceneTopHex)
        val customBot = parseSafeColor(customSpec?.sceneBottomHex)
        val customAcc = parseSafeColor(customSpec?.sceneAccentHex)
        val backdrop = if (customTop != null || customBot != null || customAcc != null) {
            val resolvedTop = customTop ?: baseBackdrop.topColor
            val resolvedBot = customBot ?: baseBackdrop.bottomColor
            val resolvedMid = blendColor(resolvedTop, resolvedBot, 0.5f)
            baseBackdrop.copy(
                topColor = resolvedTop,
                midColor = resolvedMid,
                bottomColor = resolvedBot,
                glowPrimary = customAcc?.let { withAlpha(it, 78) } ?: baseBackdrop.glowPrimary,
                isDark = isColorDark(resolvedMid)
            )
        } else baseBackdrop

        val effectiveIsDark = if (theme == PhpStudioTheme.LIGHT_CLEAN && customTop == null) false else backdrop.isDark
        val hasExplicitCustomVisual = customSpec != null && (
            customSpec.logo != null ||
                customSpec.drawOps.isNotEmpty() ||
                (customSpec.cartoon?.needed == true) ||
                slide.phpCustomSvgIcon.isNotBlank()
            )
        val showcase = if (hasExplicitCustomVisual) {
            ShowcaseMatch(
                primaryBrand = null,
                brands = emptyList(),
                contextIcons = emptyList(),
                isComparison = false,
                isFlow = false
            )
        } else {
            PhpBrandCatalog.resolveShowcase(title, subtitle, cardStyle)
        }
        val verdictUi = PhpBrandCatalog.detectVerdictAndUi(
            title = title,
            subtitle = subtitle,
            verdictHint = slide.phpVerdictHint,
            uiHint = slide.phpUiHint
        )

        val primaryColor = customColors?.accent ?: customAcc ?: theme.primary
        val borderColor = customColors?.border ?: customAcc?.let { withAlpha(it, 150) } ?: theme.cardBorder
        val textPrimary = customColors?.titleColor ?: if (effectiveIsDark) theme.textPrimary else 0xFF0F172A.toInt()
        val textSecondary = customColors?.subtitleColor ?: if (effectiveIsDark) theme.textSecondary else 0xFF334155.toInt()

        // 1. Studio Backdrop + optional AI Universe Mosaic
        drawPremiumStudioBackground(canvas, w, h, backdrop, theme, globalTimeSec, beatLevel)
        if (backdrop.showMosaic || backdrop.key == "studio_ai_mosaic") {
            drawAiUniverseMosaic(canvas, w, h, globalTimeSec, primaryColor)
        }

        // 2. Top metadata bar (slide pill + scene/BGM indicator + live EQ dot)
        val padX = w * 0.065f
        val topY = h * if (isPortrait) 0.055f else 0.06f
        val chipH = minDim * 0.062f
        val pillText = buildString {
            append("${slideIndex + 1} / ${max(1, totalSlides)} • ${cardStyle.uppercase()}")
            val bgm = customSpec?.soundMood?.ifBlank { slide.bgmMoodKey }.orEmpty()
            if (bgm.isNotBlank() && !bgm.equals("none", ignoreCase = true)) {
                append(" • ♪ ${bgm.uppercase().take(10)}")
            }
        }
        badgeTextPaint.textSize = chipH * 0.40f
        val pillW = (badgeTextPaint.measureText(pillText) + chipH * 1.1f).coerceAtMost(w * 0.72f)
        val pillPaintRect = RectF(padX, topY, padX + pillW, topY + chipH)
        fillPaint.color = withAlpha(primaryColor, if (effectiveIsDark) 42 else 28)
        canvas.drawRoundRect(pillPaintRect, chipH / 2f, chipH / 2f, fillPaint)
        borderPaint.color = withAlpha(primaryColor, 130)
        borderPaint.strokeWidth = max(1.5f, minDim * 0.0028f)
        canvas.drawRoundRect(pillPaintRect, chipH / 2f, chipH / 2f, borderPaint)
        badgeTextPaint.color = if (effectiveIsDark) theme.accent else theme.primary
        canvas.drawText(
            pillText,
            pillPaintRect.centerX(),
            pillPaintRect.centerY() + badgeTextPaint.textSize * 0.34f,
            badgeTextPaint
        )

        // Subtle animated live equalizer dot on top-right
        val eqCx = w - padX - minDim * 0.03f
        val eqCy = topY + chipH / 2f
        drawAudioEqRing(canvas, eqCx, eqCy, minDim * 0.028f, beatLevel, globalTimeSec, primaryColor, bars = 12)

        // 3. Main Hero Graphic Card with easeOutBack spring entrance
        val cardEnter = easeOutBack((slideProgress / 0.26f).coerceIn(0f, 1f))
        val cardMarginTop = topY + chipH + h * (if (isPortrait) 0.038f else 0.042f)
        val cardBottom = h * (if (isPortrait) 0.875f else 0.86f)
        val cardRect = RectF(padX, cardMarginTop, w - padX, cardBottom)

        canvas.save()
        val scale = 0.90f + 0.10f * cardEnter
        val shiftY = (1f - cardEnter) * h * 0.04f
        canvas.translate(cardRect.centerX(), cardRect.centerY() + shiftY)
        canvas.scale(scale, scale)
        canvas.translate(-cardRect.centerX(), -cardRect.centerY())

        drawPremiumGraphicCard(
            canvas = canvas,
            rect = cardRect,
            theme = theme,
            customColors = customColors,
            effectiveIsDark = effectiveIsDark,
            primaryColor = primaryColor,
            borderColor = borderColor,
            beatLevel = beatLevel,
            minDim = minDim
        )

        // 4. Showcase Visual Stage (Gemini Blueprint drawOps / custom logo / cartoon actor / SVG / EQ)
        val stageRect = if (isPortrait) {
            RectF(cardRect.left + cardRect.width() * 0.07f, cardRect.top + cardRect.height() * 0.05f, cardRect.right - cardRect.width() * 0.07f, cardRect.top + cardRect.height() * 0.44f)
        } else if (isSquare) {
            RectF(cardRect.left + cardRect.width() * 0.06f, cardRect.top + cardRect.height() * 0.05f, cardRect.right - cardRect.width() * 0.06f, cardRect.top + cardRect.height() * 0.44f)
        } else {
            RectF(cardRect.left + cardRect.width() * 0.045f, cardRect.top + cardRect.height() * 0.09f, cardRect.left + cardRect.width() * 0.44f, cardRect.bottom - cardRect.height() * 0.09f)
        }

        if (customSpec != null && hasExplicitCustomVisual) {
            drawBlueprintVisualStage(
                canvas = canvas,
                rect = stageRect,
                spec = customSpec,
                customSvgIcon = slide.phpCustomSvgIcon,
                emojiFallback = slide.emoji,
                primaryColor = primaryColor,
                secondaryColor = theme.secondary,
                slideProgress = slideProgress,
                globalTimeSec = globalTimeSec,
                beatLevel = beatLevel,
                effectiveIsDark = effectiveIsDark,
                minDim = minDim
            )
        } else {
            drawSpotlightShowcase(
                canvas = canvas,
                rect = stageRect,
                showcase = showcase,
                customSvgIcon = slide.phpCustomSvgIcon,
                emojiFallback = slide.emoji,
                primaryColor = primaryColor,
                secondaryColor = theme.secondary,
                slideProgress = slideProgress,
                globalTimeSec = globalTimeSec,
                beatLevel = beatLevel,
                effectiveIsDark = effectiveIsDark,
                minDim = minDim
            )
        }

        // 5. Text Area (Title + Subtitle + Verdict Badge + Interactive UI Mockup)
        val textLeft = if (isPortrait || isSquare) cardRect.left + cardRect.width() * 0.07f else stageRect.right + cardRect.width() * 0.045f
        val textRight = cardRect.right - cardRect.width() * 0.07f
        val textTop = if (isPortrait || isSquare) stageRect.bottom + cardRect.height() * 0.03f else cardRect.top + cardRect.height() * 0.12f
        val textWidth = max(80f, textRight - textLeft)

        var cursorY = textTop

        // Verdict pill badge
        if (verdictUi.verdict != VerdictKind.NONE && verdictUi.badgeText.isNotBlank()) {
            val badgePop = easeOutBack(((slideProgress - 0.10f) / 0.22f).coerceIn(0f, 1f))
            if (badgePop > 0.02f) {
                val bh = minDim * 0.062f
                badgeTextPaint.textSize = bh * 0.44f
                val bw = (badgeTextPaint.measureText(verdictUi.badgeText) + bh * 0.9f).coerceAtMost(textWidth)
                val bx = if (isPortrait || isSquare) cardRect.centerX() - bw / 2f else textLeft
                val br = RectF(bx, cursorY, bx + bw, cursorY + bh)
                canvas.save()
                canvas.scale(badgePop, badgePop, br.centerX(), br.centerY())
                fillPaint.color = withAlpha(verdictUi.badgeColor, if (effectiveIsDark) 52 else 36)
                canvas.drawRoundRect(br, bh / 2f, bh / 2f, fillPaint)
                borderPaint.color = verdictUi.badgeColor
                borderPaint.strokeWidth = max(2f, minDim * 0.0032f)
                canvas.drawRoundRect(br, bh / 2f, bh / 2f, borderPaint)
                badgeTextPaint.color = if (effectiveIsDark) Color.WHITE else verdictUi.badgeColor
                canvas.drawText(verdictUi.badgeText, br.centerX(), br.centerY() + badgeTextPaint.textSize * 0.34f, badgeTextPaint)
                canvas.restore()
                cursorY += bh + minDim * 0.028f
            }
        }

        // Accent divider bar under badge
        val barProgress = easeOutCubic(((slideProgress - 0.08f) / 0.28f).coerceIn(0f, 1f))
        val barW = textWidth * 0.22f * barProgress
        val barX = if (isPortrait || isSquare) cardRect.centerX() - barW / 2f else textLeft
        fillPaint.color = primaryColor
        canvas.drawRoundRect(
            RectF(barX, cursorY, barX + barW, cursorY + max(4f, minDim * 0.008f)),
            8f, 8f, fillPaint
        )
        cursorY += minDim * 0.032f

        // Title with auto-fit + typing animation + Hind Siliguri shaping
        val align = if (isPortrait || isSquare) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL
        val titleMaxH = if (subtitle.isNotBlank()) cardRect.bottom - cursorY - minDim * 0.26f else cardRect.bottom - cursorY - minDim * 0.14f
        val titleUsedH = drawFittedTypedText(
            canvas = canvas,
            text = title,
            left = textLeft,
            top = cursorY,
            maxWidth = textWidth,
            maxHeight = max(60f, titleMaxH),
            baseTextSize = minDim * (if (isPortrait) 0.086f else 0.072f),
            minTextSize = minDim * 0.036f,
            color = textPrimary,
            alignment = align,
            bold = true,
            revealProgress = ((slideProgress - 0.05f) / 0.38f).coerceIn(0f, 1f)
        )
        cursorY += titleUsedH + minDim * 0.026f

        // Subtitle
        if (subtitle.isNotBlank()) {
            val subUsedH = drawFittedTypedText(
                canvas = canvas,
                text = subtitle,
                left = textLeft,
                top = cursorY,
                maxWidth = textWidth,
                maxHeight = max(48f, cardRect.bottom - cursorY - minDim * 0.14f),
                baseTextSize = minDim * (if (isPortrait) 0.044f else 0.038f),
                minTextSize = minDim * 0.024f,
                color = textSecondary,
                alignment = align,
                bold = false,
                revealProgress = ((slideProgress - 0.20f) / 0.40f).coerceIn(0f, 1f)
            )
            cursorY += subUsedH + minDim * 0.024f
        }

        // Subtle scene/cartoon direction tag from Gemini blueprint (when present)
        val dirNote = buildString {
            val c = customSpec?.cartoon
            if (c != null && c.needed) {
                val roleLabel = c.role.ifBlank { c.type }.trim()
                if (roleLabel.isNotBlank()) append("● $roleLabel")
                if (c.pose.isNotBlank()) append(" • ${c.pose}")
                if (c.action.isNotBlank()) append(" — ${c.action.take(28)}")
            } else if (!customSpec?.sceneDescription.isNullOrBlank()) {
                append(customSpec?.sceneDescription?.take(46).orEmpty())
            }
        }
        if (dirNote.isNotBlank() && cursorY + minDim * 0.055f < cardRect.bottom - minDim * 0.03f) {
            val tagH = minDim * 0.052f
            badgeTextPaint.textSize = tagH * 0.42f
            val tagW = (badgeTextPaint.measureText(dirNote) + tagH * 0.85f).coerceAtMost(textWidth)
            val tagX = if (isPortrait || isSquare) cardRect.centerX() - tagW / 2f else textLeft
            val tagRect = RectF(tagX, cursorY, tagX + tagW, cursorY + tagH)
            fillPaint.color = withAlpha(primaryColor, if (effectiveIsDark) 34 else 24)
            canvas.drawRoundRect(tagRect, tagH / 2f, tagH / 2f, fillPaint)
            borderPaint.color = withAlpha(primaryColor, 110)
            borderPaint.strokeWidth = 1.6f
            canvas.drawRoundRect(tagRect, tagH / 2f, tagH / 2f, borderPaint)
            badgeTextPaint.color = if (effectiveIsDark) textSecondary else textPrimary
            canvas.drawText(dirNote, tagRect.centerX(), tagRect.centerY() + badgeTextPaint.textSize * 0.34f, badgeTextPaint)
            cursorY += tagH + minDim * 0.022f
        }

        // Interactive UI Mockup + Animated Mouse Cursor
        if (verdictUi.showUiMockup && verdictUi.mockupType.isNotBlank()) {
            val mockH = minDim * 0.086f
            if (cursorY + mockH < cardRect.bottom - minDim * 0.028f) {
                val mockW = min(textWidth, minDim * 0.62f)
                val mockX = if (isPortrait || isSquare) cardRect.centerX() - mockW / 2f else textLeft
                val mockRect = RectF(mockX, cursorY, mockX + mockW, cursorY + mockH)
                drawInteractiveUiMockup(
                    canvas = canvas,
                    rect = mockRect,
                    verdictUi = verdictUi,
                    primaryColor = primaryColor,
                    effectiveIsDark = effectiveIsDark,
                    slideProgress = slideProgress,
                    globalTimeSec = globalTimeSec
                )
            }
        }

        canvas.restore()

        // 6. Watermark & optional Cashflow Corner Logo
        drawCashflowWatermark(canvas, w, h, brandName, effectiveIsDark, theme, minDim)
        if (showCashflowCornerLogo && context != null) {
            CashflowCornerLogoOverlay.draw(
                canvas = canvas,
                context = context,
                width = w,
                height = h,
                globalTimeSec = globalTimeSec
            )
        }

        // 7. Outro Overlay on the last slide (last 35% of slide)
        if (isFinalSlide && slideProgress > 0.62f) {
            val outroAlpha = easeOutCubic(((slideProgress - 0.62f) / 0.26f).coerceIn(0f, 1f))
            drawChannelOutroOverlay(canvas, w, h, brandName, theme, outroAlpha, minDim)
        }

        // 8. Bottom Progress Bar
        val barH = max(6f, h * 0.010f)
        val barY = h - barH - max(8f, h * 0.012f)
        val trackRect = RectF(padX, barY, w - padX, barY + barH)
        fillPaint.color = withAlpha(if (effectiveIsDark) Color.WHITE else Color.BLACK, 38)
        canvas.drawRoundRect(trackRect, barH / 2f, barH / 2f, fillPaint)
        val fillW = trackRect.width() * overallProgress.coerceIn(0f, 1f)
        if (fillW > 2f) {
            bgPaint.shader = LinearGradient(
                trackRect.left, barY, trackRect.left + fillW, barY,
                theme.progressStart, theme.progressEnd, Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(RectF(trackRect.left, barY, trackRect.left + fillW, barY + barH), barH / 2f, barH / 2f, bgPaint)
            bgPaint.shader = null
        }
    }

    fun drawPremiumStudioBackground(
        canvas: Canvas,
        w: Float,
        h: Float,
        backdrop: StudioBackdropPalette,
        theme: PhpStudioTheme,
        timeSec: Float,
        beatLevel: Float
    ) {
        val top = if (theme == PhpStudioTheme.LIGHT_CLEAN) theme.bgTop else backdrop.topColor
        val mid = if (theme == PhpStudioTheme.LIGHT_CLEAN) Color.rgb(240, 244, 250) else backdrop.midColor
        val bot = if (theme == PhpStudioTheme.LIGHT_CLEAN) theme.bgBottom else backdrop.bottomColor
        bgPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(top, mid, bot),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, bgPaint)
        bgPaint.shader = null

        // Subtle moving ambient glows
        val g1x = w * (0.22f + 0.08f * sin(timeSec * 0.45f))
        val g1y = h * (0.24f + 0.05f * cos(timeSec * 0.35f))
        val g1r = max(w, h) * (0.48f + beatLevel * 0.05f)
        glowPaint.shader = RadialGradient(g1x, g1y, g1r, backdrop.glowPrimary, Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawCircle(g1x, g1y, g1r, glowPaint)

        val g2x = w * (0.80f + 0.07f * cos(timeSec * 0.38f))
        val g2y = h * (0.76f + 0.06f * sin(timeSec * 0.42f))
        val g2r = max(w, h) * 0.44f
        glowPaint.shader = RadialGradient(g2x, g2y, g2r, backdrop.glowSecondary, Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawCircle(g2x, g2y, g2r, glowPaint)
        glowPaint.shader = null

        // Subtle studio perspective grid
        linePaint.color = backdrop.gridColor
        linePaint.strokeWidth = 1.2f
        val step = min(w, h) * 0.09f
        var x = 0f
        while (x < w) {
            canvas.drawLine(x, 0f, x, h, linePaint)
            x += step
        }
        var y = 0f
        while (y < h) {
            canvas.drawLine(0f, y, w, y, linePaint)
            y += step
        }

        // Edge vignette
        val vigColor = if (backdrop.isDark && theme != PhpStudioTheme.LIGHT_CLEAN) 0x88000000.toInt() else 0x1A0F172A
        glowPaint.shader = RadialGradient(
            w / 2f, h / 2f, max(w, h) * 0.72f,
            intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, vigColor),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, glowPaint)
        glowPaint.shader = null
    }

    fun drawAiUniverseMosaic(
        canvas: Canvas,
        w: Float,
        h: Float,
        timeSec: Float,
        accentColor: Int
    ) {
        val cols = 6
        val rows = 6
        val cellW = w / cols
        val cellH = h / rows
        val glyphs = listOf("GPT", "✦", "AI", "⚡", "◈", "◎", "λ", "∞")
        badgeTextPaint.textSize = min(cellW, cellH) * 0.24f
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cx = (c + 0.5f) * cellW
                val cy = (r + 0.5f) * cellH
                val wave = sin(timeSec * 1.4f + r * 0.7f + c * 0.9f) * 0.5f + 0.5f
                val tile = RectF(cx - cellW * 0.34f, cy - cellH * 0.34f, cx + cellW * 0.34f, cy + cellH * 0.34f)
                fillPaint.color = withAlpha(accentColor, (10 + wave * 20).toInt())
                canvas.drawRoundRect(tile, 14f, 14f, fillPaint)
                badgeTextPaint.color = withAlpha(Color.WHITE, (18 + wave * 34).toInt())
                canvas.drawText(glyphs[(r * cols + c) % glyphs.size], cx, cy + badgeTextPaint.textSize * 0.33f, badgeTextPaint)
            }
        }
    }

    fun drawPremiumGraphicCard(
        canvas: Canvas,
        rect: RectF,
        theme: PhpStudioTheme,
        customColors: CustomCardColors?,
        effectiveIsDark: Boolean,
        primaryColor: Int,
        borderColor: Int,
        beatLevel: Float,
        minDim: Float
    ) {
        val radius = minDim * 0.048f
        // Soft ambient glow shadow
        glowPaint.color = withAlpha(primaryColor, (if (effectiveIsDark) 34 else 22) + (beatLevel * 20).toInt())
        val shadowRect = RectF(rect.left - 8f, rect.top + 8f, rect.right + 8f, rect.bottom + 18f)
        canvas.drawRoundRect(shadowRect, radius + 6f, radius + 6f, glowPaint)

        // Card fill gradient
        val topBg = customColors?.bg ?: if (effectiveIsDark) theme.cardBg else 0xF5FFFFFF.toInt()
        val botBg = customColors?.bgAlt ?: if (effectiveIsDark) theme.cardBgAlt else 0xF5F1F5F9.toInt()
        cardPaint.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, topBg, botBg, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, radius, radius, cardPaint)
        cardPaint.shader = null

        // Top gloss rim
        val gloss = RectF(rect.left + radius * 0.35f, rect.top + 2f, rect.right - radius * 0.35f, rect.top + rect.height() * 0.16f)
        fillPaint.shader = LinearGradient(
            gloss.left, gloss.top, gloss.left, gloss.bottom,
            withAlpha(Color.WHITE, if (effectiveIsDark) 24 else 110),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(gloss, radius * 0.5f, radius * 0.5f, fillPaint)
        fillPaint.shader = null

        // Border stroke
        borderPaint.color = borderColor
        borderPaint.strokeWidth = max(2f, minDim * 0.0042f)
        canvas.drawRoundRect(rect, radius, radius, borderPaint)
    }

    fun drawSquareIconBadge(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        primaryColor: Int,
        secondaryColor: Int,
        glyph: String,
        label: String,
        textColor: Int = Color.WHITE,
        scale: Float = 1f,
        customSvgPath: String = "",
        drawTraceProgress: Float = 1f
    ) {
        if (scale <= 0.02f) return
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)

        val half = size / 2f
        val rect = RectF(-half, -half, half, half)
        val radius = size * 0.24f

        // Halo glow
        fillPaint.color = withAlpha(primaryColor, 54)
        canvas.drawRoundRect(RectF(-half - 8f, -half - 8f, half + 8f, half + 8f), radius + 6f, radius + 6f, fillPaint)

        // Gradient square
        bgPaint.shader = LinearGradient(-half, -half, half, half, primaryColor, secondaryColor, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, radius, radius, bgPaint)
        bgPaint.shader = null

        borderPaint.color = withAlpha(Color.WHITE, 120)
        borderPaint.strokeWidth = max(1.8f, size * 0.028f)
        canvas.drawRoundRect(rect, radius, radius, borderPaint)

        if (customSvgPath.isNotBlank()) {
            drawLogoDrawOnTrace(canvas, customSvgPath, size * 0.62f, textColor, drawTraceProgress)
        } else {
            badgeTextPaint.color = textColor
            badgeTextPaint.textSize = when {
                glyph.length <= 2 -> size * 0.42f
                glyph.length <= 4 -> size * 0.28f
                else -> size * 0.21f
            }
            canvas.drawText(glyph, 0f, badgeTextPaint.textSize * 0.34f, badgeTextPaint)
        }

        if (label.isNotBlank()) {
            badgeTextPaint.color = withAlpha(Color.WHITE, 235)
            badgeTextPaint.textSize = size * 0.16f
            canvas.drawText(label.take(14), 0f, half + size * 0.22f, badgeTextPaint)
        }
        canvas.restore()
    }

    fun drawOriginalBrandOrProduct(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        brand: BrandSpec,
        customSvgPath: String = "",
        enterProgress: Float = 1f,
        traceProgress: Float = 1f
    ) {
        val spring = easeOutBack(enterProgress)
        drawSquareIconBadge(
            canvas = canvas,
            cx = cx,
            cy = cy,
            size = size,
            primaryColor = brand.primaryColor,
            secondaryColor = brand.secondaryColor,
            glyph = brand.shortGlyph,
            label = brand.displayName,
            textColor = brand.textColor,
            scale = spring,
            customSvgPath = customSvgPath,
            drawTraceProgress = traceProgress
        )
    }

    fun drawSpotlightShowcase(
        canvas: Canvas,
        rect: RectF,
        showcase: ShowcaseMatch,
        customSvgIcon: String,
        emojiFallback: String,
        primaryColor: Int,
        secondaryColor: Int,
        slideProgress: Float,
        globalTimeSec: Float,
        beatLevel: Float,
        effectiveIsDark: Boolean,
        minDim: Float
    ) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val stageMin = min(rect.width(), rect.height())

        // Ambient Audio-Reactive EQ Ring behind hero showcase
        drawAudioEqRing(
            canvas = canvas,
            cx = cx,
            cy = cy,
            radius = stageMin * 0.42f,
            beatLevel = beatLevel,
            timeSec = globalTimeSec,
            color = primaryColor,
            bars = 28
        )

        val brands = showcase.brands
        when {
            brands.size >= 2 -> {
                val badgeSize = stageMin * 0.44f
                val dx = rect.width() * 0.25f
                val leftX = cx - dx
                val rightX = cx + dx
                val p1 = ((slideProgress - 0.04f) / 0.26f).coerceIn(0f, 1f)
                val p2 = ((slideProgress - 0.18f) / 0.26f).coerceIn(0f, 1f)
                drawOriginalBrandOrProduct(canvas, leftX, cy, badgeSize, brands[0], "", p1, 1f)
                drawOriginalBrandOrProduct(canvas, rightX, cy, badgeSize, brands[1], "", p2, 1f)
                if (showcase.isComparison) {
                    val vsR = stageMin * 0.13f
                    fillPaint.color = 0xFFEF233C.toInt()
                    canvas.drawCircle(cx, cy, vsR * easeOutBack(p2), fillPaint)
                    badgeTextPaint.color = Color.WHITE
                    badgeTextPaint.textSize = vsR * 0.85f
                    canvas.drawText("VS", cx, cy + badgeTextPaint.textSize * 0.34f, badgeTextPaint)
                } else {
                    drawGlowingConnectorArrow(
                        canvas = canvas,
                        startX = leftX + badgeSize * 0.56f,
                        startY = cy,
                        endX = rightX - badgeSize * 0.56f,
                        endY = cy,
                        progress = ((slideProgress - 0.22f) / 0.30f).coerceIn(0f, 1f),
                        color = primaryColor
                    )
                }
            }

            brands.size == 1 -> {
                val badgeSize = stageMin * 0.56f
                drawOriginalBrandOrProduct(
                    canvas = canvas,
                    cx = cx,
                    cy = cy,
                    size = badgeSize,
                    brand = brands[0],
                    customSvgPath = customSvgIcon,
                    enterProgress = ((slideProgress - 0.04f) / 0.28f).coerceIn(0f, 1f),
                    traceProgress = ((slideProgress - 0.06f) / 0.45f).coerceIn(0f, 1f)
                )
            }

            customSvgIcon.isNotBlank() -> {
                drawSquareIconBadge(
                    canvas = canvas,
                    cx = cx,
                    cy = cy,
                    size = stageMin * 0.56f,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    glyph = "",
                    label = "",
                    textColor = Color.WHITE,
                    scale = easeOutBack((slideProgress / 0.28f).coerceIn(0f, 1f)),
                    customSvgPath = customSvgIcon,
                    drawTraceProgress = ((slideProgress - 0.05f) / 0.46f).coerceIn(0f, 1f)
                )
            }

            showcase.contextIcons.isNotEmpty() -> {
                val icon = showcase.contextIcons.first()
                drawSquareIconBadge(
                    canvas = canvas,
                    cx = cx,
                    cy = cy,
                    size = stageMin * 0.56f,
                    primaryColor = icon.accentColor,
                    secondaryColor = secondaryColor,
                    glyph = icon.emoji,
                    label = icon.label,
                    textColor = Color.WHITE,
                    scale = easeOutBack((slideProgress / 0.28f).coerceIn(0f, 1f))
                )
            }

            emojiFallback.isNotBlank() -> {
                val fallbackBrand = PhpBrandCatalog.getOrCreateCustomBrand(emojiFallback)
                drawSquareIconBadge(
                    canvas = canvas,
                    cx = cx,
                    cy = cy,
                    size = stageMin * 0.54f,
                    primaryColor = if (effectiveIsDark) primaryColor else fallbackBrand.primaryColor,
                    secondaryColor = secondaryColor,
                    glyph = emojiFallback,
                    label = "",
                    textColor = Color.WHITE,
                    scale = easeOutBack((slideProgress / 0.28f).coerceIn(0f, 1f))
                )
            }

            else -> {
                // Keep clean EQ ring only — no fake demo icon injected
                drawAudioEqRing(canvas, cx, cy, stageMin * 0.28f, beatLevel, globalTimeSec, primaryColor, bars = 18)
            }
        }
    }

    /**
     * Renders a crisp, minimal empty canvas explaining the Gemini Python code workflow
     * with ZERO built-in demo scenes, icons, or logos.
     */
    private fun drawEmptyBlueprintState(
        canvas: Canvas,
        w: Float,
        h: Float,
        theme: PhpStudioTheme,
        timeSec: Float,
        minDim: Float
    ) {
        bgPaint.shader = LinearGradient(0f, 0f, 0f, h, theme.bgTop, theme.bgBottom, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, bgPaint)
        bgPaint.shader = null

        val padX = w * 0.08f
        val padY = h * 0.14f
        val card = RectF(padX, padY, w - padX, h - padY)
        val r = minDim * 0.048f
        fillPaint.color = withAlpha(theme.cardBg, 225)
        canvas.drawRoundRect(card, r, r, fillPaint)
        borderPaint.color = withAlpha(theme.primary, 120)
        borderPaint.strokeWidth = max(2f, minDim * 0.0038f)
        canvas.drawRoundRect(card, r, r, borderPaint)

        val textLeft = card.left + card.width() * 0.09f
        val textW = card.width() * 0.82f
        val isDark = theme.isDark
        val titleCol = if (isDark) theme.textPrimary else 0xFF0F172A.toInt()
        val subCol = if (isDark) theme.textSecondary else 0xFF475569.toInt()

        var y = card.top + card.height() * 0.16f
        // Subtle pulsing minimal ring (no icon/logo/demo art)
        val pulse = 0.85f + 0.15f * sin(timeSec * 2.2f)
        borderPaint.color = withAlpha(theme.primary, (110 * pulse).toInt())
        borderPaint.strokeWidth = max(2.2f, minDim * 0.005f)
        canvas.drawCircle(card.centerX(), y, minDim * 0.055f * pulse, borderPaint)
        y += minDim * 0.11f

        val h1 = drawFittedTypedText(
            canvas = canvas,
            text = "কোনো ডেমো দৃশ্য বা আইকন নেই",
            left = textLeft,
            top = y,
            maxWidth = textW,
            maxHeight = card.height() * 0.16f,
            baseTextSize = minDim * 0.064f,
            minTextSize = minDim * 0.032f,
            color = titleCol,
            alignment = Layout.Alignment.ALIGN_CENTER,
            bold = true,
            revealProgress = 1f
        )
        y += h1 + minDim * 0.04f

        val steps = "১) Script ট্যাবে 'Copy Gemini Prompt Form' কপি করুন\n" +
            "২) ফর্ম + আপনার অডিও Gemini-তে দিন\n" +
            "৩) Gemini-র দেওয়া Python কোড পেস্ট করুন\n" +
            "৪) Generate Slides চাপুন — অটো সিঙ্ক হবে!"
        drawFittedTypedText(
            canvas = canvas,
            text = steps,
            left = textLeft,
            top = y,
            maxWidth = textW,
            maxHeight = card.bottom - y - card.height() * 0.08f,
            baseTextSize = minDim * 0.042f,
            minTextSize = minDim * 0.022f,
            color = subCol,
            alignment = Layout.Alignment.ALIGN_CENTER,
            bold = false,
            revealProgress = 1f
        )
    }

    /**
     * Renders Gemini's custom procedural scene shapes (normalized 0..1), custom logo badge,
     * custom SVG icon, and cartoon roleplay indicator inside [rect]. Zero eval/dynamic code.
     */
    private fun drawBlueprintVisualStage(
        canvas: Canvas,
        rect: RectF,
        spec: BlueprintCustomSpec,
        customSvgIcon: String,
        emojiFallback: String,
        primaryColor: Int,
        secondaryColor: Int,
        slideProgress: Float,
        globalTimeSec: Float,
        beatLevel: Float,
        effectiveIsDark: Boolean,
        minDim: Float
    ) {
        val stageMin = min(rect.width(), rect.height())
        val radius = minDim * 0.034f

        // Subtle bounded frame for Gemini's custom illustration
        fillPaint.color = withAlpha(if (effectiveIsDark) 0xFF0B1120.toInt() else 0xFFE2E8F0.toInt(), 110)
        canvas.drawRoundRect(rect, radius, radius, fillPaint)
        borderPaint.color = withAlpha(primaryColor, 95)
        borderPaint.strokeWidth = max(1.5f, minDim * 0.0025f)
        canvas.drawRoundRect(rect, radius, radius, borderPaint)

        // Subtle beat-reactive EQ ring behind stage
        drawAudioEqRing(
            canvas = canvas,
            cx = rect.centerX(),
            cy = rect.centerY(),
            radius = stageMin * 0.36f,
            beatLevel = beatLevel,
            timeSec = globalTimeSec,
            color = withAlpha(primaryColor, 85),
            bars = 20
        )

        val enter = easeOutBack((slideProgress / 0.30f).coerceIn(0f, 1f))
        val hasShapes = spec.drawOps.isNotEmpty()
        val hasCartoon = spec.cartoon?.needed == true
        val hasLogo = spec.logo != null && !spec.logo.isEmpty

        // 1. Draw Gemini's normalized 0..1 procedural image shapes
        if (hasShapes) {
            val drawPad = stageMin * 0.06f
            val box = RectF(rect.left + drawPad, rect.top + drawPad, rect.right - drawPad, rect.bottom - drawPad)
            canvas.save()
            canvas.clipRect(box)
            spec.drawOps.forEachIndexed { idx, op ->
                val opP = easeOutBack(((slideProgress - idx * 0.04f) / 0.28f).coerceIn(0f, 1f))
                if (opP <= 0.02f) return@forEachIndexed
                when (op) {
                    is BlueprintDrawOp.Circle -> {
                        val c = parseSafeColor(op.colorHex) ?: primaryColor
                        val cx = box.left + op.cx * box.width()
                        val cy = box.top + op.cy * box.height()
                        val rad = op.r * min(box.width(), box.height()) * opP
                        if (op.fill) {
                            fillPaint.color = c
                            canvas.drawCircle(cx, cy, rad, fillPaint)
                        } else {
                            borderPaint.color = c
                            borderPaint.strokeWidth = op.strokeWidth * (minDim / 720f).coerceAtLeast(0.75f)
                            canvas.drawCircle(cx, cy, rad, borderPaint)
                        }
                    }
                    is BlueprintDrawOp.Rect -> {
                        val c = parseSafeColor(op.colorHex) ?: primaryColor
                        val rx = box.left + op.x * box.width()
                        val ry = box.top + op.y * box.height()
                        val rw = op.w * box.width()
                        val rh = op.h * box.height()
                        val rr = op.radius * min(box.width(), box.height())
                        val rf = RectF(rx, ry, rx + rw, ry + rh)
                        if (op.fill) {
                            fillPaint.color = c
                            canvas.drawRoundRect(rf, rr, rr, fillPaint)
                        } else {
                            borderPaint.color = c
                            borderPaint.strokeWidth = op.strokeWidth * (minDim / 720f).coerceAtLeast(0.75f)
                            canvas.drawRoundRect(rf, rr, rr, borderPaint)
                        }
                    }
                    is BlueprintDrawOp.Line -> {
                        val c = parseSafeColor(op.colorHex) ?: primaryColor
                        linePaint.color = c
                        linePaint.strokeWidth = op.strokeWidth * (minDim / 720f).coerceAtLeast(0.75f)
                        val x1 = box.left + op.x1 * box.width()
                        val y1 = box.top + op.y1 * box.height()
                        val x2 = x1 + (box.left + op.x2 * box.width() - x1) * opP
                        val y2 = y1 + (box.top + op.y2 * box.height() - y1) * opP
                        canvas.drawLine(x1, y1, x2, y2, linePaint)
                    }
                    is BlueprintDrawOp.TextOp -> {
                        val c = parseSafeColor(op.colorHex) ?: Color.WHITE
                        badgeTextPaint.color = c
                        badgeTextPaint.textSize = op.size * min(box.width(), box.height())
                        val tx = box.left + op.x * box.width()
                        val ty = box.top + op.y * box.height() + badgeTextPaint.textSize * 0.34f
                        canvas.drawText(op.text, tx, ty, badgeTextPaint)
                    }
                    is BlueprintDrawOp.SvgPath -> {
                        val c = parseSafeColor(op.colorHex) ?: primaryColor
                        canvas.save()
                        canvas.translate(box.centerX(), box.centerY())
                        drawLogoDrawOnTrace(canvas, op.d, min(box.width(), box.height()) * 0.66f, c, opP)
                        canvas.restore()
                    }
                    is BlueprintDrawOp.Badge -> {
                        val bg = parseSafeColor(op.colorHex) ?: primaryColor
                        val fg = parseSafeColor(op.textColorHex) ?: 0xFF0A0A0A.toInt()
                        val bx = box.left + op.x * box.width()
                        val by = box.top + op.y * box.height()
                        val bh = stageMin * 0.13f
                        badgeTextPaint.textSize = bh * 0.44f
                        val bw = (badgeTextPaint.measureText(op.label) + bh * 0.9f).coerceAtMost(box.width() * 0.9f)
                        val br = RectF(bx - bw / 2f, by - bh / 2f, bx + bw / 2f, by + bh / 2f)
                        canvas.save()
                        canvas.scale(opP, opP, bx, by)
                        fillPaint.color = bg
                        canvas.drawRoundRect(br, bh / 2f, bh / 2f, fillPaint)
                        badgeTextPaint.color = fg
                        canvas.drawText(op.label, bx, by + badgeTextPaint.textSize * 0.34f, badgeTextPaint)
                        canvas.restore()
                    }
                }
            }
            canvas.restore()
        }

        // 2. Draw custom Gemini logo badge (corner overlay if shapes/cartoon also present, centered otherwise)
        if (hasLogo) {
            val logo = spec.logo!!
            val lp = parseSafeColor(logo.primaryHex) ?: primaryColor
            val ls = parseSafeColor(logo.secondaryHex) ?: secondaryColor
            val logoSize = if (hasShapes || hasCartoon) stageMin * 0.25f else stageMin * 0.50f
            val lcx = if (hasShapes || hasCartoon) rect.left + logoSize * 0.72f else rect.centerX()
            val lcy = if (hasShapes || hasCartoon) rect.top + logoSize * 0.72f else rect.centerY()
            val glyph = logo.glyph.ifBlank { logo.name.take(2).uppercase() }
            drawSquareIconBadge(
                canvas = canvas,
                cx = lcx,
                cy = lcy,
                size = logoSize,
                primaryColor = lp,
                secondaryColor = ls,
                glyph = glyph,
                label = if (hasShapes || hasCartoon) "" else logo.name,
                textColor = if (isColorDark(lp)) Color.WHITE else 0xFF0A0A0A.toInt(),
                scale = enter,
                customSvgPath = logo.svgPath,
                drawTraceProgress = ((slideProgress - 0.05f) / 0.45f).coerceIn(0f, 1f)
            )
        } else if (!hasShapes && !hasCartoon && customSvgIcon.isNotBlank()) {
            drawSquareIconBadge(
                canvas = canvas,
                cx = rect.centerX(),
                cy = rect.centerY(),
                size = stageMin * 0.54f,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                glyph = "",
                label = spec.imageLabel,
                textColor = Color.WHITE,
                scale = enter,
                customSvgPath = customSvgIcon,
                drawTraceProgress = ((slideProgress - 0.05f) / 0.45f).coerceIn(0f, 1f)
            )
        }

        // 3. Draw minimalist animated cartoon vector actor + role badge when Gemini requests a cartoon
        if (hasCartoon) {
            val cartoon = spec.cartoon!!
            val actorCx = if (cartoon.partner.isNotBlank()) rect.centerX() - stageMin * 0.19f else rect.centerX()
            val actorCy = rect.centerY() + (if (hasShapes) stageMin * 0.06f else 0f)
            val actorSize = if (hasShapes) stageMin * 0.36f else stageMin * 0.52f
            drawCartoonBlueprintActor(
                canvas = canvas,
                cx = actorCx,
                cy = actorCy,
                size = actorSize,
                spec = cartoon,
                accentColor = primaryColor,
                timeSec = globalTimeSec,
                beatLevel = beatLevel,
                enter = enter,
                isSecondary = false
            )
            if (cartoon.partner.isNotBlank()) {
                drawCartoonBlueprintActor(
                    canvas = canvas,
                    cx = rect.centerX() + stageMin * 0.19f,
                    cy = actorCy,
                    size = actorSize * 0.90f,
                    spec = cartoon.copy(role = cartoon.partnerRole.ifBlank { cartoon.partner }, type = cartoon.partner),
                    accentColor = secondaryColor,
                    timeSec = globalTimeSec + 0.8f,
                    beatLevel = beatLevel * 0.5f,
                    enter = easeOutBack(((slideProgress - 0.14f) / 0.28f).coerceIn(0f, 1f)),
                    isSecondary = true
                )
            }
        } else if (!hasShapes && !hasLogo && customSvgIcon.isBlank() && emojiFallback.isNotBlank()) {
            drawSquareIconBadge(
                canvas = canvas,
                cx = rect.centerX(),
                cy = rect.centerY(),
                size = stageMin * 0.52f,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                glyph = emojiFallback,
                label = spec.imageLabel,
                textColor = Color.WHITE,
                scale = enter
            )
        }

        // Image caption strip at bottom of stage if provided by Gemini
        if (spec.imageLabel.isNotBlank() && (hasShapes || hasCartoon || hasLogo)) {
            val ch = stageMin * 0.11f
            badgeTextPaint.textSize = ch * 0.45f
            val cw = (badgeTextPaint.measureText(spec.imageLabel.take(32)) + ch * 0.8f).coerceAtMost(rect.width() * 0.90f)
            val cr = RectF(rect.centerX() - cw / 2f, rect.bottom - ch - stageMin * 0.04f, rect.centerX() + cw / 2f, rect.bottom - stageMin * 0.04f)
            fillPaint.color = withAlpha(0xFF020617.toInt(), 185)
            canvas.drawRoundRect(cr, ch / 2f, ch / 2f, fillPaint)
            badgeTextPaint.color = Color.WHITE
            canvas.drawText(spec.imageLabel.take(32), cr.centerX(), cr.centerY() + badgeTextPaint.textSize * 0.34f, badgeTextPaint)
        }
    }

    /**
     * Clean procedural 2D vector cartoon silhouette reacting to speech beat & expression,
     * labeled with the exact character role requested by Gemini's Python blueprint.
     */
    private fun drawCartoonBlueprintActor(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        spec: BlueprintCartoonSpec,
        accentColor: Int,
        timeSec: Float,
        beatLevel: Float,
        enter: Float,
        isSecondary: Boolean
    ) {
        if (enter <= 0.02f) return
        val bob = sin(timeSec * (if (isSecondary) 2.2f else 3.2f)) * size * 0.025f
        val talkOpen = (0.15f + beatLevel * 0.85f * absSin(timeSec * 9.5f)).coerceIn(0.1f, 1f)
        canvas.save()
        canvas.translate(cx, cy + bob)
        canvas.scale(enter, enter)

        // Torso
        val bodyW = size * 0.56f
        val bodyH = size * 0.48f
        val torso = RectF(-bodyW / 2f, size * 0.04f, bodyW / 2f, size * 0.04f + bodyH)
        fillPaint.color = if (isSecondary) withAlpha(accentColor, 200) else accentColor
        canvas.drawRoundRect(torso, bodyW * 0.32f, bodyW * 0.32f, fillPaint)

        // Head
        val headR = size * 0.24f
        val headCy = -size * 0.16f
        fillPaint.color = 0xFFFFDFC4.toInt()
        canvas.drawCircle(0f, headCy, headR, fillPaint)
        borderPaint.color = withAlpha(0xFF0F172A.toInt(), 90)
        borderPaint.strokeWidth = max(1.6f, size * 0.022f)
        canvas.drawCircle(0f, headCy, headR, borderPaint)

        // Eyes & expression
        val expr = spec.expression.lowercase()
        val eyeY = headCy - headR * 0.14f
        val eyeDx = headR * 0.36f
        fillPaint.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-eyeDx, eyeY, headR * 0.11f, fillPaint)
        canvas.drawCircle(eyeDx, eyeY, headR * 0.11f, fillPaint)

        // Mouth driven by expression & audio beat
        val mouthY = headCy + headR * 0.36f
        linePaint.color = 0xFF0F172A.toInt()
        linePaint.strokeWidth = max(2f, headR * 0.11f)
        when {
            expr.contains("sad") || expr.contains("cry") || expr.contains("দুঃখ") -> {
                val p = Path().apply {
                    moveTo(-headR * 0.30f, mouthY + headR * 0.08f)
                    quadTo(0f, mouthY - headR * 0.16f, headR * 0.30f, mouthY + headR * 0.08f)
                }
                canvas.drawPath(p, linePaint)
            }
            expr.contains("shock") || expr.contains("surpris") || expr.contains("চমক") -> {
                canvas.drawCircle(0f, mouthY, headR * 0.16f, linePaint)
            }
            expr.contains("happy") || expr.contains("smile") || expr.contains("খুশি") -> {
                val p = Path().apply {
                    moveTo(-headR * 0.34f, mouthY - headR * 0.06f)
                    quadTo(0f, mouthY + headR * (0.20f + talkOpen * 0.12f), headR * 0.34f, mouthY - headR * 0.06f)
                }
                canvas.drawPath(p, linePaint)
            }
            else -> {
                val mh = headR * (0.05f + talkOpen * 0.16f)
                val mr = RectF(-headR * 0.22f, mouthY - mh / 2f, headR * 0.22f, mouthY + mh / 2f)
                fillPaint.color = 0xFF7F1D1D.toInt()
                canvas.drawRoundRect(mr, mh / 2f, mh / 2f, fillPaint)
            }
        }

        // Animated waving/pointing arm for speaking emphasis
        val armSwing = if (isSecondary) 0.15f else sin(timeSec * 4.2f) * 0.28f
        linePaint.color = 0xFFFFDFC4.toInt()
        linePaint.strokeWidth = max(4f, size * 0.09f)
        canvas.drawLine(bodyW * 0.42f, size * 0.18f, bodyW * (0.68f + armSwing * 0.3f), size * (0.02f - armSwing * 0.4f), linePaint)

        // Role pill label under character
        val roleText = spec.role.ifBlank { spec.type }.take(18)
        if (roleText.isNotBlank()) {
            val pillH = max(18f, size * 0.20f)
            badgeTextPaint.textSize = pillH * 0.56f
            val pillW = (badgeTextPaint.measureText(roleText) + pillH * 0.7f).coerceAtLeast(size * 0.56f)
            val pr = RectF(-pillW / 2f, torso.bottom - pillH * 0.15f, pillW / 2f, torso.bottom + pillH * 0.85f)
            fillPaint.color = 0xEE0F172A.toInt()
            canvas.drawRoundRect(pr, pillH / 2f, pillH / 2f, fillPaint)
            borderPaint.color = accentColor
            borderPaint.strokeWidth = 1.6f
            canvas.drawRoundRect(pr, pillH / 2f, pillH / 2f, borderPaint)
            badgeTextPaint.color = Color.WHITE
            canvas.drawText(roleText, 0f, pr.centerY() + badgeTextPaint.textSize * 0.34f, badgeTextPaint)
        }
        canvas.restore()
    }

    private fun parseSafeColor(hex: String?): Int? {
        if (hex.isNullOrBlank()) return null
        return runCatching {
            val clean = hex.trim()
            if (clean.startsWith("#")) Color.parseColor(clean) else null
        }.getOrNull()
    }

    private fun blendColor(a: Int, b: Int, ratio: Float): Int {
        val inv = 1f - ratio
        return Color.argb(
            (Color.alpha(a) * inv + Color.alpha(b) * ratio).toInt().coerceIn(0, 255),
            (Color.red(a) * inv + Color.red(b) * ratio).toInt().coerceIn(0, 255),
            (Color.green(a) * inv + Color.green(b) * ratio).toInt().coerceIn(0, 255),
            (Color.blue(a) * inv + Color.blue(b) * ratio).toInt().coerceIn(0, 255)
        )
    }

    private fun isColorDark(color: Int): Boolean {
        val lum = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0
        return lum < 0.55
    }

    fun drawAudioEqRing(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        beatLevel: Float,
        timeSec: Float,
        color: Int,
        bars: Int = 24
    ) {
        val baseStroke = max(2f, radius * 0.045f)
        linePaint.strokeWidth = baseStroke
        val step = (2.0 * PI / bars)
        for (i in 0 until bars) {
            val angle = i * step + timeSec * 0.35
            val wave = absSin(timeSec * 3.8f + i * 0.65f)
            val amp = 0.08f + beatLevel.coerceIn(0f, 1f) * 0.28f * wave + wave * 0.08f
            val r1 = radius * 0.96f
            val r2 = radius * (1.0f + amp)
            linePaint.color = withAlpha(color, (65 + (beatLevel * 110).toInt()).coerceIn(40, 210))
            canvas.drawLine(
                (cx + cos(angle) * r1).toFloat(),
                (cy + sin(angle) * r1).toFloat(),
                (cx + cos(angle) * r2).toFloat(),
                (cy + sin(angle) * r2).toFloat(),
                linePaint
            )
        }
    }

    fun drawGlowingConnectorArrow(
        canvas: Canvas,
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        progress: Float,
        color: Int
    ) {
        if (progress <= 0.02f) return
        val ctrlX = (startX + endX) / 2f
        val ctrlY = min(startY, endY) - max(24f, kotlin.math.abs(endX - startX) * 0.26f)
        val path = Path().apply {
            moveTo(startX, startY)
            quadTo(ctrlX, ctrlY, endX, endY)
        }
        val pm = PathMeasure(path, false)
        val seg = Path()
        val len = pm.length * progress.coerceIn(0f, 1f)
        pm.getSegment(0f, len, seg, true)

        linePaint.color = withAlpha(color, 90)
        linePaint.strokeWidth = 10f
        canvas.drawPath(seg, linePaint)
        linePaint.color = color
        linePaint.strokeWidth = 4.5f
        canvas.drawPath(seg, linePaint)

        // Arrow head
        val pos = FloatArray(2)
        val tan = FloatArray(2)
        pm.getPosTan(len, pos, tan)
        val ang = kotlin.math.atan2(tan[1], tan[0])
        val head = 15f
        fillPaint.color = color
        val tri = Path().apply {
            moveTo(pos[0], pos[1])
            lineTo(pos[0] - head * cos(ang - 0.52).toFloat(), pos[1] - head * sin(ang - 0.52).toFloat())
            lineTo(pos[0] - head * cos(ang + 0.52).toFloat(), pos[1] - head * sin(ang + 0.52).toFloat())
            close()
        }
        canvas.drawPath(tri, fillPaint)
    }

    /**
     * Safely parses a subset of SVG path commands (M, L, H, V, C, Q, Z) on a 0..24 viewBox
     * and draws an animated trace stroke. ZERO dynamic JS / eval usage.
     */
    fun drawLogoDrawOnTrace(
        canvas: Canvas,
        svgPathData: String,
        targetSize: Float,
        strokeColor: Int,
        progress: Float
    ) {
        val rawPath = parseSafeSvgPath(svgPathData) ?: return
        val scaled = Path()
        val m = android.graphics.Matrix().apply {
            val s = targetSize / 24f
            postScale(s, s)
            postTranslate(-targetSize / 2f, -targetSize / 2f)
        }
        rawPath.transform(m, scaled)

        val pm = PathMeasure(scaled, false)
        val drawPath = Path()
        var remain = pm.length * progress.coerceIn(0f, 1f)
        while (remain > 0f) {
            val segLen = min(pm.length, remain)
            pm.getSegment(0f, segLen, drawPath, true)
            remain -= segLen
            if (!pm.nextContour()) break
        }
        linePaint.color = strokeColor
        linePaint.strokeWidth = max(3f, targetSize * 0.08f)
        canvas.drawPath(drawPath, linePaint)
    }

    fun drawInteractiveUiMockup(
        canvas: Canvas,
        rect: RectF,
        verdictUi: VerdictUiResult,
        primaryColor: Int,
        effectiveIsDark: Boolean,
        slideProgress: Float,
        globalTimeSec: Float
    ) {
        val r = rect.height() * 0.30f
        fillPaint.color = if (effectiveIsDark) 0xCC0F172A.toInt() else 0xFFF1F5F9.toInt()
        canvas.drawRoundRect(rect, r, r, fillPaint)
        borderPaint.color = if (verdictUi.verdict != VerdictKind.NONE) verdictUi.badgeColor else withAlpha(primaryColor, 170)
        borderPaint.strokeWidth = 2.2f
        canvas.drawRoundRect(rect, r, r, borderPaint)

        val label = verdictUi.buttonLabel.ifBlank { verdictUi.badgeText.ifBlank { "অ্যাকশন দেখুন →" } }
        val btnColor = when (verdictUi.mockupType) {
            "checkout" -> 0xFF10B981.toInt()
            "toggle" -> if (verdictUi.verdict == VerdictKind.WRONG) 0xFFEF4444.toInt() else 0xFF10B981.toInt()
            else -> primaryColor
        }
        val pill = RectF(rect.left + rect.height() * 0.16f, rect.top + rect.height() * 0.16f, rect.right - rect.height() * 0.16f, rect.bottom - rect.height() * 0.16f)
        fillPaint.color = withAlpha(btnColor, 225)
        canvas.drawRoundRect(pill, pill.height() / 2f, pill.height() / 2f, fillPaint)
        badgeTextPaint.color = Color.WHITE
        badgeTextPaint.textSize = pill.height() * 0.44f
        canvas.drawText(label, pill.centerX(), pill.centerY() + badgeTextPaint.textSize * 0.33f, badgeTextPaint)

        // Animated mouse cursor clicking the CTA button
        val cursorP = ((slideProgress - 0.30f) / 0.38f).coerceIn(0f, 1f)
        if (cursorP > 0.01f) {
            val ease = easeOutCubic(cursorP)
            val startX = rect.right + 16f
            val startY = rect.bottom + 24f
            val targetX = pill.right - pill.width() * 0.24f
            val targetY = pill.centerY() + 2f
            val cx = startX + (targetX - startX) * ease
            val cy = startY + (targetY - startY) * ease
            val clicking = cursorP > 0.80f && sin(globalTimeSec * 12f) > 0f
            drawAnimatedMouseCursor(canvas, cx, cy, max(16f, rect.height() * 0.42f), clicking, primaryColor)
        }
    }

    fun drawAnimatedMouseCursor(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        isClicking: Boolean,
        rippleColor: Int
    ) {
        if (isClicking) {
            linePaint.color = withAlpha(rippleColor, 180)
            linePaint.strokeWidth = 3f
            canvas.drawCircle(x, y, size * 0.65f, linePaint)
        }
        val scale = if (isClicking) 0.86f else 1.0f
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(scale, scale)
        val ptr = Path().apply {
            moveTo(0f, 0f)
            lineTo(0f, size)
            lineTo(size * 0.28f, size * 0.76f)
            lineTo(size * 0.50f, size * 1.06f)
            lineTo(size * 0.66f, size * 0.96f)
            lineTo(size * 0.44f, size * 0.68f)
            lineTo(size * 0.78f, size * 0.66f)
            close()
        }
        fillPaint.color = Color.WHITE
        canvas.drawPath(ptr, fillPaint)
        borderPaint.color = Color.BLACK
        borderPaint.strokeWidth = 2.4f
        canvas.drawPath(ptr, borderPaint)
        canvas.restore()
    }

    /**
     * Draws Hind Siliguri Bengali/English text with auto-fit size reduction & smooth typing reveal.
     */
    fun drawFittedTypedText(
        canvas: Canvas,
        text: String,
        left: Float,
        top: Float,
        maxWidth: Float,
        maxHeight: Float,
        baseTextSize: Float,
        minTextSize: Float,
        color: Int,
        alignment: Layout.Alignment,
        bold: Boolean,
        revealProgress: Float
    ): Float {
        if (text.isBlank()) return 0f
        val safeW = max(64, maxWidth.toInt())
        textPaint.color = color
        textPaint.typeface = if (bold) {
            Typeface.create(hindSiliguri ?: Typeface.DEFAULT_BOLD, Typeface.BOLD)
        } else {
            hindSiliguri ?: Typeface.DEFAULT
        }

        // Auto-fit full text size first so typing doesn't jump layout height
        var chosenSize = baseTextSize
        var fullLayout = buildStaticLayout(text, safeW, chosenSize, alignment)
        while (fullLayout.height > maxHeight && chosenSize > minTextSize) {
            chosenSize *= 0.91f
            fullLayout = buildStaticLayout(text, safeW, chosenSize, alignment)
        }

        // Smooth typing reveal at word-safe/grapheme-friendly boundary
        val p = revealProgress.coerceIn(0f, 1f)
        val display = if (p >= 0.98f) text else {
            val count = (text.length * p).toInt().coerceAtLeast(1).coerceAtMost(text.length)
            text.substring(0, count)
        }
        val drawLayout = if (display == text) fullLayout else buildStaticLayout(display, safeW, chosenSize, alignment)

        canvas.save()
        canvas.translate(left, top)
        drawLayout.draw(canvas)
        canvas.restore()
        return min(maxHeight, fullLayout.height.toFloat())
    }

    fun drawCashflowWatermark(
        canvas: Canvas,
        w: Float,
        h: Float,
        brandName: String,
        effectiveIsDark: Boolean,
        theme: PhpStudioTheme,
        minDim: Float
    ) {
        val label = brandName.ifBlank { "MotionVideoPro" }
        badgeTextPaint.color = withAlpha(if (effectiveIsDark) Color.WHITE else theme.secondary, 108)
        badgeTextPaint.textSize = minDim * 0.025f
        badgeTextPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(label, w - w * 0.065f, h - h * 0.036f, badgeTextPaint)
        badgeTextPaint.textAlign = Paint.Align.CENTER
    }

    fun drawChannelOutroOverlay(
        canvas: Canvas,
        w: Float,
        h: Float,
        brandName: String,
        theme: PhpStudioTheme,
        alpha: Float,
        minDim: Float
    ) {
        val a = (alpha.coerceIn(0f, 1f) * 235).toInt()
        if (a <= 4) return
        val bannerH = minDim * 0.14f
        val rect = RectF(w * 0.09f, h * 0.42f, w * 0.91f, h * 0.42f + bannerH)
        fillPaint.color = withAlpha(theme.primary, a)
        canvas.drawRoundRect(rect, bannerH * 0.34f, bannerH * 0.34f, fillPaint)
        badgeTextPaint.color = withAlpha(if (theme.isDark) 0xFF0A0A0A.toInt() else Color.WHITE, a)
        badgeTextPaint.textSize = bannerH * 0.33f
        canvas.drawText(
            "ফলো ও সাবস্ক্রাইব করুন • ${brandName.ifBlank { "MotionVideoPro" }}",
            rect.centerX(),
            rect.centerY() + badgeTextPaint.textSize * 0.34f,
            badgeTextPaint
        )
    }

    private fun buildStaticLayout(
        text: String,
        widthPx: Int,
        textSize: Float,
        alignment: Layout.Alignment
    ): StaticLayout {
        textPaint.textSize = textSize
        return StaticLayout.Builder.obtain(text, 0, text.length, textPaint, widthPx)
            .setAlignment(alignment)
            .setLineSpacing(2f, 1.15f)
            .setIncludePad(false)
            .build()
    }

    private fun parseSafeSvgPath(d: String): Path? {
        if (d.isBlank() || d.length > 2048) return null
        return runCatching {
            val tokens = Regex("""[a-zA-Z]|[-+]?(?:\d+\.?\d*|\.\d+)""").findAll(d).map { it.value }.toList()
            val path = Path()
            var idx = 0
            var cmd = 'M'
            var cx = 0f
            var cy = 0f
            var sx = 0f
            var sy = 0f
            fun nextNum(): Float = tokens.getOrNull(idx++)?.toFloatOrNull() ?: 0f

            while (idx < tokens.size) {
                val tok = tokens[idx]
                if (tok.length == 1 && tok[0].isLetter()) {
                    cmd = tok[0]
                    idx++
                }
                when (cmd) {
                    'M' -> {
                        cx = nextNum(); cy = nextNum(); sx = cx; sy = cy
                        path.moveTo(cx, cy); cmd = 'L'
                    }
                    'm' -> {
                        cx += nextNum(); cy += nextNum(); sx = cx; sy = cy
                        path.moveTo(cx, cy); cmd = 'l'
                    }
                    'L' -> { cx = nextNum(); cy = nextNum(); path.lineTo(cx, cy) }
                    'l' -> { cx += nextNum(); cy += nextNum(); path.lineTo(cx, cy) }
                    'H' -> { cx = nextNum(); path.lineTo(cx, cy) }
                    'h' -> { cx += nextNum(); path.lineTo(cx, cy) }
                    'V' -> { cy = nextNum(); path.lineTo(cx, cy) }
                    'v' -> { cy += nextNum(); path.lineTo(cx, cy) }
                    'C' -> {
                        val x1 = nextNum(); val y1 = nextNum()
                        val x2 = nextNum(); val y2 = nextNum()
                        cx = nextNum(); cy = nextNum()
                        path.cubicTo(x1, y1, x2, y2, cx, cy)
                    }
                    'c' -> {
                        val x1 = cx + nextNum(); val y1 = cy + nextNum()
                        val x2 = cx + nextNum(); val y2 = cy + nextNum()
                        cx += nextNum(); cy += nextNum()
                        path.cubicTo(x1, y1, x2, y2, cx, cy)
                    }
                    'Q' -> {
                        val x1 = nextNum(); val y1 = nextNum()
                        cx = nextNum(); cy = nextNum()
                        path.quadTo(x1, y1, cx, cy)
                    }
                    'q' -> {
                        val x1 = cx + nextNum(); val y1 = cy + nextNum()
                        cx += nextNum(); cy += nextNum()
                        path.quadTo(x1, y1, cx, cy)
                    }
                    'Z', 'z' -> { path.close(); cx = sx; cy = sy }
                    else -> idx++
                }
            }
            path
        }.getOrNull()
    }

    private fun absSin(v: Float): Float = kotlin.math.abs(sin(v.toDouble())).toFloat()

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }
}
