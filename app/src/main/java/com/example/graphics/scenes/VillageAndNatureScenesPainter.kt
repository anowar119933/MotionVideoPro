package com.example.graphics.scenes

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders 31 distinct scenic vector backdrops:
 * - Category 1: Village & Rural Landscapes (12 scenes)
 * - Category 5: Rivers, Sea, Haor & Waterbodies (12 scenes)
 * - Category 6: Mountains, Hills & Forests (7 scenes)
 */
internal object VillageAndNatureScenesPainter {

    fun draw(canvas: Canvas, w: Float, h: Float, id: WorldSceneId): Boolean {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val s = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        when (id) {
            // --- Category 1: Village & Rural ---
            WorldSceneId.MUDDY_VILLAGE_ROAD -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF38BDF8.toInt(), 0xFFBAE6FD.toInt(), 0xFFDCFCE7.toInt()))
                ScenePrimitives.sun(canvas, w * 0.80f, h * 0.16f, min(w, h) * 0.055f)
                ScenePrimitives.clouds(canvas, w, h)
                ScenePrimitives.hillRange(canvas, w, h, 0.56f, 0.06f, 0xFF15803D.toInt())
                p.color = 0xFF22C55E.toInt()
                canvas.drawRect(0f, h * 0.54f, w, h, p)
                ScenePrimitives.perspectiveRoad(canvas, w, h, h * 0.54f, w * 0.03f, w * 0.34f, 0xFF92400E.toInt(), 0xFFD97706.toInt(), dashed = false, lanes = 0)
                ScenePrimitives.tinShedHouse(canvas, w * 0.18f, h * 0.58f, w * 0.18f, h * 0.09f)
                ScenePrimitives.tree(canvas, w * 0.84f, h * 0.62f, h * 0.22f)
                ScenePrimitives.palmTree(canvas, w * 0.10f, h * 0.64f, h * 0.26f, 0.18f)
            }
            WorldSceneId.BAMBOO_BRIDGE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFF7DD3FC.toInt(), 0xFFE0F2FE.toInt()))
                ScenePrimitives.clouds(canvas, w, h)
                ScenePrimitives.hillRange(canvas, w, h, 0.50f, 0.07f, 0xFF166534.toInt(), 1.2f)
                // River beneath bridge
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0x00000000, 0xFF0284C7.toInt(), 0xFF0369A1.toInt()))
                p.color = 0xFF0284C7.toInt()
                canvas.drawRect(0f, h * 0.52f, w, h, p)
                ScenePrimitives.waterRipples(canvas, w, h * 0.56f, h * 0.92f, 0x88BAE6FD.toInt(), 0f, 12)
                // Mud banks
                p.color = 0xFF15803D.toInt()
                canvas.drawOval(RectF(-w * 0.18f, h * 0.55f, w * 0.28f, h * 0.90f), p)
                canvas.drawOval(RectF(w * 0.72f, h * 0.55f, w * 1.18f, h * 0.90f), p)
                // Bamboo bridge arch + X stilts
                s.color = 0xFFA16207.toInt(); s.strokeWidth = 9f
                val deck = Path().apply {
                    moveTo(w * 0.08f, h * 0.62f)
                    quadTo(w * 0.50f, h * 0.51f, w * 0.92f, h * 0.62f)
                }
                canvas.drawPath(deck, s)
                s.strokeWidth = 5f
                val rail = Path().apply {
                    moveTo(w * 0.08f, h * 0.54f)
                    quadTo(w * 0.50f, h * 0.43f, w * 0.92f, h * 0.54f)
                }
                canvas.drawPath(rail, s)
                for (i in 1..6) {
                    val px = w * (0.14f + i * 0.11f)
                    canvas.drawLine(px - 10f, h * 0.80f, px + 10f, h * 0.52f, s)
                    canvas.drawLine(px + 10f, h * 0.80f, px - 10f, h * 0.52f, s)
                }
                ScenePrimitives.tree(canvas, w * 0.14f, h * 0.56f, h * 0.18f)
                ScenePrimitives.palmTree(canvas, w * 0.88f, h * 0.56f, h * 0.22f, -0.18f)
            }
            WorldSceneId.TIN_SHED_HOUSE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFFEF9C3.toInt()))
                ScenePrimitives.sun(canvas, w * 0.78f, h * 0.20f, min(w, h) * 0.06f)
                ScenePrimitives.clouds(canvas, w, h)
                ScenePrimitives.hillRange(canvas, w, h, 0.54f, 0.05f, 0xFF166534.toInt(), 0.7f)
                p.color = 0xFF16A34A.toInt(); canvas.drawRect(0f, h * 0.54f, w, h, p)
                p.color = 0xFFB45309.toInt(); canvas.drawOval(RectF(w * 0.12f, h * 0.66f, w * 0.88f, h * 0.96f), p)
                ScenePrimitives.tinShedHouse(canvas, w * 0.48f, h * 0.71f, w * 0.36f, h * 0.16f, 0xFFFDE68A.toInt(), 0xFF475569.toInt())
                ScenePrimitives.tinShedHouse(canvas, w * 0.80f, h * 0.65f, w * 0.22f, h * 0.11f, 0xFFE2E8F0.toInt(), 0xFF334155.toInt())
                ScenePrimitives.palmTree(canvas, w * 0.14f, h * 0.68f, h * 0.28f, 0.16f)
                ScenePrimitives.tree(canvas, w * 0.25f, h * 0.64f, h * 0.18f)
            }
            WorldSceneId.COURTYARD_GRANARY -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFFEF08A.toInt()))
                ScenePrimitives.sun(canvas, w * 0.20f, h * 0.18f, min(w, h) * 0.055f)
                p.color = 0xFF15803D.toInt(); canvas.drawRect(0f, h * 0.52f, w, h, p)
                p.color = 0xFFD97706.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
                ScenePrimitives.tinShedHouse(canvas, w * 0.30f, h * 0.69f, w * 0.30f, h * 0.14f, 0xFFFEF3C7.toInt(), 0xFF78350F.toInt())
                // Traditional bamboo granary (ধানের গোলা)
                val gx = w * 0.72f; val gy = h * 0.71f; val gw = w * 0.16f; val gh = h * 0.15f
                p.color = 0xFFD6B47C.toInt()
                canvas.drawRect(gx - gw * 0.5f, gy - gh, gx + gw * 0.5f, gy, p)
                p.color = 0xFF78350F.toInt()
                val cone = Path().apply {
                    moveTo(gx - gw * 0.68f, gy - gh + 4f)
                    lineTo(gx, gy - gh * 1.55f)
                    lineTo(gx + gw * 0.68f, gy - gh + 4f)
                    close()
                }
                canvas.drawPath(cone, p)
                // Haystacks & drying rice
                p.color = 0xFFFACC15.toInt()
                canvas.drawOval(RectF(w * 0.22f, h * 0.76f, w * 0.64f, h * 0.88f), p)
                ScenePrimitives.tree(canvas, w * 0.88f, h * 0.64f, h * 0.22f)
            }
            WorldSceneId.BANYAN_TEA_STALL -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF38BDF8.toInt(), 0xFFFDE68A.toInt(), 0xFFFDBA74.toInt()))
                ScenePrimitives.sun(canvas, w * 0.84f, h * 0.24f, min(w, h) * 0.06f)
                p.color = 0xFF166534.toInt(); canvas.drawRect(0f, h * 0.58f, w, h, p)
                p.color = 0xFF78350F.toInt(); canvas.drawRect(0f, h * 0.74f, w, h, p)
                // Huge Banyan Tree (বটগাছ)
                p.color = 0xFF451A03.toInt()
                canvas.drawRect(w * 0.22f, h * 0.34f, w * 0.34f, h * 0.76f, p)
                s.color = 0xFF5C4033.toInt(); s.strokeWidth = 4f
                for (i in 0..4) {
                    val rx = w * (0.10f + i * 0.08f)
                    canvas.drawLine(rx, h * 0.38f, rx, h * 0.74f, s)
                }
                p.color = 0xFF14532D.toInt()
                canvas.drawCircle(w * 0.28f, h * 0.30f, min(w, h) * 0.20f, p)
                canvas.drawCircle(w * 0.14f, h * 0.36f, min(w, h) * 0.14f, p)
                canvas.drawCircle(w * 0.44f, h * 0.36f, min(w, h) * 0.14f, p)
                // Village Tea Stall (টং দোকান)
                p.color = 0xFF92400E.toInt()
                canvas.drawRect(w * 0.56f, h * 0.54f, w * 0.88f, h * 0.76f, p)
                ScenePrimitives.awningStripes(canvas, w * 0.53f, h * 0.50f, w * 0.91f, h * 0.56f, 0xFFDC2626.toInt(), 0xFFFEF3C7.toInt(), 8)
                p.color = 0xFFFDE047.toInt()
                canvas.drawRect(w * 0.62f, h * 0.59f, w * 0.82f, h * 0.68f, p)
                // Wooden bench
                p.color = 0xFF5C4033.toInt()
                canvas.drawRect(w * 0.44f, h * 0.72f, w * 0.58f, h * 0.76f, p)
            }
            WorldSceneId.LUSH_PADDY_FIELD -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFF7DD3FC.toInt(), 0xFFECFCCB.toInt()))
                ScenePrimitives.sun(canvas, w * 0.76f, h * 0.18f, min(w, h) * 0.06f)
                ScenePrimitives.clouds(canvas, w, h)
                ScenePrimitives.hillRange(canvas, w, h, 0.46f, 0.05f, 0xFF15803D.toInt())
                p.shader = LinearGradient(0f, h * 0.46f, 0f, h, intArrayOf(0xFF84CC16.toInt(), 0xFF4D7C0F.toInt(), 0xFFFACC15.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.46f, w, h, p); p.shader = null
                // Diagonal crop plot ridges
                s.color = 0x6614532D; s.strokeWidth = 3f
                for (i in 0..8) {
                    canvas.drawLine(w * 0.5f, h * 0.46f, w * (i / 4f - 0.5f), h, s)
                }
                ScenePrimitives.palmTree(canvas, w * 0.12f, h * 0.52f, h * 0.24f, 0.14f)
                ScenePrimitives.palmTree(canvas, w * 0.88f, h * 0.50f, h * 0.22f, -0.14f)
                ScenePrimitives.birds(canvas, w, h, 4)
            }
            WorldSceneId.MUSTARD_FIELD -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFFBAE6FD.toInt(), 0xFFFEF9C3.toInt()))
                ScenePrimitives.sun(canvas, w * 0.22f, h * 0.18f, min(w, h) * 0.055f)
                ScenePrimitives.clouds(canvas, w, h)
                ScenePrimitives.hillRange(canvas, w, h, 0.48f, 0.04f, 0xFF166534.toInt(), 0.5f)
                p.shader = LinearGradient(0f, h * 0.48f, 0f, h, intArrayOf(0xFFFDE047.toInt(), 0xFFEAB308.toInt(), 0xFF65A30D.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.48f, w, h, p); p.shader = null
                // Mustard blossoms dots
                for (i in 0..60) {
                    val fx = ((i * 91.3f) % 100f) / 100f * w
                    val fy = h * (0.50f + ((i * 47.7f) % 48f) / 100f)
                    p.color = if (i % 3 == 0) 0xFFFEF08A.toInt() else 0xFFFACC15.toInt()
                    canvas.drawCircle(fx, fy, 4f + (i % 4) * 1.5f, p)
                }
                ScenePrimitives.tinShedHouse(canvas, w * 0.78f, h * 0.52f, w * 0.16f, h * 0.08f)
                ScenePrimitives.palmTree(canvas, w * 0.15f, h * 0.53f, h * 0.24f, 0.18f)
            }
            WorldSceneId.VEGETABLE_FARM -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFDCFCE7.toInt()))
                ScenePrimitives.sun(canvas, w * 0.80f, h * 0.17f, min(w, h) * 0.055f)
                ScenePrimitives.hillRange(canvas, w, h, 0.46f, 0.05f, 0xFF15803D.toInt())
                p.color = 0xFF713F12.toInt(); canvas.drawRect(0f, h * 0.46f, w, h, p)
                // Furrowed green vegetable beds
                for (i in 0..6) {
                    val bx = w * 0.5f + (i - 3) * w * 0.10f
                    val botX = w * 0.5f + (i - 3) * w * 0.30f
                    val row = Path().apply {
                        moveTo(bx - 10f, h * 0.48f)
                        lineTo(bx + 10f, h * 0.48f)
                        lineTo(botX + 34f, h)
                        lineTo(botX - 34f, h)
                        close()
                    }
                    p.color = if (i % 2 == 0) 0xFF16A34A.toInt() else 0xFF22C55E.toInt()
                    canvas.drawPath(row, p)
                }
                ScenePrimitives.tinShedHouse(canvas, w * 0.16f, h * 0.48f, w * 0.14f, h * 0.07f)
            }
            WorldSceneId.WINDING_VILLAGE_PATH -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF38BDF8.toInt(), 0xFFBAE6FD.toInt(), 0xFFFEF3C7.toInt()))
                ScenePrimitives.sun(canvas, w * 0.72f, h * 0.16f, min(w, h) * 0.055f)
                ScenePrimitives.clouds(canvas, w, h)
                p.color = 0xFF22C55E.toInt(); canvas.drawRect(0f, h * 0.48f, w, h, p)
                // S-curved winding dirt path
                s.color = 0xFFD97706.toInt(); s.strokeWidth = w * 0.11f; s.strokeCap = Paint.Cap.ROUND
                val wp = Path().apply {
                    moveTo(w * 0.45f, h * 0.48f)
                    cubicTo(w * 0.20f, h * 0.62f, w * 0.78f, h * 0.76f, w * 0.44f, h)
                }
                canvas.drawPath(wp, s)
                ScenePrimitives.tree(canvas, w * 0.14f, h * 0.56f, h * 0.22f)
                ScenePrimitives.tree(canvas, w * 0.84f, h * 0.58f, h * 0.20f)
                ScenePrimitives.palmTree(canvas, w * 0.62f, h * 0.52f, h * 0.22f, 0.15f)
            }
            WorldSceneId.PALM_DATE_TREES -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFFEA580C.toInt(), 0xFFFB923C.toInt(), 0xFFFDE68A.toInt()))
                ScenePrimitives.sun(canvas, w * 0.50f, h * 0.46f, min(w, h) * 0.09f)
                p.color = 0xFF14532D.toInt(); canvas.drawRect(0f, h * 0.56f, w, h, p)
                for (i in 0..5) {
                    val tx = w * (0.10f + i * 0.16f)
                    val lean = if (i % 2 == 0) 0.18f else -0.16f
                    ScenePrimitives.palmTree(canvas, tx, h * (0.64f + (i % 2) * 0.05f), h * (0.30f + (i % 3) * 0.04f), lean, 0xFF0F2918.toInt())
                }
            }
            WorldSceneId.MISTY_VILLAGE_MORNING -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF64748B.toInt(), 0xFFCBD5E1.toInt(), 0xFFF1F5F9.toInt()))
                ScenePrimitives.sun(canvas, w * 0.50f, h * 0.34f, min(w, h) * 0.07f, 0xFFFFFFFF.toInt(), 0x55E2E8F0)
                ScenePrimitives.hillRange(canvas, w, h, 0.52f, 0.06f, 0xFF475569.toInt())
                p.color = 0x88F1F5F9.toInt()
                canvas.drawRect(0f, h * 0.44f, w, h * 0.62f, p)
                ScenePrimitives.tinShedHouse(canvas, w * 0.32f, h * 0.64f, w * 0.22f, h * 0.10f, 0xFF94A3B8.toInt(), 0xFF334155.toInt())
                ScenePrimitives.palmTree(canvas, w * 0.72f, h * 0.64f, h * 0.28f, -0.14f, 0xFF334155.toInt())
                p.shader = LinearGradient(0f, h * 0.56f, 0f, h, intArrayOf(0x00FFFFFF, 0xBBF8FAFC.toInt(), 0x66CBD5E1), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.56f, w, h, p); p.shader = null
            }
            WorldSceneId.MOONLIT_VILLAGE_NIGHT -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF020617.toInt(), 0xFF0F172A.toInt(), 0xFF1E3A8A.toInt()))
                ScenePrimitives.stars(canvas, w, h, 46, 3)
                ScenePrimitives.moon(canvas, w * 0.78f, h * 0.17f, min(w, h) * 0.065f, 0xFF0F172A.toInt())
                ScenePrimitives.hillRange(canvas, w, h, 0.58f, 0.06f, 0xFF0B1F16.toInt())
                p.color = 0xFF071A12.toInt(); canvas.drawRect(0f, h * 0.58f, w, h, p)
                ScenePrimitives.tinShedHouse(canvas, w * 0.38f, h * 0.68f, w * 0.24f, h * 0.11f, 0xFF1E293B.toInt(), 0xFF0F172A.toInt())
                ScenePrimitives.palmTree(canvas, w * 0.16f, h * 0.68f, h * 0.26f, 0.14f, 0xFF052E16.toInt())
                // Soft fireflies
                for (i in 0..14) {
                    val fx = ((i * 79.3f) % 100f) / 100f * w
                    val fy = h * (0.56f + ((i * 31.7f) % 38f) / 100f)
                    p.color = 0xCCFDE047.toInt()
                    canvas.drawCircle(fx, fy, 3.5f, p)
                }
            }

            // --- Category 5: Rivers, Sea, Haor & Waterbodies ---
            WorldSceneId.WIDE_FLOWING_RIVER -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFE0F2FE.toInt()))
                ScenePrimitives.clouds(canvas, w, h, count = 5)
                ScenePrimitives.hillRange(canvas, w, h, 0.44f, 0.025f, 0xFF16A34A.toInt())
                p.shader = LinearGradient(0f, h * 0.44f, 0f, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFF0369A1.toInt(), 0xFF0C4A6E.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.44f, w, h, p); p.shader = null
                ScenePrimitives.waterRipples(canvas, w, h * 0.48f, h * 0.94f, 0x88E0F2FE.toInt(), 0f, 18)
                ScenePrimitives.birds(canvas, w, h, 5)
            }
            WorldSceneId.SAILBOAT_TRAWLER_RIVER -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFFEF3C7.toInt()))
                ScenePrimitives.sun(canvas, w * 0.80f, h * 0.22f, min(w, h) * 0.06f)
                p.shader = LinearGradient(0f, h * 0.48f, 0f, h, intArrayOf(0xFF0284C7.toInt(), 0xFF075985.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.48f, w, h, p); p.shader = null
                ScenePrimitives.waterRipples(canvas, w, h * 0.52f, h * 0.95f, 0x88FFFFFF.toInt(), 0f, 14)
                ScenePrimitives.sailBoat(canvas, w * 0.34f, h * 0.64f, min(w, h) / 480f, 0xFFDC2626.toInt())
                ScenePrimitives.sailBoat(canvas, w * 0.72f, h * 0.56f, min(w, h) / 680f, 0xFFF59E0B.toInt())
            }
            WorldSceneId.PASSENGER_LAUNCH_FERRY -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF1D4ED8.toInt(), 0xFF60A5FA.toInt(), 0xFFDBEAFE.toInt()))
                p.shader = LinearGradient(0f, h * 0.52f, 0f, h, intArrayOf(0xFF0369A1.toInt(), 0xFF082F49.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.52f, w, h, p); p.shader = null
                // Multi-deck Bangladeshi Passenger Launch
                val lx = w * 0.22f; val ly = h * 0.60f; val lw = w * 0.56f; val lh = h * 0.16f
                p.color = 0xFFDC2626.toInt()
                canvas.drawRect(lx, ly - lh * 0.28f, lx + lw, ly, p)
                p.color = 0xFFF8FAFC.toInt()
                canvas.drawRect(lx + lw * 0.06f, ly - lh * 0.68f, lx + lw * 0.94f, ly - lh * 0.28f, p)
                canvas.drawRect(lx + lw * 0.16f, ly - lh * 1.05f, lx + lw * 0.84f, ly - lh * 0.68f, p)
                p.color = 0xFF0284C7.toInt()
                for (i in 0..8) {
                    canvas.drawRect(lx + lw * (0.10f + i * 0.09f), ly - lh * 0.56f, lx + lw * (0.16f + i * 0.09f), ly - lh * 0.36f, p)
                }
                ScenePrimitives.waterRipples(canvas, w, h * 0.62f, h * 0.94f, 0x77FFFFFF, 0f, 12)
            }
            WorldSceneId.RIVER_EROSION_CHAR -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF475569.toInt(), 0xFF94A3B8.toInt(), 0xFFE2E8F0.toInt()))
                p.color = 0xFF0369A1.toInt(); canvas.drawRect(0f, h * 0.50f, w, h, p)
                // Crumbling earthen bank / sandy char
                p.color = 0xFFB45309.toInt()
                val bank = Path().apply {
                    moveTo(0f, h * 0.44f); lineTo(w * 0.46f, h * 0.48f); lineTo(w * 0.38f, h * 0.66f)
                    lineTo(w * 0.44f, h * 0.82f); lineTo(0f, h * 0.86f); close()
                }
                canvas.drawPath(bank, p)
                ScenePrimitives.tinShedHouse(canvas, w * 0.20f, h * 0.47f, w * 0.16f, h * 0.08f, 0xFFD6B47C.toInt(), 0xFF475569.toInt())
                ScenePrimitives.waterRipples(canvas, w, h * 0.54f, h * 0.95f, 0x99BAE6FD.toInt(), 0f, 14)
            }
            WorldSceneId.SEA_BEACH_WAVES -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF38BDF8.toInt(), 0xFFBAE6FD.toInt()))
                ScenePrimitives.sun(canvas, w * 0.78f, h * 0.18f, min(w, h) * 0.06f)
                ScenePrimitives.clouds(canvas, w, h, count = 4)
                p.color = 0xFF0369A1.toInt(); canvas.drawRect(0f, h * 0.48f, w, h * 0.70f, p)
                p.color = 0xFFE0F2FE.toInt(); canvas.drawRect(0f, h * 0.68f, w, h * 0.715f, p)
                p.shader = LinearGradient(0f, h * 0.70f, 0f, h, intArrayOf(0xFFFDE68A.toInt(), 0xFFD97706.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.70f, w, h, p); p.shader = null
                ScenePrimitives.palmTree(canvas, w * 0.12f, h * 0.82f, h * 0.30f, 0.24f)
                ScenePrimitives.waterRipples(canvas, w, h * 0.52f, h * 0.67f, 0xAAFFFFFF.toInt(), 0f, 8)
            }
            WorldSceneId.DEEP_OCEAN_CARGO_SHIP -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0C4A6E.toInt(), 0xFF0284C7.toInt(), 0xFF7DD3FC.toInt()))
                p.shader = LinearGradient(0f, h * 0.46f, 0f, h, intArrayOf(0xFF075985.toInt(), 0xFF082F49.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.46f, w, h, p); p.shader = null
                // Cargo Ship with colorful containers
                val sx = w * 0.18f; val sy = h * 0.56f; val sw = w * 0.64f
                p.color = 0xFF1E293B.toInt()
                val hull = Path().apply {
                    moveTo(sx, sy); lineTo(sx + sw, sy); lineTo(sx + sw * 0.90f, sy + 36f); lineTo(sx + sw * 0.06f, sy + 36f); close()
                }
                canvas.drawPath(hull, p)
                val colors = intArrayOf(0xFFDC2626.toInt(), 0xFF2563EB.toInt(), 0xFFF59E0B.toInt(), 0xFF16A34A.toInt())
                for (i in 0..5) {
                    p.color = colors[i % colors.size]
                    canvas.drawRect(sx + sw * (0.08f + i * 0.11f), sy - 38f, sx + sw * (0.18f + i * 0.11f), sy, p)
                    p.color = colors[(i + 2) % colors.size]
                    canvas.drawRect(sx + sw * (0.08f + i * 0.11f), sy - 72f, sx + sw * (0.18f + i * 0.11f), sy - 38f, p)
                }
                p.color = 0xFFF8FAFC.toInt()
                canvas.drawRect(sx + sw * 0.76f, sy - 96f, sx + sw * 0.92f, sy, p)
                ScenePrimitives.waterRipples(canvas, w, h * 0.64f, h * 0.94f, 0x77BAE6FD.toInt(), 0f, 14)
            }
            WorldSceneId.CORAL_ISLAND -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF06B6D4.toInt(), 0xFF67E8F9.toInt(), 0xFFECFEFF.toInt()))
                ScenePrimitives.sun(canvas, w * 0.76f, h * 0.18f, min(w, h) * 0.06f)
                p.color = 0xFF0891B2.toInt(); canvas.drawRect(0f, h * 0.46f, w, h, p)
                p.color = 0xFF22D3EE.toInt(); canvas.drawOval(RectF(w * 0.10f, h * 0.56f, w * 0.90f, h * 0.88f), p)
                p.color = 0xFFFEF08A.toInt(); canvas.drawOval(RectF(w * 0.18f, h * 0.60f, w * 0.82f, h * 0.82f), p)
                ScenePrimitives.palmTree(canvas, w * 0.34f, h * 0.68f, h * 0.24f, -0.20f)
                ScenePrimitives.palmTree(canvas, w * 0.58f, h * 0.66f, h * 0.28f, 0.22f)
                ScenePrimitives.palmTree(canvas, w * 0.46f, h * 0.70f, h * 0.20f, 0.05f)
            }
            WorldSceneId.SUNSET_BEACH -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF7C2D12.toInt(), 0xFFEA580C.toInt(), 0xFFFACC15.toInt()))
                ScenePrimitives.sun(canvas, w * 0.50f, h * 0.48f, min(w, h) * 0.09f, 0xFFFFFBEB.toInt(), 0x99F97316.toInt())
                p.shader = LinearGradient(0f, h * 0.50f, 0f, h, intArrayOf(0xFF9A3412.toInt(), 0xFF431407.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.50f, w, h, p); p.shader = null
                p.color = 0x99FDE047.toInt()
                for (i in 0..8) {
                    val rw = w * (0.20f - i * 0.015f)
                    canvas.drawRect(w * 0.5f - rw * 0.5f, h * (0.52f + i * 0.04f), w * 0.5f + rw * 0.5f, h * (0.535f + i * 0.04f), p)
                }
                ScenePrimitives.palmTree(canvas, w * 0.14f, h * 0.78f, h * 0.34f, 0.24f, 0xFF1C1917.toInt())
                ScenePrimitives.birds(canvas, w, h, 5, 0f, 0xCC1C1917.toInt())
            }
            WorldSceneId.HAOR_SWAMP_FOREST -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFDCFCE7.toInt()))
                ScenePrimitives.hillRange(canvas, w, h, 0.42f, 0.09f, 0xFF334155.toInt())
                p.shader = LinearGradient(0f, h * 0.46f, 0f, h, intArrayOf(0xFF0E7490.toInt(), 0xFF115E59.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.46f, w, h, p); p.shader = null
                // Partially submerged Hijol/Koroch trees
                for (i in 0..6) {
                    ScenePrimitives.tree(canvas, w * (0.08f + i * 0.14f), h * 0.60f, h * (0.14f + (i % 2) * 0.04f), 0xFF14532D.toInt(), 0xFF15803D.toInt())
                }
                ScenePrimitives.waterRipples(canvas, w, h * 0.62f, h * 0.94f, 0x66CCFBF1, 0f, 12)
            }
            WorldSceneId.WATER_LILY_BEEL -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFFCE7F3.toInt()))
                p.shader = LinearGradient(0f, h * 0.44f, 0f, h, intArrayOf(0xFF0369A1.toInt(), 0xFF065F46.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.44f, w, h, p); p.shader = null
                for (i in 0..16) {
                    val lx = ((i * 83.7f) % 92f + 4f) / 100f * w
                    val ly = h * (0.50f + ((i * 39.3f) % 42f) / 100f)
                    p.color = 0xFF15803D.toInt()
                    canvas.drawOval(RectF(lx - 24f, ly - 9f, lx + 24f, ly + 9f), p)
                    p.color = if (i % 2 == 0) 0xFFF472B6.toInt() else 0xFFFFFFFF.toInt()
                    canvas.drawCircle(lx, ly - 4f, 8f, p)
                    p.color = 0xFFFACC15.toInt()
                    canvas.drawCircle(lx, ly - 4f, 3f, p)
                }
            }
            WorldSceneId.CALM_LAKE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF38BDF8.toInt(), 0xFFBAE6FD.toInt(), 0xFFF0FDF4.toInt()))
                ScenePrimitives.hillRange(canvas, w, h, 0.48f, 0.08f, 0xFF065F46.toInt())
                p.shader = LinearGradient(0f, h * 0.48f, 0f, h, intArrayOf(0xFF38BDF8.toInt(), 0xFF0369A1.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, h * 0.48f, w, h, p); p.shader = null
                ScenePrimitives.waterRipples(canvas, w, h * 0.54f, h * 0.90f, 0x66FFFFFF, 0f, 10)
            }
            WorldSceneId.MOUNTAIN_WATERFALL -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFE0F2FE.toInt()))
                ScenePrimitives.rockyMountains(canvas, w, h, 0.62f, 0xFF334155.toInt(), 0xFF1E293B.toInt())
                p.color = 0xFF0E7490.toInt(); canvas.drawRect(0f, h * 0.62f, w, h, p)
                // Cascading white waterfall ribbons
                p.shader = LinearGradient(w * 0.42f, h * 0.24f, w * 0.58f, h * 0.72f, intArrayOf(0xFFE0F2FE.toInt(), 0xFFFFFFFF.toInt(), 0xAA38BDF8.toInt()), null, Shader.TileMode.CLAMP)
                canvas.drawRect(w * 0.43f, h * 0.25f, w * 0.57f, h * 0.74f, p); p.shader = null
                p.color = 0xBBFFFFFF.toInt()
                canvas.drawOval(RectF(w * 0.34f, h * 0.68f, w * 0.66f, h * 0.79f), p)
            }

            // --- Category 6: Mountains, Hills & Forests ---
            WorldSceneId.CLOUD_VALLEY_SAJEK -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF38BDF8.toInt(), 0xFFFDE68A.toInt()))
                ScenePrimitives.sun(canvas, w * 0.78f, h * 0.18f, min(w, h) * 0.06f)
                ScenePrimitives.hillRange(canvas, w, h, 0.54f, 0.14f, 0xFF1E3A8A.toInt())
                ScenePrimitives.clouds(canvas, w, h, 0xDDF8FAFC.toInt(), 6, 0.42f)
                ScenePrimitives.hillRange(canvas, w, h, 0.68f, 0.10f, 0xFF14532D.toInt(), 1.6f)
                ScenePrimitives.clouds(canvas, w, h, 0xCCF1F5F9.toInt(), 5, 0.62f)
            }
            WorldSceneId.GREEN_TEA_GARDEN -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFECFCCB.toInt()))
                ScenePrimitives.clouds(canvas, w, h)
                ScenePrimitives.hillRange(canvas, w, h, 0.44f, 0.09f, 0xFF166534.toInt(), 0.3f)
                ScenePrimitives.hillRange(canvas, w, h, 0.56f, 0.08f, 0xFF15803D.toInt(), 1.1f)
                ScenePrimitives.hillRange(canvas, w, h, 0.68f, 0.06f, 0xFF22C55E.toInt(), 2.1f)
                ScenePrimitives.hillRange(canvas, w, h, 0.80f, 0.05f, 0xFF16A34A.toInt(), 0.8f)
            }
            WorldSceneId.ROCKY_MOUNTAIN_PEAK -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF1E3A8A.toInt(), 0xFF3B82F6.toInt(), 0xFFDBEAFE.toInt()))
                ScenePrimitives.rockyMountains(canvas, w, h, 0.72f, 0xFF475569.toInt(), 0xFF1E293B.toInt(), snowCap = false)
                p.color = 0xFF334155.toInt(); canvas.drawRect(0f, h * 0.72f, w, h, p)
            }
            WorldSceneId.SNOW_CAPPED_MOUNTAINS -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF1D4ED8.toInt(), 0xFFBAE6FD.toInt()))
                ScenePrimitives.rockyMountains(canvas, w, h, 0.70f, 0xFF334155.toInt(), 0xFF0F172A.toInt(), snowCap = true)
                p.color = 0xFFE2E8F0.toInt(); canvas.drawRect(0f, h * 0.70f, w, h, p)
            }
            WorldSceneId.SUNDARBANS_MANGROVE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0E7490.toInt(), 0xFF67E8F9.toInt(), 0xFFD9F99D.toInt()))
                p.color = 0xFF14532D.toInt(); canvas.drawRect(0f, h * 0.34f, w, h * 0.62f, p)
                for (i in 0..7) {
                    ScenePrimitives.tree(canvas, w * (0.06f + i * 0.13f), h * 0.58f, h * 0.24f, 0xFF064E3B.toInt(), 0xFF047857.toInt())
                }
                p.color = 0xFF0F766E.toInt(); canvas.drawRect(0f, h * 0.58f, w, h, p)
                // Breathing mangrove roots
                s.color = 0xFF451A03.toInt(); s.strokeWidth = 4f
                for (i in 0..18) {
                    val rx = w * (0.04f + i * 0.052f)
                    canvas.drawLine(rx, h * 0.62f, rx + (i % 3 - 1) * 8f, h * 0.55f, s)
                }
                ScenePrimitives.waterRipples(canvas, w, h * 0.66f, h * 0.94f, 0x66CCFBF1, 0f, 10)
            }
            WorldSceneId.DEEP_RAINFOREST -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF052E16.toInt(), 0xFF14532D.toInt(), 0xFF166534.toInt()))
                // Sunbeams through canopy
                p.color = 0x22FEF08A
                val ray = Path().apply {
                    moveTo(w * 0.25f, 0f); lineTo(w * 0.42f, 0f); lineTo(w * 0.72f, h); lineTo(w * 0.38f, h); close()
                }
                canvas.drawPath(ray, p)
                for (i in 0..7) {
                    ScenePrimitives.tree(canvas, w * (0.05f + i * 0.14f), h * 0.88f, h * (0.34f + (i % 3) * 0.08f), 0xFF052E16.toInt(), 0xFF15803D.toInt())
                }
            }
            WorldSceneId.BAMBOO_SAL_FOREST -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF065F46.toInt(), 0xFF34D399.toInt(), 0xFFECFDF5.toInt()))
                // Tall bamboo stalks with horizontal nodes
                for (i in 0..14) {
                    val bx = w * (0.04f + i * 0.068f)
                    val bw = 8f + (i % 3) * 4f
                    p.color = if (i % 2 == 0) 0xFF16A34A.toInt() else 0xFF15803D.toInt()
                    canvas.drawRect(bx, 0f, bx + bw, h, p)
                    s.color = 0xFF052E16.toInt(); s.strokeWidth = 2.5f
                    var ny = h * 0.12f
                    while (ny < h) {
                        canvas.drawLine(bx - 1f, ny, bx + bw + 1f, ny, s)
                        ny += h * 0.11f
                    }
                }
            }
            else -> return false
        }
        return true
    }
}
