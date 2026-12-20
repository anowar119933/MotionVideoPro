package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * High-Precision Priority-Scored Keyword-to-Visual Scene, Custom Vector Illustration,
 * and 3D-Styled Animated Icon Engine tailored for Bangladesh Driving License, BRTA,
 * Vehicles, Documents, Online Payments, Broker vs. Self-Service, and Series Badges.
 */
object BrtaVectorIllustrationEngine {

    enum class IllustrationKind {
        LEARNER_L_SIGN,
        DRIVING_LICENSE_CARD,
        ROAD_VEHICLE_ANIM,
        DOC_SMART_NID,
        DOC_MEDICAL,
        DOC_ACADEMIC_CERT,
        DOC_UTILITY_BILL,
        DOC_PASSPORT_PHOTO,
        DOC_BUNDLE_CHECKLIST,
        PAYMENT_TAKA_WALLET,
        PORTAL_UPLOAD_DOWNLOAD_PRINT,
        DALAL_PROHIBITION,
        SELF_SERVICE_HOME,
        AGE_BADGE_18_21,
        HEALTH_PULSE,
        EPISODE_SERIES_BADGE
    }

    data class BrtaSceneMatch(
        val kind: IllustrationKind,
        val score: Int,
        val isLearner: Boolean = false,
        val hasBike: Boolean = false,
        val hasCar: Boolean = false,
        val ageLabel: String = "18+",
        val feeLabel: String = "",
        val showDownload: Boolean = false,
        val showPrint: Boolean = false,
        val showUpload: Boolean = false
    )

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val rect = RectF()

    /**
     * Priority scoring: matches specific multi-word / domain phrases FIRST so every
     * slide renders the exact custom vector scene described in its narration.
     */
    fun matchBestIllustration(rawText: String): BrtaSceneMatch? {
        val t = rawText.lowercase()
        if (t.isBlank()) return null

        val isLearner = containsAny(t, "লার্নার", "শিক্ষানবিশ", "অনুমতিপত্র", "learner")
        val hasBike = containsAny(t, "মোটরসাইকেল", "বাইক", "motorcycle", "bike")
        val hasCar = containsAny(t, "প্রাইভেট কার", "গাড়ি", "গাড়ি", "হালকা মোটরযান", "car", "private car")
        val ageLabel = when {
            containsAny(t, "একুশ বছর", "২১ বছর", "21+", "21 year") -> "21+"
            else -> "18+"
        }
        val feeLabel = when {
            containsAny(t, "সাতশো আটচল্লিশ", "৭৪৮", "748") -> "৳৭৪৮"
            containsAny(t, "পাঁচশো আঠারো", "৫১৮", "518") -> "৳৫১৮"
            else -> ""
        }
        val showDl = containsAny(t, "ডাউনলোড", "download")
        val showPr = containsAny(t, "প্রিন্ট", "print")
        val showUp = containsAny(t, "আপলোড", "upload")

        fun scoreOf(weights: List<Pair<String, Int>>): Int =
            weights.sumOf { (kw, w) -> if (t.contains(kw)) w else 0 }

        val candidates = listOf(
            IllustrationKind.LEARNER_L_SIGN to scoreOf(listOf(
                "এল চিহ্ন" to 12, "লাল রঙের" to 10, "l sign" to 12, "প্রশিক্ষক" to 7,
                "অভিজ্ঞ চালক" to 8, "শর্তসাপেক্ষে" to 7, "instructor" to 7
            )),
            IllustrationKind.DOC_UTILITY_BILL to scoreOf(listOf(
                "ইউটিলিটি বিল" to 12, "পানির বিল" to 11, "বিদ্যুৎ বিল" to 11, "বিদ্যুৎ" to 9,
                "গ্যাস বিল" to 10, "গ্যাস" to 7, "utility bill" to 11, "bill" to 5
            )),
            IllustrationKind.DOC_MEDICAL to scoreOf(listOf(
                "মেডিকেল সার্টিফিকেট" to 13, "মেডিকেল" to 10, "ডাক্তার" to 8, "স্বাস্থ্য সনদ" to 10,
                "medical" to 10, "doctor" to 7
            )),
            IllustrationKind.DOC_ACADEMIC_CERT to scoreOf(listOf(
                "শিক্ষাগত যোগ্যতার" to 12, "অষ্টম শ্রেণি" to 11, "শিক্ষাগত" to 9,
                "সনদপত্র" to 10, "সার্টিফিকেট" to 9, "certificate" to 9
            )),
            IllustrationKind.DOC_PASSPORT_PHOTO to scoreOf(listOf(
                "পাসপোর্ট সাইজের" to 13, "পাসপোর্ট সাইজ" to 12, "ছবি" to 7, "passport photo" to 11
            )),
            IllustrationKind.DOC_SMART_NID to scoreOf(listOf(
                "জাতীয় পরিচয়পত্র" to 13, "জাতীয় পরিচয়পত্র" to 13, "এনআইডি কার্ড" to 12,
                "এনআইডি" to 10, "nid card" to 12, "nid" to 8
            )),
            IllustrationKind.DOC_BUNDLE_CHECKLIST to scoreOf(listOf(
                "কাগজপত্র" to 10, "প্রয়োজনীয় কাগজ" to 11, "ফর্ম পূরণ" to 9, "ফর্ম" to 6, "form" to 6
            )),
            IllustrationKind.DALAL_PROHIBITION to scoreOf(listOf(
                "দালাল" to 13, "হাজার হাজার টাকা" to 10, "broker" to 11, "dalal" to 11
            )),
            IllustrationKind.SELF_SERVICE_HOME to scoreOf(listOf(
                "ঘরে বসে" to 12, "নিজেই আবেদন" to 12, "নিজেই" to 9, "self service" to 10
            )),
            IllustrationKind.PAYMENT_TAKA_WALLET to scoreOf(listOf(
                "পাঁচশো আঠারো" to 13, "৫১৮" to 13, "সাতশো আটচল্লিশ" to 13, "৭৪৮" to 13,
                "বিকাশ" to 9, "নগদ" to 9, "রকেট" to 9, "পরিশোধ" to 8, "পেমেন্ট" to 8,
                "ফি" to 7, "খরচ" to 7, "টাকা" to 5, "payment" to 8, "fee" to 7, "bkash" to 9, "nagad" to 9, "কার্ড" to 4
            )),
            IllustrationKind.PORTAL_UPLOAD_DOWNLOAD_PRINT to scoreOf(listOf(
                "ডাউনলোড এবং প্রিন্ট" to 15, "ডাউনলোড" to 10, "প্রিন্ট" to 10, "আপলোড" to 10,
                "বিএসপি ওয়েবসাইট" to 12, "বিএসপি" to 9, "ওয়েবসাইট" to 8, "ওয়েবসাইট" to 8,
                "পোর্টাল" to 8, "অ্যাকাউন্ট" to 7, "অনলাইন" to 6, "download" to 10, "print" to 10,
                "upload" to 10, "website" to 8, "portal" to 8, "bsp" to 9
            )),
            IllustrationKind.AGE_BADGE_18_21 to scoreOf(listOf(
                "আঠারো বছর" to 12, "একুশ বছর" to 12, "১৮ বছর" to 12, "২১ বছর" to 12,
                "বয়স" to 8, "বয়স" to 8, "18+" to 11, "21+" to 11
            )),
            IllustrationKind.HEALTH_PULSE to scoreOf(listOf(
                "শারীরিকভাবে সুস্থ" to 12, "সুস্থ" to 9, "স্বাস্থ্যবান" to 9, "healthy" to 9
            )),
            IllustrationKind.EPISODE_SERIES_BADGE to scoreOf(listOf(
                "পর্ব" to 10, "সিরিজ" to 9, "episode" to 10, "পর্ব ১" to 12, "প্রথম পর্ব" to 12
            )),
            IllustrationKind.DRIVING_LICENSE_CARD to scoreOf(listOf(
                "ড্রাইভিং লাইসেন্স" to 11, "লার্নার লাইসেন্স" to 12, "স্মার্ট কার্ড" to 11,
                "শিক্ষানবিশ" to 9, "লার্নার" to 9, "অনুমতিপত্র" to 9, "লাইসেন্স" to 7,
                "smart card" to 10, "learner" to 9, "license" to 8
            )),
            IllustrationKind.ROAD_VEHICLE_ANIM to scoreOf(listOf(
                "মোটরসাইকেল" to 9, "বাইক" to 8, "প্রাইভেট কার" to 10, "গাড়ি" to 8, "গাড়ি" to 8,
                "যানবাহন" to 9, "হালকা মোটরযান" to 10, "রাস্তায়" to 8, "সড়কে" to 8,
                "চালানো" to 7, "motorcycle" to 9, "car" to 7, "vehicle" to 8, "driving" to 6
            ))
        )

        val best = candidates.maxByOrNull { it.second } ?: return null
        if (best.second <= 0) return null
        return BrtaSceneMatch(
            kind = best.first,
            score = best.second,
            isLearner = isLearner,
            hasBike = hasBike || (!hasCar && best.first == IllustrationKind.ROAD_VEHICLE_ANIM),
            hasCar = hasCar || (!hasBike && best.first == IllustrationKind.ROAD_VEHICLE_ANIM),
            ageLabel = ageLabel,
            feeLabel = feeLabel,
            showDownload = showDl,
            showPrint = showPr,
            showUpload = showUp
        )
    }

    /**
     * Renders the matched custom 3D-styled animated vector illustration cleanly inside [area].
     */
    fun drawIllustration(
        canvas: Canvas,
        area: RectF,
        match: BrtaSceneMatch,
        typeface: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        if (area.width() < 90f || area.height() < 70f) return
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.22f).coerceIn(0.2f, 1f))
        canvas.save()
        canvas.clipRect(area)
        canvas.translate(area.centerX(), area.centerY())
        canvas.scale(enter, enter)
        val w = area.width() * 0.92f
        val h = area.height() * 0.90f

        when (match.kind) {
            IllustrationKind.DRIVING_LICENSE_CARD -> draw3DLicenseCard(canvas, w, h, match.isLearner, typeface, t, progress)
            IllustrationKind.LEARNER_L_SIGN -> drawLearnerLSignScene(canvas, w, h, typeface, t, beat)
            IllustrationKind.ROAD_VEHICLE_ANIM -> drawRoadVehicleScene(canvas, w, h, match.hasBike, match.hasCar, t, beat)
            IllustrationKind.DOC_SMART_NID -> drawSmartNidCard(canvas, w, h, typeface, t, progress)
            IllustrationKind.DOC_MEDICAL -> drawMedicalDocScene(canvas, w, h, typeface, t, progress)
            IllustrationKind.DOC_ACADEMIC_CERT -> drawAcademicCertScene(canvas, w, h, typeface, t, progress)
            IllustrationKind.DOC_UTILITY_BILL -> drawUtilityBillScene(canvas, w, h, typeface, t, progress)
            IllustrationKind.DOC_PASSPORT_PHOTO -> drawPassportPhotoFrame(canvas, w, h, typeface, t)
            IllustrationKind.DOC_BUNDLE_CHECKLIST -> drawDocumentBundleChecklist(canvas, w, h, typeface, progress)
            IllustrationKind.PAYMENT_TAKA_WALLET -> drawTakaPaymentTerminal(canvas, w, h, match.feeLabel, typeface, t, progress)
            IllustrationKind.PORTAL_UPLOAD_DOWNLOAD_PRINT -> drawPortalActionScene(canvas, w, h, match, typeface, t, progress)
            IllustrationKind.DALAL_PROHIBITION -> drawDalalProhibition(canvas, w, h, typeface, t)
            IllustrationKind.SELF_SERVICE_HOME -> drawSelfServiceHomeDesk(canvas, w, h, typeface, t)
            IllustrationKind.AGE_BADGE_18_21 -> drawAgeBadge(canvas, w, h, match.ageLabel, typeface, t, beat)
            IllustrationKind.HEALTH_PULSE -> drawHealthPulseBadge(canvas, w, h, typeface, t, beat)
            IllustrationKind.EPISODE_SERIES_BADGE -> drawEpisodeClapperboard(canvas, w, h, typeface, t)
        }
        canvas.restore()
    }

    private fun draw3DLicenseCard(canvas: Canvas, w: Float, h: Float, isLearner: Boolean, tf: Typeface, t: Float, progress: Float) {
        val cw = min(w * 0.94f, h * 1.56f)
        val ch = cw * 0.62f
        val tiltX = 0.94f + 0.06f * abs(cos(t * 2.1f))
        val bobY = sin(t * 2.8f) * 5f
        canvas.save()
        canvas.translate(0f, bobY)
        canvas.rotate(sin(t * 1.9f) * 3.5f)
        canvas.scale(tiltX, 1f)

        val r = RectF(-cw * 0.5f, -ch * 0.5f, cw * 0.5f, ch * 0.5f)
        paint.color = 0x77000000
        canvas.drawRoundRect(RectF(r.left + 4f, r.top + 6f, r.right + 4f, r.bottom + 8f), 14f, 14f, paint)
        paint.shader = LinearGradient(
            r.left, r.top, r.right, r.bottom,
            if (isLearner) intArrayOf(0xFF065F46.toInt(), 0xFF0F766E.toInt()) else intArrayOf(0xFF006A4E.toInt(), 0xFF1E3A8A.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(r, 14f, 14f, paint)
        paint.shader = null

        // Holographic sheen sweep
        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(r, 14f, 14f, Path.Direction.CW) })
        val sx = -cw * 0.7f + ((t * 0.55f) % 1.8f) * cw
        paint.color = 0x33FFFFFF
        path.reset()
        path.moveTo(sx, r.top); path.lineTo(sx + ch * 0.35f, r.top); path.lineTo(sx + ch * 0.05f, r.bottom); path.lineTo(sx - ch * 0.30f, r.bottom); path.close()
        canvas.drawPath(path, paint)
        canvas.restore()

        stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(r, 14f, 14f, stroke)

        // Photo placeholder
        val pBox = RectF(r.left + 12f, r.top + ch * 0.28f, r.left + cw * 0.28f, r.bottom - 12f)
        paint.color = 0xFFE2E8F0.toInt()
        canvas.drawRoundRect(pBox, 6f, 6f, paint)
        paint.color = 0xFF334155.toInt()
        canvas.drawCircle(pBox.centerX(), pBox.top + pBox.height() * 0.36f, pBox.width() * 0.22f, paint)
        canvas.drawArc(RectF(pBox.left + 4f, pBox.top + pBox.height() * 0.56f, pBox.right - 4f, pBox.bottom + 8f), 180f, 180f, true, paint)

        // Gold Smart Chip
        val chip = RectF(r.left + cw * 0.33f, r.top + ch * 0.38f, r.left + cw * 0.45f, r.top + ch * 0.58f)
        paint.color = 0xFFFACC15.toInt()
        canvas.drawRoundRect(chip, 4f, 4f, paint)

        // Title & official seal
        paint.color = Color.WHITE; paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.LEFT
        paint.textSize = (ch * 0.14f).coerceIn(8f, 13f)
        canvas.drawText(if (isLearner) "শিক্ষানবিশ লাইসেন্স" else "স্মার্ট কার্ড লাইসেন্স", r.left + 12f, r.top + ch * 0.19f, paint)
        paint.color = 0xFFBAE6FD.toInt(); paint.textSize = (ch * 0.11f).coerceIn(7f, 10.5f)
        canvas.drawText("BRTA • BANGLADESH", r.left + cw * 0.33f, r.bottom - ch * 0.22f, paint)

        // Official red-green seal disc + checkmark badge
        val sr = ch * 0.14f
        paint.color = 0xFFF42A41.toInt()
        canvas.drawCircle(r.right - sr - 12f, r.top + sr + 10f, sr, paint)
        if (progress > 0.3f) {
            drawGreenCheckBadge(canvas, r.right - 12f, r.bottom - 12f, ch * 0.16f)
        }
        canvas.restore()
    }

    private fun drawLearnerLSignScene(canvas: Canvas, w: Float, h: Float, tf: Typeface, t: Float, beat: Float) {
        val pulse = 1f + 0.08f * abs(sin(t * 5.2f)) + beat * 0.04f
        // White L-Plate Square with pulsing red "L"
        val sz = min(w * 0.52f, h * 0.68f)
        canvas.save()
        canvas.translate(-w * 0.14f, -h * 0.06f)
        canvas.scale(pulse, pulse)
        val sq = RectF(-sz * 0.5f, -sz * 0.5f, sz * 0.5f, sz * 0.5f)
        paint.color = 0x66000000
        canvas.drawRoundRect(RectF(sq.left + 3f, sq.top + 5f, sq.right + 3f, sq.bottom + 6f), 12f, 12f, paint)
        paint.color = Color.WHITE
        canvas.drawRoundRect(sq, 12f, 12f, paint)
        stroke.color = 0xFFDC2626.toInt(); stroke.strokeWidth = 4f
        canvas.drawRoundRect(sq, 12f, 12f, stroke)
        paint.color = 0xFFDC2626.toInt(); paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER; paint.textSize = sz * 0.78f
        canvas.drawText("L", 0f, sz * 0.28f, paint)
        canvas.restore()

        // Mini car + Driver/Instructor badge beside plate
        drawVectorCar(canvas, w * 0.22f, h * 0.20f, min(w * 0.44f, 96f), t)
        val pill = RectF(-w * 0.44f, h * 0.28f, w * 0.44f, h * 0.46f)
        paint.color = 0xDD0F172A.toInt()
        canvas.drawRoundRect(pill, 12f, 12f, paint)
        stroke.color = 0xFFEF4444.toInt(); stroke.strokeWidth = 2f
        canvas.drawRoundRect(pill, 12f, 12f, stroke)
        paint.color = Color.WHITE; paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (pill.height() * 0.50f).coerceIn(8f, 12f)
        canvas.drawText("⚠ লাল L চিহ্ন • অভিজ্ঞ প্রশিক্ষক", pill.centerX(), pill.centerY() + paint.textSize * 0.34f, paint)
    }

    private fun drawRoadVehicleScene(canvas: Canvas, w: Float, h: Float, hasBike: Boolean, hasCar: Boolean, t: Float, beat: Float) {
        val roadTop = -h * 0.16f
        val roadBot = h * 0.42f
        paint.color = 0xFF1E293B.toInt()
        canvas.drawRoundRect(RectF(-w * 0.5f, roadTop, w * 0.5f, roadBot), 12f, 12f, paint)
        // Moving dashed lane markers
        paint.color = 0xFFFACC15.toInt()
        val off = (t * 95f) % 44f
        var x = -w * 0.5f - 44f + off
        while (x < w * 0.5f + 22f) {
            canvas.drawRect(x, (roadTop + roadBot) * 0.5f - 2f, x + 24f, (roadTop + roadBot) * 0.5f + 2f, paint)
            x += 44f
        }
        val showBoth = hasBike && hasCar
        if (hasCar) {
            val cx = if (showBoth) -w * 0.18f + sin(t * 2.2f) * 8f else sin(t * 1.8f) * w * 0.12f
            drawVectorCar(canvas, cx, roadTop + (roadBot - roadTop) * 0.40f + sin(t * 10f) * (1.5f + beat), min(w * 0.46f, 108f), t)
        }
        if (hasBike) {
            val bx = if (showBoth) w * 0.22f + sin(t * 2.8f) * 6f else sin(t * 2.1f) * w * 0.14f
            drawVectorMotorcycle(canvas, bx, roadTop + (roadBot - roadTop) * 0.62f + sin(t * 12f) * 1.6f, min(w * 0.34f, 76f), t)
        }
    }

    private fun drawVectorCar(canvas: Canvas, cx: Float, cy: Float, cw: Float, t: Float) {
        val ch = cw * 0.44f
        canvas.save(); canvas.translate(cx, cy)
        // Headlight glow beam
        paint.color = 0x55FEF08A
        path.reset(); path.moveTo(cw * 0.46f, -ch * 0.10f); path.lineTo(cw * 0.85f, -ch * 0.35f); path.lineTo(cw * 0.85f, ch * 0.25f); path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFF0284C7.toInt()
        canvas.drawRoundRect(RectF(-cw * 0.48f, -ch * 0.18f, cw * 0.48f, ch * 0.36f), ch * 0.25f, ch * 0.25f, paint)
        canvas.drawRoundRect(RectF(-cw * 0.28f, -ch * 0.56f, cw * 0.24f, -ch * 0.08f), ch * 0.22f, ch * 0.22f, paint)
        paint.color = 0xFFBAE6FD.toInt()
        canvas.drawRect(-cw * 0.20f, -ch * 0.48f, cw * 0.16f, -ch * 0.16f, paint)
        drawWheel(canvas, -cw * 0.28f, ch * 0.36f, ch * 0.26f, t)
        drawWheel(canvas, cw * 0.28f, ch * 0.36f, ch * 0.26f, t)
        canvas.restore()
    }

    private fun drawVectorMotorcycle(canvas: Canvas, cx: Float, cy: Float, mw: Float, t: Float) {
        val mh = mw * 0.56f
        canvas.save(); canvas.translate(cx, cy)
        paint.color = 0x55FEF08A
        path.reset(); path.moveTo(mw * 0.32f, -mh * 0.15f); path.lineTo(mw * 0.72f, -mh * 0.35f); path.lineTo(mw * 0.72f, mh * 0.20f); path.close()
        canvas.drawPath(path, paint)
        drawWheel(canvas, -mw * 0.32f, mh * 0.22f, mh * 0.26f, t * 1.4f)
        drawWheel(canvas, mw * 0.32f, mh * 0.22f, mh * 0.26f, t * 1.4f)
        paint.color = 0xFFEF4444.toInt()
        canvas.drawRoundRect(RectF(-mw * 0.28f, -mh * 0.18f, mw * 0.28f, mh * 0.10f), 8f, 8f, paint)
        paint.color = 0xFFFACC15.toInt()
        canvas.drawCircle(0f, -mh * 0.40f, mh * 0.18f, paint) // Helmeted rider
        canvas.restore()
    }

    private fun drawWheel(canvas: Canvas, x: Float, y: Float, r: Float, t: Float) {
        paint.color = 0xFF020617.toInt(); canvas.drawCircle(x, y, r, paint)
        paint.color = 0xFFCBD5E1.toInt(); canvas.drawCircle(x, y, r * 0.52f, paint)
        stroke.color = 0xFF0F172A.toInt(); stroke.strokeWidth = 2f
        val ang = t * 9f
        canvas.drawLine(x - cos(ang) * r * 0.45f, y - sin(ang) * r * 0.45f, x + cos(ang) * r * 0.45f, y + sin(ang) * r * 0.45f, stroke)
    }

    private fun drawSmartNidCard(canvas: Canvas, w: Float, h: Float, tf: Typeface, t: Float, progress: Float) {
        val cw = min(w * 0.92f, h * 1.54f); val ch = cw * 0.62f
        canvas.save(); canvas.translate(0f, sin(t * 2.6f) * 4f)
        val r = RectF(-cw * 0.5f, -ch * 0.5f, cw * 0.5f, ch * 0.5f)
        paint.color = 0xFFF0F9FF.toInt(); canvas.drawRoundRect(r, 12f, 12f, paint)
        paint.color = 0xFF006A4E.toInt(); canvas.drawRect(r.left, r.top, r.right, r.top + ch * 0.22f, paint)
        paint.color = Color.WHITE; paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (ch * 0.13f).coerceIn(8f, 12f)
        canvas.drawText("জাতীয় পরিচয়পত্র • NID", 0f, r.top + ch * 0.15f, paint)
        paint.color = 0xFFFACC15.toInt()
        canvas.drawRoundRect(RectF(r.left + 12f, r.top + ch * 0.34f, r.left + cw * 0.24f, r.top + ch * 0.58f), 4f, 4f, paint)
        paint.color = 0xFF1E3A8A.toInt(); paint.textAlign = Paint.Align.LEFT; paint.textSize = (ch * 0.12f).coerceIn(7.5f, 11f)
        canvas.drawText("Smart NID Verified", r.left + cw * 0.30f, r.centerY() + 6f, paint)
        stroke.color = 0xFF1E3A8A.toInt(); stroke.strokeWidth = 2.4f; canvas.drawRoundRect(r, 12f, 12f, stroke)
        if (progress > 0.25f) drawGreenCheckBadge(canvas, r.right - 12f, r.bottom - 12f, ch * 0.16f)
        canvas.restore()
    }

    private fun drawMedicalDocScene(canvas: Canvas, w: Float, h: Float, tf: Typeface, t: Float, progress: Float) {
        val sw = min(w * 0.72f, h * 0.90f); val sh = sw * 1.12f
        val r = RectF(-sw * 0.5f, -sh * 0.5f + sin(t * 2.5f) * 3f, sw * 0.5f, sh * 0.5f + sin(t * 2.5f) * 3f)
        paint.color = Color.WHITE; canvas.drawRoundRect(r, 10f, 10f, paint)
        stroke.color = 0xFF0EA5E9.toInt(); stroke.strokeWidth = 2.4f; canvas.drawRoundRect(r, 10f, 10f, stroke)
        // Red Medical Cross
        val cr = sw * 0.16f; val cy = r.top + cr + 12f
        paint.color = 0xFFEF4444.toInt()
        canvas.drawRect(-cr * 0.36f, cy - cr, cr * 0.36f, cy + cr, paint)
        canvas.drawRect(-cr, cy - cr * 0.36f, cr, cy + cr * 0.36f, paint)
        paint.color = 0xFF0F172A.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (sw * 0.13f).coerceIn(8f, 12f)
        canvas.drawText("মেডিকেল সনদ", 0f, r.centerY() + 10f, paint)
        paint.color = 0xFF059669.toInt(); paint.textSize = (sw * 0.11f).coerceIn(7f, 10f)
        canvas.drawText("ডাক্তার স্বাক্ষরিত ✔", 0f, r.bottom - 14f, paint)
        if (progress > 0.25f) drawGreenCheckBadge(canvas, r.right - 8f, r.top + 8f, sw * 0.16f)
    }

    private fun drawAcademicCertScene(canvas: Canvas, w: Float, h: Float, tf: Typeface, t: Float, progress: Float) {
        val sw = min(w * 0.88f, h * 1.1f); val sh = sw * 0.68f
        val r = RectF(-sw * 0.5f, -sh * 0.36f, sw * 0.5f, sh * 0.64f)
        paint.color = 0xFFFFFBEB.toInt(); canvas.drawRoundRect(r, 10f, 10f, paint)
        stroke.color = 0xFFD97706.toInt(); stroke.strokeWidth = 3f; canvas.drawRoundRect(r, 10f, 10f, stroke)
        // Graduation cap floating on top
        canvas.save(); canvas.translate(0f, -sh * 0.44f + sin(t * 3.4f) * 3f)
        paint.color = 0xFF0F172A.toInt()
        path.reset(); path.moveTo(0f, -14f); path.lineTo(28f, -2f); path.lineTo(0f, 10f); path.lineTo(-28f, -2f); path.close()
        canvas.drawPath(path, paint)
        canvas.restore()
        paint.color = 0xFF78350F.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (sh * 0.17f).coerceIn(8f, 13f)
        canvas.drawText("শিক্ষাগত সনদপত্র", 0f, r.centerY() + 4f, paint)
        if (progress > 0.25f) drawGreenCheckBadge(canvas, r.right - 12f, r.bottom - 12f, sh * 0.18f)
    }

    private fun drawUtilityBillScene(canvas: Canvas, w: Float, h: Float, tf: Typeface, t: Float, progress: Float) {
        val sw = min(w * 0.78f, h * 0.98f); val sh = sw * 1.05f
        val r = RectF(-sw * 0.5f, -sh * 0.5f + sin(t * 2.8f) * 3f, sw * 0.5f, sh * 0.5f + sin(t * 2.8f) * 3f)
        paint.color = Color.WHITE; canvas.drawRoundRect(r, 10f, 10f, paint)
        stroke.color = 0xFFF59E0B.toInt(); stroke.strokeWidth = 2.6f; canvas.drawRoundRect(r, 10f, 10f, stroke)
        paint.color = 0xFF0F172A.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (sw * 0.13f).coerceIn(8f, 12f)
        canvas.drawText("ইউটিলিটি বিল", 0f, r.top + sh * 0.22f, paint)
        paint.textSize = (sw * 0.24f).coerceIn(13f, 22f)
        canvas.drawText("⚡ 🔥 💧", 0f, r.centerY() + 8f, paint)
        paint.color = 0xFF059669.toInt(); paint.textSize = (sw * 0.11f).coerceIn(7f, 10f)
        canvas.drawText("বিদ্যুৎ / গ্যাস / পানি", 0f, r.bottom - 14f, paint)
        if (progress > 0.25f) drawGreenCheckBadge(canvas, r.right - 8f, r.top + 8f, sw * 0.15f)
    }

    private fun drawPassportPhotoFrame(canvas: Canvas, w: Float, h: Float, tf: Typeface, t: Float) {
        val sz = min(w * 0.62f, h * 0.86f)
        val r = RectF(-sz * 0.42f, -sz * 0.5f, sz * 0.42f, sz * 0.5f)
        paint.color = Color.WHITE; canvas.drawRoundRect(r, 8f, 8f, paint)
        paint.color = 0xFF38BDF8.toInt(); canvas.drawRect(r.left + 8f, r.top + 8f, r.right - 8f, r.bottom - 20f, paint)
        paint.color = 0xFF0F172A.toInt()
        canvas.drawCircle(0f, -sz * 0.10f, sz * 0.16f, paint)
        canvas.drawArc(RectF(-sz * 0.28f, sz * 0.04f, sz * 0.28f, sz * 0.34f), 180f, 180f, true, paint)
        stroke.color = if ((t * 2).toInt() % 2 == 0) 0xFF0284C7.toInt() else 0xFF10B981.toInt(); stroke.strokeWidth = 2.4f
        canvas.drawRoundRect(r, 8f, 8f, stroke)
        paint.color = 0xFF0F172A.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER; paint.textSize = 9.5f
        canvas.drawText("পাসপোর্ট ছবি", 0f, r.bottom - 6f, paint)
    }

    private fun drawDocumentBundleChecklist(canvas: Canvas, w: Float, h: Float, tf: Typeface, progress: Float) {
        val sw = min(w * 0.66f, h * 0.86f); val sh = sw * 1.02f
        for (i in 2 downTo 0) {
            val ox = (i - 1) * 10f; val oy = (1 - i) * 6f
            val r = RectF(-sw * 0.5f + ox, -sh * 0.5f + oy, sw * 0.5f + ox, sh * 0.5f + oy)
            paint.color = if (i == 0) Color.WHITE else 0xFFE2E8F0.toInt()
            canvas.drawRoundRect(r, 8f, 8f, paint)
            stroke.color = 0xFF0284C7.toInt(); stroke.strokeWidth = 1.8f; canvas.drawRoundRect(r, 8f, 8f, stroke)
        }
        paint.color = 0xFF0F172A.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.LEFT
        paint.textSize = (sh * 0.12f).coerceIn(7.5f, 11f)
        val rows = listOf("NID কার্ড", "ছবি ও সনদ", "মেডিকেল")
        rows.forEachIndexed { idx, label ->
            val ry = -sh * 0.24f + idx * (sh * 0.24f)
            val tick = progress > (idx + 1) * 0.22f
            canvas.drawText(if (tick) "✅ $label" else "☐ $label", -sw * 0.36f, ry, paint)
        }
    }

    private fun drawTakaPaymentTerminal(canvas: Canvas, w: Float, h: Float, feeLabel: String, tf: Typeface, t: Float, progress: Float) {
        val pw = min(w * 0.52f, h * 0.72f); val ph = pw * 1.40f
        val r = RectF(-pw * 0.5f, -ph * 0.5f, pw * 0.5f, ph * 0.5f)
        paint.color = 0xFF0F172A.toInt(); canvas.drawRoundRect(r, 12f, 12f, paint)
        paint.color = 0xFF10B981.toInt(); canvas.drawRoundRect(RectF(r.left + 6f, r.top + 10f, r.right - 6f, r.bottom - 10f), 8f, 8f, paint)
        paint.color = Color.WHITE; paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (pw * 0.24f).coerceIn(10f, 17f)
        canvas.drawText(feeLabel.ifBlank { "৳৫১৮ / ৳৭৪৮" }, 0f, -6f, paint)
        paint.textSize = (pw * 0.15f).coerceIn(8f, 12f)
        canvas.drawText(if (progress > 0.35f) "পরিশোধ সফল ✔" else "পেমেন্ট চলছে...", 0f, 14f, paint)
        // Spinning Taka coin floating beside terminal
        val coinX = pw * 0.76f; val coinY = sin(t * 4.5f) * 8f
        val coinSx = 0.45f + 0.55f * abs(cos(t * 3.4f))
        canvas.save(); canvas.translate(coinX, coinY); canvas.scale(coinSx, 1f)
        paint.color = 0xFFFACC15.toInt(); canvas.drawCircle(0f, 0f, 18f, paint)
        stroke.color = 0xFFB45309.toInt(); stroke.strokeWidth = 2.5f; canvas.drawCircle(0f, 0f, 18f, stroke)
        paint.color = 0xFF78350F.toInt(); paint.textSize = 20f; canvas.drawText("৳", 0f, 7f, paint)
        canvas.restore()
    }

    private fun drawPortalActionScene(canvas: Canvas, w: Float, h: Float, match: BrtaSceneMatch, tf: Typeface, t: Float, progress: Float) {
        val bw = w * 0.90f; val bh = h * 0.78f
        val r = RectF(-bw * 0.5f, -bh * 0.5f, bw * 0.5f, bh * 0.5f)
        paint.color = 0xFFF8FAFC.toInt(); canvas.drawRoundRect(r, 12f, 12f, paint)
        paint.color = 0xFF006A4E.toInt(); canvas.drawRect(r.left, r.top, r.right, r.top + bh * 0.24f, paint)
        paint.color = Color.WHITE; paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (bh * 0.14f).coerceIn(8.5f, 12.5f)
        canvas.drawText("BSP Portal • bsp.brta.gov.bd", 0f, r.top + bh * 0.16f, paint)

        val statusText = when {
            match.showDownload && match.showPrint -> "⬇ ডাউনলোড ও 🖨 প্রিন্ট"
            match.showPrint -> "🖨 প্রিন্ট হচ্ছে..."
            match.showUpload -> "☁ ফাইল আপলোড"
            else -> "⬇ PDF ডাউনলোড"
        }
        paint.color = 0xFF0F172A.toInt(); paint.textSize = (bh * 0.16f).coerceIn(9f, 14f)
        canvas.drawText(statusText, 0f, r.centerY() - 2f, paint)

        // Live progress bar completing with checkmark
        val bar = RectF(r.left + 16f, r.centerY() + 12f, r.right - 16f, r.centerY() + 26f)
        paint.color = 0xFFCBD5E1.toInt(); canvas.drawRoundRect(bar, 7f, 7f, paint)
        val p = (progress * 1.15f).coerceIn(0.15f, 1f)
        paint.color = 0xFF10B981.toInt()
        canvas.drawRoundRect(RectF(bar.left, bar.top, bar.left + bar.width() * p, bar.bottom), 7f, 7f, paint)
        if (p >= 0.96f) drawGreenCheckBadge(canvas, bar.right + 2f, bar.centerY(), 11f)
        stroke.color = 0xFF006A4E.toInt(); stroke.strokeWidth = 2.4f; canvas.drawRoundRect(r, 12f, 12f, stroke)
    }

    private fun drawDalalProhibition(canvas: Canvas, w: Float, h: Float, tf: Typeface, t: Float) {
        val rad = min(w, h) * 0.36f
        val pulse = 1f + 0.06f * abs(sin(t * 7f))
        canvas.save(); canvas.scale(pulse, pulse)
        paint.color = 0xFF1E293B.toInt()
        canvas.drawCircle(0f, -rad * 0.22f, rad * 0.28f, paint)
        canvas.drawArc(RectF(-rad * 0.52f, rad * 0.08f, rad * 0.52f, rad * 0.72f), 180f, 180f, true, paint)
        stroke.color = 0xFFEF4444.toInt(); stroke.strokeWidth = rad * 0.16f
        canvas.drawCircle(0f, 0f, rad, stroke)
        canvas.drawLine(-rad * 0.70f, -rad * 0.70f, rad * 0.70f, rad * 0.70f, stroke)
        canvas.restore()
        paint.color = 0xFFFDE047.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER; paint.textSize = 13f
        canvas.drawText("দালাল থেকে সাবধান!", 0f, rad + 18f, paint)
    }

    private fun drawSelfServiceHomeDesk(canvas: Canvas, w: Float, h: Float, tf: Typeface, t: Float) {
        paint.color = 0xFF065F46.toInt()
        canvas.drawRoundRect(RectF(-w * 0.44f, -h * 0.38f, w * 0.44f, h * 0.38f), 14f, 14f, paint)
        paint.color = 0xFFFFFFFF.toInt(); paint.textAlign = Paint.Align.CENTER
        paint.textSize = min(w, h) * 0.42f
        canvas.drawText("💻", 0f, sin(t * 2.8f) * 3f + 4f, paint)
        drawGreenCheckBadge(canvas, w * 0.28f, -h * 0.24f, 15f)
        paint.color = 0xFFFDE047.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textSize = 12f
        canvas.drawText("ঘরে বসে নিজেই আবেদন", 0f, h * 0.28f, paint)
    }

    private fun drawAgeBadge(canvas: Canvas, w: Float, h: Float, label: String, tf: Typeface, t: Float, beat: Float) {
        val r = min(w, h) * 0.38f
        val sc = 1f + 0.06f * abs(sin(t * 4.5f)) + beat * 0.05f
        canvas.save(); canvas.scale(sc, sc)
        paint.color = 0xFF0EA5E9.toInt(); canvas.drawCircle(0f, 0f, r, paint)
        stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 4f; canvas.drawCircle(0f, 0f, r, stroke)
        paint.color = Color.WHITE; paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = r * 0.72f
        canvas.drawText(label, 0f, paint.textSize * 0.34f, paint)
        canvas.restore()
    }

    private fun drawHealthPulseBadge(canvas: Canvas, w: Float, h: Float, tf: Typeface, t: Float, beat: Float) {
        val r = min(w, h) * 0.36f
        val sc = 1f + 0.09f * abs(sin(t * 6.2f)) + beat * 0.06f
        canvas.save(); canvas.scale(sc, sc)
        paint.color = 0xFFEF4444.toInt(); canvas.drawCircle(0f, 0f, r, paint)
        paint.color = Color.WHITE; paint.textAlign = Paint.Align.CENTER; paint.textSize = r * 0.95f
        canvas.drawText("❤", 0f, r * 0.32f, paint)
        canvas.restore()
        paint.color = 0xFF4ADE80.toInt(); paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER; paint.textSize = 12f
        canvas.drawText("শারীরিকভাবে সুস্থ", 0f, r + 18f, paint)
    }

    private fun drawEpisodeClapperboard(canvas: Canvas, w: Float, h: Float, tf: Typeface, t: Float) {
        val bw = min(w * 0.80f, h * 1.15f); val bh = bw * 0.66f
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(RectF(-bw * 0.5f, -bh * 0.32f, bw * 0.5f, bh * 0.5f), 10f, 10f, paint)
        // Animated clapper top
        canvas.save(); canvas.translate(-bw * 0.5f, -bh * 0.32f); canvas.rotate(-10f - abs(sin(t * 3.2f)) * 10f)
        paint.color = 0xFFFACC15.toInt(); canvas.drawRect(0f, -bh * 0.22f, bw, 0f, paint)
        canvas.restore()
        stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(RectF(-bw * 0.5f, -bh * 0.32f, bw * 0.5f, bh * 0.5f), 10f, 10f, stroke)
        paint.color = Color.WHITE; paint.typeface = tf; paint.isFakeBoldText = true; paint.textAlign = Paint.Align.CENTER
        paint.textSize = (bh * 0.28f).coerceIn(11f, 18f)
        canvas.drawText("EPISODE 01", 0f, bh * 0.16f, paint)
    }

    private fun drawGreenCheckBadge(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.color = 0xFF10B981.toInt(); canvas.drawCircle(cx, cy, r, paint)
        stroke.color = Color.WHITE; stroke.strokeWidth = (r * 0.20f).coerceAtLeast(2f); stroke.strokeCap = Paint.Cap.ROUND
        path.reset()
        path.moveTo(cx - r * 0.42f, cy + r * 0.02f)
        path.lineTo(cx - r * 0.10f, cy + r * 0.34f)
        path.lineTo(cx + r * 0.46f, cy - r * 0.30f)
        canvas.drawPath(path, stroke)
    }

    private fun containsAny(text: String, vararg kws: String): Boolean = kws.any { text.contains(it) }
}
