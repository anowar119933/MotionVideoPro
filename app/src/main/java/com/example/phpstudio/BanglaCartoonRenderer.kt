package com.example.phpstudio

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Bold-outlined 2D Bangladeshi Cartoon Character & Clean Scenic Backdrop Renderer
 * styled faithfully after the user's attached reference images:
 * - Thick dark crisp outlines, warm South Asian skin tones, rosy cheek blush
 * - Large expressive sclera+iris+catchlight eyes & dynamic expression brows
 * - Authentic Bangladeshi clothing: plaid woven lungi, bordered sari + ghomta, panjabi, white tupi + beard + glasses, vests, sunglasses
 * - Animated tears (crying), sweat drop (worried/shocked), beat-reactive lip-sync mouth, waving/pointing arms
 * - Ultra-clean, crisp flat-vector scenic backgrounds (zero noisy grid lines or cluttered mosaics)
 */
object BanglaCartoonRenderer {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private const val INK = 0xFF1F1A17.toInt()

    /**
     * Draws an ultra-clean, crisp, uncluttered scenic or studio background matching the slide mood.
     * No noisy grid lines or messy mosaic text—bright, sharp, and immediately readable.
     */
    fun drawCleanScenicBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        backdrop: StudioBackdropPalette,
        theme: PhpStudioTheme,
        sceneHint: String,
        timeSec: Float,
        beatLevel: Float
    ) {
        val hay = sceneHint.lowercase()
        val isVillage = listOf("গ্রাম", "বাড়ি", "বাড়ি", "উঠান", "খামার", "কৃষক", "ফসল", "মাঠ", "village", "farm", "home", "rural", "hut").any { hay.contains(it) }
        val isFlagScene = listOf("বাংলাদেশ", "পতাকা", "স্বাধীন", "বিজয়", "বিজয়", "দেশ", "bangladesh", "flag", "nation").any { hay.contains(it) }
        val isCityOffice = listOf("অফিস", "শহর", "দোকান", "বাজার", "মার্কেট", "ফ্যাক্টরি", "office", "city", "shop", "market", "business").any { hay.contains(it) }

        when {
            isVillage || isFlagScene -> {
                // Crisp sky gradient (inspired by Images 1, 4, 5)
                fill.shader = LinearGradient(0f, 0f, 0f, h * 0.62f, 0xFF7FD3FA.toInt(), 0xFFD9F3FF.toInt(), Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, fill); fill.shader = null

                // Warm sun + gentle drifting clean clouds
                val sunX = w * 0.80f; val sunY = h * 0.16f
                fill.color = 0xFFFDE047.toInt(); canvas.drawCircle(sunX, sunY, min(w, h) * 0.068f, fill)
                stroke.color = 0xFFF59E0B.toInt(); stroke.strokeWidth = max(2f, min(w, h) * 0.004f)
                canvas.drawCircle(sunX, sunY, min(w, h) * 0.068f, stroke)

                val cloudDrift = (timeSec * 8f) % (w * 0.25f)
                drawCleanCloud(canvas, w * 0.22f + cloudDrift * 0.3f, h * 0.18f, min(w, h) * 0.055f)
                drawCleanCloud(canvas, w * 0.72f - cloudDrift * 0.2f, h * 0.22f, min(w, h) * 0.048f)

                // Soft rolling green hills
                val hill = Path().apply {
                    moveTo(0f, h * 0.64f)
                    quadTo(w * 0.25f, h * 0.48f, w * 0.56f, h * 0.60f)
                    quadTo(w * 0.82f, h * 0.46f, w, h * 0.60f)
                    lineTo(w, h); lineTo(0f, h); close()
                }
                fill.color = if (isFlagScene) 0xFF4ADE80.toInt() else 0xFF86C96E.toInt()
                canvas.drawPath(hill, fill)
                stroke.color = INK; stroke.strokeWidth = max(2f, min(w, h) * 0.003f); canvas.drawPath(hill, stroke)

                // Crisp foreground field / warm village courtyard ground
                val groundY = h * 0.64f
                fill.shader = LinearGradient(
                    0f, groundY, 0f, h,
                    if (isFlagScene) 0xFF22A055.toInt() else 0xFFEAC88F.toInt(),
                    if (isFlagScene) 0xFF15803D.toInt() else 0xFFD9AE6E.toInt(),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, groundY, w, h, fill); fill.shader = null
                stroke.color = INK; stroke.strokeWidth = max(2f, min(w, h) * 0.0032f)
                canvas.drawLine(0f, groundY, w, groundY, stroke)

                // Simple round trees on far edges (Image 4 style)
                drawCleanTree(canvas, w * 0.09f, groundY, min(w, h) * 0.095f)
                drawCleanTree(canvas, w * 0.91f, groundY, min(w, h) * 0.090f)

                if (isVillage) {
                    // Clean Bangladeshi thatched/tin house on background horizon (Image 1 & 5 style)
                    drawVillageHouse(canvas, w * 0.50f, groundY, min(w, h) * 0.24f)
                }
            }

            isCityOffice -> {
                // Ultra-clean daylight studio sky + soft modern skyline horizon + crisp floor
                val top = if (theme.isDark) 0xFF1E3A5F.toInt() else 0xFFE0F2FE.toInt()
                val mid = if (theme.isDark) 0xFF334155.toInt() else 0xFFF8FAFC.toInt()
                fill.shader = LinearGradient(0f, 0f, 0f, h * 0.72f, top, mid, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, fill); fill.shader = null

                val horizonY = h * 0.72f
                val bCols = if (theme.isDark) 0xFF1E293B.toInt() else 0xFFCBD5E1.toInt()
                val bHeights = floatArrayOf(0.18f, 0.28f, 0.14f, 0.34f, 0.22f, 0.26f, 0.16f, 0.30f)
                val bw = w / bHeights.size
                bHeights.forEachIndexed { i, hf ->
                    fill.color = bCols
                    canvas.drawRect(RectF(i * bw + bw * 0.08f, horizonY - h * hf, (i + 1) * bw - bw * 0.08f, horizonY), fill)
                }
                fill.color = if (theme.isDark) 0xFF0F172A.toInt() else 0xFFE2E8F0.toInt()
                canvas.drawRect(0f, horizonY, w, h, fill)
                stroke.color = withAlpha(theme.primary, 130); stroke.strokeWidth = 2.5f
                canvas.drawLine(0f, horizonY, w, horizonY, stroke)
            }

            else -> {
                // Ultra-clean modern luminous studio backdrop — zero noisy grid lines or mosaic clutter!
                val top = if (theme == PhpStudioTheme.LIGHT_CLEAN) 0xFFF8FAFC.toInt() else backdrop.topColor
                val mid = if (theme == PhpStudioTheme.LIGHT_CLEAN) 0xFFEEF2FF.toInt() else backdrop.midColor
                val bot = if (theme == PhpStudioTheme.LIGHT_CLEAN) 0xFFE2E8F0.toInt() else backdrop.bottomColor
                fill.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(top, mid, bot), floatArrayOf(0f, 0.56f, 1f), Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, fill); fill.shader = null

                // Clean studio floor sweep line for grounded realism
                val floorY = h * 0.78f
                fill.shader = LinearGradient(
                    0f, floorY, 0f, h,
                    withAlpha(theme.primary, if (backdrop.isDark && theme != PhpStudioTheme.LIGHT_CLEAN) 24 else 18),
                    withAlpha(0xFF000000.toInt(), if (backdrop.isDark && theme != PhpStudioTheme.LIGHT_CLEAN) 50 else 16),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, floorY, w, h, fill); fill.shader = null

                // Soft clean studio light halo (very subtle, crystal clear)
                val gx = w * (0.50f + 0.08f * sin(timeSec * 0.4f))
                val gy = h * 0.48f
                val gr = max(w, h) * (0.48f + beatLevel * 0.04f)
                fill.shader = android.graphics.RadialGradient(
                    gx, gy, gr,
                    withAlpha(theme.primary, if (backdrop.isDark && theme != PhpStudioTheme.LIGHT_CLEAN) 48 else 28),
                    Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(gx, gy, gr, fill); fill.shader = null
            }
        }
    }

    /**
     * Draws a bold-outlined Bangladeshi 2D cartoon character faithfully styled after the user's
     * reference images (lungi/sari/ghomta/panjabi/tupi/glasses, big expressive eyes, blush, tears/sweat, lip-sync).
     */
    fun drawCartoonCharacter(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        height: Float,
        spec: BlueprintCartoonSpec,
        accentColor: Int,
        timeSec: Float,
        beatLevel: Float,
        enterScale: Float = 1f,
        isSecondary: Boolean = false,
        isWalking: Boolean = false,
        facingLeft: Boolean = false,
        showRolePill: Boolean = false
    ) {
        if (enterScale <= 0.02f) return
        val roleHay = "${spec.type} ${spec.role}".lowercase()
        val isWoman = listOf("woman", "mother", "mom", "wife", "sister", "aunt", "lady", "girl", "female", "মা", "স্ত্রী", "বোন", "নারী", "মেয়ে", "মেয়ে", "খালা", "ভাবী", "দাদি", "নানি").any { roleHay.contains(it) }
        val isElder = listOf("elder", "old", "imam", "grandpa", "uncle", "বাবা", "বৃদ্ধ", "দাদা", "নানা", "ইমাম", "হুজুর", "মুরব্বি", "চাচা").any { roleHay.contains(it) }
        val isCoolLeader = listOf("leader", "boss", "hero", "নেতা", "সাহেব", "বস").any { roleHay.contains(it) }
        val isAngryScene = spec.expression.lowercase().let { it.contains("ang") || it.contains("mad") || it.contains("রাগ") }
        val isCryScene = spec.expression.lowercase().let { it.contains("cry") || it.contains("sad") || it.contains("কান্না") || it.contains("দুঃখ") }
        val isShockScene = spec.expression.lowercase().let { it.contains("shock") || it.contains("surpris") || it.contains("worr") || it.contains("চমক") || it.contains("ভয়") }
        val isHappyScene = spec.expression.lowercase().let { it.contains("happy") || it.contains("smile") || it.contains("joy") || it.contains("খুশি") }

        val walkStride = if (isWalking) sin(timeSec * 7.5f) else 0f
        val bob = if (isWalking) -abs(walkStride) * height * 0.022f else sin(timeSec * (if (isSecondary) 2.2f else 3.0f)) * height * 0.012f
        val talkOpen = (0.14f + beatLevel * 0.86f * abs(sin(timeSec * 10f))).coerceIn(0.08f, 1f)
        val u = height / 100f // normalized unit (character stands from -50u top to +50u feet)
        val olW = max(2.2f, u * 1.45f)

        canvas.save()
        canvas.translate(cx, cy + bob)
        canvas.scale(if (facingLeft) -enterScale else enterScale, enterScale)

        // Soft elliptical floor contact shadow (matching Images 2, 3, 4)
        fill.color = 0x3D000000
        canvas.drawOval(RectF(-20f * u, 45f * u, 20f * u, 52f * u), fill)

        val skin = when {
            isWoman -> 0xFFF3C6A2.toInt()
            isElder -> 0xFFD99E73.toInt()
            isSecondary -> 0xFFC98B5E.toInt()
            else -> 0xFFE3AC82.toInt()
        }
        val shirtColor = when {
            isWoman -> 0xFFDC2626.toInt()
            isElder -> 0xFFF5F5DC.toInt()
            isCoolLeader -> 0xFF1D4ED8.toInt()
            isSecondary -> 0xFF0EA5E9.toInt()
            accentColor != 0 -> accentColor
            else -> 0xFF14B8A6.toInt()
        }
        val lowerColor = if (isWoman) 0xFF0F766E.toInt() else if (isSecondary) 0xFF1E3A8A.toInt() else 0xFF065F46.toInt()

        stroke.color = INK; stroke.strokeWidth = olW

        // === 1. Ghomta / Sari Back Hood (for Bangladeshi woman, Images 3 & 5) ===
        if (isWoman) {
            val ghomta = Path().apply {
                moveTo(-18f * u, -24f * u)
                quadTo(-20f * u, -50f * u, 0f, -50f * u)
                quadTo(20f * u, -50f * u, 18f * u, -24f * u)
                lineTo(16f * u, -4f * u)
                lineTo(-16f * u, -4f * u)
                close()
            }
            fill.color = lowerColor; canvas.drawPath(ghomta, fill)
            canvas.drawPath(ghomta, stroke)
        }

        // === 2. Legs / Shoes & Lungi or Sari (with walking swing when isWalking) ===
        val leftShoeShiftX = walkStride * 5.2f * u
        val rightShoeShiftX = -walkStride * 5.2f * u
        val leftShoeLiftY = -abs(walkStride.coerceAtLeast(0f)) * 2.5f * u
        val rightShoeLiftY = -abs((-walkStride).coerceAtLeast(0f)) * 2.5f * u
        // Shoes
        fill.color = 0xFF451A03.toInt()
        val lShoe = RectF(-13f * u + leftShoeShiftX, 42f * u + leftShoeLiftY, -2f * u + leftShoeShiftX, 48f * u + leftShoeLiftY)
        val rShoe = RectF(2f * u + rightShoeShiftX, 42f * u + rightShoeLiftY, 13f * u + rightShoeShiftX, 48f * u + rightShoeLiftY)
        canvas.drawRoundRect(lShoe, 3f * u, 3f * u, fill)
        canvas.drawRoundRect(lShoe, 3f * u, 3f * u, stroke)
        canvas.drawRoundRect(rShoe, 3f * u, 3f * u, fill)
        canvas.drawRoundRect(rShoe, 3f * u, 3f * u, stroke)

        if (isWoman) {
            // Long Sari lower skirt with border trim
            val sari = RectF(-15f * u, 14f * u, 15f * u, 44f * u)
            fill.color = lowerColor; canvas.drawRoundRect(sari, 3f * u, 3f * u, fill)
            // Golden bottom border
            fill.color = 0xFFFACC15.toInt()
            canvas.drawRect(RectF(sari.left, sari.bottom - 4f * u, sari.right, sari.bottom), fill)
            canvas.drawRoundRect(sari, 3f * u, 3f * u, stroke)
            // Subtle sari pleat lines
            stroke.strokeWidth = max(1.2f, u * 0.7f)
            canvas.drawLine(-5f * u, 16f * u, -6f * u, 42f * u, stroke)
            canvas.drawLine(5f * u, 16f * u, 6f * u, 42f * u, stroke)
            stroke.strokeWidth = olW
        } else if (isCoolLeader) {
            // Crisp dark trousers
            fill.color = 0xFF1F2937.toInt()
            val leftLeg = RectF(-12f * u, 18f * u, -1.5f * u, 43f * u)
            val rightLeg = RectF(1.5f * u, 18f * u, 12f * u, 43f * u)
            canvas.drawRect(leftLeg, fill); canvas.drawRect(leftLeg, stroke)
            canvas.drawRect(rightLeg, fill); canvas.drawRect(rightLeg, stroke)
        } else {
            // Authentic woven plaid LUNGI (Images 3 & 5!)
            val lungi = RectF(-14.5f * u, 16f * u, 14.5f * u, 43f * u)
            canvas.save()
            canvas.clipRect(lungi)
            fill.color = lowerColor; canvas.drawRect(lungi, fill)
            // Checkered light woven stripes
            fill.color = 0x70FFFFFF
            var lx = lungi.left + 3f * u
            while (lx < lungi.right) {
                canvas.drawRect(RectF(lx, lungi.top, lx + 2.2f * u, lungi.bottom), fill)
                lx += 7f * u
            }
            var ly = lungi.top + 3f * u
            while (ly < lungi.bottom) {
                canvas.drawRect(RectF(lungi.left, ly, lungi.right, ly + 2.2f * u), fill)
                ly += 7f * u
            }
            canvas.restore()
            canvas.drawRect(lungi, stroke)
        }

        // === 3. Torso (Shirt / Panjabi / Blouse + Diagonal Sari Aanchal) ===
        val torso = RectF(-16f * u, -8f * u, 16f * u, 20f * u)
        fill.color = shirtColor; canvas.drawRoundRect(torso, 8f * u, 8f * u, fill)
        canvas.drawRoundRect(torso, 8f * u, 8f * u, stroke)

        if (isWoman) {
            // Red/contrast diagonal aanchal across sari blouse
            val aanchal = Path().apply {
                moveTo(-14f * u, -6f * u)
                lineTo(-4f * u, -6f * u)
                lineTo(15f * u, 19f * u)
                lineTo(4f * u, 19f * u)
                close()
            }
            fill.color = lowerColor; canvas.drawPath(aanchal, fill)
            stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = max(1.5f, u * 1.0f)
            canvas.drawLine(-14f * u, -6f * u, 4f * u, 19f * u, stroke)
            stroke.color = INK; stroke.strokeWidth = olW
        } else {
            // Panjabi / shirt center placket + buttons
            stroke.strokeWidth = max(1.2f, u * 0.7f)
            canvas.drawLine(0f, -8f * u, 0f, 18f * u, stroke)
            fill.color = 0xFFFACC15.toInt()
            for (b in 0..2) {
                canvas.drawCircle(0f, (-2f + b * 6f) * u, 1.4f * u, fill)
            }
            stroke.strokeWidth = olW
        }

        // === 4. Expressive Arms & Hands ===
        val armWave = if (isHappyScene) -24f * u else sin(timeSec * 3.8f) * 7f * u
        val walkArmSwing = walkStride * 28f
        // Left arm
        fill.color = shirtColor
        canvas.save(); canvas.translate(-15f * u, -2f * u)
        canvas.rotate(if (isHappyScene) 135f else 18f + walkArmSwing)
        canvas.drawRoundRect(RectF(-4f * u, 0f, 4f * u, 22f * u), 4f * u, 4f * u, fill)
        canvas.drawRoundRect(RectF(-4f * u, 0f, 4f * u, 22f * u), 4f * u, 4f * u, stroke)
        fill.color = skin; canvas.drawCircle(0f, 23f * u, 4.2f * u, fill); canvas.drawCircle(0f, 23f * u, 4.2f * u, stroke)
        canvas.restore()

        // Right arm (talking/pointing emphasis, walking swing, or cheerful raised!)
        fill.color = shirtColor
        canvas.save(); canvas.translate(15f * u, -2f * u)
        canvas.rotate(if (isHappyScene) -135f else if (isWalking) (-12f - walkArmSwing) else (-24f + armWave * 1.4f))
        canvas.drawRoundRect(RectF(-4f * u, 0f, 4f * u, 22f * u), 4f * u, 4f * u, fill)
        canvas.drawRoundRect(RectF(-4f * u, 0f, 4f * u, 22f * u), 4f * u, 4f * u, stroke)
        fill.color = skin; canvas.drawCircle(0f, 23f * u, 4.2f * u, fill); canvas.drawCircle(0f, 23f * u, 4.2f * u, stroke)
        canvas.restore()

        // === 5. Neck ===
        fill.color = skin
        canvas.drawRect(RectF(-4.5f * u, -14f * u, 4.5f * u, -6f * u), fill)
        canvas.drawRect(RectF(-4.5f * u, -14f * u, 4.5f * u, -6f * u), stroke)

        // === 6. Head & Ears (warm Bangladeshi face, bold dark outline!) ===
        val headCy = -28f * u
        val headRx = 15.5f * u
        val headRy = 16.5f * u
        // Ears
        fill.color = skin
        canvas.drawCircle(-headRx, headCy + 2f * u, 4.2f * u, fill); canvas.drawCircle(-headRx, headCy + 2f * u, 4.2f * u, stroke)
        canvas.drawCircle(headRx, headCy + 2f * u, 4.2f * u, fill); canvas.drawCircle(headRx, headCy + 2f * u, 4.2f * u, stroke)
        // Face oval
        canvas.drawOval(RectF(-headRx, headCy - headRy, headRx, headCy + headRy), fill)
        canvas.drawOval(RectF(-headRx, headCy - headRy, headRx, headCy + headRy), stroke)

        // Soft rosy cheek blush (matching Images 2 & 5!)
        fill.color = 0x3DF43F5E
        canvas.drawOval(RectF(-11.5f * u, headCy + 2f * u, -5.5f * u, headCy + 6f * u), fill)
        canvas.drawOval(RectF(5.5f * u, headCy + 2f * u, 11.5f * u, headCy + 6f * u), fill)

        // === 7. Hair / White Tupi / Ghomta Front Border ===
        when {
            isElder -> {
                // White Islamic tupi skull cap (Images 3 & 5!)
                val tupi = Path().apply {
                    moveTo(-14.5f * u, headCy - 5f * u)
                    quadTo(-14f * u, headCy - 20f * u, 0f, headCy - 20f * u)
                    quadTo(14f * u, headCy - 20f * u, 14.5f * u, headCy - 5f * u)
                    close()
                }
                fill.color = 0xFFFFFFFF.toInt(); canvas.drawPath(tupi, fill); canvas.drawPath(tupi, stroke)
                // Neat white beard
                val beard = Path().apply {
                    moveTo(-13f * u, headCy + 6f * u)
                    quadTo(0f, headCy + 23f * u, 13f * u, headCy + 6f * u)
                    quadTo(0f, headCy + 14f * u, -13f * u, headCy + 6f * u)
                    close()
                }
                fill.color = 0xFFE5E7EB.toInt(); canvas.drawPath(beard, fill); canvas.drawPath(beard, stroke)
            }
            isWoman -> {
                // Dark parted hair framed nicely inside colorful ghomta
                fill.color = 0xFF1C1917.toInt()
                canvas.drawArc(RectF(-headRx + 0.5f * u, headCy - headRy, headRx - 0.5f * u, headCy - 2f * u), 180f, 180f, true, fill)
                // Red bindi dot
                fill.color = 0xFFDC2626.toInt()
                canvas.drawCircle(0f, headCy - 6f * u, 1.5f * u, fill)
                // Gold ghomta border
                stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = max(1.6f, u * 1.1f)
                canvas.drawArc(RectF(-17f * u, -47f * u, 17f * u, -12f * u), 185f, 170f, false, stroke)
                stroke.color = INK; stroke.strokeWidth = olW
            }
            else -> {
                // Thick dark cartoon hair (Images 1, 2, 4, 5)
                fill.color = 0xFF1C1917.toInt()
                val hair = Path().apply {
                    moveTo(-16f * u, headCy - 2f * u)
                    quadTo(-18f * u, headCy - 22f * u, 0f, headCy - 22f * u)
                    quadTo(18f * u, headCy - 22f * u, 16f * u, headCy - 2f * u)
                    quadTo(6f * u, headCy - 11f * u, -16f * u, headCy - 2f * u)
                    close()
                }
                canvas.drawPath(hair, fill); canvas.drawPath(hair, stroke)
            }
        }

        // === 8. Large Expressive Cartoon Eyes + Brows (matching all 5 images!) ===
        val eyeY = headCy - 1.5f * u
        val eyeDx = 6.2f * u
        if (isCoolLeader) {
            // Iconic dark sunglasses (Image 4!)
            fill.color = 0xFF0F172A.toInt()
            canvas.drawRoundRect(RectF(-12f * u, eyeY - 4f * u, -1.5f * u, eyeY + 4.5f * u), 2.5f * u, 2.5f * u, fill)
            canvas.drawRoundRect(RectF(1.5f * u, eyeY - 4f * u, 12f * u, eyeY + 4.5f * u), 2.5f * u, 2.5f * u, fill)
            stroke.strokeWidth = max(1.8f, u * 1.2f)
            canvas.drawLine(-1.5f * u, eyeY, 1.5f * u, eyeY, stroke)
            stroke.strokeWidth = olW
            // White glint
            stroke.color = 0x80FFFFFF.toInt(); stroke.strokeWidth = u * 1.0f
            canvas.drawLine(-9f * u, eyeY - 2f * u, -6f * u, eyeY + 2f * u, stroke)
            stroke.color = INK; stroke.strokeWidth = olW
        } else {
            // Big white sclera
            fill.color = Color.WHITE
            canvas.drawOval(RectF(-eyeDx - 4.4f * u, eyeY - 4.6f * u, -eyeDx + 4.4f * u, eyeY + 4.6f * u), fill)
            canvas.drawOval(RectF(eyeDx - 4.4f * u, eyeY - 4.6f * u, eyeDx + 4.4f * u, eyeY + 4.6f * u), fill)
            stroke.strokeWidth = max(1.5f, u * 0.9f)
            canvas.drawOval(RectF(-eyeDx - 4.4f * u, eyeY - 4.6f * u, -eyeDx + 4.4f * u, eyeY + 4.6f * u), stroke)
            canvas.drawOval(RectF(eyeDx - 4.4f * u, eyeY - 4.6f * u, eyeDx + 4.4f * u, eyeY + 4.6f * u), stroke)
            // Dark iris + white catchlight dot
            fill.color = 0xFF1F1A17.toInt()
            canvas.drawCircle(-eyeDx, eyeY + 0.5f * u, 2.4f * u, fill)
            canvas.drawCircle(eyeDx, eyeY + 0.5f * u, 2.4f * u, fill)
            fill.color = Color.WHITE
            canvas.drawCircle(-eyeDx - 0.8f * u, eyeY - 0.7f * u, 0.9f * u, fill)
            canvas.drawCircle(eyeDx - 0.8f * u, eyeY - 0.7f * u, 0.9f * u, fill)

            // Elder round wire glasses (Images 1 & 3!)
            if (isElder) {
                stroke.color = 0xFF78350F.toInt(); stroke.strokeWidth = max(1.4f, u * 0.85f)
                canvas.drawCircle(-eyeDx, eyeY, 5.8f * u, stroke)
                canvas.drawCircle(eyeDx, eyeY, 5.8f * u, stroke)
                canvas.drawLine(-eyeDx + 5.8f * u, eyeY, eyeDx - 5.8f * u, eyeY, stroke)
            }
            stroke.color = INK; stroke.strokeWidth = max(1.8f, u * 1.15f)
            // Dynamic eyebrows
            when {
                isAngryScene -> {
                    canvas.drawLine(-eyeDx - 4f * u, eyeY - 8.5f * u, -eyeDx + 4f * u, eyeY - 5.2f * u, stroke)
                    canvas.drawLine(eyeDx + 4f * u, eyeY - 8.5f * u, eyeDx - 4f * u, eyeY - 5.2f * u, stroke)
                }
                isCryScene -> {
                    canvas.drawLine(-eyeDx - 4f * u, eyeY - 5.2f * u, -eyeDx + 4f * u, eyeY - 8.2f * u, stroke)
                    canvas.drawLine(eyeDx + 4f * u, eyeY - 5.2f * u, eyeDx - 4f * u, eyeY - 8.2f * u, stroke)
                }
                isShockScene -> {
                    canvas.drawArc(RectF(-eyeDx - 4f * u, eyeY - 12f * u, -eyeDx + 4f * u, eyeY - 6f * u), 200f, 140f, false, stroke)
                    canvas.drawArc(RectF(eyeDx - 4f * u, eyeY - 12f * u, eyeDx + 4f * u, eyeY - 6f * u), 200f, 140f, false, stroke)
                }
                else -> {
                    canvas.drawArc(RectF(-eyeDx - 4f * u, eyeY - 9.5f * u, -eyeDx + 4f * u, eyeY - 4.5f * u), 200f, 140f, false, stroke)
                    canvas.drawArc(RectF(eyeDx - 4f * u, eyeY - 9.5f * u, eyeDx + 4f * u, eyeY - 4.5f * u), 200f, 140f, false, stroke)
                }
            }
            stroke.strokeWidth = olW
        }

        // Animated streaming blue tears (Image 3!)
        if (isCryScene) {
            val tearLen = (10f + sin(timeSec * 8f) * 2f) * u
            fill.color = 0xAA38BDF8.toInt()
            canvas.drawRoundRect(RectF(-eyeDx - 1.6f * u, eyeY + 4f * u, -eyeDx + 1.6f * u, eyeY + 4f * u + tearLen), 2f * u, 2f * u, fill)
            canvas.drawRoundRect(RectF(eyeDx - 1.6f * u, eyeY + 4f * u, eyeDx + 1.6f * u, eyeY + 4f * u + tearLen), 2f * u, 2f * u, fill)
        }

        // Animated blue sweat drop beside temple (Images 1 & 2!)
        if (isShockScene || isAngryScene) {
            val dropY = headCy - 8f * u + ((timeSec * 14f) % 6f) * u * 0.4f
            val drop = Path().apply {
                moveTo(headRx + 2f * u, dropY - 4f * u)
                quadTo(headRx + 6f * u, dropY + 2f * u, headRx + 2f * u, dropY + 4f * u)
                quadTo(headRx - 2f * u, dropY + 2f * u, headRx + 2f * u, dropY - 4f * u)
                close()
            }
            fill.color = 0xFF7DD3FC.toInt(); canvas.drawPath(drop, fill)
            stroke.color = INK; stroke.strokeWidth = max(1.2f, u * 0.7f); canvas.drawPath(drop, stroke)
            stroke.strokeWidth = olW
        }

        // === 9. Mouth with audio-beat lip-sync ===
        val mouthY = headCy + 8.5f * u
        when {
            isShockScene -> {
                fill.color = 0xFF7F1D1D.toInt()
                canvas.drawOval(RectF(-3.4f * u, mouthY - 4.2f * u, 3.4f * u, mouthY + 4.2f * u), fill)
                canvas.drawOval(RectF(-3.4f * u, mouthY - 4.2f * u, 3.4f * u, mouthY + 4.2f * u), stroke)
            }
            isAngryScene || isCryScene -> {
                stroke.strokeWidth = max(1.8f, u * 1.15f)
                val frown = Path().apply {
                    moveTo(-5f * u, mouthY + 2f * u)
                    quadTo(0f, mouthY - 3.5f * u, 5f * u, mouthY + 2f * u)
                }
                canvas.drawPath(frown, stroke)
            }
            isHappyScene -> {
                val smile = Path().apply {
                    moveTo(-6.2f * u, mouthY - 1.5f * u)
                    quadTo(0f, mouthY + (4.5f + talkOpen * 3f) * u, 6.2f * u, mouthY - 1.5f * u)
                    close()
                }
                fill.color = 0xFF991B1B.toInt(); canvas.drawPath(smile, fill)
                fill.color = Color.WHITE
                canvas.drawRect(RectF(-4.2f * u, mouthY - 1.2f * u, 4.2f * u, mouthY + 0.5f * u), fill)
                canvas.drawPath(smile, stroke)
            }
            else -> {
                val mh = (1.8f + talkOpen * 3.8f) * u
                fill.color = 0xFF7F1D1D.toInt()
                val mr = RectF(-4.8f * u, mouthY - mh / 2f, 4.8f * u, mouthY + mh / 2f)
                canvas.drawRoundRect(mr, mh / 2f, mh / 2f, fill)
                canvas.drawRoundRect(mr, mh / 2f, mh / 2f, stroke)
            }
        }

        // === 10. Optional role pill under feet (hidden by default so background characters stay clean) ===
        val roleText = spec.role.ifBlank { spec.type }.take(16)
        if (showRolePill && roleText.isNotBlank() && !roleText.equals("none", true)) {
            val ph = max(16f, 11.5f * u)
            labelPaint.textSize = ph * 0.58f
            val pw = (labelPaint.measureText(roleText) + ph * 0.9f).coerceAtLeast(24f * u)
            val pr = RectF(-pw / 2f, 52f * u, pw / 2f, 52f * u + ph)
            fill.color = 0xEE1F2937.toInt(); canvas.drawRoundRect(pr, ph / 2f, ph / 2f, fill)
            stroke.color = accentColor; stroke.strokeWidth = max(1.6f, u * 0.9f)
            canvas.drawRoundRect(pr, ph / 2f, ph / 2f, stroke)
            labelPaint.color = Color.WHITE
            val fm = labelPaint.fontMetrics
            canvas.drawText(roleText, 0f, pr.centerY() - (fm.ascent + fm.descent) / 2f, labelPaint)
        }

        canvas.restore()
    }

    private fun drawCleanCloud(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        fill.color = Color.WHITE
        canvas.drawCircle(cx - r * 0.6f, cy, r * 0.62f, fill)
        canvas.drawCircle(cx, cy - r * 0.30f, r * 0.80f, fill)
        canvas.drawCircle(cx + r * 0.65f, cy, r * 0.58f, fill)
        stroke.color = 0x441F1A17; stroke.strokeWidth = max(1.5f, r * 0.045f)
        canvas.drawArc(RectF(cx - r * 1.2f, cy - r * 0.65f, cx + r * 1.2f, cy + r * 0.62f), 190f, 160f, false, stroke)
    }

    private fun drawCleanTree(canvas: Canvas, cx: Float, groundY: Float, s: Float) {
        val olW = max(2f, s * 0.032f)
        fill.color = 0xFF78350F.toInt()
        val trunk = RectF(cx - s * 0.12f, groundY - s * 0.72f, cx + s * 0.12f, groundY)
        canvas.drawRect(trunk, fill); stroke.color = INK; stroke.strokeWidth = olW; canvas.drawRect(trunk, stroke)
        fill.color = 0xFF3DA33D.toInt()
        canvas.drawCircle(cx, groundY - s * 0.98f, s * 0.44f, fill)
        canvas.drawCircle(cx, groundY - s * 0.98f, s * 0.44f, stroke)
    }

    private fun drawVillageHouse(canvas: Canvas, cx: Float, groundY: Float, s: Float) {
        val olW = max(2.2f, s * 0.015f)
        val wall = RectF(cx - s * 0.78f, groundY - s * 0.66f, cx + s * 0.78f, groundY)
        fill.color = 0xFFFEF3C7.toInt(); canvas.drawRect(wall, fill)
        stroke.color = INK; stroke.strokeWidth = olW; canvas.drawRect(wall, stroke)

        // Tin/thatched pitched roof
        val roof = Path().apply {
            moveTo(cx - s * 0.94f, groundY - s * 0.62f)
            lineTo(cx - s * 0.56f, groundY - s * 1.04f)
            lineTo(cx + s * 0.56f, groundY - s * 1.04f)
            lineTo(cx + s * 0.94f, groundY - s * 0.62f)
            close()
        }
        fill.color = 0xFFB4783A.toInt(); canvas.drawPath(roof, fill); canvas.drawPath(roof, stroke)

        // Windows + brown door
        fill.color = 0xFFBAE6FD.toInt()
        val w1 = RectF(cx - s * 0.58f, groundY - s * 0.50f, cx - s * 0.30f, groundY - s * 0.24f)
        val w2 = RectF(cx + s * 0.30f, groundY - s * 0.50f, cx + s * 0.58f, groundY - s * 0.24f)
        canvas.drawRect(w1, fill); canvas.drawRect(w1, stroke)
        canvas.drawRect(w2, fill); canvas.drawRect(w2, stroke)
        fill.color = 0xFF78350F.toInt()
        val door = RectF(cx - s * 0.14f, groundY - s * 0.44f, cx + s * 0.14f, groundY)
        canvas.drawRect(door, fill); canvas.drawRect(door, stroke)
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }
}
