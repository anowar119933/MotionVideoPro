package com.example.graphics

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * 2027-2028 Cinema Film Look & Optical Depth Engine:
 * Provides cohesive color grading LUT overlays, volumetric sunbeams/god rays,
 * horizon atmospheric depth haze, fast-moving foreground parallax silhouettes/bokeh,
 * cached 2-3% film grain texture, actor rim lighting + double contact shadows,
 * and smooth cross-slide cinema transitions (zero double-render RAM overhead).
 */
object CinemaFilmLookEngine {

    enum class FilmGradePreset(val key: String, val labelBn: String) {
        AUTO("auto", "অটো সিনেমা গ্রেড"),
        GOLDEN_HOUR("golden_hour", "গোল্ডেন আওয়ার (সোনালী রোদ)"),
        TEAL_ORANGE("teal_orange", "টিল অ্যান্ড অরেঞ্জ (ফিল্ম)"),
        WARM_DOCUMENTARY("warm_doc", "ওয়ার্ম ডকুমেন্টারি"),
        MOODY_NIGHT("moody_night", "মুডি নাইট (রাত/রহস্য)"),
        NEWSROOM_CRISP("newsroom", "নিউজরুম ক্রিস্প"),
        VILLAGE_NATURAL("village_natural", "ন্যাচারাল গ্রাম/প্রকৃতি"),
        NONE("none", "সাধারণ (গ্রেড ছাড়া)");

        companion object {
            fun fromKey(raw: String?): FilmGradePreset {
                val k = raw?.trim()?.lowercase()?.replace("-", "_") ?: return AUTO
                return entries.firstOrNull { it.key == k || it.name.equals(k, true) } ?: when {
                    k.contains("gold") || k.contains("sun") || k.contains("afternoon") || k.contains("বিকেল") || k.contains("সন্ধ্যা") -> GOLDEN_HOUR
                    k.contains("teal") || k.contains("cinema") || k.contains("film") || k.contains("movie") -> TEAL_ORANGE
                    k.contains("doc") || k.contains("warm") || k.contains("emotional") || k.contains("story") -> WARM_DOCUMENTARY
                    k.contains("night") || k.contains("dark") || k.contains("moody") || k.contains("রাত") || k.contains("thriller") -> MOODY_NIGHT
                    k.contains("news") || k.contains("election") || k.contains("tech") || k.contains("ai") || k.contains("সংবাদ") -> NEWSROOM_CRISP
                    k.contains("village") || k.contains("nature") || k.contains("farm") || k.contains("গ্রাম") || k.contains("প্রকৃতি") -> VILLAGE_NATURAL
                    k == "off" || k == "none" -> NONE
                    else -> AUTO
                }
            }
        }
    }

    enum class SlideTransitionType(val key: String, val labelBn: String) {
        AUTO("auto", "অটো ট্রানজিশন"),
        CROSS_DISSOLVE("cross_dissolve", "সফট ক্রস-ডিসলভ"),
        LIGHT_LEAK_FLASH("light_leak", "লাইট-লিক ফ্ল্যাশ"),
        WHIP_PAN_BLUR("whip_pan", "হুইপ-প্যান সুইপ"),
        DIP_TO_BLACK("dip_black", "ডিপ-টু-ব্ল্যাক"),
        ZOOM_MATCH_CUT("zoom_cut", "জুম ম্যাচ-কাট"),
        NONE("none", "কাট (কোনো ট্রানজিশন নয়)");

        companion object {
            fun fromKey(raw: String?): SlideTransitionType {
                val k = raw?.trim()?.lowercase()?.replace("-", "_") ?: return AUTO
                return entries.firstOrNull { it.key == k || it.name.equals(k, true) } ?: when {
                    k.contains("leak") || k.contains("flash") -> LIGHT_LEAK_FLASH
                    k.contains("whip") || k.contains("pan") || k.contains("swipe") -> WHIP_PAN_BLUR
                    k.contains("black") || k.contains("dip") -> DIP_TO_BLACK
                    k.contains("zoom") || k.contains("match") -> ZOOM_MATCH_CUT
                    k.contains("dissolve") || k.contains("fade") -> CROSS_DISSOLVE
                    k == "none" || k == "off" || k == "cut" -> NONE
                    else -> AUTO
                }
            }
        }
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val grainPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val grainMatrix = Matrix()
    private val rayPath = Path()

    @Volatile
    private var cachedGrainShader: BitmapShader? = null

    /**
     * Picks the most natural film color grade for a scene if Gemini didn't explicitly pick one.
     */
    fun resolveGrade(explicitKey: String?, sceneHint: String, isDark: Boolean): FilmGradePreset {
        val parsed = FilmGradePreset.fromKey(explicitKey)
        if (parsed != FilmGradePreset.AUTO) return parsed
        val h = sceneHint.lowercase()
        return when {
            listOf("রাত", "অন্ধকার", "রহস্য", "ভয়", "ভয়", "night", "dark", "suspense", "crime").any { h.contains(it) } -> FilmGradePreset.MOODY_NIGHT
            listOf("গ্রাম", "নদী", "মাঠ", "কৃষক", "ফসল", "পাহাড়", "পাহাড়", "village", "river", "farm", "nature").any { h.contains(it) } -> FilmGradePreset.VILLAGE_NATURAL
            listOf("বিকেল", "সন্ধ্যা", "সূর্য", "আবেগ", "ভালোবাসা", "sunset", "evening", "golden", "emotional").any { h.contains(it) } -> FilmGradePreset.GOLDEN_HOUR
            listOf("নির্বাচন", "রাজনীতি", "সংবাদ", "ব্রেকিং", "এআই", "প্রযুক্তি", "news", "election", "tech", "ai").any { h.contains(it) } -> FilmGradePreset.NEWSROOM_CRISP
            listOf("বাজার", "দোকান", "ব্যবসা", "পরিবার", "বাসা", "market", "shop", "business", "family").any { h.contains(it) } -> FilmGradePreset.WARM_DOCUMENTARY
            isDark -> FilmGradePreset.TEAL_ORANGE
            else -> FilmGradePreset.WARM_DOCUMENTARY
        }
    }

    /**
     * Picks a cohesive rim-light tint matching the scene's active film grade so actors
     * look truly lit by the world around them instead of pasted on top.
     */
    fun rimLightColorFor(grade: FilmGradePreset): Int = when (grade) {
        FilmGradePreset.GOLDEN_HOUR -> 0xFFFFD180.toInt()
        FilmGradePreset.TEAL_ORANGE -> 0xFFFFB74D.toInt()
        FilmGradePreset.WARM_DOCUMENTARY -> 0xFFFFE0B2.toInt()
        FilmGradePreset.MOODY_NIGHT -> 0xFF7DD3FC.toInt()
        FilmGradePreset.NEWSROOM_CRISP -> 0xFFBAE6FD.toInt()
        FilmGradePreset.VILLAGE_NATURAL -> 0xFFFEF08A.toInt()
        FilmGradePreset.NONE, FilmGradePreset.AUTO -> 0xFFE2E8F0.toInt()
    }

    /**
     * Picks a varied, tasteful slide transition if not explicitly specified.
     */
    fun resolveTransition(explicitKey: String?, slideIndex: Int, isDrama: Boolean): SlideTransitionType {
        val parsed = SlideTransitionType.fromKey(explicitKey)
        if (parsed != SlideTransitionType.AUTO) return parsed
        return if (isDrama) {
            when (slideIndex % 4) {
                0 -> SlideTransitionType.DIP_TO_BLACK
                1 -> SlideTransitionType.CROSS_DISSOLVE
                2 -> SlideTransitionType.LIGHT_LEAK_FLASH
                else -> SlideTransitionType.ZOOM_MATCH_CUT
            }
        } else {
            when (slideIndex % 3) {
                0 -> SlideTransitionType.CROSS_DISSOLVE
                1 -> SlideTransitionType.LIGHT_LEAK_FLASH
                else -> SlideTransitionType.WHIP_PAN_BLUR
            }
        }
    }

    /**
     * Draws grounded atmospheric depth haze across the horizon + subtle volumetric sunbeams
     * for daylight/golden-hour/village/documentary worlds.
     */
    fun drawAtmosphericDepthLayer(
        canvas: Canvas,
        w: Float,
        h: Float,
        grade: FilmGradePreset,
        timeSec: Float,
        slideProgress: Float
    ) {
        // 1. Soft horizon depth fog uniting sky, backdrop, and stage floor
        val fogColor = when (grade) {
            FilmGradePreset.GOLDEN_HOUR -> 0x33FFD180
            FilmGradePreset.MOODY_NIGHT -> 0x380EA5E9
            FilmGradePreset.VILLAGE_NATURAL -> 0x30DCFCE7
            FilmGradePreset.NEWSROOM_CRISP -> 0x2638BDF8
            FilmGradePreset.TEAL_ORANGE -> 0x2E0F766E
            FilmGradePreset.WARM_DOCUMENTARY -> 0x28FDE68A
            FilmGradePreset.NONE, FilmGradePreset.AUTO -> 0x1EFFFFFF
        }
        fillPaint.shader = LinearGradient(
            0f, h * 0.34f, 0f, h * 0.80f,
            intArrayOf(Color.TRANSPARENT, fogColor, Color.TRANSPARENT),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, h * 0.34f, w, h * 0.80f, fillPaint)
        fillPaint.shader = null

        // 2. Subtle volumetric sunbeams (god rays) drifting slowly from upper corner
        val rayColor = when (grade) {
            FilmGradePreset.GOLDEN_HOUR -> 0x24FFE082
            FilmGradePreset.VILLAGE_NATURAL -> 0x1EFFF9C4
            FilmGradePreset.WARM_DOCUMENTARY -> 0x18FFE8B6
            FilmGradePreset.TEAL_ORANGE -> 0x16FDBA74
            else -> 0
        }
        if (rayColor != 0) {
            val drift = sin(timeSec * 0.35f + slideProgress * 2.2f) * w * 0.045f
            val baseX = w * 0.14f + drift
            fillPaint.shader = LinearGradient(
                baseX, 0f, baseX + w * 0.28f, h * 0.82f,
                intArrayOf(rayColor, Color.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
            for (r in 0 until 3) {
                val ox = baseX + r * w * 0.16f
                val rw = w * (0.07f + r * 0.018f)
                rayPath.reset()
                rayPath.moveTo(ox, 0f)
                rayPath.lineTo(ox + rw, 0f)
                rayPath.lineTo(ox + rw + w * 0.26f, h * 0.88f)
                rayPath.lineTo(ox + w * 0.14f, h * 0.88f)
                rayPath.close()
                canvas.drawPath(rayPath, fillPaint)
            }
            fillPaint.shader = null
        }
    }

    /**
     * Draws realistic grounded double contact shadow + subtle directional rim glow
     * beneath/behind an actor so the character belongs physically inside the scene.
     */
    fun drawActorGroundedShadowAndRim(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        floorY: Float,
        actorHeight: Float,
        rimColor: Int,
        isSpeaker: Boolean
    ) {
        // Wide soft ambient bounce shadow
        fillPaint.shader = RadialGradient(
            cx, floorY, max(16f, actorHeight * 0.36f),
            intArrayOf(0x52000000, 0x22000000, Color.TRANSPARENT),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawOval(
            RectF(cx - actorHeight * 0.34f, floorY - actorHeight * 0.075f, cx + actorHeight * 0.34f, floorY + actorHeight * 0.08f),
            fillPaint
        )
        fillPaint.shader = null

        // Crisp tight contact shadow directly under shoes
        fillPaint.color = 0x7A000000
        canvas.drawOval(
            RectF(cx - actorHeight * 0.16f, floorY - 5.5f, cx + actorHeight * 0.16f, floorY + 5.5f),
            fillPaint
        )

        // Subtle atmospheric rim-light halo behind actor matching the scene's active grade
        val rimAlpha = if (isSpeaker) 72 else 36
        fillPaint.shader = RadialGradient(
            cx - actorHeight * 0.06f, cy - actorHeight * 0.14f, max(20f, actorHeight * 0.44f),
            intArrayOf(withAlpha(rimColor, rimAlpha), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx - actorHeight * 0.06f, cy - actorHeight * 0.14f, actorHeight * 0.44f, fillPaint)
        fillPaint.shader = null
    }

    /**
     * Fast-moving foreground parallax dust motes & out-of-focus bokeh orbs creating genuine 3D depth.
     */
    fun drawForegroundParallaxLayer(
        canvas: Canvas,
        w: Float,
        h: Float,
        grade: FilmGradePreset,
        timeSec: Float,
        slideProgress: Float,
        isPortrait: Boolean
    ) {
        val tint = rimLightColorFor(grade)
        val count = if (isPortrait) 6 else 9
        val parallaxShift = (slideProgress - 0.5f) * -w * 0.14f

        for (i in 0 until count) {
            val seed = i * 1.73f + 0.4f
            val baseNormX = ((i * 0.19f + 0.07f) % 1.0f)
            val baseNormY = if (i % 3 == 0) 0.18f + (i % 4) * 0.11f else 0.62f + (i % 3) * 0.10f
            val speed = 0.032f + (i % 3) * 0.014f
            val px = ((baseNormX * w + parallaxShift * (0.8f + (i % 3) * 0.28f) + timeSec * w * speed) % (w + 160f)) - 80f
            val py = baseNormY * h + sin(timeSec * (0.9f + (i % 3) * 0.22f) + seed) * h * 0.025f
            val r = min(w, h) * (if (i % 4 == 0) 0.055f else 0.016f + (i % 3) * 0.008f)
            val alpha = if (i % 4 == 0) 20 else 36

            fillPaint.shader = RadialGradient(
                px, py, r.coerceAtLeast(6f),
                intArrayOf(withAlpha(tint, alpha), withAlpha(tint, alpha / 3), Color.TRANSPARENT),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(px, py, r, fillPaint)
        }
        fillPaint.shader = null
    }

    /**
     * Applies unified cinema Color Grading LUT wash + cached 2-3% subtle film grain texture.
     */
    fun drawFilmGradeAndGrain(
        canvas: Canvas,
        w: Float,
        h: Float,
        grade: FilmGradePreset,
        timeSec: Float,
        grainAlpha: Int = 8
    ) {
        if (grade != FilmGradePreset.NONE && grade != FilmGradePreset.AUTO) {
            val (topTint, botTint) = when (grade) {
                FilmGradePreset.GOLDEN_HOUR -> 0x1CFF9E2C to 0x203E1E08
                FilmGradePreset.TEAL_ORANGE -> 0x1A0EA5E9 to 0x1CF97316
                FilmGradePreset.WARM_DOCUMENTARY -> 0x14F59E0B to 0x181C1917
                FilmGradePreset.MOODY_NIGHT -> 0x220C4A6E to 0x2A020617
                FilmGradePreset.NEWSROOM_CRISP -> 0x120EA5E9 to 0x140F172A
                FilmGradePreset.VILLAGE_NATURAL -> 0x1422C55E to 0x12FACC15
                FilmGradePreset.NONE, FilmGradePreset.AUTO -> 0 to 0
            }
            if (topTint != 0 || botTint != 0) {
                fillPaint.shader = LinearGradient(
                    0f, 0f, w, h,
                    intArrayOf(topTint, Color.TRANSPARENT, botTint),
                    floatArrayOf(0f, 0.48f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, fillPaint)
                fillPaint.shader = null
            }
        }

        // Subtle organic animated film grain (cached 128x128 tile — zero per-frame allocation!)
        val shader = obtainGrainShader()
        if (shader != null && grainAlpha > 0) {
            val ox = ((timeSec * 29f).toInt() * 37) % 128
            val oy = ((timeSec * 41f).toInt() * 53) % 128
            grainMatrix.setTranslate(ox.toFloat(), oy.toFloat())
            shader.setLocalMatrix(grainMatrix)
            grainPaint.shader = shader
            grainPaint.alpha = grainAlpha.coerceIn(0, 18)
            canvas.drawRect(0f, 0f, w, h, grainPaint)
            grainPaint.shader = null
            grainPaint.alpha = 255
        }
    }

    /**
     * Smooth optical cross-slide transition rendered cleanly during the first & last 7-10%
     * of a slide so cuts feel like cinema in BOTH live preview and MP4 hardware export.
     */
    fun drawSlideTransition(
        canvas: Canvas,
        w: Float,
        h: Float,
        slideProgress: Float,
        transition: SlideTransitionType,
        accentColor: Int = 0xFFFFB74D.toInt()
    ) {
        if (transition == SlideTransitionType.NONE || transition == SlideTransitionType.AUTO) return
        val inWindow = 0.085f
        val outWindow = 0.085f
        val p = when {
            slideProgress < inWindow -> 1f - (slideProgress / inWindow).coerceIn(0f, 1f)
            slideProgress > 1f - outWindow -> ((slideProgress - (1f - outWindow)) / outWindow).coerceIn(0f, 1f)
            else -> 0f
        }
        if (p <= 0.01f) return
        val smooth = p * p * (3f - 2f * p)

        when (transition) {
            SlideTransitionType.CROSS_DISSOLVE -> {
                fillPaint.shader = null
                fillPaint.color = withAlpha(0xFF020617.toInt(), (smooth * 128).toInt().coerceIn(0, 180))
                canvas.drawRect(0f, 0f, w, h, fillPaint)
            }
            SlideTransitionType.DIP_TO_BLACK -> {
                fillPaint.shader = null
                fillPaint.color = withAlpha(Color.BLACK, (smooth * 225).toInt().coerceIn(0, 240))
                canvas.drawRect(0f, 0f, w, h, fillPaint)
            }
            SlideTransitionType.LIGHT_LEAK_FLASH -> {
                val lx = if (slideProgress < 0.5f) w * (0.2f + (1f - p) * 0.5f) else w * (0.8f - (1f - p) * 0.4f)
                fillPaint.shader = RadialGradient(
                    lx, h * 0.45f, max(w, h) * 0.78f,
                    intArrayOf(
                        withAlpha(0xFFFFF3C4.toInt(), (smooth * 210).toInt().coerceIn(0, 225)),
                        withAlpha(accentColor, (smooth * 140).toInt().coerceIn(0, 170)),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.46f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, fillPaint)
                fillPaint.shader = null
            }
            SlideTransitionType.WHIP_PAN_BLUR -> {
                val dir = if (slideProgress < 0.5f) 1f else -1f
                val bandW = w * 0.42f * smooth
                val edgeX = if (dir > 0f) 0f else w - bandW
                fillPaint.shader = LinearGradient(
                    edgeX, 0f, edgeX + bandW, 0f,
                    if (dir > 0f) intArrayOf(withAlpha(0xFF020617.toInt(), (smooth * 200).toInt()), Color.TRANSPARENT)
                    else intArrayOf(Color.TRANSPARENT, withAlpha(0xFF020617.toInt(), (smooth * 200).toInt())),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(edgeX, 0f, edgeX + bandW, h, fillPaint)
                fillPaint.shader = null
                // Subtle horizontal motion streak lines
                val streakAlpha = (smooth * 95).toInt().coerceIn(0, 120)
                fillPaint.color = withAlpha(Color.WHITE, streakAlpha)
                for (s in 0 until 5) {
                    val sy = h * (0.16f + s * 0.17f)
                    val sw = w * (0.35f + (s % 2) * 0.25f) * smooth
                    val sx = (w - sw) * ((s * 0.23f + p) % 1f)
                    canvas.drawRect(sx, sy, sx + sw, sy + max(2f, h * 0.004f), fillPaint)
                }
            }
            SlideTransitionType.ZOOM_MATCH_CUT -> {
                fillPaint.shader = RadialGradient(
                    w * 0.5f, h * 0.5f, max(w, h) * 0.65f,
                    intArrayOf(
                        Color.TRANSPARENT,
                        withAlpha(0xFF020617.toInt(), (smooth * 175).toInt().coerceIn(0, 200))
                    ),
                    floatArrayOf(0.20f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, fillPaint)
                fillPaint.shader = null
            }
            SlideTransitionType.NONE, SlideTransitionType.AUTO -> Unit
        }
    }

    private fun obtainGrainShader(): BitmapShader? {
        cachedGrainShader?.let { return it }
        return runCatching {
            val size = 128
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val rnd = Random(202701)
            val pixels = IntArray(size * size)
            for (i in pixels.indices) {
                val lum = if (rnd.nextBoolean()) 255 else 0
                val a = rnd.nextInt(40, 220)
                pixels[i] = Color.argb(a, lum, lum, lum)
            }
            bmp.setPixels(pixels, 0, size, 0, 0, size, size)
            BitmapShader(bmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).also {
                cachedGrainShader = it
            }
        }.getOrNull()
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
