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
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.Animation3DStyle
import com.example.data.CardBoxStyle
import com.example.data.CameraFraming
import com.example.data.CardEntranceStyle
import com.example.data.CastMode
import com.example.data.CharacterPose
import com.example.data.CharacterScene
import com.example.data.EmojiIconDatabase
import com.example.data.FactCheckEngine
import com.example.data.InteractionMode
import com.example.data.MotionSlide
import com.example.data.ScenePositioning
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
    private val creatorDeskHost = CreatorDeskHostRenderer(context)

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
        showCharacters: Boolean = true,
        showDualSocialCta: Boolean = true,
        showDesignGraphics: Boolean = true,
        showCreatorDeskHost: Boolean = true
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val isPortrait = h >= w
        val clampedProgress = slideProgress.coerceIn(0f, 1f)
        val tf = typefaceFor(slide.fontStyle)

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

        // Top floating promo buttons ('ঘরে বসে' & blue Facebook button) stay removed.
        // Reserve clean bottom zone for the Dual Social CTA buttons (YouTube Subscribe | Facebook Follow).
        val padX = w * 0.042f
        val stageTop = if (isPortrait) h * 0.055f else h * 0.072f
        val ctaBarH = if (isPortrait) h * 0.056f else h * 0.088f
        val ctaBottomMargin = if (isPortrait) h * 0.028f else h * 0.036f
        val ctaCenterY = h - ctaBottomMargin - ctaBarH * 0.5f
        val seqPromptH = if (showDualSocialCta) (if (isPortrait) h * 0.036f else h * 0.058f).coerceIn(22f, 40f) else 0f
        val seqPromptCenterY = ctaCenterY - ctaBarH * 0.5f - seqPromptH * 0.5f - 8f
        val stageBottom = if (showDualSocialCta) {
            seqPromptCenterY - seqPromptH * 0.5f - (if (isPortrait) 10f else 8f)
        } else {
            if (isPortrait) h * 0.935f else h * 0.915f
        }
        val stageRight = w - padX
        // Anchor the creator desk flush to the very bottom-left corner (right down to the dual CTA bar
        // or the bottom edge of the frame when CTA is turned off).
        val hostBottomY = if (showDualSocialCta) ctaCenterY - ctaBarH * 0.5f - 2f else h
        val hostBounds = if (showCreatorDeskHost) {
            creatorDeskHost.getHostBounds(w, h, hostBottomY, isPortrait)
        } else {
            null
        }
        // On Landscape (16:9), reserve the entire left column for the Tech-Creator Host Desk so all
        // scripts, scenes, vehicles, docs, portals & icons stay 100% crisp on the right side.
        val stageLeft = if (!isPortrait && hostBounds != null) {
            (hostBounds.right + w * 0.012f).coerceAtMost(w * 0.36f)
        } else {
            padX
        }
        val portraitBottomLeft = if (isPortrait && hostBounds != null) {
            (hostBounds.right + w * 0.012f).coerceAtMost(w * 0.50f)
        } else {
            padX
        }
        val stageW = (stageRight - stageLeft).coerceAtLeast(200f)
        val stageH = (stageBottom - stageTop).coerceAtLeast(200f)

        val activeBrandLogoKey = slide.brandLogoKey.ifBlank {
            slide.socialPlatformKey.ifBlank { slide.paymentBrandKey }
        }

        val shouldDrawCharacters = showCharacters && slide.characterScene != CharacterScene.NONE
        if (!shouldDrawCharacters) {
            if (showDesignGraphics) {
                // Hero visual strip + text cards when no character is selected
                val visualH = if (isPortrait) stageH * 0.30f else stageH * 0.42f
                val visualRect = RectF(stageLeft, stageTop, stageRight, stageTop + visualH)
                val dialogueLeft = if (isPortrait && hostBounds != null) portraitBottomLeft else stageLeft
                val dialogueRect = RectF(dialogueLeft, visualRect.bottom + 14f, stageRight, stageBottom)
                drawHeroGraphicsStrip(canvas, visualRect, slide, tf, clampedProgress, globalTimeSec, beatLevel)
                canvas.save()
                canvas.clipRect(dialogueRect)
                renderTextZone(
                    canvas = canvas, zone = dialogueRect, isPortrait = isPortrait,
                    tailPointLeft = true, slide = slide,
                    progress = clampedProgress, t = globalTimeSec, beat = beatLevel
                )
                canvas.restore()
            } else {
                val baseLeft = if (isPortrait && hostBounds != null) portraitBottomLeft else stageLeft
                val availW = (stageRight - baseLeft).coerceAtLeast(200f)
                val contentW = (availW * if (isPortrait) 0.98f else 0.88f).coerceAtLeast(200f)
                val contentLeft = baseLeft + (availW - contentW) * 0.5f
                val contentZone = RectF(contentLeft, stageTop, contentLeft + contentW, stageBottom)
                renderTextWithOptionalBrandLogo(
                    canvas = canvas,
                    zone = contentZone,
                    brandKey = activeBrandLogoKey,
                    isPortrait = isPortrait,
                    tailPointLeft = true,
                    hasCharacter = false,
                    slide = slide,
                    progress = clampedProgress,
                    t = globalTimeSec,
                    beat = beatLevel
                )
            }
        } else {
            // Alternating zero-overlap split layout (Character stage + Dialogue cards)
            val charFirst = slide.index % 2 == 0
            val splitGap = if (isPortrait) 14f else 20f
            val charRect: RectF
            val dialogueRect: RectF
            if (isPortrait) {
                val charH = if (hostBounds != null && charFirst) stageH * 0.42f else stageH * 0.45f
                if (charFirst) {
                    charRect = RectF(stageLeft, stageTop, stageRight, stageTop + charH)
                    dialogueRect = RectF(portraitBottomLeft, charRect.bottom + splitGap, stageRight, stageBottom)
                } else {
                    val txtH = stageH - charH - splitGap
                    dialogueRect = RectF(stageLeft, stageTop, stageRight, stageTop + txtH)
                    charRect = RectF(portraitBottomLeft, dialogueRect.bottom + splitGap, stageRight, stageBottom)
                }
            } else {
                val charW = stageW * 0.48f
                if (charFirst) {
                    charRect = RectF(stageLeft, stageTop, stageLeft + charW, stageBottom)
                    dialogueRect = RectF(charRect.right + splitGap, stageTop, stageRight, stageBottom)
                } else {
                    val txtW = stageW - charW - splitGap
                    dialogueRect = RectF(stageLeft, stageTop, stageLeft + txtW, stageBottom)
                    charRect = RectF(dialogueRect.right + splitGap, stageTop, stageRight, stageBottom)
                }
            }

            // Detect contextual Shop/Market, BRTA/Govt scenes, Portal UI, Fee Charts, Dalal warning & Phone-Call cues
            val fullContext = "${slide.text} ${slide.settingDetails}"
            val detectedShop = ShopMarketPainter.detectShopType(fullContext)
            val detectedGovtScene = BrtaOfficeAndTestFieldPainter.detectGovtScene(fullContext)
            val detectedFee = GovtFeeChartRenderer.detectFeeChartType(fullContext)
            val detectedPortal = GovtPortalUiRenderer.detectPortalMode(fullContext)
            val detectedDoc = BrtaOfficeAndTestFieldPainter.detectDocumentCard(fullContext)
            val detectedTemplate = BangladeshOriginalTemplateRenderer.matchTemplate(fullContext)
            val isDalalAlert = BrtaOfficeAndTestFieldPainter.detectDalalWarning(fullContext)
            val isPhoneCall = isPhoneCallSlide(slide)

            when {
                detectedGovtScene != null -> {
                    BrtaOfficeAndTestFieldPainter.drawGovtSceneLayer(canvas, charRect, detectedGovtScene, fullContext, tf, globalTimeSec, beatLevel)
                }
                detectedShop != null -> {
                    ShopMarketPainter.drawShopBackdropLayer(canvas, charRect, detectedShop, tf, globalTimeSec, beatLevel)
                }
                detectedTemplate != null -> {
                    BangladeshOriginalTemplateRenderer.drawSceneAtmosphere(canvas, charRect, detectedTemplate, globalTimeSec)
                }
            }

            // Render FULL cast preset (CROWD_RALLY / GROUP_3 / SOLO / DIALOGUE_2) blended with script-driven positioning!
            val hasMultiList = slide.charactersList.size >= 2 || slide.targetListenersList.isNotEmpty()
            when {
                slide.castMode == CastMode.CROWD_RALLY -> {
                    CrowdStageRenderer.drawCrowdScene(canvas, charRect, slide, globalTimeSec, beatLevel)
                }
                slide.castMode == CastMode.GROUP_3 -> {
                    when {
                        slide.positioning == ScenePositioning.SEATED_MEETING ||
                            slide.positioning == ScenePositioning.GROUP_CIRCLE ||
                            slide.interactionMode == InteractionMode.ONE_TO_MANY -> {
                            ScenePositioningRenderer.drawPositionedScene(
                                canvas, charRect, slide, globalTimeSec, beatLevel, clampedProgress,
                                onPhoneCall = isPhoneCall, drawAwning = detectedShop == null && detectedGovtScene == null
                            )
                        }
                        else -> {
                            CrowdStageRenderer.drawGroup3Scene(
                                canvas, charRect, slide, clampedProgress, globalTimeSec, beatLevel
                            )
                        }
                    }
                }
                slide.castMode == CastMode.SOLO && !hasMultiList -> {
                    if (slide.positioning == ScenePositioning.STANDING_FRONT_OF_SHOP) {
                        ScenePositioningRenderer.drawPositionedScene(
                            canvas, charRect, slide, globalTimeSec, beatLevel, clampedProgress,
                            onPhoneCall = isPhoneCall, drawAwning = detectedShop == null && detectedGovtScene == null
                        )
                    } else {
                        drawSoloCharacterInZone(canvas, charRect, slide, globalTimeSec, beatLevel, onPhoneCall = isPhoneCall)
                    }
                }
                else -> {
                    ScenePositioningRenderer.drawPositionedScene(
                        canvas = canvas,
                        stageZone = charRect,
                        slide = slide,
                        t = globalTimeSec,
                        beat = beatLevel,
                        progress = clampedProgress,
                        onPhoneCall = isPhoneCall,
                        drawAwning = detectedShop == null && detectedGovtScene == null
                    )
                }
            }

            if (detectedShop != null && detectedGovtScene == null) {
                ShopMarketPainter.drawShopCounterOverlay(canvas, charRect, detectedShop)
            }

            // Priority overlay inside Visual Zone (never overlaps text boxes!):
            // Taka Notes/Coins, Original Vehicles, Official Portals/Institutions/Banks/Shops/Markets/Roads/Houses/Areas,
            // 42-Document Original Designs, Fee Breakdown Card, Vector Illustration, Live Portal UI, or Phone Call UI
            val detectedTakaNote = BangladeshTakaNotesRenderer.matchNote(fullContext)
            val detectedVehicle = BangladeshVehiclesRenderer.matchVehicle(fullContext)
            val detectedDocLib = BangladeshDocumentLibrary.matchDocument(fullContext)
            val hasExplicitFee = BangladeshDocumentLibrary.hasExplicitFeeIntent(fullContext)
            val hasExplicitDomain = fullContext.lowercase().let { it.contains(".gov.bd") || it.contains(".org.bd") || it.contains(".com.bd") || it.contains("mygov.bd") }
            val preferTemplateOverDoc = hasExplicitDomain || detectedDocLib == null
            val detectedVector = BrtaVectorIllustrationEngine.matchBestIllustration(fullContext)
            val preferVectorOverPortal = detectedPortal == null ||
                (detectedVector != null && (
                    detectedVector.kind == BrtaVectorIllustrationEngine.IllustrationKind.LEARNER_L_SIGN ||
                        detectedVector.kind == BrtaVectorIllustrationEngine.IllustrationKind.DALAL_PROHIBITION ||
                        detectedVector.kind == BrtaVectorIllustrationEngine.IllustrationKind.SELF_SERVICE_HOME ||
                        detectedVector.kind == BrtaVectorIllustrationEngine.IllustrationKind.DOC_MEDICAL ||
                        detectedVector.kind == BrtaVectorIllustrationEngine.IllustrationKind.DOC_UTILITY_BILL ||
                        detectedVector.kind == BrtaVectorIllustrationEngine.IllustrationKind.DOC_ACADEMIC_CERT ||
                        detectedVector.kind == BrtaVectorIllustrationEngine.IllustrationKind.DOC_PASSPORT_PHOTO ||
                        detectedVector.kind == BrtaVectorIllustrationEngine.IllustrationKind.AGE_BADGE_18_21 ||
                        detectedVector.kind == BrtaVectorIllustrationEngine.IllustrationKind.HEALTH_PULSE ||
                        detectedVector.kind == BrtaVectorIllustrationEngine.IllustrationKind.EPISODE_SERIES_BADGE ||
                        detectedVector.kind == BrtaVectorIllustrationEngine.IllustrationKind.ROAD_VEHICLE_ANIM
                    ))
            val hasGovtOverlay = detectedTakaNote != null || detectedVehicle != null || detectedTemplate != null || detectedDocLib != null || detectedFee != null || detectedPortal != null || detectedDoc != null || detectedVector != null
            canvas.save()
            canvas.clipRect(charRect)
            when {
                detectedFee != null && hasExplicitFee -> {
                    val fw = (charRect.width() * 0.56f).coerceIn(155f, 300f)
                    val fh = (charRect.height() * 0.52f).coerceIn(100f, 185f)
                    val feeRect = RectF(charRect.right - fw - 8f, charRect.top + 10f, charRect.right - 8f, charRect.top + 10f + fh)
                    GovtFeeChartRenderer.drawFeeCard(canvas, feeRect, detectedFee, tf, clampedProgress, globalTimeSec)
                }
                detectedTakaNote != null && !isPhoneCall -> {
                    val nw = (charRect.width() * 0.58f).coerceIn(160f, 320f)
                    val nh = (charRect.height() * 0.44f).coerceIn(100f, 178f)
                    val noteRect = RectF(charRect.right - nw - 8f, charRect.top + 12f, charRect.right - 8f, charRect.top + 12f + nh)
                    BangladeshTakaNotesRenderer.drawTakaCard(canvas, noteRect, detectedTakaNote, tf, clampedProgress, globalTimeSec)
                }
                detectedVehicle != null && !isPhoneCall -> {
                    val vw = (charRect.width() * 0.59f).coerceIn(164f, 324f)
                    val vh = (charRect.height() * 0.54f).coerceIn(112f, 204f)
                    val vRect = RectF(charRect.right - vw - 8f, charRect.top + 10f, charRect.right - 8f, charRect.top + 10f + vh)
                    BangladeshVehiclesRenderer.drawVehicleCard(canvas, vRect, detectedVehicle, tf, clampedProgress, globalTimeSec)
                }
                detectedTemplate != null && preferTemplateOverDoc && !isPhoneCall -> {
                    val tw = (charRect.width() * 0.58f).coerceIn(160f, 320f)
                    val th = (charRect.height() * 0.54f).coerceIn(112f, 200f)
                    val tplRect = RectF(charRect.right - tw - 8f, charRect.top + 10f, charRect.right - 8f, charRect.top + 10f + th)
                    BangladeshOriginalTemplateRenderer.drawTemplateCard(canvas, tplRect, detectedTemplate, tf, clampedProgress, globalTimeSec)
                }
                detectedDocLib != null && !isPhoneCall -> {
                    val dw = (charRect.width() * 0.57f).coerceIn(158f, 312f)
                    val dh = (charRect.height() * 0.52f).coerceIn(108f, 192f)
                    val docRect = RectF(charRect.right - dw - 8f, charRect.top + 10f, charRect.right - 8f, charRect.top + 10f + dh)
                    BangladeshDocumentLibrary.drawDocumentSlide(canvas, docRect, detectedDocLib, tf, clampedProgress, globalTimeSec)
                }
                detectedTemplate != null && !isPhoneCall -> {
                    val tw = (charRect.width() * 0.58f).coerceIn(160f, 320f)
                    val th = (charRect.height() * 0.54f).coerceIn(112f, 200f)
                    val tplRect = RectF(charRect.right - tw - 8f, charRect.top + 10f, charRect.right - 8f, charRect.top + 10f + th)
                    BangladeshOriginalTemplateRenderer.drawTemplateCard(canvas, tplRect, detectedTemplate, tf, clampedProgress, globalTimeSec)
                }
                detectedFee != null -> {
                    val fw = (charRect.width() * 0.56f).coerceIn(155f, 300f)
                    val fh = (charRect.height() * 0.52f).coerceIn(100f, 185f)
                    val feeRect = RectF(charRect.right - fw - 8f, charRect.top + 10f, charRect.right - 8f, charRect.top + 10f + fh)
                    GovtFeeChartRenderer.drawFeeCard(canvas, feeRect, detectedFee, tf, clampedProgress, globalTimeSec)
                }
                detectedVector != null && preferVectorOverPortal && !isPhoneCall -> {
                    val vw = (charRect.width() * 0.52f).coerceIn(145f, 270f)
                    val vh = (charRect.height() * 0.48f).coerceIn(96f, 170f)
                    val vecRect = RectF(charRect.right - vw - 8f, charRect.top + 10f, charRect.right - 8f, charRect.top + 10f + vh)
                    BrtaVectorIllustrationEngine.drawIllustration(canvas, vecRect, detectedVector, tf, clampedProgress, globalTimeSec, beatLevel)
                }
                detectedPortal != null && !isPhoneCall -> {
                    val pw = (charRect.width() * 0.56f).coerceIn(155f, 295f)
                    val ph = (charRect.height() * 0.52f).coerceIn(98f, 180f)
                    val portalRect = RectF(charRect.right - pw - 8f, charRect.top + 10f, charRect.right - 8f, charRect.top + 10f + ph)
                    GovtPortalUiRenderer.drawPortalSimulation(canvas, portalRect, detectedPortal, fullContext, tf, clampedProgress, globalTimeSec)
                }
                detectedDoc != null && !isPhoneCall -> {
                    val dw = (charRect.width() * 0.44f).coerceIn(130f, 220f)
                    val dh = (charRect.height() * 0.24f).coerceIn(52f, 84f)
                    BrtaOfficeAndTestFieldPainter.drawDocumentPropCard(
                        canvas, charRect.right - dw * 0.5f - 10f, charRect.top + dh * 0.5f + 12f,
                        dw, dh, detectedDoc, tf, globalTimeSec
                    )
                }
                isPhoneCall && slide.layoutType != SlideLayoutType.PHONE_CALL_OVERLAY -> {
                    val phoneH = (charRect.height() * 0.62f).coerceIn(110f, 220f)
                    val phoneW = (phoneH * 0.54f).coerceIn(66f, 128f)
                    val phoneCx = charRect.right - phoneW * 0.58f - 10f
                    val phoneCy = charRect.centerY() + charRect.height() * 0.04f
                    DynamicMotionWidgets.drawPhoneCallMockup(canvas, phoneCx, phoneCy, phoneW, phoneH, slide, tf, globalTimeSec, beatLevel)
                }
            }
            // Bold "❌ দালাল পরিহার করুন" stamp warning when broker/dalal keywords appear!
            if (isDalalAlert) {
                BrtaOfficeAndTestFieldPainter.drawDalalWarningStamp(
                    canvas, charRect.centerX(), charRect.bottom - 30f, charRect.width() * 0.62f, tf, globalTimeSec
                )
            }
            canvas.restore()

            // Restore rich visual design graphics inside the character zone corners (zero text overlap!)
            if (showDesignGraphics) {
                drawStageCornerGraphics(
                    canvas = canvas,
                    zone = charRect,
                    slide = slide,
                    tf = tf,
                    progress = clampedProgress,
                    t = globalTimeSec,
                    beat = beatLevel,
                    suppressTopCard = detectedShop != null || detectedGovtScene != null || hasGovtOverlay
                )
            }

            val showInlineBrand = !showDesignGraphics && activeBrandLogoKey.isNotBlank() &&
                slide.positioning != ScenePositioning.STANDING_FRONT_OF_SHOP
            renderTextWithOptionalBrandLogo(
                canvas = canvas,
                zone = dialogueRect,
                brandKey = if (showInlineBrand) activeBrandLogoKey else "",
                isPortrait = isPortrait,
                tailPointLeft = !isPortrait && charFirst,
                hasCharacter = true,
                slide = slide,
                progress = clampedProgress,
                t = globalTimeSec,
                beat = beatLevel
            )
        }
        canvas.restore()

        // Larger Tech-Creator Desk Host (user's real photo cutout, original mouth untouched!)
        // anchored flush at the very bottom-left corner with natural eye blinks, head/body sway,
        // laptop on desk, waving/pointing hands, and front nameplate.
        if (showCreatorDeskHost) {
            creatorDeskHost.drawHostAtDesk(
                canvas = canvas,
                width = w,
                height = h,
                bottomY = hostBottomY,
                isPortrait = isPortrait,
                bengaliTypeface = tf,
                globalTimeSec = globalTimeSec,
                beatLevel = beatLevel
            )
        }

        // Bottom One-at-a-Time Sequential Social Action Prompt (ফলো -> কমেন্ট -> শেয়ার -> সাবস্ক্রাইব)
        // anchored cleanly ABOVE the Dual Bottom CTA bar and shifted right of the desk host if shown.
        if (showDualSocialCta) {
            val promptCenterX = if (hostBounds != null) {
                ((hostBounds.right + w) * 0.5f).coerceIn(w * 0.56f, w * 0.78f)
            } else {
                w * 0.5f
            }
            SocialMediaOverlays.drawFloatingSocialActionPopup(
                canvas = canvas,
                w = w,
                h = h,
                isPortrait = isPortrait,
                slide = slide,
                slideProgress = clampedProgress,
                t = globalTimeSec,
                hasPaymentBadgeTopRight = false,
                overrideCenterX = promptCenterX,
                overrideCenterY = seqPromptCenterY
            )
            SocialMediaOverlays.drawDualSocialCtaBar(
                canvas = canvas,
                centerX = w * 0.5f,
                centerY = ctaCenterY,
                maxWidth = w - padX * 2f,
                height = ctaBarH,
                typeface = tf,
                progress = clampedProgress,
                t = globalTimeSec
            )
        }
    }

    private fun isPhoneCallSlide(slide: MotionSlide): Boolean {
        if (slide.layoutType == SlideLayoutType.PHONE_CALL_OVERLAY) return true
        val t = "${slide.text} ${slide.phoneSubtitle}".lowercase()
        val kws = listOf("ফোন", "কল", "কথা বলা", "মোবাইল", "নাম্বার", "ওটিপি", "হ্যালো", "call", "phone", "otp", "mobile", "number")
        return kws.any { t.contains(it) }
    }

    /**
     * Draws restored design graphics inside the visual stage zone corners:
     * - Animated 3D Glossy Icon Tile with live motion physics
     * - Animated Human Motion Icon Badge (walking/running/thinking/celebrating/laptop/riding)
     * - Bangladeshi Payment / Bank / MFS Brand Badge (bKash, Nagad, Rocket, DBBL, etc.)
     * - Social Platform Interactive Card (FB Page, YT Channel, TikTok, WhatsApp, etc.)
     * - Compact Emoji Accent
     */
    private fun drawStageCornerGraphics(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        suppressTopCard: Boolean = false
    ) {
        canvas.save()
        canvas.clipRect(zone)
        val minDim = min(zone.width(), zone.height())

        // 1. Live 3D Glossy Icon Tile with Motion Physics (top-left corner of visual zone)
        val iconR = (minDim * 0.11f).coerceIn(22f, 44f)
        drawLivePhysicsIcon(
            canvas = canvas,
            slide = slide,
            cx = zone.left + iconR + 12f,
            cy = zone.top + iconR + 10f,
            radius = iconR,
            t = t,
            beat = beat
        )

        // 2. Animated Human Motion Icon Badge (top-right corner of visual zone)
        val hmR = (minDim * 0.095f).coerceIn(18f, 38f)
        DynamicMotionWidgets.drawHumanMotionIconBadge(
            canvas = canvas,
            cx = zone.right - hmR - 12f,
            cy = zone.top + hmR + 10f,
            r = hmR,
            mode = slide.humanMotionIcon,
            accentHex = slide.theme.accentPrimaryHex,
            t = t,
            beat = beat
        )

        // 3. Payment / MFS / Bank Brand Badge (explicit key OR auto-detected from script!)
        val paymentBrand = (if (slide.paymentBrandKey.isNotBlank()) {
            BangladeshiPaymentBadges.findByKey(slide.paymentBrandKey)
        } else null) ?: BangladeshiPaymentBadges.matchBrand(slide.text.lowercase())
        if (paymentBrand != null) {
            val bw = (zone.width() * 0.44f).coerceIn(135f, 240f)
            val bh = (minDim * 0.14f).coerceIn(36f, 56f)
            BangladeshiPaymentBadges.drawBadge(
                canvas = canvas,
                brand = paymentBrand,
                cx = zone.centerX(),
                cy = zone.top + bh * 0.5f + 10f,
                width = bw,
                height = bh,
                t = t
            )
        }

        // 4. Interactive Social Platform Mini Card (explicit key OR script keyword detection!)
        val socialPlatform = SocialPlatform.fromKey(slide.socialPlatformKey)
            ?: SocialPlatform.detectFromText(slide.text.lowercase())
        if (!suppressTopCard && socialPlatform != null && slide.positioning != ScenePositioning.STANDING_FRONT_OF_SHOP && paymentBrand == null) {
            val cardW = (zone.width() * 0.44f).coerceIn(140f, 250f)
            val cardH = (zone.height() * 0.30f).coerceIn(78f, 128f)
            val cardRect = RectF(
                zone.centerX() - cardW * 0.5f,
                zone.top + 8f,
                zone.centerX() + cardW * 0.5f,
                zone.top + 8f + cardH
            )
            SocialMediaOverlays.drawSocialPlatformCard(
                canvas = canvas,
                area = cardRect,
                platform = socialPlatform,
                slide = slide,
                typeface = tf,
                progress = progress,
                t = t
            )
        }

        // 5. Force-Visible Animated Motion Icons & Unicode Emojis Cluster (2–4 live physics badges!)
        MotionIconOverlay.drawAnimatedIconCluster(
            canvas = canvas,
            zone = zone,
            slide = slide,
            progress = progress,
            t = t,
            beat = beat,
            skipTopLeft = true,
            skipTopRight = true
        )

        canvas.restore()
    }

    /**
     * Full hero graphics strip displayed when a slide has CharacterScene.NONE.
     */
    private fun drawHeroGraphicsStrip(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        canvas.save()
        canvas.clipRect(zone)
        val minDim = min(zone.width(), zone.height())
        val iconR = (minDim * 0.32f).coerceIn(36f, 92f)

        val paymentBrand = BangladeshiPaymentBadges.findByKey(slide.paymentBrandKey)
            ?: BangladeshiPaymentBadges.matchBrand(slide.text.lowercase())
        val socialPlatform = SocialPlatform.fromKey(slide.socialPlatformKey)
        val fullContext = "${slide.text} ${slide.settingDetails}"
        val detectedTakaNote = BangladeshTakaNotesRenderer.matchNote(fullContext)
        val detectedVehicle = BangladeshVehiclesRenderer.matchVehicle(fullContext)
        val detectedTemplate = BangladeshOriginalTemplateRenderer.matchTemplate(fullContext)
        val detectedDocLib = BangladeshDocumentLibrary.matchDocument(fullContext)
        val hasExplicitFee = BangladeshDocumentLibrary.hasExplicitFeeIntent(fullContext)
        val hasExplicitDomain = fullContext.lowercase().let { it.contains(".gov.bd") || it.contains(".org.bd") || it.contains(".com.bd") || it.contains("mygov.bd") }
        val preferTemplateOverDoc = hasExplicitDomain || detectedDocLib == null
        val detectedFee = GovtFeeChartRenderer.detectFeeChartType(fullContext)
        val detectedPortal = GovtPortalUiRenderer.detectPortalMode(fullContext)
        val detectedVector = BrtaVectorIllustrationEngine.matchBestIllustration(fullContext)

        when {
            detectedFee != null && hasExplicitFee -> {
                val fw = (zone.width() * 0.78f).coerceIn(200f, 420f)
                val fh = (zone.height() * 0.88f).coerceIn(110f, 210f)
                GovtFeeChartRenderer.drawFeeCard(canvas, RectF(zone.centerX() - fw * 0.5f, zone.centerY() - fh * 0.5f, zone.centerX() + fw * 0.5f, zone.centerY() + fh * 0.5f), detectedFee, tf, progress, t)
            }
            detectedTakaNote != null -> {
                val nw = (zone.width() * 0.78f).coerceIn(200f, 430f)
                val nh = (zone.height() * 0.84f).coerceIn(110f, 198f)
                BangladeshTakaNotesRenderer.drawTakaCard(canvas, RectF(zone.centerX() - nw * 0.5f, zone.centerY() - nh * 0.5f, zone.centerX() + nw * 0.5f, zone.centerY() + nh * 0.5f), detectedTakaNote, tf, progress, t)
            }
            detectedVehicle != null -> {
                val vw = (zone.width() * 0.80f).coerceIn(205f, 446f)
                val vh = (zone.height() * 0.90f).coerceIn(120f, 226f)
                BangladeshVehiclesRenderer.drawVehicleCard(canvas, RectF(zone.centerX() - vw * 0.5f, zone.centerY() - vh * 0.5f, zone.centerX() + vw * 0.5f, zone.centerY() + vh * 0.5f), detectedVehicle, tf, progress, t)
            }
            detectedTemplate != null && preferTemplateOverDoc -> {
                val tw = (zone.width() * 0.78f).coerceIn(200f, 440f)
                val th = (zone.height() * 0.90f).coerceIn(120f, 224f)
                BangladeshOriginalTemplateRenderer.drawTemplateCard(canvas, RectF(zone.centerX() - tw * 0.5f, zone.centerY() - th * 0.5f, zone.centerX() + tw * 0.5f, zone.centerY() + th * 0.5f), detectedTemplate, tf, progress, t)
            }
            detectedDocLib != null -> {
                val dw = (zone.width() * 0.78f).coerceIn(200f, 430f)
                val dh = (zone.height() * 0.90f).coerceIn(118f, 220f)
                BangladeshDocumentLibrary.drawDocumentSlide(canvas, RectF(zone.centerX() - dw * 0.5f, zone.centerY() - dh * 0.5f, zone.centerX() + dw * 0.5f, zone.centerY() + dh * 0.5f), detectedDocLib, tf, progress, t)
            }
            detectedTemplate != null -> {
                val tw = (zone.width() * 0.78f).coerceIn(200f, 440f)
                val th = (zone.height() * 0.90f).coerceIn(120f, 224f)
                BangladeshOriginalTemplateRenderer.drawTemplateCard(canvas, RectF(zone.centerX() - tw * 0.5f, zone.centerY() - th * 0.5f, zone.centerX() + tw * 0.5f, zone.centerY() + th * 0.5f), detectedTemplate, tf, progress, t)
            }
            detectedFee != null -> {
                val fw = (zone.width() * 0.78f).coerceIn(200f, 420f)
                val fh = (zone.height() * 0.88f).coerceIn(110f, 210f)
                GovtFeeChartRenderer.drawFeeCard(canvas, RectF(zone.centerX() - fw * 0.5f, zone.centerY() - fh * 0.5f, zone.centerX() + fw * 0.5f, zone.centerY() + fh * 0.5f), detectedFee, tf, progress, t)
            }
            detectedVector != null && detectedVector.score >= 9 -> {
                val vw = (zone.width() * 0.76f).coerceIn(190f, 400f)
                val vh = (zone.height() * 0.86f).coerceIn(110f, 205f)
                BrtaVectorIllustrationEngine.drawIllustration(canvas, RectF(zone.centerX() - vw * 0.5f, zone.centerY() - vh * 0.5f, zone.centerX() + vw * 0.5f, zone.centerY() + vh * 0.5f), detectedVector, tf, progress, t, beat)
            }
            detectedPortal != null -> {
                val pw = (zone.width() * 0.78f).coerceIn(200f, 420f)
                val ph = (zone.height() * 0.88f).coerceIn(110f, 210f)
                GovtPortalUiRenderer.drawPortalSimulation(canvas, RectF(zone.centerX() - pw * 0.5f, zone.centerY() - ph * 0.5f, zone.centerX() + pw * 0.5f, zone.centerY() + ph * 0.5f), detectedPortal, fullContext, tf, progress, t)
            }
            socialPlatform != null -> {
                val cw = (zone.width() * 0.62f).coerceIn(180f, 360f)
                val ch = (zone.height() * 0.84f).coerceIn(92f, 200f)
                val rectCard = RectF(zone.centerX() - cw * 0.5f, zone.centerY() - ch * 0.5f, zone.centerX() + cw * 0.5f, zone.centerY() + ch * 0.5f)
                SocialMediaOverlays.drawSocialPlatformCard(canvas, rectCard, socialPlatform, slide, tf, progress, t)
            }
            paymentBrand != null -> {
                val bw = (zone.width() * 0.60f).coerceIn(180f, 320f)
                val bh = (zone.height() * 0.42f).coerceIn(48f, 88f)
                BangladeshiPaymentBadges.drawBadge(canvas, paymentBrand, zone.centerX(), zone.centerY(), bw, bh, t)
            }
            else -> {
                drawLivePhysicsIcon(canvas, slide, zone.centerX(), zone.centerY(), iconR, t, beat)
            }
        }

        // Flanking animated Human Motion Icon & Force-Visible Motion Icons Cluster
        val sideR = (minDim * 0.16f).coerceIn(22f, 44f)
        DynamicMotionWidgets.drawHumanMotionIconBadge(
            canvas, zone.right - sideR - 18f, zone.centerY(), sideR,
            slide.humanMotionIcon, slide.theme.accentPrimaryHex, t, beat
        )
        MotionIconOverlay.drawAnimatedIconCluster(
            canvas = canvas,
            zone = zone,
            slide = slide,
            progress = progress,
            t = t,
            beat = beat,
            skipTopLeft = false,
            skipTopRight = true
        )
        canvas.restore()
    }

    private fun drawLivePhysicsIcon(
        canvas: Canvas,
        slide: MotionSlide,
        cx: Float,
        cy: Float,
        radius: Float,
        t: Float,
        beat: Float
    ) {
        val entry = EmojiIconDatabase.findIconByKey(slide.icon3DKey)
        val topHex = entry?.badgeTopHex ?: slide.theme.accentPrimaryHex
        val botHex = entry?.badgeBottomHex ?: slide.theme.mastheadBgHex
        val rimHex = entry?.rimHex ?: slide.theme.accentSecondaryHex

        var ox = 0f
        var oy = 0f
        var sx = 1f
        var sy = 1f
        var rot = 0f
        when (slide.animation3D) {
            Animation3DStyle.SPIN_3D_SPARKLE -> {
                sx = 0.55f + 0.45f * abs(cos(t * 2.8f))
                oy = sin(t * 3.5f) * 5f
            }
            Animation3DStyle.GLIDE_FORWARD -> {
                ox = sin(t * 2.6f) * 8f
                val sc = 0.94f + 0.08f * sin(t * 2.6f)
                sx = sc; sy = sc
            }
            Animation3DStyle.PULSE_THROB -> {
                val sc = 0.92f + 0.14f * (abs(sin(t * 5.2f)) * 0.6f + beat * 0.4f)
                sx = sc; sy = sc
            }
            Animation3DStyle.RING_SHAKE -> {
                rot = sin(t * 14f) * 11f
            }
            Animation3DStyle.FLOATING_BOUNCE -> {
                oy = -abs(sin(t * 4.2f)) * 10f
            }
            Animation3DStyle.PERSPECTIVE_WOBBLE -> {
                rot = sin(t * 3.8f) * 8f
                sx = 0.94f + 0.08f * cos(t * 3.8f)
            }
        }
        canvas.save()
        canvas.translate(cx + ox, cy + oy)
        canvas.rotate(rot)
        canvas.scale(sx, sy)
        PremiumIcons3D.drawIconTile(
            canvas = canvas,
            type = entry?.baseIcon ?: slide.icon3D,
            badgeTopHex = topHex,
            badgeBottomHex = botHex,
            rimHex = rimHex,
            cx = 0f,
            cy = 0f,
            radius = radius,
            timeSec = t,
            beatLevel = beat
        )
        canvas.restore()
    }

    private fun renderTextWithOptionalBrandLogo(
        canvas: Canvas,
        zone: RectF,
        brandKey: String,
        isPortrait: Boolean,
        tailPointLeft: Boolean,
        hasCharacter: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        if (brandKey.isNotBlank()) {
            val logoR = (min(zone.width(), zone.height()) * if (hasCharacter) 0.068f else 0.055f).coerceIn(20f, 38f)
            SocialBrandIcons.drawBrandLogoByKey(
                canvas = canvas,
                key = brandKey,
                cx = zone.centerX(),
                cy = zone.top + logoR + 4f,
                radius = logoR
            )
            val cardZone = RectF(zone.left, zone.top + logoR * 2f + 16f, zone.right, zone.bottom)
            canvas.save()
            canvas.clipRect(cardZone)
            renderTextZone(
                canvas = canvas, zone = cardZone, isPortrait = isPortrait,
                tailPointLeft = tailPointLeft, slide = slide,
                progress = progress, t = t, beat = beat
            )
            canvas.restore()
        } else {
            canvas.save()
            canvas.clipRect(zone)
            renderTextZone(
                canvas = canvas, zone = zone, isPortrait = isPortrait,
                tailPointLeft = tailPointLeft, slide = slide,
                progress = progress, t = t, beat = beat
            )
            canvas.restore()
        }
    }

    private fun drawSoloCharacterInZone(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        globalTimeSec: Float,
        beatLevel: Float,
        onPhoneCall: Boolean = false
    ) {
        canvas.save()
        canvas.clipRect(zone)

        val framingScale = when (slide.cameraFraming) {
            CameraFraming.WIDE -> 0.86f
            CameraFraming.MEDIUM -> 1.0f
            CameraFraming.CLOSE_UP -> 1.18f
            CameraFraming.OVER_SHOULDER -> 1.04f
        }
        val charCx = if (onPhoneCall && slide.layoutType != SlideLayoutType.PHONE_CALL_OVERLAY) {
            zone.left + zone.width() * 0.34f
        } else {
            zone.centerX()
        }
        val charHLimit = zone.height() * 0.86f * framingScale
        val charWLimit = zone.width() * 1.15f * framingScale
        val charSize = min(charWLimit, charHLimit).coerceAtLeast(100f)
        val floorY = zone.bottom - 12f
        val charCy = if (slide.cameraFraming == CameraFraming.CLOSE_UP) {
            floorY - charSize * 0.34f
        } else {
            floorY - charSize * 0.46f
        }

        // Ground shadow anchoring character cleanly to the scene floor
        paint.color = Color.argb(65, 15, 23, 42)
        rect.set(charCx - charSize * 0.28f, floorY - 8f, charCx + charSize * 0.28f, floorY + 8f)
        canvas.drawOval(rect, paint)

        val facingLeft = slide.index % 2 == 1
        BangladeshiCharacters.drawCharacter(
            canvas = canvas,
            scene = slide.characterScene,
            cx = charCx,
            cy = charCy,
            size = charSize,
            t = globalTimeSec,
            beat = beatLevel,
            expression = slide.characterExpression,
            isWalking = slide.isWalking || slide.pose == CharacterPose.WALKING,
            roleId = slide.characterRoleId,
            facingLeft = facingLeft,
            pose = slide.pose,
            isSpeaking = true,
            onPhoneCall = onPhoneCall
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

        // Crisp, bright, animated multi-color text palettes (NO colored background blocks!)
        val brightTextPalette = intArrayOf(
            0xFFFFE600.toInt(), // Bright Yellow
            0xFFFFFFFF.toInt(), // Pure White
            0xFF0F172A.toInt(), // Crisp Dark Ink base on White/Cream newspaper card
            0xFF7CFF00.toInt()  // Neon Lime
        )
        val vividDarkBgWords = intArrayOf(
            0xFFFFE600.toInt(), // Bright Yellow
            0xFF00F5FF.toInt(), // Electric Cyan
            0xFF7CFF00.toInt(), // Neon Lime
            0xFFFF8A65.toInt(), // Bright Coral
            0xFFFF6EC7.toInt(), // Luminous Pink
            0xFFFFFFFF.toInt()  // Pure White
        )
        val vividLightBgWords = intArrayOf(
            0xFF1D4ED8.toInt(), // Royal Blue
            0xFFDC2626.toInt(), // Vivid Crimson
            0xFF047857.toInt(), // Deep Emerald
            0xFF7E22CE.toInt(), // Rich Purple
            0xFFC2410C.toInt(), // Burnt Orange
            0xFF0F766E.toInt()  // Deep Teal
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

            // Sequential multi-directional entrance: each card box (1, 2, 3, or 4) slides in from a DISTINCT side!
            // 0 = Left, 1 = Right, 2 = Top, 3 = Bottom (rotated cleanly per slide index)
            val staggerDelay = idx * 0.14f
            val rawEnter = ((progress - staggerDelay) / 0.30f).coerceIn(0f, 1f)
            val eased = DynamicMotionWidgets.easeOutCubic(rawEnter)
            val bounce = DynamicMotionWidgets.easeOutBack(rawEnter)
            val alpha = (210 + (eased * 45f).toInt()).coerceIn(210, 255)

            var tx = 0f
            var ty = 0f
            var rot = 0f
            val sc = 0.86f + 0.14f * bounce
            val enterMode = (idx + slide.index) % 4
            when (enterMode) {
                0 -> { // Slide in from LEFT
                    tx = -(1f - bounce) * (bRect.width() * 0.65f)
                    rot = -(1f - eased) * 5.0f
                }
                1 -> { // Slide in from RIGHT
                    tx = (1f - bounce) * (bRect.width() * 0.65f)
                    rot = (1f - eased) * 5.0f
                }
                2 -> { // Slide in from TOP
                    ty = -(1f - bounce) * (cardRect.height() * 0.42f).coerceAtLeast(bRect.height() * 0.85f)
                    rot = -(1f - eased) * 3.5f
                }
                else -> { // Slide in from BOTTOM
                    ty = (1f - bounce) * (cardRect.height() * 0.42f).coerceAtLeast(bRect.height() * 0.85f)
                    rot = (1f - eased) * 3.5f
                }
            }

            canvas.save()
            canvas.translate(tx, ty)
            canvas.rotate(rot, bRect.centerX(), bRect.centerY())
            canvas.scale(sc, sc, bRect.centerX(), bRect.centerY())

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

            // Build intact HarfBuzz Spannable with BRIGHT animated multi-color clear text (ZERO background blocks!)
            val spannable = SpannableString(phrase)
            val isLightCard = designIdx == 2
            val wordPalette = if (isLightCard) vividLightBgWords else vividDarkBgWords
            val shift = (t * 1.45f).toInt()
            Regex("\\S+").findAll(phrase).forEachIndexed { wordIdx, match ->
                val wStart = match.range.first
                val wEnd = (match.range.last + 1).coerceAtMost(phrase.length)
                val colorIdx = (wordIdx + idx * 2 + shift) % wordPalette.size
                val fg = withAlpha(wordPalette[colorIdx], alpha)
                spannable.setSpan(ForegroundColorSpan(fg), wStart, wEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                spannable.setSpan(StyleSpan(Typeface.BOLD), wStart, wEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }

            val badgeReserve = if (hasVerdictBorder) min(bRect.height() * 0.42f, 44f) else 0f
            val availW = (bRect.width() - contentLeftPad - contentRightPad - badgeReserve).toInt().coerceAtLeast(80)
            val availH = (bRect.height() - 22f).coerceAtLeast(28f)
            headlinePaint.typeface = tf
            headlinePaint.color = withAlpha(brightTextPalette[designIdx], alpha)
            headlinePaint.isFakeBoldText = true
            if (isLightCard) {
                headlinePaint.setShadowLayer(1.8f, 0f, 1f, Color.argb(65, 255, 255, 255))
            } else {
                headlinePaint.setShadowLayer(4.0f, 0f, 2f, Color.argb(200, 0, 0, 0))
            }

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
            headlinePaint.clearShadowLayer()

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
