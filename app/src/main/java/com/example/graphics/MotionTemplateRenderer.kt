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
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import com.example.data.AppScreenshotManager
import com.example.data.MotionSlide
import com.example.data.NewspaperTheme
import com.example.data.TransitionStyle
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin

/**
 * Unified 10-template motion graphics engine for MotionVideoPro.
 *
 * Supported `motion_style` keys:
 *  - title_reveal
 *  - card_stack
 *  - step_timeline
 *  - number_counter
 *  - compare_two
 *  - problem_solution
 *  - checklist
 *  - chart_grow
 *  - phone_mockup
 *  - quote
 *
 * Guarantees:
 *  - Ease-in-out cubic curve across all entrances & reveals.
 *  - Staggered element arrivals + subtle continuous camera zoom/pan.
 *  - Word-by-word Bengali-safe animation using StaticLayout + word spans (never splits conjuncts).
 *  - Safe-area margins for both 9:16 portrait and 16:9 landscape.
 *  - Shared rendering path between Compose live preview and offline MP4 export.
 */
object MotionTemplateRenderer {

    val ALL_MOTION_STYLES: List<Pair<String, String>> = listOf(
        "title_reveal" to "Title Reveal",
        "card_stack" to "Card Stack",
        "step_timeline" to "Step Timeline",
        "number_counter" to "Number Counter",
        "compare_two" to "Compare Two",
        "problem_solution" to "সমস্যা → সমাধান",
        "checklist" to "Checklist",
        "chart_grow" to "Chart Grow",
        "phone_mockup" to "Phone Mockup",
        "quote" to "Quote"
    )

    private val SUPPORTED_KEYS = ALL_MOTION_STYLES.map { it.first }.toSet()

    fun normalizeStyleKey(raw: String): String {
        val norm = raw.trim().lowercase().replace(" ", "_").replace("-", "_")
        return when {
            norm in SUPPORTED_KEYS -> norm
            norm.contains("title") -> "title_reveal"
            norm.contains("stack") -> "card_stack"
            norm.contains("timeline") || norm.contains("step") -> "step_timeline"
            norm.contains("counter") || norm.contains("number") -> "number_counter"
            norm.contains("compare") -> "compare_two"
            norm.contains("problem") || norm.contains("solution") -> "problem_solution"
            norm.contains("check") -> "checklist"
            norm.contains("chart") || norm.contains("graph") -> "chart_grow"
            norm.contains("phone") || norm.contains("mockup") -> "phone_mockup"
            norm.contains("quote") -> "quote"
            else -> ""
        }
    }

    fun isTemplateStyle(raw: String): Boolean = normalizeStyleKey(raw).isNotEmpty()

    /** Smooth ease-in-out cubic curve (0..1 -> 0..1). */
    fun easeInOutCubic(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        return if (t < 0.5f) {
            4f * t * t * t
        } else {
            1f - (-2f * t + 2f).pow(3) / 2f
        }
    }

    /** Safe-area content bounds protecting captions/UI on both 9:16 portrait and 16:9 landscape. */
    fun computeSafeArea(w: Float, h: Float): RectF {
        val isPortrait = h > w * 1.05f
        return if (isPortrait) {
            RectF(w * 0.075f, h * 0.115f, w * 0.925f, h * 0.865f)
        } else {
            RectF(w * 0.065f, h * 0.095f, w * 0.935f, h * 0.885f)
        }
    }

    /**
     * Applies smooth ease-in-out transition on scene entry.
     * Supports FADE, SLIDE, ZOOM, WIPE plus all legacy TransitionStyle values.
     * Returns true if a saveLayer/save was pushed that caller must restore.
     */
    fun applyTransition(
        canvas: Canvas,
        w: Float,
        h: Float,
        style: TransitionStyle,
        progress: Float,
        overlayScrimColor: Int = 0xFF041411.toInt()
    ): Float {
        if (style == TransitionStyle.NONE || progress >= 0.24f) return 1f
        val u = easeInOutCubic((progress / 0.24f).coerceIn(0f, 1f))
        when (style) {
            TransitionStyle.FADE -> {
                return u
            }
            TransitionStyle.SLIDE -> {
                canvas.translate((1f - u) * w * 0.48f, 0f)
                return (0.4f + 0.6f * u).coerceIn(0f, 1f)
            }
            TransitionStyle.ZOOM -> {
                val sc = 0.84f + 0.16f * u
                canvas.scale(sc, sc, w * 0.5f, h * 0.5f)
                return (0.35f + 0.65f * u).coerceIn(0f, 1f)
            }
            TransitionStyle.WIPE -> {
                canvas.clipRect(0f, 0f, (w * u).coerceAtLeast(1f), h)
                return 1f
            }
            TransitionStyle.WHIP_PAN -> {
                canvas.translate((1f - u) * w * 0.65f, 0f)
            }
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
            TransitionStyle.NONE -> Unit
        }
        return 1f
    }

    /** Draws a subtle smooth fade veil when TransitionStyle.FADE/SLIDE/ZOOM fades in. */
    fun drawTransitionVeil(canvas: Canvas, w: Float, h: Float, alphaKeep: Float, theme: NewspaperTheme) {
        if (alphaKeep >= 0.995f) return
        val veilAlpha = ((1f - alphaKeep).coerceIn(0f, 1f) * 245f).toInt()
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(theme.bgBottomHex, veilAlpha)
        }
        canvas.drawRect(0f, 0f, w, h, p)
    }

    fun renderTemplateFrame(
        canvas: Canvas,
        context: Context,
        width: Int,
        height: Int,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        beat: Float,
        showCharacters: Boolean = true,
        promoteApp: Boolean = false
    ) {
        val styleKey = normalizeStyleKey(slide.motionStyle)
        val w = width.toFloat()
        val h = height.toFloat()
        val isPortrait = h > w * 1.05f
        val theme = slide.theme
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        // Background gradient (uses slide theme — CASHFLOW_2027 gets rich emerald-obsidian studio look)
        drawTemplateBackdrop(canvas, w, h, theme, t, p, stroke)

        // Subtle continuous camera zoom + gentle pan
        val camZoom = 1.0f + 0.042f * easeInOutCubic(progress)
        val camPanX = sin(t * 0.55f) * w * 0.009f
        val camPanY = cos(t * 0.42f) * h * 0.007f

        canvas.save()
        canvas.translate(camPanX, camPanY)
        canvas.scale(camZoom, camZoom, w * 0.5f, h * 0.5f)
        val fadeKeep = applyTransition(canvas, w, h, slide.transitionStyle, progress)

        val safe = computeSafeArea(w, h)

        // Optional compact badge at top-left of safe area (never leaks app name when promoteApp=false)
        if (slide.headline.isNotBlank() && styleKey != "title_reveal" && styleKey != "quote") {
            val pillH = (min(w, h) * 0.056f).coerceIn(28f, 44f)
            val enter = easeInOutCubic((progress / 0.18f).coerceIn(0f, 1f))
            drawTagPill(
                canvas = canvas,
                text = slide.headline.take(36),
                left = safe.left,
                top = safe.top,
                maxWidth = safe.width() * 0.85f,
                height = pillH,
                bgColor = withAlpha(theme.cardBgHex, (enter * 238).toInt()),
                borderColor = withAlpha(theme.accentPrimaryHex, (enter * 255).toInt()),
                textColor = withAlpha(theme.accentSecondaryHex, (enter * 255).toInt()),
                tf = tf
            )
            safe.top += pillH + 14f
        }

        when (styleKey) {
            "title_reveal" -> drawTitleReveal(canvas, safe, isPortrait, slide, progress, t, tf, theme)
            "card_stack" -> drawCardStack(canvas, safe, isPortrait, slide, progress, t, tf, theme)
            "step_timeline" -> drawStepTimeline(canvas, safe, isPortrait, slide, progress, t, tf, theme)
            "number_counter" -> drawNumberCounter(canvas, safe, isPortrait, slide, progress, t, tf, theme)
            "compare_two" -> drawCompareTwo(canvas, safe, isPortrait, slide, progress, t, tf, theme)
            "problem_solution" -> drawProblemSolution(canvas, safe, isPortrait, slide, progress, t, tf, theme)
            "checklist" -> drawChecklist(canvas, safe, isPortrait, slide, progress, t, tf, theme)
            "chart_grow" -> drawChartGrow(canvas, safe, isPortrait, slide, progress, t, tf, theme)
            "phone_mockup" -> drawPhoneMockup(canvas, context, safe, isPortrait, slide, progress, t, tf, theme, promoteApp)
            "quote" -> drawQuote(canvas, safe, isPortrait, slide, progress, t, tf, theme)
            else -> drawTitleReveal(canvas, safe, isPortrait, slide, progress, t, tf, theme)
        }

        // Optional compact presenter character tucked cleanly at bottom-right for templates that have room
        if (showCharacters && styleKey in setOf("title_reveal", "quote", "number_counter", "checklist")) {
            val role = FullBodyCharacterRig.findById(slide.characterRoleId)
            val charH = if (isPortrait) h * 0.19f else h * 0.34f
            val charX = if (isPortrait) safe.right - charH * 0.32f else safe.right - charH * 0.35f
            val charY = safe.bottom - charH * 0.42f
            val enter = easeInOutCubic((progress / 0.25f).coerceIn(0f, 1f))
            canvas.save()
            canvas.translate((1f - enter) * charH * 0.5f, 0f)
            FullBodyCharacterRig.drawFullBody(
                canvas = canvas,
                spec = role,
                cx = charX,
                cy = charY,
                totalHeight = charH,
                t = t,
                beat = beat,
                expression = slide.characterExpression,
                isWalking = false,
                isSpeaking = true,
                pose = slide.pose,
                heldPropKey = slide.propKey
            )
            canvas.restore()
        }

        canvas.restore()
        drawTransitionVeil(canvas, w, h, fadeKeep, theme)
    }

    private fun drawTemplateBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        theme: NewspaperTheme,
        t: Float,
        p: Paint,
        stroke: Paint
    ) {
        p.shader = LinearGradient(
            0f, 0f, w, h,
            intArrayOf(theme.bgTopHex, theme.bgBottomHex),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, p)
        p.shader = null

        // Subtle glowing accent orbs for modern depth
        val pulse = 0.85f + 0.15f * sin(t * 1.1f)
        p.shader = RadialGradient(
            w * 0.18f, h * 0.22f, maxOf(w, h) * 0.42f * pulse,
            intArrayOf(withAlpha(theme.accentPrimaryHex, 52), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(w * 0.18f, h * 0.22f, maxOf(w, h) * 0.42f * pulse, p)

        p.shader = RadialGradient(
            w * 0.84f, h * 0.78f, maxOf(w, h) * 0.38f,
            intArrayOf(withAlpha(theme.accentSecondaryHex, 44), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(w * 0.84f, h * 0.78f, maxOf(w, h) * 0.38f, p)
        p.shader = null

        // Subtle diagonal studio grid lines for CashFlow 2027 / dark themes
        if (theme.isDark) {
            stroke.color = withAlpha(theme.accentPrimaryHex, 18)
            stroke.strokeWidth = 1.4f
            val step = (min(w, h) * 0.09f).coerceAtLeast(48f)
            var x = -h
            while (x < w + h) {
                canvas.drawLine(x, 0f, x + h * 0.38f, h, stroke)
                x += step
            }
        }
    }

    // 1. TITLE REVEAL — Bengali-safe word-by-word headline + accent bar + keyword chips
    private fun drawTitleReveal(
        canvas: Canvas,
        safe: RectF,
        isPortrait: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        theme: NewspaperTheme
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val mainText = slide.headline.ifBlank { slide.text }.trim()
        val subText = if (slide.headline.isNotBlank()) slide.text.trim() else ""

        val centerY = safe.centerY() - (if (subText.isNotBlank()) safe.height() * 0.06f else 0f)
        val barProgress = easeInOutCubic((progress / 0.28f).coerceIn(0f, 1f))
        val barMaxW = safe.width() * 0.34f
        val barY = centerY - safe.height() * 0.21f
        p.color = theme.accentSecondaryHex
        canvas.drawRoundRect(
            RectF(safe.centerX() - barMaxW * 0.5f * barProgress, barY, safe.centerX() + barMaxW * 0.5f * barProgress, barY + 8f),
            4f, 4f, p
        )

        val titleRect = RectF(safe.left, barY + 26f, safe.right, centerY + safe.height() * 0.14f)
        drawWordAnimatedText(
            canvas = canvas,
            text = mainText,
            area = titleRect,
            tf = tf,
            baseColor = theme.inkColorHex,
            highlightColor = theme.accentSecondaryHex,
            highlightBg = withAlpha(theme.accentPrimaryHex, 95),
            progress = (progress / 0.72f).coerceIn(0f, 1f),
            maxFontSize = if (isPortrait) 62f else 56f,
            minFontSize = 26f,
            align = Layout.Alignment.ALIGN_CENTER
        )

        if (subText.isNotBlank()) {
            val subEnter = easeInOutCubic(((progress - 0.22f) / 0.30f).coerceIn(0f, 1f))
            val subRect = RectF(safe.left + 12f, titleRect.bottom + 14f, safe.right - 12f, safe.bottom - safe.height() * 0.14f)
            canvas.save()
            canvas.translate(0f, (1f - subEnter) * 24f)
            drawWordAnimatedText(
                canvas = canvas,
                text = subText,
                area = subRect,
                tf = tf,
                baseColor = withAlpha(theme.subInkHex, (subEnter * 255).toInt()),
                highlightColor = theme.highlightWordHex,
                highlightBg = Color.TRANSPARENT,
                progress = ((progress - 0.18f) / 0.72f).coerceIn(0f, 1f),
                maxFontSize = if (isPortrait) 34f else 30f,
                minFontSize = 20f,
                align = Layout.Alignment.ALIGN_CENTER
            )
            canvas.restore()
        }

        drawKeywordChipsRow(canvas, safe, slide, progress, t, tf, theme)
    }

    // 2. CARD STACK — Staggered stacked glass cards with depth
    private fun drawCardStack(
        canvas: Canvas,
        safe: RectF,
        isPortrait: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        theme: NewspaperTheme
    ) {
        val items = extractItems(slide, fallbackMax = 3)
        val count = items.size.coerceIn(2, 4)
        val gap = if (isPortrait) 18f else 16f
        val availH = safe.height() * 0.88f
        val cardH = ((availH - gap * (count - 1)) / count).coerceIn(76f, 168f)
        val startTop = safe.centerY() - ((cardH * count + gap * (count - 1)) * 0.5f)
        val accents = intArrayOf(theme.accentPrimaryHex, theme.accentSecondaryHex, 0xFF38BDF8.toInt(), 0xFFA78BFA.toInt())

        for (i in 0 until count) {
            val local = easeInOutCubic(((progress - i * 0.12f) / 0.28f).coerceIn(0f, 1f))
            val alpha = (local * 255).toInt().coerceIn(0, 255)
            val tilt = (1f - local) * (if (i % 2 == 0) -3.5f else 3.5f)
            val shiftY = (1f - local) * 44f
            val floatY = sin(t * 1.9f + i * 0.9f) * 3f
            val top = startTop + i * (cardH + gap) + shiftY + floatY
            val inset = if (isPortrait) 0f else (i * 12f).coerceAtMost(30f)
            val card = RectF(safe.left + inset, top, safe.right - inset, top + cardH)
            val accent = accents[i % accents.size]

            canvas.save()
            canvas.rotate(tilt, card.centerX(), card.centerY())
            drawGlassCard(canvas, card, 22f, theme.cardBgHex, accent, alpha)

            // Number circle
            val r = min(cardH * 0.28f, 26f)
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(accent, alpha) }
            canvas.drawCircle(card.left + r + 20f, card.centerY(), r, p)
            p.color = withAlpha(0xFF061311.toInt(), alpha)
            p.typeface = tf
            p.isFakeBoldText = true
            p.textAlign = Paint.Align.CENTER
            p.textSize = r * 1.05f
            canvas.drawText(toBnDigit(i + 1), card.left + r + 20f, card.centerY() + p.textSize * 0.34f, p)

            val txtRect = RectF(card.left + r * 2f + 36f, card.top + 12f, card.right - 20f, card.bottom - 12f)
            drawStaticWrappedText(
                canvas, items[i], txtRect, tf,
                withAlpha(theme.inkColorHex, alpha),
                maxFontSize = if (isPortrait) 32f else 28f,
                minFontSize = 18f,
                align = Layout.Alignment.ALIGN_NORMAL
            )
            canvas.restore()
        }
    }

    // 3. STEP TIMELINE — Connected vertical (9:16) or horizontal (16:9) steps
    private fun drawStepTimeline(
        canvas: Canvas,
        safe: RectF,
        isPortrait: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        theme: NewspaperTheme
    ) {
        val items = extractItems(slide, fallbackMax = 4)
        val count = items.size.coerceIn(2, 4)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val lineProg = easeInOutCubic((progress / 0.75f).coerceIn(0f, 1f))

        if (isPortrait) {
            val axisX = safe.left + 38f
            val topY = safe.top + 36f
            val botY = safe.bottom - 36f
            stroke.color = withAlpha(theme.accentPrimaryHex, 190)
            stroke.strokeWidth = 6f
            canvas.drawLine(axisX, topY, axisX, topY + (botY - topY) * lineProg, stroke)

            val stepGap = (botY - topY) / (count - 1).coerceAtLeast(1)
            for (i in 0 until count) {
                val enter = easeInOutCubic(((progress - i * 0.14f) / 0.25f).coerceIn(0f, 1f))
                val alpha = (enter * 255).toInt()
                val cy = topY + i * stepGap
                val nodeR = 24f * (0.6f + 0.4f * enter)
                p.color = withAlpha(if (i == count - 1) theme.accentSecondaryHex else theme.accentPrimaryHex, alpha)
                canvas.drawCircle(axisX, cy, nodeR, p)
                p.color = withAlpha(0xFF041411.toInt(), alpha)
                p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER; p.textSize = 24f
                canvas.drawText(toBnDigit(i + 1), axisX, cy + 8f, p)

                val cardH = ((safe.height() * 0.72f) / count).coerceIn(72f, 130f)
                val shift = (1f - enter) * 32f
                val card = RectF(axisX + 42f + shift, cy - cardH * 0.5f, safe.right + shift, cy + cardH * 0.5f)
                drawGlassCard(canvas, card, 18f, theme.cardBgHex, theme.accentPrimaryHex, alpha)
                drawStaticWrappedText(
                    canvas, items[i], RectF(card.left + 16f, card.top + 8f, card.right - 16f, card.bottom - 8f),
                    tf, withAlpha(theme.inkColorHex, alpha), 28f, 17f, Layout.Alignment.ALIGN_NORMAL
                )
            }
        } else {
            val axisY = safe.centerY() - safe.height() * 0.12f
            val leftX = safe.left + 44f
            val rightX = safe.right - 44f
            stroke.color = withAlpha(theme.accentPrimaryHex, 190)
            stroke.strokeWidth = 6f
            canvas.drawLine(leftX, axisY, leftX + (rightX - leftX) * lineProg, axisY, stroke)

            val slotW = safe.width() / count
            for (i in 0 until count) {
                val enter = easeInOutCubic(((progress - i * 0.14f) / 0.25f).coerceIn(0f, 1f))
                val alpha = (enter * 255).toInt()
                val cx = safe.left + slotW * (i + 0.5f)
                val nodeR = 26f * (0.6f + 0.4f * enter)
                p.color = withAlpha(if (i == count - 1) theme.accentSecondaryHex else theme.accentPrimaryHex, alpha)
                canvas.drawCircle(cx, axisY, nodeR, p)
                p.color = withAlpha(0xFF041411.toInt(), alpha)
                p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER; p.textSize = 24f
                canvas.drawText(toBnDigit(i + 1), cx, axisY + 8f, p)

                val cardW = slotW - 18f
                val cardTop = axisY + 42f + (1f - enter) * 28f
                val card = RectF(cx - cardW * 0.5f, cardTop, cx + cardW * 0.5f, safe.bottom - 20f)
                drawGlassCard(canvas, card, 18f, theme.cardBgHex, theme.accentPrimaryHex, alpha)
                drawStaticWrappedText(
                    canvas, items[i], RectF(card.left + 12f, card.top + 12f, card.right - 12f, card.bottom - 12f),
                    tf, withAlpha(theme.inkColorHex, alpha), 26f, 16f, Layout.Alignment.ALIGN_CENTER
                )
            }
        }
    }

    // 4. NUMBER COUNTER — Hero animated counter + glowing progress arc
    private fun drawNumberCounter(
        canvas: Canvas,
        safe: RectF,
        isPortrait: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        theme: NewspaperTheme
    ) {
        val target = resolveCounterNumber(slide)
        val countEase = easeInOutCubic((progress / 0.65f).coerceIn(0f, 1f))
        val liveVal = (target * countEase).roundToLong()
        val displayStr = "${slide.counterPrefix}${formatNumberBnIfNeeded(liveVal, slide.text)}${slide.counterSuffix}"

        val ringR = min(safe.width(), safe.height()) * (if (isPortrait) 0.28f else 0.30f)
        val cx = safe.centerX()
        val cy = safe.top + safe.height() * 0.40f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }

        // Glow disc
        p.shader = RadialGradient(
            cx, cy, ringR * 1.45f,
            intArrayOf(withAlpha(theme.accentPrimaryHex, 70), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, ringR * 1.45f, p)
        p.shader = null

        // Track & animated arc
        val arcRect = RectF(cx - ringR, cy - ringR, cx + ringR, cy + ringR)
        stroke.strokeWidth = ringR * 0.12f
        stroke.color = withAlpha(theme.cardBgHex, 210)
        canvas.drawArc(arcRect, 0f, 360f, false, stroke)
        stroke.color = theme.accentSecondaryHex
        canvas.drawArc(arcRect, -90f, 360f * countEase, false, stroke)

        // Hero number
        p.typeface = tf
        p.isFakeBoldText = true
        p.color = theme.inkColorHex
        p.textAlign = Paint.Align.CENTER
        var numSize = ringR * 0.56f
        p.textSize = numSize
        while (p.measureText(displayStr) > ringR * 1.65f && numSize > 22f) {
            numSize -= 3f
            p.textSize = numSize
        }
        canvas.drawText(displayStr, cx, cy + numSize * 0.34f, p)

        // Supporting Bengali-safe word-animated text below ring
        val txtRect = RectF(safe.left, cy + ringR + 24f, safe.right, safe.bottom - 12f)
        drawWordAnimatedText(
            canvas, slide.text, txtRect, tf,
            theme.inkColorHex, theme.accentSecondaryHex, withAlpha(theme.accentPrimaryHex, 85),
            ((progress - 0.1f) / 0.75f).coerceIn(0f, 1f),
            maxFontSize = 36f, minFontSize = 20f, align = Layout.Alignment.ALIGN_CENTER
        )
    }

    // 5. COMPARE TWO — Split side-by-side (or stacked on narrow 9:16) VS cards
    private fun drawCompareTwo(
        canvas: Canvas,
        safe: RectF,
        isPortrait: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        theme: NewspaperTheme
    ) {
        val parts = extractComparePair(slide)
        val eLeft = easeInOutCubic((progress / 0.28f).coerceIn(0f, 1f))
        val eRight = easeInOutCubic(((progress - 0.16f) / 0.28f).coerceIn(0f, 1f))

        val firstRect: RectF
        val secondRect: RectF
        if (isPortrait) {
            val midY = safe.centerY()
            val gap = 36f
            firstRect = RectF(safe.left, safe.top + 16f + (1f - eLeft) * -32f, safe.right, midY - gap * 0.5f)
            secondRect = RectF(safe.left, midY + gap * 0.5f + (1f - eRight) * 32f, safe.right, safe.bottom - 16f)
        } else {
            val midX = safe.centerX()
            val gap = 34f
            firstRect = RectF(safe.left + (1f - eLeft) * -36f, safe.top + 20f, midX - gap * 0.5f, safe.bottom - 20f)
            secondRect = RectF(midX + gap * 0.5f + (1f - eRight) * 36f, safe.top + 20f, safe.right, safe.bottom - 20f)
        }

        drawGlassCard(canvas, firstRect, 22f, theme.cardBgHex, 0xFFEF4444.toInt(), (eLeft * 255).toInt())
        drawGlassCard(canvas, secondRect, 22f, theme.cardBgHex, theme.accentPrimaryHex, (eRight * 255).toInt())

        drawTagPill(canvas, "আগে / ভুল", firstRect.left + 16f, firstRect.top + 16f, firstRect.width() - 32f, 34f, 0xFF7F1D1D.toInt(), 0xFFEF4444.toInt(), Color.WHITE, tf)
        drawTagPill(canvas, "এখন / সঠিক", secondRect.left + 16f, secondRect.top + 16f, secondRect.width() - 32f, 34f, 0xFF065F46.toInt(), theme.accentPrimaryHex, 0xFFFDE047.toInt(), tf)

        drawStaticWrappedText(
            canvas, parts.first,
            RectF(firstRect.left + 18f, firstRect.top + 64f, firstRect.right - 18f, firstRect.bottom - 18f),
            tf, withAlpha(theme.inkColorHex, (eLeft * 255).toInt()), 32f, 18f, Layout.Alignment.ALIGN_CENTER
        )
        drawStaticWrappedText(
            canvas, parts.second,
            RectF(secondRect.left + 18f, secondRect.top + 64f, secondRect.right - 18f, secondRect.bottom - 18f),
            tf, withAlpha(theme.inkColorHex, (eRight * 255).toInt()), 32f, 18f, Layout.Alignment.ALIGN_CENTER
        )

        // VS badge
        val vsScale = easeInOutCubic(((progress - 0.12f) / 0.22f).coerceIn(0f, 1f))
        val vsR = 30f * vsScale
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = theme.accentSecondaryHex }
        canvas.drawCircle(safe.centerX(), safe.centerY(), vsR, p)
        p.color = 0xFF061311.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER; p.textSize = vsR * 0.72f
        canvas.drawText("VS", safe.centerX(), safe.centerY() + p.textSize * 0.34f, p)
    }

    // 6. PROBLEM SOLUTION — সমস্যা → কারণ → উপায় → ফলাফল 4-step flow
    private fun drawProblemSolution(
        canvas: Canvas,
        safe: RectF,
        isPortrait: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        theme: NewspaperTheme
    ) {
        val labels = listOf("সমস্যা", "কারণ", "উপায়", "ফলাফল")
        val colors = intArrayOf(0xFFEF4444.toInt(), 0xFFF59E0B.toInt(), 0xFF38BDF8.toInt(), 0xFF10B981.toInt())
        val items = extractFourStageFlow(slide)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 4f; strokeCap = Paint.Cap.ROUND }

        if (isPortrait) {
            val gap = 22f
            val cardH = ((safe.height() - gap * 3f) / 4f).coerceAtLeast(68f)
            for (i in 0..3) {
                val enter = easeInOutCubic(((progress - i * 0.15f) / 0.24f).coerceIn(0f, 1f))
                val alpha = (enter * 255).toInt()
                val top = safe.top + i * (cardH + gap) + (1f - enter) * 26f
                val card = RectF(safe.left, top, safe.right, top + cardH)
                drawGlassCard(canvas, card, 18f, theme.cardBgHex, colors[i], alpha)
                drawTagPill(canvas, labels[i], card.left + 14f, card.top + 10f, 140f, 30f, withAlpha(colors[i], (alpha * 0.35f).toInt()), withAlpha(colors[i], alpha), withAlpha(colors[i], alpha), tf)
                drawStaticWrappedText(
                    canvas, items[i],
                    RectF(card.left + 16f, card.top + 46f, card.right - 16f, card.bottom - 10f),
                    tf, withAlpha(theme.inkColorHex, alpha), 26f, 16f, Layout.Alignment.ALIGN_NORMAL
                )
                if (i < 3) {
                    val arrowAlpha = (easeInOutCubic(((progress - (i + 0.5f) * 0.15f) / 0.2f).coerceIn(0f, 1f)) * 255).toInt()
                    stroke.color = withAlpha(colors[i + 1], arrowAlpha)
                    val ax = card.centerX()
                    val ay1 = card.bottom + 2f
                    val ay2 = card.bottom + gap - 4f
                    canvas.drawLine(ax, ay1, ax, ay2, stroke)
                    canvas.drawLine(ax - 7f, ay2 - 7f, ax, ay2, stroke)
                    canvas.drawLine(ax + 7f, ay2 - 7f, ax, ay2, stroke)
                }
            }
        } else {
            val gap = 22f
            val cardW = ((safe.width() - gap * 3f) / 4f).coerceAtLeast(110f)
            val cardH = safe.height() * 0.68f
            val top = safe.centerY() - cardH * 0.5f
            for (i in 0..3) {
                val enter = easeInOutCubic(((progress - i * 0.15f) / 0.24f).coerceIn(0f, 1f))
                val alpha = (enter * 255).toInt()
                val left = safe.left + i * (cardW + gap)
                val card = RectF(left, top + (1f - enter) * 28f, left + cardW, top + cardH + (1f - enter) * 28f)
                drawGlassCard(canvas, card, 20f, theme.cardBgHex, colors[i], alpha)
                drawTagPill(canvas, labels[i], card.left + 12f, card.top + 14f, card.width() - 24f, 34f, withAlpha(colors[i], (alpha * 0.35f).toInt()), withAlpha(colors[i], alpha), withAlpha(colors[i], alpha), tf)
                drawStaticWrappedText(
                    canvas, items[i],
                    RectF(card.left + 12f, card.top + 60f, card.right - 12f, card.bottom - 14f),
                    tf, withAlpha(theme.inkColorHex, alpha), 24f, 15f, Layout.Alignment.ALIGN_CENTER
                )
                if (i < 3) {
                    stroke.color = withAlpha(colors[i + 1], alpha)
                    val ax1 = card.right + 3f
                    val ax2 = card.right + gap - 4f
                    val ay = card.centerY()
                    canvas.drawLine(ax1, ay, ax2, ay, stroke)
                    canvas.drawLine(ax2 - 6f, ay - 6f, ax2, ay, stroke)
                    canvas.drawLine(ax2 - 6f, ay + 6f, ax2, ay, stroke)
                }
            }
        }
    }

    // 7. CHECKLIST — Staggered animated checkmark items
    private fun drawChecklist(
        canvas: Canvas,
        safe: RectF,
        isPortrait: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        theme: NewspaperTheme
    ) {
        val items = extractItems(slide, fallbackMax = 4)
        val count = items.size.coerceIn(2, 5)
        val gap = 14f
        val rowH = ((safe.height() * 0.78f - gap * (count - 1)) / count).coerceIn(58f, 112f)
        val startTop = safe.top + 18f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 5f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }

        for (i in 0 until count) {
            val enter = easeInOutCubic(((progress - i * 0.13f) / 0.24f).coerceIn(0f, 1f))
            val alpha = (enter * 255).toInt()
            val row = RectF(safe.left + (1f - enter) * -32f, startTop + i * (rowH + gap), safe.right + (1f - enter) * -32f, startTop + i * (rowH + gap) + rowH)
            drawGlassCard(canvas, row, 18f, theme.cardBgHex, theme.accentPrimaryHex, alpha)

            val chkR = min(rowH * 0.30f, 24f)
            val cx = row.left + chkR + 20f
            val cy = row.centerY()
            p.color = withAlpha(theme.accentPrimaryHex, alpha)
            canvas.drawCircle(cx, cy, chkR * enter.coerceAtLeast(0.2f), p)

            val tickEase = easeInOutCubic(((progress - i * 0.13f - 0.10f) / 0.18f).coerceIn(0f, 1f))
            if (tickEase > 0.05f) {
                stroke.color = withAlpha(0xFF041411.toInt(), (tickEase * 255).toInt())
                val path = Path().apply {
                    moveTo(cx - chkR * 0.42f, cy + chkR * 0.04f)
                    lineTo(cx - chkR * 0.10f, cy + chkR * 0.34f)
                    lineTo(cx + chkR * 0.46f, cy - chkR * 0.30f)
                }
                canvas.drawPath(path, stroke)
            }

            drawStaticWrappedText(
                canvas, items[i],
                RectF(row.left + chkR * 2f + 36f, row.top + 8f, row.right - 18f, row.bottom - 8f),
                tf, withAlpha(theme.inkColorHex, alpha), 30f, 17f, Layout.Alignment.ALIGN_NORMAL
            )
        }
    }

    // 8. CHART GROW — Animated growing bars + trend line
    private fun drawChartGrow(
        canvas: Canvas,
        safe: RectF,
        isPortrait: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        theme: NewspaperTheme
    ) {
        val chartBox = RectF(safe.left, safe.top + 12f, safe.right, safe.top + safe.height() * 0.64f)
        drawGlassCard(canvas, chartBox, 22f, theme.cardBgHex, theme.accentPrimaryHex, 240)

        val inner = RectF(chartBox.left + 32f, chartBox.top + 36f, chartBox.right - 32f, chartBox.bottom - 44f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        // Axes & grid
        stroke.color = withAlpha(theme.subInkHex, 65)
        stroke.strokeWidth = 1.6f
        for (g in 0..3) {
            val gy = inner.top + g * (inner.height() / 3f)
            canvas.drawLine(inner.left, gy, inner.right, gy, stroke)
        }

        val values = floatArrayOf(0.28f, 0.46f, 0.62f, 0.78f, 0.96f)
        val labels = listOf("ধাপ ১", "ধাপ ২", "ধাপ ৩", "ধাপ ৪", "ফলাফল")
        val slotW = inner.width() / values.size
        val barW = slotW * 0.56f
        val linePath = Path()

        values.forEachIndexed { idx, frac ->
            val enter = easeInOutCubic(((progress - idx * 0.10f) / 0.32f).coerceIn(0f, 1f))
            val hBar = inner.height() * frac * enter
            val cx = inner.left + slotW * (idx + 0.5f)
            val barRect = RectF(cx - barW * 0.5f, inner.bottom - hBar, cx + barW * 0.5f, inner.bottom)
            val topColor = if (idx == values.lastIndex) theme.accentSecondaryHex else theme.accentPrimaryHex
            p.shader = LinearGradient(barRect.left, barRect.top, barRect.left, barRect.bottom, intArrayOf(topColor, withAlpha(topColor, 110)), null, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(barRect, 12f, 12f, p)
            p.shader = null

            if (idx == 0) linePath.moveTo(cx, barRect.top - 10f)
            else linePath.lineTo(cx, barRect.top - 10f)

            p.color = theme.subInkHex
            p.typeface = tf; p.textAlign = Paint.Align.CENTER; p.isFakeBoldText = true; p.textSize = 18f
            canvas.drawText(labels[idx], cx, inner.bottom + 24f, p)
        }

        stroke.color = theme.accentSecondaryHex
        stroke.strokeWidth = 4.5f
        canvas.drawPath(linePath, stroke)

        val txtRect = RectF(safe.left, chartBox.bottom + 18f, safe.right, safe.bottom - 10f)
        drawWordAnimatedText(
            canvas, slide.text, txtRect, tf,
            theme.inkColorHex, theme.accentSecondaryHex, withAlpha(theme.accentPrimaryHex, 90),
            progress, 34f, 18f, Layout.Alignment.ALIGN_CENTER
        )
    }

    // 9. PHONE MOCKUP — Phone bezel + screenshot + animated tap ripple + subtle zoom to tap spot
    private fun drawPhoneMockup(
        canvas: Canvas,
        context: Context,
        safe: RectF,
        isPortrait: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        theme: NewspaperTheme,
        promoteApp: Boolean
    ) {
        val phoneRect: RectF
        val textRect: RectF
        if (isPortrait) {
            val phH = safe.height() * 0.64f
            val phW = (phH * 0.50f).coerceAtMost(safe.width() * 0.72f)
            phoneRect = RectF(safe.centerX() - phW * 0.5f, safe.top + 6f, safe.centerX() + phW * 0.5f, safe.top + 6f + phH)
            textRect = RectF(safe.left, phoneRect.bottom + 18f, safe.right, safe.bottom)
        } else {
            val phH = safe.height() * 0.92f
            val phW = (phH * 0.52f).coerceAtMost(safe.width() * 0.36f)
            phoneRect = RectF(safe.left + 12f, safe.centerY() - phH * 0.5f, safe.left + 12f + phW, safe.centerY() + phH * 0.5f)
            textRect = RectF(phoneRect.right + 32f, safe.top + 20f, safe.right, safe.bottom - 20f)
        }

        val enter = easeInOutCubic((progress / 0.25f).coerceIn(0f, 1f))
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        // Tap point moves smoothly inside phone screen & zooms in around tap moment
        val tapXNorm = 0.54f
        val tapYNorm = 0.62f
        val zoomEase = easeInOutCubic(((progress - 0.35f) / 0.35f).coerceIn(0f, 1f))
        val screenZoom = 1.0f + zoomEase * 0.14f

        canvas.save()
        canvas.translate(0f, (1f - enter) * 32f + sin(t * 1.5f) * 3f)
        canvas.scale(0.92f + 0.08f * enter, 0.92f + 0.08f * enter, phoneRect.centerX(), phoneRect.centerY())

        val outerR = min(phoneRect.width(), phoneRect.height()) * 0.11f
        // Phone drop shadow
        p.color = 0x77000000
        canvas.drawRoundRect(RectF(phoneRect.left + 6f, phoneRect.top + 12f, phoneRect.right + 8f, phoneRect.bottom + 14f), outerR, outerR, p)
        // Phone metallic body
        p.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(phoneRect, outerR, outerR, p)
        stroke.color = theme.accentPrimaryHex
        stroke.strokeWidth = 3.5f
        canvas.drawRoundRect(phoneRect, outerR, outerR, stroke)

        val bezel = (phoneRect.width() * 0.048f).coerceAtLeast(8f)
        val screen = RectF(phoneRect.left + bezel, phoneRect.top + bezel * 1.4f, phoneRect.right - bezel, phoneRect.bottom - bezel * 1.4f)
        val screenR = (outerR - bezel * 0.6f).coerceAtLeast(10f)

        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(screen, screenR, screenR, Path.Direction.CW) })

        val tapCx = screen.left + screen.width() * tapXNorm
        val tapCy = screen.top + screen.height() * tapYNorm

        canvas.save()
        canvas.scale(screenZoom, screenZoom, tapCx, tapCy)

        // STRICT promote_app gating: only show app screenshots when promoteApp == true
        val bmp: Bitmap? = if (promoteApp) {
            AppScreenshotManager.ensureInitialized(context)
            val explicit = slide.promoImages.map { it.trim() }.filter { it.isNotEmpty() }
            if (explicit.isNotEmpty()) {
                val pickIdx = (progress * explicit.size).toInt().coerceIn(0, explicit.lastIndex)
                AppScreenshotManager.getBitmap(explicit[pickIdx], context)
                    ?: explicit.firstNotNullOfOrNull { AppScreenshotManager.getBitmap(it, context) }
            } else {
                AppScreenshotManager.getBitmapAt(slide.index, context)
            }
        } else null

        if (bmp != null && !bmp.isRecycled) {
            val srcRatio = bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)
            val dstRatio = screen.width() / screen.height().coerceAtLeast(1f)
            val dst = if (srcRatio > dstRatio) {
                val hh = screen.height()
                val ww = hh * srcRatio
                RectF(screen.centerX() - ww * 0.5f, screen.top, screen.centerX() + ww * 0.5f, screen.bottom)
            } else {
                val ww = screen.width()
                val hh = ww / srcRatio
                RectF(screen.left, screen.centerY() - hh * 0.5f, screen.right, screen.centerY() + hh * 0.5f)
            }
            p.isFilterBitmap = true
            canvas.drawBitmap(bmp, Rect(0, 0, bmp.width, bmp.height), dst, p)
        } else {
            // Neutral placeholder frame (never mentions app name or download when promoteApp == false)
            p.shader = LinearGradient(screen.left, screen.top, screen.right, screen.bottom, intArrayOf(theme.mastheadBgHex, theme.bgBottomHex), null, Shader.TileMode.CLAMP)
            canvas.drawRect(screen, p)
            p.shader = null
            drawStaticWrappedText(
                canvas,
                if (promoteApp) "স্ক্রিনশট যোগ করুন" else slide.headline.ifBlank { "মূল ধাপ" },
                RectF(screen.left + 16f, screen.top + screen.height() * 0.30f, screen.right - 16f, screen.bottom - screen.height() * 0.30f),
                tf, theme.inkColorHex, 26f, 16f, Layout.Alignment.ALIGN_CENTER
            )
        }

        // Animated tap ripple + highlight ring at tapped location
        val ripplePhase = ((t * 1.45f) % 1f)
        if (progress > 0.20f) {
            p.color = Color.argb(((1f - ripplePhase) * 140).toInt(), 253, 224, 71)
            canvas.drawCircle(tapCx, tapCy, 14f + ripplePhase * 42f, p)
            stroke.color = 0xFFFDE047.toInt()
            stroke.strokeWidth = 3.5f
            canvas.drawCircle(tapCx, tapCy, 18f, stroke)
            p.color = 0xEEFFFFFF.toInt()
            canvas.drawCircle(tapCx, tapCy, 8f, p)
        }
        canvas.restore()
        canvas.restore()

        // Speaker notch pill
        p.color = 0xFF020617.toInt()
        val notchW = phoneRect.width() * 0.28f
        canvas.drawRoundRect(
            RectF(phoneRect.centerX() - notchW * 0.5f, phoneRect.top + bezel * 0.45f, phoneRect.centerX() + notchW * 0.5f, phoneRect.top + bezel * 1.05f),
            8f, 8f, p
        )
        canvas.restore()

        drawWordAnimatedText(
            canvas, slide.text, textRect, tf,
            theme.inkColorHex, theme.accentSecondaryHex, withAlpha(theme.accentPrimaryHex, 90),
            progress, maxFontSize = if (isPortrait) 34f else 38f, minFontSize = 18f,
            align = if (isPortrait) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL
        )
    }

    // 10. QUOTE — Editorial oversized quote mark + word-by-word kinetic text
    private fun drawQuote(
        canvas: Canvas,
        safe: RectF,
        isPortrait: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        theme: NewspaperTheme
    ) {
        val box = RectF(safe.left, safe.top + safe.height() * 0.08f, safe.right, safe.bottom - safe.height() * 0.14f)
        val enter = easeInOutCubic((progress / 0.26f).coerceIn(0f, 1f))
        drawGlassCard(canvas, box, 28f, theme.cardBgHex, theme.accentSecondaryHex, (enter * 242).toInt())

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.typeface = tf; p.isFakeBoldText = true; p.color = withAlpha(theme.accentSecondaryHex, 190)
        p.textSize = min(box.width(), box.height()) * 0.34f
        canvas.drawText("“", box.left + 20f, box.top + p.textSize * 0.72f, p)

        val txtRect = RectF(box.left + 28f, box.top + 56f, box.right - 28f, box.bottom - 56f)
        drawWordAnimatedText(
            canvas, slide.text, txtRect, tf,
            theme.inkColorHex, theme.accentSecondaryHex, withAlpha(theme.accentPrimaryHex, 90),
            progress, 44f, 22f, Layout.Alignment.ALIGN_CENTER
        )

        val author = slide.speakerLabel.ifBlank { slide.headline }
        if (author.isNotBlank()) {
            p.color = theme.accentPrimaryHex
            p.textSize = 24f
            p.textAlign = Paint.Align.CENTER
            canvas.drawText("— $author", box.centerX(), box.bottom - 20f, p)
        }
    }

    /**
     * Bengali-safe WORD-BY-WORD animated text renderer.
     * Splits strictly on whitespace so Bengali conjuncts (যুক্তাক্ষর) are NEVER broken.
     */
    private fun drawWordAnimatedText(
        canvas: Canvas,
        text: String,
        area: RectF,
        tf: Typeface,
        baseColor: Int,
        highlightColor: Int,
        highlightBg: Int,
        progress: Float,
        maxFontSize: Float,
        minFontSize: Float,
        align: Layout.Alignment
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val words = clean.split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return

        val eased = easeInOutCubic(progress)
        val visibleCount = (eased * words.size).toInt().coerceIn(1, words.size)
        val activeIdx = (visibleCount - 1).coerceIn(0, words.lastIndex)

        val span = SpannableString(clean)
        var cursor = 0
        words.forEachIndexed { idx, word ->
            val start = clean.indexOf(word, startIndex = cursor).coerceAtLeast(0)
            val end = (start + word.length).coerceAtMost(clean.length)
            cursor = end
            if (end > start) {
                span.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                when {
                    idx < activeIdx -> {
                        span.setSpan(ForegroundColorSpan(baseColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                    idx == activeIdx -> {
                        span.setSpan(ForegroundColorSpan(highlightColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        if (Color.alpha(highlightBg) > 0) {
                            span.setSpan(BackgroundColorSpan(highlightBg), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        }
                    }
                    else -> {
                        // Future words stay softly translucent so layout never jumps while keeping conjuncts intact
                        span.setSpan(ForegroundColorSpan(withAlpha(baseColor, 62)), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                }
            }
        }

        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            isFakeBoldText = true
            color = baseColor
        }
        val availW = area.width().toInt().coerceAtLeast(60)
        val availH = area.height().toInt().coerceAtLeast(40)
        var size = maxFontSize
        var layout: StaticLayout
        while (true) {
            tp.textSize = size
            layout = StaticLayout.Builder.obtain(span, 0, span.length, tp, availW)
                .setAlignment(align)
                .setLineSpacing(size * 0.22f, 1.0f)
                .setIncludePad(false)
                .build()
            if (layout.height <= availH || size <= minFontSize) break
            size -= 2f
        }
        canvas.save()
        canvas.translate(area.left, area.centerY() - layout.height * 0.5f)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawStaticWrappedText(
        canvas: Canvas,
        text: String,
        area: RectF,
        tf: Typeface,
        color: Int,
        maxFontSize: Float,
        minFontSize: Float,
        align: Layout.Alignment
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            isFakeBoldText = true
            this.color = color
        }
        val availW = area.width().toInt().coerceAtLeast(40)
        val availH = area.height().toInt().coerceAtLeast(24)
        var size = maxFontSize
        var layout: StaticLayout
        while (true) {
            tp.textSize = size
            layout = StaticLayout.Builder.obtain(clean, 0, clean.length, tp, availW)
                .setAlignment(align)
                .setLineSpacing(size * 0.18f, 1.0f)
                .setIncludePad(false)
                .build()
            if (layout.height <= availH || size <= minFontSize) break
            size -= 2f
        }
        canvas.save()
        canvas.translate(area.left, area.centerY() - layout.height * 0.5f)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawGlassCard(
        canvas: Canvas,
        rect: RectF,
        radius: Float,
        bgColor: Int,
        borderColor: Int,
        alpha: Int
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.argb((alpha * 0.36f).toInt(), 0, 0, 0)
        canvas.drawRoundRect(RectF(rect.left + 3f, rect.top + 6f, rect.right + 3f, rect.bottom + 8f), radius, radius, p)
        p.color = withAlpha(bgColor, (alpha * 0.92f).toInt())
        canvas.drawRoundRect(rect, radius, radius, p)
        val st = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.8f
            color = withAlpha(borderColor, alpha)
        }
        canvas.drawRoundRect(rect, radius, radius, st)
    }

    private fun drawTagPill(
        canvas: Canvas,
        text: String,
        left: Float,
        top: Float,
        maxWidth: Float,
        height: Float,
        bgColor: Int,
        borderColor: Int,
        textColor: Int,
        tf: Typeface
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            isFakeBoldText = true
            textSize = height * 0.48f
        }
        val tw = p.measureText(text).coerceAtMost(maxWidth - 28f)
        val rect = RectF(left, top, left + (tw + 30f).coerceAtMost(maxWidth), top + height)
        p.color = bgColor
        canvas.drawRoundRect(rect, height * 0.5f, height * 0.5f, p)
        val st = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = borderColor
        }
        canvas.drawRoundRect(rect, height * 0.5f, height * 0.5f, st)
        p.color = textColor
        p.textAlign = Paint.Align.CENTER
        val ellipsized = android.text.TextUtils.ellipsize(text, TextPaint(p), rect.width() - 18f, android.text.TextUtils.TruncateAt.END).toString()
        canvas.drawText(ellipsized, rect.centerX(), rect.centerY() + p.textSize * 0.34f, p)
    }

    private fun drawKeywordChipsRow(
        canvas: Canvas,
        safe: RectF,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        theme: NewspaperTheme
    ) {
        val kws = slide.highlightedKeywords.filter { it.isNotBlank() }.take(3)
        if (kws.isEmpty()) return
        val chipH = 38f
        val y = safe.bottom - chipH - 8f
        var x = safe.left
        kws.forEachIndexed { i, kw ->
            val enter = easeInOutCubic(((progress - 0.18f - i * 0.10f) / 0.22f).coerceIn(0f, 1f))
            if (enter <= 0.02f) return@forEachIndexed
            val alpha = (enter * 255).toInt()
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; isFakeBoldText = true; textSize = 18f }
            val w = (p.measureText(kw) + 32f).coerceAtMost(safe.width() * 0.45f)
            if (x + w > safe.right) return@forEachIndexed
            drawTagPill(
                canvas, kw, x, y + sin(t * 2.5f + i) * 2f, w, chipH,
                withAlpha(theme.cardBgHex, alpha),
                withAlpha(theme.accentPrimaryHex, alpha),
                withAlpha(theme.accentSecondaryHex, alpha),
                tf
            )
            x += w + 10f
        }
    }

    private fun extractItems(slide: MotionSlide, fallbackMax: Int): List<String> {
        val kws = slide.highlightedKeywords.map { it.trim() }.filter { it.isNotEmpty() }
        if (kws.size >= 2) return kws.take(fallbackMax)
        val split = slide.text.split(Regex("[।,.|;\\n→]+")).map { it.trim() }.filter { it.length >= 3 }
        if (split.size >= 2) return split.take(fallbackMax)
        val fallback = (kws + listOf(slide.text.trim())).filter { it.isNotBlank() }
        return if (fallback.size >= 2) fallback.take(fallbackMax) else listOf(slide.headline.ifBlank { "মূল বিষয়" }, slide.text.ifBlank { "বিস্তারিত তথ্য" })
    }

    private fun extractComparePair(slide: MotionSlide): Pair<String, String> {
        val kws = slide.highlightedKeywords.filter { it.isNotBlank() }
        if (kws.size >= 2) return kws[0] to kws[1]
        val split = slide.text.split(Regex("বনাম|vs|VS|→|[।;\\n]")).map { it.trim() }.filter { it.isNotBlank() }
        return if (split.size >= 2) split[0] to split[1]
        else "আগের পদ্ধতি" to slide.text.ifBlank { "নতুন কার্যকর উপায়" }
    }

    private fun extractFourStageFlow(slide: MotionSlide): List<String> {
        val kws = slide.highlightedKeywords.filter { it.isNotBlank() }
        val parts = if (kws.size >= 4) kws else slide.text.split(Regex("→|->|[।,;\\n]+")).map { it.trim() }.filter { it.isNotBlank() }
        return listOf(
            parts.getOrNull(0) ?: "সমস্যা চিহ্নিত করুন",
            parts.getOrNull(1) ?: "মূল কারণ খুঁজে বের করুন",
            parts.getOrNull(2) ?: "সঠিক সমাধান প্রয়োগ করুন",
            parts.getOrNull(3) ?: "স্থায়ী সাফল্য অর্জন করুন"
        )
    }

    private fun resolveCounterNumber(slide: MotionSlide): Long {
        if (slide.counterValue > 0L) return slide.counterValue
        val eng = slide.text.map { ch ->
            when (ch) {
                '০' -> '0'; '১' -> '1'; '২' -> '2'; '৩' -> '3'; '৪' -> '4'
                '৫' -> '5'; '৬' -> '6'; '৭' -> '7'; '৮' -> '8'; '৯' -> '9'
                else -> ch
            }
        }.joinToString("")
        val match = Regex("\\d{1,12}").find(eng)
        return match?.value?.toLongOrNull() ?: 100L
    }

    private fun formatNumberBnIfNeeded(num: Long, sampleText: String): String {
        val raw = num.toString()
        val hasBn = sampleText.any { it in '০'..'৯' }
        return if (!hasBn) raw else raw.map { ch ->
            when (ch) {
                '0' -> '০'; '1' -> '১'; '2' -> '২'; '3' -> '৩'; '4' -> '৪'
                '5' -> '৫'; '6' -> '৬'; '7' -> '৭'; '8' -> '৮'; '9' -> '৯'
                else -> ch
            }
        }.joinToString("")
    }

    private fun toBnDigit(n: Int): String = formatNumberBnIfNeeded(n.toLong(), "০")

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
