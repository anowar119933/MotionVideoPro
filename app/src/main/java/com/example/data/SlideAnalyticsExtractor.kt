package com.example.data

import com.example.graphics.MatchedIcon
import com.example.graphics.SmartIconMatcher

/**
 * Trend direction strictly derived from Bengali/English script semantics & numbers.
 */
enum class ScriptTrendDirection(val labelBn: String, val arrow: String, val accentHex: Int) {
    RISING("বৃদ্ধি / উন্নতি", "↗", 0xFF10B981.toInt()),
    FALLING("হ্রাস / পতন", "↘", 0xFFEF4444.toInt()),
    COMPARISON("তুলনা / বিশ্লেষণ", "⇄", 0xFFF59E0B.toInt()),
    NEUTRAL("মূল বিষয়", "●", 0xFF38BDF8.toInt())
}

/**
 * Visual mode chosen for the Character Card Box when Characters are OFF and Logo/Icon is ON.
 * Strictly driven by the active slide's actual text, numbers, percentages, and verdict —
 * never shows unrelated or random scenes.
 */
enum class StageVisualMode {
    PERCENT_GAUGE_AND_TREND,
    BAR_CHART_COMPARISON,
    RISING_FALLING_GRAPH,
    VERDICT_SPLIT_EXPLAINER,
    ICON_FLOW_STORYBOARD
}

data class PhraseIconSlot(
    val index: Int,
    val phrase: String,
    val shortLabel: String,
    val verdict: VerdictType,
    val icon: MatchedIcon,
    val extractedNumber: Float?,
    val displayValueLabel: String?
)

data class SlideVisualAnalysis(
    val mode: StageVisualMode,
    val trend: ScriptTrendDirection,
    val hasBengaliText: Boolean,
    val percentValues: List<Int>,
    val primaryPercent: Int?,
    val secondaryPercent: Int?,
    val metricBadgeText: String,
    val chartTopicLabel: String,
    val phraseSlots: List<PhraseIconSlot>,
    val hasRealNumbers: Boolean,
    val numericBars: List<Pair<String, Float>>
)

/**
 * 100% Offline Script-to-Visual & Graph Data Extractor.
 * Parses exact Bengali (`০-৯`) and English (`0-9`) percentages, currency/amount metrics,
 * growth/decline cues, contrast verdicts, and resolves the EXACT SAME phrase-level
 * MatchedIcon list that appears inside the text slide boxes.
 */
object SlideAnalyticsExtractor {

    private val PERCENT_REGEX = Regex(
        """([0-9০-৯]{1,3}(?:\.[0-9০-৯]+)?)\s*(?:%|শতাংশ|পার্সেন্ট|percent\b)""",
        RegexOption.IGNORE_CASE
    )
    private val CURRENCY_OR_COUNT_REGEX = Regex(
        """(?:(৳|\$|BDT|Tk\.?)\s*([0-9০-৯,]+(?:\.[0-9০-৯]+)?)\s*(হাজার|লাখ|লক্ষ|কোটি|k|m|b)?|([0-9০-৯,]+(?:\.[0-9০-৯]+)?)\s*(হাজার|লাখ|লক্ষ|কোটি|টাকা|ডলার|গুণ|x\b|X\b))""",
        RegexOption.IGNORE_CASE
    )

    private val risingWords = listOf(
        "বেড়েছে", "বেড়েছে", "বাড়ছে", "বাড়ছে", "বাড়ে", "বাড়ে", "বৃদ্ধি", "উন্নতি", "উন্নয়ন", "উন্নয়ন",
        "লাভ", "মুনাফা", "আয় বেড়েছে", "আয় বেড়েছে", "গ্রোথ", "সফল", "সাফল্য", "এগিয়ে", "এগিয়ে",
        "উপরে", "ওপরে", "সর্বোচ্চ", "রেকর্ড", "দ্বিগুণ", "তিনগুণ", "বাড়ান", "বাড়ান", "বাড়ানো", "বাড়ানো",
        "জয়", "বিজয়", "বোনাস", "ইনকাম", "প্লাস",
        "growth", "grow", "increase", "rising", "rise", "up", "profit", "gain", "boost", "success",
        "higher", "record", "double", "improve", "surge", "jump", "win"
    )

    private val fallingWords = listOf(
        "কমেছে", "কমছে", "কমে", "হ্রাস", "পতন", "লোকসান", "ক্ষতি", "ঘাটতি", "নেমে", "নিচে", "সর্বনিম্ন",
        "বন্ধ", "ধস", "মন্দা", "ঋণ", "ব্যর্থ", "ঝুঁকি", "অবক্ষয়", "অবক্ষয়", "হারিয়ে", "হারিয়ে", "খরচ বেড়ে",
        "কমাতে", "কমানো", "মাইনাস",
        "drop", "fall", "falling", "decrease", "decline", "loss", "down", "lower", "crash", "fail",
        "reduce", "reduction", "cut", "risk", "debt", "deficit", "dip", "shrink", "minus"
    )

    private val comparisonWords = listOf(
        "বনাম", "তুলনা", "পার্থক্য", "আগে ও পরে", "আগে-পরে", "অপরদিকে", "তার বদলে", "পাশাপাশি",
        "অনুপাত", "হার", "ভাগ", "অংশ", "কোনটি সেরা", "বাজেট", "পরিসংখ্যান", "রিপোর্ট", "সমীক্ষা",
        "গ্রাফ", "চার্ট", "ডেটা", "ডাটা", "তথ্যচিত্র", "এনালাইসিস", "বিশ্লেষণ",
        "vs", "versus", "compare", "comparison", "difference", "before and after", "ratio", "rate",
        "stats", "statistics", "chart", "graph", "data", "analytics", "report", "survey", "budget",
        "breakdown", "share"
    )

    private val percentFallbackUnitWords = listOf("হার", "শতকরা", "অগ্রগতি", "প্রগ্রেস", "কমপ্লিট", "accuracy", "progress", "score")

    fun normalizeDigitsToAscii(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            sb.append(
                when (ch) {
                    '০' -> '0'; '১' -> '1'; '২' -> '2'; '৩' -> '3'; '৪' -> '4'
                    '৫' -> '5'; '৬' -> '6'; '৭' -> '7'; '৮' -> '8'; '৯' -> '9'
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    fun formatPercent(value: Int, hasBengali: Boolean): String =
        if (hasBengali) "${toBengaliDigits(value)}%" else "$value%"

    fun analyzeSlide(slide: MotionSlide): SlideVisualAnalysis {
        val text = slide.text.trim()
        val combined = "${slide.settingDetails} $text".trim()
        val lower = combined.lowercase()
        val hasBengali = text.any { it in '\u0980'..'\u09FF' }

        // 1. Split phrases and resolve the EXACT SAME MatchedIcon list as drawSpeechBubbleCard!
        val phrases = FactCheckEngine.splitPhrasesForVerdict(text)
        val phraseVerdicts = FactCheckEngine.detectPhraseVerdicts(phrases, slide.factCheckOverride)
        val usedKeys = mutableSetOf<String>()

        val slots = phrases.mapIndexed { idx, phrase ->
            val verdict = phraseVerdicts.getOrElse(idx) { VerdictType.NONE }
            val matchedIcon = SmartIconMatcher.matchForPhrase(
                phrase = phrase,
                slideContext = text,
                verdict = verdict,
                seed = slide.index * 7 + idx,
                usedKeys = usedKeys
            )
            usedKeys.add(matchedIcon.key)

            val pct = extractFirstPercent(phrase)
            val money = if (pct == null) extractFirstMetric(phrase) else null
            val displayVal = when {
                pct != null -> formatPercent(pct, hasBengali)
                money != null -> money.first
                else -> null
            }
            val numVal = when {
                pct != null -> pct.toFloat()
                money != null -> money.second
                else -> null
            }
            PhraseIconSlot(
                index = idx,
                phrase = phrase,
                shortLabel = buildShortLabel(phrase, matchedIcon.badgeText),
                verdict = verdict,
                icon = matchedIcon,
                extractedNumber = numVal,
                displayValueLabel = displayVal
            )
        }

        // 2. Extract exact percentages from the slide text (plus explicit targetPercent if set by user)
        val extractedPercents = PERCENT_REGEX.findAll(text)
            .mapNotNull { m ->
                normalizeDigitsToAscii(m.groupValues[1]).toFloatOrNull()?.toInt()?.coerceIn(0, 100)
            }
            .toMutableList()
        if (extractedPercents.isEmpty() && slide.targetPercent in 1..100) {
            extractedPercents.add(slide.targetPercent)
        }

        // 3. Extract non-percent metrics for comparison bars
        val metricPairs = CURRENCY_OR_COUNT_REGEX.findAll(text).mapNotNull { m ->
            val prefix = m.groupValues[1]
            val numStr = m.groupValues[2].ifBlank { m.groupValues[4] }.replace(",", "")
            val unit = m.groupValues[3].ifBlank { m.groupValues[5] }
            val baseNum = normalizeDigitsToAscii(numStr).toFloatOrNull() ?: return@mapNotNull null
            if (baseNum <= 0f) return@mapNotNull null
            val multiplier = when (unit.lowercase()) {
                "হাজার", "k" -> 1_000f
                "লাখ", "লক্ষ" -> 100_000f
                "কোটি" -> 10_000_000f
                "m" -> 1_000_000f
                "b" -> 1_000_000_000f
                else -> 1f
            }
            val label = buildString {
                if (prefix.isNotBlank()) append(prefix)
                append(m.groupValues[2].ifBlank { m.groupValues[4] })
                if (unit.isNotBlank()) append(" $unit")
            }.trim()
            label to (baseNum * multiplier)
        }.toList()

        // 4. Detect trend direction strictly from script semantics & numeric delta
        val riseHits = risingWords.count { containsCue(lower, it) }
        val fallHits = fallingWords.count { containsCue(lower, it) }
        val compareHits = comparisonWords.count { containsCue(lower, it) }
        val hasNumericDelta = extractedPercents.size >= 2
        val trend = when {
            hasNumericDelta && extractedPercents.last() > extractedPercents.first() -> ScriptTrendDirection.RISING
            hasNumericDelta && extractedPercents.last() < extractedPercents.first() -> ScriptTrendDirection.FALLING
            riseHits > fallHits && riseHits > 0 -> ScriptTrendDirection.RISING
            fallHits > riseHits && fallHits > 0 -> ScriptTrendDirection.FALLING
            compareHits > 0 || metricPairs.size >= 2 -> ScriptTrendDirection.COMPARISON
            else -> ScriptTrendDirection.NEUTRAL
        }

        // 5. Build real grounded numeric bars (ONLY from extracted numbers/percents — never invented!)
        val numericBars: List<Pair<String, Float>> = when {
            extractedPercents.size >= 2 -> {
                extractedPercents.take(4).mapIndexed { idx, pct ->
                    val lbl = slots.getOrNull(idx)?.shortLabel
                        ?: if (idx == 0) (if (hasBengali) "আগে" else "Before")
                        else if (idx == 1 && extractedPercents.size == 2) (if (hasBengali) "পরে" else "After")
                        else (if (hasBengali) "ধাপ ${toBengaliDigits(idx + 1)}" else "Item ${idx + 1}")
                    lbl to pct.toFloat()
                }
            }
            metricPairs.size >= 2 -> {
                metricPairs.take(4).mapIndexed { idx, (rawLbl, rawVal) ->
                    val slotLbl = slots.getOrNull(idx)?.shortLabel
                    val displayLbl = if (slotLbl != null && slotLbl.length <= 12) rawLbl else rawLbl
                    displayLbl to rawVal
                }
            }
            else -> emptyList()
        }

        // 6. Decide exact visual mode — strictly matching the script content!
        val hasRightAndWrong = phraseVerdicts.contains(VerdictType.RIGHT) && phraseVerdicts.contains(VerdictType.WRONG)
        val hasStatIntent = slide.layoutType == SlideLayoutType.DATA_PROGRESS_STATS ||
            compareHits > 0 ||
            percentFallbackUnitWords.any { containsCue(lower, it) }
        val hasTrendIntent = (riseHits > 0 || fallHits > 0) && (
            hasStatIntent ||
                listOf("আয়", "আয়", "ব্যয়", "ব্যয়", "বিক্রি", "বিক্রয়", "বাজার", "দাম", "দর", "শেয়ার", "শেয়ার", "অর্থনীতি", "মুনাফা", "লোকসান", "ব্যবসা", "ইনকাম", "sales", "price", "income", "market", "economy", "revenue", "cost", "stock", "salary").any {
                    containsCue(lower, it)
                }
            )

        val mode = when {
            extractedPercents.isNotEmpty() -> StageVisualMode.PERCENT_GAUGE_AND_TREND
            numericBars.size >= 2 || (hasStatIntent && trend == ScriptTrendDirection.COMPARISON) -> StageVisualMode.BAR_CHART_COMPARISON
            hasTrendIntent -> StageVisualMode.RISING_FALLING_GRAPH
            hasRightAndWrong -> StageVisualMode.VERDICT_SPLIT_EXPLAINER
            else -> StageVisualMode.ICON_FLOW_STORYBOARD
        }

        val primaryPct = extractedPercents.lastOrNull()
        val secondaryPct = if (extractedPercents.size >= 2) extractedPercents.first() else null

        val metricBadge = when {
            secondaryPct != null && primaryPct != null ->
                "${formatPercent(secondaryPct, hasBengali)} → ${formatPercent(primaryPct, hasBengali)}"
            primaryPct != null -> formatPercent(primaryPct, hasBengali)
            metricPairs.isNotEmpty() -> metricPairs.first().first
            slide.counterValue > 0L -> {
                val v = if (hasBengali) toBengaliDigits(slide.counterValue) else slide.counterValue.toString()
                "${slide.counterPrefix}$v${slide.counterSuffix}"
            }
            trend == ScriptTrendDirection.RISING -> if (hasBengali) "↗ বৃদ্ধি পাচ্ছে" else "↗ Rising"
            trend == ScriptTrendDirection.FALLING -> if (hasBengali) "↘ কমছে / ঝুঁকি" else "↘ Declining"
            trend == ScriptTrendDirection.COMPARISON -> if (hasBengali) "⇄ তুলনা" else "⇄ Compare"
            else -> if (hasBengali) "✨ মূল পয়েন্ট" else "✨ Key Point"
        }

        val topicLabel = when {
            mode == StageVisualMode.PERCENT_GAUGE_AND_TREND -> if (hasBengali) "পরিসংখ্যান ও %" else "Live % Stats"
            mode == StageVisualMode.BAR_CHART_COMPARISON -> if (hasBengali) "তুলনামূলক গ্রাফ" else "Comparison Chart"
            mode == StageVisualMode.RISING_FALLING_GRAPH -> when (trend) {
                ScriptTrendDirection.RISING -> if (hasBengali) "গ্রোথ ট্রেন্ড ↗" else "Growth Trend ↗"
                ScriptTrendDirection.FALLING -> if (hasBengali) "পতন / সতর্কতা ↘" else "Drop Alert ↘"
                else -> if (hasBengali) "ট্রেন্ড বিশ্লেষণ" else "Trend Analysis"
            }
            mode == StageVisualMode.VERDICT_SPLIT_EXPLAINER -> if (hasBengali) "ভুল বনাম সঠিক" else "Wrong vs Right"
            else -> slide.highlightedKeywords.firstOrNull()?.take(18)?.takeIf { it.isNotBlank() }
                ?: slots.firstOrNull()?.icon?.badgeText?.takeIf { it.isNotBlank() }
                ?: if (hasBengali) "মোশন এক্সপ্লেইনার" else "Motion Explainer"
        }

        return SlideVisualAnalysis(
            mode = mode,
            trend = trend,
            hasBengaliText = hasBengali,
            percentValues = extractedPercents,
            primaryPercent = primaryPct,
            secondaryPercent = secondaryPct,
            metricBadgeText = metricBadge,
            chartTopicLabel = topicLabel,
            phraseSlots = slots,
            hasRealNumbers = extractedPercents.isNotEmpty() || metricPairs.isNotEmpty(),
            numericBars = numericBars
        )
    }

    private fun extractFirstPercent(phrase: String): Int? =
        PERCENT_REGEX.find(phrase)?.let { m ->
            normalizeDigitsToAscii(m.groupValues[1]).toFloatOrNull()?.toInt()?.coerceIn(0, 100)
        }

    private fun extractFirstMetric(phrase: String): Pair<String, Float>? {
        val m = CURRENCY_OR_COUNT_REGEX.find(phrase) ?: return null
        val prefix = m.groupValues[1]
        val numStr = m.groupValues[2].ifBlank { m.groupValues[4] }.replace(",", "")
        val unit = m.groupValues[3].ifBlank { m.groupValues[5] }
        val baseNum = normalizeDigitsToAscii(numStr).toFloatOrNull() ?: return null
        if (baseNum <= 0f) return null
        val label = buildString {
            if (prefix.isNotBlank()) append(prefix)
            append(m.groupValues[2].ifBlank { m.groupValues[4] })
            if (unit.isNotBlank()) append(" $unit")
        }.trim()
        return label to baseNum
    }

    private fun buildShortLabel(phrase: String, fallbackBadge: String): String {
        val cleaned = phrase
            .replace(Regex("[❌✅✖✔•,:;।!?\"'()\\[\\]]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val words = cleaned.split(" ").filter { it.isNotEmpty() }
        return when {
            words.isEmpty() -> fallbackBadge.take(14)
            words.size == 1 -> words[0].take(14)
            else -> "${words[0]} ${words[1]}".take(16)
        }
    }

    private fun containsCue(lowerText: String, kw: String): Boolean {
        val isAscii = kw.all { it.code < 128 }
        return if (isAscii) {
            Regex("""\b${Regex.escape(kw)}\b""", RegexOption.IGNORE_CASE).containsMatchIn(lowerText)
        } else {
            BengaliKeywordMatcher.containsSmartWord(lowerText, kw)
        }
    }
}
