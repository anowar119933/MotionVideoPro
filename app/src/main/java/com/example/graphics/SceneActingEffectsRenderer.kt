package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import com.example.data.ActingMood
import com.example.data.MotionSlide
import com.example.data.PipeScriptParser
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Modular visual acting & mood synchronization effects for the Auto-Scene Engine:
 * - Sunburst / textured 2D explainer canvas ("হিসাব / লাভ / ক্ষতি / টিপস / ২০২৭")
 * - Mood lighting washes & alert borders (Happy/Success glow, Sad/Failure dim cool wash, Scam/Warning red border)
 * - White cloud thought-bubble (চিন্তার মেঘ) displaying visualized goal icons on Dream/Plan slides
 * - Circular pop-up callout icons beside the Presenter/Narrator in Host Mode
 * - Ambient pecking chickens on rural tin-shed house / courtyard scenes
 */
object SceneActingEffectsRenderer {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        isFakeBoldText = true
    }
    private val path = Path()
    private val rect = RectF()

    /**
     * Draws a warm, textured 2D sunburst explainer canvas when slides cover
     * calculations, profit/loss, tips, budgets, or 2027 income guides.
     */
    fun drawSunburstExplainerBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        slide: MotionSlide,
        t: Float,
        beat: Float,
        tf: Typeface
    ) {
        val mood = PipeScriptParser.detectActingMood(slide.text, slide.settingDetails, slide.characterExpression)
        val topColor = when (mood) {
            ActingMood.WARNING_SCAM -> 0xFF450A0A.toInt()
            ActingMood.SAD_FAILURE -> 0xFF1E293B.toInt()
            ActingMood.SUCCESS -> 0xFF064E3B.toInt()
            else -> 0xFF1E1B4B.toInt()
        }
        val midColor = when (mood) {
            ActingMood.WARNING_SCAM -> 0xFF7F1D1D.toInt()
            ActingMood.SAD_FAILURE -> 0xFF334155.toInt()
            ActingMood.SUCCESS -> 0xFF047857.toInt()
            else -> 0xFF0F766E.toInt()
        }
        val rayColor = when (mood) {
            ActingMood.WARNING_SCAM -> 0x26FCA5A5
            ActingMood.SAD_FAILURE -> 0x1A94A3B8
            ActingMood.SUCCESS -> 0x2EFDE047
            else -> 0x2AFBBF24
        }

        // Rich radial gradient base
        val cx = w * 0.52f
        val cy = h * 0.44f
        val radius = maxOf(w, h) * 0.92f
        fill.shader = RadialGradient(
            cx, cy, radius,
            intArrayOf(midColor, topColor, 0xFF090D16.toInt()),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, fill)
        fill.shader = null

        // Slow rotating sunburst rays
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(t * 4.5f)
        fill.color = rayColor
        val rayCount = 16
        val angleStep = 360f / rayCount
        for (i in 0 until rayCount) {
            val a0 = Math.toRadians((i * angleStep).toDouble())
            val a1 = Math.toRadians((i * angleStep + angleStep * 0.46f).toDouble())
            path.reset()
            path.moveTo(0f, 0f)
            path.lineTo((cos(a0) * radius).toFloat(), (sin(a0) * radius).toFloat())
            path.lineTo((cos(a1) * radius).toFloat(), (sin(a1) * radius).toFloat())
            path.close()
            canvas.drawPath(path, fill)
        }
        canvas.restore()

        // Subtle textured newsprint dot/line overlay
        stroke.color = Color.argb(18, 255, 255, 255)
        stroke.strokeWidth = 1.2f
        val step = (min(w, h) * 0.055f).coerceIn(22f, 44f)
        var y = step
        while (y < h) {
            canvas.drawLine(0f, y, w, y, stroke)
            y += step
        }

        // Corner currency & mini bar-chart motif so financial/tip slides feel hand-crafted
        val barBaseY = h * 0.86f
        val barLeft = w * 0.05f
        val barW = (min(w, h) * 0.018f).coerceIn(8f, 18f)
        val barGap = barW * 0.55f
        val heights = floatArrayOf(0.32f, 0.54f, 0.44f, 0.78f, 0.96f)
        val maxBarH = h * 0.14f
        heights.forEachIndexed { idx, frac ->
            val pulse = 1f + sin(t * 2.5f + idx * 0.6f) * 0.06f + beat * 0.08f
            val bh = maxBarH * frac * pulse
            fill.color = if (idx >= 3) 0x38FBBF24 else 0x2638BDF8
            val bx = barLeft + idx * (barW + barGap)
            rect.set(bx, barBaseY - bh, bx + barW, barBaseY)
            canvas.drawRoundRect(rect, 4f, 4f, fill)
        }

        // Subtle top newspaper-style pill badge (non-wrapping)
        val badgeLabel = when {
            slide.text.contains("২০২৭") || slide.settingDetails.contains("২০২৭") -> "📊 ২০২৭ গাইড ও হিসাব"
            slide.text.contains("লাভ") || slide.text.contains("ক্ষতি") -> "💰 লাভ-ক্ষতি বিশ্লেষণ"
            else -> "💡 গুরুত্বপূর্ণ টিপস"
        }
        drawNonWrappingPill(
            canvas = canvas,
            label = badgeLabel,
            cx = w * 0.5f,
            cy = h * 0.062f,
            bgColor = 0xE60F172A.toInt(),
            borderColor = 0xFFFBBF24.toInt(),
            textColor = 0xFFFDE047.toInt(),
            textSize = (min(w, h) * 0.025f).coerceIn(13f, 22f),
            tf = tf,
            maxWidth = w * 0.72f
        )
    }

    /**
     * Applies synchronized mood lighting washes, pulsing red alert borders,
     * and compact corner check/cross badges across the full frame.
     */
    fun drawMoodLightingAndFrame(
        canvas: Canvas,
        w: Float,
        h: Float,
        slide: MotionSlide,
        tf: Typeface,
        t: Float,
        progress: Float
    ) {
        val mood = PipeScriptParser.detectActingMood(slide.text, slide.settingDetails, slide.characterExpression)
        val minDim = min(w, h)
        when (mood) {
            ActingMood.SUCCESS -> {
                // Bright warm golden-emerald lift glow
                fill.shader = RadialGradient(
                    w * 0.5f, h * 0.35f, maxOf(w, h) * 0.72f,
                    intArrayOf(Color.argb(38, 250, 204, 21), Color.argb(24, 16, 185, 129), Color.TRANSPARENT),
                    floatArrayOf(0f, 0.52f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, fill)
                fill.shader = null
                // Crisp pulsing green checkmark corner badge
                val br = (minDim * 0.036f).coerceIn(18f, 32f)
                val pop = 0.92f + 0.10f * abs(sin(t * 3.5f))
                drawStatusDisc(canvas, w - br - w * 0.03f, h * 0.115f, br * pop, 0xFF10B981.toInt(), isCheck = true)
            }
            ActingMood.SAD_FAILURE -> {
                // Dim / cool desaturated blue-slate tone
                fill.color = Color.argb(72, 15, 23, 42)
                canvas.drawRect(0f, 0f, w, h, fill)
                fill.shader = LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(Color.argb(54, 30, 58, 138), Color.argb(22, 51, 65, 85), Color.argb(80, 2, 6, 23)),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, fill)
                fill.shader = null
                val br = (minDim * 0.034f).coerceIn(17f, 30f)
                drawStatusDisc(canvas, w - br - w * 0.03f, h * 0.115f, br, 0xFFEF4444.toInt(), isCheck = false)
            }
            ActingMood.WARNING_SCAM -> {
                // Pulsing red alert frame & subtle corner warning pill
                val pulse = 0.5f + 0.5f * sin(t * 7.5f)
                val borderAlpha = (120 + pulse * 125).toInt().coerceIn(80, 250)
                val borderW = (minDim * 0.012f).coerceIn(6f, 14f)
                stroke.color = Color.argb(borderAlpha, 239, 68, 68)
                stroke.strokeWidth = borderW
                rect.set(borderW * 0.5f, borderW * 0.5f, w - borderW * 0.5f, h - borderW * 0.5f)
                canvas.drawRoundRect(rect, 18f, 18f, stroke)

                // Soft red inner alert wash at edges
                fill.shader = RadialGradient(
                    w * 0.5f, h * 0.5f, maxOf(w, h) * 0.68f,
                    intArrayOf(Color.TRANSPARENT, Color.argb((30 + pulse * 36).toInt(), 220, 38, 38)),
                    floatArrayOf(0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, fill)
                fill.shader = null

                val br = (minDim * 0.036f).coerceIn(18f, 32f)
                drawStatusDisc(canvas, w - br - w * 0.03f, h * 0.115f, br, 0xFFDC2626.toInt(), isCheck = false)

                val entry = (progress / 0.18f).coerceIn(0.4f, 1f)
                canvas.save()
                canvas.scale(entry, entry, w * 0.18f, h * 0.115f)
                drawNonWrappingPill(
                    canvas = canvas,
                    label = "⚠️ সতর্কবার্তা",
                    cx = w * 0.18f,
                    cy = h * 0.115f,
                    bgColor = 0xE6DC2626.toInt(),
                    borderColor = 0xFFFECACA.toInt(),
                    textColor = Color.WHITE,
                    textSize = (minDim * 0.023f).coerceIn(12f, 20f),
                    tf = tf,
                    maxWidth = w * 0.42f
                )
                canvas.restore()
            }
            ActingMood.DREAM_PLAN, ActingMood.NEUTRAL -> {}
        }
    }

    /**
     * Renders a crisp white cartoon cloud thought-bubble (চিন্তার মেঘ) anchored
     * near the upper corner of the character stage, displaying the visualized goal icon & label.
     */
    fun drawDreamThoughtBubble(
        canvas: Canvas,
        stageRect: RectF,
        slide: MotionSlide,
        tf: Typeface,
        t: Float,
        progress: Float
    ) {
        val mood = PipeScriptParser.detectActingMood(slide.text, slide.settingDetails, slide.characterExpression)
        if (mood != ActingMood.DREAM_PLAN) return

        val (goalEmoji, goalLabel) = PipeScriptParser.resolveThoughtGoal(slide.text, slide.settingDetails)
        val entry = ((progress / 0.25f).coerceIn(0f, 1f)).let { it * it * (3f - 2f * it) }
        val bob = sin(t * 2.4f) * 4f

        val bubbleW = (stageRect.width() * 0.44f).coerceIn(118f, 200f)
        val bubbleH = (bubbleW * 0.58f).coerceIn(68f, 112f)
        val cx = (stageRect.right - bubbleW * 0.56f).coerceIn(stageRect.left + bubbleW * 0.55f, stageRect.right - bubbleW * 0.52f)
        val cy = stageRect.top + bubbleH * 0.58f + 8f + bob

        canvas.save()
        canvas.scale(entry, entry, cx, cy)

        // Trailing small thought dots leading from character head toward cloud
        val dotR1 = (bubbleH * 0.075f).coerceIn(5f, 10f)
        val dotR2 = dotR1 * 1.45f
        val d1x = cx - bubbleW * 0.40f
        val d1y = cy + bubbleH * 0.62f
        val d2x = cx - bubbleW * 0.28f
        val d2y = cy + bubbleH * 0.44f
        drawCloudDot(canvas, d1x, d1y, dotR1)
        drawCloudDot(canvas, d2x, d2y, dotR2)

        // Soft drop shadow
        fill.color = 0x350F172A
        drawCloudBody(canvas, cx + 3f, cy + 5f, bubbleW, bubbleH, isStroke = false)

        // Crisp white cloud body + sky-blue cartoon ink outline
        fill.color = 0xFFFDFEFE.toInt()
        drawCloudBody(canvas, cx, cy, bubbleW, bubbleH, isStroke = false)
        stroke.color = 0xFF0284C7.toInt()
        stroke.strokeWidth = 3f
        drawCloudBody(canvas, cx, cy, bubbleW, bubbleH, isStroke = true)

        // Goal Emoji inside cloud
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = tf
        textPaint.textSize = (bubbleH * 0.44f).coerceIn(24f, 44f)
        textPaint.color = 0xFF0F172A.toInt()
        val emojiBaseline = cy - bubbleH * 0.02f - (textPaint.descent() + textPaint.ascent()) * 0.5f
        canvas.drawText(goalEmoji, cx, emojiBaseline, textPaint)

        // Non-wrapping short Bengali goal label below emoji
        drawFittedSingleLine(
            canvas = canvas,
            text = goalLabel,
            cx = cx,
            cy = cy + bubbleH * 0.28f,
            maxWidth = bubbleW * 0.80f,
            baseSize = (bubbleH * 0.17f).coerceIn(10f, 16f),
            color = 0xFF0C4A6E.toInt(),
            tf = tf
        )
        canvas.restore()
    }

    /**
     * Renders floating circular pop-up callout icons beside the Presenter/Narrator
     * when running in Narrator / Host Mode.
     */
    fun drawNarratorCalloutBubbles(
        canvas: Canvas,
        stageRect: RectF,
        slide: MotionSlide,
        tf: Typeface,
        t: Float,
        progress: Float
    ) {
        val isNarrator = PipeScriptParser.isNarratorExplanatoryLine(slide.text, slide.speakerLabel) ||
            slide.characterRoleId == "narrator"
        if (!isNarrator) return

        val icons = (listOf(slide.emoji) + slide.extraEmojis)
            .filter { it.isNotBlank() }
            .distinct()
            .take(3)
        if (icons.isEmpty()) return

        val r = (min(stageRect.width(), stageRect.height()) * 0.075f).coerceIn(18f, 34f)
        val anchorX = stageRect.right - r - 12f
        val baseTop = stageRect.top + r + 16f
        val gapY = r * 2.35f

        icons.forEachIndexed { idx, emoji ->
            val delay = idx * 0.16f
            val localP = ((progress - delay) / 0.22f).coerceIn(0f, 1f)
            if (localP <= 0.02f) return@forEachIndexed
            val popScale = localP * (1f + 0.12f * sin(localP * Math.PI).toFloat())
            val floatY = sin(t * 2.6f + idx * 1.3f) * 4f
            val cx = anchorX - (if (idx == 1) r * 0.85f else 0f)
            val cy = baseTop + idx * gapY + floatY
            if (cy + r > stageRect.bottom - 20f) return@forEachIndexed

            canvas.save()
            canvas.scale(popScale, popScale, cx, cy)
            // Soft outer glow
            fill.color = 0x400F172A
            canvas.drawCircle(cx + 2f, cy + 4f, r, fill)
            fill.color = 0xF5FFFFFF.toInt()
            canvas.drawCircle(cx, cy, r, fill)
            stroke.color = when (idx % 3) {
                0 -> 0xFF06B6D4.toInt()
                1 -> 0xFFF59E0B.toInt()
                else -> 0xFF10B981.toInt()
            }
            stroke.strokeWidth = 3f
            canvas.drawCircle(cx, cy, r, stroke)

            textPaint.textAlign = Paint.Align.CENTER
            textPaint.typeface = tf
            textPaint.textSize = r * 1.05f
            textPaint.color = 0xFF0F172A.toInt()
            val bl = cy - (textPaint.descent() + textPaint.ascent()) * 0.5f
            canvas.drawText(emoji, cx, bl, textPaint)
            canvas.restore()
        }
    }

    /**
     * Lightweight animated pecking chickens drawn along the lower yard floor
     * when rural tin-shed house / village courtyard scenes are active.
     */
    fun drawRuralChickensOverlay(
        canvas: Canvas,
        w: Float,
        h: Float,
        sceneText: String,
        settingDetails: String,
        t: Float
    ) {
        if (!PipeScriptParser.shouldDrawRuralChickens(sceneText, settingDetails)) return
        val scale = (min(w, h) * 0.032f).coerceIn(14f, 28f)
        val groundY = h * 0.86f
        val chickens = listOf(
            Triple(0.18f, 0.0f, 0xFFFEF3C7.toInt()),
            Triple(0.28f, 1.4f, 0xFFEA580C.toInt()),
            Triple(0.76f, 2.7f, 0xFFFFFFFF.toInt())
        )
        chickens.forEach { (fracX, phase, bodyColor) ->
            val driftX = sin(t * 0.45f + phase) * w * 0.028f
            val cx = w * fracX + driftX
            val facing = if (cos(t * 0.45f + phase) >= 0f) 1f else -1f
            val peck = (sin(t * 5.2f + phase).coerceAtLeast(0f)) * 22f

            canvas.save()
            canvas.translate(cx, groundY)
            canvas.scale(facing, 1f)

            // Shadow
            fill.color = 0x3A000000
            rect.set(-scale * 0.6f, scale * 0.25f, scale * 0.6f, scale * 0.48f)
            canvas.drawOval(rect, fill)

            // Legs
            stroke.color = 0xFFD97706.toInt()
            stroke.strokeWidth = (scale * 0.10f).coerceAtLeast(1.8f)
            canvas.drawLine(-scale * 0.12f, scale * 0.08f, -scale * 0.16f, scale * 0.36f, stroke)
            canvas.drawLine(scale * 0.14f, scale * 0.08f, scale * 0.18f, scale * 0.36f, stroke)

            // Body + pecking rotation
            canvas.save()
            canvas.rotate(peck, 0f, 0f)
            fill.color = bodyColor
            rect.set(-scale * 0.52f, -scale * 0.34f, scale * 0.48f, scale * 0.18f)
            canvas.drawOval(rect, fill)
            // Wing accent
            stroke.color = 0x66451A03
            stroke.strokeWidth = 1.6f
            canvas.drawArc(RectF(-scale * 0.26f, -scale * 0.20f, scale * 0.18f, scale * 0.08f), 10f, 160f, false, stroke)
            // Head
            fill.color = bodyColor
            canvas.drawCircle(scale * 0.42f, -scale * 0.38f, scale * 0.22f, fill)
            // Red comb
            fill.color = 0xFFDC2626.toInt()
            canvas.drawCircle(scale * 0.38f, -scale * 0.58f, scale * 0.09f, fill)
            // Beak
            path.reset()
            path.moveTo(scale * 0.58f, -scale * 0.41f)
            path.lineTo(scale * 0.80f, -scale * 0.34f)
            path.lineTo(scale * 0.58f, -scale * 0.29f)
            path.close()
            fill.color = 0xFFF59E0B.toInt()
            canvas.drawPath(path, fill)
            // Eye
            fill.color = 0xFF0F172A.toInt()
            canvas.drawCircle(scale * 0.47f, -scale * 0.42f, (scale * 0.045f).coerceAtLeast(1.4f), fill)
            canvas.restore()
            canvas.restore()
        }
    }

    /**
     * Subtle radial spotlight halo beneath an active speaker to reinforce
     * Active vs. Passive focus separation.
     */
    fun drawActiveSpeakerSpotlight(
        canvas: Canvas,
        cx: Float,
        floorY: Float,
        height: Float,
        beat: Float,
        t: Float
    ) {
        val pulse = 1f + sin(t * 4.5f) * 0.06f + beat * 0.12f
        val rx = height * 0.36f * pulse
        val ry = height * 0.075f * pulse
        fill.shader = RadialGradient(
            cx, floorY, rx,
            intArrayOf(Color.argb(115, 250, 204, 21), Color.argb(40, 34, 211, 238), Color.TRANSPARENT),
            floatArrayOf(0f, 0.6f, 1f),
            Shader.TileMode.CLAMP
        )
        rect.set(cx - rx, floorY - ry, cx + rx, floorY + ry)
        canvas.drawOval(rect, fill)
        fill.shader = null

        stroke.color = Color.argb((120 + beat * 110).toInt().coerceIn(90, 235), 253, 224, 71)
        stroke.strokeWidth = 2.6f
        rect.set(cx - rx * 0.85f, floorY - ry * 0.72f, cx + rx * 0.85f, floorY + ry * 0.72f)
        canvas.drawOval(rect, stroke)
    }

    private fun drawCloudDot(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        fill.color = 0xFFFDFEFE.toInt()
        canvas.drawCircle(cx, cy, r, fill)
        stroke.color = 0xFF0284C7.toInt()
        stroke.strokeWidth = 2.2f
        canvas.drawCircle(cx, cy, r, stroke)
    }

    private fun drawCloudBody(canvas: Canvas, cx: Float, cy: Float, w: Float, h: Float, isStroke: Boolean) {
        val paintToUse = if (isStroke) stroke else fill
        // Overlapping soft cloud puffs forming a clean cartoon thought bubble
        val puffs = listOf(
            Triple(-w * 0.28f, h * 0.05f, h * 0.34f),
            Triple(w * 0.28f, h * 0.05f, h * 0.34f),
            Triple(-w * 0.14f, -h * 0.18f, h * 0.34f),
            Triple(w * 0.14f, -h * 0.18f, h * 0.34f),
            Triple(0f, h * 0.12f, h * 0.34f)
        )
        if (!isStroke) {
            puffs.forEach { (ox, oy, pr) -> canvas.drawCircle(cx + ox, cy + oy, pr, paintToUse) }
            rect.set(cx - w * 0.34f, cy - h * 0.22f, cx + w * 0.34f, cy + h * 0.28f)
            canvas.drawRoundRect(rect, h * 0.25f, h * 0.25f, paintToUse)
        } else {
            rect.set(cx - w * 0.46f, cy - h * 0.44f, cx + w * 0.46f, cy + h * 0.42f)
            canvas.drawRoundRect(rect, h * 0.44f, h * 0.44f, paintToUse)
        }
    }

    private fun drawStatusDisc(canvas: Canvas, cx: Float, cy: Float, r: Float, bgColor: Int, isCheck: Boolean) {
        fill.color = 0x45000000
        canvas.drawCircle(cx + 2f, cy + 3f, r, fill)
        fill.color = bgColor
        canvas.drawCircle(cx, cy, r, fill)
        stroke.color = Color.WHITE
        stroke.strokeWidth = (r * 0.16f).coerceAtLeast(2.4f)
        canvas.drawCircle(cx, cy, r, stroke)
        if (isCheck) {
            path.reset()
            path.moveTo(cx - r * 0.40f, cy + r * 0.02f)
            path.lineTo(cx - r * 0.10f, cy + r * 0.34f)
            path.lineTo(cx + r * 0.42f, cy - r * 0.30f)
            canvas.drawPath(path, stroke)
        } else {
            val d = r * 0.34f
            canvas.drawLine(cx - d, cy - d, cx + d, cy + d, stroke)
            canvas.drawLine(cx + d, cy - d, cx - d, cy + d, stroke)
        }
    }

    private fun drawNonWrappingPill(
        canvas: Canvas,
        label: String,
        cx: Float,
        cy: Float,
        bgColor: Int,
        borderColor: Int,
        textColor: Int,
        textSize: Float,
        tf: Typeface,
        maxWidth: Float
    ) {
        textPaint.typeface = tf
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = textSize
        var measured = textPaint.measureText(label)
        val availText = (maxWidth - textSize * 1.4f).coerceAtLeast(40f)
        if (measured > availText) {
            textPaint.textSize = (textSize * (availText / measured)).coerceAtLeast(10f)
            measured = textPaint.measureText(label)
        }
        val padH = textPaint.textSize * 0.72f
        val padV = textPaint.textSize * 0.38f
        val pw = measured + padH * 2f
        val ph = textPaint.textSize + padV * 2f
        rect.set(cx - pw * 0.5f, cy - ph * 0.5f, cx + pw * 0.5f, cy + ph * 0.5f)
        fill.color = bgColor
        canvas.drawRoundRect(rect, ph * 0.5f, ph * 0.5f, fill)
        stroke.color = borderColor
        stroke.strokeWidth = 2f
        canvas.drawRoundRect(rect, ph * 0.5f, ph * 0.5f, stroke)
        textPaint.color = textColor
        val bl = rect.centerY() - (textPaint.descent() + textPaint.ascent()) * 0.5f
        canvas.drawText(label, cx, bl, textPaint)
    }

    private fun drawFittedSingleLine(
        canvas: Canvas,
        text: String,
        cx: Float,
        cy: Float,
        maxWidth: Float,
        baseSize: Float,
        color: Int,
        tf: Typeface
    ) {
        textPaint.typeface = tf
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = baseSize
        val measured = textPaint.measureText(text)
        if (measured > maxWidth && measured > 0f) {
            textPaint.textSize = (baseSize * (maxWidth / measured)).coerceAtLeast(8.5f)
        }
        textPaint.color = color
        val bl = cy - (textPaint.descent() + textPaint.ascent()) * 0.5f
        canvas.drawText(text, cx, bl, textPaint)
    }
}
