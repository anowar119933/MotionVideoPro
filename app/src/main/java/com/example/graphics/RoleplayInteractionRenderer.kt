package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.MotionSlide
import com.example.data.PropsCatalog
import com.example.data.RoleplayCatalog.RoleplayPresetId
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * Section 10: Lifelike Character-to-Character Roleplay & Interaction Renderer.
 * Animates two actors directly on the open background scene (NO boxed frame!) with
 * expressive physical choreography, approaching/embracing/shaking/bowing motion,
 * props handoff arcs, whispering waves, floating hearts/blessings, and conflict sparks.
 */
object RoleplayInteractionRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val path = Path()
    private val rect = RectF()

    fun drawRoleplayScene(
        canvas: Canvas,
        stageZone: RectF,
        preset: RoleplayPresetId,
        slide: MotionSlide,
        tf: Typeface,
        t: Float,
        beat: Float,
        rimColor: Int = 0xFFFFE0B2.toInt()
    ) {
        val scriptGender = com.example.data.ScriptGenderGuard.detectGender("${slide.speakerLabel} ${slide.settingDetails} ${slide.text}")
        val rawLeft = slide.activeSpeaker.takeIf { it.isNotBlank() && it != "narrator" } ?: preset.defaultLeftRole
        val leftRoleId = com.example.data.ScriptGenderGuard.enforceRoleGender(rawLeft, scriptGender)
        val rawRight = slide.targetListener.takeIf { it.isNotBlank() && it != leftRoleId }
            ?: slide.secondaryCharacterRoleId.takeIf { it.isNotBlank() && it != leftRoleId }
            ?: preset.defaultRightRole
        val rightRoleId = com.example.data.ScriptGenderGuard.enforceRoleGender(rawRight, scriptGender, setOf(leftRoleId))

        val leftSpec = FullBodyCharacterRig.findById(leftRoleId)
        val rightSpec = FullBodyCharacterRig.findById(rightRoleId)

        val floorY = stageZone.bottom - 10f
        // BIG bold cinema-scale actors on the open background scene!
        val charH = min(stageZone.width() * 0.58f, stageZone.height() * 0.94f).coerceIn(116f, stageZone.height() * 0.98f)
        val cy = floorY - charH * 0.46f

        // Realistic speaker highlight: if a single explicit speaker is designated, keep focus on them;
        // otherwise gently alternate dialogue turns smoothly.
        val hasSingleSpeaker = !slide.isDialogue && (
            (slide.activeSpeaker.isNotBlank() && !slide.activeSpeaker.equals("narrator", ignoreCase = true)) ||
                (slide.speakerLabel.isNotBlank() && !slide.speakerLabel.lowercase().contains("narrator") && !slide.speakerLabel.contains("বর্ণনাকারী"))
            )
        val leftTurn = if (hasSingleSpeaker) true else ((t / 3.4f).toInt() % 2 == 0)

        // Dynamic actor separation matching physical interaction closeness!
        val pulse = 0.5f + 0.5f * sin(t * 2.4f)
        val baseGapRatio = when (preset) {
            RoleplayPresetId.KOLAKULI, RoleplayPresetId.EMOTIONAL_HUG -> 0.16f + (1f - pulse) * 0.04f
            RoleplayPresetId.WHISPERING, RoleplayPresetId.EAR_PULL, RoleplayPresetId.COLLAR_GRAB -> 0.24f
            RoleplayPresetId.HANDSHAKE, RoleplayPresetId.HOLD_HAND_STOP, RoleplayPresetId.COMFORTING_PAT,
            RoleplayPresetId.BLESSING_HEAD, RoleplayPresetId.HELP_ELDER_WALK, RoleplayPresetId.HELP_FALLEN_UP -> 0.28f
            RoleplayPresetId.SULKING_TURN -> 0.40f + pulse * 0.06f
            else -> 0.36f
        }
        val midX = stageZone.centerX()
        val halfGap = stageZone.width() * baseGapRatio * 0.5f
        val leftX = midX - halfGap
        val rightX = midX + halfGap

        // Resolve authentic poses & expressions per preset (respect explicit manual pose!)
        val (presetLeftPose, rightPose, leftExpr, rightExpr, leftLean, rightLean, rightFacingLeft) = resolveActing(preset, t)
        val leftPose = if (slide.isPoseManual) slide.pose else presetLeftPose

        // Grounded double contact shadows + grade-matched atmospheric rim lighting
        CinemaFilmLookEngine.drawActorGroundedShadowAndRim(
            canvas = canvas,
            cx = leftX,
            cy = cy,
            floorY = floorY,
            actorHeight = charH,
            rimColor = rimColor,
            isSpeaker = leftTurn
        )
        CinemaFilmLookEngine.drawActorGroundedShadowAndRim(
            canvas = canvas,
            cx = rightX,
            cy = cy,
            floorY = floorY,
            actorHeight = charH,
            rimColor = rimColor,
            isSpeaker = !leftTurn
        )

        // Active speaker spotlight focus beneath whoever is speaking right now
        SceneActingEffectsRenderer.drawActiveSpeakerSpotlight(
            canvas, if (leftTurn) leftX else rightX, floorY, charH, beat, t
        )

        // Draw LEFT actor
        val leftScale = if (leftTurn) 1.055f + (beat * 0.018f).coerceAtMost(0.03f) else 0.965f
        canvas.save()
        canvas.scale(leftScale, leftScale, leftX, floorY)
        if (leftLean != 0f) canvas.rotate(leftLean + if (leftTurn) 2.5f else -1f, leftX, floorY)
        FullBodyCharacterRig.drawFullBody(
            canvas = canvas,
            spec = leftSpec,
            cx = leftX,
            cy = cy,
            totalHeight = charH,
            t = t,
            beat = if (leftTurn) beat else beat * 0.16f,
            expression = leftExpr,
            isWalking = leftPose == CharacterPose.WALKING,
            isSpeaking = leftTurn,
            pose = leftPose,
            heldPropKey = preset.leftPropKey.ifBlank { slide.propKey }
        )
        canvas.restore()

        // Draw RIGHT actor
        val rightScale = if (!leftTurn) 1.055f + (beat * 0.018f).coerceAtMost(0.03f) else 0.965f
        canvas.save()
        canvas.scale(rightScale, rightScale, rightX, floorY)
        if (rightLean != 0f) canvas.rotate(rightLean + if (!leftTurn) -2.5f else 1f, rightX, floorY)
        if (rightFacingLeft) canvas.scale(-1f, 1f, rightX, cy)
        FullBodyCharacterRig.drawFullBody(
            canvas = canvas,
            spec = rightSpec,
            cx = rightX,
            cy = cy,
            totalHeight = charH,
            t = t + 0.7f,
            beat = if (!leftTurn) beat else beat * 0.16f,
            expression = rightExpr,
            isWalking = rightPose == CharacterPose.WALKING,
            isSpeaking = !leftTurn,
            pose = rightPose,
            heldPropKey = preset.rightPropKey
        )
        canvas.restore()

        // Animated interaction VFX between the two characters!
        drawInteractionVfx(canvas, midX, cy, charH, preset, tf, t)

        // Compact role + speaking/listening indicator badges so viewers clearly know who is speaking & doing what
        val tagSize = (charH * 0.066f).coerceIn(10.5f, 13.5f)
        p.typeface = tf
        p.isFakeBoldText = true
        p.textSize = tagSize
        p.textAlign = Paint.Align.CENTER
        val leftRoleName = leftSpec.displayLabel.substringAfter("(", "").substringBefore(")", "").substringBefore("/").ifBlank { leftSpec.displayLabel.substringBefore(" (") }.take(12)
        val rightRoleName = rightSpec.displayLabel.substringAfter("(", "").substringBefore(")", "").substringBefore("/").ifBlank { rightSpec.displayLabel.substringBefore(" (") }.take(12)
        val tagY = (floorY - charH * 1.00f).coerceAtLeast(stageZone.top + 38f)

        fun drawMiniActorTag(cx: Float, name: String, speaking: Boolean) {
            val status = if (speaking) "● বলছে" else "শুনছে"
            val label = "$name • $status"
            val w = (p.measureText(label) + tagSize * 1.5f).coerceAtMost(stageZone.width() * 0.45f)
            val h = tagSize * 1.6f
            val tx = cx.coerceIn(stageZone.left + w * 0.5f + 4f, stageZone.right - w * 0.5f - 4f)
            rect.set(tx - w * 0.5f, tagY, tx + w * 0.5f, tagY + h)
            p.color = if (speaking) Color.argb(232, 6, 48, 42) else Color.argb(198, 15, 23, 42)
            canvas.drawRoundRect(rect, h * 0.5f, h * 0.5f, p)
            sp.color = if (speaking) 0xFF10B981.toInt() else 0x8894A3B8.toInt()
            sp.strokeWidth = if (speaking) 1.8f else 1.0f
            canvas.drawRoundRect(rect, h * 0.5f, h * 0.5f, sp)
            p.color = if (speaking) 0xFF6EE7B7.toInt() else 0xFFCBD5E1.toInt()
            canvas.drawText(label, tx, rect.centerY() + tagSize * 0.34f, p)
        }
        drawMiniActorTag(leftX, leftRoleName, leftTurn)
        drawMiniActorTag(rightX, rightRoleName, !leftTurn)

        // Compact floating roleplay caption pill near top edge (zero heavy box trapping actors!)
        p.typeface = tf
        p.isFakeBoldText = true
        p.textSize = (charH * 0.088f).coerceIn(11f, 15f)
        val tw = p.measureText(preset.badgeText) + 24f
        val th = p.textSize * 1.75f
        val pillTop = stageZone.top + 8f
        val pillRect = RectF(midX - tw * 0.5f, pillTop, midX + tw * 0.5f, pillTop + th)
        p.color = Color.argb(205, 15, 23, 42)
        canvas.drawRoundRect(pillRect, th * 0.5f, th * 0.5f, p)
        sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 1.6f
        canvas.drawRoundRect(pillRect, th * 0.5f, th * 0.5f, sp)
        p.color = 0xFFFDE047.toInt()
        p.textAlign = Paint.Align.CENTER
        canvas.drawText(preset.badgeText, midX, pillRect.centerY() + p.textSize * 0.34f, p)
    }

    private data class ActingPlan(
        val leftPose: CharacterPose,
        val rightPose: CharacterPose,
        val leftExpr: CharacterExpression,
        val rightExpr: CharacterExpression,
        val leftLean: Float = 0f,
        val rightLean: Float = 0f,
        val rightFacingLeft: Boolean = true
    )

    private fun resolveActing(preset: RoleplayPresetId, t: Float): ActingPlan = when (preset) {
        RoleplayPresetId.BARGAINING -> ActingPlan(
            CharacterPose.STANDING, CharacterPose.STANDING,
            CharacterExpression.EXPLAINING, CharacterExpression.THINKING_CONFUSED,
            leftLean = sin(t * 4f) * 3f, rightLean = -sin(t * 3.5f) * 3f
        )
        RoleplayPresetId.HANDING_GOODS, RoleplayPresetId.GIVING_MONEY -> ActingPlan(
            CharacterPose.COUNTING_MONEY, CharacterPose.STANDING,
            CharacterExpression.HAPPY, CharacterExpression.HAPPY,
            leftLean = 6f, rightLean = -5f
        )
        RoleplayPresetId.WEIGHING_LEDGER -> ActingPlan(
            CharacterPose.WORKING_FARM, CharacterPose.STANDING,
            CharacterExpression.WORKING_ACTION, CharacterExpression.EXPLAINING
        )
        RoleplayPresetId.SERVING_TEA -> ActingPlan(
            CharacterPose.DRINKING_TEA, CharacterPose.SITTING,
            CharacterExpression.HAPPY, CharacterExpression.HAPPY,
            leftLean = 5f
        )
        RoleplayPresetId.HANDSHAKE -> ActingPlan(
            CharacterPose.STANDING, CharacterPose.STANDING,
            CharacterExpression.HAPPY, CharacterExpression.HAPPY,
            leftLean = 7f, rightLean = -7f
        )
        RoleplayPresetId.SALAM, RoleplayPresetId.NAMASKAR -> ActingPlan(
            CharacterPose.FOLDED_HANDS, CharacterPose.STANDING,
            CharacterExpression.HAPPY, CharacterExpression.COMFORTING_CARE,
            leftLean = 8f
        )
        RoleplayPresetId.WHISPERING -> ActingPlan(
            CharacterPose.STANDING, CharacterPose.STANDING,
            CharacterExpression.WHISPERING_PLOT, CharacterExpression.SHOCKED,
            leftLean = 12f, rightLean = -4f
        )
        RoleplayPresetId.KOLAKULI, RoleplayPresetId.EMOTIONAL_HUG -> ActingPlan(
            CharacterPose.STANDING, CharacterPose.STANDING,
            if (preset == RoleplayPresetId.EMOTIONAL_HUG) CharacterExpression.SAD_CRYING else CharacterExpression.HAPPY,
            CharacterExpression.COMFORTING_CARE,
            leftLean = 12f, rightLean = -12f
        )
        RoleplayPresetId.COMFORTING_PAT, RoleplayPresetId.BLESSING_HEAD -> ActingPlan(
            CharacterPose.STANDING, CharacterPose.SITTING_GROUND,
            CharacterExpression.COMFORTING_CARE, CharacterExpression.SAD_CRYING,
            leftLean = 10f
        )
        RoleplayPresetId.HOLD_HAND_STOP -> ActingPlan(
            CharacterPose.STANDING, CharacterPose.WALKING,
            CharacterExpression.SAD_CRYING, CharacterExpression.THINKING_CONFUSED,
            leftLean = 8f, rightFacingLeft = false
        )
        RoleplayPresetId.FOLDED_APOLOGY, RoleplayPresetId.EAR_HOLD_APOLOGY -> ActingPlan(
            CharacterPose.FOLDED_HANDS, CharacterPose.STANDING_ANGRY,
            CharacterExpression.SILENT_SUFFERING, CharacterExpression.ANGRY_WARNING,
            leftLean = 12f
        )
        RoleplayPresetId.KODOMBUSI, RoleplayPresetId.KNEELING_PLEA -> ActingPlan(
            CharacterPose.SITTING_GROUND, CharacterPose.STANDING,
            CharacterExpression.DUA_PRAYER, CharacterExpression.COMFORTING_CARE,
            leftLean = 22f
        )
        RoleplayPresetId.POINTING_SCOLD, RoleplayPresetId.EAR_PULL -> ActingPlan(
            CharacterPose.STANDING_ANGRY, CharacterPose.STANDING,
            CharacterExpression.ANGRY_WARNING, CharacterExpression.SAD_CRYING,
            leftLean = 8f, rightLean = 5f
        )
        RoleplayPresetId.MOCKING_TAUNT -> ActingPlan(
            CharacterPose.STANDING, CharacterPose.STANDING,
            CharacterExpression.HAPPY, CharacterExpression.SILENT_SUFFERING,
            leftLean = sin(t * 6f) * 4f
        )
        RoleplayPresetId.COLLAR_GRAB -> ActingPlan(
            CharacterPose.PUSHING, CharacterPose.STANDING,
            CharacterExpression.ANGRY_WARNING, CharacterExpression.SHOCKED,
            leftLean = 12f, rightLean = 10f
        )
        RoleplayPresetId.SULKING_TURN -> ActingPlan(
            CharacterPose.STORMING_OFF, CharacterPose.STANDING,
            CharacterExpression.ANGRY_WARNING, CharacterExpression.SAD_CRYING,
            rightFacingLeft = false
        )
        RoleplayPresetId.HELP_ELDER_WALK -> ActingPlan(
            CharacterPose.WALKING, CharacterPose.LIMPING,
            CharacterExpression.COMFORTING_CARE, CharacterExpression.HAPPY
        )
        RoleplayPresetId.HELP_FALLEN_UP -> ActingPlan(
            CharacterPose.STANDING, CharacterPose.FALLEN_DOWN,
            CharacterExpression.COMFORTING_CARE, CharacterExpression.SHOCKED,
            leftLean = 16f
        )
        RoleplayPresetId.GIVE_MEDICINE -> ActingPlan(
            CharacterPose.STANDING, CharacterPose.SLEEPING,
            CharacterExpression.COMFORTING_CARE, CharacterExpression.SAD_CRYING,
            leftLean = 10f
        )
        RoleplayPresetId.OFFER_SEAT -> ActingPlan(
            CharacterPose.STANDING, CharacterPose.WALKING,
            CharacterExpression.HAPPY, CharacterExpression.HAPPY
        )
        else -> ActingPlan(
            CharacterPose.STANDING, CharacterPose.STANDING,
            CharacterExpression.EXPLAINING, CharacterExpression.HAPPY
        )
    }

    private fun drawInteractionVfx(
        canvas: Canvas,
        midX: Float,
        cy: Float,
        charH: Float,
        preset: RoleplayPresetId,
        tf: Typeface,
        t: Float
    ) {
        when (preset) {
            RoleplayPresetId.KOLAKULI, RoleplayPresetId.EMOTIONAL_HUG, RoleplayPresetId.COMFORTING_PAT, RoleplayPresetId.BLESSING_HEAD -> {
                // Floating golden/pink hearts & blessing sparkles
                for (i in 0..2) {
                    val prog = (t * 0.8f + i * 0.33f) % 1f
                    val hx = midX + sin(t * 3f + i * 2f) * charH * 0.16f
                    val hy = cy - charH * (0.28f + prog * 0.34f)
                    p.color = Color.argb(((1f - prog) * 235).toInt(), 244, 63, 94)
                    drawMiniHeart(canvas, hx, hy, charH * 0.055f)
                }
            }
            RoleplayPresetId.GIVING_MONEY -> {
                // Flying Taka note traveling smoothly left -> right
                val prog = (t * 0.9f) % 1f
                val nx = midX + (prog - 0.5f) * charH * 0.44f
                val ny = cy - sin(prog * Math.PI).toFloat() * charH * 0.18f
                BangladeshTakaNotesRenderer.drawMiniNoteInHand(canvas, nx, ny, charH * 0.24f, 1000, t)
            }
            RoleplayPresetId.HANDING_GOODS -> {
                val prog = (t * 0.85f) % 1f
                val bx = midX + (prog - 0.5f) * charH * 0.42f
                val by = cy - sin(prog * Math.PI).toFloat() * charH * 0.15f
                PropsCatalog.findByKey("bazaar_bag")?.let {
                    PropsRenderer.drawProp(canvas, it, bx, by, charH * 0.22f, t)
                }
            }
            RoleplayPresetId.WHISPERING -> {
                sp.color = 0xCC38BDF8.toInt(); sp.strokeWidth = 3f
                for (i in 1..3) {
                    val r = charH * (0.04f + ((t * 1.6f + i * 0.3f) % 1f) * 0.12f)
                    canvas.drawArc(RectF(midX - r, cy - charH * 0.30f - r, midX + r, cy - charH * 0.30f + r), -45f, 90f, false, sp)
                }
            }
            RoleplayPresetId.POINTING_SCOLD, RoleplayPresetId.COLLAR_GRAB, RoleplayPresetId.EAR_PULL -> {
                // Animated red anger lightning sparks
                val pulse = 0.85f + 0.25f * sin(t * 14f)
                sp.color = 0xFFEF4444.toInt(); sp.strokeWidth = 3.5f
                val sy = cy - charH * 0.42f
                canvas.drawLine(midX - 10f * pulse, sy - 10f, midX + 6f, sy, sp)
                canvas.drawLine(midX + 6f, sy, midX - 4f, sy + 12f * pulse, sp)
            }
            RoleplayPresetId.HANDSHAKE -> {
                val glow = 0.7f + 0.3f * sin(t * 8f)
                p.color = Color.argb((glow * 140).toInt(), 250, 204, 21)
                canvas.drawCircle(midX, cy + charH * 0.04f, charH * 0.09f, p)
            }
            RoleplayPresetId.SALAM, RoleplayPresetId.NAMASKAR -> {
                val pulse = 0.8f + 0.2f * sin(t * 5f)
                sp.color = 0xFF10B981.toInt(); sp.strokeWidth = 2.5f
                canvas.drawCircle(midX, cy - charH * 0.30f, charH * 0.10f * pulse, sp)
            }
            else -> {}
        }
    }

    private fun drawMiniHeart(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        path.reset()
        path.moveTo(cx, cy + r * 0.9f)
        path.cubicTo(cx - r * 1.4f, cy, cx - r * 0.8f, cy - r * 1.2f, cx, cy - r * 0.35f)
        path.cubicTo(cx + r * 0.8f, cy - r * 1.2f, cx + r * 1.4f, cy, cx, cy + r * 0.9f)
        path.close()
        canvas.drawPath(path, p)
    }
}
