package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.BengaliKeywordMatcher
import com.example.data.ProductCatalog.ProductItem
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Centered Zoom Spotlight Card Box renderer for:
 * 1) Spoken Grocery & Homemade Products (BIG, centered, zoomed-in hero card)
 * 2) Product Packaging mentions (extra zoom-in, animated gold focus brackets [ ], packaging pill)
 * 3) Spoken AI Tools, Company Names & Brand Logos (real vector logos zoomed in centered slide card)
 *
 * Strictly zero fake logos: a brand/AI/company logo only appears when explicitly mentioned in text or tagged.
 */
object HeroSpotlightCardRenderer {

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
    private val innerRect = RectF()

    data class HeroLogoEntry(
        val key: String,
        val displayName: String,
        val resolved: ResolvedIcon,
        val categoryLabelBn: String,
        val accentHex: Int
    )

    private val PACKAGING_KEYWORDS_BN = listOf(
        "প্যাকেজিং", "প্যাকেজ", "প্যাকেট", "প্যাকেটজাত", "মোড়ক", "মোড়ক", "মোড়কজাত", "মোড়কজাত",
        "বোতল", "বোতলজাত", "কৌটা", "কৌটো", "জার", "বক্স", "কার্টন", "লেবেল", "লেবেলিং",
        "সিল", "র‍্যাপার", "র্যাপার", "পাউচ", "টিন", "ডিবা", "ডিব্বা", "ব্যাগ", "কভার",
        "বাইরের ডিজাইন", "প্রোডাক্ট ডিজাইন", "বক্স ডিজাইন"
    )

    private val PACKAGING_KEYWORDS_EN = listOf(
        "packaging", "package", "packaged", "pack", "packet", "bottle", "bottled",
        "jar", "box", "carton", "label", "labelling", "labeling", "wrapper", "pouch",
        "tin", "container", "seal", "sealed", "unboxing"
    )

    private val AI_TOOL_KEYS = setOf(
        "chatgpt", "gemini", "claude", "perplexity", "midjourney", "elevenlabs",
        "gamma", "lovable", "turboscribe", "gemini_notebook", "canva", "photopea",
        "capcut", "figma", "notion", "premiere", "davinci", "github"
    )

    private val BRAND_ACCENT_COLORS = mapOf(
        "chatgpt" to 0xFF10A37F.toInt(),
        "gemini" to 0xFF4285F4.toInt(),
        "claude" to 0xFFD97757.toInt(),
        "perplexity" to 0xFF20B2AA.toInt(),
        "midjourney" to 0xFF818CF8.toInt(),
        "elevenlabs" to 0xFFE2E8F0.toInt(),
        "gamma" to 0xFF7C3AED.toInt(),
        "lovable" to 0xFFEC4899.toInt(),
        "turboscribe" to 0xFF38BDF8.toInt(),
        "gemini_notebook" to 0xFF34D399.toInt(),
        "canva" to 0xFF00C4CC.toInt(),
        "photopea" to 0xFF18A497.toInt(),
        "capcut" to 0xFF38BDF8.toInt(),
        "figma" to 0xFFF24E1E.toInt(),
        "notion" to 0xFFE2E8F0.toInt(),
        "youtube" to 0xFFFF0000.toInt(),
        "facebook" to 0xFF1877F2.toInt(),
        "instagram" to 0xFFE1306C.toInt(),
        "tiktok" to 0xFF00F2EA.toInt(),
        "whatsapp" to 0xFF25D366.toInt(),
        "telegram" to 0xFF0088CC.toInt(),
        "linkedin" to 0xFF0A66C2.toInt(),
        "google" to 0xFF4285F4.toInt(),
        "google_maps" to 0xFF34A853.toInt(),
        "gmail" to 0xFFEA4335.toInt(),
        "playstore" to 0xFF00D2FF.toInt(),
        "bkash" to 0xFFE2136E.toInt(),
        "nagad" to 0xFFF7941D.toInt(),
        "rocket" to 0xFF8C3494.toInt(),
        "upay" to 0xFFFBBF24.toInt(),
        "daraz" to 0xFFF85606.toInt(),
        "amazon" to 0xFFFF9900.toInt(),
        "shopify" to 0xFF96BF48.toInt(),
        "wordpress" to 0xFF21759B.toInt(),
        "fiverr" to 0xFF1DBF73.toInt(),
        "upwork" to 0xFF14A800.toInt(),
        "excel" to 0xFF217346.toInt(),
        "paypal" to 0xFF0070BA.toInt(),
        "visa" to 0xFF1A1F71.toInt(),
        "mastercard" to 0xFFEB001B.toInt()
    )

    private val EXTRA_COMPANY_ALIASES: List<Triple<String, String, List<String>>> = listOf(
        Triple("meta", "Meta", listOf("meta", "মেটা")),
        Triple("microsoft", "Microsoft", listOf("microsoft", "মাইক্রোসফট")),
        Triple("apple", "Apple", listOf("apple", "অ্যাপল")),
        Triple("tesla", "Tesla", listOf("tesla", "টেসলা")),
        Triple("samsung", "Samsung", listOf("samsung", "স্যামসাং"))
    )

    /**
     * Detects whether the spoken script talks about product packaging/bottle/box/label/pack.
     */
    fun hasPackagingKeyword(text: String): Boolean {
        if (text.isBlank()) return false
        val lower = text.lowercase()
            .replace("\u200C", "")
            .replace("\u200D", "")
            .replace("ড়", "ড়")
            .replace("ঢ়", "ঢ়")
            .replace("য়", "য়")
        if (PACKAGING_KEYWORDS_BN.any { kw ->
                if (kw.contains(" ")) lower.contains(kw)
                else BengaliKeywordMatcher.containsSmartWord(lower, kw)
            }
        ) return true
        return PACKAGING_KEYWORDS_EN.any { kw ->
            Regex("""(?<![a-z0-9])${Regex.escape(kw)}(?![a-z0-9])""").containsMatchIn(lower)
        }
    }

    /**
     * Collects all explicitly spoken AI tools, company names, and brand logos in a slide.
     * Never returns random/unrelated logos.
     */
    fun detectHeroLogos(
        text: String,
        explicitIconHint: String = "",
        maxResults: Int = 3
    ): List<HeroLogoEntry> {
        if (text.isBlank() && explicitIconHint.isBlank()) return emptyList()
        val results = LinkedHashMap<String, HeroLogoEntry>()

        fun addEntry(resolved: ResolvedIcon, customColor: Int? = null) {
            if (!resolved.isExplicitBrand) return
            val key = resolved.key.lowercase()
            if (results.containsKey(key) || results.size >= maxResults) return
            val isAiTool = key in AI_TOOL_KEYS || resolved.kind == ResolvedIconKind.OBSIDIAN_TOOL
            val categoryLabel = when {
                isAiTool -> "এআই টুল ও লোগো"
                resolved.kind == ResolvedIconKind.PAYMENT_BRAND -> "পেমেন্ট ও ব্যাংক লোগো"
                resolved.kind == ResolvedIconKind.SOCIAL_PLATFORM -> "সোশ্যাল ও কোম্পানি লোগো"
                else -> "কোম্পানি ও ব্র্যান্ড লোগো"
            }
            val accent = customColor
                ?: BRAND_ACCENT_COLORS[key]
                ?: if (isAiTool) 0xFF38BDF8.toInt() else 0xFFFBBF24.toInt()
            results[key] = HeroLogoEntry(
                key = resolved.key,
                displayName = resolved.displayName,
                resolved = resolved,
                categoryLabelBn = categoryLabel,
                accentHex = accent
            )
        }

        // 1. Strict brand check (handles explicit tags + exact phonetic Bengali spellings)
        ExactLogoResolver.matchStrictBrandOnly(text, explicitIconHint)?.let {
            addEntry(it)
        }

        // 2. Scan for multiple brands/apps/companies mentioned in the same sentence
        val multi = BengaliGraphemeHelper.detectAllBrands(text, maxCount = 6)
        multi.forEach { m ->
            if (results.size >= maxResults) return@forEach
            val resolved = ExactLogoResolver.matchStrictBrandOnly(m.displayName, m.key)
            if (resolved != null) {
                addEntry(resolved, m.brandColorHex)
            }
        }

        // 3. Check explicit company names that might not be in multi-brand list
        val lower = text.lowercase()
        EXTRA_COMPANY_ALIASES.forEach { (key, display, aliases) ->
            if (results.size >= maxResults || results.containsKey(key)) return@forEach
            val hit = aliases.any { alias ->
                val isAscii = alias.all { it.code < 128 }
                if (isAscii) {
                    Regex("""(?<![a-z0-9])${Regex.escape(alias)}(?![a-z0-9])""").containsMatchIn(lower)
                } else {
                    BengaliKeywordMatcher.containsSmartWord(lower, alias)
                }
            }
            if (hit) {
                val res = ExactLogoResolver.matchStrictBrandOnly(display, key)
                    ?: ResolvedIcon(ResolvedIconKind.EXTRA_BRAND, key, display, true)
                addEntry(res, 0xFF60A5FA.toInt())
            }
        }

        return results.values.toList()
    }

    /**
     * Draws a LARGE centered zoomed-in spotlight card box highlighting 1–3 spoken products.
     * When [isPackagingZoom] is true, zooms in extra large with animated golden zoom brackets
     * and a dedicated "প্যাকেজিং জুম হাইলাইট" badge.
     */
    fun drawCenteredProductZoomCard(
        canvas: Canvas,
        w: Float,
        h: Float,
        isPortrait: Boolean,
        products: List<ProductItem>,
        isPackagingZoom: Boolean,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        if (products.isEmpty()) return
        val items = products.take(3)
        val primary = items.first()
        val accentHex = if (isPackagingZoom) 0xFFFBBF24.toInt() else primary.accentHex

        // Soft spotlight dim so the centered product card pops dramatically above any scene
        drawSpotlightScrim(canvas, w, h, accentHex, progress)

        // Compute centered safe card bounds (leaves top title margin and bottom outro CTA margin clean)
        val cardW = if (isPortrait) {
            (w * (if (items.size == 1) 0.80f else 0.90f)).coerceIn(280f, 920f)
        } else {
            (w * (if (items.size == 1) 0.50f else 0.68f)).coerceIn(360f, 980f)
        }
        val cardH = if (isPortrait) {
            (h * (if (isPackagingZoom) 0.42f else 0.37f)).coerceIn(260f, 620f)
        } else {
            (h * (if (isPackagingZoom) 0.56f else 0.50f)).coerceIn(240f, 520f)
        }
        val cx = w * 0.5f
        val cy = if (isPortrait) h * 0.45f else h * 0.46f

        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.24f).coerceIn(0f, 1f))
        val kenBurns = if (isPackagingZoom) {
            1.04f + 0.10f * progress + 0.015f * sin(t * 2.8f)
        } else {
            1.00f + 0.07f * progress + 0.012f * sin(t * 2.6f)
        }
        val outerScale = (0.76f + 0.24f * enter) * kenBurns
        val outerRect = RectF(cx - cardW * 0.5f, cy - cardH * 0.5f, cx + cardW * 0.5f, cy + cardH * 0.5f)
        val cr = (min(cardW, cardH) * 0.085f).coerceIn(20f, 38f)

        canvas.save()
        canvas.scale(outerScale, outerScale, cx, cy)

        // Elevated card container + rotating spotlight rays
        drawCardShell(canvas, outerRect, cr, accentHex, primary.primaryHex, t, beat, isPackagingZoom)

        // Top highlight pill
        val pillLabel = when {
            isPackagingZoom -> "প্যাকেজিং জুম হাইলাইট"
            items.all { it.group == com.example.data.ProductCatalog.ProductGroup.HOMEMADE } ->
                "হোমমেড পণ্য • ${primary.subCategory.shortBn}"
            else -> "${primary.group.labelBn} • ${primary.subCategory.shortBn}"
        }
        val pillH = (cardH * 0.115f).coerceIn(24f, 40f)
        val pillTop = outerRect.top + (cardH * 0.048f).coerceIn(10f, 20f)
        drawTopPill(canvas, cx, pillTop, pillH, cardW * 0.86f, pillLabel, accentHex, tf, isPackagingZoom)

        // Product artwork slots (1 huge OR 2–3 side-by-side large)
        val contentTop = pillTop + pillH + (cardH * 0.04f).coerceIn(8f, 16f)
        val contentBottom = outerRect.bottom - (cardH * 0.045f).coerceIn(10f, 18f)
        val availH = (contentBottom - contentTop).coerceAtLeast(80f)
        val gap = (cardW * 0.032f).coerceIn(8f, 20f)
        val slotW = ((cardW * 0.90f - gap * (items.size - 1)) / items.size).coerceAtLeast(70f)
        val totalSlotW = slotW * items.size + gap * (items.size - 1)
        val startX = cx - totalSlotW * 0.5f

        items.forEachIndexed { idx, item ->
            val slotLeft = startX + idx * (slotW + gap)
            innerRect.set(slotLeft, contentTop, slotLeft + slotW, contentBottom)

            val slotEnter = DynamicMotionWidgets.easeOutBack(((progress - idx * 0.06f) / 0.25f).coerceIn(0f, 1f))
            val itemZoom = if (isPackagingZoom) 1.08f + 0.06f * sin(t * 2.5f + idx) else 1.0f + 0.03f * sin(t * 2.5f + idx)

            canvas.save()
            canvas.scale(
                (0.75f + 0.25f * slotEnter) * (if (items.size == 1) 1f else 0.98f),
                (0.75f + 0.25f * slotEnter) * (if (items.size == 1) 1f else 0.98f),
                innerRect.centerX(),
                innerRect.centerY()
            )

            if (items.size > 1) {
                // Soft inner glass tile for multi-product side-by-side highlight
                fill.shader = null
                fill.color = Color.argb(148, 15, 23, 42)
                val icr = (min(slotW, availH) * 0.10f).coerceIn(14f, 24f)
                canvas.drawRoundRect(innerRect, icr, icr, fill)
                stroke.color = withAlpha(item.accentHex, 185)
                stroke.strokeWidth = 2.2f
                canvas.drawRoundRect(innerRect, icr, icr, stroke)
            }

            val nameAreaH = (availH * 0.22f).coerceIn(30f, 54f)
            val illAreaH = (availH - nameAreaH).coerceAtLeast(50f)
            val illBaseSize = min(slotW * 0.80f, illAreaH * 0.92f) * itemZoom
            val illCy = innerRect.top + illAreaH * 0.52f + sin(t * 3.0f + idx * 0.9f) * 4f

            // Glow halo behind product illustration
            fill.shader = RadialGradient(
                innerRect.centerX(), illCy, illBaseSize * 0.62f,
                intArrayOf(withAlpha(item.accentHex, 115), Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(innerRect.centerX(), illCy, illBaseSize * 0.62f, fill)
            fill.shader = null

            ProductItemIllustrations.drawProduct(
                canvas = canvas,
                item = item,
                cx = innerRect.centerX(),
                cy = illCy,
                size = illBaseSize,
                tf = tf,
                t = t
            )

            // Extra focus zoom brackets around the product when packaging is mentioned
            if (isPackagingZoom) {
                drawZoomFocusBrackets(
                    canvas = canvas,
                    cx = innerRect.centerX(),
                    cy = illCy,
                    halfW = illBaseSize * 0.50f,
                    halfH = illBaseSize * 0.46f,
                    color = 0xFFFFE600.toInt(),
                    t = t
                )
            }

            // Monogram logo badge pinned cleanly at top-right of the artwork
            val badgeSize = (min(slotW, availH) * 0.17f).coerceIn(24f, 44f)
            ProductItemIllustrations.drawProductLogoBadge(
                canvas = canvas,
                item = item,
                cx = innerRect.centerX() + illBaseSize * 0.36f,
                cy = illCy - illBaseSize * 0.34f,
                r = badgeSize * 0.5f,
                tf = tf
            )

            // Bold Bengali product title
            val nameY = innerRect.bottom - nameAreaH * 0.34f
            drawFitLabel(
                canvas = canvas,
                text = item.nameBn,
                cx = innerRect.centerX(),
                baselineY = nameY,
                maxW = slotW * 0.92f,
                baseSize = (nameAreaH * (if (items.size == 1) 0.58f else 0.48f)).coerceIn(14f, 34f),
                color = Color.WHITE,
                tf = tf
            )

            if (isPackagingZoom && items.size == 1) {
                drawFitLabel(
                    canvas = canvas,
                    text = "জুম প্যাক ও লেবেল ভিউ",
                    cx = innerRect.centerX(),
                    baselineY = nameY + nameAreaH * 0.40f,
                    maxW = slotW * 0.86f,
                    baseSize = (nameAreaH * 0.30f).coerceIn(11f, 18f),
                    color = 0xFFFDE68A.toInt(),
                    tf = tf
                )
            }

            canvas.restore()
        }

        // Outer golden corner sparkles on packaging zoom
        if (isPackagingZoom) {
            drawCornerSparkles(canvas, outerRect, 0xFFFFE600.toInt(), t)
        }

        canvas.restore()
    }

    /**
     * Draws a LARGE centered zoomed-in spotlight card box showcasing 1–3 spoken
     * AI tools, company names, or real brand logos.
     */
    fun drawCenteredLogoZoomCard(
        canvas: Canvas,
        w: Float,
        h: Float,
        isPortrait: Boolean,
        logos: List<HeroLogoEntry>,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        if (logos.isEmpty()) return
        val items = logos.take(3)
        val primary = items.first()

        drawSpotlightScrim(canvas, w, h, primary.accentHex, progress)

        val cardW = if (isPortrait) {
            (w * (if (items.size == 1) 0.78f else 0.90f)).coerceIn(270f, 900f)
        } else {
            (w * (if (items.size == 1) 0.48f else 0.66f)).coerceIn(350f, 960f)
        }
        val cardH = if (isPortrait) {
            (h * 0.36f).coerceIn(250f, 560f)
        } else {
            (h * 0.50f).coerceIn(240f, 500f)
        }
        val cx = w * 0.5f
        val cy = if (isPortrait) h * 0.45f else h * 0.46f

        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.22f).coerceIn(0f, 1f))
        val zoomPulse = 1.02f + 0.08f * progress + 0.014f * sin(t * 2.9f)
        val outerScale = (0.74f + 0.26f * enter) * zoomPulse
        val outerRect = RectF(cx - cardW * 0.5f, cy - cardH * 0.5f, cx + cardW * 0.5f, cy + cardH * 0.5f)
        val cr = (min(cardW, cardH) * 0.09f).coerceIn(20f, 38f)

        canvas.save()
        canvas.scale(outerScale, outerScale, cx, cy)

        drawCardShell(canvas, outerRect, cr, primary.accentHex, 0xFF0F172A.toInt(), t, beat, false)

        val pillH = (cardH * 0.115f).coerceIn(24f, 40f)
        val pillTop = outerRect.top + (cardH * 0.05f).coerceIn(10f, 20f)
        drawTopPill(canvas, cx, pillTop, pillH, cardW * 0.86f, primary.categoryLabelBn, primary.accentHex, tf, false)

        val contentTop = pillTop + pillH + (cardH * 0.045f).coerceIn(8f, 18f)
        val contentBottom = outerRect.bottom - (cardH * 0.05f).coerceIn(10f, 18f)
        val availH = (contentBottom - contentTop).coerceAtLeast(80f)
        val gap = (cardW * 0.035f).coerceIn(8f, 22f)
        val slotW = ((cardW * 0.90f - gap * (items.size - 1)) / items.size).coerceAtLeast(70f)
        val totalSlotW = slotW * items.size + gap * (items.size - 1)
        val startX = cx - totalSlotW * 0.5f

        items.forEachIndexed { idx, logo ->
            val slotLeft = startX + idx * (slotW + gap)
            innerRect.set(slotLeft, contentTop, slotLeft + slotW, contentBottom)

            val slotEnter = DynamicMotionWidgets.easeOutBack(((progress - idx * 0.06f) / 0.25f).coerceIn(0f, 1f))
            canvas.save()
            canvas.scale(
                0.76f + 0.24f * slotEnter,
                0.76f + 0.24f * slotEnter,
                innerRect.centerX(),
                innerRect.centerY()
            )

            if (items.size > 1) {
                fill.shader = null
                fill.color = Color.argb(146, 15, 23, 42)
                val icr = (min(slotW, availH) * 0.11f).coerceIn(14f, 24f)
                canvas.drawRoundRect(innerRect, icr, icr, fill)
                stroke.color = withAlpha(logo.accentHex, 195)
                stroke.strokeWidth = 2.2f
                canvas.drawRoundRect(innerRect, icr, icr, stroke)
            }

            val nameAreaH = (availH * 0.24f).coerceIn(30f, 52f)
            val iconAreaH = (availH - nameAreaH).coerceAtLeast(50f)
            val iconSize = min(slotW * 0.72f, iconAreaH * 0.86f)
            val iconCy = innerRect.top + iconAreaH * 0.50f + sin(t * 2.7f + idx * 0.8f) * 3.5f

            // Glowing rotating neon ring around logo icon
            val ringR = iconSize * 0.56f
            fill.shader = RadialGradient(
                innerRect.centerX(), iconCy, ringR * 1.18f,
                intArrayOf(withAlpha(logo.accentHex, 118), Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(innerRect.centerX(), iconCy, ringR * 1.18f, fill)
            fill.shader = null

            stroke.color = withAlpha(logo.accentHex, 210)
            stroke.strokeWidth = (iconSize * 0.032f).coerceIn(2.5f, 5.5f)
            val arcRect = RectF(
                innerRect.centerX() - ringR,
                iconCy - ringR,
                innerRect.centerX() + ringR,
                iconCy + ringR
            )
            canvas.drawArc(arcRect, (t * 60f + idx * 90f) % 360f, 250f, false, stroke)

            ExactLogoResolver.drawResolvedIcon(
                canvas = canvas,
                icon = logo.resolved,
                cx = innerRect.centerX(),
                cy = iconCy,
                size = iconSize,
                tf = tf,
                drawTileBg = true,
                t = t
            )

            // Subtle corner focus brackets for zoom slide look
            if (items.size == 1) {
                drawZoomFocusBrackets(
                    canvas = canvas,
                    cx = innerRect.centerX(),
                    cy = iconCy,
                    halfW = iconSize * 0.58f,
                    halfH = iconSize * 0.58f,
                    color = withAlpha(logo.accentHex, 235),
                    t = t
                )
            }

            // Bold brand/AI tool name
            val nameY = innerRect.bottom - nameAreaH * 0.34f
            drawFitLabel(
                canvas = canvas,
                text = logo.displayName,
                cx = innerRect.centerX(),
                baselineY = nameY,
                maxW = slotW * 0.90f,
                baseSize = (nameAreaH * (if (items.size == 1) 0.62f else 0.50f)).coerceIn(14f, 36f),
                color = Color.WHITE,
                tf = tf
            )

            canvas.restore()
        }

        drawCornerSparkles(canvas, outerRect, primary.accentHex, t)
        canvas.restore()
    }

    private fun drawSpotlightScrim(canvas: Canvas, w: Float, h: Float, accentHex: Int, progress: Float) {
        val alphaFactor = (progress / 0.16f).coerceIn(0.45f, 1f)
        fill.shader = RadialGradient(
            w * 0.5f, h * 0.45f, min(w, h) * 0.72f,
            intArrayOf(
                withAlpha(accentHex, (68 * alphaFactor).toInt()),
                Color.argb((122 * alphaFactor).toInt(), 5, 10, 22),
                Color.argb((148 * alphaFactor).toInt(), 2, 6, 16)
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, fill)
        fill.shader = null
    }

    private fun drawCardShell(
        canvas: Canvas,
        outerRect: RectF,
        cr: Float,
        accentHex: Int,
        primaryHex: Int,
        t: Float,
        beat: Float,
        isPackaging: Boolean
    ) {
        // Outer drop shadow
        fill.shader = null
        fill.color = Color.argb(150, 0, 0, 0)
        rect.set(outerRect.left + 8f, outerRect.top + 14f, outerRect.right + 8f, outerRect.bottom + 18f)
        canvas.drawRoundRect(rect, cr, cr, fill)

        // Outer neon halo
        stroke.color = withAlpha(accentHex, if (isPackaging) 110 else 80)
        stroke.strokeWidth = 10f + beat * 4f
        canvas.drawRoundRect(outerRect, cr, cr, stroke)

        // Card glass gradient surface
        fill.shader = LinearGradient(
            outerRect.left, outerRect.top, outerRect.right, outerRect.bottom,
            intArrayOf(
                Color.argb(242, 12, 20, 38),
                Color.argb(246, 20, 32, 58),
                Color.argb(242, 11, 18, 34)
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(outerRect, cr, cr, fill)
        fill.shader = null

        // Clipped rotating rays inside card
        canvas.save()
        val clip = android.graphics.Path().apply { addRoundRect(outerRect, cr, cr, android.graphics.Path.Direction.CW) }
        canvas.clipPath(clip)

        val cx = outerRect.centerX()
        val cy = outerRect.centerY()
        val rayLen = maxOf(outerRect.width(), outerRect.height()) * 0.72f
        val baseAngle = t * 0.38f
        stroke.color = withAlpha(primaryHex, 28 + (beat * 20).toInt())
        stroke.strokeWidth = (min(outerRect.width(), outerRect.height()) * 0.036f).coerceIn(6f, 22f)
        for (i in 0 until 12) {
            val a = baseAngle + (i * Math.PI * 2.0 / 12.0).toFloat()
            canvas.drawLine(
                cx + cos(a) * 18f,
                cy + sin(a) * 18f,
                cx + cos(a) * rayLen,
                cy + sin(a) * rayLen,
                stroke
            )
        }

        // Top gloss bar
        fill.shader = LinearGradient(
            outerRect.left, outerRect.top, outerRect.left, outerRect.top + outerRect.height() * 0.25f,
            intArrayOf(Color.argb(42, 255, 255, 255), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(outerRect.left, outerRect.top, outerRect.right, outerRect.top + outerRect.height() * 0.25f, fill)
        fill.shader = null
        canvas.restore()

        // Crisp highlighted border
        stroke.color = withAlpha(accentHex, if (isPackaging) 245 else 220)
        stroke.strokeWidth = if (isPackaging) 5.5f else 4f
        canvas.drawRoundRect(outerRect, cr, cr, stroke)
    }

    private fun drawTopPill(
        canvas: Canvas,
        cx: Float,
        top: Float,
        pillH: Float,
        maxW: Float,
        label: String,
        accentHex: Int,
        tf: Typeface,
        goldStyle: Boolean
    ) {
        textPaint.typeface = tf
        var textSize = (pillH * 0.54f).coerceIn(11f, 20f)
        textPaint.textSize = textSize
        while (textSize > 10f && textPaint.measureText(label) > maxW - pillH * 1.1f) {
            textSize -= 0.7f
            textPaint.textSize = textSize
        }
        val pillW = (textPaint.measureText(label) + pillH * 1.25f).coerceAtMost(maxW)
        rect.set(cx - pillW * 0.5f, top, cx + pillW * 0.5f, top + pillH)
        fill.shader = null
        fill.color = if (goldStyle) 0xFFF59E0B.toInt() else withAlpha(accentHex, 230)
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, fill)
        stroke.color = Color.argb(230, 255, 255, 255)
        stroke.strokeWidth = 2f
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, stroke)
        textPaint.color = if (goldStyle) 0xFF111827.toInt() else Color.WHITE
        val fm = textPaint.fontMetrics
        canvas.drawText(label, cx, rect.centerY() - (fm.ascent + fm.descent) * 0.5f, textPaint)
    }

    private fun drawZoomFocusBrackets(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        halfW: Float,
        halfH: Float,
        color: Int,
        t: Float
    ) {
        val breathe = 1f + 0.045f * sin(t * 5.2f)
        val hw = halfW * breathe
        val hh = halfH * breathe
        val arm = min(hw, hh) * 0.28f
        stroke.color = color
        stroke.strokeWidth = (min(hw, hh) * 0.055f).coerceIn(3f, 7f)

        val l = cx - hw
        val r = cx + hw
        val top = cy - hh
        val bot = cy + hh

        // Top-left
        canvas.drawLine(l, top + arm, l, top, stroke)
        canvas.drawLine(l, top, l + arm, top, stroke)
        // Top-right
        canvas.drawLine(r - arm, top, r, top, stroke)
        canvas.drawLine(r, top, r, top + arm, stroke)
        // Bottom-left
        canvas.drawLine(l, bot - arm, l, bot, stroke)
        canvas.drawLine(l, bot, l + arm, bot, stroke)
        // Bottom-right
        canvas.drawLine(r - arm, bot, r, bot, stroke)
        canvas.drawLine(r, bot, r, bot - arm, stroke)
    }

    private fun drawCornerSparkles(canvas: Canvas, r: RectF, color: Int, t: Float) {
        val pts = listOf(
            r.left + 16f to r.top + 16f,
            r.right - 16f to r.top + 16f,
            r.left + 16f to r.bottom - 16f,
            r.right - 16f to r.bottom - 16f
        )
        pts.forEachIndexed { i, (sx, sy) ->
            val pulse = 0.55f + 0.45f * abs(sin(t * 4.2f + i * 1.1f))
            val len = 9f * pulse
            stroke.color = withAlpha(color, (160 + 95 * pulse).toInt().coerceIn(0, 255))
            stroke.strokeWidth = 2.6f
            canvas.drawLine(sx - len, sy, sx + len, sy, stroke)
            canvas.drawLine(sx, sy - len, sx, sy + len, stroke)
        }
    }

    private fun drawFitLabel(
        canvas: Canvas,
        text: String,
        cx: Float,
        baselineY: Float,
        maxW: Float,
        baseSize: Float,
        color: Int,
        tf: Typeface
    ) {
        textPaint.typeface = tf
        textPaint.color = color
        var sz = baseSize
        textPaint.textSize = sz
        while (sz > 11f && textPaint.measureText(text) > maxW) {
            sz -= 0.8f
            textPaint.textSize = sz
        }
        canvas.drawText(ellipsize(text, textPaint, maxW), cx, baselineY, textPaint)
    }

    private fun ellipsize(text: String, paint: Paint, maxW: Float): String {
        if (paint.measureText(text) <= maxW) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxW) {
            end--
        }
        return text.substring(0, end).trimEnd() + "…"
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }
}
