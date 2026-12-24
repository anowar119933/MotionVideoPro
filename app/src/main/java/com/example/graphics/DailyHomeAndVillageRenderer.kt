package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.DailyLifeScenePreset
import com.example.data.ExplicitGender
import com.example.data.ScriptGenderGuard
import kotlin.math.abs
import kotlin.math.sin

/**
 * Section 17: Open-Scene Procedural Renderer for Everyday Home Life, Chores, Cooking,
 * Sleeping/Resting, Dining Positions, Backyard Poultry & Pet Care, and Village Road/Tea Stall Adda.
 *
 * Strictly enforces [ScriptGenderGuard] so no unmentioned female or male actor ever appears.
 */
object DailyHomeAndVillageRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private val rect = RectF()

    fun drawDailyScene(
        canvas: Canvas,
        zone: RectF,
        preset: DailyLifeScenePreset,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        presenterRoleId: String = "",
        genderHint: ExplicitGender = ExplicitGender.NONE
    ) {
        canvas.save()
        canvas.clipRect(zone)

        val floorY = zone.bottom - 12f
        val actorH = (zone.height() * 0.72f).coerceIn(96f, zone.height() * 0.84f)
        val mainRole = pickSafeRole(presenterRoleId, "after_customer", genderHint)
        val helperRole = pickSafeRole(
            if (genderHint == ExplicitGender.FEMALE_ONLY) "mother" else "after_customer",
            "after_customer",
            genderHint
        )

        when (preset) {
            DailyLifeScenePreset.MAIN_GATE_OPEN_CLOSE -> drawMainGateScene(canvas, zone, floorY, actorH, mainRole, t, beat)
            DailyLifeScenePreset.DOORBELL_RING_WAIT -> drawDoorbellScene(canvas, zone, floorY, actorH, mainRole, t, beat)
            DailyLifeScenePreset.DOOR_KNOCK_GREET -> drawDoorKnockScene(canvas, zone, floorY, actorH, mainRole, t, beat)
            DailyLifeScenePreset.WINDOW_CURTAIN_MORNING -> drawWindowCurtainScene(canvas, zone, floorY, actorH, mainRole, t, beat)
            DailyLifeScenePreset.SHOES_OFF_TUBEWELL_WASH -> drawTubewellWashScene(canvas, zone, floorY, actorH, mainRole, t, beat)
            DailyLifeScenePreset.SWEEP_MOP_FLOOR -> drawSweepMopScene(canvas, zone, floorY, actorH, mainRole, t, beat)
            DailyLifeScenePreset.MAKE_BED_WARDROBE_LAUNDRY -> drawBedLaundryScene(canvas, zone, floorY, actorH, mainRole, t, beat)
            DailyLifeScenePreset.KITCHEN_COOKING_CLAY_GAS -> drawKitchenCookingScene(canvas, zone, floorY, actorH, mainRole, t, beat)
            DailyLifeScenePreset.SLEEPING_ON_BED -> drawSleepingBedScene(canvas, zone, floorY, mainRole, t, tf)
            DailyLifeScenePreset.MORNING_ALARM_STRETCH -> drawMorningAlarmScene(canvas, zone, floorY, actorH, mainRole, t, beat)
            DailyLifeScenePreset.SOFA_TV_TEA_REST -> drawSofaTvRestScene(canvas, zone, floorY, actorH, mainRole, t, beat)
            DailyLifeScenePreset.DINING_TABLE_FAMILY -> drawDiningTableScene(canvas, zone, floorY, actorH, mainRole, helperRole, t, beat)
            DailyLifeScenePreset.FLOOR_MAT_DINING -> drawFloorMatDiningScene(canvas, zone, floorY, actorH, mainRole, helperRole, t, beat)
            DailyLifeScenePreset.COURTYARD_DINING_SNACK -> drawCourtyardDiningScene(canvas, zone, floorY, actorH, mainRole, helperRole, t, beat)
            DailyLifeScenePreset.BACKYARD_POULTRY_FEEDING -> drawBackyardPoultryScene(canvas, zone, floorY, actorH, mainRole, t, beat)
            DailyLifeScenePreset.COW_BATH_PET_CARE -> drawCowBathPetScene(canvas, zone, floorY, actorH, mainRole, t, beat)
            DailyLifeScenePreset.VILLAGE_PATH_WALK_GOSSIP -> drawVillagePathWalkScene(canvas, zone, floorY, actorH, mainRole, helperRole, progress, t, beat)
            DailyLifeScenePreset.POND_GHAT_WATER_TALK -> drawPondGhatScene(canvas, zone, floorY, actorH, mainRole, helperRole, t, beat)
            DailyLifeScenePreset.TEA_STALL_SHOP_ADDA -> drawTeaStallAddaScene(canvas, zone, floorY, actorH, mainRole, helperRole, t, beat, tf)
        }

        drawPill(canvas, zone.left + 12f, zone.top + 10f, preset.labelBn, preset.primaryHex, tf)
        canvas.restore()
    }

    private fun pickSafeRole(preferred: String, fallback: String, genderHint: ExplicitGender): String {
        val raw = if (preferred.isNotBlank() && preferred != "narrator") preferred else fallback
        return ScriptGenderGuard.enforceRoleGender(raw, genderHint)
    }

    private fun drawSkyFloor(canvas: Canvas, zone: RectF, topHex: Int, botHex: Int, floorHex: Int, horizonRatio: Float = 0.60f) {
        val hY = zone.top + zone.height() * horizonRatio
        p.shader = LinearGradient(zone.left, zone.top, zone.left, hY, intArrayOf(topHex, botHex), null, Shader.TileMode.CLAMP)
        canvas.drawRect(zone, p); p.shader = null
        p.color = floorHex; canvas.drawRect(zone.left, hY, zone.right, zone.bottom, p)
    }

    private fun drawRoom(canvas: Canvas, zone: RectF, wallHex: Int, floorHex: Int) {
        val fY = zone.top + zone.height() * 0.64f
        p.color = wallHex; canvas.drawRect(zone, p)
        p.color = floorHex; canvas.drawRect(zone.left, fY, zone.right, zone.bottom, p)
        p.color = 0x33000000; canvas.drawRect(zone.left, fY, zone.right, fY + 4f, p)
    }

    private fun drawActor(
        canvas: Canvas, roleId: String, cx: Float, floorY: Float, h: Float,
        t: Float, beat: Float, expr: CharacterExpression,
        walking: Boolean = false, speaking: Boolean = true,
        pose: CharacterPose = CharacterPose.STANDING, propKey: String = "", greet: Boolean = false
    ) {
        p.color = 0x44000000
        canvas.drawOval(RectF(cx - h * 0.22f, floorY - 6f, cx + h * 0.22f, floorY + 6f), p)
        FullBodyCharacterRig.drawFullBody(
            canvas = canvas, spec = FullBodyCharacterRig.findById(roleId),
            cx = cx, cy = floorY - h * 0.46f, totalHeight = h,
            t = t, beat = beat, expression = expr,
            isWalking = walking, isSpeaking = speaking, raisedGreetingHand = greet,
            pose = pose, heldPropKey = propKey
        )
    }

    private fun drawMainGateScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, role: String, t: Float, beat: Float) {
        drawSkyFloor(canvas, zone, 0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFF64748B.toInt())
        // Boundary pillars + animated swinging iron gate
        val gx = zone.left + zone.width() * 0.44f
        p.color = 0xFFE2E8F0.toInt()
        canvas.drawRect(gx - 18f, zone.top + 38f, gx, floorY, p)
        canvas.drawRect(zone.right - 34f, zone.top + 38f, zone.right - 16f, floorY, p)
        val openAmt = (sin(t * 1.4f) * 0.5f + 0.5f) * 42f
        p.color = 0xFF1E293B.toInt()
        canvas.drawRect(gx, zone.top + 54f, zone.right - 34f - openAmt, floorY - 4f, p)
        sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 3f
        var bx = gx + 14f
        while (bx < zone.right - 42f - openAmt) {
            canvas.drawLine(bx, zone.top + 56f, bx, floorY - 6f, sp)
            bx += 20f
        }
        drawActor(canvas, role, zone.left + zone.width() * 0.28f, floorY, h, t, beat, CharacterExpression.HAPPY, walking = true, greet = true)
    }

    private fun drawDoorbellScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, role: String, t: Float, beat: Float) {
        drawRoom(canvas, zone, 0xFF334155.toInt(), 0xFF475569.toInt())
        val dx = zone.left + zone.width() * 0.56f
        p.color = 0xFF78350F.toInt(); canvas.drawRoundRect(RectF(dx, zone.top + 34f, zone.right - 26f, floorY - 4f), 8f, 8f, p)
        // Glowing doorbell switch + animated sound rings
        val bellX = dx - 28f
        val bellY = zone.top + zone.height() * 0.44f
        p.color = 0xFFF8FAFC.toInt(); canvas.drawRoundRect(RectF(bellX - 10f, bellY - 14f, bellX + 10f, bellY + 14f), 5f, 5f, p)
        p.color = 0xFF38BDF8.toInt(); canvas.drawCircle(bellX, bellY, 5f, p)
        sp.color = 0xAA38BDF8.toInt(); sp.strokeWidth = 2.4f
        val rr = 12f + (t * 28f) % 28f
        canvas.drawCircle(bellX, bellY, rr, sp)
        drawActor(canvas, role, zone.left + zone.width() * 0.30f, floorY, h, t, beat, CharacterExpression.EXPLAINING, greet = true)
    }

    private fun drawDoorKnockScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, role: String, t: Float, beat: Float) {
        drawRoom(canvas, zone, 0xFF1E293B.toInt(), 0xFF334155.toInt())
        val dx = zone.left + zone.width() * 0.52f
        p.color = 0xFF92400E.toInt(); canvas.drawRoundRect(RectF(dx, zone.top + 34f, zone.right - 26f, floorY - 4f), 6f, 6f, p)
        p.color = 0xFFFACC15.toInt(); canvas.drawCircle(dx + 18f, zone.centerY(), 6f, p)
        val knockPulse = abs(sin(t * 7f)) * 12f
        sp.color = 0xFFFDE047.toInt(); sp.strokeWidth = 2.5f
        canvas.drawCircle(dx + 28f, zone.centerY() - 28f, 10f + knockPulse, sp)
        drawActor(canvas, role, zone.left + zone.width() * 0.32f, floorY, h, t, beat, CharacterExpression.HAPPY, greet = true)
    }

    private fun drawWindowCurtainScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, role: String, t: Float, beat: Float) {
        drawRoom(canvas, zone, 0xFF1E3A8A.toInt(), 0xFF475569.toInt())
        val wx = zone.left + zone.width() * 0.48f
        val wy = zone.top + 38f
        val wr = zone.right - 26f
        val wb = zone.top + zone.height() * 0.56f
        p.color = 0xFF38BDF8.toInt(); canvas.drawRect(wx, wy, wr, wb, p)
        p.color = 0xFFFDE047.toInt(); canvas.drawCircle(wr - 36f, wy + 34f, 18f, p)
        // Parting curtains
        val slide = (sin(t * 1.4f) * 0.5f + 0.5f) * 28f
        p.color = 0xFFEC4899.toInt()
        canvas.drawRect(wx, wy, wx + 40f - slide, wb, p)
        canvas.drawRect(wr - 40f + slide, wy, wr, wb, p)
        drawActor(canvas, role, zone.left + zone.width() * 0.28f, floorY, h, t, beat, CharacterExpression.HAPPY, greet = true)
    }

    private fun drawTubewellWashScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, role: String, t: Float, beat: Float) {
        drawSkyFloor(canvas, zone, 0xFF0EA5E9.toInt(), 0xFFDCFCE7.toInt(), 0xFF475569.toInt())
        val tx = zone.left + zone.width() * 0.68f
        p.color = 0xFF16A34A.toInt(); canvas.drawRect(tx - 10f, floorY - 76f, tx + 10f, floorY, p)
        p.color = 0xFF15803D.toInt(); canvas.drawRect(tx - 24f, floorY - 66f, tx - 8f, floorY - 56f, p)
        // Animated water splash + handle pump
        sp.color = 0xFF334155.toInt(); sp.strokeWidth = 6f
        canvas.drawLine(tx + 8f, floorY - 72f, tx + 42f, floorY - 82f + sin(t * 6f) * 14f, sp)
        p.color = 0xFF7DD3FC.toInt()
        canvas.drawRect(tx - 26f, floorY - 56f, tx - 20f, floorY - 10f, p)
        drawActor(canvas, role, zone.left + zone.width() * 0.30f, floorY, h, t, beat, CharacterExpression.WORKING_ACTION, propKey = "clay_pitcher")
    }

    private fun drawSweepMopScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, role: String, t: Float, beat: Float) {
        drawRoom(canvas, zone, 0xFF1E293B.toInt(), 0xFFCBD5E1.toInt())
        // Mop bucket & sparkling floor patch
        p.color = 0xFF0284C7.toInt(); canvas.drawRoundRect(RectF(zone.right - 88f, floorY - 46f, zone.right - 34f, floorY - 6f), 8f, 8f, p)
        p.color = 0xAA38BDF8.toInt(); canvas.drawCircle(zone.centerX() + sin(t * 3f) * 18f, floorY - 16f, 20f, p)
        drawActor(canvas, role, zone.left + zone.width() * 0.32f, floorY, h, t, beat, CharacterExpression.WORKING_ACTION, walking = true, pose = CharacterPose.WORKING_FARM, propKey = "broom")
    }

    private fun drawBedLaundryScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, role: String, t: Float, beat: Float) {
        drawSkyFloor(canvas, zone, 0xFF38BDF8.toInt(), 0xFFF3E8FF.toInt(), 0xFF475569.toInt())
        // Clothesline with swaying laundry
        sp.color = 0xFF94A3B8.toInt(); sp.strokeWidth = 3f
        val ly = zone.top + zone.height() * 0.34f
        canvas.drawLine(zone.left + zone.width() * 0.38f, ly, zone.right - 14f, ly, sp)
        val cColors = listOf(0xFFEC4899.toInt(), 0xFF38BDF8.toInt(), 0xFFFACC15.toInt())
        for (i in 0..2) {
            val cx = zone.left + zone.width() * (0.46f + i * 0.16f) + sin(t * 2.5f + i) * 4f
            p.color = cColors[i]; canvas.drawRoundRect(RectF(cx - 18f, ly + 2f, cx + 18f, ly + 50f), 4f, 4f, p)
        }
        drawActor(canvas, role, zone.left + zone.width() * 0.24f, floorY, h, t, beat, CharacterExpression.HAPPY, propKey = "clothes_iron")
    }

    private fun drawKitchenCookingScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, role: String, t: Float, beat: Float) {
        drawRoom(canvas, zone, 0xFF431407.toInt(), 0xFF292524.toInt())
        val counterY = floorY - 58f
        p.color = 0xFF78350F.toInt(); canvas.drawRoundRect(RectF(zone.left + zone.width() * 0.42f, counterY, zone.right - 14f, floorY - 8f), 8f, 8f, p)
        // Stove flame + steaming cooking pot
        p.color = 0xFFF97316.toInt(); canvas.drawCircle(zone.right - 74f, counterY - 4f, 12f + sin(t * 9f) * 2f, p)
        p.color = 0xFF475569.toInt(); canvas.drawRoundRect(RectF(zone.right - 102f, counterY - 34f, zone.right - 46f, counterY - 6f), 6f, 6f, p)
        sp.color = 0xBBFFFFFF.toInt(); sp.strokeWidth = 2.5f
        for (i in -1..1) {
            val sx = zone.right - 74f + i * 10f + sin(t * 4f + i) * 4f
            canvas.drawLine(sx, counterY - 38f, sx, counterY - 66f, sp)
        }
        drawActor(canvas, role, zone.left + zone.width() * 0.28f, floorY, h, t, beat, CharacterExpression.HAPPY, pose = CharacterPose.COOKING, propKey = "spatula_khunti")
    }

    private fun drawSleepingBedScene(canvas: Canvas, zone: RectF, floorY: Float, role: String, t: Float, tf: Typeface) {
        drawRoom(canvas, zone, 0xFF0F172A.toInt(), 0xFF1E293B.toInt())
        // Wooden bed frame + pillow + kantha blanket + mosquito net tent outline
        val bl = zone.left + zone.width() * 0.16f
        val br = zone.right - zone.width() * 0.16f
        val bt = floorY - 64f
        p.color = 0xFF78350F.toInt(); canvas.drawRoundRect(RectF(bl, bt, br, floorY - 6f), 10f, 10f, p)
        p.color = Color.WHITE; canvas.drawRoundRect(RectF(bl + 12f, bt - 18f, bl + 72f, bt + 8f), 8f, 8f, p)
        p.color = 0xFF3B82F6.toInt(); canvas.drawRoundRect(RectF(bl + 64f, bt - 12f, br - 16f, bt + 26f), 12f, 12f, p)
        // Head resting on pillow
        p.color = 0xFFFDE68A.toInt(); canvas.drawCircle(bl + 46f, bt - 20f, 18f, p)
        // Translucent mosquito net sheen
        p.color = 0x22FFFFFF; canvas.drawRect(bl - 6f, zone.top + 38f, br + 6f, floorY - 12f, p)
        // Floating animated Zzz
        p.typeface = tf; p.isFakeBoldText = true; p.color = 0xFF93C5FD.toInt(); p.textSize = 18f
        val rise = (t * 24f) % 44f
        canvas.drawText("Zzz", bl + 88f, bt - 34f - rise, p)
        p.textSize = 13f
        canvas.drawText("z", bl + 118f, bt - 52f - rise * 0.7f, p)
    }

    private fun drawMorningAlarmScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, role: String, t: Float, beat: Float) {
        drawRoom(canvas, zone, 0xFF78350F.toInt(), 0xFF451A03.toInt())
        val shake = sin(t * 18f) * 3f
        val cx = zone.right - 74f + shake
        val cy = floorY - 58f
        p.color = 0xFFEF4444.toInt(); canvas.drawCircle(cx, cy, 22f, p)
        p.color = Color.WHITE; canvas.drawCircle(cx, cy, 16f, p)
        sp.color = 0xFFFDE047.toInt(); sp.strokeWidth = 2.6f
        canvas.drawArc(RectF(cx - 32f, cy - 32f, cx + 32f, cy + 32f), 210f, 120f, false, sp)
        drawActor(canvas, role, zone.left + zone.width() * 0.34f, floorY, h, t, beat, CharacterExpression.THINKING_CONFUSED, greet = true, propKey = "alarm_clock")
    }

    private fun drawSofaTvRestScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, role: String, t: Float, beat: Float) {
        drawRoom(canvas, zone, 0xFF1E293B.toInt(), 0xFF334155.toInt())
        // Glowing TV screen on right
        p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(RectF(zone.right - 126f, zone.top + 46f, zone.right - 18f, zone.top + 116f), 8f, 8f, p)
        p.color = 0xFF0284C7.toInt(); canvas.drawRect(zone.right - 118f, zone.top + 54f, zone.right - 26f, zone.top + 108f, p)
        // Cozy sofa on left
        p.color = 0xFFB45309.toInt(); canvas.drawRoundRect(RectF(zone.left + 16f, floorY - 62f, zone.centerX(), floorY - 10f), 12f, 12f, p)
        drawActor(canvas, role, zone.left + zone.width() * 0.28f, floorY, h * 0.96f, t, beat, CharacterExpression.HAPPY, pose = CharacterPose.DRINKING_TEA, propKey = "tea_cup_saucer")
    }

    private fun drawDiningTableScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, r1: String, r2: String, t: Float, beat: Float) {
        drawRoom(canvas, zone, 0xFF451A03.toInt(), 0xFF292524.toInt())
        val tx = zone.centerX()
        val ty = floorY - 64f
        p.color = 0xFF92400E.toInt(); canvas.drawRoundRect(RectF(tx - 88f, ty, tx + 88f, ty + 14f), 6f, 6f, p)
        p.color = 0xFF78350F.toInt()
        canvas.drawRect(tx - 72f, ty + 14f, tx - 60f, floorY - 6f, p)
        canvas.drawRect(tx + 60f, ty + 14f, tx + 72f, floorY - 6f, p)
        // Steaming plates & curry bowls
        p.color = Color.WHITE
        canvas.drawOval(RectF(tx - 54f, ty - 10f, tx - 14f, ty + 4f), p)
        canvas.drawOval(RectF(tx + 14f, ty - 10f, tx + 54f, ty + 4f), p)
        p.color = 0xFFEA580C.toInt(); canvas.drawCircle(tx, ty - 6f, 12f, p)
        drawActor(canvas, r1, zone.left + zone.width() * 0.22f, floorY, h * 0.96f, t, beat, CharacterExpression.HAPPY, pose = CharacterPose.EATING_RICE, propKey = "food_plate")
        drawActor(canvas, r2, zone.right - zone.width() * 0.22f, floorY, h * 0.96f, t + 0.4f, beat, CharacterExpression.HAPPY, pose = CharacterPose.SITTING, propKey = "curry_bowl")
    }

    private fun drawFloorMatDiningScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, r1: String, r2: String, t: Float, beat: Float) {
        drawRoom(canvas, zone, 0xFF14532D.toInt(), 0xFF334155.toInt())
        // Woven Bengali Pati / Chatai mat on floor
        p.color = 0xFFD97706.toInt()
        canvas.drawRoundRect(RectF(zone.left + 28f, floorY - 26f, zone.right - 28f, floorY + 2f), 10f, 10f, p)
        p.color = Color.WHITE; canvas.drawOval(RectF(zone.centerX() - 28f, floorY - 30f, zone.centerX() + 28f, floorY - 12f), p)
        drawActor(canvas, r1, zone.left + zone.width() * 0.28f, floorY, h * 0.92f, t, beat, CharacterExpression.HAPPY, pose = CharacterPose.EATING_RICE, propKey = "food_plate")
        drawActor(canvas, r2, zone.right - zone.width() * 0.28f, floorY, h * 0.92f, t + 0.5f, beat, CharacterExpression.HAPPY, pose = CharacterPose.SITTING_GROUND, propKey = "water_jug_glass")
    }

    private fun drawCourtyardDiningScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, r1: String, r2: String, t: Float, beat: Float) {
        drawSkyFloor(canvas, zone, 0xFF0284C7.toInt(), 0xFFFEF3C7.toInt(), 0xFFB45309.toInt())
        p.color = 0xFFCA8A04.toInt()
        canvas.drawRoundRect(RectF(zone.left + 32f, floorY - 24f, zone.right - 32f, floorY + 2f), 10f, 10f, p)
        drawActor(canvas, r1, zone.left + zone.width() * 0.28f, floorY, h * 0.92f, t, beat, CharacterExpression.HAPPY, pose = CharacterPose.EATING_RICE, propKey = "food_plate")
        drawActor(canvas, r2, zone.right - zone.width() * 0.28f, floorY, h * 0.92f, t + 0.5f, beat, CharacterExpression.HAPPY, pose = CharacterPose.DRINKING_TEA, propKey = "tea_cup_saucer")
    }

    private fun drawBackyardPoultryScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, role: String, t: Float, beat: Float) {
        drawSkyFloor(canvas, zone, 0xFF0EA5E9.toInt(), 0xFFFEF9C3.toInt(), 0xFF15803D.toInt())
        // Scattered grains & pecking chickens/pigeons
        for (i in 0..4) {
            val cx = zone.left + zone.width() * (0.46f + i * 0.11f)
            val hop = abs(sin(t * 5f + i)) * 8f
            p.color = if (i % 2 == 0) Color.WHITE else 0xFFD97706.toInt()
            canvas.drawCircle(cx, floorY - 14f - hop, 10f, p)
            p.color = 0xFFF59E0B.toInt(); canvas.drawCircle(cx - 10f, floorY - 16f - hop, 3.5f, p)
        }
        drawActor(canvas, role, zone.left + zone.width() * 0.24f, floorY, h, t, beat, CharacterExpression.HAPPY, propKey = "bamboo_basket")
    }

    private fun drawCowBathPetScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, role: String, t: Float, beat: Float) {
        drawSkyFloor(canvas, zone, 0xFF38BDF8.toInt(), 0xFFDCFCE7.toInt(), 0xFF16A34A.toInt())
        // Hanging birdcage on right tree limb + cow beside manger
        sp.color = 0xFF78350F.toInt(); sp.strokeWidth = 5f
        canvas.drawLine(zone.right - 92f, zone.top + 36f, zone.right - 92f, zone.top + 66f, sp)
        p.color = 0xFFFACC15.toInt(); canvas.drawRoundRect(RectF(zone.right - 110f, zone.top + 66f, zone.right - 74f, zone.top + 108f), 10f, 10f, p)
        p.color = 0xFF22C55E.toInt(); canvas.drawCircle(zone.right - 92f, zone.top + 88f, 6f, p)
        // Friendly cow
        p.color = Color.WHITE; canvas.drawRoundRect(RectF(zone.centerX(), floorY - 54f, zone.right - 36f, floorY - 18f), 12f, 12f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(zone.centerX() - 4f, floorY - 48f, 11f, p)
        canvas.drawRect(zone.centerX() + 12f, floorY - 18f, zone.centerX() + 20f, floorY, p)
        canvas.drawRect(zone.right - 56f, floorY - 18f, zone.right - 48f, floorY, p)
        drawActor(canvas, role, zone.left + zone.width() * 0.24f, floorY, h, t, beat, CharacterExpression.HAPPY, propKey = "bucket_mug")
    }

    private fun drawVillagePathWalkScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, r1: String, r2: String, progress: Float, t: Float, beat: Float) {
        drawSkyFloor(canvas, zone, 0xFF0EA5E9.toInt(), 0xFFFEF3C7.toInt(), 0xFF15803D.toInt(), 0.54f)
        // Winding muddy village path
        p.color = 0xFFB45309.toInt()
        path.reset()
        path.moveTo(zone.left, floorY + 8f); path.lineTo(zone.right, floorY + 8f)
        path.lineTo(zone.right, zone.top + zone.height() * 0.58f); path.lineTo(zone.left, zone.top + zone.height() * 0.64f); path.close()
        canvas.drawPath(path, p)
        val drift = (progress * 38f)
        drawActor(canvas, r1, zone.left + zone.width() * 0.26f + drift, floorY, h, t, beat, CharacterExpression.HAPPY, walking = true, propKey = "bazaar_bag")
        drawActor(canvas, r2, zone.left + zone.width() * 0.58f + drift, floorY, h, t + 0.4f, beat, CharacterExpression.EXPLAINING, walking = true)
    }

    private fun drawPondGhatScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, r1: String, r2: String, t: Float, beat: Float) {
        drawSkyFloor(canvas, zone, 0xFF0284C7.toInt(), 0xFFBAE6FD.toInt(), 0xFF0369A1.toInt(), 0.52f)
        // Stepped concrete pond ghat on left
        p.color = 0xFF94A3B8.toInt()
        canvas.drawRect(zone.left, floorY - 34f, zone.centerX() + 18f, floorY + 4f, p)
        drawActor(canvas, r1, zone.left + zone.width() * 0.24f, floorY - 6f, h, t, beat, CharacterExpression.HAPPY, propKey = "clay_pitcher")
        drawActor(canvas, r2, zone.left + zone.width() * 0.62f, floorY - 6f, h, t + 0.5f, beat, CharacterExpression.EXPLAINING, propKey = "clay_pitcher")
    }

    private fun drawTeaStallAddaScene(canvas: Canvas, zone: RectF, floorY: Float, h: Float, r1: String, r2: String, t: Float, beat: Float, tf: Typeface) {
        drawRoom(canvas, zone, 0xFF7C2D12.toInt(), 0xFF292524.toInt())
        // Awning banner
        p.color = 0xFFFACC15.toInt(); canvas.drawRect(zone.left + 12f, zone.top + 32f, zone.right - 12f, zone.top + 56f, p)
        p.typeface = tf; p.isFakeBoldText = true; p.textSize = 11.5f; p.color = 0xFF7C2D12.toInt(); p.textAlign = Paint.Align.CENTER
        canvas.drawText("গ্রাম্য চায়ের দোকান ও আড্ডা", zone.centerX(), zone.top + 48f, p)
        // Wooden bench & steaming tea kettle
        p.color = 0xFF92400E.toInt(); canvas.drawRoundRect(RectF(zone.left + 20f, floorY - 46f, zone.right - 20f, floorY - 12f), 6f, 6f, p)
        p.color = 0xFFE2E8F0.toInt(); canvas.drawCircle(zone.centerX(), floorY - 56f, 12f, p)
        sp.color = 0xAAFFFFFF.toInt(); sp.strokeWidth = 2f
        canvas.drawLine(zone.centerX() + sin(t * 5f) * 3f, floorY - 70f, zone.centerX(), floorY - 92f, sp)
        drawActor(canvas, r1, zone.left + zone.width() * 0.26f, floorY, h * 0.96f, t, beat, CharacterExpression.HAPPY, pose = CharacterPose.DRINKING_TEA, propKey = "tea_cup_saucer")
        drawActor(canvas, r2, zone.right - zone.width() * 0.26f, floorY, h * 0.96f, t + 0.4f, beat, CharacterExpression.EXPLAINING, pose = CharacterPose.SITTING, propKey = "tea_cup_saucer")
    }

    private fun drawPill(canvas: Canvas, left: Float, top: Float, label: String, bgHex: Int, tf: Typeface) {
        p.typeface = tf; p.isFakeBoldText = true; p.textSize = 11f
        val tw = p.measureText(label) + 18f
        rect.set(left, top, left + tw, top + 22f)
        p.color = bgHex; canvas.drawRoundRect(rect, 11f, 11f, p)
        p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER
        canvas.drawText(label, rect.centerX(), rect.centerY() + 4f, p)
    }
}
