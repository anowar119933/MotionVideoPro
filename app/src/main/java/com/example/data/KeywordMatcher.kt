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
                "স্বাস্থ্য", "ডাক্তার", "হাসপাতাল", "ওষুধ", "রোগ", "চিকিৎসা", "টিকা", "মা", "দাদি", "বয়স্ক",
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
        """\[\s*(দৃশ্য|ব্যাকগ্রাউন্ড|স্থান|জায়গা|জায়গা|যানবাহন|গাড়ি|গাড়ি|scene|bg|background|location|place|vehicle|ভাব|মুড|অভিনয়|অভিনয়|একশন|অ্যাকশন|কাস্ট|চরিত্র|কার\s*সাথে|সংখ্যা|mood|emotion|action|acting|cast|with|count|কাজ|কাজের\s*ধরন|অ্যাক্টিভিটি|work|activity|task|ডিরেকশন|ক্যামেরা|অবস্থান|নির্দেশনা|direction|camera|blocking|মোশন\s*টেক্সট|মোশন|টেক্সট|ক্যাপশন|motion\s*text|motion|text|caption|সাউন্ড\s*ইফেক্ট|সাউন্ড|ইফেক্ট|sfx|sound|মিউজিক|আবহ|বিজিএম|music|bgm|থিম|প্রিসেট|theme|preset|তীর|কানেক্টর|লাইন|arrow|connector|timeline|অ্যানিমেশন|টাইপিং|anim|typing|মর্ফ|morph|পিল|ব্যাজ|pill|badge|নাম|কাটুন|রোল|name|cartoon|সোয়াপ|সোয়াপ|swap|স্ট্রাইক|strike|সার্কেল|circle|উইজেট|কার্ড|ডায়াগ্রাম|ডায়াগ্রাম|widget|card|diagram|সাবহেডার|সাবটাইটেল|subheader|হাইলাইট|highlight|স্ট্যাম্প|stamp)\s*[:：\-–—]\s*([^\[\]]+?)\s*\]""",
        RegexOption.IGNORE_CASE
    )

    fun parseScript(rawScript: String): List<MotionSlide> {
        SceneEntry.tryParseJsonScript(rawScript)?.let { entries ->
            return entries.mapIndexed { idx, entry ->
                entry.toMotionSlide(idx)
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
        var cursorMs = 0L

        lines.forEach { line ->
            val rangeMatch = rangeRegex.find(line)
            val singleMatch = if (rangeMatch == null) singleTsRegex.find(line) else null

            val (startMs, endMs, text) = when {
                rangeMatch != null -> {
                    val s = parseTimeToMs(rangeMatch.groupValues[1])
                    val e = parseTimeToMs(rangeMatch.groupValues[2])
                    val safeEnd = if (e > s) e else s + 4000L
                    Triple(s, safeEnd, rangeMatch.groupValues[3].trim())
                }
                singleMatch != null -> {
                    val s = parseTimeToMs(singleMatch.groupValues[1])
                    Triple(s, s + 4000L, singleMatch.groupValues[2].trim())
                }
                else -> {
                    val s = cursorMs
                    val e = s + 4000L
                    Triple(s, e, line)
                }
            }

            if (text.isNotEmpty()) {
                cursorMs = endMs
                val rawSlide = buildAutoSlide(result.size, startMs, endMs, text, usedEmojis, usedIconKeys, previousSfxCue, previousBackdrop)
                // Story Scene Continuity: if this slide has no explicit scene keyword/directive,
                // seamlessly carry forward the active story scene so dialogue never snaps back to Tech Studio!
                val combinedSceneText = if (rawSlide.settingDetails.isNotBlank()) {
                    "${rawSlide.settingDetails} ${rawSlide.text}"
                } else {
                    rawSlide.text
                }
                val detectedScene = WorldSceneCatalog.detectScene(combinedSceneText)
                val slideWithScene = when {
                    detectedScene != null -> {
                        lastStoryScene = detectedScene
                        rawSlide
                    }
                    lastStoryScene != null && !PipeScriptParser.isSunburstExplainerSlide(rawSlide.text, rawSlide.settingDetails) -> {
                        val inherited = if (rawSlide.settingDetails.isBlank()) {
                            lastStoryScene!!.titleBn
                        } else {
                            "${rawSlide.settingDetails} • ${lastStoryScene!!.titleBn}"
                        }
                        rawSlide.copy(settingDetails = inherited)
                    }
                    else -> rawSlide
                }
                // Keep real human protagonist continuity for dramatic stories (never snap back to Narrator!)
                val slide = if (slideWithScene.characterRoleId == "narrator" &&
                    (PipeScriptParser.isDramaticStoryLine(slideWithScene.text, slideWithScene.speakerLabel) || lastProtagonistRoleId != null)
                ) {
                    val safeRoleId = lastProtagonistRoleId ?: "elder_son"
                    val safeSpec = FullBodyCharacterRig.findById(safeRoleId)
                    slideWithScene.copy(
                        characterRoleId = safeSpec.id,
                        characterScene = safeSpec.fallbackScene
                    )
                } else {
                    if (slideWithScene.characterRoleId != "narrator") {
                        lastProtagonistRoleId = slideWithScene.characterRoleId
                    }
                    slideWithScene
                }
                usedEmojis.add(slide.emoji)
                usedIconKeys.add(slide.icon3DKey)
                previousSfxCue = slide.sfxCue
                previousBackdrop = slide.backdrop
                result.add(slide)
            }
        }

        for (i in 0 until result.size - 1) {
            if (result[i + 1].startMs > result[i].startMs && result[i].endMs == result[i].startMs + 4000L) {
                val gap = result[i + 1].startMs - result[i].startMs
                if (gap in 1500L..12000L) {
                    result[i] = result[i].copy(endMs = result[i + 1].startMs)
                }
            }
        }

        return result
    }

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
        var explicitThemeHint = ""
        var explicitArrowHint = ""
        var explicitAnimHint = ""
        var explicitMorphHint = ""
        var explicitPillHint = ""
        var explicitCartoonName = ""
        var explicitSwapTarget = ""
        var explicitStrike = false
        var explicitCircle = false
        var explicitWidgetHint = ""
        var explicitSubHeader = ""
        var explicitHighlightWord = ""
        var explicitStampLabel = ""
        visualDirectiveTagRegex.findAll(parsedDialogue.dialogueText).forEach { match ->
            val key = match.groupValues[1].trim().lowercase().replace(Regex("""\s+"""), " ")
            val value = match.groupValues[2].trim()
            if (value.isNotEmpty()) {
                when {
                    key in setOf("থিম", "প্রিসেট", "theme", "preset") ->
                        explicitThemeHint = value.lowercase()
                    key in setOf("উইজেট", "কার্ড", "ডায়াগ্রাম", "ডায়াগ্রাম", "widget", "card", "diagram") ->
                        explicitWidgetHint = value.lowercase()
                    key in setOf("সাবহেডার", "সাবটাইটেল", "subheader") ->
                        explicitSubHeader = value
                    key in setOf("হাইলাইট", "highlight") ->
                        explicitHighlightWord = value
                    key in setOf("স্ট্যাম্প", "stamp") ->
                        explicitStampLabel = value
                    key in setOf("তীর", "কানেক্টর", "লাইন", "arrow", "connector", "timeline") ->
                        explicitArrowHint = value.lowercase()
                    key in setOf("অ্যানিমেশন", "টাইপিং", "anim", "typing") ->
                        explicitAnimHint = value.lowercase()
                    key in setOf("মর্ফ", "morph") ->
                        explicitMorphHint = value.lowercase()
                    key in setOf("পিল", "ব্যাজ", "pill", "badge") ->
                        explicitPillHint = value
                    key in setOf("নাম", "কাটুন", "রোল", "name", "cartoon") ->
                        explicitCartoonName = value
                    key in setOf("সোয়াপ", "সোয়াপ", "swap") ->
                        explicitSwapTarget = value
                    key in setOf("স্ট্রাইক", "strike") ->
                        explicitStrike = value.lowercase() in setOf("yes", "true", "on", "হ্যাঁ", "1")
                    key in setOf("সার্কেল", "circle") ->
                        explicitCircle = value.lowercase() in setOf("yes", "true", "on", "হ্যাঁ", "1")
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
        val visualDirectiveText = sceneVehicleHints.joinToString(" • ")
        val moodDirectiveLower = moodHints.joinToString(" ").lowercase()
        val castDirectiveLower = castHints.joinToString(" ").lowercase()
        val explicitActionWork = actionWorkHints.joinToString(", ")
        val explicitDirection = directionHints.joinToString(", ")
        val explicitMotionText = motionTextHints.joinToString(" • ").take(42)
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
        val hasScamCall = listOf("কল", "অজানা", "ওটিপি", "পিন", "স্ক্যাম", "প্রতারণা", "call", "unknown", "scam", "otp", "ring").any { containsKeyword(lower, it) }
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

        // Location-Locked Scene Engine (matches WHERE characters are talking; falls back to rotating natural scenery!)
        val naturalPool = NaturalSceneryPainter.NATURAL_ROTATION_POOL
        val preferredBackdrop = when {
            listOf("ভোটকেন্দ্র", "পোলিং", "ব্যালট", "ভোটের লাইন", "polling center", "ballot", "voter queue").any { containsKeyword(lower, it) } -> SceneBackdrop.ELECTION_POLLING_CENTER
            listOf("জনসভা", "মিছিল", "নির্বাচন", "ভোট", "সমাবেশ", "র‍্যালি", "rally", "election", "procession").any { containsKeyword(lower, it) } -> SceneBackdrop.POLITICAL_RALLY
            listOf("হাসপাতাল", "ক্লিনিক", "রোগী", "ওয়ার্ড", "অপারেশন", "hospital", "clinic", "ward").any { containsKeyword(lower, it) } -> SceneBackdrop.HOSPITAL_WARD
            listOf("আদালত", "কোর্ট", "বিচারক", "জজ", "উকিল", "হাইকোর্ট", "court", "judge", "witness").any { containsKeyword(lower, it) } -> SceneBackdrop.COURTROOM
            listOf("থানা", "পুলিশ স্টেশন", "হাজত", "ওসি", "police station", "jail").any { containsKeyword(lower, it) } -> SceneBackdrop.POLICE_STATION
            listOf("ব্যাংক", "বিকাশ এজেন্ট", "নগদ এজেন্ট", "এজেন্ট শপ", "bank", "atm", "agent shop").any { containsKeyword(lower, it) } -> SceneBackdrop.BANK_MFS_SHOP
            listOf("গার্মেন্টস", "কারখানা", "ফ্যাক্টরি", "শ্রমিক", "garments", "factory").any { containsKeyword(lower, it) } -> SceneBackdrop.FACTORY_GARMENTS
            listOf("স্টেডিয়াম", "মাঠ", "ক্রিকেট মাঠ", "ফুটবল মাঠ", "stadium", "cricket field", "football field").any { containsKeyword(lower, it) } -> SceneBackdrop.STADIUM
            listOf("রেলস্টেশন", "স্টেশন", "ট্রেন স্টেশন", "railway station", "platform").any { containsKeyword(lower, it) } -> SceneBackdrop.RAILWAY_STATION
            listOf("বিমানবন্দর", "এয়ারপোর্ট", "ফ্লাইট", "airport", "terminal flight").any { containsKeyword(lower, it) } -> SceneBackdrop.AIRPORT
            listOf("লঞ্চঘাট", "লঞ্চ টার্মিনাল", "ফেরিঘাট", "launch terminal", "ghat").any { containsKeyword(lower, it) } -> SceneBackdrop.LAUNCH_TERMINAL
            listOf("রাজপ্রাসাদ", "জমিদার বাড়ি", "জমিদার", "রাজা", "রানি", "palace", "zamindar", "kingdom").any { containsKeyword(lower, it) } -> SceneBackdrop.ROYAL_PALACE
            listOf("টং দোকান", "চায়ের দোকান", "চায়ের দোকান", "চায়ের টং", "tea stall").any { containsKeyword(lower, it) } -> SceneBackdrop.TEA_STALL
            listOf("মাদ্রাসা", "মাদরাসা", "হুজুরের ক্লাস", "madrasa", "madrasah").any { containsKeyword(lower, it) } -> SceneBackdrop.MADRASA_CLASS
            listOf("শপিং মল", "সুপারশপ", "shopping mall", "mall").any { containsKeyword(lower, it) } -> SceneBackdrop.SHOPPING_MALL
            listOf("কাঁচাবাজার", "মাছের বাজার", "সবজি বাজার", "kacha bazaar", "fish market").any { containsKeyword(lower, it) } -> SceneBackdrop.FISH_VEG_MARKET
            listOf("পুকুর ঘাট", "পুকুরপাড়", "পুকুরপাড়", "পুকুর", "pond ghat", "village pond").any { containsKeyword(lower, it) } -> SceneBackdrop.POND_GHAT
            listOf("বস্তি এলাকা", "বস্তি", "ঝুপড়ি", "ঝুপড়ি", "slum").any { containsKeyword(lower, it) } -> SceneBackdrop.SLUM_AREA
            listOf("বাড়ির ছাদ", "বাড়ির ছাদ", "ছাদে", "rooftop").any { containsKeyword(lower, it) } -> SceneBackdrop.ROOFTOP_TERRACE
            listOf("বাসের ভেতর", "ট্রেনের ভেতর", "চলন্ত বাস", "চলন্ত ট্রেন", "inside bus", "inside train").any { containsKeyword(lower, it) } -> SceneBackdrop.INSIDE_BUS_TRAIN
            listOf("জেলখানা", "হাজতখানা", "কারাগার", "হাজত", "jail", "prison").any { containsKeyword(lower, it) } -> SceneBackdrop.JAIL_PRISON
            listOf("টিভি স্টুডিও", "নিউজ স্টুডিও", "লাইভ নিউজ", "tv studio", "news studio").any { containsKeyword(lower, it) } -> SceneBackdrop.TV_NEWS_STUDIO
            listOf("মন্দির", "গির্জা", "পূজা", "চার্চ", "temple", "church").any { containsKeyword(lower, it) } -> SceneBackdrop.TEMPLE_CHURCH
            listOf("গ্রামীণ মেলা", "বৈশাখী মেলা", "নাগরদোলা", "মেলা", "village fair", "mela").any { containsKeyword(lower, it) } -> SceneBackdrop.VILLAGE_FAIR_MELA
            listOf("বিয়ের বাড়ি", "বিয়ের বাড়ি", "কমিউনিটি সেন্টার", "বিয়ের স্টেজ", "wedding hall").any { containsKeyword(lower, it) } -> SceneBackdrop.WEDDING_HALL
            listOf("মসজিদ", "নামাজ", "ঈদ", "রমজান", "mosque", "prayer").any { containsKeyword(lower, it) } -> SceneBackdrop.MOSQUE_GROUNDS
            listOf("বৃষ্টি", "বর্ষা", "rain", "monsoon").any { containsKeyword(lower, it) } -> SceneBackdrop.MONSOON_RAIN
            listOf("রাত", "তারা", "জোনাকি", "night", "star", "firefly").any { containsKeyword(lower, it) } -> SceneBackdrop.STARRY_NIGHT_FIREFLIES
            listOf("সমুদ্র", "সাগর", "সৈকত", "beach", "sea", "ocean").any { containsKeyword(lower, it) } -> SceneBackdrop.SEA_BEACH
            listOf("ঝরনা", "পাহাড়", "পাহাড়", "কুয়াশা", "waterfall", "hill", "mist").any { containsKeyword(lower, it) } -> SceneBackdrop.MISTY_HILLS_WATERFALL
            listOf("সূর্যাস্ত", "সন্ধ্যা", "sunset", "evening").any { containsKeyword(lower, it) } -> SceneBackdrop.SUNSET_HORIZON
            listOf("ফুল", "বাগান", "flower", "garden").any { containsKeyword(lower, it) } -> SceneBackdrop.FLOWER_GARDEN
            listOf("ধান", "ফসল", "ক্ষেত", "paddy", "harvest").any { containsKeyword(lower, it) } -> SceneBackdrop.GOLDEN_PADDY_FIELD
            listOf("নদী", "নৌকা", "river", "boat", "padma", "পদ্মা").any { containsKeyword(lower, it) } -> SceneBackdrop.RIVER_SAILBOAT
            listOf("বাজার", "দোকান", "শপ", "রেস্টুরেন্ট", "market", "shop").any { containsKeyword(lower, it) } -> SceneBackdrop.MARKET_SHOP
            listOf("মেট্রো", "ফ্লাইওভার", "হাইওয়ে", "হাইওয়ে", "ব্রিজ", "রেললাইন", "bridge", "highway", "flyover", "metro").any { containsKeyword(lower, it) } -> SceneBackdrop.HIGHWAY_BRIDGE
            listOf("ইউনিয়ন", "পরিষদ", "চেয়ারম্যান", "union parishad", "parishad", "সরকারি অফিস").any { containsKeyword(lower, it) } -> SceneBackdrop.UNION_PARISHAD
            listOf("স্কুল", "কলেজ", "পরীক্ষা", "ছাত্র", "শিক্ষা", "school", "college", "university").any { containsKeyword(lower, it) } -> SceneBackdrop.SCHOOL_COLLEGE
            listOf("গ্রাম", "village").any { containsKeyword(lower, it) } -> SceneBackdrop.LUSH_VILLAGE
            else -> naturalPool[index % naturalPool.size]
        }
        val contextualBackdrop = if (preferredBackdrop == previousBackdrop) {
            naturalPool.firstOrNull { it != previousBackdrop } ?: SceneBackdrop.GOLDEN_PADDY_FIELD
        } else {
            preferredBackdrop
        }

        val isTwist = listOf("সাবধান", "চমক", "ব্রেকিং", "অবশেষে", "জানেন কি", "কিন্তু", "twist", "breaking", "alert", "warning", "shock", "suddenly").any { containsKeyword(lower, it) }
        val transition = when {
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
        val highlightMark = when {
            isContrast -> "GLOW"
            phraseVerdicts.contains(VerdictType.WRONG) || hasScamCall -> "CROSS"
            phraseVerdicts.contains(VerdictType.RIGHT) -> "CHECK"
            isTwist -> "GLOW"
            parsedPercent > 0 -> "HIGHLIGHT"
            else -> ""
        }

        // Mood-matched premium theme palette
        val moodThemes = listOf(
            NewspaperTheme.SKY_CYAN_STUDIO,
            NewspaperTheme.CALM_MINT_STUDIO,
            NewspaperTheme.DEEP_NAVY_STUDIO,
            NewspaperTheme.WARM_GOLDEN_STUDIO,
            NewspaperTheme.CLEAN_OFFWHITE_CANVAS
        )
        val chosenTheme = bestRule?.theme ?: moodThemes[index % moodThemes.size]

        // Match 13-category universal Bengali/English emoji hits (animals, birds, insects, fruits, flowers, moods, flags)
        val universalHits = UniversalAssetCatalog.extractMatchingEmojis(lower, limit = 5)
        // Pick non-repeating emoji preferring universal hit, then bestRule pool, then massive offline dictionary
        val candidateEmoji = universalHits.firstOrNull { it !in usedEmojis }
            ?: bestRule?.emojiPool?.firstOrNull { it !in usedEmojis }
            ?: EmojiIconDatabase.searchEmojis(lower.split(" ").firstOrNull { it.length >= 3 } ?: "", AssetCategory.ALL)
                .firstOrNull { it.emoji !in usedEmojis }?.emoji
            ?: universalHits.firstOrNull()
            ?: bestRule?.emojiPool?.getOrNull(index % bestRule.emojiPool.size)
            ?: EmojiIconDatabase.allEmojis[index % EmojiIconDatabase.allEmojis.size].emoji
        val extraEmojis = (universalHits + EmojiIconDatabase.matchMultipleEmojis(text, candidateEmoji, limit = 3))
            .filter { it != candidateEmoji }
            .distinct()
            .take(5)

        // Pick distinct 3D icon variant from our 600-variant registry
        val baseIcon = bestRule?.icon3D ?: Icon3DType.entries[index % Icon3DType.entries.size]
        val palette = bestRule?.iconPalette ?: "purple"
        val finish = listOf("gloss", "neon", "pro")[index % 3]
        var iconKey = "${baseIcon.name.lowercase()}_${palette}_$finish"
        if (iconKey in usedIconKeys) {
            iconKey = EmojiIconDatabase.allIcons3D
                .firstOrNull { it.baseIcon == baseIcon && it.key !in usedIconKeys }?.key ?: iconKey
        }

        // Intelligent dynamic layout routing — falls back to ABSTRACT_KINETIC when no specific rule matches!
        val chosenLayout = when {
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
            parsedPercent > 0 -> CardBoxStyle.PROGRESS_STAT
            chosenLayout == SlideLayoutType.COMPARISON_CHECKLIST -> CardBoxStyle.SPLIT_COMPARISON
            else -> CardBoxStyle.entries[index % CardBoxStyle.entries.size]
        }

        // Match full-body articulated character role across 13 Bangladeshi & universal categories
        // Prioritize explicit [Speaker Role] from dialogue-structured scripts!
        val speakerHintId = FactCheckEngine.resolveSpeakerRoleHint(speakerLabel)
        val isDramaticLine = PipeScriptParser.isDramaticStoryLine(cleanText, speakerLabel)
        val isNarratorHostMode = !isDramaticLine && PipeScriptParser.isNarratorExplanatoryLine(cleanText, speakerLabel)
        val speakerMatchedRole = when {
            speakerHintId.isNotEmpty() -> FullBodyCharacterRig.findById(speakerHintId)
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

        // Dynamic Cast Scaling: SOLO (1), DIALOGUE_2 (2), GROUP_3 (3), or CROWD_RALLY (10-14+)
        // STRICTLY honors explicit Gemini [কাস্ট: একক / ২ জন / ৩ জন / জনতা] tags FIRST!
        val explicitSolo = listOf("একক", "১ জন", "1 জন", "solo", "1 person").any { castDirectiveLower.contains(it) }
        val explicit2 = listOf("২ জন", "2 জন", "দুইজন", "দুজন", "2 people", "duo").any { castDirectiveLower.contains(it) }
        val explicit3 = listOf("৩ জন", "3 জন", "তিনজন", "3 people", "trio").any { castDirectiveLower.contains(it) }
        val explicitCrowd = listOf("জনতা", "ভিড়", "ভিড়", "মিছিল", "সমাবেশ", "crowd", "rally", "১০", "১২").any { castDirectiveLower.contains(it) }

        val directiveMatchedRoles = if (castDirectiveLower.isNotEmpty()) {
            FullBodyCharacterRig.matchAllRolesFromText(castDirectiveLower)
        } else emptyList()
        val matchedRoles = (directiveMatchedRoles + FullBodyCharacterRig.matchAllRolesFromText(lower)).distinctBy { it.id }

        // Only detect crowd from dialogue when no explicit 1/2/3 cast directive was provided!
        val crowdScanText = if (explicitSolo || explicit2 || explicit3) "" else if (castDirectiveLower.isNotEmpty()) "$castDirectiveLower $lower" else lower
        val crowdType = if (crowdScanText.isEmpty()) "" else when {
            listOf("মিছিল", "ব্যানার", "ফেস্টুন", "হাত উঁচু", "প্রসেশন", "procession", "march").any { containsKeyword(crowdScanText, it) } -> "procession"
            listOf("অফিসিয়াল মিটিং", "অফিসিয়াল মিটিং", "মিটিং", "বৈঠক", "আলোচনা সভা", "কনফারেন্স", "board meeting", "conference").any { containsKeyword(crowdScanText, it) } -> "meeting"
            listOf("সালিশ", "বিচার সালিশ", "গ্রাম্য বিচার", "মাতব্বর", "পারিবারিক বৈঠক", "পারিবারিক সভা", "salish", "arbitration").any { containsKeyword(crowdScanText, it) } -> "salish"
            listOf("জনসভা", "সমাবেশ", "র‍্যালি", "জনতা", "স্লোগান", "ভিড়", "ভিড়", "rally", "crowd").any { containsKeyword(crowdScanText, it) } -> "rally"
            listOf("ভোটকেন্দ্র", "ভোটারদের লাইন", "পোলিং", "ব্যালট", "polling", "voter queue").any { containsKeyword(crowdScanText, it) } -> "polling"
            listOf("কাঁচাবাজার", "মাছের বাজার", "সবজি বাজার", "হাট-বাজার", "bazaar", "market").any { containsKeyword(crowdScanText, it) } -> "bazaar"
            listOf("স্কুল সমাবেশ", "ক্লাসরুম", "মাদ্রাসা ক্লাস", "classroom", "school assembly").any { containsKeyword(crowdScanText, it) } -> "school"
            listOf("জুম্মা", "ঈদগাহ", "জামাত", "eidgah").any { containsKeyword(crowdScanText, it) } -> "mosque"
            else -> ""
        }
        val hasGroup3Cue = listOf("তিনজন", "সবাই মিলে", "ডাক্তার ও নার্স", "courtroom").any { containsKeyword(lower, it) }
        val hasDialogueCue = listOf("বললেন", "জিজ্ঞেস", "উত্তর দিলেন", "সংলাপ", "কথোপকথন", "কথা বল", "সাক্ষাৎকার", "\"", "“", "ask", "reply", "dialogue", "conversation").any { containsKeyword(lower, it) }

        val castMode = when {
            explicitSolo -> CastMode.SOLO
            explicit2 -> CastMode.DIALOGUE_2
            explicit3 -> CastMode.GROUP_3
            explicitCrowd || crowdType.isNotEmpty() -> CastMode.CROWD_RALLY
            directiveMatchedRoles.size >= 3 || matchedRoles.size >= 3 || hasGroup3Cue -> CastMode.GROUP_3
            directiveMatchedRoles.size == 2 -> CastMode.DIALOGUE_2
            parsedDialogue.isDialogueLabeled && speakerLabel.isNotBlank() &&
                !listOf("narrator", "উপস্থাপক", "বর্ণনাকারী").any { speakerLower.contains(it) } -> CastMode.DIALOGUE_2
            matchedRoles.size == 2 || hasDialogueCue -> CastMode.DIALOGUE_2
            else -> CastMode.SOLO
        }

        val genderMatchedRoles = when (scriptGender) {
            ExplicitGender.FEMALE_ONLY -> matchedRoles.filter { it.isFemale }
            ExplicitGender.MALE_ONLY -> matchedRoles.filter { !it.isFemale }
            else -> matchedRoles
        }
        val primaryIsFemale = ScriptGenderGuard.isFemaleRoleId(resolvedRoleId)

        val secondaryRoleId = if (castMode == CastMode.DIALOGUE_2 || castMode == CastMode.GROUP_3) {
            genderMatchedRoles.firstOrNull { it.id != resolvedRoleId }?.id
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

        val tertiaryRoleId = if (castMode == CastMode.GROUP_3) {
            genderMatchedRoles.firstOrNull { it.id != resolvedRoleId && it.id != secondaryRoleId }?.id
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
        val autoCinemaModeKey = when {
            listOf("ট্র্যাক", "হাঁটার সাথে", "follow", "track").any { dirLower.contains(it) } -> CinemaCameraMode.WALK_TRACKING_SHOT.key
            listOf("হ্যান্ডহেল্ড", "কম্পন", "handheld", "shake").any { dirLower.contains(it) } -> CinemaCameraMode.HANDHELD_CINEMA.key
            listOf("প্যান", "এদিক-ওদিক", "pan", "turn").any { dirLower.contains(it) } -> CinemaCameraMode.SPEAKER_FOCUS_PAN.key
            listOf("ক্লোজ", "কাছ থেকে", "close").any { dirLower.contains(it) } -> CinemaCameraMode.DRAMATIC_CLOSEUP_ZOOM.key
            listOf("ওয়াইড", "ওয়াইড", "wide").any { dirLower.contains(it) } -> CinemaCameraMode.WIDE_ESTABLISHING.key
            listOf("পুশ", "জুম", "zoom", "push").any { dirLower.contains(it) } -> CinemaCameraMode.KEN_BURNS_PUSH_IN.key
            else -> ""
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
        val resolvedPositioning = when {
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
        val resolvedCharacters = listOfNotNull(resolvedRoleId, secondaryRoleId.takeIf { it.isNotBlank() }, tertiaryRoleId.takeIf { it.isNotBlank() }).distinct()
        val resolvedListeners = listOfNotNull(secondaryRoleId.takeIf { it.isNotBlank() }, tertiaryRoleId.takeIf { it.isNotBlank() }).distinct()

        // Smart Cartoon & Story Character Name/Callout Recognition
        val charCallout = CharacterKeywordMatcher.matchCharacterCallout(
            text = cleanText,
            speakerHint = speakerLabel,
            explicitNameTag = explicitCartoonName
        )
        val finalRoleId = if ((resolvedRoleId.isBlank() || resolvedRoleId == "narrator") && !charCallout?.roleId.isNullOrBlank()) {
            charCallout!!.roleId
        } else {
            resolvedRoleId
        }
        val resolvedVisualPreset = when {
            listOf("editorial", "terracotta", "টেরাকোটা", "এডিটোরিয়াল", "এডিটোরিয়াল", "কোরাল", "এসপ্রেসো").any { explicitThemeHint.contains(it) } ->
                VisualPresetTheme.EDITORIAL_TERRACOTTA_DARK
            listOf("saas", "glass", "গ্লাস", "পার্পল", "purple").any { explicitThemeHint.contains(it) } ->
                VisualPresetTheme.SAAS_GLASSMORPHISM
            listOf("cartoon", "2d", "cream", "ক্রিম", "বেজ", "explainer").any { explicitThemeHint.contains(it) } ->
                VisualPresetTheme.CARTOON_EXPLAINER_2D
            listOf("gold", "dark", "সোনালি", "টেক গোল্ড").any { explicitThemeHint.contains(it) } ->
                VisualPresetTheme.DARK_TECH_GOLD
            listOf("whiteboard", "sketch", "হোয়াইটবোর্ড", "হোয়াইটবোর্ড", "স্কেচ", "ড্র").any { explicitThemeHint.contains(it) } ->
                VisualPresetTheme.WHITEBOARD_HAND_DRAW
            else -> VisualPresetTheme.LEGACY_AUTO
        }
        val explicitWidgetParsed = when {
            listOf("vs", "scale", "তুলনা", "দাঁড়িপাল্লা", "পার্থক্য").any { explicitWidgetHint.contains(it) } -> EditorialWidgetType.VS_BALANCE_SCALE
            listOf("stack", "তালিকা", "কার্ড").any { explicitWidgetHint.contains(it) } -> EditorialWidgetType.STAGGERED_STACK
            listOf("orbit", "stair", "সিঁড়ি", "অরবিট", "চক্র").any { explicitWidgetHint.contains(it) } -> EditorialWidgetType.STAIRCASE_ORBIT
            listOf("habit", "calendar", "timeline", "ক্যালেন্ডার", "অভ্যাস").any { explicitWidgetHint.contains(it) } -> EditorialWidgetType.TIMELINE_CALENDAR_HABIT
            listOf("count", "money", "হিসাব", "সংখ্যা", "টাকা").any { explicitWidgetHint.contains(it) } -> EditorialWidgetType.MONEY_COUNT_UP
            listOf("chat", "terminal", "ai", "কোড", "প্রম্পট").any { explicitWidgetHint.contains(it) } -> EditorialWidgetType.AI_CHAT_TERMINAL
            listOf("polaroid", "photo", "ছবি", "পোলারয়েড", "বাস্তব").any { explicitWidgetHint.contains(it) } -> EditorialWidgetType.TAPED_POLAROID_PHOTO
            listOf("stamp", "ban", "ভুল", "নিষেধ", "মুখস্থ").any { explicitWidgetHint.contains(it) } -> EditorialWidgetType.WARNING_STAMP_BAN
            listOf("equation", "সমীকরণ", "সূত্র", "যোগ").any { explicitWidgetHint.contains(it) } -> EditorialWidgetType.EQUATION_CONNECTOR
            else -> EditorialWidgetType.AUTO
        }
        val resolvedEditorialWidget = EditorialVisualAutoDetector.detectWidgetType(
            text = "$cleanText $visualDirectiveText",
            explicit = explicitWidgetParsed
        )
        val resolvedTextAnimMode = when {
            listOf("type", "টাইপ", "cursor", "কার্সার").any { explicitAnimHint.contains(it) } ->
                CardTextAnimMode.TYPEWRITER_SYNC
            listOf("slot", "swap", "সোয়াপ", "সোয়াপ").any { explicitAnimHint.contains(it) } || explicitSwapTarget.isNotBlank() ->
                CardTextAnimMode.SLOT_MACHINE_SWAP
            else -> CardTextAnimMode.WORD_POP_PILL
        }
        val resolvedConnectorMode = when {
            listOf("loop", "লুপ", "dot", "ডট", "রিটার্ন").any { explicitArrowHint.contains(it) } ->
                ConnectorDiagramMode.LOOP_BACK_GLOW
            listOf("timeline", "টাইমলাইন").any { explicitArrowHint.contains(it) } ->
                ConnectorDiagramMode.HORIZONTAL_TIMELINE
            listOf("arrow", "curve", "তীর", "বাঁকা").any { explicitArrowHint.contains(it) } ->
                ConnectorDiagramMode.CURVED_ARROWS
            listOf("callout", "circle", "গোল", "ফিঙ্গার").any { explicitArrowHint.contains(it) } ->
                ConnectorDiagramMode.CALLOUT_MARKERS
            else -> ConnectorDiagramMode.NONE
        }
        val resolvedMorphMode = when {
            listOf("pill", "পিল").any { explicitMorphHint.contains(it) } -> CardMorphMode.CARD_TO_PILL_MORPH
            listOf("merge", "মার্জ", "সামারি").any { explicitMorphHint.contains(it) } -> CardMorphMode.MERGE_SUMMARY
            listOf("pan", "zoom", "প্যান", "জুম").any { explicitMorphHint.contains(it) } -> CardMorphMode.CAMERA_PAN_ZOOM
            listOf("circle", "host", "গোল হোস্ট").any { explicitMorphHint.contains(it) } -> CardMorphMode.CIRCULAR_HOST_MORPH
            listOf("wipe", "diagonal", "ওয়াইপ", "ওয়াইপ").any { explicitMorphHint.contains(it) } -> CardMorphMode.DIAGONAL_WIPE
            else -> CardMorphMode.STAGGERED_REVEAL
        }
        val resolvedTransition = if (resolvedMorphMode == CardMorphMode.DIAGONAL_WIPE) {
            TransitionStyle.DIAGONAL_WIPE
        } else {
            transition
        }

        return MotionSlide(
            index = index,
            startMs = startMs,
            endMs = endMs,
            text = cleanText,
            highlightedKeywords = matchedKeywords.distinct().take(6),
            badgeLabel = "",
            statusPillLabel = "",
            statusPillColorHex = bestRule?.statusPillColorHex ?: 0xFF10B981.toInt(),
            stepNumberLabel = toBengaliDigits(index + 1),
            emoji = candidateEmoji,
            extraEmojis = extraEmojis,
            icon3D = baseIcon,
            icon3DKey = iconKey,
            layoutType = chosenLayout,
            entranceStyle = entrance,
            transitionStyle = resolvedTransition,
            characterScene = matchedRole?.fallbackScene ?: boundCharacter,
            characterRoleId = finalRoleId,
            paymentBrandKey = resolvedBrandKey,
            isDialogue = castMode != CastMode.SOLO || parsedDialogue.isDialogueLabeled,
            secondaryCharacterRoleId = secondaryRoleId,
            castMode = castMode,
            tertiaryCharacterRoleId = tertiaryRoleId,
            crowdType = crowdType,
            factCheckOverride = FactCheckOverride.AUTO,
            speakerLabel = speakerLabel,
            socialPlatformKey = resolvedSocialKey,
            characterExpression = expression,
            humanMotionIcon = humanMotion,
            cardBoxStyle = cardBoxStyle,
            ctaLabel = ctaLabel,
            isWalking = detectedPose == CharacterPose.WALKING,
            backdrop = contextualBackdrop,
            movingProp = movingProp,
            animation3D = bestRule?.animation3D ?: Animation3DStyle.FLOATING_BOUNCE,
            textReveal = TextRevealStyle.PEN_WRITE,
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
            activeSpeaker = speakerLabel.ifBlank { finalRoleId },
            targetListener = secondaryRoleId,
            cameraFraming = detectedFraming,
            brandLogoKey = resolvedLogoKey,
            placeType = resolvedPlaceType,
            settingDetails = visualDirectiveText,
            positioning = resolvedPositioning,
            interactionMode = resolvedInteraction,
            charactersList = resolvedCharacters,
            targetListenersList = resolvedListeners,
            lighting = com.example.graphics.scenes.WorldSceneCatalog.detectLighting("$visualDirectiveText $cleanText"),
            cinemaModeKey = autoCinemaModeKey,
            actionWork = resolvedActionWork,
            directionHint = resolvedDirection,
            motionText = resolvedMotionText,
            sfxHint = explicitSfxHint,
            bgmMoodKey = resolvedBgmMood.key,
            secondarySfxKey = secondarySfx?.name.orEmpty(),
            visualPreset = resolvedVisualPreset,
            cardTextAnimMode = resolvedTextAnimMode,
            connectorMode = resolvedConnectorMode,
            cardMorphMode = resolvedMorphMode,
            enableStrikethroughEffect = explicitStrike,
            enableCalloutCircle = explicitCircle,
            slotSwapTargetText = explicitSwapTarget,
            pillBadgeText = explicitPillHint,
            cartoonNameTag = charCallout?.matchedCalloutTag ?: explicitCartoonName,
            editorialWidgetType = resolvedEditorialWidget,
            editorialSubHeader = explicitSubHeader,
            editorialHighlightWord = explicitHighlightWord,
            editorialStampLabel = explicitStampLabel
        )
    }

    /**
     * One-tap re-matcher for existing/edited slides: updates SFX, secondary SFX, BGM mood,
     * action/work, direction, motion text, and camera framing while preserving user dialogue & timing.
     */
    fun autoRematchAll(slides: List<MotionSlide>): List<MotionSlide> {
        var prevSfx: SfxCueType? = null
        return slides.mapIndexed { idx, s ->
            val lower = s.text.lowercase()
            val livePose = CharacterActionDetector.detectPose(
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
            s.copy(
                pose = livePose,
                isWalking = livePose == CharacterPose.WALKING,
                sfxCue = sfx,
                secondarySfxKey = secondary?.name.orEmpty(),
                bgmMoodKey = bgmMood.key,
                actionWork = actionWork,
                directionHint = dirHint,
                motionText = motionTxt
            )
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

    /**
     * 1-Click Premium Motion-Graphics Showcase Demo Script:
     * Demonstrates all 4 new visual themes, card typing, slot-machine swap, curved arrows,
     * loop-back glowing dots, horizontal timeline, strikethrough, circle callout, diagonal wipe,
     * circular host morph, whiteboard hand-draw + eraser wipe, and cartoon character name matching.
     */
    val PREMIUM_MOTION_DEMO_SCRIPT = """
[00:00 - 00:05] [রহিম ভাই]: পুরনো নিয়ম বাদ দিয়ে স্মার্ট SaaS অটোমেশনে কাজ দ্বিগুণ করুন! [থিম: saas_glass] [তীর: loop_glow] [অ্যানিমেশন: word_pop] [মর্ফ: host_circle] [পিল: 2X EFFORT] [নাম: রহিম ভাই] [টেক্সট: FORWARD THINKING] [স্ট্রাইক: yes] [সাউন্ড: Fast Air Whoosh] [মিউজিক: নিউজ ও টেক]
[00:05 - 00:10] [মিনা আপু]: এখন চ্যাটজিপিটি স্টাইল প্রম্পট বক্সে অটোমেটিক স্ক্রিপ্ট ও আইডিয়া তৈরি করুন। [থিম: cartoon_2d] [তীর: timeline] [অ্যানিমেশন: typewriter] [মর্ফ: stagger] [নাম: মিনা আপু] [টেক্সট: Prompt Magic] [সাউন্ড: Keyboard Tap] [মিউজিক: ব্যবসায়িক অনুপ্রেরণা]
[00:10 - 00:15] [বস]: আগে ছিল ম্যানুয়াল কাজ, এখন অটো এআই সিস্টেমে সব হচ্ছে! [থিম: dark_gold] [তীর: arrows] [অ্যানিমেশন: slot_swap] [সোয়াপ: Tech A -> Tech B] [মর্ফ: diag_wipe] [নাম: বস ওস্তাদ] [টেক্সট: #01/27 Upgrade] [সার্কেল: yes] [সাউন্ড: Cyber Glitch Tear] [মিউজিক: সাসপেন্স থ্রিলার]
[00:15 - 00:20] [ডাক্তার সাহেব]: হোয়াইটবোর্ডে ধাপে ধাপে রেখা টেনে সহজ ব্যাখ্যা দেখে নিন। [থিম: whiteboard] [তীর: callout] [অ্যানিমেশন: typewriter] [মর্ফ: merge] [নাম: ডাক্তার সাহেব] [পিল: Whiteboard Lesson] [সাউন্ড: Paper Flick] [মিউজিক: ইমোশনাল পিয়ানো]
""".trimIndent()

    /**
     * 5th Reference Video Showcase: "Warm Dark Editorial & Visual Storytelling" (Editorial Terracotta Dark)
     * Automatically matches all 8 visual widgets + cartoon/story character callouts!
     */
    val EDITORIAL_STORY_DEMO_SCRIPT = """
[00:00 - 00:05] [রহিম ভাই]: আগে ছিল অনুমানের কাজ VS এখন ডেটা-চালিত স্মার্ট সিদ্ধান্ত! [থিম: editorial_dark] [উইজেট: vs_scale] [সাবহেডার: তুলনা ও পার্থক্য] [নাম: রহিম ভাই] [সাউন্ড: Whip Pan Swoosh]
[00:05 - 00:10] [মিনা আপু]: সফল হওয়ার ৩ কারণ: প্রথমত ফোকাস, দ্বিতীয়ত প্রতিদিন চর্চা, তৃতীয়ত সঠিক ফিডব্যাক। [থিম: editorial_dark] [উইজেট: stack] [সাবহেডার: মূল ৩টি কারণ] [নাম: মিনা আপু] [সাউন্ড: Bubble Pop]
[00:10 - 00:15] [গোপাল]: ২০২৬ সালে সফল হতে ৭ দিনের নিয়মিত অভ্যাস ও রুটিন ধরে রাখুন। [থিম: editorial_dark] [উইজেট: timeline_habit] [সাবহেডার: সময় ও অভ্যাস] [নাম: গোপাল] [সাউন্ড: Paper Flick]
[00:15 - 00:20] [বস ওস্তাদ]: মাত্র ৫০০০ টাকা বিনিয়োগ করে ৯৫% সফলতায় লাভ দ্বিগুণ করুন! [থিম: editorial_dark] [উইজেট: count_up] [সাবহেডার: লাইভ হিসাব ও লাভ] [নাম: বস ওস্তাদ] [সাউন্ড: Cash Register Ding]
[00:20 - 00:25] [মাস্টারমশাই]: এআই প্রম্পট দিয়ে প্রশ্ন করলেই কোড ও স্ক্রিপ্ট অটো ৫/৫ পাস হয়ে যায়! [থিম: editorial_dark] [উইজেট: chat_terminal] [সাবহেডার: এআই প্রম্পট ল্যাব] [নাম: মাস্টারমশাই] [সাউন্ড: Keyboard Tap]
[00:25 - 00:30] [মোটু]: শুধু মুখস্থ করে পড়বেন না, এই ভুল পদ্ধতি এখনই বন্ধ করুন! [থিম: editorial_dark] [উইজেট: warning_stamp] [স্ট্যাম্প: মুখস্থ!] [সাবহেডার: বড় ভুল ও সতর্কতা] [নাম: মোটু] [সাউন্ড: Error Buzzer]
[00:30 - 00:35] [ডাক্তার সাহেব]: বাস্তব উদাহরণ ও মানুষের কাজের ডকুমেন্টারি দেখলে সব দ্রুত বোঝা যায়। [থিম: editorial_dark] [উইজেট: polaroid] [স্ট্যাম্প: বাস্তব দৃশ্য] [সাবহেডার: ডকুমেন্টারি কেস] [নাম: ডাক্তার সাহেব] [সাউন্ড: Camera Shutter]
[00:35 - 00:40] [বল্টু]: দক্ষতা + নিয়মিত অভ্যাস = নিশ্চিত বড় সাফল্য ও সমাধান! [থিম: editorial_dark] [উইজেট: equation] [সাবহেডার: সমাধানের সূত্র] [নাম: বল্টু] [সাউন্ড: Sparkle Ding]
""".trimIndent()
}
