package com.example.graphics.vehicles

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws crisp, realistic vector art for all 36 animated vehicles facing RIGHT (+X).
 * Caller mirrors horizontally when traveling Right-to-Left.
 * Local coordinate origin (0, 0) = bottom-center resting on the road / rail / water surface.
 */
internal object VehicleTrafficPainters {

    fun drawVehicle(
        canvas: Canvas,
        id: TrafficVehicleId,
        wheelAngleRad: Float,
        timeSec: Float
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val s = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        when (id) {
            TrafficVehicleId.BICYCLE -> drawBicycle(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.MOTORCYCLE -> drawMotorcycle(canvas, p, s, wheelAngleRad, isScooter = false)
            TrafficVehicleId.SCOOTER -> drawMotorcycle(canvas, p, s, wheelAngleRad, isScooter = true)
            TrafficVehicleId.RICKSHAW -> drawRickshaw(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.PEDAL_VAN -> drawPedalVan(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.EASY_BIKE_TOMTOM -> drawEasyBike(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.CNG_GREEN -> drawCng(canvas, p, s, wheelAngleRad, 0xFF059669.toInt())
            TrafficVehicleId.CNG_YELLOW -> drawCng(canvas, p, s, wheelAngleRad, 0xFFEAB308.toInt())
            TrafficVehicleId.LEGUNA -> drawLeguna(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.NOSIMON_BHOTBHOTI -> drawNosimon(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.PRIVATE_CAR_SEDAN -> drawSedanCar(canvas, p, s, wheelAngleRad, 0xFFE2E8F0.toInt(), isTaxi = false)
            TrafficVehicleId.TAXI_CAB -> drawSedanCar(canvas, p, s, wheelAngleRad, 0xFFFACC15.toInt(), isTaxi = true)
            TrafficVehicleId.MICROBUS_HIACE -> drawMicrobus(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.SUV_JEEP_CHANDER -> drawSuvJeep(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.LOCAL_BUS -> drawBus(canvas, p, s, wheelAngleRad, 0xFF16A34A.toInt(), 0xFFDCFCE7.toInt(), isCoach = false)
            TrafficVehicleId.HIGHWAY_COACH_BUS -> drawBus(canvas, p, s, wheelAngleRad, 0xFF0284C7.toInt(), 0xFF0F172A.toInt(), isCoach = true)
            TrafficVehicleId.DOUBLE_DECKER_BUS -> drawDoubleDeckerBus(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.PICKUP_TRUCK -> drawPickup(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.CARGO_TRUCK -> drawCargoTruck(canvas, p, s, wheelAngleRad, covered = false)
            TrafficVehicleId.COVERED_VAN -> drawCargoTruck(canvas, p, s, wheelAngleRad, covered = true)
            TrafficVehicleId.OIL_TANKER_LORRY -> drawOilTanker(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.TRACTOR_TILLER -> drawTractor(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.METRO_RAIL -> drawMetroRail(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.INTERCITY_TRAIN -> drawIntercityTrain(canvas, p, s, wheelAngleRad)
            TrafficVehicleId.ROWBOAT_DINGHY -> drawRowboat(canvas, p, s, timeSec)
            TrafficVehicleId.ENGINE_TRAWLER_SPEEDBOAT -> drawSpeedboat(canvas, p, s, timeSec)
            TrafficVehicleId.PASSENGER_LAUNCH -> drawLaunch(canvas, p, s)
            TrafficVehicleId.FERRY_BOAT -> drawFerry(canvas, p, s)
            TrafficVehicleId.CARGO_SHIP_BULKHEAD -> drawCargoShip(canvas, p, s)
            TrafficVehicleId.PASSENGER_AIRPLANE -> drawAirplane(canvas, p, s, timeSec)
            TrafficVehicleId.HELICOPTER -> drawHelicopter(canvas, p, s, timeSec)
            TrafficVehicleId.CAMERA_DRONE -> drawDrone(canvas, p, s, timeSec)
            TrafficVehicleId.AMBULANCE -> drawEmergencyVan(canvas, p, s, wheelAngleRad, timeSec, EmergencyKind.AMBULANCE)
            TrafficVehicleId.FIRE_TRUCK -> drawFireTruck(canvas, p, s, wheelAngleRad, timeSec)
            TrafficVehicleId.POLICE_CAR_VAN -> drawEmergencyVan(canvas, p, s, wheelAngleRad, timeSec, EmergencyKind.POLICE)
            TrafficVehicleId.GARBAGE_TRUCK -> drawGarbageTruck(canvas, p, s, wheelAngleRad)
        }
    }

    private enum class EmergencyKind { AMBULANCE, POLICE }

    private fun wheel(canvas: Canvas, cx: Float, cy: Float, r: Float, angleRad: Float, rimColor: Int = 0xFFE2E8F0.toInt(), spokes: Int = 5) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(cx, cy, r, p)
        p.color = rimColor
        canvas.drawCircle(cx, cy, r * 0.56f, p)
        val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF334155.toInt()
            strokeWidth = (r * 0.14f).coerceAtLeast(1.8f)
        }
        for (i in 0 until spokes) {
            val a = angleRad + i * (Math.PI * 2.0 / spokes).toFloat()
            canvas.drawLine(cx, cy, cx + cos(a) * r * 0.58f, cy + sin(a) * r * 0.58f, s)
        }
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(cx, cy, r * 0.18f, p)
    }

    private fun sirenBeacon(canvas: Canvas, x: Float, y: Float, timeSec: Float, redOnly: Boolean = false) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val flash = sin(timeSec * 16f) > 0f
        val activeColor = if (redOnly || flash) 0xFFEF4444.toInt() else 0xFF3B82F6.toInt()
        val glow = if (redOnly || flash) 0x66EF4444 else 0x663B82F6
        p.color = glow
        canvas.drawCircle(x, y, 22f, p)
        p.color = activeColor
        canvas.drawRoundRect(RectF(x - 9f, y - 5f, x + 9f, y + 4f), 3f, 3f, p)
    }

    private fun drawBicycle(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -34f, -20f, 19f, angle, 0xFFCBD5E1.toInt(), 8)
        wheel(canvas, 34f, -20f, 19f, angle, 0xFFCBD5E1.toInt(), 8)
        s.color = 0xFF22D3EE.toInt(); s.strokeWidth = 4.5f
        canvas.drawLine(-34f, -20f, -4f, -20f, s)
        canvas.drawLine(-34f, -20f, -14f, -44f, s)
        canvas.drawLine(-4f, -20f, -14f, -44f, s)
        canvas.drawLine(-4f, -20f, 22f, -44f, s)
        canvas.drawLine(-14f, -44f, 22f, -44f, s)
        canvas.drawLine(34f, -20f, 18f, -54f, s)
        // Seat & rider silhouette
        p.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(RectF(-24f, -49f, -6f, -43f), 3f, 3f, p)
        // Rider body
        p.color = 0xFFF59E0B.toInt(); canvas.drawRoundRect(RectF(-16f, -76f, 6f, -48f), 8f, 8f, p)
        p.color = 0xFFFDE68A.toInt(); canvas.drawCircle(-2f, -86f, 9f, p)
        // Red delivery bag accent
        p.color = 0xFFEF4444.toInt(); canvas.drawRoundRect(RectF(-34f, -76f, -16f, -52f), 4f, 4f, p)
    }

    private fun drawMotorcycle(canvas: Canvas, p: Paint, s: Paint, angle: Float, isScooter: Boolean) {
        wheel(canvas, -36f, -18f, 18f, angle, 0xFF94A3B8.toInt(), 6)
        wheel(canvas, 36f, -18f, 18f, angle, 0xFF94A3B8.toInt(), 6)
        p.color = if (isScooter) 0xFF0EA5E9.toInt() else 0xFFDC2626.toInt()
        canvas.drawRoundRect(RectF(-34f, -42f, 28f, -20f), 10f, 10f, p)
        p.color = 0xFF1E293B.toInt()
        canvas.drawRoundRect(RectF(-24f, -48f, 10f, -38f), 6f, 6f, p)
        // Front fork & headlight
        s.color = 0xFFCBD5E1.toInt(); s.strokeWidth = 5f
        canvas.drawLine(36f, -18f, 22f, -54f, s)
        p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(34f, -42f, 6f, p)
        // Helmeted Rider
        p.color = if (isScooter) 0xFF10B981.toInt() else 0xFF2563EB.toInt()
        canvas.drawRoundRect(RectF(-12f, -78f, 12f, -46f), 8f, 8f, p)
        p.color = 0xFFF8FAFC.toInt(); canvas.drawCircle(2f, -88f, 10f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawRect(3f, -92f, 12f, -85f, p)
    }

    private fun drawRickshaw(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -42f, -21f, 21f, angle, 0xFFFACC15.toInt(), 8)
        wheel(canvas, 44f, -18f, 18f, angle, 0xFFCBD5E1.toInt(), 8)
        // Colorful Bangladeshi painted rickshaw body & hood
        p.color = 0xFF15803D.toInt()
        canvas.drawRect(-52f, -52f, 4f, -22f, p)
        p.color = 0xFFDC2626.toInt()
        canvas.drawArc(RectF(-56f, -96f, 6f, -32f), 180f, 180f, true, p)
        p.color = 0xFFFACC15.toInt()
        canvas.drawRect(-52f, -36f, 4f, -28f, p)
        // Frame to front puller
        s.color = 0xFF0EA5E9.toInt(); s.strokeWidth = 4f
        canvas.drawLine(4f, -26f, 44f, -18f, s)
        canvas.drawLine(4f, -26f, 26f, -54f, s)
        // Puller silhouette
        p.color = 0xFF0284C7.toInt(); canvas.drawRoundRect(RectF(14f, -72f, 30f, -44f), 6f, 6f, p)
        p.color = 0xFFFDE68A.toInt(); canvas.drawCircle(22f, -80f, 7f, p)
    }

    private fun drawPedalVan(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -42f, -18f, 18f, angle, 0xFFCBD5E1.toInt(), 6)
        wheel(canvas, 44f, -18f, 18f, angle, 0xFFCBD5E1.toInt(), 6)
        // Flat wooden cargo bed + colorful veggies/goods
        p.color = 0xFF92400E.toInt(); canvas.drawRect(-64f, -36f, 16f, -24f, p)
        p.color = 0xFF16A34A.toInt(); canvas.drawCircle(-44f, -44f, 12f, p)
        p.color = 0xFFEF4444.toInt(); canvas.drawCircle(-22f, -44f, 11f, p)
        p.color = 0xFFFACC15.toInt(); canvas.drawCircle(0f, -42f, 10f, p)
        // Driver front
        s.color = 0xFF334155.toInt(); s.strokeWidth = 4f
        canvas.drawLine(16f, -26f, 44f, -18f, s)
        p.color = 0xFF1D4ED8.toInt(); canvas.drawRoundRect(RectF(18f, -68f, 34f, -40f), 6f, 6f, p)
        p.color = 0xFFFDE68A.toInt(); canvas.drawCircle(26f, -76f, 7f, p)
    }

    private fun drawEasyBike(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -48f, -15f, 15f, angle)
        wheel(canvas, 46f, -15f, 15f, angle)
        p.color = 0xFF0284C7.toInt(); canvas.drawRoundRect(RectF(-66f, -54f, 64f, -16f), 10f, 10f, p)
        p.color = 0xFFFACC15.toInt(); canvas.drawRect(-64f, -34f, 62f, -24f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(RectF(-68f, -86f, 62f, -76f), 6f, 6f, p)
        s.color = 0xFFCBD5E1.toInt(); s.strokeWidth = 4f
        canvas.drawLine(-58f, -78f, -58f, -50f, s)
        canvas.drawLine(0f, -78f, 0f, -50f, s)
        canvas.drawLine(52f, -78f, 56f, -50f, s)
        // Electric lightning badge
        p.color = 0xFF4ADE80.toInt(); canvas.drawCircle(-42f, -44f, 7f, p)
    }

    private fun drawCng(canvas: Canvas, p: Paint, s: Paint, angle: Float, bodyColor: Int) {
        wheel(canvas, -44f, -14f, 14f, angle)
        wheel(canvas, 44f, -14f, 14f, angle)
        p.color = bodyColor
        canvas.drawRoundRect(RectF(-62f, -50f, 62f, -14f), 16f, 16f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawArc(RectF(-60f, -88f, 54f, -26f), 180f, 180f, true, p)
        p.color = 0xFFBAE6FD.toInt()
        canvas.drawRect(22f, -70f, 50f, -44f, p)
        p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(60f, -32f, 5f, p)
        // Side safety cage bars
        s.color = 0xFFCBD5E1.toInt(); s.strokeWidth = 3f
        canvas.drawRect(-40f, -66f, 10f, -46f, s)
    }

    private fun drawLeguna(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -52f, -16f, 16f, angle)
        wheel(canvas, 50f, -16f, 16f, angle)
        p.color = 0xFF2563EB.toInt(); canvas.drawRoundRect(RectF(-76f, -76f, 72f, -18f), 10f, 10f, p)
        p.color = 0xFFFDE047.toInt(); canvas.drawRect(-76f, -44f, 72f, -34f, p)
        p.color = 0xFFBAE6FD.toInt(); canvas.drawRect(28f, -68f, 66f, -48f, p)
        // Open rear frame step
        p.color = 0xFF0F172A.toInt(); canvas.drawRect(-84f, -22f, -68f, -16f, p)
    }

    private fun drawNosimon(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -48f, -17f, 17f, angle, 0xFF78350F.toInt(), 6)
        wheel(canvas, 48f, -14f, 14f, angle, 0xFF78350F.toInt(), 5)
        p.color = 0xFFB45309.toInt(); canvas.drawRect(-74f, -46f, 24f, -20f, p)
        p.color = 0xFFFACC15.toInt(); canvas.drawRect(-64f, -64f, 10f, -46f, p)
        p.color = 0xFF475569.toInt(); canvas.drawRect(24f, -40f, 62f, -20f, p)
        p.color = 0xFFEF4444.toInt(); canvas.drawRect(44f, -52f, 52f, -40f, p)
    }

    private fun drawSedanCar(canvas: Canvas, p: Paint, s: Paint, angle: Float, bodyColor: Int, isTaxi: Boolean) {
        wheel(canvas, -48f, -16f, 16f, angle)
        wheel(canvas, 48f, -16f, 16f, angle)
        p.color = bodyColor
        canvas.drawRoundRect(RectF(-82f, -46f, 84f, -16f), 14f, 14f, p)
        val roof = Path().apply {
            moveTo(-54f, -44f); lineTo(-30f, -76f); lineTo(28f, -76f); lineTo(54f, -44f); close()
        }
        canvas.drawPath(roof, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawRect(-40f, -70f, 4f, -48f, p)
        canvas.drawRect(8f, -70f, 42f, -48f, p)
        if (isTaxi) {
            p.color = 0xFF0F172A.toInt(); canvas.drawRect(-14f, -86f, 14f, -76f, p)
        }
        p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(80f, -30f, 5f, p)
    }

    private fun drawMicrobus(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -58f, -16f, 16f, angle)
        wheel(canvas, 56f, -16f, 16f, angle)
        p.color = 0xFFF8FAFC.toInt(); canvas.drawRoundRect(RectF(-92f, -82f, 92f, -18f), 16f, 16f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawRect(-78f, -72f, -34f, -46f, p)
        canvas.drawRect(-26f, -72f, 20f, -46f, p)
        canvas.drawRect(28f, -72f, 82f, -46f, p)
        p.color = 0xFF0284C7.toInt(); canvas.drawRect(-90f, -40f, 90f, -34f, p)
    }

    private fun drawSuvJeep(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -54f, -20f, 20f, angle, 0xFFCBD5E1.toInt(), 6)
        wheel(canvas, 54f, -20f, 20f, angle, 0xFFCBD5E1.toInt(), 6)
        p.color = 0xFF1E3A8A.toInt(); canvas.drawRoundRect(RectF(-86f, -84f, 86f, -22f), 10f, 10f, p)
        p.color = 0xFF93C5FD.toInt()
        canvas.drawRect(-72f, -74f, -28f, -50f, p)
        canvas.drawRect(-20f, -74f, 22f, -50f, p)
        canvas.drawRect(30f, -74f, 76f, -50f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(-90f, -52f, 14f, p) // spare wheel
    }

    private fun drawBus(canvas: Canvas, p: Paint, s: Paint, angle: Float, mainColor: Int, stripe: Int, isCoach: Boolean) {
        wheel(canvas, -76f, -18f, 18f, angle)
        wheel(canvas, 76f, -18f, 18f, angle)
        p.color = mainColor; canvas.drawRoundRect(RectF(-126f, -92f, 126f, -18f), 14f, 14f, p)
        p.color = stripe; canvas.drawRect(-126f, -48f, 126f, -38f, p)
        p.color = if (isCoach) 0xFF38BDF8.toInt() else 0xFFBAE6FD.toInt()
        for (i in 0..5) {
            canvas.drawRect(-114f + i * 38f, -82f, -82f + i * 38f, -54f, p)
        }
        p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(122f, -30f, 6f, p)
    }

    private fun drawDoubleDeckerBus(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -76f, -18f, 18f, angle)
        wheel(canvas, 76f, -18f, 18f, angle)
        p.color = 0xFFB91C1C.toInt(); canvas.drawRoundRect(RectF(-124f, -138f, 124f, -18f), 14f, 14f, p)
        p.color = 0xFFFDE047.toInt(); canvas.drawRect(-124f, -78f, 124f, -70f, p)
        p.color = 0xFFBAE6FD.toInt()
        for (i in 0..5) {
            canvas.drawRect(-112f + i * 38f, -126f, -82f + i * 38f, -92f, p)
            canvas.drawRect(-112f + i * 38f, -64f, -82f + i * 38f, -38f, p)
        }
    }

    private fun drawPickup(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -52f, -18f, 18f, angle)
        wheel(canvas, 54f, -18f, 18f, angle)
        p.color = 0xFF0284C7.toInt()
        canvas.drawRect(-88f, -52f, 20f, -20f, p)
        canvas.drawRoundRect(RectF(20f, -82f, 88f, -20f), 10f, 10f, p)
        p.color = 0xFFBAE6FD.toInt(); canvas.drawRect(36f, -74f, 80f, -48f, p)
        // Cargo boxes inside bed
        p.color = 0xFFD97706.toInt(); canvas.drawRect(-76f, -74f, -40f, -52f, p)
    }

    private fun drawCargoTruck(canvas: Canvas, p: Paint, s: Paint, angle: Float, covered: Boolean) {
        wheel(canvas, -84f, -19f, 19f, angle)
        wheel(canvas, -42f, -19f, 19f, angle)
        wheel(canvas, 78f, -19f, 19f, angle)
        p.color = if (covered) 0xFFF8FAFC.toInt() else 0xFF16A34A.toInt()
        canvas.drawRect(-124f, -108f, 36f, -26f, p)
        if (!covered) {
            p.color = 0xFFFACC15.toInt(); canvas.drawRect(-124f, -64f, 36f, -54f, p)
        }
        p.color = 0xFFDC2626.toInt(); canvas.drawRoundRect(RectF(42f, -88f, 114f, -20f), 10f, 10f, p)
        p.color = 0xFFBAE6FD.toInt(); canvas.drawRect(66f, -78f, 106f, -52f, p)
    }

    private fun drawOilTanker(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -84f, -19f, 19f, angle)
        wheel(canvas, 0f, -19f, 19f, angle)
        wheel(canvas, 84f, -19f, 19f, angle)
        p.color = 0xFF94A3B8.toInt()
        canvas.drawRoundRect(RectF(-126f, -94f, 38f, -32f), 34f, 34f, p)
        p.color = 0xFFEA580C.toInt(); canvas.drawRect(-100f, -66f, 12f, -54f, p)
        p.color = 0xFF1E3A8A.toInt(); canvas.drawRoundRect(RectF(44f, -86f, 114f, -20f), 10f, 10f, p)
    }

    private fun drawTractor(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -38f, -30f, 30f, angle, 0xFFFACC15.toInt(), 6)
        wheel(canvas, 48f, -16f, 16f, angle, 0xFFFACC15.toInt(), 5)
        p.color = 0xFFDC2626.toInt(); canvas.drawRoundRect(RectF(-24f, -64f, 64f, -24f), 8f, 8f, p)
        p.color = 0xFF1E293B.toInt(); canvas.drawRect(-52f, -96f, -8f, -58f, p)
        p.color = 0xFF475569.toInt(); canvas.drawRect(36f, -88f, 44f, -62f, p)
    }

    private fun drawMetroRail(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        for (i in 0..1) {
            val ox = -110f + i * 180f
            p.color = 0xFFF8FAFC.toInt(); canvas.drawRoundRect(RectF(ox - 84f, -78f, ox + 84f, -16f), 18f, 18f, p)
            p.color = 0xFF16A34A.toInt(); canvas.drawRect(ox - 84f, -40f, ox + 84f, -28f, p)
            p.color = 0xFFDC2626.toInt(); canvas.drawRect(ox - 84f, -28f, ox + 84f, -20f, p)
            p.color = 0xFF0F172A.toInt()
            canvas.drawRect(ox - 66f, -68f, ox - 28f, -46f, p)
            canvas.drawRect(ox - 16f, -68f, ox + 22f, -46f, p)
            canvas.drawRect(ox + 34f, -68f, ox + 70f, -46f, p)
            wheel(canvas, ox - 50f, -12f, 10f, angle)
            wheel(canvas, ox + 50f, -12f, 10f, angle)
        }
    }

    private fun drawIntercityTrain(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        for (i in 0..1) {
            val ox = -110f + i * 180f
            p.color = 0xFF006A4E.toInt(); canvas.drawRoundRect(RectF(ox - 84f, -84f, ox + 84f, -18f), 10f, 10f, p)
            p.color = 0xFFF42A41.toInt(); canvas.drawRect(ox - 84f, -52f, ox + 84f, -38f, p)
            p.color = 0xFFFEF08A.toInt()
            for (wIdx in 0..3) {
                canvas.drawRect(ox - 68f + wIdx * 38f, -74f, ox - 42f + wIdx * 38f, -56f, p)
            }
            wheel(canvas, ox - 52f, -12f, 11f, angle)
            wheel(canvas, ox + 52f, -12f, 11f, angle)
        }
    }

    private fun drawRowboat(canvas: Canvas, p: Paint, s: Paint, timeSec: Float) {
        p.color = 0xFF78350F.toInt()
        val hull = Path().apply {
            moveTo(-76f, -20f); quadTo(0f, 12f, 78f, -24f); lineTo(56f, 0f); lineTo(-56f, 0f); close()
        }
        canvas.drawPath(hull, p)
        // Animated rowing oar
        val oarSwing = sin(timeSec * 4.2f) * 18f
        s.color = 0xFFFDE68A.toInt(); s.strokeWidth = 5f
        canvas.drawLine(0f, -26f, -22f + oarSwing, 8f, s)
        // Boatman
        p.color = 0xFFF8FAFC.toInt(); canvas.drawCircle(0f, -52f, 9f, p)
        p.color = 0xFF0284C7.toInt(); canvas.drawRoundRect(RectF(-10f, -44f, 10f, -18f), 6f, 6f, p)
    }

    private fun drawSpeedboat(canvas: Canvas, p: Paint, s: Paint, timeSec: Float) {
        p.color = 0xFFF8FAFC.toInt()
        canvas.drawPath(Path().apply { moveTo(-78f, -26f); lineTo(84f, -26f); lineTo(62f, 0f); lineTo(-66f, 0f); close() }, p)
        p.color = 0xFF0284C7.toInt(); canvas.drawRect(-52f, -46f, 26f, -26f, p)
        // White wake spray behind boat
        p.color = 0x99FFFFFF.toInt()
        for (i in 0..3) {
            canvas.drawCircle(-88f - i * 16f, -4f + sin(timeSec * 12f + i) * 4f, 7f - i, p)
        }
    }

    private fun drawLaunch(canvas: Canvas, p: Paint, s: Paint) {
        p.color = 0xFFDC2626.toInt(); canvas.drawRect(-122f, -24f, 122f, 0f, p)
        p.color = 0xFFF8FAFC.toInt()
        canvas.drawRect(-108f, -58f, 108f, -24f, p)
        canvas.drawRect(-84f, -92f, 84f, -58f, p)
        p.color = 0xFF0284C7.toInt()
        for (i in 0..6) canvas.drawRect(-94f + i * 28f, -50f, -76f + i * 28f, -32f, p)
    }

    private fun drawFerry(canvas: Canvas, p: Paint, s: Paint) {
        p.color = 0xFF334155.toInt(); canvas.drawRect(-126f, -24f, 126f, 0f, p)
        p.color = 0xFFE2E8F0.toInt(); canvas.drawRect(-104f, -38f, 104f, -24f, p)
        p.color = 0xFFDC2626.toInt(); canvas.drawRect(-82f, -70f, -20f, -38f, p) // bus on ferry
        p.color = 0xFF16A34A.toInt(); canvas.drawRect(8f, -66f, 76f, -38f, p) // truck on ferry
    }

    private fun drawCargoShip(canvas: Canvas, p: Paint, s: Paint) {
        p.color = 0xFF0F172A.toInt(); canvas.drawPath(Path().apply { moveTo(-136f, -26f); lineTo(136f, -26f); lineTo(116f, 0f); lineTo(-118f, 0f); close() }, p)
        val cols = intArrayOf(0xFFDC2626.toInt(), 0xFF2563EB.toInt(), 0xFFF59E0B.toInt(), 0xFF16A34A.toInt())
        for (i in 0..4) {
            p.color = cols[i % cols.size]
            canvas.drawRect(-114f + i * 38f, -58f, -80f + i * 38f, -26f, p)
        }
        p.color = 0xFFF8FAFC.toInt(); canvas.drawRect(78f, -88f, 118f, -26f, p)
    }

    private fun drawAirplane(canvas: Canvas, p: Paint, s: Paint, timeSec: Float) {
        // Contrail streak behind jet
        p.color = 0x66FFFFFF
        canvas.drawRoundRect(RectF(-220f, -28f, -92f, -18f), 6f, 6f, p)
        // Fuselage
        p.color = 0xFFF8FAFC.toInt(); canvas.drawRoundRect(RectF(-92f, -38f, 96f, -10f), 20f, 20f, p)
        p.color = 0xFFDC2626.toInt()
        canvas.drawPath(Path().apply { moveTo(-88f, -32f); lineTo(-110f, -72f); lineTo(-64f, -34f); close() }, p)
        p.color = 0xFF16A34A.toInt(); canvas.drawRect(-82f, -24f, 84f, -18f, p)
        // Wing
        p.color = 0xFFCBD5E1.toInt()
        canvas.drawPath(Path().apply { moveTo(-16f, -22f); lineTo(-50f, 16f); lineTo(18f, -22f); close() }, p)
    }

    private fun drawHelicopter(canvas: Canvas, p: Paint, s: Paint, timeSec: Float) {
        val rotorW = 36f + kotlin.math.abs(sin(timeSec * 36f)) * 58f
        s.color = 0xFF0F172A.toInt(); s.strokeWidth = 5f
        canvas.drawLine(-rotorW, -64f, rotorW, -64f, s)
        canvas.drawLine(0f, -64f, 0f, -48f, s)
        p.color = 0xFF0284C7.toInt(); canvas.drawRoundRect(RectF(-44f, -50f, 52f, -14f), 20f, 20f, p)
        p.color = 0xFFBAE6FD.toInt(); canvas.drawArc(RectF(6f, -46f, 48f, -18f), 270f, 90f, true, p)
        p.color = 0xFF0284C7.toInt(); canvas.drawRect(-102f, -38f, -40f, -26f, p)
        s.color = 0xFF334155.toInt(); s.strokeWidth = 4f
        canvas.drawLine(-34f, -4f, 44f, -4f, s)
    }

    private fun drawDrone(canvas: Canvas, p: Paint, s: Paint, timeSec: Float) {
        val spin = 12f + kotlin.math.abs(sin(timeSec * 40f)) * 16f
        s.color = 0xFFCBD5E1.toInt(); s.strokeWidth = 4f
        canvas.drawLine(-54f, -24f, 54f, -24f, s)
        canvas.drawLine(-54f - spin, -34f, -54f + spin, -34f, s)
        canvas.drawLine(54f - spin, -34f, 54f + spin, -34f, s)
        p.color = 0xFF1E293B.toInt(); canvas.drawRoundRect(RectF(-26f, -34f, 26f, -14f), 10f, 10f, p)
        p.color = 0xFF22D3EE.toInt(); canvas.drawCircle(0f, -12f, 8f, p)
        p.color = 0xFF4ADE80.toInt(); canvas.drawCircle(48f, -24f, 4f, p)
    }

    private fun drawEmergencyVan(canvas: Canvas, p: Paint, s: Paint, angle: Float, timeSec: Float, kind: EmergencyKind) {
        wheel(canvas, -60f, -17f, 17f, angle)
        wheel(canvas, 58f, -17f, 17f, angle)
        val body = if (kind == EmergencyKind.AMBULANCE) 0xFFFFFFFF.toInt() else 0xFF1D4ED8.toInt()
        p.color = body; canvas.drawRoundRect(RectF(-94f, -86f, 94f, -18f), 12f, 12f, p)
        if (kind == EmergencyKind.AMBULANCE) {
            p.color = 0xFFEF4444.toInt()
            canvas.drawRect(-34f, -68f, -22f, -34f, p)
            canvas.drawRect(-45f, -57f, -11f, -45f, p)
        } else {
            p.color = 0xFFFDE047.toInt(); canvas.drawRect(-94f, -44f, 94f, -34f, p)
        }
        p.color = 0xFFBAE6FD.toInt(); canvas.drawRect(36f, -76f, 84f, -48f, p)
        sirenBeacon(canvas, 44f, -90f, timeSec, redOnly = kind == EmergencyKind.AMBULANCE)
    }

    private fun drawFireTruck(canvas: Canvas, p: Paint, s: Paint, angle: Float, timeSec: Float) {
        wheel(canvas, -74f, -19f, 19f, angle)
        wheel(canvas, 70f, -19f, 19f, angle)
        p.color = 0xFFDC2626.toInt(); canvas.drawRoundRect(RectF(-112f, -92f, 108f, -20f), 10f, 10f, p)
        p.color = 0xFFE2E8F0.toInt(); canvas.drawRect(-100f, -106f, 54f, -92f, p) // rescue ladder
        p.color = 0xFFBAE6FD.toInt(); canvas.drawRect(52f, -80f, 98f, -50f, p)
        sirenBeacon(canvas, 70f, -96f, timeSec, redOnly = true)
    }

    private fun drawGarbageTruck(canvas: Canvas, p: Paint, s: Paint, angle: Float) {
        wheel(canvas, -74f, -19f, 19f, angle)
        wheel(canvas, 72f, -19f, 19f, angle)
        p.color = 0xFF15803D.toInt(); canvas.drawRoundRect(RectF(-114f, -96f, 34f, -24f), 8f, 8f, p)
        p.color = 0xFFFACC15.toInt(); canvas.drawRect(-114f, -62f, 34f, -52f, p)
        p.color = 0xFFF8FAFC.toInt(); canvas.drawRoundRect(RectF(40f, -82f, 106f, -22f), 10f, 10f, p)
        p.color = 0xFF0284C7.toInt(); canvas.drawRect(60f, -72f, 98f, -48f, p)
    }
}
