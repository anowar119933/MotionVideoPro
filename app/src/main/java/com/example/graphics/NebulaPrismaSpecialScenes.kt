package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import com.example.data.Aurora2027MotionCatalog
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.MotionSlide
import com.example.data.PrismaColorMood
import com.example.data.ScriptNumberExtractor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Nebula Prisma 2027 — Dedicated Dynamic Showcase Scenes (no hardcoded video text!):
 * 1. ai_tools_showcase   — All AI tools grid (generic AI mention) OR exact spotlight hero (named tool)
 * 2. cartoon_style_stage — 4 distinct animated cartoon styles (2D Cel, Comic Pop, Chibi/Mascot, Filmstrip)
 * 3. live_writing_canvas — Live pen-write / typewriter animation tracing the user's exact spoken words
 * 4. ad_promo_showcase   — 4 distinct ad/promotion slide styles (Flash Offer, Social Ad, Before/After, Launch Banner)
 */
internal object NebulaPrismaSpecialScenes {

    private val p get() = NebulaPrisma2027DeckRenderer.p
    private val sp get() = NebulaPrisma2027DeckRenderer.sp
    private val tp get() = NebulaPrisma2027DeckRenderer.tp
    private val path get() = NebulaPrisma2027DeckRenderer.path
    private val rect get() = NebulaPrisma2027DeckRenderer.rect

    private val AI_TOOLS_LIST: List<ResolvedIcon> = listOf(
        ResolvedIcon(ResolvedIconKind.EXTRA_BRAND, "chatgpt", "ChatGPT", true),
        ResolvedIcon(ResolvedIconKind.EXTRA_BRAND, "gemini", "Gemini", true),
        ResolvedIcon(ResolvedIconKind.EXTRA_BRAND, "claude", "Claude", true),
        ResolvedIcon(ResolvedIconKind.OBSIDIAN_TOOL, "perplexity", "Perplexity", true),
        ResolvedIcon(ResolvedIconKind.EXTRA_BRAND, "midjourney", "Midjourney", true),
        ResolvedIcon(ResolvedIconKind.OBSIDIAN_TOOL, "canva", "Canva", true),
        ResolvedIcon(ResolvedIconKind.OBSIDIAN_TOOL, "elevenlabs", "ElevenLabs", true),
        ResolvedIcon(ResolvedIconKind.OBSIDIAN_TOOL, "gamma", "Gamma", true),
        ResolvedIcon(ResolvedIconKind.OBSIDIAN_TOOL, "lovable", "Lovable", true)
    )

    private val AI_TOOL_KEYS: Set<String> = AI_TOOLS_LIST.map { it.key }.toSet() + setOf(
        "turboscribe", "gemini_notebook", "photopea", "capcut", "figma", "notion"
    )

    // =========================================================================
    // 1. ALL AI TOOLS SHOWCASE (Generic AI) / EXACT TOOL SPOTLIGHT (Named Tool)
    // =========================================================================
    fun drawAiToolsShowcase(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface, showCharacters: Boolean
    ) {
        val w = area.width(); val h = area.height()
        val isPortrait = h > w * 1.05f
        val cleanHeadline = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 2)
            .firstOrNull()?.take(36) ?: slide.text.replace(Regex("""\[[^\]]*]"""), "").trim().take(36)

        val isSpecificAiTool = brand.isExplicitBrand && brand.key in AI_TOOL_KEYS

        if (isSpecificAiTool) {
            // === SPECIFIC AI TOOL SPOTLIGHT ===
            val cx = area.centerX()
            val cy = area.centerY() - h * 0.04f
            val heroR = min(w, h) * 0.25f

            // Orbiting secondary AI tools softly in the background ring
            val siblings = AI_TOOLS_LIST.filterNot { it.key == brand.key }.take(6)
            val orbitRx = w * 0.38f
            val orbitRy = h * 0.32f
            siblings.forEachIndexed { idx, tool ->
                val ang = t * 0.38f + idx * (2.0 * PI / siblings.size)
                val ox = cx + (cos(ang) * orbitRx).toFloat()
                val oy = cy + (sin(ang) * orbitRy).toFloat()
                val chipSize = min(w, h) * 0.115f
                canvas.save()
                p.shader = null
                p.color = NebulaPrisma2027DeckRenderer.withAlpha(mood.accentPrimary, 0.14f)
                canvas.drawCircle(ox, oy, chipSize * 0.62f, p)
                ExactLogoResolver.drawResolvedIcon(canvas, tool, ox, oy, chipSize * 0.85f, tf, drawTileBg = true, t = t)
                canvas.restore()
            }

            // Central glowing hero ring + named tool lockup
            val ringPulse = 1f + 0.04f * sin(t * 3.5f)
            sp.shader = LinearGradient(cx - heroR, cy - heroR, cx + heroR, cy + heroR, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
            sp.strokeWidth = 6f
            canvas.drawCircle(cx, cy, heroR * 1.18f * ringPulse, sp)
            sp.shader = null
            canvas.drawArc(
                RectF(cx - heroR * 1.32f, cy - heroR * 1.32f, cx + heroR * 1.32f, cy + heroR * 1.32f),
                t * 58f, 110f, false,
                sp.apply { color = NebulaPrisma2027DeckRenderer.withAlpha(mood.accentSecondary, 0.7f); strokeWidth = 3.5f }
            )

            val heroCard = RectF(cx - heroR * 0.96f, cy - heroR * 0.96f, cx + heroR * 0.96f, cy + heroR * 0.96f)
            NebulaPrisma2027DeckRenderer.drawPrismaGlassCard(canvas, heroCard, mood, radius = heroR * 0.42f, activePulse = 0.95f, t = t)
            ExactLogoResolver.drawResolvedIcon(canvas, brand, cx, cy - heroR * 0.12f, heroR * 1.05f, tf, drawTileBg = true, t = t)
            NebulaPrisma2027DeckRenderer.drawStaticText(
                canvas, brand.displayName,
                heroCard.left + 12f, heroCard.bottom - heroR * 0.36f,
                heroCard.width() - 24f, heroR * 0.24f,
                0xFFFFFFFF.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1
            )

            // Bottom spoken summary pill
            val pillW = w * 0.82f; val pillH = (h * 0.13f).coerceAtLeast(48f)
            val pill = RectF(cx - pillW / 2f, area.bottom - pillH - h * 0.03f, cx + pillW / 2f, area.bottom - h * 0.03f)
            NebulaPrisma2027DeckRenderer.drawPrismaGlassCard(canvas, pill, mood, radius = pillH * 0.45f, activePulse = 0.5f, t = t)
            NebulaPrisma2027DeckRenderer.drawStaticText(
                canvas, cleanHeadline,
                pill.left + 18f, pill.centerY() - pillH * 0.22f,
                pill.width() - 36f, pillH * 0.38f,
                mood.accentPrimary, tf, true, Layout.Alignment.ALIGN_CENTER, 1
            )
            if (exactStep.isNotBlank()) {
                NebulaPrisma2027DeckRenderer.drawLogoWithNumberLockup(canvas, area.right - w * 0.10f, area.top + h * 0.10f, min(w, h) * 0.13f, brand, exactStep, mood, tf, t)
            }
            return
        }

        // === GENERIC AI MENTION: ALL AI TOOLS GRID ===
        val topPillH = (h * 0.115f).coerceAtLeast(42f)
        val topPill = RectF(area.left + w * 0.06f, area.top + h * 0.02f, area.right - w * 0.06f, area.top + h * 0.02f + topPillH)
        NebulaPrisma2027DeckRenderer.drawPrismaGlassCard(canvas, topPill, mood, radius = topPillH * 0.46f, activePulse = 0.65f, t = t)
        NebulaPrisma2027DeckRenderer.drawStaticText(
            canvas, if (cleanHeadline.isNotBlank()) cleanHeadline else "AI টুলস",
            topPill.left + 18f, topPill.centerY() - topPillH * 0.24f,
            topPill.width() - 36f, topPillH * 0.42f,
            0xFFFFFFFF.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1
        )

        val cols = if (isPortrait) 3 else 4
        val toolsToShow = if (isPortrait) AI_TOOLS_LIST.take(9) else AI_TOOLS_LIST.take(8)
        val rows = (toolsToShow.size + cols - 1) / cols
        val gridTop = topPill.bottom + h * 0.045f
        val gridBottom = area.bottom - h * (if (showCharacters && isPortrait) 0.18f else 0.04f)
        val gridW = w * 0.92f
        val gridH = (gridBottom - gridTop).coerceAtLeast(120f)
        val gap = min(w, h) * 0.028f
        val cellW = (gridW - gap * (cols - 1)) / cols
        val cellH = (gridH - gap * (rows - 1)) / rows
        val startX = area.centerX() - gridW / 2f

        toolsToShow.forEachIndexed { idx, tool ->
            val r = idx / cols
            val c = idx % cols
            val stagger = ((prog - idx * 0.055f) / 0.26f).coerceIn(0f, 1f)
            val pop = NebulaPrisma2027DeckRenderer.easeOutBack(stagger).coerceAtLeast(0.01f)
            val bob = sin(t * 2.6f + idx * 0.7f) * 4f
            val cx = startX + c * (cellW + gap) + cellW / 2f
            val cy = gridTop + r * (cellH + gap) + cellH / 2f + bob
            val isHighlighted = ((t * 1.4f).toInt() % toolsToShow.size) == idx

            canvas.save()
            canvas.scale(pop, pop, cx, cy)
            val tileRect = RectF(cx - cellW / 2f, cy - cellH / 2f, cx + cellW / 2f, cy + cellH / 2f)
            NebulaPrisma2027DeckRenderer.drawPrismaGlassCard(
                canvas, tileRect, mood,
                radius = min(cellW, cellH) * 0.22f,
                activePulse = if (isHighlighted) 0.95f else 0.22f,
                t = t
            )
            val iconSize = min(cellW, cellH) * 0.56f
            ExactLogoResolver.drawResolvedIcon(canvas, tool, cx, cy - cellH * 0.10f, iconSize, tf, drawTileBg = true, t = t)
            NebulaPrisma2027DeckRenderer.drawStaticText(
                canvas, tool.displayName,
                tileRect.left + 6f, tileRect.bottom - cellH * 0.24f,
                tileRect.width() - 12f, cellH * 0.17f,
                if (isHighlighted) mood.accentPrimary else 0xFFF1F5F9.toInt(),
                tf, true, Layout.Alignment.ALIGN_CENTER, 1
            )
            canvas.restore()
        }

        if (showCharacters && isPortrait) {
            val roleSpec = FullBodyCharacterRig.findById(slide.characterRoleId.ifBlank { "cashflow_host" })
            FullBodyCharacterRig.drawFullBody(
                canvas = canvas, spec = roleSpec,
                cx = area.centerX(), cy = area.bottom - h * 0.085f,
                totalHeight = h * 0.21f, t = t, beat = 0.2f,
                expression = CharacterExpression.HAPPY, isWalking = false,
                isSpeaking = true, raisedGreetingHand = true, pose = CharacterPose.STANDING
            )
        }
    }

    // =========================================================================
    // 2. MULTI-STYLE ANIMATED CARTOON STAGE (4 Distinct Cartoon Styles!)
    // =========================================================================
    fun drawCartoonStyleStage(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface, showCharacters: Boolean
    ) {
        val lower = slide.text.lowercase()
        val styleIdx = when {
            listOf("কমিক", "comic", "পপ আর্ট", "pop art").any { lower.contains(it) } -> 1
            listOf("চিবি", "ম্যাসকট", "chibi", "mascot", "cute").any { lower.contains(it) } -> 2
            listOf("স্টোরিবোর্ড", "ফ্রেম", "রিল", "storyboard", "frame", "reel").any { lower.contains(it) } -> 3
            listOf("টুডি", "2d", "সেল", "cel").any { lower.contains(it) } -> 0
            else -> slide.index.coerceAtLeast(0) % 4
        }
        val phrase = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 2)
            .firstOrNull()?.take(34) ?: slide.text.replace(Regex("""\[[^\]]*]"""), "").trim().take(34)

        when (styleIdx) {
            0 -> drawCartoonCel2D(canvas, area, slide, mood, phrase, prog, t, tf)
            1 -> drawCartoonComicPop(canvas, area, slide, mood, phrase, prog, t, tf)
            2 -> drawCartoonChibiMascot(canvas, area, slide, mood, phrase, prog, t, tf)
            else -> drawCartoonFilmstrip(canvas, area, slide, mood, phrase, prog, t, tf)
        }
        if (brand.isExplicitBrand) {
            NebulaPrisma2027DeckRenderer.drawLogoWithNumberLockup(
                canvas, area.right - area.width() * 0.11f, area.top + area.height() * 0.10f,
                min(area.width(), area.height()) * 0.13f, brand, exactStep, mood, tf, t
            )
        }
    }

    private fun drawCartoonCel2D(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        phrase: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val card = RectF(area.left + w * 0.03f, area.top + h * 0.04f, area.right - w * 0.03f, area.bottom - h * 0.04f)
        // Bright playful 2D sky & cel-shaded ground
        p.shader = LinearGradient(card.left, card.top, card.left, card.bottom, 0xFF38BDF8.toInt(), 0xFFFEF08A.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(card, 32f, 32f, p); p.shader = null
        // Bold rotating comic sunburst rays
        canvas.save()
        canvas.clipRect(card)
        val rayCx = card.centerX(); val rayCy = card.centerY() - card.height() * 0.05f
        val rayR = maxOf(card.width(), card.height())
        p.color = 0x26FFFFFF
        for (i in 0 until 12) {
            val a1 = Math.toRadians((i * 30.0) + t * 14.0)
            val a2 = Math.toRadians((i * 30.0) + 12.0 + t * 14.0)
            path.reset(); path.moveTo(rayCx, rayCy)
            path.lineTo(rayCx + (cos(a1) * rayR).toFloat(), rayCy + (sin(a1) * rayR).toFloat())
            path.lineTo(rayCx + (cos(a2) * rayR).toFloat(), rayCy + (sin(a2) * rayR).toFloat())
            path.close(); canvas.drawPath(path, p)
        }
        // Green grassy hill
        p.color = 0xFF22C55E.toInt()
        canvas.drawOval(RectF(card.left - w * 0.1f, card.bottom - h * 0.25f, card.right + w * 0.1f, card.bottom + h * 0.2f), p)
        sp.color = 0xFF0F172A.toInt(); sp.strokeWidth = 5f
        canvas.drawOval(RectF(card.left - w * 0.1f, card.bottom - h * 0.25f, card.right + w * 0.1f, card.bottom + h * 0.2f), sp)
        // Bouncy clouds
        drawPlayfulCloud(canvas, card.left + w * (0.18f + 0.03f * sin(t * 0.9f)), card.top + h * 0.16f, min(w, h) * 0.09f)
        drawPlayfulCloud(canvas, card.right - w * (0.20f + 0.03f * cos(t * 0.8f)), card.top + h * 0.22f, min(w, h) * 0.075f)
        // Animated cartoon character with bold bounce
        val bounce = kotlin.math.abs(sin(t * 4.5f)) * 14f
        val role = FullBodyCharacterRig.findById(slide.characterRoleId.ifBlank { "youth" })
        FullBodyCharacterRig.drawFullBody(
            canvas, role, card.centerX() - card.width() * 0.16f, card.bottom - card.height() * 0.22f - bounce,
            card.height() * 0.56f, t, 0.35f, CharacterExpression.HAPPY,
            isWalking = false, isSpeaking = true, raisedGreetingHand = true, pose = CharacterPose.STANDING
        )
        // Comic speech bubble with actual script phrase
        val bx = card.centerX() + card.width() * 0.04f; val by = card.top + card.height() * 0.30f
        val bRect = RectF(bx - card.width() * 0.02f, by, card.right - card.width() * 0.06f, by + card.height() * 0.26f)
        p.color = Color.WHITE; canvas.drawRoundRect(bRect, 26f, 26f, p)
        sp.color = 0xFF0F172A.toInt(); sp.strokeWidth = 5f; canvas.drawRoundRect(bRect, 26f, 26f, sp)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, phrase, bRect.left + 12f, bRect.centerY() - bRect.height() * 0.24f, bRect.width() - 24f, bRect.height() * 0.34f, 0xFF0F172A.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 2)
        canvas.restore()
        // Bold comic outer ink stroke
        sp.color = 0xFF0F172A.toInt(); sp.strokeWidth = 6f; canvas.drawRoundRect(card, 32f, 32f, sp)
    }

    private fun drawCartoonComicPop(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        phrase: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val gap = min(w, h) * 0.03f
        val p1 = RectF(area.left + w * 0.03f, area.top + h * 0.05f, area.centerX() - gap / 2f, area.bottom - h * 0.16f)
        val p2 = RectF(area.centerX() + gap / 2f, area.top + h * 0.05f, area.right - w * 0.03f, area.bottom - h * 0.16f)
        val colors = listOf(0xFFF43F5E.toInt() to 0xFFFACC15.toInt(), 0xFF8B5CF6.toInt() to 0xFF22D3EE.toInt())
        val roles = listOf(
            FullBodyCharacterRig.findById(slide.characterRoleId.ifBlank { "entrepreneur_startup" }),
            FullBodyCharacterRig.findById(slide.secondaryCharacterRoleId.ifBlank { "youth" })
        )
        listOf(p1, p2).forEachIndexed { i, panel ->
            val slidePop = NebulaPrisma2027DeckRenderer.easeOutBack(((prog - i * 0.16f) / 0.30f).coerceIn(0f, 1f)).coerceAtLeast(0.01f)
            canvas.save()
            canvas.scale(slidePop, slidePop, panel.centerX(), panel.centerY())
            canvas.rotate(if (i == 0) -2.2f else 2.2f, panel.centerX(), panel.centerY())
            // Solid black comic drop shadow
            p.shader = null; p.color = 0xFF09090B.toInt()
            canvas.drawRoundRect(RectF(panel.left + 8f, panel.top + 8f, panel.right + 8f, panel.bottom + 8f), 20f, 20f, p)
            p.shader = LinearGradient(panel.left, panel.top, panel.right, panel.bottom, colors[i].first, colors[i].second, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(panel, 20f, 20f, p); p.shader = null
            // Pop halftone dots
            p.color = 0x22FFFFFF
            var dy = panel.top + 22f
            while (dy < panel.bottom - 14f) {
                var dx = panel.left + 22f
                while (dx < panel.right - 14f) {
                    canvas.drawCircle(dx, dy, 4f, p); dx += 24f
                }
                dy += 24f
            }
            FullBodyCharacterRig.drawFullBody(
                canvas, roles[i], panel.centerX(), panel.centerY() + panel.height() * 0.22f,
                panel.height() * 0.68f, t, 0.3f,
                if (i == 0) CharacterExpression.HAPPY else CharacterExpression.SHOCKED,
                isWalking = false, isSpeaking = true, raisedGreetingHand = (i == 0), pose = CharacterPose.STANDING
            )
            sp.color = 0xFF09090B.toInt(); sp.strokeWidth = 6f
            canvas.drawRoundRect(panel, 20f, 20f, sp)
            canvas.restore()
        }
        // Bottom comic caption strip
        val cap = RectF(area.left + w * 0.06f, area.bottom - h * 0.13f, area.right - w * 0.06f, area.bottom - h * 0.02f)
        p.color = 0xFFFACC15.toInt(); canvas.drawRoundRect(cap, 16f, 16f, p)
        sp.color = 0xFF09090B.toInt(); sp.strokeWidth = 5f; canvas.drawRoundRect(cap, 16f, 16f, sp)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, phrase, cap.left + 14f, cap.centerY() - cap.height() * 0.24f, cap.width() - 28f, cap.height() * 0.42f, 0xFF09090B.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
    }

    private fun drawCartoonChibiMascot(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        phrase: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val card = RectF(area.left + w * 0.06f, area.top + h * 0.05f, area.right - w * 0.06f, area.bottom - h * 0.05f)
        p.shader = LinearGradient(card.left, card.top, card.right, card.bottom, 0xFFEC4899.toInt(), 0xFF8B5CF6.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(card, 40f, 40f, p); p.shader = null
        // Floating playful stars & sparkles
        for (i in 0 until 8) {
            val sx = card.left + card.width() * (0.12f + (i * 0.11f) % 0.80f)
            val sy = card.top + card.height() * (0.16f + (i * 0.19f) % 0.65f) + sin(t * 2.5f + i) * 10f
            drawStarShape(canvas, sx, sy, min(w, h) * (0.025f + (i % 3) * 0.008f), 0xFFFDE047.toInt())
        }
        // Soft round podium bubble
        val podR = min(card.width(), card.height()) * 0.30f
        val podCy = card.centerY() - card.height() * 0.05f
        p.color = 0xEEFFFFFF.toInt(); canvas.drawCircle(card.centerX(), podCy, podR, p)
        sp.color = 0xFFFDE047.toInt(); sp.strokeWidth = 7f; canvas.drawCircle(card.centerX(), podCy, podR + 6f, sp)
        val bounce = kotlin.math.abs(sin(t * 5.2f)) * 12f
        val role = FullBodyCharacterRig.findById(slide.characterRoleId.ifBlank { "young_woman" })
        FullBodyCharacterRig.drawFullBody(
            canvas, role, card.centerX(), podCy + podR * 0.42f - bounce,
            podR * 1.65f, t, 0.4f, CharacterExpression.HAPPY,
            isWalking = false, isSpeaking = true, raisedGreetingHand = true, pose = CharacterPose.STANDING
        )
        // Bottom pill caption
        val pill = RectF(card.left + card.width() * 0.08f, card.bottom - card.height() * 0.18f, card.right - card.width() * 0.08f, card.bottom - card.height() * 0.04f)
        p.color = 0xEEFFFFFF.toInt(); canvas.drawRoundRect(pill, pill.height() / 2f, pill.height() / 2f, p)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, phrase, pill.left + 14f, pill.centerY() - pill.height() * 0.25f, pill.width() - 28f, pill.height() * 0.44f, 0xFF581C87.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
    }

    private fun drawCartoonFilmstrip(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        phrase: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val strip = RectF(area.left + w * 0.02f, area.top + h * 0.12f, area.right - w * 0.02f, area.bottom - h * 0.12f)
        p.shader = null; p.color = 0xFF0B1120.toInt(); canvas.drawRoundRect(strip, 20f, 20f, p)
        sp.color = mood.accentPrimary; sp.strokeWidth = 3f; canvas.drawRoundRect(strip, 20f, 20f, sp)
        // Filmstrip sprocket holes top & bottom
        val holeSize = min(w, h) * 0.032f
        val holeStep = holeSize * 2.1f
        val shift = ((t * 44f) % holeStep)
        p.color = 0x44FFFFFF
        var hx = strip.left + 16f - shift
        while (hx < strip.right - 20f) {
            if (hx > strip.left + 8f) {
                canvas.drawRoundRect(RectF(hx, strip.top + 10f, hx + holeSize, strip.top + 10f + holeSize * 0.72f), 4f, 4f, p)
                canvas.drawRoundRect(RectF(hx, strip.bottom - 10f - holeSize * 0.72f, hx + holeSize, strip.bottom - 10f), 4f, 4f, p)
            }
            hx += holeStep
        }
        // 3 animated storyboard frames inside reel
        val innerTop = strip.top + holeSize * 1.45f
        val innerBottom = strip.bottom - holeSize * 1.45f
        val fw = (strip.width() - 48f) / 3f
        val role = FullBodyCharacterRig.findById(slide.characterRoleId.ifBlank { "youth" })
        val frameGrads = listOf(0xFF0EA5E9.toInt() to 0xFF22D3EE.toInt(), 0xFF8B5CF6.toInt() to 0xFFEC4899.toInt(), 0xFF10B981.toInt() to 0xFFFACC15.toInt())
        val exprs = listOf(CharacterExpression.EXPLAINING, CharacterExpression.HAPPY, CharacterExpression.BUSINESS_VICTORY_TRIUMPH)
        for (i in 0 until 3) {
            val fx = strip.left + 16f + i * (fw + 8f)
            val fr = RectF(fx, innerTop, fx + fw, innerBottom)
            val active = (prog * 3f).toInt().coerceIn(0, 2) == i
            p.shader = LinearGradient(fr.left, fr.top, fr.right, fr.bottom, frameGrads[i].first, frameGrads[i].second, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(fr, 14f, 14f, p); p.shader = null
            FullBodyCharacterRig.drawFullBody(
                canvas, role, fr.centerX(), fr.centerY() + fr.height() * 0.14f,
                fr.height() * 0.64f, t + i * 0.7f, 0.25f, exprs[i],
                isWalking = (i == 1), isSpeaking = active, raisedGreetingHand = (i == 2),
                pose = if (i == 1) CharacterPose.WALKING else CharacterPose.STANDING
            )
            sp.color = if (active) mood.accentPrimary else 0x88FFFFFF.toInt()
            sp.strokeWidth = if (active) 5f else 2f
            canvas.drawRoundRect(fr, 14f, 14f, sp)
            NebulaPrisma2027DeckRenderer.drawStaticText(canvas, ScriptNumberExtractor.toBengaliDigits("0${i + 1}"), fr.left + 8f, fr.top + 8f, 44f, 22f, Color.WHITE, tf, true, Layout.Alignment.ALIGN_NORMAL, 1)
        }
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, phrase, strip.left + 16f, strip.bottom + 14f, strip.width() - 32f, 26f, 0xFFF8FAFC.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
    }

    // =========================================================================
    // 3. LIVE PEN-WRITE / TYPEWRITER WRITING STAGE
    // =========================================================================
    fun drawLiveWritingCanvas(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val sheetW = w * 0.88f; val sheetH = h * 0.72f
        val sheet = RectF(area.centerX() - sheetW / 2f, area.centerY() - sheetH / 2f, area.centerX() + sheetW / 2f, area.centerY() + sheetH / 2f)

        // Elevated crisp warm paper sheet with glass shadow
        p.shader = null; p.color = 0x55000000
        canvas.drawRoundRect(RectF(sheet.left + 8f, sheet.top + 12f, sheet.right + 8f, sheet.bottom + 12f), 28f, 28f, p)
        p.shader = LinearGradient(sheet.left, sheet.top, sheet.right, sheet.bottom, 0xFFFEFCF6.toInt(), 0xFFF1F5F9.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(sheet, 28f, 28f, p); p.shader = null
        sp.color = mood.accentPrimary; sp.strokeWidth = 3f; canvas.drawRoundRect(sheet, 28f, 28f, sp)

        // Top notebook header bar & writing progress
        val hdrH = sheetH * 0.14f
        val hdr = RectF(sheet.left, sheet.top, sheet.right, sheet.top + hdrH)
        p.shader = LinearGradient(hdr.left, hdr.top, hdr.right, hdr.bottom, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
        canvas.save(); canvas.clipRect(hdr); canvas.drawRoundRect(sheet, 28f, 28f, p); canvas.restore(); p.shader = null
        val writePct = ((prog / 0.84f).coerceIn(0f, 1f) * 100f).toInt()
        NebulaPrisma2027DeckRenderer.drawStaticText(
            canvas, "✍️  ${ScriptNumberExtractor.toBengaliDigits("$writePct%")}",
            hdr.left + 20f, hdr.centerY() - hdrH * 0.24f, hdr.width() - 40f, hdrH * 0.42f,
            mood.badgeInk, tf, true, Layout.Alignment.ALIGN_NORMAL, 1
        )
        // Progress line right under header
        val lineP = (prog / 0.84f).coerceIn(0f, 1f)
        p.color = 0xFF0F172A.toInt()
        canvas.drawRect(sheet.left, hdr.bottom - 5f, sheet.left + sheetW * lineP, hdr.bottom, p)

        // Notebook left margin & ruled lines
        val marginX = sheet.left + sheetW * 0.08f
        sp.color = 0x55F43F5E; sp.strokeWidth = 2.5f
        canvas.drawLine(marginX, hdr.bottom, marginX, sheet.bottom - 14f, sp)

        val textPadLeft = marginX + 18f
        val textMaxW = (sheet.right - textPadLeft - 24f).toInt().coerceAtLeast(80)
        val cleanText = slide.text.replace(Regex("""\[[^\]]*]"""), "").trim()
        val lineSpacingPx = (sheetH * 0.125f).coerceAtLeast(36f)
        sp.color = 0x26334155; sp.strokeWidth = 1.6f
        var ry = hdr.bottom + lineSpacingPx
        while (ry < sheet.bottom - 18f) {
            canvas.drawLine(sheet.left + 16f, ry, sheet.right - 16f, ry, sp)
            ry += lineSpacingPx
        }

        // Progressive live character-by-character text reveal
        val revealCount = (cleanText.length * lineP).toInt().coerceIn(0, cleanText.length)
        val revealed = cleanText.take(revealCount)
        val caret = if (lineP < 1f && ((t * 4f).toInt() % 2 == 0)) "|" else ""
        val textToDraw = (revealed + caret).ifEmpty { "|" }

        tp.typeface = tf; tp.isFakeBoldText = true
        tp.color = 0xFF0F172A.toInt()
        tp.textSize = (min(w, h) * 0.052f).coerceIn(20f, 40f)
        tp.textAlign = Paint.Align.LEFT
        val sl = StaticLayout.Builder.obtain(textToDraw, 0, textToDraw.length, tp, textMaxW)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(5)
            .setLineSpacing(6f, 1.25f)
            .build()
        val textTop = hdr.bottom + sheetH * 0.08f
        canvas.save()
        canvas.translate(textPadLeft, textTop)
        sl.draw(canvas)
        canvas.restore()

        // Measure live stylus/pen tip position from last line of StaticLayout
        val lastLine = (sl.lineCount - 1).coerceAtLeast(0)
        val penX = (textPadLeft + sl.getLineRight(lastLine)).coerceIn(textPadLeft, sheet.right - 18f)
        val penY = (textTop + sl.getLineBaseline(lastLine) + 2f).coerceIn(hdr.bottom + 24f, sheet.bottom - 20f)
        drawAnimatedStylusPen(canvas, penX, penY, min(w, h) * 0.16f, mood, t, isWriting = lineP < 1f)

        if (brand.isExplicitBrand) {
            NebulaPrisma2027DeckRenderer.drawLogoWithNumberLockup(canvas, sheet.right - 44f, hdr.centerY(), min(w, h) * 0.08f, brand, exactStep, mood, tf, t)
        }
    }

    private fun drawAnimatedStylusPen(canvas: Canvas, tipX: Float, tipY: Float, len: Float, mood: PrismaColorMood, t: Float, isWriting: Boolean) {
        val wobble = if (isWriting) sin(t * 18f) * 3.5f else 0f
        if (isWriting) {
            p.shader = null; p.color = NebulaPrisma2027DeckRenderer.withAlpha(mood.accentPrimary, 0.35f)
            canvas.drawCircle(tipX, tipY, 12f + kotlin.math.abs(sin(t * 12f)) * 5f, p)
        }
        canvas.save()
        canvas.translate(tipX, tipY)
        canvas.rotate(-38f + wobble)
        // Pen nib
        path.reset(); path.moveTo(0f, 0f); path.lineTo(-9f, -20f); path.lineTo(9f, -20f); path.close()
        p.color = 0xFF1E293B.toInt(); canvas.drawPath(path, p)
        // Pen body
        p.shader = LinearGradient(-10f, -20f, 10f, -len, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(-10f, -len, 10f, -18f), 6f, 6f, p); p.shader = null
        // Pen cap accent
        p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(RectF(-10f, -len, 10f, -len + 20f), 6f, 6f, p)
        canvas.restore()
    }

    // =========================================================================
    // 4. MULTI-STYLE AD & PROMOTION SLIDES (4 Distinct Commercial Styles!)
    // =========================================================================
    fun drawAdPromoShowcase(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface, showCharacters: Boolean
    ) {
        val lower = slide.text.lowercase()
        val adStyleIdx = when {
            listOf("আগে", "পরে", "তুলনা", "before", "after", "vs").any { lower.contains(it) } -> 2
            listOf("ফেসবুক", "ইউটিউব", "ইনস্টাগ্রাম", "সোশ্যাল", "পোস্ট", "facebook", "instagram", "feed", "reel").any { lower.contains(it) } -> 1
            listOf("ডেলিভারি", "অর্ডার", "পার্সেল", "লঞ্চ", "delivery", "order", "launch").any { lower.contains(it) } -> 3
            listOf("অফার", "ছাড়", "ছাড়", "ডিসকাউন্ট", "সেল", "discount", "offer", "sale").any { lower.contains(it) } -> 0
            else -> slide.index.coerceAtLeast(0) % 4
        }
        when (adStyleIdx) {
            0 -> drawAdFlashOfferStyle(canvas, area, slide, mood, brand, prog, t, tf, showCharacters)
            1 -> drawAdSocialFeedStyle(canvas, area, slide, mood, brand, prog, t, tf)
            2 -> drawAdBeforeAfterStyle(canvas, area, slide, mood, prog, t, tf)
            else -> drawAdLaunchBannerStyle(canvas, area, slide, mood, brand, prog, t, tf, showCharacters)
        }
    }

    private fun drawAdFlashOfferStyle(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, prog: Float, t: Float, tf: Typeface, showCharacters: Boolean
    ) {
        val w = area.width(); val h = area.height()
        val card = RectF(area.left + w * 0.04f, area.top + h * 0.06f, area.right - w * 0.04f, area.bottom - h * 0.06f)
        p.shader = LinearGradient(card.left, card.top, card.right, card.bottom, 0xFF7C2D12.toInt(), 0xFF991B1B.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(card, 32f, 32f, p); p.shader = null
        sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 4f; canvas.drawRoundRect(card, 32f, 32f, sp)

        val phrase = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 2)
            .firstOrNull()?.take(36) ?: slide.text.replace(Regex("""\[[^\]]*]"""), "").trim().take(36)
        val pctMatch = Regex("""([0-9০-৯]{1,2}\s*%)""").find(slide.text)?.value
        val badgeText = pctMatch ?: "অফার"
        drawStarburstBadge(canvas, card.right - w * 0.14f, card.top + h * 0.16f, min(w, h) * 0.115f, 0xFFFACC15.toInt(), badgeText, tf, t)

        // Megaphone / brand icon left
        ExactLogoResolver.drawResolvedIcon(
            canvas, if (brand.isExplicitBrand) brand else ResolvedIcon(ResolvedIconKind.SEMANTIC_TOPIC, "ads", "বিজ্ঞাপন", false),
            card.left + card.width() * 0.24f, card.top + card.height() * 0.34f, min(w, h) * 0.20f, tf, drawTileBg = true, t = t
        )
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, phrase, card.left + 22f, card.centerY() + card.height() * 0.02f, card.width() - 44f, card.height() * 0.16f, Color.WHITE, tf, true, Layout.Alignment.ALIGN_CENTER, 2)

        val cta = RectF(card.centerX() - card.width() * 0.34f, card.bottom - card.height() * 0.21f, card.centerX() + card.width() * 0.34f, card.bottom - card.height() * 0.06f)
        val pulse = 1f + 0.03f * sin(t * 6f)
        canvas.save(); canvas.scale(pulse, pulse, cta.centerX(), cta.centerY())
        p.shader = LinearGradient(cta.left, cta.top, cta.right, cta.bottom, 0xFFFACC15.toInt(), 0xFFFB923C.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(cta, cta.height() / 2f, cta.height() / 2f, p); p.shader = null
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, "এখনই দেখুন →", cta.left, cta.centerY() - cta.height() * 0.24f, cta.width(), cta.height() * 0.44f, 0xFF450A0A.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
        canvas.restore()

        if (showCharacters) {
            val role = FullBodyCharacterRig.findById(slide.characterRoleId.ifBlank { "brand_ambassador_male" })
            FullBodyCharacterRig.drawFullBody(canvas, role, card.left + card.width() * 0.16f, card.bottom - card.height() * 0.18f, card.height() * 0.40f, t, 0.3f, CharacterExpression.HAPPY, false, true, true, CharacterPose.STANDING)
        }
    }

    private fun drawAdSocialFeedStyle(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val cardW = w * 0.80f; val cardH = h * 0.78f
        val card = RectF(area.centerX() - cardW / 2f, area.centerY() - cardH / 2f, area.centerX() + cardW / 2f, area.centerY() + cardH / 2f)
        p.shader = null; p.color = 0xFAFFFFFF.toInt(); canvas.drawRoundRect(card, 28f, 28f, p)
        sp.color = mood.accentPrimary; sp.strokeWidth = 3f; canvas.drawRoundRect(card, 28f, 28f, sp)

        val adIcon = if (brand.isExplicitBrand) brand else ResolvedIcon(ResolvedIconKind.SEMANTIC_TOPIC, "ads", "Sponsored", false)
        ExactLogoResolver.drawResolvedIcon(canvas, adIcon, card.left + 44f, card.top + 44f, 52f, tf, drawTileBg = true, t = t)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, if (brand.isExplicitBrand) brand.displayName else "Sponsored Ad", card.left + 84f, card.top + 22f, cardW - 104f, 26f, 0xFF0F172A.toInt(), tf, true, maxLines = 1)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, "বিজ্ঞাপন • Live", card.left + 84f, card.top + 50f, cardW - 104f, 20f, 0xFF64748B.toInt(), tf, false, maxLines = 1)

        // Hero visual gradient box inside social post
        val media = RectF(card.left + 16f, card.top + 88f, card.right - 16f, card.bottom - cardH * 0.24f)
        p.shader = LinearGradient(media.left, media.top, media.right, media.bottom, 0xFF0F172A.toInt(), 0xFF2563EB.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(media, 18f, 18f, p); p.shader = null
        val phrase = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 2)
            .firstOrNull()?.take(40) ?: slide.text.replace(Regex("""\[[^\]]*]"""), "").trim().take(40)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, phrase, media.left + 20f, media.centerY() - media.height() * 0.16f, media.width() - 40f, media.height() * 0.28f, Color.WHITE, tf, true, Layout.Alignment.ALIGN_CENTER, 3)

        // Action row + CTA click cursor
        val cta = RectF(card.right - cardW * 0.44f, card.bottom - cardH * 0.16f, card.right - 18f, card.bottom - cardH * 0.045f)
        val clicked = prog > 0.56f
        p.color = if (clicked) 0xFF10B981.toInt() else 0xFF2563EB.toInt()
        canvas.drawRoundRect(cta, 14f, 14f, p)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, if (clicked) "✓ দেখা হচ্ছে" else "বিস্তারিত", cta.left, cta.centerY() - cta.height() * 0.24f, cta.width(), cta.height() * 0.44f, Color.WHITE, tf, true, Layout.Alignment.ALIGN_CENTER, 1)

        val heartPulse = 1f + 0.14f * kotlin.math.abs(sin(t * 5f))
        canvas.save(); canvas.scale(heartPulse, heartPulse, card.left + 44f, cta.centerY())
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, "❤️  👍", card.left + 20f, cta.centerY() - 16f, 110f, 30f, 0xFFEF4444.toInt(), tf, true, maxLines = 1)
        canvas.restore()

        val curP = NebulaPrisma2027DeckRenderer.easeOutCubic((prog / 0.52f).coerceIn(0f, 1f))
        NebulaPrisma2027DeckRenderer.drawAnimatedCursor(
            canvas, card.left + 40f + (cta.centerX() - card.left - 40f) * curP,
            media.centerY() + (cta.centerY() - media.centerY()) * curP,
            min(w, h) * 0.06f, prog in 0.53f..0.64f, ((prog - 0.53f) / 0.25f).coerceIn(0f, 1f), mood
        )
    }

    private fun drawAdBeforeAfterStyle(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val phrases = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 2)
        val leftTxt = phrases.getOrElse(0) { "পুরোনো পদ্ধতি" }.take(30)
        val rightTxt = phrases.getOrElse(1) { "নতুন সমাধান" }.take(30)
        val gap = min(w, h) * 0.03f
        val leftC = RectF(area.left + w * 0.03f, area.top + h * 0.10f, area.centerX() - gap / 2f, area.bottom - h * 0.10f)
        val rightC = RectF(area.centerX() + gap / 2f, area.top + h * 0.10f, area.right - w * 0.03f, area.bottom - h * 0.10f)

        p.shader = LinearGradient(leftC.left, leftC.top, leftC.right, leftC.bottom, 0xFF450A0A.toInt(), 0xFF7F1D1D.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(leftC, 26f, 26f, p); p.shader = null
        sp.color = 0xFFF87171.toInt(); sp.strokeWidth = 3f; canvas.drawRoundRect(leftC, 26f, 26f, sp)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, "✕ আগে", leftC.left + 12f, leftC.top + leftC.height() * 0.12f, leftC.width() - 24f, 30f, 0xFFFCA5A5.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, leftTxt, leftC.left + 16f, leftC.centerY() - 24f, leftC.width() - 32f, 44f, Color.WHITE, tf, true, Layout.Alignment.ALIGN_CENTER, 3)

        val rightPop = NebulaPrisma2027DeckRenderer.easeOutBack(((prog - 0.18f) / 0.30f).coerceIn(0f, 1f)).coerceAtLeast(0.01f)
        canvas.save(); canvas.scale(rightPop, rightPop, rightC.centerX(), rightC.centerY())
        p.shader = LinearGradient(rightC.left, rightC.top, rightC.right, rightC.bottom, 0xFF064E3B.toInt(), 0xFF059669.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rightC, 26f, 26f, p); p.shader = null
        sp.color = 0xFF34D399.toInt(); sp.strokeWidth = 4f; canvas.drawRoundRect(rightC, 26f, 26f, sp)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, "✓ পরে", rightC.left + 12f, rightC.top + rightC.height() * 0.12f, rightC.width() - 24f, 30f, 0xFF6EE7B7.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, rightTxt, rightC.left + 16f, rightC.centerY() - 24f, rightC.width() - 32f, 44f, Color.WHITE, tf, true, Layout.Alignment.ALIGN_CENTER, 3)
        canvas.restore()

        // Center VS pill
        p.color = 0xFFFACC15.toInt(); canvas.drawCircle(area.centerX(), area.centerY(), min(w, h) * 0.068f, p)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, "VS", area.centerX() - 28f, area.centerY() - 14f, 56f, 26f, 0xFF0F172A.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
    }

    private fun drawAdLaunchBannerStyle(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, prog: Float, t: Float, tf: Typeface, showCharacters: Boolean
    ) {
        val w = area.width(); val h = area.height()
        val card = RectF(area.left + w * 0.04f, area.top + h * 0.08f, area.right - w * 0.04f, area.bottom - h * 0.08f)
        p.shader = LinearGradient(card.left, card.top, card.right, card.bottom, 0xFF1E1B4B.toInt(), 0xFF0E7490.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(card, 32f, 32f, p); p.shader = null
        // Diagonal light shine sweep
        canvas.save(); canvas.clipRect(card)
        val sx = card.left + ((t * 0.55f) % 1.6f - 0.3f) * card.width()
        p.shader = LinearGradient(sx - 60f, card.top, sx + 60f, card.bottom, Color.TRANSPARENT, 0x33FFFFFF, Shader.TileMode.CLAMP)
        canvas.drawRect(card, p); p.shader = null; canvas.restore()
        sp.color = mood.accentPrimary; sp.strokeWidth = 4f; canvas.drawRoundRect(card, 32f, 32f, sp)

        val phrase = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 2)
            .firstOrNull()?.take(38) ?: slide.text.replace(Regex("""\[[^\]]*]"""), "").trim().take(38)
        ExactLogoResolver.drawResolvedIcon(
            canvas, if (brand.isExplicitBrand) brand else ResolvedIcon(ResolvedIconKind.SEMANTIC_TOPIC, "delivery", "প্রমোশন", false),
            card.centerX(), card.top + card.height() * 0.28f, min(w, h) * 0.20f, tf, drawTileBg = true, t = t
        )
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, phrase, card.left + 24f, card.centerY() - card.height() * 0.04f, card.width() - 48f, card.height() * 0.16f, Color.WHITE, tf, true, Layout.Alignment.ALIGN_CENTER, 2)

        val cta = RectF(card.centerX() - card.width() * 0.32f, card.bottom - card.height() * 0.22f, card.centerX() + card.width() * 0.32f, card.bottom - card.height() * 0.07f)
        p.shader = LinearGradient(cta.left, cta.top, cta.right, cta.bottom, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(cta, cta.height() / 2f, cta.height() / 2f, p); p.shader = null
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, "অর্ডার / বিস্তারিত", cta.left, cta.centerY() - cta.height() * 0.24f, cta.width(), cta.height() * 0.44f, mood.badgeInk, tf, true, Layout.Alignment.ALIGN_CENTER, 1)

        if (showCharacters) {
            val role = FullBodyCharacterRig.findById(slide.characterRoleId.ifBlank { "delivery_rider" })
            FullBodyCharacterRig.drawFullBody(canvas, role, card.right - card.width() * 0.14f, card.bottom - card.height() * 0.20f, card.height() * 0.38f, t, 0.3f, CharacterExpression.HAPPY, false, true, true, CharacterPose.STANDING)
        }
    }

    private fun drawPlayfulCloud(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        p.shader = null; p.color = Color.WHITE
        canvas.drawCircle(cx, cy, r * 0.62f, p)
        canvas.drawCircle(cx - r * 0.55f, cy + r * 0.14f, r * 0.45f, p)
        canvas.drawCircle(cx + r * 0.58f, cy + r * 0.12f, r * 0.48f, p)
    }

    private fun drawStarShape(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        path.reset()
        for (i in 0 until 10) {
            val rad = if (i % 2 == 0) r else r * 0.44f
            val a = i * (PI / 5.0) - PI / 2.0
            val x = cx + (cos(a) * rad).toFloat()
            val y = cy + (sin(a) * rad).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        p.shader = null; p.color = color; canvas.drawPath(path, p)
    }

    private fun drawStarburstBadge(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int, text: String, tf: Typeface, t: Float) {
        canvas.save(); canvas.translate(cx, cy); canvas.rotate(sin(t * 2.5f) * 8f)
        path.reset()
        val pts = 18
        for (i in 0 until pts) {
            val rad = if (i % 2 == 0) r else r * 0.80f
            val a = i * (2.0 * PI / pts)
            val x = (cos(a) * rad).toFloat(); val y = (sin(a) * rad).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close(); p.shader = null; p.color = color; canvas.drawPath(path, p)
        sp.color = 0xFF7F1D1D.toInt(); sp.strokeWidth = 3f; canvas.drawPath(path, sp)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, text, -r * 0.72f, -r * 0.24f, r * 1.44f, r * 0.42f, 0xFF7F1D1D.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
        canvas.restore()
    }
}
