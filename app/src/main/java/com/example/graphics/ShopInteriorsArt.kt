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
 * Rich 3D-feel procedural interiors & foreground counters for Shops 01–15:
 * Grocery, Vegetable, Fish/Meat, Fruit, Bakery, Clothing, Tailor, Footwear,
 * Jewelry/Cosmetics, Mobile, Stationery, Electronics, Biryani Hotel, Cafe, Sweets.
 */
internal object ShopInteriorsArt {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()

    fun drawShopInterior(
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
        // Base room gradient wall + floor according to shop lighting
        val (wallTop, wallBot, floorA, floorB) = when (spec.sceneId) {
            "SHOP_GROCERY_01" -> intArrayOf(0xFF452C1E.toInt(), 0xFF713F12.toInt(), 0xFF57534E.toInt(), 0xFF292524.toInt())
            "SHOP_VEGETABLE_02" -> intArrayOf(0xFF38BDF8.toInt(), 0xFFFEF3C7.toInt(), 0xFF78350F.toInt(), 0xFF451A03.toInt())
            "SHOP_FISH_MEAT_03" -> intArrayOf(0xFF1E3A5F.toInt(), 0xFF334155.toInt(), 0xFF475569.toInt(), 0xFF1E293B.toInt())
            "SHOP_FRUIT_04" -> intArrayOf(0xFF7C2D12.toInt(), 0xFFFDE68A.toInt(), 0xFF57534E.toInt(), 0xFF292524.toInt())
            "SHOP_BAKERY_05" -> intArrayOf(0xFF451A03.toInt(), 0xFF92400E.toInt(), 0xFF78350F.toInt(), 0xFF3B1D0A.toInt())
            "SHOP_CLOTHING_06" -> intArrayOf(0xFF312E81.toInt(), 0xFF6D28D9.toInt(), 0xFF4C1D95.toInt(), 0xFF1E1B4B.toInt())
            "SHOP_TAILOR_07" -> intArrayOf(0xFF1E3A8A.toInt(), 0xFF3B82F6.toInt(), 0xFF334155.toInt(), 0xFF1E293B.toInt())
            "SHOP_FOOTWEAR_08" -> intArrayOf(0xFF1F2937.toInt(), 0xFF4B5563.toInt(), 0xFF374151.toInt(), 0xFF111827.toInt())
            "SHOP_JEWELRY_09" -> intArrayOf(0xFF500724.toInt(), 0xFF9D174D.toInt(), 0xFF3B0764.toInt(), 0xFF1E1B4B.toInt())
            "SHOP_MOBILE_10" -> intArrayOf(0xFF0F172A.toInt(), 0xFF0369A1.toInt(), 0xFF1E293B.toInt(), 0xFF090D16.toInt())
            "SHOP_STATIONERY_11" -> intArrayOf(0xFF0F766E.toInt(), 0xFF1E293B.toInt(), 0xFF334155.toInt(), 0xFF0F172A.toInt())
            "SHOP_ELECTRONICS_12" -> intArrayOf(0xFF0F172A.toInt(), 0xFF1D4ED8.toInt(), 0xFF1E293B.toInt(), 0xFF020617.toInt())
            "SHOP_HOTEL_13" -> intArrayOf(0xFF7F1D1D.toInt(), 0xFFB45309.toInt(), 0xFFCBD5E1.toInt(), 0xFF64748B.toInt())
            "SHOP_CAFE_14" -> intArrayOf(0xFF1C1917.toInt(), 0xFF78350F.toInt(), 0xFF292524.toInt(), 0xFF0C0A09.toInt())
            else -> intArrayOf(0xFF78350F.toInt(), 0xFFF59E0B.toInt(), 0xFF451A03.toInt(), 0xFF1C1917.toInt())
        }

        paint.shader = LinearGradient(0f, 0f, 0f, floorY, wallTop, wallBot, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, floorY, paint)
        paint.shader = LinearGradient(0f, floorY, 0f, h, floorA, floorB, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, floorY, w, h, paint)
        paint.shader = null

        // Subtle perspective floor grid lines for 3D depth
        strokePaint.color = 0x22FFFFFF
        strokePaint.strokeWidth = 2f
        for (i in 0..8) {
            val fx = w * (i / 8f)
            canvas.drawLine(w * 0.5f + (fx - w * 0.5f) * 0.65f, floorY, fx + (fx - w * 0.5f) * 0.45f, h, strokePaint)
        }
        canvas.drawLine(0f, floorY + (h - floorY) * 0.35f, w, floorY + (h - floorY) * 0.35f, strokePaint)

        // Scene-specific shelves, products, appliances & lighting
        when (spec.sceneId) {
            "SHOP_GROCERY_01" -> {
                ShopScenesRenderer.drawWallShelves(canvas, w * 0.06f, floorY - unit * 0.46f, w * 0.94f, floorY - unit * 0.05f, 4, 0xFF5C3A21.toInt())
                val colors = intArrayOf(0xFFF59E0B.toInt(), 0xFFEF4444.toInt(), 0xFF10B981.toInt(), 0xFF38BDF8.toInt(), 0xFFFDE047.toInt(), 0xFFF97316.toInt())
                val stepY = unit * 0.10f
                for (r in 0..3) {
                    val ry = floorY - unit * 0.08f - r * stepY
                    for (c in 0..10) {
                        val rx = w * (0.09f + c * 0.075f)
                        paint.color = colors[(r * 3 + c) % colors.size]
                        if (r == 0 && c % 2 == 0) {
                            // Oil/jar cylinders
                            canvas.drawRoundRect(rx, ry - unit * 0.068f, rx + unit * 0.042f, ry, 8f, 8f, paint)
                            paint.color = 0xFFFFFFFF.toInt()
                            canvas.drawRect(rx + 6f, ry - unit * 0.046f, rx + unit * 0.034f, ry - unit * 0.025f, paint)
                        } else {
                            // Rice/dal/soap/biscuit packets
                            canvas.drawRoundRect(rx, ry - unit * 0.058f, rx + unit * 0.048f, ry, 5f, 5f, paint)
                        }
                    }
                }
                // Hanging shampoo & chips strips
                for (s in 0..1) {
                    val sx = w * (if (s == 0) 0.12f else 0.88f)
                    for (k in 0..4) {
                        paint.color = colors[(s * 2 + k) % colors.size]
                        canvas.drawRoundRect(sx - 12f, floorY - unit * 0.44f + k * 24f, sx + 12f, floorY - unit * 0.44f + k * 24f + 18f, 4f, 4f, paint)
                    }
                }
                ShopScenesRenderer.drawHangingBulb(canvas, w * 0.5f, 0f, floorY - unit * 0.50f, 0xFFFDE68A.toInt(), t)
            }

            "SHOP_VEGETABLE_02" -> {
                // Bright market tin shed canopy with red/green stripes
                val shedY = floorY - unit * 0.54f
                for (i in 0..7) {
                    paint.color = if (i % 2 == 0) 0xFF15803D.toInt() else 0xFFFACC15.toInt()
                    canvas.drawRect(w * (i / 8f), shedY - 22f, w * ((i + 1) / 8f), shedY + 12f, paint)
                }
                // Bamboo crates/baskets stacked with fresh veggies
                val crateColors = intArrayOf(0xFF92400E.toInt(), 0xFFB45309.toInt())
                val veggieColors = intArrayOf(0xFFD97706.toInt(), 0xFFEF4444.toInt(), 0xFF7E22CE.toInt(), 0xFF22C55E.toInt(), 0xFF16A34A.toInt())
                for (i in 0..4) {
                    val cx = w * (0.14f + i * 0.18f)
                    paint.color = crateColors[i % 2]
                    canvas.drawRoundRect(cx - unit * 0.08f, floorY - unit * 0.16f, cx + unit * 0.08f, floorY - 6f, 12f, 12f, paint)
                    paint.color = veggieColors[i]
                    for (j in -2..2) {
                        canvas.drawCircle(cx + j * unit * 0.024f, floorY - unit * 0.17f - (2 - kotlin.math.abs(j)) * 6f, unit * 0.025f, paint)
                    }
                }
                // Animated sunlit sparkles / water spray droplets
                for (d in 0..6) {
                    val p = ((t * 1.4f + d * 0.19f) % 1f)
                    paint.color = Color.argb(((1f - p) * 180).toInt(), 186, 230, 253)
                    canvas.drawCircle(w * (0.35f + d * 0.05f), floorY - unit * 0.24f + p * 60f, 3.5f, paint)
                }
            }

            "SHOP_FISH_MEAT_03" -> {
                // Bright white tubelight overhead
                paint.color = 0xFFFFFFFF.toInt()
                canvas.drawRoundRect(w * 0.22f, floorY - unit * 0.56f, w * 0.78f, floorY - unit * 0.54f, 8f, 8f, paint)
                // Tiled wall backsplash
                strokePaint.color = 0x33FFFFFF
                strokePaint.strokeWidth = 2f
                for (y in 0..5) {
                    val yy = floorY - unit * (0.06f + y * 0.08f)
                    canvas.drawLine(w * 0.04f, yy, w * 0.96f, yy, strokePaint)
                }
                // Hanging meat section (right side)
                strokePaint.color = 0xFF94A3B8.toInt()
                strokePaint.strokeWidth = 4f
                canvas.drawLine(w * 0.62f, floorY - unit * 0.45f, w * 0.92f, floorY - unit * 0.45f, strokePaint)
                for (k in 0..2) {
                    val mx = w * (0.68f + k * 0.09f)
                    paint.color = 0xFFB91C1C.toInt()
                    canvas.drawOval(mx - 14f, floorY - unit * 0.44f, mx + 14f, floorY - unit * 0.30f, paint)
                }
                // Aluminum basins with ice & shiny fish (left)
                for (b in 0..1) {
                    val bx = w * (0.20f + b * 0.20f)
                    paint.color = 0xFFCBD5E1.toInt()
                    canvas.drawOval(bx - unit * 0.09f, floorY - unit * 0.10f, bx + unit * 0.09f, floorY - 2f, paint)
                    paint.color = 0xFFE0F2FE.toInt()
                    canvas.drawOval(bx - unit * 0.075f, floorY - unit * 0.09f, bx + unit * 0.075f, floorY - 12f, paint)
                    paint.color = 0xFF64748B.toInt()
                    canvas.drawOval(bx - unit * 0.055f, floorY - unit * 0.08f, bx + unit * 0.04f, floorY - unit * 0.03f, paint)
                }
            }

            "SHOP_FRUIT_04" -> {
                // Stepped display rack with apple, orange, grape, banana, mango, watermelon
                val stepCols = intArrayOf(0xFFEF4444.toInt(), 0xFFF97316.toInt(), 0xFF9333EA.toInt(), 0xFFFACC15.toInt(), 0xFF16A34A.toInt())
                for (row in 0..2) {
                    val ry = floorY - unit * (0.08f + row * 0.12f)
                    paint.color = 0xFF78350F.toInt()
                    canvas.drawRoundRect(w * 0.08f, ry, w * 0.92f, ry + unit * 0.05f, 6f, 6f, paint)
                    for (col in 0..8) {
                        val fx = w * (0.12f + col * 0.095f)
                        paint.color = stepCols[(row + col) % stepCols.size]
                        canvas.drawCircle(fx, ry - 12f, unit * 0.028f, paint)
                        paint.color = 0x44FFFFFF
                        canvas.drawCircle(fx - 5f, ry - 16f, unit * 0.008f, paint)
                    }
                }
                // Sliced watermelon showcase corner
                paint.color = 0xFF15803D.toInt()
                canvas.drawArc(w * 0.74f, floorY - unit * 0.13f, w * 0.90f, floorY + 12f, 180f, 180f, true, paint)
                paint.color = 0xFFF43F5E.toInt()
                canvas.drawArc(w * 0.755f, floorY - unit * 0.115f, w * 0.885f, floorY + 10f, 180f, 180f, true, paint)
            }

            "SHOP_BAKERY_05" -> {
                ShopScenesRenderer.drawWallShelves(canvas, w * 0.06f, floorY - unit * 0.45f, w * 0.68f, floorY - unit * 0.06f, 3, 0xFF78350F.toInt())
                for (r in 0..2) {
                    val ry = floorY - unit * (0.11f + r * 0.12f)
                    for (c in 0..6) {
                        val bx = w * (0.10f + c * 0.085f)
                        paint.color = if ((r + c) % 2 == 0) 0xFFF59E0B.toInt() else 0xFFD97706.toInt()
                        canvas.drawRoundRect(bx, ry - 22f, bx + 30f, ry, 8f, 8f, paint)
                    }
                }
                // Cold drink fridge (right)
                paint.color = 0xFF0284C7.toInt()
                canvas.drawRoundRect(w * 0.73f, floorY - unit * 0.46f, w * 0.92f, floorY - 6f, 12f, 12f, paint)
                paint.color = 0xFFBAE6FD.toInt()
                canvas.drawRoundRect(w * 0.75f, floorY - unit * 0.43f, w * 0.90f, floorY - 22f, 8f, 8f, paint)
                ShopScenesRenderer.drawHangingBulb(canvas, w * 0.35f, 0f, floorY - unit * 0.49f, 0xFFFCD34D.toInt(), t)
            }

            "SHOP_CLOTHING_06" -> {
                // Garment rack rail with colorful hanging shirts, panjabi & three-piece
                strokePaint.color = 0xFFE2E8F0.toInt()
                strokePaint.strokeWidth = 5f
                canvas.drawLine(w * 0.06f, floorY - unit * 0.42f, w * 0.94f, floorY - unit * 0.42f, strokePaint)
                val clothCols = intArrayOf(0xFFEC4899.toInt(), 0xFF38BDF8.toInt(), 0xFFFACC15.toInt(), 0xFF34D399.toInt(), 0xFFA855F7.toInt(), 0xFFF97316.toInt())
                for (i in 0..8) {
                    val cx = w * (0.10f + i * 0.10f)
                    val sway = sin(t * 1.3f + i) * 3f
                    paint.color = clothCols[i % clothCols.size]
                    canvas.drawRoundRect(cx - 18f + sway, floorY - unit * 0.40f, cx + 18f + sway, floorY - unit * 0.21f, 8f, 8f, paint)
                }
                // Tall mirror frame
                paint.color = 0xFFFDE047.toInt()
                canvas.drawRoundRect(w * 0.80f, floorY - unit * 0.38f, w * 0.94f, floorY - 8f, 10f, 10f, paint)
                paint.color = 0xFFBAE6FD.toInt()
                canvas.drawRoundRect(w * 0.815f, floorY - unit * 0.36f, w * 0.925f, floorY - 16f, 6f, 6f, paint)
            }

            "SHOP_TAILOR_07" -> {
                // Fabric rolls neatly stacked on back shelf
                ShopScenesRenderer.drawWallShelves(canvas, w * 0.06f, floorY - unit * 0.46f, w * 0.94f, floorY - unit * 0.10f, 3, 0xFF334155.toInt())
                val rolls = intArrayOf(0xFFEF4444.toInt(), 0xFF3B82F6.toInt(), 0xFF10B981.toInt(), 0xFFF59E0B.toInt(), 0xFFA855F7.toInt())
                for (r in 0..2) {
                    val ry = floorY - unit * (0.15f + r * 0.115f)
                    for (c in 0..7) {
                        val rx = w * (0.10f + c * 0.105f)
                        paint.color = rolls[(r + c) % rolls.size]
                        canvas.drawRoundRect(rx, ry - 20f, rx + unit * 0.07f, ry, 10f, 10f, paint)
                    }
                }
            }

            "SHOP_FOOTWEAR_08" -> {
                ShopScenesRenderer.drawWallShelves(canvas, w * 0.06f, floorY - unit * 0.46f, w * 0.94f, floorY - unit * 0.06f, 4, 0xFF374151.toInt())
                val shoeCols = intArrayOf(0xFF78350F.toInt(), 0xFFEF4444.toInt(), 0xFF0F172A.toInt(), 0xFFF8FAFC.toInt(), 0xFF0284C7.toInt())
                for (r in 0..3) {
                    val ry = floorY - unit * (0.09f + r * 0.10f)
                    for (c in 0..6) {
                        val sx = w * (0.10f + c * 0.12f)
                        paint.color = shoeCols[(r + c) % shoeCols.size]
                        canvas.drawRoundRect(sx, ry - 15f, sx + 34f, ry, 7f, 7f, paint)
                        paint.color = 0xFFFFFFFF.toInt()
                        canvas.drawRect(sx, ry - 4f, sx + 34f, ry, paint)
                    }
                }
            }

            "SHOP_JEWELRY_09" -> {
                val isCosmetics = ShopScenesRenderer.isCosmeticsMode(subLower)
                ShopScenesRenderer.drawWallShelves(canvas, w * 0.08f, floorY - unit * 0.45f, w * 0.92f, floorY - unit * 0.08f, 3, if (isCosmetics) 0xFF831843.toInt() else 0xFF4C0519.toInt())
                for (r in 0..2) {
                    val ry = floorY - unit * (0.13f + r * 0.115f)
                    for (c in 0..6) {
                        val x = w * (0.13f + c * 0.11f)
                        if (isCosmetics) {
                            paint.color = if (c % 2 == 0) 0xFFF43F5E.toInt() else 0xFFFDE047.toInt()
                            canvas.drawRoundRect(x, ry - 28f, x + 16f, ry, 5f, 5f, paint)
                        } else {
                            // Velvet jewelry box + gold necklace arc
                            paint.color = 0xFF9F1239.toInt()
                            canvas.drawRoundRect(x - 14f, ry - 28f, x + 18f, ry, 6f, 6f, paint)
                            strokePaint.color = 0xFFFDE047.toInt()
                            strokePaint.strokeWidth = 3f
                            canvas.drawArc(x - 8f, ry - 22f, x + 12f, ry - 6f, 0f, 180f, false, strokePaint)
                        }
                    }
                }
            }

            "SHOP_MOBILE_10" -> {
                val repair = ShopScenesRenderer.isMobileRepairMode(subLower)
                ShopScenesRenderer.drawWallShelves(canvas, w * 0.06f, floorY - unit * 0.46f, w * 0.94f, floorY - unit * 0.08f, 3, 0xFF0F172A.toInt())
                if (repair) {
                    // Magnifying lamp + blue circuit board glow
                    strokePaint.color = 0xFF38BDF8.toInt()
                    strokePaint.strokeWidth = 5f
                    canvas.drawCircle(w * 0.72f, floorY - unit * 0.28f, unit * 0.07f, strokePaint)
                    paint.color = 0xFF10B981.toInt()
                    canvas.drawRoundRect(w * 0.22f, floorY - unit * 0.34f, w * 0.46f, floorY - unit * 0.20f, 10f, 10f, paint)
                } else {
                    for (c in 0..5) {
                        val px = w * (0.12f + c * 0.14f)
                        paint.color = 0xFF38BDF8.toInt()
                        canvas.drawRoundRect(px, floorY - unit * 0.36f, px + unit * 0.06f, floorY - unit * 0.20f, 8f, 8f, paint)
                        paint.color = 0xFF0F172A.toInt()
                        canvas.drawRoundRect(px + 4f, floorY - unit * 0.34f, px + unit * 0.06f - 4f, floorY - unit * 0.22f, 5f, 5f, paint)
                    }
                }
            }

            "SHOP_STATIONERY_11" -> {
                ShopScenesRenderer.drawWallShelves(canvas, w * 0.06f, floorY - unit * 0.45f, w * 0.60f, floorY - unit * 0.08f, 3, 0xFF134E4A.toInt())
                // Photocopier machine (right)
                paint.color = 0xFFE2E8F0.toInt()
                canvas.drawRoundRect(w * 0.66f, floorY - unit * 0.31f, w * 0.90f, floorY - 8f, 10f, 10f, paint)
                paint.color = 0xFF1E293B.toInt()
                canvas.drawRect(w * 0.68f, floorY - unit * 0.26f, w * 0.88f, floorY - unit * 0.22f, paint)
                // Animated green scan beam
                val beamX = w * (0.69f + 0.18f * (0.5f + 0.5f * sin(t * 3.5f)))
                paint.color = 0xFF22C55E.toInt()
                canvas.drawRect(beamX, floorY - unit * 0.26f, beamX + 8f, floorY - unit * 0.22f, paint)
            }

            "SHOP_ELECTRONICS_12" -> {
                // Wall-mounted glowing LED TV
                paint.color = 0xFF020617.toInt()
                canvas.drawRoundRect(w * 0.14f, floorY - unit * 0.46f, w * 0.56f, floorY - unit * 0.22f, 10f, 10f, paint)
                paint.shader = LinearGradient(w * 0.15f, floorY - unit * 0.45f, w * 0.55f, floorY - unit * 0.23f, 0xFF38BDF8.toInt(), 0xFF6366F1.toInt(), Shader.TileMode.CLAMP)
                canvas.drawRoundRect(w * 0.155f, floorY - unit * 0.445f, w * 0.545f, floorY - unit * 0.235f, 6f, 6f, paint)
                paint.shader = null
                // Floor Fridge & Washing Machine
                paint.color = 0xFFCBD5E1.toInt()
                canvas.drawRoundRect(w * 0.66f, floorY - unit * 0.44f, w * 0.82f, floorY - 6f, 10f, 10f, paint)
                canvas.drawRoundRect(w * 0.84f, floorY - unit * 0.24f, w * 0.95f, floorY - 6f, 8f, 8f, paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(w * 0.895f, floorY - unit * 0.13f, unit * 0.036f, paint)
                // Spinning ceiling fan
                val fanCx = w * 0.50f
                val fanCy = floorY - unit * 0.55f
                paint.color = 0xFFE2E8F0.toInt()
                val bladeLen = unit * 0.11f * cos(t * 9f)
                canvas.drawLine(fanCx - bladeLen, fanCy, fanCx + bladeLen, fanCy, strokePaint.apply { strokeWidth = 6f; color = 0xFFE2E8F0.toInt() })
                canvas.drawCircle(fanCx, fanCy, 8f, paint)
            }

            "SHOP_HOTEL_13" -> {
                // Menu board on wall
                paint.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(w * 0.12f, floorY - unit * 0.46f, w * 0.46f, floorY - unit * 0.22f, 10f, 10f, paint)
                paint.color = 0xFFFDE047.toInt()
                for (l in 0..3) {
                    canvas.drawRect(w * 0.16f, floorY - unit * (0.41f - l * 0.045f), w * 0.42f, floorY - unit * (0.40f - l * 0.045f), paint)
                }
                // Huge biryani degchi wrapped in iconic red cloth
                val dx = w * 0.72f
                paint.color = 0xFFB91C1C.toInt()
                canvas.drawOval(dx - unit * 0.13f, floorY - unit * 0.24f, dx + unit * 0.13f, floorY - 2f, paint)
                paint.color = 0xFFCBD5E1.toInt()
                canvas.drawOval(dx - unit * 0.10f, floorY - unit * 0.25f, dx + unit * 0.10f, floorY - unit * 0.19f, paint)
            }

            "SHOP_CAFE_14" -> {
                // Warm amber menu board + hanging pendant lamps
                paint.color = 0xFF1C1917.toInt()
                canvas.drawRoundRect(w * 0.20f, floorY - unit * 0.44f, w * 0.80f, floorY - unit * 0.26f, 12f, 12f, paint)
                strokePaint.color = 0xFFF59E0B.toInt()
                strokePaint.strokeWidth = 3f
                canvas.drawRoundRect(w * 0.20f, floorY - unit * 0.44f, w * 0.80f, floorY - unit * 0.26f, 12f, 12f, strokePaint)
                ShopScenesRenderer.drawHangingBulb(canvas, w * 0.26f, 0f, floorY - unit * 0.48f, 0xFFF59E0B.toInt(), t)
                ShopScenesRenderer.drawHangingBulb(canvas, w * 0.74f, 0f, floorY - unit * 0.48f, 0xFFF59E0B.toInt(), t)
            }

            "SHOP_SWEETS_15" -> {
                // Golden backdrop + shelves with clay curd pots (দইয়ের হাঁড়ি)
                ShopScenesRenderer.drawWallShelves(canvas, w * 0.08f, floorY - unit * 0.45f, w * 0.92f, floorY - unit * 0.10f, 3, 0xFF78350F.toInt())
                for (c in 0..5) {
                    val cx = w * (0.14f + c * 0.135f)
                    paint.color = 0xFFC2410C.toInt()
                    canvas.drawCircle(cx, floorY - unit * 0.34f, unit * 0.032f, paint)
                    paint.color = 0xFFFEF3C7.toInt()
                    canvas.drawOval(cx - unit * 0.025f, floorY - unit * 0.38f, cx + unit * 0.025f, floorY - unit * 0.35f, paint)
                }
            }
        }
    }

    fun drawForegroundCounter(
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
            "SHOP_GROCERY_01" -> {
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.08f, floorY - unit * 0.11f, w * 0.92f, floorY + unit * 0.07f, 0xFFB45309.toInt(), 0xFF78350F.toInt())
                // Digital scale + cash box on counter
                paint.color = 0xFFE2E8F0.toInt()
                canvas.drawRoundRect(w * 0.42f, floorY - unit * 0.14f, w * 0.56f, floorY - unit * 0.09f, 6f, 6f, paint)
                paint.color = 0xFF22C55E.toInt()
                canvas.drawRect(w * 0.45f, floorY - unit * 0.13f, w * 0.53f, floorY - unit * 0.11f, paint)
            }
            "SHOP_BAKERY_05", "SHOP_SWEETS_15" -> {
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.08f, floorY - unit * 0.12f, w * 0.92f, floorY + unit * 0.07f, 0xFFFDE68A.toInt(), 0xFFB45309.toInt(), glass = true)
                val trayCols = if (spec.sceneId == "SHOP_BAKERY_05") {
                    intArrayOf(0xFFF43F5E.toInt(), 0xFFFDE047.toInt(), 0xFFF97316.toInt(), 0xFFFFFFFF.toInt())
                } else {
                    intArrayOf(0xFFF8FAFC.toInt(), 0xFF92400E.toInt(), 0xFFF59E0B.toInt(), 0xFFFEF08A.toInt())
                }
                for (i in 0..5) {
                    val tx = w * (0.15f + i * 0.135f)
                    paint.color = trayCols[i % trayCols.size]
                    canvas.drawCircle(tx, floorY - unit * 0.03f, unit * 0.025f, paint)
                }
            }
            "SHOP_CLOTHING_06", "SHOP_JEWELRY_09", "SHOP_MOBILE_10" -> {
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.08f, floorY - unit * 0.11f, w * 0.92f, floorY + unit * 0.06f, 0xFFE0F2FE.toInt(), 0xFF0F172A.toInt(), glass = true)
            }
            "SHOP_TAILOR_07" -> {
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.10f, floorY - unit * 0.11f, w * 0.90f, floorY + unit * 0.06f, 0xFF92400E.toInt(), 0xFF451A03.toInt())
                // Sewing machine silhouette on right
                paint.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(w * 0.64f, floorY - unit * 0.21f, w * 0.82f, floorY - unit * 0.10f, 8f, 8f, paint)
            }
            "SHOP_CAFE_14" -> {
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.08f, floorY - unit * 0.11f, w * 0.92f, floorY + unit * 0.06f, 0xFF78350F.toInt(), 0xFF292524.toInt(), glass = true)
                // Espresso machine
                paint.color = 0xFFCBD5E1.toInt()
                canvas.drawRoundRect(w * 0.18f, floorY - unit * 0.24f, w * 0.34f, floorY - unit * 0.10f, 8f, 8f, paint)
            }
            "SHOP_HOTEL_13" -> {
                ShopScenesRenderer.draw3DCounter(canvas, w * 0.10f, floorY - unit * 0.08f, w * 0.90f, floorY + unit * 0.06f, 0xFFE2E8F0.toInt(), 0xFF475569.toInt())
            }
            else -> {
                // Lightweight floor rim accent for vegetable/fish/fruit/footwear/stationery/electronics
                paint.color = 0x22000000
                canvas.drawRect(0f, floorY + unit * 0.02f, w, floorY + unit * 0.04f, paint)
            }
        }
    }
}
