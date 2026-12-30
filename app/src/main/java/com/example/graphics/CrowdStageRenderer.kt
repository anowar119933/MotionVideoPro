package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.example.data.CastDirector
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.MotionSlide
import com.example.data.ScriptGenderGuard
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * Multi-Person Stage Renderer (Exact 3-6 Group Semi-Circle & Exact 4-14+ Crowd / Story Scenes).
 * Honors exact script roles, exact headcounts, speaking-vs-silent-listener discipline,
 * and expressive acting poses (pointing, outstretched mediator arms, laughing ^ ^ eyes,
 * hand on chest, sweat drops, suitcase, raised protest sticks/brooms).
 */
internal object CrowdStageRenderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val rect = RectF()

    private fun isSingleDesignatedSpeaker(slide: MotionSlide): Boolean {
        val explicit = slide.activeSpeaker.trim()
        val hasRoleSpeaker = explicit.isNotBlank() && !explicit.equals("narrator", ignoreCase = true)
        val hasLabelSpeaker = slide.speakerLabel.isNotBlank() &&
            !slide.speakerLabel.lowercase().contains("narrator") &&
            !slide.speakerLabel.contains("বর্ণনাকারী")
        return hasRoleSpeaker || hasLabelSpeaker || !slide.isDialogue
    }

    /**
     * Exact 3-to-6 Person Group Scene arranged cleanly on the ground plane.
     * Supports mediator elder with outstretched arms between two people, pointing accusation,
     * and laughing group listeners — never hiding requested characters!
     */
    fun drawGroup3Scene(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        canvas.save()
        canvas.clipRect(zone)

        val exactCount = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 3).coerceIn(3, 6)
        val roleIds = CastDirector.resolveRenderRolePool(slide, exactCount)
        val roles = roleIds.map { FullBodyCharacterRig.findById(it) }

        val singleSpeaker = isSingleDesignatedSpeaker(slide)
        val activeIdx = if (singleSpeaker) 0 else (progress * roles.size).toInt().coerceIn(0, roles.lastIndex)
        val isMediator = CastDirector.shouldStretchArmsMediator(slide.text, roles.size)
        val isLaughing = CastDirector.isLaughingScene(slide.text)
        val isPointing = CastDirector.shouldPointAccuse(slide.text, slide.characterExpression)
        val isShocked = CastDirector.isShockedCue(slide.text)
        val hasSuitcase = CastDirector.hasSuitcaseCue(slide.text)

        // Ground shadow mat
        paint.color = Color.argb(60, 15, 23, 42)
        rect.set(zone.left + zone.width() * 0.05f, zone.bottom - 26f, zone.right - zone.width() * 0.05f, zone.bottom - 2f)
        canvas.drawOval(rect, paint)

        if (roles.size == 3) {
            val centerH = (min(zone.width() * 0.80f, zone.height() * 0.78f)).coerceAtLeast(88f)
            val sideH = (min(zone.width() * 0.88f, zone.height() * 0.84f)).coerceAtLeast(94f)
            val backCy = zone.bottom - centerH * 0.50f - zone.height() * 0.02f
            val frontCy = zone.bottom - sideH * 0.48f

            // If mediator scene: put primary elder in CENTER with outstretched arms between the other 2!
            if (isMediator) {
                drawActor(
                    canvas, roles[1], zone.left + zone.width() * 0.22f, frontCy, sideH,
                    t + 0.5f, if (activeIdx == 1) beat else beat * 0.14f,
                    if (isShocked) CharacterExpression.SHOCKED else CharacterExpression.HAPPY,
                    facingLeft = false, isSpeaking = activeIdx == 1,
                    showSweatDrop = isShocked,
                    carrySuitcase = hasSuitcase && roles[1].id.contains("son")
                )
                drawActor(
                    canvas, roles[2], zone.right - zone.width() * 0.22f, frontCy, sideH,
                    t + 1.1f, if (activeIdx == 2) beat else beat * 0.14f,
                    CharacterExpression.HAPPY,
                    facingLeft = true, isSpeaking = activeIdx == 2,
                    laughingEyes = isLaughing
                )
                drawActor(
                    canvas, roles[0], zone.centerX(), backCy + zone.height() * 0.02f, sideH * 1.02f,
                    t, beat,
                    slide.characterExpression,
                    facingLeft = false, isSpeaking = true,
                    armsOutstretched = true
                )
            } else {
                drawActor(
                    canvas, roles[2], zone.centerX(), backCy, centerH,
                    t + 0.6f, if (activeIdx == 2) beat else beat * 0.14f,
                    if (activeIdx == 2) slide.characterExpression else if (isLaughing) CharacterExpression.HAPPY else CharacterExpression.EXPLAINING,
                    facingLeft = false, isSpeaking = activeIdx == 2,
                    laughingEyes = isLaughing && activeIdx != 2,
                    handOnChest = isLaughing && activeIdx != 2,
                    showSweatDrop = isShocked && activeIdx != 2
                )
                drawActor(
                    canvas, roles[0], zone.left + zone.width() * 0.24f, frontCy, sideH,
                    t, if (activeIdx == 0) beat else beat * 0.14f,
                    if (activeIdx == 0) slide.characterExpression else CharacterExpression.EXPLAINING,
                    facingLeft = false, isSpeaking = activeIdx == 0,
                    pointingArm = isPointing && activeIdx == 0,
                    carrySuitcase = hasSuitcase && activeIdx != 0
                )
                drawActor(
                    canvas, roles[1], zone.right - zone.width() * 0.24f, frontCy, sideH,
                    t + 1.2f, if (activeIdx == 1) beat else beat * 0.14f,
                    if (activeIdx == 1) slide.characterExpression else if (isShocked) CharacterExpression.SHOCKED else CharacterExpression.HAPPY,
                    facingLeft = true, isSpeaking = activeIdx == 1,
                    laughingEyes = isLaughing && activeIdx != 1,
                    handOnChest = isLaughing && activeIdx != 1,
                    showSweatDrop = isShocked && activeIdx != 1
                )
            }
        } else {
            // Exact 4–6 actors arranged in a crisp readable semi-circle!
            val zw = zone.width()
            val zh = zone.height()
            val actorH = (min(zw / (roles.size * 0.56f), zh * 0.72f)).coerceIn(72f, zh * 0.80f)
            val spanStart = zone.left + zw * 0.13f
            val spanEnd = zone.right - zw * 0.13f
            val step = if (roles.size > 1) (spanEnd - spanStart) / (roles.size - 1) else 0f

            // Draw slightly staggered back-center actors first for natural depth
            val ordered = roles.indices.sortedBy { abs(it - (roles.size - 1) / 2f) }
            for (idx in ordered) {
                val role = roles[idx]
                val cx = spanStart + idx * step
                val centerFactor = 1f - abs(idx - (roles.size - 1) / 2f) / (roles.size / 2f).coerceAtLeast(1f)
                val cy = zone.bottom - actorH * 0.48f - centerFactor * zh * 0.08f
                val isActive = idx == activeIdx
                val facingLeft = idx > roles.size / 2
                drawActor(
                    canvas, role, cx, cy, actorH * (0.94f + centerFactor * 0.06f),
                    t + idx * 0.55f, if (isActive) beat else beat * 0.14f,
                    if (isActive) slide.characterExpression else if (isLaughing) CharacterExpression.HAPPY else if (isShocked) CharacterExpression.SHOCKED else CharacterExpression.EXPLAINING,
                    facingLeft = facingLeft,
                    isSpeaking = isActive,
                    pointingArm = isPointing && isActive,
                    laughingEyes = isLaughing && !isActive,
                    handOnChest = isLaughing && !isActive,
                    showSweatDrop = isShocked && !isActive
                )
            }
        }

        canvas.restore()
    }

    /**
     * Exact-count Crowd / Story Scene renderer (4–14+ diverse full-body people).
     * Variants: "protest", "gate_confrontation", "adda", "laughing_group",
     *           "rally", "polling", "bazaar", "school", "mosque", "procession", "meeting", "salish".
     */
    fun drawCrowdScene(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        t: Float,
        beat: Float
    ) {
        canvas.save()
        canvas.clipRect(zone)

        when (slide.crowdType.lowercase()) {
            "protest" -> drawProtestCrowd(canvas, zone, slide, t, beat)
            "gate_confrontation" -> drawGateConfrontationCrowd(canvas, zone, slide, t, beat)
            "adda" -> drawVillageAddaGroup(canvas, zone, slide, t, beat)
            "laughing_group" -> drawLaughingGroupScene(canvas, zone, slide, t, beat)
            "polling" -> drawPollingQueue(canvas, zone, slide, t, beat)
            "bazaar" -> drawMarketCrowd(canvas, zone, slide, t, beat)
            "school" -> drawSchoolCrowd(canvas, zone, slide, t, beat)
            "mosque" -> drawMosqueCrowd(canvas, zone, slide, t, beat)
            "procession" -> drawProcessionCrowd(canvas, zone, slide, t, beat)
            "meeting" -> drawOfficialMeetingCrowd(canvas, zone, slide, t, beat)
            "salish" -> drawFamilySalishCrowd(canvas, zone, slide, t, beat)
            else -> drawPoliticalRallyCrowd(canvas, zone, slide, t, beat)
        }

        canvas.restore()
    }

    /**
     * Protest / বিক্ষোভ Scene:
     * Angry crowd raising bamboo sticks & yellow brooms behind a barbed-wire fence divider,
     * with foreground shouting speaker & bystander with glasses.
     */
    private fun drawProtestCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width()
        val zh = zone.height()
        val targetCount = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 10).coerceIn(4, 14)
        val roleIds = CastDirector.resolveRenderRolePool(slide, targetCount)

        // Back angry crowd waving sticks & yellow brooms
        val backCount = (roleIds.size - 2).coerceAtLeast(2)
        val backRoles = roleIds.drop(2)
        val row1Count = (backCount + 1) / 2
        val row2Count = backCount - row1Count
        val backH = (zh * 0.42f).coerceAtLeast(62f)
        for (i in 0 until row1Count) {
            val frac = if (row1Count == 1) 0.5f else i.toFloat() / (row1Count - 1)
            val fx = zone.left + zw * (0.12f + frac * 0.76f)
            val spec = FullBodyCharacterRig.findById(backRoles[i])
            val prop = if (i % 2 == 0) "broom" else "stick"
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - backH * 0.86f, backH * 0.90f,
                t + i * 0.42f, beat * 0.25f, CharacterExpression.ANGRY_WARNING,
                isWalking = false, isSpeaking = false, raisedProtestProp = prop
            )
        }
        for (i in 0 until row2Count) {
            val frac = if (row2Count == 1) 0.5f else i.toFloat() / (row2Count - 1)
            val fx = zone.left + zw * (0.16f + frac * 0.68f)
            val spec = FullBodyCharacterRig.findById(backRoles[row1Count + i])
            val prop = if (i % 2 == 0) "stick" else "broom"
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - backH * 0.64f, backH * 0.98f,
                t + i * 0.5f + 0.3f, beat * 0.28f, CharacterExpression.SPEECH_RALLY,
                isWalking = false, isSpeaking = false, raisedProtestProp = prop
            )
        }

        // Crisp center fence / divider bars separating protesters & bystander
        val fenceX = zone.centerX()
        paint.color = 0xFF334155.toInt()
        canvas.drawRect(fenceX - 4f, zone.top + zh * 0.28f, fenceX + 4f, zone.bottom, paint)
        stroke.color = 0xFF1E293B.toInt()
        stroke.strokeWidth = 2.4f
        var fy = zone.top + zh * 0.32f
        while (fy < zone.bottom - 12f) {
            canvas.drawLine(fenceX - 11f, fy - 4f, fenceX + 11f, fy + 4f, stroke)
            canvas.drawLine(fenceX - 11f, fy + 4f, fenceX + 11f, fy - 4f, stroke)
            fy += 20f
        }

        // Foreground speaking leader (LEFT) holding stick shouting + bystander (RIGHT)
        val fgH = (zh * 0.64f).coerceAtLeast(88f)
        val leader = FullBodyCharacterRig.findById(roleIds[0])
        val rightFg = FullBodyCharacterRig.findById(roleIds.getOrElse(1) { "sister" })
        FullBodyCharacterRig.drawFullBody(
            canvas, leader, zone.left + zw * 0.26f, zone.bottom - fgH * 0.44f, fgH,
            t, beat, CharacterExpression.ANGRY_WARNING,
            isWalking = false, isSpeaking = true, raisedProtestProp = "stick"
        )
        FullBodyCharacterRig.drawFullBody(
            canvas, rightFg, zone.right - zw * 0.26f, zone.bottom - fgH * 0.44f, fgH,
            t + 0.7f, beat * 0.14f, CharacterExpression.SERIOUS,
            isWalking = false, isSpeaking = false, showSweatDrop = true
        )
    }

    /**
     * Rich House Gate Confrontation Scene:
     * Ornate iron gate behind accusing pointing elder speaking to a sad protagonist holding a blue suitcase,
     * flanked by exact count of diverse watching villagers/family/imam/hijab women!
     */
    private fun drawGateConfrontationCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width()
        val zh = zone.height()
        val targetCount = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 8).coerceIn(4, 12)
        val roleIds = CastDirector.resolveRenderRolePool(slide, targetCount)

        // Ornate compound wall + iron gate bars in background
        val wallTop = zone.top + zh * 0.14f
        val gateBot = zone.bottom - zh * 0.16f
        paint.color = 0xFFD97706.toInt()
        canvas.drawRect(zone.left, wallTop + zh * 0.08f, zone.right, gateBot, paint)
        paint.color = 0xFF1E293B.toInt()
        canvas.drawRect(zone.left + zw * 0.22f, wallTop, zone.right - zw * 0.22f, gateBot, paint)
        stroke.color = 0xFF94A3B8.toInt()
        stroke.strokeWidth = 3f
        val barCount = 10
        for (i in 0..barCount) {
            val bx = zone.left + zw * 0.24f + i * (zw * 0.52f / barCount)
            canvas.drawLine(bx, wallTop - 6f, bx, gateBot, stroke)
        }
        paint.color = 0xFFFACC15.toInt()
        stroke.color = 0xFFFACC15.toInt()
        stroke.strokeWidth = 4f
        canvas.drawCircle(zone.centerX(), (wallTop + gateBot) * 0.52f, min(zw, zh) * 0.075f, stroke)

        // Back row of watching family/villagers (all remaining actors beyond the 2 foreground leads)
        val backRoles = roleIds.drop(2)
        val backH = (zh * 0.44f).coerceAtLeast(66f)
        for (i in backRoles.indices) {
            val frac = if (backRoles.size == 1) 0.5f else i.toFloat() / (backRoles.size - 1)
            val fx = zone.left + zw * (0.08f + frac * 0.84f)
            val spec = FullBodyCharacterRig.findById(backRoles[i])
            val expr = if (i % 3 == 0) CharacterExpression.SAD_CRYING else CharacterExpression.SERIOUS
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - backH * 0.62f, backH,
                t + i * 0.45f, beat * 0.12f, expr,
                isWalking = false, isSpeaking = false
            )
        }

        // Foreground RIGHT: accusing elder pointing straight left at sad protagonist!
        val fgH = (zh * 0.58f).coerceAtLeast(86f)
        val accuser = FullBodyCharacterRig.findById(roleIds[0])
        val accused = FullBodyCharacterRig.findById(roleIds.getOrElse(1) { "young_son_struggling" })
        drawActor(
            canvas, accused, zone.left + zw * 0.30f, zone.bottom - fgH * 0.44f, fgH * 1.04f,
            t + 0.6f, beat * 0.14f, CharacterExpression.SAD_CRYING,
            facingLeft = false, isSpeaking = false, carrySuitcase = true
        )
        drawActor(
            canvas, accuser, zone.right - zw * 0.31f, zone.bottom - fgH * 0.44f, fgH,
            t, beat, CharacterExpression.ANGRY_WARNING,
            facingLeft = true, isSpeaking = true, pointingArm = true
        )
    }

    /**
     * Clean Family-Friendly Seated Village Adda / আড্ডা Circle:
     * 4+ friends seated cross-legged/on woven mat on village grass chatting, drinking hot tea,
     * and talking on phone — strictly NO alcohol or cigarettes!
     */
    private fun drawVillageAddaGroup(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width()
        val zh = zone.height()
        val targetCount = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 4).coerceIn(3, 8)
        val roleIds = CastDirector.resolveRenderRolePool(slide, targetCount)

        // Lush grassy village patch + woven pati mat in center
        paint.color = 0x5522C55E
        canvas.drawOval(RectF(zone.left + zw * 0.04f, zone.bottom - zh * 0.34f, zone.right - zw * 0.04f, zone.bottom - 2f), paint)
        paint.color = 0xFFB45309.toInt()
        canvas.drawRoundRect(RectF(zone.left + zw * 0.12f, zone.bottom - zh * 0.24f, zone.right - zw * 0.12f, zone.bottom - 8f), 14f, 14f, paint)
        stroke.color = 0xFFFDE047.toInt()
        stroke.strokeWidth = 2.5f
        canvas.drawRoundRect(RectF(zone.left + zw * 0.15f, zone.bottom - zh * 0.22f, zone.right - zw * 0.15f, zone.bottom - 12f), 10f, 10f, stroke)

        val isLaughing = CastDirector.isLaughingScene(slide.text)
        val charH = (min(zw / (roleIds.size * 0.48f), zh * 0.68f)).coerceIn(78f, zh * 0.78f)
        val spanStart = zone.left + zw * 0.16f
        val spanEnd = zone.right - zw * 0.16f
        val step = if (roleIds.size > 1) (spanEnd - spanStart) / (roleIds.size - 1) else 0f

        for (i in roleIds.indices) {
            val fx = spanStart + i * step
            val arcLift = sin((i.toFloat() / (roleIds.size - 1).coerceAtLeast(1)) * Math.PI).toFloat() * zh * 0.06f
            val spec = FullBodyCharacterRig.findById(roleIds[i])
            val isSpeaker = i == 0 || (i == 1 && roleIds.size == 4 && slide.text.contains("ফোন"))
            val actorPose = when {
                i == 1 && (slide.text.contains("ফোন") || slide.text.contains("কল")) -> CharacterPose.PHONE_CALL
                i == roleIds.lastIndex -> CharacterPose.DRINKING_TEA
                else -> CharacterPose.SITTING_GROUND
            }
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - charH * 0.56f - arcLift, charH,
                t + i * 0.5f, if (i == 0) beat else beat * 0.14f,
                if (i == 0) slide.characterExpression else CharacterExpression.HAPPY,
                isWalking = false, isSpeaking = i == 0,
                pose = actorPose,
                onPhoneCall = actorPose == CharacterPose.PHONE_CALL,
                laughingEyes = isLaughing && !isSpeaker
            )
        }
    }

    /**
     * Laughing / Mocking Group Scene:
     * Speaker on left waving/speaking while 3–5+ listeners laugh with closed-arc ^ ^ eyes & hand on chest!
     */
    private fun drawLaughingGroupScene(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width()
        val zh = zone.height()
        val targetCount = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 4).coerceIn(3, 8)
        val roleIds = CastDirector.resolveRenderRolePool(slide, targetCount)

        val fgH = (min(zw * 0.50f, zh * 0.78f)).coerceAtLeast(88f)
        val speaker = FullBodyCharacterRig.findById(roleIds[0])
        val listeners = roleIds.drop(1)

        // Speaker waving left
        drawActor(
            canvas, speaker, zone.left + zw * 0.18f, zone.bottom - fgH * 0.46f, fgH,
            t, beat, CharacterExpression.EXPLAINING,
            facingLeft = false, isSpeaking = true, raisedGreetingHand = true
        )

        // Listeners laughing heartily with ^ ^ eyes + hand on chest!
        val lH = fgH * 0.90f
        val startX = zone.left + zw * 0.44f
        val endX = zone.right - zw * 0.12f
        val step = if (listeners.size > 1) (endX - startX) / (listeners.size - 1) else 0f
        listeners.forEachIndexed { idx, id ->
            val lx = if (listeners.size == 1) (startX + endX) * 0.5f else startX + idx * step
            val bounce = abs(sin(t * 7.5f + idx * 0.9f)) * 5f
            FullBodyCharacterRig.drawFullBody(
                canvas, FullBodyCharacterRig.findById(id),
                lx, zone.bottom - lH * 0.46f - bounce, lH,
                t + (idx + 1) * 0.45f, beat * 0.18f,
                CharacterExpression.HAPPY,
                isWalking = false, isSpeaking = false,
                laughingEyes = true, handOnChest = true
            )
        }
    }

    /**
     * Procession / মিছিল Template: marching crowd with overhead banner & chanting arms!
     */
    private fun drawProcessionCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width(); val zh = zone.height()
        val bTop = zone.top + zh * 0.14f
        val bBot = bTop + zh * 0.13f
        val sway = sin(t * 4.5f) * 6f
        paint.color = 0xFFDC2626.toInt()
        canvas.drawRoundRect(RectF(zone.left + zw * 0.08f + sway, bTop, zone.right - zw * 0.08f + sway, bBot), 8f, 8f, paint)
        stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 3f
        canvas.drawRoundRect(RectF(zone.left + zw * 0.08f + sway, bTop, zone.right - zw * 0.08f + sway, bBot), 8f, 8f, stroke)
        stroke.color = 0xFF78350F.toInt(); stroke.strokeWidth = 4.5f
        canvas.drawLine(zone.left + zw * 0.14f + sway, bTop, zone.left + zw * 0.14f, zone.bottom - 12f, stroke)
        canvas.drawLine(zone.right - zw * 0.14f + sway, bTop, zone.right - zw * 0.14f, zone.bottom - 12f, stroke)

        val count = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 10).coerceIn(4, 14)
        val roles = CastDirector.resolveRenderRolePool(slide, count)
        val backCount = count / 2
        val frontCount = count - backCount
        val backH = (zh * 0.42f).coerceAtLeast(62f)
        for (i in 0 until backCount) {
            val frac = if (backCount == 1) 0.5f else i.toFloat() / (backCount - 1)
            val fx = zone.left + zw * (0.12f + frac * 0.76f)
            val spec = FullBodyCharacterRig.findById(roles[i])
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - backH * 0.72f, backH,
                t + i * 0.4f, beat * 0.25f, CharacterExpression.SPEECH_RALLY,
                isWalking = true, isSpeaking = false, raisedGreetingHand = true
            )
        }
        val frontH = (zh * 0.50f).coerceAtLeast(74f)
        for (i in 0 until frontCount) {
            val frac = if (frontCount == 1) 0.5f else i.toFloat() / (frontCount - 1)
            val fx = zone.left + zw * (0.10f + frac * 0.80f)
            val spec = FullBodyCharacterRig.findById(roles[backCount + i])
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - frontH * 0.48f, frontH,
                t + i * 0.5f, beat * 0.35f, CharacterExpression.ANGRY_WARNING,
                isWalking = true, isSpeaking = i == 0, raisedGreetingHand = (i % 2 == 0)
            )
        }
    }

    /**
     * Official Meeting / অফিসিয়াল মিটিং Template: exact count seated officials around conference table.
     */
    private fun drawOfficialMeetingCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width(); val zh = zone.height()
        val count = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 8).coerceIn(4, 12)
        val roles = CastDirector.resolveRenderRolePool(slide, count)
        val backCount = (count + 1) / 2
        val frontCount = count - backCount
        val backH = (zh * 0.44f).coerceAtLeast(66f)
        val frontH = (zh * 0.48f).coerceAtLeast(72f)
        for (i in 0 until backCount) {
            val frac = if (backCount == 1) 0.5f else i.toFloat() / (backCount - 1)
            val fx = zone.left + zw * (0.12f + frac * 0.76f)
            val spec = FullBodyCharacterRig.findById(roles[i])
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - backH * 0.78f, backH,
                t + i * 0.4f, if (i == 0) beat else beat * 0.1f,
                if (i == 0) slide.characterExpression else CharacterExpression.SERIOUS,
                isWalking = false, isSpeaking = i == 0, pose = CharacterPose.SITTING
            )
        }
        val tableTop = zone.bottom - zh * 0.36f
        paint.shader = LinearGradient(
            zone.left, tableTop, zone.left, tableTop + zh * 0.10f,
            intArrayOf(0xFF92400E.toInt(), 0xFF451A03.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(zone.left + zw * 0.05f, tableTop, zone.right - zw * 0.05f, tableTop + zh * 0.10f), 10f, 10f, paint)
        paint.shader = null
        for (i in 0 until frontCount) {
            val frac = if (frontCount == 1) 0.5f else i.toFloat() / (frontCount - 1)
            val fx = zone.left + zw * (0.12f + frac * 0.76f)
            val spec = FullBodyCharacterRig.findById(roles[backCount + i])
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - frontH * 0.44f, frontH,
                t + i * 0.6f, beat * 0.08f, CharacterExpression.EXPLAINING,
                isWalking = false, isSpeaking = false, pose = CharacterPose.SITTING
            )
        }
    }

    /**
     * Family & Village Salish / পারিবারিক গল্প ও গ্রাম্য সালিশ Template:
     * Arbitrator/Matobbor in center with EXACT count of family/villagers gathered around!
     */
    private fun drawFamilySalishCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width(); val zh = zone.height()
        paint.color = 0xFFB45309.toInt()
        canvas.drawRoundRect(RectF(zone.left + zw * 0.06f, zone.bottom - zh * 0.16f, zone.right - zw * 0.06f, zone.bottom - 6f), 14f, 14f, paint)
        val count = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 6).coerceIn(4, 12)
        val cast = CastDirector.resolveRenderRolePool(slide, count)
        val centerH = (zh * 0.56f).coerceAtLeast(78f)
        val sideH = (zh * 0.60f).coerceAtLeast(82f)
        val isMediator = CastDirector.shouldStretchArmsMediator(slide.text, count)
        val isPointing = CastDirector.shouldPointAccuse(slide.text, slide.characterExpression)

        // Center arbitrator/elder
        drawActor(
            canvas, FullBodyCharacterRig.findById(cast[0]), zone.centerX(), zone.bottom - centerH * 0.66f, centerH,
            t, beat, slide.characterExpression, facingLeft = false, isSpeaking = true,
            armsOutstretched = isMediator, pointingArm = isPointing && !isMediator
        )
        // Split remaining EXACT cast symmetrically left & right
        val others = cast.drop(1)
        val leftGroup = others.filterIndexed { idx, _ -> idx % 2 == 0 }
        val rightGroup = others.filterIndexed { idx, _ -> idx % 2 == 1 }
        leftGroup.forEachIndexed { idx, id ->
            val frac = if (leftGroup.size == 1) 0.5f else idx.toFloat() / (leftGroup.size - 1)
            val lx = zone.left + zw * (0.10f + frac * 0.25f)
            drawActor(
                canvas, FullBodyCharacterRig.findById(id), lx, zone.bottom - sideH * (0.48f + (idx % 2) * 0.09f), sideH,
                t + idx * 0.4f, beat * 0.14f,
                if (idx == 0) CharacterExpression.SERIOUS else CharacterExpression.SAD_CRYING,
                facingLeft = false, isSpeaking = false
            )
        }
        rightGroup.forEachIndexed { idx, id ->
            val frac = if (rightGroup.size == 1) 0.5f else idx.toFloat() / (rightGroup.size - 1)
            val rx = zone.right - zw * (0.10f + frac * 0.25f)
            drawActor(
                canvas, FullBodyCharacterRig.findById(id), rx, zone.bottom - sideH * (0.48f + (idx % 2) * 0.09f), sideH,
                t + idx * 0.5f + 0.6f, beat * 0.14f,
                if (idx == 0) CharacterExpression.ANGRY_WARNING else CharacterExpression.EXPLAINING,
                facingLeft = true, isSpeaking = false
            )
        }
    }

    private fun drawPoliticalRallyCrowd(
        canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float
    ) {
        val zw = zone.width()
        val zh = zone.height()

        val bannerColors = intArrayOf(0xFF006A4E.toInt(), 0xFFF42A41.toInt(), 0xFFFACC15.toInt(), 0xFF0EA5E9.toInt())
        val bxStep = zw / 7f
        for (i in 0..6) {
            val bx = zone.left + i * bxStep
            val sway = sin(t * 3.5f + i) * 5f
            paint.color = bannerColors[i % bannerColors.size]
            path.reset()
            path.moveTo(bx, zone.top + 8f)
            path.lineTo(bx + bxStep, zone.top + 8f)
            path.lineTo(bx + bxStep * 0.5f + sway, zone.top + 34f)
            path.close()
            canvas.drawPath(path, paint)
        }

        val stageTop = zone.top + zh * 0.42f
        val stageBot = stageTop + zh * 0.14f
        paint.shader = LinearGradient(zone.left, stageTop, zone.left, stageBot, intArrayOf(0xFF991B1B.toInt(), 0xFF450A0A.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(zone.left + zw * 0.08f, stageTop, zone.right - zw * 0.08f, stageBot), 10f, 10f, paint)
        paint.shader = null
        paint.color = 0xFFFACC15.toInt()
        canvas.drawRect(zone.left + zw * 0.08f, stageTop, zone.right - zw * 0.08f, stageTop + 8f, paint)

        val totalCount = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 12).coerceIn(4, 14)
        val cast = CastDirector.resolveRenderRolePool(slide, totalCount)
        val leaderRole = FullBodyCharacterRig.findById(cast[0])
        val leaderH = (min(zw * 0.55f, zh * 0.42f)).coerceAtLeast(70f)
        drawActor(
            canvas, leaderRole, zone.centerX(), stageTop + 6f - leaderH * 0.36f, leaderH,
            t, beat, slide.characterExpression, facingLeft = false, isSpeaking = true, raisedGreetingHand = true
        )

        val podW = zw * 0.16f
        val podTop = stageTop - zh * 0.11f
        paint.color = 0xFF78350F.toInt()
        canvas.drawRoundRect(RectF(zone.centerX() - podW * 0.5f, podTop, zone.centerX() + podW * 0.5f, stageTop + 14f), 6f, 6f, paint)
        stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 3f
        canvas.drawLine(zone.centerX() - 8f, podTop, zone.centerX() - 14f, podTop - 16f, stroke)
        canvas.drawLine(zone.centerX() + 8f, podTop, zone.centerX() + 14f, podTop - 16f, stroke)

        val audience = cast.drop(1)
        val backCount = audience.size / 2
        val frontCount = audience.size - backCount
        val backH = (zh * 0.25f).coerceAtLeast(52f)
        for (i in 0 until backCount) {
            val frac = if (backCount <= 1) 0.5f else i.toFloat() / (backCount - 1)
            val fx = zone.left + zw * (0.10f + frac * 0.80f)
            val cheer = abs(sin(t * 5.2f + i * 1.1f)) * (4f + beat * 8f)
            val spec = FullBodyCharacterRig.findById(audience[i])
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - backH * 0.78f - cheer, backH,
                t + i * 0.4f, beat * 0.2f, CharacterExpression.HAPPY,
                isWalking = false, isSpeaking = false, raisedGreetingHand = (i % 2 == 0)
            )
        }
        val frontH = (zh * 0.30f).coerceAtLeast(62f)
        for (i in 0 until frontCount) {
            val frac = if (frontCount <= 1) 0.5f else i.toFloat() / (frontCount - 1)
            val fx = zone.left + zw * (0.08f + frac * 0.84f)
            val cheer = abs(sin(t * 5.8f + i * 0.8f + 1f)) * (5f + beat * 10f)
            val spec = FullBodyCharacterRig.findById(audience[backCount + i])
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - frontH * 0.48f - cheer, frontH,
                t + i * 0.5f, beat * 0.25f, CharacterExpression.HAPPY,
                isWalking = false, isSpeaking = false, raisedGreetingHand = (i % 3 == 0)
            )
        }
    }

    private fun drawPollingQueue(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width(); val zh = zone.height()
        val deskTop = zone.top + zh * 0.42f
        val offH = (zh * 0.36f).coerceAtLeast(68f)
        val totalCount = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 9).coerceIn(4, 14)
        val cast = CastDirector.resolveRenderRolePool(slide, totalCount)
        val officer = FullBodyCharacterRig.findById(cast[0])
        drawActor(canvas, officer, zone.left + zw * 0.20f, deskTop - offH * 0.25f, offH, t, beat, slide.characterExpression, facingLeft = false, isSpeaking = true)
        paint.color = 0xFF1E3A8A.toInt()
        canvas.drawRoundRect(RectF(zone.left + zw * 0.06f, deskTop, zone.left + zw * 0.36f, deskTop + 26f), 6f, 6f, paint)

        val voters = cast.drop(1)
        val vH = (zh * 0.32f).coerceAtLeast(60f)
        val cols = if (voters.size <= 4) voters.size else 4
        for (i in voters.indices) {
            val row = i / cols
            val col = i % cols
            val vx = zone.left + zw * (0.30f + col * (0.58f / (cols - 1).coerceAtLeast(1)))
            val vy = if (row == 0) zone.bottom - vH * 0.86f else zone.bottom - vH * 0.48f
            val spec = FullBodyCharacterRig.findById(voters[i])
            drawActor(canvas, spec, vx, vy, vH, t + i * 0.3f, beat * 0.12f, CharacterExpression.EXPLAINING, facingLeft = true, isSpeaking = false)
        }
    }

    private fun drawMarketCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val count = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 8).coerceIn(4, 14)
        val roles = CastDirector.resolveRenderRolePool(slide, count)
        drawTwoRowCrowd(canvas, zone, roles, slide, t, beat)
    }

    private fun drawSchoolCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val count = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 8).coerceIn(4, 14)
        val roles = CastDirector.resolveRenderRolePool(slide, count)
        drawTwoRowCrowd(canvas, zone, roles, slide, t, beat)
    }

    private fun drawMosqueCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val count = CastDirector.resolveExactCastCount(slide, defaultCrowdCount = 8).coerceIn(4, 14)
        val roles = CastDirector.resolveRenderRolePool(slide, count)
        drawTwoRowCrowd(canvas, zone, roles, slide, t, beat)
    }

    private fun drawTwoRowCrowd(canvas: Canvas, zone: RectF, roles: List<String>, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width(); val zh = zone.height()
        val leadH = (zh * 0.38f).coerceAtLeast(68f)
        val lead = FullBodyCharacterRig.findById(roles[0])
        drawActor(canvas, lead, zone.centerX(), zone.top + zh * 0.28f, leadH, t, beat, slide.characterExpression, facingLeft = false, isSpeaking = true)

        val others = roles.drop(1)
        val backCount = others.size / 2
        val frontCount = others.size - backCount
        val backH = (zh * 0.27f).coerceAtLeast(52f)
        for (i in 0 until backCount) {
            val frac = if (backCount <= 1) 0.5f else i.toFloat() / (backCount - 1)
            val fx = zone.left + zw * (0.12f + frac * 0.76f)
            val spec = FullBodyCharacterRig.findById(others[i])
            drawActor(canvas, spec, fx, zone.bottom - backH * 0.80f, backH, t + i * 0.4f, beat * 0.14f, CharacterExpression.HAPPY, facingLeft = i >= backCount / 2, isSpeaking = false)
        }
        val frontH = (zh * 0.32f).coerceAtLeast(62f)
        for (i in 0 until frontCount) {
            val frac = if (frontCount <= 1) 0.5f else i.toFloat() / (frontCount - 1)
            val fx = zone.left + zw * (0.10f + frac * 0.80f)
            val spec = FullBodyCharacterRig.findById(others[backCount + i])
            drawActor(canvas, spec, fx, zone.bottom - frontH * 0.48f, frontH, t + i * 0.6f, beat * 0.18f, CharacterExpression.HAPPY, facingLeft = i >= frontCount / 2, isSpeaking = false)
        }
    }

    private fun drawActor(
        canvas: Canvas,
        spec: FullBodyCharacterRig.RoleSpec,
        cx: Float,
        cy: Float,
        height: Float,
        t: Float,
        beat: Float,
        expression: CharacterExpression,
        facingLeft: Boolean,
        isSpeaking: Boolean,
        raisedGreetingHand: Boolean = false,
        pointingArm: Boolean = false,
        handOnChest: Boolean = false,
        armsOutstretched: Boolean = false,
        laughingEyes: Boolean = false,
        showSweatDrop: Boolean = false,
        raisedProtestProp: String = "",
        carrySuitcase: Boolean = false
    ) {
        canvas.save()
        if (facingLeft) canvas.scale(-1f, 1f, cx, cy)
        FullBodyCharacterRig.drawFullBody(
            canvas = canvas,
            spec = spec,
            cx = cx,
            cy = cy,
            totalHeight = height,
            t = t,
            beat = beat,
            expression = expression,
            isWalking = false,
            isSpeaking = isSpeaking,
            raisedGreetingHand = raisedGreetingHand,
            pointingArm = pointingArm,
            handOnChest = handOnChest,
            armsOutstretched = armsOutstretched,
            laughingEyes = laughingEyes,
            showSweatDrop = showSweatDrop,
            raisedProtestProp = raisedProtestProp,
            carrySuitcase = carrySuitcase
        )
        canvas.restore()
    }
}
