package com.example.graphics

import com.example.data.VerdictType
import com.example.graphics.brta.BrtaAssetSpec
import com.example.graphics.brta.BrtaUnifiedAssetCatalog
import com.example.graphics.politics.PoliticsAssetSpec
import com.example.graphics.politics.PoliticsUnifiedAssetCatalog
import com.example.graphics.cyber_mfs.CyberMfsAssetId
import com.example.graphics.cyber_mfs.CyberMfsAssetSpec
import com.example.graphics.cyber_mfs.CyberMfsUnifiedAssetCatalog
import com.example.graphics.career2027.Career2027AssetSpec
import com.example.graphics.career2027.Career2027UnifiedAssetCatalog
import com.example.graphics.cashflow.CashflowAssetCatalog
import com.example.graphics.cashflow.CashflowAssetSpec

/**
 * Unified icon model spanning both:
 * - Tech icons (123 handcrafted icons across 8 tech categories)
 * - Universal icons (164 handcrafted icons across Animals & Birds, Vehicles,
 *   Social Media, Mobile Banking & Banks, People/Roles/Emotions, Election & Symbols,
 *   and Daily Life/Docs/Editorial)
 */
sealed class MatchedIcon {
    abstract val key: String
    abstract val badgeText: String
    abstract val motion: TechIconMotion
    abstract val topHex: Int
    abstract val bottomHex: Int
    abstract val glowHex: Int
    abstract val rimHex: Int

    data class Tech(val spec: TechIconSpec) : MatchedIcon() {
        override val key: String get() = "tech_${spec.id.name}"
        override val badgeText: String get() = spec.badgeText
        override val motion: TechIconMotion get() = spec.motion
        override val topHex: Int get() = spec.topHex
        override val bottomHex: Int get() = spec.bottomHex
        override val glowHex: Int get() = spec.glowHex
        override val rimHex: Int get() = spec.rimHex
    }

    data class Universal(val spec: UniversalIconSpec) : MatchedIcon() {
        override val key: String get() = "uni_${spec.id.name}"
        override val badgeText: String get() = spec.badgeText
        override val motion: TechIconMotion get() = spec.motion
        override val topHex: Int get() = spec.topHex
        override val bottomHex: Int get() = spec.bottomHex
        override val glowHex: Int get() = spec.glowHex
        override val rimHex: Int get() = spec.rimHex
    }

    data class Brta(val spec: BrtaAssetSpec) : MatchedIcon() {
        override val key: String get() = "brta_${spec.id.name}"
        override val badgeText: String get() = spec.badgeText
        override val motion: TechIconMotion get() = spec.motion
        override val topHex: Int get() = spec.folder.topHex
        override val bottomHex: Int get() = spec.folder.bottomHex
        override val glowHex: Int get() = spec.folder.glowHex
        override val rimHex: Int get() = spec.folder.rimHex
    }

    data class Politics(val spec: PoliticsAssetSpec) : MatchedIcon() {
        override val key: String get() = "pol_${spec.id.name}"
        override val badgeText: String get() = spec.badgeText
        override val motion: TechIconMotion get() = spec.motion
        override val topHex: Int get() = spec.folder.topHex
        override val bottomHex: Int get() = spec.folder.bottomHex
        override val glowHex: Int get() = spec.folder.glowHex
        override val rimHex: Int get() = spec.folder.rimHex
    }

    data class CyberMfs(val spec: CyberMfsAssetSpec) : MatchedIcon() {
        override val key: String get() = "cmfs_${spec.id.name}"
        override val badgeText: String get() = spec.badgeText
        override val motion: TechIconMotion get() = spec.motion
        override val topHex: Int get() = spec.topHex
        override val bottomHex: Int get() = spec.bottomHex
        override val glowHex: Int get() = spec.glowHex
        override val rimHex: Int get() = spec.folder.rimHex
    }

    data class Career2027(val spec: Career2027AssetSpec) : MatchedIcon() {
        override val key: String get() = "c27_${spec.id.name}"
        override val badgeText: String get() = spec.badgeText
        override val motion: TechIconMotion get() = spec.motion
        override val topHex: Int get() = spec.topHex
        override val bottomHex: Int get() = spec.bottomHex
        override val glowHex: Int get() = spec.glowHex
        override val rimHex: Int get() = spec.rimHex
    }

    data class Cashflow(val spec: CashflowAssetSpec) : MatchedIcon() {
        override val key: String get() = "cf_${spec.id.name}"
        override val badgeText: String get() = spec.badgeText
        override val motion: TechIconMotion get() = spec.motion
        override val topHex: Int get() = spec.folder.topHex
        override val bottomHex: Int get() = spec.folder.bottomHex
        override val glowHex: Int get() = spec.folder.glowHex
        override val rimHex: Int get() = spec.folder.rimHex
    }
}

/**
 * High-precision Bengali + English script-to-icon auto-matcher.
 * - Normalizes Bengali nukta variants (য়/য়, ড়/ড়, ঢ়/ঢ়) and strips ZWJ/ZWNJ.
 * - Enforces word boundaries on short English & Bengali words so unrelated substrings never collide.
 * - Disambiguates multi-meaning words (e.g., নৌকা vehicle vs election symbol, ঘড়ি clock vs election vs smartwatch,
 *   মাইক election megaphone vs studio condenser mic, রকেট mobile banking vs space).
 * - Never falls back to random unrelated tech icons on generic sentences.
 */
object SmartIconMatcher {

    private data class Candidate(
        val icon: MatchedIcon,
        val normalizedKeywords: List<String>,
        val isUniversal: Boolean
    )

    private val MULTI_SPACE_REGEX = Regex("\\s+")

    fun warmUp() {
        // Forces lazy normalization of all 473 icon keyword lists on a background thread
        allCandidates.size
    }

    private val allCandidates: List<Candidate> by lazy {
        val list = ArrayList<Candidate>(
            CashflowAssetCatalog.allSpecs.size +
                Career2027UnifiedAssetCatalog.allSpecs.size +
                CyberMfsUnifiedAssetCatalog.allSpecs.size +
                PoliticsUnifiedAssetCatalog.allSpecs.size +
                BrtaUnifiedAssetCatalog.allSpecs.size +
                UniversalIconCatalog.allSpecs.size +
                PremiumTechIconCatalog.allSpecs.size
        )
        // CASHFLOW channel Business, AI Tools, Marketing, SEO & Creator assets (45)
        for (cf in CashflowAssetCatalog.allSpecs) {
            list.add(Candidate(MatchedIcon.Cashflow(cf), cf.keywords.map { normalize(it) }, isUniversal = true))
        }
        // Online Career & 2027 Guide (62) registered next for instant keyword auto-detection
        for (c27 in Career2027UnifiedAssetCatalog.allSpecs) {
            list.add(Candidate(MatchedIcon.Career2027(c27), c27.keywords.map { normalize(it) }, isUniversal = true))
        }
        // Cyber/MFS 4-folder assets (19) registered next so bKash/Nagad/Rocket/Hacking/OTP/Calls win immediately
        for (cm in CyberMfsUnifiedAssetCatalog.allSpecs) {
            list.add(Candidate(MatchedIcon.CyberMfs(cm), cm.keywords.map { normalize(it) }, isUniversal = true))
        }
        // Politics 11-folder assets (57) registered next for accurate political/civic/history matching
        for (pol in PoliticsUnifiedAssetCatalog.allSpecs) {
            list.add(Candidate(MatchedIcon.Politics(pol), pol.keywords.map { normalize(it) }, isUniversal = true))
        }
        // BRTA 5-folder assets registered next so portal screens, exams, traffic signs & road laws win immediately
        for (b in BrtaUnifiedAssetCatalog.allSpecs) {
            list.add(Candidate(MatchedIcon.Brta(b), b.keywords.map { normalize(it) }, isUniversal = true))
        }
        // Universal icons registered next so domain-specific matches (bKash, YouTube, Bus, Cow, Vote, etc.) win ties
        for (u in UniversalIconCatalog.allSpecs) {
            list.add(Candidate(MatchedIcon.Universal(u), u.keywords.map { normalize(it) }, isUniversal = true))
        }
        for (t in PremiumTechIconCatalog.allSpecs) {
            list.add(Candidate(MatchedIcon.Tech(t), t.keywords.map { normalize(it) }, isUniversal = false))
        }
        list
    }

    private val electionContextWords = listOf(
        "ভোট", "নির্বাচন", "ইলেকশন", "প্রতীক", "মার্কা", "প্রার্থী", "ব্যালট", "আওয়ামী", "আওয়ামী",
        "বিএনপি", "bnp", "জামায়াত", "জামায়াত", "জাতীয় পার্টি", "জাতীয় পার্টি", "ইসলামী আন্দোলন",
        "মনোনয়ন", "মনোনয়ন", "জনসভা", "মিছিল", "সিল মারুন", "ভোটকেন্দ্র", "সংসদ", "election", "vote"
    ).map { normalize(it) }

    private val spaceContextWords = listOf(
        "মহাকাশ", "নাসা", "nasa", "উৎক্ষেপণ", "চাঁদ", "মঙ্গল", "স্যাটেলাইট", "space", "orbit", "satellite"
    ).map { normalize(it) }

    private val studioMicWords = listOf(
        "পডকাস্ট", "রেকর্ডিং", "রেকর্ড", "ভয়েসওভার", "ভয়েসওভার", "কনডেন্সার", "স্টুডিও", "podcast", "condenser", "studio", "recording"
    ).map { normalize(it) }

    private val bengaliSuffixes = listOf(
        "গুলো", "গুলি", "দের", "য়ের", "য়েও", "য়েই", "ের", "তে", "কে", "রা", "টা", "টি", "টা", "ও", "ই", "ে", "য়", "র", "ন"
    )

    private val neutralEditorialFallbacks = listOf(
        UniversalIconId.DAY_INFO,
        UniversalIconId.DAY_IDEA_BULB,
        UniversalIconId.DAY_CHECK_RIGHT,
        UniversalIconId.DAY_QUESTION,
        UniversalIconId.DAY_CLOCK,
        UniversalIconId.DAY_TROPHY
    )

    fun normalize(raw: String): String {
        if (raw.isEmpty()) return ""
        val sb = StringBuilder(raw.length)
        var i = 0
        while (i < raw.length) {
            val ch = raw[i]
            // Strip zero-width joiners/non-joiners & BOM
            if (ch == '\u200C' || ch == '\u200D' || ch == '\uFEFF') {
                i++
                continue
            }
            // Canonicalize decomposed Bengali nukta pairs -> single precomposed codepoint
            if (i + 1 < raw.length && raw[i + 1] == '\u09BC') {
                val composed = when (ch) {
                    '\u09AF' -> '\u09DF' // য + ় -> য়
                    '\u09A1' -> '\u09DC' // ড + ় -> ড়
                    '\u09A2' -> '\u09DD' // ঢ + ় -> ঢ়
                    else -> null
                }
                if (composed != null) {
                    sb.append(composed)
                    i += 2
                    continue
                }
            }
            sb.append(ch.lowercaseChar())
            i++
        }
        return sb.toString().replace(MULTI_SPACE_REGEX, " ").trim()
    }

    /**
     * Strict match for hero spotlight & stage corner badge:
     * Returns null when no keyword confidently matches the script text.
     */
    fun matchStrict(text: String): MatchedIcon? {
        val norm = normalize(text)
        if (norm.isBlank()) return null
        val disambiguated = checkDisambiguation(norm, norm)
        if (disambiguated != null) return disambiguated

        val (best, bestScore) = findBest(norm, emptySet(), penalizeUsed = false)
        return if (best != null && bestScore >= 5) best else null
    }

    /**
     * Accurate phrase-level icon resolver for each speech-bubble text box.
     */
    fun matchForPhrase(
        phrase: String,
        slideContext: String,
        verdict: VerdictType = VerdictType.NONE,
        seed: Int = 0,
        usedKeys: Set<String> = emptySet()
    ): MatchedIcon {
        val pNorm = normalize(phrase)
        val cNorm = normalize(slideContext)

        // 0. Phrase-level disambiguation (e.g., নৌকা প্রতীক vs নৌকা, রকেট টাকা vs space, মাইক নির্বাচন vs studio)
        val disPhrase = checkDisambiguation(pNorm, cNorm)
        if (disPhrase != null) return disPhrase

        // 1. Pass 1: Strict match on the exact phrase text (always prioritize accuracy over variety!)
        val (bestPhrase, bestPhraseScore) = findBest(pNorm, usedKeys, penalizeUsed = true)
        if (bestPhrase != null && bestPhraseScore >= 5) return bestPhrase

        // 2. Pass 2: Explicit Right / Wrong verdict badge fallback when phrase has no concrete noun
        if (verdict == VerdictType.RIGHT) {
            return MatchedIcon.Universal(UniversalIconCatalog.get(UniversalIconId.DAY_CHECK_RIGHT))
        }
        if (verdict == VerdictType.WRONG) {
            return MatchedIcon.Universal(UniversalIconCatalog.get(UniversalIconId.DAY_CROSS_WRONG))
        }

        // 3. Pass 3: Strong slide-level context match (if this sentence is a continuation like "এভাবে কাজ করুন")
        val disCtx = checkDisambiguation(cNorm, cNorm)
        if (disCtx != null && disCtx.key !in usedKeys) return disCtx

        val (bestCtx, bestCtxScore) = findBest(cNorm, usedKeys, penalizeUsed = true)
        if (bestCtx != null && bestCtxScore >= 6) return bestCtx

        // 4. Pass 4: Question mark heuristic for conversational questions
        if (phrase.contains("?") || phrase.contains("？")) {
            return MatchedIcon.Universal(UniversalIconCatalog.get(UniversalIconId.DAY_QUESTION))
        }

        // 5. Pass 5: Clean neutral editorial fallback (NEVER a random robot/drone/crypto/EV icon!)
        for (offset in neutralEditorialFallbacks.indices) {
            val cand = UniversalIconCatalog.get(neutralEditorialFallbacks[(seed + offset).mod(neutralEditorialFallbacks.size)])
            val wrapped = MatchedIcon.Universal(cand)
            if (wrapped.key !in usedKeys) return wrapped
        }
        return MatchedIcon.Universal(UniversalIconCatalog.get(neutralEditorialFallbacks[seed.mod(neutralEditorialFallbacks.size)]))
    }

    private fun checkDisambiguation(target: String, fullCtx: String): MatchedIcon? {
        if (target.isBlank()) return null
        val isElection = electionContextWords.any { containsSmart(fullCtx, it) }
        val isSpace = spaceContextWords.any { containsSmart(fullCtx, it) }
        val isStudioMic = studioMicWords.any { containsSmart(fullCtx, it) }

        if (containsSmart(target, normalize("নৌকা"))) {
            return if (isElection) {
                MatchedIcon.Politics(
                    com.example.graphics.politics.PoliticsUnifiedAssetCatalog.get(
                        com.example.graphics.politics.PoliticsAssetId.SYM_AL_BOAT
                    )
                )
            } else {
                MatchedIcon.Universal(UniversalIconCatalog.get(UniversalIconId.VEH_BOAT))
            }
        }
        if (containsSmart(target, normalize("রকেট")) || containsSmart(target, "rocket")) {
            return if (isSpace) {
                MatchedIcon.Tech(PremiumTechIconCatalog.get(TechIconId.SATELLITE))
            } else {
                MatchedIcon.CyberMfs(CyberMfsUnifiedAssetCatalog.get(CyberMfsAssetId.MFS_ROCKET_LOGO))
            }
        }
        if (containsSmart(target, normalize("ঘড়ি")) || containsSmart(target, normalize("ঘড়ি"))) {
            return when {
                containsSmart(target, normalize("স্মার্ট")) -> MatchedIcon.Tech(PremiumTechIconCatalog.get(TechIconId.SMARTWATCH))
                isElection -> MatchedIcon.Universal(UniversalIconCatalog.get(UniversalIconId.ELC_CLOCK_SYMBOL))
                else -> MatchedIcon.Universal(UniversalIconCatalog.get(UniversalIconId.DAY_CLOCK))
            }
        }
        if (containsSmart(target, normalize("মাইক")) && !containsSmart(target, normalize("মাইক্রোফোন"))) {
            return if (isStudioMic) {
                MatchedIcon.Tech(PremiumTechIconCatalog.get(TechIconId.CONDENSER_MIC))
            } else {
                MatchedIcon.Universal(UniversalIconCatalog.get(UniversalIconId.ELC_MEGAPHONE))
            }
        }
        if (containsSmart(target, normalize("অটো")) && !containsSmart(target, normalize("অটোমেশন")) && !containsSmart(target, normalize("অটোমেটিক"))) {
            return MatchedIcon.Universal(UniversalIconCatalog.get(UniversalIconId.VEH_CNG_AUTO))
        }
        if (containsSmart(target, normalize("নগদ"))) {
            return MatchedIcon.CyberMfs(CyberMfsUnifiedAssetCatalog.get(CyberMfsAssetId.MFS_NAGAD_LOGO))
        }
        return null
    }

    private fun findBest(
        normText: String,
        usedKeys: Set<String>,
        penalizeUsed: Boolean
    ): Pair<MatchedIcon?, Int> {
        if (normText.isBlank()) return null to 0
        var best: MatchedIcon? = null
        var bestScore = 0
        for (cand in allCandidates) {
            var score = scoreKeywords(normText, cand.normalizedKeywords)
            if (score <= 0) continue
            // Slight preference for Universal domain icons when score ties (more specific to real-world topics)
            if (cand.isUniversal) score += 1
            // Mild preference for unused icons ONLY when scores are close (never overrides a much better match!)
            if (penalizeUsed && cand.icon.key in usedKeys) score -= 2
            if (score > bestScore) {
                bestScore = score
                best = cand.icon
            }
        }
        return best to bestScore
    }

    private fun scoreKeywords(text: String, keywords: List<String>): Int {
        var total = 0
        var hits = 0
        for (kw in keywords) {
            if (kw.isEmpty()) continue
            if (containsSmart(text, kw)) {
                hits++
                total += when {
                    kw.contains(' ') -> 14 + kw.length.coerceAtMost(10)
                    kw.length >= 6 -> 10
                    kw.length >= 4 -> 8
                    else -> 6
                }
            }
        }
        // Small cap so one icon with many synonyms doesn't drown out a single ultra-specific phrase match
        return if (hits == 0) 0 else total.coerceAtMost(32)
    }

    private fun containsSmart(text: String, kw: String): Boolean {
        if (kw == "?") return text.contains('?') || text.contains('？')
        if (kw == "৳") return text.contains('৳')
        val isAscii = kw.all { it.code < 128 }
        if (isAscii) {
            return if (kw.length <= 4 && !kw.contains(' ')) {
                containsAsciiWord(text, kw)
            } else {
                containsAsciiPhrase(text, kw)
            }
        }
        // Bengali word/phrase matching with boundary & inflection safety
        if (kw.contains(' ') || kw.length >= 5) {
            return text.contains(kw)
        }
        return containsBengaliWord(text, kw)
    }

    private fun containsAsciiWord(text: String, token: String): Boolean {
        var idx = text.indexOf(token)
        while (idx >= 0) {
            val beforeOk = idx == 0 || !text[idx - 1].isLetterOrDigit()
            val end = idx + token.length
            val afterOk = end >= text.length || !text[end].isLetterOrDigit()
            if (beforeOk && afterOk) return true
            idx = text.indexOf(token, idx + 1)
        }
        return false
    }

    private fun containsAsciiPhrase(text: String, phrase: String): Boolean {
        var idx = text.indexOf(phrase)
        while (idx >= 0) {
            val beforeOk = idx == 0 || !text[idx - 1].isLetterOrDigit()
            val end = idx + phrase.length
            val afterOk = end >= text.length || !text[end].isLetterOrDigit()
            if (beforeOk && afterOk) return true
            idx = text.indexOf(phrase, idx + 1)
        }
        return false
    }

    private fun containsBengaliWord(text: String, token: String): Boolean {
        var idx = text.indexOf(token)
        while (idx >= 0) {
            val beforeOk = idx == 0 || isBengaliBoundaryChar(text[idx - 1])
            val end = idx + token.length
            val afterOk = if (end >= text.length || isBengaliBoundaryChar(text[end])) {
                true
            } else {
                // Allow valid Bengali inflectional suffixes (e.g. বাস -> বাসে, বাসের, বাসটি, গরু -> গরুগুলো)
                val rest = text.substring(end)
                bengaliSuffixes.any { suf ->
                    rest.startsWith(suf) && (suf.length >= rest.length || isBengaliBoundaryChar(rest[suf.length]))
                }
            }
            if (beforeOk && afterOk) return true
            idx = text.indexOf(token, idx + 1)
        }
        return false
    }

    private fun isBengaliBoundaryChar(ch: Char): Boolean {
        return ch.isWhitespace() ||
            ch == ',' || ch == '.' || ch == '।' || ch == '!' || ch == '?' || ch == '？' ||
            ch == ':' || ch == ';' || ch == '-' || ch == '—' || ch == '(' || ch == ')' ||
            ch == '"' || ch == '\'' || ch == '/' || ch == '“' || ch == '”' || ch == '‘' || ch == '’'
    }
}
