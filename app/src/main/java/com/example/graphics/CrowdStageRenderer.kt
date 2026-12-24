package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.example.data.CharacterExpression
import com.example.data.MotionSlide
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * Multi-Person Stage Renderer (3-Person Semi-Circle Group & 10-14+ Full-Body Crowd / Rally Mode).
 * Strictly clips and grounds every figure inside `zone` so text boxes are NEVER overlapped!
 */
internal object CrowdStageRenderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val rect = RectF()

    /**
     * 3-Person Group Scene arranged in a balanced semi-circle on the ground plane.
     * Rotates the active speaking character by slide progress while the other 2 react!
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

        val scriptGender = com.example.data.ScriptGenderGuard.detectGender("${slide.speakerLabel} ${slide.settingDetails} ${slide.text}")
        val roleA = FullBodyCharacterRig.findById(slide.characterRoleId)
        val roleBId = slide.secondaryCharacterRoleId.ifBlank {
            com.example.data.ScriptGenderGuard.sameGenderFallback(roleA.isFemale, setOf(roleA.id))
        }
        val roleB = FullBodyCharacterRig.findById(com.example.data.ScriptGenderGuard.enforceRoleGender(roleBId, scriptGender, setOf(roleA.id)))
        val roleCId = slide.tertiaryCharacterRoleId.ifBlank {
            com.example.data.ScriptGenderGuard.sameGenderFallback(roleA.isFemale, setOf(roleA.id, roleB.id))
        }
        val roleC = FullBodyCharacterRig.findById(com.example.data.ScriptGenderGuard.enforceRoleGender(roleCId, scriptGender, setOf(roleA.id, roleB.id)))

        val activeIdx = when {
            progress < 0.34f -> 0
            progress < 0.67f -> 1
            else -> 2
        }

        // Big expressive semi-circle characters filling 75–85% of the stage height!
        val centerH = (min(zone.width() * 0.82f, zone.height() * 0.78f)).coerceAtLeast(88f)
        val sideH = (min(zone.width() * 0.90f, zone.height() * 0.84f)).coerceAtLeast(94f)
        val backCy = zone.bottom - centerH * 0.52f - zone.height() * 0.04f
        val frontCy = zone.bottom - sideH * 0.48f

        // Ground shadow mat
        paint.color = Color.argb(60, 15, 23, 42)
        rect.set(zone.left + zone.width() * 0.06f, zone.bottom - 26f, zone.right - zone.width() * 0.06f, zone.bottom - 2f)
        canvas.drawOval(rect, paint)

        // Draw Center (Back) first for natural layering
        drawActor(
            canvas, roleC, zone.centerX(), backCy, centerH,
            t + 0.6f, if (activeIdx == 2) beat else beat * 0.14f,
            if (activeIdx == 2) slide.characterExpression else CharacterExpression.HAPPY,
            facingLeft = false, isSpeaking = activeIdx == 2
        )
        // Left actor facing RIGHT
        drawActor(
            canvas, roleA, zone.left + zone.width() * 0.24f, frontCy, sideH,
            t, if (activeIdx == 0) beat else beat * 0.14f,
            if (activeIdx == 0) slide.characterExpression else CharacterExpression.EXPLAINING,
            facingLeft = false, isSpeaking = activeIdx == 0
        )
        // Right actor facing LEFT
        drawActor(
            canvas, roleB, zone.right - zone.width() * 0.24f, frontCy, sideH,
            t + 1.2f, if (activeIdx == 1) beat else beat * 0.14f,
            if (activeIdx == 1) slide.characterExpression else CharacterExpression.HAPPY,
            facingLeft = true, isSpeaking = activeIdx == 1
        )

        canvas.restore()
    }

    /**
     * Crowd / Public Rally Mode rendering 10–14+ diverse full-body people!
     * Variants: "rally" (default), "polling", "bazaar", "school", "mosque".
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
     * Procession / মিছিল Template: marching crowd with overhead banner/festoon & chanting arms!
     */
    private fun drawProcessionCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width(); val zh = zone.height()
        // Marching banner across upper stage
        val bTop = zone.top + zh * 0.14f
        val bBot = bTop + zh * 0.13f
        val sway = sin(t * 4.5f) * 6f
        paint.color = 0xFFDC2626.toInt()
        canvas.drawRoundRect(RectF(zone.left + zw * 0.08f + sway, bTop, zone.right - zw * 0.08f + sway, bBot), 8f, 8f, paint)
        stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 3f
        canvas.drawRoundRect(RectF(zone.left + zw * 0.08f + sway, bTop, zone.right - zw * 0.08f + sway, bBot), 8f, 8f, stroke)
        // Banner poles
        stroke.color = 0xFF78350F.toInt(); stroke.strokeWidth = 4.5f
        canvas.drawLine(zone.left + zw * 0.14f + sway, bTop, zone.left + zw * 0.14f, zone.bottom - 12f, stroke)
        canvas.drawLine(zone.right - zw * 0.14f + sway, bTop, zone.right - zw * 0.14f, zone.bottom - 12f, stroke)

        val roles = listOf(
            "student_youth_leader", "political_worker", "youth", "voter", "worker",
            "political_worker", "brother_sister", "farmer", "student", "shopkeeper"
        )
        val backH = (zh * 0.42f).coerceAtLeast(62f)
        for (i in 0 until 5) {
            val fx = zone.left + zw * (0.14f + i * 0.18f)
            val spec = FullBodyCharacterRig.findById(roles[i])
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - backH * 0.72f, backH,
                t + i * 0.4f, beat * 0.25f, CharacterExpression.SPEECH_RALLY,
                isWalking = true, isSpeaking = i == 0, raisedGreetingHand = true
            )
        }
        val frontH = (zh * 0.50f).coerceAtLeast(74f)
        for (i in 0 until 5) {
            val fx = zone.left + zw * (0.11f + i * 0.195f)
            val spec = FullBodyCharacterRig.findById(roles[5 + i])
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - frontH * 0.48f, frontH,
                t + i * 0.5f, beat * 0.35f, CharacterExpression.ANGRY_WARNING,
                isWalking = true, isSpeaking = i == 2, raisedGreetingHand = (i % 2 == 0)
            )
        }
    }

    /**
     * Official Meeting / অফিসিয়াল মিটিং Template: 8-10 seated executives/officials around a long table.
     */
    private fun drawOfficialMeetingCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width(); val zh = zone.height()
        val backRow = listOf("ceo_md", "govt_officer", "bank_officer_lender", "magistrate", "office_manager")
        val frontRow = listOf("lawyer", "teacher", "businessman", "female_teacher", "staff_worker")
        val backH = (zh * 0.44f).coerceAtLeast(66f)
        val frontH = (zh * 0.48f).coerceAtLeast(72f)
        for (i in backRow.indices) {
            val fx = zone.left + zw * (0.14f + i * 0.18f)
            val spec = FullBodyCharacterRig.findById(if (i == 2 && slide.characterRoleId != "narrator") slide.characterRoleId else backRow[i])
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - backH * 0.78f, backH,
                t + i * 0.4f, if (i == 2) beat else beat * 0.1f,
                if (i == 2) slide.characterExpression else CharacterExpression.SERIOUS,
                isWalking = false, isSpeaking = i == 2, pose = com.example.data.CharacterPose.SITTING
            )
        }
        // Long conference table across the middle
        val tableTop = zone.bottom - zh * 0.36f
        paint.shader = LinearGradient(
            zone.left, tableTop, zone.left, tableTop + zh * 0.10f,
            intArrayOf(0xFF92400E.toInt(), 0xFF451A03.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(zone.left + zw * 0.05f, tableTop, zone.right - zw * 0.05f, tableTop + zh * 0.10f), 10f, 10f, paint)
        paint.shader = null
        // Front row participants seated facing the table
        for (i in frontRow.indices) {
            val fx = zone.left + zw * (0.12f + i * 0.19f)
            val spec = FullBodyCharacterRig.findById(frontRow[i])
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - frontH * 0.44f, frontH,
                t + i * 0.6f, beat * 0.08f, CharacterExpression.EXPLAINING,
                isWalking = false, isSpeaking = false, pose = com.example.data.CharacterPose.SITTING
            )
        }
    }

    /**
     * Family & Village Salish / পারিবারিক গল্প ও গ্রাম্য সালিশ Template:
     * Arbitrator/Matobbor seated in center with family/villagers gathered around!
     */
    private fun drawFamilySalishCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width(); val zh = zone.height()
        // Woven courtyard mat (পাটি)
        paint.color = 0xFFB45309.toInt()
        canvas.drawRoundRect(RectF(zone.left + zw * 0.06f, zone.bottom - zh * 0.16f, zone.right - zw * 0.06f, zone.bottom - 6f), 14f, 14f, paint)
        val cast = listOf(
            slide.characterRoleId.takeIf { it.isNotBlank() && it != "narrator" } ?: "village_matobbor",
            "father", "mother", "elder_son", "village_elder", "farmer", "neighbor_gossip"
        )
        val backH = (zh * 0.56f).coerceAtLeast(78f)
        val frontH = (zh * 0.64f).coerceAtLeast(86f)
        // Center arbitrator/elder on mat/chair
        drawActor(canvas, FullBodyCharacterRig.findById(cast[0]), zone.centerX(), zone.bottom - backH * 0.68f, backH, t, beat, slide.characterExpression, facingLeft = false, isSpeaking = true)
        // Left family side
        drawActor(canvas, FullBodyCharacterRig.findById(cast[1]), zone.left + zw * 0.18f, zone.bottom - frontH * 0.50f, frontH, t + 0.4f, beat * 0.15f, CharacterExpression.SERIOUS, facingLeft = false, isSpeaking = false)
        drawActor(canvas, FullBodyCharacterRig.findById(cast[2]), zone.left + zw * 0.34f, zone.bottom - backH * 0.56f, backH, t + 0.8f, beat * 0.12f, CharacterExpression.SAD_CRYING, facingLeft = false, isSpeaking = false)
        // Right village/family side
        drawActor(canvas, FullBodyCharacterRig.findById(cast[3]), zone.right - zw * 0.34f, zone.bottom - backH * 0.56f, backH, t + 1.0f, beat * 0.14f, CharacterExpression.ANGRY_WARNING, facingLeft = true, isSpeaking = false)
        drawActor(canvas, FullBodyCharacterRig.findById(cast[4]), zone.right - zw * 0.18f, zone.bottom - frontH * 0.50f, frontH, t + 1.3f, beat * 0.12f, CharacterExpression.EXPLAINING, facingLeft = true, isSpeaking = false)
    }

    private fun drawPoliticalRallyCrowd(
        canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float
    ) {
        val zw = zone.width()
        val zh = zone.height()

        // 1. Overhead festive hanging banner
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

        // 2. Elevated Speaker Stage / Dais + Red Carpet Banner
        val stageTop = zone.top + zh * 0.42f
        val stageBot = stageTop + zh * 0.14f
        paint.shader = LinearGradient(zone.left, stageTop, zone.left, stageBot, intArrayOf(0xFF991B1B.toInt(), 0xFF450A0A.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(zone.left + zw * 0.08f, stageTop, zone.right - zw * 0.08f, stageBot), 10f, 10f, paint)
        paint.shader = null
        paint.color = 0xFFFACC15.toInt()
        canvas.drawRect(zone.left + zw * 0.08f, stageTop, zone.right - zw * 0.08f, stageTop + 8f, paint)

        // 3. Leader / Speaker standing behind Podium (garland + Mujib koti + waving greeting hand!)
        val leaderRole = FullBodyCharacterRig.findById(
            if (slide.characterRoleId == "narrator") "politician" else slide.characterRoleId
        )
        val leaderH = (min(zw * 0.55f, zh * 0.42f)).coerceAtLeast(70f)
        drawActor(
            canvas, leaderRole, zone.centerX(), stageTop + 6f - leaderH * 0.36f, leaderH,
            t, beat, slide.characterExpression, facingLeft = false, isSpeaking = true, raisedGreetingHand = true
        )

        // Podium / Mic stand in front of leader
        val podW = zw * 0.16f
        val podTop = stageTop - zh * 0.11f
        paint.color = 0xFF78350F.toInt()
        canvas.drawRoundRect(RectF(zone.centerX() - podW * 0.5f, podTop, zone.centerX() + podW * 0.5f, stageTop + 14f), 6f, 6f, paint)
        stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 3f
        canvas.drawLine(zone.centerX() - 8f, podTop, zone.centerX() - 14f, podTop - 16f, stroke)
        canvas.drawLine(zone.centerX() + 8f, podTop, zone.centerX() + 14f, podTop - 16f, stroke)

        // 4. Multi-Layered Diverse Audience Crowd (12 Full-Body People waving flags/placards!)
        val crowdGender = com.example.data.ScriptGenderGuard.detectGender("${slide.speakerLabel} ${slide.settingDetails} ${slide.text}")
        val audiencePool = com.example.data.ScriptGenderGuard.filterRolePool(
            listOf(
                "voter", "political_worker", "farmer", "mother", "grandfather", "youth",
                "sister", "political_worker", "village_elder", "shopkeeper", "student", "worker"
            ),
            crowdGender
        )
        // Back Row (6 people)
        val backH = (zh * 0.25f).coerceAtLeast(52f)
        for (i in 0 until 6) {
            val fx = zone.left + zw * (0.10f + i * 0.16f)
            val cheer = abs(sin(t * 5.2f + i * 1.1f)) * (4f + beat * 8f)
            val spec = FullBodyCharacterRig.findById(audiencePool[i % audiencePool.size])
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - backH * 0.78f - cheer, backH,
                t + i * 0.4f, beat * 0.2f, CharacterExpression.HAPPY,
                isWalking = false, isSpeaking = false, raisedGreetingHand = (i % 2 == 0)
            )
        }
        // Front Row (6 people)
        val frontH = (zh * 0.30f).coerceAtLeast(62f)
        for (i in 0 until 6) {
            val fx = zone.left + zw * (0.08f + i * 0.168f)
            val cheer = abs(sin(t * 5.8f + i * 0.8f + 1f)) * (5f + beat * 10f)
            val spec = FullBodyCharacterRig.findById(audiencePool[(6 + i) % audiencePool.size])
            FullBodyCharacterRig.drawFullBody(
                canvas, spec, fx, zone.bottom - frontH * 0.48f - cheer, frontH,
                t + i * 0.5f, beat * 0.25f, CharacterExpression.HAPPY,
                isWalking = false, isSpeaking = false, raisedGreetingHand = (i % 3 == 0)
            )
        }
    }

    private fun drawPollingQueue(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width(); val zh = zone.height()
        // Polling officer behind ballot desk at front
        val deskTop = zone.top + zh * 0.42f
        val offH = (zh * 0.36f).coerceAtLeast(68f)
        val officer = FullBodyCharacterRig.findById("polling_officer")
        drawActor(canvas, officer, zone.left + zw * 0.20f, deskTop - offH * 0.25f, offH, t, beat, slide.characterExpression, facingLeft = false, isSpeaking = true)
        paint.color = 0xFF1E3A8A.toInt()
        canvas.drawRoundRect(RectF(zone.left + zw * 0.06f, deskTop, zone.left + zw * 0.36f, deskTop + 26f), 6f, 6f, paint)

        // Orderly queue of 8 diverse voters holding NID cards
        val queueGender = com.example.data.ScriptGenderGuard.detectGender("${slide.speakerLabel} ${slide.settingDetails} ${slide.text}")
        val queueRoles = com.example.data.ScriptGenderGuard.filterRolePool(
            listOf("voter", "mother", "grandfather", "youth", "sister", "farmer", "shopkeeper", "grandmother"),
            queueGender
        )
        val vH = (zh * 0.32f).coerceAtLeast(60f)
        for (i in 0 until 8) {
            val row = i / 4
            val col = i % 4
            val vx = zone.left + zw * (0.28f + col * 0.20f)
            val vy = if (row == 0) zone.bottom - vH * 0.86f else zone.bottom - vH * 0.48f
            val spec = FullBodyCharacterRig.findById(queueRoles[i % queueRoles.size])
            drawActor(canvas, spec, vx, vy, vH, t + i * 0.3f, beat * 0.12f, CharacterExpression.EXPLAINING, facingLeft = true, isSpeaking = false)
        }
    }

    private fun drawMarketCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val g = com.example.data.ScriptGenderGuard.detectGender("${slide.speakerLabel} ${slide.settingDetails} ${slide.text}")
        val roles = com.example.data.ScriptGenderGuard.filterRolePool(
            listOf("shopkeeper", "customer", "farmer", "mother", "sister", "worker", "peon", "youth", "voter", "father"), g
        )
        drawTwoRowCrowd(canvas, zone, roles, slide, t, beat)
    }

    private fun drawSchoolCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val g = com.example.data.ScriptGenderGuard.detectGender("${slide.speakerLabel} ${slide.settingDetails} ${slide.text}")
        val roles = com.example.data.ScriptGenderGuard.filterRolePool(
            listOf("teacher", "student", "student", "student", "student", "student", "student", "youth", "sister", "baby_child"), g
        )
        drawTwoRowCrowd(canvas, zone, roles, slide, t, beat)
    }

    private fun drawMosqueCrowd(canvas: Canvas, zone: RectF, slide: MotionSlide, t: Float, beat: Float) {
        val g = com.example.data.ScriptGenderGuard.detectGender("${slide.speakerLabel} ${slide.settingDetails} ${slide.text}")
        val roles = com.example.data.ScriptGenderGuard.filterRolePool(
            listOf("huzur_imam", "grandfather", "village_elder", "haji_pilgrim", "father", "huzur_imam", "youth", "student", "grandfather", "brother_sister"), g
        )
        drawTwoRowCrowd(canvas, zone, roles, slide, t, beat)
    }

    private fun drawTwoRowCrowd(canvas: Canvas, zone: RectF, roles: List<String>, slide: MotionSlide, t: Float, beat: Float) {
        val zw = zone.width(); val zh = zone.height()
        // Lead character in upper-center
        val leadH = (zh * 0.38f).coerceAtLeast(68f)
        val lead = FullBodyCharacterRig.findById(slide.characterRoleId)
        drawActor(canvas, lead, zone.centerX(), zone.top + zh * 0.28f, leadH, t, beat, slide.characterExpression, facingLeft = false, isSpeaking = true)

        val backH = (zh * 0.27f).coerceAtLeast(52f)
        for (i in 0 until 5) {
            val fx = zone.left + zw * (0.12f + i * 0.19f)
            val spec = FullBodyCharacterRig.findById(roles[i % roles.size])
            drawActor(canvas, spec, fx, zone.bottom - backH * 0.80f, backH, t + i * 0.4f, beat * 0.14f, CharacterExpression.HAPPY, facingLeft = i >= 3, isSpeaking = false)
        }
        val frontH = (zh * 0.32f).coerceAtLeast(62f)
        for (i in 0 until 5) {
            val fx = zone.left + zw * (0.10f + i * 0.20f)
            val spec = FullBodyCharacterRig.findById(roles[(5 + i) % roles.size])
            drawActor(canvas, spec, fx, zone.bottom - frontH * 0.48f, frontH, t + i * 0.6f, beat * 0.18f, CharacterExpression.HAPPY, facingLeft = i >= 3, isSpeaking = false)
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
        raisedGreetingHand: Boolean = false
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
            raisedGreetingHand = raisedGreetingHand
        )
        canvas.restore()
    }
}
