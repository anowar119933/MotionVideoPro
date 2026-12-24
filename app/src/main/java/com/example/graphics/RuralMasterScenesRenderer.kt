package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.AgriActionPreset
import com.example.data.CharacterExpression
import com.example.data.ExplicitGender
import com.example.data.ScriptGenderGuard
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Section 16: Dedicated Procedural Animation Renderer for Comprehensive Bangladesh Agriculture,
 * Crop Fields, Fruit/Tea/Betel Orchards, River Life, Boating, Traditional Fishing, Farmhouse Courtyard,
 * and Riverside Wholesale Fish & Vegetable Arot.
 *
 * Strictly obeys [ScriptGenderGuard] on every actor rendered.
 */
object RuralMasterScenesRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private val rect = RectF()

    private fun drawSky(canvas: Canvas, zone: RectF, topHex: Int, botHex: Int) {
        p.shader = LinearGradient(
            zone.left, zone.top, zone.left, zone.top + zone.height() * 0.58f,
            intArrayOf(topHex, botHex), null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(zone, p)
        p.shader = null
        val sunX = zone.right - zone.width() * 0.16f
        val sunY = zone.top + zone.height() * 0.18f
        p.color = 0x55FEF08A; canvas.drawCircle(sunX, sunY, 34f, p)
        p.color = 0xFFFDE047.toInt(); canvas.drawCircle(sunX, sunY, 18f, p)
    }

    /** পাট ক্ষেত ও পানিতে পাট জাগ দেওয়া */
    fun drawJuteRettingScene(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0EA5E9.toInt(), 0xFFFEF3C7.toInt())
        val horizon = zone.top + zone.height() * 0.48f
        // Tall green jute field behind
        p.color = 0xFF3F6212.toInt()
        canvas.drawRect(zone.left, horizon, zone.right, zone.top + zone.height() * 0.68f, p)
        val sway = sin(t * 2.4f) * 6f
        sp.color = 0xFF65A30D.toInt(); sp.strokeWidth = 3.2f
        var x = zone.left + 8f
        while (x < zone.right) {
            canvas.drawLine(x, horizon + 44f, x + sway, horizon - 38f - (x.toInt() % 3) * 8f, sp)
            x += 14f
        }
        // Water retting pond in foreground with submerged golden jute bundles
        val waterTop = zone.top + zone.height() * 0.64f
        p.shader = LinearGradient(
            zone.left, waterTop, zone.left, zone.bottom,
            intArrayOf(0xFF0284C7.toInt(), 0xFF0C4A6E.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(zone.left, waterTop, zone.right, zone.bottom, p)
        p.shader = null
        // Floating golden jute fiber bundles
        for (i in 0..2) {
            val bx = zone.left + zone.width() * (0.46f + i * 0.18f)
            val by = waterTop + 26f + (i % 2) * 16f + sin(t * 2.6f + i) * 3f
            p.color = 0xFFCA8A04.toInt()
            canvas.drawRoundRect(RectF(bx - 32f, by - 9f, bx + 32f, by + 9f), 6f, 6f, p)
            p.color = 0xFF78350F.toInt()
            canvas.drawRect(bx - 4f, by - 9f, bx + 4f, by + 9f, p)
        }
    }

    /** গম, ভুট্টা, আখ, ডাল, মসলা ও আলু তোলার ক্ষেত */
    fun drawWheatSugarcaneSpiceScene(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0284C7.toInt(), 0xFFFEF08A.toInt())
        val horizon = zone.top + zone.height() * 0.48f
        // Warm soil ground
        p.color = 0xFF78350F.toInt()
        canvas.drawRect(zone.left, horizon + 10f, zone.right, zone.bottom, p)
        // Furrowed rows with chili, onions & golden potatoes
        for (r in 0..3) {
            val ry = horizon + 28f + r * ((zone.bottom - horizon - 38f) / 3.4f)
            p.color = 0xFF451A03.toInt()
            canvas.drawRect(zone.left, ry, zone.right, ry + 10f, p)
            for (c in 0..7) {
                val cx = zone.left + 20f + c * ((zone.width() - 40f) / 7.5f)
                p.color = when ((c + r) % 3) {
                    0 -> 0xFFEF4444.toInt() // red chili
                    1 -> 0xFFFACC15.toInt() // potato/turmeric
                    else -> 0xFF22C55E.toInt() // leafy spice
                }
                canvas.drawCircle(cx, ry - 4f, 6.5f, p)
            }
        }
        // Tall sugarcane stalks on right side
        val sway = sin(t * 2.2f) * 5f
        for (i in 0..6) {
            val sx = zone.left + zone.width() * 0.56f + i * 20f
            sp.color = 0xFF84CC16.toInt(); sp.strokeWidth = 5.5f
            canvas.drawLine(sx, horizon + 36f, sx + sway, horizon - 54f, sp)
            p.color = 0xFF15803D.toInt()
            canvas.drawOval(RectF(sx + sway - 14f, horizon - 62f, sx + sway + 14f, horizon - 46f), p)
        }
    }

    /** বাঁশ ও ছনের পানের বরজ */
    fun drawBetelBorojScene(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF38BDF8.toInt(), 0xFFDCFCE7.toInt())
        val ground = zone.top + zone.height() * 0.60f
        p.color = 0xFF166534.toInt(); canvas.drawRect(zone.left, ground, zone.right, zone.bottom, p)
        // Thatch-roof bamboo boroj structure
        val left = zone.left + zone.width() * 0.36f
        val right = zone.right - 12f
        val roofY = zone.top + zone.height() * 0.24f
        p.color = 0xFF92400E.toInt()
        canvas.drawRect(left, roofY, right, roofY + 14f, p)
        p.color = 0xFF78350F.toInt()
        canvas.drawRect(left + 6f, roofY + 14f, right - 6f, ground + 18f, p)
        // Bamboo lattice & bright green heart-shaped betel vines
        sp.color = 0xFFD97706.toInt(); sp.strokeWidth = 2.5f
        var vx = left + 22f
        while (vx < right - 12f) {
            canvas.drawLine(vx, roofY + 14f, vx, ground + 16f, sp)
            for (k in 0..3) {
                val ly = roofY + 26f + k * 24f + sin(t * 2f + vx) * 1.5f
                p.color = if (k % 2 == 0) 0xFF4ADE80.toInt() else 0xFF22C55E.toInt()
                canvas.drawOval(RectF(vx - 10f, ly - 7f, vx + 10f, ly + 7f), p)
            }
            vx += 26f
        }
    }

    /** সিলেটের সবুজ চা বাগান */
    fun drawSylhetTeaGardenScene(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0284C7.toInt(), 0xFFCCFBF1.toInt())
        // Layered undulating green tea hills
        val colors = listOf(0xFF065F46.toInt(), 0xFF047857.toInt(), 0xFF10B981.toInt())
        for (i in 0..2) {
            val baseH = zone.top + zone.height() * (0.42f + i * 0.14f)
            path.reset()
            path.moveTo(zone.left, zone.bottom)
            path.lineTo(zone.left, baseH)
            path.quadTo(
                zone.left + zone.width() * (0.30f + i * 0.14f), baseH - 42f + sin(t * 1.2f + i) * 3f,
                zone.left + zone.width() * 0.62f, baseH + 10f
            )
            path.quadTo(zone.right - 30f, baseH - 34f, zone.right, baseH + 8f)
            path.lineTo(zone.right, zone.bottom)
            path.close()
            p.color = colors[i]; canvas.drawPath(path, p)
        }
        // Shade tree silhouettes
        for (i in 0..1) {
            val tx = zone.left + zone.width() * (0.58f + i * 0.24f)
            val ty = zone.top + zone.height() * 0.56f
            p.color = 0xFF78350F.toInt(); canvas.drawRect(tx - 5f, ty - 44f, tx + 5f, ty + 10f, p)
            p.color = 0xFF14532D.toInt(); canvas.drawOval(RectF(tx - 32f, ty - 62f, tx + 32f, ty - 34f), p)
        }
    }

    /** চরাঞ্চলে তরমুজ ক্ষেত ও খেজুর রসের হাঁড়ি */
    fun drawWatermelonDatePalmScene(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0369A1.toInt(), 0xFFFDE68A.toInt())
        val ground = zone.top + zone.height() * 0.56f
        // Sandy char land
        p.color = 0xFFD97706.toInt(); canvas.drawRect(zone.left, ground, zone.right, zone.bottom, p)
        // Striped green watermelons resting on vines
        for (i in 0..4) {
            val wx = zone.left + zone.width() * (0.40f + i * 0.12f)
            val wy = ground + 26f + (i % 2) * 28f
            p.color = 0xFF065F46.toInt()
            canvas.drawOval(RectF(wx - 20f, wy - 14f, wx + 20f, wy + 14f), p)
            sp.color = 0xFF84CC16.toInt(); sp.strokeWidth = 2.5f
            canvas.drawArc(RectF(wx - 12f, wy - 13f, wx + 12f, wy + 13f), 0f, 180f, false, sp)
        }
        // Date palm tree with clay sap pot (রসের হাঁড়ি) hanging near the crown
        val px = zone.right - zone.width() * 0.18f
        p.color = 0xFF78350F.toInt()
        canvas.drawRect(px - 8f, zone.top + 38f, px + 8f, ground + 28f, p)
        // Palm fronds
        sp.color = 0xFF15803D.toInt(); sp.strokeWidth = 5f
        val sway = sin(t * 2f) * 5f
        for (i in -2..2) {
            canvas.drawLine(px, zone.top + 42f, px + i * 24f + sway, zone.top + 22f + abs(i) * 14f, sp)
        }
        // Clay date juice pot tied to trunk
        p.color = 0xFFC2410C.toInt()
        canvas.drawCircle(px - 14f, zone.top + 68f, 10f, p)
        p.color = 0xFFFEF3C7.toInt()
        canvas.drawOval(RectF(px - 19f, zone.top + 56f, px - 9f, zone.top + 62f), p)
    }

    /** বড় নদী, কাশবন ও রঙিন পালতোলা নৌকা */
    fun drawColorfulSailboatRiver(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0284C7.toInt(), 0xFFBAE6FD.toInt())
        val waterTop = zone.top + zone.height() * 0.48f
        p.shader = LinearGradient(
            zone.left, waterTop, zone.left, zone.bottom,
            intArrayOf(0xFF0284C7.toInt(), 0xFF0C4A6E.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(zone.left, waterTop, zone.right, zone.bottom, p)
        p.shader = null
        // White Kashphul reeds on distant river char
        p.color = 0xFFF1F5F9.toInt()
        for (i in 0..10) {
            val kx = zone.left + zone.width() * 0.04f + i * (zone.width() * 0.09f)
            canvas.drawOval(RectF(kx - 5f, waterTop - 22f + sin(t * 2.5f + i) * 3f, kx + 5f, waterTop + 2f), p)
        }
        // Colorful Bangladeshi sailboat gliding across river
        val bx = zone.left + ((zone.width() * 0.25f + t * 28f) % (zone.width() * 0.85f))
        val by = waterTop + 56f + sin(t * 2.4f) * 5f
        // Hull
        path.reset()
        path.moveTo(bx - 76f, by - 10f); path.lineTo(bx + 76f, by - 10f)
        path.quadTo(bx + 52f, by + 22f, bx, by + 20f)
        path.quadTo(bx - 52f, by + 22f, bx - 76f, by - 10f); path.close()
        p.color = 0xFF78350F.toInt(); canvas.drawPath(path, p)
        // Bright red & gold sail
        sp.color = 0xFF451A03.toInt(); sp.strokeWidth = 4f
        canvas.drawLine(bx, by - 10f, bx, by - 92f, sp)
        path.reset()
        path.moveTo(bx, by - 90f)
        path.quadTo(bx + 56f, by - 58f, bx + 6f, by - 18f)
        path.close()
        p.color = 0xFFDC2626.toInt(); canvas.drawPath(path, p)
        p.color = 0xFFFACC15.toInt()
        canvas.drawRect(bx + 3f, by - 62f, bx + 34f, by - 50f, p)
    }

    /** শান্ত বিল-হাওর, শাপলা ফুল, বাঁশের সাঁকো ও ডিঙি নৌকা */
    fun drawHaorBeelDingiScene(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0F766E.toInt(), 0xFFFEF3C7.toInt())
        val waterTop = zone.top + zone.height() * 0.44f
        p.shader = LinearGradient(
            zone.left, waterTop, zone.left, zone.bottom,
            intArrayOf(0xFF0D9488.toInt(), 0xFF134E4A.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(zone.left, waterTop, zone.right, zone.bottom, p)
        p.shader = null
        // Bamboo bridge (বাঁশের সাঁকো) in background
        sp.color = 0xFF92400E.toInt(); sp.strokeWidth = 5f
        canvas.drawLine(zone.left, waterTop + 8f, zone.right, waterTop + 14f, sp)
        sp.strokeWidth = 3f
        for (i in 0..6) {
            val px = zone.left + 26f + i * (zone.width() / 6.5f)
            canvas.drawLine(px, waterTop - 16f, px, waterTop + 34f, sp)
        }
        // Pink water lilies (শাপলা ফুল) floating on calm water
        for (i in 0..5) {
            val lx = zone.left + zone.width() * (0.40f + i * 0.10f)
            val ly = waterTop + 56f + (i % 2) * 28f + sin(t * 2f + i) * 2f
            p.color = 0xFF16A34A.toInt(); canvas.drawOval(RectF(lx - 14f, ly - 5f, lx + 14f, ly + 5f), p)
            p.color = 0xFFF472B6.toInt(); canvas.drawCircle(lx, ly - 6f, 6.5f, p)
            p.color = 0xFFFDE047.toInt(); canvas.drawCircle(lx, ly - 6f, 2.5f, p)
        }
        // Wooden Dingi boat
        val by = zone.bottom - 38f + sin(t * 2.5f) * 4f
        val bx = zone.left + zone.width() * 0.62f
        path.reset()
        path.moveTo(bx - 64f, by - 10f); path.lineTo(bx + 64f, by - 10f)
        path.quadTo(bx + 40f, by + 18f, bx, by + 16f)
        path.quadTo(bx - 40f, by + 18f, bx - 64f, by - 10f); path.close()
        p.color = 0xFF451A03.toInt(); canvas.drawPath(path, p)
    }

    /** খেয়া নৌকায় যাত্রী ও গরু-ছাগল পারাপার */
    fun drawFerryCrossingScene(canvas: Canvas, zone: RectF, t: Float) {
        drawColorfulSailboatRiver(canvas, zone, t * 0.4f)
        // Larger wooden flat ferry boat carrying cattle & passengers
        val bx = zone.centerX() + zone.width() * 0.10f
        val by = zone.bottom - 36f + sin(t * 2.1f) * 4f
        path.reset()
        path.moveTo(bx - 104f, by - 14f); path.lineTo(bx + 104f, by - 14f)
        path.lineTo(bx + 80f, by + 20f); path.lineTo(bx - 80f, by + 20f); path.close()
        p.color = 0xFF78350F.toInt(); canvas.drawPath(path, p)
        sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 2.5f; canvas.drawPath(path, sp)
        // Small cow silhouette onboard
        p.color = 0xFFF8FAFC.toInt()
        canvas.drawRoundRect(RectF(bx + 18f, by - 46f, bx + 68f, by - 18f), 10f, 10f, p)
        canvas.drawCircle(bx + 14f, by - 42f, 9f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(bx + 36f, by - 32f, 6f, p)
        canvas.drawRect(bx + 26f, by - 18f, bx + 32f, by - 8f, p)
        canvas.drawRect(bx + 54f, by - 18f, bx + 60f, by - 8f, p)
    }

    /** বড় নৌকায় ধান, সবজি ও তরমুজ হাটে নেওয়া */
    fun drawRiverTraderBoatScene(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0284C7.toInt(), 0xFFE0F2FE.toInt())
        val waterTop = zone.top + zone.height() * 0.48f
        p.color = 0xFF0369A1.toInt(); canvas.drawRect(zone.left, waterTop, zone.right, zone.bottom, p)
        val bx = zone.centerX() + zone.width() * 0.08f
        val by = zone.bottom - 38f + sin(t * 2.2f) * 5f
        // Cargo hull piled with golden paddy sacks, green veggies & watermelons
        path.reset()
        path.moveTo(bx - 108f, by - 12f); path.lineTo(bx + 108f, by - 12f)
        path.quadTo(bx + 76f, by + 24f, bx, by + 22f)
        path.quadTo(bx - 76f, by + 24f, bx - 108f, by - 12f); path.close()
        p.color = 0xFF451A03.toInt(); canvas.drawPath(path, p)
        // Cargo mound
        p.color = 0xFFEAB308.toInt(); canvas.drawRoundRect(RectF(bx - 64f, by - 36f, bx - 14f, by - 10f), 6f, 6f, p)
        p.color = 0xFF16A34A.toInt(); canvas.drawCircle(bx + 16f, by - 26f, 16f, p)
        p.color = 0xFF065F46.toInt(); canvas.drawOval(RectF(bx + 36f, by - 36f, bx + 78f, by - 10f), p)
    }

    /** গ্রামীণ খামারবাড়ির বড় উঠান (ধান মাড়াই, খড়ের গাদা ও কুলায় ঝাড়া) */
    fun drawRuralCourtyardScene(canvas: Canvas, zone: RectF, t: Float) {
        drawSky(canvas, zone, 0xFF0284C7.toInt(), 0xFFFEF3C7.toInt())
        val ground = zone.top + zone.height() * 0.56f
        // Warm swept earthen courtyard
        p.color = 0xFFB45309.toInt(); canvas.drawRect(zone.left, ground, zone.right, zone.bottom, p)
        // Golden haystack (খড়ের গাদা)
        val hx = zone.right - zone.width() * 0.22f
        path.reset()
        path.moveTo(hx - 48f, ground + 22f); path.quadTo(hx, ground - 78f, hx + 48f, ground + 22f); path.close()
        p.color = 0xFFEAB308.toInt(); canvas.drawPath(path, p)
        // Drying golden paddy & red chilies spread on woven mat
        p.color = 0xFFFDE047.toInt()
        canvas.drawRoundRect(RectF(zone.centerX() - 48f, ground + 26f, zone.right - 22f, ground + 56f), 8f, 8f, p)
        p.color = 0xFFEF4444.toInt()
        for (i in 0..8) {
            val rx = zone.centerX() - 32f + i * 18f
            canvas.drawCircle(rx, ground + 40f + (i % 2) * 6f, 3.5f, p)
        }
        // Floating golden chaff particles while winnowing
        p.color = 0xCCFEF08A.toInt()
        for (i in 0..5) {
            val fx = zone.left + zone.width() * 0.34f + ((t * 36f + i * 18f) % 80f)
            val fy = ground - 10f + sin(t * 5f + i) * 14f
            canvas.drawCircle(fx, fy, 3f, p)
        }
    }

    /** নদীর পাড়ের পাইকারি মাছের আড়ত ও সবজির মোকাম */
    fun drawRiverFishVegArotScene(
        canvas: Canvas,
        zone: RectF,
        floorY: Float,
        actorH: Float,
        t: Float,
        beat: Float,
        genderHint: ExplicitGender,
        tf: Typeface
    ) {
        drawSky(canvas, zone, 0xFF0369A1.toInt(), 0xFFFDE68A.toInt())
        val waterTop = zone.top + zone.height() * 0.36f
        p.color = 0xFF0284C7.toInt(); canvas.drawRect(zone.left, waterTop, zone.right, zone.top + zone.height() * 0.56f, p)
        // Concrete riverside market deck
        p.color = 0xFF334155.toInt(); canvas.drawRect(zone.left, zone.top + zone.height() * 0.54f, zone.right, zone.bottom, p)

        // Tin shed awning of the Arot
        p.color = 0xFF0E7490.toInt(); canvas.drawRect(zone.left, zone.top + 32f, zone.right, zone.top + 48f, p)

        // Stacks of colorful plastic fish/veg crates & bamboo baskets
        val crateColors = listOf(0xFF0284C7.toInt(), 0xFF16A34A.toInt(), 0xFFEA580C.toInt())
        for (i in 0..2) {
            val cx = zone.centerX() - 42f + i * 54f
            p.color = crateColors[i]
            canvas.drawRoundRect(RectF(cx, floorY - 38f, cx + 44f, floorY - 12f), 5f, 5f, p)
            // Silver fish or bright veggies peeking out
            p.color = if (i == 0) 0xFFE2E8F0.toInt() else if (i == 1) 0xFF4ADE80.toInt() else 0xFFFACC15.toInt()
            canvas.drawOval(RectF(cx + 6f, floorY - 46f, cx + 38f, floorY - 34f), p)
        }

        // Boat/Truck icon silhouette on background horizon
        p.color = 0xFF1E293B.toInt()
        canvas.drawRoundRect(RectF(zone.right - 92f, waterTop + 8f, zone.right - 14f, waterTop + 34f), 5f, 5f, p)

        val traderId = ScriptGenderGuard.enforceRoleGender("shopkeeper", genderHint)
        val workerId = ScriptGenderGuard.enforceRoleGender("launch_coolie", genderHint)
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(workerId),
            zone.left + zone.width() * 0.20f, floorY - actorH * 0.46f, actorH,
            t, beat, CharacterExpression.WORKING_ACTION, isWalking = true, isSpeaking = false, heldPropKey = "plastic_crate"
        )
        FullBodyCharacterRig.drawFullBody(
            canvas, FullBodyCharacterRig.findById(traderId),
            zone.left + zone.width() * 0.80f, floorY - actorH * 0.46f, actorH,
            t + 0.5f, beat, CharacterExpression.HAPPY, isWalking = false, isSpeaking = true, heldPropKey = "invoice_ledger"
        )

        p.typeface = tf; p.isFakeBoldText = true; p.textSize = 10.5f
        p.color = 0xFFFACC15.toInt(); p.textAlign = Paint.Align.CENTER
        canvas.drawText("মাছের আড়ত ও সবজির মোকাম", zone.centerX(), zone.top + 66f, p)
    }

    /** Helper mapping Section 16 actions to crisp pose/expression/prop combinations */
    fun resolveExtraActionProp(action: AgriActionPreset): Pair<CharacterExpression, String>? = when (action) {
        AgriActionPreset.POWER_TILLER_TRACTOR -> CharacterExpression.WORKING_ACTION to "walking_stick"
        AgriActionPreset.IRRIGATION_PUMP -> CharacterExpression.HAPPY to "bucket_mug"
        AgriActionPreset.THRESH_WINNOW_DRY -> CharacterExpression.WORKING_ACTION to "bamboo_kula"
        AgriActionPreset.ROW_BOAT_OAR_POLE -> CharacterExpression.WORKING_ACTION to "wooden_oar"
        AgriActionPreset.FISHING_POLO_DHARMA -> CharacterExpression.WORKING_ACTION to "bamboo_polo"
        AgriActionPreset.FISHING_ROD_ANGLING -> CharacterExpression.HAPPY to "fishing_rod"
        AgriActionPreset.CARRY_BAAN_BAMBOO -> CharacterExpression.WORKING_ACTION to "paddy_sheaf"
        else -> null
    }
}
