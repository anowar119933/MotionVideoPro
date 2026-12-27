package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.ShopSceneSpec
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Rich 3D-feel procedural artwork for Shops 16–20 (Pharmacy, Salon, Hardware/Furniture,
 * Garage, Agro) and all 5 Street Vendor Carts 21–25 (Fuchka, Tea Tong, Pitha/Sharbat,
 * Footpath Hawker, Cobbler).
 */
internal object ShopCartsArt {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()

    fun drawShopOrCart(
        canvas: Canvas,
        w: Float,
        h: Float,
        floorY: Float,
        spec: ShopSceneSpec,
        t: Float,
        subLower: String,
        tf: Typeface?
    ) {
        val unit = min(w, h)
        val isSummer = ShopScenesRenderer.isSummerSharbat(subLower)

        val (wallTop, wallBot, floorA, floorB) = when (spec.sceneId) {
            "SHOP_PHARMACY_16" -> intArrayOf(0xFF065F46.toInt(), 0xFFCCFBF1.toInt(), 0xFF94A3B8.toInt(), 0xFF475569.toInt())
            "SHOP_SALON_17" -> intArrayOf(0xFF1E1B4B.toInt(), 0xFF5B21B6.toInt(), 0xFF334155.toInt(), 0xFF0F172A.toInt())
            "SHOP_HARDWARE_18" -> intArrayOf(0xFF451A03.toInt(), 0xFFB45309.toInt(), 0xFF57534E.toInt(), 0xFF292524.toInt())
            "SHOP_GARAGE_19" -> intArrayOf(0xFF1E293B.toInt(), 0xFF475569.toInt(), 0xFF1C1917.toInt(), 0xFF09090B.toInt())
            "SHOP_AGRO_20" -> intArrayOf(0xFF38BDF8.toInt(), 0xFFFEF9C3.toInt(), 0xFF78350F.toInt(), 0xFF451A03.toInt())
            "CART_STREETFOOD_21" -> intArrayOf(0xFF1E1B4B.toInt(), 0xFF9F1239.toInt(), 0xFF334155.toInt(), 0xFF0F172A.toInt())
            "CART_TEASTALL_22" -> intArrayOf(0xFF1E293B.toInt(), 0xFF92400E.toInt(), 0xFF44403C.toInt(), 0xFF1C1917.toInt())
            "CART_SEASONAL_23" -> if (isSummer) {
                intArrayOf(0xFF0284C7.toInt(), 0xFFFEF08A.toInt(), 0xFF57534E.toInt(), 0xFF292524.toInt())
            } else {
                intArrayOf(0xFF0F172A.toInt(), 0xFF312E81.toInt(), 0xFF334155.toInt(), 0xFF1E293B.toInt())
            }
            "CART_HAWKER_24" -> intArrayOf(0xFF0B1120.toInt(), 0xFF1E293B.toInt(), 0xFF374151.toInt(), 0xFF111827.toInt())
            else -> intArrayOf(0xFF60A5FA.toInt(), 0xFFFEF3C7.toInt(), 0xFF64748B.toInt(), 0xFF334155.toInt())
        }

        paint.shader = LinearGradient(0f, 0f, 0f, floorY, wallTop, wallBot, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, floorY, paint)
        paint.shader = LinearGradient(0f, floorY, 0f, h, floorA, floorB, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, floorY, w, h, paint)
        paint.shader = null

        when (spec.sceneId) {
            "SHOP_PHARMACY_16" -> {
                ShopScenesRenderer.drawWallShelves(canvas, w * 0.06f, floorY - unit * 0.46f, w * 0.72f, floorY - unit * 0.06f, 4, 0xFFE2E8F0.toInt())
                val medCols = intArrayOf(0xFF0EA5E9.toInt(), 0xFF10B981.toInt(), 0xFFF43F5E.toInt(), 0xFFFFFFFF.toInt(), 0xFF6366F1.toInt())
                for (r in 0..3) {
                    val ry = floorY - unit * (0.09f + r * 0.10f)
                    for (c in 0..7) {
                        val mx = w * (0.09f + c * 0.075f)
                        paint.color = medCols[(r + c) % medCols.size]
                        canvas.drawRoundRect(mx, ry - 18f, mx + 24f, ry, 4f, 4f, paint)
                    }
                }
                // Iconic Medical + Sign
                val px = w * 0.84f
                val py = floorY - unit * 0.34f
                paint.color = 0xFFDC2626.toInt()
                canvas.drawRoundRect(px - 10f, py - 32f, px + 10f, py + 32f, 5f, 5f, paint)
                canvas.drawRoundRect(px - 32f, py - 10f, px + 32f, py + 10f, 5f, 5f, paint)
                // Insulin fridge
                paint.color = 0xFFBAE6FD.toInt()
                canvas.drawRoundRect(w * 0.76f, floorY - unit * 0.24f, w * 0.92f, floorY - 4f, 10f, 10f, paint)
            }

            "SHOP_SALON_17" -> {
                // Big LED-lit salon mirror
                val mLeft = w * 0.16f
                val mRight = w * 0.84f
                val mTop = floorY - unit * 0.44f
                val mBot = floorY - unit * 0.14f
                strokePaint.color = 0xFFE879F9.toInt()
                strokePaint.strokeWidth = 7f
                canvas.drawRoundRect(mLeft, mTop, mRight, mBot, 16f, 16f, strokePaint)
                paint.color = 0x44E0F2FE
                canvas.drawRoundRect(mLeft + 5f, mTop + 5f, mRight - 5f, mBot - 5f, 12f, 12f, paint)
                // Revolving salon chair base
                paint.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(w * 0.60f, floorY - unit * 0.08f, w * 0.76f, floorY, 6f, 6f, paint)
            }

            "SHOP_HARDWARE_18" -> {
                if (ShopScenesRenderer.isFurnitureMode(subLower)) {
                    // Carved wooden almirah & sofa display
                    paint.color = 0xFF78350F.toInt()
                    canvas.drawRoundRect(w * 0.10f, floorY - unit * 0.44f, w * 0.36f, floorY - 6f, 10f, 10f, paint)
                    strokePaint.color = 0xFFFDE047.toInt()
                    strokePaint.strokeWidth = 3f
                    canvas.drawRoundRect(w * 0.13f, floorY - unit * 0.41f, w * 0.33f, floorY - 20f, 6f, 6f, strokePaint)
                    paint.color = 0xFF92400E.toInt()
                    canvas.drawRoundRect(w * 0.62f, floorY - unit * 0.22f, w * 0.92f, floorY - 6f, 14f, 14f, paint)
                } else {
                    // Stacked paint cans + PVC pipes
                    ShopScenesRenderer.drawWallShelves(canvas, w * 0.06f, floorY - unit * 0.45f, w * 0.72f, floorY - unit * 0.06f, 3, 0xFF334155.toInt())
                    val paintCols = intArrayOf(0xFFEF4444.toInt(), 0xFF3B82F6.toInt(), 0xFF22C55E.toInt(), 0xFFFACC15.toInt())
                    for (r in 0..2) {
                        val ry = floorY - unit * (0.11f + r * 0.12f)
                        for (c in 0..6) {
                            val px = w * (0.10f + c * 0.088f)
                            paint.color = paintCols[(r + c) % paintCols.size]
                            canvas.drawRoundRect(px, ry - 28f, px + 26f, ry, 5f, 5f, paint)
                        }
                    }
                    // Upright PVC pipes bundle
                    paint.color = 0xFFE2E8F0.toInt()
                    for (p in 0..3) {
                        canvas.drawRect(w * (0.78f + p * 0.032f), floorY - unit * 0.45f, w * (0.80f + p * 0.032f), floorY - 4f, paint)
                    }
                }
            }

            "SHOP_GARAGE_19" -> {
                // Wall tool pegboard
                paint.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(w * 0.08f, floorY - unit * 0.45f, w * 0.56f, floorY - unit * 0.18f, 10f, 10f, paint)
                strokePaint.color = 0xFF94A3B8.toInt()
                strokePaint.strokeWidth = 5f
                for (i in 0..5) {
                    val tx = w * (0.13f + i * 0.07f)
                    canvas.drawLine(tx, floorY - unit * 0.40f, tx, floorY - unit * 0.25f, strokePaint)
                }
                // Spare rubber tires stacked on right
                paint.color = 0xFF18181B.toInt()
                canvas.drawCircle(w * 0.84f, floorY - unit * 0.12f, unit * 0.09f, paint)
                paint.color = 0xFF475569.toInt()
                canvas.drawCircle(w * 0.84f, floorY - unit * 0.12f, unit * 0.042f, paint)
                // Motorcycle silhouette on stand
                paint.color = 0xFFDC2626.toInt()
                canvas.drawRoundRect(w * 0.44f, floorY - unit * 0.17f, w * 0.72f, floorY - unit * 0.09f, 12f, 12f, paint)
                ShopScenesRenderer.drawSpinningWheel(canvas, w * 0.46f, floorY - unit * 0.06f, unit * 0.065f, 0f)
                ShopScenesRenderer.drawSpinningWheel(canvas, w * 0.70f, floorY - unit * 0.06f, unit * 0.065f, 0f)
            }

            "SHOP_AGRO_20" -> {
                // Stacked urea / poultry / fish feed sacks
                val sackCols = intArrayOf(0xFFE2E8F0.toInt(), 0xFFD97706.toInt(), 0xFF16A34A.toInt())
                for (r in 0..2) {
                    for (c in 0..3) {
                        val sx = w * (0.10f + c * 0.14f)
                        val sy = floorY - unit * (0.11f + r * 0.085f)
                        paint.color = sackCols[(r + c) % sackCols.size]
                        canvas.drawRoundRect(sx, sy, sx + unit * 0.12f, sy + unit * 0.08f, 12f, 12f, paint)
                    }
                }
                // Hanging colorful seed packets rack
                val seedCols = intArrayOf(0xFFEF4444.toInt(), 0xFFFACC15.toInt(), 0xFF22C55E.toInt(), 0xFF3B82F6.toInt())
                for (i in 0..4) {
                    paint.color = seedCols[i % seedCols.size]
                    canvas.drawRoundRect(w * (0.70f + i * 0.045f), floorY - unit * 0.34f, w * (0.735f + i * 0.045f), floorY - unit * 0.22f, 4f, 4f, paint)
                }
                ShopScenesRenderer.drawHangingBulb(canvas, w * 0.5f, 0f, floorY - unit * 0.48f, 0xFFFDE047.toInt(), t)
            }

            "CART_STREETFOOD_21" -> {
                drawStreetNightSkyline(canvas, w, floorY)
                // Colorful beach-umbrella canopy above cart
                val umbCx = w * 0.50f
                val umbCy = floorY - unit * 0.46f
                val umbColors = intArrayOf(0xFFEF4444.toInt(), 0xFFFACC15.toInt(), 0xFF0EA5E9.toInt(), 0xFF10B981.toInt())
                for (i in 0..3) {
                    paint.color = umbColors[i]
                    canvas.drawArc(umbCx - unit * 0.30f, umbCy - unit * 0.10f, umbCx + unit * 0.30f, umbCy + unit * 0.14f, 180f + i * 45f, 45f, true, paint)
                }
                ShopScenesRenderer.drawHangingBulb(canvas, w * 0.50f, umbCy + 8f, umbCy + 52f, 0xFFFDE047.toInt(), t)
            }

            "CART_TEASTALL_22" -> {
                drawStreetNightSkyline(canvas, w, floorY)
                // Small rustic wooden tong shack frame
                paint.color = 0xFF5C3A21.toInt()
                canvas.drawRect(w * 0.12f, floorY - unit * 0.45f, w * 0.62f, floorY - unit * 0.40f, paint)
                canvas.drawRect(w * 0.14f, floorY - unit * 0.40f, w * 0.17f, floorY, paint)
                canvas.drawRect(w * 0.57f, floorY - unit * 0.40f, w * 0.60f, floorY, paint)
                // Hanging yellow bananas bunch
                paint.color = 0xFFFACC15.toInt()
                for (b in 0..4) {
                    canvas.drawArc(w * 0.19f + b * 12f, floorY - unit * 0.39f, w * 0.24f + b * 12f, floorY - unit * 0.28f, 30f, 160f, false, strokePaint.apply { color = 0xFFFACC15.toInt(); strokeWidth = 8f })
                }
                // Low wooden bench for chatting customers
                paint.color = 0xFF78350F.toInt()
                canvas.drawRoundRect(w * 0.66f, floorY - unit * 0.10f, w * 0.92f, floorY - unit * 0.06f, 6f, 6f, paint)
                ShopScenesRenderer.drawHangingBulb(canvas, w * 0.37f, floorY - unit * 0.40f, floorY - unit * 0.31f, 0xFFFCD34D.toInt(), t)
            }

            "CART_SEASONAL_23" -> {
                if (isSummer) {
                    // Bright summer sun
                    paint.color = 0xFFFDE047.toInt()
                    canvas.drawCircle(w * 0.80f, floorY - unit * 0.48f, unit * 0.08f, paint)
                } else {
                    drawStreetNightSkyline(canvas, w, floorY)
                }
            }

            "CART_HAWKER_24" -> {
                drawStreetNightSkyline(canvas, w, floorY)
                // Polythene awning overhead
                paint.color = 0xAA0284C7.toInt()
                path.reset()
                path.moveTo(w * 0.08f, floorY - unit * 0.40f)
                path.lineTo(w * 0.92f, floorY - unit * 0.44f)
                path.lineTo(w * 0.95f, floorY - unit * 0.36f)
                path.lineTo(w * 0.05f, floorY - unit * 0.34f)
                path.close()
                canvas.drawPath(path, paint)
                ShopScenesRenderer.drawHangingBulb(canvas, w * 0.50f, floorY - unit * 0.38f, floorY - unit * 0.30f, 0xFFFEF08A.toInt(), t)
            }

            "CART_COBBLER_25" -> {
                // Roadside footpath curb + shade tree
                paint.color = 0xFF15803D.toInt()
                canvas.drawCircle(w * 0.82f, floorY - unit * 0.44f, unit * 0.16f, paint)
                paint.color = 0xFF78350F.toInt()
                canvas.drawRect(w * 0.80f, floorY - unit * 0.32f, w * 0.84f, floorY, paint)
            }
        }
    }

    fun drawForegroundOverlay(
        canvas: Canvas,
        w: Float,
        h: Float,
        floorY: Float,
        spec: ShopSceneSpec,
        t: Float,
        subLower: String
    ) {
        val unit = min(w, h)
        when (spec.sceneId) {
            "SHOP_PHARMACY_16" -> {
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.08f, floorY - unit * 0.11f, w * 0.92f, floorY + unit * 0.06f, 0xFFCCFBF1.toInt(), 0xFF0F766E.toInt(), glass = true)
            }
            "CART_STREETFOOD_21" -> {
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.14f, floorY - unit * 0.13f, w * 0.86f, floorY + unit * 0.01f, 0xFFFACC15.toInt(), 0xFFBE123C.toInt(), glass = true)
                // Glass fuchka box + chotpoti pot
                paint.color = 0xFFD97706.toInt()
                canvas.drawCircle(w * 0.30f, floorY - unit * 0.14f, unit * 0.045f, paint)
                paint.color = 0xFF94A3B8.toInt()
                canvas.drawOval(w * 0.56f, floorY - unit * 0.16f, w * 0.72f, floorY - unit * 0.10f, paint)
                ShopScenesRenderer.drawSpinningWheel(canvas, w * 0.24f, floorY + unit * 0.03f, unit * 0.06f, t * 0.2f)
                ShopScenesRenderer.drawSpinningWheel(canvas, w * 0.76f, floorY + unit * 0.03f, unit * 0.06f, t * 0.2f)
            }
            "CART_TEASTALL_22" -> {
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.12f, floorY - unit * 0.12f, w * 0.62f, floorY + unit * 0.03f, 0xFF92400E.toInt(), 0xFF451A03.toInt())
                // Steaming aluminum kettle
                paint.color = 0xFFE2E8F0.toInt()
                canvas.drawRoundRect(w * 0.24f, floorY - unit * 0.20f, w * 0.38f, floorY - unit * 0.11f, 12f, 12f, paint)
            }
            "CART_SEASONAL_23" -> {
                val isSummer = ShopScenesRenderer.isSummerSharbat(subLower)
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.14f, floorY - unit * 0.13f, w * 0.86f, floorY + unit * 0.01f, if (isSummer) 0xFF84CC16.toInt() else 0xFFB45309.toInt(), if (isSummer) 0xFF15803D.toInt() else 0xFF78350F.toInt())
                if (isSummer) {
                    // Sugarcane crusher wheel
                    ShopScenesRenderer.drawSpinningWheel(canvas, w * 0.34f, floorY - unit * 0.20f, unit * 0.065f, t)
                    paint.color = 0xFFBEF264.toInt()
                    canvas.drawRoundRect(w * 0.56f, floorY - unit * 0.18f, w * 0.62f, floorY - unit * 0.11f, 4f, 4f, paint)
                } else {
                    // Clay pitha stove
                    paint.color = 0xFF9A3412.toInt()
                    canvas.drawOval(w * 0.28f, floorY - unit * 0.19f, w * 0.46f, floorY - unit * 0.11f, paint)
                }
                ShopScenesRenderer.drawSpinningWheel(canvas, w * 0.26f, floorY + unit * 0.03f, unit * 0.055f, 0f)
                ShopScenesRenderer.drawSpinningWheel(canvas, w * 0.74f, floorY + unit * 0.03f, unit * 0.055f, 0f)
            }
            "CART_HAWKER_24" -> {
                val isVeg = ShopScenesRenderer.isHawkerVeggieMode(subLower)
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.10f, floorY - unit * 0.12f, w * 0.90f, floorY + unit * 0.01f, 0xFF78350F.toInt(), 0xFF334155.toInt())
                val itemCols = if (isVeg) {
                    intArrayOf(0xFFEF4444.toInt(), 0xFF22C55E.toInt(), 0xFFFACC15.toInt(), 0xFF7E22CE.toInt())
                } else {
                    intArrayOf(0xFF38BDF8.toInt(), 0xFFF43F5E.toInt(), 0xFFFDE047.toInt(), 0xFFA855F7.toInt())
                }
                for (i in 0..6) {
                    paint.color = itemCols[i % itemCols.size]
                    canvas.drawRoundRect(w * (0.14f + i * 0.105f), floorY - unit * 0.15f, w * (0.22f + i * 0.105f), floorY - unit * 0.09f, 6f, 6f, paint)
                }
                ShopScenesRenderer.drawSpinningWheel(canvas, w * 0.22f, floorY + unit * 0.03f, unit * 0.055f, 0f)
                ShopScenesRenderer.drawSpinningWheel(canvas, w * 0.78f, floorY + unit * 0.03f, unit * 0.055f, 0f)
            }
            "CART_COBBLER_25" -> {
                // Small wooden cobbler toolbox with polish tins & shoe
                paint.color = 0xFF78350F.toInt()
                canvas.drawRoundRect(w * 0.22f, floorY - unit * 0.08f, w * 0.44f, floorY + unit * 0.02f, 8f, 8f, paint)
                paint.color = 0xFFDC2626.toInt()
                canvas.drawCircle(w * 0.28f, floorY - unit * 0.09f, 10f, paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(w * 0.34f, floorY - unit * 0.09f, 10f, paint)
                paint.color = 0xFFFBBF24.toInt()
                canvas.drawRoundRect(w * 0.38f, floorY - unit * 0.10f, w * 0.43f, floorY - unit * 0.07f, 4f, 4f, paint)
            }
        }
    }

    private fun drawStreetNightSkyline(canvas: Canvas, w: Float, floorY: Float) {
        // Distant city buildings + warm window dots + glowing street light
        val bColors = intArrayOf(0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFF172554.toInt())
        for (i in 0..7) {
            val bx = w * (i / 8f)
            val bh = (floorY * (0.28f + ((i * 19) % 10) * 0.025f))
            paint.color = bColors[i % bColors.size]
            canvas.drawRect(bx, floorY - bh, bx + w * 0.13f, floorY, paint)
            paint.color = 0x66FDE047
            for (r in 0..2) {
                for (c in 0..1) {
                    canvas.drawRect(bx + 14f + c * 22f, floorY - bh + 20f + r * 28f, bx + 24f + c * 22f, floorY - bh + 32f + r * 28f, paint)
                }
            }
        }
    }
}
