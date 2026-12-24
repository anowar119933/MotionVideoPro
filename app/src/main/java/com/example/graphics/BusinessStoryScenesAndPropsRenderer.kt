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
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 2D Flat-Vector Business Success, Failure, Comeback & Growth Guide Renderer:
 * - 4-Stage Business Scene Backgrounds (Startup Empty Shop, Closed Shutter Loss Shop,
 *   Wholesale Bazaar/Warehouse, Crowded Showroom/Factory, Business Formula Sunburst Explainer)
 * - Auto-triggered Business Props & Charts Card (Red Loss Graph, Green Profit Rocket,
 *   Glowing Lightbulb Idea, Empty Wallet vs Cash Bundle, Ledger Book, Checkmark/Cross)
 * - Animated rain mood overlay on business loss / closed-shutter scenes
 * - Crisp non-wrapping Bengali pill stage banners ("স্বপ্ন ও পরিকল্পনা", "ব্যর্থতা ও লোকসান",
 *   "ঘুরে দাঁড়ানো", "সফলতা ও বিজয়", "সাফল্যের সূত্র")
 */
internal object BusinessStoryScenesAndPropsRenderer {

    private enum class BusinessPropCardType(val labelBn: String, val badgeColor: Int) {
        LOSS_GRAPH("লোকসান ও ক্ষতি", 0xFFDC2626.toInt()),
        PROFIT_ROCKET("লাভ ও প্রবৃদ্ধি", 0xFF16A34A.toInt()),
        IDEA_BULB("নতুন আইডিয়া", 0xFFEAB308.toInt()),
        RIGHT_STRATEGY("সঠিক কৌশল", 0xFF15803D.toInt()),
        WRONG_DECISION("ভুল সিদ্ধান্ত", 0xFFB91C1C.toInt()),
        LOAN_FILE("ঋণ ও ইনভয়েস", 0xFF1D4ED8.toInt()),
        DELIVERY_PARCEL("অর্ডার ডেলিভারি", 0xFFD97706.toInt())
    }

    /**
     * Draws detailed 2D flat-vector business scenes for all 5 business WorldSceneIds.
     */
    fun drawBusinessScene(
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
            WorldSceneId.STARTUP_EMPTY_SHOP -> {
                // Hopeful cream/light-blue interior of a fresh empty startup shop
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFFE0F2FE.toInt(), 0xFFFEF9C3.toInt(), 0xFFFDE68A.toInt()))
                p.color = 0xFFB45309.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
                // Fresh blank signboard ready for shop name
                val signRect = RectF(w * 0.16f, h * 0.10f, w * 0.84f, h * 0.24f)
                p.color = 0xFF0284C7.toInt(); canvas.drawRoundRect(signRect, 14f, 14f, p)
                canvas.drawRoundRect(signRect, 14f, 14f, ink)
                p.color = Color.WHITE
                p.textAlign = Paint.Align.CENTER; p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                p.textSize = min(w, h) * 0.044f
                canvas.drawText("NEW STARTUP", w * 0.50f, signRect.centerY() + p.textSize * 0.35f, p)
                // Empty wooden shelves
                p.color = 0xFF78350F.toInt()
                for (row in 0..2) {
                    val sy = h * (0.34f + row * 0.11f)
                    canvas.drawRect(w * 0.10f, sy, w * 0.46f, sy + 12f, p)
                    canvas.drawRect(w * 0.54f, sy, w * 0.90f, sy + 12f, p)
                }
                // Subtle cobweb lines in upper corner being cleaned
                s.color = 0x9994A3B8.toInt(); s.strokeWidth = 2f
                canvas.drawLine(0f, 0f, w * 0.14f, h * 0.14f, s)
                canvas.drawLine(0f, h * 0.07f, w * 0.12f, 0f, s)
                canvas.drawArc(RectF(-w * 0.06f, -h * 0.06f, w * 0.10f, h * 0.10f), 0f, 90f, false, s)
                // Cleaning broom leaning against wall
                s.color = 0xFF92400E.toInt(); s.strokeWidth = 8f
                canvas.drawLine(w * 0.80f, h * 0.72f, w * 0.88f, h * 0.38f, s)
                p.color = 0xFFEAB308.toInt()
                canvas.drawOval(RectF(w * 0.74f, h * 0.66f, w * 0.84f, h * 0.76f), p)
            }

            WorldSceneId.CLOSED_SHUTTER_LOSS_SHOP -> {
                // Gloomy cloudy-slate palette for business failure & locked shop
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF1E293B.toInt(), 0xFF475569.toInt(), 0xFF64748B.toInt()))
                p.color = 0xFF0F172A.toInt(); canvas.drawRect(0f, h * 0.70f, w, h, p)
                // Shop frame & half-closed corrugated steel shutter
                p.color = 0xFF334155.toInt(); canvas.drawRect(w * 0.10f, h * 0.22f, w * 0.90f, h * 0.70f, p)
                p.color = 0xFF94A3B8.toInt(); canvas.drawRect(w * 0.14f, h * 0.26f, w * 0.86f, h * 0.60f, p)
                s.color = 0xFF475569.toInt(); s.strokeWidth = 3f
                var sy = h * 0.28f
                while (sy < h * 0.59f) {
                    canvas.drawLine(w * 0.14f, sy, w * 0.86f, sy, s)
                    sy += h * 0.04f
                }
                // Heavy padlock on shutter bottom
                p.color = 0xFFFACC15.toInt()
                canvas.drawRoundRect(RectF(w * 0.46f, h * 0.56f, w * 0.54f, h * 0.64f), 6f, 6f, p)
                s.color = 0xFFCBD5E1.toInt(); s.strokeWidth = 5f
                canvas.drawArc(RectF(w * 0.475f, h * 0.52f, w * 0.525f, h * 0.58f), 180f, 180f, false, s)
                // Red downward loss sign hanging on shutter
                p.color = 0xFFDC2626.toInt()
                canvas.drawRoundRect(RectF(w * 0.30f, h * 0.34f, w * 0.70f, h * 0.48f), 10f, 10f, p)
                p.color = Color.WHITE
                p.textAlign = Paint.Align.CENTER; p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                p.textSize = min(w, h) * 0.048f
                canvas.drawText("CLOSED • LOSS", w * 0.50f, h * 0.43f, p)
            }

            WorldSceneId.WHOLESALE_BAZAAR_WAREHOUSE -> {
                // Warm amber wholesale market / warehouse filled with cardboard stock boxes
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF451A03.toInt(), 0xFF78350F.toInt(), 0xFFD97706.toInt()))
                p.color = 0xFF334155.toInt(); canvas.drawRect(0f, h * 0.68f, w, h, p)
                // Hanging warm warehouse lamps
                for (lx in floatArrayOf(0.24f, 0.50f, 0.76f)) {
                    s.color = 0xFF0F172A.toInt(); s.strokeWidth = 4f
                    canvas.drawLine(w * lx, 0f, w * lx, h * 0.16f, s)
                    p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(w * lx, h * 0.18f, min(w, h) * 0.03f, p)
                    p.color = 0x26FEF08A; canvas.drawCircle(w * lx, h * 0.24f, min(w, h) * 0.14f, p)
                }
                // Stacked wholesale cartons on left & right
                val boxColors = intArrayOf(0xFFD97706.toInt(), 0xFFB45309.toInt(), 0xFFF59E0B.toInt())
                for (i in 0..3) {
                    val bx = w * (0.04f + i * 0.24f)
                    val bh = h * (0.16f + (i % 2) * 0.10f)
                    p.color = boxColors[i % boxColors.size]
                    canvas.drawRoundRect(RectF(bx, h * 0.68f - bh, bx + w * 0.20f, h * 0.68f), 8f, 8f, p)
                    canvas.drawRoundRect(RectF(bx, h * 0.68f - bh, bx + w * 0.20f, h * 0.68f), 8f, 8f, ink)
                    p.color = 0xFFFEF08A.toInt()
                    canvas.drawRect(bx + w * 0.08f, h * 0.68f - bh, bx + w * 0.12f, h * 0.68f, p)
                }
                // Research / account desk strip
                p.color = 0xFF1E293B.toInt(); canvas.drawRect(w * 0.26f, h * 0.64f, w * 0.74f, h * 0.70f, p)
            }

            WorldSceneId.CROWDED_SHOWROOM_FACTORY -> {
                // Bright golden-emerald successful showroom / factory floor
                ScenePrimitives.sky(canvas, w, h, intArrayOf(0xFF065F46.toInt(), 0xFF10B981.toInt(), 0xFFFEF3C7.toInt()))
                p.color = 0xFFF8FAFC.toInt(); canvas.drawRect(0f, h * 0.66f, w, h, p)
                // Grand showroom striped awning + golden signboard
                ScenePrimitives.awningStripes(canvas, 0f, h * 0.18f, w, h * 0.26f, 0xFF059669.toInt(), 0xFFFACC15.toInt(), 10)
                p.color = 0xFF064E3B.toInt(); canvas.drawRect(w * 0.16f, h * 0.06f, w * 0.84f, h * 0.18f, p)
                p.color = 0xFFFDE047.toInt()
                p.textAlign = Paint.Align.CENTER; p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                p.textSize = min(w, h) * 0.045f
                canvas.drawText("PROFIT SHOWROOM", w * 0.50f, h * 0.135f, p)
                // Lit glass display windows
                p.color = 0xFFBAE6FD.toInt()
                canvas.drawRect(w * 0.08f, h * 0.30f, w * 0.46f, h * 0.64f, p)
                canvas.drawRect(w * 0.54f, h * 0.30f, w * 0.92f, h * 0.64f, p)
                // Happy queueing customer silhouettes inside/front
                val qColors = intArrayOf(0xFF2563EB.toInt(), 0xFFEC4899.toInt(), 0xFFF59E0B.toInt(), 0xFF7C3AED.toInt(), 0xFF0EA5E9.toInt())
                for (i in qColors.indices) {
                    val qx = w * (0.14f + i * 0.17f)
                    p.color = qColors[i]
                    canvas.drawCircle(qx, h * 0.56f, min(w, h) * 0.032f, p)
                    canvas.drawRoundRect(RectF(qx - w * 0.04f, h * 0.59f, qx + w * 0.04f, h * 0.72f), 8f, 8f, p)
                }
                // Busy golden cash counter
                p.color = 0xFF78350F.toInt(); canvas.drawRoundRect(RectF(w * 0.66f, h * 0.62f, w * 0.94f, h * 0.74f), 10f, 10f, p)
                p.color = 0xFFFACC15.toInt(); canvas.drawRect(w * 0.74f, h * 0.56f, w * 0.86f, h * 0.63f, p)
            }

            WorldSceneId.BUSINESS_FORMULA_EXPLAINER -> {
                // Energetic orange-yellow sunburst canvas for tips, profit/loss math & formulas
                p.shader = LinearGradient(0f, 0f, w, h, 0xFFFFFBEB.toInt(), 0xFFFDE68A.toInt(), Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, p)
                p.shader = null
                val cx = w * 0.50f; val cy = h * 0.44f
                val maxR = maxOf(w, h) * 1.1f
                p.color = 0x38F59E0B
                val rays = 14
                val step = 360f / rays
                val rot = t * 12f
                val rayPath = Path()
                for (i in 0 until rays) {
                    val a1 = ((i * step + rot) * PI / 180.0).toFloat()
                    val a2 = ((i * step + step * 0.46f + rot) * PI / 180.0).toFloat()
                    rayPath.reset()
                    rayPath.moveTo(cx, cy)
                    rayPath.lineTo(cx + cos(a1) * maxR, cy + sin(a1) * maxR)
                    rayPath.lineTo(cx + cos(a2) * maxR, cy + sin(a2) * maxR)
                    rayPath.close()
                    canvas.drawPath(rayPath, p)
                }
                // Crisp subtle circular infographic guide rings
                s.color = 0x55D97706.toInt(); s.strokeWidth = 3f
                canvas.drawCircle(cx, cy, min(w, h) * 0.28f, s)
                canvas.drawCircle(cx, cy, min(w, h) * 0.40f, s)
            }

            else -> return false
        }
        return true
    }

    /**
     * Animated gentle rain overlay when the slide depicts business loss or a closed/rainy shutter.
     */
    fun drawBusinessRainIfLoss(
        canvas: Canvas,
        w: Float,
        h: Float,
        fullContext: String,
        t: Float
    ) {
        val lower = fullContext.lowercase()
        val isNightMood = listOf("রাত ১২", "মধ্যরাত", "রাত তখন", "অন্ধকার গলি", "অন্ধকার", "midnight", "dark alley", "night rain").any { lower.contains(it) }
        if (isNightMood) {
            val nightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(68, 8, 14, 38)
            }
            canvas.drawRect(0f, 0f, w, h, nightPaint)
        }
        val shouldRain = listOf("বন্ধ দোকান", "শাটার বন্ধ", "বৃষ্টি", "ঝুম বৃষ্টি", "বর্ষা", "বাদল", "ঝড়", "ঝড়", "লোকসান", "ব্যর্থতা ও লোকসান", "closed shutter", "rainy", "rain", "storm").any { lower.contains(it) }
        if (!shouldRain) return
        val rainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isNightMood) 0x8893C5FD.toInt() else 0x66BAE6FD
            strokeWidth = if (lower.contains("ঝুম") || lower.contains("ঝড়") || lower.contains("ঝড়")) 3.0f else 2.5f
            strokeCap = Paint.Cap.ROUND
        }
        val drops = if (lower.contains("ঝুম") || lower.contains("storm")) 38 else 26
        for (i in 0 until drops) {
            val rx = ((i * 73f + t * 110f) % (w + 60f)) - 30f
            val ry = ((i * 97f + t * 480f) % (h + 80f)) - 40f
            canvas.drawLine(rx, ry, rx - 12f, ry + 30f, rainPaint)
        }
    }

    /**
     * Auto-draws crisp Business Props & Charts cards inside the visual stage corner
     * (loss graph, profit rocket, lightbulb idea, right strategy checkmark, wrong decision cross, loan file, parcel).
     */
    fun drawBusinessPropCard(
        canvas: Canvas,
        stageRect: RectF,
        fullContext: String,
        tf: Typeface,
        progress: Float,
        t: Float
    ): Boolean {
        val lower = fullContext.lowercase()
        val prop = when {
            listOf("লোকসান", "ক্ষতি", "লস", "ডাউন", "দেউলিয়া", "দেউলিয়া", "loss", "debt", "bankrupt").any { lower.contains(it) } ->
                BusinessPropCardType.LOSS_GRAPH
            listOf("লাভ", "প্রবৃদ্ধি", "বিক্রি বেড়েছে", "বিক্রি বেড়েছে", "রকেট", "মিলিয়নেয়ার", "profit", "growth", "revenue", "scale").any { lower.contains(it) } ->
                BusinessPropCardType.PROFIT_ROCKET
            listOf("নতুন আইডিয়া", "নতুন আইডিয়া", "আইডিয়া", "আইডিয়া", "বুদ্ধি", "idea", "lightbulb", "breakthrough").any { lower.contains(it) } ->
                BusinessPropCardType.IDEA_BULB
            listOf("সঠিক কৌশল", "সঠিক সিদ্ধান্ত", "ফর্মুলা", "সূত্র", "right strategy", "smart move").any { lower.contains(it) } ->
                BusinessPropCardType.RIGHT_STRATEGY
            listOf("ভুল সিদ্ধান্ত", "ভুল কৌশল", "ভুলের কারণে", "wrong decision", "mistake").any { lower.contains(it) } ->
                BusinessPropCardType.WRONG_DECISION
            listOf("ঋণ", "লোন", "মহাজন", "ইনভয়েস", "ইনভয়েস", "loan", "invoice", "lender").any { lower.contains(it) } ->
                BusinessPropCardType.LOAN_FILE
            listOf("ডেলিভারি", "অর্ডার", "পার্সেল", "প্যাকিং", "delivery", "parcel", "order").any { lower.contains(it) } ->
                BusinessPropCardType.DELIVERY_PARCEL
            else -> return false
        }

        val cw = (stageRect.width() * 0.44f).coerceIn(126f, 212f)
        val ch = (stageRect.height() * 0.34f).coerceIn(74f, 120f)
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

        p.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, Color.WHITE, 0xFFF8FAFC.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, 14f, 14f, p)
        p.shader = null
        canvas.drawRoundRect(rect, 14f, 14f, ink)

        val iconX = rect.centerX()
        val iconY = rect.top + ch * 0.40f
        val s = min(cw, ch) * 0.50f
        when (prop) {
            BusinessPropCardType.LOSS_GRAPH ->
                CartoonCharacterFeatures.drawOutlinedProp(canvas, FullBodyCharacterRig.PropType.LOSS_CHART, iconX, iconY, s, p, ink, stroke)
            BusinessPropCardType.PROFIT_ROCKET ->
                CartoonCharacterFeatures.drawOutlinedProp(canvas, FullBodyCharacterRig.PropType.PROFIT_ROCKET, iconX, iconY, s, p, ink, stroke)
            BusinessPropCardType.LOAN_FILE ->
                CartoonCharacterFeatures.drawOutlinedProp(canvas, FullBodyCharacterRig.PropType.LOAN_FILE, iconX, iconY, s, p, ink, stroke)
            BusinessPropCardType.DELIVERY_PARCEL ->
                CartoonCharacterFeatures.drawOutlinedProp(canvas, FullBodyCharacterRig.PropType.DELIVERY_PARCEL, iconX, iconY, s, p, ink, stroke)
            BusinessPropCardType.IDEA_BULB -> {
                p.color = 0x44FACC15; canvas.drawCircle(iconX, iconY, s * 0.48f, p)
                CartoonCharacterFeatures.drawOutlinedCircle(canvas, iconX, iconY - s * 0.08f, s * 0.28f, 0xFFFACC15.toInt(), p, ink)
                CartoonCharacterFeatures.drawOutlinedRoundRect(canvas, RectF(iconX - s * 0.14f, iconY + s * 0.18f, iconX + s * 0.14f, iconY + s * 0.34f), 4f, 4f, 0xFF94A3B8.toInt(), p, ink)
            }
            BusinessPropCardType.RIGHT_STRATEGY -> {
                CartoonCharacterFeatures.drawOutlinedCircle(canvas, iconX, iconY, s * 0.34f, 0xFF16A34A.toInt(), p, ink)
                stroke.color = Color.WHITE; stroke.strokeWidth = s * 0.11f; stroke.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(iconX - s * 0.16f, iconY, iconX - s * 0.04f, iconY + s * 0.14f, stroke)
                canvas.drawLine(iconX - s * 0.04f, iconY + s * 0.14f, iconX + s * 0.18f, iconY - s * 0.14f, stroke)
            }
            BusinessPropCardType.WRONG_DECISION -> {
                CartoonCharacterFeatures.drawOutlinedCircle(canvas, iconX, iconY, s * 0.34f, 0xFFDC2626.toInt(), p, ink)
                stroke.color = Color.WHITE; stroke.strokeWidth = s * 0.11f; stroke.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(iconX - s * 0.15f, iconY - s * 0.15f, iconX + s * 0.15f, iconY + s * 0.15f, stroke)
                canvas.drawLine(iconX + s * 0.15f, iconY - s * 0.15f, iconX - s * 0.15f, iconY + s * 0.15f, stroke)
            }
        }

        // Colored pill footer label (crisp, non-wrapping)
        val footRect = RectF(rect.left + 8f, rect.bottom - ch * 0.30f, rect.right - 8f, rect.bottom - 6f)
        p.color = prop.badgeColor
        canvas.drawRoundRect(footRect, footRect.height() * 0.5f, footRect.height() * 0.5f, p)
        p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create(tf, Typeface.BOLD)
        p.textSize = (footRect.height() * 0.56f).coerceIn(10f, 16f)
        val fm = p.fontMetrics
        canvas.drawText(prop.labelBn, footRect.centerX(), footRect.centerY() - (fm.ascent + fm.descent) * 0.5f, p)
        canvas.restore()
        return true
    }

    /**
     * Draws a crisp non-wrapping Bengali pill banner indicating the current 4-stage business arc.
     */
    fun drawBusinessStageBadge(
        canvas: Canvas,
        w: Float,
        h: Float,
        text: String,
        tf: Typeface,
        progress: Float
    ): Boolean {
        val lower = text.lowercase()
        val (label, bgColor) = when {
            listOf("ব্যর্থতা ও লোকসান", "ব্যবসায় লোকসান", "ব্যবসায় লোকসান", "বন্ধ দোকান", "দেউলিয়া", "দেউলিয়া").any { lower.contains(it) } ->
                "ব্যর্থতা ও লোকসান" to 0xFF991B1B.toInt()
            listOf("ঘুরে দাঁড়ানো", "ঘুরে দাঁড়ানো", "কামব্যাক", "নতুন আইডিয়া", "নতুন আইডিয়া", "কঠোর পরিশ্রম", "comeback").any { lower.contains(it) } ->
                "ঘুরে দাঁড়ানো ও পরিশ্রম" to 0xFF0369A1.toInt()
            listOf("সফলতা ও বিজয়", "সফলতা ও বিজয়", "জমজমাট ব্যবসা", "ব্যবসায়িক সফলতা", "ব্যবসায়িক সফলতা", "সফল উদ্যোক্তা").any { lower.contains(it) } ->
                "সফলতা ও বিজয়" to 0xFF065F46.toInt()
            listOf("সাফল্যের সূত্র", "ব্যবসার টিপস", "গ্রোথ গাইড", "কৌশল", "লাভ-ক্ষতি").any { lower.contains(it) } ->
                "সাফল্যের সূত্র" to 0xFFB45309.toInt()
            listOf("ব্যবসার স্বপ্ন", "স্টার্টআপ পরিকল্পনা", "নতুন ব্যবসা শুরু").any { lower.contains(it) } ->
                "স্বপ্ন ও পরিকল্পনা" to 0xFF4C1D95.toInt()
            else -> return false
        }

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.typeface = Typeface.create(tf, Typeface.BOLD)
        p.textSize = (min(w, h) * 0.034f).coerceIn(13f, 22f)
        p.textAlign = Paint.Align.CENTER

        val textW = p.measureText(label)
        val padH = p.textSize * 0.9f
        val pillW = (textW + padH * 2f).coerceAtMost(w * 0.72f)
        val pillH = p.textSize * 1.9f
        val topY = h * 0.032f
        val rect = RectF((w - pillW) * 0.5f, topY, (w + pillW) * 0.5f, topY + pillH)

        val alpha = ((progress / 0.16f).coerceIn(0f, 1f) * 255).toInt()
        p.color = Color.argb(alpha, Color.red(bgColor), Color.green(bgColor), Color.blue(bgColor))
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, p)
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(alpha, 250, 204, 21)
        }
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, border)
        p.color = Color.argb(alpha, 255, 255, 255)
        val fm = p.fontMetrics
        canvas.drawText(label, rect.centerX(), rect.centerY() - (fm.ascent + fm.descent) * 0.5f, p)
        return true
    }
}
