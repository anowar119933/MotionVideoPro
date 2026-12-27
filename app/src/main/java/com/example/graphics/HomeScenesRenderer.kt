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
            headline = slide.headline,
            subtitle = slide.text,
            progress = progress,
            t = t,
            tf = tf,
            beat = beat,
            showCharacters = showCharacters,
            isCompactPreview = false,
            slideIndex = slide.index,
            explicitIconHint = slide.icon3DKey,
            explicitSearchQuery = slide.searchQueryHint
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
        isCompactPreview: Boolean = true,
        slideIndex: Int = 0,
        explicitIconHint: String = "",
        explicitSearchQuery: String = ""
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
            drawOverlayText(canvas, w, h, portrait, spec, action, headline, subtitle, progress, tf, slideIndex, t, explicitIconHint, explicitSearchQuery)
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
        val smartPlan = SceneTitleAndCastHelper.resolveSmartCast(
            subtitle = subLower,
            headline = "",
            fallbackRoleIds = spec.roleIds,
            maxOthers = if (portrait) 2 else 3
        )
        val castLayout = SceneTitleAndCastHelper.computeCastPositions(smartPlan, w, portrait)
        val count = castLayout.size.coerceAtLeast(1)
        val baseHeight = when (smartPlan.mode) {
            SceneTitleAndCastHelper.CastLayoutMode.SINGLE_HERO -> if (portrait) unit * 0.55f else unit * 0.51f
            SceneTitleAndCastHelper.CastLayoutMode.DUAL_SPLIT -> if (portrait) unit * 0.49f else unit * 0.47f
            SceneTitleAndCastHelper.CastLayoutMode.MAIN_LEFT_GROUP_RIGHT -> if (portrait) unit * 0.43f else unit * 0.43f
        }

        val (defaultPose, defaultExpr) = resolveActionPoseAndExpr(spec, action, subLower)

        for (i in 0 until count) {
            val (roleId, cx) = castLayout[i]
            val role = FullBodyCharacterRig.findById(roleId)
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
        tf: Typeface?,
        slideIndex: Int = 0,
        t: Float = 0f,
        explicitIconHint: String = "",
        explicitSearchQuery: String = ""
    ) {
        val cleanTitle = SceneTitleAndCastHelper.resolveCleanSlideTitle(headline, subtitle, spec.titleBn)
        SceneTitleAndCastHelper.drawEnhancedSceneOverlays(
            canvas, w, h, portrait, cleanTitle, subtitle, slideIndex, progress, t, tf, explicitIconHint, explicitSearchQuery
        )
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
