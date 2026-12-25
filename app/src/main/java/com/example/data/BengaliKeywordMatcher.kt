package com.example.data

import java.util.concurrent.ConcurrentHashMap

/**
 * Shared whole-word keyword matcher for Bengali & English scripts.
 * Prevents short tokens (like "চা", "আম", "ফল", "মল", "কার", "বাস", "মা", "বর", "বল", "লেন",
 * "tea", "car", "bus", "plane", "jet", "ma") from falsely matching inside unrelated words
 * (such as "চাচা", "বাঁচান", "আমি", "আমার", "সফল", "জামাল", "অন্ধকার", "কারণ", "বাসা",
 * "অপমান", "খবর", "বলে", "বলেন", "teacher", "business", "career").
 */
object BengaliKeywordMatcher {

    private val strictCache = ConcurrentHashMap<String, Regex>()
    private val prefixCache = ConcurrentHashMap<String, Regex>()

    private fun isBengaliChar(ch: Char): Boolean = ch in '\u0980'..'\u09FF'

    /**
     * Exact/strict whole-word check for both ASCII and Bengali keywords.
     * Rejects match if preceded OR followed by a word letter (ASCII or Bengali).
     */
    fun containsStrictWord(lowerText: String, rawKeyword: String): Boolean {
        val kw = rawKeyword.trim().lowercase()
        if (kw.isEmpty() || !lowerText.contains(kw)) return false
        val isAscii = kw.all { it.code < 128 }
        val regex = strictCache.getOrPut(kw) {
            if (isAscii) {
                Regex("""\b${Regex.escape(kw)}\b""")
            } else {
                Regex("""(?<![\u0980-\u09FF\p{L}\p{N}])${Regex.escape(kw)}(?![\u0980-\u09FF\p{L}\p{N}])""")
            }
        }
        return regex.containsMatchIn(lowerText)
    }

    /**
     * Smart Bengali/English match:
     * - ASCII keywords always require `\b...\b` boundaries.
     * - Multi-word phrases (containing space) allow direct match after trimming boundaries.
     * - Short single Bengali words (length <= 3) require BOTH leading and trailing boundaries.
     * - Longer Bengali words (length >= 4) require a leading boundary while allowing natural
     *   Bengali suffixes at the end (e.g., "হাসপাতালে", "হাসপাতালের", "ডাক্তারকে", "চাচাকে").
     */
    fun containsSmartWord(lowerText: String, rawKeyword: String): Boolean {
        val kw = rawKeyword.trim().lowercase()
        if (kw.isEmpty() || !lowerText.contains(kw)) return false
        if (kw.contains(' ')) {
            val regex = strictCache.getOrPut("phrase::$kw") {
                val pattern = kw.split(Regex("""\s+""")).joinToString("""\s+""") { Regex.escape(it) }
                Regex("""(?<![\u0980-\u09FF\p{L}\p{N}])$pattern(?![\u0980-\u09FF\p{L}\p{N}])""")
            }
            if (regex.containsMatchIn(lowerText)) return true
            // Fallback for Bengali multi-word phrases with natural suffixes on the last word
            val suffixRegex = prefixCache.getOrPut("phrase_pre::$kw") {
                val pattern = kw.split(Regex("""\s+""")).joinToString("""\s+""") { Regex.escape(it) }
                Regex("""(?<![\u0980-\u09FF\p{L}\p{N}])$pattern""")
            }
            val lastWord = kw.substringAfterLast(' ')
            return lastWord.any { isBengaliChar(it) } && lastWord.length >= 4 && suffixRegex.containsMatchIn(lowerText)
        }
        val isAscii = kw.all { it.code < 128 }
        if (isAscii) {
            return containsStrictWord(lowerText, kw)
        }
        // Short Bengali tokens (<= 3 chars) must match as standalone words
        if (kw.length <= 3 && kw.any { isBengaliChar(it) }) {
            return containsStrictWord(lowerText, kw)
        }
        val regex = prefixCache.getOrPut(kw) {
            Regex("""(?<![\u0980-\u09FF\p{L}\p{N}])${Regex.escape(kw)}""")
        }
        return regex.containsMatchIn(lowerText)
    }
}
