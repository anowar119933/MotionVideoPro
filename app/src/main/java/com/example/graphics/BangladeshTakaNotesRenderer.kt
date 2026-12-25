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
import android.text.TextPaint
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * High-Detail Bangladesh Taka Banknotes & Coins Renderer for ALL circulating denominations:
 * ৳10, ৳20, ৳50, ৳100, ৳200, ৳500, ৳1000 banknotes (modeled closely after the official color
 * palettes, monuments, Shapla/watermark circles, Doel/Shaheed Minar/Shat Gombuj/Star Mosque/
 * National Martyrs' Memorial engravings, serial prefixes & shimmering security threads),
 * plus ৳1, ৳2, ৳5 government notes/coins.
 */
object BangladeshTakaNotesRenderer {

    data class TakaSpec(
        val value: Int,
        val numeralBn: String,
        val numeralEn: String,
        val titleBn: String,
        val issuerBn: String,
        val primaryHex: Int,
        val secondaryHex: Int,
        val lightTintHex: Int,
        val accentHex: Int,
        val inkHex: Int,
        val serialText: String,
        val monumentTag: String,
        val isCoinCommon: Boolean,
        val keywords: List<String>
    )

    val ALL_NOTES: List<TakaSpec> = listOf(
        TakaSpec(
            value = 1000, numeralBn = "১০০০", numeralEn = "1000",
            titleBn = "এক হাজার টাকা", issuerBn = "বাংলাদেশ ব্যাংক",
            primaryHex = 0xFFD987A8.toInt(), secondaryHex = 0xFFB04A7A.toInt(),
            lightTintHex = 0xFFFCE7F3.toInt(), accentHex = 0xFF881337.toInt(), inkHex = 0xFF4C0519.toInt(),
            serialText = "ক ট ৬৬৫৩৩৭৩", monumentTag = "SHAHEED_MINAR", isCoinCommon = false,
            keywords = listOf("১০০০ টাকা", "১,০০০ টাকা", "এক হাজার টাকা", "হাজার টাকার নোট", "৳১০০০", "৳1000", "1000 taka", "1,000 taka", "1000 tk")
        ),
        TakaSpec(
            value = 500, numeralBn = "৫০০", numeralEn = "500",
            titleBn = "পাঁচশত টাকা", issuerBn = "বাংলাদেশ ব্যাংক",
            primaryHex = 0xFFD8C2CC.toInt(), secondaryHex = 0xFF8C6B8A.toInt(),
            lightTintHex = 0xFFF3EFF4.toInt(), accentHex = 0xFF581C87.toInt(), inkHex = 0xFF2E1065.toInt(),
            serialText = "গ গ ৩৩৬৯২৯৪", monumentTag = "PARLIAMENT_MEMORIAL", isCoinCommon = false,
            keywords = listOf("৫০০ টাকা", "পাঁচশ টাকা", "পাঁচ শত টাকা", "পাঁচশত টাকা", "৳৫০০", "৳500", "500 taka", "500 tk")
        ),
        TakaSpec(
            value = 200, numeralBn = "২০০", numeralEn = "200",
            titleBn = "দুইশত টাকা", issuerBn = "বাংলাদেশ ব্যাংক",
            primaryHex = 0xFFDCD88B.toInt(), secondaryHex = 0xFFB3AA4B.toInt(),
            lightTintHex = 0xFFFEFCE8.toInt(), accentHex = 0xFF9F1239.toInt(), inkHex = 0xFF713F12.toInt(),
            serialText = "ক ক ১৬১৯৪৩৬", monumentTag = "MUJIB_200", isCoinCommon = false,
            keywords = listOf("২০০ টাকা", "দুইশ টাকা", "দুই শত টাকা", "দুইশত টাকা", "৳২০০", "৳200", "200 taka", "200 tk")
        ),
        TakaSpec(
            value = 100, numeralBn = "১০০", numeralEn = "100",
            titleBn = "একশত টাকা", issuerBn = "বাংলাদেশ ব্যাংক",
            primaryHex = 0xFFAEC5DE.toInt(), secondaryHex = 0xFF476391.toInt(),
            lightTintHex = 0xFFEFF6FF.toInt(), accentHex = 0xFF1E3A8A.toInt(), inkHex = 0xFF172554.toInt(),
            serialText = "ঙ ম ০২০৩১২১", monumentTag = "STAR_MOSQUE", isCoinCommon = false,
            keywords = listOf("১০০ টাকা", "একশ টাকা", "এক শত টাকা", "একশত টাকা", "৳১০০", "৳100", "100 taka", "100 tk")
        ),
        TakaSpec(
            value = 50, numeralBn = "৫০", numeralEn = "50",
            titleBn = "পঞ্চাশ টাকা", issuerBn = "বাংলাদেশ ব্যাংক",
            primaryHex = 0xFFE2BDC1.toInt(), secondaryHex = 0xFF9B6B73.toInt(),
            lightTintHex = 0xFFFFF1F2.toInt(), accentHex = 0xFF7F1D1D.toInt(), inkHex = 0xFF450A0A.toInt(),
            serialText = "ক ঠ ৭২৪৫৪৫৩", monumentTag = "MEMORIAL_50", isCoinCommon = false,
            keywords = listOf("৫০ টাকা", "পঞ্চাশ টাকা", "৳৫০", "৳50", "50 taka", "50 tk")
        ),
        TakaSpec(
            value = 20, numeralBn = "২০", numeralEn = "20",
            titleBn = "বিশ টাকা", issuerBn = "বাংলাদেশ ব্যাংক",
            primaryHex = 0xFFDDD87A.toInt(), secondaryHex = 0xFF2F725D.toInt(),
            lightTintHex = 0xFFF7FEE7.toInt(), accentHex = 0xFF14532D.toInt(), inkHex = 0xFF052E16.toInt(),
            serialText = "গ চ ৩২৭৬৪১০", monumentTag = "SIXTY_DOME", isCoinCommon = false,
            keywords = listOf("২০ টাকা", "বিশ টাকা", "৳২০", "৳20", "20 taka", "20 tk")
        ),
        TakaSpec(
            value = 10, numeralBn = "১০", numeralEn = "10",
            titleBn = "দশ টাকা", issuerBn = "বাংলাদেশ ব্যাংক",
            primaryHex = 0xFFE8A4BC.toInt(), secondaryHex = 0xFFB8547C.toInt(),
            lightTintHex = 0xFFFDF2F8.toInt(), accentHex = 0xFF831843.toInt(), inkHex = 0xFF500724.toInt(),
            serialText = "ট ট ০৫১৩৩০১", monumentTag = "BAITUL_MUKARRAM", isCoinCommon = false,
            keywords = listOf("১০ টাকা", "দশ টাকা", "৳১০", "৳10", "10 taka", "10 tk")
        ),
        TakaSpec(
            value = 5, numeralBn = "৫", numeralEn = "5",
            titleBn = "পাঁচ টাকা", issuerBn = "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার",
            primaryHex = 0xFF0F766E.toInt(), secondaryHex = 0xFF134E4A.toInt(),
            lightTintHex = 0xFFCCFBF1.toInt(), accentHex = 0xFF99F6E4.toInt(), inkHex = 0xFFFFFFFF.toInt(),
            serialText = "সর ৫ ৪৮২৯১০", monumentTag = "COIN", isCoinCommon = true,
            keywords = listOf("৫ টাকা", "পাঁচ টাকা", "৳৫", "৳5", "5 taka", "5 tk")
        ),
        TakaSpec(
            value = 2, numeralBn = "২", numeralEn = "2",
            titleBn = "দুই টাকা", issuerBn = "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার",
            primaryHex = 0xFFB45309.toInt(), secondaryHex = 0xFF78350F.toInt(),
            lightTintHex = 0xFFFEF3C7.toInt(), accentHex = 0xFFFDE68A.toInt(), inkHex = 0xFFFFFFFF.toInt(),
            serialText = "সর ২ ৪৮২৯১০", monumentTag = "COIN", isCoinCommon = true,
            keywords = listOf("২ টাকা", "দুই টাকা", "৳২", "৳2", "2 taka", "2 tk")
        ),
        TakaSpec(
            value = 1, numeralBn = "১", numeralEn = "1",
            titleBn = "এক টাকা", issuerBn = "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার",
            primaryHex = 0xFF6D28D9.toInt(), secondaryHex = 0xFF4C1D95.toInt(),
            lightTintHex = 0xFFF3E8FF.toInt(), accentHex = 0xFFE9D5FF.toInt(), inkHex = 0xFFFFFFFF.toInt(),
            serialText = "সর ১ ৪৮২৯১০", monumentTag = "COIN", isCoinCommon = true,
            keywords = listOf("১ টাকা", "এক টাকা", "৳১", "৳1", "1 taka", "1 tk")
        )
    )

    val PAPER_NOTES_7: List<TakaSpec> = ALL_NOTES.filter { it.value >= 10 }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rect = RectF()

    fun getByValue(value: Int): TakaSpec = ALL_NOTES.firstOrNull { it.value == value } ?: ALL_NOTES.first()

    fun matchNote(text: String): TakaSpec? {
        if (text.isBlank()) return null
        val lower = text.lowercase()
        var best: TakaSpec? = null
        var bestScore = 0
        for (note in ALL_NOTES) {
            for (kw in note.keywords) {
                val lk = kw.lowercase()
                if (com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, lk)) {
                    val score = lk.length * 10
                    if (score > bestScore) {
                        bestScore = score
                        best = note
                    }
                }
            }
        }
        return best
    }

    fun hasGenericMoneyKeyword(text: String): Boolean {
        val lower = text.lowercase()
        return listOf(
            "টাকার নোট", "বাংলাদেশি টাকা", "টাকা গোনা", "বেতন", "নগদ টাকা", "ক্যাশ টাকা",
            "টাকা", "taka note", "banknote", "cash", "salary", "notes"
        ).any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) } || lower.contains("৳")
    }

    /**
     * Draws an authentic animated fanned stack of all 7 Bangladesh Taka banknotes (10..1000)
     * when generic money/notes are mentioned without one specific denomination.
     */
    fun drawTakaFanShowcase(
        canvas: Canvas,
        area: RectF,
        typeface: Typeface,
        progress: Float,
        t: Float
    ) {
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.34f).coerceIn(0f, 1f))
        val notes = PAPER_NOTES_7.asReversed() // 10 -> 1000 layered cleanly
        val noteW = (area.width() * 0.62f).coerceIn(130f, 270f)
        val noteH = noteW * 0.45f
        val cx = area.centerX()
        val cy = area.centerY() + noteH * 0.14f

        canvas.save()
        canvas.scale(0.84f + 0.16f * enter, 0.84f + 0.16f * enter, cx, cy)
        notes.forEachIndexed { idx, spec ->
            val offset = idx - 3f
            val angle = offset * 8.5f + sin(t * 2.2f + idx * 0.5f) * 1.4f
            val tx = offset * (noteW * 0.09f)
            val ty = -abs(offset) * 4f - sin(t * 3.0f + idx) * 2.5f
            canvas.save()
            canvas.translate(cx + tx, cy + ty)
            canvas.rotate(angle)
            val nRect = RectF(-noteW * 0.5f, -noteH * 0.5f, noteW * 0.5f, noteH * 0.5f)
            drawSingleBanknote(canvas, nRect, spec, typeface, t, drawShadow = true)
            canvas.restore()
        }
        canvas.restore()
    }

    /**
     * Draws a compact crisp Taka banknote directly inside a character's hand (for COUNTING_MONEY).
     */
    fun drawMiniNoteInHand(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        width: Float,
        value: Int = 1000,
        t: Float = 0f
    ) {
        val note = getByValue(value)
        val h = width * 0.48f
        canvas.save()
        canvas.translate(cx, cy)
        // Fan of 2 notes in hand for unmistakable visual clarity
        canvas.save()
        canvas.rotate(-14f + sin(t * 6f) * 4f)
        drawSingleBanknote(canvas, RectF(-width * 0.5f, -h * 0.5f, width * 0.5f, h * 0.5f), getByValue(500), Typeface.DEFAULT_BOLD, t, false)
        canvas.restore()
        canvas.save()
        canvas.rotate(10f + sin(t * 6f + 0.6f) * 4f)
        drawSingleBanknote(canvas, RectF(-width * 0.5f, -h * 0.5f, width * 0.5f, h * 0.5f), note, Typeface.DEFAULT_BOLD, t, false)
        canvas.restore()
        canvas.restore()
    }

    /**
     * Draws an authentic, animated Bangladesh Taka banknote card (or 2-note subtle stack).
     */
    fun drawTakaCard(
        canvas: Canvas,
        area: RectF,
        note: TakaSpec,
        typeface: Typeface,
        progress: Float,
        t: Float
    ) {
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.28f).coerceIn(0f, 1f))
        val bobY = sin(t * 2.8f) * 3.5f
        val availW = area.width() * 0.92f
        val availH = area.height() * 0.88f
        val targetAspect = 2.15f
        val w = if (availW / availH > targetAspect) availH * targetAspect else availW
        val h = (w / targetAspect).coerceAtLeast(84f)
        val cx = area.centerX()
        val cy = area.centerY() + bobY
        val card = RectF(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)

        canvas.save()
        canvas.scale(0.84f + 0.16f * enter, 0.84f + 0.16f * enter, cx, cy)
        canvas.rotate(sin(t * 1.8f) * 1.5f, cx, cy)

        // Subtle back companion note for rich depth
        if (!note.isCoinCommon) {
            canvas.save()
            canvas.translate(-8f, -10f)
            canvas.rotate(-4.5f, cx, cy)
            drawSingleBanknote(canvas, card, note, typeface, t, drawShadow = true)
            canvas.restore()
        }

        drawSingleBanknote(canvas, card, note, typeface, t, drawShadow = true)
        canvas.restore()
    }

    private fun drawSingleBanknote(
        canvas: Canvas,
        card: RectF,
        note: TakaSpec,
        typeface: Typeface,
        t: Float,
        drawShadow: Boolean
    ) {
        val w = card.width()
        val h = card.height()
        val corner = (h * 0.08f).coerceIn(4f, 12f)

        if (drawShadow) {
            paint.shader = null
            paint.color = Color.argb(110, 2, 6, 23)
            rect.set(card.left + 3f, card.top + 6f, card.right + 3f, card.bottom + 8f)
            canvas.drawRoundRect(rect, corner, corner, paint)
        }

        canvas.save()
        path.reset()
        path.addRoundRect(card, corner, corner, Path.Direction.CW)
        canvas.clipPath(path)

        // Authentic soft paper base + denomination gradient
        paint.shader = LinearGradient(
            card.left, card.top, card.right, card.bottom,
            intArrayOf(note.lightTintHex, note.primaryHex, note.secondaryHex),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(card, paint)
        paint.shader = null

        // Decorative banknote edge bands
        paint.color = note.secondaryHex
        canvas.drawRect(card.left, card.top, card.left + w * 0.055f, card.bottom, paint)
        canvas.drawRect(card.right - w * 0.045f, card.top, card.right, card.bottom, paint)

        // Subtle guilloché concentric security web
        stroke.color = Color.argb(42, 255, 255, 255)
        stroke.strokeWidth = (h * 0.01f).coerceAtLeast(0.8f)
        for (i in 1..4) {
            canvas.drawCircle(card.centerX(), card.centerY(), h * 0.18f * i, stroke)
        }

        // Authentic outer ornate double frame
        stroke.color = note.accentHex
        stroke.strokeWidth = (h * 0.016f).coerceAtLeast(1.2f)
        rect.set(card.left + w * 0.025f, card.top + h * 0.05f, card.right - w * 0.025f, card.bottom - h * 0.05f)
        canvas.drawRoundRect(rect, corner * 0.6f, corner * 0.6f, stroke)

        // Shimmering vertical silver security thread
        val threadX = card.left + w * (if (note.value == 500 || note.value == 100) 0.61f else 0.35f)
        val shimmer = (155 + (100 * sin(t * 5f)).toInt()).coerceIn(100, 255)
        paint.color = Color.argb(shimmer, 226, 232, 240)
        canvas.drawRect(threadX, card.top, threadX + (w * 0.014f).coerceAtLeast(1.6f), card.bottom, paint)

        // Draw denomination-specific authentic monument / watermark / motif
        drawNoteArtwork(canvas, card, note)

        if (w >= 95f) {
            // Issuer Header ("বাংলাদেশ ব্যাংক")
            paint.typeface = typeface
            paint.isFakeBoldText = true
            paint.textAlign = Paint.Align.CENTER
            paint.color = note.inkHex
            paint.textSize = (h * 0.125f).coerceIn(7f, 15f)
            canvas.drawText(note.issuerBn, card.centerX() + w * 0.05f, card.top + h * 0.19f, paint)

            // Promise micro-line on larger views
            if (w >= 145f) {
                paint.isFakeBoldText = false
                paint.color = Color.argb(190, Color.red(note.inkHex), Color.green(note.inkHex), Color.blue(note.inkHex))
                paint.textSize = (h * 0.052f).coerceIn(5f, 8.5f)
                canvas.drawText("চাহিবামাত্র ইহার বাহককে দিতে বাধ্য থাকিবে", card.centerX() + w * 0.05f, card.top + h * 0.27f, paint)
            }

            // Bengali Words Title ("এক হাজার টাকা", "পাঁচশত টাকা", etc.)
            textPaint.typeface = typeface
            textPaint.isFakeBoldText = true
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.color = note.accentHex
            textPaint.textSize = (h * 0.155f).coerceIn(8f, 20f)
            canvas.drawText(note.titleBn, card.centerX() + w * 0.05f, card.top + h * 0.44f, textPaint)

            // Corner Bengali & English Numerals matching official banknotes
            paint.isFakeBoldText = true
            paint.textAlign = Paint.Align.LEFT
            paint.color = if (note.isCoinCommon) Color.WHITE else note.inkHex
            paint.textSize = (h * 0.175f).coerceIn(7.5f, 22f)
            canvas.drawText(note.numeralBn, card.left + w * 0.068f, card.top + h * 0.22f, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.color = if (note.value == 1000) 0xFF9F1239.toInt() else note.inkHex
            canvas.drawText(note.numeralEn, card.right - w * 0.056f, card.top + h * 0.22f, paint)

            paint.textAlign = Paint.Align.LEFT
            paint.textSize = (h * 0.165f).coerceIn(7.5f, 20f)
            paint.color = note.inkHex
            canvas.drawText("৳${note.numeralBn}", card.left + w * 0.068f, card.bottom - h * 0.11f, paint)

            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(note.numeralEn, card.right - w * 0.056f, card.bottom - h * 0.11f, paint)

            // Official Serial numbers
            if (w >= 130f) {
                paint.textAlign = Paint.Align.LEFT
                paint.color = Color.argb(225, 15, 23, 42)
                paint.textSize = (h * 0.072f).coerceIn(5.5f, 10f)
                canvas.drawText(note.serialText, card.left + w * 0.07f, card.bottom - h * 0.28f, paint)
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(note.serialText, card.right - w * 0.06f, card.top + h * 0.34f, paint)
            }
        } else {
            // Ultra-compact mini hand-held note label
            paint.typeface = typeface
            paint.isFakeBoldText = true
            paint.textAlign = Paint.Align.CENTER
            paint.color = note.inkHex
            paint.textSize = (h * 0.42f).coerceIn(7f, 14f)
            canvas.drawText("৳${note.numeralBn}", card.centerX(), card.centerY() + paint.textSize * 0.34f, paint)
        }

        // Metallic Spinning Coin accent for ১, ২, ৫ টাকা
        if (note.isCoinCommon) {
            val cr = (h * 0.22f).coerceIn(10f, 24f)
            val coinX = card.right - cr - w * 0.08f
            val coinY = card.centerY()
            val coinSx = 0.50f + 0.50f * abs(cos(t * 3.0f))
            canvas.save()
            canvas.translate(coinX, coinY)
            canvas.scale(coinSx, 1f)
            paint.color = 0xFFE2E8F0.toInt()
            canvas.drawCircle(0f, 0f, cr, paint)
            stroke.color = 0xFF64748B.toInt()
            stroke.strokeWidth = 2f
            canvas.drawCircle(0f, 0f, cr * 0.85f, stroke)
            paint.color = 0xFF0F172A.toInt()
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = cr * 0.90f
            canvas.drawText(note.numeralBn, 0f, cr * 0.32f, paint)
            canvas.restore()
        }

        // Holographic sheen sweep
        val sx = card.left + w * (((t * 0.42f) % 1.8f) - 0.4f)
        paint.shader = LinearGradient(
            sx - w * 0.14f, card.top, sx + w * 0.14f, card.bottom,
            intArrayOf(Color.TRANSPARENT, Color.argb(65, 255, 255, 255), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(card, paint)
        paint.shader = null

        canvas.restore()
        stroke.color = note.accentHex
        stroke.strokeWidth = (h * 0.02f).coerceIn(1.2f, 2.5f)
        canvas.drawRoundRect(card, corner, corner, stroke)
    }

    private fun drawNoteArtwork(canvas: Canvas, card: RectF, note: TakaSpec) {
        val w = card.width()
        val h = card.height()
        when (note.monumentTag) {
            "SHAHEED_MINAR" -> {
                // ৳1000: White watermark right, Shaheed Minar + iconic RED SUN on left!
                paint.color = 0x88FFFFFF.toInt()
                canvas.drawCircle(card.left + w * 0.78f, card.centerY(), h * 0.34f, paint)
                val sx = card.left + w * 0.28f
                val baseY = card.bottom - h * 0.20f
                // Red glowing circle sun
                paint.color = 0xCCDC2626.toInt()
                canvas.drawCircle(sx, baseY - h * 0.26f, h * 0.14f, paint)
                // Central & flanking Shaheed Minar pillars
                paint.color = 0xAA881337.toInt()
                val pillarH = h * 0.44f
                canvas.drawRect(sx - w * 0.015f, baseY - pillarH, sx + w * 0.015f, baseY, paint)
                canvas.drawRect(sx - w * 0.06f, baseY - pillarH * 0.74f, sx - w * 0.042f, baseY, paint)
                canvas.drawRect(sx + w * 0.042f, baseY - pillarH * 0.74f, sx + w * 0.06f, baseY, paint)
                canvas.drawRect(sx - w * 0.10f, baseY - pillarH * 0.56f, sx - w * 0.084f, baseY, paint)
                canvas.drawRect(sx + w * 0.084f, baseY - pillarH * 0.56f, sx + w * 0.10f, baseY, paint)
                // Steps base
                canvas.drawRect(sx - w * 0.12f, baseY, sx + w * 0.12f, baseY + h * 0.05f, paint)
            }
            "PARLIAMENT_MEMORIAL" -> {
                // ৳500: Curved watermark left + Martyrs' Memorial diamond right + dome palace
                paint.color = 0xAAFFFFFF.toInt()
                canvas.drawCircle(card.left + w * 0.18f, card.centerY(), h * 0.42f, paint)
                // Dome building silhouette center
                val cx = card.centerX() - w * 0.04f
                val by = card.bottom - h * 0.20f
                paint.color = 0x779A6B52.toInt()
                canvas.drawRect(cx - w * 0.13f, by - h * 0.22f, cx + w * 0.13f, by, paint)
                canvas.drawCircle(cx, by - h * 0.22f, h * 0.12f, paint)
                // Martyrs' Memorial on right
                val mx = card.left + w * 0.78f
                paint.color = 0x88334155.toInt()
                path.reset()
                path.moveTo(mx, card.top + h * 0.22f)
                path.lineTo(mx - w * 0.09f, by)
                path.lineTo(mx + w * 0.09f, by)
                path.close()
                canvas.drawPath(path, paint)
            }
            "MUJIB_200" -> {
                // ৳200: Portrait vignette oval left + pink floral guilloché + red double highlight
                val px = card.left + w * 0.21f
                val py = card.centerY() + h * 0.05f
                drawClassicPortraitSilhouette(canvas, px, py, h * 0.36f, 0xFF713F12.toInt())
                // Pink floral emblem accents
                paint.color = 0x55BE185D.toInt()
                for (i in 0..4) {
                    canvas.drawCircle(card.left + w * 0.08f, card.top + h * (0.28f + i * 0.12f), h * 0.036f, paint)
                }
            }
            "STAR_MOSQUE" -> {
                // ৳100: White watermark strip left + Star Mosque domes + Martyrs' Memorial silver motif
                paint.color = 0xAAFFFFFF.toInt()
                canvas.drawRect(card.left + w * 0.05f, card.top + h * 0.05f, card.left + w * 0.29f, card.bottom - h * 0.05f, paint)
                // Star Mosque domes right-center
                val bx = card.left + w * 0.72f
                val by = card.bottom - h * 0.20f
                paint.color = 0x661E3A8A.toInt()
                canvas.drawRect(bx - w * 0.16f, by - h * 0.20f, bx + w * 0.16f, by, paint)
                for (i in -1..1) {
                    canvas.drawCircle(bx + i * w * 0.08f, by - h * 0.20f, h * 0.085f, paint)
                }
                // 3 tactile blue security dots right edge
                paint.color = 0xFF1E3A8A.toInt()
                canvas.drawCircle(card.right - w * 0.08f, card.centerY() - h * 0.06f, h * 0.032f, paint)
                canvas.drawCircle(card.right - w * 0.08f, card.centerY() + h * 0.06f, h * 0.032f, paint)
                canvas.drawCircle(card.right - w * 0.055f, card.centerY(), h * 0.032f, paint)
            }
            "MEMORIAL_50" -> {
                // ৳50: Portrait silhouette left + National Martyrs' Memorial spire center
                drawClassicPortraitSilhouette(canvas, card.left + w * 0.21f, card.centerY() + h * 0.04f, h * 0.36f, 0xFF5A2E2E.toInt())
                val mx = card.centerX() + w * 0.04f
                val by = card.bottom - h * 0.20f
                paint.color = 0x557F1D1D.toInt()
                path.reset()
                path.moveTo(mx, card.top + h * 0.20f)
                path.lineTo(mx - w * 0.07f, by)
                path.lineTo(mx + w * 0.07f, by)
                path.close()
                canvas.drawPath(path, paint)
            }
            "SIXTY_DOME" -> {
                // ৳20: Bright white watermark circle left + Sixty Dome Mosque oval right!
                paint.color = 0xDDFFFFFF.toInt()
                canvas.drawCircle(card.left + w * 0.20f, card.centerY(), h * 0.34f, paint)
                val ox = card.left + w * 0.77f
                val oy = card.centerY() + h * 0.04f
                paint.color = 0xAAFFFFFF.toInt()
                rect.set(ox - w * 0.16f, oy - h * 0.26f, ox + w * 0.16f, oy + h * 0.26f)
                canvas.drawOval(rect, paint)
                stroke.color = 0xFF14532D.toInt()
                stroke.strokeWidth = 2f
                canvas.drawOval(rect, stroke)
                // Mosque roof & domes
                paint.color = 0xBB1F2937.toInt()
                canvas.drawRect(ox - w * 0.11f, oy - h * 0.04f, ox + w * 0.11f, oy + h * 0.12f, paint)
                for (i in -2..2) {
                    canvas.drawCircle(ox + i * w * 0.042f, oy - h * 0.05f, h * 0.045f, paint)
                }
            }
            "BAITUL_MUKARRAM" -> {
                // ৳10: Circular Shapla emblem left + Baitul Mukarram / Mosque arch + Doel bird accent right!
                val lx = card.left + w * 0.21f
                val ly = card.centerY()
                paint.color = 0x44FFFFFF.toInt()
                canvas.drawCircle(lx, ly, h * 0.34f, paint)
                stroke.color = 0xAA831843.toInt()
                stroke.strokeWidth = 2f
                canvas.drawCircle(lx, ly, h * 0.32f, stroke)
                // Shapla petals center
                paint.color = 0x99831843.toInt()
                for (i in -2..2) {
                    canvas.drawOval(RectF(lx + i * h * 0.05f - h * 0.03f, ly - h * 0.12f, lx + i * h * 0.05f + h * 0.03f, ly + h * 0.08f), paint)
                }
                // Baitul Mukarram facade bottom-right
                val bx = card.left + w * 0.68f
                val by = card.bottom - h * 0.14f
                paint.color = 0x77831843.toInt()
                canvas.drawRect(bx - w * 0.16f, by - h * 0.28f, bx + w * 0.16f, by, paint)
                paint.color = 0xAAFFFFFF.toInt()
                canvas.drawRect(bx - w * 0.04f, by - h * 0.18f, bx + w * 0.04f, by, paint)
                // Tiny blue Doel bird mark top-right
                paint.color = 0xAA0284C7.toInt()
                canvas.drawOval(RectF(card.right - w * 0.14f, card.top + h * 0.34f, card.right - w * 0.07f, card.top + h * 0.44f), paint)
            }
        }
    }

    private fun drawClassicPortraitSilhouette(canvas: Canvas, cx: Float, cy: Float, r: Float, tint: Int) {
        paint.shader = RadialGradient(cx, cy, r * 1.1f, intArrayOf(Color.argb(65, Color.red(tint), Color.green(tint), Color.blue(tint)), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, r * 1.1f, paint)
        paint.shader = null
        // Formal shoulders & collar
        paint.color = Color.argb(145, Color.red(tint), Color.green(tint), Color.blue(tint))
        path.reset()
        path.moveTo(cx - r * 0.62f, cy + r * 0.72f)
        path.quadTo(cx - r * 0.50f, cy + r * 0.18f, cx, cy + r * 0.16f)
        path.quadTo(cx + r * 0.50f, cy + r * 0.18f, cx + r * 0.62f, cy + r * 0.72f)
        path.close()
        canvas.drawPath(path, paint)
        // Head oval
        canvas.drawOval(RectF(cx - r * 0.30f, cy - r * 0.52f, cx + r * 0.30f, cy + r * 0.18f), paint)
        // Subtle glasses line
        stroke.color = Color.argb(165, 255, 255, 255)
        stroke.strokeWidth = 1.6f
        canvas.drawCircle(cx - r * 0.11f, cy - r * 0.18f, r * 0.08f, stroke)
        canvas.drawCircle(cx + r * 0.11f, cy - r * 0.18f, r * 0.08f, stroke)
    }
}
