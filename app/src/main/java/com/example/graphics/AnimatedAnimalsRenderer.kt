package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.data.AnimalsCatalog
import com.example.data.AnimalsCatalog.AnimalHabitat
import com.example.data.AnimalsCatalog.AnimalItem
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Section 9: Animated Animals, Birds, Aquatic & Insects Renderer.
 * Renders lifelike moving creatures directly into the open background scene/environment
 * (ground, water, sky, branch/perch, wall/web) with grazing, walking, tail-wagging,
 * wing-flapping, swimming, slithering, buzzing, firefly glow, and marching ant animations.
 */
object AnimatedAnimalsRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0xFF141824.toInt()
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private val rect = RectF()

    /**
     * Places and animates matched/selected creatures naturally inside [stageZone] by habitat.
     */
    fun drawSceneAnimals(
        canvas: Canvas,
        stageZone: RectF,
        animals: List<AnimalItem>,
        t: Float
    ) {
        if (animals.isEmpty()) return
        animals.forEachIndexed { idx, animal ->
            val scaleBase = (stageZone.height() * 0.24f).coerceIn(38f, 92f)
            val cx: Float
            val cy: Float
            when (animal.habitat) {
                AnimalHabitat.SKY -> {
                    val drift = sin(t * (0.9f + idx * 0.3f) + idx) * stageZone.width() * 0.28f
                    cx = stageZone.centerX() + drift
                    cy = stageZone.top + stageZone.height() * (0.18f + idx * 0.08f) + sin(t * 2.8f + idx) * 10f
                }
                AnimalHabitat.PERCH -> {
                    cx = stageZone.left + stageZone.width() * if (idx % 2 == 0) 0.18f else 0.82f
                    cy = stageZone.top + stageZone.height() * 0.32f
                }
                AnimalHabitat.WALL_WEB -> {
                    cx = stageZone.left + stageZone.width() * if (idx % 2 == 0) 0.16f else 0.84f
                    cy = stageZone.top + stageZone.height() * 0.24f + sin(t * 1.4f + idx) * 8f
                }
                AnimalHabitat.WATER -> {
                    val swim = sin(t * 1.2f + idx) * stageZone.width() * 0.22f
                    cx = stageZone.centerX() + swim
                    cy = stageZone.bottom - scaleBase * 0.42f
                }
                AnimalHabitat.GROUND -> {
                    val walk = sin(t * 0.9f + idx * 1.2f) * stageZone.width() * 0.16f
                    val base = if (idx == 0) stageZone.left + stageZone.width() * 0.22f else stageZone.right - stageZone.width() * 0.22f
                    cx = (base + walk).coerceIn(stageZone.left + scaleBase * 0.55f, stageZone.right - scaleBase * 0.55f)
                    cy = stageZone.bottom - scaleBase * 0.44f
                }
            }
            val facingLeft = animal.habitat in listOf(AnimalHabitat.GROUND, AnimalHabitat.WATER, AnimalHabitat.SKY) &&
                cos(t * (0.9f + idx * 0.3f) + idx) < 0f
            drawAnimal(canvas, animal, cx, cy, scaleBase, t + idx * 0.6f, facingLeft)
        }
    }

    fun drawAnimal(
        canvas: Canvas,
        animal: AnimalItem,
        cx: Float,
        cy: Float,
        size: Float,
        t: Float = 0f,
        facingLeft: Boolean = false
    ) {
        val s = size.coerceAtLeast(24f)
        ink.strokeWidth = (s * 0.036f).coerceIn(1.2f, 3.2f)
        canvas.save()
        canvas.translate(cx, cy)
        if (facingLeft) canvas.scale(-1f, 1f)

        when (animal.key) {
            // === গৃহপালিত ও বন্য চারপেয়ে পশু ===
            "cow", "buffalo", "goat", "sheep", "horse", "donkey", "tiger", "lion",
            "elephant", "giraffe", "deer", "bear", "wolf", "boar", "fox", "dog", "cat", "rabbit", "mongoose" ->
                drawQuadruped(canvas, animal, s, t)

            "monkey", "squirrel" -> drawMonkeyOrSquirrel(canvas, animal, s, t)
            "snake" -> drawSnake(canvas, s, t)
            "rat" -> drawRat(canvas, s, t)
            "bat" -> drawBat(canvas, s, t)

            // === পাখি ===
            "chicken" -> drawChicken(canvas, s, t)
            "duck" -> drawDuck(canvas, s, t)
            "egret" -> drawEgret(canvas, s, t)
            "peacock" -> drawPeacock(canvas, s, t)
            "owl" -> drawOwl(canvas, s, t)
            "pigeon", "crow", "sparrow", "doel", "parrot", "kingfisher", "eagle", "vulture" ->
                drawFlyingOrPerchedBird(canvas, animal, s, t)

            // === জলজ প্রাণী ===
            "fish" -> drawFish(canvas, s, t)
            "crocodile" -> drawCrocodile(canvas, s, t)
            "turtle" -> drawTurtle(canvas, s, t)
            "frog" -> drawFrog(canvas, s, t)
            "crab" -> drawCrab(canvas, s, t)
            "snail" -> drawSnail(canvas, s, t)

            // === পোকামাকড় ===
            "butterfly" -> drawButterfly(canvas, animal, s, t)
            "bee" -> drawBee(canvas, s, t)
            "mosquito_fly" -> drawMosquito(canvas, s, t)
            "cockroach" -> drawCockroach(canvas, s, t)
            "lizard" -> drawLizard(canvas, s, t)
            "ants" -> drawAntsLine(canvas, s, t)
            "grasshopper" -> drawGrasshopper(canvas, s, t)
            "firefly" -> drawFirefly(canvas, s, t)
            "spider" -> drawSpiderWeb(canvas, s, t)
            "worm_leech" -> drawWorm(canvas, s, t)
        }
        canvas.restore()
    }

    private fun drawQuadruped(canvas: Canvas, a: AnimalItem, s: Float, t: Float) {
        val walk = sin(t * (if (a.key == "dog" || a.key == "tiger" || a.key == "horse") 7.5f else 4.2f))
        val wag = sin(t * 8.5f) * s * 0.08f
        val headBob = when (a.key) {
            "cow", "goat", "deer" -> abs(sin(t * 2.2f)) * s * 0.08f
            "giraffe" -> sin(t * 1.8f) * s * 0.03f
            else -> sin(t * 4.5f) * s * 0.025f
        }
        val legLen = if (a.key == "giraffe") s * 0.36f else s * 0.24f
        val bodyY = -legLen * 0.15f
        val bodyRx = if (a.key == "elephant") s * 0.38f else if (a.key == "rabbit" || a.key == "cat") s * 0.24f else s * 0.32f
        val bodyRy = if (a.key == "elephant") s * 0.24f else s * 0.17f

        // Contact shadow
        p.color = 0x44000000; canvas.drawOval(RectF(-bodyRx, s * 0.28f, bodyRx, s * 0.38f), p)

        // Wagging tail
        sp.color = a.primaryHex; sp.strokeWidth = (s * 0.055f).coerceAtLeast(2f)
        canvas.drawLine(-bodyRx * 0.9f, bodyY, -bodyRx * 1.24f, bodyY - s * 0.14f + wag, sp)

        // 4 animated legs
        val legW = if (a.key == "elephant") s * 0.11f else s * 0.065f
        val legXs = floatArrayOf(-bodyRx * 0.62f, -bodyRx * 0.24f, bodyRx * 0.24f, bodyRx * 0.62f)
        legXs.forEachIndexed { i, lx ->
            val swing = if (i % 2 == 0) walk * s * 0.07f else -walk * s * 0.07f
            p.color = if (a.key == "lion" || a.key == "horse" || a.key == "tiger") a.primaryHex else a.primaryHex
            canvas.drawRoundRect(RectF(lx - legW * 0.5f + swing * 0.4f, bodyY + bodyRy * 0.4f, lx + legW * 0.5f + swing, s * 0.32f), 4f, 4f, p)
            canvas.drawRoundRect(RectF(lx - legW * 0.5f + swing * 0.4f, bodyY + bodyRy * 0.4f, lx + legW * 0.5f + swing, s * 0.32f), 4f, 4f, ink)
        }

        // Torso
        p.color = a.primaryHex
        canvas.drawOval(RectF(-bodyRx, bodyY - bodyRy, bodyRx, bodyY + bodyRy), p)
        canvas.drawOval(RectF(-bodyRx, bodyY - bodyRy, bodyRx, bodyY + bodyRy), ink)

        // Signature markings (Royal Bengal Tiger stripes / Deer spots / Cow patches)
        when (a.key) {
            "tiger" -> {
                sp.color = 0xFF0F172A.toInt(); sp.strokeWidth = s * 0.036f
                for (i in -2..2) canvas.drawLine(i * s * 0.10f, bodyY - bodyRy * 0.7f, i * s * 0.10f + s * 0.02f, bodyY + bodyRy * 0.2f, sp)
            }
            "deer", "giraffe" -> {
                p.color = if (a.key == "deer") Color.WHITE else 0xFF92400E.toInt()
                for (i in -2..2) canvas.drawCircle(i * s * 0.09f, bodyY + (i % 2) * s * 0.04f, s * 0.035f, p)
            }
            "cow" -> {
                p.color = a.accentHex
                canvas.drawCircle(-s * 0.08f, bodyY - s * 0.02f, s * 0.09f, p)
                canvas.drawCircle(s * 0.12f, bodyY + s * 0.04f, s * 0.07f, p)
            }
        }

        // Neck + head
        val headX = bodyRx * 0.92f
        val headY = when (a.key) {
            "giraffe" -> bodyY - s * 0.44f + headBob
            "horse", "deer" -> bodyY - s * 0.22f + headBob
            else -> bodyY - s * 0.08f + headBob
        }
        if (a.key == "giraffe" || a.key == "horse" || a.key == "deer") {
            sp.color = a.primaryHex; sp.strokeWidth = s * 0.12f
            canvas.drawLine(bodyRx * 0.56f, bodyY - bodyRy * 0.4f, headX, headY, sp)
        }
        if (a.key == "lion") {
            p.color = 0xFF78350F.toInt(); canvas.drawCircle(headX, headY, s * 0.20f, p); canvas.drawCircle(headX, headY, s * 0.20f, ink)
        }
        val hr = if (a.key == "elephant") s * 0.17f else s * 0.135f
        p.color = a.primaryHex; canvas.drawCircle(headX, headY, hr, p); canvas.drawCircle(headX, headY, hr, ink)

        // Ears / Horns / Trunk
        when (a.key) {
            "elephant" -> {
                p.color = 0xFF475569.toInt()
                canvas.drawOval(RectF(headX - hr * 0.9f, headY - hr * 0.6f, headX - hr * 0.1f, headY + hr * 0.9f), p)
                sp.color = a.primaryHex; sp.strokeWidth = s * 0.09f
                val trunkWave = sin(t * 3.5f) * s * 0.08f
                canvas.drawLine(headX + hr * 0.7f, headY + hr * 0.2f, headX + hr * 1.4f, headY + hr * 1.2f + trunkWave, sp)
                p.color = Color.WHITE; canvas.drawLine(headX + hr * 0.6f, headY + hr * 0.5f, headX + hr * 1.3f, headY + hr * 0.4f, p.apply { strokeWidth = s * 0.04f })
            }
            "cow", "buffalo", "goat" -> {
                sp.color = 0xFFFDE68A.toInt(); sp.strokeWidth = s * 0.04f
                canvas.drawLine(headX - hr * 0.3f, headY - hr * 0.8f, headX - hr * 0.6f, headY - hr * 1.4f, sp)
                canvas.drawLine(headX + hr * 0.3f, headY - hr * 0.8f, headX + hr * 0.6f, headY - hr * 1.4f, sp)
            }
            "rabbit" -> {
                p.color = Color.WHITE
                canvas.drawOval(RectF(headX - hr * 0.5f, headY - hr * 2.1f, headX - hr * 0.1f, headY - hr * 0.5f), p)
                canvas.drawOval(RectF(headX + hr * 0.1f, headY - hr * 2.1f, headX + hr * 0.5f, headY - hr * 0.5f), p)
            }
            else -> {
                p.color = a.primaryHex
                canvas.drawCircle(headX - hr * 0.45f, headY - hr * 0.72f, hr * 0.34f, p)
                canvas.drawCircle(headX + hr * 0.40f, headY - hr * 0.72f, hr * 0.34f, p)
            }
        }
        // Eye
        p.color = Color.WHITE; canvas.drawCircle(headX + hr * 0.38f, headY - hr * 0.12f, hr * 0.24f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(headX + hr * 0.44f, headY - hr * 0.12f, hr * 0.12f, p)
    }

    private fun drawMonkeyOrSquirrel(canvas: Canvas, a: AnimalItem, s: Float, t: Float) {
        val jump = -abs(sin(t * 4.5f)) * s * 0.16f
        canvas.translate(0f, jump)
        sp.color = a.primaryHex; sp.strokeWidth = s * 0.06f
        canvas.drawArc(RectF(-s * 0.44f, -s * 0.16f, -s * 0.08f, s * 0.26f), 90f, 220f, false, sp)
        p.color = a.primaryHex; canvas.drawOval(RectF(-s * 0.18f, -s * 0.08f, s * 0.18f, s * 0.28f), p); canvas.drawOval(RectF(-s * 0.18f, -s * 0.08f, s * 0.18f, s * 0.28f), ink)
        canvas.drawCircle(s * 0.04f, -s * 0.18f, s * 0.16f, p); canvas.drawCircle(s * 0.04f, -s * 0.18f, s * 0.16f, ink)
        p.color = a.accentHex; canvas.drawCircle(s * 0.08f, -s * 0.16f, s * 0.10f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(s * 0.12f, -s * 0.20f, s * 0.03f, p)
    }

    private fun drawSnake(canvas: Canvas, s: Float, t: Float) {
        val sway = sin(t * 5.2f) * s * 0.08f
        path.reset()
        path.moveTo(-s * 0.46f, s * 0.24f)
        path.cubicTo(-s * 0.22f, s * 0.10f + sway, 0f, s * 0.34f - sway, s * 0.24f, s * 0.02f)
        path.quadTo(s * 0.28f, -s * 0.26f, s * 0.16f + sway * 0.4f, -s * 0.32f)
        sp.color = 0xFF15803D.toInt(); sp.strokeWidth = s * 0.13f; canvas.drawPath(path, sp)
        sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = s * 0.04f; canvas.drawPath(path, sp)
        // Cobra hood + flicking tongue
        p.color = 0xFF166534.toInt(); canvas.drawOval(RectF(s * 0.02f, -s * 0.42f, s * 0.34f, -s * 0.12f), p)
        p.color = 0xFFEF4444.toInt()
        if (sin(t * 9f) > 0f) canvas.drawLine(s * 0.28f, -s * 0.28f, s * 0.44f, -s * 0.32f, sp.apply { color = 0xFFEF4444.toInt(); strokeWidth = s * 0.03f })
        p.color = Color.YELLOW; canvas.drawCircle(s * 0.22f, -s * 0.30f, s * 0.03f, p)
    }

    private fun drawRat(canvas: Canvas, s: Float, t: Float) {
        val bob = sin(t * 10f) * s * 0.02f
        sp.color = 0xFFF43F5E.toInt(); sp.strokeWidth = s * 0.035f
        canvas.drawLine(-s * 0.22f, s * 0.10f, -s * 0.44f, s * 0.02f + bob, sp)
        p.color = 0xFF64748B.toInt(); canvas.drawOval(RectF(-s * 0.24f, -s * 0.04f, s * 0.20f, s * 0.22f), p); canvas.drawOval(RectF(-s * 0.24f, -s * 0.04f, s * 0.20f, s * 0.22f), ink)
        p.color = 0xFF64748B.toInt(); canvas.drawCircle(s * 0.12f, -s * 0.06f, s * 0.08f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(s * 0.18f, s * 0.04f, s * 0.025f, p)
    }

    private fun drawBat(canvas: Canvas, s: Float, t: Float) {
        val flap = sin(t * 12f) * s * 0.22f
        p.color = 0xFF1E293B.toInt()
        path.reset()
        path.moveTo(0f, 0f); path.lineTo(-s * 0.48f, -s * 0.20f + flap); path.lineTo(-s * 0.26f, s * 0.14f); path.close()
        canvas.drawPath(path, p)
        path.reset()
        path.moveTo(0f, 0f); path.lineTo(s * 0.48f, -s * 0.20f + flap); path.lineTo(s * 0.26f, s * 0.14f); path.close()
        canvas.drawPath(path, p)
        canvas.drawCircle(0f, 0f, s * 0.14f, p)
        p.color = 0xFFEF4444.toInt(); canvas.drawCircle(-s * 0.05f, -s * 0.02f, s * 0.025f, p); canvas.drawCircle(s * 0.05f, -s * 0.02f, s * 0.025f, p)
    }

    private fun drawChicken(canvas: Canvas, s: Float, t: Float) {
        val peck = abs(sin(t * 5.2f)) * 18f
        canvas.rotate(peck, 0f, s * 0.10f)
        p.color = 0xFFEA580C.toInt(); canvas.drawOval(RectF(-s * 0.24f, -s * 0.08f, s * 0.20f, s * 0.24f), p); canvas.drawOval(RectF(-s * 0.24f, -s * 0.08f, s * 0.20f, s * 0.24f), ink)
        p.color = 0xFFF8FAFC.toInt(); canvas.drawCircle(s * 0.18f, -s * 0.14f, s * 0.12f, p); canvas.drawCircle(s * 0.18f, -s * 0.14f, s * 0.12f, ink)
        p.color = 0xFFDC2626.toInt(); canvas.drawCircle(s * 0.18f, -s * 0.26f, s * 0.06f, p) // comb
        p.color = 0xFFFACC15.toInt(); path.reset(); path.moveTo(s * 0.28f, -s * 0.16f); path.lineTo(s * 0.42f, -s * 0.11f); path.lineTo(s * 0.28f, -s * 0.06f); path.close(); canvas.drawPath(path, p)
        sp.color = 0xFFF59E0B.toInt(); sp.strokeWidth = s * 0.04f; canvas.drawLine(-s * 0.06f, s * 0.22f, -s * 0.06f, s * 0.36f, sp); canvas.drawLine(s * 0.06f, s * 0.22f, s * 0.06f, s * 0.36f, sp)
    }

    private fun drawDuck(canvas: Canvas, s: Float, t: Float) {
        val bob = sin(t * 3.5f) * s * 0.04f
        canvas.translate(0f, bob)
        sp.color = 0x88BAE6FD.toInt(); sp.strokeWidth = s * 0.035f
        canvas.drawLine(-s * 0.42f, s * 0.22f, s * 0.42f, s * 0.22f, sp)
        p.color = Color.WHITE; canvas.drawOval(RectF(-s * 0.28f, -s * 0.04f, s * 0.22f, s * 0.22f), p); canvas.drawOval(RectF(-s * 0.28f, -s * 0.04f, s * 0.22f, s * 0.22f), ink)
        canvas.drawCircle(s * 0.20f, -s * 0.16f, s * 0.12f, p); canvas.drawCircle(s * 0.20f, -s * 0.16f, s * 0.12f, ink)
        p.color = 0xFFF97316.toInt(); canvas.drawOval(RectF(s * 0.28f, -s * 0.18f, s * 0.44f, -s * 0.08f), p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(s * 0.24f, -s * 0.18f, s * 0.028f, p)
    }

    private fun drawEgret(canvas: Canvas, s: Float, t: Float) {
        sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = s * 0.035f
        canvas.drawLine(-s * 0.06f, s * 0.06f, -s * 0.08f, s * 0.38f, sp)
        canvas.drawLine(s * 0.04f, s * 0.06f, s * 0.08f, s * 0.38f, sp)
        p.color = Color.WHITE; canvas.drawOval(RectF(-s * 0.20f, -s * 0.08f, s * 0.16f, s * 0.14f), p); canvas.drawOval(RectF(-s * 0.20f, -s * 0.08f, s * 0.16f, s * 0.14f), ink)
        sp.color = Color.WHITE; sp.strokeWidth = s * 0.07f; canvas.drawLine(s * 0.12f, -s * 0.02f, s * 0.22f, -s * 0.30f, sp)
        p.color = Color.WHITE; canvas.drawCircle(s * 0.24f, -s * 0.32f, s * 0.09f, p)
        p.color = 0xFFF97316.toInt(); path.reset(); path.moveTo(s * 0.30f, -s * 0.34f); path.lineTo(s * 0.50f, -s * 0.28f); path.lineTo(s * 0.30f, -s * 0.24f); path.close(); canvas.drawPath(path, p)
    }

    private fun drawPeacock(canvas: Canvas, s: Float, t: Float) {
        val fan = 0.92f + 0.08f * sin(t * 2.6f)
        p.color = 0xFF10B981.toInt()
        canvas.drawArc(RectF(-s * 0.46f * fan, -s * 0.46f * fan, s * 0.46f * fan, s * 0.32f), 190f, 160f, true, p)
        for (i in -2..2) {
            p.color = 0xFFFACC15.toInt(); canvas.drawCircle(i * s * 0.14f, -s * 0.20f + abs(i) * s * 0.06f, s * 0.055f, p)
            p.color = 0xFF0284C7.toInt(); canvas.drawCircle(i * s * 0.14f, -s * 0.20f + abs(i) * s * 0.06f, s * 0.03f, p)
        }
        p.color = 0xFF0284C7.toInt(); canvas.drawOval(RectF(-s * 0.14f, -s * 0.02f, s * 0.14f, s * 0.28f), p); canvas.drawCircle(0f, -s * 0.12f, s * 0.10f, p)
    }

    private fun drawOwl(canvas: Canvas, s: Float, t: Float) {
        sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.08f; canvas.drawLine(-s * 0.42f, s * 0.32f, s * 0.42f, s * 0.32f, sp)
        p.color = 0xFF78350F.toInt(); canvas.drawOval(RectF(-s * 0.22f, -s * 0.18f, s * 0.22f, s * 0.32f), p); canvas.drawOval(RectF(-s * 0.22f, -s * 0.18f, s * 0.22f, s * 0.32f), ink)
        val blink = sin(t * 2.5f) > -0.90f
        if (blink) {
            p.color = 0xFFFACC15.toInt(); canvas.drawCircle(-s * 0.08f, -s * 0.02f, s * 0.08f, p); canvas.drawCircle(s * 0.08f, -s * 0.02f, s * 0.08f, p)
            p.color = 0xFF0F172A.toInt(); canvas.drawCircle(-s * 0.08f, -s * 0.02f, s * 0.035f, p); canvas.drawCircle(s * 0.08f, -s * 0.02f, s * 0.035f, p)
        }
    }

    private fun drawFlyingOrPerchedBird(canvas: Canvas, a: AnimalItem, s: Float, t: Float) {
        val flap = sin(t * (if (a.key == "eagle" || a.key == "vulture") 4.5f else 11f)) * s * 0.22f
        p.color = a.primaryHex
        path.reset()
        path.moveTo(-s * 0.04f, 0f); path.lineTo(-s * 0.44f, -s * 0.22f + flap); path.lineTo(-s * 0.16f, s * 0.10f); path.close()
        canvas.drawPath(path, p); canvas.drawPath(path, ink)
        path.reset()
        path.moveTo(s * 0.04f, 0f); path.lineTo(s * 0.44f, -s * 0.22f - flap * 0.8f); path.lineTo(s * 0.16f, s * 0.10f); path.close()
        canvas.drawPath(path, p)
        p.color = a.primaryHex; canvas.drawOval(RectF(-s * 0.22f, -s * 0.10f, s * 0.24f, s * 0.16f), p); canvas.drawOval(RectF(-s * 0.22f, -s * 0.10f, s * 0.24f, s * 0.16f), ink)
        p.color = a.accentHex; canvas.drawOval(RectF(-s * 0.08f, -s * 0.02f, s * 0.18f, s * 0.14f), p)
        p.color = 0xFFFACC15.toInt(); path.reset(); path.moveTo(s * 0.22f, -s * 0.04f); path.lineTo(s * 0.38f, s * 0.02f); path.lineTo(s * 0.22f, s * 0.08f); path.close(); canvas.drawPath(path, p)
    }

    private fun drawFish(canvas: Canvas, s: Float, t: Float) {
        val wag = sin(t * 9f) * s * 0.09f
        p.color = 0xFF38BDF8.toInt()
        path.reset(); path.moveTo(-s * 0.24f, 0f); path.lineTo(-s * 0.48f, -s * 0.18f + wag); path.lineTo(-s * 0.48f, s * 0.18f + wag); path.close()
        canvas.drawPath(path, p); canvas.drawPath(path, ink)
        canvas.drawOval(RectF(-s * 0.28f, -s * 0.18f, s * 0.30f, s * 0.18f), p); canvas.drawOval(RectF(-s * 0.28f, -s * 0.18f, s * 0.30f, s * 0.18f), ink)
        p.color = Color.WHITE; canvas.drawCircle(s * 0.14f, -s * 0.04f, s * 0.055f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(s * 0.16f, -s * 0.04f, s * 0.025f, p)
        // Rising water bubble
        p.color = 0x88E0F2FE.toInt(); canvas.drawCircle(s * 0.36f, -((t * 24f) % (s * 0.40f)), s * 0.04f, p)
    }

    private fun drawCrocodile(canvas: Canvas, s: Float, t: Float) {
        p.color = 0xFF166534.toInt()
        canvas.drawRoundRect(RectF(-s * 0.46f, -s * 0.08f, s * 0.46f, s * 0.16f), 10f, 10f, p)
        canvas.drawRoundRect(RectF(-s * 0.46f, -s * 0.08f, s * 0.46f, s * 0.16f), 10f, 10f, ink)
        p.color = 0xFF4ADE80.toInt(); for (i in -3..2) canvas.drawCircle(i * s * 0.12f, -s * 0.10f, s * 0.04f, p)
        p.color = Color.YELLOW; canvas.drawCircle(s * 0.20f, -s * 0.08f, s * 0.035f, p)
    }

    private fun drawTurtle(canvas: Canvas, s: Float, t: Float) {
        p.color = 0xFFD97706.toInt(); canvas.drawArc(RectF(-s * 0.30f, -s * 0.20f, s * 0.26f, s * 0.26f), 180f, 180f, true, p); canvas.drawArc(RectF(-s * 0.30f, -s * 0.20f, s * 0.26f, s * 0.26f), 180f, 180f, true, ink)
        p.color = 0xFF15803D.toInt(); canvas.drawCircle(s * 0.30f, s * 0.02f, s * 0.10f, p); canvas.drawOval(RectF(-s * 0.22f, s * 0.02f, -s * 0.08f, s * 0.16f), p); canvas.drawOval(RectF(s * 0.06f, s * 0.02f, s * 0.20f, s * 0.16f), p)
    }

    private fun drawFrog(canvas: Canvas, s: Float, t: Float) {
        val hop = -abs(sin(t * 4.5f)) * s * 0.22f
        canvas.translate(0f, hop)
        p.color = 0xFF22C55E.toInt(); canvas.drawOval(RectF(-s * 0.26f, -s * 0.10f, s * 0.26f, s * 0.22f), p); canvas.drawOval(RectF(-s * 0.26f, -s * 0.10f, s * 0.26f, s * 0.22f), ink)
        p.color = Color.WHITE; canvas.drawCircle(-s * 0.10f, -s * 0.14f, s * 0.09f, p); canvas.drawCircle(s * 0.10f, -s * 0.14f, s * 0.09f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(-s * 0.10f, -s * 0.14f, s * 0.04f, p); canvas.drawCircle(s * 0.10f, -s * 0.14f, s * 0.04f, p)
    }

    private fun drawCrab(canvas: Canvas, s: Float, t: Float) {
        val snip = sin(t * 7f) * s * 0.05f
        p.color = 0xFFDC2626.toInt(); canvas.drawOval(RectF(-s * 0.26f, -s * 0.12f, s * 0.26f, s * 0.18f), p); canvas.drawOval(RectF(-s * 0.26f, -s * 0.12f, s * 0.26f, s * 0.18f), ink)
        canvas.drawCircle(-s * 0.34f, -s * 0.18f + snip, s * 0.10f, p); canvas.drawCircle(s * 0.34f, -s * 0.18f - snip, s * 0.10f, p)
    }

    private fun drawSnail(canvas: Canvas, s: Float, t: Float) {
        p.color = 0xFFFDE68A.toInt(); canvas.drawRoundRect(RectF(-s * 0.32f, s * 0.06f, s * 0.32f, s * 0.22f), 8f, 8f, p)
        p.color = 0xFF92400E.toInt(); canvas.drawCircle(-s * 0.06f, -s * 0.04f, s * 0.20f, p); canvas.drawCircle(-s * 0.06f, -s * 0.04f, s * 0.20f, ink)
        sp.color = 0xFFFDE68A.toInt(); sp.strokeWidth = s * 0.03f; canvas.drawCircle(-s * 0.06f, -s * 0.04f, s * 0.10f, sp)
    }

    private fun drawButterfly(canvas: Canvas, a: AnimalItem, s: Float, t: Float) {
        val wingX = (0.35f + 0.65f * abs(sin(t * 11f)))
        p.color = a.primaryHex; canvas.drawOval(RectF(-s * 0.38f * wingX, -s * 0.28f, 0f, s * 0.18f), p); canvas.drawOval(RectF(0f, -s * 0.28f, s * 0.38f * wingX, s * 0.18f), p)
        p.color = a.accentHex; canvas.drawCircle(-s * 0.20f * wingX, -s * 0.08f, s * 0.08f, p); canvas.drawCircle(s * 0.20f * wingX, -s * 0.08f, s * 0.08f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(RectF(-s * 0.04f, -s * 0.20f, s * 0.04f, s * 0.20f), 4f, 4f, p)
    }

    private fun drawBee(canvas: Canvas, s: Float, t: Float) {
        canvas.translate(sin(t * 8f) * s * 0.08f, cos(t * 10f) * s * 0.08f)
        p.color = 0xAAFFFFFF.toInt(); canvas.drawOval(RectF(-s * 0.18f, -s * 0.28f, s * 0.02f, -s * 0.04f), p); canvas.drawOval(RectF(0f, -s * 0.28f, s * 0.20f, -s * 0.04f), p)
        p.color = 0xFFFACC15.toInt(); canvas.drawOval(RectF(-s * 0.24f, -s * 0.12f, s * 0.24f, s * 0.14f), p); canvas.drawOval(RectF(-s * 0.24f, -s * 0.12f, s * 0.24f, s * 0.14f), ink)
        p.color = 0xFF0F172A.toInt(); canvas.drawRect(-s * 0.08f, -s * 0.12f, -s * 0.02f, s * 0.14f, p); canvas.drawRect(s * 0.06f, -s * 0.12f, s * 0.12f, s * 0.14f, p)
    }

    private fun drawMosquito(canvas: Canvas, s: Float, t: Float) {
        canvas.translate(sin(t * 16f) * s * 0.14f, cos(t * 13f) * s * 0.12f)
        p.color = 0x88CBD5E1.toInt(); canvas.drawOval(RectF(-s * 0.24f, -s * 0.22f, s * 0.02f, -s * 0.02f), p); canvas.drawOval(RectF(-s * 0.02f, -s * 0.22f, s * 0.24f, -s * 0.02f), p)
        p.color = 0xFF1E293B.toInt(); canvas.drawOval(RectF(-s * 0.18f, -s * 0.06f, s * 0.18f, s * 0.08f), p)
        sp.color = 0xFF0F172A.toInt(); sp.strokeWidth = s * 0.025f; canvas.drawLine(s * 0.18f, 0f, s * 0.34f, s * 0.06f, sp)
    }

    private fun drawCockroach(canvas: Canvas, s: Float, t: Float) {
        p.color = 0xFF78350F.toInt(); canvas.drawOval(RectF(-s * 0.28f, -s * 0.12f, s * 0.28f, s * 0.14f), p); canvas.drawOval(RectF(-s * 0.28f, -s * 0.12f, s * 0.28f, s * 0.14f), ink)
        sp.color = 0xFF451A03.toInt(); sp.strokeWidth = s * 0.025f; canvas.drawLine(s * 0.24f, -s * 0.04f, s * 0.44f, -s * 0.22f, sp); canvas.drawLine(s * 0.24f, s * 0.04f, s * 0.44f, s * 0.22f, sp)
    }

    private fun drawLizard(canvas: Canvas, s: Float, t: Float) {
        val wag = sin(t * 7f) * s * 0.08f
        sp.color = 0xFFD6D3D1.toInt(); sp.strokeWidth = s * 0.08f
        canvas.drawLine(-s * 0.44f, wag, s * 0.20f, 0f, sp)
        p.color = 0xFFD6D3D1.toInt(); canvas.drawOval(RectF(-s * 0.16f, -s * 0.10f, s * 0.22f, s * 0.10f), p); canvas.drawCircle(s * 0.28f, 0f, s * 0.09f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(s * 0.32f, -s * 0.03f, s * 0.025f, p)
    }

    private fun drawAntsLine(canvas: Canvas, s: Float, t: Float) {
        for (i in 0..3) {
            val ax = -s * 0.34f + ((i * s * 0.22f + t * 22f) % (s * 0.72f))
            p.color = 0xFFDC2626.toInt(); canvas.drawCircle(ax, 0f, s * 0.055f, p)
            p.color = 0xFF0F172A.toInt(); canvas.drawCircle(ax - s * 0.06f, 0f, s * 0.045f, p)
        }
    }

    private fun drawGrasshopper(canvas: Canvas, s: Float, t: Float) {
        val hop = -abs(sin(t * 5f)) * s * 0.18f
        canvas.translate(0f, hop)
        p.color = 0xFF65A30D.toInt(); canvas.drawOval(RectF(-s * 0.28f, -s * 0.08f, s * 0.26f, s * 0.12f), p); canvas.drawOval(RectF(-s * 0.28f, -s * 0.08f, s * 0.26f, s * 0.12f), ink)
        sp.color = 0xFF3F6212.toInt(); sp.strokeWidth = s * 0.04f; canvas.drawLine(-s * 0.08f, 0f, -s * 0.22f, -s * 0.22f, sp); canvas.drawLine(-s * 0.22f, -s * 0.22f, -s * 0.32f, s * 0.14f, sp)
    }

    private fun drawFirefly(canvas: Canvas, s: Float, t: Float) {
        val glow = 0.45f + 0.55f * abs(sin(t * 4.5f))
        p.color = Color.argb((glow * 130).toInt(), 253, 224, 71); canvas.drawCircle(0f, 0f, s * 0.34f * glow, p)
        p.color = 0xFFFDE047.toInt(); canvas.drawCircle(0f, 0f, s * 0.12f, p)
    }

    private fun drawSpiderWeb(canvas: Canvas, s: Float, t: Float) {
        sp.color = 0xAAFFFFFF.toInt(); sp.strokeWidth = 1.4f
        for (i in 0..3) {
            val ang = i * Math.PI / 4.0
            canvas.drawLine((-cos(ang) * s * 0.44f).toFloat(), (-sin(ang) * s * 0.44f).toFloat(), (cos(ang) * s * 0.44f).toFloat(), (sin(ang) * s * 0.44f).toFloat(), sp)
        }
        canvas.drawCircle(0f, 0f, s * 0.22f, sp)
        val drop = sin(t * 2.5f) * s * 0.08f
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(0f, drop, s * 0.10f, p)
    }

    private fun drawWorm(canvas: Canvas, s: Float, t: Float) {
        val wv = sin(t * 6f) * s * 0.08f
        sp.color = 0xFF9F1239.toInt(); sp.strokeWidth = s * 0.09f
        path.reset(); path.moveTo(-s * 0.34f, 0f); path.cubicTo(-s * 0.12f, wv, s * 0.12f, -wv, s * 0.34f, 0f)
        canvas.drawPath(path, sp)
    }
}
