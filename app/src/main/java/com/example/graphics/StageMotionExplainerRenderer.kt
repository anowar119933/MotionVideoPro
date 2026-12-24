package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import com.example.data.MotionSlide
import com.example.data.PhraseIconSlot
import com.example.data.ScriptTrendDirection
import com.example.data.SlideAnalyticsExtractor
import com.example.data.SlideVisualAnalysis
import com.example.data.StageVisualMode
import com.example.data.VerdictType
import com.example.data.toBengaliDigits
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Full-Box Animated Motion Explainer & Premium Icon Showcase rendered inside the Character Card Box
 * whenever Characters are turned OFF and Logo/Icon mode is enabled.
 *
 * Guarantees:
 * - Always showcases the EXACT SAME phrase-matched premium 3D boxed icons that appear in the text slide!
 * - Synchronizes slide-in popups, spotlights, graphs, and % animations strictly to voice/slide progress.
 * - Never invents random/unrelated percentages or scenes — only animates real extracted script data
 *   or clearly-labeled directional trends & icon explainer flows.
 */
object StageMotionExplainerRenderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val dashStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val path = Path()

    fun drawFullBoxExplainer(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        if (zone.width() < 60f || zone.height() < 60f) return
        val analysis = SlideAnalyticsExtractor.analyzeSlide(slide)
        val p = progress.coerceIn(0f, 1f)
        val accentHex = when {
            analysis.mode == StageVisualMode.PERCENT_GAUGE_AND_TREND ||
                analysis.mode == StageVisualMode.RISING_FALLING_GRAPH -> analysis.trend.accentHex
            analysis.mode == StageVisualMode.VERDICT_SPLIT_EXPLAINER -> 0xFF10B981.toInt()
            else -> slide.theme.accentPrimaryHex
        }
        val secondaryHex = slide.theme.accentSecondaryHex

        canvas.save()
        canvas.clipRect(zone)

        // 1. Subtle animated studio grid + pulsing glow orbs filling the full card box
        drawFullStageAtmosphere(canvas, zone, accentHex, secondaryHex, t, beat)

        // 2. Top compact header ribbon (topic label + live metric/trend badge)
        val headerH = (min(zone.width(), zone.height()) * 0.115f).coerceIn(28f, 44f)
        val headerRect = RectF(zone.left + 12f, zone.top + 8f, zone.right - 12f, zone.top + 8f + headerH)
        drawHeaderRibbon(canvas, headerRect, analysis, accentHex, tf, p, t)

        // 3. Bottom active-phrase sync progress indicator bar
        val footerH = (min(zone.width(), zone.height()) * 0.085f).coerceIn(20f, 30f)
        val footerRect = RectF(zone.left + 14f, zone.bottom - footerH - 8f, zone.right - 14f, zone.bottom - 8f)
        drawSyncFooterBar(canvas, footerRect, analysis, accentHex, tf, p)

        // 4. Dedicated main full-box content arena between header & footer
        val body = RectF(
            zone.left + 12f,
            headerRect.bottom + 8f,
            zone.right - 12f,
            footerRect.top - 8f
        )

        if (body.height() >= 48f && body.width() >= 80f) {
            when (analysis.mode) {
                StageVisualMode.PERCENT_GAUGE_AND_TREND -> {
                    drawPercentGaugeAndTrendBody(canvas, body, analysis, slide, tf, p, t, beat)
                }
                StageVisualMode.BAR_CHART_COMPARISON -> {
                    drawComparisonBarChartBody(canvas, body, analysis, slide, tf, p, t, beat)
                }
                StageVisualMode.RISING_FALLING_GRAPH -> {
                    drawTrendCurveBody(canvas, body, analysis, slide, tf, p, t, beat)
                }
                StageVisualMode.VERDICT_SPLIT_EXPLAINER -> {
                    drawVerdictSplitBody(canvas, body, analysis, tf, p, t, beat)
                }
                StageVisualMode.ICON_FLOW_STORYBOARD -> {
                    drawIconFlowStoryboardBody(canvas, body, analysis, slide, tf, p, t, beat)
                }
            }
        }

        // 5. Crisp tech corner brackets to frame the full-box stage cleanly
        drawCornerBrackets(canvas, zone, accentHex, beat)

        canvas.restore()
    }

    /**
     * Compact floating strip of the text-slide's matched premium boxed icons,
     * used when a specialized non-character hero (e.g., BD Map, Taka Note, Document, Vehicle)
     * occupies the main card box center so the user's text icons still slide in cleanly!
     */
    fun drawDockedIconSyncStrip(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        val analysis = SlideAnalyticsExtractor.analyzeSlide(slide)
        val slots = analysis.phraseSlots.take(4)
        if (slots.isEmpty() || zone.width() < 120f || zone.height() < 90f) return

        val boxSize = (min(zone.width(), zone.height()) * 0.21f).coerceIn(30f, 52f)
        val gap = (boxSize * 0.26f).coerceIn(6f, 14f)
        val totalW = slots.size * boxSize + (slots.size - 1) * gap
        val stripPadX = 10f
        val stripPadY = 6f
        val stripW = totalW + stripPadX * 2f
        val stripH = boxSize + stripPadY * 2f
        val stripTop = zone.top + 8f
        val stripRect = RectF(
            zone.centerX() - stripW * 0.5f,
            stripTop,
            zone.centerX() + stripW * 0.5f,
            stripTop + stripH
        )

        paint.shader = null
        paint.color = Color.argb(188, 7, 13, 28)
        canvas.drawRoundRect(stripRect, 16f, 16f, paint)
        stroke.color = withAlpha(slide.theme.accentPrimaryHex, 155)
        stroke.strokeWidth = 1.6f
        canvas.drawRoundRect(stripRect, 16f, 16f, stroke)

        val activeIdx = (progress * slots.size).toInt().coerceIn(0, slots.lastIndex)
        slots.forEachIndexed { idx, slot ->
            val enterT = ((progress - idx * 0.14f) / 0.26f).coerceIn(0.15f, 1f)
            val pop = DynamicMotionWidgets.easeOutBack(enterT)
            val cx = stripRect.left + stripPadX + boxSize * 0.5f + idx * (boxSize + gap)
            val cy = stripRect.centerY()
            val isActive = idx == activeIdx
            val sc = (if (isActive) 1.09f else 0.92f) * (0.72f + 0.28f * pop)

            if (isActive) {
                paint.shader = RadialGradient(
                    cx, cy, boxSize * 0.72f,
                    intArrayOf(withAlpha(slot.icon.glowHex, 130), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, boxSize * 0.72f, paint)
                paint.shader = null
            }

            canvas.save()
            canvas.scale(sc, sc, cx, cy)
            PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                canvas = canvas,
                icon = slot.icon,
                cx = cx,
                cy = cy,
                boxSize = boxSize,
                t = t,
                beat = if (isActive) beat else beat * 0.35f,
                showBadgePill = false,
                phaseOffset = idx * 0.5f,
                badgeTypeface = tf
            )
            canvas.restore()
        }
    }

    private fun drawFullStageAtmosphere(
        canvas: Canvas,
        zone: RectF,
        accentHex: Int,
        secondaryHex: Int,
        t: Float,
        beat: Float
    ) {
        val w = zone.width()
        val h = zone.height()
        // Layered gradient backdrop tint
        paint.shader = LinearGradient(
            zone.left, zone.top, zone.right, zone.bottom,
            intArrayOf(Color.argb(180, 9, 17, 36), Color.argb(198, 15, 25, 48), Color.argb(186, 8, 14, 30)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(zone, paint)
        paint.shader = null

        // Subtle moving ambient radial glows (audio-beat reactive)
        val orb1X = zone.left + w * (0.24f + 0.08f * sin(t * 0.7f))
        val orb1Y = zone.top + h * (0.30f + 0.06f * cos(t * 0.6f))
        val orb1R = max(w, h) * (0.42f + beat * 0.06f)
        paint.shader = RadialGradient(
            orb1X, orb1Y, orb1R,
            intArrayOf(withAlpha(accentHex, (68 + beat * 35).toInt()), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(orb1X, orb1Y, orb1R, paint)

        val orb2X = zone.left + w * (0.78f - 0.07f * cos(t * 0.8f))
        val orb2Y = zone.top + h * (0.74f + 0.06f * sin(t * 0.65f))
        val orb2R = max(w, h) * 0.36f
        paint.shader = RadialGradient(
            orb2X, orb2Y, orb2R,
            intArrayOf(withAlpha(secondaryHex, 52), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(orb2X, orb2Y, orb2R, paint)
        paint.shader = null

        // Precision dot-grid pattern for polished motion-graphics look
        paint.color = Color.argb(34, 226, 232, 240)
        val step = (min(w, h) * 0.095f).coerceIn(22f, 38f)
        var gx = zone.left + step * 0.5f
        while (gx < zone.right) {
            var gy = zone.top + step * 0.5f
            while (gy < zone.bottom) {
                canvas.drawCircle(gx, gy, 1.4f, paint)
                gy += step
            }
            gx += step
        }

        // Gentle sweeping spotlight beam across stage
        val sweepFrac = (t * 0.22f) % 1.6f
        if (sweepFrac < 1.0f) {
            val sx = zone.left - w * 0.25f + sweepFrac * (w * 1.5f)
            paint.shader = LinearGradient(
                sx - 44f, zone.top, sx + 44f, zone.bottom,
                intArrayOf(Color.TRANSPARENT, Color.argb(22, 255, 255, 255), Color.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawRect(zone, paint)
            paint.shader = null
        }
    }

    private fun drawHeaderRibbon(
        canvas: Canvas,
        headerRect: RectF,
        analysis: SlideVisualAnalysis,
        accentHex: Int,
        tf: Typeface,
        progress: Float,
        t: Float
    ) {
        val enter = DynamicMotionWidgets.easeOutCubic((progress / 0.22f).coerceIn(0.25f, 1f))
        canvas.save()
        canvas.translate(0f, -(1f - enter) * 14f)

        paint.shader = null
        paint.color = Color.argb(192, 6, 12, 26)
        canvas.drawRoundRect(headerRect, headerRect.height() * 0.5f, headerRect.height() * 0.5f, paint)
        stroke.color = withAlpha(accentHex, 165)
        stroke.strokeWidth = 1.6f
        canvas.drawRoundRect(headerRect, headerRect.height() * 0.5f, headerRect.height() * 0.5f, stroke)

        // Pulsing live indicator dot
        val dotR = (headerRect.height() * 0.14f).coerceIn(3.5f, 6f)
        val dotX = headerRect.left + dotR + 12f
        val dotY = headerRect.centerY()
        val pulse = 0.65f + 0.35f * sin(t * 6.5f)
        paint.color = withAlpha(accentHex, (120 + pulse * 135).toInt())
        canvas.drawCircle(dotX, dotY, dotR * (1.0f + pulse * 0.45f), paint)
        paint.color = accentHex
        canvas.drawCircle(dotX, dotY, dotR, paint)

        // Right metric pill
        val metricTxt = analysis.metricBadgeText
        textPaint.typeface = tf
        textPaint.isFakeBoldText = true
        textPaint.textSize = (headerRect.height() * 0.40f).coerceIn(11f, 15.5f)
        val badgeW = (textPaint.measureText(metricTxt) + 20f).coerceAtMost(headerRect.width() * 0.46f)
        val badgeRect = RectF(
            headerRect.right - badgeW - 6f,
            headerRect.top + 5f,
            headerRect.right - 6f,
            headerRect.bottom - 5f
        )
        paint.color = withAlpha(accentHex, 52)
        canvas.drawRoundRect(badgeRect, badgeRect.height() * 0.5f, badgeRect.height() * 0.5f, paint)
        stroke.color = withAlpha(accentHex, 200)
        stroke.strokeWidth = 1.4f
        canvas.drawRoundRect(badgeRect, badgeRect.height() * 0.5f, badgeRect.height() * 0.5f, stroke)
        textPaint.color = Color.WHITE
        textPaint.textAlign = Paint.Align.CENTER
        val mEllip = TextUtils.ellipsize(metricTxt, textPaint, badgeRect.width() - 10f, TextUtils.TruncateAt.END).toString()
        canvas.drawText(mEllip, badgeRect.centerX(), badgeRect.centerY() + textPaint.textSize * 0.34f, textPaint)

        // Left topic title
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = 0xFFE2E8F0.toInt()
        textPaint.textSize = (headerRect.height() * 0.41f).coerceIn(11f, 16f)
        val titleX = dotX + dotR + 10f
        val availTitleW = (badgeRect.left - titleX - 8f).coerceAtLeast(40f)
        val tEllip = TextUtils.ellipsize(analysis.chartTopicLabel, textPaint, availTitleW, TextUtils.TruncateAt.END).toString()
        canvas.drawText(tEllip, titleX, headerRect.centerY() + textPaint.textSize * 0.34f, textPaint)

        canvas.restore()
    }

    private fun drawSyncFooterBar(
        canvas: Canvas,
        footerRect: RectF,
        analysis: SlideVisualAnalysis,
        accentHex: Int,
        tf: Typeface,
        progress: Float
    ) {
        val slots = analysis.phraseSlots
        val count = slots.size.coerceAtLeast(1)
        val activeIdx = (progress * count).toInt().coerceIn(0, count - 1)
        val segGap = 6f
        val segW = (footerRect.width() - segGap * (count - 1)) / count
        val barH = (footerRect.height() * 0.32f).coerceIn(5f, 8f)
        val barY = footerRect.top + 2f

        for (i in 0 until count) {
            val sx = footerRect.left + i * (segW + segGap)
            rect.set(sx, barY, sx + segW, barY + barH)
            paint.color = Color.argb(65, 226, 232, 240)
            canvas.drawRoundRect(rect, barH * 0.5f, barH * 0.5f, paint)

            val segStart = i.toFloat() / count
            val segEnd = (i + 1).toFloat() / count
            val fill = ((progress - segStart) / (segEnd - segStart)).coerceIn(0f, 1f)
            if (fill > 0.01f) {
                val segColor = when (slots.getOrNull(i)?.verdict) {
                    VerdictType.RIGHT -> 0xFF10B981.toInt()
                    VerdictType.WRONG -> 0xFFEF4444.toInt()
                    else -> accentHex
                }
                paint.color = segColor
                rect.set(sx, barY, sx + segW * fill, barY + barH)
                canvas.drawRoundRect(rect, barH * 0.5f, barH * 0.5f, paint)
            }
        }

        // Active synced phrase keyword snippet below progress bar
        val activeSlot = slots.getOrNull(activeIdx) ?: return
        val label = if (activeSlot.displayValueLabel != null) {
            "${activeSlot.shortLabel} • ${activeSlot.displayValueLabel}"
        } else {
            activeSlot.shortLabel
        }
        textPaint.typeface = tf
        textPaint.isFakeBoldText = true
        textPaint.textSize = (footerRect.height() * 0.48f).coerceIn(10f, 13.5f)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = 0xFFCBD5E1.toInt()
        val ellip = TextUtils.ellipsize(label, textPaint, footerRect.width() - 8f, TextUtils.TruncateAt.END).toString()
        canvas.drawText(ellip, footerRect.centerX(), footerRect.bottom - 1f, textPaint)
    }

    /**
     * MODE 1: ICON FLOW STORYBOARD (Default rich full-box mode!)
     * Displays the EXACT phrase-matched premium 3D boxed icons from the text slide,
     * sliding in sequentially with pulsing active spotlight, animated dashed connector arrows,
     * and floating explainer callout tags!
     */
    private fun drawIconFlowStoryboardBody(
        canvas: Canvas,
        body: RectF,
        analysis: SlideVisualAnalysis,
        slide: MotionSlide,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        val slots = analysis.phraseSlots.take(4)
        if (slots.isEmpty()) return
        val count = slots.size
        val activeIdx = (progress * count).toInt().coerceIn(0, count - 1)
        val activeSlot = slots[activeIdx]

        // Upper hero spotlight area (shows the currently active text-matched icon LARGE with radar rings!)
        // Lower docked row (shows ALL matched icons from the slide in exact order with connector arrows!)
        val showFlowRow = count >= 2 && body.height() >= 140f
        val heroZone = if (showFlowRow) {
            RectF(body.left, body.top, body.right, body.top + body.height() * 0.62f)
        } else {
            body
        }

        // Orbiting ambient mini-ring behind active hero icon
        val heroBox = (min(heroZone.width(), heroZone.height()) * if (showFlowRow) 0.66f else 0.56f)
            .coerceIn(54f, 148f)
        val hcx = heroZone.centerX()
        val hcy = heroZone.centerY() - (if (showFlowRow) 4f else 6f)

        // Pulsing sonar rings reacting to voice beat
        for (rIdx in 0..2) {
            val phase = ((t * 0.72f + rIdx * 0.33f) % 1f)
            val rad = heroBox * (0.58f + phase * 0.52f)
            stroke.color = withAlpha(activeSlot.icon.glowHex, ((1f - phase) * (110 + beat * 60)).toInt().coerceIn(0, 180))
            stroke.strokeWidth = 2.6f
            canvas.drawCircle(hcx, hcy, rad, stroke)
        }

        // Orbiting micro-dots on outer dashed ring
        val orbitR = heroBox * 0.78f
        dashStroke.color = withAlpha(activeSlot.icon.rimHex, 110)
        dashStroke.strokeWidth = 2f
        dashStroke.pathEffect = DashPathEffect(floatArrayOf(10f, 10f), -t * 28f)
        canvas.drawCircle(hcx, hcy, orbitR, dashStroke)
        dashStroke.pathEffect = null

        for (d in 0..3) {
            val ang = t * 1.15f + d * (Math.PI / 2.0)
            val ox = hcx + (cos(ang) * orbitR).toFloat()
            val oy = hcy + (sin(ang) * orbitR).toFloat()
            paint.color = if (d % 2 == 0) activeSlot.icon.glowHex else 0xFFFDE047.toInt()
            canvas.drawCircle(ox, oy, 4.5f + beat * 2.5f, paint)
        }

        // Entrance pop when active icon transitions between slide phrases
        val segSpan = 1f / count
        val localP = ((progress - activeIdx * segSpan) / segSpan).coerceIn(0f, 1f)
        val popEnter = DynamicMotionWidgets.easeOutBack((localP / 0.34f).coerceIn(0.15f, 1f))
        val heroSlideX = (1f - DynamicMotionWidgets.easeOutCubic((localP / 0.28f).coerceIn(0f, 1f))) *
            (if (activeIdx % 2 == 0) -34f else 34f)

        canvas.save()
        canvas.translate(heroSlideX, 0f)
        canvas.scale(0.84f + 0.16f * popEnter, 0.84f + 0.16f * popEnter, hcx, hcy)
        PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
            canvas = canvas,
            icon = activeSlot.icon,
            cx = hcx,
            cy = hcy,
            boxSize = heroBox,
            t = t,
            beat = beat,
            showBadgePill = true,
            phaseOffset = activeIdx * 0.45f,
            badgeTypeface = tf
        )
        canvas.restore()

        // Floating animated popup callout badge right beside the hero icon (keyword / verdict / emoji)
        drawFloatingCalloutPopups(canvas, heroZone, hcx, hcy, heroBox, activeSlot, slide, tf, localP, t)

        // Lower sequential flow row showing ALL matched icons from the text slide boxes!
        if (showFlowRow) {
            val rowZone = RectF(body.left, heroZone.bottom + 4f, body.right, body.bottom)
            drawIconFlowConnectorRow(canvas, rowZone, slots, activeIdx, slide.theme.accentPrimaryHex, tf, progress, t, beat)
        }
    }

    private fun drawFloatingCalloutPopups(
        canvas: Canvas,
        heroZone: RectF,
        hcx: Float,
        hcy: Float,
        heroBox: Float,
        activeSlot: PhraseIconSlot,
        slide: MotionSlide,
        tf: Typeface,
        localP: Float,
        t: Float
    ) {
        val enter = DynamicMotionWidgets.easeOutBack(((localP - 0.06f) / 0.28f).coerceIn(0f, 1f))
        if (enter <= 0.05f) return

        // Top-right popup chip: verdict OR short phrase label OR slide emoji
        val chipText = when (activeSlot.verdict) {
            VerdictType.RIGHT -> "✓ সঠিক"
            VerdictType.WRONG -> "✕ ভুল"
            VerdictType.NONE -> "${slide.emoji} ${activeSlot.shortLabel}".trim()
        }
        val chipColor = when (activeSlot.verdict) {
            VerdictType.RIGHT -> 0xFF059669.toInt()
            VerdictType.WRONG -> 0xFFDC2626.toInt()
            VerdictType.NONE -> 0xFF0F172A.toInt()
        }
        val chipBorder = when (activeSlot.verdict) {
            VerdictType.RIGHT -> 0xFF34D399.toInt()
            VerdictType.WRONG -> 0xFFF87171.toInt()
            VerdictType.NONE -> activeSlot.icon.glowHex
        }

        if (heroZone.width() >= 210f) {
            val bob = sin(t * 3.8f) * 4f
            textPaint.typeface = tf
            textPaint.isFakeBoldText = true
            textPaint.textSize = (min(heroZone.width(), heroZone.height()) * 0.072f).coerceIn(10.5f, 14.5f)
            val maxW = (heroZone.right - (hcx + heroBox * 0.54f) - 10f).coerceAtLeast(72f)
            val pillW = (textPaint.measureText(chipText) + 20f).coerceIn(58f, maxW.coerceAtMost(154f))
            val pillH = textPaint.textSize * 1.95f
            val px = (hcx + heroBox * 0.56f + pillW * 0.5f + 6f).coerceAtMost(heroZone.right - pillW * 0.5f - 4f)
            val py = (heroZone.top + pillH * 0.65f + 4f + bob).coerceAtMost(hcy - 8f)

            canvas.save()
            canvas.scale(enter, enter, px, py)
            val cRect = RectF(px - pillW * 0.5f, py - pillH * 0.5f, px + pillW * 0.5f, py + pillH * 0.5f)
            paint.color = withAlpha(chipColor, 224)
            canvas.drawRoundRect(cRect, pillH * 0.5f, pillH * 0.5f, paint)
            stroke.color = chipBorder
            stroke.strokeWidth = 2f
            canvas.drawRoundRect(cRect, pillH * 0.5f, pillH * 0.5f, stroke)
            textPaint.color = Color.WHITE
            textPaint.textAlign = Paint.Align.CENTER
            val txt = TextUtils.ellipsize(chipText, textPaint, cRect.width() - 12f, TextUtils.TruncateAt.END).toString()
            canvas.drawText(txt, cRect.centerX(), cRect.centerY() + textPaint.textSize * 0.34f, textPaint)
            canvas.restore()
        }

        // Top-left step badge ("১", "২", ...) synced to active phrase box
        val stepStr = if (activeSlot.phrase.any { it in '\u0980'..'\u09FF' }) {
            "পয়েন্ট ${toBengaliDigits(activeSlot.index + 1)}"
        } else {
            "POINT ${activeSlot.index + 1}"
        }
        if (heroZone.width() >= 210f) {
            val bob2 = cos(t * 3.4f) * 3.5f
            textPaint.textSize = (min(heroZone.width(), heroZone.height()) * 0.068f).coerceIn(10f, 13.5f)
            val pw = (textPaint.measureText(stepStr) + 18f).coerceAtMost(heroZone.width() * 0.34f)
            val ph = textPaint.textSize * 1.9f
            val px = heroZone.left + pw * 0.5f + 4f
            val py = (heroZone.bottom - ph * 0.65f - 2f + bob2).coerceAtLeast(heroZone.top + ph)

            canvas.save()
            canvas.scale(enter, enter, px, py)
            val sRect = RectF(px - pw * 0.5f, py - ph * 0.5f, px + pw * 0.5f, py + ph * 0.5f)
            paint.color = Color.argb(215, 15, 23, 42)
            canvas.drawRoundRect(sRect, ph * 0.5f, ph * 0.5f, paint)
            stroke.color = 0xFFFDE047.toInt()
            stroke.strokeWidth = 1.8f
            canvas.drawRoundRect(sRect, ph * 0.5f, ph * 0.5f, stroke)
            textPaint.color = 0xFFFDE047.toInt()
            textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(stepStr, sRect.centerX(), sRect.centerY() + textPaint.textSize * 0.34f, textPaint)
            canvas.restore()
        }
    }

    private fun drawIconFlowConnectorRow(
        canvas: Canvas,
        rowZone: RectF,
        slots: List<PhraseIconSlot>,
        activeIdx: Int,
        accentHex: Int,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        val count = slots.size
        val maxBoxByH = rowZone.height() * 0.68f
        val availGapW = (rowZone.width() - count * 8f)
        val maxBoxByW = (availGapW / (count * 1.38f))
        val boxSize = min(maxBoxByH, maxBoxByW).coerceIn(32f, 68f)
        val gap = if (count <= 1) 0f else ((rowZone.width() - count * boxSize) / (count + 0.4f)).coerceIn(14f, 44f)
        val totalW = count * boxSize + (count - 1) * gap
        val startX = rowZone.centerX() - totalW * 0.5f + boxSize * 0.5f
        val cy = rowZone.centerY() - 8f

        // Animated dashed arrows connecting sliding icon cards in order
        for (i in 0 until count - 1) {
            val x1 = startX + i * (boxSize + gap) + boxSize * 0.54f
            val x2 = startX + (i + 1) * (boxSize + gap) - boxSize * 0.54f
            if (x2 <= x1 + 6f) continue
            val arrowLit = i < activeIdx
            dashStroke.color = if (arrowLit) accentHex else Color.argb(110, 148, 163, 184)
            dashStroke.strokeWidth = if (arrowLit) 3f else 2f
            dashStroke.pathEffect = DashPathEffect(floatArrayOf(7f, 6f), -t * 34f)
            canvas.drawLine(x1, cy, x2 - 4f, cy, dashStroke)
            dashStroke.pathEffect = null

            // Crisp arrowhead
            path.reset()
            path.moveTo(x2, cy)
            path.lineTo(x2 - 8f, cy - 5.5f)
            path.lineTo(x2 - 8f, cy + 5.5f)
            path.close()
            paint.color = if (arrowLit) accentHex else Color.argb(140, 148, 163, 184)
            canvas.drawPath(path, paint)
        }

        // Each phrase icon card slides/pops in matching the text box stagger timing (idx * 0.14f)
        slots.forEachIndexed { idx, slot ->
            val enterRaw = ((progress - idx * 0.14f) / 0.28f).coerceIn(0f, 1f)
            val pop = DynamicMotionWidgets.easeOutBack(enterRaw.coerceAtLeast(0.18f))
            val cx = startX + idx * (boxSize + gap)
            val isActive = idx == activeIdx
            val sc = (if (isActive) 1.08f else 0.90f) * (0.72f + 0.28f * pop)
            val shiftY = (1f - DynamicMotionWidgets.easeOutCubic(enterRaw)) * 18f

            if (isActive) {
                paint.shader = RadialGradient(
                    cx, cy + shiftY, boxSize * 0.85f,
                    intArrayOf(withAlpha(slot.icon.glowHex, 125), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy + shiftY, boxSize * 0.85f, paint)
                paint.shader = null
            }

            canvas.save()
            canvas.translate(cx, cy + shiftY)
            canvas.scale(sc, sc)
            PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                canvas = canvas,
                icon = slot.icon,
                cx = 0f,
                cy = 0f,
                boxSize = boxSize,
                t = t,
                beat = if (isActive) beat else beat * 0.3f,
                showBadgePill = false,
                phaseOffset = idx * 0.5f,
                badgeTypeface = tf
            )
            canvas.restore()

            // Mini label underneath each icon card
            textPaint.typeface = tf
            textPaint.isFakeBoldText = isActive
            textPaint.textSize = (boxSize * 0.21f).coerceIn(9.5f, 12.5f)
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.color = if (isActive) Color.WHITE else 0xFF94A3B8.toInt()
            val lblW = (boxSize + gap * 0.82f).coerceAtLeast(44f)
            val lbl = TextUtils.ellipsize(slot.shortLabel, textPaint, lblW, TextUtils.TruncateAt.END).toString()
            canvas.drawText(lbl, cx, cy + boxSize * 0.56f + textPaint.textSize * 0.98f, textPaint)
        }
    }

    /**
     * MODE 2: EXACT PERCENTAGE GAUGE + VOICE-SYNCED RISING/FALLING % TREND + MATCHED ICONS!
     * Strictly uses the real percentage(s) extracted from the slide script!
     */
    private fun drawPercentGaugeAndTrendBody(
        canvas: Canvas,
        body: RectF,
        analysis: SlideVisualAnalysis,
        slide: MotionSlide,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        val targetPct = (analysis.primaryPercent ?: 0).coerceIn(0, 100)
        val startPct = (analysis.secondaryPercent ?: 0).coerceIn(0, 100)
        val hasRange = analysis.secondaryPercent != null
        val animFrac = DynamicMotionWidgets.easeOutCubic((progress / 0.72f).coerceIn(0.05f, 1f))
        val curPct = if (hasRange) {
            (startPct + (targetPct - startPct) * animFrac).toInt().coerceIn(0, 100)
        } else {
            (targetPct * animFrac).toInt().coerceIn(0, 100)
        }
        val accentHex = when {
            hasRange && targetPct < startPct -> 0xFFEF4444.toInt()
            hasRange && targetPct > startPct -> 0xFF10B981.toInt()
            analysis.trend == ScriptTrendDirection.FALLING -> 0xFFEF4444.toInt()
            else -> 0xFF10B981.toInt()
        }
        val secondaryHex = if (accentHex == 0xFFEF4444.toInt()) 0xFFF97316.toInt() else 0xFF38BDF8.toInt()

        val isWide = body.width() > body.height() * 1.18f
        val gaugeZone: RectF
        val graphZone: RectF
        val iconRowZone: RectF

        if (isWide) {
            val leftW = body.width() * 0.40f
            gaugeZone = RectF(body.left, body.top, body.left + leftW, body.bottom - body.height() * 0.24f)
            graphZone = RectF(gaugeZone.right + 12f, body.top, body.right, gaugeZone.bottom)
            iconRowZone = RectF(body.left, gaugeZone.bottom + 8f, body.right, body.bottom)
        } else {
            val topH = body.height() * 0.44f
            gaugeZone = RectF(body.left, body.top, body.right, body.top + topH)
            graphZone = RectF(body.left, gaugeZone.bottom + 8f, body.right, body.top + body.height() * 0.74f)
            iconRowZone = RectF(body.left, graphZone.bottom + 8f, body.right, body.bottom)
        }

        // 1. Animated radial % gauge
        val gR = (min(gaugeZone.width(), gaugeZone.height()) * 0.40f).coerceIn(30f, 82f)
        val gcx = gaugeZone.centerX()
        val gcy = gaugeZone.centerY()

        // Outer subtle glow ring
        paint.shader = RadialGradient(
            gcx, gcy, gR * (1.28f + beat * 0.1f),
            intArrayOf(withAlpha(accentHex, 78), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(gcx, gcy, gR * 1.28f, paint)
        paint.shader = null

        // Track ring
        stroke.color = Color.argb(65, 226, 232, 240)
        stroke.strokeWidth = (gR * 0.20f).coerceIn(8f, 18f)
        canvas.drawCircle(gcx, gcy, gR, stroke)

        // Active animated arc
        stroke.shader = LinearGradient(
            gcx - gR, gcy - gR, gcx + gR, gcy + gR,
            intArrayOf(accentHex, secondaryHex), null, Shader.TileMode.CLAMP
        )
        rect.set(gcx - gR, gcy - gR, gcx + gR, gcy + gR)
        canvas.drawArc(rect, -90f, 360f * (curPct / 100f), false, stroke)
        stroke.shader = null

        // Live animated percentage counter inside gauge
        val pctLabel = SlideAnalyticsExtractor.formatPercent(curPct, analysis.hasBengaliText)
        textPaint.typeface = tf
        textPaint.isFakeBoldText = true
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = (gR * 0.56f).coerceIn(16f, 40f)
        textPaint.color = Color.WHITE
        canvas.drawText(pctLabel, gcx, gcy + textPaint.textSize * 0.28f, textPaint)

        // Small direction subtitle inside gauge
        val subDir = if (hasRange) {
            val sTxt = SlideAnalyticsExtractor.formatPercent(startPct, analysis.hasBengaliText)
            val eTxt = SlideAnalyticsExtractor.formatPercent(targetPct, analysis.hasBengaliText)
            "${if (targetPct >= startPct) "↗" else "↘"} $sTxt→$eTxt"
        } else {
            analysis.trend.arrow
        }
        textPaint.textSize = (gR * 0.24f).coerceIn(9.5f, 14f)
        textPaint.color = accentHex
        canvas.drawText(subDir, gcx, gcy + gR * 0.52f, textPaint)

        // 2. Animated % trend bars/line graph synced strictly to the extracted values
        drawAnimatedGraphCard(
            canvas = canvas,
            card = graphZone,
            accentHex = accentHex,
            secondaryHex = secondaryHex,
            bars = if (analysis.numericBars.size >= 2) {
                analysis.numericBars
            } else {
                listOf(
                    (if (analysis.hasBengaliText) "শুরু" else "Start") to startPct.toFloat(),
                    (if (analysis.hasBengaliText) "বর্তমান" else "Now") to targetPct.toFloat()
                )
            },
            isFalling = (hasRange && targetPct < startPct) || analysis.trend == ScriptTrendDirection.FALLING,
            isPercentScale = true,
            hasBengali = analysis.hasBengaliText,
            tf = tf,
            progress = progress,
            t = t
        )

        // 3. Docked matched premium icons from the slide's text boxes!
        drawCompactMatchedIconsRow(canvas, iconRowZone, analysis.phraseSlots, tf, progress, t, beat, accentHex)
    }

    /**
     * MODE 3: MULTI-BAR COMPARISON CHART (Strictly grounded in script numbers/phrases!)
     */
    private fun drawComparisonBarChartBody(
        canvas: Canvas,
        body: RectF,
        analysis: SlideVisualAnalysis,
        slide: MotionSlide,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        val accentHex = slide.theme.accentPrimaryHex
        val bars = if (analysis.numericBars.size >= 2) {
            analysis.numericBars
        } else {
            analysis.phraseSlots.take(4).mapIndexed { idx, slot ->
                slot.shortLabel to (slot.extractedNumber ?: (idx + 1).toFloat())
            }
        }
        val chartH = body.height() * 0.68f
        val chartRect = RectF(body.left, body.top, body.right, body.top + chartH)
        val iconRowRect = RectF(body.left, chartRect.bottom + 8f, body.right, body.bottom)

        drawAnimatedBarHighlightCard(
            canvas = canvas,
            card = chartRect,
            bars = bars,
            showNumericLabels = analysis.hasRealNumbers,
            hasBengali = analysis.hasBengaliText,
            accentHex = accentHex,
            tf = tf,
            progress = progress,
            t = t
        )

        drawCompactMatchedIconsRow(canvas, iconRowRect, analysis.phraseSlots, tf, progress, t, beat, accentHex)
    }

    /**
     * MODE 4: RISING / FALLING TREND LINE GRAPH (no invented fake % numbers!)
     */
    private fun drawTrendCurveBody(
        canvas: Canvas,
        body: RectF,
        analysis: SlideVisualAnalysis,
        slide: MotionSlide,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        val isFalling = analysis.trend == ScriptTrendDirection.FALLING
        val accentHex = if (isFalling) 0xFFEF4444.toInt() else 0xFF10B981.toInt()
        val secondaryHex = if (isFalling) 0xFFF97316.toInt() else 0xFF38BDF8.toInt()

        val chartRect = RectF(body.left, body.top, body.right, body.top + body.height() * 0.64f)
        val iconRowRect = RectF(body.left, chartRect.bottom + 8f, body.right, body.bottom)

        drawAnimatedGraphCard(
            canvas = canvas,
            card = chartRect,
            accentHex = accentHex,
            secondaryHex = secondaryHex,
            bars = emptyList(),
            isFalling = isFalling,
            isPercentScale = false,
            hasBengali = analysis.hasBengaliText,
            tf = tf,
            progress = progress,
            t = t
        )

        // Hero icon docked inside upper corner of graph card
        val activeIdx = (progress * analysis.phraseSlots.size.coerceAtLeast(1)).toInt()
            .coerceIn(0, (analysis.phraseSlots.size - 1).coerceAtLeast(0))
        analysis.phraseSlots.getOrNull(activeIdx)?.let { active ->
            val iconSz = (min(chartRect.width(), chartRect.height()) * 0.34f).coerceIn(36f, 68f)
            val ix = if (isFalling) chartRect.right - iconSz * 0.65f - 10f else chartRect.left + iconSz * 0.65f + 10f
            val iy = chartRect.top + iconSz * 0.62f + 10f
            PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                canvas, active.icon, ix, iy, iconSz, t, beat, showBadgePill = false, badgeTypeface = tf
            )
        }

        drawCompactMatchedIconsRow(canvas, iconRowRect, analysis.phraseSlots, tf, progress, t, beat, accentHex)
    }

    /**
     * MODE 5: WRONG vs RIGHT SPLIT COMPARISON POPUP (Full-box animated contrast explainer!)
     */
    private fun drawVerdictSplitBody(
        canvas: Canvas,
        body: RectF,
        analysis: SlideVisualAnalysis,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        val wrongSlot = analysis.phraseSlots.firstOrNull { it.verdict == VerdictType.WRONG }
            ?: analysis.phraseSlots.firstOrNull()
        val rightSlot = analysis.phraseSlots.firstOrNull { it.verdict == VerdictType.RIGHT }
            ?: analysis.phraseSlots.lastOrNull()
        if (wrongSlot == null || rightSlot == null) return

        val isWide = body.width() > body.height() * 1.12f
        val gap = 14f
        val leftRect: RectF
        val rightRect: RectF
        if (isWide) {
            val halfW = (body.width() - gap) * 0.5f
            leftRect = RectF(body.left, body.top, body.left + halfW, body.bottom)
            rightRect = RectF(leftRect.right + gap, body.top, body.right, body.bottom)
        } else {
            val halfH = (body.height() - gap) * 0.5f
            leftRect = RectF(body.left, body.top, body.right, body.top + halfH)
            rightRect = RectF(body.left, leftRect.bottom + gap, body.right, body.bottom)
        }

        // Wrong side pops in first with slight warning shake
        val pWrong = DynamicMotionWidgets.easeOutBack((progress / 0.34f).coerceIn(0.18f, 1f))
        val shake = if (progress in 0.1f..0.48f) sin(t * 28f) * 3.2f else 0f
        drawVerdictSideCard(
            canvas, leftRect, wrongSlot, isRight = false,
            title = if (analysis.hasBengaliText) "✕ ভুল / করবেন না" else "✕ AVOID",
            tf = tf, scale = 0.85f + 0.15f * pWrong, shiftX = shake, t = t, beat = beat
        )

        // Right side pops in after with glowing green aura
        val pRight = DynamicMotionWidgets.easeOutBack(((progress - 0.18f) / 0.34f).coerceIn(0.18f, 1f))
        drawVerdictSideCard(
            canvas, rightRect, rightSlot, isRight = true,
            title = if (analysis.hasBengaliText) "✓ সঠিক নিয়ম" else "✓ DO THIS",
            tf = tf, scale = 0.85f + 0.15f * pRight, shiftX = 0f, t = t, beat = beat
        )

        // Center glowing arrow bridging Wrong -> Right
        val arrowCx = body.centerX()
        val arrowCy = body.centerY()
        val aR = (min(body.width(), body.height()) * 0.09f).coerceIn(16f, 26f)
        paint.color = 0xFF0F172A.toInt()
        canvas.drawCircle(arrowCx, arrowCy, aR, paint)
        stroke.color = 0xFFFDE047.toInt()
        stroke.strokeWidth = 2.6f
        canvas.drawCircle(arrowCx, arrowCy, aR, stroke)
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.textSize = aR * 1.1f
        textPaint.color = 0xFFFDE047.toInt()
        textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(if (isWide) "→" else "↓", arrowCx, arrowCy + textPaint.textSize * 0.34f, textPaint)
    }

    private fun drawVerdictSideCard(
        canvas: Canvas,
        box: RectF,
        slot: PhraseIconSlot,
        isRight: Boolean,
        title: String,
        tf: Typeface,
        scale: Float,
        shiftX: Float,
        t: Float,
        beat: Float
    ) {
        val mainColor = if (isRight) 0xFF10B981.toInt() else 0xFFEF4444.toInt()
        val bgTop = if (isRight) Color.argb(218, 6, 78, 59) else Color.argb(218, 127, 29, 29)
        val bgBot = if (isRight) Color.argb(228, 5, 46, 36) else Color.argb(228, 69, 10, 10)
        val cr = 20f

        canvas.save()
        canvas.translate(shiftX, 0f)
        canvas.scale(scale, scale, box.centerX(), box.centerY())

        paint.shader = LinearGradient(box.left, box.top, box.right, box.bottom, intArrayOf(bgTop, bgBot), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(box, cr, cr, paint)
        paint.shader = null

        val glow = 0.6f + 0.4f * sin(t * 5.2f + if (isRight) 0f else 1.5f)
        stroke.color = withAlpha(mainColor, (170 + glow * 85).toInt())
        stroke.strokeWidth = 3f
        canvas.drawRoundRect(box, cr, cr, stroke)

        val pillH = (box.height() * 0.22f).coerceIn(20f, 30f)
        val hdrRect = RectF(box.left + 10f, box.top + 8f, box.right - 10f, box.top + 8f + pillH)
        paint.color = withAlpha(mainColor, 200)
        canvas.drawRoundRect(hdrRect, pillH * 0.5f, pillH * 0.5f, paint)
        textPaint.typeface = tf
        textPaint.isFakeBoldText = true
        textPaint.textSize = (pillH * 0.52f).coerceIn(10f, 14f)
        textPaint.color = Color.WHITE
        textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(title, hdrRect.centerX(), hdrRect.centerY() + textPaint.textSize * 0.34f, textPaint)

        val iconAreaTop = hdrRect.bottom + 4f
        val iconAreaH = (box.bottom - iconAreaTop - 24f).coerceAtLeast(28f)
        val iconSz = min(box.width() * 0.52f, iconAreaH * 0.90f).coerceIn(32f, 92f)
        PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
            canvas = canvas,
            icon = slot.icon,
            cx = box.centerX(),
            cy = iconAreaTop + iconAreaH * 0.5f,
            boxSize = iconSz,
            t = t,
            beat = beat,
            showBadgePill = false,
            badgeTypeface = tf
        )

        textPaint.textSize = (min(box.width(), box.height()) * 0.095f).coerceIn(10f, 13.5f)
        textPaint.color = 0xFFF8FAFC.toInt()
        val label = TextUtils.ellipsize(slot.shortLabel, textPaint, box.width() - 18f, TextUtils.TruncateAt.END).toString()
        canvas.drawText(label, box.centerX(), box.bottom - 10f, textPaint)

        canvas.restore()
    }

    private fun drawAnimatedGraphCard(
        canvas: Canvas,
        card: RectF,
        accentHex: Int,
        secondaryHex: Int,
        bars: List<Pair<String, Float>>,
        isFalling: Boolean,
        isPercentScale: Boolean,
        hasBengali: Boolean,
        tf: Typeface,
        progress: Float,
        t: Float
    ) {
        val cr = 18f
        paint.shader = null
        paint.color = Color.argb(182, 8, 15, 32)
        canvas.drawRoundRect(card, cr, cr, paint)
        stroke.color = withAlpha(accentHex, 135)
        stroke.strokeWidth = 2f
        canvas.drawRoundRect(card, cr, cr, stroke)

        val padL = 16f
        val padR = 16f
        val padT = 22f
        val padB = 26f
        val gLeft = card.left + padL
        val gRight = card.right - padR
        val gTop = card.top + padT
        val gBottom = card.bottom - padB
        val gW = (gRight - gLeft).coerceAtLeast(30f)
        val gH = (gBottom - gTop).coerceAtLeast(24f)

        // Subtle horizontal chart gridlines
        stroke.color = Color.argb(42, 226, 232, 240)
        stroke.strokeWidth = 1.1f
        for (i in 0..3) {
            val gy = gTop + gH * (i / 3f)
            canvas.drawLine(gLeft, gy, gRight, gy, stroke)
        }

        // Compute normalized control points (either from exact extracted values OR clean directional curve)
        val rawVals: List<Float> = if (bars.size >= 2) {
            val maxV = if (isPercentScale) 100f else (bars.maxOf { it.second }.coerceAtLeast(1f))
            bars.map { (it.second / maxV).coerceIn(0.06f, 1.0f) }
        } else if (isFalling) {
            listOf(0.88f, 0.72f, 0.64f, 0.42f, 0.24f)
        } else {
            listOf(0.20f, 0.36f, 0.48f, 0.70f, 0.90f)
        }
        val pts = rawVals.mapIndexed { idx, v ->
            val px = gLeft + gW * (idx.toFloat() / (rawVals.size - 1).coerceAtLeast(1))
            val wave = sin(t * 2.6f + idx * 1.1f) * (gH * 0.025f)
            val py = gBottom - gH * v + wave
            px to py.coerceIn(gTop + 2f, gBottom - 2f)
        }

        // Animate curve draw-on synced to slide progress
        val drawFrac = DynamicMotionWidgets.easeOutCubic((progress / 0.78f).coerceIn(0.08f, 1f))
        val totalSegs = (pts.size - 1).coerceAtLeast(1)
        val scaledPos = drawFrac * totalSegs
        val fullSegs = scaledPos.toInt().coerceIn(0, totalSegs - 1)
        val localF = (scaledPos - fullSegs).coerceIn(0f, 1f)

        val linePath = Path()
        val areaPath = Path()
        linePath.moveTo(pts[0].first, pts[0].second)
        areaPath.moveTo(pts[0].first, gBottom)
        areaPath.lineTo(pts[0].first, pts[0].second)

        var leadX = pts[0].first
        var leadY = pts[0].second
        for (i in 0 until totalSegs) {
            if (i < fullSegs) {
                linePath.lineTo(pts[i + 1].first, pts[i + 1].second)
                areaPath.lineTo(pts[i + 1].first, pts[i + 1].second)
                leadX = pts[i + 1].first
                leadY = pts[i + 1].second
            } else if (i == fullSegs) {
                val nx = pts[i].first + (pts[i + 1].first - pts[i].first) * localF
                val ny = pts[i].second + (pts[i + 1].second - pts[i].second) * localF
                linePath.lineTo(nx, ny)
                areaPath.lineTo(nx, ny)
                leadX = nx
                leadY = ny
                break
            }
        }
        areaPath.lineTo(leadX, gBottom)
        areaPath.close()

        // Area fill under curve
        paint.shader = LinearGradient(
            0f, gTop, 0f, gBottom,
            intArrayOf(withAlpha(accentHex, 108), withAlpha(secondaryHex, 14)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawPath(areaPath, paint)
        paint.shader = null

        // Main trend line stroke
        stroke.shader = LinearGradient(
            gLeft, gTop, gRight, gBottom,
            intArrayOf(secondaryHex, accentHex), null, Shader.TileMode.CLAMP
        )
        stroke.strokeWidth = 4.5f
        canvas.drawPath(linePath, stroke)
        stroke.shader = null

        // Glowing lead dot pulsing along the live curve tip!
        val haloR = 13f + 4f * sin(t * 7f)
        paint.color = withAlpha(accentHex, 95)
        canvas.drawCircle(leadX, leadY, haloR, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(leadX, leadY, 5.5f, paint)

        // Exact labels on bars when available (zero invented numbers!)
        if (bars.size >= 2) {
            textPaint.typeface = tf
            textPaint.isFakeBoldText = true
            textPaint.textAlign = Paint.Align.CENTER
            bars.forEachIndexed { idx, (lbl, rawV) ->
                val (px, py) = pts[idx]
                val valStr = if (isPercentScale) {
                    SlideAnalyticsExtractor.formatPercent((rawV * drawFrac).toInt(), hasBengali)
                } else lbl
                textPaint.textSize = (min(card.width(), card.height()) * 0.088f).coerceIn(10f, 13.5f)
                textPaint.color = Color.WHITE
                canvas.drawText(valStr, px.coerceIn(gLeft + 18f, gRight - 18f), (py - 9f).coerceAtLeast(card.top + 14f), textPaint)

                textPaint.textSize = (min(card.width(), card.height()) * 0.072f).coerceIn(9f, 11.5f)
                textPaint.color = 0xFFCBD5E1.toInt()
                val shortL = TextUtils.ellipsize(lbl, textPaint, (gW / bars.size).coerceAtLeast(36f), TextUtils.TruncateAt.END).toString()
                canvas.drawText(shortL, px.coerceIn(gLeft + 20f, gRight - 20f), card.bottom - 8f, textPaint)
            }
        } else {
            // Clean directional badge (NO fake % numbers!)
            val dirText = if (isFalling) {
                if (hasBengali) "↘ নিম্নমুখী প্রবণতা" else "↘ Downward Trend"
            } else {
                if (hasBengali) "↗ ঊর্ধ্বমুখী গ্রোথ" else "↗ Upward Growth"
            }
            textPaint.typeface = tf
            textPaint.isFakeBoldText = true
            textPaint.textSize = (min(card.width(), card.height()) * 0.095f).coerceIn(11f, 16f)
            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.color = accentHex
            canvas.drawText(dirText, gRight, card.bottom - 7f, textPaint)
        }
    }

    private fun drawAnimatedBarHighlightCard(
        canvas: Canvas,
        card: RectF,
        bars: List<Pair<String, Float>>,
        showNumericLabels: Boolean,
        hasBengali: Boolean,
        accentHex: Int,
        tf: Typeface,
        progress: Float,
        t: Float
    ) {
        val cr = 18f
        paint.shader = null
        paint.color = Color.argb(182, 8, 15, 32)
        canvas.drawRoundRect(card, cr, cr, paint)
        stroke.color = withAlpha(accentHex, 140)
        stroke.strokeWidth = 2f
        canvas.drawRoundRect(card, cr, cr, stroke)

        val count = bars.size.coerceAtLeast(1)
        val maxVal = bars.maxOfOrNull { it.second }?.coerceAtLeast(1f) ?: 1f
        val padX = 20f
        val padTop = 28f
        val padBot = 28f
        val availW = (card.width() - padX * 2f).coerceAtLeast(60f)
        val availH = (card.height() - padTop - padBot).coerceAtLeast(34f)
        val slotW = availW / count
        val barW = (slotW * 0.56f).coerceIn(18f, 54f)
        val activeIdx = (progress * count).toInt().coerceIn(0, count - 1)
        val barColors = intArrayOf(0xFF38BDF8.toInt(), 0xFF10B981.toInt(), 0xFFF59E0B.toInt(), 0xFFA855F7.toInt())

        // Baseline
        stroke.color = Color.argb(72, 226, 232, 240)
        stroke.strokeWidth = 1.6f
        canvas.drawLine(card.left + padX, card.bottom - padBot, card.right - padX, card.bottom - padBot, stroke)

        bars.forEachIndexed { idx, (lbl, rawVal) ->
            val enter = DynamicMotionWidgets.easeOutBack(((progress - idx * 0.12f) / 0.36f).coerceIn(0.08f, 1f))
            val frac = (rawVal / maxVal).coerceIn(0.14f, 1f)
            val wobble = 1f + sin(t * 3.5f + idx) * 0.03f
            val bh = (availH * frac * enter * wobble).coerceIn(10f, availH)
            val cx = card.left + padX + slotW * (idx + 0.5f)
            val top = card.bottom - padBot - bh
            val col = barColors[idx % barColors.size]
            val isActive = idx == activeIdx

            // Highlight halo behind active bar
            if (isActive) {
                paint.color = withAlpha(col, 48)
                rect.set(cx - slotW * 0.42f, card.top + 10f, cx + slotW * 0.42f, card.bottom - padBot + 2f)
                canvas.drawRoundRect(rect, 12f, 12f, paint)
            }

            paint.shader = LinearGradient(
                cx, top, cx, card.bottom - padBot,
                intArrayOf(col, withAlpha(col, 145)), null, Shader.TileMode.CLAMP
            )
            rect.set(cx - barW * 0.5f, top, cx + barW * 0.5f, card.bottom - padBot)
            canvas.drawRoundRect(rect, 10f, 10f, paint)
            paint.shader = null

            if (isActive) {
                stroke.color = Color.WHITE
                stroke.strokeWidth = 2f
                canvas.drawRoundRect(rect, 10f, 10f, stroke)
            }

            textPaint.typeface = tf
            textPaint.isFakeBoldText = true
            textPaint.textAlign = Paint.Align.CENTER

            if (showNumericLabels) {
                val displayVal = if (hasBengali) toBengaliDigits(rawVal.toLong()) else rawVal.toLong().toString()
                textPaint.textSize = (min(card.width(), card.height()) * 0.082f).coerceIn(10f, 13f)
                textPaint.color = if (isActive) 0xFFFDE047.toInt() else Color.WHITE
                canvas.drawText(displayVal, cx, (top - 7f).coerceAtLeast(card.top + 14f), textPaint)
            }

            textPaint.textSize = (min(card.width(), card.height()) * 0.072f).coerceIn(9.5f, 12f)
            textPaint.color = if (isActive) Color.WHITE else 0xFFCBD5E1.toInt()
            val lblEllip = TextUtils.ellipsize(lbl, textPaint, slotW - 6f, TextUtils.TruncateAt.END).toString()
            canvas.drawText(lblEllip, cx, card.bottom - 9f, textPaint)
        }
    }

    private fun drawCompactMatchedIconsRow(
        canvas: Canvas,
        rowZone: RectF,
        slots: List<PhraseIconSlot>,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        accentHex: Int
    ) {
        val visible = slots.take(4)
        if (visible.isEmpty() || rowZone.height() < 26f) return
        val count = visible.size
        val activeIdx = (progress * count).toInt().coerceIn(0, count - 1)
        val boxSize = min(rowZone.height() * 0.86f, (rowZone.width() - (count - 1) * 14f) / count).coerceIn(28f, 56f)
        val gap = if (count <= 1) 0f else ((rowZone.width() - count * boxSize) / (count + 1f)).coerceIn(10f, 34f)
        val totalW = count * boxSize + (count - 1) * gap
        val startX = rowZone.centerX() - totalW * 0.5f + boxSize * 0.5f
        val cy = rowZone.centerY()

        visible.forEachIndexed { idx, slot ->
            val enter = DynamicMotionWidgets.easeOutBack(((progress - idx * 0.14f) / 0.25f).coerceIn(0.2f, 1f))
            val isActive = idx == activeIdx
            val cx = startX + idx * (boxSize + gap)
            val sc = (if (isActive) 1.10f else 0.90f) * (0.78f + 0.22f * enter)

            if (isActive) {
                stroke.color = withAlpha(accentHex, 195)
                stroke.strokeWidth = 2f
                canvas.drawCircle(cx, cy, boxSize * 0.62f, stroke)
            }
            canvas.save()
            canvas.scale(sc, sc, cx, cy)
            PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                canvas, slot.icon, cx, cy, boxSize, t,
                beat = if (isActive) beat else beat * 0.3f,
                showBadgePill = false,
                phaseOffset = idx * 0.4f,
                badgeTypeface = tf
            )
            canvas.restore()
        }
    }

    private fun drawCornerBrackets(canvas: Canvas, zone: RectF, accentHex: Int, beat: Float) {
        val len = (min(zone.width(), zone.height()) * 0.065f).coerceIn(12f, 24f)
        val pad = 7f
        stroke.color = withAlpha(accentHex, (145 + beat * 70).toInt().coerceIn(120, 235))
        stroke.strokeWidth = 2.6f
        // Top-left
        canvas.drawLine(zone.left + pad, zone.top + pad, zone.left + pad + len, zone.top + pad, stroke)
        canvas.drawLine(zone.left + pad, zone.top + pad, zone.left + pad, zone.top + pad + len, stroke)
        // Top-right
        canvas.drawLine(zone.right - pad - len, zone.top + pad, zone.right - pad, zone.top + pad, stroke)
        canvas.drawLine(zone.right - pad, zone.top + pad, zone.right - pad, zone.top + pad + len, stroke)
        // Bottom-left
        canvas.drawLine(zone.left + pad, zone.bottom - pad - len, zone.left + pad, zone.bottom - pad, stroke)
        canvas.drawLine(zone.left + pad, zone.bottom - pad, zone.left + pad + len, zone.bottom - pad, stroke)
        // Bottom-right
        canvas.drawLine(zone.right - pad - len, zone.bottom - pad, zone.right - pad, zone.bottom - pad, stroke)
        canvas.drawLine(zone.right - pad, zone.bottom - pad - len, zone.right - pad, zone.bottom - pad, stroke)
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
