package com.example.data

/**
 * Section 17: Complete Catalog & Strict Auto-Detector for Daily Life, Household Chores,
 * Sleeping/Resting, Dining Positions, Backyard Poultry & Pet Care, and Village Road/Tea Stall Adda.
 *
 * Uses BengaliKeywordMatcher.containsSmartWord strictly so unrelated stories are never hijacked.
 */

enum class DailySceneCategory(val key: String, val labelBn: String) {
    GATE_DOOR_ENTRY("gate_door", "গেট ও দরজা"),
    HOUSEHOLD_COOKING("household", "কাজ ও রান্না"),
    SLEEP_REST_LEISURE("sleep_rest", "ঘুম ও বিশ্রাম"),
    DINING_EATING("dining", "খাওয়া-দাওয়া"),
    BACKYARD_POULTRY_PET("pet_poultry", "পশুপাখি ও খামার"),
    VILLAGE_ROAD_ADDA("village_adda", "রাস্তা ও আড্ডা")
}

enum class DailyLifeScenePreset(
    val key: String,
    val labelBn: String,
    val category: DailySceneCategory,
    val primaryHex: Int,
    val accentHex: Int,
    val keywords: List<String>
) {
    // === ১৭.ক) বাড়ির গেট, কলিং বেল ও দরজা ===
    MAIN_GATE_OPEN_CLOSE(
        key = "main_gate", labelBn = "বাড়ির মেইন গেট খোলা ও বন্ধ",
        category = DailySceneCategory.GATE_DOOR_ENTRY,
        primaryHex = 0xFF334155.toInt(), accentHex = 0xFFF59E0B.toInt(),
        keywords = listOf("মেইন গেট", "গেট খোলা", "গেট বন্ধ", "তালা খোলা", "ছিটকিনি", "গেট ঠেলে", "বাড়ির গেট", "বাড়ির গেট", "main gate")
    ),
    DOORBELL_RING_WAIT(
        key = "doorbell_ring", labelBn = "কলিং বেল বাজানো ও অপেক্ষা",
        category = DailySceneCategory.GATE_DOOR_ENTRY,
        primaryHex = 0xFF1D4ED8.toInt(), accentHex = 0xFF38BDF8.toInt(),
        keywords = listOf("কলিং বেল", "কলিংবেল", "বেল বাজা", "বেল চাপা", "doorbell", "calling bell")
    ),
    DOOR_KNOCK_GREET(
        key = "door_knock", labelBn = "দরজায় কড়া নাড়া ও সালাম",
        category = DailySceneCategory.GATE_DOOR_ENTRY,
        primaryHex = 0xFF78350F.toInt(), accentHex = 0xFFFCD34D.toInt(),
        keywords = listOf("কড়া নাড়া", "কড়া নাড়া", "দরজায় নক", "দরজায় নক", "দরজা খোলা", "দরজা বন্ধ", "knock door")
    ),
    WINDOW_CURTAIN_MORNING(
        key = "window_curtain", labelBn = "সকালে দরজা-জানালা ও পর্দা খোলা",
        category = DailySceneCategory.GATE_DOOR_ENTRY,
        primaryHex = 0xFF0284C7.toInt(), accentHex = 0xFFFEF08A.toInt(),
        keywords = listOf("পর্দা সরিয়ে", "পর্দা সরিয়ে", "জানালা খোলা", "জানালা খুলে", "বাইরে তাকানো", "open window", "curtain")
    ),
    SHOES_OFF_TUBEWELL_WASH(
        key = "shoes_wash", labelBn = "জুতা খোলা ও টিউবওয়েলে হাত-মুখ ধোয়া",
        category = DailySceneCategory.GATE_DOOR_ENTRY,
        primaryHex = 0xFF0F766E.toInt(), accentHex = 0xFF7DD3FC.toInt(),
        keywords = listOf("জুতা খোলা", "স্যান্ডেল খোলা", "পা ধোয়া", "পা ধোয়া", "হাত-মুখ ধোয়া", "হাত-মুখ ধোয়া", "টিউবওয়েল", "টিউবওয়েল", "টিউবওয়েলে", "টিউবওয়েলে", "কলসিতে পানি", "tubewell", "wash face")
    ),

    // === ১৭.খ) ঘরের কাজকর্ম, পরিষ্কার ও রান্নাবান্না ===
    SWEEP_MOP_FLOOR(
        key = "sweep_mop", labelBn = "ঘর ঝাড়ু দেওয়া ও বালতি-মবে মোছা",
        category = DailySceneCategory.HOUSEHOLD_COOKING,
        primaryHex = 0xFF0D9488.toInt(), accentHex = 0xFF5EEAD4.toInt(),
        keywords = listOf("ঝাড়ু", "ঝাড়ু", "ঘর মোছা", "মেঝে মোছা", "বালতি-মব", "মব দিয়ে", "মব দিয়ে", "উঠান ঝাড়ু", "উঠান ঝাড়ু", "sweeping", "mopping")
    ),
    MAKE_BED_WARDROBE_LAUNDRY(
        key = "bed_laundry_iron", labelBn = "খাট গোছানো, কাপড় ধোয়া ও ইস্ত্রি",
        category = DailySceneCategory.HOUSEHOLD_COOKING,
        primaryHex = 0xFF6D28D9.toInt(), accentHex = 0xFFF9A8D4.toInt(),
        keywords = listOf("বিছানা গোছানো", "চাদর ঝাড়া", "চাদর ঝাড়া", "কাঁথা ভাঁজ", "আলমারি", "ওয়ারড্রব", "ওয়ারড্রব", "কাপড় ধোয়া", "কাপড় ধোয়া", "কাপড় শুকানো", "কাপড় শুকানো", "ইস্ত্রি", "আয়রন", "আয়রন", "ছেঁড়া কাপড়", "ছেঁড়া কাপড়", "laundry", "ironing")
    ),
    KITCHEN_COOKING_CLAY_GAS(
        key = "kitchen_cooking", labelBn = "মাটির/গ্যাসের চুলা, বঁটি ও শিল-পাটা",
        category = DailySceneCategory.HOUSEHOLD_COOKING,
        primaryHex = 0xFFEA580C.toInt(), accentHex = 0xFFFDE047.toInt(),
        keywords = listOf("মাটির চুলা", "গ্যাসের চুলা", "খুন্তি", "শিল-পাটা", "মসলা বাটা", "ব্লেন্ডার", "বঁটি", "সবজি কাটা", "থালা-বাসন", "হাঁড়ি-পাতিল ধোয়া", "হাঁড়ি-পাতিল ধোয়া", "রান্নাবান্না", "রান্নাঘর", "cooking", "kitchen")
    ),

    // === ১৭.গ) ঘুম, বিশ্রাম ও অবসর সময় ===
    SLEEPING_ON_BED(
        key = "sleeping_bed", labelBn = "খাটে কাঁথা-মশারিতে গভীর ঘুম",
        category = DailySceneCategory.SLEEP_REST_LEISURE,
        primaryHex = 0xFF1E3A8A.toInt(), accentHex = 0xFF93C5FD.toInt(),
        keywords = listOf("খাটে ঘুমানো", "ঘুমিয়ে", "ঘুমিয়ে", "গভীর ঘুম", "কাঁথা গায়ে", "কাঁথা গায়ে", "কম্বল", "মশারি", "নাক ডাকা", "দুঃস্বপ্ন", "sleeping on bed", "nightmare")
    ),
    MORNING_ALARM_STRETCH(
        key = "morning_alarm", labelBn = "অ্যালার্ম শুনে হাই তুলে ওঠা",
        category = DailySceneCategory.SLEEP_REST_LEISURE,
        primaryHex = 0xFFD97706.toInt(), accentHex = 0xFFFEF08A.toInt(),
        keywords = listOf("অ্যালার্ম", "আড়মোড়া", "আড়মোড়া", "হাই তুলে", "ঘুম থেকে উঠে", "সকালে ঘুম", "alarm clock", "wake up")
    ),
    SOFA_TV_TEA_REST(
        key = "sofa_tv_rest", labelBn = "সোফায় টিভি, পত্রিকা, চা ও হাতপাখা",
        category = DailySceneCategory.SLEEP_REST_LEISURE,
        primaryHex = 0xFF475569.toInt(), accentHex = 0xFF38BDF8.toInt(),
        keywords = listOf("সোফায় বসে", "সোফায় বসে", "আরামকেদারা", "টিভি দেখা", "খবরের কাগজ", "পত্রিকা পড়া", "পত্রিকা পড়া", "বারান্দায় বসে", "বারান্দায় বসে", "মোবাইলে স্ক্রল", "হাতপাখা", "দাদির কোলে", "মায়ের কোলে", "মায়ের কোলে", "watching tv", "newspaper")
    ),

    // === ১৭.ঘ) খাওয়া-দাওয়া করার বিভিন্ন পজিশন ===
    DINING_TABLE_FAMILY(
        key = "dining_table", labelBn = "ডাইনিং টেবিলে পরিবারের সাথে খাওয়া",
        category = DailySceneCategory.DINING_EATING,
        primaryHex = 0xFF92400E.toInt(), accentHex = 0xFFFDE68A.toInt(),
        keywords = listOf("ডাইনিং টেবিল", "ডাইনিং টেবিলে", "পরিবার মিলে খাওয়া", "পরিবার মিলে খাওয়া", "ভাত বেড়ে", "ভাত বেড়ে", "dining table", "family dinner")
    ),
    FLOOR_MAT_DINING(
        key = "floor_mat_dining", labelBn = "মেঝেতে পাটি বিছিয়ে গোল হয়ে খাওয়া",
        category = DailySceneCategory.DINING_EATING,
        primaryHex = 0xFF059669.toInt(), accentHex = 0xFFFCD34D.toInt(),
        keywords = listOf("পাটি বিছিয়ে", "পাটি বিছিয়ে", "চাটাই বিছিয়ে", "চাটাই বিছিয়ে", "মেঝেতে বসে", "নিচে বসে ভাত", "floor mat", "eating on floor")
    ),
    COURTYARD_DINING_SNACK(
        key = "courtyard_dining", labelBn = "উঠানে পিঁড়ি-চাটাইয়ে ভাত, পিঠা ও মুড়ি-চা",
        category = DailySceneCategory.DINING_EATING,
        primaryHex = 0xFFB45309.toInt(), accentHex = 0xFFFDE047.toInt(),
        keywords = listOf("উঠানে বসে খাওয়া", "উঠানে বসে খাওয়া", "পিঁড়ি", "পিঁড়ি", "রোদ পোহাতে", "মুড়ি-চানাচুর", "মুড়ি-চানাচুর", "বিকেলের নাস্তা", "উঠানে পিঠা", "courtyard dining", "evening snack")
    ),

    // === ১৭.ঙ) বাড়িতে হাঁস-মুরগি ও পশুপাখি পালন ===
    BACKYARD_POULTRY_FEEDING(
        key = "backyard_poultry", labelBn = "উঠানে হাঁস-মুরগি ও কবুতর খাওয়ানো",
        category = DailySceneCategory.BACKYARD_POULTRY_PET,
        primaryHex = 0xFFCA8A04.toInt(), accentHex = 0xFFFEF08A.toInt(),
        keywords = listOf("আয় আয় তুতুতু", "আয় আয় তুতুতু", "চাল ছিটিয়ে", "চাল ছিটিয়ে", "খোপে তোলা", "কবুতরকে খাওয়া", "কবুতরকে খাওয়া", "বাঁশের খাঁচা", "feeding chickens", "backyard poultry")
    ),
    COW_BATH_PET_CARE(
        key = "cow_bath_pet", labelBn = "গরু গোসল, পাখির খাঁচা ও বিড়াল-কুকুর",
        category = DailySceneCategory.BACKYARD_POULTRY_PET,
        primaryHex = 0xFF0284C7.toInt(), accentHex = 0xFF4ADE80.toInt(),
        keywords = listOf("গরুকে গোসল", "ভুসি খাওয়া", "ভুসি খাওয়া", "খাবারের চাড়ি", "খাবারের চাড়ি", "টিয়া পাখি", "টিয়া পাখি", "ময়না পাখি", "ময়না পাখি", "পাখির খাঁচা", "বিড়ালকে আদর", "বিড়ালকে আদর", "কুকুরকে খাবার", "pet care", "cow bath", "bird cage")
    ),

    // === ১৭.চ) গ্রাম-গঞ্জের রাস্তাঘাট ও দোকানপাটে আড্ডা ===
    VILLAGE_PATH_WALK_GOSSIP(
        key = "village_path_walk", labelBn = "গ্রামের মেঠোপথ ও খেতের আইলে হাঁটা-গল্প",
        category = DailySceneCategory.VILLAGE_ROAD_ADDA,
        primaryHex = 0xFF15803D.toInt(), accentHex = 0xFFFDE047.toInt(),
        keywords = listOf("মেঠোপথ", "খেতের আইল", "গ্রামের রাস্তা", "গামছা কাঁধে", "হেঁটে বাড়ি ফেরা", "হেঁটে বাড়ি ফেরা", "হাঁটতে হাঁটতে গল্প", "village road", "village walk")
    ),
    POND_GHAT_WATER_TALK(
        key = "pond_ghat_talk", labelBn = "পুকুরঘাট ও টিউবওয়েল পাড়ে কলসি গল্প",
        category = DailySceneCategory.VILLAGE_ROAD_ADDA,
        primaryHex = 0xFF0369A1.toInt(), accentHex = 0xFFF472B6.toInt(),
        keywords = listOf("পুকুর ঘাট", "পুকুরঘাট", "কলসি কাঁখে", "কলসি নিয়ে গল্প", "পুকুরপাড়ে গল্প", "পুকুরপাড়ে গল্প", "pond ghat")
    ),
    TEA_STALL_SHOP_ADDA(
        key = "tea_stall_adda", labelBn = "চায়ের দোকান, টিভি খেলা ও বটতলার আড্ডা",
        category = DailySceneCategory.VILLAGE_ROAD_ADDA,
        primaryHex = 0xFF7C2D12.toInt(), accentHex = 0xFFFACC15.toInt(),
        keywords = listOf("চায়ের দোকান", "চায়ের দোকান", "কাঠের বেঞ্চ", "বেঞ্চে বসে", "তুমুল আড্ডা", "খোশগল্প", "মুদি দোকান", "বটতলা", "পান চিবানো", "টিভিতে খবর", "টিভিতে খেলা", "tea stall", "village adda")
    );

    companion object {
        fun fromKey(key: String): DailyLifeScenePreset? =
            if (key.isBlank()) null else entries.firstOrNull {
                it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true)
            }

        fun detectFromText(text: String): DailyLifeScenePreset? {
            val lower = text.lowercase()
            return entries.firstOrNull { preset ->
                preset.keywords.any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
            }
        }
    }
}

object DailyLifeDetector {
    fun resolveActiveScene(slide: MotionSlide): DailyLifeScenePreset? {
        DailyLifeScenePreset.fromKey(slide.dailyLifeSceneKey)?.let { return it }
        val full = "${slide.settingDetails} ${slide.text}"
        return DailyLifeScenePreset.detectFromText(full)
    }
}
