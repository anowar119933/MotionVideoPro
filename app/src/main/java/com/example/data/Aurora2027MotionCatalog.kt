package com.example.data

import com.example.graphics.ExactLogoResolver

/**
 * Aurora Neo 2027 — Flagship Motion Card Scene Catalog.
 *
 * Synthesizes the best motion choreography from BOTH uploaded reference videos
 * into a 100% dynamic, brand-new 2027 visual design system:
 * - Zero hardcoded video text (all cards, numbers, comparisons, hubs, and captions come from user's script).
 * - Zero wrong logos (brand logos only appear when named in script or explicitly tagged).
 * - Expressive human character roles integrated cleanly inside animated card scenes.
 */
data class AuroraSceneSpec(
    val key: String,
    val title: String,
    val descriptionBn: String,
    val tags: List<String>
)

data class AuroraMatchResult(
    val sceneKey: String,
    val explicitTriggered: Boolean,
    val matchedBrandKey: String,
    val stepIndex: Int,
    val totalSteps: Int
)

object Aurora2027MotionCatalog {

    val SCENES: List<AuroraSceneSpec> = listOf(
        AuroraSceneSpec(
            "shutter_showcase",
            "3D Glass Shutter Cards",
            "লক করা ৩টি গ্লাস কার্ড খুলে পয়েন্ট রিভিল",
            listOf("shutter", "three_cards", "৩টা ব্যবসা", "৩টি ব্যবসা", "তিনটা ব্যবসা", "তিনটি ব্যবসা", "৩টি উপায়", "তিনটা উপায়", "৩টা নিয়ম", "৩টি টিপস")
        ),
        AuroraSceneSpec(
            "split_compare_strike",
            "Split Compare + Strike Stamp",
            "বাম কার্ডে লাল স্ট্রাইক-থ্রু বনাম ডান কার্ডে চেকমার্ক",
            listOf("compare", "vs", "বনাম", "পার্থক্য", "ইচ্ছা", "প্রয়োজন", "প্রয়োজন", "পুশ", "পুল", "ভুল বনাম সঠিক", "আগে কাটে", "বন্ধ হয়ে যায়", "বন্ধ হয়ে যায়")
        ),
        AuroraSceneSpec(
            "formula_calc_board",
            "Animated Formula & Profit Counter",
            "রোলিং নাম্বারসহ লাইভ হিসাব ও লাভের ফর্মুলা কার্ড",
            listOf("formula", "calc", "সহজ হিসাব", "গড় লাভ", "গড় লাভ", "দিনে বিক্রি", "মাসে লাভ", "হিসাব", "পুঁজি", "roi", "লাভ-ক্ষতি", "বাজেট", "টাকা লাভ")
        ),
        AuroraSceneSpec(
            "hub_spoke_network",
            "Hub & Spoke Energy Network",
            "মাঝের আইকন থেকে চারদিকে সংযুক্ত নেটওয়ার্ক কার্ড",
            listOf("network", "hub", "মিস্ত্রি", "প্লাম্বার", "ইলেকট্রিশিয়ান", "এলাকার", "সবার কাছে", "লিঙ্ক", "নেটওয়ার্ক", "হাসপাতাল", "ক্লিনিক", "চেম্বার", "ঘনবসতি")
        ),
        AuroraSceneSpec(
            "prohibition_slam",
            "Cross-Out Prohibition Slam",
            "একের পর এক কার্ডে লাল নিষেধাজ্ঞা রিং অ্যানিমেশন",
            listOf("no_ads", "prohibit", "দিতে হয় না", "দিতে হয় না", "ডাকতে হয় না", "ডাকতে হয় না", "অফারও দিতে হয় না", "মেয়াদোত্তীর্ণ", "ভেজাল", "নিম্নমানের", "রাগ", "নিষেধ")
        ),
        AuroraSceneSpec(
            "checklist_pills_cascade",
            "Bento Checklist Cascade",
            "বাম-ডান থেকে স্প্রিং স্লাইড করা চেকলিস্ট কার্ড",
            listOf("checklist", "points", "সুবিধা", "কারণ", "কৌশল", "নিয়ম", "নিয়ম", "চাবি", "ধাপ", "টিপস", "পদ্ধতি", "কিভাবে শুরু")
        ),
        AuroraSceneSpec(
            "bar_growth_stage",
            "Neon Growth Bar Chart",
            "বাড়ন্ত গ্লাস গ্রেডিয়েন্ট বার চার্ট ও তুলনা কার্ড",
            listOf("bar_chart", "growth_bar", "লাভের হার", "বেশি লাভ", "কম লাভ", "মাঝারি", "পরিমাণ", "তুলনা", "বেশি থাকে")
        ),
        AuroraSceneSpec(
            "line_curve_milestone",
            "Profit Curve & Reserve Card",
            "সময়ের সাথে বাড়ন্ত লাইন গ্রাফ ও সতর্কতা জোন",
            listOf("curve", "graph", "ধৈর্য", "পরিচিত হতে", "৬ মাস", "২-৬ মাস", "বিক্রি কম", "রিজার্ভ", "আলাদা করে রাখুন", "মাস ধরে")
        ),
        AuroraSceneSpec(
            "timeline_map_pin",
            "Smart Radar Map Card",
            "ডার্ক নিওন ম্যাপ গ্রিড ও পালসিং লোকেশন পিন",
            listOf("map_pin", "radar_map", "গুগল ম্যাপ", "google map", "জায়গাই রাজা", "জায়গাই রাজা", "সকাল, দুপুর", "কত মানুষ যায়", "আশেপাশে", "লোকেশন", "ঠিকানা", "ফোন নম্বর")
        ),
        AuroraSceneSpec(
            "character_spotlight_cards",
            "Role Character + Floating Cards",
            "এক্সপ্রেসিভ চরিত্র ও পাশে মোশন কার্ড এক্সপ্লেইনার",
            listOf("character_card", "role_card", "কাস্টমার", "গ্রাহক", "ফার্মাসিস্ট", "ডাক্তার", "মালিক", "দোকানদার", "চাচা", "সম্পর্ক", "অর্ডার", "ডেলিভারি", "ডিগ্রি", "লাইসেন্স")
        ),
        AuroraSceneSpec(
            "bento_decision_trio",
            "3-Column Decision Matrix",
            "৩টি অপশন কার্ডের হাইলাইট ও টিকমার্ক তুলনা",
            listOf("decision", "matrix", "কোনটা আপনার জন্য", "কোনটি আপনার জন্য", "বেছে নিন", "তিনটার মধ্যে", "স্বভাব", "একটা দিয়েই শুরু")
        ),
        AuroraSceneSpec(
            "cta_subscribe_stage",
            "Interactive Poll & Subscribe CTA",
            "কমেন্ট পোল চিপস, চরিত্রের বিদায় ও সাবস্ক্রাইব বাটন",
            listOf("cta", "subscribe", "সাবস্ক্রাইব", "কমেন্টে লিখুন", "লাইক", "আল্লাহ হাফেজ", "বেল আইকন", "সাথেই থাকুন", "শেয়ার করুন")
        )
    )

    private val explicitAuroraTagRegex = Regex(
        """\[\s*(?:aurora|card|কার্ড|মডেল|স্লাইড)\s*[:=]\s*([^\]|]+)\s*]""",
        RegexOption.IGNORE_CASE
    )
    private val stepRegex = Regex("""([১-৯1-9])\s*(?:নম্বর|নাম্বার|তম|নং|\.)""")

    fun findSceneByKeyOrTag(raw: String): AuroraSceneSpec? {
        val norm = raw.trim().lowercase()
        if (norm.isEmpty()) return null
        return SCENES.firstOrNull { it.key == norm || it.title.lowercase() == norm }
            ?: SCENES.firstOrNull { s -> s.tags.any { norm.contains(it.lowercase()) } }
    }

    fun matchLine(rawText: String, settingDetails: String = "", explicitIconHint: String = ""): AuroraMatchResult? {
        val combined = "$rawText $settingDetails"
        val lower = combined.lowercase()

        val explicitSceneVal = explicitAuroraTagRegex.find(combined)?.groupValues?.getOrNull(1)?.trim()
        val explicitScene = explicitSceneVal?.let { findSceneByKeyOrTag(it) }
        val strictBrand = ExactLogoResolver.matchStrictBrandOnly(combined, explicitIconHint)

        if (explicitScene != null) {
            return AuroraMatchResult(
                sceneKey = explicitScene.key,
                explicitTriggered = true,
                matchedBrandKey = strictBrand?.key.orEmpty(),
                stepIndex = extractStepIndex(lower),
                totalSteps = 4
            )
        }

        // Auto-detect Aurora 2027 motion card scene from plain Bengali/English business script
        val autoScene = SCENES.firstOrNull { spec ->
            spec.tags.any { tag ->
                val tl = tag.lowercase()
                if (tl.length <= 3 && tl.all { it.code < 128 }) {
                    BengaliKeywordMatcher.containsSmartWord(lower, tl)
                } else {
                    lower.contains(tl)
                }
            }
        } ?: return null

        // Never hijack pure dramatic village/family story lines unless explicitly tagged
        val isBusinessOrExplainer = PipeScriptParser.isSunburstExplainerSlide(rawText, settingDetails) ||
            strictBrand != null ||
            listOf("ব্যবসা", "দোকান", "লাভ", "পুঁজি", "কাস্টমার", "বিজ্ঞাপন", "মার্কেটিং", "এসইও", "এআই", "হিসাব", "ফার্মেসি", "মুদি", "হার্ডওয়্যার", "হার্ডওয়্যার", "সাবস্ক্রাইব", "টিপস", "নিয়ম", "নিয়ম", "চাবি", "কৌশল", "অর্ডার", "ডেলিভারি", "ai", "seo", "business", "profit", "sales", "marketing", "roi")
                .any { lower.contains(it) }

        if (!isBusinessOrExplainer) return null

        return AuroraMatchResult(
            sceneKey = autoScene.key,
            explicitTriggered = false,
            matchedBrandKey = strictBrand?.key.orEmpty(),
            stepIndex = extractStepIndex(lower),
            totalSteps = 4
        )
    }

    private fun extractStepIndex(lower: String): Int {
        val m = stepRegex.find(lower)?.groupValues?.getOrNull(1) ?: return 0
        return when (m) {
            "১", "1" -> 1
            "২", "2" -> 2
            "৩", "3" -> 3
            "৪", "4" -> 4
            "৫", "5" -> 5
            "৬", "6" -> 6
            else -> 0
        }
    }

    /**
     * Applies Aurora Neo 2027 scene choreography and strict brand logo matching.
     * Strips `[aurora:...]` helper tags from visible caption text cleanly.
     */
    fun applyToSlide(
        slide: MotionSlide,
        rawText: String = slide.text,
        forceAuroraMode: Boolean = false
    ): MotionSlide {
        val match = matchLine(rawText, slide.settingDetails, slide.explicitIconHint)
        val cleanedText = slide.text
            .replace(explicitAuroraTagRegex, "")
            .replace(Regex("\\s{2,}"), " ")
            .trim()

        if (match == null && !forceAuroraMode) return slide

        val resolvedBrand = ExactLogoResolver.matchStrictBrandOnly(rawText, slide.explicitIconHint)
        val resolvedScene = match?.sceneKey
            ?: slide.auroraSceneKey.ifBlank { "character_spotlight_cards" }

        return slide.copy(
            text = cleanedText.ifBlank { slide.text },
            auroraSceneKey = resolvedScene,
            // ONLY set brandLogoKey / obsidianIconKey if a real brand name appeared in the script!
            obsidianIconKey = if (resolvedBrand?.kind == com.example.graphics.ResolvedIconKind.OBSIDIAN_TOOL) resolvedBrand.key else "",
            brandLogoKey = resolvedBrand?.key.orEmpty(),
            theme = NewspaperTheme.AURORA_2027,
            backdrop = SceneBackdrop.AURORA_2027_STAGE
        )
    }

    fun extractDynamicNumbers(text: String, maxCount: Int = 4): List<String> {
        val rx = Regex("""(?:৳|\$)?\s*[0-9০-৯][0-9০-৯,./\-]*\s*%?""")
        return rx.findAll(text)
            .map { it.value.trim() }
            .filter { it.length >= 1 && it.any { ch -> ch.isDigit() || ch in '০'..'৯' } }
            .take(maxCount)
            .toList()
    }

    fun extractBulletPhrases(text: String, maxCount: Int = 4): List<String> {
        val clean = text.replace(Regex("""\[.*?]"""), "")
            .replace(Regex("""^\s*[0-9০-৯]{1,2}\s*[.):\-–—]\s+"""), "")
            .trim()
        if (clean.isEmpty()) return emptyList()
        val split = clean.split(Regex("[,;|—–।!?]+"))
            .map { it.trim() }
            .filter { it.length >= 2 }
        if (split.size >= 2) return split.take(maxCount)

        val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.size <= 3) return listOf(clean)
        val chunkSize = ((words.size + maxCount - 1) / maxCount).coerceAtLeast(1)
        return words.chunked(chunkSize)
            .map { it.joinToString(" ") }
            .take(maxCount)
    }

    val GEMINI_AURORA_PROMPT_EXTENSION: String = """
        === AURORA NEO 2027 MOTION CARD TAGS (STRICT LOGO MATCH + 2027 GLASS UI) ===
        You can trigger flagship 2027 glassmorphism motion cards & animated character explanations using `[aurora:KEY]`.
        Logos ONLY appear when you actually write the brand name (e.g., Facebook, YouTube, WhatsApp, bKash, Nagad, Google Maps, Canva, ChatGPT, Gemini, Perplexity, Photopea, CapCut) or `[icon:KEY]`.
        Card Scene Tags ([aurora:KEY]):
        - shutter_showcase (3 animated glass shutter cards unlocking items)
        - split_compare_strike (left red strike-through vs right mint check card)
        - formula_calc_board (live rolling profit/budget calculation formula card)
        - hub_spoke_network (central icon radiating beams to 4 floating cards)
        - prohibition_slam (cards with animated red cross-out rings)
        - checklist_pills_cascade (alternating spring checklist cards + step tracker)
        - bar_growth_stage (glowing gradient comparison bar chart)
        - line_curve_milestone (rising growth curve + warning/reserve card)
        - timeline_map_pin (smart neon map grid with pulsing location pin)
        - character_spotlight_cards (expressive character role beside floating glass cards)
        - bento_decision_trio (3-column decision matrix cards)
        - cta_subscribe_stage (poll chips, waving character & subscribe button)
    """.trimIndent()

    val SAMPLE_AURORA_SCRIPT: String = """
        [00:00 - 00:04] [aurora:shutter_showcase] এমন ৩টি ব্যবসা যেখানে কাস্টমার নিজেই আসে: ফার্মেসি, মুদি দোকান, হার্ডওয়্যার।
        [00:04 - 00:08] [aurora:prohibition_slam] বিজ্ঞাপন দিতে হয় না, ডেকে আনতে হয় না, অফারও দিতে হয় না।
        [00:08 - 00:12] [aurora:split_compare_strike] নতুন জামা বা রেস্টুরেন্ট হলো ইচ্ছা, কিন্তু ওষুধ, চাল-ডাল আর মেরামত হলো প্রয়োজন।
        [00:12 - 00:16] [aurora:formula_calc_board] দিনে বিক্রি ৳১৫,০০০ × গড় লাভ ১০% = দিনে ৳১,৫০০, মাসে প্রায় ৳৪৫,০০০ লাভ!
        [00:16 - 00:20] [aurora:hub_spoke_network] এলাকার মিস্ত্রি, প্লাম্বার, ইলেকট্রিশিয়ান আর ডাক্তারের চেম্বার থেকেই আসে নিয়মিত কাস্টমার।
        [00:20 - 00:24] [aurora:bar_growth_stage] মুদি দোকানে লাভ কম, ফার্মেসিতে মাঝারি, কিন্তু হার্ডওয়্যার পণ্যে লাভের হার বেশি।
        [00:24 - 00:28] [aurora:line_curve_milestone] নতুন দোকান পরিচিত হতে ২-৬ মাস সময় লাগে, তাই ধৈর্য ও রিজার্ভ টাকা আলাদা রাখুন।
        [00:28 - 00:32] [aurora:timeline_map_pin] Google Maps এ দোকানের নাম, ঠিকানা আর ফোন নম্বর দিয়ে রাখলে ফ্রি কাস্টমার আসে।
        [00:32 - 00:36] [aurora:character_spotlight_cards] WhatsApp এ অর্ডার নিন আর bKash বা Nagad এ পেমেন্ট নিয়ে ৩০ মিনিটে ডেলিভারি দিন।
        [00:36 - 00:40] [aurora:bento_decision_trio] ফার্মেসি, মুদি দোকান নাকি হার্ডওয়্যার—নিজের পুঁজি আর স্বভাব অনুযায়ী বেছে নিন।
        [00:40 - 00:44] [aurora:cta_subscribe_stage] আপনার এলাকায় কোন দোকানের অভাব? কমেন্টে লিখুন আর YouTube চ্যানেলটি সাবস্ক্রাইব করুন!
    """.trimIndent()
}
