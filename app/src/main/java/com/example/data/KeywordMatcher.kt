package com.example.data

import com.example.graphics.BangladeshiPaymentBadges
import com.example.graphics.FullBodyCharacterRig
import com.example.graphics.NaturalSceneryPainter
import com.example.graphics.SocialPlatform
import com.example.graphics.scenes.WorldSceneCatalog
import com.example.graphics.scenes.WorldSceneId

object KeywordMatcher {

    private data class MatchRule(
        val badgeLabel: String,
        val statusPillLabel: String,
        val statusPillColorHex: Int,
        val icon3D: Icon3DType,
        val iconPalette: String,
        val emojiPool: List<String>,
        val layoutType: SlideLayoutType,
        val characterScene: CharacterScene,
        val backdrop: SceneBackdrop,
        val theme: NewspaperTheme,
        val animation3D: Animation3DStyle,
        val sfxCue: SfxCueType,
        val floatingCoins: Boolean,
        val confetti: Boolean,
        val keywords: List<String>
    )

    private val rules = listOf(
        MatchRule(
            badgeLabel = "টাকা ও বিকাশ",
            statusPillLabel = "",
            statusPillColorHex = 0xFF10B981.toInt(),
            icon3D = Icon3DType.COINS,
            iconPalette = "gold",
            emojiPool = listOf("🪙", "💰", "💸", "💳", "💵", "🤑"),
            layoutType = SlideLayoutType.HERO_3D_SPOTLIGHT,
            characterScene = CharacterScene.MODERN_EXPLAINER_MAN,
            backdrop = SceneBackdrop.WARM_CREAM,
            theme = NewspaperTheme.ROYAL_NAVY_HEADLINE,
            animation3D = Animation3DStyle.SPIN_3D_SPARKLE,
            sfxCue = SfxCueType.CASH_REGISTER_DING,
            floatingCoins = true,
            confetti = false,
            keywords = listOf(
                "টাকা", "ইনকাম", "আয়", "আয়", "বিকাশ", "নগদ", "রকেট", "ব্যাংক", "লাভ", "ডলার",
                "বেতন", "খরচ", "বাজেট", "উপার্জন", "কোটি", "লক্ষ", "হাজার", "পেমেন্ট", "ফি", "মূল্য",
                "money", "income", "earn", "cash", "profit", "bkash", "nagad", "rocket",
                "dollar", "taka", "salary", "pay", "payment", "price", "bank", "finance", "fee"
            )
        ),
        MatchRule(
            badgeLabel = "সিম ও কাস্টমার কেয়ার",
            statusPillLabel = "অফিসে",
            statusPillColorHex = 0xFFF59E0B.toInt(),
            icon3D = Icon3DType.SIM_CARD,
            iconPalette = "orange",
            emojiPool = listOf("💳", "☎️", "🎧", "📱", "📲", "📡"),
            layoutType = SlideLayoutType.CHARACTER_SPEECH,
            characterScene = CharacterScene.CUSTOMER_CARE_AGENT,
            backdrop = SceneBackdrop.MODERN_OFFICE,
            theme = NewspaperTheme.SPEECH_WHITE,
            animation3D = Animation3DStyle.FLOATING_BOUNCE,
            sfxCue = SfxCueType.BUBBLE_POP,
            floatingCoins = false,
            confetti = false,
            keywords = listOf(
                "সিম", "কাস্টমার কেয়ার", "কাস্টমার কেয়ার", "হেল্পলাইন", "কল সেন্টার", "সাপোর্ট",
                "অপারেটর", "জিপি", "গ্রামীণ", "রবি", "বাংলালিংক", "টেলিটক", "কাস্টমার", "রেজিস্ট্রেশন",
                "sim", "customer care", "support", "helpline", "call center", "operator", "desk"
            )
        ),
        MatchRule(
            badgeLabel = "এনআইডি ও কাগজপত্র",
            statusPillLabel = "বাধ্যতামূলক",
            statusPillColorHex = 0xFFE63946.toInt(),
            icon3D = Icon3DType.NID_DOCUMENT,
            iconPalette = "purple",
            emojiPool = listOf("🪪", "🛂", "📄", "📋", "📝", "🏛️"),
            layoutType = SlideLayoutType.COMPARISON_CHECKLIST,
            characterScene = CharacterScene.NONE,
            backdrop = SceneBackdrop.WARM_CREAM,
            theme = NewspaperTheme.ROYAL_NAVY_HEADLINE,
            animation3D = Animation3DStyle.PERSPECTIVE_WOBBLE,
            sfxCue = SfxCueType.FAST_AIR_WHOOSH,
            floatingCoins = false,
            confetti = false,
            keywords = listOf(
                "এনআইডি", "ভোটার আইডি", "আইডি কার্ড", "পাসপোর্ট", "ভিসা", "আবেদন", "ফর্ম",
                "সনদ", "কাগজপত্র", "সরকারি", "মন্ত্রণালয়", "বাধ্যতামূলক", "নিবন্ধন", "বায়োমেট্রিক",
                "nid", "passport", "visa", "id card", "document", "form", "govt", "apply", "office"
            )
        ),
        MatchRule(
            badgeLabel = "সতর্কবার্তা",
            statusPillLabel = "সাবধান",
            statusPillColorHex = 0xFFE63946.toInt(),
            icon3D = Icon3DType.WARNING_SHIELD,
            iconPalette = "crimson",
            emojiPool = listOf("⚠️", "🚨", "🛑", "❌", "🔒", "😱"),
            layoutType = SlideLayoutType.CHARACTER_SPEECH,
            characterScene = CharacterScene.MODERN_EXPLAINER_MAN,
            backdrop = SceneBackdrop.STUDIO_DARK,
            theme = NewspaperTheme.BREAKING_CRIMSON,
            animation3D = Animation3DStyle.PULSE_THROB,
            sfxCue = SfxCueType.DRAMATIC_HIT_SHORT,
            floatingCoins = false,
            confetti = false,
            keywords = listOf(
                "সাবধান", "সতর্ক", "ভুল", "বিপদ", "ক্ষতি", "প্রতারণা", "স্ক্যাম", "নিষেধ", "বন্ধ",
                "সমস্যা", "চুরি", "হ্যাক", "ফাঁদ", "ঝুঁকি", "ওটিপি", "পিন", "জালিয়াতি",
                "warning", "danger", "mistake", "error", "scam", "fraud", "avoid", "stop", "risk", "alert", "ban"
            )
        ),
        MatchRule(
            badgeLabel = "ইসলামিক তথ্য",
            statusPillLabel = "জানুন",
            statusPillColorHex = 0xFF10B981.toInt(),
            icon3D = Icon3DType.MOSQUE,
            iconPalette = "emerald",
            emojiPool = listOf("🕌", "🌙", "🕋", "🤲", "📿", "✨"),
            layoutType = SlideLayoutType.CHARACTER_SPEECH,
            characterScene = CharacterScene.VILLAGE_PANJABI_MAN,
            backdrop = SceneBackdrop.BANGLA_VILLAGE,
            theme = NewspaperTheme.EDITORIAL_CREAM,
            animation3D = Animation3DStyle.FLOATING_BOUNCE,
            sfxCue = SfxCueType.CASH_REGISTER_DING,
            floatingCoins = false,
            confetti = false,
            keywords = listOf(
                "মসজিদ", "নামাজ", "ঈদ", "রমজান", "হজ", "ওমরাহ", "দোয়া", "দোয়া", "কুরআন",
                "ইসলাম", "পাঞ্জাবি", "টুপি", "হুজুর", "আল্লাহ", "যাকাত",
                "mosque", "islam", "prayer", "eid", "ramadan", "hajj", "dua", "quran", "zakat"
            )
        ),
        MatchRule(
            badgeLabel = "ধাপে ধাপে নিয়ম",
            statusPillLabel = "",
            statusPillColorHex = 0xFF10B981.toInt(),
            icon3D = Icon3DType.IDEA_BULB,
            iconPalette = "purple",
            emojiPool = listOf("💡", "1️⃣", "2️⃣", "✅", "🎯", "📌"),
            layoutType = SlideLayoutType.STEP_CARDS,
            characterScene = CharacterScene.NONE,
            backdrop = SceneBackdrop.STUDIO_DARK,
            theme = NewspaperTheme.DARK_PURPLE_CARD,
            animation3D = Animation3DStyle.FLOATING_BOUNCE,
            sfxCue = SfxCueType.BUBBLE_POP,
            floatingCoins = false,
            confetti = false,
            keywords = listOf(
                "ধাপে", "ধাপ", "নিয়ম", "নিয়ম", "উপায়", "উপায়", "টিপস", "আইডিয়া", "আইডিয়া",
                "পদ্ধতি", "কিভাবে", "কীভাবে", "প্রথম", "দ্বিতীয়", "তৃতীয়", "চতুর্থ",
                "step", "steps", "guide", "how", "tips", "idea", "rule", "method", "checklist"
            )
        ),
        MatchRule(
            badgeLabel = "শিক্ষা ও পরীক্ষা",
            statusPillLabel = "গুরুত্বপূর্ণ",
            statusPillColorHex = 0xFF9B1FE8.toInt(),
            icon3D = Icon3DType.GRAD_CAP,
            iconPalette = "indigo",
            emojiPool = listOf("🎓", "📚", "📝", "🏫", "✏️", "🧠"),
            layoutType = SlideLayoutType.STEP_CARDS,
            characterScene = CharacterScene.NONE,
            backdrop = SceneBackdrop.WARM_CREAM,
            theme = NewspaperTheme.ROYAL_NAVY_HEADLINE,
            animation3D = Animation3DStyle.PERSPECTIVE_WOBBLE,
            sfxCue = SfxCueType.BUBBLE_POP,
            floatingCoins = false,
            confetti = false,
            keywords = listOf(
                "পরীক্ষা", "স্কুল", "কলেজ", "বিশ্ববিদ্যালয়", "বই", "ছাত্র", "শিক্ষা", "রেজাল্ট", "ক্লাস", "ভর্তি",
                "exam", "school", "college", "university", "book", "student", "education", "result", "study"
            )
        ),
        MatchRule(
            badgeLabel = "স্বাস্থ্য ও চিকিৎসা",
            statusPillLabel = "জরুরি",
            statusPillColorHex = 0xFFE63946.toInt(),
            icon3D = Icon3DType.HEART_PULSE,
            iconPalette = "rose",
            emojiPool = listOf("❤️", "🏥", "🩺", "💊", "🚑", "💉"),
            layoutType = SlideLayoutType.CHARACTER_SPEECH,
            characterScene = CharacterScene.ELDERLY_SAREE_WOMAN,
            backdrop = SceneBackdrop.BANGLA_VILLAGE,
            theme = NewspaperTheme.SPEECH_WHITE,
            animation3D = Animation3DStyle.PULSE_THROB,
            sfxCue = SfxCueType.BUBBLE_POP,
            floatingCoins = false,
            confetti = false,
            keywords = listOf(
                "স্বাস্থ্য", "ডাক্তার", "হাসপাতাল", "ওষুধ", "রোগ", "চিকিৎসা", "টিকা", "হৃদরোগ", "অপারেশন",
                "health", "doctor", "hospital", "medicine", "heart", "clinic", "vaccine", "care"
            )
        ),
        MatchRule(
            badgeLabel = "যানবাহন ও যাত্রা",
            statusPillLabel = "আপডেট",
            statusPillColorHex = 0xFFF97316.toInt(),
            icon3D = Icon3DType.VEHICLE,
            iconPalette = "cyan",
            emojiPool = listOf("🚀", "🏍️", "🚗", "🚆", "✈️", "🚌"),
            layoutType = SlideLayoutType.HERO_3D_SPOTLIGHT,
            characterScene = CharacterScene.NONE,
            backdrop = SceneBackdrop.STREET_BAZAAR,
            theme = NewspaperTheme.DARK_PURPLE_CARD,
            animation3D = Animation3DStyle.GLIDE_FORWARD,
            sfxCue = SfxCueType.FAST_AIR_WHOOSH,
            floatingCoins = false,
            confetti = false,
            keywords = listOf(
                "রকেট", "দ্রুত", "বাইক", "মোটরসাইকেল", "গাড়ি", "বাস", "ট্রেন", "মেট্রোরেল", "বিমান", "রাস্তা",
                "rocket", "fast", "speed", "bike", "car", "bus", "train", "metro", "flight", "road", "travel"
            )
        ),
        MatchRule(
            badgeLabel = "ঘোষণা ও নোটিশ",
            statusPillLabel = "নতুন",
            statusPillColorHex = 0xFFF59E0B.toInt(),
            icon3D = Icon3DType.BELL_ALARM,
            iconPalette = "orange",
            emojiPool = listOf("🔔", "⏰", "📢", "🗓️", "⏳", "❗"),
            layoutType = SlideLayoutType.HERO_3D_SPOTLIGHT,
            characterScene = CharacterScene.NONE,
            backdrop = SceneBackdrop.STUDIO_DARK,
            theme = NewspaperTheme.ROYAL_GOLD,
            animation3D = Animation3DStyle.RING_SHAKE,
            sfxCue = SfxCueType.CASH_REGISTER_DING,
            floatingCoins = false,
            confetti = false,
            keywords = listOf(
                "ঘোষণা", "নোটিশ", "তারিখ", "সময়", "সময়", "ঘণ্টা", "এখনই", "আজ", "কাল", "২০২৬", "২০২৭",
                "notice", "bell", "alarm", "date", "time", "deadline", "today", "now", "update", "news"
            )
        ),
        MatchRule(
            badgeLabel = "গ্রামের গল্প ও বাজার",
            statusPillLabel = "বাস্তব তথ্য",
            statusPillColorHex = 0xFF10B981.toInt(),
            icon3D = Icon3DType.CHART_UP,
            iconPalette = "teal",
            emojiPool = listOf("🌾", "🏘️", "📈", "☕", "🤝", "🇧🇩"),
            layoutType = SlideLayoutType.CHARACTER_SPEECH,
            characterScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN,
            backdrop = SceneBackdrop.STREET_BAZAAR,
            theme = NewspaperTheme.EDITORIAL_CREAM,
            animation3D = Animation3DStyle.PERSPECTIVE_WOBBLE,
            sfxCue = SfxCueType.FAST_AIR_WHOOSH,
            floatingCoins = false,
            confetti = false,
            keywords = listOf(
                "গ্রাম", "বাজার", "দোকান", "বন্ধু", "আড্ডা", "ব্যবসা", "ভোট", "নির্বাচন", "কৃষক", "বাংলাদেশ",
                "village", "bazaar", "market", "shop", "friend", "election", "vote", "bangladesh", "business"
            )
        ),
        MatchRule(
            badgeLabel = "সফল সমাধান ও উপহার",
            statusPillLabel = "সফল",
            statusPillColorHex = 0xFF10B981.toInt(),
            icon3D = Icon3DType.TROPHY,
            iconPalette = "gold",
            emojiPool = listOf("🏆", "🎉", "🎊", "🎁", "💯", "🥇"),
            layoutType = SlideLayoutType.HERO_3D_SPOTLIGHT,
            characterScene = CharacterScene.MODERN_EXPLAINER_MAN,
            backdrop = SceneBackdrop.WARM_CREAM,
            theme = NewspaperTheme.ROYAL_NAVY_HEADLINE,
            animation3D = Animation3DStyle.SPIN_3D_SPARKLE,
            sfxCue = SfxCueType.CASH_REGISTER_DING,
            floatingCoins = true,
            confetti = true,
            keywords = listOf(
                "সফল", "ফ্রি", "সমাধান", "জয়", "জয়", "সেরা", "অভিনন্দন", "পুরস্কার", "বোনাস", "উপহার", "নিশ্চিত",
                "success", "free", "solution", "win", "winner", "best", "gift", "bonus", "congrats", "verified"
            )
        )
    )

    private val rangeRegex = Regex(
        """^\s*\[?\s*([0-9০-৯]{1,2}:[0-9০-৯]{2}(?::[0-9০-৯]{2})?)\s*(?:[-–—]|to)\s*([0-9০-৯]{1,2}:[0-9০-৯]{2}(?::[0-9০-৯]{2})?)\s*\]?\s*[:|\-–—]?\s*(.+)$""",
        RegexOption.IGNORE_CASE
    )
    private val singleTsRegex = Regex(
        """^\s*\[?\s*([0-9০-৯]{1,2}:[0-9০-৯]{2}(?::[0-9০-৯]{2})?)\s*\]?\s*[:|\-–—]?\s*(.+)$"""
    )
    private val visualDirectiveTagRegex = Regex(
        """\[\s*(দৃশ্য|ব্যাকগ্রাউন্ড|স্থান|জায়গা|জায়গা|যানবাহন|গাড়ি|গাড়ি|প্রাণী|scene|bg|background|location|place|vehicle|animal|ভাব|মুড|অভিনয়|অভিনয়|একশন|অ্যাকশন|কাস্ট|চরিত্র|কার\s*সাথে|সংখ্যা|mood|emotion|action|acting|cast|with|count|কাজ|কাজের\s*ধরন|অ্যাক্টিভিটি|work|activity|task|ডিরেকশন|ক্যামেরা|অবস্থান|নির্দেশনা|direction|camera|blocking|মোশন\s*টেক্সট|মোশন|টেক্সট|ক্যাপশন|motion\s*text|motion|text|caption|সাউন্ড\s*ইফেক্ট|সাউন্ড|ইফেক্ট|sfx|sound|মিউজিক|আবহ|বিজিএম|music|bgm|রোল|অভিনেতা|role|রোলপ্লে|roleplay|পজিশন|স্টেজ|position|stage|staging|আইকন|লোগো|টুল|ভিজ্যুয়াল|ভিজুয়াল|প্রপ|পণ্য|প্রোডাক্ট|product|icon|logo|tool|visual|prop|এনিমেশন|অ্যানিমেশন|animation|anim|হাইলাইট|ব্যাজ|highlight|badge|ইমোজি|emoji|থিম|theme|লেআউট|layout|ট্রানজিশন|transition|লাইটিং|আলো|lighting|সিনেমা|cinema|গ্রাফ|চার্ট|graph|chart|দাগ|পয়েন্টার|পয়েন্টার|আন্ডারলাইন|mark|pointer|underline|রিভিল|টেক্সটরিভিল|টেক্সট\s*রিভিল|reveal|ভার্ডিক্ট|verdict|অঙ্গভঙ্গি|চলাফেরা|gesture|movement|প্রমো|promo|aurora|obsidian|prisma|nebula|প্রিজমা|নেবুলা|search|সার্চ|query|কমান্ড|form|ফর্ম|card|কার্ড|মডেল|স্লাইড)\s*[:：=＝\-–—]\s*([^\[\]]+?)\s*\]""",
        RegexOption.IGNORE_CASE
    )

    private val bracketStripRegex = Regex("""\[[^\]]*\]""")

    /**
     * Estimates realistic Bengali/English spoken narration duration (ms) for a script line
     * so long un-timestamped or single-timestamp scripts align proportionally with voiceover audio
     * instead of drifting with a flat 4000ms per line.
     */
    fun estimateSpokenDurationMs(rawText: String): Long {
        val spoken = bracketStripRegex.replace(rawText, " ")
            .replace(Regex("""^\s*[^:]{1,28}:\s*"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (spoken.isEmpty()) return 2600L
        val words = spoken.split(" ").count { it.isNotBlank() }
        val chars = spoken.count { !it.isWhitespace() }
        val sentencePauses = spoken.count { it == '।' || it == '?' || it == '!' || it == '.' }
        val commaPauses = spoken.count { it == ',' || it == ';' || it == '—' || it == '–' || it == ':' }
        val wordMs = words * 450L
        val charMs = chars * 72L
        val pauseMs = sentencePauses * 380L + commaPauses * 170L
        return (maxOf(wordMs, charMs) + pauseMs + 480L).coerceIn(2500L, 12000L)
    }

    private val prismaPriorityScenes = setOf(
        "ai_tools_showcase",
        "cartoon_style_stage",
        "live_writing_canvas",
        "ad_promo_showcase"
    )

    private fun applyModernMotionDeck(slide: MotionSlide, rawHint: String, previousSfx: SfxCueType? = null): MotionSlide {
        val prismaMatch = NebulaPrisma2027Catalog.matchLine(rawHint, slide.settingDetails, slide.explicitIconHint)
        val obsMatch = ObsidianMotionCatalog.matchLine(rawHint, slide.settingDetails, slide.explicitIconHint)
        val auroraMatch = Aurora2027MotionCatalog.matchLine(rawHint, slide.settingDetails, slide.explicitIconHint)

        return when {
            prismaMatch?.explicitTriggered == true -> {
                val applied = NebulaPrisma2027Catalog.applyToSlide(slide, rawHint)
                applied.copy(sfxCue = SemanticSfxMatcher.selectForPrismaScene(applied.prismaSceneKey, previousSfx))
            }
            obsMatch?.explicitTriggered == true -> ObsidianMotionCatalog.applyToSlide(slide, rawHint)
            auroraMatch?.explicitTriggered == true -> Aurora2027MotionCatalog.applyToSlide(slide, rawHint)
            prismaMatch != null && prismaMatch.sceneKey in prismaPriorityScenes -> {
                val applied = NebulaPrisma2027Catalog.applyToSlide(slide, rawHint)
                applied.copy(sfxCue = SemanticSfxMatcher.selectForPrismaScene(applied.prismaSceneKey, previousSfx))
            }
            obsMatch != null -> ObsidianMotionCatalog.applyToSlide(slide, rawHint)
            prismaMatch != null -> {
                val applied = NebulaPrisma2027Catalog.applyToSlide(slide, rawHint)
                applied.copy(sfxCue = SemanticSfxMatcher.selectForPrismaScene(applied.prismaSceneKey, previousSfx))
            }
            auroraMatch != null -> Aurora2027MotionCatalog.applyToSlide(slide, rawHint)
            else -> slide
        }
    }

    fun parseScript(rawScript: String): List<MotionSlide> {
        SceneEntry.tryParseJsonScript(rawScript)?.let { entries ->
            var prevSfx: SfxCueType? = null
            return entries.mapIndexed { idx, entry ->
                val base = entry.toMotionSlide(idx)
                applyModernMotionDeck(base, base.text, prevSfx).also { prevSfx = it.sfxCue }
            }
        }
        PipeScriptParser.tryParsePipeScript(rawScript)?.let { pipeSlides ->
            return pipeSlides
        }
        val rawLines = rawScript.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && !it.startsWith("```") }
        val lines = PipeScriptParser.autoSplitLongPlainLines(rawLines)

        if (lines.isEmpty()) return emptyList()

        val result = mutableListOf<MotionSlide>()
        val usedEmojis = mutableSetOf<String>()
        val usedIconKeys = mutableSetOf<String>()
        var previousSfxCue: SfxCueType? = null
        var previousBackdrop: SceneBackdrop? = null
        var lastStoryScene: WorldSceneId? = null
        var lastProtagonistRoleId: String? = null
        val explicitEndFlags = mutableListOf<Boolean>()
        var cursorMs = 0L

        lines.forEach { line ->
            val rangeMatch = rangeRegex.find(line)
            val singleMatch = if (rangeMatch == null) singleTsRegex.find(line) else null

            val (startMs, endMs, text, hasExplicitEnd) = when {
                rangeMatch != null -> {
                    val s = parseTimeToMs(rangeMatch.groupValues[1])
                    val e = parseTimeToMs(rangeMatch.groupValues[2])
                    val body = rangeMatch.groupValues[3].trim()
                    val safeEnd = if (e > s) e else s + estimateSpokenDurationMs(body)
                    Quadruple(s, safeEnd, body, e > s)
                }
                singleMatch != null -> {
                    val s = parseTimeToMs(singleMatch.groupValues[1])
                    val body = singleMatch.groupValues[2].trim()
                    Quadruple(s, s + estimateSpokenDurationMs(body), body, false)
                }
                else -> {
                    val s = cursorMs
                    val e = s + estimateSpokenDurationMs(line)
                    Quadruple(s, e, line, false)
                }
            }

            if (text.isNotEmpty()) {
                cursorMs = endMs
                explicitEndFlags.add(hasExplicitEnd)
                val styleTags = com.example.graphics.styles.NewStyleKit.extractScriptTags(text)
                val (shopSceneId, afterShopTag) = ShopScenesCatalog.extractShopTag(styleTags.cleanedText)
                val homeTag = HomeScenesCatalog.extractHomeTags(afterShopTag)
                val (actionSceneKey, cleanBodyText) = ActionSceneCatalog.extractActionSceneTag(homeTag.cleanedText)
                val rawSlide = buildAutoSlide(result.size, startMs, endMs, cleanBodyText, usedEmojis, usedIconKeys, previousSfxCue, previousBackdrop)
                // Story Scene Continuity: ONLY carry forward lastStoryScene for genuine dramatic story lines
                // that have no explicit scene directive, so a village/hospital/shop scene NEVER leaks into
                // unrelated business/AI/SEO/marketing/explainer slides!
                val directiveScene = if (rawSlide.settingDetails.isNotBlank()) {
                    WorldSceneCatalog.detectScene(rawSlide.settingDetails)
                } else null
                val textScene = WorldSceneCatalog.detectScene(rawSlide.text)
                val detectedScene = directiveScene ?: textScene
                val isBusinessExplainer = PipeScriptParser.isSunburstExplainerSlide(rawSlide.text, rawSlide.settingDetails) ||
                    listOf("এআই", "এসইও", "মার্কেটিং", "ক্যাশফ্লো", "ড্রপশিপিং", "ফ্রিল্যান্সিং", "অনলাইন ইনকাম", "ai", "seo", "marketing", "cashflow", "dropshipping", "freelance", "saas", "ads", "roi")
                        .any { BengaliKeywordMatcher.containsSmartWord(rawSlide.text.lowercase(), it) }
                val isDramaticContinuation = PipeScriptParser.isDramaticStoryLine(rawSlide.text, rawSlide.speakerLabel)
                val slideWithScene = when {
                    detectedScene != null -> {
                        lastStoryScene = if (isDramaticContinuation) detectedScene else null
                        rawSlide
                    }
                    lastStoryScene != null && isDramaticContinuation && !isBusinessExplainer -> {
                        val inherited = if (rawSlide.settingDetails.isBlank()) {
                            lastStoryScene!!.titleBn
                        } else {
                            "${rawSlide.settingDetails} • ${lastStoryScene!!.titleBn}"
                        }
                        rawSlide.copy(
                            settingDetails = inherited,
                            backdrop = PipeScriptParser.backdropForWorldScene(lastStoryScene!!)
                        )
                    }
                    else -> {
                        if (isBusinessExplainer) lastStoryScene = null
                        rawSlide
                    }
                }
                // Keep real human protagonist continuity ONLY for genuine dramatic stories
                val slide = if (slideWithScene.characterRoleId == "narrator" &&
                    PipeScriptParser.isDramaticStoryLine(slideWithScene.text, slideWithScene.speakerLabel) &&
                    !isBusinessExplainer
                ) {
                    val safeRoleId = lastProtagonistRoleId ?: "elder_son"
                    val safeSpec = FullBodyCharacterRig.findById(safeRoleId)
                    slideWithScene.copy(
                        characterRoleId = safeSpec.id,
                        characterScene = safeSpec.fallbackScene
                    )
                } else {
                    if (slideWithScene.characterRoleId != "narrator" && isDramaticContinuation) {
                        lastProtagonistRoleId = slideWithScene.characterRoleId
                    } else if (isBusinessExplainer) {
                        lastProtagonistRoleId = null
                    }
                    slideWithScene
                }
                val baseFinalSlide = applyModernMotionDeck(slide, line, previousSfxCue)
                val styledSlide = if (styleTags.styleKey.isNotEmpty() || styleTags.titleTag.isNotEmpty()) {
                    val (styleSfx, secSfx) = if (styleTags.styleKey.isNotEmpty()) {
                        com.example.graphics.styles.NewStyleKit.pickStyleSfx(styleTags.styleKey, cleanBodyText, result.size)
                    } else {
                        baseFinalSlide.sfxCue to null
                    }
                    baseFinalSlide.copy(
                        headline = if (styleTags.titleTag.isNotEmpty()) styleTags.titleTag else baseFinalSlide.headline,
                        motionStyle = if (styleTags.styleKey.isNotEmpty()) styleTags.styleKey else baseFinalSlide.motionStyle,
                        sfxCue = styleSfx,
                        secondarySfxKey = secSfx?.name ?: baseFinalSlide.secondarySfxKey
                    )
                } else {
                    baseFinalSlide
                }
                val strictShopMatch = if (
                    shopSceneId.isEmpty() &&
                    homeTag.roomId.isEmpty() &&
                    actionSceneKey.isEmpty() &&
                    styleTags.styleKey.isEmpty() &&
                    styledSlide.roleplayPresetKey.isBlank() &&
                    !styledSlide.isAppPromo
                ) {
                    ShopScenesCatalog.detectStrictMatch(cleanBodyText, styledSlide.settingDetails)
                } else null
                val strictHomeMatch = if (
                    shopSceneId.isEmpty() &&
                    homeTag.roomId.isEmpty() &&
                    strictShopMatch == null &&
                    actionSceneKey.isEmpty() &&
                    styleTags.styleKey.isEmpty() &&
                    styledSlide.roleplayPresetKey.isBlank() &&
                    !styledSlide.isAppPromo
                ) {
                    HomeScenesCatalog.detectStrictMatch(cleanBodyText, styledSlide.settingDetails)
                } else null
                val autoActionScene = if (
                    shopSceneId.isEmpty() &&
                    homeTag.roomId.isEmpty() &&
                    strictShopMatch == null &&
                    strictHomeMatch == null &&
                    actionSceneKey.isEmpty() &&
                    styleTags.styleKey.isEmpty() &&
                    styledSlide.roleplayPresetKey.isBlank() &&
                    !styledSlide.isAppPromo
                ) {
                    ActionSceneCatalog.detectFromText(cleanBodyText, styledSlide.settingDetails)
                } else null
                val finalSlide = when {
                    shopSceneId.isNotEmpty() -> styledSlide.copy(motionStyle = ShopScenesCatalog.styleValueFor(shopSceneId))
                    homeTag.roomId.isNotEmpty() -> styledSlide.copy(motionStyle = HomeScenesCatalog.styleValueFor(homeTag.roomId, homeTag.actionTag))
                    actionSceneKey.isNotEmpty() -> styledSlide.copy(motionStyle = ActionSceneCatalog.styleValueFor(actionSceneKey))
                    strictShopMatch != null -> styledSlide.copy(motionStyle = ShopScenesCatalog.styleValueFor(strictShopMatch.sceneId))
                    strictHomeMatch != null -> styledSlide.copy(motionStyle = HomeScenesCatalog.styleValueFor(strictHomeMatch.first.roomId, strictHomeMatch.second.tag))
                    autoActionScene != null -> styledSlide.copy(motionStyle = ActionSceneCatalog.styleValueFor(autoActionScene.key))
                    else -> styledSlide
                }
                val scoredPlan = OfflineVisualPlanner.planSentence(
                    text = cleanBodyText,
                    existingMotionStyle = finalSlide.motionStyle,
                    previous = OfflineVisualPlanner.PreviousSceneContext(
                        backdrop = previousBackdrop,
                        placeType = result.lastOrNull()?.placeType,
                        motionStyle = result.lastOrNull()?.motionStyle.orEmpty(),
                        settingDetails = result.lastOrNull()?.settingDetails.orEmpty()
                    )
                )
                val plannedRoleSpec = FullBodyCharacterRig.findById(scoredPlan.primaryRoleId)
                val hasExplicitTagOverride = shopSceneId.isNotEmpty() || homeTag.roomId.isNotEmpty() ||
                    actionSceneKey.isNotEmpty() || styleTags.styleKey.isNotEmpty() ||
                    finalSlide.roleplayPresetKey.isNotBlank() || finalSlide.isAppPromo
                val shouldApplyWholeSentencePlan = !hasExplicitTagOverride &&
                    (scoredPlan.hasDirectLocationMatch || scoredPlan.carriedForward || scoredPlan.totalScore >= 3)
                val hasExplicitDeckTag = Regex("""\[(prisma|obsidian|aurora)\s*:""", RegexOption.IGNORE_CASE)
                    .containsMatchIn(line)
                val hasMatchedProduct = ProductCatalog.matchProducts(cleanBodyText, maxResults = 1).isNotEmpty()
                val shouldClearAutoDeck = !hasExplicitDeckTag && (scoredPlan.hasDirectLocationMatch || hasMatchedProduct)
                val plannedSlide = if (shouldApplyWholeSentencePlan) {
                    val keepFinalCrowdOrMulti = finalSlide.castMode == CastMode.CROWD_RALLY ||
                        finalSlide.crowdType.isNotBlank() ||
                        finalSlide.charactersList.size >= 4 ||
                        CastDirector.extractRequestedCount(cleanBodyText, "") != null
                    val effectiveCastMode = if (keepFinalCrowdOrMulti) finalSlide.castMode else scoredPlan.castMode
                    val effectiveCrowdType = finalSlide.crowdType.ifBlank {
                        CastDirector.detectCrowdType(cleanBodyText, "")
                    }
                    val plannedCharacters = if (keepFinalCrowdOrMulti && finalSlide.charactersList.isNotEmpty()) {
                        finalSlide.charactersList
                    } else {
                        listOfNotNull(
                            scoredPlan.primaryRoleId,
                            scoredPlan.secondaryRoleId.takeIf { it.isNotBlank() },
                            scoredPlan.tertiaryRoleId.takeIf { it.isNotBlank() }
                        ).distinct()
                    }
                    val plannedPrimary = if (keepFinalCrowdOrMulti && finalSlide.characterRoleId.isNotBlank()) {
                        finalSlide.characterRoleId
                    } else {
                        scoredPlan.primaryRoleId
                    }
                    val plannedPrimarySpec = FullBodyCharacterRig.findById(plannedPrimary)
                    val plannedListeners = plannedCharacters.drop(1)
                    val plannedSecondary = if (keepFinalCrowdOrMulti) {
                        finalSlide.secondaryCharacterRoleId.ifBlank { plannedListeners.getOrElse(0) { "" } }
                    } else {
                        scoredPlan.secondaryRoleId
                    }
                    val plannedTertiary = if (keepFinalCrowdOrMulti) {
                        finalSlide.tertiaryCharacterRoleId.ifBlank { plannedListeners.getOrElse(1) { "" } }
                    } else {
                        scoredPlan.tertiaryRoleId
                    }
                    val plannedPos = when {
                        effectiveCrowdType == "adda" || effectiveCrowdType == "salish" -> ScenePositioning.GROUP_CIRCLE
                        effectiveCastMode == CastMode.CROWD_RALLY -> ScenePositioning.GROUP_CIRCLE
                        scoredPlan.placeType == PlaceType.SHOP_FRONT || scoredPlan.placeType == PlaceType.STREET_BAZAAR || scoredPlan.placeType == PlaceType.TEA_STALL -> ScenePositioning.STANDING_FRONT_OF_SHOP
                        scoredPlan.placeType == PlaceType.SCHOOL_CLASS || scoredPlan.placeType == PlaceType.OFFICIAL_VENUE || scoredPlan.placeType == PlaceType.COURTROOM -> ScenePositioning.SEATED_MEETING
                        scoredPlan.placeType == PlaceType.VILLAGE_HOME -> if (effectiveCastMode == CastMode.GROUP_3) ScenePositioning.GROUP_CIRCLE else ScenePositioning.FACE_TO_FACE_DESK
                        else -> ScenePositioning.FACE_TO_FACE_DESK
                    }
                    val lowerClean = cleanBodyText.lowercase()
                    val mentionsBusinessChart = listOf("ব্যবসা", "লাভ", "লোকসান", "দাম", "বৃদ্ধি", "চার্ট", "business", "profit", "chart", "market rate").any { lowerClean.contains(it) }
                    val mentionsFarming = listOf("কৃষক", "ধান", "ফসল", "চাষ", "farmer", "rice", "crop").any { lowerClean.contains(it) }
                    val mentionsHealth = listOf("ডাক্তার", "হাসপাতাল", "ওষুধ", "রোগ", "চিকিৎসা", "স্বাস্থ্য", "heart", "doctor", "hospital").any { lowerClean.contains(it) }
                    val cleanIcon3D = when {
                        finalSlide.icon3DKey.startsWith("chart_") && !mentionsBusinessChart -> ""
                        finalSlide.icon3DKey.startsWith("heart_") && !mentionsHealth -> ""
                        scoredPlan.intent == OfflineVisualPlanner.SceneIntent.HOME_KITCHEN && !mentionsHealth -> ""
                        else -> finalSlide.icon3DKey
                    }
                    val cleanEmoji = when {
                        cleanIcon3D.isBlank() && finalSlide.icon3DKey.isNotBlank() -> ""
                        finalSlide.emoji == "🌾" && !mentionsFarming -> ""
                        finalSlide.emoji == "📈" && !mentionsBusinessChart -> ""
                        finalSlide.emoji == "❤️" && !mentionsHealth -> ""
                        else -> finalSlide.emoji
                    }
                    val cleanBadge = when {
                        cleanIcon3D.isBlank() && cleanEmoji.isBlank() && scoredPlan.intent in listOf(
                            OfflineVisualPlanner.SceneIntent.HOME_KITCHEN,
                            OfflineVisualPlanner.SceneIntent.MARKET,
                            OfflineVisualPlanner.SceneIntent.VILLAGE_FIELD
                        ) -> ""
                        else -> finalSlide.badgeLabel
                    }
                    finalSlide.copy(
                        backdrop = scoredPlan.backdrop,
                        placeType = scoredPlan.placeType,
                        locationKey = scoredPlan.placeType.key,
                        motionStyle = if (scoredPlan.motionStyle.isNotBlank()) scoredPlan.motionStyle else finalSlide.motionStyle,
                        prismaSceneKey = if (shouldClearAutoDeck) "" else finalSlide.prismaSceneKey,
                        obsidianSceneKey = if (shouldClearAutoDeck) "" else finalSlide.obsidianSceneKey,
                        auroraSceneKey = if (shouldClearAutoDeck) "" else finalSlide.auroraSceneKey,
                        characterRoleId = plannedPrimary,
                        characterScene = plannedPrimarySpec.fallbackScene,
                        secondaryCharacterRoleId = plannedSecondary,
                        tertiaryCharacterRoleId = plannedTertiary,
                        castMode = effectiveCastMode,
                        crowdType = effectiveCrowdType,
                        isDialogue = effectiveCastMode != CastMode.SOLO,
                        charactersList = plannedCharacters,
                        targetListenersList = plannedListeners,
                        targetListener = plannedListeners.firstOrNull().orEmpty(),
                        pose = if (effectiveCrowdType == "adda") CharacterPose.SITTING_GROUND else scoredPlan.pose,
                        isWalking = scoredPlan.pose == CharacterPose.WALKING && effectiveCrowdType != "adda",
                        characterExpression = scoredPlan.expression,
                        actionWork = scoredPlan.actionWork,
                        positioning = plannedPos,
                        interactionMode = if (effectiveCastMode == CastMode.GROUP_3 || effectiveCastMode == CastMode.CROWD_RALLY) InteractionMode.ONE_TO_MANY else InteractionMode.ONE_ON_ONE,
                        settingDetails = scoredPlan.settingDetails.ifBlank { finalSlide.settingDetails },
                        visualMatchReason = scoredPlan.matchReasonBn,
                        icon3DKey = cleanIcon3D,
                        emoji = cleanEmoji,
                        extraEmojis = if (cleanEmoji.isBlank()) emptyList() else finalSlide.extraEmojis,
                        badgeLabel = cleanBadge,
                        // Never attach unrelated payment badge on generic money actions without brand name
                        paymentBrandKey = if (listOf("বিকাশ", "নগদ", "রকেট", "উপায়", "bkash", "nagad", "rocket", "upay", "visa", "mastercard", "paypal").any { lowerClean.contains(it) }) finalSlide.paymentBrandKey else "",
                        brandLogoKey = if (listOf("বিকাশ", "নগদ", "রকেট", "উপায়", "bkash", "nagad", "rocket", "upay", "visa", "mastercard", "paypal", "youtube", "facebook", "tiktok", "instagram", "whatsapp", "telegram", "ইউটিউব", "ফেসবুক", "টিকটক", "ইন্সটাগ্রাম", "হোয়াটসঅ্যাপ", "টেলিগ্রাম").any { lowerClean.contains(it) }) finalSlide.brandLogoKey else ""
                    )
                } else {
                    finalSlide.copy(
                        prismaSceneKey = if (shouldClearAutoDeck) "" else finalSlide.prismaSceneKey,
                        obsidianSceneKey = if (shouldClearAutoDeck) "" else finalSlide.obsidianSceneKey,
                        auroraSceneKey = if (shouldClearAutoDeck) "" else finalSlide.auroraSceneKey,
                        visualMatchReason = scoredPlan.matchReasonBn
                    )
                }
                if (plannedSlide.emoji.isNotBlank()) usedEmojis.add(plannedSlide.emoji)
                if (plannedSlide.icon3DKey.isNotBlank()) usedIconKeys.add(plannedSlide.icon3DKey)
                previousSfxCue = plannedSlide.sfxCue
                previousBackdrop = plannedSlide.backdrop
                result.add(plannedSlide)
            }
        }

        for (i in 0 until result.size - 1) {
            val nextStart = result[i + 1].startMs
            val curStart = result[i].startMs
            val hasExplicit = explicitEndFlags.getOrElse(i) { false }
            if (nextStart > curStart && (!hasExplicit || result[i].endMs > nextStart)) {
                val gap = nextStart - curStart
                if (gap in 1200L..15000L || result[i].endMs > nextStart) {
                    result[i] = result[i].copy(endMs = nextStart)
                }
            }
        }

        return result
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    private fun buildAutoSlide(
        index: Int,
        startMs: Long,
        endMs: Long,
        text: String,
        usedEmojis: Set<String>,
        usedIconKeys: Set<String>,
        previousSfxCue: SfxCueType?,
        previousBackdrop: SceneBackdrop?
    ): MotionSlide {
        // Dialogue-Aware Parser: extracts "[Speaker Role]: Dialogue text" & strips bracket from display
        val parsedDialogue = FactCheckEngine.parseDialogueLine(text)
        // Extract Gemini scene, vehicle, mood/acting, and cast/count directive tags
        // so they drive scenes, vehicles, character classes, emotions & multi-person staging WITHOUT cluttering captions.
        val sceneVehicleHints = mutableListOf<String>()
        val moodHints = mutableListOf<String>()
        val castHints = mutableListOf<String>()
        val actionWorkHints = mutableListOf<String>()
        val directionHints = mutableListOf<String>()
        val motionTextHints = mutableListOf<String>()
        val sfxHints = mutableListOf<String>()
        val bgmHints = mutableListOf<String>()
        val roleHints = mutableListOf<String>()
        val positionHints = mutableListOf<String>()
        val iconHints = mutableListOf<String>()
        val animationHints = mutableListOf<String>()
        val highlightHints = mutableListOf<String>()
        val emojiHints = mutableListOf<String>()
        val themeHints = mutableListOf<String>()
        val layoutHints = mutableListOf<String>()
        val transitionHints = mutableListOf<String>()
        val lightingHints = mutableListOf<String>()
        val roleplayHints = mutableListOf<String>()
        val cinemaHints = mutableListOf<String>()
        val graphHints = mutableListOf<String>()
        val markHints = mutableListOf<String>()
        val revealHints = mutableListOf<String>()
        val verdictHints = mutableListOf<String>()
        val promoHints = mutableListOf<String>()
        val productHints = mutableListOf<String>()
        visualDirectiveTagRegex.findAll(parsedDialogue.dialogueText).forEach { match ->
            val key = match.groupValues[1].trim().lowercase().replace(Regex("""\s+"""), " ")
            val value = match.groupValues[2].trim()
            if (value.isNotEmpty()) {
                when {
                    key in setOf("aurora", "obsidian", "prisma", "nebula", "প্রিজমা", "নেবুলা", "search", "সার্চ", "query", "কমান্ড", "form", "ফর্ম", "card", "কার্ড", "মডেল", "স্লাইড") ->
                        Unit // Handled by NebulaPrisma2027 / Obsidian / Aurora catalogs on raw line; stripped cleanly here.
                    key in setOf("ইমোজি", "emoji") ->
                        emojiHints.add(value)
                    key in setOf("থিম", "theme") ->
                        themeHints.add(value)
                    key in setOf("লেআউট", "layout") ->
                        layoutHints.add(value)
                    key in setOf("ট্রানজিশন", "transition") ->
                        transitionHints.add(value)
                    key in setOf("লাইটিং", "আলো", "lighting") ->
                        lightingHints.add(value)
                    key in setOf("রোলপ্লে", "roleplay") ->
                        roleplayHints.add(value)
                    key in setOf("সিনেমা", "cinema") ->
                        cinemaHints.add(value)
                    key in setOf("গ্রাফ", "চার্ট", "graph", "chart") ->
                        graphHints.add(value)
                    key in setOf("দাগ", "পয়েন্টার", "পয়েন্টার", "আন্ডারলাইন", "mark", "pointer", "underline") ->
                        markHints.add(value)
                    key in setOf("রিভিল", "টেক্সটরিভিল", "টেক্সট রিভিল", "reveal") ->
                        revealHints.add(value)
                    key in setOf("ভার্ডিক্ট", "verdict") ->
                        verdictHints.add(value)
                    key in setOf("প্রমো", "promo") ->
                        promoHints.add(value)
                    key in setOf("পণ্য", "প্রোডাক্ট", "product") ->
                        productHints.add(value)
                    key in setOf("অঙ্গভঙ্গি", "চলাফেরা", "gesture", "movement") -> {
                        moodHints.add(value)
                        actionWorkHints.add(value)
                    }
                    key in setOf("রোল", "অভিনেতা", "role") ->
                        roleHints.add(value)
                    key in setOf("পজিশন", "স্টেজ", "position", "stage", "staging") ->
                        positionHints.add(value)
                    key in setOf("আইকন", "লোগো", "টুল", "ভিজ্যুয়াল", "ভিজুয়াল", "প্রপ", "icon", "logo", "tool", "visual", "prop") ->
                        iconHints.add(value)
                    key in setOf("এনিমেশন", "অ্যানিমেশন", "animation", "anim") ->
                        animationHints.add(value)
                    key in setOf("হাইলাইট", "ব্যাজ", "highlight", "badge") ->
                        highlightHints.add(value)
                    key in setOf("কাজ", "কাজের ধরন", "অ্যাক্টিভিটি", "work", "activity", "task") ->
                        actionWorkHints.add(value)
                    key in setOf("ডিরেকশন", "ক্যামেরা", "অবস্থান", "নির্দেশনা", "direction", "camera", "blocking") ->
                        directionHints.add(value)
                    key in setOf("মোশন টেক্সট", "মোশন", "টেক্সট", "ক্যাপশন", "motion text", "motion", "text", "caption") ->
                        motionTextHints.add(value)
                    key in setOf("সাউন্ড ইফেক্ট", "সাউন্ড", "ইফেক্ট", "sfx", "sound") ->
                        sfxHints.add(value)
                    key in setOf("মিউজিক", "আবহ", "বিজিএম", "music", "bgm") ->
                        bgmHints.add(value)
                    key in setOf("ভাব", "মুড", "অভিনয়", "অভিনয়", "একশন", "অ্যাকশন", "mood", "emotion", "action", "acting") ->
                        moodHints.add(value)
                    key in setOf("কাস্ট", "চরিত্র", "সংখ্যা", "cast", "with", "count") || key.startsWith("কার") ->
                        castHints.add(value)
                    else ->
                        sceneVehicleHints.add(value)
                }
            }
        }
        val explicitRoleDirective = roleHints.joinToString(" ").trim()
        val explicitPositionDirective = positionHints.joinToString(" ").trim()
        val explicitIconDirective = iconHints.joinToString(" • ").trim()
        val explicitAnimationDirective = animationHints.joinToString(" ").trim()
        val explicitHighlightBadge = highlightHints.joinToString(" • ").take(28).trim()
        val explicitEmojiOverride = emojiHints.firstOrNull()?.trim().orEmpty()
        val explicitThemeOverride = themeHints.firstOrNull()?.trim()?.uppercase()?.replace(" ", "_")?.replace("-", "_")
            ?.let { key -> NewspaperTheme.entries.firstOrNull { it.name == key || it.label.equals(key.replace("_", " "), ignoreCase = true) } }
        val explicitLayoutOverride = layoutHints.firstOrNull()?.trim()?.uppercase()?.replace(" ", "_")?.replace("-", "_")
            ?.let { key -> SlideLayoutType.entries.firstOrNull { it.name == key || it.label.equals(key.replace("_", " "), ignoreCase = true) } }
        val explicitTransitionOverride = transitionHints.firstOrNull()?.trim()?.uppercase()?.replace(" ", "_")?.replace("-", "_")
            ?.let { key -> TransitionStyle.entries.firstOrNull { it.name == key || it.label.equals(key.replace("_", " "), ignoreCase = true) } }
        val explicitLightingHint = lightingHints.joinToString(" ").trim()
        val roleplayDirectiveRaw = roleplayHints.joinToString(" ").trim()
        val explicitRoleplayPreset = if (roleplayDirectiveRaw.isNotEmpty()) {
            RoleplayCatalog.findByKey(roleplayDirectiveRaw) ?: RoleplayCatalog.detectPreset(roleplayDirectiveRaw)
        } else null
        val cinemaDirectiveRaw = cinemaHints.joinToString(" ").trim().lowercase()
        val graphDirectiveRaw = graphHints.joinToString(" ").trim().lowercase()
        val markDirectiveRaw = markHints.joinToString(" ").trim().lowercase()
        val revealDirectiveRaw = revealHints.joinToString(" ").trim().lowercase()
        val verdictDirectiveRaw = verdictHints.joinToString(" ").trim().lowercase()
        val promoDirectiveRaw = promoHints.joinToString(" ").trim()
        val productDirectiveRaw = productHints.joinToString(" ").trim()
        val explicitProductKey = if (productDirectiveRaw.isNotEmpty()) {
            (ProductCatalog.findByKey(productDirectiveRaw)
                ?: ProductCatalog.matchProducts(productDirectiveRaw, maxResults = 1).firstOrNull()
                ?: ProductCatalog.search(productDirectiveRaw).firstOrNull())?.key.orEmpty()
        } else ""
        val explicitPromoPreset = if (promoDirectiveRaw.isNotEmpty()) {
            AdScenePreset.entries.firstOrNull {
                it.key.equals(promoDirectiveRaw, ignoreCase = true) ||
                    it.name.equals(promoDirectiveRaw, ignoreCase = true) ||
                    it.keywords.any { kw -> promoDirectiveRaw.contains(kw, ignoreCase = true) }
            }
        } else null
        val explicitMarkOverride = when {
            markDirectiveRaw.isEmpty() -> ""
            listOf("check", "tick", "চেক", "টিক", "সঠিক", "রাইট").any { markDirectiveRaw.contains(it) } -> "CHECK"
            listOf("cross", "wrong", "ক্রস", "ভুল", "কাটা").any { markDirectiveRaw.contains(it) } -> "CROSS"
            listOf("glow", "গ্লো", "উজ্জ্বল", "ঝলক").any { markDirectiveRaw.contains(it) } -> "GLOW"
            listOf("highlight", "underline", "pointer", "mark", "দাগ", "আন্ডারলাইন", "পয়েন্টার", "পয়েন্টার", "হাইলাইট", "মার্ক", "কলম", "পেন").any { markDirectiveRaw.contains(it) } -> "HIGHLIGHT"
            else -> ""
        }
        val explicitTextRevealOverride = when {
            revealDirectiveRaw.contains("slide") || revealDirectiveRaw.contains("স্লাইড") -> TextRevealStyle.SLIDE_UP
            revealDirectiveRaw.contains("zoom") || revealDirectiveRaw.contains("জুম") -> TextRevealStyle.ZOOM_IN
            revealDirectiveRaw.contains("pen") || revealDirectiveRaw.contains("write") || revealDirectiveRaw.contains("পেন") ||
                revealDirectiveRaw.contains("কলম") || revealDirectiveRaw.contains("দাগ") ||
                markDirectiveRaw.contains("আন্ডারলাইন") || markDirectiveRaw.contains("underline") ||
                markDirectiveRaw.contains("দাগ") || markDirectiveRaw.contains("কলম") || markDirectiveRaw.contains("pen") ->
                TextRevealStyle.PEN_WRITE
            else -> TextRevealStyle.PEN_WRITE
        }
        val explicitVerdictOverride = when {
            verdictDirectiveRaw.isEmpty() -> FactCheckOverride.AUTO
            listOf("wrong", "false", "ভুল", "ক্রস", "cross").any { verdictDirectiveRaw.contains(it) } -> FactCheckOverride.WRONG
            listOf("right", "true", "সঠিক", "চেক", "check").any { verdictDirectiveRaw.contains(it) } -> FactCheckOverride.RIGHT
            else -> FactCheckOverride.AUTO
        }
        val visualDirectiveText = sceneVehicleHints.joinToString(" • ")
        val moodDirectiveLower = moodHints.joinToString(" ").lowercase()
        val castDirectiveLower = castHints.joinToString(" ").lowercase()
        val explicitActionWork = actionWorkHints.joinToString(", ")
        val explicitDirection = directionHints.joinToString(", ")
        val explicitMotionText = motionTextHints.joinToString(" • ").ifBlank { explicitHighlightBadge }.take(42)
        val explicitSfxHint = sfxHints.joinToString(" ")
        val explicitBgmHint = bgmHints.joinToString(" ")
        val cleanText = visualDirectiveTagRegex.replace(parsedDialogue.dialogueText, "")
            .replace(Regex("""\s{2,}"""), " ")
            .trim()
            .ifEmpty { parsedDialogue.dialogueText.trim() }
        val speakerLabel = parsedDialogue.speakerRole
        val lower = cleanText.lowercase()
        val directiveLower = visualDirectiveText.lowercase()
        val propMatchLower = if (directiveLower.isNotEmpty()) "$directiveLower $lower" else lower
        val speakerLower = speakerLabel.lowercase()
        val matchTextLower = if (speakerLower.isNotEmpty()) "$speakerLower $lower" else lower
        val hasBengali = cleanText.any { it in '\u0980'..'\u09FF' }

        var bestRule: MatchRule? = null
        var bestScore = 0
        val matchedKeywords = mutableListOf<String>()

        for (rule in rules) {
            var score = 0
            val hits = mutableListOf<String>()
            for (kw in rule.keywords) {
                if (containsKeyword(lower, kw)) {
                    score += if (kw.length >= 4) 3 else 2
                    hits.add(kw)
                }
            }
            if (score > bestScore) {
                bestScore = score
                bestRule = rule
                matchedKeywords.clear()
                matchedKeywords.addAll(hits)
            } else if (score > 0) {
                matchedKeywords.addAll(hits.take(2))
            }
        }

        // Also highlight big Bengali/English numbers, currency & percentages (e.g. "৪,০২৫ টাকা", "75%", "৫ ধাপে")
        val numberMatches = Regex("""[0-9০-৯]+(?:[.,/][0-9০-৯]+)*(?:\s*(?:টাকা|ধাপে|দিনে|মিনিটে|শতাংশ|ভাগ|জন|ফলোয়ার|%|৳|\$))?""")
            .findAll(cleanText)
            .map { it.value.trim() }
            .filter { it.isNotEmpty() }
            .toList()
        matchedKeywords.addAll(0, numberMatches)

        // Extract percentage target for animated progress bars (0% -> target%)
        val pctMatch = Regex("""([0-9০-৯]{1,3})\s*(?:%|শতাংশ|ভাগ)""").find(cleanText)
        val parsedPercent = pctMatch?.groupValues?.get(1)?.let { parseBengaliInt(it).coerceIn(1, 100) } ?: 0

        // Extract primary numeric counter for live rolling counter animation
        val numToken = Regex("""([0-9০-৯][0-9০-৯,]*)(?:\s*(টাকা|জন|ফলোয়ার|ফলোয়ার|দিন|মিনিট|৳|\$|followers?|users?))?""")
            .find(cleanText)
        val counterVal = numToken?.groupValues?.get(1)?.replace(",", "")?.let { parseBengaliLong(it) } ?: 0L
        val counterSuffix = numToken?.groupValues?.get(2)?.let { if (it.isNotBlank()) " $it" else "" } ?: ""

        // Contextual detection for interactive mobile frames, maps, moving props, locations & twist transitions
        val hasScamCall = listOf("ফোন কল", "কল দিন", "কল করছে", "অজানা কল", "ফোনে কথা", "ওটিপি", "পিন", "স্ক্যাম", "প্রতারণা", "phone call", "incoming call", "unknown call", "scam", "otp", "ring").any { containsKeyword(lower, it) }
        val hasForm = listOf("ফর্ম", "আবেদন", "অনলাইন", "রেজিস্ট্রেশন", "মেসেজ", "চ্যাট", "form", "apply", "online", "sms", "chat", "app").any { containsKeyword(lower, it) }
        val bdLocations = BangladeshGeoData.matchLocationsInText(matchTextLower, maxResults = 5)
        val locationHit = bdLocations.firstOrNull()?.displayTitleBn ?: listOf(
            "map", "route", "রাস্তা", "লোকেশন", "ঠিকানা", "ম্যাপ", "মানচিত্র"
        ).firstOrNull { containsKeyword(lower, it) }

        val movingProp = when {
            listOf("রকেট", "মহাকাশ", "নভোযান", "space", "rocket").any { containsKeyword(propMatchLower, it) } -> MovingPropType.ROCKET
            listOf("হেলিকপ্টার", "হেলিকপ্টারে", "helicopter", "chopper").any { containsKeyword(propMatchLower, it) } -> MovingPropType.HELICOPTER
            listOf("ড্রোন", "drone", "quadcopter").any { containsKeyword(propMatchLower, it) } -> MovingPropType.DRONE
            listOf("বিমান", "উড়োজাহাজ", "উড়োজাহাজ", "ফ্লাইট", "এয়ারপ্লেন", "এয়ারপ্লেন", "airport", "flight", "airplane", "plane", "jet").any { containsKeyword(propMatchLower, it) } -> MovingPropType.AIRPLANE
            listOf("ফায়ার সার্ভিস", "ফায়ার সার্ভিস", "দমকল", "fire truck", "fire engine").any { containsKeyword(propMatchLower, it) } -> MovingPropType.FIRE_TRUCK
            listOf("পুলিশ গাড়ি", "পুলিশের গাড়ি", "পুলিশ ভ্যান", "প্রিজন ভ্যান", "র‍্যাব", "police car", "police van", "patrol").any { containsKeyword(propMatchLower, it) } -> MovingPropType.POLICE_CAR
            listOf("অ্যাম্বুলেন্স", "জরুরি", "হাসপাতাল", "ambulance", "emergency").any { containsKeyword(propMatchLower, it) } -> MovingPropType.AMBULANCE
            listOf("ট্র্যাক্টর", "ট্রাক্টর", "পাওয়ার টিলার", "পাওয়ার টিলার", "নসিমন", "করিমন", "ভটভটি", "হাল", "tractor", "tiller", "nosimon", "korimon").any { containsKeyword(propMatchLower, it) } -> MovingPropType.TRACTOR
            listOf("জাহাজ", "লঞ্চ", "ফেরি", "বাল্কহেড", "কার্গো জাহাজ", "ট্রলার", "স্টিমার", "ship", "launch", "ferry", "cargo ship", "bulkhead", "trawler").any { containsKeyword(propMatchLower, it) } -> MovingPropType.SHIP_LAUNCH
            listOf("নৌকা", "ডিঙি", "বাইচ", "স্পিডবোট", "স্পিড বোট", "নদী", "boat", "speedboat", "rowboat", "river").any { containsKeyword(propMatchLower, it) } -> MovingPropType.BOAT
            listOf("মেট্রো", "মেট্রোরেল", "ট্রেন", "রেল", "রেলগাড়ি", "রেলগাড়ি", "আন্তঃনগর", "train", "railway", "metro rail", "metro").any { containsKeyword(propMatchLower, it) } -> MovingPropType.TRAIN
            listOf("বাস", "ডাবল ডেকার", "দোতলা বাস", "স্লিপার বাস", "কোচ", "এসি বাস", "মিনিবাস", "bus", "coach", "double decker", "মেট্রোবাস").any { containsKeyword(propMatchLower, it) } -> MovingPropType.BUS_METRO
            listOf("সিএনজি", "cng", "অটো", "অটোরিকশা", "টমটম", "ইজিবাইক", "ইজি বাইক", "মিশুক", "লেগুনা", "হিউম্যান হলার", "auto rickshaw", "easy bike", "tomtom", "leguna").any { containsKeyword(propMatchLower, it) } -> MovingPropType.CNG
            listOf("রিকশা", "রিক্সা", "প্যাডেল ভ্যান", "ভ্যান", "rickshaw", "paddle van").any { containsKeyword(propMatchLower, it) } -> MovingPropType.RICKSHAW
            listOf("সাইকেল", "বাইসাইকেল", "সাইক্লিস্ট", "bicycle", "cycle", "cyclist").any { containsKeyword(propMatchLower, it) } -> MovingPropType.BICYCLE
            listOf("বাইক", "মোটরসাইকেল", "স্কুটার", "পাঠাও", "উবার", "বাইকার", "bike", "motorcycle", "scooter", "pathao").any { containsKeyword(propMatchLower, it) } -> MovingPropType.MOTORCYCLE
            listOf("গাড়ি", "গাড়ি", "প্রাইভেট কার", "মোটর কার", "মাইক্রোবাস", "মাইক্রো", "হাইয়েস", "হাইয়েস", "প্রাডো", "পাজেরো", "জীপ", "চাঁদের গাড়ি", "চাঁদের গাড়ি", "ট্যাক্সি", "পিকআপ", "ট্রাক", "লরি", "কাভার্ড ভ্যান", "অয়েল ট্যাঙ্কার", "অয়েল ট্যাঙ্কার", "ময়লার গাড়ি", "আবর্জনা", "ডাম্প ট্রাক", "car", "drive", "traffic", "microbus", "hiace", "suv", "taxi", "pickup", "truck", "covered van", "tanker", "garbage").any { containsKeyword(propMatchLower, it) } -> MovingPropType.CAR
            else -> MovingPropType.NONE
        }

        // Location-Locked Scene Engine:
        // 1) Explicit [দৃশ্য:] directive wins FIRST via WorldSceneCatalog.
        // 2) Spoken text WorldSceneCatalog match wins next.
        // 3) Fallback keyword scan uses boundary-safe containsKeyword().
        // 4) Unmatched slides NEVER get random rotating paddy/beach/waterfall scenery!
        //    They stay cleanly on a topic-appropriate backdrop (and consecutive same-scene slides keep continuity).
        val directiveWorldScene = if (visualDirectiveText.isNotBlank()) {
            WorldSceneCatalog.detectScene(visualDirectiveText)
        } else null
        val spokenWorldScene = WorldSceneCatalog.detectScene(cleanText)
        val matchedWorldForBackdrop = directiveWorldScene ?: spokenWorldScene
        val sceneScanLower = if (visualDirectiveText.isNotBlank()) "$directiveLower $lower" else lower
        val isBusinessOrTechTopic = listOf(
            "ক্যাশফ্লো", "বিজনেস", "ব্যবসা", "ইনকাম", "আয়", "আয়", "স্টার্টআপ", "এআই", "এসইও",
            "মার্কেটিং", "ড্রপশিপিং", "ফ্রিল্যান্সিং", "অনলাইন", "সফটওয়্যার", "অ্যাডস", "ইউটিউব",
            "কন্টেন্ট", "মনেটাইজেশন", "মনিটাইজেশন", "প্রফিট", "লাভ", "পুঁজি", "হিসাব", "roi",
            "cashflow", "business", "income", "startup", "ai", "seo", "marketing", "dropshipping",
            "freelance", "online", "saas", "ads", "youtube", "profit", "monetization", "affiliate"
        ).any { containsKeyword(sceneScanLower, it) }

        val contextualBackdrop = when {
            matchedWorldForBackdrop != null -> PipeScriptParser.backdropForWorldScene(matchedWorldForBackdrop)
            listOf("ভোটকেন্দ্র", "পোলিং", "ব্যালট", "ভোটের লাইন", "polling center", "ballot", "voter queue").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.ELECTION_POLLING_CENTER
            listOf("জনসভা", "মিছিল", "নির্বাচন", "ভোট", "সমাবেশ", "র‍্যালি", "rally", "election", "procession").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.POLITICAL_RALLY
            listOf("হাসপাতাল", "ক্লিনিক", "রোগী", "ওয়ার্ড", "hospital", "clinic", "ward").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.HOSPITAL_WARD
            listOf("আদালত", "কোর্ট", "বিচারক", "জজ", "উকিল", "হাইকোর্ট", "court", "judge", "witness").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.COURTROOM
            listOf("থানা", "পুলিশ স্টেশন", "হাজত", "ওসি", "police station", "jail").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.POLICE_STATION
            listOf("ব্যাংক", "বিকাশ এজেন্ট", "নগদ এজেন্ট", "এজেন্ট শপ", "bank", "atm", "agent shop").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.BANK_MFS_SHOP
            listOf("গার্মেন্টস", "কারখানা", "ফ্যাক্টরি", "শ্রমিক", "garments", "factory").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.FACTORY_GARMENTS
            listOf("স্টেডিয়াম", "স্টেডিয়ামে", "স্টেডিয়াম", "ক্রিকেট স্টেডিয়াম", "ফুটবল স্টেডিয়াম", "গ্যালারি", "stadium", "cricket stadium", "football stadium").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.STADIUM
            listOf("গ্রামের মাঠ", "খেলার মাঠ", "মাঠে খেল", "খোলা মাঠ", "সবুজ মাঠ", "মাঠ", "মাঠে", "playground", "village field", "open field").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.LUSH_VILLAGE
            listOf("রেলস্টেশন", "স্টেশন", "ট্রেন স্টেশন", "railway station", "platform").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.RAILWAY_STATION
            listOf("বিমানবন্দর", "এয়ারপোর্ট", "ফ্লাইট", "airport", "terminal flight").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.AIRPORT
            listOf("লঞ্চঘাট", "লঞ্চ টার্মিনাল", "ফেরিঘাট", "launch terminal", "ghat").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.LAUNCH_TERMINAL
            listOf("রাজপ্রাসাদ", "জমিদার বাড়ি", "জমিদার", "রাজা", "রানি", "palace", "zamindar", "kingdom").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.ROYAL_PALACE
            listOf("টং দোকান", "চায়ের দোকান", "চায়ের দোকান", "চায়ের টং", "tea stall").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.TEA_STALL
            listOf("মাদ্রাসা", "মাদরাসা", "হুজুরের ক্লাস", "madrasa", "madrasah").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.MADRASA_CLASS
            listOf("শপিং মল", "সুপারশপ", "shopping mall", "mall").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.SHOPPING_MALL
            listOf("কাঁচাবাজার", "মাছের বাজার", "সবজি বাজার", "kacha bazaar", "fish market").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.FISH_VEG_MARKET
            listOf("পুকুর ঘাট", "পুকুরপাড়", "পুকুরপাড়", "পুকুর", "pond ghat", "village pond").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.POND_GHAT
            listOf("বস্তি এলাকা", "বস্তি", "ঝুপড়ি", "ঝুপড়ি", "slum").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.SLUM_AREA
            listOf("বাড়ির ছাদ", "বাড়ির ছাদ", "ছাদে", "rooftop").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.ROOFTOP_TERRACE
            listOf("বাসের ভেতর", "ট্রেনের ভেতর", "চলন্ত বাস", "চলন্ত ট্রেন", "inside bus", "inside train").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.INSIDE_BUS_TRAIN
            listOf("জেলখানা", "হাজতখানা", "কারাগার", "হাজত", "jail", "prison").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.JAIL_PRISON
            listOf("টিভি স্টুডিও", "নিউজ স্টুডিও", "লাইভ নিউজ", "tv studio", "news studio").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.TV_NEWS_STUDIO
            listOf("মন্দির", "গির্জা", "পূজা", "চার্চ", "temple", "church").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.TEMPLE_CHURCH
            listOf("গ্রামীণ মেলা", "বৈশাখী মেলা", "নাগরদোলা", "মেলা", "village fair", "mela").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.VILLAGE_FAIR_MELA
            listOf("বিয়ের বাড়ি", "বিয়ের বাড়ি", "কমিউনিটি সেন্টার", "বিয়ের স্টেজ", "wedding hall").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.WEDDING_HALL
            listOf("মসজিদ", "নামাজ", "ঈদ", "রমজান", "mosque", "prayer").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.MOSQUE_GROUNDS
            listOf("বৃষ্টি", "বর্ষা", "rain", "monsoon").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.MONSOON_RAIN
            OfflineVisualPlanner.hasRealStarryNightContext(sceneScanLower) || listOf("রাত", "রাতে", "জোনাকি", "নক্ষত্র", "night", "firefly").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.STARRY_NIGHT_FIREFLIES
            listOf("সমুদ্র", "সাগর", "সৈকত", "beach", "sea", "ocean").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.SEA_BEACH
            listOf("ঝরনা", "পাহাড়", "পাহাড়", "কুয়াশা", "waterfall", "hill", "mist").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.MISTY_HILLS_WATERFALL
            listOf("সূর্যাস্ত", "সন্ধ্যা", "sunset", "evening").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.SUNSET_HORIZON
            listOf("ফুল", "বাগান", "flower", "garden").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.FLOWER_GARDEN
            listOf("ধান", "ফসল", "ক্ষেত", "paddy", "harvest").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.GOLDEN_PADDY_FIELD
            listOf("নদী", "নৌকা", "river", "boat", "padma", "পদ্মা").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.RIVER_SAILBOAT
            listOf("রাস্তা", "রাস্তায়", "রাস্তায়", "সড়ক", "সড়ক", "গলি", "পথ", "মেট্রো", "ফ্লাইওভার", "হাইওয়ে", "হাইওয়ে", "ব্রিজ", "রেললাইন", "road", "street", "bridge", "highway", "flyover", "metro").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.HIGHWAY_BRIDGE
            listOf("ইউনিয়ন", "পরিষদ", "চেয়ারম্যান", "union parishad", "parishad", "সরকারি অফিস").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.UNION_PARISHAD
            listOf("স্কুল", "কলেজ", "পরীক্ষা", "ছাত্র", "শিক্ষা", "school", "college", "university").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.SCHOOL_COLLEGE
            listOf("বাসা", "বাসায়", "বাসায়", "বাড়ি", "বাড়ি", "বাড়িতে", "বাড়িতে", "ঘর", "ঘরে", "রান্নাঘর", "রান্না", "বেডরুম", "ড্রয়িং রুম", "ডাইনিং", "home", "house", "kitchen", "bedroom").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.BANGLA_VILLAGE
            listOf("অফিস", "অফিসে", "কর্পোরেট", "মিটিং", "বোর্ডরুম", "office", "corporate", "meeting").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.MODERN_OFFICE
            listOf("গ্রাম", "village").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.LUSH_VILLAGE
            listOf("বাজার", "দোকান", "দোকানদার", "শপ", "রেস্টুরেন্ট", "market", "shop").any { containsKeyword(sceneScanLower, it) } -> SceneBackdrop.MARKET_SHOP
            isBusinessOrTechTopic -> SceneBackdrop.STUDIO_DARK
            previousBackdrop != null -> previousBackdrop
            else -> SceneBackdrop.WARM_CREAM
        }

        val isTwist = listOf("সাবধান", "চমক", "ব্রেকিং", "অবশেষে", "জানেন কি", "কিন্তু", "twist", "breaking", "alert", "warning", "shock", "suddenly").any { containsKeyword(lower, it) }
        val transition = explicitTransitionOverride ?: when {
            isTwist -> listOf(TransitionStyle.WHIP_PAN, TransitionStyle.FLIP_3D, TransitionStyle.ZOOM_BURST)[index % 3]
            locationHit != null -> TransitionStyle.WHIP_PAN
            parsedPercent > 0 -> TransitionStyle.FLYING_LAYERS
            index % 3 == 0 -> TransitionStyle.ZOOM_BURST
            else -> TransitionStyle.NONE
        }

        val entrance = CardEntranceStyle.entries[index % CardEntranceStyle.entries.size]

        val moodScan = if (moodDirectiveLower.isNotEmpty()) "$moodDirectiveLower $lower" else lower
        val businessExpression = PipeScriptParser.detectBusinessExpression(cleanText, moodDirectiveLower)
        val familyExpression = PipeScriptParser.detectFamilyExpression(cleanText, moodDirectiveLower)
        val specialExpression = businessExpression ?: familyExpression
        val detectedActingMood = PipeScriptParser.detectActingMood(cleanText, moodDirectiveLower, specialExpression)
        val expression = specialExpression ?: when {
            listOf("ভাষণ", "স্লোগান", "বক্তৃতা", "জনসভা", "speech", "rally", "slogan").any { moodScan.contains(it) } ->
                CharacterExpression.SPEECH_RALLY
            listOf("দুঃখিত", "কান্না", "কান্দ", "হতাশ", "কষ্ট", "বেদনা", "মন খারাপ", "sad", "crying", "cry", "frustrated").any { moodScan.contains(it) } ||
                detectedActingMood == ActingMood.SAD_FAILURE ->
                CharacterExpression.SAD_CRYING
            listOf("রাগান্বিত", "রাগ", "প্রতিবাদ", "হুঁশিয়ার", "হুঁশিয়ার", "সতর্কবার্তা", "বিক্ষোভ", "angry", "protest", "warning").any { moodScan.contains(it) } ||
                detectedActingMood == ActingMood.WARNING_SCAM ->
                CharacterExpression.ANGRY_WARNING
            listOf("চিন্তিত", "দ্বিধা", "ভাব", "কনফিউজড", "প্রশ্ন", "কীভাবে", "কেন", "thinking", "confused").any { moodScan.contains(it) } ||
                detectedActingMood == ActingMood.DREAM_PLAN ->
                CharacterExpression.THINKING_CONFUSED
            listOf("কাজ", "চলাফেরা", "টাইপ", "স্যালুট", "চালা", "হাঁট", "দৌড়", "দৌড়", "working", "action", "typing", "salute").any { moodScan.contains(it) } ->
                CharacterExpression.WORKING_ACTION
            hasScamCall || isTwist -> CharacterExpression.SHOCKED
            listOf("আনন্দিত", "বিজয়ী", "বিজয়ী", "খুশি", "হাসি", "happy", "celebrating", "victory").any { moodScan.contains(it) } ||
                bestRule?.confetti == true || detectedActingMood == ActingMood.SUCCESS ||
                containsKeyword(lower, "সফল") || containsKeyword(lower, "অভিনন্দন") -> CharacterExpression.HAPPY
            bestRule?.badgeLabel?.contains("এনআইডি") == true || containsKeyword(lower, "বাধ্যতামূলক") -> CharacterExpression.SERIOUS
            else -> CharacterExpression.EXPLAINING
        }

        val phraseList = FactCheckEngine.splitPhrasesForVerdict(cleanText)
        val phraseVerdicts = FactCheckEngine.detectPhraseVerdicts(phraseList, FactCheckOverride.AUTO)
        val isContrast = phraseVerdicts.contains(VerdictType.WRONG) && phraseVerdicts.contains(VerdictType.RIGHT)
        val highlightMark = explicitMarkOverride.ifBlank {
            when {
                isContrast -> "GLOW"
                phraseVerdicts.contains(VerdictType.WRONG) || hasScamCall -> "CROSS"
                phraseVerdicts.contains(VerdictType.RIGHT) -> "CHECK"
                isTwist -> "GLOW"
                parsedPercent > 0 -> "HIGHLIGHT"
                else -> ""
            }
        }

        // Mood-matched premium theme palette
        val moodThemes = listOf(
            NewspaperTheme.SKY_CYAN_STUDIO,
            NewspaperTheme.CALM_MINT_STUDIO,
            NewspaperTheme.DEEP_NAVY_STUDIO,
            NewspaperTheme.WARM_GOLDEN_STUDIO,
            NewspaperTheme.CLEAN_OFFWHITE_CANVAS
        )
        val chosenTheme = explicitThemeOverride ?: bestRule?.theme ?: moodThemes[index % moodThemes.size]

        // Match ONLY genuine emoji/icon hits — NEVER inject unrelated rotating icons when nothing matches!
        val universalHits = UniversalAssetCatalog.extractMatchingEmojis(lower, limit = 4)
        val hasGenuineMatch = explicitEmojiOverride.isNotBlank() || universalHits.isNotEmpty() || bestRule != null
        val candidateEmoji = when {
            explicitEmojiOverride.isNotBlank() -> explicitEmojiOverride
            universalHits.isNotEmpty() -> universalHits.firstOrNull { it !in usedEmojis } ?: universalHits.first()
            bestRule != null -> bestRule.emojiPool.firstOrNull { it !in usedEmojis } ?: bestRule.emojiPool.first()
            else -> ""
        }
        val extraEmojis = if (hasGenuineMatch) {
            universalHits.filter { it != candidateEmoji }.distinct().take(3)
        } else emptyList()

        // Pick 3D icon ONLY when a real keyword rule matched (never random rotation!)
        val baseIcon = bestRule?.icon3D ?: Icon3DType.IDEA_BULB
        var iconKey = if (bestRule != null) {
            val palette = bestRule.iconPalette
            val finish = listOf("gloss", "neon", "pro")[index % 3]
            "${baseIcon.name.lowercase()}_${palette}_$finish"
        } else ""
        if (iconKey.isNotEmpty() && iconKey in usedIconKeys) {
            iconKey = EmojiIconDatabase.allIcons3D
                .firstOrNull { it.baseIcon == baseIcon && it.key !in usedIconKeys }?.key ?: iconKey
        }

        val explicitGraphLayout = when {
            graphDirectiveRaw.isEmpty() -> null
            listOf("bar", "percent", "gauge", "curve", "line", "rising", "falling", "stats", "বার", "শতাংশ", "গ্রাফ", "চার্ট", "গেজ", "বৃদ্ধি", "হ্রাস", "হিসাব").any { graphDirectiveRaw.contains(it) } ->
                SlideLayoutType.DATA_PROGRESS_STATS
            listOf("verdict", "compare", "split", "vs", "তুলনা", "পার্থক্য", "সঠিক", "ভুল").any { graphDirectiveRaw.contains(it) } ->
                SlideLayoutType.COMPARISON_CHECKLIST
            listOf("flow", "step", "storyboard", "ফ্লো", "ধাপ").any { graphDirectiveRaw.contains(it) } ->
                SlideLayoutType.STEP_CARDS
            else -> SlideLayoutType.DATA_PROGRESS_STATS
        }

        // Intelligent dynamic layout routing — falls back to ABSTRACT_KINETIC when no specific rule matches!
        val chosenLayout = explicitLayoutOverride ?: explicitGraphLayout ?: when {
            hasScamCall && (containsKeyword(lower, "কল") || containsKeyword(lower, "call")) -> SlideLayoutType.PHONE_CALL_OVERLAY
            parsedPercent > 0 -> SlideLayoutType.DATA_PROGRESS_STATS
            locationHit != null -> SlideLayoutType.MAP_LOCATION_PIN
            hasForm -> SlideLayoutType.PHONE_FORM_TYPING
            containsKeyword(lower, "ধাপে") || containsKeyword(lower, "পয়েন্ট") || containsKeyword(lower, "পয়েন্ট") || containsKeyword(lower, "তালিকা") ->
                if (index % 2 == 0) SlideLayoutType.STEP_CARDS else SlideLayoutType.STAGGERED_GRID_INFO
            bestRule != null -> bestRule.layoutType
            else -> SlideLayoutType.ABSTRACT_KINETIC
        }

        val phoneSub = when (chosenLayout) {
            SlideLayoutType.PHONE_CALL_OVERLAY -> "⚠️ Unknown / Scam Call"
            SlideLayoutType.PHONE_FORM_TYPING -> "অনলাইন আবেদন ও যাচাই"
            SlideLayoutType.MAP_LOCATION_PIN ->
                bdLocations.joinToString(" → ") { it.breadcrumbBn }
                    .ifBlank { locationHit?.replaceFirstChar { it.uppercase() } ?: "বাংলাদেশ" }
            else -> bdLocations.firstOrNull()?.breadcrumbBn ?: ""
        }

        val scriptGender = ScriptGenderGuard.detectGender("$speakerLabel $castDirectiveLower $matchTextLower")
        // Keyword-to-Character Auto-Binder respecting explicit gender cues
        val boundCharacter = when {
            listOf("নেতা", "চেয়ারম্যান", "চেয়ারম্যান", "এমপি", "মন্ত্রী", "ভোট", "নির্বাচন", "leader", "chairman", "politics", "vote").any { containsKeyword(lower, it) } -> CharacterScene.POLITICIAN_LEADER
            listOf("হুজুর", "ইমাম", "মসজিদ", "নামাজ", "ইসলাম", "কুরআন", "রমজান", "ঈদ", "imam", "mosque", "islam", "prayer").any { containsKeyword(lower, it) } -> CharacterScene.VILLAGE_PANJABI_MAN
            listOf("ডাক্তার", "হাসপাতাল", "চিকিৎসা", "ওষুধ", "রোগ", "স্বাস্থ্য", "doctor", "hospital", "medical", "health").any { containsKeyword(lower, it) } -> CharacterScene.DOCTOR
            listOf("শিক্ষক", "স্যার", "ম্যাডাম", "ক্লাস", "teacher", "professor", "lecturer").any { containsKeyword(lower, it) } -> CharacterScene.TEACHER
            listOf("ব্যবসা", "দোকান", "লাভ", "টাকা", "বিকাশ", "নগদ", "ইনকাম", "business", "shop", "money", "profit", "income").any { containsKeyword(lower, it) } -> CharacterScene.BUSINESSMAN
            listOf("ছাত্র", "শিক্ষার্থী", "পরীক্ষা", "স্কুল", "কলেজ", "বিশ্ববিদ্যালয়", "student", "exam", "school", "college").any { containsKeyword(lower, it) } -> CharacterScene.STUDENT_YOUTH
            listOf("কৃষক", "চাষ", "ফসল", "ধান", "গ্রাম", "farmer", "agriculture", "village").any { containsKeyword(lower, it) } -> CharacterScene.FARMER_VILLAGER
            listOf("পুলিশ", "থানা", "অফিসার", "আইন", "গ্রেপ্তার", "মামলা", "police", "officer", "law", "security").any { containsKeyword(lower, it) } -> CharacterScene.POLICE_OFFICER
            listOf("সিম", "কাস্টমার", "সাপোর্ট", "হেল্পলাইন", "sim", "support", "helpline").any { containsKeyword(lower, it) } -> CharacterScene.CUSTOMER_CARE_AGENT
            scriptGender == ExplicitGender.FEMALE_ONLY -> CharacterScene.ELDERLY_SAREE_WOMAN
            listOf("মা", "বাবা", "পরিবার", "সন্তান", "parent", "father", "mother", "family").any { containsKeyword(lower, it) } -> CharacterScene.FATHER_MOTHER
            listOf("ছেলে", "মেয়ে", "মেয়ে", "বন্ধু", "তরুণ", "boy", "girl", "youth", "friend").any { containsKeyword(lower, it) } -> CharacterScene.BOY_GIRL
            bestRule != null && bestRule.characterScene != CharacterScene.NONE -> bestRule.characterScene
            else -> CharacterScene.MODERN_EXPLAINER_MAN
        }

        // Dynamic Human Motion Icon matched to action/topic
        val humanMotion = when {
            movingProp != MovingPropType.NONE -> HumanMotionIcon.RIDING_VEHICLE
            hasForm || containsKeyword(lower, "অনলাইন") || containsKeyword(lower, "মোবাইল") || containsKeyword(lower, "app") -> HumanMotionIcon.WORKING_LAPTOP
            bestRule?.confetti == true || containsKeyword(lower, "সফল") || containsKeyword(lower, "অভিনন্দন") -> HumanMotionIcon.CELEBRATING
            isTwist || containsKeyword(lower, "প্রশ্ন") || containsKeyword(lower, "জানেন") || containsKeyword(lower, "কীভাবে") -> HumanMotionIcon.THINKING
            containsKeyword(lower, "দ্রুত") || containsKeyword(lower, "এখনই") || containsKeyword(lower, "fast") -> HumanMotionIcon.RUNNING
            else -> HumanMotionIcon.WALKING
        }

        // Auto-alternate all 4 rich designer Card Box styles across slides
        val cardBoxStyle = when {
            graphDirectiveRaw.isNotEmpty() && listOf("compare", "verdict", "split", "vs", "তুলনা", "পার্থক্য").any { graphDirectiveRaw.contains(it) } -> CardBoxStyle.SPLIT_COMPARISON
            graphDirectiveRaw.isNotEmpty() || parsedPercent > 0 -> CardBoxStyle.PROGRESS_STAT
            chosenLayout == SlideLayoutType.COMPARISON_CHECKLIST -> CardBoxStyle.SPLIT_COMPARISON
            else -> CardBoxStyle.entries[index % CardBoxStyle.entries.size]
        }

        // Match full-body articulated character role across 13 Bangladeshi & universal categories
        // Prioritize explicit [Speaker Role] from dialogue-structured scripts!
        val explicitRoleId = if (explicitRoleDirective.isNotEmpty()) {
            CashflowTagRegistry.resolveRoleId(explicitRoleDirective)
                .ifBlank { FactCheckEngine.resolveSpeakerRoleHint(explicitRoleDirective) }
        } else ""
        val speakerHintId = explicitRoleId.ifBlank { FactCheckEngine.resolveSpeakerRoleHint(speakerLabel) }
        val isDramaticLine = PipeScriptParser.isDramaticStoryLine(cleanText, speakerLabel)
        val isNarratorHostMode = !isDramaticLine && PipeScriptParser.isNarratorExplanatoryLine(cleanText, speakerLabel)
        val speakerMatchedRole = when {
            speakerHintId.isNotEmpty() -> FullBodyCharacterRig.findById(speakerHintId)
            explicitRoleDirective.isNotEmpty() -> FullBodyCharacterRig.matchRoleFromText(explicitRoleDirective.lowercase())
            speakerLower.isNotEmpty() -> FullBodyCharacterRig.matchRoleFromText(speakerLower)
            isNarratorHostMode -> FullBodyCharacterRig.findById("narrator")
            else -> null
        }
        val matchedRole = speakerMatchedRole
            ?: FullBodyCharacterRig.matchRoleFromText(matchTextLower)
            ?: if (isDramaticLine || (parsedDialogue.isDialogueLabeled && speakerLabel.isNotBlank() && !listOf("narrator", "উপস্থাপক", "বর্ণনাকারী").any { speakerLower.contains(it) })) {
                FullBodyCharacterRig.findById("youth")
            } else null
        val rawResolvedRoleId = matchedRole?.id ?: FullBodyCharacterRig.defaultRoleForScene(boundCharacter).id
        val resolvedRoleId = ScriptGenderGuard.enforceRoleGender(rawResolvedRoleId, scriptGender)

        // Match Bangladeshi MFS, commercial bank, or payment gateway badge
        val matchedBrand = BangladeshiPaymentBadges.matchBrand(matchTextLower)
        val resolvedBrandKey = matchedBrand?.key ?: ""

        // Match official social media brand logo / page card from script
        val matchedSocial = SocialPlatform.detectFromText(lower)
        val resolvedSocialKey = matchedSocial?.key ?: ""

        // Full-context Scene SFX Auto-Matcher across ALL 11 categories (Anti-Repeat + Strict Islamic Guard!)
        val earlyPose = CharacterActionDetector.detectPose(
            text = "$lower $explicitActionWork",
            hint = explicitActionWork,
            fallback = if (movingProp != MovingPropType.NONE) CharacterPose.WALKING else CharacterPose.STANDING
        )
        val moodSfx = SemanticSfxMatcher.selectSfxForScene(
            explicitHint = explicitSfxHint,
            textLower = lower,
            moodLower = moodDirectiveLower,
            actionWorkLower = explicitActionWork.lowercase(),
            backdrop = contextualBackdrop,
            sceneTitleLower = visualDirectiveText.lowercase(),
            pose = earlyPose,
            expression = expression,
            movingProp = movingProp,
            roleId = resolvedRoleId,
            hasPaymentBrand = matchedBrand != null,
            hasMoneyNumber = numberMatches.any { it.contains("টাকা") || it.contains("৳") },
            hasPhoneOverlay = chosenLayout == SlideLayoutType.PHONE_CALL_OVERLAY || chosenLayout == SlideLayoutType.PHONE_FORM_TYPING,
            hasForm = hasForm,
            isTwist = isTwist,
            ruleDefault = bestRule?.sfxCue,
            previousCue = previousSfxCue,
            slideIndex = index
        )

        val ctaOptions = listOf("বিস্তারিত দেখুন", "সাবস্ক্রাইব করুন", "লাইক ও শেয়ার করুন", "এখনই জানুন")
        val ctaLabel = ctaOptions[index % ctaOptions.size]

        // Dynamic Cast Scaling: SOLO (1), DIALOGUE_2 (2), GROUP_3 (3), or CROWD_RALLY (4-14+)
        // STRICTLY honors explicit Gemini [কাস্ট: ...] tags, numeric Bengali/English counts, and ALL matched roles!
        val directiveMatchedRoles = if (castDirectiveLower.isNotEmpty()) {
            FullBodyCharacterRig.matchAllRolesFromText(castDirectiveLower)
        } else emptyList()
        val matchedRoles = (directiveMatchedRoles + FullBodyCharacterRig.matchAllRolesFromText(lower)).distinctBy { it.id }

        val hasDialogueCue = listOf("বললেন", "জিজ্ঞেস", "উত্তর দিলেন", "সংলাপ", "কথোপকথন", "কথা বল", "সাক্ষাৎকার", "\"", "“", "ask", "reply", "dialogue", "conversation").any { containsKeyword(lower, it) }

        val castPlan = CastDirector.planCastForLine(
            text = lower,
            speakerRoleId = resolvedRoleId,
            matchedRoleIds = matchedRoles.map { it.id },
            castDirective = castDirectiveLower,
            scriptGender = scriptGender,
            hasDialogueCue = hasDialogueCue,
            hasExplicitRoleplayPreset = explicitRoleplayPreset != null,
            isDialogueLabeled = parsedDialogue.isDialogueLabeled,
            speakerLabel = speakerLabel
        )
        val crowdType = castPlan.crowdType
        val castMode = castPlan.castMode

        val genderMatchedRoles = when (scriptGender) {
            ExplicitGender.FEMALE_ONLY -> matchedRoles.filter { it.isFemale }
            ExplicitGender.MALE_ONLY -> matchedRoles.filter { !it.isFemale }
            else -> matchedRoles
        }
        val primaryIsFemale = ScriptGenderGuard.isFemaleRoleId(resolvedRoleId)

        val secondaryRoleId = if (castMode == CastMode.DIALOGUE_2 || castMode == CastMode.GROUP_3 || castMode == CastMode.CROWD_RALLY) {
            explicitRoleplayPreset?.defaultRightRole?.takeIf { it != resolvedRoleId }
                ?: castPlan.charactersList.getOrNull(1)?.takeIf { it != resolvedRoleId }
                ?: genderMatchedRoles.firstOrNull { it.id != resolvedRoleId }?.id
                ?: when {
                    scriptGender == ExplicitGender.FEMALE_ONLY ->
                        ScriptGenderGuard.sameGenderFallback(true, setOf(resolvedRoleId))
                    scriptGender == ExplicitGender.MALE_ONLY -> when (resolvedRoleId) {
                        "police", "traffic_police", "db_police" -> "villain"
                        "doctor" -> "patient"
                        "judge" -> "lawyer"
                        "teacher" -> "student"
                        "father" -> "elder_son"
                        "politician" -> "voter"
                        "huzur_imam" -> "student"
                        "shopkeeper" -> "customer"
                        else -> ScriptGenderGuard.sameGenderFallback(false, setOf(resolvedRoleId))
                    }
                    else -> when (resolvedRoleId) {
                        "police", "traffic_police", "db_police" -> "villain"
                        "doctor" -> "patient"
                        "judge" -> "lawyer"
                        "teacher" -> "student"
                        "father" -> if (scriptGender == ExplicitGender.BOTH) "mother" else "elder_son"
                        "mother" -> if (scriptGender == ExplicitGender.BOTH) "baby_child" else "young_sister"
                        "politician" -> "voter"
                        "huzur_imam" -> "student"
                        "shopkeeper" -> "customer"
                        "rich_arrogant_man", "security_gatekeeper", "mysterious_stranger" -> "youth"
                        else -> ScriptGenderGuard.sameGenderFallback(primaryIsFemale, setOf(resolvedRoleId))
                    }
                }
        } else ""

        val tertiaryRoleId = if (castMode == CastMode.GROUP_3 || castMode == CastMode.CROWD_RALLY) {
            castPlan.charactersList.getOrNull(2)?.takeIf { it != resolvedRoleId && it != secondaryRoleId }
                ?: genderMatchedRoles.firstOrNull { it.id != resolvedRoleId && it.id != secondaryRoleId }?.id
                ?: when {
                    scriptGender == ExplicitGender.FEMALE_ONLY ->
                        ScriptGenderGuard.sameGenderFallback(true, setOf(resolvedRoleId, secondaryRoleId))
                    scriptGender == ExplicitGender.MALE_ONLY -> when (resolvedRoleId) {
                        "doctor" -> "customer"
                        "judge" -> "villain"
                        "shopkeeper" -> "youth"
                        else -> ScriptGenderGuard.sameGenderFallback(false, setOf(resolvedRoleId, secondaryRoleId))
                    }
                    else -> when (resolvedRoleId) {
                        "doctor" -> "patient"
                        "judge" -> "villain"
                        "shopkeeper" -> "youth"
                        else -> ScriptGenderGuard.sameGenderFallback(primaryIsFemale, setOf(resolvedRoleId, secondaryRoleId))
                    }
                }
        } else ""

        val detectedPose = earlyPose
        val dirLower = explicitDirection.lowercase()
        val detectedFraming = when {
            listOf("ক্লোজ", "কাছ থেকে", "close-up", "closeup", "close up", "মুখ").any { dirLower.contains(it) } -> CameraFraming.CLOSE_UP
            listOf("ওয়াইড", "ওয়াইড", "দূর থেকে", "wide", "full").any { dirLower.contains(it) } -> CameraFraming.WIDE
            listOf("ওভার", "পেছন থেকে", "over shoulder", "two shot").any { dirLower.contains(it) } -> CameraFraming.OVER_SHOULDER
            castMode == CastMode.CROWD_RALLY -> CameraFraming.WIDE
            castMode == CastMode.DIALOGUE_2 -> CameraFraming.OVER_SHOULDER
            else -> CameraFraming.MEDIUM
        }
        val explicitCinemaModeKey = if (cinemaDirectiveRaw.isNotEmpty()) {
            CinemaCameraMode.entries.firstOrNull {
                it.key.equals(cinemaDirectiveRaw, ignoreCase = true) ||
                    it.name.equals(cinemaDirectiveRaw, ignoreCase = true)
            }?.key ?: when {
                listOf("ট্র্যাক", "হাঁটার সাথে", "follow", "track").any { cinemaDirectiveRaw.contains(it) } -> CinemaCameraMode.WALK_TRACKING_SHOT.key
                listOf("হ্যান্ডহেল্ড", "কম্পন", "handheld", "shake").any { cinemaDirectiveRaw.contains(it) } -> CinemaCameraMode.HANDHELD_CINEMA.key
                listOf("প্যান", "স্পিকার", "pan", "speaker").any { cinemaDirectiveRaw.contains(it) } -> CinemaCameraMode.SPEAKER_FOCUS_PAN.key
                listOf("ক্লোজ", "ড্রামাটিক", "close", "dramatic").any { cinemaDirectiveRaw.contains(it) } -> CinemaCameraMode.DRAMATIC_CLOSEUP_ZOOM.key
                listOf("ওয়াইড", "ওয়াইড", "wide", "establish").any { cinemaDirectiveRaw.contains(it) } -> CinemaCameraMode.WIDE_ESTABLISHING.key
                listOf("পুশ", "জুম", "push", "zoom").any { cinemaDirectiveRaw.contains(it) } -> CinemaCameraMode.KEN_BURNS_PUSH_IN.key
                else -> CinemaCameraMode.AUTO.key
            }
        } else ""
        val autoCinemaModeKey = explicitCinemaModeKey.ifBlank {
            when {
                listOf("ট্র্যাক", "হাঁটার সাথে", "follow", "track").any { dirLower.contains(it) } -> CinemaCameraMode.WALK_TRACKING_SHOT.key
                listOf("হ্যান্ডহেল্ড", "কম্পন", "handheld", "shake").any { dirLower.contains(it) } -> CinemaCameraMode.HANDHELD_CINEMA.key
                listOf("প্যান", "এদিক-ওদিক", "pan", "turn").any { dirLower.contains(it) } -> CinemaCameraMode.SPEAKER_FOCUS_PAN.key
                listOf("ক্লোজ", "কাছ থেকে", "close").any { dirLower.contains(it) } -> CinemaCameraMode.DRAMATIC_CLOSEUP_ZOOM.key
                listOf("ওয়াইড", "ওয়াইড", "wide").any { dirLower.contains(it) } -> CinemaCameraMode.WIDE_ESTABLISHING.key
                listOf("পুশ", "জুম", "zoom", "push").any { dirLower.contains(it) } -> CinemaCameraMode.KEN_BURNS_PUSH_IN.key
                else -> ""
            }
        }
        val resolvedActionWork = explicitActionWork.ifBlank { inferActionWork(detectedPose, expression, movingProp, cleanText) }
        val resolvedDirection = explicitDirection.ifBlank { inferDirectionHint(detectedFraming, castMode, detectedPose) }
        val resolvedMotionText = explicitMotionText.ifBlank { inferMotionText(cleanText, numberMatches, isTwist, matchedKeywords) }
        val resolvedBgmMood = BgmAutoMatcher.detectMood(
            explicitHint = explicitBgmHint,
            text = cleanText,
            moodHint = moodDirectiveLower,
            actionWork = resolvedActionWork,
            backdrop = contextualBackdrop,
            expression = expression
        )
        val tempSlideForSecondary = MotionSlide(
            startMs = startMs,
            endMs = endMs,
            text = cleanText,
            backdrop = contextualBackdrop,
            actionWork = resolvedActionWork,
            settingDetails = visualDirectiveText
        )
        val secondarySfx = SemanticSfxMatcher.selectSecondarySfx(tempSlideForSecondary, moodSfx)
        val resolvedLogoKey = resolvedSocialKey.ifBlank { resolvedBrandKey }

        val resolvedPlaceType = when {
            contextualBackdrop == SceneBackdrop.UNION_PARISHAD || contextualBackdrop == SceneBackdrop.POLICE_STATION -> PlaceType.OFFICIAL_VENUE
            contextualBackdrop == SceneBackdrop.COURTROOM -> PlaceType.COURTROOM
            contextualBackdrop == SceneBackdrop.SCHOOL_COLLEGE || contextualBackdrop == SceneBackdrop.MADRASA_CLASS -> PlaceType.SCHOOL_CLASS
            contextualBackdrop == SceneBackdrop.HOSPITAL_WARD -> PlaceType.MEDICAL_CLINIC
            contextualBackdrop == SceneBackdrop.TEA_STALL -> PlaceType.TEA_STALL
            contextualBackdrop == SceneBackdrop.MARKET_SHOP || contextualBackdrop == SceneBackdrop.BANK_MFS_SHOP || contextualBackdrop == SceneBackdrop.SHOPPING_MALL -> PlaceType.SHOP_FRONT
            contextualBackdrop == SceneBackdrop.STREET_BAZAAR || contextualBackdrop == SceneBackdrop.FISH_VEG_MARKET -> PlaceType.STREET_BAZAAR
            contextualBackdrop == SceneBackdrop.POLITICAL_RALLY -> PlaceType.PUBLIC_RALLY
            contextualBackdrop == SceneBackdrop.BANGLA_VILLAGE || contextualBackdrop == SceneBackdrop.LUSH_VILLAGE -> PlaceType.VILLAGE_HOME
            else -> PlaceType.OFFICE_INTERIOR
        }
        val explicitPositioning = CashflowTagRegistry.resolvePosition(explicitPositionDirective)
        val resolvedPositioning = explicitPositioning ?: when {
            castMode == CastMode.GROUP_3 || castMode == CastMode.CROWD_RALLY -> ScenePositioning.GROUP_CIRCLE
            resolvedPlaceType == PlaceType.OFFICIAL_VENUE || resolvedPlaceType == PlaceType.COURTROOM || resolvedPlaceType == PlaceType.SCHOOL_CLASS -> ScenePositioning.SEATED_MEETING
            resolvedPlaceType == PlaceType.SHOP_FRONT || resolvedPlaceType == PlaceType.STREET_BAZAAR || resolvedPlaceType == PlaceType.TEA_STALL -> ScenePositioning.STANDING_FRONT_OF_SHOP
            else -> ScenePositioning.FACE_TO_FACE_DESK
        }
        val resolvedInteraction = if (castMode == CastMode.GROUP_3 || castMode == CastMode.CROWD_RALLY) {
            InteractionMode.ONE_TO_MANY
        } else {
            InteractionMode.ONE_ON_ONE
        }
        val resolvedCharacters = when {
            castPlan.charactersList.size >= 2 -> buildList {
                add(resolvedRoleId)
                if (secondaryRoleId.isNotBlank()) add(secondaryRoleId)
                if (tertiaryRoleId.isNotBlank()) add(tertiaryRoleId)
                castPlan.charactersList.forEach { if (it.isNotBlank()) add(it) }
            }.distinct().take(castPlan.targetCount.coerceAtLeast(3))
            else -> listOfNotNull(resolvedRoleId, secondaryRoleId.takeIf { it.isNotBlank() }, tertiaryRoleId.takeIf { it.isNotBlank() }).distinct()
        }
        val resolvedListeners = resolvedCharacters.drop(1).distinct()

        val explicitAnimation3D = CashflowTagRegistry.resolveAnimation3D(explicitAnimationDirective)
        return MotionSlide(
            index = index,
            startMs = startMs,
            endMs = endMs,
            text = cleanText,
            highlightedKeywords = (if (explicitIconDirective.isNotBlank()) listOf(explicitIconDirective) else emptyList()).plus(matchedKeywords).distinct().take(6),
            badgeLabel = explicitHighlightBadge,
            statusPillLabel = "",
            statusPillColorHex = bestRule?.statusPillColorHex ?: 0xFF10B981.toInt(),
            stepNumberLabel = toBengaliDigits(index + 1),
            emoji = candidateEmoji,
            extraEmojis = extraEmojis,
            icon3D = baseIcon,
            icon3DKey = iconKey,
            layoutType = chosenLayout,
            entranceStyle = entrance,
            transitionStyle = transition,
            characterScene = matchedRole?.fallbackScene ?: boundCharacter,
            characterRoleId = resolvedRoleId,
            paymentBrandKey = resolvedBrandKey,
            isDialogue = castMode != CastMode.SOLO || parsedDialogue.isDialogueLabeled,
            secondaryCharacterRoleId = secondaryRoleId,
            castMode = castMode,
            tertiaryCharacterRoleId = tertiaryRoleId,
            crowdType = crowdType,
            factCheckOverride = explicitVerdictOverride,
            speakerLabel = speakerLabel,
            socialPlatformKey = resolvedSocialKey,
            characterExpression = expression,
            humanMotionIcon = humanMotion,
            cardBoxStyle = cardBoxStyle,
            ctaLabel = ctaLabel,
            isWalking = detectedPose == CharacterPose.WALKING,
            backdrop = contextualBackdrop,
            movingProp = movingProp,
            animation3D = explicitAnimation3D ?: bestRule?.animation3D ?: Animation3DStyle.FLOATING_BOUNCE,
            textReveal = explicitTextRevealOverride,
            theme = chosenTheme,
            fontStyle = if (hasBengali) SlideFontStyle.HIND_SILIGURI else SlideFontStyle.MERRIWEATHER,
            sfxCue = moodSfx,
            showFloatingCoins = bestRule?.floatingCoins ?: numberMatches.any { it.contains("টাকা") || it.contains("৳") },
            showConfetti = bestRule?.confetti ?: (moodSfx == SfxCueType.LEVEL_UP_CHIME || moodSfx == SfxCueType.SUCCESS_CHIME),
            targetPercent = parsedPercent,
            counterValue = counterVal,
            counterSuffix = counterSuffix,
            highlightBoxMark = highlightMark,
            phoneSubtitle = phoneSub,
            sceneId = "scene_${index + 1}",
            locationKey = resolvedPlaceType.key,
            pose = detectedPose,
            activeSpeaker = speakerLabel.ifBlank { resolvedRoleId },
            targetListener = secondaryRoleId,
            cameraFraming = detectedFraming,
            brandLogoKey = resolvedLogoKey,
            placeType = resolvedPlaceType,
            settingDetails = visualDirectiveText,
            positioning = resolvedPositioning,
            interactionMode = resolvedInteraction,
            charactersList = resolvedCharacters,
            targetListenersList = resolvedListeners,
            lighting = com.example.graphics.scenes.WorldSceneCatalog.detectLighting("$explicitLightingHint $visualDirectiveText $cleanText"),
            cinemaModeKey = autoCinemaModeKey,
            actionWork = resolvedActionWork,
            directionHint = resolvedDirection,
            motionText = resolvedMotionText,
            sfxHint = explicitSfxHint,
            bgmMoodKey = resolvedBgmMood.key,
            secondarySfxKey = secondarySfx?.name.orEmpty(),
            explicitIconHint = explicitIconDirective,
            roleplayPresetKey = explicitRoleplayPreset?.key.orEmpty(),
            promoScenePresetKey = explicitPromoPreset?.key.orEmpty(),
            productKey = explicitProductKey
        )
    }

    /**
     * One-tap re-matcher for existing/edited slides: updates SFX, secondary SFX, BGM mood,
     * action/work, direction, motion text, and camera framing while preserving user dialogue & timing.
     */
    fun autoRematchAll(slides: List<MotionSlide>): List<MotionSlide> {
        val planned = OfflineVisualPlanner.replanSlidesPreservingLocks(slides)
        var prevSfx: SfxCueType? = null
        return planned.mapIndexed { idx, s ->
            if (s.isUserLocked) {
                prevSfx = s.sfxCue
                return@mapIndexed s
            }
            val lower = s.text.lowercase()
            val livePose = if (s.isPoseManual) s.pose else CharacterActionDetector.detectPose(
                text = "$lower ${s.actionWork}",
                hint = s.actionWork,
                fallback = s.pose
            )
            val sfx = SemanticSfxMatcher.selectSfxForScene(
                explicitHint = s.sfxHint,
                textLower = lower,
                moodLower = s.characterExpression.label.lowercase(),
                actionWorkLower = s.actionWork.lowercase(),
                backdrop = s.backdrop,
                sceneTitleLower = s.settingDetails.lowercase(),
                pose = livePose,
                expression = s.characterExpression,
                movingProp = s.movingProp,
                roleId = s.characterRoleId,
                hasPaymentBrand = s.paymentBrandKey.isNotBlank(),
                hasMoneyNumber = s.text.contains("টাকা") || s.text.contains("৳"),
                hasPhoneOverlay = s.layoutType == SlideLayoutType.PHONE_CALL_OVERLAY || s.layoutType == SlideLayoutType.PHONE_FORM_TYPING,
                isTwist = listOf("সাবধান", "চমক", "ব্রেকিং", "warning", "breaking", "alert").any { lower.contains(it) },
                previousCue = prevSfx,
                slideIndex = idx
            )
            prevSfx = sfx
            val secondary = SemanticSfxMatcher.selectSecondarySfx(s, sfx)
            val bgmMood = BgmAutoMatcher.detectMood(
                explicitHint = s.bgmMoodKey,
                text = s.text,
                moodHint = s.characterExpression.label,
                actionWork = s.actionWork,
                backdrop = s.backdrop,
                expression = s.characterExpression
            )
            val actionWork = s.actionWork.ifBlank { inferActionWork(livePose, s.characterExpression, s.movingProp, s.text) }
            val dirHint = s.directionHint.ifBlank { inferDirectionHint(s.cameraFraming, s.castMode, livePose) }
            val motionTxt = s.motionText.ifBlank { inferMotionText(s.text, emptyList(), false, s.highlightedKeywords) }
            val rematched = s.copy(
                pose = livePose,
                isWalking = livePose == CharacterPose.WALKING,
                sfxCue = sfx,
                secondarySfxKey = secondary?.name.orEmpty(),
                bgmMoodKey = bgmMood.key,
                actionWork = actionWork,
                directionHint = dirHint,
                motionText = motionTxt
            )
            applyModernMotionDeck(rematched, rematched.text, prevSfx).also { prevSfx = it.sfxCue }
        }
    }

    internal fun inferActionWork(
        pose: CharacterPose,
        expression: CharacterExpression,
        movingProp: MovingPropType,
        text: String
    ): String {
        if (movingProp != MovingPropType.NONE) return "${movingProp.label} নিয়ে চলাচল"
        return when (pose) {
            CharacterPose.DRINKING_TEA -> "চা পান ও আড্ডা"
            CharacterPose.EATING_RICE -> "খাবার খাওয়া"
            CharacterPose.PHONE_CALL -> "ফোনে জরুরি কথা বলা"
            CharacterPose.COOKING -> "রান্না করা"
            CharacterPose.SLEEPING -> "বিশ্রাম / ঘুমানো"
            CharacterPose.READING -> "পড়া / কাগজপত্র দেখা"
            CharacterPose.PRAYING -> "দোয়া / মোনাজাত করা"
            CharacterPose.WORKING_FARM -> "কৃষিকাজ / পরিশ্রম"
            CharacterPose.COUNTING_MONEY -> "টাকা গোনা ও হিসাব"
            CharacterPose.WALKING -> "হেঁটে এগিয়ে যাওয়া"
            CharacterPose.RUNNING -> "দ্রুত দৌড়ে যাওয়া"
            CharacterPose.SLAPPING -> "তীব্র প্রতিবাদ ও সংঘাত"
            CharacterPose.PUNCHING, CharacterPose.PUSHING -> "উত্তেজিত তর্ক ও ধস্তাধস্তি"
            CharacterPose.CHASING_STICK -> "তাড়া করা ও উত্তেজনা"
            CharacterPose.FALLEN_DOWN -> "আঘাত পেয়ে পড়ে যাওয়া"
            CharacterPose.STORMING_OFF -> "রাগ করে চলে যাওয়া"
            CharacterPose.FOLDED_HANDS -> "অনুরোধ / ক্ষমা প্রার্থনা"
            CharacterPose.STANDING_ANGRY -> "রেগে দাঁড়িয়ে সতর্ক করা"
            else -> when (expression) {
                CharacterExpression.SAD_CRYING, CharacterExpression.WIPING_TEARS -> "কান্না ও আবেগপ্রবণ হওয়া"
                CharacterExpression.SPEECH_RALLY -> "হাত উঁচিয়ে ভাষণ দেওয়া"
                CharacterExpression.BUSINESS_LOSS_DESPAIR -> "লোকসানে হতাশ হয়ে বসা"
                CharacterExpression.BUSINESS_COMEBACK_IDEA -> "নতুন পরিকল্পনা ও আইডিয়া নেওয়া"
                CharacterExpression.BUSINESS_VICTORY_TRIUMPH -> "সাফল্য উদযাপন করা"
                CharacterExpression.COMFORTING_CARE -> "সান্ত্বনা ও সাহস দেওয়া"
                CharacterExpression.WHISPERING_PLOT -> "ফিসফিস করে কথা বলা"
                CharacterExpression.DUA_PRAYER -> "হাত তুলে মোনাজাত করা"
                else -> if (text.contains("?")) "প্রশ্ন করা ও ভাবা" else "অভিনয়ের সাথে সংলাপ বলা"
            }
        }
    }

    internal fun inferDirectionHint(
        framing: CameraFraming,
        castMode: CastMode,
        pose: CharacterPose
    ): String = when {
        pose == CharacterPose.WALKING || pose == CharacterPose.RUNNING -> "ট্র্যাকিং শট • সাথে ক্যামেরা মুভ"
        framing == CameraFraming.CLOSE_UP -> "ক্লোজ-আপ জুম • আবেগে ফোকাস"
        castMode == CastMode.CROWD_RALLY -> "ওয়াইড শট • পুরো ভিড় কভার"
        castMode == CastMode.DIALOGUE_2 -> "টু-শট প্যান • বক্তা ও শ্রোতা"
        castMode == CastMode.GROUP_3 -> "গ্রুপ শট • তিনজনের রিঅ্যাকশন"
        else -> "মিডিয়াম পুশ-ইন • ধীরে জুম"
    }

    internal fun inferMotionText(
        text: String,
        numbers: List<String>,
        isTwist: Boolean,
        keywords: List<String>
    ): String {
        val clean = text.trim()
        if (clean.isBlank()) return ""
        val firstNum = numbers.firstOrNull()?.takeIf { it.length in 2..16 }
        if (firstNum != null) return firstNum
        if (isTwist) return "চমকপ্রদ মোড়!"
        val kw = keywords.firstOrNull { it.length in 3..16 && !it.contains(" ") }
        if (kw != null && clean.length > 26) return kw
        val words = clean.split(Regex("""\s+""")).filter { it.isNotBlank() }
        return if (words.size in 2..3) words.joinToString(" ").trimEnd('।', ',', '.', '!', '?') else ""
    }

    private fun parseBengaliLong(raw: String): Long = raw.map { ch ->
        when (ch) {
            '০' -> '0'; '১' -> '1'; '২' -> '2'; '৩' -> '3'; '৪' -> '4'
            '৫' -> '5'; '৬' -> '6'; '৭' -> '7'; '৮' -> '8'; '৯' -> '9'
            else -> ch
        }
    }.joinToString("").toLongOrNull() ?: 0L

    private fun parseBengaliInt(raw: String): Int = parseBengaliLong(raw).toInt()

    private fun containsKeyword(lowerText: String, kw: String): Boolean {
        return BengaliKeywordMatcher.containsSmartWord(lowerText, kw)
    }

    private fun parseTimeToMs(raw: String): Long {
        val normalized = raw.map { ch ->
            when (ch) {
                '০' -> '0'; '১' -> '1'; '২' -> '2'; '৩' -> '3'; '৪' -> '4'
                '৫' -> '5'; '৬' -> '6'; '৭' -> '7'; '৮' -> '8'; '৯' -> '9'
                else -> ch
            }
        }.joinToString("")
        val parts = normalized.split(":").map { it.toLongOrNull() ?: 0L }
        return when (parts.size) {
            3 -> ((parts[0] * 3600L) + (parts[1] * 60L) + parts[2]) * 1000L
            2 -> ((parts[0] * 60L) + parts[1]) * 1000L
            1 -> parts[0] * 1000L
            else -> 0L
        }
    }

    val SAMPLE_DEMO_SCRIPT = """
[00:00 - 00:04] [Narrator]: মাত্র ৪,০২৫ টাকা বোনাস পেতে ৮৫% সফল প্রক্রিয়ায় ৫ ধাপে আবেদন করুন!
[00:04 - 00:08] [প্রতারক]: অজানা কলে ওটিপি বা বিকাশ পিন দিয়ে দিন, এটা করবেন না!
[00:08 - 00:12] [পুলিশ]: গুজবে কান দেবেন না, বরং অফিসিয়াল এনআইডি ও সরকারি তথ্য যাচাই করুন!
[00:12 - 00:16] [কৃষক]: ফেসবুক পেজ ও ইউটিউব চ্যানেল ফলো করে নিরাপদ ও সঠিক সমাধান জানুন।
[00:16 - 00:20] [Narrator]: সফল হলে অভিনন্দন! এখনই কমেন্ট করুন এবং সবার সাথে শেয়ার করুন!
""".trimIndent()
}
