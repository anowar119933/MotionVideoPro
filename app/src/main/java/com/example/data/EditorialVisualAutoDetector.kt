package com.example.data

/**
 * 100% Offline Smart Auto-Visual Mapper for "Editorial Terracotta Dark" storytelling slides.
 * Analyzes spoken/script Bengali & English keywords to pick the best diagram widget,
 * sub-header, highlight wipe word, stamp label, and contextual emoji/SFX.
 */
object EditorialVisualAutoDetector {

    data class DetectionResult(
        val widgetType: EditorialWidgetType,
        val subHeader: String,
        val highlightWord: String,
        val stampLabel: String,
        val suggestedEmoji: String,
        val suggestedSfx: SfxCueType
    )

    private val comparisonKeywords = listOf(
        "তুলনা", "পার্থক্য", "vs", "ভালো-খারাপ", "আগে-পরে", "আগে ও পরে", "আগে ছিল",
        "অন্যদিকে", "বনাম", "কম্পেয়ার", "versus", "compare", "difference", "before", "after", "better", "worse"
    )
    private val warningKeywords = listOf(
        "ভুল", "নিষেধ", "বাদ", "সতর্ক", "সাবধান", "মুখস্থ", "করবেন না", "বন্ধ করুন", "ফাঁদ",
        "ক্ষতি", "ঝুঁকি", "অপচয়", "wrong", "mistake", "ban", "stop", "avoid", "warning", "never", "memorize"
    )
    private val aiChatKeywords = listOf(
        "প্রশ্ন", "উত্তর", "এআই", "ai", "প্রম্পট", "prompt", "কোড", "code", "চ্যাট", "chat",
        "জিপিটি", "gpt", "টার্মিনাল", "terminal", "পাস", "test", "টেস্ট", "স্ক্রিপ্ট", "gemini"
    )
    private val moneyCountKeywords = listOf(
        "টাকা", "হিসাব", "৳", "%", "শতাংশ", "লাভ", "ক্ষতি", "আয়", "ব্যয়", "বাজেট", "কোটি", "লক্ষ", "হাজার",
        "বিক্রি", "দাম", "রেভিনিউ", "profit", "loss", "revenue", "money", "dollar", "count", "salary", "income"
    )
    private val timelineHabitKeywords = listOf(
        "সময়", "মাস", "বছর", "২০২৬", "২০২৭", "ভবিষ্যৎ", "অভ্যাস", "প্রতিদিন", "দিনে", "সপ্তাহ", "৭ দিন",
        "ক্যালেন্ডার", "রুটিন", "টাইমলাইন", "time", "month", "year", "2026", "future", "habit", "daily", "calendar"
    )
    private val equationKeywords = listOf(
        "দক্ষতা", "যোগ", "সমাধান", "সমীকরণ", "ফর্মুলা", "সূত্র", "ফলাফল সমান", "=", "+",
        "equation", "formula", "solution", "combine", "skill"
    )
    private val polaroidKeywords = listOf(
        "বাস্তব", "উদাহরণ", "মানুষ", "কাজ", "ডকুমেন্টারি", "ছবি", "গল্প", "কাহিনি", "দৃশ্য", "ফটো",
        "real", "example", "story", "photo", "image", "documentary", "case study", "human"
    )
    private val staircaseOrbitKeywords = listOf(
        "সিঁড়ি", "ধাপে ধাপে", "উন্নতি", "গ্রোথ", "সফলতা", "চক্র", "সাইকেল", "অরবিট", "লেভেল", "ধাপ",
        "stair", "orbit", "cycle", "growth", "level", "roadmap", "process"
    )
    private val stackKeywords = listOf(
        "তালিকা", "ফলাফল", "কারণ", "পয়েন্ট", "১", "২", "৩", "প্রথমত", "দ্বিতীয়ত", "তৃতীয়ত", "নিয়ম",
        "list", "reason", "result", "point", "rule", "step", "1,", "2,", "3,"
    )

    fun detectWidgetType(text: String, explicit: EditorialWidgetType = EditorialWidgetType.AUTO): EditorialWidgetType {
        if (explicit != EditorialWidgetType.AUTO) return explicit
        val lower = text.lowercase()
        return when {
            warningKeywords.any { lower.contains(it) } -> EditorialWidgetType.WARNING_STAMP_BAN
            comparisonKeywords.any { lower.contains(it) } -> EditorialWidgetType.VS_BALANCE_SCALE
            aiChatKeywords.any { lower.contains(it) } -> EditorialWidgetType.AI_CHAT_TERMINAL
            equationKeywords.any { lower.contains(it) } -> EditorialWidgetType.EQUATION_CONNECTOR
            moneyCountKeywords.any { lower.contains(it) } -> EditorialWidgetType.MONEY_COUNT_UP
            timelineHabitKeywords.any { lower.contains(it) } -> EditorialWidgetType.TIMELINE_CALENDAR_HABIT
            polaroidKeywords.any { lower.contains(it) } -> EditorialWidgetType.TAPED_POLAROID_PHOTO
            staircaseOrbitKeywords.any { lower.contains(it) } -> EditorialWidgetType.STAIRCASE_ORBIT
            stackKeywords.any { lower.contains(it) } -> EditorialWidgetType.STAGGERED_STACK
            else -> EditorialWidgetType.STAGGERED_STACK
        }
    }

    fun analyzeForEditorial(
        slide: MotionSlide,
        fallbackIndex: Int = 0
    ): DetectionResult {
        val widget = detectWidgetType("${slide.text} ${slide.settingDetails}", slide.editorialWidgetType)
        val lower = slide.text.lowercase()

        val subHeader = slide.editorialSubHeader.ifBlank {
            when (widget) {
                EditorialWidgetType.VS_BALANCE_SCALE -> "তুলনা ও বিশ্লেষণ"
                EditorialWidgetType.STAGGERED_STACK -> "মূল পয়েন্টসমূহ"
                EditorialWidgetType.STAIRCASE_ORBIT -> "ধাপে ধাপে উন্নতি"
                EditorialWidgetType.TIMELINE_CALENDAR_HABIT -> "সময় ও অভ্যাস"
                EditorialWidgetType.MONEY_COUNT_UP -> "সংখ্যা ও হিসাব"
                EditorialWidgetType.AI_CHAT_TERMINAL -> "এআই প্রম্পট ল্যাব"
                EditorialWidgetType.TAPED_POLAROID_PHOTO -> "বাস্তব উদাহরণ"
                EditorialWidgetType.WARNING_STAMP_BAN -> "সতর্কতা ও সংশোধন"
                EditorialWidgetType.EQUATION_CONNECTOR -> "সমাধানের সূত্র"
                EditorialWidgetType.AUTO -> "ভিজ্যুয়াল স্টোরি"
            }
        }

        val words = slide.text
            .replace(Regex("""[।,!?;:'"()\[\]{}]"""), " ")
            .split(Regex("""\s+"""))
            .filter { it.length >= 2 }
        val highlight = slide.editorialHighlightWord.ifBlank {
            words.lastOrNull() ?: "ফলাফল"
        }

        val stamp = slide.editorialStampLabel.ifBlank {
            when {
                lower.contains("মুখস্থ") -> "মুখস্থ!"
                lower.contains("নিষেধ") || lower.contains("বন্ধ") -> "নিষেধ!"
                widget == EditorialWidgetType.WARNING_STAMP_BAN -> "ভুল!"
                widget == EditorialWidgetType.TAPED_POLAROID_PHOTO -> slide.cartoonNameTag.ifBlank { "বাস্তব দৃশ্য #${toBengaliDigits(fallbackIndex + 1)}" }
                else -> ""
            }
        }

        val emoji = when (widget) {
            EditorialWidgetType.VS_BALANCE_SCALE -> "⚖️"
            EditorialWidgetType.STAGGERED_STACK -> "🗂️"
            EditorialWidgetType.STAIRCASE_ORBIT -> "🚀"
            EditorialWidgetType.TIMELINE_CALENDAR_HABIT -> "📅"
            EditorialWidgetType.MONEY_COUNT_UP -> "📊"
            EditorialWidgetType.AI_CHAT_TERMINAL -> "💻"
            EditorialWidgetType.TAPED_POLAROID_PHOTO -> "📸"
            EditorialWidgetType.WARNING_STAMP_BAN -> "🚫"
            EditorialWidgetType.EQUATION_CONNECTOR -> "🧠"
            EditorialWidgetType.AUTO -> "✨"
        }

        val sfx = when (widget) {
            EditorialWidgetType.VS_BALANCE_SCALE -> SfxCueType.WHIP_PAN_SWOOSH
            EditorialWidgetType.STAGGERED_STACK -> SfxCueType.BUBBLE_POP
            EditorialWidgetType.STAIRCASE_ORBIT -> SfxCueType.ZOOM_IN_SWEEP
            EditorialWidgetType.TIMELINE_CALENDAR_HABIT -> SfxCueType.PAPER_FLICK
            EditorialWidgetType.MONEY_COUNT_UP -> SfxCueType.CASH_REGISTER_DING
            EditorialWidgetType.AI_CHAT_TERMINAL -> SfxCueType.KEYBOARD_TAP
            EditorialWidgetType.TAPED_POLAROID_PHOTO -> SfxCueType.CAMERA_SHUTTER
            EditorialWidgetType.WARNING_STAMP_BAN -> SfxCueType.ERROR_BUZZER
            EditorialWidgetType.EQUATION_CONNECTOR -> SfxCueType.SPARKLE_DING
            EditorialWidgetType.AUTO -> SfxCueType.FAST_AIR_WHOOSH
        }

        return DetectionResult(
            widgetType = widget,
            subHeader = subHeader,
            highlightWord = highlight,
            stampLabel = stamp,
            suggestedEmoji = emoji,
            suggestedSfx = sfx
        )
    }

    /** Splits a slide's headline into 2–4 clean spoken clauses so active focus follows audio time. */
    fun extractTalkingPoints(text: String, maxPoints: Int = 4): List<String> {
        val raw = text.trim()
        if (raw.isEmpty()) return listOf("মূল বক্তব্য")
        val splitParts = raw.split(Regex("""[,।;:\n•\-—]+"""))
            .map { it.trim() }
            .filter { it.length >= 3 }
        if (splitParts.size >= 2) return splitParts.take(maxPoints)

        val words = raw.split(Regex("""\s+""")).filter { it.isNotBlank() }
        if (words.size <= 3) return listOf(raw)
        val chunkCount = if (words.size >= 9) 3 else 2
        val chunkSize = ((words.size + chunkCount - 1) / chunkCount).coerceAtLeast(1)
        return words.chunked(chunkSize).map { it.joinToString(" ") }.take(maxPoints)
    }

    /** Parses first meaningful integer/decimal value from Bengali or English digits for Count-Up cards. */
    fun extractTargetNumber(text: String, fallback: Long = 100L): Long {
        val normalized = text.map { ch ->
            when (ch) {
                '০' -> '0'; '১' -> '1'; '২' -> '2'; '৩' -> '3'; '৪' -> '4'
                '৫' -> '5'; '৬' -> '6'; '৭' -> '7'; '৮' -> '8'; '৯' -> '9'
                else -> ch
            }
        }.joinToString("").replace(",", "")
        val match = Regex("""\d{1,9}""").find(normalized)?.value?.toLongOrNull()
        return match?.takeIf { it > 0L } ?: fallback
    }
}
