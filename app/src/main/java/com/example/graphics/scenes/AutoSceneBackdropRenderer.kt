package com.example.graphics.scenes

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import kotlin.math.max
import kotlin.math.min

/**
 * Cinema-grade Auto Scene Backdrop Engine supporting all 94 Bengali/English
 * place & landscape scenes with:
 * - LRU Bitmap caching for ultra-fast preview & 30/60fps MP4 export
 * - Smooth Ken Burns zoom-pan animation per slide
 * - Smooth cross-fade transition between consecutive slides
 * - Dark readability scrim & sleek Bengali location badge pill
 */
object AutoSceneBackdropRenderer {

    private const val MAX_CACHE_ENTRIES = 6
    private const val CROSSFADE_PORTION = 0.22f

    private val bitmapCache = object : LinkedHashMap<String, Bitmap>(MAX_CACHE_ENTRIES, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Bitmap>?): Boolean {
            return size > MAX_CACHE_ENTRIES
        }
    }

    private val blitPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    @Synchronized
    private fun getOrBakeSceneBitmap(scene: WorldSceneId, iw: Int, ih: Int): Bitmap {
        val key = "${scene.name}_${iw}x${ih}"
        val existing = bitmapCache[key]
        if (existing != null && !existing.isRecycled) {
            return existing
        }
        val safeW = iw.coerceAtLeast(32)
        val safeH = ih.coerceAtLeast(32)
        val bmp = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val wf = safeW.toFloat()
        val hf = safeH.toFloat()
        val handled =
            VillageAndNatureScenesPainter.draw(c, wf, hf, scene) ||
                UrbanRoadTerminalScenesPainter.draw(c, wf, hf, scene) ||
                MarketLandmarkHomeScenesPainter.draw(c, wf, hf, scene) ||
                ExtraSpecScenesPainter.draw(c, wf, hf, scene) ||
                ExtraScenesPainterB.draw(c, wf, hf, scene) ||
                CashflowScenesPainter.draw(c, wf, hf, scene)
        if (!handled) {
            ScenePrimitives.sky(c, wf, hf, intArrayOf(0xFF0F172A.toInt(), 0xFF1E293B.toInt()))
        }
        bitmapCache[key] = bmp
        return bmp
    }

    /**
     * Renders the auto-matched scene backdrop with Ken Burns motion & cross-fade.
     * Returns true if a location scene was drawn; false if caller should fall back
     * to the Tech Studio / dynamic category backdrop.
     */
    fun drawMatchedSceneIfPresent(
        canvas: Canvas,
        w: Float,
        h: Float,
        currentSlideText: String,
        previousSlideText: String?,
        slideIndex: Int,
        slideProgress: Float,
        globalTimeSec: Float,
        bengaliTypeface: Typeface,
        isPreview: Boolean,
        lighting: com.example.data.SceneLighting = com.example.data.SceneLighting.AUTO,
        overrideScene: WorldSceneId? = null
    ): Boolean {
        val currentScene = overrideScene ?: WorldSceneCatalog.detectScene(currentSlideText) ?: return false
        val previousScene = previousSlideText?.let { WorldSceneCatalog.detectScene(it) }
        val resolvedLighting = if (lighting == com.example.data.SceneLighting.AUTO) {
            WorldSceneCatalog.detectLighting(currentSlideText)
        } else lighting

        val maxSide = if (isPreview) 640f else max(w, h)
        val scale = (maxSide / max(w, h).coerceAtLeast(1f)).coerceAtMost(1f)
        val iw = (w * scale).toInt().coerceAtLeast(32)
        val ih = (h * scale).toInt().coerceAtLeast(32)

        val p = slideProgress.coerceIn(0f, 1f)
        val fadeFrac = (p / CROSSFADE_PORTION).coerceIn(0f, 1f)
        val smoothFade = fadeFrac * fadeFrac * (3f - 2f * fadeFrac)

        // Base clear to avoid any edge leak during pan/zoom
        canvas.drawColor(0xFF060C1A.toInt())

        // Cross-fade out previous scene when switching locations smoothly
        if (previousScene != null && previousScene != currentScene && smoothFade < 0.999f) {
            val prevBmp = getOrBakeSceneBitmap(previousScene, iw, ih)
            drawWithKenBurns(
                canvas = canvas,
                bmp = prevBmp,
                w = w,
                h = h,
                progress = 1f,
                slideIndex = slideIndex - 1,
                alpha = 255
            )
            val currBmp = getOrBakeSceneBitmap(currentScene, iw, ih)
            drawWithKenBurns(
                canvas = canvas,
                bmp = currBmp,
                w = w,
                h = h,
                progress = p,
                slideIndex = slideIndex,
                alpha = (smoothFade * 255f).toInt().coerceIn(0, 255)
            )
        } else {
            val currBmp = getOrBakeSceneBitmap(currentScene, iw, ih)
            drawWithKenBurns(
                canvas = canvas,
                bmp = currBmp,
                w = w,
                h = h,
                progress = p,
                slideIndex = slideIndex,
                alpha = 255
            )
        }

        // Subtle animated drifting particles/birds layered over the baked scene for living feel
        drawAmbientLivingLayer(canvas, w, h, currentScene, globalTimeSec)

        // 3-Mode Atmospheric Lighting Engine (দিন / বিকেল / রাত)
        drawLightingOverlay(canvas, w, h, resolvedLighting, globalTimeSec)

        // Cinematic dark gradient scrim so foreground Bengali text, icons & host desk stay crisp
        val scrimTopAlpha = if (resolvedLighting == com.example.data.SceneLighting.NIGHT) 172 else 142
        val scrimMidAlpha = if (resolvedLighting == com.example.data.SceneLighting.NIGHT) 128 else 92
        val scrim = Paint(Paint.ANTI_ALIAS_FLAG)
        scrim.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(
                Color.argb(scrimTopAlpha, 5, 10, 22),
                Color.argb(scrimMidAlpha, 5, 10, 22),
                Color.argb(135, 5, 10, 22),
                Color.argb(198, 4, 8, 18)
            ),
            floatArrayOf(0f, 0.35f, 0.72f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, scrim)

        // Subtle corner location tag pill showing the matched Bengali scene name & lighting mode
        drawSceneBadgePill(canvas, w, h, currentScene, resolvedLighting, bengaliTypeface)
        return true
    }

    /**
     * Applies crisp Day, golden-hour Afternoon, or moonlit Night lighting over any scene.
     */
    fun drawLightingOverlay(
        canvas: Canvas,
        w: Float,
        h: Float,
        lighting: com.example.data.SceneLighting,
        t: Float
    ) {
        val lp = Paint(Paint.ANTI_ALIAS_FLAG)
        when (lighting) {
            com.example.data.SceneLighting.DAY -> {
                lp.shader = android.graphics.RadialGradient(
                    w * 0.80f, h * 0.14f, max(w, h) * 0.55f,
                    intArrayOf(Color.argb(62, 255, 252, 220), Color.argb(20, 186, 230, 253), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, lp)
            }
            com.example.data.SceneLighting.AFTERNOON -> {
                lp.shader = LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(Color.argb(95, 251, 146, 60), Color.argb(64, 245, 158, 11), Color.argb(46, 124, 45, 18)),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, lp)
                lp.shader = android.graphics.RadialGradient(
                    w * 0.76f, h * 0.28f, max(w, h) * 0.34f,
                    intArrayOf(Color.argb(120, 254, 240, 138), Color.argb(48, 249, 115, 22), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, lp)
            }
            com.example.data.SceneLighting.NIGHT -> {
                lp.shader = LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(Color.argb(150, 9, 13, 38), Color.argb(115, 15, 23, 62), Color.argb(130, 6, 10, 26)),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, lp)
                // Soft glowing moonlight
                val moonX = w * 0.16f; val moonY = h * 0.14f; val mr = min(w, h) * 0.045f
                lp.shader = android.graphics.RadialGradient(
                    moonX, moonY, mr * 3.8f,
                    intArrayOf(Color.argb(110, 224, 242, 254), Color.argb(30, 147, 197, 253), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(moonX, moonY, mr * 3.8f, lp)
                lp.shader = null
                lp.color = Color.argb(235, 248, 250, 252)
                canvas.drawCircle(moonX, moonY, mr, lp)
                // Twinkling stars
                for (i in 0..14) {
                    val sx = w * (((i * 73) % 97) / 100f)
                    val sy = h * (((i * 41) % 34) / 100f + 0.03f)
                    val sa = (110 + 115 * kotlin.math.sin(t * 2.8f + i * 1.4f)).toInt().coerceIn(30, 230)
                    lp.color = Color.argb(sa, 241, 245, 249)
                    canvas.drawCircle(sx, sy, if (i % 3 == 0) 2.8f else 1.8f, lp)
                }
            }
            com.example.data.SceneLighting.AUTO -> {}
        }
    }

    /**
     * Draws a subtle mood-based tint overlay on top of the Tech Studio fallback backdrop
     * when a slide has no explicit location keyword (Tech / Islamic / Career / General).
     */
    fun drawFallbackMoodTint(canvas: Canvas, w: Float, h: Float, slideText: String) {
        val mood = WorldSceneCatalog.detectFallbackMood(slideText)
        val tintColor = when (mood) {
            FallbackMood.ISLAMIC -> Color.argb(38, 16, 185, 129)
            FallbackMood.CAREER -> Color.argb(32, 245, 185, 66)
            FallbackMood.TECH -> Color.argb(26, 34, 211, 238)
            FallbackMood.GENERAL -> return
        }
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tintColor }
        canvas.drawRect(0f, 0f, w, h, p)
    }

    private fun drawWithKenBurns(
        canvas: Canvas,
        bmp: Bitmap,
        w: Float,
        h: Float,
        progress: Float,
        slideIndex: Int,
        alpha: Int
    ) {
        val mode = ((slideIndex % 4) + 4) % 4
        val zoom = when (mode) {
            0 -> 1.00f + 0.11f * progress          // Slow zoom in
            1 -> 1.11f - 0.11f * progress          // Slow zoom out
            2 -> 1.06f + 0.05f * progress          // Pan left -> right
            else -> 1.06f + 0.05f * progress       // Pan right -> left
        }
        val maxPanX = (w * (zoom - 1f)) * 0.45f
        val maxPanY = (h * (zoom - 1f)) * 0.35f
        val panX = when (mode) {
            0 -> -maxPanX * progress * 0.5f
            1 -> maxPanX * (1f - progress) * 0.5f
            2 -> -maxPanX + maxPanX * 2f * progress
            else -> maxPanX - maxPanX * 2f * progress
        }
        val panY = when (mode) {
            0, 2 -> -maxPanY * progress * 0.5f
            else -> maxPanY * progress * 0.4f
        }

        val dstW = w * zoom
        val dstH = h * zoom
        val left = (w - dstW) * 0.5f + panX
        val top = (h - dstH) * 0.5f + panY

        val localPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        localPaint.alpha = alpha
        canvas.save()
        canvas.drawBitmap(bmp, null, RectF(left, top, left + dstW, top + dstH), localPaint)
        canvas.restore()
    }

    private fun drawAmbientLivingLayer(
        canvas: Canvas,
        w: Float,
        h: Float,
        scene: WorldSceneId,
        t: Float
    ) {
        when (scene.category) {
            SceneCategory.VILLAGE_RURAL,
            SceneCategory.RIVERS_SEA_HAOR,
            SceneCategory.MOUNTAINS_FORESTS -> {
                val birdColor = if (scene == WorldSceneId.MOONLIT_VILLAGE_NIGHT) {
                    Color.argb(120, 226, 232, 240)
                } else {
                    Color.argb(110, 15, 23, 42)
                }
                ScenePrimitives.birds(canvas, w, h, 3, t, birdColor)
            }
            SceneCategory.CITY_URBAN,
            SceneCategory.LANDMARKS_WORLD -> {
                // Soft shimmering citybokeh
                val p = Paint(Paint.ANTI_ALIAS_FLAG)
                for (i in 0..5) {
                    val cx = w * ((0.14f + i * 0.16f + (t * 0.01f)) % 1f)
                    val cy = h * (0.28f + (i % 3) * 0.18f)
                    val alpha = (28 + 20 * kotlin.math.sin(t * 1.8f + i * 1.2f)).toInt().coerceIn(8, 60)
                    p.color = Color.argb(alpha, 253, 224, 71)
                    canvas.drawCircle(cx, cy, min(w, h) * 0.018f, p)
                }
            }
            else -> {}
        }
    }

    private fun drawSceneBadgePill(
        canvas: Canvas,
        w: Float,
        h: Float,
        scene: WorldSceneId,
        lighting: com.example.data.SceneLighting,
        tf: Typeface
    ) {
        val lightSuffix = if (lighting != com.example.data.SceneLighting.AUTO) " • ${lighting.emoji} ${lighting.label}" else ""
        val label = "📍 ${scene.titleBn}$lightSuffix"
        val textSize = (min(w, h) * 0.025f).coerceIn(13f, 22f)
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            this.textSize = textSize
            color = Color.WHITE
            isFakeBoldText = true
        }
        val tw = tp.measureText(label)
        val padH = textSize * 0.72f
        val padV = textSize * 0.38f
        val pillW = tw + padH * 2f
        val pillH = textSize + padV * 2f
        val right = w - w * 0.042f
        val left = (right - pillW).coerceAtLeast(w * 0.04f)
        val top = h * 0.036f
        val rect = RectF(left, top, left + pillW, top + pillH)

        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(150, 7, 13, 26) }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            color = Color.argb(155, 34, 211, 238)
        }
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, bg)
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, stroke)

        val baseline = rect.centerY() - (tp.descent() + tp.ascent()) * 0.5f
        canvas.drawText(label, rect.left + padH, baseline, tp)
    }

    fun clearCache() {
        bitmapCache.clear()
    }
}
