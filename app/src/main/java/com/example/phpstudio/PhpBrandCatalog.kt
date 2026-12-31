package com.example.phpstudio

import java.util.concurrent.ConcurrentHashMap

/**
 * Brand, Product & Context Icon System matching motion_video.php:
 * BRAND_LIST, BRAND_MAP, BRAND_GROUPS, CONTEXT_ICON_META,
 * resolveBrands(), resolveShowcase(), getOrCreateCustomBrand(), and detectVerdictAndUi().
 */
data class BrandSpec(
    val key: String,
    val displayName: String,
    val shortGlyph: String,
    val group: String, // "ai", "mfs", "social", "currency", "tech", "flag", "product", "context", "custom"
    val primaryColor: Int,
    val secondaryColor: Int,
    val textColor: Int = 0xFFFFFFFF.toInt(),
    val keywords: List<String> = emptyList(),
    val badgeHint: String = ""
)

data class ContextIconMeta(
    val key: String,
    val emoji: String,
    val label: String,
    val accentColor: Int,
    val keywords: List<String>
)

data class ShowcaseMatch(
    val brands: List<BrandSpec>,
    val contextIcons: List<ContextIconMeta>,
    val primaryBrand: BrandSpec?,
    val isComparison: Boolean,
    val isFlow: Boolean
)

object PhpBrandCatalog {

    val BRAND_LIST: List<BrandSpec> = listOf(
        // === AI Tools ===
        BrandSpec("chatgpt", "ChatGPT", "GPT", "ai", 0xFF10A37F.toInt(), 0xFF065F46.toInt(), keywords = listOf("chatgpt", "openai", "gpt", "চ্যাটজিপিটি", "চেটজিপিটি")),
        BrandSpec("gemini", "Gemini", "✦", "ai", 0xFF4285F4.toInt(), 0xFF8B5CF6.toInt(), keywords = listOf("gemini", "bard", "জেমিনি", "জেমিনাই", "গুগল এআই")),
        BrandSpec("claude", "Claude", "C*", "ai", 0xFFD97757.toInt(), 0xFF9A3412.toInt(), keywords = listOf("claude", "anthropic", "ক্লড", "অ্যানথ্রপিক")),
        BrandSpec("meta_ai", "Meta AI", "O", "ai", 0xFF0064E0.toInt(), 0xFF9333EA.toInt(), keywords = listOf("meta ai", "মেটা এআই")),
        BrandSpec("midjourney", "Midjourney", "MJ", "ai", 0xFF1E293B.toInt(), 0xFF6366F1.toInt(), keywords = listOf("midjourney", "মিডজার্নি")),
        BrandSpec("copilot", "Copilot", "CP", "ai", 0xFF0EA5E9.toInt(), 0xFF7C3AED.toInt(), keywords = listOf("copilot", "কোপাইলট")),
        BrandSpec("canva", "Canva", "Ca", "ai", 0xFF00C4CC.toInt(), 0xFF7D2AE8.toInt(), keywords = listOf("canva", "ক্যানভা", "ক্যানবা")),
        BrandSpec("capcut", "CapCut", "CC", "ai", 0xFF111827.toInt(), 0xFF38BDF8.toInt(), keywords = listOf("capcut", "ক্যাপকাট", "কেপকাট")),
        BrandSpec("grok", "Grok AI", "GX", "ai", 0xFF18181B.toInt(), 0xFF52525B.toInt(), keywords = listOf("grok", "xai", "গ্রোক")),
        BrandSpec("deepseek", "DeepSeek", "DS", "ai", 0xFF4D6BFE.toInt(), 0xFF1E3A8A.toInt(), keywords = listOf("deepseek", "ডিপসিক")),
        BrandSpec("perplexity", "Perplexity", "PX", "ai", 0xFF20808D.toInt(), 0xFF0F172A.toInt(), keywords = listOf("perplexity", "পারপ্লেক্সিটি")),
        BrandSpec("huggingface", "Hugging Face", "HF", "ai", 0xFFFFD21E.toInt(), 0xFFF59E0B.toInt(), textColor = 0xFF1F2937.toInt(), keywords = listOf("huggingface", "hugging face", "হাগিংফেস", "হাগিং ফেস")),
        BrandSpec("deepl", "DeepL", "DL", "ai", 0xFF0F766E.toInt(), 0xFF0F2B46.toInt(), keywords = listOf("deepl", "ডিপএল")),
        BrandSpec("elevenlabs", "ElevenLabs", "II", "ai", 0xFF111827.toInt(), 0xFF334155.toInt(), keywords = listOf("elevenlabs", "eleven labs", "ইলেভেনল্যাবস", "ইলেভেন ল্যাবস")),
        BrandSpec("runway", "Runway Gen-3", "RW", "ai", 0xFF7C3AED.toInt(), 0xFF1E1B4B.toInt(), keywords = listOf("runway gen-3", "runway", "রানওয়ে", "রানওয়ে")),

        // === Bangladesh MFS & Banking ===
        BrandSpec("bkash", "bKash", "bK", "mfs", 0xFFE2136E.toInt(), 0xFFA50D51.toInt(), keywords = listOf("bkash", "বিকাশ")),
        BrandSpec("nagad", "Nagad", "নগদ", "mfs", 0xFFF76707.toInt(), 0xFFC92A2A.toInt(), keywords = listOf("nagad", "নগদ")),
        BrandSpec("rocket", "Rocket", "RK", "mfs", 0xFF8C3494.toInt(), 0xFF5B1B61.toInt(), keywords = listOf("rocket", "রকেট", "dbbl", "ডাচ বাংলা", "ডাচ-বাংলা")),
        BrandSpec("upay", "Upay", "UP", "mfs", 0xFF0066B3.toInt(), 0xFFFACC15.toInt(), keywords = listOf("upay", "উপায়", "উপায়")),
        BrandSpec("tap", "Tap", "TP", "mfs", 0xFFF97316.toInt(), 0xFF0284C7.toInt(), keywords = listOf("tap app", "ট্যাপ অ্যাপ", "ট্যাপ পে", "ট্যাপ", "tap")),
        BrandSpec("ipay", "iPay", "iP", "mfs", 0xFF00B49D.toInt(), 0xFFF97316.toInt(), keywords = listOf("ipay", "i-pay", "আইপে")),
        BrandSpec("cellfin", "CellFin", "CF", "mfs", 0xFF10B981.toInt(), 0xFF047857.toInt(), keywords = listOf("cellfin", "সেলফিন", "islami bank", "ইসলামী ব্যাংক")),
        BrandSpec("surecash", "SureCash", "SC", "mfs", 0xFFE11D48.toInt(), 0xFF0369A1.toInt(), keywords = listOf("surecash", "সিওরক্যাশ", "শিওরক্যাশ")),
        BrandSpec("nexuspay", "NexusPay", "NP", "mfs", 0xFF172554.toInt(), 0xFF0284C7.toInt(), keywords = listOf("nexuspay", "নেক্সাসপে", "নেক্সাস পে")),
        BrandSpec("citytouch", "Citytouch", "CT", "mfs", 0xFF1E3A5F.toInt(), 0xFF16A34A.toInt(), keywords = listOf("citytouch", "সিটিটাচ", "সিটি টাচ")),
        BrandSpec("ebl", "EBL Skybanking", "EB", "mfs", 0xFF0284C7.toInt(), 0xFFFACC15.toInt(), keywords = listOf("ebl skybanking", "skybanking", "ebl", "ইবিএল")),
        BrandSpec("sonali", "Sonali Bank", "SB", "mfs", 0xFF047857.toInt(), 0xFFF59E0B.toInt(), keywords = listOf("sonali bank", "সোনালী ব্যাংক")),
        BrandSpec("brac", "BRAC Bank", "BB", "mfs", 0xFF005DAA.toInt(), 0xFFEAB308.toInt(), keywords = listOf("brac bank", "ব্র্যাক ব্যাংক")),
        BrandSpec("visa", "Visa", "VISA", "mfs", 0xFF1A1F71.toInt(), 0xFFF7B600.toInt(), keywords = listOf("visa", "ভিসা কার্ড")),
        BrandSpec("mastercard", "Mastercard", "MC", "mfs", 0xFFEB001B.toInt(), 0xFFF79E1B.toInt(), keywords = listOf("mastercard", "মাস্টারকার্ড")),
        BrandSpec("paypal", "PayPal", "PP", "mfs", 0xFF003087.toInt(), 0xFF0079C1.toInt(), keywords = listOf("paypal", "পেপাল")),
        BrandSpec("payoneer", "Payoneer", "PN", "mfs", 0xFFFF4800.toInt(), 0xFFEA580C.toInt(), keywords = listOf("payoneer", "পেওনিয়ার", "পেওনিয়ার")),
        BrandSpec("stripe", "Stripe", "S", "mfs", 0xFF635BFF.toInt(), 0xFF3730A3.toInt(), keywords = listOf("stripe", "স্ট্রাইপ")),
        BrandSpec("binance", "Binance", "BNB", "mfs", 0xFFF3BA2F.toInt(), 0xFFB45309.toInt(), keywords = listOf("binance", "বাইনান্স")),

        // === Social & Creator Platforms ===
        BrandSpec("youtube", "YouTube", "▶", "social", 0xFFFF0000.toInt(), 0xFFB91C1C.toInt(), keywords = listOf("youtube", "ইউটিউব", "shorts")),
        BrandSpec("facebook", "Facebook", "f", "social", 0xFF1877F2.toInt(), 0xFF1D4ED8.toInt(), keywords = listOf("facebook", "ফেসবুক", "fb ", "fb", "reels")),
        BrandSpec("messenger", "Messenger", "M", "social", 0xFF0099FF.toInt(), 0xFFA033FF.toInt(), keywords = listOf("messenger", "মেসেঞ্জার")),
        BrandSpec("tiktok", "TikTok", "♪", "social", 0xFF111111.toInt(), 0xFFFE2C55.toInt(), keywords = listOf("tiktok", "টিকটক")),
        BrandSpec("instagram", "Instagram", "IG", "social", 0xFFE1306C.toInt(), 0xFF833AB4.toInt(), keywords = listOf("instagram", "ইনস্টাগ্রাম", "ইন্সটাগ্রাম")),
        BrandSpec("whatsapp", "WhatsApp", "WA", "social", 0xFF25D366.toInt(), 0xFF128C7E.toInt(), keywords = listOf("whatsapp", "হোয়াটসঅ্যাপ", "হোয়াটসঅ্যাপ")),
        BrandSpec("telegram", "Telegram", "TG", "social", 0xFF229ED9.toInt(), 0xFF0284C7.toInt(), keywords = listOf("telegram", "টেলিগ্রাম")),
        BrandSpec("linkedin", "LinkedIn", "in", "social", 0xFF0A66C2.toInt(), 0xFF004182.toInt(), keywords = listOf("linkedin", "লিঙ্কডইন")),
        BrandSpec("snapchat", "Snapchat", "SC", "social", 0xFFFFFC00.toInt(), 0xFFEAB308.toInt(), textColor = 0xFF111827.toInt(), keywords = listOf("snapchat", "স্ন্যাপচ্যাট")),
        BrandSpec("pinterest", "Pinterest", "P", "social", 0xFFE60023.toInt(), 0xFF991B1B.toInt(), keywords = listOf("pinterest", "পিন্টারেস্ট")),
        BrandSpec("x", "X", "𝕏", "social", 0xFF09090B.toInt(), 0xFF3F3F46.toInt(), keywords = listOf("twitter", "টুইটার")),
        BrandSpec("reddit", "Reddit", "R", "social", 0xFFFF4500.toInt(), 0xFFDC2626.toInt(), keywords = listOf("reddit", "রেডিট")),
        BrandSpec("discord", "Discord", "DC", "social", 0xFF5865F2.toInt(), 0xFF4752C4.toInt(), keywords = listOf("discord", "ডিসকর্ড")),
        BrandSpec("phone_call", "Phone Call", "☎", "social", 0xFF22C55E.toInt(), 0xFF16A34A.toInt(), keywords = listOf("phone call", "ফোন কল", "কল করুন", "হটলাইন")),
        BrandSpec("viber", "Viber", "Vb", "social", 0xFF7360F2.toInt(), 0xFF5A45D6.toInt(), keywords = listOf("viber", "ভাইবার")),
        BrandSpec("imo", "IMO", "imo", "social", 0xFF00AEEF.toInt(), 0xFF0284C7.toInt(), keywords = listOf("imo", "ইমো")),
        BrandSpec("skype", "Skype", "S", "social", 0xFF00AFF0.toInt(), 0xFF0284C7.toInt(), keywords = listOf("skype", "স্কাইপ", "স্কাইপি")),
        BrandSpec("google_meet", "Google Meet", "GM", "social", 0xFF00AC47.toInt(), 0xFF2684FC.toInt(), keywords = listOf("google meet", "গুগল মিট", "gmeet")),
        BrandSpec("facetime", "FaceTime", "FT", "social", 0xFF34C759.toInt(), 0xFF15803D.toInt(), keywords = listOf("facetime", "face time", "ফেসটাইম")),
        BrandSpec("signal", "Signal", "Sg", "social", 0xFF3A76F0.toInt(), 0xFF1D4ED8.toInt(), keywords = listOf("signal app", "সিগন্যাল অ্যাপ", "signal")),
        BrandSpec("line", "Line", "LN", "social", 0xFF06C755.toInt(), 0xFF009900.toInt(), keywords = listOf("line app", "লাইন অ্যাপ")),

        // === Tech, Services & Marketplaces ===
        BrandSpec("google", "Google", "G", "tech", 0xFF4285F4.toInt(), 0xFF34A853.toInt(), keywords = listOf("google", "গুগল", "seo")),
        BrandSpec("chrome", "Chrome", "Cr", "tech", 0xFF4285F4.toInt(), 0xFFFBBC05.toInt(), keywords = listOf("chrome", "ক্রোম")),
        BrandSpec("gmail", "Gmail", "M", "tech", 0xFFEA4335.toInt(), 0xFFC5221F.toInt(), keywords = listOf("gmail", "জিমেইল", "email", "ইমেইল")),
        BrandSpec("playstore", "Play Store", "▶", "tech", 0xFF01875F.toInt(), 0xFF4285F4.toInt(), keywords = listOf("play store", "প্লে স্টোর", "google play")),
        BrandSpec("maps", "Google Maps", "📍", "tech", 0xFF34A853.toInt(), 0xFF4285F4.toInt(), keywords = listOf("google maps", "গুগল ম্যাপ", "ম্যাপ")),
        BrandSpec("android", "Android", "🤖", "tech", 0xFF3DDC84.toInt(), 0xFF073042.toInt(), textColor = 0xFF073042.toInt(), keywords = listOf("android", "অ্যান্ড্রয়েড", "অ্যান্ড্রয়েড")),
        BrandSpec("apple", "Apple", "", "tech", 0xFF1E293B.toInt(), 0xFF64748B.toInt(), keywords = listOf("iphone", "apple", "আইফোন", "অ্যাপল")),
        BrandSpec("microsoft", "Microsoft", "MS", "tech", 0xFF00A4EF.toInt(), 0xFF7FBA00.toInt(), keywords = listOf("microsoft", "মাইক্রোসফট", "windows", "উইন্ডোজ")),
        BrandSpec("github", "GitHub", "GH", "tech", 0xFF181717.toInt(), 0xFF374151.toInt(), keywords = listOf("github", "গিটহাব")),
        BrandSpec("zoom", "Zoom", "Z", "tech", 0xFF2D8CFF.toInt(), 0xFF0B5CFF.toInt(), keywords = listOf("zoom", "জুম")),
        BrandSpec("spotify", "Spotify", "♪", "tech", 0xFF1DB954.toInt(), 0xFF15803D.toInt(), keywords = listOf("spotify", "স্পটিফাই")),
        BrandSpec("netflix", "Netflix", "N", "tech", 0xFFE50914.toInt(), 0xFF991B1B.toInt(), keywords = listOf("netflix", "নেটফ্লিক্স")),
        BrandSpec("fiverr", "Fiverr", "fi", "tech", 0xFF1DBF73.toInt(), 0xFF0E7A46.toInt(), keywords = listOf("fiverr", "ফাইভার")),
        BrandSpec("upwork", "Upwork", "Up", "tech", 0xFF14A800.toInt(), 0xFF0E6F00.toInt(), keywords = listOf("upwork", "আপওয়ার্ক", "আপওয়ার্ক")),
        BrandSpec("pathao", "Pathao", "P", "product", 0xFFE63946.toInt(), 0xFF991B1B.toInt(), keywords = listOf("pathao", "পাঠাও")),
        BrandSpec("foodpanda", "foodpanda", "fp", "product", 0xFFD70F64.toInt(), 0xFF9D174D.toInt(), keywords = listOf("foodpanda", "ফুডপান্ডা")),
        BrandSpec("chaldal", "Chaldal", "CD", "product", 0xFFFACC15.toInt(), 0xFFEA580C.toInt(), textColor = 0xFF111827.toInt(), keywords = listOf("chaldal", "চালডাল")),
        BrandSpec("amazon", "Amazon", "a", "product", 0xFFFF9900.toInt(), 0xFF232F3E.toInt(), textColor = 0xFF111827.toInt(), keywords = listOf("amazon", "অ্যামাজন")),
        BrandSpec("daraz", "Daraz", "Dz", "product", 0xFFF85606.toInt(), 0xFFDC2626.toInt(), keywords = listOf("daraz", "দারাজ")),
        BrandSpec("aliexpress", "AliExpress", "AE", "product", 0xFFFF4747.toInt(), 0xFFE11D48.toInt(), keywords = listOf("aliexpress", "আলিএক্সপ্রেস", "alibaba", "আলিবাবা")),
        BrandSpec("shopify", "Shopify", "Sh", "product", 0xFF95BF47.toInt(), 0xFF5E8E3E.toInt(), textColor = 0xFF0F172A.toInt(), keywords = listOf("shopify", "শপিফাই")),
        BrandSpec("wordpress", "WordPress", "W", "tech", 0xFF21759B.toInt(), 0xFF0F4C69.toInt(), keywords = listOf("wordpress", "ওয়ার্ডপ্রেস", "ওয়ার্ডপ্রেস")),
        BrandSpec("meta", "Meta", "∞", "tech", 0xFF0866FF.toInt(), 0xFF00C2FF.toInt(), keywords = listOf("meta", "মেটা")),

        // === Currency Notes (Bangladesh Taka & USD) ===
        BrandSpec("bdt_1000", "৳১০০০ নোট", "৳১০০০", "currency", 0xFF9D174D.toInt(), 0xFFBE185D.toInt(), keywords = listOf("১০০০ টাকা", "1000 taka", "1000 টাকা", "হাজার টাকা")),
        BrandSpec("bdt_500", "৳৫০০ নোট", "৳৫০০", "currency", 0xFF0F766E.toInt(), 0xFF115E59.toInt(), keywords = listOf("৫০০ টাকা", "500 taka", "500 টাকা")),
        BrandSpec("bdt_200", "৳২০০ নোট", "৳২০০", "currency", 0xFFB45309.toInt(), 0xFFF59E0B.toInt(), keywords = listOf("২০০ টাকা", "200 taka")),
        BrandSpec("bdt_100", "৳১০০ নোট", "৳১০০", "currency", 0xFF1D4ED8.toInt(), 0xFF3B82F6.toInt(), keywords = listOf("১০০ টাকা", "100 taka")),
        BrandSpec("bdt_50", "৳৫০ নোট", "৳৫০", "currency", 0xFF9A3412.toInt(), 0xFFEA580C.toInt(), keywords = listOf("৫০ টাকা", "50 taka")),
        BrandSpec("bdt_note", "বাংলাদেশি টাকা", "৳", "currency", 0xFF047857.toInt(), 0xFF10B981.toInt(), keywords = listOf("টাকা", "taka", "bdt", "৳", "নোট")),
        BrandSpec("usd", "US Dollar", "$", "currency", 0xFF15803D.toInt(), 0xFF166534.toInt(), keywords = listOf("dollar", "usd", "ডলার", "$")),
        BrandSpec("bitcoin", "Bitcoin", "₿", "currency", 0xFFF7931A.toInt(), 0xFFB45309.toInt(), keywords = listOf("bitcoin", "btc", "বিটকয়েন", "crypto")),

        // === Flags ===
        BrandSpec("flag_bd", "Bangladesh", "🇧🇩", "flag", 0xFF006A4E.toInt(), 0xFFF42A41.toInt(), keywords = listOf("bangladesh", "বাংলাদেশ", "ঢাকা", "dhaka")),
        BrandSpec("flag_usa", "USA", "🇺🇸", "flag", 0xFF1D4ED8.toInt(), 0xFFDC2626.toInt(), keywords = listOf("usa", "america", "আমেরিকা")),
        BrandSpec("flag_uk", "UK", "🇬🇧", "flag", 0xFF1E3A8A.toInt(), 0xFFB91C1C.toInt(), keywords = listOf("uk", "london", "লন্ডন", "ব্রিটেন")),
        BrandSpec("flag_sa", "Saudi Arabia", "🇸🇦", "flag", 0xFF006C35.toInt(), 0xFF16A34A.toInt(), keywords = listOf("saudi", "সৌদি", "রিয়াদ", "রিয়াদ")),
        BrandSpec("flag_ae", "UAE / Dubai", "🇦🇪", "flag", 0xFF00732F.toInt(), 0xFFFF0000.toInt(), keywords = listOf("dubai", "uae", "দুবাই"))
    )

    val BRAND_MAP: Map<String, BrandSpec> = BRAND_LIST.associateBy { it.key }

    val BRAND_GROUPS: Map<String, List<BrandSpec>> = BRAND_LIST.groupBy { it.group }

    val CONTEXT_ICON_META: List<ContextIconMeta> = listOf(
        ContextIconMeta("rocket", "🚀", "Growth", 0xFFF97316.toInt(), listOf("growth", "launch", "শুরু", "দ্রুত", "উন্নতি", "ভাইরাল", "viral")),
        ContextIconMeta("chart_up", "📈", "Profit", 0xFF10B981.toInt(), listOf("profit", "লাভ", "income", "ইনকাম", "আয়", "আয়", "revenue", "roi", "বিক্রি")),
        ContextIconMeta("chart_down", "📉", "Loss", 0xFFEF4444.toInt(), listOf("loss", "লোকসান", "ক্ষতি", "ডাউন", "কম")),
        ContextIconMeta("shield", "🛡️", "Security", 0xFF38BDF8.toInt(), listOf("security", "নিরাপদ", "পিন", "otp", "ওটিপি", "password", "সুরক্ষা", "safe")),
        ContextIconMeta("warning", "⚠️", "Warning", 0xFFF59E0B.toInt(), listOf("warning", "সাবধান", "সতর্ক", "প্রতারণা", "scam", "fraud", "ভুল", "ঝুঁকি")),
        ContextIconMeta("check", "✅", "Verified", 0xFF10B981.toInt(), listOf("verified", "সঠিক", "অনুমোদিত", "approved", "correct", "সফল", "success")),
        ContextIconMeta("cross", "❌", "Avoid", 0xFFEF4444.toInt(), listOf("wrong", "ভুল", "নিষেধ", "never", "বন্ধ", "বাতিল", "fake")),
        ContextIconMeta("phone", "📱", "Mobile", 0xFF6366F1.toInt(), listOf("mobile", "মোবাইল", "phone", "ফোন", "app", "অ্যাপ")),
        ContextIconMeta("laptop", "💻", "Laptop", 0xFF0EA5E9.toInt(), listOf("laptop", "ল্যাপটপ", "computer", "কম্পিউটার", "website", "ওয়েবসাইট", "ওয়েবসাইট")),
        ContextIconMeta("bulb", "💡", "Idea", 0xFFFACC15.toInt(), listOf("idea", "আইডিয়া", "আইডিয়া", "tip", "টিপস", "কৌশল", "secret", "রহস্য")),
        ContextIconMeta("clock", "⏱️", "Time", 0xFFF59E0B.toInt(), listOf("time", "সময়", "সময়", "মিনিট", "minute", "দ্রুত", "24", "ঘণ্টা")),
        ContextIconMeta("gift", "🎁", "Bonus", 0xFFEC4899.toInt(), listOf("bonus", "বোনাস", "gift", "উপহার", "অফার", "offer", "free", "ফ্রি")),
        ContextIconMeta("cart", "🛒", "E-Commerce", 0xFFF97316.toInt(), listOf("order", "অর্ডার", "delivery", "ডেলিভারি", "shop", "দোকান", "product", "পণ্য")),
        ContextIconMeta("doc", "📄", "Document", 0xFF60A5FA.toInt(), listOf("nid", "passport", "পাসপোর্ট", "form", "ফর্ম", "document", "কাগজ", "দলিল")),
        ContextIconMeta("trophy", "🏆", "Winner", 0xFFFACC15.toInt(), listOf("winner", "সেরা", "best", "top", "চ্যাম্পিয়ন", "পুরস্কার", "সাফল্য")),
        ContextIconMeta("search", "🔍", "Search", 0xFF22D3EE.toInt(), listOf("search", "খুঁজুন", "সার্চ", "check", "যাচাই", "research")),
        ContextIconMeta("lock", "🔒", "Locked", 0xFFE11D48.toInt(), listOf("lock", "লক", "block", "ব্লক", "ban", "ব্যান", "secret")),
        ContextIconMeta("target", "🎯", "Goal", 0xFFEF4444.toInt(), listOf("goal", "লক্ষ্য", "target", "টার্গেট", "plan", "প্ল্যান", "strategy"))
    )

    private val customBrandCache = ConcurrentHashMap<String, BrandSpec>()

    /**
     * Generates and caches a clean custom brand badge when a term isn't in the preset catalog.
     */
    fun getOrCreateCustomBrand(name: String): BrandSpec {
        val rawClean = GeminiCodeBlueprint.cleanToken(name)
        // If it actually matches a preset brand, return the real brand directly!
        resolveBrands(rawClean, "", maxCount = 1).firstOrNull()?.let { return it }

        val clean = rawClean.filterNot {
            it == '{' || it == '}' || it == '[' || it == ']' || it == '"' || it == '\'' || it == '`' || it == '\\'
        }.trim().take(28).ifBlank { "Brand" }
        val key = "custom_" + clean.lowercase().replace(Regex("[^a-z0-9\u0980-\u09FF]+"), "_").trim('_').ifBlank { "item" }
        return customBrandCache.getOrPut(key) {
            val hash = clean.hashCode()
            val palette = listOf(
                0xFF2563EB.toInt() to 0xFF1E40AF.toInt(),
                0xFF10B981.toInt() to 0xFF047857.toInt(),
                0xFFF59E0B.toInt() to 0xFFB45309.toInt(),
                0xFFE11D48.toInt() to 0xFF9F1239.toInt(),
                0xFF7C3AED.toInt() to 0xFF5B21B6.toInt(),
                0xFF0891B2.toInt() to 0xFF155E75.toInt()
            )
            val pair = palette[kotlin.math.abs(hash) % palette.size]
            val glyph = clean.split(Regex("\\s+"))
                .map { it.filter { ch -> ch.isLetterOrDigit() || ch in '\u0980'..'\u09FF' } }
                .filter { it.isNotBlank() }
                .take(2)
                .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                .joinToString("")
                .ifBlank { "★" }
            BrandSpec(
                key = key,
                displayName = clean,
                shortGlyph = glyph,
                group = "custom",
                primaryColor = pair.first,
                secondaryColor = pair.second,
                keywords = listOf(clean.lowercase())
            )
        }
    }

    /**
     * Matches preset brands from slide title & subtitle (max [maxCount]).
     */
    fun resolveBrands(title: String, subtitle: String = "", maxCount: Int = 4): List<BrandSpec> {
        val hay = "$title $subtitle".lowercase()
        val matched = mutableListOf<BrandSpec>()
        for (b in BRAND_LIST) {
            val hit = b.keywords.any { rawKw ->
                val kw = rawKw.trim()
                if (kw.isEmpty()) return@any false
                val isShortAscii = kw.length <= 4 && kw.all { it.code < 128 && (it.isLetterOrDigit() || it == '-') }
                if (isShortAscii) {
                    Regex("""(?<![a-z0-9])${Regex.escape(kw)}(?![a-z0-9])""").containsMatchIn(hay)
                } else {
                    hay.contains(kw)
                }
            }
            if (hit) {
                if (matched.none { it.key == b.key }) matched.add(b)
                if (matched.size >= maxCount) break
            }
        }
        return matched
    }

    /**
     * Full showcase matcher returning brands, context icons, comparison & flow flags.
     */
    fun resolveShowcase(title: String, subtitle: String = "", cardStyle: String = ""): ShowcaseMatch {
        val hay = "$title $subtitle".lowercase()
        val brands = resolveBrands(title, subtitle, maxCount = 4)
        val icons = CONTEXT_ICON_META.filter { meta ->
            meta.keywords.any { kw -> hay.contains(kw) }
        }.take(3)
        val isComparison = cardStyle.equals("vs", ignoreCase = true) ||
            listOf(" vs ", "বনাম", "নাকি", "তুলনা", "পার্থক্য", "compare").any { hay.contains(it) }
        val isFlow = cardStyle.equals("flow", ignoreCase = true) ||
            listOf("->", "→", "তারপর", "ধাপ", "step").any { hay.contains(it) }
        val primary = brands.firstOrNull() ?: if (icons.isEmpty() && title.isNotBlank()) {
            null
        } else null
        return ShowcaseMatch(
            brands = brands,
            contextIcons = icons,
            primaryBrand = primary,
            isComparison = isComparison,
            isFlow = isFlow
        )
    }

    /**
     * Detects checkmark / cross / warning verdict badges and UI mockup hints automatically.
     */
    fun detectVerdictAndUi(
        title: String,
        subtitle: String = "",
        verdictHint: String = "",
        uiHint: String = ""
    ): VerdictUiResult {
        val vh = verdictHint.trim().lowercase()
        val uh = uiHint.trim().lowercase()
        val hay = "$title $subtitle".lowercase()

        val verdict = when {
            vh.contains("correct") || vh.contains("check") || vh.contains("right") || vh == "true" -> VerdictKind.CORRECT
            vh.contains("wrong") || vh.contains("cross") || vh.contains("bad") || vh == "false" -> VerdictKind.WRONG
            vh.contains("warn") || vh.contains("alert") -> VerdictKind.WARNING
            vh.contains("offer") || vh.contains("deal") || vh.contains("bonus") -> VerdictKind.OFFER
            vh.contains("info") -> VerdictKind.INFO
            listOf("ভুল করবেন না", "কখনোই করবেন না", "স্ক্যাম", "প্রতারণা", "scam", "fraud", "wrong", "mistake", "নিষেধ", "fake").any { hay.contains(it) } -> VerdictKind.WRONG
            listOf("সাবধান", "সতর্ক", "warning", "alert", "ঝুঁকি", "বিপদ").any { hay.contains(it) } -> VerdictKind.WARNING
            listOf("অফার", "ডিসকাউন্ট", "বোনাস", "discount", "offer", "ফ্রি", "free", "bonus").any { hay.contains(it) } -> VerdictKind.OFFER
            listOf("সঠিক", "অনুমোদিত", "verified", "correct", "সফল", "success", "guaranteed", "নিশ্চিত").any { hay.contains(it) } -> VerdictKind.CORRECT
            else -> VerdictKind.NONE
        }

        val (badgeText, badgeColor) = when (verdict) {
            VerdictKind.CORRECT -> "✓ সঠিক ও যাচাইকৃত" to 0xFF10B981.toInt()
            VerdictKind.WRONG -> "✕ সাবধান • ভুল" to 0xFFEF4444.toInt()
            VerdictKind.WARNING -> "⚠ সতর্কবার্তা" to 0xFFF59E0B.toInt()
            VerdictKind.OFFER -> "★ স্পেশাল অফার" to 0xFFEC4899.toInt()
            VerdictKind.INFO -> "ℹ গুরুত্বপূর্ণ" to 0xFF38BDF8.toInt()
            VerdictKind.NONE -> "" to 0xFF10B981.toInt()
        }

        val mockupType = when {
            uh.contains("search") -> "search"
            uh.contains("toggle") || uh.contains("switch") -> "toggle"
            uh.contains("checkout") || uh.contains("pay") || uh.contains("send") -> "checkout"
            uh.contains("button") || uh.contains("cta") || uh.contains("click") -> "button"
            listOf("সার্চ", "search", "খুঁজুন").any { hay.contains(it) } -> "search"
            listOf("চালু করুন", "বন্ধ করুন", "turn on", "enable", "toggle").any { hay.contains(it) } -> "toggle"
            listOf("পেমেন্ট", "send money", "অর্ডার", "cash out", "pay now", "buy").any { hay.contains(it) } -> "checkout"
            listOf("ক্লিক", "click", "সাবস্ক্রাইব", "subscribe", "ডাউনলোড", "download", "follow", "ফলো").any { hay.contains(it) } -> "button"
            else -> ""
        }

        val btnLabel = when (mockupType) {
            "checkout" -> "এখনই পেমেন্ট করুন"
            "toggle" -> "চালু আছে • ON"
            "search" -> "সার্চ হচ্ছে..."
            "button" -> if (hay.contains("subscribe") || hay.contains("সাবস্ক্রাইব")) "Subscribe করুন" else "ক্লিক করুন →"
            else -> ""
        }

        return VerdictUiResult(
            verdict = verdict,
            badgeText = badgeText,
            badgeColor = badgeColor,
            showUiMockup = mockupType.isNotBlank() || verdict == VerdictKind.CORRECT || verdict == VerdictKind.WRONG,
            mockupType = mockupType.ifBlank { if (verdict != VerdictKind.NONE) "card" else "" },
            buttonLabel = btnLabel
        )
    }
}
