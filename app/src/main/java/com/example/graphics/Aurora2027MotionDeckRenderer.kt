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
import com.example.data.Aurora2027MotionCatalog
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.MotionSlide
import com.example.data.ObsidianMotionCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * AURORA NEO 2027 — Flagship Motion Graphics & Card Renderer.
 *
 * Brand-new 2027 visual palette (NOT the old brown/gold or flat teal/orange palettes):
 * - Deep Cosmic Midnight Indigo canvas (#040714 -> #0B122E -> #131B42)
 * - Animated Aurora light blooms: Electric Cyan (#00E5FF), Luminous Violet (#8B5CF6), Prism Mint (#10F5A0)
 * - Semantic accents: Solar Coral (#FF4D6D) for strikes/warnings, Champagne Amber (#FBBF24) for profit/keys
 * - Frosted multi-layer glassmorphic cards with glowing gradient rim borders & specular light sweeps
 * - Strict script-to-logo matching via ExactLogoResolver (zero wrong logos!)
 * - Expressive full-body Bengali character roles seamlessly interacting beside animated cards!
 */
object Aurora2027MotionDeckRenderer {

    const val BG_DEEP = 0xFF040714.toInt()
    const val BG_MID = 0xFF0B122E.toInt()
    const val BG_GLOW = 0xFF15204D.toInt()

    const val CYAN = 0xFF00E5FF.toInt()
    const val VIOLET = 0xFF8B5CF6.toInt()
    const val MINT = 0xFF10F5A0.toInt()
    const val CORAL = 0xFFFF4D6D.toInt()
    const val AMBER = 0xFFFBBF24.toInt()

    const val GLASS_FILL = 0xE20F1738.toInt()
    const val GLASS_LIGHT = 0xF5F8FAFC.toInt()
    const val GLASS_RIM = 0x8838BDF8.toInt()

    const val TEXT_WHITE = 0xFFF8FAFC.toInt()
    const val TEXT_MUTED = 0xFFA5B4CE.toInt()
    const val INK_DARK = 0xFF0B1120.toInt()

    internal val p = Paint(Paint.ANTI_ALIAS_FLAG)
    internal val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    internal val dashP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(12f, 9f), 0f)
    }
    internal val rect = RectF()
    internal val path = Path()

    fun easeOutBack(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        val c1 = 1.70158f
        val c3 = c1 + 1f
        val tm1 = t - 1f
        return 1f + c3 * tm1 * tm1 * tm1 + c1 * tm1 * tm1
    }

    fun easeOutCubic(x: Float): Float {
        val t = 1f - x.coerceIn(0f, 1f)
        return 1f - t * t * t
    }

    fun renderAuroraFrame(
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
        showCashflowCornerLogo: Boolean = false
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val isPortrait = h > w * 1.05f
        val pr = slideProgress.coerceIn(0f, 1f)
        val t = globalTimeSec

        drawAuroraBackground(canvas, w, h, t, slide.index)

        // Resolve ONLY real mentioned brand logo OR matching semantic topic icon — NEVER random!
        val resolvedIcon = ExactLogoResolver.resolve(
            text = slide.text,
            explicitHint = slide.brandLogoKey.ifBlank { slide.obsidianIconKey.ifBlank { slide.explicitIconHint } }
        )
        val sceneKey = slide.auroraSceneKey.ifBlank { "character_spotlight_cards" }.lowercase()
        val phrases = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, 4)
        val headline = phrases.firstOrNull()?.take(36) ?: slide.text.take(36)

        val topPad = if (isPortrait) h * 0.048f else h * 0.045f
        drawHeaderBar(canvas, w, h, topPad, slide, resolvedIcon, headline, totalSlides, tf, pr, t, isPortrait, showCashflowCornerLogo)

        val stageTop = topPad + (if (isPortrait) 64f else 58f)
        val subHeight = if (isPortrait) h * 0.165f else h * 0.185f
        val stage = RectF(w * 0.055f, stageTop, w * 0.945f, h - subHeight - h * 0.015f)

        // Dispatch premium 2027 motion card choreography
        when (sceneKey) {
            "shutter_showcase" -> drawShutterShowcase(canvas, stage, slide, resolvedIcon, phrases, tf, pr, t, isPortrait, showCharacters)
            "split_compare_strike" -> drawSplitCompareStrike(canvas, stage, slide, resolvedIcon, phrases, tf, pr, t, isPortrait)
            "formula_calc_board" -> drawFormulaCalcBoard(canvas, stage, slide, resolvedIcon, phrases, tf, pr, t, isPortrait)
            "hub_spoke_network" -> drawHubSpokeNetwork(canvas, stage, slide, resolvedIcon, phrases, tf, pr, t, isPortrait)
            "prohibition_slam" -> drawProhibitionSlam(canvas, stage, slide, resolvedIcon, phrases, tf, pr, t, isPortrait, showCharacters)
            "checklist_pills_cascade" -> drawChecklistCascade(canvas, stage, slide, resolvedIcon, phrases, tf, pr, t, isPortrait, showCharacters)
            else -> Aurora2027MotionScenesExt.drawExtendedScene(
                canvas, stage, sceneKey, slide, resolvedIcon, phrases, tf, pr, t, isPortrait, showCharacters, brandName
            )
        }

        // Smooth circular iris glow transition on slide open (inspired by Reference Video 2!)
        if (pr < 0.12f) {
            val trans = pr / 0.12f
            val maxR = kotlin.math.hypot(w, h) * 0.6f
            sp.shader = LinearGradient(0f, 0f, w, h, intArrayOf(CYAN, VIOLET, MINT), null, Shader.TileMode.CLAMP)
            sp.strokeWidth = (1f - trans) * 14f + 2f
            sp.alpha = ((1f - trans) * 200).toInt()
            canvas.drawCircle(w * 0.5f, h * 0.48f, trans * maxR, sp)
            sp.alpha = 255
            sp.shader = null
        }

        // Bottom kinetic Aurora karaoke subtitle bar
        drawKineticAuroraSubtitle(
            canvas = canvas,
            cx = w * 0.5f,
            bottomY = h - (if (isPortrait) h * 0.068f else h * 0.052f),
            maxWidth = w * 0.90f,
            text = slide.text,
            highlights = slide.highlightedKeywords,
            tf = tf,
            progress = pr,
            isPortrait = isPortrait
        )
    }

    private fun drawAuroraBackground(canvas: Canvas, w: Float, h: Float, t: Float, slideIdx: Int) {
        p.shader = LinearGradient(
            0f, 0f, w * 0.3f, h,
            intArrayOf(BG_DEEP, BG_MID, BG_DEEP),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, p)
        p.shader = null

        // Flowing Aurora radial light blooms (shift gently per slide for visual freshness)
        val phase = slideIdx * 0.9f
        val blob1X = w * (0.22f + sin(t * 0.35f + phase) * 0.12f)
        val blob1Y = h * (0.24f + cos(t * 0.28f + phase) * 0.08f)
        p.shader = RadialGradient(
            blob1X, blob1Y, maxOf(w, h) * 0.56f,
            intArrayOf(0x3600E5FF, 0x1000E5FF, 0x00000000),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, p)

        val blob2X = w * (0.78f + cos(t * 0.3f + phase) * 0.1f)
        val blob2Y = h * (0.36f + sin(t * 0.25f + phase) * 0.1f)
        p.shader = RadialGradient(
            blob2X, blob2Y, maxOf(w, h) * 0.58f,
            intArrayOf(0x3A8B5CF6, 0x108B5CF6, 0x00000000),
            floatArrayOf(0f, 0.48f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, p)

        val blob3X = w * (0.50f + sin(t * 0.22f - phase) * 0.18f)
        val blob3Y = h * (0.82f + cos(t * 0.2f) * 0.06f)
        p.shader = RadialGradient(
            blob3X, blob3Y, maxOf(w, h) * 0.46f,
            intArrayOf(0x2810F5A0, 0x0810F5A0, 0x00000000),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, p)
        p.shader = null

        // Ultra-refined 2027 coordinate dot grid (subtle parallax)
        val step = (min(w, h) * 0.068f).coerceIn(32f, 56f)
        val offX = (t * 6f) % step
        p.color = 0x18CBD5E1
        var y = step * 0.5f
        while (y < h) {
            var x = offX
            while (x < w) {
                canvas.drawCircle(x, y, 1.4f, p)
                x += step
            }
            y += step
        }

        // Drifting neon micro-sparks
        for (i in 0 until 20) {
            val seed = i * 71.9f
            val px = ((sin(seed) * 0.5f + 0.5f) * w + sin(t * 0.4f + i) * 18f)
            val py = (((cos(seed * 1.4f) * 0.5f + 0.5f) * h - t * (8f + (i % 4) * 3f)) % h + h) % h
            val col = when (i % 3) {
                0 -> CYAN
                1 -> MINT
                else -> VIOLET
            }
            p.color = Color.argb(65 + (sin(t * 2f + i) * 35f).toInt().coerceIn(-30, 60), Color.red(col), Color.green(col), Color.blue(col))
            canvas.drawCircle(px, py, 1.6f + (i % 3) * 0.9f, p)
        }
    }

    /**
     * Reusable 2027 Glassmorphic Card primitive with ambient neon shadow,
     * animated gradient rim border, subtle top reflection, and entry light sweep.
     */
    fun drawGlassCard(
        canvas: Canvas,
        bounds: RectF,
        radius: Float = 24f,
        accentStart: Int = CYAN,
        accentEnd: Int = VIOLET,
        fillColor: Int = GLASS_FILL,
        strokeWidth: Float = 2.4f,
        sweepProgress: Float = 0.5f,
        glowAlpha: Int = 65
    ) {
        // Ambient neon glow shadow beneath card
        p.shader = null
        p.color = Color.argb(glowAlpha, Color.red(accentStart), Color.green(accentStart), Color.blue(accentStart))
        rect.set(bounds.left - 3f, bounds.top + 8f, bounds.right + 3f, bounds.bottom + 14f)
        canvas.drawRoundRect(rect, radius + 4f, radius + 4f, p)

        // Main frosted glass surface
        p.color = fillColor
        canvas.drawRoundRect(bounds, radius, radius, p)

        // Subtle inner top highlight wash
        canvas.save()
        val clip = Path().apply { addRoundRect(bounds, radius, radius, Path.Direction.CW) }
        canvas.clipPath(clip)
        p.shader = LinearGradient(
            bounds.left, bounds.top, bounds.left, bounds.top + bounds.height() * 0.48f,
            intArrayOf(0x1EFFFFFF, 0x00FFFFFF),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(bounds, p)

        // Entry diagonal specular sheen sweep
        if (sweepProgress in 0.05f..0.95f) {
            val sx = bounds.left - bounds.width() * 0.35f + sweepProgress * bounds.width() * 1.7f
            p.shader = LinearGradient(
                sx - 40f, bounds.top, sx + 40f, bounds.bottom,
                intArrayOf(0x00FFFFFF, 0x26FFFFFF, 0x00FFFFFF),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(bounds, p)
        }
        p.shader = null
        canvas.restore()

        // Crisp glowing gradient border rim
        sp.shader = LinearGradient(
            bounds.left, bounds.top, bounds.right, bounds.bottom,
            intArrayOf(accentStart, accentEnd),
            null,
            Shader.TileMode.CLAMP
        )
        sp.strokeWidth = strokeWidth
        canvas.drawRoundRect(bounds, radius, radius, sp)
        sp.shader = null
    }

    private fun drawHeaderBar(
        canvas: Canvas,
        w: Float,
        h: Float,
        top: Float,
        slide: MotionSlide,
        resolvedIcon: ResolvedIcon,
        headline: String,
        totalSlides: Int,
        tf: Typeface,
        pr: Float,
        t: Float,
        isPortrait: Boolean,
        showCashflowCornerLogo: Boolean
    ) {
        val enter = easeOutCubic((pr / 0.16f).coerceIn(0f, 1f))
        val pillH = if (isPortrait) 50f else 46f
        val baseLeftX = if (showCashflowCornerLogo) {
            CashflowCornerLogoOverlay.rightEdgeWithGap(w, h, 0.018f)
        } else {
            w * 0.05f
        }
        val leftX = baseLeftX - (1f - enter) * 28f
        val label = if (resolvedIcon.isExplicitBrand) {
            resolvedIcon.displayName
        } else {
            resolvedIcon.displayName.ifBlank { headline.take(18) }
        }
        val numStr = ObsidianMotionCatalog.toBengaliDigits((slide.index + 1).toString())

        p.typeface = tf
        p.isFakeBoldText = true
        p.textSize = if (isPortrait) 19f else 17f
        val maxLabelW = (w * 0.58f - baseLeftX - 110f).coerceAtLeast(80f)
        var shownLabel = label
        while (shownLabel.length > 4 && p.measureText(shownLabel) > maxLabelW) {
            shownLabel = shownLabel.dropLast(2) + "…"
        }
        val pillW = 94f + p.measureText(shownLabel) + 22f
        val pillRect = RectF(leftX, top, leftX + pillW, top + pillH)
        drawGlassCard(canvas, pillRect, radius = pillH * 0.5f, accentStart = CYAN, accentEnd = VIOLET, strokeWidth = 1.8f, glowAlpha = 45, sweepProgress = -1f)

        // Number pill
        rect.set(leftX + 6f, top + 6f, leftX + 42f, top + pillH - 6f)
        p.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, CYAN, VIOLET, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, (pillH - 12f) * 0.5f, (pillH - 12f) * 0.5f, p)
        p.shader = null
        p.color = INK_DARK
        p.textAlign = Paint.Align.CENTER
        p.textSize = 17f
        canvas.drawText(numStr, rect.centerX(), rect.centerY() + 6f, p)

        // Exact matched brand logo OR clean topic icon
        ExactLogoResolver.drawResolvedIcon(canvas, resolvedIcon, leftX + 66f, top + pillH * 0.5f, pillH * 0.72f, tf, drawTileBg = true, t = t)

        // Label text
        p.color = TEXT_WHITE
        p.textAlign = Paint.Align.LEFT
        p.textSize = if (isPortrait) 18.5f else 16.5f
        canvas.drawText(shownLabel, leftX + 92f, top + pillH * 0.5f + 6f, p)

        // Top-right progress step tracker
        val dotCount = totalSlides.coerceIn(4, 16)
        val dotStart = w * 0.62f
        val dotEnd = w * 0.945f
        val activeDot = ((slide.index.toFloat() / totalSlides.coerceAtLeast(1)) * dotCount).toInt().coerceIn(0, dotCount - 1)
        val stepW = (dotEnd - dotStart) / (dotCount - 1).coerceAtLeast(1)
        for (i in 0 until dotCount) {
            val dx = dotStart + i * stepW
            val dy = top + pillH * 0.5f
            if (i == activeDot) {
                val rw = 16f + sin(t * 4f) * 2f
                rect.set(dx - rw * 0.5f, dy - 4.5f, dx + rw * 0.5f, dy + 4.5f)
                p.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, CYAN, MINT, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(rect, 4.5f, 4.5f, p)
                p.shader = null
            } else {
                p.color = if (i < activeDot) 0xBB10F5A0.toInt() else 0x4464748B
                canvas.drawCircle(dx, dy, if (i < activeDot) 4.0f else 3.2f, p)
            }
        }
    }

    /**
     * Picks the best expressive Bengali human character role directly from the slide's script.
     */
    fun pickCharacterForSlide(slide: MotionSlide): FullBodyCharacterRig.RoleSpec {
        val lower = "${slide.text} ${slide.settingDetails}".lowercase()
        val explicit = slide.characterRoleId.takeIf { it.isNotBlank() && it != "narrator" }
        if (explicit != null) return FullBodyCharacterRig.findById(explicit)
        return when {
            listOf("ফার্মেসি", "ফার্মাসিস্ট", "ওষুধ", "রোগী", "ডাক্তার", "pharmacy", "doctor").any { lower.contains(it) } ->
                FullBodyCharacterRig.findById("doctor")
            listOf("মিস্ত্রি", "প্লাম্বার", "ইলেকট্রিশিয়ান", "রংমিস্ত্রি", "হার্ডওয়্যার", "পাইপ", "worker").any { lower.contains(it) } ->
                FullBodyCharacterRig.findById("worker")
            listOf("এআই", "ai", "অটোমেশন", "প্রম্পট", "chatgpt", "gemini", "perplexity").any { lower.contains(it) } ->
                FullBodyCharacterRig.findById("ai_prompt_engineer")
            listOf("এসইও", "seo", "গুগল ম্যাপ", "google map", "র‍্যাংক").any { lower.contains(it) } ->
                FullBodyCharacterRig.findById("seo_specialist")
            listOf("মার্কেটিং", "বিজ্ঞাপন", "অ্যাড", "marketing", "ads").any { lower.contains(it) } ->
                FullBodyCharacterRig.findById("digital_marketer")
            listOf("হিসাব", "লাভ", "পুঁজি", "roi", "বাজেট", "খাতা").any { lower.contains(it) } ->
                FullBodyCharacterRig.findById("roi_accountant")
            listOf("চাচা", "বয়স্ক", "বৃদ্ধ", "বাবা", "দাদা", "elder").any { lower.contains(it) } ->
                FullBodyCharacterRig.findById("father")
            listOf("কাস্টমার", "গ্রাহক", "মহিলা", "আপা", "নারী", "customer").any { lower.contains(it) } ->
                FullBodyCharacterRig.findById("female_online_entrepreneur")
            else -> FullBodyCharacterRig.findById("cashflow_host")
        }
    }

    /**
     * Draws an expressive animated Bengali character standing on a glowing Aurora pedestal!
     */
    fun drawCharacterWithPedestal(
        canvas: Canvas,
        spec: FullBodyCharacterRig.RoleSpec,
        cx: Float,
        feetY: Float,
        height: Float,
        slide: MotionSlide,
        tf: Typeface,
        pr: Float,
        t: Float
    ) {
        val enter = easeOutBack(((pr - 0.08f) / 0.25f).coerceIn(0f, 1f))
        if (enter <= 0.01f) return
        val lower = slide.text.lowercase()
        val expr = when {
            listOf("সাবধান", "ভুল", "ঝুঁকি", "ক্ষতি", "বন্ধ", "রাগ", "মেয়াদ").any { lower.contains(it) } -> CharacterExpression.ANGRY_WARNING
            listOf("সফল", "লাভ", "সাবস্ক্রাইব", "ধন্যবাদ", "হাফেজ", "বেশি", "চমৎকার", "ভালো").any { lower.contains(it) } -> CharacterExpression.HAPPY
            listOf("চিন্তা", "কিভাবে", "কোনটা", "কেন", "ভাবুন", "?").any { lower.contains(it) } -> CharacterExpression.THINKING_CONFUSED
            else -> CharacterExpression.EXPLAINING
        }
        val pose = when {
            listOf("ডেলিভারি", "দৌড়ে", "আসে", "যাচ্ছে", "এসেছে").any { lower.contains(it) } -> CharacterPose.WALKING
            else -> CharacterPose.STANDING
        }

        // Neon Aurora floor pedestal ring
        p.shader = RadialGradient(
            cx, feetY, height * 0.42f,
            intArrayOf(0x6600E5FF, 0x228B5CF6, 0x00000000),
            null, Shader.TileMode.CLAMP
        )
        rect.set(cx - height * 0.34f, feetY - height * 0.08f, cx + height * 0.34f, feetY + height * 0.10f)
        canvas.drawOval(rect, p)
        p.shader = null
        sp.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, CYAN, MINT, Shader.TileMode.CLAMP)
        sp.strokeWidth = 2.4f
        canvas.drawOval(rect, sp)
        sp.shader = null

        canvas.save()
        val scale = 0.65f + 0.35f * enter
        canvas.translate(cx, feetY)
        canvas.scale(scale, scale)
        FullBodyCharacterRig.drawFullBody(
            canvas = canvas,
            spec = spec,
            cx = 0f,
            cy = -height * 0.50f,
            totalHeight = height,
            t = t,
            beat = sin(t * 6f).coerceAtLeast(0f) * 0.4f,
            expression = expr,
            isWalking = pose == CharacterPose.WALKING,
            isSpeaking = true,
            raisedGreetingHand = expr == CharacterExpression.HAPPY || listOf("হাফেজ", "সাবস্ক্রাইব", "নমস্কার", "সালাম").any { lower.contains(it) },
            pose = pose,
            onPhoneCall = listOf("ফোন", "কল", "whatsapp", "অর্ডার").any { lower.contains(it) }
        )
        canvas.restore()

        // Small glowing role pill badge under feet
        val roleLbl = spec.displayLabel.take(16)
        p.typeface = tf
        p.isFakeBoldText = true
        p.textSize = (height * 0.058f).coerceIn(13f, 18f)
        val bw = p.measureText(roleLbl) + 24f
        rect.set(cx - bw * 0.5f, feetY + 10f, cx + bw * 0.5f, feetY + 34f)
        p.color = 0xCC0F1738.toInt()
        canvas.drawRoundRect(rect, 12f, 12f, p)
        sp.color = CYAN
        sp.strokeWidth = 1.4f
        canvas.drawRoundRect(rect, 12f, 12f, sp)
        p.color = TEXT_WHITE
        p.textAlign = Paint.Align.CENTER
        canvas.drawText(roleLbl, cx, rect.centerY() + 5f, p)
    }

    // ---- SCENE 1: 3-Column Glass Shutter Cards (unlocks & lifts smoothly!) ----
    private fun drawShutterShowcase(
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
        val cx = stage.centerX()
        val title = phrases.firstOrNull() ?: slide.text.take(30)
        p.typeface = tf
        p.isFakeBoldText = true
        p.textAlign = Paint.Align.CENTER
        p.textSize = if (isPortrait) 32f else 34f
        p.color = TEXT_WHITE
        canvas.drawText(title.take(34), cx, stage.top + 38f, p)

        val cards = phrases.drop(1).ifEmpty { listOf("ধাপ ১", "ধাপ ২", "ধাপ ৩") }.take(3)
        val cols = 3
        val gap = stage.width() * 0.032f
        val areaW = if (showCharacters && !isPortrait) stage.width() * 0.74f else stage.width()
        val startX = if (showCharacters && !isPortrait) stage.left else stage.left
        val cardW = (areaW - gap * (cols - 1)) / cols
        val cardTop = stage.top + 70f
        val cardBot = stage.bottom - (if (isPortrait && showCharacters) stage.height() * 0.25f else 18f)
        val cardH = (cardBot - cardTop).coerceAtLeast(160f)

        if (showCharacters) {
            val spec = pickCharacterForSlide(slide)
            val chX = if (isPortrait) stage.right - stage.width() * 0.18f else stage.right - stage.width() * 0.11f
            val chH = if (isPortrait) stage.height() * 0.44f else stage.height() * 0.84f
            drawCharacterWithPedestal(canvas, spec, chX, stage.bottom - 4f, chH, slide, tf, pr, t)
        }

        val accents = listOf(CYAN to MINT, AMBER to CORAL, VIOLET to CYAN)
        for (i in 0 until cols) {
            val itemText = cards.getOrNull(i) ?: "পয়েন্ট ${ObsidianMotionCatalog.toBengaliDigits((i + 1).toString())}"
            val cLeft = startX + i * (cardW + gap)
            val enter = easeOutBack(((pr - i * 0.14f) / 0.28f).coerceIn(0f, 1f))
            val lift = (1f - enter) * 44f
            val cRect = RectF(cLeft, cardTop + lift, cLeft + cardW, cardTop + cardH + lift)
            val (a1, a2) = accents[i % accents.size]
            drawGlassCard(canvas, cRect, 24f, a1, a2, sweepProgress = (pr * 2f - i * 0.35f))

            // Top glowing header bar with lock->unlock icon
            val headerRect = RectF(cRect.left + 8f, cRect.top + 8f, cRect.right - 8f, cRect.top + 52f)
            p.shader = LinearGradient(headerRect.left, headerRect.top, headerRect.right, headerRect.bottom, a1, a2, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(headerRect, 16f, 16f, p)
            p.shader = null
            p.color = INK_DARK
            p.textAlign = Paint.Align.CENTER
            p.textSize = 22f
            canvas.drawText(ObsidianMotionCatalog.toBengaliDigits((i + 1).toString()), headerRect.centerX(), headerRect.centerY() + 8f, p)

            // Animated lifting shutter slats inside card
            val unlock = ((pr - 0.18f - i * 0.16f) / 0.30f).coerceIn(0f, 1f)
            val bodyTop = headerRect.bottom + 14f
            val bodyH = cRect.bottom - bodyTop - 16f
            val itemIcon = ExactLogoResolver.resolve(itemText, if (i == 0 && resolvedIcon.isExplicitBrand) resolvedIcon.key else "")
            ExactLogoResolver.drawResolvedIcon(canvas, itemIcon, cRect.centerX(), bodyTop + bodyH * 0.34f, min(cardW, bodyH) * 0.42f, tf, true, t)

            // Card text directly from user script
            p.color = TEXT_WHITE
            p.textSize = if (isPortrait) 19f else 21f
            drawWrappedCentered(canvas, itemText, cRect.centerX(), bodyTop + bodyH * 0.72f, cardW - 22f, p, 2)

            // Shutter curtain lifting upward as card unlocks
            if (unlock < 0.99f) {
                val slatH = bodyH * (1f - easeOutCubic(unlock))
                val sRect = RectF(cRect.left + 10f, bodyTop, cRect.right - 10f, bodyTop + slatH)
                p.color = 0xEE182348.toInt()
                canvas.drawRoundRect(sRect, 12f, 12f, p)
                sp.color = 0x4438BDF8
                sp.strokeWidth = 1.6f
                var ly = bodyTop + 14f
                while (ly < sRect.bottom - 6f) {
                    canvas.drawLine(sRect.left + 12f, ly, sRect.right - 12f, ly, sp)
                    ly += 16f
                }
            }
        }
    }

    // ---- SCENE 2: Split Compare + Animated Red Strike-Through Stamp ----
    private fun drawSplitCompareStrike(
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
        val gap = stage.width() * 0.045f
        val leftW = (stage.width() - gap) * 0.5f
        val cardTop = stage.top + 16f
        val cardBot = stage.bottom - 14f
        val lEnter = easeOutBack((pr / 0.25f).coerceIn(0f, 1f))
        val rEnter = easeOutBack(((pr - 0.18f) / 0.25f).coerceIn(0f, 1f))

        val leftRect = RectF(stage.left - (1f - lEnter) * 50f, cardTop, stage.left + leftW - (1f - lEnter) * 50f, cardBot)
        val rightRect = RectF(stage.left + leftW + gap + (1f - rEnter) * 50f, cardTop, stage.right + (1f - rEnter) * 50f, cardBot)

        val leftText = phrases.getOrNull(0) ?: "পুরনো পদ্ধতি"
        val rightText = phrases.getOrNull(1) ?: phrases.getOrNull(0) ?: "সঠিক পদ্ধতি"
        val subLeft = phrases.getOrNull(2).orEmpty()
        val subRight = phrases.getOrNull(3).orEmpty()

        // Left Card (Risk / Strike-Out)
        drawGlassCard(canvas, leftRect, 26f, CORAL, 0xFFFB7185.toInt(), glowAlpha = 55, sweepProgress = pr * 1.4f)
        ExactLogoResolver.drawResolvedIcon(canvas, ExactLogoResolver.resolve(leftText), leftRect.centerX(), leftRect.top + leftRect.height() * 0.28f, min(leftW, leftRect.height()) * 0.28f, tf, true, t)
        p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.color = CORAL; p.textSize = if (isPortrait) 26f else 28f
        drawWrappedCentered(canvas, leftText, leftRect.centerX(), leftRect.centerY() + 18f, leftW - 36f, p, 3)
        if (subLeft.isNotBlank()) {
            p.color = TEXT_MUTED; p.textSize = 19f
            drawWrappedCentered(canvas, subLeft, leftRect.centerX(), leftRect.bottom - 52f, leftW - 36f, p, 2)
        }

        // Animated Coral Strike-Through Laser across Left Card!
        val strike = easeOutCubic(((pr - 0.42f) / 0.22f).coerceIn(0f, 1f))
        if (strike > 0.01f) {
            sp.color = CORAL; sp.strokeWidth = 7f
            canvas.drawLine(
                leftRect.left + 20f,
                leftRect.top + leftRect.height() * 0.72f,
                leftRect.left + 20f + (leftRect.width() - 40f) * strike,
                leftRect.top + leftRect.height() * 0.28f + (leftRect.height() * 0.44f) * (1f - strike),
                sp
            )
            // Angled stamp badge
            canvas.save()
            canvas.translate(leftRect.centerX(), leftRect.bottom - 48f)
            canvas.rotate(-9f)
            val stampR = RectF(-68f, -20f, 68f, 20f)
            p.color = CORAL
            canvas.drawRoundRect(stampR, 10f, 10f, p)
            p.color = Color.WHITE; p.textSize = 18f
            canvas.drawText("✕ বাদ দিন", 0f, 7f, p)
            canvas.restore()
        }

        // Right Card (Winning / Mint Check)
        drawGlassCard(canvas, rightRect, 26f, MINT, CYAN, glowAlpha = 80, sweepProgress = (pr - 0.25f) * 1.5f)
        ExactLogoResolver.drawResolvedIcon(canvas, if (resolvedIcon.isExplicitBrand) resolvedIcon else ExactLogoResolver.resolve(rightText), rightRect.centerX(), rightRect.top + rightRect.height() * 0.28f, min(leftW, rightRect.height()) * 0.28f, tf, true, t)
        p.color = MINT; p.textSize = if (isPortrait) 26f else 28f
        drawWrappedCentered(canvas, rightText, rightRect.centerX(), rightRect.centerY() + 18f, leftW - 36f, p, 3)
        if (subRight.isNotBlank()) {
            p.color = TEXT_WHITE; p.textSize = 19f
            drawWrappedCentered(canvas, subRight, rightRect.centerX(), rightRect.bottom - 62f, leftW - 36f, p, 2)
        }
        val checkPop = easeOutBack(((pr - 0.50f) / 0.20f).coerceIn(0f, 1f))
        if (checkPop > 0.01f) {
            canvas.save()
            canvas.translate(rightRect.centerX(), rightRect.bottom - 44f)
            canvas.scale(checkPop, checkPop)
            val pill = RectF(-72f, -20f, 72f, 20f)
            p.shader = LinearGradient(-72f, 0f, 72f, 0f, MINT, CYAN, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(pill, 20f, 20f, p)
            p.shader = null
            p.color = INK_DARK; p.textSize = 18f
            canvas.drawText("✓ সঠিক চয়েস", 0f, 7f, p)
            canvas.restore()
        }
    }

    // ---- SCENE 3: Animated Formula & Rolling Profit Counter Board ----
    private fun drawFormulaCalcBoard(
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
        val nums = Aurora2027MotionCatalog.extractDynamicNumbers(slide.text, 4)
        val aLabel = phrases.getOrNull(0) ?: "বিক্রি"
        val bLabel = phrases.getOrNull(1) ?: "লাভ %"
        val resultNum = nums.lastOrNull() ?: nums.firstOrNull() ?: "৳১,৫০০+"

        val rowH = stage.height() * 0.42f
        val topY = stage.top + 18f
        val gap = 18f
        val boxW = (stage.width() - gap * 2f) / 3f
        val ops = listOf("×", "=")

        for (i in 0 until 3) {
            val enter = easeOutBack(((pr - i * 0.14f) / 0.26f).coerceIn(0f, 1f))
            val bLeft = stage.left + i * (boxW + gap)
            val box = RectF(bLeft, topY + (1f - enter) * 32f, bLeft + boxW, topY + rowH + (1f - enter) * 32f)
            val isRes = i == 2
            drawGlassCard(canvas, box, 22f, if (isRes) MINT else CYAN, if (isRes) AMBER else VIOLET, glowAlpha = if (isRes) 85 else 50, sweepProgress = pr * 1.6f - i * 0.25f)

            val valueStr = when (i) {
                0 -> nums.getOrNull(0) ?: aLabel.take(10)
                1 -> nums.getOrNull(1) ?: bLabel.take(10)
                else -> nums.getOrNull(2) ?: resultNum
            }
            p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
            p.color = TEXT_MUTED; p.textSize = 18f
            val subLbl = phrases.getOrNull(i)?.take(16) ?: if (i == 2) "মোট ফলাফল" else "হিসাব ${i + 1}"
            canvas.drawText(subLbl, box.centerX(), box.top + 42f, p)

            p.color = if (isRes) MINT else TEXT_WHITE
            p.textSize = if (isPortrait) 32f else 36f
            canvas.drawText(valueStr.take(12), box.centerX(), box.centerY() + 18f, p)

            if (i < 2) {
                p.color = AMBER; p.textSize = 36f
                canvas.drawText(ops[i], box.right + gap * 0.5f, box.centerY() + 12f, p)
            }
        }

        // Bottom hero summary card
        val heroEnter = easeOutBack(((pr - 0.36f) / 0.28f).coerceIn(0f, 1f))
        val heroRect = RectF(stage.left + stage.width() * 0.08f, topY + rowH + 28f + (1f - heroEnter) * 36f, stage.right - stage.width() * 0.08f, stage.bottom - 14f)
        drawGlassCard(canvas, heroRect, 26f, AMBER, MINT, glowAlpha = 90, sweepProgress = (pr - 0.35f) * 1.8f)
        ExactLogoResolver.drawResolvedIcon(canvas, resolvedIcon, heroRect.left + 64f, heroRect.centerY(), 64f, tf, true, t)
        p.color = AMBER; p.textAlign = Paint.Align.LEFT; p.textSize = if (isPortrait) 28f else 32f
        canvas.drawText(resultNum, heroRect.left + 114f, heroRect.centerY() - 2f, p)
        p.color = TEXT_WHITE; p.textSize = if (isPortrait) 19f else 21f
        drawWrappedLeft(canvas, slide.text.replace(Regex("""\[.*?]"""), "").trim(), heroRect.left + 114f, heroRect.centerY() + 30f, heroRect.width() - 140f, p, 2)
    }

    // ---- SCENE 4: Hub & Spoke Energy Network Diagram ----
    private fun drawHubSpokeNetwork(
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
        val cx = stage.centerX()
        val cy = stage.centerY()
        val rx = stage.width() * (if (isPortrait) 0.34f else 0.36f)
        val ry = stage.height() * 0.34f
        val nodes = phrases.ifEmpty { listOf("পয়েন্ট ১", "পয়েন্ট ২", "পয়েন্ট ৩", "পয়েন্ট ৪") }.take(4)
        val nodeAngles = listOf(-145.0, -35.0, 145.0, 35.0)

        // Draw animated dashed energy beams from hub to satellites
        nodes.forEachIndexed { i, _ ->
            val ang = Math.toRadians(nodeAngles[i % nodeAngles.size])
            val nx = cx + (cos(ang) * rx).toFloat()
            val ny = cy + (sin(ang) * ry).toFloat()
            val grow = easeOutCubic(((pr - i * 0.10f) / 0.28f).coerceIn(0f, 1f))
            dashP.color = if (i % 2 == 0) CYAN else MINT
            dashP.strokeWidth = 3.2f
            dashP.pathEffect = DashPathEffect(floatArrayOf(12f, 9f), -t * 48f)
            canvas.drawLine(cx, cy, cx + (nx - cx) * grow, cy + (ny - cy) * grow, dashP)
        }

        // Floating satellite glass cards
        nodes.forEachIndexed { i, lbl ->
            val ang = Math.toRadians(nodeAngles[i % nodeAngles.size])
            val nx = cx + (cos(ang) * rx).toFloat()
            val ny = cy + (sin(ang) * ry).toFloat()
            val enter = easeOutBack(((pr - i * 0.12f) / 0.25f).coerceIn(0f, 1f))
            val cw = (stage.width() * 0.29f).coerceAtLeast(170f)
            val ch = 68f
            val nRect = RectF(nx - cw * 0.5f, ny - ch * 0.5f, nx + cw * 0.5f, ny + ch * 0.5f)
            canvas.save()
            canvas.scale(enter, enter, nx, ny)
            drawGlassCard(canvas, nRect, 18f, if (i % 2 == 0) CYAN else VIOLET, MINT, glowAlpha = 55, sweepProgress = -1f)
            val nIcon = ExactLogoResolver.resolve(lbl)
            ExactLogoResolver.drawResolvedIcon(canvas, nIcon, nRect.left + 32f, nRect.centerY(), 40f, tf, true, t)
            p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.LEFT
            p.color = TEXT_WHITE; p.textSize = 18f
            canvas.drawText(lbl.take(16), nRect.left + 60f, nRect.centerY() + 6f, p)
            canvas.restore()
        }

        // Pulsing center Hub Icon
        val pulse = 1f + sin(t * 3.8f) * 0.05f
        val hubSize = min(stage.width(), stage.height()) * 0.24f * pulse
        sp.shader = LinearGradient(cx - hubSize, cy - hubSize, cx + hubSize, cy + hubSize, CYAN, VIOLET, Shader.TileMode.CLAMP)
        sp.strokeWidth = 3f
        sp.alpha = 110
        canvas.drawCircle(cx, cy, hubSize * 0.72f + sin(t * 3f) * 6f, sp)
        sp.alpha = 255; sp.shader = null
        ExactLogoResolver.drawResolvedIcon(canvas, resolvedIcon, cx, cy, hubSize, tf, true, t)
    }

    // ---- SCENE 5: Floating Cards + Red Cross-Out Prohibition Slam ----
    private fun drawProhibitionSlam(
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
        val items = phrases.ifEmpty { listOf("ঝুঁকি ১", "ঝুঁকি ২", "ঝুঁকি ৩") }.take(3)
        val areaW = if (showCharacters && !isPortrait) stage.width() * 0.74f else stage.width()
        val gap = 20f
        val cw = (areaW - gap * (items.size - 1)) / items.size
        val ch = stage.height() * 0.56f
        val cy = stage.top + stage.height() * 0.44f

        if (showCharacters) {
            val spec = pickCharacterForSlide(slide)
            val chX = if (isPortrait) stage.right - stage.width() * 0.16f else stage.right - stage.width() * 0.11f
            val chH = if (isPortrait) stage.height() * 0.44f else stage.height() * 0.84f
            drawCharacterWithPedestal(canvas, spec, chX, stage.bottom - 4f, chH, slide, tf, pr, t)
        }

        items.forEachIndexed { i, lbl ->
            val left = stage.left + i * (cw + gap)
            val enter = easeOutBack(((pr - i * 0.12f) / 0.24f).coerceIn(0f, 1f))
            val cRect = RectF(left, cy - ch * 0.5f, left + cw, cy + ch * 0.5f)
            canvas.save()
            canvas.scale(enter, enter, cRect.centerX(), cRect.centerY())
            drawGlassCard(canvas, cRect, 24f, CORAL, VIOLET, glowAlpha = 60, sweepProgress = -1f)
            val ic = ExactLogoResolver.resolve(lbl, if (i == 0 && resolvedIcon.isExplicitBrand) resolvedIcon.key else "")
            ExactLogoResolver.drawResolvedIcon(canvas, ic, cRect.centerX(), cRect.top + ch * 0.34f, min(cw, ch) * 0.36f, tf, true, t)
            p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
            p.color = TEXT_WHITE; p.textSize = if (isPortrait) 19f else 21f
            drawWrappedCentered(canvas, lbl, cRect.centerX(), cRect.bottom - 52f, cw - 20f, p, 2)

            // Slam prohibition circle + diagonal slash
            val slam = easeOutBack(((pr - 0.34f - i * 0.14f) / 0.18f).coerceIn(0f, 1f))
            if (slam > 0.01f) {
                val rr = min(cw, ch) * 0.28f * slam
                sp.color = CORAL; sp.strokeWidth = 7f
                canvas.drawCircle(cRect.centerX(), cRect.top + ch * 0.34f, rr, sp)
                canvas.drawLine(
                    cRect.centerX() - rr * 0.68f, cRect.top + ch * 0.34f - rr * 0.68f,
                    cRect.centerX() + rr * 0.68f, cRect.top + ch * 0.34f + rr * 0.68f,
                    sp
                )
            }
            canvas.restore()
        }
    }

    // ---- SCENE 6: Alternating Spring Bento Checklist Cascade ----
    private fun drawChecklistCascade(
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
        val items = phrases.ifEmpty { listOf(slide.text.take(28)) }.take(4)
        val areaW = if (showCharacters && !isPortrait) stage.width() * 0.72f else stage.width()
        val gap = 14f
        val rowH = ((stage.height() - gap * (items.size - 1) - 16f) / items.size).coerceAtMost(96f)
        val startY = stage.top + (stage.height() - (rowH * items.size + gap * (items.size - 1))) * 0.5f

        if (showCharacters) {
            val spec = pickCharacterForSlide(slide)
            val chX = if (isPortrait) stage.right - stage.width() * 0.16f else stage.right - stage.width() * 0.11f
            val chH = if (isPortrait) stage.height() * 0.44f else stage.height() * 0.84f
            drawCharacterWithPedestal(canvas, spec, chX, stage.bottom - 4f, chH, slide, tf, pr, t)
        }

        items.forEachIndexed { i, item ->
            val fromRight = i % 2 == 1
            val enter = easeOutBack(((pr - i * 0.13f) / 0.25f).coerceIn(0f, 1f))
            val slideX = (1f - enter) * (if (fromRight) 90f else -90f)
            val rRect = RectF(stage.left + slideX, startY + i * (rowH + gap), stage.left + areaW + slideX, startY + i * (rowH + gap) + rowH)
            val a1 = if (i % 2 == 0) CYAN else MINT
            val a2 = if (i % 2 == 0) VIOLET else CYAN
            drawGlassCard(canvas, rRect, 20f, a1, a2, glowAlpha = 45, sweepProgress = pr * 1.5f - i * 0.2f)

            val ic = ExactLogoResolver.resolve(item, if (i == 0 && resolvedIcon.isExplicitBrand) resolvedIcon.key else "")
            ExactLogoResolver.drawResolvedIcon(canvas, ic, rRect.left + 44f, rRect.centerY(), rowH * 0.62f, tf, true, t)

            p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.LEFT
            p.color = TEXT_WHITE; p.textSize = if (isPortrait) 21f else 22f
            canvas.drawText(item.take(34), rRect.left + 86f, rRect.centerY() + 7f, p)

            // Animated checkmark badge on right
            val chkR = 16f * easeOutBack(((pr - 0.22f - i * 0.12f) / 0.2f).coerceIn(0f, 1f))
            if (chkR > 2f) {
                p.color = MINT
                canvas.drawCircle(rRect.right - 34f, rRect.centerY(), chkR, p)
                p.color = INK_DARK; p.textAlign = Paint.Align.CENTER; p.textSize = 18f
                canvas.drawText("✓", rRect.right - 34f, rRect.centerY() + 6f, p)
            }
        }
    }

    internal fun drawWrappedCentered(canvas: Canvas, text: String, cx: Float, startY: Float, maxW: Float, paint: Paint, maxLines: Int) {
        paint.textAlign = Paint.Align.CENTER
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        var cur = ""
        var y = startY
        var count = 0
        val lh = paint.textSize * 1.32f
        for (w in words) {
            val cand = if (cur.isEmpty()) w else "$cur $w"
            if (paint.measureText(cand) > maxW && cur.isNotEmpty()) {
                canvas.drawText(cur, cx, y, paint)
                y += lh; count++
                if (count >= maxLines) return
                cur = w
            } else cur = cand
        }
        if (cur.isNotEmpty() && count < maxLines) canvas.drawText(cur, cx, y, paint)
    }

    internal fun drawWrappedLeft(canvas: Canvas, text: String, left: Float, startY: Float, maxW: Float, paint: Paint, maxLines: Int) {
        paint.textAlign = Paint.Align.LEFT
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        var cur = ""
        var y = startY
        var count = 0
        val lh = paint.textSize * 1.32f
        for (w in words) {
            val cand = if (cur.isEmpty()) w else "$cur $w"
            if (paint.measureText(cand) > maxW && cur.isNotEmpty()) {
                canvas.drawText(cur, left, y, paint)
                y += lh; count++
                if (count >= maxLines) return
                cur = w
            } else cur = cand
        }
        if (cur.isNotEmpty() && count < maxLines) canvas.drawText(cur, left, y, paint)
    }

    private fun drawKineticAuroraSubtitle(
        canvas: Canvas,
        cx: Float,
        bottomY: Float,
        maxWidth: Float,
        text: String,
        highlights: List<String>,
        tf: Typeface,
        progress: Float,
        isPortrait: Boolean
    ) {
        val clean = text.replace(Regex("""\[.*?]"""), "").trim()
        if (clean.isEmpty()) return
        val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        val fontSize = if (isPortrait) 27f else 24f
        p.typeface = tf; p.isFakeBoldText = true; p.textSize = fontSize; p.textAlign = Paint.Align.LEFT

        val lines = mutableListOf<List<String>>()
        var cur = mutableListOf<String>()
        var curW = 0f
        val spaceW = p.measureText(" ")
        for (w in words) {
            val ww = p.measureText(w)
            val next = if (cur.isEmpty()) ww else curW + spaceW + ww
            if (next > maxWidth && cur.isNotEmpty()) {
                lines.add(cur); cur = mutableListOf(w); curW = ww
                if (lines.size >= 2) break
            } else {
                cur.add(w); curW = next
            }
        }
        if (cur.isNotEmpty() && lines.size < 2) lines.add(cur)

        val totalWords = lines.sumOf { it.size }.coerceAtLeast(1)
        val activeIdx = (progress * totalWords).toInt().coerceIn(0, totalWords - 1)
        var gIdx = 0
        val lh = fontSize * 1.48f
        val startY = bottomY - (lines.size - 1) * lh

        lines.forEachIndexed { li, lw ->
            val lineW = lw.sumOf { p.measureText(it).toDouble() }.toFloat() + spaceW * (lw.size - 1).coerceAtLeast(0)
            var x = cx - lineW * 0.5f
            val y = startY + li * lh
            lw.forEach { word ->
                val ww = p.measureText(word)
                val isHl = gIdx == activeIdx || highlights.any { h -> h.isNotBlank() && word.contains(h, true) }
                if (isHl) {
                    rect.set(x - 7f, y - fontSize * 0.90f - 4f, x + ww + 7f, y + fontSize * 0.25f + 4f)
                    p.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, CYAN, MINT, Shader.TileMode.CLAMP)
                    canvas.drawRoundRect(rect, 9f, 9f, p)
                    p.shader = null
                    p.color = INK_DARK
                } else {
                    p.color = TEXT_WHITE
                }
                canvas.drawText(word, x, y, p)
                x += ww + spaceW
                gIdx++
            }
        }
    }
}
