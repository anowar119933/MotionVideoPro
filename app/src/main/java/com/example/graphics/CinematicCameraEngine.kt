package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import com.example.data.CameraFraming
import com.example.data.CharacterActionDetector
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.CinemaCameraMode
import com.example.data.MotionSlide
import kotlin.math.cos
import kotlin.math.sin

/**
 * Film-Grade Cinema Camera Zoom & Choreography Engine.
 * Adds smooth Ken Burns push-ins, turn-taking dialogue pans between speakers,
 * dramatic emotional close-up zooms, walking tracking shots, handheld breath drift,
 * soft radial vignette depth-of-field, and optional 2.39:1 anamorphic letterbox bars.
 */
object CinematicCameraEngine {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    data class CameraTransform(
        val scale: Float,
        val focusX: Float,
        val focusY: Float,
        val panX: Float,
        val panY: Float
    )

    fun resolveEffectiveMode(slide: MotionSlide): CinemaCameraMode {
        val explicit = CinemaCameraMode.fromKey(slide.cinemaModeKey)
        if (explicit != CinemaCameraMode.AUTO) return explicit

        val livePose = if (slide.isPoseManual) slide.pose
            else CharacterActionDetector.detectPose("${slide.text} ${slide.actionWork}", slide.settingDetails, slide.pose)
        val dir = slide.directionHint.lowercase()
        return when {
            listOf("ট্র্যাক", "হাঁটার সাথে", "follow", "track").any { dir.contains(it) } ->
                CinemaCameraMode.WALK_TRACKING_SHOT
            listOf("হ্যান্ডহেল্ড", "কম্পন", "handheld", "shake").any { dir.contains(it) } ->
                CinemaCameraMode.HANDHELD_CINEMA
            listOf("ক্লোজ", "কাছ থেকে", "close").any { dir.contains(it) } ->
                CinemaCameraMode.DRAMATIC_CLOSEUP_ZOOM
            listOf("ওয়াইড", "ওয়াইড", "দূর থেকে", "wide").any { dir.contains(it) } ->
                CinemaCameraMode.WIDE_ESTABLISHING
            listOf("প্যান", "বক্তা ও শ্রোতা", "pan", "turn").any { dir.contains(it) } ->
                CinemaCameraMode.SPEAKER_FOCUS_PAN
            CharacterActionDetector.isWalkingOrMoving(livePose) -> CinemaCameraMode.WALK_TRACKING_SHOT
            slide.isDialogue || slide.secondaryCharacterRoleId.isNotBlank() || slide.roleplayPresetKey.isNotBlank() ->
                CinemaCameraMode.SPEAKER_FOCUS_PAN
            slide.characterExpression in setOf(
                CharacterExpression.ANGRY_WARNING,
                CharacterExpression.SHOCKED,
                CharacterExpression.SAD_CRYING,
                CharacterExpression.BUSINESS_VICTORY_TRIUMPH
            ) || slide.cameraFraming == CameraFraming.CLOSE_UP ->
                CinemaCameraMode.DRAMATIC_CLOSEUP_ZOOM
            slide.cameraFraming == CameraFraming.WIDE -> CinemaCameraMode.WIDE_ESTABLISHING
            else -> CinemaCameraMode.KEN_BURNS_PUSH_IN
        }
    }

    private fun smoothStep(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    fun computeTransform(
        w: Float,
        h: Float,
        slide: MotionSlide,
        progress: Float,
        t: Float
    ): CameraTransform {
        val mode = resolveEffectiveMode(slide)
        val p = smoothStep(progress)
        val breatheX = sin(t * 0.85f) * w * 0.0045f
        val breatheY = cos(t * 0.65f) * h * 0.0040f

        return when (mode) {
            CinemaCameraMode.WIDE_ESTABLISHING -> CameraTransform(
                scale = 1.00f + p * 0.045f,
                focusX = w * 0.50f,
                focusY = h * 0.52f,
                panX = breatheX * 0.6f,
                panY = breatheY * 0.5f
            )
            CinemaCameraMode.KEN_BURNS_PUSH_IN -> CameraTransform(
                scale = 1.01f + p * 0.095f,
                focusX = w * 0.50f,
                focusY = h * 0.54f,
                panX = sin(t * 0.5f) * w * 0.008f + breatheX,
                panY = -p * h * 0.012f + breatheY
            )
            CinemaCameraMode.SPEAKER_FOCUS_PAN -> {
                // Smooth cinematic turn-taking pan from Speaker A (left) to Listener/Speaker B (right)
                val turnWave = sin(t * 0.72f)
                val zoomIn = 1.045f + p * 0.055f
                CameraTransform(
                    scale = zoomIn,
                    focusX = w * (0.50f + turnWave * 0.08f),
                    focusY = h * 0.54f,
                    panX = -turnWave * w * 0.018f + breatheX * 0.6f,
                    panY = breatheY * 0.6f
                )
            }
            CinemaCameraMode.DRAMATIC_CLOSEUP_ZOOM -> CameraTransform(
                scale = 1.06f + p * 0.135f,
                focusX = w * 0.50f,
                focusY = h * 0.48f,
                panX = breatheX * 1.1f,
                panY = -p * h * 0.018f + breatheY
            )
            CinemaCameraMode.WALK_TRACKING_SHOT -> {
                val trackPan = -sin(t * 1.65f) * w * 0.022f
                CameraTransform(
                    scale = 1.04f + sin(t * 0.9f) * 0.02f,
                    focusX = w * 0.50f,
                    focusY = h * 0.58f,
                    panX = trackPan + breatheX,
                    panY = breatheY * 0.8f
                )
            }
            CinemaCameraMode.HANDHELD_CINEMA -> CameraTransform(
                scale = 1.05f + sin(t * 1.3f) * 0.022f,
                focusX = w * 0.50f,
                focusY = h * 0.52f,
                panX = sin(t * 2.1f) * w * 0.008f,
                panY = cos(t * 1.7f) * h * 0.007f
            )
            CinemaCameraMode.AUTO -> CameraTransform(1.03f, w * 0.5f, h * 0.5f, 0f, 0f)
        }
    }

    /**
     * Applies smooth camera zoom & pan to [canvas]. Pair with [canvas.restore()].
     */
    fun applyCameraTransform(
        canvas: Canvas,
        w: Float,
        h: Float,
        slide: MotionSlide,
        progress: Float,
        t: Float
    ) {
        val xf = computeTransform(w, h, slide, progress, t)
        canvas.save()
        canvas.translate(xf.panX, xf.panY)
        canvas.scale(xf.scale, xf.scale, xf.focusX, xf.focusY)
    }

    /**
     * Subtle cinema radial depth-of-field vignette + optional 2.39:1 anamorphic letterbox bars.
     */
    fun drawCinemaOverlay(
        canvas: Canvas,
        w: Float,
        h: Float,
        letterboxEnabled: Boolean,
        dramaIntensity: Float = 0.28f
    ) {
        val alpha = (dramaIntensity.coerceIn(0f, 0.55f) * 140).toInt()
        paint.shader = RadialGradient(
            w * 0.5f, h * 0.5f, maxOf(w, h) * 0.72f,
            intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, Color.argb(alpha, 2, 6, 23)),
            floatArrayOf(0f, 0.62f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        if (letterboxEnabled) {
            val barH = h * 0.068f
            paint.color = 0xEE020617.toInt()
            canvas.drawRect(0f, 0f, w, barH, paint)
            canvas.drawRect(0f, h - barH, w, h, paint)
        }
    }
}
