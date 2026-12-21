package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Handcrafted animated 3D vector glyphs for:
 * - Category 1: Animals & Birds (26 icons)
 * - Category 2: Vehicles & Transport (22 icons)
 */
object UniversalIconGlyphsA {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val rect = RectF()
    private val path = Path()

    fun draw(canvas: Canvas, id: UniversalIconId, r: Float, t: Float, beat: Float, accent: Int): Boolean {
        when (id) {
            // ==================== ANIMALS & BIRDS ====================
            UniversalIconId.ANIMAL_COW -> drawQuadrupedFace(canvas, r, t, 0xFFFEF3C7.toInt(), 0xFFFDA4AF.toInt(), horns = true, spots = true, earLen = 0.34f)
            UniversalIconId.ANIMAL_GOAT -> drawQuadrupedFace(canvas, r, t, 0xFFF5F5F4.toInt(), 0xFFFBCFE8.toInt(), horns = true, beard = true, earLen = 0.38f)
            UniversalIconId.ANIMAL_BUFFALO -> drawQuadrupedFace(canvas, r, t, 0xFF334155.toInt(), 0xFF64748B.toInt(), curvedHorns = true, earLen = 0.32f)
            UniversalIconId.ANIMAL_SHEEP -> drawSheep(canvas, r, t)
            UniversalIconId.ANIMAL_HORSE -> drawHorseHead(canvas, r, t)
            UniversalIconId.ANIMAL_TIGER -> drawBigCat(canvas, r, t, 0xFFFB923C.toInt(), stripes = true, mane = false)
            UniversalIconId.ANIMAL_LION -> drawBigCat(canvas, r, t, 0xFFFBBF24.toInt(), stripes = false, mane = true)
            UniversalIconId.ANIMAL_ELEPHANT -> drawElephant(canvas, r, t)
            UniversalIconId.ANIMAL_DOG -> drawDog(canvas, r, t)
            UniversalIconId.ANIMAL_CAT -> drawCat(canvas, r, t)
            UniversalIconId.ANIMAL_RABBIT -> drawRabbit(canvas, r, t)
            UniversalIconId.ANIMAL_DEER -> drawDeer(canvas, r, t)
            UniversalIconId.ANIMAL_MONKEY -> drawMonkey(canvas, r, t)
            UniversalIconId.ANIMAL_BEAR -> drawBear(canvas, r, t)
            UniversalIconId.ANIMAL_FISH -> drawFish(canvas, r, t, accent)
            UniversalIconId.ANIMAL_SNAKE -> drawSnake(canvas, r, t)
            UniversalIconId.ANIMAL_TURTLE -> drawTurtle(canvas, r, t)
            UniversalIconId.ANIMAL_FROG -> drawFrog(canvas, r, t)
            UniversalIconId.BIRD_DOEL -> drawBird(canvas, r, t, 0xFF0F172A.toInt(), Color.WHITE, 0xFF38BDF8.toInt(), crest = false)
            UniversalIconId.BIRD_CROW -> drawBird(canvas, r, t, 0xFF1E293B.toInt(), 0xFF475569.toInt(), 0xFFFACC15.toInt(), crest = false)
            UniversalIconId.BIRD_PIGEON -> drawBird(canvas, r, t, Color.WHITE, 0xFFBAE6FD.toInt(), 0xFFF97316.toInt(), crest = false)
            UniversalIconId.BIRD_PEACOCK -> drawPeacock(canvas, r, t)
            UniversalIconId.BIRD_PARROT -> drawBird(canvas, r, t, 0xFF22C55E.toInt(), 0xFFEF4444.toInt(), 0xFFFACC15.toInt(), crest = true)
            UniversalIconId.BIRD_EAGLE -> drawEagle(canvas, r, t)
            UniversalIconId.BIRD_DUCK_CHICKEN -> drawDuck(canvas, r, t)
            UniversalIconId.INSECT_BUTTERFLY -> drawButterfly(canvas, r, t, accent)

            // ==================== VEHICLES & TRANSPORT ====================
            UniversalIconId.VEH_BUS -> drawBus(canvas, r, t, 0xFFFACC15.toInt(), 0xFF0284C7.toInt())
            UniversalIconId.VEH_TRUCK -> drawTruck(canvas, r, t)
            UniversalIconId.VEH_CAR -> drawCar(canvas, r, t, 0xFFEF4444.toInt(), false)
            UniversalIconId.VEH_CNG_AUTO -> drawCngAuto(canvas, r, t)
            UniversalIconId.VEH_RICKSHAW -> drawRickshaw(canvas, r, t)
            UniversalIconId.VEH_EASYBIKE -> drawBus(canvas, r, t, 0xFF2DD4BF.toInt(), 0xFF0F766E.toInt(), compact = true)
            UniversalIconId.VEH_MOTORCYCLE -> drawMotorcycle(canvas, r, t, accent)
            UniversalIconId.VEH_BICYCLE -> drawBicycle(canvas, r, t, accent)
            UniversalIconId.VEH_TRAIN -> drawTrain(canvas, r, t, metro = false)
            UniversalIconId.VEH_METRO -> drawTrain(canvas, r, t, metro = true)
            UniversalIconId.VEH_BOAT -> drawBoat(canvas, r, t, sail = true)
            UniversalIconId.VEH_LAUNCH -> drawLaunchShip(canvas, r, t, big = false)
            UniversalIconId.VEH_SHIP -> drawLaunchShip(canvas, r, t, big = true)
            UniversalIconId.VEH_AIRPLANE -> drawAirplane(canvas, r, t)
            UniversalIconId.VEH_HELICOPTER -> drawHelicopter(canvas, r, t)
            UniversalIconId.VEH_AMBULANCE -> drawEmergencyVan(canvas, r, t, cross = true, fire = false)
            UniversalIconId.VEH_FIRETRUCK -> drawEmergencyVan(canvas, r, t, cross = false, fire = true)
            UniversalIconId.VEH_POLICE_CAR -> drawCar(canvas, r, t, 0xFF1E40AF.toInt(), true)
            UniversalIconId.VEH_TAXI -> drawCar(canvas, r, t, 0xFFFACC15.toInt(), false, taxi = true)
            UniversalIconId.VEH_VAN -> drawVan(canvas, r, t, accent)
            UniversalIconId.VEH_TRACTOR -> drawTractor(canvas, r, t)
            UniversalIconId.VEH_SCOOTER -> drawMotorcycle(canvas, r, t, 0xFFE879F9.toInt(), scooter = true)

            else -> return false
        }
        return true
    }

    // ==================== ANIMAL HELPERS ====================

    private fun drawQuadrupedFace(
        canvas: Canvas, r: Float, t: Float,
        bodyColor: Int, snoutColor: Int,
        horns: Boolean = false, curvedHorns: Boolean = false,
        spots: Boolean = false, beard: Boolean = false, earLen: Float = 0.3f
    ) {
        val bob = sin(t * 4f) * r * 0.04f
        canvas.save()
        canvas.translate(0f, bob)

        // Ears
        p.color = bodyColor
        canvas.drawOval(RectF(-r * 0.92f, -r * 0.38f, -r * 0.35f, -r * 0.38f + r * earLen), p)
        canvas.drawOval(RectF(r * 0.35f, -r * 0.38f, r * 0.92f, -r * 0.38f + r * earLen), p)

        // Horns
        if (horns) {
            s.color = 0xFFD97706.toInt()
            s.strokeWidth = r * 0.14f
            path.reset()
            path.moveTo(-r * 0.38f, -r * 0.56f)
            path.quadTo(-r * 0.58f, -r * 0.96f, -r * 0.25f, -r * 0.96f)
            canvas.drawPath(path, s)
            path.reset()
            path.moveTo(r * 0.38f, -r * 0.56f)
            path.quadTo(r * 0.58f, -r * 0.96f, r * 0.25f, -r * 0.96f)
            canvas.drawPath(path, s)
        }
        if (curvedHorns) {
            s.color = 0xFFCBD5E1.toInt()
            s.strokeWidth = r * 0.16f
            path.reset()
            path.moveTo(-r * 0.42f, -r * 0.52f)
            path.quadTo(-r * 0.96f, -r * 0.85f, -r * 0.72f, -r * 0.98f)
            canvas.drawPath(path, s)
            path.reset()
            path.moveTo(r * 0.42f, -r * 0.52f)
            path.quadTo(r * 0.96f, -r * 0.85f, r * 0.72f, -r * 0.98f)
            canvas.drawPath(path, s)
        }

        // Beard (goat)
        if (beard) {
            p.color = 0xFFE2E8F0.toInt()
            path.reset()
            path.moveTo(-r * 0.18f, r * 0.58f)
            path.lineTo(0f, r * 0.96f)
            path.lineTo(r * 0.18f, r * 0.58f)
            path.close()
            canvas.drawPath(path, p)
        }

        // Head
        p.color = bodyColor
        rect.set(-r * 0.58f, -r * 0.62f, r * 0.58f, r * 0.60f)
        canvas.drawRoundRect(rect, r * 0.42f, r * 0.42f, p)

        if (spots) {
            p.color = 0xFF451A03.toInt()
            canvas.drawCircle(-r * 0.28f, -r * 0.28f, r * 0.20f, p)
        }

        // Snout
        p.color = snoutColor
        rect.set(-r * 0.44f, r * 0.08f, r * 0.44f, r * 0.58f)
        canvas.drawRoundRect(rect, r * 0.28f, r * 0.28f, p)

        // Nostrils & Eyes
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.24f, -r * 0.18f, r * 0.09f, p)
        canvas.drawCircle(r * 0.24f, -r * 0.18f, r * 0.09f, p)
        canvas.drawCircle(-r * 0.16f, r * 0.34f, r * 0.07f, p)
        canvas.drawCircle(r * 0.16f, r * 0.34f, r * 0.07f, p)

        // Eye shine
        p.color = Color.WHITE
        canvas.drawCircle(-r * 0.27f, -r * 0.21f, r * 0.03f, p)
        canvas.drawCircle(r * 0.21f, -r * 0.21f, r * 0.03f, p)
        canvas.restore()
    }

    private fun drawSheep(canvas: Canvas, r: Float, t: Float) {
        val bob = sin(t * 4f) * r * 0.04f
        canvas.save()
        canvas.translate(0f, bob)
        p.color = Color.WHITE
        for (i in 0 until 8) {
            val a = i * (PI / 4.0)
            canvas.drawCircle((cos(a) * r * 0.42f).toFloat(), (sin(a) * r * 0.36f - r * 0.06f).toFloat(), r * 0.28f, p)
        }
        p.color = 0xFF334155.toInt()
        rect.set(-r * 0.38f, -r * 0.26f, r * 0.38f, r * 0.56f)
        canvas.drawRoundRect(rect, r * 0.32f, r * 0.32f, p)
        canvas.drawOval(RectF(-r * 0.68f, -r * 0.14f, -r * 0.30f, r * 0.08f), p)
        canvas.drawOval(RectF(r * 0.30f, -r * 0.14f, r * 0.68f, r * 0.08f), p)
        p.color = Color.WHITE
        canvas.drawCircle(-r * 0.16f, r * 0.04f, r * 0.07f, p)
        canvas.drawCircle(r * 0.16f, r * 0.04f, r * 0.07f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.16f, r * 0.04f, r * 0.035f, p)
        canvas.drawCircle(r * 0.16f, r * 0.04f, r * 0.035f, p)
        canvas.restore()
    }

    private fun drawHorseHead(canvas: Canvas, r: Float, t: Float) {
        val bob = sin(t * 4.5f) * r * 0.04f
        canvas.save()
        canvas.translate(0f, bob)
        // Mane
        p.color = 0xFF431407.toInt()
        path.reset()
        path.moveTo(-r * 0.40f, -r * 0.62f)
        path.lineTo(-r * 0.72f, -r * 0.20f)
        path.lineTo(-r * 0.58f, r * 0.68f)
        path.lineTo(-r * 0.20f, r * 0.55f)
        path.close()
        canvas.drawPath(path, p)
        // Head profile
        p.color = 0xFFD97706.toInt()
        path.reset()
        path.moveTo(-r * 0.25f, -r * 0.78f)
        path.lineTo(r * 0.02f, -r * 0.52f)
        path.lineTo(r * 0.72f, r * 0.16f)
        path.lineTo(r * 0.58f, r * 0.50f)
        path.lineTo(r * 0.10f, r * 0.36f)
        path.lineTo(-r * 0.08f, r * 0.74f)
        path.lineTo(-r * 0.52f, r * 0.74f)
        path.lineTo(-r * 0.42f, -r * 0.35f)
        path.close()
        canvas.drawPath(path, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(r * 0.02f, -r * 0.20f, r * 0.07f, p)
        canvas.drawCircle(r * 0.52f, r * 0.22f, r * 0.05f, p)
        canvas.restore()
    }

    private fun drawBigCat(canvas: Canvas, r: Float, t: Float, faceColor: Int, stripes: Boolean, mane: Boolean) {
        val sc = 1f + 0.03f * sin(t * 5f)
        canvas.save()
        canvas.scale(sc, sc)
        if (mane) {
            p.color = 0xFF92400E.toInt()
            for (i in 0 until 10) {
                val a = i * (PI / 5.0)
                canvas.drawCircle((cos(a) * r * 0.52f).toFloat(), (sin(a) * r * 0.50f).toFloat(), r * 0.34f, p)
            }
        }
        // Ears
        p.color = faceColor
        canvas.drawCircle(-r * 0.44f, -r * 0.46f, r * 0.20f, p)
        canvas.drawCircle(r * 0.44f, -r * 0.46f, r * 0.20f, p)
        // Face
        canvas.drawCircle(0f, r * 0.04f, r * 0.56f, p)
        if (stripes) {
            s.color = 0xFF0F172A.toInt()
            s.strokeWidth = r * 0.09f
            canvas.drawLine(0f, -r * 0.50f, 0f, -r * 0.22f, s)
            canvas.drawLine(-r * 0.18f, -r * 0.44f, -r * 0.12f, -r * 0.26f, s)
            canvas.drawLine(r * 0.18f, -r * 0.44f, r * 0.12f, -r * 0.26f, s)
            canvas.drawLine(-r * 0.52f, r * 0.08f, -r * 0.28f, r * 0.12f, s)
            canvas.drawLine(r * 0.52f, r * 0.08f, r * 0.28f, r * 0.12f, s)
        }
        // Muzzle
        p.color = 0xFFFEF3C7.toInt()
        canvas.drawOval(RectF(-r * 0.26f, r * 0.12f, r * 0.26f, r * 0.44f), p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.20f, -r * 0.06f, r * 0.075f, p)
        canvas.drawCircle(r * 0.20f, -r * 0.06f, r * 0.075f, p)
        // Nose
        path.reset()
        path.moveTo(-r * 0.12f, r * 0.14f)
        path.lineTo(r * 0.12f, r * 0.14f)
        path.lineTo(0f, r * 0.28f)
        path.close()
        canvas.drawPath(path, p)
        canvas.restore()
    }

    private fun drawElephant(canvas: Canvas, r: Float, t: Float) {
        val swing = sin(t * 3.5f) * r * 0.10f
        p.color = 0xFF64748B.toInt()
        // Big ears
        canvas.drawOval(RectF(-r * 0.92f, -r * 0.46f, -r * 0.24f, r * 0.42f), p)
        canvas.drawOval(RectF(r * 0.24f, -r * 0.46f, r * 0.92f, r * 0.42f), p)
        p.color = 0xFF94A3B8.toInt()
        canvas.drawCircle(0f, -r * 0.05f, r * 0.48f, p)
        // Tusks
        p.color = Color.WHITE
        canvas.drawOval(RectF(-r * 0.34f, r * 0.20f, -r * 0.14f, r * 0.62f), p)
        canvas.drawOval(RectF(r * 0.14f, r * 0.20f, r * 0.34f, r * 0.62f), p)
        // Trunk
        s.color = 0xFF94A3B8.toInt()
        s.strokeWidth = r * 0.24f
        path.reset()
        path.moveTo(0f, r * 0.10f)
        path.quadTo(swing, r * 0.60f, swing + r * 0.20f, r * 0.78f)
        canvas.drawPath(path, s)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.18f, -r * 0.12f, r * 0.07f, p)
        canvas.drawCircle(r * 0.18f, -r * 0.12f, r * 0.07f, p)
    }

    private fun drawDog(canvas: Canvas, r: Float, t: Float) {
        val bob = sin(t * 5f) * r * 0.04f
        canvas.save()
        canvas.translate(0f, bob)
        // Floppy ears
        p.color = 0xFF78350F.toInt()
        canvas.drawOval(RectF(-r * 0.78f, -r * 0.34f, -r * 0.30f, r * 0.42f), p)
        canvas.drawOval(RectF(r * 0.30f, -r * 0.34f, r * 0.78f, r * 0.42f), p)
        // Head
        p.color = 0xFFF59E0B.toInt()
        canvas.drawCircle(0f, -r * 0.04f, r * 0.50f, p)
        // Snout
        p.color = 0xFFFEF3C7.toInt()
        canvas.drawOval(RectF(-r * 0.30f, r * 0.06f, r * 0.30f, r * 0.50f), p)
        // Tongue
        p.color = 0xFFF43F5E.toInt()
        canvas.drawOval(RectF(-r * 0.10f, r * 0.34f, r * 0.10f, r * 0.62f), p)
        // Eyes & Nose
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.18f, -r * 0.12f, r * 0.08f, p)
        canvas.drawCircle(r * 0.18f, -r * 0.12f, r * 0.08f, p)
        canvas.drawOval(RectF(-r * 0.13f, r * 0.14f, r * 0.13f, r * 0.30f), p)
        canvas.restore()
    }

    private fun drawCat(canvas: Canvas, r: Float, t: Float) {
        val bob = sin(t * 4.5f) * r * 0.04f
        canvas.save()
        canvas.translate(0f, bob)
        p.color = 0xFFFB923C.toInt()
        // Pointy ears
        path.reset()
        path.moveTo(-r * 0.52f, -r * 0.10f); path.lineTo(-r * 0.56f, -r * 0.80f); path.lineTo(-r * 0.12f, -r * 0.44f); path.close()
        canvas.drawPath(path, p)
        path.reset()
        path.moveTo(r * 0.52f, -r * 0.10f); path.lineTo(r * 0.56f, -r * 0.80f); path.lineTo(r * 0.12f, -r * 0.44f); path.close()
        canvas.drawPath(path, p)
        canvas.drawCircle(0f, r * 0.06f, r * 0.52f, p)
        // Eyes
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.20f, -r * 0.02f, r * 0.08f, p)
        canvas.drawCircle(r * 0.20f, -r * 0.02f, r * 0.08f, p)
        // Pink nose
        p.color = 0xFFFDA4AF.toInt()
        canvas.drawCircle(0f, r * 0.18f, r * 0.08f, p)
        // Whiskers
        s.color = Color.WHITE
        s.strokeWidth = r * 0.045f
        canvas.drawLine(-r * 0.22f, r * 0.18f, -r * 0.72f, r * 0.10f, s)
        canvas.drawLine(-r * 0.22f, r * 0.24f, -r * 0.72f, r * 0.30f, s)
        canvas.drawLine(r * 0.22f, r * 0.18f, r * 0.72f, r * 0.10f, s)
        canvas.drawLine(r * 0.22f, r * 0.24f, r * 0.72f, r * 0.30f, s)
        canvas.restore()
    }

    private fun drawRabbit(canvas: Canvas, r: Float, t: Float) {
        val hop = -abs(sin(t * 5f)) * r * 0.08f
        canvas.save()
        canvas.translate(0f, hop)
        p.color = Color.WHITE
        canvas.drawOval(RectF(-r * 0.36f, -r * 0.96f, -r * 0.10f, -r * 0.12f), p)
        canvas.drawOval(RectF(r * 0.10f, -r * 0.96f, r * 0.36f, -r * 0.12f), p)
        p.color = 0xFFFDA4AF.toInt()
        canvas.drawOval(RectF(-r * 0.28f, -r * 0.86f, -r * 0.18f, -r * 0.24f), p)
        canvas.drawOval(RectF(r * 0.18f, -r * 0.86f, r * 0.28f, -r * 0.24f), p)
        p.color = Color.WHITE
        canvas.drawCircle(0f, r * 0.18f, r * 0.50f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.18f, r * 0.10f, r * 0.075f, p)
        canvas.drawCircle(r * 0.18f, r * 0.10f, r * 0.075f, p)
        p.color = 0xFFF43F5E.toInt()
        canvas.drawCircle(0f, r * 0.28f, r * 0.075f, p)
        canvas.restore()
    }

    private fun drawDeer(canvas: Canvas, r: Float, t: Float) {
        val bob = sin(t * 4f) * r * 0.03f
        canvas.save()
        canvas.translate(0f, bob)
        // Antlers
        s.color = 0xFFFEF3C7.toInt()
        s.strokeWidth = r * 0.09f
        canvas.drawLine(-r * 0.18f, -r * 0.34f, -r * 0.52f, -r * 0.88f, s)
        canvas.drawLine(-r * 0.36f, -r * 0.62f, -r * 0.18f, -r * 0.82f, s)
        canvas.drawLine(r * 0.18f, -r * 0.34f, r * 0.52f, -r * 0.88f, s)
        canvas.drawLine(r * 0.36f, -r * 0.62f, r * 0.18f, -r * 0.82f, s)
        // Face
        p.color = 0xFFD97706.toInt()
        path.reset()
        path.moveTo(-r * 0.42f, -r * 0.24f)
        path.lineTo(r * 0.42f, -r * 0.24f)
        path.lineTo(r * 0.18f, r * 0.66f)
        path.lineTo(-r * 0.18f, r * 0.66f)
        path.close()
        canvas.drawPath(path, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.18f, r * 0.06f, r * 0.07f, p)
        canvas.drawCircle(r * 0.18f, r * 0.06f, r * 0.07f, p)
        canvas.drawCircle(0f, r * 0.56f, r * 0.09f, p)
        canvas.restore()
    }

    private fun drawMonkey(canvas: Canvas, r: Float, t: Float) {
        val bob = sin(t * 5f) * r * 0.04f
        canvas.save()
        canvas.translate(0f, bob)
        p.color = 0xFF92400E.toInt()
        canvas.drawCircle(-r * 0.56f, -r * 0.06f, r * 0.22f, p)
        canvas.drawCircle(r * 0.56f, -r * 0.06f, r * 0.22f, p)
        canvas.drawCircle(0f, 0f, r * 0.50f, p)
        p.color = 0xFFFDE68A.toInt()
        canvas.drawCircle(-r * 0.16f, -r * 0.10f, r * 0.20f, p)
        canvas.drawCircle(r * 0.16f, -r * 0.10f, r * 0.20f, p)
        canvas.drawOval(RectF(-r * 0.34f, r * 0.04f, r * 0.34f, r * 0.44f), p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.16f, -r * 0.10f, r * 0.07f, p)
        canvas.drawCircle(r * 0.16f, -r * 0.10f, r * 0.07f, p)
        s.color = 0xFF0F172A.toInt()
        s.strokeWidth = r * 0.06f
        canvas.drawArc(RectF(-r * 0.18f, r * 0.12f, r * 0.18f, r * 0.34f), 15f, 150f, false, s)
        canvas.restore()
    }

    private fun drawBear(canvas: Canvas, r: Float, t: Float) {
        val sc = 1f + 0.03f * sin(t * 4f)
        canvas.save()
        canvas.scale(sc, sc)
        p.color = 0xFF78350F.toInt()
        canvas.drawCircle(-r * 0.44f, -r * 0.44f, r * 0.22f, p)
        canvas.drawCircle(r * 0.44f, -r * 0.44f, r * 0.22f, p)
        canvas.drawCircle(0f, r * 0.04f, r * 0.56f, p)
        p.color = 0xFFD97706.toInt()
        canvas.drawOval(RectF(-r * 0.26f, r * 0.08f, r * 0.26f, r * 0.44f), p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.20f, -r * 0.06f, r * 0.075f, p)
        canvas.drawCircle(r * 0.20f, -r * 0.06f, r * 0.075f, p)
        canvas.drawOval(RectF(-r * 0.11f, r * 0.14f, r * 0.11f, r * 0.28f), p)
        canvas.restore()
    }

    private fun drawFish(canvas: Canvas, r: Float, t: Float, accent: Int) {
        val swim = sin(t * 6f) * r * 0.07f
        canvas.save()
        canvas.translate(0f, swim * 0.5f)
        // Tail
        p.color = 0xFF0EA5E9.toInt()
        path.reset()
        path.moveTo(-r * 0.42f, 0f)
        path.lineTo(-r * 0.92f, -r * 0.44f + swim)
        path.lineTo(-r * 0.92f, r * 0.44f + swim)
        path.close()
        canvas.drawPath(path, p)
        // Body
        p.color = 0xFFBAE6FD.toInt()
        canvas.drawOval(RectF(-r * 0.52f, -r * 0.40f, r * 0.80f, r * 0.40f), p)
        // Stripes
        s.color = accent
        s.strokeWidth = r * 0.07f
        canvas.drawLine(-r * 0.08f, -r * 0.30f, -r * 0.18f, r * 0.26f, s)
        canvas.drawLine(r * 0.16f, -r * 0.32f, r * 0.06f, r * 0.28f, s)
        // Eye
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(r * 0.46f, -r * 0.08f, r * 0.08f, p)
        canvas.restore()
    }

    private fun drawSnake(canvas: Canvas, r: Float, t: Float) {
        val wiggle = sin(t * 5f) * r * 0.10f
        s.color = 0xFF4ADE80.toInt()
        s.strokeWidth = r * 0.24f
        path.reset()
        path.moveTo(-r * 0.68f, r * 0.58f)
        path.cubicTo(-r * 0.10f, r * 0.66f, -r * 0.60f, -r * 0.10f, r * 0.16f + wiggle, -r * 0.22f)
        path.quadTo(r * 0.62f, -r * 0.28f, r * 0.42f, -r * 0.60f)
        canvas.drawPath(path, s)
        p.color = 0xFF22C55E.toInt()
        canvas.drawCircle(r * 0.42f, -r * 0.56f, r * 0.20f, p)
        s.color = 0xFFEF4444.toInt()
        s.strokeWidth = r * 0.06f
        canvas.drawLine(r * 0.58f, -r * 0.56f, r * 0.86f, -r * 0.64f, s)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(r * 0.44f, -r * 0.62f, r * 0.055f, p)
    }

    private fun drawTurtle(canvas: Canvas, r: Float, t: Float) {
        val bob = sin(t * 3f) * r * 0.04f
        canvas.save()
        canvas.translate(0f, bob)
        p.color = 0xFF86EFAC.toInt()
        canvas.drawCircle(r * 0.68f, r * 0.02f, r * 0.20f, p)
        canvas.drawCircle(-r * 0.36f, r * 0.44f, r * 0.14f, p)
        canvas.drawCircle(r * 0.32f, r * 0.44f, r * 0.14f, p)
        p.color = 0xFF15803D.toInt()
        canvas.drawArc(RectF(-r * 0.66f, -r * 0.48f, r * 0.56f, r * 0.56f), 180f, 180f, true, p)
        s.color = 0xFFFEF08A.toInt()
        s.strokeWidth = r * 0.06f
        canvas.drawArc(RectF(-r * 0.66f, -r * 0.48f, r * 0.56f, r * 0.56f), 180f, 180f, false, s)
        canvas.drawLine(-r * 0.66f, r * 0.04f, r * 0.56f, r * 0.04f, s)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(r * 0.74f, -r * 0.02f, r * 0.05f, p)
        canvas.restore()
    }

    private fun drawFrog(canvas: Canvas, r: Float, t: Float) {
        val hop = -abs(sin(t * 4.5f)) * r * 0.08f
        canvas.save()
        canvas.translate(0f, hop)
        p.color = 0xFF84CC16.toInt()
        canvas.drawCircle(-r * 0.34f, -r * 0.36f, r * 0.22f, p)
        canvas.drawCircle(r * 0.34f, -r * 0.36f, r * 0.22f, p)
        canvas.drawOval(RectF(-r * 0.68f, -r * 0.28f, r * 0.68f, r * 0.56f), p)
        p.color = Color.WHITE
        canvas.drawCircle(-r * 0.34f, -r * 0.36f, r * 0.14f, p)
        canvas.drawCircle(r * 0.34f, -r * 0.36f, r * 0.14f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.34f, -r * 0.36f, r * 0.07f, p)
        canvas.drawCircle(r * 0.34f, -r * 0.36f, r * 0.07f, p)
        s.color = 0xFF14532D.toInt()
        s.strokeWidth = r * 0.07f
        canvas.drawArc(RectF(-r * 0.42f, 0f, r * 0.42f, r * 0.38f), 10f, 160f, false, s)
        canvas.restore()
    }

    private fun drawBird(canvas: Canvas, r: Float, t: Float, body: Int, wing: Int, beak: Int, crest: Boolean) {
        val flap = sin(t * 7f) * r * 0.16f
        // Body
        p.color = body
        canvas.drawOval(RectF(-r * 0.60f, -r * 0.28f, r * 0.46f, r * 0.48f), p)
        // Head
        canvas.drawCircle(r * 0.32f, -r * 0.34f, r * 0.30f, p)
        // Crest
        if (crest) {
            p.color = 0xFFFACC15.toInt()
            canvas.drawCircle(r * 0.26f, -r * 0.66f, r * 0.12f, p)
        }
        // Tail
        p.color = body
        path.reset()
        path.moveTo(-r * 0.50f, r * 0.12f)
        path.lineTo(-r * 0.94f, -r * 0.26f)
        path.lineTo(-r * 0.86f, r * 0.28f)
        path.close()
        canvas.drawPath(path, p)
        // Beak
        p.color = beak
        path.reset()
        path.moveTo(r * 0.58f, -r * 0.38f)
        path.lineTo(r * 0.94f, -r * 0.24f)
        path.lineTo(r * 0.56f, -r * 0.14f)
        path.close()
        canvas.drawPath(path, p)
        // Animated Wing
        p.color = wing
        canvas.drawOval(RectF(-r * 0.38f, -r * 0.12f + flap, r * 0.18f, r * 0.30f + flap), p)
        // Eye
        p.color = Color.WHITE
        canvas.drawCircle(r * 0.38f, -r * 0.38f, r * 0.08f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(r * 0.40f, -r * 0.38f, r * 0.045f, p)
    }

    private fun drawPeacock(canvas: Canvas, r: Float, t: Float) {
        val pulse = 1f + 0.04f * sin(t * 4f)
        canvas.save()
        canvas.scale(pulse, pulse)
        for (i in -3..3) {
            val a = (-90 + i * 24) * PI / 180.0
            val fx = (cos(a) * r * 0.72f).toFloat()
            val fy = (sin(a) * r * 0.72f + r * 0.16f).toFloat()
            s.color = 0xFF2DD4BF.toInt()
            s.strokeWidth = r * 0.08f
            canvas.drawLine(0f, r * 0.30f, fx, fy, s)
            p.color = 0xFF38BDF8.toInt()
            canvas.drawCircle(fx, fy, r * 0.16f, p)
            p.color = 0xFFFDE047.toInt()
            canvas.drawCircle(fx, fy, r * 0.07f, p)
        }
        p.color = 0xFF1D4ED8.toInt()
        canvas.drawOval(RectF(-r * 0.22f, -r * 0.10f, r * 0.22f, r * 0.62f), p)
        canvas.drawCircle(0f, -r * 0.20f, r * 0.18f, p)
        p.color = 0xFFFACC15.toInt()
        path.reset()
        path.moveTo(0f, -r * 0.22f); path.lineTo(r * 0.18f, -r * 0.14f); path.lineTo(0f, -r * 0.08f); path.close()
        canvas.drawPath(path, p)
        canvas.restore()
    }

    private fun drawEagle(canvas: Canvas, r: Float, t: Float) {
        val soar = sin(t * 6f) * r * 0.12f
        p.color = 0xFFFEF3C7.toInt()
        path.reset()
        path.moveTo(0f, -r * 0.12f)
        path.lineTo(-r * 0.92f, -r * 0.44f + soar)
        path.lineTo(-r * 0.56f, r * 0.18f)
        path.lineTo(0f, r * 0.46f)
        path.lineTo(r * 0.56f, r * 0.18f)
        path.lineTo(r * 0.92f, -r * 0.44f + soar)
        path.close()
        canvas.drawPath(path, p)
        p.color = 0xFFF59E0B.toInt()
        path.reset()
        path.moveTo(-r * 0.12f, -r * 0.16f); path.lineTo(r * 0.12f, -r * 0.16f); path.lineTo(0f, r * 0.12f); path.close()
        canvas.drawPath(path, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.18f, -r * 0.24f, r * 0.06f, p)
        canvas.drawCircle(r * 0.18f, -r * 0.24f, r * 0.06f, p)
    }

    private fun drawDuck(canvas: Canvas, r: Float, t: Float) {
        val bob = sin(t * 4.5f) * r * 0.05f
        canvas.save()
        canvas.translate(0f, bob)
        p.color = 0xFFFACC15.toInt()
        canvas.drawOval(RectF(-r * 0.68f, -r * 0.02f, r * 0.44f, r * 0.58f), p)
        canvas.drawCircle(r * 0.28f, -r * 0.30f, r * 0.30f, p)
        p.color = 0xFFF97316.toInt()
        canvas.drawOval(RectF(r * 0.50f, -r * 0.34f, r * 0.92f, -r * 0.16f), p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(r * 0.34f, -r * 0.36f, r * 0.07f, p)
        canvas.restore()
    }

    private fun drawButterfly(canvas: Canvas, r: Float, t: Float, accent: Int) {
        val wingScale = 0.55f + 0.45f * abs(cos(t * 7f))
        canvas.save()
        canvas.scale(wingScale, 1f)
        p.color = accent
        canvas.drawOval(RectF(-r * 0.88f, -r * 0.68f, -r * 0.06f, r * 0.06f), p)
        canvas.drawOval(RectF(r * 0.06f, -r * 0.68f, r * 0.88f, r * 0.06f), p)
        p.color = 0xFFFDE047.toInt()
        canvas.drawOval(RectF(-r * 0.66f, -r * 0.02f, -r * 0.06f, r * 0.64f), p)
        canvas.drawOval(RectF(r * 0.06f, -r * 0.02f, r * 0.66f, r * 0.64f), p)
        canvas.restore()
        p.color = 0xFF0F172A.toInt()
        canvas.drawOval(RectF(-r * 0.10f, -r * 0.52f, r * 0.10f, r * 0.52f), p)
    }

    // ==================== VEHICLE HELPERS ====================

    private fun drawWheels(canvas: Canvas, x1: Float, x2: Float, y: Float, wr: Float, t: Float) {
        val rot = t * 240f
        for (wx in listOf(x1, x2)) {
            p.color = 0xFF0F172A.toInt()
            canvas.drawCircle(wx, y, wr, p)
            p.color = 0xFFE2E8F0.toInt()
            canvas.drawCircle(wx, y, wr * 0.50f, p)
            s.color = 0xFF475569.toInt()
            s.strokeWidth = wr * 0.16f
            canvas.save()
            canvas.translate(wx, y)
            canvas.rotate(rot)
            canvas.drawLine(-wr * 0.42f, 0f, wr * 0.42f, 0f, s)
            canvas.restore()
        }
    }

    private fun drawBus(canvas: Canvas, r: Float, t: Float, body: Int, stripe: Int, compact: Boolean = false) {
        val bounce = sin(t * 9f) * r * 0.025f
        canvas.save()
        canvas.translate(0f, bounce)
        val w = if (compact) 0.72f else 0.88f
        p.color = body
        rect.set(-r * w, -r * 0.48f, r * w, r * 0.34f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        p.color = stripe
        canvas.drawRect(-r * w, r * 0.06f, r * w, r * 0.22f, p)
        p.color = 0xFFBAE6FD.toInt()
        for (i in 0..2) {
            val wx = -r * (w - 0.14f) + i * r * (w * 0.58f)
            rect.set(wx, -r * 0.34f, wx + r * (w * 0.46f), -r * 0.02f)
            canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        }
        drawWheels(canvas, -r * 0.48f, r * 0.48f, r * 0.38f, r * 0.22f, t)
        canvas.restore()
    }

    private fun drawTruck(canvas: Canvas, r: Float, t: Float) {
        val bounce = sin(t * 8f) * r * 0.02f
        canvas.save()
        canvas.translate(0f, bounce)
        p.color = 0xFFFACC15.toInt()
        rect.set(-r * 0.90f, -r * 0.54f, r * 0.22f, r * 0.28f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.color = 0xFFEF4444.toInt()
        rect.set(r * 0.26f, -r * 0.26f, r * 0.88f, r * 0.28f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        p.color = 0xFFBAE6FD.toInt()
        rect.set(r * 0.38f, -r * 0.16f, r * 0.78f, r * 0.08f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        drawWheels(canvas, -r * 0.50f, r * 0.52f, r * 0.34f, r * 0.22f, t)
        canvas.restore()
    }

    private fun drawCar(canvas: Canvas, r: Float, t: Float, body: Int, police: Boolean, taxi: Boolean = false) {
        val bounce = sin(t * 8f) * r * 0.02f
        canvas.save()
        canvas.translate(0f, bounce)
        // Roof
        p.color = body
        path.reset()
        path.moveTo(-r * 0.56f, -r * 0.04f)
        path.lineTo(-r * 0.34f, -r * 0.44f)
        path.lineTo(r * 0.34f, -r * 0.44f)
        path.lineTo(r * 0.56f, -r * 0.04f)
        path.close()
        canvas.drawPath(path, p)
        // Body
        rect.set(-r * 0.90f, -r * 0.08f, r * 0.90f, r * 0.32f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        // Windows
        p.color = 0xFFBAE6FD.toInt()
        path.reset()
        path.moveTo(-r * 0.42f, -r * 0.06f)
        path.lineTo(-r * 0.26f, -r * 0.34f)
        path.lineTo(r * 0.26f, -r * 0.34f)
        path.lineTo(r * 0.42f, -r * 0.06f)
        path.close()
        canvas.drawPath(path, p)
        if (police) {
            val blink = ((t * 6f).toInt() % 2 == 0)
            p.color = if (blink) 0xFFEF4444.toInt() else 0xFF38BDF8.toInt()
            canvas.drawRoundRect(RectF(-r * 0.18f, -r * 0.62f, r * 0.18f, -r * 0.44f), r * 0.08f, r * 0.08f, p)
        }
        if (taxi) {
            p.color = 0xFF0F172A.toInt()
            canvas.drawRoundRect(RectF(-r * 0.22f, -r * 0.62f, r * 0.22f, -r * 0.44f), r * 0.06f, r * 0.06f, p)
        }
        drawWheels(canvas, -r * 0.50f, r * 0.50f, r * 0.34f, r * 0.22f, t)
        canvas.restore()
    }

    private fun drawCngAuto(canvas: Canvas, r: Float, t: Float) {
        val bounce = sin(t * 10f) * r * 0.025f
        canvas.save()
        canvas.translate(0f, bounce)
        // Green Bangladeshi CNG canopy
        p.color = 0xFF22C55E.toInt()
        rect.set(-r * 0.72f, -r * 0.56f, r * 0.62f, r * 0.30f)
        canvas.drawRoundRect(rect, r * 0.26f, r * 0.26f, p)
        // Yellow roof band
        p.color = 0xFFFACC15.toInt()
        rect.set(-r * 0.68f, -r * 0.56f, r * 0.56f, -r * 0.30f)
        canvas.drawRoundRect(rect, r * 0.22f, r * 0.22f, p)
        // Side opening / cage bars
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.54f, -r * 0.28f, r * 0.26f, r * 0.06f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.color = 0xFFBAE6FD.toInt()
        rect.set(r * 0.34f, -r * 0.28f, r * 0.56f, r * 0.04f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        drawWheels(canvas, -r * 0.44f, r * 0.44f, r * 0.36f, r * 0.21f, t)
        canvas.restore()
    }

    private fun drawRickshaw(canvas: Canvas, r: Float, t: Float) {
        val bounce = sin(t * 6f) * r * 0.025f
        canvas.save()
        canvas.translate(0f, bounce)
        // Colorful hood
        p.color = 0xFFF43F5E.toInt()
        canvas.drawArc(RectF(-r * 0.76f, -r * 0.62f, r * 0.08f, r * 0.22f), 180f, 180f, true, p)
        p.color = 0xFFFDE047.toInt()
        canvas.drawArc(RectF(-r * 0.62f, -r * 0.48f, -r * 0.04f, r * 0.18f), 180f, 180f, true, p)
        // Frame
        s.color = 0xFF38BDF8.toInt()
        s.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.40f, r * 0.12f, r * 0.48f, r * 0.12f, s)
        canvas.drawLine(r * 0.42f, -r * 0.28f, r * 0.48f, r * 0.26f, s)
        canvas.drawLine(r * 0.26f, -r * 0.30f, r * 0.56f, -r * 0.30f, s)
        drawWheels(canvas, -r * 0.42f, r * 0.52f, r * 0.32f, r * 0.26f, t)
        canvas.restore()
    }

    private fun drawMotorcycle(canvas: Canvas, r: Float, t: Float, accent: Int, scooter: Boolean = false) {
        val bounce = sin(t * 10f) * r * 0.025f
        canvas.save()
        canvas.translate(0f, bounce)
        s.color = accent
        s.strokeWidth = r * 0.14f
        path.reset()
        path.moveTo(-r * 0.56f, r * 0.22f)
        if (scooter) {
            path.lineTo(-r * 0.20f, -r * 0.02f)
            path.lineTo(r * 0.26f, r * 0.18f)
            path.lineTo(r * 0.46f, -r * 0.40f)
        } else {
            path.lineTo(-r * 0.18f, -r * 0.24f)
            path.lineTo(r * 0.32f, -r * 0.22f)
            path.lineTo(r * 0.56f, r * 0.22f)
        }
        canvas.drawPath(path, s)
        s.color = Color.WHITE
        s.strokeWidth = r * 0.08f
        canvas.drawLine(r * 0.26f, -r * 0.42f, r * 0.58f, -r * 0.42f, s)
        drawWheels(canvas, -r * 0.56f, r * 0.56f, r * 0.26f, r * 0.26f, t)
        canvas.restore()
    }

    private fun drawBicycle(canvas: Canvas, r: Float, t: Float, accent: Int) {
        s.color = accent
        s.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.54f, r * 0.22f, -r * 0.06f, -r * 0.22f, s)
        canvas.drawLine(-r * 0.06f, -r * 0.22f, r * 0.36f, -r * 0.22f, s)
        canvas.drawLine(-r * 0.06f, r * 0.22f, -r * 0.06f, -r * 0.22f, s)
        canvas.drawLine(-r * 0.54f, r * 0.22f, -r * 0.06f, r * 0.22f, s)
        canvas.drawLine(r * 0.36f, -r * 0.38f, r * 0.54f, r * 0.22f, s)
        drawWheels(canvas, -r * 0.54f, r * 0.54f, r * 0.22f, r * 0.28f, t)
    }

    private fun drawTrain(canvas: Canvas, r: Float, t: Float, metro: Boolean) {
        val bob = sin(t * 7f) * r * 0.02f
        canvas.save()
        canvas.translate(0f, bob)
        p.color = if (metro) 0xFFECFDF5.toInt() else 0xFFDBEAFE.toInt()
        rect.set(-r * 0.58f, -r * 0.68f, r * 0.58f, r * 0.42f)
        canvas.drawRoundRect(rect, r * 0.26f, r * 0.26f, p)
        p.color = if (metro) 0xFF059669.toInt() else 0xFF1D4ED8.toInt()
        canvas.drawRect(-r * 0.58f, r * 0.08f, r * 0.58f, r * 0.26f, p)
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.42f, -r * 0.48f, r * 0.42f, -r * 0.04f)
        canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, p)
        p.color = 0xFFFDE047.toInt()
        canvas.drawCircle(-r * 0.32f, r * 0.24f, r * 0.08f, p)
        canvas.drawCircle(r * 0.32f, r * 0.24f, r * 0.08f, p)
        // Tracks
        s.color = 0xFF94A3B8.toInt()
        s.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.64f, r * 0.72f, -r * 0.34f, r * 0.46f, s)
        canvas.drawLine(r * 0.64f, r * 0.72f, r * 0.34f, r * 0.46f, s)
        canvas.restore()
    }

    private fun drawBoat(canvas: Canvas, r: Float, t: Float, sail: Boolean) {
        val rock = sin(t * 3.5f) * 6f
        canvas.save()
        canvas.rotate(rock)
        if (sail) {
            p.color = Color.WHITE
            path.reset()
            path.moveTo(0f, -r * 0.78f)
            path.lineTo(r * 0.56f, r * 0.06f)
            path.lineTo(0f, r * 0.06f)
            path.close()
            canvas.drawPath(path, p)
            p.color = 0xFFF43F5E.toInt()
            path.reset()
            path.moveTo(-r * 0.08f, -r * 0.64f)
            path.lineTo(-r * 0.50f, r * 0.06f)
            path.lineTo(-r * 0.08f, r * 0.06f)
            path.close()
            canvas.drawPath(path, p)
        }
        p.color = 0xFFB45309.toInt()
        path.reset()
        path.moveTo(-r * 0.84f, r * 0.12f)
        path.lineTo(r * 0.84f, r * 0.12f)
        path.lineTo(r * 0.56f, r * 0.54f)
        path.lineTo(-r * 0.56f, r * 0.54f)
        path.close()
        canvas.drawPath(path, p)
        canvas.restore()
        // Waves
        s.color = 0xFF38BDF8.toInt()
        s.strokeWidth = r * 0.09f
        canvas.drawLine(-r * 0.86f, r * 0.72f, r * 0.86f, r * 0.72f, s)
    }

    private fun drawLaunchShip(canvas: Canvas, r: Float, t: Float, big: Boolean) {
        val bob = sin(t * 3.5f) * r * 0.04f
        canvas.save()
        canvas.translate(0f, bob)
        // Chimney
        p.color = if (big) 0xFFEF4444.toInt() else 0xFFF59E0B.toInt()
        canvas.drawRect(-r * 0.16f, -r * 0.74f, r * 0.16f, -r * 0.36f, p)
        // Upper decks
        p.color = Color.WHITE
        rect.set(-r * 0.56f, -r * 0.38f, r * 0.56f, r * 0.12f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.color = 0xFF38BDF8.toInt()
        for (i in -1..1) {
            canvas.drawRect(i * r * 0.30f - r * 0.09f, -r * 0.24f, i * r * 0.30f + r * 0.09f, -r * 0.04f, p)
        }
        // Hull
        p.color = if (big) 0xFF1E3A8A.toInt() else 0xFF0284C7.toInt()
        path.reset()
        path.moveTo(-r * 0.84f, r * 0.08f)
        path.lineTo(r * 0.84f, r * 0.08f)
        path.lineTo(r * 0.62f, r * 0.52f)
        path.lineTo(-r * 0.62f, r * 0.52f)
        path.close()
        canvas.drawPath(path, p)
        canvas.restore()
        s.color = 0xFF7DD3FC.toInt()
        s.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.86f, r * 0.70f, r * 0.86f, r * 0.70f, s)
    }

    private fun drawAirplane(canvas: Canvas, r: Float, t: Float) {
        val hover = sin(t * 5f) * r * 0.05f
        canvas.save()
        canvas.translate(0f, hover)
        canvas.rotate(-22f)
        p.color = Color.WHITE
        // Fuselage
        canvas.drawOval(RectF(-r * 0.88f, -r * 0.16f, r * 0.88f, r * 0.16f), p)
        // Wings
        path.reset()
        path.moveTo(r * 0.14f, -r * 0.06f)
        path.lineTo(-r * 0.34f, -r * 0.78f)
        path.lineTo(-r * 0.48f, -r * 0.78f)
        path.lineTo(-r * 0.24f, -r * 0.06f)
        path.close()
        canvas.drawPath(path, p)
        path.reset()
        path.moveTo(r * 0.14f, r * 0.06f)
        path.lineTo(-r * 0.34f, r * 0.78f)
        path.lineTo(-r * 0.48f, r * 0.78f)
        path.lineTo(-r * 0.24f, r * 0.06f)
        path.close()
        canvas.drawPath(path, p)
        // Tail fin
        p.color = 0xFF38BDF8.toInt()
        path.reset()
        path.moveTo(-r * 0.56f, 0f)
        path.lineTo(-r * 0.88f, -r * 0.36f)
        path.lineTo(-r * 0.88f, 0f)
        path.close()
        canvas.drawPath(path, p)
        canvas.restore()
    }

    private fun drawHelicopter(canvas: Canvas, r: Float, t: Float) {
        val bladeW = r * (0.35f + 0.55f * abs(cos(t * 22f)))
        s.color = 0xFFE2E8F0.toInt()
        s.strokeWidth = r * 0.10f
        canvas.drawLine(-bladeW, -r * 0.56f, bladeW, -r * 0.56f, s)
        canvas.drawLine(0f, -r * 0.56f, 0f, -r * 0.26f, s)
        // Tail
        s.color = 0xFF94A3B8.toInt()
        s.strokeWidth = r * 0.14f
        canvas.drawLine(-r * 0.20f, 0f, -r * 0.86f, -r * 0.10f, s)
        // Cabin
        p.color = 0xFF38BDF8.toInt()
        canvas.drawOval(RectF(-r * 0.38f, -r * 0.30f, r * 0.70f, r * 0.32f), p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawArc(RectF(r * 0.02f, -r * 0.24f, r * 0.62f, r * 0.20f), -90f, 110f, true, p)
        // Skids
        s.color = 0xFFCBD5E1.toInt()
        s.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.38f, r * 0.54f, r * 0.56f, r * 0.54f, s)
        canvas.drawLine(-r * 0.10f, r * 0.30f, -r * 0.10f, r * 0.54f, s)
        canvas.drawLine(r * 0.32f, r * 0.30f, r * 0.32f, r * 0.54f, s)
    }

    private fun drawEmergencyVan(canvas: Canvas, r: Float, t: Float, cross: Boolean, fire: Boolean) {
        val blink = ((t * 6f).toInt() % 2 == 0)
        p.color = if (fire) 0xFFEF4444.toInt() else Color.WHITE
        rect.set(-r * 0.88f, -r * 0.38f, r * 0.88f, r * 0.32f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        p.color = if (blink) 0xFFFDE047.toInt() else 0xFFEF4444.toInt()
        canvas.drawRoundRect(RectF(-r * 0.22f, -r * 0.60f, r * 0.18f, -r * 0.38f), r * 0.08f, r * 0.08f, p)
        if (cross) {
            p.color = 0xFFDC2626.toInt()
            canvas.drawRect(-r * 0.42f, -r * 0.20f, -r * 0.26f, r * 0.14f, p)
            canvas.drawRect(-r * 0.52f, -r * 0.11f, -r * 0.16f, r * 0.05f, p)
        }
        if (fire) {
            p.color = 0xFFFDE047.toInt()
            canvas.drawRect(-r * 0.72f, -r * 0.24f, r * 0.10f, -r * 0.10f, p)
        }
        p.color = 0xFFBAE6FD.toInt()
        canvas.drawRoundRect(RectF(r * 0.32f, -r * 0.26f, r * 0.78f, r * 0.04f), r * 0.06f, r * 0.06f, p)
        drawWheels(canvas, -r * 0.48f, r * 0.48f, r * 0.36f, r * 0.22f, t)
    }

    private fun drawVan(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = accent
        rect.set(-r * 0.86f, -r * 0.38f, r * 0.86f, r * 0.30f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        p.color = 0xFFBAE6FD.toInt()
        canvas.drawRoundRect(RectF(r * 0.28f, -r * 0.24f, r * 0.74f, r * 0.04f), r * 0.06f, r * 0.06f, p)
        drawWheels(canvas, -r * 0.48f, r * 0.48f, r * 0.34f, r * 0.22f, t)
    }

    private fun drawTractor(canvas: Canvas, r: Float, t: Float) {
        p.color = 0xFF22C55E.toInt()
        rect.set(-r * 0.56f, -r * 0.56f, r * 0.04f, r * 0.26f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        rect.set(0f, -r * 0.14f, r * 0.76f, r * 0.28f)
        canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.34f, r * 0.28f, r * 0.34f, p)
        canvas.drawCircle(r * 0.52f, r * 0.36f, r * 0.22f, p)
        p.color = 0xFFFDE047.toInt()
        canvas.drawCircle(-r * 0.34f, r * 0.28f, r * 0.16f, p)
        canvas.drawCircle(r * 0.52f, r * 0.36f, r * 0.10f, p)
    }
}
