package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Exact crisp vector recreations of all 27 tool/website icons and supporting
 * UI glyphs from the Obsidian Amber-Gold Motion Graphics reference video.
 * 100% offline Android Canvas vector drawing — zero external image assets or APIs.
 */
object ObsidianToolIconRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private val rect = RectF()

    val ALL_27_ICON_KEYS: List<String> = listOf(
        "perplexity", "gemini_notebook", "gamma", "lovable", "elevenlabs",
        "turboscribe", "canva", "photopea", "lipighor", "ilovepdf",
        "tinywow", "cloudconvert", "pairdrop", "hibp", "virustotal",
        "temp_mail", "wayback", "ninite", "alternativeto", "wolfram",
        "kaggle", "harvard_cs50", "hubspot", "flowcv", "shutterstock",
        "envato", "dribbble"
    )

    /**
     * Draws a white rounded-square squircle app tile with the exact brand icon inside.
     */
    fun drawAppIconTile(
        canvas: Canvas,
        iconKey: String,
        cx: Float,
        cy: Float,
        size: Float,
        tf: Typeface = Typeface.DEFAULT_BOLD,
        drawShadow: Boolean = true,
        badgeLabel: String? = null,
        badgePulse: Float = 1f,
        t: Float = 0f
    ) {
        val half = size * 0.5f
        val radius = size * 0.23f

        if (drawShadow) {
            p.shader = null
            p.color = 0x55000000
            rect.set(cx - half, cy - half + size * 0.08f, cx + half, cy + half + size * 0.08f)
            canvas.drawRoundRect(rect, radius, radius, p)
        }

        // Tile background (white squircle for exact reference look)
        val tileBg = when (iconKey.lowercase()) {
            "perplexity" -> 0xFFD9EEF0.toInt()
            "kaggle" -> 0xFFFFFFFF.toInt()
            else -> 0xFFFDFDFD.toInt()
        }
        p.shader = null
        p.color = tileBg
        rect.set(cx - half, cy - half, cx + half, cy + half)
        canvas.drawRoundRect(rect, radius, radius, p)

        // Subtle warm highlight rim
        sp.shader = null
        sp.color = 0x44FFFFFF
        sp.strokeWidth = (size * 0.025f).coerceAtLeast(1f)
        canvas.drawRoundRect(rect, radius, radius, sp)

        // Draw crisp brand vector glyph clipped inside tile
        canvas.save()
        val clipPath = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }
        canvas.clipPath(clipPath)
        drawIconGlyph(canvas, iconKey.lowercase(), cx, cy, size * 0.70f, tf, t)
        canvas.restore()

        // Optional orbiting gold numeral badge (as in video tool intro cards)
        if (!badgeLabel.isNullOrBlank()) {
            val br = size * 0.25f * badgePulse
            val bx = cx + half * 0.86f
            val by = cy - half * 0.86f
            p.shader = LinearGradient(
                bx - br, by - br, bx + br, by + br,
                intArrayOf(0xFFF6C762.toInt(), 0xFFD49732.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(bx, by, br, p)
            p.shader = null
            sp.color = 0xFF1A1206.toInt()
            sp.strokeWidth = (size * 0.03f).coerceAtLeast(1.5f)
            canvas.drawCircle(bx, by, br, sp)

            p.typeface = tf
            p.isFakeBoldText = true
            p.color = 0xFF161006.toInt()
            p.textAlign = Paint.Align.CENTER
            p.textSize = (br * 1.08f).coerceIn(10f, 38f)
            canvas.drawText(badgeLabel, bx, by + p.textSize * 0.34f, p)
        }
    }

    fun drawIconGlyph(
        canvas: Canvas,
        key: String,
        cx: Float,
        cy: Float,
        s: Float,
        tf: Typeface = Typeface.DEFAULT_BOLD,
        t: Float = 0f
    ) {
        val r = s * 0.5f
        val sw = (s * 0.09f).coerceAtLeast(1.5f)
        p.shader = null
        sp.shader = null

        when (key) {
            "perplexity" -> {
                // Teal neural asterisk/prism mark
                sp.color = 0xFF1B7C88.toInt()
                sp.strokeWidth = sw * 0.72f
                canvas.drawLine(cx, cy - r * 0.88f, cx, cy + r * 0.88f, sp)
                canvas.drawLine(cx - r * 0.78f, cy, cx + r * 0.78f, cy, sp)
                canvas.drawLine(cx - r * 0.58f, cy - r * 0.62f, cx + r * 0.58f, cy + r * 0.62f, sp)
                canvas.drawLine(cx + r * 0.58f, cy - r * 0.62f, cx - r * 0.58f, cy + r * 0.62f, sp)
                rect.set(cx - r * 0.52f, cy - r * 0.42f, cx + r * 0.52f, cy + r * 0.42f)
                canvas.drawRect(rect, sp)
                path.reset()
                path.moveTo(cx, cy - r * 0.84f)
                path.lineTo(cx + r * 0.52f, cy - r * 0.42f)
                path.lineTo(cx, cy)
                path.lineTo(cx - r * 0.52f, cy - r * 0.42f)
                path.close()
                canvas.drawPath(path, sp)
            }

            "gemini_notebook", "notebooklm" -> {
                // Concentric black arch rainbow waves (exact NotebookLM mark)
                sp.color = 0xFF111111.toInt()
                sp.strokeWidth = sw * 0.85f
                val baseY = cy + r * 0.46f
                listOf(0.86f, 0.60f, 0.34f).forEachIndexed { idx, frac ->
                    val rad = r * frac
                    val offX = -r * 0.14f + idx * r * 0.16f
                    rect.set(cx + offX - rad, baseY - rad, cx + offX + rad, baseY + rad)
                    canvas.drawArc(rect, 180f, 180f, false, sp)
                }
            }

            "gemini_star" -> {
                // 4-point multicolor Gemini sparkle star
                path.reset()
                val outer = r * 0.96f
                val inner = r * 0.24f
                path.moveTo(cx, cy - outer)
                path.quadTo(cx + inner * 0.5f, cy - inner * 0.5f, cx + outer, cy)
                path.quadTo(cx + inner * 0.5f, cy + inner * 0.5f, cx, cy + outer)
                path.quadTo(cx - inner * 0.5f, cy + inner * 0.5f, cx - outer, cy)
                path.quadTo(cx - inner * 0.5f, cy - inner * 0.5f, cx, cy - outer)
                path.close()
                p.shader = LinearGradient(
                    cx - r, cy - r, cx + r, cy + r,
                    intArrayOf(0xFF4285F4.toInt(), 0xFF34A853.toInt(), 0xFFFBBC04.toInt(), 0xFFEA4335.toInt()),
                    floatArrayOf(0f, 0.35f, 0.68f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawPath(path, p)
                p.shader = null
            }

            "gamma" -> {
                // Blue circle with crisp white G
                p.color = 0xFF1D4ED8.toInt()
                canvas.drawCircle(cx, cy, r * 0.96f, p)
                sp.color = Color.WHITE
                sp.strokeWidth = sw * 1.45f
                val gr = r * 0.52f
                rect.set(cx - gr, cy - gr, cx + gr, cy + gr)
                canvas.drawArc(rect, 40f, 290f, false, sp)
                canvas.drawLine(cx, cy, cx + gr * 0.98f, cy, sp)
            }

            "lovable" -> {
                // Vibrant gradient heart ribbon (blue/purple/pink/orange)
                drawHeartPath(cx, cy + r * 0.06f, r * 0.90f)
                p.shader = LinearGradient(
                    cx - r, cy - r, cx + r, cy + r,
                    intArrayOf(0xFF3B82F6.toInt(), 0xFFA855F7.toInt(), 0xFFEC4899.toInt(), 0xFFF97316.toInt()),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawPath(path, p)
                p.shader = null
            }

            "elevenlabs" -> {
                // Twin bold black vertical bars ||
                p.color = 0xFF111111.toInt()
                val bw = r * 0.34f
                val bh = r * 0.92f
                val gap = r * 0.14f
                canvas.drawRoundRect(RectF(cx - gap - bw, cy - bh, cx - gap, cy + bh), bw * 0.12f, bw * 0.12f, p)
                canvas.drawRoundRect(RectF(cx + gap, cy - bh, cx + gap + bw, cy + bh), bw * 0.12f, bw * 0.12f, p)
            }

            "turboscribe" -> {
                // Blue rounded square with white infinity loop
                p.color = 0xFF2563EB.toInt()
                canvas.drawRoundRect(RectF(cx - r * 0.94f, cy - r * 0.94f, cx + r * 0.94f, cy + r * 0.94f), r * 0.34f, r * 0.34f, p)
                sp.color = Color.WHITE
                sp.strokeWidth = sw * 1.15f
                canvas.drawCircle(cx - r * 0.34f, cy, r * 0.30f, sp)
                canvas.drawCircle(cx + r * 0.34f, cy, r * 0.30f, sp)
            }

            "canva" -> {
                // Aqua-teal to violet gradient circle with script C
                p.shader = LinearGradient(
                    cx - r, cy - r, cx + r, cy + r,
                    intArrayOf(0xFF00C4CC.toInt(), 0xFF3B82F6.toInt(), 0xFF7D2AE8.toInt()),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, r * 0.96f, p)
                p.shader = null
                sp.color = Color.WHITE
                sp.strokeWidth = sw * 1.35f
                val cr = r * 0.48f
                rect.set(cx - cr, cy - cr * 1.12f, cx + cr, cy + cr * 1.12f)
                canvas.drawArc(rect, 48f, 264f, false, sp)
            }

            "photopea" -> {
                // Teal rounded square with stylized white P leaf
                p.color = 0xFF18A497.toInt()
                canvas.drawRoundRect(RectF(cx - r * 0.92f, cy - r * 0.92f, cx + r * 0.92f, cy + r * 0.92f), r * 0.36f, r * 0.36f, p)
                sp.color = Color.WHITE
                sp.strokeWidth = sw * 1.35f
                val pr = r * 0.48f
                rect.set(cx - pr, cy - pr, cx + pr, cy + pr)
                canvas.drawArc(rect, -90f, 250f, false, sp)
                canvas.drawLine(cx - pr * 0.3f, cy - pr * 0.4f, cx - pr * 0.3f, cy + pr * 1.1f, sp)
            }

            "lipighor" -> {
                // Bold red square with white Bengali লি
                p.color = 0xFFDC2626.toInt()
                canvas.drawRoundRect(RectF(cx - r * 0.94f, cy - r * 0.94f, cx + r * 0.94f, cy + r * 0.94f), r * 0.22f, r * 0.22f, p)
                p.color = Color.WHITE
                p.typeface = tf
                p.isFakeBoldText = true
                p.textAlign = Paint.Align.CENTER
                p.textSize = s * 0.62f
                canvas.drawText("লি", cx, cy + p.textSize * 0.34f, p)
            }

            "ilovepdf" -> {
                // Crimson heart with white folded document line inside
                drawHeartPath(cx, cy + r * 0.08f, r * 0.96f)
                p.color = 0xFFE5322D.toInt()
                canvas.drawPath(path, p)
                path.reset()
                path.moveTo(cx + r * 0.16f, cy - r * 0.42f)
                path.lineTo(cx + r * 0.56f, cy - r * 0.02f)
                path.lineTo(cx + r * 0.16f, cy - r * 0.02f)
                path.close()
                p.color = 0xDDFFFFFF.toInt()
                canvas.drawPath(path, p)
            }

            "tinywow" -> {
                // Blue circle with 3 crisp vertical equalizer/slider bars (W feel)
                p.color = 0xFF3B82F6.toInt()
                canvas.drawCircle(cx, cy, r * 0.94f, p)
                sp.color = Color.WHITE
                sp.strokeWidth = sw * 1.25f
                canvas.drawLine(cx - r * 0.36f, cy - r * 0.32f, cx - r * 0.36f, cy + r * 0.32f, sp)
                canvas.drawLine(cx, cy - r * 0.48f, cx, cy + r * 0.48f, sp)
                canvas.drawLine(cx + r * 0.36f, cy - r * 0.24f, cx + r * 0.36f, cy + r * 0.38f, sp)
            }

            "cloudconvert" -> {
                // Red opposing circular sync arrows
                sp.color = 0xFFB91C1C.toInt()
                sp.strokeWidth = sw * 1.45f
                val cr = r * 0.62f
                rect.set(cx - cr, cy - cr, cx + cr, cy + cr)
                canvas.drawArc(rect, -145f, 125f, false, sp)
                canvas.drawArc(rect, 35f, 125f, false, sp)
                p.color = 0xFFB91C1C.toInt()
                drawArrowHead(cx + cr * 0.85f, cy - cr * 0.32f, r * 0.30f, 55f)
                drawArrowHead(cx - cr * 0.85f, cy + cr * 0.32f, r * 0.30f, 235f)
            }

            "pairdrop" -> {
                // Black concentric radar drop arcs + center dot
                sp.color = 0xFF111111.toInt()
                sp.strokeWidth = sw * 0.95f
                listOf(0.84f, 0.56f).forEach { f ->
                    val rad = r * f
                    rect.set(cx - rad, cy - rad, cx + rad, cy + rad)
                    canvas.drawArc(rect, 130f, 280f, false, sp)
                }
                p.color = 0xFF111111.toInt()
                canvas.drawCircle(cx, cy, r * 0.16f, p)
                path.reset()
                path.moveTo(cx, cy + r * 0.18f)
                path.lineTo(cx - r * 0.20f, cy + r * 0.78f)
                path.lineTo(cx + r * 0.20f, cy + r * 0.78f)
                path.close()
                canvas.drawPath(path, p)
            }

            "hibp" -> {
                // Bold dark geometric slanted glyph bars
                p.color = 0xFF111111.toInt()
                canvas.save()
                canvas.skew(-0.18f, 0f)
                canvas.drawRect(RectF(cx - r * 0.72f, cy - r * 0.52f, cx - r * 0.42f, cy + r * 0.52f), p)
                canvas.drawRect(RectF(cx - r * 0.46f, cy - r * 0.12f, cx - r * 0.08f, cy + r * 0.18f), p)
                canvas.drawRect(RectF(cx - r * 0.04f, cy - r * 0.52f, cx + r * 0.28f, cy - r * 0.20f), p)
                canvas.drawRect(RectF(cx + r * 0.20f, cy - r * 0.22f, cx + r * 0.52f, cy + r * 0.10f), p)
                canvas.drawRect(RectF(cx + r * 0.46f, cy + r * 0.12f, cx + r * 0.74f, cy + r * 0.48f), p)
                canvas.restore()
            }

            "virustotal" -> {
                // Blue angular Sigma chevron mark
                sp.color = 0xFF394EFF.toInt()
                sp.strokeWidth = sw * 1.45f
                path.reset()
                path.moveTo(cx - r * 0.62f, cy - r * 0.68f)
                path.lineTo(cx + r * 0.64f, cy - r * 0.68f)
                path.lineTo(cx + r * 0.64f, cy + r * 0.68f)
                path.lineTo(cx - r * 0.62f, cy + r * 0.68f)
                path.lineTo(cx + r * 0.04f, cy)
                path.close()
                canvas.drawPath(path, sp)
            }

            "temp_mail" -> {
                // Emerald envelope with white V flap
                val ew = r * 0.92f
                val eh = r * 0.64f
                p.color = 0xFF047857.toInt()
                canvas.drawRoundRect(RectF(cx - ew, cy - eh, cx + ew, cy + eh), r * 0.18f, r * 0.18f, p)
                path.reset()
                path.moveTo(cx - ew * 0.85f, cy - eh * 0.72f)
                path.lineTo(cx, cy + eh * 0.18f)
                path.lineTo(cx + ew * 0.85f, cy - eh * 0.72f)
                sp.color = Color.WHITE
                sp.strokeWidth = sw * 1.15f
                canvas.drawPath(path, sp)
            }

            "wayback" -> {
                // Classical 3-pillar Archive temple
                p.color = 0xFF1F2937.toInt()
                path.reset()
                path.moveTo(cx, cy - r * 0.84f)
                path.lineTo(cx - r * 0.88f, cy - r * 0.42f)
                path.lineTo(cx + r * 0.88f, cy - r * 0.42f)
                path.close()
                canvas.drawPath(path, p)
                canvas.drawRect(RectF(cx - r * 0.82f, cy + r * 0.52f, cx + r * 0.82f, cy + r * 0.78f), p)
                listOf(-0.56f, 0f, 0.56f).forEach { ox ->
                    canvas.drawRect(RectF(cx + r * ox - r * 0.12f, cy - r * 0.34f, cx + r * ox + r * 0.12f, cy + r * 0.48f), p)
                }
            }

            "ninite" -> {
                // Faceted blue diamond crystal
                path.reset()
                path.moveTo(cx - r * 0.12f, cy - r * 0.86f)
                path.lineTo(cx + r * 0.54f, cy - r * 0.38f)
                path.lineTo(cx + r * 0.48f, cy + r * 0.52f)
                path.lineTo(cx - r * 0.08f, cy + r * 0.86f)
                path.lineTo(cx - r * 0.56f, cy + r * 0.36f)
                path.lineTo(cx - r * 0.48f, cy - r * 0.42f)
                path.close()
                p.shader = LinearGradient(
                    cx - r * 0.6f, cy - r * 0.8f, cx + r * 0.6f, cy + r * 0.8f,
                    intArrayOf(0xFF93C5FD.toInt(), 0xFF3B82F6.toInt(), 0xFF1D4ED8.toInt()),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawPath(path, p)
                p.shader = null
                path.reset()
                path.moveTo(cx - r * 0.12f, cy - r * 0.86f)
                path.lineTo(cx + r * 0.54f, cy - r * 0.38f)
                path.lineTo(cx - r * 0.02f, cy + r * 0.04f)
                path.close()
                p.color = 0x55FFFFFF
                canvas.drawPath(path, p)
            }

            "alternativeto" -> {
                // Blue globe + swap ring emblem
                p.color = 0xFF0EA5E9.toInt()
                canvas.drawCircle(cx, cy, r * 0.78f, p)
                sp.color = Color.WHITE
                sp.strokeWidth = sw * 0.9f
                rect.set(cx - r * 0.42f, cy - r * 0.72f, cx + r * 0.42f, cy + r * 0.72f)
                canvas.drawOval(rect, sp)
                canvas.drawLine(cx - r * 0.72f, cy, cx + r * 0.72f, cy, sp)
                // Swap badge bottom-right
                p.color = 0xFF1D4ED8.toInt()
                canvas.drawCircle(cx + r * 0.42f, cy + r * 0.42f, r * 0.34f, p)
                p.color = Color.WHITE
                canvas.drawLine(cx + r * 0.24f, cy + r * 0.42f, cx + r * 0.60f, cy + r * 0.42f, sp)
            }

            "wolfram" -> {
                // Crimson 12-point Wolfram Spikey star
                path.reset()
                val pts = 12
                for (i in 0 until pts * 2) {
                    val ang = i * PI / pts - PI / 2
                    val rad = if (i % 2 == 0) r * 0.96f else r * 0.46f
                    val px = cx + (cos(ang) * rad).toFloat()
                    val py = cy + (sin(ang) * rad).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                sp.color = 0xFFDC2626.toInt()
                sp.strokeWidth = sw * 0.70f
                canvas.drawPath(path, sp)
                for (i in 0 until pts) {
                    val ang = i * 2 * PI / pts - PI / 2
                    canvas.drawLine(
                        cx, cy,
                        cx + (cos(ang) * r * 0.90f).toFloat(),
                        cy + (sin(ang) * r * 0.90f).toFloat(),
                        sp
                    )
                }
            }

            "kaggle" -> {
                p.color = 0xFF20BEFF.toInt()
                p.typeface = tf
                p.isFakeBoldText = true
                p.textAlign = Paint.Align.CENTER
                p.textSize = s * 0.34f
                canvas.drawText("kaggle", cx, cy + p.textSize * 0.34f, p)
            }

            "harvard_cs50" -> {
                // Crimson shield crest with 3 open white books
                path.reset()
                path.moveTo(cx - r * 0.72f, cy - r * 0.78f)
                path.lineTo(cx + r * 0.72f, cy - r * 0.78f)
                path.lineTo(cx + r * 0.68f, cy + r * 0.08f)
                path.quadTo(cx + r * 0.48f, cy + r * 0.68f, cx, cy + r * 0.90f)
                path.quadTo(cx - r * 0.48f, cy + r * 0.68f, cx - r * 0.68f, cy + r * 0.08f)
                path.close()
                p.color = 0xFFA51C30.toInt()
                canvas.drawPath(path, p)
                p.color = Color.WHITE
                // 3 miniature books
                val bw = r * 0.24f
                val bh = r * 0.22f
                listOf(Pair(-0.28f, -0.34f), Pair(0.28f, -0.34f), Pair(0f, 0.16f)).forEach { (ox, oy) ->
                    val bx = cx + r * ox
                    val by = cy + r * oy
                    canvas.drawRoundRect(RectF(bx - bw, by - bh, bx + bw, by + bh), r * 0.04f, r * 0.04f, p)
                    sp.color = 0xFFA51C30.toInt()
                    sp.strokeWidth = (s * 0.03f).coerceAtLeast(1f)
                    canvas.drawLine(bx, by - bh, bx, by + bh, sp)
                }
            }

            "hubspot" -> {
                // Orange HubSpot sprocket node network
                val col = 0xFFFF7A59.toInt()
                sp.color = col
                sp.strokeWidth = sw * 1.15f
                canvas.drawCircle(cx - r * 0.12f, cy + r * 0.10f, r * 0.40f, sp)
                val n1x = cx + r * 0.44f; val n1y = cy - r * 0.48f
                val n2x = cx - r * 0.64f; val n2y = cy - r * 0.42f
                val n3x = cx + r * 0.42f; val n3y = cy + r * 0.52f
                canvas.drawLine(cx + r * 0.14f, cy - r * 0.18f, n1x, n1y, sp)
                canvas.drawLine(cx - r * 0.40f, cy - r * 0.18f, n2x, n2y, sp)
                canvas.drawLine(cx + r * 0.16f, cy + r * 0.34f, n3x, n3y, sp)
                p.color = col
                canvas.drawCircle(n1x, n1y, r * 0.22f, p)
                canvas.drawCircle(n2x, n2y, r * 0.15f, p)
                canvas.drawCircle(n3x, n3y, r * 0.15f, p)
            }

            "flowcv" -> {
                // Magenta-pink ribbon F monogram
                p.shader = LinearGradient(
                    cx - r, cy - r, cx + r, cy + r,
                    intArrayOf(0xFFBE185D.toInt(), 0xFFEC4899.toInt(), 0xFFF9A8D4.toInt()),
                    null,
                    Shader.TileMode.CLAMP
                )
                path.reset()
                path.moveTo(cx - r * 0.56f, cy - r * 0.72f)
                path.lineTo(cx + r * 0.62f, cy - r * 0.72f)
                path.lineTo(cx + r * 0.38f, cy - r * 0.26f)
                path.lineTo(cx - r * 0.14f, cy - r * 0.26f)
                path.lineTo(cx - r * 0.14f, cy - r * 0.04f)
                path.lineTo(cx + r * 0.42f, cy - r * 0.04f)
                path.lineTo(cx + r * 0.20f, cy + r * 0.32f)
                path.lineTo(cx - r * 0.14f, cy + r * 0.32f)
                path.lineTo(cx - r * 0.14f, cy + r * 0.76f)
                path.lineTo(cx - r * 0.56f, cy + r * 0.76f)
                path.close()
                canvas.drawPath(path, p)
                p.shader = null
            }

            "shutterstock" -> {
                // Red opposing corner brackets [ ]
                sp.color = 0xFFEE2B24.toInt()
                sp.strokeWidth = sw * 1.9f
                // Top-left L
                path.reset()
                path.moveTo(cx + r * 0.14f, cy - r * 0.66f)
                path.lineTo(cx - r * 0.58f, cy - r * 0.66f)
                path.lineTo(cx - r * 0.58f, cy + r * 0.06f)
                canvas.drawPath(path, sp)
                // Bottom-right L
                path.reset()
                path.moveTo(cx - r * 0.14f, cy + r * 0.66f)
                path.lineTo(cx + r * 0.58f, cy + r * 0.66f)
                path.lineTo(cx + r * 0.58f, cy - r * 0.06f)
                canvas.drawPath(path, sp)
            }

            "envato" -> {
                // Lime-green dynamic zigzag brush stroke
                sp.color = 0xFF84CC16.toInt()
                sp.strokeWidth = sw * 2.1f
                path.reset()
                path.moveTo(cx - r * 0.42f, cy - r * 0.62f)
                path.lineTo(cx + r * 0.28f, cy - r * 0.36f)
                path.lineTo(cx - r * 0.42f, cy + r * 0.06f)
                path.lineTo(cx + r * 0.42f, cy + r * 0.26f)
                path.lineTo(cx - r * 0.14f, cy + r * 0.68f)
                canvas.drawPath(path, sp)
            }

            "dribbble" -> {
                // Pink basketball seam emblem
                val pink = 0xFFEA4C89.toInt()
                sp.color = pink
                sp.strokeWidth = sw * 1.05f
                canvas.drawCircle(cx, cy, r * 0.80f, sp)
                rect.set(cx - r * 1.1f, cy - r * 0.48f, cx + r * 0.62f, cy + r * 1.1f)
                canvas.drawArc(rect, -68f, 92f, false, sp)
                rect.set(cx - r * 0.72f, cy - r * 1.25f, cx + r * 0.82f, cy + r * 0.22f)
                canvas.drawArc(rect, 32f, 118f, false, sp)
                rect.set(cx - r * 0.10f, cy - r * 0.88f, cx + r * 1.32f, cy + r * 0.88f)
                canvas.drawArc(rect, 118f, 124f, false, sp)
            }

            else -> {
                // Crisp amber spark / tool glyph fallback
                p.color = 0xFFF5B942.toInt()
                canvas.drawCircle(cx, cy, r * 0.80f, p)
                p.color = 0xFF1A1206.toInt()
                p.typeface = tf
                p.isFakeBoldText = true
                p.textAlign = Paint.Align.CENTER
                p.textSize = s * 0.46f
                canvas.drawText("★", cx, cy + p.textSize * 0.34f, p)
            }
        }
    }

    // ---- Supporting UI glyphs matching video motion scenes ----

    fun drawGoldCoin(canvas: Canvas, cx: Float, cy: Float, r: Float, symbol: String = "৳", tf: Typeface = Typeface.DEFAULT_BOLD) {
        p.shader = LinearGradient(
            cx - r, cy - r, cx + r, cy + r,
            intArrayOf(0xFFFDE68A.toInt(), 0xFFD9972E.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, r, p)
        p.shader = null
        sp.color = 0xFF854D0E.toInt()
        sp.strokeWidth = (r * 0.14f).coerceAtLeast(1.2f)
        canvas.drawCircle(cx, cy, r * 0.80f, sp)
        p.typeface = tf
        p.isFakeBoldText = true
        p.color = 0xFF451A03.toInt()
        p.textAlign = Paint.Align.CENTER
        p.textSize = r * 1.05f
        canvas.drawText(symbol, cx, cy + p.textSize * 0.34f, p)
    }

    fun drawCursorPointer(canvas: Canvas, x: Float, y: Float, size: Float) {
        path.reset()
        path.moveTo(x, y)
        path.lineTo(x, y + size)
        path.lineTo(x + size * 0.28f, y + size * 0.74f)
        path.lineTo(x + size * 0.56f, y + size * 1.06f)
        path.lineTo(x + size * 0.72f, y + size * 0.96f)
        path.lineTo(x + size * 0.44f, y + size * 0.64f)
        path.lineTo(x + size * 0.80f, y + size * 0.62f)
        path.close()
        p.color = Color.WHITE
        canvas.drawPath(path, p)
        sp.color = 0xFF111827.toInt()
        sp.strokeWidth = (size * 0.08f).coerceAtLeast(1.2f)
        canvas.drawPath(path, sp)
    }

    fun drawRedCrossBadge(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        p.color = 0xFFEF4444.toInt()
        canvas.drawCircle(cx, cy, r, p)
        sp.color = Color.WHITE
        sp.strokeWidth = (r * 0.24f).coerceAtLeast(1.8f)
        val d = r * 0.40f
        canvas.drawLine(cx - d, cy - d, cx + d, cy + d, sp)
        canvas.drawLine(cx + d, cy - d, cx - d, cy + d, sp)
    }

    fun drawCheckBadge(canvas: Canvas, cx: Float, cy: Float, r: Float, bgHex: Int = 0xFFF5B942.toInt()) {
        p.color = bgHex
        canvas.drawCircle(cx, cy, r, p)
        sp.color = if (bgHex == 0xFF10B981.toInt()) Color.WHITE else 0xFF161006.toInt()
        sp.strokeWidth = (r * 0.24f).coerceAtLeast(1.8f)
        path.reset()
        path.moveTo(cx - r * 0.42f, cy + r * 0.02f)
        path.lineTo(cx - r * 0.12f, cy + r * 0.34f)
        path.lineTo(cx + r * 0.46f, cy - r * 0.30f)
        canvas.drawPath(path, sp)
    }

    fun drawWarningTriangle(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        path.reset()
        path.moveTo(cx, cy - r)
        path.lineTo(cx + r * 0.96f, cy + r * 0.78f)
        path.lineTo(cx - r * 0.96f, cy + r * 0.78f)
        path.close()
        p.color = 0xFFEF4444.toInt()
        canvas.drawPath(path, p)
        sp.color = Color.WHITE
        sp.strokeWidth = (r * 0.18f).coerceAtLeast(1.4f)
        canvas.drawLine(cx, cy - r * 0.32f, cx, cy + r * 0.22f, sp)
        p.color = Color.WHITE
        canvas.drawCircle(cx, cy + r * 0.48f, r * 0.10f, p)
    }

    private fun drawHeartPath(cx: Float, cy: Float, s: Float) {
        path.reset()
        path.moveTo(cx, cy + s * 0.80f)
        path.cubicTo(cx - s * 1.15f, cy + s * 0.12f, cx - s * 1.05f, cy - s * 0.88f, cx, cy - s * 0.28f)
        path.cubicTo(cx + s * 1.05f, cy - s * 0.88f, cx + s * 1.15f, cy + s * 0.12f, cx, cy + s * 0.80f)
        path.close()
    }

    private fun drawArrowHead(cx: Float, cy: Float, size: Float, deg: Float) {
        canvasSaveDummy()
        path.reset()
        val rad = deg * PI / 180.0
        val a1 = rad + 2.5
        val a2 = rad - 2.5
        path.moveTo(cx + (cos(rad) * size * 0.6).toFloat(), cy + (sin(rad) * size * 0.6).toFloat())
        path.lineTo(cx + (cos(a1) * size * 0.7).toFloat(), cy + (sin(a1) * size * 0.7).toFloat())
        path.lineTo(cx + (cos(a2) * size * 0.7).toFloat(), cy + (sin(a2) * size * 0.7).toFloat())
        path.close()
    }

    private fun canvasSaveDummy() = Unit
}
