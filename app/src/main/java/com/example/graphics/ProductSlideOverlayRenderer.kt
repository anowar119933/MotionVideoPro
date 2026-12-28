package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.MotionSlide
import com.example.data.ProductCatalog
import com.example.data.ProductCatalog.ProductItem
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Resolves grocery & homemade products for a [MotionSlide] and renders them either as:
 * 1) Full animated Hero Product Showcase card (Mode B / preview dialog) showing 1–3 items side-by-side
 *    with spotlight rays, group badge, logo emblem, and Bengali label.
 * 2) Compact non-overlapping floating glass badge in the upper-right safe corner (Mode A & room/shop scenes).
 */
object ProductSlideOverlayRenderer {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val rect = RectF()

    fun resolveProductsForSlide(slide: MotionSlide, maxResults: Int = 3): List<ProductItem> {
        val manual = ProductCatalog.findByKey(slide.productKey)
        if (manual != null) return listOf(manual)
        val combined = "${slide.settingDetails} ${slide.text}"
        return ProductCatalog.matchProducts(combined, maxResults = maxResults)
    }

    /**
     * Full animated product showcase panel for Mode B slides and the studio preview box.
     */
    fun drawHeroProductShowcase(
        canvas: Canvas,
        zone: RectF,
        products: List<ProductItem>,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        if (products.isEmpty() || zone.width() < 40f || zone.height() < 40f) return
        val items = products.take(3)
        val primary = items.first()
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.28f).coerceIn(0f, 1f))
        val cx = zone.centerX()
        val cy = zone.centerY()
        val w = zone.width()
        val h = zone.height()
        val minDim = min(w, h)

        canvas.save()
        canvas.clipRect(zone)

        // Subtle radial spotlight behind products
        fill.shader = RadialGradient(
            cx, cy - h * 0.06f, minDim * 0.72f,
            intArrayOf(withAlpha(primary.accentHex, 92), withAlpha(primary.primaryHex, 46), Color.TRANSPARENT),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(zone, fill)
        fill.shader = null

        // Rotating spotlight rays
        val rayCount = 10
        val baseAngle = t * 0.35f
        val rayLen = minDim * 0.65f
        stroke.color = Color.argb((26 + beat * 24).toInt().coerceIn(18, 56), 255, 255, 255)
        stroke.strokeWidth = (minDim * 0.025f).coerceIn(2f, 10f)
        for (i in 0 until rayCount) {
            val a = baseAngle + (i * Math.PI * 2.0 / rayCount).toFloat()
            canvas.drawLine(
                cx + cos(a) * minDim * 0.12f,
                cy - h * 0.04f + sin(a) * minDim * 0.12f,
                cx + cos(a) * rayLen,
                cy - h * 0.04f + sin(a) * rayLen,
                stroke
            )
        }

        // Top category pill badge ("মুদি দোকান" / "হোমমেড পণ্য")
        val pillH = (h * 0.125f).coerceIn(22f, 34f)
        val groupLabel = if (items.all { it.group == ProductCatalog.ProductGroup.HOMEMADE }) {
            "হোমমেড পণ্য • ${primary.subCategory.shortBn}"
        } else {
            "${primary.group.labelBn} • ${primary.subCategory.shortBn}"
        }
        textPaint.typeface = tf
        textPaint.textSize = (pillH * 0.54f).coerceIn(10f, 17f)
        val pillW = (textPaint.measureText(groupLabel) + pillH * 1.15f).coerceAtMost(w * 0.88f)
        val pillTop = zone.top + (h * 0.045f).coerceIn(6f, 14f)
        rect.set(cx - pillW * 0.5f, pillTop, cx + pillW * 0.5f, pillTop + pillH)
        fill.color = withAlpha(primary.subCategory.badgeHex, 232)
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, fill)
        stroke.color = Color.argb(200, 255, 255, 255)
        stroke.strokeWidth = 1.5f
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, stroke)
        textPaint.color = Color.WHITE
        val pillFm = textPaint.fontMetrics
        canvas.drawText(groupLabel, cx, rect.centerY() - (pillFm.ascent + pillFm.descent) * 0.5f, textPaint)

        // Side-by-side podium cards for 1, 2, or 3 detected products
        val cardsTop = pillTop + pillH + (h * 0.045f).coerceIn(6f, 14f)
        val cardsBot = zone.bottom - (h * 0.045f).coerceIn(6f, 14f)
        val availH = (cardsBot - cardsTop).coerceAtLeast(40f)
        val gap = (w * 0.03f).coerceIn(6f, 16f)
        val cardW = ((w * 0.92f - gap * (items.size - 1)) / items.size).coerceAtMost(availH * 1.05f)
        val totalW = cardW * items.size + gap * (items.size - 1)
        val startX = cx - totalW * 0.5f

        items.forEachIndexed { idx, item ->
            val cardLeft = startX + idx * (cardW + gap)
            val cardEnter = DynamicMotionWidgets.easeOutBack(((progress - idx * 0.06f) / 0.28f).coerceIn(0f, 1f))
            val sc = 0.72f + 0.28f * cardEnter
            val cardRect = RectF(cardLeft, cardsTop, cardLeft + cardW, cardsBot)

            canvas.save()
            canvas.scale(sc, sc, cardRect.centerX(), cardRect.centerY())

            // Frosted podium card
            fill.shader = LinearGradient(
                cardRect.left, cardRect.top, cardRect.left, cardRect.bottom,
                intArrayOf(
                    Color.argb(186, 15, 23, 42),
                    Color.argb(226, 22, 34, 58)
                ),
                null,
                Shader.TileMode.CLAMP
            )
            val cr = (min(cardW, availH) * 0.11f).coerceIn(12f, 22f)
            canvas.drawRoundRect(cardRect, cr, cr, fill)
            fill.shader = null

            stroke.color = withAlpha(item.accentHex, 195)
            stroke.strokeWidth = 2.2f
            canvas.drawRoundRect(cardRect, cr, cr, stroke)

            // Illustrated product
            val labelH = (availH * 0.25f).coerceIn(22f, 38f)
            val illSize = min(cardW * 0.78f, (availH - labelH) * 0.88f)
            val illCy = cardRect.top + (availH - labelH) * 0.52f
            ProductItemIllustrations.drawProduct(
                canvas = canvas,
                item = item,
                cx = cardRect.centerX(),
                cy = illCy,
                size = illSize,
                tf = tf,
                t = t
            )

            // Bengali product name at bottom of podium card
            val nameY = cardRect.bottom - labelH * 0.36f
            textPaint.typeface = tf
            textPaint.color = Color.WHITE
            val maxNameW = cardW * 0.90f
            var fontSize = (labelH * 0.52f).coerceIn(10f, 18f)
            textPaint.textSize = fontSize
            while (fontSize > 9f && textPaint.measureText(item.nameBn) > maxNameW) {
                fontSize -= 0.7f
                textPaint.textSize = fontSize
            }
            val displayName = ellipsizeText(item.nameBn, textPaint, maxNameW)
            canvas.drawText(displayName, cardRect.centerX(), nameY, textPaint)

            canvas.restore()
        }

        // Subtle pulse rim when enter completes
        if (enter >= 0.98f && beat > 0.2f) {
            stroke.color = withAlpha(primary.accentHex, (beat * 70f).toInt().coerceIn(0, 80))
            stroke.strokeWidth = 3f
            canvas.drawRoundRect(zone, 18f, 18f, stroke)
        }

        canvas.restore()
    }

    /**
     * Compact non-overlapping upper-right glass card overlay used when characters or full-room/shop
     * scenes are active so faces and bottom subtitles stay completely unobstructed.
     */
    fun drawFloatingProductBadge(
        canvas: Canvas,
        area: RectF,
        products: List<ProductItem>,
        tf: Typeface,
        progress: Float,
        t: Float
    ) {
        if (products.isEmpty() || area.width() < 150f || area.height() < 120f) return
        val items = products.take(2)
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.25f).coerceIn(0f, 1f))
        val badgeW = if (items.size == 1) {
            (area.width() * 0.30f).coerceIn(92f, 148f)
        } else {
            (area.width() * 0.44f).coerceIn(156f, 224f)
        }
        val badgeH = (badgeW * (if (items.size == 1) 1.05f else 0.72f)).coerceIn(88f, 154f)
        val margin = (area.width() * 0.028f).coerceIn(8f, 18f)
        val right = area.right - margin
        val top = area.top + margin
        rect.set(right - badgeW, top, right, top + badgeH)

        canvas.save()
        canvas.scale(0.8f + 0.2f * enter, 0.8f + 0.2f * enter, rect.centerX(), rect.centerY())

        // Soft drop shadow + translucent glass card
        fill.color = Color.argb(120, 0, 0, 0)
        canvas.drawRoundRect(RectF(rect.left + 3f, rect.top + 5f, rect.right + 3f, rect.bottom + 5f), 16f, 16f, fill)

        fill.shader = LinearGradient(
            rect.left, rect.top, rect.left, rect.bottom,
            intArrayOf(Color.argb(226, 15, 23, 42), Color.argb(240, 26, 39, 64)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(rect, 16f, 16f, fill)
        fill.shader = null

        stroke.color = withAlpha(items.first().accentHex, 225)
        stroke.strokeWidth = 2.2f
        canvas.drawRoundRect(rect, 16f, 16f, stroke)

        val slotW = badgeW / items.size
        items.forEachIndexed { idx, item ->
            val slotCx = rect.left + slotW * (idx + 0.5f)
            val illSize = min(slotW * 0.76f, badgeH * 0.62f)
            ProductItemIllustrations.drawProduct(
                canvas = canvas,
                item = item,
                cx = slotCx,
                cy = rect.top + badgeH * 0.40f,
                size = illSize,
                tf = tf,
                t = t
            )

            textPaint.typeface = tf
            textPaint.color = Color.WHITE
            val maxW = slotW * 0.90f
            var fs = (badgeH * 0.125f).coerceIn(9f, 13.5f)
            textPaint.textSize = fs
            while (fs > 8.5f && textPaint.measureText(item.nameBn) > maxW) {
                fs -= 0.6f
                textPaint.textSize = fs
            }
            val label = ellipsizeText(item.nameBn, textPaint, maxW)
            canvas.drawText(label, slotCx, rect.bottom - badgeH * 0.10f, textPaint)
        }

        canvas.restore()
    }

    private fun ellipsizeText(text: String, paint: Paint, maxW: Float): String {
        if (paint.measureText(text) <= maxW) return text
        var end = text.length
        while (end > 2 && paint.measureText(text.substring(0, end) + "…") > maxW) {
            end--
        }
        return text.substring(0, end).trimEnd() + "…"
    }

    private fun withAlpha(c: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(c), Color.green(c), Color.blue(c))
}
