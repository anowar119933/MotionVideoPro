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
import com.example.data.MotionSlide
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * 6 seamless looping procedural Canvas video backdrops for Aurora Premium 2027:
 * 1. midnight_aurora   — deep blue + slow violet-blue aurora glow
 * 2. royal_gold        — obsidian black + fine gold lines & particles
 * 3. emerald_finance   — deep green + subtle grid & rising chart line
 * 4. village_dawn      — layered dawn field, trees & soft morning glow
 * 5. clean_pearl       — soft white-cream flowing gradient
 * 6. tech_glass        — deep navy + subtle translucent glass panels
 *
 * Designed for 1080p 9:16 & 16:9 with calm contrast so text is always crisp.
 * Includes clean smooth Aurora text rendering (word-by-word ease-out fade + slight
 * upward slide, 300–450ms, soft subtle shadow, Bengali conjunct-safe via StaticLayout).
 */
object AuroraVideoBackdropRenderer {

    data class BackdropSpec(
        val key: String,
        val labelBn: String,
        val isLight: Boolean,
        val swatchHex: Long
    )

    val BACKDROPS: List<BackdropSpec> = listOf(
        BackdropSpec("midnight_aurora", "মিডনাইট অরোরা", false, 0xFF4F46E5),
        BackdropSpec("royal_gold", "রয়্যাল গোল্ড", false, 0xFFF5C451),
        BackdropSpec("emerald_finance", "এমেরাল্ড ফাইন্যান্স", false, 0xFF10B981),
        BackdropSpec("village_dawn", "ভোরের গ্রাম", false, 0xFFF59E0B),
        BackdropSpec("clean_pearl", "ক্লিন পার্ল", true, 0xFFE2E8F0),
        BackdropSpec("tech_glass", "টেক গ্লাস", false, 0xFF38BDF8)
    )

    private val byKey = BACKDROPS.associateBy { it.key }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val path = Path()

    fun isAuroraBackdrop(motionStyle: String): Boolean {
        val clean = normalizeKey(motionStyle)
        return byKey.containsKey(clean)
    }

    fun normalizeKey(raw: String): String =
        raw.trim().lowercase().removePrefix("aurora_bg:").removePrefix("aurora:")

    fun renderFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        titleTf: Typeface?,
        bodyTf: Typeface?
    ) {
        val key = normalizeKey(slide.motionStyle)
        val spec = byKey[key] ?: BACKDROPS.first()
        val w = width.toFloat()
        val h = height.toFloat()
        // Seamless 12-second loop phase
        val phase = ((t % 12f) / 12f) * (2f * PI.toFloat())

        drawBackdropOnly(canvas, w, h, spec.key, phase)
        drawCleanAuroraText(
            canvas = canvas,
            w = w,
            h = h,
            isLight = spec.isLight,
            headline = slide.headline.ifBlank { spec.labelBn },
            subtitle = slide.text,
            progress = progress,
            titleTf = titleTf,
            bodyTf = bodyTf
        )
    }

    fun drawBackdropOnly(canvas: Canvas, w: Float, h: Float, key: String, phase: Float) {
        when (key) {
            "midnight_aurora" -> drawMidnightAurora(canvas, w, h, phase)
            "royal_gold" -> drawRoyalGold(canvas, w, h, phase)
            "emerald_finance" -> drawEmeraldFinance(canvas, w, h, phase)
            "village_dawn" -> drawVillageDawn(canvas, w, h, phase)
            "clean_pearl" -> drawCleanPearl(canvas, w, h, phase)
            "tech_glass" -> drawTechGlass(canvas, w, h, phase)
            else -> drawMidnightAurora(canvas, w, h, phase)
        }
    }

    private fun drawMidnightAurora(canvas: Canvas, w: Float, h: Float, p: Float) {
        paint.shader = LinearGradient(0f, 0f, w, h, 0xFF0B0F19.toInt(), 0xFF171E38.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)

        val ox1 = w * (0.28f + 0.14f * cos(p))
        val oy1 = h * (0.26f + 0.08f * sin(p))
        paint.shader = RadialGradient(ox1, oy1, min(w, h) * 0.62f, 0x554F46E5, 0x004F46E5, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)

        val ox2 = w * (0.72f + 0.12f * sin(p + 1.2f))
        val oy2 = h * (0.62f + 0.10f * cos(p + 0.7f))
        paint.shader = RadialGradient(ox2, oy2, min(w, h) * 0.56f, 0x447C3AED, 0x007C3AED, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
    }

    private fun drawRoyalGold(canvas: Canvas, w: Float, h: Float, p: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, 0xFF0A0A0D.toInt(), 0xFF14110A.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // Fine diagonal gold hairlines
        strokePaint.color = 0x1CF5C451
        strokePaint.strokeWidth = 1.6f
        val drift = (sin(p) * 32f)
        for (i in -2..8) {
            val x = w * (i * 0.18f) + drift
            canvas.drawLine(x, 0f, x + h * 0.35f, h, strokePaint)
        }

        // Calm floating gold dust particles
        for (i in 0..17) {
            val px = w * ((i * 53 % 100) / 100f)
            val py = (h * ((i * 29 % 100) / 100f) - sin(p + i) * 18f + h) % h
            val alpha = (40 + (35 * (0.5f + 0.5f * sin(p * 2f + i)))).toInt()
            paint.color = Color.argb(alpha, 245, 196, 81)
            canvas.drawCircle(px, py, 2.2f + (i % 3) * 1.4f, paint)
        }
    }

    private fun drawEmeraldFinance(canvas: Canvas, w: Float, h: Float, p: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, 0xFF052E24.toInt(), 0xFF0B1F1B.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // Subtle chart grid
        strokePaint.color = 0x1A34D399
        strokePaint.strokeWidth = 1.5f
        val step = min(w, h) * 0.11f
        var x = 0f
        while (x < w) {
            canvas.drawLine(x, 0f, x, h, strokePaint)
            x += step
        }
        var y = 0f
        while (y < h) {
            canvas.drawLine(0f, y, w, y, strokePaint)
            y += step
        }

        // Smooth rising emerald line
        path.reset()
        val pts = 9
        for (i in 0..pts) {
            val fx = i.toFloat() / pts
            val px = fx * w
            val wave = sin(p + fx * 4f) * h * 0.02f
            val py = h * (0.78f - fx * 0.42f) + wave
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        strokePaint.color = 0x6622C55E
        strokePaint.strokeWidth = 4.5f
        canvas.drawPath(path, strokePaint)
    }

    private fun drawVillageDawn(canvas: Canvas, w: Float, h: Float, p: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, 0xFF1E1B4B.toInt(), 0xFF92400E.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)

        val glowX = w * (0.5f + 0.05f * sin(p))
        val glowY = h * 0.62f
        paint.shader = RadialGradient(glowX, glowY, min(w, h) * 0.55f, 0x77F5C451, 0x00F5C451, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // Layered parallax hills
        val shift = sin(p) * 18f
        paint.color = 0xCC064E3B.toInt()
        path.reset()
        path.moveTo(0f, h)
        path.lineTo(0f, h * 0.72f)
        path.quadTo(w * 0.30f + shift, h * 0.60f, w * 0.62f + shift, h * 0.70f)
        path.quadTo(w * 0.85f, h * 0.63f, w, h * 0.72f)
        path.lineTo(w, h)
        path.close()
        canvas.drawPath(path, paint)

        paint.color = 0xFF042F2E.toInt()
        path.reset()
        path.moveTo(0f, h)
        path.lineTo(0f, h * 0.80f)
        path.quadTo(w * 0.35f - shift, h * 0.72f, w * 0.75f - shift, h * 0.81f)
        path.lineTo(w, h * 0.77f)
        path.lineTo(w, h)
        path.close()
        canvas.drawPath(path, paint)

        // Subtle tree silhouettes
        paint.color = 0xFF022C22.toInt()
        canvas.drawCircle(w * 0.14f - shift * 0.4f, h * 0.74f, min(w, h) * 0.055f, paint)
        canvas.drawCircle(w * 0.86f - shift * 0.4f, h * 0.75f, min(w, h) * 0.062f, paint)
    }

    private fun drawCleanPearl(canvas: Canvas, w: Float, h: Float, p: Float) {
        paint.shader = LinearGradient(0f, 0f, w, h, 0xFFF9F8F4.toInt(), 0xFFECF0F8.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)

        val ox = w * (0.25f + 0.15f * sin(p))
        val oy = h * (0.24f + 0.08f * cos(p))
        paint.shader = RadialGradient(ox, oy, min(w, h) * 0.60f, 0x33F5C451, 0x00F5C451, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)

        val ox2 = w * (0.78f - 0.14f * cos(p))
        val oy2 = h * (0.74f - 0.08f * sin(p))
        paint.shader = RadialGradient(ox2, oy2, min(w, h) * 0.56f, 0x264F46E5, 0x004F46E5, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
    }

    private fun drawTechGlass(canvas: Canvas, w: Float, h: Float, p: Float) {
        paint.shader = LinearGradient(0f, 0f, w, h, 0xFF070D1F.toInt(), 0xFF0F2442.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        val drift = sin(p) * 14f
        val panels = listOf(
            RectF(w * 0.06f, h * 0.12f + drift, w * 0.42f, h * 0.34f + drift),
            RectF(w * 0.56f, h * 0.22f - drift, w * 0.94f, h * 0.48f - drift),
            RectF(w * 0.14f, h * 0.58f - drift * 0.6f, w * 0.56f, h * 0.80f - drift * 0.6f)
        )
        for (panel in panels) {
            paint.color = 0x10FFFFFF
            canvas.drawRoundRect(panel, 28f, 28f, paint)
            strokePaint.color = 0x2638BDF8
            strokePaint.strokeWidth = 2f
            canvas.drawRoundRect(panel, 28f, 28f, strokePaint)
        }
    }

    /**
     * Clean smooth Aurora typography:
     * - 6% safe margin all around
     * - Subtle glass/scrim panel guaranteeing >= 4.5:1 contrast
     * - Title ~2x subtitle size, max 2 lines
     * - Soft subtle shadow (no thick cartoon outline)
     * - Word-by-word ease-out fade + gentle upward slide (300–450ms per word),
     *   using full Bengali words inside StaticLayout so conjuncts (যুক্তাক্ষর) NEVER break.
     */
    private fun drawCleanAuroraText(
        canvas: Canvas,
        w: Float,
        h: Float,
        isLight: Boolean,
        headline: String,
        subtitle: String,
        progress: Float,
        titleTf: Typeface?,
        bodyTf: Typeface?
    ) {
        val marginX = w * 0.06f
        val marginY = h * 0.06f
        val maxContentW = (w - marginX * 2f).coerceAtLeast(120f)
        val portrait = h > w * 1.1f

        val subSize = if (portrait) w * 0.042f else h * 0.048f
        val titleSize = (subSize * 1.95f).coerceAtMost(if (portrait) w * 0.088f else h * 0.095f)

        val panelPadX = maxContentW * 0.055f
        val panelPadY = if (portrait) h * 0.028f else h * 0.04f
        val textW = (maxContentW - panelPadX * 2f).toInt().coerceAtLeast(80)

        val textColor = if (isLight) 0xFF111827.toInt() else 0xFFF8FAFC.toInt()
        val mutedColor = if (isLight) 0xFF374151.toInt() else 0xFFD1D8E6.toInt()
        val panelBg = if (isLight) 0xCCFFFFFF.toInt() else 0x9E0B0F19.toInt()
        val panelBorder = if (isLight) 0x1F111827 else 0x26FFFFFF

        // Measure title & subtitle blocks cleanly for balanced centered glass panel
        titlePaint.typeface = Typeface.create(titleTf ?: Typeface.DEFAULT, Typeface.BOLD)
        titlePaint.textSize = titleSize
        titlePaint.color = textColor
        titlePaint.setShadowLayer(
            if (isLight) 4f else 10f, 0f, 3f,
            if (isLight) 0x18000000 else 0x66000000
        )

        bodyPaint.typeface = bodyTf ?: Typeface.DEFAULT
        bodyPaint.textSize = subSize
        bodyPaint.color = mutedColor
        bodyPaint.clearShadowLayer()

        val titleLayout = StaticLayout.Builder
            .obtain(headline, 0, headline.length, titlePaint, textW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(2)
            .build()

        val subText = subtitle.trim()
        val subLayout = if (subText.isNotEmpty()) {
            StaticLayout.Builder
                .obtain(subText, 0, subText.length, bodyPaint, textW)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setMaxLines(4)
                .build()
        } else null

        val contentH = titleLayout.height + (if (subLayout != null) panelPadY * 0.6f + subLayout.height else 0f)
        val panelH = (contentH + panelPadY * 2f).coerceAtMost(h - marginY * 2f)
        val panelTop = ((h - panelH) * 0.5f).coerceAtLeast(marginY)
        rect.set(marginX, panelTop, w - marginX, panelTop + panelH)

        // Subtle glass card for >= 4.5:1 contrast
        paint.color = panelBg
        canvas.drawRoundRect(rect, 32f, 32f, paint)
        strokePaint.color = panelBorder
        strokePaint.strokeWidth = 2f
        canvas.drawRoundRect(rect, 32f, 32f, strokePaint)

        // Animate word-by-word ease-out fade + gentle upward slide (no conjunct splitting!)
        val wordProgress = (progress * 1.45f).coerceIn(0f, 1f)
        drawAnimatedWords(
            canvas = canvas,
            text = headline,
            paint = titlePaint,
            startX = rect.left + panelPadX,
            startY = rect.top + panelPadY,
            maxWidth = textW.toFloat(),
            maxLines = 2,
            baseColor = textColor,
            progress = (wordProgress * 1.15f).coerceIn(0f, 1f),
            slideOffset = titleSize * 0.34f
        )

        if (subLayout != null) {
            drawAnimatedWords(
                canvas = canvas,
                text = subText,
                paint = bodyPaint,
                startX = rect.left + panelPadX,
                startY = rect.top + panelPadY + titleLayout.height + panelPadY * 0.6f,
                maxWidth = textW.toFloat(),
                maxLines = 4,
                baseColor = mutedColor,
                progress = ((wordProgress - 0.14f) / 0.86f).coerceIn(0f, 1f),
                slideOffset = subSize * 0.35f
            )
        }
        titlePaint.clearShadowLayer()
    }

    private fun drawAnimatedWords(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        startX: Float,
        startY: Float,
        maxWidth: Float,
        maxLines: Int,
        baseColor: Int,
        progress: Float,
        slideOffset: Float
    ) {
        val words = text.trim().split(Regex("""\s+""")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return

        val spaceW = paint.measureText(" ")
        val fm = paint.fontMetrics
        val lineH = (fm.descent - fm.ascent) * 1.24f

        // Wrap intact words into lines (never breaking Bengali conjuncts)
        val lines = mutableListOf<List<String>>()
        var current = mutableListOf<String>()
        var lineW = 0f
        for (word in words) {
            val ww = paint.measureText(word)
            val needed = if (current.isEmpty()) ww else lineW + spaceW + ww
            if (needed > maxWidth && current.isNotEmpty()) {
                lines.add(current)
                if (lines.size >= maxLines) {
                    current = mutableListOf()
                    break
                }
                current = mutableListOf(word)
                lineW = ww
            } else {
                current.add(word)
                lineW = needed
            }
        }
        if (current.isNotEmpty() && lines.size < maxLines) {
            lines.add(current)
        }

        val totalWords = lines.sumOf { it.size }.coerceAtLeast(1)
        var wordIndex = 0
        for ((li, lineWords) in lines.withIndex()) {
            val totalLineW = lineWords.sumOf { paint.measureText(it).toDouble() }.toFloat() +
                spaceW * (lineWords.size - 1).coerceAtLeast(0)
            var x = startX + (maxWidth - totalLineW) * 0.5f
            val baseY = startY + li * lineH - fm.ascent

            for (word in lineWords) {
                val startT = (wordIndex.toFloat() / totalWords) * 0.55f
                val localRaw = ((progress - startT) / 0.45f).coerceIn(0f, 1f)
                // Cubic ease-out
                val ease = 1f - (1f - localRaw).pow(3)
                val alpha = (Color.alpha(baseColor) * ease).toInt().coerceIn(0, 255)
                paint.color = Color.argb(
                    alpha,
                    Color.red(baseColor),
                    Color.green(baseColor),
                    Color.blue(baseColor)
                )
                val dy = (1f - ease) * slideOffset
                canvas.drawText(word, x, baseY + dy, paint)
                x += paint.measureText(word) + spaceW
                wordIndex++
            }
        }
    }
}
