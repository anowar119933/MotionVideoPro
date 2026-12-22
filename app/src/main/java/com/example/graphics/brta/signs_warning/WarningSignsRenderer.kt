package com.example.graphics.brta.signs_warning

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.brta.BrtaAssetId
import kotlin.math.sin

/**
 * Folder: signs_warning/
 * Official BRTA Red Triangular Warning / Cautionary Signs:
 * Sharp Bend (Right/Left), School Ahead, Pedestrian/Zebra Crossing,
 * Speed Breaker (Hump), Road Narrows, Railway Crossing, Slippery Road, Men at Work.
 */
object WarningSignsRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()

    fun drawHeroSign(canvas: Canvas, area: RectF, id: BrtaAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            BrtaAssetId.WARN_SHARP_BEND_RIGHT -> "সামনে বিপজ্জনক ডান মোড়"
            BrtaAssetId.WARN_SHARP_BEND_LEFT -> "সামনে বিপজ্জনক বাম মোড়"
            BrtaAssetId.WARN_SCHOOL_AHEAD -> "সামনে স্কুল / শিশু পারাপার"
            BrtaAssetId.WARN_PEDESTRIAN_CROSSING -> "জেব্রা ক্রসিং / পথচারী পারাপার"
            BrtaAssetId.WARN_SPEED_BREAKER -> "সামনে স্পিড ব্রেকার (Hump)"
            BrtaAssetId.WARN_ROAD_NARROWS -> "সামনে রাস্তা সরু"
            BrtaAssetId.WARN_RAILWAY_CROSSING -> "সামনে রেল ক্রসিং"
            BrtaAssetId.WARN_SLIPPERY_ROAD -> "পিচ্ছিল রাস্তা"
            BrtaAssetId.WARN_MEN_AT_WORK -> "কাজ চলছে (Men at Work)"
            else -> return false
        }
        p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(area, 16f, 16f, p)
        s.color = 0xFFF59E0B.toInt(); s.strokeWidth = 2.6f; canvas.drawRoundRect(area, 16f, 16f, s)
        val r = (area.height() * 0.34f).coerceIn(28f, 62f)
        val pulse = 1f + 0.03f * sin(t * 5f)
        canvas.save()
        canvas.translate(area.centerX(), area.centerY() - 10f)
        canvas.scale(pulse, pulse)
        drawSign(canvas, id, r)
        canvas.restore()
        p.color = 0xFFFDE047.toInt(); p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (area.height() * 0.11f).coerceIn(10f, 14f)
        canvas.drawText(label, area.centerX(), area.bottom - 12f, p)
        p.isFakeBoldText = false
        return true
    }

    fun drawSign(canvas: Canvas, id: BrtaAssetId, r: Float): Boolean {
        val isWarn = when (id) {
            BrtaAssetId.WARN_SHARP_BEND_RIGHT,
            BrtaAssetId.WARN_SHARP_BEND_LEFT,
            BrtaAssetId.WARN_SCHOOL_AHEAD,
            BrtaAssetId.WARN_PEDESTRIAN_CROSSING,
            BrtaAssetId.WARN_SPEED_BREAKER,
            BrtaAssetId.WARN_ROAD_NARROWS,
            BrtaAssetId.WARN_RAILWAY_CROSSING,
            BrtaAssetId.WARN_SLIPPERY_ROAD,
            BrtaAssetId.WARN_MEN_AT_WORK -> true
            else -> false
        }
        if (!isWarn) return false

        // Base Red Warning Triangle
        path.reset()
        path.moveTo(0f, -r * 0.88f)
        path.lineTo(r * 0.90f, r * 0.72f)
        path.lineTo(-r * 0.90f, r * 0.72f)
        path.close()
        p.color = Color.WHITE; canvas.drawPath(path, p)
        s.color = 0xFFDC2626.toInt(); s.strokeWidth = r * 0.20f; canvas.drawPath(path, s)

        p.color = 0xFF0F172A.toInt()
        s.color = 0xFF0F172A.toInt(); s.strokeWidth = r * 0.12f
        when (id) {
            BrtaAssetId.WARN_SHARP_BEND_RIGHT -> {
                path.reset(); path.moveTo(-r * 0.14f, r * 0.48f); path.lineTo(-r * 0.14f, r * 0.04f); path.lineTo(r * 0.28f, -r * 0.22f)
                canvas.drawPath(path, s)
            }
            BrtaAssetId.WARN_SHARP_BEND_LEFT -> {
                path.reset(); path.moveTo(r * 0.14f, r * 0.48f); path.lineTo(r * 0.14f, r * 0.04f); path.lineTo(-r * 0.28f, -r * 0.22f)
                canvas.drawPath(path, s)
            }
            BrtaAssetId.WARN_SCHOOL_AHEAD -> {
                canvas.drawCircle(-r * 0.16f, -r * 0.06f, r * 0.10f, p)
                canvas.drawCircle(r * 0.18f, r * 0.02f, r * 0.09f, p)
                canvas.drawRect(-r * 0.24f, r * 0.06f, -r * 0.06f, r * 0.48f, p)
                canvas.drawRect(r * 0.10f, r * 0.14f, r * 0.26f, r * 0.48f, p)
            }
            BrtaAssetId.WARN_PEDESTRIAN_CROSSING -> {
                canvas.drawCircle(0f, -r * 0.16f, r * 0.09f, p)
                canvas.drawLine(0f, -r * 0.04f, -r * 0.12f, r * 0.34f, s)
                canvas.drawLine(0f, -r * 0.04f, r * 0.16f, r * 0.34f, s)
                for (i in -2..2) canvas.drawRect(i * r * 0.18f - r * 0.05f, r * 0.42f, i * r * 0.18f + r * 0.05f, r * 0.56f, p)
            }
            BrtaAssetId.WARN_SPEED_BREAKER -> {
                canvas.drawArc(RectF(-r * 0.46f, r * 0.06f, r * 0.46f, r * 0.68f), 180f, 180f, true, p)
            }
            BrtaAssetId.WARN_ROAD_NARROWS -> {
                canvas.drawLine(-r * 0.36f, r * 0.50f, -r * 0.14f, -r * 0.22f, s)
                canvas.drawLine(r * 0.36f, r * 0.50f, r * 0.14f, -r * 0.22f, s)
            }
            BrtaAssetId.WARN_RAILWAY_CROSSING -> {
                canvas.drawLine(-r * 0.36f, r * 0.04f, r * 0.36f, r * 0.46f, s)
                canvas.drawLine(r * 0.36f, r * 0.04f, -r * 0.36f, r * 0.46f, s)
            }
            BrtaAssetId.WARN_SLIPPERY_ROAD -> {
                canvas.drawRoundRect(RectF(-r * 0.22f, -r * 0.14f, r * 0.22f, r * 0.14f), r * 0.06f, r * 0.06f, p)
                path.reset(); path.moveTo(-r * 0.14f, r * 0.22f); path.quadTo(-r * 0.34f, r * 0.36f, -r * 0.10f, r * 0.52f); canvas.drawPath(path, s)
                path.reset(); path.moveTo(r * 0.14f, r * 0.22f); path.quadTo(-r * 0.06f, r * 0.36f, r * 0.18f, r * 0.52f); canvas.drawPath(path, s)
            }
            BrtaAssetId.WARN_MEN_AT_WORK -> {
                canvas.drawCircle(-r * 0.06f, -r * 0.12f, r * 0.10f, p)
                canvas.drawLine(-r * 0.06f, 0f, -r * 0.20f, r * 0.42f, s)
                canvas.drawLine(-r * 0.06f, r * 0.08f, r * 0.26f, r * 0.44f, s)
            }
            else -> {}
        }
        return true
    }
}
