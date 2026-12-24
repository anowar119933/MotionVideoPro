package com.example.data

/**
 * Sections 14 & 15: Complete Catalog & Strict Auto-Detector for:
 * - Agriculture, Crops, Vegetables, Fruit Orchards, Home & Rooftop Farming
 * - Fisheries, Biofloc, Cage Fish & River/Canal/Beel Fishing
 * - Livestock, Dairy/Beef, Goat/Sheep, Poultry, Ducks, Pigeon/Quail, Bee & Vermicompost
 * - Home & Small-to-Big Entrepreneur Journey (Struggle -> Hard Work -> Success)
 * - Production, Mushroom Farm, Packaging/Cartoning, Courier/Launch Logistics & Hotel/Restaurant Supply Chain
 *
 * Uses BengaliKeywordMatcher.containsSmartWord strictly so unrelated stories are never hijacked.
 */

enum class AgriSector(val key: String, val labelBn: String) {
    CROPS_ORCHARD("crops", "ফসল ও বাগান"),
    FISHERIES_RIVER("fisheries", "মাছ ও নদী-নালা"),
    LIVESTOCK_POULTRY("livestock", "গবাদি ও খামার"),
    ENTREPRENEUR("entrepreneur", "উদ্যোক্তা যাত্রা"),
    SUPPLY_CHAIN("supply_chain", "উৎপাদন ও সাপ্লাই")
}

enum class AgriScenePreset(
    val key: String,
    val labelBn: String,
    val sector: AgriSector,
    val primaryHex: Int,
    val accentHex: Int,
    val defaultActionKey: String,
    val keywords: List<String>
) {
    // === ১৪.ক + ১৬.ক) চাষাবাদ, ফসল, সবজি, ফল বাগান, চা বাগান, পানের বরজ ও ছাদ কৃষি ===
    GREEN_PADDY_FIELD(
        key = "green_paddy", labelBn = "সবুজ ধানের ক্ষেত", sector = AgriSector.CROPS_ORCHARD,
        primaryHex = 0xFF16A34A.toInt(), accentHex = 0xFF86EFAC.toInt(), defaultActionKey = "sow_weed",
        keywords = listOf("ধানের চারা", "সবুজ ধান", "ধানক্ষেত", "আমন ধান", "বোরো ধান", "লাঙল", "নিড়ানি", "নিড়ানি", "চারা রোপণ", "মই দেওয়া", "মই দেওয়া", "paddy field", "aman paddy", "boro paddy")
    ),
    GOLDEN_PADDY_HARVEST(
        key = "golden_paddy", labelBn = "সোনালী পাকা ধান কাটা", sector = AgriSector.CROPS_ORCHARD,
        primaryHex = 0xFFD97706.toInt(), accentHex = 0xFFFDE047.toInt(), defaultActionKey = "harvest_paddy",
        keywords = listOf("পাকা ধান", "ধান কাটা", "ধানের আঁটি", "সোনালী ধান", "ফসল কাটা", "কাস্তে দিয়ে", "কাস্তে দিয়ে", "harvest paddy", "golden rice")
    ),
    MUSTARD_FLOWER_FIELD(
        key = "mustard_field", labelBn = "হলুদ সরিষা ফুলের ক্ষেত", sector = AgriSector.CROPS_ORCHARD,
        primaryHex = 0xFFEAB308.toInt(), accentHex = 0xFFFEF08A.toInt(), defaultActionKey = "spray_crop",
        keywords = listOf("সরিষা ক্ষেত", "সরিষা ফুল", "হলুদ সরিষা", "সরিষার", "তিল ক্ষেত", "তিসি", "mustard field", "mustard flower")
    ),
    VEGETABLE_TRELLIS_GARDEN(
        key = "veg_trellis", labelBn = "মাচায় সবজি বাগান", sector = AgriSector.CROPS_ORCHARD,
        primaryHex = 0xFF15803D.toInt(), accentHex = 0xFF4ADE80.toInt(), defaultActionKey = "sow_weed",
        keywords = listOf("মাচা", "সবজি বাগান", "লাউ", "চালকুমড়া", "চালকুমড়া", "কুমড়া", "কুমড়া", "শসা", "চিচিঙ্গা", "ঝিঙে", "ধুন্দুল", "বেগুন", "টমেটো", "ফুলকপি", "বাঁধাকপি", "মুলা", "গাজর", "ঢেঁড়স", "ঢেঁড়স", "লালশাক", "পালংশাক", "পটল", "করলা", "শিম", "vegetable garden")
    ),
    FRUIT_ORCHARD(
        key = "fruit_orchard", labelBn = "আম-লিচু ও ড্রাগন ফল বাগান", sector = AgriSector.CROPS_ORCHARD,
        primaryHex = 0xFFEA580C.toInt(), accentHex = 0xFFF43F5E.toInt(), defaultActionKey = "harvest_paddy",
        keywords = listOf("আম বাগান", "লিচু বাগান", "কাঁঠাল বাগান", "পেয়ারা বাগান", "পেয়ারা বাগান", "কলা বাগান", "মাল্টা বাগান", "কমলা বাগান", "আনারস বাগান", "ড্রাগন ফল", "স্ট্রবেরি বাগান", "বরই বাগান", "কুল বাগান", "পেঁপে বাগান", "নারকেল বাগান", "সুপারি বাগান", "mango orchard", "litchi orchard", "dragon fruit")
    ),
    ROOFTOP_AND_HOME_GARDEN(
        key = "rooftop_garden", labelBn = "ছাদ কৃষি ও বস্তায় আদা-হলুদ", sector = AgriSector.CROPS_ORCHARD,
        primaryHex = 0xFF059669.toInt(), accentHex = 0xFF38BDF8.toInt(), defaultActionKey = "sow_weed",
        keywords = listOf("ছাদ কৃষি", "ছাদ বাগান", "টবে ফল", "ড্রামে চাষ", "বস্তায় আদা", "বস্তায় আদা", "আদা চাষ", "হলুদ চাষ", "আঙিনায় সবজি", "বস্তায় মরিচ", "বস্তায় মরিচ", "rooftop garden", "terrace farming")
    ),
    JUTE_FIELD_AND_RETTING(
        key = "jute_retting", labelBn = "পাট ক্ষেত ও পানিতে জাগ দেওয়া", sector = AgriSector.CROPS_ORCHARD,
        primaryHex = 0xFF4D7C0F.toInt(), accentHex = 0xFFFACC15.toInt(), defaultActionKey = "harvest_paddy",
        keywords = listOf("পাট ক্ষেত", "সোনালী আঁশ", "পাট কাটা", "পাট জাগ", "আঁশ ছাড়ানো", "আঁশ ছাড়ানো", "পাট", "jute field", "jute retting")
    ),
    WHEAT_CORN_SUGARCANE_SPICE(
        key = "wheat_sugarcane_spice", labelBn = "গম, ভুট্টা, আখ, ডাল ও মসলা ক্ষেত", sector = AgriSector.CROPS_ORCHARD,
        primaryHex = 0xFFB45309.toInt(), accentHex = 0xFFEF4444.toInt(), defaultActionKey = "sow_weed",
        keywords = listOf("গম ক্ষেত", "ভুট্টা ক্ষেত", "আখ ক্ষেত", "ইক্ষু ক্ষেত", "চিনাবাদাম", "মসুর ডাল", "মুগ ডাল", "খেসারি", "আলু তোলা", "আলুর ক্ষেত", "মিষ্টি আলু", "পেঁয়াজ ক্ষেত", "পেঁয়াজ ক্ষেত", "রসুন ক্ষেত", "মরিচ ক্ষেত", "ধনিয়া", "ধনিয়া", "sugarcane field", "wheat field", "corn field", "potato harvest", "chili field")
    ),
    BETEL_LEAF_BOROJ(
        key = "betel_boroj", labelBn = "বাঁশ ও ছনের পানের বরজ", sector = AgriSector.CROPS_ORCHARD,
        primaryHex = 0xFF15803D.toInt(), accentHex = 0xFFA3E635.toInt(), defaultActionKey = "sow_weed",
        keywords = listOf("পানের বরজ", "পান বরজ", "পানের বিড়া", "পানের বিড়া", "পান পাতা", "betel leaf", "betel boroj")
    ),
    SYLHET_TEA_GARDEN(
        key = "sylhet_tea_garden", labelBn = "সিলেটের সবুজ চা বাগান", sector = AgriSector.CROPS_ORCHARD,
        primaryHex = 0xFF065F46.toInt(), accentHex = 0xFF6EE7B7.toInt(), defaultActionKey = "harvest_paddy",
        keywords = listOf("চা বাগান", "সিলেটের চা", "চা পাতা তোলা", "চা শ্রমিক", "tea garden", "sylhet tea")
    ),
    CHAR_WATERMELON_DATE_PALM(
        key = "watermelon_date_palm", labelBn = "তরমুজ চর ও খেজুর রসের বাগান", sector = AgriSector.CROPS_ORCHARD,
        primaryHex = 0xFF047857.toInt(), accentHex = 0xFFF97316.toInt(), defaultActionKey = "harvest_paddy",
        keywords = listOf("তরমুজ ক্ষেত", "তরমুজ", "বাঙ্গি", "খেজুর বাগান", "খেজুরের রস", "রসের হাঁড়ি", "রসের হাঁড়ি", "চরাঞ্চলে তরমুজ", "watermelon patch", "date palm")
    ),

    // === ১৪.খ + ১৬.গ) মাছ চাষ, নৌকা চালানো ও নদী-নালায় মাছ ধরা ===
    POND_GHER_FISH_FARM(
        key = "pond_gher_fish", labelBn = "পুকুর ও চিংড়ি ঘেরে মাছ চাষ", sector = AgriSector.FISHERIES_RIVER,
        primaryHex = 0xFF0284C7.toInt(), accentHex = 0xFF38BDF8.toInt(), defaultActionKey = "feed_fish",
        keywords = listOf("মাছের ঘের", "চিংড়ি ঘের", "চিংড়ি ঘের", "গলদা", "বাগদা", "পুকুরে মাছ", "রুই", "কাতলা", "মৃগেল", "তেলাপিয়া", "তেলাপিয়া", "পাঙাশ", "শিং", "মাগুর", "পাবদা", "গুলশা", "মাছ চাষ", "fish farm", "shrimp gher")
    ),
    BIOFLOC_CAGE_FISH(
        key = "biofloc_fish", labelBn = "বায়োফ্লক ও খাঁচায় মাছ চাষ", sector = AgriSector.FISHERIES_RIVER,
        primaryHex = 0xFF0891B2.toInt(), accentHex = 0xFF22D3EE.toInt(), defaultActionKey = "feed_fish",
        keywords = listOf("বায়োফ্লক", "বায়োফ্লক", "খাঁচায় মাছ", "খাঁচায় মাছ", "biofloc", "cage fish")
    ),
    RIVER_BOAT_ILISH(
        key = "river_ilish_boat", labelBn = "নদীতে নৌকা ও ইলিশ ধরা", sector = AgriSector.FISHERIES_RIVER,
        primaryHex = 0xFF1D4ED8.toInt(), accentHex = 0xFF7DD3FC.toInt(), defaultActionKey = "cast_net",
        keywords = listOf("ইলিশ ধরা", "ইলিশ মাছ", "নদীতে মাছ", "নৌকায় বসে জাল", "নৌকায় বসে জাল", "জেলে নৌকা", "ইলিশ", "উত্তাল নদী", "পদ্মা", "মেঘনা", "যমুনা", "hilsa fishing", "river fishing")
    ),
    CANAL_POLO_NET_FISHING(
        key = "canal_polo_fishing", labelBn = "খাল-বিলে জাল, পলো ও ছিপ", sector = AgriSector.FISHERIES_RIVER,
        primaryHex = 0xFF0D9488.toInt(), accentHex = 0xFF5EEAD4.toInt(), defaultActionKey = "fishing_polo_dharma",
        keywords = listOf("খেপলা জাল", "ধর্ম জাল", "ভেলা জাল", "কারেন্ট জাল", "পলো দিয়ে", "পলো দিয়ে", "বাঁশের পলো", "বাঁশের চাঁই", "ঘুনি", "ছিপ দিয়ে", "ছিপ দিয়ে", "বড়শি", "বড়শি", "খাল-বিল", "হাওরে মাছ", "সেচে মাছ", "কাদায় মাছ", "cast net", "fishing rod")
    ),
    COLORFUL_SAILBOAT_RIVER(
        key = "sailboat_river", labelBn = "বড় নদী, কাশবন ও পালতোলা নৌকা", sector = AgriSector.FISHERIES_RIVER,
        primaryHex = 0xFF0369A1.toInt(), accentHex = 0xFFEF4444.toInt(), defaultActionKey = "row_boat_oar",
        keywords = listOf("পালতোলা নৌকা", "রঙিন পাল", "কাশবন", "চর এলাকা", "শ্যালো নৌকা", "ট্রলার চালানো", "জেলে পল্লী", "sailboat", "padma river")
    ),
    HAOR_BEEL_DINGI_LILY(
        key = "haor_beel_dingi", labelBn = "শান্ত বিল-হাওর, শাপলা ও ডিঙি নৌকা", sector = AgriSector.FISHERIES_RIVER,
        primaryHex = 0xFF0F766E.toInt(), accentHex = 0xFFF472B6.toInt(), defaultActionKey = "row_boat_oar",
        keywords = listOf("ডিঙি নৌকা", "বৈঠা বেয়ে", "বৈঠা বেয়ে", "লগি ঠেলে", "শাপলা ফুল", "বাঁশের সাঁকো", "শান্ত খাল", "হাওর", "dingi boat", "water lily", "bamboo bridge")
    ),
    FERRY_BOAT_CROSSING(
        key = "ferry_crossing", labelBn = "খেয়া নৌকায় যাত্রী ও গবাদি পারাপার", sector = AgriSector.FISHERIES_RIVER,
        primaryHex = 0xFF1E40AF.toInt(), accentHex = 0xFFFCD34D.toInt(), defaultActionKey = "row_boat_oar",
        keywords = listOf("খেয়া নৌকা", "খেয়া নৌকা", "পারাপার", "খেয়াঘাট", "খেয়াঘাট", "ferry boat", "river crossing")
    ),
    RIVER_TRADER_BOAT(
        key = "river_trader_boat", labelBn = "নৌকায় ধান, সবজি ও তরমুজ হাটে নেওয়া", sector = AgriSector.FISHERIES_RIVER,
        primaryHex = 0xFF0284C7.toInt(), accentHex = 0xFF4ADE80.toInt(), defaultActionKey = "row_boat_oar",
        keywords = listOf("নৌকায় ধান", "নৌকায় ধান", "নৌকায় সবজি", "নৌকায় সবজি", "নৌকায় তরমুজ", "নৌকায় তরমুজ", "হাঁড়ি-পাতিল", "হাঁড়ি-পাতিল", "হাটে যাওয়া", "হাটে যাওয়া", "cargo boat")
    ),

    // === ১৪.গ + ১৬.ঙ) গবাদি পশু, হাঁস-মুরগি, মৌমাছি, কেঁচো সার ও গ্রামীণ খামারবাড়ি ===
    COW_DAIRY_SHED(
        key = "cow_dairy_shed", labelBn = "গরুর খামার ও দুধ দোয়ানো", sector = AgriSector.LIVESTOCK_POULTRY,
        primaryHex = 0xFF78350F.toInt(), accentHex = 0xFFFDE68A.toInt(), defaultActionKey = "milk_cow",
        keywords = listOf("গরুর খামার", "দুধের গাভী", "ষাঁড় মোটাতাজা", "ষাঁড় মোটাতাজা", "কোরবানির গরু", "দুধ দোয়ানো", "দুধ দোয়ানো", "মহিষের বাথান", "চরাঞ্চলে মহিষ", "dairy farm", "cattle shed", "cow farm")
    ),
    GOAT_SHEEP_FARM(
        key = "goat_sheep_farm", labelBn = "ছাগল ও ভেড়ার খামার", sector = AgriSector.LIVESTOCK_POULTRY,
        primaryHex = 0xFFB45309.toInt(), accentHex = 0xFFFCD34D.toInt(), defaultActionKey = "feed_cow",
        keywords = listOf("ছাগলের খামার", "ব্ল্যাক বেঙ্গল", "যমুনাপাড়ি", "যমুনাপাড়ি", "ভেড়ার খামার", "ভেড়ার খামার", "goat farm", "sheep farm")
    ),
    POULTRY_EGG_FARM(
        key = "poultry_egg_farm", labelBn = "পোল্ট্রি ও ডিমের খামার", sector = AgriSector.LIVESTOCK_POULTRY,
        primaryHex = 0xFFD97706.toInt(), accentHex = 0xFFFEF08A.toInt(), defaultActionKey = "collect_eggs",
        keywords = listOf("পোল্ট্রি খামার", "ব্রয়লার", "ব্রয়লার", "লেয়ার মুরগি", "লেয়ার মুরগি", "দেশি মুরগি", "সোনালী মুরগি", "ডিমের খাঁচা", "ডিম সংগ্রহ", "কোয়েল", "কোয়েল", "কবুতর খামার", "poultry farm", "egg farm")
    ),
    DUCK_BEEL_FARM(
        key = "duck_beel_farm", labelBn = "বিল/নদীতে হাঁসের খামার", sector = AgriSector.LIVESTOCK_POULTRY,
        primaryHex = 0xFF0369A1.toInt(), accentHex = 0xFFBAE6FD.toInt(), defaultActionKey = "feed_poultry",
        keywords = listOf("হাঁসের খামার", "হাঁস চরানো", "হাঁস পালন", "হাঁসের ঝাঁক", "duck farm")
    ),
    BEE_VERMICOMPOST_FARM(
        key = "bee_vermicompost", labelBn = "মৌমাছি চাষ ও কেঁচো সার", sector = AgriSector.LIVESTOCK_POULTRY,
        primaryHex = 0xFFCA8A04.toInt(), accentHex = 0xFF4ADE80.toInt(), defaultActionKey = "work_hard",
        keywords = listOf("মৌমাছি চাষ", "মৌচাক", "মধু সংগ্রহের বাক্স", "কেঁচো সার", "ভার্মি কম্পোস্ট", "ভিরমি কম্পোস্ট", "beekeeping", "vermicompost")
    ),
    RURAL_FARMHOUSE_COURTYARD(
        key = "rural_courtyard", labelBn = "খামারবাড়ির উঠান ও ধান মাড়াই", sector = AgriSector.LIVESTOCK_POULTRY,
        primaryHex = 0xFF92400E.toInt(), accentHex = 0xFFFDE047.toInt(), defaultActionKey = "thresh_winnow_dry",
        keywords = listOf("খামারবাড়ির উঠান", "খামারবাড়ির উঠান", "উঠানে ধান", "ধান মাড়াই", "ধান মাড়াই", "কুলা দিয়ে", "কুলা দিয়ে", "খড়ের গাদা", "খড়ের গাদা", "রোদে ধান", "মরিচ শুকানো", "গোয়ালঘর", "গোয়ালঘর", "farmhouse courtyard", "threshing")
    ),

    // === ১৪.ঘ) উদ্যোক্তা জীবন পরিবর্তনের ধাপ (Before -> Work -> Success) ===
    ENTREPRENEUR_STRUGGLE(
        key = "ent_struggle", labelBn = "অভাব ও সংগ্রামের শুরু", sector = AgriSector.ENTREPRENEUR,
        primaryHex = 0xFF475569.toInt(), accentHex = 0xFFEF4444.toInt(), defaultActionKey = "worry_debt",
        keywords = listOf("ভাঙা ঘর", "ভাঙা টিনের ঘর", "খালি পকেট", "ঋণের চিন্তা", "সামান্য পুঁজি", "ছোট্ট দোকান", "অভাবের দিন", "অপমানিত", "struggle", "empty pocket")
    ),
    ENTREPRENEUR_HOME_CRAFT(
        key = "ent_home_craft", labelBn = "ঘরোয়া সেলাই, পিঠা ও হস্তশিল্প", sector = AgriSector.ENTREPRENEUR,
        primaryHex = 0xFF9333EA.toInt(), accentHex = 0xFFF9A8D4.toInt(), defaultActionKey = "work_hard",
        keywords = listOf("সেলাই মেশিন", "নকশিকাঁথা", "পিঠা তৈরি", "আচার তৈরি", "বাঁশ ও বেত", "বেতের ঝুড়ি", "বেতের ঝুড়ি", "কুলা", "নার্সারি ব্যবসা", "চারা উৎপাদন", "হস্তশিল্প", "ভ্যানে সবজি", "sewing machine", "nokshikantha", "nursery")
    ),
    ENTREPRENEUR_FACTORY_MIDDLE(
        key = "ent_factory", labelBn = "ক্ষুদ্র কারখানা ও প্যাকিং রুম", sector = AgriSector.ENTREPRENEUR,
        primaryHex = 0xFF0F766E.toInt(), accentHex = 0xFF5EEAD4.toInt(), defaultActionKey = "work_hard",
        keywords = listOf("গার্মেন্টস", "ক্ষুদ্র কারখানা", "কারখানার মালিক", "শ্রমিক কাজ করছে", "প্যাকিং রুম", "হ্যাচারি", "দিন-রাত কাজ", "small factory", "garments", "hatchery")
    ),
    ENTREPRENEUR_SUCCESS_EMPIRE(
        key = "ent_success", labelBn = "সফল এগ্রো, পাকা বাড়ি ও পুরস্কার", sector = AgriSector.ENTREPRENEUR,
        primaryHex = 0xFF059669.toInt(), accentHex = 0xFFFACC15.toInt(), defaultActionKey = "success_award",
        keywords = listOf("এগ্রো ফার্ম", "সফল উদ্যোক্তা", "নতুন পাকা বাড়ি", "নতুন পাকা বাড়ি", "রাজকীয় বাড়ি", "রাজকীয় বাড়ি", "কর্মচারীদের বেতন", "সম্মাননা", "পুরস্কার গ্রহণ", "গাড়ি থেকে নামা", "গাড়ি থেকে নামা", "agro farm", "success story", "award")
    );

    companion object {
        fun fromKey(key: String): AgriScenePreset? =
            if (key.isBlank()) null else entries.firstOrNull {
                it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true)
            }

        fun detectFromText(text: String): AgriScenePreset? {
            val lower = text.lowercase()
            return entries.firstOrNull { preset ->
                preset.keywords.any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
            }
        }
    }
}

enum class AgriActionPreset(val key: String, val labelBn: String, val keywords: List<String>) {
    PLOW_FIELD("plow_field", "লাঙল দেওয়া", listOf("লাঙল", "চাষ দিচ্ছে", "plow")),
    SOW_WEED("sow_weed", "বীজ বপন ও নিড়ানি", listOf("বীজ বপন", "নিড়ানি", "নিড়ানি", "চারা রোপণ", "sow", "weeding")),
    SPRAY_CROP("spray_crop", "স্প্রে মেশিনে ওষুধ", listOf("স্প্রে মেশিন", "ওষুধ ছিটানো", "কীটনাশক", "spray")),
    HARVEST_PADDY("harvest_paddy", "ধান কাটা ও আঁটি বহন", listOf("ধান কাটা", "আঁটি বহন", "ফসল কাটা", "harvest")),
    CAST_NET("cast_net", "নদীতে জাল ফেলা", listOf("জাল ফেলা", "ইলিশ ধরা", "cast net")),
    PULL_NET_BASKET("pull_net_basket", "জাল টানা ও ঝুড়িতে মাছ", listOf("জাল টানা", "ঝুড়িতে মাছ", "ঝুড়িতে মাছ", "pull net")),
    FEED_FISH("feed_fish", "পুকুরে মাছের খাবার", listOf("মাছের খাবার", "feed fish")),
    FEED_COW("feed_cow", "গরুকে ঘাস-খড় খাওয়ানো", listOf("ঘাস খাওয়া", "খড় খাওয়া", "খড় খাওয়া", "feed cow")),
    MILK_COW("milk_cow", "গরুর দুধ দোয়ানো", listOf("দুধ দোয়া", "দুধ দোয়া", "milk cow")),
    FEED_POULTRY("feed_poultry", "হাঁস-মুরগিকে খাবার দেওয়া", listOf("মুরগিকে খাবার", "হাঁসকে খাবার", "feed poultry")),
    COLLECT_EGGS("collect_eggs", "খাঁচা থেকে ডিম সংগ্রহ", listOf("ডিম সংগ্রহ", "collect egg")),
    WORRY_DEBT("worry_debt", "দুশ্চিন্তা ও খালি পকেট", listOf("খালি পকেট", "দুশ্চিন্তা", "ঋণ", "worry")),
    WORK_HARD("work_hard", "কঠোর পরিশ্রম ও হিসাব", listOf("কঠোর পরিশ্রম", "হিসাব লেখা", "রাত জেগে", "hard work")),
    SUCCESS_AWARD("success_award", "বেতন দেওয়া ও পুরস্কার", listOf("বেতন দেওয়া", "বেতন দেওয়া", "পুরস্কার", "সম্মাননা", "award")),
    // Section 16 (খ ও গ) new field & river actions
    POWER_TILLER_TRACTOR("power_tiller", "পাওয়ার টিলার / ট্রাক্টর", listOf("পাওয়ার টিলার", "পাওয়ার টিলার", "ট্রাক্টর", "power tiller", "tractor")),
    IRRIGATION_PUMP("irrigation_pump", "শ্যালো সেচ পাম্পে পানি", listOf("শ্যালো মেশিন", "সেচ পাম্প", "পানি দেওয়া", "পানি দেওয়া", "irrigation")),
    THRESH_WINNOW_DRY("thresh_winnow_dry", "ধান মাড়াই ও কুলায় ঝাড়া", listOf("ধান মাড়াই", "ধান মাড়াই", "কুলা দিয়ে", "কুলা দিয়ে", "ধান ঝাড়া", "ধান ঝাড়া", "ধান শুকানো", "threshing", "winnow")),
    ROW_BOAT_OAR_POLE("row_boat_oar", "বৈঠা / লগি বেয়ে নৌকা", listOf("বৈঠা", "লগি", "নৌকা চালানো", "row boat")),
    FISHING_POLO_DHARMA("fishing_polo_dharma", "পলো, ধর্ম জাল ও চাঁই", listOf("পলো", "ধর্ম জাল", "ভেলা জাল", "বাঁশের চাঁই", "ঘুনি")),
    FISHING_ROD_ANGLING("fishing_rod_angling", "ছিপ (বড়শি) দিয়ে মাছ ধরা", listOf("ছিপ", "বড়শি", "বড়শি", "angling")),
    CARRY_BAAN_BAMBOO("carry_baan_bamboo", "বাঁকে ফসলের ভার বহন", listOf("বাঁকের", "বাঁশের ভার", "ভার বহন", "carrying pole"));

    companion object {
        fun fromKey(key: String): AgriActionPreset? =
            if (key.isBlank()) null else entries.firstOrNull {
                it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true)
            }

        fun detectFromText(text: String): AgriActionPreset? {
            val lower = text.lowercase()
            return entries.firstOrNull { act ->
                act.keywords.any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
            }
        }
    }
}

/**
 * Section 15 (ঙ) + Section 16 (ঘ ও ঙ): All 7 Supply Chain, Wholesale Market & Logistics Scenes
 */
enum class SupplyChainScenePreset(
    val key: String,
    val labelBn: String,
    val subtitleBn: String,
    val primaryHex: Int,
    val accentHex: Int,
    val keywords: List<String>
) {
    MUSHROOM_PRODUCTION_PACKING(
        key = "mushroom_packing",
        labelBn = "মাশরুম উৎপাদন ও কার্টন প্যাকিং",
        subtitleBn = "স্পন তাক • তাজা মাশরুম • ফুড-গ্রেড প্যাকেট • কস্টেপ সিল",
        primaryHex = 0xFF0F766E.toInt(),
        accentHex = 0xFFFEF08A.toInt(),
        keywords = listOf("মাশরুম চাষ", "মাশরুম ফার্ম", "স্পন", "মাশরুম সংগ্রহ", "কার্টনজাত", "প্যাকেজিং", "ফুড-গ্রেড", "কস্টেপ", "বয়ামে ভরা", "বয়ামে ভরা", "ঘি জ্বাল", "খেজুরের গুড় তৈরি", "শুঁটকি প্রক্রিয়া", "mushroom farm", "packaging", "carton box", "spawn bag")
    ),
    COURIER_SERVICE_OFFICE(
        key = "courier_office",
        labelBn = "কুরিয়ার অফিস, ওজন মেশিন ও কাভার্ড ভ্যান",
        subtitleBn = "কাউন্টার বুকিং • ডিজিটাল স্কেল • রশিদ • কাভার্ড ভ্যান",
        primaryHex = 0xFF1D4ED8.toInt(),
        accentHex = 0xFFFACC15.toInt(),
        keywords = listOf("কুরিয়ার অফিস", "কুরিয়ার অফিস", "কুরিয়ার বুকিং", "কুরিয়ার বুকিং", "ওজন মাপা", "ওজন মেশিন", "বুকিং রশিদ", "কাভার্ড ভ্যান", "কুরিয়ার হাব", "কুরিয়ার হাব", "courier office", "covered van", "digital scale")
    ),
    VILLAGE_LAUNCH_GHAT(
        key = "village_launch_ghat",
        labelBn = "গ্রামের লঞ্চঘাট ও দোতলা লঞ্চের ডেক",
        subtitleBn = "নদীপথে কার্টন বোঝাই • সারেং • কুলি • দোতলা লঞ্চ",
        primaryHex = 0xFF0369A1.toInt(),
        accentHex = 0xFF38BDF8.toInt(),
        keywords = listOf("গ্রামের লঞ্চঘাট", "লঞ্চে মাল", "লঞ্চের ডেক", "কার্গো", "দোতলা লঞ্চ", "সারেং", "নদীপথে লঞ্চ", "লঞ্চঘাটে ভ্যান", "launch deck", "river cargo")
    ),
    CITY_LAUNCH_TERMINAL(
        key = "city_launch_terminal",
        labelBn = "শহরের লঞ্চ টার্মিনাল (সদরঘাট ও পিকআপ)",
        subtitleBn = "কুলিদের মাথায় কার্টন • আনলোডিং • মিনি পিকআপ ভ্যান",
        primaryHex = 0xFF1E3A8A.toInt(),
        accentHex = 0xFFFB923C.toInt(),
        keywords = listOf("সদরঘাট", "লঞ্চ টার্মিনাল", "কুলিদের মাথা", "পিকআপ ভ্যান", "পিকআপে তোলা", "আনলোড", "sadarghat", "launch terminal", "pickup truck")
    ),
    CITY_HOTEL_RESTAURANT(
        key = "hotel_restaurant",
        labelBn = "শহরের হোটেল, রেস্তোরাঁ ও শেফ কিচেন",
        subtitleBn = "ম্যানেজার মিটিং • স্যাম্পল • মাশরুম স্যুপ • পেমেন্ট",
        primaryHex = 0xFF9A3412.toInt(),
        accentHex = 0xFFFDE047.toInt(),
        keywords = listOf("প্রধান বাবুর্চি", "হেড শেফ", "হোটেল ম্যানেজার", "রেস্তোরাঁর কিচেন", "মাশরুম স্যুপ", "রেস্তোরাঁয় সাপ্লাই", "রেস্তোরাঁয় সাপ্লাই", "স্যাম্পল দেখানো", "আবাসিক হোটেল", "ওয়েটার", "ওয়েটার", "head chef", "hotel manager", "restaurant kitchen", "mushroom soup")
    ),
    SUPERSHOP_WHOLESALE_MARKET(
        key = "supershop_wholesale",
        labelBn = "সুপারশপ, পাইকারি আড়ত ও ডেলিভারি",
        subtitleBn = "তাক সাজানো দোকান • আড়তদার • অনলাইন পার্সেল COD",
        primaryHex = 0xFF6D28D9.toInt(),
        accentHex = 0xFF4ADE80.toInt(),
        keywords = listOf("সুপারশপ", "পাইকারি আড়ত", "পাইকারি আড়ত", "আড়তদার", "আড়তদার", "ই-কমার্স পার্সেল", "বাসায় পার্সেল", "বাসায় পার্সেল", "supershop", "wholesale market")
    ),
    RIVER_FISH_VEG_AROT(
        key = "river_fish_veg_arot",
        labelBn = "নদীর পাড়ের মাছের আড়ত ও সবজির মোকাম",
        subtitleBn = "প্লাস্টিক ক্যারেট • বাঁশের ঝুড়ি • ভ্যান/নসিমন • ট্রাক ও লঞ্চ লোড",
        primaryHex = 0xFF0E7490.toInt(),
        accentHex = 0xFFFACC15.toInt(),
        keywords = listOf("মাছের আড়ত", "মাছের আড়ত", "সবজির মোকাম", "প্লাস্টিক ক্যারেট", "নসিমন", "মাল লোড", "নদীর ঘাটে মাছ", "fish market", "vegetable market", "arot")
    );

    companion object {
        fun fromKey(key: String): SupplyChainScenePreset? =
            if (key.isBlank()) null else entries.firstOrNull {
                it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true)
            }

        fun detectFromText(text: String): SupplyChainScenePreset? {
            val lower = text.lowercase()
            return entries.firstOrNull { preset ->
                preset.keywords.any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
            }
        }
    }
}

sealed interface ActiveAgriOrSupplyScene {
    data class Agri(val preset: AgriScenePreset, val action: AgriActionPreset) : ActiveAgriOrSupplyScene
    data class SupplyChain(val preset: SupplyChainScenePreset) : ActiveAgriOrSupplyScene
}

object AgriSupplyDetector {
    fun resolveActiveScene(slide: MotionSlide): ActiveAgriOrSupplyScene? {
        // Explicit user selections take highest priority
        SupplyChainScenePreset.fromKey(slide.supplyChainSceneKey)?.let {
            return ActiveAgriOrSupplyScene.SupplyChain(it)
        }
        AgriScenePreset.fromKey(slide.agriSceneKey)?.let { agri ->
            val act = AgriActionPreset.fromKey(slide.agriActionKey)
                ?: AgriActionPreset.fromKey(agri.defaultActionKey)
                ?: AgriActionPreset.WORK_HARD
            return ActiveAgriOrSupplyScene.Agri(agri, act)
        }

        // Strict smart-word auto-detection from slide script/setting
        val full = "${slide.settingDetails} ${slide.text}"
        SupplyChainScenePreset.detectFromText(full)?.let {
            return ActiveAgriOrSupplyScene.SupplyChain(it)
        }
        AgriScenePreset.detectFromText(full)?.let { agri ->
            val act = AgriActionPreset.detectFromText(full)
                ?: AgriActionPreset.fromKey(agri.defaultActionKey)
                ?: AgriActionPreset.WORK_HARD
            return ActiveAgriOrSupplyScene.Agri(agri, act)
        }
        return null
    }
}
