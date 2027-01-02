package com.example.phpstudio

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.AppScreenshotManager
import com.example.data.BengaliKeywordMatcher
import com.example.data.CastDirector
import com.example.data.CastMode
import com.example.data.CharacterActionDetector
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.MotionSlide
import com.example.data.ProductCatalog
import com.example.data.PromoAssetManager
import com.example.data.RoleplayCatalog
import com.example.data.ScriptGenderGuard
import com.example.graphics.CinemaFilmLookEngine
import com.example.graphics.CinematicCameraEngine
import com.example.graphics.ExactLogoResolver
import com.example.graphics.FullBodyCharacterRig
import com.example.graphics.KineticTypographyRenderer
import com.example.graphics.MatchedIcon
import com.example.graphics.PremiumTechIconBoxRenderer
import com.example.graphics.ProductItemIllustrations
import com.example.graphics.ResolvedIcon
import com.example.graphics.RoleplayInteractionRenderer
import com.example.graphics.ScenePositioningRenderer
import com.example.graphics.SmartIconMatcher
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Native 24/30/60 FPS Motion Graphics Canvas Renderer featuring:
 * - Top full-width single-line Title Card Box (auto-sized bold + matching icon + typewriter animation)
 * - Alternating Left/Right Subtitle Card Box (auto-sized strictly inside padded box, never overflows)
 * - Opposite-side Visual Showcase (Brand, AI Tool, Social Media, MFS/bKash/Nagad, Product w/ Name, Website/App UI, Gemini custom drawOps/cartoon)
 * - Opposite-direction slide-in entrances (LEFT box glides from RIGHT; RIGHT box glides from LEFT)
 * - Computer mouse cursor gliding onto the logo/visual, clicking with ripple + sparkle, and zooming larger to highlight
 * - Premium multi-color animated SweepGradient borders & layered shadows on every card box
 * - Zero built-in demo clutter when isEmptyState == true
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
    private val borderMatrix = Matrix()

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

    fun easeInOutCubic(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        return if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).pow(3) / 2f
    }

    /** Ultra-smooth quintic ease-out with zero overshoot bounce/shake for silky slide-in entrances. */
    fun easeOutQuint(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        return 1f - (1f - t).pow(5)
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
        brandName: String = "",
        showCashflowCornerLogo: Boolean = false,
        cornerLogoBitmap: Bitmap? = null,
        isFinalSlide: Boolean = false,
        slideIndex: Int = 0,
        totalSlides: Int = 1,
        overallProgress: Float = slideProgress,
        context: android.content.Context? = null,
        isEmptyState: Boolean = false,
        showCharacters: Boolean = true,
        cleanCinemaMode: Boolean = true
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val minDim = min(w, h)
        val isPortrait = h >= w * 1.15f

        if (isEmptyState) {
            drawEmptyBlueprintState(canvas, w, h, theme, globalTimeSec, minDim)
            return
        }

        val customSpec = BlueprintCustomSpec.fromJsonString(slide.phpCustomSpecJson)
        val rawTitle = slide.headline.ifBlank { slide.text }.trim()
        val rawSubtitle = slide.phpSubtitle.trim().ifBlank {
            if (slide.headline.isNotBlank() && slide.text.isNotBlank() && slide.text.trim() != slide.headline.trim()) {
                slide.text.trim()
            } else {
                ""
            }
        }
        val title = rawTitle.replace('\n', ' ').trim()
        val subtitle = rawSubtitle.ifBlank { rawTitle }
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
                glowPrimary = customAcc?.let { withAlpha(it, 84) } ?: baseBackdrop.glowPrimary,
                isDark = isColorDark(resolvedMid)
            )
        } else baseBackdrop

        val effectiveIsDark = if (theme == PhpStudioTheme.LIGHT_CLEAN && customTop == null) false else backdrop.isDark

        // Always resolve brand/AI/social/MFS/product & context icon matches so logo+name shine automatically
        val showcase = PhpBrandCatalog.resolveShowcase(
            title = "$title ${customSpec?.logo?.name.orEmpty()} ${customSpec?.visualLabel.orEmpty()}",
            subtitle = subtitle,
            cardStyle = cardStyle
        )
        val titleIconMatch = PhpBrandCatalog.resolveShowcase(title = title, subtitle = "", cardStyle = cardStyle)
        val verdictUi = PhpBrandCatalog.detectVerdictAndUi(
            title = title,
            subtitle = subtitle,
            verdictHint = slide.phpVerdictHint,
            uiHint = slide.phpUiHint.ifBlank { customSpec?.uiMockup.orEmpty() }
        )

        val primaryColor = customColors?.accent ?: customAcc ?: theme.primary
        val secondaryColor = theme.secondary
        val textPrimary = customColors?.titleColor ?: if (effectiveIsDark) 0xFFFFFFFF.toInt() else 0xFF0F172A.toInt()
        val textSecondary = customColors?.subtitleColor ?: if (effectiveIsDark) 0xFFF1F5F9.toInt() else 0xFF1E293B.toInt()

        // Alternating border palette for lively multi-color motion
        val motionColors = intArrayOf(
            primaryColor,
            0xFF38BDF8.toInt(),
            0xFFA855F7.toInt(),
            0xFF10B981.toInt(),
            0xFFF43F5E.toInt(),
            primaryColor
        )

        // Determine clean cinema vs classic full-decor vs full Drama Director stage mode
        val directorSpec = customSpec?.director
        val isDramaMode = isDramaStageScene(slide, customSpec)
        val showDecor = resolveShowDecor(cleanCinemaMode, customSpec)
        subtleFxMode = cleanCinemaMode && !showDecor

        // Route story / dialogue / roleplay / directed-cast scenes through the live Cinema & Drama Stage!
        if (isDramaMode) {
            renderDramaDirectorFrame(
                canvas = canvas,
                w = w,
                h = h,
                minDim = minDim,
                isPortrait = isPortrait,
                slide = slide,
                title = title,
                subtitle = subtitle,
                backdrop = backdrop,
                backdropKey = backdropKey,
                theme = theme,
                customSpec = customSpec,
                showcase = showcase,
                verdictUi = verdictUi,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                effectiveIsDark = effectiveIsDark,
                slideProgress = slideProgress,
                globalTimeSec = globalTimeSec,
                beatLevel = beatLevel,
                slideIndex = slideIndex,
                overallProgress = overallProgress,
                isFinalSlide = isFinalSlide,
                context = context,
                showCharacters = showCharacters
            )
            return
        }

        // 1. Dynamic animated rotating scenic backdrop (with smooth cinema camera depth in Clean Mode!)
        val sceneMoodHint = "$title $subtitle ${customSpec?.sceneDescription.orEmpty()} $backdropKey"
        if (cleanCinemaMode && !showDecor) {
            CinematicCameraEngine.applyCameraTransform(
                canvas = canvas,
                w = w,
                h = h,
                slide = slide,
                progress = slideProgress,
                t = globalTimeSec,
                intensity = (directorSpec?.camera?.intensity ?: 0.65f).coerceIn(0.4f, 0.9f)
            )
        }
        val activeFilmGrade = CinemaFilmLookEngine.resolveGrade(
            explicitKey = directorSpec?.grade,
            sceneHint = sceneMoodHint,
            isDark = effectiveIsDark
        )
        val hybridPhoto = resolveHybridPhotoBitmap(slide, context)
        if (hybridPhoto != null && !hybridPhoto.isRecycled) {
            drawKenBurnsPhotoLayer(canvas, w, h, hybridPhoto, slideProgress, globalTimeSec, effectiveIsDark)
        } else {
            DynamicWorldBackdrops.drawAnimatedWorldBackdrop(
                canvas = canvas,
                w = w,
                h = h,
                backdrop = backdrop,
                theme = theme,
                sceneHint = sceneMoodHint,
                slideIndex = slideIndex,
                timeSec = globalTimeSec,
                beatLevel = beatLevel
            )
        }
        if (cleanCinemaMode && !showDecor) {
            CinemaFilmLookEngine.drawAtmosphericDepthLayer(canvas, w, h, activeFilmGrade, globalTimeSec, slideProgress)
            canvas.restore()
            CinematicCameraEngine.drawCinemaOverlay(
                canvas = canvas,
                w = w,
                h = h,
                letterboxEnabled = slide.cinemaLetterbox || directorSpec?.camera?.letterbox == true,
                dramaIntensity = 0.22f
            )
        }

        // Determine alternating side per scene (unless Gemini explicitly overrides)
        val subtitleOnLeft = when (customSpec?.side?.lowercase()) {
            "left" -> true
            "right" -> false
            else -> (slideIndex % 2 == 0)
        }

        // Safe layout frame metrics (computed early so background roleplay cast frames around cards)
        val padX = w * 0.048f
        val innerW = w - padX * 2f
        val topSafeY = h * (if (isPortrait) 0.055f else 0.052f)
        val barAreaH = max(14f, h * 0.036f)
        val bottomSafeY = h - barAreaH - h * 0.025f

        val titleLeft = padX
        val titleCardH = if (isPortrait) minDim * 0.16f else h * 0.17f
        val titleRect = RectF(titleLeft, topSafeY, w - padX, topSafeY + titleCardH)

        // Precompute split-stage target rects (reserving crisp presenter lanes on both sides when showCharacters is true)
        val stagePadX = if (showCharacters && !isPortrait) w * 0.132f else padX
        val stageInnerW = w - stagePadX * 2f
        val stageTop = titleRect.bottom + h * (if (isPortrait) 0.028f else 0.044f)
        val availH = max(120f, bottomSafeY - stageTop)
        val gapX = stageInnerW * 0.036f
        val subCardW = stageInnerW * (if (isPortrait) 0.48f else 0.50f)
        val contentH = if (showCharacters && isPortrait) {
            min(availH * 0.54f, w * 0.80f)
        } else if (isPortrait) {
            min(availH * 0.68f, w * 0.92f)
        } else {
            availH * 0.94f
        }
        val contentTop = if (showCharacters && isPortrait) {
            stageTop + availH * 0.04f
        } else {
            stageTop + (availH - contentH) * 0.44f
        }
        val contentBottom = contentTop + contentH
        val subTargetRect = if (subtitleOnLeft) {
            RectF(stagePadX, contentTop, stagePadX + subCardW, contentBottom)
        } else {
            RectF(w - stagePadX - subCardW, contentTop, w - stagePadX, contentBottom)
        }
        val visTargetRect = if (subtitleOnLeft) {
            RectF(subTargetRect.right + gapX, contentTop, w - stagePadX, contentBottom)
        } else {
            RectF(stagePadX, contentTop, subTargetRect.left - gapX, contentBottom)
        }

        // Silky-smooth slide-in entrance (zero vertical bounce/shaking or abrupt settle snap!):
        // Character 1 glides in carrying the Subtitle Card Box -> stands calmly beside it speaking!
        // Character 2 glides in carrying the Logo/Banner/Visual Showcase -> points smoothly at it!
        val carryDuration = 0.18f
        val carryEnter = easeOutQuint((slideProgress / carryDuration).coerceIn(0f, 1f))
        val isCarryingWalk = showCharacters && slideProgress < carryDuration
        val carryDist = w * 0.44f
        val subSlideX = if (showCharacters) {
            if (subtitleOnLeft) -(1f - carryEnter) * carryDist else (1f - carryEnter) * carryDist
        } else {
            val slideEnter = easeOutQuint((slideProgress / 0.18f).coerceIn(0f, 1f))
            if (subtitleOnLeft) (1f - slideEnter) * w * 0.48f else -(1f - slideEnter) * w * 0.48f
        }
        val visSlideX = if (showCharacters) {
            if (subtitleOnLeft) (1f - carryEnter) * carryDist else -(1f - carryEnter) * carryDist
        } else {
            val slideEnter = easeOutQuint((slideProgress / 0.18f).coerceIn(0f, 1f))
            if (subtitleOnLeft) -(1f - slideEnter) * w * 0.48f else (1f - slideEnter) * w * 0.48f
        }
        // Keep card boxes & showcase vertically rock-steady during slide-in so they never shake/tremble!
        val subBobY = 0f
        val visBobY = 0f

        // 1.5. FULL-SIZE BACKGROUND CARTOON PRESENTERS & ROLEPLAY CAST
        //      (Character 1 carries & stands speaking beside Text Card Box;
        //       Character 2 carries & stands pointing beside Logo/Banner/Brand Image;
        //       Strictly BEHIND Title Card, Subtitle Card, Charts, Logos, Icons, Arrows & Mouse Cursor!)
        val presenterSkins = if (showCharacters) {
            drawBackgroundRoleplayCast(
                canvas = canvas,
                w = w,
                h = h,
                isPortrait = isPortrait,
                subRect = subTargetRect,
                visRect = visTargetRect,
                subtitleOnLeft = subtitleOnLeft,
                subSlideX = subSlideX,
                visSlideX = visSlideX,
                subBobY = subBobY,
                visBobY = visBobY,
                isCarryingWalk = isCarryingWalk,
                title = title,
                subtitle = subtitle,
                slide = slide,
                customSpec = customSpec,
                slideProgress = slideProgress,
                globalTimeSec = globalTimeSec,
                beatLevel = beatLevel,
                effectiveIsDark = effectiveIsDark
            )
        } else null

        // 2. TOP TITLE CARD BOX (Big, Bold, Single-Line, silky smooth glide-down entrance)
        val titleEnter = easeOutQuint((slideProgress / 0.16f).coerceIn(0f, 1f))
        val titleShiftY = (1f - titleEnter) * -titleCardH * 0.45f

        canvas.save()
        canvas.translate(0f, titleShiftY)
        drawPremiumAnimatedCard(
            canvas = canvas,
            rect = titleRect,
            radius = titleCardH * 0.28f,
            theme = theme,
            customColors = customColors,
            effectiveIsDark = effectiveIsDark,
            motionColors = motionColors,
            timeSec = globalTimeSec,
            phaseOffset = 0f,
            beatLevel = beatLevel,
            minDim = minDim
        )

        // Title icon badge on LEFT side of the top card box
        val iconPad = titleCardH * 0.14f
        val iconSize = titleCardH - iconPad * 2f
        val iconCx = titleRect.left + iconPad + iconSize / 2f
        val iconCy = titleRect.centerY()
        drawTitleMatchingIcon(
            canvas = canvas,
            cx = iconCx,
            cy = iconCy,
            size = iconSize,
            slideTitle = title,
            slideSubtitle = subtitle,
            explicitBrandHint = slide.brandLogoKey.ifBlank { slide.socialPlatformKey.ifBlank { slide.paymentBrandKey } },
            titleMatch = titleIconMatch,
            overallShowcase = showcase,
            customSpec = customSpec,
            customSvgIcon = slide.phpCustomSvgIcon,
            emojiFallback = slide.emoji,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            enterProgress = ((slideProgress - 0.03f) / 0.22f).coerceIn(0f, 1f),
            globalTimeSec = globalTimeSec
        )

        // Single-line BIG auto-sized typewriter title on RIGHT side of the top card box
        val titleTextLeft = titleRect.left + iconPad * 2f + iconSize + iconPad * 0.4f
        val titleTextRight = titleRect.right - titleCardH * 0.24f
        val titleTextW = max(60f, titleTextRight - titleTextLeft)
        val titleReveal = ((slideProgress - 0.06f) / 0.36f).coerceIn(0f, 1f)
        drawSingleLineTypedAutoFitText(
            canvas = canvas,
            text = title,
            left = titleTextLeft,
            centerY = titleRect.centerY(),
            maxWidth = titleTextW,
            maxTextSize = titleCardH * 0.56f,
            minTextSize = titleCardH * 0.21f,
            color = textPrimary,
            accentColor = primaryColor,
            revealProgress = titleReveal,
            globalTimeSec = globalTimeSec
        )
        canvas.restore()

        // 3. LOWER ALTERNATING SPLIT STAGE (metrics & synced carrying offsets computed above)

        // Subtle scene indicator dot row below the split stage (clean, minimal)
        if (totalSlides > 1) {
            val dotY = min(bottomSafeY - minDim * 0.014f, contentBottom + h * 0.025f)
            val dotR = max(4f, minDim * 0.007f)
            val dotGap = dotR * 3.1f
            val totalDotsW = (totalSlides - 1) * dotGap
            val startDotX = w / 2f - totalDotsW / 2f
            for (i in 0 until min(totalSlides, 18)) {
                val dx = startDotX + i * dotGap
                val isCurrent = i == slideIndex
                fillPaint.color = if (isCurrent) primaryColor else withAlpha(textPrimary, 70)
                if (isCurrent) {
                    canvas.drawRoundRect(
                        RectF(dx - dotR * 2.1f, dotY - dotR, dx + dotR * 2.1f, dotY + dotR),
                        dotR, dotR, fillPaint
                    )
                } else {
                    canvas.drawCircle(dx, dotY, dotR * 0.78f, fillPaint)
                }
            }
        }

        // 4. DRAW SUBTITLE CARD BOX (carried in by Character 1, auto-sized strictly inside padded box)
        canvas.save()
        canvas.translate(subSlideX, subBobY)
        val subRadius = minDim * 0.044f
        drawPremiumAnimatedCard(
            canvas = canvas,
            rect = subTargetRect,
            radius = subRadius,
            theme = theme,
            customColors = customColors,
            effectiveIsDark = effectiveIsDark,
            motionColors = intArrayOf(
                0xFF38BDF8.toInt(),
                primaryColor,
                0xFFEC4899.toInt(),
                0xFF10B981.toInt(),
                0xFFFACC15.toInt(),
                0xFF38BDF8.toInt()
            ),
            timeSec = globalTimeSec,
            phaseOffset = 140f,
            beatLevel = beatLevel,
            minDim = minDim
        )

        // Strictly clip content inside the subtitle card box so text NEVER goes outside!
        val clipPath = Path().apply {
            addRoundRect(
                RectF(subTargetRect.left + 4f, subTargetRect.top + 4f, subTargetRect.right - 4f, subTargetRect.bottom - 4f),
                subRadius, subRadius, Path.Direction.CW
            )
        }
        canvas.save()
        canvas.clipPath(clipPath)

        // Living premium graphic design interior inside the Subtitle Card Box
        DynamicWorldBackdrops.drawLivingSubtitleCardGraphics(
            canvas = canvas,
            rect = subTargetRect,
            radius = subRadius,
            primaryColor = primaryColor,
            effectiveIsDark = effectiveIsDark,
            timeSec = globalTimeSec,
            minDim = minDim
        )

        val innerPadX = subTargetRect.width() * 0.085f
        val innerPadY = subTargetRect.height() * 0.085f
        val subTextLeft = subTargetRect.left + innerPadX
        val subTextW = max(60f, subTargetRect.width() - innerPadX * 2f)
        var subCursorY = subTargetRect.top + innerPadY

        // Compact verdict badge if present (e.g., ✓ সঠিক / ✕ ভুল / ★ অফার)
        if (verdictUi.verdict != VerdictKind.NONE && verdictUi.badgeText.isNotBlank()) {
            val badgeH = min(minDim * 0.056f, subTargetRect.height() * 0.13f)
            val badgePop = easeOutBack(((slideProgress - 0.18f) / 0.20f).coerceIn(0f, 1f))
            if (badgePop > 0.02f) {
                badgeTextPaint.textSize = badgeH * 0.44f
                val badgeW = (badgeTextPaint.measureText(verdictUi.badgeText) + badgeH * 0.85f).coerceAtMost(subTextW)
                val bx = subTextLeft
                val br = RectF(bx, subCursorY, bx + badgeW, subCursorY + badgeH)
                canvas.save()
                canvas.scale(badgePop, badgePop, br.centerX(), br.centerY())
                fillPaint.color = withAlpha(verdictUi.badgeColor, if (effectiveIsDark) 62 else 36)
                canvas.drawRoundRect(br, badgeH / 2f, badgeH / 2f, fillPaint)
                borderPaint.color = verdictUi.badgeColor
                borderPaint.strokeWidth = max(1.8f, minDim * 0.0028f)
                canvas.drawRoundRect(br, badgeH / 2f, badgeH / 2f, borderPaint)
                badgeTextPaint.color = if (effectiveIsDark) Color.WHITE else verdictUi.badgeColor
                canvas.drawText(verdictUi.badgeText, br.centerX(), br.centerY() + badgeTextPaint.textSize * 0.34f, badgeTextPaint)
                canvas.restore()
                subCursorY += badgeH + innerPadY * 0.48f
            }
        }

        // Animated glowing accent divider bar
        val accentBarH = max(4f, minDim * 0.0085f)
        val accentBarW = subTextW * 0.36f * easeOutCubic(((slideProgress - 0.14f) / 0.24f).coerceIn(0f, 1f))
        if (accentBarW > 2f) {
            bgPaint.shader = LinearGradient(
                subTextLeft, subCursorY, subTextLeft + max(10f, accentBarW), subCursorY,
                primaryColor, 0xFF38BDF8.toInt(), Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(
                RectF(subTextLeft, subCursorY, subTextLeft + accentBarW, subCursorY + accentBarH),
                accentBarH / 2f, accentBarH / 2f, bgPaint
            )
            bgPaint.shader = null
        }
        subCursorY += accentBarH + innerPadY * 0.55f

        // Auto-sized BIG subtitle text strictly fitted to fill the remaining card box height & width
        val subAvailH = max(48f, (subTargetRect.bottom - innerPadY) - subCursorY)
        val subReveal = ((slideProgress - 0.16f) / 0.40f).coerceIn(0f, 1f)
        if (cleanCinemaMode && !showDecor) {
            KineticTypographyRenderer.drawKaraokeCaption(
                canvas = canvas,
                rawText = subtitle,
                rect = RectF(subTextLeft, subCursorY, subTextLeft + subTextW, subCursorY + subAvailH),
                slideProgress = slideProgress,
                beatLevel = beatLevel,
                globalTimeSec = globalTimeSec,
                accentColor = primaryColor,
                baseTextColor = textSecondary,
                maxTextSize = min(subAvailH * 0.36f, minDim * 0.095f),
                minTextSize = minDim * 0.025f,
                typeface = badgeTextPaint.typeface ?: Typeface.DEFAULT_BOLD,
                centered = false
            )
        } else {
            drawFittedBoxText(
                canvas = canvas,
                text = subtitle,
                left = subTextLeft,
                top = subCursorY,
                maxWidth = subTextW,
                maxHeight = subAvailH,
                maxTextSize = min(subAvailH * 0.38f, minDim * 0.105f),
                minTextSize = minDim * 0.025f,
                color = textSecondary,
                alignment = Layout.Alignment.ALIGN_NORMAL,
                bold = true,
                revealProgress = subReveal,
                accentColor = primaryColor,
                globalTimeSec = globalTimeSec
            )
        }

        canvas.restore() // end clipPath
        // Subtle rim-gripping cartoon hands on the outer card edge (Classic decor mode only)
        if (showDecor && presenterSkins != null && !isPortrait) {
            drawCarrierRimHands(
                canvas = canvas,
                rect = subTargetRect,
                onLeftEdge = subtitleOnLeft,
                skinColor = presenterSkins.first,
                isCarrying = isCarryingWalk,
                minDim = minDim,
                bobPhase = sin(globalTimeSec * 4.2f)
            )
        }
        canvas.restore() // end subSlideX

        // 5. DRAW OPPOSITE SHOWCASE STAGE (carried in by Character 2 & presented with hand pointing!)
        // + Computer Mouse Cursor Click & Zoom-Highlight!
        canvas.save()
        canvas.translate(visSlideX, visBobY)

        val clickStart = 0.40f
        val clickPeak = 0.58f
        val cursorGlideP = easeInOutCubic(((slideProgress - 0.24f) / 0.28f).coerceIn(0f, 1f))
        val isPressing = slideProgress in 0.52f..0.60f
        val zoomP = easeOutQuint(((slideProgress - 0.50f) / 0.24f).coerceIn(0f, 1f))
        val breathe = 1f + sin(globalTimeSec * 2.2f) * 0.012f * zoomP
        val showcaseZoom = (1.0f + 0.10f * zoomP) * breathe

        // OPEN / FRAMELESS Showcase Stage — NO box or border around logo/brand/gadget/cartoon!
        val glowCenterY = visTargetRect.top + visTargetRect.height() * 0.44f
        val spotR = min(visTargetRect.width(), visTargetRect.height()) * (0.48f + zoomP * 0.14f)
        if (zoomP > 0.04f) {
            glowPaint.shader = RadialGradient(
                visTargetRect.centerX(), glowCenterY, spotR,
                withAlpha(primaryColor, (zoomP * 92).toInt().coerceIn(0, 110)),
                Color.TRANSPARENT, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(visTargetRect.centerX(), glowCenterY, spotR, glowPaint)
            glowPaint.shader = null
        }

        // Subtle audio-reactive EQ ring (Classic decor mode only — keeps Clean Mode crisp & breathable)
        if (showDecor && zoomP > 0.15f) {
            drawAudioEqRing(
                canvas = canvas,
                cx = visTargetRect.centerX(),
                cy = glowCenterY,
                radius = min(visTargetRect.width(), visTargetRect.height()) * 0.38f,
                beatLevel = beatLevel,
                timeSec = globalTimeSec,
                color = withAlpha(primaryColor, (zoomP * 115).toInt()),
                bars = 20
            )
        }

        // Render the zoomed showcase centerpiece (clipped softly inside outer bounds with room for zoom highlight)
        val visualCx = visTargetRect.centerX()
        val visualCy = glowCenterY
        canvas.save()
        canvas.translate(visualCx, visualCy)
        canvas.scale(showcaseZoom, showcaseZoom)
        canvas.translate(-visualCx, -visualCy)

        val resolvedVisualName = drawHeroVisualShowcase(
            canvas = canvas,
            rect = visTargetRect,
            visualCx = visualCx,
            visualCy = visualCy,
            slideTitle = title,
            slideSubtitle = subtitle,
            customSpec = customSpec,
            showcase = showcase,
            verdictUi = verdictUi,
            customSvgIcon = slide.phpCustomSvgIcon,
            emojiFallback = slide.emoji,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            effectiveIsDark = effectiveIsDark,
            slideProgress = slideProgress,
            globalTimeSec = globalTimeSec,
            beatLevel = beatLevel,
            minDim = minDim
        )
        canvas.restore()

        // Bold name pill BELOW the zoomed logo/image/UI (sanitized — never shows raw '{'!)
        val labelToShow = GeminiCodeBlueprint.cleanToken(
            resolvedVisualName.ifBlank {
                customSpec?.visualLabel.orEmpty()
            }.ifBlank {
                customSpec?.logo?.name.orEmpty()
            }.ifBlank {
                customSpec?.imageLabel.orEmpty()
            }
        )
        if (labelToShow.isNotBlank()) {
            val pillH = min(minDim * 0.068f, visTargetRect.height() * 0.14f)
            val pillMaxW = visTargetRect.width() * 0.88f
            val pillBottom = visTargetRect.bottom - visTargetRect.height() * 0.03f
            val pillRect = RectF(
                visTargetRect.centerX() - pillMaxW / 2f,
                pillBottom - pillH,
                visTargetRect.centerX() + pillMaxW / 2f,
                pillBottom
            )
            // Auto-measure pill width
            badgeTextPaint.textSize = pillH * 0.48f
            val measured = badgeTextPaint.measureText(labelToShow)
            if (measured > pillMaxW * 0.78f) {
                badgeTextPaint.textSize = (pillH * 0.48f * (pillMaxW * 0.78f / measured)).coerceAtLeast(pillH * 0.26f)
            }
            val actualW = (badgeTextPaint.measureText(labelToShow) + pillH * 0.9f).coerceIn(pillH * 2.2f, pillMaxW)
            val tightPill = RectF(
                visTargetRect.centerX() - actualW / 2f,
                pillRect.top,
                visTargetRect.centerX() + actualW / 2f,
                pillRect.bottom
            )
            val popS = 1f + 0.08f * zoomP
            canvas.save()
            canvas.scale(popS, popS, tightPill.centerX(), tightPill.centerY())
            fillPaint.color = if (effectiveIsDark) 0xEE0F172A.toInt() else 0xF8FFFFFF.toInt()
            canvas.drawRoundRect(tightPill, pillH / 2f, pillH / 2f, fillPaint)
            borderPaint.color = if (zoomP > 0.3f) primaryColor else withAlpha(primaryColor, 145)
            borderPaint.strokeWidth = max(2f, minDim * 0.0036f)
            canvas.drawRoundRect(tightPill, pillH / 2f, pillH / 2f, borderPaint)
            badgeTextPaint.color = if (effectiveIsDark) Color.WHITE else 0xFF0F172A.toInt()
            canvas.drawText(labelToShow, tightPill.centerX(), tightPill.centerY() + badgeTextPaint.textSize * 0.34f, badgeTextPaint)
            canvas.restore()
        }

        // Animated Computer Mouse Cursor gliding onto the logo/visual (Classic decor mode only)
        if (showDecor && slideProgress >= 0.24f && slideProgress <= 0.95f) {
            val startX = if (subtitleOnLeft) visTargetRect.right + minDim * 0.05f else visTargetRect.left - minDim * 0.05f
            val startY = visTargetRect.bottom + minDim * 0.04f
            val clickX = visualCx + min(visTargetRect.width(), visTargetRect.height()) * 0.08f
            val clickY = visualCy + min(visTargetRect.width(), visTargetRect.height()) * 0.06f
            val curX = startX + (clickX - startX) * cursorGlideP
            val curY = startY + (clickY - startY) * cursorGlideP
            val cursorSize = max(28f, minDim * 0.072f)

            // Expanding multi-ring click ripple + sparkle burst right after cursor clicks
            if (slideProgress >= clickStart + 0.12f) {
                val ripP = ((slideProgress - (clickStart + 0.12f)) / 0.28f).coerceIn(0f, 1f)
                if (ripP in 0.01f..0.99f) {
                    val maxR = min(visTargetRect.width(), visTargetRect.height()) * 0.42f
                    val alpha1 = ((1f - ripP) * 210).toInt()
                    linePaint.color = withAlpha(primaryColor, alpha1)
                    linePaint.strokeWidth = max(3f, minDim * 0.006f * (1f - ripP * 0.5f))
                    canvas.drawCircle(clickX, clickY, maxR * ripP, linePaint)

                    val rip2 = ((ripP - 0.18f) / 0.82f).coerceIn(0f, 1f)
                    if (rip2 > 0.02f) {
                        linePaint.color = withAlpha(0xFF38BDF8.toInt(), ((1f - rip2) * 165).toInt())
                        linePaint.strokeWidth = max(2f, minDim * 0.004f)
                        canvas.drawCircle(clickX, clickY, maxR * 0.72f * rip2, linePaint)
                    }

                    // 8 tiny radial click sparkles
                    val sparkCount = 8
                    for (s in 0 until sparkCount) {
                        val ang = s * (2.0 * PI / sparkCount) + 0.3
                        val d1 = maxR * 0.28f * ripP
                        val d2 = maxR * 0.48f * ripP
                        linePaint.color = withAlpha(Color.WHITE, ((1f - ripP) * 220).toInt())
                        linePaint.strokeWidth = max(2.2f, minDim * 0.004f)
                        canvas.drawLine(
                            clickX + (cos(ang) * d1).toFloat(),
                            clickY + (sin(ang) * d1).toFloat(),
                            clickX + (cos(ang) * d2).toFloat(),
                            clickY + (sin(ang) * d2).toFloat(),
                            linePaint
                        )
                    }
                }
            }

            // Draw crisp white/black computer mouse cursor pointer
            val cursorFade = if (slideProgress > 0.84f) (1f - (slideProgress - 0.84f) / 0.11f).coerceIn(0f, 1f) else 1f
            if (cursorFade > 0.05f) {
                canvas.save()
                drawAnimatedMouseCursor(canvas, curX, curY, cursorSize, isPressing, primaryColor, cursorFade)
                canvas.restore()
            }
        }

        // Subtle rim-gripping / pointing cartoon hands (Classic decor mode only)
        if (showDecor && presenterSkins != null && !isPortrait) {
            if (isCarryingWalk) {
                drawCarrierRimHands(
                    canvas = canvas,
                    rect = visTargetRect,
                    onLeftEdge = !subtitleOnLeft,
                    skinColor = presenterSkins.second,
                    isCarrying = true,
                    minDim = minDim,
                    bobPhase = sin(globalTimeSec * 4.6f + 0.8f)
                )
            } else {
                drawPresenterPointingHand(
                    canvas = canvas,
                    rect = visTargetRect,
                    fromLeftEdge = !subtitleOnLeft,
                    skinColor = presenterSkins.second,
                    minDim = minDim,
                    timeSec = globalTimeSec
                )
            }
        }
        canvas.restore() // end visSlideX

        // 5B. BOLD MULTI-COLORED CURVED PEN-FLOW ARROWS (Classic decor mode only)
        if (showDecor) {
            drawCurvedFlowArrows(
                canvas = canvas,
                titleRect = titleRect,
                subRect = subTargetRect,
                visRect = visTargetRect,
                visualCx = visualCx,
                visualCy = visualCy,
                subtitleOnLeft = subtitleOnLeft,
                effectiveIsDark = effectiveIsDark,
                slideProgress = slideProgress,
                globalTimeSec = globalTimeSec,
                minDim = minDim,
                canvasWidth = w,
                compactOuterArc = showCharacters && !isPortrait
            )
        }

        // 6. Watermark-free output (no Cashflow corner logo)

        // 7. Bottom animated progress bar
        val barH = max(6f, h * 0.010f)
        val barY = h - barH - max(10f, h * 0.014f)
        val trackRect = RectF(padX, barY, w - padX, barY + barH)
        fillPaint.color = withAlpha(if (effectiveIsDark) Color.WHITE else Color.BLACK, 42)
        canvas.drawRoundRect(trackRect, barH / 2f, barH / 2f, fillPaint)
        val fillW = trackRect.width() * overallProgress.coerceIn(0f, 1f)
        if (fillW > 2f) {
            bgPaint.shader = LinearGradient(
                trackRect.left, barY, trackRect.left + fillW, barY,
                intArrayOf(theme.progressStart, 0xFF38BDF8.toInt(), theme.progressEnd),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(
                RectF(trackRect.left, barY, trackRect.left + fillW, barY + barH),
                barH / 2f, barH / 2f, bgPaint
            )
            bgPaint.shader = null
        }

        // 8. Final Outro (YouTube Subscribe + Facebook Page Follow buttons — watermark-free)
        if (isFinalSlide && slideProgress > 0.65f) {
            val outroAlpha = easeOutCubic(((slideProgress - 0.65f) / 0.18f).coerceIn(0f, 1f))
            drawChannelOutroOverlay(
                canvas = canvas,
                w = w,
                h = h,
                brandName = "",
                theme = theme,
                alpha = outroAlpha,
                minDim = minDim,
                context = context,
                globalTimeSec = globalTimeSec
            )
        }

        // 9. 2027 Optical Finish: Foreground parallax bokeh, film LUT color wash + 2-3% grain, and smooth cross-slide transition!
        if (cleanCinemaMode && !showDecor) {
            CinemaFilmLookEngine.drawForegroundParallaxLayer(canvas, w, h, activeFilmGrade, globalTimeSec, slideProgress, isPortrait)
            CinemaFilmLookEngine.drawFilmGradeAndGrain(canvas, w, h, activeFilmGrade, globalTimeSec, grainAlpha = 7)
            val trans = CinemaFilmLookEngine.resolveTransition(directorSpec?.transition, slideIndex, isDrama = false)
            CinemaFilmLookEngine.drawSlideTransition(canvas, w, h, slideProgress, trans, primaryColor)
        }
    }

    @Volatile
    private var subtleFxMode: Boolean = false

    private fun isDramaStageScene(slide: MotionSlide, customSpec: BlueprintCustomSpec?): Boolean {
        val dirMode = customSpec?.director?.sceneMode?.trim()?.lowercase().orEmpty()
        return when (dirMode) {
            "drama_stage", "drama", "cinema_drama", "roleplay", "story_stage" -> true
            "clean_cinema", "clean", "classic", "slide" -> false
            else -> {
                val dir = customSpec?.director
                (dir?.cast?.isNotEmpty() == true) ||
                    (dir?.interaction?.isNotBlank() == true) ||
                    slide.roleplayPresetKey.isNotBlank()
            }
        }
    }

    private fun resolveShowDecor(cleanCinemaMode: Boolean, customSpec: BlueprintCustomSpec?): Boolean {
        return customSpec?.director?.showDecor ?: !cleanCinemaMode
    }

    /**
     * Full-frame Cinema & Drama Director Stage:
     * Applies real cinematic camera moves (drone aerial, low/high angle, dolly, orbit, whip pan, speaker pan),
     * connects exact directed cast staging + 35 RoleplayInteractionRenderer presets + ScenePositioningRenderer,
     * floats any matching emoji/logo/product/symbol cleanly in the corner, and replaces cluttered double-boxes
     * with a crisp cinematic subtitle bar.
     */
    private fun renderDramaDirectorFrame(
        canvas: Canvas,
        w: Float,
        h: Float,
        minDim: Float,
        isPortrait: Boolean,
        slide: MotionSlide,
        title: String,
        subtitle: String,
        backdrop: StudioBackdropPalette,
        backdropKey: String,
        theme: PhpStudioTheme,
        customSpec: BlueprintCustomSpec?,
        showcase: ShowcaseMatch,
        verdictUi: VerdictUiResult,
        primaryColor: Int,
        secondaryColor: Int,
        effectiveIsDark: Boolean,
        slideProgress: Float,
        globalTimeSec: Float,
        beatLevel: Float,
        slideIndex: Int,
        overallProgress: Float,
        isFinalSlide: Boolean,
        context: android.content.Context?,
        showCharacters: Boolean
    ) {
        val director = customSpec?.director
        val camSpec = director?.camera
        val focusRatioX = when (camSpec?.focus) {
            "left" -> 0.34f
            "right" -> 0.66f
            "speaker" -> {
                val spk = director.cast.firstOrNull { it.speaking }
                when (spk?.position) {
                    "left", "center_left" -> 0.36f
                    "right", "center_right" -> 0.64f
                    else -> 0.50f
                }
            }
            "visual" -> 0.68f
            else -> 0.50f
        }
        val camIntensity = camSpec?.intensity ?: 1.0f

        // 1. CINEMA CAMERA TRANSFORM (drone aerial, low/high angle, orbit, dolly, whip pan, speaker pan!)
        CinematicCameraEngine.applyCameraTransform(
            canvas = canvas,
            w = w,
            h = h,
            slide = slide,
            progress = slideProgress,
            t = globalTimeSec,
            focusRatioX = focusRatioX,
            intensity = camIntensity
        )

        val sceneMoodHint = "$title $subtitle ${customSpec?.sceneDescription.orEmpty()} $backdropKey"
        val activeFilmGrade = CinemaFilmLookEngine.resolveGrade(
            explicitKey = director?.grade,
            sceneHint = sceneMoodHint,
            isDark = effectiveIsDark
        )
        val hybridPhoto = resolveHybridPhotoBitmap(slide, context)
        if (hybridPhoto != null && !hybridPhoto.isRecycled) {
            drawKenBurnsPhotoLayer(canvas, w, h, hybridPhoto, slideProgress, globalTimeSec, effectiveIsDark)
        } else {
            DynamicWorldBackdrops.drawAnimatedWorldBackdrop(
                canvas = canvas,
                w = w,
                h = h,
                backdrop = backdrop,
                theme = theme,
                sceneHint = sceneMoodHint,
                slideIndex = slideIndex,
                timeSec = globalTimeSec,
                beatLevel = beatLevel
            )
        }
        CinemaFilmLookEngine.drawAtmosphericDepthLayer(canvas, w, h, activeFilmGrade, globalTimeSec, slideProgress)

        // Subtle atmospheric floor shadow anchoring actors firmly to the world
        val stageTop = h * if (isPortrait) 0.14f else 0.10f
        val stageBottom = h * if (isPortrait) 0.78f else 0.79f
        val stageRect = RectF(w * 0.04f, stageTop, w * 0.96f, stageBottom)
        fillPaint.shader = LinearGradient(
            0f, stageBottom - h * 0.14f, 0f, h,
            intArrayOf(Color.TRANSPARENT, withAlpha(0xFF020617.toInt(), if (effectiveIsDark) 138 else 76)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, stageBottom - h * 0.14f, w, h, fillPaint)
        fillPaint.shader = null

        // 2. FULL-SCALE LIVE ACTING STAGE
        if (showCharacters) {
            val matchedPreset = RoleplayCatalog.findByKey(
                director?.interaction?.ifBlank { slide.roleplayPresetKey } ?: slide.roleplayPresetKey
            )
            when {
                director != null && director.cast.isNotEmpty() && matchedPreset == null -> {
                    drawDirectedCastStage(
                        canvas = canvas,
                        stageZone = stageRect,
                        cast = director.cast,
                        globalTimeSec = globalTimeSec,
                        slideProgress = slideProgress,
                        beatLevel = beatLevel,
                        accentColor = primaryColor,
                        rimColor = CinemaFilmLookEngine.rimLightColorFor(activeFilmGrade)
                    )
                }
                matchedPreset != null -> {
                    val tf = badgeTextPaint.typeface ?: Typeface.DEFAULT_BOLD
                    RoleplayInteractionRenderer.drawRoleplayScene(
                        canvas = canvas,
                        stageZone = stageRect,
                        preset = matchedPreset,
                        slide = slide,
                        tf = tf,
                        t = globalTimeSec,
                        beat = beatLevel,
                        rimColor = CinemaFilmLookEngine.rimLightColorFor(activeFilmGrade)
                    )
                }
                else -> {
                    ScenePositioningRenderer.drawPositionedScene(
                        canvas = canvas,
                        stageZone = stageRect,
                        slide = slide,
                        t = globalTimeSec,
                        beat = beatLevel,
                        progress = slideProgress,
                        rimColor = CinemaFilmLookEngine.rimLightColorFor(activeFilmGrade)
                    )
                }
            }
        }
        canvas.restore() // end cinema camera transform

        // 3. Film-grade vignette & optional 2.39:1 anamorphic letterbox bars
        val letterbox = slide.cinemaLetterbox || camSpec?.letterbox == true
        CinematicCameraEngine.drawCinemaOverlay(
            canvas = canvas,
            w = w,
            h = h,
            letterboxEnabled = letterbox,
            dramaIntensity = if (letterbox) 0.36f else 0.24f
        )

        // 4. Optional clean corner floating visual (emoji / brand logo / product / election symbol)
        val hasVisual = slide.emoji.isNotBlank() ||
            !customSpec?.logo?.name.isNullOrBlank() ||
            customSpec?.visuals?.isNotEmpty() == true ||
            showcase.brands.isNotEmpty()
        if (hasVisual) {
            val boxSize = minDim * (if (isPortrait) 0.24f else 0.23f)
            val padX = w * 0.045f
            val topOff = if (letterbox) h * 0.088f else h * 0.045f
            val cornerRect = RectF(w - padX - boxSize, topOff, w - padX, topOff + boxSize)
            drawHeroVisualShowcase(
                canvas = canvas,
                rect = cornerRect,
                visualCx = cornerRect.centerX(),
                visualCy = cornerRect.centerY(),
                slideTitle = title,
                slideSubtitle = subtitle,
                customSpec = customSpec,
                showcase = showcase,
                verdictUi = verdictUi,
                customSvgIcon = slide.phpCustomSvgIcon,
                emojiFallback = slide.emoji,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                effectiveIsDark = effectiveIsDark,
                slideProgress = slideProgress,
                globalTimeSec = globalTimeSec,
                beatLevel = beatLevel,
                minDim = minDim
            )
        }

        // 5. Sleek cinematic speaker tag + subtitle bar at the bottom (zero double-boxes or clutter!)
        val barH = max(6f, h * 0.008f)
        val barPadX = w * 0.052f
        val barBottomOffset = if (letterbox) h * 0.082f else max(12f, h * 0.018f)
        val subBarBottom = h - barBottomOffset - barH - h * 0.016f
        val subBarH = h * (if (isPortrait) 0.145f else 0.165f)
        val subBarRect = RectF(barPadX, subBarBottom - subBarH, w - barPadX, subBarBottom)

        val subEnter = easeOutQuint((slideProgress / 0.18f).coerceIn(0f, 1f))
        canvas.save()
        canvas.translate(0f, (1f - subEnter) * subBarH * 0.35f)

        fillPaint.shader = null
        fillPaint.color = withAlpha(0xFF020617.toInt(), (188 * subEnter).toInt().coerceIn(0, 210))
        val subR = subBarH * 0.22f
        canvas.drawRoundRect(subBarRect, subR, subR, fillPaint)
        borderPaint.color = withAlpha(primaryColor, (150 * subEnter).toInt().coerceIn(0, 180))
        borderPaint.strokeWidth = max(2f, minDim * 0.003f)
        canvas.drawRoundRect(subBarRect, subR, subR, borderPaint)

        // Active speaker badge floating on top-left of the subtitle bar
        val activeSpeakerName = GeminiCodeBlueprint.cleanToken(
            director?.cast?.firstOrNull { it.speaking }?.name
                ?: slide.speakerLabel.ifBlank { director?.cast?.firstOrNull { it.speaking }?.role.orEmpty() }
        )
        if (activeSpeakerName.isNotBlank()) {
            val tagH = max(24f, subBarH * 0.28f)
            badgeTextPaint.textSize = tagH * 0.56f
            val tagW = (badgeTextPaint.measureText(activeSpeakerName) + tagH * 1.1f).coerceIn(tagH * 2.5f, subBarRect.width() * 0.52f)
            val tagRect = RectF(subBarRect.left + subR * 0.8f, subBarRect.top - tagH * 0.58f, subBarRect.left + subR * 0.8f + tagW, subBarRect.top + tagH * 0.42f)
            fillPaint.color = primaryColor
            canvas.drawRoundRect(tagRect, tagH / 2f, tagH / 2f, fillPaint)
            badgeTextPaint.color = if (isColorDark(primaryColor)) Color.WHITE else 0xFF0F172A.toInt()
            canvas.drawText(activeSpeakerName, tagRect.centerX(), tagRect.centerY() + badgeTextPaint.textSize * 0.34f, badgeTextPaint)
        }

        val textPad = subBarH * 0.16f
        val lineText = subtitle.ifBlank { title }
        KineticTypographyRenderer.drawKaraokeCaption(
            canvas = canvas,
            rawText = lineText,
            rect = RectF(
                subBarRect.left + textPad,
                subBarRect.top + (if (activeSpeakerName.isNotBlank()) textPad * 1.18f else textPad * 0.6f),
                subBarRect.right - textPad,
                subBarRect.bottom - textPad * 0.45f
            ),
            slideProgress = slideProgress,
            beatLevel = beatLevel,
            globalTimeSec = globalTimeSec,
            accentColor = primaryColor,
            baseTextColor = Color.WHITE,
            maxTextSize = min(subBarH * 0.34f, minDim * 0.056f),
            minTextSize = minDim * 0.022f,
            typeface = badgeTextPaint.typeface ?: Typeface.DEFAULT_BOLD,
            centered = true
        )
        canvas.restore()

        // 6. Clean slim progress bar
        val progY = h - barBottomOffset - barH * 0.5f
        val trackRect = RectF(barPadX, progY, w - barPadX, progY + barH)
        fillPaint.color = withAlpha(Color.WHITE, 46)
        canvas.drawRoundRect(trackRect, barH / 2f, barH / 2f, fillPaint)
        val fillW = trackRect.width() * overallProgress.coerceIn(0f, 1f)
        if (fillW > 2f) {
            fillPaint.color = primaryColor
            canvas.drawRoundRect(RectF(trackRect.left, progY, trackRect.left + fillW, progY + barH), barH / 2f, barH / 2f, fillPaint)
        }

        if (isFinalSlide && slideProgress > 0.65f) {
            val outroAlpha = easeOutCubic(((slideProgress - 0.65f) / 0.18f).coerceIn(0f, 1f))
            drawChannelOutroOverlay(canvas, w, h, "", theme, outroAlpha, minDim, context, globalTimeSec)
        }

        // 7. 2027 Optical Finish: Foreground parallax bokeh, film LUT color wash + 2-3% grain, and smooth cross-slide transition!
        CinemaFilmLookEngine.drawForegroundParallaxLayer(canvas, w, h, activeFilmGrade, globalTimeSec, slideProgress, isPortrait)
        CinemaFilmLookEngine.drawFilmGradeAndGrain(canvas, w, h, activeFilmGrade, globalTimeSec, grainAlpha = 8)
        val trans = CinemaFilmLookEngine.resolveTransition(director?.transition, slideIndex, isDrama = true)
        CinemaFilmLookEngine.drawSlideTransition(canvas, w, h, slideProgress, trans, primaryColor)
    }

    /**
     * Resolves an optional user-picked real photo/screenshot for Hybrid Real Photo + 2D Motion scenes
     * (zero extra storage permissions — reuses existing Photo Picker stores).
     */
    private fun resolveHybridPhotoBitmap(slide: MotionSlide, context: android.content.Context?): Bitmap? {
        if (context == null) return null
        if (slide.promoUseCustomImage && slide.promoImageIndex >= 0) {
            PromoAssetManager.getProductBitmapAt(context, slide.promoImageIndex)?.let { return it }
        }
        if (slide.promoProductKey.isNotBlank() && slide.promoEnabled) {
            PromoAssetManager.getProductBitmap(context)?.let { return it }
        }
        if (slide.sceneId.startsWith("photo_")) {
            val id = slide.sceneId.removePrefix("photo_")
            AppScreenshotManager.getBitmap(id, context)?.let { return it }
        }
        return null
    }

    private fun drawKenBurnsPhotoLayer(
        canvas: Canvas,
        w: Float,
        h: Float,
        bmp: Bitmap,
        slideProgress: Float,
        globalTimeSec: Float,
        isDark: Boolean
    ) {
        val bw = bmp.width.toFloat().coerceAtLeast(1f)
        val bh = bmp.height.toFloat().coerceAtLeast(1f)
        val baseScale = max(w / bw, h / bh) * (1.03f + slideProgress * 0.08f)
        val drawW = bw * baseScale
        val drawH = bh * baseScale
        val driftX = sin(globalTimeSec * 0.35f) * (drawW - w) * 0.25f
        val left = (w - drawW) * 0.5f + driftX
        val top = (h - drawH) * 0.5f
        canvas.drawBitmap(bmp, null, RectF(left, top, left + drawW, top + drawH), null)
        // Soft cinematic scrim so foreground actors & Bengali captions stay crystal sharp
        fillPaint.shader = null
        fillPaint.color = withAlpha(0xFF020617.toInt(), if (isDark) 132 else 92)
        canvas.drawRect(0f, 0f, w, h, fillPaint)
    }

    /**
     * Renders Gemini's exact directed cast list: every actor stands/sits at their exact slot,
     * faces the requested direction, walks in/out on entry, highlights when speaking, and reacts when listening!
     */
    private fun drawDirectedCastStage(
        canvas: Canvas,
        stageZone: RectF,
        cast: List<BlueprintActorSpec>,
        globalTimeSec: Float,
        slideProgress: Float,
        beatLevel: Float,
        accentColor: Int,
        rimColor: Int = 0xFFFFE0B2.toInt()
    ) {
        val orderedCast = cast.take(8).sortedBy { actor ->
            when (actor.position) {
                "background" -> 0
                "center_left", "center_right", "left", "right", "center" -> 1
                "foreground" -> 2
                else -> 1
            }
        }
        val baseFloorY = stageZone.bottom - stageZone.height() * 0.04f
        val entryP = easeOutQuint((slideProgress / 0.24f).coerceIn(0f, 1f))

        orderedCast.forEachIndexed { idx, actor ->
            val count = orderedCast.size.coerceAtLeast(1)
            val fallbackRatio = if (count == 1) 0.50f else 0.18f + (idx.toFloat() / (count - 1).coerceAtLeast(1)) * 0.64f
            val slotXRatio = when (actor.position) {
                "left" -> 0.19f
                "center_left" -> 0.35f
                "center" -> 0.50f
                "center_right" -> 0.65f
                "right" -> 0.81f
                "foreground" -> if (idx % 2 == 0) 0.32f else 0.68f
                "background" -> 0.28f + (idx % 3) * 0.22f
                else -> fallbackRatio
            }
            val depthScale = when (actor.position) {
                "background" -> 0.72f
                "foreground" -> 1.08f
                else -> 0.94f
            }
            val floorY = when (actor.position) {
                "background" -> baseFloorY - stageZone.height() * 0.08f
                "foreground" -> baseFloorY + stageZone.height() * 0.02f
                else -> baseFloorY
            }
            val baseX = stageZone.left + stageZone.width() * slotXRatio
            val enterOffsetX = when (actor.entry) {
                "walk_left" -> -(1f - entryP) * stageZone.width() * 0.38f
                "walk_right" -> (1f - entryP) * stageZone.width() * 0.38f
                else -> 0f
            }
            val popScale = if (actor.entry == "pop_in") easeOutBack(entryP).coerceAtLeast(0.01f) else 1f
            val actorX = baseX + enterOffsetX
            val isEnteringWalk = (actor.entry == "walk_left" || actor.entry == "walk_right") && slideProgress < 0.24f

            val actorH = (stageZone.height() * 0.80f * depthScale * popScale).coerceIn(96f, stageZone.height() * 0.98f)
            val cy = floorY - actorH * 0.46f
            val spec = FullBodyCharacterRig.findById(resolveBackgroundRoleId(actor.role, "youth"))

            val pose = when {
                isEnteringWalk -> CharacterPose.WALKING
                actor.pose.contains("sit") -> CharacterPose.SITTING
                actor.pose.contains("run") -> CharacterPose.RUNNING
                actor.pose.contains("walk") -> CharacterPose.WALKING
                actor.pose.contains("pray") -> CharacterPose.PRAYING
                actor.pose.contains("phone") -> CharacterPose.PHONE_CALL
                actor.pose.contains("work") -> CharacterPose.WORKING_FARM
                else -> CharacterPose.STANDING
            }
            val reactionHint = actor.reaction.lowercase()
            val expr = when {
                actor.speaking -> resolveBackgroundExpression(actor.expression, actor.action, CharacterExpression.EXPLAINING)
                reactionHint.contains("shock") || reactionHint.contains("surpris") -> CharacterExpression.SHOCKED
                reactionHint.contains("laugh") || reactionHint.contains("happy") || reactionHint.contains("agree") -> CharacterExpression.HAPPY
                reactionHint.contains("sad") || reactionHint.contains("cry") -> CharacterExpression.SAD_CRYING
                reactionHint.contains("angry") -> CharacterExpression.ANGRY_WARNING
                reactionHint.contains("think") || reactionHint.contains("curious") -> CharacterExpression.THINKING_CONFUSED
                else -> resolveBackgroundExpression(actor.expression, actor.action, CharacterExpression.EXPLAINING)
            }

            // Soft spotlight under the active speaker so eye immediately finds who is talking
            if (actor.speaking) {
                glowPaint.shader = RadialGradient(
                    actorX, floorY, actorH * 0.42f,
                    withAlpha(accentColor, 95), Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                canvas.drawOval(RectF(actorX - actorH * 0.36f, floorY - actorH * 0.14f, actorX + actorH * 0.36f, floorY + actorH * 0.08f), glowPaint)
                glowPaint.shader = null
            }

            // Realistic double contact shadow + scene-matched directional rim glow
            CinemaFilmLookEngine.drawActorGroundedShadowAndRim(
                canvas = canvas,
                cx = actorX,
                cy = cy,
                floorY = floorY,
                actorHeight = actorH,
                rimColor = rimColor,
                isSpeaker = actor.speaking
            )

            val shouldFlipLeft = actor.facing == "left" || (actor.facing != "right" && actor.facing != "camera" && slotXRatio > 0.54f)
            canvas.save()
            if (shouldFlipLeft) {
                canvas.scale(-1f, 1f, actorX, cy)
            }
            FullBodyCharacterRig.drawFullBody(
                canvas = canvas,
                spec = spec,
                cx = actorX,
                cy = cy,
                totalHeight = actorH,
                t = globalTimeSec + idx * 0.45f,
                beat = if (actor.speaking) beatLevel else beatLevel * 0.25f,
                expression = expr,
                isWalking = isEnteringWalk || pose == CharacterPose.WALKING || pose == CharacterPose.RUNNING,
                isSpeaking = actor.speaking,
                pose = pose,
                onPhoneCall = pose == CharacterPose.PHONE_CALL,
                heldPropKey = actor.prop,
                pointingArm = actor.speaking && (actor.pose.contains("point") || actor.action.contains("point")),
                handOnChest = actor.reaction.contains("agree") || actor.reaction.contains("sad"),
                laughingEyes = actor.reaction.contains("laugh") || actor.expression.contains("laugh"),
                showSweatDrop = actor.reaction.contains("shock") || actor.reaction.contains("scared")
            )
            canvas.restore()
        }
    }

    /**
     * Draws two bold, multi-colored curved pen-stroke arrows guiding the viewer's eye:
     * 1) From the Top Title Card Box curving wide toward the Open Icon/Logo/Image Showcase
     * 2) From the Open Icon/Logo/Image Showcase curving smoothly into the Subtitle Card Box
     */
    private fun drawCurvedFlowArrows(
        canvas: Canvas,
        titleRect: RectF,
        subRect: RectF,
        visRect: RectF,
        visualCx: Float,
        visualCy: Float,
        subtitleOnLeft: Boolean,
        effectiveIsDark: Boolean,
        slideProgress: Float,
        globalTimeSec: Float,
        minDim: Float,
        canvasWidth: Float,
        compactOuterArc: Boolean = false
    ) {
        val dir = if (subtitleOnLeft) 1f else -1f
        val visMin = min(visRect.width(), visRect.height())
        val visCoreR = visMin * 0.34f
        val strokeW = max(9f, minDim * 0.0205f)
        val edgePad = strokeW * 1.15f

        // Arrow 1 progress (draws right as presenters set the card & logo down)
        val p1 = easeOutCubic(((slideProgress - 0.24f) / 0.26f).coerceIn(0f, 1f))
        // Arrow 2 progress (draws sequentially from the Icon/Logo curving into the Subtitle Card Box)
        val p2 = easeOutCubic(((slideProgress - 0.42f) / 0.28f).coerceIn(0f, 1f))

        if (p1 <= 0.01f && p2 <= 0.01f) return

        // --- Arrow 1: Title Card Box -> Open Icon/Logo/Image (curves cleanly inside presenter lane) ---
        val a1StartX = (visualCx - dir * visRect.width() * 0.18f)
            .coerceIn(titleRect.left + minDim * 0.09f, titleRect.right - minDim * 0.09f)
        val a1StartY = titleRect.bottom - 2f

        val a1EndX = (visualCx + dir * visCoreR * 0.96f)
            .coerceIn(visRect.left + edgePad, visRect.right - edgePad)
        val a1EndY = (visualCy - visCoreR * 0.36f)
            .coerceAtLeast(titleRect.bottom + strokeW * 3.8f)

        val outerX = if (subtitleOnLeft) {
            if (compactOuterArc) {
                (visRect.right + visMin * 0.055f).coerceIn(a1EndX + visMin * 0.08f, canvasWidth - edgePad)
            } else {
                (visRect.right + (canvasWidth - visRect.right) * 0.40f)
                    .coerceIn(a1EndX + visMin * 0.14f, canvasWidth - edgePad)
            }
        } else {
            if (compactOuterArc) {
                (visRect.left - visMin * 0.055f).coerceIn(edgePad, a1EndX - visMin * 0.08f)
            } else {
                (visRect.left * 0.60f)
                    .coerceIn(edgePad, a1EndX - visMin * 0.14f)
            }
        }
        val arrow1Path = Path().apply {
            moveTo(a1StartX, a1StartY)
            cubicTo(
                outerX, a1StartY + (a1EndY - a1StartY) * 0.10f,
                outerX, a1StartY + (a1EndY - a1StartY) * 0.80f,
                a1EndX, a1EndY
            )
        }
        val arrow1Colors = intArrayOf(
            0xFFFF1E8A.toInt(), // Vivid Hot Pink
            0xFFFF7A00.toInt(), // Bright Orange
            0xFFFACC15.toInt(), // Rich Gold
            0xFF00E5FF.toInt()  // Electric Cyan
        )
        if (p1 > 0.01f) {
            drawSingleCurvedMarkerArrow(
                canvas = canvas,
                fullPath = arrow1Path,
                drawProgress = p1,
                strokeWidth = strokeW,
                colors = arrow1Colors,
                startColor = arrow1Colors.first(),
                endColor = arrow1Colors.last(),
                effectiveIsDark = effectiveIsDark,
                globalTimeSec = globalTimeSec,
                phaseOffset = 0f
            )
        }

        // --- Arrow 2: Open Icon/Logo/Image -> Subtitle Card Box (sweeps gracefully in a deep curved arc into facing card edge) ---
        val a2StartX = (visualCx - dir * visCoreR * 0.88f)
            .coerceIn(visRect.left + edgePad, visRect.right - edgePad)
        val a2StartY = visualCy + visCoreR * 0.42f

        val a2EndX = if (subtitleOnLeft) subRect.right + 2f else subRect.left - 2f
        val a2EndY = subRect.top + subRect.height() * 0.64f

        val safeCurveBottom = min(
            subRect.bottom - subRect.height() * 0.10f,
            max(a2StartY, a2EndY) + minDim * 0.16f
        )
        val arrow2Path = Path().apply {
            moveTo(a2StartX, a2StartY)
            cubicTo(
                a2StartX - dir * abs(a2StartX - a2EndX) * 0.24f, safeCurveBottom,
                a2EndX + dir * abs(a2StartX - a2EndX) * 0.24f, safeCurveBottom,
                a2EndX, a2EndY
            )
        }
        val arrow2Colors = intArrayOf(
            0xFF00E5FF.toInt(), // Electric Cyan
            0xFF10B981.toInt(), // Emerald Green
            0xFFA3E635.toInt(), // Lime Gold
            0xFFA855F7.toInt(), // Royal Purple
            0xFFFF1E8A.toInt()  // Hot Pink
        )
        if (p2 > 0.01f) {
            drawSingleCurvedMarkerArrow(
                canvas = canvas,
                fullPath = arrow2Path,
                drawProgress = p2,
                strokeWidth = strokeW,
                colors = arrow2Colors,
                startColor = arrow2Colors.first(),
                endColor = arrow2Colors.last(),
                effectiveIsDark = effectiveIsDark,
                globalTimeSec = globalTimeSec,
                phaseOffset = 0.5f
            )
        }
    }

    private fun drawSingleCurvedMarkerArrow(
        canvas: Canvas,
        fullPath: Path,
        drawProgress: Float,
        strokeWidth: Float,
        colors: IntArray,
        startColor: Int,
        endColor: Int,
        effectiveIsDark: Boolean,
        globalTimeSec: Float,
        phaseOffset: Float
    ) {
        val pm = PathMeasure(fullPath, false)
        val totalLen = pm.length
        if (totalLen <= 4f) return

        val segLen = totalLen * drawProgress.coerceIn(0f, 1f)
        val drawnPath = Path()
        pm.getSegment(0f, segLen, drawnPath, true)

        val bounds = RectF()
        fullPath.computeBounds(bounds, true)
        val grad = LinearGradient(
            bounds.left, bounds.top, bounds.right + 1f, bounds.bottom + 1f,
            colors,
            null,
            Shader.TileMode.CLAMP
        )

        val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        // 1. Soft depth glow/shadow behind thick arrow
        arrowPaint.color = if (effectiveIsDark) 0x55000000 else 0x400F172A
        arrowPaint.strokeWidth = strokeWidth * 1.62f
        canvas.drawPath(drawnPath, arrowPaint)

        // 2. Crisp contrasting casing outline so arrow reads unmistakably on every clean background
        arrowPaint.color = if (effectiveIsDark) 0xE6FFFFFF.toInt() else 0xE61F1A17.toInt()
        arrowPaint.strokeWidth = strokeWidth * 1.24f
        canvas.drawPath(drawnPath, arrowPaint)

        // 3. Thick vibrant multi-color pen stroke
        arrowPaint.shader = grad
        arrowPaint.strokeWidth = strokeWidth
        canvas.drawPath(drawnPath, arrowPaint)
        arrowPaint.shader = null

        // 4. Subtle moving bright highlight dash gliding along the completed curved arrow
        if (drawProgress > 0.92f) {
            val dashLen = strokeWidth * 2.6f
            val gapLen = strokeWidth * 3.8f
            val flowShift = -((globalTimeSec * 85f + phaseOffset * 120f) % (dashLen + gapLen))
            arrowPaint.color = 0xB8FFFFFF.toInt()
            arrowPaint.strokeWidth = strokeWidth * 0.34f
            arrowPaint.pathEffect = DashPathEffect(floatArrayOf(dashLen, gapLen), flowShift)
            canvas.drawPath(drawnPath, arrowPaint)
            arrowPaint.pathEffect = null
        }

        // Start anchor pin dot
        val startPos = floatArrayOf(0f, 0f)
        val dummyTan = floatArrayOf(0f, 0f)
        if (pm.getPosTan(0f, startPos, dummyTan)) {
            fillPaint.color = if (effectiveIsDark) Color.WHITE else 0xFF1F1A17.toInt()
            canvas.drawCircle(startPos[0], startPos[1], strokeWidth * 0.80f, fillPaint)
            fillPaint.color = startColor
            canvas.drawCircle(startPos[0], startPos[1], strokeWidth * 0.56f, fillPaint)
        }

        // Current tip position & tangent
        val tipPos = floatArrayOf(0f, 0f)
        val tipTan = floatArrayOf(1f, 0f)
        if (pm.getPosTan(segLen, tipPos, tipTan)) {
            val tx = tipPos[0]
            val ty = tipPos[1]
            val angleDeg = Math.toDegrees(atan2(tipTan[1].toDouble(), tipTan[0].toDouble())).toFloat()

            // Glowing pen-nib circle while actively drawing
            if (drawProgress < 0.88f) {
                fillPaint.color = 0x66FFFFFF
                canvas.drawCircle(tx, ty, strokeWidth * 1.45f, fillPaint)
                fillPaint.color = Color.WHITE
                canvas.drawCircle(tx, ty, strokeWidth * 0.70f, fillPaint)
            }

            // Bold arrowhead popping in smoothly at the end of the stroke
            val headPop = easeOutBack(((drawProgress - 0.55f) / 0.45f).coerceIn(0f, 1f))
            if (headPop > 0.04f) {
                val headLen = strokeWidth * 2.55f * headPop
                val headHalfW = strokeWidth * 1.48f * headPop
                val headPath = Path().apply {
                    moveTo(headLen * 0.55f, 0f)
                    lineTo(-headLen * 0.55f, -headHalfW)
                    lineTo(-headLen * 0.25f, 0f)
                    lineTo(-headLen * 0.55f, headHalfW)
                    close()
                }
                canvas.save()
                canvas.translate(tx, ty)
                canvas.rotate(angleDeg)

                // Contrasting outline around arrowhead
                val baseStroke = strokeWidth
                val headOutline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeJoin = Paint.Join.ROUND
                    color = if (effectiveIsDark) Color.WHITE else 0xFF1F1A17.toInt()
                }
                headOutline.strokeWidth = max(2.2f, baseStroke * 0.28f)
                // Fill arrowhead with crisp end accent color gradient
                fillPaint.shader = LinearGradient(
                    -headLen * 0.5f, 0f, headLen * 0.5f, 0f,
                    colors[(colors.size - 2).coerceAtLeast(0)], endColor, Shader.TileMode.CLAMP
                )
                canvas.drawPath(headPath, headOutline)
                canvas.drawPath(headPath, fillPaint)
                fillPaint.shader = null
                canvas.restore()
            }
        }
    }

    /**
     * Draws a luxury card box with soft drop shadow, deep gradient interior, top specular sheen,
     * diagonal shimmer, and a continuously rotating multi-color SweepGradient glowing border.
     */
    private fun drawPremiumAnimatedCard(
        canvas: Canvas,
        rect: RectF,
        radius: Float,
        theme: PhpStudioTheme,
        customColors: CustomCardColors?,
        effectiveIsDark: Boolean,
        motionColors: IntArray,
        timeSec: Float,
        phaseOffset: Float,
        beatLevel: Float,
        minDim: Float
    ) {
        // Layered soft ambient drop shadow
        val shadowExpand = max(4f, minDim * 0.012f)
        val shadowDrop = max(8f, minDim * 0.022f)
        glowPaint.shader = null
        glowPaint.color = withAlpha(0xFF000000.toInt(), if (effectiveIsDark) 105 else 48)
        canvas.drawRoundRect(
            RectF(rect.left - shadowExpand * 0.4f, rect.top + shadowDrop * 0.7f, rect.right + shadowExpand * 0.4f, rect.bottom + shadowDrop),
            radius + 4f, radius + 4f, glowPaint
        )
        glowPaint.color = withAlpha(motionColors.first(), (if (effectiveIsDark) 42 else 26) + (beatLevel * 24).toInt())
        canvas.drawRoundRect(
            RectF(rect.left - shadowExpand, rect.top + shadowDrop * 0.35f, rect.right + shadowExpand, rect.bottom + shadowDrop * 0.6f),
            radius + 8f, radius + 8f, glowPaint
        )

        // Deep premium interior fill
        val topBg = customColors?.bg ?: if (effectiveIsDark) blendColor(theme.cardBg, 0xFF0F172A.toInt(), 0.35f) else 0xF7FFFFFF.toInt()
        val botBg = customColors?.bgAlt ?: if (effectiveIsDark) blendColor(theme.cardBgAlt, 0xFF020617.toInt(), 0.45f) else 0xF7EEF2FF.toInt()
        cardPaint.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, topBg, botBg, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, radius, radius, cardPaint)
        cardPaint.shader = null

        // Moving subtle glass sheen diagonally across the card
        val sheenClip = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(sheenClip)
        val gloss = RectF(rect.left + radius * 0.25f, rect.top + 2f, rect.right - radius * 0.25f, rect.top + rect.height() * 0.22f)
        fillPaint.shader = LinearGradient(
            gloss.left, gloss.top, gloss.left, gloss.bottom,
            withAlpha(Color.WHITE, if (effectiveIsDark) 32 else 135),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(gloss, radius * 0.5f, radius * 0.5f, fillPaint)
        fillPaint.shader = null

        // Travelling shimmer ribbon
        val sweepPos = ((timeSec * 0.28f + phaseOffset * 0.005f) % 1.6f) - 0.3f
        val sx = rect.left + rect.width() * sweepPos
        val bandW = rect.width() * 0.24f
        fillPaint.shader = LinearGradient(
            sx - bandW, rect.top, sx + bandW, rect.bottom,
            intArrayOf(Color.TRANSPARENT, withAlpha(Color.WHITE, if (effectiveIsDark) 20 else 44), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(rect, fillPaint)
        fillPaint.shader = null
        canvas.restore()

        // Outer soft glowing multi-color border
        val sweep = SweepGradient(rect.centerX(), rect.centerY(), motionColors, null)
        borderMatrix.reset()
        borderMatrix.postRotate((timeSec * 56f + phaseOffset) % 360f, rect.centerX(), rect.centerY())
        sweep.setLocalMatrix(borderMatrix)

        borderPaint.shader = sweep
        borderPaint.strokeWidth = max(6f, minDim * 0.011f)
        borderPaint.alpha = 85
        canvas.drawRoundRect(rect, radius, radius, borderPaint)

        // Crisp sharp rotating multi-color border stroke
        borderPaint.strokeWidth = max(2.6f, minDim * 0.0052f)
        borderPaint.alpha = 255
        canvas.drawRoundRect(rect, radius, radius, borderPaint)
        borderPaint.shader = null
    }

    /**
     * Draws the matching icon tile on one side of the top Title Card Box.
     */
    private fun drawTitleMatchingIcon(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        slideTitle: String,
        slideSubtitle: String,
        explicitBrandHint: String,
        titleMatch: ShowcaseMatch,
        overallShowcase: ShowcaseMatch,
        customSpec: BlueprintCustomSpec?,
        customSvgIcon: String,
        emojiFallback: String,
        primaryColor: Int,
        secondaryColor: Int,
        enterProgress: Float,
        globalTimeSec: Float
    ) {
        val exactBrand = ExactLogoResolver.matchStrictBrandOnly(slideTitle, explicitBrandHint)
            ?: ExactLogoResolver.matchStrictBrandOnly(slideSubtitle, "")
        val matchedProduct = if (exactBrand == null) {
            ProductCatalog.matchProductsForCard(slideTitle, maxResults = 1).firstOrNull()
                ?: ProductCatalog.matchProducts(slideSubtitle, maxResults = 1).firstOrNull()
        } else null
        val brand = titleMatch.brands.firstOrNull() ?: overallShowcase.brands.firstOrNull()
        val ctxIcon = titleMatch.contextIcons.firstOrNull() ?: overallShowcase.contextIcons.firstOrNull()
        val logo = customSpec?.logo?.takeIf { !it.isEmpty }
        val gadgetKey = AuthenticVectorAssets.resolveGadgetKey("${customSpec?.visualLabel.orEmpty()} ${customSpec?.logo?.name.orEmpty()} $slideTitle")
        val semanticIcon = if (exactBrand == null && matchedProduct == null && brand == null) {
            SmartIconMatcher.matchStrict(slideTitle) ?: SmartIconMatcher.matchStrict(slideSubtitle)
        } else null
        val bob = sin(globalTimeSec * 3.2f) * size * 0.03f
        val scale = easeOutBack(enterProgress)

        canvas.save()
        canvas.translate(cx, cy + bob)
        canvas.scale(scale, scale)
        when {
            exactBrand != null -> {
                ExactLogoResolver.drawResolvedIcon(
                    canvas = canvas,
                    icon = exactBrand,
                    cx = 0f,
                    cy = 0f,
                    size = size * 0.96f,
                    tf = hindSiliguri ?: Typeface.DEFAULT_BOLD,
                    drawTileBg = true,
                    t = globalTimeSec
                )
            }
            matchedProduct != null -> {
                val half = size * 0.48f
                val bgRect = RectF(-half, -half, half, half)
                fillPaint.shader = null
                fillPaint.color = 0xFAFFFFFF.toInt()
                canvas.drawRoundRect(bgRect, size * 0.22f, size * 0.22f, fillPaint)
                borderPaint.shader = null
                borderPaint.color = matchedProduct.primaryColorOrAccent()
                borderPaint.strokeWidth = max(2f, size * 0.035f)
                canvas.drawRoundRect(bgRect, size * 0.22f, size * 0.22f, borderPaint)
                ProductItemIllustrations.drawProduct(
                    canvas = canvas,
                    item = matchedProduct,
                    cx = 0f,
                    cy = 0f,
                    size = size * 0.86f,
                    tf = hindSiliguri ?: Typeface.DEFAULT_BOLD,
                    t = globalTimeSec
                )
            }
            brand != null -> {
                AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, 0f, 0f, size * 1.05f, brand, globalTimeSec, hindSiliguri)
            }
            logo != null -> {
                val cleanName = GeminiCodeBlueprint.cleanToken(logo.name)
                val exactFromLogo = ExactLogoResolver.matchStrictBrandOnly(cleanName, "")
                if (exactFromLogo != null) {
                    ExactLogoResolver.drawResolvedIcon(
                        canvas = canvas,
                        icon = exactFromLogo,
                        cx = 0f,
                        cy = 0f,
                        size = size * 0.96f,
                        tf = hindSiliguri ?: Typeface.DEFAULT_BOLD,
                        drawTileBg = true,
                        t = globalTimeSec
                    )
                } else {
                    val matched = PhpBrandCatalog.resolveBrands(cleanName).firstOrNull()
                        ?: PhpBrandCatalog.getOrCreateCustomBrand(cleanName)
                    if (matched.key.startsWith("custom_")) {
                        val safeGlyph = GeminiCodeBlueprint.cleanToken(logo.glyph)
                            .filter { it.isLetterOrDigit() || it in '\u0980'..'\u09FF' }
                            .ifBlank { matched.shortGlyph }
                            .take(3)
                        val customBrand = matched.copy(
                            primaryColor = parseSafeColor(logo.primaryHex) ?: primaryColor,
                            secondaryColor = parseSafeColor(logo.secondaryHex) ?: secondaryColor,
                            shortGlyph = safeGlyph
                        )
                        AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, 0f, 0f, size * 1.05f, customBrand, globalTimeSec, hindSiliguri)
                    } else {
                        AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, 0f, 0f, size * 1.05f, matched, globalTimeSec, hindSiliguri)
                    }
                }
            }
            gadgetKey != null -> {
                AuthenticVectorAssets.drawOriginalGadgetOrObject(canvas, 0f, 0f, size * 1.12f, gadgetKey, primaryColor, globalTimeSec)
            }
            semanticIcon != null -> {
                PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                    canvas = canvas,
                    icon = semanticIcon,
                    cx = 0f,
                    cy = 0f,
                    boxSize = size * 0.96f,
                    t = globalTimeSec,
                    beat = 0.35f,
                    showBadgePill = false,
                    phaseOffset = 0f,
                    badgeTypeface = hindSiliguri ?: Typeface.DEFAULT_BOLD
                )
            }
            customSvgIcon.isNotBlank() -> {
                drawLogoDrawOnTrace(canvas, customSvgIcon, size * 0.84f, primaryColor, 1f)
            }
            ctxIcon != null -> {
                badgeTextPaint.textSize = size * 0.76f
                val fm = badgeTextPaint.fontMetrics
                canvas.drawText(ctxIcon.emoji, 0f, -(fm.ascent + fm.descent) / 2f, badgeTextPaint)
            }
            emojiFallback.isNotBlank() -> {
                badgeTextPaint.textSize = size * 0.76f
                val fm = badgeTextPaint.fontMetrics
                canvas.drawText(emojiFallback, 0f, -(fm.ascent + fm.descent) / 2f, badgeTextPaint)
            }
            else -> {
                val b = BrandSpec("spark", "", "✦", "custom", primaryColor, secondaryColor)
                AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, 0f, 0f, size * 1.04f, b, globalTimeSec, hindSiliguri)
            }
        }
        canvas.restore()
    }

    private fun ProductCatalog.ProductItem.primaryColorOrAccent(): Int =
        Color.argb(215, Color.red(primaryHex), Color.green(primaryHex), Color.blue(primaryHex))

    /**
     * Draws a soft voice-beat-synced radial glow halo and subtle orbiting star sparkles
     * behind logos, icons, emojis, and vector illustrations to bring them to life.
     */
    private fun drawLivingGlowAndSparkles(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        glowColor: Int,
        timeSec: Float,
        beatLevel: Float,
        enter: Float,
        seed: Float = 0f
    ) {
        if (enter <= 0.05f || radius <= 4f) return
        val beat = beatLevel.coerceIn(0f, 1f)
        val pulse = 1f + 0.08f * sin(timeSec * 2.8f + seed) + beat * 0.14f
        val glowR = (radius * 1.18f * pulse).coerceAtLeast(10f)
        val alpha = ((74 + beat * 52f + 16f * sin(timeSec * 3.1f + seed)) * enter.coerceAtMost(1f))
            .toInt().coerceIn(0, 145)
        glowPaint.shader = RadialGradient(
            cx, cy, glowR,
            intArrayOf(
                withAlpha(glowColor, alpha),
                withAlpha(glowColor, (alpha * 0.35f).toInt()),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, glowR, glowPaint)
        glowPaint.shader = null

        // In Clean Cinema Mode, skip the busy rotating dashed ring & 6 orbiting sparkles —
        // keep ONE crisp soft radial glow halo so the icon/emoji/logo feels alive yet calm!
        if (!subtleFxMode && enter > 0.20f) {
            val ringR = radius * (0.98f + 0.04f * sin(timeSec * 2.0f + seed) + beat * 0.04f)
            val ringAlpha = ((82f + 46f * beat) * enter.coerceAtMost(1f)).toInt().coerceIn(0, 145)
            borderPaint.shader = null
            borderPaint.color = withAlpha(glowColor, ringAlpha)
            borderPaint.strokeWidth = max(2f, radius * 0.028f)
            borderPaint.pathEffect = DashPathEffect(floatArrayOf(radius * 0.16f, radius * 0.12f), 0f)
            canvas.save()
            canvas.rotate((timeSec * 24f + seed * 35f) % 360f, cx, cy)
            canvas.drawCircle(cx, cy, ringR, borderPaint)
            canvas.restore()
            borderPaint.pathEffect = null
        }

        if (!subtleFxMode && enter > 0.22f) {
            val spAlpha = ((190f + 65f * beat) * ((enter - 0.22f) / 0.78f).coerceIn(0f, 1f))
                .toInt().coerceIn(0, 250)
            for (i in 0 until 6) {
                val angle = timeSec * (0.55f + (i % 3) * 0.12f) + i * (PI.toFloat() / 3f) + seed
                val dist = radius * (0.88f + 0.12f * sin(timeSec * 2.4f + i * 1.4f + seed))
                val sx = cx + cos(angle) * dist
                val sy = cy + sin(angle) * dist * 0.90f
                val twinkle = (0.35f + 0.65f * abs(sin(timeSec * 3.8f + i * 1.9f + seed)))
                val sr = (radius * (0.058f + 0.028f * beat) * twinkle).coerceAtLeast(2.4f)
                fillPaint.shader = null
                fillPaint.color = withAlpha(if (i % 2 == 0) Color.WHITE else glowColor, (spAlpha * twinkle).toInt().coerceIn(0, 255))
                val path = Path().apply {
                    moveTo(sx, sy - sr * 1.7f)
                    quadTo(sx, sy, sx + sr * 1.7f, sy)
                    quadTo(sx, sy, sx, sy + sr * 1.7f)
                    quadTo(sx, sy, sx - sr * 1.7f, sy)
                    quadTo(sx, sy, sx, sy - sr * 1.7f)
                    close()
                }
                canvas.drawPath(path, fillPaint)
            }
        }
    }

    /**
     * Applies living animated motion (resolution-independent float bob, beat-synced breathing scale,
     * and gentle lively tilt sway) around (cx, cy). Must be paired with canvas.save()/restore().
     */
    private fun applyLivingVisualMotion(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        enter: Float,
        timeSec: Float,
        beatLevel: Float,
        seed: Float = 0f,
        amplitudeScale: Float = 1f,
        floatAmpPx: Float = 10f
    ) {
        val beat = beatLevel.coerceIn(0f, 1f)
        val floatY = sin(timeSec * 2.6f + seed) * floatAmpPx * amplitudeScale
        val swayDeg = sin(timeSec * 2.0f + seed * 1.3f) * 2.8f * amplitudeScale
        val breathe = 1f + 0.036f * sin(timeSec * 3.0f + seed * 0.7f) * amplitudeScale + beat * 0.045f * amplitudeScale
        val s = (enter * breathe).coerceAtLeast(0.01f)
        canvas.translate(cx, cy + floatY)
        canvas.rotate(swayDeg)
        canvas.scale(s, s)
    }

    /**
     * Draws ANY Unicode emoji (rocket, AI robot, ballot box, boat, paddy, scale, product, gadget, flag, etc.)
     * BIG, CRISP, and TRULY ALIVE right beside the text slide box with glow disc, ambient shadow,
     * rotating sparkles, bouncy spring enter, float bob, tilt sway, and beat-reactive pulse.
     */
    private fun drawLiveAnimatedEmojiShowcase(
        canvas: Canvas,
        emoji: String,
        cx: Float,
        cy: Float,
        stageMin: Float,
        accentColor: Int,
        enter: Float,
        timeSec: Float,
        beatLevel: Float,
        effectiveIsDark: Boolean,
        seed: Float
    ) {
        val safeEmoji = emoji.trim().ifBlank { "✨" }
        val haloR = stageMin * 0.44f
        drawLivingGlowAndSparkles(canvas, cx, cy, haloR, accentColor, timeSec, beatLevel, enter, seed = seed)

        // Luminous floating glass disc behind emoji so bright/dark emojis pop off ANY background
        val beat = beatLevel.coerceIn(0f, 1f)
        val floatAmp = (stageMin * 0.038f).coerceAtLeast(6f)
        val floatY = sin(timeSec * 2.8f + seed) * floatAmp
        val swayDeg = sin(timeSec * 2.1f + seed * 1.2f) * 4.2f
        val pulse = 1f + 0.045f * sin(timeSec * 3.2f + seed * 0.8f) + beat * 0.055f
        val discScale = (enter * (0.96f + 0.04f * sin(timeSec * 2.2f + seed))).coerceAtLeast(0.01f)

        canvas.save()
        canvas.translate(cx, cy + floatY * 0.55f)
        canvas.scale(discScale, discScale)
        fillPaint.shader = RadialGradient(
            0f, -haloR * 0.14f, haloR * 0.96f,
            intArrayOf(
                withAlpha(if (effectiveIsDark) 0xFF1E293B.toInt() else Color.WHITE, if (effectiveIsDark) 170 else 210),
                withAlpha(accentColor, if (effectiveIsDark) 58 else 42),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.65f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(0f, 0f, haloR * 0.92f, fillPaint)
        fillPaint.shader = null
        canvas.restore()

        // Main BIG living emoji with subtle 3D ambient shadow
        canvas.save()
        canvas.translate(cx, cy + floatY)
        canvas.rotate(swayDeg)
        val emojiScale = (enter * pulse).coerceAtLeast(0.01f)
        canvas.scale(emojiScale, emojiScale)
        val prevTextAlign = badgeTextPaint.textAlign
        val prevShadow = badgeTextPaint.color
        badgeTextPaint.textAlign = Paint.Align.CENTER
        badgeTextPaint.textSize = (stageMin * 0.76f).coerceAtLeast(36f)
        val fm = badgeTextPaint.fontMetrics
        val baseline = -(fm.ascent + fm.descent) / 2f
        badgeTextPaint.setShadowLayer(stageMin * 0.08f, 0f, stageMin * 0.032f, 0x66000000)
        badgeTextPaint.color = Color.WHITE
        canvas.drawText(safeEmoji, 0f, baseline, badgeTextPaint)
        badgeTextPaint.clearShadowLayer()
        badgeTextPaint.color = prevShadow
        badgeTextPaint.textAlign = prevTextAlign
        canvas.restore()
    }

    private sealed class SequentialShowcaseItem {
        data class Brand(val brand: BrandSpec) : SequentialShowcaseItem()
        data class ExactLogo(val icon: ResolvedIcon, val accentColor: Int) : SequentialShowcaseItem()
        data class VectorIcon(val icon: MatchedIcon, val label: String = "") : SequentialShowcaseItem()
        data class Product(val product: ProductCatalog.ProductItem) : SequentialShowcaseItem()
        data class Gadget(val key: String, val label: String) : SequentialShowcaseItem()
        data class SvgIcon(val svgPath: String, val label: String, val color: Int) : SequentialShowcaseItem()
        data class EmojiItem(val emoji: String, val label: String, val color: Int) : SequentialShowcaseItem()
        data class LiveGraph(val title: String, val values: List<Float>, val labels: List<String>, val color: Int) : SequentialShowcaseItem()
    }

    private fun hasGraphCue(haystack: String): Boolean {
        val h = haystack.lowercase()
        return listOf(
            "গ্রাফ", "চার্ট", "গ্রোথ", "পরিসংখ্যান", "অনুপাত", "শতকরা", "হিসাব", "বিক্রি",
            "লাভ", "আয় ", "আয় ", "খরচ", "বৃদ্ধি", "কমে", "বেড়েছে", "বেড়েছে",
            "graph", "chart", "growth", "stat", "percent", "%", "profit", "revenue", "sales"
        ).any { h.contains(it) }
    }

    /**
     * Collects ALL mentioned brands, tools, products, gadgets, icons, emojis, and graphs on a slide
     * in spoken order so the subtitle card stays steady while visuals cycle smoothly one-by-one.
     */
    private fun collectSequentialVisuals(
        slideTitle: String,
        slideSubtitle: String,
        customSpec: BlueprintCustomSpec?,
        primaryColor: Int
    ): List<SequentialShowcaseItem> {
        val out = mutableListOf<SequentialShowcaseItem>()
        val seenKeys = HashSet<String>()
        val fullText = "$slideSubtitle $slideTitle"

        fun addUnique(key: String, item: SequentialShowcaseItem) {
            if (seenKeys.add(key.lowercase())) out.add(item)
        }

        // 1. Explicit multi-visuals list supplied by Gemini (highest priority, exact spoken order!)
        customSpec?.visuals?.forEach { vis ->
            val vName = GeminiCodeBlueprint.cleanToken(vis.name)
            val vColor = parseSafeColor(vis.primaryHex) ?: primaryColor
            when (vis.type.lowercase()) {
                "graph", "chart", "stat", "bar", "line" -> {
                    val vals = if (vis.values.size >= 2) vis.values else listOf(28f, 48f, 68f, 92f)
                    val lbls = if (vis.labels.size >= vals.size) vis.labels else List(vals.size) { "${it + 1}" }
                    addUnique("graph_${vName.ifBlank { "default" }}", SequentialShowcaseItem.LiveGraph(vName.ifBlank { "গ্রাফ" }, vals, lbls, vColor))
                }
                "product" -> {
                    val prod = ProductCatalog.matchProducts(vName, maxResults = 1).firstOrNull()
                    if (prod != null) addUnique("prod_${prod.key}", SequentialShowcaseItem.Product(prod))
                    else {
                        val b = PhpBrandCatalog.resolveBrands(vName, "", maxCount = 1).firstOrNull()
                        if (b != null) addUnique("brand_${b.key}", SequentialShowcaseItem.Brand(b))
                        else if (vis.emoji.isNotBlank()) addUnique("emoji_${vis.emoji}", SequentialShowcaseItem.EmojiItem(vis.emoji, vName, vColor))
                        else if (vName.isNotBlank()) addUnique("custom_${vName}", SequentialShowcaseItem.Brand(PhpBrandCatalog.getOrCreateCustomBrand(vName).copy(primaryColor = vColor)))
                    }
                }
                "symbol", "party_symbol", "politics", "election" -> {
                    val vec = SmartIconMatcher.matchStrict(vName)
                    val cleanEm = vis.emoji.ifBlank { GeminiCodeBlueprint.extractFirstEmoji(vName) }
                    when {
                        vec != null -> addUnique("vec_${vec.key}", SequentialShowcaseItem.VectorIcon(vec, vName.ifBlank { vec.badgeText }))
                        vis.svgPath.isNotBlank() -> addUnique("svg_${vis.svgPath.take(18)}", SequentialShowcaseItem.SvgIcon(vis.svgPath, vName, vColor))
                        cleanEm.isNotBlank() -> addUnique("emoji_$cleanEm", SequentialShowcaseItem.EmojiItem(cleanEm, vName.replace(cleanEm, "").trim(), vColor))
                        vName.isNotBlank() -> {
                            val b = PhpBrandCatalog.resolveBrands(vName, "", maxCount = 1).firstOrNull()
                            if (b != null) addUnique("brand_${b.key}", SequentialShowcaseItem.Brand(b))
                            else addUnique("custom_$vName", SequentialShowcaseItem.Brand(PhpBrandCatalog.getOrCreateCustomBrand(vName).copy(primaryColor = vColor)))
                        }
                    }
                }
                "gadget", "device", "tool", "ai_tool" -> {
                    val b = PhpBrandCatalog.resolveBrands(vName, "", maxCount = 1).firstOrNull()
                    val exact = ExactLogoResolver.matchStrictBrandOnly(vName, vName)
                    val gKey = AuthenticVectorAssets.resolveGadgetKey(vName)
                    val cleanEm = vis.emoji.ifBlank { GeminiCodeBlueprint.extractFirstEmoji(vName) }
                    when {
                        b != null -> addUnique("brand_${b.key}", SequentialShowcaseItem.Brand(b))
                        exact != null -> addUnique("exact_${exact.key}", SequentialShowcaseItem.ExactLogo(exact, vColor))
                        gKey != null -> addUnique("gadget_$gKey", SequentialShowcaseItem.Gadget(gKey, vName.ifBlank { gKey.replaceFirstChar { it.uppercase() } }))
                        vis.svgPath.isNotBlank() -> addUnique("svg_${vis.svgPath.take(18)}", SequentialShowcaseItem.SvgIcon(vis.svgPath, vName, vColor))
                        cleanEm.isNotBlank() -> addUnique("emoji_$cleanEm", SequentialShowcaseItem.EmojiItem(cleanEm, vName.replace(cleanEm, "").trim(), vColor))
                        vName.isNotBlank() -> addUnique("custom_${vName}", SequentialShowcaseItem.Brand(PhpBrandCatalog.getOrCreateCustomBrand(vName).copy(primaryColor = vColor)))
                    }
                }
                "emoji" -> {
                    val em = GeminiCodeBlueprint.extractFirstEmoji(vis.emoji)
                        .ifBlank { GeminiCodeBlueprint.extractFirstEmoji(vName) }
                        .ifBlank { vis.emoji.ifBlank { vName } }
                    val lbl = vName.replace(em, "").trim()
                    if (em.isNotBlank()) addUnique("emoji_$em", SequentialShowcaseItem.EmojiItem(em, lbl, vColor))
                }
                "icon", "svg" -> {
                    val b = PhpBrandCatalog.resolveBrands(vName, "", maxCount = 1).firstOrNull()
                    val exact = ExactLogoResolver.matchStrictBrandOnly(vName, vName)
                    val vec = SmartIconMatcher.matchStrict(vName)
                    val cleanEm = vis.emoji.ifBlank { GeminiCodeBlueprint.extractFirstEmoji(vName) }
                    when {
                        vis.svgPath.isNotBlank() -> addUnique("svg_${vis.svgPath.take(18)}", SequentialShowcaseItem.SvgIcon(vis.svgPath, vName, vColor))
                        b != null -> addUnique("brand_${b.key}", SequentialShowcaseItem.Brand(b))
                        exact != null -> addUnique("exact_${exact.key}", SequentialShowcaseItem.ExactLogo(exact, vColor))
                        vec is MatchedIcon.Politics -> addUnique("vec_${vec.key}", SequentialShowcaseItem.VectorIcon(vec, vName.ifBlank { vec.badgeText }))
                        cleanEm.isNotBlank() -> addUnique("emoji_$cleanEm", SequentialShowcaseItem.EmojiItem(cleanEm, vName.replace(cleanEm, "").trim(), vColor))
                        vec != null -> addUnique("vec_${vec.key}", SequentialShowcaseItem.VectorIcon(vec, vName.ifBlank { vec.badgeText }))
                        vName.isNotBlank() -> {
                            val gKey = AuthenticVectorAssets.resolveGadgetKey(vName)
                            if (gKey != null) addUnique("gadget_$gKey", SequentialShowcaseItem.Gadget(gKey, vName))
                            else addUnique("custom_$vName", SequentialShowcaseItem.Brand(PhpBrandCatalog.getOrCreateCustomBrand(vName).copy(primaryColor = vColor)))
                        }
                    }
                }
                else -> { // "logo" / brand
                    val b = PhpBrandCatalog.resolveBrands(vName, "", maxCount = 1).firstOrNull()
                    val exact = ExactLogoResolver.matchStrictBrandOnly(vName, vName)
                    val vec = if (b == null && exact == null) SmartIconMatcher.matchStrict(vName) else null
                    val cleanEm = vis.emoji.ifBlank { GeminiCodeBlueprint.extractFirstEmoji(vName) }
                    when {
                        b != null -> addUnique("brand_${b.key}", SequentialShowcaseItem.Brand(b))
                        exact != null -> addUnique("exact_${exact.key}", SequentialShowcaseItem.ExactLogo(exact, vColor))
                        vec is MatchedIcon.Politics -> addUnique("vec_${vec.key}", SequentialShowcaseItem.VectorIcon(vec, vName.ifBlank { vec.badgeText }))
                        vis.svgPath.isNotBlank() -> addUnique("svg_${vis.svgPath.take(18)}", SequentialShowcaseItem.SvgIcon(vis.svgPath, vName, vColor))
                        cleanEm.isNotBlank() && vName.isBlank() -> addUnique("emoji_$cleanEm", SequentialShowcaseItem.EmojiItem(cleanEm, "", vColor))
                        vName.isNotBlank() -> addUnique("custom_$vName", SequentialShowcaseItem.Brand(PhpBrandCatalog.getOrCreateCustomBrand(vName).copy(primaryColor = vColor)))
                        cleanEm.isNotBlank() -> addUnique("emoji_$cleanEm", SequentialShowcaseItem.EmojiItem(cleanEm, "", vColor))
                    }
                }
            }
        }

        // If Gemini didn't send >=2 explicit visuals, auto-discover ALL items mentioned in the spoken text in order!
        if (out.size < 2) {
            val lower = fullText.lowercase()
            val discovered = mutableListOf<Pair<Int, Pair<String, SequentialShowcaseItem>>>()

            PhpBrandCatalog.resolveBrands(slideSubtitle, slideTitle, maxCount = 8).forEach { b ->
                val pos = b.keywords.mapNotNull { kw ->
                    val idx = lower.indexOf(kw.lowercase())
                    if (idx >= 0) idx else null
                }.minOrNull() ?: Int.MAX_VALUE
                discovered.add(pos to ("brand_${b.key}" to SequentialShowcaseItem.Brand(b)))
            }
            ProductCatalog.matchProducts(fullText, maxResults = 6).forEach { prod ->
                val pos = prod.keywords.mapNotNull { kw ->
                    val idx = lower.indexOf(kw.lowercase())
                    if (idx >= 0) idx else null
                }.minOrNull() ?: lower.indexOf(prod.nameBn.lowercase()).takeIf { it >= 0 } ?: Int.MAX_VALUE
                discovered.add(pos to ("prod_${prod.key}" to SequentialShowcaseItem.Product(prod)))
            }
            val polMatch = SmartIconMatcher.matchStrict(fullText)
            if (polMatch is MatchedIcon.Politics) {
                discovered.add((Int.MAX_VALUE - 3) to ("vec_${polMatch.key}" to SequentialShowcaseItem.VectorIcon(polMatch, polMatch.badgeText)))
            }
            AuthenticVectorAssets.resolveAllGadgetKeys(fullText, maxCount = 6).forEach { gKey ->
                discovered.add((Int.MAX_VALUE - 2) to ("gadget_$gKey" to SequentialShowcaseItem.Gadget(gKey, gKey.replaceFirstChar { it.uppercase() })))
            }
            val inlineEmojis = GeminiCodeBlueprint.extractAllEmojis(fullText, limit = 4)
            if (inlineEmojis.size >= 2 || (out.isEmpty() && discovered.isEmpty() && inlineEmojis.isNotEmpty())) {
                inlineEmojis.forEachIndexed { idx, em ->
                    discovered.add((fullText.indexOf(em).takeIf { it >= 0 } ?: (Int.MAX_VALUE - 1 + idx)) to ("emoji_$em" to SequentialShowcaseItem.EmojiItem(em, "", primaryColor)))
                }
            }
            if (hasGraphCue(fullText) && out.none { it is SequentialShowcaseItem.LiveGraph }) {
                val vals = listOf(28f, 46f, 68f, 92f)
                val lbls = listOf("ধাপ ১", "ধাপ ২", "ধাপ ৩", "ধাপ ৪")
                discovered.add((Int.MAX_VALUE - 1) to ("graph_auto" to SequentialShowcaseItem.LiveGraph("গ্রোথ গ্রাফ", vals, lbls, primaryColor)))
            }

            discovered.sortedBy { it.first }.forEach { (_, pair) ->
                addUnique(pair.first, pair.second)
            }
        }
        return out.take(10)
    }

    /** Draws a crisp live-animated rounded bar + trend-line chart inside the showcase stage. */
    private fun drawLiveAnimatedGraph(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        graph: SequentialShowcaseItem.LiveGraph,
        localProgress: Float,
        timeSec: Float,
        effectiveIsDark: Boolean
    ) {
        val w = size * 0.96f
        val h = size * 0.78f
        val left = cx - w / 2f
        val top = cy - h / 2f
        val card = RectF(left, top, left + w, top + h)
        val radius = size * 0.08f
        fillPaint.shader = null
        fillPaint.color = if (effectiveIsDark) 0xEE0F172A.toInt() else 0xF8FFFFFF.toInt()
        canvas.drawRoundRect(card, radius, radius, fillPaint)
        borderPaint.shader = null
        borderPaint.color = withAlpha(graph.color, 185)
        borderPaint.strokeWidth = max(2.5f, size * 0.014f)
        canvas.drawRoundRect(card, radius, radius, borderPaint)

        val padX = w * 0.10f
        val headerH = h * 0.18f
        badgeTextPaint.color = if (effectiveIsDark) Color.WHITE else 0xFF0F172A.toInt()
        badgeTextPaint.textSize = (h * 0.088f).coerceAtLeast(12f)
        canvas.drawText(fitSingleLine(badgeTextPaint, graph.title.ifBlank { "গ্রাফ" }, w - padX * 1.4f), cx, top + headerH * 0.72f, badgeTextPaint)

        val plotLeft = left + padX
        val plotRight = card.right - padX
        val plotTop = top + headerH + h * 0.05f
        val plotBottom = card.bottom - h * 0.17f
        val plotH = max(20f, plotBottom - plotTop)
        val plotW = max(30f, plotRight - plotLeft)

        // Subtle grid lines
        linePaint.color = withAlpha(if (effectiveIsDark) Color.WHITE else 0xFF0F172A.toInt(), 36)
        linePaint.strokeWidth = 1.5f
        for (g in 0..3) {
            val gy = plotTop + (plotH * g / 3f)
            canvas.drawLine(plotLeft, gy, plotRight, gy, linePaint)
        }

        val vals = graph.values.ifEmpty { listOf(30f, 55f, 80f) }
        val maxVal = (vals.maxOrNull() ?: 100f).coerceAtLeast(1f)
        val growP = easeOutQuint((localProgress / 0.58f).coerceIn(0f, 1f))
        val slotW = plotW / vals.size
        val barW = (slotW * 0.54f).coerceAtLeast(8f)
        val palette = intArrayOf(graph.color, 0xFF38BDF8.toInt(), 0xFF10B981.toInt(), 0xFFA855F7.toInt(), 0xFFF43F5E.toInt())
        val linePath = Path()

        vals.forEachIndexed { i, rawV ->
            val bxCenter = plotLeft + slotW * (i + 0.5f)
            val norm = (rawV / maxVal).coerceIn(0.08f, 1f)
            val stagger = easeOutQuint(((growP * 1.25f) - i * 0.10f).coerceIn(0f, 1f))
            val shimmer = 1f + 0.018f * sin(timeSec * 3.0f + i * 0.9f)
            val bh = plotH * norm * stagger * shimmer
            val bt = plotBottom - bh
            val br = RectF(bxCenter - barW / 2f, bt, bxCenter + barW / 2f, plotBottom)
            val col = palette[i % palette.size]
            fillPaint.shader = LinearGradient(bxCenter, bt, bxCenter, plotBottom, col, withAlpha(col, 145), Shader.TileMode.CLAMP)
            canvas.drawRoundRect(br, barW * 0.22f, barW * 0.22f, fillPaint)
            fillPaint.shader = null

            val lbl = graph.labels.getOrNull(i).orEmpty()
            if (lbl.isNotBlank()) {
                badgeTextPaint.color = if (effectiveIsDark) 0xFFCBD5E1.toInt() else 0xFF334155.toInt()
                badgeTextPaint.textSize = (h * 0.068f).coerceAtLeast(10f)
                canvas.drawText(lbl.take(8), bxCenter, card.bottom - h * 0.06f, badgeTextPaint)
            }
            if (i == 0) linePath.moveTo(bxCenter, bt) else linePath.lineTo(bxCenter, bt)
        }

        if (vals.size >= 2 && growP > 0.25f) {
            linePaint.color = withAlpha(0xFFFFFFFF.toInt(), (200 * ((growP - 0.25f) / 0.75f).coerceIn(0f, 1f)).toInt())
            linePaint.strokeWidth = max(2.2f, size * 0.014f)
            canvas.drawPath(linePath, linePaint)
        }
    }

    /** Renders a single sequential showcase item smoothly inside the opposite showcase stage. */
    private fun drawSingleSequentialItem(
        canvas: Canvas,
        item: SequentialShowcaseItem,
        visualCx: Float,
        visualCy: Float,
        stageMin: Float,
        enter: Float,
        localProgress: Float,
        globalTimeSec: Float,
        beatLevel: Float,
        effectiveIsDark: Boolean,
        seed: Float
    ): String {
        val floatAmp = (stageMin * 0.032f).coerceAtLeast(5f)
        return when (item) {
            is SequentialShowcaseItem.Brand -> {
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.48f, item.brand.primaryColor, globalTimeSec, beatLevel, enter, seed = seed)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = seed, amplitudeScale = 0.90f, floatAmpPx = floatAmp)
                AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, 0f, 0f, stageMin * 0.92f, item.brand, globalTimeSec, hindSiliguri)
                canvas.restore()
                item.brand.displayName
            }
            is SequentialShowcaseItem.ExactLogo -> {
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.46f, item.accentColor, globalTimeSec, beatLevel, enter, seed = seed)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = seed, amplitudeScale = 0.90f, floatAmpPx = floatAmp)
                ExactLogoResolver.drawResolvedIcon(canvas, item.icon, 0f, 0f, stageMin * 0.86f, hindSiliguri ?: Typeface.DEFAULT_BOLD, true, globalTimeSec)
                canvas.restore()
                item.icon.displayName
            }
            is SequentialShowcaseItem.VectorIcon -> {
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.48f, item.icon.glowHex, globalTimeSec, beatLevel, enter, seed = seed)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = seed, amplitudeScale = 0.95f, floatAmpPx = floatAmp)
                PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                    canvas = canvas,
                    icon = item.icon,
                    cx = 0f,
                    cy = 0f,
                    boxSize = stageMin * 0.90f,
                    t = globalTimeSec,
                    beat = beatLevel,
                    showBadgePill = false,
                    phaseOffset = seed,
                    badgeTypeface = hindSiliguri ?: Typeface.DEFAULT_BOLD
                )
                canvas.restore()
                item.label.ifBlank { item.icon.badgeText }
            }
            is SequentialShowcaseItem.Product -> {
                val half = stageMin * 0.42f
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, half * 1.06f, item.product.primaryColorOrAccent(), globalTimeSec, beatLevel, enter, seed = seed)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = seed, amplitudeScale = 0.90f, floatAmpPx = floatAmp)
                fillPaint.shader = null
                fillPaint.color = 0xFAFFFFFF.toInt()
                val pRect = RectF(-half, -half, half, half)
                canvas.drawRoundRect(pRect, stageMin * 0.14f, stageMin * 0.14f, fillPaint)
                borderPaint.shader = null
                borderPaint.color = item.product.primaryColorOrAccent()
                borderPaint.strokeWidth = max(3f, stageMin * 0.018f)
                canvas.drawRoundRect(pRect, stageMin * 0.14f, stageMin * 0.14f, borderPaint)
                ProductItemIllustrations.drawProduct(canvas, item.product, 0f, 0f, stageMin * 0.76f, hindSiliguri ?: Typeface.DEFAULT_BOLD, globalTimeSec)
                canvas.restore()
                item.product.nameBn
            }
            is SequentialShowcaseItem.Gadget -> {
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.48f, item.label.hashCode() or 0xFF38BDF8.toInt(), globalTimeSec, beatLevel, enter, seed = seed)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = seed, amplitudeScale = 0.92f, floatAmpPx = floatAmp)
                AuthenticVectorAssets.drawOriginalGadgetOrObject(canvas, 0f, 0f, stageMin * 0.94f, item.key, 0xFF38BDF8.toInt(), globalTimeSec)
                canvas.restore()
                item.label
            }
            is SequentialShowcaseItem.SvgIcon -> {
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.46f, item.color, globalTimeSec, beatLevel, enter, seed = seed)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = seed, amplitudeScale = 0.90f, floatAmpPx = floatAmp)
                drawLogoDrawOnTrace(canvas, item.svgPath, stageMin * 0.84f, item.color, (localProgress / 0.48f).coerceIn(0f, 1f))
                canvas.restore()
                item.label
            }
            is SequentialShowcaseItem.EmojiItem -> {
                drawLiveAnimatedEmojiShowcase(
                    canvas = canvas,
                    emoji = item.emoji,
                    cx = visualCx,
                    cy = visualCy,
                    stageMin = stageMin * 1.02f,
                    accentColor = item.color,
                    enter = enter,
                    timeSec = globalTimeSec,
                    beatLevel = beatLevel,
                    effectiveIsDark = effectiveIsDark,
                    seed = seed
                )
                item.label
            }
            is SequentialShowcaseItem.LiveGraph -> {
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.48f, item.color, globalTimeSec, beatLevel, enter, seed = seed)
                canvas.save()
                canvas.translate(visualCx, visualCy)
                val sc = enter.coerceAtLeast(0.01f)
                canvas.scale(sc, sc)
                drawLiveAnimatedGraph(canvas, 0f, 0f, stageMin * 0.96f, item, localProgress, globalTimeSec, effectiveIsDark)
                canvas.restore()
                item.title
            }
        }
    }

    /**
     * Draws the hero showcase visual opposite the subtitle card (logo / brand / AI / social / MFS /
     * product / website-or-app UI mockup / Gemini drawOps / cartoon) and returns its display name.
     */
    private fun drawHeroVisualShowcase(
        canvas: Canvas,
        rect: RectF,
        visualCx: Float,
        visualCy: Float,
        slideTitle: String,
        slideSubtitle: String,
        customSpec: BlueprintCustomSpec?,
        showcase: ShowcaseMatch,
        verdictUi: VerdictUiResult,
        customSvgIcon: String,
        emojiFallback: String,
        primaryColor: Int,
        secondaryColor: Int,
        effectiveIsDark: Boolean,
        slideProgress: Float,
        globalTimeSec: Float,
        beatLevel: Float,
        minDim: Float
    ): String {
        val stageMin = min(rect.width(), rect.height())
        val logo = customSpec?.logo?.takeIf { !it.isEmpty }
        val hasShapes = customSpec?.drawOps?.isNotEmpty() == true
        val hasCartoon = customSpec?.cartoon?.needed == true
        val uiMockupType = customSpec?.uiMockup?.trim()?.lowercase().orEmpty()
        val enter = easeOutBack((slideProgress / 0.30f).coerceIn(0f, 1f))
        val rawMatchedBrand = logo?.name?.takeIf { it.isNotBlank() }?.let {
            PhpBrandCatalog.resolveBrands(it, "", maxCount = 1).firstOrNull()
        } ?: showcase.brands.firstOrNull()

        val fullSlideHay = "$slideSubtitle $slideTitle".lowercase()
        val explicitlyMentionsCellfin = listOf("cellfin", "সেলফিন", "islami bank", "ইসলামী ব্যাংক").any { fullSlideHay.contains(it) }
        val isStaleCfPlaceholder = (logo?.glyph?.trim().equals("CF", ignoreCase = true) ||
            rawMatchedBrand?.key == "cellfin") && !explicitlyMentionsCellfin
        val matchedPrimaryBrand = if (isStaleCfPlaceholder) showcase.brands.firstOrNull { it.key != "cellfin" } else rawMatchedBrand

        val matchedExactForHero = ExactLogoResolver.matchStrictBrandOnly(
            fullSlideHay,
            if (isStaleCfPlaceholder) "" else logo?.name.orEmpty()
        )
        val matchedProductForHero = ProductCatalog.matchProductsForCard(slideSubtitle, maxResults = 1).firstOrNull()
            ?: ProductCatalog.matchProducts(slideSubtitle, maxResults = 1).firstOrNull()
            ?: ProductCatalog.matchProductsForCard(slideTitle, maxResults = 1).firstOrNull()
        val matchedGadgetForHero = AuthenticVectorAssets.resolveGadgetKey(
            "${customSpec?.visualLabel.orEmpty()} ${customSpec?.imageLabel.orEmpty()} $slideSubtitle $slideTitle $emojiFallback"
        )
        val matchedSemanticForHero = SmartIconMatcher.matchStrict(slideSubtitle)
            ?: SmartIconMatcher.matchStrict(slideTitle)
            ?: customSpec?.visualLabel?.takeIf { it.isNotBlank() }?.let { SmartIconMatcher.matchStrict(it) }
        val effectiveEmoji = GeminiCodeBlueprint.extractFirstEmoji(emojiFallback)
            .ifBlank { GeminiCodeBlueprint.cleanToken(emojiFallback) }
            .ifBlank { GeminiCodeBlueprint.extractFirstEmoji(slideTitle) }
            .ifBlank { GeminiCodeBlueprint.extractFirstEmoji(slideSubtitle) }
        val hasExplicitGeminiEmoji = effectiveEmoji.isNotBlank() &&
            effectiveEmoji != "✨" && effectiveEmoji != "✦" && effectiveEmoji != "💡"
        val heroFloatAmp = (stageMin * 0.032f).coerceAtLeast(5f)
        val brandActuallyInText = matchedPrimaryBrand != null &&
            matchedPrimaryBrand.keywords.any { kw -> kw.isNotBlank() && fullSlideHay.contains(kw.lowercase()) }
        val isMfsAppShowcase = uiMockupType == "app" &&
            matchedPrimaryBrand?.key in listOf("bkash", "nagad", "rocket", "upay") &&
            brandActuallyInText
        val skipGenericAppMockup = uiMockupType in listOf("app", "social") &&
            !isMfsAppShowcase &&
            !brandActuallyInText &&
            (isStaleCfPlaceholder || matchedExactForHero != null || matchedProductForHero != null || matchedGadgetForHero != null || matchedPrimaryBrand == null)

        val interactiveMode = InteractivePlatformMockup.detectInteractiveMode(
            explicitUiMockup = if (skipGenericAppMockup) "" else uiMockupType,
            title = slideTitle,
            subtitle = slideSubtitle,
            matchedBrand = matchedPrimaryBrand
        )

        // Collect ALL mentioned products, tools, brands, gadgets, icons & graphs in spoken order!
        val seqVisuals = collectSequentialVisuals(slideTitle, slideSubtitle, customSpec, primaryColor)
        val shouldCycleSequentially = (seqVisuals.size >= 3) ||
            (seqVisuals.size == 2 && !showcase.isComparison && !hasShapes && interactiveMode.isNullOrBlank()) ||
            (customSpec?.visuals?.size ?: 0) >= 2

        if (shouldCycleSequentially) {
            val count = seqVisuals.size
            val rawSlot = (slideProgress * count).coerceIn(0f, count - 0.0001f)
            val activeIdx = rawSlot.toInt().coerceIn(0, count - 1)
            val localP = (rawSlot - activeIdx).coerceIn(0f, 1f)
            val enterLocal = easeOutQuint((localP / 0.24f).coerceIn(0f, 1f))
            val exitScale = if (activeIdx < count - 1 && localP > 0.85f) {
                (1f - ((localP - 0.85f) / 0.15f)).coerceIn(0.01f, 1f)
            } else 1f
            val slideShift = (1f - enterLocal) * rect.width() * 0.16f - (1f - exitScale) * rect.width() * 0.10f
            val activeItem = seqVisuals[activeIdx]

            // Draw step dots above bottom label pill so user sees every item arriving one after another!
            if (count >= 2) {
                val dotY = rect.top + stageMin * 0.06f
                val dotR = max(4.5f, stageMin * 0.018f)
                val gap = dotR * 3.0f
                val startX = visualCx - ((count - 1) * gap) / 2f
                for (d in 0 until count) {
                    val isCur = d == activeIdx
                    fillPaint.color = if (isCur) primaryColor else withAlpha(if (effectiveIsDark) Color.WHITE else 0xFF0F172A.toInt(), 75)
                    if (isCur) {
                        canvas.drawRoundRect(RectF(startX + d * gap - dotR * 1.9f, dotY - dotR, startX + d * gap + dotR * 1.9f, dotY + dotR), dotR, dotR, fillPaint)
                    } else {
                        canvas.drawCircle(startX + d * gap, dotY, dotR * 0.82f, fillPaint)
                    }
                }
            }

            val itemLabel = drawSingleSequentialItem(
                canvas = canvas,
                item = activeItem,
                visualCx = visualCx + slideShift,
                visualCy = visualCy,
                stageMin = stageMin * 0.92f,
                enter = enterLocal * exitScale,
                localProgress = localP,
                globalTimeSec = globalTimeSec,
                beatLevel = beatLevel,
                effectiveIsDark = effectiveIsDark,
                seed = activeIdx * 1.15f
            )
            val counterTag = "${activeIdx + 1}/$count"
            return if (itemLabel.isNotBlank()) "$itemLabel  •  $counterTag" else counterTag
        }

        // Single Live Graph cue when Gemini didn't send shapes/brands but subtitle speaks about data/growth/profit
        val autoGraph = seqVisuals.firstOrNull { it is SequentialShowcaseItem.LiveGraph } as? SequentialShowcaseItem.LiveGraph
        if (autoGraph != null && !hasShapes && logo == null && showcase.brands.isEmpty() && interactiveMode.isNullOrBlank()) {
            return drawSingleSequentialItem(
                canvas = canvas,
                item = autoGraph,
                visualCx = visualCx,
                visualCy = visualCy,
                stageMin = stageMin,
                enter = enter,
                localProgress = slideProgress,
                globalTimeSec = globalTimeSec,
                beatLevel = beatLevel,
                effectiveIsDark = effectiveIsDark,
                seed = 0.6f
            )
        }

        return when {
            // 1. Live Interactive Search Typing / AI Chat Prompt / Auto-Filling Form / Authentic MFS Payment App!
            interactiveMode in listOf("search", "ai_chat", "form", "payment", "website") || isMfsAppShowcase -> {
                val resolvedMode = when {
                    isMfsAppShowcase -> "payment"
                    interactiveMode == "website" -> "search"
                    else -> interactiveMode!!
                }
                val queryText = InteractivePlatformMockup.deriveQueryText(
                    explicitQuery = customSpec?.uiQuery.orEmpty(),
                    title = slideTitle,
                    subtitle = slideSubtitle
                )
                val fields = InteractivePlatformMockup.deriveFormFields(
                    explicitFields = customSpec?.uiFields.orEmpty(),
                    title = slideTitle,
                    subtitle = slideSubtitle
                )
                InteractivePlatformMockup.drawInteractiveMockup(
                    canvas = canvas,
                    cx = visualCx,
                    cy = visualCy,
                    boxW = rect.width() * 0.94f,
                    boxH = rect.height() * 0.84f,
                    mode = resolvedMode,
                    brand = matchedPrimaryBrand,
                    queryText = queryText,
                    formFields = fields,
                    ctaText = verdictUi.buttonLabel.ifBlank { "দেখুন →" },
                    effectiveIsDark = effectiveIsDark,
                    slideProgress = slideProgress,
                    timeSec = globalTimeSec,
                    customFont = hindSiliguri
                )
                GeminiCodeBlueprint.cleanToken(
                    customSpec?.visualLabel.orEmpty()
                        .ifBlank { matchedPrimaryBrand?.displayName.orEmpty() }
                        .ifBlank {
                            when (resolvedMode) {
                                "form" -> "অ্যাপ্লিকেশন ফর্ম"
                                "payment" -> "পেমেন্ট"
                                "ai_chat" -> "AI প্রম্পট"
                                else -> "লাইভ সার্চ"
                            }
                        }
                )
            }

            // 1b. App / Social UI mockup frame (ONLY when tied to a real brand/app, with authentic vector inside!)
            uiMockupType in listOf("app", "social") && !skipGenericAppMockup -> {
                val label = GeminiCodeBlueprint.cleanToken(
                    customSpec?.visualLabel.orEmpty()
                        .ifBlank { if (isStaleCfPlaceholder) "" else logo?.name.orEmpty() }
                        .ifBlank { matchedPrimaryBrand?.displayName.orEmpty() }
                        .ifBlank { matchedProductForHero?.nameBn.orEmpty() }
                        .ifBlank { matchedExactForHero?.displayName.orEmpty() }
                        .ifBlank { uiMockupType.replaceFirstChar { it.uppercase() } }
                )
                val accent = (if (isStaleCfPlaceholder) null else parseSafeColor(logo?.primaryHex))
                    ?: matchedPrimaryBrand?.primaryColor
                    ?: matchedProductForHero?.primaryColorOrAccent()
                    ?: primaryColor
                val safeGlyph = GeminiCodeBlueprint.cleanToken(
                    (if (isStaleCfPlaceholder) "" else logo?.glyph.orEmpty())
                        .ifBlank { matchedPrimaryBrand?.shortGlyph.orEmpty() }
                ).ifBlank { "★" }
                drawRichWebsiteOrAppMockup(
                    canvas = canvas,
                    cx = visualCx,
                    cy = visualCy,
                    boxW = rect.width() * 0.90f,
                    boxH = rect.height() * 0.78f,
                    kind = uiMockupType,
                    brandGlyph = safeGlyph,
                    title = label,
                    ctaText = verdictUi.buttonLabel.ifBlank { "দেখুন →" },
                    accentColor = accent,
                    effectiveIsDark = effectiveIsDark,
                    timeSec = globalTimeSec,
                    brand = matchedPrimaryBrand,
                    exactIcon = matchedExactForHero,
                    matchedProduct = matchedProductForHero,
                    gadgetKey = matchedGadgetForHero,
                    semanticIcon = matchedSemanticForHero
                )
                label
            }

            // 2. Gemini custom procedural shapes (cartoon characters ALWAYS render full-size on background Layer 1.5!)
            hasShapes -> {
                val drawW = rect.width() * 0.92f
                val drawH = rect.height() * 0.78f
                val drawRect = RectF(visualCx - drawW / 2f, visualCy - drawH / 2f, visualCx + drawW / 2f, visualCy + drawH / 2f)
                drawBlueprintVisualStage(
                    canvas = canvas,
                    rect = drawRect,
                    spec = customSpec!!,
                    customSvgIcon = customSvgIcon,
                    emojiFallback = emojiFallback,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    slideProgress = slideProgress,
                    globalTimeSec = globalTimeSec,
                    beatLevel = beatLevel,
                    effectiveIsDark = effectiveIsDark,
                    minDim = minDim,
                    drawCaptionInside = false
                )
                GeminiCodeBlueprint.cleanToken(customSpec.visualLabel.ifBlank { logo?.name.orEmpty() }.ifBlank { customSpec.imageLabel })
            }

            // 3. Explicit Gemini custom logo spec — LIVE animated HUGE OPEN authentic emblem (skip stale CF placeholder!)
            logo != null && !(isStaleCfPlaceholder && (matchedExactForHero != null || matchedProductForHero != null || matchedGadgetForHero != null || matchedSemanticForHero != null)) -> {
                val cleanLogoName = GeminiCodeBlueprint.cleanToken(logo.name)
                val matched = PhpBrandCatalog.resolveBrands(cleanLogoName, "", maxCount = 1).firstOrNull()
                val badgeSize = stageMin * 0.96f
                val glowCol = matched?.primaryColor ?: parseSafeColor(logo.primaryHex) ?: primaryColor
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, badgeSize * 0.50f, glowCol, globalTimeSec, beatLevel, enter, seed = 0.3f)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = 0.3f, floatAmpPx = heroFloatAmp)
                if (matched != null) {
                    AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, 0f, 0f, badgeSize, matched, globalTimeSec, hindSiliguri)
                    canvas.restore()
                    matched.displayName
                } else {
                    val polOrVec = SmartIconMatcher.matchStrict(cleanLogoName)
                    if (polOrVec is MatchedIcon.Politics) {
                        PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                            canvas = canvas, icon = polOrVec, cx = 0f, cy = 0f, boxSize = stageMin * 0.92f,
                            t = globalTimeSec, beat = beatLevel, showBadgePill = false, phaseOffset = 0.3f,
                            badgeTypeface = hindSiliguri ?: Typeface.DEFAULT_BOLD
                        )
                        canvas.restore()
                        cleanLogoName.ifBlank { polOrVec.badgeText }
                    } else {
                        val customBrand = PhpBrandCatalog.getOrCreateCustomBrand(cleanLogoName.ifBlank { logo.glyph })
                        val finalBrand = customBrand.copy(
                            primaryColor = parseSafeColor(logo.primaryHex) ?: customBrand.primaryColor,
                            secondaryColor = parseSafeColor(logo.secondaryHex) ?: customBrand.secondaryColor
                        )
                        AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, 0f, 0f, badgeSize, finalBrand, globalTimeSec, hindSiliguri)
                        canvas.restore()
                        finalBrand.displayName
                    }
                }
            }

            // 4. Two or more auto-matched brands (BIG OPEN original marks, e.g. bKash vs Nagad)
            showcase.brands.size >= 2 -> {
                val b1 = showcase.brands[0]
                val b2 = showcase.brands[1]
                val bs = stageMin * 0.54f
                val dx = rect.width() * 0.25f
                drawLivingGlowAndSparkles(canvas, visualCx - dx, visualCy, bs * 0.52f, b1.primaryColor, globalTimeSec, beatLevel, enter, seed = 0.2f)
                drawLivingGlowAndSparkles(canvas, visualCx + dx, visualCy, bs * 0.52f, b2.primaryColor, globalTimeSec, beatLevel, enter, seed = 1.6f)
                drawOriginalBrandOrProduct(canvas, visualCx - dx, visualCy, bs, b1, "", (slideProgress / 0.28f).coerceIn(0f, 1f), 1f, showLabel = false, timeSec = globalTimeSec)
                drawOriginalBrandOrProduct(canvas, visualCx + dx, visualCy, bs, b2, "", ((slideProgress - 0.10f) / 0.28f).coerceIn(0f, 1f), 1f, showLabel = false, timeSec = globalTimeSec)
                if (showcase.isComparison) {
                    val vr = stageMin * 0.12f
                    fillPaint.color = 0xFFEF233C.toInt()
                    canvas.drawCircle(visualCx, visualCy, vr * enter * (1f + beatLevel * 0.08f), fillPaint)
                    badgeTextPaint.color = Color.WHITE
                    badgeTextPaint.textSize = vr * 0.85f
                    canvas.drawText("VS", visualCx, visualCy + badgeTextPaint.textSize * 0.34f, badgeTextPaint)
                } else {
                    drawGlowingConnectorArrow(canvas, visualCx - dx + bs * 0.46f, visualCy, visualCx + dx - bs * 0.46f, visualCy, (slideProgress / 0.36f).coerceIn(0f, 1f), primaryColor)
                }
                "${b1.displayName} ${if (showcase.isComparison) "vs" else "&"} ${b2.displayName}"
            }

            // 5. Single auto-matched brand / AI / Social / MFS / Taka Banknote / Flag (HUGE OPEN & LIVE!)
            showcase.brands.size == 1 -> {
                val b = showcase.brands[0]
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.48f, b.primaryColor, globalTimeSec, beatLevel, enter, seed = 0.5f)
                drawOriginalBrandOrProduct(
                    canvas = canvas, cx = visualCx, cy = visualCy,
                    size = stageMin * 0.96f, brand = b,
                    customSvgPath = customSvgIcon,
                    enterProgress = (slideProgress / 0.28f).coerceIn(0f, 1f),
                    traceProgress = ((slideProgress - 0.05f) / 0.40f).coerceIn(0f, 1f),
                    showLabel = false,
                    timeSec = globalTimeSec
                )
                b.displayName
            }

            // 5a. Exact original brand logo from ExactLogoResolver (subtitle-matched, LIVE animated!)
            matchedExactForHero != null -> {
                val exact = matchedExactForHero
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.46f, matchedPrimaryBrand?.primaryColor ?: primaryColor, globalTimeSec, beatLevel, enter, seed = 0.7f)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = 0.7f, floatAmpPx = heroFloatAmp)
                ExactLogoResolver.drawResolvedIcon(
                    canvas = canvas,
                    icon = exact,
                    cx = 0f,
                    cy = 0f,
                    size = stageMin * 0.88f,
                    tf = hindSiliguri ?: Typeface.DEFAULT_BOLD,
                    drawTileBg = true,
                    t = globalTimeSec
                )
                canvas.restore()
                exact.displayName
            }

            // 5a1. Bangladesh Election Commission & Political Symbols (ধানের শীষ, নৌকা, দাঁড়িপাল্লা, লাঙ্গল, হাতপাখা, শাপলা, ট্রাক, ছাতা, কাস্তে, মশাল, ব্যালট বক্স...)
            matchedSemanticForHero is MatchedIcon.Politics -> {
                val pol = matchedSemanticForHero
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.48f, pol.glowHex, globalTimeSec, beatLevel, enter, seed = 0.9f)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = 0.9f, floatAmpPx = heroFloatAmp)
                PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                    canvas = canvas,
                    icon = pol,
                    cx = 0f,
                    cy = 0f,
                    boxSize = stageMin * 0.92f,
                    t = globalTimeSec,
                    beat = beatLevel,
                    showBadgePill = false,
                    phaseOffset = 0.25f,
                    badgeTypeface = hindSiliguri ?: Typeface.DEFAULT_BOLD
                )
                canvas.restore()
                GeminiCodeBlueprint.cleanToken(customSpec?.visualLabel.orEmpty().ifBlank { pol.badgeText })
            }

            // 5a2. Colorful Bengali Grocery / Homemade Product illustration (subtitle-matched, LIVE animated!)
            matchedProductForHero != null -> {
                val prod = matchedProductForHero
                val half = stageMin * 0.43f
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, half * 1.05f, prod.primaryColorOrAccent(), globalTimeSec, beatLevel, enter, seed = 1.1f)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = 1.1f, floatAmpPx = heroFloatAmp)
                fillPaint.shader = null
                fillPaint.color = 0xFAFFFFFF.toInt()
                val pRect = RectF(-half, -half, half, half)
                canvas.drawRoundRect(pRect, stageMin * 0.14f, stageMin * 0.14f, fillPaint)
                borderPaint.shader = null
                borderPaint.color = prod.primaryColorOrAccent()
                borderPaint.strokeWidth = max(3f, stageMin * 0.018f)
                canvas.drawRoundRect(pRect, stageMin * 0.14f, stageMin * 0.14f, borderPaint)
                ProductItemIllustrations.drawProduct(
                    canvas = canvas,
                    item = prod,
                    cx = 0f,
                    cy = 0f,
                    size = stageMin * 0.78f,
                    tf = hindSiliguri ?: Typeface.DEFAULT_BOLD,
                    t = globalTimeSec
                )
                canvas.restore()
                prod.nameBn
            }

            // 5b. Auto-matched HUGE OPEN gadget / device / computer / mobile / laptop / product / shop / bank (LIVE animated!)
            matchedGadgetForHero != null -> {
                val gKey = matchedGadgetForHero
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.48f, primaryColor, globalTimeSec, beatLevel, enter, seed = 1.4f)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = 1.4f, floatAmpPx = heroFloatAmp)
                AuthenticVectorAssets.drawOriginalGadgetOrObject(canvas, 0f, 0f, stageMin * 0.98f, gKey, primaryColor, globalTimeSec)
                canvas.restore()
                GeminiCodeBlueprint.cleanToken(customSpec?.visualLabel.orEmpty().ifBlank { customSpec?.imageLabel.orEmpty() }.ifBlank { gKey.replaceFirstChar { it.uppercase() } })
            }

            // 6. Auto-detected UI mockup (live search / payment checkout / app button)
            verdictUi.mockupType in listOf("search", "checkout", "toggle", "button") -> {
                val uiKind = when (verdictUi.mockupType) {
                    "checkout" -> "payment"
                    "search" -> "search"
                    else -> "app"
                }
                if (uiKind == "search" || uiKind == "payment") {
                    InteractivePlatformMockup.drawInteractiveMockup(
                        canvas = canvas, cx = visualCx, cy = visualCy,
                        boxW = rect.width() * 0.94f, boxH = rect.height() * 0.80f,
                        mode = uiKind,
                        brand = matchedPrimaryBrand,
                        queryText = InteractivePlatformMockup.deriveQueryText(customSpec?.uiQuery.orEmpty(), slideTitle, slideSubtitle),
                        formFields = InteractivePlatformMockup.deriveFormFields(customSpec?.uiFields.orEmpty(), slideTitle, slideSubtitle),
                        ctaText = verdictUi.buttonLabel.ifBlank { "ক্লিক করুন →" },
                        effectiveIsDark = effectiveIsDark,
                        slideProgress = slideProgress,
                        timeSec = globalTimeSec,
                        customFont = hindSiliguri
                    )
                } else {
                    drawRichWebsiteOrAppMockup(
                        canvas = canvas, cx = visualCx, cy = visualCy,
                        boxW = rect.width() * 0.90f, boxH = rect.height() * 0.78f,
                        kind = "app",
                        brandGlyph = effectiveEmoji.ifBlank { "★" },
                        title = verdictUi.buttonLabel.ifBlank { matchedProductForHero?.nameBn.orEmpty() }.ifBlank { "App Interface" },
                        ctaText = verdictUi.buttonLabel.ifBlank { "ক্লিক করুন →" },
                        accentColor = matchedPrimaryBrand?.primaryColor ?: primaryColor,
                        effectiveIsDark = effectiveIsDark,
                        timeSec = globalTimeSec,
                        brand = matchedPrimaryBrand,
                        exactIcon = matchedExactForHero,
                        matchedProduct = matchedProductForHero,
                        gadgetKey = matchedGadgetForHero,
                        semanticIcon = matchedSemanticForHero
                    )
                }
                GeminiCodeBlueprint.cleanToken(customSpec?.visualLabel.orEmpty().ifBlank { verdictUi.buttonLabel })
            }

            // 7. Custom SVG Icon from Gemini (HUGE OPEN & LIVE animated draw-on trace!)
            customSvgIcon.isNotBlank() -> {
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.46f, primaryColor, globalTimeSec, beatLevel, enter, seed = 1.9f)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = 1.9f, floatAmpPx = heroFloatAmp)
                drawLogoDrawOnTrace(canvas, customSvgIcon, stageMin * 0.84f, primaryColor, ((slideProgress - 0.04f) / 0.38f).coerceIn(0f, 1f))
                canvas.restore()
                customSpec?.visualLabel.orEmpty().ifBlank { customSpec?.imageLabel.orEmpty() }
            }

            // 7a. Explicit Emoji Icon chosen by Gemini/Google AI Studio (BIG & LIVE animated right beside text slide box!)
            hasExplicitGeminiEmoji -> {
                drawLiveAnimatedEmojiShowcase(
                    canvas = canvas,
                    emoji = effectiveEmoji,
                    cx = visualCx,
                    cy = visualCy,
                    stageMin = stageMin * 1.04f,
                    accentColor = primaryColor,
                    enter = enter,
                    timeSec = globalTimeSec,
                    beatLevel = beatLevel,
                    effectiveIsDark = effectiveIsDark,
                    seed = 2.1f
                )
                GeminiCodeBlueprint.cleanToken(
                    customSpec?.visualLabel.orEmpty()
                        .ifBlank { customSpec?.imageLabel.orEmpty() }
                        .ifBlank { showcase.contextIcons.firstOrNull()?.label.orEmpty() }
                )
            }

            // 7b. 473+ colorful handcrafted vector icons from SmartIconMatcher (subtitle-matched, LIVE animated!)
            matchedSemanticForHero != null -> {
                val matchedSemantic = matchedSemanticForHero
                drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.46f, matchedSemantic.glowHex, globalTimeSec, beatLevel, enter, seed = 2.2f)
                canvas.save()
                applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = 2.2f, floatAmpPx = heroFloatAmp)
                PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                    canvas = canvas,
                    icon = matchedSemantic,
                    cx = 0f,
                    cy = 0f,
                    boxSize = stageMin * 0.90f,
                    t = globalTimeSec,
                    beat = beatLevel,
                    showBadgePill = false,
                    phaseOffset = 0.2f,
                    badgeTypeface = hindSiliguri ?: Typeface.DEFAULT_BOLD
                )
                canvas.restore()
                GeminiCodeBlueprint.cleanToken(customSpec?.visualLabel.orEmpty().ifBlank { matchedSemantic.badgeText })
            }

            // 8. Matched context icon emoji (HUGE OPEN & LIVE animated!)
            showcase.contextIcons.isNotEmpty() -> {
                val icon = showcase.contextIcons.first()
                drawLiveAnimatedEmojiShowcase(
                    canvas = canvas,
                    emoji = icon.emoji,
                    cx = visualCx,
                    cy = visualCy,
                    stageMin = stageMin * 1.02f,
                    accentColor = icon.accentColor,
                    enter = enter,
                    timeSec = globalTimeSec,
                    beatLevel = beatLevel,
                    effectiveIsDark = effectiveIsDark,
                    seed = 2.5f
                )
                customSpec?.visualLabel.orEmpty().ifBlank { icon.label }
            }

            // 9. Fallback Emoji (including sparkle/lightbulb or inline extracted emoji — BIG & LIVE animated!)
            effectiveEmoji.isNotBlank() -> {
                drawLiveAnimatedEmojiShowcase(
                    canvas = canvas,
                    emoji = effectiveEmoji,
                    cx = visualCx,
                    cy = visualCy,
                    stageMin = stageMin * 1.02f,
                    accentColor = primaryColor,
                    enter = enter,
                    timeSec = globalTimeSec,
                    beatLevel = beatLevel,
                    effectiveIsDark = effectiveIsDark,
                    seed = 2.8f
                )
                customSpec?.visualLabel.orEmpty().ifBlank { customSpec?.imageLabel.orEmpty() }
            }

            else -> {
                val fallbackName = customSpec?.visualLabel.orEmpty().ifBlank { customSpec?.imageLabel.orEmpty() }
                if (fallbackName.isNotBlank()) {
                    val b = PhpBrandCatalog.getOrCreateCustomBrand(fallbackName)
                    drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.44f, b.primaryColor, globalTimeSec, beatLevel, enter, seed = 3.0f)
                    drawOriginalBrandOrProduct(
                        canvas = canvas, cx = visualCx, cy = visualCy,
                        size = stageMin * 0.86f, brand = b,
                        customSvgPath = "", enterProgress = enter, traceProgress = 1f, showLabel = false,
                        timeSec = globalTimeSec
                    )
                    b.displayName
                } else {
                    drawLivingGlowAndSparkles(canvas, visualCx, visualCy, stageMin * 0.36f, primaryColor, globalTimeSec, beatLevel, enter, seed = 3.2f)
                    canvas.save()
                    applyLivingVisualMotion(canvas, visualCx, visualCy, enter, globalTimeSec, beatLevel, seed = 3.2f)
                    badgeTextPaint.color = primaryColor
                    badgeTextPaint.textSize = stageMin * 0.66f
                    val fm = badgeTextPaint.fontMetrics
                    canvas.drawText("✦", 0f, -(fm.ascent + fm.descent) / 2f, badgeTextPaint)
                    canvas.restore()
                    ""
                }
            }
        }
    }

    /**
     * Draws a polished Website Browser or Mobile App Interface mockup frame (for app/website scenes).
     */
    private fun drawRichWebsiteOrAppMockup(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        boxW: Float,
        boxH: Float,
        kind: String,
        brandGlyph: String,
        title: String,
        ctaText: String,
        accentColor: Int,
        effectiveIsDark: Boolean,
        timeSec: Float,
        brand: BrandSpec? = null,
        exactIcon: ResolvedIcon? = null,
        matchedProduct: ProductCatalog.ProductItem? = null,
        gadgetKey: String? = null,
        semanticIcon: MatchedIcon? = null
    ) {
        val isPhone = kind == "app" || kind == "payment"
        val w = if (isPhone) min(boxW * 0.70f, boxH * 0.66f) else boxW
        val h = if (isPhone) boxH else min(boxH * 0.90f, boxW * 0.72f)
        val r = RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
        val cr = min(w, h) * (if (isPhone) 0.14f else 0.08f)

        // Device/window frame shadow
        glowPaint.color = 0x77000000
        canvas.drawRoundRect(RectF(r.left - 3f, r.top + 8f, r.right + 3f, r.bottom + 14f), cr, cr, glowPaint)

        // Frame body
        fillPaint.color = if (effectiveIsDark) 0xFF0F172A.toInt() else 0xFFFFFFFF.toInt()
        canvas.drawRoundRect(r, cr, cr, fillPaint)
        borderPaint.color = accentColor
        borderPaint.strokeWidth = max(2.6f, min(w, h) * 0.022f)
        canvas.drawRoundRect(r, cr, cr, borderPaint)

        // Top chrome (traffic dots for website, notch for app)
        val headerH = h * 0.15f
        fillPaint.color = withAlpha(accentColor, if (effectiveIsDark) 56 else 32)
        canvas.drawRoundRect(RectF(r.left + 4f, r.top + 4f, r.right - 4f, r.top + headerH), cr * 0.7f, cr * 0.7f, fillPaint)
        if (isPhone) {
            fillPaint.color = withAlpha(if (effectiveIsDark) Color.WHITE else Color.BLACK, 100)
            canvas.drawRoundRect(RectF(cx - w * 0.18f, r.top + headerH * 0.34f, cx + w * 0.18f, r.top + headerH * 0.56f), 8f, 8f, fillPaint)
        } else {
            val dr = headerH * 0.18f
            val dotCols = intArrayOf(0xFFEF4444.toInt(), 0xFFF59E0B.toInt(), 0xFF10B981.toInt())
            dotCols.forEachIndexed { idx, col ->
                fillPaint.color = col
                canvas.drawCircle(r.left + headerH * (0.55f + idx * 0.42f), r.top + headerH * 0.5f, dr, fillPaint)
            }
            // URL bar
            fillPaint.color = withAlpha(if (effectiveIsDark) Color.WHITE else 0xFF0F172A.toInt(), 28)
            canvas.drawRoundRect(
                RectF(r.left + headerH * 1.9f, r.top + headerH * 0.25f, r.right - headerH * 0.35f, r.top + headerH * 0.75f),
                headerH * 0.25f, headerH * 0.25f, fillPaint
            )
        }

        // Authentic visual centerpiece inside the device/window frame
        val resolvedBrand = brand ?: if (title.isNotBlank()) PhpBrandCatalog.resolveBrands(title, "", maxCount = 1).firstOrNull() else null
        val resolvedExact = exactIcon ?: if (title.isNotBlank()) ExactLogoResolver.matchStrictBrandOnly(title, "") else null
        val resolvedProduct = matchedProduct ?: if (title.isNotBlank()) ProductCatalog.matchProductsForCard(title, maxResults = 1).firstOrNull() else null
        val resolvedGadget = gadgetKey ?: if (title.isNotBlank()) AuthenticVectorAssets.resolveGadgetKey(title) else null
        val resolvedSemantic = semanticIcon ?: if (title.isNotBlank()) SmartIconMatcher.matchStrict(title) else null

        val iconSize = min(w * 0.64f, h * 0.38f)
        val iconCy = r.top + headerH + (h - headerH) * 0.33f
        val tf = hindSiliguri ?: Typeface.DEFAULT_BOLD
        when {
            resolvedBrand != null -> {
                AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, cx, iconCy, iconSize, resolvedBrand, timeSec, tf)
            }
            resolvedExact != null -> {
                ExactLogoResolver.drawResolvedIcon(canvas, resolvedExact, cx, iconCy, iconSize * 0.96f, tf, drawTileBg = true, t = timeSec)
            }
            resolvedProduct != null -> {
                val pHalf = iconSize * 0.50f
                fillPaint.color = 0xFAFFFFFF.toInt()
                canvas.drawRoundRect(RectF(cx - pHalf, iconCy - pHalf, cx + pHalf, iconCy + pHalf), pHalf * 0.24f, pHalf * 0.24f, fillPaint)
                ProductItemIllustrations.drawProduct(canvas, resolvedProduct, cx, iconCy, iconSize * 0.88f, tf, timeSec)
            }
            resolvedGadget != null -> {
                AuthenticVectorAssets.drawOriginalGadgetOrObject(canvas, cx, iconCy, iconSize * 1.04f, resolvedGadget, accentColor, timeSec)
            }
            resolvedSemantic != null -> {
                PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                    canvas = canvas,
                    icon = resolvedSemantic,
                    cx = cx,
                    cy = iconCy,
                    boxSize = iconSize * 0.98f,
                    t = timeSec,
                    beat = 0f,
                    showBadgePill = false,
                    phaseOffset = 0.2f,
                    badgeTypeface = tf
                )
            }
            else -> {
                val iconR = iconSize * 0.42f
                fillPaint.color = accentColor
                canvas.drawCircle(cx, iconCy, iconR, fillPaint)
                badgeTextPaint.color = Color.WHITE
                badgeTextPaint.textSize = iconR * 0.84f
                val safeGlyphText = GeminiCodeBlueprint.extractFirstEmoji(brandGlyph).ifBlank { brandGlyph.take(3) }
                canvas.drawText(safeGlyphText, cx, iconCy + badgeTextPaint.textSize * 0.34f, badgeTextPaint)
            }
        }

        // Crisp title label instead of plain gray bars when title exists
        val cleanTitle = title.trim().take(18)
        val ly = iconCy + iconSize * 0.56f + h * 0.03f
        if (cleanTitle.isNotBlank()) {
            badgeTextPaint.color = if (effectiveIsDark) 0xFFF8FAFC.toInt() else 0xFF0F172A.toInt()
            badgeTextPaint.textSize = (w * 0.115f).coerceAtMost(h * 0.068f)
            val fitted = fitSingleLine(badgeTextPaint, cleanTitle, w * 0.84f)
            canvas.drawText(fitted, cx, ly + badgeTextPaint.textSize * 0.35f, badgeTextPaint)
        } else {
            val lineW = w * 0.68f
            fillPaint.color = withAlpha(if (effectiveIsDark) Color.WHITE else 0xFF334155.toInt(), 85)
            canvas.drawRoundRect(RectF(cx - lineW / 2f, ly, cx + lineW / 2f, ly + h * 0.05f), 6f, 6f, fillPaint)
        }

        // Glowing CTA button inside frame
        val btnW = w * 0.78f
        val btnH = h * 0.145f
        val btnTop = r.bottom - h * 0.065f - btnH
        val btnRect = RectF(cx - btnW / 2f, btnTop, cx + btnW / 2f, btnTop + btnH)
        val pulse = 0.94f + 0.06f * sin(timeSec * 4.5f)
        fillPaint.color = accentColor
        canvas.drawRoundRect(btnRect, btnH / 2f, btnH / 2f, fillPaint)
        badgeTextPaint.color = if (isColorDark(accentColor)) Color.WHITE else 0xFF0A0A0A.toInt()
        badgeTextPaint.textSize = (btnH * 0.44f * pulse).coerceAtMost(w * 0.11f)
        canvas.drawText(fitSingleLine(badgeTextPaint, ctaText.take(16), btnW * 0.88f), cx, btnRect.centerY() + badgeTextPaint.textSize * 0.34f, badgeTextPaint)
    }

    private fun fitSingleLine(paint: Paint, value: String, maxWidth: Float): String {
        if (value.isBlank() || paint.measureText(value) <= maxWidth) return value
        var end = value.length
        while (end > 1 && paint.measureText(value.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return value.substring(0, end).trimEnd() + "…"
    }

    /**
     * Single-line BIG bold auto-sized title with typewriter reveal & blinking caret.
     */
    private fun drawSingleLineTypedAutoFitText(
        canvas: Canvas,
        text: String,
        left: Float,
        centerY: Float,
        maxWidth: Float,
        maxTextSize: Float,
        minTextSize: Float,
        color: Int,
        accentColor: Int,
        revealProgress: Float,
        globalTimeSec: Float
    ) {
        if (text.isBlank()) return
        badgeTextPaint.textAlign = Paint.Align.LEFT
        badgeTextPaint.typeface = Typeface.create(hindSiliguri ?: Typeface.DEFAULT_BOLD, Typeface.BOLD)
        badgeTextPaint.color = color

        // Auto-fit strictly to 1 line inside maxWidth!
        var chosenSize = maxTextSize
        badgeTextPaint.textSize = chosenSize
        val fullMeasured = badgeTextPaint.measureText(text)
        if (fullMeasured > maxWidth && fullMeasured > 1f) {
            chosenSize = (chosenSize * (maxWidth / fullMeasured) * 0.97f).coerceAtLeast(minTextSize)
            badgeTextPaint.textSize = chosenSize
        }

        val p = revealProgress.coerceIn(0f, 1f)
        val display = if (p >= 0.98f) text else {
            val count = (text.length * p).toInt().coerceIn(1, text.length)
            text.substring(0, count)
        }

        // Strict clip safety so even extremely long titles never bleed outside the card box
        val halfH = chosenSize * 1.15f
        canvas.save()
        canvas.clipRect(left - 2f, centerY - halfH, left + maxWidth + 4f, centerY + halfH)

        // Subtle crisp text shadow for instant legibility
        badgeTextPaint.setShadowLayer(6f, 0f, 3f, withAlpha(0xFF000000.toInt(), 95))
        val fm = badgeTextPaint.fontMetrics
        val baseline = centerY - (fm.ascent + fm.descent) / 2f
        canvas.drawText(display, left, baseline, badgeTextPaint)
        badgeTextPaint.clearShadowLayer()

        // Blinking typing cursor bar while typing
        if (p < 0.98f && sin(globalTimeSec * 16f) > -0.2f) {
            val caretX = (left + badgeTextPaint.measureText(display) + 4f).coerceAtMost(left + maxWidth - 4f)
            fillPaint.color = accentColor
            canvas.drawRoundRect(
                RectF(caretX, centerY - chosenSize * 0.48f, caretX + max(4f, chosenSize * 0.08f), centerY + chosenSize * 0.48f),
                3f, 3f, fillPaint
            )
        }
        canvas.restore()
        badgeTextPaint.textAlign = Paint.Align.CENTER
    }

    /**
     * Auto-sizes multi-line subtitle text as BIG as comfortably fits strictly inside [maxWidth] x [maxHeight]
     * with smooth typing reveal + subtle cursor bar.
     */
    private fun drawFittedBoxText(
        canvas: Canvas,
        text: String,
        left: Float,
        top: Float,
        maxWidth: Float,
        maxHeight: Float,
        maxTextSize: Float,
        minTextSize: Float,
        color: Int,
        alignment: Layout.Alignment,
        bold: Boolean,
        revealProgress: Float,
        accentColor: Int,
        globalTimeSec: Float
    ) {
        if (text.isBlank()) return
        val safeW = max(64, maxWidth.toInt())
        textPaint.color = color
        textPaint.typeface = if (bold) {
            Typeface.create(hindSiliguri ?: Typeface.DEFAULT_BOLD, Typeface.BOLD)
        } else {
            hindSiliguri ?: Typeface.DEFAULT
        }

        // Binary-search largest text size that fits cleanly inside maxHeight
        var lo = minTextSize
        var hi = max(minTextSize, maxTextSize)
        var bestSize = minTextSize
        var bestLayout = buildStaticLayout(text, safeW, bestSize, alignment)
        repeat(10) {
            val mid = (lo + hi) / 2f
            val lay = buildStaticLayout(text, safeW, mid, alignment)
            if (lay.height <= maxHeight * 0.96f) {
                bestSize = mid
                bestLayout = lay
                lo = mid
            } else {
                hi = mid
            }
        }

        val p = revealProgress.coerceIn(0f, 1f)
        val display = if (p >= 0.98f) text else {
            val count = (text.length * p).toInt().coerceIn(1, text.length)
            text.substring(0, count)
        }
        val drawLayout = if (display == text) bestLayout else buildStaticLayout(display, safeW, bestSize, alignment)

        // Vertically center the auto-sized block inside the card space for balanced premium typography
        val offsetY = ((maxHeight - bestLayout.height) * 0.36f).coerceAtLeast(0f)
        canvas.save()
        canvas.translate(left, top + offsetY)
        textPaint.setShadowLayer(4f, 0f, 2f, withAlpha(0xFF000000.toInt(), 70))
        drawLayout.draw(canvas)
        textPaint.clearShadowLayer()
        canvas.restore()

        // Tiny glowing underline typing progress indicator
        if (p < 0.98f) {
            val barY = top + offsetY + drawLayout.height + 6f
            if (barY < top + maxHeight) {
                fillPaint.color = withAlpha(accentColor, 180)
                val pulse = 0.5f + 0.5f * sin(globalTimeSec * 12f)
                canvas.drawRoundRect(RectF(left, barY, left + maxWidth * p * (0.85f + 0.15f * pulse), barY + 4f), 2f, 2f, fillPaint)
            }
        }
    }

    private fun drawAmbientBokehParticles(
        canvas: Canvas,
        w: Float,
        h: Float,
        timeSec: Float,
        primaryColor: Int,
        effectiveIsDark: Boolean
    ) {
        val count = 12
        for (i in 0 until count) {
            val seed = (i * 73.1f)
            val px = ((sin(seed) * 0.5f + 0.5f) * w + sin(timeSec * (0.25f + (i % 4) * 0.08f) + seed) * w * 0.04f)
            val py = ((cos(seed * 1.3f) * 0.5f + 0.5f) * h + cos(timeSec * (0.22f + (i % 3) * 0.07f) + seed) * h * 0.05f)
            val rad = min(w, h) * (0.012f + (i % 4) * 0.009f)
            val col = when (i % 3) {
                0 -> primaryColor
                1 -> 0xFF38BDF8.toInt()
                else -> 0xFFA855F7.toInt()
            }
            fillPaint.color = withAlpha(col, if (effectiveIsDark) 26 else 18)
            canvas.drawCircle(px, py, rad, fillPaint)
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
        val mid = if (theme == PhpStudioTheme.LIGHT_CLEAN) Color.rgb(240, 244, 252) else backdrop.midColor
        val bot = if (theme == PhpStudioTheme.LIGHT_CLEAN) theme.bgBottom else backdrop.bottomColor
        bgPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(top, mid, bot),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, bgPaint)
        bgPaint.shader = null

        val g1x = w * (0.20f + 0.09f * sin(timeSec * 0.45f))
        val g1y = h * (0.24f + 0.06f * cos(timeSec * 0.35f))
        val g1r = max(w, h) * (0.50f + beatLevel * 0.05f)
        glowPaint.shader = RadialGradient(g1x, g1y, g1r, backdrop.glowPrimary, Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawCircle(g1x, g1y, g1r, glowPaint)

        val g2x = w * (0.82f + 0.08f * cos(timeSec * 0.38f))
        val g2y = h * (0.76f + 0.06f * sin(timeSec * 0.42f))
        val g2r = max(w, h) * 0.46f
        glowPaint.shader = RadialGradient(g2x, g2y, g2r, backdrop.glowSecondary, Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawCircle(g2x, g2y, g2r, glowPaint)
        glowPaint.shader = null

        linePaint.color = backdrop.gridColor
        linePaint.strokeWidth = 1.2f
        val step = min(w, h) * 0.085f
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

        val vigColor = if (backdrop.isDark && theme != PhpStudioTheme.LIGHT_CLEAN) 0x88000000.toInt() else 0x1A0F172A
        glowPaint.shader = RadialGradient(
            w / 2f, h / 2f, max(w, h) * 0.74f,
            intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, vigColor),
            floatArrayOf(0f, 0.56f, 1f),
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
        drawPremiumAnimatedCard(
            canvas = canvas,
            rect = rect,
            radius = minDim * 0.046f,
            theme = theme,
            customColors = customColors,
            effectiveIsDark = effectiveIsDark,
            motionColors = intArrayOf(primaryColor, borderColor, 0xFF38BDF8.toInt(), primaryColor),
            timeSec = 0f,
            phaseOffset = 0f,
            beatLevel = beatLevel,
            minDim = minDim
        )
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
        val radius = size * 0.25f

        // Layered soft drop shadow + color halo
        fillPaint.color = withAlpha(0xFF000000.toInt(), 90)
        canvas.drawRoundRect(RectF(-half + 2f, -half + 10f, half + 2f, half + 14f), radius, radius, fillPaint)
        fillPaint.color = withAlpha(primaryColor, 72)
        canvas.drawRoundRect(RectF(-half - 8f, -half - 8f, half + 8f, half + 8f), radius + 6f, radius + 6f, fillPaint)

        // Rich gradient icon square
        bgPaint.shader = LinearGradient(-half, -half, half, half, primaryColor, secondaryColor, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, radius, radius, bgPaint)
        bgPaint.shader = null

        // Glossy top rim
        fillPaint.shader = LinearGradient(
            0f, -half, 0f, 0f,
            withAlpha(Color.WHITE, 76), Color.TRANSPARENT, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(-half + 4f, -half + 4f, half - 4f, -half * 0.1f), radius * 0.8f, radius * 0.8f, fillPaint)
        fillPaint.shader = null

        borderPaint.color = withAlpha(Color.WHITE, 165)
        borderPaint.strokeWidth = max(2f, size * 0.032f)
        canvas.drawRoundRect(rect, radius, radius, borderPaint)

        if (customSvgPath.isNotBlank()) {
            drawLogoDrawOnTrace(canvas, customSvgPath, size * 0.62f, textColor, drawTraceProgress)
        } else {
            badgeTextPaint.color = textColor
            badgeTextPaint.textSize = when {
                glyph.length <= 2 -> size * 0.44f
                glyph.length <= 4 -> size * 0.29f
                else -> size * 0.21f
            }
            val fm = badgeTextPaint.fontMetrics
            canvas.drawText(glyph, 0f, -(fm.ascent + fm.descent) / 2f, badgeTextPaint)
        }

        if (label.isNotBlank()) {
            badgeTextPaint.color = withAlpha(Color.WHITE, 238)
            badgeTextPaint.textSize = size * 0.16f
            canvas.drawText(label.take(18), 0f, half + size * 0.22f, badgeTextPaint)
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
        traceProgress: Float = 1f,
        showLabel: Boolean = true,
        timeSec: Float = 0f
    ) {
        val spring = easeOutBack(enterProgress)
        if (spring <= 0.02f) return
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(spring, spring)
        AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, 0f, 0f, size, brand, timeSec, hindSiliguri)
        if (showLabel && brand.displayName.isNotBlank()) {
            badgeTextPaint.color = Color.WHITE
            badgeTextPaint.textSize = size * 0.16f
            canvas.drawText(GeminiCodeBlueprint.cleanToken(brand.displayName).take(18), 0f, size * 0.58f, badgeTextPaint)
        }
        canvas.restore()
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
        drawHeroVisualShowcase(
            canvas = canvas,
            rect = rect,
            visualCx = rect.centerX(),
            visualCy = rect.centerY(),
            slideTitle = showcase.brands.firstOrNull()?.displayName.orEmpty(),
            slideSubtitle = "",
            customSpec = null,
            showcase = showcase,
            verdictUi = VerdictUiResult(VerdictKind.NONE, "", primaryColor, false, "", ""),
            customSvgIcon = customSvgIcon,
            emojiFallback = emojiFallback,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            effectiveIsDark = effectiveIsDark,
            slideProgress = slideProgress,
            globalTimeSec = globalTimeSec,
            beatLevel = beatLevel,
            minDim = minDim
        )
    }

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
        drawPremiumAnimatedCard(
            canvas = canvas,
            rect = card,
            radius = minDim * 0.048f,
            theme = theme,
            customColors = null,
            effectiveIsDark = theme.isDark,
            motionColors = intArrayOf(theme.primary, 0xFF38BDF8.toInt(), 0xFFA855F7.toInt(), theme.primary),
            timeSec = timeSec,
            phaseOffset = 0f,
            beatLevel = 0.25f,
            minDim = minDim
        )

        val textLeft = card.left + card.width() * 0.09f
        val textW = card.width() * 0.82f
        val titleCol = if (theme.isDark) theme.textPrimary else 0xFF0F172A.toInt()
        val subCol = if (theme.isDark) theme.textSecondary else 0xFF475569.toInt()

        var y = card.top + card.height() * 0.18f
        val pulse = 0.86f + 0.14f * sin(timeSec * 2.4f)
        borderPaint.color = withAlpha(theme.primary, (130 * pulse).toInt())
        borderPaint.strokeWidth = max(2.2f, minDim * 0.005f)
        canvas.drawCircle(card.centerX(), y, minDim * 0.052f * pulse, borderPaint)
        y += minDim * 0.11f

        val h1 = drawFittedTypedText(
            canvas = canvas,
            text = "কোনো ডেমো দৃশ্য বা আইকন নেই",
            left = textLeft,
            top = y,
            maxWidth = textW,
            maxHeight = card.height() * 0.16f,
            baseTextSize = minDim * 0.062f,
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
        minDim: Float,
        drawCaptionInside: Boolean = true
    ) {
        val stageMin = min(rect.width(), rect.height())
        // OPEN frameless stage — no box or border behind Gemini shapes/cartoons/logos!

        val enter = easeOutBack((slideProgress / 0.30f).coerceIn(0f, 1f))
        val hasShapes = spec.drawOps.isNotEmpty()
        val hasCartoon = spec.cartoon?.needed == true
        val hasLogo = spec.logo != null && !spec.logo.isEmpty

        if (hasShapes) {
            val drawPad = stageMin * 0.06f
            val box = RectF(rect.left + drawPad, rect.top + drawPad, rect.right - drawPad, rect.bottom - drawPad)
            drawLivingGlowAndSparkles(canvas, box.centerX(), box.centerY(), stageMin * 0.48f, primaryColor, globalTimeSec, beatLevel, enter, seed = 0.9f)
            canvas.save()
            val floatY = sin(globalTimeSec * 2.3f) * 5f
            val breathe = 1f + 0.022f * sin(globalTimeSec * 2.9f) + beatLevel.coerceIn(0f, 1f) * 0.028f
            canvas.translate(box.centerX(), box.centerY() + floatY)
            canvas.scale(breathe, breathe)
            canvas.translate(-box.centerX(), -box.centerY())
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
                            fillPaint.color = c; canvas.drawCircle(cx, cy, rad, fillPaint)
                        } else {
                            borderPaint.color = c
                            borderPaint.strokeWidth = op.strokeWidth * (minDim / 720f).coerceAtLeast(0.75f)
                            canvas.drawCircle(cx, cy, rad, borderPaint)
                        }
                    }
                    is BlueprintDrawOp.Rect -> {
                        val c = parseSafeColor(op.colorHex) ?: primaryColor
                        val rf = RectF(
                            box.left + op.x * box.width(),
                            box.top + op.y * box.height(),
                            box.left + (op.x + op.w) * box.width(),
                            box.top + (op.y + op.h) * box.height()
                        )
                        val rr = op.radius * min(box.width(), box.height())
                        if (op.fill) {
                            fillPaint.color = c; canvas.drawRoundRect(rf, rr, rr, fillPaint)
                        } else {
                            borderPaint.color = c
                            borderPaint.strokeWidth = op.strokeWidth * (minDim / 720f).coerceAtLeast(0.75f)
                            canvas.drawRoundRect(rf, rr, rr, borderPaint)
                        }
                    }
                    is BlueprintDrawOp.Line -> {
                        linePaint.color = parseSafeColor(op.colorHex) ?: primaryColor
                        linePaint.strokeWidth = op.strokeWidth * (minDim / 720f).coerceAtLeast(0.75f)
                        val x1 = box.left + op.x1 * box.width()
                        val y1 = box.top + op.y1 * box.height()
                        canvas.drawLine(
                            x1, y1,
                            x1 + (box.left + op.x2 * box.width() - x1) * opP,
                            y1 + (box.top + op.y2 * box.height() - y1) * opP,
                            linePaint
                        )
                    }
                    is BlueprintDrawOp.TextOp -> {
                        badgeTextPaint.color = parseSafeColor(op.colorHex) ?: Color.WHITE
                        badgeTextPaint.textSize = op.size * min(box.width(), box.height())
                        val tx = box.left + op.x * box.width()
                        val ty = box.top + op.y * box.height() + badgeTextPaint.textSize * 0.34f
                        canvas.drawText(op.text, tx, ty, badgeTextPaint)
                    }
                    is BlueprintDrawOp.SvgPath -> {
                        canvas.save()
                        canvas.translate(box.centerX(), box.centerY())
                        drawLogoDrawOnTrace(canvas, op.d, min(box.width(), box.height()) * 0.66f, parseSafeColor(op.colorHex) ?: primaryColor, opP)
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

        if (hasLogo) {
            val logo = spec.logo!!
            val lp = parseSafeColor(logo.primaryHex) ?: primaryColor
            val logoSize = if (hasShapes) stageMin * 0.34f else stageMin * 0.84f
            val lcx = if (hasShapes) rect.left + logoSize * 0.65f else rect.centerX()
            val lcy = if (hasShapes) rect.top + logoSize * 0.65f else rect.centerY()
            drawLivingGlowAndSparkles(canvas, lcx, lcy, logoSize * 0.56f, lp, globalTimeSec, beatLevel, enter, seed = 1.2f)
            if (logo.svgPath.isNotBlank()) {
                canvas.save()
                applyLivingVisualMotion(canvas, lcx, lcy, enter, globalTimeSec, beatLevel, seed = 1.2f)
                drawLogoDrawOnTrace(canvas, logo.svgPath, logoSize * 1.15f, lp, ((slideProgress - 0.05f) / 0.45f).coerceIn(0f, 1f))
                canvas.restore()
            } else {
                val brand = PhpBrandCatalog.resolveBrands("${logo.name} ${logo.glyph}", "", maxCount = 1).firstOrNull()
                    ?: PhpBrandCatalog.getOrCreateCustomBrand(logo.name.ifBlank { logo.glyph })
                canvas.save()
                applyLivingVisualMotion(canvas, lcx, lcy, enter, globalTimeSec, beatLevel, seed = 1.2f)
                AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, 0f, 0f, logoSize * 1.15f, brand, globalTimeSec, hindSiliguri)
                canvas.restore()
            }
        } else if (!hasShapes && customSvgIcon.isNotBlank()) {
            drawLivingGlowAndSparkles(canvas, rect.centerX(), rect.centerY(), stageMin * 0.44f, primaryColor, globalTimeSec, beatLevel, enter, seed = 1.7f)
            canvas.save()
            applyLivingVisualMotion(canvas, rect.centerX(), rect.centerY(), enter, globalTimeSec, beatLevel, seed = 1.7f)
            drawLogoDrawOnTrace(canvas, customSvgIcon, stageMin * 0.84f, primaryColor, ((slideProgress - 0.05f) / 0.45f).coerceIn(0f, 1f))
            canvas.restore()
        } else if (hasShapes && (emojiFallback.isNotBlank() || customSvgIcon.isNotBlank())) {
            val accentSize = stageMin * 0.28f
            val acx = rect.right - accentSize * 0.62f
            val acy = rect.top + accentSize * 0.62f
            drawLivingGlowAndSparkles(canvas, acx, acy, accentSize * 0.62f, primaryColor, globalTimeSec, beatLevel, enter, seed = 2.4f)
            canvas.save()
            applyLivingVisualMotion(canvas, acx, acy, enter, globalTimeSec, beatLevel, seed = 2.4f, amplitudeScale = 1.1f)
            if (emojiFallback.isNotBlank()) {
                badgeTextPaint.textSize = accentSize * 0.84f
                val fm = badgeTextPaint.fontMetrics
                canvas.drawText(emojiFallback, 0f, -(fm.ascent + fm.descent) / 2f, badgeTextPaint)
            } else {
                drawLogoDrawOnTrace(canvas, customSvgIcon, accentSize * 0.92f, primaryColor, ((slideProgress - 0.08f) / 0.42f).coerceIn(0f, 1f))
            }
            canvas.restore()
        }

        // Cartoon actors are intentionally NOT drawn inside the icon/chart showcase slot;
        // they render FULL-SIZE walking & roleplaying on the scenic background layer (Layer 1.5).

        if (drawCaptionInside && spec.imageLabel.isNotBlank() && (hasShapes || hasLogo)) {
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
     * Layer 1.5: Dual Presenter & Full-Cast Cartoon Choreography:
     * - Character 1 (Card Carrier & Speaker): walks in carrying the Subtitle Text Card Box,
     *   then stands right beside it speaking with live lip-sync and expressive gestures.
     * - Character 2 (Logo/Banner Carrier & Hand-Pointer): walks in carrying the Logo/Banner/Brand Image
     *   showcase from the opposite edge, then stands right beside it pointing straight at it!
     * - Any extra script-matched cast (3..12) stage behind across the scenic background.
     * Returns Pair(cardCarrierSkinHex, logoCarrierSkinHex) so subtle rim-gripping hands match each actor.
     */
    private fun drawBackgroundRoleplayCast(
        canvas: Canvas,
        w: Float,
        h: Float,
        isPortrait: Boolean,
        subRect: RectF,
        visRect: RectF,
        subtitleOnLeft: Boolean,
        subSlideX: Float,
        visSlideX: Float,
        subBobY: Float,
        visBobY: Float,
        isCarryingWalk: Boolean,
        title: String,
        subtitle: String,
        slide: MotionSlide,
        customSpec: BlueprintCustomSpec?,
        slideProgress: Float,
        globalTimeSec: Float,
        beatLevel: Float,
        effectiveIsDark: Boolean
    ): Pair<Int, Int> {
        val fullText = "$title $subtitle ${slide.settingDetails} ${customSpec?.cartoon?.action.orEmpty()}".trim()
        val lower = fullText.lowercase()
        val cartoonSpec = customSpec?.cartoon

        // Resolve script-matched roles + blueprint cartoon role hints
        val matchedFromText = FullBodyCharacterRig.matchAllRolesFromText(lower).map { it.id }
        val hintPrimaryRole = listOfNotNull(
            cartoonSpec?.role?.takeIf { it.isNotBlank() },
            cartoonSpec?.type?.takeIf { it.isNotBlank() && !it.equals("none", true) },
            slide.characterRoleId.takeIf { it.isNotBlank() }
        ).firstOrNull()?.let { hint ->
            resolveBackgroundRoleId(hint, matchedFromText.firstOrNull() ?: "youth")
        } ?: matchedFromText.firstOrNull() ?: slide.characterRoleId.ifBlank { "youth" }

        val hintPartnerRole = listOfNotNull(
            cartoonSpec?.partnerRole?.takeIf { it.isNotBlank() },
            cartoonSpec?.partner?.takeIf { it.isNotBlank() && !it.equals("none", true) },
            slide.secondaryCharacterRoleId.takeIf { it.isNotBlank() }
        ).firstOrNull()?.let { hint ->
            resolveBackgroundRoleId(hint, "")
        }.orEmpty()

        val seededRoles = buildList {
            if (hintPrimaryRole.isNotBlank()) add(hintPrimaryRole)
            if (hintPartnerRole.isNotBlank()) add(hintPartnerRole)
            slide.charactersList.forEach { if (it.isNotBlank()) add(FullBodyCharacterRig.findById(it).id) }
            if (slide.tertiaryCharacterRoleId.isNotBlank()) add(FullBodyCharacterRig.findById(slide.tertiaryCharacterRoleId).id)
            matchedFromText.forEach { add(it) }
        }.distinct()

        val blueprintMode = cartoonSpec?.mode?.lowercase().orEmpty()
        val castPlan = CastDirector.planCastForLine(
            text = fullText,
            speakerRoleId = hintPrimaryRole,
            matchedRoleIds = seededRoles,
            castDirective = slide.settingDetails,
            hasDialogueCue = true,
            hasExplicitRoleplayPreset = true
        )

        // Always keep at least 2 distinct presenters (1 for Text Card + 1 for Logo/Banner)!
        val resolvedCount = when {
            castPlan.hasExplicitCount && castPlan.targetCount >= 2 -> castPlan.targetCount
            blueprintMode == "crowd" -> max(6, castPlan.targetCount)
            blueprintMode == "group" -> max(3, castPlan.targetCount)
            slide.castMode == CastMode.CROWD_RALLY -> max(6, slide.charactersList.size.coerceAtLeast(castPlan.targetCount))
            slide.castMode == CastMode.GROUP_3 -> max(3, castPlan.targetCount)
            else -> max(2, castPlan.targetCount)
        }.coerceIn(2, 12)

        val gender = ScriptGenderGuard.detectGender("${slide.speakerLabel} ${slide.settingDetails} $fullText")
        val rawRoles = CastDirector.buildExactCastList(
            primaryRoleId = hintPrimaryRole,
            matchedRoleIds = seededRoles,
            targetCount = resolvedCount,
            crowdType = castPlan.crowdType.ifBlank { slide.crowdType },
            scriptGender = gender,
            text = fullText
        )
        val roleIds = if (rawRoles.size >= 2) {
            rawRoles
        } else {
            val first = rawRoles.firstOrNull() ?: "youth"
            val partner = when {
                first.contains("business") -> "youth"
                first.contains("farmer") -> "businessman"
                first.contains("doctor") -> "mother"
                first.contains("teacher") -> "student"
                first.contains("mother") || first.contains("sister") -> "father"
                else -> "businessman"
            }
            listOf(first, partner)
        }

        val crowdType = castPlan.crowdType.ifBlank { slide.crowdType }
        val baseExpr = resolveBackgroundExpression(
            exprHint = cartoonSpec?.expression.orEmpty(),
            text = fullText,
            fallback = slide.characterExpression
        )
        val isLaughing = crowdType == "laughing_group" || CastDirector.isLaughingScene(fullText)
        val isShocked = CastDirector.isShockedCue(fullText)
        val hasSuitcase = CastDirector.hasSuitcaseCue(fullText)
        val isProtest = crowdType == "protest"
        val isAdda = crowdType == "adda"

        val floorY = h * (if (isPortrait) 0.925f else 0.935f)
        val enterP = easeOutCubic((slideProgress / 0.34f).coerceIn(0f, 1f))

        // Subtle atmospheric grounding gradient along scenic floor
        canvas.save()
        if (effectiveIsDark) {
            fillPaint.shader = LinearGradient(
                0f, floorY - h * 0.14f, 0f, h,
                Color.TRANSPARENT, withAlpha(0xFF000000.toInt(), 92), Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, floorY - h * 0.14f, w, h, fillPaint)
            fillPaint.shader = null
        }

        // Extra script crowd members (index 2..N-1) rendered behind the two main presenters
        val extraCount = (roleIds.size - 2).coerceAtLeast(0)
        if (extraCount > 0) {
            val backH = if (isPortrait) h * 0.25f else h * 0.42f
            val backFloorY = floorY - h * (if (isPortrait) 0.16f else 0.14f)
            for (i in 0 until extraCount) {
                val spec = FullBodyCharacterRig.findById(roleIds[2 + i])
                val frac = if (extraCount == 1) 0.5f else i.toFloat() / (extraCount - 1)
                val sway = sin(globalTimeSec * 0.55f + i * 1.1f) * w * 0.014f
                val x = w * (0.20f + frac * 0.60f) + sway
                val moving = isProtest || crowdType == "procession" || crowdType == "rally" || isCarryingWalk
                drawBackgroundRigActor(
                    canvas = canvas,
                    spec = spec,
                    cx = x,
                    cy = backFloorY - backH * spec.heightScale * 0.46f,
                    totalHeight = backH,
                    facingLeft = x > w * 0.5f,
                    t = globalTimeSec + i * 0.45f,
                    beat = beatLevel * 0.3f,
                    expression = if (isLaughing) CharacterExpression.HAPPY else if (isProtest) CharacterExpression.ANGRY_WARNING else baseExpr,
                    isWalking = moving && !isAdda,
                    isSpeaking = false,
                    raisedGreetingHand = !isProtest && i % 2 == 0,
                    pose = if (isAdda) CharacterPose.SITTING_GROUND else if (moving) CharacterPose.WALKING else CharacterPose.STANDING,
                    handOnChest = isLaughing,
                    laughingEyes = isLaughing,
                    raisedProtestProp = if (isProtest) (if (i % 2 == 0) "broom" else "stick") else ""
                )
            }
        }

        // === MAIN PRESENTER 1: TEXT CARD CARRIER & SPEAKER ===
        // Walks in from Subtitle Card's outer edge carrying the card in outstretched hands,
        // then stands right beside the card box speaking with live lip-sync & hand gestures!
        val cardCarrierSpec = FullBodyCharacterRig.findById(roleIds[0])
        val logoPresenterSpec = FullBodyCharacterRig.findById(roleIds[1])
        val presenterH = if (isPortrait) h * 0.34f else h * 0.66f

        val cardCarrierRestX = if (isPortrait) {
            if (subtitleOnLeft) w * 0.23f else w * 0.77f
        } else {
            if (subtitleOnLeft) subRect.left * 0.53f else subRect.right + (w - subRect.right) * 0.47f
        }
        val logoPresenterRestX = if (isPortrait) {
            if (subtitleOnLeft) w * 0.77f else w * 0.23f
        } else {
            if (subtitleOnLeft) visRect.right + (w - visRect.right) * 0.47f else visRect.left * 0.53f
        }

        val cardCarrierX = cardCarrierRestX + subSlideX
        val cardCarrierCy = floorY - presenterH * cardCarrierSpec.heightScale * 0.46f + subBobY
        val cardCarrierFacingLeft = !subtitleOnLeft

        // Gentle alive step/gesture settle after setting card down
        val speakPose = when {
            isCarryingWalk -> CharacterPose.WALKING
            isAdda -> CharacterPose.SITTING_GROUND
            else -> CharacterPose.STANDING
        }
        drawBackgroundRigActor(
            canvas = canvas,
            spec = cardCarrierSpec,
            cx = cardCarrierX,
            cy = cardCarrierCy,
            totalHeight = presenterH,
            facingLeft = cardCarrierFacingLeft,
            t = globalTimeSec,
            beat = if (isCarryingWalk) beatLevel * 0.4f else beatLevel.coerceAtLeast(0.32f),
            expression = if (isLaughing) CharacterExpression.HAPPY else if (isProtest) CharacterExpression.ANGRY_WARNING else baseExpr,
            isWalking = isCarryingWalk,
            isSpeaking = !isCarryingWalk,
            raisedGreetingHand = !isCarryingWalk && sin(globalTimeSec * 2.2f) > 0.35f,
            pose = speakPose,
            pointingArm = false,
            armsOutstretched = isCarryingWalk,
            handOnChest = isLaughing && !isCarryingWalk,
            laughingEyes = isLaughing && !isCarryingWalk,
            showSweatDrop = isShocked && !isCarryingWalk,
            carrySuitcase = hasSuitcase && !isCarryingWalk,
            raisedProtestProp = if (isProtest && !isCarryingWalk) "stick" else ""
        )

        // === MAIN PRESENTER 2: LOGO / BANNER / BRAND IMAGE CARRIER & HAND-POINTER ===
        // Walks in from opposite outer edge carrying the Logo/Banner/Image Showcase,
        // then stands right beside it pointing straight AT the logo/banner with their hand!
        val logoPresenterX = logoPresenterRestX + visSlideX
        val logoPresenterCy = floorY - presenterH * logoPresenterSpec.heightScale * 0.46f + visBobY
        val logoPresenterFacingLeft = subtitleOnLeft

        drawBackgroundRigActor(
            canvas = canvas,
            spec = logoPresenterSpec,
            cx = logoPresenterX,
            cy = logoPresenterCy,
            totalHeight = presenterH,
            facingLeft = logoPresenterFacingLeft,
            t = globalTimeSec + 0.65f,
            beat = if (isCarryingWalk) beatLevel * 0.3f else beatLevel * 0.55f,
            expression = when {
                isLaughing -> CharacterExpression.HAPPY
                isShocked && !isCarryingWalk -> CharacterExpression.SHOCKED
                else -> CharacterExpression.HAPPY
            },
            isWalking = isCarryingWalk,
            isSpeaking = !isCarryingWalk && enterP > 0.9f && (sin(globalTimeSec * 1.8f) > 0.4f),
            raisedGreetingHand = false,
            pose = if (isCarryingWalk) CharacterPose.WALKING else CharacterPose.STANDING,
            pointingArm = !isCarryingWalk, // Hand points directly AT the brand logo/banner/image!
            armsOutstretched = isCarryingWalk, // Both hands out carrying the brand logo/banner in!
            handOnChest = false,
            laughingEyes = isLaughing && !isCarryingWalk,
            showSweatDrop = false,
            carrySuitcase = false,
            raisedProtestProp = if (isProtest && !isCarryingWalk) "broom" else ""
        )

        canvas.restore()
        return Pair(cardCarrierSpec.skinHex, logoPresenterSpec.skinHex)
    }

    /**
     * Draws clean rounded cartoon mitten hands gripping the very outer rim of the Subtitle Card Box
     * or Logo/Banner Showcase during carry-in so the object visibly rides inside the presenter's hands
     * without ever covering any text or logo center.
     */
    private fun drawCarrierRimHands(
        canvas: Canvas,
        rect: RectF,
        onLeftEdge: Boolean,
        skinColor: Int,
        isCarrying: Boolean,
        minDim: Float,
        bobPhase: Float
    ) {
        val handR = max(9f, minDim * (if (isCarrying) 0.023f else 0.019f))
        val olW = max(2f, handR * 0.19f)
        val edgeX = if (onLeftEdge) rect.left + handR * 0.12f else rect.right - handR * 0.12f
        val topY = rect.top + rect.height() * 0.46f + bobPhase * handR * 0.25f
        val botY = rect.top + rect.height() * (if (isCarrying) 0.66f else 0.56f) + bobPhase * handR * 0.18f

        fillPaint.color = skinColor
        borderPaint.color = 0xFF1F1A17.toInt()
        borderPaint.strokeWidth = olW

        val drawSingleHand = { cy: Float ->
            val rx = handR * 1.15f
            val ry = handR * 0.88f
            val palm = RectF(edgeX - rx, cy - ry, edgeX + rx, cy + ry)
            canvas.drawOval(palm, fillPaint)
            canvas.drawOval(palm, borderPaint)
            // Subtle inner finger crease lines
            linePaint.color = 0x881F1A17.toInt()
            linePaint.strokeWidth = max(1.2f, olW * 0.55f)
            val gripDir = if (onLeftEdge) 1f else -1f
            canvas.drawLine(edgeX + gripDir * rx * 0.15f, cy - ry * 0.32f, edgeX + gripDir * rx * 0.62f, cy - ry * 0.32f, linePaint)
            canvas.drawLine(edgeX + gripDir * rx * 0.15f, cy + ry * 0.05f, edgeX + gripDir * rx * 0.66f, cy + ry * 0.05f, linePaint)
            canvas.drawLine(edgeX + gripDir * rx * 0.15f, cy + ry * 0.38f, edgeX + gripDir * rx * 0.56f, cy + ry * 0.38f, linePaint)
        }

        drawSingleHand(topY)
        if (isCarrying) {
            drawSingleHand(botY)
        }
    }

    /**
     * Draws Character 2's pointing hand resting strictly on the outer rim of the Logo/Banner/Image
     * Showcase and gesturing gently inward toward the logo so it always reads clearly—even beside
     * opaque website/app mockups—without ever covering the logo center.
     */
    private fun drawPresenterPointingHand(
        canvas: Canvas,
        rect: RectF,
        fromLeftEdge: Boolean,
        skinColor: Int,
        minDim: Float,
        timeSec: Float
    ) {
        val dir = if (fromLeftEdge) 1f else -1f
        val unit = max(8f, minDim * 0.0185f)
        val olW = max(1.9f, unit * 0.19f)
        val nudge = sin(timeSec * 4.2f) * unit * 0.38f
        val baseX = (if (fromLeftEdge) rect.left - unit * 0.15f else rect.right + unit * 0.15f) + dir * nudge
        val baseY = rect.top + rect.height() * 0.44f

        canvas.save()
        canvas.translate(baseX, baseY)
        if (!fromLeftEdge) {
            canvas.scale(-1f, 1f)
        }

        fillPaint.color = skinColor
        borderPaint.color = 0xFF1F1A17.toInt()
        borderPaint.strokeWidth = olW

        // Rounded palm at the rim edge
        val palm = RectF(-unit * 0.9f, -unit * 0.72f, unit * 0.75f, unit * 0.72f)
        canvas.drawRoundRect(palm, unit * 0.48f, unit * 0.48f, fillPaint)
        canvas.drawRoundRect(palm, unit * 0.48f, unit * 0.48f, borderPaint)

        // Extended index finger pointing straight inward toward the logo/banner
        val finger = RectF(unit * 0.15f, -unit * 0.56f, unit * 1.95f, -unit * 0.04f)
        canvas.drawRoundRect(finger, unit * 0.28f, unit * 0.28f, fillPaint)
        canvas.drawRoundRect(finger, unit * 0.28f, unit * 0.28f, borderPaint)

        // Folded middle & ring knuckle bumps
        for (k in 0..1) {
            val ky = unit * (0.08f + k * 0.34f)
            val kn = RectF(unit * 0.25f, ky - unit * 0.15f, unit * 0.95f, ky + unit * 0.15f)
            canvas.drawRoundRect(kn, unit * 0.15f, unit * 0.15f, fillPaint)
            canvas.drawRoundRect(kn, unit * 0.15f, unit * 0.15f, borderPaint)
        }
        canvas.restore()
    }

    private fun drawBackgroundRigActor(
        canvas: Canvas,
        spec: FullBodyCharacterRig.RoleSpec,
        cx: Float,
        cy: Float,
        totalHeight: Float,
        facingLeft: Boolean,
        t: Float,
        beat: Float,
        expression: CharacterExpression,
        isWalking: Boolean,
        isSpeaking: Boolean,
        raisedGreetingHand: Boolean = false,
        pose: CharacterPose = if (isWalking) CharacterPose.WALKING else CharacterPose.STANDING,
        onPhoneCall: Boolean = false,
        pointingArm: Boolean = false,
        handOnChest: Boolean = false,
        armsOutstretched: Boolean = false,
        laughingEyes: Boolean = false,
        showSweatDrop: Boolean = false,
        raisedProtestProp: String = "",
        carrySuitcase: Boolean = false
    ) {
        canvas.save()
        if (facingLeft) {
            canvas.scale(-1f, 1f, cx, cy)
        }
        FullBodyCharacterRig.drawFullBody(
            canvas = canvas,
            spec = spec,
            cx = cx,
            cy = cy,
            totalHeight = totalHeight,
            t = t,
            beat = beat,
            expression = expression,
            isWalking = isWalking,
            isSpeaking = isSpeaking,
            raisedGreetingHand = raisedGreetingHand,
            pose = pose,
            onPhoneCall = onPhoneCall,
            pointingArm = pointingArm,
            handOnChest = handOnChest,
            armsOutstretched = armsOutstretched,
            laughingEyes = laughingEyes,
            showSweatDrop = showSweatDrop,
            raisedProtestProp = raisedProtestProp,
            carrySuitcase = carrySuitcase
        )
        canvas.restore()
    }

    private fun resolveBackgroundRoleId(rawHint: String, fallback: String): String {
        val cleaned = rawHint.trim().lowercase()
        if (cleaned.isEmpty()) return fallback
        val direct = FullBodyCharacterRig.ROLES.firstOrNull {
            it.id.equals(cleaned, true) || it.displayLabel.equals(cleaned, true)
        }
        if (direct != null) return direct.id
        val matched = FullBodyCharacterRig.matchRoleFromText(cleaned)
        if (matched != null) return matched.id
        return when {
            BengaliKeywordMatcher.containsSmartWord(cleaned, "dreamer") || cleaned.contains("স্বপ্ন") || cleaned.contains("youth") -> "youth"
            cleaned.contains("business") || cleaned.contains("ব্যবসা") || cleaned.contains("entrepreneur") -> "businessman"
            cleaned.contains("doctor") || cleaned.contains("ডাক্তার") -> "doctor"
            cleaned.contains("teacher") || cleaned.contains("শিক্ষক") -> "teacher"
            cleaned.contains("farmer") || cleaned.contains("কৃষক") -> "farmer"
            cleaned.contains("shop") || cleaned.contains("দোকান") -> "shopkeeper"
            cleaned.contains("student") || cleaned.contains("ছাত্র") -> "student"
            cleaned.contains("police") || cleaned.contains("পুলিশ") -> "police"
            cleaned.contains("imam") || cleaned.contains("হুজুর") -> "huzur_imam"
            cleaned.contains("elder") || cleaned.contains("মুরব্বি") || cleaned.contains("বৃদ্ধ") -> "village_elder"
            cleaned.contains("woman") || cleaned.contains("girl") || cleaned.contains("female") || cleaned.contains("নারী") || cleaned.contains("মা") -> "mother"
            cleaned.contains("father") || cleaned.contains("বাবা") -> "father"
            cleaned.contains("worker") || cleaned.contains("শ্রমিক") -> "worker"
            cleaned.contains("politician") || cleaned.contains("নেতা") -> "politician"
            cleaned.contains("tech") || cleaned.contains("coder") || cleaned.contains("developer") || cleaned.contains("freelanc") -> "tech_expert"
            else -> fallback
        }
    }

    private fun resolveBackgroundExpression(
        exprHint: String,
        text: String,
        fallback: CharacterExpression
    ): CharacterExpression {
        val h = exprHint.trim().lowercase()
        return when {
            h.contains("happy") || h.contains("smile") || h.contains("joy") -> CharacterExpression.HAPPY
            h.contains("sad") || h.contains("cry") -> CharacterExpression.SAD_CRYING
            h.contains("angry") || h.contains("mad") || h.contains("warn") -> CharacterExpression.ANGRY_WARNING
            h.contains("shock") || h.contains("surpris") -> CharacterExpression.SHOCKED
            h.contains("worr") || h.contains("fear") -> CharacterExpression.THINKING_CONFUSED
            CastDirector.isLaughingScene(text) -> CharacterExpression.HAPPY
            CastDirector.isShockedCue(text) -> CharacterExpression.SHOCKED
            listOf("রাগ", "ক্ষুব্ধ", "সাবধান", "ধমক", "প্রতারণা", "ক্ষতি", "ভুল").any { text.contains(it) } -> CharacterExpression.ANGRY_WARNING
            listOf("দুঃখ", "কান্না", "কষ্ট", "মন খারাপ").any { text.contains(it) } -> CharacterExpression.SAD_CRYING
            listOf("সফল", "লাভ", "আয়", "আয়", "খুশি", "স্বপ্ন", "আনন্দ").any { text.contains(it) } -> CharacterExpression.HAPPY
            else -> fallback
        }
    }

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
        BanglaCartoonRenderer.drawCartoonCharacter(
            canvas = canvas,
            cx = cx,
            cy = cy,
            height = size * 1.18f,
            spec = spec,
            accentColor = accentColor,
            timeSec = timeSec,
            beatLevel = beatLevel,
            enterScale = enter,
            isSecondary = isSecondary
        )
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
        val ctrlY = min(startY, endY) - max(24f, abs(endX - startX) * 0.26f)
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

    fun drawLogoDrawOnTrace(
        canvas: Canvas,
        svgPathData: String,
        targetSize: Float,
        strokeColor: Int,
        progress: Float
    ) {
        val rawPath = parseSafeSvgPath(svgPathData) ?: return
        val scaled = Path()
        val m = Matrix().apply {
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
        drawRichWebsiteOrAppMockup(
            canvas = canvas,
            cx = rect.centerX(),
            cy = rect.centerY(),
            boxW = rect.width(),
            boxH = rect.height(),
            kind = "app",
            brandGlyph = "★",
            title = verdictUi.badgeText,
            ctaText = verdictUi.buttonLabel.ifBlank { "ক্লিক করুন →" },
            accentColor = primaryColor,
            effectiveIsDark = effectiveIsDark,
            timeSec = globalTimeSec
        )
    }

    fun drawAnimatedMouseCursor(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        isClicking: Boolean,
        rippleColor: Int,
        alphaFraction: Float = 1f
    ) {
        val a = (alphaFraction.coerceIn(0f, 1f) * 255).toInt()
        if (a <= 4) return
        if (isClicking) {
            linePaint.color = withAlpha(rippleColor, (alphaFraction * 200).toInt())
            linePaint.strokeWidth = max(3f, size * 0.09f)
            canvas.drawCircle(x, y, size * 0.62f, linePaint)
        }
        val scale = if (isClicking) 0.84f else 1.0f
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(scale, scale)

        // Subtle drop shadow under pointer
        val ptr = Path().apply {
            moveTo(0f, 0f)
            lineTo(0f, size)
            lineTo(size * 0.28f, size * 0.76f)
            lineTo(size * 0.50f, size * 1.06f)
            lineTo(size * 0.67f, size * 0.96f)
            lineTo(size * 0.44f, size * 0.68f)
            lineTo(size * 0.78f, size * 0.66f)
            close()
        }
        canvas.save()
        canvas.translate(3f, 5f)
        fillPaint.color = withAlpha(0xFF000000.toInt(), (alphaFraction * 120).toInt())
        canvas.drawPath(ptr, fillPaint)
        canvas.restore()

        fillPaint.color = withAlpha(Color.WHITE, a)
        canvas.drawPath(ptr, fillPaint)
        borderPaint.color = withAlpha(0xFF0F172A.toInt(), a)
        borderPaint.strokeWidth = max(2.4f, size * 0.07f)
        canvas.drawPath(ptr, borderPaint)
        canvas.restore()
    }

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

        var chosenSize = baseTextSize
        var fullLayout = buildStaticLayout(text, safeW, chosenSize, alignment)
        while (fullLayout.height > maxHeight && chosenSize > minTextSize) {
            chosenSize *= 0.91f
            fullLayout = buildStaticLayout(text, safeW, chosenSize, alignment)
        }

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
        // Watermark disabled intentionally for clean watermark-free resale output.
    }

    fun drawChannelOutroOverlay(
        canvas: Canvas,
        w: Float,
        h: Float,
        brandName: String,
        theme: PhpStudioTheme,
        alpha: Float,
        minDim: Float,
        context: android.content.Context? = null,
        globalTimeSec: Float = 0f
    ) {
        val t = alpha.coerceIn(0f, 1f)
        if (t <= 0.02f) return
        val isPortrait = h > w * 1.05f

        // Soft full-frame dim backdrop so the Cashflow Subscribe & Follow outro pops crisply
        fillPaint.color = Color.argb((t * 198).toInt(), 3, 18, 20)
        canvas.drawRect(0f, 0f, w, h, fillPaint)

        val cardW = if (isPortrait) w * 0.88f else min(w * 0.78f, minDim * 1.18f)
        val cardH = if (isPortrait) min(h * 0.56f, cardW * 1.05f) else h * 0.74f
        val cx = w / 2f
        val cy = h / 2f
        val pop = easeOutBack(t).coerceIn(0.6f, 1.08f)

        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(pop, pop)

        val cardRect = RectF(-cardW / 2f, -cardH / 2f, cardW / 2f, cardH / 2f)
        val cornerR = min(cardW, cardH) * 0.075f

        // Outer ambient emerald/gold shadow
        fillPaint.color = Color.argb((t * 110).toInt(), 16, 185, 129)
        val glowRect = RectF(cardRect.left - 10f, cardRect.top - 10f, cardRect.right + 10f, cardRect.bottom + 10f)
        canvas.drawRoundRect(glowRect, cornerR + 8f, cornerR + 8f, fillPaint)

        // Card background (rich deep Cashflow emerald-navy gradient)
        bgPaint.shader = LinearGradient(
            cardRect.left, cardRect.top, cardRect.right, cardRect.bottom,
            intArrayOf(0xF5072A2C.toInt(), 0xF5041719.toInt(), 0xF50A3330.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(cardRect, cornerR, cornerR, bgPaint)
        bgPaint.shader = null

        // Rotating gold/emerald glowing card border
        val sweep = SweepGradient(
            0f, 0f,
            intArrayOf(
                0xFFFACC15.toInt(),
                0xFF10B981.toInt(),
                0xFFFEF08A.toInt(),
                0xFF1877F2.toInt(),
                0xFFFF0000.toInt(),
                0xFFFACC15.toInt()
            ),
            null
        )
        sweep.setLocalMatrix(Matrix().apply { setRotate((globalTimeSec * 48f) % 360f, 0f, 0f) })
        val strokeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(3.5f, minDim * 0.0085f)
            shader = sweep
        }
        canvas.drawRoundRect(cardRect, cornerR, cornerR, strokeP)

        // 1. Clean watermark-free outro heading (no Cashflow logo, no CF badge, no Cashflow name)
        val cleanTitle = brandName.trim().takeIf {
            it.isNotBlank() && !it.contains("ক্যাশফ্লো") && !it.lowercase().contains("cashflow")
        } ?: "ধন্যবাদ দেখার জন্য!"
        val titleY = cardRect.top + cardH * (if (isPortrait) 0.24f else 0.27f)
        badgeTextPaint.textAlign = Paint.Align.CENTER
        badgeTextPaint.color = 0xFFFACC15.toInt()
        badgeTextPaint.textSize = min(cardW * 0.095f, cardH * 0.115f)
        canvas.drawText(cleanTitle, 0f, titleY, badgeTextPaint)

        // 2. Call-to-action message telling viewers to Subscribe on YouTube & Follow Facebook Page
        val ctaMsgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = hindSiliguri?.let { Typeface.create(it, Typeface.BOLD) } ?: Typeface.DEFAULT_BOLD
            color = Color.WHITE
        }
        val ctaLine1 = "ইউটিউব চ্যানেল সাবস্ক্রাইব করুন"
        val ctaLine2 = "এবং ফেসবুক পেইজ ফলো করুন!"
        val ctaSize = min(cardW * 0.058f, cardH * 0.070f)
        ctaMsgPaint.textSize = ctaSize
        val cta1Y = titleY + cardH * 0.125f
        val cta2Y = cta1Y + ctaSize * 1.32f
        canvas.drawText(ctaLine1, 0f, cta1Y, ctaMsgPaint)
        ctaMsgPaint.color = 0xFFA7F3D0.toInt()
        canvas.drawText(ctaLine2, 0f, cta2Y, ctaMsgPaint)

        // 3. Animated YouTube Subscribe & Facebook Page Follow Buttons
        val btnScaleA = 1f + sin(globalTimeSec * 5.0f).coerceAtLeast(0f) * 0.045f
        val btnScaleB = 1f + sin(globalTimeSec * 5.0f + 1.6f).coerceAtLeast(0f) * 0.045f
        val btnsTopY = cta2Y + cardH * 0.10f
        val btnsBottomMargin = cardRect.bottom - cardH * 0.10f
        val availBtnH = max(44f, btnsBottomMargin - btnsTopY)

        if (isPortrait) {
            val btnW = cardW * 0.80f
            val btnH = min(availBtnH * 0.44f, minDim * 0.125f)
            val gap = btnH * 0.24f
            val ytCy = btnsTopY + availBtnH * 0.28f
            val fbCy = ytCy + btnH + gap
            drawYouTubeSubscribeButton(canvas, 0f, ytCy, btnW, btnH, btnScaleA, globalTimeSec)
            drawFacebookFollowButton(canvas, 0f, fbCy, btnW, btnH, btnScaleB)
        } else {
            val gap = cardW * 0.04f
            val btnW = (cardW * 0.86f - gap) / 2f
            val btnH = min(availBtnH * 0.72f, cardH * 0.205f)
            val btnCy = btnsTopY + availBtnH * 0.48f
            drawYouTubeSubscribeButton(canvas, -(btnW + gap) / 2f, btnCy, btnW, btnH, btnScaleA, globalTimeSec)
            drawFacebookFollowButton(canvas, (btnW + gap) / 2f, btnCy, btnW, btnH, btnScaleB)
        }

        canvas.restore()
    }

    private fun drawYouTubeSubscribeButton(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
        scale: Float,
        timeSec: Float
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)
        val rect = RectF(-w / 2f, -h / 2f, w / 2f, h / 2f)
        val r = h * 0.5f

        // Soft red glow shadow
        fillPaint.color = 0x66FF0000
        canvas.drawRoundRect(RectF(rect.left - 4f, rect.top + 2f, rect.right + 4f, rect.bottom + 7f), r, r, fillPaint)

        // Vivid YouTube red gradient button body
        bgPaint.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, 0xFFFF1A1A.toInt(), 0xFFCC0000.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, r, r, bgPaint)
        bgPaint.shader = null

        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0x99FFFFFF.toInt()
            strokeWidth = max(1.8f, h * 0.045f)
        }
        canvas.drawRoundRect(rect, r, r, rim)

        // Crisp white YouTube icon on left
        val ytW = h * 0.58f
        val ytH = h * 0.42f
        val ytX = rect.left + h * 0.58f
        val ytRect = RectF(ytX - ytW / 2f, -ytH / 2f, ytX + ytW / 2f, ytH / 2f)
        fillPaint.color = Color.WHITE
        canvas.drawRoundRect(ytRect, ytH * 0.28f, ytH * 0.28f, fillPaint)
        val tri = Path().apply {
            moveTo(ytX - ytW * 0.14f, -ytH * 0.24f)
            lineTo(ytX + ytW * 0.22f, 0f)
            lineTo(ytX - ytW * 0.14f, ytH * 0.24f)
            close()
        }
        fillPaint.color = 0xFFDD0000.toInt()
        canvas.drawPath(tri, fillPaint)

        // Label: "সাবস্ক্রাইব করুন"
        val txtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            color = Color.WHITE
            typeface = hindSiliguri?.let { Typeface.create(it, Typeface.BOLD) } ?: Typeface.DEFAULT_BOLD
            textSize = (h * 0.36f).coerceAtMost(w * 0.115f)
        }
        canvas.drawText("সাবস্ক্রাইব করুন", h * 0.16f, txtPaint.textSize * 0.34f, txtPaint)

        // Ringing golden notification bell icon on right
        val bellX = rect.right - h * 0.44f
        val bellRot = sin(timeSec * 9f) * 14f
        canvas.save()
        canvas.translate(bellX, 0f)
        canvas.rotate(bellRot)
        val bs = h * 0.19f
        val bellPath = Path().apply {
            moveTo(-bs * 0.9f, bs * 0.7f)
            lineTo(-bs * 0.65f, -bs * 0.15f)
            quadTo(-bs * 0.65f, -bs * 1.0f, 0f, -bs * 1.0f)
            quadTo(bs * 0.65f, -bs * 1.0f, bs * 0.65f, -bs * 0.15f)
            lineTo(bs * 0.9f, bs * 0.7f)
            close()
        }
        fillPaint.color = 0xFFFACC15.toInt()
        canvas.drawPath(bellPath, fillPaint)
        canvas.drawCircle(0f, bs * 0.95f, bs * 0.26f, fillPaint)
        canvas.restore()

        canvas.restore()
    }

    private fun drawFacebookFollowButton(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
        scale: Float
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)
        val rect = RectF(-w / 2f, -h / 2f, w / 2f, h / 2f)
        val r = h * 0.5f

        // Soft Facebook blue glow shadow
        fillPaint.color = 0x661877F2
        canvas.drawRoundRect(RectF(rect.left - 4f, rect.top + 2f, rect.right + 4f, rect.bottom + 7f), r, r, fillPaint)

        // Vivid Facebook blue gradient button body
        bgPaint.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, 0xFF2585FF.toInt(), 0xFF0D5AC1.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, r, r, bgPaint)
        bgPaint.shader = null

        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0x99FFFFFF.toInt()
            strokeWidth = max(1.8f, h * 0.045f)
        }
        canvas.drawRoundRect(rect, r, r, rim)

        // Crisp white circular Facebook 'f' icon on left
        val fbCx = rect.left + h * 0.54f
        val fbR = h * 0.29f
        fillPaint.color = Color.WHITE
        canvas.drawCircle(fbCx, 0f, fbR, fillPaint)
        val fPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            color = 0xFF1877F2.toInt()
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = fbR * 1.65f
        }
        canvas.drawText("f", fbCx + fbR * 0.06f, fbR * 0.62f, fPaint)

        // Label: "ফলো করুন"
        val txtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            color = Color.WHITE
            typeface = hindSiliguri?.let { Typeface.create(it, Typeface.BOLD) } ?: Typeface.DEFAULT_BOLD
            textSize = (h * 0.37f).coerceAtMost(w * 0.12f)
        }
        canvas.drawText("ফলো করুন", h * 0.14f, txtPaint.textSize * 0.34f, txtPaint)

        // Crisp checkmark/plus badge on right
        val plusX = rect.right - h * 0.44f
        val plusR = h * 0.21f
        fillPaint.color = 0x38FFFFFF
        canvas.drawCircle(plusX, 0f, plusR, fillPaint)
        val pPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            color = Color.WHITE
            typeface = Typeface.DEFAULT_BOLD
            textSize = plusR * 1.55f
        }
        canvas.drawText("+", plusX, plusR * 0.52f, pPaint)

        canvas.restore()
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
            .setLineSpacing(2f, 1.16f)
            .setIncludePad(false)
            .build()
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

    private fun absSin(v: Float): Float = abs(sin(v.toDouble())).toFloat()

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }
}
