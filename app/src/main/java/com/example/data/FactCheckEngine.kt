package com.example.data

/**
 * Manual override state for each slide card in the Slides editor.
 */
enum class FactCheckOverride(val label: String, val shortLabel: String) {
    AUTO("Auto", "Auto"),
    RIGHT("✅ সঠিক", "সঠিক"),
    WRONG("❌ ভুল", "ভুল")
}

/**
 * Resolved visual/audio verdict for a slide or an individual phrase box.
 */
enum class VerdictType {
    NONE,
    RIGHT,
    WRONG
}

/**
 * Parsed result of a Dialogue-structured script line:
 * e.g. "[00:00 - 00:04] [কৃষক]: ভাই এই কাজটা কি ঠিক?"
 */
data class ParsedDialogue(
    val speakerRole: String,
    val dialogueText: String,
    val isDialogueLabeled: Boolean
)

/**
 * Automatic Right/Wrong Fact-Check Engine + Dialogue Speaker Role Parser.
 * Runs 100% offline with intact Bengali Unicode & English word-boundary matching.
 */
object FactCheckEngine {

    private val wrongPhrases = listOf(
        // Multi-word negative/prohibited phrases first
        "করবেন না", "যাবেন না", "দেবেন না", "দিবেন না", "বলবেন না", "নেবেন না",
        "নিবেন না", "খাবেন না", "হবেন না", "করো না", "করিস না", "করে না", "হয় না", "হয় না",
        "ভালো না", "ঠিক না", "উচিত নয়", "উচিত নয়", "সঠিক নয়", "সঠিক নয়", "সত্য নয়", "সত্য নয়",
        "শেয়ার করবেন না", "শেয়ার করবেন না", "বিশ্বাস করবেন না", "ফাঁদে পা দেবেন না",
        "কখনো না", "কখনও না", "একদম না", "মোটেই না", "ভুয়া খবর", "ভুয়া খবর",
        "ভুল তথ্য", "ভুল কাজ", "ভুল নিয়ম", "ভুল নিয়ম", "মিথ্যা কথা", "মিথ্যা প্রচার",
        "এটি করবেন না", "ওটি করবেন না", "তা করবেন না",
        "do not", "don't", "dont", "never do", "not allowed", "not safe", "not true",
        "fake news", "wrong way", "bad idea"
    )

    private val wrongKeywords = listOf(
        "ভুল", "মিথ্যা", "গুজব", "প্রতারণা", "প্রতারক", "নিষেধ", "নিষিদ্ধ", "ক্ষতি",
        "ক্ষতিকর", "অবৈধ", "বিপদ", "বিপজ্জনক", "ভুয়া", "ভুয়া", "স্ক্যাম", "জালিয়াতি",
        "জালিয়াতি", "সতর্ক", "সাবধান", "ঝুঁকি", "অপরাধ", "হারাম", "বর্জন", "ফাঁদ",
        "হ্যাক", "চুরি", "নকল", "খারাপ", "ব্যর্থ", "থামুন", "বন্ধ", "নয়", "নয়",
        "দালাল", "ব্রোকার", "ঘুষ", "মিসম্যাচ", "অতিরিক্ত টাকা",
        "wrong", "fake", "scam", "fraud", "never", "illegal", "danger", "dangerous",
        "harmful", "ban", "banned", "prohibited", "false", "myth", "lie", "lies",
        "avoid", "stop", "bad", "unsafe", "warning", "risk", "hack", "steal", "error", "no",
        "broker", "dalal", "bribe", "mismatch"
    )

    private val rightPhrases = listOf(
        "অবশ্যই করবেন", "অবশ্যই করুন", "এটি করুন", "এটাই করুন", "বরং এটি করুন",
        "সঠিক নিয়ম", "সঠিক নিয়ম", "সঠিক তথ্য", "সঠিক পথ", "সঠিক সমাধান",
        "সত্য ঘটনা", "আসল তথ্য", "বৈধ উপায়", "বৈধ উপায়", "নিরাপদ উপায়", "নিরাপদ উপায়",
        "যাচাই করুন", "মেনে চলুন", "গ্রহণযোগ্য", "ভালো কাজ", "সফল প্রক্রিয়া", "সফল প্রক্রিয়া",
        "fact check", "verified true", "100% safe", "well done", "good choice"
    )

    private val rightKeywords = listOf(
        "সঠিক", "সত্য", "আসল", "বৈধ", "সফল", "ভালো", "নিরাপদ", "সমাধান", "যাচাইকৃত",
        "নিশ্চিত", "হালাল", "উচিত", "সেরা", "উত্তম", "সম্মতি", "অনুমোদিত", "চমৎকার",
        "অভিনন্দন", "পুরস্কার", "বোনাস", "উপকারী", "কল্যাণ", "হ্যাঁ", "করুন", "সত্যি",
        "right", "true", "correct", "verified", "safe", "yes", "approved", "legal",
        "valid", "real", "best", "good", "recommended", "success", "solution", "legit",
        "honest", "accurate", "trusted", "official", "agree", "done"
    )

    // Matches standalone Bengali "না" without hitting words like নামাজ, নানা, নাম, নতুন, নদী, আপনার
    private val standaloneBengaliNaRegex = Regex("""(?<![\u0980-\u09FF])না(?![\u0980-\u09FF])""")

    // Matches "[Speaker Role / Character]: Dialogue text"
    private val speakerBracketRegex = Regex("""^\s*\[([^\[\]]{1,40})\]\s*[:：\-–—]?\s*(.+)$""")

    // Matches unbracketed leading speaker like "কৃষক: ভাই শোনেন" (avoiding timestamps)
    private val plainSpeakerRegex = Regex("""^\s*([A-Za-z\u0980-\u09FF][\w\u0980-\u09FF\s/]{0,24}?)\s*[:：]\s*(.+)$""")

    // Contrast markers separating Wrong vs. Right inside a single slide
    private val contrastSplitRegex = Regex(
        """(?<=❌)|(?<=✖)|(?<=✅)|(?<=✔)|(?=[❌✖✅✔])|(?:\s*,?\s*(?:বরং|কিন্তু|অপরদিকে|তার বদলে|instead|rather|but instead|whereas)\s+)""",
        RegexOption.IGNORE_CASE
    )

    fun parseDialogueLine(rawAfterTimestamp: String): ParsedDialogue {
        val trimmed = rawAfterTimestamp.trim()
        val bracketMatch = speakerBracketRegex.find(trimmed)
        if (bracketMatch != null) {
            val role = bracketMatch.groupValues[1].trim()
            val body = bracketMatch.groupValues[2].trim()
            if (role.isNotEmpty() && body.isNotEmpty()) {
                return ParsedDialogue(
                    speakerRole = role,
                    dialogueText = body,
                    isDialogueLabeled = true
                )
            }
        }
        val plainMatch = plainSpeakerRegex.find(trimmed)
        if (plainMatch != null) {
            val candidateRole = plainMatch.groupValues[1].trim()
            val body = plainMatch.groupValues[2].trim()
            // Avoid accidentally stripping URLs like "http:" or regular sentences starting with "বিঃদ্রঃ"
            val lowerRole = candidateRole.lowercase()
            val isUrlOrNote = lowerRole == "http" || lowerRole == "https" || lowerRole.startsWith("note")
            if (!isUrlOrNote && candidateRole.split(Regex("\\s+")).size <= 3 && body.isNotEmpty()) {
                return ParsedDialogue(
                    speakerRole = candidateRole,
                    dialogueText = body,
                    isDialogueLabeled = true
                )
            }
        }
        return ParsedDialogue(speakerRole = "", dialogueText = trimmed, isDialogueLabeled = false)
    }

    /**
     * Analyzes a single phrase/sentence and returns WRONG, RIGHT, or NONE.
     */
    fun analyzePhrase(phrase: String): VerdictType {
        val trimmed = phrase.trim()
        if (trimmed.isEmpty()) return VerdictType.NONE

        val lower = trimmed.lowercase()
        var wrongScore = 0
        var rightScore = 0

        // Explicit emoji cues have highest confidence
        if (trimmed.contains("❌") || trimmed.contains("✖") || trimmed.contains("🚫") || trimmed.contains("⛔")) {
            wrongScore += 10
        }
        if (trimmed.contains("✅") || trimmed.contains("✔") || trimmed.contains("☑")) {
            rightScore += 10
        }

        for (p in wrongPhrases) {
            if (containsToken(lower, p)) wrongScore += 5
        }
        for (p in rightPhrases) {
            if (containsToken(lower, p)) rightScore += 5
        }
        for (kw in wrongKeywords) {
            if (containsToken(lower, kw)) wrongScore += if (kw.length >= 4) 3 else 2
        }
        for (kw in rightKeywords) {
            if (containsToken(lower, kw)) rightScore += if (kw.length >= 4) 3 else 2
        }
        if (standaloneBengaliNaRegex.containsMatchIn(lower)) {
            wrongScore += 3
        }

        return when {
            wrongScore == 0 && rightScore == 0 -> VerdictType.NONE
            wrongScore > rightScore -> VerdictType.WRONG
            rightScore > wrongScore -> VerdictType.RIGHT
            // Tie-breaker: safety-first — warning/prohibition wins tie
            else -> VerdictType.WRONG
        }
    }

    /**
     * Returns the overall fact-check verdict for a slide, honoring manual override first.
     */
    fun effectiveSlideVerdict(slide: MotionSlide): VerdictType = when (slide.factCheckOverride) {
        FactCheckOverride.RIGHT -> VerdictType.RIGHT
        FactCheckOverride.WRONG -> VerdictType.WRONG
        FactCheckOverride.AUTO -> {
            val phraseVerdicts = detectPhraseVerdicts(splitPhrasesForVerdict(slide.text), FactCheckOverride.AUTO)
            when {
                phraseVerdicts.contains(VerdictType.WRONG) -> VerdictType.WRONG
                phraseVerdicts.contains(VerdictType.RIGHT) -> VerdictType.RIGHT
                slide.highlightBoxMark.equals("CROSS", ignoreCase = true) -> VerdictType.WRONG
                slide.highlightBoxMark.equals("CHECK", ignoreCase = true) -> VerdictType.RIGHT
                else -> analyzePhrase(slide.text)
            }
        }
    }

    /**
     * True if a slide explicitly contrasts a wrong action and a right action in the same line.
     */
    fun isContrastSlide(text: String): Boolean {
        val parts = splitPhrasesForVerdict(text)
        if (parts.size < 2) return false
        val verdicts = parts.map { analyzePhrase(it) }
        return verdicts.contains(VerdictType.WRONG) && verdicts.contains(VerdictType.RIGHT)
    }

    /**
     * Splits text into intact Bengali/English phrase boxes, ensuring contrast clauses
     * (e.g. "এটি করবেন না ❌, বরং এটি করুন ✅") land in separate boxes!
     */
    fun splitPhrasesForVerdict(rawText: String): List<String> {
        val cleaned = rawText.trim().ifBlank { "স্ক্রিপ্ট বক্সে লেখা পেস্ট করে শুরু করুন।" }

        // First try splitting on contrast words/emojis so Wrong & Right get distinct boxes
        val hasContrastWord = Regex("""বরং|অপরদিকে|তার বদলে|\binstead\b|\brather\b|❌.*✅|✅.*❌""", RegexOption.IGNORE_CASE)
            .containsMatchIn(cleaned)
        if (hasContrastWord) {
            val contrastParts = cleaned
                .split(contrastSplitRegex)
                .map { it.trim().trimStart(',', ';', '—', '-').trimEnd(',', ';', '—', '-') }
                .filter { it.isNotEmpty() && it != "❌" && it != "✅" && it != "✖" && it != "✔" }
            if (contrastParts.size in 2..4) {
                // Re-attach trailing check/cross emoji semantically to the right part
                val merged = mutableListOf<String>()
                var skip = false
                for (i in contrastParts.indices) {
                    if (skip) {
                        skip = false
                        continue
                    }
                    merged.add(contrastParts[i])
                }
                if (merged.size >= 2) return merged.take(4)
            }
        }

        val clauseParts = cleaned
            .split(Regex("(?<=[।!?,;—\\n])|\\s+এবং\\s+|\\s+কিন্তু\\s+|\\s+অথবা\\s+"))
            .map { it.trim().trimEnd(',', ';') }
            .filter { it.isNotEmpty() }

        if (clauseParts.size in 2..4) return clauseParts
        if (clauseParts.size > 4) {
            val merged = mutableListOf<String>()
            val step = (clauseParts.size + 3) / 4
            var i = 0
            while (i < clauseParts.size) {
                merged.add(clauseParts.subList(i, (i + step).coerceAtMost(clauseParts.size)).joinToString(" "))
                i += step
            }
            return merged.take(4)
        }

        val words = cleaned.split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.size <= 3) return listOf(cleaned)
        val bucketCount = when {
            words.size >= 10 -> 3
            words.size >= 4 -> 2
            else -> 1
        }
        val perBucket = (words.size + bucketCount - 1) / bucketCount
        return words.chunked(perBucket).map { it.joinToString(" ") }.take(4)
    }

    /**
     * Resolves a VerdictType per phrase box. Honors manual slide override;
     * in AUTO mode highlights only matching phrases (or falls back to slide-level contrast).
     */
    fun detectPhraseVerdicts(phrases: List<String>, override: FactCheckOverride): List<VerdictType> {
        return when (override) {
            FactCheckOverride.RIGHT -> phrases.map { VerdictType.RIGHT }
            FactCheckOverride.WRONG -> phrases.map { VerdictType.WRONG }
            FactCheckOverride.AUTO -> phrases.map { analyzePhrase(it) }
        }
    }

    /**
     * Ordered (verdict, normalizedDelayFraction) sequence for synced SFX playback & MP4 export.
     * In a comparison slide ("Wrong first, Right second"), returns BOTH cues sequentially!
     */
    fun sfxSequenceForSlide(slide: MotionSlide): List<Pair<SfxCueType, Float>> {
        val phrases = splitPhrasesForVerdict(slide.text)
        val verdicts = detectPhraseVerdicts(phrases, slide.factCheckOverride)
        val count = phrases.size.coerceAtLeast(1)

        if (slide.factCheckOverride == FactCheckOverride.WRONG) {
            return listOf(SfxCueType.ERROR_BUZZER to 0.08f)
        }
        if (slide.factCheckOverride == FactCheckOverride.RIGHT) {
            return listOf(SfxCueType.SUCCESS_CHIME to 0.08f)
        }

        val cues = mutableListOf<Pair<SfxCueType, Float>>()
        var seenWrong = false
        var seenRight = false
        verdicts.forEachIndexed { idx, v ->
            val delayFrac = (idx * 0.16f + 0.05f).coerceIn(0f, 0.72f)
            if (v == VerdictType.WRONG && !seenWrong) {
                seenWrong = true
                cues.add(SfxCueType.ERROR_BUZZER to delayFrac)
            } else if (v == VerdictType.RIGHT && !seenRight) {
                seenRight = true
                val spacedDelay = if (seenWrong && delayFrac < 0.34f) 0.38f else delayFrac
                cues.add(SfxCueType.SUCCESS_CHIME to spacedDelay.coerceIn(0f, 0.78f))
            }
        }
        val lower = slide.text.lowercase()
        val isPortalError = listOf("server busy", "nid mismatch", "payment pending", "সার্ভার ব্যস্ত", "মিসম্যাচ", "পেমেন্ট পেন্ডিং", "upload error", "ছবি আপলোড").any { lower.contains(it) }
        if (isPortalError) {
            cues.add(SfxCueType.ACCESS_DENIED to 0.18f)
        }
        return cues
    }

    /**
     * Resolves a human-readable Bengali/English speaker role label into a role ID hint
     * using CharacterRolesCatalog keywords + extra story aliases (e.g. "সাধারণ জনগণ", "জনগণ").
     */
    fun resolveSpeakerRoleHint(speakerLabel: String): String {
        val lower = speakerLabel.trim().lowercase()
        if (lower.isEmpty()) return ""
        val cashflowId = CashflowTagRegistry.resolveRoleId(lower)
        if (cashflowId.isNotEmpty()) return cashflowId
        return when {
            listOf("তৃণমূল কর্মী", "রাজনৈতিক কর্মী", "grassroots", "activist", "স্লোগান কর্মী").any { lower.contains(it) } -> "political_worker"
            listOf("ছাত্রনেতা", "যুবনেতা", "ছাত্র নেতা", "যুব নেতা", "student leader", "youth leader").any { lower.contains(it) } -> "student_youth_leader"
            listOf("স্থানীয় জনপ্রতিনিধি", "স্থানীয় জনপ্রতিনিধি", "মেম্বার", "চেয়ারম্যান", "চেয়ারম্যান", "chairman", "member").any { lower.contains(it) } -> "up_member_chair"
            listOf("উপজেলা নেতা", "জেলা নেতা", "upazila", "district leader").any { lower.contains(it) } -> "upazila_zila_leader"
            listOf("সংসদ সদস্য", "জাতীয় নেতা", "জাতীয় নেতা", "নারী নেত্রী", "mp", "national leader").any { BengaliKeywordMatcher.containsSmartWord(lower, it) } -> "mp_parliament"
            listOf("রাষ্ট্রপ্রধান", "প্রধানমন্ত্রী", "প্রধান উপদেষ্টা", "মন্ত্রী", "head of state", "prime minister", "minister").any { BengaliKeywordMatcher.containsSmartWord(lower, it) } -> "minister_president"
            listOf("শিক্ষিকা", "ম্যাডাম", "female teacher", "madam").any { BengaliKeywordMatcher.containsSmartWord(lower, it) } -> "female_teacher"
            listOf("তরুণী", "যুবতী", "কিশোরী", "ছাত্রী", "young woman", "college girl").any { BengaliKeywordMatcher.containsSmartWord(lower, it) } -> "young_woman"
            listOf("মধ্যবয়স্ক পুরুষ", "মধ্যবয়স্ক পুরুষ", "গৃহকর্তা", "middle aged").any { BengaliKeywordMatcher.containsSmartWord(lower, it) } -> "middle_aged_man"
            listOf("অলস", "হতাশ", "বেকার", "lazy", "frustrated").any { lower.contains(it) } -> "lazy_frustrated"
            listOf("হ্যাকার", "চাঁদাবাজ", "প্রতারক", "স্ক্যামার", "hacker", "extortionist", "scammer", "fraud", "ঠগ").any { lower.contains(it) } -> "villain"
            listOf("দোকানদার", "দোকানি", "shopkeeper").any { lower.contains(it) } -> "shopkeeper"
            listOf("ক্রেতা", "গ্রাহক", "customer", "buyer").any { lower.contains(it) } -> "customer"
            listOf("ড্রাইভার", "রিকশাচালক", "চালক", "driver", "rickshaw puller").any { lower.contains(it) } -> "driver"
            listOf("ডেলিভারি ম্যান", "রাইডার", "delivery").any { lower.contains(it) } -> "rider_delivery"
            listOf("গার্মেন্টস", "garment").any { lower.contains(it) } -> "tailor_barber"
            listOf("নির্মাণ শ্রমিক", "মেকানিক", "শ্রমিক", "construction", "mechanic").any { lower.contains(it) } -> "worker"
            listOf("প্রবাসী", "expat", "migrant").any { lower.contains(it) } -> "expat_migrant"
            listOf("সাধারণ জনগণ", "জনগণ", "পাবলিক", "public", "people", "citizen", "গ্রামবাসী").any { lower.contains(it) } -> "voter"
            listOf("দালাল", "ব্রোকার", "broker", "dalal").any { lower.contains(it) } -> "broker_dalal"
            listOf("মোটরযান পরিদর্শক", "পরিদর্শক", "inspector").any { lower.contains(it) } -> "brta_inspector"
            listOf("ম্যাজিস্ট্রেট", "magistrate").any { lower.contains(it) } -> "magistrate"
            listOf("প্রশিক্ষক", "instructor", "trainer").any { lower.contains(it) } -> "driving_instructor"
            listOf("পাসপোর্ট অফিসার", "নির্বাচন কর্মকর্তা", "passport officer").any { lower.contains(it) } -> "passport_officer"
            listOf("উদ্যোক্তা", "ডিজিটাল সেন্টার", "entrepreneur").any { lower.contains(it) } -> "digital_entrepreneur"
            listOf("কোটিপতি", "ধনী চাচা", "ধনী ব্যক্তি", "অহংকারী ধনী", "rich uncle", "billionaire", "wealthy").any { lower.contains(it) } -> "rich_arrogant_man"
            listOf("দারোয়ান", "দারোয়ান", "গেটকিপার", "চৌকিদার", "প্রহরী", "gatekeeper", "watchman", "doorman").any { lower.contains(it) } -> "security_gatekeeper"
            listOf("অচেনা লোক", "অচেনা ব্যক্তি", "আগন্তুক", "রহস্যময়", "রহস্যময়", "stranger", "mystery man").any { lower.contains(it) } -> "mysterious_stranger"
            listOf("উপস্থাপক", "narrator", "host", "বর্ণনাকারী", "ধারাভাষ্যকার").any { lower.contains(it) } -> "narrator"
            else -> ""
        }
    }

    private fun containsToken(lowerText: String, kw: String): Boolean {
        val isAscii = kw.all { it.code < 128 }
        return if (isAscii) {
            Regex("""\b${Regex.escape(kw)}\b""", RegexOption.IGNORE_CASE).containsMatchIn(lowerText)
        } else {
            // For multi-word Bengali phrases or long keywords use direct contains
            if (kw.contains(' ') || kw.length >= 3) {
                lowerText.contains(kw)
            } else {
                Regex("""(?<![\u0980-\u09FF])${Regex.escape(kw)}(?![\u0980-\u09FF])""").containsMatchIn(lowerText)
            }
        }
    }
}
