package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.BengaliKeywordMatcher
import com.example.data.ObsidianMotionCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Exact Script-to-Logo & Semantic Topic Icon Resolver.
 *
 * CRITICAL GUARANTEE:
 * - A real company/tool logo (Perplexity, Canva, Facebook, YouTube, bKash, Nagad, ChatGPT, etc.)
 *   is ONLY returned if the script explicitly names that brand OR provides an explicit `[icon:key]` tag.
 * - NEVER falls back to a random unrelated brand logo (fixes the old `index % 27` bug).
 * - When no brand is named, returns a crisp, accurate semantic business/topic vector icon
 *   matched directly to the spoken Bengali/English words!
 */
enum class ResolvedIconKind {
    OBSIDIAN_TOOL,   // 27 exact tool/website logos in ObsidianToolIconRenderer
    SOCIAL_PLATFORM, // Facebook, YouTube, WhatsApp, TikTok, Instagram, Telegram, etc.
    PAYMENT_BRAND,   // bKash, Nagad, Rocket, Upay, Visa, Mastercard, PayPal, Binance, banks
    EXTRA_BRAND,     // ChatGPT, Gemini, Claude, Google Maps, CapCut, Midjourney, Shopify, WordPress, Figma, Notion, Excel, Daraz
    SEMANTIC_TOPIC   // Clean 2027 vector icon for business/life concepts (never a fake brand logo!)
}

data class ResolvedIcon(
    val kind: ResolvedIconKind,
    val key: String,
    val displayName: String,
    val isExplicitBrand: Boolean
)

object ExactLogoResolver {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private val rect = RectF()

    private data class BrandAlias(
        val key: String,
        val displayName: String,
        val aliases: List<String>
    )

    // Strict brand-name-only aliases for extra AI, business & local brands
    private val EXTRA_BRANDS: List<BrandAlias> = listOf(
        BrandAlias("chatgpt", "ChatGPT", listOf("chatgpt", "chat gpt", "চ্যাটজিপিটি", "চ্যাট জিপিটি", "openai", "ওপেনএআই")),
        BrandAlias("gemini", "Gemini", listOf("gemini", "জেমিনাই", "জেমিনি", "google gemini")),
        BrandAlias("claude", "Claude", listOf("claude", "ক্লড এআই", "anthropic")),
        BrandAlias("google_maps", "Google Maps", listOf("google maps", "google map", "গুগল ম্যাপ", "গুগল ম্যাপে", "গুগল ম্যাপস")),
        BrandAlias("capcut", "CapCut", listOf("capcut", "cap cut", "ক্যাপকাট")),
        BrandAlias("midjourney", "Midjourney", listOf("midjourney", "mid journey", "মিডজার্নি")),
        BrandAlias("shopify", "Shopify", listOf("shopify", "শপিফাই")),
        BrandAlias("wordpress", "WordPress", listOf("wordpress", "word press", "ওয়ার্ডপ্রেস", "ওয়ার্ডপ্রেস")),
        BrandAlias("figma", "Figma", listOf("figma", "ফিগমা")),
        BrandAlias("notion", "Notion", listOf("notion", "নোশন")),
        BrandAlias("excel", "Excel", listOf("excel", "ms excel", "এক্সেল", "স্প্রেডশিট")),
        BrandAlias("daraz", "Daraz", listOf("daraz", "দারাজ")),
        BrandAlias("fiverr", "Fiverr", listOf("fiverr", "ফাইভার")),
        BrandAlias("upwork", "Upwork", listOf("upwork", "আপওয়ার্ক", "আপওয়ার্ক")),
        BrandAlias("amazon", "Amazon", listOf("amazon", "অ্যামাজন", "আমাজন"))
    )

    // Strict brand-name-only aliases for the 27 Obsidian tool logos
    // (Removes generic words like "font", "pdf", "template", "calculator", "marketing" so wrong logos NEVER pop up!)
    private val STRICT_TOOL_BRANDS: List<BrandAlias> = listOf(
        BrandAlias("perplexity", "Perplexity", listOf("perplexity", "পারপ্লেক্সিটি")),
        BrandAlias("gemini_notebook", "NotebookLM", listOf("gemini notebook", "notebooklm", "notebook lm", "নোটবুকএলএম", "জেমিনাই নোটবুক")),
        BrandAlias("gamma", "Gamma", listOf("gamma", "গামা এআই", "গামা অ্যাপ", "gamma app", "gamma.app")),
        BrandAlias("lovable", "Lovable", listOf("lovable", "লাভেবল", "lovable.dev")),
        BrandAlias("elevenlabs", "ElevenLabs", listOf("elevenlabs", "eleven labs", "ইলেভেনল্যাবস", "ইলেভেন ল্যাবস")),
        BrandAlias("turboscribe", "TurboScribe", listOf("turboscribe", "turbo scribe", "টার্বোস্ক্রাইব")),
        BrandAlias("canva", "Canva", listOf("canva", "ক্যানভা")),
        BrandAlias("photopea", "Photopea", listOf("photopea", "ফটোপিয়া", "ফটোপিয়া")),
        BrandAlias("lipighor", "লিপিঘর", listOf("lipighor", "লিপিঘর")),
        BrandAlias("ilovepdf", "iLovePDF", listOf("ilovepdf", "i love pdf", "আইলাভপিডিএফ")),
        BrandAlias("tinywow", "TinyWow", listOf("tinywow", "tiny wow", "টাইনিওয়াও", "টাইনিওয়াও")),
        BrandAlias("cloudconvert", "CloudConvert", listOf("cloudconvert", "cloud convert", "ক্লাউডকনভার্ট")),
        BrandAlias("pairdrop", "PairDrop", listOf("pairdrop", "pair drop", "পেয়ারড্রপ", "পেয়ারড্রপ")),
        BrandAlias("hibp", "Have I Been Pwned", listOf("have i been pwned", "hibp", "হ্যাভ আই বিন পোনড")),
        BrandAlias("virustotal", "VirusTotal", listOf("virustotal", "virus total", "ভাইরাসটোটাল")),
        BrandAlias("temp_mail", "Temp Mail", listOf("temp mail", "tempmail", "টেম্প মেইল", "টেম্পমেইল")),
        BrandAlias("wayback", "Wayback Machine", listOf("wayback", "ওয়েব্যাক মেশিন", "ওয়েব্যাক মেশিন", "archive.org")),
        BrandAlias("ninite", "Ninite", listOf("ninite", "নাইনাইট")),
        BrandAlias("alternativeto", "AlternativeTo", listOf("alternativeto", "alternative to", "অল্টারনেটিভটু")),
        BrandAlias("wolfram", "Wolfram Alpha", listOf("wolfram", "উলফ্রাম", "উলফ্রাম আলফা")),
        BrandAlias("kaggle", "Kaggle", listOf("kaggle", "ক্যাগল")),
        BrandAlias("harvard_cs50", "Harvard CS50", listOf("harvard cs50", "cs50", "হার্ভার্ড সিএস৫০", "সিএস৫০")),
        BrandAlias("hubspot", "HubSpot", listOf("hubspot", "হাবস্পট")),
        BrandAlias("flowcv", "FlowCV", listOf("flowcv", "flow cv", "ফ্লোসিভি")),
        BrandAlias("shutterstock", "Shutterstock", listOf("shutterstock", "শাটারস্টক")),
        BrandAlias("envato", "Envato", listOf("envato", "এনভাটো", "themeforest")),
        BrandAlias("dribbble", "Dribbble", listOf("dribbble", "ড্রিবল"))
    )

    private data class TopicRule(
        val key: String,
        val label: String,
        val keywords: List<String>
    )

    private val TOPIC_RULES: List<TopicRule> = listOf(
        TopicRule("pharmacy", "ফার্মেসি", listOf("ফার্মেসি", "ওষুধ", "ঔষধ", "মেডিসিন", "প্যারাসিটামল", "রোগী", "প্রেসক্রিপশন", "pharmacy", "medicine", "drug", "clinic", "হাসপাতাল", "ডাক্তার", "জ্বর", "অসুখ")),
        TopicRule("grocery", "মুদি দোকান", listOf("মুদি", "চাল", "ডাল", "তেল", "লবণ", "সাবান", "টুথপেস্ট", "সুপারশপ", "বাজার", "grocery", "rice", "oil")),
        TopicRule("hardware", "হার্ডওয়্যার", listOf("হার্ডওয়্যার", "হার্ডওয়্যার", "স্যানিটারি", "ইলেকট্রিক", "স্ক্রু", "পাইপ", "কল", "ফিটিংস", "রং", "রঙ", "প্লাম্বার", "মিস্ত্রি", "hardware", "pipe", "wrench", "electric", "sanitary", "paint")),
        TopicRule("warning", "সতর্কতা", listOf("সাবধান", "ঝুঁকি", "ভুল", "নকল", "ভেজাল", "মেয়াদোত্তীর্ণ", "মেয়াদ শেষ", "বন্ধ", "ক্ষতি", "লোকসান", "হ্যাক", "ভাইরাস", "warning", "risk", "scam", "error", "mistake", "danger")),
        TopicRule("location", "লোকেশন", listOf("জায়গা", "জায়গা", "এলাকা", "লোকেশন", "ঠিকানা", "ম্যাপ", "দোকানের সামনে", "লোকেশন", "location", "map", "area", "address")),
        TopicRule("magnet", "আকর্ষণ", listOf("পুল বিজনেস", "টেনে আনে", "নিজেই আসে", "pull business", "magnet", "আকর্ষণ")),
        TopicRule("ads", "বিজ্ঞাপন", listOf("বিজ্ঞাপন", "অ্যাড", "মার্কেটিং", "প্রচার", "ক্যাম্পেইন", "অফার", "ছাড়", "ছাড়", "marketing", "ads", "boost", "discount", "campaign")),
        TopicRule("honesty", "বিশ্বাস", listOf("সততা", "বিশ্বাস", "সম্পর্ক", "গ্রাহক", "কাস্টমার", "সৎ", "honesty", "trust", "customer", "relationship")),
        TopicRule("money", "টাকা / পুঁজি", listOf("পুঁজি", "টাকা", "লাভ", "আয়", "আয়", "বাজেট", "হিসাব", "বাকি", "খাতা", "নগদ", "বিক্রি", "profit", "income", "budget", "money", "sales", "roi", "revenue", "৳", "টাকার")),
        TopicRule("growth", "গ্রোথ", listOf("গ্রোথ", "বৃদ্ধি", "সফল", "সাফল্য", "লাভজনক", "ধৈর্য", "মাস", "growth", "chart", "success", "seo", "এসইও", "র‍্যাংক")),
        TopicRule("delivery", "ডেলিভারি", listOf("ডেলিভারি", "হোম ডেলিভারি", "পার্সেল", "অর্ডার", "delivery", "parcel", "order", "courier")),
        TopicRule("clock", "সময়", listOf("রাত", "সময়", "সময়", "ঘণ্টা", "দ্রুত", "মিনিট", "বছর", "টাইম", "clock", "time", "fast", "minute", "hour")),
        TopicRule("lock", "নিরাপত্তা", listOf("নিরাপদ", "সুরক্ষা", "পাসওয়ার্ড", "লক", "লাইসেন্স", "নিয়ম", "নিয়ম", "security", "safe", "lock", "rule", "license")),
        TopicRule("key", "চাবি / কৌশল", listOf("চাবি", "কৌশল", "উপায়", "উপায়", "টিপস", "রহস্য", "সূত্র", "key", "secret", "strategy", "tip")),
        TopicRule("ai", "এআই", listOf("এআই", "ai", "অটোমেশন", "automation", "বট", "bot", "প্রম্পট", "prompt")),
        TopicRule("video", "ভিডিও", listOf("ভিডিও", "কন্টেন্ট", "এডিটিং", "থাম্বনেইল", "চ্যানেল", "video", "content", "edit", "reel")),
        TopicRule("shop", "ব্যবসা / দোকান", listOf("ব্যবসা", "দোকান", "স্টোর", "শপ", "শুরু", "ফ্যাশন", "জামা", "business", "shop", "store", "startup")),
        TopicRule("idea", "আইডিয়া", listOf("আইডিয়া", "আইডিয়া", "ধারণা", "চিন্তা", "পরিকল্পনা", "idea", "concept", "plan"))
    )

    val ALL_EXTRA_BRAND_KEYS: List<String> get() = EXTRA_BRANDS.map { it.key }
    val ALL_EXTRA_BRAND_DISPLAY: List<String> get() = EXTRA_BRANDS.map { "${it.key} (${it.displayName})" }
    val ALL_STRICT_TOOL_KEYS: List<String> get() = STRICT_TOOL_BRANDS.map { it.key }
    val ALL_TOPIC_ICON_KEYS: List<String> get() = TOPIC_RULES.map { "${it.key} (${it.label})" }


    private fun containsExactAlias(lower: String, alias: String): Boolean {
        val a = alias.lowercase().trim()
        if (a.isEmpty()) return false
        val isAscii = a.all { it.code < 128 }
        return if (isAscii) {
            if (a.contains(" ") || a.contains(".")) {
                lower.contains(a)
            } else {
                Regex("""(?<![a-z0-9])${Regex.escape(a)}(?![a-z0-9])""").containsMatchIn(lower)
            }
        } else {
            BengaliKeywordMatcher.containsSmartWord(lower, a) || lower.contains(a)
        }
    }

    /**
     * Resolves an EXACT brand logo ONLY if mentioned by name (or explicit tag).
     * Returns null if no brand name exists in the text!
     */
    fun matchStrictBrandOnly(
        text: String,
        explicitHint: String = ""
    ): ResolvedIcon? {
        val lowerHint = explicitHint.trim().lowercase()
        val lowerText = text.lowercase()

        // 1. Check explicit tag / key first (highest authority!)
        if (lowerHint.isNotBlank()) {
            EXTRA_BRANDS.firstOrNull { it.key == lowerHint || it.aliases.any { a -> containsExactAlias(lowerHint, a) } }?.let {
                return ResolvedIcon(ResolvedIconKind.EXTRA_BRAND, it.key, it.displayName, true)
            }
            STRICT_TOOL_BRANDS.firstOrNull { it.key == lowerHint || it.aliases.any { a -> containsExactAlias(lowerHint, a) } }?.let {
                return ResolvedIcon(ResolvedIconKind.OBSIDIAN_TOOL, it.key, it.displayName, true)
            }
            SocialPlatform.fromKey(lowerHint)?.let {
                return ResolvedIcon(ResolvedIconKind.SOCIAL_PLATFORM, it.key, it.displayName, true)
            }
            BangladeshiPaymentBadges.findByKey(lowerHint)?.let {
                return ResolvedIcon(ResolvedIconKind.PAYMENT_BRAND, it.key, it.displayName, true)
            }
            // Fallback lookup for explicit key in ObsidianMotionCatalog
            ObsidianMotionCatalog.ICONS.firstOrNull { it.key.equals(lowerHint, ignoreCase = true) }?.let {
                return ResolvedIcon(ResolvedIconKind.OBSIDIAN_TOOL, it.key, it.displayName, true)
            }
        }

        // 2. Check exact brand names spoken in the script (longest alias wins to prevent "gemini" beating "gemini notebook")
        val candidates = mutableListOf<Pair<Int, ResolvedIcon>>()

        // Special check: Google Maps before generic Google
        EXTRA_BRANDS.forEach { b ->
            b.aliases.forEach { alias ->
                if (containsExactAlias(lowerText, alias)) {
                    candidates.add(alias.length to ResolvedIcon(ResolvedIconKind.EXTRA_BRAND, b.key, b.displayName, true))
                }
            }
        }
        STRICT_TOOL_BRANDS.forEach { b ->
            b.aliases.forEach { alias ->
                if (containsExactAlias(lowerText, alias)) {
                    candidates.add(alias.length to ResolvedIcon(ResolvedIconKind.OBSIDIAN_TOOL, b.key, b.displayName, true))
                }
            }
        }
        SocialPlatform.entries.forEach { sp ->
            // Skip overly generic aliases like "page", "channel", "website", "browser", "inbox", "reels"
            // so normal Bengali lines don't show a wrong social logo unless the brand itself is named!
            val strictKw = sp.keywords.filterNot {
                it.lowercase() in setOf("page", "পেইজ", "channel", "চ্যানেল", "website", "ওয়েবসাইট", "ওয়েবসাইট", "browser", "ব্রাউজার", "inbox", "ইনবক্স", "dm", "reels", "রিলস", "shorts", "subscribe", "সাবস্ক্রাইব", "wa", "fb", "yt", "ig")
            }
            strictKw.forEach { kw ->
                if (containsExactAlias(lowerText, kw)) {
                    candidates.add(kw.length to ResolvedIcon(ResolvedIconKind.SOCIAL_PLATFORM, sp.key, sp.displayName, true))
                }
            }
        }
        BangladeshiPaymentBadges.BRANDS.forEach { pb ->
            // Skip "নগদ" when clearly used as "নগদ টাকা" (cash), NOT Nagad wallet!
            pb.keywords.forEach { kw ->
                val isNagadCash = pb.key == "nagad" && kw == "নগদ" &&
                    (lowerText.contains("নগদ টাকা") || lowerText.contains("নগদে") || lowerText.contains("নগদ ক্যাশ"))
                if (!isNagadCash && containsExactAlias(lowerText, kw)) {
                    candidates.add(kw.length to ResolvedIcon(ResolvedIconKind.PAYMENT_BRAND, pb.key, pb.displayName, true))
                }
            }
        }

        return candidates.maxByOrNull { it.first }?.second
    }

    /**
     * Resolves an exact brand logo if mentioned in the script, OR a matching semantic topic icon.
     * NEVER returns a random wrong company logo!
     */
    fun resolve(text: String, explicitHint: String = ""): ResolvedIcon {
        matchStrictBrandOnly(text, explicitHint)?.let { return it }

        val lower = text.lowercase()
        val bestTopic = TOPIC_RULES.firstOrNull { rule ->
            rule.keywords.any { kw ->
                val kl = kw.lowercase()
                if (kl.length <= 3 && kl.all { it.code < 128 }) {
                    containsExactAlias(lower, kl)
                } else {
                    lower.contains(kl)
                }
            }
        }
        return if (bestTopic != null) {
            ResolvedIcon(ResolvedIconKind.SEMANTIC_TOPIC, bestTopic.key, bestTopic.label, false)
        } else {
            ResolvedIcon(ResolvedIconKind.SEMANTIC_TOPIC, "idea", "", false)
        }
    }

    /**
     * Draws ALL resolved brand logos or 2027 semantic topic vector icons inside a crisp rounded tile.
     */
    fun drawResolvedIcon(
        canvas: Canvas,
        icon: ResolvedIcon,
        cx: Float,
        cy: Float,
        size: Float,
        tf: Typeface = Typeface.DEFAULT_BOLD,
        drawTileBg: Boolean = true,
        t: Float = 0f
    ) {
        when (icon.kind) {
            ResolvedIconKind.OBSIDIAN_TOOL -> {
                ObsidianToolIconRenderer.drawAppIconTile(
                    canvas = canvas,
                    iconKey = icon.key,
                    cx = cx,
                    cy = cy,
                    size = size,
                    tf = tf,
                    drawShadow = drawTileBg,
                    t = t
                )
            }
            ResolvedIconKind.SOCIAL_PLATFORM -> {
                val platform = SocialPlatform.fromKey(icon.key) ?: SocialPlatform.FACEBOOK
                if (drawTileBg) drawGlassTileFrame(canvas, cx, cy, size, platform.primaryColorHex)
                SocialBrandIcons.drawLogo(canvas, platform, cx, cy, size * 0.36f)
            }
            ResolvedIconKind.PAYMENT_BRAND -> {
                val brand = BangladeshiPaymentBadges.findByKey(icon.key)
                if (brand != null) {
                    if (drawTileBg) drawGlassTileFrame(canvas, cx, cy, size, brand.primaryHex)
                    BangladeshiPaymentBadges.drawBadge(canvas, brand, cx, cy, size * 0.84f, size * 0.56f, t)
                } else {
                    drawTopicIcon(canvas, "money", cx, cy, size, drawTileBg)
                }
            }
            ResolvedIconKind.EXTRA_BRAND -> {
                drawExtraBrandIcon(canvas, icon.key, cx, cy, size, tf, drawTileBg)
            }
            ResolvedIconKind.SEMANTIC_TOPIC -> {
                drawTopicIcon(canvas, icon.key, cx, cy, size, drawTileBg)
            }
        }
    }

    private fun drawGlassTileFrame(canvas: Canvas, cx: Float, cy: Float, size: Float, accentHex: Int) {
        val h = size * 0.5f
        val r = size * 0.24f
        p.shader = null
        p.color = Color.argb(60, Color.red(accentHex), Color.green(accentHex), Color.blue(accentHex))
        rect.set(cx - h - 2f, cy - h + 3f, cx + h + 2f, cy + h + 6f)
        canvas.drawRoundRect(rect, r, r, p)

        p.color = 0xF5FFFFFF.toInt()
        rect.set(cx - h, cy - h, cx + h, cy + h)
        canvas.drawRoundRect(rect, r, r, p)

        sp.shader = null
        sp.color = Color.argb(110, Color.red(accentHex), Color.green(accentHex), Color.blue(accentHex))
        sp.strokeWidth = (size * 0.032f).coerceAtLeast(1.2f)
        canvas.drawRoundRect(rect, r, r, sp)
    }

    private fun drawExtraBrandIcon(
        canvas: Canvas,
        key: String,
        cx: Float,
        cy: Float,
        size: Float,
        tf: Typeface,
        drawTileBg: Boolean
    ) {
        val accent = when (key) {
            "chatgpt" -> 0xFF10A37F.toInt()
            "gemini" -> 0xFF6366F1.toInt()
            "claude" -> 0xFFD97757.toInt()
            "google_maps" -> 0xFFEA4335.toInt()
            "capcut" -> 0xFF111827.toInt()
            "midjourney" -> 0xFF312E81.toInt()
            "shopify" -> 0xFF95BF47.toInt()
            "wordpress" -> 0xFF21759B.toInt()
            "figma" -> 0xFFA259FF.toInt()
            "notion" -> 0xFF111827.toInt()
            "excel" -> 0xFF1D6F42.toInt()
            "daraz" -> 0xFFF85606.toInt()
            "fiverr" -> 0xFF1DBF73.toInt()
            "upwork" -> 0xFF14A800.toInt()
            "amazon" -> 0xFFFF9900.toInt()
            else -> 0xFF00E5FF.toInt()
        }
        if (drawTileBg) drawGlassTileFrame(canvas, cx, cy, size, accent)
        val r = size * 0.30f

        when (key) {
            "chatgpt" -> {
                sp.color = 0xFF10A37F.toInt()
                sp.strokeWidth = (size * 0.055f).coerceAtLeast(1.8f)
                for (i in 0 until 6) {
                    val ang = i * (PI / 3.0)
                    val px = cx + (cos(ang) * r * 0.42f).toFloat()
                    val py = cy + (sin(ang) * r * 0.42f).toFloat()
                    canvas.drawCircle(px, py, r * 0.42f, sp)
                }
            }
            "gemini" -> {
                path.reset()
                path.moveTo(cx, cy - r)
                path.quadTo(cx + r * 0.16f, cy - r * 0.16f, cx + r, cy)
                path.quadTo(cx + r * 0.16f, cy + r * 0.16f, cx, cy + r)
                path.quadTo(cx - r * 0.16f, cy + r * 0.16f, cx - r, cy)
                path.quadTo(cx - r * 0.16f, cy - r * 0.16f, cx, cy - r)
                path.close()
                p.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r,
                    intArrayOf(0xFF4285F4.toInt(), 0xFF9B72CB.toInt(), 0xFFD96570.toInt()),
                    null, Shader.TileMode.CLAMP)
                canvas.drawPath(path, p)
                p.shader = null
            }
            "google_maps" -> {
                // Classic red/yellow/blue/green map pin
                path.reset()
                path.moveTo(cx, cy + r * 1.05f)
                path.cubicTo(cx - r * 0.9f, cy + r * 0.15f, cx - r * 0.85f, cy - r * 0.95f, cx, cy - r * 0.95f)
                path.cubicTo(cx + r * 0.85f, cy - r * 0.95f, cx + r * 0.9f, cy + r * 0.15f, cx, cy + r * 1.05f)
                path.close()
                p.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r,
                    intArrayOf(0xFFEA4335.toInt(), 0xFFFBBC05.toInt(), 0xFF34A853.toInt()),
                    null, Shader.TileMode.CLAMP)
                canvas.drawPath(path, p)
                p.shader = null
                p.color = Color.WHITE
                canvas.drawCircle(cx, cy - r * 0.25f, r * 0.34f, p)
            }
            "figma" -> {
                val c = r * 0.36f
                val colors = listOf(0xFFF24E1E.toInt(), 0xFFFF7262.toInt(), 0xFFA259FF.toInt(), 0xFF1ABCFE.toInt(), 0xFF0ACF83.toInt())
                p.shader = null
                p.color = colors[0]; canvas.drawCircle(cx - c * 0.85f, cy - c * 1.25f, c * 0.78f, p)
                p.color = colors[1]; canvas.drawCircle(cx + c * 0.85f, cy - c * 1.25f, c * 0.78f, p)
                p.color = colors[2]; canvas.drawCircle(cx - c * 0.85f, cy, c * 0.78f, p)
                p.color = colors[3]; canvas.drawCircle(cx + c * 0.85f, cy, c * 0.78f, p)
                p.color = colors[4]; canvas.drawCircle(cx - c * 0.85f, cy + c * 1.25f, c * 0.78f, p)
            }
            else -> {
                // Crisp high-contrast monogram badge using real brand color
                val mono = when (key) {
                    "claude" -> "C"
                    "capcut" -> "CC"
                    "midjourney" -> "MJ"
                    "shopify" -> "S"
                    "wordpress" -> "W"
                    "notion" -> "N"
                    "excel" -> "X"
                    "daraz" -> "D"
                    "fiverr" -> "fi"
                    "upwork" -> "Up"
                    "amazon" -> "a"
                    else -> key.take(2).uppercase()
                }
                p.shader = null
                p.color = accent
                canvas.drawCircle(cx, cy, r * 1.06f, p)
                p.color = Color.WHITE
                p.typeface = tf
                p.isFakeBoldText = true
                p.textAlign = Paint.Align.CENTER
                p.textSize = if (mono.length > 1) r * 0.92f else r * 1.2f
                canvas.drawText(mono, cx, cy + p.textSize * 0.35f, p)
            }
        }
    }

    private fun drawTopicIcon(
        canvas: Canvas,
        topicKey: String,
        cx: Float,
        cy: Float,
        size: Float,
        drawTileBg: Boolean
    ) {
        val (c1, c2) = when (topicKey) {
            "pharmacy" -> 0xFF06D6A0.toInt() to 0xFF00B4D8.toInt()
            "grocery" -> 0xFFF59E0B.toInt() to 0xFFFF6B35.toInt()
            "hardware" -> 0xFF60A5FA.toInt() to 0xFF6366F1.toInt()
            "warning" -> 0xFFFF4D6D.toInt() to 0xFFFF8C42.toInt()
            "location" -> 0xFF38BDF8.toInt() to 0xFF8B5CF6.toInt()
            "magnet" -> 0xFFFB7185.toInt() to 0xFFEC4899.toInt()
            "ads" -> 0xFFF472B6.toInt() to 0xFF8B5CF6.toInt()
            "honesty" -> 0xFF10F5A0.toInt() to 0xFF06B6D4.toInt()
            "money" -> 0xFFFBBF24.toInt() to 0xFF10F5A0.toInt()
            "growth" -> 0xFF00E5FF.toInt() to 0xFF10F5A0.toInt()
            "delivery" -> 0xFF38BDF8.toInt() to 0xFF22C55E.toInt()
            "lock" -> 0xFF8B5CF6.toInt() to 0xFF00E5FF.toInt()
            "key" -> 0xFFFBBF24.toInt() to 0xFFF97316.toInt()
            "ai" -> 0xFF8B5CF6.toInt() to 0xFF00E5FF.toInt()
            "video" -> 0xFFFF4D6D.toInt() to 0xFF8B5CF6.toInt()
            else -> 0xFF00E5FF.toInt() to 0xFF8B5CF6.toInt()
        }

        if (drawTileBg) {
            val h = size * 0.5f
            val r = size * 0.25f
            rect.set(cx - h, cy - h, cx + h, cy + h)
            p.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, c1, c2, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(rect, r, r, p)
            p.shader = null
            sp.color = 0x55FFFFFF
            sp.strokeWidth = (size * 0.03f).coerceAtLeast(1.2f)
            canvas.drawRoundRect(rect, r, r, sp)
        }

        val r = size * 0.26f
        p.shader = null
        p.color = Color.WHITE
        sp.color = Color.WHITE
        sp.strokeWidth = (size * 0.06f).coerceAtLeast(2f)

        when (topicKey) {
            "pharmacy" -> {
                // Crisp pill capsule + medical cross
                rect.set(cx - r * 0.34f, cy - r * 0.92f, cx + r * 0.34f, cy + r * 0.92f)
                canvas.drawRoundRect(rect, r * 0.34f, r * 0.34f, p)
                rect.set(cx - r * 0.92f, cy - r * 0.34f, cx + r * 0.92f, cy + r * 0.34f)
                canvas.drawRoundRect(rect, r * 0.34f, r * 0.34f, p)
            }
            "grocery" -> {
                // Shopping cart
                path.reset()
                path.moveTo(cx - r, cy - r * 0.65f)
                path.lineTo(cx - r * 0.58f, cy - r * 0.65f)
                path.lineTo(cx - r * 0.28f, cy + r * 0.35f)
                path.lineTo(cx + r * 0.78f, cy + r * 0.35f)
                path.lineTo(cx + r, cy - r * 0.42f)
                path.lineTo(cx - r * 0.48f, cy - r * 0.42f)
                canvas.drawPath(path, sp)
                canvas.drawCircle(cx - r * 0.2f, cy + r * 0.72f, r * 0.2f, p)
                canvas.drawCircle(cx + r * 0.62f, cy + r * 0.72f, r * 0.2f, p)
            }
            "hardware" -> {
                // Diagonal wrench
                canvas.drawLine(cx - r * 0.75f, cy + r * 0.75f, cx + r * 0.52f, cy - r * 0.52f, sp)
                canvas.drawCircle(cx + r * 0.58f, cy - r * 0.58f, r * 0.42f, sp)
                canvas.drawCircle(cx - r * 0.72f, cy + r * 0.72f, r * 0.22f, p)
            }
            "warning" -> {
                path.reset()
                path.moveTo(cx, cy - r)
                path.lineTo(cx + r * 1.05f, cy + r * 0.85f)
                path.lineTo(cx - r * 1.05f, cy + r * 0.85f)
                path.close()
                canvas.drawPath(path, sp)
                canvas.drawLine(cx, cy - r * 0.25f, cx, cy + r * 0.32f, sp)
                canvas.drawCircle(cx, cy + r * 0.58f, r * 0.1f, p)
            }
            "location" -> {
                path.reset()
                path.moveTo(cx, cy + r)
                path.cubicTo(cx - r * 0.9f, cy + r * 0.1f, cx - r * 0.85f, cy - r * 0.95f, cx, cy - r * 0.95f)
                path.cubicTo(cx + r * 0.85f, cy - r * 0.95f, cx + r * 0.9f, cy + r * 0.1f, cx, cy + r)
                path.close()
                canvas.drawPath(path, p)
                p.color = c1
                canvas.drawCircle(cx, cy - r * 0.22f, r * 0.34f, p)
            }
            "magnet" -> {
                rect.set(cx - r * 0.65f, cy - r * 0.55f, cx + r * 0.65f, cy + r * 0.85f)
                canvas.drawArc(rect, 0f, 180f, false, sp)
                canvas.drawLine(cx - r * 0.65f, cy - r * 0.7f, cx - r * 0.65f, cy + r * 0.15f, sp)
                canvas.drawLine(cx + r * 0.65f, cy - r * 0.7f, cx + r * 0.65f, cy + r * 0.15f, sp)
            }
            "ads" -> {
                // Megaphone
                path.reset()
                path.moveTo(cx - r * 0.85f, cy - r * 0.25f)
                path.lineTo(cx + r * 0.7f, cy - r * 0.8f)
                path.lineTo(cx + r * 0.7f, cy + r * 0.6f)
                path.lineTo(cx - r * 0.85f, cy + r * 0.2f)
                path.close()
                canvas.drawPath(path, sp)
                canvas.drawLine(cx - r * 0.45f, cy + r * 0.22f, cx - r * 0.2f, cy + r * 0.82f, sp)
            }
            "money" -> {
                p.textAlign = Paint.Align.CENTER
                p.textSize = r * 1.9f
                p.isFakeBoldText = true
                canvas.drawText("৳", cx, cy + r * 0.65f, p)
            }
            "growth" -> {
                path.reset()
                path.moveTo(cx - r * 0.85f, cy + r * 0.65f)
                path.lineTo(cx - r * 0.2f, cy + r * 0.1f)
                path.lineTo(cx + r * 0.22f, cy + r * 0.35f)
                path.lineTo(cx + r * 0.85f, cy - r * 0.65f)
                canvas.drawPath(path, sp)
                canvas.drawCircle(cx + r * 0.85f, cy - r * 0.65f, r * 0.18f, p)
            }
            "lock" -> {
                rect.set(cx - r * 0.7f, cy - r * 0.1f, cx + r * 0.7f, cy + r * 0.85f)
                canvas.drawRoundRect(rect, r * 0.2f, r * 0.2f, p)
                rect.set(cx - r * 0.42f, cy - r * 0.85f, cx + r * 0.42f, cy + r * 0.05f)
                canvas.drawArc(rect, 180f, 180f, false, sp)
            }
            "key" -> {
                canvas.drawCircle(cx - r * 0.35f, cy, r * 0.42f, sp)
                canvas.drawLine(cx + r * 0.08f, cy, cx + r * 0.9f, cy, sp)
                canvas.drawLine(cx + r * 0.55f, cy, cx + r * 0.55f, cy + r * 0.4f, sp)
                canvas.drawLine(cx + r * 0.86f, cy, cx + r * 0.86f, cy + r * 0.35f, sp)
            }
            "clock" -> {
                canvas.drawCircle(cx, cy, r * 0.85f, sp)
                canvas.drawLine(cx, cy, cx, cy - r * 0.48f, sp)
                canvas.drawLine(cx, cy, cx + r * 0.38f, cy + r * 0.2f, sp)
            }
            "honesty" -> {
                path.reset()
                path.moveTo(cx, cy - r * 0.9f)
                path.lineTo(cx + r * 0.75f, cy - r * 0.52f)
                path.lineTo(cx + r * 0.72f, cy + r * 0.18f)
                path.quadTo(cx + r * 0.48f, cy + r * 0.78f, cx, cy + r)
                path.quadTo(cx - r * 0.48f, cy + r * 0.78f, cx - r * 0.72f, cy + r * 0.18f)
                path.lineTo(cx - r * 0.75f, cy - r * 0.52f)
                path.close()
                canvas.drawPath(path, sp)
                path.reset()
                path.moveTo(cx - r * 0.32f, cy + r * 0.05f)
                path.lineTo(cx - r * 0.05f, cy + r * 0.34f)
                path.lineTo(cx + r * 0.38f, cy - r * 0.22f)
                canvas.drawPath(path, sp)
            }
            "delivery" -> {
                rect.set(cx - r * 0.85f, cy - r * 0.52f, cx + r * 0.22f, cy + r * 0.42f)
                canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, sp)
                rect.set(cx + r * 0.22f, cy - r * 0.15f, cx + r * 0.9f, cy + r * 0.42f)
                canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, sp)
                canvas.drawCircle(cx - r * 0.45f, cy + r * 0.62f, r * 0.22f, p)
                canvas.drawCircle(cx + r * 0.55f, cy + r * 0.62f, r * 0.22f, p)
            }
            "shop" -> {
                rect.set(cx - r * 0.75f, cy - r * 0.2f, cx + r * 0.75f, cy + r * 0.8f)
                canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, sp)
                path.reset()
                path.moveTo(cx - r * 0.95f, cy - r * 0.2f)
                path.lineTo(cx - r * 0.65f, cy - r * 0.75f)
                path.lineTo(cx + r * 0.65f, cy - r * 0.75f)
                path.lineTo(cx + r * 0.95f, cy - r * 0.2f)
                path.close()
                canvas.drawPath(path, p)
            }
            "ai" -> {
                // 4-point neural spark
                path.reset()
                path.moveTo(cx, cy - r)
                path.quadTo(cx + r * 0.18f, cy - r * 0.18f, cx + r, cy)
                path.quadTo(cx + r * 0.18f, cy + r * 0.18f, cx, cy + r)
                path.quadTo(cx - r * 0.18f, cy + r * 0.18f, cx - r, cy)
                path.quadTo(cx - r * 0.18f, cy - r * 0.18f, cx, cy - r)
                path.close()
                canvas.drawPath(path, p)
            }
            "video" -> {
                path.reset()
                path.moveTo(cx - r * 0.48f, cy - r * 0.65f)
                path.lineTo(cx + r * 0.68f, cy)
                path.lineTo(cx - r * 0.48f, cy + r * 0.65f)
                path.close()
                canvas.drawPath(path, p)
            }
            else -> {
                // Clean lightbulb
                canvas.drawCircle(cx, cy - r * 0.18f, r * 0.56f, sp)
                canvas.drawLine(cx - r * 0.28f, cy + r * 0.55f, cx + r * 0.28f, cy + r * 0.55f, sp)
                canvas.drawLine(cx - r * 0.2f, cy + r * 0.82f, cx + r * 0.2f, cy + r * 0.82f, sp)
            }
        }
    }
}
