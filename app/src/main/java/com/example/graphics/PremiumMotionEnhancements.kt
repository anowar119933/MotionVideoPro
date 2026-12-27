package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.ForegroundColorSpan
import java.text.BreakIterator
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Shared 100% offline Canvas rendering helpers powering BOTH live Compose preview & MP4 export:
 * 1. 12 distinct rotating Premium Subtitle Card designs (no consecutive repeats, conjunct-safe,
 *    auto-fit inside box, separate semantic icon box hidden cleanly when no strict match exists).
 * 2. Pen-written top Title revealing Bengali text strictly by grapheme clusters (BreakIterator).
 * 3. Multi-brand Zoom & Glow Highlight (Bengali + English, all logos reused, name badge when
 *    no vector logo exists, sequential spotlight when multiple brands or tight space).
 * 4. Authentic App/Site Search & Typing Bar with verbatim grapheme-by-grapheme typing animation.
 *
 * Designed for smooth performance on low-RAM phones:
 * - Zero per-frame bitmap allocations
 * - Reused Paint / RectF / Path instances
 * - Bounded LRU cache for StaticLayout shaping
 */
object PremiumMotionEnhancements {

    private val BENGALI_LOCALE = Locale("bn", "BD")

    private val TITLE_COLORS = intArrayOf(
        0xFFFF4D6D.toInt(), // Coral Rose
        0xFFFFD60A.toInt(), // Electric Gold
        0xFF38BDF8.toInt(), // Sky Cyan
        0xFF4ADE80.toInt(), // Mint Emerald
        0xFFC084FC.toInt(), // Lavender
        0xFFFB923C.toInt(), // Tangerine
        0xFF2DD4BF.toInt(), // Aqua Teal
        0xFFF472B6.toInt(), // Hot Pink
        0xFFA3E635.toInt(), // Lime Spark
        0xFFFACC15.toInt()  // Sun Yellow
    )

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
    }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val outlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val tmpRect = RectF()
    private val clipPath = Path()
    private val path = Path()

    private data class CachedLayout(val layout: StaticLayout, val maxLineWidth: Float, val fontSize: Float)

    private val subtitleLayoutCache = object : LinkedHashMap<String, CachedLayout>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CachedLayout>?): Boolean =
            size > 48
    }

    private val titleLayoutCache = object : LinkedHashMap<String, StaticLayout>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, StaticLayout>?): Boolean =
            size > 24
    }

    private fun easeOutCubic(t: Float): Float {
        val u = 1f - t.coerceIn(0f, 1f)
        return 1f - u * u * u
    }

    private fun easeOutBack(t: Float): Float {
        val x = t.coerceIn(0f, 1f) - 1f
        return 1f + 2.70158f * x * x * x + 1.70158f * x * x
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

    // =========================================================================
    // 1. PEN-WRITTEN BENGALI TITLE (grapheme-cluster safe, ZERO shadow/outline)
    // =========================================================================

    fun drawPenWrittenTitle(
        canvas: Canvas,
        w: Float,
        h: Float,
        portrait: Boolean,
        title: String,
        progress: Float,
        tf: Typeface?,
        topYOverride: Float = -1f
    ) {
        if (title.isBlank()) return
        val safeX = w * 0.055f
        val padH = (min(w, h) * 0.028f).coerceIn(14f, 28f)
        val padV = (min(w, h) * 0.012f).coerceIn(8f, 16f)
        val safeW = (w - safeX * 2f - padH * 2f).toInt().coerceAtLeast(100)
        val topY = if (topYOverride >= 0f) topYOverride else if (portrait) h * 0.045f else h * 0.036f
        val boldTf = Typeface.create(tf ?: Typeface.DEFAULT, Typeface.BOLD)
        val rawSize = if (portrait) w * 0.064f else h * 0.068f
        val maxTitleH = if (portrait) h * 0.11f else h * 0.135f

        val cacheKey = "${boldTf.hashCode()}|$safeW|${rawSize.toInt()}|${maxTitleH.toInt()}|$title"
        val fillLayout = titleLayoutCache[cacheKey] ?: run {
            var fontSize = rawSize
            val minSize = (rawSize * 0.52f).coerceAtLeast(18f)
            var builtFill: StaticLayout
            val colored = buildMultiColorSpannable(title)
            while (true) {
                fillLayoutPaint(boldTf, fontSize)
                builtFill = StaticLayout.Builder
                    .obtain(colored, 0, colored.length, textPaint, safeW)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setLineSpacing(fontSize * 0.08f, 1.0f)
                    .setMaxLines(2)
                    .setIncludePad(false)
                    .build()
                if (builtFill.height <= maxTitleH || fontSize <= minSize) break
                fontSize -= 2f
            }
            builtFill.also { titleLayoutCache[cacheKey] = it }
        }

        // Solid dark single-color bar behind title for ultra-crisp contrast (zero shadow/glow/blur/outline!)
        val lineCount = fillLayout.lineCount.coerceAtLeast(1)
        var maxLineW = 0f
        for (i in 0 until lineCount) maxLineW = max(maxLineW, fillLayout.getLineWidth(i))
        val pillW = (maxLineW + padH * 2f).coerceAtMost(w - safeX * 2f).coerceAtLeast(120f)
        val pillH = fillLayout.height + padV * 2f
        val pillLeft = (w - pillW) * 0.5f
        rect.set(pillLeft, topY, pillLeft + pillW, topY + pillH)
        val pillRadius = min(pillH * 0.28f, 22f)
        paint.shader = null
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(rect, pillRadius, pillRadius, paint)
        strokePaint.color = 0xFF334155.toInt()
        strokePaint.strokeWidth = 2f
        canvas.drawRoundRect(rect, pillRadius, pillRadius, strokePaint)

        val textOriginX = safeX + padH
        val textOriginY = topY + padV

        // Write progress spans first 0..0.62 of slide duration; completes cleanly and stays crisp
        val writeT = (progress / 0.62f).coerceIn(0f, 1f)
        val showPen = writeT in 0.005f..0.992f

        // Precompute grapheme clusters of the title so reveal snaps strictly on conjunct boundaries
        val totalOffsets = BengaliGraphemeHelper.graphemeEndOffsets(title)
        val targetClusterIdx = if (totalOffsets.isEmpty()) 0 else {
            (writeT * totalOffsets.size).toInt().coerceIn(0, totalOffsets.size)
        }
        val revealCharEnd = if (targetClusterIdx <= 0) 0 else totalOffsets[(targetClusterIdx - 1).coerceAtMost(totalOffsets.lastIndex)]

        var penX = textOriginX
        var penY = textOriginY + fillLayout.getLineBaseline(0).toFloat()

        fillLayout.paint.clearShadowLayer()
        for (i in 0 until lineCount) {
            val lStart = fillLayout.getLineStart(i)
            val lEnd = fillLayout.getLineEnd(i)
            if (revealCharEnd <= lStart && showPen) continue

            val lTop = fillLayout.getLineTop(i).toFloat() - 8f
            val lBottom = fillLayout.getLineBottom(i).toFloat() + 10f
            val lLeft = fillLayout.getLineLeft(i)
            val lRight = fillLayout.getLineRight(i)

            val clipRight: Float
            if (!showPen || revealCharEnd >= lEnd) {
                clipRight = lRight + 10f
            } else {
                val lineText = title.substring(lStart, lEnd.coerceAtMost(title.length))
                val lineOffsets = BengaliGraphemeHelper.graphemeEndOffsets(lineText)
                val localCharEnd = (revealCharEnd - lStart).coerceIn(0, lineText.length)
                val snappedCount = lineOffsets.count { it <= localCharEnd }
                val clusterFrac = if (lineOffsets.isNotEmpty()) {
                    snappedCount.toFloat() / lineOffsets.size.toFloat()
                } else 1f
                val measuredX = runCatching {
                    fillLayout.getPrimaryHorizontal(revealCharEnd.coerceIn(lStart, lEnd))
                }.getOrDefault(lLeft + (lRight - lLeft) * clusterFrac)
                val fracX = lLeft + (lRight - lLeft) * clusterFrac
                clipRight = max(lLeft, min(lRight, if (measuredX in lLeft..lRight && snappedCount > 0) measuredX else fracX))
                penX = textOriginX + clipRight
                penY = textOriginY + fillLayout.getLineBaseline(i).toFloat() - 2f
            }

            canvas.save()
            canvas.translate(textOriginX, textOriginY)
            canvas.clipRect(lLeft - 8f, lTop, clipRight + 4f, lBottom)
            fillLayout.draw(canvas)
            canvas.restore()
        }

        // Animated stylus pen tip gliding across the active writing edge
        if (showPen) {
            val penScale = (min(w, h) / 760f).coerceIn(0.48f, 0.92f)
            val wobbleY = sin(writeT * 42f) * (2.5f * penScale)
            PremiumIcons3D.drawStylusPen(canvas, penX, penY + wobbleY, penScale)
        }
    }

    private fun fillLayoutPaint(boldTf: Typeface, fontSize: Float) {
        textPaint.typeface = boldTf
        textPaint.textSize = fontSize
        textPaint.style = Paint.Style.FILL
        textPaint.isFakeBoldText = true
        textPaint.color = Color.WHITE
        textPaint.clearShadowLayer()
    }

    private fun buildMultiColorSpannable(text: String): SpannableString {
        val span = SpannableString(text)
        val iterator = BreakIterator.getCharacterInstance(BENGALI_LOCALE)
        iterator.setText(text)
        var start = iterator.first()
        var end = iterator.next()
        var colorIdx = 0
        while (end != BreakIterator.DONE) {
            val cluster = text.substring(start, end)
            if (cluster.isNotBlank()) {
                span.setSpan(
                    ForegroundColorSpan(TITLE_COLORS[colorIdx % TITLE_COLORS.size]),
                    start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                colorIdx++
            }
            start = end
            end = iterator.next()
        }
        return span
    }

    // =========================================================================
    // 2. 12 DISTINCT PREMIUM SUBTITLE CARDS (with strict icon box hide-if-none)
    // =========================================================================

    /**
     * Draws a full-width premium subtitle card in the bottom safe zone using one of 12 distinct
     * designs (guaranteed no consecutive repeats). Returns the card's top Y coordinate so other
     * overlays (brand highlights, search bar) never overlap it!
     */
    fun drawPremiumSubtitleCard(
        canvas: Canvas,
        w: Float,
        h: Float,
        portrait: Boolean,
        subtitle: String,
        slideIndex: Int,
        progress: Float,
        t: Float,
        tf: Typeface?,
        explicitIconHint: String = ""
    ): Float {
        if (subtitle.isBlank()) return h * 0.94f
        val design = BengaliGraphemeHelper.resolveCardDesign(slideIndex)
        val safeX = w * 0.048f
        val cardMaxW = (w - safeX * 2f).coerceAtLeast(140f)
        val cardBottom = h * 0.955f
        val maxCardH = if (portrait) h * 0.175f else h * 0.21f
        val padH = (min(w, h) * 0.026f).coerceIn(14f, 26f)
        val padV = (min(w, h) * 0.018f).coerceIn(10f, 18f)

        // STRICT icon match: only show icon box if a real meaning match is found!
        val matchedIcon = (if (explicitIconHint.isNotBlank()) SmartIconMatcher.matchStrict(explicitIconHint) else null)
            ?: SmartIconMatcher.matchStrict(subtitle)
        val showIconBox = matchedIcon != null

        val iconBoxSize = if (showIconBox) (min(w, h) * 0.095f).coerceIn(44f, 82f) else 0f
        val iconGap = if (showIconBox) (min(w, h) * 0.020f).coerceIn(10f, 18f) else 0f
        val textAvailW = (cardMaxW - padH * 2f - (if (showIconBox) iconBoxSize + iconGap else 0f))
            .toInt().coerceAtLeast(90)

        val baseSize = if (portrait) w * 0.040f else h * 0.046f
        val cardTf = if (design.useSerifFont) tf ?: Typeface.SERIF else tf ?: Typeface.SANS_SERIF
        val align = if (design.alignCenter && !showIconBox) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL

        val cacheKey = "${design.id}|${cardTf.hashCode()}|$textAvailW|${maxCardH.toInt()}|${baseSize.toInt()}|${align.ordinal}|$subtitle"
        val cached = subtitleLayoutCache[cacheKey] ?: run {
            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = cardTf
                isFakeBoldText = true
                color = design.textColorHex
            }
            var fontSize = baseSize
            val minFont = (baseSize * 0.48f).coerceAtLeast(13f)
            val maxTextH = (maxCardH - padV * 2f).coerceAtLeast(28f)
            var built: StaticLayout
            while (true) {
                tp.textSize = fontSize
                built = StaticLayout.Builder
                    .obtain(subtitle, 0, subtitle.length, tp, textAvailW)
                    .setAlignment(align)
                    .setLineSpacing(fontSize * 0.14f, 1.0f)
                    .setIncludePad(false)
                    .build()
                if (built.height <= maxTextH || fontSize <= minFont) break
                fontSize -= 1.5f
            }
            var maxLW = 0f
            for (i in 0 until built.lineCount) {
                maxLW = max(maxLW, built.getLineWidth(i))
            }
            CachedLayout(built, maxLW, fontSize).also { subtitleLayoutCache[cacheKey] = it }
        }

        val layout = cached.layout
        val contentH = max(layout.height.toFloat(), iconBoxSize)
        val cardH = (contentH + padV * 2f).coerceIn(52f, maxCardH)
        val cardTop = cardBottom - cardH
        val cardRect = RectF(safeX, cardTop, safeX + cardMaxW, cardBottom)

        // Distinct entrance animation per card design (deterministic from progress!)
        val enterP = (progress / 0.24f).coerceIn(0f, 1f)
        val eCubic = easeOutCubic(enterP)
        val eBack = easeOutBack(enterP)
        var tx = 0f
        var ty = 0f
        var sx = 1f
        var sy = 1f
        var rot = 0f
        var cardAlpha = 255
        when (design.enterKind) {
            CardEnterKind.SLIDE_LEFT -> { tx = -(1f - eBack) * (w * 0.28f); cardAlpha = (eCubic * 255).toInt() }
            CardEnterKind.SLIDE_RIGHT -> { tx = (1f - eBack) * (w * 0.28f); cardAlpha = (eCubic * 255).toInt() }
            CardEnterKind.DROP_BOUNCE -> { ty = -(1f - eBack) * 48f; cardAlpha = (eCubic * 255).toInt() }
            CardEnterKind.SCALE_POP -> { val sc = 0.78f + 0.22f * eBack; sx = sc; sy = sc; cardAlpha = (eCubic * 255).toInt() }
            CardEnterKind.RISE_SPRING -> { ty = (1f - eBack) * 58f; cardAlpha = (eCubic * 255).toInt() }
            CardEnterKind.FLIP_TILT -> { rot = (1f - eCubic) * 5f; sy = 0.65f + 0.35f * eBack; cardAlpha = (eCubic * 255).toInt() }
            CardEnterKind.CURTAIN_WIPE -> { sx = 0.25f + 0.75f * eCubic; cardAlpha = (eCubic * 255).toInt() }
            CardEnterKind.SHIMMER_SWEEP -> { ty = (1f - eCubic) * 28f; cardAlpha = (eCubic * 255).toInt() }
            CardEnterKind.STAMP_SETTLE -> { val sc = 1.18f - 0.18f * eCubic; sx = sc; sy = sc; cardAlpha = (eCubic * 255).toInt() }
            CardEnterKind.ELASTIC_ZOOM -> { val sc = 0.84f + 0.16f * eBack; sx = sc; sy = sc; rot = -(1f - eCubic) * 2.5f }
            CardEnterKind.FADE_GLIDE -> { ty = (1f - eCubic) * 32f; cardAlpha = (eCubic * 255).toInt() }
            CardEnterKind.SLIDE_UP_BOUNCE -> { ty = (1f - eBack) * 64f; sx = 0.94f + 0.06f * eCubic }
        }
        val a = cardAlpha.coerceIn(0, 255)
        if (a <= 4) return cardTop

        canvas.save()
        canvas.translate(tx, ty)
        canvas.rotate(rot, cardRect.centerX(), cardRect.centerY())
        canvas.scale(sx, sy, cardRect.centerX(), cardRect.centerY())

        drawStyledCardSurface(canvas, cardRect, design, a, t)

        // Draw optional separate small icon box ONLY when a confident meaning match exists!
        val textLeft: Float
        if (showIconBox && matchedIcon != null) {
            val iconCx: Float
            val iconCy = cardRect.centerY()
            if (design.iconOnRight) {
                iconCx = cardRect.right - padH - iconBoxSize * 0.5f
                textLeft = cardRect.left + padH
            } else {
                iconCx = cardRect.left + padH + iconBoxSize * 0.5f
                textLeft = cardRect.left + padH + iconBoxSize + iconGap
            }
            // Separate framed mini icon box
            val boxHalf = iconBoxSize * 0.5f
            tmpRect.set(iconCx - boxHalf, iconCy - boxHalf, iconCx + boxHalf, iconCy + boxHalf)
            val iconCorner = iconBoxSize * 0.24f
            paint.shader = null
            paint.color = if (design.isLightBg) withAlpha(design.borderHex, (a * 0.14f).toInt()) else Color.argb((a * 0.55f).toInt(), 2, 6, 23)
            canvas.drawRoundRect(tmpRect, iconCorner, iconCorner, paint)
            strokePaint.color = withAlpha(design.accentHex, (a * 0.90f).toInt())
            strokePaint.strokeWidth = 2.4f
            canvas.drawRoundRect(tmpRect, iconCorner, iconCorner, strokePaint)

            PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                canvas = canvas,
                icon = matchedIcon,
                cx = iconCx,
                cy = iconCy,
                boxSize = iconBoxSize * 0.86f,
                t = t,
                beat = 0.25f + 0.15f * sin(t * 4f),
                showBadgePill = false,
                phaseOffset = slideIndex * 0.5f,
                badgeTypeface = tf ?: Typeface.DEFAULT_BOLD
            )
        } else {
            textLeft = cardRect.left + padH
        }

        // Clipped inside card bounds so Bengali text NEVER escapes box edges
        val cornerR = min(cardRect.height() * design.cornerFactor, 32f)
        clipPath.reset()
        clipPath.addRoundRect(cardRect, cornerR, cornerR, Path.Direction.CW)
        canvas.save()
        canvas.clipPath(clipPath)

        val textTop = cardRect.top + (cardRect.height() - layout.height) * 0.5f
        val typing = BengaliGraphemeHelper.computeTypingFrame(
            fullText = subtitle,
            slideProgress = progress,
            t = t,
            startFrac = 0.08f,
            endFrac = 0.72f
        )
        drawSharedTypingLayout(
            canvas = canvas,
            fullText = subtitle,
            fullLayout = layout,
            originX = textLeft,
            originY = textTop,
            typing = typing,
            textColor = withAlpha(design.textColorHex, a),
            cursorColor = withAlpha(design.textColorHex, a)
        )
        canvas.restore()

        canvas.restore()
        return cardTop
    }

    /**
     * Shared multi-line typing renderer using the EXACT same `BengaliGraphemeHelper.computeTypingFrame`
     * engine as the search bar!
     * - Full `StaticLayout` height and line wraps are already pre-calculated BEFORE typing starts,
     *   so lines NEVER jump and boxes NEVER resize or overflow.
     * - Completed lines draw directly from `fullLayout` (preserving any word highlights/spans).
     * - The active typing line draws the intact grapheme-cluster substring via `drawText` so
     *   Bengali conjuncts (যুক্তাক্ষর) and কার-চিহ্ন NEVER break mid-glyph, with a crisp blinking cursor.
     * - Zero shadow, glow, blur, or fuzzy outline.
     */
    fun drawSharedTypingLayout(
        canvas: Canvas,
        fullText: String,
        fullLayout: StaticLayout,
        originX: Float,
        originY: Float,
        typing: BengaliGraphemeHelper.TypingFrame,
        textColor: Int,
        cursorColor: Int
    ) {
        val tp = fullLayout.paint
        tp.clearShadowLayer()
        tp.style = Paint.Style.FILL
        tp.color = textColor

        val typedLen = typing.typedText.length.coerceIn(0, fullText.length)
        val lineCount = fullLayout.lineCount.coerceAtLeast(1)
        val fontSize = tp.textSize.coerceAtLeast(12f)
        val ascPad = fontSize * 0.25f
        val descPad = fontSize * 0.30f

        if (typing.isComplete || typedLen >= fullText.length) {
            canvas.save()
            canvas.translate(originX, originY)
            fullLayout.draw(canvas)
            canvas.restore()
            return
        }

        // Before the first character appears, show crisp blinking cursor at line 0 start
        if (typedLen == 0) {
            if (typing.showCursor) {
                val startX = originX + fullLayout.getLineLeft(0)
                val lTop = originY + fullLayout.getLineTop(0)
                val lBot = originY + fullLayout.getLineBaseline(0) + fontSize * 0.16f
                drawCrispCursor(canvas, startX, lTop, lBot, cursorColor, fontSize)
            }
            return
        }

        var cursorX = originX + fullLayout.getLineLeft(0)
        var cursorTop = originY + fullLayout.getLineTop(0)
        var cursorBot = originY + fullLayout.getLineBaseline(0) + fontSize * 0.16f
        var cursorPlaced = false

        val savedAlign = tp.textAlign
        tp.textAlign = Paint.Align.LEFT

        for (i in 0 until lineCount) {
            val lStart = fullLayout.getLineStart(i)
            val lEnd = fullLayout.getLineEnd(i)
            if (typedLen <= lStart) break

            val lLeft = fullLayout.getLineLeft(i)
            val lRight = fullLayout.getLineRight(i)
            val lTop = fullLayout.getLineTop(i).toFloat()
            val lBottom = fullLayout.getLineBottom(i).toFloat()
            val lBaseline = fullLayout.getLineBaseline(i).toFloat()

            if (typedLen >= lEnd) {
                // Finished line: render directly from pre-shaped fullLayout (keeps word highlight spans!)
                canvas.save()
                canvas.translate(originX, originY)
                canvas.clipRect(lLeft - 6f, lTop - ascPad, lRight + 10f, lBottom + descPad)
                fullLayout.draw(canvas)
                canvas.restore()
                cursorX = originX + lRight + 2f
                cursorTop = originY + lTop + fontSize * 0.05f
                cursorBot = originY + lBaseline + fontSize * 0.16f
            } else {
                // Active typing line: render intact grapheme-cluster substring with zero mid-glyph chop
                val activeSlice = fullText.substring(lStart, typedLen.coerceAtMost(fullText.length))
                canvas.drawText(activeSlice, originX + lLeft, originY + lBaseline, tp)
                val sliceW = tp.measureText(activeSlice)
                cursorX = originX + lLeft + sliceW + 2f
                cursorTop = originY + lTop + fontSize * 0.05f
                cursorBot = originY + lBaseline + fontSize * 0.16f
                cursorPlaced = true
                break
            }
        }

        tp.textAlign = savedAlign

        if (typing.showCursor && (cursorPlaced || typedLen > 0)) {
            drawCrispCursor(canvas, cursorX, cursorTop, cursorBot, cursorColor, fontSize)
        }
    }

    private fun drawCrispCursor(
        canvas: Canvas,
        x: Float,
        topY: Float,
        bottomY: Float,
        color: Int,
        fontSize: Float
    ) {
        val cw = (fontSize * 0.11f).coerceIn(2.2f, 4.5f)
        paint.shader = null
        paint.color = color
        tmpRect.set(x, topY, x + cw, bottomY)
        canvas.drawRoundRect(tmpRect, cw * 0.5f, cw * 0.5f, paint)
    }

    /**
     * Draws one of 12 visibly distinct card surfaces (used by both full-width subtitle cards
     * AND split-stage speech cards in SlideCanvasRenderer!).
     * Solid opaque dark or light single-color fill for crisp shadow-free readability.
     */
    fun drawStyledCardSurface(
        canvas: Canvas,
        cardRect: RectF,
        design: SubtitleCardDesign,
        alpha: Int,
        t: Float = 0f
    ) {
        val a = alpha.coerceIn(0, 255)
        val cr = min(cardRect.height() * design.cornerFactor, 32f)

        // Solid single-color opaque dark/light background (NO shadow, blur, gradient sheen, or haze!)
        paint.shader = null
        paint.color = withAlpha(design.bgStartHex, a)
        canvas.drawRoundRect(cardRect, cr, cr, paint)

        // Distinct border & accent geometry per design
        when (design.borderKind) {
            CardBorderKind.LEFT_BAR_GLOW -> {
                strokePaint.color = withAlpha(design.borderHex, (a * 0.85f).toInt())
                strokePaint.strokeWidth = 3f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
                paint.color = withAlpha(design.accentHex, a)
                rect.set(cardRect.left, cardRect.top + cr * 0.28f, cardRect.left + 9f, cardRect.bottom - cr * 0.28f)
                canvas.drawRoundRect(rect, 4.5f, 4.5f, paint)
            }
            CardBorderKind.DOUBLE_FRAME -> {
                strokePaint.color = withAlpha(design.borderHex, a)
                strokePaint.strokeWidth = 3.5f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
                rect.set(cardRect.left + 6f, cardRect.top + 6f, cardRect.right - 6f, cardRect.bottom - 6f)
                strokePaint.color = withAlpha(design.accentHex, (a * 0.6f).toInt())
                strokePaint.strokeWidth = 1.6f
                canvas.drawRoundRect(rect, (cr - 5f).coerceAtLeast(4f), (cr - 5f).coerceAtLeast(4f), strokePaint)
            }
            CardBorderKind.TOP_RIBBON -> {
                strokePaint.color = withAlpha(design.borderHex, a)
                strokePaint.strokeWidth = 2.8f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
                paint.color = withAlpha(design.accentHex, a)
                rect.set(cardRect.left + 14f, cardRect.top, cardRect.right - 14f, cardRect.top + 6f)
                canvas.drawRoundRect(rect, 3f, 3f, paint)
            }
            CardBorderKind.SOLID_ACCENT_STRIP -> {
                strokePaint.color = withAlpha(design.borderHex, (a * 0.9f).toInt())
                strokePaint.strokeWidth = 3.2f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
                paint.color = withAlpha(design.accentHex, a)
                rect.set(cardRect.left + 2f, cardRect.top + 2f, cardRect.left + 12f, cardRect.bottom - 2f)
                canvas.drawRoundRect(rect, 4f, 4f, paint)
            }
            CardBorderKind.GLASS_HIGHLIGHT -> {
                strokePaint.color = withAlpha(design.borderHex, (a * 0.85f).toInt())
                strokePaint.strokeWidth = 3f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
                strokePaint.color = Color.argb((a * 0.75f).toInt(), 255, 255, 255)
                strokePaint.strokeWidth = 1.6f
                rect.set(cardRect.left + 4f, cardRect.top + 4f, cardRect.right - 4f, cardRect.bottom - 4f)
                canvas.drawRoundRect(rect, (cr - 3f).coerceAtLeast(4f), (cr - 3f).coerceAtLeast(4f), strokePaint)
            }
            CardBorderKind.NEON_GLOW -> {
                val pulse = 0.65f + 0.35f * sin(t * 5.2f)
                strokePaint.color = withAlpha(design.borderHex, (a * 0.40f * pulse).toInt())
                strokePaint.strokeWidth = 9f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
                strokePaint.color = withAlpha(design.accentHex, a)
                strokePaint.strokeWidth = 3f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
            }
            CardBorderKind.EDITORIAL_DASHED -> {
                strokePaint.color = withAlpha(design.borderHex, a)
                strokePaint.strokeWidth = 2.6f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
                rect.set(cardRect.left + 6f, cardRect.top + 6f, cardRect.right - 6f, cardRect.bottom - 6f)
                dashPaint.color = withAlpha(design.accentHex, (a * 0.72f).toInt())
                dashPaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, (cr - 4f).coerceAtLeast(2f), (cr - 4f).coerceAtLeast(2f), dashPaint)
            }
            CardBorderKind.CORNER_BRACKETS -> {
                strokePaint.color = withAlpha(design.borderHex, (a * 0.55f).toInt())
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
                drawCornerBrackets(canvas, cardRect, 18f, withAlpha(design.accentHex, a), 4f)
            }
            CardBorderKind.BOTTOM_BAR_GLOW -> {
                strokePaint.color = withAlpha(design.borderHex, (a * 0.8f).toInt())
                strokePaint.strokeWidth = 2.5f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
                paint.color = withAlpha(design.accentHex, a)
                rect.set(cardRect.left + cr * 0.4f, cardRect.bottom - 7f, cardRect.right - cr * 0.4f, cardRect.bottom)
                canvas.drawRoundRect(rect, 3.5f, 3.5f, paint)
            }
            CardBorderKind.BRACKET_CYBER -> {
                strokePaint.color = withAlpha(design.borderHex, (a * 0.75f).toInt())
                strokePaint.strokeWidth = 2.2f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
                drawCornerBrackets(canvas, cardRect, 22f, withAlpha(design.accentHex, a), 4.5f)
            }
            CardBorderKind.PILL_BORDER -> {
                strokePaint.color = withAlpha(design.borderHex, a)
                strokePaint.strokeWidth = 4f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
            }
            CardBorderKind.DIAGONAL_STRIP -> {
                strokePaint.color = withAlpha(design.borderHex, a)
                strokePaint.strokeWidth = 3f
                canvas.drawRoundRect(cardRect, cr, cr, strokePaint)
                paint.color = withAlpha(design.accentHex, (a * 0.9f).toInt())
                rect.set(cardRect.left + 12f, cardRect.top, cardRect.left + 68f, cardRect.top + 6f)
                canvas.drawRoundRect(rect, 3f, 3f, paint)
                rect.set(cardRect.right - 68f, cardRect.bottom - 6f, cardRect.right - 12f, cardRect.bottom)
                canvas.drawRoundRect(rect, 3f, 3f, paint)
            }
        }
    }

    private fun drawCornerBrackets(canvas: Canvas, r: RectF, len: Float, color: Int, sw: Float) {
        strokePaint.color = color
        strokePaint.strokeWidth = sw
        strokePaint.strokeCap = Paint.Cap.ROUND
        // Top-left
        canvas.drawLine(r.left, r.top + len, r.left, r.top, strokePaint)
        canvas.drawLine(r.left, r.top, r.left + len, r.top, strokePaint)
        // Top-right
        canvas.drawLine(r.right - len, r.top, r.right, r.top, strokePaint)
        canvas.drawLine(r.right, r.top, r.right, r.top + len, strokePaint)
        // Bottom-left
        canvas.drawLine(r.left, r.bottom - len, r.left, r.bottom, strokePaint)
        canvas.drawLine(r.left, r.bottom, r.left + len, r.bottom, strokePaint)
        // Bottom-right
        canvas.drawLine(r.right - len, r.bottom, r.right, r.bottom, strokePaint)
        canvas.drawLine(r.right, r.bottom, r.right, r.bottom - len, strokePaint)
    }

    // =========================================================================
    // 3. BRAND HIGHLIGHT (zoom + glow, all brands, sequential if crowded)
    // 4. SEARCH & TYPING BAR (app/site styled, verbatim grapheme typing)
    // =========================================================================

    /**
     * Automatically detects ALL brands/apps/websites AND any search/typing command in `scriptText`
     * and draws crisp, non-overlapping animated overlays strictly inside `safeBand`.
     * - Reuses existing vector logos (`ExactLogoResolver`).
     * - Falls back to a clean name badge when a brand has NO vector logo (never wrong logo!).
     * - Search typing uses BreakIterator so Bengali conjuncts never break mid-character.
     */
    fun drawBrandAndSearchOverlays(
        canvas: Canvas,
        scriptText: String,
        explicitSearchQuery: String,
        safeBand: RectF,
        progress: Float,
        t: Float,
        tf: Typeface?,
        isPortrait: Boolean
    ) {
        if (safeBand.width() < 120f || safeBand.height() < 42f || scriptText.isBlank()) return
        val searchIntent = BengaliGraphemeHelper.extractSearchIntent(scriptText, explicitSearchQuery)
        val allBrands = BengaliGraphemeHelper.detectAllBrands(scriptText, maxCount = 6)

        if (searchIntent != null) {
            // If there are additional brands beyond the search bar's own platform, show them above the bar
            val extraBrands = allBrands.filterNot { it.key == searchIntent.platformKey }
            val barH = (min(safeBand.height() * 0.56f, if (isPortrait) 88f else 74f)).coerceIn(48f, 92f)
            val barW = (safeBand.width() * (if (isPortrait) 0.96f else 0.88f)).coerceIn(180f, 760f)
            val barBottom = safeBand.bottom
            val barRect = RectF(
                safeBand.centerX() - barW * 0.5f,
                (barBottom - barH).coerceAtLeast(safeBand.top),
                safeBand.centerX() + barW * 0.5f,
                barBottom
            )
            drawSearchTypingBar(canvas, barRect, searchIntent, progress, t, tf)

            if (extraBrands.isNotEmpty() && barRect.top - safeBand.top >= 58f) {
                val brandArea = RectF(safeBand.left, safeBand.top, safeBand.right, barRect.top - 10f)
                drawMultiBrandHighlight(canvas, brandArea, extraBrands, progress, t, tf, isPortrait)
            }
        } else if (allBrands.isNotEmpty()) {
            drawMultiBrandHighlight(canvas, safeBand, allBrands, progress, t, tf, isPortrait)
        }
    }

    private fun drawMultiBrandHighlight(
        canvas: Canvas,
        area: RectF,
        brands: List<DetectedBrandMatch>,
        progress: Float,
        t: Float,
        tf: Typeface?,
        isPortrait: Boolean
    ) {
        if (brands.isEmpty()) return
        val count = brands.size
        // Active sequential highlight index synced strictly to slide progress (works on Pause & Seek!)
        val activeIdx = (progress * count).toInt().coerceIn(0, count - 1)
        val localFrac = ((progress * count) - activeIdx).coerceIn(0f, 1f)

        val tileSize = (min(area.height() * 0.72f, if (isPortrait) 96f else 88f)).coerceIn(44f, 108f)
        val gap = (tileSize * 0.28f).coerceIn(10f, 24f)
        val totalSideBySideW = count * tileSize + (count - 1) * gap
        val fitsAllSideBySide = totalSideBySideW <= area.width() * 0.96f && count <= 4

        if (fitsAllSideBySide) {
            val startX = area.centerX() - totalSideBySideW * 0.5f + tileSize * 0.5f
            val cy = area.centerY() - (if (area.height() >= tileSize + 24f) 6f else 0f)
            brands.forEachIndexed { idx, brand ->
                val isCurrent = idx == activeIdx
                val enterP = easeOutBack(((progress - idx * 0.08f) / 0.26f).coerceIn(0f, 1f))
                val spotlightZoom = if (isCurrent) 1.18f + 0.08f * sin(t * 7f) else 0.92f
                val sc = (enterP * spotlightZoom).coerceAtLeast(0.01f)
                val cx = startX + idx * (tileSize + gap)

                canvas.save()
                canvas.translate(cx, cy)
                canvas.scale(sc, sc)
                drawSingleBrandMark(canvas, brand, 0f, 0f, tileSize, tf, t, isSpotlight = isCurrent, pulse = 0.65f + 0.35f * sin(t * 6f))
                canvas.restore()

                // Compact name pill beneath the active/each brand
                if (area.height() >= tileSize + 22f) {
                    val labelColor = if (isCurrent) 0xFFFDE047.toInt() else 0xFFE2E8F0.toInt()
                    val labelY = cy + tileSize * 0.62f
                    drawTinyPillLabel(canvas, cx, labelY, brand.displayName, labelColor, brand.brandColorHex, isCurrent, tf, (tileSize * 0.20f).coerceIn(11f, 16f))
                }
            }
        } else {
            // Tight space or 4+ brands: highlight sequentially as large centered hero + compact row dots!
            val current = brands[activeIdx]
            val heroSize = (min(area.height() * 0.68f, area.width() * 0.34f)).coerceIn(58f, 118f)
            val heroPop = easeOutBack((localFrac / 0.32f).coerceIn(0f, 1f))
            val sc = (0.85f + 0.30f * heroPop) * (1f + 0.05f * sin(t * 7f))
            val cy = area.centerY() - 10f

            canvas.save()
            canvas.translate(area.centerX(), cy)
            canvas.scale(sc, sc)
            drawSingleBrandMark(canvas, current, 0f, 0f, heroSize, tf, t, isSpotlight = true, pulse = 0.7f + 0.3f * sin(t * 6f))
            canvas.restore()

            drawTinyPillLabel(
                canvas, area.centerX(), cy + heroSize * 0.66f,
                current.displayName, 0xFFFDE047.toInt(), current.brandColorHex,
                isActive = true, tf = tf, textSize = (heroSize * 0.20f).coerceIn(12f, 17f)
            )

            // Small indicator strip of ALL brands (never drops any brand!)
            val dotR = 7f
            val dotGap = 20f
            val stripW = (count - 1) * dotGap
            val dotY = min(area.bottom - 10f, cy + heroSize * 0.66f + 24f)
            brands.forEachIndexed { idx, b ->
                val dx = area.centerX() - stripW * 0.5f + idx * dotGap
                paint.shader = null
                paint.color = if (idx == activeIdx) b.brandColorHex else 0x88FFFFFF.toInt()
                canvas.drawCircle(dx, dotY, if (idx == activeIdx) dotR * 1.3f else dotR * 0.75f, paint)
                if (idx == activeIdx) {
                    strokePaint.color = Color.WHITE
                    strokePaint.strokeWidth = 2f
                    canvas.drawCircle(dx, dotY, dotR * 1.3f, strokePaint)
                }
            }
        }
    }

    private fun drawSingleBrandMark(
        canvas: Canvas,
        brand: DetectedBrandMatch,
        cx: Float,
        cy: Float,
        size: Float,
        tf: Typeface?,
        t: Float,
        isSpotlight: Boolean,
        pulse: Float
    ) {
        if (brand.hasLogo && brand.kind != null) {
            // Subtle crisp ring highlight around spotlighted logo (no fuzzy text glow)
            if (isSpotlight) {
                val glowR = size * 0.80f
                val glowAlpha = (130 * pulse).toInt().coerceIn(70, 165)
                paint.shader = RadialGradient(
                    cx, cy, glowR,
                    intArrayOf(withAlpha(brand.brandColorHex, glowAlpha), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, glowR, paint)
                paint.shader = null
            }
            // 100% REUSE existing official-style vector logos in the app!
            val resolved = ResolvedIcon(brand.kind, brand.key, brand.displayName, isExplicitBrand = true)
            ExactLogoResolver.drawResolvedIcon(
                canvas = canvas,
                icon = resolved,
                cx = cx,
                cy = cy,
                size = size,
                tf = tf ?: Typeface.DEFAULT_BOLD,
                drawTileBg = true,
                t = t
            )
            if (isSpotlight) {
                strokePaint.color = 0xFFFDE047.toInt()
                strokePaint.strokeWidth = (size * 0.055f).coerceAtLeast(2.5f)
                val half = size * 0.52f
                rect.set(cx - half, cy - half, cx + half, cy + half)
                canvas.drawRoundRect(rect, size * 0.26f, size * 0.26f, strokePaint)
            }
        } else {
            // NO vector logo in app -> clean high-contrast SOLID NAME BADGE (zero shadow/glow/outline on text!)
            textPaint.clearShadowLayer()
            textPaint.typeface = Typeface.create(tf ?: Typeface.SANS_SERIF, Typeface.BOLD)
            textPaint.isFakeBoldText = true
            textPaint.textSize = (size * 0.28f).coerceIn(13f, 22f)
            textPaint.textAlign = Paint.Align.CENTER
            val label = brand.displayName
            val badgeW = max(size * 1.05f, textPaint.measureText(label) + 28f)
            val badgeH = size * 0.62f
            rect.set(cx - badgeW * 0.5f, cy - badgeH * 0.5f, cx + badgeW * 0.5f, cy + badgeH * 0.5f)
            paint.shader = null
            paint.color = withAlpha(brand.brandColorHex, 255)
            canvas.drawRoundRect(rect, badgeH * 0.5f, badgeH * 0.5f, paint)
            strokePaint.color = if (isSpotlight) 0xFFFDE047.toInt() else Color.WHITE
            strokePaint.strokeWidth = if (isSpotlight) 3.8f else 2.2f
            canvas.drawRoundRect(rect, badgeH * 0.5f, badgeH * 0.5f, strokePaint)
            textPaint.color = Color.WHITE
            canvas.drawText(label, cx, cy + textPaint.textSize * 0.34f, textPaint)
        }
    }

    private fun drawTinyPillLabel(
        canvas: Canvas, cx: Float, cy: Float, label: String,
        textColor: Int, borderColor: Int, isActive: Boolean, tf: Typeface?, textSize: Float
    ) {
        textPaint.clearShadowLayer()
        textPaint.typeface = Typeface.create(tf ?: Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.isFakeBoldText = true
        textPaint.textSize = textSize
        textPaint.textAlign = Paint.Align.CENTER
        val pw = textPaint.measureText(label) + 18f
        val ph = textSize * 1.55f
        rect.set(cx - pw * 0.5f, cy - ph * 0.5f, cx + pw * 0.5f, cy + ph * 0.5f)
        paint.shader = null
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(rect, ph * 0.5f, ph * 0.5f, paint)
        strokePaint.color = if (isActive) borderColor else 0xFF475569.toInt()
        strokePaint.strokeWidth = if (isActive) 2.2f else 1.4f
        canvas.drawRoundRect(rect, ph * 0.5f, ph * 0.5f, strokePaint)
        textPaint.color = textColor
        canvas.drawText(label, cx, cy + textSize * 0.34f, textPaint)
    }

    private fun drawSearchTypingBar(
        canvas: Canvas,
        barRect: RectF,
        intent: SearchTypingIntent,
        progress: Float,
        t: Float,
        tf: Typeface?
    ) {
        val enterP = easeOutBack((progress / 0.22f).coerceIn(0f, 1f))
        val h = barRect.height()
        val radius = if (intent.platformKey in setOf("google", "youtube", "chatgpt", "gemini", "web_search")) h * 0.5f else h * 0.28f

        val isLightBar = intent.platformKey in setOf("google", "facebook", "playstore", "daraz", "instagram", "web_search", "comment_box")
        val barBg = when (intent.platformKey) {
            "youtube", "tiktok" -> 0xFF18181B.toInt()
            "chatgpt", "gemini" -> 0xFF0F172A.toInt()
            else -> 0xFFFFFFFF.toInt()
        }
        val queryColor = if (isLightBar) 0xFF0F172A.toInt() else 0xFFF8FAFC.toInt()
        val accentHex = intent.brandColorHex

        canvas.save()
        canvas.translate(0f, (1f - enterP) * 26f)
        canvas.scale(0.90f + 0.10f * enterP, 0.90f + 0.10f * enterP, barRect.centerX(), barRect.centerY())

        // Solid crisp bar body (zero outer haze/glow/shadow)
        paint.shader = null
        paint.color = barBg
        canvas.drawRoundRect(barRect, radius, radius, paint)

        // Google gets iconic 4-color accent rim; others get brand accent rim
        if (intent.platformKey == "google") {
            strokePaint.shader = LinearGradient(
                barRect.left, barRect.top, barRect.right, barRect.top,
                intArrayOf(0xFF4285F4.toInt(), 0xFFEA4335.toInt(), 0xFFFBBC05.toInt(), 0xFF34A853.toInt()),
                null, Shader.TileMode.CLAMP
            )
            strokePaint.strokeWidth = 3.8f
            canvas.drawRoundRect(barRect, radius, radius, strokePaint)
            strokePaint.shader = null
        } else {
            strokePaint.color = withAlpha(accentHex, 230)
            strokePaint.strokeWidth = 3.2f
            canvas.drawRoundRect(barRect, radius, radius, strokePaint)
        }

        // Left slot: platform logo with gentle zoom & glow OR clean name badge (never wrong logo!)
        val iconSize = (h * 0.72f).coerceIn(32f, 58f)
        val iconCx = barRect.left + iconSize * 0.5f + 14f
        val iconCy = barRect.centerY()
        val logoPulse = 1f + 0.06f * sin(t * 5.5f)
        val textLeft: Float
        if (intent.hasPlatformLogo && intent.platformKind != null) {
            canvas.save()
            canvas.translate(iconCx, iconCy)
            canvas.scale(logoPulse, logoPulse)
            val resolved = ResolvedIcon(intent.platformKind, intent.platformKey, intent.platformLabel, true)
            ExactLogoResolver.drawResolvedIcon(canvas, resolved, 0f, 0f, iconSize, tf ?: Typeface.DEFAULT_BOLD, drawTileBg = false, t = t)
            canvas.restore()
            textLeft = iconCx + iconSize * 0.5f + 12f
        } else if (intent.platformKey == "comment_box") {
            SocialBrandIcons.drawCommentBubbleIcon(canvas, iconCx, iconCy, iconSize * 0.40f, accentHex, Color.WHITE, t)
            textLeft = iconCx + iconSize * 0.5f + 12f
        } else if (intent.platformKey != "web_search") {
            // Unknown platform without vector logo -> compact name pill
            textPaint.typeface = Typeface.create(tf ?: Typeface.SANS_SERIF, Typeface.BOLD)
            textPaint.textSize = (h * 0.24f).coerceIn(11f, 16f)
            textPaint.textAlign = Paint.Align.CENTER
            val pw = (textPaint.measureText(intent.platformLabel) + 20f).coerceAtMost(barRect.width() * 0.30f)
            val ph = h * 0.56f
            rect.set(barRect.left + 10f, iconCy - ph * 0.5f, barRect.left + 10f + pw, iconCy + ph * 0.5f)
            paint.color = accentHex
            canvas.drawRoundRect(rect, ph * 0.5f, ph * 0.5f, paint)
            textPaint.color = Color.WHITE
            canvas.drawText(intent.platformLabel, rect.centerX(), iconCy + textPaint.textSize * 0.34f, textPaint)
            textLeft = rect.right + 12f
        } else {
            drawMagnifierIcon(canvas, iconCx, iconCy, iconSize * 0.30f, 0xFF64748B.toInt())
            textLeft = iconCx + iconSize * 0.5f + 10f
        }

        // Right slot: Search / Send button with press pulse when typing finishes!
        val typing = BengaliGraphemeHelper.computeTypingFrame(
            fullText = intent.query,
            slideProgress = progress,
            t = t,
            startFrac = 0.14f,
            endFrac = 0.70f
        )
        val finishedTyping = typing.isComplete
        val btnW = (h * 0.78f).coerceIn(36f, 62f)
        val btnH = h * 0.70f
        val btnRect = RectF(barRect.right - btnW - 10f, iconCy - btnH * 0.5f, barRect.right - 10f, iconCy + btnH * 0.5f)
        val btnScale = if (finishedTyping) 1f + 0.08f * abs(sin((progress - 0.70f) * 14f)) else 1f
        canvas.save()
        canvas.scale(btnScale, btnScale, btnRect.centerX(), btnRect.centerY())
        paint.color = if (finishedTyping) 0xFF10B981.toInt() else accentHex
        canvas.drawRoundRect(btnRect, btnH * 0.5f, btnH * 0.5f, paint)
        drawMagnifierIcon(canvas, btnRect.centerX(), btnRect.centerY(), btnH * 0.25f, Color.WHITE)
        canvas.restore()

        val textAvailW = (btnRect.left - textLeft - 10f).coerceAtLeast(60f)
        textPaint.clearShadowLayer()
        textPaint.typeface = Typeface.create(tf ?: Typeface.SANS_SERIF, Typeface.BOLD)
        textPaint.isFakeBoldText = true
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = queryColor

        var fontSize = (h * 0.36f).coerceIn(14f, 28f)
        val minSize = 12f
        while (fontSize > minSize && textPaint.measureText(intent.query + "|") > textAvailW) {
            fontSize -= 1f
        }
        textPaint.textSize = fontSize

        // Clip cleanly inside the search input field so long text never overflows
        canvas.save()
        canvas.clipRect(textLeft, barRect.top + 4f, btnRect.left - 6f, barRect.bottom - 4f)
        val baselineY = iconCy + fontSize * 0.34f
        canvas.drawText(typing.typedText, textLeft, baselineY, textPaint)
        if (typing.showCursor) {
            val cursorX = textLeft + textPaint.measureText(typing.typedText) + 2f
            drawCrispCursor(canvas, cursorX, baselineY - fontSize * 0.88f, baselineY + fontSize * 0.16f, queryColor, fontSize)
        }
        canvas.restore()

        canvas.restore()
    }

    private fun drawMagnifierIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        strokePaint.color = color
        strokePaint.strokeWidth = (r * 0.28f).coerceAtLeast(2.2f)
        strokePaint.strokeCap = Paint.Cap.ROUND
        canvas.drawCircle(cx - r * 0.16f, cy - r * 0.16f, r * 0.62f, strokePaint)
        canvas.drawLine(cx + r * 0.28f, cy + r * 0.28f, cx + r * 0.85f, cy + r * 0.85f, strokePaint)
    }
}
