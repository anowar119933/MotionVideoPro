package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.Icon3DType
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object PremiumIcons3D {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val rect = RectF()

    fun drawIcon(
        canvas: Canvas,
        type: Icon3DType,
        cx: Float,
        cy: Float,
        radius: Float,
        timeSec: Float,
        beatLevel: Float
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        when (type) {
            Icon3DType.COINS -> drawCoins(canvas, radius, timeSec, beatLevel)
            Icon3DType.SMARTPHONE -> drawSmartphone(canvas, radius, timeSec)
            Icon3DType.SIM_CARD -> drawSimCard(canvas, radius, timeSec)
            Icon3DType.VIDEO_PLAY -> drawVideoPlay(canvas, radius, timeSec, beatLevel)
            Icon3DType.WARNING_SHIELD -> drawWarningShield(canvas, radius, timeSec, beatLevel)
            Icon3DType.TROPHY -> drawTrophy(canvas, radius, timeSec)
            Icon3DType.IDEA_BULB -> drawIdeaBulb(canvas, radius, timeSec, beatLevel)
            Icon3DType.ROCKET -> drawRocket(canvas, radius, timeSec, beatLevel)
            Icon3DType.MICROPHONE -> drawMicrophone(canvas, radius, timeSec, beatLevel)
            Icon3DType.NEWSPAPER -> drawNewspaper(canvas, radius, timeSec)
            Icon3DType.CHART_UP -> drawChartUp(canvas, radius, timeSec)
            Icon3DType.NID_DOCUMENT -> drawNidCard(canvas, radius, timeSec)
            Icon3DType.MOSQUE -> drawMosque(canvas, radius, timeSec)
            Icon3DType.BELL_ALARM -> drawBell(canvas, radius, timeSec)
            Icon3DType.HEART_PULSE -> drawHeart(canvas, radius, timeSec, beatLevel)
            Icon3DType.GRAD_CAP -> drawGradCap(canvas, radius, timeSec)
            Icon3DType.MEDICAL -> drawMedical(canvas, radius, timeSec)
            Icon3DType.VEHICLE -> drawVehicle(canvas, radius, timeSec)
            Icon3DType.LOCK_SECURE -> drawLock(canvas, radius, timeSec)
            Icon3DType.GIFT_CELEBRATE -> drawGift(canvas, radius, timeSec)
        }
        canvas.restore()
    }

    /**
     * Renders any of our 600+ glossy 3D squircle icon variants from EmojiIconDatabase.
     */
    fun drawIconTile(
        canvas: Canvas,
        type: Icon3DType,
        badgeTopHex: Int,
        badgeBottomHex: Int,
        rimHex: Int,
        cx: Float,
        cy: Float,
        radius: Float,
        timeSec: Float,
        beatLevel: Float
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        val r = radius
        val cr = r * 0.34f

        // Drop shadow under 3D squircle tile
        paint.color = 0x55000000
        rect.set(-r + r * 0.08f, -r + r * 0.14f, r + r * 0.08f, r + r * 0.14f)
        canvas.drawRoundRect(rect, cr, cr, paint)

        // Bevelled glossy squircle base
        paint.shader = LinearGradient(
            -r, -r, r, r,
            intArrayOf(badgeTopHex, badgeBottomHex),
            null, Shader.TileMode.CLAMP
        )
        rect.set(-r, -r, r, r)
        canvas.drawRoundRect(rect, cr, cr, paint)

        // Specular upper glass curve
        paint.shader = LinearGradient(
            0f, -r, 0f, 0f,
            intArrayOf(0x66FFFFFF, Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        rect.set(-r * 0.9f, -r * 0.9f, r * 0.9f, 0f)
        canvas.drawRoundRect(rect, cr * 0.8f, cr * 0.8f, paint)
        paint.shader = null

        // Bright rim highlight
        strokePaint.color = rimHex
        strokePaint.strokeWidth = r * 0.055f
        rect.set(-r, -r, r, r)
        canvas.drawRoundRect(rect, cr, cr, strokePaint)

        canvas.restore()

        // Inner hero 3D icon centered inside squircle
        drawIcon(canvas, type, cx, cy, radius * 0.68f, timeSec, beatLevel)
    }

    private fun drawCoins(canvas: Canvas, r: Float, t: Float, beat: Float) {
        // Warm golden aura
        paint.shader = RadialGradient(
            0f, 0f, r * 1.15f,
            intArrayOf(Color.argb((85 + beat * 60).toInt().coerceAtMost(150), 253, 224, 71), Color.TRANSPARENT),
            floatArrayOf(0f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawCircle(0f, 0f, r * 1.15f, paint)
        paint.shader = null

        // Stack of 3 beveled 3D gold coins
        val coinW = r * 0.62f
        val coinH = r * 0.22f
        val offsets = listOf(r * 0.34f, r * 0.14f, -r * 0.06f)
        offsets.forEachIndexed { idx, yOff ->
            val xShift = if (idx == 1) r * 0.08f else if (idx == 2) -r * 0.04f else 0f
            // Side extrusion
            paint.shader = LinearGradient(
                xShift - coinW, yOff, xShift + coinW, yOff,
                intArrayOf(0xFF92400E.toInt(), 0xFFF59E0B.toInt(), 0xFF78350F.toInt()),
                floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP
            )
            rect.set(xShift - coinW, yOff - coinH * 0.1f, xShift + coinW, yOff + coinH * 1.1f)
            canvas.drawOval(rect, paint)
            // Top face
            paint.shader = LinearGradient(
                xShift - coinW, yOff - coinH, xShift + coinW, yOff + coinH,
                intArrayOf(0xFFFEF08A.toInt(), 0xFFF5B942.toInt(), 0xFFD97706.toInt()),
                null, Shader.TileMode.CLAMP
            )
            rect.set(xShift - coinW, yOff - coinH, xShift + coinW, yOff + coinH * 0.72f)
            canvas.drawOval(rect, paint)
            // Rim highlight
            paint.shader = null
            strokePaint.color = 0xFFFFFBEB.toInt()
            strokePaint.strokeWidth = r * 0.032f
            canvas.drawOval(rect, strokePaint)
        }

        // Front upright hero coin
        val frontCx = r * 0.12f
        val frontCy = -r * 0.26f
        val fr = r * 0.45f
        // Coin rim shadow
        paint.color = 0xFF92400E.toInt()
        canvas.drawCircle(frontCx + r * 0.06f, frontCy + r * 0.06f, fr, paint)
        paint.shader = LinearGradient(
            frontCx - fr, frontCy - fr, frontCx + fr, frontCy + fr,
            intArrayOf(0xFFFEF9C3.toInt(), 0xFFF5B942.toInt(), 0xFFB45309.toInt()),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawCircle(frontCx, frontCy, fr, paint)
        paint.shader = null
        strokePaint.color = 0xFFFEF08A.toInt()
        strokePaint.strokeWidth = r * 0.045f
        canvas.drawCircle(frontCx, frontCy, fr * 0.8f, strokePaint)

        // Symbol inside coin
        paint.color = 0xFF78350F.toInt()
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textSize = fr * 1.15f
        canvas.drawText("৳", frontCx, frontCy + fr * 0.36f, paint)

        // Specular sparkle
        drawSparkle(canvas, frontCx - fr * 0.58f, frontCy - fr * 0.55f, r * (0.12f + 0.04f * sin(t * 5f)), 0xFFFFFFFF.toInt())
        drawSparkle(canvas, -r * 0.65f, r * 0.1f, r * (0.09f + 0.03f * cos(t * 4f)), 0xFFFDE047.toInt())
    }

    private fun drawSmartphone(canvas: Canvas, r: Float, t: Float) {
        paint.shader = RadialGradient(
            0f, 0f, r * 1.15f,
            intArrayOf(0x5522D3EE, Color.TRANSPARENT), null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(0f, 0f, r * 1.15f, paint)
        paint.shader = null

        val w = r * 0.56f
        val h = r * 0.86f
        val corner = r * 0.15f

        // 3D depth back side
        paint.color = 0xFF0E7490.toInt()
        rect.set(-w + r * 0.09f, -h + r * 0.06f, w + r * 0.09f, h + r * 0.06f)
        canvas.drawRoundRect(rect, corner, corner, paint)

        // Body chassis
        paint.shader = LinearGradient(
            -w, -h, w, h,
            intArrayOf(0xFF475569.toInt(), 0xFF0F172A.toInt(), 0xFF1E293B.toInt()),
            null, Shader.TileMode.CLAMP
        )
        rect.set(-w, -h, w, h)
        canvas.drawRoundRect(rect, corner, corner, paint)

        // Vibrant screen
        val pad = r * 0.075f
        paint.shader = LinearGradient(
            -w + pad, -h + pad, w - pad, h - pad,
            intArrayOf(0xFF06B6D4.toInt(), 0xFF2563EB.toInt(), 0xFF1E1B4B.toInt()),
            floatArrayOf(0f, 0.52f, 1f), Shader.TileMode.CLAMP
        )
        rect.set(-w + pad, -h + pad, w - pad, h - pad)
        canvas.drawRoundRect(rect, corner * 0.72f, corner * 0.72f, paint)
        paint.shader = null

        // Mini screen app cards
        paint.color = 0xCCFFFFFF.toInt()
        rect.set(-w + pad * 2.1f, -h * 0.42f, w - pad * 2.1f, -h * 0.12f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, paint)

        paint.color = 0xFFF5B942.toInt()
        rect.set(-w + pad * 2.1f, 0f, -r * 0.05f, h * 0.34f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, paint)

        paint.color = 0xFF34D399.toInt()
        rect.set(r * 0.05f, 0f, w - pad * 2.1f, h * 0.34f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, paint)

        // Dynamic pill notch
        paint.color = 0xFF020617.toInt()
        rect.set(-r * 0.16f, -h + pad * 1.6f, r * 0.16f, -h + pad * 2.55f)
        canvas.drawRoundRect(rect, r * 0.05f, r * 0.05f, paint)

        // Moving glass gloss reflection
        val shift = sin(t * 1.5f) * r * 0.1f
        path.reset()
        path.moveTo(-w + pad + shift, -h + pad)
        path.lineTo(-w * 0.12f + shift, -h + pad)
        path.lineTo(-w + pad + shift, h * 0.25f)
        path.close()
        paint.color = 0x38FFFFFF
        canvas.drawPath(path, paint)

        // Rim highlight border
        strokePaint.color = 0xFF67E8F9.toInt()
        strokePaint.strokeWidth = r * 0.028f
        rect.set(-w, -h, w, h)
        canvas.drawRoundRect(rect, corner, corner, strokePaint)
    }

    private fun drawVideoPlay(canvas: Canvas, r: Float, t: Float, beat: Float) {
        paint.shader = RadialGradient(
            0f, 0f, r * 1.2f,
            intArrayOf(Color.argb((95 + beat * 70).toInt().coerceAtMost(175), 244, 63, 94), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(0f, 0f, r * 1.2f, paint)
        paint.shader = null

        val w = r * 0.84f
        val h = r * 0.62f
        val corner = r * 0.22f

        // 3D extruded shadow slab
        paint.color = 0xFF881337.toInt()
        rect.set(-w + r * 0.08f, -h + r * 0.1f, w + r * 0.08f, h + r * 0.1f)
        canvas.drawRoundRect(rect, corner, corner, paint)

        // Main glossy crimson-cyan body
        paint.shader = LinearGradient(
            -w, -h, w, h,
            intArrayOf(0xFFFB7185.toInt(), 0xFFE11D48.toInt(), 0xFF9F1239.toInt()),
            null, Shader.TileMode.CLAMP
        )
        rect.set(-w, -h, w, h)
        canvas.drawRoundRect(rect, corner, corner, paint)

        // Top gloss arc
        paint.shader = LinearGradient(0f, -h, 0f, 0f, intArrayOf(0x66FFFFFF, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        rect.set(-w + r * 0.06f, -h + r * 0.05f, w - r * 0.06f, 0f)
        canvas.drawRoundRect(rect, corner * 0.8f, corner * 0.8f, paint)
        paint.shader = null

        // Inner play triangle with 3D drop shadow
        val px = r * 0.28f
        val py = r * 0.30f
        path.reset()
        path.moveTo(-px * 0.62f + r * 0.05f, -py + r * 0.06f)
        path.lineTo(px + r * 0.05f, r * 0.06f)
        path.lineTo(-px * 0.62f + r * 0.05f, py + r * 0.06f)
        path.close()
        paint.color = 0x55000000
        canvas.drawPath(path, paint)

        path.reset()
        path.moveTo(-px * 0.62f, -py)
        path.lineTo(px, 0f)
        path.lineTo(-px * 0.62f, py)
        path.close()
        paint.shader = LinearGradient(-px, -py, px, py, intArrayOf(0xFFFFFFFF.toInt(), 0xFFBAE6FD.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, paint)
        paint.shader = null

        // Cyan rim border
        strokePaint.color = 0xFF67E8F9.toInt()
        strokePaint.strokeWidth = r * 0.03f
        rect.set(-w, -h, w, h)
        canvas.drawRoundRect(rect, corner, corner, strokePaint)

        drawSparkle(canvas, -w * 0.72f, -h * 0.65f, r * (0.1f + 0.03f * sin(t * 6f)), 0xFFFFFFFF.toInt())
    }

    private fun drawWarningShield(canvas: Canvas, r: Float, t: Float, beat: Float) {
        paint.shader = RadialGradient(
            0f, 0f, r * 1.15f,
            intArrayOf(Color.argb((80 + beat * 80).toInt().coerceAtMost(170), 245, 185, 66), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(0f, 0f, r * 1.15f, paint)
        paint.shader = null

        fun buildShield(dx: Float, dy: Float, s: Float) {
            path.reset()
            path.moveTo(dx, -r * 0.85f * s + dy)
            path.lineTo(r * 0.72f * s + dx, -r * 0.56f * s + dy)
            path.quadTo(r * 0.7f * s + dx, r * 0.25f * s + dy, dx, r * 0.86f * s + dy)
            path.quadTo(-r * 0.7f * s + dx, r * 0.25f * s + dy, -r * 0.72f * s + dx, -r * 0.56f * s + dy)
            path.close()
        }

        // Shadow base
        buildShield(r * 0.07f, r * 0.08f, 1.0f)
        paint.color = 0xFF7F1D1D.toInt()
        canvas.drawPath(path, paint)

        // Outer gold bevel
        buildShield(0f, 0f, 1.0f)
        paint.shader = LinearGradient(-r, -r, r, r, intArrayOf(0xFFFEF08A.toInt(), 0xFFD97706.toInt(), 0xFF92400E.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, paint)

        // Inner crimson facet
        buildShield(0f, 0f, 0.82f)
        paint.shader = LinearGradient(-r * 0.5f, -r * 0.7f, r * 0.5f, r * 0.7f, intArrayOf(0xFFFB7185.toInt(), 0xFFE11D48.toInt(), 0xFF881337.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, paint)
        paint.shader = null

        // Glossy exclamation mark
        paint.color = 0xFFFEF9C3.toInt()
        rect.set(-r * 0.1f, -r * 0.42f, r * 0.1f, r * 0.18f)
        canvas.drawRoundRect(rect, r * 0.09f, r * 0.09f, paint)
        canvas.drawCircle(0f, r * 0.4f, r * 0.11f, paint)

        drawSparkle(canvas, r * 0.52f, -r * 0.56f, r * (0.1f + 0.04f * abs(sin(t * 5f))), 0xFFFFFFFF.toInt())
    }

    private fun drawTrophy(canvas: Canvas, r: Float, t: Float) {
        paint.shader = RadialGradient(0f, -r * 0.1f, r * 1.15f, intArrayOf(0x66FDE047, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -r * 0.1f, r * 1.15f, paint)
        paint.shader = null

        // Handles
        strokePaint.color = 0xFFF5B942.toInt()
        strokePaint.strokeWidth = r * 0.12f
        rect.set(-r * 0.78f, -r * 0.58f, -r * 0.25f, r * 0.05f)
        canvas.drawArc(rect, 90f, 180f, false, strokePaint)
        rect.set(r * 0.25f, -r * 0.58f, r * 0.78f, r * 0.05f)
        canvas.drawArc(rect, -90f, 180f, false, strokePaint)

        // Cup bowl
        path.reset()
        path.moveTo(-r * 0.52f, -r * 0.7f)
        path.lineTo(r * 0.52f, -r * 0.7f)
        path.quadTo(r * 0.46f, r * 0.18f, 0f, r * 0.26f)
        path.quadTo(-r * 0.46f, r * 0.18f, -r * 0.52f, -r * 0.7f)
        path.close()
        paint.shader = LinearGradient(-r * 0.5f, -r * 0.7f, r * 0.5f, r * 0.3f, intArrayOf(0xFFFEF9C3.toInt(), 0xFFF5B942.toInt(), 0xFFB45309.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, paint)

        // Stem & pedestal
        rect.set(-r * 0.12f, r * 0.22f, r * 0.12f, r * 0.56f)
        canvas.drawRect(rect, paint)
        paint.shader = LinearGradient(-r * 0.46f, r * 0.52f, r * 0.46f, r * 0.8f, intArrayOf(0xFF475569.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.46f, r * 0.54f, r * 0.46f, r * 0.8f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, paint)
        paint.shader = null

        // Highlight strip
        paint.color = 0x88FFFFFF.toInt()
        rect.set(-r * 0.32f, -r * 0.58f, -r * 0.16f, 0f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, paint)

        drawSparkle(canvas, 0f, -r * 0.3f, r * (0.16f + 0.04f * sin(t * 4f)), 0xFFFFFFFF.toInt())
    }

    private fun drawIdeaBulb(canvas: Canvas, r: Float, t: Float, beat: Float) {
        val glow = 0.9f + beat * 0.3f + 0.08f * sin(t * 5f)
        paint.shader = RadialGradient(0f, -r * 0.18f, r * 1.25f * glow, intArrayOf(0xAAFDE047.toInt(), 0x33F59E0B, Color.TRANSPARENT), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -r * 0.18f, r * 1.25f * glow, paint)

        // Radiant light rays
        strokePaint.color = 0xCCFDE047.toInt()
        strokePaint.strokeWidth = r * 0.05f
        strokePaint.strokeCap = Paint.Cap.ROUND
        for (i in 0 until 8) {
            val angle = Math.toRadians((i * 45.0) - 90.0)
            if (i in 3..5) continue
            val sx = (cos(angle) * r * 0.68f).toFloat()
            val sy = -r * 0.18f + (sin(angle) * r * 0.68f).toFloat()
            val ex = (cos(angle) * r * (0.88f + beat * 0.1f)).toFloat()
            val ey = -r * 0.18f + (sin(angle) * r * (0.88f + beat * 0.1f)).toFloat()
            canvas.drawLine(sx, sy, ex, ey, strokePaint)
        }

        // Glass bulb sphere
        paint.shader = RadialGradient(-r * 0.18f, -r * 0.38f, r * 0.72f, intArrayOf(0xFFFFFFFF.toInt(), 0xFFFEF08A.toInt(), 0xFFF59E0B.toInt()), floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -r * 0.18f, r * 0.52f, paint)

        // Lower neck
        path.reset()
        path.moveTo(-r * 0.34f, r * 0.12f)
        path.lineTo(r * 0.34f, r * 0.12f)
        path.lineTo(r * 0.24f, r * 0.44f)
        path.lineTo(-r * 0.24f, r * 0.44f)
        path.close()
        paint.shader = LinearGradient(-r * 0.3f, 0f, r * 0.3f, 0f, intArrayOf(0xFFF59E0B.toInt(), 0xFFFEF08A.toInt(), 0xFFD97706.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, paint)

        // Screw metallic base
        paint.shader = LinearGradient(-r * 0.24f, r * 0.44f, r * 0.24f, r * 0.76f, intArrayOf(0xFF94A3B8.toInt(), 0xFF334155.toInt(), 0xFF64748B.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.24f, r * 0.44f, r * 0.24f, r * 0.76f)
        canvas.drawRoundRect(rect, r * 0.1f, r * 0.1f, paint)
        paint.shader = null
    }

    private fun drawRocket(canvas: Canvas, r: Float, t: Float, beat: Float) {
        canvas.save()
        canvas.rotate(-32f)

        // Animated roaring flame plume
        val flameLen = r * (0.48f + 0.18f * abs(sin(t * 14f)) + beat * 0.22f)
        path.reset()
        path.moveTo(-r * 0.18f, r * 0.42f)
        path.lineTo(0f, r * 0.42f + flameLen)
        path.lineTo(r * 0.18f, r * 0.42f)
        path.close()
        paint.shader = LinearGradient(0f, r * 0.4f, 0f, r * 0.42f + flameLen, intArrayOf(0xFFFFFFFF.toInt(), 0xFFFDE047.toInt(), 0xFFF43F5E.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, paint)
        paint.shader = null

        // Side fins
        paint.color = 0xFFE11D48.toInt()
        path.reset()
        path.moveTo(-r * 0.26f, r * 0.05f)
        path.lineTo(-r * 0.56f, r * 0.48f)
        path.lineTo(-r * 0.22f, r * 0.40f)
        path.close()
        canvas.drawPath(path, paint)

        path.reset()
        path.moveTo(r * 0.26f, r * 0.05f)
        path.lineTo(r * 0.56f, r * 0.48f)
        path.lineTo(r * 0.22f, r * 0.40f)
        path.close()
        canvas.drawPath(path, paint)

        // Fuselage
        path.reset()
        path.moveTo(0f, -r * 0.88f)
        path.quadTo(r * 0.45f, -r * 0.3f, r * 0.28f, r * 0.44f)
        path.lineTo(-r * 0.28f, r * 0.44f)
        path.quadTo(-r * 0.45f, -r * 0.3f, 0f, -r * 0.88f)
        path.close()
        paint.shader = LinearGradient(-r * 0.35f, 0f, r * 0.35f, 0f, intArrayOf(0xFFFFFFFF.toInt(), 0xFFE2E8F0.toInt(), 0xFF94A3B8.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, paint)

        // Red nose cone
        path.reset()
        path.moveTo(0f, -r * 0.88f)
        path.quadTo(r * 0.26f, -r * 0.56f, r * 0.28f, -r * 0.42f)
        path.lineTo(-r * 0.28f, -r * 0.42f)
        path.quadTo(-r * 0.26f, -r * 0.56f, 0f, -r * 0.88f)
        path.close()
        paint.shader = LinearGradient(-r * 0.25f, -r * 0.8f, r * 0.25f, -r * 0.4f, intArrayOf(0xFFFB7185.toInt(), 0xFFBE123C.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, paint)

        // Glowing cyan window porthole
        paint.shader = null
        paint.color = 0xFF334155.toInt()
        canvas.drawCircle(0f, -r * 0.08f, r * 0.19f, paint)
        paint.shader = RadialGradient(-r * 0.05f, -r * 0.14f, r * 0.15f, intArrayOf(0xFFFFFFFF.toInt(), 0xFF22D3EE.toInt(), 0xFF0E7490.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -r * 0.08f, r * 0.135f, paint)
        paint.shader = null

        canvas.restore()
    }

    private fun drawMicrophone(canvas: Canvas, r: Float, t: Float, beat: Float) {
        paint.shader = RadialGradient(0f, -r * 0.2f, r * (1.05f + beat * 0.2f), intArrayOf(0x5522D3EE, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -r * 0.2f, r * (1.05f + beat * 0.2f), paint)
        paint.shader = null

        // U-bracket cradle
        strokePaint.color = 0xFF22D3EE.toInt()
        strokePaint.strokeWidth = r * 0.09f
        strokePaint.strokeCap = Paint.Cap.ROUND
        rect.set(-r * 0.48f, -r * 0.35f, r * 0.48f, r * 0.38f)
        canvas.drawArc(rect, 0f, 180f, false, strokePaint)

        // Stand & heavy base
        canvas.drawLine(0f, r * 0.38f, 0f, r * 0.68f, strokePaint)
        paint.shader = LinearGradient(-r * 0.38f, r * 0.65f, r * 0.38f, r * 0.8f, intArrayOf(0xFF475569.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.38f, r * 0.64f, r * 0.38f, r * 0.82f)
        canvas.drawRoundRect(rect, r * 0.09f, r * 0.09f, paint)

        // Condenser mic body
        paint.shader = LinearGradient(-r * 0.3f, -r * 0.78f, r * 0.3f, r * 0.2f, intArrayOf(0xFFF8FAFC.toInt(), 0xFF94A3B8.toInt(), 0xFF334155.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.3f, -r * 0.78f, r * 0.3f, r * 0.22f)
        canvas.drawRoundRect(rect, r * 0.3f, r * 0.3f, paint)
        paint.shader = null

        // Grille horizontal lines
        strokePaint.color = 0x880F172A.toInt()
        strokePaint.strokeWidth = r * 0.03f
        for (i in 0 until 5) {
            val yy = -r * 0.6f + i * r * 0.1f
            canvas.drawLine(-r * 0.2f, yy, r * 0.2f, yy, strokePaint)
        }

        // Gold collar ring
        paint.color = 0xFFF5B942.toInt()
        rect.set(-r * 0.32f, -r * 0.1f, r * 0.32f, r * 0.01f)
        canvas.drawRoundRect(rect, r * 0.04f, r * 0.04f, paint)

        drawSparkle(canvas, r * 0.45f, -r * 0.55f, r * (0.09f + 0.04f * abs(sin(t * 7f))), 0xFF67E8F9.toInt())
    }

    private fun drawNewspaper(canvas: Canvas, r: Float, t: Float) {
        canvas.save()
        canvas.rotate(-6f + sin(t * 1.4f) * 3f)

        // Cast shadow
        paint.color = 0x55000000
        rect.set(-r * 0.74f + r * 0.1f, -r * 0.62f + r * 0.12f, r * 0.74f + r * 0.1f, r * 0.66f + r * 0.12f)
        canvas.drawRoundRect(rect, r * 0.1f, r * 0.1f, paint)

        // Paper sheet
        paint.shader = LinearGradient(-r * 0.7f, -r * 0.6f, r * 0.7f, r * 0.6f, intArrayOf(0xFFFFFDF7.toInt(), 0xFFF3EBD8.toInt(), 0xFFE2D6BC.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.74f, -r * 0.62f, r * 0.74f, r * 0.64f)
        canvas.drawRoundRect(rect, r * 0.09f, r * 0.09f, paint)
        paint.shader = null

        // Crimson masthead banner
        paint.color = 0xFFDC2626.toInt()
        rect.set(-r * 0.62f, -r * 0.49f, r * 0.62f, -r * 0.25f)
        canvas.drawRoundRect(rect, r * 0.04f, r * 0.04f, paint)

        paint.color = 0xFFFFFFFF.toInt()
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textSize = r * 0.19f
        canvas.drawText("NEWS", 0f, -r * 0.31f, paint)

        // Editorial columns
        paint.color = 0xFF1E293B.toInt()
        rect.set(-r * 0.62f, -r * 0.12f, -r * 0.04f, r * 0.34f)
        canvas.drawRoundRect(rect, r * 0.04f, r * 0.04f, paint)

        paint.color = 0xFF475569.toInt()
        for (i in 0 until 4) {
            val yy = -r * 0.1f + i * r * 0.13f
            rect.set(r * 0.06f, yy, r * 0.62f, yy + r * 0.065f)
            canvas.drawRoundRect(rect, r * 0.02f, r * 0.02f, paint)
        }
        // Bottom full headline bars
        paint.color = 0xFF94A3B8.toInt()
        rect.set(-r * 0.62f, r * 0.43f, r * 0.62f, r * 0.49f)
        canvas.drawRoundRect(rect, r * 0.02f, r * 0.02f, paint)

        canvas.restore()
    }

    private fun drawChartUp(canvas: Canvas, r: Float, t: Float) {
        val barHeights = listOf(0.45f, 0.72f, 1.05f, 1.32f)
        val startX = -r * 0.62f
        val barW = r * 0.24f
        val gap = r * 0.09f
        val baseY = r * 0.62f

        barHeights.forEachIndexed { idx, hRatio ->
            val animated = hRatio * (0.94f + 0.06f * sin(t * 3f + idx))
            val left = startX + idx * (barW + gap)
            val top = baseY - r * animated
            // Side shadow face
            paint.color = if (idx == 3) 0xFF047857.toInt() else 0xFF0E7490.toInt()
            rect.set(left + r * 0.05f, top + r * 0.04f, left + barW + r * 0.05f, baseY)
            canvas.drawRoundRect(rect, r * 0.04f, r * 0.04f, paint)
            // Front glossy face
            paint.shader = LinearGradient(
                left, top, left, baseY,
                if (idx == 3) intArrayOf(0xFF6EE7B7.toInt(), 0xFF10B981.toInt())
                else intArrayOf(0xFF67E8F9.toInt(), 0xFF0284C7.toInt()),
                null, Shader.TileMode.CLAMP
            )
            rect.set(left, top, left + barW, baseY)
            canvas.drawRoundRect(rect, r * 0.04f, r * 0.04f, paint)
            paint.shader = null
        }

        // Golden upward trend arrow
        strokePaint.color = 0xFFFDE047.toInt()
        strokePaint.strokeWidth = r * 0.09f
        strokePaint.strokeCap = Paint.Cap.ROUND
        strokePaint.strokeJoin = Paint.Join.ROUND
        path.reset()
        path.moveTo(-r * 0.58f, r * 0.14f)
        path.lineTo(-r * 0.15f, -r * 0.16f)
        path.lineTo(r * 0.18f, -r * 0.02f)
        path.lineTo(r * 0.62f, -r * 0.66f)
        canvas.drawPath(path, strokePaint)

        // Arrow head
        path.reset()
        path.moveTo(r * 0.36f, -r * 0.64f)
        path.lineTo(r * 0.64f, -r * 0.68f)
        path.lineTo(r * 0.62f, -r * 0.40f)
        canvas.drawPath(path, strokePaint)
    }

    private fun drawSparkle(canvas: Canvas, x: Float, y: Float, size: Float, color: Int) {
        paint.color = color
        path.reset()
        path.moveTo(x, y - size)
        path.quadTo(x, y, x + size, y)
        path.quadTo(x, y, x, y + size)
        path.quadTo(x, y, x - size, y)
        path.quadTo(x, y, x, y - size)
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawSimCard(canvas: Canvas, r: Float, t: Float) {
        paint.shader = RadialGradient(
            0f, 0f, r * 1.15f,
            intArrayOf(0x55EA580C, Color.TRANSPARENT), null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(0f, 0f, r * 1.15f, paint)
        paint.shader = null

        val w = r * 0.62f
        val h = r * 0.80f
        val cut = r * 0.28f

        fun simPath(dx: Float, dy: Float) {
            path.reset()
            path.moveTo(-w + dx, -h + dy)
            path.lineTo(w - cut + dx, -h + dy)
            path.lineTo(w + dx, -h + cut + dy)
            path.lineTo(w + dx, h + dy)
            path.lineTo(-w + dx, h + dy)
            path.close()
        }

        // 3D slab depth shadow
        simPath(r * 0.08f, r * 0.09f)
        paint.color = 0xFF9A3412.toInt()
        canvas.drawPath(path, paint)

        // Glossy orange-to-crimson SIM body
        simPath(0f, 0f)
        paint.shader = LinearGradient(
            -w, -h, w, h,
            intArrayOf(0xFFFB923C.toInt(), 0xFFEA580C.toInt(), 0xFFC2410C.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, paint)
        paint.shader = null

        // Outer rim highlight
        strokePaint.color = 0xFFFFEDD5.toInt()
        strokePaint.strokeWidth = r * 0.032f
        canvas.drawPath(path, strokePaint)

        // Gold metallic EMV contact chip
        val cw = r * 0.36f
        val ch = r * 0.30f
        val chipTop = -r * 0.14f
        paint.shader = LinearGradient(
            -cw, chipTop, cw, chipTop + ch * 2f,
            intArrayOf(0xFFFEF08A.toInt(), 0xFFF5B942.toInt(), 0xFFB45309.toInt()),
            null, Shader.TileMode.CLAMP
        )
        rect.set(-cw, chipTop, cw, chipTop + ch * 2f)
        canvas.drawRoundRect(rect, r * 0.07f, r * 0.07f, paint)
        paint.shader = null

        // Chip circuit groove lines
        strokePaint.color = 0xFF78350F.toInt()
        strokePaint.strokeWidth = r * 0.025f
        canvas.drawLine(-cw, chipTop + ch * 0.72f, cw, chipTop + ch * 0.72f, strokePaint)
        canvas.drawLine(-cw, chipTop + ch * 1.32f, cw, chipTop + ch * 1.32f, strokePaint)
        canvas.drawLine(0f, chipTop, 0f, chipTop + ch * 2f, strokePaint)

        drawSparkle(canvas, -w * 0.52f, -h * 0.56f, r * (0.11f + 0.03f * sin(t * 5f)), 0xFFFFFFFF.toInt())
    }

    /**
     * Draws a crisp 3D-styled vector Pen/Stylus with its nib tip anchored precisely at (tipX, tipY).
     */
    fun drawStylusPen(canvas: Canvas, tipX: Float, tipY: Float, scale: Float) {
        canvas.save()
        canvas.translate(tipX, tipY)

        // Soft ink glow dot touching writing line
        paint.shader = RadialGradient(
            0f, 0f, 16f * scale,
            intArrayOf(0xCCEA580C.toInt(), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(0f, 0f, 16f * scale, paint)
        paint.shader = null

        // Angle pen diagonally up-right like a natural writing hand
        canvas.rotate(-42f)
        canvas.scale(scale, scale)

        // Cast drop shadow under stylus
        paint.color = 0x44000000
        rect.set(6f, -8f, 94f, 12f)
        canvas.drawRoundRect(rect, 6f, 6f, paint)

        // Metallic gold nib cone pointing straight to origin (0,0)
        path.reset()
        path.moveTo(0f, 0f)
        path.lineTo(22f, -9f)
        path.lineTo(22f, 9f)
        path.close()
        paint.shader = LinearGradient(0f, -9f, 22f, 9f, intArrayOf(0xFFFEF08A.toInt(), 0xFFD97706.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, paint)

        // Fine dark ink nib tip
        paint.shader = null
        paint.color = 0xFF0F172A.toInt()
        canvas.drawCircle(2f, 0f, 2.8f, paint)

        // Chrome ferrule ring
        paint.shader = LinearGradient(22f, -10f, 30f, 10f, intArrayOf(0xFFFFFFFF.toInt(), 0xFF94A3B8.toInt(), 0xFF475569.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(22f, -9.5f, 30f, 9.5f)
        canvas.drawRect(rect, paint)

        // Glossy 3D cyan-indigo faceted barrel
        paint.shader = LinearGradient(30f, -10f, 30f, 10f, intArrayOf(0xFF67E8F9.toInt(), 0xFF0284C7.toInt(), 0xFF1E3A8A.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(30f, -10f, 92f, 10f)
        canvas.drawRoundRect(rect, 8f, 8f, paint)

        // White specular reflection streak
        paint.shader = null
        paint.color = 0x99FFFFFF.toInt()
        rect.set(34f, -7f, 86f, -3.2f)
        canvas.drawRoundRect(rect, 2f, 2f, paint)

        // Gold click cap & clip
        paint.shader = LinearGradient(86f, -10f, 100f, 10f, intArrayOf(0xFFFEF08A.toInt(), 0xFFD97706.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(88f, -9.5f, 100f, 9.5f)
        canvas.drawRoundRect(rect, 6f, 6f, paint)
        paint.shader = null

        canvas.restore()
    }

    private fun drawNidCard(canvas: Canvas, r: Float, t: Float) {
        val w = r * 0.88f
        val h = r * 0.56f
        paint.color = 0x55000000
        rect.set(-w + 6f, -h + 8f, w + 6f, h + 8f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, paint)
        paint.shader = LinearGradient(-w, -h, w, h, intArrayOf(0xFFFFFFFF.toInt(), 0xFFE2E8F0.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-w, -h, w, h)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, paint)
        paint.shader = null
        // Green BD header bar
        paint.color = 0xFF059669.toInt()
        rect.set(-w, -h, w, -h + h * 0.42f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, paint)
        // Red circle emblem
        paint.color = 0xFFE63946.toInt()
        canvas.drawCircle(-w * 0.65f, -h * 0.78f, r * 0.10f, paint)
        // Photo silhouette
        paint.color = 0xFF334155.toInt()
        rect.set(-w * 0.78f, -h * 0.35f, -w * 0.25f, h * 0.62f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, paint)
        // Text lines
        paint.color = 0xFF14112B.toInt()
        rect.set(-w * 0.10f, -h * 0.22f, w * 0.78f, -h * 0.05f)
        canvas.drawRoundRect(rect, 4f, 4f, paint)
        paint.color = 0xFF94A3B8.toInt()
        rect.set(-w * 0.10f, h * 0.10f, w * 0.62f, h * 0.25f)
        canvas.drawRoundRect(rect, 4f, 4f, paint)
        rect.set(-w * 0.10f, h * 0.38f, w * 0.72f, h * 0.52f)
        canvas.drawRoundRect(rect, 4f, 4f, paint)
        drawSparkle(canvas, w * 0.68f, -h * 0.68f, r * (0.09f + 0.03f * sin(t * 4f)), 0xFFFDE047.toInt())
    }

    private fun drawMosque(canvas: Canvas, r: Float, t: Float) {
        // Golden crescent moon above dome
        strokePaint.color = 0xFFFDE047.toInt()
        strokePaint.strokeWidth = r * 0.07f
        rect.set(-r * 0.14f, -r * 0.88f, r * 0.14f, -r * 0.60f)
        canvas.drawArc(rect, 40f, 240f, false, strokePaint)
        // Central glossy dome
        paint.shader = RadialGradient(-r * 0.15f, -r * 0.25f, r * 0.75f, intArrayOf(0xFFFFFFFF.toInt(), 0xFFD1FAE5.toInt(), 0xFF059669.toInt()), null, Shader.TileMode.CLAMP)
        path.reset()
        path.moveTo(-r * 0.45f, r * 0.10f)
        path.quadTo(-r * 0.42f, -r * 0.48f, 0f, -r * 0.58f)
        path.quadTo(r * 0.42f, -r * 0.48f, r * 0.45f, r * 0.10f)
        path.close()
        canvas.drawPath(path, paint)
        // Base & arch doorway
        paint.shader = null
        paint.color = 0xFFF8FAFC.toInt()
        rect.set(-r * 0.65f, r * 0.08f, r * 0.65f, r * 0.68f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, paint)
        // Minarets
        rect.set(-r * 0.78f, -r * 0.45f, -r * 0.56f, r * 0.68f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, paint)
        rect.set(r * 0.56f, -r * 0.45f, r * 0.78f, r * 0.68f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, paint)
        // Arch entrance
        paint.color = 0xFF065F46.toInt()
        path.reset()
        path.moveTo(-r * 0.18f, r * 0.68f)
        path.lineTo(-r * 0.18f, r * 0.34f)
        path.quadTo(0f, r * 0.16f, r * 0.18f, r * 0.34f)
        path.lineTo(r * 0.18f, r * 0.68f)
        path.close()
        canvas.drawPath(path, paint)
        drawSparkle(canvas, r * 0.42f, -r * 0.68f, r * (0.08f + 0.03f * cos(t * 4f)), 0xFFFFFFFF.toInt())
    }

    private fun drawBell(canvas: Canvas, r: Float, t: Float) {
        paint.shader = LinearGradient(-r * 0.5f, -r * 0.6f, r * 0.5f, r * 0.5f, intArrayOf(0xFFFEF08A.toInt(), 0xFFF59E0B.toInt(), 0xFFB45309.toInt()), null, Shader.TileMode.CLAMP)
        path.reset()
        path.moveTo(0f, -r * 0.72f)
        path.quadTo(r * 0.48f, -r * 0.55f, r * 0.48f, r * 0.10f)
        path.lineTo(r * 0.68f, r * 0.38f)
        path.lineTo(-r * 0.68f, r * 0.38f)
        path.lineTo(-r * 0.48f, r * 0.10f)
        path.quadTo(-r * 0.48f, -r * 0.55f, 0f, -r * 0.72f)
        path.close()
        canvas.drawPath(path, paint)
        // Clapper ball
        paint.shader = null
        paint.color = 0xFF78350F.toInt()
        canvas.drawCircle(0f, r * 0.52f, r * 0.16f, paint)
        // Top handle
        canvas.drawCircle(0f, -r * 0.76f, r * 0.11f, paint)
        // Highlight arc
        strokePaint.color = 0xAAFFFFFF.toInt()
        strokePaint.strokeWidth = r * 0.06f
        rect.set(-r * 0.32f, -r * 0.46f, r * 0.25f, r * 0.12f)
        canvas.drawArc(rect, 190f, 70f, false, strokePaint)
        drawSparkle(canvas, r * 0.60f, -r * 0.52f, r * (0.09f + 0.03f * sin(t * 7f)), 0xFFFFFFFF.toInt())
    }

    private fun drawHeart(canvas: Canvas, r: Float, t: Float, beat: Float) {
        val s = 1f + beat * 0.08f
        canvas.save()
        canvas.scale(s, s)
        path.reset()
        path.moveTo(0f, r * 0.68f)
        path.cubicTo(-r * 0.98f, r * 0.12f, -r * 0.85f, -r * 0.78f, 0f, -r * 0.28f)
        path.cubicTo(r * 0.85f, -r * 0.78f, r * 0.98f, r * 0.12f, 0f, r * 0.68f)
        path.close()
        paint.shader = RadialGradient(-r * 0.22f, -r * 0.28f, r * 1.15f, intArrayOf(0xFFFFE4E6.toInt(), 0xFFF43F5E.toInt(), 0xFF9F1239.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, paint)
        paint.shader = null
        // Gloss bubble
        paint.color = 0x88FFFFFF.toInt()
        rect.set(-r * 0.45f, -r * 0.36f, -r * 0.18f, -r * 0.14f)
        canvas.drawOval(rect, paint)
        canvas.restore()
    }

    private fun drawGradCap(canvas: Canvas, r: Float, t: Float) {
        // Mortarboard diamond top
        path.reset()
        path.moveTo(0f, -r * 0.62f)
        path.lineTo(r * 0.86f, -r * 0.14f)
        path.lineTo(0f, r * 0.22f)
        path.lineTo(-r * 0.86f, -r * 0.14f)
        path.close()
        paint.shader = LinearGradient(-r, -r * 0.5f, r, r * 0.2f, intArrayOf(0xFF475569.toInt(), 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, paint)
        // Crown band underneath
        paint.shader = null
        paint.color = 0xFF1E293B.toInt()
        rect.set(-r * 0.42f, r * 0.08f, r * 0.42f, r * 0.52f)
        canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, paint)
        // Gold tassel swinging
        val swing = sin(t * 3.5f) * r * 0.08f
        strokePaint.color = 0xFFFDE047.toInt()
        strokePaint.strokeWidth = r * 0.06f
        canvas.drawLine(0f, -r * 0.14f, r * 0.66f, -r * 0.06f, strokePaint)
        canvas.drawLine(r * 0.66f, -r * 0.06f, r * 0.66f + swing, r * 0.42f, strokePaint)
        paint.color = 0xFFF5B942.toInt()
        canvas.drawCircle(r * 0.66f + swing, r * 0.46f, r * 0.10f, paint)
    }

    private fun drawMedical(canvas: Canvas, r: Float, t: Float) {
        paint.shader = LinearGradient(-r, -r, r, r, intArrayOf(0xFFFFFFFF.toInt(), 0xFFE2E8F0.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.72f, -r * 0.72f, r * 0.72f, r * 0.72f)
        canvas.drawRoundRect(rect, r * 0.22f, r * 0.22f, paint)
        paint.shader = null
        paint.color = 0xFFE63946.toInt()
        rect.set(-r * 0.18f, -r * 0.48f, r * 0.18f, r * 0.48f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, paint)
        rect.set(-r * 0.48f, -r * 0.18f, r * 0.48f, r * 0.18f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, paint)
        drawSparkle(canvas, r * 0.56f, -r * 0.56f, r * (0.09f + 0.03f * sin(t * 5f)), 0xFFFB7185.toInt())
    }

    private fun drawVehicle(canvas: Canvas, r: Float, t: Float) {
        // Stylized glossy car/bike silhouette
        paint.shader = LinearGradient(-r, -r * 0.5f, r, r * 0.5f, intArrayOf(0xFF38BDF8.toInt(), 0xFF0284C7.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.80f, -r * 0.06f, r * 0.80f, r * 0.36f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, paint)
        path.reset()
        path.moveTo(-r * 0.48f, -r * 0.04f)
        path.lineTo(-r * 0.24f, -r * 0.46f)
        path.lineTo(r * 0.32f, -r * 0.46f)
        path.lineTo(r * 0.56f, -r * 0.04f)
        path.close()
        canvas.drawPath(path, paint)
        // Windows
        paint.shader = null
        paint.color = 0xFFE0F2FE.toInt()
        path.reset()
        path.moveTo(-r * 0.34f, -r * 0.08f)
        path.lineTo(-r * 0.18f, -r * 0.36f)
        path.lineTo(r * 0.24f, -r * 0.36f)
        path.lineTo(r * 0.40f, -r * 0.08f)
        path.close()
        canvas.drawPath(path, paint)
        // Headlight glow
        paint.color = 0xFFFDE047.toInt()
        canvas.drawCircle(r * 0.72f, r * 0.14f, r * 0.09f, paint)
        // Spinning wheels
        paint.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.46f, r * 0.40f, r * 0.22f, paint)
        canvas.drawCircle(r * 0.46f, r * 0.40f, r * 0.22f, paint)
        paint.color = 0xFFE2E8F0.toInt()
        canvas.drawCircle(-r * 0.46f, r * 0.40f, r * 0.10f, paint)
        canvas.drawCircle(r * 0.46f, r * 0.40f, r * 0.10f, paint)
        drawSparkle(canvas, -r * 0.65f, -r * 0.32f, r * (0.08f + 0.03f * cos(t * 6f)), 0xFFFFFFFF.toInt())
    }

    private fun drawLock(canvas: Canvas, r: Float, t: Float) {
        // Shackle arch
        strokePaint.color = 0xFFE2E8F0.toInt()
        strokePaint.strokeWidth = r * 0.18f
        rect.set(-r * 0.38f, -r * 0.72f, r * 0.38f, r * 0.04f)
        canvas.drawArc(rect, 180f, 180f, false, strokePaint)
        // Padlock body
        paint.shader = LinearGradient(-r * 0.5f, -r * 0.1f, r * 0.5f, r * 0.75f, intArrayOf(0xFFFEF08A.toInt(), 0xFFF59E0B.toInt(), 0xFFB45309.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.58f, -r * 0.12f, r * 0.58f, r * 0.72f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, paint)
        paint.shader = null
        // Keyhole
        paint.color = 0xFF14112B.toInt()
        canvas.drawCircle(0f, r * 0.22f, r * 0.13f, paint)
        rect.set(-r * 0.07f, r * 0.24f, r * 0.07f, r * 0.48f)
        canvas.drawRoundRect(rect, 6f, 6f, paint)
        drawSparkle(canvas, r * 0.44f, -r * 0.48f, r * (0.08f + 0.03f * sin(t * 5f)), 0xFFFFFFFF.toInt())
    }

    private fun drawGift(canvas: Canvas, r: Float, t: Float) {
        // Box body
        paint.shader = LinearGradient(-r * 0.6f, -r * 0.2f, r * 0.6f, r * 0.72f, intArrayOf(0xFFC084FC.toInt(), 0xFF7C3AED.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.62f, -r * 0.12f, r * 0.62f, r * 0.70f)
        canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, paint)
        // Lid
        rect.set(-r * 0.70f, -r * 0.38f, r * 0.70f, -r * 0.06f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, paint)
        paint.shader = null
        // Gold ribbons
        paint.color = 0xFFFDE047.toInt()
        rect.set(-r * 0.13f, -r * 0.38f, r * 0.13f, r * 0.70f)
        canvas.drawRect(rect, paint)
        // Bow loops
        strokePaint.color = 0xFFFDE047.toInt()
        strokePaint.strokeWidth = r * 0.12f
        rect.set(-r * 0.42f, -r * 0.72f, 0f, -r * 0.34f)
        canvas.drawOval(rect, strokePaint)
        rect.set(0f, -r * 0.72f, r * 0.42f, -r * 0.34f)
        canvas.drawOval(rect, strokePaint)
        drawSparkle(canvas, -r * 0.56f, -r * 0.58f, r * (0.10f + 0.03f * sin(t * 6f)), 0xFFFFFFFF.toInt())
    }
}
