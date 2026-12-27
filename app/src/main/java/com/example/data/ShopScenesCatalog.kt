package com.example.data

/**
 * 8 exact categories covering all 25 Bangladeshi shops & street vendor carts.
 */
enum class ShopCategory(val titleBn: String) {
    GROCERY_MARKET("নিত্যপ্রয়োজনীয় ও কাঁচাবাজার"),
    CLOTHING_FASHION("পোশাক, জুতা ও ফ্যাশন"),
    ELECTRONICS_TECH("ইলেকট্রনিক্স ও প্রযুক্তি"),
    FOOD_RESTAURANT("খাবার ও রেস্তোরাঁ"),
    MEDICAL_CARE("চিকিৎসা ও ব্যক্তিগত সেবা"),
    HARDWARE_AUTO("নির্মাণ, আসবাব ও গ্যারেজ"),
    AGRO_RURAL("কৃষি ও গ্রামীণ দোকান"),
    STREET_CARTS("ফুটপাত ও ভ্রাম্যমাণ ভ্যান")
}

/**
 * Declarative specification for one animated Bangladeshi shop or street vendor cart scene.
 */
data class ShopSceneSpec(
    val number: Int,
    val sceneId: String,
    val titleBn: String,
    val category: ShopCategory,
    val signageBn: String,
    val lightingLabel: String,
    val roleIds: List<String>,
    val props: List<String>,
    val strictKeywordsBn: List<String>,
    val strictKeywordsEn: List<String>,
    val isStreetCart: Boolean = false
)

/**
 * Complete catalog of all 25 animated Bangladeshi Shop & Street Vendor Cart scenes.
 *
 * STRICT DETERMINISTIC MATCHING:
 * - Never selects a random or default shop!
 * - Displays a shop scene ONLY when the script contains an explicit `[দোকান:SHOP_ID]` /
 *   `[shop:SHOP_ID]` tag OR unambiguous Bengali/English keywords for that exact shop.
 * - Longest keyword match wins; returns `null` when nothing strictly matches.
 * - Zero brand/trademark logos — uses generic authentic Bengali signage.
 */
object ShopScenesCatalog {

    const val STYLE_PREFIX = "shop:"

    private val tagRegex = Regex(
        """\[\s*(?:দোকান|shop|cart)\s*:\s*([a-zA-Z0-9_]+)\s*\]""",
        RegexOption.IGNORE_CASE
    )

    val ALL_SHOPS: List<ShopSceneSpec> = listOf(
        // === ১. নিত্যপ্রয়োজনীয় ও কাঁচাবাজারের দোকান ===
        ShopSceneSpec(
            number = 1,
            sceneId = "SHOP_GROCERY_01",
            titleBn = "মুদি দোকান",
            category = ShopCategory.GROCERY_MARKET,
            signageBn = "বিসমিল্লাহ স্টোর",
            lightingLabel = "উষ্ণ হলদে-সাদা ও LED বাল্ব",
            roleIds = listOf("grocery_seller", "customer"),
            props = listOf("rice_dal_shelves", "oil_soap_biscuits", "glass_jars", "wooden_counter", "digital_scale", "hanging_strips", "cash_box"),
            strictKeywordsBn = listOf("মুদি দোকান", "মুদির দোকান", "মুদিখানা", "মুদি দোকানি", "মুদির দোকানে", "চাল ডাল তেল", "কনভেনিয়েন্স স্টোর", "বিসমিল্লাহ স্টোর"),
            strictKeywordsEn = listOf("grocery store", "grocery shop", "mudi dokan", "corner store", "kirana shop")
        ),
        ShopSceneSpec(
            number = 2,
            sceneId = "SHOP_VEGETABLE_02",
            titleBn = "কাঁচাবাজার / সবজির দোকান",
            category = ShopCategory.GROCERY_MARKET,
            signageBn = "তাজা সবজি ভান্ডার",
            lightingLabel = "উজ্জ্বল সকালের রোদ",
            roleIds = listOf("fish_veg_seller", "customer_buyer"),
            props = listOf("bamboo_baskets", "potato_onion_tomato", "brinjal_chili_gourd", "water_spray", "weight_scale"),
            strictKeywordsBn = listOf("সবজির দোকান", "সবজি বাজার", "সবজি বিক্রেতা", "সবজিওয়ালা", "কাঁচাবাজার", "কাঁচা বাজার", "তরকারির দোকান", "তাজা সবজি"),
            strictKeywordsEn = listOf("vegetable shop", "vegetable market", "kacha bazar", "veggie stall", "green grocer")
        ),
        ShopSceneSpec(
            number = 3,
            sceneId = "SHOP_FISH_MEAT_03",
            titleBn = "মাছ ও মাংসের দোকান",
            category = ShopCategory.GROCERY_MARKET,
            signageBn = "তাজা মাছ ও মাংস",
            lightingLabel = "উজ্জ্বল সাদা টিউবলাইট",
            roleIds = listOf("butcher", "fish_veg_seller", "customer"),
            props = listOf("aluminum_basins", "ice_fish_rui_ilish", "meat_log", "hanging_meat", "boti_chopper", "wet_floor"),
            strictKeywordsBn = listOf("মাছের দোকান", "মাংসের দোকান", "মাছ ও মাংস", "মাছ বাজার", "কসাইখানা", "কসাই", "মাছওয়ালা", "রুই কাতলা ইলিশ"),
            strictKeywordsEn = listOf("fish market", "fish shop", "meat shop", "butcher shop", "fishmonger")
        ),
        ShopSceneSpec(
            number = 4,
            sceneId = "SHOP_FRUIT_04",
            titleBn = "ফলের দোকান",
            category = ShopCategory.GROCERY_MARKET,
            signageBn = "তাজা ফলের ঘর",
            lightingLabel = "উষ্ণ ও প্রাণবন্ত আলো",
            roleIds = listOf("shopkeeper", "customer_buyer"),
            props = listOf("stepped_fruit_rack", "apple_orange_grape", "banana_mango_watermelon", "digital_scale", "paper_bag"),
            strictKeywordsBn = listOf("ফলের দোকান", "ফল বিক্রেতা", "ফলওয়ালা", "ফলের বাজার", "তাজা ফলের দোকান", "আম কলা তরমুজ"),
            strictKeywordsEn = listOf("fruit shop", "fruit stall", "fruit seller", "fruit vendor")
        ),
        ShopSceneSpec(
            number = 5,
            sceneId = "SHOP_BAKERY_05",
            titleBn = "বেকারি ও কনফেকশনারি",
            category = ShopCategory.GROCERY_MARKET,
            signageBn = "মধুমালা বেকারি",
            lightingLabel = "কোমল সোনালি আলো",
            roleIds = listOf("baker", "customer"),
            props = listOf("glass_showcase", "birthday_cake", "bread_biscuits_pastry", "chanachur_jars", "cold_drink_fridge"),
            strictKeywordsBn = listOf("বেকারি", "কনফেকশনারি", "বেকারির দোকান", "কেকের দোকান", "পাউরুটি বিস্কুট", "পেস্ট্রি শপ", "বার্থডে কেক"),
            strictKeywordsEn = listOf("bakery", "confectionery", "cake shop", "pastry shop", "bakehouse")
        ),

        // === ২. পোশাক, জুতা ও ফ্যাশন দোকান ===
        ShopSceneSpec(
            number = 6,
            sceneId = "SHOP_CLOTHING_06",
            titleBn = "গার্মেন্টস ও রেডিমেড কাপড়ের দোকান",
            category = ShopCategory.CLOTHING_FASHION,
            signageBn = "রংধনু ফ্যাশন",
            lightingLabel = "পরিচ্ছন্ন শোরুম স্পটলাইট",
            roleIds = listOf("shopkeeper", "customer_buyer"),
            props = listOf("hanging_shirts_panjabi", "three_piece_racks", "mannequins", "mirror", "glass_counter"),
            strictKeywordsBn = listOf("কাপড়ের দোকান", "গার্মেন্টস শোরুম", "রেডিমেড পোশাক", "রেডিমেড কাপড়", "পাঞ্জাবির দোকান", "ফ্যাশন হাউস", "পোশাকের দোকান", "বুটিক হাউস"),
            strictKeywordsEn = listOf("clothing store", "garment shop", "fashion house", "apparel store", "boutique shop", "readymade garments")
        ),
        ShopSceneSpec(
            number = 7,
            sceneId = "SHOP_TAILOR_07",
            titleBn = "থান কাপড় ও টেইলার্স",
            category = ShopCategory.CLOTHING_FASHION,
            signageBn = "আধুনিক টেইলার্স",
            lightingLabel = "স্বচ্ছ কর্মশালার আলো",
            roleIds = listOf("tailor_barber", "worker"),
            props = listOf("fabric_rolls", "cutting_table", "scissors_chalk_tape", "sewing_machine"),
            strictKeywordsBn = listOf("টেইলার্স", "টেইলার", "দর্জির দোকান", "দর্জি", "থান কাপড়", "কাপড় সেলাই", "সেলাই মেশিন", "মাস্টারজি"),
            strictKeywordsEn = listOf("tailor shop", "tailor", "fabric shop", "sewing machine", "stitching shop")
        ),
        ShopSceneSpec(
            number = 8,
            sceneId = "SHOP_FOOTWEAR_08",
            titleBn = "জুতা ও স্যান্ডেলের দোকান",
            category = ShopCategory.CLOTHING_FASHION,
            signageBn = "পাদুকা ঘর",
            lightingLabel = "আধুনিক ডিসপ্লে স্পটলাইট",
            roleIds = listOf("shopkeeper", "customer"),
            props = listOf("shoe_shelves", "leather_shoes_sneakers", "sandals", "shoe_boxes", "fitting_stool", "mirror"),
            strictKeywordsBn = listOf("জুতার দোকান", "জুতা শোরুম", "স্যান্ডেলের দোকান", "জুতা-স্যান্ডেল", "পাদুকা দোকান", "জুতা কিনতে"),
            strictKeywordsEn = listOf("shoe store", "shoe shop", "footwear shop", "sandal shop")
        ),
        ShopSceneSpec(
            number = 9,
            sceneId = "SHOP_JEWELRY_09",
            titleBn = "কসমেটিক্স ও জুয়েলারি দোকান",
            category = ShopCategory.CLOTHING_FASHION,
            signageBn = "রূপসী জুয়েলার্স",
            lightingLabel = "ঝকঝকে স্পটলাইট ও স্পার্কল",
            roleIds = listOf("goldsmith", "heroine"),
            props = listOf("glass_showcase", "velvet_jewelry_boxes", "gold_necklace_bangles", "cosmetics_bottles", "stand_mirror", "digital_gold_scale"),
            strictKeywordsBn = listOf("জুয়েলারি", "জুয়েলার্স", "গহনার দোকান", "স্বর্ণের দোকান", "সোনার দোকান", "কসমেটিক্সের দোকান", "কসমেটিক্স দোকান", "সাজগোজের দোকান", "প্রসাধনীর দোকান"),
            strictKeywordsEn = listOf("jewelry shop", "jewellery store", "gold shop", "cosmetics shop", "makeup store")
        ),

        // === ৩. ইলেকট্রনিক্স, মোবাইল ও প্রযুক্তি দোকান ===
        ShopSceneSpec(
            number = 10,
            sceneId = "SHOP_MOBILE_10",
            titleBn = "মোবাইল শোরুম ও সার্ভিসিং সেন্টার",
            category = ShopCategory.ELECTRONICS_TECH,
            signageBn = "মোবাইল শপ ও সার্ভিস",
            lightingLabel = "কুল হোয়াইট ও ব্লু অ্যাকসেন্ট",
            roleIds = listOf("mobile_technician", "customer"),
            props = listOf("smartphone_counter", "chargers_headphones", "hot_air_gun", "screwdriver_soldering", "magnifying_lamp"),
            strictKeywordsBn = listOf("মোবাইল শোরুম", "মোবাইলের দোকান", "মোবাইল সার্ভিসিং", "মোবাইল মেরামত", "ফোনের দোকান", "ফোন সার্ভিসিং", "সার্ভিসিং সেন্টার", "মোবাইল শপ"),
            strictKeywordsEn = listOf("mobile shop", "mobile showroom", "phone repair", "mobile servicing", "smartphone store")
        ),
        ShopSceneSpec(
            number = 11,
            sceneId = "SHOP_STATIONERY_11",
            titleBn = "কম্পিউটার, ফটোকপি ও স্টেশনারি",
            category = ShopCategory.ELECTRONICS_TECH,
            signageBn = "ডিজিটাল স্টেশনারি",
            lightingLabel = "উজ্জ্বল অফিস লাইট",
            roleIds = listOf("tech_expert", "student"),
            props = listOf("desktop_pc", "printer", "photocopier", "notebooks_pens_files", "school_bags"),
            strictKeywordsBn = listOf("ফটোকপির দোকান", "ফটোকপি দোকান", "কম্পিউটারের দোকান", "কম্পিউটার দোকান", "স্টেশনারি", "স্টেশনারী", "খাতা কলমের দোকান", "প্রিন্টিং দোকান", "অনলাইন কম্পিউটার"),
            strictKeywordsEn = listOf("photocopy shop", "stationery shop", "computer shop", "print shop", "cyber cafe")
        ),
        ShopSceneSpec(
            number = 12,
            sceneId = "SHOP_ELECTRONICS_12",
            titleBn = "ইলেকট্রিক ও ইলেকট্রনিক্স শোরুম",
            category = ShopCategory.ELECTRONICS_TECH,
            signageBn = "আলো ইলেকট্রনিক্স",
            lightingLabel = "শোরুম LED হাইলাইট",
            roleIds = listOf("electrician_plumber", "customer_buyer"),
            props = listOf("led_tv", "ceiling_fan", "refrigerator", "washing_machine", "wire_coils", "switchboard", "remote"),
            strictKeywordsBn = listOf("ইলেকট্রনিক্স শোরুম", "ইলেকট্রনিক্স দোকান", "ইলেকট্রিক দোকান", "টিভি ফ্রিজের দোকান", "ফ্রিজের শোরুম", "বৈদ্যুতিক দোকান", "ইলেকট্রনিক্সের দোকান"),
            strictKeywordsEn = listOf("electronics showroom", "electronics shop", "electric shop", "appliance store", "tv showroom")
        ),

        // === ৪. খাবার ও রেস্তোরাঁ ব্যবসা ===
        ShopSceneSpec(
            number = 13,
            sceneId = "SHOP_HOTEL_13",
            titleBn = "ভাতের হোটেল ও বিরিয়ানি হাউস",
            category = ShopCategory.FOOD_RESTAURANT,
            signageBn = "মায়ের দোয়া হোটেল",
            lightingLabel = "উষ্ণ হোটেল আলো ও বাষ্প",
            roleIds = listOf("head_chef", "restaurant_waiter", "customer"),
            props = listOf("red_cloth_degchi", "biryani_steam", "tiled_tables", "menu_board", "steel_plates_jug"),
            strictKeywordsBn = listOf("ভাতের হোটেল", "বিরিয়ানি হাউস", "বিরিয়ানির দোকান", "বিরিয়ানি ঘর", "হোটেল ও রেস্তোরাঁ", "খাওয়ার হোটেল", "খাবারের হোটেল", "কাচ্চি ঘর", "ডেকচি"),
            strictKeywordsEn = listOf("biryani house", "rice hotel", "bangla hotel", "local restaurant", "kacchi house", "biriyani shop")
        ),
        ShopSceneSpec(
            number = 14,
            sceneId = "SHOP_CAFE_14",
            titleBn = "ফাস্টফুড ও কফি শপ",
            category = ShopCategory.FOOD_RESTAURANT,
            signageBn = "কফি ও বার্গার ক্যাফে",
            lightingLabel = "ওয়ার্ম অ্যাম্বার ও নিয়ন",
            roleIds = listOf("barista", "youth", "heroine"),
            props = listOf("espresso_machine", "burger_pizza_display", "wood_glass_counter", "menu_board", "coffee_cups"),
            strictKeywordsBn = listOf("কফি শপ", "কফি হাউস", "ফাস্টফুড", "ফাস্ট ফুড", "ক্যাফে", "বার্গার শপ", "পিৎজার দোকান", "পিজ্জা শপ", "রেস্টুরেন্ট ক্যাফে"),
            strictKeywordsEn = listOf("coffee shop", "cafe", "fast food", "burger shop", "pizza shop", "espresso bar")
        ),
        ShopSceneSpec(
            number = 15,
            sceneId = "SHOP_SWEETS_15",
            titleBn = "মিষ্টির দোকান",
            category = ShopCategory.FOOD_RESTAURANT,
            signageBn = "মিষ্টি ঘর",
            lightingLabel = "উজ্জ্বল সাদা-সোনালি আলো",
            roleIds = listOf("shopkeeper", "customer_buyer"),
            props = listOf("sweet_glass_showcase", "rosogolla_chomchom", "jilapi_sondesh", "clay_curd_pots", "sweet_box_scale"),
            strictKeywordsBn = listOf("মিষ্টির দোকান", "মিষ্টান্ন ভান্ডার", "মিষ্টি ঘর", "রসগোল্লার দোকান", "দই মিষ্টি", "মিষ্টির শোরুম", "জিলাপি মিষ্টি"),
            strictKeywordsEn = listOf("sweet shop", "mishti shop", "mithai shop", "dessert store", "sweet house")
        ),

        // === ৫. চিকিৎসা, স্বাস্থ্য ও ব্যক্তিগত সেবা ===
        ShopSceneSpec(
            number = 16,
            sceneId = "SHOP_PHARMACY_16",
            titleBn = "ফার্মেসি বা ওষুধের দোকান",
            category = ShopCategory.MEDICAL_CARE,
            signageBn = "জনসেবা ফার্মেসি",
            lightingLabel = "ক্লিনিক্যাল উজ্জ্বল সাদা আলো",
            roleIds = listOf("pharmacy_owner", "customer"),
            props = listOf("medicine_shelves", "syrup_bottles", "plus_sign", "insulin_fridge", "prescription", "glass_counter"),
            strictKeywordsBn = listOf("ফার্মেসি", "ওষুধের দোকান", "ঔষধের দোকান", "মেডিকেল স্টোর", "ড্রাগ হাউস", "ফার্মাসিস্ট", "ওষুধ কিনতে"),
            strictKeywordsEn = listOf("pharmacy", "drug store", "medicine shop", "medical store", "chemist")
        ),
        ShopSceneSpec(
            number = 17,
            sceneId = "SHOP_SALON_17",
            titleBn = "সেলুন ও বিউটি পার্লার",
            category = ShopCategory.MEDICAL_CARE,
            signageBn = "স্টাইল সেলুন ও পার্লার",
            lightingLabel = "LED মিরর স্পটলাইট",
            roleIds = listOf("beautician", "youth"),
            props = listOf("led_wall_mirror", "revolving_chair", "scissors_comb_trimmer", "spray_bottles", "hair_dryer"),
            strictKeywordsBn = listOf("সেলুন", "সেলুনের দোকান", "নাপিত", "বিউটি পার্লার", "পার্লার", "চুল কাটা", "হেয়ার কাট", "মেকআপ পার্লার"),
            strictKeywordsEn = listOf("salon", "barber shop", "beauty parlor", "beauty parlour", "hair salon")
        ),

        // === ৬. নির্মাণ, আসবাবপত্র ও যানবাহন ===
        ShopSceneSpec(
            number = 18,
            sceneId = "SHOP_HARDWARE_18",
            titleBn = "হার্ডওয়্যার ও ফার্নিচার দোকান",
            category = ShopCategory.HARDWARE_AUTO,
            signageBn = "বিশ্বাস হার্ডওয়্যার",
            lightingLabel = "উজ্জ্বল শোরুম লাইট",
            roleIds = listOf("weaver_carpenter", "customer_buyer"),
            props = listOf("paint_cans_pvc", "hammer_chisel", "wooden_bed_sofa", "almirah", "color_catalog"),
            strictKeywordsBn = listOf("হার্ডওয়্যার", "হার্ডওয়্যারের দোকান", "ফার্নিচারের দোকান", "ফার্নিচার শোরুম", "আসবাবপত্রের দোকান", "রং ও স্যানিটারি", "স্যানিটারি দোকান", "কাঠের ফার্নিচার"),
            strictKeywordsEn = listOf("hardware shop", "hardware store", "furniture shop", "furniture showroom", "paint store")
        ),
        ShopSceneSpec(
            number = 19,
            sceneId = "SHOP_GARAGE_19",
            titleBn = "মোটরসাইকেল ও গাড়ির গ্যারেজ",
            category = ShopCategory.HARDWARE_AUTO,
            signageBn = "মোটর ওয়ার্কশপ",
            lightingLabel = "ইন্ডাস্ট্রিয়াল ওয়ার্কশপ লাইট",
            roleIds = listOf("garage_mechanic", "customer"),
            props = listOf("motorcycle_on_stand", "wall_wrenches_tools", "toolbox", "tires", "mobil_bottles", "air_compressor"),
            strictKeywordsBn = listOf("গ্যারেজ", "মোটরসাইকেল গ্যারেজ", "গাড়ির গ্যারেজ", "ওয়ার্কশপ", "মেকানিকের দোকান", "বাইক সার্ভিসিং", "মোটর ওয়ার্কশপ", "ইঞ্জিন মেরামত"),
            strictKeywordsEn = listOf("garage", "auto garage", "bike garage", "mechanic shop", "repair workshop", "car workshop")
        ),

        // === ৭. কৃষি, খামার ও গ্রামীণ দোকান ===
        ShopSceneSpec(
            number = 20,
            sceneId = "SHOP_AGRO_20",
            titleBn = "সার, বীজ ও ফিডের দোকান",
            category = ShopCategory.AGRO_RURAL,
            signageBn = "কৃষক বীজ ভান্ডার",
            lightingLabel = "প্রাকৃতিক আলো ও ঝুলন্ত বাল্ব",
            roleIds = listOf("shopkeeper", "farmer"),
            props = listOf("urea_feed_sacks", "pesticide_bottles", "seed_packets", "spray_machine", "loading_van"),
            strictKeywordsBn = listOf("সারের দোকান", "বীজের দোকান", "ফিডের দোকান", "সার ও বীজ", "কীটনাশকের দোকান", "পোল্ট্রি ফিড", "মাছের ফিড", "কৃষি ভান্ডার", "বীজ ভান্ডার"),
            strictKeywordsEn = listOf("fertilizer shop", "seed shop", "feed store", "agro shop", "pesticide shop")
        ),

        // === ৮. ফুটপাত ও ভ্রাম্যমাণ হকারদের দোকান ===
        ShopSceneSpec(
            number = 21,
            sceneId = "CART_STREETFOOD_21",
            titleBn = "চটপটি, ফুচকা ও ফাস্টফুড ভ্যান",
            category = ShopCategory.STREET_CARTS,
            signageBn = "মজার ফুচকা ও চটপটি",
            lightingLabel = "সন্ধ্যার আলো ও ঝুলন্ত LED",
            roleIds = listOf("hawker", "youth", "best_friend_female"),
            props = listOf("umbrella_cart", "glass_fuchka_box", "chotpoti_pot", "singara_pan", "tamarind_water", "paper_plates"),
            strictKeywordsBn = listOf("ফুচকার ভ্যান", "ফুচকা", "চটপটি", "চটপটির দোকান", "সিঙ্গারা পেঁয়াজু", "ঝালমুড়ি", "ভ্রাম্যমাণ ফাস্টফুড", "ফুচকাওয়ালা"),
            strictKeywordsEn = listOf("fuchka cart", "fuchka", "chotpoti", "street food cart", "panipuri stall"),
            isStreetCart = true
        ),
        ShopSceneSpec(
            number = 22,
            sceneId = "CART_TEASTALL_22",
            titleBn = "ভ্রাম্যমাণ চা ও পানের টং দোকান",
            category = ShopCategory.STREET_CARTS,
            signageBn = "আড্ডা চা স্টল",
            lightingLabel = "সন্ধ্যার উষ্ণ আলো ও বাষ্প",
            roleIds = listOf("tea_seller", "elder_grandfather", "youth"),
            props = listOf("wooden_tong_stall", "wooden_bench", "steaming_kettle", "hanging_bananas", "biscuit_jars"),
            strictKeywordsBn = listOf("টং দোকান", "টঙ দোকান", "টংয়ের দোকান", "চায়ের টং", "পান সিগারেটের টং", "পানের টং", "টঙের চা", "ভ্রাম্যমাণ চায়ের দোকান"),
            strictKeywordsEn = listOf("tong stall", "tea stall", "roadside tea", "pan shop", "tong dokan"),
            isStreetCart = true
        ),
        ShopSceneSpec(
            number = 23,
            sceneId = "CART_SEASONAL_23",
            titleBn = "মৌসুমি পিঠা ও শরবতের ভ্যান",
            category = ShopCategory.STREET_CARTS,
            signageBn = "মৌসুমি পিঠা ও শরবত",
            lightingLabel = "শীতের সন্ধ্যা / গ্রীষ্মের রোদ",
            roleIds = listOf("mother", "customer"),
            props = listOf("clay_pitha_stove", "vapa_chitoi_pitha", "sugarcane_crusher", "lemon_sharbat_glasses", "ice_block"),
            strictKeywordsBn = listOf("পিঠার ভ্যান", "পিঠার দোকান", "ভাপা পিঠা", "চিতই পিঠা", "আখের রস", "শরবতের ভ্যান", "লেবুর শরবত", "শরবতওয়ালা", "পিঠাওয়ালা"),
            strictKeywordsEn = listOf("pitha cart", "vapa pitha", "sugarcane juice", "sharbat cart", "lemonade cart"),
            isStreetCart = true
        ),
        ShopSceneSpec(
            number = 24,
            sceneId = "CART_HAWKER_24",
            titleBn = "ফুটপাতের কাপড়, জুতা ও সবজি ভ্যান",
            category = ShopCategory.STREET_CARTS,
            signageBn = "ফুটপাত হকার ভ্যান",
            lightingLabel = "রাতের স্ট্রিটলাইট ও ঝুলন্ত বাতি",
            roleIds = listOf("hawker", "pedestrian", "customer_buyer"),
            props = listOf("wooden_chowki_cart", "polythene_awning", "stacked_clothes_shoes", "veggie_crates", "hanging_bulb"),
            strictKeywordsBn = listOf("ফুটপাতের দোকান", "ফুটপাত হকার", "হকার ভ্যান", "ভ্যানের দোকান", "ফুটপাতের কাপড়", "ভ্যানে সবজি", "ফেরিওয়ালা"),
            strictKeywordsEn = listOf("footpath vendor", "hawker cart", "street hawker", "pushcart vendor", "roadside cart"),
            isStreetCart = true
        ),
        ShopSceneSpec(
            number = 25,
            sceneId = "CART_COBBLER_25",
            titleBn = "রাস্তার মুচি ও মেরামতকারী",
            category = ShopCategory.STREET_CARTS,
            signageBn = "জুতা মেরামত কর্নার",
            lightingLabel = "দিনের প্রাকৃতিক আলো",
            roleIds = listOf("cobbler", "pedestrian"),
            props = listOf("wooden_toolbox", "polish_tins", "brushes", "needle_thread", "low_stool", "repair_shoe"),
            strictKeywordsBn = listOf("মুচি", "মুচির দোকান", "রাস্তার মুচি", "জুতা সেলাই", "জুতা পালিশ", "জুতা মেরামত"),
            strictKeywordsEn = listOf("cobbler", "shoe repair", "shoemaker", "shoe polish"),
            isStreetCart = true
        )
    )

    private val byIdMap: Map<String, ShopSceneSpec> =
        ALL_SHOPS.associateBy { it.sceneId.uppercase() }

    /**
     * Checks whether a `motionStyle` string encodes one of the 25 shop/cart scenes.
     */
    fun isShopSceneStyle(motionStyle: String?): Boolean =
        !motionStyle.isNullOrBlank() && motionStyle.trim().lowercase().startsWith(STYLE_PREFIX)

    fun normalizeId(raw: String?): String =
        raw?.trim()?.removePrefix(STYLE_PREFIX)?.removePrefix(STYLE_PREFIX.uppercase())?.uppercase().orEmpty()

    fun styleValueFor(sceneId: String): String =
        "$STYLE_PREFIX${normalizeId(sceneId)}"

    fun findById(raw: String?): ShopSceneSpec? {
        val key = normalizeId(raw)
        if (key.isEmpty()) return null
        return byIdMap[key]
    }

    /**
     * Extracts explicit inline script tags such as `[দোকান:SHOP_GROCERY_01]` or `[shop:CART_COBBLER_25]`.
     * Returns Pair(normalizedValidSceneIdOrEmpty, cleanedText).
     */
    fun extractShopTag(rawText: String): Pair<String, String> {
        val match = tagRegex.find(rawText) ?: return "" to rawText
        val idCandidate = match.groupValues[1].trim().uppercase()
        val cleaned = rawText.removeRange(match.range).replace(Regex("\\s{2,}"), " ").trim()
        val valid = byIdMap[idCandidate]?.sceneId ?: ""
        return valid to cleaned
    }

    /**
     * STRICT deterministic script matching.
     * - Returns the exact matching shop ONLY when an unambiguous shop/cart keyword appears.
     * - Longest matched keyword wins (prevents short words stealing specific matches).
     * - Returns `null` when nothing strictly matches — NEVER displays a random shop!
     */
    fun detectStrictMatch(text: String, hint: String = ""): ShopSceneSpec? {
        val combined = "$text $hint".trim().lowercase()
        if (combined.isBlank()) return null

        var bestSpec: ShopSceneSpec? = null
        var bestLen = 0

        for (spec in ALL_SHOPS) {
            for (kw in spec.strictKeywordsBn) {
                val n = kw.trim().lowercase()
                if (n.isNotEmpty() && combined.contains(n) && n.length > bestLen) {
                    bestSpec = spec
                    bestLen = n.length
                }
            }
            for (kw in spec.strictKeywordsEn) {
                val n = kw.trim().lowercase()
                if (n.isNotEmpty() && matchesEnglishWordOrPhrase(combined, n) && n.length > bestLen) {
                    bestSpec = spec
                    bestLen = n.length
                }
            }
        }
        return bestSpec
    }

    private fun matchesEnglishWordOrPhrase(haystack: String, phrase: String): Boolean {
        val idx = haystack.indexOf(phrase)
        if (idx < 0) return false
        val beforeOk = idx == 0 || !haystack[idx - 1].isLetterOrDigit()
        val afterIdx = idx + phrase.length
        val afterOk = afterIdx >= haystack.length || !haystack[afterIdx].isLetterOrDigit()
        return beforeOk && afterOk
    }

    fun search(category: ShopCategory?, query: String): List<ShopSceneSpec> {
        val q = query.trim().lowercase()
        return ALL_SHOPS.filter { spec ->
            val catOk = category == null || spec.category == category
            if (!catOk) return@filter false
            if (q.isEmpty()) return@filter true
            spec.sceneId.lowercase().contains(q) ||
                spec.titleBn.lowercase().contains(q) ||
                spec.signageBn.lowercase().contains(q) ||
                spec.category.titleBn.lowercase().contains(q) ||
                spec.strictKeywordsBn.any { it.lowercase().contains(q) } ||
                spec.strictKeywordsEn.any { it.lowercase().contains(q) }
        }
    }
}
