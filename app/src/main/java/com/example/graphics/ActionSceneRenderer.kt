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
import android.text.TextPaint
import com.example.data.ActionCastMode
import com.example.data.ActionSceneCatalog
import com.example.data.ActionSceneCategory
import com.example.data.ActionSceneSpec
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.MotionSlide
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 100% offline procedural Canvas renderer for the 37 ActionSceneCatalog scenes.
 * Supports 1 person, 2 people, 3+ people, and crowd (ভিড়) compositions.
 * Reuses FullBodyCharacterRig.drawFullBody — zero duplicates, zero real brand/party symbols.
 * Shared identically between live Compose preview and MP4 export via SlideCanvasRenderer.
 */
object ActionSceneRenderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val path = Path()

    fun renderFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface?,
        beat: Float,
        showCharacters: Boolean = true
    ) {
        val spec = ActionSceneCatalog.findByKey(slide.motionStyle)
            ?: ActionSceneCatalog.detectFromText(slide.text, slide.settingDetails)
            ?: ActionSceneCatalog.ALL_SCENES.first()
        renderScenePreview(
            canvas = canvas,
            width = width,
            height = height,
            spec = spec,
            headline = slide.headline.ifBlank { spec.titleBn },
            subtitle = slide.text,
            progress = progress,
            t = t,
            tf = tf,
            beat = beat,
            showCharacters = showCharacters,
            isCompactPreview = false
        )
    }

    fun renderScenePreview(
        canvas: Canvas,
        width: Int,
        height: Int,
        spec: ActionSceneSpec,
        headline: String,
        subtitle: String,
        progress: Float,
        t: Float,
        tf: Typeface?,
        beat: Float,
        showCharacters: Boolean = true,
        isCompactPreview: Boolean = true
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val portrait = h > w * 1.1f

        // 1. Subtle camera zoom/pan for cinematic life
        val camZoom = 1.0f + 0.025f * sin(t * 0.55f)
        canvas.save()
        canvas.translate(w * 0.5f, h * 0.5f)
        canvas.scale(camZoom, camZoom)
        canvas.translate(-w * 0.5f, -h * 0.5f)

        // 2. Scene-specific original vector backdrop
        val floorY = if (portrait) h * 0.67f else h * 0.74f
        drawBackdrop(canvas, w, h, floorY, spec, t)

        // 3. Background animated props (vehicles, boats, stage, shelves, tables, traffic lights)
        drawSceneProps(canvas, w, h, floorY, spec, t, subtitle)

        // 4. Multi-cast characters using existing FullBodyCharacterRig
        if (showCharacters) {
            drawCast(canvas, w, h, floorY, spec, t, beat, portrait, subtitle)
        }

        // 5. Foreground overlay props (counter desk, railing, podium mic, table)
        drawForegroundProps(canvas, w, h, floorY, spec, t)

        canvas.restore()

        // 6. Clean Bengali conjunct-safe headline & subtitle in safe zones
        if (!isCompactPreview) {
            drawSceneOverlayText(canvas, w, h, portrait, spec, headline, subtitle, progress, tf)
        } else {
            drawCompactBadge(canvas, w, h, spec, tf)
        }
    }

    private fun drawBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        floorY: Float,
        spec: ActionSceneSpec,
        t: Float
    ) {
        val (topColor, midColor, floorColor) = when (spec.category) {
            ActionSceneCategory.TRANSPORT -> Triple(0xFF38BDF8.toInt(), 0xFFBAE6FD.toInt(), 0xFF334155.toInt())
            ActionSceneCategory.HOSPITAL -> Triple(0xFFECFEFF.toInt(), 0xFFCFFAFE.toInt(), 0xFFCBD5E1.toInt())
            ActionSceneCategory.HOME -> when (spec.key) {
                "bedroom" -> Triple(0xFF1E1B4B.toInt(), 0xFF312E81.toInt(), 0xFF475569.toInt())
                else -> Triple(0xFFFEF3C7.toInt(), 0xFFFDE68A.toInt(), 0xFFD6C7A9.toInt())
            }
            ActionSceneCategory.RESTAURANT_MARKET -> Triple(0xFFFFF7ED.toInt(), 0xFFFED7AA.toInt(), 0xFF92400E.toInt())
            ActionSceneCategory.POLITICS_SOCIETY -> when (spec.key) {
                "phone_talk" -> Triple(0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFF020617.toInt())
                else -> Triple(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFF475569.toInt())
            }
            ActionSceneCategory.OFFICE_BUSINESS -> when (spec.key) {
                "freelancer" -> Triple(0xFF0F172A.toInt(), 0xFF1E1B4B.toInt(), 0xFF334155.toInt())
                else -> Triple(0xFFE0F2FE.toInt(), 0xFFF1F5F9.toInt(), 0xFF94A3B8.toInt())
            }
            ActionSceneCategory.VILLAGE_AGRI -> when (spec.key) {
                "fisher_boatman" -> Triple(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFF0369A1.toInt())
                else -> Triple(0xFF38BDF8.toInt(), 0xFFFEF08A.toInt(), 0xFF15803D.toInt())
            }
            ActionSceneCategory.EDUCATION_MEDIA -> when (spec.key) {
                "podcast" -> Triple(0xFF0B0F19.toInt(), 0xFF1E1B4B.toInt(), 0xFF111827.toInt())
                else -> Triple(0xFFF0FDF4.toInt(), 0xFFDCFCE7.toInt(), 0xFFCA8A04.toInt())
            }
        }

        // Sky / Wall gradient
        paint.shader = LinearGradient(0f, 0f, 0f, floorY, topColor, midColor, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, floorY, paint)
        paint.shader = null

        // Special split-screen phone talk divider
        if (spec.key == "phone_talk") {
            paint.color = 0xFF1E3A8A.toInt()
            canvas.drawRect(0f, 0f, w * 0.495f, h, paint)
            paint.color = 0xFF065F46.toInt()
            canvas.drawRect(w * 0.505f, 0f, w, h, paint)
            paint.color = 0xFFF5C451.toInt()
            canvas.drawRect(w * 0.495f, 0f, w * 0.505f, h, paint)
            return
        }

        // Outdoor gentle clouds / sun
        if (spec.category == ActionSceneCategory.TRANSPORT ||
            spec.category == ActionSceneCategory.VILLAGE_AGRI ||
            spec.key == "procession" || spec.key == "public_meeting" ||
            spec.key == "outreach" || spec.key == "shopper"
        ) {
            val sunX = w * 0.80f
            val sunY = h * 0.16f
            val sunR = min(w, h) * 0.06f
            paint.color = 0x55FDE047
            canvas.drawCircle(sunX, sunY, sunR * 1.45f, paint)
            paint.color = 0xFFFACC15.toInt()
            canvas.drawCircle(sunX, sunY, sunR, paint)

            val drift = (t * 14f) % (w + 180f) - 90f
            paint.color = 0xBBFFFFFF.toInt()
            drawCloud(canvas, (drift + w * 0.2f) % (w + 160f) - 80f, h * 0.14f, min(w, h) * 0.045f)
            drawCloud(canvas, (drift * 0.65f + w * 0.6f) % (w + 160f) - 80f, h * 0.21f, min(w, h) * 0.036f)
        }

        // Subtle room tiles / horizon skyline
        when (spec.category) {
            ActionSceneCategory.TRANSPORT -> {
                // Distant city blocks
                paint.color = 0xFF64748B.toInt()
                val bw = w / 9f
                for (i in 0..8) {
                    val bh = h * (0.10f + ((i * 37) % 10) * 0.014f)
                    canvas.drawRect(i * bw, floorY - bh, i * bw + bw * 0.86f, floorY, paint)
                }
            }
            ActionSceneCategory.HOSPITAL -> {
                // Clean medical cross emblem & calm wall stripe
                paint.color = 0xFF06B6D4.toInt()
                canvas.drawRect(0f, floorY - h * 0.14f, w, floorY - h * 0.125f, paint)
                val cx = w * 0.5f
                val cy = floorY - h * 0.30f
                val cs = min(w, h) * 0.035f
                paint.color = 0xFFEF4444.toInt()
                canvas.drawRoundRect(cx - cs * 0.35f, cy - cs, cx + cs * 0.35f, cy + cs, 4f, 4f, paint)
                canvas.drawRoundRect(cx - cs, cy - cs * 0.35f, cx + cs, cy + cs * 0.35f, 4f, 4f, paint)
            }
            ActionSceneCategory.OFFICE_BUSINESS -> {
                // Big office windows / studio glow
                val winTop = h * 0.14f
                val winH = (floorY - winTop) * 0.58f
                paint.color = if (spec.key == "freelancer") 0xFF312E81.toInt() else 0xFFFFFFFF.toInt()
                paint.alpha = if (spec.key == "freelancer") 130 else 190
                rect.set(w * 0.08f, winTop, w * 0.44f, winTop + winH)
                canvas.drawRoundRect(rect, 12f, 12f, paint)
                rect.set(w * 0.56f, winTop, w * 0.92f, winTop + winH)
                canvas.drawRoundRect(rect, 12f, 12f, paint)
                paint.alpha = 255
            }
            ActionSceneCategory.EDUCATION_MEDIA -> {
                if (spec.key == "podcast") {
                    // Acoustic foam wall bars + soft violet-amber glow
                    paint.color = 0xFF1F2937.toInt()
                    val step = w / 12f
                    for (i in 0..11) {
                        val barH = h * (0.20f + 0.05f * sin(t * 2.2f + i * 0.7f))
                        canvas.drawRoundRect(
                            i * step + 6f, floorY - barH - h * 0.08f,
                            (i + 1) * step - 6f, floorY - h * 0.08f,
                            6f, 6f, paint
                        )
                    }
                    // On Air sign
                    val onGlow = 0.65f + 0.35f * sin(t * 4f)
                    paint.color = Color.argb((onGlow * 235).toInt(), 239, 68, 68)
                    rect.set(w * 0.38f, h * 0.16f, w * 0.62f, h * 0.225f)
                    canvas.drawRoundRect(rect, 12f, 12f, paint)
                    paint.color = Color.WHITE
                    paint.textSize = min(w, h) * 0.032f
                    paint.textAlign = Paint.Align.CENTER
                    paint.isFakeBoldText = true
                    canvas.drawText("ON AIR", w * 0.5f, rect.centerY() + paint.textSize * 0.33f, paint)
                } else {
                    // Green chalkboard
                    paint.color = 0xFF065F46.toInt()
                    rect.set(w * 0.12f, floorY - h * 0.34f, w * 0.88f, floorY - h * 0.10f)
                    canvas.drawRoundRect(rect, 14f, 14f, paint)
                    strokePaint.color = 0xFF92400E.toInt()
                    strokePaint.strokeWidth = 8f
                    canvas.drawRoundRect(rect, 14f, 14f, strokePaint)
                }
            }
            ActionSceneCategory.VILLAGE_AGRI -> {
                if (spec.key != "fisher_boatman") {
                    // Rolling green paddy hills & village trees
                    paint.color = 0xFF16A34A.toInt()
                    path.reset()
                    path.moveTo(0f, floorY)
                    path.quadTo(w * 0.25f, floorY - h * 0.11f, w * 0.5f, floorY - h * 0.03f)
                    path.quadTo(w * 0.78f, floorY - h * 0.13f, w, floorY - h * 0.02f)
                    path.lineTo(w, floorY)
                    path.close()
                    canvas.drawPath(path, paint)
                    drawTree(canvas, w * 0.12f, floorY, min(w, h) * 0.16f)
                    drawTree(canvas, w * 0.88f, floorY, min(w, h) * 0.15f)
                }
            }
            else -> {
                // Warm interior baseboard
                paint.color = 0x33000000
                canvas.drawRect(0f, floorY - h * 0.02f, w, floorY, paint)
            }
        }

        // Ground / Floor / River water
        paint.color = floorColor
        canvas.drawRect(0f, floorY, w, h, paint)

        if (spec.category == ActionSceneCategory.TRANSPORT || spec.key == "procession") {
            // Dashed animated highway center line
            paint.color = 0xFFFDE047.toInt()
            val roadLineY = floorY + (h - floorY) * 0.30f
            val dashW = w * 0.10f
            val gap = w * 0.07f
            val shift = (t * 95f) % (dashW + gap)
            var x = -dashW + shift
            while (x < w + dashW) {
                canvas.drawRoundRect(x, roadLineY, x + dashW, roadLineY + 7f, 4f, 4f, paint)
                x += dashW + gap
            }
        }

        if (spec.key == "fisher_boatman") {
            // Animated water ripples
            strokePaint.color = 0x99E0F2FE.toInt()
            strokePaint.strokeWidth = 3.5f
            for (r in 0..5) {
                val wy = floorY + (h - floorY) * (0.14f + r * 0.13f)
                val ox = sin(t * 2.0f + r * 1.1f) * 24f
                canvas.drawLine(w * 0.08f + ox, wy, w * 0.34f + ox, wy, strokePaint)
                canvas.drawLine(w * 0.62f - ox, wy, w * 0.88f - ox, wy, strokePaint)
            }
        }
    }

    private fun drawSceneProps(
        canvas: Canvas,
        w: Float,
        h: Float,
        floorY: Float,
        spec: ActionSceneSpec,
        t: Float,
        subtitle: String
    ) {
        val unit = min(w, h)
        when (spec.key) {
            "bus_driver" -> {
                val bounce = sin(t * 8f) * 2.5f
                paint.color = 0xFF0284C7.toInt()
                rect.set(w * 0.12f, floorY - unit * 0.30f + bounce, w * 0.88f, floorY + unit * 0.02f + bounce)
                canvas.drawRoundRect(rect, 20f, 20f, paint)
                paint.color = 0xFFE0F2FE.toInt()
                for (i in 0..3) {
                    val wx = w * (0.18f + i * 0.16f)
                    canvas.drawRoundRect(wx, rect.top + unit * 0.05f, wx + w * 0.12f, rect.centerY(), 8f, 8f, paint)
                }
                drawWheel(canvas, w * 0.28f, floorY + unit * 0.01f, unit * 0.055f, t)
                drawWheel(canvas, w * 0.72f, floorY + unit * 0.01f, unit * 0.055f, t)
            }
            "car_ride" -> {
                val bounce = sin(t * 9f) * 2f
                paint.color = 0xFFDC2626.toInt()
                canvas.drawRoundRect(w * 0.20f, floorY - unit * 0.16f + bounce, w * 0.80f, floorY + bounce, 18f, 18f, paint)
                canvas.drawRoundRect(w * 0.32f, floorY - unit * 0.27f + bounce, w * 0.68f, floorY - unit * 0.12f + bounce, 20f, 20f, paint)
                paint.color = 0xFFBAE6FD.toInt()
                canvas.drawRoundRect(w * 0.35f, floorY - unit * 0.245f + bounce, w * 0.49f, floorY - unit * 0.14f + bounce, 10f, 10f, paint)
                canvas.drawRoundRect(w * 0.51f, floorY - unit * 0.245f + bounce, w * 0.65f, floorY - unit * 0.14f + bounce, 10f, 10f, paint)
                drawWheel(canvas, w * 0.32f, floorY + unit * 0.01f, unit * 0.048f, t)
                drawWheel(canvas, w * 0.68f, floorY + unit * 0.01f, unit * 0.048f, t)
            }
            "bike_ride" -> {
                drawWheel(canvas, w * 0.34f, floorY, unit * 0.052f, t)
                drawWheel(canvas, w * 0.66f, floorY, unit * 0.052f, t)
                strokePaint.color = 0xFF0F172A.toInt()
                strokePaint.strokeWidth = 9f
                canvas.drawLine(w * 0.34f, floorY, w * 0.54f, floorY - unit * 0.10f, strokePaint)
                canvas.drawLine(w * 0.54f, floorY - unit * 0.10f, w * 0.66f, floorY, strokePaint)
                paint.color = 0xFF16A34A.toInt()
                canvas.drawRoundRect(w * 0.41f, floorY - unit * 0.13f, w * 0.60f, floorY - unit * 0.08f, 12f, 12f, paint)
            }
            "rickshaw_auto" -> {
                val isAuto = subtitle.contains("অটো") || subtitle.contains("সিএনজি") || subtitle.lowercase().contains("cng")
                if (isAuto) {
                    // CNG / Auto rickshaw green body with front windshield
                    paint.color = 0xFF047857.toInt()
                    canvas.drawRoundRect(w * 0.24f, floorY - unit * 0.27f, w * 0.72f, floorY - unit * 0.03f, 20f, 20f, paint)
                    paint.color = 0xFFBAE6FD.toInt()
                    canvas.drawRoundRect(w * 0.56f, floorY - unit * 0.24f, w * 0.69f, floorY - unit * 0.14f, 8f, 8f, paint)
                    drawWheel(canvas, w * 0.34f, floorY + unit * 0.01f, unit * 0.045f, t)
                    drawWheel(canvas, w * 0.64f, floorY + unit * 0.01f, unit * 0.045f, t)
                } else {
                    // Colorful original rickshaw hood + wheels
                    paint.color = 0xFF059669.toInt()
                    canvas.drawArc(w * 0.24f, floorY - unit * 0.32f, w * 0.58f, floorY + unit * 0.02f, 180f, 180f, true, paint)
                    paint.color = 0xFFFACC15.toInt()
                    canvas.drawRect(w * 0.28f, floorY - unit * 0.12f, w * 0.55f, floorY - unit * 0.04f, paint)
                    drawWheel(canvas, w * 0.33f, floorY + unit * 0.01f, unit * 0.055f, t)
                    drawWheel(canvas, w * 0.64f, floorY + unit * 0.01f, unit * 0.048f, t)
                }
            }
            "truck_pickup" -> {
                paint.color = 0xFFD97706.toInt()
                canvas.drawRoundRect(w * 0.15f, floorY - unit * 0.28f, w * 0.58f, floorY - unit * 0.02f, 10f, 10f, paint)
                // Stacked cargo boxes inside truck
                paint.color = 0xFFB45309.toInt()
                canvas.drawRoundRect(w * 0.18f, floorY - unit * 0.36f, w * 0.34f, floorY - unit * 0.27f, 6f, 6f, paint)
                paint.color = 0xFF92400E.toInt()
                canvas.drawRoundRect(w * 0.36f, floorY - unit * 0.34f, w * 0.54f, floorY - unit * 0.27f, 6f, 6f, paint)
                paint.color = 0xFF1D4ED8.toInt()
                canvas.drawRoundRect(w * 0.59f, floorY - unit * 0.22f, w * 0.80f, floorY - unit * 0.02f, 12f, 12f, paint)
                paint.color = 0xFFBAE6FD.toInt()
                canvas.drawRoundRect(w * 0.65f, floorY - unit * 0.19f, w * 0.77f, floorY - unit * 0.11f, 8f, 8f, paint)
                drawWheel(canvas, w * 0.28f, floorY + unit * 0.01f, unit * 0.05f, t)
                drawWheel(canvas, w * 0.70f, floorY + unit * 0.01f, unit * 0.05f, t)
            }
            "traffic_crossing" -> {
                // Traffic signal post with animated cycling light
                paint.color = 0xFF1E293B.toInt()
                canvas.drawRect(w * 0.82f, floorY - unit * 0.38f, w * 0.84f, floorY, paint)
                canvas.drawRoundRect(w * 0.785f, floorY - unit * 0.43f, w * 0.875f, floorY - unit * 0.26f, 10f, 10f, paint)
                val phase = ((t * 0.6f).toInt()) % 3
                val colors = listOf(0xFFEF4444.toInt(), 0xFFFACC15.toInt(), 0xFF22C55E.toInt())
                for (i in 0..2) {
                    paint.color = if (i == phase) colors[i] else 0xFF334155.toInt()
                    canvas.drawCircle(w * 0.83f, floorY - unit * (0.39f - i * 0.045f), unit * 0.017f, paint)
                }
                // Zebra crossing stripes
                paint.color = 0xEEFFFFFF.toInt()
                for (i in 0..5) {
                    val sx = w * (0.14f + i * 0.125f)
                    canvas.drawRect(sx, floorY + 12f, sx + w * 0.075f, floorY + unit * 0.055f, paint)
                }
            }
            "patient", "nurse" -> {
                val isWheelchair = spec.key == "patient" && (subtitle.contains("হুইল") || subtitle.lowercase().contains("wheelchair"))
                if (isWheelchair) {
                    drawWheel(canvas, w * 0.46f, floorY - unit * 0.01f, unit * 0.065f, t * 0.3f)
                    paint.color = 0xFF334155.toInt()
                    canvas.drawRoundRect(w * 0.44f, floorY - unit * 0.16f, w * 0.56f, floorY - unit * 0.08f, 8f, 8f, paint)
                } else {
                    // Hospital bed + IV drip
                    paint.color = 0xFF94A3B8.toInt()
                    canvas.drawRect(w * 0.24f, floorY - unit * 0.14f, w * 0.76f, floorY - unit * 0.10f, paint)
                    paint.color = 0xFFFFFFFF.toInt()
                    canvas.drawRoundRect(w * 0.26f, floorY - unit * 0.19f, w * 0.74f, floorY - unit * 0.13f, 10f, 10f, paint)
                    paint.color = 0xFF06B6D4.toInt()
                    canvas.drawRect(w * 0.20f, floorY - unit * 0.36f, w * 0.215f, floorY, paint)
                    paint.color = 0xFFE0F2FE.toInt()
                    canvas.drawRoundRect(w * 0.18f, floorY - unit * 0.35f, w * 0.235f, floorY - unit * 0.28f, 8f, 8f, paint)
                }
            }
            "doctor" -> {
                // X-ray lightbox wall panel
                paint.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(w * 0.62f, floorY - unit * 0.44f, w * 0.86f, floorY - unit * 0.22f, 10f, 10f, paint)
                paint.color = 0xFF38BDF8.toInt()
                paint.alpha = 180
                canvas.drawRoundRect(w * 0.64f, floorY - unit * 0.42f, w * 0.84f, floorY - unit * 0.24f, 8f, 8f, paint)
                paint.alpha = 255
                strokePaint.color = 0xFFE0F2FE.toInt()
                strokePaint.strokeWidth = 3f
                canvas.drawLine(w * 0.74f, floorY - unit * 0.40f, w * 0.74f, floorY - unit * 0.26f, strokePaint)
                for (r in 0..2) {
                    val ry = floorY - unit * (0.37f - r * 0.04f)
                    canvas.drawLine(w * 0.69f, ry, w * 0.79f, ry, strokePaint)
                }
            }
            "security_guard" -> {
                // Iron gate bars + guard booth
                paint.color = 0xFF334155.toInt()
                for (b in 0..7) {
                    val gx = w * (0.14f + b * 0.06f)
                    canvas.drawRect(gx, floorY - unit * 0.36f, gx + 6f, floorY, paint)
                }
                paint.color = 0xFF0F172A.toInt()
                canvas.drawRect(w * 0.12f, floorY - unit * 0.36f, w * 0.58f, floorY - unit * 0.34f, paint)
                paint.color = 0xFF065F46.toInt()
                canvas.drawRoundRect(w * 0.72f, floorY - unit * 0.32f, w * 0.90f, floorY, 10f, 10f, paint)
            }
            "drawing_room" -> {
                // Sofa + wall TV screen
                paint.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(w * 0.30f, floorY - unit * 0.46f, w * 0.70f, floorY - unit * 0.26f, 10f, 10f, paint)
                paint.color = 0xFF38BDF8.toInt()
                paint.alpha = 140
                canvas.drawRoundRect(w * 0.32f, floorY - unit * 0.44f, w * 0.68f, floorY - unit * 0.28f, 6f, 6f, paint)
                paint.alpha = 255
                paint.color = 0xFF92400E.toInt()
                canvas.drawRoundRect(w * 0.16f, floorY - unit * 0.14f, w * 0.84f, floorY - unit * 0.03f, 14f, 14f, paint)
            }
            "bedroom" -> {
                // Bed frame + lamp glow + variant laptop/book hint
                paint.color = 0xFF78350F.toInt()
                canvas.drawRoundRect(w * 0.18f, floorY - unit * 0.14f, w * 0.82f, floorY - unit * 0.04f, 10f, 10f, paint)
                paint.color = 0xFFE0E7FF.toInt()
                canvas.drawRoundRect(w * 0.22f, floorY - unit * 0.20f, w * 0.78f, floorY - unit * 0.12f, 12f, 12f, paint)
                paint.color = 0xFFFDE047.toInt()
                paint.alpha = 160
                canvas.drawCircle(w * 0.86f, floorY - unit * 0.26f, unit * 0.045f, paint)
                paint.alpha = 255
            }
            "chef" -> {
                // Large cooking wok + animated flame glow
                paint.color = 0xFF1F2937.toInt()
                canvas.drawArc(w * 0.24f, floorY - unit * 0.22f, w * 0.76f, floorY - unit * 0.05f, 0f, 180f, true, paint)
                val flameH = unit * (0.04f + 0.02f * abs(sin(t * 9f)))
                paint.color = 0xFFF97316.toInt()
                canvas.drawOval(w * 0.42f, floorY - unit * 0.06f - flameH, w * 0.58f, floorY - unit * 0.03f, paint)
            }
            "housewife_work" -> {
                // Show chore variant hint (cooking / cutting veggies / washing dishes / sweeping)
                val lower = subtitle.lowercase()
                val variantIdx = when {
                    lower.contains("সবজি") || lower.contains("কাটা") || lower.contains("cut") -> 1
                    lower.contains("বাসন") || lower.contains("ধোয়া") || lower.contains("wash") -> 2
                    lower.contains("ঝাড়ু") || lower.contains("ঘর") || lower.contains("sweep") -> 3
                    else -> ((t / 3f).toInt()) % 4
                }
                when (variantIdx) {
                    0 -> { // Cooking pot with animated steam
                        paint.color = 0xFF64748B.toInt()
                        canvas.drawRoundRect(w * 0.56f, floorY - unit * 0.16f, w * 0.78f, floorY - unit * 0.08f, 10f, 10f, paint)
                        strokePaint.color = 0xAAFFFFFF.toInt()
                        strokePaint.strokeWidth = 4f
                        for (i in 0..2) {
                            val sy = floorY - unit * (0.20f + ((t * 0.35f + i * 0.2f) % 0.12f))
                            canvas.drawLine(w * (0.62f + i * 0.05f), sy, w * (0.63f + i * 0.05f), sy - 16f, strokePaint)
                        }
                    }
                    1 -> { // Cutting board + fresh veggies
                        paint.color = 0xFFB45309.toInt()
                        canvas.drawRoundRect(w * 0.54f, floorY - unit * 0.13f, w * 0.80f, floorY - unit * 0.10f, 6f, 6f, paint)
                        paint.color = 0xFF22C55E.toInt()
                        canvas.drawCircle(w * 0.63f, floorY - unit * 0.145f, unit * 0.025f, paint)
                        paint.color = 0xFFF97316.toInt()
                        canvas.drawCircle(w * 0.72f, floorY - unit * 0.145f, unit * 0.022f, paint)
                    }
                    2 -> { // Sink + shining soap bubbles
                        paint.color = 0xFFCBD5E1.toInt()
                        canvas.drawRoundRect(w * 0.56f, floorY - unit * 0.16f, w * 0.82f, floorY - unit * 0.09f, 10f, 10f, paint)
                        paint.color = 0xAA7DD3FC.toInt()
                        for (i in 0..3) {
                            val by = floorY - unit * (0.19f + abs(sin(t * 2.5f + i)) * 0.07f)
                            canvas.drawCircle(w * (0.60f + i * 0.055f), by, unit * 0.015f, paint)
                        }
                    }
                    else -> { // Sweeping sparkle dust puffs
                        paint.color = 0x99FDE68A.toInt()
                        for (i in 0..2) {
                            val dx = ((t * 45f + i * 35f) % (w * 0.18f))
                            canvas.drawCircle(w * 0.58f + dx, floorY - 10f - i * 6f, 9f, paint)
                        }
                    }
                }
            }
            "public_meeting" -> {
                // Neutral rally stage platform + sound boxes (zero party logos!)
                paint.color = 0xFF1E3A8A.toInt()
                canvas.drawRect(w * 0.08f, floorY - unit * 0.12f, w * 0.92f, floorY, paint)
                paint.color = 0xFFF5C451.toInt()
                canvas.drawRect(w * 0.08f, floorY - unit * 0.12f, w * 0.92f, floorY - unit * 0.105f, paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(w * 0.10f, floorY - unit * 0.25f, w * 0.18f, floorY - unit * 0.12f, 6f, 6f, paint)
                canvas.drawRoundRect(w * 0.82f, floorY - unit * 0.25f, w * 0.90f, floorY - unit * 0.12f, 6f, 6f, paint)
            }
            "fisher_boatman" -> {
                // Gently rocking wooden boat + curved fishing net arc
                val bob = sin(t * 2.2f) * 6f
                paint.color = 0xFF78350F.toInt()
                path.reset()
                path.moveTo(w * 0.16f, floorY - unit * 0.05f + bob)
                path.quadTo(w * 0.50f, floorY + unit * 0.09f + bob, w * 0.84f, floorY - unit * 0.05f + bob)
                path.lineTo(w * 0.76f, floorY + unit * 0.04f + bob)
                path.lineTo(w * 0.24f, floorY + unit * 0.04f + bob)
                path.close()
                canvas.drawPath(path, paint)
                strokePaint.color = 0xCCFFFFFF.toInt()
                strokePaint.strokeWidth = 2.5f
                canvas.drawArc(w * 0.56f, floorY - unit * 0.14f + bob, w * 0.90f, floorY + unit * 0.12f + bob, 200f, 160f, false, strokePaint)
            }
            "farmer_work" -> {
                // Golden paddy stalks + shimmering irrigation ripple
                strokePaint.color = 0xFFFACC15.toInt()
                strokePaint.strokeWidth = 3f
                for (i in 0..9) {
                    val sx = w * (0.08f + i * 0.09f)
                    val sway = sin(t * 2.2f + i) * 5f
                    canvas.drawLine(sx, floorY, sx + sway, floorY - unit * 0.09f, strokePaint)
                }
            }
            "boss_meeting", "strategy_talk" -> {
                // Presentation whiteboard with rising bar chart
                paint.color = 0xFFF8FAFC.toInt()
                canvas.drawRoundRect(w * 0.22f, floorY - unit * 0.46f, w * 0.78f, floorY - unit * 0.24f, 12f, 12f, paint)
                strokePaint.color = 0xFF334155.toInt()
                strokePaint.strokeWidth = 4f
                canvas.drawRoundRect(w * 0.22f, floorY - unit * 0.46f, w * 0.78f, floorY - unit * 0.24f, 12f, 12f, strokePaint)
                val bars = listOf(0.06f, 0.10f, 0.14f, 0.17f)
                bars.forEachIndexed { idx, bh ->
                    paint.color = if (idx == 3) 0xFF22C55E.toInt() else 0xFF4F46E5.toInt()
                    val bx = w * (0.30f + idx * 0.105f)
                    canvas.drawRoundRect(bx, floorY - unit * (0.26f + bh), bx + w * 0.07f, floorY - unit * 0.26f, 6f, 6f, paint)
                }
            }
            "freelancer" -> {
                // Glowing dual monitors on studio desk
                paint.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(w * 0.20f, floorY - unit * 0.24f, w * 0.47f, floorY - unit * 0.10f, 8f, 8f, paint)
                canvas.drawRoundRect(w * 0.53f, floorY - unit * 0.24f, w * 0.80f, floorY - unit * 0.10f, 8f, 8f, paint)
                paint.color = 0xFF38BDF8.toInt()
                paint.alpha = 170
                canvas.drawRoundRect(w * 0.22f, floorY - unit * 0.22f, w * 0.45f, floorY - unit * 0.12f, 5f, 5f, paint)
                canvas.drawRoundRect(w * 0.55f, floorY - unit * 0.22f, w * 0.78f, floorY - unit * 0.12f, 5f, 5f, paint)
                paint.alpha = 255
            }
            "grocer" -> {
                // Shelves + hanging balance scale / digital meter + grain sack
                paint.color = 0x330F172A
                for (r in 0..2) {
                    val sy = floorY - unit * (0.20f + r * 0.09f)
                    canvas.drawRect(w * 0.08f, sy, w * 0.92f, sy + 6f, paint)
                }
                paint.color = 0xFFF5C451.toInt()
                canvas.drawRoundRect(w * 0.43f, floorY - unit * 0.14f, w * 0.57f, floorY - unit * 0.07f, 6f, 6f, paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawRect(w * 0.45f, floorY - unit * 0.125f, w * 0.55f, floorY - unit * 0.095f, paint)
            }
            "pharmacy", "cloth_cosmetics" -> {
                // Shelves / garment rack backdrop
                paint.color = 0x330F172A
                for (r in 0..2) {
                    val sy = floorY - unit * (0.20f + r * 0.09f)
                    canvas.drawRect(w * 0.08f, sy, w * 0.92f, sy + 6f, paint)
                }
                if (spec.key == "cloth_cosmetics") {
                    val clothColors = listOf(0xFFE11D48.toInt(), 0xFF4F46E5.toInt(), 0xFF059669.toInt(), 0xFFF59E0B.toInt())
                    clothColors.forEachIndexed { idx, col ->
                        paint.color = col
                        val cx = w * (0.18f + idx * 0.17f)
                        canvas.drawRoundRect(cx, floorY - unit * 0.36f, cx + w * 0.09f, floorY - unit * 0.24f, 6f, 6f, paint)
                    }
                }
            }
            "procession" -> {
                // Clean blank banner (no party symbol, no brand)
                val wave = sin(t * 3f) * 5f
                paint.color = 0xFFF8FAFC.toInt()
                canvas.drawRoundRect(w * 0.22f, floorY - unit * 0.42f + wave, w * 0.78f, floorY - unit * 0.30f + wave, 10f, 10f, paint)
                strokePaint.color = 0xFF4F46E5.toInt()
                strokePaint.strokeWidth = 5f
                canvas.drawRoundRect(w * 0.22f, floorY - unit * 0.42f + wave, w * 0.78f, floorY - unit * 0.30f + wave, 10f, 10f, strokePaint)
            }
            "phone_talk" -> {
                // Animated signal waves across split screen
                strokePaint.color = 0xFFF5C451.toInt()
                strokePaint.strokeWidth = 4f
                val pulse = (t * 2f) % 1f
                canvas.drawCircle(w * 0.5f, floorY - unit * 0.28f, unit * (0.04f + pulse * 0.08f), strokePaint)
            }
            "tea_adda" -> {
                // Steam rising from tea stall kettle
                paint.color = 0xFF92400E.toInt()
                canvas.drawRoundRect(w * 0.14f, floorY - unit * 0.14f, w * 0.86f, floorY - unit * 0.09f, 8f, 8f, paint)
                strokePaint.color = 0xCCFFFFFF.toInt()
                strokePaint.strokeWidth = 3.5f
                for (i in 0..2) {
                    val sy = floorY - unit * (0.17f + ((t * 0.4f + i * 0.25f) % 0.12f))
                    canvas.drawLine(w * (0.28f + i * 0.04f), sy, w * (0.29f + i * 0.04f), sy - 14f, strokePaint)
                }
            }
            else -> Unit
        }
    }

    private fun drawCast(
        canvas: Canvas,
        w: Float,
        h: Float,
        floorY: Float,
        spec: ActionSceneSpec,
        t: Float,
        beat: Float,
        portrait: Boolean,
        subtitle: String
    ) {
        // Dynamic script role binding: ANY character mentioned in the video script appears & acts!
        val scriptMentionedIds = if (subtitle.isNotBlank()) {
            FullBodyCharacterRig.matchAllRolesFromText(subtitle.lowercase()).map { it.id }
        } else emptyList()
        val roleIds = (scriptMentionedIds + spec.roleIds).distinct().ifEmpty { listOf("narrator") }
        val maxSlots = when {
            spec.key == "family_dining" -> 6
            spec.castMode == ActionCastMode.SINGLE -> 1
            spec.castMode == ActionCastMode.DUAL -> if (scriptMentionedIds.size >= 3) 3 else 2
            else -> 4
        }
        val baseHeight = when {
            maxSlots >= 5 -> if (portrait) h * 0.20f else h * 0.30f
            spec.castMode == ActionCastMode.SINGLE -> if (portrait) h * 0.31f else h * 0.44f
            spec.castMode == ActionCastMode.DUAL -> if (portrait) h * 0.27f else h * 0.40f
            spec.castMode == ActionCastMode.TRIO_PLUS -> if (portrait) h * 0.24f else h * 0.36f
            else -> if (portrait) h * 0.21f else h * 0.32f
        }
        val stageOffsetY = if (spec.key == "public_meeting") -min(w, h) * 0.11f else 0f
        val expression = pickExpression(spec)
        val pose = pickPose(spec, subtitle)

        when {
            maxSlots == 1 -> {
                val role = FullBodyCharacterRig.findById(roleIds[0])
                val bobX = if (spec.key == "housewife_work") sin(t * 2.2f) * w * 0.025f else 0f
                FullBodyCharacterRig.drawFullBody(
                    canvas = canvas,
                    spec = role,
                    cx = w * 0.50f + bobX,
                    cy = floorY + stageOffsetY - baseHeight * 0.48f,
                    totalHeight = baseHeight,
                    t = t,
                    beat = beat,
                    expression = expression,
                    isWalking = pose == CharacterPose.WALKING,
                    isSpeaking = true,
                    pose = pose
                )
            }
            maxSlots == 2 -> {
                val left = FullBodyCharacterRig.findById(roleIds[0])
                val right = FullBodyCharacterRig.findById(roleIds.getOrElse(1) { roleIds[0] })
                val leftX = if (spec.key == "phone_talk") w * 0.25f else w * 0.32f
                val rightX = if (spec.key == "phone_talk") w * 0.75f else w * 0.68f
                FullBodyCharacterRig.drawFullBody(
                    canvas, left, leftX, floorY + stageOffsetY - baseHeight * 0.48f,
                    baseHeight, t, beat, expression, pose == CharacterPose.WALKING, true,
                    raisedGreetingHand = spec.key == "security_guard" || spec.key == "outreach",
                    pose = pose, onPhoneCall = spec.key == "phone_talk"
                )
                FullBodyCharacterRig.drawFullBody(
                    canvas, right, rightX, floorY + stageOffsetY - baseHeight * 0.48f,
                    baseHeight, t + 0.9f, beat, CharacterExpression.EXPLAINING,
                    pose == CharacterPose.WALKING, false,
                    pose = pose, onPhoneCall = spec.key == "phone_talk"
                )
            }
            spec.castMode == ActionCastMode.CROWD -> {
                // Background crowd silhouettes with cheering arm sway for public_meeting / procession
                paint.color = 0x551E293B
                val silCount = 8
                for (i in 0 until silCount) {
                    val sx = w * (0.08f + i * 0.12f) + sin(t * 2.5f + i) * 4f
                    val sr = min(w, h) * 0.025f
                    val sy = floorY - baseHeight * 0.72f
                    canvas.drawCircle(sx, sy, sr, paint)
                    canvas.drawRoundRect(sx - sr * 1.15f, sy + sr, sx + sr * 1.15f, floorY, 10f, 10f, paint)
                    if (spec.key == "public_meeting" || spec.key == "procession") {
                        val armLift = abs(sin(t * 5.2f + i)) * sr * 1.4f
                        canvas.drawCircle(sx + sr * 1.1f, sy + sr * 0.3f - armLift, sr * 0.38f, paint)
                    }
                }
                val count = roleIds.size.coerceAtMost(4)
                for (i in 0 until count) {
                    val frac = i.toFloat() / (count - 1).coerceAtLeast(1).toFloat()
                    val cx = w * (0.17f + frac * 0.66f)
                    val role = FullBodyCharacterRig.findById(roleIds[i])
                    val cyOffset = if (spec.key == "public_meeting" && i == 0) -min(w, h) * 0.11f else 0f
                    val walkBob = spec.key == "procession"
                    FullBodyCharacterRig.drawFullBody(
                        canvas, role, cx, floorY + cyOffset - baseHeight * 0.48f,
                        baseHeight, t + i * 0.5f, beat,
                        if (i == 0) expression else CharacterExpression.HAPPY,
                        walkBob, i == 0,
                        raisedGreetingHand = (spec.key == "procession" || spec.key == "public_meeting") && i == 0,
                        pose = if (walkBob) CharacterPose.WALKING else pose
                    )
                }
            }
            else -> {
                val count = roleIds.size.coerceAtMost(maxSlots)
                val span = if (count >= 5) 0.84f else if (portrait) 0.74f else 0.70f
                val startX = (1f - span) * 0.5f
                for (i in 0 until count) {
                    val frac = if (count == 1) 0.5f else i.toFloat() / (count - 1).toFloat()
                    val cx = w * (startX + frac * span)
                    val role = FullBodyCharacterRig.findById(roleIds[i])
                    val depthScale = if (i == 0 || i == count - 1) 0.94f else 1.02f
                    FullBodyCharacterRig.drawFullBody(
                        canvas, role, cx, floorY + stageOffsetY - baseHeight * depthScale * 0.48f,
                        baseHeight * depthScale, t + i * 0.6f, beat,
                        if (i == 0) expression else CharacterExpression.EXPLAINING,
                        false, i == 0,
                        raisedGreetingHand = spec.key == "outreach" && i == 0,
                        pose = pose
                    )
                }
            }
        }
    }

    private fun drawForegroundProps(
        canvas: Canvas,
        w: Float,
        h: Float,
        floorY: Float,
        spec: ActionSceneSpec,
        t: Float
    ) {
        val unit = min(w, h)
        when (spec.key) {
            "doctor", "pharmacy", "cashier", "bank_counter", "boss_meeting", "podcast", "family_dining", "diner" -> {
                // Clean wooden/glass desk bar at lower edge
                paint.color = when (spec.key) {
                    "podcast" -> 0xFF1F2937.toInt()
                    "bank_counter", "pharmacy" -> 0xFF0F766E.toInt()
                    else -> 0xFF78350F.toInt()
                }
                canvas.drawRoundRect(w * 0.10f, floorY - unit * 0.04f, w * 0.90f, floorY + unit * 0.04f, 12f, 12f, paint)
                if (spec.key == "podcast") {
                    // Podcast boom mic glow dot
                    paint.color = 0xFFF5C451.toInt()
                    canvas.drawCircle(w * 0.5f, floorY - unit * 0.08f + sin(t * 2f) * 2f, 7f, paint)
                }
            }
            else -> Unit
        }
    }

    private fun drawSceneOverlayText(
        canvas: Canvas,
        w: Float,
        h: Float,
        portrait: Boolean,
        spec: ActionSceneSpec,
        headline: String,
        subtitle: String,
        progress: Float,
        tf: Typeface?
    ) {
        val safeX = w * 0.06f
        val safeW = (w - safeX * 2f).toInt().coerceAtLeast(100)
        val alpha = (progress * 3.5f).coerceIn(0f, 1f)

        // Category + Cast size pill
        paint.color = Color.argb((alpha * 220).toInt(), 15, 23, 42)
        val pillTop = if (portrait) h * 0.055f else h * 0.05f
        val pillText = "${spec.category.titleBn} • ${spec.castMode.labelBn}"
        textPaint.typeface = tf ?: Typeface.DEFAULT_BOLD
        textPaint.textSize = min(w, h) * 0.029f
        textPaint.color = Color.argb((alpha * 255).toInt(), 245, 196, 81)
        val pillW = textPaint.measureText(pillText) + 38f
        val pillH = textPaint.textSize * 1.95f
        rect.set(safeX, pillTop, safeX + pillW, pillTop + pillH)
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, paint)
        canvas.drawText(pillText, rect.left + 19f, rect.centerY() + textPaint.textSize * 0.34f, textPaint)

        // Headline
        textPaint.typeface = Typeface.create(tf ?: Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = if (portrait) w * 0.060f else h * 0.068f
        textPaint.color = Color.argb((alpha * 255).toInt(), 248, 250, 252)
        textPaint.setShadowLayer(12f, 0f, 4f, Color.argb((alpha * 170).toInt(), 0, 0, 0))
        val headLayout = StaticLayout.Builder
            .obtain(headline, 0, headline.length, textPaint, safeW)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate(safeX, pillTop + pillH + 14f)
        headLayout.draw(canvas)
        canvas.restore()
        textPaint.clearShadowLayer()

        // Subtitle glass card at bottom safe zone
        if (subtitle.isNotBlank()) {
            val subSize = if (portrait) w * 0.036f else h * 0.042f
            textPaint.typeface = tf ?: Typeface.DEFAULT
            textPaint.textSize = subSize
            textPaint.color = Color.argb((alpha * 255).toInt(), 248, 250, 252)
            val padH = 26f
            val padV = 18f
            val subLayout = StaticLayout.Builder
                .obtain(subtitle, 0, subtitle.length, textPaint, (safeW - padH * 2).toInt().coerceAtLeast(80))
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setMaxLines(3)
                .build()
            val cardH = subLayout.height + padV * 2
            val cardBottom = h * 0.94f
            rect.set(safeX, cardBottom - cardH, w - safeX, cardBottom)
            paint.color = Color.argb((alpha * 205).toInt(), 11, 15, 25)
            canvas.drawRoundRect(rect, 22f, 22f, paint)
            strokePaint.color = Color.argb((alpha * 60).toInt(), 255, 255, 255)
            strokePaint.strokeWidth = 2f
            canvas.drawRoundRect(rect, 22f, 22f, strokePaint)
            canvas.save()
            canvas.translate(rect.left + padH, rect.top + padV)
            subLayout.draw(canvas)
            canvas.restore()
        }
    }

    private fun drawCompactBadge(canvas: Canvas, w: Float, h: Float, spec: ActionSceneSpec, tf: Typeface?) {
        val label = "${spec.number}. ${spec.castMode.labelBn}"
        textPaint.typeface = tf ?: Typeface.DEFAULT_BOLD
        textPaint.textSize = min(w, h) * 0.068f
        textPaint.color = Color.WHITE
        val bw = textPaint.measureText(label) + 28f
        val bh = textPaint.textSize * 1.8f
        rect.set(14f, 14f, 14f + bw, 14f + bh)
        paint.color = 0xCC0B0F19.toInt()
        canvas.drawRoundRect(rect, bh * 0.5f, bh * 0.5f, paint)
        canvas.drawText(label, rect.left + 14f, rect.centerY() + textPaint.textSize * 0.34f, textPaint)
    }

    private fun pickExpression(spec: ActionSceneSpec): CharacterExpression = when (spec.key) {
        "patient", "patient_relative", "bedroom" -> CharacterExpression.SAD_CRYING
        "public_meeting", "procession" -> CharacterExpression.SPEECH_RALLY
        "boss_meeting", "strategy_talk", "doctor", "classroom" -> CharacterExpression.SERIOUS
        "tea_adda", "family_dining", "diner", "cloth_cosmetics" -> CharacterExpression.HAPPY
        else -> CharacterExpression.EXPLAINING
    }

    private fun pickPose(spec: ActionSceneSpec, subtitle: String): CharacterPose = when (spec.key) {
        "phone_talk" -> CharacterPose.PHONE_CALL
        "housewife_work" -> if (subtitle.contains("ঝাড়ু")) CharacterPose.STANDING else CharacterPose.COOKING
        "family_dining", "diner", "drawing_room", "podcast", "boss_meeting", "freelancer" -> CharacterPose.SITTING
        "procession" -> CharacterPose.WALKING
        "tea_adda" -> CharacterPose.DRINKING_TEA
        else -> CharacterPose.STANDING
    }

    private fun drawCloud(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        canvas.drawCircle(cx, cy, r, paint)
        canvas.drawCircle(cx - r * 0.85f, cy + r * 0.2f, r * 0.72f, paint)
        canvas.drawCircle(cx + r * 0.9f, cy + r * 0.18f, r * 0.76f, paint)
    }

    private fun drawTree(canvas: Canvas, cx: Float, floorY: Float, h: Float) {
        paint.color = 0xFF78350F.toInt()
        canvas.drawRect(cx - h * 0.08f, floorY - h * 0.52f, cx + h * 0.08f, floorY, paint)
        paint.color = 0xFF15803D.toInt()
        canvas.drawCircle(cx, floorY - h * 0.65f, h * 0.36f, paint)
        canvas.drawCircle(cx - h * 0.22f, floorY - h * 0.50f, h * 0.25f, paint)
        canvas.drawCircle(cx + h * 0.22f, floorY - h * 0.50f, h * 0.25f, paint)
    }

    private fun drawWheel(canvas: Canvas, cx: Float, cy: Float, r: Float, t: Float) {
        paint.color = 0xFF0F172A.toInt()
        canvas.drawCircle(cx, cy, r, paint)
        paint.color = 0xFF94A3B8.toInt()
        canvas.drawCircle(cx, cy, r * 0.52f, paint)
        strokePaint.color = 0xFF334155.toInt()
        strokePaint.strokeWidth = 3f
        val a = t * 6f
        canvas.drawLine(cx + cos(a) * r * 0.5f, cy + sin(a) * r * 0.5f, cx - cos(a) * r * 0.5f, cy - sin(a) * r * 0.5f, strokePaint)
    }
}
