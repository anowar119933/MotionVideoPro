package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.ActingMood
import com.example.data.CameraFraming
import com.example.data.CharacterActionDetector
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.InteractionMode
import com.example.data.MotionSlide
import com.example.data.PipeScriptParser
import com.example.data.ScenePositioning
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * Grounded multi-person scene staging & furniture renderer for:
 * - SEATED_MEETING (official / formal venues: conference table + upright seated cast)
 * - FACE_TO_FACE_DESK (office interiors: desk + laptop + face-to-face seated dialogue)
 * - STANDING_FRONT_OF_SHOP (shops / storefronts: awning + counter + optional official brand mark)
 * - GROUP_CIRCLE / ONE_TO_MANY (curved speaker-to-group discussion with attentive reactive listeners)
 *
 * Maintains consistent character identity, proportions, floor shadow contact, eye-line orientation,
 * Active Speaker focus zoom/spotlight, and real-time Passive Listener reactions.
 */
object ScenePositioningRenderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()
    private val activeRimColor = ThreadLocal<Int>()

    private enum class ListenerReaction {
        NODDING,
        SURPRISED,
        WORRIED,
        CURIOUS,
        SMIRKING_MOCKING
    }

    private fun resolveListenerReaction(
        slide: MotionSlide,
        listener: FullBodyCharacterRig.RoleSpec
    ): ListenerReaction {
        val mood = PipeScriptParser.detectActingMood(slide.text, slide.settingDetails, slide.characterExpression)
        val lower = "${slide.text} ${slide.settingDetails}".lowercase()
        val isMockingCue = (listener.id == "brother_sister" || listener.id == "villain" || listener.id == "youth") &&
            (mood == ActingMood.SAD_FAILURE || listOf("টিটকারি", "হাসাহাসি", "বিদ্রূপ", "ঠাট্টা", "mock", "smirk", "taunt", "laugh at").any { lower.contains(it) })
        return when {
            isMockingCue -> ListenerReaction.SMIRKING_MOCKING
            mood == ActingMood.WARNING_SCAM || slide.characterExpression == CharacterExpression.SHOCKED -> ListenerReaction.SURPRISED
            mood == ActingMood.SAD_FAILURE || slide.characterExpression == CharacterExpression.SAD_CRYING -> ListenerReaction.WORRIED
            mood == ActingMood.DREAM_PLAN || slide.characterExpression == CharacterExpression.THINKING_CONFUSED -> ListenerReaction.CURIOUS
            else -> ListenerReaction.NODDING
        }
    }

    private fun expressionForReaction(reaction: ListenerReaction): CharacterExpression = when (reaction) {
        ListenerReaction.NODDING -> CharacterExpression.HAPPY
        ListenerReaction.SURPRISED -> CharacterExpression.SHOCKED
        ListenerReaction.WORRIED -> CharacterExpression.SAD_CRYING
        ListenerReaction.CURIOUS -> CharacterExpression.THINKING_CONFUSED
        ListenerReaction.SMIRKING_MOCKING -> CharacterExpression.HAPPY
    }

    fun drawPositionedScene(
        canvas: Canvas,
        stageZone: RectF,
        slide: MotionSlide,
        t: Float,
        beat: Float,
        progress: Float,
        onPhoneCall: Boolean = false,
        drawAwning: Boolean = true,
        rimColor: Int = 0xFFFFE0B2.toInt()
    ) {
        val prevRim = activeRimColor.get()
        activeRimColor.set(rimColor)
        canvas.save()
        canvas.clipRect(stageZone)
        try {

        val framingScale = when (slide.cameraFraming) {
            CameraFraming.WIDE -> 0.86f
            CameraFraming.MEDIUM -> 1.0f
            CameraFraming.CLOSE_UP -> 1.18f
            CameraFraming.OVER_SHOULDER -> 1.04f
        }
        val floorY = stageZone.bottom - 14f
        val speakerRole = FullBodyCharacterRig.findById(
            slide.activeSpeaker.ifBlank { slide.characterRoleId }
        )

        val listenerIds = (slide.targetListenersList +
            listOfNotNull(
                slide.targetListener.takeIf { it.isNotBlank() },
                slide.secondaryCharacterRoleId.takeIf { it.isNotBlank() },
                slide.tertiaryCharacterRoleId.takeIf { it.isNotBlank() }
            ) +
            slide.charactersList.filter { !it.equals(speakerRole.id, ignoreCase = true) })
            .map { FullBodyCharacterRig.findById(it).id }
            .filter { it != speakerRole.id }
            .distinct()

        val brandKey = slide.brandLogoKey.ifBlank {
            slide.socialPlatformKey.ifBlank { slide.paymentBrandKey }
        }

        // Subtle continuous floor line so every character & piece of furniture stays grounded
        paint.shader = LinearGradient(
            0f, floorY - 36f, 0f, stageZone.bottom,
            intArrayOf(Color.TRANSPARENT, 0x440F172A), null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(stageZone.left, floorY - 36f, stageZone.right, stageZone.bottom, paint)
        paint.shader = null

        when {
            slide.positioning == ScenePositioning.STANDING_FRONT_OF_SHOP -> {
                drawShopFrontScene(canvas, stageZone, floorY, speakerRole, listenerIds, brandKey, slide, t, beat, framingScale, onPhoneCall, drawAwning)
            }
            slide.interactionMode == InteractionMode.ONE_TO_MANY || slide.positioning == ScenePositioning.GROUP_CIRCLE -> {
                drawGroupDiscussionScene(canvas, stageZone, floorY, speakerRole, listenerIds, slide, t, beat, framingScale, onPhoneCall)
            }
            slide.positioning == ScenePositioning.SEATED_MEETING -> {
                drawSeatedMeetingScene(canvas, stageZone, floorY, speakerRole, listenerIds, slide, t, beat, framingScale, progress, onPhoneCall)
            }
            else -> {
                drawFaceToFaceDeskScene(canvas, stageZone, floorY, speakerRole, listenerIds, slide, t, beat, framingScale, progress, onPhoneCall)
            }
        }

        } finally {
            canvas.restore()
            activeRimColor.set(prevRim)
        }
    }

    private fun resolveEffectivePose(slide: MotionSlide): CharacterPose {
        if (slide.isPoseManual) return slide.pose
        return CharacterActionDetector.detectPose(slide.text, slide.settingDetails, slide.pose)
    }

    private fun isSingleDesignatedSpeaker(slide: MotionSlide): Boolean {
        if (slide.isDialogue) return false
        val explicit = slide.activeSpeaker.trim()
        val hasRoleSpeaker = explicit.isNotBlank() && !explicit.equals("narrator", ignoreCase = true)
        val hasLabelSpeaker = slide.speakerLabel.isNotBlank() &&
            !slide.speakerLabel.lowercase().contains("narrator") &&
            !slide.speakerLabel.contains("বর্ণনাকারী")
        return hasRoleSpeaker || hasLabelSpeaker
    }

    private fun shortRoleLabel(spec: FullBodyCharacterRig.RoleSpec, overrideLabel: String = ""): String {
        val cleanOverride = overrideLabel.trim().substringBefore(":").substringBefore("(").trim()
        if (cleanOverride.isNotEmpty() && cleanOverride.length <= 16 &&
            !cleanOverride.equals("narrator", true) && !cleanOverride.contains("বর্ণনাকারী")
        ) {
            return cleanOverride
        }
        val bnInside = spec.displayLabel.substringAfter("(", "").substringBefore(")", "").trim()
        val picked = if (bnInside.isNotEmpty()) bnInside.substringBefore("/").trim()
        else spec.displayLabel.substringBefore(" (").substringBefore("/").trim()
        return picked.take(14).ifBlank { "চরিত্র" }
    }

    private fun poseShortStatus(pose: CharacterPose): String = when (pose) {
        CharacterPose.STANDING -> ""
        CharacterPose.SITTING, CharacterPose.SITTING_GROUND -> "বসে"
        CharacterPose.WALKING -> "হাঁটছে"
        CharacterPose.RUNNING -> "দৌড়াচ্ছে"
        CharacterPose.EATING_RICE -> "খাচ্ছে"
        CharacterPose.DRINKING_TEA -> "চা খাচ্ছে"
        CharacterPose.COOKING -> "রান্না করছে"
        CharacterPose.SLEEPING -> "ঘুমাচ্ছে"
        CharacterPose.READING -> "পড়ছে/লিখছে"
        CharacterPose.PRAYING -> "প্রার্থনা"
        CharacterPose.WORKING_FARM -> "কাজ করছে"
        CharacterPose.COUNTING_MONEY -> "টাকা গুনছে"
        CharacterPose.PHONE_CALL -> "ফোনে কথা"
        CharacterPose.FOLDED_HANDS -> "হাতজোড়"
        CharacterPose.STANDING_ANGRY -> "রেগে আছে"
        CharacterPose.SLAPPING -> "চড়"
        CharacterPose.PUNCHING -> "ঘুষি"
        CharacterPose.PUSHING -> "ধাক্কা"
        CharacterPose.CHASING_STICK -> "লাঠি হাতে"
        CharacterPose.FALLEN_DOWN -> "পড়ে গেছে"
        CharacterPose.LIMPING -> "খুঁড়িয়ে হাঁটছে"
        CharacterPose.STORMING_OFF -> "রেগে যাচ্ছে"
        CharacterPose.LAPTOP_USE -> "ল্যাপটপে কাজ"
        CharacterPose.SELLING_SHOP -> "বিক্রি করছে"
        CharacterPose.FISHING_FEEDING -> "মাছ ধরা/খাওয়ানো"
        CharacterPose.LIVESTOCK_CARE -> "খামার পরিচর্যা"
        CharacterPose.PACKING -> "প্যাকিং করছে"
    }

    private fun listenerReactionShort(reaction: ListenerReaction?): String = when (reaction) {
        ListenerReaction.NODDING -> "শুনছে"
        ListenerReaction.SURPRISED -> "অবাক"
        ListenerReaction.WORRIED -> "চিন্তিত"
        ListenerReaction.CURIOUS -> "মনোযোগী"
        ListenerReaction.SMIRKING_MOCKING -> "বিদ্রূপ"
        null -> "শুনছে"
    }

    private fun drawActorRoleStateTag(
        canvas: Canvas,
        cx: Float,
        topY: Float,
        charH: Float,
        roleText: String,
        statusText: String,
        isSpeaking: Boolean,
        zone: RectF
    ) {
        val textSize = (charH * 0.068f).coerceIn(10.5f, 14f)
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.isFakeBoldText = true
        paint.textSize = textSize
        paint.textAlign = Paint.Align.CENTER
        val dotSpace = if (isSpeaking) textSize * 0.9f else 0f
        val fullLabel = if (statusText.isNotBlank()) "$roleText • $statusText" else roleText
        val padH = textSize * 0.85f
        val pillW = (paint.measureText(fullLabel) + padH * 2f + dotSpace).coerceAtMost(zone.width() * 0.46f)
        val pillH = textSize * 1.65f
        val clampedCx = cx.coerceIn(zone.left + pillW * 0.5f + 4f, zone.right - pillW * 0.5f - 4f)
        val py = topY.coerceIn(zone.top + 4f, zone.bottom - pillH - 4f)
        rect.set(clampedCx - pillW * 0.5f, py, clampedCx + pillW * 0.5f, py + pillH)

        paint.color = if (isSpeaking) Color.argb(232, 6, 48, 42) else Color.argb(198, 15, 23, 42)
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, paint)
        stroke.color = if (isSpeaking) 0xFF10B981.toInt() else 0x8894A3B8.toInt()
        stroke.strokeWidth = if (isSpeaking) 2.0f else 1.1f
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, stroke)

        val textStartOffset = if (isSpeaking) {
            val dotX = rect.left + padH * 0.7f + textSize * 0.25f
            paint.color = 0xFF34D399.toInt()
            canvas.drawCircle(dotX, rect.centerY(), textSize * 0.26f, paint)
            dotSpace * 0.45f
        } else 0f

        paint.color = if (isSpeaking) 0xFFECFDF5.toInt() else 0xFFCBD5E1.toInt()
        canvas.drawText(
            fullLabel,
            clampedCx + textStartOffset,
            rect.centerY() + textSize * 0.34f,
            paint
        )
    }

    private fun drawFaceToFaceDeskScene(
        canvas: Canvas,
        zone: RectF,
        floorY: Float,
        speaker: FullBodyCharacterRig.RoleSpec,
        listenerIds: List<String>,
        slide: MotionSlide,
        t: Float,
        beat: Float,
        framingScale: Float,
        progress: Float,
        onPhoneCall: Boolean = false
    ) {
        val listener = FullBodyCharacterRig.findById(listenerIds.firstOrNull() ?: "customer")
        val charH = (min(zone.width() * 0.58f, zone.height() * 0.94f) * framingScale).coerceIn(118f, zone.height() * 0.98f)
        val leftX = zone.left + zone.width() * 0.26f
        val rightX = zone.right - zone.width() * 0.26f
        val charCy = floorY - charH * 0.46f

        val effectivePose = resolveEffectivePose(slide)
        val hasActionPose = slide.isPoseManual || CharacterActionDetector.isExplicitStoryAction(effectivePose)
        val walkOffset = if (CharacterActionDetector.isWalkingOrMoving(effectivePose)) {
            sin(t * if (effectivePose == CharacterPose.RUNNING) 3.4f else 1.7f) * zone.width() * 0.12f
        } else 0f

        // Honor single explicit speaker instead of blindly flipping turns every 3.4s!
        // In true dialogue slides, flip deterministically by slide progress (matches preview & export).
        val leftSpeaking = if (isSingleDesignatedSpeaker(slide)) {
            true
        } else {
            progress < 0.52f
        }
        val leftDrawX = leftX + if (leftSpeaking) walkOffset else 0f
        val rightDrawX = rightX - if (!leftSpeaking) walkOffset else 0f
        // Ground contact shadows
        drawGroundShadow(canvas, leftDrawX, floorY, charH * 0.28f)
        drawGroundShadow(canvas, rightDrawX, floorY, charH * 0.28f)

        val leftReaction = resolveListenerReaction(slide, speaker)
        val rightReaction = resolveListenerReaction(slide, listener)
        val activePose = if (hasActionPose) effectivePose else CharacterPose.SITTING
        val leftPose = if (leftSpeaking) activePose else if (slide.isPoseManual) effectivePose else CharacterPose.SITTING
        val rightPose = if (!leftSpeaking) activePose else CharacterPose.SITTING

        val leftPointing = leftSpeaking && (com.example.data.CastDirector.shouldPointAccuse(slide.text, slide.characterExpression) || com.example.data.CastDirector.shouldIntroduceProudly(slide.text))
        val rightPointing = !leftSpeaking && (com.example.data.CastDirector.shouldPointAccuse(slide.text, slide.characterExpression) || com.example.data.CastDirector.shouldIntroduceProudly(slide.text))
        val shockedCue = com.example.data.CastDirector.isShockedCue(slide.text)
        val laughingCue = com.example.data.CastDirector.isLaughingScene(slide.text)
        val suitcaseCue = com.example.data.CastDirector.hasSuitcaseCue(slide.text)

        // Left character (facing right toward desk & listener)
        canvas.save()
        if (leftSpeaking) {
            val z = 1.05f + (beat * 0.02f).coerceAtMost(0.03f)
            canvas.scale(z, z, leftDrawX, floorY)
        }
        drawActor(
            canvas, speaker, leftDrawX, charCy, floorY, charH, t,
            if (leftSpeaking) beat else beat * 0.12f,
            if (leftSpeaking) slide.characterExpression else if (shockedCue) CharacterExpression.SHOCKED else expressionForReaction(leftReaction),
            facingLeft = false, pose = leftPose, isSpeaking = leftSpeaking,
            onPhoneCall = onPhoneCall && leftSpeaking,
            reaction = if (leftSpeaking) null else leftReaction,
            pointingArm = leftPointing,
            showSweatDrop = !leftSpeaking && (leftReaction == ListenerReaction.SURPRISED || shockedCue),
            laughingEyes = !leftSpeaking && laughingCue,
            handOnChest = !leftSpeaking && laughingCue,
            carrySuitcase = suitcaseCue && !leftSpeaking
        )
        canvas.restore()

        // Right character (facing left toward speaker)
        canvas.save()
        if (!leftSpeaking) {
            val z = 1.05f + (beat * 0.02f).coerceAtMost(0.03f)
            canvas.scale(z, z, rightDrawX, floorY)
        }
        drawActor(
            canvas, listener, rightDrawX, charCy, floorY, charH, t + 0.8f,
            if (!leftSpeaking) beat else beat * 0.12f,
            if (!leftSpeaking) slide.characterExpression else if (shockedCue) CharacterExpression.SHOCKED else expressionForReaction(rightReaction),
            facingLeft = true, pose = rightPose, isSpeaking = !leftSpeaking,
            reaction = if (!leftSpeaking) null else rightReaction,
            pointingArm = rightPointing,
            showSweatDrop = leftSpeaking && (rightReaction == ListenerReaction.SURPRISED || shockedCue),
            laughingEyes = leftSpeaking && laughingCue,
            handOnChest = leftSpeaking && laughingCue,
            carrySuitcase = suitcaseCue && leftSpeaking
        )
        canvas.restore()

        // Clear role + live speaking/action badges above each actor
        val tagTopY = (floorY - charH * 1.04f)
        val leftAction = poseShortStatus(leftPose)
        val rightAction = poseShortStatus(rightPose)
        drawActorRoleStateTag(
            canvas, leftDrawX, tagTopY, charH,
            roleText = shortRoleLabel(speaker, slide.speakerLabel),
            statusText = if (leftSpeaking) (if (leftAction.isNotBlank() && leftAction != "বসে") "বলছে/$leftAction" else "কথা বলছে")
            else listenerReactionShort(leftReaction),
            isSpeaking = leftSpeaking,
            zone = zone
        )
        drawActorRoleStateTag(
            canvas, rightDrawX, tagTopY, charH,
            roleText = shortRoleLabel(listener),
            statusText = if (!leftSpeaking) (if (rightAction.isNotBlank() && rightAction != "বসে") "বলছে/$rightAction" else "কথা বলছে")
            else listenerReactionShort(rightReaction),
            isSpeaking = !leftSpeaking,
            zone = zone
        )

        // Grounded Office Desk between them (with clean laptop prop)
        val deskW = zone.width() * 0.46f
        val deskTopY = floorY - charH * 0.34f
        val deskLeft = zone.centerX() - deskW * 0.5f
        val deskRight = zone.centerX() + deskW * 0.5f
        paint.color = 0xFF5D4037.toInt()
        canvas.drawRoundRect(RectF(deskLeft + 10f, deskTopY + 12f, deskLeft + 22f, floorY), 4f, 4f, paint)
        canvas.drawRoundRect(RectF(deskRight - 22f, deskTopY + 12f, deskRight - 10f, floorY), 4f, 4f, paint)
        paint.shader = LinearGradient(deskLeft, deskTopY, deskRight, deskTopY + 18f,
            intArrayOf(0xFF8D6E63.toInt(), 0xFF6D4C41.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(deskLeft, deskTopY, deskRight, deskTopY + 18f), 8f, 8f, paint)
        paint.shader = null
        // Minimal laptop on desk
        val lapCx = zone.centerX()
        paint.color = 0xFF334155.toInt()
        canvas.drawRoundRect(RectF(lapCx - 24f, deskTopY - 26f, lapCx + 24f, deskTopY), 4f, 4f, paint)
        paint.color = 0xFF94A3B8.toInt()
        canvas.drawRect(lapCx - 28f, deskTopY - 3f, lapCx + 28f, deskTopY + 1f, paint)
    }

    internal fun drawSeatedMeetingScene(
        canvas: Canvas,
        zone: RectF,
        floorY: Float,
        speaker: FullBodyCharacterRig.RoleSpec,
        listenerIds: List<String>,
        slide: MotionSlide,
        t: Float,
        beat: Float,
        framingScale: Float,
        progress: Float,
        onPhoneCall: Boolean = false
    ) {
        val exactCount = com.example.data.CastDirector.resolveExactCastCount(slide, defaultCrowdCount = (listenerIds.size + 1).coerceAtLeast(2)).coerceIn(2, 8)
        val fullRoleIds = com.example.data.CastDirector.resolveRenderRolePool(slide, exactCount)
        val charH = (min(zone.width() / (fullRoleIds.size * 0.56f), zone.height() * 0.90f) * framingScale)
            .coerceIn(76f, zone.height() * 0.94f)
        val charCy = floorY - charH * 0.46f

        val spanLeft = zone.left + zone.width() * 0.14f
        val spanRight = zone.right - zone.width() * 0.14f
        val positions = fullRoleIds.mapIndexed { idx, id ->
            val frac = if (fullRoleIds.size == 1) 0.5f else idx.toFloat() / (fullRoleIds.size - 1)
            val x = spanLeft + (spanRight - spanLeft) * frac
            Triple(FullBodyCharacterRig.findById(id), x, idx >= fullRoleIds.size / 2)
        }

        val effectivePose = resolveEffectivePose(slide)
        val hasActionPose = slide.isPoseManual || CharacterActionDetector.isExplicitStoryAction(effectivePose)
        val activeTurnIdx = if (isSingleDesignatedSpeaker(slide)) {
            0
        } else {
            (progress * positions.size).toInt().coerceIn(0, positions.lastIndex)
        }
        val laughingCue = com.example.data.CastDirector.isLaughingScene(slide.text)
        val shockedCue = com.example.data.CastDirector.isShockedCue(slide.text)

        val tagTopY = (floorY - charH * 1.04f)
        positions.forEachIndexed { idx, (role, x, facingLeft) ->
            val isActive = idx == activeTurnIdx
            val reaction = if (isActive) null else resolveListenerReaction(slide, role)
            val actorPose = if (isActive && hasActionPose) effectivePose else CharacterPose.SITTING
            drawGroundShadow(canvas, x, floorY, charH * 0.26f)
            drawActor(
                canvas, role, x, charCy, floorY, charH,
                t + idx * 0.7f, if (isActive) beat else beat * 0.12f,
                if (isActive) slide.characterExpression else if (shockedCue) CharacterExpression.SHOCKED else expressionForReaction(reaction ?: ListenerReaction.NODDING),
                facingLeft = facingLeft,
                pose = actorPose,
                isSpeaking = isActive,
                onPhoneCall = onPhoneCall && isActive,
                reaction = reaction,
                laughingEyes = !isActive && laughingCue,
                handOnChest = !isActive && laughingCue,
                showSweatDrop = !isActive && (reaction == ListenerReaction.SURPRISED || shockedCue)
            )
            if (positions.size <= 4) {
                drawActorRoleStateTag(
                    canvas, x, tagTopY, charH,
                    roleText = shortRoleLabel(role, if (idx == 0) slide.speakerLabel else ""),
                    statusText = if (isActive) "কথা বলছে" else listenerReactionShort(reaction),
                    isSpeaking = isActive,
                    zone = zone
                )
            }
        }

        // Formal conference table spanning seated participants
        val tableTopY = floorY - charH * 0.31f
        val tableLeft = zone.left + zone.width() * 0.08f
        val tableRight = zone.right - zone.width() * 0.08f
        // Front apron panel
        paint.color = 0xFF3E2723.toInt()
        canvas.drawRoundRect(RectF(tableLeft + 14f, tableTopY + 14f, tableRight - 14f, floorY), 8f, 8f, paint)
        // Table top surface
        paint.shader = LinearGradient(tableLeft, tableTopY, tableLeft, tableTopY + 18f,
            intArrayOf(0xFF795548.toInt(), 0xFF4E342E.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(tableLeft, tableTopY, tableRight, tableTopY + 18f), 10f, 10f, paint)
        paint.shader = null
        // Table microphone in front of active speaker
        val micX = positions.first().second + 26f
        stroke.color = 0xFF0F172A.toInt(); stroke.strokeWidth = 4f
        canvas.drawLine(micX, tableTopY, micX - 6f, tableTopY - 22f, stroke)
        paint.color = 0xFF1E293B.toInt()
        canvas.drawCircle(micX - 6f, tableTopY - 24f, 6f, paint)
    }

    internal fun drawShopFrontScene(
        canvas: Canvas,
        zone: RectF,
        floorY: Float,
        speaker: FullBodyCharacterRig.RoleSpec,
        listenerIds: List<String>,
        brandKey: String,
        slide: MotionSlide,
        t: Float,
        beat: Float,
        framingScale: Float,
        onPhoneCall: Boolean = false,
        drawAwning: Boolean = true
    ) {
        val listener = listenerIds.firstOrNull()?.let { FullBodyCharacterRig.findById(it) }

        if (drawAwning) {
            // Grounded storefront awning + fascia mounted cleanly behind actors
            val awningTop = zone.top + zone.height() * 0.06f
            val awningH = (zone.height() * 0.14f).coerceIn(36f, 76f)
            val awningRect = RectF(zone.left + 8f, awningTop, zone.right - 8f, awningTop + awningH)
            paint.color = 0xFF1E293B.toInt()
            canvas.drawRoundRect(awningRect, 14f, 14f, paint)

            // Striped awning canopy edge
            val stripeCount = 8
            val sw = awningRect.width() / stripeCount
            for (i in 0 until stripeCount) {
                paint.color = if (i % 2 == 0) 0xFFDC2626.toInt() else 0xFFF8FAFC.toInt()
                canvas.drawRect(awningRect.left + i * sw, awningRect.bottom - 14f, awningRect.left + (i + 1) * sw, awningRect.bottom, paint)
            }

            // Authentic official brand logo mounted cleanly on storefront signboard if provided
            if (brandKey.isNotBlank()) {
                val lr = (awningH * 0.34f).coerceIn(14f, 28f)
                SocialBrandIcons.drawBrandLogoByKey(canvas, brandKey, awningRect.centerX(), awningRect.top + (awningH - 14f) * 0.5f, lr)
            }
        }

        val charH = (min(zone.width() * 0.56f, zone.height() * 0.84f) * framingScale).coerceIn(114f, zone.height() * 0.92f)
        val charCy = floorY - charH * 0.46f

        val effectivePose = resolveEffectivePose(slide)
        val hasActionPose = slide.isPoseManual || CharacterActionDetector.isExplicitStoryAction(effectivePose)
        val isMoving = CharacterActionDetector.isWalkingOrMoving(effectivePose)
        val walkShift = if (isMoving) sin(t * if (effectivePose == CharacterPose.RUNNING) 3.4f else 1.8f) * zone.width() * 0.14f else 0f
        val tagTopY = (floorY - charH * 1.04f)

        if (listener != null) {
            val leftX = zone.left + zone.width() * 0.30f + walkShift * 0.65f
            val rightX = zone.right - zone.width() * 0.30f
            val reaction = resolveListenerReaction(slide, listener)
            val speakerPose = if (hasActionPose) effectivePose else CharacterPose.STANDING
            drawGroundShadow(canvas, leftX, floorY, charH * 0.28f)
            drawGroundShadow(canvas, rightX, floorY, charH * 0.28f)
            drawActor(canvas, speaker, leftX, charCy, floorY, charH, t, beat, slide.characterExpression,
                facingLeft = false, pose = speakerPose, isSpeaking = true, onPhoneCall = onPhoneCall)
            drawActor(canvas, listener, rightX, charCy, floorY, charH, t + 1.0f, beat * 0.12f,
                expressionForReaction(reaction),
                facingLeft = true, pose = CharacterPose.STANDING, isSpeaking = false, reaction = reaction)
            val spkAction = poseShortStatus(speakerPose)
            drawActorRoleStateTag(
                canvas, leftX, tagTopY, charH,
                roleText = shortRoleLabel(speaker, slide.speakerLabel),
                statusText = if (spkAction.isNotBlank()) "বলছে/$spkAction" else "কথা বলছে",
                isSpeaking = true,
                zone = zone
            )
            drawActorRoleStateTag(
                canvas, rightX, tagTopY, charH,
                roleText = shortRoleLabel(listener),
                statusText = listenerReactionShort(reaction),
                isSpeaking = false,
                zone = zone
            )
        } else {
            val cx = zone.centerX() + walkShift
            drawGroundShadow(canvas, cx, floorY, charH * 0.30f)
            drawActor(canvas, speaker, cx, charCy, floorY, charH, t, beat, slide.characterExpression,
                facingLeft = isMoving && kotlin.math.cos(t * 1.8f) < 0f, pose = effectivePose, isSpeaking = true, onPhoneCall = onPhoneCall)
        }

        // Low storefront counter rail grounded at bottom edge
        val counterY = floorY - charH * 0.14f
        paint.color = 0xAA475569.toInt()
        rect.set(zone.left + zone.width() * 0.12f, counterY, zone.right - zone.width() * 0.12f, counterY + 12f)
        canvas.drawRoundRect(rect, 6f, 6f, paint)
    }

    internal fun drawGroupDiscussionScene(
        canvas: Canvas,
        zone: RectF,
        floorY: Float,
        speaker: FullBodyCharacterRig.RoleSpec,
        listenerIds: List<String>,
        slide: MotionSlide,
        t: Float,
        beat: Float,
        framingScale: Float,
        onPhoneCall: Boolean = false
    ) {
        val desiredListenerCount = (com.example.data.CastDirector.resolveExactCastCount(slide, defaultCrowdCount = (listenerIds.size + 1).coerceAtLeast(3)) - 1)
            .coerceIn(1, 10)
        val groupRoles = com.example.data.CastDirector.resolveRenderRolePool(
            slide,
            desiredListenerCount + 1
        ).drop(1).map { FullBodyCharacterRig.findById(it) }.ifEmpty {
            listOf(
                FullBodyCharacterRig.findById("farmer"),
                FullBodyCharacterRig.findById("youth"),
                FullBodyCharacterRig.findById("teacher")
            )
        }

        val isPointing = com.example.data.CastDirector.shouldPointAccuse(slide.text, slide.characterExpression)
        val isLaughing = com.example.data.CastDirector.isLaughingScene(slide.text)
        val isShocked = com.example.data.CastDirector.isShockedCue(slide.text)

        // Active speaker stands left/center facing the attentive listening group
        val speakerH = (min(zone.width() * 0.44f, zone.height() * 0.84f) * framingScale).coerceIn(92f, zone.height() * 0.90f)
        val speakerX = zone.left + zone.width() * 0.20f
        val speakerCy = floorY - speakerH * 0.46f
        val effectivePose = resolveEffectivePose(slide)
        val hasActionPose = slide.isPoseManual || CharacterActionDetector.isExplicitStoryAction(effectivePose)
        val speakerPose = when {
            hasActionPose -> effectivePose
            slide.crowdType == "adda" -> CharacterPose.SITTING_GROUND
            slide.positioning == ScenePositioning.GROUP_CIRCLE -> CharacterPose.SITTING
            else -> CharacterPose.STANDING
        }
        drawGroundShadow(canvas, speakerX, floorY, speakerH * 0.28f)
        drawActor(
            canvas, speaker, speakerX, speakerCy, floorY, speakerH,
            t, beat, slide.characterExpression,
            facingLeft = false,
            pose = speakerPose,
            isSpeaking = true,
            onPhoneCall = onPhoneCall,
            pointingArm = isPointing
        )
        drawActorRoleStateTag(
            canvas, speakerX, floorY - speakerH * 1.04f, speakerH,
            roleText = shortRoleLabel(speaker, slide.speakerLabel),
            statusText = "কথা বলছে",
            isSpeaking = true,
            zone = zone
        )

        // Curved arc / 2-row formation rendering ALL requested listeners without dropping anyone!
        val listenerH = (speakerH * if (groupRoles.size <= 3) 0.88f else if (groupRoles.size <= 5) 0.78f else 0.66f)
            .coerceAtLeast(62f)
        val startX = zone.left + zone.width() * 0.42f
        val endX = zone.right - zone.width() * 0.10f
        val span = (endX - startX).coerceAtLeast(40f)
        val listenerPose = when {
            slide.crowdType == "adda" -> CharacterPose.SITTING_GROUND
            slide.positioning == ScenePositioning.GROUP_CIRCLE -> CharacterPose.SITTING
            else -> CharacterPose.STANDING
        }
        groupRoles.forEachIndexed { idx, role ->
            val twoRows = groupRoles.size >= 6
            val rowIdx = if (twoRows) idx / ((groupRoles.size + 1) / 2) else 0
            val colsInRow = if (twoRows) ((groupRoles.size + 1) / 2) else groupRoles.size
            val colIdx = if (twoRows) idx % colsInRow else idx
            val frac = if (colsInRow <= 1) 0.5f else colIdx.toFloat() / (colsInRow - 1)
            val lx = startX + span * frac
            val arcLift = sin(frac * Math.PI).toFloat() * 14f + (if (twoRows && rowIdx == 0) zone.height() * 0.12f else 0f)
            val lFloor = floorY - arcLift
            val reaction = resolveListenerReaction(slide, role)
            drawGroundShadow(canvas, lx, lFloor, listenerH * 0.24f)
            drawActor(
                canvas, role, lx, lFloor - listenerH * 0.46f, lFloor, listenerH,
                t + (idx + 1) * 0.9f, beat * 0.10f,
                if (isLaughing) CharacterExpression.HAPPY else if (isShocked) CharacterExpression.SHOCKED else expressionForReaction(reaction),
                facingLeft = true,
                pose = listenerPose,
                isSpeaking = false,
                reaction = reaction,
                laughingEyes = isLaughing,
                handOnChest = isLaughing,
                showSweatDrop = isShocked || reaction == ListenerReaction.SURPRISED
            )
        }
    }

    private fun drawActor(
        canvas: Canvas,
        role: FullBodyCharacterRig.RoleSpec,
        cx: Float,
        cy: Float,
        floorY: Float,
        height: Float,
        t: Float,
        beat: Float,
        expression: CharacterExpression,
        facingLeft: Boolean,
        pose: CharacterPose,
        isSpeaking: Boolean,
        onPhoneCall: Boolean = false,
        reaction: ListenerReaction? = null,
        pointingArm: Boolean = false,
        handOnChest: Boolean = false,
        laughingEyes: Boolean = false,
        showSweatDrop: Boolean = false,
        carrySuitcase: Boolean = false
    ) {
        // Grounded double contact shadow + active film-grade rim light halo
        val rim = activeRimColor.get() ?: 0xFFFFE0B2.toInt()
        CinemaFilmLookEngine.drawActorGroundedShadowAndRim(
            canvas = canvas,
            cx = cx,
            cy = cy,
            floorY = floorY,
            actorHeight = height,
            rimColor = rim,
            isSpeaker = isSpeaking
        )

        // Active Speaker spotlight focus halo beneath feet
        if (isSpeaking) {
            SceneActingEffectsRenderer.drawActiveSpeakerSpotlight(canvas, cx, floorY, height, beat, t)
        }

        // Active vs. Passive motion transforms:
        // Active speaker gets slight focus zoom; passive listeners react dynamically in real time!
        val scale = if (isSpeaking) 1.06f + (beat * 0.02f).coerceAtMost(0.03f) else 0.97f
        var reactTx = 0f
        var reactTy = 0f
        var reactTiltDeg = 0f
        if (!isSpeaking && reaction != null) {
            when (reaction) {
                ListenerReaction.NODDING -> {
                    reactTy = abs(sin(t * 3.8f)) * height * 0.015f
                    reactTiltDeg = sin(t * 3.8f) * 2.2f
                }
                ListenerReaction.SURPRISED -> {
                    reactTx = if (facingLeft) height * 0.025f else -height * 0.025f
                    reactTy = -abs(sin(t * 6.0f)) * height * 0.016f
                    reactTiltDeg = if (facingLeft) 4.5f else -4.5f
                }
                ListenerReaction.WORRIED -> {
                    reactTy = height * 0.018f + sin(t * 2.2f) * height * 0.008f
                    reactTiltDeg = if (facingLeft) -3.5f else 3.5f
                }
                ListenerReaction.CURIOUS -> {
                    reactTiltDeg = sin(t * 1.9f) * 5.0f
                }
                ListenerReaction.SMIRKING_MOCKING -> {
                    reactTy = sin(t * 5.2f) * height * 0.012f
                    reactTiltDeg = sin(t * 2.6f) * 5.5f
                }
            }
        }

        canvas.save()
        canvas.translate(reactTx, reactTy)
        canvas.scale(scale, scale, cx, floorY)
        if (reactTiltDeg != 0f) {
            canvas.rotate(reactTiltDeg, cx, floorY - height * 0.35f)
        }
        if (facingLeft) {
            canvas.scale(-1f, 1f, cx, cy)
        }
        FullBodyCharacterRig.drawFullBody(
            canvas = canvas,
            spec = role,
            cx = cx,
            cy = cy,
            totalHeight = height,
            t = t,
            beat = beat,
            expression = expression,
            isWalking = pose == CharacterPose.WALKING,
            isSpeaking = isSpeaking,
            pose = pose,
            onPhoneCall = onPhoneCall,
            pointingArm = pointingArm,
            handOnChest = handOnChest,
            laughingEyes = laughingEyes,
            showSweatDrop = showSweatDrop,
            carrySuitcase = carrySuitcase
        )
        canvas.restore()
    }

    @Suppress("UNUSED_PARAMETER")
    private fun drawGroundShadow(canvas: Canvas, cx: Float, floorY: Float, radiusX: Float) {
        // Replaced by CinemaFilmLookEngine.drawActorGroundedShadowAndRim inside drawActor()
        // so every actor gets layered contact shadow + film-grade rim lighting without double ovals.
    }
}
