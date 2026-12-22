package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.BdDivisionEntry
import com.example.data.BdLocationLevel
import com.example.data.ResolvedBdLocation
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Vector Emblem / Logo renderer for ALL 8 Bangladesh Divisions,
 * plus shield crests for 64 Districts & radar pins for Upazilas/Metro Thanas.
 * Works identically inside live Compose preview & offline MP4 export.
 */
object BangladeshDivisionLogos {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val rect = RectF()

    /**
     * Draws a crisp circular heraldic emblem/logo uniquely designed for each of the 8 divisions.
     */
    fun drawDivisionLogo(
        canvas: Canvas,
        division: BdDivisionEntry,
        cx: Float,
        cy: Float,
        radius: Float,
        t: Float = 0f,
        showPulseRing: Boolean = false
    ) {
        if (radius <= 2f) return
        canvas.save()
        canvas.translate(cx, cy)

        // Optional subtle live pulse halo
        if (showPulseRing) {
            val pulse = 0.5f + 0.5f * sin(t * 4.5f)
            stroke.color = withAlpha(division.accentHex, (90 + pulse * 110).toInt())
            stroke.strokeWidth = (radius * 0.11f).coerceAtLeast(1.5f)
            canvas.drawCircle(0f, 0f, radius * (1.14f + pulse * 0.16f), stroke)
        }

        // Shadow base
        fill.shader = null
        fill.color = 0x55000000
        canvas.drawCircle(0f, radius * 0.08f, radius, fill)

        // Metallic division-colored gradient disc
        val darker = darkenColor(division.colorHex, 0.62f)
        fill.shader = LinearGradient(
            -radius, -radius, radius, radius,
            intArrayOf(division.colorHex, darker),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(0f, 0f, radius, fill)
        fill.shader = null

        // Outer glowing accent rim + inner fine white ring
        stroke.color = division.accentHex
        stroke.strokeWidth = (radius * 0.11f).coerceAtLeast(1.6f)
        canvas.drawCircle(0f, 0f, radius * 0.94f, stroke)

        stroke.color = 0x88FFFFFF.toInt()
        stroke.strokeWidth = (radius * 0.045f).coerceAtLeast(1f)
        canvas.drawCircle(0f, 0f, radius * 0.81f, stroke)

        // Division-specific iconic vector silhouette motif
        when (division.id) {
            "dhaka" -> drawDhakaParliamentMotif(canvas, radius)
            "chattogram" -> drawChattogramAnchorWaveMotif(canvas, radius)
            "rajshahi" -> drawRajshahiMangoCrestMotif(canvas, radius)
            "khulna" -> drawKhulnaSundarbansMotif(canvas, radius)
            "barishal" -> drawBarishalBoatRiverMotif(canvas, radius)
            "sylhet" -> drawSylhetTeaHillsMotif(canvas, radius)
            "rangpur" -> drawRangpurWheatSunMotif(canvas, radius)
            "mymensingh" -> drawMymensinghSunRiverMotif(canvas, radius)
            else -> drawFallbackStar(canvas, radius)
        }

        canvas.restore()
    }

    /**
     * Draws a full emblem + Bengali title pill for a resolved Division/District/Thana.
     */
    fun drawLocationEmblemBadge(
        canvas: Canvas,
        location: ResolvedBdLocation,
        cx: Float,
        cy: Float,
        height: Float,
        typeface: Typeface,
        t: Float = 0f,
        maxWidth: Float = 400f
    ) {
        val logoR = height * 0.38f
        val title = location.displayTitleBn
        val subtitle = when (location.level) {
            BdLocationLevel.DIVISION -> "${location.division.nameEn} Division"
            BdLocationLevel.DISTRICT -> "${location.division.nameBn} বিভাগ"
            BdLocationLevel.THANA, BdLocationLevel.METRO_THANA ->
                "${location.district?.nameBn ?: ""} • ${location.division.nameBn} বিভাগ"
        }

        fill.typeface = typeface
        fill.isFakeBoldText = true
        fill.textAlign = Paint.Align.LEFT
        fill.textSize = (height * 0.34f).coerceIn(12f, 24f)
        val titleW = fill.measureText(title)

        fill.isFakeBoldText = false
        fill.textSize = (height * 0.22f).coerceIn(9.5f, 15f)
        val subW = fill.measureText(subtitle)

        val padLeft = logoR * 2f + height * 0.34f
        val padRight = height * 0.34f
        val totalW = (padLeft + maxOf(titleW, subW) + padRight).coerceIn(height * 2.2f, maxWidth)
        rect.set(cx - totalW * 0.5f, cy - height * 0.5f, cx + totalW * 0.5f, cy + height * 0.5f)

        // Pill body
        fill.color = 0xEA0B1222.toInt()
        canvas.drawRoundRect(rect, height * 0.5f, height * 0.5f, fill)
        stroke.color = location.division.accentHex
        stroke.strokeWidth = 2.4f
        canvas.drawRoundRect(rect, height * 0.5f, height * 0.5f, stroke)

        // Division Logo on left
        drawDivisionLogo(
            canvas = canvas,
            division = location.division,
            cx = rect.left + logoR + height * 0.14f,
            cy = rect.centerY(),
            radius = logoR,
            t = t,
            showPulseRing = false
        )

        val textX = rect.left + padLeft
        fill.color = 0xFFFFFFFF.toInt()
        fill.isFakeBoldText = true
        fill.textSize = (height * 0.34f).coerceIn(12f, 24f)
        canvas.drawText(title, textX, rect.centerY() - height * 0.02f, fill)

        fill.color = location.division.accentHex
        fill.isFakeBoldText = false
        fill.textSize = (height * 0.22f).coerceIn(9.5f, 15f)
        canvas.drawText(subtitle, textX, rect.centerY() + height * 0.27f, fill)
    }

    /**
     * Draws a small district crest shield colored by its division.
     */
    fun drawDistrictShield(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        colorHex: Int,
        accentHex: Int,
        isMetro: Boolean
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        val r = size * 0.5f
        path.reset()
        path.moveTo(0f, -r)
        path.lineTo(r * 0.85f, -r * 0.55f)
        path.lineTo(r * 0.72f, r * 0.35f)
        path.lineTo(0f, r)
        path.lineTo(-r * 0.72f, r * 0.35f)
        path.lineTo(-r * 0.85f, -r * 0.55f)
        path.close()
        fill.color = colorHex
        canvas.drawPath(path, fill)
        stroke.color = accentHex
        stroke.strokeWidth = (size * 0.09f).coerceAtLeast(1.4f)
        canvas.drawPath(path, stroke)

        fill.color = 0xFFFFFFFF.toInt()
        if (isMetro) {
            // Tiny skyline star/crown for metro city districts
            canvas.drawRect(-r * 0.36f, -r * 0.05f, -r * 0.14f, r * 0.38f, fill)
            canvas.drawRect(-r * 0.10f, -r * 0.36f, r * 0.14f, r * 0.38f, fill)
            canvas.drawRect(r * 0.18f, -r * 0.16f, r * 0.38f, r * 0.38f, fill)
        } else {
            canvas.drawCircle(0f, 0f, r * 0.24f, fill)
        }
        canvas.restore()
    }

    // ---------- 8 UNIQUE DIVISION VECTOR MOTIFS ----------

    // 1. ঢাকা: Stylized Red Sun + National Parliament / Shaheed Minar
    private fun drawDhakaParliamentMotif(canvas: Canvas, r: Float) {
        fill.color = 0xFFF42A41.toInt()
        canvas.drawCircle(0f, -r * 0.12f, r * 0.36f, fill)
        fill.color = 0xFFFFFFFF.toInt()
        // Center tall pillar + twin wings (Shaheed Minar / Parliament geometric emblem)
        canvas.drawRect(-r * 0.07f, -r * 0.42f, r * 0.07f, r * 0.38f, fill)
        canvas.drawRect(-r * 0.30f, -r * 0.18f, -r * 0.16f, r * 0.38f, fill)
        canvas.drawRect(r * 0.16f, -r * 0.18f, r * 0.30f, r * 0.38f, fill)
        canvas.drawRect(-r * 0.46f, r * 0.32f, r * 0.46f, r * 0.44f, fill)
    }

    // 2. চট্টগ্রাম: Port Anchor & Sea Waves
    private fun drawChattogramAnchorWaveMotif(canvas: Canvas, r: Float) {
        stroke.color = 0xFFFFFFFF.toInt()
        stroke.strokeWidth = (r * 0.11f).coerceAtLeast(1.4f)
        stroke.strokeCap = Paint.Cap.ROUND
        canvas.drawCircle(0f, -r * 0.32f, r * 0.11f, stroke)
        canvas.drawLine(0f, -r * 0.21f, 0f, r * 0.30f, stroke)
        canvas.drawLine(-r * 0.24f, -r * 0.06f, r * 0.24f, -r * 0.06f, stroke)
        rect.set(-r * 0.34f, -r * 0.05f, r * 0.34f, r * 0.32f)
        canvas.drawArc(rect, 20f, 140f, false, stroke)
        // Golden wave strip
        stroke.color = 0xFFFDE047.toInt()
        stroke.strokeWidth = (r * 0.08f).coerceAtLeast(1.2f)
        path.reset()
        path.moveTo(-r * 0.44f, r * 0.46f)
        path.quadTo(-r * 0.18f, r * 0.34f, 0f, r * 0.46f)
        path.quadTo(r * 0.20f, r * 0.56f, r * 0.44f, r * 0.44f)
        canvas.drawPath(path, stroke)
    }

    // 3. রাজশাহী: Golden Mango & Leaf Crest
    private fun drawRajshahiMangoCrestMotif(canvas: Canvas, r: Float) {
        fill.color = 0xFFFACC15.toInt()
        path.reset()
        path.moveTo(r * 0.05f, -r * 0.32f)
        path.cubicTo(r * 0.44f, -r * 0.22f, r * 0.38f, r * 0.40f, -r * 0.06f, r * 0.44f)
        path.cubicTo(-r * 0.42f, r * 0.46f, -r * 0.34f, -r * 0.26f, r * 0.05f, -r * 0.32f)
        path.close()
        canvas.drawPath(path, fill)
        // Leaf
        fill.color = 0xFF4ADE80.toInt()
        path.reset()
        path.moveTo(r * 0.02f, -r * 0.30f)
        path.quadTo(r * 0.36f, -r * 0.56f, r * 0.44f, -r * 0.34f)
        path.quadTo(r * 0.22f, -r * 0.20f, r * 0.02f, -r * 0.30f)
        path.close()
        canvas.drawPath(path, fill)
        stroke.color = 0xFFFFFFFF.toInt()
        stroke.strokeWidth = (r * 0.07f).coerceAtLeast(1f)
        canvas.drawLine(r * 0.02f, -r * 0.30f, -r * 0.05f, -r * 0.50f, stroke)
    }

    // 4. খুলনা: Sundarbans Tree Crown & River
    private fun drawKhulnaSundarbansMotif(canvas: Canvas, r: Float) {
        fill.color = 0xFFBBF7D0.toInt()
        canvas.drawCircle(0f, -r * 0.20f, r * 0.28f, fill)
        canvas.drawCircle(-r * 0.22f, -r * 0.04f, r * 0.20f, fill)
        canvas.drawCircle(r * 0.22f, -r * 0.04f, r * 0.20f, fill)
        fill.color = 0xFFFDE047.toInt()
        canvas.drawRect(-r * 0.07f, r * 0.08f, r * 0.07f, r * 0.38f, fill)
        stroke.color = 0xFF38BDF8.toInt()
        stroke.strokeWidth = (r * 0.09f).coerceAtLeast(1.2f)
        canvas.drawLine(-r * 0.44f, r * 0.40f, r * 0.44f, r * 0.40f, stroke)
    }

    // 5. বরিশাল: Classic Sailboat on Twin Rivers
    private fun drawBarishalBoatRiverMotif(canvas: Canvas, r: Float) {
        fill.color = 0xFFFFFFFF.toInt()
        path.reset()
        path.moveTo(-r * 0.04f, -r * 0.44f)
        path.lineTo(r * 0.30f, r * 0.14f)
        path.lineTo(-r * 0.04f, r * 0.14f)
        path.close()
        canvas.drawPath(path, fill)
        fill.color = 0xFF34D399.toInt()
        path.reset()
        path.moveTo(-r * 0.10f, -r * 0.32f)
        path.lineTo(-r * 0.30f, r * 0.14f)
        path.lineTo(-r * 0.10f, r * 0.14f)
        path.close()
        canvas.drawPath(path, fill)
        // Hull
        fill.color = 0xFFFDE047.toInt()
        path.reset()
        path.moveTo(-r * 0.44f, r * 0.18f)
        path.lineTo(r * 0.44f, r * 0.18f)
        path.lineTo(r * 0.28f, r * 0.36f)
        path.lineTo(-r * 0.28f, r * 0.36f)
        path.close()
        canvas.drawPath(path, fill)
        stroke.color = 0xFFBAE6FD.toInt()
        stroke.strokeWidth = (r * 0.08f).coerceAtLeast(1.1f)
        canvas.drawLine(-r * 0.42f, r * 0.46f, r * 0.42f, r * 0.46f, stroke)
    }

    // 6. সিলেট: Twin Rolling Tea Hills & Leaf
    private fun drawSylhetTeaHillsMotif(canvas: Canvas, r: Float) {
        fill.color = 0xFFA3E635.toInt()
        path.reset()
        path.moveTo(-r * 0.50f, r * 0.34f)
        path.quadTo(-r * 0.16f, -r * 0.22f, r * 0.16f, r * 0.34f)
        path.close()
        canvas.drawPath(path, fill)
        fill.color = 0xFF4ADE80.toInt()
        path.reset()
        path.moveTo(-r * 0.10f, r * 0.34f)
        path.quadTo(r * 0.22f, -r * 0.18f, r * 0.50f, r * 0.34f)
        path.close()
        canvas.drawPath(path, fill)
        // Tea leaf bud on top
        fill.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(0f, -r * 0.30f, r * 0.13f, fill)
        path.reset()
        path.moveTo(0f, -r * 0.44f)
        path.quadTo(r * 0.24f, -r * 0.50f, r * 0.28f, -r * 0.26f)
        path.quadTo(r * 0.10f, -r * 0.20f, 0f, -r * 0.44f)
        canvas.drawPath(path, fill)
    }

    // 7. রংপুর: Rising Golden Sun Rays & Heritage Arch
    private fun drawRangpurWheatSunMotif(canvas: Canvas, r: Float) {
        fill.color = 0xFFFBBF24.toInt()
        canvas.drawCircle(0f, -r * 0.08f, r * 0.26f, fill)
        stroke.color = 0xFFFDE68A.toInt()
        stroke.strokeWidth = (r * 0.07f).coerceAtLeast(1.1f)
        stroke.strokeCap = Paint.Cap.ROUND
        for (i in 0 until 7) {
            val ang = Math.toRadians(180.0 + i * 30.0)
            canvas.drawLine(
                (cos(ang) * r * 0.34f).toFloat(),
                -r * 0.08f + (sin(ang) * r * 0.34f).toFloat(),
                (cos(ang) * r * 0.48f).toFloat(),
                -r * 0.08f + (sin(ang) * r * 0.48f).toFloat(),
                stroke
            )
        }
        fill.color = 0xFFFFFFFF.toInt()
        canvas.drawRoundRect(RectF(-r * 0.46f, r * 0.16f, r * 0.46f, r * 0.36f), 4f, 4f, fill)
    }

    // 8. ময়মনসিংহ: Brahmaputra Waves & Crescent Glow
    private fun drawMymensinghSunRiverMotif(canvas: Canvas, r: Float) {
        fill.color = 0xFF22D3EE.toInt()
        canvas.drawCircle(0f, -r * 0.12f, r * 0.26f, fill)
        stroke.color = 0xFFFFFFFF.toInt()
        stroke.strokeWidth = (r * 0.09f).coerceAtLeast(1.2f)
        stroke.strokeCap = Paint.Cap.ROUND
        for (row in 0..1) {
            val yy = r * 0.20f + row * r * 0.20f
            path.reset()
            path.moveTo(-r * 0.42f, yy)
            path.quadTo(-r * 0.18f, yy - r * 0.11f, 0f, yy)
            path.quadTo(r * 0.18f, yy + r * 0.11f, r * 0.42f, yy)
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawFallbackStar(canvas: Canvas, r: Float) {
        fill.color = 0xFFFFFFFF.toInt()
        path.reset()
        for (i in 0 until 10) {
            val ang = (i * PI / 5.0) - PI / 2.0
            val rad = if (i % 2 == 0) r * 0.44f else r * 0.20f
            val px = (cos(ang) * rad).toFloat()
            val py = (sin(ang) * rad).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        canvas.drawPath(path, fill)
    }

    private fun darkenColor(color: Int, factor: Float): Int = Color.argb(
        Color.alpha(color),
        (Color.red(color) * factor).toInt().coerceIn(0, 255),
        (Color.green(color) * factor).toInt().coerceIn(0, 255),
        (Color.blue(color) * factor).toInt().coerceIn(0, 255)
    )

    private fun withAlpha(color: Int, alpha: Int): Int = Color.argb(
        alpha.coerceIn(0, 255),
        Color.red(color),
        Color.green(color),
        Color.blue(color)
    )
}
