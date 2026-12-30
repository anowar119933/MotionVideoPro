package com.example.phpstudio

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Premium Animated Rotating World Backdrops & Living Subtitle Card Graphics.
 *
 * Every slide transition switches cleanly to a distinct, ultra-crisp, animated scenic environment:
 * - River & Canal (নদী-নালা, খাল-বিল) with gliding wooden nouka boat & rippling reflections
 * - Mountains & Hills (পাহাড়-পর্বত) with misty layered peaks, sun rays & drifting clouds
 * - Market & Shops (হাট-বাজার, দোকানপাট, মার্কেট) with colorful striped awnings & warm bulbs
 * - Highway & Bus Terminal (রাস্তা-ঘাট, বাস স্ট্যান্ড, যানবাহন) with moving bus & car
 * - Launch Ghat (লঞ্চ ঘাট) with multi-deck Bangladeshi launch & pier
 * - Railway & Train (রেল, ট্রেন) with gliding locomotive, carriages & puffing steam
 * - Metro Rail & Flyover (মেট্রোরেল, উড়ন্ত ব্রিজ) with elevated viaduct & sleek metro train
 * - Grand Bridge & Culvert (সেতু, ব্রিজ, কালভার্ট) with truss spans & passing cars
 * - Village Home (ঘর-বাড়ি, গ্রাম-বাংলা) with thatched/tin houses, trees & courtyard
 * - World Skyline (দেশ-বিদেশ) with iconic silhouettes, flight arc & cruising airplane
 *
 * Also renders a rich, living motion-graphics interior inside the Subtitle Card Box.
 */
object DynamicWorldBackdrops {

    enum class WorldScene {
        RIVER_CANAL,
        MOUNTAINS,
        HAT_BAZAR,
        HIGHWAY_BUS,
        LAUNCH_GHAT,
        RAIL_TRAIN,
        METRO_FLYOVER,
        BRIDGE_CULVERT,
        VILLAGE_HOME,
        WORLD_SKYLINE
    }

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private const val INK = 0xFF1A222D.toInt()

    private fun resolveWorld(sceneHint: String, slideIndex: Int): WorldScene {
        val hay = sceneHint.lowercase()
        return when {
            listOf("মেট্রো", "মেট্রোরেল", "উড়ন্ত", "উড়ন্ত", "ফ্লাইওভার", "metro", "flyover", "monorail", "elevated").any { hay.contains(it) } ->
                WorldScene.METRO_FLYOVER
            listOf("লঞ্চ", "ঘাট", "সদরঘাট", "স্টিমার", "ফেরি", "launch", "ghat", "ferry", "terminal river").any { hay.contains(it) } ->
                WorldScene.LAUNCH_GHAT
            listOf("ট্রেন", "রেল", "স্টেশন", "train", "rail", "railway").any { hay.contains(it) } ->
                WorldScene.RAIL_TRAIN
            listOf("সেতু", "ব্রিজ", "পদ্মা", "কালভার্ট", "bridge", "culvert", "padma").any { hay.contains(it) } ->
                WorldScene.BRIDGE_CULVERT
            listOf("নদী", "নালা", "খাল", "বিল", "নৌকা", "হাওর", "river", "canal", "lake", "boat", "nouka").any { hay.contains(it) } ->
                WorldScene.RIVER_CANAL
            listOf("পাহাড়", "পাহাড়", "পর্বত", "টিলা", "ঝর্ণা", "mountain", "hill", "peak").any { hay.contains(it) } ->
                WorldScene.MOUNTAINS
            listOf("হাট", "বাজার", "দোকান", "মার্কেট", "শপিং", "ব্যবসা", "market", "bazar", "bazaar", "shop", "store", "mall").any { hay.contains(it) } ->
                WorldScene.HAT_BAZAR
            listOf("বাস", "রাস্তা", "ঘাট", "টার্মিনাল", "স্ট্যান্ড", "যানবাহন", "গাড়ি", "গাড়ি", "ট্রাফিক", "bus", "road", "highway", "traffic", "car", "transport").any { hay.contains(it) } ->
                WorldScene.HIGHWAY_BUS
            listOf("বিদেশ", "দেশ বিদেশ", "এয়ারপোর্ট", "বিমান", "বিশ্ব", "গ্লোবাল", "world", "global", "abroad", "airport", "flight", "travel", "international").any { hay.contains(it) } ->
                WorldScene.WORLD_SKYLINE
            listOf("ঘর", "বাড়ি", "বাড়ি", "গ্রাম", "উঠান", "খামার", "কৃষক", "village", "home", "house", "farm", "rural").any { hay.contains(it) } ->
                WorldScene.VILLAGE_HOME
            else -> {
                val all = WorldScene.values()
                all[((slideIndex % all.size) + all.size) % all.size]
            }
        }
    }

    /**
     * Draws an ultra-crisp, animated scenic background that changes automatically on every slide.
     */
    fun drawAnimatedWorldBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        backdrop: StudioBackdropPalette,
        theme: PhpStudioTheme,
        sceneHint: String,
        slideIndex: Int,
        timeSec: Float,
        beatLevel: Float
    ) {
        val world = resolveWorld(sceneHint, slideIndex)
        val isDarkTheme = theme.isDark && theme != PhpStudioTheme.LIGHT_CLEAN

        // Draw crisp animated world
        when (world) {
            WorldScene.RIVER_CANAL -> drawRiverCanalScene(canvas, w, h, timeSec, isDarkTheme)
            WorldScene.MOUNTAINS -> drawMountainScene(canvas, w, h, timeSec, isDarkTheme)
            WorldScene.HAT_BAZAR -> drawHatBazarScene(canvas, w, h, timeSec, isDarkTheme)
            WorldScene.HIGHWAY_BUS -> drawHighwayBusScene(canvas, w, h, timeSec, isDarkTheme)
            WorldScene.LAUNCH_GHAT -> drawLaunchGhatScene(canvas, w, h, timeSec, isDarkTheme)
            WorldScene.RAIL_TRAIN -> drawRailTrainScene(canvas, w, h, timeSec, isDarkTheme)
            WorldScene.METRO_FLYOVER -> drawMetroFlyoverScene(canvas, w, h, timeSec, isDarkTheme)
            WorldScene.BRIDGE_CULVERT -> drawBridgeCulvertScene(canvas, w, h, timeSec, isDarkTheme)
            WorldScene.VILLAGE_HOME -> drawVillageHomeScene(canvas, w, h, timeSec, isDarkTheme)
            WorldScene.WORLD_SKYLINE -> drawWorldSkylineScene(canvas, w, h, timeSec, isDarkTheme)
        }

        // Subtle atmospheric mood glaze so dark themes stay luxurious & cards pop brilliantly without losing scenic clarity
        val glazeAlpha = if (isDarkTheme) (48 + (beatLevel * 12).toInt()).coerceIn(0, 68) else 14
        fill.shader = LinearGradient(
            0f, 0f, 0f, h,
            withAlpha(if (isDarkTheme) backdrop.topColor else Color.WHITE, glazeAlpha),
            withAlpha(if (isDarkTheme) backdrop.bottomColor else backdrop.midColor, (glazeAlpha * 1.15f).toInt()),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, fill)
        fill.shader = null
    }

    // =========================================================================
    // 1. RIVER & CANAL (নদী-নালা / খাল-বিল)
    // =========================================================================
    private fun drawRiverCanalScene(canvas: Canvas, w: Float, h: Float, t: Float, dark: Boolean) {
        val m = min(w, h)
        val horizon = h * 0.56f
        drawSky(canvas, w, horizon, if (dark) 0xFF1D4E7A.toInt() else 0xFF56CCF2.toInt(), if (dark) 0xFF5690B8.toInt() else 0xFFE0F7FF.toInt())
        drawSunAndRays(canvas, w * 0.80f, h * 0.20f, m * 0.068f, t, 0xFFFDE047.toInt())
        drawClouds(canvas, w, h, t, 0.20f)
        drawBirds(canvas, w, h, t, horizon * 0.52f)

        // Far green riverbank
        val farBank = Path().apply {
            moveTo(0f, horizon)
            quadTo(w * 0.25f, horizon - h * 0.08f, w * 0.52f, horizon - h * 0.02f)
            quadTo(w * 0.80f, horizon - h * 0.09f, w, horizon - h * 0.01f)
            lineTo(w, horizon + h * 0.06f); lineTo(0f, horizon + h * 0.06f); close()
        }
        fill.color = if (dark) 0xFF1E5631.toInt() else 0xFF4CAF50.toInt()
        canvas.drawPath(farBank, fill)
        drawSimpleTree(canvas, w * 0.14f, horizon - h * 0.015f, m * 0.075f, 0xFF2E7D32.toInt())
        drawSimpleTree(canvas, w * 0.86f, horizon - h * 0.02f, m * 0.085f, 0xFF388E3C.toInt())

        // Wide shimmering river
        fill.shader = LinearGradient(0f, horizon, 0f, h, if (dark) 0xFF0E4D7B.toInt() else 0xFF0288D1.toInt(), if (dark) 0xFF072B47.toInt() else 0xFF01579B.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, horizon, w, h, fill); fill.shader = null

        // Animated water shimmer ripples
        drawWaterRipples(canvas, w, horizon + h * 0.04f, h * 0.94f, t)

        // Graceful gliding Bangladeshi wooden boat (নৌকা)
        val bx = ((t * w * 0.055f) % (w + m * 0.45f)) - m * 0.22f
        val by = horizon + h * 0.18f + sin(t * 2.4f) * (m * 0.008f)
        drawWoodenNouka(canvas, bx, by, m * 0.16f)

        // Soft near shore curve with reeds
        val shore = Path().apply {
            moveTo(0f, h * 0.88f)
            quadTo(w * 0.26f, h * 0.80f, w * 0.56f, h * 0.92f)
            lineTo(w * 0.56f, h); lineTo(0f, h); close()
        }
        fill.color = if (dark) 0xFF265C2E.toInt() else 0xFF66BB6A.toInt()
        canvas.drawPath(shore, fill)
    }

    // =========================================================================
    // 2. MOUNTAINS (পাহাড়-পর্বত)
    // =========================================================================
    private fun drawMountainScene(canvas: Canvas, w: Float, h: Float, t: Float, dark: Boolean) {
        val m = min(w, h)
        drawSky(canvas, w, h, if (dark) 0xFF2D1B4E.toInt() else 0xFFFF9A62.toInt(), if (dark) 0xFF6C3E75.toInt() else 0xFFFFE5B4.toInt())
        drawSunAndRays(canvas, w * 0.52f, h * 0.34f, m * 0.088f, t, 0xFFFFE066.toInt())
        drawClouds(canvas, w, h, t, 0.17f)
        drawBirds(canvas, w, h, t, h * 0.24f)

        // Distant misty ridge
        val m1 = Path().apply {
            moveTo(0f, h * 0.68f); lineTo(w * 0.18f, h * 0.38f); lineTo(w * 0.38f, h * 0.56f)
            lineTo(w * 0.62f, h * 0.30f); lineTo(w * 0.84f, h * 0.52f); lineTo(w, h * 0.36f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        fill.color = if (dark) 0xFF334155.toInt() else 0xFF64748B.toInt()
        canvas.drawPath(m1, fill)
        // Snow peak hints
        fill.color = 0xAAFFFFFF.toInt()
        val cap1 = Path().apply {
            moveTo(w * 0.62f, h * 0.30f); lineTo(w * 0.55f, h * 0.39f); lineTo(w * 0.69f, h * 0.39f); close()
        }
        canvas.drawPath(cap1, fill)

        // Mid emerald mountains
        val m2 = Path().apply {
            moveTo(0f, h * 0.58f); lineTo(w * 0.24f, h * 0.44f); lineTo(w * 0.48f, h * 0.64f)
            lineTo(w * 0.78f, h * 0.46f); lineTo(w, h * 0.60f); lineTo(w, h); lineTo(0f, h); close()
        }
        fill.color = if (dark) 0xFF14532D.toInt() else 0xFF2E7D32.toInt()
        canvas.drawPath(m2, fill)

        // Foreground lush valley
        val m3 = Path().apply {
            moveTo(0f, h * 0.74f)
            quadTo(w * 0.35f, h * 0.64f, w * 0.68f, h * 0.74f)
            quadTo(w * 0.86f, h * 0.68f, w, h * 0.76f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        fill.color = if (dark) 0xFF064E3B.toInt() else 0xFF43A047.toInt()
        canvas.drawPath(m3, fill)

        for (i in 0..6) {
            drawSimpleTree(canvas, w * (0.06f + i * 0.145f), h * 0.76f + (i % 2) * h * 0.02f, m * 0.065f, if (dark) 0xFF022C22.toInt() else 0xFF1B5E20.toInt())
        }
    }

    // =========================================================================
    // 3. HAT-BAZAR / MARKET / SHOPS (হাট-বাজার / দোকানপাট / মার্কেট)
    // =========================================================================
    private fun drawHatBazarScene(canvas: Canvas, w: Float, h: Float, t: Float, dark: Boolean) {
        val m = min(w, h)
        val groundY = h * 0.74f
        drawSky(canvas, w, groundY, if (dark) 0xFF1E293B.toInt() else 0xFF60A5FA.toInt(), if (dark) 0xFF475569.toInt() else 0xFFFEF3C7.toInt())
        drawClouds(canvas, w, h, t, 0.14f)

        // Market plaza ground
        fill.shader = LinearGradient(0f, groundY, 0f, h, if (dark) 0xFF334155.toInt() else 0xFFE2D3B8.toInt(), if (dark) 0xFF0F172A.toInt() else 0xFFC7B28E.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, groundY, w, h, fill); fill.shader = null

        // Colorful Bangladeshi shops & striped awnings
        val stallColors = intArrayOf(0xFFE11D48.toInt(), 0xFF059669.toInt(), 0xFF2563EB.toInt(), 0xFFD97706.toInt(), 0xFF7C3AED.toInt())
        val count = 5
        val sw = w / count
        for (i in 0 until count) {
            val sx = i * sw + sw * 0.05f
            val bw = sw * 0.90f
            val top = groundY - h * (0.24f + (i % 2) * 0.04f)
            // Shop wall
            fill.color = if (dark) 0xFF1E293B.toInt() else 0xFFFFFBEB.toInt()
            canvas.drawRect(sx, top, sx + bw, groundY, fill)
            stroke.color = INK; stroke.strokeWidth = max(1.8f, m * 0.003f)
            canvas.drawRect(sx, top, sx + bw, groundY, stroke)

            // Interior warm glow window
            fill.color = if (dark) 0x88FACC15.toInt() else 0xFFBFDBFE.toInt()
            canvas.drawRect(sx + bw * 0.14f, top + (groundY - top) * 0.36f, sx + bw * 0.86f, groundY - 4f, fill)

            // Striped colorful awning roof
            val roofY = top + (groundY - top) * 0.28f
            val c1 = stallColors[i % stallColors.size]
            val stripes = 5
            val strW = (bw + 8f) / stripes
            for (s in 0 until stripes) {
                fill.color = if (s % 2 == 0) c1 else Color.WHITE
                canvas.drawRect(sx - 4f + s * strW, top - m * 0.015f, sx - 4f + (s + 1) * strW, roofY, fill)
            }
            stroke.color = INK; canvas.drawRect(sx - 4f, top - m * 0.015f, sx + bw + 4f, roofY, stroke)
        }

        // Festive glowing string bulbs draped softly across the bazar
        val wire = Path().apply {
            moveTo(0f, h * 0.36f); quadTo(w * 0.5f, h * 0.48f, w, h * 0.34f)
        }
        stroke.color = if (dark) 0xFF94A3B8.toInt() else 0xFF475569.toInt(); stroke.strokeWidth = 2f
        canvas.drawPath(wire, stroke)
        val bulbColors = intArrayOf(0xFFFACC15.toInt(), 0xFFFF4D6D.toInt(), 0xFF38BDF8.toInt(), 0xFF4ADE80.toInt())
        for (i in 1..11) {
            val u = i / 12f
            val bx = u * w
            val by = (1 - u) * (1 - u) * h * 0.36f + 2 * (1 - u) * u * h * 0.48f + u * u * h * 0.34f
            val glow = 0.65f + 0.35f * sin(t * 4f + i * 0.9f)
            fill.color = withAlpha(bulbColors[i % bulbColors.size], (glow * 120).toInt())
            canvas.drawCircle(bx, by + 5f, m * 0.022f, fill)
            fill.color = bulbColors[i % bulbColors.size]
            canvas.drawCircle(bx, by + 5f, m * 0.008f, fill)
        }
    }

    // =========================================================================
    // 4. HIGHWAY / BUS TERMINAL / VEHICLES (রাস্তা-ঘাট, বাস স্ট্যান্ড, যানবাহন)
    // =========================================================================
    private fun drawHighwayBusScene(canvas: Canvas, w: Float, h: Float, t: Float, dark: Boolean) {
        val m = min(w, h)
        val roadTop = h * 0.66f
        val roadBot = h * 0.92f
        drawSky(canvas, w, roadTop, if (dark) 0xFF0F2942.toInt() else 0xFF4FC3F7.toInt(), if (dark) 0xFF334155.toInt() else 0xFFE1F5FE.toInt())
        drawClouds(canvas, w, h, t, 0.16f)

        // Green horizon strip & distant skyline
        fill.color = if (dark) 0xFF14532D.toInt() else 0xFF66BB6A.toInt()
        canvas.drawRect(0f, roadTop - h * 0.08f, w, roadTop, fill)
        for (i in 0..5) {
            drawSimpleTree(canvas, w * (0.08f + i * 0.17f), roadTop - h * 0.01f, m * 0.072f, if (dark) 0xFF064E3B.toInt() else 0xFF2E7D32.toInt())
        }

        // Bus stand shelter canopy
        val shX = w * 0.12f; val shW = m * 0.24f
        fill.color = if (dark) 0xFF475569.toInt() else 0xFF0EA5E9.toInt()
        canvas.drawRoundRect(RectF(shX, roadTop - m * 0.12f, shX + shW, roadTop - m * 0.095f), 6f, 6f, fill)
        fill.color = 0xFF64748B.toInt()
        canvas.drawRect(shX + shW * 0.15f, roadTop - m * 0.095f, shX + shW * 0.20f, roadTop, fill)
        canvas.drawRect(shX + shW * 0.80f, roadTop - m * 0.095f, shX + shW * 0.85f, roadTop, fill)

        // Street lamps with soft glow
        for (i in 0..3) {
            val lx = w * (0.20f + i * 0.22f)
            stroke.color = 0xFF475569.toInt(); stroke.strokeWidth = max(2.5f, m * 0.005f)
            canvas.drawLine(lx, roadTop, lx, roadTop - m * 0.18f, stroke)
            fill.color = if (dark) 0x99FDE047.toInt() else 0x44FDE047
            canvas.drawCircle(lx, roadTop - m * 0.18f, m * 0.036f, fill)
            fill.color = 0xFFFEF08A.toInt()
            canvas.drawCircle(lx, roadTop - m * 0.18f, m * 0.011f, fill)
        }

        // Crisp asphalt highway road
        fill.color = if (dark) 0xFF1F2937.toInt() else 0xFF374151.toInt()
        canvas.drawRect(0f, roadTop, w, roadBot, fill)
        fill.color = if (dark) 0xFF0F172A.toInt() else 0xFF81C784.toInt()
        canvas.drawRect(0f, roadBot, w, h, fill)

        // Scrolling yellow dashed lane divider
        val dash = max(18f, w * 0.045f)
        stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = max(3f, m * 0.007f)
        stroke.pathEffect = DashPathEffect(floatArrayOf(dash, dash * 0.9f), -(t * w * 0.14f) % (dash * 1.9f))
        canvas.drawLine(0f, (roadTop + roadBot) / 2f, w, (roadTop + roadBot) / 2f, stroke)
        stroke.pathEffect = null

        // Moving colorful Bangladeshi passenger bus
        val busW = m * 0.28f; val busH = m * 0.11f
        val busX = ((t * w * 0.14f) % (w + busW * 1.6f)) - busW * 0.8f
        drawCartoonBus(canvas, busX, roadTop + (roadBot - roadTop) * 0.26f, busW, busH)

        // Moving compact car going opposite direction
        val carW = m * 0.15f; val carH = m * 0.068f
        val carX = w - (((t * w * 0.20f) % (w + carW * 1.8f)) - carW * 0.6f)
        drawCartoonCar(canvas, carX, roadTop + (roadBot - roadTop) * 0.68f, carW, carH, 0xFFEF4444.toInt())
    }

    // =========================================================================
    // 5. LAUNCH GHAT (লঞ্চ ঘাট)
    // =========================================================================
    private fun drawLaunchGhatScene(canvas: Canvas, w: Float, h: Float, t: Float, dark: Boolean) {
        val m = min(w, h)
        val horizon = h * 0.56f
        drawSky(canvas, w, horizon, if (dark) 0xFF1E1B4B.toInt() else 0xFFFB923C.toInt(), if (dark) 0xFF4C1D95.toInt() else 0xFFFEF08A.toInt())
        drawSunAndRays(canvas, w * 0.22f, horizon - h * 0.06f, m * 0.075f, t, 0xFFFDE047.toInt())
        drawClouds(canvas, w, h, t, 0.18f)

        // Wide golden-blue river
        fill.shader = LinearGradient(0f, horizon, 0f, h, if (dark) 0xFF0C4A6E.toInt() else 0xFF0EA5E9.toInt(), if (dark) 0xFF082F49.toInt() else 0xFF0369A1.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, horizon, w, h, fill); fill.shader = null
        drawWaterRipples(canvas, w, horizon + h * 0.03f, h * 0.94f, t)

        // Grand multi-deck Bangladeshi Launch gliding gently on river
        val lx = w * 0.54f + sin(t * 0.45f) * (w * 0.06f)
        val ly = horizon + h * 0.08f + sin(t * 1.9f) * (m * 0.006f)
        val lw = m * 0.42f; val lh = m * 0.18f
        // Hull
        val hull = Path().apply {
            moveTo(lx - lw * 0.48f, ly)
            lineTo(lx + lw * 0.52f, ly)
            lineTo(lx + lw * 0.42f, ly + lh * 0.32f)
            lineTo(lx - lw * 0.42f, ly + lh * 0.32f); close()
        }
        fill.color = 0xFF1E3A8A.toInt(); canvas.drawPath(hull, fill)
        // Lower deck
        fill.color = 0xFFF8FAFC.toInt()
        canvas.drawRect(lx - lw * 0.40f, ly - lh * 0.28f, lx + lw * 0.38f, ly, fill)
        // Red stripe
        fill.color = 0xFFDC2626.toInt()
        canvas.drawRect(lx - lw * 0.40f, ly - lh * 0.07f, lx + lw * 0.38f, ly, fill)
        // Upper deck
        fill.color = 0xFFFFFFFF.toInt()
        canvas.drawRect(lx - lw * 0.30f, ly - lh * 0.52f, lx + lw * 0.28f, ly - lh * 0.28f, fill)
        // Bridge / top cabin
        fill.color = 0xFF0284C7.toInt()
        canvas.drawRoundRect(RectF(lx - lw * 0.16f, ly - lh * 0.72f, lx + lw * 0.14f, ly - lh * 0.52f), 5f, 5f, fill)
        // Glowing warm cabin windows
        fill.color = 0xFFFACC15.toInt()
        for (i in 0..7) {
            canvas.drawRect(lx - lw * 0.36f + i * (lw * 0.09f), ly - lh * 0.22f, lx - lw * 0.30f + i * (lw * 0.09f), ly - lh * 0.12f, fill)
        }
        for (i in 0..5) {
            canvas.drawRect(lx - lw * 0.26f + i * (lw * 0.09f), ly - lh * 0.45f, lx - lw * 0.20f + i * (lw * 0.09f), ly - lh * 0.35f, fill)
        }

        // Pontoon Ghat pier on left
        val pierY = horizon + h * 0.24f
        fill.color = 0xFF78350F.toInt()
        canvas.drawRect(0f, pierY, w * 0.28f, pierY + m * 0.032f, fill)
        for (i in 0..3) {
            canvas.drawRect(w * (0.04f + i * 0.07f), pierY, w * (0.04f + i * 0.07f) + 6f, pierY + m * 0.10f, fill)
        }
    }

    // =========================================================================
    // 6. RAILWAY & TRAIN (রেল / ট্রেন)
    // =========================================================================
    private fun drawRailTrainScene(canvas: Canvas, w: Float, h: Float, t: Float, dark: Boolean) {
        val m = min(w, h)
        val groundY = h * 0.72f
        drawSky(canvas, w, groundY, if (dark) 0xFF172554.toInt() else 0xFF38BDF8.toInt(), if (dark) 0xFF334155.toInt() else 0xFFE0F2FE.toInt())
        drawClouds(canvas, w, h, t, 0.16f)
        drawSunAndRays(canvas, w * 0.82f, h * 0.18f, m * 0.06f, t, 0xFFFDE047.toInt())

        // Green rolling countryside
        val hill = Path().apply {
            moveTo(0f, groundY)
            quadTo(w * 0.3f, groundY - h * 0.14f, w * 0.65f, groundY - h * 0.04f)
            quadTo(w * 0.86f, groundY - h * 0.12f, w, groundY - h * 0.02f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        fill.color = if (dark) 0xFF14532D.toInt() else 0xFF4ADE80.toInt()
        canvas.drawPath(hill, fill)

        // Foreground embankment & steel rail track
        fill.color = if (dark) 0xFF292524.toInt() else 0xFF92400E.toInt()
        canvas.drawRect(0f, groundY, w, groundY + m * 0.04f, fill)
        fill.color = if (dark) 0xFF064E3B.toInt() else 0xFF22C55E.toInt()
        canvas.drawRect(0f, groundY + m * 0.04f, w, h, fill)
        stroke.color = 0xFFCBD5E1.toInt(); stroke.strokeWidth = max(3f, m * 0.006f)
        canvas.drawLine(0f, groundY + m * 0.008f, w, groundY + m * 0.008f, stroke)

        // Animated gliding Bangladesh Railway style train (red & green!)
        val carW = m * 0.22f; val carH = m * 0.092f; val gap = m * 0.015f
        val trainLen = (carW + gap) * 4
        val tx = ((t * w * 0.18f) % (w + trainLen + 120f)) - trainLen
        val ty = groundY - carH - m * 0.004f
        for (i in 0..3) {
            val cx = tx + i * (carW + gap)
            val isEngine = (i == 3)
            fill.color = if (isEngine) 0xFFB91C1C.toInt() else 0xFF047857.toInt()
            canvas.drawRoundRect(RectF(cx, ty, cx + carW, ty + carH), 8f, 8f, fill)
            // Golden/red stripe
            fill.color = 0xFFFACC15.toInt()
            canvas.drawRect(cx, ty + carH * 0.68f, cx + carW, ty + carH * 0.78f, fill)
            // Glowing passenger windows
            fill.color = 0xFFFEF08A.toInt()
            val wins = if (isEngine) 2 else 4
            val ww = carW / (wins + 1.4f)
            for (k in 0 until wins) {
                canvas.drawRoundRect(RectF(cx + ww * 0.6f + k * ww * 1.15f, ty + carH * 0.22f, cx + ww * 1.45f + k * ww * 1.15f, ty + carH * 0.54f), 4f, 4f, fill)
            }
            // Steam puff from locomotive
            if (isEngine) {
                for (p in 0..2) {
                    val pr = m * (0.018f + p * 0.010f)
                    fill.color = withAlpha(Color.WHITE, (170 - p * 45).coerceAtLeast(30))
                    canvas.drawCircle(cx + carW * 0.78f - p * m * 0.042f - sin(t * 5f + p) * 4f, ty - pr * 1.4f - p * m * 0.025f, pr, fill)
                }
            }
        }
    }

    // =========================================================================
    // 7. METRO RAIL & FLYOVER (মেট্রোরেল / উড়ন্ত ব্রিজ)
    // =========================================================================
    private fun drawMetroFlyoverScene(canvas: Canvas, w: Float, h: Float, t: Float, dark: Boolean) {
        val m = min(w, h)
        drawSky(canvas, w, h, if (dark) 0xFF0F172A.toInt() else 0xFF38BDF8.toInt(), if (dark) 0xFF1E3A5F.toInt() else 0xFFE0F2FE.toInt())
        drawClouds(canvas, w, h, t, 0.14f)

        // Crisp city skyline behind viaduct
        val base = h * 0.84f
        val bHeights = floatArrayOf(0.28f, 0.42f, 0.32f, 0.50f, 0.36f, 0.46f, 0.30f, 0.44f, 0.34f)
        val bw = w / bHeights.size
        bHeights.forEachIndexed { i, hf ->
            fill.color = if (dark) 0xFF1E293B.toInt() else 0xFFCBD5E1.toInt()
            canvas.drawRect(i * bw + 4f, base - h * hf, (i + 1) * bw - 4f, base, fill)
        }

        // Elevated concrete viaduct deck + pillars
        val deckY = h * 0.62f
        fill.color = if (dark) 0xFF475569.toInt() else 0xFF94A3B8.toInt()
        for (i in 0..4) {
            val px = w * (0.10f + i * 0.20f)
            canvas.drawRect(px - m * 0.02f, deckY + m * 0.03f, px + m * 0.02f, h, fill)
        }
        fill.color = if (dark) 0xFF64748B.toInt() else 0xFFE2E8F0.toInt()
        canvas.drawRect(0f, deckY, w, deckY + m * 0.038f, fill)
        fill.color = 0xFF059669.toInt()
        canvas.drawRect(0f, deckY, w, deckY + m * 0.008f, fill)

        // Sleek gliding Dhaka Metro Rail train (silver + emerald + red accent!)
        val trainW = m * 0.62f; val trainH = m * 0.072f
        val mx = ((t * w * 0.22f) % (w + trainW * 1.4f)) - trainW * 1.1f
        val my = deckY - trainH
        fill.color = 0xFFF8FAFC.toInt()
        canvas.drawRoundRect(RectF(mx, my, mx + trainW, my + trainH), trainH * 0.36f, trainH * 0.36f, fill)
        fill.color = 0xFF059669.toInt()
        canvas.drawRect(mx + 6f, my + trainH * 0.60f, mx + trainW - 6f, my + trainH * 0.80f, fill)
        fill.color = 0xFFDC2626.toInt()
        canvas.drawRect(mx + 10f, my + trainH * 0.80f, mx + trainW - 10f, my + trainH * 0.90f, fill)
        fill.color = 0xFF0F172A.toInt()
        val nw = trainW / 8.5f
        for (i in 0..6) {
            canvas.drawRoundRect(RectF(mx + nw * 0.5f + i * nw * 1.1f, my + trainH * 0.20f, mx + nw * 1.32f + i * nw * 1.1f, my + trainH * 0.52f), 4f, 4f, fill)
        }

        // Ground strip
        fill.color = if (dark) 0xFF0F172A.toInt() else 0xFF64748B.toInt()
        canvas.drawRect(0f, base, w, h, fill)
    }

    // =========================================================================
    // 8. GRAND BRIDGE / CULVERT (সেতু / ব্রিজ / পদ্মা সেতু)
    // =========================================================================
    private fun drawBridgeCulvertScene(canvas: Canvas, w: Float, h: Float, t: Float, dark: Boolean) {
        val m = min(w, h)
        val horizon = h * 0.64f
        drawSky(canvas, w, horizon, if (dark) 0xFF0C4A6E.toInt() else 0xFF38BDF8.toInt(), if (dark) 0xFF334155.toInt() else 0xFFBAE6FD.toInt())
        drawSunAndRays(canvas, w * 0.78f, h * 0.20f, m * 0.068f, t, 0xFFFDE047.toInt())
        drawClouds(canvas, w, h, t, 0.17f)

        // Wide river below bridge
        fill.shader = LinearGradient(0f, horizon, 0f, h, if (dark) 0xFF0369A1.toInt() else 0xFF0284C7.toInt(), if (dark) 0xFF082F49.toInt() else 0xFF0C4A6E.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, horizon, w, h, fill); fill.shader = null
        drawWaterRipples(canvas, w, horizon + h * 0.03f, h * 0.94f, t)

        // Bridge pillars
        val deckY = h * 0.58f
        fill.color = if (dark) 0xFF94A3B8.toInt() else 0xFFE2E8F0.toInt()
        val piers = floatArrayOf(0.14f, 0.38f, 0.62f, 0.86f)
        piers.forEach { pf ->
            val px = w * pf
            canvas.drawRect(px - m * 0.022f, deckY, px + m * 0.022f, h * 0.84f, fill)
        }

        // Steel truss spans (Padma Bridge style!)
        val trussTop = deckY - m * 0.095f
        stroke.color = if (dark) 0xFFCBD5E1.toInt() else 0xFF475569.toInt()
        stroke.strokeWidth = max(2.2f, m * 0.005f)
        canvas.drawLine(0f, trussTop, w, trussTop, stroke)
        canvas.drawLine(0f, deckY, w, deckY, stroke)
        val segs = 12
        val sw = w / segs
        for (i in 0 until segs) {
            val x1 = i * sw; val x2 = (i + 1) * sw
            canvas.drawLine(x1, deckY, (x1 + x2) / 2f, trussTop, stroke)
            canvas.drawLine((x1 + x2) / 2f, trussTop, x2, deckY, stroke)
        }

        // Bridge deck
        fill.color = if (dark) 0xFF334155.toInt() else 0xFF64748B.toInt()
        canvas.drawRect(0f, deckY, w, deckY + m * 0.028f, fill)

        // Cars smoothly passing over the bridge
        val cw = m * 0.09f; val ch = m * 0.036f
        val c1 = ((t * w * 0.16f) % (w + cw * 2)) - cw
        val c2 = w - (((t * w * 0.13f + w * 0.5f) % (w + cw * 2)) - cw)
        drawCartoonCar(canvas, c1, deckY - ch, cw, ch, 0xFFFACC15.toInt())
        drawCartoonCar(canvas, c2, deckY - ch, cw, ch, 0xFFEF4444.toInt())
    }

    // =========================================================================
    // 9. VILLAGE HOME (ঘর-বাড়ি / গ্রাম-বাংলা)
    // =========================================================================
    private fun drawVillageHomeScene(canvas: Canvas, w: Float, h: Float, t: Float, dark: Boolean) {
        val m = min(w, h)
        val groundY = h * 0.66f
        drawSky(canvas, w, groundY, if (dark) 0xFF1E3A5F.toInt() else 0xFF7FD3FA.toInt(), if (dark) 0xFF475569.toInt() else 0xFFD9F3FF.toInt())
        drawSunAndRays(canvas, w * 0.80f, h * 0.18f, m * 0.068f, t, 0xFFFDE047.toInt())
        drawClouds(canvas, w, h, t, 0.17f)
        drawBirds(canvas, w, h, t, h * 0.22f)

        // Rolling green hills
        val hill = Path().apply {
            moveTo(0f, groundY)
            quadTo(w * 0.28f, groundY - h * 0.16f, w * 0.58f, groundY - h * 0.04f)
            quadTo(w * 0.84f, groundY - h * 0.15f, w, groundY - h * 0.03f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        fill.color = if (dark) 0xFF1E5631.toInt() else 0xFF86C96E.toInt()
        canvas.drawPath(hill, fill)

        // Warm village courtyard
        fill.shader = LinearGradient(0f, groundY, 0f, h, if (dark) 0xFF785A32.toInt() else 0xFFEAC88F.toInt(), if (dark) 0xFF4A3519.toInt() else 0xFFD9AE6E.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, groundY, w, h, fill); fill.shader = null

        // Village houses
        drawSimpleVillageHouse(canvas, w * 0.26f, groundY, m * 0.22f, 0xFFB45309.toInt())
        drawSimpleVillageHouse(canvas, w * 0.72f, groundY, m * 0.19f, 0xFF047857.toInt())
        drawSimpleTree(canvas, w * 0.10f, groundY, m * 0.10f, if (dark) 0xFF14532D.toInt() else 0xFF2E7D32.toInt())
        drawSimpleTree(canvas, w * 0.90f, groundY, m * 0.095f, if (dark) 0xFF14532D.toInt() else 0xFF388E3C.toInt())
    }

    // =========================================================================
    // 10. WORLD SKYLINE (দেশ-বিদেশ / গ্লোবাল)
    // =========================================================================
    private fun drawWorldSkylineScene(canvas: Canvas, w: Float, h: Float, t: Float, dark: Boolean) {
        val m = min(w, h)
        val groundY = h * 0.74f
        drawSky(canvas, w, groundY, if (dark) 0xFF0F172A.toInt() else 0xFF1E40AF.toInt(), if (dark) 0xFF312E81.toInt() else 0xFF93C5FD.toInt())
        drawClouds(canvas, w, h, t, 0.22f)

        // Subtle curved global flight arc
        val arc = Path().apply { moveTo(w * 0.08f, h * 0.42f); quadTo(w * 0.50f, h * 0.10f, w * 0.92f, h * 0.38f) }
        stroke.color = 0x77FFFFFF.toInt(); stroke.strokeWidth = max(2f, m * 0.004f)
        stroke.pathEffect = DashPathEffect(floatArrayOf(12f, 10f), -(t * 40f) % 22f)
        canvas.drawPath(arc, stroke); stroke.pathEffect = null

        // Cruising white airplane along arc
        val u = (t * 0.12f) % 1f
        val px = (1 - u) * (1 - u) * w * 0.08f + 2 * (1 - u) * u * w * 0.50f + u * u * w * 0.92f
        val py = (1 - u) * (1 - u) * h * 0.42f + 2 * (1 - u) * u * h * 0.10f + u * u * h * 0.38f
        drawTinyPlane(canvas, px, py, m * 0.042f)

        // Iconic world silhouette skyline (skyscrapers + tower + dome)
        fill.color = if (dark) 0xFF0B1120.toInt() else 0xFF1E293B.toInt()
        val hs = floatArrayOf(0.18f, 0.30f, 0.16f, 0.44f, 0.22f, 0.34f, 0.20f, 0.38f, 0.24f, 0.28f)
        val bw = w / hs.size
        hs.forEachIndexed { i, hf ->
            canvas.drawRect(i * bw + 3f, groundY - h * hf, (i + 1) * bw - 3f, groundY, fill)
        }
        // Spire / Eiffel-style silhouette
        val spire = Path().apply {
            moveTo(w * 0.33f, groundY); lineTo(w * 0.365f, groundY - h * 0.48f); lineTo(w * 0.40f, groundY); close()
        }
        canvas.drawPath(spire, fill)
        // Ground glow
        fill.color = if (dark) 0xFF020617.toInt() else 0xFF0F172A.toInt()
        canvas.drawRect(0f, groundY, w, h, fill)
    }

    // =========================================================================
    // LIVING PREMIUM SUBTITLE CARD INTERIOR GRAPHICS
    // =========================================================================
    /**
     * Draws an alive, broadcast-quality graphic design background strictly inside the clipped
     * Subtitle Card Box—while preserving razor-sharp contrast for big Bengali text.
     */
    fun drawLivingSubtitleCardGraphics(
        canvas: Canvas,
        rect: RectF,
        radius: Float,
        primaryColor: Int,
        effectiveIsDark: Boolean,
        timeSec: Float,
        minDim: Float
    ) {
        val w = rect.width()
        val h = rect.height()
        val cardMin = min(w, h)

        // 1. Breathing opposite-corner aurora radial glows
        val breatheA = 0.5f + 0.5f * sin(timeSec * 1.4f)
        val breatheB = 0.5f + 0.5f * cos(timeSec * 1.15f)
        val glowAlpha = if (effectiveIsDark) (36 + (breatheA * 32).toInt()) else (22 + (breatheA * 20).toInt())
        fill.shader = RadialGradient(
            rect.left + w * (0.18f + 0.12f * sin(timeSec * 0.6f)),
            rect.top + h * 0.16f,
            max(w, h) * 0.68f,
            withAlpha(primaryColor, glowAlpha),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(rect, fill); fill.shader = null

        val secGlow = 0xFF38BDF8.toInt()
        fill.shader = RadialGradient(
            rect.right - w * 0.15f,
            rect.bottom - h * 0.15f,
            max(w, h) * 0.62f,
            withAlpha(secGlow, if (effectiveIsDark) (28 + (breatheB * 26).toInt()) else 18),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(rect, fill); fill.shader = null

        // 2. Crisp translucent diagonal geometric ribbon bands
        val rib1 = Path().apply {
            moveTo(rect.right - w * 0.36f, rect.top)
            lineTo(rect.right - w * 0.14f, rect.top)
            lineTo(rect.right - w * 0.42f, rect.bottom)
            lineTo(rect.right - w * 0.64f, rect.bottom)
            close()
        }
        fill.color = withAlpha(if (effectiveIsDark) Color.WHITE else primaryColor, if (effectiveIsDark) 10 else 12)
        canvas.drawPath(rib1, fill)

        // 3. Soft concentric orbital rings in bottom-right corner
        val orbCx = rect.right - cardMin * 0.10f
        val orbCy = rect.bottom - cardMin * 0.08f
        stroke.color = withAlpha(primaryColor, if (effectiveIsDark) 42 else 34)
        stroke.strokeWidth = max(1.4f, minDim * 0.0026f)
        for (i in 1..3) {
            val r = cardMin * (0.18f + i * 0.11f) + sin(timeSec * 1.8f + i) * 3f
            canvas.drawCircle(orbCx, orbCy, r, stroke)
        }

        // 4. Gentle floating luminous bokeh orbs drifting inside card
        for (i in 0..4) {
            val ox = rect.left + w * (0.16f + (i * 0.19f + 0.06f * sin(timeSec * 0.8f + i)) % 0.82f)
            val oy = rect.bottom - (((timeSec * (12f + i * 3f) + i * 55f) % h))
            val or = max(2.5f, cardMin * (0.014f + (i % 2) * 0.010f))
            fill.color = withAlpha(if (i % 2 == 0) primaryColor else 0xFF38BDF8.toInt(), if (effectiveIsDark) 48 else 28)
            canvas.drawCircle(ox, oy, or, fill)
        }

        // 5. Minimal corner accent dot matrix (top-right)
        val dotR = max(1.8f, minDim * 0.0036f)
        val dotGap = dotR * 4.2f
        val startDx = rect.right - cardMin * 0.08f - dotGap * 3f
        val startDy = rect.top + cardMin * 0.08f
        fill.color = withAlpha(primaryColor, if (effectiveIsDark) 62 else 46)
        for (row in 0..2) {
            for (col in 0..3) {
                canvas.drawCircle(startDx + col * dotGap, startDy + row * dotGap, dotR, fill)
            }
        }

        // 6. Luxury inner hairline frame + 4 crisp L-shaped tech corner brackets
        val inset = max(8f, cardMin * 0.036f)
        val innerR = (radius - inset * 0.5f).coerceAtLeast(6f)
        val innerRect = RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset)
        stroke.color = withAlpha(if (effectiveIsDark) Color.WHITE else primaryColor, if (effectiveIsDark) 26 else 32)
        stroke.strokeWidth = max(1.2f, minDim * 0.002f)
        canvas.drawRoundRect(innerRect, innerR, innerR, stroke)

        val bl = max(12f, cardMin * 0.075f)
        stroke.color = withAlpha(primaryColor, if (effectiveIsDark) 195 else 175)
        stroke.strokeWidth = max(2.4f, minDim * 0.0044f)
        // Top-left
        canvas.drawLine(innerRect.left, innerRect.top + bl, innerRect.left, innerRect.top, stroke)
        canvas.drawLine(innerRect.left, innerRect.top, innerRect.left + bl, innerRect.top, stroke)
        // Top-right
        canvas.drawLine(innerRect.right - bl, innerRect.top, innerRect.right, innerRect.top, stroke)
        canvas.drawLine(innerRect.right, innerRect.top, innerRect.right, innerRect.top + bl, stroke)
        // Bottom-left
        canvas.drawLine(innerRect.left, innerRect.bottom - bl, innerRect.left, innerRect.bottom, stroke)
        canvas.drawLine(innerRect.left, innerRect.bottom, innerRect.left + bl, innerRect.bottom, stroke)
        // Bottom-right
        canvas.drawLine(innerRect.right - bl, innerRect.bottom, innerRect.right, innerRect.bottom, stroke)
        canvas.drawLine(innerRect.right, innerRect.bottom - bl, innerRect.right, innerRect.bottom, stroke)
    }

    // =========================================================================
    // SMALL REUSABLE VECTOR HELPERS
    // =========================================================================
    private fun drawSky(canvas: Canvas, w: Float, h: Float, top: Int, bottom: Int) {
        fill.shader = LinearGradient(0f, 0f, 0f, h, top, bottom, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, fill); fill.shader = null
    }

    private fun drawSunAndRays(canvas: Canvas, x: Float, y: Float, r: Float, t: Float, color: Int) {
        fill.color = withAlpha(color, 60)
        canvas.drawCircle(x, y, r * (1.42f + 0.08f * sin(t * 2f)), fill)
        fill.color = color
        canvas.drawCircle(x, y, r, fill)
    }

    private fun drawClouds(canvas: Canvas, w: Float, h: Float, t: Float, yFrac: Float) {
        val m = min(w, h)
        val drift1 = (t * w * 0.018f) % (w + m * 0.35f)
        val drift2 = ((t * w * 0.012f) + w * 0.55f) % (w + m * 0.35f)
        drawSingleCloud(canvas, drift1 - m * 0.16f, h * yFrac, m * 0.055f)
        drawSingleCloud(canvas, drift2 - m * 0.16f, h * (yFrac + 0.07f), m * 0.044f)
    }

    private fun drawSingleCloud(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        fill.color = 0xE6FFFFFF.toInt()
        canvas.drawCircle(cx, cy, r, fill)
        canvas.drawCircle(cx - r * 0.85f, cy + r * 0.2f, r * 0.72f, fill)
        canvas.drawCircle(cx + r * 0.88f, cy + r * 0.22f, r * 0.68f, fill)
    }

    private fun drawBirds(canvas: Canvas, w: Float, h: Float, t: Float, baseY: Float) {
        stroke.color = 0x991E293B.toInt(); stroke.strokeWidth = max(1.8f, min(w, h) * 0.0032f)
        for (i in 0..2) {
            val bx = ((t * w * 0.045f + i * w * 0.28f) % (w + 60f)) - 30f
            val by = baseY + sin(t * 3f + i) * 10f + i * 16f
            val wing = 6f + sin(t * 9f + i * 1.4f) * 4f
            canvas.drawLine(bx - 10f, by - wing, bx, by, stroke)
            canvas.drawLine(bx, by, bx + 10f, by - wing, stroke)
        }
    }

    private fun drawWaterRipples(canvas: Canvas, w: Float, top: Float, bottom: Float, t: Float) {
        stroke.color = 0x4DFFFFFF.toInt(); stroke.strokeWidth = 2.4f
        for (i in 0..7) {
            val ry = top + (bottom - top) * (i / 8f)
            val rx = ((t * (28f + i * 8f) + i * 130f) % (w + 140f)) - 70f
            canvas.drawLine(rx, ry, rx + w * (0.08f + (i % 3) * 0.03f), ry, stroke)
        }
    }

    private fun drawWoodenNouka(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val hull = Path().apply {
            moveTo(cx - size, cy); lineTo(cx + size, cy)
            quadTo(cx + size * 0.72f, cy + size * 0.36f, cx, cy + size * 0.36f)
            quadTo(cx - size * 0.72f, cy + size * 0.36f, cx - size, cy); close()
        }
        fill.color = 0xFF78350F.toInt(); canvas.drawPath(hull, fill)
        // Colorful canopy (ছই)
        val canopy = RectF(cx - size * 0.45f, cy - size * 0.34f, cx + size * 0.38f, cy + 2f)
        fill.color = 0xFFD97706.toInt(); canvas.drawRoundRect(canopy, size * 0.25f, size * 0.25f, fill)
        stroke.color = INK; stroke.strokeWidth = max(1.8f, size * 0.025f)
        canvas.drawPath(hull, stroke); canvas.drawRoundRect(canopy, size * 0.25f, size * 0.25f, stroke)
    }

    private fun drawSimpleTree(canvas: Canvas, cx: Float, groundY: Float, size: Float, leafColor: Int) {
        fill.color = 0xFF6D4C41.toInt()
        canvas.drawRect(cx - size * 0.14f, groundY - size * 0.65f, cx + size * 0.14f, groundY, fill)
        fill.color = leafColor
        canvas.drawCircle(cx, groundY - size * 0.85f, size * 0.56f, fill)
    }

    private fun drawSimpleVillageHouse(canvas: Canvas, cx: Float, groundY: Float, size: Float, roofColor: Int) {
        val hw = size * 0.92f; val hh = size * 0.48f
        fill.color = 0xFFFEF3C7.toInt()
        canvas.drawRect(cx - hw / 2f, groundY - hh, cx + hw / 2f, groundY, fill)
        val roof = Path().apply {
            moveTo(cx - hw * 0.62f, groundY - hh + 4f)
            lineTo(cx, groundY - hh * 1.65f)
            lineTo(cx + hw * 0.62f, groundY - hh + 4f); close()
        }
        fill.color = roofColor; canvas.drawPath(roof, fill)
        fill.color = 0xFF78350F.toInt()
        canvas.drawRect(cx - hw * 0.12f, groundY - hh * 0.62f, cx + hw * 0.12f, groundY, fill)
        fill.color = 0xFF38BDF8.toInt()
        canvas.drawRect(cx - hw * 0.38f, groundY - hh * 0.60f, cx - hw * 0.22f, groundY - hh * 0.34f, fill)
        canvas.drawRect(cx + hw * 0.22f, groundY - hh * 0.60f, cx + hw * 0.38f, groundY - hh * 0.34f, fill)
        stroke.color = INK; stroke.strokeWidth = max(1.8f, size * 0.018f)
        canvas.drawRect(cx - hw / 2f, groundY - hh, cx + hw / 2f, groundY, stroke)
        canvas.drawPath(roof, stroke)
    }

    private fun drawCartoonBus(canvas: Canvas, x: Float, y: Float, w: Float, h: Float) {
        fill.color = 0xFF059669.toInt()
        canvas.drawRoundRect(RectF(x, y, x + w, y + h), h * 0.20f, h * 0.20f, fill)
        fill.color = 0xFFEF4444.toInt()
        canvas.drawRect(x + 4f, y + h * 0.60f, x + w - 4f, y + h * 0.78f, fill)
        fill.color = 0xFFBAE6FD.toInt()
        for (i in 0..3) {
            val ww = w * 0.17f
            canvas.drawRoundRect(RectF(x + w * 0.08f + i * w * 0.22f, y + h * 0.18f, x + w * 0.08f + i * w * 0.22f + ww, y + h * 0.50f), 4f, 4f, fill)
        }
        fill.color = 0xFF0F172A.toInt()
        canvas.drawCircle(x + w * 0.22f, y + h, h * 0.20f, fill)
        canvas.drawCircle(x + w * 0.78f, y + h, h * 0.20f, fill)
    }

    private fun drawCartoonCar(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, bodyColor: Int) {
        fill.color = bodyColor
        canvas.drawRoundRect(RectF(x, y + h * 0.35f, x + w, y + h), h * 0.24f, h * 0.24f, fill)
        val top = Path().apply {
            moveTo(x + w * 0.18f, y + h * 0.38f)
            lineTo(x + w * 0.34f, y)
            lineTo(x + w * 0.68f, y)
            lineTo(x + w * 0.84f, y + h * 0.38f); close()
        }
        canvas.drawPath(top, fill)
        fill.color = 0xFFBAE6FD.toInt()
        canvas.drawRect(x + w * 0.34f, y + h * 0.10f, x + w * 0.66f, y + h * 0.36f, fill)
        fill.color = 0xFF0F172A.toInt()
        canvas.drawCircle(x + w * 0.24f, y + h, h * 0.22f, fill)
        canvas.drawCircle(x + w * 0.76f, y + h, h * 0.22f, fill)
    }

    private fun drawTinyPlane(canvas: Canvas, cx: Float, cy: Float, s: Float) {
        canvas.save(); canvas.translate(cx, cy); canvas.rotate(-6f)
        fill.color = Color.WHITE
        canvas.drawRoundRect(RectF(-s, -s * 0.2f, s, s * 0.2f), s * 0.2f, s * 0.2f, fill)
        val wing = Path().apply { moveTo(-s * 0.1f, 0f); lineTo(-s * 0.55f, -s * 0.65f); lineTo(s * 0.22f, 0f); close() }
        canvas.drawPath(wing, fill)
        val tail = Path().apply { moveTo(-s * 0.72f, 0f); lineTo(-s * 1.05f, -s * 0.42f); lineTo(-s * 0.55f, 0f); close() }
        canvas.drawPath(tail, fill)
        canvas.restore()
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }
}
