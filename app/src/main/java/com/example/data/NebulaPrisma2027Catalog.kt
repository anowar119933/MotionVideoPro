package com.example.data

import com.example.graphics.ExactLogoResolver

/**
 * Nebula Prisma 2027 — Flagship Motion Graphics System.
 *
 * Synthesizes all 16 kinetic motion systems researched from the 4 uploaded reference videos:
 * - Form fill, live search typing + mechanical keyboard, Play Store install, AI chat prompt,
 *   website mockup builder, exact numbered step showcase, curved milestone + rolling money coins,
 *   3-month calendar heatmap, security dossier + copy credentials, stopwatch hook timer,
 *   checklist formula cards, comparison race bars, hub-spoke network, crowd filter spotlight,
 *   pinned storyboard thread fan, and animated cursor follow CTA.
 *
 * 100% ORIGINAL 2027 "Nebula Prisma" palette (NOT copying any reference video's colors!).
 * ZERO hardcoded video text — all text, labels, search queries, form fields, numbers,
 * and brand logos come dynamically from the user's manual script.
 */
enum class PrismaColorMood(
    val bgTop: Int,
    val bgMid: Int,
    val bgBottom: Int,
    val orbA: Int,
    val orbB: Int,
    val accentPrimary: Int,
    val accentSecondary: Int,
    val badgeInk: Int
) {
    // Hyper-Electric Turquoise + Bioluminescent Mint (Tutorials, Search, Forms, Tech)
    CYBER_MINT(
        bgTop = 0xFF040712.toInt(),
        bgMid = 0xFF0A142D.toInt(),
        bgBottom = 0xFF050B1C.toInt(),
        orbA = 0xFF00E5FF.toInt(),
        orbB = 0xFF34F5B0.toInt(),
        accentPrimary = 0xFF00F0FF.toInt(),
        accentSecondary = 0xFF34F5B0.toInt(),
        badgeInk = 0xFF03151B.toInt()
    ),
    // Solar Gold-Amber + Electric Emerald (Money, Profit, Milestones, Revenue)
    WEALTH_AMBER(
        bgTop = 0xFF070812.toInt(),
        bgMid = 0xFF14112B.toInt(),
        bgBottom = 0xFF060A18.toInt(),
        orbA = 0xFFFFB830.toInt(),
        orbB = 0xFF10F5A0.toInt(),
        accentPrimary = 0xFFFFC845.toInt(),
        accentSecondary = 0xFF2BF5A5.toInt(),
        badgeInk = 0xFF1A1002.toInt()
    ),
    // Plasma Coral-Crimson + Electric Amber (Warnings, Security, Hacking, Mistakes)
    ALERT_CORAL(
        bgTop = 0xFF0A0510.toInt(),
        bgMid = 0xFF220E24.toInt(),
        bgBottom = 0xFF080512.toInt(),
        orbA = 0xFFFF4D6D.toInt(),
        orbB = 0xFFFF9F43.toInt(),
        accentPrimary = 0xFFFF5E7E.toInt(),
        accentSecondary = 0xFFFFB347.toInt(),
        badgeInk = 0xFF23050C.toInt()
    ),
    // Iridescent Plasma Violet + Electric Cyan (Strategy, Comparisons, Storyboard, CTA)
    STRATEGY_VIOLET(
        bgTop = 0xFF050614.toInt(),
        bgMid = 0xFF161036.toInt(),
        bgBottom = 0xFF070B20.toInt(),
        orbA = 0xFFA06CFF.toInt(),
        orbB = 0xFF00D4FF.toInt(),
        accentPrimary = 0xFFB58CFF.toInt(),
        accentSecondary = 0xFF2CE6FF.toInt(),
        badgeInk = 0xFF110726.toInt()
    )
}

data class PrismaSceneSpec(
    val key: String,
    val title: String,
    val descriptionBn: String,
    val defaultMood: PrismaColorMood,
    val tags: List<String>
)

data class PrismaMatchResult(
    val sceneKey: String,
    val mood: PrismaColorMood,
    val explicitTriggered: Boolean,
    val exactStepLabel: String,
    val searchQuery: String,
    val formHint: String
)

object NebulaPrisma2027Catalog {

    val SCENES: List<PrismaSceneSpec> = listOf(
        PrismaSceneSpec(
            "form_fill_live", "Live Form Fill + Submit",
            "স্ক্রিপ্টের লেখা দিয়ে লাইভ ফর্ম পূরণ, কার্সর ক্লিক ও চেকমার্ক",
            PrismaColorMood.CYBER_MINT,
            listOf("ফর্ম", "পূরণ", "রেজিস্ট্রেশন", "সাইন আপ", "সাইনআপ", "অ্যাকাউন্ট খুলুন", "একাউন্ট খুলুন", "লগইন", "পাসওয়ার্ড", "পাসওয়ার্ড", "আবেদন", "continue with google", "sign up", "login", "form", "register", "fill")
        ),
        PrismaSceneSpec(
            "search_command_live", "Live Search Bar + Keyboard",
            "সঠিক লোগোসহ ব্রাউজার/AI সার্চ বারে স্ক্রিপ্টের লেখা টাইপ ও Enter",
            PrismaColorMood.CYBER_MINT,
            listOf("সার্চ", "খুঁজুন", "গুগল", "গুগোল", "গুগুল", "ব্রাউজার", "স্লাশ", "slash", "লিখে খুঁজুন", "ক্লিক করে লিখুন", "search", "type", "query", "lookup", "browse", "url", "ওয়েবসাইটে গিয়ে", "ওয়েবসাইটে গিয়ে")
        ),
        PrismaSceneSpec(
            "app_store_install", "Mobile App Store Install",
            "ফোনের Play Store / App Store-এ সার্চ, Install ও % ডাউনলোড",
            PrismaColorMood.CYBER_MINT,
            listOf("প্লে স্টোর", "অ্যাপ স্টোর", "ডাউনলোড", "ইনস্টল", "নামিয়ে নিন", "নামিয়ে নিন", "ইন্সটল", "play store", "app store", "install", "download")
        ),
        PrismaSceneSpec(
            "chat_prompt_builder", "AI Chat Composer + Reply",
            "চ্যাট বক্সে স্ক্রিপ্টের প্রম্পট টাইপ, সেন্ড ক্লিক ও উত্তর কার্ড",
            PrismaColorMood.STRATEGY_VIOLET,
            listOf("প্রম্পট", "চ্যাট", "রিপ্লাই", "উত্তর লিখছে", "নতুন চ্যাট", "মাস্টার প্রম্পট", "শর্টকাট", "prompt", "composer", "new chat", "ask ai", "reply")
        ),
        PrismaSceneSpec(
            "website_mockup_live", "Prompt → Live Storefront",
            "এক পাতার ওয়েবসাইট/দোকান মকআপ, পণ্যের কার্ড ও অর্ডার বাটন",
            PrismaColorMood.WEALTH_AMBER,
            listOf("ওয়েবসাইট বান", "ওয়েবসাইট বান", "এক পাতার", "ল্যান্ডিং পেজ", "দোকানের পেজ", "পণ্যের ছবি", "অর্ডার বাটন", "storefront", "landing page", "website mockup", "web page", "order button")
        ),
        PrismaSceneSpec(
            "step_number_showcase", "Exact Number + Logo Showcase",
            "স্ক্রিপ্টে বলা সঠিক সংখ্যা (১-৫+) ও লোগো লকআপ + স্টেপ রেইল",
            PrismaColorMood.STRATEGY_VIOLET,
            listOf("এক নম্বর", "দুই নম্বর", "তিন নম্বর", "চার নম্বর", "পাঁচ নম্বর", "১ নম্বর", "২ নম্বর", "৩ নম্বর", "৪ নম্বর", "৫ নম্বর", "প্রথম ধাপ", "দ্বিতীয় ধাপ", "তৃতীয় ধাপ", "ধাপ ১", "ধাপ ২", "ধাপ ৩", "দিন ০১", "দিন ১", "দিন ২", "পাঁচটি", "৫টি", "number", "step")
        ),
        PrismaSceneSpec(
            "curve_milestone_coins", "Rolling Money + Curve Nodes",
            "রোলিং টাকা কাউন্টার (৳০→লক্ষ্য), উড়ন্ত কয়েন ও কার্ভ মাইলস্টোন",
            PrismaColorMood.WEALTH_AMBER,
            listOf("লাখ টাকা", "হাজার টাকা", "মাসে আয়", "মাসে আয়", "ইনকাম", "লক্ষ্য", "গাইডলাইন", "মোট", "milestone", "revenue", "goal", "earn", "৳", "কয়েন", "profit curve")
        ),
        PrismaSceneSpec(
            "calendar_month_cards", "3-Month Calendar Heatmap",
            "মাস ১/২/৩ ক্যালেন্ডার গ্রিড, সেল ফিল ও সতর্কতা হাইলাইট",
            PrismaColorMood.WEALTH_AMBER,
            listOf("প্রথম মাস", "দ্বিতীয় মাস", "দ্বিতীয় মাস", "তৃতীয় মাস", "তৃতীয় মাস", "মাস ১", "মাস ২", "মাস ৩", "তিন মাস", "৩ মাস", "ক্যালেন্ডার", "calendar", "roadmap", "3 months", "month 1", "month 2", "month 3")
        ),
        PrismaSceneSpec(
            "security_dossier_scan", "Security Shield + Case File",
            "হ্যাজার্ড স্ট্রাইপ, পাসওয়ার্ড Copy, কেস ফাইল ও স্ট্যাম্প অ্যালার্ট",
            PrismaColorMood.ALERT_CORAL,
            listOf("হ্যাক", "হ্যাকার", "বিপজ্জনক", "সাবধান", "সুরক্ষিত", "গোপন তথ্য", "আমলনামা", "আইপি", "টেম্পোরারি", "নিরাপদ", "পাসওয়ার্ড", "স্ক্যাম", "প্রতারণা", "hack", "hacker", "confidential", "dossier", "temp mail", "temp-inbox", "warning", "security", "breach")
        ),
        PrismaSceneSpec(
            "stopwatch_hook_timer", "Explicit Seconds Stopwatch",
            "স্ক্রিপ্টে নির্দিষ্ট সেকেন্ড বললে স্টপওয়াচ ডায়াল ও কাউন্টডাউন (ভুয়া HOOK ব্যাজ নেই)",
            PrismaColorMood.ALERT_CORAL,
            listOf("তিন সেকেন্ড", "৩ সেকেন্ড", "৫ সেকেন্ড", "১০ সেকেন্ড", "১৫ সেকেন্ড", "৩০ সেকেন্ড", "৬০ সেকেন্ড", "স্টপওয়াচ", "স্টপওয়াচ", "টাইমার", "stopwatch", "timer", "countdown")
        ),
        PrismaSceneSpec(
            "checklist_formula_cards", "3-Row Formula & Checklist",
            "আমি কে/কী চাই/কেমন করে চাই বা ৩ ধাপের চেকমার্ক গ্লাস কার্ড",
            PrismaColorMood.CYBER_MINT,
            listOf("আমি কে", "কী চাই", "কি চাই", "কেমন করে", "চেক করো", "নিশ্চিত", "কাজ শেষ", "ফর্মুলা", "সূত্র", "দুটোই", "দাম ও", "checklist", "formula", "verified", "tasks")
        ),
        PrismaSceneSpec(
            "comparison_race_bars", "Vertical & Horizontal Race Bars",
            "বার চার্ট, তুলনামূলক টাইমলাইন ও কনফেটি বিজয় ব্যাজ",
            PrismaColorMood.WEALTH_AMBER,
            listOf("তুলনা", "কারো ৩ মাস", "কারো ৬ মাস", "কোনোদিনই না", "ফ্রি প্ল্যান", "প্রো প্ল্যান", "মোট", "লাভের হার", "বেশি", "বার চার্ট", "race bar", "bar chart", "comparison", "pricing", "plan")
        ),
        PrismaSceneSpec(
            "network_hub_cards", "Energy Hub-Spoke Network",
            "মাঝের লোগো/চরিত্র থেকে ৪-৬ নোডে আলোর রশ্মি সংযোগ",
            PrismaColorMood.STRATEGY_VIOLET,
            listOf("রেফার", "আরেকজনের কাছে", "নেটওয়ার্ক", "নেটওয়ার্ক", "সবকিছুর জন্য", "কানেক্ট", "প্ল্যাটফর্ম", "network", "referral", "connect", "hub", "ecosystem")
        ),
        PrismaSceneSpec(
            "crowd_filter_spotlight", "Crowd Filter Spotlight",
            "মানুষের সিলুয়েট গ্রিড — হেরে যাওয়া ফেড ও সফলদের গ্লো",
            PrismaColorMood.ALERT_CORAL,
            listOf("বেশিরভাগ মানুষ", "হেরে যায়", "হেরে যায়", "সবাই", "অনেকেই", "টিম", "দর্শক", "audience", "crowd", "majority", "fail", "everyone")
        ),
        PrismaSceneSpec(
            "pinned_storyboard_fan", "Pinned Storyboard Cards",
            "৩-৪টি পিন করা কার্ড লাল/নিওন সুতায় জোড়া ও চেকমার্ক",
            PrismaColorMood.STRATEGY_VIOLET,
            listOf("স্টোরিবোর্ড", "দৃশ্য অনুযায়ী", "দৃশ্য ১", "দৃশ্য ২", "তিনটি ওয়েবসাইট", "তিনটি ওয়েবসাইট", "নমুনা বানাও", "ক্যাপশন", "হ্যাশট্যাগ", "storyboard", "pinned", "cards", "hashtag", "caption")
        ),
        PrismaSceneSpec(
            "follow_cta_cursor", "Animated Follow / Save CTA",
            "সঠিক লোগোসহ + ফলো / সেভ / কমেন্ট বাটনে কার্সর ক্লিক ও কনফেটি",
            PrismaColorMood.STRATEGY_VIOLET,
            listOf("ফলো", "ফলো করুন", "ফলো দিয়ে", "ফলো দিয়ে", "সেভ করে রাখো", "পাঠিয়ে দাও", "পাঠিয়ে দাও", "লাইক দিন", "কমেন্টে লেখো", "কমেন্টে লিখুন", "সাবস্ক্রাইব", "ধন্যবাদ", "follow", "save", "like", "subscribe", "comment", "share", "thank you")
        ),
        PrismaSceneSpec(
            "ai_tools_showcase", "All AI Tools / Exact Tool Spotlight",
            "এআই বললে সব AI টুলস গ্রিড, নির্দিষ্ট টুলের নাম বললে সেই টুলের স্পটলাইট",
            PrismaColorMood.CYBER_MINT,
            listOf("এআই", "এআই টুল", "এআই টুলস", "কৃত্রিম বুদ্ধিমত্তা", "আর্টিফিশিয়াল ইন্টেলিজেন্স", "ai tool", "ai tools", "artificial intelligence", "ai", "chatgpt", "gemini", "claude", "perplexity", "midjourney", "elevenlabs", "gamma", "lovable", "চ্যাটজিপিটি", "জেমিনাই", "জেমিনি", "ক্লড", "মিডজার্নি", "পারপ্লেক্সিটি")
        ),
        PrismaSceneSpec(
            "cartoon_style_stage", "Multi-Style Animated Cartoon",
            "কার্টুন বললে ৪ ভিন্ন অ্যানিমেটেড স্টাইল (2D সেল, কমিক পপ, চিবি, ফিল্মস্ট্রিপ)",
            PrismaColorMood.STRATEGY_VIOLET,
            listOf("কার্টুন", "কাটুন", "কার্টুন ভিডিও", "কার্টুন এনিমেশন", "টুডি কার্টুন", "থ্রিডি কার্টুন", "কমিক", "চিবি", "ম্যাসকট", "cartoon", "2d cartoon", "3d cartoon", "comic", "chibi", "anime", "mascot")
        ),
        PrismaSceneSpec(
            "live_writing_canvas", "Live Pen-Write / Typewriter Stage",
            "লেখা/টাইপিং বললে নোটবুকে কলমের অ্যানিমেশনসহ স্ক্রিপ্টের লেখা লাইভ উঠে আসবে",
            PrismaColorMood.CYBER_MINT,
            listOf("লেখা", "লিখা", "লিখে", "লেখে", "লিখুন", "লিখবেন", "টাইপ", "টাইপিং", "স্ক্রিপ্ট লেখা", "কনটেন্ট লেখা", "ব্লগ", "আর্টিকেল", "হাতে লেখা", "write", "writing", "writer", "blog", "article", "copywriting", "typewriter", "handwriting")
        ),
        PrismaSceneSpec(
            "ad_promo_showcase", "Multi-Style Ad & Promotion Slides",
            "বিজ্ঞাপন/অ্যাড/প্রমোশন বললে ৪ ভিন্ন কমার্শিয়াল স্লাইড স্টাইল",
            PrismaColorMood.WEALTH_AMBER,
            listOf("বিজ্ঞাপন", "এড", "অ্যাড", "প্রমোশন", "প্রমো", "মার্কেটিং", "ক্যাম্পেইন", "অফার", "ডিসকাউন্ট", "ছাড়", "ছাড়", "বিক্রি", "সেল", "advertisement", "promotion", "promo", "campaign", "offer", "discount", "sale", "ads", "ad")
        )
    )

    private val explicitPrismaTagRegex = Regex(
        """\[\s*(?:prisma|nebula|প্রিজমা|নেবুলা)\s*[:=]\s*([^\]|]+)\s*]""",
        RegexOption.IGNORE_CASE
    )
    private val explicitSearchTagRegex = Regex(
        """\[\s*(?:search|সার্চ|query|কমান্ড)\s*[:=]\s*([^\]|]+)\s*]""",
        RegexOption.IGNORE_CASE
    )
    private val explicitFormTagRegex = Regex(
        """\[\s*(?:form|ফর্ম)\s*[:=]\s*([^\]|]+)\s*]""",
        RegexOption.IGNORE_CASE
    )

    fun findSceneByKeyOrTag(raw: String): PrismaSceneSpec? {
        val norm = raw.trim().lowercase()
        if (norm.isEmpty()) return null
        return SCENES.firstOrNull { it.key == norm || it.title.lowercase() == norm }
            ?: SCENES.firstOrNull { s -> s.tags.any { norm.contains(it.lowercase()) } }
    }

    fun moodForSceneAndText(sceneKey: String, text: String): PrismaColorMood {
        val lower = text.lowercase()
        if (listOf("হ্যাক", "বিপজ্জনক", "সাবধান", "ভুল", "হেরে", "স্ক্যাম", "প্রতারণা", "hack", "danger", "scam", "warning").any { lower.contains(it) }) {
            return PrismaColorMood.ALERT_CORAL
        }
        if (listOf("টাকা", "লাখ", "হাজার", "লাভ", "আয়", "আয়", "৳", "$", "profit", "earn", "income", "price").any { lower.contains(it) }) {
            return PrismaColorMood.WEALTH_AMBER
        }
        return SCENES.firstOrNull { it.key == sceneKey }?.defaultMood ?: PrismaColorMood.CYBER_MINT
    }

    fun matchLine(rawText: String, settingDetails: String = "", explicitIconHint: String = ""): PrismaMatchResult? {
        val combined = "$rawText $settingDetails"
        val lower = combined.lowercase()

        val explicitSceneVal = explicitPrismaTagRegex.find(combined)?.groupValues?.getOrNull(1)?.trim()
        val explicitSearchVal = explicitSearchTagRegex.find(combined)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        val explicitFormVal = explicitFormTagRegex.find(combined)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        val explicitScene = explicitSceneVal?.let { findSceneByKeyOrTag(it) }

        val stepLabel = ScriptNumberExtractor.extractStepNumber(combined, zeroPad = false)

        if (explicitScene != null || explicitSearchVal.isNotBlank() || explicitFormVal.isNotBlank()) {
            val key = explicitScene?.key
                ?: if (explicitFormVal.isNotBlank()) "form_fill_live" else "search_command_live"
            return PrismaMatchResult(
                sceneKey = key,
                mood = moodForSceneAndText(key, combined),
                explicitTriggered = true,
                exactStepLabel = stepLabel,
                searchQuery = ScriptNumberExtractor.extractSearchQuery(combined, explicitSearchVal),
                formHint = explicitFormVal
            )
        }

        // Auto-match unmistakable digital/AI/tutorial/form/search/security/cartoon/writing/ad/CTA lines
        val strictBrand = ExactLogoResolver.matchStrictBrandOnly(combined, explicitIconHint)
        val hasShortAsciiTrigger = listOf("ai", "ad", "ads", "2d", "3d").any {
            BengaliKeywordMatcher.containsSmartWord(lower, it)
        }
        val hasTechOrBizIntent = strictBrand != null || hasShortAsciiTrigger ||
            listOf(
                "এআই", "কৃত্রিম বুদ্ধিমত্তা", "আর্টিফিশিয়াল ইন্টেলিজেন্স",
                "কার্টুন", "কাটুন", "কমিক", "চিবি", "ম্যাসকট", "cartoon", "comic", "chibi", "anime",
                "লেখা", "লিখা", "লিখে", "লেখে", "লিখুন", "লিখবেন", "টাইপ", "টাইপিং", "ব্লগ", "আর্টিকেল", "writing", "typewriter", "handwriting",
                "বিজ্ঞাপন", "এড", "অ্যাড", "প্রমোশন", "প্রমো", "মার্কেটিং", "ক্যাম্পেইন", "অফার", "ডিসকাউন্ট", "ছাড়", "ছাড়", "advertisement", "promotion", "promo",
                "ওয়েবসাইট", "ওয়েবসাইট", "অ্যাপ", "সার্চ", "ফর্ম", "লগইন", "সাইন আপ", "প্রম্পট",
                "পাসওয়ার্ড", "পাসওয়ার্ড", "হ্যাক", "ডাউনলোড", "ইনস্টল", "প্লে স্টোর", "অ্যাপ স্টোর", "ফলো",
                "সাবস্ক্রাইব", "লাখ টাকা", "মাসে আয়", "মাসে আয়", "মাস ১", "মাস ২", "মাস ৩", "তিন সেকেন্ড",
                "৩ সেকেন্ড", "স্টপওয়াচ", "স্টপওয়াচ", "টাইমার", "স্টোরিবোর্ড", "ক্যাপশন", "হ্যাশট্যাগ", "ব্রাউজার", "স্লাশ", "ক্লড", "চ্যাটজিপিটি",
                "জেমিনাই", "জেমিনি", "ফেসবুক", "ইউটিউব", "গুগল", "ইনস্টাগ্রাম", "হোয়াটসঅ্যাপ", "সেভ করে রাখো", "কমেন্টে",
                "ধাপ ১", "ধাপ ২", "ধাপ ৩", "এক নম্বর", "দুই নম্বর", "তিন নম্বর", "চার নম্বর", "পাঁচ নম্বর"
            ).any { lower.contains(it) }

        if (!hasTechOrBizIntent) return null

        val aiToolKeys = setOf(
            "chatgpt", "gemini", "claude", "perplexity", "midjourney",
            "canva", "elevenlabs", "gamma", "lovable", "turboscribe",
            "gemini_notebook", "photopea", "capcut", "figma", "notion"
        )

        // Score every scene by keyword hit count & specificity so best-fit scene ALWAYS wins!
        val scored = SCENES.mapNotNull { spec ->
            var score = 0
            spec.tags.forEach { tag ->
                val tl = tag.lowercase()
                val hit = if (tl.length <= 3 && tl.all { it.code < 128 }) {
                    BengaliKeywordMatcher.containsSmartWord(lower, tl)
                } else {
                    lower.contains(tl)
                }
                if (hit) score += if (tl.length >= 6) 4 else 2
            }
            if (spec.key == "ai_tools_showcase" && strictBrand != null && strictBrand.key in aiToolKeys) {
                score += 5
            }
            if (score > 0) spec to score else null
        }

        val best = scored.maxByOrNull { it.second }?.first
            ?: if (strictBrand != null && strictBrand.key in aiToolKeys) {
                SCENES.firstOrNull { it.key == "ai_tools_showcase" }
            } else {
                null
            }
            ?: return null

        return PrismaMatchResult(
            sceneKey = best.key,
            mood = moodForSceneAndText(best.key, combined),
            explicitTriggered = false,
            exactStepLabel = stepLabel,
            searchQuery = if (best.key in setOf("search_command_live", "chat_prompt_builder", "app_store_install")) {
                ScriptNumberExtractor.extractSearchQuery(combined)
            } else "",
            formHint = ""
        )
    }

    /**
     * Applies Nebula Prisma 2027 choreography, EXACT brand logo lockup, EXACT spoken step number,
     * and dynamic search/form text extraction while stripping helper tags cleanly.
     */
    fun applyToSlide(
        slide: MotionSlide,
        rawText: String = slide.text,
        forcePrismaMode: Boolean = false
    ): MotionSlide {
        val match = matchLine(rawText, slide.settingDetails, slide.explicitIconHint)
        val cleanedText = slide.text
            .replace(explicitPrismaTagRegex, "")
            .replace(explicitSearchTagRegex, "")
            .replace(explicitFormTagRegex, "")
            .replace(Regex("""\s{2,}"""), " ")
            .trim()

        if (match == null && !forcePrismaMode) return slide

        val resolvedBrand = ExactLogoResolver.matchStrictBrandOnly("$rawText ${slide.settingDetails}", slide.explicitIconHint)
        val exactStep = match?.exactStepLabel?.ifBlank {
            ScriptNumberExtractor.extractStepNumber(rawText, zeroPad = false)
        } ?: ScriptNumberExtractor.extractStepNumber(rawText, zeroPad = false)
        val totalItems = ScriptNumberExtractor.extractTotalCount(rawText, slide.stepCountTotal)
        val moneyCounter = ScriptNumberExtractor.extractMoneyOrMetricCounter(rawText)
        val resolvedScene = match?.sceneKey
            ?: slide.prismaSceneKey.ifBlank { "step_number_showcase" }

        return slide.copy(
            text = cleanedText.ifBlank { slide.text },
            prismaSceneKey = resolvedScene,
            stepNumberLabel = exactStep, // "" when no number spoken — NEVER fake index+1!
            stepCountTotal = totalItems,
            searchQueryHint = match?.searchQuery?.ifBlank { slide.searchQueryHint } ?: slide.searchQueryHint,
            formFieldsHint = match?.formHint?.ifBlank { slide.formFieldsHint } ?: slide.formFieldsHint,
            counterValue = if (moneyCounter != null && moneyCounter.value > 0L) moneyCounter.value else slide.counterValue,
            counterPrefix = if (moneyCounter != null && moneyCounter.prefix.isNotEmpty()) moneyCounter.prefix else slide.counterPrefix,
            counterSuffix = if (moneyCounter != null && moneyCounter.suffix.isNotEmpty()) moneyCounter.suffix else slide.counterSuffix,
            brandLogoKey = resolvedBrand?.key ?: slide.brandLogoKey,
            obsidianIconKey = if (resolvedBrand?.kind == com.example.graphics.ResolvedIconKind.OBSIDIAN_TOOL) resolvedBrand.key else slide.obsidianIconKey,
            theme = NewspaperTheme.NEBULA_PRISMA_2027,
            backdrop = SceneBackdrop.NEBULA_PRISMA_2027_STAGE
        )
    }

    val SAMPLE_PRISMA_SCRIPT: String = """
        [00:00 - 00:04] [prisma:curve_milestone_coins] [logo:claude] ক্লড দিয়ে ৩ মাসে ১ লাখ টাকা ইনকাম করার প্রপার গাইডলাইন।
        [00:04 - 00:08] [prisma:search_command_live] [logo:claude] [search:claude.ai] ব্রাউজারে claude.ai লিখে সার্চ করুন আর Enter চাপুন।
        [00:08 - 00:12] [prisma:app_store_install] [logo:playstore] ফোনে Play Store থেকে Claude অ্যাপটি খুঁজে ইনস্টল করুন।
        [00:12 - 00:16] [prisma:form_fill_live] [logo:google] [form:Name=রাহিম আহমেদ; Email=rahim@gmail.com; Password=••••••••] Continue with Google দিয়ে ফর্ম পূরণ করে অ্যাকাউন্ট খুলুন।
        [00:16 - 00:20] [prisma:step_number_showcase] [logo:chatgpt] ১ নম্বর টিপস: ChatGPT বা Claude কে স্পষ্ট প্রশ্ন লিখুন।
        [00:20 - 00:24] [prisma:website_mockup_live] আমার শাড়ির দোকানের জন্য দাম ও WhatsApp অর্ডার বাটনসহ এক পাতার ওয়েবসাইট বানাও।
        [00:24 - 00:28] [prisma:stopwatch_hook_timer] ভিডিওর প্রথম ৩ সেকেন্ডে দর্শককে আটকে রাখার মতো হুক তৈরি করুন।
        [00:28 - 00:32] [prisma:security_dossier_scan] [logo:temp_mail] ২ নম্বর সতর্কতা: অচেনা সাইটে আসল জিমেইল না দিয়ে টেম্প মেইল ব্যবহার করুন।
        [00:32 - 00:36] [prisma:checklist_formula_cards] ৩টি বিষয় লিখুন: আমি কে, কী চাই, আর কেমন করে চাই।
        [00:36 - 00:40] [prisma:comparison_race_bars] প্রথম মাসে ১০ হাজার, দ্বিতীয় মাসে ৩০ হাজার, তৃতীয় মাসে ৬০ হাজার — মোট ১ লাখ।
        [00:40 - 00:44] [prisma:follow_cta_cursor] [logo:facebook] এমন কাজের ভিডিও পেতে এখনই ফেসবুক পেজটি ফলো করে রাখুন!
    """.trimIndent()
}
