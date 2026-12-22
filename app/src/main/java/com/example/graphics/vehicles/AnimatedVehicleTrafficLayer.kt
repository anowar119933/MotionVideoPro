package com.example.graphics.vehicles

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import kotlin.math.min
import kotlin.math.sin

/**
 * Animates all 36 Bangladeshi & Universal vehicles seamlessly across the screen
 * in sync with the slide narration script (both Live Preview & 30/60fps MP4 Export).
 *
 * - Road vehicles: Left-to-Right / Right-to-Left drive with spinning wheels, suspension bounce & headlights
 * - Rail vehicles: Smooth viaduct/track glide (Metro & Intercity Train)
 * - Water vehicles: Gentle wave heave/pitch with shimmering water strip
 * - Air vehicles: Smooth sky glide with contrails, rotors & hovering drone bob
 */
object AnimatedVehicleTrafficLayer {

    fun drawMovingVehicleIfPresent(
        canvas: Canvas,
        w: Float,
        h: Float,
        slideText: String,
        slideIndex: Int,
        slideProgress: Float,
        globalTimeSec: Float,
        bengaliTypeface: Typeface
    ): Boolean {
        val vehicle = VehicleTrafficCatalog.detectVehicle(slideText) ?: return false
        val isPortrait = h > w * 1.05f
        val scale = (min(w, h) / (if (isPortrait) 640f else 520f)).coerceIn(0.65f, 1.55f)

        // Alternate Left-to-Right and Right-to-Left naturally by slide
        val goingRight = slideIndex % 2 == 0
        val travelSpan = w + 380f * scale
        val rawFrac = ((slideProgress * vehicle.speedFactor + (globalTimeSec * 0.04f)) % 1f).coerceIn(0f, 1f)
        val cx = if (goingRight) {
            -190f * scale + travelSpan * rawFrac
        } else {
            w + 190f * scale - travelSpan * rawFrac
        }

        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        // Surface lane height per domain
        val baseY = when (vehicle.domain) {
            TravelDomain.AIR -> if (isPortrait) h * 0.22f else h * 0.26f
            TravelDomain.RAIL -> if (isPortrait) h * 0.80f else h * 0.78f
            TravelDomain.WATER -> if (isPortrait) h * 0.84f else h * 0.82f
            TravelDomain.ROAD -> if (isPortrait) h * 0.855f else h * 0.84f
        }

        // Subtle atmospheric lane strip so the moving vehicle sits on a real road/track/river
        when (vehicle.domain) {
            TravelDomain.ROAD -> {
                p.color = Color.argb(120, 15, 23, 42)
                canvas.drawRect(0f, baseY - 10f * scale, w, baseY + 18f * scale, p)
                p.color = Color.argb(140, 250, 204, 21)
                val dashW = 28f * scale
                val gap = 28f * scale
                var dx = -((globalTimeSec * 40f * scale) % (dashW + gap))
                while (dx < w) {
                    canvas.drawRect(dx, baseY + 3f * scale, dx + dashW, baseY + 6f * scale, p)
                    dx += dashW + gap
                }
            }
            TravelDomain.RAIL -> {
                p.color = Color.argb(150, 51, 65, 85)
                canvas.drawRect(0f, baseY - 4f * scale, w, baseY + 12f * scale, p)
                p.color = Color.argb(180, 203, 213, 225)
                canvas.drawRect(0f, baseY - 2f * scale, w, baseY + 2f * scale, p)
            }
            TravelDomain.WATER -> {
                p.color = Color.argb(130, 3, 105, 161)
                canvas.drawRect(0f, baseY - 6f * scale, w, baseY + 26f * scale, p)
                p.color = Color.argb(90, 224, 242, 254)
                val ripple = (globalTimeSec * 36f * scale) % 100f
                var rx = -ripple
                while (rx < w) {
                    canvas.drawRect(rx, baseY + 4f * scale, rx + 42f * scale, baseY + 7f * scale, p)
                    rx += 100f * scale
                }
            }
            TravelDomain.AIR -> Unit
        }

        // Physical bob / wave pitch / drone hover
        val bobY = when (vehicle.domain) {
            TravelDomain.ROAD -> sin(globalTimeSec * 16f) * 1.6f * scale
            TravelDomain.WATER -> sin(globalTimeSec * 2.8f) * 4.5f * scale
            TravelDomain.AIR -> sin(globalTimeSec * 3.6f) * 6.0f * scale
            TravelDomain.RAIL -> sin(globalTimeSec * 20f) * 0.8f * scale
        }
        val pitchDeg = if (vehicle.domain == TravelDomain.WATER) {
            sin(globalTimeSec * 2.4f) * 2.2f
        } else 0f

        // Ground contact shadow
        if (vehicle.domain == TravelDomain.ROAD || vehicle.domain == TravelDomain.RAIL) {
            p.color = Color.argb(95, 0, 0, 0)
            canvas.drawOval(
                RectF(cx - 88f * scale, baseY - 4f * scale, cx + 88f * scale, baseY + 8f * scale),
                p
            )
        }

        val wheelAngle = globalTimeSec * 11f * vehicle.speedFactor

        canvas.save()
        canvas.translate(cx, baseY + bobY)
        if (!goingRight) canvas.scale(-1f, 1f)
        if (pitchDeg != 0f) canvas.rotate(pitchDeg)
        canvas.scale(scale, scale)

        // Headlight glow beam for road/rail vehicles
        if (vehicle.domain == TravelDomain.ROAD || vehicle.domain == TravelDomain.RAIL) {
            p.color = Color.argb(55, 254, 240, 138)
            val beam = android.graphics.Path().apply {
                moveTo(96f, -34f)
                lineTo(195f, -54f)
                lineTo(195f, -10f)
                close()
            }
            canvas.drawPath(beam, p)
        }

        VehicleTrafficPainters.drawVehicle(
            canvas = canvas,
            id = vehicle,
            wheelAngleRad = wheelAngle,
            timeSec = globalTimeSec
        )
        canvas.restore()

        // Clean top-left vehicle label pill (opposite top-right location pill)
        drawVehicleBadgePill(canvas, w, h, vehicle, bengaliTypeface)
        return true
    }

    private fun drawVehicleBadgePill(
        canvas: Canvas,
        w: Float,
        h: Float,
        vehicle: TrafficVehicleId,
        tf: Typeface
    ) {
        val label = "${vehicle.emoji} ${vehicle.titleBn}"
        val textSize = (min(w, h) * 0.024f).coerceIn(13f, 21f)
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            this.textSize = textSize
            color = Color.WHITE
            isFakeBoldText = true
        }
        val tw = tp.measureText(label)
        val padH = textSize * 0.70f
        val padV = textSize * 0.36f
        val pillW = tw + padH * 2f
        val pillH = textSize + padV * 2f
        val left = w * 0.032f
        val top = h * (if (h > w * 1.05f) 0.072f else 0.095f)
        val rect = RectF(left, top, left + pillW, top + pillH)

        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(150, 7, 13, 26) }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            color = Color.argb(165, 245, 185, 66)
        }
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, bg)
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, stroke)
        val baseline = rect.centerY() - (tp.descent() + tp.ascent()) * 0.5f
        canvas.drawText(label, rect.left + padH, baseline, tp)
    }
}
