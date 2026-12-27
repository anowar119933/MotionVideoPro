package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.CharacterScene
import com.example.data.MovingPropType
import com.example.data.NewspaperTheme
import com.example.data.SceneBackdrop
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object BangladeshiCharacters {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val rect = RectF()

    fun drawBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        backdrop: SceneBackdrop,
        theme: NewspaperTheme,
        t: Float,
        beat: Float
    ) {
        when (backdrop) {
            SceneBackdrop.BANGLA_VILLAGE -> drawVillageBackdrop(canvas, w, h, t)
            SceneBackdrop.MODERN_OFFICE -> drawOfficeBackdrop(canvas, w, h, t, beat)
            SceneBackdrop.STREET_BAZAAR -> drawBazaarBackdrop(canvas, w, h, t)
            SceneBackdrop.WARM_CREAM -> drawEditorialBackdrop(canvas, w, h, t)
            SceneBackdrop.STUDIO_DARK -> drawStudioDarkBackdrop(canvas, w, h, theme, t, beat)
            SceneBackdrop.BANGLA_RIVER -> drawRiverBackdrop(canvas, w, h, t)
            SceneBackdrop.UNION_PARISHAD -> drawUnionParishadBackdrop(canvas, w, h, t)
            SceneBackdrop.SCHOOL_COLLEGE -> drawSchoolBackdrop(canvas, w, h, t)
            SceneBackdrop.CITY_SKYLINE -> drawCitySkylineBackdrop(canvas, w, h, t, beat)
            SceneBackdrop.MOSQUE_GROUNDS -> drawMosqueBackdrop(canvas, w, h, t)
            SceneBackdrop.SKY_CYAN_GRADIENT -> drawSkyCyanBackdrop(canvas, w, h, t, beat)
            SceneBackdrop.CALM_MINT_GRADIENT -> drawCalmMintBackdrop(canvas, w, h, t, beat)
            SceneBackdrop.POLITICAL_RALLY -> drawPoliticalRallyBackdrop(canvas, w, h, t, beat)
            SceneBackdrop.MARKET_SHOP -> drawMarketShopBackdrop(canvas, w, h, t)
            SceneBackdrop.HIGHWAY_BRIDGE -> drawHighwayBridgeBackdrop(canvas, w, h, t)
            else -> when {
                LocationScenePainter.handles(backdrop) -> LocationScenePainter.draw(canvas, w, h, backdrop, t, beat)
                NaturalSceneryPainter.handles(backdrop) -> NaturalSceneryPainter.draw(canvas, w, h, backdrop, t, beat)
                else -> drawSkyCyanBackdrop(canvas, w, h, t, beat)
            }
        }
    }

    private fun drawPoliticalRallyBackdrop(canvas: Canvas, w: Float, h: Float, t: Float, beat: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A8A.toInt(), 0xFF065F46.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        // Festive hanging flags & banners across sky
        val bannerColors = intArrayOf(0xFF006A4E.toInt(), 0xFFF42A41.toInt(), 0xFFFACC15.toInt(), 0xFF0EA5E9.toInt())
        for (i in 0..8) {
            val bx = i * (w / 8f)
            val sway = sin(t * 3.5f + i) * 5f
            paint.color = bannerColors[i % bannerColors.size]
            path.reset()
            path.moveTo(bx, h * 0.14f)
            path.lineTo(bx + w / 8f, h * 0.14f)
            path.lineTo(bx + w / 16f + sway, h * 0.21f)
            path.close()
            canvas.drawPath(path, paint)
        }
        // Stage / podium with speaker & festoons
        val stageY = h * 0.42f
        paint.color = 0xFF7F1D1D.toInt()
        canvas.drawRect(0f, stageY, w, h * 0.56f, paint)
        paint.color = 0xFFFACC15.toInt()
        canvas.drawRect(w * 0.12f, stageY - 12f, w * 0.88f, stageY + 6f, paint)
        // Animated cheering crowd silhouettes
        for (i in 0..11) {
            val cx = w * (i / 11f)
            val cheer = abs(sin(t * 6f + i * 0.9f)) * (10f + beat * 8f)
            paint.color = 0xFF020617.toInt()
            canvas.drawCircle(cx, h * 0.50f - cheer * 0.4f, min(w, h) * 0.025f, paint)
            canvas.drawRoundRect(RectF(cx - 14f, h * 0.51f - cheer * 0.4f, cx + 14f, h * 0.62f), 10f, 10f, paint)
        }
    }

    private fun drawMarketShopBackdrop(canvas: Canvas, w: Float, h: Float, t: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF38BDF8.toInt(), 0xFFFEF3C7.toInt(), 0xFF92400E.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        // Striped shop awnings row (Tea stall, Grocery, Supershop)
        val awningColors = intArrayOf(0xFFDC2626.toInt(), 0xFF0284C7.toInt(), 0xFF16A34A.toInt(), 0xFFF97316.toInt())
        val shopW = w / 4f
        for (i in 0..3) {
            val sx = i * shopW
            paint.color = 0xFFFEFCE8.toInt()
            canvas.drawRect(sx + 6f, h * 0.32f, sx + shopW - 6f, h * 0.50f, paint)
            paint.color = awningColors[i]
            canvas.drawRoundRect(RectF(sx + 2f, h * 0.28f, sx + shopW - 2f, h * 0.35f), 8f, 8f, paint)
            // Shop signboard glow
            paint.color = if ((i + (t * 2).toInt()) % 2 == 0) 0xFFFACC15.toInt() else 0xFFFFFFFF.toInt()
            canvas.drawRect(sx + 18f, h * 0.24f, sx + shopW - 18f, h * 0.275f, paint)
        }
        // Paved bazaar street
        paint.color = 0xFF334155.toInt()
        canvas.drawRect(0f, h * 0.50f, w, h, paint)
    }

    private fun drawHighwayBridgeBackdrop(canvas: Canvas, w: Float, h: Float, t: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFF475569.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        // Metro Rail viaduct & pillars
        paint.color = 0xFFCBD5E1.toInt()
        canvas.drawRect(0f, h * 0.31f, w, h * 0.35f, paint)
        for (i in 0..5) {
            val px = i * (w / 5f) + 20f
            canvas.drawRect(px, h * 0.35f, px + 22f, h * 0.52f, paint)
        }
        // Highway road + moving dashed lane dividers
        paint.color = 0xFF1E293B.toInt()
        canvas.drawRect(0f, h * 0.44f, w, h * 0.58f, paint)
        paint.color = 0xFFFACC15.toInt()
        val off = (t * 140f) % 90f
        var x = -90f + off
        while (x < w + 90f) {
            canvas.drawRect(x, h * 0.505f, x + 46f, h * 0.515f, paint)
            x += 90f
        }
    }

    private fun drawSkyCyanBackdrop(canvas: Canvas, w: Float, h: Float, t: Float, beat: Float) {
        paint.shader = LinearGradient(0f, 0f, w * 0.4f, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFF0284C7.toInt(), 0xFF082F49.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        // Flowing translucent cyan studio ribbons
        paint.color = Color.argb((42 + beat * 35).toInt().coerceAtMost(90), 103, 232, 249)
        path.reset()
        path.moveTo(0f, h * (0.28f + 0.03f * sin(t * 0.8f)))
        path.quadTo(w * 0.5f, h * (0.18f + 0.04f * cos(t * 0.6f)), w, h * (0.34f + 0.03f * sin(t * 0.7f)))
        path.lineTo(w, h * 0.52f)
        path.quadTo(w * 0.5f, h * 0.36f, 0f, h * 0.48f)
        path.close()
        canvas.drawPath(path, paint)
        drawSubtleDots(canvas, w, h, t * 0.7f, 0x1AFFFFFF)
    }

    private fun drawCalmMintBackdrop(canvas: Canvas, w: Float, h: Float, t: Float, beat: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFFECFDF5.toInt(), 0xFFA7F3D0.toInt(), 0xFF065F46.toInt()), floatArrayOf(0f, 0.58f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        paint.color = Color.argb((55 + beat * 28).toInt().coerceAtMost(100), 16, 185, 129)
        canvas.drawCircle(w * (0.2f + 0.05f * sin(t * 0.6f)), h * 0.22f, min(w, h) * 0.22f, paint)
        canvas.drawCircle(w * (0.82f + 0.04f * cos(t * 0.5f)), h * 0.38f, min(w, h) * 0.16f, paint)
        drawSubtleDots(canvas, w, h, t * 0.5f, 0x14064E3B)
    }

    private fun drawRiverBackdrop(canvas: Canvas, w: Float, h: Float, t: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h * 0.52f, intArrayOf(0xFF38BDF8.toInt(), 0xFFBAE6FD.toInt(), 0xFFFEF3C7.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h * 0.52f, paint)
        paint.shader = null
        val c1x = ((w * 0.18f + t * 14f) % (w + 180f)) - 90f
        paint.color = 0xAAFFFFFF.toInt()
        drawCloud(canvas, c1x, h * 0.15f, min(w, h) * 0.08f)
        // Far green riverbank
        paint.color = 0xFF15803D.toInt()
        path.reset()
        path.moveTo(0f, h * 0.45f)
        path.quadTo(w * 0.3f, h * 0.41f, w * 0.65f, h * 0.44f)
        path.quadTo(w * 0.85f, h * 0.42f, w, h * 0.45f)
        path.lineTo(w, h * 0.52f)
        path.lineTo(0f, h * 0.52f)
        path.close()
        canvas.drawPath(path, paint)
        // Shimmering river water
        paint.shader = LinearGradient(0f, h * 0.50f, 0f, h, intArrayOf(0xFF0284C7.toInt(), 0xFF0369A1.toInt(), 0xFF0C4A6E.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.50f, w, h, paint)
        paint.shader = null
        stroke.color = 0x44E0F2FE
        stroke.strokeWidth = 3f
        for (i in 0..7) {
            val ry = h * (0.54f + i * 0.055f)
            val off = (t * (18f + i * 3f)) % 80f
            var x = -80f + off
            while (x < w + 80f) {
                canvas.drawLine(x, ry, x + 42f, ry, stroke)
                x += 88f
            }
        }
    }

    private fun drawUnionParishadBackdrop(canvas: Canvas, w: Float, h: Float, t: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF38BDF8.toInt(), 0xFFE0F2FE.toInt(), 0xFFDCFCE7.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        // Civic lawn
        paint.color = 0xFF22C55E.toInt()
        canvas.drawRect(0f, h * 0.48f, w, h, paint)
        // Union Parishad brick & white building
        val bw = w * 0.72f
        val bh = h * 0.19f
        val bx = (w - bw) / 2f
        val by = h * 0.30f
        paint.color = 0xFFFEF3C7.toInt()
        canvas.drawRect(bx, by, bx + bw, by + bh, paint)
        // Roof parapet green accent
        paint.color = 0xFF065F46.toInt()
        canvas.drawRect(bx - 12f, by - 16f, bx + bw + 12f, by + 6f, paint)
        // Veranda pillars
        paint.color = 0xFFFFFFFF.toInt()
        for (i in 0..5) {
            val px = bx + 20f + i * ((bw - 40f) / 5f)
            canvas.drawRect(px - 6f, by + 26f, px + 6f, by + bh, paint)
        }
        // Doorway
        paint.color = 0xFF78350F.toInt()
        canvas.drawRect(w * 0.5f - 20f, by + bh * 0.42f, w * 0.5f + 20f, by + bh, paint)
        // Bangladesh Flag waving on pole
        val poleX = bx + bw * 0.88f
        stroke.color = 0xFF334155.toInt()
        stroke.strokeWidth = 5f
        canvas.drawLine(poleX, by - 16f, poleX, by - 96f, stroke)
        val wave = sin(t * 4f) * 4f
        paint.color = 0xFF006A4E.toInt()
        path.reset()
        path.moveTo(poleX, by - 94f)
        path.quadTo(poleX + 26f, by - 94f + wave, poleX + 52f, by - 92f - wave)
        path.lineTo(poleX + 52f, by - 62f - wave)
        path.quadTo(poleX + 26f, by - 62f + wave, poleX, by - 64f)
        path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFFF42A41.toInt()
        canvas.drawCircle(poleX + 24f, by - 78f + wave * 0.4f, 9f, paint)
    }

    private fun drawSchoolBackdrop(canvas: Canvas, w: Float, h: Float, t: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF60A5FA.toInt(), 0xFFDBEAFE.toInt(), 0xFFECFCCB.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        paint.color = 0xFF4ADE80.toInt()
        canvas.drawRect(0f, h * 0.47f, w, h, paint)
        // School building with clock gable
        val bx = w * 0.12f
        val bw = w * 0.76f
        val by = h * 0.30f
        val bh = h * 0.18f
        paint.color = 0xFFFDE68A.toInt()
        canvas.drawRect(bx, by, bx + bw, by + bh, paint)
        paint.color = 0xFFB91C1C.toInt()
        canvas.drawRect(bx - 8f, by - 12f, bx + bw + 8f, by + 6f, paint)
        // Center clock pediment
        paint.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(w * 0.5f, by - 6f, 22f, paint)
        stroke.color = 0xFF1E293B.toInt()
        stroke.strokeWidth = 3f
        canvas.drawCircle(w * 0.5f, by - 6f, 22f, stroke)
        canvas.drawLine(w * 0.5f, by - 6f, w * 0.5f, by - 18f, stroke)
        canvas.drawLine(w * 0.5f, by - 6f, w * 0.5f + 10f, by - 6f, stroke)
        // Classroom windows
        paint.color = 0xFF1E3A8A.toInt()
        for (i in 0..4) {
            val wx = bx + 28f + i * ((bw - 56f) / 4f) - 16f
            canvas.drawRect(wx, by + 26f, wx + 32f, by + 68f, paint)
        }
        drawPalmTree(canvas, w * 0.90f, h * 0.49f, min(w, h) * 0.22f, t)
    }

    private fun drawCitySkylineBackdrop(canvas: Canvas, w: Float, h: Float, t: Float, beat: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFF0C4A6E.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        // Glowing moon/city haze
        paint.shader = RadialGradient(w * 0.78f, h * 0.16f, min(w, h) * 0.26f, intArrayOf(0x5538BDF8, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(w * 0.78f, h * 0.16f, min(w, h) * 0.26f, paint)
        paint.shader = null
        // Silhouetted high-rises with twinkling windows
        val heights = floatArrayOf(0.22f, 0.31f, 0.19f, 0.36f, 0.26f, 0.33f, 0.24f, 0.29f)
        val bw = w / heights.size
        heights.forEachIndexed { i, hf ->
            val left = i * bw + 4f
            val top = h * (0.50f - hf)
            paint.color = if (i % 2 == 0) 0xFF1E293B.toInt() else 0xFF0F172A.toInt()
            canvas.drawRect(left, top, left + bw - 8f, h * 0.56f, paint)
            var wy = top + 16f
            while (wy < h * 0.48f) {
                paint.color = if (((wy.toInt() + i * 7 + (t * 2).toInt()) % 3) == 0) {
                    Color.argb((170 + beat * 70).toInt().coerceAtMost(255), 250, 204, 21)
                } else 0x3364748B
                canvas.drawRect(left + 10f, wy, left + bw - 18f, wy + 7f, paint)
                wy += 18f
            }
        }
        // Metro viaduct road deck
        paint.color = 0xFF334155.toInt()
        canvas.drawRect(0f, h * 0.48f, w, h * 0.52f, paint)
    }

    private fun drawMosqueBackdrop(canvas: Canvas, w: Float, h: Float, t: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF064E3B.toInt(), 0xFF065F46.toInt(), 0xFF022C22.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        // Glowing crescent moon
        paint.color = 0xFFFDE047.toInt()
        canvas.drawCircle(w * 0.78f, h * 0.16f, 28f, paint)
        paint.color = 0xFF064E3B.toInt()
        canvas.drawCircle(w * 0.78f + 10f, h * 0.16f - 6f, 24f, paint)
        // Twinkling stars
        for (i in 0..10) {
            val sx = w * ((i * 0.13f + 0.05f) % 0.92f)
            val sy = h * (0.08f + (i % 4) * 0.06f)
            val a = (120 + 110 * abs(sin(t * 2.1f + i))).toInt()
            paint.color = Color.argb(a, 254, 240, 138)
            canvas.drawCircle(sx, sy, 3.2f, paint)
        }
        // Mosque dome & minarets silhouette
        paint.color = 0xFF022C22.toInt()
        val cy = h * 0.45f
        canvas.drawCircle(w * 0.5f, cy, w * 0.18f, paint)
        canvas.drawRect(w * 0.24f, cy, w * 0.76f, h, paint)
        // Left & right minarets
        canvas.drawRect(w * 0.16f, h * 0.26f, w * 0.21f, h, paint)
        canvas.drawRect(w * 0.79f, h * 0.26f, w * 0.84f, h, paint)
        paint.color = 0xFFFDE047.toInt()
        canvas.drawCircle(w * 0.185f, h * 0.25f, 12f, paint)
        canvas.drawCircle(w * 0.815f, h * 0.25f, 12f, paint)
    }

    /**
     * Animated moving vehicles & motion props (airplane, car, motorcycle, boat, ambulance).
     */
    fun drawMovingProp(canvas: Canvas, w: Float, h: Float, prop: MovingPropType, t: Float, beat: Float) {
        if (prop == MovingPropType.NONE) return
        val speed = when (prop) {
            MovingPropType.AIRPLANE, MovingPropType.ROCKET -> 0.24f
            MovingPropType.HELICOPTER, MovingPropType.DRONE -> 0.18f
            MovingPropType.AMBULANCE, MovingPropType.FIRE_TRUCK, MovingPropType.POLICE_CAR -> 0.22f
            MovingPropType.MOTORCYCLE, MovingPropType.BUS_METRO, MovingPropType.TRAIN -> 0.21f
            MovingPropType.CAR, MovingPropType.CNG -> 0.17f
            MovingPropType.RICKSHAW, MovingPropType.BICYCLE, MovingPropType.TRACTOR -> 0.11f
            MovingPropType.BOAT, MovingPropType.SHIP_LAUNCH -> 0.09f
            MovingPropType.NONE -> 0f
        }
        val px = ((t * speed) % 1.32f - 0.16f) * w
        val py = when (prop) {
            MovingPropType.AIRPLANE, MovingPropType.HELICOPTER, MovingPropType.DRONE, MovingPropType.ROCKET ->
                h * 0.17f + sin(t * 2.4f) * 14f
            MovingPropType.BOAT, MovingPropType.SHIP_LAUNCH -> h * 0.54f + sin(t * 2.8f) * 6f
            MovingPropType.BUS_METRO, MovingPropType.TRAIN -> h * 0.30f + sin(t * 16f) * 1.2f
            else -> h * 0.455f + sin(t * 14f) * 1.5f
        }
        val s = min(w, h) * 0.095f
        canvas.save()
        canvas.translate(px, py)
        when (prop) {
            MovingPropType.AIRPLANE -> {
                // Contrail
                paint.color = 0x55FFFFFF
                canvas.drawRect(-s * 2.8f, -3f, -s * 0.6f, 3f, paint)
                paint.color = 0xFFF8FAFC.toInt()
                rect.set(-s * 0.9f, -s * 0.18f, s * 0.9f, s * 0.18f)
                canvas.drawRoundRect(rect, s * 0.2f, s * 0.2f, paint)
                paint.color = 0xFF0EA5E9.toInt()
                path.reset()
                path.moveTo(-s * 0.2f, 0f)
                path.lineTo(-s * 0.65f, -s * 0.65f)
                path.lineTo(s * 0.15f, 0f)
                path.close()
                canvas.drawPath(path, paint)
                path.reset()
                path.moveTo(-s * 0.78f, -s * 0.05f)
                path.lineTo(-s * 1.0f, -s * 0.42f)
                path.lineTo(-s * 0.55f, -s * 0.05f)
                path.close()
                canvas.drawPath(path, paint)
            }
            MovingPropType.BOAT -> {
                paint.color = 0xFF78350F.toInt()
                path.reset()
                path.moveTo(-s * 1.1f, 0f)
                path.lineTo(s * 1.1f, 0f)
                path.lineTo(s * 0.72f, s * 0.36f)
                path.lineTo(-s * 0.72f, s * 0.36f)
                path.close()
                canvas.drawPath(path, paint)
                paint.color = 0xFFF97316.toInt()
                path.reset()
                path.moveTo(-s * 0.12f, 0f)
                path.lineTo(-s * 0.12f, -s * 0.85f)
                path.lineTo(s * 0.55f, -s * 0.12f)
                path.close()
                canvas.drawPath(path, paint)
            }
            MovingPropType.AMBULANCE -> {
                paint.color = 0xFFFFFFFF.toInt()
                rect.set(-s * 0.95f, -s * 0.52f, s * 0.92f, s * 0.12f)
                canvas.drawRoundRect(rect, 12f, 12f, paint)
                paint.color = 0xFFEF4444.toInt()
                canvas.drawRect(-s * 0.25f, -s * 0.34f, s * 0.05f, -s * 0.04f, paint)
                canvas.drawRect(-s * 0.40f, -s * 0.24f, s * 0.20f, -s * 0.14f, paint)
                // Flashing red/blue siren
                val flashRed = sin(t * 18f) > 0f
                paint.color = if (flashRed) 0xFFEF4444.toInt() else 0xFF3B82F6.toInt()
                canvas.drawCircle(s * 0.18f, -s * 0.58f, s * (0.14f + beat * 0.06f), paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-s * 0.52f, s * 0.14f, s * 0.20f, paint)
                canvas.drawCircle(s * 0.52f, s * 0.14f, s * 0.20f, paint)
            }
            MovingPropType.CAR -> {
                paint.color = 0xFFF59E0B.toInt()
                rect.set(-s * 0.9f, -s * 0.28f, s * 0.9f, s * 0.10f)
                canvas.drawRoundRect(rect, 14f, 14f, paint)
                rect.set(-s * 0.52f, -s * 0.62f, s * 0.44f, -s * 0.22f)
                canvas.drawRoundRect(rect, 16f, 16f, paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-s * 0.50f, s * 0.14f, s * 0.20f, paint)
                canvas.drawCircle(s * 0.50f, s * 0.14f, s * 0.20f, paint)
            }
            MovingPropType.MOTORCYCLE, MovingPropType.BICYCLE -> {
                stroke.color = if (prop == MovingPropType.BICYCLE) 0xFF10B981.toInt() else 0xFFE11D48.toInt()
                stroke.strokeWidth = 7f
                canvas.drawLine(-s * 0.55f, s * 0.04f, s * 0.18f, -s * 0.28f, stroke)
                canvas.drawLine(s * 0.18f, -s * 0.28f, s * 0.58f, s * 0.06f, stroke)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-s * 0.58f, s * 0.12f, s * 0.22f, paint)
                canvas.drawCircle(s * 0.58f, s * 0.12f, s * 0.22f, paint)
            }
            MovingPropType.RICKSHAW -> {
                paint.color = 0xFF16A34A.toInt()
                canvas.drawRoundRect(RectF(-s * 0.72f, -s * 0.52f, s * 0.08f, s * 0.08f), 14f, 14f, paint)
                paint.color = 0xFFFACC15.toInt()
                canvas.drawRect(-s * 0.62f, -s * 0.36f, -s * 0.02f, -s * 0.20f, paint)
                stroke.color = 0xFFDC2626.toInt(); stroke.strokeWidth = 6f
                canvas.drawLine(s * 0.05f, -s * 0.05f, s * 0.62f, s * 0.08f, stroke)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-s * 0.45f, s * 0.18f, s * 0.22f, paint)
                canvas.drawCircle(s * 0.58f, s * 0.18f, s * 0.20f, paint)
            }
            MovingPropType.CNG -> {
                paint.color = 0xFF15803D.toInt()
                canvas.drawRoundRect(RectF(-s * 0.78f, -s * 0.50f, s * 0.68f, s * 0.10f), 20f, 20f, paint)
                paint.color = 0xFFFEF08A.toInt()
                canvas.drawRect(-s * 0.32f, -s * 0.38f, s * 0.38f, -s * 0.10f, paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-s * 0.45f, s * 0.16f, s * 0.18f, paint)
                canvas.drawCircle(s * 0.45f, s * 0.16f, s * 0.18f, paint)
            }
            MovingPropType.BUS_METRO, MovingPropType.TRAIN -> {
                paint.color = if (prop == MovingPropType.BUS_METRO) 0xFF006A4E.toInt() else 0xFF2563EB.toInt()
                canvas.drawRoundRect(RectF(-s * 1.45f, -s * 0.48f, s * 1.45f, s * 0.10f), 12f, 12f, paint)
                paint.color = 0xFFEF4444.toInt()
                canvas.drawRect(-s * 1.40f, -s * 0.14f, s * 1.40f, -s * 0.04f, paint)
                paint.color = 0xFFBAE6FD.toInt()
                for (wIdx in 0..4) {
                    val wx = -s * 1.25f + wIdx * s * 0.52f
                    canvas.drawRoundRect(RectF(wx, -s * 0.38f, wx + s * 0.38f, -s * 0.18f), 4f, 4f, paint)
                }
            }
            MovingPropType.HELICOPTER, MovingPropType.DRONE -> {
                paint.color = if (prop == MovingPropType.DRONE) 0xFF0F172A.toInt() else 0xFF0284C7.toInt()
                canvas.drawRoundRect(RectF(-s * 0.58f, -s * 0.24f, s * 0.62f, s * 0.20f), 18f, 18f, paint)
                val bladeW = s * (0.4f + 0.9f * abs(sin(t * 28f)))
                stroke.color = 0xFFFFFFFF.toInt(); stroke.strokeWidth = 5f
                canvas.drawLine(-bladeW, -s * 0.38f, bladeW, -s * 0.38f, stroke)
            }
            MovingPropType.ROCKET -> {
                paint.color = 0xFFF97316.toInt()
                canvas.drawCircle(-s * 0.85f, 0f, s * (0.18f + 0.08f * sin(t * 24f)), paint)
                paint.color = 0xFFFFFFFF.toInt()
                canvas.drawRoundRect(RectF(-s * 0.72f, -s * 0.20f, s * 0.68f, s * 0.20f), 18f, 18f, paint)
                paint.color = 0xFFDC2626.toInt()
                path.reset(); path.moveTo(s * 0.60f, -s * 0.20f); path.lineTo(s * 1.05f, 0f); path.lineTo(s * 0.60f, s * 0.20f); path.close()
                canvas.drawPath(path, paint)
            }
            MovingPropType.SHIP_LAUNCH -> {
                paint.color = 0xFFF8FAFC.toInt()
                canvas.drawRect(-s * 1.15f, -s * 0.42f, s * 1.15f, s * 0.02f, paint)
                paint.color = 0xFF1E3A8A.toInt()
                canvas.drawRect(-s * 1.25f, 0f, s * 1.25f, s * 0.28f, paint)
            }
            MovingPropType.TRACTOR -> {
                paint.color = 0xFF16A34A.toInt()
                canvas.drawRoundRect(RectF(-s * 0.65f, -s * 0.42f, s * 0.62f, s * 0.08f), 10f, 10f, paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-s * 0.36f, s * 0.14f, s * 0.28f, paint)
                canvas.drawCircle(s * 0.42f, s * 0.20f, s * 0.18f, paint)
            }
            MovingPropType.FIRE_TRUCK, MovingPropType.POLICE_CAR -> {
                val body = if (prop == MovingPropType.FIRE_TRUCK) 0xFFDC2626.toInt() else 0xFF1D4ED8.toInt()
                paint.color = body
                canvas.drawRoundRect(RectF(-s * 0.95f, -s * 0.48f, s * 0.92f, s * 0.10f), 12f, 12f, paint)
                paint.color = if (sin(t * 18f) > 0f) 0xFFEF4444.toInt() else 0xFF38BDF8.toInt()
                canvas.drawCircle(0f, -s * 0.56f, s * (0.14f + beat * 0.06f), paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-s * 0.52f, s * 0.14f, s * 0.20f, paint)
                canvas.drawCircle(s * 0.52f, s * 0.14f, s * 0.20f, paint)
            }
            MovingPropType.NONE -> {}
        }
        canvas.restore()
    }

    private fun drawStudioDarkBackdrop(canvas: Canvas, w: Float, h: Float, theme: NewspaperTheme, t: Float, beat: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(theme.bgTopHex, theme.bgBottomHex), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)

        val driftX = w * (0.5f + 0.14f * sin(t * 0.42f))
        val driftY = h * (0.34f + 0.06f * cos(t * 0.34f))
        val aR = Color.red(theme.accentPrimaryHex)
        val aG = Color.green(theme.accentPrimaryHex)
        val aB = Color.blue(theme.accentPrimaryHex)
        paint.shader = RadialGradient(
            driftX, driftY, min(w, h) * (0.76f + beat * 0.12f),
            intArrayOf(Color.argb((44 + beat * 35).toInt().coerceAtMost(95), aR, aG, aB), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        drawSubtleDots(canvas, w, h, t, 0x15FFFFFF)
    }

    private fun drawEditorialBackdrop(canvas: Canvas, w: Float, h: Float, t: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFFF6EFE0.toInt(), 0xFFE6DCC8.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        // Subtle vertical column rules
        stroke.color = 0x14000000
        stroke.strokeWidth = 2f
        val cols = 4
        for (i in 1 until cols) {
            val x = w * (i.toFloat() / cols)
            canvas.drawLine(x, 0f, x, h, stroke)
        }
        drawSubtleDots(canvas, w, h, t * 0.5f, 0x0C000000)
    }

    private fun drawOfficeBackdrop(canvas: Canvas, w: Float, h: Float, t: Float, beat: Float) {
        // Sleek teal-navy modern studio wall
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF0E2942.toInt(), 0xFF081421.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)

        // Subtle glowing window pane
        val winW = w * 0.42f
        val winH = h * 0.30f
        val winX = w * 0.08f
        val winY = h * 0.14f
        paint.shader = LinearGradient(winX, winY, winX, winY + winH, intArrayOf(0x3867E8F9, 0x140E7490), null, Shader.TileMode.CLAMP)
        rect.set(winX, winY, winX + winW, winY + winH)
        canvas.drawRoundRect(rect, 18f, 18f, paint)
        paint.shader = null
        stroke.color = 0x4438BDF8
        stroke.strokeWidth = 3f
        canvas.drawRoundRect(rect, 18f, 18f, stroke)
        canvas.drawLine(winX + winW * 0.5f, winY, winX + winW * 0.5f, winY + winH, stroke)

        // Ambient ceiling rim glow synced gently to beat
        paint.shader = RadialGradient(
            w * (0.55f + 0.08f * sin(t * 0.5f)), h * 0.24f, min(w, h) * 0.7f,
            intArrayOf(Color.argb((42 + beat * 30).toInt(), 34, 211, 238), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // Subtle office plant silhouette on far right
        paint.color = 0x4410B981
        val px = w * 0.89f
        val py = h * 0.44f
        for (i in -2..2) {
            canvas.save()
            canvas.translate(px, py)
            canvas.rotate(i * 18f + sin(t * 1.4f + i) * 3f)
            rect.set(-14f, -95f, 14f, 0f)
            canvas.drawOval(rect, paint)
            canvas.restore()
        }
        drawSubtleDots(canvas, w, h, t * 0.6f, 0x10FFFFFF)
    }

    private fun drawVillageBackdrop(canvas: Canvas, w: Float, h: Float, t: Float) {
        // Warm golden Bangladeshi morning sky
        paint.shader = LinearGradient(
            0f, 0f, 0f, h * 0.56f,
            intArrayOf(0xFF1D4E78.toInt(), 0xFF3B8EA5.toInt(), 0xFFFDE68A.toInt()),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // Soft glowing sun
        val sunX = w * 0.78f
        val sunY = h * 0.20f
        paint.shader = RadialGradient(sunX, sunY, min(w, h) * 0.24f, intArrayOf(0xEEFEF08A.toInt(), 0x44F59E0B, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(sunX, sunY, min(w, h) * 0.24f, paint)
        paint.shader = null
        paint.color = 0xFFFFFBEB.toInt()
        canvas.drawCircle(sunX, sunY, min(w, h) * 0.065f, paint)

        // Drifting soft clouds
        paint.color = 0x88FFFFFF.toInt()
        val c1x = ((w * 0.22f + t * 10f) % (w + 180f)) - 90f
        drawCloud(canvas, c1x, h * 0.16f, min(w, h) * 0.085f)
        val c2x = ((w * 0.64f + t * 7f) % (w + 180f)) - 90f
        drawCloud(canvas, c2x, h * 0.12f, min(w, h) * 0.065f)

        // Layered green paddy fields & hills
        paint.color = 0xFF2D6A4F.toInt()
        path.reset()
        path.moveTo(0f, h * 0.44f)
        path.quadTo(w * 0.35f, h * 0.38f, w * 0.68f, h * 0.43f)
        path.quadTo(w * 0.88f, h * 0.45f, w, h * 0.41f)
        path.lineTo(w, h)
        path.lineTo(0f, h)
        path.close()
        canvas.drawPath(path, paint)

        paint.shader = LinearGradient(0f, h * 0.46f, 0f, h, intArrayOf(0xFF40916C.toInt(), 0xFF1B4332.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.47f, w, h, paint)
        paint.shader = null

        // Classic tin-shed Bangla village hut silhouette
        val hutX = w * 0.14f
        val hutY = h * 0.405f
        val hutS = min(w, h) * 0.09f
        paint.color = 0xFF5C3D2E.toInt()
        rect.set(hutX - hutS, hutY, hutX + hutS, hutY + hutS * 0.72f)
        canvas.drawRect(rect, paint)
        paint.color = 0xFF94A3B8.toInt()
        path.reset()
        path.moveTo(hutX - hutS * 1.25f, hutY + hutS * 0.08f)
        path.lineTo(hutX, hutY - hutS * 0.56f)
        path.lineTo(hutX + hutS * 1.25f, hutY + hutS * 0.08f)
        path.close()
        canvas.drawPath(path, paint)

        // Coconut palm tree silhouette swaying gently on right
        drawPalmTree(canvas, w * 0.90f, h * 0.48f, min(w, h) * 0.24f, t)
    }

    private fun drawBazaarBackdrop(canvas: Canvas, w: Float, h: Float, t: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF2B213A.toInt(), 0xFF14111D.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // Striped bazaar awning across top
        val stripeCount = 12
        val stripeW = w / stripeCount
        val awH = h * 0.085f
        for (i in 0 until stripeCount) {
            paint.color = if (i % 2 == 0) 0xFFD97706.toInt() else 0xFFFFF7ED.toInt()
            canvas.drawRect(i * stripeW, 0f, (i + 1) * stripeW, awH, paint)
            canvas.drawArc(
                RectF(i * stripeW, awH - 14f, (i + 1) * stripeW, awH + 14f),
                0f, 180f, false, paint
            )
        }

        // Warm hanging street lanterns bokeh
        for (i in 0 until 5) {
            val lx = w * (0.14f + i * 0.18f)
            val ly = h * (0.19f + 0.03f * sin(t * 1.3f + i))
            paint.shader = RadialGradient(lx, ly, min(w, h) * 0.11f, intArrayOf(0x66FDE047, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
            canvas.drawCircle(lx, ly, min(w, h) * 0.11f, paint)
            paint.shader = null
            paint.color = 0xFFFEF08A.toInt()
            canvas.drawCircle(lx, ly, 7f, paint)
        }

        // Distant street skyline
        paint.color = 0xFF1F1B2E.toInt()
        canvas.drawRect(0f, h * 0.44f, w, h, paint)
    }

    private fun drawCloud(canvas: Canvas, x: Float, y: Float, r: Float) {
        canvas.drawCircle(x, y, r * 0.55f, paint)
        canvas.drawCircle(x + r * 0.45f, y - r * 0.15f, r * 0.48f, paint)
        canvas.drawCircle(x + r * 0.9f, y, r * 0.42f, paint)
    }

    private fun drawPalmTree(canvas: Canvas, baseX: Float, baseY: Float, height: Float, t: Float) {
        val sway = sin(t * 1.2f) * 6f
        val topX = baseX - height * 0.22f + sway
        val topY = baseY - height
        stroke.color = 0xFF2D1E17.toInt()
        stroke.strokeWidth = height * 0.075f
        stroke.strokeCap = Paint.Cap.ROUND
        path.reset()
        path.moveTo(baseX, baseY)
        path.quadTo(baseX - height * 0.06f, baseY - height * 0.55f, topX, topY)
        canvas.drawPath(path, stroke)

        paint.color = 0xFF1B4332.toInt()
        for (i in 0 until 6) {
            val angle = Math.toRadians(i * 60.0 + sin(t + i) * 4.0)
            val ex = topX + (cos(angle) * height * 0.34f).toFloat()
            val ey = topY + (sin(angle) * height * 0.22f).toFloat() + height * 0.07f
            stroke.color = 0xFF1B4332.toInt()
            stroke.strokeWidth = height * 0.05f
            path.reset()
            path.moveTo(topX, topY)
            path.quadTo((topX + ex) / 2f, topY - height * 0.1f, ex, ey)
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawSubtleDots(canvas: Canvas, w: Float, h: Float, t: Float, color: Int) {
        paint.color = color
        val step = min(w, h) / 14f
        val ox = (t * 7f) % step
        val oy = (t * 4f) % step
        var y = -step + oy
        while (y < h + step) {
            var x = -step + ox
            while (x < w + step) {
                canvas.drawCircle(x, y, 2f, paint)
                x += step
            }
            y += step
        }
    }

    /**
     * ALWAYS draws a FULL-BODY (head-to-toe with arms, hands, props, legs & feet) character!
     */
    fun drawCharacter(
        canvas: Canvas,
        scene: CharacterScene,
        cx: Float,
        cy: Float,
        size: Float,
        t: Float,
        beat: Float,
        expression: CharacterExpression = CharacterExpression.EXPLAINING,
        isWalking: Boolean = false,
        roleId: String = "",
        facingLeft: Boolean = false,
        pose: CharacterPose = if (isWalking) CharacterPose.WALKING else CharacterPose.STANDING,
        isSpeaking: Boolean = true,
        onPhoneCall: Boolean = false,
        heldPropKey: String = ""
    ) {
        val spec = if (roleId.isNotBlank()) {
            FullBodyCharacterRig.findById(roleId)
        } else {
            FullBodyCharacterRig.defaultRoleForScene(scene)
        }
        canvas.save()
        if (facingLeft) {
            canvas.scale(-1f, 1f, cx, cy)
        }
        FullBodyCharacterRig.drawFullBody(
            canvas = canvas,
            spec = spec,
            cx = cx,
            cy = cy,
            totalHeight = size,
            t = t,
            beat = beat,
            expression = expression,
            isWalking = isWalking || pose == CharacterPose.WALKING,
            isSpeaking = isSpeaking,
            pose = pose,
            onPhoneCall = onPhoneCall,
            heldPropKey = heldPropKey
        )
        canvas.restore()
    }

    private fun drawPoliticianLeader(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        val skin = 0xFFD4956A.toInt()
        // Waving right arm
        canvas.save()
        canvas.rotate(14f + sin(t * 4.5f) * 12f, s * 0.25f, s * 0.14f)
        paint.color = 0xFFFFFFFF.toInt()
        rect.set(s * 0.22f, s * 0.04f, s * 0.42f, s * 0.34f)
        canvas.drawRoundRect(rect, s * 0.08f, s * 0.08f, paint)
        paint.color = skin
        canvas.drawCircle(s * 0.34f, s * 0.02f, s * 0.075f, paint)
        canvas.restore()
        // White Panjabi + Classic Black Mujib/Leader Vest
        paint.color = 0xFFF8FAFC.toInt()
        path.reset()
        path.moveTo(-s * 0.36f, s * 0.46f); path.quadTo(-s * 0.32f, s * 0.10f, 0f, s * 0.08f)
        path.quadTo(s * 0.32f, s * 0.10f, s * 0.36f, s * 0.46f); path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFF0F172A.toInt()
        rect.set(-s * 0.27f, s * 0.11f, s * 0.27f, s * 0.46f)
        canvas.drawRoundRect(rect, s * 0.04f, s * 0.04f, paint)
        paint.color = 0xFFF8FAFC.toInt()
        path.reset(); path.moveTo(-s * 0.11f, s * 0.10f); path.lineTo(s * 0.11f, s * 0.10f); path.lineTo(0f, s * 0.34f); path.close()
        canvas.drawPath(path, paint)
        // Gold pocket pin
        paint.color = 0xFFFACC15.toInt()
        canvas.drawCircle(s * 0.14f, s * 0.23f, s * 0.022f, paint)
        drawHeadWithHair(canvas, s, skin, 0xFF1E293B.toInt(), blink, talk, glasses = true, beard = false)
    }

    private fun drawDoctor(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        val skin = 0xFFE0A780.toInt()
        // Pointing hand toward card
        canvas.save()
        canvas.rotate(-14f + sin(t * 3.8f) * 9f, -s * 0.25f, s * 0.16f)
        paint.color = 0xFFFFFFFF.toInt()
        rect.set(-s * 0.42f, s * 0.05f, -s * 0.22f, s * 0.33f)
        canvas.drawRoundRect(rect, s * 0.08f, s * 0.08f, paint)
        paint.color = skin
        canvas.drawCircle(-s * 0.34f, s * 0.02f, s * 0.07f, paint)
        canvas.restore()
        // White Lab Coat + Teal Scrubs
        paint.color = 0xFFFFFFFF.toInt()
        path.reset()
        path.moveTo(-s * 0.35f, s * 0.46f); path.quadTo(-s * 0.31f, s * 0.09f, 0f, s * 0.08f)
        path.quadTo(s * 0.31f, s * 0.09f, s * 0.35f, s * 0.46f); path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFF0D9488.toInt()
        path.reset(); path.moveTo(-s * 0.12f, s * 0.09f); path.lineTo(s * 0.12f, s * 0.09f); path.lineTo(0f, s * 0.44f); path.close()
        canvas.drawPath(path, paint)
        // Stethoscope around neck
        stroke.color = 0xFF1E293B.toInt(); stroke.strokeWidth = s * 0.026f
        path.reset(); path.moveTo(-s * 0.12f, s * 0.10f); path.quadTo(-s * 0.18f, s * 0.29f, -s * 0.08f, s * 0.30f)
        canvas.drawPath(path, stroke)
        paint.color = 0xFF94A3B8.toInt(); canvas.drawCircle(-s * 0.08f, s * 0.31f, s * 0.036f, paint)
        // Red medical cross pocket badge
        paint.color = 0xFFEF4444.toInt()
        canvas.drawRect(s * 0.12f, s * 0.22f, s * 0.22f, s * 0.25f, paint)
        canvas.drawRect(s * 0.155f, s * 0.185f, s * 0.185f, s * 0.285f, paint)
        drawHeadWithHair(canvas, s, skin, 0xFF0F172A.toInt(), blink, talk, glasses = true, beard = false)
    }

    private fun drawTeacher(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        val skin = 0xFFD99B72.toInt()
        // Holding book/pointer
        canvas.save()
        canvas.rotate(10f + sin(t * 3.2f) * 8f, s * 0.24f, s * 0.15f)
        paint.color = 0xFF334155.toInt()
        rect.set(s * 0.20f, s * 0.05f, s * 0.38f, s * 0.34f)
        canvas.drawRoundRect(rect, s * 0.07f, s * 0.07f, paint)
        paint.color = 0xFFFACC15.toInt()
        rect.set(s * 0.26f, -s * 0.14f, s * 0.38f, s * 0.06f)
        canvas.drawRoundRect(rect, 6f, 6f, paint)
        canvas.restore()
        // Academic blazer & tie
        paint.color = 0xFF475569.toInt()
        path.reset()
        path.moveTo(-s * 0.34f, s * 0.46f); path.quadTo(-s * 0.30f, s * 0.09f, 0f, s * 0.08f)
        path.quadTo(s * 0.30f, s * 0.09f, s * 0.34f, s * 0.46f); path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFFFFFFFF.toInt()
        path.reset(); path.moveTo(-s * 0.11f, s * 0.09f); path.lineTo(s * 0.11f, s * 0.09f); path.lineTo(0f, s * 0.38f); path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFF991B1B.toInt()
        canvas.drawRect(-s * 0.025f, s * 0.12f, s * 0.025f, s * 0.36f, paint)
        drawHeadWithHair(canvas, s, skin, 0xFF1E293B.toInt(), blink, talk, glasses = true, beard = true)
    }

    private fun drawBusinessman(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        val skin = 0xFFD99B72.toInt()
        canvas.save()
        canvas.rotate(-12f + sin(t * 4f) * 10f, -s * 0.25f, s * 0.16f)
        paint.color = 0xFF1E3A8A.toInt()
        rect.set(-s * 0.42f, s * 0.06f, -s * 0.22f, s * 0.33f)
        canvas.drawRoundRect(rect, s * 0.08f, s * 0.08f, paint)
        paint.color = skin; canvas.drawCircle(-s * 0.34f, s * 0.02f, s * 0.07f, paint)
        canvas.restore()
        // Sharp Navy Business Suit + Gold Tie
        paint.color = 0xFF1E3A8A.toInt()
        path.reset()
        path.moveTo(-s * 0.35f, s * 0.46f); path.quadTo(-s * 0.32f, s * 0.09f, 0f, s * 0.08f)
        path.quadTo(s * 0.32f, s * 0.09f, s * 0.35f, s * 0.46f); path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFFFFFFFF.toInt()
        path.reset(); path.moveTo(-s * 0.12f, s * 0.09f); path.lineTo(s * 0.12f, s * 0.09f); path.lineTo(0f, s * 0.40f); path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFFF59E0B.toInt()
        path.reset(); path.moveTo(-s * 0.03f, s * 0.12f); path.lineTo(s * 0.03f, s * 0.12f); path.lineTo(s * 0.045f, s * 0.34f); path.lineTo(0f, s * 0.40f); path.lineTo(-s * 0.045f, s * 0.34f); path.close()
        canvas.drawPath(path, paint)
        drawHeadWithHair(canvas, s, skin, 0xFF0F172A.toInt(), blink, talk, glasses = false, beard = false)
    }

    private fun drawStudentYouth(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        val skin = 0xFFE0A780.toInt()
        // Backpack straps behind hoodie
        paint.color = 0xFFEA580C.toInt()
        rect.set(-s * 0.28f, s * 0.11f, -s * 0.18f, s * 0.44f); canvas.drawRoundRect(rect, 8f, 8f, paint)
        rect.set(s * 0.18f, s * 0.11f, s * 0.28f, s * 0.44f); canvas.drawRoundRect(rect, 8f, 8f, paint)
        // Bright Emerald Student Hoodie
        paint.color = 0xFF059669.toInt()
        path.reset()
        path.moveTo(-s * 0.32f, s * 0.46f); path.quadTo(-s * 0.29f, s * 0.09f, 0f, s * 0.08f)
        path.quadTo(s * 0.29f, s * 0.09f, s * 0.32f, s * 0.46f); path.close()
        canvas.drawPath(path, paint)
        // Graduation / youth waving hand
        canvas.save()
        canvas.rotate(14f + sin(t * 4.5f) * 11f, s * 0.24f, s * 0.16f)
        paint.color = 0xFF059669.toInt()
        rect.set(s * 0.20f, s * 0.06f, s * 0.38f, s * 0.31f); canvas.drawRoundRect(rect, s * 0.07f, s * 0.07f, paint)
        paint.color = skin; canvas.drawCircle(s * 0.31f, s * 0.03f, s * 0.068f, paint)
        canvas.restore()
        drawHeadWithHair(canvas, s * 0.96f, skin, 0xFF1E293B.toInt(), blink, talk, glasses = false, beard = false)
    }

    private fun drawFarmerVillager(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        val skin = 0xFFC68658.toInt()
        // Green lungi/kurta + red gamcha
        paint.color = 0xFF15803D.toInt()
        path.reset()
        path.moveTo(-s * 0.35f, s * 0.46f); path.quadTo(-s * 0.30f, s * 0.10f, 0f, s * 0.08f)
        path.quadTo(s * 0.30f, s * 0.10f, s * 0.35f, s * 0.46f); path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFFDC2626.toInt()
        rect.set(-s * 0.28f, s * 0.08f, -s * 0.09f, s * 0.44f); canvas.drawRoundRect(rect, 10f, 10f, paint)
        // Friendly waving hand
        canvas.save()
        canvas.rotate(-12f + sin(t * 3.5f) * 8f, -s * 0.25f, s * 0.16f)
        paint.color = skin; canvas.drawCircle(-s * 0.34f, s * 0.04f, s * 0.07f, paint)
        canvas.restore()
        drawHeadWithHair(canvas, s, skin, 0xFF1F2937.toInt(), blink, talk, glasses = false, beard = false)
        // Traditional bamboo Mathal sun hat
        paint.color = 0xFFD97706.toInt()
        path.reset()
        path.moveTo(-s * 0.33f, -s * 0.28f); path.lineTo(0f, -s * 0.50f); path.lineTo(s * 0.33f, -s * 0.28f); path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawPoliceOfficer(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        val skin = 0xFFD4936A.toInt()
        // Salute / pointing hand
        canvas.save()
        canvas.rotate(-16f + sin(t * 3.5f) * 6f, -s * 0.24f, s * 0.14f)
        paint.color = 0xFF0C4A6E.toInt()
        rect.set(-s * 0.40f, s * 0.02f, -s * 0.20f, s * 0.30f); canvas.drawRoundRect(rect, s * 0.07f, s * 0.07f, paint)
        paint.color = skin; canvas.drawCircle(-s * 0.32f, 0f, s * 0.068f, paint)
        canvas.restore()
        // Crisp Navy Uniform + Gold Epaulettes + Badge
        paint.color = 0xFF0C4A6E.toInt()
        path.reset()
        path.moveTo(-s * 0.35f, s * 0.46f); path.quadTo(-s * 0.32f, s * 0.09f, 0f, s * 0.08f)
        path.quadTo(s * 0.32f, s * 0.09f, s * 0.35f, s * 0.46f); path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFFFACC15.toInt()
        rect.set(-s * 0.28f, s * 0.09f, -s * 0.14f, s * 0.14f); canvas.drawRoundRect(rect, 6f, 6f, paint)
        rect.set(s * 0.14f, s * 0.09f, s * 0.28f, s * 0.14f); canvas.drawRoundRect(rect, 6f, 6f, paint)
        canvas.drawCircle(s * 0.14f, s * 0.24f, s * 0.036f, paint)
        drawHeadWithHair(canvas, s, skin, 0xFF0F172A.toInt(), blink, talk, glasses = false, beard = false)
        // Official Peaked Cap
        paint.color = 0xFF0C4A6E.toInt()
        rect.set(-s * 0.22f, -s * 0.46f, s * 0.22f, -s * 0.30f); canvas.drawRoundRect(rect, 12f, 12f, paint)
        paint.color = 0xFF020617.toInt()
        rect.set(-s * 0.20f, -s * 0.32f, s * 0.20f, -s * 0.27f); canvas.drawRoundRect(rect, 6f, 6f, paint)
        paint.color = 0xFFFACC15.toInt(); canvas.drawCircle(0f, -s * 0.39f, s * 0.032f, paint)
    }

    private fun drawBoyGirlDuo(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        canvas.save()
        canvas.translate(-s * 0.22f, s * 0.04f + sin(t * 3.5f) * s * 0.015f)
        drawCheckShirtPerson(canvas, s * 0.72f, 0xFF0284C7.toInt(), 0xFFBAE6FD.toInt(), 0xFFE0A780.toInt(), blink, talk, hasGamcha = false)
        canvas.restore()
        canvas.save()
        canvas.translate(s * 0.22f, s * 0.06f)
        drawCheckShirtPerson(canvas, s * 0.70f, 0xFFDB2777.toInt(), 0xFFFBCFE8.toInt(), 0xFFE5AE88.toInt(), blink, talk * 0.6f, hasGamcha = false)
        canvas.restore()
    }

    private fun drawFatherMotherDuo(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        canvas.save()
        canvas.translate(-s * 0.22f, s * 0.02f)
        drawPanjabiTupiMan(canvas, s * 0.74f, t, blink, talk)
        canvas.restore()
        canvas.save()
        canvas.translate(s * 0.22f, s * 0.04f)
        drawElderlySareeWoman(canvas, s * 0.72f, t, blink, talk * 0.5f)
        canvas.restore()
    }

    private fun drawHeadWithHair(
        canvas: Canvas, s: Float, skin: Int, hairColor: Int,
        blink: Boolean, talk: Float, glasses: Boolean, beard: Boolean
    ) {
        paint.color = 0xFFC5875E.toInt()
        rect.set(-s * 0.075f, -s * 0.02f, s * 0.075f, s * 0.12f)
        canvas.drawRoundRect(rect, s * 0.04f, s * 0.04f, paint)
        paint.color = skin
        canvas.drawCircle(-s * 0.19f, -s * 0.17f, s * 0.044f, paint)
        canvas.drawCircle(s * 0.19f, -s * 0.17f, s * 0.044f, paint)
        rect.set(-s * 0.19f, -s * 0.38f, s * 0.19f, s * 0.02f)
        canvas.drawRoundRect(rect, s * 0.19f, s * 0.21f, paint)
        paint.color = hairColor
        path.reset()
        path.moveTo(-s * 0.20f, -s * 0.20f); path.quadTo(-s * 0.22f, -s * 0.44f, 0f, -s * 0.44f)
        path.quadTo(s * 0.22f, -s * 0.44f, s * 0.20f, -s * 0.20f); path.quadTo(s * 0.14f, -s * 0.31f, 0f, -s * 0.30f)
        path.quadTo(-s * 0.14f, -s * 0.32f, -s * 0.20f, -s * 0.20f); path.close()
        canvas.drawPath(path, paint)
        drawFace(canvas, 0f, -s * 0.17f, s, blink, talk, glasses = glasses, beard = beard)
    }

    private var activeExpression: CharacterExpression = CharacterExpression.EXPLAINING

    private fun drawExplainerMan(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        val skin = 0xFFD99B72.toInt()
        val shirt = 0xFF0EA5E9.toInt()
        val jacket = 0xFF0F2942.toInt()

        // Gesturing hand raised left
        canvas.save()
        canvas.rotate(-12f + sin(t * 3.4f) * 8f, -s * 0.25f, s * 0.16f)
        paint.color = jacket
        rect.set(-s * 0.42f, s * 0.06f, -s * 0.22f, s * 0.34f)
        canvas.drawRoundRect(rect, s * 0.09f, s * 0.09f, paint)
        paint.color = skin
        canvas.drawCircle(-s * 0.36f, s * 0.04f, s * 0.075f, paint)
        canvas.restore()

        // Torso blazer & polo
        paint.color = jacket
        path.reset()
        path.moveTo(-s * 0.34f, s * 0.46f)
        path.quadTo(-s * 0.32f, s * 0.10f, 0f, s * 0.09f)
        path.quadTo(s * 0.32f, s * 0.10f, s * 0.34f, s * 0.46f)
        path.close()
        canvas.drawPath(path, paint)

        // Inner bright cyan/blue shirt V
        paint.color = shirt
        path.reset()
        path.moveTo(-s * 0.12f, s * 0.10f)
        path.lineTo(s * 0.12f, s * 0.10f)
        path.lineTo(0f, s * 0.42f)
        path.close()
        canvas.drawPath(path, paint)

        // Neck
        paint.color = 0xFFC5875E.toInt()
        rect.set(-s * 0.075f, -s * 0.02f, s * 0.075f, s * 0.13f)
        canvas.drawRoundRect(rect, s * 0.04f, s * 0.04f, paint)

        // Ears & Head
        paint.color = skin
        canvas.drawCircle(-s * 0.19f, -s * 0.17f, s * 0.045f, paint)
        canvas.drawCircle(s * 0.19f, -s * 0.17f, s * 0.045f, paint)
        rect.set(-s * 0.19f, -s * 0.39f, s * 0.19f, s * 0.02f)
        canvas.drawRoundRect(rect, s * 0.19f, s * 0.21f, paint)

        // Styled modern hair
        paint.color = 0xFF1E293B.toInt()
        path.reset()
        path.moveTo(-s * 0.20f, -s * 0.20f)
        path.quadTo(-s * 0.22f, -s * 0.44f, 0f, -s * 0.44f)
        path.quadTo(s * 0.22f, -s * 0.44f, s * 0.20f, -s * 0.20f)
        path.quadTo(s * 0.15f, -s * 0.31f, 0f, -s * 0.30f)
        path.quadTo(-s * 0.14f, -s * 0.32f, -s * 0.20f, -s * 0.20f)
        path.close()
        canvas.drawPath(path, paint)

        drawFace(canvas, 0f, -s * 0.17f, s, blink, talk, glasses = false, beard = false)
    }

    private fun drawCustomerCareAgent(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        val skin = 0xFFE0A780.toInt()
        val kameez = 0xFF0D9488.toInt()
        val dupatta = 0xFFEA580C.toInt()

        // Hair back bun & volume
        paint.color = 0xFF1E1B24.toInt()
        canvas.drawCircle(0f, -s * 0.26f, s * 0.23f, paint)
        canvas.drawCircle(s * 0.14f, -s * 0.34f, s * 0.09f, paint)

        // Shoulders & Kameez
        paint.color = kameez
        path.reset()
        path.moveTo(-s * 0.34f, s * 0.44f)
        path.quadTo(-s * 0.29f, s * 0.08f, 0f, s * 0.07f)
        path.quadTo(s * 0.29f, s * 0.08f, s * 0.34f, s * 0.44f)
        path.close()
        canvas.drawPath(path, paint)

        // Draped warm orange dupatta scarf
        stroke.color = dupatta
        stroke.strokeWidth = s * 0.095f
        stroke.strokeCap = Paint.Cap.ROUND
        path.reset()
        path.moveTo(-s * 0.20f, s * 0.08f)
        path.quadTo(0f, s * 0.28f, s * 0.22f, s * 0.12f)
        canvas.drawPath(path, stroke)

        // Neck & Head
        paint.color = 0xFFC98F68.toInt()
        rect.set(-s * 0.065f, -s * 0.02f, s * 0.065f, s * 0.11f)
        canvas.drawRoundRect(rect, s * 0.03f, s * 0.03f, paint)
        paint.color = skin
        rect.set(-s * 0.175f, -s * 0.37f, s * 0.175f, s * 0.01f)
        canvas.drawRoundRect(rect, s * 0.175f, s * 0.20f, paint)

        // Soft front hair sweep
        paint.color = 0xFF1E1B24.toInt()
        path.reset()
        path.moveTo(-s * 0.18f, -s * 0.20f)
        path.quadTo(-s * 0.18f, -s * 0.40f, 0f, -s * 0.39f)
        path.quadTo(s * 0.18f, -s * 0.40f, s * 0.18f, -s * 0.20f)
        path.quadTo(s * 0.08f, -s * 0.30f, -s * 0.06f, -s * 0.27f)
        path.quadTo(-s * 0.14f, -s * 0.25f, -s * 0.18f, -s * 0.20f)
        path.close()
        canvas.drawPath(path, paint)

        // Small red bindi dot (cultural detail)
        paint.color = 0xFFDC2626.toInt()
        canvas.drawCircle(0f, -s * 0.23f, s * 0.016f, paint)

        drawFace(canvas, 0f, -s * 0.16f, s * 0.94f, blink, talk, glasses = false, beard = false)

        // Customer Care Headset + mic boom
        stroke.color = 0xFF0F172A.toInt()
        stroke.strokeWidth = s * 0.036f
        rect.set(-s * 0.21f, -s * 0.41f, s * 0.21f, -s * 0.06f)
        canvas.drawArc(rect, 190f, 160f, false, stroke)
        paint.color = 0xFF22D3EE.toInt()
        rect.set(-s * 0.24f, -s * 0.24f, -s * 0.16f, -s * 0.10f)
        canvas.drawRoundRect(rect, s * 0.04f, s * 0.04f, paint)
        rect.set(s * 0.16f, -s * 0.24f, s * 0.24f, -s * 0.10f)
        canvas.drawRoundRect(rect, s * 0.04f, s * 0.04f, paint)
        // Mic boom curved to mouth
        stroke.color = 0xFF334155.toInt()
        stroke.strokeWidth = s * 0.018f
        path.reset()
        path.moveTo(-s * 0.20f, -s * 0.13f)
        path.quadTo(-s * 0.14f, -s * 0.05f, -s * 0.04f, -s * 0.07f)
        canvas.drawPath(path, stroke)
        paint.color = 0xFF22D3EE.toInt()
        canvas.drawCircle(-s * 0.03f, -s * 0.07f, s * 0.02f, paint)

        // Modern Support Desk & Laptop front edge
        paint.color = 0xFF92400E.toInt()
        rect.set(-s * 0.48f, s * 0.34f, s * 0.48f, s * 0.48f)
        canvas.drawRoundRect(rect, s * 0.03f, s * 0.03f, paint)
        // Laptop screen silhouette
        val glow = 0.85f + 0.15f * sin(t * 3f)
        paint.color = 0xFF1E293B.toInt()
        rect.set(s * 0.04f, s * 0.16f, s * 0.38f, s * 0.37f)
        canvas.drawRoundRect(rect, s * 0.03f, s * 0.03f, paint)
        paint.color = Color.argb((190 * glow).toInt(), 56, 189, 248)
        canvas.drawCircle(s * 0.21f, s * 0.265f, s * 0.032f, paint)
    }

    private fun drawPanjabiTupiMan(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        val skin = 0xFFD4936A.toInt()
        val panjabi = 0xFFF8FAFC.toInt()

        // Gesturing hand
        canvas.save()
        canvas.rotate(10f - sin(t * 3.0f) * 7f, s * 0.26f, s * 0.18f)
        paint.color = panjabi
        rect.set(s * 0.22f, s * 0.07f, s * 0.41f, s * 0.34f)
        canvas.drawRoundRect(rect, s * 0.08f, s * 0.08f, paint)
        paint.color = skin
        canvas.drawCircle(s * 0.34f, s * 0.04f, s * 0.07f, paint)
        canvas.restore()

        // White Panjabi kurta body
        paint.color = panjabi
        path.reset()
        path.moveTo(-s * 0.35f, s * 0.46f)
        path.quadTo(-s * 0.31f, s * 0.10f, 0f, s * 0.08f)
        path.quadTo(s * 0.31f, s * 0.10f, s * 0.35f, s * 0.46f)
        path.close()
        canvas.drawPath(path, paint)

        // Gold embroidered collar & placket
        stroke.color = 0xFFD97706.toInt()
        stroke.strokeWidth = s * 0.025f
        canvas.drawLine(0f, s * 0.11f, 0f, s * 0.36f, stroke)
        paint.color = 0xFFD97706.toInt()
        for (i in 0..2) {
            canvas.drawCircle(0f, s * (0.16f + i * 0.06f), s * 0.015f, paint)
        }

        // Neck & Head
        paint.color = 0xFFC18159.toInt()
        rect.set(-s * 0.075f, -s * 0.02f, s * 0.075f, s * 0.12f)
        canvas.drawRoundRect(rect, s * 0.03f, s * 0.03f, paint)
        paint.color = skin
        canvas.drawCircle(-s * 0.19f, -s * 0.17f, s * 0.044f, paint)
        canvas.drawCircle(s * 0.19f, -s * 0.17f, s * 0.044f, paint)
        rect.set(-s * 0.19f, -s * 0.37f, s * 0.19f, s * 0.02f)
        canvas.drawRoundRect(rect, s * 0.18f, s * 0.21f, paint)

        // Classic White Embroidered Tupi Cap
        paint.color = 0xFFFFFFFF.toInt()
        path.reset()
        path.moveTo(-s * 0.20f, -s * 0.28f)
        path.lineTo(-s * 0.18f, -s * 0.44f)
        path.quadTo(0f, -s * 0.48f, s * 0.18f, -s * 0.44f)
        path.lineTo(s * 0.20f, -s * 0.28f)
        path.close()
        canvas.drawPath(path, paint)
        stroke.color = 0xFFCBD5E1.toInt()
        stroke.strokeWidth = s * 0.02f
        canvas.drawLine(-s * 0.19f, -s * 0.30f, s * 0.19f, -s * 0.30f, stroke)

        drawFace(canvas, 0f, -s * 0.17f, s, blink, talk, glasses = false, beard = true)
    }

    private fun drawVillageDuo(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        // Left man in Blue Checkered Shirt
        canvas.save()
        canvas.translate(-s * 0.22f, s * 0.02f)
        drawCheckShirtPerson(canvas, s * 0.78f, 0xFF2563EB.toInt(), 0xFF93C5FD.toInt(), 0xFFCF8E67.toInt(), blink, talk, hasGamcha = true)
        canvas.restore()

        // Right man in Green Checkered Shirt nodding slightly
        canvas.save()
        canvas.translate(s * 0.22f, s * 0.05f + sin(t * 3.1f) * s * 0.015f)
        drawCheckShirtPerson(canvas, s * 0.76f, 0xFF059669.toInt(), 0xFFFDE047.toInt(), 0xFFDC9C73.toInt(), blink, 0.25f, hasGamcha = false)
        canvas.restore()
    }

    private fun drawCheckShirtPerson(
        canvas: Canvas,
        s: Float,
        shirtBase: Int,
        stripeColor: Int,
        skin: Int,
        blink: Boolean,
        talk: Float,
        hasGamcha: Boolean
    ) {
        // Checkered shirt torso
        paint.color = shirtBase
        path.reset()
        path.moveTo(-s * 0.32f, s * 0.48f)
        path.quadTo(-s * 0.28f, s * 0.10f, 0f, s * 0.08f)
        path.quadTo(s * 0.28f, s * 0.10f, s * 0.32f, s * 0.48f)
        path.close()
        canvas.drawPath(path, paint)

        // Checkered grid stripes
        stroke.color = Color.argb(120, Color.red(stripeColor), Color.green(stripeColor), Color.blue(stripeColor))
        stroke.strokeWidth = s * 0.024f
        canvas.save()
        canvas.clipPath(path)
        for (i in -2..2) {
            canvas.drawLine(i * s * 0.11f, s * 0.08f, i * s * 0.11f, s * 0.48f, stroke)
        }
        for (j in 1..4) {
            val yy = s * (0.08f + j * 0.09f)
            canvas.drawLine(-s * 0.32f, yy, s * 0.32f, yy, stroke)
        }
        canvas.restore()

        if (hasGamcha) {
            // Iconic red Bangladeshi gamcha accent on shoulder
            paint.color = 0xFFDC2626.toInt()
            rect.set(-s * 0.25f, s * 0.09f, -s * 0.08f, s * 0.42f)
            canvas.drawRoundRect(rect, s * 0.04f, s * 0.04f, paint)
        }

        // Head & Hair
        paint.color = skin
        rect.set(-s * 0.18f, -s * 0.37f, s * 0.18f, s * 0.03f)
        canvas.drawRoundRect(rect, s * 0.18f, s * 0.20f, paint)
        paint.color = 0xFF1F2937.toInt()
        path.reset()
        path.moveTo(-s * 0.19f, -s * 0.22f)
        path.quadTo(-s * 0.19f, -s * 0.43f, 0f, -s * 0.42f)
        path.quadTo(s * 0.19f, -s * 0.43f, s * 0.19f, -s * 0.22f)
        path.quadTo(0f, -s * 0.33f, -s * 0.19f, -s * 0.22f)
        path.close()
        canvas.drawPath(path, paint)

        drawFace(canvas, 0f, -s * 0.16f, s, blink, talk, glasses = false, beard = false)
    }

    private fun drawElderlySareeWoman(canvas: Canvas, s: Float, t: Float, blink: Boolean, talk: Float) {
        val skin = 0xFFD9A079.toInt()
        val sareeCream = 0xFFFFFBEB.toInt()
        val sareeRed = 0xFFDC2626.toInt()

        // Slight gentle caring nod
        canvas.rotate(sin(t * 1.9f) * 3.5f)

        // Silver-grey hair bun
        paint.color = 0xFFCBD5E1.toInt()
        canvas.drawCircle(0f, -s * 0.25f, s * 0.22f, paint)
        canvas.drawCircle(-s * 0.16f, -s * 0.30f, s * 0.08f, paint)

        // Traditional cream-and-red saree body
        paint.color = sareeCream
        path.reset()
        path.moveTo(-s * 0.36f, s * 0.46f)
        path.quadTo(-s * 0.31f, s * 0.09f, 0f, s * 0.08f)
        path.quadTo(s * 0.31f, s * 0.09f, s * 0.36f, s * 0.46f)
        path.close()
        canvas.drawPath(path, paint)

        // Red saree anchal border stripe
        stroke.color = sareeRed
        stroke.strokeWidth = s * 0.08f
        stroke.strokeCap = Paint.Cap.ROUND
        path.reset()
        path.moveTo(-s * 0.28f, s * 0.44f)
        path.quadTo(0f, s * 0.16f, s * 0.24f, s * 0.11f)
        canvas.drawPath(path, stroke)

        // Head
        paint.color = skin
        rect.set(-s * 0.18f, -s * 0.36f, s * 0.18f, s * 0.02f)
        canvas.drawRoundRect(rect, s * 0.18f, s * 0.20f, paint)

        // Grey hair framing forehead
        paint.color = 0xFFE2E8F0.toInt()
        path.reset()
        path.moveTo(-s * 0.18f, -s * 0.21f)
        path.quadTo(-s * 0.18f, -s * 0.41f, 0f, -s * 0.40f)
        path.quadTo(s * 0.18f, -s * 0.41f, s * 0.18f, -s * 0.21f)
        path.quadTo(0f, -s * 0.31f, -s * 0.18f, -s * 0.21f)
        path.close()
        canvas.drawPath(path, paint)

        drawFace(canvas, 0f, -s * 0.16f, s, blink, talk, glasses = true, beard = false)
    }

    private fun drawFace(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        blink: Boolean,
        talk: Float,
        glasses: Boolean,
        beard: Boolean
    ) {
        val eyeY = cy - s * 0.025f
        val eyeOff = s * 0.075f

        // Eyebrows react to facial expression
        stroke.color = if (glasses) 0xFF94A3B8.toInt() else 0xFF1E293B.toInt()
        stroke.strokeWidth = s * 0.019f
        stroke.strokeCap = Paint.Cap.ROUND
        when (activeExpression) {
            CharacterExpression.SHOCKED -> {
                canvas.drawLine(cx - eyeOff - s * 0.036f, eyeY - s * 0.068f, cx - eyeOff + s * 0.034f, eyeY - s * 0.075f, stroke)
                canvas.drawLine(cx + eyeOff - s * 0.034f, eyeY - s * 0.075f, cx + eyeOff + s * 0.036f, eyeY - s * 0.068f, stroke)
            }
            CharacterExpression.SERIOUS -> {
                canvas.drawLine(cx - eyeOff - s * 0.035f, eyeY - s * 0.052f, cx - eyeOff + s * 0.035f, eyeY - s * 0.036f, stroke)
                canvas.drawLine(cx + eyeOff - s * 0.035f, eyeY - s * 0.036f, cx + eyeOff + s * 0.035f, eyeY - s * 0.052f, stroke)
            }
            CharacterExpression.HAPPY -> {
                canvas.drawLine(cx - eyeOff - s * 0.035f, eyeY - s * 0.055f, cx - eyeOff + s * 0.035f, eyeY - s * 0.065f, stroke)
                canvas.drawLine(cx + eyeOff - s * 0.035f, eyeY - s * 0.065f, cx + eyeOff + s * 0.035f, eyeY - s * 0.055f, stroke)
            }
            CharacterExpression.EXPLAINING, CharacterExpression.WORKING_ACTION -> {
                canvas.drawLine(cx - eyeOff - s * 0.035f, eyeY - s * 0.048f, cx - eyeOff + s * 0.035f, eyeY - s * 0.055f, stroke)
                canvas.drawLine(cx + eyeOff - s * 0.035f, eyeY - s * 0.055f, cx + eyeOff + s * 0.035f, eyeY - s * 0.048f, stroke)
            }
            CharacterExpression.SPEECH_RALLY, CharacterExpression.ANGRY_WARNING -> {
                canvas.drawLine(cx - eyeOff - s * 0.038f, eyeY - s * 0.062f, cx - eyeOff + s * 0.036f, eyeY - s * 0.034f, stroke)
                canvas.drawLine(cx + eyeOff - s * 0.036f, eyeY - s * 0.034f, cx + eyeOff + s * 0.038f, eyeY - s * 0.062f, stroke)
            }
            CharacterExpression.SAD_CRYING,
            CharacterExpression.WIPING_TEARS,
            CharacterExpression.SILENT_SUFFERING,
            CharacterExpression.BUSINESS_LOSS_DESPAIR -> {
                canvas.drawLine(cx - eyeOff - s * 0.036f, eyeY - s * 0.038f, cx - eyeOff + s * 0.034f, eyeY - s * 0.064f, stroke)
                canvas.drawLine(cx + eyeOff - s * 0.034f, eyeY - s * 0.064f, cx + eyeOff + s * 0.036f, eyeY - s * 0.038f, stroke)
            }
            CharacterExpression.BUSINESS_COMEBACK_IDEA,
            CharacterExpression.BUSINESS_VICTORY_TRIUMPH,
            CharacterExpression.CONFIDENT -> {
                canvas.drawLine(cx - eyeOff - s * 0.036f, eyeY - s * 0.056f, cx - eyeOff + s * 0.036f, eyeY - s * 0.068f, stroke)
                canvas.drawLine(cx + eyeOff - s * 0.036f, eyeY - s * 0.068f, cx + eyeOff + s * 0.036f, eyeY - s * 0.056f, stroke)
            }
            CharacterExpression.COMFORTING_CARE,
            CharacterExpression.DUA_PRAYER -> {
                canvas.drawLine(cx - eyeOff - s * 0.034f, eyeY - s * 0.052f, cx - eyeOff + s * 0.034f, eyeY - s * 0.060f, stroke)
                canvas.drawLine(cx + eyeOff - s * 0.034f, eyeY - s * 0.060f, cx + eyeOff + s * 0.034f, eyeY - s * 0.052f, stroke)
            }
            CharacterExpression.WHISPERING_PLOT -> {
                canvas.drawLine(cx - eyeOff - s * 0.036f, eyeY - s * 0.058f, cx - eyeOff + s * 0.034f, eyeY - s * 0.038f, stroke)
                canvas.drawLine(cx + eyeOff - s * 0.034f, eyeY - s * 0.042f, cx + eyeOff + s * 0.036f, eyeY - s * 0.062f, stroke)
            }
            CharacterExpression.THINKING_CONFUSED -> {
                canvas.drawLine(cx - eyeOff - s * 0.035f, eyeY - s * 0.046f, cx - eyeOff + s * 0.035f, eyeY - s * 0.048f, stroke)
                canvas.drawLine(cx + eyeOff - s * 0.035f, eyeY - s * 0.068f, cx + eyeOff + s * 0.035f, eyeY - s * 0.058f, stroke)
            }
        }

        // Eyes with blink & shocked enlargement
        val eyeR = if (activeExpression == CharacterExpression.SHOCKED) s * 0.030f else s * 0.022f
        if (blink || activeExpression == CharacterExpression.DUA_PRAYER) {
            stroke.color = 0xFF1E293B.toInt()
            stroke.strokeWidth = s * 0.016f
            canvas.drawLine(cx - eyeOff - s * 0.025f, eyeY, cx - eyeOff + s * 0.025f, eyeY, stroke)
            canvas.drawLine(cx + eyeOff - s * 0.025f, eyeY, cx + eyeOff + s * 0.025f, eyeY, stroke)
        } else {
            paint.color = 0xFF1E293B.toInt()
            canvas.drawCircle(cx - eyeOff, eyeY, eyeR, paint)
            canvas.drawCircle(cx + eyeOff, eyeY, eyeR, paint)
            paint.color = 0xFFFFFFFF.toInt()
            canvas.drawCircle(cx - eyeOff - s * 0.007f, eyeY - s * 0.007f, s * 0.007f, paint)
            canvas.drawCircle(cx + eyeOff - s * 0.007f, eyeY - s * 0.007f, s * 0.007f, paint)
        }

        // Classic round spectacles for elderly grandmother
        if (glasses) {
            stroke.color = 0xFF475569.toInt()
            stroke.strokeWidth = s * 0.016f
            canvas.drawCircle(cx - eyeOff, eyeY, s * 0.055f, stroke)
            canvas.drawCircle(cx + eyeOff, eyeY, s * 0.055f, stroke)
            canvas.drawLine(cx - eyeOff + s * 0.055f, eyeY, cx + eyeOff - s * 0.055f, eyeY, stroke)
        }

        // Warm Beard for Panjabi & Tupi man
        if (beard) {
            paint.color = 0xFF475569.toInt()
            path.reset()
            path.moveTo(cx - s * 0.16f, cy + s * 0.03f)
            path.quadTo(cx, cy + s * 0.25f, cx + s * 0.16f, cy + s * 0.03f)
            path.quadTo(cx, cy + s * 0.13f, cx - s * 0.16f, cy + s * 0.03f)
            path.close()
            canvas.drawPath(path, paint)
        }

        // Audio-reactive lip-sync mouth shapes: closed, half-open, wide-open, smile
        val mouthY = cy + s * 0.085f
        when {
            activeExpression == CharacterExpression.SHOCKED && talk > 0.35f -> {
                // Wide-open surprised mouth
                val mh = s * (0.044f + 0.030f * talk)
                paint.color = 0xFF7F1D1D.toInt()
                canvas.drawOval(RectF(cx - s * 0.038f, mouthY - mh * 0.5f, cx + s * 0.038f, mouthY + mh * 0.5f), paint)
                paint.color = 0xFFDC2626.toInt()
                canvas.drawOval(RectF(cx - s * 0.020f, mouthY + mh * 0.1f, cx + s * 0.020f, mouthY + mh * 0.42f), paint)
            }
            activeExpression == CharacterExpression.HAPPY && talk < 0.28f -> {
                // Warm closed smile arc
                stroke.color = 0xFF7F1D1D.toInt()
                stroke.strokeWidth = s * 0.016f
                stroke.strokeCap = Paint.Cap.ROUND
                rect.set(cx - s * 0.056f, mouthY - s * 0.038f, cx + s * 0.056f, mouthY + s * 0.032f)
                canvas.drawArc(rect, 12f, 156f, false, stroke)
            }
            talk < 0.24f -> {
                // Closed relaxed mouth line
                stroke.color = 0xFF7F1D1D.toInt()
                stroke.strokeWidth = s * 0.015f
                stroke.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(cx - s * 0.044f, mouthY, cx + s * 0.044f, mouthY + s * 0.004f, stroke)
            }
            talk < 0.58f -> {
                // Half-open talking mouth with top teeth hint
                val mh = s * (0.026f + 0.022f * talk)
                rect.set(cx - s * 0.050f, mouthY - mh * 0.48f, cx + s * 0.050f, mouthY + mh * 0.52f)
                paint.color = 0xFF7F1D1D.toInt()
                canvas.drawRoundRect(rect, mh * 0.7f, mh * 0.7f, paint)
                paint.color = 0xFFFFFFFF.toInt()
                canvas.drawRect(cx - s * 0.032f, rect.top + 1f, cx + s * 0.032f, rect.top + mh * 0.28f, paint)
            }
            else -> {
                // Wide-open expressive vowel mouth with teeth + tongue
                val mh = s * (0.046f + 0.026f * talk)
                val mw = if (activeExpression == CharacterExpression.HAPPY) s * 0.062f else s * 0.054f
                rect.set(cx - mw, mouthY - mh * 0.45f, cx + mw, mouthY + mh * 0.62f)
                paint.color = 0xFF7F1D1D.toInt()
                canvas.drawArc(rect, 0f, 180f, true, paint)
                paint.color = 0xFFFFFFFF.toInt()
                canvas.drawRect(cx - mw * 0.68f, mouthY - mh * 0.02f, cx + mw * 0.68f, mouthY + mh * 0.14f, paint)
                paint.color = 0xFFF43F5E.toInt()
                canvas.drawOval(RectF(cx - mw * 0.42f, mouthY + mh * 0.22f, cx + mw * 0.42f, mouthY + mh * 0.54f), paint)
            }
        }
    }
}
