package com.example.graphics.scenes

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.min

/**
 * Renders 29 distinct architectural, road, bridge & terminal vector backdrops:
 * - Category 2: City, Urban & Modern Architecture (9 scenes)
 * - Category 3: Roads, Highways & Bridges (10 scenes)
 * - Category 4: Terminals, Stations & Ports (10 scenes)
 */
internal object UrbanRoadTerminalScenesPainter {

    fun draw(canvas: Canvas, w: Float, h: Float, id: WorldSceneId): Boolean {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val s = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        when (id) {
            // --- Category 2: City, Urban & Modern Architecture ---
            WorldSceneId.DHAKA_METRO_FLYOVER -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFE0F2FE.toInt()))
                ScenePrimitives.clouds(canvas, w, h, count = 3)
                for (i in 0..7) {
                    ScenePrimitives.skyscraper(canvas, w * (0.04f + i * 0.12f), h * 0.66f, w * 0.10f, h * (0.20f + (i % 4) * 0.08f), 0xFF475569.toInt(), 0xFFBAE6FD.toInt(), 2)
                }
                // Elevated Metro Viaduct & Pillars
                p.color = 0xFF94A3B8.toInt()
                canvas.drawRect(0f, h * 0.44f, w, h * 0.49f, p)
                canvas.drawRect(w * 0.22f, h * 0.49f, w * 0.28f, h * 0.72f, p)
                canvas.drawRect(w * 0.72f, h * 0.49f, w * 0.78f, h * 0.72f, p)
                // Sleek Dhaka Metro Train
                p.color = 0xFFF8FAFC.toInt()
                canvas.drawRoundRect(RectF(w * 0.16f, h * 0.37f, w * 0.84f, h * 0.445f), 14f, 14f, p)
                p.color = 0xFF16A34A.toInt()
                canvas.drawRect(w * 0.16f, h * 0.415f, w * 0.84f, h * 0.43f, p)
                p.color = 0xFFDC2626.toInt()
                canvas.drawRect(w * 0.16f, h * 0.43f, w * 0.84f, h * 0.44f, p)
                // Busy lower flyover road
                p.color = 0xFF1E293B.toInt(); canvas.drawRect(0f, h * 0.70f, w, h, p)
                ScenePrimitives.perspectiveRoad(canvas, w, h, h * 0.68f, w * 0.12f, w * 0.56f, 0xFF1E293B.toInt(), 0xFFFDE047.toInt(), lanes = 2)
            }
            WorldSceneId.MODERN_SKYSCRAPERS -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0C4A6E.toInt(), 0xFF0284C7.toInt(), 0xFFBAE6FD.toInt()))
                ScenePrimitives.clouds(canvas, w, h, count = 4)
                val colors = intArrayOf(0xFF1E293B.toInt(), 0xFF334155.toInt(), 0xFF0F172A.toInt())
                for (i in 0..8) {
                    val bw = w * 0.12f
                    val bh = h * (0.34f + ((i * 3) % 5) * 0.08f)
                    ScenePrimitives.skyscraper(canvas, w * (0.0f + i * 0.115f), h * 0.90f, bw, bh, colors[i % 3], 0xFF7DD3FC.toInt(), 2)
                }
                p.color = 0xFF0F172A.toInt(); canvas.drawRect(0f, h * 0.90f, w, h, p)
            }
            WorldSceneId.NEON_CITY_NIGHT -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF020617.toInt(), 0xFF1E1B4B.toInt(), 0xFF4C1D95.toInt()))
                ScenePrimitives.stars(canvas, w, h, 32, 9)
                for (i in 0..8) {
                    val winCol = when (i % 3) { 0 -> 0xFF22D3EE.toInt(); 1 -> 0xFFE879F9.toInt(); else -> 0xFFFDE047.toInt() }
                    ScenePrimitives.skyscraper(canvas, w * (0.02f + i * 0.115f), h * 0.80f, w * 0.105f, h * (0.28f + (i % 4) * 0.10f), 0xFF0F172A.toInt(), winCol, 2)
                }
                p.color = 0xFF020617.toInt(); canvas.drawRect(0f, h * 0.80f, w, h, p)
                ScenePrimitives.streetLamp(canvas, w * 0.14f, h * 0.84f, h * 0.14f, 0x8822D3EE.toInt())
                ScenePrimitives.streetLamp(canvas, w * 0.82f, h * 0.84f, h * 0.14f, 0x88E879F9.toInt())
            }
            WorldSceneId.APARTMENT_COMPLEX -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF38BDF8.toInt(), 0xFFBAE6FD.toInt(), 0xFFF1F5F9.toInt()))
                ScenePrimitives.skyscraper(canvas, w * 0.10f, h * 0.78f, w * 0.24f, h * 0.44f, 0xFFFEF3C7.toInt(), 0xFF38BDF8.toInt(), 1)
                ScenePrimitives.skyscraper(canvas, w * 0.38f, h * 0.78f, w * 0.26f, h * 0.50f, 0xFFE2E8F0.toInt(), 0xFF0284C7.toInt(), 1)
                ScenePrimitives.skyscraper(canvas, w * 0.68f, h * 0.78f, w * 0.24f, h * 0.40f, 0xFFFECACA.toInt(), 0xFF38BDF8.toInt(), 1)
                p.color = 0xFF16A34A.toInt(); canvas.drawRect(0f, h * 0.78f, w, h, p)
                ScenePrimitives.tree(canvas, w * 0.08f, h * 0.82f, h * 0.15f)
                ScenePrimitives.tree(canvas, w * 0.92f, h * 0.82f, h * 0.15f)
            }
            WorldSceneId.CITY_PARK_LAKE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFDCFCE7.toInt()))
                ScenePrimitives.hillRange(canvas, w, h, 0.48f, 0.04f, 0xFF15803D.toInt())
                p.color = 0xFF0284C7.toInt(); canvas.drawRect(0f, h * 0.48f, w, h * 0.74f, p)
                ScenePrimitives.waterRipples(canvas, w, h * 0.52f, h * 0.72f, 0x88E0F2FE.toInt(), 0f, 8)
                p.color = 0xFFCBD5E1.toInt(); canvas.drawRect(0f, h * 0.74f, w, h, p)
                ScenePrimitives.tree(canvas, w * 0.15f, h * 0.74f, h * 0.22f)
                ScenePrimitives.tree(canvas, w * 0.85f, h * 0.74f, h * 0.22f)
                ScenePrimitives.streetLamp(canvas, w * 0.50f, h * 0.74f, h * 0.14f)
            }
            WorldSceneId.CORPORATE_GLASS_BUILDING -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A8A.toInt(), 0xFF38BDF8.toInt()))
                ScenePrimitives.skyscraper(canvas, w * 0.20f, h * 0.86f, w * 0.60f, h * 0.68f, 0xFF0C4A6E.toInt(), 0xFF67E8F9.toInt(), 1)
                p.color = 0x22FFFFFF
                canvas.drawPath(Path().apply { moveTo(w * 0.20f, h * 0.18f); lineTo(w * 0.56f, h * 0.18f); lineTo(w * 0.20f, h * 0.86f); close() }, p)
                p.color = 0xFF1E293B.toInt(); canvas.drawRect(0f, h * 0.86f, w, h, p)
            }
            WorldSceneId.CONFERENCE_ROOM -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFF334155.toInt()))
                // Large glass city window
                p.color = 0xFF0EA5E9.toInt(); canvas.drawRect(w * 0.08f, h * 0.16f, w * 0.92f, h * 0.50f, p)
                s.color = 0xFF334155.toInt(); s.strokeWidth = 6f
                canvas.drawRect(w * 0.08f, h * 0.16f, w * 0.92f, h * 0.50f, s)
                // Glossy boardroom table
                p.color = 0xFF78350F.toInt()
                val tbl = Path().apply {
                    moveTo(w * 0.22f, h * 0.62f); lineTo(w * 0.78f, h * 0.62f); lineTo(w * 0.92f, h * 0.86f); lineTo(w * 0.08f, h * 0.86f); close()
                }
                canvas.drawPath(tbl, p)
                p.color = 0xFF0284C7.toInt(); canvas.drawRect(w * 0.28f, h * 0.24f, w * 0.72f, h * 0.44f, p)
            }
            WorldSceneId.TECH_HUB_OFFICE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF090D16.toInt(), 0xFF0F172A.toInt(), 0xFF1E1B4B.toInt()))
                p.color = 0x3322D3EE
                for (i in 0..8) {
                    canvas.drawLine(0f, h * (0.14f + i * 0.10f), w, h * (0.14f + i * 0.10f), p)
                    canvas.drawLine(w * (0.10f + i * 0.10f), 0f, w * (0.10f + i * 0.10f), h, p)
                }
                p.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(RectF(w * 0.12f, h * 0.26f, w * 0.88f, h * 0.78f), 20f, 20f, p)
                s.color = 0xFF22D3EE.toInt(); s.strokeWidth = 3f
                canvas.drawRoundRect(RectF(w * 0.12f, h * 0.26f, w * 0.88f, h * 0.78f), 20f, 20f, s)
            }
            WorldSceneId.BANK_BUILDING -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0C4A6E.toInt(), 0xFF38BDF8.toInt(), 0xFFE0F2FE.toInt()))
                p.color = 0xFFE2E8F0.toInt()
                canvas.drawRect(w * 0.14f, h * 0.34f, w * 0.86f, h * 0.80f, p)
                // Classical pediment triangle
                p.color = 0xFF0F766E.toInt()
                val ped = Path().apply {
                    moveTo(w * 0.10f, h * 0.35f); lineTo(w * 0.50f, h * 0.20f); lineTo(w * 0.90f, h * 0.35f); close()
                }
                canvas.drawPath(ped, p)
                // Pillars
                p.color = 0xFFF8FAFC.toInt()
                for (i in 0..4) {
                    val px = w * (0.20f + i * 0.14f)
                    canvas.drawRect(px, h * 0.36f, px + w * 0.055f, h * 0.80f, p)
                }
                p.color = 0xFF334155.toInt(); canvas.drawRect(0f, h * 0.80f, w, h, p)
            }

            // --- Category 3: Roads, Highways & Bridges ---
            WorldSceneId.FOUR_LANE_HIGHWAY -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFDCFCE7.toInt()))
                ScenePrimitives.sun(canvas, w * 0.78f, h * 0.18f, min(w, h) * 0.055f)
                p.color = 0xFF16A34A.toInt(); canvas.drawRect(0f, h * 0.48f, w, h, p)
                ScenePrimitives.perspectiveRoad(canvas, w, h, h * 0.48f, w * 0.06f, w * 0.52f, 0xFF1E293B.toInt(), 0xFFFFFFFF.toInt(), dashed = true, lanes = 3)
                ScenePrimitives.streetLamp(canvas, w * 0.10f, h * 0.66f, h * 0.18f)
                ScenePrimitives.streetLamp(canvas, w * 0.90f, h * 0.66f, h * 0.18f)
            }
            WorldSceneId.BROKEN_POTHOLE_ROAD -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF64748B.toInt(), 0xFFCBD5E1.toInt(), 0xFFE2E8F0.toInt()))
                p.color = 0xFF4D7C0F.toInt(); canvas.drawRect(0f, h * 0.48f, w, h, p)
                ScenePrimitives.perspectiveRoad(canvas, w, h, h * 0.48f, w * 0.05f, w * 0.46f, 0xFF334155.toInt(), 0xFF94A3B8.toInt(), dashed = false, lanes = 0)
                // Dark muddy potholes
                p.color = 0xFF78350F.toInt()
                canvas.drawOval(RectF(w * 0.28f, h * 0.66f, w * 0.48f, h * 0.73f), p)
                canvas.drawOval(RectF(w * 0.52f, h * 0.78f, w * 0.76f, h * 0.87f), p)
                canvas.drawOval(RectF(w * 0.36f, h * 0.56f, w * 0.50f, h * 0.60f), p)
                p.color = 0xFF0EA5E9.toInt()
                canvas.drawOval(RectF(w * 0.32f, h * 0.675f, w * 0.44f, h * 0.715f), p)
                canvas.drawOval(RectF(w * 0.56f, h * 0.795f, w * 0.71f, h * 0.855f), p)
            }
            WorldSceneId.WATERLOGGED_MUDDY_ROAD -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF334155.toInt(), 0xFF64748B.toInt(), 0xFF94A3B8.toInt()))
                p.shader = LinearGradient(0f, h * 0.50f, 0f, h, intArrayOf(0xFF78350F.toInt(), 0xFF451A03.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.50f, w, h, p); p.shader = null
                ScenePrimitives.waterRipples(canvas, w, h * 0.54f, h * 0.94f, 0x8893C5FD.toInt(), 0f, 16)
                ScenePrimitives.tinShedHouse(canvas, w * 0.16f, h * 0.52f, w * 0.18f, h * 0.08f)
                ScenePrimitives.tinShedHouse(canvas, w * 0.84f, h * 0.52f, w * 0.18f, h * 0.08f)
            }
            WorldSceneId.HILLY_ZIGZAG_ROAD -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFDCFCE7.toInt()))
                ScenePrimitives.hillRange(canvas, w, h, 0.44f, 0.14f, 0xFF14532D.toInt())
                ScenePrimitives.hillRange(canvas, w, h, 0.62f, 0.12f, 0xFF15803D.toInt(), 1.4f)
                s.color = 0xFF334155.toInt(); s.strokeWidth = w * 0.08f; s.strokeCap = Paint.Cap.ROUND
                val zz = Path().apply {
                    moveTo(w * 0.16f, h * 0.48f)
                    lineTo(w * 0.80f, h * 0.60f)
                    lineTo(w * 0.18f, h * 0.74f)
                    lineTo(w * 0.84f, h * 0.92f)
                }
                canvas.drawPath(zz, s)
            }
            WorldSceneId.BRICK_HERRINGBONE_ROAD -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFDCFCE7.toInt()))
                p.color = 0xFF22C55E.toInt(); canvas.drawRect(0f, h * 0.50f, w, h, p)
                ScenePrimitives.perspectiveRoad(canvas, w, h, h * 0.50f, w * 0.04f, w * 0.36f, 0xFFB91C1C.toInt(), 0xFFFCA5A5.toInt(), dashed = true, lanes = 1)
                ScenePrimitives.tree(canvas, w * 0.15f, h * 0.62f, h * 0.22f)
                ScenePrimitives.tree(canvas, w * 0.85f, h * 0.64f, h * 0.22f)
            }
            WorldSceneId.TRAFFIC_SIGNAL_INTERSECTION -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF1E3A8A.toInt(), 0xFF60A5FA.toInt(), 0xFFDBEAFE.toInt()))
                p.color = 0xFF1E293B.toInt(); canvas.drawRect(0f, h * 0.52f, w, h, p)
                // Zebra crossing
                p.color = 0xFFF8FAFC.toInt()
                for (i in 0..6) {
                    canvas.drawRect(w * (0.12f + i * 0.12f), h * 0.70f, w * (0.19f + i * 0.12f), h * 0.82f, p)
                }
                // Traffic light post
                p.color = 0xFF0F172A.toInt()
                canvas.drawRect(w * 0.76f, h * 0.24f, w * 0.84f, h * 0.48f, p)
                canvas.drawRect(w * 0.79f, h * 0.48f, w * 0.81f, h * 0.72f, p)
                p.color = 0xFFEF4444.toInt(); canvas.drawCircle(w * 0.80f, h * 0.29f, 10f, p)
                p.color = 0xFFFACC15.toInt(); canvas.drawCircle(w * 0.80f, h * 0.36f, 10f, p)
                p.color = 0xFF22C55E.toInt(); canvas.drawCircle(w * 0.80f, h * 0.43f, 10f, p)
            }
            WorldSceneId.MEGA_RIVER_BRIDGE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFE0F2FE.toInt()))
                p.color = 0xFF0369A1.toInt(); canvas.drawRect(0f, h * 0.58f, w, h, p)
                // Iconic Padma-style steel truss bridge spans
                p.color = 0xFF64748B.toInt()
                canvas.drawRect(0f, h * 0.44f, w, h * 0.48f, p)
                s.color = 0xFF334155.toInt(); s.strokeWidth = 5f
                val trussTop = h * 0.36f; val trussBot = h * 0.44f
                canvas.drawLine(0f, trussTop, w, trussTop, s)
                for (i in 0..9) {
                    val x0 = w * i / 10f; val x1 = w * (i + 1) / 10f
                    canvas.drawLine(x0, trussBot, (x0 + x1) * 0.5f, trussTop, s)
                    canvas.drawLine((x0 + x1) * 0.5f, trussTop, x1, trussBot, s)
                }
                // Giant concrete piers
                p.color = 0xFFCBD5E1.toInt()
                for (px in floatArrayOf(0.18f, 0.50f, 0.82f)) {
                    canvas.drawRect(w * px - 18f, h * 0.48f, w * px + 18f, h * 0.68f, p)
                }
                ScenePrimitives.waterRipples(canvas, w, h * 0.66f, h * 0.94f, 0x88BAE6FD.toInt(), 0f, 14)
            }
            WorldSceneId.UNDERPASS_TUNNEL -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF020617.toInt(), 0xFF0F172A.toInt(), 0xFF1E293B.toInt()))
                p.color = 0xFF334155.toInt()
                canvas.drawArc(RectF(w * 0.08f, h * 0.14f, w * 0.92f, h * 0.94f), 180f, 180f, true, p)
                p.color = 0xFF020617.toInt()
                canvas.drawArc(RectF(w * 0.22f, h * 0.28f, w * 0.78f, h * 0.86f), 180f, 180f, true, p)
                // Glowing ceiling strip lights
                p.color = 0xFFFDE047.toInt()
                canvas.drawRect(w * 0.44f, h * 0.24f, w * 0.56f, h * 0.26f, p)
                ScenePrimitives.perspectiveRoad(canvas, w, h, h * 0.52f, w * 0.16f, w * 0.48f, 0xFF0F172A.toInt(), 0xFFFACC15.toInt(), lanes = 2)
            }
            WorldSceneId.FOOT_OVERBRIDGE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFE2E8F0.toInt()))
                p.color = 0xFF1E293B.toInt(); canvas.drawRect(0f, h * 0.62f, w, h, p)
                // Steel overhead footbridge
                p.color = 0xFF0284C7.toInt(); canvas.drawRect(w * 0.04f, h * 0.34f, w * 0.96f, h * 0.40f, p)
                p.color = 0xFF334155.toInt()
                canvas.drawRect(w * 0.10f, h * 0.40f, w * 0.14f, h * 0.66f, p)
                canvas.drawRect(w * 0.86f, h * 0.40f, w * 0.90f, h * 0.66f, p)
                ScenePrimitives.perspectiveRoad(canvas, w, h, h * 0.60f, w * 0.16f, w * 0.56f, 0xFF1E293B.toInt(), 0xFFFACC15.toInt(), lanes = 2)
            }
            WorldSceneId.RAILWAY_TRACK_CROSSING -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF38BDF8.toInt(), 0xFFBAE6FD.toInt(), 0xFFDCFCE7.toInt()))
                p.color = 0xFF4D7C0F.toInt(); canvas.drawRect(0f, h * 0.50f, w, h, p)
                // Sleepers + Steel Rails
                p.color = 0xFF5C4033.toInt()
                for (i in 0..10) {
                    val y = h * (0.52f + i * 0.048f)
                    canvas.drawRect(w * (0.44f - i * 0.03f), y, w * (0.56f + i * 0.03f), y + 8f, p)
                }
                s.color = 0xFFCBD5E1.toInt(); s.strokeWidth = 7f
                canvas.drawLine(w * 0.46f, h * 0.50f, w * 0.24f, h, s)
                canvas.drawLine(w * 0.54f, h * 0.50f, w * 0.76f, h, s)
                // Black-yellow crossing gate bar
                p.color = 0xFFFACC15.toInt(); canvas.drawRect(w * 0.10f, h * 0.60f, w * 0.90f, h * 0.625f, p)
            }

            // --- Category 4: Terminals, Stations & Ports ---
            WorldSceneId.BUS_TERMINAL_COUNTER -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFFBAE6FD.toInt(), 0xFFE2E8F0.toInt()))
                p.color = 0xFF1E3A8A.toInt(); canvas.drawRect(w * 0.06f, h * 0.26f, w * 0.94f, h * 0.46f, p)
                p.color = 0xFF334155.toInt(); canvas.drawRect(0f, h * 0.46f, w, h, p)
                // Parked Intercity Buses
                for (bx in floatArrayOf(0.12f, 0.42f, 0.72f)) {
                    p.color = if (bx < 0.4f) 0xFFDC2626.toInt() else if (bx < 0.7f) 0xFF16A34A.toInt() else 0xFF2563EB.toInt()
                    canvas.drawRoundRect(RectF(w * bx, h * 0.50f, w * (bx + 0.22f), h * 0.72f), 14f, 14f, p)
                    p.color = 0xFFBAE6FD.toInt()
                    canvas.drawRect(w * (bx + 0.02f), h * 0.54f, w * (bx + 0.20f), h * 0.62f, p)
                }
            }
            WorldSceneId.CNG_AUTO_STAND -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFDCFCE7.toInt()))
                p.color = 0xFF334155.toInt(); canvas.drawRect(0f, h * 0.56f, w, h, p)
                // Classic green Bangladeshi CNG Auto-rickshaws
                for (cx in floatArrayOf(0.24f, 0.54f, 0.80f)) {
                    p.color = 0xFF16A34A.toInt()
                    canvas.drawRoundRect(RectF(w * (cx - 0.11f), h * 0.58f, w * (cx + 0.11f), h * 0.72f), 18f, 18f, p)
                    p.color = 0xFF0F172A.toInt()
                    canvas.drawCircle(w * (cx - 0.07f), h * 0.73f, 12f, p)
                    canvas.drawCircle(w * (cx + 0.07f), h * 0.73f, 12f, p)
                }
            }
            WorldSceneId.TRUCK_TERMINAL -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0C4A6E.toInt(), 0xFF7DD3FC.toInt(), 0xFFE2E8F0.toInt()))
                p.color = 0xFF475569.toInt(); canvas.drawRect(0f, h * 0.54f, w, h, p)
                for (i in 0..2) {
                    val tx = w * (0.08f + i * 0.30f)
                    p.color = if (i % 2 == 0) 0xFFF59E0B.toInt() else 0xFFDC2626.toInt()
                    canvas.drawRect(tx, h * 0.50f, tx + w * 0.18f, h * 0.68f, p)
                    p.color = 0xFF1E3A8A.toInt()
                    canvas.drawRect(tx + w * 0.18f, h * 0.54f, tx + w * 0.25f, h * 0.68f, p)
                }
            }
            WorldSceneId.RAILWAY_STATION_PLATFORM -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFFBAE6FD.toInt(), 0xFFF1F5F9.toInt()))
                // Platform canopy roof
                p.color = 0xFF1E293B.toInt()
                canvas.drawRect(0f, h * 0.24f, w, h * 0.32f, p)
                for (px in floatArrayOf(0.18f, 0.50f, 0.82f)) {
                    canvas.drawRect(w * px - 8f, h * 0.32f, w * px + 8f, h * 0.68f, p)
                }
                // Platform deck + yellow safety line
                p.color = 0xFFCBD5E1.toInt(); canvas.drawRect(0f, h * 0.66f, w, h, p)
                p.color = 0xFFFACC15.toInt(); canvas.drawRect(0f, h * 0.68f, w, h * 0.70f, p)
                // Red-green train carriage
                p.color = 0xFF15803D.toInt(); canvas.drawRect(w * 0.10f, h * 0.44f, w * 0.90f, h * 0.62f, p)
                p.color = 0xFFDC2626.toInt(); canvas.drawRect(w * 0.10f, h * 0.52f, w * 0.90f, h * 0.56f, p)
            }
            WorldSceneId.METRO_STATION -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A8A.toInt(), 0xFF38BDF8.toInt()))
                p.color = 0xFFE2E8F0.toInt()
                canvas.drawRoundRect(RectF(w * 0.04f, h * 0.24f, w * 0.96f, h * 0.42f), 26f, 26f, p)
                p.color = 0xFF16A34A.toInt(); canvas.drawRect(w * 0.08f, h * 0.38f, w * 0.92f, h * 0.41f, p)
                p.color = 0xFFCBD5E1.toInt(); canvas.drawRect(0f, h * 0.66f, w, h, p)
                p.color = 0xFFF8FAFC.toInt(); canvas.drawRoundRect(RectF(w * 0.14f, h * 0.46f, w * 0.86f, h * 0.62f), 16f, 16f, p)
                p.color = 0xFFDC2626.toInt(); canvas.drawRect(w * 0.14f, h * 0.56f, w * 0.86f, h * 0.59f, p)
            }
            WorldSceneId.LAUNCH_TERMINAL -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0369A1.toInt(), 0xFF7DD3FC.toInt(), 0xFFFEF3C7.toInt()))
                p.color = 0xFF0C4A6E.toInt(); canvas.drawRect(0f, h * 0.56f, w, h, p)
                // Pontoon gangway terminal shed
                p.color = 0xFF0284C7.toInt(); canvas.drawRect(0f, h * 0.34f, w, h * 0.42f, p)
                p.color = 0xFFDC2626.toInt(); canvas.drawRect(w * 0.22f, h * 0.46f, w * 0.78f, h * 0.68f, p)
                p.color = 0xFFF8FAFC.toInt(); canvas.drawRect(w * 0.26f, h * 0.38f, w * 0.74f, h * 0.58f, p)
                ScenePrimitives.waterRipples(canvas, w, h * 0.70f, h * 0.94f, 0x88BAE6FD.toInt(), 0f, 10)
            }
            WorldSceneId.FERRY_BOAT_GHAT -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFFDE68A.toInt()))
                p.color = 0xFF0284C7.toInt(); canvas.drawRect(0f, h * 0.46f, w, h, p)
                p.color = 0xFF78350F.toInt()
                canvas.drawRect(0f, h * 0.62f, w * 0.34f, h * 0.70f, p)
                ScenePrimitives.sailBoat(canvas, w * 0.52f, h * 0.62f, min(w, h) / 480f, 0xFFEA580C.toInt())
                ScenePrimitives.sailBoat(canvas, w * 0.78f, h * 0.54f, min(w, h) / 680f, 0xFFFFFFFF.toInt())
            }
            WorldSceneId.SEAPORT_CONTAINERS -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFE2E8F0.toInt()))
                // Gantry cranes
                s.color = 0xFFDC2626.toInt(); s.strokeWidth = 7f
                for (cx in floatArrayOf(0.24f, 0.54f, 0.80f)) {
                    canvas.drawLine(w * cx, h * 0.64f, w * cx, h * 0.20f, s)
                    canvas.drawLine(w * cx - 44f, h * 0.22f, w * cx + 44f, h * 0.22f, s)
                }
                // Stacked containers
                val colors = intArrayOf(0xFFDC2626.toInt(), 0xFF2563EB.toInt(), 0xFF16A34A.toInt(), 0xFFF59E0B.toInt())
                for (i in 0..7) {
                    p.color = colors[i % colors.size]
                    canvas.drawRect(w * (0.04f + i * 0.12f), h * 0.64f, w * (0.15f + i * 0.12f), h * 0.74f, p)
                    p.color = colors[(i + 1) % colors.size]
                    canvas.drawRect(w * (0.04f + i * 0.12f), h * 0.54f, w * (0.15f + i * 0.12f), h * 0.64f, p)
                }
                p.color = 0xFF0369A1.toInt(); canvas.drawRect(0f, h * 0.74f, w, h, p)
            }
            WorldSceneId.INTERNATIONAL_AIRPORT -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF38BDF8.toInt(), 0xFFE0F2FE.toInt()))
                ScenePrimitives.clouds(canvas, w, h, count = 4)
                // Air Traffic Control Tower
                p.color = 0xFFE2E8F0.toInt()
                canvas.drawRect(w * 0.74f, h * 0.26f, w * 0.80f, h * 0.64f, p)
                canvas.drawRect(w * 0.69f, h * 0.20f, w * 0.85f, h * 0.28f, p)
                // Airplane silhouette taking off
                p.color = 0xFFFFFFFF.toInt()
                val plane = Path().apply {
                    moveTo(w * 0.20f, h * 0.34f); lineTo(w * 0.50f, h * 0.26f); lineTo(w * 0.52f, h * 0.30f); lineTo(w * 0.22f, h * 0.38f); close()
                }
                canvas.drawPath(plane, p)
                ScenePrimitives.perspectiveRoad(canvas, w, h, h * 0.62f, w * 0.08f, w * 0.52f, 0xFF1E293B.toInt(), 0xFFFFFFFF.toInt(), lanes = 1)
            }
            WorldSceneId.AIRPORT_LOUNGE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A8A.toInt(), 0xFF38BDF8.toInt()))
                p.color = 0xFF0284C7.toInt(); canvas.drawRect(w * 0.06f, h * 0.16f, w * 0.94f, h * 0.56f, p)
                s.color = 0xFF1E293B.toInt(); s.strokeWidth = 5f
                for (i in 1..4) canvas.drawLine(w * i / 5f, h * 0.16f, w * i / 5f, h * 0.56f, s)
                // Departure board + polished floor
                p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(RectF(w * 0.22f, h * 0.22f, w * 0.78f, h * 0.38f), 10f, 10f, p)
                p.color = 0xFFFACC15.toInt()
                canvas.drawRect(w * 0.26f, h * 0.26f, w * 0.70f, h * 0.28f, p)
                canvas.drawRect(w * 0.26f, h * 0.31f, w * 0.60f, h * 0.33f, p)
                p.color = 0xFFCBD5E1.toInt(); canvas.drawRect(0f, h * 0.56f, w, h, p)
            }
            else -> return false
        }
        return true
    }
}
