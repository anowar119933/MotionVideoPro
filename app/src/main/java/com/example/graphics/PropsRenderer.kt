package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.example.data.PropsCatalog
import com.example.data.PropsCatalog.PropItem
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Section 8: High-detail bold-ink 3D-feel animated Props Renderer.
 * Draws any prop from [PropsCatalog] either anchored directly onto a character's
 * hand/head/shoulder/back/waist/neck/eyes/ground OR standalone inside the Props Browser preview.
 */
object PropsRenderer {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0xFF141824.toInt()
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private val rect = RectF()

    fun drawProp(
        canvas: Canvas,
        prop: PropItem,
        cx: Float,
        cy: Float,
        size: Float,
        t: Float = 0f
    ) {
        val s = size.coerceAtLeast(16f)
        ink.strokeWidth = (s * 0.055f).coerceIn(1.2f, 3.6f)
        canvas.save()
        canvas.translate(cx, cy)

        when (prop.key) {
            // === ক) দৈনন্দিন ও ব্যক্তিগত ===
            "smartphone" -> {
                drawBox(canvas, -s * 0.24f, -s * 0.42f, s * 0.24f, s * 0.42f, s * 0.08f, 0xFF1E293B.toInt())
                drawBox(canvas, -s * 0.19f, -s * 0.34f, s * 0.19f, s * 0.32f, s * 0.04f, 0xFF38BDF8.toInt())
                p.color = 0xAAFFFFFF.toInt()
                canvas.drawLine(-s * 0.12f, -s * 0.20f, s * 0.12f, -s * 0.20f, p.apply { strokeWidth = 2f })
                canvas.drawRoundRect(RectF(-s * 0.08f, -s * 0.31f, s * 0.08f, -s * 0.26f), 4f, 4f, p.apply { color = 0xFF0F172A.toInt() })
            }
            "button_phone" -> {
                drawBox(canvas, -s * 0.20f, -s * 0.40f, s * 0.20f, s * 0.40f, s * 0.07f, 0xFF334155.toInt())
                drawBox(canvas, -s * 0.14f, -s * 0.32f, s * 0.14f, -s * 0.04f, 3f, 0xFF86EFAC.toInt())
                p.color = 0xFFE2E8F0.toInt()
                for (r in 0..2) for (c in 0..2) {
                    canvas.drawCircle(-s * 0.08f + c * s * 0.08f, s * 0.08f + r * s * 0.10f, s * 0.025f, p)
                }
            }
            "headphones" -> {
                sp.color = 0xFF0F172A.toInt(); sp.strokeWidth = s * 0.09f
                canvas.drawArc(RectF(-s * 0.42f, -s * 0.38f, s * 0.42f, s * 0.34f), 190f, 160f, false, sp)
                drawBox(canvas, -s * 0.48f, -s * 0.12f, -s * 0.28f, s * 0.24f, s * 0.08f, 0xFFF43F5E.toInt())
                drawBox(canvas, s * 0.28f, -s * 0.12f, s * 0.48f, s * 0.24f, s * 0.08f, 0xFFF43F5E.toInt())
            }
            "wallet", "ladies_purse" -> {
                drawBox(canvas, -s * 0.38f, -s * 0.24f, s * 0.38f, s * 0.26f, s * 0.08f, prop.primaryHex)
                drawBox(canvas, s * 0.06f, -s * 0.08f, s * 0.40f, s * 0.10f, s * 0.04f, prop.accentHex)
                p.color = 0xFFFACC15.toInt()
                canvas.drawCircle(s * 0.22f, s * 0.01f, s * 0.045f, p)
            }
            "vanity_bag", "side_bag" -> {
                sp.color = prop.primaryHex; sp.strokeWidth = s * 0.06f
                canvas.drawArc(RectF(-s * 0.22f, -s * 0.42f, s * 0.22f, -s * 0.02f), 180f, 180f, false, sp)
                drawBox(canvas, -s * 0.36f, -s * 0.12f, s * 0.36f, s * 0.32f, s * 0.09f, prop.primaryHex)
                p.color = prop.accentHex
                canvas.drawCircle(0f, s * 0.04f, s * 0.055f, p)
            }
            "umbrella_open" -> {
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.07f
                canvas.drawLine(0f, -s * 0.12f, 0f, s * 0.46f, sp)
                canvas.drawArc(RectF(-s * 0.12f, s * 0.36f, s * 0.04f, s * 0.50f), 0f, 180f, false, sp)
                path.reset()
                path.moveTo(-s * 0.52f, 0f)
                path.quadTo(0f, -s * 0.62f, s * 0.52f, 0f)
                path.quadTo(s * 0.26f, -s * 0.10f, 0f, 0f)
                path.quadTo(-s * 0.26f, -s * 0.10f, -s * 0.52f, 0f)
                path.close()
                p.color = prop.primaryHex; canvas.drawPath(path, p); canvas.drawPath(path, ink)
            }
            "umbrella_closed" -> {
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.07f
                canvas.drawLine(-s * 0.12f, s * 0.36f, s * 0.24f, -s * 0.42f, sp)
                path.reset()
                path.moveTo(s * 0.24f, -s * 0.42f)
                path.lineTo(-s * 0.10f, s * 0.24f)
                path.lineTo(s * 0.02f, s * 0.28f)
                path.close()
                p.color = prop.primaryHex; canvas.drawPath(path, p); canvas.drawPath(path, ink)
            }
            "hand_fan" -> {
                canvas.rotate(sin(t * 7f) * 18f)
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.07f
                canvas.drawLine(0f, s * 0.06f, 0f, s * 0.44f, sp)
                drawBox(canvas, -s * 0.34f, -s * 0.38f, s * 0.34f, s * 0.12f, s * 0.08f, prop.primaryHex)
                strokeDiag(canvas, -s * 0.26f, -s * 0.30f, s * 0.26f, s * 0.04f, prop.accentHex, s * 0.03f)
                strokeDiag(canvas, s * 0.26f, -s * 0.30f, -s * 0.26f, s * 0.04f, prop.accentHex, s * 0.03f)
            }
            "glasses", "sunglasses" -> {
                val lensColor = if (prop.key == "sunglasses") 0xFF0F172A.toInt() else 0x88BAE6FD.toInt()
                p.color = lensColor
                canvas.drawRoundRect(RectF(-s * 0.42f, -s * 0.14f, -s * 0.06f, s * 0.14f), 6f, 6f, p)
                canvas.drawRoundRect(RectF(s * 0.06f, -s * 0.14f, s * 0.42f, s * 0.14f), 6f, 6f, p)
                ink.strokeWidth = (s * 0.06f).coerceIn(1.5f, 3.5f)
                canvas.drawRoundRect(RectF(-s * 0.42f, -s * 0.14f, -s * 0.06f, s * 0.14f), 6f, 6f, ink)
                canvas.drawRoundRect(RectF(s * 0.06f, -s * 0.14f, s * 0.42f, s * 0.14f), 6f, 6f, ink)
                canvas.drawLine(-s * 0.06f, 0f, s * 0.06f, 0f, ink)
            }
            "wristwatch" -> {
                drawBox(canvas, -s * 0.12f, -s * 0.44f, s * 0.12f, s * 0.44f, 4f, prop.primaryHex)
                p.color = prop.accentHex; canvas.drawCircle(0f, 0f, s * 0.24f, p); canvas.drawCircle(0f, 0f, s * 0.24f, ink)
                p.color = Color.WHITE; canvas.drawCircle(0f, 0f, s * 0.18f, p)
                sp.color = 0xFF0F172A.toInt(); sp.strokeWidth = s * 0.03f
                canvas.drawLine(0f, 0f, 0f, -s * 0.11f, sp)
                canvas.drawLine(0f, 0f, s * 0.09f, s * 0.04f, sp)
            }
            "water_bottle" -> {
                drawBox(canvas, -s * 0.16f, -s * 0.28f, s * 0.16f, s * 0.40f, s * 0.08f, 0xFF7DD3FC.toInt())
                drawBox(canvas, -s * 0.09f, -s * 0.42f, s * 0.09f, -s * 0.28f, 3f, 0xFF0284C7.toInt())
                drawBox(canvas, -s * 0.16f, -s * 0.02f, s * 0.16f, s * 0.18f, 2f, 0xFF0284C7.toInt())
            }
            "tea_cup" -> {
                sp.color = 0xFFF8FAFC.toInt(); sp.strokeWidth = s * 0.06f
                canvas.drawArc(RectF(s * 0.12f, -s * 0.14f, s * 0.38f, s * 0.14f), -90f, 180f, false, sp)
                drawBox(canvas, -s * 0.26f, -s * 0.18f, s * 0.22f, s * 0.24f, s * 0.07f, 0xFFF8FAFC.toInt())
                p.color = 0xFF92400E.toInt()
                canvas.drawOval(RectF(-s * 0.22f, -s * 0.20f, s * 0.18f, -s * 0.10f), p)
                drawSteam(canvas, 0f, -s * 0.24f, s, t)
            }
            "tea_flask" -> {
                drawBox(canvas, -s * 0.17f, -s * 0.34f, s * 0.17f, s * 0.40f, s * 0.07f, prop.primaryHex)
                drawBox(canvas, -s * 0.14f, -s * 0.46f, s * 0.14f, -s * 0.32f, 4f, prop.accentHex)
                sp.color = prop.accentHex; sp.strokeWidth = s * 0.055f
                canvas.drawArc(RectF(s * 0.14f, -s * 0.18f, s * 0.36f, s * 0.20f), -90f, 180f, false, sp)
            }
            "tiffin_box" -> {
                sp.color = 0xFF334155.toInt(); sp.strokeWidth = s * 0.05f
                canvas.drawLine(-s * 0.24f, -s * 0.34f, -s * 0.24f, s * 0.30f, sp)
                canvas.drawLine(s * 0.24f, -s * 0.34f, s * 0.24f, s * 0.30f, sp)
                for (i in 0..2) {
                    val ty = -s * 0.26f + i * s * 0.20f
                    drawBox(canvas, -s * 0.22f, ty, s * 0.22f, ty + s * 0.18f, 4f, if (i == 1) 0xFFE2E8F0.toInt() else 0xFFCBD5E1.toInt())
                }
            }
            "cigarette" -> {
                drawBox(canvas, -s * 0.38f, -s * 0.06f, s * 0.28f, s * 0.06f, 2f, Color.WHITE)
                drawBox(canvas, -s * 0.38f, -s * 0.06f, -s * 0.14f, s * 0.06f, 2f, 0xFFD97706.toInt())
                p.color = 0xFFEA580C.toInt(); canvas.drawCircle(s * 0.30f, 0f, s * 0.065f, p)
                drawSteam(canvas, s * 0.32f, -s * 0.08f, s * 0.9f, t)
            }
            "matchbox" -> {
                drawBox(canvas, -s * 0.30f, -s * 0.20f, s * 0.30f, s * 0.20f, 4f, 0xFFDC2626.toInt())
                drawBox(canvas, -s * 0.20f, -s * 0.12f, s * 0.20f, s * 0.12f, 3f, 0xFFFDE047.toInt())
            }
            "pan_bata" -> {
                drawBox(canvas, -s * 0.36f, -s * 0.16f, s * 0.36f, s * 0.22f, s * 0.08f, 0xFFB45309.toInt())
                p.color = 0xFF16A34A.toInt()
                canvas.drawOval(RectF(-s * 0.24f, -s * 0.28f, s * 0.06f, -s * 0.06f), p)
                canvas.drawOval(RectF(-s * 0.04f, -s * 0.28f, s * 0.24f, -s * 0.06f), p)
            }
            "walking_stick" -> {
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.08f
                canvas.drawLine(0f, -s * 0.36f, 0f, s * 0.48f, sp)
                canvas.drawArc(RectF(-s * 0.20f, -s * 0.48f, 0f, -s * 0.24f), 180f, 180f, false, sp)
            }

            // === খ) বাজার ও সংসার ===
            "bazaar_bag" -> {
                sp.color = 0xFF16A34A.toInt(); sp.strokeWidth = s * 0.06f
                canvas.drawArc(RectF(-s * 0.18f, -s * 0.44f, s * 0.18f, -s * 0.12f), 180f, 180f, false, sp)
                // Peeking veggies
                p.color = 0xFF22C55E.toInt(); canvas.drawCircle(-s * 0.16f, -s * 0.16f, s * 0.13f, p)
                p.color = 0xFFEF4444.toInt(); canvas.drawCircle(s * 0.12f, -s * 0.15f, s * 0.11f, p)
                p.color = 0xFFF97316.toInt(); canvas.drawCircle(0f, -s * 0.20f, s * 0.10f, p)
                drawBox(canvas, -s * 0.36f, -s * 0.12f, s * 0.36f, s * 0.38f, s * 0.08f, 0xFF15803D.toInt())
                p.color = 0xFFFDE047.toInt(); canvas.drawRect(-s * 0.34f, s * 0.08f, s * 0.34f, s * 0.16f, p)
            }
            "bamboo_basket" -> {
                path.reset()
                path.moveTo(-s * 0.46f, -s * 0.08f); path.lineTo(s * 0.46f, -s * 0.08f)
                path.lineTo(s * 0.30f, s * 0.34f); path.lineTo(-s * 0.30f, s * 0.34f); path.close()
                p.color = 0xFFD97706.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
                strokeDiag(canvas, -s * 0.26f, -s * 0.04f, -s * 0.12f, s * 0.30f, 0xFF78350F.toInt(), s * 0.03f)
                strokeDiag(canvas, 0f, -s * 0.04f, 0f, s * 0.30f, 0xFF78350F.toInt(), s * 0.03f)
                strokeDiag(canvas, s * 0.26f, -s * 0.04f, s * 0.12f, s * 0.30f, 0xFF78350F.toInt(), s * 0.03f)
                p.color = 0xFF22C55E.toInt(); canvas.drawOval(RectF(-s * 0.34f, -s * 0.22f, s * 0.34f, -s * 0.04f), p)
            }
            "clay_pitcher" -> {
                p.color = 0xFFC2410C.toInt()
                canvas.drawCircle(0f, s * 0.08f, s * 0.32f, p); canvas.drawCircle(0f, s * 0.08f, s * 0.32f, ink)
                drawBox(canvas, -s * 0.14f, -s * 0.34f, s * 0.14f, -s * 0.16f, 4f, 0xFF9A3412.toInt())
                p.color = 0xFFEA580C.toInt(); canvas.drawOval(RectF(-s * 0.20f, -s * 0.38f, s * 0.20f, -s * 0.28f), p); canvas.drawOval(RectF(-s * 0.20f, -s * 0.38f, s * 0.20f, -s * 0.28f), ink)
                p.color = 0x55FFFFFF; canvas.drawCircle(-s * 0.10f, 0f, s * 0.08f, p)
            }
            "food_plate" -> {
                p.color = Color.WHITE; canvas.drawOval(RectF(-s * 0.44f, -s * 0.18f, s * 0.44f, s * 0.22f), p); canvas.drawOval(RectF(-s * 0.44f, -s * 0.18f, s * 0.44f, s * 0.22f), ink)
                p.color = 0xFFFEF3C7.toInt(); canvas.drawOval(RectF(-s * 0.28f, -s * 0.26f, s * 0.28f, s * 0.06f), p)
                p.color = 0xFFEA580C.toInt(); canvas.drawCircle(s * 0.08f, -s * 0.10f, s * 0.10f, p)
                p.color = 0xFF16A34A.toInt(); canvas.drawCircle(-s * 0.10f, -s * 0.08f, s * 0.07f, p)
                drawSteam(canvas, 0f, -s * 0.30f, s * 0.8f, t)
            }
            "water_jug_glass" -> {
                drawBox(canvas, -s * 0.30f, -s * 0.24f, s * 0.08f, s * 0.36f, s * 0.08f, 0xFF7DD3FC.toInt())
                drawBox(canvas, s * 0.14f, -s * 0.04f, s * 0.36f, s * 0.36f, 4f, 0xFFBAE6FD.toInt())
            }
            "cooking_pot" -> {
                drawBox(canvas, -s * 0.38f, -s * 0.06f, s * 0.38f, s * 0.32f, s * 0.10f, 0xFF475569.toInt())
                p.color = 0xFFF97316.toInt(); canvas.drawOval(RectF(-s * 0.32f, -s * 0.12f, s * 0.32f, 0f), p)
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.06f
                canvas.drawLine(s * 0.08f, -s * 0.08f, s * 0.30f, -s * 0.42f, sp)
                drawSteam(canvas, -s * 0.06f, -s * 0.18f, s, t)
            }
            "broom" -> {
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.07f
                canvas.drawLine(-s * 0.20f, -s * 0.44f, s * 0.10f, s * 0.08f, sp)
                path.reset()
                path.moveTo(s * 0.02f, s * 0.02f); path.lineTo(s * 0.18f, -s * 0.06f)
                path.lineTo(s * 0.44f, s * 0.42f); path.lineTo(-s * 0.04f, s * 0.46f); path.close()
                p.color = 0xFFFDE047.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
            }
            "bucket_mug" -> {
                path.reset()
                path.moveTo(-s * 0.32f, -s * 0.14f); path.lineTo(s * 0.22f, -s * 0.14f)
                path.lineTo(s * 0.14f, s * 0.36f); path.lineTo(-s * 0.24f, s * 0.36f); path.close()
                p.color = 0xFF0284C7.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
                drawBox(canvas, s * 0.20f, s * 0.12f, s * 0.44f, s * 0.36f, 4f, 0xFFEC4899.toInt())
            }
            "bedding_bundle" -> {
                p.color = 0xFFEC4899.toInt(); canvas.drawOval(RectF(-s * 0.42f, -s * 0.22f, s * 0.42f, s * 0.30f), p); canvas.drawOval(RectF(-s * 0.42f, -s * 0.22f, s * 0.42f, s * 0.30f), ink)
                sp.color = 0xFFFDE047.toInt(); sp.strokeWidth = s * 0.06f
                canvas.drawLine(-s * 0.16f, -s * 0.22f, -s * 0.16f, s * 0.30f, sp)
                canvas.drawLine(s * 0.16f, -s * 0.22f, s * 0.16f, s * 0.30f, sp)
            }
            "gift_box", "sweet_packet" -> {
                drawBox(canvas, -s * 0.34f, -s * 0.20f, s * 0.34f, s * 0.34f, 6f, prop.primaryHex)
                p.color = prop.accentHex
                canvas.drawRect(-s * 0.06f, -s * 0.20f, s * 0.06f, s * 0.34f, p)
                canvas.drawRect(-s * 0.34f, s * 0.02f, s * 0.34f, s * 0.12f, p)
                canvas.drawCircle(-s * 0.10f, -s * 0.28f, s * 0.09f, p)
                canvas.drawCircle(s * 0.10f, -s * 0.28f, s * 0.09f, p)
            }
            "flower_bouquet" -> {
                path.reset()
                path.moveTo(-s * 0.22f, s * 0.04f); path.lineTo(s * 0.22f, s * 0.04f)
                path.lineTo(0f, s * 0.44f); path.close()
                p.color = 0xFF16A34A.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
                val cols = intArrayOf(0xFFF43F5E.toInt(), 0xFFFACC15.toInt(), 0xFFEC4899.toInt(), 0xFFFB7185.toInt())
                val xs = floatArrayOf(-s * 0.18f, 0f, s * 0.18f, 0f)
                val ys = floatArrayOf(-s * 0.12f, -s * 0.24f, -s * 0.12f, -s * 0.02f)
                for (i in 0..3) {
                    p.color = cols[i]; canvas.drawCircle(xs[i], ys[i], s * 0.13f, p); canvas.drawCircle(xs[i], ys[i], s * 0.13f, ink)
                }
            }

            // === গ) পড়াশোনা ও অফিস ===
            "school_bag", "delivery_bag" -> {
                drawBox(canvas, -s * 0.34f, -s * 0.32f, s * 0.34f, s * 0.36f, s * 0.10f, prop.primaryHex)
                drawBox(canvas, -s * 0.24f, -s * 0.06f, s * 0.24f, s * 0.26f, 6f, prop.accentHex)
                sp.color = 0xFF1E293B.toInt(); sp.strokeWidth = s * 0.055f
                canvas.drawArc(RectF(-s * 0.14f, -s * 0.44f, s * 0.14f, -s * 0.24f), 180f, 180f, false, sp)
            }
            "book_notebook" -> {
                drawBox(canvas, -s * 0.36f, -s * 0.28f, s * 0.36f, s * 0.28f, 5f, prop.primaryHex)
                drawBox(canvas, -s * 0.28f, -s * 0.22f, s * 0.28f, s * 0.22f, 3f, Color.WHITE)
                sp.color = 0xFF0284C7.toInt(); sp.strokeWidth = s * 0.04f
                canvas.drawLine(-s * 0.18f, -s * 0.08f, s * 0.18f, -s * 0.08f, sp)
                canvas.drawLine(-s * 0.18f, s * 0.06f, s * 0.12f, s * 0.06f, sp)
            }
            "office_files", "cheque_deed" -> {
                drawBox(canvas, -s * 0.36f, -s * 0.26f, s * 0.36f, s * 0.30f, 4f, prop.primaryHex)
                drawBox(canvas, -s * 0.28f, -s * 0.18f, s * 0.28f, s * 0.22f, 2f, prop.accentHex)
                p.color = 0xFFDC2626.toInt(); canvas.drawCircle(s * 0.16f, s * 0.10f, s * 0.07f, p)
            }
            "laptop" -> {
                drawBox(canvas, -s * 0.36f, -s * 0.30f, s * 0.36f, s * 0.16f, 4f, 0xFF1E293B.toInt())
                drawBox(canvas, -s * 0.30f, -s * 0.24f, s * 0.30f, s * 0.10f, 2f, 0xFF38BDF8.toInt())
                drawBox(canvas, -s * 0.44f, s * 0.16f, s * 0.44f, s * 0.26f, 3f, 0xFF64748B.toInt())
            }
            "tablet" -> {
                drawBox(canvas, -s * 0.32f, -s * 0.40f, s * 0.32f, s * 0.40f, 8f, 0xFF1E293B.toInt())
                drawBox(canvas, -s * 0.26f, -s * 0.32f, s * 0.26f, s * 0.30f, 4f, 0xFFA78BFA.toInt())
            }
            "briefcase" -> {
                sp.color = 0xFF451A03.toInt(); sp.strokeWidth = s * 0.06f
                canvas.drawArc(RectF(-s * 0.14f, -s * 0.36f, s * 0.14f, -s * 0.14f), 180f, 180f, false, sp)
                drawBox(canvas, -s * 0.40f, -s * 0.18f, s * 0.40f, s * 0.32f, 6f, prop.primaryHex)
                p.color = 0xFFFACC15.toInt(); canvas.drawRect(-s * 0.08f, -s * 0.04f, s * 0.08f, s * 0.06f, p)
            }
            "newspaper", "letter_envelope" -> {
                drawBox(canvas, -s * 0.40f, -s * 0.26f, s * 0.40f, s * 0.26f, 4f, prop.primaryHex)
                if (prop.key == "letter_envelope") {
                    strokeDiag(canvas, -s * 0.38f, -s * 0.24f, 0f, s * 0.06f, prop.accentHex, s * 0.04f)
                    strokeDiag(canvas, s * 0.38f, -s * 0.24f, 0f, s * 0.06f, prop.accentHex, s * 0.04f)
                } else {
                    p.color = 0xFF0F172A.toInt(); canvas.drawRect(-s * 0.32f, -s * 0.18f, s * 0.32f, -s * 0.04f, p)
                    p.color = 0xFF64748B.toInt(); canvas.drawRect(-s * 0.32f, s * 0.04f, s * 0.02f, s * 0.18f, p)
                    canvas.drawRect(s * 0.08f, s * 0.04f, s * 0.32f, s * 0.18f, p)
                }
            }
            "money_bundle" -> {
                BangladeshTakaNotesRenderer.drawMiniNoteInHand(canvas, 0f, 0f, s * 0.96f, 1000, t)
            }

            // === ঘ) পেশাগত যন্ত্রপাতি ===
            "stethoscope" -> {
                sp.color = 0xFF0F172A.toInt(); sp.strokeWidth = s * 0.07f
                canvas.drawArc(RectF(-s * 0.28f, -s * 0.36f, s * 0.28f, s * 0.18f), 0f, 180f, false, sp)
                canvas.drawLine(0f, s * 0.18f, 0f, s * 0.32f, sp)
                p.color = 0xFFCBD5E1.toInt(); canvas.drawCircle(0f, s * 0.34f, s * 0.12f, p); canvas.drawCircle(0f, s * 0.34f, s * 0.12f, ink)
            }
            "prescription_pad" -> {
                drawBox(canvas, -s * 0.28f, -s * 0.36f, s * 0.28f, s * 0.36f, 4f, Color.WHITE)
                drawBox(canvas, -s * 0.28f, -s * 0.36f, s * 0.28f, -s * 0.18f, 4f, 0xFF0284C7.toInt())
                sp.color = 0xFF0F172A.toInt(); sp.strokeWidth = s * 0.035f
                canvas.drawLine(-s * 0.16f, 0f, s * 0.16f, 0f, sp)
                canvas.drawLine(-s * 0.16f, s * 0.14f, s * 0.10f, s * 0.14f, sp)
            }
            "syringe" -> {
                canvas.rotate(-35f)
                drawBox(canvas, -s * 0.32f, -s * 0.10f, s * 0.16f, s * 0.10f, 3f, 0xFFE0F2FE.toInt())
                p.color = 0xFFEF4444.toInt(); canvas.drawRect(-s * 0.10f, -s * 0.08f, s * 0.14f, s * 0.08f, p)
                sp.color = 0xFF64748B.toInt(); sp.strokeWidth = s * 0.04f
                canvas.drawLine(s * 0.16f, 0f, s * 0.44f, 0f, sp)
                canvas.drawLine(-s * 0.46f, 0f, -s * 0.32f, 0f, sp)
            }
            "first_aid" -> {
                drawBox(canvas, -s * 0.38f, -s * 0.24f, s * 0.38f, s * 0.32f, 6f, Color.WHITE)
                p.color = 0xFFDC2626.toInt()
                canvas.drawRect(-s * 0.07f, -s * 0.12f, s * 0.07f, s * 0.20f, p)
                canvas.drawRect(-s * 0.16f, -s * 0.03f, s * 0.16f, s * 0.11f, p)
            }
            "tv_mic" -> {
                sp.color = 0xFF334155.toInt(); sp.strokeWidth = s * 0.09f
                canvas.drawLine(-s * 0.10f, s * 0.42f, s * 0.08f, -s * 0.04f, sp)
                drawBox(canvas, -s * 0.04f, -s * 0.06f, s * 0.22f, s * 0.14f, 4f, 0xFFEF4444.toInt())
                p.color = 0xFF0F172A.toInt(); canvas.drawCircle(s * 0.16f, -s * 0.20f, s * 0.16f, p); canvas.drawCircle(s * 0.16f, -s * 0.20f, s * 0.16f, ink)
            }
            "video_camera" -> {
                drawBox(canvas, -s * 0.36f, -s * 0.18f, s * 0.18f, s * 0.22f, 6f, 0xFF0F172A.toInt())
                path.reset()
                path.moveTo(s * 0.18f, -s * 0.08f); path.lineTo(s * 0.46f, -s * 0.22f)
                path.lineTo(s * 0.46f, s * 0.22f); path.lineTo(s * 0.18f, s * 0.10f); path.close()
                p.color = 0xFF334155.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
                val blink = sin(t * 7f) > 0f
                p.color = if (blink) 0xFFEF4444.toInt() else 0xFF7F1D1D.toInt()
                canvas.drawCircle(-s * 0.20f, -s * 0.04f, s * 0.065f, p)
            }
            "spade", "boat_oar", "plough" -> {
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.08f
                canvas.drawLine(-s * 0.24f, -s * 0.44f, s * 0.12f, s * 0.28f, sp)
                drawBox(canvas, -s * 0.04f, s * 0.14f, s * 0.38f, s * 0.40f, 6f, if (prop.key == "spade") 0xFF64748B.toInt() else 0xFFB45309.toInt())
            }
            "sickle" -> {
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.08f
                canvas.drawLine(-s * 0.22f, s * 0.36f, -s * 0.04f, s * 0.06f, sp)
                sp.color = 0xFFCBD5E1.toInt(); sp.strokeWidth = s * 0.09f
                canvas.drawArc(RectF(-s * 0.18f, -s * 0.38f, s * 0.36f, s * 0.14f), -120f, 200f, false, sp)
            }
            "paddy_bundle" -> {
                p.color = 0xFFEAB308.toInt(); canvas.drawOval(RectF(-s * 0.34f, -s * 0.24f, s * 0.34f, s * 0.24f), p); canvas.drawOval(RectF(-s * 0.34f, -s * 0.24f, s * 0.34f, s * 0.24f), ink)
                sp.color = 0xFF15803D.toInt(); sp.strokeWidth = s * 0.08f
                canvas.drawLine(0f, -s * 0.24f, 0f, s * 0.24f, sp)
            }
            "mathal_hat" -> {
                path.reset()
                path.moveTo(-s * 0.50f, s * 0.14f); path.lineTo(0f, -s * 0.34f); path.lineTo(s * 0.50f, s * 0.14f); path.close()
                p.color = 0xFFD97706.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
                strokeDiag(canvas, -s * 0.26f, -s * 0.02f, s * 0.26f, -s * 0.02f, 0xFFFEF3C7.toInt(), s * 0.04f)
            }
            "gamcha" -> {
                drawBox(canvas, -s * 0.34f, -s * 0.18f, s * 0.34f, s * 0.18f, 4f, 0xFFDC2626.toInt())
                p.color = 0xFFFDE047.toInt()
                canvas.drawRect(-s * 0.34f, -s * 0.04f, s * 0.34f, s * 0.04f, p)
                canvas.drawRect(-s * 0.06f, -s * 0.18f, s * 0.06f, s * 0.18f, p)
            }
            "hammer" -> {
                sp.color = 0xFF92400E.toInt(); sp.strokeWidth = s * 0.09f
                canvas.drawLine(-s * 0.18f, s * 0.42f, s * 0.10f, -s * 0.16f, sp)
                drawBox(canvas, -s * 0.16f, -s * 0.38f, s * 0.36f, -s * 0.12f, 4f, 0xFF475569.toInt())
            }
            "saw_wrench" -> {
                strokeDiag(canvas, -s * 0.34f, s * 0.34f, s * 0.30f, -s * 0.30f, 0xFF64748B.toInt(), s * 0.14f)
                p.color = 0xFFEA580C.toInt(); canvas.drawCircle(-s * 0.26f, s * 0.26f, s * 0.12f, p)
            }
            "brick_cement" -> {
                drawBox(canvas, -s * 0.38f, -s * 0.20f, s * 0.38f, s * 0.24f, 4f, prop.primaryHex)
                sp.color = 0xFFFFFFFF.toInt(); sp.strokeWidth = s * 0.03f
                canvas.drawLine(-s * 0.20f, 0f, s * 0.20f, 0f, sp)
            }
            "fishing_net" -> {
                sp.color = 0xFF0E7490.toInt(); sp.strokeWidth = s * 0.04f
                for (i in -2..2) {
                    canvas.drawLine(-s * 0.32f + i * s * 0.12f, -s * 0.30f, s * 0.20f + i * s * 0.08f, s * 0.30f, sp)
                    canvas.drawLine(-s * 0.36f, i * s * 0.12f, s * 0.36f, i * s * 0.12f, sp)
                }
            }
            "weighing_scale" -> {
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.06f
                canvas.drawLine(0f, -s * 0.36f, 0f, s * 0.18f, sp)
                canvas.drawLine(-s * 0.38f, -s * 0.24f, s * 0.38f, -s * 0.24f, sp)
                val tilt = sin(t * 2.8f) * s * 0.06f
                drawBox(canvas, -s * 0.46f, s * 0.04f + tilt, -s * 0.20f, s * 0.16f + tilt, 5f, 0xFFFACC15.toInt())
                drawBox(canvas, s * 0.20f, s * 0.04f - tilt, s * 0.46f, s * 0.16f - tilt, 5f, 0xFFFACC15.toInt())
            }
            "van_cart" -> {
                drawBox(canvas, -s * 0.46f, -s * 0.06f, s * 0.42f, s * 0.16f, 4f, 0xFF0F766E.toInt())
                p.color = 0xFF1E293B.toInt()
                canvas.drawCircle(-s * 0.26f, s * 0.28f, s * 0.16f, p)
                canvas.drawCircle(s * 0.24f, s * 0.28f, s * 0.16f, p)
                p.color = 0xFF22C55E.toInt(); canvas.drawCircle(-s * 0.12f, -s * 0.16f, s * 0.14f, p)
                p.color = 0xFFF97316.toInt(); canvas.drawCircle(s * 0.16f, -s * 0.14f, s * 0.12f, p)
            }

            // === ঙ) রাজনৈতিক ও ইভেন্ট ===
            "megaphone" -> {
                path.reset()
                path.moveTo(-s * 0.28f, -s * 0.08f); path.lineTo(s * 0.34f, -s * 0.34f)
                path.lineTo(s * 0.34f, s * 0.26f); path.lineTo(-s * 0.28f, s * 0.08f); path.close()
                p.color = 0xFFEF4444.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
                drawBox(canvas, -s * 0.22f, s * 0.08f, -s * 0.08f, s * 0.36f, 3f, 0xFF1E293B.toInt())
                sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = s * 0.04f
                val wv = 0.7f + 0.3f * sin(t * 9f)
                canvas.drawArc(RectF(s * 0.34f, -s * 0.24f * wv, s * 0.56f, s * 0.18f * wv), -50f, 100f, false, sp)
            }
            "stand_mic" -> {
                sp.color = 0xFF1E293B.toInt(); sp.strokeWidth = s * 0.06f
                canvas.drawLine(0f, -s * 0.24f, 0f, s * 0.44f, sp)
                canvas.drawLine(-s * 0.24f, s * 0.44f, s * 0.24f, s * 0.44f, sp)
                p.color = 0xFFFACC15.toInt(); canvas.drawCircle(0f, -s * 0.30f, s * 0.12f, p); canvas.drawCircle(0f, -s * 0.30f, s * 0.12f, ink)
            }
            "banner_placard" -> {
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.06f
                canvas.drawLine(0f, -s * 0.02f, 0f, s * 0.44f, sp)
                drawBox(canvas, -s * 0.44f, -s * 0.38f, s * 0.44f, s * 0.04f, 4f, 0xFFDC2626.toInt())
                p.color = 0xFFFDE047.toInt(); canvas.drawRect(-s * 0.34f, -s * 0.22f, s * 0.34f, -s * 0.12f, p)
            }
            "party_flag" -> {
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.06f
                canvas.drawLine(-s * 0.30f, -s * 0.42f, -s * 0.30f, s * 0.44f, sp)
                val wave = sin(t * 6f) * s * 0.06f
                path.reset()
                path.moveTo(-s * 0.28f, -s * 0.38f)
                path.quadTo(0f, -s * 0.44f + wave, s * 0.38f, -s * 0.34f - wave)
                path.lineTo(s * 0.38f, s * 0.08f - wave)
                path.quadTo(0f, s * 0.14f + wave, -s * 0.28f, s * 0.08f); path.close()
                p.color = 0xFF006A4E.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
                p.color = 0xFFF42A41.toInt(); canvas.drawCircle(s * 0.02f, -s * 0.14f + wave * 0.3f, s * 0.12f, p)
            }
            "flower_garland" -> {
                sp.color = 0xFFF97316.toInt(); sp.strokeWidth = s * 0.12f
                canvas.drawArc(RectF(-s * 0.34f, -s * 0.26f, s * 0.34f, s * 0.34f), 0f, 360f, false, sp)
                sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = s * 0.05f
                canvas.drawArc(RectF(-s * 0.34f, -s * 0.26f, s * 0.34f, s * 0.34f), 0f, 360f, false, sp)
            }
            "dhol_tabla" -> {
                drawBox(canvas, -s * 0.38f, -s * 0.20f, s * 0.38f, s * 0.22f, s * 0.12f, 0xFF92400E.toInt())
                p.color = 0xFFFDE68A.toInt()
                canvas.drawOval(RectF(-s * 0.44f, -s * 0.20f, -s * 0.28f, s * 0.22f), p)
                canvas.drawOval(RectF(s * 0.28f, -s * 0.20f, s * 0.44f, s * 0.22f), p)
            }
            "ektara_guitar" -> {
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = s * 0.07f
                canvas.drawLine(0f, -s * 0.44f, 0f, s * 0.12f, sp)
                p.color = 0xFFB45309.toInt(); canvas.drawCircle(0f, s * 0.22f, s * 0.22f, p); canvas.drawCircle(0f, s * 0.22f, s * 0.22f, ink)
                p.color = 0xFFFDE047.toInt(); canvas.drawCircle(0f, s * 0.22f, s * 0.09f, p)
            }
            "cricket_bat" -> {
                canvas.rotate(-22f)
                drawBox(canvas, -s * 0.06f, -s * 0.44f, s * 0.06f, -s * 0.14f, 3f, 0xFF1E293B.toInt())
                drawBox(canvas, -s * 0.13f, -s * 0.16f, s * 0.13f, s * 0.40f, 5f, 0xFFD97706.toInt())
                p.color = 0xFFDC2626.toInt(); canvas.drawCircle(s * 0.26f, s * 0.22f, s * 0.11f, p); canvas.drawCircle(s * 0.26f, s * 0.22f, s * 0.11f, ink)
            }
            "football" -> {
                p.color = Color.WHITE; canvas.drawCircle(0f, 0f, s * 0.34f, p); canvas.drawCircle(0f, 0f, s * 0.34f, ink)
                p.color = 0xFF0F172A.toInt(); canvas.drawCircle(0f, 0f, s * 0.12f, p)
            }

            // === চ) ধর্মীয় ===
            "tasbih" -> {
                for (i in 0 until 10) {
                    val ang = (i / 10f) * Math.PI * 2.0
                    val bx = (cos(ang) * s * 0.28f).toFloat()
                    val by = (sin(ang) * s * 0.28f).toFloat()
                    p.color = if (i == 0) 0xFFFDE047.toInt() else 0xFF15803D.toInt()
                    canvas.drawCircle(bx, by, s * 0.075f, p); canvas.drawCircle(bx, by, s * 0.075f, ink)
                }
            }
            "prayer_mat" -> {
                drawBox(canvas, -s * 0.40f, -s * 0.28f, s * 0.40f, s * 0.30f, 4f, 0xFF047857.toInt())
                sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = s * 0.04f
                canvas.drawRoundRect(RectF(-s * 0.28f, -s * 0.18f, s * 0.28f, s * 0.20f), 8f, 8f, sp)
            }
            "quran_kitab" -> {
                drawBox(canvas, -s * 0.36f, -s * 0.28f, s * 0.36f, s * 0.28f, 5f, 0xFF065F46.toInt())
                sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = s * 0.045f
                canvas.drawRect(-s * 0.24f, -s * 0.18f, s * 0.24f, s * 0.18f, sp)
                canvas.drawCircle(0f, 0f, s * 0.09f, sp)
            }
            "attar_miswak" -> {
                drawBox(canvas, -s * 0.16f, -s * 0.18f, s * 0.16f, s * 0.32f, 6f, 0xFFF59E0B.toInt())
                drawBox(canvas, -s * 0.08f, -s * 0.34f, s * 0.08f, -s * 0.16f, 3f, 0xFFFEF3C7.toInt())
            }
            "puja_plate" -> {
                p.color = 0xFFF59E0B.toInt(); canvas.drawOval(RectF(-s * 0.42f, -s * 0.14f, s * 0.42f, s * 0.24f), p); canvas.drawOval(RectF(-s * 0.42f, -s * 0.14f, s * 0.42f, s * 0.24f), ink)
                val fl = 0.85f + 0.25f * sin(t * 10f)
                p.color = 0xFFEF4444.toInt(); canvas.drawOval(RectF(-s * 0.08f, -s * 0.30f * fl, s * 0.08f, 0f), p)
                p.color = 0xFFFDE047.toInt(); canvas.drawCircle(0f, -s * 0.10f, s * 0.06f, p)
            }

            // === ছ) মারপিট, পুলিশ ও অপরাধ ===
            "police_lathi", "bamboo_stick", "iron_rod" -> {
                canvas.rotate(-28f)
                drawBox(canvas, -s * 0.06f, -s * 0.46f, s * 0.06f, s * 0.46f, 4f, prop.primaryHex)
            }
            "rifle" -> {
                canvas.rotate(-18f)
                drawBox(canvas, -s * 0.46f, -s * 0.08f, s * 0.14f, s * 0.10f, 3f, 0xFF78350F.toInt())
                drawBox(canvas, 0f, -s * 0.06f, s * 0.48f, s * 0.04f, 2f, 0xFF1E293B.toInt())
            }
            "pistol" -> {
                drawBox(canvas, -s * 0.28f, -s * 0.12f, s * 0.32f, s * 0.04f, 3f, 0xFF0F172A.toInt())
                drawBox(canvas, -s * 0.28f, 0f, -s * 0.10f, s * 0.30f, 4f, 0xFF334155.toInt())
            }
            "walkie_talkie" -> {
                sp.color = 0xFF0F172A.toInt(); sp.strokeWidth = s * 0.05f
                canvas.drawLine(s * 0.10f, -s * 0.44f, s * 0.10f, -s * 0.18f, sp)
                drawBox(canvas, -s * 0.18f, -s * 0.20f, s * 0.18f, s * 0.36f, 5f, 0xFF1E293B.toInt())
                p.color = 0xFF22C55E.toInt(); canvas.drawCircle(0f, -s * 0.08f, s * 0.045f, p)
            }
            "handcuffs" -> {
                sp.color = 0xFF94A3B8.toInt(); sp.strokeWidth = s * 0.08f
                canvas.drawCircle(-s * 0.24f, 0f, s * 0.17f, sp)
                canvas.drawCircle(s * 0.24f, 0f, s * 0.17f, sp)
                canvas.drawLine(-s * 0.08f, 0f, s * 0.08f, 0f, sp)
            }
            "wooden_chair_prop" -> {
                drawBox(canvas, -s * 0.26f, -s * 0.34f, -s * 0.16f, s * 0.36f, 3f, 0xFF78350F.toInt())
                drawBox(canvas, -s * 0.26f, 0f, s * 0.28f, s * 0.10f, 3f, 0xFFD97706.toInt())
                drawBox(canvas, s * 0.18f, s * 0.08f, s * 0.28f, s * 0.36f, 3f, 0xFF78350F.toInt())
            }
            "da_boti" -> {
                drawBox(canvas, -s * 0.36f, s * 0.14f, s * 0.36f, s * 0.28f, 3f, 0xFF78350F.toInt())
                path.reset()
                path.moveTo(-s * 0.10f, s * 0.14f); path.quadTo(s * 0.24f, -s * 0.28f, s * 0.02f, -s * 0.38f)
                path.lineTo(-s * 0.14f, -s * 0.06f); path.close()
                p.color = 0xFFCBD5E1.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
            }
            "thief_sack" -> {
                p.color = 0xFF1E293B.toInt(); canvas.drawCircle(0f, s * 0.10f, s * 0.32f, p); canvas.drawCircle(0f, s * 0.10f, s * 0.32f, ink)
                path.reset(); path.moveTo(-s * 0.16f, -s * 0.24f); path.lineTo(0f, -s * 0.04f); path.lineTo(s * 0.16f, -s * 0.24f); path.close()
                canvas.drawPath(path, p)
                p.color = 0xFFFACC15.toInt(); canvas.drawRect(-s * 0.14f, -s * 0.14f, s * 0.14f, -s * 0.07f, p)
            }
            "flashlight" -> {
                path.reset()
                path.moveTo(s * 0.12f, -s * 0.10f); path.lineTo(s * 0.56f, -s * 0.34f)
                path.lineTo(s * 0.56f, s * 0.34f); path.lineTo(s * 0.12f, s * 0.10f); path.close()
                p.shader = LinearGradient(s * 0.12f, 0f, s * 0.56f, 0f, intArrayOf(0x99FEF08A.toInt(), 0x00FEF08A), null, Shader.TileMode.CLAMP)
                canvas.drawPath(path, p); p.shader = null
                drawBox(canvas, -s * 0.34f, -s * 0.10f, s * 0.14f, s * 0.10f, 4f, 0xFF0F172A.toInt())
                p.color = 0xFFFEF08A.toInt(); canvas.drawRect(s * 0.06f, -s * 0.12f, s * 0.16f, s * 0.12f, p)
            }
            "mushroom_spawn_bag" -> {
                drawBox(canvas, -s * 0.24f, -s * 0.30f, s * 0.24f, s * 0.34f, s * 0.14f, 0xFFF1F5F9.toInt())
                p.color = 0xFF94A3B8.toInt(); canvas.drawCircle(0f, -s * 0.32f, s * 0.08f, p)
                p.color = Color.WHITE
                canvas.drawOval(RectF(-s * 0.20f, -s * 0.10f, s * 0.06f, s * 0.08f), p)
                canvas.drawOval(RectF(-s * 0.04f, s * 0.04f, s * 0.22f, s * 0.20f), p)
            }
            "mushroom_basket" -> {
                drawBox(canvas, -s * 0.36f, -s * 0.02f, s * 0.36f, s * 0.34f, s * 0.09f, 0xFFD97706.toInt())
                for (i in -2..2) {
                    val mx = i * s * 0.12f
                    p.color = Color.WHITE
                    canvas.drawOval(RectF(mx - s * 0.11f, -s * 0.20f, mx + s * 0.11f, 0f), p)
                    canvas.drawOval(RectF(mx - s * 0.11f, -s * 0.20f, mx + s * 0.11f, 0f), ink)
                }
            }
            "food_grade_packet" -> {
                drawBox(canvas, -s * 0.24f, -s * 0.34f, s * 0.24f, s * 0.34f, s * 0.05f, 0xFF0F766E.toInt())
                drawBox(canvas, -s * 0.17f, -s * 0.16f, s * 0.17f, s * 0.18f, s * 0.03f, 0xFFFDE047.toInt())
                p.color = 0xFF059669.toInt(); canvas.drawCircle(0f, 0f, s * 0.08f, p)
            }
            "sealed_carton_box" -> {
                drawBox(canvas, -s * 0.34f, -s * 0.24f, s * 0.34f, s * 0.32f, s * 0.05f, 0xFFB45309.toInt())
                p.color = 0xFFFACC15.toInt()
                canvas.drawRect(-s * 0.07f, -s * 0.24f, s * 0.07f, s * 0.32f, p)
                canvas.drawRect(-s * 0.34f, -s * 0.06f, s * 0.34f, s * 0.04f, p)
                drawBox(canvas, s * 0.09f, s * 0.08f, s * 0.28f, s * 0.24f, 3f, Color.WHITE)
            }
            "digital_scale" -> {
                drawBox(canvas, -s * 0.38f, s * 0.08f, s * 0.38f, s * 0.32f, s * 0.05f, 0xFF475569.toInt())
                drawBox(canvas, s * 0.16f, -s * 0.34f, s * 0.34f, s * 0.08f, 4f, 0xFF334155.toInt())
                drawBox(canvas, s * 0.18f, -s * 0.28f, s * 0.32f, -s * 0.10f, 3f, 0xFF22C55E.toInt())
            }
            "tape_dispenser" -> {
                p.color = 0xFFFACC15.toInt(); canvas.drawCircle(-s * 0.06f, 0f, s * 0.24f, p)
                p.color = 0xFFEF4444.toInt(); canvas.drawCircle(-s * 0.06f, 0f, s * 0.10f, p)
                drawBox(canvas, s * 0.10f, -s * 0.12f, s * 0.36f, s * 0.04f, 3f, 0xFF94A3B8.toInt())
            }
            "invoice_ledger" -> {
                drawBox(canvas, -s * 0.24f, -s * 0.34f, s * 0.24f, s * 0.34f, 4f, Color.WHITE)
                drawBox(canvas, -s * 0.24f, -s * 0.34f, s * 0.24f, -s * 0.20f, 4f, 0xFF0284C7.toInt())
                sp.color = 0xFF94A3B8.toInt(); sp.strokeWidth = 2f
                for (i in 0..3) canvas.drawLine(-s * 0.15f, -s * 0.08f + i * s * 0.10f, s * 0.15f, -s * 0.08f + i * s * 0.10f, sp)
            }
            "paddy_sheaf" -> {
                path.reset()
                path.moveTo(-s * 0.38f, s * 0.04f); path.quadTo(0f, -s * 0.36f, s * 0.38f, s * 0.04f)
                path.quadTo(0f, s * 0.26f, -s * 0.38f, s * 0.04f); path.close()
                p.color = 0xFFEAB308.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
                p.color = 0xFF92400E.toInt(); canvas.drawRect(-s * 0.06f, -s * 0.18f, s * 0.06f, s * 0.20f, p)
            }
            "spray_machine" -> {
                drawBox(canvas, -s * 0.24f, -s * 0.24f, s * 0.24f, s * 0.30f, s * 0.09f, 0xFF059669.toInt())
                strokeDiag(canvas, s * 0.20f, -s * 0.06f, s * 0.48f, -s * 0.22f, 0xFF0F172A.toInt(), 3f)
                p.color = 0x9938BDF8.toInt(); canvas.drawCircle(s * 0.50f, -s * 0.24f, s * 0.10f, p)
            }
            "wooden_oar" -> {
                strokeDiag(canvas, -s * 0.34f, -s * 0.38f, s * 0.16f, s * 0.12f, 0xFF78350F.toInt(), s * 0.07f)
                path.reset()
                path.moveTo(s * 0.12f, s * 0.08f); path.lineTo(s * 0.42f, s * 0.26f)
                path.lineTo(s * 0.28f, s * 0.44f); path.lineTo(s * 0.02f, s * 0.18f); path.close()
                p.color = 0xFFD97706.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
            }
            "bamboo_pole_logi" -> {
                strokeDiag(canvas, -s * 0.42f, -s * 0.46f, s * 0.42f, s * 0.46f, 0xFFCA8A04.toInt(), s * 0.07f)
                strokeDiag(canvas, -s * 0.16f, -s * 0.18f, -s * 0.12f, -s * 0.14f, 0xFF78350F.toInt(), s * 0.09f)
                strokeDiag(canvas, s * 0.14f, s * 0.14f, s * 0.18f, s * 0.18f, 0xFF78350F.toInt(), s * 0.09f)
            }
            "bamboo_polo" -> {
                path.reset()
                path.moveTo(-s * 0.16f, -s * 0.36f); path.lineTo(s * 0.16f, -s * 0.36f)
                path.lineTo(s * 0.42f, s * 0.34f); path.lineTo(-s * 0.42f, s * 0.34f); path.close()
                p.color = 0xFFD97706.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
                sp.color = 0xFF78350F.toInt(); sp.strokeWidth = 2f
                for (i in -2..2) canvas.drawLine(i * s * 0.06f, -s * 0.36f, i * s * 0.16f, s * 0.34f, sp)
            }
            "fishing_rod" -> {
                strokeDiag(canvas, -s * 0.42f, s * 0.32f, s * 0.38f, -s * 0.42f, 0xFF92400E.toInt(), s * 0.055f)
                sp.color = 0xFFE0F2FE.toInt(); sp.strokeWidth = 1.6f
                canvas.drawLine(s * 0.38f, -s * 0.42f, s * 0.38f, s * 0.24f, sp)
                p.color = 0xFFEF4444.toInt(); canvas.drawCircle(s * 0.38f, s * 0.20f, s * 0.06f, p)
            }
            "sickle_kaste" -> {
                strokeDiag(canvas, -s * 0.28f, s * 0.34f, -s * 0.08f, s * 0.08f, 0xFF78350F.toInt(), s * 0.09f)
                sp.color = 0xFFCBD5E1.toInt(); sp.strokeWidth = s * 0.09f
                canvas.drawArc(RectF(-s * 0.20f, -s * 0.36f, s * 0.36f, s * 0.18f), 190f, 185f, false, sp)
            }
            "bamboo_kula" -> {
                p.color = 0xFFD97706.toInt()
                canvas.drawOval(RectF(-s * 0.42f, -s * 0.22f, s * 0.42f, s * 0.28f), p)
                canvas.drawOval(RectF(-s * 0.42f, -s * 0.22f, s * 0.42f, s * 0.28f), ink)
                p.color = 0xFFFDE047.toInt()
                for (i in -2..2) canvas.drawCircle(i * s * 0.10f, s * 0.02f + (i % 2) * s * 0.04f, s * 0.05f, p)
            }
            "betel_basket" -> {
                drawBox(canvas, -s * 0.34f, -s * 0.04f, s * 0.34f, s * 0.32f, s * 0.07f, 0xFFB45309.toInt())
                p.color = 0xFF15803D.toInt()
                for (i in -1..1) canvas.drawOval(RectF(i * s * 0.16f - s * 0.11f, -s * 0.28f, i * s * 0.16f + s * 0.11f, s * 0.02f), p)
            }
            "tea_leaf_basket" -> {
                path.reset()
                path.moveTo(-s * 0.32f, -s * 0.30f); path.lineTo(s * 0.32f, -s * 0.30f)
                path.lineTo(s * 0.22f, s * 0.36f); path.lineTo(-s * 0.22f, s * 0.36f); path.close()
                p.color = 0xFFB45309.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
                p.color = 0xFF16A34A.toInt(); canvas.drawOval(RectF(-s * 0.30f, -s * 0.40f, s * 0.30f, -s * 0.22f), p)
            }
            "plastic_crate" -> {
                drawBox(canvas, -s * 0.40f, -s * 0.16f, s * 0.40f, s * 0.30f, s * 0.05f, 0xFF0284C7.toInt())
                sp.color = 0xFFBAE6FD.toInt(); sp.strokeWidth = 2f
                for (i in -2..2) canvas.drawLine(i * s * 0.14f, -s * 0.10f, i * s * 0.14f, s * 0.24f, sp)
                p.color = 0xFFFACC15.toInt(); canvas.drawCircle(-s * 0.16f, -s * 0.18f, s * 0.10f, p)
                p.color = 0xFFEF4444.toInt(); canvas.drawCircle(s * 0.10f, -s * 0.18f, s * 0.10f, p)
            }
            "date_juice_pot" -> {
                p.color = 0xFFC2410C.toInt()
                canvas.drawCircle(0f, s * 0.08f, s * 0.30f, p); canvas.drawCircle(0f, s * 0.08f, s * 0.30f, ink)
                drawBox(canvas, -s * 0.14f, -s * 0.28f, s * 0.14f, -s * 0.12f, 4f, 0xFF9A3412.toInt())
                p.color = 0xFFFEF3C7.toInt(); canvas.drawOval(RectF(-s * 0.18f, -s * 0.32f, s * 0.18f, -s * 0.22f), p)
            }
            "mop_bucket" -> {
                drawBox(canvas, -s * 0.34f, -s * 0.02f, s * 0.14f, s * 0.34f, 6f, 0xFF0284C7.toInt())
                strokeDiag(canvas, s * 0.16f, -s * 0.42f, s * 0.28f, s * 0.28f, 0xFF92400E.toInt(), s * 0.06f)
                p.color = 0xFFF1F5F9.toInt(); canvas.drawOval(RectF(s * 0.10f, s * 0.20f, s * 0.44f, s * 0.38f), p)
            }
            "clothes_iron" -> {
                path.reset()
                path.moveTo(-s * 0.36f, s * 0.22f); path.lineTo(s * 0.38f, s * 0.22f)
                path.quadTo(s * 0.26f, -s * 0.12f, -s * 0.28f, -s * 0.06f); path.close()
                p.color = 0xFF475569.toInt(); canvas.drawPath(path, p); canvas.drawPath(path, ink)
                drawBox(canvas, -s * 0.24f, -s * 0.22f, s * 0.12f, -s * 0.06f, 4f, 0xFF38BDF8.toInt())
                drawSteam(canvas, s * 0.16f, s * 0.16f, s * 0.7f, t)
            }
            "shil_pata" -> {
                drawBox(canvas, -s * 0.42f, -s * 0.06f, s * 0.42f, s * 0.26f, 8f, 0xFF64748B.toInt())
                drawBox(canvas, -s * 0.24f, -s * 0.22f, s * 0.24f, -s * 0.02f, 8f, 0xFF475569.toInt())
                p.color = 0xFFEF4444.toInt(); canvas.drawCircle(s * 0.10f, -s * 0.06f, s * 0.09f, p)
            }
            "spatula_khunti" -> {
                p.color = 0xFF334155.toInt()
                canvas.drawArc(RectF(-s * 0.38f, -s * 0.06f, s * 0.38f, s * 0.36f), 0f, 180f, true, p)
                strokeDiag(canvas, s * 0.04f, s * 0.12f, s * 0.34f, -s * 0.36f, 0xFF94A3B8.toInt(), s * 0.06f)
                drawSteam(canvas, -s * 0.06f, -s * 0.08f, s * 0.8f, t)
            }
            "alarm_clock" -> {
                p.color = 0xFFEF4444.toInt()
                canvas.drawCircle(0f, s * 0.04f, s * 0.30f, p); canvas.drawCircle(0f, s * 0.04f, s * 0.30f, ink)
                p.color = Color.WHITE; canvas.drawCircle(0f, s * 0.04f, s * 0.22f, p)
                p.color = 0xFFFACC15.toInt()
                canvas.drawCircle(-s * 0.20f, -s * 0.24f, s * 0.10f, p)
                canvas.drawCircle(s * 0.20f, -s * 0.24f, s * 0.10f, p)
                strokeDiag(canvas, 0f, s * 0.04f, 0f, -s * 0.12f, 0xFF0F172A.toInt(), 2.5f)
                strokeDiag(canvas, 0f, s * 0.04f, s * 0.12f, s * 0.08f, 0xFF0F172A.toInt(), 2.5f)
            }
            "wooden_piri" -> {
                drawBox(canvas, -s * 0.40f, -s * 0.02f, s * 0.40f, s * 0.16f, 5f, 0xFF92400E.toInt())
                drawBox(canvas, -s * 0.30f, s * 0.16f, -s * 0.18f, s * 0.32f, 3f, 0xFF78350F.toInt())
                drawBox(canvas, s * 0.18f, s * 0.16f, s * 0.30f, s * 0.32f, 3f, 0xFF78350F.toInt())
            }
            "curry_bowl" -> {
                p.color = 0xFFF8FAFC.toInt()
                canvas.drawArc(RectF(-s * 0.38f, -s * 0.10f, s * 0.38f, s * 0.34f), 0f, 180f, true, p)
                p.color = 0xFFEA580C.toInt(); canvas.drawOval(RectF(-s * 0.32f, -s * 0.16f, s * 0.32f, s * 0.02f), p)
                drawSteam(canvas, 0f, -s * 0.18f, s * 0.7f, t)
            }
            "bird_cage" -> {
                sp.color = 0xFFFACC15.toInt(); sp.strokeWidth = 2.6f
                canvas.drawRoundRect(RectF(-s * 0.28f, -s * 0.26f, s * 0.28f, s * 0.32f), s * 0.20f, s * 0.20f, sp)
                for (i in -1..1) canvas.drawLine(i * s * 0.12f, -s * 0.24f, i * s * 0.12f, s * 0.32f, sp)
                p.color = 0xFF22C55E.toInt(); canvas.drawCircle(0f, s * 0.06f, s * 0.11f, p)
            }
            "cattle_manger" -> {
                drawBox(canvas, -s * 0.42f, s * 0.02f, s * 0.42f, s * 0.32f, 6f, 0xFF78350F.toInt())
                p.color = 0xFF84CC16.toInt(); canvas.drawOval(RectF(-s * 0.34f, -s * 0.10f, s * 0.34f, s * 0.08f), p)
            }
            "clothesline_clip" -> {
                sp.color = 0xFF94A3B8.toInt(); sp.strokeWidth = 2.5f
                canvas.drawLine(-s * 0.46f, -s * 0.22f, s * 0.46f, -s * 0.22f, sp)
                drawBox(canvas, -s * 0.34f, -s * 0.20f, -s * 0.06f, s * 0.24f, 4f, 0xFFEC4899.toInt())
                drawBox(canvas, s * 0.06f, -s * 0.20f, s * 0.34f, s * 0.20f, 4f, 0xFF38BDF8.toInt())
            }
            "tea_cup_saucer" -> {
                p.color = Color.WHITE
                canvas.drawOval(RectF(-s * 0.36f, s * 0.14f, s * 0.36f, s * 0.28f), p)
                drawBox(canvas, -s * 0.22f, -s * 0.16f, s * 0.22f, s * 0.20f, 6f, Color.WHITE)
                p.color = 0xFF92400E.toInt(); canvas.drawOval(RectF(-s * 0.18f, -s * 0.18f, s * 0.18f, -s * 0.06f), p)
                drawSteam(canvas, 0f, -s * 0.22f, s * 0.7f, t)
            }
            "hand_fan_bata" -> {
                strokeDiag(canvas, -s * 0.22f, s * 0.42f, 0f, s * 0.04f, 0xFF78350F.toInt(), s * 0.06f)
                p.color = 0xFFEAB308.toInt(); canvas.drawCircle(s * 0.04f, -s * 0.10f, s * 0.28f, p)
                p.color = 0xFFDC2626.toInt(); canvas.drawCircle(s * 0.04f, -s * 0.10f, s * 0.12f, p)
            }
            "digital_product_pack" -> {
                drawBox(canvas, -s * 0.30f, -s * 0.36f, s * 0.30f, s * 0.32f, 8f, 0xFF6366F1.toInt())
                drawBox(canvas, -s * 0.20f, -s * 0.24f, s * 0.20f, s * 0.10f, 4f, 0xFFFDE047.toInt())
                p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER; p.textSize = s * 0.20f; p.isFakeBoldText = true
                canvas.drawText("PDF", 0f, s * 0.24f, p)
            }
            "idea_lightbulb" -> {
                p.color = 0x55FACC15; canvas.drawCircle(0f, -s * 0.08f, s * 0.40f, p)
                p.color = 0xFFFACC15.toInt(); canvas.drawCircle(0f, -s * 0.10f, s * 0.26f, p); canvas.drawCircle(0f, -s * 0.10f, s * 0.26f, ink)
                drawBox(canvas, -s * 0.12f, s * 0.14f, s * 0.12f, s * 0.32f, 4f, 0xFF94A3B8.toInt())
            }
            "seed_capital_bag" -> {
                drawBox(canvas, -s * 0.30f, -s * 0.18f, s * 0.30f, s * 0.34f, s * 0.18f, 0xFF047857.toInt())
                drawBox(canvas, -s * 0.14f, -s * 0.32f, s * 0.14f, -s * 0.16f, 4f, 0xFFFDE047.toInt())
                p.color = 0xFFFDE047.toInt(); p.textAlign = Paint.Align.CENTER; p.textSize = s * 0.34f; p.isFakeBoldText = true
                canvas.drawText("৳", 0f, s * 0.18f, p)
            }
            "buyer_cart" -> {
                drawBox(canvas, -s * 0.32f, -s * 0.20f, s * 0.30f, s * 0.14f, 6f, 0xFF0284C7.toInt())
                p.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-s * 0.18f, s * 0.26f, s * 0.09f, p)
                canvas.drawCircle(s * 0.16f, s * 0.26f, s * 0.09f, p)
                strokeDiag(canvas, -s * 0.32f, -s * 0.20f, -s * 0.42f, -s * 0.36f, 0xFFF59E0B.toInt(), s * 0.06f)
            }
            "plant_nursery_pot" -> {
                drawBox(canvas, -s * 0.22f, s * 0.02f, s * 0.22f, s * 0.36f, 6f, 0xFFB45309.toInt())
                strokeDiag(canvas, 0f, s * 0.02f, 0f, -s * 0.26f, 0xFF15803D.toInt(), s * 0.06f)
                p.color = 0xFF22C55E.toInt()
                canvas.drawOval(RectF(-s * 0.28f, -s * 0.28f, -s * 0.02f, -s * 0.08f), p)
                canvas.drawOval(RectF(s * 0.02f, -s * 0.32f, s * 0.28f, -s * 0.12f), p)
            }
            "grocery_shelf_jar" -> {
                drawBox(canvas, -s * 0.36f, -s * 0.30f, s * 0.36f, s * 0.32f, 6f, 0xFF78350F.toInt())
                drawBox(canvas, -s * 0.28f, -s * 0.22f, -s * 0.06f, s * 0.02f, 4f, 0xFFF59E0B.toInt())
                drawBox(canvas, s * 0.06f, -s * 0.22f, s * 0.28f, s * 0.02f, 4f, 0xFF10B981.toInt())
                drawBox(canvas, -s * 0.26f, s * 0.08f, s * 0.26f, s * 0.24f, 4f, 0xFFEF4444.toInt())
            }
            "budget_planner" -> {
                drawBox(canvas, -s * 0.30f, -s * 0.34f, s * 0.30f, s * 0.32f, 6f, 0xFF0EA5E9.toInt())
                drawBox(canvas, -s * 0.22f, -s * 0.24f, s * 0.22f, s * 0.22f, 4f, 0xFFF8FAFC.toInt())
                strokeDiag(canvas, -s * 0.14f, -s * 0.10f, s * 0.14f, -s * 0.10f, 0xFF10B981.toInt(), s * 0.04f)
                strokeDiag(canvas, -s * 0.14f, s * 0.04f, s * 0.14f, s * 0.04f, 0xFFEF4444.toInt(), s * 0.04f)
            }
            "clay_piggy_bank" -> {
                p.color = 0xFFC2410C.toInt(); canvas.drawOval(RectF(-s * 0.32f, -s * 0.22f, s * 0.32f, s * 0.30f), p); canvas.drawOval(RectF(-s * 0.32f, -s * 0.22f, s * 0.32f, s * 0.30f), ink)
                drawBox(canvas, -s * 0.10f, -s * 0.20f, s * 0.10f, -s * 0.12f, 2f, 0xFF1B1410.toInt())
                p.color = 0xFFFACC15.toInt(); canvas.drawCircle(0f, -s * 0.34f, s * 0.11f, p); canvas.drawCircle(0f, -s * 0.34f, s * 0.11f, ink)
            }
            "expense_pie_chart" -> {
                p.color = 0xFF10B981.toInt(); canvas.drawCircle(0f, 0f, s * 0.30f, p)
                p.color = 0xFFEF4444.toInt(); canvas.drawArc(RectF(-s * 0.30f, -s * 0.30f, s * 0.30f, s * 0.30f), -90f, 125f, true, p)
                p.color = 0xFFF59E0B.toInt(); canvas.drawArc(RectF(-s * 0.30f, -s * 0.30f, s * 0.30f, s * 0.30f), 35f, 80f, true, p)
                canvas.drawCircle(0f, 0f, s * 0.30f, ink)
            }
            "emergency_fund_box" -> {
                drawBox(canvas, -s * 0.32f, -s * 0.22f, s * 0.32f, s * 0.28f, 8f, 0xFF059669.toInt())
                p.color = 0xFFFDE047.toInt(); canvas.drawCircle(0f, s * 0.03f, s * 0.13f, p)
                p.color = 0xFF065F46.toInt(); p.textAlign = Paint.Align.CENTER; p.textSize = s * 0.18f; p.isFakeBoldText = true
                canvas.drawText("৳", 0f, s * 0.10f, p)
            }
            "goal_target_board" -> {
                p.color = 0xFFDC2626.toInt(); canvas.drawCircle(0f, 0f, s * 0.32f, p); canvas.drawCircle(0f, 0f, s * 0.32f, ink)
                p.color = Color.WHITE; canvas.drawCircle(0f, 0f, s * 0.21f, p)
                p.color = 0xFFDC2626.toInt(); canvas.drawCircle(0f, 0f, s * 0.10f, p)
                strokeDiag(canvas, s * 0.34f, -s * 0.34f, 0f, 0f, 0xFFFACC15.toInt(), s * 0.055f)
            }
            "daily_routine_clock" -> {
                p.color = Color.WHITE; canvas.drawCircle(0f, 0f, s * 0.30f, p)
                sp.color = 0xFF1D4ED8.toInt(); sp.strokeWidth = s * 0.07f; canvas.drawCircle(0f, 0f, s * 0.30f, sp)
                strokeDiag(canvas, 0f, 0f, 0f, -s * 0.18f, 0xFF0F172A.toInt(), s * 0.05f)
                strokeDiag(canvas, 0f, 0f, s * 0.14f, s * 0.08f, 0xFFEF4444.toInt(), s * 0.045f)
            }
            "skill_certificate" -> {
                drawBox(canvas, -s * 0.34f, -s * 0.26f, s * 0.34f, s * 0.24f, 6f, 0xFFFEF3C7.toInt())
                p.color = 0xFF7C3AED.toInt(); canvas.drawRect(-s * 0.26f, -s * 0.16f, s * 0.26f, -s * 0.08f, p)
                p.color = 0xFFFACC15.toInt(); canvas.drawCircle(s * 0.18f, s * 0.12f, s * 0.10f, p); canvas.drawCircle(s * 0.18f, s * 0.12f, s * 0.10f, ink)
            }
            "growth_lesson_notebook" -> {
                drawBox(canvas, -s * 0.28f, -s * 0.34f, s * 0.28f, s * 0.34f, 6f, 0xFF0F766E.toInt())
                strokeDiag(canvas, -s * 0.14f, s * 0.12f, s * 0.16f, -s * 0.14f, 0xFFFACC15.toInt(), s * 0.065f)
            }
            "problem_solution_map" -> {
                drawBox(canvas, -s * 0.40f, -s * 0.22f, -s * 0.08f, s * 0.22f, 6f, 0xFFEF4444.toInt())
                strokeDiag(canvas, -s * 0.06f, 0f, s * 0.06f, 0f, 0xFFFDE047.toInt(), s * 0.06f)
                drawBox(canvas, s * 0.08f, -s * 0.22f, s * 0.40f, s * 0.22f, 6f, 0xFF10B981.toInt())
            }
            else -> {
                p.color = prop.primaryHex
                canvas.drawCircle(0f, 0f, s * 0.30f, p); canvas.drawCircle(0f, 0f, s * 0.30f, ink)
            }
        }
        canvas.restore()
    }

    private fun drawBox(canvas: Canvas, l: Float, t: Float, r: Float, b: Float, rad: Float, color: Int) {
        rect.set(l, t, r, b)
        p.color = color
        canvas.drawRoundRect(rect, rad, rad, p)
        canvas.drawRoundRect(rect, rad, rad, ink)
    }

    private fun strokeDiag(canvas: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, color: Int, width: Float) {
        sp.color = color
        sp.strokeWidth = width
        canvas.drawLine(x1, y1, x2, y2, sp)
    }

    private fun drawSteam(canvas: Canvas, cx: Float, startY: Float, s: Float, t: Float) {
        sp.color = Color.argb(180, 255, 255, 255)
        sp.strokeWidth = (s * 0.04f).coerceAtLeast(1.2f)
        val rise = (t * 20f) % (s * 0.24f)
        for (i in -1..1) {
            val sx = cx + i * s * 0.08f + sin(t * 5f + i) * s * 0.04f
            canvas.drawLine(sx, startY - rise * 0.4f, sx, startY - s * 0.18f - rise, sp)
        }
    }
}
