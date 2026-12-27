package com.example.graphics.styles

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import com.example.data.MotionSlide
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Style 1: village_toon
 * Flat 2D Bangladeshi village cartoon with thick dark outlines, sky/clouds/sun/trees/fence/bushes/dirt path,
 * big-headed expressive original characters, speaker-driven lip/hand/eyebrow animation,
 * blinking listeners, turn-based camera zoom/pan, script-triggered overhead pop-up props
 * (calendar with optional red X, money bag with ৳ amount, anger mark, empty pockets),
 * and dark rounded bottom subtitle pill with yellow active word highlight.
 */
object VillageToonRenderer {

    private val INK = Color.parseColor("#1A1E24")
    private val SKY_TOP = Color.parseColor("#BAE8FF")
    private val SKY_BOT = Color.parseColor("#E3F7FF")
    private val GRASS_TOP = Color.parseColor("#8BD162")
    private val GRASS_BOT = Color.parseColor("#70B84B")
    private val PATH_COLOR = Color.parseColor("#D9BF8E")
    private val PATH_SHADE = Color.parseColor("#C7AA76")
    private val BUSH_LIGHT = Color.parseColor("#5CB84E")
    private val BUSH_DARK = Color.parseColor("#47993D")
    private val FENCE_WOOD = Color.parseColor("#A47148")
    private val SUN_CORE = Color.parseColor("#FFE156")
    private val SUN_GLOW = Color.parseColor("#55FFE156")
    private val RED_ACCENT = Color.parseColor("#DC2626")
    private val YELLOW_HI = Color.parseColor("#FFD83D")

    private enum class VillageRole(
        val labelKey: String,
        val skin: Int,
        val outfitTop: Int,
        val outfitAccent: Int,
        val lungiColor: Int,
        val lungiStripe: Int,
        val hasTupi: Boolean = false,
        val hasVest: Boolean = false,
        val hasBeard: Boolean = false,
        val isWoman: Boolean = false,
        val hasMathal: Boolean = false,
        val isShopkeeper: Boolean = false,
        val spikyHair: Boolean = false
    ) {
        ELDER(
            labelKey = "মুরুব্বি",
            skin = Color.parseColor("#D9A077"),
            outfitTop = Color.parseColor("#F8FAFC"),
            outfitAccent = Color.parseColor("#1F5F3F"),
            lungiColor = Color.parseColor("#2A9D8F"),
            lungiStripe = Color.parseColor("#E9F5F3"),
            hasTupi = true, hasVest = true, hasBeard = true
        ),
        YOUTH(
            labelKey = "যুবক",
            skin = Color.parseColor("#E3B08A"),
            outfitTop = Color.parseColor("#F1F5F9"),
            outfitAccent = Color.parseColor("#1E293B"),
            lungiColor = Color.parseColor("#2563EB"),
            lungiStripe = Color.parseColor("#93C5FD"),
            spikyHair = true
        ),
        FRIEND(
            labelKey = "বন্ধু",
            skin = Color.parseColor("#C98E67"),
            outfitTop = Color.parseColor("#DC2626"),
            outfitAccent = Color.parseColor("#F8FAFC"),
            lungiColor = Color.parseColor("#334155"),
            lungiStripe = Color.parseColor("#60A5FA")
        ),
        WOMAN(
            labelKey = "নারী",
            skin = Color.parseColor("#E6B898"),
            outfitTop = Color.parseColor("#E11D48"),
            outfitAccent = Color.parseColor("#FACC15"),
            lungiColor = Color.parseColor("#BE123C"),
            lungiStripe = Color.parseColor("#FDE047"),
            isWoman = true
        ),
        SHOPKEEPER(
            labelKey = "দোকানি",
            skin = Color.parseColor("#CFA078"),
            outfitTop = Color.parseColor("#0284C7"),
            outfitAccent = Color.parseColor("#F97316"),
            lungiColor = Color.parseColor("#475569"),
            lungiStripe = Color.parseColor("#CBD5E1"),
            isShopkeeper = true
        ),
        FARMER(
            labelKey = "কৃষক",
            skin = Color.parseColor("#BC825A"),
            outfitTop = Color.parseColor("#F3F4F6"),
            outfitAccent = Color.parseColor("#EA580C"),
            lungiColor = Color.parseColor("#15803D"),
            lungiStripe = Color.parseColor("#BBF7D0"),
            hasMathal = true
        )
    }

    fun render(
        canvas: Canvas,
        width: Float,
        height: Float,
        slide: MotionSlide,
        totalSlides: Int,
        progress: Float,
        t: Float,
        tf: Typeface,
        beat: Float,
        showCharacters: Boolean
    ) {
        val isPortrait = height > width * 1.05f
        val unit = min(width, height)
        val strokeW = (unit * 0.0055f).coerceIn(2.2f, 5.5f)

        // Pick 3 village characters deterministically & identify the active speaker
        val speakerIdx = resolveSpeakerSlot(slide)
        val cast = resolveCast(slide)
        val activeFocusX = when (speakerIdx) {
            0 -> if (isPortrait) 0.28f else 0.25f
            1 -> 0.50f
            else -> if (isPortrait) 0.72f else 0.75f
        }

        // Dynamic turn-based camera zoom/pan gently framing the speaking character
        val camEase = NewStyleKit.easeInOutCubic((progress / 0.35f).coerceIn(0f, 1f))
        val targetZoom = if (progress > 0.15f) 1.07f else 1.0f
        val camZoom = 1f + (targetZoom - 1f) * camEase + sin(t * 0.6f) * 0.008f
        val panBiasX = (0.5f - activeFocusX) * width * 0.10f * camEase

        canvas.save()
        canvas.translate(width * 0.5f + panBiasX, height * 0.54f)
        canvas.scale(camZoom, camZoom)
        canvas.translate(-width * 0.5f, -height * 0.54f)

        drawVillageScenery(canvas, width, height, strokeW, t, isPortrait)

        if (showCharacters) {
            val groundY = height * if (isPortrait) 0.77f else 0.80f
            val charH = unit * if (isPortrait) 0.40f else 0.44f
            val positions = if (isPortrait) {
                floatArrayOf(width * 0.24f, width * 0.50f, width * 0.76f)
            } else {
                floatArrayOf(width * 0.26f, width * 0.50f, width * 0.74f)
            }

            // Draw listeners first, then active speaker slightly on top
            val drawOrder = listOf(0, 1, 2).sortedBy { if (it == speakerIdx) 1 else 0 }
            drawOrder.forEach { slot ->
                val isSpeaking = slot == speakerIdx
                val role = cast[slot]
                val lookDir = if (slot < speakerIdx) 1f else if (slot > speakerIdx) -1f else 0f
                drawCartoonCharacter(
                    canvas = canvas,
                    role = role,
                    cx = positions[slot],
                    feetY = groundY + (if (isSpeaking) 4f else -4f),
                    totalH = charH * (if (isSpeaking) 1.04f else 0.97f),
                    strokeW = strokeW,
                    t = t,
                    beat = beat,
                    isSpeaking = isSpeaking,
                    lookDir = lookDir,
                    seed = slot * 17 + slide.index * 5,
                    slide = slide
                )
            }

            // Pop-up overhead prop driven strictly by dialogue keywords & numbers
            drawOverheadPopupProp(
                canvas = canvas,
                slide = slide,
                anchorX = positions[speakerIdx],
                anchorY = groundY - charH * 1.13f,
                unit = unit,
                strokeW = strokeW,
                progress = progress,
                t = t,
                tf = tf
            )
        }

        canvas.restore()

        // ExtraBold blur-to-clear title (safe-area aware, max 2 lines, never breaks conjuncts)
        val title = NewStyleKit.resolveSmartTitle(slide)
        val safeX = width * 0.06f
        val safeY = height * if (isPortrait) 0.085f else 0.065f
        val titleSize = (unit * if (isPortrait) 0.072f else 0.068f).coerceIn(26f, 66f)
        NewStyleKit.drawBlurRevealTitle(
            canvas = canvas,
            title = title,
            slide = slide,
            x = safeX,
            y = safeY,
            maxWidth = width - safeX * 2f,
            textSize = titleSize,
            baseColor = Color.WHITE,
            accentColor = YELLOW_HI,
            tf = tf,
            progress = progress,
            align = Layout.Alignment.ALIGN_CENTER,
            outlineColor = INK,
            drawStrikethrough = false
        )

        // Subtle dark rounded subtitle capsule with bright yellow active spoken word
        NewStyleKit.drawActiveWordSubtitle(
            canvas = canvas,
            text = slide.text,
            w = width,
            h = height,
            progress = progress,
            tf = tf,
            pillColor = Color.argb(232, 24, 27, 32),
            baseTextColor = Color.WHITE,
            activeWordColor = YELLOW_HI,
            borderColor = Color.argb(120, 255, 216, 61),
            bottomMarginRatio = if (isPortrait) 0.065f else 0.048f
        )
    }

    private fun resolveCast(slide: MotionSlide): List<VillageRole> {
        val text = "${slide.speakerLabel} ${slide.characterRoleId} ${slide.text}".lowercase()
        val lead = when {
            text.contains("মুরুব্বি") || text.contains("চাচা") || text.contains("দাদা") || text.contains("elder") || text.contains("imam") ->
                VillageRole.ELDER
            text.contains("নারী") || text.contains("মা") || text.contains("ভাবি") || text.contains("বোন") || text.contains("woman") || text.contains("mother") ->
                VillageRole.WOMAN
            text.contains("দোকানি") || text.contains("ব্যবসায়ী") || text.contains("shop") || text.contains("seller") ->
                VillageRole.SHOPKEEPER
            text.contains("কৃষক") || text.contains("চাষ") || text.contains("farmer") || text.contains("agri") ->
                VillageRole.FARMER
            text.contains("বন্ধু") || text.contains("friend") ->
                VillageRole.FRIEND
            else -> VillageRole.YOUTH
        }
        val pool = VillageRole.entries.filter { it != lead }
        val second = pool[(slide.index) % pool.size]
        val third = pool[(slide.index + 2) % pool.size]
        return listOf(second, lead, third)
    }

    private fun resolveSpeakerSlot(slide: MotionSlide): Int {
        // Alternate speaker gently across turns while prioritizing center lead slot
        return when (slide.index % 3) {
            0 -> 1
            1 -> 0
            else -> 2
        }
    }

    private fun drawVillageScenery(
        canvas: Canvas,
        w: Float,
        h: Float,
        strokeW: Float,
        t: Float,
        isPortrait: Boolean
    ) {
        val horizonY = h * if (isPortrait) 0.56f else 0.55f
        val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)

        // Sky gradient
        fill.shader = LinearGradient(0f, 0f, 0f, horizonY, SKY_TOP, SKY_BOT, Shader.TileMode.CLAMP)
        canvas.drawRect(-w * 0.2f, -h * 0.2f, w * 1.2f, horizonY, fill)
        fill.shader = null

        // Sun with soft glow
        val sunX = w * 0.80f
        val sunY = h * if (isPortrait) 0.19f else 0.17f
        val sunR = min(w, h) * 0.068f
        fill.color = SUN_GLOW
        canvas.drawCircle(sunX, sunY, sunR * (1.42f + sin(t * 1.2f) * 0.06f), fill)
        fill.color = SUN_CORE
        canvas.drawCircle(sunX, sunY, sunR, fill)

        // Drifting cartoon clouds
        val drift1 = ((t * 14f) % (w + 260f)) - 130f
        val drift2 = ((t * 9f + w * 0.45f) % (w + 280f)) - 140f
        drawCloud(canvas, drift1, h * 0.14f, min(w, h) * 0.055f, fill, ink)
        drawCloud(canvas, drift2, h * 0.24f, min(w, h) * 0.044f, fill, ink)

        // Distant soft rolling hills
        val hillPath = Path().apply {
            moveTo(-w * 0.15f, horizonY)
            quadTo(w * 0.20f, horizonY - h * 0.11f, w * 0.55f, horizonY - h * 0.03f)
            quadTo(w * 0.82f, horizonY - h * 0.12f, w * 1.15f, horizonY)
            close()
        }
        fill.color = Color.parseColor("#B5E4A2")
        canvas.drawPath(hillPath, fill)

        // Grass ground
        fill.shader = LinearGradient(0f, horizonY, 0f, h, GRASS_TOP, GRASS_BOT, Shader.TileMode.CLAMP)
        canvas.drawRect(-w * 0.2f, horizonY, w * 1.2f, h * 1.2f, fill)
        fill.shader = null

        // Dirt village path across foreground
        val pathTop = h * if (isPortrait) 0.69f else 0.72f
        val pathBot = h * 0.90f
        val dirtPath = Path().apply {
            moveTo(-w * 0.2f, pathTop)
            quadTo(w * 0.5f, pathTop - h * 0.025f, w * 1.2f, pathTop + h * 0.01f)
            lineTo(w * 1.2f, pathBot)
            quadTo(w * 0.5f, pathBot + h * 0.02f, -w * 0.2f, pathBot - h * 0.01f)
            close()
        }
        fill.color = PATH_COLOR
        canvas.drawPath(dirtPath, fill)
        fill.color = PATH_SHADE
        canvas.drawRect(-w * 0.2f, pathBot - h * 0.018f, w * 1.2f, pathBot, fill)
        canvas.drawPath(dirtPath, ink)

        // Wooden fence behind characters
        val fenceY = horizonY + h * 0.02f
        val fenceH = h * 0.08f
        val postPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = FENCE_WOOD }
        val rail1 = RectF(-w * 0.1f, fenceY + fenceH * 0.24f, w * 1.1f, fenceY + fenceH * 0.38f)
        val rail2 = RectF(-w * 0.1f, fenceY + fenceH * 0.62f, w * 1.1f, fenceY + fenceH * 0.76f)
        canvas.drawRect(rail1, postPaint); canvas.drawRect(rail1, ink)
        canvas.drawRect(rail2, postPaint); canvas.drawRect(rail2, ink)
        val postCount = 12
        for (i in 0..postCount) {
            val px = -w * 0.05f + i * (w * 1.1f / postCount)
            val pr = RectF(px - strokeW * 1.8f, fenceY, px + strokeW * 1.8f, fenceY + fenceH)
            canvas.drawRoundRect(pr, 4f, 4f, postPaint)
            canvas.drawRoundRect(pr, 4f, 4f, ink)
        }

        // Leafy village trees framing edges
        drawCartoonTree(canvas, w * 0.08f, horizonY + h * 0.08f, min(w, h) * 0.11f, fill, ink)
        drawCartoonTree(canvas, w * 0.93f, horizonY + h * 0.06f, min(w, h) * 0.12f, fill, ink)

        // Rounded bushes along the fence line
        val bushY = horizonY + h * 0.095f
        val bushR = min(w, h) * 0.042f
        drawBush(canvas, w * 0.20f, bushY, bushR, fill, ink)
        drawBush(canvas, w * 0.42f, bushY + 4f, bushR * 0.85f, fill, ink)
        drawBush(canvas, w * 0.66f, bushY + 2f, bushR * 0.92f, fill, ink)
        drawBush(canvas, w * 0.82f, bushY + 6f, bushR * 1.05f, fill, ink)
    }

    private fun drawCloud(canvas: Canvas, cx: Float, cy: Float, r: Float, fill: Paint, ink: Paint) {
        fill.color = Color.argb(245, 255, 255, 255)
        canvas.drawCircle(cx - r * 0.72f, cy + r * 0.12f, r * 0.58f, fill)
        canvas.drawCircle(cx, cy - r * 0.10f, r * 0.78f, fill)
        canvas.drawCircle(cx + r * 0.76f, cy + r * 0.12f, r * 0.55f, fill)
        val base = RectF(cx - r * 1.1f, cy + r * 0.10f, cx + r * 1.1f, cy + r * 0.68f)
        canvas.drawRoundRect(base, r * 0.3f, r * 0.3f, fill)
    }

    private fun drawCartoonTree(canvas: Canvas, cx: Float, baseY: Float, r: Float, fill: Paint, ink: Paint) {
        val trunkW = r * 0.30f
        val trunkH = r * 1.55f
        val trunk = RectF(cx - trunkW * 0.5f, baseY - trunkH, cx + trunkW * 0.5f, baseY)
        fill.color = Color.parseColor("#8B5A2B")
        canvas.drawRoundRect(trunk, 6f, 6f, fill)
        canvas.drawRoundRect(trunk, 6f, 6f, ink)

        val canopyY = baseY - trunkH - r * 0.25f
        fill.color = BUSH_DARK
        canvas.drawCircle(cx - r * 0.55f, canopyY + r * 0.15f, r * 0.68f, fill)
        canvas.drawCircle(cx + r * 0.55f, canopyY + r * 0.15f, r * 0.66f, fill)
        fill.color = BUSH_LIGHT
        canvas.drawCircle(cx, canopyY - r * 0.25f, r * 0.80f, fill)
        canvas.drawCircle(cx - r * 0.42f, canopyY + r * 0.05f, r * 0.58f, fill)
        canvas.drawCircle(cx + r * 0.42f, canopyY + r * 0.05f, r * 0.58f, fill)
        canvas.drawCircle(cx, canopyY - r * 0.25f, r * 0.80f, ink)
    }

    private fun drawBush(canvas: Canvas, cx: Float, cy: Float, r: Float, fill: Paint, ink: Paint) {
        fill.color = BUSH_DARK
        canvas.drawCircle(cx - r * 0.55f, cy, r * 0.62f, fill)
        canvas.drawCircle(cx + r * 0.55f, cy, r * 0.62f, fill)
        fill.color = BUSH_LIGHT
        canvas.drawCircle(cx, cy - r * 0.2f, r * 0.72f, fill)
        canvas.drawArc(RectF(cx - r * 1.15f, cy - r * 0.9f, cx + r * 1.15f, cy + r * 0.7f), 190f, 160f, false, ink)
    }

    private fun drawCartoonCharacter(
        canvas: Canvas,
        role: VillageRole,
        cx: Float,
        feetY: Float,
        totalH: Float,
        strokeW: Float,
        t: Float,
        beat: Float,
        isSpeaking: Boolean,
        lookDir: Float,
        seed: Int,
        slide: MotionSlide
    ) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }

        // Ground shadow
        fill.color = Color.argb(65, 25, 32, 20)
        canvas.drawOval(RectF(cx - totalH * 0.22f, feetY - 8f, cx + totalH * 0.22f, feetY + 12f), fill)

        val breath = sin(t * 2.4f + seed) * totalH * 0.009f
        val headR = totalH * 0.21f
        val headCY = feetY - totalH * 0.78f + breath
        val neckY = headCY + headR * 0.88f
        val hipY = feetY - totalH * 0.34f + breath * 0.4f
        val bodyW = totalH * 0.30f

        // Legs / feet
        val footY = feetY
        fill.color = role.skin
        canvas.drawRoundRect(RectF(cx - bodyW * 0.34f, hipY + totalH * 0.24f, cx - bodyW * 0.08f, footY), 6f, 6f, fill)
        canvas.drawRoundRect(RectF(cx - bodyW * 0.34f, hipY + totalH * 0.24f, cx - bodyW * 0.08f, footY), 6f, 6f, ink)
        canvas.drawRoundRect(RectF(cx + bodyW * 0.08f, hipY + totalH * 0.24f, cx + bodyW * 0.34f, footY), 6f, 6f, fill)
        canvas.drawRoundRect(RectF(cx + bodyW * 0.08f, hipY + totalH * 0.24f, cx + bodyW * 0.34f, footY), 6f, 6f, ink)

        // Lungi / Saree lower garment with classic grid check lines
        val lowerRect = RectF(cx - bodyW * 0.56f, hipY - 4f, cx + bodyW * 0.56f, feetY - totalH * 0.06f)
        fill.color = role.lungiColor
        canvas.drawRoundRect(lowerRect, 12f, 12f, fill)
        val stripeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = NewStyleKit.withAlpha(role.lungiStripe, 140)
            strokeWidth = strokeW * 0.55f
        }
        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(lowerRect, 12f, 12f, Path.Direction.CW) })
        var sx = lowerRect.left + 12f
        while (sx < lowerRect.right) {
            canvas.drawLine(sx, lowerRect.top, sx, lowerRect.bottom, stripeP)
            sx += bodyW * 0.26f
        }
        canvas.drawLine(lowerRect.left, (lowerRect.top + lowerRect.bottom) * 0.5f, lowerRect.right, (lowerRect.top + lowerRect.bottom) * 0.5f, stripeP)
        canvas.restore()
        canvas.drawRoundRect(lowerRect, 12f, 12f, ink)

        // Torso / shirt / panjabi
        val torsoRect = RectF(cx - bodyW * 0.54f, neckY - 2f, cx + bodyW * 0.54f, hipY + 8f)
        fill.color = role.outfitTop
        canvas.drawRoundRect(torsoRect, 16f, 16f, fill)
        if (role.hasVest) {
            fill.color = role.outfitAccent
            canvas.drawRoundRect(RectF(torsoRect.left, torsoRect.top, cx - bodyW * 0.14f, torsoRect.bottom), 10f, 10f, fill)
            canvas.drawRoundRect(RectF(cx + bodyW * 0.14f, torsoRect.top, torsoRect.right, torsoRect.bottom), 10f, 10f, fill)
        } else if (role == VillageRole.FRIEND) {
            // Red shirt horizontal stripes
            fill.color = role.outfitAccent
            val sh = torsoRect.height()
            canvas.drawRect(torsoRect.left + 3f, torsoRect.top + sh * 0.28f, torsoRect.right - 3f, torsoRect.top + sh * 0.42f, fill)
            canvas.drawRect(torsoRect.left + 3f, torsoRect.top + sh * 0.64f, torsoRect.right - 3f, torsoRect.top + sh * 0.78f, fill)
        } else if (role.isWoman || role.isShopkeeper || role.hasMathal) {
            // Diagonal sash / gamcha / saree anchol
            val sash = Path().apply {
                moveTo(torsoRect.left, torsoRect.top)
                lineTo(torsoRect.left + bodyW * 0.36f, torsoRect.top)
                lineTo(torsoRect.right, torsoRect.bottom)
                lineTo(torsoRect.right - bodyW * 0.36f, torsoRect.bottom)
                close()
            }
            fill.color = role.outfitAccent
            canvas.drawPath(sash, fill)
        }
        canvas.drawRoundRect(torsoRect, 16f, 16f, ink)

        // Arms & animated speaking hand gestures
        val armWave = if (isSpeaking) sin(t * 7.5f + seed) * 0.45f + 0.35f else sin(t * 1.4f + seed) * 0.05f
        val leftShoulderX = torsoRect.left + 4f
        val rightShoulderX = torsoRect.right - 4f
        val shoulderY = neckY + totalH * 0.05f
        val armLen = totalH * 0.21f
        val leftHandX = leftShoulderX - armLen * (0.35f + (if (isSpeaking) armWave * 0.35f else 0f))
        val leftHandY = shoulderY + armLen * (0.85f - (if (isSpeaking) armWave * 0.65f else 0f))
        val rightHandX = rightShoulderX + armLen * (0.35f + (if (isSpeaking) abs(sin(t * 5.2f)) * 0.25f else 0f))
        val rightHandY = shoulderY + armLen * (0.85f - (if (isSpeaking) armWave * 0.35f else 0f))

        val armStroke = Paint(ink).apply { strokeWidth = totalH * 0.055f; color = role.outfitTop }
        val armOutline = Paint(ink).apply { strokeWidth = totalH * 0.055f + strokeW * 1.7f; color = INK }
        canvas.drawLine(leftShoulderX, shoulderY, leftHandX, leftHandY, armOutline)
        canvas.drawLine(leftShoulderX, shoulderY, leftHandX, leftHandY, armStroke)
        canvas.drawLine(rightShoulderX, shoulderY, rightHandX, rightHandY, armOutline)
        canvas.drawLine(rightShoulderX, shoulderY, rightHandX, rightHandY, armStroke)

        fill.color = role.skin
        val handR = totalH * 0.036f
        canvas.drawCircle(leftHandX, leftHandY, handR, fill); canvas.drawCircle(leftHandX, leftHandY, handR, ink)
        canvas.drawCircle(rightHandX, rightHandY, handR, fill); canvas.drawCircle(rightHandX, rightHandY, handR, ink)

        // Ears
        fill.color = role.skin
        canvas.drawCircle(cx - headR * 0.96f, headCY + headR * 0.05f, headR * 0.19f, fill)
        canvas.drawCircle(cx - headR * 0.96f, headCY + headR * 0.05f, headR * 0.19f, ink)
        canvas.drawCircle(cx + headR * 0.96f, headCY + headR * 0.05f, headR * 0.19f, fill)
        canvas.drawCircle(cx + headR * 0.96f, headCY + headR * 0.05f, headR * 0.19f, ink)

        // Big expressive cartoon head
        val headTilt = if (isSpeaking) sin(t * 4.2f) * 3.5f else lookDir * 2.5f
        canvas.save()
        canvas.translate(cx, headCY)
        canvas.rotate(headTilt)

        fill.color = role.skin
        canvas.drawCircle(0f, 0f, headR, fill)
        canvas.drawCircle(0f, 0f, headR, ink)

        // Hair / Tupi / Mathal / Saree hood
        when {
            role.hasTupi -> {
                val tupi = Path().apply {
                    moveTo(-headR * 0.90f, -headR * 0.35f)
                    quadTo(0f, -headR * 1.45f, headR * 0.90f, -headR * 0.35f)
                    close()
                }
                fill.color = Color.WHITE
                canvas.drawPath(tupi, fill); canvas.drawPath(tupi, ink)
            }
            role.hasMathal -> {
                val hat = Path().apply {
                    moveTo(-headR * 1.45f, -headR * 0.35f)
                    lineTo(0f, -headR * 1.38f)
                    lineTo(headR * 1.45f, -headR * 0.35f)
                    close()
                }
                fill.color = Color.parseColor("#E3C27A")
                canvas.drawPath(hat, fill); canvas.drawPath(hat, ink)
            }
            role.isWoman -> {
                fill.color = role.outfitTop
                val hood = Path().apply {
                    addArc(RectF(-headR * 1.08f, -headR * 1.08f, headR * 1.08f, headR * 0.8f), 175f, 190f)
                }
                canvas.drawPath(hood, fill)
                fill.color = Color.parseColor("#DC2626")
                canvas.drawCircle(0f, -headR * 0.25f, headR * 0.08f, fill) // Bindi
            }
            role.spikyHair -> {
                val hair = Path().apply {
                    moveTo(-headR * 0.92f, -headR * 0.25f)
                    lineTo(-headR * 0.85f, -headR * 1.05f)
                    lineTo(-headR * 0.35f, -headR * 0.85f)
                    lineTo(0f, -headR * 1.32f)
                    lineTo(headR * 0.35f, -headR * 0.85f)
                    lineTo(headR * 0.85f, -headR * 1.05f)
                    lineTo(headR * 0.92f, -headR * 0.25f)
                    close()
                }
                fill.color = Color.parseColor("#1E242B")
                canvas.drawPath(hair, fill); canvas.drawPath(hair, ink)
            }
            else -> {
                val hairArc = RectF(-headR * 0.98f, -headR * 1.05f, headR * 0.98f, -headR * 0.05f)
                fill.color = Color.parseColor("#1E242B")
                canvas.drawArc(hairArc, 180f, 180f, true, fill)
                canvas.drawArc(hairArc, 180f, 180f, true, ink)
            }
        }

        // Beard for elder
        if (role.hasBeard) {
            val beard = Path().apply {
                moveTo(-headR * 0.72f, headR * 0.22f)
                quadTo(0f, headR * 1.18f, headR * 0.72f, headR * 0.22f)
                quadTo(0f, headR * 0.56f, -headR * 0.72f, headR * 0.22f)
                close()
            }
            fill.color = Color.parseColor("#E2E8F0")
            canvas.drawPath(beard, fill); canvas.drawPath(beard, ink)
        }

        // Big expressive cartoon eyes + blinking
        val eyeY = -headR * 0.08f
        val eyeOffX = headR * 0.34f
        val eyeR = headR * 0.22f
        val blinkPhase = (t + seed * 0.73f) % 3.6f
        val isBlink = !isSpeaking && blinkPhase in 3.44f..3.60f
        if (isBlink) {
            canvas.drawLine(-eyeOffX - eyeR, eyeY, -eyeOffX + eyeR, eyeY, ink)
            canvas.drawLine(eyeOffX - eyeR, eyeY, eyeOffX + eyeR, eyeY, ink)
        } else {
            fill.color = Color.WHITE
            canvas.drawCircle(-eyeOffX, eyeY, eyeR, fill); canvas.drawCircle(-eyeOffX, eyeY, eyeR, ink)
            canvas.drawCircle(eyeOffX, eyeY, eyeR, fill); canvas.drawCircle(eyeOffX, eyeY, eyeR, ink)
            val pupilShiftX = lookDir * eyeR * 0.28f
            fill.color = INK
            canvas.drawCircle(-eyeOffX + pupilShiftX, eyeY, eyeR * 0.44f, fill)
            canvas.drawCircle(eyeOffX + pupilShiftX, eyeY, eyeR * 0.44f, fill)
            fill.color = Color.WHITE
            canvas.drawCircle(-eyeOffX + pupilShiftX - eyeR * 0.14f, eyeY - eyeR * 0.16f, eyeR * 0.16f, fill)
            canvas.drawCircle(eyeOffX + pupilShiftX - eyeR * 0.14f, eyeY - eyeR * 0.16f, eyeR * 0.16f, fill)
        }

        // Eyebrows (animated when speaking or angry)
        val angry = NewStyleKit.hasAnger(slide.text) && isSpeaking
        val browLift = if (isSpeaking) sin(t * 6.5f) * headR * 0.06f else 0f
        val browY = eyeY - eyeR * 1.38f - browLift
        val browP = Paint(ink).apply { strokeWidth = strokeW * 1.25f }
        if (angry) {
            canvas.drawLine(-eyeOffX - eyeR, browY - headR * 0.06f, -eyeOffX + eyeR * 0.9f, browY + headR * 0.12f, browP)
            canvas.drawLine(eyeOffX - eyeR * 0.9f, browY + headR * 0.12f, eyeOffX + eyeR, browY - headR * 0.06f, browP)
        } else {
            canvas.drawLine(-eyeOffX - eyeR * 0.85f, browY, -eyeOffX + eyeR * 0.85f, browY - headR * 0.05f, browP)
            canvas.drawLine(eyeOffX - eyeR * 0.85f, browY - headR * 0.05f, eyeOffX + eyeR * 0.85f, browY, browP)
        }

        // Audio-amplitude driven mouth lip-sync
        val mouthY = headR * 0.44f
        if (isSpeaking) {
            val openAmt = (beat * 0.85f + abs(sin(t * 14f)) * 0.42f).coerceIn(0.12f, 1f)
            val mr = RectF(-headR * 0.25f, mouthY - headR * 0.16f * openAmt, headR * 0.25f, mouthY + headR * 0.20f * openAmt)
            fill.color = Color.parseColor("#7F1D1D")
            canvas.drawOval(mr, fill)
            canvas.drawOval(mr, ink)
        } else {
            val smile = Path().apply {
                moveTo(-headR * 0.22f, mouthY)
                quadTo(0f, mouthY + headR * 0.14f, headR * 0.22f, mouthY)
            }
            canvas.drawPath(smile, ink)
        }

        canvas.restore()
    }

    private fun drawOverheadPopupProp(
        canvas: Canvas,
        slide: MotionSlide,
        anchorX: Float,
        anchorY: Float,
        unit: Float,
        strokeW: Float,
        progress: Float,
        t: Float,
        tf: Typeface
    ) {
        val text = slide.text
        val showCal = NewStyleKit.hasCalendar(text)
        val showMoney = NewStyleKit.hasMoney(text)
        val showAnger = NewStyleKit.hasAnger(text)
        val showEmpty = NewStyleKit.hasEmptyPocket(text)
        val numToken = NewStyleKit.extractNumberToken(text)
        if (!showCal && !showMoney && !showAnger && !showEmpty) return

        val popP = NewStyleKit.easeOutBack(((progress - 0.12f) / 0.24f).coerceIn(0f, 1f))
        if (popP <= 0.02f) return
        val bob = sin(t * 3.8f) * 6f
        val propR = unit * 0.095f

        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeJoin = Paint.Join.ROUND
        }

        canvas.save()
        canvas.translate(anchorX, anchorY + bob)
        canvas.scale(popP, popP)

        when {
            showAnger -> {
                // Classic cartoon red anger cross vein
                val ap = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = RED_ACCENT
                    style = Paint.Style.STROKE
                    strokeWidth = strokeW * 2.2f
                    strokeCap = Paint.Cap.ROUND
                }
                val s = propR * 0.45f
                canvas.drawLine(-s, -s * 0.35f, -s * 0.35f, -s * 0.35f, ap)
                canvas.drawLine(-s * 0.35f, -s * 0.35f, -s * 0.35f, -s, ap)
                canvas.drawLine(s, -s * 0.35f, s * 0.35f, -s * 0.35f, ap)
                canvas.drawLine(s * 0.35f, -s * 0.35f, s * 0.35f, -s, ap)
                canvas.drawLine(-s, s * 0.35f, -s * 0.35f, s * 0.35f, ap)
                canvas.drawLine(-s * 0.35f, s * 0.35f, -s * 0.35f, s, ap)
                canvas.drawLine(s, s * 0.35f, s * 0.35f, s * 0.35f, ap)
                canvas.drawLine(s * 0.35f, s * 0.35f, s * 0.35f, s, ap)
            }
            showCal -> {
                val rect = RectF(-propR, -propR * 0.92f, propR, propR * 0.92f)
                fill.color = Color.WHITE
                canvas.drawRoundRect(rect, 14f, 14f, fill)
                fill.color = RED_ACCENT
                canvas.drawRoundRect(RectF(rect.left, rect.top, rect.right, rect.top + propR * 0.50f), 12f, 12f, fill)
                canvas.drawRoundRect(rect, 14f, 14f, ink)

                val dayLabel = numToken ?: "!"
                val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = INK
                    textSize = propR * 0.78f
                    typeface = Typeface.create(tf, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(dayLabel, 0f, rect.bottom - propR * 0.38f, tp)

                if (NewStyleKit.hasNegation(text)) {
                    val xp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = RED_ACCENT
                        strokeWidth = strokeW * 2.1f
                        strokeCap = Paint.Cap.ROUND
                    }
                    canvas.drawLine(-propR * 0.65f, -propR * 0.2f, propR * 0.65f, propR * 0.75f, xp)
                    canvas.drawLine(propR * 0.65f, -propR * 0.2f, -propR * 0.65f, propR * 0.75f, xp)
                }
            }
            showEmpty -> {
                // Pulled-out empty cartoon pockets
                for (dir in listOf(-1f, 1f)) {
                    val pr = RectF(dir * propR * 0.52f - propR * 0.38f, -propR * 0.45f, dir * propR * 0.52f + propR * 0.38f, propR * 0.52f)
                    fill.color = Color.WHITE
                    canvas.drawRoundRect(pr, 10f, 10f, fill)
                    canvas.drawRoundRect(pr, 10f, 10f, ink)
                    fill.color = Color.parseColor("#CBD5E1")
                    canvas.drawCircle(pr.centerX(), pr.centerY() + 4f, propR * 0.14f, fill)
                }
            }
            showMoney -> {
                // Golden money bag with ৳ symbol and optional extracted amount
                val bag = Path().apply {
                    moveTo(-propR * 0.26f, -propR * 0.62f)
                    lineTo(-propR * 0.42f, -propR * 0.92f)
                    lineTo(propR * 0.42f, -propR * 0.92f)
                    lineTo(propR * 0.26f, -propR * 0.62f)
                    quadTo(propR * 0.95f, -propR * 0.05f, propR * 0.72f, propR * 0.72f)
                    quadTo(0f, propR * 1.05f, -propR * 0.72f, propR * 0.72f)
                    quadTo(-propR * 0.95f, -propR * 0.05f, -propR * 0.26f, -propR * 0.62f)
                    close()
                }
                fill.color = Color.parseColor("#F59E0B")
                canvas.drawPath(bag, fill); canvas.drawPath(bag, ink)
                val symP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = INK
                    typeface = Typeface.create(tf, Typeface.BOLD)
                    textSize = propR * 0.76f
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("৳", 0f, propR * 0.36f, symP)
                if (numToken != null) {
                    val badgeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
                    val bw = propR * 1.55f
                    val br = RectF(-bw * 0.5f, propR * 0.88f, bw * 0.5f, propR * 1.40f)
                    canvas.drawRoundRect(br, 10f, 10f, badgeP)
                    canvas.drawRoundRect(br, 10f, 10f, ink)
                    val np = Paint(symP).apply { textSize = propR * 0.42f }
                    canvas.drawText("৳$numToken", 0f, br.centerY() + propR * 0.14f, np)
                }
            }
        }
        canvas.restore()
    }

    private fun abs(v: Float): Float = if (v < 0f) -v else v
}
