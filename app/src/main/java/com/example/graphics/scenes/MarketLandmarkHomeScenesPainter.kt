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
 * Renders 34 distinct vector backdrops:
 * - Category 7: Shops, Markets & Shopping Malls (12 scenes)
 * - Category 8: National & International Landmarks (12 scenes)
 * - Category 9: Homes, Institutions & Special Scenes (10 scenes)
 */
internal object MarketLandmarkHomeScenesPainter {

    fun draw(canvas: Canvas, w: Float, h: Float, id: WorldSceneId): Boolean {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val s = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        when (id) {
            // --- Category 7: Shops, Markets & Malls ---
            WorldSceneId.RURAL_HAAT_BAZAAR -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFFEF3C7.toInt()))
                p.color = 0xFFB45309.toInt(); canvas.drawRect(0f, h * 0.58f, w, h, p)
                val colors = intArrayOf(0xFFDC2626.toInt(), 0xFF2563EB.toInt(), 0xFF16A34A.toInt(), 0xFFF59E0B.toInt())
                for (i in 0..3) {
                    val x = w * (0.04f + i * 0.24f)
                    ScenePrimitives.awningStripes(canvas, x, h * 0.44f, x + w * 0.20f, h * 0.52f, colors[i], 0xFFFFFFFF.toInt(), 5)
                    p.color = 0xFF78350F.toInt(); canvas.drawRect(x + 8f, h * 0.52f, x + w * 0.20f - 8f, h * 0.72f, p)
                }
            }
            WorldSceneId.VEGETABLE_FISH_MARKET -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF065F46.toInt(), 0xFF10B981.toInt(), 0xFFECFDF5.toInt()))
                ScenePrimitives.awningStripes(canvas, 0f, h * 0.16f, w, h * 0.24f, 0xFF059669.toInt(), 0xFFFFFFFF.toInt(), 10)
                p.color = 0xFF334155.toInt(); canvas.drawRect(0f, h * 0.62f, w, h, p)
                val colors = intArrayOf(0xFF22C55E.toInt(), 0xFFEF4444.toInt(), 0xFFFACC15.toInt(), 0xFF38BDF8.toInt())
                for (i in 0..5) {
                    p.color = colors[i % colors.size]
                    canvas.drawOval(RectF(w * (0.06f + i * 0.15f), h * 0.56f, w * (0.20f + i * 0.15f), h * 0.68f), p)
                }
            }
            WorldSceneId.GROCERY_STORE -> drawStorefront(canvas, w, h, 0xFF16A34A.toInt(), 0xFFFEF08A.toInt(), 0xFF14532D.toInt())
            WorldSceneId.PHARMACY_STORE -> {
                drawStorefront(canvas, w, h, 0xFF0284C7.toInt(), 0xFFFFFFFF.toInt(), 0xFF065F46.toInt())
                p.color = 0xFFEF4444.toInt()
                canvas.drawRect(w * 0.47f, h * 0.24f, w * 0.53f, h * 0.36f, p)
                canvas.drawRect(w * 0.43f, h * 0.28f, w * 0.57f, h * 0.32f, p)
            }
            WorldSceneId.MOBILE_GADGET_STORE -> drawStorefront(canvas, w, h, 0xFF0EA5E9.toInt(), 0xFF38BDF8.toInt(), 0xFF0F172A.toInt())
            WorldSceneId.SALON_PARLOR -> drawStorefront(canvas, w, h, 0xFFEC4899.toInt(), 0xFFFCE7F3.toInt(), 0xFF831843.toInt())
            WorldSceneId.AUTO_REPAIR_GARAGE -> drawStorefront(canvas, w, h, 0xFFEF4444.toInt(), 0xFFFACC15.toInt(), 0xFF1E293B.toInt())
            WorldSceneId.MODERN_SHOPPING_MALL -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFF334155.toInt()))
                // Bright atrium skylight
                p.color = 0xFFBAE6FD.toInt()
                canvas.drawRect(w * 0.14f, h * 0.08f, w * 0.86f, h * 0.26f, p)
                // Multi-level mall balconies
                for (floor in 0..2) {
                    val fy = h * (0.36f + floor * 0.16f)
                    p.color = 0xFFF8FAFC.toInt(); canvas.drawRect(0f, fy, w, fy + 16f, p)
                    p.color = 0xFF22D3EE.toInt(); canvas.drawRect(0f, fy - 4f, w, fy, p)
                }
                // Diagonal escalator
                s.color = 0xFF94A3B8.toInt(); s.strokeWidth = 14f
                canvas.drawLine(w * 0.20f, h * 0.82f, w * 0.62f, h * 0.44f, s)
            }
            WorldSceneId.SUPERMARKET_AISLES -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFFF1F5F9.toInt(), 0xFFCBD5E1.toInt(), 0xFF94A3B8.toInt()))
                val shelfColors = intArrayOf(0xFF2563EB.toInt(), 0xFFDC2626.toInt(), 0xFF16A34A.toInt(), 0xFFF59E0B.toInt())
                for (side in 0..1) {
                    val sx = if (side == 0) w * 0.04f else w * 0.68f
                    p.color = 0xFF334155.toInt(); canvas.drawRect(sx, h * 0.20f, sx + w * 0.28f, h * 0.78f, p)
                    for (r in 0..3) {
                        p.color = shelfColors[(r + side) % shelfColors.size]
                        canvas.drawRect(sx + 10f, h * (0.24f + r * 0.13f), sx + w * 0.28f - 10f, h * (0.32f + r * 0.13f), p)
                    }
                }
            }
            WorldSceneId.CLOTHING_FASHION_STORE -> drawStorefront(canvas, w, h, 0xFFE11D48.toInt(), 0xFFFDE047.toInt(), 0xFF881337.toInt())
            WorldSceneId.RESTAURANT_CAFE -> drawStorefront(canvas, w, h, 0xFFD97706.toInt(), 0xFFFEF3C7.toInt(), 0xFF451A03.toInt())
            WorldSceneId.STREET_FOOD_CART -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF1E1B4B.toInt(), 0xFF4C1D95.toInt(), 0xFF9D174D.toInt()))
                p.color = 0xFF0F172A.toInt(); canvas.drawRect(0f, h * 0.74f, w, h, p)
                ScenePrimitives.awningStripes(canvas, w * 0.18f, h * 0.36f, w * 0.82f, h * 0.44f, 0xFFEF4444.toInt(), 0xFFFACC15.toInt(), 8)
                p.color = 0xFFF59E0B.toInt(); canvas.drawRect(w * 0.24f, h * 0.44f, w * 0.76f, h * 0.74f, p)
                p.color = 0xFFFEF08A.toInt(); canvas.drawRect(w * 0.28f, h * 0.48f, w * 0.72f, h * 0.58f, p)
            }

            // --- Category 8: National & International Landmarks ---
            WorldSceneId.NATIONAL_PARLIAMENT -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFFEF9C3.toInt()))
                // Reflecting lake
                p.color = 0xFF0369A1.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
                // Iconic concrete & geometric cutouts of Jatiya Sangsad Bhaban
                p.color = 0xFFCBD5E1.toInt()
                canvas.drawRect(w * 0.14f, h * 0.34f, w * 0.86f, h * 0.68f, p)
                p.color = 0xFF94A3B8.toInt()
                canvas.drawRect(w * 0.34f, h * 0.24f, w * 0.66f, h * 0.68f, p)
                p.color = 0xFF0F172A.toInt()
                canvas.drawCircle(w * 0.50f, h * 0.44f, min(w, h) * 0.085f, p)
                canvas.drawRect(w * 0.22f, h * 0.44f, w * 0.28f, h * 0.62f, p)
                canvas.drawRect(w * 0.72f, h * 0.44f, w * 0.78f, h * 0.62f, p)
            }
            WorldSceneId.SHAHEED_MINAR -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFFEA580C.toInt(), 0xFFFB923C.toInt(), 0xFFFEF08A.toInt()))
                p.color = 0xFFDC2626.toInt()
                canvas.drawCircle(w * 0.50f, h * 0.42f, min(w, h) * 0.18f, p)
                p.color = 0xFFF8FAFC.toInt()
                // Center tall bent column + 4 side columns
                canvas.drawRect(w * 0.45f, h * 0.26f, w * 0.55f, h * 0.74f, p)
                canvas.drawRect(w * 0.32f, h * 0.36f, w * 0.38f, h * 0.74f, p)
                canvas.drawRect(w * 0.62f, h * 0.36f, w * 0.68f, h * 0.74f, p)
                canvas.drawRect(w * 0.22f, h * 0.44f, w * 0.27f, h * 0.74f, p)
                canvas.drawRect(w * 0.73f, h * 0.44f, w * 0.78f, h * 0.74f, p)
                p.color = 0xFF334155.toInt(); canvas.drawRect(0f, h * 0.74f, w, h, p)
            }
            WorldSceneId.NATIONAL_MEMORIAL -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFECFCCB.toInt()))
                p.color = 0xFF15803D.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
                // 7 soaring triangular concrete planes of Savar Smriti Soudho
                for (i in 0..6) {
                    val scale = 1f - i * 0.10f
                    p.color = if (i % 2 == 0) 0xFFF8FAFC.toInt() else 0xFFCBD5E1.toInt()
                    val tri = Path().apply {
                        moveTo(w * (0.50f - 0.36f * scale), h * 0.68f)
                        lineTo(w * 0.50f, h * (0.16f + i * 0.06f))
                        lineTo(w * (0.50f + 0.36f * scale), h * 0.68f)
                        close()
                    }
                    canvas.drawPath(tri, p)
                }
            }
            WorldSceneId.LALBAGH_AHSAN_MANZIL -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFFCE7F3.toInt()))
                // Pink Palace / Mughal Fort facade
                p.color = 0xFFDB2777.toInt(); canvas.drawRect(w * 0.12f, h * 0.38f, w * 0.88f, h * 0.74f, p)
                p.color = 0xFFF472B6.toInt(); canvas.drawArc(RectF(w * 0.38f, h * 0.20f, w * 0.62f, h * 0.50f), 180f, 180f, true, p)
                p.color = 0xFF16A34A.toInt(); canvas.drawRect(0f, h * 0.74f, w, h, p)
            }
            WorldSceneId.MAKKAH_MADINAH -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF020617.toInt(), 0xFF0F172A.toInt(), 0xFF1E3A8A.toInt()))
                ScenePrimitives.stars(canvas, w, h, 38, 1)
                ScenePrimitives.moon(canvas, w * 0.80f, h * 0.16f, min(w, h) * 0.06f, 0xFF0F172A.toInt())
                // Marble courtyard + glowing minarets
                p.color = 0xFFE2E8F0.toInt(); canvas.drawRect(0f, h * 0.72f, w, h, p)
                ScenePrimitives.mosqueSilhouette(canvas, w * 0.50f, h * 0.72f, min(w, h) / 480f, 0xFFF8FAFC.toInt(), 0xFFFACC15.toInt())
                // Kaaba cube in foreground center
                val ks = min(w, h) * 0.16f
                p.color = 0xFF09090B.toInt()
                canvas.drawRect(w * 0.50f - ks * 0.5f, h * 0.76f - ks, w * 0.50f + ks * 0.5f, h * 0.76f, p)
                p.color = 0xFFFACC15.toInt()
                canvas.drawRect(w * 0.50f - ks * 0.5f, h * 0.76f - ks * 0.72f, w * 0.50f + ks * 0.5f, h * 0.76f - ks * 0.62f, p)
            }
            WorldSceneId.DUBAI_SKYLINE_DESERT -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFFEA580C.toInt(), 0xFFFB923C.toInt(), 0xFFFEF08A.toInt()))
                // Burj Khalifa needle silhouette
                p.color = 0xFF334155.toInt()
                canvas.drawPath(Path().apply {
                    moveTo(w * 0.44f, h * 0.74f); lineTo(w * 0.495f, h * 0.08f); lineTo(w * 0.505f, h * 0.08f); lineTo(w * 0.56f, h * 0.74f); close()
                }, p)
                ScenePrimitives.skyscraper(canvas, w * 0.16f, h * 0.74f, w * 0.12f, h * 0.34f, 0xFF1E293B.toInt(), 0xFFFDE047.toInt(), 2)
                ScenePrimitives.skyscraper(canvas, w * 0.70f, h * 0.74f, w * 0.14f, h * 0.40f, 0xFF1E293B.toInt(), 0xFF7DD3FC.toInt(), 2)
                // Desert dunes
                ScenePrimitives.hillRange(canvas, w, h, 0.76f, 0.06f, 0xFFD97706.toInt())
            }
            WorldSceneId.LONDON_BIG_BEN -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF1E3A8A.toInt(), 0xFF60A5FA.toInt(), 0xFFCBD5E1.toInt()))
                // Big Ben clock tower
                p.color = 0xFFD6B47C.toInt(); canvas.drawRect(w * 0.64f, h * 0.24f, w * 0.78f, h * 0.72f, p)
                p.color = 0xFF334155.toInt()
                canvas.drawPath(Path().apply { moveTo(w * 0.62f, h * 0.24f); lineTo(w * 0.71f, h * 0.08f); lineTo(w * 0.80f, h * 0.24f); close() }, p)
                p.color = 0xFFFEF9C3.toInt(); canvas.drawCircle(w * 0.71f, h * 0.34f, w * 0.045f, p)
                p.color = 0xFF0369A1.toInt(); canvas.drawRect(0f, h * 0.72f, w, h, p)
                ScenePrimitives.waterRipples(canvas, w, h * 0.76f, h * 0.94f, 0x88E0F2FE.toInt(), 0f, 10)
            }
            WorldSceneId.NEW_YORK_TIMES_SQUARE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF020617.toInt(), 0xFF1E1B4B.toInt(), 0xFF312E81.toInt()))
                for (i in 0..6) {
                    val col = if (i % 2 == 0) 0xFFEC4899.toInt() else 0xFF22D3EE.toInt()
                    ScenePrimitives.skyscraper(canvas, w * (0.02f + i * 0.14f), h * 0.82f, w * 0.13f, h * (0.42f + (i % 3) * 0.12f), 0xFF0F172A.toInt(), col, 1)
                }
                // Bright billboards
                p.color = 0xFFFACC15.toInt(); canvas.drawRect(w * 0.18f, h * 0.34f, w * 0.44f, h * 0.48f, p)
                p.color = 0xFFEF4444.toInt(); canvas.drawRect(w * 0.54f, h * 0.28f, w * 0.82f, h * 0.44f, p)
                p.color = 0xFF0F172A.toInt(); canvas.drawRect(0f, h * 0.82f, w, h, p)
            }
            WorldSceneId.PARIS_EIFFEL_TOWER -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF7C3AED.toInt(), 0xFFF472B6.toInt(), 0xFFFDE68A.toInt()))
                // Eiffel Tower silhouette
                s.color = 0xFF1E1B4B.toInt(); s.strokeWidth = 10f
                val cx = w * 0.50f
                canvas.drawPath(Path().apply {
                    moveTo(cx - w * 0.22f, h * 0.78f)
                    quadTo(cx - w * 0.06f, h * 0.50f, cx, h * 0.14f)
                    quadTo(cx + w * 0.06f, h * 0.50f, cx + w * 0.22f, h * 0.78f)
                }, s)
                canvas.drawLine(cx - w * 0.12f, h * 0.58f, cx + w * 0.12f, h * 0.58f, s)
                canvas.drawLine(cx - w * 0.06f, h * 0.40f, cx + w * 0.06f, h * 0.40f, s)
                p.color = 0xFF14532D.toInt(); canvas.drawRect(0f, h * 0.78f, w, h, p)
            }
            WorldSceneId.KL_TWIN_TOWERS -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF0369A1.toInt(), 0xFF38BDF8.toInt()))
                ScenePrimitives.skyscraper(canvas, w * 0.26f, h * 0.80f, w * 0.16f, h * 0.60f, 0xFFCBD5E1.toInt(), 0xFFE0F2FE.toInt(), 1)
                ScenePrimitives.skyscraper(canvas, w * 0.58f, h * 0.80f, w * 0.16f, h * 0.60f, 0xFFCBD5E1.toInt(), 0xFFE0F2FE.toInt(), 1)
                // Skybridge connecting Petronas Twin Towers
                p.color = 0xFF94A3B8.toInt(); canvas.drawRect(w * 0.42f, h * 0.46f, w * 0.58f, h * 0.50f, p)
                p.color = 0xFF14532D.toInt(); canvas.drawRect(0f, h * 0.80f, w, h, p)
            }
            WorldSceneId.SINGAPORE_MARINA_BAY -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF020617.toInt(), 0xFF1E3A8A.toInt(), 0xFF0284C7.toInt()))
                // 3 Marina Bay Sands towers + SkyPark ship top
                for (tx in floatArrayOf(0.24f, 0.44f, 0.64f)) {
                    ScenePrimitives.skyscraper(canvas, w * tx, h * 0.68f, w * 0.12f, h * 0.36f, 0xFF334155.toInt(), 0xFFFDE047.toInt(), 2)
                }
                p.color = 0xFFE2E8F0.toInt()
                canvas.drawRoundRect(RectF(w * 0.16f, h * 0.28f, w * 0.84f, h * 0.33f), 16f, 16f, p)
                p.color = 0xFF082F49.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
                ScenePrimitives.waterRipples(canvas, w, h * 0.72f, h * 0.94f, 0x7738BDF8, 0f, 14)
            }
            WorldSceneId.MIDDLE_EAST_CONSTRUCTION -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFFF59E0B.toInt(), 0xFFFDE68A.toInt(), 0xFFFEF9C3.toInt()))
                p.color = 0xFFD97706.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
                // Steel skeleton building + tall tower crane
                p.color = 0xFF475569.toInt(); canvas.drawRect(w * 0.18f, h * 0.30f, w * 0.62f, h * 0.68f, p)
                s.color = 0xFFFACC15.toInt(); s.strokeWidth = 7f
                canvas.drawLine(w * 0.74f, h * 0.68f, w * 0.74f, h * 0.14f, s)
                canvas.drawLine(w * 0.42f, h * 0.16f, w * 0.92f, h * 0.16f, s)
            }

            // --- Category 9: Homes, Institutions & Special Scenes ---
            WorldSceneId.LUXURY_DUPLEX_HOUSE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFDCFCE7.toInt()))
                p.color = 0xFF16A34A.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
                p.color = 0xFFF8FAFC.toInt(); canvas.drawRect(w * 0.14f, h * 0.32f, w * 0.86f, h * 0.70f, p)
                p.color = 0xFF334155.toInt(); canvas.drawRect(w * 0.10f, h * 0.28f, w * 0.90f, h * 0.34f, p)
                p.color = 0xFF38BDF8.toInt()
                canvas.drawRect(w * 0.20f, h * 0.38f, w * 0.46f, h * 0.50f, p)
                canvas.drawRect(w * 0.54f, h * 0.38f, w * 0.80f, h * 0.50f, p)
                // Sparkling pool in front
                p.color = 0xFF22D3EE.toInt(); canvas.drawRoundRect(RectF(w * 0.22f, h * 0.76f, w * 0.78f, h * 0.90f), 14f, 14f, p)
            }
            WorldSceneId.MIDDLE_CLASS_LIVING_ROOM -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFFFEF3C7.toInt(), 0xFFFDE68A.toInt(), 0xFFD6B47C.toInt()))
                p.color = 0xFF78350F.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
                p.color = 0xFF0F766E.toInt(); canvas.drawRoundRect(RectF(w * 0.18f, h * 0.54f, w * 0.82f, h * 0.74f), 20f, 20f, p)
                p.color = 0xFF38BDF8.toInt(); canvas.drawRect(w * 0.30f, h * 0.22f, w * 0.70f, h * 0.44f, p)
            }
            WorldSceneId.BEDROOM_STUDY_DESK -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFF334155.toInt()))
                p.color = 0xFF1D4ED8.toInt(); canvas.drawRoundRect(RectF(w * 0.08f, h * 0.56f, w * 0.52f, h * 0.78f), 16f, 16f, p)
                p.color = 0xFF78350F.toInt(); canvas.drawRect(w * 0.56f, h * 0.54f, w * 0.92f, h * 0.76f, p)
                p.color = 0xFF22D3EE.toInt(); canvas.drawRect(w * 0.64f, h * 0.42f, w * 0.84f, h * 0.54f, p)
                ScenePrimitives.streetLamp(canvas, w * 0.86f, h * 0.54f, h * 0.10f, 0x99FDE047.toInt())
            }
            WorldSceneId.MODERN_RURAL_KITCHEN -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFFFEF3C7.toInt(), 0xFFFED7AA.toInt(), 0xFFFB923C.toInt()))
                p.color = 0xFF78350F.toInt(); canvas.drawRect(0f, h * 0.62f, w, h, p)
                p.color = 0xFFE2E8F0.toInt(); canvas.drawRect(w * 0.12f, h * 0.22f, w * 0.88f, h * 0.40f, p)
                p.color = 0xFF334155.toInt(); canvas.drawRect(w * 0.30f, h * 0.58f, w * 0.70f, h * 0.64f, p)
                p.color = 0xFFEF4444.toInt(); canvas.drawCircle(w * 0.42f, h * 0.57f, 12f, p)
            }
            WorldSceneId.BROKEN_OLD_HOUSE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF475569.toInt(), 0xFF94A3B8.toInt(), 0xFFCBD5E1.toInt()))
                p.color = 0xFF3F6212.toInt(); canvas.drawRect(0f, h * 0.62f, w, h, p)
                ScenePrimitives.tinShedHouse(canvas, w * 0.50f, h * 0.68f, w * 0.40f, h * 0.18f, 0xFF78716C.toInt(), 0xFF451A03.toInt())
                // Cracks on wall
                s.color = 0xFF0F172A.toInt(); s.strokeWidth = 3.5f
                canvas.drawLine(w * 0.36f, h * 0.54f, w * 0.42f, h * 0.66f, s)
                canvas.drawLine(w * 0.64f, h * 0.52f, w * 0.60f, h * 0.64f, s)
            }
            WorldSceneId.EDUCATIONAL_CAMPUS -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFDCFCE7.toInt()))
                p.color = 0xFFDC2626.toInt(); canvas.drawRect(w * 0.10f, h * 0.36f, w * 0.90f, h * 0.68f, p)
                p.color = 0xFFFEF08A.toInt()
                for (i in 0..5) canvas.drawRect(w * (0.14f + i * 0.12f), h * 0.44f, w * (0.22f + i * 0.12f), h * 0.54f, p)
                p.color = 0xFF16A34A.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
            }
            WorldSceneId.MOSQUE_MADRASA -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF065F46.toInt(), 0xFF10B981.toInt(), 0xFFDCFCE7.toInt()))
                p.color = 0xFFE2E8F0.toInt(); canvas.drawRect(0f, h * 0.72f, w, h, p)
                ScenePrimitives.mosqueSilhouette(canvas, w * 0.50f, h * 0.72f, min(w, h) / 460f, 0xFFFFFFFF.toInt(), 0xFFFACC15.toInt())
            }
            WorldSceneId.HOSPITAL_CLINIC -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFF0FDF4.toInt()))
                p.color = 0xFFFFFFFF.toInt(); canvas.drawRect(w * 0.14f, h * 0.28f, w * 0.86f, h * 0.76f, p)
                p.color = 0xFFEF4444.toInt()
                canvas.drawRect(w * 0.46f, h * 0.34f, w * 0.54f, h * 0.50f, p)
                canvas.drawRect(w * 0.41f, h * 0.39f, w * 0.59f, h * 0.45f, p)
                p.color = 0xFF334155.toInt(); canvas.drawRect(0f, h * 0.76f, w, h, p)
            }
            WorldSceneId.POLICE_COURT -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF1E3A8A.toInt(), 0xFF3B82F6.toInt(), 0xFFDBEAFE.toInt()))
                p.color = 0xFFF1F5F9.toInt(); canvas.drawRect(w * 0.12f, h * 0.34f, w * 0.88f, h * 0.74f, p)
                p.color = 0xFF991B1B.toInt(); canvas.drawRect(w * 0.08f, h * 0.28f, w * 0.92f, h * 0.35f, p)
                p.color = 0xFF334155.toInt(); canvas.drawRect(0f, h * 0.74f, w, h, p)
            }
            WorldSceneId.UNION_UPAZILA_OFFICE -> {
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFDCFCE7.toInt()))
                p.color = 0xFF065F46.toInt(); canvas.drawRect(w * 0.14f, h * 0.30f, w * 0.86f, h * 0.38f, p)
                p.color = 0xFFFEF3C7.toInt(); canvas.drawRect(w * 0.16f, h * 0.38f, w * 0.84f, h * 0.70f, p)
                // Bangladesh flag pole in courtyard
                p.color = 0xFF16A34A.toInt(); canvas.drawRect(0f, h * 0.70f, w, h, p)
                s.color = 0xFF334155.toInt(); s.strokeWidth = 5f
                canvas.drawLine(w * 0.12f, h * 0.72f, w * 0.12f, h * 0.36f, s)
                p.color = 0xFF006A4E.toInt(); canvas.drawRect(w * 0.12f, h * 0.37f, w * 0.28f, h * 0.45f, p)
                p.color = 0xFFF42A41.toInt(); canvas.drawCircle(w * 0.19f, h * 0.41f, 10f, p)
            }
            else -> return false
        }
        return true
    }

    private fun drawStorefront(canvas: Canvas, w: Float, h: Float, accent: Int, glow: Int, bg: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        ScenePrimitives.sky(canvas, w, h, intArrayOf(bg, 0xFF0F172A.toInt(), 0xFF1E293B.toInt()))
        // Signboard header + striped awning
        p.color = accent; canvas.drawRect(w * 0.08f, h * 0.16f, w * 0.92f, h * 0.34f, p)
        ScenePrimitives.awningStripes(canvas, w * 0.05f, h * 0.34f, w * 0.95f, h * 0.42f, accent, 0xFFFFFFFF.toInt(), 8)
        // Lit display glass
        p.color = glow; canvas.drawRect(w * 0.12f, h * 0.44f, w * 0.88f, h * 0.74f, p)
        p.color = Color.argb(65, 15, 23, 42); canvas.drawRect(w * 0.12f, h * 0.44f, w * 0.88f, h * 0.74f, p)
        p.color = 0xFF334155.toInt(); canvas.drawRect(0f, h * 0.74f, w, h, p)
    }
}
