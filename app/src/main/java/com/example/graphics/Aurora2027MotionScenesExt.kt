package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.Aurora2027MotionCatalog
import com.example.data.MotionSlide
import com.example.data.ObsidianMotionCatalog
import kotlin.math.min
import kotlin.math.sin

/**
 * Extended Aurora Neo 2027 motion card scenes (Scenes 7–12):
 * bar_growth_stage, line_curve_milestone, timeline_map_pin,
 * character_spotlight_cards, bento_decision_trio, cta_subscribe_stage.
 */
object Aurora2027MotionScenesExt {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val rect = RectF()
    private val path = Path()

    fun drawExtendedScene(
        canvas: Canvas,
        stage: RectF,
        sceneKey: String,
        slide: MotionSlide,
        resolvedIcon: ResolvedIcon,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float,
        isPortrait: Boolean,
        showCharacters: Boolean,
        brandName: String
    ) {
        when (sceneKey) {
            "bar_growth_stage" -> drawBarGrowthStage(canvas, stage, slide, resolvedIcon, phrases, tf, pr, t, isPortrait)
            "line_curve_milestone" -> drawLineCurveMilestone(canvas, stage, slide, phrases, tf, pr, t, isPortrait, showCharacters)
            "timeline_map_pin" -> drawSmartMapPin(canvas, stage, slide, resolvedIcon, phrases, tf, pr, t, isPortrait, showCharacters)
            "bento_decision_trio" -> drawDecisionTrio(canvas, stage, resolvedIcon, phrases, tf, pr, t, isPortrait)
            "cta_subscribe_stage" -> drawCtaSubscribeStage(canvas, stage, slide, resolvedIcon, phrases, tf, pr, t, isPortrait, showCharacters, brandName)
            else -> drawCharacterSpotlightCards(canvas, stage, slide, resolvedIcon, phrases, tf, pr, t, isPortrait, showCharacters)
        }
    }

    // ---- SCENE 7: Neon Glass Bar Growth Chart ----
    private fun drawBarGrowthStage(
        canvas: Canvas,
        stage: RectF,
        slide: MotionSlide,
        resolvedIcon: ResolvedIcon,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float,
        isPortrait: Boolean
    ) {
        val boardW = if (isPortrait) stage.width() else stage.width() * 0.56f
        val board = RectF(stage.left, stage.top + 10f, stage.left + boardW, stage.bottom - 14f)
        Aurora2027MotionDeckRenderer.drawGlassCard(canvas, board, 26f, Aurora2027MotionDeckRenderer.CYAN, Aurora2027MotionDeckRenderer.VIOLET, sweepProgress = pr * 1.4f)

        val labels = phrases.ifEmpty { listOf("কম", "মাঝারি", "বেশি") }.take(3)
        val heights = listOf(0.32f, 0.56f, 0.88f)
        val grads = listOf(
            Aurora2027MotionDeckRenderer.AMBER to 0xFFF97316.toInt(),
            Aurora2027MotionDeckRenderer.CYAN to Aurora2027MotionDeckRenderer.VIOLET,
            Aurora2027MotionDeckRenderer.MINT to Aurora2027MotionDeckRenderer.CYAN
        )
        val baseLine = board.bottom - 62f
        val usableH = board.height() - 125f
        val barW = board.width() * 0.21f
        val step = (board.width() - 60f - barW * 3f) / 2f

        for (i in 0 until 3) {
            val grow = Aurora2027MotionDeckRenderer.easeOutCubic(((pr - i * 0.14f) / 0.34f).coerceIn(0f, 1f))
            val bh = usableH * heights[i] * grow
            val bl = board.left + 30f + i * (barW + step)
            rect.set(bl, baseLine - bh, bl + barW, baseLine)
            p.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, grads[i].first, grads[i].second, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(rect, 16f, 16f, p)
            p.shader = null

            p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
            p.color = Aurora2027MotionDeckRenderer.TEXT_WHITE; p.textSize = 18f
            val lbl = labels.getOrNull(i)?.take(10) ?: "${i + 1}"
            canvas.drawText(lbl, rect.centerX(), baseLine + 30f, p)
        }

        if (!isPortrait) {
            val sideLeft = board.right + 22f
            val sideRect = RectF(sideLeft, stage.top + 10f, stage.right, stage.bottom - 14f)
            Aurora2027MotionDeckRenderer.drawGlassCard(canvas, sideRect, 26f, Aurora2027MotionDeckRenderer.MINT, Aurora2027MotionDeckRenderer.CYAN, glowAlpha = 60, sweepProgress = -1f)
            ExactLogoResolver.drawResolvedIcon(canvas, resolvedIcon, sideRect.centerX(), sideRect.top + 88f, 84f, tf, true, t)
            p.color = Aurora2027MotionDeckRenderer.MINT; p.textSize = 24f; p.textAlign = Paint.Align.CENTER
            Aurora2027MotionDeckRenderer.drawWrappedCentered(canvas, slide.text.replace(Regex("""\[.*?]"""), "").trim(), sideRect.centerX(), sideRect.centerY() + 18f, sideRect.width() - 40f, p, 4)
        }
    }

    // ---- SCENE 8: Rising Profit Curve + Warning Zone ----
    private fun drawLineCurveMilestone(
        canvas: Canvas,
        stage: RectF,
        slide: MotionSlide,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float,
        isPortrait: Boolean,
        showCharacters: Boolean
    ) {
        val gW = if (showCharacters && !isPortrait) stage.width() * 0.72f else stage.width()
        val gRect = RectF(stage.left, stage.top + 10f, stage.left + gW, stage.bottom - 14f)
        Aurora2027MotionDeckRenderer.drawGlassCard(canvas, gRect, 26f, Aurora2027MotionDeckRenderer.CYAN, Aurora2027MotionDeckRenderer.MINT, sweepProgress = pr * 1.4f)

        val padL = 56f; val padB = 64f; val padT = 66f; val padR = 40f
        val left = gRect.left + padL; val right = gRect.right - padR
        val top = gRect.top + padT; val bottom = gRect.bottom - padB

        // Early slow zone warning tint
        rect.set(left, top, left + (right - left) * 0.34f, bottom)
        p.color = 0x26FF4D6D
        canvas.drawRoundRect(rect, 12f, 12f, p)
        p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.color = Aurora2027MotionDeckRenderer.CORAL; p.textSize = 16f
        canvas.drawText("শুরুর সময়", rect.centerX(), top + 24f, p)

        // Axes
        sp.color = 0x6694A3B8; sp.strokeWidth = 2.5f
        canvas.drawLine(left, top, left, bottom, sp)
        canvas.drawLine(left, bottom, right, bottom, sp)

        val pts = listOf(0.05f, 0.10f, 0.28f, 0.50f, 0.74f, 0.92f)
        val drawP = Aurora2027MotionDeckRenderer.easeOutCubic(((pr - 0.10f) / 0.50f).coerceIn(0f, 1f))
        val maxIdx = (drawP * (pts.size - 1)).coerceAtLeast(0.01f)
        path.reset()
        for (i in pts.indices) {
            val x = left + (right - left) * (i.toFloat() / (pts.size - 1))
            val y = bottom - (bottom - top) * pts[i]
            if (i == 0) path.moveTo(x, y)
            else if (i <= maxIdx.toInt()) path.lineTo(x, y)
            else {
                val frac = maxIdx - maxIdx.toInt()
                if (i == maxIdx.toInt() + 1 && frac > 0f) {
                    val px = left + (right - left) * ((i - 1).toFloat() / (pts.size - 1))
                    val py = bottom - (bottom - top) * pts[i - 1]
                    path.lineTo(px + (x - px) * frac, py + (y - py) * frac)
                }
            }
        }
        sp.shader = LinearGradient(left, bottom, right, top, Aurora2027MotionDeckRenderer.AMBER, Aurora2027MotionDeckRenderer.MINT, Shader.TileMode.CLAMP)
        sp.strokeWidth = 6f
        canvas.drawPath(path, sp)
        sp.shader = null

        // Headline label inside chart
        p.color = Aurora2027MotionDeckRenderer.TEXT_WHITE; p.textSize = if (isPortrait) 21f else 23f; p.textAlign = Paint.Align.LEFT
        canvas.drawText((phrases.firstOrNull() ?: slide.text).take(32), gRect.left + 28f, gRect.top + 38f, p)

        // Month labels
        p.color = Aurora2027MotionDeckRenderer.TEXT_MUTED; p.textSize = 16f; p.textAlign = Paint.Align.CENTER
        for (i in 0..5) {
            val x = left + (right - left) * (i / 5f)
            canvas.drawText(ObsidianMotionCatalog.toBengaliDigits((i + 1).toString()), x, bottom + 28f, p)
        }

        if (showCharacters) {
            val spec = Aurora2027MotionDeckRenderer.pickCharacterForSlide(slide)
            val chX = if (isPortrait) stage.right - stage.width() * 0.16f else stage.right - stage.width() * 0.11f
            val chH = if (isPortrait) stage.height() * 0.28f else stage.height() * 0.74f
            Aurora2027MotionDeckRenderer.drawCharacterWithPedestal(canvas, spec, chX, stage.bottom - 4f, chH, slide, tf, pr, t)
        }
    }

    // ---- SCENE 9: Interactive Smart Neon Radar Map Card ----
    private fun drawSmartMapPin(
        canvas: Canvas,
        stage: RectF,
        slide: MotionSlide,
        resolvedIcon: ResolvedIcon,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float,
        isPortrait: Boolean,
        showCharacters: Boolean
    ) {
        val mapW = if (isPortrait) stage.width() else stage.width() * 0.44f
        val mapLeft = if (isPortrait) stage.left else stage.right - mapW
        val mapRect = RectF(mapLeft, stage.top + 10f, mapLeft + mapW, if (isPortrait) stage.top + stage.height() * 0.48f else stage.bottom - 14f)
        Aurora2027MotionDeckRenderer.drawGlassCard(canvas, mapRect, 26f, Aurora2027MotionDeckRenderer.CYAN, Aurora2027MotionDeckRenderer.VIOLET, fillColor = 0xEE0A1530.toInt(), sweepProgress = -1f)

        // Stylized dark neon street grid inside map card
        canvas.save()
        val clip = Path().apply { addRoundRect(mapRect, 26f, 26f, Path.Direction.CW) }
        canvas.clipPath(clip)
        sp.color = 0x3338BDF8; sp.strokeWidth = 6f
        canvas.drawLine(mapRect.left, mapRect.top + mapRect.height() * 0.36f, mapRect.right, mapRect.top + mapRect.height() * 0.36f, sp)
        canvas.drawLine(mapRect.left, mapRect.top + mapRect.height() * 0.70f, mapRect.right, mapRect.top + mapRect.height() * 0.70f, sp)
        canvas.drawLine(mapRect.left + mapRect.width() * 0.35f, mapRect.top, mapRect.left + mapRect.width() * 0.35f, mapRect.bottom, sp)
        canvas.drawLine(mapRect.left + mapRect.width() * 0.72f, mapRect.top, mapRect.left + mapRect.width() * 0.72f, mapRect.bottom, sp)

        // Animated traffic dots
        for (i in 0..5) {
            val dx = mapRect.left + ((t * 50f + i * 95f) % mapRect.width())
            p.color = if (i % 2 == 0) Aurora2027MotionDeckRenderer.CYAN else Aurora2027MotionDeckRenderer.AMBER
            canvas.drawCircle(dx, mapRect.top + mapRect.height() * (if (i % 2 == 0) 0.36f else 0.70f), 4.5f, p)
        }

        // Pulsing radar ring + pin
        val px = mapRect.left + mapRect.width() * 0.56f
        val py = mapRect.top + mapRect.height() * 0.50f
        val rr = 22f + (t * 28f % 36f)
        sp.color = Color.argb((180 * (1f - (rr - 22f) / 36f)).toInt().coerceIn(0, 180), 0, 229, 255)
        sp.strokeWidth = 3f
        canvas.drawCircle(px, py, rr, sp)
        ExactLogoResolver.drawResolvedIcon(canvas, resolvedIcon, px, py - 8f, 52f, tf, true, t)
        canvas.restore()

        // Feature pills on left (or bottom for portrait)
        val infoLeft = stage.left
        val infoRight = if (isPortrait) stage.right else mapRect.left - 22f
        val infoTop = if (isPortrait) mapRect.bottom + 18f else stage.top + 18f
        val pills = phrases.ifEmpty { listOf("নাম", "ঠিকানা", "ফোন নম্বর") }.take(3)
        pills.forEachIndexed { i, lbl ->
            val enter = Aurora2027MotionDeckRenderer.easeOutBack(((pr - i * 0.14f) / 0.24f).coerceIn(0f, 1f))
            val prRect = RectF(infoLeft - (1f - enter) * 60f, infoTop + i * 76f, infoRight - (1f - enter) * 60f, infoTop + i * 76f + 62f)
            Aurora2027MotionDeckRenderer.drawGlassCard(canvas, prRect, 18f, Aurora2027MotionDeckRenderer.MINT, Aurora2027MotionDeckRenderer.CYAN, glowAlpha = 45, sweepProgress = -1f)
            p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.LEFT
            p.color = Aurora2027MotionDeckRenderer.TEXT_WHITE; p.textSize = 20f
            canvas.drawText("✓  ${lbl.take(26)}", prRect.left + 20f, prRect.centerY() + 7f, p)
        }
        if (showCharacters && !isPortrait) {
            val spec = Aurora2027MotionDeckRenderer.pickCharacterForSlide(slide)
            Aurora2027MotionDeckRenderer.drawCharacterWithPedestal(canvas, spec, infoLeft + (infoRight - infoLeft) * 0.5f, stage.bottom - 2f, stage.height() * 0.42f, slide, tf, pr, t)
        }
    }

    // ---- SCENE 10: Expressive Character Role + Floating Explanation Cards ----
    private fun drawCharacterSpotlightCards(
        canvas: Canvas,
        stage: RectF,
        slide: MotionSlide,
        resolvedIcon: ResolvedIcon,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float,
        isPortrait: Boolean,
        showCharacters: Boolean
    ) {
        val cardAreaRight = if (showCharacters && !isPortrait) stage.right - stage.width() * 0.28f else stage.right
        val cardAreaBottom = if (showCharacters && isPortrait) stage.bottom - stage.height() * 0.34f else stage.bottom - 14f

        // Hero main card with matched brand logo or semantic topic icon
        val heroH = (cardAreaBottom - stage.top) * 0.54f
        val enter = Aurora2027MotionDeckRenderer.easeOutBack((pr / 0.24f).coerceIn(0f, 1f))
        val heroRect = RectF(stage.left, stage.top + 10f + (1f - enter) * 32f, cardAreaRight, stage.top + 10f + heroH + (1f - enter) * 32f)
        Aurora2027MotionDeckRenderer.drawGlassCard(canvas, heroRect, 26f, Aurora2027MotionDeckRenderer.CYAN, Aurora2027MotionDeckRenderer.VIOLET, glowAlpha = 75, sweepProgress = pr * 1.4f)

        val icSize = min(heroRect.width() * 0.22f, heroRect.height() * 0.58f).coerceAtLeast(62f)
        ExactLogoResolver.drawResolvedIcon(canvas, resolvedIcon, heroRect.left + icSize * 0.72f, heroRect.centerY(), icSize, tf, true, t)

        p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.LEFT
        if (resolvedIcon.isExplicitBrand) {
            p.color = Aurora2027MotionDeckRenderer.CYAN; p.textSize = 20f
            canvas.drawText(resolvedIcon.displayName, heroRect.left + icSize * 1.42f, heroRect.top + 48f, p)
        }
        p.color = Aurora2027MotionDeckRenderer.TEXT_WHITE; p.textSize = if (isPortrait) 22f else 24f
        Aurora2027MotionDeckRenderer.drawWrappedLeft(
            canvas,
            phrases.firstOrNull() ?: slide.text.replace(Regex("""\[.*?]"""), "").trim(),
            heroRect.left + icSize * 1.42f,
            heroRect.centerY() + (if (resolvedIcon.isExplicitBrand) 14f else -4f),
            heroRect.width() - icSize * 1.62f,
            p,
            3
        )

        // Sub floating pill cards below hero card
        val subItems = phrases.drop(1).take(2)
        if (subItems.isNotEmpty()) {
            val sTop = heroRect.bottom + 18f
            val sGap = 16f
            val sW = (cardAreaRight - stage.left - sGap * (subItems.size - 1)) / subItems.size
            val sH = (cardAreaBottom - sTop).coerceIn(66f, 118f)
            subItems.forEachIndexed { i, lbl ->
                val se = Aurora2027MotionDeckRenderer.easeOutBack(((pr - 0.18f - i * 0.14f) / 0.24f).coerceIn(0f, 1f))
                val sRect = RectF(stage.left + i * (sW + sGap), sTop + (1f - se) * 30f, stage.left + i * (sW + sGap) + sW, sTop + sH + (1f - se) * 30f)
                Aurora2027MotionDeckRenderer.drawGlassCard(canvas, sRect, 20f, if (i == 0) Aurora2027MotionDeckRenderer.MINT else Aurora2027MotionDeckRenderer.AMBER, Aurora2027MotionDeckRenderer.CYAN, glowAlpha = 50, sweepProgress = -1f)
                val subIcon = ExactLogoResolver.resolve(lbl)
                ExactLogoResolver.drawResolvedIcon(canvas, subIcon, sRect.left + 38f, sRect.centerY(), 46f, tf, true, t)
                p.color = Aurora2027MotionDeckRenderer.TEXT_WHITE; p.textSize = if (isPortrait) 18f else 20f
                Aurora2027MotionDeckRenderer.drawWrappedLeft(canvas, lbl, sRect.left + 72f, sRect.centerY() + 2f, sRect.width() - 88f, p, 2)
            }
        }

        if (showCharacters) {
            val spec = Aurora2027MotionDeckRenderer.pickCharacterForSlide(slide)
            val chX = if (isPortrait) stage.centerX() else stage.right - stage.width() * 0.13f
            val chH = if (isPortrait) stage.height() * 0.34f else stage.height() * 0.80f
            Aurora2027MotionDeckRenderer.drawCharacterWithPedestal(canvas, spec, chX, stage.bottom - 4f, chH, slide, tf, pr, t)
        }
    }

    // ---- SCENE 11: 3-Column Bento Decision Matrix ----
    private fun drawDecisionTrio(
        canvas: Canvas,
        stage: RectF,
        resolvedIcon: ResolvedIcon,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float,
        isPortrait: Boolean
    ) {
        val gap = 18f
        val cw = (stage.width() - gap * 2f) / 3f
        val ch = stage.height() - 32f
        val items = phrases.ifEmpty { listOf("বিকল্প ১", "বিকল্প ২", "বিকল্প ৩") }.take(3)
        val activeCol = ((pr * 3f).toInt()).coerceIn(0, 2)
        val cols = listOf(
            Aurora2027MotionDeckRenderer.CYAN to Aurora2027MotionDeckRenderer.MINT,
            Aurora2027MotionDeckRenderer.AMBER to 0xFFF97316.toInt(),
            Aurora2027MotionDeckRenderer.VIOLET to Aurora2027MotionDeckRenderer.CYAN
        )

        for (i in 0 until 3) {
            val lbl = items.getOrNull(i) ?: "অপশন ${ObsidianMotionCatalog.toBengaliDigits((i + 1).toString())}"
            val active = i == activeCol
            val scale = if (active) 1.04f else 0.96f
            val cLeft = stage.left + i * (cw + gap)
            val cRect = RectF(cLeft, stage.top + 16f, cLeft + cw, stage.top + 16f + ch)
            canvas.save()
            canvas.scale(scale, scale, cRect.centerX(), cRect.centerY())
            Aurora2027MotionDeckRenderer.drawGlassCard(
                canvas, cRect, 24f,
                cols[i].first, cols[i].second,
                glowAlpha = if (active) 105 else 30,
                strokeWidth = if (active) 3.2f else 1.5f,
                sweepProgress = if (active) (pr * 3f) % 1f else -1f
            )
            val ic = ExactLogoResolver.resolve(lbl, if (i == 0 && resolvedIcon.isExplicitBrand) resolvedIcon.key else "")
            ExactLogoResolver.drawResolvedIcon(canvas, ic, cRect.centerX(), cRect.top + 88f, 76f, tf, true, t)
            p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
            p.color = if (active) Aurora2027MotionDeckRenderer.MINT else Aurora2027MotionDeckRenderer.TEXT_WHITE
            p.textSize = if (isPortrait) 20f else 22f
            Aurora2027MotionDeckRenderer.drawWrappedCentered(canvas, lbl, cRect.centerX(), cRect.centerY() + 18f, cw - 24f, p, 3)

            // Decision pill at bottom
            val pillR = RectF(cRect.left + 20f, cRect.bottom - 58f, cRect.right - 20f, cRect.bottom - 18f)
            p.color = if (active) Aurora2027MotionDeckRenderer.MINT else 0x3338BDF8
            canvas.drawRoundRect(pillR, 20f, 20f, p)
            p.color = if (active) Aurora2027MotionDeckRenderer.INK_DARK else Aurora2027MotionDeckRenderer.TEXT_WHITE
            p.textSize = 17f
            canvas.drawText(if (active) "✓ সেরা পছন্দ" else "দেখুন", pillR.centerX(), pillR.centerY() + 6f, p)
            canvas.restore()
        }
    }

    // ---- SCENE 12: Interactive Poll & Subscribe CTA ----
    private fun drawCtaSubscribeStage(
        canvas: Canvas,
        stage: RectF,
        slide: MotionSlide,
        resolvedIcon: ResolvedIcon,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float,
        isPortrait: Boolean,
        showCharacters: Boolean,
        brandName: String
    ) {
        val cardRight = if (showCharacters && !isPortrait) stage.right - stage.width() * 0.28f else stage.right
        val cardRect = RectF(stage.left, stage.top + 20f, cardRight, stage.bottom - 20f)
        Aurora2027MotionDeckRenderer.drawGlassCard(canvas, cardRect, 28f, Aurora2027MotionDeckRenderer.CYAN, Aurora2027MotionDeckRenderer.MINT, glowAlpha = 85, sweepProgress = pr * 1.4f)

        ExactLogoResolver.drawResolvedIcon(canvas, resolvedIcon, cardRect.left + 58f, cardRect.top + 56f, 56f, tf, true, t)
        p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.LEFT
        p.color = Aurora2027MotionDeckRenderer.TEXT_WHITE; p.textSize = if (isPortrait) 24f else 26f
        Aurora2027MotionDeckRenderer.drawWrappedLeft(canvas, phrases.firstOrNull() ?: slide.text, cardRect.left + 102f, cardRect.top + 52f, cardRect.width() - 130f, p, 2)

        // Glowing interactive poll chips
        val chips = phrases.drop(1).take(3)
        var cx = cardRect.left + 28f
        val cy = cardRect.centerY() + 6f
        chips.forEachIndexed { i, chip ->
            p.textSize = 18f
            val cw = (p.measureText(chip.take(14)) + 36f).coerceAtMost(cardRect.width() * 0.30f)
            if (cx + cw <= cardRect.right - 20f) {
                rect.set(cx, cy - 22f, cx + cw, cy + 22f)
                p.color = if (i == 0) 0x3300E5FF else 0x288B5CF6
                canvas.drawRoundRect(rect, 22f, 22f, p)
                sp.color = if (i == 0) Aurora2027MotionDeckRenderer.CYAN else Aurora2027MotionDeckRenderer.VIOLET
                sp.strokeWidth = 1.8f
                canvas.drawRoundRect(rect, 22f, 22f, sp)
                p.color = Aurora2027MotionDeckRenderer.TEXT_WHITE; p.textAlign = Paint.Align.CENTER
                canvas.drawText(chip.take(14), rect.centerX(), rect.centerY() + 6f, p)
                cx += cw + 12f
            }
        }

        // Animated Subscribe / Bell pill button
        val subbed = pr > 0.52f
        val btnW = 240f + (if (subbed) sin(t * 6f) * 4f else 0f)
        val btnR = RectF(cardRect.left + 28f, cardRect.bottom - 76f, cardRect.left + 28f + btnW, cardRect.bottom - 22f)
        p.shader = LinearGradient(
            btnR.left, btnR.top, btnR.right, btnR.bottom,
            if (subbed) Aurora2027MotionDeckRenderer.MINT else Aurora2027MotionDeckRenderer.CORAL,
            if (subbed) Aurora2027MotionDeckRenderer.CYAN else 0xFFEF4444.toInt(),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(btnR, 27f, 27f, p); p.shader = null
        p.color = if (subbed) Aurora2027MotionDeckRenderer.INK_DARK else Color.WHITE
        p.textAlign = Paint.Align.CENTER; p.textSize = 20f
        canvas.drawText(if (subbed) "✓ সাবস্ক্রাইবড" else "সাবস্ক্রাইব করুন", btnR.centerX(), btnR.centerY() + 7f, p)

        if (brandName.isNotBlank()) {
            p.color = Aurora2027MotionDeckRenderer.CYAN; p.textAlign = Paint.Align.LEFT; p.textSize = 16f
            canvas.drawText(brandName.take(20), btnR.right + 18f, btnR.centerY() + 6f, p)
        }

        if (showCharacters) {
            val spec = Aurora2027MotionDeckRenderer.pickCharacterForSlide(slide)
            val chX = if (isPortrait) stage.right - stage.width() * 0.16f else stage.right - stage.width() * 0.12f
            val chH = if (isPortrait) stage.height() * 0.30f else stage.height() * 0.80f
            Aurora2027MotionDeckRenderer.drawCharacterWithPedestal(canvas, spec, chX, stage.bottom - 4f, chH, slide, tf, pr, t)
        }
    }
}
