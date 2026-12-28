package com.example.data

import com.example.data.ProductCatalog.ProductItem
import com.example.data.ProductCatalog.ProductSubCategory as Cat
import com.example.data.ProductCatalog.ProductVisualShape as Shape

/**
 * ২. হোমমেড প্রোডাক্ট লিস্ট (Homemade Products) — ক থেকে ঘ পর্যন্ত সম্পূর্ণ তালিকা।
 */
internal object HomemadeProductsData {

    private fun h(
        key: String,
        nameBn: String,
        logoTag: String,
        cat: Cat,
        shape: Shape,
        p: Long,
        s: Long,
        a: Long,
        vararg kw: String
    ) = ProductItem(key, nameBn, logoTag, cat, shape, p.toInt(), s.toInt(), a.toInt(), kw.toList())

    val ITEMS: List<ProductItem> = listOf(
        // === ক. হোমমেড খাবার ও বেকারি (Food & Bakery) ===
        h("hm_birthday_cake", "বার্থডে / থিম কেক", "CK", Cat.HM_FOOD_BAKERY, Shape.CAKE_DESSERT, 0xFFEC4899, 0xFFFCE7F3, 0xFFFACC15,
            "বার্থডে কেক", "কাস্টমাইজড থিম কেক", "থিম কেক", "কেক", "birthday cake", "theme cake", "cake"),
        h("hm_jar_cake", "জার কেক / কাপ কেক", "JC", Cat.HM_FOOD_BAKERY, Shape.CAKE_DESSERT, 0xFFDB2777, 0xFFFDE68A, 0xFF78350F,
            "জার কেক", "কাপ কেক", "jar cake", "cup cake", "cupcake"),
        h("hm_brownie", "ব্রাউনি / চিজকেক", "BR", Cat.HM_FOOD_BAKERY, Shape.CAKE_DESSERT, 0xFF451A03, 0xFFFDE68A, 0xFFEC4899,
            "ব্রাউনি", "চিজকেক", "brownie", "cheesecake"),
        h("hm_pudding", "পুডিং", "PD", Cat.HM_FOOD_BAKERY, Shape.CAKE_DESSERT, 0xFFD97706, 0xFFFEF3C7, 0xFF78350F,
            "পুডিং", "ক্যারামেল পুডিং", "pudding"),
        h("hm_laddu_sandesh", "লাড্ডু / সন্দেশ", "LD", Cat.HM_FOOD_BAKERY, Shape.PITHA_SWEET, 0xFFF59E0B, 0xFFFEF08A, 0xFFEA580C,
            "লাড্ডু", "সন্দেশ", "laddu", "sandesh"),
        h("hm_pitha", "পিঠা (পাটিসাপটা/ভাপা/পুলি/নকশি)", "PT", Cat.HM_FOOD_BAKERY, Shape.PITHA_SWEET, 0xFFC2410C, 0xFFFDE68A, 0xFF15803D,
            "পাটিসাপটা", "ভাপা পিঠা", "পুলি পিঠা", "নকশি পিঠা", "পিঠা", "pitha", "patishapta", "bhapa pitha"),

        h("hm_somocha", "সমুচা / সিঙ্গারা", "SM", Cat.HM_FOOD_BAKERY, Shape.FROZEN_SNACK, 0xFFD97706, 0xFFFEF3C7, 0xFF92400E,
            "সমুচা", "সিঙ্গারা", "সিঙাড়া", "somocha", "samosa", "singara"),
        h("hm_roll", "রোল (চিকেন/ভেজিটেবল)", "RL", Cat.HM_FOOD_BAKERY, Shape.FROZEN_SNACK, 0xFFEA580C, 0xFFFED7AA, 0xFF16A34A,
            "চিকেন রোল", "ভেজিটেবল রোল", "স্প্রিং রোল", "chicken roll", "vegetable roll"),
        h("hm_nuggets", "নাগেটস / ফিশ ফিঙ্গার", "NG", Cat.HM_FOOD_BAKERY, Shape.FROZEN_SNACK, 0xFFB45309, 0xFFFEF08A, 0xFF0284C7,
            "নাগেটস", "ফিশ ফিঙ্গার", "চিকেন নাগেটস", "nuggets", "fish finger"),
        h("hm_paratha", "ফ্রোজেন পরোটা", "PR", Cat.HM_FOOD_BAKERY, Shape.FROZEN_SNACK, 0xFFCA8A04, 0xFFFFFBEB, 0xFF78350F,
            "পরোটা", "ফ্রোজেন পরোটা", "paratha"),
        h("hm_momo", "মমস (মোমো)", "MM", Cat.HM_FOOD_BAKERY, Shape.FROZEN_SNACK, 0xFFDC2626, 0xFFF8FAFC, 0xFFF59E0B,
            "মমস", "মোমো", "momos", "momo"),
        h("hm_kabab_patties", "কাবাব / পেটিস", "KB", Cat.HM_FOOD_BAKERY, Shape.FROZEN_SNACK, 0xFF9A3412, 0xFFFDE68A, 0xFF15803D,
            "কাবাব", "পেটিস", "ফ্রোজেন ফুড", "kabab", "patties", "frozen food"),

        h("hm_naru", "নাড়ু (নারকেল ও তিলের)", "NR", Cat.HM_FOOD_BAKERY, Shape.PITHA_SWEET, 0xFF92400E, 0xFFFEF3C7, 0xFFF59E0B,
            "নারকেল নাড়ু", "নারকেল নাড়ু", "তিলের নাড়ু", "তিলের নাড়ু", "নাড়ু", "নাড়ু", "naru"),
        h("hm_moya", "মোয়া / খইয়ের মুড়কি", "MY", Cat.HM_FOOD_BAKERY, Shape.PITHA_SWEET, 0xFFD97706, 0xFFFEF9C3, 0xFF78350F,
            "মোয়া", "মোয়া", "খইয়ের মুড়কি", "খইয়ের মুড়কি", "মুড়কি", "মুড়কি", "moya", "murki"),
        h("hm_nimki_goja", "নিমকি / গজা / বাতাসা", "NM", Cat.HM_FOOD_BAKERY, Shape.CHIPS_BAG, 0xFFB45309, 0xFFFDE68A, 0xFFDC2626,
            "নিমকি", "গজা", "বাতাসা", "রোস্টেড বাদাম", "nimki", "goja", "batasha"),
        h("hm_chanachur", "হোমমেড চানাচুর", "CN", Cat.HM_FOOD_BAKERY, Shape.CHIPS_BAG, 0xFFEA580C, 0xFFFDE047, 0xFF15803D,
            "হোমমেড চানাচুর", "ঘরের তৈরি চানাচুর", "homemade chanachur"),

        h("hm_achar_bombay", "বোম্বাই মরিচের আচার", "BM", Cat.HM_FOOD_BAKERY, Shape.PICKLE_JAR, 0xFFDC2626, 0xFFFCA5A5, 0xFFFACC15,
            "বোম্বাই মরিচের আচার", "বোম্বাই মরিচ", "bombay chili pickle"),
        h("hm_achar_tetul", "তেঁতুল ও বরইয়ের আচার", "TT", Cat.HM_FOOD_BAKERY, Shape.PICKLE_JAR, 0xFF7C2D12, 0xFFFDE68A, 0xFFDC2626,
            "তেঁতুলের আচার", "বরইয়ের আচার", "বরইয়ের আচার", "tetul achar", "boroi achar"),
        h("hm_achar_satkora", "সাতকড়ার আচার", "SK", Cat.HM_FOOD_BAKERY, Shape.PICKLE_JAR, 0xFF65A30D, 0xFFFEF08A, 0xFF9A3412,
            "সাতকড়ার আচার", "সাতকড়ার আচার", "satkora pickle"),
        h("hm_balachao", "শুঁটকির বালাচাও", "BC", Cat.HM_FOOD_BAKERY, Shape.PICKLE_JAR, 0xFFB91C1C, 0xFFFED7AA, 0xFF78350F,
            "শুঁটকির বালাচাও", "বালাচাও", "balachao"),

        h("hm_ghani_oil", "ঘানি ভাঙা খাঁটি সরিষার তেল", "GH", Cat.HM_FOOD_BAKERY, Shape.OIL_BOTTLE, 0xFFB45309, 0xFFFDE047, 0xFF15803D,
            "ঘানি ভাঙা", "খাঁটি সরিষার তেল", "ghani oil", "cold pressed mustard oil"),
        h("hm_hand_spice", "হাতে ভাজা গুঁড়া মশলা", "HM", Cat.HM_FOOD_BAKERY, Shape.SPICE_POUCH, 0xFF991B1B, 0xFFFDE047, 0xFF16A34A,
            "হাতে ভাজা মশলা", "হাতে ভাজা গুঁড়া মশলা", "হাতে ভাজা গুঁড়া মশলা", "হোমমেড মশলা", "homemade spice"),
        h("hm_gawa_ghee", "গাওয়া ঘি", "GG", Cat.HM_FOOD_BAKERY, Shape.GHEE_JAR, 0xFFD97706, 0xFFFEF08A, 0xFF15803D,
            "গাওয়া ঘি", "গাওয়া ঘি", "খাঁটি ঘি", "gawa ghee", "pure ghee"),
        h("hm_sundarban_honey", "সুন্দরবনের খাঁটি মধু", "SH", Cat.HM_FOOD_BAKERY, Shape.SPREAD_JAR, 0xFFB45309, 0xFFFACC15, 0xFF15803D,
            "সুন্দরবনের মধু", "চাকের মধু", "খাঁটি মধু", "sundarban honey", "raw honey"),
        h("hm_patali_gur", "খেজুরের পাটালি / ঝোলা গুড়", "PG", Cat.HM_FOOD_BAKERY, Shape.JAGGERY_POT, 0xFF78350F, 0xFFFDE68A, 0xFF16A34A,
            "পাটালি গুড়", "পাটালি গুড়", "ঝোলা গুড়", "ঝোলা গুড়", "patali gur", "jhola gur"),
        h("hm_red_atta", "লাল আটা", "RA", Cat.HM_FOOD_BAKERY, Shape.FLOUR_GRAIN_PACK, 0xFF9A3412, 0xFFFED7AA, 0xFF15803D,
            "লাল আটা", "red atta", "whole wheat flour"),
        h("hm_dheki_rice", "ঢেঁকি ছাঁটা চাল", "DR", Cat.HM_FOOD_BAKERY, Shape.RICE_SACK, 0xFF78350F, 0xFFFEF3C7, 0xFF15803D,
            "ঢেঁকি ছাঁটা চাল", "ঢেঁকিছাঁটা চাল", "dheki rice"),
        h("hm_rice_flour", "চালের গুঁড়া", "RF", Cat.HM_FOOD_BAKERY, Shape.FLOUR_GRAIN_PACK, 0xFF0F766E, 0xFFF8FAFC, 0xFFFACC15,
            "চালের গুঁড়া", "চালের গুঁড়া", "rice flour"),

        h("hm_cerelac", "হোমমেড সেরেলাক / ওটস মিক্স", "BF", Cat.HM_FOOD_BAKERY, Shape.BABY_FOOD_JAR, 0xFF0EA5E9, 0xFFFEF3C7, 0xFFEC4899,
            "হোমমেড সেরেলাক", "সেরেলাক", "ওটস মিক্স", "বেবি ফুড", "cerelac", "oats mix", "baby food"),

        // === খ. হোমমেড স্কিনকেয়ার ও কসমেটিকস ===
        h("hm_herbal_soap", "অর্গ্যানিক / হারবাল সাবান", "HS", Cat.HM_SKINCARE, Shape.SOAP_BAR, 0xFF15803D, 0xFFD9F99D, 0xFFD97706,
            "নিম সাবান", "হলুদ সাবান", "অ্যালোভেরা সাবান", "চন্দন সাবান", "কফি সাবান", "হারবাল সাবান", "অর্গ্যানিক সাবান", "herbal soap", "organic soap"),
        h("hm_herbal_oil", "হারবাল হেয়ার অয়েল", "HO", Cat.HM_SKINCARE, Shape.COSMETIC_BOTTLE, 0xFF166534, 0xFFFEF08A, 0xFFDC2626,
            "হারবাল তেল", "হারবাল হেয়ার অয়েল", "হারবাল হেয়ার অয়েল", "অর্গানিক হেয়ার অয়েল", "অর্গ্যানিক হেয়ার অয়েল", "হোমমেড হেয়ার অয়েল", "জবা তেল", "মেথি তেল", "আমলকি তেল", "ব্রাহ্মী তেল", "কালোজিরা তেল", "herbal hair oil", "organic hair oil"),
        h("hm_hair_pack", "হেয়ার প্যাক ও হেয়ার সিরাম", "HP", Cat.HM_SKINCARE, Shape.COSMETIC_BOTTLE, 0xFF059669, 0xFFCCFBF1, 0xFFFACC15,
            "হেয়ার প্যাক", "হেয়ার প্যাক", "হেয়ার সিরাম", "হেয়ার সিরাম", "hair pack", "hair serum"),
        h("hm_facepack", "ফেসপ্যাক ও স্ক্রাব (উপটান/মুলতানি)", "FP", Cat.HM_SKINCARE, Shape.CREAM_JAR, 0xFFD97706, 0xFFFEF3C7, 0xFF15803D,
            "উপটান", "মুলতানি মাটি", "চন্দন গুঁড়া", "চন্দন গুঁড়া", "কফি স্ক্রাব", "ফেসপ্যাক", "স্ক্রাব", "ubtan", "face pack", "scrub"),
        h("hm_lip_scrub", "লিপ স্ক্রাব / অ্যালোভেরা জেল", "AV", Cat.HM_SKINCARE, Shape.CREAM_JAR, 0xFF16A34A, 0xFFDCFCE7, 0xFFEC4899,
            "লিপ স্ক্রাব", "অ্যালোভেরা জেল", "এলোভেরা জেল", "aloe vera gel", "lip scrub"),
        h("hm_rose_water", "রোজ ওয়াটার (গোলাপ জল)", "RW", Cat.HM_SKINCARE, Shape.COSMETIC_BOTTLE, 0xFFEC4899, 0xFFFCE7F3, 0xFF15803D,
            "রোজ ওয়াটার", "রোজ ওয়াটার", "গোলাপ জল", "rose water"),
        h("hm_organic_mehedi", "অর্গ্যানিক মেহেদি কোণ", "OM", Cat.HM_SKINCARE, Shape.MEHEDI_CONE, 0xFF14532D, 0xFFFACC15, 0xFFDC2626,
            "অর্গ্যানিক মেহেদি", "অর্গানিক মেহেদি", "হোমমেড মেহেদি", "ব্রাইডাল মেহেদি", "মেহেদি কোন", "মেহেদি কোণ", "organic henna", "organic mehedi"),

        // === গ. হস্তশিল্প ও ডেকোরেশন (Handmade Crafts & Decor) ===
        h("hc_saree", "হ্যান্ডপেইন্টেড শাড়ি", "SR", Cat.HM_CRAFTS, Shape.HANDPAINTED_TEXTILE, 0xFFDB2777, 0xFFFDE047, 0xFF7C3AED,
            "হ্যান্ডপেইন্টেড শাড়ি", "হ্যান্ডপেইন্টেড শাড়ি", "হ্যান্ডপেইন্ট শাড়ি", "হ্যান্ডপেইন্ট শাড়ি", "handpainted saree"),
        h("hc_panjabi_kurti", "হ্যান্ডপেইন্টেড পাঞ্জাবি / কুর্তি", "PK", Cat.HM_CRAFTS, Shape.HANDPAINTED_TEXTILE, 0xFF7C3AED, 0xFFFEF3C7, 0xFFEC4899,
            "হ্যান্ডপেইন্টেড পাঞ্জাবি", "হ্যান্ডপেইন্টেড কুর্তি", "কুর্তি", "handpainted panjabi", "kurti"),
        h("hc_bedsheet", "বেডশিট / কুশন কভার / টোট ব্যাগ", "BD", Cat.HM_CRAFTS, Shape.HANDPAINTED_TEXTILE, 0xFF0284C7, 0xFFE0F2FE, 0xFFF59E0B,
            "বেডশিট", "কুশন কভার", "টোট ব্যাগ", "bedsheet", "cushion cover", "tote bag"),
        h("hc_clay_jewelry", "মাটি ও কাঠের গহনা", "JW", Cat.HM_CRAFTS, Shape.JEWELRY_CARD, 0xFFB45309, 0xFFFDE68A, 0xFFDC2626,
            "মাটির গহনা", "কাঠের গহনা", "কাপড়ের গহনা", "কাপড়ের গহনা", "পুঁতির গহনা", "clay jewelry", "wooden jewelry"),
        h("hc_resin_jewelry", "রেজিনের গহনা / কানের দুল / লকেট", "RS", Cat.HM_CRAFTS, Shape.JEWELRY_CARD, 0xFF06B6D4, 0xFFEDE9FE, 0xFFEC4899,
            "রেজিনের গহনা", "রেজিন", "কানের দুল", "লকেট", "চাবির রিং", "resin", "earrings", "pendant", "keychain"),
        h("hc_jute_decor", "পাটের শোপিস / টেবিল ম্যাট", "JT", Cat.HM_CRAFTS, Shape.CRAFT_DECOR, 0xFF92400E, 0xFFFDE68A, 0xFF15803D,
            "পাটের শোপিস", "টেবিল ম্যাট", "ওয়াল হ্যাংগিং", "ওয়াল হ্যাংগিং", "jute craft", "table mat", "wall hanging"),
        h("hc_crochet_doll", "ক্রোশেট (কুশিকাটা) পুতুল", "CR", Cat.HM_CRAFTS, Shape.CRAFT_DECOR, 0xFFEC4899, 0xFFFCE7F3, 0xFF7C3AED,
            "ক্রোশেট পুতুল", "কুশিকাটা পুতুল", "কুশিকাটা", "ক্রোশেট", "crochet doll", "crochet"),
        h("hc_scented_candle", "সুগন্ধি মোমবাতি", "SC", Cat.HM_CRAFTS, Shape.SCENTED_CANDLE, 0xFFD97706, 0xFFFEF3C7, 0xFFEC4899,
            "সুগন্ধি মোমবাতি", "সেন্টেড ক্যান্ডেল", "অ্যারোমা ক্যান্ডেল", "scented candle", "scented candles"),
        h("hc_pottery_vase", "হ্যান্ডমেড পটারি / ফ্লাওয়ার ভাস", "PT", Cat.HM_CRAFTS, Shape.CRAFT_DECOR, 0xFFC2410C, 0xFFFED7AA, 0xFF0D9488,
            "হ্যান্ডমেড পটারি", "মৃৎশিল্প", "ফ্লাওয়ার ভাস", "ফ্লাওয়ার ভাস", "pottery", "flower vase"),
        h("hc_gift_card", "হ্যান্ডমেড গ্রিটিংস কার্ড / স্ক্র্যাপবুক", "GF", Cat.HM_CRAFTS, Shape.GIFT_CARD_BOX, 0xFFE11D48, 0xFFFECDD3, 0xFFFACC15,
            "গ্রিটিংস কার্ড", "স্ক্র্যাপবুক", "হ্যান্ডমেড গিফট বক্স", "greeting card", "scrapbook"),

        // === ঘ. হোমমেড গৃহস্থালি ও ক্লিনিং ===
        h("hh_natural_soap", "প্রাকৃতিক লিকুইড সোপ ও ডিটারজেন্ট", "LS", Cat.HM_HOUSEHOLD, Shape.DISH_LIQUID, 0xFF059669, 0xFFDCFCE7, 0xFFFACC15,
            "প্রাকৃতিক লিকুইড সোপ", "হোমমেড লন্ড্রি ডিটারজেন্ট", "হোমমেড ডিটারজেন্ট", "প্রাকৃতিক ডিটারজেন্ট", "natural liquid soap", "homemade liquid soap", "homemade detergent"),
        h("hh_natural_floor", "প্রাকৃতিক ফ্লোর ক্লিনার", "FC", Cat.HM_HOUSEHOLD, Shape.CLEANER_BOTTLE, 0xFF0D9488, 0xFFCCFBF1, 0xFF15803D,
            "প্রাকৃতিক ফ্লোর ক্লিনার", "natural floor cleaner"),
        h("hh_natural_freshener", "প্রাকৃতিক এয়ার ফ্রেশনার", "AF", Cat.HM_HOUSEHOLD, Shape.COIL_SPRAY, 0xFF16A34A, 0xFFECFCCB, 0xFFF59E0B,
            "প্রাকৃতিক এয়ার ফ্রেশনার", "প্রাকৃতিক এয়ার ফ্রেশনার", "natural air freshener"),
        h("hh_nokshi_kantha", "হাতে সেলাই করা নকশিকাঁথা", "NK", Cat.HM_HOUSEHOLD, Shape.HANDPAINTED_TEXTILE, 0xFFDC2626, 0xFFFEF08A, 0xFF15803D,
            "নকশিকাঁথা", "নকশি কাঁথা", "হাতে সেলাই করা কাঁথা", "nokshi kantha", "nakshi kantha"),
        h("hh_curtain", "হ্যান্ডমেড পর্দা", "PR", Cat.HM_HOUSEHOLD, Shape.HANDPAINTED_TEXTILE, 0xFF0F766E, 0xFFFDE68A, 0xFF7C3AED,
            "হ্যান্ডমেড পর্দা", "পর্দা", "curtain")
    )
}
