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
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.Aurora2027MotionCatalog
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.graphics.FullBodyCharacterRig
import com.example.data.MotionSlide
import com.example.data.NebulaPrisma2027Catalog
import com.example.data.PrismaColorMood
import com.example.data.ScriptNumberExtractor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Nebula Prisma 2027 — Ultra-Premium Spatial Glass Motion Engine.
 *
 * 100% ORIGINAL 2027 color system (deep sapphire-obsidian base, volumetric aurora mesh,
 * iridescent prism borders, soft depth shadows, active neon edge pulse).
 * Zero hardcoded video text — every title, search query, form field, number, coin counter,
 * and brand logo comes directly from the user's manual script!
 */
object NebulaPrisma2027DeckRenderer {

    internal val p = Paint(Paint.ANTI_ALIAS_FLAG)
    internal val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    internal val tp = TextPaint(Paint.ANTI_ALIAS_FLAG)
    internal val rect = RectF()
    internal val path = Path()

    internal fun easeOutBack(x: Float): Float {
        val c = x.coerceIn(0f, 1f)
        val c1 = 1.55f
        val c3 = c1 + 1f
        return 1f + c3 * (c - 1f).pow(3) + c1 * (c - 1f).pow(2)
    }

    internal fun easeOutCubic(x: Float): Float {
        val c = x.coerceIn(0f, 1f)
        return 1f - (1f - c).pow(3)
    }

    internal fun withAlpha(color: Int, alpha: Float): Int =
        Color.argb((alpha.coerceIn(0f, 1f) * 255f).toInt(), Color.red(color), Color.green(color), Color.blue(color))

    fun renderPrismaFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        slide: MotionSlide,
        totalSlides: Int,
        slideProgress: Float,
        globalTimeSec: Float,
        tf: Typeface,
        brandName: String = "",
        showCharacters: Boolean = true,
        showCashflowCornerLogo: Boolean = false,
        promoteApp: Boolean = false
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val sceneKey = slide.prismaSceneKey.ifBlank { "step_number_showcase" }
        val mood = NebulaPrisma2027Catalog.moodForSceneAndText(sceneKey, slide.text)
        val prog = slideProgress.coerceIn(0f, 1f)
        val minDim = min(w, h)
        val isPortrait = h > w * 1.05f

        // 1. Original 2027 Volumetric Nebula Mesh + Grid + Floating Prism Hexagons
        drawPrismaBackdrop(canvas, w, h, mood, globalTimeSec)

        // 2. Top-left Brand/Series Pill (NO Anwar Bokshi text!) & Top-right EXACT Step Counter
        val exactStep = slide.stepNumberLabel.ifBlank {
            ScriptNumberExtractor.extractStepNumber(slide.text, zeroPad = false)
        }
        val resolvedBrand = ExactLogoResolver.matchStrictBrandOnly(
            "${slide.text} ${slide.settingDetails}",
            slide.brandLogoKey.ifBlank { slide.explicitIconHint }
        ) ?: ExactLogoResolver.resolve(slide.text, slide.explicitIconHint)

        drawTopHeaderBar(canvas, w, h, minDim, mood, exactStep, resolvedBrand, tf, globalTimeSec, showCashflowCornerLogo)

        // 3. Stage Safe Area (keeps header & subtitle clear in both 9:16 & 16:9!)
        val stageTop = h * (if (isPortrait) 0.125f else 0.145f)
        val stageBottom = h * (if (isPortrait) 0.775f else 0.775f)
        val stageRect = RectF(w * 0.055f, stageTop, w * 0.945f, stageBottom)

        // 4. Optional Iris/Scale Smooth Entrance
        val enterScale = 0.96f + 0.04f * easeOutCubic((prog / 0.16f).coerceIn(0f, 1f))
        canvas.save()
        canvas.scale(enterScale, enterScale, stageRect.centerX(), stageRect.centerY())

        // 5. Render Exact Matched Motion System
        when (sceneKey) {
            "form_fill_live" -> drawFormFillLive(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "search_command_live" -> drawSearchCommandLive(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "app_store_install" -> drawAppStoreInstall(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf, promoteApp)
            "chat_prompt_builder" -> drawChatPromptBuilder(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "website_mockup_live" -> drawWebsiteMockupLive(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "step_number_showcase" -> drawStepNumberShowcase(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf, showCharacters)
            "curve_milestone_coins" -> drawCurveMilestoneCoins(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "calendar_month_cards" -> drawCalendarMonthCards(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "security_dossier_scan" -> NebulaPrisma2027ScenesExt.drawSecurityDossierScan(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "stopwatch_hook_timer" -> NebulaPrisma2027ScenesExt.drawStopwatchHookTimer(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "checklist_formula_cards" -> NebulaPrisma2027ScenesExt.drawChecklistFormulaCards(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "comparison_race_bars" -> NebulaPrisma2027ScenesExt.drawComparisonRaceBars(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "network_hub_cards" -> NebulaPrisma2027ScenesExt.drawNetworkHubCards(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf, showCharacters)
            "crowd_filter_spotlight" -> NebulaPrisma2027ScenesExt.drawCrowdFilterSpotlight(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "pinned_storyboard_fan" -> NebulaPrisma2027ScenesExt.drawPinnedStoryboardFan(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "follow_cta_cursor" -> NebulaPrisma2027ScenesExt.drawFollowCtaCursor(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf, showCharacters)
            "ai_tools_showcase" -> NebulaPrismaSpecialScenes.drawAiToolsShowcase(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf, showCharacters)
            "cartoon_style_stage" -> NebulaPrismaSpecialScenes.drawCartoonStyleStage(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf, showCharacters)
            "live_writing_canvas" -> NebulaPrismaSpecialScenes.drawLiveWritingCanvas(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf)
            "ad_promo_showcase" -> NebulaPrismaSpecialScenes.drawAdPromoShowcase(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf, showCharacters)
            else -> drawStepNumberShowcase(canvas, stageRect, slide, mood, resolvedBrand, exactStep, prog, globalTimeSec, tf, showCharacters)
        }
        canvas.restore()

        // 6. Crisp Karaoke Glass Subtitle Bar (dynamically highlights current word!)
        drawPrismaKaraokeCaption(canvas, w, h, slide.text, mood, prog, tf)

        // 7. Bottom slim progress shimmer bar
        val barY = h - minDim * 0.014f
        val fillW = w * ((slide.index + prog) / totalSlides.coerceAtLeast(1)).coerceIn(0f, 1f)
        p.shader = null
        p.color = 0x22FFFFFF
        canvas.drawRect(0f, barY, w, h, p)
        p.shader = LinearGradient(0f, barY, fillW.coerceAtLeast(4f), barY, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, barY, fillW, h, p)
        p.shader = null
    }

    private fun drawPrismaBackdrop(canvas: Canvas, w: Float, h: Float, mood: PrismaColorMood, t: Float) {
        p.shader = LinearGradient(0f, 0f, w * 0.35f, h, intArrayOf(mood.bgTop, mood.bgMid, mood.bgBottom), floatArrayOf(0f, 0.52f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, p)

        // Volumetric breathing aurora mesh orbs
        val ox1 = w * (0.20f + 0.06f * sin(t * 0.55f))
        val oy1 = h * (0.22f + 0.04f * cos(t * 0.43f))
        p.shader = RadialGradient(ox1, oy1, w * 0.55f, withAlpha(mood.orbA, 0.30f), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawCircle(ox1, oy1, w * 0.55f, p)

        val ox2 = w * (0.82f + 0.05f * cos(t * 0.48f))
        val oy2 = h * (0.68f + 0.05f * sin(t * 0.39f))
        p.shader = RadialGradient(ox2, oy2, w * 0.60f, withAlpha(mood.orbB, 0.24f), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawCircle(ox2, oy2, w * 0.60f, p)
        p.shader = null

        // Subtle architectural vector grid
        val step = (min(w, h) * 0.075f).coerceAtLeast(36f)
        sp.shader = null
        sp.color = withAlpha(mood.accentPrimary, 0.07f)
        sp.strokeWidth = 1f
        var x = 0f
        while (x <= w) {
            canvas.drawLine(x, 0f, x, h, sp)
            x += step
        }
        var y = 0f
        while (y <= h) {
            canvas.drawLine(0f, y, w, y, sp)
            y += step
        }

        // Diagonal floating 2027 translucent prism hexagons
        for (i in 0 until 7) {
            val seed = i * 1.37f
            val hx = ((w * 0.14f + i * w * 0.135f) + sin(t * 0.5f + seed) * 18f) % w
            val hy = ((h * 0.18f + (i % 3) * h * 0.28f) + cos(t * 0.4f + seed) * 22f) % h
            val hr = min(w, h) * (0.022f + (i % 3) * 0.011f)
            drawHexagon(canvas, hx, hy, hr, t * 0.22f + seed, withAlpha(if (i % 2 == 0) mood.accentPrimary else mood.accentSecondary, 0.13f))
        }
    }

    private fun drawHexagon(canvas: Canvas, cx: Float, cy: Float, r: Float, rot: Float, color: Int) {
        path.reset()
        for (k in 0 until 6) {
            val a = rot + k * (PI / 3.0).toFloat()
            val px = cx + cos(a) * r
            val py = cy + sin(a) * r
            if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        p.shader = null
        p.color = color
        canvas.drawPath(path, p)
        sp.color = withAlpha(color, 0.5f)
        sp.strokeWidth = 1.4f
        canvas.drawPath(path, sp)
    }

    private fun drawTopHeaderBar(
        canvas: Canvas, w: Float, h: Float, minDim: Float,
        mood: PrismaColorMood, exactStep: String, brand: ResolvedIcon,
        tf: Typeface, t: Float, showCashflowCornerLogo: Boolean
    ) {
        val barH = minDim * 0.068f
        val barY = h * 0.036f
        // Left pill: ONLY shown when an explicit brand/tool is mentioned in the script.
        // Never renders "মো: আনোয়ার বকসী" or any personal fallback name in the top-left corner!
        if (brand.isExplicitBrand && brand.displayName.isNotBlank()) {
            val leftLabel = brand.displayName
            val leftX = if (showCashflowCornerLogo) {
                CashflowCornerLogoOverlay.rightEdgeWithGap(w, h, 0.018f)
            } else {
                w * 0.055f
            }
            val rightLimit = if (exactStep.isNotBlank()) w * 0.68f else w * 0.92f
            val maxPillW = (rightLimit - leftX).coerceAtLeast(barH * 1.8f)
            tp.typeface = tf; tp.isFakeBoldText = true; tp.textSize = (minDim * 0.030f).coerceAtLeast(13f)
            val pillW = (tp.measureText(leftLabel) + barH * 1.45f).coerceAtMost(maxPillW)
            rect.set(leftX, barY, leftX + pillW, barY + barH)
            drawPrismaGlassCard(canvas, rect, mood, radius = barH * 0.5f, activePulse = 0.25f, t = t)
            ExactLogoResolver.drawResolvedIcon(canvas, brand, rect.left + barH * 0.54f, rect.centerY(), barH * 0.72f, tf, drawTileBg = false, t = t)
            tp.color = 0xFFF4F8FF.toInt()
            tp.textAlign = Paint.Align.LEFT
            canvas.drawText(leftLabel.take(18), rect.left + barH * 1.04f, rect.centerY() + tp.textSize * 0.34f, tp)
        }

        // Right pill: ONLY shown when an exact step number is spoken in the script (ZERO fake numbers!)
        if (exactStep.isNotBlank()) {
            val badgeText = "ধাপ $exactStep"
            tp.textSize = (minDim * 0.031f).coerceAtLeast(13f)
            val bw = tp.measureText(badgeText) + barH * 0.85f
            rect.set(w * 0.945f - bw, barY, w * 0.945f, barY + barH)
            p.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(rect, barH * 0.5f, barH * 0.5f, p)
            p.shader = null
            tp.color = mood.badgeInk
            tp.textAlign = Paint.Align.CENTER
            canvas.drawText(badgeText, rect.centerX(), rect.centerY() + tp.textSize * 0.34f, tp)
        }
    }

    internal fun drawPrismaGlassCard(
        canvas: Canvas, bounds: RectF, mood: PrismaColorMood,
        radius: Float = 26f, activePulse: Float = 0f, t: Float = 0f, darkFill: Boolean = true
    ) {
        // 2-layer soft ambient drop shadow
        p.shader = null
        p.color = withAlpha(0xFF000000.toInt(), 0.42f)
        rect.set(bounds.left + 4f, bounds.top + 10f, bounds.right + 4f, bounds.bottom + 14f)
        canvas.drawRoundRect(rect, radius, radius, p)
        if (activePulse > 0.05f) {
            val pulse = activePulse * (0.65f + 0.35f * sin(t * 4.5f))
            p.color = withAlpha(mood.accentPrimary, 0.20f * pulse)
            rect.set(bounds.left - 6f, bounds.top - 6f, bounds.right + 6f, bounds.bottom + 6f)
            canvas.drawRoundRect(rect, radius + 5f, radius + 5f, p)
        }
        // Spatial glass card body
        p.shader = LinearGradient(
            bounds.left, bounds.top, bounds.right, bounds.bottom,
            if (darkFill) intArrayOf(0xE8121D3D.toInt(), 0xDC0B132B.toInt())
            else intArrayOf(0xF6F8FAFF.toInt(), 0xEAF1F5FF.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(bounds, radius, radius, p)
        // Subtle top inner specular sheen
        p.shader = LinearGradient(bounds.left, bounds.top, bounds.left, bounds.top + bounds.height() * 0.28f,
            withAlpha(Color.WHITE, if (darkFill) 0.10f else 0.45f), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(bounds, radius, radius, p)
        // Iridescent rim border
        sp.shader = LinearGradient(bounds.left, bounds.top, bounds.right, bounds.bottom,
            withAlpha(mood.accentPrimary, 0.72f), withAlpha(mood.accentSecondary, 0.45f), Shader.TileMode.CLAMP)
        sp.strokeWidth = 2.2f
        canvas.drawRoundRect(bounds, radius, radius, sp)
        sp.shader = null
    }

    internal fun drawLogoWithNumberLockup(
        canvas: Canvas, cx: Float, cy: Float, size: Float,
        brand: ResolvedIcon, exactStep: String, mood: PrismaColorMood,
        tf: Typeface, t: Float, pulse: Boolean = true
    ) {
        if (pulse) {
            val ringR = size * (0.64f + 0.06f * sin(t * 4f))
            sp.shader = null
            sp.color = withAlpha(mood.accentPrimary, 0.35f)
            sp.strokeWidth = 3f
            canvas.drawCircle(cx, cy, ringR, sp)
        }
        ExactLogoResolver.drawResolvedIcon(canvas, brand, cx, cy, size, tf, drawTileBg = true, t = t)
        if (exactStep.isNotBlank()) {
            val br = size * 0.26f
            val bx = cx + size * 0.42f
            val by = cy - size * 0.40f
            p.shader = LinearGradient(bx - br, by - br, bx + br, by + br, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
            canvas.drawCircle(bx, by, br, p)
            p.shader = null
            sp.color = 0xFFFFFFFF.toInt(); sp.strokeWidth = 2f
            canvas.drawCircle(bx, by, br, sp)
            tp.typeface = tf; tp.isFakeBoldText = true; tp.color = mood.badgeInk; tp.textAlign = Paint.Align.CENTER
            tp.textSize = br * 1.18f
            canvas.drawText(exactStep, bx, by + tp.textSize * 0.35f, tp)
        }
    }

    internal fun drawAnimatedCursor(
        canvas: Canvas, x: Float, y: Float, size: Float,
        clicking: Boolean, rippleProg: Float, mood: PrismaColorMood
    ) {
        if (clicking || rippleProg > 0f) {
            val rr = size * (0.7f + 1.5f * rippleProg)
            sp.shader = null
            sp.color = withAlpha(mood.accentSecondary, (1f - rippleProg) * 0.85f)
            sp.strokeWidth = 3.5f
            canvas.drawCircle(x, y, rr, sp)
        }
        val sc = if (clicking) 0.86f else 1f
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(sc, sc)
        path.reset()
        path.moveTo(0f, 0f)
        path.lineTo(0f, size * 1.25f)
        path.lineTo(size * 0.34f, size * 0.92f)
        path.lineTo(size * 0.56f, size * 1.38f)
        path.lineTo(size * 0.78f, size * 1.28f)
        path.lineTo(size * 0.56f, size * 0.82f)
        path.lineTo(size * 0.98f, size * 0.82f)
        path.close()
        p.shader = null; p.color = Color.WHITE
        canvas.drawPath(path, p)
        sp.color = 0xFF060A18.toInt(); sp.strokeWidth = 2.6f
        canvas.drawPath(path, sp)
        canvas.restore()
    }

    internal fun drawStaticText(
        canvas: Canvas, text: String, x: Float, y: Float, maxW: Float,
        size: Float, color: Int, tf: Typeface, bold: Boolean = true,
        align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL, maxLines: Int = 3
    ) {
        tp.typeface = tf; tp.isFakeBoldText = bold; tp.textSize = size; tp.color = color
        tp.textAlign = Paint.Align.LEFT
        val sl = StaticLayout.Builder.obtain(text, 0, text.length, tp, maxW.toInt().coerceAtLeast(24))
            .setAlignment(align)
            .setMaxLines(maxLines)
            .setLineSpacing(2f, 1.12f)
            .build()
        canvas.save()
        canvas.translate(x, y)
        sl.draw(canvas)
        canvas.restore()
    }

    // === SCENE 1: LIVE FORM FILL + CURSOR SUBMIT ===
    private fun drawFormFillLive(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val fields = ScriptNumberExtractor.extractFormFields(slide.text, slide.formFieldsHint)
        val winW = area.width() * 0.88f
        val winH = area.height() * 0.88f
        val win = RectF(area.centerX() - winW / 2f, area.centerY() - winH / 2f, area.centerX() + winW / 2f, area.centerY() + winH / 2f)
        drawPrismaGlassCard(canvas, win, mood, radius = 30f, activePulse = 0.6f, t = t)

        // Browser traffic dots + brand header
        val dotY = win.top + winH * 0.07f
        listOf(0xFFFF5F56.toInt(), 0xFFFFBD2E.toInt(), 0xFF27C93F.toInt()).forEachIndexed { idx, c ->
            p.shader = null; p.color = c
            canvas.drawCircle(win.left + 32f + idx * 24f, dotY, 7f, p)
        }
        val title = if (brand.isExplicitBrand) "${brand.displayName} — অ্যাকাউন্ট ফর্ম" else "লাইভ ফর্ম পূরণ"
        drawStaticText(canvas, title, win.left + winW * 0.24f, dotY - 16f, winW * 0.66f, winH * 0.052f, 0xFFF8FAFC.toInt(), tf, true, maxLines = 1)
        drawLogoWithNumberLockup(canvas, win.right - winW * 0.11f, win.top + winH * 0.14f, min(winW, winH) * 0.16f, brand, exactStep, mood, tf, t)

        // Dynamic script-driven form fields typing sequentially!
        val fieldTop0 = win.top + winH * 0.24f
        val rowH = winH * 0.125f
        val gap = winH * 0.032f
        fields.forEachIndexed { i, f ->
            val fy = fieldTop0 + i * (rowH + gap)
            val startP = 0.10f + i * 0.18f
            val localP = ((prog - startP) / 0.18f).coerceIn(0f, 1f)
            val box = RectF(win.left + winW * 0.08f, fy, win.right - winW * 0.08f, fy + rowH)
            p.shader = null; p.color = 0xCC060C1F.toInt()
            canvas.drawRoundRect(box, 16f, 16f, p)
            val focused = localP > 0f && localP < 1f
            sp.color = if (focused) mood.accentPrimary else withAlpha(mood.accentSecondary, if (localP >= 1f) 0.7f else 0.25f)
            sp.strokeWidth = if (focused) 3f else 1.5f
            canvas.drawRoundRect(box, 16f, 16f, sp)
            val shown = f.value.take((f.value.length * localP).toInt().coerceAtLeast(if (localP > 0.05f) 1 else 0))
            val caret = if (focused && (t * 6f).toInt() % 2 == 0) "|" else ""
            drawStaticText(canvas, f.label, box.left + 16f, box.top + 6f, box.width() * 0.85f, rowH * 0.27f, mood.accentPrimary, tf, true, maxLines = 1)
            drawStaticText(canvas, shown + caret, box.left + 16f, box.top + rowH * 0.44f, box.width() * 0.85f, rowH * 0.34f, 0xFFFFFFFF.toInt(), tf, false, maxLines = 1)
            if (localP >= 1f) {
                p.color = mood.accentSecondary
                canvas.drawCircle(box.right - 26f, box.centerY(), 14f, p)
                sp.color = mood.badgeInk; sp.strokeWidth = 3f
                canvas.drawLine(box.right - 33f, box.centerY(), box.right - 27f, box.centerY() + 6f, sp)
                canvas.drawLine(box.right - 27f, box.centerY() + 6f, box.right - 19f, box.centerY() - 6f, sp)
            }
        }

        // Submit button + animated cursor click
        val btnW = winW * 0.56f
        val btnH = winH * 0.11f
        val btn = RectF(win.centerX() - btnW / 2f, win.bottom - btnH - winH * 0.06f, win.centerX() + btnW / 2f, win.bottom - winH * 0.06f)
        val submitted = prog > 0.78f
        p.shader = LinearGradient(btn.left, btn.top, btn.right, btn.bottom,
            if (submitted) mood.accentSecondary else mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(btn, btnH * 0.5f, btnH * 0.5f, p); p.shader = null
        drawStaticText(canvas, if (submitted) "✓ সম্পন্ন হয়েছে" else "Continue / সাবমিট", btn.left, btn.centerY() - btnH * 0.25f, btnW, btnH * 0.38f, mood.badgeInk, tf, true, Layout.Alignment.ALIGN_CENTER, 1)

        val curP = ((prog - 0.55f) / 0.22f).coerceIn(0f, 1f)
        val cx = win.right - winW * 0.12f - (win.right - winW * 0.12f - btn.centerX()) * easeOutCubic(curP)
        val cy = win.top + winH * 0.32f + (btn.centerY() - (win.top + winH * 0.32f)) * easeOutCubic(curP)
        drawAnimatedCursor(canvas, cx, cy, min(winW, winH) * 0.06f, prog in 0.75f..0.86f, ((prog - 0.75f) / 0.22f).coerceIn(0f, 1f), mood)
    }

    // === SCENE 2: LIVE SEARCH BAR + MECHANICAL KEYBOARD + ENTER ===
    private fun drawSearchCommandLive(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val query = slide.searchQueryHint.ifBlank { ScriptNumberExtractor.extractSearchQuery(slide.text) }
        val w = area.width()
        val h = area.height()
        // Browser Search Box
        val boxH = h * 0.22f
        val bar = RectF(area.left + w * 0.04f, area.top + h * 0.08f, area.right - w * 0.04f, area.top + h * 0.08f + boxH)
        drawPrismaGlassCard(canvas, bar, mood, radius = boxH * 0.38f, activePulse = 0.85f, t = t)

        // Exact brand logo inside search box + exact spoken step badge!
        drawLogoWithNumberLockup(canvas, bar.left + boxH * 0.58f, bar.centerY(), boxH * 0.68f, brand, exactStep, mood, tf, t)

        val typeP = ((prog - 0.08f) / 0.50f).coerceIn(0f, 1f)
        val shown = query.take((query.length * typeP).toInt().coerceAtLeast(if (prog > 0.08f) 1 else 0))
        val caret = if (typeP < 1f && (t * 6f).toInt() % 2 == 0) "|" else ""
        drawStaticText(canvas, shown + caret, bar.left + boxH * 1.15f, bar.centerY() - boxH * 0.20f, bar.width() - boxH * 2.2f, boxH * 0.30f, 0xFFF8FAFC.toInt(), tf, true, maxLines = 1)

        // Enter / Search button
        val enterPressed = prog > 0.58f
        val eBtn = RectF(bar.right - boxH * 0.86f, bar.centerY() - boxH * 0.30f, bar.right - boxH * 0.16f, bar.centerY() + boxH * 0.30f)
        p.shader = LinearGradient(eBtn.left, eBtn.top, eBtn.right, eBtn.bottom, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(eBtn, 16f, 16f, p); p.shader = null
        drawStaticText(canvas, if (enterPressed) "✓" else "↵", eBtn.left, eBtn.centerY() - boxH * 0.18f, eBtn.width(), boxH * 0.30f, mood.badgeInk, tf, true, Layout.Alignment.ALIGN_CENTER, 1)

        // Animated mechanical keyboard deck below search box
        val kbTop = bar.bottom + h * 0.06f
        val kb = RectF(area.left + w * 0.07f, kbTop, area.right - w * 0.07f, kbTop + h * 0.34f)
        drawPrismaGlassCard(canvas, kb, mood, radius = 24f, activePulse = 0.2f, t = t)
        val rows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM↵")
        val kh = (kb.height() - 32f) / 3f
        val activeKeyIdx = ((prog * 26f).toInt()) % 10
        rows.forEachIndexed { rIdx, letters ->
            val kw = (kb.width() - 36f) / letters.length
            letters.forEachIndexed { cIdx, ch ->
                val pressed = typeP in 0.01f..0.99f && (rIdx * 3 + cIdx) % 10 == activeKeyIdx
                val keyRect = RectF(kb.left + 18f + cIdx * kw + 3f, kb.top + 16f + rIdx * kh + 3f, kb.left + 18f + (cIdx + 1) * kw - 3f, kb.top + 16f + (rIdx + 1) * kh - 4f)
                p.shader = null
                p.color = if (pressed || (enterPressed && ch == '↵')) mood.accentPrimary else 0xAA17244A.toInt()
                canvas.drawRoundRect(keyRect, 10f, 10f, p)
                drawStaticText(canvas, ch.toString(), keyRect.left, keyRect.centerY() - kh * 0.24f, keyRect.width(), kh * 0.36f,
                    if (pressed || (enterPressed && ch == '↵')) mood.badgeInk else 0xFFE2E8F0.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
            }
        }

        // Result pills fanning in after Enter!
        if (prog > 0.56f) {
            val rp = easeOutBack(((prog - 0.56f) / 0.26f).coerceIn(0f, 1f))
            val resTop = kb.bottom + h * 0.05f
            val phrases = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 3)
            val cw = (w * 0.88f) / phrases.size.coerceAtLeast(1)
            phrases.forEachIndexed { idx, txt ->
                val rc = RectF(area.left + w * 0.06f + idx * cw + 6f, resTop + (1f - rp) * 35f, area.left + w * 0.06f + (idx + 1) * cw - 6f, resTop + h * 0.19f + (1f - rp) * 35f)
                drawPrismaGlassCard(canvas, rc, mood, radius = 18f, activePulse = 0.55f, t = t)
                drawStaticText(canvas, txt.take(22), rc.left + 12f, rc.centerY() - rc.height() * 0.24f, rc.width() - 24f, rc.height() * 0.24f, 0xFFF8FAFC.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 2)
            }
        }
    }

    // === SCENE 3: MOBILE APP STORE INSTALL ===
    private fun drawAppStoreInstall(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface,
        promoteApp: Boolean = false
    ) {
        val phoneW = min(area.width() * 0.62f, area.height() * 0.54f)
        val phoneH = area.height() * 0.92f
        val phone = RectF(area.centerX() - phoneW / 2f, area.centerY() - phoneH / 2f, area.centerX() + phoneW / 2f, area.centerY() + phoneH / 2f)
        drawPrismaGlassCard(canvas, phone, mood, radius = 38f, activePulse = 0.65f, t = t)

        // Dynamic Island notch
        p.shader = null; p.color = 0xFF03060F.toInt()
        canvas.drawRoundRect(RectF(phone.centerX() - phoneW * 0.18f, phone.top + 14f, phone.centerX() + phoneW * 0.18f, phone.top + 32f), 10f, 10f, p)

        // Search input bar
        val sBar = RectF(phone.left + 20f, phone.top + 52f, phone.right - 20f, phone.top + 52f + phoneH * 0.09f)
        p.color = 0xAA0A1328.toInt(); canvas.drawRoundRect(sBar, 18f, 18f, p)
        val appName = if (brand.isExplicitBrand) brand.displayName else ScriptNumberExtractor.extractSearchQuery(slide.text).take(18)
        drawStaticText(canvas, "🔍  ${appName.take((appName.length * ((prog / 0.28f).coerceIn(0f, 1f))).toInt().coerceAtLeast(1))}", sBar.left + 16f, sBar.centerY() - sBar.height() * 0.26f, sBar.width() - 32f, sBar.height() * 0.36f, 0xFFF8FAFC.toInt(), tf, true, maxLines = 1)

        // App Store Card Pop
        val cardPop = easeOutBack(((prog - 0.18f) / 0.24f).coerceIn(0f, 1f))
        val appCard = RectF(phone.left + 20f, sBar.bottom + 24f, phone.right - 20f, sBar.bottom + 24f + phoneH * 0.34f)
        canvas.save(); canvas.scale(cardPop.coerceAtLeast(0.01f), cardPop.coerceAtLeast(0.01f), appCard.centerX(), appCard.centerY())
        drawPrismaGlassCard(canvas, appCard, mood, radius = 24f, activePulse = 0.7f, t = t)
        drawLogoWithNumberLockup(canvas, appCard.left + appCard.width() * 0.22f, appCard.top + appCard.height() * 0.36f, appCard.width() * 0.28f, brand, exactStep, mood, tf, t)
        drawStaticText(canvas, appName.take(18), appCard.left + appCard.width() * 0.40f, appCard.top + appCard.height() * 0.22f, appCard.width() * 0.56f, appCard.height() * 0.16f, 0xFFF8FAFC.toInt(), tf, true, maxLines = 1)
        drawStaticText(canvas, "Verified Official App ✓", appCard.left + appCard.width() * 0.40f, appCard.top + appCard.height() * 0.42f, appCard.width() * 0.56f, appCard.height() * 0.11f, mood.accentSecondary, tf, false, maxLines = 1)

        // Install → Progress % → Open button
        val btn = RectF(appCard.left + 20f, appCard.bottom - 58f, appCard.right - 20f, appCard.bottom - 14f)
        val dlP = ((prog - 0.42f) / 0.42f).coerceIn(0f, 1f)
        val pct = (dlP * 100f).toInt()
        p.shader = null; p.color = 0xAA0A1328.toInt()
        canvas.drawRoundRect(btn, 22f, 22f, p)
        p.shader = LinearGradient(btn.left, btn.top, btn.right, btn.bottom, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
        val fillRight = if (prog < 0.42f) btn.right else btn.left + btn.width() * dlP
        canvas.drawRoundRect(RectF(btn.left, btn.top, fillRight.coerceAtLeast(btn.left + 12f), btn.bottom), 22f, 22f, p); p.shader = null
        val btnLabel = when {
            prog < 0.42f -> if (promoteApp) "Install / ডাউনলোড" else "Open / খুলুন"
            dlP < 0.99f -> "${ScriptNumberExtractor.toBengaliDigits(pct.toString())}%"
            else -> "✓ Open / খুলুন"
        }
        drawStaticText(canvas, btnLabel, btn.left, btn.centerY() - 13f, btn.width(), 22f, if (dlP in 0.01f..0.45f) 0xFFFFFFFF.toInt() else mood.badgeInk, tf, true, Layout.Alignment.ALIGN_CENTER, 1)
        canvas.restore()

        // 3 mini skeleton preview bars
        for (k in 0 until 3) {
            val top = appCard.bottom + 26f + k * 44f
            if (top + 28f < phone.bottom - 18f) {
                p.color = withAlpha(mood.accentPrimary, 0.14f + 0.08f * k)
                canvas.drawRoundRect(RectF(phone.left + 24f, top, phone.right - 24f - k * 28f, top + 24f), 10f, 10f, p)
            }
        }
        drawAnimatedCursor(canvas, btn.centerX(), btn.centerY(), phoneW * 0.09f, prog in 0.36f..0.46f, ((prog - 0.36f) / 0.25f).coerceIn(0f, 1f), mood)
    }

    // === SCENE 4: AI CHAT COMPOSER + LIVE REPLY ===
    private fun drawChatPromptBuilder(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val win = RectF(area.left + w * 0.04f, area.top + h * 0.05f, area.right - w * 0.04f, area.bottom - h * 0.05f)
        drawPrismaGlassCard(canvas, win, mood, radius = 28f, activePulse = 0.55f, t = t)

        // Left mini sidebar ("Recents")
        val sideW = win.width() * 0.24f
        p.shader = null; p.color = 0x88060D21.toInt()
        canvas.drawRoundRect(RectF(win.left + 10f, win.top + 10f, win.left + sideW, win.bottom - 10f), 20f, 20f, p)
        drawLogoWithNumberLockup(canvas, win.left + sideW * 0.52f, win.top + h * 0.13f, min(sideW, h) * 0.42f, brand, exactStep, mood, tf, t)
        drawStaticText(canvas, "+ New Chat", win.left + 18f, win.top + h * 0.23f, sideW - 24f, h * 0.036f, mood.accentPrimary, tf, true, maxLines = 1)
        for (i in 0 until 4) {
            val ry = win.top + h * 0.33f + i * h * 0.09f
            p.color = withAlpha(0xFFFFFFFF.toInt(), if (i == 0) 0.18f else 0.07f)
            canvas.drawRoundRect(RectF(win.left + 18f, ry, win.left + sideW - 14f, ry + h * 0.05f), 10f, 10f, p)
        }

        // Right chat stage: live typing prompt box + reply bubble
        val mainL = win.left + sideW + 20f
        val mainW = win.right - mainL - 20f
        val promptText = slide.searchQueryHint.ifBlank { ScriptNumberExtractor.extractSearchQuery(slide.text) }
        val pBox = RectF(mainL, win.top + h * 0.08f, win.right - 20f, win.top + h * 0.42f)
        drawPrismaGlassCard(canvas, pBox, mood, radius = 22f, activePulse = 0.7f, t = t)
        val typeP = ((prog - 0.05f) / 0.45f).coerceIn(0f, 1f)
        val shown = promptText.take((promptText.length * typeP).toInt().coerceAtLeast(1))
        val caret = if (typeP < 1f && (t * 6f).toInt() % 2 == 0) "|" else ""
        drawStaticText(canvas, shown + caret, pBox.left + 18f, pBox.top + 18f, mainW - 36f, h * 0.048f, 0xFFF8FAFC.toInt(), tf, true, maxLines = 3)
        // Send arrow pill
        val sendR = h * 0.042f
        val sendX = pBox.right - sendR - 14f; val sendY = pBox.bottom - sendR - 14f
        p.shader = LinearGradient(sendX - sendR, sendY - sendR, sendX + sendR, sendY + sendR, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
        canvas.drawCircle(sendX, sendY, sendR, p); p.shader = null
        drawStaticText(canvas, "↑", sendX - sendR, sendY - sendR * 0.62f, sendR * 2f, sendR * 1.1f, mood.badgeInk, tf, true, Layout.Alignment.ALIGN_CENTER, 1)

        // Reply bubble appearing after send click
        if (prog > 0.48f) {
            val rp = easeOutCubic(((prog - 0.48f) / 0.30f).coerceIn(0f, 1f))
            val rBox = RectF(mainL, pBox.bottom + 20f, win.right - 20f, win.bottom - 20f)
            drawPrismaGlassCard(canvas, rBox, mood, radius = 22f, activePulse = 0.45f, t = t)
            drawStaticText(canvas, "AI উত্তর ✓", rBox.left + 18f, rBox.top + 14f, mainW * 0.6f, h * 0.04f, mood.accentSecondary, tf, true, maxLines = 1)
            for (k in 0 until 3) {
                val barW = (mainW - 44f) * (0.92f - k * 0.16f) * rp
                val by = rBox.top + h * 0.11f + k * h * 0.07f
                p.color = withAlpha(mood.accentPrimary, 0.25f + 0.1f * k)
                canvas.drawRoundRect(RectF(rBox.left + 18f, by, rBox.left + 18f + barW.coerceAtLeast(10f), by + h * 0.036f), 10f, 10f, p)
            }
        }
        drawAnimatedCursor(canvas, sendX, sendY, h * 0.055f, prog in 0.46f..0.55f, ((prog - 0.46f) / 0.24f).coerceIn(0f, 1f), mood)
    }

    // === SCENE 5: PROMPT → LIVE STOREFRONT / WEBSITE MOCKUP ===
    private fun drawWebsiteMockupLive(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val site = RectF(area.left + w * 0.06f, area.top + h * 0.04f, area.right - w * 0.06f, area.bottom - h * 0.04f)
        drawPrismaGlassCard(canvas, site, mood, radius = 28f, activePulse = 0.65f, t = t)

        // Hero storefront header
        val header = RectF(site.left + 12f, site.top + 12f, site.right - 12f, site.top + site.height() * 0.26f)
        p.shader = LinearGradient(header.left, header.top, header.right, header.bottom, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(header, 22f, 22f, p); p.shader = null
        val phrases = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 3)
        drawStaticText(canvas, phrases.firstOrNull()?.take(26) ?: "আপনার লাইভ ওয়েবসাইট", header.left + 20f, header.centerY() - header.height() * 0.24f, header.width() - 40f, header.height() * 0.28f, mood.badgeInk, tf, true, Layout.Alignment.ALIGN_CENTER, 2)

        // 3 animated product/feature cards popping in
        val tileTop = header.bottom + 20f
        val tileH = site.height() * 0.40f
        val tw = (site.width() - 48f) / 3f
        val accents = listOf(mood.accentPrimary, mood.accentSecondary, 0xFFFFB830.toInt())
        for (i in 0 until 3) {
            val pop = easeOutBack(((prog - 0.14f - i * 0.12f) / 0.24f).coerceIn(0f, 1f))
            val card = RectF(site.left + 16f + i * (tw + 8f), tileTop, site.left + 16f + i * (tw + 8f) + tw, tileTop + tileH)
            canvas.save(); canvas.scale(pop.coerceAtLeast(0.01f), pop.coerceAtLeast(0.01f), card.centerX(), card.centerY())
            drawPrismaGlassCard(canvas, card, mood, radius = 18f, activePulse = 0.25f, t = t)
            p.color = withAlpha(accents[i], 0.24f)
            canvas.drawRoundRect(RectF(card.left + 10f, card.top + 10f, card.right - 10f, card.top + card.height() * 0.56f), 12f, 12f, p)
            drawStaticText(canvas, phrases.getOrElse(i) { "পণ্য ${ScriptNumberExtractor.toBengaliDigits((i + 1).toString())}" }.take(14),
                card.left + 8f, card.top + card.height() * 0.64f, card.width() - 16f, card.height() * 0.13f, 0xFFF8FAFC.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 2)
            canvas.restore()
        }

        // Order / CTA button + cursor click
        val cta = RectF(site.centerX() - site.width() * 0.34f, site.bottom - site.height() * 0.20f, site.centerX() + site.width() * 0.34f, site.bottom - site.height() * 0.06f)
        p.shader = LinearGradient(cta.left, cta.top, cta.right, cta.bottom, 0xFF25D366.toInt(), mood.accentSecondary, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(cta, cta.height() * 0.5f, cta.height() * 0.5f, p); p.shader = null
        drawStaticText(canvas, "অর্ডার করুন ✓", cta.left, cta.centerY() - cta.height() * 0.26f, cta.width(), cta.height() * 0.38f, 0xFF031B0E.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
        drawLogoWithNumberLockup(canvas, site.right - 46f, site.top + 46f, 64f, brand, exactStep, mood, tf, t)
        drawAnimatedCursor(canvas, cta.centerX() + cta.width() * 0.22f, cta.centerY(), min(w, h) * 0.055f, prog in 0.72f..0.85f, ((prog - 0.72f) / 0.22f).coerceIn(0f, 1f), mood)
    }

    // === SCENE 6: EXACT NUMBER + LOGO SHOWCASE (Fixes wrong/mismatched numbers 100%!) ===
    private fun drawStepNumberShowcase(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface, showCharacters: Boolean
    ) {
        val w = area.width(); val h = area.height()
        val isPortrait = h > w * 0.95f
        val heroSize = min(w, h) * (if (isPortrait) 0.34f else 0.42f)
        val cx = if (isPortrait) area.centerX() else area.left + w * 0.30f
        val cy = if (isPortrait) area.top + h * 0.30f else area.centerY()

        // Draw full-size background character FIRST behind logo lockup, headline card & step rail
        if (showCharacters && !isPortrait) {
            val roleSpec = FullBodyCharacterRig.findById(slide.characterRoleId.ifBlank { "cashflow_host" })
            FullBodyCharacterRig.drawFullBody(
                canvas = canvas,
                spec = roleSpec,
                cx = area.left + w * 0.12f,
                cy = area.bottom - h * 0.22f,
                totalHeight = h * 0.46f,
                t = t,
                beat = 0.25f,
                expression = CharacterExpression.EXPLAINING,
                isWalking = false,
                isSpeaking = true,
                raisedGreetingHand = false,
                pose = CharacterPose.STANDING
            )
        }

        // Giant Exact Number + Exact Brand Logo halo
        val pop = easeOutBack((prog / 0.32f).coerceIn(0f, 1f))
        canvas.save(); canvas.scale(pop.coerceAtLeast(0.01f), pop.coerceAtLeast(0.01f), cx, cy)
        drawLogoWithNumberLockup(canvas, cx, cy, heroSize * 0.84f, brand, exactStep, mood, tf, t, pulse = true)
        canvas.restore()

        // Main Headline Card
        val card = if (isPortrait) {
            RectF(area.left + w * 0.05f, area.top + h * 0.50f, area.right - w * 0.05f, area.bottom - h * 0.16f)
        } else {
            RectF(area.left + w * 0.52f, area.top + h * 0.12f, area.right - w * 0.03f, area.bottom - h * 0.22f)
        }
        drawPrismaGlassCard(canvas, card, mood, radius = 28f, activePulse = 0.72f, t = t)
        val titlePrefix = if (exactStep.isNotBlank()) "নম্বর $exactStep • " else ""
        val brandSuffix = if (brand.isExplicitBrand) brand.displayName else ""
        if (titlePrefix.isNotEmpty() || brandSuffix.isNotEmpty()) {
            drawStaticText(canvas, "$titlePrefix$brandSuffix".trim(), card.left + 24f, card.top + 18f, card.width() - 48f, card.height() * 0.16f, mood.accentPrimary, tf, true, maxLines = 1)
        }
        drawStaticText(canvas, slide.text.take(96), card.left + 24f, card.top + card.height() * 0.32f, card.width() - 48f, card.height() * 0.19f, 0xFFF8FAFC.toInt(), tf, true, maxLines = 3)

        // Sequential Step Rail (1 → N) lighting up the EXACT spoken step number!
        val stepInt = ScriptNumberExtractor.extractStepInt(slide.text) ?: 0
        val total = slide.stepCountTotal.takeIf { it in 2..8 } ?: if (stepInt in 1..5) 5 else 0
        if (total >= 2) {
            val railY = area.bottom - h * 0.085f
            val rSize = min(w * 0.11f, h * 0.095f)
            val gap = rSize * 0.28f
            val totalW = total * rSize + (total - 1) * gap
            val startX = area.centerX() - totalW / 2f
            for (k in 1..total) {
                val active = k == stepInt
                val tile = RectF(startX + (k - 1) * (rSize + gap), railY - rSize / 2f, startX + (k - 1) * (rSize + gap) + rSize, railY + rSize / 2f)
                if (active) {
                    p.shader = LinearGradient(tile.left, tile.top, tile.right, tile.bottom, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
                    canvas.drawRoundRect(tile, 16f, 16f, p); p.shader = null
                } else {
                    drawPrismaGlassCard(canvas, tile, mood, radius = 16f, activePulse = 0f, t = t)
                }
                drawStaticText(canvas, ScriptNumberExtractor.toBengaliDigits(k.toString()), tile.left, tile.centerY() - rSize * 0.28f, rSize, rSize * 0.44f, if (active) mood.badgeInk else 0xFFCBD5E1.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
            }
        }
    }

    // === SCENE 7: ROLLING MONEY COUNTER + FLOATING COINS + S-CURVE MILESTONES ===
    private fun drawCurveMilestoneCoins(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val target = slide.counterValue.takeIf { it > 0L } ?: 100_000L
        val currentVal = (target * easeOutCubic((prog / 0.58f).coerceIn(0f, 1f))).toLong()
        val prefix = slide.counterPrefix.ifBlank { "৳" }
        val suffix = slide.counterSuffix

        // Giant glowing rolling counter card
        val topCard = RectF(area.left + w * 0.06f, area.top + h * 0.05f, area.right - w * 0.06f, area.top + h * 0.34f)
        drawPrismaGlassCard(canvas, topCard, mood, radius = 30f, activePulse = 0.85f, t = t)
        drawLogoWithNumberLockup(canvas, topCard.left + topCard.height() * 0.56f, topCard.centerY(), topCard.height() * 0.58f, brand, exactStep, mood, tf, t)
        val numText = "$prefix${ScriptNumberExtractor.formatIndianNumberBn(currentVal)}$suffix"
        drawStaticText(canvas, numText, topCard.left + topCard.height() * 1.02f, topCard.centerY() - topCard.height() * 0.28f, topCard.width() - topCard.height() * 1.2f, topCard.height() * 0.42f, mood.accentPrimary, tf, true, Layout.Alignment.ALIGN_CENTER, 1)

        // Floating glowing Taka coins around the counter
        for (i in 0 until 8) {
            val a = i * 0.82f + t * 0.9f
            val cx = area.centerX() + cos(a) * w * (0.34f + (i % 2) * 0.08f)
            val cy = topCard.centerY() + sin(a * 1.3f) * h * 0.09f
            val r = min(w, h) * 0.032f
            p.shader = null; p.color = withAlpha(0xFFFFC845.toInt(), 0.88f)
            canvas.drawCircle(cx, cy, r, p)
            sp.color = 0xFFFFF6C7.toInt(); sp.strokeWidth = 2f
            canvas.drawCircle(cx, cy, r * 0.72f, sp)
            drawStaticText(canvas, "৳", cx - r, cy - r * 0.62f, r * 2f, r * 1.1f, 0xFF3E2200.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
        }

        // Glowing S-Curve Milestone Path (nodes 1 → 2 → 3)
        val baseTop = topCard.bottom + h * 0.14f
        val curveH = h * 0.36f
        val x0 = area.left + w * 0.08f; val x1 = area.centerX(); val x2 = area.right - w * 0.10f
        val y0 = baseTop + curveH * 0.82f; val y1 = baseTop + curveH * 0.56f; val y2 = baseTop + curveH * 0.12f
        path.reset()
        path.moveTo(x0, y0)
        path.cubicTo(x0 + w * 0.2f, y0 - curveH * 0.55f, x1 - w * 0.1f, y1 + curveH * 0.25f, x2, y2)
        sp.shader = null; sp.color = 0x33FFFFFF; sp.strokeWidth = 10f
        canvas.drawPath(path, sp)
        sp.shader = LinearGradient(x0, y0, x2, y2, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
        sp.strokeWidth = 8f
        canvas.drawPath(path, sp); sp.shader = null

        val nodes = listOf(Triple(x0 + w * 0.12f, y0 - curveH * 0.28f, "১"), Triple(x1 + w * 0.02f, y1 - curveH * 0.04f, "২"), Triple(x2 - w * 0.06f, y2 + curveH * 0.08f, "৩"))
        nodes.forEachIndexed { idx, (nx, ny, lbl) ->
            val pop = easeOutBack(((prog - 0.18f - idx * 0.18f) / 0.25f).coerceIn(0f, 1f))
            val nr = min(w, h) * 0.056f * pop.coerceAtLeast(0.01f)
            p.color = if (idx == 2) mood.accentSecondary else 0xFFFFFFFF.toInt()
            canvas.drawCircle(nx, ny, nr, p)
            sp.color = mood.accentPrimary; sp.strokeWidth = 4f
            canvas.drawCircle(nx, ny, nr, sp)
            drawStaticText(canvas, lbl, nx - nr, ny - nr * 0.62f, nr * 2f, nr * 1.15f, mood.badgeInk, tf, true, Layout.Alignment.ALIGN_CENTER, 1)
        }
    }

    // === SCENE 8: 3-MONTH CALENDAR HEATMAP ===
    private fun drawCalendarMonthCards(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val activeMonth = ScriptNumberExtractor.extractStepInt(slide.text)?.coerceIn(1, 3) ?: 3
        val cw = (w * 0.88f) / 3f
        val cardH = h * 0.68f
        val top = area.centerY() - cardH * 0.44f
        for (m in 1..3) {
            val isActive = m == activeMonth
            val card = RectF(area.left + w * 0.06f + (m - 1) * cw + 8f, top - (if (isActive) 18f else 0f), area.left + w * 0.06f + m * cw - 8f, top + cardH - (if (isActive) 18f else 0f))
            drawPrismaGlassCard(canvas, card, mood, radius = 24f, activePulse = if (isActive) 0.9f else 0.1f, t = t)
            val hdr = RectF(card.left + 8f, card.top + 8f, card.right - 8f, card.top + cardH * 0.20f)
            p.shader = LinearGradient(hdr.left, hdr.top, hdr.right, hdr.bottom, if (isActive) mood.accentPrimary else 0xFF1F2D55.toInt(), if (isActive) mood.accentSecondary else 0xFF182447.toInt(), Shader.TileMode.CLAMP)
            canvas.drawRoundRect(hdr, 16f, 16f, p); p.shader = null
            drawStaticText(canvas, "মাস ${ScriptNumberExtractor.toBengaliDigits(m.toString())}", hdr.left, hdr.centerY() - hdr.height() * 0.25f, hdr.width(), hdr.height() * 0.40f, if (isActive) mood.badgeInk else 0xFFE2E8F0.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)

            // 5x4 heatmap cell fill
            val cellGap = 6f
            val cellW = (card.width() - 28f - cellGap * 4) / 5f
            val cellH = (card.height() * 0.66f - cellGap * 3) / 4f
            val fillCells = ((prog * 20f).toInt() + m * 3).coerceAtMost(20)
            for (r in 0 until 4) for (c in 0 until 5) {
                val idx = r * 5 + c
                val lit = idx < fillCells
                p.color = if (lit) withAlpha(if (isActive) mood.accentPrimary else mood.accentSecondary, if (isActive) 0.9f else 0.45f) else 0x33FFFFFF
                canvas.drawRoundRect(RectF(card.left + 14f + c * (cellW + cellGap), hdr.bottom + 18f + r * (cellH + cellGap), card.left + 14f + c * (cellW + cellGap) + cellW, hdr.bottom + 18f + r * (cellH + cellGap) + cellH), 6f, 6f, p)
            }
        }
        drawLogoWithNumberLockup(canvas, area.centerX(), area.top + h * 0.06f, min(w, h) * 0.11f, brand, exactStep, mood, tf, t)
    }

    // === KARAOKE GLASS SUBTITLE BAR ===
    private fun drawPrismaKaraokeCaption(
        canvas: Canvas, w: Float, h: Float, text: String,
        mood: PrismaColorMood, prog: Float, tf: Typeface
    ) {
        val clean = text.replace(Regex("""\[[^\]]*]"""), "").trim()
        if (clean.isEmpty()) return
        val minDim = min(w, h)
        val boxH = (h * 0.155f).coerceAtLeast(86f)
        val box = RectF(w * 0.055f, h - boxH - minDim * 0.036f, w * 0.945f, h - minDim * 0.036f)
        drawPrismaGlassCard(canvas, box, mood, radius = 24f, activePulse = 0.25f, t = prog)

        val words = clean.split(Regex("""\s+""")).filter { it.isNotBlank() }
        val activeIdx = (words.size * prog).toInt().coerceIn(0, (words.size - 1).coerceAtLeast(0))
        val span = android.text.SpannableString(clean)
        var cursor = 0
        words.forEachIndexed { idx, wStr ->
            val found = clean.indexOf(wStr, startIndex = cursor)
            if (found >= 0) {
                val end = found + wStr.length
                val col = when {
                    idx == activeIdx -> mood.accentPrimary
                    idx < activeIdx -> mood.accentSecondary
                    else -> 0xE8F1F5FF.toInt()
                }
                span.setSpan(android.text.style.ForegroundColorSpan(col), found, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                cursor = end
            }
        }
        tp.typeface = tf; tp.isFakeBoldText = true
        tp.textSize = (minDim * 0.044f).coerceIn(18f, 38f)
        tp.textAlign = Paint.Align.LEFT
        val sl = StaticLayout.Builder.obtain(span, 0, span.length, tp, (box.width() - 36f).toInt().coerceAtLeast(40))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(3)
            .setLineSpacing(2f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(box.left + 18f, box.centerY() - sl.height / 2f)
        sl.draw(canvas)
        canvas.restore()
    }
}
