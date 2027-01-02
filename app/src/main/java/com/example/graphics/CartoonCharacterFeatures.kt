package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.data.CharacterExpression
import com.example.graphics.FullBodyCharacterRig.Headgear
import com.example.graphics.FullBodyCharacterRig.PropType
import com.example.graphics.FullBodyCharacterRig.RoleSpec
import kotlin.math.abs
import kotlin.math.sin

/**
 * Shared 2D flat-vector Bangladeshi cartoon feature renderer.
 * Draws crisp dark-ink outlines, big expressive white-sclera eyes with glossy pupils,
 * varied hairstyles (spiky, parted, senior bald-sided, grey-streaked, ponytail/bun),
 * modest hijabs with chest drapes, checkered gamcha headbands, tupi, beards,
 * round/square black-rimmed glasses, expressive mouths, and bold-outlined props.
 */
internal object CartoonCharacterFeatures {

    const val INK: Int = 0xFF1B1410.toInt()
    const val MOUTH_DARK: Int = 0xFF5A1A1A.toInt()
    const val TONGUE_CORAL: Int = 0xFFE05A5A.toInt()
    const val CHEEK_BLUSH: Int = 0x4CE86A6A
    const val SWEAT_BLUE: Int = 0xFF38BDF8.toInt()

    enum class HairStyle {
        SPIKY_YOUTH,
        SIDE_PARTED,
        SENIOR_BALD_SIDES,
        LEADER_GREY_STREAKED,
        FEMALE_PONYTAIL,
        FEMALE_BUN,
        FEMALE_SHOULDER
    }

    fun inkPaint(outlineW: Float): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = outlineW
        color = INK
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    fun drawOutlinedRoundRect(
        canvas: Canvas,
        rect: RectF,
        rx: Float,
        ry: Float,
        fillColor: Int,
        fillPaint: Paint,
        outlinePaint: Paint
    ) {
        fillPaint.shader = null
        fillPaint.color = fillColor
        canvas.drawRoundRect(rect, rx, ry, fillPaint)
        canvas.drawRoundRect(rect, rx, ry, outlinePaint)
    }

    fun drawOutlinedCircle(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        fillColor: Int,
        fillPaint: Paint,
        outlinePaint: Paint
    ) {
        fillPaint.shader = null
        fillPaint.color = fillColor
        canvas.drawCircle(cx, cy, r, fillPaint)
        canvas.drawCircle(cx, cy, r, outlinePaint)
    }

    fun drawOutlinedOval(
        canvas: Canvas,
        rect: RectF,
        fillColor: Int,
        fillPaint: Paint,
        outlinePaint: Paint
    ) {
        fillPaint.shader = null
        fillPaint.color = fillColor
        canvas.drawOval(rect, fillPaint)
        canvas.drawOval(rect, outlinePaint)
    }

    fun drawOutlinedPath(
        canvas: Canvas,
        path: Path,
        fillColor: Int,
        fillPaint: Paint,
        outlinePaint: Paint
    ) {
        fillPaint.shader = null
        fillPaint.color = fillColor
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, outlinePaint)
    }

    /**
     * Picks distinct authentic South-Asian cartoon hairstyles based on character role & age.
     */
    fun hairStyleFor(spec: RoleSpec): HairStyle {
        val id = spec.id.lowercase()
        return when {
            spec.isFemale && (id.contains("girl") || id.contains("young_woman") || id.contains("student")) ->
                HairStyle.FEMALE_PONYTAIL
            spec.isFemale && (id.contains("mother") || id.contains("grand") || id.contains("teacher")) ->
                HairStyle.FEMALE_BUN
            spec.isFemale -> HairStyle.FEMALE_SHOULDER
            id == "grandfather" || id == "senior" || id == "village_elder" ->
                HairStyle.SENIOR_BALD_SIDES
            id.contains("politician") || id.contains("minister") || id.contains("mp") ||
                id.contains("chairman") || id.contains("leader") || id.contains("judge") ->
                HairStyle.LEADER_GREY_STREAKED
            id in setOf("youth", "student", "student_youth_leader", "political_worker", "lazy_frustrated",
                "hacker", "scammer", "thief", "extortionist", "freelancer", "delivery", "baby_child", "boy") ||
                id.contains("worker") || id.contains("activist") ->
                HairStyle.SPIKY_YOUTH
            else -> HairStyle.SIDE_PARTED
        }
    }

    /**
     * Draws warm South-Asian skin tones harmonized with the reference illustrations.
     */
    fun resolveSkinColor(spec: RoleSpec): Int {
        // Respect custom distinct skin hexes if provided, otherwise keep rich warm flat tones
        val base = spec.skinHex
        if (base != 0xFFD9A077.toInt()) return base
        val id = spec.id.lowercase()
        return when {
            id.contains("farmer") || id.contains("rickshaw") || id.contains("worker") ||
                id.contains("labor") || id.contains("construction") -> 0xFFB97848.toInt()
            id.contains("grandfather") || id.contains("grandmother") || id.contains("senior") ||
                id.contains("elder") || id.contains("huzur") || id.contains("imam") -> 0xFFC98D60.toInt()
            id.contains("mother") || id.contains("sister") || id.contains("bride") ||
                id.contains("young_woman") || id.contains("nurse") || id.contains("child") -> 0xFFECBB90.toInt()
            else -> 0xFFE2A877.toInt()
        }
    }

    /**
     * Draws back-layer hair, hijab dome, or saree pallu behind ears and face oval.
     */
    fun drawHeadBackLayer(
        canvas: Canvas,
        spec: RoleSpec,
        headR: Float,
        hairStyle: HairStyle,
        fillPaint: Paint,
        ink: Paint,
        path: Path
    ) {
        when (spec.headgear) {
            Headgear.HIJAB, Headgear.SAREE_PALLU, Headgear.VEIL_GHOMTA -> {
                // Iconic rounded modest dome hijab framing face + flowing side drapes
                val drapeColor = when (spec.headgear) {
                    Headgear.VEIL_GHOMTA -> spec.topHex
                    Headgear.SAREE_PALLU -> spec.topHex
                    else -> if (spec.topHex == 0xFFF0F9FF.toInt()) 0xFF1D4ED8.toInt() else darken(spec.topHex, 0.96f)
                }
                path.reset()
                path.moveTo(-headR * 1.18f, headR * 1.38f)
                path.lineTo(-headR * 1.18f, -headR * 0.05f)
                path.cubicTo(
                    -headR * 1.18f, -headR * 1.50f,
                    headR * 1.18f, -headR * 1.50f,
                    headR * 1.18f, -headR * 0.05f
                )
                path.lineTo(headR * 1.18f, headR * 1.38f)
                path.quadTo(0f, headR * 1.16f, -headR * 1.18f, headR * 1.38f)
                path.close()
                drawOutlinedPath(canvas, path, drapeColor, fillPaint, ink)
            }
            else -> {
                when (hairStyle) {
                    HairStyle.FEMALE_PONYTAIL -> {
                        // Sleek side ponytail drooping cleanly behind ear
                        path.reset()
                        path.moveTo(headR * 0.72f, -headR * 0.25f)
                        path.quadTo(headR * 1.36f, headR * 0.12f, headR * 1.06f, headR * 1.08f)
                        path.quadTo(headR * 0.78f, headR * 0.85f, headR * 0.72f, headR * 0.22f)
                        path.close()
                        drawOutlinedPath(canvas, path, spec.hairHex, fillPaint, ink)
                        // Hair dome
                        drawOutlinedCircle(canvas, 0f, -headR * 0.14f, headR * 1.05f, spec.hairHex, fillPaint, ink)
                    }
                    HairStyle.FEMALE_BUN -> {
                        // Classic South-Asian top/back bun (খোঁপা)
                        drawOutlinedCircle(canvas, 0f, -headR * 1.02f, headR * 0.42f, spec.hairHex, fillPaint, ink)
                        drawOutlinedCircle(canvas, 0f, -headR * 0.14f, headR * 1.04f, spec.hairHex, fillPaint, ink)
                    }
                    HairStyle.FEMALE_SHOULDER -> {
                        // Shoulder-length bob frame
                        val rect = RectF(-headR * 1.08f, -headR * 1.12f, headR * 1.08f, headR * 1.10f)
                        drawOutlinedRoundRect(canvas, rect, headR * 0.90f, headR * 0.65f, spec.hairHex, fillPaint, ink)
                    }
                    HairStyle.SENIOR_BALD_SIDES -> {
                        // White hair tufts flanking bald crown (matches grandfather in ref #1!)
                        if (spec.headgear == Headgear.NONE) {
                            val sideColor = 0xFFECEFF4.toInt()
                            path.reset()
                            path.moveTo(-headR * 1.04f, -headR * 0.34f)
                            path.quadTo(-headR * 1.10f, headR * 0.18f, -headR * 0.86f, headR * 0.28f)
                            path.lineTo(-headR * 0.76f, -headR * 0.38f)
                            path.close()
                            drawOutlinedPath(canvas, path, sideColor, fillPaint, ink)

                            path.reset()
                            path.moveTo(headR * 1.04f, -headR * 0.34f)
                            path.quadTo(headR * 1.10f, headR * 0.18f, headR * 0.86f, headR * 0.28f)
                            path.lineTo(headR * 0.76f, -headR * 0.38f)
                            path.close()
                            drawOutlinedPath(canvas, path, sideColor, fillPaint, ink)
                        }
                    }
                    else -> {
                        // Back hair silhouette cap
                        drawOutlinedOval(
                            canvas,
                            RectF(-headR * 0.99f, -headR * 1.09f, headR * 0.99f, headR * 0.42f),
                            spec.hairHex,
                            fillPaint,
                            ink
                        )
                    }
                }
            }
        }
    }

    /**
     * Draws ears with crisp inner ear curve stroke.
     */
    fun drawEars(
        canvas: Canvas,
        headR: Float,
        skinColor: Int,
        fillPaint: Paint,
        ink: Paint
    ) {
        val earR = headR * 0.22f
        val earY = headR * 0.04f
        drawOutlinedCircle(canvas, -headR * 0.94f, earY, earR, skinColor, fillPaint, ink)
        drawOutlinedCircle(canvas, headR * 0.94f, earY, earR, skinColor, fillPaint, ink)
        // Tiny inner-ear curve
        val prevW = ink.strokeWidth
        ink.strokeWidth = (prevW * 0.65f).coerceAtLeast(1.1f)
        canvas.drawArc(
            RectF(-headR * 1.02f, earY - earR * 0.48f, -headR * 0.84f, earY + earR * 0.48f),
            120f, 120f, false, ink
        )
        canvas.drawArc(
            RectF(headR * 0.84f, earY - earR * 0.48f, headR * 1.02f, earY + earR * 0.48f),
            -60f, 120f, false, ink
        )
        ink.strokeWidth = prevW
    }

    /**
     * Draws front-layer hair cap, hijab inner headband, tupi, cap, gamcha headband, etc.
     */
    fun drawFrontHairAndHeadgear(
        canvas: Canvas,
        spec: RoleSpec,
        headR: Float,
        hairStyle: HairStyle,
        fillPaint: Paint,
        ink: Paint,
        stroke: Paint,
        path: Path,
        t: Float
    ) {
        when (spec.headgear) {
            Headgear.HIJAB, Headgear.SAREE_PALLU, Headgear.VEIL_GHOMTA -> {
                // Inner contrasting forehead band (signature look from refs #1, #2, #12!)
                val bandColor = when {
                    spec.headgear == Headgear.VEIL_GHOMTA -> spec.accentHex
                    spec.topHex == 0xFFF0F9FF.toInt() -> 0xFF38BDF8.toInt()
                    else -> lighten(spec.topHex, 1.28f)
                }
                path.reset()
                path.moveTo(-headR * 0.96f, -headR * 0.28f)
                path.cubicTo(
                    -headR * 0.86f, -headR * 1.08f,
                    headR * 0.86f, -headR * 1.08f,
                    headR * 0.96f, -headR * 0.28f
                )
                path.quadTo(0f, -headR * 0.72f, -headR * 0.96f, -headR * 0.28f)
                path.close()
                drawOutlinedPath(canvas, path, bandColor, fillPaint, ink)
            }
            Headgear.TUPI -> {
                // Crisp rounded Muslim skullcap (টুপি) with subtle horizontal stitch band
                val tupiRect = RectF(-headR * 0.95f, -headR * 1.18f, headR * 0.95f, -headR * 0.14f)
                path.reset()
                path.arcTo(tupiRect, 180f, 180f, true)
                path.close()
                drawOutlinedPath(canvas, path, 0xFFF8FAFC.toInt(), fillPaint, ink)
                // Horizontal stitched rim
                path.reset()
                path.moveTo(-headR * 0.95f, -headR * 0.62f)
                path.quadTo(0f, -headR * 0.74f, headR * 0.95f, -headR * 0.62f)
                val prevW = ink.strokeWidth
                ink.strokeWidth = (prevW * 0.65f).coerceAtLeast(1.1f)
                canvas.drawPath(path, ink)
                // Subtle vertical embroidery ticks
                for (i in -3..3) {
                    val tx = i * headR * 0.24f
                    canvas.drawLine(tx, -headR * 0.66f, tx, -headR * 0.78f, ink)
                }
                ink.strokeWidth = prevW
            }
            Headgear.TURBAN -> {
                drawOutlinedRoundRect(
                    canvas,
                    RectF(-headR * 1.12f, -headR * 1.30f, headR * 1.12f, -headR * 0.42f),
                    headR * 0.44f, headR * 0.44f,
                    0xFFF8FAFC.toInt(), fillPaint, ink
                )
                stroke.color = 0xFF059669.toInt()
                stroke.strokeWidth = headR * 0.12f
                canvas.drawLine(-headR * 0.98f, -headR * 0.86f, headR * 0.98f, -headR * 0.74f, stroke)
            }
            Headgear.GAMCHA_HEAD -> {
                // Tied rural worker gamcha headband with knot bow & animated sweat drop (matches ref #13!)
                val baseColor = if (spec.id.contains("farmer")) 0xFFF8FAFC.toInt() else 0xFFEA580C.toInt()
                val stripeColor = if (spec.id.contains("farmer")) 0xFF64748B.toInt() else 0xFFFFFFFF.toInt()
                drawOutlinedRoundRect(
                    canvas,
                    RectF(-headR * 0.97f, -headR * 0.98f, headR * 0.97f, -headR * 0.44f),
                    headR * 0.22f, headR * 0.22f,
                    baseColor, fillPaint, ink
                )
                // Crisp vertical woven gamcha stripes
                stroke.color = stripeColor
                stroke.strokeWidth = (headR * 0.055f).coerceAtLeast(1.2f)
                for (i in -3..3) {
                    val sx = i * headR * 0.24f
                    canvas.drawLine(sx, -headR * 0.95f, sx, -headR * 0.47f, stroke)
                }
                // Little side knot tail
                path.reset()
                path.moveTo(headR * 0.86f, -headR * 0.72f)
                path.lineTo(headR * 1.24f, -headR * 0.92f)
                path.lineTo(headR * 1.18f, -headR * 0.60f)
                path.close()
                drawOutlinedPath(canvas, path, baseColor, fillPaint, ink)
                // Cartoon blue sweat drop sliding on temple
                val swY = -headR * 0.40f + ((t * 0.9f) % 1f) * headR * 0.14f
                path.reset()
                path.moveTo(headR * 0.82f, swY - headR * 0.22f)
                path.quadTo(headR * 1.00f, swY + headR * 0.06f, headR * 0.82f, swY + headR * 0.12f)
                path.quadTo(headR * 0.64f, swY + headR * 0.06f, headR * 0.82f, swY - headR * 0.22f)
                path.close()
                drawOutlinedPath(canvas, path, SWEAT_BLUE, fillPaint, ink)
            }
            Headgear.POLICE_CAP, Headgear.PILOT_CAP, Headgear.WHITE_CAP -> {
                val capColor = when (spec.headgear) {
                    Headgear.WHITE_CAP -> 0xFFFFFFFF.toInt()
                    Headgear.PILOT_CAP -> 0xFF1E293B.toInt()
                    else -> 0xFF1E3A8A.toInt()
                }
                drawOutlinedRoundRect(
                    canvas,
                    RectF(-headR * 1.06f, -headR * 1.22f, headR * 1.06f, -headR * 0.46f),
                    headR * 0.26f, headR * 0.26f,
                    capColor, fillPaint, ink
                )
                drawOutlinedRoundRect(
                    canvas,
                    RectF(-headR * 0.98f, -headR * 0.56f, headR * 1.12f, -headR * 0.36f),
                    headR * 0.08f, headR * 0.08f,
                    0xFF111827.toInt(), fillPaint, ink
                )
                drawOutlinedCircle(canvas, 0f, -headR * 0.84f, headR * 0.18f, 0xFFFACC15.toInt(), fillPaint, ink)
            }
            Headgear.BERET_RED_GREEN -> {
                path.reset()
                path.arcTo(RectF(-headR * 1.08f, -headR * 1.26f, headR * 1.08f, -headR * 0.22f), 180f, 180f, true)
                path.close()
                drawOutlinedPath(canvas, path, 0xFFDC2626.toInt(), fillPaint, ink)
                drawOutlinedRoundRect(
                    canvas,
                    RectF(-headR * 0.98f, -headR * 0.62f, headR * 0.98f, -headR * 0.42f),
                    6f, 6f, 0xFF006A4E.toInt(), fillPaint, ink
                )
            }
            Headgear.BANDANA_BLACK, Headgear.BANDANA_PARTY -> {
                val bandC = if (spec.headgear == Headgear.BANDANA_BLACK) 0xFF18181B.toInt() else spec.accentHex
                drawOutlinedRoundRect(
                    canvas,
                    RectF(-headR * 1.00f, -headR * 1.08f, headR * 1.00f, -headR * 0.46f),
                    headR * 0.18f, headR * 0.18f, bandC, fillPaint, ink
                )
            }
            Headgear.MATAL_HAT -> {
                path.reset()
                path.moveTo(-headR * 1.65f, -headR * 0.42f)
                path.lineTo(0f, -headR * 1.48f)
                path.lineTo(headR * 1.65f, -headR * 0.42f)
                path.close()
                drawOutlinedPath(canvas, path, 0xFFD97706.toInt(), fillPaint, ink)
                // Bamboo weave bands
                val prevW = ink.strokeWidth
                ink.strokeWidth = (prevW * 0.55f).coerceAtLeast(1f)
                canvas.drawLine(-headR * 1.15f, -headR * 0.72f, headR * 1.15f, -headR * 0.72f, ink)
                canvas.drawLine(-headR * 0.62f, -headR * 1.06f, headR * 0.62f, -headR * 1.06f, ink)
                ink.strokeWidth = prevW
            }
            Headgear.ARMY_HELMET, Headgear.FIRE_HELMET, Headgear.HARD_HAT -> {
                val helmC = when (spec.headgear) {
                    Headgear.FIRE_HELMET -> 0xFFDC2626.toInt()
                    Headgear.HARD_HAT -> 0xFFFACC15.toInt()
                    else -> 0xFF166534.toInt()
                }
                path.reset()
                path.arcTo(RectF(-headR * 1.12f, -headR * 1.24f, headR * 1.12f, headR * 0.08f), 180f, 180f, true)
                path.close()
                drawOutlinedPath(canvas, path, helmC, fillPaint, ink)
                drawOutlinedRoundRect(
                    canvas,
                    RectF(-headR * 1.18f, -headR * 0.58f, headR * 1.18f, -headR * 0.38f),
                    headR * 0.08f, headR * 0.08f, darken(helmC, 0.88f), fillPaint, ink
                )
            }
            Headgear.GRAD_CAP -> {
                path.reset()
                path.moveTo(0f, -headR * 1.38f)
                path.lineTo(headR * 1.36f, -headR * 0.90f)
                path.lineTo(0f, -headR * 0.50f)
                path.lineTo(-headR * 1.36f, -headR * 0.90f)
                path.close()
                drawOutlinedPath(canvas, path, 0xFF1E293B.toInt(), fillPaint, ink)
                stroke.color = 0xFFFACC15.toInt()
                stroke.strokeWidth = (headR * 0.085f).coerceAtLeast(2f)
                canvas.drawLine(headR * 1.12f, -headR * 0.86f, headR * 1.12f, -headR * 0.24f, stroke)
                fillPaint.color = 0xFFFACC15.toInt()
                canvas.drawCircle(headR * 1.12f, -headR * 0.20f, headR * 0.09f, fillPaint)
            }
            Headgear.CROWN -> {
                path.reset()
                path.moveTo(-headR * 0.86f, -headR * 0.54f)
                path.lineTo(-headR * 0.96f, -headR * 1.32f)
                path.lineTo(-headR * 0.36f, -headR * 0.92f)
                path.lineTo(0f, -headR * 1.48f)
                path.lineTo(headR * 0.36f, -headR * 0.92f)
                path.lineTo(headR * 0.96f, -headR * 1.32f)
                path.lineTo(headR * 0.86f, -headR * 0.54f)
                path.close()
                drawOutlinedPath(canvas, path, 0xFFFACC15.toInt(), fillPaint, ink)
                drawOutlinedCircle(canvas, 0f, -headR * 0.88f, headR * 0.14f, 0xFFDC2626.toInt(), fillPaint, ink)
            }
            Headgear.HEADSET -> {
                stroke.color = INK
                stroke.strokeWidth = (headR * 0.18f).coerceAtLeast(3f)
                canvas.drawArc(RectF(-headR * 1.04f, -headR * 1.12f, headR * 1.04f, headR * 0.58f), 180f, 180f, false, stroke)
                drawOutlinedRoundRect(canvas, RectF(-headR * 1.20f, -headR * 0.20f, -headR * 0.80f, headR * 0.30f), 8f, 8f, 0xFF22D3EE.toInt(), fillPaint, ink)
                drawOutlinedRoundRect(canvas, RectF(headR * 0.80f, -headR * 0.20f, headR * 1.20f, headR * 0.30f), 8f, 8f, 0xFF22D3EE.toInt(), fillPaint, ink)
            }
            Headgear.SPORT_BAND -> {
                drawOutlinedRoundRect(
                    canvas,
                    RectF(-headR * 0.98f, -headR * 0.74f, headR * 0.98f, -headR * 0.50f),
                    4f, 4f, spec.accentHex, fillPaint, ink
                )
            }
            else -> {
                drawFrontHairCap(canvas, spec, headR, hairStyle, fillPaint, ink, path)
            }
        }
    }

    private fun drawFrontHairCap(
        canvas: Canvas,
        spec: RoleSpec,
        headR: Float,
        style: HairStyle,
        fillPaint: Paint,
        ink: Paint,
        path: Path
    ) {
        when (style) {
            HairStyle.SPIKY_YOUTH -> {
                // Iconic spiky black hair matching refs #1, #2, #4, #5, #11, #13!
                path.reset()
                path.moveTo(-headR * 0.94f, -headR * 0.24f)
                path.quadTo(-headR * 1.06f, -headR * 0.78f, -headR * 0.70f, -headR * 0.98f)
                path.lineTo(-headR * 0.58f, -headR * 1.38f)
                path.lineTo(-headR * 0.22f, -headR * 1.08f)
                path.lineTo(0f, -headR * 1.50f)
                path.lineTo(headR * 0.28f, -headR * 1.08f)
                path.lineTo(headR * 0.62f, -headR * 1.34f)
                path.lineTo(headR * 0.74f, -headR * 0.92f)
                path.quadTo(headR * 1.04f, -headR * 0.72f, headR * 0.94f, -headR * 0.22f)
                path.quadTo(headR * 0.36f, -headR * 0.68f, 0f, -headR * 0.66f)
                path.quadTo(-headR * 0.42f, -headR * 0.68f, -headR * 0.94f, -headR * 0.24f)
                path.close()
                drawOutlinedPath(canvas, path, spec.hairHex, fillPaint, ink)
            }
            HairStyle.SENIOR_BALD_SIDES -> {
                // Intentionally bald shiny top matching grandfather in ref #1 (subtle highlight sheen)
                fillPaint.color = 0x33FFFFFF
                canvas.drawOval(RectF(-headR * 0.36f, -headR * 0.88f, headR * 0.30f, -headR * 0.62f), fillPaint)
            }
            HairStyle.LEADER_GREY_STREAKED -> {
                // Distinguished leader hair with grey temple streaks (matches ref #9!)
                path.reset()
                path.moveTo(-headR * 0.95f, -headR * 0.20f)
                path.cubicTo(-headR * 1.04f, -headR * 1.24f, headR * 1.04f, -headR * 1.24f, headR * 0.95f, -headR * 0.20f)
                path.quadTo(headR * 0.56f, -headR * 0.64f, -headR * 0.16f, -headR * 0.66f)
                path.quadTo(-headR * 0.64f, -headR * 0.62f, -headR * 0.95f, -headR * 0.20f)
                path.close()
                drawOutlinedPath(canvas, path, 0xFF262626.toInt(), fillPaint, ink)
                // Clean vertical silver streak highlights
                val prevW = ink.strokeWidth
                val streak = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFCBD5E1.toInt()
                    strokeWidth = (headR * 0.055f).coerceAtLeast(1.2f)
                    strokeCap = Paint.Cap.ROUND
                }
                for (i in -3..3) {
                    val sx = i * headR * 0.24f
                    canvas.drawLine(sx, -headR * 0.94f, sx * 0.92f, -headR * 0.68f, streak)
                }
                ink.strokeWidth = prevW
            }
            HairStyle.FEMALE_PONYTAIL, HairStyle.FEMALE_BUN, HairStyle.FEMALE_SHOULDER -> {
                // Soft rounded parting over forehead (matches girl in ref #1 & woman in ref #14!)
                path.reset()
                path.moveTo(-headR * 0.96f, -headR * 0.14f)
                path.cubicTo(-headR * 1.02f, -headR * 1.22f, headR * 1.02f, -headR * 1.22f, headR * 0.96f, -headR * 0.14f)
                path.quadTo(headR * 0.52f, -headR * 0.64f, 0f, -headR * 0.68f)
                path.quadTo(-headR * 0.56f, -headR * 0.64f, -headR * 0.96f, -headR * 0.14f)
                path.close()
                drawOutlinedPath(canvas, path, spec.hairHex, fillPaint, ink)
            }
            HairStyle.SIDE_PARTED -> {
                // Crisp neatly combed side-parted hair (matches refs #3, #6, #7, #8, #14!)
                path.reset()
                path.moveTo(-headR * 0.95f, -headR * 0.18f)
                path.cubicTo(-headR * 1.05f, -headR * 1.22f, headR * 1.05f, -headR * 1.22f, headR * 0.95f, -headR * 0.18f)
                path.quadTo(headR * 0.45f, -headR * 0.66f, -headR * 0.18f, -headR * 0.68f)
                path.lineTo(-headR * 0.34f, -headR * 0.56f)
                path.quadTo(-headR * 0.68f, -headR * 0.56f, -headR * 0.95f, -headR * 0.18f)
                path.close()
                drawOutlinedPath(canvas, path, spec.hairHex, fillPaint, ink)
            }
        }
    }

    /**
     * Draws iconic big round white-sclera cartoon eyes, glossy iris + catch-light,
     * cheek blush, U-curved nose, expressive eyebrows, glasses, beard, moustache & lip-sync mouth.
     */
    fun drawCartoonFace(
        canvas: Canvas,
        spec: RoleSpec,
        headR: Float,
        t: Float,
        beat: Float,
        expression: CharacterExpression,
        isSpeaking: Boolean,
        fillPaint: Paint,
        ink: Paint,
        stroke: Paint,
        path: Path,
        laughingEyes: Boolean = false,
        showSweatDrop: Boolean = false
    ) {
        val eyeY = -headR * 0.08f
        val eyeOff = headR * 0.35f
        val blink = (t % 3.7f) > 3.55f

        // Soft warm rosy cheek blush ovals (for friendly warmth matching refs #1, #3, #8, #13)
        if (!spec.beard) {
            fillPaint.color = CHEEK_BLUSH
            canvas.drawOval(
                RectF(-headR * 0.72f, headR * 0.14f, -headR * 0.34f, headR * 0.34f),
                fillPaint
            )
            canvas.drawOval(
                RectF(headR * 0.34f, headR * 0.14f, headR * 0.72f, headR * 0.34f),
                fillPaint
            )
        }

        // Bindi (টিপ) for Mother / Bride / Saree Women
        if (spec.hasBindi) {
            drawOutlinedCircle(canvas, 0f, -headR * 0.38f, headR * 0.085f, 0xFFDC2626.toInt(), fillPaint, ink)
        }

        // Subtle living eye gaze sway when speaking
        val gazeX = if (isSpeaking) sin(t * 1.4f) * headR * 0.045f else 0f

        if (spec.hasSunglasses) {
            val lRect = RectF(-headR * 0.74f, eyeY - headR * 0.22f, -headR * 0.07f, eyeY + headR * 0.20f)
            val rRect = RectF(headR * 0.07f, eyeY - headR * 0.22f, headR * 0.74f, eyeY + headR * 0.20f)
            drawOutlinedRoundRect(canvas, lRect, headR * 0.12f, headR * 0.12f, 0xFF0F172A.toInt(), fillPaint, ink)
            drawOutlinedRoundRect(canvas, rRect, headR * 0.12f, headR * 0.12f, 0xFF0F172A.toInt(), fillPaint, ink)
            canvas.drawLine(-headR * 0.07f, eyeY - headR * 0.03f, headR * 0.07f, eyeY - headR * 0.03f, ink)
            // Cool diagonal shine
            stroke.color = 0x88FFFFFF.toInt()
            stroke.strokeWidth = headR * 0.055f
            canvas.drawLine(-headR * 0.56f, eyeY - headR * 0.12f, -headR * 0.38f, eyeY + headR * 0.08f, stroke)
            canvas.drawLine(headR * 0.24f, eyeY - headR * 0.12f, headR * 0.42f, eyeY + headR * 0.08f, stroke)
        } else if (laughingEyes) {
            // Iconic happy laughing closed-arc ^ ^ eyes (matches ref #3!)
            val prevW = ink.strokeWidth
            ink.strokeWidth = (headR * 0.105f).coerceAtLeast(2.0f)
            canvas.drawArc(
                RectF(-eyeOff - headR * 0.18f, eyeY - headR * 0.12f, -eyeOff + headR * 0.18f, eyeY + headR * 0.18f),
                195f, 150f, false, ink
            )
            canvas.drawArc(
                RectF(eyeOff - headR * 0.18f, eyeY - headR * 0.12f, eyeOff + headR * 0.18f, eyeY + headR * 0.18f),
                195f, 150f, false, ink
            )
            ink.strokeWidth = prevW
        } else if (blink || expression == CharacterExpression.DUA_PRAYER) {
            val prevW = ink.strokeWidth
            ink.strokeWidth = (headR * 0.095f).coerceAtLeast(1.8f)
            if (expression == CharacterExpression.DUA_PRAYER) {
                canvas.drawArc(
                    RectF(-eyeOff - headR * 0.17f, eyeY - headR * 0.06f, -eyeOff + headR * 0.17f, eyeY + headR * 0.16f),
                    15f, 150f, false, ink
                )
                canvas.drawArc(
                    RectF(eyeOff - headR * 0.17f, eyeY - headR * 0.06f, eyeOff + headR * 0.17f, eyeY + headR * 0.16f),
                    15f, 150f, false, ink
                )
            } else {
                canvas.drawLine(-eyeOff - headR * 0.16f, eyeY, -eyeOff + headR * 0.16f, eyeY, ink)
                canvas.drawLine(eyeOff - headR * 0.16f, eyeY, eyeOff + headR * 0.16f, eyeY, ink)
            }
            ink.strokeWidth = prevW
        } else {
            // Iconic big round white sclera + dark outlined iris + white catch-light dot!
            val isShocked = expression == CharacterExpression.SHOCKED
            val sclRx = headR * (if (isShocked) 0.225f else 0.195f)
            val sclRy = headR * (if (isShocked) 0.245f else 0.215f)
            val prevW = ink.strokeWidth
            ink.strokeWidth = (prevW * 0.90f).coerceAtLeast(1.3f)

            drawOutlinedOval(
                canvas,
                RectF(-eyeOff - sclRx, eyeY - sclRy, -eyeOff + sclRx, eyeY + sclRy),
                Color.WHITE, fillPaint, ink
            )
            drawOutlinedOval(
                canvas,
                RectF(eyeOff - sclRx, eyeY - sclRy, eyeOff + sclRx, eyeY + sclRy),
                Color.WHITE, fillPaint, ink
            )
            ink.strokeWidth = prevW

            val pupilR = headR * (if (isShocked) 0.095f else 0.105f)
            val extraGazeX = when (expression) {
                CharacterExpression.WHISPERING_PLOT -> headR * 0.09f
                else -> 0f
            }
            val extraGazeY = when (expression) {
                CharacterExpression.SILENT_SUFFERING -> headR * 0.06f
                else -> headR * 0.01f
            }
            fillPaint.color = 0xFF3A2418.toInt()
            canvas.drawCircle(-eyeOff + gazeX + extraGazeX, eyeY + extraGazeY, pupilR * 1.16f, fillPaint)
            canvas.drawCircle(eyeOff + gazeX + extraGazeX, eyeY + extraGazeY, pupilR * 1.16f, fillPaint)
            fillPaint.color = INK
            canvas.drawCircle(-eyeOff + gazeX + extraGazeX, eyeY + extraGazeY, pupilR * 0.88f, fillPaint)
            canvas.drawCircle(eyeOff + gazeX + extraGazeX, eyeY + extraGazeY, pupilR * 0.88f, fillPaint)

            // Crisp 3D Pixar-style dual glossy specular catch-lights
            fillPaint.color = Color.WHITE
            canvas.drawCircle(-eyeOff + gazeX + extraGazeX + pupilR * 0.36f, eyeY + extraGazeY - pupilR * 0.32f, pupilR * 0.36f, fillPaint)
            canvas.drawCircle(eyeOff + gazeX + extraGazeX + pupilR * 0.36f, eyeY + extraGazeY - pupilR * 0.32f, pupilR * 0.36f, fillPaint)
            fillPaint.color = 0xCCFFFFFF.toInt()
            canvas.drawCircle(-eyeOff + gazeX + extraGazeX - pupilR * 0.28f, eyeY + extraGazeY + pupilR * 0.30f, pupilR * 0.16f, fillPaint)
            canvas.drawCircle(eyeOff + gazeX + extraGazeX - pupilR * 0.28f, eyeY + extraGazeY + pupilR * 0.30f, pupilR * 0.16f, fillPaint)
        }

        // Round black-rimmed or rectangular glasses (matches refs #1, #8, #9, #10, #12, #14!)
        if (spec.glasses && !spec.hasSunglasses) {
            val prevW = ink.strokeWidth
            ink.strokeWidth = (headR * 0.075f).coerceAtLeast(1.5f)
            val useRect = spec.id.contains("politician") || spec.id.contains("minister") ||
                spec.id.contains("leader") || spec.id.contains("teacher") || spec.id.contains("doctor")
            if (useRect) {
                val gl = RectF(-eyeOff - headR * 0.28f, eyeY - headR * 0.23f, -eyeOff + headR * 0.28f, eyeY + headR * 0.23f)
                val gr = RectF(eyeOff - headR * 0.28f, eyeY - headR * 0.23f, eyeOff + headR * 0.28f, eyeY + headR * 0.23f)
                canvas.drawRoundRect(gl, headR * 0.08f, headR * 0.08f, ink)
                canvas.drawRoundRect(gr, headR * 0.08f, headR * 0.08f, ink)
                canvas.drawLine(gl.right, eyeY - headR * 0.04f, gr.left, eyeY - headR * 0.04f, ink)
                canvas.drawLine(gl.left, eyeY - headR * 0.04f, -headR * 0.92f, eyeY - headR * 0.02f, ink)
                canvas.drawLine(gr.right, eyeY - headR * 0.04f, headR * 0.92f, eyeY - headR * 0.02f, ink)
            } else {
                val gr = headR * 0.27f
                canvas.drawCircle(-eyeOff, eyeY, gr, ink)
                canvas.drawCircle(eyeOff, eyeY, gr, ink)
                canvas.drawLine(-eyeOff + gr, eyeY, eyeOff - gr, eyeY, ink)
                canvas.drawLine(-eyeOff - gr, eyeY, -headR * 0.92f, eyeY - headR * 0.02f, ink)
                canvas.drawLine(eyeOff + gr, eyeY, headR * 0.92f, eyeY - headR * 0.02f, ink)
            }
            ink.strokeWidth = prevW
        }

        // Expressive thick eyebrows
        val browBaseY = eyeY - headR * 0.31f
        val browBounce = if (isSpeaking) abs(sin(t * 4.2f)) * headR * 0.055f else 0f
        stroke.color = if (spec.hairHex == 0xFF94A3B8.toInt()) 0xFF475569.toInt() else spec.hairHex
        stroke.strokeWidth = (headR * 0.095f).coerceAtLeast(1.8f)
        stroke.strokeCap = Paint.Cap.ROUND
        when (expression) {
            CharacterExpression.SHOCKED -> {
                val lift = headR * 0.12f + browBounce
                canvas.drawLine(-eyeOff - headR * 0.19f, browBaseY - lift, -eyeOff + headR * 0.16f, browBaseY - lift - headR * 0.06f, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY - lift - headR * 0.06f, eyeOff + headR * 0.19f, browBaseY - lift, stroke)
            }
            CharacterExpression.SERIOUS -> {
                canvas.drawLine(-eyeOff - headR * 0.19f, browBaseY - headR * 0.04f, -eyeOff + headR * 0.16f, browBaseY + headR * 0.06f, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY + headR * 0.06f, eyeOff + headR * 0.19f, browBaseY - headR * 0.04f, stroke)
            }
            CharacterExpression.SPEECH_RALLY, CharacterExpression.ANGRY_WARNING -> {
                val dip = headR * 0.12f + browBounce * 0.5f
                canvas.drawLine(-eyeOff - headR * 0.21f, browBaseY - headR * 0.10f, -eyeOff + headR * 0.17f, browBaseY + dip, stroke)
                canvas.drawLine(eyeOff - headR * 0.17f, browBaseY + dip, eyeOff + headR * 0.21f, browBaseY - headR * 0.10f, stroke)
            }
            CharacterExpression.SAD_CRYING -> {
                canvas.drawLine(-eyeOff - headR * 0.19f, browBaseY + headR * 0.08f, -eyeOff + headR * 0.16f, browBaseY - headR * 0.09f, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY - headR * 0.09f, eyeOff + headR * 0.19f, browBaseY + headR * 0.08f, stroke)
                // Animated cartoon teardrops
                val dropFrac = (t * 1.4f) % 1f
                fillPaint.color = Color.argb(((1f - dropFrac * 0.6f) * 235).toInt(), 56, 189, 248)
                canvas.drawCircle(-eyeOff, eyeY + headR * (0.24f + dropFrac * 0.34f), headR * 0.085f, fillPaint)
                canvas.drawCircle(eyeOff, eyeY + headR * (0.22f + ((dropFrac + 0.5f) % 1f) * 0.32f), headR * 0.075f, fillPaint)
            }
            CharacterExpression.WIPING_TEARS -> {
                canvas.drawLine(-eyeOff - headR * 0.19f, browBaseY + headR * 0.09f, -eyeOff + headR * 0.16f, browBaseY - headR * 0.10f, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY - headR * 0.10f, eyeOff + headR * 0.19f, browBaseY + headR * 0.09f, stroke)
                // Flowing tears + dabbing saree end (আঁচল) / handkerchief near cheek
                val dropFrac = (t * 1.6f) % 1f
                fillPaint.color = Color.argb(((1f - dropFrac * 0.55f) * 240).toInt(), 56, 189, 248)
                canvas.drawCircle(-eyeOff, eyeY + headR * (0.22f + dropFrac * 0.38f), headR * 0.09f, fillPaint)
                canvas.drawCircle(eyeOff, eyeY + headR * (0.20f + ((dropFrac + 0.45f) % 1f) * 0.34f), headR * 0.085f, fillPaint)
                val wipeSwing = sin(t * 4.5f) * headR * 0.06f
                val clothColor = if (spec.isFemale) lighten(spec.topHex, 1.15f) else 0xFFF8FAFC.toInt()
                path.reset()
                path.moveTo(-headR * 0.18f, eyeY + headR * 0.18f + wipeSwing)
                path.lineTo(-headR * 0.72f, eyeY + headR * 0.50f + wipeSwing)
                path.lineTo(-headR * 0.62f, eyeY + headR * 0.78f + wipeSwing)
                path.lineTo(-headR * 0.24f, eyeY + headR * 0.46f + wipeSwing)
                path.close()
                drawOutlinedPath(canvas, path, clothColor, fillPaint, ink)
            }
            CharacterExpression.SILENT_SUFFERING,
            CharacterExpression.BUSINESS_LOSS_DESPAIR -> {
                canvas.drawLine(-eyeOff - headR * 0.20f, browBaseY + headR * 0.06f, -eyeOff + headR * 0.16f, browBaseY - headR * 0.08f, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY - headR * 0.08f, eyeOff + headR * 0.20f, browBaseY + headR * 0.06f, stroke)
                // Soft sombre forehead shade line indicating quiet grief/regret or business loss despair
                fillPaint.color = if (expression == CharacterExpression.BUSINESS_LOSS_DESPAIR) 0x337F1D1D else 0x260F172A
                canvas.drawOval(RectF(-headR * 0.78f, -headR * 0.62f, headR * 0.78f, -headR * 0.10f), fillPaint)
                if (expression == CharacterExpression.BUSINESS_LOSS_DESPAIR) {
                    val dropFrac = (t * 1.4f) % 1f
                    fillPaint.color = SWEAT_BLUE
                    canvas.drawCircle(headR * 0.80f, -headR * 0.26f + dropFrac * headR * 0.28f, headR * 0.075f, fillPaint)
                }
            }
            CharacterExpression.BUSINESS_COMEBACK_IDEA -> {
                canvas.drawLine(-eyeOff - headR * 0.19f, browBaseY - headR * 0.04f, -eyeOff + headR * 0.17f, browBaseY - headR * 0.10f, stroke)
                canvas.drawLine(eyeOff - headR * 0.17f, browBaseY - headR * 0.10f, eyeOff + headR * 0.19f, browBaseY - headR * 0.04f, stroke)
                // Glowing idea lightbulb popping above head!
                val bobBulb = sin(t * 4.6f) * headR * 0.09f
                val bx = headR * 1.05f
                val by = -headR * 1.18f + bobBulb
                fillPaint.color = 0x55FACC15
                canvas.drawCircle(bx, by, headR * 0.42f, fillPaint)
                drawOutlinedCircle(canvas, bx, by, headR * 0.24f, 0xFFFACC15.toInt(), fillPaint, ink)
                drawOutlinedRoundRect(canvas, RectF(bx - headR * 0.11f, by + headR * 0.20f, bx + headR * 0.11f, by + headR * 0.36f), 3f, 3f, 0xFF94A3B8.toInt(), fillPaint, ink)
                // Hard-work sweat drop
                fillPaint.color = SWEAT_BLUE
                canvas.drawCircle(-headR * 0.78f, -headR * 0.18f, headR * 0.065f, fillPaint)
            }
            CharacterExpression.BUSINESS_VICTORY_TRIUMPH -> {
                val lift = headR * 0.10f + browBounce
                canvas.drawArc(RectF(-eyeOff - headR * 0.19f, browBaseY - lift - headR * 0.08f, -eyeOff + headR * 0.17f, browBaseY - lift + headR * 0.12f), 195f, 150f, false, stroke)
                canvas.drawArc(RectF(eyeOff - headR * 0.17f, browBaseY - lift - headR * 0.08f, eyeOff + headR * 0.19f, browBaseY - lift + headR * 0.12f), 195f, 150f, false, stroke)
                // Golden triumph sparkles flanking head
                val sp = 0.75f + 0.25f * abs(sin(t * 5.2f))
                fillPaint.color = 0xFFFACC15.toInt()
                canvas.drawCircle(-headR * 1.12f, -headR * 0.92f, headR * 0.11f * sp, fillPaint)
                canvas.drawCircle(headR * 1.12f, -headR * 0.92f, headR * 0.11f * sp, fillPaint)
            }
            CharacterExpression.COMFORTING_CARE -> {
                canvas.drawArc(RectF(-eyeOff - headR * 0.19f, browBaseY - headR * 0.08f, -eyeOff + headR * 0.17f, browBaseY + headR * 0.10f), 195f, 150f, false, stroke)
                canvas.drawArc(RectF(eyeOff - headR * 0.17f, browBaseY - headR * 0.08f, eyeOff + headR * 0.19f, browBaseY + headR * 0.10f), 195f, 150f, false, stroke)
            }
            CharacterExpression.WHISPERING_PLOT -> {
                canvas.drawLine(-eyeOff - headR * 0.20f, browBaseY - headR * 0.04f, -eyeOff + headR * 0.17f, browBaseY + headR * 0.08f, stroke)
                canvas.drawLine(eyeOff - headR * 0.17f, browBaseY + headR * 0.04f, eyeOff + headR * 0.20f, browBaseY - headR * 0.06f, stroke)
            }
            CharacterExpression.DUA_PRAYER -> {
                canvas.drawArc(RectF(-eyeOff - headR * 0.18f, browBaseY - headR * 0.06f, -eyeOff + headR * 0.16f, browBaseY + headR * 0.10f), 195f, 150f, false, stroke)
                canvas.drawArc(RectF(eyeOff - headR * 0.16f, browBaseY - headR * 0.06f, eyeOff + headR * 0.18f, browBaseY + headR * 0.10f), 195f, 150f, false, stroke)
            }
            CharacterExpression.THINKING_CONFUSED -> {
                canvas.drawLine(-eyeOff - headR * 0.19f, browBaseY, -eyeOff + headR * 0.16f, browBaseY - headR * 0.02f, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY - headR * 0.15f, eyeOff + headR * 0.19f, browBaseY - headR * 0.08f, stroke)
                fillPaint.color = 0xFFFACC15.toInt()
                fillPaint.textAlign = Paint.Align.CENTER
                fillPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                fillPaint.textSize = headR * 0.96f
                val bobQ = sin(t * 4.2f) * headR * 0.10f
                canvas.drawText("?", headR * 1.15f, -headR * 1.05f + bobQ, fillPaint)
            }
            CharacterExpression.HAPPY -> {
                val lift = headR * 0.08f + browBounce
                canvas.drawArc(RectF(-eyeOff - headR * 0.19f, browBaseY - lift - headR * 0.08f, -eyeOff + headR * 0.17f, browBaseY - lift + headR * 0.12f), 195f, 150f, false, stroke)
                canvas.drawArc(RectF(eyeOff - headR * 0.17f, browBaseY - lift - headR * 0.08f, eyeOff + headR * 0.19f, browBaseY - lift + headR * 0.12f), 195f, 150f, false, stroke)
            }
            CharacterExpression.CONFIDENT -> {
                val lift = headR * 0.05f + browBounce * 0.4f
                canvas.drawLine(-eyeOff - headR * 0.20f, browBaseY - lift + headR * 0.02f, -eyeOff + headR * 0.17f, browBaseY - lift - headR * 0.05f, stroke)
                canvas.drawLine(eyeOff - headR * 0.17f, browBaseY - lift - headR * 0.05f, eyeOff + headR * 0.20f, browBaseY - lift + headR * 0.02f, stroke)
                // Subtle golden confidence gleam on right side
                val gl = 0.72f + 0.28f * abs(sin(t * 3.8f))
                fillPaint.color = 0xCC10B981.toInt()
                canvas.drawCircle(headR * 1.06f, -headR * 0.86f, headR * 0.09f * gl, fillPaint)
                fillPaint.color = 0xFFFDE047.toInt()
                canvas.drawCircle(headR * 1.20f, -headR * 0.68f, headR * 0.06f * gl, fillPaint)
            }
            else -> {
                val lift = browBounce * 0.6f
                canvas.drawLine(-eyeOff - headR * 0.19f, browBaseY - lift, -eyeOff + headR * 0.16f, browBaseY - lift, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY - lift, eyeOff + headR * 0.19f, browBaseY - lift, stroke)
            }
        }

        // Cute simple U-curved cartoon nose (exact signature detail across refs #3-#14!)
        val prevW = ink.strokeWidth
        ink.strokeWidth = (prevW * 0.80f).coerceAtLeast(1.2f)
        path.reset()
        path.moveTo(-headR * 0.02f, headR * 0.02f)
        path.quadTo(headR * 0.09f, headR * 0.19f, -headR * 0.04f, headR * 0.24f)
        canvas.drawPath(path, ink)
        ink.strokeWidth = prevW

        // Beard (drawn cleanly with rounded outline, matches refs #8, #10, #12!)
        if (spec.beard) {
            val beardColor = when {
                spec.id == "grandfather" || spec.id == "senior" || spec.id == "village_elder" -> 0xFFF1F5F9.toInt()
                else -> spec.hairHex
            }
            path.reset()
            path.moveTo(-headR * 0.78f, headR * 0.20f)
            path.cubicTo(-headR * 0.86f, headR * 1.15f, -headR * 0.30f, headR * 1.38f, 0f, headR * 1.40f)
            path.cubicTo(headR * 0.30f, headR * 1.38f, headR * 0.86f, headR * 1.15f, headR * 0.78f, headR * 0.20f)
            path.quadTo(0f, headR * 0.66f, -headR * 0.78f, headR * 0.20f)
            path.close()
            drawOutlinedPath(canvas, path, beardColor, fillPaint, ink)
        }

        // Handlebar / neat curved moustache (matches refs #1, #4, #5, #9, #13!)
        if (spec.hasMoustache) {
            val stacheColor = when {
                spec.id == "grandfather" || spec.id == "senior" -> 0xFFF1F5F9.toInt()
                else -> spec.hairHex
            }
            path.reset()
            path.moveTo(0f, headR * 0.26f)
            path.quadTo(-headR * 0.30f, headR * 0.18f, -headR * 0.44f, headR * 0.42f)
            path.quadTo(-headR * 0.20f, headR * 0.44f, 0f, headR * 0.36f)
            path.quadTo(headR * 0.20f, headR * 0.44f, headR * 0.44f, headR * 0.42f)
            path.quadTo(headR * 0.30f, headR * 0.18f, 0f, headR * 0.26f)
            path.close()
            drawOutlinedPath(canvas, path, stacheColor, fillPaint, ink)
        }

        // Animated nervous/shocked blue sweat drop on temple (matches ref #4!)
        if (showSweatDrop || expression == CharacterExpression.SHOCKED) {
            val dropBob = abs(sin(t * 3.8f)) * headR * 0.09f
            val sx = -headR * 0.62f
            val sy = -headR * 0.36f + dropBob
            path.reset()
            path.moveTo(sx, sy - headR * 0.18f)
            path.quadTo(sx + headR * 0.14f, sy + headR * 0.02f, sx, sy + headR * 0.12f)
            path.quadTo(sx - headR * 0.14f, sy + headR * 0.02f, sx, sy - headR * 0.18f)
            path.close()
            drawOutlinedPath(canvas, path, SWEAT_BLUE, fillPaint, ink)
            fillPaint.color = 0xAAFFFFFF.toInt()
            canvas.drawCircle(sx - headR * 0.03f, sy - headR * 0.01f, headR * 0.035f, fillPaint)
        }

        // Mask or expressive cartoon lip-sync mouth
        if (spec.headgear == Headgear.MASK_BLACK || spec.headgear == Headgear.SURGICAL_MASK) {
            val maskC = if (spec.headgear == Headgear.SURGICAL_MASK) 0xFF38BDF8.toInt() else 0xFF18181B.toInt()
            drawOutlinedRoundRect(
                canvas,
                RectF(-headR * 0.78f, headR * 0.14f, headR * 0.78f, headR * 0.88f),
                headR * 0.16f, headR * 0.16f, maskC, fillPaint, ink
            )
        } else {
            drawCartoonMouth(canvas, headR, t, beat, expression, isSpeaking, fillPaint, ink, laughingMouth = laughingEyes)
        }
    }

    private fun drawCartoonMouth(
        canvas: Canvas,
        headR: Float,
        t: Float,
        beat: Float,
        expression: CharacterExpression,
        isSpeaking: Boolean,
        fillPaint: Paint,
        ink: Paint,
        laughingMouth: Boolean = false
    ) {
        val mY = headR * 0.50f
        val prevW = ink.strokeWidth
        ink.strokeWidth = (headR * 0.085f).coerceAtLeast(1.6f)

        val cadenceBeat = 0.18f + 0.44f * abs(sin(t * 7.2f)) * (0.65f + 0.35f * abs(sin(t * 2.9f)))
        // Real audio RMS amplitude drives lip-sync directly whenever audio energy is present
        val audioDriven = beat.coerceIn(0f, 1f)
        val activeBeat = if (isSpeaking) {
            if (audioDriven > 0.08f) (audioDriven * 1.22f).coerceIn(0.14f, 1f) else cadenceBeat
        } else 0.04f
        val syllableOsc = 0.56f + 0.44f * abs(sin(t * 10.8f))
        val vowelCycle = (t * 5.2f) % 4f
        val talk = if (activeBeat < 0.12f) 0.05f else (activeBeat * syllableOsc).coerceIn(0.08f, 1f)

        when {
            laughingMouth -> {
                // Big hearty laughing D-mouth with white teeth & coral tongue (matches ref #3!)
                val bounce = abs(sin(t * 8.2f)) * headR * 0.045f
                val rw = headR * 0.33f
                val rh = headR * 0.34f + bounce
                val mRect = RectF(-rw, mY - rh * 0.42f, rw, mY + rh * 0.85f)
                val path = Path().apply {
                    addArc(mRect, 0f, 180f)
                    close()
                }
                drawOutlinedPath(canvas, path, MOUTH_DARK, fillPaint, ink)
                fillPaint.color = Color.WHITE
                canvas.drawRect(-rw * 0.72f, mY + rh * 0.16f, rw * 0.72f, mY + rh * 0.30f, fillPaint)
                fillPaint.color = TONGUE_CORAL
                canvas.drawCircle(0f, mY + rh * 0.56f, headR * 0.12f, fillPaint)
            }
            expression == CharacterExpression.SHOCKED -> {
                // Iconic startled big vertical O-mouth with maroon interior & tongue (refs #2, #4, #10!)
                val rw = headR * 0.20f
                val rh = headR * 0.29f
                val mRect = RectF(-rw, mY - rh * 0.72f, rw, mY + rh * 0.78f)
                drawOutlinedOval(canvas, mRect, MOUTH_DARK, fillPaint, ink)
                fillPaint.color = TONGUE_CORAL
                canvas.drawArc(RectF(-rw * 0.72f, mY + rh * 0.05f, rw * 0.72f, mY + rh * 0.74f), 0f, 180f, true, fillPaint)
            }
            (expression == CharacterExpression.ANGRY_WARNING || expression == CharacterExpression.SPEECH_RALLY) && isSpeaking -> {
                // Dramatic shouting/accusing wide mouth (matches ref #1!)
                val mh = headR * (0.34f + 0.16f * talk)
                val rw = headR * 0.35f
                val mRect = RectF(-rw, mY - mh * 0.52f, rw, mY + mh * 0.62f)
                drawOutlinedOval(canvas, mRect, MOUTH_DARK, fillPaint, ink)
                fillPaint.color = Color.WHITE
                canvas.drawRect(-rw * 0.62f, mY - mh * 0.34f, rw * 0.62f, mY - mh * 0.16f, fillPaint)
                fillPaint.color = TONGUE_CORAL
                canvas.drawCircle(0f, mY + mh * 0.30f, headR * 0.125f, fillPaint)
            }
            expression == CharacterExpression.SAD_CRYING ||
                expression == CharacterExpression.WIPING_TEARS ||
                expression == CharacterExpression.SILENT_SUFFERING ||
                expression == CharacterExpression.BUSINESS_LOSS_DESPAIR -> {
                // Expressive downturned frown (refs #2, #13!)
                canvas.drawArc(
                    RectF(-headR * 0.30f, mY - headR * 0.02f, headR * 0.30f, mY + headR * 0.34f),
                    200f, 140f, false, ink
                )
            }
            expression == CharacterExpression.WHISPERING_PLOT && !isSpeaking -> {
                // Subtle scheming side smirk
                canvas.drawArc(
                    RectF(-headR * 0.14f, mY - headR * 0.14f, headR * 0.36f, mY + headR * 0.14f),
                    0f, 130f, false, ink
                )
            }
            (expression == CharacterExpression.COMFORTING_CARE || expression == CharacterExpression.DUA_PRAYER) && !isSpeaking -> {
                // Gentle serene soft smile
                canvas.drawArc(
                    RectF(-headR * 0.28f, mY - headR * 0.18f, headR * 0.28f, mY + headR * 0.14f),
                    18f, 144f, false, ink
                )
            }
            expression == CharacterExpression.CONFIDENT && (!isSpeaking || talk < 0.24f) -> {
                // Assured slight upward confident smirk
                canvas.drawArc(
                    RectF(-headR * 0.26f, mY - headR * 0.18f, headR * 0.34f, mY + headR * 0.16f),
                    8f, 138f, false, ink
                )
            }
            !isSpeaking || (expression == CharacterExpression.HAPPY && talk < 0.28f) -> {
                // Clean warm cartoon smile arc
                canvas.drawArc(
                    RectF(-headR * 0.32f, mY - headR * 0.22f, headR * 0.32f, mY + headR * 0.18f),
                    12f, 156f, false, ink
                )
            }
            talk < 0.19f -> {
                // Viseme 1: Bilabial closed consonant (ম/প/ব)
                canvas.drawArc(
                    RectF(-headR * 0.25f, mY - headR * 0.05f, headR * 0.25f, mY + headR * 0.09f),
                    8f, 164f, false, ink
                )
            }
            vowelCycle < 0.9f && talk < 0.56f -> {
                // Viseme 2: Narrow wide-corner EE/E (ই/ঈ/এ)
                val mh = headR * (0.14f + 0.08f * talk)
                val mRect = RectF(-headR * 0.31f, mY - mh * 0.52f, headR * 0.31f, mY + mh * 0.52f)
                drawOutlinedRoundRect(canvas, mRect, mh, mh, MOUTH_DARK, fillPaint, ink)
                fillPaint.color = Color.WHITE
                canvas.drawRect(-headR * 0.23f, mY - mh * 0.36f, headR * 0.23f, mY + mh * 0.06f, fillPaint)
            }
            vowelCycle in 0.9f..1.75f && talk >= 0.30f -> {
                // Viseme 3: Tight rounded OO (উ/ঊ)
                val rw = headR * (0.12f + 0.04f * talk)
                val rh = headR * (0.15f + 0.05f * talk)
                drawOutlinedOval(canvas, RectF(-rw, mY - rh * 0.65f, rw, mY + rh * 0.65f), MOUTH_DARK, fillPaint, ink)
                fillPaint.color = TONGUE_CORAL
                canvas.drawCircle(0f, mY + rh * 0.22f, rw * 0.50f, fillPaint)
            }
            vowelCycle in 1.75f..2.65f && talk >= 0.42f -> {
                // Viseme 4: Tall rounded O (ও/অ)
                val rw = headR * (0.17f + 0.05f * talk)
                val rh = headR * (0.22f + 0.08f * talk)
                drawOutlinedOval(canvas, RectF(-rw, mY - rh * 0.72f, rw, mY + rh * 0.72f), MOUTH_DARK, fillPaint, ink)
                fillPaint.color = TONGUE_CORAL
                canvas.drawCircle(0f, mY + rh * 0.28f, rw * 0.58f, fillPaint)
            }
            talk < 0.58f -> {
                // Soft mid syllable
                val mh = headR * (0.18f + 0.12f * talk)
                val mRect = RectF(-headR * 0.28f, mY - mh * 0.55f, headR * 0.28f, mY + mh * 0.55f)
                drawOutlinedRoundRect(canvas, mRect, mh, mh, MOUTH_DARK, fillPaint, ink)
                fillPaint.color = Color.WHITE
                canvas.drawRect(-headR * 0.18f, mY - mh * 0.42f, headR * 0.18f, mY - mh * 0.12f, fillPaint)
            }
            else -> {
                // Viseme 5: Wide expressive open AA (আ)
                val mh = headR * (0.30f + 0.14f * talk)
                val mRect = RectF(-headR * 0.33f, mY - mh * 0.46f, headR * 0.33f, mY + mh * 0.66f)
                val path = Path().apply {
                    addArc(mRect, 0f, 180f)
                    close()
                }
                drawOutlinedPath(canvas, path, MOUTH_DARK, fillPaint, ink)
                fillPaint.color = Color.WHITE
                canvas.drawRect(-headR * 0.23f, mY + mh * 0.04f, headR * 0.23f, mY + mh * 0.20f, fillPaint)
                fillPaint.color = TONGUE_CORAL
                canvas.drawCircle(0f, mY + mh * 0.44f, headR * 0.115f, fillPaint)
            }
        }
        ink.strokeWidth = prevW
    }

    /**
     * Draws bold-outlined flat-vector cartoon props matching the reference style.
     */
    fun drawOutlinedProp(
        canvas: Canvas,
        prop: PropType,
        x: Float,
        y: Float,
        s: Float,
        fillPaint: Paint,
        ink: Paint,
        stroke: Paint
    ) {
        when (prop) {
            PropType.MIC -> {
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.11f, y - s * 0.56f, x + s * 0.11f, y + s * 0.18f), 6f, 6f, 0xFF334155.toInt(), fillPaint, ink)
                drawOutlinedCircle(canvas, x, y - s * 0.66f, s * 0.25f, 0xFF94A3B8.toInt(), fillPaint, ink)
            }
            PropType.LAPTOP -> {
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.48f, y - s * 0.44f, x + s * 0.48f, y + s * 0.14f), 8f, 8f, 0xFF334155.toInt(), fillPaint, ink)
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.37f, y - s * 0.34f, x + s * 0.37f, y + s * 0.04f), 4f, 4f, 0xFF93C5FD.toInt(), fillPaint, ink)
            }
            PropType.PHONE, PropType.WALKIE_TALKIE -> {
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.21f, y - s * 0.44f, x + s * 0.21f, y + s * 0.14f), 7f, 7f, 0xFF1E293B.toInt(), fillPaint, ink)
                val screenC = if (prop == PropType.PHONE) 0xFF93C5FD.toInt() else 0xFF4ADE80.toInt()
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.14f, y - s * 0.35f, x + s * 0.14f, y + s * 0.05f), 4f, 4f, screenC, fillPaint, ink)
            }
            PropType.NID_CARD -> {
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.42f, y - s * 0.32f, x + s * 0.42f, y + s * 0.24f), 6f, 6f, Color.WHITE, fillPaint, ink)
                fillPaint.color = 0xFF006A4E.toInt()
                canvas.drawRect(x - s * 0.38f, y - s * 0.28f, x + s * 0.38f, y - s * 0.12f, fillPaint)
                fillPaint.color = 0xFF60A5FA.toInt()
                canvas.drawRect(x - s * 0.30f, y - s * 0.06f, x - s * 0.06f, y + s * 0.14f, fillPaint)
            }
            PropType.BOOK_BAG, PropType.CLIPBOARD_FILE, PropType.TASBIH_KITAB -> {
                val c = if (prop == PropType.TASBIH_KITAB) 0xFF059669.toInt() else 0xFF3B82F6.toInt()
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.36f, y - s * 0.30f, x + s * 0.36f, y + s * 0.28f), 7f, 7f, c, fillPaint, ink)
                fillPaint.color = 0xFFFDE047.toInt()
                canvas.drawRect(x - s * 0.24f, y - s * 0.09f, x + s * 0.24f, y + s * 0.05f, fillPaint)
            }
            PropType.BANNER_PLACARD -> {
                stroke.color = 0xFF92400E.toInt()
                stroke.strokeWidth = s * 0.13f
                canvas.drawLine(x, y + s * 0.32f, x, y - s * 0.72f, stroke)
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.58f, y - s * 1.18f, x + s * 0.58f, y - s * 0.54f), 8f, 8f, 0xFFDC2626.toInt(), fillPaint, ink)
                fillPaint.color = 0xFFFDE047.toInt()
                canvas.drawRect(x - s * 0.42f, y - s * 0.94f, x + s * 0.42f, y - s * 0.78f, fillPaint)
            }
            PropType.SHIELD -> {
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.36f, y - s * 0.46f, x + s * 0.36f, y + s * 0.30f), 14f, 14f, 0xFF2563EB.toInt(), fillPaint, ink)
                drawOutlinedCircle(canvas, x, y - s * 0.08f, s * 0.14f, 0xFFFACC15.toInt(), fillPaint, ink)
            }
            PropType.TROPHY -> {
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.28f, y - s * 0.56f, x + s * 0.28f, y - s * 0.08f), 8f, 8f, 0xFFFACC15.toInt(), fillPaint, ink)
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.10f, y - s * 0.08f, x + s * 0.10f, y + s * 0.14f), 3f, 3f, 0xFFEAB308.toInt(), fillPaint, ink)
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.26f, y + s * 0.12f, x + s * 0.26f, y + s * 0.26f), 4f, 4f, 0xFF78350F.toInt(), fillPaint, ink)
            }
            PropType.MONEY_BAG, PropType.CASH_BUNDLE, PropType.CANVAS_SACK -> {
                if (prop == PropType.CASH_BUNDLE) {
                    // Neat green cash stack with cream band (exact match to farmer in ref #4!)
                    drawOutlinedRoundRect(canvas, RectF(x - s * 0.44f, y - s * 0.26f, x + s * 0.44f, y + s * 0.24f), 7f, 7f, 0xFF6EE7B7.toInt(), fillPaint, ink)
                    drawOutlinedRoundRect(canvas, RectF(x - s * 0.12f, y - s * 0.26f, x + s * 0.12f, y + s * 0.24f), 2f, 2f, 0xFFFEF3C7.toInt(), fillPaint, ink)
                    fillPaint.color = 0xFF065F46.toInt()
                    fillPaint.textAlign = Paint.Align.CENTER
                    fillPaint.textSize = s * 0.28f
                    fillPaint.isFakeBoldText = true
                    canvas.drawText("৳", x, y + s * 0.09f, fillPaint)
                } else {
                    val bagC = if (prop == PropType.CANVAS_SACK) 0xFFD6B485.toInt() else 0xFF22C55E.toInt()
                    drawOutlinedRoundRect(canvas, RectF(x - s * 0.34f, y - s * 0.26f, x + s * 0.34f, y + s * 0.34f), s * 0.26f, s * 0.26f, bagC, fillPaint, ink)
                    fillPaint.color = INK
                    fillPaint.textAlign = Paint.Align.CENTER
                    fillPaint.textSize = s * 0.40f
                    fillPaint.isFakeBoldText = true
                    canvas.drawText("৳", x, y + s * 0.18f, fillPaint)
                }
            }
            PropType.GAVEL, PropType.WRENCH, PropType.OAR, PropType.PLOUGH, PropType.SWORD_STAFF,
            PropType.FLAG_STAFF, PropType.WALKING_STICK, PropType.BROOM, PropType.CRICKET_BAT,
            PropType.RIFLE, PropType.WATER_HOSE, PropType.RED_GREEN_FLAG -> {
                val staffC = when (prop) {
                    PropType.WRENCH, PropType.RIFLE -> 0xFF475569.toInt()
                    PropType.WATER_HOSE -> 0xFFDC2626.toInt()
                    else -> 0xFF92400E.toInt()
                }
                val prevW = ink.strokeWidth
                ink.strokeWidth = s * 0.20f
                canvas.drawLine(x, y + s * 0.42f, x, y - s * 0.85f, ink)
                stroke.color = staffC
                stroke.strokeWidth = s * 0.12f
                canvas.drawLine(x, y + s * 0.42f, x, y - s * 0.85f, stroke)
                ink.strokeWidth = prevW
                if (prop == PropType.FLAG_STAFF || prop == PropType.RED_GREEN_FLAG) {
                    drawOutlinedRoundRect(canvas, RectF(x, y - s * 0.85f, x + s * 0.68f, y - s * 0.44f), 4f, 4f, 0xFF006A4E.toInt(), fillPaint, ink)
                    fillPaint.color = 0xFFF42A41.toInt()
                    canvas.drawCircle(x + s * 0.31f, y - s * 0.64f, s * 0.12f, fillPaint)
                }
            }
            PropType.FOOTBALL -> {
                drawOutlinedCircle(canvas, x, y, s * 0.28f, Color.WHITE, fillPaint, ink)
                fillPaint.color = INK
                canvas.drawCircle(x, y, s * 0.10f, fillPaint)
            }
            PropType.BRIEFCASE, PropType.MEDICAL_KIT, PropType.FIRST_AID, PropType.RELIEF_PACK -> {
                val c = when (prop) {
                    PropType.MEDICAL_KIT, PropType.FIRST_AID -> Color.WHITE
                    PropType.RELIEF_PACK -> 0xFF10B981.toInt()
                    else -> 0xFF92400E.toInt()
                }
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.38f, y - s * 0.12f, x + s * 0.38f, y + s * 0.38f), 8f, 8f, c, fillPaint, ink)
                if (prop == PropType.MEDICAL_KIT || prop == PropType.FIRST_AID) {
                    fillPaint.color = 0xFFDC2626.toInt()
                    canvas.drawRect(x - s * 0.08f, y + s * 0.02f, x + s * 0.08f, y + s * 0.26f, fillPaint)
                    canvas.drawRect(x - s * 0.18f, y + s * 0.10f, x + s * 0.18f, y + s * 0.18f, fillPaint)
                } else {
                    drawOutlinedCircle(canvas, x, y + s * 0.10f, s * 0.055f, 0xFFFACC15.toInt(), fillPaint, ink)
                }
            }
            PropType.TEA_CUP -> {
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.22f, y - s * 0.18f, x + s * 0.22f, y + s * 0.20f), 6f, 6f, Color.WHITE, fillPaint, ink)
                fillPaint.color = 0xFFB45309.toInt()
                canvas.drawRect(x - s * 0.16f, y - s * 0.12f, x + s * 0.16f, y + s * 0.02f, fillPaint)
            }
            PropType.BEGGAR_BOWL -> {
                val bowl = Path().apply {
                    addArc(RectF(x - s * 0.34f, y - s * 0.10f, x + s * 0.34f, y + s * 0.28f), 0f, 180f)
                    close()
                }
                drawOutlinedPath(canvas, bowl, 0xFFD6D3D1.toInt(), fillPaint, ink)
            }
            PropType.MAGNIFYING_GLASS -> {
                drawOutlinedCircle(canvas, x, y - s * 0.34f, s * 0.24f, 0xAA93C5FD.toInt(), fillPaint, ink)
                canvas.drawLine(x, y - s * 0.10f, x, y + s * 0.24f, ink)
            }
            PropType.LEDGER_BOOK -> {
                // Classic red-bound family হিসাবের খাতা (ledger book) with ruled lines & pen
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.38f, y - s * 0.34f, x + s * 0.38f, y + s * 0.30f), 6f, 6f, 0xFF991B1B.toInt(), fillPaint, ink)
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.30f, y - s * 0.26f, x + s * 0.30f, y + s * 0.22f), 4f, 4f, 0xFFFEF3C7.toInt(), fillPaint, ink)
                val prevW = ink.strokeWidth
                ink.strokeWidth = (s * 0.035f).coerceAtLeast(1f)
                canvas.drawLine(x - s * 0.20f, y - s * 0.12f, x + s * 0.20f, y - s * 0.12f, ink)
                canvas.drawLine(x - s * 0.20f, y + s * 0.00f, x + s * 0.20f, y + s * 0.00f, ink)
                canvas.drawLine(x - s * 0.20f, y + s * 0.12f, x + s * 0.10f, y + s * 0.12f, ink)
                ink.strokeWidth = prevW
                stroke.color = 0xFF1D4ED8.toInt()
                stroke.strokeWidth = (s * 0.07f).coerceAtLeast(1.8f)
                canvas.drawLine(x + s * 0.22f, y - s * 0.28f, x + s * 0.42f, y + s * 0.08f, stroke)
            }
            PropType.EMPTY_WALLET -> {
                // Open empty brown leather wallet
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.40f, y - s * 0.24f, x + s * 0.40f, y + s * 0.26f), 8f, 8f, 0xFF78350F.toInt(), fillPaint, ink)
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.32f, y - s * 0.16f, x + s * 0.32f, y + s * 0.06f), 4f, 4f, 0xFF451A03.toInt(), fillPaint, ink)
                fillPaint.color = 0xFFFEF08A.toInt()
                fillPaint.textAlign = Paint.Align.CENTER
                fillPaint.textSize = s * 0.24f
                fillPaint.isFakeBoldText = true
                canvas.drawText("০৳", x, y + s * 0.01f, fillPaint)
            }
            PropType.PROPERTY_DEED -> {
                // Stamp-paper জমির দলিল with official red seal
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.34f, y - s * 0.44f, x + s * 0.34f, y + s * 0.34f), 5f, 5f, 0xFFFEF9C3.toInt(), fillPaint, ink)
                fillPaint.color = 0xFF065F46.toInt()
                canvas.drawRect(x - s * 0.26f, y - s * 0.34f, x + s * 0.26f, y - s * 0.20f, fillPaint)
                fillPaint.color = 0xFF475569.toInt()
                canvas.drawRect(x - s * 0.24f, y - s * 0.10f, x + s * 0.24f, y - s * 0.04f, fillPaint)
                canvas.drawRect(x - s * 0.24f, y + s * 0.02f, x + s * 0.16f, y + s * 0.08f, fillPaint)
                drawOutlinedCircle(canvas, x + s * 0.14f, y + s * 0.20f, s * 0.10f, 0xFFDC2626.toInt(), fillPaint, ink)
            }
            PropType.MEDICINE_PRESCRIPTION -> {
                // Silver medicine blister pack + white Rx card
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.38f, y - s * 0.30f, x + s * 0.18f, y + s * 0.28f), 6f, 6f, Color.WHITE, fillPaint, ink)
                fillPaint.color = 0xFFDC2626.toInt()
                fillPaint.textAlign = Paint.Align.CENTER
                fillPaint.textSize = s * 0.22f
                fillPaint.isFakeBoldText = true
                canvas.drawText("Rx", x - s * 0.10f, y - s * 0.04f, fillPaint)
                drawOutlinedRoundRect(canvas, RectF(x + s * 0.02f, y - s * 0.18f, x + s * 0.42f, y + s * 0.32f), 6f, 6f, 0xFFCBD5E1.toInt(), fillPaint, ink)
                for (ry in 0..1) {
                    drawOutlinedCircle(canvas, x + s * 0.14f, y - s * 0.02f + ry * s * 0.18f, s * 0.065f, 0xFF0EA5E9.toInt(), fillPaint, ink)
                    drawOutlinedCircle(canvas, x + s * 0.30f, y - s * 0.02f + ry * s * 0.18f, s * 0.065f, 0xFFEF4444.toInt(), fillPaint, ink)
                }
            }
            PropType.SUITCASE_LUGGAGE -> {
                // Expat travel trolley suitcase with handle
                stroke.color = 0xFF334155.toInt()
                stroke.strokeWidth = (s * 0.065f).coerceAtLeast(1.8f)
                canvas.drawLine(x - s * 0.14f, y - s * 0.30f, x - s * 0.14f, y - s * 0.56f, stroke)
                canvas.drawLine(x + s * 0.14f, y - s * 0.30f, x + s * 0.14f, y - s * 0.56f, stroke)
                canvas.drawLine(x - s * 0.14f, y - s * 0.56f, x + s * 0.14f, y - s * 0.56f, stroke)
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.36f, y - s * 0.30f, x + s * 0.36f, y + s * 0.34f), 9f, 9f, 0xFF1D4ED8.toInt(), fillPaint, ink)
                fillPaint.color = 0xFF38BDF8.toInt()
                canvas.drawRect(x - s * 0.18f, y - s * 0.30f, x - s * 0.10f, y + s * 0.34f, fillPaint)
                canvas.drawRect(x + s * 0.10f, y - s * 0.30f, x + s * 0.18f, y + s * 0.34f, fillPaint)
                drawOutlinedCircle(canvas, x - s * 0.22f, y + s * 0.38f, s * 0.07f, 0xFF0F172A.toInt(), fillPaint, ink)
                drawOutlinedCircle(canvas, x + s * 0.22f, y + s * 0.38f, s * 0.07f, 0xFF0F172A.toInt(), fillPaint, ink)
            }
            PropType.TASBIH_BEADS -> {
                // Loop of wooden/emerald prayer beads (তসবিহ)
                for (i in 0 until 8) {
                    val ang = (i / 8f) * Math.PI.toFloat() * 2f
                    val bx = x + kotlin.math.cos(ang) * s * 0.24f
                    val by = y + kotlin.math.sin(ang) * s * 0.28f
                    drawOutlinedCircle(canvas, bx, by, s * 0.075f, if (i == 0) 0xFFFACC15.toInt() else 0xFF059669.toInt(), fillPaint, ink)
                }
            }
            PropType.SERVING_TRAY -> {
                // Metal tray with tea cup & water glass
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.48f, y + s * 0.04f, x + s * 0.48f, y + s * 0.22f), 8f, 8f, 0xFF94A3B8.toInt(), fillPaint, ink)
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.32f, y - s * 0.22f, x - s * 0.04f, y + s * 0.06f), 5f, 5f, Color.WHITE, fillPaint, ink)
                fillPaint.color = 0xFFB45309.toInt()
                canvas.drawRect(x - s * 0.27f, y - s * 0.16f, x - s * 0.09f, y - s * 0.05f, fillPaint)
                drawOutlinedRoundRect(canvas, RectF(x + s * 0.08f, y - s * 0.26f, x + s * 0.32f, y + s * 0.06f), 4f, 4f, 0xFFBAE6FD.toInt(), fillPaint, ink)
            }
            PropType.VIDEO_CALL_PHONE -> {
                // Smartphone displaying active family video call UI
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.26f, y - s * 0.48f, x + s * 0.26f, y + s * 0.24f), 8f, 8f, 0xFF0F172A.toInt(), fillPaint, ink)
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.20f, y - s * 0.38f, x + s * 0.20f, y + s * 0.12f), 4f, 4f, 0xFF065F46.toInt(), fillPaint, ink)
                drawOutlinedCircle(canvas, x, y - s * 0.16f, s * 0.095f, 0xFFECBB90.toInt(), fillPaint, ink)
                fillPaint.color = 0xFF10B981.toInt()
                canvas.drawCircle(x - s * 0.09f, y + s * 0.04f, s * 0.05f, fillPaint)
                fillPaint.color = 0xFFEF4444.toInt()
                canvas.drawCircle(x + s * 0.09f, y + s * 0.04f, s * 0.05f, fillPaint)
            }
            PropType.LOSS_CHART -> {
                // White chart card with red downward loss arrow
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.44f, y - s * 0.36f, x + s * 0.44f, y + s * 0.30f), 7f, 7f, Color.WHITE, fillPaint, ink)
                stroke.color = 0xFFDC2626.toInt()
                stroke.strokeWidth = (s * 0.09f).coerceAtLeast(2.2f)
                canvas.drawLine(x - s * 0.30f, y - s * 0.18f, x - s * 0.04f, y - s * 0.02f, stroke)
                canvas.drawLine(x - s * 0.04f, y - s * 0.02f, x + s * 0.28f, y + s * 0.18f, stroke)
                canvas.drawLine(x + s * 0.14f, y + s * 0.18f, x + s * 0.28f, y + s * 0.18f, stroke)
                canvas.drawLine(x + s * 0.28f, y + s * 0.04f, x + s * 0.28f, y + s * 0.18f, stroke)
            }
            PropType.PROFIT_ROCKET -> {
                // White chart card with rising green profit arrow bars
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.44f, y - s * 0.36f, x + s * 0.44f, y + s * 0.30f), 7f, 7f, Color.WHITE, fillPaint, ink)
                fillPaint.color = 0xFF16A34A.toInt()
                canvas.drawRect(x - s * 0.30f, y + s * 0.06f, x - s * 0.16f, y + s * 0.22f, fillPaint)
                canvas.drawRect(x - s * 0.08f, y - s * 0.06f, x + s * 0.06f, y + s * 0.22f, fillPaint)
                canvas.drawRect(x + s * 0.14f, y - s * 0.20f, x + s * 0.28f, y + s * 0.22f, fillPaint)
                stroke.color = 0xFF15803D.toInt()
                stroke.strokeWidth = (s * 0.08f).coerceAtLeast(2f)
                canvas.drawLine(x - s * 0.30f, y + s * 0.02f, x + s * 0.30f, y - s * 0.24f, stroke)
            }
            PropType.LOAN_FILE -> {
                // Manila loan/bank folder with green top tab and rupee/taka emblem
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.40f, y - s * 0.38f, x + s * 0.40f, y + s * 0.32f), 7f, 7f, 0xFFFDE68A.toInt(), fillPaint, ink)
                fillPaint.color = 0xFF1E3A8A.toInt()
                canvas.drawRect(x - s * 0.32f, y - s * 0.28f, x + s * 0.32f, y - s * 0.16f, fillPaint)
                fillPaint.color = 0xFFDC2626.toInt()
                fillPaint.textAlign = Paint.Align.CENTER
                fillPaint.textSize = s * 0.26f
                fillPaint.isFakeBoldText = true
                canvas.drawText("৳%", x, y + s * 0.16f, fillPaint)
            }
            PropType.DELIVERY_PARCEL -> {
                // Cardboard delivery box with packing tape stripe
                drawOutlinedRoundRect(canvas, RectF(x - s * 0.38f, y - s * 0.28f, x + s * 0.38f, y + s * 0.34f), 6f, 6f, 0xFFD97706.toInt(), fillPaint, ink)
                fillPaint.color = 0xFFFEF08A.toInt()
                canvas.drawRect(x - s * 0.10f, y - s * 0.28f, x + s * 0.10f, y + s * 0.34f, fillPaint)
                fillPaint.color = 0xFF0F172A.toInt()
                canvas.drawRect(x + s * 0.14f, y + s * 0.08f, x + s * 0.30f, y + s * 0.20f, fillPaint)
            }
            else -> {}
        }
    }

    fun darken(color: Int, factor: Float): Int = Color.rgb(
        (Color.red(color) * factor).toInt().coerceIn(0, 255),
        (Color.green(color) * factor).toInt().coerceIn(0, 255),
        (Color.blue(color) * factor).toInt().coerceIn(0, 255)
    )

    fun lighten(color: Int, factor: Float): Int = Color.rgb(
        (Color.red(color) * factor).toInt().coerceIn(0, 255),
        (Color.green(color) * factor).toInt().coerceIn(0, 255),
        (Color.blue(color) * factor).toInt().coerceIn(0, 255)
    )
}
