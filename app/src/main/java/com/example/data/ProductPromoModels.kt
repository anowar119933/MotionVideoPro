package com.example.data

/**
 * Cinema Camera Zoom & Shot Choreography Modes + Complete Section 12
 * Commercial Ad & Product Promotion System models.
 */
enum class CinemaCameraMode(val key: String, val labelBn: String) {
    AUTO("auto", "অটো সিনেমা ক্যামেরা"),
    WIDE_ESTABLISHING("wide_establishing", "ওয়াইড এস্টাবলিশিং শট"),
    KEN_BURNS_PUSH_IN("push_in", "স্লো জুম ইন (Push-In)"),
    DOLLY_PULL_OUT("dolly_out", "ডলি পুল-আউট (Zoom Out)"),
    DRONE_AERIAL("drone_aerial", "ড্রোন এরিয়াল শট"),
    LOW_ANGLE_HERO("low_angle", "লো-অ্যাঙ্গেল হিরো শট"),
    HIGH_ANGLE_OVERVIEW("high_angle", "হাই-অ্যাঙ্গেল ওভারভিউ"),
    ORBIT_REVEAL("orbit_reveal", "অরবিট রিভিল শট"),
    WHIP_PAN("whip_pan", "হুইপ প্যান (দ্রুত ঘোরানো)"),
    SPEAKER_FOCUS_PAN("speaker_pan", "স্পিকার ফোকাস প্যান"),
    DRAMATIC_CLOSEUP_ZOOM("dramatic_zoom", "ড্রামাটিক ক্লোজ-আপ জুম"),
    WALK_TRACKING_SHOT("walk_track", "হাঁটার ট্র্যাকিং শট"),
    HANDHELD_CINEMA("handheld", "হ্যান্ডহেল্ড সিনেমাটিক");

    companion object {
        fun fromKey(key: String): CinemaCameraMode =
            entries.firstOrNull {
                it.key.equals(key, ignoreCase = true) ||
                    it.name.equals(key, ignoreCase = true)
            } ?: when (key.trim().lowercase()) {
                "drone", "aerial", "drone_shot", "bird_eye", "birds_eye" -> DRONE_AERIAL
                "low", "hero", "low_angle_shot" -> LOW_ANGLE_HERO
                "high", "top_down", "top", "overhead", "high_angle_shot" -> HIGH_ANGLE_OVERVIEW
                "zoom_out", "pull_out", "dolly_pull_out" -> DOLLY_PULL_OUT
                "orbit", "arc", "pan_orbit" -> ORBIT_REVEAL
                "whip", "fast_pan" -> WHIP_PAN
                "zoom_in", "dolly_in", "dolly_push_in", "ken_burns" -> KEN_BURNS_PUSH_IN
                "closeup", "close_up", "dramatic", "dramatic_closeup" -> DRAMATIC_CLOSEUP_ZOOM
                "pan", "speaker", "speaker_focus", "turn_pan" -> SPEAKER_FOCUS_PAN
                "track", "tracking", "walk", "walk_tracking" -> WALK_TRACKING_SHOT
                "wide", "establishing", "master" -> WIDE_ESTABLISHING
                "shake", "hand_held" -> HANDHELD_CINEMA
                else -> AUTO
            }
    }
}

/**
 * Section 12 (ক): Promotional Character Presets
 */
enum class PromoCharacterPreset(
    val key: String,
    val labelBn: String,
    val roleId: String,
    val defaultExpr: CharacterExpression
) {
    AMBASSADOR_MALE("ambassador_male", "প্রেজেন্টার (ছেলে)", "brand_ambassador_male", CharacterExpression.HAPPY),
    AMBASSADOR_FEMALE("ambassador_female", "প্রেজেন্টার (মেয়ে)", "brand_ambassador_female", CharacterExpression.HAPPY),
    BEFORE_WORRIED("before_customer", "সমস্যাগ্রস্ত কাস্টমার", "before_customer", CharacterExpression.SAD_CRYING),
    AFTER_HAPPY("after_customer", "সন্তুষ্ট কাস্টমার (👍)", "after_customer", CharacterExpression.BUSINESS_VICTORY_TRIUMPH),
    EXPERT_DOCTOR("expert_doctor", "বিশেষজ্ঞ / ডাক্তার", "doctor", CharacterExpression.EXPLAINING),
    DELIVERY_SALESMAN("delivery_sales", "ডেলিভারি / সেলসম্যান", "delivery_rider", CharacterExpression.HAPPY);

    companion object {
        fun fromKey(key: String): PromoCharacterPreset =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) }
                ?: AMBASSADOR_MALE
    }
}

/**
 * Section 12 (খ): 6 Commercial Ad Scene Presets
 */
enum class AdScenePreset(val key: String, val labelBn: String, val keywords: List<String>) {
    PRODUCT_SHOWCASE("showcase", "৩ডি পডিয়াম ও আনবক্সিং",
        listOf("আনবক্স", "শোকেস", "পডিয়াম", "পডিয়াম", "showcase", "unboxing", "launch")),
    PROBLEM_SOLUTION("problem_solution", "প্রবলেম ও সলিউশন",
        listOf("সমস্যা", "সমাধান", "problem", "solution", "ভুগছেন")),
    BEFORE_VS_AFTER("before_after", "তুলনামূলক (Before vs After)",
        listOf("আগে", "পরে", "তুলনা", "সাধারণ", "পার্থক্য", "before", "after", "vs", "ordinary")),
    PRODUCT_IN_ACTION("in_action", "লাইভ ব্যবহারের দৃশ্য",
        listOf("ব্যবহার", "ইউজ", "লাইভ", "use", "action", "routine", "কিভাবে ব্যবহার")),
    CUSTOMER_REVIEW("review", "কাস্টমার রিভিউ ও টেস্টিমোনিয়াল",
        listOf("রিভিউ", "প্রশংসা", "মতামত", "গ্রাহক", "টেস্টিমোনিয়াল", "review", "testimonial", "feedback")),
    ORDER_DELIVERY("order_delivery", "অর্ডার ও ডেলিভারি সিন",
        listOf("ডেলিভারি", "পার্সেল", "অর্ডার", "কুরিয়ার", "কুরিয়ার", "হাতে পেয়ে", "delivery", "parcel", "order"));

    companion object {
        fun fromKey(key: String): AdScenePreset =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) }
                ?: PRODUCT_SHOWCASE

        fun detectFromText(text: String): AdScenePreset {
            val lower = text.lowercase()
            return entries.firstOrNull { preset ->
                preset.keywords.any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
            } ?: PRODUCT_SHOWCASE
        }
    }
}

/**
 * Section 12 (গ): Slide Positions & Ad Camera Layouts
 */
enum class AdSlidePosition(val key: String, val labelBn: String) {
    LEFT_CHAR_RIGHT_PROD("left_char", "বামে ক্যারেক্টার, ডানে প্রোডাক্ট"),
    RIGHT_CHAR_LEFT_PROD("right_char", "ডানে ক্যারেক্টার, বামে প্রোডাক্ট"),
    CENTER_HERO_FOCUS("center_hero", "সেন্টার জুম-ইন হিরো"),
    SLIDE_IN_FEATURES("slide_features", "স্লাইডিং ফিচার কার্ড"),
    PIP_PRESENTER("pip", "পিকচার-ইন-পিকচার (PiP)"),
    CTA_ENDING("cta_ending", "CTA অর্ডার এন্ডিং স্লাইড");

    companion object {
        fun fromKey(key: String): AdSlidePosition =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) }
                ?: LEFT_CHAR_RIGHT_PROD
    }
}

/**
 * Section 12 (ঘ): Guarantee & Trust Badges
 */
enum class PromoTrustBadge(val key: String, val labelBn: String, val badgeHex: Int) {
    ORIGINAL_100("original", "১০০% অরিজিনাল", 0xFF059669.toInt()),
    COD_AVAILABLE("cod", "ক্যাশ অন ডেলিভারি", 0xFF0284C7.toInt()),
    MONEY_BACK("money_back", "মানি ব্যাক গ্যারান্টি", 0xFF7C3AED.toInt()),
    FIVE_STAR("five_star", "৫ স্টার রেটিং ★", 0xFFD97706.toInt());

    companion object {
        fun parseCsv(csv: String): Set<PromoTrustBadge> {
            if (csv.isBlank()) return setOf(ORIGINAL_100, FIVE_STAR)
            return csv.split(',')
                .mapNotNull { token -> entries.firstOrNull { it.key.equals(token.trim(), ignoreCase = true) } }
                .toSet()
        }

        fun toCsv(set: Set<PromoTrustBadge>): String = set.joinToString(",") { it.key }
    }
}

/**
 * Custom Logo / Image Overlay Anchor Position
 */
enum class OverlayAnchorPosition(val key: String, val labelBn: String) {
    TOP_LEFT("top_left", "উপরে বামে"),
    TOP_RIGHT("top_right", "উপরে ডানে"),
    BOTTOM_LEFT("bottom_left", "নিচে বামে"),
    BOTTOM_RIGHT("bottom_right", "নিচে ডানে"),
    CENTER("center", "মাঝখানে");

    companion object {
        fun fromKey(key: String): OverlayAnchorPosition =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) }
                ?: TOP_LEFT
    }
}

enum class PromoProductType(
    val key: String,
    val labelBn: String,
    val primaryHex: Int,
    val accentHex: Int,
    val keywords: List<String>
) {
    SKINCARE_COSMETIC("skincare", "স্কিনকেয়ার / কসমেটিক্স", 0xFFEC4899.toInt(), 0xFFFCE7F3.toInt(),
        listOf("ক্রিম", "সিরাম", "শ্যাম্পু", "সাবান", "তেল", "কসমেটিক", "স্কিনকেয়ার", "স্কিনকেয়ার", "cream", "serum", "shampoo", "oil", "beauty", "skincare")),
    FASHION_APPAREL("fashion", "পোশাক / পাঞ্জাবি / শাড়ি", 0xFF7C3AED.toInt(), 0xFFFACC15.toInt(),
        listOf("পাঞ্জাবি", "শাড়ি", "শাড়ি", "থ্রি-পিস", "শার্ট", "টি-শার্ট", "জামা", "কাপড়", "কাপড়", "জুতা", "panjabi", "saree", "dress", "shirt", "fashion", "shoe")),
    TECH_GADGET("tech", "গ্যাজেট / মোবাইল / ঘড়ি", 0xFF0284C7.toInt(), 0xFF38BDF8.toInt(),
        listOf("মোবাইল", "ফোন", "স্মার্টওয়াচ", "স্মার্টওয়াচ", "ঘড়ি", "ঘড়ি", "ইয়ারবাড", "ইয়ারবাড", "হেডফোন", "গ্যাজেট", "ল্যাপটপ", "phone", "watch", "earbud", "gadget", "laptop")),
    FOOD_GROCERY("food", "খাবার / মধু / তেল / মসলা", 0xFFEA580C.toInt(), 0xFFFDE047.toInt(),
        listOf("মধু", "ঘি", "খেজুর", "সরিষার তেল", "চাল", "খাবার", "মসলা", "চা পাতা", "মিষ্টি", "honey", "ghee", "dates", "food", "organic", "grocery")),
    HEALTH_CARE("health", "স্বাস্থ্য ও সাপ্লিমেন্ট", 0xFF059669.toInt(), 0xFFA7F3D0.toInt(),
        listOf("ভিটামিন", "ওষুধ", "সাপ্লিমেন্ট", "স্বাস্থ্য", "ক্যাপসুল", "medicine", "health", "vitamin", "supplement")),
    PREMIUM_BOX("premium_box", "প্রিমিয়াম প্রোডাক্ট বক্স", 0xFFD97706.toInt(), 0xFFFDE68A.toInt(),
        listOf("প্রোডাক্ট", "পণ্য", "প্যাকেজ", "গিফট বক্স", "কম্বো", "অর্ডার", "product", "package", "box", "combo", "item"));

    companion object {
        fun fromKey(key: String): PromoProductType =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) }
                ?: PREMIUM_BOX

        fun detectFromText(text: String): PromoProductType {
            val lower = text.lowercase()
            return entries.firstOrNull { type ->
                type.keywords.any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
            } ?: PREMIUM_BOX
        }
    }
}

enum class PromoOfferType(
    val key: String,
    val labelBn: String,
    val defaultBadgeBn: String,
    val badgeHex: Int,
    val keywords: List<String>
) {
    DISCOUNT_PERCENT("discount", "ডিসকাউন্ট (% ছাড়)", "বিশেষ ছাড়!", 0xFFDC2626.toInt(),
        listOf("ছাড়", "ছাড়", "ডিসকাউন্ট", "%", "শতাংশ", "discount", "off")),
    SPECIAL_OFFER("special", "স্পেশাল অফার", "স্পেশাল অফার", 0xFFD97706.toInt(),
        listOf("স্পেশাল", "বিশেষ অফার", "special offer")),
    BUY_ONE_GET_ONE("bogo", "১টা কিনলে ১টা ফ্রি (BOGO)", "১+১ ফ্রি!", 0xFF7C3AED.toInt(),
        listOf("বাই ওয়ান", "বাই ওয়ান", "গেট ওয়ান", "১টা কিনলে", "1+1", "১+১", "bogo", "buy one")),
    FREE_DELIVERY("free_delivery", "সারা দেশে ফ্রি ডেলিভারি", "ফ্রি ডেলিভারি", 0xFF059669.toInt(),
        listOf("ফ্রি ডেলিভারি", "ডেলিভারি ফ্রি", "free delivery", "free shipping")),
    CASH_ON_DELIVERY("cod", "ক্যাশ অন ডেলিভারি", "ক্যাশ অন ডেলিভারি", 0xFF0284C7.toInt(),
        listOf("ক্যাশ অন ডেলিভারি", "হাতে পেয়ে টাকা", "হাতে পেয়ে টাকা", "cod", "cash on delivery")),
    FLASH_SALE("flash_sale", "ফ্ল্যাশ সেল — সীমিত সময়", "সীমিত সময়ের জন্য", 0xFFEA580C.toInt(),
        listOf("ফ্ল্যাশ সেল", "সীমিত সময়", "সীমিত সময়", "আজকের অফার", "flash sale", "limited time")),
    COMBO_BUNDLE("combo", "বিশাল কম্বো অফার", "কম্বো প্যাক!", 0xFFDB2777.toInt(),
        listOf("কম্বো", "প্যাকেজ অফার", "বান্ডেল", "combo", "bundle")),
    LIMITED_STOCK("limited_stock", "স্টক সীমিত — আজই অর্ডার", "স্টক সীমিত!", 0xFFB91C1C.toInt(),
        listOf("স্টক সীমিত", "শেষ হয়ে যাচ্ছে", "শেষ হয়ে যাচ্ছে", "limited stock", "hurry"));

    companion object {
        fun fromKey(key: String): PromoOfferType =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) }
                ?: DISCOUNT_PERCENT

        fun detectFromText(text: String): PromoOfferType {
            val lower = text.lowercase()
            return entries.firstOrNull { type ->
                type.keywords.any { kw ->
                    if (kw == "%" || kw == "1+1" || kw == "১+১") lower.contains(kw)
                    else BengaliKeywordMatcher.containsSmartWord(lower, kw)
                }
            } ?: SPECIAL_OFFER
        }
    }
}

data class PromoShowcaseSpec(
    val productType: PromoProductType,
    val offerType: PromoOfferType,
    val titleBn: String,
    val oldPriceBn: String,
    val newPriceBn: String,
    val badgeTextBn: String,
    val scenePreset: AdScenePreset = AdScenePreset.PRODUCT_SHOWCASE,
    val slidePosition: AdSlidePosition = AdSlidePosition.LEFT_CHAR_RIGHT_PROD,
    val characterPreset: PromoCharacterPreset = PromoCharacterPreset.AMBASSADOR_MALE,
    val trustBadges: Set<PromoTrustBadge> = setOf(PromoTrustBadge.ORIGINAL_100, PromoTrustBadge.FIVE_STAR),
    val features: List<String> = listOf("১০০% খাঁটি ও মানসম্মত", "দ্রুত হোম ডেলিভারি", "সহজ রিটার্ন সুবিধা"),
    val website: String = "www.yourshop.com",
    val whatsapp: String = "০১৭XX-XXXXXX",
    val showHighlightFx: Boolean = true,
    val showCountdown: Boolean = true,
    val showPaymentLogos: Boolean = true,
    val logoPosition: OverlayAnchorPosition = OverlayAnchorPosition.TOP_LEFT,
    val useCustomImage: Boolean = true,
    val productImageIndex: Int = -1,
    val ctaLabelText: String = "",
    val onlineCategory: OnlinePromoCategory? = null
)

object ProductPromoDetector {

    private val promoTriggerKeywords = listOf(
        "অফার", "ডিসকাউন্ট", "ফ্ল্যাশ সেল", "প্রমোশন", "বিজ্ঞাপন",
        "অর্ডার করুন", "এখনই অর্ডার", "ফ্রি ডেলিভারি", "ক্যাশ অন ডেলিভারি", "কম্বো অফার",
        "বাই ওয়ান", "বাই ওয়ান", "স্টক সীমিত", "মূল্য মাত্র", "দাম মাত্র", "সেল চলছে",
        "১+১", "1+1", "ছাড় চলছে", "ছাড় চলছে", "বিশেষ ছাড়", "বিশেষ ছাড়",
        "promo", "offer", "discount", "flash sale", "order now", "free delivery",
        "cash on delivery", "bogo", "buy now"
    )

    private val discountPercentRegex = Regex(
        "([0-9০-৯]{1,3})\\s*(?:%|শতাংশ)(?:\\s*(?:ছাড়|ছাড়|অফ|ডিসকাউন্ট|off|discount))?",
        RegexOption.IGNORE_CASE
    )
    private val explicitDiscountOfferRegex = Regex(
        "([0-9০-৯]{1,3})\\s*(?:%|শতাংশ)\\s*(?:ছাড়|ছাড়|অফ|ডিসকাউন্ট|off|discount)",
        RegexOption.IGNORE_CASE
    )

    fun extractExactDiscountPercent(text: String): String? =
        discountPercentRegex.find(text)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }

    fun resolvePromoIfActive(slide: MotionSlide): PromoShowcaseSpec? {
        val full = "${slide.settingDetails} ${slide.text}"
        val lower = full.lowercase()
        val hasExplicitCommercialCue = promoTriggerKeywords.any { kw ->
            if (kw == "১+১" || kw == "1+1") lower.contains(kw)
            else BengaliKeywordMatcher.containsSmartWord(lower, kw)
        } || explicitDiscountOfferRegex.containsMatchIn(lower)

        // NEVER auto-trigger promo just because an everyday noun matched OnlinePromoCategory!
        if (!slide.promoEnabled && !hasExplicitCommercialCue) return null

        val scriptMatch = OnlinePromoScriptMatcher.analyzeAudioScriptSlide(slide.text, slide.settingDetails)
        val explicitCategory = OnlinePromoCategory.fromKey(slide.onlinePromoCategoryKey)
        val resolvedCategory = explicitCategory ?: scriptMatch.category

        val productType = if (slide.promoProductKey.isNotBlank()) {
            PromoProductType.fromKey(slide.promoProductKey)
        } else {
            PromoProductType.detectFromText(full)
        }
        val offerType = if (slide.promoOfferKey.isNotBlank()) {
            PromoOfferType.fromKey(slide.promoOfferKey)
        } else {
            PromoOfferType.detectFromText(full)
        }
        val scenePreset = if (slide.promoScenePresetKey.isNotBlank()) {
            AdScenePreset.fromKey(slide.promoScenePresetKey)
        } else {
            scriptMatch.suggestedScenePreset
        }
        val slidePosition = if (slide.promoSlidePositionKey.isNotBlank()) {
            AdSlidePosition.fromKey(slide.promoSlidePositionKey)
        } else {
            scriptMatch.suggestedSlidePosition
        }
        val charPreset = if (slide.promoCharacterPresetKey.isNotBlank()) {
            PromoCharacterPreset.fromKey(slide.promoCharacterPresetKey)
        } else {
            scriptMatch.suggestedCharPreset
        }

        val exactPct = extractExactDiscountPercent(full)
        val badgeText = when {
            slide.promoDiscountLabel.isNotBlank() -> slide.promoDiscountLabel
            exactPct != null -> "$exactPct% ছাড়!"
            else -> offerType.defaultBadgeBn
        }

        val priceMatches = Regex("(?:৳|টাকা|BDT|tk\\.?)\\s*([0-9০-৯,]+)|([0-9০-৯,]+)\\s*(?:টাকা|৳)", RegexOption.IGNORE_CASE)
            .findAll(full)
            .map { m -> (m.groupValues[1].ifBlank { m.groupValues[2] }).trim() }
            .filter { it.isNotEmpty() }
            .toList()

        // Never fabricate fake ৳১,৫০০ / ৳৭৫০ prices when script/user didn't provide them!
        val oldPrice = slide.promoOldPrice.ifBlank {
            if (priceMatches.size >= 2) "৳${priceMatches[0]}" else ""
        }
        val newPrice = slide.promoNewPrice.ifBlank {
            when {
                priceMatches.size >= 2 -> "৳${priceMatches[1]}"
                priceMatches.size == 1 -> "৳${priceMatches[0]}"
                else -> ""
            }
        }
        val title = slide.promoTitle.ifBlank { productType.labelBn }
        val features = slide.promoFeaturesText
            .split('|', '\n', ',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(4)
            .ifEmpty { listOf("১০০% অরিজিনাল ও খাঁটি", "সারা দেশে দ্রুত ডেলিভারি", "হাতে পেয়ে মূল্য পরিশোধ") }

        return PromoShowcaseSpec(
            productType = productType,
            offerType = offerType,
            titleBn = title,
            oldPriceBn = oldPrice,
            newPriceBn = newPrice,
            badgeTextBn = badgeText,
            scenePreset = scenePreset,
            slidePosition = slidePosition,
            characterPreset = charPreset,
            trustBadges = PromoTrustBadge.parseCsv(slide.promoTrustBadgesCsv),
            features = features,
            website = slide.promoWebsite.ifBlank { "www.yourshop.com" },
            whatsapp = slide.promoWhatsapp.ifBlank { "০১৭XX-XXXXXX" },
            showHighlightFx = slide.promoShowHighlightFx,
            showCountdown = slide.promoShowCountdown,
            showPaymentLogos = slide.promoShowPaymentLogos,
            logoPosition = OverlayAnchorPosition.fromKey(slide.promoLogoPositionKey),
            useCustomImage = slide.promoUseCustomImage,
            productImageIndex = slide.promoImageIndex,
            ctaLabelText = slide.ctaLabel,
            onlineCategory = resolvedCategory
        )
    }
}
