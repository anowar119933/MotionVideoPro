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
        val panY: Float,
        val tiltDeg: Float = 0f
    )

    fun resolveEffectiveMode(slide: MotionSlide): CinemaCameraMode {
        val explicit = CinemaCameraMode.fromKey(slide.cinemaModeKey)
        if (explicit != CinemaCameraMode.AUTO) return explicit

        val livePose = if (slide.isPoseManual) slide.pose
            else CharacterActionDetector.detectPose("${slide.text} ${slide.actionWork}", slide.settingDetails, slide.pose)
        val dir = "${slide.directionHint} ${slide.settingDetails}".lowercase()
        return when {
            listOf("ড্রোন", "এরিয়াল", "এরিয়াল", "আকাশ থেকে", "drone", "aerial", "bird eye").any { dir.contains(it) } ->
                CinemaCameraMode.DRONE_AERIAL
            listOf("লো অ্যাঙ্গেল", "লো-অ্যাঙ্গেল", "নিচ থেকে", "low angle", "hero shot").any { dir.contains(it) } ->
                CinemaCameraMode.LOW_ANGLE_HERO
            listOf("হাই অ্যাঙ্গেল", "হাই-অ্যাঙ্গেল", "উপর থেকে", "high angle", "overhead", "top down").any { dir.contains(it) } ->
                CinemaCameraMode.HIGH_ANGLE_OVERVIEW
            listOf("পুল আউট", "জুম আউট", "pull out", "zoom out", "dolly out").any { dir.contains(it) } ->
                CinemaCameraMode.DOLLY_PULL_OUT
            listOf("অরবিট", "ঘুরে", "orbit", "arc shot").any { dir.contains(it) } ->
                CinemaCameraMode.ORBIT_REVEAL
            listOf("হুইপ", "whip pan", "fast pan").any { dir.contains(it) } ->
                CinemaCameraMode.WHIP_PAN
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
        t: Float,
        focusRatioX: Float = 0.50f,
        intensity: Float = 1.0f
    ): CameraTransform {
        val mode = resolveEffectiveMode(slide)
        val p = smoothStep(progress)
        val k = intensity.coerceIn(0.35f, 1.45f)
        val fx = w * focusRatioX.coerceIn(0.22f, 0.78f)
        val breatheX = sin(t * 0.85f) * w * 0.0040f * k
        val breatheY = cos(t * 0.65f) * h * 0.0034f * k

        return when (mode) {
            CinemaCameraMode.WIDE_ESTABLISHING -> CameraTransform(
                scale = 1.00f + p * 0.045f * k,
                focusX = fx,
                focusY = h * 0.52f,
                panX = breatheX * 0.6f,
                panY = breatheY * 0.5f
            )
            CinemaCameraMode.KEN_BURNS_PUSH_IN -> CameraTransform(
                scale = 1.01f + p * 0.088f * k,
                focusX = fx,
                focusY = h * 0.54f,
                panX = sin(t * 0.48f) * w * 0.008f * k + breatheX,
                panY = -p * h * 0.012f * k + breatheY
            )
            CinemaCameraMode.DOLLY_PULL_OUT -> CameraTransform(
                scale = 1.15f - p * 0.14f * k,
                focusX = fx,
                focusY = h * 0.50f,
                panX = breatheX * 0.7f,
                panY = p * h * 0.014f * k + breatheY * 0.5f
            )
            CinemaCameraMode.DRONE_AERIAL -> {
                // High sweeping descent from sky/overview into the live scene
                val swoop = sin(p * Math.PI.toFloat())
                CameraTransform(
                    scale = 1.18f - p * 0.15f * k,
                    focusX = w * (0.44f + p * 0.12f),
                    focusY = h * (0.28f + p * 0.28f),
                    panX = (0.5f - p) * w * 0.042f * k + breatheX * 0.5f,
                    panY = (1f - p) * h * 0.036f * k + swoop * h * 0.008f,
                    tiltDeg = (1f - p) * -1.9f * k + sin(t * 0.55f) * 0.45f * k
                )
            }
            CinemaCameraMode.LOW_ANGLE_HERO -> CameraTransform(
                scale = 1.05f + p * 0.10f * k,
                focusX = fx,
                focusY = h * 0.66f,
                panX = breatheX * 0.6f,
                panY = -p * h * 0.020f * k + breatheY * 0.4f,
                tiltDeg = sin(t * 0.4f) * 0.65f * k - 1.15f * p * k
            )
            CinemaCameraMode.HIGH_ANGLE_OVERVIEW -> CameraTransform(
                scale = 1.02f + (1f - p) * 0.09f * k,
                focusX = w * 0.50f,
                focusY = h * 0.34f,
                panX = sin(t * 0.55f) * w * 0.014f * k,
                panY = p * h * 0.018f * k,
                tiltDeg = 0.9f * (1f - p * 0.6f) * k
            )
            CinemaCameraMode.ORBIT_REVEAL -> {
                val arc = sin(p * Math.PI.toFloat() - Math.PI.toFloat() * 0.5f)
                CameraTransform(
                    scale = 1.06f + cos(p * Math.PI.toFloat()) * 0.03f * k,
                    focusX = w * (0.50f + arc * 0.09f * k),
                    focusY = h * 0.52f,
                    panX = -arc * w * 0.028f * k + breatheX * 0.5f,
                    panY = sin(p * Math.PI.toFloat()) * h * 0.010f * k,
                    tiltDeg = arc * 1.15f * k
                )
            }
            CinemaCameraMode.WHIP_PAN -> {
                val snap = smoothStep((progress / 0.24f).coerceIn(0f, 1f))
                val rem = 1f - snap
                CameraTransform(
                    scale = 1.06f + rem * 0.05f * k + p * 0.035f,
                    focusX = fx,
                    focusY = h * 0.52f,
                    panX = rem * w * 0.14f * k + breatheX * 0.5f,
                    panY = breatheY * 0.4f,
                    tiltDeg = rem * 2.8f * k
                )
            }
            CinemaCameraMode.SPEAKER_FOCUS_PAN -> {
                // Smooth cinematic turn-taking pan from Speaker A (left) to Listener/Speaker B (right)
                val turnWave = sin(t * 0.72f)
                val zoomIn = 1.045f + p * 0.055f * k
                CameraTransform(
                    scale = zoomIn,
                    focusX = w * (focusRatioX.coerceIn(0.32f, 0.68f) + turnWave * 0.08f * k),
                    focusY = h * 0.54f,
                    panX = -turnWave * w * 0.018f * k + breatheX * 0.6f,
                    panY = breatheY * 0.6f
                )
            }
            CinemaCameraMode.DRAMATIC_CLOSEUP_ZOOM -> CameraTransform(
                scale = 1.06f + p * 0.135f * k,
                focusX = fx,
                focusY = h * 0.48f,
                panX = breatheX * 1.1f,
                panY = -p * h * 0.018f * k + breatheY
            )
            CinemaCameraMode.WALK_TRACKING_SHOT -> {
                val trackPan = -sin(t * 1.65f) * w * 0.022f * k
                CameraTransform(
                    scale = 1.04f + sin(t * 0.9f) * 0.02f * k,
                    focusX = fx,
                    focusY = h * 0.58f,
                    panX = trackPan + breatheX,
                    panY = breatheY * 0.8f
                )
            }
            CinemaCameraMode.HANDHELD_CINEMA -> CameraTransform(
                scale = 1.05f + sin(t * 1.3f) * 0.020f * k,
                focusX = fx,
                focusY = h * 0.52f,
                panX = sin(t * 2.1f) * w * 0.008f * k,
                panY = cos(t * 1.7f) * h * 0.007f * k,
                tiltDeg = sin(t * 1.45f) * 0.7f * k
            )
            CinemaCameraMode.AUTO -> CameraTransform(1.03f, fx, h * 0.5f, 0f, 0f)
        }
    }

    /**
     * Applies smooth camera zoom, pan & subtle drone/hero angle tilt to [canvas].
     * Pair with [canvas.restore()].
     */
    fun applyCameraTransform(
        canvas: Canvas,
        w: Float,
        h: Float,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        focusRatioX: Float = 0.50f,
        intensity: Float = 1.0f
    ) {
        val xf = computeTransform(w, h, slide, progress, t, focusRatioX, intensity)
        canvas.save()
        canvas.translate(xf.panX, xf.panY)
        if (xf.tiltDeg != 0f) {
            canvas.rotate(xf.tiltDeg, xf.focusX, xf.focusY)
        }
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
