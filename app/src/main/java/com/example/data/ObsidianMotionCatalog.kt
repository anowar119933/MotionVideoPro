package com.example.data

/**
 * Multi-tag auto-matching catalog for the Obsidian Amber-Gold Motion Graphics System
 * (cloned from the reference explainer video: 27 tool icons + 22 animated motion slide scenes).
 *
 * IMPORTANT: No video text is hardcoded into slides. Every title, label, bullet, query,
 * counter, badge, and caption is populated dynamically from the user's manual audio script.
 */
data class ObsidianIconEntry(
    val key: String,
    val displayName: String,
    val tags: List<String>,
    val defaultSceneKey: String
)

data class ObsidianSceneEntry(
    val key: String,
    val title: String,
    val descriptionBn: String,
    val tags: List<String>
)

data class ObsidianMatchResult(
    val sceneKey: String,
    val iconKey: String,
    val explicitTriggered: Boolean
)

object ObsidianMotionCatalog {

    val ICONS: List<ObsidianIconEntry> = listOf(
        ObsidianIconEntry(
            key = "perplexity", displayName = "Perplexity",
            tags = listOf("perplexity", "পারপ্লেক্সিটি", "ai search", "সার্চ ইঞ্জিন", "search engine", "citation", "তথ্যসূত্র"),
            defaultSceneKey = "search_answer_sources"
        ),
        ObsidianIconEntry(
            key = "gemini_notebook", displayName = "Gemini Notebook",
            tags = listOf("gemini notebook", "notebooklm", "notebook lm", "নোটবুকএলএম", "জেমিনাই নোটবুক", "পডকাস্ট", "podcast", "pdf podcast"),
            defaultSceneKey = "media_podcast_chat"
        ),
        ObsidianIconEntry(
            key = "gamma", displayName = "Gamma",
            tags = listOf("gamma", "গামা", "presentation", "প্রেজেন্টেশন", "slide deck", "স্লাইড বানানো", "powerpoint", "ppt"),
            defaultSceneKey = "deck_builder_steps"
        ),
        ObsidianIconEntry(
            key = "lovable", displayName = "Lovable",
            tags = listOf("lovable", "লাভেবল", "no code", "কোড না জেনে", "website builder", "app builder", "ওয়েবসাইট বানাও", "ওয়েবসাইট বানাও"),
            defaultSceneKey = "web_app_mockup"
        ),
        ObsidianIconEntry(
            key = "elevenlabs", displayName = "ElevenLabs",
            tags = listOf("elevenlabs", "eleven labs", "ইলেভেনল্যাবস", "voiceover", "ভয়েসওভার", "ভয়েসওভার", "text to speech", "মানুষের কণ্ঠে", "tts"),
            defaultSceneKey = "waveform_convert"
        ),
        ObsidianIconEntry(
            key = "turboscribe", displayName = "TurboScribe",
            tags = listOf("turboscribe", "turbo scribe", "টার্বোস্ক্রাইব", "transcribe", "recording", "রেকর্ডিং", "speech to text", "কথাকে লেখায়", "কথাকে লেখায়"),
            defaultSceneKey = "waveform_convert"
        ),
        ObsidianIconEntry(
            key = "canva", displayName = "Canva",
            tags = listOf("canva", "ক্যানভা", "thumbnail", "থাম্বনেইল", "poster", "পোস্টার", "template", "টেমপ্লেট", "background remove"),
            defaultSceneKey = "design_template_grid"
        ),
        ObsidianIconEntry(
            key = "photopea", displayName = "Photopea",
            tags = listOf("photopea", "ফটোপিয়া", "ফটোপিয়া", "photoshop", "ফটোশপ", "browser editor", "ছবি এডিট", "photo edit"),
            defaultSceneKey = "price_slash_install"
        ),
        ObsidianIconEntry(
            key = "lipighor", displayName = "লিপিঘর",
            tags = listOf("lipighor", "লিপিঘর", "bangla font", "বাংলা ফন্ট", "font", "ফন্ট", "typography", "টাইপোগ্রাফি"),
            defaultSceneKey = "glyph_tile_wall"
        ),
        ObsidianIconEntry(
            key = "ilovepdf", displayName = "iLovePDF",
            tags = listOf("ilovepdf", "i love pdf", "আইলাভপিডিএফ", "pdf merge", "pdf compress", "পিডিএফ", "merge", "compress"),
            defaultSceneKey = "toolbox_orbit_chips"
        ),
        ObsidianIconEntry(
            key = "tinywow", displayName = "TinyWow",
            tags = listOf("tinywow", "tiny wow", "টাইনিওয়াও", "টাইনিওয়াও", "online toolbox", "টুলবক্স", "ছবির সাইজ", "ভিডিও কাটো"),
            defaultSceneKey = "toolbox_orbit_chips"
        ),
        ObsidianIconEntry(
            key = "cloudconvert", displayName = "CloudConvert",
            tags = listOf("cloudconvert", "cloud convert", "ক্লাউডকনভার্ট", "format convert", "ফরম্যাট", "jpg to pdf", "mp4 to mp3", "convert"),
            defaultSceneKey = "toolbox_orbit_chips"
        ),
        ObsidianIconEntry(
            key = "pairdrop", displayName = "PairDrop",
            tags = listOf("pairdrop", "pair drop", "পেয়ারড্রপ", "পেয়ারড্রপ", "wifi transfer", "ফোন থেকে ল্যাপটপ", "file share", "cable ছাড়া", "airdrop"),
            defaultSceneKey = "device_transfer_wifi"
        ),
        ObsidianIconEntry(
            key = "hibp", displayName = "Have I Been Pwned",
            tags = listOf("hibp", "have i been pwned", "পোনড", "data leak", "email hack", "ইমেইল নিরাপদ", "breach", "ডাটা লিক", "হ্যাক হয়েছে"),
            defaultSceneKey = "security_scan_alert"
        ),
        ObsidianIconEntry(
            key = "virustotal", displayName = "VirusTotal",
            tags = listOf("virustotal", "virus total", "ভাইরাসটোটাল", "malicious", "ফিশিং", "suspicious link", "সন্দেহজনক লিংক", "scan link", "ভাইরাস স্ক্যান"),
            defaultSceneKey = "security_scan_alert"
        ),
        ObsidianIconEntry(
            key = "temp_mail", displayName = "Temp Mail",
            tags = listOf("temp mail", "tempmail", "টেম্প মেইল", "fake email", "নকল ইমেইল", "spam", "স্প্যাম", "disposable email"),
            defaultSceneKey = "security_scan_alert"
        ),
        ObsidianIconEntry(
            key = "wayback", displayName = "Wayback Machine",
            tags = listOf("wayback", "ওয়েব্যাক", "ওয়েব্যাক", "time machine", "টাইম মেশিন", "404", "archive", "delete হওয়া page", "আর্কাইভ"),
            defaultSceneKey = "timeline_warnings"
        ),
        ObsidianIconEntry(
            key = "ninite", displayName = "Ninite",
            tags = listOf("ninite", "নাইনাইট", "bulk install", "windows", "উইন্ডোজ", "নতুন ল্যাপটপ", "chrome vlc zoom", "এক ক্লিকে সব ইনস্টল"),
            defaultSceneKey = "checklist_install_all"
        ),
        ObsidianIconEntry(
            key = "alternativeto", displayName = "AlternativeTo",
            tags = listOf("alternativeto", "alternative to", "অল্টারনেটিভটু", "free alternative", "ফ্রি সফটওয়্যার", "ফ্রি সফটওয়্যার", "gimp", "krita"),
            defaultSceneKey = "search_answer_sources"
        ),
        ObsidianIconEntry(
            key = "wolfram", displayName = "Wolfram Alpha",
            tags = listOf("wolfram", "উলফ্রাম", "calculator", "ক্যালকুলেটর", "physics", "chemistry", "unit conversion", "অংক", "সমীকরণ"),
            defaultSceneKey = "stat_calc_stairs"
        ),
        ObsidianIconEntry(
            key = "kaggle", displayName = "Kaggle Learn",
            tags = listOf("kaggle", "ক্যাগল", "python", "পাইথন", "data science", "ডাটা সায়েন্স", "ডাটা সায়েন্স", "free course", "ফ্রি কোর্স"),
            defaultSceneKey = "certificate_resume_card"
        ),
        ObsidianIconEntry(
            key = "harvard_cs50", displayName = "Harvard CS50",
            tags = listOf("harvard", "cs50", "হার্ভার্ড", "computer science", "programming", "প্রোগ্রামিং", "coding", "কোডিং", "সিএস৫০"),
            defaultSceneKey = "stat_calc_stairs"
        ),
        ObsidianIconEntry(
            key = "hubspot", displayName = "HubSpot Academy",
            tags = listOf("hubspot", "হাবস্পট", "digital marketing", "ডিজিটাল মার্কেটিং", "marketing course", "মার্কেটিং কোর্স", "seo course"),
            defaultSceneKey = "stat_calc_stairs"
        ),
        ObsidianIconEntry(
            key = "flowcv", displayName = "FlowCV",
            tags = listOf("flowcv", "flow cv", "ফ্লোসিভি", "resume", "সিভি", "cv builder", "চাকরির জন্য", "bio data"),
            defaultSceneKey = "certificate_resume_card"
        ),
        ObsidianIconEntry(
            key = "shutterstock", displayName = "Shutterstock",
            tags = listOf("shutterstock", "শাটারস্টক", "stock photo", "নিজের তোলা ছবি", "upload photo", "ছবি বিক্রি", "royalty"),
            defaultSceneKey = "monetize_cloud_counter"
        ),
        ObsidianIconEntry(
            key = "envato", displayName = "Envato",
            tags = listOf("envato", "এনভাটো", "themeforest", "টেমপ্লেট বিক্রি", "theme", "sales", "বিক্রি হবে"),
            defaultSceneKey = "monetize_cloud_counter"
        ),
        ObsidianIconEntry(
            key = "dribbble", displayName = "Dribbble",
            tags = listOf("dribbble", "ড্রিবল", "portfolio", "পোর্টফোলিও", "designer", "ডিজাইনার", "client inquiry", "ক্লায়েন্ট", "ক্লায়েন্ট"),
            defaultSceneKey = "design_template_grid"
        )
    )

    val SCENES: List<ObsidianSceneEntry> = listOf(
        ObsidianSceneEntry("hero_year_ring", "Hero Year / Title Ring", "গোল্ডেন রিংয়ে বড় বছর বা শিরোনাম",
            listOf("hero_ring", "year_ring", "২০২৭", "২০২৬", "2027", "2026", "সাল আসার আগে")),
        ObsidianSceneEntry("dual_icon_marquee", "Dual Icon Marquee", "উপর-নিচ চলমান আইকন রিবন ও মাঝখানে হেডলাইন",
            listOf("marquee", "icon_ribbon", "ওয়েবসাইট চিনে রাখো", "ওয়েবসাইট চিনে রাখো", "টুলস লিস্ট", "২৭টা", "27টা", "শীর্ষ টুলস")),
        ObsidianSceneEntry("timeline_warnings", "Timeline + Warning Pills", "মাসের টাইমলাইন ও ঝামেলা সতর্কতা পিল",
            listOf("timeline", "warning_pills", "ঝামেলা", "বাঁচাবে", "মাস", "jan", "dec", "archive", "404", "wayback", "টাইম মেশিন")),
        ObsidianSceneEntry("earning_trio_coins", "Earning Trio + Gold Coins", "৩টি আইকন কার্ড ও উড়ন্ত গোল্ডেন কয়েন",
            listOf("earning_trio", "টাকাও আয়", "টাকা আয়", "টাকা আয়", "আয়ের তিনটা", "আয়ের তিনটা", "তিনটা দিয়ে টাকা")),
        ObsidianSceneEntry("range_slider_progress", "1→27 Range Slider", "শুরু থেকে শেষ গোল্ডেন প্রগ্রেস স্লাইডার",
            listOf("range_slider", "progress_slider", "শেষ পর্যন্ত দেখো", "শুরু থেকে শেষ", "১ থেকে")),
        ObsidianSceneEntry("icon_intro_badge", "Icon Pop + Gold Number Badge", "সাদা আইকন কার্ড ও গোল্ডেন নম্বর ব্যাজ পপ",
            listOf("icon_intro", "tool_intro", "number_pop", "নম্বর টুল")),
        ObsidianSceneEntry("search_answer_sources", "Search Box → Answer & Sources", "সার্চ বার, ক্রস লিংক, সরাসরি উত্তর ও সোর্স পিল",
            listOf("search_answer", "ai_search", "সার্চ", "লিংক দেয় না", "সরাসরি উত্তর", "তথ্যসূত্র", "alternative", "ফ্রি সফটওয়্যার")),
        ObsidianSceneEntry("media_podcast_chat", "Audio Wave & 2-Person Podcast", "পিডিএফ আপলোড, অডিও ওয়েভ ও পডকাস্ট চ্যাট",
            listOf("podcast_chat", "media_podcast", "পডকাস্ট", "দুইজন মানুষ", "আলোচনা করছে", "নোটবুকএলএম")),
        ObsidianSceneEntry("deck_builder_steps", "Slide Deck Fan + 3 Steps", "প্রেজেন্টেশন স্লাইড ফ্যান ও ৩টি ধাপ পিল",
            listOf("deck_builder", "slide_fan", "প্রেজেন্টেশন", "স্লাইড", "স্লাইড, লেখা, ছবি", "স্লাইড বানানো")),
        ObsidianSceneEntry("web_app_mockup", "Prompt → Live Store Mockup", "প্রম্পট বক্স থেকে ওয়েবসাইট/অ্যাপ মকআপ",
            listOf("web_mockup", "store_mockup", "ওয়েবসাইট বানাও", "ওয়েবসাইট বানাও", "অ্যাপ বানাও", "দোকানের জন্য")),
        ObsidianSceneEntry("waveform_convert", "Text/Audio Waveform Morph", "লেখা↔কণ্ঠ বা অডিও↔টেক্সট ওয়েভফর্ম ট্রান্সফর্ম",
            listOf("waveform", "voice_morph", "কণ্ঠে বদলে", "ভয়েসওভার", "ভয়েসওভার", "কথাকে লেখায়", "রেকর্ডিং", "script দাও")),
        ObsidianSceneEntry("design_template_grid", "Design Canvas & Template Grid", "ডিজাইন ক্যানভাস, কার্সর ও গ্রেডিয়েন্ট টেমপ্লেট গ্রিড",
            listOf("design_grid", "template_grid", "পোস্টার", "থাম্বনেইল", "টেমপ্লেট", "পোর্টফোলিও", "portfolio", "ক্লায়েন্ট")),
        ObsidianSceneEntry("price_slash_install", "Price Slash (\$X→\$0) & Browser", "দাম কাটা এনিমেশন, ইনস্টল বার ও ব্রাউজার",
            listOf("price_slash", "free_vs_paid", "টাকা দিতে হচ্ছে", "একদম ফ্রি", "ইনস্টল করা লাগবে না", "ব্রাউজার")),
        ObsidianSceneEntry("glyph_tile_wall", "Glyph / Keyword Tile Wall", "ডার্ক গ্রিডে মাঝের শব্দ/অক্ষর গোল্ডেন স্পটলাইট",
            listOf("glyph_wall", "font_wall", "বাংলা ফন্ট", "ফন্ট", "ভিড়ের মধ্যে", "আলাদা করে চোখে")),
        ObsidianSceneEntry("toolbox_orbit_chips", "Toolbox + Orbiting Format Chips", "টুলবক্স ও চারপাশে ঘোরানো ফরম্যাট চিপ",
            listOf("toolbox_orbit", "format_chips", "টুলবক্স", "ফরম্যাট", "কনভার্ট", "merge", "compress", "convert")),
        ObsidianSceneEntry("device_transfer_wifi", "Phone ↔ Laptop Wi-Fi Transfer", "ফোন ও ল্যাপটপের মধ্যে ওয়াইফাই ফাইল ট্রান্সফার",
            listOf("device_transfer", "wifi_drop", "ফোন থেকে ল্যাপটপ", "কেবল ছাড়া", "ওয়াইফাই", "wifi")),
        ObsidianSceneEntry("security_scan_alert", "Security Scan / Breach Alert", "লক আইকন, স্ক্যান রিং, ডাটা লিক ও স্প্যাম অ্যালার্ট",
            listOf("security_scan", "breach_alert", "হ্যাক", "নিরাপদ", "স্ক্যান", "সন্দেহজনক লিংক", "স্প্যাম", "নকল ইমেইল", "ভাইরাস")),
        ObsidianSceneEntry("checklist_install_all", "Checkbox Matrix + Click Button", "চেকবক্স গ্রিডে অটো টিক ও ক্লিক বাটন",
            listOf("checklist_install", "checkbox_matrix", "এক ক্লিকে সব", "টিক দাও", "লিস্টে টিক", "চেকলিস্ট")),
        ObsidianSceneEntry("stat_calc_stairs", "Chart / Calculator / Step Stairs", "উর্ধ্বমুখী চার্ট, ক্যালকুলেটর ও সিঁড়ি স্টেপস",
            listOf("stat_stairs", "chart_steps", "হিসাব", "ক্যালকুলেটর", "সিঁড়ি", "গ্রোথ", "রাইজিং চার্ট", "ডিজিটাল মার্কেটিং", "শূন্য থেকে")),
        ObsidianSceneEntry("certificate_resume_card", "Certificate / Resume Builder", "গোল্ডেন সার্টিফিকেট বা লাইভ সিভি কার্ড ফ্যান",
            listOf("certificate_card", "resume_card", "সার্টিফিকেট", "certificate", "সিভি", "cv", "কোর্স শেষে")),
        ObsidianSceneEntry("monetize_cloud_counter", "Cloud Upload → Income Counter", "আপলোড ক্লাউড, গ্লোবাল নেটওয়ার্ক ও আয় কাউন্টার",
            listOf("monetize_cloud", "income_counter", "আপলোড করো", "ডাউনলোড", "বিক্রি হবে", "টাকা পাবা", "সারা দুনিয়ার")),
        ObsidianSceneEntry("orbit_ring_outro", "Orbit Ring / Save / Subscribe", "সব আইকনের 3D রিং, সেভ, শেয়ার ও সাবস্ক্রাইব",
            listOf("orbit_outro", "subscribe_outro", "সেভ করে রাখো", "পাঠাও", "সাবস্ক্রাইব", "subscribe", "মনে থাকবে না", "চ্যানেল"))
    )

    private val explicitObsidianTagRegex = Regex(
        """\[\s*(?:obsidian|motion|মেশন|মোশন)\s*[:=]\s*([^\]|]+)\s*]""",
        RegexOption.IGNORE_CASE
    )
    private val explicitIconTagRegex = Regex(
        """\[\s*(?:icon|tool|টুল|আইকন)\s*[:=]\s*([^\]|]+)\s*]""",
        RegexOption.IGNORE_CASE
    )
    private val leadingNumRegex = Regex("""^\s*([0-9০-৯]{1,2})\s*[.):\-–—]\s+""")

    fun findIconByKeyOrTag(raw: String): ObsidianIconEntry? {
        val norm = raw.trim().lowercase()
        if (norm.isEmpty()) return null
        return ICONS.firstOrNull { it.key == norm || it.displayName.lowercase() == norm }
            ?: ICONS.firstOrNull { entry ->
                entry.tags.any { tag -> BengaliKeywordMatcher.containsSmartWord(norm, tag.lowercase()) || norm.contains(tag.lowercase()) }
            }
    }

    fun findSceneByKeyOrTag(raw: String): ObsidianSceneEntry? {
        val norm = raw.trim().lowercase()
        if (norm.isEmpty()) return null
        return SCENES.firstOrNull { it.key == norm || it.title.lowercase() == norm }
            ?: SCENES.firstOrNull { entry ->
                entry.tags.any { tag -> BengaliKeywordMatcher.containsSmartWord(norm, tag.lowercase()) || norm.contains(tag.lowercase()) }
            }
    }

    /**
     * Auto-detects Obsidian Motion scene & icon from ANY manual or Gemini script line.
     * Returns null when the line belongs to traditional village/drama/story scenes and
     * didn't request Obsidian motion graphics, preserving 100% of existing scenes!
     */
    fun matchLine(
        rawText: String,
        settingDetails: String = "",
        explicitIconHint: String = ""
    ): ObsidianMatchResult? {
        val combined = "$rawText $settingDetails $explicitIconHint"
        val lower = combined.lowercase()

        val explicitMotionVal = explicitObsidianTagRegex.find(combined)?.groupValues?.getOrNull(1)?.trim()
        val explicitIconVal = explicitIconTagRegex.find(combined)?.groupValues?.getOrNull(1)?.trim()
        val explicitScene = explicitMotionVal?.let { findSceneByKeyOrTag(it) }
        val explicitIcon = explicitIconVal?.let { findIconByKeyOrTag(it) }

        if (explicitScene != null || explicitIcon != null) {
            return ObsidianMatchResult(
                sceneKey = explicitScene?.key ?: explicitIcon?.defaultSceneKey ?: "icon_intro_badge",
                iconKey = explicitIcon?.key ?: "",
                explicitTriggered = true
            )
        }

        // Auto-match any of the 27 tool/website brands mentioned in plain Gemini script!
        val matchedIcon = ICONS.firstOrNull { entry ->
            entry.tags.any { tag ->
                val tl = tag.lowercase()
                if (tl.length <= 4 && tl.all { it.isLetter() && it.code < 128 }) {
                    BengaliKeywordMatcher.containsSmartWord(lower, tl)
                } else {
                    lower.contains(tl)
                }
            }
        }
        if (matchedIcon != null) {
            val refinedScene = SCENES.firstOrNull { s ->
                s.tags.any { lower.contains(it.lowercase()) }
            }?.key ?: matchedIcon.defaultSceneKey
            return ObsidianMatchResult(
                sceneKey = refinedScene,
                iconKey = matchedIcon.key,
                explicitTriggered = false
            )
        }

        // Also match strong Obsidian explainer motion cues (e.g., listicle intro/outro, subscribe, save)
        val strongMotionScene = listOf(
            "dual_icon_marquee" to listOf("ওয়েবসাইট চিনে রাখো", "ওয়েবসাইট চিনে রাখো", "২৭টা ওয়েবসাইট", "২৭টা ওয়েবসাইট", "27 websites", "top websites"),
            "earning_trio_coins" to listOf("টাকাও আয় করা যায়", "টাকাও আয় করা যায়", "টাকা আয়ের তিনটা", "টাকা আয়ের তিনটা"),
            "orbit_ring_outro" to listOf("এখনই সেভ করে রাখো", "সব একবারে মনে থাকবে না", "চ্যানেলটা সাবস্ক্রাইব"),
            "range_slider_progress" to listOf("শেষ পর্যন্ত দেখো", "১ থেকে ২৭", "1 to 27"),
            "device_transfer_wifi" to listOf("ফোন থেকে ল্যাপটপে", "কেবল বা অ্যাপ ছাড়া", "একই ওয়াইফাই", "একই ওয়াইফাই"),
            "checklist_install_all" to listOf("এক ক্লিকে সব ইনস্টল", "টিক দাও"),
            "price_slash_install" to listOf("কিছু ইনস্টল করা লাগবে না", "ব্রাউজারে খুললেই চলে")
        ).firstOrNull { (_, kws) -> kws.any { lower.contains(it) } }?.first

        if (strongMotionScene != null) {
            return ObsidianMatchResult(
                sceneKey = strongMotionScene,
                iconKey = "",
                explicitTriggered = false
            )
        }

        return null
    }

    /**
     * Strips `[obsidian:...]` and `[icon:...]` helper directives cleanly from displayed text
     * while returning a copy of the slide with matching Obsidian keys and warm-gold theme applied.
     */
    fun applyToSlide(
        slide: MotionSlide,
        rawText: String = slide.text,
        forceObsidianMode: Boolean = false
    ): MotionSlide {
        val match = matchLine(rawText, slide.settingDetails, slide.explicitIconHint)
        val cleanedText = slide.text
            .replace(explicitObsidianTagRegex, "")
            .replace(explicitIconTagRegex, "")
            .replace(Regex("\\s{2,}"), " ")
            .trim()

        if (match == null && !forceObsidianMode) return slide

        val resolvedScene = match?.sceneKey?.ifBlank { "icon_intro_badge" }
            ?: slide.obsidianSceneKey.ifBlank { "icon_intro_badge" }
        val resolvedIcon = match?.iconKey?.ifBlank { slide.obsidianIconKey }
            ?: slide.obsidianIconKey
        val itemNum = extractBengaliNumber(cleanedText) ?: toBengaliDigits((slide.index + 1).toString())

        return slide.copy(
            text = cleanedText.ifBlank { slide.text },
            obsidianSceneKey = resolvedScene,
            obsidianIconKey = resolvedIcon,
            stepNumberLabel = itemNum,
            theme = NewspaperTheme.OBSIDIAN_GOLD,
            backdrop = SceneBackdrop.OBSIDIAN_GOLD_STAGE
        )
    }

    fun extractBengaliNumber(text: String): String? {
        val m = leadingNumRegex.find(text)?.groupValues?.getOrNull(1) ?: return null
        return toBengaliDigits(m)
    }

    fun toBengaliDigits(raw: String): String {
        val bn = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        val sb = StringBuilder(raw.length)
        raw.forEach { ch ->
            if (ch in '0'..'9') sb.append(bn[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }

    /**
     * Dynamically splits the user's manual script sentence into short phrase tokens
     * so every motion card/tile displays the USER's own text — never hardcoded video text!
     */
    fun extractDynamicPhrases(text: String, maxCount: Int = 4): List<String> {
        val clean = text.replace(leadingNumRegex, "")
            .replace(Regex("\\[.*?]"), "")
            .trim()
        if (clean.isEmpty()) return emptyList()
        val split = clean.split(Regex("[,;|—–।]+"))
            .map { it.trim() }
            .filter { it.length >= 2 }
        if (split.size >= 2) return split.take(maxCount)

        val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.size <= 3) return listOf(clean)
        val chunkSize = (words.size + maxCount - 1) / maxCount
        return words.chunked(chunkSize.coerceAtLeast(1))
            .map { it.joinToString(" ") }
            .take(maxCount)
    }

    val GEMINI_OBSIDIAN_PROMPT_EXTENSION: String = """
        === OBSIDIAN MOTION GRAPHICS TAGS (AUTO-MATCHED, NO HARDCODED TEXT) ===
        You can trigger dark amber-gold motion-graphics explainer slides by including tags OR mentioning tool/topic names naturally:
        Scene Tags ([obsidian:KEY]):
        - hero_year_ring (golden ring numeral/title)
        - dual_icon_marquee (scrolling top/bottom tool icon ribbons)
        - timeline_warnings (horizontal timeline + warning pills)
        - earning_trio_coins (3 icons + orbiting gold coins)
        - range_slider_progress (1->27 animated progress slider)
        - icon_intro_badge (white squircle icon pop + gold number badge)
        - search_answer_sources (search box, answer card & source pills)
        - media_podcast_chat (audio wave, mic & 2-person podcast chat)
        - deck_builder_steps (slide deck fan + 3 step pills)
        - web_app_mockup (prompt box -> live website/store card)
        - waveform_convert (text/audio waveform morph + transcript)
        - design_template_grid (design canvas + multi-color template grid)
        - price_slash_install (price slash -> free + browser window)
        - glyph_tile_wall (highlighted keyword/font tile wall)
        - toolbox_orbit_chips (toolbox + orbiting format chips)
        - device_transfer_wifi (phone <-> laptop Wi-Fi transfer)
        - security_scan_alert (security lock, scan ring & alert card)
        - checklist_install_all (checkbox matrix + click action button)
        - stat_calc_stairs (chart, calculator & rising step stairs)
        - certificate_resume_card (certificate seal or resume card fan)
        - monetize_cloud_counter (cloud upload -> globe -> earnings counter)
        - orbit_ring_outro (3D icon ring, bookmark save, share & subscribe)
        Icon Tags ([icon:KEY]): perplexity, gemini_notebook, gamma, lovable, elevenlabs, turboscribe, canva, photopea, lipighor, ilovepdf, tinywow, cloudconvert, pairdrop, hibp, virustotal, temp_mail, wayback, ninite, alternativeto, wolfram, kaggle, harvard_cs50, hubspot, flowcv, shutterstock, envato, dribbble.
    """.trimIndent()

    val SAMPLE_OBSIDIAN_SCRIPT: String = """
        [00:00 - 00:04] [obsidian:hero_year_ring] ২০২৭ সাল আসার আগে সেরা ডিজিটাল টুলসগুলো চিনে রাখো।
        [00:04 - 00:08] [obsidian:dual_icon_marquee] এই টুলসগুলো তোমার প্রতিদিনের কাজ সহজ করে দেবে।
        [00:08 - 00:12] [obsidian:icon_intro_badge] [icon:perplexity] ১. Perplexity — সরাসরি উত্তর ও তথ্যসূত্রসহ সার্চ ইঞ্জিন।
        [00:12 - 00:16] [obsidian:search_answer_sources] [icon:perplexity] প্রশ্ন লিখলেই নির্ভরযোগ্য সোর্সসহ পরিষ্কার উত্তর পাওয়া যায়।
        [00:16 - 00:20] [obsidian:media_podcast_chat] [icon:gemini_notebook] ২. Gemini Notebook — যেকোনো নোট বা পিডিএফকে বাংলায় পডকাস্টে রূপান্তর করো।
        [00:20 - 00:24] [obsidian:waveform_convert] [icon:elevenlabs] ৩. ElevenLabs — স্ক্রিপ্ট দিলেই মানুষের মতো কণ্ঠে ভয়েসওভার তৈরি।
        [00:24 - 00:28] [obsidian:design_template_grid] [icon:canva] ৪. Canva — পোস্টার, থাম্বনেইল আর টেমপ্লেট ডিজাইন এক ক্লিকে।
        [00:28 - 00:32] [obsidian:device_transfer_wifi] [icon:pairdrop] ৫. PairDrop — কেবল ছাড়াই ফোন থেকে ল্যাপটপে ফাইল পাঠাও।
        [00:32 - 00:36] [obsidian:security_scan_alert] [icon:virustotal] ৬. VirusTotal — যেকোনো সন্দেহজনক লিংক ক্লিকের আগে স্ক্যান করো।
        [00:36 - 00:40] [obsidian:monetize_cloud_counter] [icon:shutterstock] ৭. Shutterstock — নিজের ছবি ও ডিজাইন আপলোড করে অনলাইনে আয় করো।
        [00:40 - 00:44] [obsidian:orbit_ring_outro] এখনই সেভ করে রাখো এবং চ্যানেলটি সাবস্ক্রাইব করে সাথেই থাকো!
    """.trimIndent()
}
