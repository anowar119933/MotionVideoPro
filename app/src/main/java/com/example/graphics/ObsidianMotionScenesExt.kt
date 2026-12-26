package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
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
 * Extended Obsidian Amber-Gold Motion Graphics Scenes (12–22), cloned from the reference video
 * with 100% dynamic text populated from the user's manual audio script.
 */
object ObsidianMotionScenesExt {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val dashP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }
    private val path = Path()
    private val rect = RectF()

    fun drawExtendedScene(
        canvas: Canvas,
        zone: RectF,
        sceneKey: String,
        slide: MotionSlide,
        iconKey: String,
        displayTitle: String,
        phrases: List<String>,
        tf: Typeface,
        pr: Float,
        t: Float,
        brandName: String
    ) {
        when (sceneKey) {
            "design_template_grid" -> drawDesignTemplateGrid(canvas, zone, phrases, tf, pr, t)
            "price_slash_install" -> drawPriceSlashInstall(canvas, zone, displayTitle, slide, tf, pr, t)
            "glyph_tile_wall" -> drawGlyphTileWall(canvas, zone, phrases, tf, pr, t)
            "toolbox_orbit_chips" -> drawToolboxOrbitChips(canvas, zone, phrases, tf, pr, t)
            "device_transfer_wifi" -> drawDeviceTransferWifi(canvas, zone, tf, pr, t)
            "security_scan_alert" -> drawSecurityScanAlert(canvas, zone, displayTitle, phrases, tf, pr, t)
            "checklist_install_all" -> drawChecklistInstallAll(canvas, zone, phrases, tf, pr, t)
            "stat_calc_stairs" -> drawStatCalcStairs(canvas, zone, phrases, tf, pr, t)
            "certificate_resume_card" -> drawCertificateResumeCard(canvas, zone, displayTitle, phrases, tf, pr, t)
            "monetize_cloud_counter" -> drawMonetizeCloudCounter(canvas, zone, phrases, tf, pr, t)
            "orbit_ring_outro" -> drawOrbitRingOutro(canvas, zone, brandName.ifBlank { displayTitle }, phrases, tf, pr, t)
            else -> drawDesignTemplateGrid(canvas, zone, phrases, tf, pr, t)
        }
    }

    // ---- SCENE 12: Multi-Color Gradient Template Grid + Cursor ----
    private fun drawDesignTemplateGrid(canvas: Canvas, zone: RectF, phrases: List<String>, tf: Typeface, pr: Float, t: Float) {
        val cols = 4
        val rows = 2
        val gap = 12f
        val cw = (zone.width() - gap * (cols + 1)) / cols
        val ch = ((zone.height() * 0.62f) - gap * (rows + 1)) / rows
        val top = zone.top + zone.height() * 0.16f
        val gradients = listOf(
            0xFF34D399.toInt() to 0xFF059669.toInt(),
            0xFF60A5FA.toInt() to 0xFF2563EB.toInt(),
            0xFFA78BFA.toInt() to 0xFF7C3AED.toInt(),
            0xFFF472B6.toInt() to 0xFFDB2777.toInt(),
            0xFFFBBF24.toInt() to 0xFFEA580C.toInt(),
            0xFF2DD4BF.toInt() to 0xFF0D9488.toInt(),
            0xFF818CF8.toInt() to 0xFF4F46E5.toInt(),
            0xFFFB7185.toInt() to 0xFFE11D48.toInt()
        )
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val i = r * cols + c
                val enter = ObsidianMotionDeckRenderer.easeOutBack(((pr - i * 0.06f) / 0.24f).coerceIn(0f, 1f))
                val x0 = zone.left + gap + c * (cw + gap)
                val y0 = top + gap + r * (ch + gap)
                canvas.save()
                canvas.scale(enter, enter, x0 + cw * 0.5f, y0 + ch * 0.5f)
                rect.set(x0, y0, x0 + cw, y0 + ch)
                val (g1, g2) = gradients[i % gradients.size]
                p.shader = LinearGradient(x0, y0, x0 + cw, y0 + ch, intArrayOf(g1, g2), null, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(rect, 12f, 12f, p)
                p.shader = null
                p.color = 0xAAFFFFFF.toInt()
                canvas.drawRoundRect(RectF(x0 + 10f, y0 + ch - 18f, x0 + cw - 10f, y0 + ch - 10f), 4f, 4f, p)
                canvas.restore()
            }
        }
        // Animated cursor moving across template tiles
        val cx = zone.left + zone.width() * (0.22f + 0.56f * ((sin(t * 1.4f) + 1f) * 0.5f))
        val cy = top + ch * 0.9f + cos(t * 1.8f) * 18f
        ObsidianToolIconRenderer.drawCursorPointer(canvas, cx, cy, 24f)

        val steps = phrases.ifEmpty { listOf("Poster", "Thumbnail", "Social") }.take(3)
        ObsidianMotionDeckRenderer.drawBottomStepPills(canvas, zone.centerX(), zone.bottom - 18f, steps, tf, pr)
    }

    // ---- SCENE 13: Price Slash ($X → $0 Free) + Browser Bar ----
    private fun drawPriceSlashInstall(canvas: Canvas, zone: RectF, title: String, slide: MotionSlide, tf: Typeface, pr: Float, t: Float) {
        val cx = zone.centerX()
        val cy = zone.centerY() - 10f
        if (pr < 0.55f) {
            rect.set(cx - 120f, cy - 38f, cx + 120f, cy + 38f)
            p.color = ObsidianMotionDeckRenderer.CARD_DARK
            canvas.drawRoundRect(rect, 16f, 16f, p)
            sp.color = ObsidianMotionDeckRenderer.GOLD_BORDER
            sp.strokeWidth = 2f
            canvas.drawRoundRect(rect, 16f, 16f, sp)
            val paidTxt = Regex("\\$[0-9.]+(?:/mo)?|৳[0-9,]+").find(slide.text)?.value ?: "$22.99/mo"
            p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
            p.color = ObsidianMotionDeckRenderer.TEXT_MUTED; p.textSize = 26f
            canvas.drawText(paidTxt, cx - 42f, cy + 9f, p)
            sp.color = ObsidianMotionDeckRenderer.ALERT_RED; sp.strokeWidth = 3.5f
            canvas.drawLine(cx - 98f, cy + 6f, cx + 14f, cy - 10f, sp)
            p.color = ObsidianMotionDeckRenderer.GOLD; p.textSize = 36f
            canvas.drawText("FREE", cx + 68f, cy + 12f, p)
        } else {
            val bw = zone.width() * 0.78f
            val bh = zone.height() * 0.56f
            rect.set(cx - bw * 0.5f, cy - bh * 0.5f, cx + bw * 0.5f, cy + bh * 0.5f)
            p.color = ObsidianMotionDeckRenderer.CARD_DARK
            canvas.drawRoundRect(rect, 14f, 14f, p)
            sp.color = ObsidianMotionDeckRenderer.GOLD_BORDER
            sp.strokeWidth = 2f
            canvas.drawRoundRect(rect, 14f, 14f, sp)
            listOf(0xFFEF4444.toInt(), 0xFFF59E0B.toInt(), 0xFF10B981.toInt()).forEachIndexed { idx, col ->
                p.color = col
                canvas.drawCircle(rect.left + 18f + idx * 14f, rect.top + 16f, 4.5f, p)
            }
            p.color = ObsidianMotionDeckRenderer.TEXT_WHITE; p.textSize = 16f; p.textAlign = Paint.Align.CENTER
            canvas.drawText("${title.take(20)} • Browser Ready", cx, rect.centerY() + 6f, p)
            ObsidianToolIconRenderer.drawCheckBadge(canvas, rect.right - 22f, rect.top + 20f, 12f, ObsidianMotionDeckRenderer.OK_GREEN)
        }
    }

    // ---- SCENE 14: Glyph / Keyword Spotlight Tile Wall ----
    private fun drawGlyphTileWall(canvas: Canvas, zone: RectF, phrases: List<String>, tf: Typeface, pr: Float, t: Float) {
        val cols = 5; val rows = 2; val gap = 10f
        val cw = (zone.width() - gap * (cols + 1)) / cols
        val ch = (zone.height() * 0.56f - gap * (rows + 1)) / rows
        val top = zone.top + zone.height() * 0.22f
        val tokens = phrases.ifEmpty { listOf("Font", "Style", "Bold", "Clean", "Art") }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val i = r * cols + c
                val isCenter = (r == 0 && c == 2) || (i == 2)
                val x0 = zone.left + gap + c * (cw + gap)
                val y0 = top + gap + r * (ch + gap)
                val scale = if (isCenter) 1.0f + 0.14f * ObsidianMotionDeckRenderer.easeOutBack((pr * 1.4f).coerceIn(0f, 1f)) else 1f
                canvas.save()
                canvas.scale(scale, scale, x0 + cw * 0.5f, y0 + ch * 0.5f)
                rect.set(x0, y0, x0 + cw, y0 + ch)
                p.color = if (isCenter) 0xFF2B2110.toInt() else ObsidianMotionDeckRenderer.CARD_DARK
                canvas.drawRoundRect(rect, 12f, 12f, p)
                sp.color = if (isCenter) ObsidianMotionDeckRenderer.GOLD else ObsidianMotionDeckRenderer.GOLD_BORDER
                sp.strokeWidth = if (isCenter) 2.5f else 1f
                canvas.drawRoundRect(rect, 12f, 12f, sp)
                p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
                p.color = if (isCenter) ObsidianMotionDeckRenderer.GOLD else ObsidianMotionDeckRenderer.TEXT_MUTED
                p.textSize = (cw * 0.22f).coerceIn(12f, 20f)
                canvas.drawText(tokens[i % tokens.size].take(8), rect.centerX(), rect.centerY() + 6f, p)
                canvas.restore()
            }
        }
    }

    // ---- SCENE 15: Central Toolbox + Orbiting Format Chips ----
    private fun drawToolboxOrbitChips(canvas: Canvas, zone: RectF, phrases: List<String>, tf: Typeface, pr: Float, t: Float) {
        val cx = zone.centerX()
        val cy = zone.centerY() - 6f
        val bw = 112f; val bh = 74f
        // Blue-gold toolbox
        p.color = 0xFF2563EB.toInt()
        canvas.drawRoundRect(RectF(cx - bw * 0.5f, cy - bh * 0.42f, cx + bw * 0.5f, cy + bh * 0.58f), 14f, 14f, p)
        sp.color = ObsidianMotionDeckRenderer.GOLD; sp.strokeWidth = 5f
        canvas.drawRoundRect(RectF(cx - bw * 0.22f, cy - bh * 0.68f, cx + bw * 0.22f, cy - bh * 0.34f), 8f, 8f, sp)

        val chips = listOf("PDF", "IMG", "VID", "MP3", "DOC", "ZIP", "PNG", "MP4")
        val rx = zone.width() * 0.34f
        val ry = zone.height() * 0.30f
        p.typeface = tf; p.isFakeBoldText = true; p.textSize = 12f; p.textAlign = Paint.Align.CENTER
        chips.forEachIndexed { i, label ->
            val ang = t * 0.7f + i * (2 * PI / chips.size).toFloat()
            val px = cx + cos(ang) * rx
            val py = cy + sin(ang) * ry
            rect.set(px - 28f, py - 14f, px + 28f, py + 14f)
            p.color = ObsidianMotionDeckRenderer.CARD_DARK
            canvas.drawRoundRect(rect, 14f, 14f, p)
            sp.color = ObsidianMotionDeckRenderer.GOLD_BORDER; sp.strokeWidth = 1.2f
            canvas.drawRoundRect(rect, 14f, 14f, sp)
            p.color = ObsidianMotionDeckRenderer.GOLD
            canvas.drawText(label, px, py + 4f, p)
        }
        val steps = phrases.take(3)
        if (steps.isNotEmpty()) {
            ObsidianMotionDeckRenderer.drawBottomStepPills(canvas, cx, zone.bottom - 18f, steps, tf, pr)
        }
    }

    // ---- SCENE 16: Phone ↔ Laptop Wi-Fi Transfer ----
    private fun drawDeviceTransferWifi(canvas: Canvas, zone: RectF, tf: Typeface, pr: Float, t: Float) {
        val leftX = zone.left + zone.width() * 0.22f
        val rightX = zone.right - zone.width() * 0.24f
        val cy = zone.centerY()

        // Phone wireframe
        sp.color = ObsidianMotionDeckRenderer.GOLD; sp.strokeWidth = 3f
        canvas.drawRoundRect(RectF(leftX - 30f, cy - 52f, leftX + 30f, cy + 52f), 10f, 10f, sp)
        // Laptop wireframe
        canvas.drawRoundRect(RectF(rightX - 58f, cy - 38f, rightX + 58f, cy + 32f), 8f, 8f, sp)
        canvas.drawLine(rightX - 72f, cy + 38f, rightX + 72f, cy + 38f, sp)

        // Pulsing concentric Wi-Fi waves between devices
        val midX = (leftX + rightX) * 0.5f
        for (i in 0..2) {
            val waveR = 16f + ((t * 42f + i * 24f) % 72f)
            val alpha = ((1f - waveR / 88f) * 180).toInt().coerceIn(20, 180)
            sp.color = Color.argb(alpha, 242, 190, 84)
            sp.strokeWidth = 2f
            canvas.drawCircle(midX, cy, waveR, sp)
        }
        // Flying file packet moving phone → laptop
        val fly = (pr * 1.4f).coerceIn(0f, 1f)
        val fx = leftX + (rightX - leftX) * fly
        p.color = ObsidianMotionDeckRenderer.GOLD
        canvas.drawRoundRect(RectF(fx - 12f, cy - 15f, fx + 12f, cy + 15f), 4f, 4f, p)
        if (fly > 0.90f) {
            ObsidianToolIconRenderer.drawCheckBadge(canvas, rightX + 46f, cy - 32f, 13f, ObsidianMotionDeckRenderer.OK_GREEN)
        }
    }

    // ---- SCENE 17: Security Lock / Circular Scanner / Alert Rows ----
    private fun drawSecurityScanAlert(canvas: Canvas, zone: RectF, title: String, phrases: List<String>, tf: Typeface, pr: Float, t: Float) {
        val cx = zone.centerX()
        val cardW = zone.width() * 0.78f
        val top = zone.top + zone.height() * 0.14f

        // Top input/status pill
        rect.set(cx - cardW * 0.5f, top, cx + cardW * 0.5f, top + 44f)
        p.color = ObsidianMotionDeckRenderer.CARD_DARK
        canvas.drawRoundRect(rect, 12f, 12f, p)
        sp.color = ObsidianMotionDeckRenderer.GOLD_BORDER; sp.strokeWidth = 1.6f
        canvas.drawRoundRect(rect, 12f, 12f, sp)
        p.typeface = tf; p.isFakeBoldText = true; p.color = ObsidianMotionDeckRenderer.TEXT_WHITE
        p.textAlign = Paint.Align.LEFT; p.textSize = 14f
        canvas.drawText(title.take(28), rect.left + 16f, rect.centerY() + 5f, p)

        // Left circular scan ring
        val ringCx = cx - cardW * 0.24f
        val ringCy = top + 116f
        val ringR = 46f
        sp.color = 0x44C7973C; sp.strokeWidth = 7f
        canvas.drawCircle(ringCx, ringCy, ringR, sp)
        sp.color = if (pr > 0.55f) ObsidianMotionDeckRenderer.ALERT_RED else ObsidianMotionDeckRenderer.GOLD
        rect.set(ringCx - ringR, ringCy - ringR, ringCx + ringR, ringCy + ringR)
        canvas.drawArc(rect, -90f, 360f * pr.coerceIn(0.1f, 1f), false, sp)
        p.textAlign = Paint.Align.CENTER; p.color = ObsidianMotionDeckRenderer.TEXT_WHITE; p.textSize = 14f
        canvas.drawText("${(pr * 100).toInt()}%", ringCx, ringCy + 5f, p)

        // Right warning/alert status rows
        val rightL = cx + 8f
        val rows = phrases.ifEmpty { listOf("Check", "Verify", "Safe") }.take(3)
        rows.forEachIndexed { idx, txt ->
            val ry = top + 78f + idx * 36f
            rect.set(rightL, ry, cx + cardW * 0.5f, ry + 28f)
            p.color = if (idx == 0 && pr > 0.5f) 0xEE2B0E0E.toInt() else ObsidianMotionDeckRenderer.CARD_DARK
            canvas.drawRoundRect(rect, 8f, 8f, p)
            sp.color = if (idx == 0 && pr > 0.5f) ObsidianMotionDeckRenderer.ALERT_RED else ObsidianMotionDeckRenderer.GOLD_BORDER
            sp.strokeWidth = 1.2f
            canvas.drawRoundRect(rect, 8f, 8f, sp)
            p.color = ObsidianMotionDeckRenderer.TEXT_WHITE; p.textAlign = Paint.Align.LEFT; p.textSize = 12f
            canvas.drawText(txt.take(18), rect.left + 12f, rect.centerY() + 4f, p)
        }
    }

    // ---- SCENE 18: Checkbox Matrix + Cursor Click Action Button ----
    private fun drawChecklistInstallAll(canvas: Canvas, zone: RectF, phrases: List<String>, tf: Typeface, pr: Float, t: Float) {
        val cols = 4; val rows = 2; val gap = 14f
        val cw = (zone.width() * 0.78f - gap * (cols - 1)) / cols
        val ch = 58f
        val startX = zone.centerX() - (cw * cols + gap * (cols - 1)) * 0.5f
        val top = zone.top + zone.height() * 0.14f
        val icons = ObsidianToolIconRenderer.ALL_27_ICON_KEYS

        for (i in 0 until cols * rows) {
            val r = i / cols; val c = i % cols
            val x0 = startX + c * (cw + gap)
            val y0 = top + r * (ch + gap)
            rect.set(x0, y0, x0 + cw, y0 + ch)
            p.color = ObsidianMotionDeckRenderer.CARD_DARK
            canvas.drawRoundRect(rect, 10f, 10f, p)
            val checked = pr > (i * 0.08f + 0.08f)
            sp.color = if (checked) ObsidianMotionDeckRenderer.GOLD else ObsidianMotionDeckRenderer.GOLD_BORDER
            sp.strokeWidth = 1.5f
            canvas.drawRoundRect(rect, 10f, 10f, sp)
            ObsidianToolIconRenderer.drawAppIconTile(canvas, icons[i % icons.size], rect.centerX(), rect.centerY(), 34f, tf, drawShadow = false)
            if (checked) {
                ObsidianToolIconRenderer.drawCheckBadge(canvas, x0 + 12f, y0 + 12f, 9f, ObsidianMotionDeckRenderer.GOLD)
            }
        }
        // Bottom glowing action pill
        val btnW = 190f; val btnH = 40f; val by = zone.bottom - 38f
        rect.set(zone.centerX() - btnW * 0.5f, by - btnH * 0.5f, zone.centerX() + btnW * 0.5f, by + btnH * 0.5f)
        p.color = ObsidianMotionDeckRenderer.GOLD
        canvas.drawRoundRect(rect, 20f, 20f, p)
        p.typeface = tf; p.isFakeBoldText = true; p.color = ObsidianMotionDeckRenderer.INK_DARK
        p.textAlign = Paint.Align.CENTER; p.textSize = 14f
        canvas.drawText(phrases.firstOrNull()?.take(18) ?: "Apply All", zone.centerX(), by + 5f, p)
        ObsidianToolIconRenderer.drawCursorPointer(canvas, zone.centerX() + 34f, by + 2f, 20f)
    }

    // ---- SCENE 19: Rising Line+Bar Chart / Step Stairs ----
    private fun drawStatCalcStairs(canvas: Canvas, zone: RectF, phrases: List<String>, tf: Typeface, pr: Float, t: Float) {
        val cx = zone.centerX()
        val bw = zone.width() * 0.76f
        val bh = zone.height() * 0.62f
        val top = zone.top + zone.height() * 0.16f
        rect.set(cx - bw * 0.5f, top, cx + bw * 0.5f, top + bh)
        p.color = ObsidianMotionDeckRenderer.CARD_DARK
        canvas.drawRoundRect(rect, 16f, 16f, p)
        sp.color = ObsidianMotionDeckRenderer.GOLD_BORDER; sp.strokeWidth = 1.6f
        canvas.drawRoundRect(rect, 16f, 16f, sp)

        val bars = 5
        val gap = 14f
        val barW = (bw - gap * (bars + 1)) / bars
        val linePath = Path()
        for (i in 0 until bars) {
            val targetFrac = 0.24f + i * 0.16f
            val grow = ObsidianMotionDeckRenderer.easeOutCubic(((pr - i * 0.08f) / 0.30f).coerceIn(0f, 1f))
            val curH = (bh - 52f) * targetFrac * grow
            val bx = rect.left + gap + i * (barW + gap)
            val by = rect.bottom - 20f
            p.color = 0x55D99E38
            canvas.drawRoundRect(RectF(bx, by - curH, bx + barW, by), 8f, 8f, p)
            sp.color = ObsidianMotionDeckRenderer.GOLD; sp.strokeWidth = 1.4f
            canvas.drawRoundRect(RectF(bx, by - curH, bx + barW, by), 8f, 8f, sp)
            val label = phrases.getOrNull(i)?.take(8) ?: "${i + 1}"
            p.typeface = tf; p.isFakeBoldText = true; p.color = ObsidianMotionDeckRenderer.TEXT_WHITE
            p.textSize = 11f; p.textAlign = Paint.Align.CENTER
            canvas.drawText(label, bx + barW * 0.5f, (by - curH + 18f).coerceAtMost(by - 6f), p)
            if (i == 0) linePath.moveTo(bx + barW * 0.5f, by - curH)
            else linePath.lineTo(bx + barW * 0.5f, by - curH)
        }
        sp.color = ObsidianMotionDeckRenderer.GOLD; sp.strokeWidth = 3.2f
        canvas.drawPath(linePath, sp)
    }

    // ---- SCENE 20: Certificate / Resume Card with Gold Ribbon ----
    private fun drawCertificateResumeCard(canvas: Canvas, zone: RectF, title: String, phrases: List<String>, tf: Typeface, pr: Float, t: Float) {
        val cx = zone.centerX()
        val cy = zone.centerY()
        val cw = (zone.width() * 0.64f).coerceIn(190f, 340f)
        val ch = cw * 0.68f
        val scale = ObsidianMotionDeckRenderer.easeOutBack((pr / 0.28f).coerceIn(0f, 1f))
        canvas.save()
        canvas.scale(scale, scale, cx, cy)
        rect.set(cx - cw * 0.5f, cy - ch * 0.5f, cx + cw * 0.5f, cy + ch * 0.5f)
        p.color = ObsidianMotionDeckRenderer.CARD_CREAM
        canvas.drawRoundRect(rect, 16f, 16f, p)
        sp.color = ObsidianMotionDeckRenderer.GOLD; sp.strokeWidth = 3f
        canvas.drawRoundRect(RectF(rect.left + 8f, rect.top + 8f, rect.right - 8f, rect.bottom - 8f), 12f, 12f, sp)
        p.typeface = tf; p.isFakeBoldText = true; p.color = ObsidianMotionDeckRenderer.INK_DARK
        p.textAlign = Paint.Align.CENTER; p.textSize = (cw * 0.085f).coerceIn(14f, 22f)
        canvas.drawText(title.take(22), cx, rect.top + ch * 0.30f, p)
        p.color = 0x55475569
        canvas.drawRoundRect(RectF(rect.left + 32f, rect.top + ch * 0.44f, rect.right - 32f, rect.top + ch * 0.49f), 3f, 3f, p)
        canvas.drawRoundRect(RectF(rect.left + 52f, rect.top + ch * 0.56f, rect.right - 52f, rect.top + ch * 0.61f), 3f, 3f, p)
        // Gold circular seal
        p.color = ObsidianMotionDeckRenderer.GOLD
        canvas.drawCircle(cx, rect.bottom - ch * 0.22f, ch * 0.12f, p)
        ObsidianToolIconRenderer.drawCheckBadge(canvas, cx, rect.bottom - ch * 0.22f, ch * 0.09f, ObsidianMotionDeckRenderer.GOLD)
        canvas.restore()

        val steps = phrases.take(3)
        if (steps.isNotEmpty()) {
            ObsidianMotionDeckRenderer.drawBottomStepPills(canvas, cx, zone.bottom - 18f, steps, tf, pr)
        }
    }

    // ---- SCENE 21: Cloud Upload → Global Network → Download & Earnings Counters ----
    private fun drawMonetizeCloudCounter(canvas: Canvas, zone: RectF, phrases: List<String>, tf: Typeface, pr: Float, t: Float) {
        val cx = zone.centerX()
        val cy = zone.centerY()
        val cardW = (zone.width() * 0.38f).coerceIn(120f, 190f)
        val cardH = 86f
        val leftCard = RectF(cx - cardW - 14f, cy - cardH * 0.5f, cx - 14f, cy + cardH * 0.5f)
        val rightCard = RectF(cx + 14f, cy - cardH * 0.5f, cx + 14f + cardW, cy + cardH * 0.5f)

        val dlCount = (1 + (pr * 42).toInt())
        val dollar = dlCount * 0.38

        listOf(leftCard to "↓ $dlCount", rightCard to "$${"%.2f".format(dollar)}").forEachIndexed { idx, (rc, value) ->
            p.color = ObsidianMotionDeckRenderer.CARD_DARK
            canvas.drawRoundRect(rc, 14f, 14f, p)
            sp.color = if (idx == 1) ObsidianMotionDeckRenderer.GOLD else ObsidianMotionDeckRenderer.GOLD_BORDER
            sp.strokeWidth = 1.8f
            canvas.drawRoundRect(rc, 14f, 14f, sp)
            p.typeface = tf; p.isFakeBoldText = true
            p.color = if (idx == 1) ObsidianMotionDeckRenderer.GOLD else ObsidianMotionDeckRenderer.TEXT_WHITE
            p.textAlign = Paint.Align.CENTER; p.textSize = 26f
            canvas.drawText(value, rc.centerX(), rc.centerY() + 10f, p)
        }
        // Floating coins rising above right revenue card
        ObsidianToolIconRenderer.drawGoldCoin(canvas, rightCard.centerX(), rightCard.top - 22f - (t * 24f % 20f), 14f, "$", tf)
        val sub = phrases.firstOrNull()?.take(24)
        if (!sub.isNullOrBlank()) {
            p.color = ObsidianMotionDeckRenderer.TEXT_MUTED; p.textSize = 13f
            canvas.drawText(sub, cx, leftCard.bottom + 30f, p)
        }
    }

    // ---- SCENE 22: 3D Orbiting Icon Ring + Save / Subscribe Outro ----
    private fun drawOrbitRingOutro(canvas: Canvas, zone: RectF, brand: String, phrases: List<String>, tf: Typeface, pr: Float, t: Float) {
        val cx = zone.centerX()
        val cy = zone.centerY()
        val rx = zone.width() * 0.40f
        val ry = zone.height() * 0.24f
        val keys = ObsidianToolIconRenderer.ALL_27_ICON_KEYS

        // Draw orbiting ring of all 27 tool icon tiles
        keys.forEachIndexed { i, k ->
            val ang = t * 0.45f + i * (2 * PI / keys.size).toFloat()
            val px = cx + cos(ang) * rx
            val py = cy + sin(ang) * ry
            val depth = (sin(ang) + 1f) * 0.5f // 0=back, 1=front
            val sz = (22f + depth * 24f)
            ObsidianToolIconRenderer.drawAppIconTile(canvas, k, px, py, sz, tf, drawShadow = depth > 0.5f)
        }

        // Center Channel Circle + Subscribe Button Pop
        val coreR = min(zone.width(), zone.height()) * 0.16f
        p.color = 0xFF2563EB.toInt()
        canvas.drawCircle(cx, cy, coreR, p)
        sp.color = ObsidianMotionDeckRenderer.GOLD; sp.strokeWidth = 3f
        canvas.drawCircle(cx, cy, coreR + 6f, sp)
        p.typeface = tf; p.isFakeBoldText = true; p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER; p.textSize = (coreR * 0.42f).coerceIn(13f, 24f)
        val initials = brand.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("").ifBlank { "★" }
        canvas.drawText(initials, cx, cy + p.textSize * 0.34f, p)

        // Subscribed check pill below center circle
        val subY = cy + coreR + 28f
        val isClicked = pr > 0.55f
        rect.set(cx - 72f, subY - 18f, cx + 72f, subY + 18f)
        p.color = if (isClicked) ObsidianMotionDeckRenderer.CARD_DARK else 0xFFDC2626.toInt()
        canvas.drawRoundRect(rect, 18f, 18f, p)
        sp.color = if (isClicked) ObsidianMotionDeckRenderer.GOLD else Color.TRANSPARENT
        sp.strokeWidth = 1.6f
        if (isClicked) canvas.drawRoundRect(rect, 18f, 18f, sp)
        p.color = if (isClicked) ObsidianMotionDeckRenderer.GOLD else Color.WHITE
        p.textSize = 13f
        canvas.drawText(if (isClicked) "✓ Subscribed" else "Subscribe", cx, subY + 5f, p)
    }
}
