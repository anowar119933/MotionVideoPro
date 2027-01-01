package com.example.data

import com.example.graphics.BangladeshiPaymentBadges
import com.example.graphics.FullBodyCharacterRig
import com.example.graphics.SocialPlatform
import com.example.graphics.scenes.WorldSceneCatalog
import com.example.graphics.scenes.WorldSceneId

/**
 * High-level emotional mood categories powering synchronized lighting,
 * alert frames, thought bubbles, listener reactions, and SFX cues.
 */
enum class ActingMood {
    SUCCESS,
    SAD_FAILURE,
    WARNING_SCAM,
    DREAM_PLAN,
    NEUTRAL
}

/**
 * Parsed structured pipe-delimited script & shared Auto-Scene Role/Mood helpers.
 *
 * Supported pipe format:
 *   [Time] | [Role/Character] | [Mood/Action] | [Background Scene] | [Visual Icon/Prop] | [Spoken Bengali Text]
 *
 * Examples:
 *   [00:00 - 00:04] | উপস্থাপক | হাসিখুশি ও আত্মবিশ্বাসী | ২০২৭ টিপস সানবার্স্ট | 💵 চার্ট | ২০২৭ সালে অনলাইন ইনকাম বাড়ানোর ৩টি সেরা উপায়।
 *   00:04 - 00:08 | বাবা | রাগান্বিত সতর্ক | গ্রামের বাড়ি ও উঠান | ❌ সতর্কতা | সাবধান! প্রতারক চক্রের ফাঁদে পা দেবেন না।
 */
object PipeScriptParser {

    private val timeRangeRegex = Regex(
        """^\s*\[?\s*([0-9০-৯]{1,2}:[0-9০-৯]{2}(?::[0-9০-৯]{2})?)\s*(?:[-–—]|to)\s*([0-9০-৯]{1,2}:[0-9০-৯]{2}(?::[0-9০-৯]{2})?)\s*\]?\s*$""",
        RegexOption.IGNORE_CASE
    )
    private val singleTimeRegex = Regex(
        """^\s*\[?\s*([0-9০-৯]{1,2}:[0-9০-৯]{2}(?::[0-9০-৯]{2})?)\s*\]?\s*$"""
    )

    private val successKeywords = listOf(
        "সফল", "লাভ", "ডলার", "আনন্দ", "খুশি", "হাসি", "বিজয়", "বিজয়", "অভিনন্দন", "পুরস্কার",
        "আয়", "আয়", "উপার্জন", "বোনাস", "সমৃদ্ধি", "জিতে", "সেরা", "success", "profit",
        "dollar", "happy", "win", "celebrate", "joy", "earn", "growth", "congrats", "bonus"
    )
    private val sadFailureKeywords = listOf(
        "ব্যর্থ", "অলসতা", "অলস", "কষ্ট", "ক্ষতি", "হতাশ", "কান্না", "দুঃখ", "বেকার", "লস",
        "ফেইল", "অসহায়", "অসহায়", "বিপদে", "ক্লান্ত", "ঘুম", "স্ক্রল", "বিছানা", "নষ্ট",
        "fail", "failure", "lazy", "laziness", "sad", "loss", "cry", "depressed", "tired",
        "unemployed", "scrolling", "bed", "pain", "struggle"
    )
    private val warningScamKeywords = listOf(
        "সাবধান", "প্রতারক", "হ্যাক", "রাগ", "সতর্ক", "স্ক্যাম", "প্রতারণা", "জালিয়াতি",
        "জালিয়াতি", "ফাঁদ", "বিপদ", "ওটিপি", "পিন", "ভুয়া", "ভুয়া", "দালাল", "চুরি",
        "গুজব", "হুঁশিয়ার", "হুঁশিয়ার", "warning", "scam", "scammer", "hack", "hacker",
        "angry", "danger", "fraud", "alert", "phishing", "trap", "stop", "beware"
    )
    private val dreamPlanKeywords = listOf(
        "স্বপ্ন", "পরিকল্পনা", "বিদেশ", "ব্যবসা", "ভবিষ্যৎ", "লক্ষ্য", "ইচ্ছা", "ভাবনা",
        "চিন্তা", "উদ্যোক্তা", "টার্গেট", "শুরু করতে", "প্ল্যান", "কল্পনা",
        "dream", "plan", "planning", "abroad", "business", "future", "goal", "vision",
        "think", "thinking", "imagine", "target", "startup"
    )
    private val sunburstExplainerKeywords = listOf(
        "টিপস", "২০২৭", "২০২৬", "বাজেট", "অনলাইন ইনকাম", "আয়ের উপায়", "আয়ের উপায়",
        "ইনকাম", "রেট", "ফি চার্ট", "চার্ট", "শতাংশ", "গাইড", "ফর্মুলা", "সাফল্যের সূত্র",
        "calculation", "profit", "tips", "2027", "2026", "budget", "income",
        "chart", "guide", "stats", "percent", "earning", "strategy", "formula"
    )
    private val dramaticStoryKeywords = listOf(
        "রাত", "মধ্যরাত", "বৃষ্টি", "ঝুম বৃষ্টি", "হাসপাতাল", "অপারেশন", "কিডনি", "বারান্দা",
        "ডাক্তার", "রোগী", "কান্না", "কাঁদছে", "কাঁদ", "বাড়ি", "বাড়ি", "গুলশান", "কোটিপতি",
        "চাচা", "বাবা", "মা", "বউ", "শাশুড়ি", "শাশুড়ি", "দারোয়ান", "দারোয়ান", "গেট", "দরজা",
        "পার্টি", "ড্রয়িং রুম", "ড্রইং রুম", "অপমান", "ধাক্কা", "ছুড়ে", "ছুড়ে", "ভিখারি",
        "অন্ধকার", "গলি", "অচেনা", "রহস্য", "ব্রিফকেস", "আগন্তুক", "পরবর্তী পর্ব", "পরের পর্ব",
        "গল্প", "অভিনয়", "সালিশ", "পা জড়িয়ে", "পা জড়িয়ে", "তাচ্ছিল্য", "আগামীকাল",
        "hospital", "rain", "midnight", "alley", "crying", "mansion", "gate", "briefcase",
        "stranger", "story", "episode", "kidney", "operation"
    )
    private val narratorExplanatoryKeywords = listOf(
        "২০২৭", "২০২৬", "অনলাইন ইনকাম", "ড্রাইভিং লাইসেন্স", "কিভাবে", "কীভাবে", "জানেন কি",
        "টিপস", "পদ্ধতি", "ধাপে", "নিয়ম", "নিয়ম", "উপায়", "উপায়", "হিসাব", "তথ্য",
        "আজকে জানবো", "চলুন জেনে", "মনে রাখবেন", "উল্লেখ্য", "প্রথমত", "দ্বিতীয়ত", "তৃতীয়ত",
        "guide", "tutorial", "tips", "how to", "explain", "2027", "step", "info", "fact"
    )
    private val ruralChickenKeywords = listOf(
        "গ্রাম", "উঠান", "কুঁড়েঘর", "কুড়েঘর", "টিনের ঘর", "টিনের চালা", "গ্রামের বাড়ি",
        "গ্রামের বাড়ি", "ধানের গোলা", "গোলাঘর", "মুরগি", "হাঁস", "খামার", "বাড়ি", "বাড়ি",
        "village", "courtyard", "yard", "tin shed", "rural", "chicken", "farm"
    )

    /**
     * Parses a script if it uses the pipe-delimited 5 or 6 column format:
     *   [Time] | [Role/Character] | [Mood/Action] | [Background Scene] | [Visual Icon/Prop] | [Spoken Bengali Text]
     * Returns null when the script is not pipe-delimited.
     */
    fun tryParsePipeScript(rawScript: String): List<MotionSlide>? {
        val candidateLines = rawScript.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && !it.startsWith("```") }
        if (candidateLines.isEmpty()) return null

        val pipeLines = candidateLines.filter { line ->
            val cols = line.split("|")
            cols.size >= 5 && isTimeColumn(cols.first())
        }
        // Require at least one valid pipe-delimited row (and at least half of non-header lines)
        if (pipeLines.isEmpty()) return null
        val nonHeaderCount = candidateLines.count { !isPipeHeaderLine(it) }
        if (pipeLines.size * 2 < nonHeaderCount) return null

        val result = mutableListOf<MotionSlide>()
        var previousSfx: SfxCueType? = null
        var lastStoryScene: WorldSceneId? = null
        var lastProtagonistRoleId: String? = null
        val explicitEndFlags = mutableListOf<Boolean>()
        var cursorMs = 0L

        candidateLines.forEach { rawLine ->
            if (isPipeHeaderLine(rawLine)) return@forEach
            val cols = rawLine.split("|").map { it.trim().removeSurrounding("[", "]").trim() }
            if (cols.size < 5) return@forEach

            val roleRaw = cols[1]
            val moodRaw = cols[2]
            val bgRaw = cols[3]
            val propRaw = if (cols.size >= 6) cols[4] else ""
            val rawSpokenText = (if (cols.size >= 6) cols.drop(5).joinToString(" | ") else cols[4])
                .trim()
                .ifEmpty { rawLine }
            val styleTags = com.example.graphics.styles.NewStyleKit.extractScriptTags(rawSpokenText)
            val (shopSceneId, afterShopTag) = ShopScenesCatalog.extractShopTag(styleTags.cleanedText)
            val homeTag = HomeScenesCatalog.extractHomeTags(afterShopTag)
            val (actionSceneKey, spokenText) = ActionSceneCatalog.extractActionSceneTag(homeTag.cleanedText)

            val estDur = KeywordMatcher.estimateSpokenDurationMs(spokenText)
            val (startMs, endMs, hasExplicitEnd) = parseTimeRangeOrFallback(cols[0], cursorMs, estDur)
            cursorMs = endMs
            explicitEndFlags.add(hasExplicitEnd)

            val rawSlide = buildPipeSlide(
                index = result.size,
                startMs = startMs,
                endMs = endMs,
                roleRaw = roleRaw,
                moodRaw = moodRaw,
                bgRaw = bgRaw,
                propRaw = propRaw,
                spokenText = spokenText,
                previousSfx = previousSfx
            )
            val detectedScene = WorldSceneCatalog.detectScene("${rawSlide.settingDetails} ${rawSlide.text}")
            val slideWithScene = when {
                detectedScene != null -> {
                    lastStoryScene = detectedScene
                    rawSlide
                }
                lastStoryScene != null && !isSunburstExplainerSlide(rawSlide.text, rawSlide.settingDetails) -> {
                    val inherited = if (rawSlide.settingDetails.isBlank()) {
                        lastStoryScene!!.titleBn
                    } else {
                        "${rawSlide.settingDetails} • ${lastStoryScene!!.titleBn}"
                    }
                    rawSlide.copy(settingDetails = inherited)
                }
                else -> rawSlide
            }
            val slide = if (slideWithScene.characterRoleId == "narrator" &&
                (isDramaticStoryLine(slideWithScene.text, slideWithScene.speakerLabel) || lastProtagonistRoleId != null)
            ) {
                val safeSpec = FullBodyCharacterRig.findById(lastProtagonistRoleId ?: "elder_son")
                slideWithScene.copy(characterRoleId = safeSpec.id, characterScene = safeSpec.fallbackScene)
            } else {
                if (slideWithScene.characterRoleId != "narrator") {
                    lastProtagonistRoleId = slideWithScene.characterRoleId
                }
                slideWithScene
            }
            val combinedHint = "$propRaw $bgRaw $spokenText"
            val prismaMatch = NebulaPrisma2027Catalog.matchLine(combinedHint, slide.settingDetails, slide.explicitIconHint)
            val obsMatch = ObsidianMotionCatalog.matchLine(combinedHint, slide.settingDetails, slide.explicitIconHint)
            val auroraMatch = Aurora2027MotionCatalog.matchLine(combinedHint, slide.settingDetails, slide.explicitIconHint)
            val prismaPriorityScenes = setOf(
                "ai_tools_showcase",
                "cartoon_style_stage",
                "live_writing_canvas",
                "ad_promo_showcase"
            )
            val baseFinalSlide = when {
                prismaMatch?.explicitTriggered == true -> {
                    val p = NebulaPrisma2027Catalog.applyToSlide(slide, combinedHint)
                    p.copy(sfxCue = SemanticSfxMatcher.selectForPrismaScene(p.prismaSceneKey, previousSfx))
                }
                obsMatch?.explicitTriggered == true -> ObsidianMotionCatalog.applyToSlide(slide, combinedHint)
                auroraMatch?.explicitTriggered == true -> Aurora2027MotionCatalog.applyToSlide(slide, combinedHint)
                prismaMatch != null && prismaMatch.sceneKey in prismaPriorityScenes -> {
                    val p = NebulaPrisma2027Catalog.applyToSlide(slide, combinedHint)
                    p.copy(sfxCue = SemanticSfxMatcher.selectForPrismaScene(p.prismaSceneKey, previousSfx))
                }
                obsMatch != null -> ObsidianMotionCatalog.applyToSlide(slide, combinedHint)
                prismaMatch != null -> {
                    val p = NebulaPrisma2027Catalog.applyToSlide(slide, combinedHint)
                    p.copy(sfxCue = SemanticSfxMatcher.selectForPrismaScene(p.prismaSceneKey, previousSfx))
                }
                auroraMatch != null -> Aurora2027MotionCatalog.applyToSlide(slide, combinedHint)
                else -> slide
            }
            val styledSlide = if (styleTags.styleKey.isNotEmpty() || styleTags.titleTag.isNotEmpty()) {
                val (styleSfx, secSfx) = if (styleTags.styleKey.isNotEmpty()) {
                    com.example.graphics.styles.NewStyleKit.pickStyleSfx(styleTags.styleKey, spokenText, result.size)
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
                ShopScenesCatalog.detectStrictMatch(spokenText, combinedHint)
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
                HomeScenesCatalog.detectStrictMatch(spokenText, combinedHint)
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
                ActionSceneCatalog.detectFromText(spokenText, combinedHint)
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
            previousSfx = finalSlide.sfxCue
            result.add(finalSlide)
        }

        // Smoothly close gaps between consecutive slides for non-explicit-end or overlapping rows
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

        return result.ifEmpty { null }
    }

    /**
     * Splits overly long un-timestamped script paragraphs at natural sentence
     * boundaries (~4–10s spoken pacing) while keeping timestamped, tagged, and
     * normal-length sentences untouched.
     */
    fun autoSplitLongPlainLines(lines: List<String>): List<String> {
        val tsPrefix = Regex("""^\s*\[?\s*[0-9০-৯]{1,2}:[0-9০-৯]{2}""")
        val out = mutableListOf<String>()
        for (line in lines) {
            if (tsPrefix.containsMatchIn(line) || line.contains("|")) {
                out.add(line)
                continue
            }
            val words = line.split(Regex("""\s+""")).filter { it.isNotEmpty() }
            if (words.size <= 22) {
                out.add(line)
                continue
            }
            val sentences = line.split(Regex("""(?<=[।!?])\s+"""))
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            val parts = if (sentences.size >= 2) {
                sentences
            } else {
                line.split(Regex("""(?<=[;—,])\s+"""))
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
            }
            if (parts.size >= 2) {
                parts.forEach { sentence ->
                    val sw = sentence.split(Regex("""\s+""")).filter { it.isNotEmpty() }
                    if (sw.size <= 22) {
                        out.add(sentence)
                    } else {
                        sw.chunked(15).forEach { chunk ->
                            out.add(chunk.joinToString(" "))
                        }
                    }
                }
            } else {
                words.chunked(15).forEach { chunk ->
                    out.add(chunk.joinToString(" "))
                }
            }
        }
        return out
    }

    fun detectActingMood(
        text: String,
        moodHint: String = "",
        expression: CharacterExpression? = null
    ): ActingMood {
        val scan = "$moodHint $text".lowercase()
        return when {
            expression == CharacterExpression.ANGRY_WARNING ||
                warningScamKeywords.any { scan.contains(it) } -> ActingMood.WARNING_SCAM
            expression == CharacterExpression.SAD_CRYING ||
                expression == CharacterExpression.WIPING_TEARS ||
                expression == CharacterExpression.SILENT_SUFFERING ||
                expression == CharacterExpression.BUSINESS_LOSS_DESPAIR ||
                sadFailureKeywords.any { scan.contains(it) } -> ActingMood.SAD_FAILURE
            dreamPlanKeywords.any { scan.contains(it) } -> ActingMood.DREAM_PLAN
            expression == CharacterExpression.HAPPY ||
                expression == CharacterExpression.BUSINESS_VICTORY_TRIUMPH ||
                successKeywords.any { scan.contains(it) } -> ActingMood.SUCCESS
            else -> ActingMood.NEUTRAL
        }
    }

    /**
     * Detects specific emotional family-story acting expressions (wiping tears with saree end,
     * heartfelt prayer/Dua, silent suffering/regret, comforting care, secret whispering/plotting).
     */
    fun detectFamilyExpression(text: String, moodHint: String = ""): CharacterExpression? {
        val scan = "$moodHint $text".lowercase()
        return when {
            listOf("আঁচল", "চোখ মোছা", "চোখ মুছ", "অশ্রু মুছ", "কান্না করে", "wiping tears", "wipe tear").any { scan.contains(it) } ->
                CharacterExpression.WIPING_TEARS
            listOf("দোয়া", "দোয়া", "মোনাজাত", "আশীর্বাদ", "জায়নামাজ", "জায়নামাজ", "তসবিহ", "dua", "prayer").any { scan.contains(it) } ->
                CharacterExpression.DUA_PRAYER
            listOf("নীরব কষ্ট", "অনুতাপ", "মাথায় হাত", "মাথায় হাত", "চুপচাপ", "নিঃশব্দ", "regret", "silent suffering").any { scan.contains(it) } ->
                CharacterExpression.SILENT_SUFFERING
            listOf("সান্ত্বনা", "আদর", "জড়িয়ে", "জড়িয়ে", "ওষুধ খাওয়া", "ওষুধ খাওয়া", "মাথায় হাত রেখে", "মাথায় হাত রেখে", "comfort", "hugging").any { scan.contains(it) } ->
                CharacterExpression.COMFORTING_CARE
            listOf("কানাকানি", "ষড়যন্ত্র", "ষড়যন্ত্র", "ফিসফিস", "চুপিচুপি", "whisper", "plot", "plotting").any { scan.contains(it) } ->
                CharacterExpression.WHISPERING_PLOT
            else -> null
        }
    }

    /**
     * Detects the 4-stage business storytelling expressions (Loss/Despair, Comeback/Idea, Victory/Triumph).
     */
    fun detectBusinessExpression(text: String, moodHint: String = ""): CharacterExpression? {
        val scan = "$moodHint $text".lowercase()
        return when {
            listOf("লোকসান", "ব্যবসায় ক্ষতি", "ব্যবসায় ক্ষতি", "বন্ধ দোকান", "দেউলিয়া", "দেউলিয়া", "শাটার বন্ধ", "business loss", "bankrupt").any { scan.contains(it) } ->
                CharacterExpression.BUSINESS_LOSS_DESPAIR
            listOf("ঘুরে দাঁড়ানো", "ঘুরে দাঁড়ানো", "কামব্যাক", "নতুন আইডিয়া", "নতুন আইডিয়া", "আইডিয়া এল", "আইডিয়া এল", "ভুল বিশ্লেষণ", "comeback", "breakthrough idea").any { scan.contains(it) } ->
                CharacterExpression.BUSINESS_COMEBACK_IDEA
            listOf("সফলতা ও বিজয়", "সফলতা ও বিজয়", "জমজমাট ব্যবসা", "বড় লাভ", "বড় লাভ", "ব্যবসায় সফল", "ব্যবসায় সফল", "হাত মিলানো", "business triumph", "grand success").any { scan.contains(it) } ->
                CharacterExpression.BUSINESS_VICTORY_TRIUMPH
            else -> null
        }
    }

    fun isDramaticStoryLine(text: String, speakerLabel: String = ""): Boolean {
        val scan = "$speakerLabel $text".lowercase()
        return dramaticStoryKeywords.any { BengaliKeywordMatcher.containsSmartWord(scan, it) }
    }

    fun isSunburstExplainerSlide(text: String, settingDetails: String = ""): Boolean {
        val scan = "$settingDetails $text".lowercase()
        if (isDramaticStoryLine(text, settingDetails)) return false
        val matchedScene = WorldSceneCatalog.detectScene(scan)
        if (matchedScene != null && matchedScene != WorldSceneId.BUSINESS_FORMULA_EXPLAINER) return false
        return sunburstExplainerKeywords.any { BengaliKeywordMatcher.containsSmartWord(scan, it) }
    }

    fun isNarratorExplanatoryLine(text: String, speakerLabel: String): Boolean {
        val speakerLower = speakerLabel.trim().lowercase()
        if (listOf("narrator", "host", "উপস্থাপক", "বর্ণনাকারী", "ধারাভাষ্যকার", "presenter", "explainer")
                .any { BengaliKeywordMatcher.containsSmartWord(speakerLower, it) }
        ) return true
        if (speakerLower.isNotEmpty()) return false
        if (isDramaticStoryLine(text, speakerLabel)) return false
        val lower = text.lowercase()
        return narratorExplanatoryKeywords.any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
    }

    fun shouldDrawRuralChickens(text: String, settingDetails: String = ""): Boolean {
        val settingScene = if (settingDetails.isNotBlank()) WorldSceneCatalog.detectScene(settingDetails) else null
        val textScene = WorldSceneCatalog.detectScene(text)
        val activeScene = settingScene ?: textScene
        // Never draw chickens on non-rural scenes (studio, office, AI lab, SEO, hospital, city, etc.)
        if (activeScene != null && activeScene.category != com.example.graphics.scenes.SceneCategory.VILLAGE_RURAL) {
            return false
        }
        val scan = "$settingDetails $text".lowercase()
        val hasExplicitBird = listOf("মুরগি", "হাঁস", "chicken", "duck", "poultry", "খামার").any {
            BengaliKeywordMatcher.containsSmartWord(scan, it)
        }
        if (hasExplicitBird) return true
        val ruralYardKeywords = listOf(
            "গ্রাম", "উঠান", "কুঁড়েঘর", "কুড়েঘর", "টিনের ঘর", "টিনের চালা",
            "গ্রামের বাড়ি", "গ্রামের বাড়ি", "ধানের গোলা", "গোলাঘর",
            "village", "courtyard", "tin shed", "rural"
        )
        return ruralYardKeywords.any { BengaliKeywordMatcher.containsSmartWord(scan, it) }
    }

    /**
     * Resolves the goal icon & crisp Bengali label shown inside the white cloud
     * thought-bubble (চিন্তার মেঘ) for DREAM_PLAN slides.
     */
    fun resolveThoughtGoal(text: String, propHint: String = ""): Pair<String, String> {
        val scan = "$propHint $text".lowercase()
        return when {
            listOf("বিদেশ", "ফ্লাইট", "বিমান", "দুবাই", "সৌদি", "মালয়েশিয়া", "মালয়েশিয়া", "abroad", "flight", "visa").any { scan.contains(it) } ->
                "✈️" to "বিদেশ যাত্রা"
            listOf("ডলার", "অনলাইন", "ফ্রিল্যান্স", "ইনকাম", "ল্যাপটপ", "dollar", "online", "freelance", "income").any { scan.contains(it) } ->
                "💵" to "অনলাইন আয়"
            listOf("ব্যবসা", "দোকান", "স্টার্টআপ", "শোরুম", "business", "shop", "startup").any { scan.contains(it) } ->
                "🏪" to "নতুন ব্যবসা"
            listOf("বাড়ি", "বাড়ি", "ফ্ল্যাট", "ডুপ্লেক্স", "house", "home", "flat").any { scan.contains(it) } ->
                "🏠" to "স্বপ্নের বাড়ি"
            listOf("গাড়ি", "গাড়ি", "বাইক", "মোটরসাইকেল", "car", "bike").any { scan.contains(it) } ->
                "🚗" to "নতুন গাড়ি"
            listOf("পড়াশোনা", "পড়াশোনা", "পরীক্ষা", "ডিগ্রি", "বিশ্ববিদ্যালয়", "study", "degree", "exam").any { scan.contains(it) } ->
                "🎓" to "উচ্চশিক্ষা"
            listOf("টাকা", "সফল", "লাভ", "সঞ্চয়", "money", "success", "profit", "saving").any { scan.contains(it) } ->
                "🏆" to "বড় সাফল্য"
            else -> "💡" to "নতুন পরিকল্পনা"
        }
    }

    /**
     * Resolves a role string (pipe column or dialogue speaker) to a FullBodyCharacterRig RoleSpec.
     */
    fun resolveRoleSpec(roleRaw: String, fallbackText: String = ""): FullBodyCharacterRig.RoleSpec {
        val lower = roleRaw.trim().lowercase()
        val cashflowId = CashflowTagRegistry.resolveRoleId(lower)
        val exactId = if (cashflowId.isNotEmpty()) cashflowId else when {
            lower.isEmpty() -> ""
            listOf("উপস্থাপক", "বর্ণনাকারী", "ধারাভাষ্যকার", "narrator", "host", "presenter", "explainer", "creator").any { lower.contains(it) } -> "narrator"
            listOf("বৃদ্ধ বাবা", "অবসরপ্রাপ্ত বাবা", "রুগ্ন বাবা", "অসুস্থ বাবা", "retired father", "elderly father").any { lower.contains(it) } -> "father_retired"
            listOf("শাশুড়ি", "শাশুড়ি", "শ্বাশুড়ি", "mother-in-law", "mother in law").any { lower.contains(it) } -> "mother_in_law"
            listOf("ঝগড়াটে বউমা", "ঝগড়াটে বউমা", "স্বার্থপর বউমা", "খারাপ বউমা", "ঝগড়াটে বউ", "ঝগড়াটে বউ", "quarrelsome bouma", "selfish wife").any { lower.contains(it) } -> "quarrelsome_bouma"
            listOf("লক্ষ্মী বউমা", "ভালো বউমা", "ভালো বউ", "আদর্শ বউমা", "বউমা", "পুত্রবধূ", "caring bouma", "good wife").any { lower.contains(it) } -> "caring_bouma"
            listOf("বড় ছেলে", "বড় ছেলে", "দায়িত্বশীল ছেলে", "দায়িত্বশীল ছেলে", "elder son").any { lower.contains(it) } -> "elder_son"
            listOf("বেকার ছেলে", "সংগ্রামী ছেলে", "ছোট ছেলে", "বেকার যুবক", "struggling son", "unemployed son").any { lower.contains(it) } -> "young_son_struggling"
            listOf("স্বার্থপর ভাই", "অহংকারী ভাই", "বখাটে ভাই", "selfish brother", "arrogant brother").any { lower.contains(it) } -> "selfish_brother"
            listOf("প্রবাসী ছেলে", "বিদেশে ছেলে", "প্রবাসী স্বামী", "প্রবাসী ভাই", "expat son", "probashi").any { lower.contains(it) } -> "expat_son"
            listOf("ছোট বোন", "অবিবাহিত বোন", "young sister", "unmarried sister").any { lower.contains(it) } -> "young_sister"
            listOf("বিবাহিত বোন", "বড় বোন", "বড় বোন", "ননদ", "married sister", "elder sister").any { lower.contains(it) } -> "married_sister"
            listOf("প্রতিবেশী", "পাশের বাড়ি", "পাশের বাড়ি", "আত্মীয়", "আত্মীয়", "কানাকানি", "neighbor", "relative").any { lower.contains(it) } -> "neighbor_gossip"
            listOf("সালিশ", "পারিবারিক সালিশ", "গ্রাম্য সালিশ", "মাতব্বর", "মুরুব্বি", "পঞ্চায়েত", "arbitrator", "salish").any { lower.contains(it) } -> "arbitrator_salish"
            listOf("সংগ্রামী উদ্যোক্তা", "উদ্যোক্তা", "নতুন ব্যবসায়ী", "নতুন ব্যবসায়ী", "startup entrepreneur", "entrepreneur", "founder").any { lower.contains(it) } -> "entrepreneur_startup"
            listOf("সফল ব্যবসায়ী", "সফল ব্যবসায়ী", "মেন্টর", "বিজনেস কোচ", "business mentor", "mentor").any { lower.contains(it) } -> "business_mentor"
            listOf("নিন্দুক", "অবিশ্বাসী", "উপহাস", "সমালোচক", "হিংসুক", "critic", "mocker").any { lower.contains(it) } -> "critic_mocker"
            listOf("ক্রেতা", "গ্রাহক", "খরিদ্দার", "কাস্টমার", "customer", "buyer").any { lower.contains(it) } -> "customer_buyer"
            listOf("ডেলিভারি ম্যান", "ডেলিভারি রাইডার", "কুরিয়ার", "কুরিয়ার", "delivery rider", "delivery man").any { lower.contains(it) } -> "delivery_rider"
            listOf("কর্মচারী", "কারিগর", "সেলসম্যান", "দোকানের কর্মচারী", "staff", "shop assistant").any { lower.contains(it) } -> "staff_worker"
            listOf("ব্যাংক কর্মকর্তা", "মহাজন", "ঋণদাতা", "লোন অফিসার", "সাপ্লায়ার", "সাপ্লায়ার", "bank officer", "lender", "supplier").any { lower.contains(it) } -> "bank_officer_lender"
            listOf("বাবা", "পিতা", "আব্বু", "father", "baba", "dad").any { BengaliKeywordMatcher.containsSmartWord(lower, it) } -> "father"
            listOf("মা", "মায়ের", "মায়ের", "মাকে", "আম্মু", "আম্মা", "মাতা", "mother", "mom", "ma").any { BengaliKeywordMatcher.containsSmartWord(lower, it) } -> "mother"
            listOf("প্রতারক", "হ্যাকার", "স্ক্যামার", "ভিলেন", "চাঁদাবাজ", "scammer", "hacker", "fraud", "villain").any { lower.contains(it) } -> "villain"
            listOf("ইমাম", "হুজুর", "মাওলানা", "মুফতি", "imam", "huzur", "maulana").any { lower.contains(it) } -> "huzur_imam"
            listOf("নেতা", "চেয়ারম্যান", "চেয়ারম্যান", "মন্ত্রী", "এমপি", "রাজনীতিবিদ", "politician", "leader", "chairman").any { lower.contains(it) } -> "politician"
            listOf("দোকানদার", "বিক্রেতা", "দোকানি", "shopkeeper", "vendor", "merchant").any { lower.contains(it) } -> "shopkeeper"
            listOf("টেকনিশিয়ান", "টেকনিশিয়ান", "শ্রমিক", "মেকানিক", "মিস্ত্রি", "ইলেকট্রিশিয়ান", "technician", "worker", "mechanic").any { lower.contains(it) } -> "worker"
            listOf("ভাই", "বন্ধু", "টিটকারি", "mocking", "brother", "friend").any { lower.contains(it) } -> "brother_sister"
            listOf("ছাত্র", "শিক্ষার্থী", "তরুণ", "যুবক", "student", "protagonist", "youth").any { lower.contains(it) } -> "student"
            listOf("ডাক্তার", "চিকিৎসক", "doctor").any { lower.contains(it) } -> "doctor"
            listOf("পুলিশ", "অফিসার", "police").any { lower.contains(it) } -> "police"
            listOf("শিক্ষক", "স্যার", "teacher").any { lower.contains(it) } -> "teacher"
            listOf("কৃষক", "চাষী", "farmer").any { lower.contains(it) } -> "farmer"
            else -> FactCheckEngine.resolveSpeakerRoleHint(roleRaw)
        }
        if (exactId.isNotEmpty()) return FullBodyCharacterRig.findById(exactId)
        return FullBodyCharacterRig.matchRoleFromText("$lower ${fallbackText.lowercase()}")
            ?: FullBodyCharacterRig.findById("narrator")
    }

    /**
     * Maps a WorldSceneId directly to its closest matching SceneBackdrop so backdrop and
     * WorldSceneCatalog never disagree (preventing manualWorldOverride mismatches).
     */
    fun backdropForWorldScene(scene: WorldSceneId): SceneBackdrop = when (scene) {
        WorldSceneId.POND_GHAT -> SceneBackdrop.POND_GHAT
        WorldSceneId.SLUM_AREA -> SceneBackdrop.SLUM_AREA
        WorldSceneId.ROOFTOP_TERRACE -> SceneBackdrop.ROOFTOP_TERRACE
        WorldSceneId.INSIDE_BUS_TRAIN -> SceneBackdrop.INSIDE_BUS_TRAIN
        WorldSceneId.JAIL_PRISON -> SceneBackdrop.JAIL_PRISON
        WorldSceneId.TV_NEWS_STUDIO -> SceneBackdrop.TV_NEWS_STUDIO
        WorldSceneId.TEMPLE_CHURCH -> SceneBackdrop.TEMPLE_CHURCH
        WorldSceneId.VILLAGE_FAIR_MELA -> SceneBackdrop.VILLAGE_FAIR_MELA
        WorldSceneId.WEDDING_COMMUNITY_HALL -> SceneBackdrop.WEDDING_HALL
        WorldSceneId.POLLING_CENTER_SCENE -> SceneBackdrop.ELECTION_POLLING_CENTER
        WorldSceneId.DATA_ANALYTICS_ROOM -> SceneBackdrop.DATA_ANALYTICS_ROOM
        WorldSceneId.FINANCE_STOCK_EXCHANGE -> SceneBackdrop.FINANCE_STOCK_EXCHANGE
        WorldSceneId.MODERN_LIBRARY -> SceneBackdrop.MODERN_LIBRARY
        WorldSceneId.SCIENCE_LAB -> SceneBackdrop.SCIENCE_LAB
        WorldSceneId.PODCAST_RECORDING_STUDIO -> SceneBackdrop.PODCAST_STUDIO
        WorldSceneId.ECOMMERCE_DELIVERY_HUB -> SceneBackdrop.ECOMMERCE_HUB
        WorldSceneId.SPORTS_STADIUM_NIGHT -> SceneBackdrop.STADIUM_NIGHT
        WorldSceneId.SOLAR_GREEN_ENERGY -> SceneBackdrop.SOLAR_ENERGY
        WorldSceneId.CASHFLOW_EMERALD_STUDIO -> SceneBackdrop.CASHFLOW_EMERALD_STUDIO
        WorldSceneId.STARTUP_PITCH_STAGE -> SceneBackdrop.STARTUP_PITCH_STAGE
        WorldSceneId.AI_AUTOMATION_LAB -> SceneBackdrop.AI_AUTOMATION_LAB
        WorldSceneId.SEO_WAR_ROOM -> SceneBackdrop.SEO_WAR_ROOM
        WorldSceneId.MARKETING_AD_AGENCY -> SceneBackdrop.MARKETING_AD_AGENCY
        WorldSceneId.DROPSHIPPING_HUB -> SceneBackdrop.DROPSHIPPING_HUB
        WorldSceneId.FREELANCING_HOME_STUDIO -> SceneBackdrop.FREELANCING_HOME_STUDIO
        WorldSceneId.YOUTUBE_CREATOR_DESK -> SceneBackdrop.YOUTUBE_CREATOR_DESK
        WorldSceneId.POD_PRINT_WORKSHOP -> SceneBackdrop.POD_PRINT_WORKSHOP
        WorldSceneId.MICRO_BUSINESS_CART -> SceneBackdrop.MICRO_BUSINESS_CART
        WorldSceneId.PROFIT_LOSS_ACCOUNTING -> SceneBackdrop.PROFIT_LOSS_ACCOUNTING
        WorldSceneId.SAAS_REMOTE_TEAM -> SceneBackdrop.SAAS_REMOTE_TEAM
        WorldSceneId.HOSPITAL_CLINIC -> SceneBackdrop.HOSPITAL_WARD
        WorldSceneId.POLICE_COURT -> SceneBackdrop.COURTROOM
        WorldSceneId.UNION_UPAZILA_OFFICE -> SceneBackdrop.UNION_PARISHAD
        WorldSceneId.EDUCATIONAL_CAMPUS -> SceneBackdrop.SCHOOL_COLLEGE
        WorldSceneId.MOSQUE_MADRASA -> SceneBackdrop.MOSQUE_GROUNDS
        WorldSceneId.INTERNATIONAL_AIRPORT, WorldSceneId.AIRPORT_LOUNGE -> SceneBackdrop.AIRPORT
        WorldSceneId.FERRY_BOAT_GHAT, WorldSceneId.PASSENGER_LAUNCH_FERRY -> SceneBackdrop.LAUNCH_TERMINAL
        WorldSceneId.BANYAN_TEA_STALL -> SceneBackdrop.TEA_STALL
        WorldSceneId.VEGETABLE_FISH_MARKET -> SceneBackdrop.FISH_VEG_MARKET
        WorldSceneId.MODERN_SHOPPING_MALL, WorldSceneId.SUPERMARKET_AISLES -> SceneBackdrop.SHOPPING_MALL
        WorldSceneId.BANK_BUILDING -> SceneBackdrop.BANK_MFS_SHOP
        WorldSceneId.BUSINESS_FORMULA_EXPLAINER -> SceneBackdrop.WARM_CREAM
        else -> when (scene.category) {
            com.example.graphics.scenes.SceneCategory.VILLAGE_RURAL -> SceneBackdrop.LUSH_VILLAGE
            com.example.graphics.scenes.SceneCategory.CITY_URBAN -> SceneBackdrop.MODERN_OFFICE
            com.example.graphics.scenes.SceneCategory.ROADS_BRIDGES -> SceneBackdrop.HIGHWAY_BRIDGE
            com.example.graphics.scenes.SceneCategory.TERMINALS_PORTS -> SceneBackdrop.LAUNCH_TERMINAL
            com.example.graphics.scenes.SceneCategory.RIVERS_SEA_HAOR -> SceneBackdrop.RIVER_SAILBOAT
            com.example.graphics.scenes.SceneCategory.MOUNTAINS_FORESTS -> SceneBackdrop.MISTY_HILLS_WATERFALL
            com.example.graphics.scenes.SceneCategory.SHOPS_MARKETS -> SceneBackdrop.MARKET_SHOP
            com.example.graphics.scenes.SceneCategory.LANDMARKS_WORLD -> SceneBackdrop.CITY_SKYLINE
            com.example.graphics.scenes.SceneCategory.HOMES_INSTITUTIONS -> SceneBackdrop.MODERN_OFFICE
        }
    }

    /**
     * Resolves background string hints from pipe format into SceneBackdrop + WorldSceneCatalog hint.
     */
    fun resolveBackdrop(bgRaw: String, spokenText: String): Pair<SceneBackdrop, String> {
        val bgWorld: WorldSceneId? = if (bgRaw.isNotBlank()) WorldSceneCatalog.detectScene(bgRaw) else null
        val spokenWorld: WorldSceneId? = WorldSceneCatalog.detectScene(spokenText)
        val matchedWorld: WorldSceneId? = bgWorld ?: spokenWorld
        val scan = "$bgRaw $spokenText".lowercase()
        val backdrop = when {
            matchedWorld != null -> backdropForWorldScene(matchedWorld)
            listOf("চায়ের দোকান", "চায়ের দোকান", "চায়ের টং", "চায়ের টং", "টং দোকান", "tea stall", "tea shop").any { BengaliKeywordMatcher.containsSmartWord(scan, it) } ->
                SceneBackdrop.TEA_STALL
            listOf("বাজার", "দোকান", "হাট", "bazaar", "market", "shop").any { BengaliKeywordMatcher.containsSmartWord(scan, it) } ->
                SceneBackdrop.MARKET_SHOP
            listOf("মেট্রো", "ফ্লাইওভার", "শহর", "ঢাকা", "highway", "flyover", "city", "dhaka").any { BengaliKeywordMatcher.containsSmartWord(scan, it) } ->
                SceneBackdrop.HIGHWAY_BRIDGE
            listOf("অফিস", "কর্পোরেট", "office", "corporate").any { BengaliKeywordMatcher.containsSmartWord(scan, it) } ->
                SceneBackdrop.MODERN_OFFICE
            listOf("বিমান", "এয়ারপোর্ট", "এয়ারপোর্ট", "airport", "flight").any { BengaliKeywordMatcher.containsSmartWord(scan, it) } ->
                SceneBackdrop.AIRPORT
            listOf("লঞ্চ", "ঘাট", "launch", "ghat", "ferry").any { BengaliKeywordMatcher.containsSmartWord(scan, it) } ->
                SceneBackdrop.LAUNCH_TERMINAL
            listOf("ট্রেন", "রেল", "train", "station").any { BengaliKeywordMatcher.containsSmartWord(scan, it) } ->
                SceneBackdrop.RAILWAY_STATION
            listOf("বাস টার্মিনাল", "বাস স্ট্যান্ড", "বাসে", "লোকাল বাস", "bus terminal", "bus stand").any { BengaliKeywordMatcher.containsSmartWord(scan, it) } ->
                SceneBackdrop.HIGHWAY_BRIDGE
            listOf("মসজিদ", "মাদ্রাসা", "mosque", "madrasa").any { BengaliKeywordMatcher.containsSmartWord(scan, it) } ->
                SceneBackdrop.MOSQUE_GROUNDS
            listOf("গ্রাম", "উঠান", "টিনের ঘর", "কুঁড়েঘর", "village", "courtyard", "tin shed").any { BengaliKeywordMatcher.containsSmartWord(scan, it) } ->
                SceneBackdrop.LUSH_VILLAGE
            listOf("সানবার্স্ট", "sunburst", "explainer").any { BengaliKeywordMatcher.containsSmartWord(scan, it) } ->
                SceneBackdrop.WARM_CREAM
            else -> SceneBackdrop.MODERN_OFFICE
        }
        val detailHint = listOf(bgRaw.trim(), matchedWorld?.titleBn.orEmpty())
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" • ")
        return backdrop to detailHint
    }

    private fun buildPipeSlide(
        index: Int,
        startMs: Long,
        endMs: Long,
        roleRaw: String,
        moodRaw: String,
        bgRaw: String,
        propRaw: String,
        spokenText: String,
        previousSfx: SfxCueType?
    ): MotionSlide {
        val roleParts = roleRaw.split(Regex("""\s*(?:,|&|\+|এবং|ও|vs)\s*"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val parsedRoleSpecs = roleParts.map { resolveRoleSpec(it, if (it === roleParts.firstOrNull()) spokenText else "") }
        val primaryRole = parsedRoleSpecs.firstOrNull() ?: resolveRoleSpec("", spokenText)
        val secondaryRole = parsedRoleSpecs.getOrNull(1)
        val tertiaryRole = parsedRoleSpecs.getOrNull(2)

        val moodLower = moodRaw.lowercase()
        val businessExpression = detectBusinessExpression(spokenText, moodRaw)
        val familyExpression = detectFamilyExpression(spokenText, moodRaw)
        val specialExpression = businessExpression ?: familyExpression
        val actingMood = detectActingMood(spokenText, moodRaw, specialExpression)
        val expression = specialExpression ?: when {
            listOf("রাগ", "সতর্ক", "হুঁশিয়ার", "হুঁশিয়ার", "angry", "warning", "alert").any { moodLower.contains(it) } ||
                actingMood == ActingMood.WARNING_SCAM -> CharacterExpression.ANGRY_WARNING
            listOf("দুঃখ", "কষ্ট", "ব্যর্থ", "হতাশ", "অলস", "কান্না", "sad", "fail", "lazy", "cry").any { moodLower.contains(it) } ||
                actingMood == ActingMood.SAD_FAILURE -> CharacterExpression.SAD_CRYING
            listOf("স্বপ্ন", "চিন্তা", "পরিকল্পনা", "ভাব", "dream", "think", "plan", "confused").any { moodLower.contains(it) } ||
                actingMood == ActingMood.DREAM_PLAN -> CharacterExpression.THINKING_CONFUSED
            listOf("ভাষণ", "স্লোগান", "rally", "speech").any { moodLower.contains(it) } -> CharacterExpression.SPEECH_RALLY
            listOf("হাসি", "আনন্দ", "সফল", "খুশি", "আত্মবিশ্বাসী", "happy", "success", "celebrate", "smile").any { moodLower.contains(it) } ||
                actingMood == ActingMood.SUCCESS -> CharacterExpression.HAPPY
            listOf("বিস্মিত", "অবাক", "shock", "surprise").any { moodLower.contains(it) } -> CharacterExpression.SHOCKED
            listOf("কাজ", "টাইপ", "স্ক্রল", "working", "typing").any { moodLower.contains(it) } -> CharacterExpression.WORKING_ACTION
            else -> CharacterExpression.EXPLAINING
        }
        val pose = CharacterActionDetector.detectPose(spokenText, moodRaw, CharacterPose.STANDING)

        val (backdrop, settingHint) = resolveBackdrop(bgRaw, spokenText)
        val combinedLower = "$bgRaw $propRaw $spokenText".lowercase()
        val movingProp = when {
            listOf("বিমান", "flight", "airplane").any { BengaliKeywordMatcher.containsSmartWord(combinedLower, it) } -> MovingPropType.AIRPLANE
            listOf("ট্রেন", "মেট্রো", "train", "metro").any { BengaliKeywordMatcher.containsSmartWord(combinedLower, it) } -> MovingPropType.TRAIN
            listOf("লঞ্চ", "জাহাজ", "launch", "ship").any { BengaliKeywordMatcher.containsSmartWord(combinedLower, it) } -> MovingPropType.SHIP_LAUNCH
            listOf("নৌকা", "boat").any { BengaliKeywordMatcher.containsSmartWord(combinedLower, it) } -> MovingPropType.BOAT
            listOf("লোকাল বাস", "এসি বাস", "বাসে", "বাস", "bus").any { BengaliKeywordMatcher.containsSmartWord(combinedLower, it) } -> MovingPropType.BUS_METRO
            listOf("সিএনজি", "অটোরিকশা", "cng").any { BengaliKeywordMatcher.containsSmartWord(combinedLower, it) } -> MovingPropType.CNG
            listOf("রিকশা", "রিক্সা", "rickshaw").any { BengaliKeywordMatcher.containsSmartWord(combinedLower, it) } -> MovingPropType.RICKSHAW
            listOf("বাইক", "মোটরসাইকেল", "bike", "motorcycle").any { BengaliKeywordMatcher.containsSmartWord(combinedLower, it) } -> MovingPropType.MOTORCYCLE
            listOf("গাড়ি", "গাড়ি", "প্রাইভেট কার", "car").any { BengaliKeywordMatcher.containsSmartWord(combinedLower, it) } -> MovingPropType.CAR
            else -> MovingPropType.NONE
        }

        // Extract emoji directly from Visual Icon/Prop column if present
        val propEmojiMatch = Regex("""[\p{So}\p{Cs}]+""").find(propRaw)?.value
        val universalHits = UniversalAssetCatalog.extractMatchingEmojis("$propRaw $spokenText", limit = 4)
        val emoji = propEmojiMatch?.takeIf { it.isNotBlank() }
            ?: universalHits.firstOrNull()
            ?: when (actingMood) {
                ActingMood.SUCCESS -> "✅"
                ActingMood.SAD_FAILURE -> "😔"
                ActingMood.WARNING_SCAM -> "⚠️"
                ActingMood.DREAM_PLAN -> resolveThoughtGoal(spokenText, propRaw).first
                ActingMood.NEUTRAL -> "💡"
            }
        val extraEmojis = (universalHits + listOf(resolveThoughtGoal(spokenText, propRaw).first))
            .filter { it.isNotBlank() && it != emoji }
            .distinct()
            .take(5)

        val highlightMark = when (actingMood) {
            ActingMood.SUCCESS -> "CHECK"
            ActingMood.SAD_FAILURE, ActingMood.WARNING_SCAM -> "CROSS"
            ActingMood.DREAM_PLAN -> "GLOW"
            ActingMood.NEUTRAL -> ""
        }

        val ruleDefaultSfx = when (actingMood) {
            ActingMood.SUCCESS -> SfxCueType.LEVEL_UP_CHIME
            ActingMood.SAD_FAILURE -> SfxCueType.POWER_DOWN_DROP
            ActingMood.WARNING_SCAM -> SfxCueType.ERROR_BUZZER
            ActingMood.DREAM_PLAN -> SfxCueType.GLASS_CHIME
            ActingMood.NEUTRAL -> SfxCueType.BUBBLE_POP
        }
        val matchedBrand = BangladeshiPaymentBadges.matchBrand(combinedLower)
        val matchedSocial = SocialPlatform.detectFromText(combinedLower)
        val sfx = SemanticSfxMatcher.selectSfx(
            lower = "$moodLower $combinedLower",
            movingProp = movingProp,
            hasPaymentBrand = matchedBrand != null,
            hasMoneyNumber = spokenText.contains("টাকা") || spokenText.contains("৳") || spokenText.contains("ডলার") || spokenText.contains("$"),
            hasPhoneOverlay = combinedLower.contains("কল") || combinedLower.contains("ফোন") || combinedLower.contains("phone"),
            hasForm = combinedLower.contains("ফর্ম") || combinedLower.contains("আবেদন"),
            isTwist = actingMood == ActingMood.WARNING_SCAM,
            ruleDefault = ruleDefaultSfx,
            previousCue = previousSfx,
            slideIndex = index
        )

        val pipeGender = ScriptGenderGuard.detectGender("$roleRaw $spokenText")
        val allMatchedRoleIds = (parsedRoleSpecs.map { it.id } + FullBodyCharacterRig.matchAllRolesFromText(spokenText.lowercase()).map { it.id }).distinct()
        val pipeCastPlan = CastDirector.planCastForLine(
            text = spokenText,
            speakerRoleId = primaryRole.id,
            matchedRoleIds = allMatchedRoleIds,
            castDirective = roleRaw,
            scriptGender = pipeGender,
            isDialogueLabeled = roleRaw.isNotBlank(),
            speakerLabel = roleRaw.trim()
        )
        val castMode = pipeCastPlan.castMode
        val crowdType = pipeCastPlan.crowdType
        val theme = when (actingMood) {
            ActingMood.WARNING_SCAM -> NewspaperTheme.BREAKING_CRIMSON
            ActingMood.SUCCESS -> NewspaperTheme.EDITORIAL_CREAM
            ActingMood.SAD_FAILURE -> NewspaperTheme.DARK_PURPLE_CARD
            ActingMood.DREAM_PLAN -> NewspaperTheme.SKY_CYAN_STUDIO
            ActingMood.NEUTRAL -> if (isSunburstExplainerSlide(spokenText, bgRaw)) {
                NewspaperTheme.WARM_GOLDEN_STUDIO
            } else {
                NewspaperTheme.ROYAL_NAVY_HEADLINE
            }
        }
        val placeType = when (backdrop) {
            SceneBackdrop.LUSH_VILLAGE, SceneBackdrop.BANGLA_VILLAGE -> PlaceType.VILLAGE_HOME
            SceneBackdrop.TEA_STALL -> PlaceType.TEA_STALL
            SceneBackdrop.MARKET_SHOP -> PlaceType.SHOP_FRONT
            SceneBackdrop.STREET_BAZAAR, SceneBackdrop.FISH_VEG_MARKET -> PlaceType.STREET_BAZAAR
            SceneBackdrop.MOSQUE_GROUNDS, SceneBackdrop.MADRASA_CLASS -> PlaceType.OFFICIAL_VENUE
            else -> PlaceType.OFFICE_INTERIOR
        }
        val positioning = when {
            castMode == CastMode.GROUP_3 || castMode == CastMode.CROWD_RALLY -> ScenePositioning.GROUP_CIRCLE
            placeType == PlaceType.SHOP_FRONT || placeType == PlaceType.TEA_STALL || placeType == PlaceType.STREET_BAZAAR ->
                ScenePositioning.STANDING_FRONT_OF_SHOP
            pose == CharacterPose.SITTING -> ScenePositioning.SEATED_MEETING
            else -> ScenePositioning.FACE_TO_FACE_DESK
        }
        val charactersList = pipeCastPlan.charactersList.ifEmpty {
            listOfNotNull(primaryRole.id, secondaryRole?.id, tertiaryRole?.id).distinct()
        }
        val listenersList = charactersList.drop(1).distinct()
        val bdLocations = BangladeshGeoData.matchLocationsInText(combinedLower, maxResults = 5)
        val hasBengali = spokenText.any { it in '\u0980'..'\u09FF' }

        return MotionSlide(
            index = index,
            startMs = startMs,
            endMs = endMs,
            text = spokenText,
            highlightedKeywords = listOf(propRaw, roleRaw)
                .filter { it.isNotBlank() && it.length <= 20 }
                .take(4),
            badgeLabel = "",
            statusPillLabel = "",
            statusPillColorHex = when (actingMood) {
                ActingMood.SUCCESS -> 0xFF10B981.toInt()
                ActingMood.WARNING_SCAM -> 0xFFEF4444.toInt()
                ActingMood.SAD_FAILURE -> 0xFF64748B.toInt()
                ActingMood.DREAM_PLAN -> 0xFF06B6D4.toInt()
                ActingMood.NEUTRAL -> 0xFFF59E0B.toInt()
            },
            stepNumberLabel = toBengaliDigits(index + 1),
            emoji = emoji,
            extraEmojis = extraEmojis,
            icon3D = when (actingMood) {
                ActingMood.SUCCESS -> Icon3DType.TROPHY
                ActingMood.SAD_FAILURE -> Icon3DType.WARNING_SHIELD
                ActingMood.WARNING_SCAM -> Icon3DType.WARNING_SHIELD
                ActingMood.DREAM_PLAN -> Icon3DType.IDEA_BULB
                ActingMood.NEUTRAL -> Icon3DType.CHART_UP
            },
            layoutType = SlideLayoutType.CHARACTER_SPEECH,
            entranceStyle = CardEntranceStyle.entries[index % CardEntranceStyle.entries.size],
            transitionStyle = if (actingMood == ActingMood.WARNING_SCAM) TransitionStyle.WHIP_PAN else TransitionStyle.ZOOM_BURST,
            characterScene = primaryRole.fallbackScene,
            characterRoleId = primaryRole.id,
            secondaryCharacterRoleId = charactersList.getOrNull(1).orEmpty(),
            tertiaryCharacterRoleId = charactersList.getOrNull(2).orEmpty(),
            castMode = castMode,
            crowdType = crowdType,
            isDialogue = castMode != CastMode.SOLO,
            speakerLabel = roleRaw.trim(),
            paymentBrandKey = matchedBrand?.key.orEmpty(),
            socialPlatformKey = matchedSocial?.key.orEmpty(),
            brandLogoKey = matchedSocial?.key.orEmpty().ifBlank { matchedBrand?.key.orEmpty() },
            characterExpression = expression,
            humanMotionIcon = when (actingMood) {
                ActingMood.SUCCESS -> HumanMotionIcon.CELEBRATING
                ActingMood.DREAM_PLAN -> HumanMotionIcon.THINKING
                else -> if (movingProp != MovingPropType.NONE) HumanMotionIcon.RIDING_VEHICLE else HumanMotionIcon.WORKING_LAPTOP
            },
            cardBoxStyle = if (isSunburstExplainerSlide(spokenText, bgRaw)) CardBoxStyle.NEWSPAPER_HEADLINE else CardBoxStyle.GLASSMORPHISM,
            isWalking = pose == CharacterPose.WALKING,
            backdrop = backdrop,
            movingProp = movingProp,
            animation3D = Animation3DStyle.FLOATING_BOUNCE,
            textReveal = TextRevealStyle.PEN_WRITE,
            theme = theme,
            fontStyle = if (hasBengali) SlideFontStyle.HIND_SILIGURI else SlideFontStyle.MERRIWEATHER,
            sfxCue = sfx,
            showFloatingCoins = actingMood == ActingMood.SUCCESS || spokenText.contains("টাকা") || spokenText.contains("ডলার"),
            showConfetti = actingMood == ActingMood.SUCCESS,
            highlightBoxMark = highlightMark,
            phoneSubtitle = bdLocations.firstOrNull()?.breadcrumbBn.orEmpty(),
            sceneId = "pipe_${index + 1}",
            locationKey = placeType.key,
            pose = pose,
            activeSpeaker = roleRaw.trim().ifBlank { primaryRole.id },
            targetListener = listenersList.firstOrNull().orEmpty(),
            cameraFraming = if (castMode == CastMode.DIALOGUE_2) CameraFraming.OVER_SHOULDER else CameraFraming.MEDIUM,
            placeType = placeType,
            settingDetails = settingHint,
            positioning = positioning,
            interactionMode = if (castMode == CastMode.GROUP_3 || castMode == CastMode.CROWD_RALLY) InteractionMode.ONE_TO_MANY else InteractionMode.ONE_ON_ONE,
            charactersList = charactersList,
            targetListenersList = listenersList,
            lighting = com.example.graphics.scenes.WorldSceneCatalog.detectLighting("$bgRaw $moodRaw $spokenText"),
            sfxHint = "",
            actionWork = KeywordMatcher.inferActionWork(pose, expression, movingProp, spokenText),
            directionHint = KeywordMatcher.inferDirectionHint(
                if (castMode == CastMode.DIALOGUE_2) CameraFraming.OVER_SHOULDER else CameraFraming.MEDIUM,
                castMode,
                pose
            ),
            motionText = KeywordMatcher.inferMotionText(spokenText, emptyList(), actingMood == ActingMood.WARNING_SCAM, listOf(propRaw)),
            bgmMoodKey = BgmAutoMatcher.detectMood(
                text = spokenText,
                moodHint = moodRaw,
                actionWork = propRaw,
                backdrop = backdrop,
                expression = expression
            ).key,
            explicitIconHint = propRaw.trim()
        ).let { base ->
            val refinedSfx = SemanticSfxMatcher.selectSfxForScene(
                textLower = spokenText.lowercase(),
                moodLower = moodRaw.lowercase(),
                actionWorkLower = base.actionWork.lowercase(),
                backdrop = backdrop,
                sceneTitleLower = bgRaw.lowercase(),
                pose = pose,
                expression = expression,
                movingProp = movingProp,
                roleId = primaryRole.id,
                hasPaymentBrand = matchedBrand != null,
                hasMoneyNumber = spokenText.contains("টাকা") || spokenText.contains("৳"),
                isTwist = actingMood == ActingMood.WARNING_SCAM,
                ruleDefault = sfx,
                previousCue = null,
                slideIndex = index
            )
            val secondary = SemanticSfxMatcher.selectSecondarySfx(base, refinedSfx)
            base.copy(
                sfxCue = refinedSfx,
                secondarySfxKey = secondary?.name.orEmpty()
            )
        }
    }

    private fun isPipeHeaderLine(line: String): Boolean {
        val lower = line.lowercase()
        return lower.contains("time") && lower.contains("role") && lower.contains("|")
    }

    private fun isTimeColumn(raw: String): Boolean {
        val t = raw.trim().removeSurrounding("[", "]").trim()
        return timeRangeRegex.matches(t) || singleTimeRegex.matches(t)
    }

    private fun parseTimeRangeOrFallback(raw: String, fallbackStartMs: Long, estimatedDurationMs: Long): Triple<Long, Long, Boolean> {
        val cleaned = raw.trim().removeSurrounding("[", "]").trim()
        timeRangeRegex.find(cleaned)?.let { m ->
            val s = parseTimeToMs(m.groupValues[1])
            val e = parseTimeToMs(m.groupValues[2])
            return Triple(s, if (e > s) e else s + estimatedDurationMs, e > s)
        }
        singleTimeRegex.find(cleaned)?.let { m ->
            val s = parseTimeToMs(m.groupValues[1])
            return Triple(s, s + estimatedDurationMs, false)
        }
        return Triple(fallbackStartMs, fallbackStartMs + estimatedDurationMs, false)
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
}
