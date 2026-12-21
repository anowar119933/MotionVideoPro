package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Original-Design Bangladesh Currency Renderer for ALL 10 circulating Taka notes & coins
 * (১, ২, ৫, ১০, ২০, ৫০, ১০০, ২০০, ৫০০, ১,০০০ টাকা).
 * Features authentic Bangladesh Bank color themes, guilloché ornamental borders, shimmering
 * silver security threads, serial numbers, Bengali numerals, and spinning coin visuals.
 */
object BangladeshTakaNotesRenderer {

    data class TakaSpec(
        val value: Int,
        val numeralBn: String,
        val titleBn: String,
        val issuerBn: String,
        val primaryHex: Int,
        val secondaryHex: Int,
        val accentHex: Int,
        val serialPrefix: String,
        val isCoinCommon: Boolean,
        val keywords: List<String>
    )

    val ALL_NOTES: List<TakaSpec> = listOf(
        TakaSpec(1000, "৳১,০০০", "এক হাজার টাকা", "বাংলাদেশ ব্যাংক",
            0xFF6B21A8.toInt(), 0xFF831843.toInt(), 0xFFFDE68A.toInt(), "খঘ ১০০০", false,
            listOf("১০০০ টাকা", "১,০০০ টাকা", "এক হাজার টাকা", "হাজার টাকার নোট", "1000 taka", "1,000 taka", "1000 tk")),
        TakaSpec(500, "৳৫০০", "পাঁচ শত টাকা", "বাংলাদেশ ব্যাংক",
            0xFF047857.toInt(), 0xFF065F46.toInt(), 0xFFBBF7D0.toInt(), "কগ ০৫০০", false,
            listOf("৫০০ টাকা", "পাঁচশ টাকা", "পাঁচ শত টাকা", "500 taka", "500 tk")),
        TakaSpec(200, "৳২০০", "দুই শত টাকা", "বাংলাদেশ ব্যাংক",
            0xFFCA8A04.toInt(), 0xFF854D0E.toInt(), 0xFFFEF08A.toInt(), "ঙচ ০২০০", false,
            listOf("২০০ টাকা", "দুইশ টাকা", "দুই শত টাকা", "200 taka", "200 tk")),
        TakaSpec(100, "৳১০০", "এক শত টাকা", "বাংলাদেশ ব্যাংক",
            0xFF0284C7.toInt(), 0xFF1E3A8A.toInt(), 0xFFBAE6FD.toInt(), "চছ ০১০০", false,
            listOf("১০০ টাকা", "একশ টাকা", "এক শত টাকা", "100 taka", "100 tk")),
        TakaSpec(50, "৳৫০", "পঞ্চাশ টাকা", "বাংলাদেশ ব্যাংক",
            0xFFC2410C.toInt(), 0xFF7C2D12.toInt(), 0xFFFED7AA.toInt(), "জঝ ০০৫০", false,
            listOf("৫০ টাকা", "পঞ্চাশ টাকা", "50 taka", "50 tk")),
        TakaSpec(20, "৳২০", "বিশ টাকা", "বাংলাদেশ ব্যাংক",
            0xFF15803D.toInt(), 0xFF14532D.toInt(), 0xFFD9F99D.toInt(), "টঠ ০০২০", false,
            listOf("২০ টাকা", "বিশ টাকা", "20 taka", "20 tk")),
        TakaSpec(10, "৳১০", "দশ টাকা", "বাংলাদেশ ব্যাংক",
            0xFFBE185D.toInt(), 0xFF881337.toInt(), 0xFFFBCFE8.toInt(), "ডঢ ০০১০", false,
            listOf("১০ টাকা", "দশ টাকা", "10 taka", "10 tk")),
        TakaSpec(5, "৳৫", "পাঁচ টাকা", "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার",
            0xFF0F766E.toInt(), 0xFF134E4A.toInt(), 0xFF99F6E4.toInt(), "সর ৫", true,
            listOf("৫ টাকা", "পাঁচ টাকা", "5 taka", "5 tk")),
        TakaSpec(2, "৳২", "দুই টাকা", "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার",
            0xFFB45309.toInt(), 0xFF78350F.toInt(), 0xFFFDE68A.toInt(), "সর ২", true,
            listOf("২ টাকা", "দুই টাকা", "2 taka", "2 tk")),
        TakaSpec(1, "৳১", "এক টাকা", "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার",
            0xFF6D28D9.toInt(), 0xFF4C1D95.toInt(), 0xFFE9D5FF.toInt(), "সর ১", true,
            listOf("১ টাকা", "এক টাকা", "1 taka", "1 tk"))
    )

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rect = RectF()

    fun matchNote(text: String): TakaSpec? {
        if (text.isBlank()) return null
        val lower = text.lowercase()
        var best: TakaSpec? = null
        var bestScore = 0
        for (note in ALL_NOTES) {
            for (kw in note.keywords) {
                val lk = kw.lowercase()
                if (lower.contains(lk)) {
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

    /**
     * Draws an authentic, original-design animated Bangladesh Taka banknote (+ spinning coin for ১/২/৫ টাকা).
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
        val bobY = sin(t * 2.8f) * 3f
        val pad = min(area.width(), area.height()) * 0.04f
        val w = (area.width() - pad * 2f).coerceAtLeast(145f)
        val h = (area.height() - pad * 2f).coerceAtLeast(92f)
        val cx = area.centerX()
        val cy = area.centerY() + bobY
        val card = RectF(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
        val corner = 12f

        canvas.save()
        canvas.scale(0.86f + 0.14f * enter, 0.86f + 0.14f * enter, cx, cy)
        canvas.rotate(sin(t * 1.8f) * 1.5f, cx, cy)

        // Elevated shadow
        paint.shader = null
        paint.color = Color.argb(120, 2, 6, 23)
        rect.set(card.left + 4f, card.top + 8f, card.right + 4f, card.bottom + 10f)
        canvas.drawRoundRect(rect, corner, corner, paint)

        canvas.save()
        path.reset()
        path.addRoundRect(card, corner, corner, Path.Direction.CW)
        canvas.clipPath(path)

        // Banknote Gradient Body
        paint.shader = LinearGradient(
            card.left, card.top, card.right, card.bottom,
            intArrayOf(note.primaryHex, note.secondaryHex), null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(card, paint)
        paint.shader = null

        // Subtle ornamental guilloché concentric rings
        stroke.color = Color.argb(38, 255, 255, 255)
        stroke.strokeWidth = 1.4f
        for (i in 1..4) {
            canvas.drawCircle(card.centerX(), card.centerY(), h * 0.22f * i, stroke)
        }

        // Inner currency frame
        stroke.color = note.accentHex
        stroke.strokeWidth = 2.2f
        rect.set(card.left + 7f, card.top + 7f, card.right - 7f, card.bottom - 7f)
        canvas.drawRoundRect(rect, 7f, 7f, stroke)

        // Shimmering vertical security thread
        val threadX = card.left + card.width() * 0.34f
        val shimmer = (160 + (95 * sin(t * 5f)).toInt()).coerceIn(100, 255)
        paint.color = Color.argb(shimmer, 226, 232, 240)
        canvas.drawRect(threadX, card.top, threadX + 4f, card.bottom, paint)

        // Issuer header
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.color = note.accentHex
        paint.textSize = (card.height() * 0.115f).coerceIn(9f, 14f)
        canvas.drawText(note.issuerBn, card.left + 14f, card.top + card.height() * 0.23f, paint)

        // Large Bengali Denomination Centerpiece
        textPaint.typeface = typeface
        textPaint.isFakeBoldText = true
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = Color.WHITE
        textPaint.textSize = (card.height() * 0.34f).coerceIn(22f, 44f)
        textPaint.setShadowLayer(4f, 0f, 2f, Color.argb(180, 0, 0, 0))
        canvas.drawText(note.numeralBn, card.centerX() + 12f, card.centerY() + textPaint.textSize * 0.26f, textPaint)
        textPaint.clearShadowLayer()

        // Subtitle in Bengali words
        paint.textAlign = Paint.Align.CENTER
        paint.color = note.accentHex
        paint.textSize = (card.height() * 0.12f).coerceIn(9f, 15f)
        canvas.drawText(note.titleBn, card.centerX() + 12f, card.bottom - card.height() * 0.18f, paint)

        // Serial Number bottom-left
        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.argb(220, 255, 255, 255)
        paint.textSize = (card.height() * 0.088f).coerceIn(7.5f, 11f)
        canvas.drawText("${note.serialPrefix} 482910", card.left + 14f, card.bottom - 12f, paint)

        // Metallic Spinning Coin accent for ১, ২, ৫ টাকা
        if (note.isCoinCommon) {
            val cr = (card.height() * 0.20f).coerceIn(14f, 26f)
            val coinX = card.right - cr - 14f
            val coinY = card.top + cr + 14f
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
            canvas.drawText(note.numeralBn.replace("৳", ""), 0f, cr * 0.32f, paint)
            canvas.restore()
        } else {
            // Denomination badge top-right
            paint.textAlign = Paint.Align.RIGHT
            paint.color = Color.WHITE
            paint.textSize = (card.height() * 0.14f).coerceIn(10f, 18f)
            canvas.drawText(note.numeralBn, card.right - 14f, card.top + card.height() * 0.24f, paint)
        }

        // Holographic sheen sweep
        val sx = card.left + card.width() * (((t * 0.45f) % 1.8f) - 0.4f)
        paint.shader = LinearGradient(
            sx - 26f, card.top, sx + 26f, card.bottom,
            intArrayOf(Color.TRANSPARENT, Color.argb(65, 255, 255, 255), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(card, paint)
        paint.shader = null

        canvas.restore()
        stroke.color = note.accentHex
        stroke.strokeWidth = 2.4f
        canvas.drawRoundRect(card, corner, corner, stroke)
        canvas.restore()
    }
}
