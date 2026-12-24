package com.example.data

/**
 * Cinema Camera Zoom & Shot Choreography Modes + Product Promotion & Offer System models.
 * Supports both automatic Bengali/English script detection and manual per-slide Studio overrides.
 */
enum class CinemaCameraMode(val key: String, val labelBn: String) {
    AUTO("auto", "অটো সিনেমা ক্যামেরা"),
    WIDE_ESTABLISHING("wide_establishing", "ওয়াইড এস্টাবলিশিং শট"),
    KEN_BURNS_PUSH_IN("push_in", "স্লো জুম ইন (Push-In)"),
    SPEAKER_FOCUS_PAN("speaker_pan", "স্পিকার ফোকাস প্যান"),
    DRAMATIC_CLOSEUP_ZOOM("dramatic_zoom", "ড্রামাটিক ক্লোজ-আপ জুম"),
    WALK_TRACKING_SHOT("walk_track", "হাঁটার ট্র্যাকিং শট"),
    HANDHELD_CINEMA("handheld", "হ্যান্ডহেল্ড সিনেমাটিক");

    companion object {
        fun fromKey(key: String): CinemaCameraMode =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) }
                ?: AUTO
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
                type.keywords.any { lower.contains(it.lowercase()) }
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
    DISCOUNT_PERCENT("discount", "শতাংশ ছাড় (%)", "৫০% ছাড়!", 0xFFDC2626.toInt(),
        listOf("ছাড়", "ছাড়", "ডিসকাউন্ট", "%", "discount", "off")),
    BUY_ONE_GET_ONE("bogo", "১টা কিনলে ১টা ফ্রি (BOGO)", "১+১ ফ্রি!", 0xFF7C3AED.toInt(),
        listOf("বাই ওয়ান", "বাই ওয়ান", "গেট ওয়ান", "১টা কিনলে", "1+1", "bogo", "buy one")),
    FREE_DELIVERY("free_delivery", "সারা দেশে ফ্রি ডেলিভারি", "ফ্রি ডেলিভারি", 0xFF059669.toInt(),
        listOf("ফ্রি ডেলিভারি", "ডেলিভারি ফ্রি", "free delivery", "free shipping")),
    CASH_ON_DELIVERY("cod", "ক্যাশ অন ডেলিভারি", "ক্যাশ অন ডেলিভারি", 0xFF0284C7.toInt(),
        listOf("ক্যাশ অন ডেলিভারি", "হাতে পেয়ে টাকা", "হাতে পেয়ে টাকা", "cod", "cash on delivery")),
    FLASH_SALE("flash_sale", "ফ্ল্যাশ সেল — সীমিত সময়", "ফ্ল্যাশ সেল!", 0xFFEA580C.toInt(),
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
                type.keywords.any { lower.contains(it.lowercase()) }
            } ?: DISCOUNT_PERCENT
        }
    }
}

data class PromoShowcaseSpec(
    val productType: PromoProductType,
    val offerType: PromoOfferType,
    val titleBn: String,
    val oldPriceBn: String,
    val newPriceBn: String,
    val badgeTextBn: String
)

object ProductPromoDetector {

    private val promoTriggerKeywords = listOf(
        "অফার", "ডিসকাউন্ট", "ছাড়", "ছাড়", "ফ্ল্যাশ সেল", "প্রমোশন", "প্রোডাক্ট", "পণ্য",
        "অর্ডার করুন", "এখনই অর্ডার", "ফ্রি ডেলিভারি", "ক্যাশ অন ডেলিভারি", "কম্বো", "বাই ওয়ান",
        "বাই ওয়ান", "স্টক সীমিত", "মূল্য মাত্র", "দাম মাত্র", "বিক্রি", "সেল চলছে",
        "promo", "offer", "discount", "flash sale", "order now", "free delivery", "bogo", "combo", "buy now"
    )

    fun resolvePromoIfActive(slide: MotionSlide): PromoShowcaseSpec? {
        val full = "${slide.settingDetails} ${slide.text}"
        val lower = full.lowercase()
        val autoDetected = promoTriggerKeywords.any { lower.contains(it) } ||
            Regex("\\d+%\\s*(ছাড়|ছাড়|off|discount)", RegexOption.IGNORE_CASE).containsMatchIn(lower)

        if (!slide.promoEnabled && !autoDetected) return null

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

        // Extract dynamic % discount if present in script
        val pctMatch = Regex("([0-9০-৯]{1,2})\\s*%").find(full)?.groupValues?.getOrNull(1)
        val badgeText = when {
            slide.promoDiscountLabel.isNotBlank() -> slide.promoDiscountLabel
            pctMatch != null -> "$pctMatch% ছাড়!"
            else -> offerType.defaultBadgeBn
        }

        val priceMatches = Regex("(?:৳|টাকা|BDT|tk\\.?)\\s*([0-9০-৯,]+)|([0-9০-৯,]+)\\s*(?:টাকা|৳)", RegexOption.IGNORE_CASE)
            .findAll(full)
            .map { m -> (m.groupValues[1].ifBlank { m.groupValues[2] }).trim() }
            .filter { it.isNotEmpty() }
            .toList()

        val oldPrice = slide.promoOldPrice.ifBlank {
            if (priceMatches.size >= 2) "৳${priceMatches[0]}" else "৳১,৫০০"
        }
        val newPrice = slide.promoNewPrice.ifBlank {
            when {
                priceMatches.size >= 2 -> "৳${priceMatches[1]}"
                priceMatches.size == 1 -> "৳${priceMatches[0]}"
                else -> "৳৭৫০"
            }
        }
        val title = slide.promoTitle.ifBlank { productType.labelBn }

        return PromoShowcaseSpec(
            productType = productType,
            offerType = offerType,
            titleBn = title,
            oldPriceBn = oldPrice,
            newPriceBn = newPrice,
            badgeTextBn = badgeText
        )
    }
}
