package com.example.data

/**
 * Section 13: Online Product, Service & Digital Promotion Package Catalog.
 * 14 complete Bangladeshi & global online promotion categories with rich Bengali/English
 * trigger keywords, matching 3D packaging/icons, scene guidance, and automatic
 * Audio Script-to-Scene & Problem/Solution Expression auto-matching!
 */
enum class OnlinePromoCategory(
    val key: String,
    val labelBn: String,
    val itemsSummaryBn: String,
    val matchingSceneBn: String,
    val primaryHex: Int,
    val accentHex: Int,
    val defaultRoleId: String,
    val defaultAdScene: AdScenePreset,
    val keywords: List<String>
) {
    HERBAL_HEALTH(
        key = "herbal_health",
        labelBn = "হারবাল ও হেলথ প্রোডাক্ট",
        itemsSummaryBn = "হারবাল কৌটা • সিরাপ • ক্যাপসুল • মধু • কালোজিরা তেল",
        matchingSceneBn = "হেকিমের চেম্বার / ভেষজ বাগান",
        primaryHex = 0xFF15803D.toInt(),
        accentHex = 0xFFFACC15.toInt(),
        defaultRoleId = "doctor",
        defaultAdScene = AdScenePreset.PROBLEM_SOLUTION,
        keywords = listOf("হারবাল", "আয়ুর্বেদিক", "আয়ুর্বেদিক", "ভেষজ", "হেকিম", "ক্যাপসুল", "সিরাপ", "কালোজিরা", "ন্যাচারাল", "স্বাস্থ্য", "herbal", "ayurvedic", "capsule", "syrup", "natural")
    ),
    COSMETICS_BEAUTY(
        key = "cosmetics_beauty",
        labelBn = "কসমেটিক্স ও স্কিনকেয়ার",
        itemsSummaryBn = "ক্রিম জার • ফেসওয়াশ • সিরাম • পারফিউম • মেকআপ কিট",
        matchingSceneBn = "ড্রেসিং টেবিল / বিউটি পার্লার",
        primaryHex = 0xFFDB2777.toInt(),
        accentHex = 0xFFFBCFE8.toInt(),
        defaultRoleId = "brand_ambassador_female",
        defaultAdScene = AdScenePreset.BEFORE_VS_AFTER,
        keywords = listOf("কসমেটিক", "স্কিনকেয়ার", "স্কিনকেয়ার", "ক্রিম", "ফেসওয়াশ", "ফেসওয়াশ", "সিরাম", "পারফিউম", "মেকআপ", "বিউটি", "ত্বক", "সৌন্দর্য", "cosmetic", "skincare", "cream", "serum", "perfume", "makeup", "beauty")
    ),
    ORGANIC_FOOD(
        key = "organic_food",
        labelBn = "অর্গানিক ও খাঁটি খাবার",
        itemsSummaryBn = "খাঁটি ঘি • সরিষার তেল • খেজুরের গুড় • আম-লিচু • মসলা",
        matchingSceneBn = "গ্রামীণ খামার / ফলের বাগান",
        primaryHex = 0xFFD97706.toInt(),
        accentHex = 0xFFFEF08A.toInt(),
        defaultRoleId = "mother",
        defaultAdScene = AdScenePreset.PRODUCT_IN_ACTION,
        keywords = listOf("অর্গানিক", "খাঁটি", "ঘি", "সরিষার তেল", "মধু", "খেজুরের গুড়", "গুড়", "আম", "লিচু", "মসলা", "চা পাতা", "organic", "ghee", "honey", "mustard oil", "jaggery", "mango", "spice")
    ),
    RESTAURANT_FASTFOOD(
        key = "restaurant_fastfood",
        labelBn = "রেস্তোরাঁ ও ফুড ডেলিভারি",
        itemsSummaryBn = "কাচ্চি হাঁড়ি • বার্গার-পিৎজা • কেক-মিষ্টি • কোল্ড ড্রিংকস",
        matchingSceneBn = "আধুনিক রেস্তোরাঁ / ফুড ডেলিভারি",
        primaryHex = 0xFFEA580C.toInt(),
        accentHex = 0xFFFDE047.toInt(),
        defaultRoleId = "delivery_rider",
        defaultAdScene = AdScenePreset.ORDER_DELIVERY,
        keywords = listOf("রেস্তোরাঁ", "রেস্টুরেন্ট", "বিরিয়ানি", "বিরিয়ানি", "কাচ্চি", "বার্গার", "পিৎজা", "কেক", "মিষ্টি", "ফাস্টফুড", "ফুড ডেলিভারি", "হোমমেড ফুড", "biryani", "kacchi", "burger", "pizza", "cake", "restaurant", "fastfood")
    ),
    CLOTHING_FASHION(
        key = "clothing_fashion",
        labelBn = "কাপড়, ফ্যাশন ও পোশাক",
        itemsSummaryBn = "শাড়ি বক্স • পাঞ্জাবি • থ্রি-পিস • টি-শার্ট • বোরকা • জুতা",
        matchingSceneBn = "আধুনিক কাপড়ের শোরুম",
        primaryHex = 0xFF7C3AED.toInt(),
        accentHex = 0xFFFACC15.toInt(),
        defaultRoleId = "brand_ambassador_female",
        defaultAdScene = AdScenePreset.PRODUCT_SHOWCASE,
        keywords = listOf("শাড়ি", "শাড়ি", "পাঞ্জাবি", "থ্রি-পিস", "থ্রিপিস", "টি-শার্ট", "বোরকা", "হিজাব", "কাপড়", "কাপড়", "পোশাক", "ফ্যাশন", "বুটিক", "জুতা", "শোরুম", "saree", "panjabi", "t-shirt", "hijab", "fashion", "boutique", "clothing")
    ),
    GADGETS_ELECTRONICS(
        key = "gadgets_electronics",
        labelBn = "গ্যাজেট ও ইলেকট্রনিক্স",
        itemsSummaryBn = "স্মার্টফোন • স্মার্টওয়াচ • ইয়ারবাডস • পাওয়ার ব্যাংক • CCTV",
        matchingSceneBn = "টেক স্টুডিও / গ্যাজেট শপ",
        primaryHex = 0xFF0284C7.toInt(),
        accentHex = 0xFF38BDF8.toInt(),
        defaultRoleId = "tech_expert",
        defaultAdScene = AdScenePreset.PRODUCT_SHOWCASE,
        keywords = listOf("গ্যাজেট", "ইলেকট্রনিক্স", "স্মার্টফোন", "স্মার্টওয়াচ", "স্মার্টওয়াচ", "ইয়ারবাড", "ইয়ারবাড", "হেডফোন", "পাওয়ার ব্যাংক", "পাওয়ার ব্যাংক", "মিনি ফ্যান", "সিসিটিভি", "gadget", "electronics", "smartwatch", "earbuds", "power bank", "cctv")
    ),
    FURNITURE_DECOR(
        key = "furniture_decor",
        labelBn = "আসবাবপত্র ও হোম ডেকোর",
        itemsSummaryBn = "রাজকীয় খাট • সোফা সেট • ডাইনিং • ওয়ারড্রব • ঝাড়বাতি",
        matchingSceneBn = "আধুনিক ড্রয়িংরুম / শোরুম",
        primaryHex = 0xFF92400E.toInt(),
        accentHex = 0xFFFDE68A.toInt(),
        defaultRoleId = "brand_ambassador_male",
        defaultAdScene = AdScenePreset.PRODUCT_SHOWCASE,
        keywords = listOf("আসবাবপত্র", "ফার্নিচার", "খাট", "সোফা", "ডাইনিং", "ওয়ারড্রব", "ওয়ারড্রব", "ঝাড়বাতি", "পর্দা", "দেয়ালঘড়ি", "হোম ডেকোর", "furniture", "sofa", "bed", "dining", "decor", "wardrobe")
    ),
    ONLINE_COURSES(
        key = "online_courses",
        labelBn = "অনলাইন কোর্স ও ফ্রিল্যান্সিং",
        itemsSummaryBn = "ল্যাপটপ • সার্টিফিকেট • বই • গ্র্যাজুয়েশন ক্যাপ • ডলার ($)",
        matchingSceneBn = "ডিজিটাল ক্লাসরুম / মেন্টর স্টুডিও",
        primaryHex = 0xFF4F46E5.toInt(),
        accentHex = 0xFF4ADE80.toInt(),
        defaultRoleId = "teacher",
        defaultAdScene = AdScenePreset.PRODUCT_IN_ACTION,
        keywords = listOf("কোর্স", "ফ্রিল্যান্সিং", "কোচিং", "ভর্তি", "সার্টিফিকেট", "লাইভ ক্লাস", "এডুকেশন", "মেন্টর", "ডলার", "ইনকাম", "course", "freelancing", "coaching", "certificate", "class", "education")
    ),
    WEBSITE_APP_TECH(
        key = "website_app_tech",
        labelBn = "ওয়েবসাইট, অ্যাপ ও সফটওয়্যার",
        itemsSummaryBn = "মোবাইল স্ক্রিন • ব্রাউজার • প্লে-স্টোর • ডাউনলোড • পেমেন্ট",
        matchingSceneBn = "স্মার্ট অফিস / টেক প্রেজেন্টার",
        primaryHex = 0xFF0EA5E9.toInt(),
        accentHex = 0xFFFDE047.toInt(),
        defaultRoleId = "tech_expert",
        defaultAdScene = AdScenePreset.PRODUCT_SHOWCASE,
        keywords = listOf("ওয়েবসাইট", "ওয়েবসাইট", "অ্যাপ", "সফটওয়্যার", "সফটওয়্যার", "প্লে স্টোর", "অ্যাপ স্টোর", "ডাউনলোড", "ই-কমার্স", "website", "app", "software", "play store", "download", "saas")
    ),
    GAMING_ENTERTAINMENT(
        key = "gaming_entertainment",
        labelBn = "গেমিং ও এন্টারটেইনমেন্ট",
        itemsSummaryBn = "জয়স্টিক • গোল্ডেন ট্রফি • কয়েন • ডায়মন্ড • স্পিন হুইল • মুকুট",
        matchingSceneBn = "নিয়ন লাইটযুক্ত গেমিং রুম",
        primaryHex = 0xFF9333EA.toInt(),
        accentHex = 0xFF22D3EE.toInt(),
        defaultRoleId = "youth",
        defaultAdScene = AdScenePreset.PRODUCT_SHOWCASE,
        keywords = listOf("গেমিং", "গেম", "টুর্নামেন্ট", "জয়স্টিক", "ট্রফি", "ডায়মন্ড", "ডায়মন্ড", "স্পিন", "উইনার", "কয়েন", "কয়েন", "gaming", "game", "tournament", "esports", "trophy", "diamond", "spin")
    ),
    CREATOR_PAGE_BRANDING(
        key = "creator_page_branding",
        labelBn = "ফেসবুক পেজ ও ইউটিউব চ্যানেল",
        itemsSummaryBn = "লাইক-ফলো • সাবস্ক্রাইব-বেল • ব্লু ব্যাজ ✔️ • মাইক • শেয়ার",
        matchingSceneBn = "কন্টেন্ট ক্রিয়েটর স্টুডিও",
        primaryHex = 0xFF1D4ED8.toInt(),
        accentHex = 0xFFEF4444.toInt(),
        defaultRoleId = "brand_ambassador_male",
        defaultAdScene = AdScenePreset.PRODUCT_IN_ACTION,
        keywords = listOf("ফেসবুক পেজ", "ইউটিউব চ্যানেল", "ফলো করুন", "সাবস্ক্রাইব", "বেল আইকন", "ব্লু ব্যাজ", "ভেরিফাইড", "কন্টেন্ট ক্রিয়েটর", "শেয়ার করুন", "facebook page", "youtube channel", "subscribe", "follower", "creator")
    ),
    LOCAL_BUSINESS_SHOP(
        key = "local_business_shop",
        labelBn = "দোকান, শোরুম ও লোকাল বিজনেস",
        itemsSummaryBn = "উদ্বোধনী ফিতা • লোকেশন পিন 📍 • ব্যানার • ভিজিটিং কার্ড",
        matchingSceneBn = "সাজানো দোকানের গেট / শোরুম",
        primaryHex = 0xFF0D9488.toInt(),
        accentHex = 0xFFFACC15.toInt(),
        defaultRoleId = "shopkeeper",
        defaultAdScene = AdScenePreset.CUSTOMER_REVIEW,
        keywords = listOf("দোকান", "শোরুম", "উদ্বোধন", "গ্র্যান্ড ওপেনিং", "ঠিকানা", "লোকেশন", "হাসপাতাল", "ক্লিনিক", "ভিজিটিং কার্ড", "grand opening", "showroom", "shop", "location", "local business")
    ),
    ELECTION_CAMPAIGN(
        key = "election_campaign",
        labelBn = "নির্বাচন প্রচার ও জনসংযোগ",
        itemsSummaryBn = "প্রতীক ফ্রেম • ব্যালট পেপার • ভোটের বাক্স • হ্যান্ডমাইক • মালা",
        matchingSceneBn = "জনসভার মঞ্চ / চায়ের দোকান",
        primaryHex = 0xFF059669.toInt(),
        accentHex = 0xFFDC2626.toInt(),
        defaultRoleId = "politician",
        defaultAdScene = AdScenePreset.CUSTOMER_REVIEW,
        keywords = listOf("ভোট দিন", "নির্বাচন", "প্রার্থী", "ব্যালট", "প্রতীক", "মার্কা", "জনসভা", "মিছিল", "হ্যান্ডমাইক", "ইশতেহার", "election", "vote", "ballot", "campaign", "candidate")
    ),
    REAL_ESTATE_TRAVEL(
        key = "real_estate_travel",
        labelBn = "রিয়েল এস্টেট ও ট্রাভেল এজেন্সি",
        itemsSummaryBn = "বিল্ডিং মডেল • জমির দলিল ও চাবি • বিমান • পাসপোর্ট • হজ-ওমরাহ",
        matchingSceneBn = "আবাসন প্রকল্প / এয়ারপোর্ট / কাবা",
        primaryHex = 0xFF0369A1.toInt(),
        accentHex = 0xFFFDE047.toInt(),
        defaultRoleId = "businessman",
        defaultAdScene = AdScenePreset.PRODUCT_SHOWCASE,
        keywords = listOf("রিয়েল এস্টেট", "রিয়েল এস্টেট", "ফ্ল্যাট", "জমি", "প্লট", "দলিল", "বিল্ডিং", "ট্রাভেল", "বিমান", "ভিসা", "পাসপোর্ট", "হজ", "ওমরাহ", "ট্যুর", "real estate", "flat", "land", "visa", "passport", "hajj", "umrah", "travel")
    );

    companion object {
        fun fromKey(key: String): OnlinePromoCategory? =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) }

        fun detectCategory(text: String): OnlinePromoCategory? {
            val lower = text.lowercase()
            return entries.firstOrNull { cat ->
                cat.keywords.any { kw -> BengaliKeywordMatcher.containsSmartWord(lower, kw) }
            }
        }
    }
}

/**
 * Strict gender detection from Bengali & English script cues so a scene never
 * injects an unmentioned woman into a male-only story or an unmentioned man
 * into a female-only story.
 */
enum class ExplicitGender {
    FEMALE_ONLY,
    MALE_ONLY,
    BOTH,
    NONE
}

object ScriptGenderGuard {
    private val femaleCues = listOf(
        "নারী", "মহিলা", "মেয়ে", "মেয়ে", "মা", "মায়ের", "মায়ের", "মাকে", "আম্মু", "আম্মা", "মাতা",
        "বোন", "বোনের", "স্ত্রী", "বউ", "বউমা", "পুত্রবধূ", "শাশুড়ি", "শাশুড়ি", "শ্বাশুড়ি", "ননদ",
        "ভাবী", "ভাবি", "খালা", "ফুফু", "চাচি", "মামি", "দাদি", "দাদী", "নানি", "নানী",
        "ছাত্রী", "তরুণী", "যুবতী", "কিশোরী", "শিক্ষিকা", "ম্যাডাম", "নার্স", "নেত্রী", "গৃহিণী",
        "কন্যা", "দাদীমা", "নানীমা", "শাড়ি", "শাড়ি", "হিজাব", "বোরকা", "থ্রি-পিস", "থ্রিপিস",
        "woman", "women", "female", "lady", "girl", "girls", "mother", "mom", "sister",
        "wife", "bride", "daughter", "aunt", "grandmother", "madam", "nurse", "queen", "she", "her"
    )

    private val maleCues = listOf(
        "পুরুষ", "ছেলে", "লোক", "লোকটি", "বাবা", "বাবার", "বাবাকে", "আব্বু", "আব্বা", "পিতা",
        "ভাই", "ভাইয়ের", "ভাইয়ের", "স্বামী", "বর", "চাচা", "মামা", "খালু", "ফুফা",
        "দাদা", "নানা", "ছাত্র", "তরুণ", "যুবক", "কিশোর", "শিক্ষক", "স্যার", "কৃষক",
        "ডাক্তার", "ইমাম", "হুজুর", "মাওলানা", "মুফতি", "নেতা", "চেয়ারম্যান", "চেয়ারম্যান",
        "এমপি", "মন্ত্রী", "পুলিশ", "দারোয়ান", "দারোয়ান", "দোকানদার", "ব্যবসায়ী", "ব্যবসায়ী",
        "পুত্র", "পাঞ্জাবি", "লুঙ্গি", "জামাই", "শ্বশুর",
        "man", "men", "male", "boy", "boys", "father", "dad", "brother", "husband",
        "groom", "son", "uncle", "grandfather", "sir", "farmer", "imam", "king", "he", "his", "him"
    )

    private val femaleFallbackPool = listOf("young_woman", "young_sister", "mother", "female_teacher", "brand_ambassador_female")
    private val maleFallbackPool = listOf("youth", "brother_sister", "customer", "student", "brand_ambassador_male")

    fun hasFemaleCue(text: String): Boolean {
        val lower = text.lowercase()
        return femaleCues.any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
    }

    fun hasMaleCue(text: String): Boolean {
        val lower = text.lowercase()
        return maleCues.any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
    }

    fun detectGender(text: String): ExplicitGender {
        if (text.isBlank()) return ExplicitGender.NONE
        val f = hasFemaleCue(text)
        val m = hasMaleCue(text)
        return when {
            f && m -> ExplicitGender.BOTH
            f -> ExplicitGender.FEMALE_ONLY
            m -> ExplicitGender.MALE_ONLY
            else -> ExplicitGender.NONE
        }
    }

    fun isFemaleRoleId(roleId: String): Boolean {
        if (roleId.isBlank()) return false
        return com.example.graphics.FullBodyCharacterRig.findById(roleId).isFemale
    }

    fun sameGenderFallback(isFemale: Boolean, exclude: Set<String> = emptySet()): String {
        val pool = if (isFemale) femaleFallbackPool else maleFallbackPool
        return pool.firstOrNull { it !in exclude } ?: pool.first()
    }

    fun enforceRoleGender(roleId: String, gender: ExplicitGender, exclude: Set<String> = emptySet()): String {
        if (roleId.isBlank()) {
            return when (gender) {
                ExplicitGender.FEMALE_ONLY -> sameGenderFallback(true, exclude)
                ExplicitGender.MALE_ONLY -> sameGenderFallback(false, exclude)
                else -> "narrator"
            }
        }
        val roleIsFemale = isFemaleRoleId(roleId)
        return when {
            gender == ExplicitGender.FEMALE_ONLY && !roleIsFemale -> sameGenderFallback(true, exclude)
            gender == ExplicitGender.MALE_ONLY && roleIsFemale -> sameGenderFallback(false, exclude)
            else -> roleId
        }
    }

    fun filterRolePool(roles: List<String>, gender: ExplicitGender): List<String> {
        val filtered = when (gender) {
            ExplicitGender.FEMALE_ONLY -> roles.filter { isFemaleRoleId(it) }
            ExplicitGender.MALE_ONLY -> roles.filter { !isFemaleRoleId(it) }
            ExplicitGender.BOTH, ExplicitGender.NONE -> roles
        }
        return filtered.ifEmpty {
            when (gender) {
                ExplicitGender.FEMALE_ONLY -> femaleFallbackPool
                ExplicitGender.MALE_ONLY -> maleFallbackPool
                else -> roles
            }
        }
    }

    fun reviewersForGender(gender: ExplicitGender, presenterRoleId: String): List<String> = when (gender) {
        ExplicitGender.FEMALE_ONLY -> listOf("brand_ambassador_female", "young_woman", "mother")
        ExplicitGender.MALE_ONLY -> listOf("after_customer", "businessman", "youth")
        ExplicitGender.BOTH -> listOf("after_customer", "mother", "youth")
        ExplicitGender.NONE -> if (isFemaleRoleId(presenterRoleId)) {
            listOf("brand_ambassador_female", "young_woman", "mother")
        } else {
            listOf("after_customer", "businessman", "youth")
        }
    }
}

/**
 * Audio Script-to-Scene Auto-Sync decision output (Section 13 খ).
 */
data class ScriptAutoMatchResult(
    val category: OnlinePromoCategory?,
    val isProblemPhrase: Boolean,
    val isOfferOrCtaPhrase: Boolean,
    val suggestedExpr: CharacterExpression,
    val suggestedCharPreset: PromoCharacterPreset,
    val suggestedScenePreset: AdScenePreset,
    val suggestedCameraMode: CinemaCameraMode,
    val suggestedSlidePosition: AdSlidePosition
)

object OnlinePromoScriptMatcher {
    private val problemWords = listOf(
        "সমস্যা", "কষ্ট", "দুশ্চিন্তা", "বিরক্ত", "ভুগছেন", "নষ্ট", "অসুস্থ", "লোকসান", "চাপ", "হতাশ",
        "চুল পড়া", "ব্রণ", "ব্যথা", "problem", "worry", "pain", "loss", "stress", "broken", "fail"
    )
    private val offerCtaWords = listOf(
        "অফার", "ছাড়", "ছাড়", "ডিসকাউন্ট", "ফ্রি ডেলিভারি", "অর্ডার করুন", "এখনই অর্ডার", "কিনুন",
        "offer", "discount", "free delivery", "order now", "buy now", "flash sale"
    )

    fun analyzeAudioScriptSlide(text: String, settingDetails: String = ""): ScriptAutoMatchResult {
        val full = "$settingDetails $text"
        val lower = full.lowercase()
        val category = OnlinePromoCategory.detectCategory(full)
        val isProblem = problemWords.any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
        val isOffer = offerCtaWords.any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
        val gender = ScriptGenderGuard.detectGender(full)

        val expr = when {
            isProblem -> CharacterExpression.SAD_CRYING
            isOffer -> CharacterExpression.BUSINESS_VICTORY_TRIUMPH
            else -> CharacterExpression.HAPPY
        }
        val charPreset = when {
            gender == ExplicitGender.FEMALE_ONLY -> PromoCharacterPreset.AMBASSADOR_FEMALE
            gender == ExplicitGender.MALE_ONLY -> when {
                isProblem -> PromoCharacterPreset.BEFORE_WORRIED
                category == OnlinePromoCategory.HERBAL_HEALTH -> PromoCharacterPreset.EXPERT_DOCTOR
                category == OnlinePromoCategory.RESTAURANT_FASTFOOD -> PromoCharacterPreset.DELIVERY_SALESMAN
                isOffer -> PromoCharacterPreset.AFTER_HAPPY
                else -> PromoCharacterPreset.AMBASSADOR_MALE
            }
            isProblem -> PromoCharacterPreset.BEFORE_WORRIED
            category == OnlinePromoCategory.HERBAL_HEALTH -> PromoCharacterPreset.EXPERT_DOCTOR
            category == OnlinePromoCategory.RESTAURANT_FASTFOOD -> PromoCharacterPreset.DELIVERY_SALESMAN
            isOffer -> PromoCharacterPreset.AFTER_HAPPY
            else -> PromoCharacterPreset.AMBASSADOR_MALE
        }
        val scenePreset = when {
            isProblem -> AdScenePreset.PROBLEM_SOLUTION
            category != null -> category.defaultAdScene
            else -> AdScenePreset.PRODUCT_SHOWCASE
        }
        val camMode = when {
            isOffer -> CinemaCameraMode.DRAMATIC_CLOSEUP_ZOOM
            isProblem -> CinemaCameraMode.SPEAKER_FOCUS_PAN
            else -> CinemaCameraMode.KEN_BURNS_PUSH_IN
        }
        val slidePos = when {
            isOffer && (BengaliKeywordMatcher.containsSmartWord(lower, "অর্ডার করুন") ||
                BengaliKeywordMatcher.containsSmartWord(lower, "order now")) -> AdSlidePosition.CTA_ENDING
            isProblem -> AdSlidePosition.LEFT_CHAR_RIGHT_PROD
            else -> AdSlidePosition.LEFT_CHAR_RIGHT_PROD
        }

        return ScriptAutoMatchResult(
            category = category,
            isProblemPhrase = isProblem,
            isOfferOrCtaPhrase = isOffer,
            suggestedExpr = expr,
            suggestedCharPreset = charPreset,
            suggestedScenePreset = scenePreset,
            suggestedCameraMode = camMode,
            suggestedSlidePosition = slidePos
        )
    }
}
