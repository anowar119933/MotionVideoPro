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
import android.text.TextPaint
import android.text.TextUtils
import com.example.data.HumanMotionIcon
import com.example.data.MotionSlide
import com.example.data.toBengaliDigits
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Modular dynamic motion-graphics widget renderer:
 * - Smooth cubic-bezier easing helpers
 * - Animated horizontal & circular progress bars + live rolling number counters
 * - Staggered 2×2 info grid reveal with animated check/cross marks
 * - Interactive floating 2D/3D smartphone frame (incoming call overlay & auto-typing form/chat)
 * - Zoomable map & dropping location pin with route path
 * - Smart abstract kinetic fallback & contextual floating emoji chips
 * - Animated checkmark, cross, glowing border & highlighter box marks
 */
object DynamicMotionWidgets {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()
    private val path = Path()
    private val emojiPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

    fun easeOutCubic(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        val inv = 1f - x
        return 1f - inv * inv * inv
    }

    fun easeOutBack(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        val c1 = 1.70158f
        val c3 = c1 + 1f
        val m = x - 1f
        return 1f + c3 * m * m * m + c1 * m * m
    }

    fun drawBoxHighlightMark(canvas: Canvas, box: RectF, mark: String, progress: Float, t: Float) {
        if (mark.isBlank()) return
        val p = ((progress - 0.14f) / 0.28f).coerceIn(0f, 1f)
        if (p <= 0.01f) return
        when (mark.uppercase()) {
            "CHECK" -> {
                val cx = box.right - 34f
                val cy = box.top + 34f
                val r = 24f * easeOutBack(p)
                paint.color = 0xFF10B981.toInt()
                canvas.drawCircle(cx, cy, r, paint)
                stroke.color = 0xFFFFFFFF.toInt()
                stroke.strokeWidth = 6f
                stroke.strokeCap = Paint.Cap.ROUND
                stroke.strokeJoin = Paint.Join.ROUND
                path.reset()
                path.moveTo(cx - r * 0.44f, cy + r * 0.02f)
                path.lineTo(cx - r * 0.10f, cy + r * 0.36f)
                path.lineTo(cx + r * 0.48f, cy - r * 0.32f)
                canvas.drawPath(path, stroke)
            }
            "CROSS" -> {
                val cx = box.right - 34f
                val cy = box.top + 34f
                val r = 24f * easeOutBack(p)
                paint.color = 0xFFE63946.toInt()
                canvas.drawCircle(cx, cy, r, paint)
                stroke.color = 0xFFFFFFFF.toInt()
                stroke.strokeWidth = 6f
                stroke.strokeCap = Paint.Cap.ROUND
                val d = r * 0.38f
                canvas.drawLine(cx - d, cy - d, cx + d, cy + d, stroke)
                canvas.drawLine(cx + d, cy - d, cx - d, cy + d, stroke)
            }
            "GLOW" -> {
                val pulse = 0.55f + 0.45f * sin(t * 7f)
                stroke.color = Color.argb((120 + pulse * 120).toInt(), 34, 211, 238)
                stroke.strokeWidth = 8f + pulse * 4f
                canvas.drawRoundRect(
                    RectF(box.left - 5f, box.top - 5f, box.right + 5f, box.bottom + 5f),
                    30f, 30f, stroke
                )
            }
            "HIGHLIGHT" -> {
                val sweep = easeOutCubic(p)
                paint.color = 0x44FDE047
                rect.set(box.left + 12f, box.top + 10f, box.left + 12f + (box.width() - 24f) * sweep, box.top + 48f)
                canvas.drawRoundRect(rect, 10f, 10f, paint)
            }
        }
    }

    fun drawFloatingEmojiChips(
        canvas: Canvas, w: Float, h: Float, slide: MotionSlide, progress: Float, t: Float,
        customAnchors: List<Pair<Float, Float>>? = null,
        radiusScale: Float = 1.0f
    ) {
        val extras = slide.extraEmojis.ifEmpty { listOf("✨", "🔥", slide.emoji) }
        val anchors = customAnchors ?: listOf(
            Pair(w * 0.12f, h * 0.16f),
            Pair(w * 0.88f, h * 0.18f),
            Pair(w * 0.87f, h * 0.43f)
        )
        extras.take(anchors.size.coerceAtMost(3)).forEachIndexed { idx, em ->
            // Explicit scale(0) -> scale(1.2) -> scale(1) keyframe bounce!
            val p = ((progress - idx * 0.07f) / 0.28f).coerceIn(0.18f, 1f)
            val bounceScale = when {
                p < 0.65f -> (p / 0.65f) * 1.22f
                else -> 1.22f - ((p - 0.65f) / 0.35f) * 0.22f
            }
            val (ax, ay) = anchors[idx % anchors.size]
            val bob = sin(t * 3.4f + idx * 1.5f) * (8f * radiusScale)
            val r = min(w, h) * 0.044f * radiusScale * bounceScale
            paint.color = 0x55000000
            canvas.drawCircle(ax + 3f, ay + bob + 5f, r, paint)
            paint.color = 0xEEFFFFFF.toInt()
            canvas.drawCircle(ax, ay + bob, r, paint)
            stroke.color = slide.theme.accentPrimaryHex
            stroke.strokeWidth = 3.5f
            canvas.drawCircle(ax, ay + bob, r, stroke)
            emojiPaint.textSize = r * 1.18f
            canvas.drawText(em, ax, ay + bob + r * 0.39f, emojiPaint)
        }
    }

    /**
     * Animated 2D Human Motion Icon inside a glowing circular badge (NEVER static!).
     * Modes: WALKING, RUNNING, THINKING, CELEBRATING, WORKING_LAPTOP, RIDING_VEHICLE.
     */
    fun drawHumanMotionIconBadge(
        canvas: Canvas, cx: Float, cy: Float, r: Float,
        mode: HumanMotionIcon, accentHex: Int, t: Float, beat: Float
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        // Outer glow ring pulsing gently with beat
        paint.shader = RadialGradient(0f, 0f, r * 1.4f, intArrayOf(Color.argb((110 + beat * 80).toInt().coerceAtMost(200), Color.red(accentHex), Color.green(accentHex), Color.blue(accentHex)), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, 0f, r * 1.4f, paint)
        paint.shader = null
        // Glossy dark badge shell
        paint.color = 0xEE0F172A.toInt()
        canvas.drawCircle(0f, 0f, r, paint)
        stroke.color = accentHex
        stroke.strokeWidth = r * 0.09f
        canvas.drawCircle(0f, 0f, r * 0.94f, stroke)

        val fg = 0xFFFFFFFF.toInt()
        paint.color = fg
        stroke.color = fg
        stroke.strokeWidth = r * 0.11f
        stroke.strokeCap = Paint.Cap.ROUND
        stroke.strokeJoin = Paint.Join.ROUND

        val headR = r * 0.15f
        val swing = sin(t * (if (mode == HumanMotionIcon.RUNNING) 11f else 6.5f))
        val opp = -swing

        when (mode) {
            HumanMotionIcon.WALKING, HumanMotionIcon.RUNNING -> {
                val lean = if (mode == HumanMotionIcon.RUNNING) r * 0.14f else 0f
                val bob = -abs(swing) * r * 0.08f
                canvas.drawCircle(lean * 0.8f, -r * 0.42f + bob, headR, paint)
                // Spine
                canvas.drawLine(lean * 0.5f, -r * 0.27f + bob, -lean * 0.3f, r * 0.12f + bob, stroke)
                // Legs loop
                val amp = if (mode == HumanMotionIcon.RUNNING) 0.42f else 0.28f
                canvas.drawLine(-lean * 0.3f, r * 0.12f + bob, swing * r * amp, r * 0.54f + bob, stroke)
                canvas.drawLine(-lean * 0.3f, r * 0.12f + bob, opp * r * amp, r * 0.54f + bob, stroke)
                // Arms loop
                canvas.drawLine(lean * 0.3f, -r * 0.16f + bob, opp * r * 0.34f, r * 0.14f + bob, stroke)
                canvas.drawLine(lean * 0.3f, -r * 0.16f + bob, swing * r * 0.34f, r * 0.14f + bob, stroke)
            }
            HumanMotionIcon.THINKING -> {
                canvas.drawCircle(0f, -r * 0.38f, headR, paint)
                canvas.drawLine(0f, -r * 0.22f, 0f, r * 0.18f, stroke)
                canvas.drawLine(0f, r * 0.18f, -r * 0.22f, r * 0.52f, stroke)
                canvas.drawLine(0f, r * 0.18f, r * 0.22f, r * 0.52f, stroke)
                // Hand on chin thinking
                canvas.drawLine(0f, -r * 0.12f, r * 0.22f, -r * 0.05f, stroke)
                canvas.drawLine(r * 0.22f, -r * 0.05f, r * 0.08f, -r * 0.28f, stroke)
                // Floating pulsing "?" bubble
                paint.color = 0xFFFACC15.toInt()
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = r * (0.42f + 0.08f * sin(t * 6f))
                paint.isFakeBoldText = true
                canvas.drawText("?", r * 0.42f, -r * 0.36f, paint)
            }
            HumanMotionIcon.CELEBRATING -> {
                val jump = -abs(sin(t * 7f)) * r * 0.12f
                canvas.drawCircle(0f, -r * 0.36f + jump, headR, paint)
                canvas.drawLine(0f, -r * 0.20f + jump, 0f, r * 0.18f + jump, stroke)
                canvas.drawLine(0f, r * 0.18f + jump, -r * 0.24f, r * 0.52f + jump, stroke)
                canvas.drawLine(0f, r * 0.18f + jump, r * 0.24f, r * 0.52f + jump, stroke)
                // Raised clapping arms!
                val clap = abs(sin(t * 9f)) * r * 0.20f
                canvas.drawLine(0f, -r * 0.14f + jump, -r * 0.30f + clap * 0.5f, -r * 0.50f + jump, stroke)
                canvas.drawLine(0f, -r * 0.14f + jump, r * 0.30f - clap * 0.5f, -r * 0.50f + jump, stroke)
            }
            HumanMotionIcon.WORKING_LAPTOP -> {
                canvas.drawCircle(-r * 0.18f, -r * 0.36f, headR, paint)
                canvas.drawLine(-r * 0.18f, -r * 0.20f, -r * 0.18f, r * 0.20f, stroke)
                canvas.drawLine(-r * 0.18f, -r * 0.08f, r * 0.14f, r * 0.05f + sin(t * 14f) * 3f, stroke)
                // Glowing mini laptop
                paint.color = 0xFF22D3EE.toInt()
                canvas.drawRoundRect(RectF(r * 0.04f, -r * 0.12f, r * 0.48f, r * 0.18f), 6f, 6f, paint)
                canvas.drawLine(r * 0.0f, r * 0.20f, r * 0.50f, r * 0.20f, stroke)
            }
            HumanMotionIcon.RIDING_VEHICLE -> {
                val vib = sin(t * 18f) * 2.5f
                canvas.drawCircle(-r * 0.04f, -r * 0.38f + vib, headR, paint)
                canvas.drawLine(-r * 0.04f, -r * 0.22f + vib, -r * 0.14f, r * 0.10f + vib, stroke)
                canvas.drawLine(-r * 0.06f, -r * 0.14f + vib, r * 0.26f, -r * 0.04f + vib, stroke)
                stroke.color = 0xFFFACC15.toInt()
                canvas.drawCircle(-r * 0.30f, r * 0.32f + vib, r * 0.17f, stroke)
                canvas.drawCircle(r * 0.30f, r * 0.32f + vib, r * 0.17f, stroke)
            }
        }
        canvas.restore()
    }

    /**
     * Glossy pulsing 3D Action / CTA button ("বিস্তারিত দেখুন", "সাবস্ক্রাইব করুন", etc.)
     * with animated diagonal shine sweep & cursor-click ripple ring!
     */
    fun drawCtaActionButton(
        canvas: Canvas, cx: Float, cy: Float, width: Float, height: Float,
        label: String, typeface: Typeface, progress: Float, t: Float
    ) {
        val enter = easeOutBack(((progress - 0.15f) / 0.25f).coerceIn(0.2f, 1f))
        val pulse = 1.0f + 0.035f * sin(t * 6f)
        val sc = enter * pulse
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(sc, sc)

        val btnRect = RectF(-width / 2f, -height / 2f, width / 2f, height / 2f)
        val cr = height / 2f

        // 3D bottom lip shadow
        paint.color = 0xFF9A3412.toInt()
        canvas.drawRoundRect(RectF(btnRect.left, btnRect.top + 6f, btnRect.right, btnRect.bottom + 7f), cr, cr, paint)

        // Glossy vibrant gradient button body
        paint.shader = LinearGradient(
            btnRect.left, btnRect.top, btnRect.right, btnRect.bottom,
            intArrayOf(0xFFF97316.toInt(), 0xFFE63946.toInt(), 0xFF9B1FE8.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(btnRect, cr, cr, paint)
        paint.shader = null

        // Diagonal animated shine sweep clipped to button
        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(btnRect, cr, cr, Path.Direction.CW) })
        val shineX = -width * 0.65f + ((t * 0.65f) % 1.8f) * width * 0.9f
        paint.color = 0x55FFFFFF
        path.reset()
        path.moveTo(shineX, btnRect.top)
        path.lineTo(shineX + 36f, btnRect.top)
        path.lineTo(shineX + 6f, btnRect.bottom)
        path.lineTo(shineX - 30f, btnRect.bottom)
        path.close()
        canvas.drawPath(path, paint)
        canvas.restore()

        // Crisp border & label
        stroke.color = 0xCCFEF08A.toInt()
        stroke.strokeWidth = 3f
        canvas.drawRoundRect(btnRect, cr, cr, stroke)

        paint.color = 0xFFFFFFFF.toInt()
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = (height * 0.42f).coerceIn(18f, 30f)
        canvas.drawText(label, -10f, paint.textSize * 0.34f, paint)

        // Animated cursor pointer + click ripple on right edge of button
        val tapCycle = (t * 0.9f) % 1f
        val clickX = width * 0.36f
        val clickY = height * 0.14f
        if (tapCycle > 0.35f) {
            val rp = (tapCycle - 0.35f) / 0.65f
            stroke.color = Color.argb(((1f - rp) * 220).toInt(), 254, 240, 138)
            stroke.strokeWidth = 4f
            canvas.drawCircle(clickX, clickY, 8f + rp * 34f, stroke)
        }
        emojiPaint.textSize = height * 0.50f
        canvas.drawText("👆", clickX + 6f, clickY + 14f, emojiPaint)
        canvas.restore()
    }

    /**
     * Animated Data Visualization: Circular gauge + Horizontal progress bar (0% -> target%) + Live counter.
     */
    fun drawDataProgressPanel(
        canvas: Canvas, area: RectF, slide: MotionSlide, typeface: Typeface, progress: Float, t: Float
    ) {
        val pctTarget = if (slide.targetPercent in 1..100) slide.targetPercent else 78
        val fillFrac = easeOutCubic((progress / 0.72f).coerceIn(0f, 1f))
        val curPct = (pctTarget * fillFrac).toInt()
        val theme = slide.theme

        paint.color = theme.cardBgHex
        canvas.drawRoundRect(area, 28f, 28f, paint)
        stroke.color = theme.accentPrimaryHex
        stroke.strokeWidth = 4.5f
        canvas.drawRoundRect(area, 28f, 28f, stroke)

        // Circular radial gauge on left
        val gaugeR = min(area.width() * 0.21f, area.height() * 0.31f)
        val gcx = area.left + gaugeR + 34f
        val gcy = area.centerY()
        stroke.color = Color.argb(45, Color.red(theme.inkColorHex), Color.green(theme.inkColorHex), Color.blue(theme.inkColorHex))
        stroke.strokeWidth = gaugeR * 0.20f
        stroke.strokeCap = Paint.Cap.ROUND
        canvas.drawCircle(gcx, gcy, gaugeR, stroke)

        stroke.shader = LinearGradient(
            gcx - gaugeR, gcy - gaugeR, gcx + gaugeR, gcy + gaugeR,
            intArrayOf(theme.accentPrimaryHex, theme.accentSecondaryHex), null, Shader.TileMode.CLAMP
        )
        rect.set(gcx - gaugeR, gcy - gaugeR, gcx + gaugeR, gcy + gaugeR)
        canvas.drawArc(rect, -90f, 360f * (curPct / 100f), false, stroke)
        stroke.shader = null

        val hasBengali = slide.text.any { it in '\u0980'..'\u09FF' }
        val pctStr = if (hasBengali) "${toBengaliDigits(curPct)}%" else "$curPct%"
        paint.color = theme.inkColorHex
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textSize = gaugeR * 0.54f
        canvas.drawText(pctStr, gcx, gcy + paint.textSize * 0.34f, paint)

        // Right side: Live rolling counter + horizontal progress bar
        val rightX = gcx + gaugeR + 34f
        val rightW = (area.right - rightX - 28f).coerceAtLeast(120f)
        val counterVal = if (slide.counterValue > 0L) slide.counterValue else pctTarget.toLong()
        val rolling = (counterVal * fillFrac).toLong()
        val rollingFormatted = if (hasBengali) toBengaliDigits(rolling) else rolling.toString()
        val displayCounter = "${slide.counterPrefix}$rollingFormatted${slide.counterSuffix.ifBlank { if (slide.counterValue > 0L) "" else "%" }}"

        paint.textAlign = Paint.Align.LEFT
        paint.color = theme.accentPrimaryHex
        paint.textSize = min(area.height() * 0.22f, 44f)
        canvas.drawText(
            TextUtils.ellipsize(displayCounter, TextPaint(paint), rightW, TextUtils.TruncateAt.END).toString(),
            rightX, area.centerY() - 18f, paint
        )

        // Horizontal sleek bar
        val barH = min(area.height() * 0.14f, 26f)
        val barY = area.centerY() + 18f
        paint.color = Color.argb(36, 15, 23, 42)
        rect.set(rightX, barY, rightX + rightW, barY + barH)
        canvas.drawRoundRect(rect, barH / 2f, barH / 2f, paint)
        paint.shader = LinearGradient(
            rightX, barY, rightX + rightW, barY,
            intArrayOf(theme.accentPrimaryHex, theme.accentSecondaryHex), null, Shader.TileMode.CLAMP
        )
        rect.set(rightX, barY, rightX + rightW * (curPct / 100f).coerceAtLeast(0.06f), barY + barH)
        canvas.drawRoundRect(rect, barH / 2f, barH / 2f, paint)
        paint.shader = null

        // Subtle animated pulse dot at end of bar
        paint.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(rect.right - barH * 0.4f, barY + barH * 0.5f, barH * (0.28f + 0.06f * sin(t * 8f)), paint)
    }

    /**
     * Staggered 2×2 Grid Cards revealed sequentially (1st, 2nd, 3rd, 4th) synced with timestamp.
     */
    fun drawStaggeredGridPanel(
        canvas: Canvas, area: RectF, slide: MotionSlide, typeface: Typeface, progress: Float
    ) {
        val rawTokens = slide.text.split(Regex("[,;।!?\n]+|\\s+এবং\\s+|\\s+ও\\s+"))
            .map { it.trim() }.filter { it.isNotEmpty() }
        val points = if (rawTokens.size >= 4) rawTokens.take(4) else listOf(
            rawTokens.getOrNull(0) ?: "দ্রুত তথ্য যাচাই",
            rawTokens.getOrNull(1) ?: "সঠিক নিয়ম অনুসরণ",
            rawTokens.getOrNull(2) ?: "নিরাপদ লেনদেন",
            rawTokens.getOrNull(3) ?: "নিশ্চিত ফলাফল"
        )
        val gap = 14f
        val cellW = (area.width() - gap) / 2f
        val cellH = (area.height() - gap) / 2f
        val colors = intArrayOf(0xFF0EA5E9.toInt(), 0xFF10B981.toInt(), 0xFF9B1FE8.toInt(), 0xFFF97316.toInt())

        for (i in 0..3) {
            val col = i % 2
            val row = i / 2
            val enterT = ((progress - i * 0.14f) / 0.24f).coerceIn(0f, 1f)
            val eased = easeOutBack(enterT)
            val sc = 0.82f + 0.18f * eased
            val a = (165 + (enterT * 90f).toInt()).coerceIn(165, 255)

            val left = area.left + col * (cellW + gap)
            val top = area.top + row * (cellH + gap)
            val box = RectF(left, top, left + cellW, top + cellH)
            canvas.save()
            canvas.scale(sc, sc, box.centerX(), box.centerY())

            paint.color = Color.argb(a, Color.red(slide.theme.cardBgHex), Color.green(slide.theme.cardBgHex), Color.blue(slide.theme.cardBgHex))
            canvas.drawRoundRect(box, 22f, 22f, paint)
            stroke.color = Color.argb(a, Color.red(colors[i]), Color.green(colors[i]), Color.blue(colors[i]))
            stroke.strokeWidth = 4f
            canvas.drawRoundRect(box, 22f, 22f, stroke)

            // Number pill
            val nr = min(cellH * 0.20f, 24f)
            paint.color = colors[i]
            canvas.drawCircle(box.left + nr + 14f, box.top + nr + 14f, nr, paint)
            paint.color = 0xFFFFFFFF.toInt()
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = typeface
            paint.isFakeBoldText = true
            paint.textSize = nr * 1.05f
            canvas.drawText(toBengaliDigits(i + 1), box.left + nr + 14f, box.top + nr + 14f + paint.textSize * 0.34f, paint)

            // Check mark when settled
            if (enterT > 0.72f) {
                paint.color = 0xFF10B981.toInt()
                paint.textSize = nr * 1.05f
                canvas.drawText("✔", box.right - 26f, box.top + nr + 20f, paint)
            }

            paint.color = slide.theme.inkColorHex
            paint.textAlign = Paint.Align.LEFT
            paint.textSize = min(cellH * 0.22f, 24f)
            val line = TextUtils.ellipsize(points[i], TextPaint(paint), box.width() - 32f, TextUtils.TruncateAt.END).toString()
            canvas.drawText(line, box.left + 16f, box.bottom - box.height() * 0.24f, paint)
            canvas.restore()
        }
    }

    /**
     * Floating 2D/3D Smartphone Frame — Incoming Call / Scam Alert Overlay.
     */
    fun drawPhoneCallMockup(
        canvas: Canvas, cx: Float, cy: Float, phoneW: Float, phoneH: Float,
        slide: MotionSlide, typeface: Typeface, t: Float, beat: Float
    ) {
        val left = cx - phoneW / 2f
        val top = cy - phoneH / 2f
        val shake = sin(t * 22f) * (2.2f + beat * 2.8f)
        canvas.save()
        canvas.translate(shake, 0f)

        drawPhoneShell(canvas, left, top, phoneW, phoneH, 0xFF0F172A.toInt(), 0xFF1E1B4B.toInt())

        // Pulsing expanding call radar waves
        val ringY = top + phoneH * 0.30f
        for (i in 0..2) {
            val phase = ((t * 1.4f + i * 0.33f) % 1f)
            stroke.color = Color.argb(((1f - phase) * 190).toInt(), 34, 197, 94)
            stroke.strokeWidth = 3.5f
            canvas.drawCircle(cx, ringY, phoneW * (0.17f + phase * 0.22f), stroke)
        }

        // Caller avatar orb
        paint.color = 0xFF10B981.toInt()
        canvas.drawCircle(cx, ringY, phoneW * 0.16f, paint)
        emojiPaint.textSize = phoneW * 0.18f
        canvas.drawText(if (slide.emoji.isNotBlank() && slide.emoji != "⚠️") slide.emoji else "📞", cx, ringY + phoneW * 0.06f, emojiPaint)

        // Bilingual status label
        paint.color = 0xFF86EFAC.toInt()
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textSize = (phoneW * 0.078f).coerceIn(9f, 16f)
        canvas.drawText("কল চলছে • Calling", cx, top + phoneH * 0.51f, paint)

        // Caller label / number
        paint.color = 0xFFFFFFFF.toInt()
        paint.textSize = (phoneW * 0.082f).coerceIn(9f, 17f)
        val caller = slide.phoneSubtitle.ifBlank { "অজানা নম্বর • Unknown" }
        canvas.drawText(
            TextUtils.ellipsize(caller, TextPaint(paint), phoneW * 0.86f, TextUtils.TruncateAt.END).toString(),
            cx, top + phoneH * 0.585f, paint
        )

        // Live ticking call timer (00:01, 00:02, ...)
        val totalSec = t.toInt().coerceAtLeast(1) % 3600
        val mins = totalSec / 60
        val secs = totalSec % 60
        val timerText = String.format("%02d:%02d", mins, secs)
        paint.color = 0xFFFDE047.toInt()
        paint.textSize = (phoneW * 0.10f).coerceIn(11f, 20f)
        canvas.drawText(timerText, cx, top + phoneH * 0.665f, paint)

        // Live pulsing audio soundwave bars
        val waveBaseY = top + phoneH * 0.74f
        val barCount = 7
        val barW = (phoneW * 0.048f).coerceAtLeast(3f)
        val barGap = barW * 1.65f
        val startX = cx - ((barCount - 1) * barGap) * 0.5f
        for (b in 0 until barCount) {
            val env = 0.45f + 0.55f * abs(sin(t * 7.8f + b * 0.9f))
            val bh = phoneH * (0.025f + 0.065f * env * (0.65f + beat * 0.55f))
            val bx = startX + b * barGap
            paint.color = if (b % 2 == 0) 0xFF38BDF8.toInt() else 0xFF22C55E.toInt()
            canvas.drawRoundRect(RectF(bx - barW * 0.5f, waveBaseY - bh * 0.5f, bx + barW * 0.5f, waveBaseY + bh * 0.5f), barW, barW, paint)
        }

        // Red End & Green Accept buttons
        val btnY = top + phoneH * 0.87f
        val br = phoneW * 0.105f
        paint.color = 0xFFEF4444.toInt()
        canvas.drawCircle(cx - phoneW * 0.22f, btnY, br, paint)
        paint.color = 0xFF10B981.toInt()
        canvas.drawCircle(cx + phoneW * 0.22f, btnY, br, paint)
        emojiPaint.textSize = br * 0.92f
        canvas.drawText("✖", cx - phoneW * 0.22f, btnY + br * 0.34f, emojiPaint)
        canvas.drawText("📞", cx + phoneW * 0.22f, btnY + br * 0.34f, emojiPaint)
        canvas.restore()
    }

    /**
     * Floating Smartphone Frame — Auto-Typing Digital Form / Document / Chat Simulation.
     */
    fun drawPhoneFormMockup(
        canvas: Canvas, cx: Float, cy: Float, phoneW: Float, phoneH: Float,
        slide: MotionSlide, typeface: Typeface, progress: Float
    ) {
        val left = cx - phoneW / 2f
        val top = cy - phoneH / 2f
        drawPhoneShell(canvas, left, top, phoneW, phoneH, 0xFFF8FAFC.toInt(), 0xFFE2E8F0.toInt())

        // Header bar inside phone
        paint.color = slide.theme.mastheadBgHex
        rect.set(left + 12f, top + 34f, left + phoneW - 12f, top + phoneH * 0.22f)
        canvas.drawRoundRect(rect, 12f, 12f, paint)
        paint.color = 0xFFFFFFFF.toInt()
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textSize = phoneW * 0.080f
        canvas.drawText(slide.phoneSubtitle.ifBlank { "অনলাইন আবেদন ফর্ম" }, cx, rect.centerY() + paint.textSize * 0.35f, paint)

        val fields = listOf(
            "নাম" to "যাচাইকৃত ব্যবহারকারী",
            "নম্বর" to "০১XXX-XXXXXX",
            "তথ্য" to "এনআইডি / রেজিস্ট্রেশন",
            "স্ট্যাটাস" to "সফলভাবে সম্পন্ন ✔"
        )
        val fieldH = (phoneH * 0.62f) / fields.size
        fields.forEachIndexed { idx, (label, valText) ->
            val fy = top + phoneH * 0.26f + idx * fieldH
            val rowP = ((progress - idx * 0.16f) / 0.22f).coerceIn(0f, 1f)
            paint.color = 0xFF334155.toInt()
            paint.textAlign = Paint.Align.LEFT
            paint.textSize = phoneW * 0.062f
            canvas.drawText(label, left + 22f, fy + 16f, paint)

            val inputRect = RectF(left + 20f, fy + 22f, left + phoneW - 20f, fy + fieldH - 8f)
            paint.color = 0xFFFFFFFF.toInt()
            canvas.drawRoundRect(inputRect, 10f, 10f, paint)
            stroke.color = if (rowP >= 0.99f) 0xFF10B981.toInt() else slide.theme.accentPrimaryHex
            stroke.strokeWidth = 2.5f
            canvas.drawRoundRect(inputRect, 10f, 10f, stroke)

            if (rowP > 0.05f) {
                canvas.save()
                canvas.clipRect(inputRect.left + 8f, inputRect.top, inputRect.left + 8f + (inputRect.width() - 16f) * rowP, inputRect.bottom)
                paint.color = if (idx == 3) 0xFF059669.toInt() else 0xFF0F172A.toInt()
                paint.textSize = phoneW * 0.062f
                canvas.drawText(valText, inputRect.left + 10f, inputRect.centerY() + paint.textSize * 0.34f, paint)
                canvas.restore()
            }
        }
    }

    private fun drawPhoneShell(canvas: Canvas, left: Float, top: Float, w: Float, h: Float, screenTop: Int, screenBot: Int) {
        // Drop shadow
        paint.color = 0x55000000
        canvas.drawRoundRect(RectF(left + 10f, top + 14f, left + w + 10f, top + h + 14f), 34f, 34f, paint)
        // Outer metallic frame
        paint.color = 0xFF1E293B.toInt()
        canvas.drawRoundRect(RectF(left, top, left + w, top + h), 32f, 32f, paint)
        stroke.color = 0xFF64748B.toInt()
        stroke.strokeWidth = 4f
        canvas.drawRoundRect(RectF(left, top, left + w, top + h), 32f, 32f, stroke)
        // Screen area
        paint.shader = LinearGradient(left, top, left, top + h, intArrayOf(screenTop, screenBot), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(left + 9f, top + 9f, left + w - 9f, top + h - 9f), 25f, 25f, paint)
        paint.shader = null
        // Dynamic notch pill
        paint.color = 0xFF020617.toInt()
        canvas.drawRoundRect(RectF(left + w * 0.33f, top + 14f, left + w * 0.67f, top + 28f), 8f, 8f, paint)
    }

    /**
     * Zoomable Stylized Map with glowing route path & dropping location pin.
     */
    fun drawMapLocationPanel(
        canvas: Canvas, area: RectF, slide: MotionSlide, typeface: Typeface, progress: Float, t: Float
    ) {
        val zoom = 1f + 0.08f * easeOutCubic((progress / 0.6f).coerceIn(0f, 1f))
        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(area, 28f, 28f, Path.Direction.CW) })
        paint.color = 0xFFE2E8F0.toInt()
        canvas.drawRect(area, paint)

        canvas.scale(zoom, zoom, area.centerX(), area.centerY())
        // Map grid streets & green parks
        paint.color = 0xFFBBF7D0.toInt()
        canvas.drawRoundRect(RectF(area.left + 18f, area.top + 18f, area.left + area.width() * 0.38f, area.top + area.height() * 0.45f), 20f, 20f, paint)
        paint.color = 0xFFBAE6FD.toInt()
        canvas.drawRoundRect(RectF(area.right - area.width() * 0.34f, area.bottom - area.height() * 0.42f, area.right - 14f, area.bottom - 14f), 20f, 20f, paint)

        stroke.color = 0xFFFFFFFF.toInt()
        stroke.strokeWidth = 10f
        for (i in 1..4) {
            val y = area.top + area.height() * (i / 5f)
            canvas.drawLine(area.left, y, area.right, y, stroke)
            val x = area.left + area.width() * (i / 5f)
            canvas.drawLine(x, area.top, x, area.bottom, stroke)
        }

        // Animated glowing route curve
        stroke.color = 0xFF2563EB.toInt()
        stroke.strokeWidth = 7f
        stroke.strokeCap = Paint.Cap.ROUND
        path.reset()
        path.moveTo(area.left + area.width() * 0.16f, area.bottom - area.height() * 0.20f)
        path.quadTo(area.centerX(), area.bottom - area.height() * 0.56f, area.centerX(), area.centerY() - 8f)
        canvas.drawPath(path, stroke)

        // Pulsing ring at pin drop target
        val drop = easeOutBack(((progress - 0.10f) / 0.35f).coerceIn(0f, 1f))
        val targetX = area.centerX()
        val targetY = area.centerY() - 8f
        val pulseR = 16f + (t * 28f) % 40f
        stroke.color = Color.argb((180 - (pulseR * 2.5f)).toInt().coerceIn(20, 180), 239, 68, 68)
        stroke.strokeWidth = 4f
        canvas.drawCircle(targetX, targetY, pulseR, stroke)

        // Dropping location pin
        val pinY = targetY - (1f - drop) * 90f
        paint.color = 0xFFDC2626.toInt()
        canvas.drawCircle(targetX, pinY - 28f, 24f, paint)
        path.reset()
        path.moveTo(targetX - 18f, pinY - 14f)
        path.lineTo(targetX + 18f, pinY - 14f)
        path.lineTo(targetX, pinY + 8f)
        path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(targetX, pinY - 28f, 10f, paint)
        canvas.restore()

        // Border & location label pill
        stroke.color = slide.theme.accentPrimaryHex
        stroke.strokeWidth = 4.5f
        canvas.drawRoundRect(area, 28f, 28f, stroke)

        val loc = slide.phoneSubtitle.ifBlank { "বাংলাদেশ" }
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textSize = 24f
        val lw = (paint.measureText("📍 $loc") + 38f).coerceAtMost(area.width() - 32f)
        rect.set(area.left + 16f, area.bottom - 58f, area.left + 16f + lw, area.bottom - 14f)
        paint.color = 0xEE0F172A.toInt()
        canvas.drawRoundRect(rect, 22f, 22f, paint)
        paint.color = 0xFFFFFFFF.toInt()
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("📍 $loc", rect.centerX(), rect.centerY() + 8f, paint)
    }

    /**
     * Smart Abstract Kinetic background art so unmatched slides always look energetic & polished.
     */
    fun drawAbstractKineticOrbits(canvas: Canvas, w: Float, h: Float, accent1: Int, accent2: Int, t: Float, beat: Float) {
        val cx = w * 0.5f
        val cy = h * 0.30f
        val maxR = min(w, h) * 0.24f
        paint.shader = RadialGradient(cx, cy, maxR * (1.25f + beat * 0.25f), intArrayOf(Color.argb(95, Color.red(accent1), Color.green(accent1), Color.blue(accent1)), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, maxR * 1.4f, paint)
        paint.shader = null
        stroke.color = Color.argb(120, Color.red(accent2), Color.green(accent2), Color.blue(accent2))
        stroke.strokeWidth = 4f
        canvas.drawCircle(cx, cy, maxR * (0.85f + 0.08f * sin(t * 2f)), stroke)
        for (i in 0..5) {
            val ang = t * 0.9f + i * (Math.PI / 3.0)
            val ox = cx + (cos(ang) * maxR * 0.92f).toFloat()
            val oy = cy + (sin(ang) * maxR * 0.62f).toFloat()
            paint.color = if (i % 2 == 0) accent1 else accent2
            canvas.drawCircle(ox, oy, 8f + beat * 6f, paint)
        }
    }
}
