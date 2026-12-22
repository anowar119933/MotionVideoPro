package com.example.data

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Complete Bangladesh administrative hierarchy:
 * 8 Divisions • 64 Districts • All Upazilas/Thanas • All Metropolitan Thanas
 * Normalized coordinates (x, y) in [0f..1f] match authentic Bangladesh geography.
 */
data class BdThanaEntry(
    val nameBn: String,
    val districtId: String,
    val divisionId: String,
    val isMetroThana: Boolean = false,
    val offsetAngleDeg: Float = 0f,
    val offsetDist: Float = 0.025f,
    val aliases: List<String> = emptyList()
)

data class BdDistrictEntry(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val divisionId: String,
    val x: Float,
    val y: Float,
    val isMetroCity: Boolean = false,
    val thanas: List<String>,
    val metroThanas: List<String> = emptyList(),
    val aliases: List<String> = emptyList()
)

data class BdDivisionEntry(
    val id: String,
    val numberBn: String,
    val nameBn: String,
    val nameEn: String,
    val taglineBn: String,
    val centerX: Float,
    val centerY: Float,
    val colorHex: Int,
    val accentHex: Int,
    val districts: List<BdDistrictEntry>,
    val aliases: List<String> = emptyList()
)

enum class BdLocationLevel(val labelBn: String) {
    DIVISION("বিভাগ"),
    DISTRICT("জেলা"),
    THANA("উপজেলা / থানা"),
    METRO_THANA("মহানগর থানা")
}

data class ResolvedBdLocation(
    val level: BdLocationLevel,
    val division: BdDivisionEntry,
    val district: BdDistrictEntry? = null,
    val thanaNameBn: String? = null,
    val matchedToken: String = "",
    val matchStartIndex: Int = 0,
    val targetX: Float = division.centerX,
    val targetY: Float = division.centerY
) {
    val displayTitleBn: String
        get() = when (level) {
            BdLocationLevel.METRO_THANA -> "${thanaNameBn ?: ""} থানা"
            BdLocationLevel.THANA -> thanaNameBn ?: district?.nameBn ?: division.nameBn
            BdLocationLevel.DISTRICT -> "${district?.nameBn ?: division.nameBn} জেলা"
            BdLocationLevel.DIVISION -> "${division.nameBn} বিভাগ"
        }

    val breadcrumbBn: String
        get() = buildString {
            append(division.nameBn)
            if (district != null) {
                append(" › ")
                append(district.nameBn)
            }
            if (!thanaNameBn.isNullOrBlank()) {
                append(" › ")
                append(thanaNameBn)
            }
        }

    val scriptTagText: String
        get() = when {
            !thanaNameBn.isNullOrBlank() && district != null ->
                "${district.nameBn} জেলার $thanaNameBn (${division.nameBn} বিভাগ)"
            district != null ->
                "${district.nameBn} জেলা (${division.nameBn} বিভাগ)"
            else ->
                "${division.nameBn} বিভাগ"
        }
}

object BangladeshGeoData {

    val allDivisions: List<BdDivisionEntry> by lazy {
        BangladeshGeoRegistryA.divisions + BangladeshGeoRegistryB.divisions
    }

    val allDistricts: List<BdDistrictEntry> by lazy {
        allDivisions.flatMap { it.districts }
    }

    private val divisionById: Map<String, BdDivisionEntry> by lazy {
        allDivisions.associateBy { it.id }
    }

    private val districtById: Map<String, BdDistrictEntry> by lazy {
        allDistricts.associateBy { it.id }
    }

    val totalDistrictCount: Int get() = allDistricts.size
    val totalThanaCount: Int by lazy {
        allDistricts.sumOf { it.thanas.size + it.metroThanas.size }
    }

    fun getDivision(id: String): BdDivisionEntry? = divisionById[id]
    fun getDistrict(id: String): BdDistrictEntry? = districtById[id]

    /**
     * Normalizes Bengali nukta variants (য়/য়, ড়/ড়, ঢ়/ঢ়) and strips harmless
     * whitespace/punctuation so audio-transcribed scripts match reliably.
     */
    fun normalize(raw: String): String {
        if (raw.isEmpty()) return ""
        val sb = StringBuilder(raw.length)
        var i = 0
        while (i < raw.length) {
            val c = raw[i]
            val next = if (i + 1 < raw.length) raw[i + 1] else '\u0000'
            when {
                c == '\u09AF' && next == '\u09BC' -> { sb.append('\u09DF'); i += 2 } // য় -> য়
                c == '\u09A1' && next == '\u09BC' -> { sb.append('\u09DC'); i += 2 } // ড় -> ড়
                c == '\u09A2' && next == '\u09BC' -> { sb.append('\u09DD'); i += 2 } // ঢ় -> ঢ়
                c == '\u09BC' -> { i++ } // stray nukta
                c in 'A'..'Z' -> { sb.append(c.lowercaseChar()); i++ }
                else -> { sb.append(c); i++ }
            }
        }
        return sb.toString()
    }

    // Generic standalone words that should ONLY match when paired with a parent district name
    private val ambiguousStandaloneNames: Set<String> by lazy {
        setOf(
            "সদর", "আদর্শ সদর", "সদর দক্ষিণ", "বন্দর", "কোতোয়ালী", "কোতোয়ালী মডেল",
            "বিমানবন্দর", "এয়ারপোর্ট", "পবা", "রামপুরা", "কর্ণফুলী", "চকবাজার",
            "নিউমার্কেট", "ক্যান্টনমেন্ট", "পাথরঘাটা", "রানীশংকৈল", "ইবি", "বিশ্ববিদ্যালয়"
        ).map { normalize(it) }.toSet()
    }

    // Words that collide with common non-place Bengali nouns unless district/thana cue exists
    private val commonWordGuards: Map<String, List<String>> = mapOf(
        "মাগুরা" to emptyList(),
        "নৌকা" to emptyList(),
        "সদর" to listOf("জেলা", "থানা", "উপজেলা"),
        "পীরগঞ্জ" to emptyList(),
        "বন্দর" to listOf("থানা", "উপজেলা", "নারায়ণগঞ্জ", "চট্টগ্রাম", "বরিশাল"),
        "বাঘা" to listOf("রাজশাহী", "উপজেলা", "থানা", "বাঘায়"),
        "রামু" to listOf("কক্সবাজার", "উপজেলা", "থানা", "রামুতে"),
        "লামা" to listOf("বান্দরবান", "উপজেলা", "থানা"),
        "রুমা" to listOf("বান্দরবান", "উপজেলা", "থানা"),
        "বোদা" to listOf("পঞ্চগড়", "উপজেলা", "থানা"),
        "তালা" to listOf("সাতক্ষীরা", "উপজেলা", "থানা"),
        "মদন" to listOf("নেত্রকোণা", "উপজেলা", "থানা"),
        "রৌমারী" to emptyList(),
        "সরিষা" to emptyList(),
        "নকলা" to listOf("শেরপুর", "উপজেলা", "থানা")
    ).mapKeys { normalize(it.key) }.mapValues { (_, v) -> v.map { normalize(it) } }

    // Common district/division inflected forms stripped cleanly when detecting tokens
    private val suffixStripRegex = Regex(
        """(?<=[\u0980-\u09FF]{2})(?:ের|তে|য়ে|ে|র|কে|য়)$"""
    )

    private data class IndexedEntry(
        val keyNorm: String,
        val isAscii: Boolean,
        val level: BdLocationLevel,
        val division: BdDivisionEntry,
        val district: BdDistrictEntry?,
        val thanaNameBn: String?,
        val thanaIndex: Int,
        val totalThanasInDistrict: Int
    )

    private val searchIndex: List<IndexedEntry> by lazy {
        val list = mutableListOf<IndexedEntry>()
        allDivisions.forEach { div ->
            list.add(IndexedEntry(normalize(div.nameBn), false, BdLocationLevel.DIVISION, div, null, null, 0, 0))
            list.add(IndexedEntry(normalize(div.nameEn), true, BdLocationLevel.DIVISION, div, null, null, 0, 0))
            div.aliases.forEach { a ->
                list.add(IndexedEntry(normalize(a), a.all { it.code < 128 }, BdLocationLevel.DIVISION, div, null, null, 0, 0))
            }
            div.districts.forEach { dist ->
                list.add(IndexedEntry(normalize(dist.nameBn), false, BdLocationLevel.DISTRICT, div, dist, null, 0, 0))
                list.add(IndexedEntry(normalize(dist.nameEn), true, BdLocationLevel.DISTRICT, div, dist, null, 0, 0))
                dist.aliases.forEach { a ->
                    list.add(IndexedEntry(normalize(a), a.all { it.code < 128 }, BdLocationLevel.DISTRICT, div, dist, null, 0, 0))
                }
                val combined = dist.thanas.map { it to false } + dist.metroThanas.map { it to true }
                combined.forEachIndexed { idx, (rawName, isMetro) ->
                    val cleaned = rawName.substringBefore("(").trim()
                    val key = normalize(cleaned)
                    if (key.length >= 2) {
                        list.add(
                            IndexedEntry(
                                keyNorm = key,
                                isAscii = false,
                                level = if (isMetro) BdLocationLevel.METRO_THANA else BdLocationLevel.THANA,
                                division = div,
                                district = dist,
                                thanaNameBn = rawName,
                                thanaIndex = idx,
                                totalThanasInDistrict = combined.size.coerceAtLeast(1)
                            )
                        )
                    }
                    // Also index short parenthetical alias if present (e.g. স্বরূপকাঠি, সদর)
                    val paren = Regex("""\(([^)]+)\)""").find(rawName)?.groupValues?.get(1)?.trim()
                    if (!paren.isNullOrBlank() && paren.length >= 3) {
                        val pk = normalize(paren)
                        if (pk !in ambiguousStandaloneNames) {
                            list.add(
                                IndexedEntry(
                                    keyNorm = pk,
                                    isAscii = false,
                                    level = if (isMetro) BdLocationLevel.METRO_THANA else BdLocationLevel.THANA,
                                    division = div,
                                    district = dist,
                                    thanaNameBn = rawName,
                                    thanaIndex = idx,
                                    totalThanasInDistrict = combined.size.coerceAtLeast(1)
                                )
                            )
                        }
                    }
                }
            }
        }
        // Longest names first so "উত্তরা পশ্চিম" matches before "উত্তরা", "চাঁপাইনবাবগঞ্জ" before "নবাবগঞ্জ", etc.
        list.sortedWith(compareByDescending<IndexedEntry> { it.keyNorm.length }.thenBy { it.level.ordinal })
    }

    /**
     * Computes a deterministic visual offset around the parent district so every thana pin
     * radiates cleanly on the live map without stacking on top of the district dot.
     */
    fun resolveThanaCoords(
        district: BdDistrictEntry,
        thanaNameBn: String,
        isMetro: Boolean = false
    ): Pair<Float, Float> {
        val pool = if (isMetro) district.metroThanas else district.thanas
        val idx = pool.indexOfFirst { normalize(it) == normalize(thanaNameBn) }.coerceAtLeast(0)
        val total = pool.size.coerceAtLeast(1)
        val angleRad = ((idx.toFloat() / total.toFloat()) * 2.0 * PI) + (district.id.hashCode() % 7) * 0.31
        val ringDist = if (isMetro) {
            0.018f + (idx % 3) * 0.010f
        } else {
            0.028f + (idx % 2) * 0.013f
        }
        val tx = (district.x + (cos(angleRad) * ringDist).toFloat()).coerceIn(0.08f, 0.92f)
        val ty = (district.y + (sin(angleRad) * ringDist * 0.85f).toFloat()).coerceIn(0.08f, 0.92f)
        return tx to ty
    }

    /**
     * Matches ALL Bangladesh divisions, districts, upazilas & metro thanas mentioned inside
     * an audio-synced script line, ordered by appearance so the live map draws lines stop-to-stop!
     */
    fun matchLocationsInText(rawText: String, maxResults: Int = 5): List<ResolvedBdLocation> {
        if (rawText.isBlank()) return emptyList()
        val norm = normalize(rawText)

        // First collect any districts & divisions explicitly mentioned in this line for disambiguation
        val mentionedDistrictIds = mutableSetOf<String>()
        val mentionedDivisionIds = mutableSetOf<String>()
        allDivisions.forEach { div ->
            if (containsToken(norm, normalize(div.nameBn), false) ||
                containsToken(norm, normalize(div.nameEn), true)
            ) {
                mentionedDivisionIds.add(div.id)
            }
            div.districts.forEach { dist ->
                if (containsToken(norm, normalize(dist.nameBn), false) ||
                    containsToken(norm, normalize(dist.nameEn), true) ||
                    dist.aliases.any { containsToken(norm, normalize(it), it.all { ch -> ch.code < 128 }) }
                ) {
                    mentionedDistrictIds.add(dist.id)
                }
            }
        }

        val hasLocationCueWord = listOf(
            "জেলা", "বিভাগ", "থানা", "উপজেলা", "ম্যাপ", "মানচিত্র", "লোকেশন", "অঞ্চল", "এলাকা",
            "শহর", "গ্রাম", "রাস্তা", "থেকে", "পর্যন্ত", "পৌঁছে", "অভিযান", "ঘটনা", "সফরে",
            "map", "location", "district", "division", "thana", "upazila"
        ).any { norm.contains(normalize(it)) }

        val occupiedRanges = mutableListOf<IntRange>()
        val rawMatches = mutableListOf<Pair<Int, ResolvedBdLocation>>()

        for (entry in searchIndex) {
            if (entry.keyNorm.length < 3 && !entry.isAscii) continue
            // Skip ambiguous standalone names unless their parent district is mentioned
            if ((entry.level == BdLocationLevel.THANA || entry.level == BdLocationLevel.METRO_THANA) &&
                entry.keyNorm in ambiguousStandaloneNames
            ) {
                val distId = entry.district?.id
                if (distId == null || distId !in mentionedDistrictIds) continue
            }
            // Apply word-collision guards for short Bengali names
            val guardList = commonWordGuards[entry.keyNorm]
            if (guardList != null && guardList.isNotEmpty()) {
                val distMentioned = entry.district?.id?.let { it in mentionedDistrictIds } == true
                val guardHit = distMentioned || guardList.any { norm.contains(it) }
                if (!guardHit) continue
            }

            // Avoid bare single-letter/common noise like "সদর" if no context exists
            if (entry.keyNorm == normalize("সদর") && mentionedDistrictIds.isEmpty()) continue

            val matchIdx = findTokenStart(norm, entry.keyNorm, entry.isAscii) ?: continue
            val matchEnd = matchIdx + entry.keyNorm.length - 1
            // Prevent overlapping double-match (e.g. "উত্তরা পশ্চিম" already claimed range)
            if (occupiedRanges.any { it.first <= matchEnd && matchIdx <= it.last }) continue

            // If multiple districts share the same thana name (e.g. কালীগঞ্জ, মিরপুর, ফুলবাড়ী, নবাবগঞ্জ, কোতোয়ালী),
            // pick the one whose parent district or division appears in the text!
            val resolvedEntry = if (entry.district != null && entry.level in listOf(BdLocationLevel.THANA, BdLocationLevel.METRO_THANA)) {
                val sameNameEntries = searchIndex.filter {
                    it.keyNorm == entry.keyNorm &&
                        it.level in listOf(BdLocationLevel.THANA, BdLocationLevel.METRO_THANA)
                }
                sameNameEntries.firstOrNull { it.district?.id in mentionedDistrictIds }
                    ?: sameNameEntries.firstOrNull { it.division.id in mentionedDivisionIds }
                    ?: entry
            } else {
                entry
            }

            // Ignore bare English/Bengali division word collisions only if tiny & uncontextual?
            // Actually all 8 division names & 64 district names are distinct proper nouns!
            if (resolvedEntry.level == BdLocationLevel.THANA && resolvedEntry.keyNorm.length == 3 &&
                !hasLocationCueWord && resolvedEntry.district?.id !in mentionedDistrictIds
            ) {
                continue
            }

            occupiedRanges.add(matchIdx..matchEnd)
            val (tx, ty) = when {
                resolvedEntry.district != null && !resolvedEntry.thanaNameBn.isNullOrBlank() ->
                    resolveThanaCoords(
                        resolvedEntry.district,
                        resolvedEntry.thanaNameBn,
                        resolvedEntry.level == BdLocationLevel.METRO_THANA
                    )
                resolvedEntry.district != null -> resolvedEntry.district.x to resolvedEntry.district.y
                else -> resolvedEntry.division.centerX to resolvedEntry.division.centerY
            }
            rawMatches.add(
                matchIdx to ResolvedBdLocation(
                    level = resolvedEntry.level,
                    division = resolvedEntry.division,
                    district = resolvedEntry.district,
                    thanaNameBn = resolvedEntry.thanaNameBn,
                    matchedToken = resolvedEntry.thanaNameBn ?: resolvedEntry.district?.nameBn ?: resolvedEntry.division.nameBn,
                    matchStartIndex = matchIdx,
                    targetX = tx,
                    targetY = ty
                )
            )
        }

        // Deduplicate: if a line mentions both "ঢাকা" and "সাভার (ঢাকা)", keep the more specific "সাভার"
        val sorted = rawMatches.sortedBy { it.first }.map { it.second }
        val specificDistrictIds = sorted
            .filter { it.level == BdLocationLevel.THANA || it.level == BdLocationLevel.METRO_THANA }
            .mapNotNull { it.district?.id }
            .toSet()
        val specificDivisionIds = sorted
            .filter { it.level != BdLocationLevel.DIVISION }
            .map { it.division.id }
            .toSet()

        val refined = sorted.filter { loc ->
            when (loc.level) {
                BdLocationLevel.DIVISION -> loc.division.id !in specificDivisionIds
                BdLocationLevel.DISTRICT -> loc.district?.id !in specificDistrictIds
                BdLocationLevel.THANA, BdLocationLevel.METRO_THANA -> true
            }
        }

        return refined
            .distinctBy { "${it.division.id}|${it.district?.id}|${it.thanaNameBn}" }
            .take(maxResults)
    }

    /**
     * Searches across all 8 divisions, 64 districts, and all thanas/metro thanas for the Explorer UI.
     */
    fun searchCatalog(query: String, divisionFilterId: String? = null): List<BdDivisionEntry> {
        val base = if (divisionFilterId.isNullOrBlank()) allDivisions else allDivisions.filter { it.id == divisionFilterId }
        val q = normalize(query.trim())
        if (q.isEmpty()) return base
        return base.mapNotNull { div ->
            val divMatches = normalize(div.nameBn).contains(q) || normalize(div.nameEn).contains(q)
            if (divMatches) {
                div
            } else {
                val filteredDists = div.districts.mapNotNull { dist ->
                    val distMatches = normalize(dist.nameBn).contains(q) ||
                        normalize(dist.nameEn).contains(q) ||
                        dist.aliases.any { normalize(it).contains(q) }
                    if (distMatches) {
                        dist
                    } else {
                        val mThanas = dist.thanas.filter { normalize(it).contains(q) }
                        val mMetro = dist.metroThanas.filter { normalize(it).contains(q) }
                        if (mThanas.isNotEmpty() || mMetro.isNotEmpty()) {
                            dist.copy(thanas = mThanas, metroThanas = mMetro)
                        } else null
                    }
                }
                if (filteredDists.isNotEmpty()) div.copy(districts = filteredDists) else null
            }
        }
    }

    private fun containsToken(normText: String, keyNorm: String, isAscii: Boolean): Boolean =
        findTokenStart(normText, keyNorm, isAscii) != null

    private fun findTokenStart(normText: String, keyNorm: String, isAscii: Boolean): Int? {
        if (keyNorm.isEmpty()) return null
        if (isAscii) {
            val match = Regex("""\b${Regex.escape(keyNorm)}\b""", RegexOption.IGNORE_CASE).find(normText)
            return match?.range?.first
        }
        var searchFrom = 0
        while (searchFrom < normText.length) {
            val idx = normText.indexOf(keyNorm, searchFrom)
            if (idx < 0) return null
            val beforeOk = idx == 0 || !isBengaliLetter(normText[idx - 1])
            val afterPos = idx + keyNorm.length
            val afterOk = if (afterPos >= normText.length) {
                true
            } else {
                val nextCh = normText[afterPos]
                if (!isBengaliLetter(nextCh)) {
                    true
                } else {
                    // Allow common Bengali case endings (e.g. ঢাকায়, সাভারে, সিলেটের, মিরপুরে, চট্টগ্রামের)
                    val tailEnd = (afterPos + 4).coerceAtMost(normText.length)
                    val tail = normText.substring(afterPos, tailEnd)
                    val firstWordTail = tail.takeWhile { isBengaliLetter(it) }
                    firstWordTail in setOf("ে", "র", "য়", "তে", "ের", "য়ে", "কে", "দের", "েও", "ই", "ও")
                }
            }
            if (beforeOk && afterOk) return idx
            searchFrom = idx + 1
        }
        return null
    }

    private fun isBengaliLetter(ch: Char): Boolean {
        return ch in '\u0980'..'\u09FF' && ch != '।'
    }
}
