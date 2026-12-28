package com.example.data

/**
 * Pure Kotlin (JVM-testable) offline matcher connecting imported app screenshots to
 * audio-synced [MotionSlide] timelines.
 *
 * Why this exists:
 * Previously screenshots ONLY rendered if a slide manually had `scene_type == "app_promo"`
 * AND `promote_app == true`, while script/SRT/audio parsing always emitted `scene_type == "content"`
 * with empty `promoImages`. That caused imported screenshots to never appear in the video.
 *
 * Two deterministic modes:
 * - [Mode.SMART_SCRIPT_MATCH]: matches screenshot filename/label keywords (English & Bengali synonyms)
 *   to slide text first, preserves existing manual assignments, then spreads remaining screenshots
 *   sequentially across slides so EVERY imported screenshot appears synchronized with the audio.
 * - [Mode.SEQUENTIAL_ALL]: distributes ALL imported screenshots strictly in order across all slides
 *   (grouping multiple images into a slide if screenshots outnumber slides so none are dropped).
 */
object AppScreenshotMatcher {

    enum class Mode {
        SMART_SCRIPT_MATCH,
        SEQUENTIAL_ALL
    }

    data class MatchResult(
        val slides: List<MotionSlide>,
        val matchedSlideCount: Int,
        val assignedScreenshotCount: Int,
        val keywordMatchCount: Int
    )

    private val GENERIC_FILENAME_TOKENS = setOf(
        "img", "image", "pic", "photo", "screenshot", "screen", "shot", "capture",
        "scr", "snap", "whatsapp", "fb", "dcim", "camera", "edited", "copy", "final",
        "new", "untitled", "file", "png", "jpg", "jpeg", "webp"
    )

    // Bilingual synonym groups linking common screenshot filenames to Bengali/English audio scripts
    private val SYNONYM_GROUPS: List<Set<String>> = listOf(
        setOf("login", "signin", "sign", "লগইন", "লগ ইন", "প্রবেশ"),
        setOf("signup", "register", "registration", "account", "অ্যাকাউন্ট", "একাউন্ট", "রেজিস্ট্রেশন", "রেজিস্টার", "নিবন্ধন", "সাইনআপ"),
        setOf("otp", "verify", "verification", "code", "ওটিপি", "ভেরিফাই", "কোড", "যাচাই"),
        setOf("home", "homepage", "main", "হোম", "হোমপেজ", "মূল পাতা", "শুরু"),
        setOf("dashboard", "overview", "stats", "analytics", "ড্যাশবোর্ড", "রিপোর্ট", "হিসাব", "সামারি"),
        setOf("profile", "user", "প্রোফাইল", "ব্যবহারকারী", "তথ্য"),
        setOf("settings", "setting", "config", "সেটিং", "সেটিংস"),
        setOf("payment", "pay", "checkout", "bkash", "nagad", "rocket", "upay", "পেমেন্ট", "বিকাশ", "নগদ", "রকেট", "উপায়", "টাকা", "পরিশোধ"),
        setOf("wallet", "balance", "cash", "ওয়ালেট", "ওয়ালেট", "ব্যালেন্স", "আয়", "ব্যয়"),
        setOf("order", "orders", "booking", "অর্ডার", "বুকিং", "ক্রয়"),
        setOf("cart", "bag", "basket", "কার্ট", "ব্যাগ", "ঝুড়ি"),
        setOf("product", "item", "shop", "store", "পণ্য", "প্রোডাক্ট", "দোকান", "স্টোর"),
        setOf("search", "find", "filter", "সার্চ", "খুঁজুন", "খোঁজ"),
        setOf("menu", "nav", "drawer", "মেনু", "অপশন"),
        setOf("video", "player", "watch", "ভিডিও", "প্লে"),
        setOf("export", "download", "save", "এক্সপোর্ট", "ডাউনলোড", "সেভ", "সংরক্ষণ"),
        setOf("upload", "import", "add", "আপলোড", "ইমপোর্ট", "যোগ"),
        setOf("share", "send", "শেয়ার", "শেয়ার", "পাঠান"),
        setOf("chat", "message", "inbox", "comment", "মেসেজ", "চ্যাট", "কমেন্ট", "ইনবক্স"),
        setOf("invoice", "receipt", "bill", "রসিদ", "বিল", "ইনভয়েস"),
        setOf("notification", "alert", "নোটিফিকেশন", "বার্তা"),
        setOf("result", "success", "done", "complete", "ফলাফল", "সফল", "সম্পন্ন", "রেজাল্ট"),
        setOf("map", "location", "address", "ম্যাপ", "ঠিকানা", "লোকেশন"),
        setOf("form", "submit", "apply", "ফর্ম", "আবেদন", "সাবমিট", "জমা")
    )

    private fun normalize(text: String): String = text.lowercase()
        .replace("য়", "য়").replace("ড়", "ড়").replace("ঢ়", "ঢ়")
        .replace('_', ' ').replace('-', ' ').replace('.', ' ')

    private fun extractLabelTokens(label: String): List<String> {
        if (label.isBlank()) return emptyList()
        return normalize(label)
            .split(Regex("""[\s/\\()\[\],:]+"""))
            .map { it.trim() }
            .filter { token ->
                token.length >= 2 &&
                    token !in GENERIC_FILENAME_TOKENS &&
                    !token.all { it.isDigit() }
            }
            .distinct()
    }

    private fun scoreSlideLabelMatch(slideText: String, label: String): Int {
        val tokens = extractLabelTokens(label)
        if (tokens.isEmpty() || slideText.isBlank()) return 0
        val normSlide = normalize(slideText)
        var score = 0
        for (token in tokens) {
            if (normSlide.contains(token)) {
                score += 10
                continue
            }
            val matchedGroup = SYNONYM_GROUPS.any { group ->
                token in group && group.any { syn -> normSlide.contains(syn) }
            }
            if (matchedGroup) {
                score += 6
            }
        }
        return score
    }

    /**
     * Removes any screenshot IDs that no longer exist in [validIds].
     */
    fun pruneRemovedIds(slides: List<MotionSlide>, validIds: Set<String>): List<MotionSlide> {
        return slides.map { slide ->
            if (slide.promoImages.isEmpty()) {
                slide
            } else {
                val filtered = slide.promoImages.filter { it in validIds }
                if (filtered.size == slide.promoImages.size) slide
                else slide.copy(promoImages = filtered)
            }
        }
    }

    /**
     * Assigns imported screenshots to audio-synced slides.
     * Preserves every slide's exact `startMs` / `endMs` / text / audio sync untouched.
     */
    fun assignToSlides(
        slides: List<MotionSlide>,
        screenshots: List<AppScreenshotEntry>,
        mode: Mode = Mode.SMART_SCRIPT_MATCH
    ): MatchResult {
        if (slides.isEmpty() || screenshots.isEmpty()) {
            return MatchResult(slides, matchedSlideCount = 0, assignedScreenshotCount = 0, keywordMatchCount = 0)
        }

        val validIds = screenshots.map { it.id }.toSet()
        val ordered = screenshots.sortedBy { it.orderIndex }

        if (mode == Mode.SEQUENTIAL_ALL) {
            val buckets = distributeSequentially(slides.size, ordered.map { it.id })
            val updated = slides.mapIndexed { idx, slide ->
                slide.copy(promoImages = buckets[idx])
            }
            return MatchResult(
                slides = updated,
                matchedSlideCount = updated.count { it.promoImages.isNotEmpty() },
                assignedScreenshotCount = buckets.flatten().distinct().size,
                keywordMatchCount = 0
            )
        }

        // SMART_SCRIPT_MATCH:
        // 1. Preserve valid manual assignments already present on slides
        val assignments = Array<MutableList<String>>(slides.size) { idx ->
            slides[idx].promoImages.filter { it in validIds }.toMutableList()
        }
        val usedShotIds = assignments.flatMap { it }.toMutableSet()
        var keywordMatches = 0

        // 2. Try matching unassigned screenshots by filename/label synonyms against slide text
        val candidatePairs = mutableListOf<Triple<Int, Int, Int>>() // (slideIdx, shotIdx, score)
        slides.forEachIndexed { sIdx, slide ->
            if (assignments[sIdx].isEmpty()) {
                val combined = "${slide.headline} ${slide.text}"
                ordered.forEachIndexed { shotIdx, shot ->
                    val score = scoreSlideLabelMatch(combined, shot.label)
                    if (score > 0) {
                        candidatePairs.add(Triple(sIdx, shotIdx, score))
                    }
                }
            }
        }
        candidatePairs.sortByDescending { it.third }
        for ((sIdx, shotIdx, _) in candidatePairs) {
            val shotId = ordered[shotIdx].id
            if (assignments[sIdx].isEmpty() && shotId !in usedShotIds) {
                assignments[sIdx].add(shotId)
                usedShotIds.add(shotId)
                keywordMatches++
            }
        }

        // 3. Distribute any remaining unassigned screenshots sequentially across empty slides
        //    so every single imported screenshot actually shows up synced with the audio timeline!
        val remainingIds = ordered.map { it.id }.filterNot { it in usedShotIds }
        if (remainingIds.isNotEmpty()) {
            val emptySlideIndices = slides.indices.filter { assignments[it].isEmpty() }
            if (emptySlideIndices.isNotEmpty()) {
                val buckets = distributeSequentially(emptySlideIndices.size, remainingIds)
                emptySlideIndices.forEachIndexed { bIdx, slideIdx ->
                    assignments[slideIdx].addAll(buckets[bIdx])
                }
            } else {
                // Every slide already has at least one screenshot; append remaining in order
                remainingIds.forEachIndexed { rIdx, shotId ->
                    val target = (rIdx * slides.size) / remainingIds.size.coerceAtLeast(1)
                    assignments[target.coerceIn(0, slides.lastIndex)].add(shotId)
                }
            }
        }

        val updated = slides.mapIndexed { idx, slide ->
            slide.copy(promoImages = assignments[idx].distinct())
        }
        val allAssigned = updated.flatMap { it.promoImages }.distinct().size
        return MatchResult(
            slides = updated,
            matchedSlideCount = updated.count { it.promoImages.isNotEmpty() },
            assignedScreenshotCount = allAssigned,
            keywordMatchCount = keywordMatches
        )
    }

    /**
     * Distributes `shotIds` evenly & monotonically across `slotCount` slides.
     * - When `shotIds.size <= slotCount`: spreads 1 screenshot per slot in audio order.
     * - When `shotIds.size > slotCount`: packs multiple consecutive screenshots into each slot
     *   so every single image plays sequentially inside its slide's audio segment.
     */
    fun distributeSequentially(slotCount: Int, shotIds: List<String>): List<List<String>> {
        if (slotCount <= 0) return emptyList()
        val buckets = List(slotCount) { mutableListOf<String>() }
        if (shotIds.isEmpty()) return buckets
        val m = shotIds.size
        if (m <= slotCount) {
            shotIds.forEachIndexed { i, id ->
                val targetSlot = if (m == 1) 0 else ((i * (slotCount - 1)) / (m - 1))
                buckets[targetSlot.coerceIn(0, slotCount - 1)].add(id)
            }
        } else {
            shotIds.forEachIndexed { i, id ->
                val targetSlot = ((i * slotCount) / m).coerceIn(0, slotCount - 1)
                buckets[targetSlot].add(id)
            }
        }
        return buckets
    }
}
