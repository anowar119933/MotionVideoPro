package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.HomeActionTag
import com.example.data.HomeRoomSpec
import com.example.data.HomeScenesCatalog
import com.example.data.MotionSlide
import kotlin.math.min
import kotlin.math.sin

/**
 * 100% offline procedural Canvas renderer for all 7 Home Interior/Exterior Rooms
 * and all 7 Quick Action Tags (DOOR_ACTION .. KITCHEN_ACTION).
 *
 * - Reuses FullBodyCharacterRig.drawFullBody cleanly (zero duplicate characters).
 * - Maps every room & action tag to authentic poses & facial expressions.
 * - Identical output between live Compose preview & MP4 export via SlideCanvasRenderer.
 */
object HomeScenesRenderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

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
        val (roomFromStyle, actionFromStyle) = HomeScenesCatalog.parseStyleValue(slide.motionStyle)
        val fallback = HomeScenesCatalog.detectStrictMatch(slide.text, slide.settingDetails)
        val spec = roomFromStyle ?: fallback?.first ?: return
        val action = actionFromStyle ?: fallback?.second ?: spec.defaultAction
        renderHomePreview(
            canvas = canvas,
            width = width,
            height = height,
            spec = spec,
            action = action,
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

    fun renderHomePreview(
        canvas: Canvas,
        width: Int,
        height: Int,
        spec: HomeRoomSpec,
        action: HomeActionTag,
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
        val unit = min(w, h)
        val floorY = if (portrait) h * 0.68f else h * 0.74f
        val subLower = "$headline $subtitle".lowercase()

        // Smooth ease-in-out camera breathing
        val camZoom = 1.0f + 0.018f * sin(t * 0.50f)
        canvas.save()
        canvas.translate(w * 0.5f, h * 0.5f)
        canvas.scale(camZoom, camZoom)
        canvas.translate(-w * 0.5f, -h * 0.5f)

        // 1. Room walls, floor & architectural furniture
        if (spec.number <= 4) {
            HomeScenesArtA.drawRoomBackdrop(canvas, w, h, floorY, spec, action, t)
        } else {
            HomeScenesArtB.drawRoomBackdrop(canvas, w, h, floorY, spec, action, t)
        }

        // 2. Dynamic cast with room + action-aware poses & expressions
        if (showCharacters) {
            drawRoomCast(canvas, w, h, floorY, spec, action, t, beat, portrait, subLower)
        }

        // 3. Foreground furniture (table, bed blanket, computer desk, gas stove counter)
        if (spec.number <= 4) {
            HomeScenesArtA.drawForegroundOverlay(canvas, w, h, floorY, spec, action, t)
        } else {
            HomeScenesArtB.drawForegroundOverlay(canvas, w, h, floorY, spec, action, t)
        }

        canvas.restore()

        // 4. Safe-zone Bengali conjunct-safe overlays
        if (!isCompactPreview) {
            drawOverlayText(canvas, w, h, portrait, spec, action, headline, subtitle, progress, tf)
        } else {
            drawCompactBadge(canvas, w, h, spec, action, tf)
        }
    }

    private fun drawRoomCast(
        canvas: Canvas,
        w: Float,
        h: Float,
        floorY: Float,
        spec: HomeRoomSpec,
        action: HomeActionTag,
        t: Float,
        beat: Float,
        portrait: Boolean,
        subLower: String
    ) {
        val unit = min(w, h)
        val matched = FullBodyCharacterRig.matchAllRolesFromText(subLower).map { it.id }.distinct()
        val castIds = (matched + spec.roleIds).distinct().take(if (portrait) 3 else 4)
        val count = castIds.size.coerceAtLeast(1)
        val baseHeight = if (portrait) unit * 0.49f else unit * 0.47f

        val positions: List<Float> = when (count) {
            1 -> listOf(w * 0.48f)
            2 -> listOf(w * 0.34f, w * 0.65f)
            3 -> listOf(w * 0.24f, w * 0.50f, w * 0.76f)
            else -> listOf(w * 0.20f, w * 0.40f, w * 0.60f, w * 0.80f)
        }

        val (defaultPose, defaultExpr) = resolveActionPoseAndExpr(spec, action, subLower)

        for (i in 0 until count) {
            val role = FullBodyCharacterRig.findById(castIds[i])
            val cx = positions[i]
            val actorPose = when {
                spec.roomId == "HOME_DINING_03" -> CharacterPose.EATING_RICE
                spec.roomId == "HOME_KITCHEN_06" && i == 0 -> CharacterPose.COOKING
                spec.roomId == "HOME_DRAWING_02" && action == HomeActionTag.SOFA_ACTION ->
                    if (i == 0) CharacterPose.DRINKING_TEA else CharacterPose.SITTING
                spec.roomId == "HOME_BEDROOM_04" && action == HomeActionTag.BED_ACTION ->
                    if (subLower.contains("ফোন") || subLower.contains("phone")) CharacterPose.PHONE_CALL else CharacterPose.SITTING_GROUND
                spec.roomId == "HOME_STUDY_05" -> CharacterPose.SITTING
                else -> defaultPose
            }
            val bobY = sin(t * 2.1f + i * 1.0f) * 2.2f
            val liftY = if (actorPose == CharacterPose.SITTING || actorPose == CharacterPose.EATING_RICE) -unit * 0.025f else 0f

            // Contact shadow
            paint.color = 0x44000000.toInt()
            canvas.drawOval(cx - baseHeight * 0.18f, floorY - 10f, cx + baseHeight * 0.18f, floorY + 12f, paint)

            FullBodyCharacterRig.drawFullBody(
                canvas = canvas,
                spec = role,
                cx = cx,
                cy = floorY + liftY + bobY - baseHeight * 0.48f,
                totalHeight = baseHeight,
                t = t + i * 0.6f,
                beat = beat,
                expression = if (i == 0) defaultExpr else CharacterExpression.HAPPY,
                isWalking = action == HomeActionTag.DOOR_ACTION && spec.roomId == "HOME_GATE_BALCONY_01" && i == 1,
                isSpeaking = i == 0,
                raisedGreetingHand = action == HomeActionTag.DOOR_ACTION && i == 0,
                pose = actorPose
            )
        }
    }

    private fun resolveActionPoseAndExpr(
        spec: HomeRoomSpec,
        action: HomeActionTag,
        subLower: String
    ): Pair<CharacterPose, CharacterExpression> = when (action) {
        HomeActionTag.DOOR_ACTION -> CharacterPose.WALKING to CharacterExpression.HAPPY
        HomeActionTag.WINDOW_ACTION -> CharacterPose.STANDING to CharacterExpression.THINKING_CONFUSED
        HomeActionTag.SOFA_ACTION -> CharacterPose.SITTING to CharacterExpression.HAPPY
        HomeActionTag.DINING_ACTION -> CharacterPose.EATING_RICE to CharacterExpression.HAPPY
        HomeActionTag.BED_ACTION -> CharacterPose.SITTING_GROUND to (
            if (subLower.contains("দুশ্চিন্তা") || subLower.contains("worried")) CharacterExpression.SAD_CRYING
            else CharacterExpression.SILENT_SUFFERING
            )
        HomeActionTag.DESK_ACTION -> CharacterPose.SITTING to CharacterExpression.SERIOUS
        HomeActionTag.KITCHEN_ACTION -> CharacterPose.COOKING to CharacterExpression.WORKING_ACTION
    }

    private fun drawOverlayText(
        canvas: Canvas,
        w: Float,
        h: Float,
        portrait: Boolean,
        spec: HomeRoomSpec,
        action: HomeActionTag,
        headline: String,
        subtitle: String,
        progress: Float,
        tf: Typeface?
    ) {
        val safeX = w * 0.055f
        val safeW = (w - safeX * 2f).toInt().coerceAtLeast(100)
        val alpha = (progress * 3.8f).coerceIn(0f, 1f)

        // Room + Quick Action Tag badge
        val pillTop = if (portrait) h * 0.048f else h * 0.040f
        val pillText = "${spec.roomId} • ${action.tag}"
        textPaint.typeface = tf ?: Typeface.DEFAULT_BOLD
        textPaint.textSize = min(w, h) * 0.025f
        val pillW = textPaint.measureText(pillText) + 34f
        val pillH = textPaint.textSize * 1.95f
        rect.set(safeX, pillTop, safeX + pillW, pillTop + pillH)
        paint.color = Color.argb((alpha * 225).toInt(), 13, 17, 38)
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, paint)
        strokePaint.color = Color.argb((alpha * 165).toInt(), 56, 189, 248)
        strokePaint.strokeWidth = 2f
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, strokePaint)
        textPaint.color = Color.argb((alpha * 255).toInt(), 56, 189, 248)
        canvas.drawText(pillText, rect.left + 17f, rect.centerY() + textPaint.textSize * 0.34f, textPaint)

        // Conjunct-safe Headline
        textPaint.typeface = Typeface.create(tf ?: Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = if (portrait) w * 0.056f else h * 0.058f
        textPaint.color = Color.argb((alpha * 255).toInt(), 248, 250, 252)
        textPaint.setShadowLayer(12f, 0f, 4f, Color.argb((alpha * 190).toInt(), 0, 0, 0))
        val headLayout = StaticLayout.Builder
            .obtain(headline, 0, headline.length, textPaint, safeW)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate(safeX, pillTop + pillH + 10f)
        headLayout.draw(canvas)
        canvas.restore()
        textPaint.clearShadowLayer()

        // Frosted glass subtitle card
        if (subtitle.isNotBlank()) {
            val subSize = if (portrait) w * 0.036f else h * 0.041f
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
            val cardBottom = h * 0.945f
            rect.set(safeX, cardBottom - cardH, w - safeX, cardBottom)
            paint.color = Color.argb((alpha * 212).toInt(), 11, 15, 29)
            canvas.drawRoundRect(rect, 22f, 22f, paint)
            strokePaint.color = Color.argb((alpha * 70).toInt(), 255, 255, 255)
            strokePaint.strokeWidth = 2f
            canvas.drawRoundRect(rect, 22f, 22f, strokePaint)
            canvas.save()
            canvas.translate(rect.left + padH, rect.top + padV)
            subLayout.draw(canvas)
            canvas.restore()
        }
    }

    private fun drawCompactBadge(canvas: Canvas, w: Float, h: Float, spec: HomeRoomSpec, action: HomeActionTag, tf: Typeface?) {
        val label = "${spec.number}. ${spec.titleBn} • ${action.tag}"
        textPaint.typeface = tf ?: Typeface.DEFAULT_BOLD
        textPaint.textSize = min(w, h) * 0.064f
        textPaint.color = 0xFF38BDF8.toInt()
        val bw = textPaint.measureText(label) + 26f
        val bh = textPaint.textSize * 1.8f
        rect.set(12f, 12f, 12f + bw, 12f + bh)
        paint.color = 0xD40D1126.toInt()
        canvas.drawRoundRect(rect, bh * 0.5f, bh * 0.5f, paint)
        canvas.drawText(label, rect.left + 13f, rect.centerY() + textPaint.textSize * 0.34f, textPaint)
    }
}
