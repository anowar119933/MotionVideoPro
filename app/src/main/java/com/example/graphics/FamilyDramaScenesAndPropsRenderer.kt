package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.graphics.scenes.ScenePrimitives
import com.example.graphics.scenes.WorldSceneId
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 2D Flat-Vector Bangladeshi Family Drama Storytelling Renderer:
 * - Authentic interiors & locations (Living Room with ceiling fan/photo/clock, Dining/Pati floor mat,
 *   Rural/Gas Kitchen with clay stove & steam, Sickbed Bedroom with mosquito net, Apartment Balcony,
 *   Hospital Ward with saline stand, Village Salish Courtyard, Prayer Room Jaynamaz, Graveyard Reflection)
 * - Auto-triggered Family Story Prop Cards (Ledger book, Empty wallet, Property deed, Medicine/Rx,
 *   Teacup, Travel suitcase, Video call smartphone)
 * - Peeking neighbor edge silhouette (কানাকানি/উঁকি)
 * - Crisp non-wrapping Bengali Timeline & Flashback pill banners ("৫ বছর পর...", "অতীত স্মৃতি", "বাস্তব গল্প")
 */
internal object FamilyDramaScenesAndPropsRenderer {

    private val timelineYearsRegex = Regex("""([0-9০-৯]+\s*(?:বছর|মাস|দিন)\s*(?:পর|আগে)\.{0,3})""")

    private enum class FamilyPropCardType(val labelBn: String) {
        PROPERTY_DEED("জমির দলিল"),
        LEDGER_BOOK("হিসাবের খাতা"),
        EMPTY_WALLET("খালি মানিব্যাগ"),
        MEDICINE_RX("ওষুধ ও প্রেসক্রিপশন"),
        VIDEO_CALL("ভিডিও কল • প্রবাস"),
        SUITCASE("প্রবাসের লাগেজ"),
        TEA_CUP("এক কাপ চা"),
        BLACK_BRIEFCASE("কালো ব্রিফকেস")
    }

    /**
     * Draws rich 2D flat-vector Bangladeshi family drama backgrounds for the 9 home/drama scenes.
     * Returns true when [id] was handled.
     */
    fun drawFamilyScene(
        canvas: Canvas,
        w: Float,
        h: Float,
        id: WorldSceneId,
        t: Float = 0f
    ): Boolean {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (min(w, h) * 0.0055f).coerceIn(2f, 4f)
            color = 0xFF1B1410.toInt()
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        when (id) {
            WorldSceneId.MIDDLE_CLASS_LIVING_ROOM -> {
                // Warm cream wall + terracotta floor
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFFFEF3C7.toInt(), 0xFFFDE68A.toInt(), 0xFFF5D0A9.toInt()))
                p.color = 0xFF92400E.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
                p.color = 0xFFB45309.toInt(); canvas.drawRect(0f, h * 0.68f, w, h * 0.71f, p)
                // Window with teal curtains
                p.color = 0xFFBAE6FD.toInt(); canvas.drawRect(w * 0.08f, h * 0.18f, w * 0.34f, h * 0.46f, p)
                canvas.drawRect(w * 0.08f, h * 0.18f, w * 0.34f, h * 0.46f, ink)
                canvas.drawLine(w * 0.21f, h * 0.18f, w * 0.21f, h * 0.46f, ink)
                p.color = 0xFF0F766E.toInt()
                canvas.drawRoundRect(RectF(w * 0.05f, h * 0.16f, w * 0.12f, h * 0.52f), 8f, 8f, p)
                canvas.drawRoundRect(RectF(w * 0.30f, h * 0.16f, w * 0.37f, h * 0.52f), 8f, 8f, p)
                // Framed family photo on center wall
                p.color = 0xFF78350F.toInt(); canvas.drawRoundRect(RectF(w * 0.44f, h * 0.22f, w * 0.64f, h * 0.38f), 6f, 6f, p)
                p.color = 0xFFE0F2FE.toInt(); canvas.drawRect(w * 0.46f, h * 0.24f, w * 0.62f, h * 0.36f, p)
                p.color = 0xFF1D4ED8.toInt(); canvas.drawCircle(w * 0.51f, h * 0.31f, min(w, h) * 0.022f, p)
                p.color = 0xFFDC2626.toInt(); canvas.drawCircle(w * 0.57f, h * 0.31f, min(w, h) * 0.020f, p)
                // Wall clock on right
                val clockX = w * 0.80f; val clockY = h * 0.26f; val clockR = min(w, h) * 0.058f
                p.color = Color.WHITE; canvas.drawCircle(clockX, clockY, clockR, p)
                canvas.drawCircle(clockX, clockY, clockR, ink)
                canvas.drawLine(clockX, clockY, clockX, clockY - clockR * 0.62f, ink)
                canvas.drawLine(clockX, clockY, clockX + clockR * 0.44f, clockY + clockR * 0.20f, ink)
                // Ceiling fan
                drawCeilingFan(canvas, w * 0.50f, h * 0.08f, min(w, h) * 0.13f, t, p, ink)
                // Cozy wooden sofa + cushions
                val sofaRect = RectF(w * 0.18f, h * 0.55f, w * 0.82f, h * 0.72f)
                p.color = 0xFF0F766E.toInt(); canvas.drawRoundRect(sofaRect, 18f, 18f, p)
                canvas.drawRoundRect(sofaRect, 18f, 18f, ink)
                p.color = 0xFF14B8A6.toInt()
                canvas.drawRoundRect(RectF(w * 0.22f, h * 0.59f, w * 0.48f, h * 0.67f), 10f, 10f, p)
                canvas.drawRoundRect(RectF(w * 0.52f, h * 0.59f, w * 0.78f, h * 0.67f), 10f, 10f, p)
                p.color = 0xFFFACC15.toInt()
                canvas.drawRoundRect(RectF(w * 0.24f, h * 0.56f, w * 0.34f, h * 0.64f), 8f, 8f, p)
                canvas.drawRoundRect(RectF(w * 0.66f, h * 0.56f, w * 0.76f, h * 0.64f), 8f, 8f, p)
            }

            WorldSceneId.DINING_TABLE_FLOOR_MAT -> {
                // Warm dining room wall + tile floor
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFFFFFBEB.toInt(), 0xFFFEF3C7.toInt(), 0xFFE7E5E4.toInt()))
                p.color = 0xFFD6D3D1.toInt(); canvas.drawRect(0f, h * 0.60f, w, h, p)
                // Traditional woven floor mat (পাটি) with red/green stripes
                val matRect = RectF(w * 0.08f, h * 0.68f, w * 0.92f, h * 0.92f)
                p.color = 0xFFEAB308.toInt(); canvas.drawRoundRect(matRect, 12f, 12f, p)
                canvas.drawRoundRect(matRect, 12f, 12f, ink)
                s.color = 0xFFDC2626.toInt(); s.strokeWidth = 6f
                canvas.drawLine(w * 0.10f, h * 0.73f, w * 0.90f, h * 0.73f, s)
                canvas.drawLine(w * 0.10f, h * 0.87f, w * 0.90f, h * 0.87f, s)
                // Wooden dining table in center-back
                p.color = 0xFF78350F.toInt()
                canvas.drawRoundRect(RectF(w * 0.18f, h * 0.50f, w * 0.82f, h * 0.56f), 8f, 8f, p)
                canvas.drawRect(w * 0.24f, h * 0.56f, w * 0.28f, h * 0.70f, p)
                canvas.drawRect(w * 0.72f, h * 0.56f, w * 0.76f, h * 0.70f, p)
                // Rice plates, curry bowls & water jug
                p.color = Color.WHITE
                canvas.drawOval(RectF(w * 0.28f, h * 0.45f, w * 0.40f, h * 0.51f), p)
                canvas.drawOval(RectF(w * 0.60f, h * 0.45f, w * 0.72f, h * 0.51f), p)
                p.color = 0xFFF97316.toInt()
                canvas.drawOval(RectF(w * 0.45f, h * 0.44f, w * 0.55f, h * 0.50f), p)
                p.color = 0xFF38BDF8.toInt()
                canvas.drawRoundRect(RectF(w * 0.48f, h * 0.36f, w * 0.54f, h * 0.46f), 6f, 6f, p)
                // Hanging warm ceiling lamp
                s.color = 0xFF334155.toInt(); s.strokeWidth = 4f
                canvas.drawLine(w * 0.50f, 0f, w * 0.50f, h * 0.16f, s)
                p.color = 0xFFF59E0B.toInt(); canvas.drawArc(RectF(w * 0.42f, h * 0.14f, w * 0.58f, h * 0.24f), 180f, 180f, true, p)
                p.color = 0x44FEF08A; canvas.drawCircle(w * 0.50f, h * 0.22f, min(w, h) * 0.14f, p)
            }

            WorldSceneId.MODERN_RURAL_KITCHEN -> {
                // Warm kitchen wall + earth/tiled floor
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFFFEF3C7.toInt(), 0xFFFED7AA.toInt(), 0xFFFDBA74.toInt()))
                p.color = 0xFF78350F.toInt(); canvas.drawRect(0f, h * 0.64f, w, h, p)
                // Shelf with spice jars & aluminum pots
                p.color = 0xFF451A03.toInt(); canvas.drawRect(w * 0.10f, h * 0.26f, w * 0.90f, h * 0.30f, p)
                val jarColors = intArrayOf(0xFFDC2626.toInt(), 0xFFFACC15.toInt(), 0xFF16A34A.toInt(), 0xFFCBD5E1.toInt(), 0xFF38BDF8.toInt())
                for (i in jarColors.indices) {
                    val jx = w * (0.16f + i * 0.15f)
                    p.color = jarColors[i]
                    canvas.drawRoundRect(RectF(jx, h * 0.18f, jx + w * 0.09f, h * 0.26f), 6f, 6f, p)
                    canvas.drawRoundRect(RectF(jx, h * 0.18f, jx + w * 0.09f, h * 0.26f), 6f, 6f, ink)
                }
                // Traditional clay stove (মাটির চুলা) on left with glowing fire & pot
                p.color = 0xFFB45309.toInt()
                val stoveRect = RectF(w * 0.18f, h * 0.56f, w * 0.54f, h * 0.72f)
                canvas.drawRoundRect(stoveRect, 14f, 14f, p)
                canvas.drawRoundRect(stoveRect, 14f, 14f, ink)
                val flameFlicker = 1f + sin(t * 9f) * 0.12f
                p.color = 0xFFEF4444.toInt()
                canvas.drawOval(RectF(w * 0.28f, h * 0.61f, w * 0.44f, h * 0.70f), p)
                p.color = 0xFFFACC15.toInt()
                canvas.drawOval(RectF(w * 0.31f, h * (0.63f - 0.01f * flameFlicker), w * 0.41f, h * 0.69f), p)
                // Cooking pot (পাতিল) + gentle steam puffs
                p.color = 0xFFCBD5E1.toInt()
                canvas.drawRoundRect(RectF(w * 0.26f, h * 0.45f, w * 0.46f, h * 0.58f), 14f, 14f, p)
                canvas.drawRoundRect(RectF(w * 0.26f, h * 0.45f, w * 0.46f, h * 0.58f), 14f, 14f, ink)
                p.color = 0x66FFFFFF
                for (i in 0..2) {
                    val sy = h * (0.41f - ((t * 0.4f + i * 0.33f) % 1f) * 0.14f)
                    val sx = w * (0.31f + i * 0.05f) + sin(t * 2f + i) * 8f
                    canvas.drawCircle(sx, sy, min(w, h) * 0.025f, p)
                }
                // Gas counter stove on right side
                p.color = 0xFF334155.toInt(); canvas.drawRect(w * 0.60f, h * 0.56f, w * 0.90f, h * 0.62f, p)
                p.color = 0xFF0EA5E9.toInt(); canvas.drawCircle(w * 0.70f, h * 0.55f, 8f, p)
                canvas.drawCircle(w * 0.80f, h * 0.55f, 8f, p)
            }

            WorldSceneId.SICKBED_BEDROOM -> {
                // Dim emotional bedroom palette
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF1E293B.toInt(), 0xFF334155.toInt(), 0xFF475569.toInt()))
                p.color = 0xFF1F2937.toInt(); canvas.drawRect(0f, h * 0.66f, w, h, p)
                // Night window with soft moonlight
                p.color = 0xFF0F172A.toInt(); canvas.drawRect(w * 0.10f, h * 0.16f, w * 0.30f, h * 0.40f, p)
                ScenePrimitives.moon(canvas, w * 0.22f, h * 0.24f, min(w, h) * 0.032f, 0xFF0F172A.toInt())
                // Wooden bed + blanket
                p.color = 0xFF78350F.toInt()
                canvas.drawRect(w * 0.14f, h * 0.52f, w * 0.18f, h * 0.74f, p)
                canvas.drawRect(w * 0.66f, h * 0.56f, w * 0.70f, h * 0.74f, p)
                p.color = 0xFFF1F5F9.toInt(); canvas.drawRoundRect(RectF(w * 0.16f, h * 0.56f, w * 0.68f, h * 0.69f), 10f, 10f, p)
                p.color = 0xFF1D4ED8.toInt(); canvas.drawRoundRect(RectF(w * 0.28f, h * 0.57f, w * 0.68f, h * 0.69f), 10f, 10f, p)
                // Translucent mosquito net canopy (মশারি)
                val netPath = Path().apply {
                    moveTo(w * 0.16f, h * 0.28f); lineTo(w * 0.68f, h * 0.28f)
                    lineTo(w * 0.68f, h * 0.60f); lineTo(w * 0.16f, h * 0.60f); close()
                }
                p.color = 0x38E0F2FE; canvas.drawPath(netPath, p)
                s.color = 0x88BAE6FD.toInt(); s.strokeWidth = 2.5f; canvas.drawPath(netPath, s)
                // Side table with medicine strips & water glass
                p.color = 0xFF92400E.toInt(); canvas.drawRect(w * 0.72f, h * 0.56f, w * 0.90f, h * 0.74f, p)
                p.color = 0xFFDC2626.toInt(); canvas.drawRect(w * 0.74f, h * 0.52f, w * 0.81f, h * 0.56f, p)
                p.color = 0xFF7DD3FC.toInt(); canvas.drawRect(w * 0.83f, h * 0.50f, w * 0.88f, h * 0.56f, p)
                // Wall calendar
                p.color = Color.WHITE; canvas.drawRect(w * 0.74f, h * 0.18f, w * 0.88f, h * 0.34f, p)
                p.color = 0xFFDC2626.toInt(); canvas.drawRect(w * 0.74f, h * 0.18f, w * 0.88f, h * 0.23f, p)
            }

            WorldSceneId.CITY_APARTMENT_BALCONY -> {
                // Golden-blue urban evening sky
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0369A1.toInt(), 0xFF38BDF8.toInt(), 0xFFFDE68A.toInt()))
                // City skyline towers seen from balcony
                for (i in 0..5) {
                    val tx = w * (0.04f + i * 0.17f)
                    val th = h * (0.30f + (i % 3) * 0.11f)
                    ScenePrimitives.skyscraper(canvas, tx, h * 0.70f, w * 0.14f, th, 0xFF334155.toInt(), 0xFFFEF08A.toInt(), i + 1)
                }
                // Apartment balcony floor & steel railing
                p.color = 0xFFE2E8F0.toInt(); canvas.drawRect(0f, h * 0.72f, w, h, p)
                s.color = 0xFF1E293B.toInt(); s.strokeWidth = 6f
                canvas.drawLine(0f, h * 0.58f, w, h * 0.58f, s)
                canvas.drawLine(0f, h * 0.72f, w, h * 0.72f, s)
                s.strokeWidth = 3.5f
                for (i in 0..10) {
                    val rx = i * (w / 10f)
                    canvas.drawLine(rx, h * 0.58f, rx, h * 0.72f, s)
                }
                // Potted plant on balcony corner
                p.color = 0xFFB45309.toInt(); canvas.drawRoundRect(RectF(w * 0.82f, h * 0.68f, w * 0.92f, h * 0.78f), 6f, 6f, p)
                p.color = 0xFF16A34A.toInt(); canvas.drawCircle(w * 0.87f, h * 0.63f, min(w, h) * 0.055f, p)
            }

            WorldSceneId.HOSPITAL_CLINIC -> {
                // Clean sterile hospital ward interior with ICU/saline drip stand
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFFE0F2FE.toInt(), 0xFFF0F9FF.toInt(), 0xFFE2E8F0.toInt()))
                p.color = 0xFF94A3B8.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
                // Red medical cross emblem + ICU sign strip
                p.color = 0xFFDC2626.toInt()
                canvas.drawRoundRect(RectF(w * 0.40f, h * 0.14f, w * 0.60f, h * 0.23f), 8f, 8f, p)
                p.color = Color.WHITE
                p.textAlign = Paint.Align.CENTER; p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                p.textSize = min(w, h) * 0.045f
                canvas.drawText("ICU", w * 0.50f, h * 0.205f, p)
                // Saline drip stand (স্যালাইন স্ট্যান্ড)
                s.color = 0xFF475569.toInt(); s.strokeWidth = 6f
                canvas.drawLine(w * 0.24f, h * 0.26f, w * 0.24f, h * 0.74f, s)
                canvas.drawLine(w * 0.18f, h * 0.74f, w * 0.30f, h * 0.74f, s)
                p.color = 0xFFBAE6FD.toInt()
                canvas.drawRoundRect(RectF(w * 0.19f, h * 0.30f, w * 0.29f, h * 0.44f), 8f, 8f, p)
                canvas.drawRoundRect(RectF(w * 0.19f, h * 0.30f, w * 0.29f, h * 0.44f), 8f, 8f, ink)
                // Hospital bed
                p.color = 0xFFCBD5E1.toInt(); canvas.drawRect(w * 0.30f, h * 0.54f, w * 0.80f, h * 0.70f, p)
                p.color = 0xFF0EA5E9.toInt(); canvas.drawRoundRect(RectF(w * 0.32f, h * 0.50f, w * 0.78f, h * 0.60f), 10f, 10f, p)
                // ECG heart-rate monitor
                p.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(RectF(w * 0.76f, h * 0.26f, w * 0.94f, h * 0.42f), 8f, 8f, p)
                s.color = 0xFF22C55E.toInt(); s.strokeWidth = 4f
                val pulse = Path().apply {
                    moveTo(w * 0.78f, h * 0.35f); lineTo(w * 0.82f, h * 0.35f)
                    lineTo(w * 0.84f, h * 0.29f); lineTo(w * 0.86f, h * 0.39f)
                    lineTo(w * 0.88f, h * 0.35f); lineTo(w * 0.92f, h * 0.35f)
                }
                canvas.drawPath(pulse, s)
            }

            WorldSceneId.SALISH_COURTYARD -> {
                // Village courtyard under big shady banyan tree for পারিবারিক সালিশ
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0EA5E9.toInt(), 0xFFBAE6FD.toInt(), 0xFFFEF3C7.toInt()))
                p.color = 0xFF92400E.toInt(); canvas.drawRect(0f, h * 0.62f, w, h, p)
                // Shady banyan tree trunk & canopy
                p.color = 0xFF78350F.toInt(); canvas.drawRect(w * 0.44f, h * 0.32f, w * 0.56f, h * 0.66f, p)
                p.color = 0xFF15803D.toInt()
                canvas.drawCircle(w * 0.50f, h * 0.24f, min(w, h) * 0.22f, p)
                canvas.drawCircle(w * 0.30f, h * 0.28f, min(w, h) * 0.16f, p)
                canvas.drawCircle(w * 0.70f, h * 0.28f, min(w, h) * 0.16f, p)
                // Village houses faintly behind
                ScenePrimitives.tinShedHouse(canvas, w * 0.14f, h * 0.62f, w * 0.20f, h * 0.12f, 0xFF94A3B8.toInt(), 0xFF78350F.toInt())
                ScenePrimitives.tinShedHouse(canvas, w * 0.86f, h * 0.62f, w * 0.20f, h * 0.12f, 0xFF94A3B8.toInt(), 0xFF78350F.toInt())
                // Wooden benches/chairs arranged in arbitration circle
                p.color = 0xFF451A03.toInt()
                canvas.drawRoundRect(RectF(w * 0.32f, h * 0.60f, w * 0.68f, h * 0.66f), 6f, 6f, p)
                canvas.drawRoundRect(RectF(w * 0.12f, h * 0.66f, w * 0.30f, h * 0.72f), 6f, 6f, p)
                canvas.drawRoundRect(RectF(w * 0.70f, h * 0.66f, w * 0.88f, h * 0.72f), 6f, 6f, p)
            }

            WorldSceneId.PRAYER_ROOM_JAYNAMAZ -> {
                // Peaceful emerald prayer room with warm crescent window light
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF064E3B.toInt(), 0xFF065F46.toInt(), 0xFF10B981.toInt()))
                p.color = 0xFF047857.toInt(); canvas.drawRect(0f, h * 0.64f, w, h, p)
                // Arched window with moonlight glow
                val arch = RectF(w * 0.38f, h * 0.14f, w * 0.62f, h * 0.48f)
                p.color = 0xFF022C22.toInt(); canvas.drawRoundRect(arch, w * 0.12f, w * 0.12f, p)
                ScenePrimitives.moon(canvas, w * 0.50f, h * 0.27f, min(w, h) * 0.055f, 0xFF022C22.toInt())
                // Soft beam of light falling onto Jaynamaz
                p.color = 0x26FEF08A
                val beam = Path().apply {
                    moveTo(w * 0.40f, h * 0.46f); lineTo(w * 0.60f, h * 0.46f)
                    lineTo(w * 0.78f, h * 0.90f); lineTo(w * 0.22f, h * 0.90f); close()
                }
                canvas.drawPath(beam, p)
                // Prayer mat (জায়নামাজ)
                val mat = Path().apply {
                    moveTo(w * 0.34f, h * 0.66f); lineTo(w * 0.66f, h * 0.66f)
                    lineTo(w * 0.78f, h * 0.90f); lineTo(w * 0.22f, h * 0.90f); close()
                }
                p.color = 0xFF022C22.toInt(); canvas.drawPath(mat, p)
                s.color = 0xFFFACC15.toInt(); s.strokeWidth = 5f; canvas.drawPath(mat, s)
            }

            WorldSceneId.GRAVEYARD_REFLECTION -> {
                // Quiet dusk sky for reflection/remembrance scenes
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF334155.toInt(), 0xFF94A3B8.toInt()))
                p.color = 0xFF14532D.toInt(); canvas.drawRect(0f, h * 0.66f, w, h, p)
                ScenePrimitives.moon(canvas, w * 0.78f, h * 0.20f, min(w, h) * 0.055f, 0xFF0F172A.toInt())
                // Tall cypress silhouettes swaying softly
                val sway = sin(t * 1.1f) * 5f
                p.color = 0xFF052E16.toInt()
                for (tx in floatArrayOf(0.14f, 0.24f, 0.78f, 0.88f)) {
                    val tree = Path().apply {
                        moveTo(w * tx + sway, h * 0.32f)
                        quadTo(w * (tx - 0.06f), h * 0.54f, w * (tx - 0.03f), h * 0.70f)
                        lineTo(w * (tx + 0.03f), h * 0.70f)
                        quadTo(w * (tx + 0.06f), h * 0.54f, w * tx + sway, h * 0.32f)
                        close()
                    }
                    canvas.drawPath(tree, p)
                }
                // Respectful serene stone path & soft lantern glow
                p.color = 0xFF475569.toInt()
                val pathStrip = Path().apply {
                    moveTo(w * 0.44f, h * 0.66f); lineTo(w * 0.56f, h * 0.66f)
                    lineTo(w * 0.66f, h); lineTo(w * 0.34f, h); close()
                }
                canvas.drawPath(pathStrip, p)
                p.color = 0x44FEF08A; canvas.drawCircle(w * 0.50f, h * 0.62f, min(w, h) * 0.16f, p)
                // Simple respectful earthen mounds behind path
                p.color = 0xFF3F6212.toInt()
                canvas.drawRoundRect(RectF(w * 0.26f, h * 0.69f, w * 0.38f, h * 0.76f), 14f, 14f, p)
                canvas.drawRoundRect(RectF(w * 0.62f, h * 0.69f, w * 0.74f, h * 0.76f), 14f, 14f, p)
            }

            WorldSceneId.MANSION_GATE_SECURITY -> {
                // Night/dusk rich mansion exterior with grand iron gate & security guard booth
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A5F.toInt(), 0xFF334155.toInt()))
                p.color = 0xFF1E293B.toInt(); canvas.drawRect(0f, h * 0.72f, w, h, p)
                // Luxury mansion silhouette glowing warmly behind gate
                p.color = 0xFF334155.toInt(); canvas.drawRect(w * 0.20f, h * 0.24f, w * 0.82f, h * 0.64f, p)
                p.color = 0xFFFEF08A.toInt()
                for (r in 0..1) {
                    for (c in 0..2) {
                        canvas.drawRoundRect(
                            RectF(w * (0.26f + c * 0.18f), h * (0.31f + r * 0.14f), w * (0.36f + c * 0.18f), h * (0.40f + r * 0.14f)),
                            4f, 4f, p
                        )
                    }
                }
                // Tall brick boundary pillars
                p.color = 0xFF7C2D12.toInt()
                canvas.drawRect(w * 0.08f, h * 0.30f, w * 0.19f, h * 0.74f, p)
                canvas.drawRect(w * 0.81f, h * 0.30f, w * 0.92f, h * 0.74f, p)
                p.color = 0xFFFACC15.toInt()
                canvas.drawCircle(w * 0.135f, h * 0.27f, min(w, h) * 0.032f, p)
                canvas.drawCircle(w * 0.865f, h * 0.27f, min(w, h) * 0.032f, p)
                p.color = 0x44FEF08A
                canvas.drawCircle(w * 0.135f, h * 0.27f, min(w, h) * 0.08f, p)
                canvas.drawCircle(w * 0.865f, h * 0.27f, min(w, h) * 0.08f, p)
                // Grand wrought iron gate bars
                s.color = 0xFF0F172A.toInt(); s.strokeWidth = 6f
                canvas.drawRect(w * 0.19f, h * 0.36f, w * 0.81f, h * 0.74f, s)
                for (i in 1..9) {
                    val bx = w * (0.19f + i * 0.062f)
                    canvas.drawLine(bx, h * 0.36f, bx, h * 0.74f, s)
                }
                canvas.drawLine(w * 0.19f, h * 0.48f, w * 0.81f, h * 0.48f, s)
                canvas.drawLine(w * 0.19f, h * 0.62f, w * 0.81f, h * 0.62f, s)
                // Guard booth on left
                p.color = 0xFF475569.toInt(); canvas.drawRect(w * 0.02f, h * 0.46f, w * 0.14f, h * 0.74f, p)
                p.color = 0xFF0284C7.toInt(); canvas.drawRect(w * 0.035f, h * 0.50f, w * 0.125f, h * 0.60f, p)
            }

            WorldSceneId.LUXURY_DRAWING_ROOM_PARTY -> {
                // Grand warm golden luxury mansion interior with chandelier & party bokeh
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF451A03.toInt(), 0xFF78350F.toInt(), 0xFFB45309.toInt()))
                // Polished marble floor
                p.color = 0xFFE7E5E4.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
                p.color = 0xFFD6D3D1.toInt(); canvas.drawRect(0f, h * 0.68f, w, h * 0.71f, p)
                // Tall glass curtains & golden wall trim
                p.color = 0xFF1E293B.toInt(); canvas.drawRect(w * 0.12f, h * 0.16f, w * 0.42f, h * 0.54f, p)
                p.color = 0xFF991B1B.toInt()
                canvas.drawRoundRect(RectF(w * 0.08f, h * 0.14f, w * 0.16f, h * 0.60f), 8f, 8f, p)
                canvas.drawRoundRect(RectF(w * 0.38f, h * 0.14f, w * 0.46f, h * 0.60f), 8f, 8f, p)
                // Grand glowing golden chandelier
                s.color = 0xFFFACC15.toInt(); s.strokeWidth = 4f
                canvas.drawLine(w * 0.52f, 0f, w * 0.52f, h * 0.16f, s)
                canvas.drawArc(RectF(w * 0.36f, h * 0.12f, w * 0.68f, h * 0.24f), 0f, 180f, false, s)
                for (i in 0..4) {
                    val lx = w * (0.38f + i * 0.07f)
                    p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(lx, h * 0.18f, min(w, h) * 0.018f, p)
                    p.color = 0x44FACC15; canvas.drawCircle(lx, h * 0.18f, min(w, h) * 0.045f, p)
                }
                // Warm party bokeh lights
                for (i in 0..5) {
                    p.color = if (i % 2 == 0) 0x33FACC15 else 0x33F43F5E
                    canvas.drawCircle(w * (0.18f + i * 0.13f), h * (0.28f + (i % 2) * 0.10f), min(w, h) * 0.045f, p)
                }
                // Plush crimson royal sofa & golden table
                val sofa = RectF(w * 0.18f, h * 0.54f, w * 0.84f, h * 0.72f)
                p.color = 0xFF881337.toInt(); canvas.drawRoundRect(sofa, 18f, 18f, p)
                canvas.drawRoundRect(sofa, 18f, 18f, ink)
                p.color = 0xFFFACC15.toInt()
                canvas.drawRoundRect(RectF(w * 0.26f, h * 0.57f, w * 0.36f, h * 0.66f), 8f, 8f, p)
                canvas.drawRoundRect(RectF(w * 0.66f, h * 0.57f, w * 0.76f, h * 0.66f), 8f, 8f, p)
            }

            WorldSceneId.DARK_RAINY_ALLEY -> {
                // Moody cinematic midnight alley with warm flickering streetlamp cone & wet pavement
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF020617.toInt(), 0xFF0F172A.toInt(), 0xFF1E293B.toInt()))
                // Left & right converging alley walls
                p.color = 0xFF1E293B.toInt()
                val leftWall = Path().apply {
                    moveTo(0f, 0f); lineTo(w * 0.26f, h * 0.26f); lineTo(w * 0.26f, h * 0.66f); lineTo(0f, h * 0.84f); close()
                }
                val rightWall = Path().apply {
                    moveTo(w, 0f); lineTo(w * 0.74f, h * 0.26f); lineTo(w * 0.74f, h * 0.66f); lineTo(w, h * 0.84f); close()
                }
                canvas.drawPath(leftWall, p)
                canvas.drawPath(rightWall, p)
                // Wet reflective asphalt alley floor
                p.color = 0xFF0B1120.toInt(); canvas.drawRect(0f, h * 0.66f, w, h, p)
                // Streetlamp pole + warm dramatic light cone
                val lampX = w * 0.70f; val lampY = h * 0.26f
                s.color = 0xFF475569.toInt(); s.strokeWidth = 7f
                canvas.drawLine(lampX, h * 0.70f, lampX, lampY, s)
                canvas.drawLine(lampX, lampY, lampX - w * 0.08f, lampY, s)
                val cone = Path().apply {
                    moveTo(lampX - w * 0.08f, lampY)
                    lineTo(lampX - w * 0.34f, h * 0.88f)
                    lineTo(lampX + w * 0.14f, h * 0.88f)
                    close()
                }
                p.shader = LinearGradient(
                    lampX - w * 0.08f, lampY, lampX - w * 0.08f, h * 0.88f,
                    0x66FEF08A, 0x05FEF08A, Shader.TileMode.CLAMP
                )
                canvas.drawPath(cone, p)
                p.shader = null
                p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(lampX - w * 0.08f, lampY, min(w, h) * 0.024f, p)
                // Soft puddle reflections on ground
                p.color = 0x33FDE047
                canvas.drawOval(RectF(w * 0.36f, h * 0.76f, w * 0.70f, h * 0.84f), p)
            }

            else -> return false
        }
        return true
    }

    private fun drawCeilingFan(canvas: Canvas, cx: Float, cy: Float, r: Float, t: Float, p: Paint, ink: Paint) {
        ink.strokeWidth = 3f
        canvas.drawLine(cx, 0f, cx, cy, ink)
        val spin = t * 5f
        p.color = 0xFF475569.toInt()
        for (i in 0..2) {
            val ang = spin + i * (2f * PI.toFloat() / 3f)
            val bx = cx + cos(ang) * r
            val by = cy + sin(ang) * r * 0.28f
            canvas.drawLine(cx, cy, bx, by, ink)
            canvas.drawCircle(bx, by, r * 0.12f, p)
        }
        p.color = 0xFFCBD5E1.toInt(); canvas.drawCircle(cx, cy, r * 0.18f, p)
        canvas.drawCircle(cx, cy, r * 0.18f, ink)
    }

    /**
     * Auto-draws a crisp Family Story Prop Card in the upper-right of the visual stage
     * whenever the script mentions family drama items (ledger, wallet, deed, medicine, teacup, suitcase, video call).
     */
    fun drawFamilyPropCard(
        canvas: Canvas,
        stageRect: RectF,
        fullContext: String,
        tf: Typeface,
        progress: Float,
        t: Float
    ) {
        val lower = fullContext.lowercase()
        val prop = when {
            listOf("ব্রিফকেস", "কালো ব্রিফকেস", "কালো ব্যাগ", "briefcase", "black briefcase").any { lower.contains(it) } -> FamilyPropCardType.BLACK_BRIEFCASE
            listOf("দলিল", "জমির দলিল", "property deed", "deed").any { lower.contains(it) } -> FamilyPropCardType.PROPERTY_DEED
            listOf("হিসাবের খাতা", "খাতা", "হিসাব", "ledger").any { lower.contains(it) } -> FamilyPropCardType.LEDGER_BOOK
            listOf("খালি মানিব্যাগ", "মানিব্যাগ", "পকেট খালি", "empty wallet").any { lower.contains(it) } -> FamilyPropCardType.EMPTY_WALLET
            listOf("ওষুধ", "প্রেসক্রিপশন", "ট্যাবলেট", "কিডনি", "অপারেশন", "চিকিৎসা", "medicine", "prescription", "kidney", "operation").any { lower.contains(it) } -> FamilyPropCardType.MEDICINE_RX
            listOf("ভিডিও কল", "video call").any { lower.contains(it) } -> FamilyPropCardType.VIDEO_CALL
            listOf("লাগেজ", "সুটকেস", "suitcase", "luggage").any { lower.contains(it) } -> FamilyPropCardType.SUITCASE
            listOf("এক কাপ চা", "চায়ের কাপ", "চায়ের কাপ", "teacup").any { lower.contains(it) } -> FamilyPropCardType.TEA_CUP
            else -> return
        }

        val cw = (stageRect.width() * 0.44f).coerceIn(126f, 210f)
        val ch = (stageRect.height() * 0.34f).coerceIn(72f, 118f)
        val pop = (progress / 0.22f).coerceIn(0f, 1f)
        val bob = sin(t * 2.8f) * 3f
        val left = stageRect.right - cw - 8f
        val top = stageRect.top + 8f + bob
        val rect = RectF(left, top, left + cw, top + ch)

        canvas.save()
        canvas.scale(0.8f + 0.2f * pop, 0.8f + 0.2f * pop, rect.centerX(), rect.centerY())

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val ink = CartoonCharacterFeatures.inkPaint((min(cw, ch) * 0.03f).coerceIn(2f, 3.2f))
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        // Warm cream card backdrop (dark gold suspense card for black briefcase)
        val isMystery = prop == FamilyPropCardType.BLACK_BRIEFCASE
        p.shader = LinearGradient(
            rect.left, rect.top, rect.right, rect.bottom,
            if (isMystery) 0xFF0F172A.toInt() else 0xFFFFFBEB.toInt(),
            if (isMystery) 0xFF334155.toInt() else 0xFFFEF3C7.toInt(),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(rect, 14f, 14f, p)
        p.shader = null
        canvas.drawRoundRect(rect, 14f, 14f, ink)

        val propEnum = when (prop) {
            FamilyPropCardType.BLACK_BRIEFCASE -> FullBodyCharacterRig.PropType.BRIEFCASE
            FamilyPropCardType.PROPERTY_DEED -> FullBodyCharacterRig.PropType.PROPERTY_DEED
            FamilyPropCardType.LEDGER_BOOK -> FullBodyCharacterRig.PropType.LEDGER_BOOK
            FamilyPropCardType.EMPTY_WALLET -> FullBodyCharacterRig.PropType.EMPTY_WALLET
            FamilyPropCardType.MEDICINE_RX -> FullBodyCharacterRig.PropType.MEDICINE_PRESCRIPTION
            FamilyPropCardType.VIDEO_CALL -> FullBodyCharacterRig.PropType.VIDEO_CALL_PHONE
            FamilyPropCardType.SUITCASE -> FullBodyCharacterRig.PropType.SUITCASE_LUGGAGE
            FamilyPropCardType.TEA_CUP -> FullBodyCharacterRig.PropType.TEA_CUP
        }
        CartoonCharacterFeatures.drawOutlinedProp(
            canvas, propEnum, rect.centerX(), rect.top + ch * 0.42f, min(cw, ch) * 0.52f, p, ink, stroke
        )
        if (isMystery && listOf("কী ছিল", "ভেতরে", "রহস্য", "জানতে", "mystery", "inside").any { lower.contains(it) }) {
            p.color = 0xFFFACC15.toInt()
            p.textAlign = Paint.Align.CENTER
            p.typeface = Typeface.create(tf, Typeface.BOLD)
            p.textSize = (ch * 0.28f).coerceIn(16f, 28f)
            canvas.drawText("?", rect.centerX(), rect.top + ch * 0.48f, p)
        }

        p.color = if (isMystery) 0xFFFEF08A.toInt() else 0xFF1E293B.toInt()
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create(tf, Typeface.BOLD)
        p.textSize = (ch * 0.165f).coerceIn(11f, 18f)
        canvas.drawText(prop.labelBn, rect.centerX(), rect.bottom - ch * 0.12f, p)
        canvas.restore()
    }

    /**
     * Subtle peeking cartoon neighbor/doorway cue on stage edge when script mentions gossip/peeking.
     */
    fun drawPeekingNeighborHint(
        canvas: Canvas,
        stageRect: RectF,
        fullContext: String,
        t: Float
    ) {
        val lower = fullContext.lowercase()
        val shouldPeek = listOf("প্রতিবেশী", "উঁকি", "কানাকানি", "পাশের বাড়ি", "পাশের বাড়ি", "gossip", "peek").any { lower.contains(it) }
        if (!shouldPeek) return
        val peek = sin(t * 2.2f) * 8f
        val r = (min(stageRect.width(), stageRect.height()) * 0.085f).coerceIn(16f, 34f)
        val cx = stageRect.left + r * 0.55f + peek
        val cy = stageRect.top + stageRect.height() * 0.40f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val ink = CartoonCharacterFeatures.inkPaint(2.4f)
        CartoonCharacterFeatures.drawOutlinedCircle(canvas, cx, cy, r, 0xFFECBB90.toInt(), p, ink)
        p.color = 0xFF1B1410.toInt()
        canvas.drawCircle(cx + r * 0.25f, cy - r * 0.12f, r * 0.14f, p)
        canvas.drawCircle(cx + r * 0.62f, cy - r * 0.12f, r * 0.14f, p)
    }

    /**
     * Draws a crisp non-wrapping Bengali timeline/flashback pill banner at top-center
     * (e.g. "৫ বছর পর...", "অতীত স্মৃতি", "বাস্তব গল্প").
     */
    fun drawTimelineFlashbackBadge(
        canvas: Canvas,
        w: Float,
        h: Float,
        text: String,
        tf: Typeface,
        progress: Float
    ): Boolean {
        val lower = text.lowercase()
        val timeMatch = timelineYearsRegex.find(text)?.value?.trim()
        val label = when {
            timeMatch != null -> timeMatch
            listOf("পরবর্তী পর্ব", "পরের পর্ব", "আগামীকাল আমাদের", "next episode", "part 2", "coming soon").any { lower.contains(it) } -> "পরবর্তী পর্ব আসছে..."
            listOf("অতীত স্মৃতি", "ফ্ল্যাশব্যাক", "flashback", "পুরনো দিন").any { lower.contains(it) } -> "অতীত স্মৃতি"
            listOf("বাস্তব গল্প", "সত্য ঘটনা", "true story").any { lower.contains(it) } -> "বাস্তব গল্প"
            listOf("পারিবারিক গল্প", "family drama", "family story").any { lower.contains(it) } -> "পারিবারিক গল্প"
            listOf("দুঃখজনক পরিণতি", "করুণ পরিণতি").any { lower.contains(it) } -> "করুণ পরিণতি"
            else -> return false
        }

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.typeface = Typeface.create(tf, Typeface.BOLD)
        p.textSize = (min(w, h) * 0.036f).coerceIn(14f, 24f)
        p.textAlign = Paint.Align.CENTER

        val textW = p.measureText(label)
        val padH = p.textSize * 0.9f
        val pillW = (textW + padH * 2f).coerceAtMost(w * 0.72f)
        val pillH = p.textSize * 1.9f
        val topY = h * 0.032f
        val rect = RectF((w - pillW) * 0.5f, topY, (w + pillW) * 0.5f, topY + pillH)

        val alpha = ((progress / 0.16f).coerceIn(0f, 1f) * 255).toInt()
        p.color = Color.argb(alpha, 15, 23, 42)
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, p)
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(alpha, 250, 204, 21)
        }
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, border)
        p.color = Color.argb(alpha, 254, 240, 138)
        val fm = p.fontMetrics
        val textY = rect.centerY() - (fm.ascent + fm.descent) * 0.5f
        canvas.drawText(label, rect.centerX(), textY, p)
        return true
    }
}
