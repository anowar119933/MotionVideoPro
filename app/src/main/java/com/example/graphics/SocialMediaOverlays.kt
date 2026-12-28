package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.MotionSlide
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders:
 * 1. Dual side-by-side bottom social CTA buttons (YouTube সাবস্ক্রাইব করুন | Facebook ফলো করুন)
 * 2. One-at-a-time sequential floating social action pop-up (ফলো / কমেন্ট / শেয়ার / সাবস্ক্রাইব)
 * 3. Realistic animated Social Media Page / Channel / Reels / WhatsApp UI cards matched to script
 */
object SocialMediaOverlays {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()
    private val path = Path()

    /**
     * Replaces the single orange "বিস্তারিত দেখুন" pill with TWO sleek side-by-side buttons:
     * Left: YouTube Red official vector logo + "সাবস্ক্রাইব করুন" + ringing bell
     * Right: Facebook Blue official vector logo + "ফলো করুন" + thumbs-up pulse
     */
    fun drawDualSocialCtaBar(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        maxWidth: Float,
        height: Float,
        typeface: Typeface,
        progress: Float,
        t: Float
    ) {
        val gap = (height * 0.24f).coerceIn(10f, 18f)
        val btnW = ((maxWidth - gap) * 0.5f).coerceIn(150f, 340f)
        val enter = DynamicMotionWidgets.easeOutBack(((progress - 0.08f) / 0.24f).coerceIn(0.25f, 1f))
        val cr = height * 0.5f

        // Left button: YouTube Subscribe
        val leftCx = centerX - gap * 0.5f - btnW * 0.5f
        val leftPulse = enter * (1f + 0.03f * sin(t * 5.8f))
        drawCtaPill(
            canvas = canvas,
            cx = leftCx,
            cy = centerY,
            w = btnW,
            h = height,
            cr = cr,
            scale = leftPulse,
            bgTop = 0xFFFF1A1A.toInt(),
            bgBottom = 0xFFCC0000.toInt(),
            lipColor = 0xFF7F1D1D.toInt(),
            borderColor = 0xCCFECACA.toInt(),
            label = "সাবস্ক্রাইব করুন",
            typeface = typeface,
            t = t,
            phaseOffset = 0f,
            drawLeadingIcon = { ix, iy, ir ->
                SocialBrandIcons.drawYouTube(canvas, ix, iy, ir * 1.18f, ir * 0.84f)
            },
            drawTrailingIcon = { ix, iy, ir ->
                val ring = sin(t * 14f) * (if (sin(t * 2.2f) > 0.2f) 14f else 2f)
                SocialBrandIcons.drawBellIcon(canvas, ix, iy, ir * 1.35f, 0xFFFFE600.toInt(), ring)
            }
        )

        // Right button: Facebook Follow
        val rightCx = centerX + gap * 0.5f + btnW * 0.5f
        val rightPulse = enter * (1f + 0.03f * sin(t * 5.8f + 1.4f))
        drawCtaPill(
            canvas = canvas,
            cx = rightCx,
            cy = centerY,
            w = btnW,
            h = height,
            cr = cr,
            scale = rightPulse,
            bgTop = 0xFF2589FF.toInt(),
            bgBottom = 0xFF1877F2.toInt(),
            lipColor = 0xFF0A4396.toInt(),
            borderColor = 0xCCBFDBFE.toInt(),
            label = "ফলো করুন",
            typeface = typeface,
            t = t,
            phaseOffset = 0.45f,
            drawLeadingIcon = { ix, iy, ir ->
                // Clean white rim around official FB blue circle so it pops against blue button
                paint.shader = null
                paint.color = Color.WHITE
                canvas.drawCircle(ix, iy, ir * 1.06f, paint)
                SocialBrandIcons.drawFacebook(canvas, ix, iy, ir * 0.94f)
            },
            drawTrailingIcon = { ix, iy, ir ->
                val thumbPop = 1f + 0.14f * abs(sin(t * 4.5f))
                canvas.save()
                canvas.translate(ix, iy)
                canvas.scale(thumbPop, thumbPop)
                SocialBrandIcons.drawThumbsUpIcon(canvas, 0f, 0f, ir * 0.92f, 0xFFFFE600.toInt())
                canvas.restore()
            }
        )
    }

    /**
     * End-of-video Outro Social CTA banner displayed cleanly at the bottom safe zone
     * on the final slide of every video:
     * - YouTube Red Button: "ইউটিউব চ্যানেল সাবস্ক্রাইব করুন" + ringing bell + "বেল বাটন অন করুন"
     * - Facebook Blue Button: "ফেসবুক পেজ ফলো করুন" + pulsing thumbs-up
     */
    fun drawEndOutroCtaBanner(
        canvas: Canvas,
        w: Float,
        h: Float,
        isPortrait: Boolean,
        typeface: Typeface,
        progress: Float,
        t: Float
    ) {
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.25f).coerceIn(0.25f, 1f))
        val padX = w * 0.036f
        val availW = (w - padX * 2f).coerceAtLeast(240f)
        val bannerH = if (isPortrait) (h * 0.145f).coerceIn(112f, 195f) else (h * 0.17f).coerceIn(92f, 140f)
        val bottomMargin = if (isPortrait) h * 0.032f else h * 0.036f
        val bannerTop = h - bottomMargin - bannerH
        val bannerRect = RectF(padX, bannerTop, w - padX, bannerTop + bannerH)
        val cr = (bannerH * 0.18f).coerceIn(18f, 30f)

        canvas.save()
        canvas.translate(0f, (1f - enter) * 32f)

        // Glassy dark footer card
        paint.shader = LinearGradient(
            bannerRect.left, bannerRect.top, bannerRect.left, bannerRect.bottom,
            intArrayOf(0xE80A1124.toInt(), 0xF4111B33.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(bannerRect, cr, cr, paint)
        paint.shader = null
        stroke.color = 0xAA38BDF8.toInt()
        stroke.strokeWidth = 2.5f
        canvas.drawRoundRect(bannerRect, cr, cr, stroke)

        val innerPad = (bannerH * 0.10f).coerceIn(8f, 16f)
        val gap = (bannerH * 0.10f).coerceIn(8f, 16f)

        if (isPortrait) {
            // Stack 2 crisp wide buttons cleanly on 9:16 portrait frames
            val btnH = ((bannerH - innerPad * 2f - gap) * 0.5f).coerceAtLeast(40f)
            val btnW = bannerRect.width() - innerPad * 2f
            val ytCy = bannerRect.top + innerPad + btnH * 0.5f
            val fbCy = ytCy + btnH + gap

            val ytPulse = 1f + 0.025f * sin(t * 5.8f)
            drawCtaPill(
                canvas = canvas,
                cx = bannerRect.centerX(),
                cy = ytCy,
                w = btnW,
                h = btnH,
                cr = btnH * 0.5f,
                scale = ytPulse,
                bgTop = 0xFFFF1A1A.toInt(),
                bgBottom = 0xFFCC0000.toInt(),
                lipColor = 0xFF7F1D1D.toInt(),
                borderColor = 0xEEFECACA.toInt(),
                label = "ইউটিউব সাবস্ক্রাইব • বেল বাটন অন করুন",
                typeface = typeface,
                t = t,
                phaseOffset = 0f,
                drawLeadingIcon = { ix, iy, ir ->
                    SocialBrandIcons.drawYouTube(canvas, ix, iy, ir * 1.18f, ir * 0.84f)
                },
                drawTrailingIcon = { ix, iy, ir ->
                    val ring = sin(t * 16f) * 14f
                    SocialBrandIcons.drawBellIcon(canvas, ix, iy, ir * 1.38f, 0xFFFFE600.toInt(), ring)
                }
            )

            val fbPulse = 1f + 0.025f * sin(t * 5.8f + 1.4f)
            drawCtaPill(
                canvas = canvas,
                cx = bannerRect.centerX(),
                cy = fbCy,
                w = btnW,
                h = btnH,
                cr = btnH * 0.5f,
                scale = fbPulse,
                bgTop = 0xFF2589FF.toInt(),
                bgBottom = 0xFF1877F2.toInt(),
                lipColor = 0xFF0A4396.toInt(),
                borderColor = 0xEEBFDBFE.toInt(),
                label = "ফেসবুক পেজ ফলো করুন",
                typeface = typeface,
                t = t,
                phaseOffset = 0.45f,
                drawLeadingIcon = { ix, iy, ir ->
                    paint.shader = null
                    paint.color = Color.WHITE
                    canvas.drawCircle(ix, iy, ir * 1.06f, paint)
                    SocialBrandIcons.drawFacebook(canvas, ix, iy, ir * 0.94f)
                },
                drawTrailingIcon = { ix, iy, ir ->
                    val thumbPop = 1f + 0.14f * abs(sin(t * 4.5f))
                    canvas.save()
                    canvas.translate(ix, iy)
                    canvas.scale(thumbPop, thumbPop)
                    SocialBrandIcons.drawThumbsUpIcon(canvas, 0f, 0f, ir * 0.95f, 0xFFFFE600.toInt())
                    canvas.restore()
                }
            )
        } else {
            // Side-by-side large buttons with clear sub-label on 16:9 / 1:1 frames
            val btnW = ((bannerRect.width() - innerPad * 2f - gap) * 0.5f).coerceAtLeast(180f)
            val btnH = (bannerH - innerPad * 2f).coerceAtLeast(52f)
            val cy = bannerRect.centerY()
            val ytCx = bannerRect.left + innerPad + btnW * 0.5f
            val fbCx = bannerRect.right - innerPad - btnW * 0.5f

            val ytPulse = 1f + 0.025f * sin(t * 5.8f)
            drawCtaPill(
                canvas = canvas,
                cx = ytCx,
                cy = cy,
                w = btnW,
                h = btnH,
                cr = btnH * 0.45f,
                scale = ytPulse,
                bgTop = 0xFFFF1A1A.toInt(),
                bgBottom = 0xFFCC0000.toInt(),
                lipColor = 0xFF7F1D1D.toInt(),
                borderColor = 0xEEFECACA.toInt(),
                label = "সাবস্ক্রাইব • বেল অন করুন",
                typeface = typeface,
                t = t,
                phaseOffset = 0f,
                drawLeadingIcon = { ix, iy, ir ->
                    SocialBrandIcons.drawYouTube(canvas, ix, iy, ir * 1.18f, ir * 0.84f)
                },
                drawTrailingIcon = { ix, iy, ir ->
                    val ring = sin(t * 16f) * 14f
                    SocialBrandIcons.drawBellIcon(canvas, ix, iy, ir * 1.40f, 0xFFFFE600.toInt(), ring)
                }
            )

            val fbPulse = 1f + 0.025f * sin(t * 5.8f + 1.4f)
            drawCtaPill(
                canvas = canvas,
                cx = fbCx,
                cy = cy,
                w = btnW,
                h = btnH,
                cr = btnH * 0.45f,
                scale = fbPulse,
                bgTop = 0xFF2589FF.toInt(),
                bgBottom = 0xFF1877F2.toInt(),
                lipColor = 0xFF0A4396.toInt(),
                borderColor = 0xEEBFDBFE.toInt(),
                label = "ফেসবুক পেজ ফলো করুন",
                typeface = typeface,
                t = t,
                phaseOffset = 0.45f,
                drawLeadingIcon = { ix, iy, ir ->
                    paint.shader = null
                    paint.color = Color.WHITE
                    canvas.drawCircle(ix, iy, ir * 1.06f, paint)
                    SocialBrandIcons.drawFacebook(canvas, ix, iy, ir * 0.94f)
                },
                drawTrailingIcon = { ix, iy, ir ->
                    val thumbPop = 1f + 0.14f * abs(sin(t * 4.5f))
                    canvas.save()
                    canvas.translate(ix, iy)
                    canvas.scale(thumbPop, thumbPop)
                    SocialBrandIcons.drawThumbsUpIcon(canvas, 0f, 0f, ir * 0.95f, 0xFFFFE600.toInt())
                    canvas.restore()
                }
            )
        }
        canvas.restore()
    }

    private fun drawCtaPill(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
        cr: Float,
        scale: Float,
        bgTop: Int,
        bgBottom: Int,
        lipColor: Int,
        borderColor: Int,
        label: String,
        typeface: Typeface,
        t: Float,
        phaseOffset: Float,
        drawLeadingIcon: (Float, Float, Float) -> Unit,
        drawTrailingIcon: (Float, Float, Float) -> Unit
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)

        val btnRect = RectF(-w / 2f, -h / 2f, w / 2f, h / 2f)
        // 3D bottom lip
        paint.shader = null
        paint.color = lipColor
        rect.set(btnRect.left, btnRect.top + 5f, btnRect.right, btnRect.bottom + 6f)
        canvas.drawRoundRect(rect, cr, cr, paint)

        // Gradient body
        paint.shader = LinearGradient(
            btnRect.left, btnRect.top, btnRect.right, btnRect.bottom,
            intArrayOf(bgTop, bgBottom), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(btnRect, cr, cr, paint)
        paint.shader = null

        // Subtle diagonal shine sweep
        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(btnRect, cr, cr, Path.Direction.CW) })
        val shineX = -w * 0.7f + (((t * 0.55f + phaseOffset) % 2.1f) * w * 0.9f)
        paint.color = 0x40FFFFFF
        path.reset()
        path.moveTo(shineX, btnRect.top)
        path.lineTo(shineX + h * 0.65f, btnRect.top)
        path.lineTo(shineX + h * 0.15f, btnRect.bottom)
        path.lineTo(shineX - h * 0.50f, btnRect.bottom)
        path.close()
        canvas.drawPath(path, paint)

        // Animated tap ripple ring
        val ripplePhase = (t * 0.75f + phaseOffset) % 1f
        if (ripplePhase > 0.55f) {
            val rp = (ripplePhase - 0.55f) / 0.45f
            stroke.color = Color.argb(((1f - rp) * 140).toInt(), 255, 255, 255)
            stroke.strokeWidth = 3f
            canvas.drawCircle(w * 0.18f, 0f, h * (0.2f + rp * 0.75f), stroke)
        }
        canvas.restore()

        // Crisp rim border
        stroke.color = borderColor
        stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(btnRect, cr, cr, stroke)

        val iconR = (h * 0.30f).coerceIn(10f, 22f)
        val leadCx = btnRect.left + iconR + h * 0.24f
        val trailCx = btnRect.right - iconR - h * 0.22f
        drawLeadingIcon(leadCx, 0f, iconR)
        drawTrailingIcon(trailCx, 0f, iconR * 0.85f)

        // Label cleanly centered between leading and trailing icons
        val availTextW = (trailCx - leadCx - iconR * 2.1f).coerceAtLeast(60f)
        paint.color = Color.WHITE
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        var textSize = (h * 0.38f).coerceIn(13f, 26f)
        paint.textSize = textSize
        while (paint.measureText(label) > availTextW && textSize > 11f) {
            textSize -= 1f
            paint.textSize = textSize
        }
        val textCenter = (leadCx + trailCx) * 0.5f + iconR * 0.12f
        canvas.drawText(label, textCenter, textSize * 0.35f, paint)
        canvas.restore()
    }

    /**
     * One-at-a-Time Sequential Floating Social Action Pop-Up:
     * Renders ONLY ONE engaging floating badge per beat/slide (FOLLOW -> COMMENT -> SHARE -> SUBSCRIBE).
     */
    fun drawFloatingSocialActionPopup(
        canvas: Canvas,
        w: Float,
        h: Float,
        isPortrait: Boolean,
        slide: MotionSlide,
        slideProgress: Float,
        t: Float,
        hasPaymentBadgeTopRight: Boolean,
        overrideCenterX: Float? = null,
        overrideCenterY: Float? = null
    ) {
        val step = SocialActionStep.detectOrRotate(slide.text.lowercase(), slide.index)
        // Pop in quickly after slide opens, stay visible nicely during middle of slide
        val enter = DynamicMotionWidgets.easeOutBack((slideProgress / 0.18f).coerceIn(0f, 1f))
        val bob = sin(t * 4.2f) * 3.5f

        val pillH = (if (isPortrait) h * 0.036f else h * 0.060f).coerceIn(24f, 44f)
        val pillW = (if (isPortrait) w * 0.38f else w * 0.24f).coerceIn(168f, 290f)
        val padX = w * 0.032f

        val cx = overrideCenterX ?: if (hasPaymentBadgeTopRight) {
            w * 0.5f
        } else {
            w - padX - pillW * 0.5f
        }
        val cy = (overrideCenterY ?: (if (isPortrait) h * 0.061f else h * 0.077f)) + bob

        canvas.save()
        canvas.translate(cx, cy)
        val pulse = enter * (1f + 0.04f * sin(t * 6.5f))
        canvas.scale(pulse, pulse)

        val pRect = RectF(-pillW / 2f, -pillH / 2f, pillW / 2f, pillH / 2f)
        val cr = pillH * 0.5f

        // Soft glowing drop shadow
        paint.shader = null
        paint.color = Color.argb(120, 0, 0, 0)
        rect.set(pRect.left + 3f, pRect.top + 5f, pRect.right + 3f, pRect.bottom + 6f)
        canvas.drawRoundRect(rect, cr, cr, paint)

        paint.shader = LinearGradient(
            pRect.left, pRect.top, pRect.right, pRect.bottom,
            intArrayOf(step.bgStartHex, step.bgEndHex), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(pRect, cr, cr, paint)
        paint.shader = null

        stroke.color = step.borderHex
        stroke.strokeWidth = 3f
        canvas.drawRoundRect(pRect, cr, cr, stroke)

        val iconR = pillH * 0.32f
        val iconCx = pRect.left + iconR + pillH * 0.26f
        when (step) {
            SocialActionStep.FOLLOW -> {
                paint.color = Color.WHITE
                canvas.drawCircle(iconCx, 0f, iconR * 1.06f, paint)
                SocialBrandIcons.drawFacebook(canvas, iconCx, 0f, iconR * 0.94f)
            }
            SocialActionStep.COMMENT -> {
                SocialBrandIcons.drawCommentBubbleIcon(canvas, iconCx, 0f, iconR, Color.WHITE, 0xFF047857.toInt(), t)
            }
            SocialActionStep.SHARE -> {
                val swooshX = sin(t * 7f) * 3f
                SocialBrandIcons.drawShareArrowIcon(canvas, iconCx + swooshX, 0f, iconR * 1.05f, Color.WHITE)
            }
            SocialActionStep.SUBSCRIBE -> {
                SocialBrandIcons.drawYouTube(canvas, iconCx, 0f, iconR * 1.15f, iconR * 0.82f)
            }
        }

        // Bold action label
        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = (pillH * 0.38f).coerceIn(13f, 24f)
        canvas.drawText(step.labelBn, iconCx + iconR + 12f, paint.textSize * 0.35f, paint)

        // Step-specific animated flourish on right corner
        when (step) {
            SocialActionStep.FOLLOW -> {
                val press = abs(sin(t * 4.8f))
                SocialBrandIcons.drawPointerHand(canvas, pRect.right - iconR * 1.25f, -pillH * 0.08f, pillH * 0.56f, press)
            }
            SocialActionStep.SUBSCRIBE -> {
                val ring = sin(t * 16f) * 16f
                SocialBrandIcons.drawBellIcon(canvas, pRect.right - iconR * 1.05f, 0f, pillH * 0.44f, 0xFFFFE600.toInt(), ring)
            }
            SocialActionStep.SHARE -> {
                val fly = ((t * 0.9f) % 1f)
                stroke.color = Color.argb(((1f - fly) * 200).toInt(), 255, 255, 255)
                stroke.strokeWidth = 2.5f
                canvas.drawCircle(pRect.right - iconR * 0.95f, 0f, iconR * (0.4f + fly * 0.8f), stroke)
            }
            SocialActionStep.COMMENT -> {
                paint.color = 0xFFFFE600.toInt()
                for (i in -1..1) {
                    val dBob = abs(sin(t * 6f - i * 0.7f)) * 4f
                    canvas.drawCircle(pRect.right - iconR * 0.95f + i * 9f, -dBob, 3.2f, paint)
                }
            }
        }
        canvas.restore()
    }

    /**
     * Realistic floating Social Media Page / Channel / Reels / WhatsApp UI Card
     * rendered cleanly inside the top portion of the Visual/Character Zone when a
     * slide mentions a social media platform.
     */
    fun drawSocialPlatformCard(
        canvas: Canvas,
        area: RectF,
        platform: SocialPlatform,
        slide: MotionSlide,
        typeface: Typeface,
        progress: Float,
        t: Float
    ) {
        if (area.width() < 90f || area.height() < 60f) return
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.25f).coerceIn(0.18f, 1f))
        canvas.save()
        canvas.scale(enter, enter, area.centerX(), area.centerY())

        when (platform) {
            SocialPlatform.FACEBOOK -> drawFacebookPageCard(canvas, area, typeface, progress, t)
            SocialPlatform.YOUTUBE -> drawYouTubeChannelCard(canvas, area, typeface, progress, t)
            SocialPlatform.TIKTOK, SocialPlatform.INSTAGRAM -> drawReelsTikTokCard(canvas, area, platform, typeface, progress, t)
            SocialPlatform.WHATSAPP, SocialPlatform.MESSENGER, SocialPlatform.TELEGRAM, SocialPlatform.IMO ->
                drawChatCard(canvas, area, platform, slide, typeface, progress, t)
            else -> drawGenericBrandCard(canvas, area, platform, typeface, progress, t)
        }

        canvas.restore()
    }

    private fun drawFacebookPageCard(
        canvas: Canvas, area: RectF, typeface: Typeface, progress: Float, t: Float
    ) {
        val cr = 20f
        // Shadow
        paint.shader = null
        paint.color = 0x55000000
        rect.set(area.left + 4f, area.top + 6f, area.right + 4f, area.bottom + 8f)
        canvas.drawRoundRect(rect, cr, cr, paint)

        // Card base
        paint.color = Color.WHITE
        canvas.drawRoundRect(area, cr, cr, paint)

        // Cover banner clipped to card
        val coverH = area.height() * 0.36f
        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(area, cr, cr, Path.Direction.CW) })
        paint.shader = LinearGradient(
            area.left, area.top, area.right, area.top + coverH,
            intArrayOf(0xFF1877F2.toInt(), 0xFF00B2FF.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(area.left, area.top, area.right, area.top + coverH, paint)
        paint.shader = null
        canvas.restore()

        // Avatar circle overlapping cover
        val avR = min(area.height() * 0.21f, area.width() * 0.14f)
        val avCx = area.left + avR + 14f
        val avCy = area.top + coverH
        paint.color = Color.WHITE
        canvas.drawCircle(avCx, avCy, avR + 3f, paint)
        SocialBrandIcons.drawFacebook(canvas, avCx, avCy, avR)

        // Page name + verified check
        val txtX = avCx + avR + 10f
        paint.color = 0xFF0F172A.toInt()
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = (area.height() * 0.11f).coerceIn(13f, 22f)
        val titleY = area.top + coverH + paint.textSize * 1.15f
        canvas.drawText("MotionVideo BD", txtX, titleY, paint)

        // Blue verified tick
        val vCx = (txtX + paint.measureText("MotionVideo BD") + 12f).coerceAtMost(area.right - 16f)
        paint.color = 0xFF1877F2.toInt()
        canvas.drawCircle(vCx, titleY - paint.textSize * 0.32f, 8f, paint)
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 10f
        canvas.drawText("✓", vCx, titleY - 1f, paint)

        // Followers subtitle
        paint.color = 0xFF64748B.toInt()
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = (area.height() * 0.085f).coerceIn(11f, 16f)
        canvas.drawText("125K Followers • Page", txtX, titleY + paint.textSize * 1.35f, paint)

        // Interactive Follow Button turning into Followed!
        val isClicked = progress > 0.48f
        val btnTop = area.bottom - area.height() * 0.29f
        val btnRect = RectF(area.left + 14f, btnTop, area.right - 14f, area.bottom - 10f)
        paint.color = if (isClicked) 0xFFE2E8F0.toInt() else 0xFF1877F2.toInt()
        canvas.drawRoundRect(btnRect, 12f, 12f, paint)
        paint.color = if (isClicked) 0xFF0F172A.toInt() else Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = (btnRect.height() * 0.48f).coerceIn(12f, 20f)
        canvas.drawText(if (isClicked) "✔ ফলো করা হয়েছে" else "+ ফলো করুন", btnRect.centerX(), btnRect.centerY() + paint.textSize * 0.34f, paint)

        // Animated hand cursor clicking Follow button
        if (progress in 0.22f..0.78f) {
            val press = if (progress in 0.44f..0.56f) 1f else 0f
            SocialBrandIcons.drawPointerHand(canvas, btnRect.centerX() + btnRect.width() * 0.20f, btnRect.centerY(), btnRect.height() * 0.9f, press)
        }

        // Flying Like / Love reactions floating up
        val reactions = listOf("👍", "❤️", "↗️")
        paint.textSize = (area.height() * 0.14f).coerceIn(15f, 24f)
        reactions.forEachIndexed { idx, emoji ->
            val p = (t * 0.7f + idx * 0.33f) % 1f
            val rx = area.right - 26f - idx * 24f + sin(t * 5f + idx) * 6f
            val ry = area.top + coverH + 10f - p * (area.height() * 0.36f)
            paint.alpha = ((1f - p) * 255).toInt().coerceIn(0, 255)
            canvas.drawText(emoji, rx, ry, paint)
        }
        paint.alpha = 255
        stroke.color = 0xFF1877F2.toInt()
        stroke.strokeWidth = 3.5f
        canvas.drawRoundRect(area, cr, cr, stroke)
    }

    private fun drawYouTubeChannelCard(
        canvas: Canvas, area: RectF, typeface: Typeface, progress: Float, t: Float
    ) {
        val cr = 20f
        paint.shader = null
        paint.color = 0x55000000
        rect.set(area.left + 4f, area.top + 6f, area.right + 4f, area.bottom + 8f)
        canvas.drawRoundRect(rect, cr, cr, paint)

        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(area, cr, cr, paint)
        stroke.color = 0xFFFF0000.toInt()
        stroke.strokeWidth = 3.5f
        canvas.drawRoundRect(area, cr, cr, stroke)

        val avR = min(area.height() * 0.24f, area.width() * 0.15f)
        val avCx = area.left + avR + 16f
        val avCy = area.top + area.height() * 0.38f
        SocialBrandIcons.drawYouTube(canvas, avCx, avCy, avR * 1.15f, avR * 0.82f)

        val txtX = avCx + avR * 1.35f
        paint.color = Color.WHITE
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = (area.height() * 0.12f).coerceIn(13f, 22f)
        canvas.drawText("MotionVideo Pro", txtX, avCy - 4f, paint)
        paint.color = 0xFFCBD5E1.toInt()
        paint.textSize = (area.height() * 0.085f).coerceIn(10f, 16f)
        val viewsK = 12 + (t * 3f).toInt() % 45
        canvas.drawText("${viewsK}K views • Live", txtX, avCy + paint.textSize * 1.4f, paint)

        val subscribed = progress > 0.48f
        val btnRect = RectF(area.left + 16f, area.bottom - area.height() * 0.32f, area.right - 16f, area.bottom - 12f)
        paint.color = if (subscribed) 0xFF334155.toInt() else 0xFFFF0000.toInt()
        canvas.drawRoundRect(btnRect, btnRect.height() * 0.5f, btnRect.height() * 0.5f, paint)

        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = (btnRect.height() * 0.48f).coerceIn(12f, 20f)
        canvas.drawText(
            if (subscribed) "সাবস্ক্রাইবড" else "সাবস্ক্রাইব করুন",
            btnRect.centerX() - if (subscribed) 14f else 0f,
            btnRect.centerY() + paint.textSize * 0.34f,
            paint
        )
        if (subscribed) {
            val ring = sin(t * 16f) * 14f
            SocialBrandIcons.drawBellIcon(canvas, btnRect.right - 26f, btnRect.centerY(), btnRect.height() * 0.52f, 0xFFFFE600.toInt(), ring)
        }
    }

    private fun drawReelsTikTokCard(
        canvas: Canvas, area: RectF, platform: SocialPlatform, typeface: Typeface, progress: Float, t: Float
    ) {
        val cr = 22f
        paint.shader = LinearGradient(
            area.left, area.top, area.right, area.bottom,
            intArrayOf(0xFF09090B.toInt(), 0xFF1E1B4B.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(area, cr, cr, paint)
        paint.shader = null
        stroke.color = platform.secondaryColorHex
        stroke.strokeWidth = 3.5f
        canvas.drawRoundRect(area, cr, cr, stroke)

        val lr = min(area.width(), area.height()) * 0.22f
        SocialBrandIcons.drawLogo(canvas, platform, area.centerX(), area.top + area.height() * 0.38f, lr)

        paint.color = Color.WHITE
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = (area.height() * 0.11f).coerceIn(12f, 20f)
        canvas.drawText(platform.displayName, area.centerX(), area.bottom - area.height() * 0.22f, paint)

        // Pulsing heart counter
        val hp = 1f + 0.15f * abs(sin(t * 6f))
        canvas.save()
        canvas.translate(area.right - 24f, area.bottom - area.height() * 0.44f)
        canvas.scale(hp, hp)
        paint.textSize = 20f
        canvas.drawText("❤️", 0f, 6f, paint)
        canvas.restore()

        // Mini progress bar at bottom
        val barY = area.bottom - 10f
        paint.color = 0x55FFFFFF
        canvas.drawRect(area.left + 16f, barY, area.right - 16f, barY + 4f, paint)
        paint.color = platform.secondaryColorHex
        val fill = (area.width() - 32f) * progress.coerceIn(0.1f, 1f)
        canvas.drawRect(area.left + 16f, barY, area.left + 16f + fill, barY + 4f, paint)
    }

    private fun drawChatCard(
        canvas: Canvas, area: RectF, platform: SocialPlatform, slide: MotionSlide, typeface: Typeface, progress: Float, t: Float
    ) {
        val cr = 20f
        paint.shader = null
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(area, cr, cr, paint)
        stroke.color = platform.primaryColorHex
        stroke.strokeWidth = 3.5f
        canvas.drawRoundRect(area, cr, cr, stroke)

        // Top app bar
        val hdrH = area.height() * 0.28f
        paint.color = platform.primaryColorHex
        rect.set(area.left, area.top, area.right, area.top + hdrH)
        canvas.drawRoundRect(rect, cr, cr, paint)
        SocialBrandIcons.drawLogo(canvas, platform, area.left + hdrH * 0.55f, area.top + hdrH * 0.5f, hdrH * 0.34f)
        paint.color = Color.WHITE
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = (hdrH * 0.44f).coerceIn(12f, 18f)
        canvas.drawText(platform.displayName, area.left + hdrH * 1.05f, area.top + hdrH * 0.65f, paint)

        // Incoming bubble
        val b1 = RectF(area.left + 14f, area.top + hdrH + 12f, area.right - area.width() * 0.20f, area.top + hdrH + area.height() * 0.28f)
        paint.color = 0xFF1E293B.toInt()
        canvas.drawRoundRect(b1, 14f, 14f, paint)
        paint.color = Color.WHITE
        paint.textSize = (area.height() * 0.088f).coerceIn(11f, 15f)
        val snippet = slide.text.take(18) + if (slide.text.length > 18) "…" else ""
        canvas.drawText(snippet, b1.left + 12f, b1.centerY() + paint.textSize * 0.35f, paint)

        // Outgoing bubble with blue double tick
        val b2 = RectF(area.left + area.width() * 0.28f, b1.bottom + 8f, area.right - 14f, area.bottom - 12f)
        paint.color = platform.secondaryColorHex
        canvas.drawRoundRect(b2, 14f, 14f, paint)
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.RIGHT
        val status = if (progress > 0.35f) "দেখেছি ✓✓" else "টাইপিং..."
        canvas.drawText(status, b2.right - 12f, b2.centerY() + paint.textSize * 0.34f, paint)
        paint.textAlign = Paint.Align.LEFT
        // Subtle animated dot on outgoing bubble
        paint.color = 0xFFBAE6FD.toInt()
        val dy = abs(sin(t * 7f)) * 3f
        canvas.drawCircle(b2.left + 16f, b2.centerY() - dy, 4f, paint)
    }

    private fun drawGenericBrandCard(
        canvas: Canvas, area: RectF, platform: SocialPlatform, typeface: Typeface, progress: Float, t: Float
    ) {
        val cr = 20f
        paint.shader = null
        paint.color = 0xEE0F172A.toInt()
        canvas.drawRoundRect(area, cr, cr, paint)
        stroke.color = platform.primaryColorHex
        stroke.strokeWidth = 3.5f
        canvas.drawRoundRect(area, cr, cr, stroke)

        val lr = min(area.height() * 0.28f, area.width() * 0.19f)
        SocialBrandIcons.drawLogo(canvas, platform, area.left + lr + 18f, area.centerY(), lr)
        val txtX = area.left + lr * 2f + 30f
        paint.color = Color.WHITE
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = (area.height() * 0.13f).coerceIn(13f, 22f)
        canvas.drawText(platform.displayName, txtX, area.centerY() - 4f, paint)
        paint.color = 0xFF94A3B8.toInt()
        paint.textSize = (area.height() * 0.095f).coerceIn(11f, 16f)
        canvas.drawText(platform.handle, txtX, area.centerY() + paint.textSize * 1.4f, paint)

        val glow = 0.5f + 0.5f * sin(t * 5f + progress * 4f)
        paint.color = Color.argb((120 + glow * 120).toInt(), 34, 211, 238)
        canvas.drawCircle(area.right - 18f, area.top + 18f, 6f + glow * 2f, paint)
    }
}
