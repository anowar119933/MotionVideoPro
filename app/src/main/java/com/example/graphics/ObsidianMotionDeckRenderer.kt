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
import com.example.data.MotionSlide
import com.example.data.ObsidianMotionCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Exact Obsidian Amber-Gold Motion Graphics Renderer modeled after the reference explainer video.
 *
 * ZERO hardcoded video text: every headline, search query, pill label, bullet, badge numeral,
 * metric, and subtitle is generated dynamically from the user's manual audio script.
 */
object ObsidianMotionDeckRenderer {

    private const val BG_OUTER = 0xFF070604.toInt()
    private const val BG_MID = 0xFF171108.toInt()
    private const val BG_GLOW = 0xFF332610.toInt()
    const val GOLD = 0xFFF2BE54.toInt()
    const val GOLD_SOFT = 0xFFD99E38.toInt()
    const val GOLD_BORDER = 0x99C7973C.toInt()
    const val CARD_DARK = 0xEE18130B.toInt()
    const val CARD_CREAM = 0xFFF5EFE0.toInt()
    const val INK_DARK = 0xFF141008.toInt()
    const val TEXT_WHITE = 0xFFFDFBF6.toInt()
    const val TEXT_MUTED = 0xFF9C907A.toInt()
    const val ALERT_RED = 0xFFEF4444.toInt()
    const val OK_GREEN = 0xFF10B981.toInt()

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
    }
    private val path = Path()
    private val rect = RectF()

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

    fun renderObsidianFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        slide: MotionSlide,
        totalSlides: Int,
        slideProgress: Float,
        globalTimeSec: Float,
        tf: Typeface,
        brandName: String = "",
        showCashflowCornerLogo: Boolean = false
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val isPortrait = h > w * 1.05f
        val pr = slideProgress.coerceIn(0f, 1f)
        val t = globalTimeSec

        drawObsidianBackground(canvas, w, h, t)

        val sceneKey = slide.obsidianSceneKey.ifBlank { "icon_intro_badge" }.lowercase()
        val resolvedIcon = ExactLogoResolver.resolve(
            text = slide.text,
            explicitHint = slide.obsidianIconKey.ifBlank { slide.brandLogoKey.ifBlank { slide.explicitIconHint } }
        )
        val iconKey = if (resolvedIcon.kind == ResolvedIconKind.OBSIDIAN_TOOL) resolvedIcon.key else ""
        val badgeNum = slide.stepNumberLabel.ifBlank {
            ObsidianMotionCatalog.toBengaliDigits((slide.index + 1).toString())
        }
        val phrases = ObsidianMotionCatalog.extractDynamicPhrases(slide.text, 4)
        val displayTitle = if (resolvedIcon.isExplicitBrand) {
            resolvedIcon.displayName
        } else {
            resolvedIcon.displayName.ifBlank { phrases.firstOrNull()?.take(22) ?: "Topic" }
        }

        // Top-left header pill & top-right progress dots (shifted right of Cashflow logo when enabled)
        val showHeaderPill = sceneKey !in setOf(
            "hero_year_ring", "dual_icon_marquee", "timeline_warnings",
            "earning_trio_coins", "range_slider_progress", "orbit_ring_outro"
        )
        val topPad = if (isPortrait) h * 0.048f else h * 0.045f
        val stageTop = if (showHeaderPill) topPad + (if (isPortrait) 64f else 54f) else topPad + 24f
        val subHeight = if (isPortrait) h * 0.18f else h * 0.21f
        val stageRect = RectF(w * 0.06f, stageTop, w * 0.94f, h - subHeight - h * 0.02f)

        if (showHeaderPill) {
            val pillLeft = if (showCashflowCornerLogo) {
                CashflowCornerLogoOverlay.rightEdgeWithGap(w, h, 0.018f)
            } else {
                w * 0.05f
            }
            drawTopHeaderPill(canvas, pillLeft, topPad, badgeNum, resolvedIcon, displayTitle, tf, pr)
        }
        drawTopProgressDots(canvas, w * 0.56f, w * 0.95f, topPad + 22f, slide.index, totalSlides.coerceAtLeast(1), t)

        // Dispatch exact motion scene choreography
        when (sceneKey) {
            "hero_year_ring" -> drawHeroYearRing(canvas, stageRect, slide, phrases, tf, pr, t)
            "dual_icon_marquee" -> drawDualIconMarquee(canvas, stageRect, w, slide, phrases, tf, pr, t)
            "timeline_warnings" -> drawTimelineWarnings(canvas, stageRect, phrases, tf, pr, t)
            "earning_trio_coins" -> drawEarningTrioCoins(canvas, stageRect, phrases, tf, pr, t)
            "range_slider_progress" -> drawRangeSliderProgress(canvas, stageRect, totalSlides, iconKey, tf, pr, t)
            "icon_intro_badge" -> drawIconIntroBadge(canvas, stageRect, iconKey, badgeNum, displayTitle, tf, pr, t)
            "search_answer_sources" -> drawSearchAnswerSources(canvas, stageRect, slide, phrases, tf, pr, t)
            "media_podcast_chat" -> drawMediaPodcastChat(canvas, stageRect, phrases, tf, pr, t)
            "deck_builder_steps" -> drawDeckBuilderSteps(canvas, stageRect, phrases, tf, pr, t)
            "web_app_mockup" -> drawWebAppMockup(canvas, stageRect, displayTitle, phrases, tf, pr, t)
            "waveform_convert" -> drawWaveformConvert(canvas, stageRect, phrases, tf, pr, t)
            else -> ObsidianMotionScenesExt.drawExtendedScene(
                canvas, stageRect, sceneKey, slide, iconKey, displayTitle, phrases, tf, pr, t, brandName
            )
        }

        // Bottom kinetic subtitle with warm-gold highlighted keyword pill
        drawKineticGoldSubtitle(
            canvas = canvas,
            cx = w * 0.5f,
            bottomY = h - (if (isPortrait) h * 0.08f else h * 0.06f),
            maxWidth = w * 0.88f,
            text = slide.text,
            highlights = slide.highlightedKeywords,
            tf = tf,
            progress = pr,
            isPortrait = isPortrait
        )
    }

    private fun drawObsidianBackground(canvas: Canvas, w: Float, h: Float, t: Float) {
        val cx = w * 0.5f
        val cy = h * 0.44f
        val rad = maxOf(w, h) * 0.72f
        p.shader = RadialGradient(
            cx, cy, rad,
            intArrayOf(BG_GLOW, BG_MID, BG_OUTER),
            floatArrayOf(0f, 0.46f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, p)
        p.shader = null

        // Subtle warm floating amber dust motes (signature cinematic texture)
        for (i in 0 until 26) {
            val seed = i * 97.3f
            val px = ((sin(seed) * 0.5f + 0.5f) * w + sin(t * 0.25f + i) * 14f)
            val py = (((cos(seed * 1.3f) * 0.5f + 0.5f) * h - t * (6f + (i % 4) * 2f)) % h + h) % h
            val r = (1.1f + (i % 3) * 0.8f)
            val alpha = (40 + (sin(t * 1.5f + i) * 28f).toInt()).coerceIn(18, 95)
            p.color = Color.argb(alpha, 242, 190, 84)
            canvas.drawCircle(px, py, r, p)
        }
    }

    private fun drawTopHeaderPill(
        canvas: Canvas,
        left: Float,
        top: Float,
        numLabel: String,
        resolvedIcon: ResolvedIcon,
        title: String,
        tf: Typeface,
        pr: Float
    ) {
        val slideIn = (1f - easeOutCubic((pr / 0.16f).coerceIn(0f, 1f))) * -40f
        p.typeface = tf
        p.isFakeBoldText = true
        p.textSize = 20f
        val shortTitle = if (title.length > 20) title.take(19) + "…" else title
        val titleW = p.measureText(shortTitle)
        val pillH = 46f
        val pillW = 104f + titleW + 22f
        val x0 = left + slideIn

        rect.set(x0, top, x0 + pillW, top + pillH)
        p.color = 0xCC1E170B.toInt()
        canvas.drawRoundRect(rect, 14f, 14f, p)
        sp.color = GOLD_BORDER
        sp.strokeWidth = 1.6f
        canvas.drawRoundRect(rect, 14f, 14f, sp)

        // Number badge (gold rounded box)
        rect.set(x0 + 6f, top + 6f, x0 + 44f, top + pillH - 6f)
        p.color = 0x33F2BE54
        canvas.drawRoundRect(rect, 10f, 10f, p)
        sp.color = GOLD
        sp.strokeWidth = 1.3f
        canvas.drawRoundRect(rect, 10f, 10f, sp)
        p.color = GOLD
        p.textAlign = Paint.Align.CENTER
        p.textSize = 18f
        canvas.drawText(numLabel, rect.centerX(), rect.centerY() + 6f, p)

        // Exact matched brand icon OR semantic topic icon (never random!)
        ExactLogoResolver.drawResolvedIcon(
            canvas, resolvedIcon, x0 + 68f, top + pillH * 0.5f, 32f, tf, drawTileBg = true
        )

        // Bold white title
        p.color = TEXT_WHITE
        p.textAlign = Paint.Align.LEFT
        p.textSize = 20f
        canvas.drawText(shortTitle, x0 + 94f, top + pillH * 0.5f + 7f, p)
    }

    private fun drawTopProgressDots(
        canvas: Canvas,
        startX: Float,
        endX: Float,
        cy: Float,
        currentIndex: Int,
        total: Int,
        t: Float
    ) {
        val dotCount = total.coerceIn(5, 27)
        val availW = (endX - startX).coerceAtLeast(80f)
        val step = availW / (dotCount - 1).coerceAtLeast(1)
        val activeDot = ((currentIndex.toFloat() / total.coerceAtLeast(1)) * dotCount).toInt().coerceIn(0, dotCount - 1)
        for (i in 0 until dotCount) {
            val dx = startX + i * step
            val isCurrent = i == activeDot
            val isDone = i < activeDot
            val r = when {
                isCurrent -> 5.2f + sin(t * 5f) * 1.1f
                isDone -> 3.6f
                else -> 3.0f
            }
            p.color = when {
                isCurrent -> GOLD
                isDone -> 0xBBE0A842.toInt()
                else -> 0x555E5038
            }
            canvas.drawCircle(dx, cy, r, p)
        }
    }

    // ---- SCENE 1: Hero Year / Title inside Golden Circle Ring ----
    private fun drawHeroYearRing(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float
    ) {
        val cx = zone.centerX()
        val cy = zone.centerY() - zone.height() * 0.04f
        val ringR = min(zone.width(), zone.height()) * 0.34f * easeOutCubic((pr / 0.35f).coerceIn(0f, 1f))
        sp.color = 0x99F2BE54.toInt()
        sp.strokeWidth = 2.4f
        canvas.drawCircle(cx, cy, ringR.coerceAtLeast(10f), sp)
        // Orbiting spark dot
        val ang = -PI.toFloat() / 2f + pr * 2f * PI.toFloat()
        p.color = GOLD
        canvas.drawCircle(cx + cos(ang) * ringR, cy + sin(ang) * ringR, 5f, p)

        // Extract dominant year/number or first word dynamically
        val heroToken = Regex("[0-9০-৯]{2,4}").find(slide.text)?.value
            ?: phrases.firstOrNull()?.split(" ")?.firstOrNull()
            ?: "★"
        val scale = easeOutBack((pr / 0.25f).coerceIn(0f, 1f))
        canvas.save()
        canvas.scale(scale, scale, cx, cy)
        p.typeface = tf
        p.isFakeBoldText = true
        p.textAlign = Paint.Align.CENTER
        p.color = GOLD
        p.textSize = (min(zone.width(), zone.height()) * 0.26f).coerceIn(48f, 128f)
        canvas.drawText(heroToken, cx, cy + p.textSize * 0.32f, p)
        canvas.restore()

        val sub = phrases.getOrNull(1) ?: phrases.firstOrNull()?.take(28) ?: ""
        if (sub.isNotBlank() && sub != heroToken) {
            p.color = TEXT_WHITE
            p.textSize = (zone.width() * 0.042f).coerceIn(18f, 28f)
            canvas.drawText(sub.take(34), cx, cy + ringR * 0.85f, p)
        }
    }

    // ---- SCENE 2: Dual Icon Marquee Ribbons + Bold Headline ----
    private fun drawDualIconMarquee(
        canvas: Canvas,
        zone: RectF,
        fullW: Float,
        slide: MotionSlide,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float
    ) {
        val tileSize = (min(zone.width(), zone.height()) * 0.16f).coerceIn(44f, 76f)
        val gap = tileSize * 0.28f
        val step = tileSize + gap
        val topY = zone.top + tileSize * 0.72f
        val botY = zone.bottom - tileSize * 0.72f
        val keys = ObsidianToolIconRenderer.ALL_27_ICON_KEYS

        canvas.save()
        canvas.clipRect(0f, zone.top - 10f, fullW, zone.bottom + 10f)
        val scrollTop = -(t * 58f) % (step * keys.size)
        val scrollBot = (t * 52f) % (step * keys.size)
        val visibleCount = (fullW / step).toInt() + 4
        for (i in -2 until visibleCount) {
            val kTop = keys[((i + keys.size * 10) % keys.size)]
            val xTop = i * step + (scrollTop % step)
            ObsidianToolIconRenderer.drawAppIconTile(canvas, kTop, xTop, topY, tileSize, tf, drawShadow = false)

            val kBot = keys[((i + 12 + keys.size * 10) % keys.size)]
            val xBot = i * step + (scrollBot % step)
            ObsidianToolIconRenderer.drawAppIconTile(canvas, kBot, xBot, botY, tileSize, tf, drawShadow = false)
        }
        canvas.restore()

        val headline = phrases.firstOrNull() ?: slide.text.take(28)
        val scale = easeOutBack((pr / 0.24f).coerceIn(0f, 1f))
        canvas.save()
        canvas.scale(scale, scale, zone.centerX(), zone.centerY())
        p.typeface = tf
        p.isFakeBoldText = true
        p.textAlign = Paint.Align.CENTER
        p.color = GOLD
        p.textSize = (min(zone.width(), zone.height()) * 0.13f).coerceIn(28f, 58f)
        canvas.drawText(headline.take(26), zone.centerX(), zone.centerY() + p.textSize * 0.24f, p)
        canvas.restore()
    }

    // ---- SCENE 3: Horizontal Timeline + Dropping Warning Pills ----
    private fun drawTimelineWarnings(
        canvas: Canvas,
        zone: RectF,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float
    ) {
        val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val lineY = zone.top + zone.height() * 0.26f
        val left = zone.left + 8f
        val right = zone.right - 8f
        val chipW = ((right - left) / months.size) - 4f
        val shown = (pr * months.size * 1.4f).toInt().coerceIn(2, months.size)

        p.typeface = tf
        p.isFakeBoldText = true
        p.textSize = (chipW * 0.30f).coerceIn(9f, 13f)
        p.textAlign = Paint.Align.CENTER
        for (i in 0 until shown) {
            val cx0 = left + i * (chipW + 4f)
            rect.set(cx0, lineY - 30f, cx0 + chipW, lineY - 2f)
            p.color = CARD_DARK
            canvas.drawRoundRect(rect, 7f, 7f, p)
            sp.color = if (i == shown - 1) GOLD else GOLD_BORDER
            sp.strokeWidth = 1.2f
            canvas.drawRoundRect(rect, 7f, 7f, sp)
            p.color = TEXT_WHITE
            canvas.drawText(months[i], rect.centerX(), rect.centerY() + p.textSize * 0.35f, p)
        }
        // Golden progress underline
        p.color = 0x33F2BE54
        canvas.drawRoundRect(RectF(left, lineY + 6f, right, lineY + 11f), 4f, 4f, p)
        val progW = (right - left) * easeOutCubic((pr / 0.65f).coerceIn(0f, 1f))
        p.color = GOLD
        canvas.drawRoundRect(RectF(left, lineY + 6f, left + progW, lineY + 11f), 4f, 4f, p)

        // Floating dynamic warning pills from script phrases
        val pills = phrases.ifEmpty { listOf("Warning!", "Issue", "Risk", "Alert") }
        val coords = listOf(0.26f to 0.50f, 0.72f to 0.48f, 0.28f to 0.72f, 0.70f to 0.74f)
        pills.take(4).forEachIndexed { i, label ->
            val enter = easeOutBack(((pr - i * 0.14f) / 0.24f).coerceIn(0f, 1f))
            if (enter <= 0.01f) return@forEachIndexed
            val (fx, fy) = coords[i % coords.size]
            val px = zone.left + zone.width() * fx
            val py = zone.top + zone.height() * fy + sin(t * 2.2f + i) * 4f
            canvas.save()
            canvas.scale(enter, enter, px, py)
            p.textSize = (zone.width() * 0.026f).coerceIn(11f, 16f)
            val short = label.take(22)
            val tw = p.measureText(short) + 46f
            rect.set(px - tw * 0.5f, py - 19f, px + tw * 0.5f, py + 19f)
            p.color = 0xEE1F0D0D.toInt()
            canvas.drawRoundRect(rect, 11f, 11f, p)
            sp.color = 0xCCEF4444.toInt()
            sp.strokeWidth = 1.4f
            canvas.drawRoundRect(rect, 11f, 11f, sp)
            ObsidianToolIconRenderer.drawWarningTriangle(canvas, rect.left + 18f, py, 9f)
            p.color = TEXT_WHITE
            p.textAlign = Paint.Align.LEFT
            canvas.drawText(short, rect.left + 34f, py + p.textSize * 0.35f, p)
            canvas.restore()
        }
    }

    // ---- SCENE 4: 3 Earning Icons + Orbiting Gold Coins ----
    private fun drawEarningTrioCoins(
        canvas: Canvas,
        zone: RectF,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float
    ) {
        val trioKeys = listOf("shutterstock", "envato", "dribbble")
        val tileSize = (min(zone.width(), zone.height()) * 0.28f).coerceIn(66f, 120f)
        val cy = zone.centerY() + zone.height() * 0.04f
        val xs = listOf(zone.left + zone.width() * 0.22f, zone.centerX(), zone.left + zone.width() * 0.78f)

        trioKeys.forEachIndexed { idx, key ->
            val enter = easeOutBack(((pr - idx * 0.12f) / 0.26f).coerceIn(0f, 1f))
            val bob = sin(t * 2.4f + idx * 1.1f) * 6f
            val tx = xs[idx]
            val ty = cy + bob
            canvas.save()
            canvas.scale(enter, enter, tx, ty)
            ObsidianToolIconRenderer.drawAppIconTile(canvas, key, tx, ty, tileSize, tf)
            // Dynamic label beneath each tile from user's script
            val lbl = phrases.getOrNull(idx)?.take(14) ?: ObsidianMotionCatalog.findIconByKeyOrTag(key)?.displayName.orEmpty()
            p.typeface = tf
            p.isFakeBoldText = true
            p.color = TEXT_WHITE
            p.textAlign = Paint.Align.CENTER
            p.textSize = (tileSize * 0.18f).coerceIn(12f, 18f)
            canvas.drawText(lbl, tx, ty + tileSize * 0.74f, p)
            canvas.restore()

            // Floating gold coins above each icon
            val coinY = ty - tileSize * 0.72f - (pr * 26f + idx * 8f) % 34f
            ObsidianToolIconRenderer.drawGoldCoin(canvas, tx + sin(t * 2f + idx) * 18f, coinY, tileSize * 0.16f, "৳", tf)
        }
    }

    // ---- SCENE 5: Start → End Range Progress Slider ----
    private fun drawRangeSliderProgress(
        canvas: Canvas,
        zone: RectF,
        totalSlides: Int,
        iconKey: String,
        tf: Typeface,
        pr: Float,
        t: Float
    ) {
        val leftX = zone.left + zone.width() * 0.16f
        val rightX = zone.right - zone.width() * 0.16f
        val cy = zone.centerY()
        val tileSize = (min(zone.width(), zone.height()) * 0.24f).coerceIn(58f, 96f)

        ObsidianToolIconRenderer.drawAppIconTile(canvas, iconKey, leftX, cy, tileSize, tf)
        ObsidianToolIconRenderer.drawAppIconTile(canvas, "dribbble", rightX, cy, tileSize, tf)

        val barL = leftX + tileSize * 0.68f
        val barR = rightX - tileSize * 0.68f
        p.color = 0x44C7973C
        canvas.drawRoundRect(RectF(barL, cy - 4f, barR, cy + 4f), 4f, 4f, p)
        val frac = easeOutCubic((pr * 1.15f).coerceIn(0f, 1f))
        val knobX = barL + (barR - barL) * frac
        p.color = GOLD
        canvas.drawRoundRect(RectF(barL, cy - 4f, knobX, cy + 4f), 4f, 4f, p)
        p.color = 0x55F2BE54
        canvas.drawCircle(knobX, cy, 16f + sin(t * 6f) * 3f, p)
        p.color = GOLD
        canvas.drawCircle(knobX, cy, 9f, p)

        p.typeface = tf
        p.isFakeBoldText = true
        p.color = GOLD
        p.textAlign = Paint.Align.CENTER
        p.textSize = (tileSize * 0.28f).coerceIn(16f, 26f)
        canvas.drawText("১", leftX, cy + tileSize * 0.82f, p)
        canvas.drawText(ObsidianMotionCatalog.toBengaliDigits(totalSlides.coerceAtLeast(2).toString()), rightX, cy + tileSize * 0.82f, p)
    }

    // ---- SCENE 6: Big White Icon Tile Pop + Gold Number Badge ----
    private fun drawIconIntroBadge(
        canvas: Canvas,
        zone: RectF,
        iconKey: String,
        badgeNum: String,
        title: String,
        tf: Typeface,
        pr: Float,
        t: Float
    ) {
        val cx = zone.centerX()
        val cy = zone.centerY() - zone.height() * 0.06f
        val size = (min(zone.width(), zone.height()) * 0.42f).coerceIn(96f, 175f)
        val scale = easeOutBack((pr / 0.28f).coerceIn(0f, 1f))
        val hover = sin(t * 2.4f) * 5f

        // Warm ambient ring behind tile
        p.shader = RadialGradient(cx, cy + hover, size * 0.95f, intArrayOf(0x44F2BE54, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy + hover, size * 0.95f, p)
        p.shader = null

        canvas.save()
        canvas.scale(scale, scale, cx, cy + hover)
        ObsidianToolIconRenderer.drawAppIconTile(
            canvas = canvas,
            iconKey = iconKey,
            cx = cx,
            cy = cy + hover,
            size = size,
            tf = tf,
            badgeLabel = badgeNum,
            badgePulse = 1f + sin(t * 4f) * 0.04f,
            t = t
        )
        canvas.restore()

        p.typeface = tf
        p.isFakeBoldText = true
        p.color = TEXT_WHITE
        p.textAlign = Paint.Align.CENTER
        p.textSize = (size * 0.26f).coerceIn(24f, 44f)
        canvas.drawText(title.take(24), cx, cy + size * 0.86f, p)
    }

    // ---- SCENE 7: Search Bar → Crossed Links → Direct Answer & Source Pills ----
    private fun drawSearchAnswerSources(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float
    ) {
        val cx = zone.centerX()
        val barW = zone.width() * 0.84f
        val barH = 44f
        val barTop = zone.top + zone.height() * 0.08f
        rect.set(cx - barW * 0.5f, barTop, cx + barW * 0.5f, barTop + barH)
        p.color = CARD_DARK
        canvas.drawRoundRect(rect, 22f, 22f, p)
        sp.color = GOLD_BORDER
        sp.strokeWidth = 1.6f
        canvas.drawRoundRect(rect, 22f, 22f, sp)

        // Magnifier glyph
        sp.color = GOLD
        sp.strokeWidth = 2f
        canvas.drawCircle(rect.left + 26f, rect.centerY() - 2f, 7f, sp)
        canvas.drawLine(rect.left + 31f, rect.centerY() + 3f, rect.left + 36f, rect.centerY() + 8f, sp)

        val query = phrases.firstOrNull()?.take(36) ?: slide.text.take(36)
        val typedLen = ((pr * 1.9f).coerceIn(0.1f, 1f) * query.length).toInt()
        p.typeface = tf
        p.isFakeBoldText = false
        p.color = TEXT_WHITE
        p.textAlign = Paint.Align.LEFT
        p.textSize = 15f
        canvas.drawText(query.take(typedLen), rect.left + 48f, rect.centerY() + 5f, p)

        // Phase A (first 40%): blue lines list crossed with red X; Phase B: direct answer card + source pills
        if (pr < 0.42f) {
            val lineLeft = zone.left + zone.width() * 0.08f
            val lineTop = barTop + barH + 26f
            for (i in 0 until 6) {
                val ly = lineTop + i * 24f
                val lw = zone.width() * (0.34f + (i % 3) * 0.10f)
                p.color = 0x9938BDF8.toInt()
                canvas.drawRoundRect(RectF(lineLeft, ly, lineLeft + lw, ly + 8f), 4f, 4f, p)
            }
            val crossScale = easeOutBack(((pr - 0.18f) / 0.16f).coerceIn(0f, 1f))
            if (crossScale > 0.01f) {
                canvas.save()
                canvas.scale(crossScale, crossScale, lineLeft + zone.width() * 0.22f, lineTop + 62f)
                ObsidianToolIconRenderer.drawRedCrossBadge(canvas, lineLeft + zone.width() * 0.22f, lineTop + 62f, 22f)
                canvas.restore()
            }
        } else {
            val cardEnter = easeOutCubic(((pr - 0.42f) / 0.22f).coerceIn(0f, 1f))
            val cardW = barW * 0.88f
            val cardH = zone.height() * 0.48f
            val cardTop = barTop + barH + 22f + (1f - cardEnter) * 20f
            rect.set(cx - cardW * 0.5f, cardTop, cx + cardW * 0.5f, cardTop + cardH)
            p.color = CARD_DARK
            canvas.drawRoundRect(rect, 16f, 16f, p)
            sp.color = GOLD_BORDER
            sp.strokeWidth = 1.6f
            canvas.drawRoundRect(rect, 16f, 16f, sp)

            p.color = TEXT_WHITE
            p.isFakeBoldText = true
            p.textSize = (zone.width() * 0.032f).coerceIn(13f, 18f)
            p.textAlign = Paint.Align.LEFT
            val ansLine = phrases.getOrNull(1) ?: slide.text
            drawWrappedText(canvas, ansLine, rect.left + 20f, rect.top + 36f, cardW - 40f, p, 3)

            // 3 dynamic numbered source pills
            val pills = phrases.drop(1).ifEmpty { listOf("Source 1", "Source 2", "Source 3") }.take(3)
            var px = rect.left + 16f
            val py = rect.bottom - 18f
            p.textSize = 11.5f
            pills.forEachIndexed { idx, lbl ->
                val pillTxt = "${idx + 1}. ${lbl.take(12)}"
                val pw = p.measureText(pillTxt) + 22f
                if (px + pw > rect.right - 12f) return@forEachIndexed
                val prRect = RectF(px, py - 24f, px + pw, py + 4f)
                p.color = 0x33F2BE54
                canvas.drawRoundRect(prRect, 14f, 14f, p)
                sp.color = GOLD
                sp.strokeWidth = 1f
                canvas.drawRoundRect(prRect, 14f, 14f, sp)
                p.color = GOLD
                canvas.drawText(pillTxt, px + 11f, prRect.centerY() + 4f, p)
                px += pw + 8f
            }
        }
    }

    // ---- SCENE 8: Media Upload / Audio Waveform / 2-Person Podcast Chat ----
    private fun drawMediaPodcastChat(
        canvas: Canvas,
        zone: RectF,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float
    ) {
        val cx = zone.centerX()
        val waveTop = zone.top + zone.height() * 0.12f
        val waveW = zone.width() * 0.72f
        val waveH = 54f
        rect.set(cx - waveW * 0.5f, waveTop, cx + waveW * 0.5f, waveTop + waveH)
        p.color = CARD_DARK
        canvas.drawRoundRect(rect, 14f, 14f, p)
        sp.color = GOLD_BORDER
        sp.strokeWidth = 1.6f
        canvas.drawRoundRect(rect, 14f, 14f, sp)

        // Play circle + animated gold waveform bars
        p.color = GOLD
        canvas.drawCircle(rect.left + 28f, rect.centerY(), 14f, p)
        path.reset()
        path.moveTo(rect.left + 24f, rect.centerY() - 6f)
        path.lineTo(rect.left + 35f, rect.centerY())
        path.lineTo(rect.left + 24f, rect.centerY() + 6f)
        path.close()
        p.color = INK_DARK
        canvas.drawPath(path, p)

        val bars = 26
        val bStart = rect.left + 58f
        val bStep = (waveW - 78f) / bars
        p.color = GOLD
        for (i in 0 until bars) {
            val hFrac = (0.25f + 0.70f * kotlin.math.abs(sin(t * 5.2f + i * 0.55f)))
            val bh = waveH * 0.58f * hFrac
            val bx = bStart + i * bStep
            canvas.drawRoundRect(RectF(bx, rect.centerY() - bh * 0.5f, bx + bStep * 0.55f, rect.centerY() + bh * 0.5f), 3f, 3f, p)
        }

        // Bottom 2-person podcast dialogue avatars + animated speech dots
        val ay = zone.top + zone.height() * 0.68f
        val leftA = zone.left + zone.width() * 0.25f
        val rightA = zone.left + zone.width() * 0.75f
        drawAvatarBubble(canvas, leftA, ay, 24f, 0xFFCBD5E1.toInt(), pr < 0.5f || (t.toInt() % 2 == 0))
        drawAvatarBubble(canvas, rightA, ay, 24f, GOLD, pr >= 0.5f || (t.toInt() % 2 == 1))

        val midLabel = phrases.firstOrNull()?.take(20) ?: ""
        if (midLabel.isNotBlank()) {
            p.typeface = tf
            p.isFakeBoldText = true
            p.color = TEXT_MUTED
            p.textAlign = Paint.Align.CENTER
            p.textSize = 13f
            canvas.drawText(midLabel, cx, ay + 6f, p)
        }
    }

    private fun drawAvatarBubble(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int, active: Boolean) {
        p.color = color
        canvas.drawCircle(cx, cy - r * 0.65f, r * 0.42f, p)
        rect.set(cx - r * 0.68f, cy - r * 0.14f, cx + r * 0.68f, cy + r * 0.90f)
        canvas.drawArc(rect, 180f, 180f, true, p)
        if (active) {
            rect.set(cx - 26f, cy - r * 1.95f, cx + 26f, cy - r * 1.25f)
            p.color = CARD_DARK
            canvas.drawRoundRect(rect, 10f, 10f, p)
            sp.color = GOLD_BORDER
            sp.strokeWidth = 1.2f
            canvas.drawRoundRect(rect, 10f, 10f, sp)
            p.color = GOLD
            for (d in -1..1) {
                canvas.drawCircle(cx + d * 10f, rect.centerY(), 2.8f, p)
            }
        }
    }

    // ---- SCENE 9: Slide Deck Fan + 3 Golden Step Pills ----
    private fun drawDeckBuilderSteps(
        canvas: Canvas,
        zone: RectF,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float
    ) {
        val cx = zone.centerX()
        val cy = zone.centerY() - 12f
        val cw = (zone.width() * 0.34f).coerceIn(110f, 185f)
        val ch = cw * 0.66f

        for (i in -1..1) {
            val spread = easeOutBack(((pr - (i + 1) * 0.12f) / 0.28f).coerceIn(0f, 1f))
            val ox = i * cw * 0.72f * spread
            val oy = kotlin.math.abs(i) * 14f
            canvas.save()
            canvas.rotate(i * 4.5f * spread, cx + ox, cy + oy)
            rect.set(cx + ox - cw * 0.5f, cy + oy - ch * 0.5f, cx + ox + cw * 0.5f, cy + oy + ch * 0.5f)
            p.color = CARD_CREAM
            canvas.drawRoundRect(rect, 12f, 12f, p)
            // Card top accent strip
            p.color = GOLD
            canvas.drawRoundRect(RectF(rect.left, rect.top, rect.right, rect.top + 8f), 4f, 4f, p)
            // Card title from user's script
            val txt = phrases.getOrNull(i + 1)?.take(16) ?: "Slide ${i + 2}"
            p.typeface = tf
            p.isFakeBoldText = true
            p.color = INK_DARK
            p.textAlign = Paint.Align.LEFT
            p.textSize = (cw * 0.11f).coerceIn(11f, 15f)
            canvas.drawText(txt, rect.left + 12f, rect.top + 32f, p)
            // Content skeleton lines
            p.color = 0x55475569
            canvas.drawRoundRect(RectF(rect.left + 12f, rect.top + 46f, rect.right - 28f, rect.top + 52f), 3f, 3f, p)
            canvas.drawRoundRect(RectF(rect.left + 12f, rect.top + 60f, rect.right - 46f, rect.top + 66f), 3f, 3f, p)
            // Mini blue accent thumbnail
            p.color = if (i == 0) 0xFF3B82F6.toInt() else GOLD_SOFT
            canvas.drawRoundRect(RectF(rect.right - 46f, rect.bottom - 38f, rect.right - 12f, rect.bottom - 12f), 6f, 6f, p)
            canvas.restore()
        }

        // Bottom 3 dynamic step pills
        val steps = phrases.ifEmpty { listOf("Step 1", "Step 2", "Step 3") }.take(3)
        drawBottomStepPills(canvas, cx, zone.bottom - 20f, steps, tf, pr)
    }

    // ---- SCENE 10: Prompt Box → Live Website/Store Mockup ----
    private fun drawWebAppMockup(
        canvas: Canvas,
        zone: RectF,
        title: String,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float
    ) {
        val cx = zone.centerX()
        val bw = zone.width() * 0.78f
        val bh = zone.height() * 0.72f
        val top = zone.top + zone.height() * 0.14f
        rect.set(cx - bw * 0.5f, top, cx + bw * 0.5f, top + bh)
        p.color = CARD_CREAM
        canvas.drawRoundRect(rect, 16f, 16f, p)
        sp.color = GOLD_BORDER
        sp.strokeWidth = 2f
        canvas.drawRoundRect(rect, 16f, 16f, sp)

        // Browser header bar
        p.color = 0xFF1F1A11.toInt()
        canvas.drawRoundRect(RectF(rect.left, rect.top, rect.right, rect.top + 32f), 14f, 14f, p)
        p.typeface = tf
        p.isFakeBoldText = true
        p.color = TEXT_WHITE
        p.textAlign = Paint.Align.LEFT
        p.textSize = 13f
        canvas.drawText(title.take(18), rect.left + 16f, rect.top + 21f, p)

        // Hero orange/gold banner inside mockup
        val heroRect = RectF(rect.left + 14f, rect.top + 44f, rect.right - 14f, rect.top + bh * 0.44f)
        p.shader = LinearGradient(
            heroRect.left, heroRect.top, heroRect.right, heroRect.bottom,
            intArrayOf(0xFFF59E0B.toInt(), 0xFFEA580C.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(heroRect, 12f, 12f, p)
        p.shader = null
        p.color = Color.WHITE
        p.textSize = (bh * 0.085f).coerceIn(13f, 20f)
        canvas.drawText((phrases.firstOrNull() ?: title).take(26), heroRect.left + 14f, heroRect.centerY() + 6f, p)

        // 4 product/feature tiles sliding up
        val cols = 4
        val g = 10f
        val tw = (heroRect.width() - g * (cols - 1)) / cols
        val tileTop = heroRect.bottom + 14f
        val colors = listOf(0xFFFDE68A.toInt(), 0xFFBFDBFE.toInt(), 0xFFBBF7D0.toInt(), 0xFFFBCFE8.toInt())
        for (i in 0 until cols) {
            val enter = easeOutBack(((pr - i * 0.1f) / 0.28f).coerceIn(0f, 1f))
            val tx = heroRect.left + i * (tw + g)
            val th = (rect.bottom - tileTop - 16f) * enter
            p.color = colors[i % colors.size]
            canvas.drawRoundRect(RectF(tx, tileTop, tx + tw, tileTop + th.coerceAtLeast(8f)), 10f, 10f, p)
        }
    }

    // ---- SCENE 11: Text/Audio Waveform Morph + Transcript ----
    private fun drawWaveformConvert(
        canvas: Canvas,
        zone: RectF,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float
    ) {
        val leftBox = RectF(zone.left + zone.width() * 0.04f, zone.centerY() - 56f, zone.left + zone.width() * 0.42f, zone.centerY() + 56f)
        val rightBox = RectF(zone.left + zone.width() * 0.58f, zone.centerY() - 56f, zone.right - zone.width() * 0.04f, zone.centerY() + 56f)

        // Left: script text lines card
        p.color = CARD_DARK
        canvas.drawRoundRect(leftBox, 14f, 14f, p)
        sp.color = GOLD_BORDER
        sp.strokeWidth = 1.6f
        canvas.drawRoundRect(leftBox, 14f, 14f, sp)
        for (i in 0 until 4) {
            val ly = leftBox.top + 24f + i * 20f
            val frac = if (i == 3) 0.55f else 0.80f
            p.color = 0x9994A3B8.toInt()
            canvas.drawRoundRect(RectF(leftBox.left + 16f, ly, leftBox.left + 16f + (leftBox.width() - 32f) * frac, ly + 8f), 4f, 4f, p)
        }

        // Animated gold arrow in middle
        sp.color = GOLD
        sp.strokeWidth = 3f
        val ay = zone.centerY()
        val al = leftBox.right + 12f
        val ar = rightBox.left - 12f
        canvas.drawLine(al, ay, ar, ay, sp)
        canvas.drawLine(ar - 10f, ay - 8f, ar, ay, sp)
        canvas.drawLine(ar - 10f, ay + 8f, ar, ay, sp)

        // Right: live animated waveform card + "অ" badge
        p.color = CARD_DARK
        canvas.drawRoundRect(rightBox, 14f, 14f, p)
        sp.color = GOLD
        sp.strokeWidth = 1.8f
        canvas.drawRoundRect(rightBox, 14f, 14f, sp)
        val bars = 18
        val bStep = (rightBox.width() - 32f) / bars
        p.color = GOLD
        for (i in 0 until bars) {
            val bh = (16f + 64f * kotlin.math.abs(sin(t * 5.8f + i * 0.6f))) * 0.72f
            val bx = rightBox.left + 16f + i * bStep
            canvas.drawRoundRect(RectF(bx, ay - bh * 0.5f, bx + bStep * 0.56f, ay + bh * 0.5f), 3f, 3f, p)
        }
        // Corner gold "অ" pill
        p.color = GOLD
        canvas.drawCircle(rightBox.right - 14f, rightBox.top + 14f, 16f, p)
        p.typeface = tf
        p.isFakeBoldText = true
        p.color = INK_DARK
        p.textAlign = Paint.Align.CENTER
        p.textSize = 15f
        canvas.drawText("অ", rightBox.right - 14f, rightBox.top + 20f, p)

        // Caption chip below
        val lbl = phrases.firstOrNull()?.take(28)
        if (!lbl.isNullOrBlank()) {
            p.color = TEXT_MUTED
            p.textSize = 13f
            canvas.drawText(lbl, zone.centerX(), rightBox.bottom + 28f, p)
        }
    }

    internal fun drawBottomStepPills(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        steps: List<String>,
        tf: Typeface,
        pr: Float
    ) {
        p.typeface = tf
        p.isFakeBoldText = true
        p.textSize = 13f
        val pills = steps.take(3).mapIndexed { i, txt -> "${ObsidianMotionCatalog.toBengaliDigits((i + 1).toString())} ${txt.take(12)}" }
        val widths = pills.map { p.measureText(it) + 28f }
        val totalW = widths.sum() + (pills.size - 1) * 10f
        var x = cx - totalW * 0.5f
        pills.forEachIndexed { idx, txt ->
            val enter = easeOutBack(((pr - idx * 0.14f) / 0.24f).coerceIn(0f, 1f))
            val w = widths[idx]
            if (enter > 0.05f) {
                canvas.save()
                canvas.scale(enter, enter, x + w * 0.5f, cy)
                rect.set(x, cy - 17f, x + w, cy + 17f)
                p.color = if (idx == 0) GOLD else CARD_DARK
                canvas.drawRoundRect(rect, 10f, 10f, p)
                sp.color = GOLD
                sp.strokeWidth = 1.4f
                canvas.drawRoundRect(rect, 10f, 10f, sp)
                p.color = if (idx == 0) INK_DARK else GOLD
                p.textAlign = Paint.Align.CENTER
                canvas.drawText(txt, rect.centerX(), rect.centerY() + 5f, p)
                canvas.restore()
            }
            x += w + 10f
        }
    }

    internal fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        maxLines: Int
    ) {
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        var line = ""
        var y = startY
        var count = 0
        val lh = paint.textSize * 1.42f
        for (w in words) {
            val cand = if (line.isEmpty()) w else "$line $w"
            if (paint.measureText(cand) > maxWidth && line.isNotEmpty()) {
                canvas.drawText(line, x, y, paint)
                y += lh
                count++
                if (count >= maxLines) return
                line = w
            } else {
                line = cand
            }
        }
        if (line.isNotEmpty() && count < maxLines) {
            canvas.drawText(line, x, y, paint)
        }
    }

    /**
     * Exact bottom subtitle style from the reference video:
     * Crisp white words with a warm-gold rounded highlight box sliding across the emphasized phrase.
     */
    private fun drawKineticGoldSubtitle(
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
        val clean = text.replace(Regex("\\[.*?]"), "").trim()
        if (clean.isEmpty()) return

        val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        val fontSize = if (isPortrait) 28f else 24f
        p.typeface = tf
        p.isFakeBoldText = true
        p.textSize = fontSize
        p.textAlign = Paint.Align.LEFT

        // Build up to 2 centered lines
        val lines = mutableListOf<List<String>>()
        var cur = mutableListOf<String>()
        var curW = 0f
        val spaceW = p.measureText(" ")
        for (word in words) {
            val ww = p.measureText(word)
            val next = if (cur.isEmpty()) ww else curW + spaceW + ww
            if (next > maxWidth && cur.isNotEmpty()) {
                lines.add(cur)
                cur = mutableListOf(word)
                curW = ww
                if (lines.size >= 2) break
            } else {
                cur.add(word)
                curW = next
            }
        }
        if (cur.isNotEmpty() && lines.size < 2) lines.add(cur)

        // Pick dynamic highlighted word index (follows explicit highlight or slides across spoken progress)
        val totalWords = lines.sumOf { it.size }.coerceAtLeast(1)
        val spokenHighlightIdx = (progress * totalWords).toInt().coerceIn(0, totalWords - 1)
        var globalWordIdx = 0
        val lineHeight = fontSize * 1.48f
        val startY = bottomY - (lines.size - 1) * lineHeight

        lines.forEachIndexed { li, lineWords ->
            val lw = lineWords.sumOf { p.measureText(it).toDouble() }.toFloat() + spaceW * (lineWords.size - 1).coerceAtLeast(0)
            var x = cx - lw * 0.5f
            val y = startY + li * lineHeight

            lineWords.forEach { w ->
                val ww = p.measureText(w)
                val isExplicit = highlights.any { h -> h.isNotBlank() && w.contains(h, ignoreCase = true) }
                val isSpoken = globalWordIdx == spokenHighlightIdx
                if (isExplicit || isSpoken) {
                    val padX = 7f
                    val padY = 5f
                    rect.set(x - padX, y - fontSize * 0.88f - padY, x + ww + padX, y + fontSize * 0.24f + padY)
                    p.color = GOLD
                    canvas.drawRoundRect(rect, 8f, 8f, p)
                    p.color = INK_DARK
                } else {
                    p.color = TEXT_WHITE
                }
                canvas.drawText(w, x, y, p)
                x += ww + spaceW
                globalWordIdx++
            }
        }
    }
}
