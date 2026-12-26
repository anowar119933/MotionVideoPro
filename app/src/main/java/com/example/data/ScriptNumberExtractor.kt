package com.example.data

/**
 * Centralized, rock-solid Bengali & English number, step/rank, money counter,
 * search-query, and form-field extractor.
 *
 * Fixes the "wrong/shuffled step number" bug:
 * - Recognizes digits (`1`, `১`, `01`, `০১`), ordinals (`১ম`, `২য়`, `1st`, `2nd`),
 *   spoken Bengali words (`এক`, `দুই`, `তিন`, `চার`, `পাঁচ`, `প্রথম`, `দ্বিতীয়`, `তৃতীয়`...),
 *   and prefixed labels (`ধাপ ২`, `মাস ৩`, `দিন ০১`, `পয়েন্ট ৪`, `Step 3`, `#5`).
 * - Returns "" when NO step number is actually spoken (NEVER invents a wrong `index + 1`!).
 */
data class ExtractedCounter(
    val value: Long,
    val prefix: String,
    val suffix: String,
    val displayLabel: String
)

data class ExtractedFormField(
    val label: String,
    val value: String,
    val isMasked: Boolean = false
)

object ScriptNumberExtractor {

    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private val spokenWordToInt: List<Pair<List<String>, Int>> = listOf(
        listOf("প্রথম", "এক নম্বর", "এক নাম্বার", "১ নম্বর", "১ নাম্বার", "নম্বর ১", "১ম", "1st", "number one", "first", "step one", "step 1", "দিন ১", "দিন ০১", "day 1", "মাস ১", "মাস ০১", "month 1") to 1,
        listOf("দ্বিতীয়", "দ্বিতীয়", "দুই নম্বর", "দুই নাম্বার", "২ নম্বর", "২ নাম্বার", "নম্বর ২", "২য়", "২য়", "2nd", "number two", "second", "step two", "step 2", "দিন ২", "দিন ০২", "day 2", "মাস ২", "মাস ০২", "month 2") to 2,
        listOf("তৃতীয়", "তৃতীয়", "তিন নম্বর", "তিন নাম্বার", "৩ নম্বর", "৩ নাম্বার", "নম্বর ৩", "৩য়", "৩য়", "3rd", "number three", "third", "step three", "step 3", "দিন ৩", "দিন ০৩", "day 3", "মাস ৩", "মাস ০৩", "month 3") to 3,
        listOf("চতুর্থ", "চার নম্বর", "চার নাম্বার", "৪ নম্বর", "৪ নাম্বার", "নম্বর ৪", "৪র্থ", "4th", "number four", "fourth", "step four", "step 4", "দিন ৪", "দিন ০৪", "day 4", "মাস ৪", "মাস ০৪", "month 4") to 4,
        listOf("পঞ্চম", "পাঁচ নম্বর", "পাঁচ নাম্বার", "পাচ নম্বর", "৫ নম্বর", "৫ নাম্বার", "নম্বর ৫", "৫ম", "5th", "number five", "fifth", "step five", "step 5", "দিন ৫", "দিন ০৫", "day 5", "মাস ৫", "মাস ০৫", "month 5") to 5,
        listOf("ষষ্ঠ", "ছয় নম্বর", "ছয় নম্বর", "৬ নম্বর", "৬ নাম্বার", "৬ষ্ঠ", "6th", "number six", "sixth", "step 6") to 6,
        listOf("সপ্তম", "সাত নম্বর", "৭ নম্বর", "৭ নাম্বার", "৭ম", "7th", "number seven", "seventh", "step 7") to 7,
        listOf("অষ্টম", "আট নম্বর", "৮ নম্বর", "৮ নাম্বার", "৮ম", "8th", "number eight", "eighth", "step 8") to 8,
        listOf("নবম", "নয় নম্বর", "নয় নম্বর", "৯ নম্বর", "৯ নাম্বার", "৯ম", "9th", "number nine", "ninth", "step 9") to 9,
        listOf("দশম", "দশ নম্বর", "১০ নম্বর", "১০ নাম্বার", "১০ম", "10th", "number ten", "tenth", "step 10") to 10
    )

    private val leadingDigitRegex = Regex("""^\s*(?:\[[^\]]*]\s*)*([0-9০-৯]{1,2})\s*[.):\-–—]\s*""")
    private val labeledDigitRegex = Regex(
        """(?:ধাপ|পয়েন্ট|পয়েন্ট|পর্ব|সিন|দৃশ্য|মাস|দিন|টুল|ওয়েবসাইট|ওয়েবসাইট|টিপস|নম্বর|নাম্বার|নং|step|part|day|month|tip|point|number|no\.?|site|#)\s*[:\-]?\s*([0-9০-৯]{1,2})""",
        RegexOption.IGNORE_CASE
    )
    private val trailingOrdinalRegex = Regex("""([0-9০-৯]{1,2})\s*(?:নম্বর|নাম্বার|তম|নং|ম|য়|য়|র্থ|ষ্ঠ|st|nd|rd|th)""", RegexOption.IGNORE_CASE)
    private val totalCountRegex = Regex(
        """([0-9০-৯]{1,2}|তিন|চার|পাঁচ|পাচ|ছয়|ছয়|সাত|আট|নয়|নয়|দশ)\s*(?:টি|টা|খানা)?\s*(?:ওয়েবসাইট|ওয়েবসাইট|টুলস|টুল|প্রম্পট|ধাপ|উপায়|উপায়|টিপস|নিয়ম|নিয়ম|মাস|সিন|ব্যবসা|আইডিয়া|আইডিয়া|websites?|tools?|prompts?|steps?|tips?|months?|ideas?)""",
        RegexOption.IGNORE_CASE
    )

    fun toEnglishDigits(raw: String): String {
        val sb = StringBuilder(raw.length)
        raw.forEach { ch ->
            val idx = bnDigits.indexOf(ch)
            if (idx >= 0) sb.append(('0' + idx)) else sb.append(ch)
        }
        return sb.toString()
    }

    fun toBengaliDigits(raw: String): String {
        val sb = StringBuilder(raw.length)
        raw.forEach { ch ->
            if (ch in '0'..'9') sb.append(bnDigits[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }

    private fun wordToSmallInt(w: String): Int? = when (w.trim().lowercase()) {
        "এক", "one" -> 1
        "দুই", "two" -> 2
        "তিন", "three" -> 3
        "চার", "four" -> 4
        "পাঁচ", "পাচ", "five" -> 5
        "ছয়", "ছয়", "six" -> 6
        "সাত", "seven" -> 7
        "আট", "eight" -> 8
        "নয়", "নয়", "nine" -> 9
        "দশ", "ten" -> 10
        else -> toEnglishDigits(w).toIntOrNull()
    }

    /**
     * Extracts ONLY an explicitly spoken or written step/rank number (1..30) as Bengali digits ("১", "২"...).
     * Returns "" when the slide mentions NO step/rank number (never fabricates a wrong index!).
     */
    fun extractStepNumber(text: String, zeroPad: Boolean = false): String {
        val num = extractStepInt(text) ?: return ""
        val raw = if (zeroPad && num in 1..9) "0$num" else num.toString()
        return toBengaliDigits(raw)
    }

    fun extractStepInt(text: String): Int? {
        val clean = text.replace(Regex("""\[[0-9০-৯]{1,2}:[0-9০-৯]{2}(?::[0-9০-৯]{2})?(?:\s*[-–—]\s*[0-9০-৯]{1,2}:[0-9০-৯]{2}(?::[0-9০-৯]{2})?)?]"""), " ")
            .replace(Regex("""\[[^\]]*]"""), " ")
            .trim()
        if (clean.isEmpty()) return null
        val lower = clean.lowercase()

        // 1. Strict leading list number ("1. ...", "২) ...", "03: ...")
        leadingDigitRegex.find(clean)?.groupValues?.getOrNull(1)?.let { d ->
            val v = toEnglishDigits(d).toIntOrNull()
            if (v != null && v in 1..99) return v
        }

        // 2. Spoken Bengali/English ordinals & "এক নম্বর", "দ্বিতীয়", "ধাপ ১", "মাস ৩"
        for ((phrases, num) in spokenWordToInt) {
            if (phrases.any { p ->
                    if (p.all { it.code < 128 }) {
                        Regex("""(?<![a-z0-9])${Regex.escape(p)}(?![a-z0-9])""").containsMatchIn(lower)
                    } else {
                        lower.contains(p)
                    }
                }) {
                return num
            }
        }

        // 3. Labeled digit ("ধাপ 4", "Step 2", "#5", "দিন 01")
        labeledDigitRegex.find(clean)?.groupValues?.getOrNull(1)?.let { d ->
            val v = toEnglishDigits(d).toIntOrNull()
            if (v != null && v in 1..99) return v
        }

        // 4. Trailing ordinal ("৪ নম্বর", "3rd", "5তম") — skip time/money like "৩০ মিনিট", "৩ লাখ"
        trailingOrdinalRegex.find(clean)?.let { m ->
            val after = clean.substring(m.range.last + 1).take(12).lowercase()
            if (!listOf("মিনিট", "ঘণ্টা", "ঘন্টা", "সেকেন্ড", "বছর", "টাকা", "লাখ", "হাজার", "কোটি", "%").any { after.contains(it) }) {
                val v = toEnglishDigits(m.groupValues[1]).toIntOrNull()
                if (v != null && v in 1..99) return v
            }
        }

        return null
    }

    /** Detects total item count like "৫টি প্রম্পট", "3 websites", "১০টা নিয়ম". */
    fun extractTotalCount(text: String, fallback: Int = 0): Int {
        val m = totalCountRegex.find(text.lowercase()) ?: return fallback
        val token = m.groupValues[1]
        val v = wordToSmallInt(token)
        return if (v != null && v in 2..12) v else fallback
    }

    /** Extracts a target money/metric value (handles লাখ/হাজার/কোটি/k/M/%/৳/$). */
    fun extractMoneyOrMetricCounter(text: String): ExtractedCounter? {
        val clean = text.replace(Regex("""\[[^\]]*]"""), " ")
        val rx = Regex("""(৳|\$|tk\.?)?\s*([0-9০-৯][0-9০-৯,]*(?:\.[0-9০-৯]+)?|এক|দুই|তিন|চার|পাঁচ|দশ)\s*(কোটি|লাখ|লক্ষ|হাজার|crore|lakh|lac|thousand|k|m|%|শতাংশ|ভাগ|টাকা|ডলার|জন|ফলোয়ার|ফলোয়ার)?""", RegexOption.IGNORE_CASE)
        var best: ExtractedCounter? = null
        var bestScore = -1
        rx.findAll(clean).forEach { m ->
            val sym = m.groupValues[1].trim()
            val numStr = toEnglishDigits(m.groupValues[2].replace(",", ""))
            val baseDouble = numStr.toDoubleOrNull() ?: wordToSmallInt(numStr)?.toDouble() ?: return@forEach
            val unit = m.groupValues[3].trim().lowercase()
            var score = 0
            if (sym.isNotEmpty()) score += 4
            val mult = when (unit) {
                "কোটি", "crore" -> { score += 5; 10_000_000.0 }
                "লাখ", "লক্ষ", "lakh", "lac" -> { score += 5; 100_000.0 }
                "হাজার", "thousand", "k" -> { score += 4; 1_000.0 }
                "m" -> { score += 4; 1_000_000.0 }
                "টাকা", "ডলার", "%", "শতাংশ", "ভাগ", "ফলোয়ার", "ফলোয়ার" -> { score += 3; 1.0 }
                else -> 1.0
            }
            val finalVal = (baseDouble * mult).toLong()
            if (finalVal <= 0L) return@forEach
            if (finalVal >= 100L) score += 2
            if (score > bestScore) {
                bestScore = score
                val prefix = when {
                    sym.contains("৳") || unit == "টাকা" || unit in listOf("লাখ", "লক্ষ", "কোটি", "হাজার") -> "৳"
                    sym.contains("$") || unit == "ডলার" -> "$"
                    else -> ""
                }
                val suffix = when {
                    unit in listOf("%", "শতাংশ", "ভাগ") -> "%"
                    unit in listOf("জন") -> " জন"
                    unit in listOf("ফলোয়ার", "ফলোয়ার") -> " ফলোয়ার"
                    else -> ""
                }
                val formatted = formatIndianNumberBn(finalVal)
                best = ExtractedCounter(finalVal, prefix, suffix, "$prefix$formatted$suffix")
            }
        }
        return best
    }

    fun formatIndianNumberBn(value: Long): String {
        val s = value.toString()
        if (s.length <= 3) return toBengaliDigits(s)
        val last3 = s.takeLast(3)
        val rest = s.dropLast(3)
        val groups = mutableListOf<String>()
        var i = rest.length
        while (i > 0) {
            val start = (i - 2).coerceAtLeast(0)
            groups.add(0, rest.substring(start, i))
            i = start
        }
        return toBengaliDigits(groups.joinToString(",") + "," + last3)
    }

    /**
     * Extracts search/command query text directly from the user's script so the browser/AI search box
     * types the USER's real words (never hardcoded dummy text!).
     */
    fun extractSearchQuery(text: String, explicitHint: String = ""): String {
        if (explicitHint.isNotBlank()) return explicitHint.trim().take(54)
        val clean = text.replace(Regex("""\[[^\]]*]"""), " ").trim()

        // Slash command e.g. /Viral Idea, /hook, /script
        Regex("""/[A-Za-z][A-Za-z0-9 _\-]{1,26}""").find(clean)?.let { return it.value.trim() }
        // Quoted query ("..." or “...” or '...')
        Regex("""["“'‘]([^"”'’]{3,52})["”'’]""").find(clean)?.groupValues?.getOrNull(1)?.let { return it.trim() }
        // Domain name e.g. claude.ai, facebook.com
        Regex("""\b([a-z0-9\-]+\.(?:ai|com|app|dev|org|net|io|bd))\b""", RegexOption.IGNORE_CASE).find(clean)?.let {
            return it.groupValues[1].lowercase()
        }
        // Bengali search/write phrase extraction
        val triggerRx = Regex("""(?:লিখো|লিখুন|লিখলাম|লিখে\s*খুঁজুন|খুঁজুন|সার্চ\s*করুন|সার্চ\s*দাও|জিজ্ঞেস\s*করো|বোলো|বলো|সার্চ)\s*[:\-–—]?\s*(.{3,52})""")
        triggerRx.find(clean)?.groupValues?.getOrNull(1)?.let { raw ->
            return raw.replace(Regex("""[।!?]+.*$"""), "").trim().take(48)
        }
        return clean.replace(leadingDigitRegex, "").replace(Regex("""[।!?]+"""), " ").trim().take(42)
    }

    /**
     * Extracts live form-fill fields from `[form:Label=Value; Label2=Value2]` OR from
     * script keywords (email, password, name, phone, address, link).
     */
    fun extractFormFields(text: String, explicitHint: String = ""): List<ExtractedFormField> {
        if (explicitHint.isNotBlank()) {
            val parsed = explicitHint.split(Regex("[;|]+")).mapNotNull { chunk ->
                val parts = chunk.split("=", ":", limit = 2).map { it.trim() }
                when {
                    parts.size == 2 && parts[0].isNotBlank() ->
                        ExtractedFormField(parts[0], parts[1], parts[0].lowercase().let { it.contains("pass") || it.contains("পাস") || it.contains("pin") || it.contains("otp") })
                    parts[0].isNotBlank() -> ExtractedFormField(parts[0], "...", false)
                    else -> null
                }
            }
            if (parsed.isNotEmpty()) return parsed.take(4)
        }

        val lower = text.lowercase()
        val emailFound = Regex("""[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}""").find(text)?.value
        val phoneFound = Regex("""(?:\+?880|01)[0-9০-৯\-\s]{7,13}""").find(text)?.value
        val fields = mutableListOf<ExtractedFormField>()
        if (lower.contains("নাম") || lower.contains("name")) {
            fields.add(ExtractedFormField("নাম / Name", "আপনার নাম লিখুন", false))
        }
        if (emailFound != null || lower.contains("ইমেইল") || lower.contains("জিমেইল") || lower.contains("email") || lower.contains("gmail")) {
            fields.add(ExtractedFormField("Email", emailFound ?: "name@example.com", false))
        }
        if (lower.contains("পাসওয়ার্ড") || lower.contains("পাসওয়ার্ড") || lower.contains("password") || lower.contains("পিন")) {
            fields.add(ExtractedFormField("Password", "••••••••••", true))
        }
        if (phoneFound != null || lower.contains("ফোন") || lower.contains("নম্বর") || lower.contains("নাম্বার") || lower.contains("phone")) {
            fields.add(ExtractedFormField("Phone", phoneFound ?: "01XXX-XXXXXX", false))
        }
        if (lower.contains("ঠিকানা") || lower.contains("address")) {
            fields.add(ExtractedFormField("ঠিকানা", "ঢাকা, বাংলাদেশ", false))
        }
        if (fields.isEmpty()) {
            val phrases = Aurora2027MotionCatalog.extractBulletPhrases(text, maxCount = 3)
            phrases.forEachIndexed { idx, p ->
                fields.add(ExtractedFormField("ধাপ ${toBengaliDigits((idx + 1).toString())}", p.take(28), false))
            }
        }
        return fields.take(4)
    }
}
