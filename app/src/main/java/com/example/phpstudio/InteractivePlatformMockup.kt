package com.example.phpstudio

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Hyper-realistic interactive platform mockup renderer for MotionVideoPro:
 * - "search" / "website": Authentic Google / YouTube / Facebook / Daraz / Amazon browser window
 *   with original logo, LIVE typed search query from the slide script, blinking caret, and result cards!
 * - "ai_chat": Authentic ChatGPT / Gemini / Claude / DeepSeek interface with original emblem,
 *   live typed prompt text, send arrow, and animated AI reply bubble!
 * - "form": Realistic application / login / registration / account form auto-filling fields
 *   sequentially from the slide script with blinking cursor, green check ticks, and clicking Submit button!
 * - "payment": Authentic bKash / Nagad / Rocket / Upay / Visa checkout screen with live typed number,
 *   amount, PIN dots filling, and confirmed payment badge!
 */
object InteractivePlatformMockup {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.LEFT
        typeface = Typeface.DEFAULT_BOLD
    }

    /**
     * Automatically detects whether this slide should show a live interactive UI mockup
     * (search typing, AI chat prompt, form filling, or mobile payment checkout).
     */
    fun detectInteractiveMode(
        explicitUiMockup: String,
        title: String,
        subtitle: String,
        matchedBrand: BrandSpec?
    ): String? {
        val exp = explicitUiMockup.trim().lowercase()
        if (exp in listOf("search", "ai_chat", "form", "payment", "website", "app", "social")) {
            return exp
        }
        val hay = "$title $subtitle".lowercase()
        val isAi = matchedBrand?.group == "ai"
        return when {
            listOf("ফর্ম", "ফরম", "পূরণ", "আবেদন", "রেজিস্ট্রেশন", "সাইন আপ", "লগইন", "একটা অ্যাকাউন্ট", "অ্যাকাউন্ট খুল", "form", "fill", "register", "signup", "sign up", "login", "apply now").any { hay.contains(it) } ->
                "form"
            listOf("সেন্ড মানি", "ক্যাশ আউট", "পেমেন্ট", "পিন দিন", "চেকআউট", "টাকা পাঠান", "ব্যালেন্স", "রিচার্জ", "বিল পে", "অ্যাড মানি", "সেভিংস", "অ্যাপ", "send money", "cash out", "payment", "checkout", "balance", "recharge", "bill pay", "app").any { hay.contains(it) } &&
                matchedBrand?.group == "mfs" ->
                "payment"
            isAi && listOf("লিখ", "জিজ্ঞেস", "প্রম্পট", "সার্চ", "তৈরি", "বলুন", "ask", "prompt", "type", "write", "chat", "generate").any { hay.contains(it) } ->
                "ai_chat"
            listOf("সার্চ", "খুঁজুন", "গুগলে লিখ", "ইউটিউবে লিখ", "লিখে সার্চ", "বক্সে লিখ", "search", "google it", "find on").any { hay.contains(it) } ->
                "search"
            else -> null
        }
    }

    /**
     * Extracts a crisp, realistic search query or AI prompt directly from the slide's script.
     */
    fun deriveQueryText(explicitQuery: String, title: String, subtitle: String): String {
        val cleanExp = GeminiCodeBlueprint.cleanToken(explicitQuery)
        if (cleanExp.isNotBlank()) return cleanExp.take(36)
        val cleanSub = GeminiCodeBlueprint.cleanToken(subtitle)
            .replace(Regex("(সার্চ করুন|খুঁজুন|লিখে সার্চ|গুগলে|ইউটিউবে|চ্যাটজিপিটিতে|সার্চ বক্সে|লিখুন|search|type)"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleanSub.length in 3..34) return cleanSub
        val cleanTitle = GeminiCodeBlueprint.cleanToken(title)
        return cleanTitle.take(30).ifBlank { "Online Tutorial BD" }
    }

    /**
     * Extracts 3 realistic labeled form fields from the slide's script or explicit `ui_fields`.
     */
    fun deriveFormFields(explicitFields: List<String>, title: String, subtitle: String): List<Pair<String, String>> {
        val parsed = explicitFields.mapNotNull { raw ->
            val clean = GeminiCodeBlueprint.cleanToken(raw)
            if (clean.isBlank()) return@mapNotNull null
            val parts = clean.split(":", limit = 2)
            if (parts.size == 2) parts[0].trim().take(12) to parts[1].trim().take(24)
            else "তথ্য" to clean.take(24)
        }.take(3)
        if (parsed.size >= 2) return parsed

        val hay = "$title $subtitle".lowercase()
        val sampleVal = GeminiCodeBlueprint.cleanToken(subtitle).split(Regex("[,।.]")).firstOrNull()?.trim()?.take(20).orEmpty()
        return buildList {
            add("নাম" to (if (sampleVal.length in 2..18 && !sampleVal.any { it.isDigit() }) sampleVal else "আব্দুল্লাহ আল মামুন"))
            add(
                if (hay.contains("ইমেইল") || hay.contains("gmail") || hay.contains("email")) "ইমেইল" to "info@example.com"
                else "মোবাইল" to "017XX-XXXXXX"
            )
            add(
                if (hay.contains("পাসওয়ার্ড") || hay.contains("পাসওয়ার্ড") || hay.contains("password")) "পাসওয়ার্ড" to "••••••••"
                else if (hay.contains("ঠিকানা") || hay.contains("address")) "ঠিকানা" to "ঢাকা, বাংলাদেশ"
                else "তথ্য" to (sampleVal.ifBlank { "যাচাইকৃত ✓" }.take(18))
            )
        }
    }

    fun drawInteractiveMockup(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        boxW: Float,
        boxH: Float,
        mode: String,
        brand: BrandSpec?,
        queryText: String,
        formFields: List<Pair<String, String>>,
        ctaText: String,
        effectiveIsDark: Boolean,
        slideProgress: Float,
        timeSec: Float,
        customFont: Typeface?
    ) {
        text.typeface = Typeface.create(customFont ?: Typeface.DEFAULT_BOLD, Typeface.BOLD)
        when (mode) {
            "ai_chat" -> drawAiChatMockup(canvas, cx, cy, boxW, boxH, brand, queryText, effectiveIsDark, slideProgress, timeSec, customFont)
            "form" -> drawLiveFormMockup(canvas, cx, cy, boxW, boxH, brand, formFields, ctaText, effectiveIsDark, slideProgress, timeSec, customFont)
            "payment" -> drawLivePaymentMockup(canvas, cx, cy, boxW, boxH, brand, queryText, ctaText, effectiveIsDark, slideProgress, timeSec, customFont)
            else -> drawLiveSearchBrowserMockup(canvas, cx, cy, boxW, boxH, brand, queryText, effectiveIsDark, slideProgress, timeSec, customFont)
        }
    }

    // =========================================================================
    // 1. LIVE SEARCH BROWSER MOCKUP (Google, YouTube, Daraz, Facebook, Web)
    // =========================================================================
    private fun drawLiveSearchBrowserMockup(
        canvas: Canvas, cx: Float, cy: Float, boxW: Float, boxH: Float,
        brand: BrandSpec?, query: String, dark: Boolean, prog: Float, t: Float, font: Typeface?
    ) {
        val w = boxW
        val h = min(boxH, boxW * 0.80f)
        val r = RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
        val cr = min(w, h) * 0.065f
        val accent = brand?.primaryColor ?: 0xFF4285F4.toInt()
        val activeBrand = brand ?: PhpBrandCatalog.BRAND_MAP["google"]!!
        val urlText = when (activeBrand.key) {
            "youtube" -> "youtube.com/results"
            "facebook" -> "facebook.com/search"
            "daraz" -> "daraz.com.bd/catalog"
            "amazon" -> "amazon.com/s"
            "google", "chrome" -> "google.com/search"
            else -> "${activeBrand.displayName.lowercase().replace(" ", "")}.com"
        }

        drawFrameChrome(canvas, r, cr, urlText, accent, dark, isPhone = false)

        val headerH = h * 0.145f
        val bodyTop = r.top + headerH + h * 0.06f

        // Real Platform Logo + Name centered above search bar
        val logoSize = min(w, h) * 0.19f
        val logoY = bodyTop + logoSize * 0.45f
        AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, cx - w * 0.16f, logoY, logoSize, activeBrand, t, font)
        text.textAlign = Paint.Align.LEFT
        text.color = if (dark) Color.WHITE else 0xFF0F172A.toInt()
        text.textSize = logoSize * 0.48f
        canvas.drawText(activeBrand.displayName, cx - w * 0.04f, logoY + text.textSize * 0.34f, text)

        // Authentic rounded Search Bar with LIVE typing animation
        val sbW = w * 0.86f
        val sbH = h * 0.14f
        val sbTop = logoY + logoSize * 0.62f
        val sbRect = RectF(cx - sbW / 2f, sbTop, cx + sbW / 2f, sbTop + sbH)
        fill.color = if (dark) 0xFF1E293B.toInt() else 0xFFF1F5F9.toInt()
        canvas.drawRoundRect(sbRect, sbH / 2f, sbH / 2f, fill)
        stroke.color = accent; stroke.strokeWidth = max(2.2f, sbH * 0.06f)
        canvas.drawRoundRect(sbRect, sbH / 2f, sbH / 2f, stroke)

        // Character-by-character live typed query
        val typeP = ((prog - 0.12f) / 0.44f).coerceIn(0f, 1f)
        val shownLen = (query.length * typeP).toInt().coerceIn(0, query.length)
        val typed = query.take(shownLen)
        val blink = ((t * 3.2f).toInt() % 2 == 0)
        text.textAlign = Paint.Align.LEFT
        text.color = if (dark) Color.WHITE else 0xFF0F172A.toInt()
        text.textSize = (sbH * 0.42f).coerceAtMost(sbW * 0.068f)
        val tx = sbRect.left + sbH * 0.45f
        val maxTextW = sbW - sbH * 1.9f
        var fitText = typed
        while (fitText.length > 1 && text.measureText(fitText) > maxTextW) fitText = fitText.dropLast(1)
        canvas.drawText(fitText, tx, sbRect.centerY() + text.textSize * 0.34f, text)
        if (typeP < 0.99f || blink) {
            val curX = tx + text.measureText(fitText) + 3f
            stroke.color = accent; stroke.strokeWidth = max(2.2f, sbH * 0.055f)
            canvas.drawLine(curX, sbRect.top + sbH * 0.24f, curX, sbRect.bottom - sbH * 0.24f, stroke)
        }

        // Right Search Action Pill Button (clicks & pulses!)
        val btnW = sbH * 1.15f
        val btnRect = RectF(sbRect.right - btnW - 4f, sbRect.top + 4f, sbRect.right - 4f, sbRect.bottom - 4f)
        val clickPulse = if (prog in 0.56f..0.68f) 0.90f else 1f
        canvas.save()
        canvas.scale(clickPulse, clickPulse, btnRect.centerX(), btnRect.centerY())
        fill.color = accent
        canvas.drawRoundRect(btnRect, sbH * 0.45f, sbH * 0.45f, fill)
        text.textAlign = Paint.Align.CENTER
        text.color = Color.WHITE
        text.textSize = sbH * 0.44f
        canvas.drawText("🔍", btnRect.centerX(), btnRect.centerY() + text.textSize * 0.34f, text)
        canvas.restore()

        // Live search result cards sliding in right after clicking search!
        val resP = ((prog - 0.56f) / 0.26f).coerceIn(0f, 1f)
        if (resP > 0.05f) {
            var ry = sbRect.bottom + h * 0.055f
            val cardH = (r.bottom - ry - h * 0.055f) * 0.45f
            for (i in 0..1) {
                val p = ((resP - i * 0.22f) / 0.78f).coerceIn(0f, 1f)
                if (p > 0.04f && cardH > 12f) {
                    val alpha = (p * 255).toInt().coerceIn(0, 255)
                    val cr2 = RectF(sbRect.left, ry + (1 - p) * 14f, sbRect.right, ry + cardH + (1 - p) * 14f)
                    fill.color = Color.argb(if (dark) (alpha * 0.85f).toInt() else alpha, if (dark) 30 else 248, if (dark) 41 else 250, if (dark) 59 else 252)
                    canvas.drawRoundRect(cr2, 10f, 10f, fill)
                    fill.color = Color.argb(alpha, Color.red(accent), Color.green(accent), Color.blue(accent))
                    canvas.drawRoundRect(RectF(cr2.left + 12f, cr2.top + cardH * 0.24f, cr2.left + cr2.width() * (0.68f - i * 0.14f), cr2.top + cardH * 0.48f), 6f, 6f, fill)
                    fill.color = Color.argb((alpha * 0.45f).toInt(), 148, 163, 184)
                    canvas.drawRoundRect(RectF(cr2.left + 12f, cr2.top + cardH * 0.62f, cr2.left + cr2.width() * 0.88f, cr2.top + cardH * 0.78f), 5f, 5f, fill)
                    ry += cardH + h * 0.032f
                }
            }
        }
    }

    // =========================================================================
    // 2. LIVE AI CHAT PROMPT MOCKUP (ChatGPT, Gemini, Claude, DeepSeek)
    // =========================================================================
    private fun drawAiChatMockup(
        canvas: Canvas, cx: Float, cy: Float, boxW: Float, boxH: Float,
        brand: BrandSpec?, prompt: String, dark: Boolean, prog: Float, t: Float, font: Typeface?
    ) {
        val w = boxW
        val h = min(boxH, boxW * 0.84f)
        val r = RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
        val cr = min(w, h) * 0.07f
        val activeBrand = brand ?: PhpBrandCatalog.BRAND_MAP["chatgpt"]!!
        val accent = activeBrand.primaryColor

        drawFrameChrome(canvas, r, cr, activeBrand.displayName + " AI", accent, dark, isPhone = false)

        val headerH = h * 0.145f
        val pad = w * 0.06f

        // User prompt bubble (top-right)
        val typeP = ((prog - 0.10f) / 0.40f).coerceIn(0f, 1f)
        val shown = prompt.take((prompt.length * typeP).toInt().coerceIn(1, prompt.length))
        val userRect = RectF(r.left + w * 0.18f, r.top + headerH + h * 0.06f, r.right - pad, r.top + headerH + h * 0.28f)
        fill.color = withAlpha(accent, if (dark) 95 else 42)
        canvas.drawRoundRect(userRect, 14f, 14f, fill)
        text.textAlign = Paint.Align.LEFT
        text.color = if (dark) Color.WHITE else 0xFF0F172A.toInt()
        text.textSize = (userRect.height() * 0.34f).coerceAtMost(w * 0.056f)
        var fitU = shown
        while (fitU.length > 1 && text.measureText(fitU) > userRect.width() - 28f) fitU = fitU.dropLast(1)
        canvas.drawText(fitU, userRect.left + 14f, userRect.centerY() + text.textSize * 0.34f, text)

        // AI Reply bubble with authentic AI brand emblem
        val replyP = ((prog - 0.46f) / 0.36f).coerceIn(0f, 1f)
        if (replyP > 0.02f) {
            val aiTop = userRect.bottom + h * 0.055f
            val aiSize = min(w, h) * 0.13f
            AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, r.left + pad + aiSize * 0.5f, aiTop + aiSize * 0.5f, aiSize, activeBrand, t, font)
            val repLeft = r.left + pad + aiSize * 1.15f
            val repW = (r.right - pad - repLeft) * replyP.coerceIn(0.2f, 1f)
            fill.color = if (dark) 0xFF1E293B.toInt() else 0xFFF1F5F9.toInt()
            canvas.drawRoundRect(RectF(repLeft, aiTop, r.right - pad, aiTop + h * 0.24f), 14f, 14f, fill)
            fill.color = accent
            canvas.drawRoundRect(RectF(repLeft + 14f, aiTop + h * 0.06f, repLeft + max(24f, repW - 28f), aiTop + h * 0.105f), 5f, 5f, fill)
            fill.color = withAlpha(if (dark) Color.WHITE else 0xFF475569.toInt(), 110)
            canvas.drawRoundRect(RectF(repLeft + 14f, aiTop + h * 0.14f, repLeft + max(20f, (repW - 28f) * 0.72f), aiTop + h * 0.18f), 5f, 5f, fill)
        }

        // Bottom Prompt Input Box
        val inH = h * 0.14f
        val inRect = RectF(r.left + pad, r.bottom - pad * 0.8f - inH, r.right - pad, r.bottom - pad * 0.8f)
        fill.color = if (dark) 0xFF0F172A.toInt() else 0xFFF8FAFC.toInt()
        canvas.drawRoundRect(inRect, inH / 2f, inH / 2f, fill)
        stroke.color = accent; stroke.strokeWidth = 2.4f
        canvas.drawRoundRect(inRect, inH / 2f, inH / 2f, stroke)
        text.color = withAlpha(if (dark) Color.WHITE else 0xFF334155.toInt(), 180)
        text.textSize = inH * 0.34f
        canvas.drawText(if (typeP < 0.99f) "টাইপ হচ্ছে..." else "✓ পাঠানো হয়েছে", inRect.left + 16f, inRect.centerY() + text.textSize * 0.34f, text)
        fill.color = accent
        canvas.drawCircle(inRect.right - inH * 0.52f, inRect.centerY(), inH * 0.36f, fill)
        text.textAlign = Paint.Align.CENTER; text.color = Color.WHITE; text.textSize = inH * 0.42f
        canvas.drawText("↑", inRect.right - inH * 0.52f, inRect.centerY() + text.textSize * 0.34f, text)
    }

    // =========================================================================
    // 3. LIVE AUTO-FILLING FORM MOCKUP (Application, Registration, Login)
    // =========================================================================
    private fun drawLiveFormMockup(
        canvas: Canvas, cx: Float, cy: Float, boxW: Float, boxH: Float,
        brand: BrandSpec?, fields: List<Pair<String, String>>, ctaText: String,
        dark: Boolean, prog: Float, t: Float, font: Typeface?
    ) {
        val w = boxW * 0.94f
        val h = min(boxH, boxW * 0.90f)
        val r = RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
        val cr = min(w, h) * 0.065f
        val accent = brand?.primaryColor ?: 0xFF10B981.toInt()

        drawFrameChrome(canvas, r, cr, brand?.displayName?.ifBlank { "Online Form" } ?: "Online Form", accent, dark, isPhone = false)

        val headerH = h * 0.14f
        val pad = w * 0.075f
        var fy = r.top + headerH + h * 0.045f
        val fieldH = h * 0.145f
        val gap = h * 0.042f

        fields.take(3).forEachIndexed { idx, (label, value) ->
            val segStart = 0.08f + idx * 0.22f
            val segP = ((prog - segStart) / 0.20f).coerceIn(0f, 1f)
            val typed = value.take((value.length * segP).toInt().coerceIn(0, value.length))
            val isActive = prog in segStart..(segStart + 0.21f)

            text.textAlign = Paint.Align.LEFT
            text.color = if (dark) 0xFFCBD5E1.toInt() else 0xFF334155.toInt()
            text.textSize = (fieldH * 0.30f).coerceAtMost(w * 0.045f)
            canvas.drawText(label, r.left + pad, fy + text.textSize * 0.85f, text)

            val inputTop = fy + text.textSize * 1.15f
            val inputRect = RectF(r.left + pad, inputTop, r.right - pad, inputTop + fieldH * 0.84f)
            fill.color = if (dark) 0xFF1E293B.toInt() else 0xFFF1F5F9.toInt()
            canvas.drawRoundRect(inputRect, 10f, 10f, fill)
            stroke.color = if (isActive) accent else withAlpha(if (dark) Color.WHITE else 0xFF64748B.toInt(), 90)
            stroke.strokeWidth = if (isActive) 2.8f else 1.5f
            canvas.drawRoundRect(inputRect, 10f, 10f, stroke)

            text.color = if (dark) Color.WHITE else 0xFF0F172A.toInt()
            text.textSize = (inputRect.height() * 0.48f).coerceAtMost(w * 0.056f)
            canvas.drawText(typed, inputRect.left + 12f, inputRect.centerY() + text.textSize * 0.34f, text)

            if (isActive && ((t * 3.5f).toInt() % 2 == 0)) {
                val curX = inputRect.left + 14f + text.measureText(typed)
                stroke.color = accent; stroke.strokeWidth = 2.4f
                canvas.drawLine(curX, inputRect.top + 8f, curX, inputRect.bottom - 8f, stroke)
            }
            if (segP >= 0.96f) {
                fill.color = 0xFF10B981.toInt()
                canvas.drawCircle(inputRect.right - inputRect.height() * 0.46f, inputRect.centerY(), inputRect.height() * 0.28f, fill)
                text.textAlign = Paint.Align.CENTER; text.color = Color.WHITE; text.textSize = inputRect.height() * 0.36f
                canvas.drawText("✓", inputRect.right - inputRect.height() * 0.46f, inputRect.centerY() + text.textSize * 0.34f, text)
            }
            fy = inputRect.bottom + gap
        }

        // Animated Submit button
        val btnDone = prog >= 0.72f
        val btnRect = RectF(r.left + pad, (fy + 4f).coerceAtMost(r.bottom - h * 0.16f), r.right - pad, r.bottom - h * 0.045f)
        fill.color = if (btnDone) 0xFF10B981.toInt() else accent
        canvas.drawRoundRect(btnRect, btnRect.height() / 2f, btnRect.height() / 2f, fill)
        text.textAlign = Paint.Align.CENTER; text.color = Color.WHITE
        text.textSize = (btnRect.height() * 0.46f).coerceAtMost(w * 0.068f)
        canvas.drawText(if (btnDone) "✓ সফলভাবে সম্পন্ন!" else ctaText.ifBlank { "সাবমিট করুন →" }, btnRect.centerX(), btnRect.centerY() + text.textSize * 0.34f, text)
    }

    // =========================================================================
    // 4. AUTHENTIC MFS MOBILE APP MOCKUPS (bKash, Nagad, Rocket) + CHECKOUT
    // =========================================================================
    private fun drawLivePaymentMockup(
        canvas: Canvas, cx: Float, cy: Float, boxW: Float, boxH: Float,
        brand: BrandSpec?, infoText: String, ctaText: String,
        dark: Boolean, prog: Float, t: Float, font: Typeface?
    ) {
        val activeBrand = brand ?: PhpBrandCatalog.BRAND_MAP["bkash"]!!
        when (activeBrand.key) {
            "bkash", "nagad", "rocket" -> drawAuthenticMfsHomeScreen(
                canvas = canvas, cx = cx, cy = cy, boxW = boxW, boxH = boxH,
                brandKey = activeBrand.key, prog = prog, t = t, font = font
            )
            else -> drawGenericPaymentCheckout(
                canvas = canvas, cx = cx, cy = cy, boxW = boxW, boxH = boxH,
                activeBrand = activeBrand, ctaText = ctaText, dark = dark, prog = prog, t = t, font = font
            )
        }
    }

    private fun drawAuthenticMfsHomeScreen(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        boxW: Float,
        boxH: Float,
        brandKey: String,
        prog: Float,
        t: Float,
        font: Typeface?
    ) {
        val h = boxH * 0.98f
        val w = min(boxW * 0.72f, h * 0.56f)
        val r = RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
        val cr = w * 0.145f
        val isBkash = brandKey == "bkash"
        val isNagad = brandKey == "nagad"

        val primary = when {
            isBkash -> 0xFFE2136E.toInt()
            isNagad -> 0xFFF76707.toInt()
            else -> 0xFF8C3494.toInt()
        }
        val secondary = when {
            isBkash -> 0xFFC20E5E.toInt()
            isNagad -> 0xFFE11D48.toInt()
            else -> 0xFF6A1B75.toInt()
        }

        // Drop shadow & metallic outer phone frame
        fill.color = 0x77000000
        canvas.drawRoundRect(RectF(r.left - 3f, r.top + 8f, r.right + 3f, r.bottom + 14f), cr, cr, fill)
        val outer = RectF(r.left - w * 0.03f, r.top - w * 0.03f, r.right + w * 0.03f, r.bottom + w * 0.03f)
        fill.color = 0xFF1F2937.toInt()
        canvas.drawRoundRect(outer, cr * 1.06f, cr * 1.06f, fill)
        stroke.color = 0xFF94A3B8.toInt(); stroke.strokeWidth = max(1.8f, w * 0.012f)
        canvas.drawRoundRect(outer, cr * 1.06f, cr * 1.06f, stroke)

        // Clip inside rounded phone display
        canvas.save()
        val screenClip = Path().apply { addRoundRect(r, cr, cr, Path.Direction.CW) }
        canvas.clipPath(screenClip)

        // Crisp light app background
        fill.color = 0xFFF5F6FA.toInt()
        canvas.drawRect(r, fill)

        // Brand-colored top header panel
        val headerBottom = r.top + h * (if (isNagad) 0.355f else 0.365f)
        fill.shader = LinearGradient(r.left, r.top, r.right, headerBottom, primary, secondary, Shader.TileMode.CLAMP)
        canvas.drawRect(r.left, r.top, r.right, headerBottom, fill)
        fill.shader = null

        // Subtle decorative highlight glow in header
        fill.color = Color.argb(30, 255, 255, 255)
        canvas.drawCircle(r.right - w * 0.08f, r.top + h * 0.14f, w * 0.42f, fill)

        // Status bar (9:41 + notch + signal dots)
        val statusY = r.top + h * 0.038f
        text.typeface = Typeface.create(font ?: Typeface.DEFAULT_BOLD, Typeface.BOLD)
        text.textAlign = Paint.Align.LEFT; text.color = Color.WHITE; text.textSize = w * 0.048f
        canvas.drawText("9:41", r.left + w * 0.09f, statusY, text)
        fill.color = 0xFF0B0F19.toInt()
        canvas.drawRoundRect(RectF(cx - w * 0.18f, r.top + h * 0.010f, cx + w * 0.18f, r.top + h * 0.042f), w * 0.04f, w * 0.04f, fill)
        // Mini battery icon
        fill.color = Color.WHITE
        canvas.drawRoundRect(RectF(r.right - w * 0.14f, statusY - w * 0.030f, r.right - w * 0.075f, statusY - w * 0.002f), 2f, 2f, fill)
        // Bell notification dot on top right
        stroke.color = Color.WHITE; stroke.strokeWidth = max(1.4f, w * 0.010f)
        val bellCx = r.right - w * 0.11f; val bellCy = r.top + h * 0.092f
        canvas.drawCircle(bellCx, bellCy, w * 0.026f, stroke)
        fill.color = Color.WHITE; canvas.drawCircle(bellCx, bellCy + w * 0.032f, w * 0.010f, fill)

        // Authentic Header Brand Wordmark + White Vector Emblem
        val logoCy = r.top + h * 0.128f
        if (isBkash) {
            text.textAlign = Paint.Align.RIGHT; text.color = Color.WHITE; text.textSize = w * 0.125f
            canvas.drawText("bKash", cx + w * 0.06f, logoCy + text.textSize * 0.34f, text)
            drawBkashBirdWhite(canvas, cx + w * 0.19f, logoCy, w * 0.22f)
        } else if (isNagad) {
            drawNagadSwirlWhite(canvas, cx - w * 0.17f, logoCy, w * 0.20f)
            text.textAlign = Paint.Align.LEFT; text.color = Color.WHITE; text.textSize = w * 0.14f
            canvas.drawText("নগদ", cx - w * 0.03f, logoCy + text.textSize * 0.34f, text)
        } else {
            drawRocketPlaneWhite(canvas, cx - w * 0.22f, logoCy, w * 0.19f)
            text.textAlign = Paint.Align.LEFT; text.color = Color.WHITE; text.textSize = w * 0.122f
            canvas.drawText("Rocket", cx - w * 0.08f, logoCy + text.textSize * 0.34f, text)
        }

        // User avatar & Bengali greeting row
        val avR = w * 0.088f
        val avCx = r.left + w * 0.15f
        val avCy = r.top + h * 0.240f
        fill.color = Color.WHITE; canvas.drawCircle(avCx, avCy, avR * 1.08f, fill)
        fill.color = 0xFFE2E8F0.toInt(); canvas.drawCircle(avCx, avCy, avR, fill)
        // Friendly minimal bust avatar
        fill.color = 0xFF334155.toInt()
        canvas.drawOval(RectF(avCx - avR * 0.62f, avCy + avR * 0.12f, avCx + avR * 0.62f, avCy + avR * 1.06f), fill)
        fill.color = 0xFFD9A37F.toInt()
        canvas.drawCircle(avCx, avCy - avR * 0.14f, avR * 0.36f, fill)
        fill.color = 0xFF1E293B.toInt()
        canvas.drawArc(RectF(avCx - avR * 0.37f, avCy - avR * 0.52f, avCx + avR * 0.37f, avCy - avR * 0.04f), 180f, 180f, true, fill)

        text.textAlign = Paint.Align.LEFT
        text.color = Color.argb(225, 255, 255, 255); text.textSize = w * 0.056f
        val greet = if (isNagad) "শুভ সকাল," else "আসসালামু আলাইকুম,"
        val name = when {
            isBkash -> "সাকিব"
            isNagad -> "তানভীর"
            else -> "রাফি"
        }
        canvas.drawText(greet, avCx + avR * 1.35f, avCy - avR * 0.16f, text)
        text.color = Color.WHITE; text.textSize = w * 0.082f
        canvas.drawText(name, avCx + avR * 1.35f, avCy + avR * 0.62f, text)

        // Elevated White "Tap for Balance" Pill overlapping header bottom
        val balTop = headerBottom - h * 0.046f
        val balRect = RectF(r.left + w * 0.07f, balTop, r.right - w * 0.07f, balTop + h * 0.088f)
        fill.color = 0x24000000
        canvas.drawRoundRect(RectF(balRect.left, balRect.top + 3f, balRect.right, balRect.bottom + 5f), balRect.height() * 0.24f, balRect.height() * 0.24f, fill)
        fill.color = Color.WHITE
        canvas.drawRoundRect(balRect, balRect.height() * 0.24f, balRect.height() * 0.24f, fill)

        // Wallet icon inside balance pill
        val wlCx = balRect.left + w * 0.095f; val wlCy = balRect.centerY()
        val wlS = w * 0.052f
        fill.color = withAlpha(primary, 36)
        canvas.drawRoundRect(RectF(wlCx - wlS, wlCy - wlS * 0.78f, wlCx + wlS, wlCy + wlS * 0.78f), wlS * 0.28f, wlS * 0.28f, fill)
        stroke.color = primary; stroke.strokeWidth = max(1.5f, w * 0.011f)
        canvas.drawRoundRect(RectF(wlCx - wlS, wlCy - wlS * 0.78f, wlCx + wlS, wlCy + wlS * 0.78f), wlS * 0.28f, wlS * 0.28f, stroke)
        fill.color = primary; canvas.drawCircle(wlCx + wlS * 0.50f, wlCy, wlS * 0.16f, fill)

        val revealBal = prog >= 0.45f || sin(t * 2.2f) > 0.35f
        val balLabel = when {
            revealBal && isBkash -> "৳ ১২,৫০০.০০"
            revealBal && isNagad -> "৳ ৮,৪৫০.০০"
            revealBal -> "৳ ১৫,২০০.০০"
            isNagad -> "ব্যালেন্স জানতে ট্যাপ"
            else -> "Tap for Balance"
        }
        text.textAlign = Paint.Align.LEFT
        text.color = if (revealBal) primary else 0xFF1E293B.toInt()
        text.textSize = w * (if (revealBal) 0.072f else 0.058f)
        canvas.drawText(balLabel, balRect.left + w * 0.185f, balRect.centerY() + text.textSize * 0.33f, text)
        text.textAlign = Paint.Align.RIGHT; text.color = 0xFF94A3B8.toInt(); text.textSize = w * 0.08f
        canvas.drawText("›", balRect.right - w * 0.05f, balRect.centerY() + text.textSize * 0.28f, text)

        // Authentic Bengali Service Grid
        val gridTop = balRect.bottom + h * 0.028f
        val navTop = r.bottom - h * 0.105f
        if (isNagad) {
            val items = listOf("টাকা পাঠান", "ক্যাশ আউট", "রিচার্জ", "বিল পে", "মার্চেন্ট", "সেভিংস", "লোন", "সব সেবা")
            val cols = 4; val rows = 2
            val cardW = (w * 0.88f) / cols; val cardH = h * 0.122f
            val startX = r.left + w * 0.06f
            val bgCard = RectF(startX, gridTop, r.right - w * 0.06f, gridTop + cardH * rows + 4f)
            fill.color = Color.WHITE; canvas.drawRoundRect(bgCard, w * 0.05f, w * 0.05f, fill)
            items.forEachIndexed { idx, label ->
                val c = idx % cols; val ro = idx / cols
                val tCx = startX + cardW * (c + 0.5f)
                val tCy = gridTop + cardH * (ro + 0.42f)
                drawServiceTileIcon(canvas, tCx, tCy, w * 0.105f, idx, primary, 0xFFEA580C.toInt())
                text.textAlign = Paint.Align.CENTER; text.color = 0xFF334155.toInt(); text.textSize = w * 0.042f
                canvas.drawText(label, tCx, tCy + w * 0.115f, text)
            }
            // Authentic Nagad orange-gold promo banner
            val banTop = bgCard.bottom + h * 0.024f
            val banBot = (navTop - h * 0.028f).coerceAtLeast(banTop + h * 0.09f)
            val banRect = RectF(r.left + w * 0.06f, banTop, r.right - w * 0.06f, banBot)
            fill.shader = LinearGradient(banRect.left, banRect.top, banRect.right, banRect.bottom, 0xFFF97316.toInt(), 0xFFDC2626.toInt(), Shader.TileMode.CLAMP)
            canvas.drawRoundRect(banRect, w * 0.05f, w * 0.05f, fill); fill.shader = null
            text.textAlign = Paint.Align.LEFT; text.color = Color.WHITE; text.textSize = w * 0.052f
            canvas.drawText("নগদ ডাবল বোনাস", banRect.left + w * 0.05f, banRect.centerY() - w * 0.015f, text)
            fill.color = 0xFF7F1D1D.toInt()
            canvas.drawRoundRect(RectF(banRect.left + w * 0.05f, banRect.centerY() + w * 0.015f, banRect.left + w * 0.36f, banRect.centerY() + w * 0.082f), 8f, 8f, fill)
            text.color = Color.WHITE; text.textSize = w * 0.036f
            canvas.drawText("অফার দেখুন", banRect.left + w * 0.095f, banRect.centerY() + w * 0.060f, text)
            // Mini promo coin emblem on banner right
            fill.color = 0xFFFACC15.toInt(); canvas.drawCircle(banRect.right - w * 0.14f, banRect.centerY(), w * 0.08f, fill)
            text.textAlign = Paint.Align.CENTER; text.color = 0xFF9A3412.toInt(); text.textSize = w * 0.09f
            canvas.drawText("৳", banRect.right - w * 0.14f, banRect.centerY() + text.textSize * 0.34f, text)
        } else {
            val items = if (isBkash) {
                listOf("সেন্ড মানি", "রিচার্জ", "ক্যাশ আউট", "পেমেন্ট", "বিল পে", "অ্যাড মানি", "সেভিংস", "রেমিট্যান্স", "বিকাশ টু")
            } else {
                listOf("সেন্ড মানি", "রিচার্জ", "ক্যাশ আউট", "পেমেন্ট", "বিল পে", "অ্যাড মানি", "সেভিংস", "ব্যাংক", "স্টেটমেন্ট")
            }
            val cols = 3; val rows = 3
            val gap = w * 0.032f
            val cardW = (w * 0.86f - gap * (cols - 1)) / cols
            val cardH = ((navTop - gridTop - h * 0.030f) - gap * (rows - 1)) / rows
            val startX = r.left + w * 0.07f
            val altAccent = if (isBkash) 0xFF0D9488.toInt() else 0xFF7C3AED.toInt()
            items.forEachIndexed { idx, label ->
                val c = idx % cols; val ro = idx / cols
                val left = startX + c * (cardW + gap)
                val top = gridTop + ro * (cardH + gap)
                val tile = RectF(left, top, left + cardW, top + cardH)
                fill.color = 0x10000000
                canvas.drawRoundRect(RectF(tile.left, tile.top + 2f, tile.right, tile.bottom + 3f), w * 0.042f, w * 0.042f, fill)
                fill.color = Color.WHITE
                canvas.drawRoundRect(tile, w * 0.042f, w * 0.042f, fill)
                drawServiceTileIcon(canvas, tile.centerX(), tile.top + tile.height() * 0.40f, min(cardW, cardH) * 0.46f, idx, primary, altAccent)
                text.textAlign = Paint.Align.CENTER; text.color = 0xFF1E293B.toInt(); text.textSize = w * 0.045f
                canvas.drawText(label, tile.centerX(), tile.bottom - tile.height() * 0.14f, text)
            }
        }

        // Bottom Navigation Bar with raised center circular FAB
        fill.color = Color.WHITE
        canvas.drawRect(r.left, navTop, r.right, r.bottom, fill)
        stroke.color = 0xFFE2E8F0.toInt(); stroke.strokeWidth = 2f
        canvas.drawLine(r.left, navTop, r.right, navTop, stroke)

        val navLabels = listOf("Home", "QR", "Inbox", "Me")
        val navXs = floatArrayOf(r.left + w * 0.13f, r.left + w * 0.30f, r.right - w * 0.30f, r.right - w * 0.13f)
        navLabels.forEachIndexed { i, lbl ->
            val col = if (i == 0) primary else 0xFF64748B.toInt()
            fill.color = col
            canvas.drawCircle(navXs[i], navTop + h * 0.036f, w * 0.028f, fill)
            text.textAlign = Paint.Align.CENTER; text.color = col; text.textSize = w * 0.038f
            canvas.drawText(lbl, navXs[i], navTop + h * 0.080f, text)
        }

        // Raised Center QR / Brand FAB
        val fabR = w * 0.095f
        val fabCy = navTop + h * 0.015f
        fill.color = Color.WHITE; canvas.drawCircle(cx, fabCy, fabR * 1.18f, fill)
        fill.shader = LinearGradient(cx - fabR, fabCy - fabR, cx + fabR, fabCy + fabR, primary, secondary, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, fabCy, fabR, fill); fill.shader = null
        if (isNagad) {
            drawNagadSwirlWhite(canvas, cx, fabCy, fabR * 1.25f)
        } else {
            // Crisp QR icon grid
            fill.color = Color.WHITE
            val qs = fabR * 0.28f
            canvas.drawRect(RectF(cx - qs * 1.4f, fabCy - qs * 1.4f, cx - qs * 0.2f, fabCy - qs * 0.2f), fill)
            canvas.drawRect(RectF(cx + qs * 0.2f, fabCy - qs * 1.4f, cx + qs * 1.4f, fabCy - qs * 0.2f), fill)
            canvas.drawRect(RectF(cx - qs * 1.4f, fabCy + qs * 0.2f, cx - qs * 0.2f, fabCy + qs * 1.4f), fill)
            canvas.drawRect(RectF(cx + qs * 0.3f, fabCy + qs * 0.3f, cx + qs * 1.3f, fabCy + qs * 1.3f), fill)
        }

        canvas.restore()
    }

    private fun drawServiceTileIcon(
        canvas: Canvas, cx: Float, cy: Float, s: Float, idx: Int, c1: Int, c2: Int
    ) {
        val col = if (idx % 2 == 0) c1 else c2
        fill.color = withAlpha(col, 34)
        canvas.drawCircle(cx, cy, s * 0.56f, fill)
        stroke.color = col; stroke.strokeWidth = max(1.6f, s * 0.085f)
        fill.color = col
        when (idx % 6) {
            0 -> { // Send Money (৳ coin + arrows)
                canvas.drawCircle(cx + s * 0.06f, cy, s * 0.30f, stroke)
                text.textAlign = Paint.Align.CENTER; text.color = col; text.textSize = s * 0.36f
                canvas.drawText("৳", cx + s * 0.06f, cy + text.textSize * 0.34f, text)
            }
            1 -> { // Mobile Recharge
                canvas.drawRoundRect(RectF(cx - s * 0.22f, cy - s * 0.34f, cx + s * 0.22f, cy + s * 0.34f), s * 0.08f, s * 0.08f, stroke)
                canvas.drawLine(cx - s * 0.06f, cy + s * 0.22f, cx + s * 0.06f, cy + s * 0.22f, stroke)
            }
            2 -> { // Cash Out / Hand
                canvas.drawRoundRect(RectF(cx - s * 0.34f, cy - s * 0.14f, cx + s * 0.34f, cy + s * 0.24f), s * 0.07f, s * 0.07f, stroke)
                canvas.drawCircle(cx, cy + s * 0.05f, s * 0.09f, fill)
            }
            3 -> { // Shopping Bag / Payment
                canvas.drawRoundRect(RectF(cx - s * 0.28f, cy - s * 0.10f, cx + s * 0.28f, cy + s * 0.34f), s * 0.07f, s * 0.07f, stroke)
                canvas.drawArc(RectF(cx - s * 0.16f, cy - s * 0.32f, cx + s * 0.16f, cy + s * 0.06f), 180f, 180f, false, stroke)
            }
            4 -> { // Bill Pay receipt
                canvas.drawRoundRect(RectF(cx - s * 0.24f, cy - s * 0.32f, cx + s * 0.24f, cy + s * 0.32f), s * 0.06f, s * 0.06f, stroke)
                canvas.drawLine(cx - s * 0.12f, cy - s * 0.10f, cx + s * 0.12f, cy - s * 0.10f, stroke)
                canvas.drawLine(cx - s * 0.12f, cy + s * 0.08f, cx + s * 0.08f, cy + s * 0.08f, stroke)
            }
            else -> { // Add Money / Savings / Bank
                canvas.drawCircle(cx, cy + s * 0.04f, s * 0.28f, stroke)
                canvas.drawLine(cx - s * 0.12f, cy + s * 0.04f, cx + s * 0.12f, cy + s * 0.04f, stroke)
                canvas.drawLine(cx, cy - s * 0.08f, cx, cy + s * 0.16f, stroke)
            }
        }
    }

    private fun drawBkashBirdWhite(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val r = size * 0.48f
        fill.color = Color.WHITE
        // Origami bKash bird wing triangles
        val wing1 = Path().apply {
            moveTo(cx - r * 0.85f, cy - r * 0.65f)
            lineTo(cx + r * 0.15f, cy - r * 0.40f)
            lineTo(cx - r * 0.18f, cy + r * 0.22f); close()
        }
        val wing2 = Path().apply {
            moveTo(cx - r * 0.18f, cy + r * 0.22f)
            lineTo(cx + r * 0.15f, cy - r * 0.40f)
            lineTo(cx + r * 0.68f, cy + r * 0.18f); close()
        }
        val tail = Path().apply {
            moveTo(cx - r * 0.20f, cy + r * 0.20f)
            lineTo(cx + r * 0.25f, cy + r * 0.25f)
            lineTo(cx - r * 0.42f, cy + r * 0.90f); close()
        }
        val beak = Path().apply {
            moveTo(cx + r * 0.62f, cy + r * 0.02f)
            lineTo(cx + r * 0.95f, cy - r * 0.06f)
            lineTo(cx + r * 0.72f, cy + r * 0.20f); close()
        }
        canvas.drawPath(wing1, fill)
        fill.color = Color.argb(235, 255, 255, 255); canvas.drawPath(wing2, fill)
        fill.color = Color.argb(215, 255, 255, 255); canvas.drawPath(tail, fill)
        fill.color = Color.WHITE; canvas.drawPath(beak, fill)
    }

    private fun drawNagadSwirlWhite(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val r = size * 0.45f
        stroke.color = Color.WHITE; stroke.strokeWidth = max(2f, r * 0.24f)
        canvas.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), 40f, 250f, false, stroke)
        // Floating curved coin arcs
        fill.color = Color.WHITE
        canvas.drawCircle(cx, cy + r * 0.05f, r * 0.34f, fill)
        text.textAlign = Paint.Align.CENTER; text.color = 0xFFF76707.toInt(); text.textSize = r * 0.48f
        canvas.drawText("৳", cx, cy + r * 0.22f, text)
        stroke.strokeWidth = max(1.5f, r * 0.14f)
        canvas.drawArc(RectF(cx - r * 0.45f, cy - r * 1.05f, cx + r * 0.85f, cy + r * 0.15f), 205f, 80f, false, stroke)
    }

    private fun drawRocketPlaneWhite(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val r = size * 0.46f
        fill.color = Color.WHITE
        val plane = Path().apply {
            moveTo(cx + r * 0.90f, cy - r * 0.50f)
            lineTo(cx - r * 0.85f, cy + r * 0.02f)
            lineTo(cx - r * 0.15f, cy + r * 0.24f)
            lineTo(cx + r * 0.08f, cy + r * 0.88f); close()
        }
        canvas.drawPath(plane, fill)
        fill.color = 0xFF8C3494.toInt()
        val fold = Path().apply {
            moveTo(cx + r * 0.90f, cy - r * 0.50f)
            lineTo(cx - r * 0.15f, cy + r * 0.24f)
            lineTo(cx + r * 0.06f, cy + r * 0.40f); close()
        }
        canvas.drawPath(fold, fill)
    }

    private fun drawGenericPaymentCheckout(
        canvas: Canvas, cx: Float, cy: Float, boxW: Float, boxH: Float,
        activeBrand: BrandSpec, ctaText: String,
        dark: Boolean, prog: Float, t: Float, font: Typeface?
    ) {
        val w = min(boxW * 0.68f, boxH * 0.66f)
        val h = boxH * 0.96f
        val r = RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
        val cr = w * 0.14f
        val accent = activeBrand.primaryColor

        drawFrameChrome(canvas, r, cr, activeBrand.displayName, accent, dark, isPhone = true)

        val logoSize = w * 0.36f
        val logoCy = r.top + h * 0.28f
        AuthenticVectorAssets.drawOriginalBrandEmblem(canvas, cx, logoCy, logoSize, activeBrand, t, font)

        val pad = w * 0.10f
        val numRect = RectF(r.left + pad, logoCy + logoSize * 0.60f, r.right - pad, logoCy + logoSize * 0.92f)
        fill.color = if (dark) 0xFF1E293B.toInt() else 0xFFF1F5F9.toInt()
        canvas.drawRoundRect(numRect, 10f, 10f, fill)
        stroke.color = accent; stroke.strokeWidth = 2f
        canvas.drawRoundRect(numRect, 10f, 10f, stroke)
        val numStr = "017XX-XXXXXX".take((12 * ((prog - 0.1f) / 0.35f).coerceIn(0f, 1f)).toInt().coerceAtLeast(1))
        text.textAlign = Paint.Align.CENTER; text.color = if (dark) Color.WHITE else 0xFF0F172A.toInt()
        text.textSize = numRect.height() * 0.48f
        canvas.drawText(numStr, cx, numRect.centerY() + text.textSize * 0.34f, text)

        // PIN dots filling
        val pinY = numRect.bottom + h * 0.08f
        val pinCount = ((prog - 0.42f) / 0.24f * 4f).toInt().coerceIn(0, 4)
        for (i in 0..3) {
            val dx = cx + (i - 1.5f) * w * 0.13f
            fill.color = if (i < pinCount) accent else withAlpha(0xFF94A3B8.toInt(), 90)
            canvas.drawCircle(dx, pinY, w * 0.036f, fill)
        }

        // Confirm Payment button
        val done = prog >= 0.70f
        val btnRect = RectF(r.left + pad, r.bottom - h * 0.17f, r.right - pad, r.bottom - h * 0.06f)
        fill.color = if (done) 0xFF10B981.toInt() else accent
        canvas.drawRoundRect(btnRect, btnRect.height() / 2f, btnRect.height() / 2f, fill)
        text.color = Color.WHITE; text.textSize = (btnRect.height() * 0.40f).coerceAtMost(w * 0.11f)
        canvas.drawText(if (done) "✓ পেমেন্ট সফল!" else ctaText.ifBlank { "কনফার্ম করুন" }, cx, btnRect.centerY() + text.textSize * 0.34f, text)
    }

    private fun drawFrameChrome(
        canvas: Canvas, r: RectF, cr: Float, title: String, accent: Int, dark: Boolean, isPhone: Boolean
    ) {
        // Shadow
        fill.color = 0x66000000
        canvas.drawRoundRect(RectF(r.left - 2f, r.top + 8f, r.right + 2f, r.bottom + 14f), cr, cr, fill)
        // Body
        fill.color = if (dark) 0xFF0F172A.toInt() else 0xFFFFFFFF.toInt()
        canvas.drawRoundRect(r, cr, cr, fill)
        stroke.color = accent; stroke.strokeWidth = max(2.8f, min(r.width(), r.height()) * 0.018f)
        canvas.drawRoundRect(r, cr, cr, stroke)

        val headerH = r.height() * 0.14f
        fill.color = withAlpha(accent, if (dark) 52 else 28)
        canvas.drawRoundRect(RectF(r.left + 3f, r.top + 3f, r.right - 3f, r.top + headerH), cr * 0.7f, cr * 0.7f, fill)

        if (isPhone) {
            fill.color = withAlpha(if (dark) Color.WHITE else Color.BLACK, 110)
            canvas.drawRoundRect(RectF(r.centerX() - r.width() * 0.18f, r.top + headerH * 0.32f, r.centerX() + r.width() * 0.18f, r.top + headerH * 0.56f), 8f, 8f, fill)
        } else {
            val dr = headerH * 0.16f
            intArrayOf(0xFFEF4444.toInt(), 0xFFF59E0B.toInt(), 0xFF10B981.toInt()).forEachIndexed { idx, col ->
                fill.color = col
                canvas.drawCircle(r.left + headerH * (0.52f + idx * 0.42f), r.top + headerH * 0.50f, dr, fill)
            }
            val urlRect = RectF(r.left + headerH * 1.95f, r.top + headerH * 0.22f, r.right - headerH * 0.35f, r.top + headerH * 0.78f)
            fill.color = withAlpha(if (dark) Color.WHITE else 0xFF0F172A.toInt(), 26)
            canvas.drawRoundRect(urlRect, urlRect.height() / 2f, urlRect.height() / 2f, fill)
            text.textAlign = Paint.Align.CENTER
            text.color = if (dark) 0xFFE2E8F0.toInt() else 0xFF334155.toInt()
            text.textSize = (urlRect.height() * 0.52f).coerceAtMost(urlRect.width() * 0.08f)
            canvas.drawText(title, urlRect.centerX(), urlRect.centerY() + text.textSize * 0.34f, text)
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }
}
