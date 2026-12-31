package com.example.data

/**
 * Complete Grocery Shop & Homemade Products Catalog.
 * Automatically detects any mentioned product name in Bengali or English from audio scripts
 * so it can be displayed in the video as an illustrated product slide card with logo badge.
 */
object ProductCatalog {

    enum class ProductGroup(val key: String, val labelBn: String) {
        GROCERY("grocery", "মুদি দোকান"),
        HOMEMADE("homemade", "হোমমেড পণ্য")
    }

    enum class ProductSubCategory(
        val key: String,
        val group: ProductGroup,
        val labelBn: String,
        val shortBn: String,
        val badgeHex: Int
    ) {
        // Grocery Shop (ক–ঝ)
        RICE_GRAINS("rice_grains", ProductGroup.GROCERY, "চাল, ডাল ও শস্য", "শস্য", 0xFFD97706.toInt()),
        OIL_GHEE("oil_ghee", ProductGroup.GROCERY, "তেল, ঘি ও চর্বি", "তেল ও ঘি", 0xFFEAB308.toInt()),
        SPICES_BAKING("spices_baking", ProductGroup.GROCERY, "মশলা ও বেকিং", "মশলা", 0xFFDC2626.toInt()),
        DAIRY_BEVERAGE("dairy_beverage", ProductGroup.GROCERY, "দুগ্ধজাত ও পানীয়", "পানীয়", 0xFF0284C7.toInt()),
        SNACKS_CONF("snacks_conf", ProductGroup.GROCERY, "নুডুলস ও স্ন্যাকস", "স্ন্যাকস", 0xFFEA580C.toInt()),
        SAUCE_PICKLE_CAN("sauce_pickle_can", ProductGroup.GROCERY, "সস, আচার ও ক্যানড", "সস ও আচার", 0xFFB91C1C.toInt()),
        CLEANING_HOME("cleaning_home", ProductGroup.GROCERY, "সাবান ও গৃহস্থালি", "ক্লিনিং", 0xFF0D9488.toInt()),
        PERSONAL_CARE("personal_care", ProductGroup.GROCERY, "ব্যক্তিগত যত্ন", "প্রসাধনী", 0xFFDB2777.toInt()),
        FRESH_PRODUCE("fresh_produce", ProductGroup.GROCERY, "কাঁচাবাজার ও ডিম", "কাঁচাবাজার", 0xFF16A34A.toInt()),

        // Homemade Products (ক–ঘ)
        HM_FOOD_BAKERY("hm_food_bakery", ProductGroup.HOMEMADE, "হোমমেড খাবার ও বেকারি", "বেকারি", 0xFFF97316.toInt()),
        HM_SKINCARE("hm_skincare", ProductGroup.HOMEMADE, "হোমমেড স্কিনকেয়ার", "স্কিনকেয়ার", 0xFFEC4899.toInt()),
        HM_CRAFTS("hm_crafts", ProductGroup.HOMEMADE, "হস্তশিল্প ও ডেকোর", "হস্তশিল্প", 0xFF7C3AED.toInt()),
        HM_HOUSEHOLD("hm_household", ProductGroup.HOMEMADE, "হোমমেড গৃহস্থালি", "গৃহস্থালি", 0xFF059669.toInt())
    }

    enum class ProductVisualShape {
        RICE_SACK,
        LENTIL_BAG,
        FLOUR_GRAIN_PACK,
        OIL_BOTTLE,
        GHEE_JAR,
        SPICE_POUCH,
        WHOLE_SPICE_JAR,
        SALT_SUGAR_PACK,
        JAGGERY_POT,
        BAKING_TIN,
        PASTE_JAR,
        MILK_PACK,
        TEA_COFFEE_PACK,
        SODA_BOTTLE,
        JUICE_CARTON,
        WATER_BOTTLE,
        HEALTH_DRINK_JAR,
        NOODLES_PACK,
        BISCUIT_PACK,
        CHIPS_BAG,
        CHOCOLATE_BAR,
        BREAD_LOAF,
        SPREAD_JAR,
        SAUCE_BOTTLE,
        PICKLE_JAR,
        CANNED_TIN,
        DETERGENT_BOX,
        SOAP_BAR,
        DISH_LIQUID,
        CLEANER_BOTTLE,
        COIL_SPRAY,
        HOME_UTILITY,
        COSMETIC_BOTTLE,
        CREAM_JAR,
        MEHEDI_CONE,
        ORAL_CARE,
        GROOMING_PACK,
        EGG_TRAY,
        FRESH_VEG,
        CAKE_DESSERT,
        PITHA_SWEET,
        FROZEN_SNACK,
        BABY_FOOD_JAR,
        HANDPAINTED_TEXTILE,
        JEWELRY_CARD,
        CRAFT_DECOR,
        SCENTED_CANDLE,
        GIFT_CARD_BOX
    }

    data class ProductItem(
        val key: String,
        val nameBn: String,
        val logoTag: String,
        val subCategory: ProductSubCategory,
        val shape: ProductVisualShape,
        val primaryHex: Int,
        val secondaryHex: Int,
        val accentHex: Int,
        val keywords: List<String>
    ) {
        val group: ProductGroup get() = subCategory.group
    }

    val ALL_PRODUCTS: List<ProductItem> by lazy {
        GroceryProductsData.ITEMS + HomemadeProductsData.ITEMS
    }

    private val byKeyMap: Map<String, ProductItem> by lazy {
        ALL_PRODUCTS.associateBy { it.key.lowercase() }
    }

    private data class IndexedKeyword(
        val item: ProductItem,
        val kwLower: String,
        val isPhrase: Boolean,
        val length: Int,
        val orderPriority: Int
    )

    private val indexedKeywords: List<IndexedKeyword> by lazy {
        buildList {
            ALL_PRODUCTS.forEachIndexed { idx, item ->
                val groupBonus = if (item.group == ProductGroup.HOMEMADE) 1 else 0
                item.keywords.forEach { kw ->
                    val k = normalizeBengali(kw.trim().lowercase())
                    if (k.isNotEmpty()) {
                        add(
                            IndexedKeyword(
                                item = item,
                                kwLower = k,
                                isPhrase = k.contains(' ') || k.contains('-') || k.contains('/'),
                                length = k.length,
                                orderPriority = groupBonus * 1000 - idx
                            )
                        )
                    }
                }
            }
        }.sortedWith(
            compareByDescending<IndexedKeyword> { it.length }
                .thenByDescending { if (it.isPhrase) 1 else 0 }
                .thenByDescending { it.orderPriority }
        )
    }

    // Words that must NEVER trigger false-positive standalone matches in everyday non-product text
    private val ambiguousSingleTokens = setOf(
        "আম", "চা", "বল", "নীল", "ম্যাচ", "বান", "রোল", "পাতা", "তেল", "দানা"
    )

    /** Normalizes Bengali nukta variations (ড়া/ড়া, য়/য়, ঢ়া/ঢ়া) so every script spelling matches reliably. */
    fun normalizeBengali(input: String): String = input
        .replace("\u09AF\u09BC", "\u09DF") // য + ় -> য়
        .replace("\u09A1\u09BC", "\u09DC") // ড + ় -> ড়
        .replace("\u09A2\u09BC", "\u09DD") // ঢ + ় -> ঢ়
        .replace("\u200C", "")
        .replace("\u200D", "")

    fun findByKey(key: String): ProductItem? =
        if (key.isBlank()) null else byKeyMap[key.trim().lowercase()]

    fun byGroup(group: ProductGroup): List<ProductItem> =
        ALL_PRODUCTS.filter { it.group == group }

    fun bySubCategory(subCategory: ProductSubCategory): List<ProductItem> =
        ALL_PRODUCTS.filter { it.subCategory == subCategory }

    fun search(query: String, group: ProductGroup? = null, subCategory: ProductSubCategory? = null): List<ProductItem> {
        val base = when {
            subCategory != null -> bySubCategory(subCategory)
            group != null -> byGroup(group)
            else -> ALL_PRODUCTS
        }
        val q = normalizeBengali(query.trim().lowercase())
        if (q.isEmpty()) return base
        return base.filter { item ->
            normalizeBengali(item.nameBn.lowercase()).contains(q) ||
                item.logoTag.lowercase().contains(q) ||
                item.subCategory.labelBn.lowercase().contains(q) ||
                item.keywords.any { normalizeBengali(it.lowercase()).contains(q) }
        }
    }

    /**
     * Matches up to [maxResults] distinct products mentioned in [text].
     * Uses longest-match-first + strict Bengali word boundaries so e.g.
     * "আমরা" never triggers "আম" and "চাকরি" never triggers "চা".
     */
    fun matchProducts(text: String, maxResults: Int = 3): List<ProductItem> {
        if (text.isBlank() || maxResults <= 0) return emptyList()
        val norm = normalizeBengali(text.lowercase())
        val matched = linkedMapOf<String, ProductItem>()
        val occupiedRanges = mutableListOf<IntRange>()

        for (entry in indexedKeywords) {
            if (matched.containsKey(entry.item.key)) continue
            val kw = entry.kwLower
            if (kw in ambiguousSingleTokens) continue

            val matchRange = findSmartRange(norm, kw, entry.isPhrase) ?: continue
            // Skip if this span is already claimed by a longer/more specific product phrase
            if (occupiedRanges.any { it.first <= matchRange.first && it.last >= matchRange.last }) continue

            matched[entry.item.key] = entry.item
            occupiedRanges.add(matchRange)
            if (matched.size >= maxResults) break
        }
        return matched.values.toList()
    }

    /**
     * Card/Tile-friendly matcher: also matches exact standalone grocery labels like "তেল" or "চা"
     * when the card text is short (<= 3 words), while preserving full safety on long sentences.
     */
    fun matchProductsForCard(text: String, maxResults: Int = 1): List<ProductItem> {
        val primary = matchProducts(text, maxResults)
        if (primary.isNotEmpty() || text.isBlank()) return primary
        val clean = normalizeBengali(text.trim().lowercase())
            .trim(' ', '.', ',', '!', '?', ':', ';', '।', '-', '—', '(', ')', '"', '\'')
        val wordCount = clean.split(Regex("""\s+""")).count { it.isNotBlank() }
        if (wordCount in 1..3) {
            for (entry in indexedKeywords) {
                val kw = entry.kwLower
                if (clean == kw || (wordCount <= 2 && findSmartRange(clean, kw, entry.isPhrase) != null)) {
                    if (kw == "আম" && clean != "আম") continue
                    if (kw == "বল" && clean != "বল") continue
                    if (kw == "নীল" && clean != "নীল") continue
                    if (kw == "বান" && clean != "বান") continue
                    return listOf(entry.item)
                }
            }
        }
        return emptyList()
    }

    private fun findSmartRange(haystack: String, needle: String, isPhrase: Boolean): IntRange? {
        var from = 0
        while (true) {
            val idx = haystack.indexOf(needle, startIndex = from)
            if (idx < 0) return null
            val end = idx + needle.length
            val okStart = idx == 0 || isWordBoundaryChar(haystack[idx - 1])
            val okEnd = end == haystack.length || isAllowedSuffixOrBoundary(haystack, end, needle)
            val ok = if (needle.any { it in 'a'..'z' }) {
                okStart && (end == haystack.length || isWordBoundaryChar(haystack[end]))
            } else if (isPhrase) {
                okStart && okEnd
            } else {
                okStart && okEnd
            }
            if (ok) return idx until end
            from = idx + 1
        }
    }

    private fun isWordBoundaryChar(ch: Char): Boolean =
        ch.isWhitespace() || ch in ".,!?;:।-–—()[]{}\"'/\\+|#@&*=~`"

    private fun isAllowedSuffixOrBoundary(text: String, endIdx: Int, needle: String): Boolean {
        val next = text[endIdx]
        if (isWordBoundaryChar(next)) return true
        // Allow common Bengali case suffixes (ের, র, এ, ে, টা, টি, গুলো, সহ) ONLY for longer words (>= 3 chars)
        if (needle.length >= 3) {
            val tail = text.substring(endIdx, minOf(text.length, endIdx + 4))
            val allowed = listOf("ের", "য়ে", "য়", "তে", "টা", "টি", "সহ", "গুলো", "র ", "ে ", "র,", "ে,", "র।", "ে।", "র", "ে", "ও")
            if (allowed.any { s ->
                    if (s.length == 1) tail.startsWith(s) && (endIdx + 1 == text.length || isWordBoundaryChar(text[endIdx + 1]))
                    else tail.startsWith(s)
                }
            ) return true
        }
        return false
    }
}
