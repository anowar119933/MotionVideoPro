package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.CharacterScene
import com.example.data.CustomCharacterManager
import com.example.data.PropsCatalog
import com.example.data.PropsCatalog.PropAnchor
import com.example.graphics.CartoonCharacterFeatures.INK
import com.example.graphics.CartoonCharacterFeatures.drawCartoonFace
import com.example.graphics.CartoonCharacterFeatures.drawEars
import com.example.graphics.CartoonCharacterFeatures.drawFrontHairAndHeadgear
import com.example.graphics.CartoonCharacterFeatures.drawHeadBackLayer
import com.example.graphics.CartoonCharacterFeatures.drawOutlinedCircle
import com.example.graphics.CartoonCharacterFeatures.drawOutlinedOval
import com.example.graphics.CartoonCharacterFeatures.drawOutlinedPath
import com.example.graphics.CartoonCharacterFeatures.drawOutlinedProp
import com.example.graphics.CartoonCharacterFeatures.drawOutlinedRoundRect
import com.example.graphics.CartoonCharacterFeatures.hairStyleFor
import com.example.graphics.CartoonCharacterFeatures.inkPaint
import com.example.graphics.CartoonCharacterFeatures.lighten
import com.example.graphics.CartoonCharacterFeatures.resolveSkinColor
import kotlin.math.abs
import kotlin.math.sin

/**
 * Complete FULL-BODY 2D flat-vector Bangladeshi cartoon character rig.
 * Features crisp dark-ink outlines, rounded-capsule articulated shoulders/sleeves,
 * two-tone short-sleeve arms with round mitten hands, plaid lungis, checkered gamchas,
 * buttoned shirts/panjabis, Mujib koti vests, modest hijabs/sarees, expressive white-sclera
 * eyes, living blinking/lip-sync, and 100% preserved roles, moods, poses, and props.
 */
object FullBodyCharacterRig {

    enum class Headgear {
        NONE, TUPI, POLICE_CAP, ARMY_HELMET, FIRE_HELMET, HIJAB, SAREE_PALLU,
        GRAD_CAP, HARD_HAT, GAMCHA_HEAD, CROWN, DOCTOR_MIRROR, PILOT_CAP,
        CHEF_HAT, HEADSET, SPORT_BAND,
        WHITE_CAP, BERET_RED_GREEN, TURBAN, BANDANA_BLACK, BANDANA_PARTY,
        MATAL_HAT, MASK_BLACK, VEIL_GHOMTA, SURGICAL_MASK
    }

    enum class PropType {
        NONE, STETHOSCOPE, BOOK_BAG, MIC, LAPTOP, GAVEL, SHIELD, WRENCH, OAR,
        PLOUGH, CRICKET_BAT, FOOTBALL, MONEY_BAG, FLAG_STAFF, BASKET, CAMERA,
        PHONE, BEGGAR_BOWL, TROPHY, SWORD_STAFF, BRIEFCASE, MEDICAL_KIT,
        WALKING_STICK, WALKIE_TALKIE, RIFLE, WATER_HOSE, MAGNIFYING_GLASS,
        KEYS_BUNCH, TASBIH_KITAB, GARLAND_FLOWER, NID_CARD, CLIPBOARD_FILE,
        BANNER_PLACARD, TEA_CUP, BROOM, GUITAR, SCISSORS_COMB, TEST_TUBE,
        FIRST_AID, BALLOT_STAMP, STEERING_WHEEL, RED_GREEN_FLAG, RELIEF_PACK,
        CASH_BUNDLE, CANVAS_SACK,
        LEDGER_BOOK, EMPTY_WALLET, PROPERTY_DEED, MEDICINE_PRESCRIPTION,
        SUITCASE_LUGGAGE, TASBIH_BEADS, SERVING_TRAY, VIDEO_CALL_PHONE,
        LOSS_CHART, PROFIT_ROCKET, LOAN_FILE, DELIVERY_PARCEL
    }

    enum class OutfitType {
        SHIRT_PANT, PANJABI_PAJAMA, SAREE, SALWAR_KAMEEZ, UNIFORM,
        SUIT_TIE, LUNGI_GAMCHA, COAT_LAB, ROBE_COURT, JERSEY_SPORT,
        ROYAL_ROBE, WORKER_VEST, SWADDLE_BABY
    }

    data class RoleSpec(
        val id: String,
        val displayLabel: String,
        val keywords: List<String>,
        val topHex: Int,
        val bottomHex: Int,
        val accentHex: Int,
        val skinHex: Int = 0xFFD9A077.toInt(),
        val hairHex: Int = 0xFF1E293B.toInt(),
        val shoeHex: Int = 0xFF0F172A.toInt(),
        val outfit: OutfitType = OutfitType.SHIRT_PANT,
        val headgear: Headgear = Headgear.NONE,
        val prop: PropType = PropType.NONE,
        val glasses: Boolean = false,
        val beard: Boolean = false,
        val heightScale: Float = 1.0f,
        val fallbackScene: CharacterScene = CharacterScene.MODERN_EXPLAINER_MAN,
        val hasBindi: Boolean = false,
        val hasBangles: Boolean = false,
        val hasMujibKoti: Boolean = false,
        val hasGarland: Boolean = false,
        val hasShawl: Boolean = false,
        val hasSunglasses: Boolean = false,
        val hasMoustache: Boolean = false,
        val hasBandage: Boolean = false,
        val badgeText: String = "",
        val isFemale: Boolean = false
    )

    val ROLES: List<RoleSpec> get() = CharacterRolesCatalog.ALL_ROLES

    fun findById(id: String): RoleSpec =
        ROLES.firstOrNull { it.id == id } ?: ROLES.firstOrNull { it.id == "narrator" } ?: ROLES.last()

    fun matchRoleFromText(lowerText: String): RoleSpec? = matchAllRolesFromText(lowerText).firstOrNull()

    fun matchAllRolesFromText(lowerText: String): List<RoleSpec> {
        return ROLES.filter { spec ->
            spec.id != "narrator" && spec.keywords.any { kw ->
                com.example.data.BengaliKeywordMatcher.containsSmartWord(lowerText, kw)
            }
        }.sortedByDescending { spec ->
            spec.keywords.filter { com.example.data.BengaliKeywordMatcher.containsSmartWord(lowerText, it) }
                .maxOfOrNull { it.length } ?: 0
        }
    }

    fun defaultRoleForScene(scene: CharacterScene): RoleSpec = when (scene) {
        CharacterScene.DOCTOR -> findById("doctor")
        CharacterScene.TEACHER -> findById("teacher")
        CharacterScene.POLITICIAN_LEADER -> findById("politician")
        CharacterScene.POLICE_OFFICER -> findById("police")
        CharacterScene.BUSINESSMAN -> findById("businessman")
        CharacterScene.STUDENT_YOUTH -> findById("student")
        CharacterScene.FARMER_VILLAGER -> findById("farmer")
        CharacterScene.VILLAGE_PANJABI_MAN -> findById("huzur_imam")
        CharacterScene.ELDERLY_SAREE_WOMAN -> findById("mother")
        CharacterScene.CUSTOMER_CARE_AGENT -> findById("customer_care")
        CharacterScene.BOY_GIRL -> findById("baby_child")
        CharacterScene.FATHER_MOTHER -> findById("father")
        CharacterScene.VILLAGE_CHECK_SHIRT_MEN -> findById("worker")
        else -> findById("narrator")
    }

    fun drawFullBody(
        canvas: Canvas,
        spec: RoleSpec,
        cx: Float,
        cy: Float,
        totalHeight: Float,
        t: Float,
        beat: Float,
        expression: CharacterExpression,
        isWalking: Boolean,
        isSpeaking: Boolean = true,
        raisedGreetingHand: Boolean = false,
        pose: CharacterPose = if (isWalking) CharacterPose.WALKING else CharacterPose.STANDING,
        onPhoneCall: Boolean = false,
        heldPropKey: String = "",
        pointingArm: Boolean = false,
        handOnChest: Boolean = false,
        armsOutstretched: Boolean = false,
        laughingEyes: Boolean = false,
        showSweatDrop: Boolean = false,
        raisedProtestProp: String = "",
        carrySuitcase: Boolean = false
    ) {
        val attachedProp = PropsCatalog.findByKey(heldPropKey)
        val effectivePose = if (pose == CharacterPose.STANDING && isWalking) CharacterPose.WALKING else pose
        val walking = effectivePose == CharacterPose.WALKING ||
            effectivePose == CharacterPose.RUNNING ||
            effectivePose == CharacterPose.LIMPING ||
            effectivePose == CharacterPose.STORMING_OFF ||
            effectivePose == CharacterPose.CHASING_STICK
        val sitting = effectivePose == CharacterPose.SITTING || effectivePose == CharacterPose.SITTING_GROUND
        val sittingOnGround = effectivePose == CharacterPose.SITTING_GROUND
        val fallenDown = effectivePose == CharacterPose.FALLEN_DOWN
        val phonePose = onPhoneCall || effectivePose == CharacterPose.PHONE_CALL
        val h = totalHeight * spec.heightScale
        val outlineW = (h * 0.0085f).coerceIn(1.5f, 4.0f)
        val ink = inkPaint(outlineW)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val rect = RectF()
        val path = Path()
        val skinColor = resolveSkinColor(spec)
        val hairStyle = hairStyleFor(spec)

        val walkSpeed = when (effectivePose) {
            CharacterPose.RUNNING -> 12.5f
            CharacterPose.STORMING_OFF, CharacterPose.CHASING_STICK -> 10.5f
            CharacterPose.LIMPING -> 4.6f
            CharacterPose.WALKING -> 7.5f
            else -> 2.2f
        }
        val stride = when {
            effectivePose == CharacterPose.LIMPING -> (sin(t * walkSpeed) * 0.72f + 0.18f)
            walking -> sin(t * walkSpeed)
            else -> 0f
        }
        val sitDropY = when {
            fallenDown -> h * 0.24f
            effectivePose == CharacterPose.SLEEPING -> h * 0.26f
            sittingOnGround -> h * 0.20f
            sitting -> h * 0.12f
            else -> 0f
        }
        val bobY = when {
            fallenDown -> sin(t * 2.0f) * h * 0.004f
            effectivePose == CharacterPose.SLEEPING -> sin(t * 1.4f) * h * 0.007f
            effectivePose == CharacterPose.RUNNING -> -abs(stride) * h * 0.045f
            effectivePose == CharacterPose.LIMPING -> -abs(sin(t * walkSpeed)).coerceAtLeast(0f) * h * 0.036f
            walking -> -abs(stride) * h * 0.026f
            effectivePose == CharacterPose.STANDING_ANGRY -> sin(t * 14f) * h * 0.006f
            effectivePose == CharacterPose.COOKING -> sin(t * 4.2f) * h * 0.008f
            effectivePose == CharacterPose.WORKING_FARM -> sin(t * 5.2f) * h * 0.015f
            sitting -> sin(t * 1.8f) * h * 0.004f
            else -> sin(t * 2.4f) * h * 0.008f
        }
        val walkShiftX = when (effectivePose) {
            CharacterPose.RUNNING -> sin(t * 2.2f) * h * 0.07f
            CharacterPose.STORMING_OFF -> sin(t * 1.8f) * h * 0.06f
            CharacterPose.LIMPING -> sin(t * 1.0f) * h * 0.03f
            CharacterPose.WALKING, CharacterPose.CHASING_STICK -> sin(t * 1.3f) * h * 0.052f
            else -> 0f
        }
        val emphasisLean = when {
            fallenDown -> -82f
            effectivePose == CharacterPose.SLEEPING -> -78f
            effectivePose == CharacterPose.RUNNING -> 12f
            effectivePose == CharacterPose.STORMING_OFF -> 8f
            effectivePose == CharacterPose.PUSHING -> 10f + sin(t * 5f) * 3f
            effectivePose == CharacterPose.PUNCHING -> 9f + sin(t * 8f) * 4f
            effectivePose == CharacterPose.SLAPPING -> 6f + sin(t * 9f) * 4f
            effectivePose == CharacterPose.LIMPING -> 9f + sin(t * walkSpeed) * 5f
            effectivePose == CharacterPose.STANDING_ANGRY -> sin(t * 12f) * 3.5f
            effectivePose == CharacterPose.COOKING -> 5f + sin(t * 3.6f) * 2.5f
            effectivePose == CharacterPose.WORKING_FARM -> 10f + sin(t * 4.8f) * 6f
            effectivePose == CharacterPose.READING -> 5f
            effectivePose == CharacterPose.PRAYING -> 4f + sin(t * 1.6f) * 1.8f
            effectivePose == CharacterPose.FOLDED_HANDS -> 6f + sin(t * 2f) * 1.5f
            isSpeaking && !walking -> sin(t * 3.0f) * 2.0f
            else -> 0f
        }

        // Subtle real-human chest breathing & idle weight-shift sway (never frozen/robotic!)
        val breathPhase = sin(t * 2.15f)
        val breathScaleY = if (effectivePose == CharacterPose.SLEEPING) 1f + sin(t * 1.4f) * 0.018f else 1f + breathPhase * 0.012f
        val weightShiftX = if (!walking && !sitting && !fallenDown) sin(t * 0.95f) * h * 0.010f else 0f

        canvas.save()
        canvas.translate(cx + walkShiftX + weightShiftX, cy + bobY + sitDropY)
        if (emphasisLean != 0f) {
            canvas.rotate(emphasisLean, 0f, h * 0.25f)
        }

        // Clean grounded oval contact shadow under feet
        val groundY = h * 0.46f
        paint.color = 0x3E1A1410
        canvas.drawOval(RectF(-h * 0.24f, groundY - h * 0.022f, h * 0.24f, groundY + h * 0.038f), paint)

        // Animated rural/street dust puffs under feet while walking or running
        if (walking && !fallenDown) {
            val puffSpeed = if (effectivePose == CharacterPose.RUNNING) 6.5f else 3.8f
            for (d in 0..1) {
                val dp = ((t * puffSpeed + d * 0.5f) % 1f)
                val puffX = (if (d == 0) -1f else 1f) * h * (0.08f + dp * 0.16f)
                val puffY = groundY + h * 0.004f - dp * h * 0.045f
                val puffR = h * (0.018f + dp * 0.028f)
                paint.color = Color.argb(((1f - dp) * 95).toInt(), 226, 212, 188)
                canvas.drawCircle(puffX, puffY, puffR, paint)
            }
        }

        // Optional user-imported transparent PNG character pose cutout (100% offline, identical in preview & MP4)
        val customBmp = CustomCharacterManager.getPoseBitmap(spec.id, effectivePose.key)
        if (customBmp != null && !customBmp.isRecycled) {
            val aspect = customBmp.width.toFloat() / customBmp.height.toFloat().coerceAtLeast(1f)
            val drawH = h * 0.96f
            val drawW = (drawH * aspect).coerceAtMost(h * 1.15f)
            val top = groundY - drawH
            canvas.save()
            canvas.scale(1f + breathPhase * 0.006f, breathScaleY, 0f, groundY)
            paint.isFilterBitmap = true
            canvas.drawBitmap(
                customBmp,
                Rect(0, 0, customBmp.width, customBmp.height),
                RectF(-drawW * 0.5f, top, drawW * 0.5f, groundY),
                paint
            )
            canvas.restore()
            canvas.restore()
            return
        }

        // Subtle warm speaking aura only for actively speaking lead character
        if (isSpeaking && beat > 0.16f) {
            paint.shader = RadialGradient(
                0f, -h * 0.04f, h * 0.48f,
                intArrayOf(0x38FFE600, Color.TRANSPARENT), null, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(0f, -h * 0.04f, h * 0.48f, paint)
            paint.shader = null
        }

        // Charming flat-vector cartoon proportions matching the 14 reference screenshots
        val headR = h * 0.125f
        val headCy = -h * 0.315f
        val neckTop = headCy + headR * 0.80f
        val shoulderY = -h * 0.135f
        val hipY = h * 0.145f
        val legLen = groundY - hipY
        val torsoW = h * 0.255f

        // Special Swaddled Newborn Baby in outlined soft kantha
        if (spec.outfit == OutfitType.SWADDLE_BABY) {
            drawOutlinedOval(canvas, RectF(-h * 0.20f, -h * 0.22f, h * 0.20f, groundY - h * 0.02f), spec.topHex, paint, ink)
            stroke.color = spec.accentHex; stroke.strokeWidth = h * 0.022f
            canvas.drawLine(-h * 0.15f, -h * 0.02f, h * 0.15f, h * 0.16f, stroke)
            canvas.drawLine(-h * 0.14f, h * 0.18f, h * 0.16f, h * 0.02f, stroke)
            drawOutlinedCircle(canvas, 0f, -h * 0.27f, headR * 1.12f, skinColor, paint, ink)
            drawCartoonFace(canvas, spec, headR * 1.05f, t, beat, expression, isSpeaking, paint, ink, stroke, path)
            canvas.restore()
            return
        }

        // Grounded chair / stool when sitting on a chair (or woven pati mat when sitting on ground/bed)
        if (sittingOnGround) {
            val matY = groundY - sitDropY + h * 0.02f
            drawOutlinedRoundRect(
                canvas,
                RectF(-torsoW * 0.92f, matY - h * 0.02f, torsoW * 0.92f, matY + h * 0.04f),
                8f, 8f, 0xFFB45309.toInt(), paint, ink
            )
        } else if (sitting) {
            val seatY = hipY + h * 0.02f
            val chairLeft = -torsoW * 0.62f
            val chairRight = torsoW * 0.56f
            val chairFloorY = groundY - sitDropY + h * 0.01f
            drawOutlinedRoundRect(canvas, RectF(chairLeft, shoulderY - h * 0.04f, chairLeft + h * 0.045f, seatY + h * 0.02f), 6f, 6f, 0xFF7C4A26.toInt(), paint, ink)
            drawOutlinedRoundRect(canvas, RectF(chairLeft + h * 0.02f, seatY, chairLeft + h * 0.06f, chairFloorY), 4f, 4f, 0xFF5D3418.toInt(), paint, ink)
            drawOutlinedRoundRect(canvas, RectF(chairRight - h * 0.06f, seatY, chairRight - h * 0.02f, chairFloorY), 4f, 4f, 0xFF5D3418.toInt(), paint, ink)
            drawOutlinedRoundRect(canvas, RectF(chairLeft - h * 0.02f, seatY - h * 0.022f, chairRight + h * 0.04f, seatY + h * 0.028f), 8f, 8f, 0xFF9A6136.toInt(), paint, ink)
        }

        // 1. TWO BOLD-OUTLINED LEGS & SHOES / BARE VILLAGER FEET
        val legW = h * 0.078f
        val leftLegAngle = if (walking) stride * 20f else 0f
        val rightLegAngle = if (walking) -stride * 20f else 0f
        val isBarefootVillager = spec.outfit == OutfitType.LUNGI_GAMCHA && !spec.id.contains("shop")

        fun drawShoe(xLeft: Float, yTop: Float, xRight: Float, yBot: Float) {
            if (isBarefootVillager) {
                // Cute rounded barefoot sandal foot with toe dots (exact ref #13 detail!)
                drawOutlinedOval(canvas, RectF(xLeft, yTop, xRight, yBot), skinColor, paint, ink)
                paint.color = INK
                val ty = yTop + (yBot - yTop) * 0.45f
                val step = (xRight - xLeft) * 0.19f
                for (i in 0..2) {
                    canvas.drawCircle(xLeft + (xRight - xLeft) * 0.28f + i * step, ty, (outlineW * 0.48f).coerceAtLeast(1f), paint)
                }
            } else {
                val sr = RectF(xLeft, yTop, xRight, yBot)
                val shoeC = if (spec.shoeHex == 0xFF0F172A.toInt()) 0xFF3E2C23.toInt() else spec.shoeHex
                drawOutlinedRoundRect(canvas, sr, h * 0.024f, h * 0.024f, shoeC, paint, ink)
                // Clean subtle highlight & sole strip matching ref #3!
                paint.color = 0x55FFFFFF
                canvas.drawOval(RectF(sr.left + sr.width() * 0.18f, sr.top + sr.height() * 0.18f, sr.right - sr.width() * 0.26f, sr.top + sr.height() * 0.44f), paint)
                stroke.color = 0xFFF1F5F9.toInt()
                stroke.strokeWidth = (outlineW * 0.65f).coerceAtLeast(1f)
                canvas.drawLine(sr.left + sr.width() * 0.12f, sr.bottom - outlineW * 0.9f, sr.right - sr.width() * 0.12f, sr.bottom - outlineW * 0.9f, stroke)
            }
        }

        fun drawLeg(offsetX: Float, angleDeg: Float, phaseShift: Float) {
            // 2-segment human-like articulated leg: Thigh -> Dynamic Knee Bend -> Shin -> Foot Tilt
            val thighLen = legLen * 0.50f
            val shinLen = legLen * 0.50f
            val walkCycle = sin(t * walkSpeed + phaseShift)
            val kneeBendDeg = when {
                effectivePose == CharacterPose.RUNNING -> (kotlin.math.max(0f, -walkCycle) * 52f) + 12f
                walking -> (kotlin.math.max(0f, -walkCycle) * 34f) + 4f
                else -> 0f
            }
            val footTiltDeg = if (walking) walkCycle * 12f else 0f

            canvas.save()
            canvas.translate(offsetX, hipY)
            canvas.rotate(angleDeg)
            val legColor = if (spec.outfit == OutfitType.SAREE || spec.outfit == OutfitType.ROYAL_ROBE) spec.topHex else spec.bottomHex
            // Upper thigh segment
            rect.set(-legW / 2f, -h * 0.01f, legW / 2f, thighLen + legW * 0.22f)
            drawOutlinedRoundRect(canvas, rect, legW * 0.34f, legW * 0.34f, legColor, paint, ink)

            // Knee pivot & lower shin segment
            canvas.translate(0f, thighLen)
            canvas.rotate(kneeBendDeg)
            rect.set(-legW * 0.46f, -legW * 0.20f, legW * 0.46f, shinLen - h * 0.022f)
            drawOutlinedRoundRect(canvas, rect, legW * 0.30f, legW * 0.30f, legColor, paint, ink)

            // Ankle pivot with heel-to-toe roll
            canvas.translate(0f, shinLen - h * 0.015f)
            canvas.rotate(footTiltDeg - kneeBendDeg * 0.45f)
            drawShoe(-legW * 0.62f, -h * 0.028f, legW * 0.90f, h * 0.024f)
            canvas.restore()
        }

        if (sitting) {
            val floorFootY = groundY - sitDropY
            val kneeX = torsoW * 0.42f
            val kneeY = hipY + h * 0.03f
            val legColor = if (spec.outfit == OutfitType.SAREE || spec.outfit == OutfitType.ROYAL_ROBE) spec.topHex else spec.bottomHex
            drawOutlinedRoundRect(canvas, RectF(-torsoW * 0.24f, hipY - legW * 0.42f, kneeX + legW * 0.45f, hipY + legW * 0.56f), legW * 0.36f, legW * 0.36f, legColor, paint, ink)
            drawOutlinedRoundRect(canvas, RectF(kneeX - legW * 0.85f, kneeY, kneeX - legW * 0.08f, floorFootY - h * 0.024f), legW * 0.28f, legW * 0.28f, legColor, paint, ink)
            drawOutlinedRoundRect(canvas, RectF(kneeX + legW * 0.02f, kneeY, kneeX + legW * 0.78f, floorFootY - h * 0.024f), legW * 0.28f, legW * 0.28f, legColor, paint, ink)
            drawShoe(kneeX - legW * 0.92f, floorFootY - h * 0.04f, kneeX - legW * 0.02f + h * 0.042f, floorFootY + h * 0.012f)
            drawShoe(kneeX - legW * 0.04f, floorFootY - h * 0.04f, kneeX + legW * 0.86f + h * 0.042f, floorFootY + h * 0.012f)
        } else if (spec.outfit != OutfitType.SAREE && spec.outfit != OutfitType.LUNGI_GAMCHA && spec.outfit != OutfitType.ROYAL_ROBE) {
            drawLeg(-torsoW * 0.24f, leftLegAngle, 0f)
            drawLeg(torsoW * 0.24f, rightLegAngle, Math.PI.toFloat())
        } else {
            // Bare ankles peek cleanly below lungi / saree hem with dynamic stride lift
            val ankleColor = if (spec.outfit == OutfitType.LUNGI_GAMCHA) skinColor else spec.bottomHex
            val leftLift = if (walking) kotlin.math.max(0f, stride) * h * 0.022f else 0f
            val rightLift = if (walking) kotlin.math.max(0f, -stride) * h * 0.022f else 0f
            if (spec.outfit == OutfitType.LUNGI_GAMCHA) {
                drawOutlinedRoundRect(canvas, RectF(-torsoW * 0.30f, groundY - h * 0.09f - leftLift, -torsoW * 0.14f, groundY - h * 0.02f - leftLift), 4f, 4f, ankleColor, paint, ink)
                drawOutlinedRoundRect(canvas, RectF(torsoW * 0.14f, groundY - h * 0.09f - rightLift, torsoW * 0.30f, groundY - h * 0.02f - rightLift), 4f, 4f, ankleColor, paint, ink)
            }
            drawShoe(-torsoW * 0.38f + stride * h * 0.045f, groundY - h * 0.040f - leftLift, -torsoW * 0.04f + stride * h * 0.045f, groundY + h * 0.010f - leftLift)
            drawShoe(torsoW * 0.04f - stride * h * 0.045f, groundY - h * 0.040f - rightLift, torsoW * 0.38f - stride * h * 0.045f, groundY + h * 0.010f - rightLift)
        }

        // Helper for iconic rounded-capsule articulated cartoon arms (signature look in ALL 14 refs!)
        val armLen = h * 0.235f
        val armW = h * 0.068f
        val isShortSleeve = spec.outfit == OutfitType.SHIRT_PANT || spec.outfit == OutfitType.JERSEY_SPORT ||
            (spec.outfit == OutfitType.LUNGI_GAMCHA && !spec.id.contains("elder"))

        fun drawCartoonArm(pivotX: Float, angleDeg: Float, isRightArm: Boolean) {
            // 2-segment human-like articulated arm: Upper Arm -> Dynamic Elbow Bend -> Forearm -> Expressive Hand
            val upperLen = armLen * 0.48f
            val foreLen = armLen * 0.48f
            val elbowSign = if (isRightArm) -1f else 1f
            val elbowBendDeg = when {
                phonePose && isRightArm -> elbowSign * 44f
                effectivePose == CharacterPose.EATING_RICE -> elbowSign * (36f + sin(t * 5.2f) * 24f)
                effectivePose == CharacterPose.DRINKING_TEA && isRightArm -> elbowSign * (42f + sin(t * 2.8f) * 18f)
                effectivePose == CharacterPose.FOLDED_HANDS || effectivePose == CharacterPose.PRAYING -> elbowSign * 40f
                effectivePose == CharacterPose.READING -> elbowSign * 38f
                effectivePose == CharacterPose.LAPTOP_USE -> elbowSign * (44f + sin(t * 7.5f) * 8f)
                effectivePose == CharacterPose.SELLING_SHOP -> elbowSign * (if (isRightArm) 30f + sin(t * 3.8f) * 10f else 18f)
                effectivePose == CharacterPose.FISHING_FEEDING -> elbowSign * (if (isRightArm) 34f + sin(t * 4.2f) * 16f else 16f)
                effectivePose == CharacterPose.LIVESTOCK_CARE -> elbowSign * (32f + sin(t * 3.4f) * 10f)
                effectivePose == CharacterPose.PACKING -> elbowSign * (42f + sin(t * 5.8f) * 12f)
                effectivePose == CharacterPose.COUNTING_MONEY -> elbowSign * (28f + sin(t * 5.6f) * 10f)
                effectivePose == CharacterPose.COOKING -> elbowSign * (26f + sin(t * 4.5f) * 16f)
                effectivePose == CharacterPose.RUNNING -> elbowSign * (46f + sin(t * walkSpeed) * 14f)
                walking -> elbowSign * (18f + abs(stride) * 14f)
                pointingArm && isRightArm -> elbowSign * 2f
                armsOutstretched -> elbowSign * 4f
                handOnChest && !isRightArm -> elbowSign * 82f
                raisedProtestProp.isNotBlank() && isRightArm -> elbowSign * 14f
                raisedGreetingHand && !isRightArm -> elbowSign * (22f + sin(t * 5.5f) * 16f)
                expression == CharacterExpression.SPEECH_RALLY || expression == CharacterExpression.ANGRY_WARNING ->
                    elbowSign * (24f + sin(t * 6.5f) * 12f)
                expression == CharacterExpression.CONFIDENT -> elbowSign * (18f + sin(t * 2.4f) * 5f)
                isSpeaking -> elbowSign * (20f + sin(t * 4.2f + if (isRightArm) 1.1f else 0f) * 14f)
                else -> elbowSign * (10f + sin(t * 1.9f) * 4f)
            }

            canvas.save()
            canvas.translate(pivotX, shoulderY + h * 0.022f - breathPhase * h * 0.008f)
            canvas.rotate(angleDeg)
            val sleeveC = spec.topHex

            // Upper arm capsule
            drawOutlinedRoundRect(
                canvas,
                RectF(-armW * 0.52f, -armW * 0.36f, armW * 0.52f, upperLen + armW * 0.24f),
                armW * 0.52f, armW * 0.50f, sleeveC, paint, ink
            )

            // Elbow pivot & forearm capsule
            canvas.translate(0f, upperLen)
            canvas.rotate(elbowBendDeg)
            val forearmColor = if (isShortSleeve) skinColor else sleeveC
            drawOutlinedRoundRect(
                canvas,
                RectF(-armW * 0.43f, -armW * 0.22f, armW * 0.43f, foreLen),
                armW * 0.43f, armW * 0.42f, forearmColor, paint, ink
            )

            if (spec.hasBangles) {
                drawOutlinedRoundRect(canvas, RectF(-armW * 0.48f, foreLen * 0.72f, armW * 0.48f, foreLen * 0.84f), 4f, 4f, 0xFFFACC15.toInt(), paint, ink)
            }

            val handY = foreLen + armW * 0.06f
            // Cute round mitten cartoon hand with bold ink outline (or pointing index finger!)
            if (pointingArm && isRightArm) {
                drawOutlinedRoundRect(
                    canvas,
                    RectF(-armW * 0.44f, handY - armW * 0.25f, armW * 0.44f, handY + armW * 0.50f),
                    armW * 0.34f, armW * 0.34f, skinColor, paint, ink
                )
                // Extended pointing index finger toward target!
                drawOutlinedRoundRect(
                    canvas,
                    RectF(-armW * 0.16f, handY + armW * 0.36f, armW * 0.16f, handY + armW * 1.25f),
                    armW * 0.16f, armW * 0.16f, skinColor, paint, ink
                )
            } else {
                drawOutlinedCircle(canvas, 0f, handY, armW * 0.55f, skinColor, paint, ink)
            }

            if (!isRightArm && expression == CharacterExpression.HAPPY && isSpeaking && !handOnChest) {
                // Happy Victory V-sign fingers
                val prevW = ink.strokeWidth
                ink.strokeWidth = armW * 0.30f
                canvas.drawLine(-armW * 0.14f, handY, -armW * 0.36f, handY + armW * 0.56f, ink)
                canvas.drawLine(armW * 0.14f, handY, armW * 0.36f, handY + armW * 0.56f, ink)
                stroke.color = skinColor
                stroke.strokeWidth = armW * 0.18f
                canvas.drawLine(-armW * 0.14f, handY, -armW * 0.36f, handY + armW * 0.56f, stroke)
                canvas.drawLine(armW * 0.14f, handY, armW * 0.36f, handY + armW * 0.56f, stroke)
                ink.strokeWidth = prevW
            }

            if (isRightArm) {
                when {
                    raisedProtestProp == "broom" -> {
                        // Raised traditional yellow grass broom (ঝাড়ু) for protest crowd (ref #1!)
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.015f, handY - h * 0.04f, h * 0.015f, handY + h * 0.24f), 4f, 4f, 0xFFDC2626.toInt(), paint, ink)
                        path.reset()
                        path.moveTo(-h * 0.022f, handY + h * 0.20f)
                        path.lineTo(h * 0.022f, handY + h * 0.20f)
                        path.lineTo(h * 0.070f, handY + h * 0.39f)
                        path.lineTo(-h * 0.070f, handY + h * 0.39f)
                        path.close()
                        drawOutlinedPath(canvas, path, 0xFFEAB308.toInt(), paint, ink)
                        stroke.color = 0xFF92400E.toInt()
                        stroke.strokeWidth = (outlineW * 0.65f).coerceAtLeast(1.1f)
                        for (b in -2..2) {
                            canvas.drawLine(b * h * 0.008f, handY + h * 0.21f, b * h * 0.024f, handY + h * 0.38f, stroke)
                        }
                    }
                    raisedProtestProp == "stick" -> {
                        // Raised bamboo stick (লাঠি) for protest crowd (ref #1!)
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.017f, handY - h * 0.04f, h * 0.017f, handY + h * 0.36f), 4f, 4f, 0xFF92400E.toInt(), paint, ink)
                    }
                    carrySuitcase -> {
                        // Blue travel suitcase with brass lock & handle (ref #2!)
                        val sw = h * 0.14f
                        val sh = h * 0.11f
                        stroke.color = 0xFF1B1410.toInt()
                        stroke.strokeWidth = (h * 0.016f).coerceAtLeast(2.2f)
                        canvas.drawArc(RectF(-sw * 0.28f, handY - h * 0.01f, sw * 0.28f, handY + h * 0.055f), 180f, 180f, false, stroke)
                        val sr = RectF(-sw * 0.55f, handY + h * 0.032f, sw * 0.55f, handY + h * 0.032f + sh)
                        drawOutlinedRoundRect(canvas, sr, 6f, 6f, 0xFF1D4ED8.toInt(), paint, ink)
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.022f, sr.top + sh * 0.34f, h * 0.022f, sr.top + sh * 0.62f), 2f, 2f, 0xFFFACC15.toInt(), paint, ink)
                        paint.color = 0xFFD97706.toInt()
                        canvas.drawCircle(sr.left + 8f, sr.top + 8f, h * 0.014f, paint)
                        canvas.drawCircle(sr.right - 8f, sr.top + 8f, h * 0.014f, paint)
                    }
                    phonePose -> {
                        val ps = h * 0.095f
                        drawOutlinedRoundRect(canvas, RectF(-ps * 0.30f, handY - ps * 0.55f, ps * 0.30f, handY + ps * 0.45f), 8f, 8f, 0xFF1E293B.toInt(), paint, ink)
                        drawOutlinedRoundRect(canvas, RectF(-ps * 0.22f, handY - ps * 0.44f, ps * 0.22f, handY + ps * 0.32f), 5f, 5f, 0xFF93C5FD.toInt(), paint, ink)
                        val waveP = (t * 2.2f) % 1f
                        stroke.color = Color.argb(((1f - waveP) * 200).toInt(), 56, 189, 248)
                        stroke.strokeWidth = 2.8f
                        canvas.drawCircle(ps * 0.35f, handY - ps * 0.1f, ps * (0.28f + waveP * 0.52f), stroke)
                    }
                    effectivePose == CharacterPose.CHASING_STICK -> {
                        // Raised bamboo stick prop for dramatic chasing scenes
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.015f, handY - h * 0.02f, h * 0.015f, handY + h * 0.30f), 4f, 4f, 0xFF92400E.toInt(), paint, ink)
                    }
                    effectivePose == CharacterPose.DRINKING_TEA -> {
                        drawOutlinedProp(canvas, PropType.TEA_CUP, 0f, handY, h * 0.12f, paint, ink, stroke)
                        // Animated rising steam wisps above teacup
                        stroke.color = Color.argb(175, 255, 255, 255)
                        stroke.strokeWidth = (h * 0.008f).coerceAtLeast(1.5f)
                        val steamShift = (t * 26f) % (h * 0.09f)
                        for (s in -1..1) {
                            val sx = s * h * 0.018f + sin(t * 5f + s) * h * 0.008f
                            canvas.drawLine(sx, handY - h * 0.04f - steamShift * 0.4f, sx, handY - h * 0.085f - steamShift, stroke)
                        }
                    }
                    effectivePose == CharacterPose.EATING_RICE -> {
                        // Steaming plate of rice + curry held near mouth/chest with animated spoonful!
                        drawOutlinedOval(canvas, RectF(-h * 0.085f, handY - h * 0.022f, h * 0.085f, handY + h * 0.036f), Color.WHITE, paint, ink)
                        drawOutlinedOval(canvas, RectF(-h * 0.058f, handY - h * 0.046f, h * 0.058f, handY + h * 0.008f), 0xFFFEF3C7.toInt(), paint, ink)
                        // Curry / fish dot on rice
                        paint.color = 0xFFEA580C.toInt()
                        canvas.drawCircle(h * 0.018f, handY - h * 0.020f, h * 0.019f, paint)
                        paint.color = 0xFF16A34A.toInt()
                        canvas.drawCircle(-h * 0.022f, handY - h * 0.014f, h * 0.012f, paint)
                    }
                    effectivePose == CharacterPose.COOKING -> {
                        // Ladle stirring over steaming cooking pot
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.012f, handY - h * 0.01f, h * 0.012f, handY + h * 0.16f), 3f, 3f, 0xFF78350F.toInt(), paint, ink)
                        drawOutlinedOval(canvas, RectF(-h * 0.068f, handY + h * 0.08f, h * 0.068f, handY + h * 0.18f), 0xFF475569.toInt(), paint, ink)
                        stroke.color = Color.argb(180, 255, 255, 255)
                        stroke.strokeWidth = (h * 0.008f).coerceAtLeast(1.4f)
                        val steam = (t * 24f) % (h * 0.08f)
                        canvas.drawLine(-h * 0.02f, handY + h * 0.05f - steam, -h * 0.02f, handY - steam, stroke)
                        canvas.drawLine(h * 0.02f, handY + h * 0.04f - steam * 0.8f, h * 0.02f, handY - h * 0.01f - steam * 0.8f, stroke)
                    }
                    effectivePose == CharacterPose.READING -> {
                        // Open colorful Bengali book held right in front
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.095f, handY - h * 0.055f, 0f, handY + h * 0.045f), 4f, 4f, 0xFFF8FAFC.toInt(), paint, ink)
                        drawOutlinedRoundRect(canvas, RectF(0f, handY - h * 0.055f, h * 0.095f, handY + h * 0.045f), 4f, 4f, 0xFFFEF3C7.toInt(), paint, ink)
                        stroke.color = 0xFF0284C7.toInt()
                        stroke.strokeWidth = (h * 0.01f).coerceAtLeast(1.6f)
                        canvas.drawLine(-h * 0.075f, handY - h * 0.02f, -h * 0.02f, handY - h * 0.02f, stroke)
                        canvas.drawLine(h * 0.02f, handY - h * 0.02f, h * 0.075f, handY - h * 0.02f, stroke)
                        canvas.drawLine(h * 0.02f, handY + h * 0.01f, h * 0.075f, handY + h * 0.01f, stroke)
                    }
                    effectivePose == CharacterPose.WORKING_FARM -> {
                        // Wooden handle hoe / broom / tool swinging actively
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.014f, handY - h * 0.02f, h * 0.014f, handY + h * 0.25f), 4f, 4f, 0xFF92400E.toInt(), paint, ink)
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.055f, handY + h * 0.22f, h * 0.055f, handY + h * 0.27f), 3f, 3f, 0xFF64748B.toInt(), paint, ink)
                    }
                    effectivePose == CharacterPose.COUNTING_MONEY -> {
                        // Fanned real-looking Bangladesh Taka banknotes right in hand!
                        BangladeshTakaNotesRenderer.drawMiniNoteInHand(canvas, 0f, handY, h * 0.21f, 1000, t)
                    }
                    effectivePose == CharacterPose.LAPTOP_USE -> {
                        // Sleek open laptop with glowing screen
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.115f, handY - h * 0.088f, h * 0.115f, handY + h * 0.012f), 5f, 5f, 0xFF1E293B.toInt(), paint, ink)
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.098f, handY - h * 0.072f, h * 0.098f, handY - h * 0.002f), 3f, 3f, 0xFF38BDF8.toInt(), paint, ink)
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.130f, handY + h * 0.008f, h * 0.130f, handY + h * 0.032f), 3f, 3f, 0xFF64748B.toInt(), paint, ink)
                    }
                    effectivePose == CharacterPose.SELLING_SHOP -> {
                        // Friendly shopping bag / product parcel offered across counter
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.072f, handY - h * 0.045f, h * 0.072f, handY + h * 0.095f), 5f, 5f, 0xFF10B981.toInt(), paint, ink)
                        stroke.color = 0xFFFDE047.toInt()
                        stroke.strokeWidth = (h * 0.010f).coerceAtLeast(1.6f)
                        canvas.drawArc(RectF(-h * 0.036f, handY - h * 0.078f, h * 0.036f, handY - h * 0.020f), 180f, 180f, false, stroke)
                    }
                    effectivePose == CharacterPose.FISHING_FEEDING -> {
                        // Bamboo fishing rod / casting fish feed pellets
                        stroke.color = 0xFF92400E.toInt()
                        stroke.strokeWidth = (h * 0.013f).coerceAtLeast(2f)
                        canvas.drawLine(0f, handY + h * 0.02f, h * 0.22f, handY - h * 0.22f, stroke)
                        stroke.color = 0xFFBAE6FD.toInt()
                        stroke.strokeWidth = 1.4f
                        canvas.drawLine(h * 0.22f, handY - h * 0.22f, h * 0.24f, handY + h * 0.06f, stroke)
                        val dropP = (t * 2.4f) % 1f
                        paint.color = 0xFFF59E0B.toInt()
                        canvas.drawCircle(h * (0.06f + dropP * 0.08f), handY + dropP * h * 0.14f, h * 0.011f, paint)
                        canvas.drawCircle(h * (0.10f + dropP * 0.06f), handY + dropP * h * 0.18f, h * 0.009f, paint)
                    }
                    effectivePose == CharacterPose.LIVESTOCK_CARE -> {
                        // Lush green grass/fodder bundle for cattle & goats
                        drawOutlinedOval(canvas, RectF(-h * 0.082f, handY - h * 0.042f, h * 0.082f, handY + h * 0.048f), 0xFF16A34A.toInt(), paint, ink)
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.022f, handY - h * 0.040f, h * 0.022f, handY + h * 0.046f), 2f, 2f, 0xFFD97706.toInt(), paint, ink)
                    }
                    effectivePose == CharacterPose.PACKING -> {
                        // Sealed cardboard delivery box with yellow tape stripe
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.095f, handY - h * 0.055f, h * 0.095f, handY + h * 0.095f), 5f, 5f, 0xFFD97706.toInt(), paint, ink)
                        paint.color = 0xFFFEF08A.toInt()
                        canvas.drawRect(-h * 0.022f, handY - h * 0.055f, h * 0.022f, handY + h * 0.095f, paint)
                    }
                    attachedProp != null && attachedProp.anchor == PropAnchor.HAND_FRONT -> {
                        PropsRenderer.drawProp(canvas, attachedProp, 0f, handY, h * 0.22f, t)
                    }
                    else -> {
                        drawOutlinedProp(canvas, spec.prop, 0f, handY, h * 0.115f, paint, ink, stroke)
                    }
                }
            }
            canvas.restore()
        }

        // 2. LEFT ARTICULATED ARM
        val leftArmAngle = when {
            effectivePose == CharacterPose.FOLDED_HANDS || effectivePose == CharacterPose.PRAYING -> 124f + sin(t * 2.2f) * 3f
            effectivePose == CharacterPose.PUSHING -> 88f + sin(t * 6.5f) * 10f
            effectivePose == CharacterPose.PUNCHING -> 52f + sin(t * 8.5f) * 26f
            effectivePose == CharacterPose.SLAPPING -> 32f + sin(t * 10f) * 18f
            effectivePose == CharacterPose.STANDING_ANGRY -> 54f + sin(t * 9.5f) * 14f
            effectivePose == CharacterPose.DRINKING_TEA -> 18f + sin(t * 2.0f) * 3f
            effectivePose == CharacterPose.EATING_RICE -> 88f + sin(t * 5.2f) * 28f
            effectivePose == CharacterPose.COOKING -> 76f + sin(t * 4.5f) * 16f
            effectivePose == CharacterPose.READING -> 74f + sin(t * 1.8f) * 3f
            effectivePose == CharacterPose.WORKING_FARM -> 62f + sin(t * 5.8f) * 26f
            effectivePose == CharacterPose.COUNTING_MONEY -> 84f + sin(t * 6.4f) * 14f
            effectivePose == CharacterPose.LAPTOP_USE -> 78f + sin(t * 8.2f) * 6f
            effectivePose == CharacterPose.SELLING_SHOP -> 46f + sin(t * 3.0f) * 8f
            effectivePose == CharacterPose.FISHING_FEEDING -> 58f + sin(t * 4.2f) * 12f
            effectivePose == CharacterPose.LIVESTOCK_CARE -> 66f + sin(t * 3.4f) * 12f
            effectivePose == CharacterPose.PACKING -> 84f + sin(t * 5.4f) * 10f
            effectivePose == CharacterPose.SLEEPING -> 14f
            effectivePose == CharacterPose.RUNNING -> -stride * 38f
            armsOutstretched -> 82f + sin(t * 2.8f) * 4f
            handOnChest -> 24f + sin(t * 6.4f) * 5f
            raisedGreetingHand -> 136f + sin(t * 4.5f) * 12f
            expression == CharacterExpression.DUA_PRAYER -> 122f + sin(t * 1.8f) * 3f
            expression == CharacterExpression.WIPING_TEARS -> 146f + sin(t * 5.2f) * 8f
            expression == CharacterExpression.SILENT_SUFFERING -> 162f + sin(t * 2.0f) * 3f
            expression == CharacterExpression.BUSINESS_LOSS_DESPAIR -> 166f + sin(t * 2.8f) * 3f
            expression == CharacterExpression.BUSINESS_COMEBACK_IDEA -> 132f + sin(t * 4.5f) * 10f
            expression == CharacterExpression.BUSINESS_VICTORY_TRIUMPH -> 158f + sin(t * 5.4f) * 12f
            expression == CharacterExpression.COMFORTING_CARE -> 66f + sin(t * 2.6f) * 5f
            expression == CharacterExpression.WHISPERING_PLOT -> 138f + sin(t * 4.0f) * 4f
            expression == CharacterExpression.SPEECH_RALLY -> 148f + sin(t * 6.4f) * 16f
            expression == CharacterExpression.HAPPY -> 132f + sin(t * 5.0f) * 10f
            expression == CharacterExpression.SAD_CRYING -> 8f + sin(t * 2.0f) * 2f
            expression == CharacterExpression.ANGRY_WARNING -> if (spec.id == "quarrelsome_bouma") 38f else 56f + sin(t * 7.2f) * 14f
            expression == CharacterExpression.THINKING_CONFUSED -> 118f + sin(t * 2.2f) * 4f
            expression == CharacterExpression.WORKING_ACTION -> 42f + sin(t * 6.2f) * 20f
            walking -> -stride * 22f
            phonePose && isSpeaking -> 34f + sin(t * 4.8f) * 16f
            sitting && isSpeaking -> 28f + sin(t * 3.8f) * 12f
            sitting -> 20f + sin(t * 1.8f) * 3f
            isSpeaking -> 26f + sin(t * 3.8f) * 14f
            else -> 10f + sin(t * 1.8f) * 3f
        }
        drawCartoonArm(-torsoW * 0.48f, leftArmAngle, isRightArm = false)

        // Optional BACK-anchored prop (backpack, delivery bag, sack, etc.) drawn behind torso
        if (attachedProp != null && attachedProp.anchor == PropAnchor.BACK) {
            PropsRenderer.drawProp(canvas, attachedProp, -torsoW * 0.28f, shoulderY + h * 0.14f, h * 0.28f, t)
        }

        // 3. TORSO / FULL AUTHENTIC OUTLINED COSTUME (with natural breathing chest lift)
        canvas.save()
        canvas.scale(1f + breathPhase * 0.006f, breathScaleY, 0f, hipY)
        drawOutlinedTorso(canvas, spec, torsoW, shoulderY, hipY, groundY, h, outlineW, paint, ink, stroke, rect, path)
        canvas.restore()

        // Optional SHOULDER / WAIST / NECK_CHEST anchored props
        when (attachedProp?.anchor) {
            PropAnchor.SHOULDER -> {
                PropsRenderer.drawProp(canvas, attachedProp, -torsoW * 0.36f, shoulderY + h * 0.11f, h * 0.22f, t)
            }
            PropAnchor.WAIST -> {
                PropsRenderer.drawProp(canvas, attachedProp, -torsoW * 0.44f, hipY - h * 0.02f, h * 0.23f, t)
            }
            PropAnchor.NECK_CHEST -> {
                PropsRenderer.drawProp(canvas, attachedProp, 0f, shoulderY + h * 0.11f, h * 0.19f, t)
            }
            else -> Unit
        }

        // Shoulder shawl (grandfather, village elder, writer)
        if (spec.hasShawl) {
            drawOutlinedRoundRect(
                canvas,
                RectF(-torsoW * 0.48f, shoulderY - h * 0.006f, -torsoW * 0.14f, hipY + h * 0.08f),
                10f, 10f, 0xFF92562A.toInt(), paint, ink
            )
        }
        // Marigold / Rose Garland around neck
        if (spec.hasGarland) {
            stroke.color = 0xFFF97316.toInt()
            stroke.strokeWidth = h * 0.032f
            canvas.drawArc(RectF(-torsoW * 0.34f, shoulderY - h * 0.02f, torsoW * 0.34f, shoulderY + h * 0.20f), 0f, 180f, false, stroke)
            stroke.color = 0xFFFACC15.toInt()
            stroke.strokeWidth = h * 0.014f
            canvas.drawArc(RectF(-torsoW * 0.34f, shoulderY - h * 0.02f, torsoW * 0.34f, shoulderY + h * 0.20f), 0f, 180f, false, stroke)
        }
        // Chest Badge label ("DB", "RAB", "PRESS", etc.)
        if (spec.badgeText.isNotBlank()) {
            val bw = h * 0.135f
            val bh = h * 0.056f
            drawOutlinedRoundRect(
                canvas,
                RectF(-bw * 0.5f, shoulderY + h * 0.048f, bw * 0.5f, shoulderY + h * 0.048f + bh),
                5f, 5f, 0xFFFACC15.toInt(), paint, ink
            )
            paint.color = INK
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textSize = bh * 0.62f
            canvas.drawText(spec.badgeText, 0f, shoulderY + h * 0.048f + bh * 0.74f, paint)
        }

        // 4. NECK & HEAD
        drawOutlinedRoundRect(
            canvas,
            RectF(-h * 0.040f, neckTop - h * 0.026f, h * 0.040f, shoulderY + h * 0.024f),
            6f, 6f, skinColor, paint, ink
        )

        val nodTilt = when {
            expression == CharacterExpression.DUA_PRAYER -> 6f + sin(t * 1.4f) * 1.5f
            expression == CharacterExpression.SILENT_SUFFERING -> 16f + sin(t * 1.6f) * 2.0f
            expression == CharacterExpression.BUSINESS_LOSS_DESPAIR -> 20f + sin(t * 2.4f) * 2.5f
            expression == CharacterExpression.BUSINESS_COMEBACK_IDEA -> -4f + sin(t * 3.8f) * 3.0f
            expression == CharacterExpression.BUSINESS_VICTORY_TRIUMPH -> -6f + sin(t * 4.8f) * 3.5f
            expression == CharacterExpression.WIPING_TEARS -> 10f + sin(t * 3.6f) * 3.0f
            expression == CharacterExpression.WHISPERING_PLOT -> -9f + sin(t * 3.0f) * 2.5f
            expression == CharacterExpression.COMFORTING_CARE -> -5f + sin(t * 2.0f) * 2.0f
            !isSpeaking -> sin(t * 1.9f) * 3.0f
            expression == CharacterExpression.HAPPY -> sin(t * 4f) * 3.8f
            expression == CharacterExpression.SHOCKED -> sin(t * 10f) * 2.5f
            expression == CharacterExpression.SERIOUS -> 0f
            expression == CharacterExpression.SPEECH_RALLY -> sin(t * 5.6f) * 5.0f
            expression == CharacterExpression.SAD_CRYING -> 10f + sin(t * 2.2f) * 2.2f
            expression == CharacterExpression.ANGRY_WARNING -> sin(t * 8.2f) * 4.0f
            expression == CharacterExpression.THINKING_CONFUSED -> -8f + sin(t * 1.8f) * 2f
            expression == CharacterExpression.WORKING_ACTION -> 4f + sin(t * 5.0f) * 2.6f
            else -> sin(t * 2.6f) * 2.6f
        }
        canvas.save()
        canvas.translate(0f, headCy)
        canvas.rotate(nodTilt)

        drawHeadBackLayer(canvas, spec, headR, hairStyle, paint, ink, path)
        if (spec.headgear != Headgear.HIJAB && spec.headgear != Headgear.SAREE_PALLU && spec.headgear != Headgear.VEIL_GHOMTA) {
            drawEars(canvas, headR, skinColor, paint, ink)
        }
        // Charming 3D Pixar-style volumetric shaded oval face with crisp ink outline
        val faceOval = RectF(-headR * 0.92f, -headR * 0.98f, headR * 0.92f, headR * 0.98f)
        paint.shader = RadialGradient(
            -headR * 0.24f, -headR * 0.28f, headR * 1.38f,
            intArrayOf(lighten(skinColor, 1.18f), skinColor, darken(skinColor, 0.84f)),
            floatArrayOf(0f, 0.56f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawOval(faceOval, paint)
        paint.shader = null
        canvas.drawOval(faceOval, ink)
        // Soft glossy 3D forehead highlight & subtle semi-realistic lower-jaw rim shadow
        paint.color = 0x26FFFFFF
        canvas.drawOval(RectF(-headR * 0.46f, -headR * 0.72f, headR * 0.16f, -headR * 0.36f), paint)
        paint.color = 0x1F3B1F0F
        canvas.drawArc(RectF(-headR * 0.90f, -headR * 0.20f, headR * 0.90f, headR * 0.96f), 18f, 144f, false, paint)
        drawFrontHairAndHeadgear(canvas, spec, headR, hairStyle, paint, ink, stroke, path, t)

        // Optional patient head bandage
        if (spec.hasBandage) {
            drawOutlinedRoundRect(canvas, RectF(-headR * 0.94f, -headR * 0.66f, headR * 0.94f, -headR * 0.42f), 4f, 4f, Color.WHITE, paint, ink)
            paint.color = 0xFFEF4444.toInt()
            canvas.drawCircle(headR * 0.28f, -headR * 0.54f, headR * 0.11f, paint)
        }

        // Dizzy stars swirling gently above head when fallen down / floating Zzz when sleeping
        if (fallenDown) {
            for (s in 0..2) {
                val ang = t * 5.2f + s * 2.094f
                val sx = kotlin.math.cos(ang) * headR * 0.88f
                val sy = -headR * 1.28f + sin(ang) * headR * 0.22f
                drawOutlinedCircle(canvas, sx, sy, headR * 0.12f, 0xFFFACC15.toInt(), paint, ink)
            }
        } else if (effectivePose == CharacterPose.SLEEPING) {
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textAlign = Paint.Align.CENTER
            for (z in 0..2) {
                val prog = ((t * 0.9f + z * 0.33f) % 1f)
                paint.color = Color.argb(((1f - prog) * 235).toInt(), 224, 242, 254)
                paint.textSize = headR * (0.34f + prog * 0.34f)
                canvas.drawText("Z", headR * (0.4f + prog * 0.8f), -headR * (0.9f + prog * 1.1f), paint)
            }
        }

        drawCartoonFace(
            canvas, spec, headR, t, beat, expression,
            isSpeaking && effectivePose != CharacterPose.SLEEPING,
            paint, ink, stroke, path,
            laughingEyes = laughingEyes,
            showSweatDrop = showSweatDrop
        )
        when (attachedProp?.anchor) {
            PropAnchor.FACE_EYES -> {
                PropsRenderer.drawProp(canvas, attachedProp, 0f, -headR * 0.06f, headR * 1.45f, t)
            }
            PropAnchor.HEAD -> {
                PropsRenderer.drawProp(canvas, attachedProp, 0f, -headR * 1.18f, headR * 1.55f, t)
            }
            else -> Unit
        }
        canvas.restore()

        // 5. RIGHT ARTICULATED ARM + HAND + PROP
        val rightArmAngle = when {
            phonePose -> -144f + sin(t * 2.8f) * 3f
            effectivePose == CharacterPose.FOLDED_HANDS || effectivePose == CharacterPose.PRAYING -> -124f + sin(t * 2.2f) * 3f
            effectivePose == CharacterPose.DRINKING_TEA -> -128f + sin(t * 2.8f) * 22f
            effectivePose == CharacterPose.EATING_RICE -> -116f + sin(t * 5.0f) * 26f
            effectivePose == CharacterPose.COOKING -> -94f + sin(t * 4.8f) * 18f
            effectivePose == CharacterPose.READING -> -82f + sin(t * 1.6f) * 2.5f
            effectivePose == CharacterPose.WORKING_FARM -> -92f + sin(t * 5.8f) * 28f
            effectivePose == CharacterPose.COUNTING_MONEY -> -88f + sin(t * 5.4f) * 12f
            effectivePose == CharacterPose.LAPTOP_USE -> -82f + sin(t * 8.0f) * 6f
            effectivePose == CharacterPose.SELLING_SHOP -> -74f + sin(t * 3.6f) * 12f
            effectivePose == CharacterPose.FISHING_FEEDING -> -86f + sin(t * 4.0f) * 20f
            effectivePose == CharacterPose.LIVESTOCK_CARE -> -78f + sin(t * 3.6f) * 14f
            effectivePose == CharacterPose.PACKING -> -86f + sin(t * 5.2f) * 10f
            effectivePose == CharacterPose.SLEEPING -> -18f
            effectivePose == CharacterPose.SLAPPING -> -108f + sin(t * 10.5f) * 34f
            effectivePose == CharacterPose.PUNCHING -> -92f + sin(t * 9.0f) * 28f
            effectivePose == CharacterPose.PUSHING -> -88f + sin(t * 6.5f) * 10f
            effectivePose == CharacterPose.CHASING_STICK -> -138f + sin(t * 9.5f) * 24f
            effectivePose == CharacterPose.STANDING_ANGRY -> -122f + sin(t * 9.0f) * 16f
            effectivePose == CharacterPose.RUNNING -> stride * 38f
            pointingArm -> -90f + sin(t * 3.8f) * 4f
            armsOutstretched -> -82f + sin(t * 2.8f) * 4f
            raisedProtestProp.isNotBlank() -> -152f + sin(t * 6.5f) * 14f
            expression == CharacterExpression.DUA_PRAYER -> -122f + sin(t * 1.8f) * 3f
            expression == CharacterExpression.WIPING_TEARS -> -24f + sin(t * 2.2f) * 4f
            expression == CharacterExpression.SILENT_SUFFERING -> -162f + sin(t * 2.0f) * 3f
            expression == CharacterExpression.BUSINESS_LOSS_DESPAIR -> -166f + sin(t * 2.8f) * 3f
            expression == CharacterExpression.BUSINESS_COMEBACK_IDEA -> -118f + sin(t * 5.0f) * 12f
            expression == CharacterExpression.BUSINESS_VICTORY_TRIUMPH -> -158f + sin(t * 5.4f) * 12f
            expression == CharacterExpression.COMFORTING_CARE -> -88f + sin(t * 2.4f) * 5f
            expression == CharacterExpression.WHISPERING_PLOT -> -32f + sin(t * 2.8f) * 3f
            expression == CharacterExpression.SPEECH_RALLY -> -138f + sin(t * 6.0f) * 16f
            expression == CharacterExpression.ANGRY_WARNING -> -112f + sin(t * 7.8f) * 14f
            expression == CharacterExpression.HAPPY -> -118f + sin(t * 4.6f) * 10f
            expression == CharacterExpression.SAD_CRYING -> -10f + sin(t * 1.8f) * 2f
            expression == CharacterExpression.WORKING_ACTION -> -62f + sin(t * 6.5f) * 20f
            walking -> stride * 20f
            sitting && isSpeaking -> -52f + sin(t * 4.4f) * 14f
            sitting -> -20f + sin(t * 1.8f) * 3f
            isSpeaking -> -44f + sin(t * 4.6f) * 16f
            else -> -12f + sin(t * 2.0f) * 4f
        }
        drawCartoonArm(torsoW * 0.48f, rightArmAngle, isRightArm = true)

        if (spec.prop == PropType.STETHOSCOPE && attachedProp?.key != "stethoscope") {
            stroke.color = INK
            stroke.strokeWidth = h * 0.015f
            canvas.drawArc(RectF(-torsoW * 0.28f, shoulderY - h * 0.02f, torsoW * 0.28f, shoulderY + h * 0.16f), 0f, 180f, false, stroke)
            drawOutlinedCircle(canvas, 0f, shoulderY + h * 0.18f, h * 0.028f, 0xFFCBD5E1.toInt(), paint, ink)
        }

        // Optional GROUND_FRONT prop resting beside character feet
        if (attachedProp != null && attachedProp.anchor == PropAnchor.GROUND_FRONT) {
            PropsRenderer.drawProp(canvas, attachedProp, torsoW * 0.72f, groundY - h * 0.10f, h * 0.24f, t)
        }

        canvas.restore()
    }

    private fun drawOutlinedTorso(
        canvas: Canvas,
        spec: RoleSpec,
        torsoW: Float,
        shoulderY: Float,
        hipY: Float,
        groundY: Float,
        h: Float,
        outlineW: Float,
        paint: Paint,
        ink: Paint,
        stroke: Paint,
        rect: RectF,
        path: Path
    ) {
        when (spec.outfit) {
            OutfitType.SAREE -> {
                // Flared modest saree/burka gown with bold outline & diagonal draped pallu (refs #1, #2, #12!)
                path.reset()
                path.moveTo(-torsoW * 0.48f, shoulderY)
                path.lineTo(torsoW * 0.48f, shoulderY)
                path.lineTo(torsoW * 0.62f, groundY - h * 0.032f)
                path.lineTo(-torsoW * 0.62f, groundY - h * 0.032f)
                path.close()
                drawOutlinedPath(canvas, path, spec.topHex, paint, ink)

                // Diagonal scarf / saree pallu across chest
                path.reset()
                path.moveTo(-torsoW * 0.46f, shoulderY + h * 0.01f)
                path.lineTo(-torsoW * 0.18f, shoulderY + h * 0.01f)
                path.lineTo(torsoW * 0.50f, hipY + h * 0.10f)
                path.lineTo(torsoW * 0.26f, hipY + h * 0.16f)
                path.close()
                drawOutlinedPath(canvas, path, spec.accentHex, paint, ink)
            }
            OutfitType.LUNGI_GAMCHA -> {
                // Crisp plaid lungi with vertical + horizontal woven check lines (refs #4, #5, #8, #12, #13!)
                val lungiRect = RectF(-torsoW * 0.50f, hipY - h * 0.03f, torsoW * 0.50f, groundY - h * 0.045f)
                drawOutlinedRoundRect(canvas, lungiRect, h * 0.02f, h * 0.02f, spec.bottomHex, paint, ink)

                val gridStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0x55FFFFFF
                    strokeWidth = (outlineW * 0.72f).coerceAtLeast(1.1f)
                }
                for (i in 1..3) {
                    val ly = lungiRect.top + i * (lungiRect.height() * 0.24f)
                    canvas.drawLine(lungiRect.left + 2f, ly, lungiRect.right - 2f, ly, gridStroke)
                }
                for (i in 1..3) {
                    val lx = lungiRect.left + i * (lungiRect.width() * 0.25f)
                    canvas.drawLine(lx, lungiRect.top + 2f, lx, lungiRect.bottom - 2f, gridStroke)
                }

                // Short village shirt / kurta over lungi
                drawOutlinedRoundRect(
                    canvas,
                    RectF(-torsoW * 0.50f, shoulderY, torsoW * 0.50f, hipY + h * 0.015f),
                    h * 0.045f, h * 0.045f, spec.topHex, paint, ink
                )
                drawCollarAndButtons(canvas, torsoW, shoulderY, hipY, h, spec.topHex, spec.accentHex, paint, ink, path, hasPocket = true)

                // Checkered red-white gamcha draped neatly on shoulder when not worn on head
                if (spec.headgear != Headgear.GAMCHA_HEAD) {
                    val gRect = RectF(-torsoW * 0.36f, shoulderY - h * 0.008f, -torsoW * 0.14f, hipY + h * 0.03f)
                    drawOutlinedRoundRect(canvas, gRect, 6f, 6f, 0xFFDC2626.toInt(), paint, ink)
                    stroke.color = Color.WHITE
                    stroke.strokeWidth = (outlineW * 0.55f).coerceAtLeast(1f)
                    var gy = gRect.top + h * 0.025f
                    while (gy < gRect.bottom) {
                        canvas.drawLine(gRect.left + 2f, gy, gRect.right - 2f, gy, stroke)
                        gy += h * 0.036f
                    }
                }
            }
            OutfitType.PANJABI_PAJAMA, OutfitType.ROBE_COURT, OutfitType.ROYAL_ROBE -> {
                val botY = if (spec.outfit == OutfitType.ROYAL_ROBE) groundY - h * 0.04f else hipY + h * 0.15f
                path.reset()
                path.moveTo(-torsoW * 0.48f, shoulderY)
                path.lineTo(torsoW * 0.48f, shoulderY)
                path.lineTo(torsoW * 0.56f, botY)
                path.lineTo(-torsoW * 0.56f, botY)
                path.close()
                drawOutlinedPath(canvas, path, spec.topHex, paint, ink)

                if (spec.hasMujibKoti) {
                    // Iconic Black Mujib Coat / Vest over white panjabi with gold buttons (exact match to ref #9!)
                    drawOutlinedRoundRect(
                        canvas,
                        RectF(-torsoW * 0.46f, shoulderY, torsoW * 0.46f, hipY + h * 0.02f),
                        8f, 8f, 0xFF18181B.toInt(), paint, ink
                    )
                    // White V-neck peek
                    path.reset()
                    path.moveTo(-torsoW * 0.19f, shoulderY)
                    path.lineTo(torsoW * 0.19f, shoulderY)
                    path.lineTo(0f, shoulderY + h * 0.11f)
                    path.close()
                    drawOutlinedPath(canvas, path, Color.WHITE, paint, ink)
                    // 3 crisp gold coat buttons
                    for (i in 0..2) {
                        drawOutlinedCircle(canvas, 0f, shoulderY + h * (0.14f + i * 0.055f), h * 0.011f, 0xFFFACC15.toInt(), paint, ink)
                    }
                } else {
                    // Clean panjabi vertical placket + 3 neat buttons
                    val prevW = ink.strokeWidth
                    ink.strokeWidth = (prevW * 0.65f).coerceAtLeast(1f)
                    canvas.drawLine(0f, shoulderY + h * 0.02f, 0f, hipY - h * 0.03f, ink)
                    ink.strokeWidth = prevW
                    for (i in 0..2) {
                        drawOutlinedCircle(canvas, 0f, shoulderY + h * (0.06f + i * 0.055f), h * 0.009f, 0xFFFDE047.toInt(), paint, ink)
                    }
                }
            }
            else -> {
                rect.set(-torsoW * 0.50f, shoulderY, torsoW * 0.50f, hipY + h * 0.028f)
                drawOutlinedRoundRect(canvas, rect, h * 0.048f, h * 0.048f, spec.topHex, paint, ink)
                when (spec.outfit) {
                    OutfitType.SUIT_TIE -> {
                        path.reset()
                        path.moveTo(-torsoW * 0.18f, shoulderY)
                        path.lineTo(torsoW * 0.18f, shoulderY)
                        path.lineTo(0f, shoulderY + h * 0.15f)
                        path.close()
                        drawOutlinedPath(canvas, path, Color.WHITE, paint, ink)
                        // Sharp outlined tie
                        path.reset()
                        path.moveTo(-h * 0.014f, shoulderY + h * 0.02f)
                        path.lineTo(h * 0.014f, shoulderY + h * 0.02f)
                        path.lineTo(h * 0.022f, hipY - h * 0.04f)
                        path.lineTo(0f, hipY)
                        path.lineTo(-h * 0.022f, hipY - h * 0.04f)
                        path.close()
                        drawOutlinedPath(canvas, path, spec.accentHex, paint, ink)
                    }
                    OutfitType.UNIFORM, OutfitType.WORKER_VEST -> {
                        drawOutlinedRoundRect(canvas, RectF(-torsoW * 0.50f, hipY - h * 0.028f, torsoW * 0.50f, hipY + h * 0.008f), 3f, 3f, 0xFF1F2937.toInt(), paint, ink)
                        drawOutlinedRoundRect(canvas, RectF(-torsoW * 0.48f, shoulderY + h * 0.11f, torsoW * 0.48f, shoulderY + h * 0.136f), 2f, 2f, spec.accentHex, paint, ink)
                        drawOutlinedCircle(canvas, torsoW * 0.22f, shoulderY + h * 0.06f, h * 0.021f, spec.accentHex, paint, ink)
                    }
                    OutfitType.COAT_LAB -> {
                        drawOutlinedRoundRect(canvas, RectF(-h * 0.032f, shoulderY, h * 0.032f, hipY + h * 0.02f), 2f, 2f, spec.accentHex, paint, ink)
                    }
                    OutfitType.JERSEY_SPORT -> {
                        drawOutlinedRoundRect(canvas, RectF(-torsoW * 0.50f, shoulderY + h * 0.09f, torsoW * 0.50f, shoulderY + h * 0.148f), 2f, 2f, spec.accentHex, paint, ink)
                    }
                    else -> {
                        drawCollarAndButtons(canvas, torsoW, shoulderY, hipY, h, spec.topHex, spec.accentHex, paint, ink, path, hasPocket = true)
                    }
                }
            }
        }
        // Subtle semi-realistic clothing fold & side shadow for natural depth
        paint.shader = LinearGradient(
            -torsoW * 0.50f, shoulderY, torsoW * 0.50f, hipY,
            intArrayOf(0x20FFFFFF, Color.TRANSPARENT, 0x2E0F172A),
            floatArrayOf(0f, 0.46f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(
            RectF(-torsoW * 0.49f, shoulderY + h * 0.01f, torsoW * 0.49f, hipY + h * 0.01f),
            h * 0.04f, h * 0.04f, paint
        )
        paint.shader = null
    }

    private fun drawCollarAndButtons(
        canvas: Canvas,
        torsoW: Float,
        shoulderY: Float,
        hipY: Float,
        h: Float,
        topHex: Int,
        accentHex: Int,
        paint: Paint,
        ink: Paint,
        path: Path,
        hasPocket: Boolean
    ) {
        val prevW = ink.strokeWidth
        ink.strokeWidth = (prevW * 0.72f).coerceAtLeast(1f)
        // Small white V-collar (exact match to refs #3, #4, #6, #7, #11, #14!)
        path.reset()
        path.moveTo(-torsoW * 0.15f, shoulderY)
        path.lineTo(0f, shoulderY + h * 0.048f)
        path.lineTo(torsoW * 0.15f, shoulderY)
        path.close()
        drawOutlinedPath(canvas, path, Color.WHITE, paint, ink)
        // Crisp center placket line
        canvas.drawLine(0f, shoulderY + h * 0.048f, 0f, hipY + h * 0.01f, ink)
        // 3 neat circular shirt buttons (signature detail from refs #3, #4, #6, #7, #14!)
        val btnColor = if (Color.red(topHex) + Color.green(topHex) + Color.blue(topHex) > 580) accentHex else Color.WHITE
        for (i in 0..2) {
            drawOutlinedCircle(canvas, 0f, shoulderY + h * (0.088f + i * 0.062f), h * 0.0095f, btnColor, paint, ink)
        }
        // Neat small chest pocket on right side
        if (hasPocket) {
            val pkRect = RectF(torsoW * 0.14f, shoulderY + h * 0.07f, torsoW * 0.36f, shoulderY + h * 0.135f)
            paint.color = lighten(topHex, 0.96f)
            canvas.drawRoundRect(pkRect, 4f, 4f, paint)
            canvas.drawRoundRect(pkRect, 4f, 4f, ink)
        }
        ink.strokeWidth = prevW
    }

    private fun darken(color: Int, factor: Float): Int = Color.argb(
        Color.alpha(color),
        (Color.red(color) * factor).toInt().coerceIn(0, 255),
        (Color.green(color) * factor).toInt().coerceIn(0, 255),
        (Color.blue(color) * factor).toInt().coerceIn(0, 255)
    )
}
