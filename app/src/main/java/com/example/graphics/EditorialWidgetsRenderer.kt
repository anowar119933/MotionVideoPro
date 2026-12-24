package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.EditorialVisualAutoDetector
import com.example.data.EditorialWidgetType
import com.example.data.MotionSlide
import com.example.data.toBengaliDigits
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 8 Smart Auto-Visual Mapping Components for "Editorial Terracotta Dark":
 * 1. VS Balance Scale (2-side VS Card + tilting Balance Scale + dual-curve line chart)
 * 2. Staggered Stack Cards (active spoken point glows coral-red & zooms; others dim)
 * 3. Staircase Steps & 4-Step Circular Orbital Cycle
 * 4. Timeline, 3D Flip Calendar & 7-Day Habit Grid (✓)
 * 5. Money Count-Up / Roll-up Stats & Mini Dashboard
 * 6. Mac-Style AI Chat & Terminal Box (right red prompt pill + left bars + ✕ 3/5 → ✓ 5/5 পাস)
 * 7. Taped Polaroid Photo/Image Frame (warm white border + beige masking tape + red corner label)
 * 8. Warning Stamp & Animated Prohibition Sign (🚫 + "ভুল"/"মুখস্থ" slamming stamp)
 * 9. Equation Connector Card ([A] + [B] = [Big Red Result] with dotted curved connector & glowing dot)
 */
object EditorialWidgetsRenderer {

    private val bgEspresso = EditorialTerracottaBackdropEngine.BG_ESPRESSO
    private val coralRed = EditorialTerracottaBackdropEngine.CORAL_RED
    private val warmCream = EditorialTerracottaBackdropEngine.WARM_CREAM
    private val inkDark = EditorialTerracottaBackdropEngine.INK_DARK
    private val inkMuted = EditorialTerracottaBackdropEngine.INK_MUTED

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val emojiPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val rect = RectF()
    private val path = Path()

    fun renderEditorialWidget(
        canvas: Canvas,
        area: RectF,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        beat: Float,
        tf: Typeface
    ) {
        val analysis = EditorialVisualAutoDetector.analyzeForEditorial(slide, slide.index)
        val p = progress.coerceIn(0f, 1f)
        val enter = DynamicMotionWidgets.easeOutBack((p / 0.25f).coerceIn(0f, 1f))
        canvas.save()
        canvas.translate(0f, (1f - enter) * 28f)
        canvas.scale(0.95f + 0.05f * enter, 0.95f + 0.05f * enter, area.centerX(), area.centerY())

        when (analysis.widgetType) {
            EditorialWidgetType.VS_BALANCE_SCALE -> drawVsBalanceScale(canvas, area, slide, p, t, tf)
            EditorialWidgetType.STAGGERED_STACK, EditorialWidgetType.AUTO -> drawStaggeredStack(canvas, area, slide, p, t, tf)
            EditorialWidgetType.STAIRCASE_ORBIT -> drawStaircaseOrOrbit(canvas, area, slide, p, t, tf)
            EditorialWidgetType.TIMELINE_CALENDAR_HABIT -> drawTimelineCalendarHabit(canvas, area, slide, p, t, tf)
            EditorialWidgetType.MONEY_COUNT_UP -> drawMoneyCountUp(canvas, area, slide, p, t, tf)
            EditorialWidgetType.AI_CHAT_TERMINAL -> drawAiChatTerminal(canvas, area, slide, p, t, tf)
            EditorialWidgetType.TAPED_POLAROID_PHOTO -> drawTapedPolaroid(canvas, area, slide, analysis.stampLabel, p, t, tf)
            EditorialWidgetType.WARNING_STAMP_BAN -> drawWarningStampBan(canvas, area, slide, analysis.stampLabel, p, t, tf)
            EditorialWidgetType.EQUATION_CONNECTOR -> drawEquationConnector(canvas, area, slide, p, t, tf)
        }
        canvas.restore()
    }

    /** 1. 2-Side VS Card + Tilting Balance Scale (দাঁড়িপাল্লা) + Mini Dual-Curve Line Chart */
    private fun drawVsBalanceScale(canvas: Canvas, a: RectF, slide: MotionSlide, p: Float, t: Float, tf: Typeface) {
        val points = EditorialVisualAutoDetector.extractTalkingPoints(slide.text, 2)
        val leftTxt = points.getOrElse(0) { "আগের পদ্ধতি" }
        val rightTxt = points.getOrElse(1) { "স্মার্ট পদ্ধতি" }

        // Top half: Animated Balance Scale
        val scaleH = a.height() * 0.42f
        val pivotX = a.centerX()
        val pivotY = a.top + scaleH * 0.34f
        val beamHalf = a.width() * 0.31f
        val tiltRad = (0.20f * DynamicMotionWidgets.easeOutCubic((p / 0.55f).coerceIn(0f, 1f)) + sin(t * 2.0f) * 0.03f)

        // Stand pole & warm cream base
        strokePaint.color = warmCream
        strokePaint.strokeWidth = 6f
        canvas.drawLine(pivotX, pivotY, pivotX, a.top + scaleH * 0.90f, strokePaint)
        paint.color = warmCream
        canvas.drawRoundRect(
            RectF(pivotX - 42f, a.top + scaleH * 0.86f, pivotX + 42f, a.top + scaleH * 0.95f),
            8f, 8f, paint
        )

        // Tilting beam & hanging pans
        val lx = pivotX - cos(tiltRad) * beamHalf
        val ly = pivotY - sin(tiltRad) * beamHalf
        val rx = pivotX + cos(tiltRad) * beamHalf
        val ry = pivotY + sin(tiltRad) * beamHalf
        strokePaint.color = coralRed
        strokePaint.strokeWidth = 6.5f
        canvas.drawLine(lx, ly, rx, ry, strokePaint)
        paint.color = coralRed
        canvas.drawCircle(pivotX, pivotY, 10f, paint)

        drawScalePan(canvas, lx, ly + scaleH * 0.34f, "✕", 0xFF6B7280.toInt(), tf)
        drawScalePan(canvas, rx, ry + scaleH * 0.34f, "✓", coralRed, tf)

        // Bottom half: 2-Side VS Cards (Dark vs Warm Cream with active red glow)
        val cardsTop = a.top + scaleH + 10f
        val cardsH = (a.bottom - cardsTop).coerceAtLeast(80f)
        val gap = 16f
        val cw = (a.width() - gap) * 0.5f
        val leftCard = RectF(a.left, cardsTop, a.left + cw, cardsTop + cardsH)
        val rightCard = RectF(leftCard.right + gap, cardsTop, a.right, cardsTop + cardsH)

        drawEditorialCardBox(canvas, leftCard, isWarmCream = false, isGlowing = p < 0.5f)
        drawCardBodyText(canvas, leftCard, "আগে / তুলনা A", leftTxt, warmCream, 0xFFC5B8A8.toInt(), tf, 1f)

        drawEditorialCardBox(canvas, rightCard, isWarmCream = true, isGlowing = p >= 0.5f)
        drawCardBodyText(canvas, rightCard, "এখন / সেরা B", rightTxt, inkDark, coralRed, tf, 1f)

        // Center "VS" coral-red badge
        val vsR = min(cw * 0.17f, 24f)
        val vsCx = a.centerX()
        val vsCy = cardsTop + cardsH * 0.5f
        paint.color = coralRed
        canvas.drawCircle(vsCx, vsCy, vsR, paint)
        strokePaint.color = bgEspresso
        strokePaint.strokeWidth = 4f
        canvas.drawCircle(vsCx, vsCy, vsR, strokePaint)
        paint.color = Color.WHITE
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textSize = vsR * 0.78f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("VS", vsCx, vsCy + paint.textSize * 0.35f, paint)
    }

    private fun drawScalePan(canvas: Canvas, cx: Float, panY: Float, symbol: String, accent: Int, tf: Typeface) {
        strokePaint.color = 0x99F2ECE1.toInt()
        strokePaint.strokeWidth = 2.2f
        canvas.drawLine(cx, panY - 32f, cx - 22f, panY, strokePaint)
        canvas.drawLine(cx, panY - 32f, cx + 22f, panY, strokePaint)
        paint.color = accent
        canvas.drawArc(RectF(cx - 28f, panY - 10f, cx + 28f, panY + 14f), 0f, 180f, true, paint)
        paint.color = Color.WHITE
        paint.typeface = tf
        paint.textSize = 18f
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(symbol, cx, panY - 10f, paint)
    }

    /** 2. Staggered Stack Cards — only active spoken point glows bright coral-red & zooms slightly! */
    private fun drawStaggeredStack(canvas: Canvas, a: RectF, slide: MotionSlide, p: Float, t: Float, tf: Typeface) {
        val points = EditorialVisualAutoDetector.extractTalkingPoints(slide.text, 4)
        val count = points.size.coerceIn(1, 4)
        val activeIdx = (p * count).toInt().coerceIn(0, count - 1)
        val gap = 12f
        val rowH = ((a.height() - gap * (count - 1)) / count).coerceAtLeast(52f)
        val emojis = listOf(slide.emoji.ifBlank { "🔥" }, "🎯", "⚡", "🏆")

        points.forEachIndexed { idx, txt ->
            val enter = DynamicMotionWidgets.easeOutBack(((p - idx * 0.10f) / 0.28f).coerceIn(0f, 1f))
            val isActive = idx == activeIdx
            val shiftX = (1f - enter) * 44f + (if (idx % 2 == 1) 8f else 0f)
            val top = a.top + idx * (rowH + gap)
            val card = RectF(a.left + shiftX, top, a.right - (if (idx % 2 == 0) 8f else 0f), (top + rowH).coerceAtMost(a.bottom))
            val scale = if (isActive) 1.03f + sin(t * 5f) * 0.008f else 0.96f

            canvas.save()
            canvas.scale(scale, scale, card.centerX(), card.centerY())
            val alpha = if (isActive) 255 else 150
            drawEditorialCardBox(canvas, card, isWarmCream = isActive, isGlowing = isActive, alpha = alpha)

            // Left coral number badge + emoji
            val badgeR = min(card.height() * 0.30f, 22f)
            val bx = card.left + badgeR + 14f
            val by = card.centerY()
            paint.color = if (isActive) coralRed else 0xFF3E312C.toInt()
            canvas.drawCircle(bx, by, badgeR, paint)
            emojiPaint.textSize = badgeR * 1.08f
            canvas.drawText(emojis[idx % emojis.size], bx, by + emojiPaint.textSize * 0.35f, emojiPaint)

            // Text
            val ink = if (isActive) inkDark else warmCream
            val textRect = RectF(bx + badgeR + 14f, card.top + 8f, card.right - 14f, card.bottom - 8f)
            drawWrappedText(canvas, textRect, txt, ink, tf, if (isActive) 22f else 18f, bold = isActive)
            canvas.restore()
        }
    }

    /** 3. Rising Staircase Steps (left) + Rotating 4-Step Dotted Orbital Cycle (right) */
    private fun drawStaircaseOrOrbit(canvas: Canvas, a: RectF, slide: MotionSlide, p: Float, t: Float, tf: Typeface) {
        val points = EditorialVisualAutoDetector.extractTalkingPoints(slide.text, 4)
        val useOrbit = (slide.index % 2 == 1) || slide.text.lowercase().contains("অরবিট") || slide.text.lowercase().contains("চক্র")

        if (!useOrbit) {
            // Rising Staircase Steps
            val stepCount = points.size.coerceIn(2, 4)
            val gap = 8f
            val sw = (a.width() - gap * (stepCount - 1)) / stepCount
            val maxH = a.height() * 0.86f
            val active = (p * stepCount).toInt().coerceIn(0, stepCount - 1)
            for (i in 0 until stepCount) {
                val frac = (i + 1).toFloat() / stepCount
                val grow = DynamicMotionWidgets.easeOutBack(((p - i * 0.14f) / 0.28f).coerceIn(0f, 1f))
                val sh = maxH * frac * grow.coerceAtLeast(0.15f)
                val sx = a.left + i * (sw + gap)
                val box = RectF(sx, a.bottom - sh, sx + sw, a.bottom)
                drawEditorialCardBox(canvas, box, isWarmCream = i == active, isGlowing = i == active)
                paint.color = if (i == active) coralRed else 0xFF3F312C.toInt()
                canvas.drawCircle(box.centerX(), box.top + 22f, 16f, paint)
                paint.color = Color.WHITE
                paint.typeface = tf
                paint.isFakeBoldText = true
                paint.textSize = 16f
                paint.textAlign = Paint.Align.CENTER
                canvas.drawText(toBengaliDigits(i + 1), box.centerX(), box.top + 28f, paint)

                if (box.height() > 54f) {
                    val tr = RectF(box.left + 8f, box.top + 44f, box.right - 8f, box.bottom - 8f)
                    drawWrappedText(canvas, tr, points.getOrElse(i) { "ধাপ ${toBengaliDigits(i + 1)}" },
                        if (i == active) inkDark else warmCream, tf, 15f, bold = i == active)
                }
            }
        } else {
            // 4-Step Circular Dotted Orbital Cycle
            val cx = a.centerX()
            val cy = a.centerY()
            val r = min(a.width(), a.height()) * 0.34f
            strokePaint.color = 0xAAFFE4DC.toInt()
            strokePaint.strokeWidth = 2.6f
            strokePaint.pathEffect = DashPathEffect(floatArrayOf(10f, 8f), -t * 28f)
            canvas.drawCircle(cx, cy, r, strokePaint)
            strokePaint.pathEffect = null

            // Center coral pulse hub
            paint.color = coralRed
            canvas.drawCircle(cx, cy, r * 0.36f * (1f + sin(t * 3.5f) * 0.05f), paint)
            paint.color = Color.WHITE
            paint.typeface = tf
            paint.isFakeBoldText = true
            paint.textSize = (r * 0.22f).coerceIn(14f, 22f)
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("সাইকেল", cx, cy + paint.textSize * 0.34f, paint)

            val nodeCount = 4
            val active = (p * nodeCount).toInt().coerceIn(0, nodeCount - 1)
            for (i in 0 until nodeCount) {
                val ang = -PI.toFloat() * 0.5f + i * (2f * PI.toFloat() / nodeCount) + t * 0.22f
                val nx = cx + cos(ang) * r
                val ny = cy + sin(ang) * r
                val isAct = i == active
                val nr = (min(a.width(), a.height()) * (if (isAct) 0.13f else 0.105f)).coerceIn(22f, 44f)
                paint.color = if (isAct) warmCream else 0xFF281E1A.toInt()
                canvas.drawCircle(nx, ny, nr, paint)
                strokePaint.color = if (isAct) coralRed else 0x88E25B45.toInt()
                strokePaint.strokeWidth = if (isAct) 4f else 2f
                canvas.drawCircle(nx, ny, nr, strokePaint)
                paint.color = if (isAct) inkDark else warmCream
                paint.textSize = nr * 0.65f
                canvas.drawText(toBengaliDigits(i + 1), nx, ny + paint.textSize * 0.34f, paint)
            }
        }
    }

    /** 4. Red Progress Timeline + 3D Flip Calendar + 7-Day Habit Grid (✓) */
    private fun drawTimelineCalendarHabit(canvas: Canvas, a: RectF, slide: MotionSlide, p: Float, t: Float, tf: Typeface) {
        // Top: Red Progress Timeline Bar
        val lineY = a.top + a.height() * 0.15f
        val x0 = a.left + 20f
        val x1 = a.right - 20f
        strokePaint.color = 0x44F2ECE1
        strokePaint.strokeWidth = 6f
        canvas.drawLine(x0, lineY, x1, lineY, strokePaint)
        strokePaint.color = coralRed
        canvas.drawLine(x0, lineY, x0 + (x1 - x0) * p.coerceIn(0.08f, 1f), lineY, strokePaint)
        for (i in 0..3) {
            val nx = x0 + (x1 - x0) * (i / 3f)
            paint.color = if (p >= i / 3f - 0.05f) coralRed else 0xFF3E312C.toInt()
            canvas.drawCircle(nx, lineY, 10f, paint)
        }

        // Bottom Left: 3D Flip Calendar
        val botTop = a.top + a.height() * 0.28f
        val botH = (a.bottom - botTop).coerceAtLeast(80f)
        val calW = a.width() * 0.42f
        val calRect = RectF(a.left, botTop, a.left + calW, botTop + botH)
        drawEditorialCardBox(canvas, calRect, isWarmCream = true, isGlowing = true)
        val headerH = calRect.height() * 0.28f
        paint.color = coralRed
        canvas.drawRoundRect(RectF(calRect.left, calRect.top, calRect.right, calRect.top + headerH), 18f, 18f, paint)
        paint.color = Color.WHITE
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textSize = (headerH * 0.44f).coerceIn(13f, 20f)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("২০২৬", calRect.centerX(), calRect.top + headerH * 0.65f, paint)

        val flipDay = (1 + (p * 30).toInt()).coerceIn(1, 31)
        paint.color = inkDark
        paint.textSize = (calRect.height() * 0.42f).coerceIn(28f, 64f)
        canvas.drawText(toBengaliDigits(flipDay), calRect.centerX(), calRect.centerY() + headerH * 0.55f, paint)

        // Bottom Right: 7-Day Habit Grid (✓)
        val habitRect = RectF(calRect.right + 14f, botTop, a.right, botTop + botH)
        drawEditorialCardBox(canvas, habitRect, isWarmCream = false, isGlowing = false)
        paint.color = warmCream
        paint.textSize = 16f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("৭-দিনের অভ্যাস ট্র্যাকার", habitRect.left + 16f, habitRect.top + 28f, paint)

        val cols = 7
        val cellGap = 6f
        val innerW = habitRect.width() - 32f
        val cellW = ((innerW - cellGap * (cols - 1)) / cols).coerceAtLeast(14f)
        val cellY = habitRect.centerY() + 6f
        val days = listOf("শ", "র", "সো", "ম", "বু", "বৃ", "শু")
        val doneCount = (p * 7.5f).toInt().coerceIn(0, 7)
        for (d in 0 until cols) {
            val cx = habitRect.left + 16f + d * (cellW + cellGap)
            val box = RectF(cx, cellY - cellW * 0.55f, cx + cellW, cellY + cellW * 0.55f)
            val checked = d < doneCount
            paint.color = if (checked) coralRed else 0x33F2ECE1
            canvas.drawRoundRect(box, 8f, 8f, paint)
            paint.color = Color.WHITE
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = (cellW * 0.48f).coerceIn(11f, 18f)
            canvas.drawText(if (checked) "✓" else days[d], box.centerX(), box.centerY() + paint.textSize * 0.34f, paint)
        }
    }

    /** 5. Number Roll-Up / Count-Up Stats & Mini Shop Dashboard */
    private fun drawMoneyCountUp(canvas: Canvas, a: RectF, slide: MotionSlide, p: Float, t: Float, tf: Typeface) {
        val targetVal = slide.counterValue.takeIf { it > 0L }
            ?: EditorialVisualAutoDetector.extractTargetNumber(slide.text, 5000L)
        val easeP = DynamicMotionWidgets.easeOutCubic((p / 0.72f).coerceIn(0f, 1f))
        val curVal = (targetVal * easeP).toLong()
        val hasPercent = slide.text.contains("%") || slide.counterSuffix.contains("%")
        val hasTaka = slide.text.contains("টাকা") || slide.text.contains("৳") || slide.counterPrefix.contains("৳")
        val formatted = buildString {
            if (hasTaka) append("৳ ")
            append(toBengaliDigits(curVal))
            if (hasPercent) append("%")
        }

        drawEditorialCardBox(canvas, a, isWarmCream = true, isGlowing = true)
        paint.color = inkMuted
        paint.typeface = tf
        paint.textSize = 16f
        paint.isFakeBoldText = false
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("📊 লাইভ হিসাব ও গ্রোথ", a.left + 20f, a.top + 30f, paint)

        // Big coral-red animated count-up number
        paint.color = coralRed
        paint.isFakeBoldText = true
        paint.textSize = (min(a.width() * 0.16f, a.height() * 0.34f)).coerceIn(32f, 68f)
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(formatted, a.left + 20f, a.top + a.height() * 0.44f, paint)

        // Rising mini bar chart
        val barsTop = a.top + a.height() * 0.56f
        val barsBottom = a.bottom - 18f
        val availH = (barsBottom - barsTop).coerceAtLeast(30f)
        val barCount = 6
        val gap = 10f
        val bw = (a.width() - 40f - gap * (barCount - 1)) / barCount
        val heights = floatArrayOf(0.32f, 0.48f, 0.42f, 0.68f, 0.80f, 0.98f)
        for (i in 0 until barCount) {
            val bh = availH * heights[i] * DynamicMotionWidgets.easeOutBack(((p - i * 0.08f) / 0.3f).coerceIn(0f, 1f)).coerceAtLeast(0.08f)
            val bx = a.left + 20f + i * (bw + gap)
            paint.color = if (i == barCount - 1) coralRed else 0xFFD8CBB8.toInt()
            canvas.drawRoundRect(RectF(bx, barsBottom - bh, bx + bw, barsBottom), 8f, 8f, paint)
        }
    }

    /** 6. Mac-Style AI Chat & Terminal Box (right red prompt pill + left bars + ✕ 3/5 → ✓ 5/5 পাস) */
    private fun drawAiChatTerminal(canvas: Canvas, a: RectF, slide: MotionSlide, p: Float, t: Float, tf: Typeface) {
        drawEditorialCardBox(canvas, a, isWarmCream = false, isGlowing = true)
        val barH = 34f
        val dotColors = intArrayOf(0xFFEF4444.toInt(), 0xFFF59E0B.toInt(), 0xFF10B981.toInt())
        dotColors.forEachIndexed { idx, col ->
            paint.color = col
            canvas.drawCircle(a.left + 20f + idx * 18f, a.top + barH * 0.54f, 5.5f, paint)
        }
        strokePaint.color = 0x33F2ECE1
        strokePaint.strokeWidth = 1.4f
        canvas.drawLine(a.left + 12f, a.top + barH, a.right - 12f, a.top + barH, strokePaint)

        // Right-side red prompt pill typing
        val promptTxt = slide.text.take(36)
        val promptRect = RectF(a.left + a.width() * 0.24f, a.top + barH + 14f, a.right - 16f, a.top + barH + 62f)
        paint.color = coralRed
        canvas.drawRoundRect(promptRect, 16f, 16f, paint)
        drawWrappedText(canvas, RectF(promptRect.left + 12f, promptRect.top + 6f, promptRect.right - 12f, promptRect.bottom - 6f),
            promptTxt, Color.WHITE, tf, 15f, bold = true)

        // Left-side stepped response bars
        val respTop = promptRect.bottom + 18f
        val widths = floatArrayOf(0.76f, 0.62f, 0.82f)
        widths.forEachIndexed { idx, wf ->
            val lp = ((p - 0.18f - idx * 0.12f) / 0.22f).coerceIn(0f, 1f)
            if (lp > 0.02f) {
                val ry = respTop + idx * 20f
                paint.color = if (idx == 0) warmCream else 0x88F2ECE1.toInt()
                canvas.drawRoundRect(
                    RectF(a.left + 18f, ry, a.left + 18f + (a.width() - 36f) * wf * lp, ry + 10f),
                    5f, 5f, paint
                )
            }
        }

        // Animated test status pill: ✕ ৩/৫ -> ✓ ৫/৫ পাস
        val passed = p >= 0.56f
        val badgeTxt = if (passed) "✓ ৫/৫ পাস" else "✕ ৩/৫ চেকিং..."
        val bRect = RectF(a.left + 18f, a.bottom - 48f, a.left + 188f, a.bottom - 14f)
        paint.color = if (passed) 0xFF10B981.toInt() else 0xFFEF4444.toInt()
        canvas.drawRoundRect(bRect, 17f, 17f, paint)
        paint.color = Color.WHITE
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textSize = 15f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(badgeTxt, bRect.centerX(), bRect.centerY() + 5.5f, paint)
    }

    /** 7. Taped Polaroid Photo/Image Frame with beige masking tape & red corner label badge */
    private fun drawTapedPolaroid(canvas: Canvas, a: RectF, slide: MotionSlide, badgeLabel: String, p: Float, t: Float, tf: Typeface) {
        val frameW = (a.width() * 0.78f).coerceAtMost(a.height() * 0.92f)
        val frameH = (a.height() * 0.86f).coerceAtLeast(150f)
        val fx = a.centerX() - frameW * 0.5f
        val fy = a.centerY() - frameH * 0.5f
        val polaroid = RectF(fx, fy, fx + frameW, fy + frameH)

        canvas.save()
        canvas.rotate(-2.4f + sin(t * 1.2f) * 0.8f, polaroid.centerX(), polaroid.centerY())

        // Drop shadow + warm white polaroid border
        paint.color = 0x55000000
        canvas.drawRoundRect(RectF(polaroid.left + 8f, polaroid.top + 10f, polaroid.right + 8f, polaroid.bottom + 10f), 8f, 8f, paint)
        paint.color = 0xFFFBF8F2.toInt()
        canvas.drawRoundRect(polaroid, 8f, 8f, paint)

        // Photo area inside polaroid
        val photoRect = RectF(polaroid.left + 14f, polaroid.top + 14f, polaroid.right - 14f, polaroid.bottom - 52f)
        paint.shader = LinearGradient(
            photoRect.left, photoRect.top, photoRect.right, photoRect.bottom,
            intArrayOf(0xFF3E2723.toInt(), 0xFFD95D39.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(photoRect, paint)
        paint.shader = null

        // Auto-matched emoji / canvas hero inside the taped photo frame
        emojiPaint.textSize = min(photoRect.width(), photoRect.height()) * 0.44f
        canvas.drawText(slide.emoji.ifBlank { "📸" }, photoRect.centerX(), photoRect.centerY() + emojiPaint.textSize * 0.34f, emojiPaint)

        // Beige masking tape strips on top-left and top-right corners
        paint.color = 0xD9E6D5B8.toInt()
        canvas.save()
        canvas.rotate(-24f, polaroid.left + 26f, polaroid.top + 8f)
        canvas.drawRect(polaroid.left - 8f, polaroid.top - 10f, polaroid.left + 58f, polaroid.top + 14f, paint)
        canvas.restore()
        canvas.save()
        canvas.rotate(22f, polaroid.right - 26f, polaroid.top + 8f)
        canvas.drawRect(polaroid.right - 58f, polaroid.top - 10f, polaroid.right + 8f, polaroid.top + 14f, paint)
        canvas.restore()

        // Red corner label badge at bottom-left
        val lbl = badgeLabel.ifBlank { "বাস্তব উদাহরণ" }.take(20)
        paint.color = coralRed
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textSize = 14f
        val lw = paint.measureText(lbl) + 22f
        val bRect = RectF(polaroid.left + 12f, polaroid.bottom - 42f, polaroid.left + 12f + lw, polaroid.bottom - 12f)
        canvas.drawRoundRect(bRect, 6f, 6f, paint)
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(lbl, bRect.centerX(), bRect.centerY() + 5f, paint)

        canvas.restore()
    }

    /** 8. Warning Prohibition Sign (🚫) & Slamming Red Stamp ("ভুল" / "মুখস্থ" / "নিষেধ") */
    private fun drawWarningStampBan(canvas: Canvas, a: RectF, slide: MotionSlide, stampText: String, p: Float, t: Float, tf: Typeface) {
        drawEditorialCardBox(canvas, a, isWarmCream = true, isGlowing = true)
        drawCardBodyText(canvas, a, "🚫 সতর্কবার্তা", slide.text, inkDark, coralRed, tf, 0.85f)

        // Animated slamming red stamp in top-right/center corner
        val slamP = ((p - 0.16f) / 0.22f).coerceIn(0f, 1f)
        if (slamP > 0.01f) {
            val slamScale = 1.9f - 0.9f * DynamicMotionWidgets.easeOutBack(slamP)
            val label = stampText.ifBlank { "ভুল!" }.take(10)
            canvas.save()
            canvas.translate(a.centerX(), a.centerY() + 14f)
            canvas.rotate(-14f)
            canvas.scale(slamScale, slamScale)
            paint.color = 0xE6DC2626.toInt()
            strokePaint.color = 0xFFDC2626.toInt()
            strokePaint.strokeWidth = 6f
            val sRect = RectF(-92f, -34f, 92f, 34f)
            paint.color = 0x22DC2626
            canvas.drawRoundRect(sRect, 12f, 12f, paint)
            canvas.drawRoundRect(sRect, 12f, 12f, strokePaint)
            paint.color = 0xFFDC2626.toInt()
            paint.typeface = tf
            paint.isFakeBoldText = true
            paint.textSize = 34f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(label, 0f, 12f, paint)
            canvas.restore()
        }
    }

    /** 9. Equation Connector Card: [A] + [B] = [Big Red Result] with dotted curved connector & traveling dot */
    private fun drawEquationConnector(canvas: Canvas, a: RectF, slide: MotionSlide, p: Float, t: Float, tf: Typeface) {
        val pts = EditorialVisualAutoDetector.extractTalkingPoints(slide.text, 3)
        val txtA = pts.getOrElse(0) { "দক্ষতা" }
        val txtB = pts.getOrElse(1) { "অভ্যাস" }
        val txtRes = pts.getOrElse(2) { "বড় সাফল্য" }

        val topH = a.height() * 0.42f
        val boxW = (a.width() - 48f) * 0.5f
        val boxA = RectF(a.left, a.top, a.left + boxW, a.top + topH)
        val boxB = RectF(a.right - boxW, a.top, a.right, a.top + topH)
        val resBox = RectF(a.left + a.width() * 0.08f, a.top + topH + 42f, a.right - a.width() * 0.08f, a.bottom)

        drawEditorialCardBox(canvas, boxA, isWarmCream = true, isGlowing = false)
        drawCardBodyText(canvas, boxA, "কার্ড A", txtA, inkDark, coralRed, tf, 1f)

        // "+" circle
        paint.color = coralRed
        canvas.drawCircle(a.centerX(), boxA.centerY(), 18f, paint)
        paint.color = Color.WHITE
        paint.typeface = tf
        paint.textSize = 24f
        paint.textAlign = Paint.Align.CENTER
        paint.isFakeBoldText = true
        canvas.drawText("+", a.centerX(), boxA.centerY() + 8f, paint)

        drawEditorialCardBox(canvas, boxB, isWarmCream = true, isGlowing = false)
        drawCardBodyText(canvas, boxB, "কার্ড B", txtB, inkDark, coralRed, tf, 1f)

        // Curved dotted connector lines with traveling glowing dots
        val dotPos = (t * 0.55f) % 1f
        drawTravelingDotCurve(canvas, boxA.centerX(), boxA.bottom, resBox.centerX() - 24f, resBox.top, dotPos)
        drawTravelingDotCurve(canvas, boxB.centerX(), boxB.bottom, resBox.centerX() + 24f, resBox.top, (dotPos + 0.5f) % 1f)

        // Big Coral-Red Result Card
        paint.color = coralRed
        canvas.drawRoundRect(resBox, 22f, 22f, paint)
        strokePaint.color = 0xFFFFB4A2.toInt()
        strokePaint.strokeWidth = 3f
        canvas.drawRoundRect(resBox, 22f, 22f, strokePaint)
        drawCardBodyText(canvas, resBox, "= ফলাফল", txtRes, Color.WHITE, 0xFFFFDFD6.toInt(), tf, 1f)
    }

    private fun drawTravelingDotCurve(canvas: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, frac: Float) {
        path.reset()
        path.moveTo(x0, y0)
        path.quadTo((x0 + x1) * 0.5f, y0 + 26f, x1, y1)
        strokePaint.color = 0xAAFFE4DC.toInt()
        strokePaint.strokeWidth = 3f
        strokePaint.pathEffect = DashPathEffect(floatArrayOf(8f, 8f), 0f)
        canvas.drawPath(path, strokePaint)
        strokePaint.pathEffect = null

        val pm = PathMeasure(path, false)
        val pos = FloatArray(2)
        pm.getPosTan(pm.length * frac.coerceIn(0f, 1f), pos, null)
        paint.color = 0x66FFFFFF
        canvas.drawCircle(pos[0], pos[1], 11f, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(pos[0], pos[1], 5.5f, paint)
    }

    private fun drawEditorialCardBox(
        canvas: Canvas,
        box: RectF,
        isWarmCream: Boolean,
        isGlowing: Boolean,
        alpha: Int = 255
    ) {
        val corner = min(min(box.width(), box.height()) * 0.16f, 22f)
        if (isGlowing) {
            paint.color = Color.argb((alpha * 0.25f).toInt(), 226, 91, 69)
            rect.set(box.left - 4f, box.top - 4f, box.right + 4f, box.bottom + 4f)
            canvas.drawRoundRect(rect, corner + 4f, corner + 4f, paint)
        }
        paint.color = if (isWarmCream) Color.argb(alpha, 242, 236, 225) else Color.argb((alpha * 0.88f).toInt(), 32, 24, 21)
        canvas.drawRoundRect(box, corner, corner, paint)
        strokePaint.color = if (isGlowing) Color.argb(alpha, 226, 91, 69) else Color.argb((alpha * 0.35f).toInt(), 242, 236, 225)
        strokePaint.strokeWidth = if (isGlowing) 3.4f else 1.5f
        canvas.drawRoundRect(box, corner, corner, strokePaint)
    }

    private fun drawCardBodyText(
        canvas: Canvas,
        box: RectF,
        label: String,
        body: String,
        ink: Int,
        labelColor: Int,
        tf: Typeface,
        scaleHint: Float
    ) {
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textSize = 13f
        paint.color = labelColor
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(label, box.left + 14f, box.top + 22f, paint)
        val tr = RectF(box.left + 14f, box.top + 30f, box.right - 14f, box.bottom - 10f)
        drawWrappedText(canvas, tr, body, ink, tf, 20f * scaleHint, bold = true)
    }

    private fun drawWrappedText(
        canvas: Canvas,
        area: RectF,
        text: String,
        color: Int,
        tf: Typeface,
        maxSize: Float,
        bold: Boolean
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val availW = area.width().toInt().coerceAtLeast(48)
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            isFakeBoldText = bold
            this.color = color
            textSize = maxSize
        }
        var layout: StaticLayout
        while (true) {
            layout = StaticLayout.Builder.obtain(clean, 0, clean.length, tp, availW)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(tp.textSize * 0.14f, 1f)
                .setIncludePad(false)
                .build()
            if (layout.height <= area.height() || tp.textSize <= 13f) break
            tp.textSize -= 1.5f
        }
        canvas.save()
        canvas.clipRect(area)
        canvas.translate(area.left, area.top + ((area.height() - layout.height) * 0.5f).coerceAtLeast(0f))
        layout.draw(canvas)
        canvas.restore()
    }
}
