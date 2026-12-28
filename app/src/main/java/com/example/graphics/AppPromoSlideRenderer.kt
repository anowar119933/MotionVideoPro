package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import com.example.data.AppScreenshotManager
import com.example.data.FactCheckEngine
import com.example.data.MotionSlide
import kotlin.math.min
import kotlin.math.sin

/**
 * Dedicated renderer for `scene_type == "app_promo"` slides when `promote_app == true`.
 * Renders identically in Compose live preview and offline MP4 export.
 */
object AppPromoSlideRenderer {

    data class TimedKeyword(
        val label: String,
        val iconHint: String,
        val triggerProgress: Float
    )

    fun computeTimedKeywords(slide: MotionSlide): List<TimedKeyword> {
        val kws = slide.highlightedKeywords.map { it.trim() }.filter { it.isNotEmpty() }
        val icons = slide.icons.map { it.trim() }.filter { it.isNotEmpty() }
        if (kws.isEmpty() && icons.isEmpty()) return emptyList()

        val text = slide.text
        val totalLen = text.length.coerceAtLeast(1)
        val count = maxOf(kws.size, icons.size)

        return (0 until count).map { i ->
            val kw = kws.getOrElse(i) { "" }
            val ic = icons.getOrElse(i) { "" }
            val posIdx = if (kw.isNotEmpty()) text.indexOf(kw, ignoreCase = true) else -1
            val ratio = if (posIdx >= 0) {
                (posIdx.toFloat() / totalLen.toFloat()).coerceIn(0.06f, 0.86f)
            } else {
                (0.08f + (i.toFloat() / count.coerceAtLeast(1).toFloat()) * 0.72f).coerceIn(0.06f, 0.86f)
            }
            TimedKeyword(
                label = kw.ifBlank { ic },
                iconHint = ic.ifBlank { kw },
                triggerProgress = ratio
            )
        }
    }

    /**
     * Draws timed keyword icon/badge pop-ins aligned with when each keyword is spoken.
     * Uses user-supplied icons first, then strict matching — never random unrelated icons.
     */
    fun drawTimedKeywordPopBadges(
        canvas: Canvas,
        area: RectF,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        maxVisible: Int = 3
    ) {
        val items = computeTimedKeywords(slide)
        if (items.isEmpty()) return

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        p.typeface = tf
        p.isFakeBoldText = true

        // Active items whose trigger time has arrived (or is just about to arrive)
        val active = items.filter { progress >= it.triggerProgress - 0.04f }.takeLast(maxVisible)
        if (active.isEmpty()) return

        val pillH = (min(area.width(), area.height()) * 0.068f).coerceIn(28f, 44f)
        p.textSize = pillH * 0.44f
        val gap = 10f

        var cursorX = area.left
        var rowY = area.bottom - pillH - 6f

        active.forEachIndexed { idx, item ->
            val local = ((progress - (item.triggerProgress - 0.04f)) / 0.14f).coerceIn(0f, 1f)
            val scale = DynamicMotionWidgets.easeOutBack(local).coerceIn(0.05f, 1.15f)
            val alpha = (local * 255f).toInt().coerceIn(0, 255)
            val matched = SmartIconMatcher.matchStrict(item.iconHint)
            val hasIcon = matched != null
            val textW = p.measureText(item.label.take(18))
            val pillW = (textW + (if (hasIcon) pillH * 0.92f else 0f) + 28f).coerceAtMost(area.width() * 0.65f)

            if (cursorX + pillW > area.right && idx > 0) {
                cursorX = area.left
                rowY -= (pillH + 8f)
            }
            if (rowY < area.top) return@forEachIndexed

            val pillRect = RectF(cursorX, rowY, cursorX + pillW, rowY + pillH)
            val bob = sin(t * 3.8f + idx * 1.1f) * 2.2f

            canvas.save()
            canvas.translate(0f, bob)
            canvas.scale(scale, scale, pillRect.centerX(), pillRect.centerY())

            // Shadow
            p.color = Color.argb((alpha * 0.42f).toInt(), 0, 0, 0)
            canvas.drawRoundRect(
                RectF(pillRect.left, pillRect.top + 3f, pillRect.right, pillRect.bottom + 4f),
                pillH * 0.5f, pillH * 0.5f, p
            )
            // Fill
            p.color = Color.argb((alpha * 0.94f).toInt(), 15, 23, 42)
            canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, p)
            stroke.color = Color.argb(alpha, 56, 189, 248)
            stroke.strokeWidth = 2.4f
            canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, stroke)

            var txLeft = pillRect.left + 14f
            if (matched != null) {
                val boxSize = pillH * 0.72f
                PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                    canvas = canvas,
                    icon = matched,
                    cx = pillRect.left + 10f + boxSize * 0.5f,
                    cy = pillRect.centerY(),
                    boxSize = boxSize,
                    t = t,
                    beat = 0.4f,
                    showBadgePill = false,
                    phaseOffset = idx * 0.5f,
                    badgeTypeface = tf
                )
                txLeft = pillRect.left + boxSize + 18f
            }

            p.color = Color.argb(alpha, 253, 224, 71)
            p.textAlign = Paint.Align.LEFT
            canvas.drawText(
                item.label.take(18),
                txLeft,
                pillRect.centerY() + p.textSize * 0.34f,
                p
            )
            canvas.restore()
            cursorX += pillW + gap
        }
    }

    fun renderAppPromoFrame(
        canvas: Canvas,
        context: Context,
        width: Int,
        height: Int,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        tf: Typeface,
        brandName: String = ""
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val isPortrait = h > w * 1.05f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        // 1. Sleek studio gradient background
        p.shader = LinearGradient(
            0f, 0f, w, h,
            intArrayOf(0xFF071127.toInt(), 0xFF0B1E3D.toInt(), 0xFF050A18.toInt()),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, p)
        p.shader = null

        // Subtle ambient accent orbs
        val orbAlpha = (42 + 16 * sin(t * 1.4f)).toInt()
        p.color = Color.argb(orbAlpha, 0, 229, 255)
        canvas.drawCircle(w * 0.18f, h * 0.22f, min(w, h) * 0.36f, p)
        p.color = Color.argb(orbAlpha, 16, 185, 129)
        canvas.drawCircle(w * 0.85f, h * 0.78f, min(w, h) * 0.34f, p)

        // 2. Determine layout zones
        val pad = w * 0.05f
        val headerBottom = if (slide.headline.isNotBlank()) h * (if (isPortrait) 0.135f else 0.155f) else h * 0.05f
        val shotRect: RectF
        val textRect: RectF

        if (isPortrait) {
            val shotTop = headerBottom + 12f
            val shotBottom = h * 0.65f
            val shotW = (w - pad * 2f).coerceAtMost((shotBottom - shotTop) * 0.86f)
            val left = (w - shotW) * 0.5f
            shotRect = RectF(left, shotTop, left + shotW, shotBottom)
            textRect = RectF(pad, shotBottom + 18f, w - pad, h * 0.94f)
        } else {
            val top = headerBottom + 12f
            val bottom = h * 0.92f
            val shotW = (w - pad * 2f) * 0.48f
            shotRect = RectF(pad, top, pad + shotW, bottom)
            textRect = RectF(shotRect.right + 28f, top + 8f, w - pad, bottom)
        }

        // 3. Optional Headline pill at top
        if (slide.headline.isNotBlank()) {
            val hl = slide.headline.trim()
            p.typeface = tf
            p.isFakeBoldText = true
            p.textSize = (min(w, h) * 0.040f).coerceIn(22f, 44f)
            val maxHlW = w - pad * 2f
            val tw = p.measureText(hl).coerceAtMost(maxHlW - 36f)
            val pillW = (tw + 44f).coerceAtMost(maxHlW)
            val pillH = p.textSize * 1.75f
            val pillRect = RectF((w - pillW) * 0.5f, h * 0.045f, (w + pillW) * 0.5f, h * 0.045f + pillH)
            val enter = DynamicMotionWidgets.easeOutBack((progress / 0.22f).coerceIn(0f, 1f))
            canvas.save()
            canvas.scale(enter, enter, pillRect.centerX(), pillRect.centerY())
            p.color = 0xFF0F172A.toInt()
            canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, p)
            stroke.color = 0xFF00E5FF.toInt()
            stroke.strokeWidth = 3f
            canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, stroke)
            p.color = 0xFFFDE047.toInt()
            p.textAlign = Paint.Align.CENTER
            val displayHl = android.text.TextUtils.ellipsize(
                hl, TextPaint(p), pillW - 30f, android.text.TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(displayHl, pillRect.centerX(), pillRect.centerY() + p.textSize * 0.34f, p)
            canvas.restore()
        }

        // 4. App Workflow Screenshot Frame (user-assigned promo_images or ordered AppScreenshotManager)
        val shotBitmap = resolvePromoBitmap(context, slide, progress)
        drawScreenshotDeviceCard(canvas, shotRect, shotBitmap, progress, t, tf)

        // 5. Kinetic phrase-by-phrase highlighted script panel
        drawPhraseHighlightedPanel(canvas, textRect, slide, progress, tf)

        // 6. Timed keyword icon/badge pop-ins
        val badgeArea = RectF(textRect.left, textRect.top, textRect.right, textRect.bottom)
        drawTimedKeywordPopBadges(canvas, badgeArea, slide, progress, t, tf, maxVisible = 3)
    }

    private fun resolvePromoBitmap(context: Context, slide: MotionSlide, progress: Float): Bitmap? {
        AppScreenshotManager.ensureInitialized(context)
        val explicit = slide.promoImages.map { it.trim() }.filter { it.isNotEmpty() }
        if (explicit.isNotEmpty()) {
            val pickIdx = (progress * explicit.size).toInt().coerceIn(0, explicit.lastIndex)
            AppScreenshotManager.getBitmap(explicit[pickIdx], context)?.let { return it }
            // Try fallback if one key failed
            explicit.forEach { id ->
                AppScreenshotManager.getBitmap(id, context)?.let { return it }
            }
        }
        return AppScreenshotManager.getBitmapAt(slide.index, context)
    }

    private fun drawScreenshotDeviceCard(
        canvas: Canvas,
        area: RectF,
        bitmap: Bitmap?,
        progress: Float,
        t: Float,
        tf: Typeface
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val corner = (min(area.width(), area.height()) * 0.065f).coerceIn(18f, 34f)
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.25f).coerceIn(0f, 1f))
        val floatY = sin(t * 1.8f) * 4f

        canvas.save()
        canvas.translate(0f, floatY)
        canvas.scale(0.92f + 0.08f * enter, 0.92f + 0.08f * enter, area.centerX(), area.centerY())

        // Outer shadow
        p.color = 0x66000000
        canvas.drawRoundRect(
            RectF(area.left + 4f, area.top + 10f, area.right + 4f, area.bottom + 12f),
            corner, corner, p
        )

        // Frame bezel
        p.color = 0xFF0E1729.toInt()
        canvas.drawRoundRect(area, corner, corner, p)

        val pad = 10f
        val inner = RectF(area.left + pad, area.top + pad, area.right - pad, area.bottom - pad)
        val innerCorner = (corner - 6f).coerceAtLeast(10f)

        canvas.save()
        val clipPath = android.graphics.Path().apply {
            addRoundRect(inner, innerCorner, innerCorner, android.graphics.Path.Direction.CW)
        }
        canvas.clipPath(clipPath)

        if (bitmap != null && !bitmap.isRecycled) {
            // Smooth Ken Burns zoom inside screenshot frame
            val zoom = 1.0f + 0.06f * progress
            val dstW = inner.width() * zoom
            val dstH = inner.height() * zoom
            val srcRatio = bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f)
            val dstRatio = inner.width() / inner.height().coerceAtLeast(1f)

            val drawRect = if (srcRatio > dstRatio) {
                val h = dstH
                val w = h * srcRatio
                val left = inner.centerX() - w * 0.5f
                val top = inner.centerY() - h * 0.5f
                RectF(left, top, left + w, top + h)
            } else {
                val w = dstW
                val h = w / srcRatio
                val left = inner.centerX() - w * 0.5f
                val top = inner.centerY() - h * 0.5f
                RectF(left, top, left + w, top + h)
            }
            p.isFilterBitmap = true
            canvas.drawBitmap(bitmap, Rect(0, 0, bitmap.width, bitmap.height), drawRect, p)
        } else {
            p.color = 0xFF13223D.toInt()
            canvas.drawRect(inner, p)
            p.typeface = tf
            p.textAlign = Paint.Align.CENTER
            p.isFakeBoldText = true
            p.color = 0xFF93C5FD.toInt()
            p.textSize = (min(inner.width(), inner.height()) * 0.07f).coerceIn(16f, 28f)
            canvas.drawText("অ্যাপ স্ক্রিনশট যোগ করুন", inner.centerX(), inner.centerY(), p)
        }
        canvas.restore()

        // Luminous frame border
        stroke.color = 0xFF38BDF8.toInt()
        stroke.strokeWidth = 3.5f
        canvas.drawRoundRect(area, corner, corner, stroke)
        canvas.restore()
    }

    private fun drawPhraseHighlightedPanel(
        canvas: Canvas,
        area: RectF,
        slide: MotionSlide,
        progress: Float,
        tf: Typeface
    ) {
        val text = slide.text.trim()
        if (text.isEmpty()) return

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val panelCorner = 22f
        val panelBottom = (area.bottom - 52f).coerceAtLeast(area.top + 80f)
        val panel = RectF(area.left, area.top, area.right, panelBottom)

        p.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(panel, panelCorner, panelCorner, p)
        stroke.color = 0x8838BDF8.toInt()
        stroke.strokeWidth = 2.4f
        canvas.drawRoundRect(panel, panelCorner, panelCorner, stroke)

        val phrases = FactCheckEngine.splitPhrasesForVerdict(text)
            .ifEmpty { listOf(text) }
        val activePhraseIdx = (progress * phrases.size).toInt().coerceIn(0, phrases.lastIndex)
        val activePhrase = phrases[activePhraseIdx]
        val phraseStartProg = activePhraseIdx.toFloat() / phrases.size
        val phraseLocal = ((progress - phraseStartProg) * phrases.size).coerceIn(0f, 1f)

        val words = activePhrase.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val activeWordIdx = if (words.isNotEmpty()) {
            (phraseLocal * words.size).toInt().coerceIn(0, words.lastIndex)
        } else 0

        val spannable = SpannableString(activePhrase)
        if (words.isNotEmpty()) {
            var charCursor = 0
            words.forEachIndexed { idx, w ->
                val start = activePhrase.indexOf(w, startIndex = charCursor).coerceAtLeast(0)
                val end = (start + w.length).coerceAtMost(activePhrase.length)
                charCursor = end
                if (end > start) {
                    spannable.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    if (idx == activeWordIdx) {
                        spannable.setSpan(
                            BackgroundColorSpan(0x66FBBF24),
                            start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                        spannable.setSpan(
                            ForegroundColorSpan(0xFFFDE047.toInt()),
                            start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    } else if (idx < activeWordIdx) {
                        spannable.setSpan(
                            ForegroundColorSpan(0xFFFFFFFF.toInt()),
                            start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    } else {
                        spannable.setSpan(
                            ForegroundColorSpan(0xBBFFFFFF.toInt()),
                            start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    }
                }
            }
        }

        val availW = (panel.width() - 36f).toInt().coerceAtLeast(80)
        val availH = (panel.height() - 28f).coerceAtLeast(40f)
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            isFakeBoldText = true
            color = Color.WHITE
        }
        var fontSize = (min(panel.width(), panel.height()) * 0.16f).coerceIn(22f, 44f)
        var layout: StaticLayout
        while (true) {
            tp.textSize = fontSize
            layout = StaticLayout.Builder.obtain(spannable, 0, spannable.length, tp, availW)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(fontSize * 0.18f, 1.0f)
                .setIncludePad(false)
                .build()
            if (layout.height <= availH || fontSize <= 18f) break
            fontSize -= 2f
        }
        val ox = panel.left + 18f
        val oy = panel.centerY() - layout.height * 0.5f
        canvas.save()
        canvas.translate(ox, oy)
        layout.draw(canvas)
        canvas.restore()
    }
}
