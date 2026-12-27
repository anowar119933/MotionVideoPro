package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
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
 * Nebula Prisma 2027 — Scenes 9 to 16 (modular extension of NebulaPrisma2027DeckRenderer).
 */
internal object NebulaPrisma2027ScenesExt {

    private val p get() = NebulaPrisma2027DeckRenderer.p
    private val sp get() = NebulaPrisma2027DeckRenderer.sp
    private val path get() = NebulaPrisma2027DeckRenderer.path
    private val rect get() = NebulaPrisma2027DeckRenderer.rect

    // === SCENE 9: SECURITY SHIELD + HAZARD STRIPES + CONFIDENTIAL DOSSIER ===
    fun drawSecurityDossierScan(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        // Sweeping top/bottom hazard warning stripes
        val stripeH = 18f
        p.shader = null
        val offset = ((t * 48f) % 36f)
        for (yOff in listOf(area.top, area.bottom - stripeH)) {
            canvas.save()
            canvas.clipRect(area.left, yOff, area.right, yOff + stripeH)
            p.color = NebulaPrisma2027DeckRenderer.withAlpha(mood.accentPrimary, 0.22f)
            canvas.drawRect(area.left, yOff, area.right, yOff + stripeH, p)
            p.color = NebulaPrisma2027DeckRenderer.withAlpha(mood.accentSecondary, 0.72f)
            var sx = area.left - 40f + offset
            while (sx < area.right + 40f) {
                path.reset(); path.moveTo(sx, yOff + stripeH); path.lineTo(sx + 14f, yOff + stripeH); path.lineTo(sx + 26f, yOff); path.lineTo(sx + 12f, yOff); path.close()
                canvas.drawPath(path, p); sx += 36f
            }
            canvas.restore()
        }

        // Left: Rotating Shield + Exact Brand Logo & Step Number
        val shieldCx = area.left + w * 0.25f; val shieldCy = area.centerY()
        val ringR = min(w, h) * 0.20f
        sp.shader = null; sp.color = NebulaPrisma2027DeckRenderer.withAlpha(mood.accentPrimary, 0.55f); sp.strokeWidth = 5f
        canvas.drawArc(RectF(shieldCx - ringR, shieldCy - ringR, shieldCx + ringR, shieldCy + ringR), t * 90f, 240f, false, sp)
        NebulaPrisma2027DeckRenderer.drawLogoWithNumberLockup(canvas, shieldCx, shieldCy, ringR * 1.1f, brand, exactStep, mood, tf, t)

        // Right: Sliding Confidential Dossier Folder Card
        val slideIn = NebulaPrisma2027DeckRenderer.easeOutBack((prog / 0.34f).coerceIn(0f, 1f))
        val docW = w * 0.50f; val docH = h * 0.68f
        val doc = RectF(area.right - docW * slideIn - w * 0.02f, area.centerY() - docH / 2f, area.right - w * 0.02f + docW * (1f - slideIn), area.centerY() + docH / 2f)
        NebulaPrisma2027DeckRenderer.drawPrismaGlassCard(canvas, doc, mood, radius = 26f, activePulse = 0.85f, t = t)
        val phrases = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 3)
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, "CASE FILE • ${exactStep.ifBlank { "!" }}", doc.left + 20f, doc.top + 18f, doc.width() - 40f, docH * 0.08f, mood.accentPrimary, tf, true, maxLines = 1)
        phrases.forEachIndexed { idx, txt ->
            val ry = doc.top + docH * 0.24f + idx * docH * 0.17f
            p.color = 0x55FFFFFF; canvas.drawRoundRect(RectF(doc.left + 20f, ry, doc.right - 20f, ry + docH * 0.12f), 12f, 12f, p)
            NebulaPrisma2027DeckRenderer.drawStaticText(canvas, "🔒 ${txt.take(24)}", doc.left + 30f, ry + docH * 0.025f, doc.width() - 60f, docH * 0.075f, 0xFFF8FAFC.toInt(), tf, true, maxLines = 1)
        }
        // Angled Rubber Stamp slam
        if (prog > 0.45f) {
            val stampPop = NebulaPrisma2027DeckRenderer.easeOutBack(((prog - 0.45f) / 0.22f).coerceIn(0f, 1f))
            canvas.save()
            canvas.translate(doc.centerX(), doc.bottom - docH * 0.16f)
            canvas.rotate(-12f)
            canvas.scale(1.6f - 0.6f * stampPop, 1.6f - 0.6f * stampPop)
            val sb = RectF(-docW * 0.34f, -26f, docW * 0.34f, 26f)
            sp.color = mood.accentPrimary; sp.strokeWidth = 4f
            canvas.drawRoundRect(sb, 10f, 10f, sp)
            NebulaPrisma2027DeckRenderer.drawStaticText(canvas, "সতর্কতা / ALERT", sb.left, -14f, sb.width(), 24f, mood.accentPrimary, tf, true, Layout.Alignment.ALIGN_CENTER, 1)
            canvas.restore()
        }
    }

    // === SCENE 10: EXPLICIT SECONDS TIMER (NO HARDCODED 'HOOK' OR FAKE '60s'!) ===
    private val explicitSecondsRegex = Regex(
        """([0-9০-৯]{1,3}|এক|দুই|তিন|চার|পাঁচ|দশ|পনেরো|বিশ|ত্রিশ|পঁয়তাল্লিশ|ষাট)\s*(?:সেকেন্ডে|সেকেন্ড|sec|secs|second|seconds)""",
        RegexOption.IGNORE_CASE
    )

    private fun parseExplicitSecondsOrNull(text: String): Int? {
        val m = explicitSecondsRegex.find(text) ?: return null
        val tok = m.groupValues[1].trim().lowercase()
        val mapped = when (tok) {
            "এক" -> 1
            "দুই" -> 2
            "তিন" -> 3
            "চার" -> 4
            "পাঁচ" -> 5
            "দশ" -> 10
            "পনেরো" -> 15
            "বিশ" -> 20
            "ত্রিশ" -> 30
            "পঁয়তাল্লিশ" -> 45
            "ষাট" -> 60
            else -> ScriptNumberExtractor.toEnglishDigits(tok).toIntOrNull()
        }
        return mapped?.coerceIn(1, 300)
    }

    fun drawStopwatchHookTimer(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val explicitSec = parseExplicitSecondsOrNull(slide.text)
        val phrases = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 2)
        val scriptHeadline = phrases.firstOrNull()?.take(36)
            ?: slide.text.replace(Regex("""\[[^\]]*]"""), "").trim().take(36)

        if (explicitSec != null) {
            val dialR = min(w, h) * 0.28f
            val dcx = area.left + w * 0.30f; val dcy = area.centerY()

            // Stopwatch crown
            p.shader = null; p.color = mood.accentPrimary
            canvas.drawRoundRect(RectF(dcx - dialR * 0.22f, dcy - dialR * 1.24f, dcx + dialR * 0.22f, dcy - dialR * 0.96f), 8f, 8f, p)
            // Dial body
            p.color = 0xEE0B1430.toInt(); canvas.drawCircle(dcx, dcy, dialR, p)
            sp.color = 0x33FFFFFF; sp.strokeWidth = 10f; canvas.drawCircle(dcx, dcy, dialR * 0.86f, sp)
            val curSec = (explicitSec * prog).toInt().coerceIn(0, explicitSec)
            val sweep = (prog * 360f).coerceIn(10f, 360f)
            sp.shader = LinearGradient(dcx - dialR, dcy - dialR, dcx + dialR, dcy + dialR, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
            sp.strokeWidth = 12f
            canvas.drawArc(RectF(dcx - dialR * 0.86f, dcy - dialR * 0.86f, dcx + dialR * 0.86f, dcy + dialR * 0.86f), -90f, sweep, false, sp)
            sp.shader = null
            val ang = (-90f + sweep) * (PI / 180.0)
            sp.color = Color.WHITE; sp.strokeWidth = 5f
            canvas.drawLine(dcx, dcy, dcx + (cos(ang) * dialR * 0.7f).toFloat(), dcy + (sin(ang) * dialR * 0.7f).toFloat(), sp)
            p.color = mood.accentSecondary; canvas.drawCircle(dcx, dcy, 10f, p)

            val rCard = RectF(area.left + w * 0.54f, area.centerY() - h * 0.30f, area.right - w * 0.04f, area.centerY() + h * 0.30f)
            NebulaPrisma2027DeckRenderer.drawPrismaGlassCard(canvas, rCard, mood, radius = 26f, activePulse = 0.8f, t = t)
            val mins = curSec / 60
            val secs = curSec % 60
            val timeLbl = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
            NebulaPrisma2027DeckRenderer.drawStaticText(canvas, ScriptNumberExtractor.toBengaliDigits(timeLbl), rCard.left + 16f, rCard.top + rCard.height() * 0.14f, rCard.width() - 32f, rCard.height() * 0.28f, mood.accentPrimary, tf, true, Layout.Alignment.ALIGN_CENTER, 1)
            NebulaPrisma2027DeckRenderer.drawStaticText(canvas, scriptHeadline, rCard.left + 18f, rCard.centerY() + 6f, rCard.width() - 36f, rCard.height() * 0.15f, 0xFFF8FAFC.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 2)
        } else {
            // No explicit seconds spoken — show the spoken script cleanly with brand/topic icon (zero fake timer/HOOK!)
            val cardW = w * 0.86f; val cardH = h * 0.58f
            val card = RectF(area.centerX() - cardW / 2f, area.centerY() - cardH / 2f, area.centerX() + cardW / 2f, area.centerY() + cardH / 2f)
            NebulaPrisma2027DeckRenderer.drawPrismaGlassCard(canvas, card, mood, radius = 30f, activePulse = 0.7f, t = t)
            NebulaPrisma2027DeckRenderer.drawLogoWithNumberLockup(canvas, card.centerX(), card.top + cardH * 0.30f, min(cardW, cardH) * 0.34f, brand, exactStep, mood, tf, t)
            NebulaPrisma2027DeckRenderer.drawStaticText(canvas, scriptHeadline, card.left + 24f, card.centerY() + cardH * 0.06f, cardW - 48f, cardH * 0.16f, 0xFFF8FAFC.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 2)
        }
        NebulaPrisma2027DeckRenderer.drawLogoWithNumberLockup(canvas, area.right - w * 0.10f, area.top + h * 0.11f, min(w, h) * 0.13f, brand, exactStep, mood, tf, t)
    }

    // === SCENE 11: 3-ROW FORMULA & CHECKLIST CARDS ===
    fun drawChecklistFormulaCards(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val phrases = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 3)
            .ifEmpty { listOf("আমি কে?", "কী চাই?", "কেমন করে চাই?") }
        val rowH = h * 0.20f; val gap = h * 0.045f
        val startY = area.centerY() - ((phrases.size * rowH + (phrases.size - 1) * gap) / 2f) + h * 0.04f
        phrases.forEachIndexed { idx, txt ->
            val localP = NebulaPrisma2027DeckRenderer.easeOutBack(((prog - idx * 0.20f) / 0.26f).coerceIn(0f, 1f))
            val card = RectF(area.left + w * 0.05f - (1f - localP) * 90f, startY + idx * (rowH + gap), area.right - w * 0.05f - (1f - localP) * 90f, startY + idx * (rowH + gap) + rowH)
            NebulaPrisma2027DeckRenderer.drawPrismaGlassCard(canvas, card, mood, radius = 24f, activePulse = if (localP >= 0.9f) 0.7f else 0.1f, t = t)
            // Number dot on left
            val dr = rowH * 0.30f
            p.shader = LinearGradient(card.left, card.top, card.left + dr * 2f, card.bottom, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
            canvas.drawCircle(card.left + dr + 20f, card.centerY(), dr, p); p.shader = null
            NebulaPrisma2027DeckRenderer.drawStaticText(canvas, ScriptNumberExtractor.toBengaliDigits((idx + 1).toString()), card.left + 20f, card.centerY() - dr * 0.6f, dr * 2f, dr * 1.05f, mood.badgeInk, tf, true, Layout.Alignment.ALIGN_CENTER, 1)
            // Phrase text
            NebulaPrisma2027DeckRenderer.drawStaticText(canvas, txt.take(36), card.left + dr * 2f + 40f, card.centerY() - rowH * 0.22f, card.width() - dr * 4f - 64f, rowH * 0.30f, 0xFFF8FAFC.toInt(), tf, true, maxLines = 2)
            // Checkmark badge right
            if (prog > 0.22f + idx * 0.22f) {
                p.color = mood.accentSecondary
                canvas.drawCircle(card.right - dr - 20f, card.centerY(), dr * 0.88f, p)
                sp.color = mood.badgeInk; sp.strokeWidth = 4f
                val cx = card.right - dr - 20f; val cy = card.centerY()
                canvas.drawLine(cx - 10f, cy, cx - 2f, cy + 8f, sp)
                canvas.drawLine(cx - 2f, cy + 8f, cx + 12f, cy - 8f, sp)
            }
        }
        NebulaPrisma2027DeckRenderer.drawLogoWithNumberLockup(canvas, area.centerX(), area.top + h * 0.08f, min(w, h) * 0.13f, brand, exactStep, mood, tf, t)
    }

    // === SCENE 12: VERTICAL & HORIZONTAL RACE BARS ===
    fun drawComparisonRaceBars(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val nums = Aurora2027MotionCatalog.extractDynamicNumbers(slide.text, maxCount = 3)
        val phrases = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 3)
        val values = listOf(0.32f, 0.62f, 0.96f)
        val colors = listOf(mood.accentSecondary, mood.accentPrimary, 0xFFFFC845.toInt())
        val baseY = area.bottom - h * 0.12f
        val maxH = h * 0.62f
        val bw = w * 0.20f
        val gap = w * 0.07f
        val startX = area.centerX() - (bw * 3 + gap * 2) / 2f
        for (i in 0 until 3) {
            val anim = NebulaPrisma2027DeckRenderer.easeOutCubic(((prog - i * 0.12f) / 0.50f).coerceIn(0f, 1f))
            val bh = maxH * values[i] * anim
            val bx = startX + i * (bw + gap)
            rect.set(bx, baseY - bh.coerceAtLeast(8f), bx + bw, baseY)
            p.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, colors[i], NebulaPrisma2027DeckRenderer.withAlpha(colors[i], 0.45f), Shader.TileMode.CLAMP)
            canvas.drawRoundRect(rect, 20f, 20f, p); p.shader = null
            NebulaPrisma2027DeckRenderer.drawStaticText(canvas, nums.getOrElse(i) { "${ScriptNumberExtractor.toBengaliDigits(((i + 1) * 30).toString())}%" }, bx, rect.top - 36f, bw, 28f, colors[i], tf, true, Layout.Alignment.ALIGN_CENTER, 1)
            NebulaPrisma2027DeckRenderer.drawStaticText(canvas, phrases.getOrElse(i) { "ধাপ ${ScriptNumberExtractor.toBengaliDigits((i + 1).toString())}" }.take(14), bx - 10f, baseY + 12f, bw + 20f, 22f, 0xFFE2E8F0.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
        }
        sp.color = 0x55FFFFFF; sp.strokeWidth = 3f
        canvas.drawLine(area.left + w * 0.06f, baseY, area.right - w * 0.06f, baseY, sp)
        NebulaPrisma2027DeckRenderer.drawLogoWithNumberLockup(canvas, area.right - w * 0.12f, area.top + h * 0.12f, min(w, h) * 0.14f, brand, exactStep, mood, tf, t)
    }

    // === SCENE 13: ENERGY HUB-SPOKE NETWORK ===
    fun drawNetworkHubCards(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface, showCharacters: Boolean
    ) {
        val cx = area.centerX(); val cy = area.centerY()
        val rx = area.width() * 0.34f; val ry = area.height() * 0.32f
        val nodeCount = 6
        val lineP = NebulaPrisma2027DeckRenderer.easeOutCubic((prog / 0.45f).coerceIn(0f, 1f))
        val labels = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 6)
        for (i in 0 until nodeCount) {
            val ang = (i * 2.0 * PI / nodeCount) - PI / 2.0 + sin(t * 0.5f) * 0.04f
            val nx = cx + (cos(ang) * rx).toFloat()
            val ny = cy + (sin(ang) * ry).toFloat()
            val ex = cx + (nx - cx) * lineP
            val ey = cy + (ny - cy) * lineP
            sp.shader = LinearGradient(cx, cy, ex, ey, mood.accentPrimary, mood.accentSecondary, Shader.TileMode.CLAMP)
            sp.strokeWidth = 4f
            canvas.drawLine(cx, cy, ex, ey, sp); sp.shader = null
            if (prog > 0.25f) {
                val nr = min(area.width(), area.height()) * 0.088f
                p.color = 0xEE0F1B3D.toInt(); canvas.drawCircle(nx, ny, nr, p)
                sp.color = if (i % 2 == 0) mood.accentPrimary else mood.accentSecondary; sp.strokeWidth = 3f
                canvas.drawCircle(nx, ny, nr, sp)
                NebulaPrisma2027DeckRenderer.drawStaticText(canvas, labels.getOrElse(i) { "${ScriptNumberExtractor.toBengaliDigits((i + 1).toString())}" }.take(8), nx - nr, ny - nr * 0.38f, nr * 2f, nr * 0.48f, 0xFFF8FAFC.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)
            }
        }
        NebulaPrisma2027DeckRenderer.drawLogoWithNumberLockup(canvas, cx, cy, min(area.width(), area.height()) * 0.24f, brand, exactStep, mood, tf, t)
        if (showCharacters) {
            val roleSpec = FullBodyCharacterRig.findById(slide.characterRoleId.ifBlank { "cashflow_host" })
            FullBodyCharacterRig.drawFullBody(
                canvas = canvas,
                spec = roleSpec,
                cx = area.left + area.width() * 0.12f,
                cy = area.bottom - area.height() * 0.13f,
                totalHeight = area.height() * 0.24f,
                t = t,
                beat = 0.2f,
                expression = CharacterExpression.HAPPY,
                isWalking = false,
                isSpeaking = true,
                raisedGreetingHand = false,
                pose = CharacterPose.STANDING
            )
        }
    }

    // === SCENE 14: CROWD FILTER SPOTLIGHT ===
    fun drawCrowdFilterSpotlight(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val cols = 5; val rows = 2
        val cw = (area.width() * 0.86f) / cols
        val ch = (area.height() * 0.62f) / rows
        val startX = area.left + area.width() * 0.07f; val startY = area.centerY() - area.height() * 0.24f
        val winners = setOf(2, 6, 8)
        for (r in 0 until rows) for (c in 0 until cols) {
            val idx = r * cols + c
            val px = startX + c * cw + cw / 2f
            val py = startY + r * ch + ch / 2f
            val isWinner = idx in winners
            val fade = if (isWinner) 1f else (1f - prog * 0.72f).coerceAtLeast(0.24f)
            val rad = min(cw, ch) * 0.26f
            if (isWinner && prog > 0.4f) {
                p.shader = null; p.color = NebulaPrisma2027DeckRenderer.withAlpha(mood.accentPrimary, 0.30f)
                canvas.drawCircle(px, py, rad * 1.65f, p)
            }
            p.color = NebulaPrisma2027DeckRenderer.withAlpha(if (isWinner) mood.accentSecondary else 0xFF94A3B8.toInt(), fade)
            canvas.drawCircle(px, py - rad * 0.55f, rad * 0.58f, p)
            canvas.drawRoundRect(RectF(px - rad * 0.88f, py + rad * 0.08f, px + rad * 0.88f, py + rad * 1.15f), rad * 0.6f, rad * 0.6f, p)
        }
        NebulaPrisma2027DeckRenderer.drawLogoWithNumberLockup(canvas, area.centerX(), area.top + area.height() * 0.10f, min(area.width(), area.height()) * 0.14f, brand, exactStep, mood, tf, t)
    }

    // === SCENE 15: PINNED STORYBOARD CARDS CONNECTED BY THREAD ===
    fun drawPinnedStoryboardFan(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface
    ) {
        val w = area.width(); val h = area.height()
        val phrases = Aurora2027MotionCatalog.extractBulletPhrases(slide.text, maxCount = 3)
            .ifEmpty { listOf("দৃশ্য ১", "দৃশ্য ২", "দৃশ্য ৩") }
        val cardW = w * 0.27f; val cardH = h * 0.52f
        val xs = listOf(area.left + w * 0.17f, area.centerX(), area.right - w * 0.17f)
        val rots = listOf(-6f, 0f, 6f)
        // Connecting glowing string
        path.reset(); path.moveTo(xs[0], area.centerY() - cardH * 0.42f)
        path.quadTo(xs[1], area.centerY() - cardH * 0.18f, xs[2], area.centerY() - cardH * 0.42f)
        sp.color = mood.accentPrimary; sp.strokeWidth = 4f; canvas.drawPath(path, sp)

        for (i in 0 until 3) {
            val pop = NebulaPrisma2027DeckRenderer.easeOutBack(((prog - i * 0.15f) / 0.28f).coerceIn(0f, 1f))
            canvas.save()
            canvas.translate(xs[i], area.centerY() + (1f - pop) * 40f)
            canvas.rotate(rots[i])
            val cRect = RectF(-cardW / 2f, -cardH / 2f, cardW / 2f, cardH / 2f)
            NebulaPrisma2027DeckRenderer.drawPrismaGlassCard(canvas, cRect, mood, radius = 22f, activePulse = 0.5f, t = t)
            // Pin dot
            p.color = mood.accentSecondary; canvas.drawCircle(0f, -cardH * 0.42f, 10f, p)
            // Card badge number
            NebulaPrisma2027DeckRenderer.drawStaticText(canvas, "দৃশ্য ${ScriptNumberExtractor.toBengaliDigits((i + 1).toString())}", cRect.left + 10f, -cardH * 0.25f, cardW - 20f, cardH * 0.10f, mood.accentPrimary, tf, true, Layout.Alignment.ALIGN_CENTER, 1)
            NebulaPrisma2027DeckRenderer.drawStaticText(canvas, phrases.getOrElse(i) { "..." }.take(22), cRect.left + 12f, -cardH * 0.04f, cardW - 24f, cardH * 0.11f, 0xFFF8FAFC.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 3)
            canvas.restore()
        }
        NebulaPrisma2027DeckRenderer.drawLogoWithNumberLockup(canvas, area.centerX(), area.top + h * 0.10f, min(w, h) * 0.13f, brand, exactStep, mood, tf, t)
    }

    // === SCENE 16: ANIMATED FOLLOW / SUBSCRIBE / SAVE CTA + CURSOR ===
    fun drawFollowCtaCursor(
        canvas: Canvas, area: RectF, slide: MotionSlide, mood: PrismaColorMood,
        brand: ResolvedIcon, exactStep: String, prog: Float, t: Float, tf: Typeface, showCharacters: Boolean
    ) {
        val w = area.width(); val h = area.height()
        val cardW = w * 0.80f; val cardH = h * 0.62f
        val card = RectF(area.centerX() - cardW / 2f, area.centerY() - cardH / 2f, area.centerX() + cardW / 2f, area.centerY() + cardH / 2f)
        NebulaPrisma2027DeckRenderer.drawPrismaGlassCard(canvas, card, mood, radius = 32f, activePulse = 0.9f, t = t)

        // Exact social platform logo (Facebook/YouTube/etc. — strictly matching script!)
        NebulaPrisma2027DeckRenderer.drawLogoWithNumberLockup(canvas, card.centerX(), card.top + cardH * 0.28f, min(cardW, cardH) * 0.34f, brand, exactStep, mood, tf, t)
        val ctaHeading = if (brand.isExplicitBrand) brand.displayName else "সাথেই থাকুন!"
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, ctaHeading, card.left + 20f, card.top + cardH * 0.49f, cardW - 40f, cardH * 0.12f, 0xFFF8FAFC.toInt(), tf, true, Layout.Alignment.ALIGN_CENTER, 1)

        // Follow → Following morph button
        val clicked = prog > 0.54f
        val btnW = cardW * 0.64f; val btnH = cardH * 0.20f
        val btn = RectF(card.centerX() - btnW / 2f, card.bottom - btnH - cardH * 0.10f, card.centerX() + btnW / 2f, card.bottom - cardH * 0.10f)
        p.shader = LinearGradient(btn.left, btn.top, btn.right, btn.bottom,
            if (clicked) 0xFF10F5A0.toInt() else mood.accentPrimary,
            if (clicked) 0xFF00D4FF.toInt() else mood.accentSecondary, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(btn, btnH * 0.5f, btnH * 0.5f, p); p.shader = null
        val btnText = if (clicked) "✓ ফলো করছেন" else "+ ফলো করুন"
        NebulaPrisma2027DeckRenderer.drawStaticText(canvas, btnText, btn.left, btn.centerY() - btnH * 0.25f, btnW, btnH * 0.38f, mood.badgeInk, tf, true, Layout.Alignment.ALIGN_CENTER, 1)

        val curP = NebulaPrisma2027DeckRenderer.easeOutCubic((prog / 0.50f).coerceIn(0f, 1f))
        val cx = card.right - 20f - (card.right - 20f - (btn.centerX() + btnW * 0.24f)) * curP
        val cy = card.top + 30f + (btn.centerY() - (card.top + 30f)) * curP
        NebulaPrisma2027DeckRenderer.drawAnimatedCursor(canvas, cx, cy, min(w, h) * 0.065f, prog in 0.51f..0.63f, ((prog - 0.51f) / 0.25f).coerceIn(0f, 1f), mood)

        if (showCharacters) {
            val roleSpec = FullBodyCharacterRig.findById(slide.characterRoleId.ifBlank { "cashflow_host" })
            FullBodyCharacterRig.drawFullBody(
                canvas = canvas,
                spec = roleSpec,
                cx = area.left + w * 0.11f,
                cy = area.bottom - h * 0.14f,
                totalHeight = h * 0.28f,
                t = t,
                beat = 0.3f,
                expression = CharacterExpression.HAPPY,
                isWalking = false,
                isSpeaking = true,
                raisedGreetingHand = true,
                pose = CharacterPose.STANDING
            )
        }
    }
}
