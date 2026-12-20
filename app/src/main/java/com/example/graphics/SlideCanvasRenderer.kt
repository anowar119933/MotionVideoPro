package com.example.graphics

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.Animation3DStyle
import com.example.data.CardBoxStyle
import com.example.data.CardEntranceStyle
import com.example.data.CharacterScene
import com.example.data.EmojiIconDatabase
import com.example.data.FactCheckEngine
import com.example.data.MotionSlide
import com.example.data.SlideFontStyle
import com.example.data.SlideLayoutType
import com.example.data.TextRevealStyle
import com.example.data.TransitionStyle
import com.example.data.VerdictType
import com.example.data.toBengaliDigits
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 100% WATERMARK-FREE Canvas Engine powering BOTH live Compose preview & offline MP4 export.
 * Features:
 * - Intact Bengali HarfBuzz conjunct shaping inside StaticLayout + clipRect Pen-Writing reveal
 * - 4 Infographic slide layouts: Character Speech, Numbered Step Cards, Checklist/ID, 3D Spotlight
 * - Live contextual motion physics (3D coin spin + sparkles, glide forward, pulse throb, ring shake)
 * - Floating 3D Taka (৳) coins & confetti particle drift
 */
class SlideCanvasRenderer(context: Context) {

    private val hindSiliguri: Typeface? = runCatching { ResourcesCompat.getFont(context, R.font.hind_siliguri) }.getOrNull()
    private val notoSansBn: Typeface? = runCatching { ResourcesCompat.getFont(context, R.font.noto_sans_bengali) }.getOrNull()
    private val tiroBangla: Typeface? = runCatching { ResourcesCompat.getFont(context, R.font.tiro_bangla) }.getOrNull()
    private val notoSerifBn: Typeface? = runCatching { ResourcesCompat.getFont(context, R.font.noto_serif_bengali) }.getOrNull()
    private val merriweather: Typeface? = runCatching { ResourcesCompat.getFont(context, R.font.merriweather) }.getOrNull()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val headlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val emojiPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val rect = RectF()
    private val path = Path()

    private fun typefaceFor(style: SlideFontStyle): Typeface = when (style) {
        SlideFontStyle.HIND_SILIGURI -> hindSiliguri ?: notoSansBn ?: Typeface.SANS_SERIF
        SlideFontStyle.NOTO_SANS_BENGALI -> notoSansBn ?: hindSiliguri ?: Typeface.SANS_SERIF
        SlideFontStyle.TIRO_BANGLA -> tiroBangla ?: notoSerifBn ?: Typeface.SERIF
        SlideFontStyle.NOTO_SERIF_BENGALI -> notoSerifBn ?: tiroBangla ?: Typeface.SERIF
        SlideFontStyle.MERRIWEATHER -> merriweather ?: Typeface.SERIF
    }

    fun renderFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        slide: MotionSlide,
        totalSlides: Int,
        slideProgress: Float,
        globalTimeSec: Float,
        beatLevel: Float,
        showCharacters: Boolean = false
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val isPortrait = h >= w
        val clampedProgress = slideProgress.coerceIn(0f, 1f)

        // LAYER 1: Premium Gradient Background + Bangladeshi Environment + Moving Vehicle Props
        canvas.save()
        val camScale = 1.0f + 0.025f * sin(globalTimeSec * 0.4f)
        canvas.scale(camScale, camScale, w * 0.5f, h * 0.5f)
        BangladeshiCharacters.drawBackdrop(canvas, w, h, slide.backdrop, slide.theme, globalTimeSec, beatLevel)
        BangladeshiCharacters.drawMovingProp(canvas, w, h, slide.movingProp, globalTimeSec, beatLevel)
        canvas.restore()

        if (slide.showFloatingCoins) {
            drawFloatingTakaCoins(canvas, w, h, globalTimeSec, slide.index)
        }
        if (slide.showConfetti) {
            drawFloatingConfetti(canvas, w, h, globalTimeSec, slide.index)
        }

        // Apply Energetic Twist Scene Transition on entry
        canvas.save()
        applyTwistTransition(canvas, w, h, slide.transitionStyle, clampedProgress)

        // CLEAN STAGE GEOMETRY: zero top-left pills, zero top-right Facebook/promo popups,
        // zero overlaid CTA buttons during playback!
        val padX = w * 0.045f
        val stageTop = if (isPortrait) h * 0.075f else h * 0.095f
        val stageBottom = if (isPortrait) h * 0.925f else h * 0.905f
        val stageW = (w - padX * 2f).coerceAtLeast(200f)

        // Determine crisp official brand logo key (shown cleanly inline inside the stage only if specified)
        val activeBrandLogoKey = slide.brandLogoKey.ifBlank {
            slide.socialPlatformKey.ifBlank { slide.paymentBrandKey }
        }

        if (!showCharacters) {
            // CLEAN VIDEO CANVAS (Default): No human character graphics/avatars on top of the video,
            // zero floating badges/pills/CTAs — clean grounded scene + synced dialogue content!
            val contentW = (stageW * if (isPortrait) 0.94f else 0.78f).coerceAtLeast(220f)
            val contentLeft = w * 0.5f - contentW * 0.5f
            val contentZone = RectF(contentLeft, stageTop, contentLeft + contentW, stageBottom)

            if (activeBrandLogoKey.isNotBlank()) {
                val logoR = (min(w, h) * 0.042f).coerceIn(22f, 44f)
                SocialBrandIcons.drawBrandLogoByKey(
                    canvas = canvas,
                    key = activeBrandLogoKey,
                    cx = w * 0.5f,
                    cy = contentZone.top + logoR + 6f,
                    radius = logoR
                )
                val cardZone = RectF(
                    contentZone.left,
                    contentZone.top + logoR * 2f + 22f,
                    contentZone.right,
                    contentZone.bottom
                )
                canvas.save()
                canvas.clipRect(cardZone)
                renderTextZone(
                    canvas = canvas, zone = cardZone, isPortrait = isPortrait,
                    tailPointLeft = true, slide = slide,
                    progress = clampedProgress, t = globalTimeSec, beat = beatLevel
                )
                canvas.restore()
            } else {
                canvas.save()
                canvas.clipRect(contentZone)
                renderTextZone(
                    canvas = canvas, zone = contentZone, isPortrait = isPortrait,
                    tailPointLeft = true, slide = slide,
                    progress = clampedProgress, t = globalTimeSec, beat = beatLevel
                )
                canvas.restore()
            }
        } else {
            // STORY & AUDIO-SYNCED CHARACTER ROLEPLAY MODE (opt-in)
            val framingScale = when (slide.cameraFraming) {
                com.example.data.CameraFraming.WIDE -> 0.86f
                com.example.data.CameraFraming.MEDIUM -> 1.0f
                com.example.data.CameraFraming.CLOSE_UP -> 1.24f
                com.example.data.CameraFraming.OVER_SHOULDER -> 1.06f
            }
            val effectiveCastMode = when {
                slide.castMode == com.example.data.CastMode.CROWD_RALLY -> com.example.data.CastMode.CROWD_RALLY
                slide.castMode == com.example.data.CastMode.GROUP_3 -> com.example.data.CastMode.GROUP_3
                slide.castMode == com.example.data.CastMode.DIALOGUE_2 ||
                    slide.targetListener.isNotBlank() ||
                    (slide.isDialogue && slide.secondaryCharacterRoleId.isNotBlank()) -> com.example.data.CastMode.DIALOGUE_2
                else -> com.example.data.CastMode.SOLO
            }

            when (effectiveCastMode) {
                com.example.data.CastMode.DIALOGUE_2 -> {
                    val gap = (stageW * 0.025f).coerceIn(16f, 28f)
                    val usableW = (stageW - gap * 2f).coerceAtLeast(160f)
                    val leftW = usableW * if (slide.cameraFraming == com.example.data.CameraFraming.OVER_SHOULDER) 0.28f else 0.25f
                    val rightW = usableW * if (slide.cameraFraming == com.example.data.CameraFraming.OVER_SHOULDER) 0.22f else 0.25f
                    val leftCharZone = RectF(padX, stageTop, padX + leftW, stageBottom)
                    val rightCharZone = RectF(w - padX - rightW, stageTop, w - padX, stageBottom)
                    val centerTextZone = RectF(leftCharZone.right + gap, stageTop, rightCharZone.left - gap, stageBottom)

                    val speakerScene = if (slide.characterScene == CharacterScene.NONE) CharacterScene.MODERN_EXPLAINER_MAN else slide.characterScene
                    val listenerRoleId = slide.targetListener.ifBlank { slide.secondaryCharacterRoleId.ifBlank { "brother_sister" } }
                    val listenerRole = FullBodyCharacterRig.findById(listenerRoleId)
                    val leftActive = clampedProgress < 0.72f || listenerRoleId.isBlank()

                    renderCharacterZone(
                        canvas = canvas, zone = leftCharZone,
                        slide = slide, scene = speakerScene, roleId = slide.characterRoleId,
                        facingLeft = false, beatLevel = if (leftActive) beatLevel else beatLevel * 0.10f,
                        expression = if (leftActive) slide.characterExpression else com.example.data.CharacterExpression.HAPPY,
                        globalTimeSec = globalTimeSec,
                        isSpeaking = leftActive,
                        framingScale = framingScale
                    )

                    renderCharacterZone(
                        canvas = canvas, zone = rightCharZone,
                        slide = slide, scene = listenerRole.fallbackScene, roleId = listenerRole.id,
                        facingLeft = true, beatLevel = if (!leftActive) beatLevel else beatLevel * 0.10f,
                        expression = if (!leftActive) slide.characterExpression else com.example.data.CharacterExpression.HAPPY,
                        globalTimeSec = globalTimeSec + 1.1f,
                        isSpeaking = !leftActive,
                        framingScale = if (slide.cameraFraming == com.example.data.CameraFraming.OVER_SHOULDER) framingScale * 0.88f else framingScale
                    )

                    canvas.save()
                    canvas.clipRect(centerTextZone)
                    drawSpeechBubbleCard(
                        canvas = canvas, cardRect = centerTextZone, isPortrait = isPortrait,
                        hasCharacter = true, slide = slide, progress = clampedProgress,
                        t = globalTimeSec, tailPointLeft = leftActive
                    )
                    canvas.restore()
                }
                com.example.data.CastMode.GROUP_3, com.example.data.CastMode.CROWD_RALLY -> {
                    val isOddSlide = slide.index % 2 == 0
                    val gap = (stageW * 0.035f).coerceAtLeast(24f).coerceAtMost(stageW * 0.06f)
                    val usableW = (stageW - gap).coerceAtLeast(160f)
                    val charZoneW = usableW * 0.49f
                    val charZone = if (isOddSlide) {
                        RectF(padX, stageTop, padX + charZoneW, stageBottom)
                    } else {
                        RectF(w - padX - charZoneW, stageTop, w - padX, stageBottom)
                    }
                    val textZone = if (isOddSlide) {
                        RectF(charZone.right + gap, stageTop, w - padX, stageBottom)
                    } else {
                        RectF(padX, stageTop, charZone.left - gap, stageBottom)
                    }

                    if (effectiveCastMode == com.example.data.CastMode.GROUP_3) {
                        CrowdStageRenderer.drawGroup3Scene(canvas, charZone, slide, clampedProgress, globalTimeSec, beatLevel)
                    } else {
                        CrowdStageRenderer.drawCrowdScene(canvas, charZone, slide, globalTimeSec, beatLevel)
                    }

                    canvas.save()
                    canvas.clipRect(textZone)
                    renderTextZone(
                        canvas = canvas, zone = textZone, isPortrait = isPortrait,
                        tailPointLeft = isOddSlide, slide = slide,
                        progress = clampedProgress, t = globalTimeSec, beat = beatLevel
                    )
                    canvas.restore()
                }
                com.example.data.CastMode.SOLO -> {
                    val isOddSlide = slide.index % 2 == 0
                    val gap = (stageW * 0.04f).coerceAtLeast(24f).coerceAtMost(stageW * 0.07f)
                    val usableW = (stageW - gap).coerceAtLeast(160f)
                    val charZoneW = usableW * (42f / 96f)
                    val charZone = if (isOddSlide) {
                        RectF(padX, stageTop, padX + charZoneW, stageBottom)
                    } else {
                        RectF(w - padX - charZoneW, stageTop, w - padX, stageBottom)
                    }
                    val textZone = if (isOddSlide) {
                        RectF(charZone.right + gap, stageTop, w - padX, stageBottom)
                    } else {
                        RectF(padX, stageTop, charZone.left - gap, stageBottom)
                    }

                    val safeScene = if (slide.characterScene == CharacterScene.NONE) {
                        CharacterScene.MODERN_EXPLAINER_MAN
                    } else {
                        slide.characterScene
                    }

                    renderCharacterZone(
                        canvas = canvas, zone = charZone,
                        slide = slide, scene = safeScene, roleId = slide.characterRoleId,
                        facingLeft = !isOddSlide, beatLevel = beatLevel,
                        expression = slide.characterExpression, globalTimeSec = globalTimeSec,
                        isSpeaking = true,
                        framingScale = framingScale
                    )

                    canvas.save()
                    canvas.clipRect(textZone)
                    renderTextZone(
                        canvas = canvas, zone = textZone, isPortrait = isPortrait,
                        tailPointLeft = isOddSlide, slide = slide,
                        progress = clampedProgress, t = globalTimeSec, beat = beatLevel
                    )
                    canvas.restore()
                }
            }
        }
        canvas.restore()
    }

    /**
     * Strictly clipped visual stage zone holding the grounded Full-Body Character
     * with pose (SITTING / STANDING / WALKING), camera framing, and speaker lip-sync.
     * Zero floating badges, zero promo pills, zero emoji clutter!
     */
    private fun renderCharacterZone(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        scene: CharacterScene,
        roleId: String,
        facingLeft: Boolean,
        beatLevel: Float,
        expression: com.example.data.CharacterExpression,
        globalTimeSec: Float,
        isSpeaking: Boolean,
        framingScale: Float
    ) {
        canvas.save()
        canvas.clipRect(zone)

        val charCx = zone.centerX()
        val charHLimit = zone.height() * 0.86f * framingScale
        val charWLimit = zone.width() * 1.18f * framingScale
        val charSize = min(charWLimit, charHLimit).coerceAtLeast(100f)
        val charCy = if (slide.cameraFraming == com.example.data.CameraFraming.CLOSE_UP) {
            zone.bottom - charSize * 0.34f
        } else {
            zone.bottom - charSize * 0.48f
        }

        // Ground shadow anchoring character cleanly to the scene floor
        paint.color = Color.argb(65, 15, 23, 42)
        rect.set(charCx - charSize * 0.28f, zone.bottom - 20f, charCx + charSize * 0.28f, zone.bottom - 2f)
        canvas.drawOval(rect, paint)

        BangladeshiCharacters.drawCharacter(
            canvas = canvas,
            scene = scene,
            cx = charCx,
            cy = charCy,
            size = charSize,
            t = globalTimeSec,
            beat = beatLevel,
            expression = expression,
            isWalking = slide.isWalking || slide.pose == com.example.data.CharacterPose.WALKING,
            roleId = roleId,
            facingLeft = facingLeft,
            pose = slide.pose,
            isSpeaking = isSpeaking
        )

        canvas.restore()
    }

    /**
     * Dispatches every slide layout strictly inside the dedicated non-overlapping textZone RectF.
     */
    private fun renderTextZone(
        canvas: Canvas,
        zone: RectF,
        isPortrait: Boolean,
        tailPointLeft: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        val tf = typefaceFor(slide.fontStyle)
        val innerGap = (zone.height() * 0.03f).coerceIn(12f, 22f)

        when (slide.layoutType) {
            SlideLayoutType.STEP_CARDS -> drawStepCardsInZone(canvas, zone, isPortrait, tailPointLeft, slide, progress, t, beat)
            SlideLayoutType.COMPARISON_CHECKLIST -> drawComparisonInZone(canvas, zone, isPortrait, tailPointLeft, slide, progress)
            SlideLayoutType.DATA_PROGRESS_STATS -> {
                val headRect = RectF(zone.left, zone.top, zone.right, zone.top + zone.height() * 0.48f)
                val statRect = RectF(zone.left, headRect.bottom + innerGap, zone.right, zone.bottom)
                drawSpeechBubbleCard(canvas, headRect, isPortrait, true, slide, progress, t, tailPointLeft)
                DynamicMotionWidgets.drawDataProgressPanel(canvas, statRect, slide, tf, progress, t)
            }
            SlideLayoutType.STAGGERED_GRID_INFO -> {
                val headRect = RectF(zone.left, zone.top, zone.right, zone.top + zone.height() * 0.46f)
                val gridRect = RectF(zone.left, headRect.bottom + innerGap, zone.right, zone.bottom)
                drawSpeechBubbleCard(canvas, headRect, isPortrait, true, slide, progress, t, tailPointLeft)
                DynamicMotionWidgets.drawStaggeredGridPanel(canvas, gridRect, slide, tf, progress)
            }
            SlideLayoutType.PHONE_CALL_OVERLAY -> {
                val phoneH = zone.height() * 0.42f
                val phoneW = (phoneH * 0.56f).coerceAtMost(zone.width() * 0.72f)
                DynamicMotionWidgets.drawPhoneCallMockup(canvas, zone.centerX(), zone.top + phoneH * 0.5f, phoneW, phoneH, slide, tf, t, beat)
                val cardRect = RectF(zone.left, zone.top + phoneH + innerGap, zone.right, zone.bottom)
                drawSpeechBubbleCard(canvas, cardRect, isPortrait, true, slide, progress, t, tailPointLeft)
            }
            SlideLayoutType.PHONE_FORM_TYPING -> {
                val phoneH = zone.height() * 0.42f
                val phoneW = (phoneH * 0.62f).coerceAtMost(zone.width() * 0.78f)
                DynamicMotionWidgets.drawPhoneFormMockup(canvas, zone.centerX(), zone.top + phoneH * 0.5f, phoneW, phoneH, slide, tf, progress)
                val cardRect = RectF(zone.left, zone.top + phoneH + innerGap, zone.right, zone.bottom)
                drawSpeechBubbleCard(canvas, cardRect, isPortrait, true, slide, progress, t, tailPointLeft)
            }
            SlideLayoutType.MAP_LOCATION_PIN -> {
                val mapRect = RectF(zone.left, zone.top, zone.right, zone.top + zone.height() * 0.44f)
                val cardRect = RectF(zone.left, mapRect.bottom + innerGap, zone.right, zone.bottom)
                DynamicMotionWidgets.drawMapLocationPanel(canvas, mapRect, slide, tf, progress, t)
                drawSpeechBubbleCard(canvas, cardRect, isPortrait, true, slide, progress, t, tailPointLeft)
            }
            SlideLayoutType.ABSTRACT_KINETIC -> {
                canvas.save()
                canvas.translate(zone.left, zone.top)
                DynamicMotionWidgets.drawAbstractKineticOrbits(
                    canvas, zone.width(), zone.height(),
                    slide.theme.accentPrimaryHex, slide.theme.accentSecondaryHex, t, beat
                )
                canvas.restore()
                drawSpeechBubbleCard(canvas, zone, isPortrait, true, slide, progress, t, tailPointLeft)
            }
            SlideLayoutType.CHARACTER_SPEECH, SlideLayoutType.HERO_3D_SPOTLIGHT -> {
                drawSpeechBubbleCard(canvas, zone, isPortrait, true, slide, progress, t, tailPointLeft)
            }
        }
    }

    private fun applyTwistTransition(canvas: Canvas, w: Float, h: Float, style: TransitionStyle, progress: Float) {
        if (style == TransitionStyle.NONE || progress >= 0.22f) return
        val u = DynamicMotionWidgets.easeOutCubic((progress / 0.22f).coerceIn(0f, 1f))
        when (style) {
            TransitionStyle.WHIP_PAN -> canvas.translate((1f - u) * w * 0.65f, 0f)
            TransitionStyle.FLIP_3D -> {
                val sx = (0.15f + 0.85f * u).coerceIn(0.15f, 1f)
                canvas.scale(sx, 1f, w * 0.5f, h * 0.5f)
            }
            TransitionStyle.ZOOM_BURST -> {
                val sc = 1.28f - 0.28f * u
                canvas.scale(sc, sc, w * 0.5f, h * 0.5f)
            }
            TransitionStyle.FLYING_LAYERS -> {
                canvas.translate(0f, (1f - u) * h * 0.22f)
                canvas.rotate((1f - u) * -4.5f, w * 0.5f, h * 0.5f)
            }
            TransitionStyle.NONE -> {}
        }
    }

    /**
     * Numbered Step Cards rendered strictly inside the dedicated textZone RectF.
     */
    private fun drawStepCardsInZone(
        canvas: Canvas, area: RectF, isPortrait: Boolean, tailPointLeft: Boolean,
        slide: MotionSlide, progress: Float, t: Float, beat: Float
    ) {
        val theme = slide.theme
        val headRect = RectF(area.left, area.top, area.right, area.top + area.height() * 0.44f)
        drawSpeechBubbleCard(canvas, headRect, isPortrait, true, slide, progress, t, tailPointLeft)

        val stepsTop = headRect.bottom + 14f
        val stepsAvailH = (area.bottom - stepsTop).coerceAtLeast(100f)
        val gap = 10f
        val rowH = ((stepsAvailH - gap * 2f) / 3f).coerceAtLeast(28f)

        val stepLabels = listOf(
            Triple(slide.stepNumberLabel, slide.statusPillLabel, slide.statusPillColorHex),
            Triple(toBengaliDigits(slide.index + 2), "অফিসে", 0xFFF59E0B.toInt()),
            Triple(toBengaliDigits(slide.index + 3), "বাধ্যতামূলক", 0xFFE63946.toInt())
        )
        val stepTexts = listOf(
            "প্রয়োজনীয় তথ্য ও নম্বর যাচাই করুন",
            "নির্ধারিত ফর্ম সঠিকভাবে পূরণ করুন",
            "চূড়ান্ত নিশ্চিতকরণ মেসেজ সংরক্ষণ করুন"
        )
        val iconEntry = EmojiIconDatabase.findIconByKey(slide.icon3DKey)

        for (i in 0..2) {
            val enterT = ((progress - i * 0.10f) / 0.25f).coerceIn(0f, 1f)
            val eased = 1f - (1f - enterT) * (1f - enterT)
            val shiftX = (1f - eased) * 42f
            val alpha = (eased * 255f).toInt().coerceIn(0, 255)
            val rowTop = stepsTop + i * (rowH + gap)
            val rowRect = RectF(area.left + shiftX, rowTop, area.right + shiftX, rowTop + rowH)

            paint.color = Color.argb((alpha * 0.32f).toInt(), 0, 0, 0)
            rect.set(rowRect.left + 3f, rowRect.top + 5f, rowRect.right + 3f, rowRect.bottom + 5f)
            canvas.drawRoundRect(rect, 18f, 18f, paint)

            paint.color = withAlpha(theme.cardBgHex, alpha)
            canvas.drawRoundRect(rowRect, 18f, 18f, paint)
            strokePaint.color = withAlpha(if (i == 0) theme.accentPrimaryHex else theme.accentSecondaryHex, alpha)
            strokePaint.strokeWidth = 3f
            canvas.drawRoundRect(rowRect, 18f, 18f, strokePaint)

            val badgeR = min(rowH * 0.30f, 26f)
            val badgeCx = rowRect.left + badgeR + 12f
            val badgeCy = rowRect.centerY()
            val (numStr, pillStr, pillColor) = stepLabels[i]
            paint.color = withAlpha(if (i == 0) 0xFF9B1FE8.toInt() else pillColor, alpha)
            canvas.drawCircle(badgeCx, badgeCy, badgeR, paint)
            paint.color = Color.argb(alpha, 255, 255, 255)
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = hindSiliguri ?: Typeface.SANS_SERIF
            paint.isFakeBoldText = true
            paint.textSize = badgeR * 1.05f
            canvas.drawText(numStr, badgeCx, badgeCy + badgeR * 0.35f, paint)

            val tileR = min(rowH * 0.25f, 22f)
            val tileCx = badgeCx + badgeR + tileR + 8f
            if (alpha > 40) {
                PremiumIcons3D.drawIconTile(
                    canvas = canvas,
                    type = if (i == 0) slide.icon3D else iconEntry?.baseIcon ?: slide.icon3D,
                    badgeTopHex = if (i == 0) (iconEntry?.badgeTopHex ?: 0xFFC084FC.toInt()) else pillColor,
                    badgeBottomHex = if (i == 0) (iconEntry?.badgeBottomHex ?: 0xFF7C3AED.toInt()) else 0xFF14112B.toInt(),
                    rimHex = 0xFFFFFFFF.toInt(),
                    cx = tileCx, cy = badgeCy, radius = tileR, timeSec = t + i, beatLevel = beat
                )
            }

            paint.textSize = min(rowH * 0.22f, 18f)
            val pw = (paint.measureText(pillStr) + 22f).coerceAtMost(rowRect.width() * 0.28f)
            val ph = min(rowH * 0.48f, 36f)
            rect.set(rowRect.right - pw - 10f, badgeCy - ph / 2f, rowRect.right - 10f, badgeCy + ph / 2f)
            paint.color = withAlpha(pillColor, alpha)
            canvas.drawRoundRect(rect, ph / 2f, ph / 2f, paint)
            paint.color = Color.argb(alpha, 255, 255, 255)
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(pillStr, rect.centerX(), rect.centerY() + paint.textSize * 0.35f, paint)

            paint.color = withAlpha(theme.inkColorHex, alpha)
            paint.textAlign = Paint.Align.LEFT
            paint.typeface = typefaceFor(slide.fontStyle)
            paint.textSize = min(rowH * 0.25f, 22f)
            val textX = tileCx + tileR + 10f
            val maxTextW = (rect.left - textX - 8f).coerceAtLeast(48f)
            val labelText = android.text.TextUtils.ellipsize(
                stepTexts[i], TextPaint(paint), maxTextW, android.text.TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(labelText, textX, badgeCy + paint.textSize * 0.32f, paint)
        }
    }

    /**
     * Split Comparison & Checklist panels rendered strictly inside the dedicated textZone RectF.
     */
    private fun drawComparisonInZone(
        canvas: Canvas, area: RectF, isPortrait: Boolean, tailPointLeft: Boolean,
        slide: MotionSlide, progress: Float
    ) {
        val theme = slide.theme
        val headRect = RectF(area.left, area.top, area.right, area.top + area.height() * 0.46f)
        drawSpeechBubbleCard(canvas, headRect, isPortrait, true, slide, progress, 0f, tailPointLeft)

        val panelsTop = headRect.bottom + 14f
        val panelsH = (area.bottom - panelsTop).coerceAtLeast(80f)
        val colGap = 12f
        val halfW = (area.width() - colGap) / 2f

        val leftRect = RectF(area.left, panelsTop, area.left + halfW, panelsTop + panelsH)
        drawChecklistBox(
            canvas = canvas, box = leftRect, title = "সঠিক নিয়ম", isPositive = true,
            items = listOf("ক • আসল NID", "খ • সঠিক তথ্য"),
            alpha = (progress * 3f).coerceIn(0f, 1f), themeIsDark = theme.isDark,
            cardBg = theme.cardBgHex, ink = theme.inkColorHex
        )

        val rightRect = RectF(area.left + halfW + colGap, panelsTop, area.right, panelsTop + panelsH)
        drawChecklistBox(
            canvas = canvas, box = rightRect, title = "ভুল / নিষেধ", isPositive = false,
            items = listOf("গ • ভুয়া লিংক", "ঘ • OTP/PIN"),
            alpha = ((progress - 0.12f) * 3f).coerceIn(0f, 1f), themeIsDark = theme.isDark,
            cardBg = theme.cardBgHex, ink = theme.inkColorHex
        )
    }

    private fun drawChecklistBox(
        canvas: Canvas, box: RectF, title: String, isPositive: Boolean,
        items: List<String>, alpha: Float, themeIsDark: Boolean, cardBg: Int, ink: Int
    ) {
        val a = (alpha * 255f).toInt().coerceIn(0, 255)
        val accent = if (isPositive) 0xFF10B981.toInt() else 0xFFE63946.toInt()
        val symbol = if (isPositive) "✔" else "✖"

        paint.color = withAlpha(cardBg, a)
        canvas.drawRoundRect(box, 22f, 22f, paint)
        strokePaint.color = withAlpha(accent, a)
        strokePaint.strokeWidth = 4f
        canvas.drawRoundRect(box, 22f, 22f, strokePaint)

        // Top colored strip
        val hdrH = box.height() * 0.24f
        paint.color = withAlpha(accent, a)
        rect.set(box.left, box.top, box.right, box.top + hdrH)
        canvas.drawRoundRect(rect, 20f, 20f, paint)
        paint.color = Color.argb(a, 255, 255, 255)
        paint.typeface = hindSiliguri ?: Typeface.SANS_SERIF
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = min(hdrH * 0.44f, 26f)
        canvas.drawText("$symbol  $title", box.centerX(), rect.centerY() + paint.textSize * 0.34f, paint)

        // Items with Bengali circular option badges (ক, খ, গ, ঘ)
        items.forEachIndexed { idx, line ->
            val y = box.top + hdrH + (idx + 0.58f) * ((box.height() - hdrH) / items.size)
            paint.color = withAlpha(if (themeIsDark) 0xFF1E293B.toInt() else accent, (a * 0.16f).toInt())
            rect.set(box.left + 12f, y - 24f, box.right - 12f, y + 24f)
            canvas.drawRoundRect(rect, 12f, 12f, paint)
            paint.color = withAlpha(ink, a)
            paint.textAlign = Paint.Align.LEFT
            paint.textSize = min(box.width() * 0.095f, 22f)
            val txt = android.text.TextUtils.ellipsize(line, TextPaint(paint), rect.width() - 24f, android.text.TextUtils.TruncateAt.END).toString()
            canvas.drawText(txt, rect.left + 12f, y + paint.textSize * 0.32f, paint)
        }
    }

    private fun drawFloatingTakaCoins(canvas: Canvas, w: Float, h: Float, t: Float, seed: Int) {
        val count = 7
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        for (i in 0 until count) {
            val x = w * ((i * 0.16f + 0.08f + sin(t * 0.8f + i + seed) * 0.04f) % 1f)
            val y = (h * ((i * 0.19f + t * 0.06f) % 1.08f)) - 30f
            val r = min(w, h) * (0.025f + (i % 3) * 0.008f)
            val spinScaleX = 0.35f + 0.65f * abs(cos(t * 2.5f + i))

            canvas.save()
            canvas.translate(x, y)
            canvas.scale(spinScaleX, 1f)
            paint.color = 0xAAFAC415.toInt()
            canvas.drawCircle(0f, 0f, r, paint)
            strokePaint.color = 0xCCFFFBEB.toInt()
            strokePaint.strokeWidth = 2f
            canvas.drawCircle(0f, 0f, r * 0.85f, strokePaint)
            paint.color = 0xFF78350F.toInt()
            paint.textSize = r * 1.25f
            canvas.drawText("৳", 0f, r * 0.42f, paint)
            canvas.restore()
        }
    }

    private fun drawFloatingConfetti(canvas: Canvas, w: Float, h: Float, t: Float, seed: Int) {
        val colors = intArrayOf(0xFF9B1FE8.toInt(), 0xFF10B981.toInt(), 0xFFF97316.toInt(), 0xFFE63946.toInt(), 0xFFFDE047.toInt())
        for (i in 0 until 16) {
            val x = w * ((i * 0.093f + sin(t * 1.2f + i + seed) * 0.03f) % 1f)
            val y = (h * ((i * 0.13f + t * 0.08f) % 1.05f)) - 15f
            canvas.save()
            canvas.translate(x, y)
            canvas.rotate(t * 70f + i * 35f)
            paint.color = withAlpha(colors[i % colors.size], 190)
            rect.set(-7f, -4f, 7f, 4f)
            canvas.drawRoundRect(rect, 2f, 2f, paint)
            canvas.restore()
        }
    }

    /**
     * Splits slide text into 2–4 natural phrases/clauses WITHOUT ever breaking Bengali conjuncts!
     */
    private fun splitIntoPhraseBoxes(rawText: String): List<String> {
        val cleaned = rawText.trim().ifBlank { "স্ক্রিপ্ট বক্সে লেখা পেস্ট করে শুরু করুন।" }
        val clauseParts = cleaned
            .split(Regex("(?<=[।!?,;—\\n])|\\s+এবং\\s+|\\s+কিন্তু\\s+|\\s+অথবা\\s+"))
            .map { it.trim().trimEnd(',', ';') }
            .filter { it.isNotEmpty() }

        if (clauseParts.size in 2..4) return clauseParts
        if (clauseParts.size > 4) {
            val merged = mutableListOf<String>()
            val step = (clauseParts.size + 3) / 4
            var i = 0
            while (i < clauseParts.size) {
                merged.add(clauseParts.subList(i, (i + step).coerceAtMost(clauseParts.size)).joinToString(" "))
                i += step
            }
            return merged.take(4)
        }

        // Single sentence without punctuation: split cleanly by intact words into 2–3 vibrant boxes
        val words = cleaned.split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.size <= 3) return listOf(cleaned)
        val bucketCount = when {
            words.size >= 10 -> 3
            words.size >= 4 -> 2
            else -> 1
        }
        val perBucket = (words.size + bucketCount - 1) / bucketCount
        return words.chunked(perBucket).map { it.joinToString(" ") }.take(4)
    }

    private fun drawSpeechBubbleCard(
        canvas: Canvas, cardRect: RectF, isPortrait: Boolean,
        hasCharacter: Boolean, slide: MotionSlide, progress: Float, t: Float = 0f,
        tailPointLeft: Boolean = true
    ) {
        val phrases = FactCheckEngine.splitPhrasesForVerdict(slide.text)
        val phraseVerdicts = FactCheckEngine.detectPhraseVerdicts(phrases, slide.factCheckOverride)
        val count = phrases.size.coerceAtLeast(1)
        val gap = if (isPortrait) 16f else 12f
        val totalGap = gap * (count - 1)
        val boxH = ((cardRect.height() - totalGap) / count).coerceAtLeast(46f)

        // Alternating bright, high-contrast colors per box
        val brightTextPalette = intArrayOf(
            0xFFFFE600.toInt(), // Bright Yellow
            0xFFFFFFFF.toInt(), // Pure White
            0xFF0F172A.toInt(), // Crisp Dark Ink on White/Cream newspaper cutout
            0xFF7CFF00.toInt()  // Neon Lime
        )
        val brightHighlightBg = intArrayOf(
            0xFF00F5FF.toInt(), // Electric Cyan
            0xFFFFE600.toInt(), // Bright Yellow
            0xFFFF6B35.toInt(), // Bright Coral/Orange
            0xFF7CFF00.toInt()  // Neon Lime
        )
        val brightHighlightFg = intArrayOf(
            0xFF082F49.toInt(),
            0xFF0F172A.toInt(),
            0xFFFFFFFF.toInt(),
            0xFF052E16.toInt()
        )
        val calloutIcons = listOf("✔", "★", "➜", "⚡")

        val tf = typefaceFor(slide.fontStyle)

        phrases.forEachIndexed { idx, phrase ->
            val topY = cardRect.top + idx * (boxH + gap)
            val bottomY = (topY + boxH).coerceAtMost(cardRect.bottom)
            // Subtle dynamic horizontal stagger for lively editorial layout
            val insetL = if (idx % 2 == 1 && count >= 2) cardRect.width() * 0.03f else 0f
            val insetR = if (idx % 2 == 0 && count >= 2) cardRect.width() * 0.03f else 0f
            val bRect = RectF(cardRect.left + insetL, topY, cardRect.right - insetR, bottomY)

            // Sequential staggered entrance per box (baseline visible from frame 0!)
            val staggerDelay = idx * 0.13f
            val rawEnter = ((progress - staggerDelay) / 0.28f).coerceIn(0f, 1f)
            val eased = DynamicMotionWidgets.easeOutCubic(rawEnter)
            val bounce = DynamicMotionWidgets.easeOutBack(rawEnter)
            val alpha = (205 + (eased * 50f).toInt()).coerceIn(205, 255)

            var tx = 0f
            var ty = 0f
            var sx = 1f
            var sy = 1f
            val enterMode = (idx + slide.index) % 4
            when (enterMode) {
                0 -> tx = -(1f - eased) * bRect.width() * 0.30f           // slideInLeft
                1 -> tx = (1f - eased) * bRect.width() * 0.30f            // slideInRight
                2 -> {                                                     // popUp
                    ty = (1f - eased) * bRect.height() * 0.28f
                    val sc = 0.84f + 0.16f * bounce
                    sx = sc; sy = sc
                }
                else -> {                                                  // flipIn
                    sx = (0.35f + 0.65f * eased).coerceIn(0.35f, 1f)
                    sy = 0.90f + 0.10f * bounce
                }
            }

            canvas.save()
            canvas.translate(tx, ty)
            canvas.scale(sx, sy, bRect.centerX(), bRect.centerY())

            val designIdx = (idx + slide.index) % 4
            val corner = (min(bRect.height() * 0.28f, 26f))

            // Optional speech-bubble tail pointing horizontally toward the adjacent character
            if (idx == 0 && hasCharacter && slide.theme.isSpeechBubble) {
                path.reset()
                val tipY = bRect.centerY()
                if (tailPointLeft) {
                    path.moveTo(bRect.left + 4f, tipY - 16f)
                    path.lineTo(bRect.left - 18f, tipY)
                    path.lineTo(bRect.left + 4f, tipY + 16f)
                } else {
                    path.moveTo(bRect.right - 4f, tipY - 16f)
                    path.lineTo(bRect.right + 18f, tipY)
                    path.lineTo(bRect.right - 4f, tipY + 16f)
                }
                path.close()
                paint.color = withAlpha(0xFF0F172A.toInt(), alpha)
                canvas.drawPath(path, paint)
                strokePaint.color = withAlpha(0xFF00F5FF.toInt(), alpha)
                strokePaint.strokeWidth = 3.5f
                canvas.drawPath(path, strokePaint)
            }

            // Draw 1 of 4 distinct designer box styles
            var contentLeftPad = bRect.width() * 0.055f
            val contentRightPad = bRect.width() * 0.045f
            when (designIdx) {
                0 -> {
                    // Box Design 1: Neon-bordered dark glass pill box with glowing drop shadow
                    paint.color = Color.argb((alpha * 0.42f).toInt(), 0, 245, 255)
                    rect.set(bRect.left + 3f, bRect.top + 6f, bRect.right + 3f, bRect.bottom + 8f)
                    canvas.drawRoundRect(rect, corner, corner, paint)
                    paint.shader = LinearGradient(
                        bRect.left, bRect.top, bRect.right, bRect.bottom,
                        intArrayOf(withAlpha(0xFF0B1120.toInt(), 240), withAlpha(0xFF1E1B4B.toInt(), 238)),
                        null, Shader.TileMode.CLAMP
                    )
                    canvas.drawRoundRect(bRect, corner, corner, paint)
                    paint.shader = null
                    strokePaint.color = withAlpha(0xFF00F5FF.toInt(), alpha)
                    strokePaint.strokeWidth = 4.5f
                    canvas.drawRoundRect(bRect, corner, corner, strokePaint)
                }
                1 -> {
                    // Box Design 2: Solid bright gradient banner card (Cyan/Blue or Purple/Magenta)
                    paint.color = Color.argb((alpha * 0.36f).toInt(), 15, 23, 42)
                    rect.set(bRect.left + 6f, bRect.top + 9f, bRect.right + 6f, bRect.bottom + 9f)
                    canvas.drawRoundRect(rect, corner, corner, paint)
                    val gColors = if ((idx + slide.index) % 2 == 0) {
                        intArrayOf(withAlpha(0xFF0284C7.toInt(), alpha), withAlpha(0xFF2563EB.toInt(), alpha))
                    } else {
                        intArrayOf(withAlpha(0xFF9333EA.toInt(), alpha), withAlpha(0xFFDB2777.toInt(), alpha))
                    }
                    paint.shader = LinearGradient(bRect.left, bRect.top, bRect.right, bRect.bottom, gColors, null, Shader.TileMode.CLAMP)
                    canvas.drawRoundRect(bRect, corner * 0.85f, corner * 0.85f, paint)
                    paint.shader = null
                    strokePaint.color = withAlpha(0xFFFFE600.toInt(), 230)
                    strokePaint.strokeWidth = 3.5f
                    canvas.drawRoundRect(bRect, corner * 0.85f, corner * 0.85f, strokePaint)
                }
                2 -> {
                    // Box Design 3: Crisp white/cream newspaper-style cutout card with colored accent bar
                    paint.color = Color.argb((alpha * 0.38f).toInt(), 0, 0, 0)
                    rect.set(bRect.left + 6f, bRect.top + 8f, bRect.right + 6f, bRect.bottom + 8f)
                    canvas.drawRoundRect(rect, corner * 0.55f, corner * 0.55f, paint)
                    paint.color = withAlpha(0xFFFFFBEB.toInt(), alpha)
                    canvas.drawRoundRect(bRect, corner * 0.55f, corner * 0.55f, paint)
                    // Bold left coral/orange editorial stripe
                    paint.color = withAlpha(0xFFFF6B35.toInt(), alpha)
                    rect.set(bRect.left, bRect.top, bRect.left + 16f, bRect.bottom)
                    canvas.drawRoundRect(rect, 10f, 10f, paint)
                    // Top thin cyan news rule
                    paint.color = withAlpha(0xFF0284C7.toInt(), alpha)
                    canvas.drawRect(bRect.left + 16f, bRect.top, bRect.right - 12f, bRect.top + 6f, paint)
                    strokePaint.color = withAlpha(0xFF0F172A.toInt(), 220)
                    strokePaint.strokeWidth = 3.5f
                    canvas.drawRoundRect(bRect, corner * 0.55f, corner * 0.55f, strokePaint)
                    contentLeftPad = bRect.width() * 0.068f
                }
                else -> {
                    // Box Design 4: Floating badge/callout box with animated checkmark/star/arrow icon
                    paint.color = Color.argb((alpha * 0.40f).toInt(), 124, 255, 0)
                    rect.set(bRect.left + 3f, bRect.top + 6f, bRect.right + 3f, bRect.bottom + 7f)
                    canvas.drawRoundRect(rect, corner, corner, paint)
                    paint.shader = LinearGradient(
                        bRect.left, bRect.top, bRect.right, bRect.bottom,
                        intArrayOf(withAlpha(0xFF052E16.toInt(), 242), withAlpha(0xFF065F46.toInt(), 242)),
                        null, Shader.TileMode.CLAMP
                    )
                    canvas.drawRoundRect(bRect, corner, corner, paint)
                    paint.shader = null
                    strokePaint.color = withAlpha(0xFF7CFF00.toInt(), alpha)
                    strokePaint.strokeWidth = 4f
                    canvas.drawRoundRect(bRect, corner, corner, strokePaint)

                    val badgeR = min(bRect.height() * 0.30f, 26f)
                    val bcx = bRect.left + badgeR + 18f
                    val bcy = bRect.centerY()
                    val iconPulse = 1f + 0.12f * sin(t * 7f + idx)
                    canvas.save()
                    canvas.scale(iconPulse, iconPulse, bcx, bcy)
                    paint.color = 0xFFFFE600.toInt()
                    canvas.drawCircle(bcx, bcy, badgeR, paint)
                    paint.color = 0xFF0F172A.toInt()
                    paint.typeface = Typeface.DEFAULT_BOLD
                    paint.textAlign = Paint.Align.CENTER
                    paint.textSize = badgeR * 1.15f
                    canvas.drawText(calloutIcons[idx % calloutIcons.size], bcx, bcy + badgeR * 0.38f, paint)
                    canvas.restore()
                    contentLeftPad = (badgeR * 2f + 30f).coerceAtLeast(bRect.width() * 0.10f)
                }
            }

            // Automatic Right/Wrong Fact-Check Visual Styling (Red Warning #FF2A2A / Emerald #00E676)
            val verdict = phraseVerdicts.getOrElse(idx) { VerdictType.NONE }
            val hasVerdictBorder = verdict != VerdictType.NONE
            if (hasVerdictBorder) {
                val isRight = verdict == VerdictType.RIGHT
                val vColor = if (isRight) 0xFF00E676.toInt() else 0xFFFF2A2A.toInt()
                val vTint = if (isRight) Color.argb(46, 0, 230, 118) else Color.argb(54, 255, 42, 42)
                paint.shader = null
                paint.color = vTint
                canvas.drawRoundRect(bRect, corner, corner, paint)

                val glowPulse = 0.65f + 0.35f * sin(t * (if (isRight) 5.5f else 9.0f) + idx)
                strokePaint.color = withAlpha(vColor, (170 + glowPulse * 85).toInt())
                strokePaint.strokeWidth = 6.5f + glowPulse * 2.5f
                canvas.drawRoundRect(bRect, corner, corner, strokePaint)

                // Crisp status tag pill ("সঠিক / যাচাইকৃত" or "ভুল / নিষেধ")
                val tagText = if (isRight) "সঠিক / যাচাইকৃত" else "ভুল / নিষেধ"
                paint.typeface = hindSiliguri ?: Typeface.SANS_SERIF
                paint.isFakeBoldText = true
                paint.textSize = (bRect.height() * 0.14f).coerceIn(11f, 17f)
                val tw = paint.measureText(tagText) + 20f
                val th = paint.textSize * 1.65f
                val tagTop = if (idx == 0) bRect.top + 5f else bRect.top - th * 0.34f
                val tRect = RectF(bRect.left + 14f, tagTop, bRect.left + 14f + tw, tagTop + th)
                paint.color = if (isRight) 0xFF00A854.toInt() else 0xFFE51919.toInt()
                canvas.drawRoundRect(tRect, th * 0.5f, th * 0.5f, paint)
                paint.color = Color.WHITE
                paint.textAlign = Paint.Align.CENTER
                canvas.drawText(tagText, tRect.centerX(), tRect.centerY() + paint.textSize * 0.34f, paint)
            }

            // Build intact HarfBuzz Spannable with alternating bright keyword highlight pills
            val spannable = SpannableString(phrase)
            val lowerPhrase = phrase.lowercase()
            slide.highlightedKeywords.forEachIndexed { kwIdx, kw ->
                if (kw.isBlank()) return@forEachIndexed
                val lowerKw = kw.lowercase()
                var start = 0
                val pIdx = (kwIdx + idx) % brightHighlightBg.size
                val bg = withAlpha(brightHighlightBg[pIdx], alpha)
                val fg = withAlpha(brightHighlightFg[pIdx], alpha)
                while (start < lowerPhrase.length) {
                    val found = lowerPhrase.indexOf(lowerKw, start)
                    if (found < 0) break
                    val end = (found + lowerKw.length).coerceAtMost(phrase.length)
                    spannable.setSpan(BackgroundColorSpan(bg), found, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    spannable.setSpan(ForegroundColorSpan(fg), found, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    spannable.setSpan(StyleSpan(Typeface.BOLD), found, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    start = end
                }
            }

            val badgeReserve = if (hasVerdictBorder) min(bRect.height() * 0.42f, 44f) else 0f
            val availW = (bRect.width() - contentLeftPad - contentRightPad - badgeReserve).toInt().coerceAtLeast(80)
            val availH = (bRect.height() - 22f).coerceAtLeast(28f)
            headlinePaint.typeface = tf
            headlinePaint.color = withAlpha(brightTextPalette[designIdx], alpha)
            headlinePaint.isFakeBoldText = true

            var fontSize = min(availH * 0.44f, if (isPortrait) bRect.width() * 0.088f else bRect.width() * 0.070f)
            val minFontSize = (fontSize * 0.48f).coerceAtLeast(18f)
            var layout: StaticLayout
            while (true) {
                headlinePaint.textSize = fontSize
                layout = StaticLayout.Builder.obtain(spannable, 0, spannable.length, headlinePaint, availW)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(fontSize * 0.14f, 1.0f)
                    .setIncludePad(false)
                    .build()
                if (layout.height <= availH || fontSize <= minFontSize) break
                fontSize -= 2f
            }

            val ox = bRect.left + contentLeftPad
            val oy = bRect.top + ((bRect.height() - layout.height) * 0.5f).coerceAtLeast(8f)

            // Apply optional pen-write clip reveal sequentially across phrase boxes
            val boxLocalProgress = ((progress - idx * (0.72f / count)) / (0.80f / count)).coerceIn(0.25f, 1f)
            if (slide.textReveal == TextRevealStyle.PEN_WRITE && count <= 2 && idx == 0) {
                drawPenWriteReveal(canvas, layout, ox, oy, availW.toFloat(), boxLocalProgress)
            } else {
                canvas.save()
                canvas.translate(ox, oy)
                layout.draw(canvas)
                canvas.restore()
            }

            // Crisp animated Right (✅) / Wrong (❌) badge on right edge of phrase box
            if (hasVerdictBorder) {
                val badgeR = min(bRect.height() * 0.24f, 25f) * DynamicMotionWidgets.easeOutBack(rawEnter.coerceAtLeast(0.25f))
                val bcx = bRect.right - badgeR - 14f
                val bcy = bRect.centerY()
                SocialBrandIcons.drawVerdictBadge(
                    canvas = canvas,
                    cx = bcx,
                    cy = bcy,
                    r = badgeR,
                    isRight = verdict == VerdictType.RIGHT,
                    progress = rawEnter,
                    t = t
                )
            }

            canvas.restore()
        }

        // Dynamic highlight mark only if per-phrase badges didn't already draw CHECK/CROSS
        if (phraseVerdicts.none { it != VerdictType.NONE }) {
            DynamicMotionWidgets.drawBoxHighlightMark(canvas, cardRect, slide.highlightBoxMark, progress, t)
        }
    }

    private fun drawPenWriteReveal(
        canvas: Canvas, layout: StaticLayout,
        originX: Float, originY: Float, availWidth: Float, progress: Float
    ) {
        val lineCount = layout.lineCount
        if (lineCount <= 0) return

        val writeT = (progress / 0.80f).coerceIn(0f, 1f)
        val totalScaled = writeT * lineCount
        val activeLineIdx = totalScaled.toInt().coerceIn(0, lineCount - 1)
        val activeLineFrac = (totalScaled - activeLineIdx).coerceIn(0f, 1f)

        var penTipX = originX
        var penTipY = originY
        val showPen = writeT < 0.995f

        for (i in 0 until lineCount) {
            val lineTop = layout.getLineTop(i).toFloat()
            val lineBottom = layout.getLineBottom(i).toFloat() + 10f
            val lineLeft = layout.getLineLeft(i).coerceAtLeast(0f)
            val lineRight = layout.getLineRight(i).coerceAtMost(availWidth)

            canvas.save()
            canvas.translate(originX, originY)
            when {
                i < activeLineIdx || !showPen -> {
                    canvas.clipRect(0f, lineTop - 8f, availWidth + 12f, lineBottom)
                    layout.draw(canvas)
                }
                i == activeLineIdx -> {
                    val clipRight = lineLeft + (lineRight - lineLeft) * activeLineFrac
                    canvas.clipRect(0f, lineTop - 8f, clipRight + 2f, lineBottom)
                    layout.draw(canvas)
                    penTipX = originX + clipRight
                    penTipY = originY + layout.getLineBaseline(i).toFloat() - 2f
                }
            }
            canvas.restore()
        }

        if (showPen) {
            val penScale = (availWidth / 490f).coerceIn(0.65f, 1.15f)
            PremiumIcons3D.drawStylusPen(canvas, penTipX, penTipY, penScale)
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
