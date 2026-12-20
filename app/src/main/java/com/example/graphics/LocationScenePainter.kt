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
import com.example.data.SceneBackdrop
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * 15 Location-Locked Animated Bangladeshi Environments:
 * Polling Center, Hospital Ward, Courtroom, Police Station, Bank/MFS Shop,
 * Factory/Garments, Stadium, Railway Station, Airport, Launch Terminal,
 * Royal Palace/Zamindar Bari, Village Tea Stall (টং দোকান), Madrasa Class,
 * Shopping Mall, and Kacha/Fish Bazaar.
 */
internal object LocationScenePainter {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val rect = RectF()
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    private val SUPPORTED: Set<SceneBackdrop> = setOf(
        SceneBackdrop.ELECTION_POLLING_CENTER,
        SceneBackdrop.HOSPITAL_WARD,
        SceneBackdrop.COURTROOM,
        SceneBackdrop.POLICE_STATION,
        SceneBackdrop.BANK_MFS_SHOP,
        SceneBackdrop.FACTORY_GARMENTS,
        SceneBackdrop.STADIUM,
        SceneBackdrop.RAILWAY_STATION,
        SceneBackdrop.AIRPORT,
        SceneBackdrop.LAUNCH_TERMINAL,
        SceneBackdrop.ROYAL_PALACE,
        SceneBackdrop.TEA_STALL,
        SceneBackdrop.MADRASA_CLASS,
        SceneBackdrop.SHOPPING_MALL,
        SceneBackdrop.FISH_VEG_MARKET
    )

    fun handles(backdrop: SceneBackdrop): Boolean = backdrop in SUPPORTED

    fun draw(canvas: Canvas, w: Float, h: Float, backdrop: SceneBackdrop, t: Float, beat: Float) {
        when (backdrop) {
            SceneBackdrop.ELECTION_POLLING_CENTER -> drawPollingCenter(canvas, w, h, t)
            SceneBackdrop.HOSPITAL_WARD -> drawHospitalWard(canvas, w, h, t)
            SceneBackdrop.COURTROOM -> drawCourtroom(canvas, w, h, t)
            SceneBackdrop.POLICE_STATION -> drawPoliceStation(canvas, w, h, t, beat)
            SceneBackdrop.BANK_MFS_SHOP -> drawBankMfsShop(canvas, w, h, t)
            SceneBackdrop.FACTORY_GARMENTS -> drawFactoryGarments(canvas, w, h, t)
            SceneBackdrop.STADIUM -> drawStadium(canvas, w, h, t, beat)
            SceneBackdrop.RAILWAY_STATION -> drawRailwayStation(canvas, w, h, t)
            SceneBackdrop.AIRPORT -> drawAirport(canvas, w, h, t)
            SceneBackdrop.LAUNCH_TERMINAL -> drawLaunchTerminal(canvas, w, h, t)
            SceneBackdrop.ROYAL_PALACE -> drawRoyalPalace(canvas, w, h, t)
            SceneBackdrop.TEA_STALL -> drawTeaStall(canvas, w, h, t)
            SceneBackdrop.MADRASA_CLASS -> drawMadrasaClass(canvas, w, h, t)
            SceneBackdrop.SHOPPING_MALL -> drawShoppingMall(canvas, w, h, t)
            SceneBackdrop.FISH_VEG_MARKET -> drawKachaBazaar(canvas, w, h, t)
            else -> {}
        }
    }

    private fun gradBg(canvas: Canvas, w: Float, h: Float, colors: IntArray) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, colors, null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
    }

    private fun drawSignboard(canvas: Canvas, cx: Float, cy: Float, bw: Float, bh: Float, bgHex: Int, borderHex: Int, text: String, textHex: Int) {
        rect.set(cx - bw * 0.5f, cy - bh * 0.5f, cx + bw * 0.5f, cy + bh * 0.5f)
        paint.color = bgHex
        canvas.drawRoundRect(rect, 10f, 10f, paint)
        stroke.color = borderHex
        stroke.strokeWidth = 3f
        canvas.drawRoundRect(rect, 10f, 10f, stroke)
        labelPaint.color = textHex
        labelPaint.textSize = (bh * 0.44f).coerceIn(13f, 30f)
        canvas.drawText(text, cx, cy + labelPaint.textSize * 0.35f, labelPaint)
    }

    private fun drawBunting(canvas: Canvas, w: Float, y: Float, t: Float, colors: IntArray) {
        val count = 12
        val step = w / count
        stroke.color = 0xAAFFFFFF.toInt()
        stroke.strokeWidth = 2.5f
        canvas.drawLine(0f, y, w, y, stroke)
        for (i in 0 until count) {
            val sway = sin(t * 3.2f + i * 0.8f) * 6f
            paint.color = colors[i % colors.size]
            path.reset()
            path.moveTo(i * step + 2f, y)
            path.lineTo((i + 1) * step - 2f, y)
            path.lineTo((i + 0.5f) * step + sway, y + 34f)
            path.close()
            canvas.drawPath(path, paint)
        }
    }

    private fun drawPollingCenter(canvas: Canvas, w: Float, h: Float, t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFFBAE6FD.toInt(), 0xFFE2E8F0.toInt()))
        drawBunting(canvas, w, h * 0.14f, t, intArrayOf(0xFF006A4E.toInt(), 0xFFF42A41.toInt(), 0xFFFACC15.toInt(), 0xFF2563EB.toInt()))
        // School/Polling gate arch
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawRect(w * 0.08f, h * 0.24f, w * 0.92f, h * 0.62f, paint)
        paint.color = 0xFF065F46.toInt()
        canvas.drawRect(w * 0.06f, h * 0.20f, w * 0.94f, h * 0.26f, paint)
        drawSignboard(canvas, w * 0.50f, h * 0.23f, w * 0.54f, h * 0.065f, 0xFF006A4E.toInt(), 0xFFFACC15.toInt(), "ভোটকেন্দ্র • POLLING CENTER", 0xFFFFFFFF.toInt())
        // Ballot booth & transparent ballot box
        paint.color = 0xFF1E3A8A.toInt()
        canvas.drawRect(w * 0.14f, h * 0.42f, w * 0.36f, h * 0.62f, paint)
        paint.color = 0xAA38BDF8.toInt()
        canvas.drawRoundRect(RectF(w * 0.42f, h * 0.47f, w * 0.56f, h * 0.62f), 8f, 8f, paint)
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRect(w * 0.44f, h * 0.46f, w * 0.54f, h * 0.49f, paint)
        // Ground courtyard
        paint.color = 0xFF64748B.toInt()
        canvas.drawRect(0f, h * 0.62f, w, h, paint)
        // Rope queue guideposts
        stroke.color = 0xFFFACC15.toInt()
        stroke.strokeWidth = 4f
        canvas.drawLine(w * 0.1f, h * 0.68f, w * 0.9f, h * 0.68f, stroke)
    }

    private fun drawHospitalWard(canvas: Canvas, w: Float, h: Float, t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFFE0F2FE.toInt(), 0xFFF0F9FF.toInt(), 0xFFCBD5E1.toInt()))
        // Clean hospital corridor wall & mint dado rail
        paint.color = 0xFFCCFBF1.toInt()
        canvas.drawRect(0f, h * 0.48f, w, h * 0.66f, paint)
        paint.color = 0xFF0D9488.toInt()
        canvas.drawRect(0f, h * 0.47f, w, h * 0.49f, paint)
        // Red cross sign & banner
        drawSignboard(canvas, w * 0.50f, h * 0.18f, w * 0.46f, h * 0.068f, 0xFFFFFFFF.toInt(), 0xFFDC2626.toInt(), "✚ হাসপাতাল • HOSPITAL", 0xFFDC2626.toInt())
        // Hospital bed & IV stand
        paint.color = 0xFFFFFFFF.toInt()
        canvas.drawRoundRect(RectF(w * 0.10f, h * 0.50f, w * 0.38f, h * 0.64f), 10f, 10f, paint)
        paint.color = 0xFF38BDF8.toInt()
        canvas.drawRect(w * 0.18f, h * 0.50f, w * 0.37f, h * 0.59f, paint)
        // Animated ECG heart-rate monitor glow on wall
        rect.set(w * 0.68f, h * 0.30f, w * 0.88f, h * 0.44f)
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(rect, 12f, 12f, paint)
        stroke.color = 0xFF22C55E.toInt()
        stroke.strokeWidth = 3.5f
        val pulse = (t * 2.2f) % 1f
        val px = rect.left + 12f + pulse * (rect.width() - 24f)
        path.reset()
        path.moveTo(rect.left + 12f, rect.centerY())
        path.lineTo(px - 10f, rect.centerY())
        path.lineTo(px - 4f, rect.centerY() - 20f)
        path.lineTo(px + 4f, rect.centerY() + 18f)
        path.lineTo(px + 10f, rect.centerY())
        path.lineTo(rect.right - 12f, rect.centerY())
        canvas.drawPath(path, stroke)
        // Tiled floor
        paint.color = 0xFF94A3B8.toInt()
        canvas.drawRect(0f, h * 0.66f, w, h, paint)
    }

    private fun drawCourtroom(canvas: Canvas, w: Float, h: Float, @Suppress("UNUSED_PARAMETER") t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF3B1F0B.toInt(), 0xFF5C2F12.toInt(), 0xFF271307.toInt()))
        // Mahogany wood wall panels
        stroke.color = 0xFF78350F.toInt()
        stroke.strokeWidth = 3f
        for (i in 1..6) {
            val px = w * (i / 7f)
            canvas.drawLine(px, h * 0.10f, px, h * 0.64f, stroke)
        }
        // Emblem & signboard
        paint.color = 0xFFFACC15.toInt()
        canvas.drawCircle(w * 0.50f, h * 0.24f, min(w, h) * 0.055f, paint)
        drawSignboard(canvas, w * 0.50f, h * 0.15f, w * 0.44f, h * 0.062f, 0xFF1E1B18.toInt(), 0xFFFACC15.toInt(), "⚖ আদালত • COURTROOM", 0xFFFACC15.toInt())
        // Elevated Judge bench & witness box
        paint.color = 0xFF451A03.toInt()
        canvas.drawRoundRect(RectF(w * 0.24f, h * 0.40f, w * 0.76f, h * 0.62f), 10f, 10f, paint)
        paint.color = 0xFF92400E.toInt()
        canvas.drawRect(w * 0.22f, h * 0.39f, w * 0.78f, h * 0.43f, paint)
        // Court floor carpet
        paint.color = 0xFF7F1D1D.toInt()
        canvas.drawRect(0f, h * 0.62f, w, h, paint)
    }

    private fun drawPoliceStation(canvas: Canvas, w: Float, h: Float, t: Float, beat: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A8A.toInt(), 0xFF334155.toInt()))
        // Flashing red/blue siren beacon aura
        val flashRed = ((t * 5f).toInt() % 2 == 0)
        val beaconColor = if (flashRed) 0x88EF4444.toInt() else 0x883B82F6.toInt()
        paint.shader = RadialGradient(w * 0.22f, h * 0.18f, min(w, h) * (0.18f + beat * 0.05f), intArrayOf(beaconColor, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(w * 0.22f, h * 0.18f, min(w, h) * 0.22f, paint)
        paint.shader = null
        val otherColor = if (flashRed) 0x883B82F6.toInt() else 0x88EF4444.toInt()
        paint.shader = RadialGradient(w * 0.78f, h * 0.18f, min(w, h) * (0.18f + beat * 0.05f), intArrayOf(otherColor, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(w * 0.78f, h * 0.18f, min(w, h) * 0.22f, paint)
        paint.shader = null
        // Station building & blue-gold banner
        paint.color = 0xFFE2E8F0.toInt()
        canvas.drawRect(w * 0.08f, h * 0.26f, w * 0.92f, h * 0.62f, paint)
        drawSignboard(canvas, w * 0.50f, h * 0.24f, w * 0.52f, h * 0.068f, 0xFF1E3A8A.toInt(), 0xFFFACC15.toInt(), "থানা • POLICE STATION", 0xFFFACC15.toInt())
        // Dark concrete ground
        paint.color = 0xFF1E293B.toInt()
        canvas.drawRect(0f, h * 0.62f, w, h, paint)
    }

    private fun drawBankMfsShop(canvas: Canvas, w: Float, h: Float, @Suppress("UNUSED_PARAMETER") t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF0E7490.toInt(), 0xFF1E293B.toInt()))
        // Bank counter wall & glowing glass booths
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawRect(w * 0.06f, h * 0.26f, w * 0.94f, h * 0.64f, paint)
        drawSignboard(canvas, w * 0.50f, h * 0.20f, w * 0.56f, h * 0.068f, 0xFFE2136E.toInt(), 0xFFFACC15.toInt(), "ব্যাংক ও বিকাশ/নগদ এজেন্ট", 0xFFFFFFFF.toInt())
        // Agent booth windows
        val boothColors = intArrayOf(0xFFE2136E.toInt(), 0xFFF97316.toInt(), 0xFF8C3494.toInt())
        val bw = w * 0.24f
        for (i in 0..2) {
            val bx = w * 0.10f + i * (w * 0.28f)
            paint.color = 0xFFBAE6FD.toInt()
            canvas.drawRoundRect(RectF(bx, h * 0.34f, bx + bw, h * 0.52f), 10f, 10f, paint)
            paint.color = boothColors[i]
            canvas.drawRect(bx, h * 0.52f, bx + bw, h * 0.64f, paint)
        }
        paint.color = 0xFF334155.toInt()
        canvas.drawRect(0f, h * 0.64f, w, h, paint)
    }

    private fun drawFactoryGarments(canvas: Canvas, w: Float, h: Float, t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF334155.toInt(), 0xFF475569.toInt(), 0xFF1E293B.toInt()))
        // Sawtooth factory roof & overhead tube lights
        paint.color = 0xFF64748B.toInt()
        path.reset()
        for (i in 0..4) {
            val rx = i * (w / 4f)
            if (i == 0) path.moveTo(rx, h * 0.28f)
            path.lineTo(rx + w / 8f, h * 0.18f)
            path.lineTo(rx + w / 4f, h * 0.28f)
        }
        path.lineTo(w, h * 0.30f); path.lineTo(0f, h * 0.30f); path.close()
        canvas.drawPath(path, paint)
        // Bright fluorescent strips
        paint.color = 0xEEFEF9C3.toInt()
        for (i in 0..3) {
            val lx = w * (0.08f + i * 0.23f)
            canvas.drawRect(lx, h * 0.32f, lx + w * 0.16f, h * 0.335f, paint)
        }
        // Moving conveyor / sewing tables
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRect(0f, h * 0.56f, w, h * 0.64f, paint)
        paint.color = 0xFFFACC15.toInt()
        for (i in 0..7) {
            val mx = ((i * w * 0.15f + t * 50f) % w)
            canvas.drawRect(mx, h * 0.54f, mx + 26f, h * 0.57f, paint)
        }
        paint.color = 0xFF1E293B.toInt()
        canvas.drawRect(0f, h * 0.64f, w, h, paint)
    }

    private fun drawStadium(canvas: Canvas, w: Float, h: Float, t: Float, beat: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF020617.toInt(), 0xFF0F172A.toInt(), 0xFF064E3B.toInt()))
        // Giant stadium floodlight towers
        val glowR = min(w, h) * (0.20f + beat * 0.04f)
        for (lx in listOf(w * 0.12f, w * 0.88f)) {
            paint.shader = RadialGradient(lx, h * 0.18f, glowR, intArrayOf(0xEEFFFFFF.toInt(), 0x55FEF08A, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
            canvas.drawCircle(lx, h * 0.18f, glowR, paint)
            paint.shader = null
            paint.color = 0xFF475569.toInt()
            canvas.drawRect(lx - 8f, h * 0.18f, lx + 8f, h * 0.52f, paint)
        }
        // Tiered spectator stands with shimmering dots
        paint.color = 0xFF1E293B.toInt()
        canvas.drawRect(0f, h * 0.36f, w, h * 0.58f, paint)
        val dotColors = intArrayOf(0xFF006A4E.toInt(), 0xFFF42A41.toInt(), 0xFFFACC15.toInt(), 0xFF38BDF8.toInt())
        for (i in 0..24) {
            val sx = (w / 24f) * i
            val sy = h * (0.40f + (i % 4) * 0.042f) - abs(sin(t * 5f + i)) * 5f
            paint.color = dotColors[i % dotColors.size]
            canvas.drawCircle(sx, sy, 6f, paint)
        }
        // Lush striped cricket/football field
        paint.color = 0xFF16A34A.toInt()
        canvas.drawRect(0f, h * 0.58f, w, h, paint)
        paint.color = 0xFF15803D.toInt()
        for (i in 0..5) {
            canvas.drawRect(i * (w / 3f), h * 0.58f, i * (w / 3f) + w / 6f, h, paint)
        }
        stroke.color = 0xAAFFFFFF.toInt()
        stroke.strokeWidth = 3.5f
        canvas.drawLine(0f, h * 0.72f, w, h * 0.72f, stroke)
    }

    private fun drawRailwayStation(canvas: Canvas, w: Float, h: Float, t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF0369A1.toInt(), 0xFF7DD3FC.toInt(), 0xFFE2E8F0.toInt()))
        // Platform shed canopy
        paint.color = 0xFF065F46.toInt()
        canvas.drawRect(0f, h * 0.22f, w, h * 0.28f, paint)
        paint.color = 0xFF475569.toInt()
        for (i in 0..4) {
            val px = w * (0.12f + i * 0.19f)
            canvas.drawRect(px, h * 0.28f, px + 14f, h * 0.62f, paint)
        }
        drawSignboard(canvas, w * 0.50f, h * 0.25f, w * 0.44f, h * 0.062f, 0xFFFACC15.toInt(), 0xFF0F172A.toInt(), "রেলস্টেশন • PLATFORM 1", 0xFF0F172A.toInt())
        // Passing train silhouette in mid-ground
        val tx = ((t * 140f) % (w + 420f)) - 260f
        paint.color = 0xFF166534.toInt()
        canvas.drawRoundRect(RectF(tx, h * 0.44f, tx + 240f, h * 0.60f), 10f, 10f, paint)
        paint.color = 0xFFFEF08A.toInt()
        for (c in 0..4) canvas.drawRect(tx + 18f + c * 42f, h * 0.48f, tx + 46f + c * 42f, h * 0.54f, paint)
        // Platform concrete ground
        paint.color = 0xFF64748B.toInt()
        canvas.drawRect(0f, h * 0.62f, w, h, paint)
        paint.color = 0xFFFACC15.toInt()
        canvas.drawRect(0f, h * 0.62f, w, h * 0.64f, paint)
    }

    private fun drawAirport(canvas: Canvas, w: Float, h: Float, t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFE2E8F0.toInt()))
        // Airport control tower
        paint.color = 0xFFE2E8F0.toInt()
        canvas.drawRect(w * 0.78f, h * 0.26f, w * 0.85f, h * 0.56f, paint)
        paint.color = 0xFF0284C7.toInt()
        canvas.drawRoundRect(RectF(w * 0.74f, h * 0.20f, w * 0.89f, h * 0.28f), 10f, 10f, paint)
        // Taking-off airplane
        val ax = ((t * 95f) % (w + 180f)) - 90f
        val ay = h * 0.28f - (ax / w) * h * 0.14f
        paint.color = 0xFFFFFFFF.toInt()
        canvas.drawRoundRect(RectF(ax - 44f, ay - 8f, ax + 44f, ay + 10f), 10f, 10f, paint)
        paint.color = 0xFFDC2626.toInt()
        canvas.drawRect(ax - 42f, ay - 24f, ax - 24f, ay - 4f, paint)
        // Glass terminal facade & tarmac
        paint.color = 0xFF0C4A6E.toInt()
        canvas.drawRect(0f, h * 0.44f, w, h * 0.60f, paint)
        drawSignboard(canvas, w * 0.34f, h * 0.42f, w * 0.40f, h * 0.06f, 0xFF0F172A.toInt(), 0xFF38BDF8.toInt(), "বিমানবন্দর • AIRPORT", 0xFFFFFFFF.toInt())
        paint.color = 0xFF334155.toInt()
        canvas.drawRect(0f, h * 0.60f, w, h, paint)
    }

    private fun drawLaunchTerminal(canvas: Canvas, w: Float, h: Float, t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF0284C7.toInt(), 0xFF38BDF8.toInt(), 0xFF0C4A6E.toInt()))
        // River water
        paint.shader = LinearGradient(0f, h * 0.50f, 0f, h, intArrayOf(0xFF0284C7.toInt(), 0xFF082F49.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.50f, w, h, paint)
        paint.shader = null
        // Big 3-deck Bangladeshi passenger launch
        val lx = w * 0.46f + sin(t * 1.4f) * 8f
        val ly = h * 0.48f + sin(t * 2.5f) * 4f
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawRoundRect(RectF(lx - 130f, ly - 75f, lx + 130f, ly + 18f), 14f, 14f, paint)
        paint.color = 0xFFDC2626.toInt()
        canvas.drawRect(lx - 135f, ly - 18f, lx + 135f, ly - 8f, paint)
        paint.color = 0xFF0284C7.toInt()
        canvas.drawRect(lx - 130f, ly - 48f, lx + 130f, ly - 38f, paint)
        // Concrete ghat deck
        paint.color = 0xFF475569.toInt()
        canvas.drawRect(0f, h * 0.62f, w, h, paint)
    }

    private fun drawRoyalPalace(canvas: Canvas, w: Float, h: Float, t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF4C1D95.toInt(), 0xFF7E22CE.toInt(), 0xFFD97706.toInt()))
        // Golden dome & arches of Zamindar Bari / Palace
        paint.color = 0xFFFDE68A.toInt()
        canvas.drawRect(w * 0.12f, h * 0.34f, w * 0.88f, h * 0.64f, paint)
        paint.color = 0xFFF59E0B.toInt()
        canvas.drawArc(RectF(w * 0.36f, h * 0.14f, w * 0.64f, h * 0.42f), 180f, 180f, true, paint)
        paint.color = 0xFF7F1D1D.toInt()
        for (i in 0..3) {
            val ax = w * (0.20f + i * 0.17f)
            canvas.drawArc(RectF(ax, h * 0.44f, ax + w * 0.11f, h * 0.66f), 180f, 180f, true, paint)
        }
        // Royal red carpet ground with warm shimmer
        paint.color = 0xFF991B1B.toInt()
        canvas.drawRect(0f, h * 0.64f, w, h, paint)
        paint.color = Color.argb((80 + 40 * abs(sin(t * 3f))).toInt(), 250, 204, 21)
        canvas.drawRect(0f, h * 0.64f, w, h * 0.66f, paint)
    }

    private fun drawTeaStall(canvas: Canvas, w: Float, h: Float, t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBBF7D0.toInt(), 0xFF15803D.toInt()))
        // Classic rural bamboo tea stall (টং দোকান)
        paint.color = 0xFF78350F.toInt()
        canvas.drawRect(w * 0.16f, h * 0.36f, w * 0.84f, h * 0.64f, paint)
        paint.color = 0xFFCBD5E1.toInt()
        path.reset()
        path.moveTo(w * 0.10f, h * 0.37f)
        path.lineTo(w * 0.50f, h * 0.23f)
        path.lineTo(w * 0.90f, h * 0.37f)
        path.close()
        canvas.drawPath(path, paint)
        drawSignboard(canvas, w * 0.50f, h * 0.34f, w * 0.36f, h * 0.058f, 0xFF16A34A.toInt(), 0xFFFACC15.toInt(), "☕ চায়ের টং দোকান", 0xFFFFFFFF.toInt())
        // Rising steam puffs from kettle
        paint.color = 0x99FFFFFF.toInt()
        for (i in 0..3) {
            val sy = h * 0.52f - ((t * 32f + i * 18f) % 58f)
            canvas.drawCircle(w * 0.50f + sin(t * 4f + i) * 8f, sy, 8f + i * 2f, paint)
        }
        // Dirt path ground
        paint.color = 0xFF92400E.toInt()
        canvas.drawRect(0f, h * 0.64f, w, h, paint)
    }

    private fun drawMadrasaClass(canvas: Canvas, w: Float, h: Float, @Suppress("UNUSED_PARAMETER") t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF065F46.toInt(), 0xFF10B981.toInt(), 0xFFD1FAE5.toInt()))
        // Arched emerald classroom wall
        paint.color = 0xFFF0FDF4.toInt()
        canvas.drawRect(w * 0.06f, h * 0.24f, w * 0.94f, h * 0.64f, paint)
        // Chalkboard & arched Islamic window
        paint.color = 0xFF064E3B.toInt()
        canvas.drawRoundRect(RectF(w * 0.24f, h * 0.30f, w * 0.76f, h * 0.52f), 12f, 12f, paint)
        stroke.color = 0xFFFACC15.toInt()
        stroke.strokeWidth = 4f
        canvas.drawRoundRect(RectF(w * 0.24f, h * 0.30f, w * 0.76f, h * 0.52f), 12f, 12f, stroke)
        drawSignboard(canvas, w * 0.50f, h * 0.20f, w * 0.44f, h * 0.062f, 0xFF065F46.toInt(), 0xFFFACC15.toInt(), "☪ মাদ্রাসা ও শিক্ষা", 0xFFFDE047.toInt())
        paint.color = 0xFF047857.toInt()
        canvas.drawRect(0f, h * 0.64f, w, h, paint)
    }

    private fun drawShoppingMall(canvas: Canvas, w: Float, h: Float, t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF312E81.toInt(), 0xFF4F46E5.toInt(), 0xFFF8FAFC.toInt()))
        // Glowing multi-floor glass atrium
        for (floor in 0..2) {
            val fy = h * (0.24f + floor * 0.13f)
            paint.color = 0xFFEEF2FF.toInt()
            canvas.drawRect(0f, fy, w, fy + h * 0.09f, paint)
            paint.color = if ((floor + t.toInt()) % 2 == 0) 0xFFEC4899.toInt() else 0xFF06B6D4.toInt()
            canvas.drawRect(0f, fy + h * 0.09f, w, fy + h * 0.105f, paint)
        }
        drawSignboard(canvas, w * 0.50f, h * 0.17f, w * 0.44f, h * 0.06f, 0xFF1E1B4B.toInt(), 0xFF22D3EE.toInt(), "শপিং মল • MALL", 0xFFFFFFFF.toInt())
        paint.color = 0xFFCBD5E1.toInt()
        canvas.drawRect(0f, h * 0.64f, w, h, paint)
    }

    private fun drawKachaBazaar(canvas: Canvas, w: Float, h: Float, t: Float) {
        gradBg(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFFEF08A.toInt(), 0xFF78350F.toInt()))
        // Colorful vegetable & fish stall canopies
        val stalls = intArrayOf(0xFF16A34A.toInt(), 0xFFDC2626.toInt(), 0xFF0284C7.toInt(), 0xFFF59E0B.toInt())
        val sw = w / 4f
        for (i in 0..3) {
            val sx = i * sw
            paint.color = stalls[i]
            path.reset()
            path.moveTo(sx, h * 0.36f); path.lineTo(sx + sw, h * 0.36f)
            path.lineTo(sx + sw - 10f, h * 0.44f); path.lineTo(sx + 10f, h * 0.44f); path.close()
            canvas.drawPath(path, paint)
            // Vegetable crates below canopy
            paint.color = if (i % 2 == 0) 0xFF22C55E.toInt() else 0xFFEF4444.toInt()
            canvas.drawCircle(sx + sw * 0.35f, h * 0.58f, 18f, paint)
            paint.color = 0xFFFACC15.toInt()
            canvas.drawCircle(sx + sw * 0.65f, h * 0.58f, 16f, paint)
        }
        drawBunting(canvas, w, h * 0.16f, t, stalls)
        paint.color = 0xFF475569.toInt()
        canvas.drawRect(0f, h * 0.62f, w, h, paint)
    }
}
