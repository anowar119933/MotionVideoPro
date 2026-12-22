package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.CharacterScene
import kotlin.math.abs
import kotlin.math.sin

/**
 * Complete FULL-BODY (head, neck, torso, TWO arms/hands + props, TWO legs/feet + shoes)
 * Bangladeshi & Universal articulated character engine.
 * Supports authentic outfits, accessories, active-speaker highlight, and audio lip-sync!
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
        CASH_BUNDLE, CANVAS_SACK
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

    fun findById(id: String): RoleSpec = ROLES.firstOrNull { it.id == id } ?: ROLES.last()

    fun matchRoleFromText(lowerText: String): RoleSpec? = matchAllRolesFromText(lowerText).firstOrNull()

    fun matchAllRolesFromText(lowerText: String): List<RoleSpec> {
        return ROLES.filter { spec ->
            spec.id != "narrator" && spec.keywords.any { kw -> lowerText.contains(kw.lowercase()) }
        }.sortedByDescending { spec ->
            spec.keywords.filter { lowerText.contains(it.lowercase()) }.maxOfOrNull { it.length } ?: 0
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
        onPhoneCall: Boolean = false
    ) {
        val effectivePose = if (pose == CharacterPose.STANDING && isWalking) CharacterPose.WALKING else pose
        val walking = effectivePose == CharacterPose.WALKING
        val sitting = effectivePose == CharacterPose.SITTING
        val h = totalHeight * spec.heightScale
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val rect = RectF()
        val path = Path()

        val walkSpeed = if (walking) 7.5f else 2.2f
        val stride = if (walking) sin(t * walkSpeed) else 0f
        val sitDropY = if (sitting) h * 0.12f else 0f
        val bobY = when {
            walking -> -abs(stride) * h * 0.030f
            sitting -> sin(t * 1.8f) * h * 0.005f
            else -> sin(t * 2.4f) * h * 0.009f
        }
        val walkShiftX = if (walking) sin(t * 1.3f) * h * 0.055f else 0f
        val emphasisLean = if (isSpeaking && !walking) sin(t * 3.1f) * 2.4f else 0f

        canvas.save()
        canvas.translate(cx + walkShiftX, cy + bobY + sitDropY)
        if (emphasisLean != 0f) {
            canvas.rotate(emphasisLean, 0f, h * 0.25f)
        }

        // Ground shadow ellipse directly under feet
        val groundY = h * 0.46f
        paint.color = 0x55000000
        canvas.drawOval(RectF(-h * 0.22f, groundY - h * 0.025f, h * 0.22f, groundY + h * 0.045f), paint)

        // Soft spotlight halo (brighter golden/cyan aura for active speaker!)
        val haloColors = if (isSpeaking && beat > 0.14f) {
            intArrayOf(0x55FFE600, 0x2200F5FF, Color.TRANSPARENT)
        } else {
            intArrayOf(0x2EFFFFFF, Color.TRANSPARENT)
        }
        paint.shader = RadialGradient(0f, -h * 0.02f, h * 0.50f, haloColors, null, Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -h * 0.02f, h * 0.50f, paint)
        paint.shader = null

        val headR = h * 0.115f
        val headCy = -h * 0.31f
        val neckTop = headCy + headR * 0.78f
        val shoulderY = -h * 0.145f
        val hipY = h * 0.145f
        val legLen = groundY - hipY
        val torsoW = h * 0.24f

        // Special Swaddled Newborn Baby in soft kantha
        if (spec.outfit == OutfitType.SWADDLE_BABY) {
            paint.color = spec.topHex
            canvas.drawOval(RectF(-h * 0.20f, -h * 0.22f, h * 0.20f, groundY - h * 0.02f), paint)
            stroke.color = spec.accentHex; stroke.strokeWidth = h * 0.025f
            canvas.drawLine(-h * 0.16f, -h * 0.02f, h * 0.16f, h * 0.16f, stroke)
            canvas.drawLine(-h * 0.14f, h * 0.18f, h * 0.16f, h * 0.02f, stroke)
            paint.color = spec.skinHex
            canvas.drawCircle(0f, -h * 0.26f, headR * 1.15f, paint)
            paint.color = 0xFF0F172A.toInt()
            canvas.drawCircle(-headR * 0.36f, -h * 0.27f, headR * 0.14f, paint)
            canvas.drawCircle(headR * 0.36f, -h * 0.27f, headR * 0.14f, paint)
            paint.color = 0xFFFB7185.toInt()
            canvas.drawCircle(0f, -h * 0.18f, headR * 0.16f, paint)
            canvas.restore()
            return
        }

        // Grounded chair / stool when sitting (keeps character naturally anchored to the scene)
        if (sitting) {
            val seatY = hipY + h * 0.02f
            val chairLeft = -torsoW * 0.62f
            val chairRight = torsoW * 0.56f
            val chairFloorY = groundY - sitDropY + h * 0.01f
            // Backrest
            paint.color = 0xFF5C3A21.toInt()
            canvas.drawRoundRect(RectF(chairLeft, shoulderY - h * 0.04f, chairLeft + h * 0.045f, seatY + h * 0.02f), 6f, 6f, paint)
            // Legs
            paint.color = 0xFF3E2723.toInt()
            canvas.drawRoundRect(RectF(chairLeft + h * 0.02f, seatY, chairLeft + h * 0.06f, chairFloorY), 4f, 4f, paint)
            canvas.drawRoundRect(RectF(chairRight - h * 0.06f, seatY, chairRight - h * 0.02f, chairFloorY), 4f, 4f, paint)
            // Seat plank
            paint.color = 0xFF795548.toInt()
            canvas.drawRoundRect(RectF(chairLeft - h * 0.02f, seatY - h * 0.022f, chairRight + h * 0.04f, seatY + h * 0.028f), 8f, 8f, paint)
        }

        // 1. TWO ARTICULATED LEGS & FEET
        val legW = h * 0.072f
        val leftLegAngle = if (walking) stride * 22f else 0f
        val rightLegAngle = if (walking) -stride * 22f else 0f

        fun drawLeg(offsetX: Float, angleDeg: Float) {
            canvas.save()
            canvas.translate(offsetX, hipY)
            canvas.rotate(angleDeg)
            paint.color = if (spec.outfit == OutfitType.SAREE || spec.outfit == OutfitType.ROYAL_ROBE) spec.topHex else spec.bottomHex
            rect.set(-legW / 2f, 0f, legW / 2f, legLen - h * 0.032f)
            canvas.drawRoundRect(rect, legW * 0.42f, legW * 0.42f, paint)
            paint.color = spec.shoeHex
            rect.set(-legW * 0.60f, legLen - h * 0.045f, legW * 0.90f, legLen + h * 0.012f)
            canvas.drawRoundRect(rect, h * 0.025f, h * 0.025f, paint)
            canvas.restore()
        }
        if (sitting) {
            val floorFootY = groundY - sitDropY
            val kneeX = torsoW * 0.42f
            val kneeY = hipY + h * 0.03f
            paint.color = if (spec.outfit == OutfitType.SAREE || spec.outfit == OutfitType.ROYAL_ROBE) spec.topHex else spec.bottomHex
            // Horizontal thighs
            canvas.drawRoundRect(RectF(-torsoW * 0.24f, hipY - legW * 0.42f, kneeX + legW * 0.45f, hipY + legW * 0.56f), legW * 0.42f, legW * 0.42f, paint)
            // Vertical lower legs grounded on floor
            canvas.drawRoundRect(RectF(kneeX - legW * 0.85f, kneeY, kneeX - legW * 0.08f, floorFootY - h * 0.025f), legW * 0.36f, legW * 0.36f, paint)
            canvas.drawRoundRect(RectF(kneeX + legW * 0.02f, kneeY, kneeX + legW * 0.78f, floorFootY - h * 0.025f), legW * 0.36f, legW * 0.36f, paint)
            // Grounded shoes
            paint.color = spec.shoeHex
            canvas.drawRoundRect(RectF(kneeX - legW * 0.92f, floorFootY - h * 0.04f, kneeX - legW * 0.02f + h * 0.045f, floorFootY + h * 0.012f), h * 0.022f, h * 0.022f, paint)
            canvas.drawRoundRect(RectF(kneeX - legW * 0.04f, floorFootY - h * 0.04f, kneeX + legW * 0.86f + h * 0.045f, floorFootY + h * 0.012f), h * 0.022f, h * 0.022f, paint)
        } else if (spec.outfit != OutfitType.SAREE && spec.outfit != OutfitType.LUNGI_GAMCHA && spec.outfit != OutfitType.ROYAL_ROBE) {
            drawLeg(-torsoW * 0.27f, leftLegAngle)
            drawLeg(torsoW * 0.27f, rightLegAngle)
        } else {
            paint.color = spec.shoeHex
            canvas.drawRoundRect(RectF(-torsoW * 0.36f + stride * 6f, groundY - h * 0.038f, -torsoW * 0.06f + stride * 6f, groundY + h * 0.01f), 10f, 10f, paint)
            canvas.drawRoundRect(RectF(torsoW * 0.06f - stride * 6f, groundY - h * 0.038f, torsoW * 0.36f - stride * 6f, groundY + h * 0.01f), 10f, 10f, paint)
        }

        // 2. LEFT ARTICULATED ARM & HAND
        val armLen = h * 0.23f
        val armW = h * 0.060f
        val leftArmAngle = when {
            raisedGreetingHand -> 135f + sin(t * 4.5f) * 12f
            expression == CharacterExpression.SPEECH_RALLY -> 150f + sin(t * 6.4f) * 18f
            expression == CharacterExpression.HAPPY -> 132f + sin(t * 5.0f) * 10f
            expression == CharacterExpression.SAD_CRYING -> 8f + sin(t * 2.0f) * 2f
            expression == CharacterExpression.ANGRY_WARNING -> 56f + sin(t * 7.2f) * 14f
            expression == CharacterExpression.THINKING_CONFUSED -> 118f + sin(t * 2.2f) * 4f
            expression == CharacterExpression.WORKING_ACTION -> 42f + sin(t * 6.2f) * 22f
            walking -> -stride * 22f
            onPhoneCall && isSpeaking -> 34f + sin(t * 4.8f) * 18f
            sitting && isSpeaking -> 28f + sin(t * 3.8f) * 12f
            sitting -> 22f + sin(t * 1.8f) * 3f
            isSpeaking -> 26f + sin(t * 3.9f) * 16f
            else -> 10f + sin(t * 1.8f) * 3f
        }
        canvas.save()
        canvas.translate(-torsoW * 0.48f, shoulderY + h * 0.02f)
        canvas.rotate(leftArmAngle)
        paint.color = if (spec.hasMujibKoti) spec.topHex else spec.topHex
        canvas.drawRoundRect(RectF(-armW / 2f, 0f, armW / 2f, armLen * 0.86f), armW / 2f, armW / 2f, paint)
        if (spec.hasBangles) {
            paint.color = 0xFFFACC15.toInt()
            canvas.drawRect(-armW * 0.56f, armLen * 0.72f, armW * 0.56f, armLen * 0.82f, paint)
        }
        paint.color = spec.skinHex
        canvas.drawCircle(0f, armLen * 0.90f, armW * 0.56f, paint)
        // Happy Victory V-Sign fingers
        if (expression == CharacterExpression.HAPPY && isSpeaking) {
            stroke.color = spec.skinHex
            stroke.strokeWidth = armW * 0.24f
            stroke.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(-armW * 0.14f, armLen * 0.92f, -armW * 0.36f, armLen * 1.24f, stroke)
            canvas.drawLine(armW * 0.14f, armLen * 0.92f, armW * 0.36f, armLen * 1.24f, stroke)
        }
        canvas.restore()

        // 3. TORSO / FULL COSTUME
        paint.shader = LinearGradient(
            0f, shoulderY, 0f, hipY + h * 0.05f,
            intArrayOf(spec.topHex, darkenColor(spec.topHex, 0.82f)), null, Shader.TileMode.CLAMP
        )
        when (spec.outfit) {
            OutfitType.SAREE -> {
                path.reset()
                path.moveTo(-torsoW * 0.46f, shoulderY); path.lineTo(torsoW * 0.46f, shoulderY)
                path.lineTo(torsoW * 0.62f, groundY - h * 0.03f); path.lineTo(-torsoW * 0.62f, groundY - h * 0.03f)
                path.close()
                canvas.drawPath(path, paint); paint.shader = null
                paint.color = spec.accentHex
                path.reset()
                path.moveTo(-torsoW * 0.46f, shoulderY); path.lineTo(-torsoW * 0.10f, shoulderY)
                path.lineTo(torsoW * 0.46f, hipY + h * 0.08f); path.lineTo(torsoW * 0.18f, hipY + h * 0.08f)
                path.close()
                canvas.drawPath(path, paint)
            }
            OutfitType.LUNGI_GAMCHA -> {
                canvas.drawRoundRect(RectF(-torsoW * 0.52f, shoulderY, torsoW * 0.52f, hipY + h * 0.01f), h * 0.05f, h * 0.05f, paint)
                paint.shader = null
                paint.color = spec.bottomHex
                canvas.drawRoundRect(RectF(-torsoW * 0.52f, hipY - h * 0.02f, torsoW * 0.52f, groundY - h * 0.04f), h * 0.03f, h * 0.03f, paint)
                stroke.color = 0x55FFFFFF; stroke.strokeWidth = 2.5f
                for (i in 1..3) {
                    val ly = hipY + i * ((groundY - hipY) * 0.22f)
                    canvas.drawLine(-torsoW * 0.50f, ly, torsoW * 0.50f, ly, stroke)
                }
                paint.color = spec.accentHex
                canvas.drawRoundRect(RectF(-torsoW * 0.34f, shoulderY - h * 0.01f, -torsoW * 0.12f, hipY + h * 0.03f), 8f, 8f, paint)
            }
            OutfitType.PANJABI_PAJAMA, OutfitType.ROBE_COURT, OutfitType.ROYAL_ROBE -> {
                path.reset()
                path.moveTo(-torsoW * 0.48f, shoulderY); path.lineTo(torsoW * 0.48f, shoulderY)
                val botY = if (spec.outfit == OutfitType.ROYAL_ROBE) groundY - h * 0.04f else hipY + h * 0.14f
                path.lineTo(torsoW * 0.56f, botY); path.lineTo(-torsoW * 0.56f, botY)
                path.close()
                canvas.drawPath(path, paint); paint.shader = null
                if (spec.hasMujibKoti) {
                    // Black sleeveless Mujib coat/koti vest over crisp white panjabi!
                    paint.color = 0xFF0F172A.toInt()
                    canvas.drawRoundRect(RectF(-torsoW * 0.46f, shoulderY, torsoW * 0.46f, hipY + h * 0.02f), 10f, 10f, paint)
                    paint.color = 0xFFFFFFFF.toInt()
                    path.reset()
                    path.moveTo(-torsoW * 0.16f, shoulderY); path.lineTo(torsoW * 0.16f, shoulderY)
                    path.lineTo(0f, shoulderY + h * 0.10f); path.close()
                    canvas.drawPath(path, paint)
                } else {
                    paint.color = spec.accentHex
                    canvas.drawRect(-h * 0.015f, shoulderY, h * 0.015f, hipY - h * 0.06f, paint)
                }
            }
            else -> {
                canvas.drawRoundRect(RectF(-torsoW * 0.52f, shoulderY, torsoW * 0.52f, hipY + h * 0.03f), h * 0.055f, h * 0.055f, paint)
                paint.shader = null
                when (spec.outfit) {
                    OutfitType.SUIT_TIE -> {
                        paint.color = 0xFFFFFFFF.toInt()
                        path.reset(); path.moveTo(-torsoW * 0.18f, shoulderY); path.lineTo(torsoW * 0.18f, shoulderY); path.lineTo(0f, shoulderY + h * 0.14f); path.close()
                        canvas.drawPath(path, paint)
                        paint.color = spec.accentHex
                        path.reset(); path.moveTo(-h * 0.014f, shoulderY + h * 0.02f); path.lineTo(h * 0.014f, shoulderY + h * 0.02f); path.lineTo(h * 0.020f, hipY - h * 0.03f); path.lineTo(0f, hipY); path.lineTo(-h * 0.020f, hipY - h * 0.03f); path.close()
                        canvas.drawPath(path, paint)
                    }
                    OutfitType.UNIFORM, OutfitType.WORKER_VEST -> {
                        paint.color = 0xFF0F172A.toInt()
                        canvas.drawRect(-torsoW * 0.52f, hipY - h * 0.025f, torsoW * 0.52f, hipY + h * 0.008f, paint)
                        paint.color = spec.accentHex
                        canvas.drawRect(-torsoW * 0.50f, shoulderY + h * 0.11f, torsoW * 0.50f, shoulderY + h * 0.132f, paint)
                        canvas.drawCircle(torsoW * 0.22f, shoulderY + h * 0.06f, h * 0.022f, paint)
                    }
                    OutfitType.COAT_LAB -> {
                        paint.color = spec.accentHex
                        canvas.drawRect(-h * 0.03f, shoulderY, h * 0.03f, hipY, paint)
                    }
                    OutfitType.JERSEY_SPORT -> {
                        paint.color = spec.accentHex
                        canvas.drawRect(-torsoW * 0.52f, shoulderY + h * 0.09f, torsoW * 0.52f, shoulderY + h * 0.145f, paint)
                    }
                    else -> {
                        paint.color = spec.accentHex
                        canvas.drawRect(-torsoW * 0.16f, shoulderY, torsoW * 0.16f, shoulderY + h * 0.025f, paint)
                    }
                }
            }
        }

        // Shoulder shawl (grandfather, village elder, writer, zamindar)
        if (spec.hasShawl) {
            paint.color = 0xCC78350F.toInt()
            canvas.drawRoundRect(RectF(-torsoW * 0.50f, shoulderY - h * 0.01f, -torsoW * 0.10f, hipY + h * 0.08f), 12f, 12f, paint)
        }
        // Marigold / Rose Garland around neck (Leader, Minister, Groom, Bride)
        if (spec.hasGarland) {
            stroke.color = 0xFFF97316.toInt()
            stroke.strokeWidth = h * 0.032f
            canvas.drawArc(RectF(-torsoW * 0.34f, shoulderY - h * 0.02f, torsoW * 0.34f, shoulderY + h * 0.20f), 0f, 180f, false, stroke)
            stroke.color = 0xFFFACC15.toInt()
            stroke.strokeWidth = h * 0.014f
            canvas.drawArc(RectF(-torsoW * 0.34f, shoulderY - h * 0.02f, torsoW * 0.34f, shoulderY + h * 0.20f), 0f, 180f, false, stroke)
        }
        // Chest Badge label ("DB", "RAB", "PRESS", "ID", "VOL")
        if (spec.badgeText.isNotBlank()) {
            paint.color = 0xFFFACC15.toInt()
            val bw = h * 0.13f; val bh = h * 0.055f
            canvas.drawRoundRect(RectF(-bw * 0.5f, shoulderY + h * 0.045f, bw * 0.5f, shoulderY + h * 0.045f + bh), 5f, 5f, paint)
            paint.color = 0xFF0F172A.toInt()
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textSize = bh * 0.65f
            canvas.drawText(spec.badgeText, 0f, shoulderY + h * 0.045f + bh * 0.74f, paint)
        }

        // 4. NECK & HEAD
        paint.color = spec.skinHex
        canvas.drawRoundRect(RectF(-h * 0.035f, neckTop - h * 0.02f, h * 0.035f, shoulderY + h * 0.025f), 8f, 8f, paint)
        val nodTilt = when {
            !isSpeaking -> sin(t * 1.9f) * 3.5f
            expression == CharacterExpression.HAPPY -> sin(t * 4f) * 4f
            expression == CharacterExpression.SHOCKED -> sin(t * 10f) * 3f
            expression == CharacterExpression.SERIOUS -> 0f
            expression == CharacterExpression.SPEECH_RALLY -> sin(t * 5.8f) * 5.5f
            expression == CharacterExpression.SAD_CRYING -> 11f + sin(t * 2.2f) * 2.5f
            expression == CharacterExpression.ANGRY_WARNING -> sin(t * 8.5f) * 4.5f
            expression == CharacterExpression.THINKING_CONFUSED -> -9f + sin(t * 1.8f) * 2f
            expression == CharacterExpression.WORKING_ACTION -> 4f + sin(t * 5.0f) * 3f
            else -> sin(t * 2.6f) * 3f
        }
        canvas.save()
        canvas.translate(0f, headCy)
        canvas.rotate(nodTilt)

        if (spec.headgear == Headgear.HIJAB || spec.headgear == Headgear.SAREE_PALLU || spec.headgear == Headgear.VEIL_GHOMTA) {
            paint.color = spec.topHex
            canvas.drawCircle(0f, h * 0.005f, headR * 1.22f, paint)
        } else {
            paint.color = spec.hairHex
            canvas.drawCircle(0f, -headR * 0.12f, headR * 1.04f, paint)
        }

        // Ears & Face oval
        paint.color = spec.skinHex
        canvas.drawCircle(-headR * 0.94f, headR * 0.06f, headR * 0.22f, paint)
        canvas.drawCircle(headR * 0.94f, headR * 0.06f, headR * 0.22f, paint)
        canvas.drawOval(RectF(-headR * 0.92f, -headR, headR * 0.92f, headR * 1.02f), paint)

        // Headgear
        drawHeadgear(canvas, spec, headR, paint, stroke, path)

        // Optional patient head bandage
        if (spec.hasBandage) {
            paint.color = 0xFFFFFFFF.toInt()
            canvas.drawRect(-headR * 0.94f, -headR * 0.66f, headR * 0.94f, -headR * 0.42f, paint)
            paint.color = 0xFFEF4444.toInt()
            canvas.drawCircle(headR * 0.28f, -headR * 0.54f, headR * 0.12f, paint)
        }

        // Bindi (টিপ) for Mother / Bride / Saree Women
        if (spec.hasBindi) {
            paint.color = 0xFFDC2626.toInt()
            canvas.drawCircle(0f, -headR * 0.36f, headR * 0.09f, paint)
        }

        // Eyes with blinking
        val blink = (t % 3.6f) > 3.45f
        val eyeY = -headR * 0.10f
        val eyeOff = headR * 0.36f
        if (spec.hasSunglasses) {
            paint.color = 0xFF020617.toInt()
            canvas.drawRoundRect(RectF(-headR * 0.72f, eyeY - headR * 0.22f, -headR * 0.08f, eyeY + headR * 0.20f), 8f, 8f, paint)
            canvas.drawRoundRect(RectF(headR * 0.08f, eyeY - headR * 0.22f, headR * 0.72f, eyeY + headR * 0.20f), 8f, 8f, paint)
            stroke.color = 0xFF94A3B8.toInt(); stroke.strokeWidth = 3f
            canvas.drawLine(-headR * 0.08f, eyeY, headR * 0.08f, eyeY, stroke)
        } else if (blink) {
            stroke.color = 0xFF1E293B.toInt(); stroke.strokeWidth = headR * 0.11f
            canvas.drawLine(-eyeOff - headR * 0.15f, eyeY, -eyeOff + headR * 0.15f, eyeY, stroke)
            canvas.drawLine(eyeOff - headR * 0.15f, eyeY, eyeOff + headR * 0.15f, eyeY, stroke)
        } else {
            val er = if (expression == CharacterExpression.SHOCKED) headR * 0.17f else headR * 0.13f
            paint.color = 0xFF0F172A.toInt()
            canvas.drawCircle(-eyeOff, eyeY, er, paint); canvas.drawCircle(eyeOff, eyeY, er, paint)
            paint.color = 0xFFFFFFFF.toInt()
            canvas.drawCircle(-eyeOff - er * 0.3f, eyeY - er * 0.3f, er * 0.34f, paint)
            canvas.drawCircle(eyeOff - er * 0.3f, eyeY - er * 0.3f, er * 0.34f, paint)
        }
        if (spec.glasses && !spec.hasSunglasses) {
            stroke.color = 0xFF334155.toInt(); stroke.strokeWidth = headR * 0.09f
            canvas.drawCircle(-eyeOff, eyeY, headR * 0.25f, stroke)
            canvas.drawCircle(eyeOff, eyeY, headR * 0.25f, stroke)
            canvas.drawLine(-eyeOff + headR * 0.25f, eyeY, eyeOff - headR * 0.25f, eyeY, stroke)
        }
        // Expressive Eyebrows (raised, furrowed, surprised, talking cadence)
        val browBaseY = eyeY - headR * 0.27f
        val browBounce = if (isSpeaking) abs(sin(t * 4.2f)) * headR * 0.06f else 0f
        stroke.color = spec.hairHex
        stroke.strokeWidth = headR * 0.09f
        stroke.strokeCap = Paint.Cap.ROUND
        when (expression) {
            CharacterExpression.SHOCKED -> {
                val lift = headR * 0.14f + browBounce
                canvas.drawLine(-eyeOff - headR * 0.18f, browBaseY - lift, -eyeOff + headR * 0.16f, browBaseY - lift - headR * 0.05f, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY - lift - headR * 0.05f, eyeOff + headR * 0.18f, browBaseY - lift, stroke)
            }
            CharacterExpression.SERIOUS -> {
                canvas.drawLine(-eyeOff - headR * 0.18f, browBaseY - headR * 0.04f, -eyeOff + headR * 0.16f, browBaseY + headR * 0.06f, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY + headR * 0.06f, eyeOff + headR * 0.18f, browBaseY - headR * 0.04f, stroke)
            }
            CharacterExpression.SPEECH_RALLY, CharacterExpression.ANGRY_WARNING -> {
                val dip = headR * 0.10f + browBounce * 0.6f
                canvas.drawLine(-eyeOff - headR * 0.20f, browBaseY - headR * 0.09f, -eyeOff + headR * 0.16f, browBaseY + dip, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY + dip, eyeOff + headR * 0.20f, browBaseY - headR * 0.09f, stroke)
            }
            CharacterExpression.SAD_CRYING -> {
                canvas.drawLine(-eyeOff - headR * 0.18f, browBaseY + headR * 0.07f, -eyeOff + headR * 0.16f, browBaseY - headR * 0.09f, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY - headR * 0.09f, eyeOff + headR * 0.18f, browBaseY + headR * 0.07f, stroke)
                // Animated falling teardrop on cheek
                val dropFrac = (t * 1.4f) % 1f
                paint.color = Color.argb(((1f - dropFrac * 0.65f) * 235).toInt(), 56, 189, 248)
                canvas.drawCircle(-eyeOff, eyeY + headR * (0.20f + dropFrac * 0.36f), headR * 0.09f, paint)
                canvas.drawCircle(eyeOff, eyeY + headR * (0.18f + ((dropFrac + 0.5f) % 1f) * 0.34f), headR * 0.08f, paint)
            }
            CharacterExpression.THINKING_CONFUSED -> {
                canvas.drawLine(-eyeOff - headR * 0.18f, browBaseY, -eyeOff + headR * 0.16f, browBaseY - headR * 0.02f, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY - headR * 0.14f, eyeOff + headR * 0.18f, browBaseY - headR * 0.07f, stroke)
                // Floating golden "?" badge above head
                paint.color = 0xFFFACC15.toInt()
                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = headR * 0.95f
                val bobQ = sin(t * 4.2f) * headR * 0.12f
                canvas.drawText("?", headR * 1.15f, -headR * 1.05f + bobQ, paint)
            }
            CharacterExpression.HAPPY -> {
                val lift = headR * 0.07f + browBounce
                canvas.drawLine(-eyeOff - headR * 0.18f, browBaseY - lift * 0.5f, -eyeOff + headR * 0.16f, browBaseY - lift, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY - lift, eyeOff + headR * 0.18f, browBaseY - lift * 0.5f, stroke)
            }
            else -> {
                val lift = browBounce
                canvas.drawLine(-eyeOff - headR * 0.18f, browBaseY - lift, -eyeOff + headR * 0.16f, browBaseY - lift * 0.8f, stroke)
                canvas.drawLine(eyeOff - headR * 0.16f, browBaseY - lift * 0.8f, eyeOff + headR * 0.18f, browBaseY - lift, stroke)
            }
        }
        if (spec.hasMoustache) {
            paint.color = spec.hairHex
            canvas.drawArc(RectF(-headR * 0.42f, headR * 0.18f, headR * 0.42f, headR * 0.44f), 180f, 180f, true, paint)
        }
        if (spec.beard) {
            paint.color = spec.hairHex
            path.reset(); path.moveTo(-headR * 0.72f, headR * 0.24f)
            path.quadTo(0f, headR * 1.25f, headR * 0.72f, headR * 0.24f)
            path.quadTo(0f, headR * 0.72f, -headR * 0.72f, headR * 0.24f); path.close()
            canvas.drawPath(path, paint)
        }
        // Black robber mask or surgical mask over mouth
        if (spec.headgear == Headgear.MASK_BLACK || spec.headgear == Headgear.SURGICAL_MASK) {
            paint.color = if (spec.headgear == Headgear.SURGICAL_MASK) 0xFF38BDF8.toInt() else 0xFF09090B.toInt()
            canvas.drawRoundRect(RectF(-headR * 0.78f, headR * 0.12f, headR * 0.78f, headR * 0.88f), 12f, 12f, paint)
        } else {
            // 5-state lip-sync: closed, smile, slight-open, round-O, wide-open
            val cadenceBeat = 0.28f + 0.58f * abs(sin(t * 7.4f)) * (0.65f + 0.35f * abs(sin(t * 2.9f)))
            val activeBeat = if (isSpeaking) maxOf(beat, cadenceBeat) else 0.04f
            val syllableOsc = 0.50f + 0.50f * abs(sin(t * 11.2f))
            val vowelCycle = (t * 5.6f) % 4f
            val talk = if (activeBeat < 0.14f) 0.06f else (activeBeat * 1.18f * syllableOsc).coerceIn(0.10f, 1f)
            val mY = headR * 0.45f
            when {
                // State 1: Smile (listening or happy rest)
                !isSpeaking || (expression == CharacterExpression.HAPPY && talk < 0.26f) -> {
                    stroke.color = 0xFF7F1D1D.toInt(); stroke.strokeWidth = headR * 0.10f; stroke.strokeCap = Paint.Cap.ROUND
                    canvas.drawArc(RectF(-headR * 0.30f, mY - headR * 0.18f, headR * 0.30f, mY + headR * 0.18f), 10f, 160f, false, stroke)
                }
                // State 2: Closed neutral between syllables
                talk < 0.20f -> {
                    stroke.color = 0xFF7F1D1D.toInt(); stroke.strokeWidth = headR * 0.09f; stroke.strokeCap = Paint.Cap.ROUND
                    canvas.drawLine(-headR * 0.26f, mY, headR * 0.26f, mY, stroke)
                }
                // State 3: Round-O vowel ("ও / উ / অ")
                vowelCycle in 1.2f..2.1f && talk >= 0.42f -> {
                    val rr = headR * (0.17f + 0.07f * talk)
                    paint.color = 0xFF7F1D1D.toInt()
                    canvas.drawOval(RectF(-rr * 0.85f, mY - rr, rr * 0.85f, mY + rr), paint)
                    paint.color = 0xFFBE123C.toInt()
                    canvas.drawCircle(0f, mY + rr * 0.35f, rr * 0.40f, paint)
                }
                // State 4: Slight open ("এ / ই / ম")
                talk < 0.56f -> {
                    val mh = headR * (0.19f + 0.13f * talk)
                    paint.color = 0xFF7F1D1D.toInt()
                    canvas.drawRoundRect(RectF(-headR * 0.28f, mY - mh * 0.5f, headR * 0.28f, mY + mh * 0.5f), mh, mh, paint)
                    paint.color = 0xFFFFFFFF.toInt()
                    canvas.drawRect(-headR * 0.18f, mY - mh * 0.44f, headR * 0.18f, mY - mh * 0.12f, paint)
                }
                // State 5: Wide open ("আ / হ")
                else -> {
                    val mh = headR * (0.34f + 0.16f * talk)
                    paint.color = 0xFF7F1D1D.toInt()
                    canvas.drawArc(RectF(-headR * 0.34f, mY - mh * 0.4f, headR * 0.34f, mY + mh * 0.65f), 0f, 180f, true, paint)
                    paint.color = 0xFFFFFFFF.toInt()
                    canvas.drawRect(-headR * 0.22f, mY - mh * 0.05f, headR * 0.22f, mY + mh * 0.12f, paint)
                }
            }
        }
        canvas.restore()

        // 5. RIGHT ARTICULATED ARM + HAND + PROP (or Phone-to-Ear Acting Override!)
        val rightArmAngle = when {
            onPhoneCall -> -144f + sin(t * 2.8f) * 3f
            expression == CharacterExpression.SPEECH_RALLY -> -138f + sin(t * 6.0f) * 16f
            expression == CharacterExpression.ANGRY_WARNING -> -112f + sin(t * 7.8f) * 14f
            expression == CharacterExpression.HAPPY -> -118f + sin(t * 4.6f) * 10f
            expression == CharacterExpression.SAD_CRYING -> -10f + sin(t * 1.8f) * 2f
            expression == CharacterExpression.WORKING_ACTION -> -62f + sin(t * 6.5f) * 22f
            walking -> stride * 20f
            sitting && isSpeaking -> -52f + sin(t * 4.4f) * 15f
            sitting -> -22f + sin(t * 1.8f) * 3f
            isSpeaking -> -44f + sin(t * 4.6f) * 17f
            else -> -12f + sin(t * 2.0f) * 4f
        }
        canvas.save()
        canvas.translate(torsoW * 0.48f, shoulderY + h * 0.02f)
        canvas.rotate(rightArmAngle)
        paint.color = spec.topHex
        canvas.drawRoundRect(RectF(-armW / 2f, 0f, armW / 2f, armLen * 0.86f), armW / 2f, armW / 2f, paint)
        val handY = armLen * 0.90f
        if (spec.hasBangles) {
            paint.color = 0xFFFACC15.toInt()
            canvas.drawRect(-armW * 0.56f, armLen * 0.72f, armW * 0.56f, armLen * 0.82f, paint)
        }
        paint.color = spec.skinHex
        canvas.drawCircle(0f, handY, armW * 0.56f, paint)
        if (onPhoneCall) {
            val ps = h * 0.095f
            paint.color = 0xFF0F172A.toInt()
            canvas.drawRoundRect(RectF(-ps * 0.30f, handY - ps * 0.55f, ps * 0.30f, handY + ps * 0.45f), 8f, 8f, paint)
            paint.color = 0xFF38BDF8.toInt()
            canvas.drawRoundRect(RectF(-ps * 0.22f, handY - ps * 0.44f, ps * 0.22f, handY + ps * 0.32f), 5f, 5f, paint)
            // Subtle pulsing voice signal wave beside phone
            val waveP = (t * 2.2f) % 1f
            stroke.color = Color.argb(((1f - waveP) * 200).toInt(), 56, 189, 248)
            stroke.strokeWidth = 3f
            canvas.drawCircle(ps * 0.35f, handY - ps * 0.1f, ps * (0.28f + waveP * 0.52f), stroke)
        } else {
            drawPropInHand(canvas, spec.prop, 0f, handY, h * 0.11f, paint, stroke)
        }
        canvas.restore()

        if (spec.prop == PropType.STETHOSCOPE) {
            stroke.color = 0xFF0F172A.toInt(); stroke.strokeWidth = h * 0.014f
            canvas.drawArc(RectF(-torsoW * 0.28f, shoulderY - h * 0.02f, torsoW * 0.28f, shoulderY + h * 0.16f), 0f, 180f, false, stroke)
            paint.color = 0xFF94A3B8.toInt()
            canvas.drawCircle(0f, shoulderY + h * 0.18f, h * 0.026f, paint)
        }

        canvas.restore()
    }

    private fun drawHeadgear(canvas: Canvas, spec: RoleSpec, headR: Float, paint: Paint, stroke: Paint, path: Path) {
        when (spec.headgear) {
            Headgear.TUPI -> {
                paint.color = 0xFFFFFFFF.toInt()
                canvas.drawArc(RectF(-headR * 0.92f, -headR * 1.15f, headR * 0.92f, headR * 0.08f), 180f, 180f, true, paint)
                stroke.color = 0xFF94A3B8.toInt(); stroke.strokeWidth = 2.5f
                canvas.drawLine(-headR * 0.92f, -headR * 0.52f, headR * 0.92f, -headR * 0.52f, stroke)
            }
            Headgear.TURBAN -> {
                paint.color = 0xFFF8FAFC.toInt()
                canvas.drawRoundRect(RectF(-headR * 1.15f, -headR * 1.35f, headR * 1.15f, -headR * 0.35f), headR * 0.45f, headR * 0.45f, paint)
                stroke.color = 0xFF10B981.toInt(); stroke.strokeWidth = 3f
                canvas.drawLine(-headR * 1.05f, -headR * 0.85f, headR * 1.05f, -headR * 0.72f, stroke)
            }
            Headgear.POLICE_CAP, Headgear.PILOT_CAP, Headgear.WHITE_CAP -> {
                paint.color = when (spec.headgear) {
                    Headgear.WHITE_CAP -> 0xFFFFFFFF.toInt()
                    Headgear.PILOT_CAP -> 0xFF0F172A.toInt()
                    else -> 0xFF1E3A8A.toInt()
                }
                canvas.drawRoundRect(RectF(-headR * 1.05f, -headR * 1.25f, headR * 1.05f, -headR * 0.42f), 12f, 12f, paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawRect(-headR * 0.95f, -headR * 0.52f, headR * 1.10f, -headR * 0.34f, paint)
                paint.color = 0xFFFACC15.toInt()
                canvas.drawCircle(0f, -headR * 0.85f, headR * 0.20f, paint)
            }
            Headgear.BERET_RED_GREEN -> {
                paint.color = 0xFFDC2626.toInt()
                canvas.drawArc(RectF(-headR * 1.10f, -headR * 1.30f, headR * 1.10f, -headR * 0.20f), 180f, 180f, true, paint)
                paint.color = 0xFF006A4E.toInt()
                canvas.drawRect(-headR * 0.98f, -headR * 0.60f, headR * 0.98f, -headR * 0.42f, paint)
            }
            Headgear.BANDANA_BLACK, Headgear.BANDANA_PARTY -> {
                paint.color = if (spec.headgear == Headgear.BANDANA_BLACK) 0xFF09090B.toInt() else spec.accentHex
                canvas.drawRoundRect(RectF(-headR * 1.05f, -headR * 1.12f, headR * 1.05f, -headR * 0.44f), 12f, 12f, paint)
            }
            Headgear.MATAL_HAT -> {
                paint.color = 0xFFD97706.toInt()
                path.reset(); path.moveTo(-headR * 1.65f, -headR * 0.45f)
                path.lineTo(0f, -headR * 1.48f); path.lineTo(headR * 1.65f, -headR * 0.45f); path.close()
                canvas.drawPath(path, paint)
            }
            Headgear.ARMY_HELMET, Headgear.FIRE_HELMET, Headgear.HARD_HAT -> {
                paint.color = when (spec.headgear) {
                    Headgear.FIRE_HELMET -> 0xFFDC2626.toInt()
                    Headgear.HARD_HAT -> 0xFFFACC15.toInt()
                    else -> 0xFF14532D.toInt()
                }
                canvas.drawArc(RectF(-headR * 1.12f, -headR * 1.25f, headR * 1.12f, headR * 0.12f), 180f, 180f, true, paint)
                canvas.drawRect(-headR * 1.18f, -headR * 0.56f, headR * 1.18f, -headR * 0.40f, paint)
            }
            Headgear.GRAD_CAP -> {
                paint.color = 0xFF0F172A.toInt()
                path.reset(); path.moveTo(0f, -headR * 1.38f); path.lineTo(headR * 1.35f, -headR * 0.90f)
                path.lineTo(0f, -headR * 0.52f); path.lineTo(-headR * 1.35f, -headR * 0.90f); path.close()
                canvas.drawPath(path, paint)
                stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 3f
                canvas.drawLine(headR * 1.10f, -headR * 0.86f, headR * 1.10f, -headR * 0.25f, stroke)
            }
            Headgear.GAMCHA_HEAD -> {
                paint.color = 0xFFDC2626.toInt()
                canvas.drawRoundRect(RectF(-headR * 1.02f, -headR * 0.98f, headR * 1.02f, -headR * 0.48f), 10f, 10f, paint)
                paint.color = 0xFFFFFFFF.toInt()
                canvas.drawRect(-headR * 0.98f, -headR * 0.78f, headR * 0.98f, -headR * 0.66f, paint)
            }
            Headgear.CROWN -> {
                paint.color = 0xFFFACC15.toInt()
                path.reset(); path.moveTo(-headR * 0.85f, -headR * 0.55f); path.lineTo(-headR * 0.95f, -headR * 1.35f)
                path.lineTo(-headR * 0.35f, -headR * 0.92f); path.lineTo(0f, -headR * 1.50f)
                path.lineTo(headR * 0.35f, -headR * 0.92f); path.lineTo(headR * 0.95f, -headR * 1.35f)
                path.lineTo(headR * 0.85f, -headR * 0.55f); path.close()
                canvas.drawPath(path, paint)
                paint.color = 0xFFDC2626.toInt()
                canvas.drawCircle(0f, -headR * 0.90f, headR * 0.14f, paint)
            }
            Headgear.HEADSET -> {
                stroke.color = 0xFF0F172A.toInt(); stroke.strokeWidth = headR * 0.16f
                canvas.drawArc(RectF(-headR * 1.04f, -headR * 1.12f, headR * 1.04f, headR * 0.6f), 180f, 180f, false, stroke)
                paint.color = 0xFF22D3EE.toInt()
                canvas.drawRoundRect(RectF(-headR * 1.18f, -headR * 0.18f, -headR * 0.82f, headR * 0.30f), 8f, 8f, paint)
                canvas.drawRoundRect(RectF(headR * 0.82f, -headR * 0.18f, headR * 1.18f, headR * 0.30f), 8f, 8f, paint)
            }
            Headgear.SPORT_BAND -> {
                paint.color = spec.accentHex
                canvas.drawRect(-headR * 0.96f, -headR * 0.72f, headR * 0.96f, -headR * 0.50f, paint)
            }
            Headgear.NONE -> {
                paint.color = spec.hairHex
                canvas.drawArc(RectF(-headR * 0.96f, -headR * 1.05f, headR * 0.96f, -headR * 0.08f), 180f, 180f, true, paint)
            }
            else -> {}
        }
    }

    private fun drawPropInHand(canvas: Canvas, prop: PropType, x: Float, y: Float, s: Float, paint: Paint, stroke: Paint) {
        when (prop) {
            PropType.MIC -> {
                paint.color = 0xFF0F172A.toInt(); canvas.drawRect(x - s * 0.10f, y - s * 0.55f, x + s * 0.10f, y + s * 0.15f, paint)
                paint.color = 0xFF64748B.toInt(); canvas.drawCircle(x, y - s * 0.65f, s * 0.24f, paint)
            }
            PropType.LAPTOP -> {
                paint.color = 0xFF334155.toInt(); canvas.drawRoundRect(RectF(x - s * 0.48f, y - s * 0.42f, x + s * 0.48f, y + s * 0.10f), 6f, 6f, paint)
                paint.color = 0xFF22D3EE.toInt(); canvas.drawRect(x - s * 0.38f, y - s * 0.34f, x + s * 0.38f, y + s * 0.02f, paint)
            }
            PropType.PHONE, PropType.WALKIE_TALKIE -> {
                paint.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(RectF(x - s * 0.18f, y - s * 0.42f, x + s * 0.18f, y + s * 0.12f), 5f, 5f, paint)
                paint.color = if (prop == PropType.PHONE) 0xFF38BDF8.toInt() else 0xFF22C55E.toInt()
                canvas.drawRect(x - s * 0.13f, y - s * 0.35f, x + s * 0.13f, y + s * 0.04f, paint)
            }
            PropType.NID_CARD -> {
                paint.color = 0xFFFFFFFF.toInt(); canvas.drawRoundRect(RectF(x - s * 0.40f, y - s * 0.32f, x + s * 0.40f, y + s * 0.22f), 5f, 5f, paint)
                paint.color = 0xFF006A4E.toInt(); canvas.drawRect(x - s * 0.38f, y - s * 0.30f, x + s * 0.38f, y - s * 0.14f, paint)
                paint.color = 0xFF38BDF8.toInt(); canvas.drawRect(x - s * 0.30f, y - s * 0.08f, x - s * 0.06f, y + s * 0.14f, paint)
            }
            PropType.BOOK_BAG, PropType.CLIPBOARD_FILE, PropType.TASBIH_KITAB -> {
                paint.color = if (prop == PropType.TASBIH_KITAB) 0xFF065F46.toInt() else 0xFF2563EB.toInt()
                canvas.drawRoundRect(RectF(x - s * 0.36f, y - s * 0.30f, x + s * 0.36f, y + s * 0.28f), 6f, 6f, paint)
                paint.color = 0xFFFFE600.toInt(); canvas.drawRect(x - s * 0.26f, y - s * 0.10f, x + s * 0.26f, y + s * 0.06f, paint)
            }
            PropType.BANNER_PLACARD -> {
                stroke.color = 0xFF92400E.toInt(); stroke.strokeWidth = s * 0.12f
                canvas.drawLine(x, y + s * 0.32f, x, y - s * 0.72f, stroke)
                paint.color = 0xFFDC2626.toInt(); canvas.drawRoundRect(RectF(x - s * 0.56f, y - s * 1.18f, x + s * 0.56f, y - s * 0.56f), 6f, 6f, paint)
                paint.color = 0xFFFDE047.toInt(); canvas.drawRect(x - s * 0.42f, y - s * 0.94f, x + s * 0.42f, y - s * 0.80f, paint)
            }
            PropType.SHIELD -> {
                paint.color = 0xFF1D4ED8.toInt(); canvas.drawRoundRect(RectF(x - s * 0.34f, y - s * 0.44f, x + s * 0.34f, y + s * 0.28f), 14f, 14f, paint)
                stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 3f
                canvas.drawRoundRect(RectF(x - s * 0.34f, y - s * 0.44f, x + s * 0.34f, y + s * 0.28f), 14f, 14f, stroke)
            }
            PropType.TROPHY -> {
                paint.color = 0xFFFACC15.toInt()
                canvas.drawRoundRect(RectF(x - s * 0.28f, y - s * 0.56f, x + s * 0.28f, y - s * 0.08f), 8f, 8f, paint)
                canvas.drawRect(x - s * 0.10f, y - s * 0.08f, x + s * 0.10f, y + s * 0.14f, paint)
                canvas.drawRect(x - s * 0.24f, y + s * 0.12f, x + s * 0.24f, y + s * 0.24f, paint)
            }
            PropType.MONEY_BAG, PropType.CASH_BUNDLE, PropType.CANVAS_SACK -> {
                paint.color = if (prop == PropType.CANVAS_SACK) 0xFF78350F.toInt() else 0xFF10B981.toInt()
                canvas.drawCircle(x, y + s * 0.04f, s * 0.32f, paint)
                paint.color = 0xFFFDE047.toInt(); paint.textAlign = Paint.Align.CENTER; paint.textSize = s * 0.42f; paint.isFakeBoldText = true
                canvas.drawText("৳", x, y + s * 0.18f, paint)
            }
            PropType.GAVEL, PropType.WRENCH, PropType.OAR, PropType.PLOUGH, PropType.SWORD_STAFF,
            PropType.FLAG_STAFF, PropType.WALKING_STICK, PropType.BROOM, PropType.CRICKET_BAT,
            PropType.RIFLE, PropType.WATER_HOSE, PropType.RED_GREEN_FLAG -> {
                stroke.color = when (prop) {
                    PropType.WRENCH, PropType.RIFLE -> 0xFF475569.toInt()
                    PropType.WATER_HOSE -> 0xFFDC2626.toInt()
                    else -> 0xFF92400E.toInt()
                }
                stroke.strokeWidth = s * 0.14f
                canvas.drawLine(x, y + s * 0.42f, x, y - s * 0.85f, stroke)
                if (prop == PropType.FLAG_STAFF || prop == PropType.RED_GREEN_FLAG) {
                    paint.color = 0xFF006A4E.toInt(); canvas.drawRect(x, y - s * 0.85f, x + s * 0.65f, y - s * 0.45f, paint)
                    paint.color = 0xFFF42A41.toInt(); canvas.drawCircle(x + s * 0.30f, y - s * 0.65f, s * 0.12f, paint)
                }
            }
            PropType.FOOTBALL -> {
                paint.color = 0xFFFFFFFF.toInt(); canvas.drawCircle(x, y, s * 0.28f, paint)
                paint.color = 0xFF0F172A.toInt(); canvas.drawCircle(x, y, s * 0.11f, paint)
            }
            PropType.BRIEFCASE, PropType.MEDICAL_KIT, PropType.FIRST_AID, PropType.RELIEF_PACK -> {
                paint.color = when (prop) {
                    PropType.MEDICAL_KIT, PropType.FIRST_AID -> 0xFFFFFFFF.toInt()
                    PropType.RELIEF_PACK -> 0xFF10B981.toInt()
                    else -> 0xFF78350F.toInt()
                }
                canvas.drawRoundRect(RectF(x - s * 0.36f, y - s * 0.10f, x + s * 0.36f, y + s * 0.38f), 6f, 6f, paint)
                if (prop == PropType.MEDICAL_KIT || prop == PropType.FIRST_AID) {
                    paint.color = 0xFFDC2626.toInt()
                    canvas.drawRect(x - s * 0.08f, y + s * 0.02f, x + s * 0.08f, y + s * 0.28f, paint)
                    canvas.drawRect(x - s * 0.18f, y + s * 0.11f, x + s * 0.18f, y + s * 0.19f, paint)
                }
            }
            PropType.TEA_CUP -> {
                paint.color = 0xFFFFFFFF.toInt(); canvas.drawRoundRect(RectF(x - s * 0.22f, y - s * 0.18f, x + s * 0.22f, y + s * 0.18f), 6f, 6f, paint)
                paint.color = 0xFFB45309.toInt(); canvas.drawRect(x - s * 0.16f, y - s * 0.12f, x + s * 0.16f, y + s * 0.02f, paint)
            }
            PropType.BEGGAR_BOWL -> {
                paint.color = 0xFFD6D3D1.toInt()
                canvas.drawArc(RectF(x - s * 0.34f, y - s * 0.10f, x + s * 0.34f, y + s * 0.28f), 0f, 180f, true, paint)
            }
            PropType.MAGNIFYING_GLASS -> {
                stroke.color = 0xFF0F172A.toInt(); stroke.strokeWidth = s * 0.10f
                canvas.drawCircle(x, y - s * 0.35f, s * 0.24f, stroke)
                canvas.drawLine(x, y - s * 0.10f, x, y + s * 0.22f, stroke)
            }
            else -> {}
        }
    }

    private fun darkenColor(color: Int, factor: Float): Int = Color.rgb(
        (Color.red(color) * factor).toInt().coerceIn(0, 255),
        (Color.green(color) * factor).toInt().coerceIn(0, 255),
        (Color.blue(color) * factor).toInt().coerceIn(0, 255)
    )
}
