package com.example.graphics.brta.signs_mandatory

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.graphics.brta.BrtaAssetId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Folder: signs_mandatory/
 * Official BRTA Mandatory Traffic Signs (STOP, GIVE WAY, No Entry, Speed Limit 40/60,
 * No Horn, No Parking, No Overtaking, No Left/Right Turn, Ahead Only).
 */
object MandatorySignsRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val rect = RectF()
    private val path = Path()

    fun drawHeroSign(canvas: Canvas, area: RectF, id: BrtaAssetId, tf: Typeface, t: Float): Boolean {
        val label = when (id) {
            BrtaAssetId.SIGN_STOP -> "থামুন (STOP)"
            BrtaAssetId.SIGN_GIVE_WAY -> "পথ দিন (GIVE WAY)"
            BrtaAssetId.SIGN_NO_ENTRY -> "প্রবেশ নিষেধ (No Entry)"
            BrtaAssetId.SIGN_SPEED_LIMIT_40 -> "সর্বোচ্চ গতিসীমা ৪০"
            BrtaAssetId.SIGN_SPEED_LIMIT_60 -> "সর্বোচ্চ গতিসীমা ৬০"
            BrtaAssetId.SIGN_NO_HORN -> "হর্ন বাজানো নিষেধ"
            BrtaAssetId.SIGN_NO_PARKING -> "পার্কিং নিষেধ (No Parking)"
            BrtaAssetId.SIGN_NO_OVERTAKING -> "ওভারটেকিং নিষেধ"
            BrtaAssetId.SIGN_NO_LEFT_TURN -> "বামে মোড় নেওয়া নিষেধ"
            BrtaAssetId.SIGN_NO_RIGHT_TURN -> "ডানে মোড় নেওয়া নিষেধ"
            BrtaAssetId.SIGN_AHEAD_ONLY -> "শুধুমাত্র সামনে যান"
            else -> return false
        }
        p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(area, 16f, 16f, p)
        s.color = 0xFFEF4444.toInt(); s.strokeWidth = 2.6f; canvas.drawRoundRect(area, 16f, 16f, s)
        val r = (area.height() * 0.34f).coerceIn(28f, 62f)
        val pulse = 1f + 0.03f * sin(t * 5f)
        canvas.save()
        canvas.translate(area.centerX(), area.centerY() - 12f)
        canvas.scale(pulse, pulse)
        drawSign(canvas, id, r)
        canvas.restore()
        p.color = Color.WHITE; p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
        p.textSize = (area.height() * 0.11f).coerceIn(10f, 15f)
        canvas.drawText(label, area.centerX(), area.bottom - 12f, p)
        p.isFakeBoldText = false
        return true
    }

    fun drawSign(canvas: Canvas, id: BrtaAssetId, r: Float): Boolean {
        when (id) {
            BrtaAssetId.SIGN_STOP -> {
                drawOctagon(canvas, r * 0.90f, 0xFFDC2626.toInt(), Color.WHITE)
                p.color = Color.WHITE; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                p.textAlign = Paint.Align.CENTER; p.textSize = r * 0.56f
                canvas.drawText("STOP", 0f, p.textSize * 0.35f, p)
            }
            BrtaAssetId.SIGN_GIVE_WAY -> {
                path.reset()
                path.moveTo(-r * 0.88f, -r * 0.68f); path.lineTo(r * 0.88f, -r * 0.68f); path.lineTo(0f, r * 0.84f); path.close()
                p.color = Color.WHITE; canvas.drawPath(path, p)
                s.color = 0xFFDC2626.toInt(); s.strokeWidth = r * 0.22f; canvas.drawPath(path, s)
            }
            BrtaAssetId.SIGN_NO_ENTRY -> {
                p.color = 0xFFDC2626.toInt(); canvas.drawCircle(0f, 0f, r * 0.88f, p)
                p.color = Color.WHITE; canvas.drawRoundRect(RectF(-r * 0.58f, -r * 0.18f, r * 0.58f, r * 0.18f), r * 0.06f, r * 0.06f, p)
            }
            BrtaAssetId.SIGN_SPEED_LIMIT_40 -> drawSpeedLimit(canvas, r, "40")
            BrtaAssetId.SIGN_SPEED_LIMIT_60 -> drawSpeedLimit(canvas, r, "60")
            BrtaAssetId.SIGN_NO_HORN -> {
                drawRedRingBase(canvas, r)
                p.color = 0xFF0F172A.toInt()
                path.reset(); path.moveTo(-r * 0.44f, r * 0.06f); path.lineTo(r * 0.32f, -r * 0.26f); path.lineTo(r * 0.32f, r * 0.28f); path.close()
                canvas.drawPath(path, p)
                drawSlash(canvas, r)
            }
            BrtaAssetId.SIGN_NO_PARKING -> {
                p.color = 0xFF1D4ED8.toInt(); canvas.drawCircle(0f, 0f, r * 0.84f, p)
                s.color = 0xFFDC2626.toInt(); s.strokeWidth = r * 0.22f; canvas.drawCircle(0f, 0f, r * 0.80f, s)
                p.color = Color.WHITE; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                p.textAlign = Paint.Align.CENTER; p.textSize = r * 1.0f
                canvas.drawText("P", 0f, p.textSize * 0.34f, p)
                drawSlash(canvas, r)
            }
            BrtaAssetId.SIGN_NO_OVERTAKING -> {
                drawRedRingBase(canvas, r)
                p.color = 0xFFDC2626.toInt(); canvas.drawRoundRect(RectF(-r * 0.54f, -r * 0.18f, -r * 0.08f, r * 0.26f), r * 0.08f, r * 0.08f, p)
                p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(RectF(r * 0.08f, -r * 0.18f, r * 0.54f, r * 0.26f), r * 0.08f, r * 0.08f, p)
                drawSlash(canvas, r)
            }
            BrtaAssetId.SIGN_NO_LEFT_TURN -> drawNoTurn(canvas, r, left = true)
            BrtaAssetId.SIGN_NO_RIGHT_TURN -> drawNoTurn(canvas, r, left = false)
            BrtaAssetId.SIGN_AHEAD_ONLY -> {
                p.color = 0xFF1D4ED8.toInt(); canvas.drawCircle(0f, 0f, r * 0.88f, p)
                s.color = Color.WHITE; s.strokeWidth = r * 0.20f
                canvas.drawLine(0f, r * 0.52f, 0f, -r * 0.44f, s)
                canvas.drawLine(-r * 0.32f, -r * 0.12f, 0f, -r * 0.48f, s)
                canvas.drawLine(r * 0.32f, -r * 0.12f, 0f, -r * 0.48f, s)
            }
            else -> return false
        }
        return true
    }

    private fun drawOctagon(canvas: Canvas, r: Float, fill: Int, rim: Int) {
        path.reset()
        for (i in 0 until 8) {
            val a = (22.5 + i * 45.0) * PI / 180.0
            val x = (cos(a) * r).toFloat()
            val y = (sin(a) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        p.color = fill; canvas.drawPath(path, p)
        s.color = rim; s.strokeWidth = r * 0.10f; canvas.drawPath(path, s)
    }

    private fun drawRedRingBase(canvas: Canvas, r: Float) {
        p.color = Color.WHITE; canvas.drawCircle(0f, 0f, r * 0.86f, p)
        s.color = 0xFFDC2626.toInt(); s.strokeWidth = r * 0.22f; canvas.drawCircle(0f, 0f, r * 0.80f, s)
    }

    private fun drawSlash(canvas: Canvas, r: Float) {
        s.color = 0xFFDC2626.toInt(); s.strokeWidth = r * 0.18f
        canvas.drawLine(-r * 0.56f, -r * 0.56f, r * 0.56f, r * 0.56f, s)
    }

    private fun drawSpeedLimit(canvas: Canvas, r: Float, num: String) {
        drawRedRingBase(canvas, r)
        p.color = 0xFF0F172A.toInt(); p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER; p.textSize = r * 0.82f
        canvas.drawText(num, 0f, p.textSize * 0.34f, p)
    }

    private fun drawNoTurn(canvas: Canvas, r: Float, left: Boolean) {
        drawRedRingBase(canvas, r)
        val dir = if (left) -1f else 1f
        s.color = 0xFF0F172A.toInt(); s.strokeWidth = r * 0.16f
        path.reset(); path.moveTo(-dir * r * 0.14f, r * 0.44f); path.lineTo(-dir * r * 0.14f, -r * 0.18f); path.lineTo(dir * r * 0.42f, -r * 0.18f)
        canvas.drawPath(path, s)
        drawSlash(canvas, r)
    }
}
