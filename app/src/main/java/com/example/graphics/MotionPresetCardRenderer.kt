package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.CardBoxStyle
import com.example.data.CardMorphMode
import com.example.data.CardTextAnimMode
import com.example.data.ConnectorDiagramMode
import com.example.data.FactCheckEngine
import com.example.data.MotionSlide
import com.example.data.VisualPresetTheme
import com.example.data.toBengaliDigits
import kotlin.math.min
import kotlin.math.sin

/**
 * Integrated Renderer for the 4 New Premium Visual Theme Presets:
 * - (A) Modern SaaS Glassmorphism (frosted glass cards, neon purple-pink glow, dark indigo code card, glass lower-third pill, strikethrough)
 * - (B) Clean 2D Cartoon Explainer (cream/beige, ChatGPT-style dark-gray prompt box with blinking cursor & popping 2D icons, green ring badge)
 * - (C) Dark Tech Gold (black translucent glass cards, gold #01/27 pill badge, thin-stroke glowing gold icons)
 * - (D) Whiteboard Hand-Draw (sketch boxes, speech bubble, thought cloud, progressive stroke draw-in, drawing hand & eraser wipe)
 * Works identically in Live Studio Preview AND offline MP4 Video Export!
 */
object MotionPresetCardRenderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()

    fun drawPresetCardsInZone(
        canvas: Canvas,
        cardRect: RectF,
        slide: MotionSlide,
        preset: VisualPresetTheme,
        isPortrait: Boolean,
        hasCharacter: Boolean,
        tailPointLeft: Boolean,
        progress: Float,
        t: Float,
        beat: Float,
        tf: Typeface
    ) {
        if (preset == VisualPresetTheme.EDITORIAL_TERRACOTTA_DARK) {
            EditorialWidgetsRenderer.renderEditorialWidget(
                canvas = canvas,
                area = cardRect,
                slide = slide,
                progress = progress,
                t = t,
                beat = beat,
                tf = tf
            )
            return
        }

        val phrases = FactCheckEngine.splitPhrasesForVerdict(slide.text).ifEmpty { listOf(slide.text.ifBlank { "মোশন প্রিভিউ" }) }
        val count = phrases.size.coerceIn(1, 3)
        val shownPhrases = phrases.take(count)

        val (accent, secondary, isDarkCard, inkColor, subInk) = when (preset) {
            VisualPresetTheme.SAAS_GLASSMORPHISM -> ThemeColors(0xFF8B5CF6.toInt(), 0xFFEC4899.toInt(), false, 0xFF111827.toInt(), 0xFF6B7280.toInt())
            VisualPresetTheme.CARTOON_EXPLAINER_2D -> ThemeColors(0xFF10B981.toInt(), 0xFFF59E0B.toInt(), true, 0xFFF9FAFB.toInt(), 0xFF9CA3AF.toInt())
            VisualPresetTheme.DARK_TECH_GOLD -> ThemeColors(0xFFF5B82E.toInt(), 0xFF38BDF8.toInt(), true, 0xFFF8FAFC.toInt(), 0xFF9CA3AF.toInt())
            VisualPresetTheme.WHITEBOARD_HAND_DRAW -> ThemeColors(0xFF2563EB.toInt(), 0xFFEC4899.toInt(), false, 0xFF111827.toInt(), 0xFF6B7280.toInt())
            VisualPresetTheme.EDITORIAL_TERRACOTTA_DARK -> ThemeColors(0xFFE25B45.toInt(), 0xFFD95D39.toInt(), true, 0xFFF2ECE1.toInt(), 0xFFC5B8A8.toInt())
            VisualPresetTheme.LEGACY_AUTO -> ThemeColors(0xFF8B5CF6.toInt(), 0xFFEC4899.toInt(), false, 0xFF111827.toInt(), 0xFF6B7280.toInt())
        }

        // Extra top space when Horizontal Timeline rail sits above the cards
        val topPad = if (slide.connectorMode == ConnectorDiagramMode.HORIZONTAL_TIMELINE) 34f else 6f
        val availH = (cardRect.height() - topPad).coerceAtLeast(100f)
        val gap = if (isPortrait) 18f else 14f
        val showExtraCodeCard = (preset == VisualPresetTheme.SAAS_GLASSMORPHISM && slide.cardBoxStyle == CardBoxStyle.DARK_CODE_WINDOW) ||
            (preset == VisualPresetTheme.SAAS_GLASSMORPHISM && count == 1 && availH > 220f)
        val totalSlots = if (showExtraCodeCard) count + 1 else count
        val slotH = ((availH - gap * (totalSlots - 1)) / totalSlots).coerceAtLeast(58f)

        val drawnRects = mutableListOf<RectF>()
        var lastPenTip: Pair<Float, Float>? = null

        shownPhrases.forEachIndexed { idx, phrase ->
            val topY = cardRect.top + topPad + idx * (slotH + gap)
            val bRect = RectF(cardRect.left, topY, cardRect.right, (topY + slotH).coerceAtMost(cardRect.bottom))
            drawnRects.add(bRect)

            // Staggered Ease-Out Bounce reveal
            val enterT = ((progress - idx * 0.14f) / 0.30f).coerceIn(0f, 1f)
            val bounce = DynamicMotionWidgets.easeOutBack(enterT)
            val slideX = if (preset == VisualPresetTheme.WHITEBOARD_HAND_DRAW && idx == 1) {
                (1f - bounce) * bRect.width() * 0.45f
            } else {
                0f
            }
            val slideY = (1f - bounce) * 32f

            canvas.save()
            canvas.translate(slideX, slideY)
            CardConnectorAndMorphEngine.applyCardMorphTransform(canvas, bRect, slide.cardMorphMode, idx, count, progress)

            val corner = min(bRect.height() * 0.24f, 24f)
            val isActive = idx == (progress * count).toInt().coerceIn(0, count - 1)

            when (preset) {
                VisualPresetTheme.SAAS_GLASSMORPHISM -> {
                    // Soft ambient drop shadow
                    paint.color = if (isActive) 0x3A8B5CF6 else 0x1A111827
                    rect.set(bRect.left + 2f, bRect.top + 6f, bRect.right + 2f, bRect.bottom + 8f)
                    canvas.drawRoundRect(rect, corner, corner, paint)

                    // Frosted white translucent glass card
                    paint.color = if (isActive) 0xF2FFFFFF.toInt() else 0xD8FFFFFF.toInt()
                    canvas.drawRoundRect(bRect, corner, corner, paint)

                    // Thin 1px-2.8px purple-pink gradient border (glows on active card!)
                    strokePaint.shader = LinearGradient(
                        bRect.left, bRect.top, bRect.right, bRect.bottom,
                        intArrayOf(accent, secondary), null, Shader.TileMode.CLAMP
                    )
                    strokePaint.strokeWidth = if (isActive) (3.2f + sin(t * 5f) * 0.8f) else 1.8f
                    canvas.drawRoundRect(bRect, corner, corner, strokePaint)
                    strokePaint.shader = null
                }

                VisualPresetTheme.CARTOON_EXPLAINER_2D -> {
                    // ChatGPT-style dark-gray rounded prompt card
                    paint.color = 0x33000000
                    rect.set(bRect.left + 3f, bRect.top + 6f, bRect.right + 3f, bRect.bottom + 8f)
                    canvas.drawRoundRect(rect, corner, corner, paint)
                    paint.color = if (isActive) 0xFF1F2937.toInt() else 0xFF28303E.toInt()
                    canvas.drawRoundRect(bRect, corner, corner, paint)
                    strokePaint.color = if (isActive) accent else 0xFF4B5563.toInt()
                    strokePaint.strokeWidth = if (isActive) 3.0f else 1.6f
                    canvas.drawRoundRect(bRect, corner, corner, strokePaint)

                    // Popping 2D sparkle icons around active prompt card
                    if (isActive && enterT > 0.45f) {
                        val pop = DynamicMotionWidgets.easeOutBack(((enterT - 0.45f) / 0.4f).coerceIn(0f, 1f))
                        paint.color = secondary
                        paint.textSize = (20f * pop).coerceAtLeast(10f)
                        paint.textAlign = Paint.Align.CENTER
                        canvas.drawText("✦", bRect.right - 14f, bRect.top + 10f, paint)
                        paint.color = accent
                        canvas.drawText("●", bRect.left + 12f, bRect.bottom - 6f, paint)
                    }
                }

                VisualPresetTheme.DARK_TECH_GOLD -> {
                    // Black translucent glass card + crisp thin gold border
                    paint.color = 0xD80D1017.toInt()
                    canvas.drawRoundRect(bRect, corner, corner, paint)
                    strokePaint.color = if (isActive) accent else 0x66F5B82E
                    strokePaint.strokeWidth = if (isActive) 2.6f else 1.4f
                    canvas.drawRoundRect(bRect, corner, corner, strokePaint)
                }

                VisualPresetTheme.WHITEBOARD_HAND_DRAW -> {
                    val sketchPath = when {
                        slide.cardBoxStyle == CardBoxStyle.WHITEBOARD_SKETCH && idx == 0 && hasCharacter ->
                            VectorStrokeAndHandDrawEngine.buildSpeechBubblePath(bRect, corner, tailPointLeft)
                        idx == 1 -> VectorStrokeAndHandDrawEngine.buildThoughtCloudPath(bRect)
                        else -> VectorStrokeAndHandDrawEngine.buildSketchRoundRectPath(bRect, corner, 2.5f, slide.index + idx)
                    }
                    lastPenTip = VectorStrokeAndHandDrawEngine.drawProgressivePath(
                        canvas = canvas,
                        sourcePath = sketchPath,
                        progress = ((progress - idx * 0.12f) / 0.36f).coerceIn(0f, 1f),
                        strokeColor = 0xFF111827.toInt(),
                        strokeWidth = 3.4f,
                        fillColor = if (idx == 0) 0xFFFFFFFF.toInt() else 0xFFFDF2F8.toInt()
                    ) ?: lastPenTip

                    // Two-finger slide-in hand for second card while moving
                    if (idx == 1 && enterT in 0.08f..0.78f) {
                        VectorStrokeAndHandDrawEngine.drawSlideInHand(
                            canvas, bRect.right - 14f, bRect.centerY(), scale = 0.62f
                        )
                    }
                }
                VisualPresetTheme.EDITORIAL_TERRACOTTA_DARK,
                VisualPresetTheme.LEGACY_AUTO -> {}
            }

            // Left thin-stroke progressive-drawn vector icon box
            val iconSize = min(bRect.height() * 0.62f, 64f).coerceIn(36f, 64f)
            val icx = bRect.left + 16f + iconSize * 0.5f
            val icy = bRect.centerY()
            val iconPath = VectorStrokeAndHandDrawEngine.buildVectorIconPath(
                kind = slide.index + idx,
                cx = icx,
                cy = icy,
                r = iconSize * 0.42f
            )
            // Soft circular backing pill
            paint.color = when (preset) {
                VisualPresetTheme.SAAS_GLASSMORPHISM -> 0x1A8B5CF6
                VisualPresetTheme.CARTOON_EXPLAINER_2D -> 0x2210B981
                VisualPresetTheme.DARK_TECH_GOLD -> 0x22F5B82E
                else -> 0x142563EB
            }
            canvas.drawCircle(icx, icy, iconSize * 0.50f, paint)
            VectorStrokeAndHandDrawEngine.drawProgressivePath(
                canvas = canvas,
                sourcePath = iconPath,
                progress = ((progress - idx * 0.10f) / 0.42f).coerceIn(0f, 1f),
                strokeColor = if (preset == VisualPresetTheme.DARK_TECH_GOLD) accent else if (idx % 2 == 0) accent else secondary,
                strokeWidth = 3.0f
            )

            // Character name / section sub-label above card text
            val textLeft = icx + iconSize * 0.5f + 16f
            val textRight = bRect.right - 16f
            val roleTag = slide.cartoonNameTag.ifBlank { slide.speakerLabel }.take(20)
            val topSubLabel = when {
                preset == VisualPresetTheme.DARK_TECH_GOLD -> "#${toBengaliDigits(idx + 1)} • ${roleTag.ifBlank { "TECH NOTE" }}"
                preset == VisualPresetTheme.CARTOON_EXPLAINER_2D -> "Prompt • ${roleTag.ifBlank { "Explain" }}"
                else -> roleTag
            }
            val subReserve = if (topSubLabel.isNotBlank()) 20f else 0f
            if (topSubLabel.isNotBlank()) {
                paint.typeface = tf
                paint.isFakeBoldText = false
                paint.textSize = 13f
                paint.color = if (isDarkCard) accent else subInk
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText(topSubLabel, textLeft, bRect.top + 20f, paint)
            }

            val textArea = RectF(textLeft, bRect.top + 8f + subReserve, textRight, bRect.bottom - 10f)
            val resolvedAnimMode = when {
                preset == VisualPresetTheme.CARTOON_EXPLAINER_2D && slide.cardTextAnimMode == CardTextAnimMode.WORD_POP_PILL ->
                    CardTextAnimMode.TYPEWRITER_SYNC
                else -> slide.cardTextAnimMode
            }
            MotionTextAndSubtitleEngine.drawAnimatedCardText(
                canvas = canvas,
                area = textArea,
                text = phrase,
                mode = resolvedAnimMode,
                textColor = inkColor,
                accentColor = accent,
                secondaryColor = secondary,
                progress = ((progress - idx * 0.14f) / 0.72f).coerceIn(0f, 1f),
                t = t,
                tf = tf,
                isDarkCard = isDarkCard,
                enableStrikethrough = slide.enableStrikethroughEffect && idx == 0,
                slotSwapTarget = if (idx == 0) slide.slotSwapTargetText else "",
                showHandCursor = preset == VisualPresetTheme.WHITEBOARD_HAND_DRAW && idx == 0
            )

            // Whiteboard Eraser Hand Wipe animation for final 22% of slide on card 0
            if (preset == VisualPresetTheme.WHITEBOARD_HAND_DRAW && idx == 0 && progress > 0.78f && count == 1) {
                VectorStrokeAndHandDrawEngine.drawEraserHandWipe(
                    canvas = canvas,
                    rect = textArea,
                    wipeProgress = ((progress - 0.78f) / 0.22f).coerceIn(0f, 1f),
                    canvasBgColor = Color.WHITE
                )
            }

            canvas.restore()
        }

        // Signature (A) Dark Indigo Code/Prompt Window Card below glassmorphism card
        if (showExtraCodeCard) {
            val codeTop = cardRect.top + topPad + count * (slotH + gap)
            val codeRect = RectF(cardRect.left, codeTop, cardRect.right, (codeTop + slotH).coerceAtMost(cardRect.bottom))
            if (codeRect.height() >= 58f) {
                drawnRects.add(codeRect)
                MotionThemeBackdropEngine.drawDarkIndigoCodeCard(
                    canvas = canvas,
                    box = codeRect,
                    title = slide.motionText.ifBlank { "motion_script.ai" },
                    progress = progress,
                    t = t,
                    tf = tf
                )
            }
        }

        // Draw animated Connector Lines / Arrows / Timeline / Loop-Back Glowing Dots
        CardConnectorAndMorphEngine.drawConnectors(
            canvas = canvas,
            cardRects = drawnRects,
            mode = slide.connectorMode,
            accentColor = accent,
            secondaryColor = secondary,
            progress = progress,
            t = t,
            tf = tf,
            isWhiteboard = preset == VisualPresetTheme.WHITEBOARD_HAND_DRAW
        )

        // Optional extra Callout Circle marker around first card
        if (slide.enableCalloutCircle && drawnRects.isNotEmpty()) {
            CardConnectorAndMorphEngine.drawCalloutMarkers(
                canvas = canvas,
                targetBox = drawnRects.first(),
                accentColor = accent,
                secondaryColor = secondary,
                progress = progress,
                t = t,
                tf = tf
            )
        }

        // Active Whiteboard Marker Drawing Hand following path tip
        if (preset == VisualPresetTheme.WHITEBOARD_HAND_DRAW && lastPenTip != null) {
            VectorStrokeAndHandDrawEngine.drawMarkerDrawingHand(
                canvas = canvas,
                tipX = lastPenTip!!.first,
                tipY = lastPenTip!!.second,
                scale = 0.68f,
                markerColor = accent
            )
        }
    }

    private data class ThemeColors(
        val accent: Int,
        val secondary: Int,
        val isDarkCard: Boolean,
        val inkColor: Int,
        val subInk: Int
    )
}
