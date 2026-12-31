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

    // Strict brand-name-only aliases (including alternate spellings, phonetic variants & domains!)
    private val EXTRA_BRANDS: List<BrandAlias> = listOf(
        BrandAlias("chatgpt", "ChatGPT", listOf("chatgpt", "chat gpt", "chatgpt.com", "gpt-4", "gpt4", "চ্যাটজিপিটি", "চ্যাট জিপিটি", "চেটজিপিটি", "চেট জিপিটি", "openai", "ওপেনএআই")),
        BrandAlias("gemini", "Gemini", listOf("gemini", "gemini.google", "জেমিনাই", "জেমিনি", "jemini", "google gemini", "জেমিনী")),
        BrandAlias("claude", "Claude", listOf("claude", "claude.ai", "claude ai", "ক্লড", "ক্লোড", "ক্লাউড এআই", "ক্লড এআই", "anthropic", "অ্যানথ্রপিক", "এনথ্রপিক")),
        BrandAlias("google_maps", "Google Maps", listOf("google maps", "google map", "gmaps", "গুগল ম্যাপ", "গুগোল ম্যাপ", "গুগল ম্যাপে", "গুগল ম্যাপস")),
        BrandAlias("gmail", "Gmail", listOf("gmail", "gmail.com", "জিমেইল", "জি মেইল", "জি-মেইল", "গুগল মেইল")),
        BrandAlias("playstore", "Play Store", listOf("play store", "playstore", "google play", "app store", "appstore", "প্লে স্টোর", "প্লেস্টোর", "অ্যাপ স্টোর", "এপ স্টোর")),
        BrandAlias("capcut", "CapCut", listOf("capcut", "cap cut", "ক্যাপকাট", "ক্যাপ কাট", "কেপকাট")),
        BrandAlias("premiere", "Premiere Pro", listOf("premiere pro", "premiere", "প্রিমিয়ার প্রো", "প্রিমিয়ার প্রো", "প্রিমিয়ার")),
        BrandAlias("davinci", "DaVinci Resolve", listOf("davinci resolve", "davinci", "দাভিঞ্চি", "ডাভিঞ্চি")),
        BrandAlias("midjourney", "Midjourney", listOf("midjourney", "mid journey", "মিডজার্নি", "মিড জার্নি")),
        BrandAlias("github", "GitHub", listOf("github", "git hub", "গিটহাব", "গিট হাব")),
        BrandAlias("shopify", "Shopify", listOf("shopify", "শপিফাই", "সপিফাই")),
        BrandAlias("wordpress", "WordPress", listOf("wordpress", "word press", "ওয়ার্ডপ্রেস", "ওয়ার্ডপ্রেস", "ওযার্ডপ্রেস")),
        BrandAlias("figma", "Figma", listOf("figma", "ফিগমা")),
        BrandAlias("notion", "Notion", listOf("notion", "নোশন", "নেশন অ্যাপ")),
        BrandAlias("excel", "Excel", listOf("excel", "ms excel", "google sheets", "এক্সেল", "স্প্রেডশিট", "গুগল শিট")),
        BrandAlias("daraz", "Daraz", listOf("daraz", "দারাজ")),
        BrandAlias("fiverr", "Fiverr", listOf("fiverr", "ফাইভার", "ফাইবার")),
        BrandAlias("upwork", "Upwork", listOf("upwork", "আপওয়ার্ক", "আপওয়ার্ক")),
        BrandAlias("amazon", "Amazon", listOf("amazon", "অ্যামাজন", "আমাজন", "এ্যামাজন")),
        BrandAlias("copilot", "Copilot", listOf("copilot", "microsoft copilot", "কোপাইলট", "মাইক্রোসফট কোপাইলট")),
        BrandAlias("meta_ai", "Meta AI", listOf("meta ai", "meta.ai", "মেটা এআই", "মেটা এ আই")),
        BrandAlias("grok", "Grok", listOf("grok", "xai grok", "xai", "গ্রোক", "গ্রোক এআই")),
        BrandAlias("deepseek", "DeepSeek", listOf("deepseek", "deep seek", "ডিপসিক", "ডিপ সিক")),
        BrandAlias("huggingface", "Hugging Face", listOf("huggingface", "hugging face", "হাগিংফেস", "হাগিং ফেস")),
        BrandAlias("deepl", "DeepL", listOf("deepl", "deep l", "ডিপএল")),
        BrandAlias("runway", "Runway Gen-3", listOf("runway gen-3", "runway gen3", "runwayml", "runway", "রানওয়ে", "রানওয়ে")),
        BrandAlias("stripe", "Stripe", listOf("stripe", "স্ট্রাইপ")),
        BrandAlias("payoneer", "Payoneer", listOf("payoneer", "পেওনিয়ার", "পেওনিয়ার")),
        BrandAlias("pathao", "Pathao", listOf("pathao", "পাঠাও")),
        BrandAlias("foodpanda", "foodpanda", listOf("foodpanda", "food panda", "ফুডপান্ডা")),
        BrandAlias("chaldal", "Chaldal", listOf("chaldal", "চালডাল")),
        BrandAlias("aliexpress", "AliExpress", listOf("aliexpress", "alibaba", "আলিএক্সপ্রেস", "আলিবাবা")),
        BrandAlias("meta", "Meta", listOf("meta", "মেটা")),
        BrandAlias("microsoft", "Microsoft", listOf("microsoft", "মাইক্রোসফট")),
        BrandAlias("apple", "Apple", listOf("apple", "অ্যাপল")),
        BrandAlias("tesla", "Tesla", listOf("tesla", "টেসলা")),
        BrandAlias("samsung", "Samsung", listOf("samsung", "স্যামসাং")),
        BrandAlias("wifi", "Wi-Fi", listOf("wi-fi", "wifi", "ওয়াইফাই", "ওয়াইফাই", "ওয়াই-ফাই", "ওয়াই-ফাই"))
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
        BrandAlias("canva", "Canva", listOf("canva", "canva.com", "ক্যানভা", "কানভা", "ক্যানবা")),
        BrandAlias("photopea", "Photopea", listOf("photopea", "ফটোপিয়া", "ফটোপিয়া", "ফোটোপিয়া")),
        BrandAlias("lipighor", "লিপিঘর", listOf("lipighor", "লিপিঘর", "লিপি ঘর")),
        BrandAlias("ilovepdf", "iLovePDF", listOf("ilovepdf", "i love pdf", "আইলাভপিডিএফ", "আই লাভ পিডিএফ")),
        BrandAlias("tinywow", "TinyWow", listOf("tinywow", "tiny wow", "টাইনিওয়াও", "টাইনিওয়াও")),
        BrandAlias("cloudconvert", "CloudConvert", listOf("cloudconvert", "cloud convert", "ক্লাউডকনভার্ট")),
        BrandAlias("pairdrop", "PairDrop", listOf("pairdrop", "pair drop", "পেয়ারড্রপ", "পেয়ারড্রপ")),
        BrandAlias("hibp", "Have I Been Pwned", listOf("have i been pwned", "hibp", "হ্যাভ আই বিন পোনড")),
        BrandAlias("virustotal", "VirusTotal", listOf("virustotal", "virus total", "ভাইরাসটোটাল", "ভাইরাস টোটাল")),
        BrandAlias("temp_mail", "Temp Mail", listOf("temp mail", "tempmail", "temp-mail", "temp-inbox", "temp inbox", "টেম্প মেইল", "টেম্পমেইল", "টেম্পোরারি জিমেইল", "টেম্পোরারি ইমেইল", "টেম্পোরারি মেইল", "ডিসপোজেবল ইমেইল")),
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


    private val SOCIAL_EXTRA_ALIASES: List<Pair<String, String>> = listOf(
        "পেজবুক" to "facebook", "ফেজবুক" to "facebook", "ফেসবুকে" to "facebook", "ফেইসবুকে" to "facebook",
        "ফেসবুক পেজ" to "facebook", "ফেসবুক পেইজ" to "facebook", "facebook.com" to "facebook", "fb.com" to "facebook",
        "ইউটিউভ" to "youtube", "ইউটিউবে" to "youtube", "ইউটুব" to "youtube", "youtube.com" to "youtube", "youtu.be" to "youtube",
        "গুগোল" to "google", "গুগুল" to "google", "গুগলে" to "google", "গুগোলে" to "google", "google.com" to "google",
        "হোয়াটসআপ" to "whatsapp", "হোয়াটসআপ" to "whatsapp", "ওয়াটসআপ" to "whatsapp", "হোয়াটসঅ্যাপে" to "whatsapp",
        "ইনষ্টাগ্রাম" to "instagram", "ইন্সটাগ্রামে" to "instagram", "ইনস্টাগ্রামে" to "instagram", "instagram.com" to "instagram",
        "মেসেঞ্জারে" to "messenger", "ম্যাসেঞ্জার" to "messenger", "মেসেঞ্জার" to "messenger",
        "টিকটকে" to "tiktok", "টেলিগ্রামে" to "telegram", "লিংকডইনে" to "linkedin",
        "রেডিটে" to "reddit", "ডিসকর্ডে" to "discord", "ভাইবারে" to "viber",
        "ইমোতে" to "imo", "স্কাইপে" to "skype", "জুম মিটিংয়ে" to "zoom",
        "ফেসটাইমে" to "facetime", "সিগন্যালে" to "signal", "লাইন অ্যাপ" to "line"
    )

    private fun normalizeBrandText(raw: String): String = raw.lowercase()
        .replace("\u200C", "").replace("\u200D", "")
        .replace("য়", "য়").replace("ড়", "ড়").replace("ঢ়", "ঢ়")
        .replace("ী", "ি").replace("ূ", "ু")

    private fun containsExactAlias(lower: String, alias: String): Boolean {
        val normText = normalizeBrandText(lower)
        val a = normalizeBrandText(alias.trim())
        if (a.isEmpty()) return false
        val isAscii = a.all { it.code < 128 }
        return if (isAscii) {
            if (a.contains(" ") || a.contains(".") || a.contains("-")) {
                normText.contains(a)
            } else {
                Regex("""(?<![a-z0-9])${Regex.escape(a)}(?![a-z0-9])""").containsMatchIn(normText)
            }
        } else {
            BengaliKeywordMatcher.containsSmartWord(normText, a) || normText.contains(a)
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
            val strictKw = sp.keywords.filterNot {
                it.lowercase() in setOf("page", "পেইজ", "channel", "চ্যানেল", "website", "ওয়েবসাইট", "ওয়েবসাইট", "browser", "ব্রাউজার", "inbox", "ইনবক্স", "dm", "reels", "রিলস", "shorts", "subscribe", "সাবস্ক্রাইব", "wa", "fb", "yt", "ig")
            }
            strictKw.forEach { kw ->
                if (containsExactAlias(lowerText, kw)) {
                    candidates.add(kw.length to ResolvedIcon(ResolvedIconKind.SOCIAL_PLATFORM, sp.key, sp.displayName, true))
                }
            }
        }
        SOCIAL_EXTRA_ALIASES.forEach { (alias, spKey) ->
            if (containsExactAlias(lowerText, alias)) {
                SocialPlatform.fromKey(spKey)?.let { sp ->
                    candidates.add(alias.length to ResolvedIcon(ResolvedIconKind.SOCIAL_PLATFORM, sp.key, sp.displayName, true))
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
                    if (drawTileBg) {
                        BangladeshiPaymentBadges.drawCleanLogoMark(canvas, brand, cx, cy, size * 0.48f)
                    } else {
                        BangladeshiPaymentBadges.drawCleanLogoMark(canvas, brand, cx, cy, size * 0.46f)
                    }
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
            "gmail" -> 0xFFEA4335.toInt()
            "playstore" -> 0xFF00C896.toInt()
            "premiere" -> 0xFF9999FF.toInt()
            "davinci" -> 0xFF38BDF8.toInt()
            "github" -> 0xFF181717.toInt()
            "wifi" -> 0xFF00E5FF.toInt()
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
            "copilot" -> 0xFF0EA5E9.toInt()
            "meta_ai" -> 0xFF2563EB.toInt()
            "grok" -> 0xFF111827.toInt()
            "deepseek" -> 0xFF4D6BFE.toInt()
            "huggingface" -> 0xFFFACC15.toInt()
            "deepl" -> 0xFF0F2B46.toInt()
            "runway" -> 0xFF7C3AED.toInt()
            "stripe" -> 0xFF635BFF.toInt()
            "payoneer" -> 0xFFFF4800.toInt()
            "pathao" -> 0xFFE63946.toInt()
            "foodpanda" -> 0xFFD70F64.toInt()
            "chaldal" -> 0xFFFACC15.toInt()
            "aliexpress" -> 0xFFFF4747.toInt()
            else -> 0xFF00E5FF.toInt()
        }
        if (drawTileBg) drawGlassTileFrame(canvas, cx, cy, size, accent)
        val r = size * 0.30f

        when (key) {
            "claude" -> {
                // Iconic 12-ray terracotta starburst mark
                sp.shader = null
                sp.color = 0xFFD97757.toInt()
                sp.strokeWidth = (size * 0.068f).coerceAtLeast(2.2f)
                val rays = 12
                for (i in 0 until rays) {
                    val ang = i * (2.0 * PI / rays) + 0.14
                    val innerR = r * 0.18f
                    val outerR = r * (if (i % 2 == 0) 1.04f else 0.78f)
                    canvas.drawLine(
                        cx + (cos(ang) * innerR).toFloat(), cy + (sin(ang) * innerR).toFloat(),
                        cx + (cos(ang) * outerR).toFloat(), cy + (sin(ang) * outerR).toFloat(), sp
                    )
                }
                p.shader = null
                p.color = 0xFFD97757.toInt()
                canvas.drawCircle(cx, cy, r * 0.24f, p)
            }
            "gmail" -> {
                val gw = r * 1.06f
                val gh = r * 0.76f
                sp.shader = null
                sp.strokeWidth = (size * 0.09f).coerceAtLeast(2.4f)
                sp.color = 0xFF4285F4.toInt()
                canvas.drawLine(cx - gw, cy + gh * 0.8f, cx - gw, cy - gh * 0.7f, sp)
                sp.color = 0xFF34A853.toInt()
                canvas.drawLine(cx + gw, cy + gh * 0.8f, cx + gw, cy - gh * 0.7f, sp)
                sp.color = 0xFFEA4335.toInt()
                canvas.drawLine(cx - gw, cy - gh * 0.72f, cx, cy + gh * 0.12f, sp)
                sp.color = 0xFFFBBC05.toInt()
                canvas.drawLine(cx + gw, cy - gh * 0.72f, cx, cy + gh * 0.12f, sp)
            }
            "playstore" -> {
                path.reset()
                path.moveTo(cx - r * 0.72f, cy - r * 0.88f)
                path.lineTo(cx + r * 0.92f, cy)
                path.lineTo(cx - r * 0.72f, cy + r * 0.88f)
                path.close()
                p.shader = LinearGradient(
                    cx - r, cy - r, cx + r, cy + r,
                    intArrayOf(0xFF00D2FF.toInt(), 0xFF00F076.toInt(), 0xFFFFD400.toInt(), 0xFFFF3A44.toInt()),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawPath(path, p)
                p.shader = null
            }
            "wifi" -> {
                sp.shader = null
                sp.color = 0xFF00B4D8.toInt()
                sp.strokeWidth = (size * 0.068f).coerceAtLeast(2f)
                listOf(r * 0.95f, r * 0.65f, r * 0.36f).forEach { arcR ->
                    rect.set(cx - arcR, cy + r * 0.42f - arcR * 1.45f, cx + arcR, cy + r * 0.42f + arcR * 0.55f)
                    canvas.drawArc(rect, 218f, 104f, false, sp)
                }
                p.shader = null
                p.color = 0xFF00B4D8.toInt()
                canvas.drawCircle(cx, cy + r * 0.56f, r * 0.16f, p)
            }
            "github" -> {
                p.shader = null
                p.color = 0xFF181717.toInt()
                canvas.drawCircle(cx, cy, r * 0.98f, p)
                p.color = Color.WHITE
                canvas.drawCircle(cx, cy - r * 0.04f, r * 0.58f, p)
                path.reset()
                path.moveTo(cx - r * 0.5f, cy - r * 0.25f)
                path.lineTo(cx - r * 0.52f, cy - r * 0.72f)
                path.lineTo(cx - r * 0.14f, cy - r * 0.48f)
                path.close()
                canvas.drawPath(path, p)
                path.reset()
                path.moveTo(cx + r * 0.5f, cy - r * 0.25f)
                path.lineTo(cx + r * 0.52f, cy - r * 0.72f)
                path.lineTo(cx + r * 0.14f, cy - r * 0.48f)
                path.close()
                canvas.drawPath(path, p)
                p.color = 0xFF181717.toInt()
                canvas.drawCircle(cx - r * 0.2f, cy - r * 0.05f, r * 0.09f, p)
                canvas.drawCircle(cx + r * 0.2f, cy - r * 0.05f, r * 0.09f, p)
            }
            "premiere" -> {
                rect.set(cx - r * 0.98f, cy - r * 0.98f, cx + r * 0.98f, cy + r * 0.98f)
                p.shader = null
                p.color = 0xFF00005B.toInt()
                canvas.drawRoundRect(rect, r * 0.28f, r * 0.28f, p)
                sp.shader = null
                sp.color = 0xFF9999FF.toInt()
                sp.strokeWidth = (size * 0.04f).coerceAtLeast(1.4f)
                canvas.drawRoundRect(rect, r * 0.28f, r * 0.28f, sp)
                p.color = 0xFF9999FF.toInt()
                p.typeface = tf; p.isFakeBoldText = true; p.textAlign = Paint.Align.CENTER
                p.textSize = r * 1.05f
                canvas.drawText("Pr", cx, cy + p.textSize * 0.34f, p)
            }
            "davinci" -> {
                p.shader = null
                val dr = r * 0.36f
                p.color = 0xFF00D4FF.toInt(); canvas.drawCircle(cx, cy - dr * 1.05f, dr * 0.92f, p)
                p.color = 0xFFFF3E6C.toInt(); canvas.drawCircle(cx - dr * 0.95f, cy + dr * 0.65f, dr * 0.92f, p)
                p.color = 0xFF34F5B0.toInt(); canvas.drawCircle(cx + dr * 0.95f, cy + dr * 0.65f, dr * 0.92f, p)
            }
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
            "capcut" -> {
                // Iconic black rounded square with white scissor/ribbon hourglass cross
                val hs = r * 1.02f
                rect.set(cx - hs, cy - hs, cx + hs, cy + hs)
                p.shader = null
                p.color = 0xFF111827.toInt()
                canvas.drawRoundRect(rect, r * 0.34f, r * 0.34f, p)
                sp.shader = null
                sp.color = Color.WHITE
                sp.strokeWidth = (size * 0.068f).coerceAtLeast(2.2f)
                val x1 = cx - r * 0.56f; val x2 = cx + r * 0.56f
                val y1 = cy - r * 0.42f; val y2 = cy + r * 0.42f
                // Upper bowtie line
                canvas.drawLine(x1, y1, x2, y2, sp)
                canvas.drawLine(x1, y2, x2, y1, sp)
                // Inner ribbon bars
                sp.strokeWidth = (size * 0.048f).coerceAtLeast(1.8f)
                canvas.drawLine(x1, y1, cx - r * 0.14f, y1, sp)
                canvas.drawLine(x1, y2, cx - r * 0.14f, y2, sp)
            }
            "shopify" -> {
                // Iconic Shopify green shopping bag with curved handle and crisp bold 'S'
                p.shader = null
                sp.shader = null
                // Bag handle arch
                sp.color = 0xFF5E8E3E.toInt()
                sp.strokeWidth = (size * 0.052f).coerceAtLeast(1.8f)
                rect.set(cx - r * 0.32f, cy - r * 0.98f, cx + r * 0.32f, cy - r * 0.28f)
                canvas.drawArc(rect, 180f, 180f, false, sp)
                // Bag trapezoid body
                path.reset()
                path.moveTo(cx - r * 0.62f, cy - r * 0.52f)
                path.lineTo(cx + r * 0.46f, cy - r * 0.56f)
                path.lineTo(cx + r * 0.72f, cy + r * 0.86f)
                path.lineTo(cx - r * 0.78f, cy + r * 0.90f)
                path.close()
                p.color = 0xFF95BF47.toInt()
                canvas.drawPath(path, p)
                // Right shaded fold
                path.reset()
                path.moveTo(cx + r * 0.46f, cy - r * 0.56f)
                path.lineTo(cx + r * 0.72f, cy + r * 0.86f)
                path.lineTo(cx + r * 0.26f, cy + r * 0.88f)
                path.lineTo(cx + r * 0.20f, cy - r * 0.55f)
                path.close()
                p.color = 0xFF5E8E3E.toInt()
                canvas.drawPath(path, p)
                // Crisp white S
                p.color = Color.WHITE
                p.typeface = Typeface.create(tf, Typeface.BOLD_ITALIC)
                p.textAlign = Paint.Align.CENTER
                p.textSize = r * 1.05f
                canvas.drawText("S", cx - r * 0.08f, cy + p.textSize * 0.42f, p)
            }
            "wordpress" -> {
                // Iconic WordPress blue circle ring with crisp serif W
                p.shader = null
                p.color = 0xFF21759B.toInt()
                canvas.drawCircle(cx, cy, r * 1.04f, p)
                sp.shader = null
                sp.color = Color.WHITE
                sp.strokeWidth = (size * 0.048f).coerceAtLeast(1.8f)
                canvas.drawCircle(cx, cy, r * 0.84f, sp)
                p.color = Color.WHITE
                p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                p.textAlign = Paint.Align.CENTER
                p.textSize = r * 1.18f
                canvas.drawText("W", cx, cy + p.textSize * 0.36f, p)
            }
            "notion" -> {
                // Iconic Notion 3D paper cube with thick dark ink border and serif N
                path.reset()
                path.moveTo(cx - r * 0.76f, cy - r * 0.60f)
                path.lineTo(cx + r * 0.48f, cy - r * 0.88f)
                path.lineTo(cx + r * 0.84f, cy - r * 0.54f)
                path.lineTo(cx + r * 0.84f, cy + r * 0.74f)
                path.lineTo(cx - r * 0.48f, cy + r * 0.90f)
                path.lineTo(cx - r * 0.76f, cy + r * 0.56f)
                path.close()
                p.shader = null
                p.color = Color.WHITE
                canvas.drawPath(path, p)
                sp.shader = null
                sp.color = 0xFF111827.toInt()
                sp.strokeWidth = (size * 0.055f).coerceAtLeast(2f)
                canvas.drawPath(path, sp)
                // Top cube bevel line
                canvas.drawLine(cx - r * 0.76f, cy - r * 0.60f, cx - r * 0.48f, cy - r * 0.28f, sp)
                canvas.drawLine(cx - r * 0.48f, cy - r * 0.28f, cx + r * 0.84f, cy - r * 0.54f, sp)
                p.color = 0xFF111827.toInt()
                p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                p.textAlign = Paint.Align.CENTER
                p.textSize = r * 1.05f
                canvas.drawText("N", cx + r * 0.14f, cy + r * 0.52f, p)
            }
            "excel" -> {
                // Iconic Microsoft Excel green grid sheet + dark green front 'X' badge
                p.shader = null
                rect.set(cx - r * 0.24f, cy - r * 0.86f, cx + r * 0.96f, cy + r * 0.86f)
                p.color = 0xFF21A366.toInt()
                canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
                // Lighter top cells
                p.color = 0xFF33C481.toInt()
                rect.set(cx - r * 0.24f, cy - r * 0.86f, cx + r * 0.96f, cy - r * 0.28f)
                canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
                // Darker bottom band
                p.color = 0xFF107C41.toInt()
                rect.set(cx - r * 0.24f, cy + r * 0.28f, cx + r * 0.96f, cy + r * 0.86f)
                canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
                // Front dark-green square with bold white X
                rect.set(cx - r * 0.98f, cy - r * 0.56f, cx + r * 0.24f, cy + r * 0.62f)
                p.color = 0xFF185C37.toInt()
                canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
                p.color = Color.WHITE
                p.typeface = Typeface.create(tf, Typeface.BOLD)
                p.textAlign = Paint.Align.CENTER
                p.textSize = r * 0.88f
                canvas.drawText("X", rect.centerX(), rect.centerY() + p.textSize * 0.34f, p)
            }
            "daraz" -> {
                // Iconic Daraz vibrant orange rounded tile with white geometric D-arrow mark
                val hs = r * 1.02f
                rect.set(cx - hs, cy - hs, cx + hs, cy + hs)
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(0xFFFF6E20.toInt(), 0xFFF85606.toInt()),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, r * 0.36f, r * 0.36f, p)
                p.shader = null
                path.reset()
                path.moveTo(cx - r * 0.44f, cy - r * 0.58f)
                path.lineTo(cx + r * 0.18f, cy - r * 0.42f)
                path.quadTo(cx + r * 0.68f, cy, cx + r * 0.18f, cy + r * 0.48f)
                path.lineTo(cx - r * 0.44f, cy + r * 0.62f)
                path.close()
                p.color = Color.WHITE
                canvas.drawPath(path, p)
                path.reset()
                path.moveTo(cx - r * 0.12f, cy - r * 0.24f)
                path.lineTo(cx + r * 0.24f, cy + r * 0.02f)
                path.lineTo(cx - r * 0.12f, cy + r * 0.28f)
                path.close()
                p.color = 0xFFF85606.toInt()
                canvas.drawPath(path, p)
            }
            "amazon" -> {
                // Iconic Amazon dark 'a' + orange curved smile arrow
                p.shader = null
                p.color = 0xFF111827.toInt()
                p.typeface = Typeface.create(tf, Typeface.BOLD)
                p.textAlign = Paint.Align.CENTER
                p.textSize = r * 1.48f
                canvas.drawText("a", cx, cy + r * 0.22f, p)
                sp.shader = null
                sp.color = 0xFFFF9900.toInt()
                sp.strokeWidth = (size * 0.068f).coerceAtLeast(2.2f)
                rect.set(cx - r * 0.72f, cy + r * 0.08f, cx + r * 0.68f, cy + r * 0.74f)
                canvas.drawArc(rect, 20f, 138f, false, sp)
                // Arrow head tip on right
                val ax = cx + r * 0.66f
                val ay = cy + r * 0.46f
                canvas.drawLine(ax - r * 0.22f, ay - r * 0.08f, ax, ay, sp)
                canvas.drawLine(ax - r * 0.08f, ay + r * 0.20f, ax, ay, sp)
            }
            "fiverr" -> {
                // Iconic Fiverr emerald green circle with bold white 'fi' + bright dot
                p.shader = null
                p.color = 0xFF1DBF73.toInt()
                canvas.drawCircle(cx, cy, r * 1.04f, p)
                p.color = Color.WHITE
                p.typeface = Typeface.create(tf, Typeface.BOLD)
                p.textAlign = Paint.Align.CENTER
                p.textSize = r * 1.18f
                canvas.drawText("fi", cx - r * 0.06f, cy + p.textSize * 0.36f, p)
                canvas.drawCircle(cx + r * 0.56f, cy + r * 0.32f, r * 0.14f, p)
            }
            "upwork" -> {
                // Iconic Upwork vivid green rounded badge with clean white 'Up' lockup
                val hs = r * 1.02f
                rect.set(cx - hs, cy - hs, cx + hs, cy + hs)
                p.shader = null
                p.color = 0xFF14A800.toInt()
                canvas.drawRoundRect(rect, r * 0.36f, r * 0.36f, p)
                p.color = Color.WHITE
                p.typeface = Typeface.create(tf, Typeface.BOLD)
                p.textAlign = Paint.Align.CENTER
                p.textSize = r * 0.98f
                canvas.drawText("Up", cx, cy + p.textSize * 0.34f, p)
            }
            "midjourney" -> {
                // Iconic Midjourney deep navy tile with white sailboat sails + wave lines
                val hs = r * 1.02f
                rect.set(cx - hs, cy - hs, cx + hs, cy + hs)
                p.shader = null
                p.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(rect, r * 0.32f, r * 0.32f, p)
                sp.shader = null
                sp.color = Color.WHITE
                sp.strokeWidth = (size * 0.048f).coerceAtLeast(1.8f)
                // Big sail
                path.reset()
                path.moveTo(cx - r * 0.32f, cy + r * 0.34f)
                path.quadTo(cx + r * 0.18f, cy - r * 0.14f, cx - r * 0.08f, cy - r * 0.68f)
                canvas.drawPath(path, sp)
                // Front sail
                path.reset()
                path.moveTo(cx + r * 0.18f, cy + r * 0.32f)
                path.quadTo(cx + r * 0.52f, cy - r * 0.06f, cx + r * 0.28f, cy - r * 0.44f)
                canvas.drawPath(path, sp)
                // Hull & waves
                canvas.drawLine(cx - r * 0.58f, cy + r * 0.40f, cx + r * 0.58f, cy + r * 0.40f, sp)
                rect.set(cx - r * 0.62f, cy + r * 0.52f, cx + r * 0.02f, cy + r * 0.78f)
                canvas.drawArc(rect, 200f, 140f, false, sp)
                rect.set(cx - r * 0.02f, cy + r * 0.52f, cx + r * 0.62f, cy + r * 0.78f)
                canvas.drawArc(rect, 200f, 140f, false, sp)
            }
            "microsoft" -> {
                // Iconic 4-pane Microsoft window grid
                val sq = r * 0.68f
                val gap = r * 0.14f
                p.shader = null
                p.color = 0xFFF25022.toInt(); canvas.drawRect(cx - sq - gap * 0.5f, cy - sq - gap * 0.5f, cx - gap * 0.5f, cy - gap * 0.5f, p)
                p.color = 0xFF7FBA00.toInt(); canvas.drawRect(cx + gap * 0.5f, cy - sq - gap * 0.5f, cx + sq + gap * 0.5f, cy - gap * 0.5f, p)
                p.color = 0xFF00A4EF.toInt(); canvas.drawRect(cx - sq - gap * 0.5f, cy + gap * 0.5f, cx - gap * 0.5f, cy + sq + gap * 0.5f, p)
                p.color = 0xFFFFB900.toInt(); canvas.drawRect(cx + gap * 0.5f, cy + gap * 0.5f, cx + sq + gap * 0.5f, cy + sq + gap * 0.5f, p)
            }
            "apple" -> {
                // Clean vector silhouette inspired by Apple mark (never private-use glyph!)
                p.shader = null
                p.color = 0xFF111827.toInt()
                canvas.drawCircle(cx - r * 0.24f, cy + r * 0.12f, r * 0.48f, p)
                canvas.drawCircle(cx + r * 0.24f, cy + r * 0.12f, r * 0.48f, p)
                canvas.drawRect(cx - r * 0.40f, cy - r * 0.10f, cx + r * 0.40f, cy + r * 0.54f, p)
                // Leaf
                path.reset()
                path.moveTo(cx, cy - r * 0.36f)
                path.quadTo(cx + r * 0.08f, cy - r * 0.86f, cx + r * 0.42f, cy - r * 0.84f)
                path.quadTo(cx + r * 0.34f, cy - r * 0.38f, cx, cy - r * 0.36f)
                path.close()
                canvas.drawPath(path, p)
            }
            "meta" -> {
                // Iconic Meta blue infinity loop
                sp.shader = null
                sp.color = 0xFF0081FB.toInt()
                sp.strokeWidth = (size * 0.075f).coerceAtLeast(2.4f)
                path.reset()
                path.moveTo(cx, cy)
                path.cubicTo(cx - r * 0.42f, cy - r * 0.72f, cx - r * 0.96f, cy - r * 0.10f, cx - r * 0.76f, cy + r * 0.44f)
                path.cubicTo(cx - r * 0.58f, cy + r * 0.84f, cx - r * 0.16f, cy + r * 0.38f, cx, cy)
                path.cubicTo(cx + r * 0.16f, cy - r * 0.38f, cx + r * 0.58f, cy - r * 0.84f, cx + r * 0.76f, cy - r * 0.44f)
                path.cubicTo(cx + r * 0.96f, cy + r * 0.10f, cx + r * 0.42f, cy + r * 0.72f, cx, cy)
                canvas.drawPath(path, sp)
            }
            "copilot" -> {
                // Iconic Microsoft Copilot multi-color folded ribbon loop
                sp.shader = LinearGradient(
                    cx - r, cy - r, cx + r, cy + r,
                    intArrayOf(0xFF0EA5E9.toInt(), 0xFF22C55E.toInt(), 0xFFFACC15.toInt(), 0xFFF97316.toInt(), 0xFFEC4899.toInt(), 0xFF8B5CF6.toInt()),
                    null, Shader.TileMode.CLAMP
                )
                sp.strokeWidth = r * 0.42f
                rect.set(cx - r * 0.72f, cy - r * 0.62f, cx + r * 0.14f, cy + r * 0.24f)
                canvas.drawArc(rect, 110f, 220f, false, sp)
                rect.set(cx - r * 0.14f, cy - r * 0.24f, cx + r * 0.72f, cy + r * 0.62f)
                canvas.drawArc(rect, -70f, 220f, false, sp)
                sp.shader = null
                p.shader = LinearGradient(cx - r * 0.4f, cy - r * 0.5f, cx + r * 0.4f, cy + r * 0.5f, 0xFF38BDF8.toInt(), 0xFF8B5CF6.toInt(), Shader.TileMode.CLAMP)
                canvas.drawCircle(cx, cy, r * 0.22f, p)
                p.shader = null
            }
            "meta_ai" -> {
                // Iconic Meta AI luminous blue-cyan-purple gradient ring
                sp.shader = LinearGradient(
                    cx - r, cy - r, cx + r, cy + r,
                    intArrayOf(0xFF0064E0.toInt(), 0xFF00C2FF.toInt(), 0xFF9333EA.toInt(), 0xFF3B82F6.toInt()),
                    null, Shader.TileMode.CLAMP
                )
                sp.strokeWidth = r * 0.34f
                canvas.drawCircle(cx, cy, r * 0.72f, sp)
                sp.shader = null
            }
            "grok" -> {
                // Crisp xAI Grok minimalist black-white slash ring emblem
                p.shader = null
                p.color = 0xFF09090B.toInt()
                rect.set(cx - r * 1.02f, cy - r * 1.02f, cx + r * 1.02f, cy + r * 1.02f)
                canvas.drawRoundRect(rect, r * 0.36f, r * 0.36f, p)
                sp.color = Color.WHITE
                sp.strokeWidth = r * 0.18f
                canvas.drawLine(cx - r * 0.56f, cy + r * 0.58f, cx + r * 0.56f, cy - r * 0.58f, sp)
                sp.strokeWidth = r * 0.14f
                canvas.drawArc(RectF(cx - r * 0.48f, cy - r * 0.48f, cx + r * 0.48f, cy + r * 0.48f), 145f, 250f, false, sp)
            }
            "deepseek" -> {
                // DeepSeek vivid blue stylized dolphin/whale curve
                p.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, 0xFF60A5FA.toInt(), 0xFF2563EB.toInt(), Shader.TileMode.CLAMP)
                path.reset()
                path.moveTo(cx - r * 0.78f, cy + r * 0.14f)
                path.cubicTo(cx - r * 0.62f, cy - r * 0.68f, cx + r * 0.42f, cy - r * 0.66f, cx + r * 0.68f, cy + r * 0.08f)
                path.cubicTo(cx + r * 0.46f, cy + r * 0.54f, cx - r * 0.18f, cy + r * 0.66f, cx - r * 0.78f, cy + r * 0.14f)
                path.close()
                canvas.drawPath(path, p)
                // Tail fin
                path.reset()
                path.moveTo(cx + r * 0.48f, cy - r * 0.06f)
                path.lineTo(cx + r * 0.92f, cy - r * 0.48f)
                path.lineTo(cx + r * 0.86f, cy + r * 0.28f)
                path.close()
                canvas.drawPath(path, p)
                p.shader = null
                p.color = Color.WHITE
                canvas.drawCircle(cx - r * 0.26f, cy - r * 0.06f, r * 0.12f, p)
            }
            "huggingface" -> {
                // Iconic Hugging Face golden smiling face with hugging hands
                p.shader = null
                p.color = 0xFFFFD21E.toInt()
                canvas.drawCircle(cx, cy - r * 0.04f, r * 0.78f, p)
                sp.color = 0xFF78350F.toInt()
                sp.strokeWidth = (r * 0.09f).coerceAtLeast(1.5f)
                canvas.drawCircle(cx, cy - r * 0.04f, r * 0.78f, sp)
                // Eyes
                p.color = 0xFF1F2937.toInt()
                canvas.drawCircle(cx - r * 0.26f, cy - r * 0.22f, r * 0.10f, p)
                canvas.drawCircle(cx + r * 0.26f, cy - r * 0.22f, r * 0.10f, p)
                // Happy open smile
                p.color = 0xFF7F1D1D.toInt()
                rect.set(cx - r * 0.28f, cy - r * 0.02f, cx + r * 0.28f, cy + r * 0.34f)
                canvas.drawArc(rect, 0f, 180f, true, p)
                // Rosy cheeks
                p.color = 0xAAFB7185.toInt()
                canvas.drawCircle(cx - r * 0.42f, cy - r * 0.02f, r * 0.11f, p)
                canvas.drawCircle(cx + r * 0.42f, cy - r * 0.02f, r * 0.11f, p)
                // Little golden hands on bottom sides
                p.color = 0xFFFFD21E.toInt()
                canvas.drawCircle(cx - r * 0.56f, cy + r * 0.46f, r * 0.24f, p)
                canvas.drawCircle(cx + r * 0.56f, cy + r * 0.46f, r * 0.24f, p)
                canvas.drawCircle(cx - r * 0.56f, cy + r * 0.46f, r * 0.24f, sp)
                canvas.drawCircle(cx + r * 0.56f, cy + r * 0.46f, r * 0.24f, sp)
            }
            "deepl" -> {
                // DeepL emerald-teal circle with crisp white geometric D + crossbar
                p.shader = null
                p.color = 0xFF0F766E.toInt()
                canvas.drawCircle(cx, cy, r * 1.00f, p)
                sp.color = Color.WHITE
                sp.strokeWidth = r * 0.22f
                rect.set(cx - r * 0.36f, cy - r * 0.48f, cx + r * 0.46f, cy + r * 0.48f)
                canvas.drawArc(rect, -90f, 180f, false, sp)
                canvas.drawLine(cx - r * 0.22f, cy - r * 0.48f, cx - r * 0.22f, cy + r * 0.48f, sp)
                canvas.drawLine(cx - r * 0.48f, cy, cx + r * 0.06f, cy, sp)
            }
            "runway" -> {
                // Runway Gen-3 vibrant violet-indigo rounded R emblem
                p.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, 0xFF1E1B4B.toInt(), 0xFF7C3AED.toInt(), Shader.TileMode.CLAMP)
                rect.set(cx - r * 1.00f, cy - r * 1.00f, cx + r * 1.00f, cy + r * 1.00f)
                canvas.drawRoundRect(rect, r * 0.36f, r * 0.36f, p)
                p.shader = null
                sp.color = Color.WHITE
                sp.strokeWidth = r * 0.24f
                canvas.drawLine(cx - r * 0.38f, cy - r * 0.52f, cx - r * 0.38f, cy + r * 0.52f, sp)
                rect.set(cx - r * 0.38f, cy - r * 0.52f, cx + r * 0.38f, cy + r * 0.02f)
                canvas.drawArc(rect, -90f, 180f, false, sp)
                canvas.drawLine(cx - r * 0.02f, cy + r * 0.02f, cx + r * 0.42f, cy + r * 0.52f, sp)
            }
            "stripe" -> {
                p.shader = null
                p.color = 0xFF635BFF.toInt()
                rect.set(cx - r * 1.00f, cy - r * 1.00f, cx + r * 1.00f, cy + r * 1.00f)
                canvas.drawRoundRect(rect, r * 0.34f, r * 0.34f, p)
                p.color = Color.WHITE
                p.typeface = Typeface.create(tf, Typeface.BOLD)
                p.textAlign = Paint.Align.CENTER
                p.textSize = r * 1.44f
                canvas.drawText("S", cx, cy + p.textSize * 0.34f, p)
            }
            "payoneer" -> {
                // Iconic Payoneer rainbow open circle ring
                sp.shader = LinearGradient(
                    cx - r, cy - r, cx + r, cy + r,
                    intArrayOf(0xFFFF4800.toInt(), 0xFFEC4899.toInt(), 0xFF8B5CF6.toInt(), 0xFF06B6D4.toInt(), 0xFF22C55E.toInt()),
                    null, Shader.TileMode.CLAMP
                )
                sp.strokeWidth = r * 0.32f
                canvas.drawCircle(cx, cy, r * 0.72f, sp)
                sp.shader = null
            }
            "pathao" -> {
                p.shader = null
                p.color = 0xFFE63946.toInt()
                canvas.drawCircle(cx, cy, r * 1.02f, p)
                sp.color = Color.WHITE
                sp.strokeWidth = r * 0.24f
                canvas.drawLine(cx - r * 0.30f, cy - r * 0.48f, cx - r * 0.30f, cy + r * 0.54f, sp)
                rect.set(cx - r * 0.30f, cy - r * 0.48f, cx + r * 0.40f, cy + r * 0.14f)
                canvas.drawArc(rect, -90f, 180f, false, sp)
            }
            "foodpanda" -> {
                p.shader = null
                p.color = 0xFFD70F64.toInt()
                rect.set(cx - r * 1.02f, cy - r * 1.02f, cx + r * 1.02f, cy + r * 1.02f)
                canvas.drawRoundRect(rect, r * 0.38f, r * 0.38f, p)
                // Panda ears & head
                p.color = Color.WHITE
                canvas.drawCircle(cx - r * 0.44f, cy - r * 0.42f, r * 0.20f, p)
                canvas.drawCircle(cx + r * 0.44f, cy - r * 0.42f, r * 0.20f, p)
                canvas.drawCircle(cx, cy + r * 0.04f, r * 0.54f, p)
                p.color = 0xFFD70F64.toInt()
                canvas.drawCircle(cx - r * 0.20f, cy, r * 0.12f, p)
                canvas.drawCircle(cx + r * 0.20f, cy, r * 0.12f, p)
                canvas.drawCircle(cx, cy + r * 0.18f, r * 0.08f, p)
            }
            "chaldal" -> {
                p.shader = null
                p.color = 0xFFFACC15.toInt()
                rect.set(cx - r * 1.02f, cy - r * 1.02f, cx + r * 1.02f, cy + r * 1.02f)
                canvas.drawRoundRect(rect, r * 0.38f, r * 0.38f, p)
                p.color = 0xFFEA580C.toInt()
                canvas.drawCircle(cx, cy + r * 0.12f, r * 0.48f, p)
                p.color = 0xFF16A34A.toInt()
                path.reset()
                path.moveTo(cx, cy - r * 0.30f)
                path.quadTo(cx + r * 0.36f, cy - r * 0.68f, cx + r * 0.42f, cy - r * 0.22f)
                path.close()
                canvas.drawPath(path, p)
            }
            "aliexpress" -> {
                p.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, 0xFFFF6E20.toInt(), 0xFFE11D48.toInt(), Shader.TileMode.CLAMP)
                rect.set(cx - r * 0.94f, cy - r * 0.48f, cx + r * 0.94f, cy + r * 0.88f)
                canvas.drawRoundRect(rect, r * 0.28f, r * 0.28f, p)
                p.shader = null
                sp.color = 0xFFFF4747.toInt()
                sp.strokeWidth = r * 0.18f
                rect.set(cx - r * 0.38f, cy - r * 0.92f, cx + r * 0.38f, cy - r * 0.18f)
                canvas.drawArc(rect, 180f, 180f, false, sp)
                p.color = Color.WHITE
                p.typeface = Typeface.create(tf, Typeface.BOLD)
                p.textAlign = Paint.Align.CENTER
                p.textSize = r * 0.96f
                canvas.drawText("AE", cx, cy + r * 0.50f, p)
            }
            else -> {
                // Crisp high-contrast monogram badge using real brand color
                val mono = when (key) {
                    "tesla" -> "T"
                    "samsung" -> "S"
                    else -> key.take(2).uppercase()
                }
                p.shader = null
                p.color = accent
                canvas.drawCircle(cx, cy, r * 1.04f, p)
                p.color = Color.WHITE
                p.typeface = tf
                p.isFakeBoldText = true
                p.textAlign = Paint.Align.CENTER
                p.textSize = if (mono.length > 1) r * 0.90f else r * 1.18f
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
