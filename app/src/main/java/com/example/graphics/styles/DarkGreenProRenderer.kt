package com.example.graphics.styles

import android.content.Context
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
import com.example.data.AppScreenshotManager
import com.example.data.MotionSlide
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * Style 4: darkgreen_pro
 * Deep forest dark green (#061C14) with bottom olive glow, chart-lime (#D4E021) & coral (#FF6B57) accents,
 * top dashed progress bar, crisp white ExtraBold title with yellow keyword,
 * 3D tilted cards, phone mockup (strictly gated by promoteApp), live audio waveform,
 * checkmark option boxes, animated ratio counter (১/১০, ২/১০...), lighting person icon grid,
 * growing chart bars, and smooth inner content crossfade.
 */
object DarkGreenProRenderer {

    private val BG_DARK = Color.parseColor("#061C14")
    private val OLIVE_GLOW = Color.parseColor("#5C6B14")
    private val LIME = Color.parseColor("#D4E021")
    private val CORAL = Color.parseColor("#FF6B57")
    private val CARD_BG = Color.parseColor("#0D2B20")
    private val CARD_STROKE = Color.parseColor("#23503C")
    private val OFF_WHITE = Color.parseColor("#F1F5F2")

    fun render(
        canvas: Canvas,
        context: Context,
        width: Float,
        height: Float,
        slide: MotionSlide,
        totalSlides: Int,
        progress: Float,
        t: Float,
        tf: Typeface,
        beat: Float,
        promoteApp: Boolean
    ) {
        val isPortrait = height > width * 1.05f
        val unit = min(width, height)
        val isAlert = NewStyleKit.hasNegation(slide.text)
        val accent = if (isAlert) CORAL else LIME

        // Deep forest green base + warm olive glow rising softly from bottom
        canvas.drawColor(BG_DARK)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width * 0.5f,
                height * 1.05f,
                width * 0.85f,
                NewStyleKit.withAlpha(if (isAlert) CORAL else OLIVE_GLOW, 118),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width, height, glowPaint)

        // Top dashed progress bar
        val sidePad = width * 0.065f
        val topY = height * if (isPortrait) 0.055f else 0.065f
        drawDashedProgressBar(canvas, slide.index, totalSlides.coerceAtLeast(1), sidePad, topY, width - sidePad * 2f, accent)

        // Big ExtraBold white title with yellow-lime (or coral) key word
        val titleTop = topY + height * 0.048f
        val titleW = if (isPortrait) width - sidePad * 2f else width * 0.44f
        val titleSize = (unit * if (isPortrait) 0.072f else 0.066f).coerceIn(25f, 66f)
        val title = NewStyleKit.resolveSmartTitle(slide)
        val titleH = NewStyleKit.drawBlurRevealTitle(
            canvas = canvas,
            title = title,
            slide = slide,
            x = sidePad,
            y = titleTop,
            maxWidth = titleW,
            textSize = titleSize,
            baseColor = OFF_WHITE,
            accentColor = accent,
            tf = tf,
            progress = progress,
            align = if (isPortrait) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL
        )

        // Primary pro dashboard module (smooth crossfade inside card)
        val moduleRect = if (isPortrait) {
            RectF(sidePad, titleTop + titleH + unit * 0.05f, width - sidePad, height * 0.78f)
        } else {
            RectF(width * 0.53f, height * 0.16f, width - sidePad, height * 0.80f)
        }
        val innerFade = NewStyleKit.easeInOutCubic((progress / 0.25f).coerceIn(0f, 1f))
        val moduleMode = chooseModuleMode(slide)

        canvas.saveLayerAlpha(moduleRect, (255 * innerFade).toInt())
        when (moduleMode) {
            0 -> drawPeopleRatioModule(canvas, slide, moduleRect, accent, tf, unit, progress)
            1 -> drawWaveformAndChecksModule(canvas, slide, moduleRect, accent, tf, unit, progress, t, beat)
            2 -> drawGrowthChartModule(canvas, slide, moduleRect, accent, tf, unit, progress)
            else -> drawTiltedPhoneOrCardModule(canvas, context, slide, moduleRect, accent, tf, unit, progress, t, promoteApp)
        }
        canvas.restore()

        // Bottom dark-emerald subtitle pill with lime-yellow active spoken word
        NewStyleKit.drawActiveWordSubtitle(
            canvas = canvas,
            text = slide.text,
            w = width,
            h = height,
            progress = progress,
            tf = tf,
            pillColor = Color.argb(232, 8, 28, 20),
            baseTextColor = OFF_WHITE,
            activeWordColor = LIME,
            borderColor = NewStyleKit.withAlpha(accent, 140),
            bottomMarginRatio = if (isPortrait) 0.065f else 0.050f
        )
    }

    private fun chooseModuleMode(slide: MotionSlide): Int {
        val lower = slide.text.lowercase()
        return when {
            lower.contains("/") || lower.contains("জন") || lower.contains("ratio") || (NewStyleKit.extractIntValue(slide.text) in 1..10) -> 0
            lower.contains("চার্ট") || lower.contains("গ্রোথ") || lower.contains("বাড়") || lower.contains("%") || lower.contains("chart") -> 2
            lower.contains("ভয়েস") || lower.contains("অডিও") || lower.contains("শব্দ") || lower.contains("টিক") || lower.contains("voice") -> 1
            slide.promoImages.isNotEmpty() -> 3
            else -> slide.index % 4
        }
    }

    private fun drawDashedProgressBar(canvas: Canvas, index: Int, total: Int, x: Float, y: Float, w: Float, accent: Int) {
        val segments = total.coerceIn(3, 12)
        val activeSeg = (index % segments)
        val gap = 8f
        val segW = (w - gap * (segments - 1)) / segments
        val h = 7f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until segments) {
            val sx = x + i * (segW + gap)
            p.color = if (i <= activeSeg) accent else Color.argb(65, 212, 224, 33)
            canvas.drawRoundRect(RectF(sx, y, sx + segW, y + h), 4f, 4f, p)
        }
    }

    private fun drawCardShell(canvas: Canvas, rect: RectF, accent: Int) {
        canvas.drawRoundRect(rect, 26f, 26f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = CARD_BG })
        canvas.drawRoundRect(rect, 26f, 26f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = NewStyleKit.withAlpha(accent, 90)
            style = Paint.Style.STROKE
            strokeWidth = 2.4f
        })
    }

    private fun drawPeopleRatioModule(
        canvas: Canvas,
        slide: MotionSlide,
        rect: RectF,
        accent: Int,
        tf: Typeface,
        unit: Float,
        progress: Float
    ) {
        drawCardShell(canvas, rect, accent)
        val targetCount = (NewStyleKit.extractIntValue(slide.text) ?: 7).coerceIn(1, 10)
        val animCount = (NewStyleKit.easeOutCubic(((progress - 0.08f) / 0.45f).coerceIn(0f, 1f)) * targetCount).toInt().coerceIn(0, targetCount)

        // 2 rows x 5 columns of stylized person silhouettes
        val cols = 5
        val cellW = (rect.width() * 0.80f) / cols
        val startX = rect.centerX() - (cellW * cols) * 0.5f + cellW * 0.5f
        val row1Y = rect.top + rect.height() * 0.30f
        val row2Y = rect.top + rect.height() * 0.50f
        val iconR = (min(cellW, rect.height() * 0.16f) * 0.24f).coerceIn(8f, 20f)

        for (i in 0 until 10) {
            val col = i % cols
            val row = i / cols
            val cx = startX + col * cellW
            val cy = if (row == 0) row1Y else row2Y
            val lit = i < animCount
            val colFill = if (lit) accent else Color.argb(65, 241, 245, 242)
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colFill }
            canvas.drawCircle(cx, cy - iconR * 0.7f, iconR * 0.55f, p)
            canvas.drawArc(
                RectF(cx - iconR * 0.92f, cy - iconR * 0.05f, cx + iconR * 0.92f, cy + iconR * 1.45f),
                180f, 180f, true, p
            )
        }

        // Big animated ratio counter (১/১০, ২/১০...)
        val ratioText = "${NewStyleKit.toBengaliDigits(animCount)}/১০"
        val rp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (unit * 0.095f).coerceIn(36f, 88f)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(ratioText, rect.centerX(), rect.bottom - rect.height() * 0.16f, rp)
    }

    private fun drawWaveformAndChecksModule(
        canvas: Canvas,
        slide: MotionSlide,
        rect: RectF,
        accent: Int,
        tf: Typeface,
        unit: Float,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        drawCardShell(canvas, rect, accent)
        // Live audio waveform bars at top
        val waveTop = rect.top + rect.height() * 0.14f
        val waveH = rect.height() * 0.22f
        val bars = 18
        val barAreaW = rect.width() * 0.80f
        val barStep = barAreaW / bars
        val startX = rect.centerX() - barAreaW * 0.5f
        val bp = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until bars) {
            val energy = (0.30f + abs(sin(t * 5.2f + i * 0.7f)) * 0.55f + beat * 0.4f).coerceIn(0.18f, 1f)
            val bh = waveH * energy
            bp.color = if (i % 3 == 0) accent else NewStyleKit.withAlpha(OFF_WHITE, 160)
            val bx = startX + i * barStep
            canvas.drawRoundRect(RectF(bx, waveTop + (waveH - bh) * 0.5f, bx + barStep * 0.52f, waveTop + (waveH + bh) * 0.5f), 4f, 4f, bp)
        }

        // Option boxes with lime checkmarks
        val items = slide.highlightedKeywords.take(3).ifEmpty { NewStyleKit.splitWords(NewStyleKit.resolveSmartTitle(slide)).take(3) }
        val rowTop0 = rect.top + rect.height() * 0.44f
        val rowH = ((rect.bottom - rowTop0 - 24f) / items.size.coerceAtLeast(1)).coerceIn(38f, 76f)
        items.forEachIndexed { idx, label ->
            val appear = NewStyleKit.easeOutCubic(((progress - idx * 0.12f) / 0.25f).coerceIn(0f, 1f))
            val ry = rowTop0 + idx * rowH
            val rowRect = RectF(rect.left + 22f, ry + 5f, rect.right - 22f, ry + rowH - 5f)
            canvas.drawRoundRect(rowRect, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = NewStyleKit.withAlpha(Color.parseColor("#133A2B"), (255 * appear).toInt())
            })
            val cr = (rowRect.height() * 0.28f).coerceIn(10f, 20f)
            canvas.drawCircle(rowRect.left + 26f, rowRect.centerY(), cr, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = NewStyleKit.withAlpha(accent, (255 * appear).toInt())
            })
            val chk = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = BG_DARK
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = cr * 1.25f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("✓", rowRect.left + 26f, rowRect.centerY() + chk.textSize * 0.34f, chk)

            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = NewStyleKit.withAlpha(OFF_WHITE, (255 * appear).toInt())
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (unit * 0.032f).coerceIn(15f, 28f)
            }
            canvas.drawText(label.take(24), rowRect.left + 58f, rowRect.centerY() + tp.textSize * 0.34f, tp)
        }
    }

    private fun drawGrowthChartModule(
        canvas: Canvas,
        slide: MotionSlide,
        rect: RectF,
        accent: Int,
        tf: Typeface,
        unit: Float,
        progress: Float
    ) {
        drawCardShell(canvas, rect, accent)
        val chartP = NewStyleKit.easeOutCubic(((progress - 0.10f) / 0.45f).coerceIn(0f, 1f))
        val bars = listOf(0.26f, 0.42f, 0.36f, 0.62f, 0.78f, 0.94f)
        val padX = rect.width() * 0.12f
        val baseLineY = rect.bottom - rect.height() * 0.18f
        val maxBarH = rect.height() * 0.56f
        val slotW = (rect.width() - padX * 2f) / bars.size

        // Base axis
        canvas.drawLine(rect.left + padX, baseLineY, rect.right - padX, baseLineY, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = CARD_STROKE
            strokeWidth = 3f
        })

        val barP = Paint(Paint.ANTI_ALIAS_FLAG)
        bars.forEachIndexed { idx, frac ->
            val bh = maxBarH * frac * chartP
            val bx = rect.left + padX + idx * slotW + slotW * 0.16f
            val br = RectF(bx, baseLineY - bh, bx + slotW * 0.68f, baseLineY)
            barP.shader = LinearGradient(
                br.left, br.top, br.left, br.bottom,
                if (idx == bars.lastIndex) accent else NewStyleKit.withAlpha(accent, 190),
                NewStyleKit.withAlpha(Color.parseColor("#184534"), 210),
                Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(br, 10f, 10f, barP)
        }
        barP.shader = null

        val topVal = NewStyleKit.extractNumberToken(slide.text)?.let { "$it%" } ?: "↑"
        val vp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (unit * 0.056f).coerceIn(24f, 52f)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(topVal, rect.right - padX, rect.top + rect.height() * 0.18f, vp)
    }

    private fun drawTiltedPhoneOrCardModule(
        canvas: Canvas,
        context: Context,
        slide: MotionSlide,
        rect: RectF,
        accent: Int,
        tf: Typeface,
        unit: Float,
        progress: Float,
        t: Float,
        promoteApp: Boolean
    ) {
        val tilt = -4.2f + sin(t * 0.8f) * 1.1f
        val phoneW = (min(rect.width() * 0.62f, rect.height() * 0.50f)).coerceIn(130f, 310f)
        val phoneH = (phoneW * 1.78f).coerceAtMost(rect.height() * 0.90f)
        val pr = RectF(
            rect.centerX() - phoneW * 0.5f,
            rect.centerY() - phoneH * 0.5f,
            rect.centerX() + phoneW * 0.5f,
            rect.centerY() + phoneH * 0.5f
        )

        canvas.save()
        canvas.rotate(tilt, pr.centerX(), pr.centerY())

        // Ambient 3D lime rim shadow
        val shadow = RectF(pr.left + 12f, pr.top + 14f, pr.right + 12f, pr.bottom + 14f)
        canvas.drawRoundRect(shadow, 32f, 32f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NewStyleKit.withAlpha(accent, 95) })

        // Metallic phone frame
        canvas.drawRoundRect(pr, 30f, 30f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0A1611") })
        canvas.drawRoundRect(pr, 30f, 30f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            style = Paint.Style.STROKE
            strokeWidth = 3f
        })

        val screen = RectF(pr.left + 10f, pr.top + 16f, pr.right - 10f, pr.bottom - 14f)
        val shotBmp = if (promoteApp) {
            AppScreenshotManager.ensureInitialized(context)
            val explicit = slide.promoImages.map { it.trim() }.filter { it.isNotEmpty() }
            if (explicit.isNotEmpty()) {
                val pickIdx = (progress * explicit.size).toInt().coerceIn(0, explicit.lastIndex)
                AppScreenshotManager.getBitmap(explicit[pickIdx], context)
                    ?: explicit.firstNotNullOfOrNull { AppScreenshotManager.getBitmap(it, context) }
            } else if (slide.isAppPromo) {
                AppScreenshotManager.getBitmapAt(slide.index, context)
            } else null
        } else null

        if (shotBmp != null) {
            canvas.save()
            canvas.clipPath(Path().apply { addRoundRect(screen, 22f, 22f, Path.Direction.CW) })
            canvas.drawBitmap(shotBmp, null, screen, Paint(Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        } else {
            canvas.drawRoundRect(screen, 22f, 22f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = CARD_BG })
            val glyph = NewStyleKit.extractMatchingEmojis(slide.text, 1).firstOrNull() ?: "✓"
            val gp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = phoneW * 0.28f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(glyph, screen.centerX(), screen.centerY(), gp)
            val kw = NewStyleKit.resolveSmartTitle(slide).take(16)
            val kp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = OFF_WHITE
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = phoneW * 0.11f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(kw, screen.centerX(), screen.centerY() + phoneW * 0.24f, kp)
        }

        // Speaker notch
        canvas.drawRoundRect(
            RectF(pr.centerX() - phoneW * 0.18f, pr.top + 6f, pr.centerX() + phoneW * 0.18f, pr.top + 12f),
            4f, 4f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2B3B34") }
        )
        canvas.restore()
    }
}
