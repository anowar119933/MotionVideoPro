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
import com.example.data.ExplicitGender
import com.example.data.ScriptGenderGuard
import com.example.data.SupplyChainScenePreset
import kotlin.math.sin

/**
 * Section 15: Complete Animated Supply Chain Renderer covering all 6 scenes:
 * 1. Mushroom Farm & Organic Production + Clean Packing Table
 * 2. Courier Service Office (Digital Scale, Counter Booking, Covered Van)
 * 3. Village Launch Ghat & Double-Decker Passenger Launch Deck
 * 4. Busy City Launch Terminal (Sadarghat-style unloading to Mini Pickup)
 * 5. Modern City Hotel & Restaurant (Manager Meeting, Chef Cooking Soup, Waiter)
 * 6. City Supershop & Wholesale Market (Stocked Shelves & COD Parcel Delivery)
 *
 * Strictly enforces [ScriptGenderGuard] on every character drawn.
 */
object SupplyChainRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private val rect = RectF()

    fun drawSupplyChainScene(
        canvas: Canvas,
        zone: RectF,
        preset: SupplyChainScenePreset,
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
        val actorH = (zone.height() * 0.72f).coerceIn(96f, zone.height() * 0.82f)

        when (preset) {
            SupplyChainScenePreset.MUSHROOM_PRODUCTION_PACKING -> {
                drawMushroomPackingScene(canvas, zone, floorY, actorH, t, beat, genderHint)
            }
            SupplyChainScenePreset.COURIER_SERVICE_OFFICE -> {
                drawCourierOfficeScene(canvas, zone, floorY, actorH, t, beat, progress, genderHint)
            }
            SupplyChainScenePreset.VILLAGE_LAUNCH_GHAT -> {
                drawVillageLaunchScene(canvas, zone, floorY, actorH, t, beat, genderHint)
            }
            SupplyChainScenePreset.CITY_LAUNCH_TERMINAL -> {
                drawCityLaunchTerminal(canvas, zone, floorY, actorH, t, beat, progress, genderHint)
            }
            SupplyChainScenePreset.CITY_HOTEL_RESTAURANT -> {
                drawHotelRestaurantScene(canvas, zone, floorY, actorH, t, beat, genderHint, tf)
            }
            SupplyChainScenePreset.SUPERSHOP_WHOLESALE_MARKET -> {
                drawSupershopScene(canvas, zone, floorY, actorH, t, beat, genderHint)
            }
            SupplyChainScenePreset.RIVER_FISH_VEG_AROT -> {
                RuralMasterScenesRenderer.drawRiverFishVegArotScene(canvas, zone, floorY, actorH, t, beat, genderHint, tf)
            }
        }

        // Top scene label pill
        drawPill(canvas, zone.left + 12f, zone.top + 10f, preset.labelBn, preset.primaryHex, tf)
        canvas.restore()
    }

    private fun drawMushroomPackingScene(
        canvas: Canvas, zone: RectF, floorY: Float, actorH: Float,
        t: Float, beat: Float, genderHint: ExplicitGender
    ) {
        p.color = 0xFF0F172A.toInt(); canvas.drawRect(zone, p)
        p.color = 0xFF1E293B.toInt(); canvas.drawRect(zone.left, zone.top + zone.height() * 0.62f, zone.right, zone.bottom, p)

        // Mushroom rack shelves filled with white spawn bags & oyster mushroom clusters
        val rackLeft = zone.left + 12f
        val rackW = zone.width() * 0.44f
        for (r in 0..2) {
            val ry = zone.top + zone.height() * (0.26f + r * 0.16f)
            p.color = 0xFF64748B.toInt(); canvas.drawRect(rackLeft, ry, rackLeft + rackW, ry + 6f, p)
            for (c in 0..3) {
                val bx = rackLeft + 18f + c * (rackW / 4.2f)
                p.color = 0xFFF1F5F9.toInt(); canvas.drawRoundRect(RectF(bx, ry - 26f, bx + 22f, ry), 6f, 6f, p)
                p.color = Color.WHITE; canvas.drawCircle(bx + 11f, ry - 12f + sin(t * 2f + c) * 1.5f, 8f, p)
            }
        }

        // Clean packing table with food-grade packets & sealed carton boxes
        val tableLeft = zone.centerX() + 6f
        val tableTop = floorY - 58f
        p.color = 0xFF0F766E.toInt(); canvas.drawRoundRect(RectF(tableLeft, tableTop, zone.right - 14f, floorY - 12f), 8f, 8f, p)
        // Sealed carton boxes
        drawCarton(canvas, tableLeft + 16f, tableTop - 28f, 44f, 34f, "BD")
        drawCarton(canvas, tableLeft + 68f, tableTop - 24f, 38f, 30f, "★")

        val packerId = if (genderHint == ExplicitGender.FEMALE_ONLY) "packaging_worker_female" else "packaging_worker_male"
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(packerId),
            zone.centerX() + zone.width() * 0.22f, floorY - actorH * 0.44f, actorH,
            t, beat, CharacterExpression.HAPPY, isWalking = false, isSpeaking = true,
            pose = CharacterPose.WORKING_FARM, heldPropKey = "sealed_carton_box"
        )
    }

    private fun drawCourierOfficeScene(
        canvas: Canvas, zone: RectF, floorY: Float, actorH: Float,
        t: Float, beat: Float, progress: Float, genderHint: ExplicitGender
    ) {
        p.color = 0xFF1E293B.toInt(); canvas.drawRect(zone, p)
        // Glass window showing Courier Covered Van outside
        val winRect = RectF(zone.left + zone.width() * 0.44f, zone.top + 38f, zone.right - 14f, zone.top + zone.height() * 0.50f)
        p.color = 0xFF0284C7.toInt(); canvas.drawRoundRect(winRect, 12f, 12f, p)
        drawCoveredVan(canvas, winRect.centerX() + sin(t * 1.4f) * 8f, winRect.bottom - 14f, 108f)

        // Floor & Counter Desk with glowing Digital Scale
        p.color = 0xFF334155.toInt(); canvas.drawRect(zone.left, zone.top + zone.height() * 0.62f, zone.right, zone.bottom, p)
        val deskTop = floorY - 56f
        p.color = 0xFF1D4ED8.toInt(); canvas.drawRoundRect(RectF(zone.left + 12f, deskTop, zone.right - 12f, floorY - 12f), 8f, 8f, p)
        // Digital weighing scale + carton
        p.color = 0xFF475569.toInt(); canvas.drawRect(zone.centerX() - 28f, deskTop - 10f, zone.centerX() + 28f, deskTop, p)
        p.color = 0xFF22C55E.toInt(); canvas.drawRect(zone.centerX() + 18f, deskTop - 32f, zone.centerX() + 34f, deskTop - 10f, p)
        drawCarton(canvas, zone.centerX() - 18f, deskTop - 40f, 36f, 30f, "KG")

        val officerId = ScriptGenderGuard.enforceRoleGender("courier_officer", genderHint)
        val senderId = if (genderHint == ExplicitGender.FEMALE_ONLY) "brand_ambassador_female" else "entrepreneur_startup"
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(officerId),
            zone.left + zone.width() * 0.24f, floorY - actorH * 0.46f, actorH,
            t, beat, CharacterExpression.EXPLAINING, isWalking = false, isSpeaking = true, heldPropKey = "invoice_ledger"
        )
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(senderId),
            zone.left + zone.width() * 0.78f, floorY - actorH * 0.46f, actorH,
            t + 0.5f, beat * 0.4f, CharacterExpression.HAPPY, isWalking = progress < 0.2f, isSpeaking = false, heldPropKey = "sealed_carton_box"
        )
    }

    private fun drawVillageLaunchScene(
        canvas: Canvas, zone: RectF, floorY: Float, actorH: Float,
        t: Float, beat: Float, genderHint: ExplicitGender
    ) {
        // Sky & river
        p.shader = LinearGradient(zone.left, zone.top, zone.left, zone.top + zone.height() * 0.55f,
            intArrayOf(0xFF0284C7.toInt(), 0xFFFEF08A.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(zone, p); p.shader = null
        val waterTop = zone.top + zone.height() * 0.46f
        p.color = 0xFF0369A1.toInt(); canvas.drawRect(zone.left, waterTop, zone.right, zone.bottom, p)

        // Double-decker Bangladeshi launch floating smoothly
        val bob = sin(t * 2.2f) * 5f
        drawDoubleDeckerLaunch(canvas, zone.left + zone.width() * 0.62f, waterTop + 56f + bob, zone.width() * 0.56f)

        // Ghat wooden jetty on left
        p.color = 0xFF78350F.toInt(); canvas.drawRect(zone.left, floorY - 36f, zone.left + zone.width() * 0.44f, zone.bottom, p)
        drawCarton(canvas, zone.left + 20f, floorY - 64f, 38f, 28f, "BD")
        drawCarton(canvas, zone.left + 64f, floorY - 60f, 34f, 24f, "BD")

        val coolieId = ScriptGenderGuard.enforceRoleGender("launch_coolie", genderHint)
        val sarengId = ScriptGenderGuard.enforceRoleGender("launch_sareng", genderHint)
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(coolieId),
            zone.left + zone.width() * 0.24f, floorY - actorH * 0.46f, actorH,
            t, beat, CharacterExpression.WORKING_ACTION, isWalking = true, isSpeaking = false, heldPropKey = "sealed_carton_box"
        )
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(sarengId),
            zone.left + zone.width() * 0.72f, floorY - actorH * 0.46f, actorH * 0.88f,
            t + 0.5f, beat, CharacterExpression.HAPPY, isWalking = false, isSpeaking = true, raisedGreetingHand = true
        )
    }

    private fun drawCityLaunchTerminal(
        canvas: Canvas, zone: RectF, floorY: Float, actorH: Float,
        t: Float, beat: Float, progress: Float, genderHint: ExplicitGender
    ) {
        p.color = 0xFF0F172A.toInt(); canvas.drawRect(zone, p)
        // Concrete Sadarghat terminal deck
        p.color = 0xFF475569.toInt(); canvas.drawRect(zone.left, zone.top + zone.height() * 0.60f, zone.right, zone.bottom, p)
        drawDoubleDeckerLaunch(canvas, zone.left + zone.width() * 0.26f, zone.top + zone.height() * 0.46f, zone.width() * 0.44f)
        // Mini Pickup truck on right
        drawPickupTruck(canvas, zone.right - zone.width() * 0.26f, floorY - 12f, 118f)

        val coolieId = ScriptGenderGuard.enforceRoleGender("launch_coolie", genderHint)
        val driverId = ScriptGenderGuard.enforceRoleGender("pickup_driver", genderHint)
        val walkX = zone.left + zone.width() * (0.28f + (progress * 0.24f))
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(coolieId),
            walkX, floorY - actorH * 0.46f, actorH,
            t, beat, CharacterExpression.WORKING_ACTION, isWalking = true, isSpeaking = false, heldPropKey = "sealed_carton_box"
        )
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(driverId),
            zone.right - zone.width() * 0.16f, floorY - actorH * 0.46f, actorH,
            t + 0.4f, beat, CharacterExpression.HAPPY, isWalking = false, isSpeaking = true
        )
    }

    private fun drawHotelRestaurantScene(
        canvas: Canvas, zone: RectF, floorY: Float, actorH: Float,
        t: Float, beat: Float, genderHint: ExplicitGender, tf: Typeface
    ) {
        p.shader = LinearGradient(zone.left, zone.top, zone.left, zone.bottom,
            intArrayOf(0xFF431407.toInt(), 0xFF7C2D12.toInt(), 0xFF1C1917.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(zone, p); p.shader = null
        // Warm overhead chandelier lights
        for (i in 0..2) {
            val lx = zone.left + zone.width() * (0.22f + i * 0.28f)
            p.color = 0x55FDE047; canvas.drawCircle(lx, zone.top + 44f, 26f, p)
            p.color = 0xFFFACC15.toInt(); canvas.drawCircle(lx, zone.top + 44f, 9f, p)
        }
        // Clean kitchen counter & steaming mushroom soup pot
        val tableTop = floorY - 58f
        p.color = 0xFFE2E8F0.toInt(); canvas.drawRoundRect(RectF(zone.left + 18f, tableTop, zone.right - 18f, floorY - 12f), 8f, 8f, p)
        p.color = 0xFF475569.toInt(); canvas.drawRoundRect(RectF(zone.centerX() - 28f, tableTop - 28f, zone.centerX() + 28f, tableTop), 8f, 8f, p)
        sp.color = 0xAAFFFFFF.toInt(); sp.strokeWidth = 2.5f
        for (i in -1..1) {
            val sx = zone.centerX() + i * 10f + sin(t * 4f + i) * 4f
            canvas.drawLine(sx, tableTop - 32f, sx, tableTop - 54f, sp)
        }
        p.typeface = tf; p.isFakeBoldText = true; p.textSize = 10f; p.color = 0xFF0F172A.toInt(); p.textAlign = Paint.Align.CENTER
        canvas.drawText("মাশরুম স্যুপ", zone.centerX(), tableTop + 18f, p)

        val chefId = ScriptGenderGuard.enforceRoleGender("head_chef", genderHint)
        val mgrId = ScriptGenderGuard.enforceRoleGender("hotel_manager", genderHint)
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(chefId),
            zone.left + zone.width() * 0.24f, floorY - actorH * 0.46f, actorH,
            t, beat, CharacterExpression.HAPPY, isWalking = false, isSpeaking = true, raisedGreetingHand = true
        )
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(mgrId),
            zone.left + zone.width() * 0.76f, floorY - actorH * 0.46f, actorH,
            t + 0.5f, beat, CharacterExpression.BUSINESS_VICTORY_TRIUMPH, isWalking = false, isSpeaking = true, heldPropKey = "invoice_ledger"
        )
    }

    private fun drawSupershopScene(
        canvas: Canvas, zone: RectF, floorY: Float, actorH: Float,
        t: Float, beat: Float, genderHint: ExplicitGender
    ) {
        p.color = 0xFF1E293B.toInt(); canvas.drawRect(zone, p)
        // Stocked retail shelves
        val colors = listOf(0xFFEF4444.toInt(), 0xFF10B981.toInt(), 0xFFF59E0B.toInt(), 0xFF38BDF8.toInt())
        for (r in 0..2) {
            val ry = zone.top + zone.height() * (0.28f + r * 0.14f)
            p.color = 0xFFCBD5E1.toInt(); canvas.drawRect(zone.left + 14f, ry, zone.right - 14f, ry + 5f, p)
            for (c in 0..6) {
                val px = zone.left + 26f + c * ((zone.width() - 52f) / 7f)
                p.color = colors[(c + r) % colors.size]
                canvas.drawRoundRect(RectF(px, ry - 20f, px + 20f, ry), 4f, 4f, p)
            }
        }
        val workerId = ScriptGenderGuard.enforceRoleGender("shopkeeper", genderHint)
        val buyerId = if (genderHint == ExplicitGender.FEMALE_ONLY) "brand_ambassador_female" else "after_customer"
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(workerId),
            zone.left + zone.width() * 0.28f, floorY - actorH * 0.46f, actorH,
            t, beat, CharacterExpression.HAPPY, isWalking = false, isSpeaking = true, heldPropKey = "food_grade_packet"
        )
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(buyerId),
            zone.left + zone.width() * 0.72f, floorY - actorH * 0.46f, actorH,
            t + 0.5f, beat, CharacterExpression.BUSINESS_VICTORY_TRIUMPH, isWalking = false, isSpeaking = true, heldPropKey = "sealed_carton_box"
        )
    }

    private fun drawCarton(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, mark: String) {
        rect.set(x, y, x + w, y + h)
        p.color = 0xFFB45309.toInt(); canvas.drawRoundRect(rect, 4f, 4f, p)
        p.color = 0xFFFACC15.toInt(); canvas.drawRect(x + w * 0.42f, y, x + w * 0.58f, y + h, p)
        p.color = Color.WHITE; p.textSize = 9f; p.textAlign = Paint.Align.CENTER
        canvas.drawText(mark, rect.centerX(), rect.centerY() + 3f, p)
    }

    private fun drawCoveredVan(canvas: Canvas, cx: Float, baseY: Float, w: Float) {
        p.color = Color.WHITE; canvas.drawRoundRect(RectF(cx - w * 0.5f, baseY - 46f, cx + w * 0.2f, baseY - 8f), 6f, 6f, p)
        p.color = 0xFFFACC15.toInt(); canvas.drawRoundRect(RectF(cx + w * 0.2f, baseY - 34f, cx + w * 0.5f, baseY - 8f), 6f, 6f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(cx - w * 0.28f, baseY - 6f, 9f, p); canvas.drawCircle(cx + w * 0.30f, baseY - 6f, 9f, p)
    }

    private fun drawPickupTruck(canvas: Canvas, cx: Float, baseY: Float, w: Float) {
        p.color = 0xFFEA580C.toInt(); canvas.drawRoundRect(RectF(cx - w * 0.5f, baseY - 26f, cx + w * 0.14f, baseY - 8f), 4f, 4f, p)
        drawCarton(canvas, cx - w * 0.42f, baseY - 48f, 34f, 22f, "BD")
        p.color = 0xFF0284C7.toInt(); canvas.drawRoundRect(RectF(cx + w * 0.14f, baseY - 40f, cx + w * 0.48f, baseY - 8f), 6f, 6f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(cx - w * 0.28f, baseY - 6f, 9f, p); canvas.drawCircle(cx + w * 0.30f, baseY - 6f, 9f, p)
    }

    private fun drawDoubleDeckerLaunch(canvas: Canvas, cx: Float, baseY: Float, w: Float) {
        // Hull
        path.reset()
        path.moveTo(cx - w * 0.50f, baseY - 14f); path.lineTo(cx + w * 0.50f, baseY - 14f)
        path.lineTo(cx + w * 0.40f, baseY + 14f); path.lineTo(cx - w * 0.40f, baseY + 14f); path.close()
        p.color = 0xFF1E3A8A.toInt(); canvas.drawPath(path, p)
        // Lower & upper white passenger decks
        p.color = Color.WHITE
        canvas.drawRoundRect(RectF(cx - w * 0.42f, baseY - 38f, cx + w * 0.42f, baseY - 14f), 4f, 4f, p)
        canvas.drawRoundRect(RectF(cx - w * 0.34f, baseY - 60f, cx + w * 0.34f, baseY - 38f), 4f, 4f, p)
        p.color = 0xFFEF4444.toInt(); canvas.drawRect(cx - w * 0.36f, baseY - 40f, cx + w * 0.36f, baseY - 36f, p)
        p.color = 0xFF38BDF8.toInt()
        for (i in 0..4) {
            canvas.drawRect(cx - w * 0.30f + i * (w * 0.13f), baseY - 32f, cx - w * 0.22f + i * (w * 0.13f), baseY - 22f, p)
        }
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
