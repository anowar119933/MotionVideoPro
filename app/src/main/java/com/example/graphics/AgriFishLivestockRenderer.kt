package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.AgriActionPreset
import com.example.data.AgriScenePreset
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.ExplicitGender
import com.example.data.ScriptGenderGuard
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Section 14: High-Detail Open-Scene Renderer for:
 * - Crops, Golden/Green Paddy, Mustard Flowers, Vegetable Trellis, Orchards, Rooftop Garden
 * - Pond/Gher Fish, Biofloc Tanks, River Boat Ilish Fishing, Canal/Beel Polo & Net Fishing
 * - Dairy/Beef Cow Shed, Goats/Sheep, Poultry Egg Farm, Beel Ducks, Bee Boxes & Vermicompost
 * - Home & Small-to-Big Entrepreneur Journey (Struggle -> Hard Work -> Success Empire!)
 *
 * Strictly honors [ScriptGenderGuard] so no unmentioned female or male actor ever appears.
 */
object AgriFishLivestockRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private val rect = RectF()

    fun drawAgriScene(
        canvas: Canvas,
        zone: RectF,
        preset: AgriScenePreset,
        action: AgriActionPreset,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        presenterRoleId: String = "farmer",
        genderHint: ExplicitGender = ExplicitGender.NONE
    ) {
        canvas.save()
        canvas.clipRect(zone)

        when (preset) {
            AgriScenePreset.GREEN_PADDY_FIELD -> drawFieldScene(canvas, zone, 0xFF15803D.toInt(), 0xFF4ADE80.toInt(), false, t)
            AgriScenePreset.GOLDEN_PADDY_HARVEST -> drawFieldScene(canvas, zone, 0xFFCA8A04.toInt(), 0xFFFDE047.toInt(), true, t)
            AgriScenePreset.MUSTARD_FLOWER_FIELD -> drawMustardField(canvas, zone, t)
            AgriScenePreset.VEGETABLE_TRELLIS_GARDEN -> drawVegTrellis(canvas, zone, t)
            AgriScenePreset.FRUIT_ORCHARD -> drawFruitOrchard(canvas, zone, t)
            AgriScenePreset.ROOFTOP_AND_HOME_GARDEN -> drawRooftopGarden(canvas, zone, t)
            AgriScenePreset.POND_GHER_FISH_FARM -> drawPondFishFarm(canvas, zone, t, isGher = true)
            AgriScenePreset.BIOFLOC_CAGE_FISH -> drawBioflocTanks(canvas, zone, t)
            AgriScenePreset.RIVER_BOAT_ILISH -> drawRiverIlishBoat(canvas, zone, t)
            AgriScenePreset.CANAL_POLO_NET_FISHING -> drawPondFishFarm(canvas, zone, t, isGher = false)
            AgriScenePreset.COW_DAIRY_SHED -> drawCowDairyShed(canvas, zone, t)
            AgriScenePreset.GOAT_SHEEP_FARM -> drawGoatFarm(canvas, zone, t)
            AgriScenePreset.POULTRY_EGG_FARM -> drawPoultryEggFarm(canvas, zone, t)
            AgriScenePreset.DUCK_BEEL_FARM -> drawDuckBeelScene(canvas, zone, t)
            AgriScenePreset.BEE_VERMICOMPOST_FARM -> drawBeeCompostScene(canvas, zone, t)
            AgriScenePreset.ENTREPRENEUR_STRUGGLE -> drawEntrepreneurStage(canvas, zone, 0, t)
            AgriScenePreset.ENTREPRENEUR_HOME_CRAFT -> drawEntrepreneurStage(canvas, zone, 1, t)
            AgriScenePreset.ENTREPRENEUR_FACTORY_MIDDLE -> drawEntrepreneurStage(canvas, zone, 2, t)
            AgriScenePreset.ENTREPRENEUR_SUCCESS_EMPIRE -> drawEntrepreneurStage(canvas, zone, 3, t)
            // Section 16 comprehensive agriculture, river, boating & rural master scenes
            AgriScenePreset.JUTE_FIELD_AND_RETTING -> RuralMasterScenesRenderer.drawJuteRettingScene(canvas, zone, t)
            AgriScenePreset.WHEAT_CORN_SUGARCANE_SPICE -> RuralMasterScenesRenderer.drawWheatSugarcaneSpiceScene(canvas, zone, t)
            AgriScenePreset.BETEL_LEAF_BOROJ -> RuralMasterScenesRenderer.drawBetelBorojScene(canvas, zone, t)
            AgriScenePreset.SYLHET_TEA_GARDEN -> RuralMasterScenesRenderer.drawSylhetTeaGardenScene(canvas, zone, t)
            AgriScenePreset.CHAR_WATERMELON_DATE_PALM -> RuralMasterScenesRenderer.drawWatermelonDatePalmScene(canvas, zone, t)
            AgriScenePreset.COLORFUL_SAILBOAT_RIVER -> RuralMasterScenesRenderer.drawColorfulSailboatRiver(canvas, zone, t)
            AgriScenePreset.HAOR_BEEL_DINGI_LILY -> RuralMasterScenesRenderer.drawHaorBeelDingiScene(canvas, zone, t)
            AgriScenePreset.FERRY_BOAT_CROSSING -> RuralMasterScenesRenderer.drawFerryCrossingScene(canvas, zone, t)
            AgriScenePreset.RIVER_TRADER_BOAT -> RuralMasterScenesRenderer.drawRiverTraderBoatScene(canvas, zone, t)
            AgriScenePreset.RURAL_FARMHOUSE_COURTYARD -> RuralMasterScenesRenderer.drawRuralCourtyardScene(canvas, zone, t)
        }

        // Choose acting character respecting ScriptGenderGuard
        val rawRole = when {
            presenterRoleId.isNotBlank() && presenterRoleId != "narrator" -> presenterRoleId
            preset == AgriScenePreset.ENTREPRENEUR_SUCCESS_EMPIRE -> "businessman"
            preset == AgriScenePreset.RIVER_BOAT_ILISH ||
                preset == AgriScenePreset.COLORFUL_SAILBOAT_RIVER ||
                preset == AgriScenePreset.HAOR_BEEL_DINGI_LILY ||
                preset == AgriScenePreset.FERRY_BOAT_CROSSING ||
                preset == AgriScenePreset.RIVER_TRADER_BOAT -> "fisherman"
            else -> "farmer"
        }
        val effectiveRole = ScriptGenderGuard.enforceRoleGender(rawRole, genderHint)
        val actorSpec = FullBodyCharacterRig.findById(effectiveRole)

        val floorY = zone.bottom - 10f
        val charH = (zone.height() * 0.72f).coerceIn(100f, zone.height() * 0.84f)
        val charCx = when (preset) {
            AgriScenePreset.RIVER_BOAT_ILISH -> zone.centerX() - zone.width() * 0.08f
            AgriScenePreset.COW_DAIRY_SHED, AgriScenePreset.POULTRY_EGG_FARM -> zone.left + zone.width() * 0.24f
            else -> zone.left + zone.width() * 0.28f
        }
        val (expr, pose, heldProp, isWalk) = resolveActionState(action)

        // Draw animated action FX (net arc, grain spray, coins/award glow)
        drawActionFx(canvas, zone, action, charCx, floorY - charH * 0.55f, t)

        // Shadow & articulated full-body actor directly on open scene floor
        p.color = 0x55000000
        rect.set(charCx - charH * 0.22f, floorY - 7f, charCx + charH * 0.22f, floorY + 7f)
        canvas.drawOval(rect, p)

        FullBodyCharacterRig.drawFullBody(
            canvas = canvas,
            spec = actorSpec,
            cx = charCx,
            cy = floorY - charH * 0.46f,
            totalHeight = charH,
            t = t,
            beat = beat,
            expression = expr,
            isWalking = isWalk,
            isSpeaking = true,
            raisedGreetingHand = action == AgriActionPreset.SUCCESS_AWARD || action == AgriActionPreset.CAST_NET,
            pose = pose,
            heldPropKey = heldProp
        )

        // Clean Bengali scene tag pill at top-left
        drawTopBadge(canvas, zone.left + 12f, zone.top + 10f, preset.labelBn, preset.primaryHex, tf)
        drawTopBadge(canvas, zone.right - 12f, zone.top + 10f, action.labelBn, 0xCC0F172A.toInt(), tf, alignRight = true)

        canvas.restore()
    }

    private data class ActionState(
        val expr: CharacterExpression,
        val pose: CharacterPose,
        val propKey: String,
        val walking: Boolean
    )

    private fun resolveActionState(action: AgriActionPreset): ActionState {
        RuralMasterScenesRenderer.resolveExtraActionProp(action)?.let { (expr, prop) ->
            return ActionState(
                expr = expr,
                pose = if (action == AgriActionPreset.ROW_BOAT_OAR_POLE || action == AgriActionPreset.FISHING_ROD_ANGLING)
                    CharacterPose.STANDING else CharacterPose.WORKING_FARM,
                propKey = prop,
                walking = action == AgriActionPreset.POWER_TILLER_TRACTOR || action == AgriActionPreset.CARRY_BAAN_BAMBOO
            )
        }
        return when (action) {
            AgriActionPreset.PLOW_FIELD -> ActionState(CharacterExpression.WORKING_ACTION, CharacterPose.WORKING_FARM, "walking_stick", true)
            AgriActionPreset.SOW_WEED -> ActionState(CharacterExpression.WORKING_ACTION, CharacterPose.WORKING_FARM, "bamboo_basket", false)
            AgriActionPreset.SPRAY_CROP -> ActionState(CharacterExpression.SERIOUS, CharacterPose.WORKING_FARM, "spray_machine", true)
            AgriActionPreset.HARVEST_PADDY -> ActionState(CharacterExpression.HAPPY, CharacterPose.WORKING_FARM, "paddy_sheaf", false)
            AgriActionPreset.CAST_NET -> ActionState(CharacterExpression.WORKING_ACTION, CharacterPose.WORKING_FARM, "fishing_net", false)
            AgriActionPreset.PULL_NET_BASKET -> ActionState(CharacterExpression.HAPPY, CharacterPose.WORKING_FARM, "bamboo_basket", false)
            AgriActionPreset.FEED_FISH -> ActionState(CharacterExpression.EXPLAINING, CharacterPose.STANDING, "bucket_mug", false)
            AgriActionPreset.FEED_COW -> ActionState(CharacterExpression.HAPPY, CharacterPose.WORKING_FARM, "paddy_sheaf", false)
            AgriActionPreset.MILK_COW -> ActionState(CharacterExpression.WORKING_ACTION, CharacterPose.SITTING_GROUND, "bucket_mug", false)
            AgriActionPreset.FEED_POULTRY -> ActionState(CharacterExpression.HAPPY, CharacterPose.STANDING, "bamboo_basket", false)
            AgriActionPreset.COLLECT_EGGS -> ActionState(CharacterExpression.HAPPY, CharacterPose.STANDING, "bamboo_basket", false)
            AgriActionPreset.WORRY_DEBT -> ActionState(CharacterExpression.SAD_CRYING, CharacterPose.SITTING_GROUND, "empty_wallet", false)
            AgriActionPreset.WORK_HARD -> ActionState(CharacterExpression.BUSINESS_COMEBACK_IDEA, CharacterPose.WORKING_FARM, "invoice_ledger", false)
            AgriActionPreset.SUCCESS_AWARD -> ActionState(CharacterExpression.BUSINESS_VICTORY_TRIUMPH, CharacterPose.STANDING, "gift_box", false)
            else -> ActionState(CharacterExpression.WORKING_ACTION, CharacterPose.WORKING_FARM, "bamboo_basket", false)
        }
    }

    private fun drawActionFx(canvas: Canvas, zone: RectF, action: AgriActionPreset, x: Float, y: Float, t: Float) {
        when (action) {
            AgriActionPreset.SPRAY_CROP -> {
                p.color = 0x887DD3FC.toInt()
                for (i in 0..8) {
                    val dx = x + 36f + ((t * 50f + i * 16f) % 90f)
                    val dy = y + sin(t * 6f + i) * 18f
                    canvas.drawCircle(dx, dy, 3.5f + (i % 3), p)
                }
            }
            AgriActionPreset.CAST_NET -> {
                val r = 28f + abs(sin(t * 2.2f)) * 42f
                sp.color = 0xAAE0F2FE.toInt(); sp.strokeWidth = 2.2f
                canvas.drawArc(RectF(x + 28f, y - 16f, x + 28f + r * 1.8f, y + r * 1.2f), 200f, 150f, false, sp)
            }
            AgriActionPreset.FEED_FISH, AgriActionPreset.FEED_POULTRY -> {
                p.color = 0xFFFDE047.toInt()
                for (i in 0..6) {
                    val drop = ((t * 45f + i * 18f) % 68f)
                    canvas.drawCircle(x + 42f + i * 14f, y - 12f + drop, 3.2f, p)
                }
            }
            AgriActionPreset.SUCCESS_AWARD -> {
                for (i in 0..7) {
                    val ang = t * 1.8f + i * (2f * PI.toFloat() / 8f)
                    val sx = x + cos(ang) * 74f
                    val sy = y - 20f + sin(ang) * 52f
                    p.color = if (i % 2 == 0) 0xFFFACC15.toInt() else 0xFF4ADE80.toInt()
                    canvas.drawCircle(sx, sy, 4.5f, p)
                }
            }
            else -> Unit
        }
    }

    private fun drawSky(canvas: Canvas, zone: RectF, topHex: Int, botHex: Int) {
        p.shader = LinearGradient(zone.left, zone.top, zone.left, zone.top + zone.height() * 0.62f,
            intArrayOf(topHex, botHex), null, Shader.TileMode.CLAMP)
        canvas.drawRect(zone, p); p.shader = null
        // Warm sun
        p.color = 0x55FEF08A; canvas.drawCircle(zone.right - zone.width() * 0.18f, zone.top + zone.height() * 0.18f, 36f, p)
        p.color = 0xFFFDE047.toInt(); canvas.drawCircle(zone.right - zone.width() * 0.18f, zone.top + zone.height() * 0.18f, 20f, p)
    }

    private fun drawFieldScene(canvas: Canvas, zone: RectF, baseHex: Int, stalkHex: Int, isGolden: Boolean, t: Float) {
        drawSky(canvas, zone, if (isGolden) 0xFF0284C7.toInt() else 0xFF0EA5E9.toInt(), 0xFFFEF3C7.toInt())
        val horizon = zone.top + zone.height() * 0.50f
        p.color = baseHex
        canvas.drawRect(zone.left, horizon, zone.right, zone.bottom, p)
        // Swaying paddy rows
        sp.color = stalkHex; sp.strokeWidth = 3f
        val sway = sin(t * 2.5f) * 8f
        var x = zone.left + 8f
        while (x < zone.right) {
            val h = 18f + ((x.toInt() % 3) * 8f)
            canvas.drawLine(x, horizon + 44f, x + sway, horizon + 44f - h, sp)
            canvas.drawLine(x + 6f, zone.bottom - 38f, x + 6f + sway * 1.2f, zone.bottom - 38f - h * 1.4f, sp)
            x += 18f
        }
        // Distant village hut on right
        drawTinyHut(canvas, zone.right - zone.width() * 0.24f, horizon + 6f, 54f, 0xFFB45309.toInt())
    }

    private fun drawMustardField(canvas: Canvas, zone: RectF, t: Float) {
        drawFieldScene(canvas, zone, 0xFF16A34A.toInt(), 0xFF22C55E.toInt(), false, t)
        val horizon = zone.top + zone.height() * 0.52f
        p.color = 0xFFEAB308.toInt()
        canvas.drawRect(zone.left, horizon + 12f, zone.right, zone.bottom, p)
        p.color = 0xFFFEF08A.toInt()
        val sway = sin(t * 3f) * 5f
        for (i in 0..42) {
            val fx = zone.left + (i * 31f) % zone.width() + sway
            val fy = horizon + 18f + (i * 23f) % (zone.height() * 0.42f)
            canvas.drawCircle(fx, fy, 4.5f, p)
        }
    }

    private fun drawVegTrellis(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF38BDF8.toInt(), 0xFFE0F2FE.toInt())
        val ground = zone.top + zone.height() * 0.56f
        p.color = 0xFF166534.toInt(); canvas.drawRect(zone.left, ground, zone.right, zone.bottom, p)
        // Bamboo trellis frame
        val left = zone.left + zone.width() * 0.44f
        val right = zone.right - 14f
        val top = zone.top + zone.height() * 0.26f
        sp.color = 0xFF92400E.toInt(); sp.strokeWidth = 6f
        canvas.drawLine(left, top, right, top, sp)
        canvas.drawLine(left + 8f, top, left + 8f, ground + 42f, sp)
        canvas.drawLine(right - 8f, top, right - 8f, ground + 42f, sp)
        // Lush leafy canopy & hanging gourds
        p.color = 0xFF15803D.toInt()
        var lx = left
        while (lx < right) {
            canvas.drawCircle(lx, top + 4f, 18f, p)
            lx += 24f
        }
        val sway = sin(t * 2f) * 3f
        for (i in 0..4) {
            val gx = left + 26f + i * ((right - left - 52f) / 4f) + sway
            p.color = if (i % 2 == 0) 0xFF84CC16.toInt() else 0xFFEA580C.toInt()
            canvas.drawOval(RectF(gx - 9f, top + 16f, gx + 9f, top + 44f), p)
        }
    }

    private fun drawFruitOrchard(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0EA5E9.toInt(), 0xFFFEF9C3.toInt())
        val ground = zone.top + zone.height() * 0.62f
        p.color = 0xFF15803D.toInt(); canvas.drawRect(zone.left, ground, zone.right, zone.bottom, p)
        for (i in 0..2) {
            val tx = zone.left + zone.width() * (0.48f + i * 0.22f)
            val ty = ground + 12f
            p.color = 0xFF78350F.toInt(); canvas.drawRect(tx - 8f, ty - 76f, tx + 8f, ty, p)
            p.color = 0xFF166534.toInt(); canvas.drawCircle(tx, ty - 90f, 38f, p)
            p.color = when (i) { 0 -> 0xFFFACC15.toInt(); 1 -> 0xFFEC4899.toInt(); else -> 0xFFEF4444.toInt() }
            canvas.drawCircle(tx - 14f, ty - 94f + sin(t * 2f + i) * 2f, 6.5f, p)
            canvas.drawCircle(tx + 12f, ty - 84f, 6.5f, p)
            canvas.drawCircle(tx + 2f, ty - 106f, 6.5f, p)
        }
    }

    private fun drawRooftopGarden(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0284C7.toInt(), 0xFFBAE6FD.toInt())
        val floor = zone.top + zone.height() * 0.64f
        // City skyline behind parapet
        p.color = 0xFF475569.toInt()
        for (i in 0..5) {
            val bx = zone.left + i * (zone.width() * 0.17f)
            canvas.drawRect(bx, floor - 70f - (i % 3) * 28f, bx + zone.width() * 0.13f, floor, p)
        }
        p.color = 0xFFE2E8F0.toInt(); canvas.drawRect(zone.left, floor, zone.right, zone.bottom, p)
        // Blue drums & clay pots with lush fruiting plants
        for (i in 0..3) {
            val px = zone.left + zone.width() * (0.46f + i * 0.14f)
            p.color = if (i % 2 == 0) 0xFF0284C7.toInt() else 0xFFC2410C.toInt()
            canvas.drawRoundRect(RectF(px - 16f, floor - 18f, px + 16f, floor + 22f), 6f, 6f, p)
            p.color = 0xFF16A34A.toInt(); canvas.drawCircle(px, floor - 34f + sin(t * 2f + i) * 2f, 18f, p)
            p.color = 0xFFEF4444.toInt(); canvas.drawCircle(px + 6f, floor - 36f, 4.5f, p)
        }
    }

    private fun drawPondFishFarm(canvas: Canvas, zone: RectF, t: Float, isGher: Boolean) {
        drawSky(canvas, zone, 0xFF0284C7.toInt(), 0xFFE0F2FE.toInt())
        val waterTop = zone.top + zone.height() * 0.44f
        p.shader = LinearGradient(zone.left, waterTop, zone.left, zone.bottom,
            intArrayOf(if (isGher) 0xFF0369A1.toInt() else 0xFF0D9488.toInt(), 0xFF082F49.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(zone.left, waterTop, zone.right, zone.bottom, p); p.shader = null
        // Pond bank grassy strip
        p.color = 0xFF15803D.toInt()
        canvas.drawRect(zone.left, waterTop - 16f, zone.right, waterTop + 8f, p)
        // Animated leaping fish / ripples
        sp.color = 0x66FFFFFF; sp.strokeWidth = 2f
        for (i in 0..4) {
            val rx = zone.left + ((zone.width() * 0.45f) + i * 38f) % zone.width()
            val ry = waterTop + 34f + (i % 3) * 32f
            val rr = 10f + ((t * 16f + i * 9f) % 24f)
            canvas.drawOval(RectF(rx - rr, ry - rr * 0.3f, rx + rr, ry + rr * 0.3f), sp)
        }
        // Jumping silver carp/shrimp
        val leapX = zone.left + zone.width() * 0.68f
        val leapY = waterTop + 42f - abs(sin(t * 3.1f)) * 34f
        p.color = if (isGher) 0xFFFB923C.toInt() else 0xFFE2E8F0.toInt()
        canvas.drawOval(RectF(leapX - 16f, leapY - 7f, leapX + 16f, leapY + 7f), p)
    }

    private fun drawBioflocTanks(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0F172A.toInt(), 0xFF1E3A8A.toInt())
        val ground = zone.top + zone.height() * 0.56f
        p.color = 0xFF334155.toInt(); canvas.drawRect(zone.left, ground, zone.right, zone.bottom, p)
        for (i in 0..1) {
            val cx = zone.left + zone.width() * (0.56f + i * 0.28f)
            val tankR = zone.width() * 0.12f
            p.color = 0xFF0284C7.toInt()
            canvas.drawRoundRect(RectF(cx - tankR, ground - 42f, cx + tankR, ground + 26f), 12f, 12f, p)
            p.color = 0xFF22D3EE.toInt()
            canvas.drawOval(RectF(cx - tankR, ground - 52f, cx + tankR, ground - 32f), p)
            // Bubbling aerator
            p.color = Color.WHITE
            canvas.drawCircle(cx + sin(t * 7f + i) * 6f, ground - 42f, 4f, p)
        }
    }

    private fun drawRiverIlishBoat(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0369A1.toInt(), 0xFFFDBA74.toInt())
        val waterTop = zone.top + zone.height() * 0.52f
        p.shader = LinearGradient(zone.left, waterTop, zone.left, zone.bottom,
            intArrayOf(0xFF0284C7.toInt(), 0xFF0C4A6E.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(zone.left, waterTop, zone.right, zone.bottom, p); p.shader = null
        // Wooden river boat gliding on waves
        val bob = sin(t * 2.8f) * 6f
        val bx = zone.centerX() + zone.width() * 0.08f
        val by = zone.bottom - 38f + bob
        path.reset()
        path.moveTo(bx - 120f, by - 14f); path.lineTo(bx + 120f, by - 14f)
        path.quadTo(bx + 80f, by + 30f, bx, by + 26f)
        path.quadTo(bx - 80f, by + 30f, bx - 120f, by - 14f); path.close()
        p.color = 0xFF78350F.toInt(); canvas.drawPath(path, p)
        sp.color = 0xFFFDE047.toInt(); sp.strokeWidth = 2.5f; canvas.drawPath(path, sp)
        // Silver Ilish fish gleaming on deck
        p.color = 0xFFE2E8F0.toInt()
        for (i in 0..2) {
            canvas.drawOval(RectF(bx + 26f + i * 24f, by - 22f, bx + 54f + i * 24f, by - 10f), p)
        }
        // Flowing waves
        sp.color = 0x88E0F2FE.toInt(); sp.strokeWidth = 2.5f
        for (i in 0..3) {
            val wy = waterTop + 26f + i * 26f
            val wx = zone.left + ((t * 40f + i * 60f) % zone.width())
            canvas.drawLine(wx - 28f, wy, wx + 28f, wy, sp)
        }
    }

    private fun drawCowDairyShed(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0EA5E9.toInt(), 0xFFDCFCE7.toInt())
        val floor = zone.top + zone.height() * 0.62f
        // Tin-roof dairy shed
        p.color = 0xFF1E293B.toInt(); canvas.drawRect(zone.left + zone.width() * 0.36f, zone.top + zone.height() * 0.24f, zone.right - 8f, zone.top + zone.height() * 0.30f, p)
        p.color = 0xFF78350F.toInt(); canvas.drawRect(zone.left + zone.width() * 0.38f, zone.top + zone.height() * 0.30f, zone.left + zone.width() * 0.41f, floor + 22f, p)
        canvas.drawRect(zone.right - 22f, zone.top + zone.height() * 0.30f, zone.right - 14f, floor + 22f, p)
        p.color = 0xFF4ADE80.toInt(); canvas.drawRect(zone.left, floor, zone.right, zone.bottom, p)
        // Stylized dairy cows
        for (i in 0..1) {
            val cx = zone.left + zone.width() * (0.56f + i * 0.24f)
            val cy = floor + 14f + sin(t * 2f + i) * 2f
            p.color = if (i == 0) Color.WHITE else 0xFF92400E.toInt()
            canvas.drawRoundRect(RectF(cx - 38f, cy - 36f, cx + 38f, cy + 8f), 14f, 14f, p)
            if (i == 0) {
                p.color = 0xFF0F172A.toInt(); canvas.drawCircle(cx - 10f, cy - 16f, 10f, p); canvas.drawCircle(cx + 16f, cy - 8f, 8f, p)
            }
            p.color = if (i == 0) 0xFF1E293B.toInt() else 0xFF78350F.toInt()
            canvas.drawRect(cx - 28f, cy + 8f, cx - 20f, cy + 32f, p)
            canvas.drawRect(cx + 18f, cy + 8f, cx + 26f, cy + 32f, p)
            // Head
            canvas.drawCircle(cx - 42f, cy - 26f, 14f, p)
        }
    }

    private fun drawGoatFarm(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF38BDF8.toInt(), 0xFFFEF3C7.toInt())
        val floor = zone.top + zone.height() * 0.62f
        p.color = 0xFF16A34A.toInt(); canvas.drawRect(zone.left, floor, zone.right, zone.bottom, p)
        for (i in 0..2) {
            val gx = zone.left + zone.width() * (0.48f + i * 0.18f)
            val gy = floor + 12f + abs(sin(t * 3f + i)) * 3f
            p.color = if (i == 0) 0xFF1E293B.toInt() else if (i == 1) 0xFFF8FAFC.toInt() else 0xFFB45309.toInt()
            canvas.drawRoundRect(RectF(gx - 22f, gy - 20f, gx + 22f, gy + 4f), 9f, 9f, p)
            canvas.drawCircle(gx - 22f, gy - 18f, 9f, p)
            canvas.drawRect(gx - 16f, gy + 4f, gx - 11f, gy + 20f, p)
            canvas.drawRect(gx + 10f, gy + 4f, gx + 15f, gy + 20f, p)
        }
    }

    private fun drawPoultryEggFarm(canvas: Canvas, zone: RectF, t: Float) {
        p.color = 0xFF1E293B.toInt(); canvas.drawRect(zone, p)
        val floor = zone.top + zone.height() * 0.66f
        p.color = 0xFF475569.toInt(); canvas.drawRect(zone.left, floor, zone.right, zone.bottom, p)
        // Tiered layer cages with white chickens & golden eggs
        val left = zone.left + zone.width() * 0.42f
        val right = zone.right - 14f
        for (row in 0..1) {
            val ry = zone.top + zone.height() * (0.30f + row * 0.22f)
            p.color = 0xFF64748B.toInt(); canvas.drawRect(left, ry, right, ry + 5f, p)
            for (c in 0..3) {
                val cx = left + 26f + c * ((right - left - 52f) / 3f)
                p.color = if ((c + row) % 2 == 0) Color.WHITE else 0xFFF59E0B.toInt()
                canvas.drawCircle(cx, ry - 12f + sin(t * 4f + c) * 2f, 11f, p)
                // Egg tray below
                p.color = 0xFFFEF08A.toInt()
                canvas.drawOval(RectF(cx - 5f, ry + 6f, cx + 5f, ry + 15f), p)
            }
        }
    }

    private fun drawDuckBeelScene(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0284C7.toInt(), 0xFFBAE6FD.toInt())
        val waterTop = zone.top + zone.height() * 0.52f
        p.color = 0xFF0369A1.toInt(); canvas.drawRect(zone.left, waterTop, zone.right, zone.bottom, p)
        for (i in 0..5) {
            val dx = zone.left + zone.width() * 0.40f + ((i * 38f + t * 18f) % (zone.width() * 0.56f))
            val dy = waterTop + 26f + (i % 3) * 24f + sin(t * 3f + i) * 3f
            p.color = Color.WHITE; canvas.drawOval(RectF(dx - 13f, dy - 7f, dx + 13f, dy + 7f), p)
            canvas.drawCircle(dx - 10f, dy - 9f, 6f, p)
            p.color = 0xFFF59E0B.toInt(); canvas.drawCircle(dx - 16f, dy - 9f, 3f, p)
        }
    }

    private fun drawBeeCompostScene(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF38BDF8.toInt(), 0xFFFEF08A.toInt())
        val floor = zone.top + zone.height() * 0.60f
        p.color = 0xFF15803D.toInt(); canvas.drawRect(zone.left, floor, zone.right, zone.bottom, p)
        // Wooden beehive boxes
        for (i in 0..2) {
            val bx = zone.left + zone.width() * (0.46f + i * 0.16f)
            p.color = 0xFFD97706.toInt(); canvas.drawRoundRect(RectF(bx - 22f, floor - 34f, bx + 22f, floor + 14f), 6f, 6f, p)
            p.color = 0xFF78350F.toInt(); canvas.drawRect(bx - 25f, floor - 40f, bx + 25f, floor - 30f, p)
            // Orbiting bees
            p.color = 0xFFFACC15.toInt()
            canvas.drawCircle(bx + cos(t * 5f + i) * 24f, floor - 52f + sin(t * 6f + i) * 8f, 3.5f, p)
        }
    }

    private fun drawEntrepreneurStage(canvas: Canvas, zone: RectF, stage: Int, t: Float) {
        val floor = zone.top + zone.height() * 0.62f
        when (stage) {
            0 -> { // Broken tin house / struggle
                drawSky(canvas, zone, 0xFF334155.toInt(), 0xFF64748B.toInt())
                p.color = 0xFF475569.toInt(); canvas.drawRect(zone.left, floor, zone.right, zone.bottom, p)
                drawTinyHut(canvas, zone.right - zone.width() * 0.28f, floor + 18f, 96f, 0xFF475569.toInt())
            }
            1 -> { // Home sewing / craft workshop
                p.color = 0xFF3B0764.toInt(); canvas.drawRect(zone, p)
                p.color = 0xFF581C87.toInt(); canvas.drawRect(zone.left, floor, zone.right, zone.bottom, p)
                p.color = 0xFF92400E.toInt(); canvas.drawRect(zone.left + zone.width() * 0.48f, floor - 24f, zone.right - 22f, floor + 18f, p)
                p.color = 0xFFF9A8D4.toInt(); canvas.drawRect(zone.left + zone.width() * 0.56f, floor - 56f, zone.right - 56f, floor - 24f, p)
            }
            2 -> { // Small factory & packing room
                p.color = 0xFF0F172A.toInt(); canvas.drawRect(zone, p)
                p.color = 0xFF334155.toInt(); canvas.drawRect(zone.left, floor, zone.right, zone.bottom, p)
                for (i in 0..3) {
                    val bx = zone.left + zone.width() * (0.48f + i * 0.12f)
                    p.color = 0xFFB45309.toInt(); canvas.drawRect(bx, floor - 34f, bx + 36f, floor + 4f, p)
                }
            }
            else -> { // Big modern house, agro empire & car!
                drawSky(canvas, zone, 0xFF0284C7.toInt(), 0xFFFEF08A.toInt())
                p.color = 0xFF059669.toInt(); canvas.drawRect(zone.left, floor, zone.right, zone.bottom, p)
                // Luxury multi-story white villa
                val vx = zone.left + zone.width() * 0.46f
                p.color = 0xFFF8FAFC.toInt(); canvas.drawRoundRect(RectF(vx, zone.top + zone.height() * 0.24f, zone.right - 16f, floor + 18f), 10f, 10f, p)
                p.color = 0xFF0284C7.toInt()
                for (r in 0..1) for (c in 0..2) {
                    canvas.drawRect(vx + 16f + c * 42f, zone.top + zone.height() * (0.32f + r * 0.16f), vx + 40f + c * 42f, zone.top + zone.height() * (0.42f + r * 0.16f), p)
                }
                // Gleaming sedan car
                val carX = vx + 24f + sin(t * 1.5f) * 6f
                p.color = 0xFFEF4444.toInt(); canvas.drawRoundRect(RectF(carX, floor + 10f, carX + 86f, floor + 34f), 9f, 9f, p)
                p.color = 0xFF0F172A.toInt(); canvas.drawCircle(carX + 20f, floor + 34f, 9f, p); canvas.drawCircle(carX + 66f, floor + 34f, 9f, p)
            }
        }
    }

    private fun drawTinyHut(canvas: Canvas, cx: Float, baseY: Float, w: Float, roofHex: Int) {
        val h = w * 0.56f
        p.color = 0xFFD97706.toInt(); canvas.drawRect(cx - w * 0.4f, baseY - h, cx + w * 0.4f, baseY, p)
        path.reset()
        path.moveTo(cx - w * 0.52f, baseY - h); path.lineTo(cx, baseY - h * 1.55f); path.lineTo(cx + w * 0.52f, baseY - h); path.close()
        p.color = roofHex; canvas.drawPath(path, p)
    }

    private fun drawTopBadge(canvas: Canvas, x: Float, top: Float, label: String, bgHex: Int, tf: Typeface, alignRight: Boolean = false) {
        p.typeface = tf; p.isFakeBoldText = true; p.textSize = 11f
        val tw = p.measureText(label) + 18f
        val left = if (alignRight) x - tw else x
        rect.set(left, top, left + tw, top + 22f)
        p.color = bgHex; canvas.drawRoundRect(rect, 11f, 11f, p)
        p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER
        canvas.drawText(label, rect.centerX(), rect.centerY() + 4f, p)
    }
}
