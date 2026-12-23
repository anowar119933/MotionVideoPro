package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Master Matcher & Original-Design Template Graphics Renderer for ALL Bangladesh
 * portals, constitutional bodies, ministries, directorates, defense forces,
 * autonomous corporations, state banks, shops, markets, roads/transport, houses, and areas.
 */
object BangladeshOriginalTemplateRenderer {

    private val allTemplates: List<BdTemplateSpec> by lazy {
        BangladeshPortalsAndInstitutionsCatalog.ENTRIES + BangladeshPlacesAndShopsCatalog.ENTRIES
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val path = Path()

    /**
     * Longest-match-first keyword matcher returning the most specific original template.
     */
    fun matchTemplate(text: String): BdTemplateSpec? {
        if (text.isBlank()) return null
        val lower = text.lowercase()
        var best: BdTemplateSpec? = null
        var bestScore = 0
        for (spec in allTemplates) {
            for (kw in spec.keywords) {
                val lk = kw.lowercase()
                if (com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, lk)) {
                    val domainBonus = if (lk.contains(".gov.bd") || lk.contains(".org.bd") || lk.contains(".bd")) 25 else 0
                    val spaceBonus = if (lk.contains(' ')) 14 else 0
                    val score = lk.length * 10 + spaceBonus + domainBonus
                    if (score > bestScore) {
                        bestScore = score
                        best = spec
                    }
                }
            }
        }
        return best
    }

    /**
     * Subtle environmental backdrop tint & horizon silhouette painted behind characters inside [zone].
     */
    fun drawSceneAtmosphere(canvas: Canvas, zone: RectF, spec: BdTemplateSpec, t: Float) {
        if (zone.width() < 80f || zone.height() < 80f) return
        canvas.save()
        canvas.clipRect(zone)
        paint.shader = LinearGradient(
            zone.left, zone.top, zone.left, zone.bottom,
            intArrayOf(
                Color.argb(120, Color.red(spec.primaryHex), Color.green(spec.primaryHex), Color.blue(spec.primaryHex)),
                Color.argb(150, Color.red(spec.secondaryHex), Color.green(spec.secondaryHex), Color.blue(spec.secondaryHex))
            ),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(zone, 16f, 16f, paint)
        paint.shader = null

        // Subtle atmospheric ground band
        paint.color = Color.argb(65, 15, 23, 42)
        canvas.drawRect(zone.left, zone.bottom - zone.height() * 0.14f, zone.right, zone.bottom, paint)

        // Subtle floating accent glow matching the matched template
        val gx = zone.left + zone.width() * (0.28f + 0.04f * sin(t * 1.1f))
        paint.color = Color.argb(38, Color.red(spec.accentHex), Color.green(spec.accentHex), Color.blue(spec.accentHex))
        canvas.drawCircle(gx, zone.top + zone.height() * 0.35f, zone.height() * 0.32f, paint)
        canvas.restore()
    }

    /**
     * Renders the complete animated Original-Design Template Card inside [area].
     */
    fun drawTemplateCard(
        canvas: Canvas,
        area: RectF,
        spec: BdTemplateSpec,
        typeface: Typeface,
        progress: Float,
        t: Float
    ) {
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.28f).coerceIn(0f, 1f))
        val bobY = sin(t * 2.5f) * 3f
        val pad = min(area.width(), area.height()) * 0.03f
        val w = (area.width() - pad * 2f).coerceAtLeast(136f)
        val h = (area.height() - pad * 2f).coerceAtLeast(94f)
        val cx = area.centerX()
        val cy = area.centerY() + bobY
        val card = RectF(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
        val corner = min(h * 0.11f, 16f)

        canvas.save()
        canvas.translate(0f, (1f - enter.coerceAtMost(1f)) * 16f)
        canvas.scale(0.88f + 0.12f * enter, 0.88f + 0.12f * enter, cx, cy)

        // Drop shadow
        paint.shader = null
        paint.color = Color.argb(120, 2, 6, 23)
        rect.set(card.left + 4f, card.top + 8f, card.right + 4f, card.bottom + 10f)
        canvas.drawRoundRect(rect, corner, corner, paint)

        // Clip cleanly inside rounded frame
        canvas.save()
        path.reset()
        path.addRoundRect(card, corner, corner, Path.Direction.CW)
        canvas.clipPath(path)

        // Rich template background
        paint.shader = LinearGradient(
            card.left, card.top, card.right, card.bottom,
            intArrayOf(spec.primaryHex, spec.secondaryHex), null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(card, paint)
        paint.shader = null

        val artTop = card.top + card.height() * 0.22f
        val artBot = card.bottom - card.height() * 0.28f
        val artRect = RectF(card.left + 6f, artTop, card.right - 6f, artBot)

        when (spec.kind) {
            BdTemplateKind.GOVT_PORTAL_BROWSER -> drawPortalTemplate(canvas, card, artRect, spec, typeface, t)
            BdTemplateKind.INSTITUTION_BUILDING -> drawInstitutionTemplate(canvas, artRect, spec, t)
            BdTemplateKind.DEFENSE_FORCE -> drawDefenseForceTemplate(canvas, artRect, spec, t)
            BdTemplateKind.AUTONOMOUS_HQ -> drawAutonomousHqTemplate(canvas, artRect, spec, t)
            BdTemplateKind.BANK_FACADE -> drawBankFacadeTemplate(canvas, artRect, spec, typeface, t)
            BdTemplateKind.SHOP_STOREFRONT -> drawShopStorefrontTemplate(canvas, artRect, spec, typeface, t)
            BdTemplateKind.MARKET_COMPLEX -> drawMarketComplexTemplate(canvas, artRect, spec, t)
            BdTemplateKind.ROAD_TRANSPORT -> drawRoadTransportTemplate(canvas, artRect, spec, t)
            BdTemplateKind.HOUSE_RESIDENCE -> drawHouseTemplate(canvas, artRect, spec, t)
            BdTemplateKind.LOCALITY_LANDSCAPE -> drawLocalityTemplate(canvas, artRect, spec, t)
        }

        // Top Header Band with category badge + subtle waving BD dot indicator
        val hdrH = card.height() * 0.21f
        paint.color = Color.argb(185, 2, 6, 23)
        canvas.drawRect(card.left, card.top, card.right, card.top + hdrH, paint)

        val pillTxt = "${spec.iconGlyph} ${spec.kind.badgeLabelBn}"
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textSize = (card.height() * 0.088f).coerceIn(8.5f, 12.5f)
        paint.textAlign = Paint.Align.LEFT
        paint.color = spec.accentHex
        canvas.drawText(pillTxt, card.left + 10f, card.top + hdrH * 0.68f, paint)

        // Small live pulse status dot top-right
        val pulseR = 4.2f + 1.4f * sin(t * 5.2f)
        paint.color = 0xFF22C55E.toInt()
        canvas.drawCircle(card.right - 14f, card.top + hdrH * 0.50f, pulseR, paint)

        // Bottom Nameplate Band (crisp Bengali title + subtitle/URL)
        val plateH = card.height() * 0.27f
        val plateTop = card.bottom - plateH
        paint.shader = LinearGradient(
            card.left, plateTop, card.right, card.bottom,
            intArrayOf(Color.argb(242, 15, 23, 42), Color.argb(248, 2, 6, 23)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(card.left, plateTop, card.right, card.bottom, paint)
        paint.shader = null
        // Accent rule separating art and nameplate
        paint.color = spec.accentHex
        canvas.drawRect(card.left, plateTop, card.right, plateTop + 2.5f, paint)

        textPaint.typeface = typeface
        textPaint.isFakeBoldText = true
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = Color.WHITE
        textPaint.textSize = (card.height() * 0.118f).coerceIn(10f, 15.5f)
        val maxTextW = (card.width() - 18f).coerceAtLeast(80f)
        val ellTitle = TextUtils.ellipsize(spec.titleBn, textPaint, maxTextW, TextUtils.TruncateAt.END).toString()
        canvas.drawText(ellTitle, card.centerX(), plateTop + plateH * 0.46f, textPaint)

        textPaint.textSize = (card.height() * 0.082f).coerceIn(7.5f, 11f)
        textPaint.color = spec.accentHex
        val ellSub = TextUtils.ellipsize(spec.subtitle, textPaint, maxTextW, TextUtils.TruncateAt.END).toString()
        canvas.drawText(ellSub, card.centerX(), plateTop + plateH * 0.80f, textPaint)

        // Soft diagonal animated gloss sheen
        val sx = card.left + card.width() * (((t * 0.40f) % 1.9f) - 0.45f)
        paint.shader = LinearGradient(
            sx - 28f, card.top, sx + 28f, card.bottom,
            intArrayOf(Color.TRANSPARENT, Color.argb(46, 255, 255, 255), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(card, paint)
        paint.shader = null

        canvas.restore()

        // Crisp outer rim stroke
        stroke.color = spec.accentHex
        stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(card, corner, corner, stroke)
        canvas.restore()
    }

    // =========================================================================
    // 1. GOVT PORTAL LIVE BROWSER UI
    // =========================================================================
    private fun drawPortalTemplate(
        canvas: Canvas, card: RectF, art: RectF, spec: BdTemplateSpec, tf: Typeface, t: Float
    ) {
        val win = RectF(art.left + 4f, art.top + 2f, art.right - 4f, art.bottom - 2f)
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawRoundRect(win, 8f, 8f, paint)

        // URL address bar
        val urlH = win.height() * 0.28f
        val urlRect = RectF(win.left + 6f, win.top + 5f, win.right - 6f, win.top + 5f + urlH)
        paint.color = 0xFFE2E8F0.toInt()
        canvas.drawRoundRect(urlRect, urlH * 0.5f, urlH * 0.5f, paint)

        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.color = 0xFF065F46.toInt()
        paint.textSize = (urlH * 0.56f).coerceIn(7.5f, 10.5f)
        canvas.drawText("🔒 https://${spec.subtitle}", urlRect.left + 8f, urlRect.centerY() + paint.textSize * 0.34f, paint)

        // BD Green/Red mini crest + service action rows
        val bodyTop = urlRect.bottom + 6f
        val rowW = (win.width() - 22f) * 0.48f
        val rowH = (win.bottom - bodyTop - 8f).coerceAtLeast(16f)
        val leftBtn = RectF(win.left + 8f, bodyTop, win.left + 8f + rowW, bodyTop + rowH)
        val rightBtn = RectF(leftBtn.right + 6f, bodyTop, win.right - 8f, bodyTop + rowH)

        paint.color = spec.primaryHex
        canvas.drawRoundRect(leftBtn, 6f, 6f, paint)
        paint.color = spec.accentHex
        canvas.drawRoundRect(rightBtn, 6f, 6f, paint)

        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = (rowH * 0.36f).coerceIn(8f, 11f)
        canvas.drawText("অনলাইন আবেদন", leftBtn.centerX(), leftBtn.centerY() + paint.textSize * 0.32f, paint)
        paint.color = 0xFF0F172A.toInt()
        canvas.drawText("যাচাই / ডাউনলোড", rightBtn.centerX(), rightBtn.centerY() + paint.textSize * 0.32f, paint)

        // Animated gliding cursor
        val cx = leftBtn.centerX() + sin(t * 2.2f) * (win.width() * 0.25f)
        val cy = bodyTop + rowH * 0.65f + cos(t * 3.1f) * 4f
        path.reset()
        path.moveTo(cx, cy)
        path.lineTo(cx + 9f, cy + 12f)
        path.lineTo(cx + 3f, cy + 11f)
        path.lineTo(cx, cy + 15f)
        path.close()
        paint.color = 0xFF0F172A.toInt()
        canvas.drawPath(path, paint)
        stroke.color = Color.WHITE
        stroke.strokeWidth = 1f
        canvas.drawPath(path, stroke)
    }

    // =========================================================================
    // 2. CONSTITUTIONAL, MINISTRY & DIRECTORATE BUILDINGS
    // =========================================================================
    private fun drawInstitutionTemplate(canvas: Canvas, art: RectF, spec: BdTemplateSpec, t: Float) {
        val base = art.bottom - 2f
        val cx = art.centerX()
        val bw = art.width() * 0.72f
        val bh = art.height() * 0.68f

        // Ground lawn strip
        paint.color = 0xFF15803D.toInt()
        canvas.drawRect(art.left, base - 7f, art.right, base + 2f, paint)

        when (spec.visualVariant) {
            "parliament" -> {
                // Iconic Sangsad Bhaban geometric concrete facade with circular/triangular cutouts
                paint.color = 0xFFCBD5E1.toInt()
                canvas.drawRect(cx - bw * 0.5f, base - bh, cx + bw * 0.5f, base - 6f, paint)
                paint.color = 0xFF334155.toInt()
                canvas.drawCircle(cx, base - bh * 0.55f, bh * 0.26f, paint)
                path.reset()
                path.moveTo(cx - bw * 0.34f, base - bh * 0.20f)
                path.lineTo(cx - bw * 0.24f, base - bh * 0.70f)
                path.lineTo(cx - bw * 0.14f, base - bh * 0.20f)
                path.close()
                canvas.drawPath(path, paint)
                path.reset()
                path.moveTo(cx + bw * 0.34f, base - bh * 0.20f)
                path.lineTo(cx + bw * 0.24f, base - bh * 0.70f)
                path.lineTo(cx + bw * 0.14f, base - bh * 0.20f)
                path.close()
                canvas.drawPath(path, paint)
            }
            "hospital" -> {
                paint.color = Color.WHITE
                canvas.drawRoundRect(RectF(cx - bw * 0.44f, base - bh, cx + bw * 0.44f, base - 6f), 5f, 5f, paint)
                // Red/Emerald medical cross
                val cr = bh * 0.24f
                paint.color = 0xFFDC2626.toInt()
                canvas.drawRect(cx - cr * 0.35f, base - bh * 0.78f, cx + cr * 0.35f, base - bh * 0.78f + cr * 2f, paint)
                canvas.drawRect(cx - cr, base - bh * 0.78f + cr * 0.65f, cx + cr, base - bh * 0.78f + cr * 1.35f, paint)
            }
            else -> {
                // Grand classical domed govt secretariat / court / palace
                paint.color = 0xFFF8FAFC.toInt()
                canvas.drawRect(cx - bw * 0.48f, base - bh * 0.72f, cx + bw * 0.48f, base - 6f, paint)
                // Central Dome
                rect.set(cx - bw * 0.22f, base - bh * 1.15f, cx + bw * 0.22f, base - bh * 0.50f)
                paint.color = spec.accentHex
                canvas.drawArc(rect, 180f, 180f, true, paint)
                // Columns
                paint.color = spec.primaryHex
                for (i in 0..4) {
                    val px = cx - bw * 0.36f + i * (bw * 0.18f)
                    canvas.drawRect(px - 3.5f, base - bh * 0.66f, px + 3.5f, base - 6f, paint)
                }
            }
        }
        drawMiniBangladeshFlag(canvas, art.right - 22f, base - bh * 1.05f, 22f, 13f, base - 6f, t)
    }

    // =========================================================================
    // 3. DEFENSE & LAW ENFORCEMENT FORCES
    // =========================================================================
    private fun drawDefenseForceTemplate(canvas: Canvas, art: RectF, spec: BdTemplateSpec, t: Float) {
        val cx = art.centerX()
        val cy = art.centerY()
        val r = min(art.width(), art.height()) * 0.40f

        // Rotating tactical radar / strobe halo
        stroke.color = Color.argb(120, Color.red(spec.accentHex), Color.green(spec.accentHex), Color.blue(spec.accentHex))
        stroke.strokeWidth = 2f
        canvas.drawCircle(cx, cy, r * (1.15f + 0.12f * sin(t * 4f)), stroke)

        if (spec.visualVariant == "fire") {
            val strobe = if (sin(t * 10f) > 0f) 0xFFEF4444.toInt() else 0xFF38BDF8.toInt()
            paint.color = Color.argb(90, Color.red(strobe), Color.green(strobe), Color.blue(strobe))
            canvas.drawCircle(cx, cy, r * 1.45f, paint)
        }

        // Bold Heraldic Emblem Shield
        path.reset()
        path.moveTo(cx, cy - r)
        path.lineTo(cx + r * 0.85f, cy - r * 0.62f)
        path.lineTo(cx + r * 0.72f, cy + r * 0.36f)
        path.lineTo(cx, cy + r)
        path.lineTo(cx - r * 0.72f, cy + r * 0.36f)
        path.lineTo(cx - r * 0.85f, cy - r * 0.62f)
        path.close()
        paint.color = spec.primaryHex
        canvas.drawPath(path, paint)
        stroke.color = spec.accentHex
        stroke.strokeWidth = 3f
        canvas.drawPath(path, stroke)

        // Inner Gold Star / Chevron Emblem
        paint.color = spec.accentHex
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = r * 0.92f
        canvas.drawText(spec.iconGlyph, cx, cy + r * 0.32f, paint)
    }

    // =========================================================================
    // 4. AUTONOMOUS BODIES, UTILITIES, RAIL, TELECOM
    // =========================================================================
    private fun drawAutonomousHqTemplate(canvas: Canvas, art: RectF, spec: BdTemplateSpec, t: Float) {
        val cx = art.centerX()
        val base = art.bottom - 2f
        val tw = art.width() * 0.28f
        val th = art.height() * 0.86f

        // Twin modern glass towers
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRect(cx - tw * 1.1f, base - th * 0.78f, cx - tw * 0.25f, base, paint)
        paint.color = 0xFF1E3A8A.toInt()
        canvas.drawRect(cx - tw * 0.15f, base - th, cx + tw * 0.90f, base, paint)

        // Glowing glass office windows
        paint.color = Color.argb(180, 253, 224, 71)
        for (r in 0..3) {
            for (c in 0..2) {
                val wx = cx - tw * 0.05f + c * (tw * 0.30f)
                val wy = base - th + 8f + r * (th * 0.18f)
                canvas.drawRect(wx, wy, wx + tw * 0.18f, wy + th * 0.10f, paint)
            }
        }

        if (spec.visualVariant == "telecom") {
            stroke.color = spec.accentHex
            stroke.strokeWidth = 2f
            for (i in 1..3) {
                val rr = (i * 10f) + ((t * 18f) % 10f)
                canvas.drawArc(RectF(cx - rr, base - th - rr, cx + rr, base - th + rr), 210f, 120f, false, stroke)
            }
        }
        if (spec.visualVariant == "rail") {
            val trainX = art.left + ((t * 36f) % (art.width() + 40f)) - 20f
            paint.color = spec.accentHex
            canvas.drawRoundRect(RectF(trainX, base - 14f, trainX + 36f, base - 2f), 4f, 4f, paint)
        }
    }

    // =========================================================================
    // 5. STATE-OWNED BANKS
    // =========================================================================
    private fun drawBankFacadeTemplate(canvas: Canvas, art: RectF, spec: BdTemplateSpec, tf: Typeface, t: Float) {
        val cx = art.centerX()
        val base = art.bottom - 2f
        val bw = art.width() * 0.68f
        val bh = art.height() * 0.78f

        // Triangular Classical Pediment Roof
        path.reset()
        path.moveTo(cx - bw * 0.54f, base - bh * 0.68f)
        path.lineTo(cx, base - bh * 1.05f)
        path.lineTo(cx + bw * 0.54f, base - bh * 0.68f)
        path.close()
        paint.color = spec.accentHex
        canvas.drawPath(path, paint)

        // Marble Building Body + 4 Classical Columns
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawRect(cx - bw * 0.46f, base - bh * 0.68f, cx + bw * 0.46f, base - 6f, paint)
        paint.color = spec.primaryHex
        for (i in 0..3) {
            val colX = cx - bw * 0.34f + i * (bw * 0.226f)
            canvas.drawRect(colX - 4f, base - bh * 0.64f, colX + 4f, base - 6f, paint)
        }
        // Rotating gold Taka coin emblem
        val coinSx = 0.60f + 0.40f * abs(cos(t * 2.5f))
        canvas.save()
        canvas.translate(cx, base - bh * 0.80f)
        canvas.scale(coinSx, 1f)
        paint.color = 0xFFFACC15.toInt()
        canvas.drawCircle(0f, 0f, 10f, paint)
        paint.typeface = tf
        paint.color = 0xFF78350F.toInt()
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 12f
        canvas.drawText("৳", 0f, 4f, paint)
        canvas.restore()
    }

    // =========================================================================
    // 6. SHOPS & STOREFRONTS
    // =========================================================================
    private fun drawShopStorefrontTemplate(canvas: Canvas, art: RectF, spec: BdTemplateSpec, tf: Typeface, t: Float) {
        val left = art.left + art.width() * 0.12f
        val right = art.right - art.width() * 0.12f
        val base = art.bottom - 2f
        val roofY = art.top + 8f
        val awnH = art.height() * 0.22f

        // Warm lit shop interior
        paint.color = 0xFFFEF3C7.toInt()
        canvas.drawRect(left + 6f, roofY + awnH, right - 6f, base, paint)

        // Category icon & goods showcase inside display window
        val winRect = RectF(left + 12f, roofY + awnH + 6f, right - 12f, base - 8f)
        paint.color = Color.argb(65, Color.red(spec.primaryHex), Color.green(spec.primaryHex), Color.blue(spec.primaryHex))
        canvas.drawRoundRect(winRect, 6f, 6f, paint)

        val bob = sin(t * 3.5f) * 2f
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = (winRect.height() * 0.56f).coerceIn(18f, 34f)
        canvas.drawText(spec.iconGlyph, winRect.centerX(), winRect.centerY() + paint.textSize * 0.34f + bob, paint)

        // Striped Awning
        val stripes = 7
        val sw = (right - left) / stripes
        for (i in 0 until stripes) {
            paint.color = if (i % 2 == 0) spec.primaryHex else spec.accentHex
            canvas.drawRect(left + i * sw, roofY, left + (i + 1) * sw, roofY + awnH, paint)
        }
        // Scalloped edge
        for (i in 0 until stripes) {
            paint.color = if (i % 2 == 0) spec.primaryHex else spec.accentHex
            canvas.drawCircle(left + (i + 0.5f) * sw, roofY + awnH, sw * 0.48f, paint)
        }
    }

    // =========================================================================
    // 7. MARKETS, SHOPPING MALLS & HATS
    // =========================================================================
    private fun drawMarketComplexTemplate(canvas: Canvas, art: RectF, spec: BdTemplateSpec, t: Float) {
        val base = art.bottom - 2f
        val left = art.left + 14f
        val right = art.right - 14f
        if (spec.visualVariant == "mall" || spec.visualVariant == "supermarket" || spec.visualVariant == "warehouse") {
            paint.color = 0xFF0F172A.toInt()
            canvas.drawRoundRect(RectF(left, art.top + 6f, right, base), 6f, 6f, paint)
            for (r in 0..2) {
                for (c in 0..4) {
                    val lit = ((r + c + (t * 2f).toInt()) % 3 != 0)
                    paint.color = if (lit) spec.accentHex else 0xFF334155.toInt()
                    val x = left + 10f + c * ((right - left - 20f) / 5f)
                    val y = art.top + 14f + r * 14f
                    canvas.drawRect(x, y, x + 16f, y + 8f, paint)
                }
            }
        } else {
            // Bustling haat/arot/cattle market stalls with festive hanging lights
            val stalls = 3
            val sw = (right - left - 12f) / stalls
            for (i in 0 until stalls) {
                val sx = left + i * (sw + 6f)
                paint.color = if (i % 2 == 0) spec.primaryHex else spec.accentHex
                path.reset()
                path.moveTo(sx, art.top + 22f)
                path.lineTo(sx + sw * 0.5f, art.top + 8f)
                path.lineTo(sx + sw, art.top + 22f)
                path.close()
                canvas.drawPath(path, paint)
                paint.color = 0xFFFEF3C7.toInt()
                canvas.drawRect(sx + 4f, art.top + 22f, sx + sw - 4f, base, paint)
            }
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 24f
            canvas.drawText(spec.iconGlyph, art.centerX(), base - 10f, paint)
        }
    }

    // =========================================================================
    // 8. ROADS, FLYOVERS, BRIDGES, STATIONS & GHATS
    // =========================================================================
    private fun drawRoadTransportTemplate(canvas: Canvas, art: RectF, spec: BdTemplateSpec, t: Float) {
        val base = art.bottom
        val cx = art.centerX()

        // Perspective receding asphalt road
        path.reset()
        path.moveTo(cx - art.width() * 0.14f, art.top + 8f)
        path.lineTo(cx + art.width() * 0.14f, art.top + 8f)
        path.lineTo(art.right - 8f, base)
        path.lineTo(art.left + 8f, base)
        path.close()
        paint.color = 0xFF334155.toInt()
        canvas.drawPath(path, paint)

        // Animated scrolling road center dashes
        stroke.color = 0xFFFACC15.toInt()
        stroke.strokeWidth = 3f
        stroke.pathEffect = DashPathEffect(floatArrayOf(10f, 8f), -(t * 36f) % 18f)
        canvas.drawLine(cx, art.top + 10f, cx, base, stroke)
        stroke.pathEffect = null

        if (spec.visualVariant == "bridge" || spec.visualVariant == "flyover") {
            stroke.color = Color.WHITE
            stroke.strokeWidth = 3.5f
            rect.set(art.left + 16f, art.top + 8f, art.right - 16f, base - 6f)
            canvas.drawArc(rect, 180f, 180f, false, stroke)
        }
        // Moving icon vehicle sliding smoothly along the corridor
        val moveX = art.left + 20f + ((t * 42f) % (art.width() - 40f).coerceAtLeast(20f))
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = (art.height() * 0.44f).coerceIn(20f, 34f)
        canvas.drawText(spec.iconGlyph, moveX, art.centerY() + 8f, paint)
    }

    // =========================================================================
    // 9. HOUSES, RURAL HUTS, APARTMENTS & VILLAS
    // =========================================================================
    private fun drawHouseTemplate(canvas: Canvas, art: RectF, spec: BdTemplateSpec, t: Float) {
        val cx = art.centerX()
        val base = art.bottom - 2f
        paint.color = 0xFF15803D.toInt()
        canvas.drawRect(art.left, base - 7f, art.right, base + 2f, paint)

        when (spec.visualVariant) {
            "apartment", "hostel" -> {
                val bw = art.width() * 0.42f
                val bh = art.height() * 0.86f
                paint.color = 0xFFE2E8F0.toInt()
                canvas.drawRect(cx - bw * 0.5f, base - bh, cx + bw * 0.5f, base - 5f, paint)
                for (r in 0..3) {
                    for (c in 0..2) {
                        paint.color = if ((r + c) % 2 == 0) 0xFF38BDF8.toInt() else 0xFFFDE047.toInt()
                        val wx = cx - bw * 0.36f + c * (bw * 0.28f)
                        val wy = base - bh + 8f + r * (bh * 0.20f)
                        canvas.drawRect(wx, wy, wx + bw * 0.16f, wy + bh * 0.11f, paint)
                    }
                }
            }
            else -> {
                // Rural dochala/chouchala hut, tinshed, or duplex villa
                val bw = art.width() * 0.50f
                val bh = art.height() * 0.54f
                paint.color = if (spec.visualVariant == "duplex") 0xFFFFFBEB.toInt() else 0xFFFDE68A.toInt()
                canvas.drawRect(cx - bw * 0.42f, base - bh, cx + bw * 0.42f, base - 5f, paint)
                // Sloped Roof
                path.reset()
                path.moveTo(cx - bw * 0.56f, base - bh + 2f)
                path.lineTo(cx, base - bh - art.height() * 0.34f)
                path.lineTo(cx + bw * 0.56f, base - bh + 2f)
                path.close()
                paint.color = if (spec.visualVariant == "tinshed") 0xFF0369A1.toInt() else 0xFFB91C1C.toInt()
                canvas.drawPath(path, paint)
                // Door
                paint.color = 0xFF78350F.toInt()
                canvas.drawRect(cx - 8f, base - bh * 0.62f, cx + 8f, base - 5f, paint)
                // Swaying tree beside home
                val sway = sin(t * 2.2f) * 2.5f
                paint.color = 0xFF78350F.toInt()
                canvas.drawRect(art.right - 28f, base - 26f, art.right - 22f, base - 5f, paint)
                paint.color = 0xFF22C55E.toInt()
                canvas.drawCircle(art.right - 25f + sway, base - 30f, 13f, paint)
            }
        }
    }

    // =========================================================================
    // 10. AREAS, LOCALITIES, HILLS, HAOR, ISLANDS & SKYLINE
    // =========================================================================
    private fun drawLocalityTemplate(canvas: Canvas, art: RectF, spec: BdTemplateSpec, t: Float) {
        val base = art.bottom - 2f
        val cx = art.centerX()

        when (spec.visualVariant) {
            "hill" -> {
                paint.color = 0xFF065F46.toInt()
                path.reset(); path.moveTo(art.left, base); path.lineTo(cx - 24f, art.top + 8f); path.lineTo(cx + 38f, base); path.close(); canvas.drawPath(path, paint)
                paint.color = 0xFF15803D.toInt()
                path.reset(); path.moveTo(cx - 18f, base); path.lineTo(cx + 42f, art.top + 16f); path.lineTo(art.right, base); path.close(); canvas.drawPath(path, paint)
            }
            "haor", "island", "tourist" -> {
                // Shimmering water horizon & gentle bobbing boat
                paint.color = 0xFF0284C7.toInt()
                canvas.drawRect(art.left, art.centerY(), art.right, base + 2f, paint)
                paint.color = 0xFFFDE047.toInt()
                canvas.drawCircle(art.right - 34f, art.top + 22f, 12f, paint)
                val bx = cx + sin(t * 1.4f) * 18f
                paint.color = 0xFF78350F.toInt()
                canvas.drawArc(RectF(bx - 22f, art.centerY() - 2f, bx + 22f, art.centerY() + 18f), 0f, 180f, true, paint)
            }
            "industrial" -> {
                paint.color = 0xFF334155.toInt()
                canvas.drawRect(cx - 48f, art.centerY() - 6f, cx + 48f, base, paint)
                canvas.drawRect(cx + 22f, art.top + 10f, cx + 34f, art.centerY(), paint)
                val smokeR = 6f + ((t * 10f) % 8f)
                paint.color = Color.argb(120, 226, 232, 240)
                canvas.drawCircle(cx + 28f, art.top + 6f - (t * 8f) % 10f, smokeR, paint)
            }
            else -> {
                // Layered green village / residential / commercial skyline + location pin
                paint.color = 0xFF15803D.toInt()
                canvas.drawRect(art.left, base - 14f, art.right, base + 2f, paint)
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = (art.height() * 0.56f).coerceIn(22f, 38f)
                canvas.drawText(spec.iconGlyph, cx, art.centerY() + 10f + sin(t * 3f) * 2.5f, paint)
            }
        }
    }

    private fun drawMiniBangladeshFlag(
        canvas: Canvas, x: Float, y: Float, fw: Float, fh: Float, poleBottom: Float, t: Float
    ) {
        stroke.color = 0xFFCBD5E1.toInt()
        stroke.strokeWidth = 2f
        canvas.drawLine(x, y, x, poleBottom, stroke)
        val wave = sin(t * 4.5f) * 2f
        path.reset()
        path.moveTo(x, y)
        path.quadTo(x + fw * 0.5f, y - wave, x + fw, y + wave * 0.5f)
        path.lineTo(x + fw, y + fh + wave * 0.5f)
        path.quadTo(x + fw * 0.5f, y + fh - wave, x, y + fh)
        path.close()
        paint.color = 0xFF006A4E.toInt()
        canvas.drawPath(path, paint)
        paint.color = 0xFFF42A41.toInt()
        canvas.drawCircle(x + fw * 0.45f, y + fh * 0.5f, fh * 0.28f, paint)
    }
}
