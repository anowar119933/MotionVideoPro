package com.example.graphics

/**
 * 7 Universal Non-Tech Icon Categories requested for 100% accurate Bengali/English
 * script-to-icon auto-matching:
 * - Animals & Birds (পশুপাখি)
 * - Vehicles & Transport (যানবাহন)
 * - Social Media & Apps (সোশ্যাল মিডিয়া)
 * - Mobile Banking & Banks (মোবাইল ব্যাংকিং ও ব্যাংক)
 * - People, Roles & Emotions (মানুষ, পেশা ও অনুভূতি)
 * - Election & Politics (নির্বাচন ও প্রতীক)
 * - Daily Life, Documents & Editorial (দৈনন্দিন জীবন ও ডকুমেন্ট)
 */
enum class UniversalIconCategory(
    val titleBn: String,
    val titleEn: String,
    val topHex: Int,
    val bottomHex: Int,
    val glowHex: Int,
    val rimHex: Int
) {
    ANIMALS_BIRDS(
        titleBn = "পশুপাখি",
        titleEn = "Animals & Birds",
        topHex = 0xFF15803D.toInt(),
        bottomHex = 0xFF052E16.toInt(),
        glowHex = 0xFF4ADE80.toInt(),
        rimHex = 0xFFBBF7D0.toInt()
    ),
    VEHICLES(
        titleBn = "যানবাহন",
        titleEn = "Vehicles",
        topHex = 0xFF0369A1.toInt(),
        bottomHex = 0xFF0C1F38.toInt(),
        glowHex = 0xFF38BDF8.toInt(),
        rimHex = 0xFFBAE6FD.toInt()
    ),
    SOCIAL_MEDIA(
        titleBn = "সোশ্যাল মিডিয়া",
        titleEn = "Social Media",
        topHex = 0xFF1D4ED8.toInt(),
        bottomHex = 0xFF0F172A.toInt(),
        glowHex = 0xFF60A5FA.toInt(),
        rimHex = 0xFFDBEAFE.toInt()
    ),
    MOBILE_BANKING(
        titleBn = "মোবাইল ব্যাংকিং",
        titleEn = "Mobile Banking",
        topHex = 0xFFB91C1C.toInt(),
        bottomHex = 0xFF2B0A16.toInt(),
        glowHex = 0xFFFDA4AF.toInt(),
        rimHex = 0xFFFFE4E6.toInt()
    ),
    PEOPLE_ROLES(
        titleBn = "মানুষ ও পেশা",
        titleEn = "People & Roles",
        topHex = 0xFF7C3AED.toInt(),
        bottomHex = 0xFF1E1B4B.toInt(),
        glowHex = 0xFFC4B5FD.toInt(),
        rimHex = 0xFFEDE9FE.toInt()
    ),
    ELECTION(
        titleBn = "নির্বাচন ও প্রতীক",
        titleEn = "Election & Vote",
        topHex = 0xFF047857.toInt(),
        bottomHex = 0xFF062C22.toInt(),
        glowHex = 0xFF34D399.toInt(),
        rimHex = 0xFFD1FAE5.toInt()
    ),
    DAILY_EDITORIAL(
        titleBn = "দৈনন্দিন ও ডকুমেন্ট",
        titleEn = "Daily & Editorial",
        topHex = 0xFF334155.toInt(),
        bottomHex = 0xFF0F172A.toInt(),
        glowHex = 0xFF94A3B8.toInt(),
        rimHex = 0xFFE2E8F0.toInt()
    )
}

enum class UniversalIconId {
    // 1. Animals & Birds (26)
    ANIMAL_COW, ANIMAL_GOAT, ANIMAL_BUFFALO, ANIMAL_SHEEP, ANIMAL_HORSE,
    ANIMAL_TIGER, ANIMAL_LION, ANIMAL_ELEPHANT, ANIMAL_DOG, ANIMAL_CAT,
    ANIMAL_RABBIT, ANIMAL_DEER, ANIMAL_MONKEY, ANIMAL_BEAR, ANIMAL_FISH,
    ANIMAL_SNAKE, ANIMAL_TURTLE, ANIMAL_FROG, BIRD_DOEL, BIRD_CROW,
    BIRD_PIGEON, BIRD_PEACOCK, BIRD_PARROT, BIRD_EAGLE, BIRD_DUCK_CHICKEN,
    INSECT_BUTTERFLY,

    // 2. Vehicles & Transport (22)
    VEH_BUS, VEH_TRUCK, VEH_CAR, VEH_CNG_AUTO, VEH_RICKSHAW,
    VEH_EASYBIKE, VEH_MOTORCYCLE, VEH_BICYCLE, VEH_TRAIN, VEH_METRO,
    VEH_BOAT, VEH_LAUNCH, VEH_SHIP, VEH_AIRPLANE, VEH_HELICOPTER,
    VEH_AMBULANCE, VEH_FIRETRUCK, VEH_POLICE_CAR, VEH_TAXI, VEH_VAN,
    VEH_TRACTOR, VEH_SCOOTER,

    // 3. Social Media & Platforms (18)
    SOC_FACEBOOK, SOC_YOUTUBE, SOC_TIKTOK, SOC_INSTAGRAM, SOC_WHATSAPP,
    SOC_MESSENGER, SOC_TELEGRAM, SOC_IMO, SOC_TWITTER_X, SOC_LINKEDIN,
    SOC_SNAPCHAT, SOC_PINTEREST, SOC_GOOGLE, SOC_PLAYSTORE, SOC_GMAIL,
    SOC_LIVE_STREAM, SOC_VERIFIED, SOC_HASHTAG,

    // 4. Mobile Banking, MFS & Banks (22)
    MFS_BKASH, MFS_NAGAD, MFS_ROCKET, MFS_UPAY, MFS_MCASH,
    MFS_TAP, MFS_MYCASH, MFS_OKWALLET, MFS_SURECASH, MFS_TELECASH,
    MFS_ISLAMIC_WALLET, MFS_RUPALI_CASH, MFS_CELLFIN, MFS_CITYTOUCH, MFS_NEXUSPAY,
    MFS_BANGLA_QR, MFS_EKPAY, FIN_BANK_BLDG, FIN_ATM_CARD, FIN_TAKA_CASH,
    FIN_CASH_OUT, FIN_RECHARGE,

    // 5. People, Roles, Emotions & Actions (28)
    PPL_PERSON, PPL_MAN, PPL_WOMAN, PPL_CHILD, PPL_ELDER,
    PPL_FAMILY, PPL_CROWD, PPL_DOCTOR, PPL_NURSE, PPL_TEACHER,
    PPL_STUDENT, PPL_POLICE, PPL_LAWYER_JUDGE, PPL_FARMER, PPL_WORKER,
    PPL_ENGINEER, PPL_BUSINESS, PPL_JOURNALIST, PPL_DRIVER, PPL_EXPAT,
    PPL_IMAM, EMO_HAPPY, EMO_SAD, EMO_ANGRY, EMO_THINKING,
    ACT_HANDSHAKE, ACT_WALK_RUN, ACT_CLAP_PRAY,

    // 6. Election, Voting & Symbols (24)
    ELC_BALLOT_BOX, ELC_BALLOT_PAPER, ELC_POLLING_CENTER, ELC_INKED_FINGER, ELC_EVM,
    ELC_BOAT_SYMBOL, ELC_PADDY_SYMBOL, ELC_PLOUGH_SYMBOL, ELC_SCALE_SYMBOL, ELC_FAN_SYMBOL,
    ELC_MEGAPHONE, ELC_RALLY, ELC_POSTER, ELC_CANDIDATE, ELC_RESULT_COUNT,
    ELC_PARLIAMENT, ELC_CONSTITUTION, ELC_VICTORY, ELC_ROSE_SYMBOL, ELC_CANDLE_SYMBOL,
    ELC_STAR_SYMBOL, ELC_UMBRELLA_SYMBOL, ELC_APPLE_SYMBOL, ELC_CLOCK_SYMBOL,

    // 7. Daily Life, Docs & Neutral Editorial (24)
    DAY_CHECK_RIGHT, DAY_CROSS_WRONG, DAY_WARNING, DAY_INFO, DAY_IDEA_BULB,
    DAY_QUESTION, DAY_CLOCK, DAY_CALENDAR, DAY_HOME, DAY_SHOP_MARKET,
    DAY_FOOD, DAY_WATER, DAY_FIRE, DAY_HOSPITAL, DAY_SCHOOL_BOOK,
    DAY_NID_CARD, DAY_PASSPORT, DAY_DRIVING_LICENSE, DAY_BIRTH_CERT, DAY_SIM_CARD,
    DAY_ELECTRICITY, DAY_WEATHER_RAIN, DAY_MOSQUE, DAY_TROPHY
}

data class UniversalIconSpec(
    val id: UniversalIconId,
    val category: UniversalIconCategory,
    val badgeText: String,
    val motion: TechIconMotion,
    val keywords: List<String>,
    val customTopHex: Int? = null,
    val customBottomHex: Int? = null,
    val customGlowHex: Int? = null,
    val customRimHex: Int? = null
) {
    val topHex: Int get() = customTopHex ?: category.topHex
    val bottomHex: Int get() = customBottomHex ?: category.bottomHex
    val glowHex: Int get() = customGlowHex ?: category.glowHex
    val rimHex: Int get() = customRimHex ?: category.rimHex
}

object UniversalIconCatalog {

    val allSpecs: List<UniversalIconSpec> = listOf(
        // ==================== 1. ANIMALS & BIRDS (পশুপাখি) ====================
        UniversalIconSpec(
            UniversalIconId.ANIMAL_COW, UniversalIconCategory.ANIMALS_BIRDS, "গরু", TechIconMotion.BOUNCE_POP,
            listOf("গরু", "গাভী", "ষাঁড়", "বাছুর", "গবাদি", "কোরবানি", "কোরবানী", "হাট", "cow", "cattle", "ox", "bull", "calf", "beef"),
            0xFF92400E.toInt(), 0xFF3B1A06.toInt(), 0xFFFCD34D.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_GOAT, UniversalIconCategory.ANIMALS_BIRDS, "ছাগল", TechIconMotion.BOUNCE_POP,
            listOf("ছাগল", "খাসি", "খাসী", "পাঠা", "বকরি", "goat", "kid"),
            0xFFB45309.toInt(), 0xFF451A03.toInt(), 0xFFFBBF24.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_BUFFALO, UniversalIconCategory.ANIMALS_BIRDS, "মহিষ", TechIconMotion.FLOAT_PULSE,
            listOf("মহিষ", "buffalo", "bison"),
            0xFF334155.toInt(), 0xFF0F172A.toInt(), 0xFF94A3B8.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_SHEEP, UniversalIconCategory.ANIMALS_BIRDS, "ভেড়া", TechIconMotion.BOUNCE_POP,
            listOf("ভেড়া", "ভেড়া", "দুম্বা", "মেষ", "sheep", "lamb"),
            0xFF475569.toInt(), 0xFF1E293B.toInt(), 0xFFE2E8F0.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_HORSE, UniversalIconCategory.ANIMALS_BIRDS, "ঘোড়া", TechIconMotion.ROCKET_GLIDE,
            listOf("ঘোড়া", "ঘোড়া", "ঘোটক", "horse", "pony"),
            0xFF9A3412.toInt(), 0xFF431407.toInt(), 0xFFFB923C.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_TIGER, UniversalIconCategory.ANIMALS_BIRDS, "বাঘ", TechIconMotion.ALERT_SHAKE,
            listOf("বাঘ", "রয়েল বেঙ্গল", "বেঙ্গল টাইগার", "সুন্দরবন", "tiger", "bengal tiger"),
            0xFFEA580C.toInt(), 0xFF431407.toInt(), 0xFFFBBF24.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_LION, UniversalIconCategory.ANIMALS_BIRDS, "সিংহ", TechIconMotion.SHIELD_GLOW,
            listOf("সিংহ", "সিংহী", "lion", "king of jungle"),
            0xFFD97706.toInt(), 0xFF451A03.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_ELEPHANT, UniversalIconCategory.ANIMALS_BIRDS, "হাতি", TechIconMotion.FLOAT_PULSE,
            listOf("হাতি", "হাতী", "elephant", "gajah"),
            0xFF475569.toInt(), 0xFF0F172A.toInt(), 0xFFCBD5E1.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_DOG, UniversalIconCategory.ANIMALS_BIRDS, "কুকুর", TechIconMotion.BOUNCE_POP,
            listOf("কুকুর", "কুকুরছানা", "পোষা কুকুর", "dog", "puppy", "hound"),
            0xFF92400E.toInt(), 0xFF451A03.toInt(), 0xFFFDBA74.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_CAT, UniversalIconCategory.ANIMALS_BIRDS, "বিড়াল", TechIconMotion.BOUNCE_POP,
            listOf("বিড়াল", "বিড়াল", "বেড়াল", "বেড়াল", "cat", "kitten", "kitty"),
            0xFFC2410C.toInt(), 0xFF431407.toInt(), 0xFFFDBA74.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_RABBIT, UniversalIconCategory.ANIMALS_BIRDS, "খরগোশ", TechIconMotion.BOUNCE_POP,
            listOf("খরগোশ", "rabbit", "bunny"),
            0xFFDB2777.toInt(), 0xFF500724.toInt(), 0xFFF9A8D4.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_DEER, UniversalIconCategory.ANIMALS_BIRDS, "হরিণ", TechIconMotion.FLOAT_PULSE,
            listOf("হরিণ", "চিত্রা হরিণ", "deer", "stag"),
            0xFFB45309.toInt(), 0xFF451A03.toInt(), 0xFFFDE68A.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_MONKEY, UniversalIconCategory.ANIMALS_BIRDS, "বানর", TechIconMotion.BOUNCE_POP,
            listOf("বানর", "বাঁদর", "হনুমান", "monkey", "ape"),
            0xFF78350F.toInt(), 0xFF291408.toInt(), 0xFFFBBF24.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_BEAR, UniversalIconCategory.ANIMALS_BIRDS, "ভালুক", TechIconMotion.FLOAT_PULSE,
            listOf("ভালুক", "ভাল্লুক", "পান্ডা", "bear", "panda"),
            0xFF57534E.toInt(), 0xFF1C1917.toInt(), 0xFFD6D3D1.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_FISH, UniversalIconCategory.ANIMALS_BIRDS, "মাছ", TechIconMotion.WAVE_BEAT,
            listOf("মাছ", "ইলিশ", "রুই", "কাতলা", "চিংড়ি", "মৎস্য", "পুকুর", "মাছ চাষ", "fish", "hilsa", "shrimp", "salmon", "aquarium"),
            0xFF0284C7.toInt(), 0xFF082F49.toInt(), 0xFF38BDF8.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_SNAKE, UniversalIconCategory.ANIMALS_BIRDS, "সাপ", TechIconMotion.WAVE_BEAT,
            listOf("সাপ", "গোখরা", "অজগর", "বিষাক্ত সাপ", "snake", "cobra", "python", "venom"),
            0xFF166534.toInt(), 0xFF052E16.toInt(), 0xFF86EFAC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_TURTLE, UniversalIconCategory.ANIMALS_BIRDS, "কচ্ছপ", TechIconMotion.FLOAT_PULSE,
            listOf("কচ্ছপ", "কাছিম", "turtle", "tortoise"),
            0xFF15803D.toInt(), 0xFF052E16.toInt(), 0xFF6EE7B7.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ANIMAL_FROG, UniversalIconCategory.ANIMALS_BIRDS, "ব্যাঙ", TechIconMotion.BOUNCE_POP,
            listOf("ব্যাঙ", "ব্যাং", "frog", "toad"),
            0xFF65A30D.toInt(), 0xFF1A2E05.toInt(), 0xFFBEF264.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.BIRD_DOEL, UniversalIconCategory.ANIMALS_BIRDS, "পাখি", TechIconMotion.ROCKET_GLIDE,
            listOf("পাখি", "পাখী", "দোয়েল", "দোয়েল", "শালিক", "চড়ুই", "চড়ুই", "কোকিল", "বুলবুল", "bird", "doel", "magpie", "sparrow"),
            0xFF0D9488.toInt(), 0xFF042F2E.toInt(), 0xFF5EEAD4.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.BIRD_CROW, UniversalIconCategory.ANIMALS_BIRDS, "কাক", TechIconMotion.BOUNCE_POP,
            listOf("কাক", "প্যাঁচা", "পেঁচা", "crow", "raven", "owl"),
            0xFF334155.toInt(), 0xFF020617.toInt(), 0xFF94A3B8.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.BIRD_PIGEON, UniversalIconCategory.ANIMALS_BIRDS, "কবুতর", TechIconMotion.FLOAT_PULSE,
            listOf("কবুতর", "পায়রা", "পায়রা", "ঘুঘু", "শান্তির পায়রা", "pigeon", "dove"),
            0xFF0369A1.toInt(), 0xFF0C4A6E.toInt(), 0xFFE0F2FE.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.BIRD_PEACOCK, UniversalIconCategory.ANIMALS_BIRDS, "ময়ূর", TechIconMotion.SHIELD_GLOW,
            listOf("ময়ূর", "ময়ূর", "ময়ূরী", "peacock"),
            0xFF0F766E.toInt(), 0xFF1E1B4B.toInt(), 0xFF2DD4BF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.BIRD_PARROT, UniversalIconCategory.ANIMALS_BIRDS, "টিয়া", TechIconMotion.BOUNCE_POP,
            listOf("টিয়া", "টিয়া", "তোতা", "ময়না", "ময়না", "পোষা পাখি", "parrot", "macaw"),
            0xFF16A34A.toInt(), 0xFF052E16.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.BIRD_EAGLE, UniversalIconCategory.ANIMALS_BIRDS, "ঈগল", TechIconMotion.ROCKET_GLIDE,
            listOf("ঈগল", "বাজপাখি", "শকুন", "eagle", "hawk", "falcon"),
            0xFF92400E.toInt(), 0xFF1C1917.toInt(), 0xFFFBBF24.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.BIRD_DUCK_CHICKEN, UniversalIconCategory.ANIMALS_BIRDS, "হাঁস", TechIconMotion.BOUNCE_POP,
            listOf("হাঁস", "মুরগি", "মুরগী", "মোরগ", "ডিম", "পোল্ট্রি", "হাঁস-মুরগি", "duck", "chicken", "hen", "rooster", "poultry", "egg"),
            0xFFCA8A04.toInt(), 0xFF422006.toInt(), 0xFFFEF08A.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.INSECT_BUTTERFLY, UniversalIconCategory.ANIMALS_BIRDS, "পোকা", TechIconMotion.WAVE_BEAT,
            listOf("প্রজাপতি", "মৌমাছি", "পিঁপড়া", "মশা", "ফড়িং", "পোকামাকড়", "butterfly", "bee", "honey", "mosquito", "ant"),
            0xFF7C3AED.toInt(), 0xFF2E1065.toInt(), 0xFFF472B6.toInt()
        ),

        // ==================== 2. VEHICLES & TRANSPORT (যানবাহন) ====================
        UniversalIconSpec(
            UniversalIconId.VEH_BUS, UniversalIconCategory.VEHICLES, "বাস", TechIconMotion.ROCKET_GLIDE,
            listOf("বাস", "মিনিবাস", "কোচ", "এসি বাস", "যাত্রীবাহী বাস", "স্কুল বাস", "bus", "minibus", "coach"),
            0xFF0284C7.toInt(), 0xFF0C4A6E.toInt(), 0xFF7DD3FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_TRUCK, UniversalIconCategory.VEHICLES, "ট্রাক", TechIconMotion.ROCKET_GLIDE,
            listOf("ট্রাক", "পিকআপ", "কাভার্ড ভ্যান", "লরি", "পণ্যবাহী", "truck", "lorry", "pickup", "cargo"),
            0xFFD97706.toInt(), 0xFF451A03.toInt(), 0xFFFCD34D.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_CAR, UniversalIconCategory.VEHICLES, "গাড়ি", TechIconMotion.ROCKET_GLIDE,
            listOf("গাড়ি", "গাড়ি", "প্রাইভেট কার", "প্রাইভেটকার", "কার", "মাইক্রোবাস", "জিপ", "car", "sedan", "suv", "jeep", "microbus", "automobile"),
            0xFFDC2626.toInt(), 0xFF450A0A.toInt(), 0xFFFCA5A5.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_CNG_AUTO, UniversalIconCategory.VEHICLES, "সিএনজি", TechIconMotion.WAVE_BEAT,
            listOf("সিএনজি", "অটোরিকশা", "অটো", "সিএনজি অটো", "বেবিট্যাক্সি", "cng", "auto rickshaw", "tuk tuk"),
            0xFF16A34A.toInt(), 0xFF052E16.toInt(), 0xFF86EFAC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_RICKSHAW, UniversalIconCategory.VEHICLES, "রিকশা", TechIconMotion.BOUNCE_POP,
            listOf("রিকশা", "রিক্সা", "রিস্কা", "ব্যাটারি রিকশা", "rickshaw", "pedicab"),
            0xFFDB2777.toInt(), 0xFF500724.toInt(), 0xFFF9A8D4.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_EASYBIKE, UniversalIconCategory.VEHICLES, "বাইক", TechIconMotion.ROCKET_GLIDE,
            listOf("ইজিবাইক", "ইজি বাইক", "মিশুক", "টমটম", "নসিমন", "করিমন", "easybike", "easy bike"),
            0xFF0D9488.toInt(), 0xFF042F2E.toInt(), 0xFF5EEAD4.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_MOTORCYCLE, UniversalIconCategory.VEHICLES, "মোটর", TechIconMotion.ROCKET_GLIDE,
            listOf("মোটরসাইকেল", "মোটর সাইকেল", "বাইক", "মোটরবাইক", "হোন্ডা", "motorcycle", "motorbike", "bike", "yamaha", "honda", "bajaj", "pulsar"),
            0xFFEA580C.toInt(), 0xFF431407.toInt(), 0xFFFDBA74.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_BICYCLE, UniversalIconCategory.VEHICLES, "সাইকেল", TechIconMotion.SPIN_GEAR,
            listOf("সাইকেল", "বাইসাইকেল", "বাই-সাইকেল", "bicycle", "cycle"),
            0xFF0891B2.toInt(), 0xFF083344.toInt(), 0xFF67E8F9.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_TRAIN, UniversalIconCategory.VEHICLES, "ট্রেন", TechIconMotion.ROCKET_GLIDE,
            listOf("ট্রেন", "রেল", "রেলগাড়ি", "রেলগাড়ি", "রেলওয়ে", "রেলওয়ে", "স্টেশন", "train", "rail", "railway"),
            0xFF1D4ED8.toInt(), 0xFF0F172A.toInt(), 0xFF93C5FD.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_METRO, UniversalIconCategory.VEHICLES, "মেট্রো", TechIconMotion.ROCKET_GLIDE,
            listOf("মেট্রোরেল", "মেট্রো রেল", "মেট্রো", "এমআরটি", "metro", "metro rail", "mrt"),
            0xFF059669.toInt(), 0xFF064E3B.toInt(), 0xFF6EE7B7.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_BOAT, UniversalIconCategory.VEHICLES, "নৌকা", TechIconMotion.WAVE_BEAT,
            listOf("নৌকা", "ডিঙি", "ট্রলার", "স্পিডবোট", "খেয়া", "নদী", "boat", "canoe", "speedboat", "ferry boat"),
            0xFF0284C7.toInt(), 0xFF082F49.toInt(), 0xFF7DD3FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_LAUNCH, UniversalIconCategory.VEHICLES, "লঞ্চ", TechIconMotion.WAVE_BEAT,
            listOf("লঞ্চ", "ফেরি", "সদরঘাট", "launch", "ferry"),
            0xFF0369A1.toInt(), 0xFF0C1F38.toInt(), 0xFFBAE6FD.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_SHIP, UniversalIconCategory.VEHICLES, "জাহাজ", TechIconMotion.WAVE_BEAT,
            listOf("জাহাজ", "কার্গো জাহাজ", "বন্দর", "সমুদ্র", "ship", "vessel", "cruise"),
            0xFF1E3A8A.toInt(), 0xFF0B1F4B.toInt(), 0xFF60A5FA.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_AIRPLANE, UniversalIconCategory.VEHICLES, "বিমান", TechIconMotion.ROCKET_GLIDE,
            listOf("বিমান", "উড়োজাহাজ", "উড়োজাহাজ", "ফ্লাইট", "এয়ারপোর্ট", "এয়ারপোর্ট", "airplane", "aeroplane", "plane", "flight", "airport", "airline"),
            0xFF2563EB.toInt(), 0xFF0F172A.toInt(), 0xFF93C5FD.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_HELICOPTER, UniversalIconCategory.VEHICLES, "হেলি", TechIconMotion.SPIN_GEAR,
            listOf("হেলিকপ্টার", "চপার", "helicopter", "chopper"),
            0xFF475569.toInt(), 0xFF0F172A.toInt(), 0xFFCBD5E1.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_AMBULANCE, UniversalIconCategory.VEHICLES, "জরুরি", TechIconMotion.ALERT_SHAKE,
            listOf("অ্যাম্বুলেন্স", "এম্বুলেন্স", "জরুরি গাড়ি", "ambulance"),
            0xFFDC2626.toInt(), 0xFF7F1D1D.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_FIRETRUCK, UniversalIconCategory.VEHICLES, "ফায়ার", TechIconMotion.ALERT_SHAKE,
            listOf("ফায়ার সার্ভিস", "ফায়ার সার্ভিস", "দমকল", "ফায়ার ব্রিগেড", "অগ্নিনির্বাপক", "fire truck", "fire service", "fire brigade"),
            0xFFB91C1C.toInt(), 0xFF450A0A.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_POLICE_CAR, UniversalIconCategory.VEHICLES, "পুলিশ", TechIconMotion.ALERT_SHAKE,
            listOf("পুলিশ ভ্যান", "পুলিশের গাড়ি", "র‍্যাব গাড়ি", "টহল গাড়ি", "police car", "police van", "patrol"),
            0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), 0xFF60A5FA.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_TAXI, UniversalIconCategory.VEHICLES, "ট্যাক্সি", TechIconMotion.ROCKET_GLIDE,
            listOf("ট্যাক্সি", "উবার", "পাঠাও কার", "ক্যাব", "taxi", "cab", "uber"),
            0xFFEAB308.toInt(), 0xFF422006.toInt(), 0xFFFEF08A.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_VAN, UniversalIconCategory.VEHICLES, "ভ্যান", TechIconMotion.ROCKET_GLIDE,
            listOf("ভ্যান", "ভ্যানগাড়ি", "ভ্যানগাড়ি", "মালবাহী ভ্যান", "delivery van", "van"),
            0xFF0F766E.toInt(), 0xFF042F2E.toInt(), 0xFF5EEAD4.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_TRACTOR, UniversalIconCategory.VEHICLES, "ট্রাক্টর", TechIconMotion.SPIN_GEAR,
            listOf("ট্রাক্টর", "হাল চাষ", "কৃষি যন্ত্র", "tractor"),
            0xFF15803D.toInt(), 0xFF052E16.toInt(), 0xFFBEF264.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.VEH_SCOOTER, UniversalIconCategory.VEHICLES, "স্কুটার", TechIconMotion.ROCKET_GLIDE,
            listOf("স্কুটার", "স্কুটি", "scooter", "scooty", "vespa"),
            0xFF9333EA.toInt(), 0xFF3B0764.toInt(), 0xFFD8B4FE.toInt()
        ),

        // ==================== 3. SOCIAL MEDIA & APPS (সোশ্যাল মিডিয়া) ====================
        UniversalIconSpec(
            UniversalIconId.SOC_FACEBOOK, UniversalIconCategory.SOCIAL_MEDIA, "FB", TechIconMotion.BOUNCE_POP,
            listOf("ফেসবুক", "ফেইসবুক", "ফেসবুক পেজ", "ফেসবুক গ্রুপ", "facebook", "fb page", "fb"),
            0xFF1877F2.toInt(), 0xFF0C3B87.toInt(), 0xFF93C5FD.toInt(), 0xFFDBEAFE.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_YOUTUBE, UniversalIconCategory.SOCIAL_MEDIA, "YT", TechIconMotion.BOUNCE_POP,
            listOf("ইউটিউব", "ইউটিউব চ্যানেল", "youtube", "yt", "shorts", "ইউটিউব শর্টস"),
            0xFFFF0000.toInt(), 0xFF7F1D1D.toInt(), 0xFFFCA5A5.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_TIKTOK, UniversalIconCategory.SOCIAL_MEDIA, "TT", TechIconMotion.WAVE_BEAT,
            listOf("টিকটক", "টিক টক", "tiktok", "tik tok"),
            0xFF0F172A.toInt(), 0xFF020617.toInt(), 0xFFFE2C55.toInt(), 0xFF25F4EE.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_INSTAGRAM, UniversalIconCategory.SOCIAL_MEDIA, "IG", TechIconMotion.FLIP_3D,
            listOf("ইনস্টাগ্রাম", "ইন্সটাগ্রাম", "ইনস্টা", "instagram", "insta", "ig", "reels", "রিলস"),
            0xFFE1306C.toInt(), 0xFF581C87.toInt(), 0xFFF9A8D4.toInt(), 0xFFFED7AA.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_WHATSAPP, UniversalIconCategory.SOCIAL_MEDIA, "WA", TechIconMotion.BOUNCE_POP,
            listOf("হোয়াটসঅ্যাপ", "হোয়াটসঅ্যাপ", "ওয়াটসঅ্যাপ", "ওয়াটসঅ্যাপ", "whatsapp", "wa"),
            0xFF25D366.toInt(), 0xFF065F46.toInt(), 0xFF86EFAC.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_MESSENGER, UniversalIconCategory.SOCIAL_MEDIA, "MSG", TechIconMotion.BOUNCE_POP,
            listOf("মেসেঞ্জার", "ম্যাসেঞ্জার", "messenger", "facebook messenger"),
            0xFF00B2FF.toInt(), 0xFF0048C4.toInt(), 0xFF7DD3FC.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_TELEGRAM, UniversalIconCategory.SOCIAL_MEDIA, "TG", TechIconMotion.ROCKET_GLIDE,
            listOf("টেলিগ্রাম", "telegram", "tg"),
            0xFF26A5E4.toInt(), 0xFF0C4A6E.toInt(), 0xFFBAE6FD.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_IMO, UniversalIconCategory.SOCIAL_MEDIA, "IMO", TechIconMotion.WAVE_BEAT,
            listOf("ইমো", "imo"),
            0xFF00AEEF.toInt(), 0xFF0369A1.toInt(), 0xFF7DD3FC.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_TWITTER_X, UniversalIconCategory.SOCIAL_MEDIA, "X", TechIconMotion.FLIP_3D,
            listOf("টুইটার", "twitter", "tweet", "এক্স", "x.com"),
            0xFF1E293B.toInt(), 0xFF020617.toInt(), 0xFFE2E8F0.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_LINKEDIN, UniversalIconCategory.SOCIAL_MEDIA, "IN", TechIconMotion.SHIELD_GLOW,
            listOf("লিংকডইন", "লিঙ্কডইন", "linkedin"),
            0xFF0A66C2.toInt(), 0xFF003066.toInt(), 0xFF93C5FD.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_SNAPCHAT, UniversalIconCategory.SOCIAL_MEDIA, "SNAP", TechIconMotion.BOUNCE_POP,
            listOf("স্ন্যাপচ্যাট", "snapchat", "snap"),
            0xFFEAB308.toInt(), 0xFF854D0E.toInt(), 0xFFFEF08A.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_PINTEREST, UniversalIconCategory.SOCIAL_MEDIA, "PIN", TechIconMotion.FLOAT_PULSE,
            listOf("পিন্টারেস্ট", "pinterest"),
            0xFFE60023.toInt(), 0xFF7F1D1D.toInt(), 0xFFFCA5A5.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_GOOGLE, UniversalIconCategory.SOCIAL_MEDIA, "GOOG", TechIconMotion.SPIN_GEAR,
            listOf("গুগল", "ক্রোম", "সার্চ করুন", "google", "chrome", "google search"),
            0xFF1D4ED8.toInt(), 0xFF065F46.toInt(), 0xFFFACC15.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_PLAYSTORE, UniversalIconCategory.SOCIAL_MEDIA, "PLAY", TechIconMotion.BOUNCE_POP,
            listOf("প্লে স্টোর", "প্লেস্টোর", "গুগল প্লে", "অ্যাপ স্টোর", "play store", "google play", "app store"),
            0xFF059669.toInt(), 0xFF1E3A8A.toInt(), 0xFF34D399.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_GMAIL, UniversalIconCategory.SOCIAL_MEDIA, "MAIL", TechIconMotion.FLOAT_PULSE,
            listOf("জিমেইল", "ইমেইল", "ই-মেইল", "মেইল", "gmail", "email", "mail"),
            0xFFEA4335.toInt(), 0xFF7F1D1D.toInt(), 0xFFFCA5A5.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_LIVE_STREAM, UniversalIconCategory.SOCIAL_MEDIA, "LIVE", TechIconMotion.ALERT_SHAKE,
            listOf("লাইভ", "সরাসরি", "লাইভ স্ট্রিম", "ফেসবুক লাইভ", "ইউটিউব লাইভ", "live stream", "go live", "streaming"),
            0xFFDC2626.toInt(), 0xFF450A0A.toInt(), 0xFFFCA5A5.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_VERIFIED, UniversalIconCategory.SOCIAL_MEDIA, "BLUE", TechIconMotion.SHIELD_GLOW,
            listOf("ব্লু ব্যাজ", "ব্লু টিক", "ভেরিফাইড পেজ", "ভেরিফায়েড", "blue badge", "verified badge", "blue tick"),
            0xFF0EA5E9.toInt(), 0xFF0C4A6E.toInt(), 0xFFBAE6FD.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.SOC_HASHTAG, UniversalIconCategory.SOCIAL_MEDIA, "TAG", TechIconMotion.WAVE_BEAT,
            listOf("হ্যাশট্যাগ", "ট্যাগ", "hashtag", "সোশ্যাল মিডিয়া", "সোশ্যাল মিডিয়া", "social media"),
            0xFF7C3AED.toInt(), 0xFF2E1065.toInt(), 0xFFE879F9.toInt(), 0xFFFFFFFF.toInt()
        ),

        // ==================== 4. MOBILE BANKING, MFS & BANKS (মোবাইল ব্যাংকিং) ====================
        UniversalIconSpec(
            UniversalIconId.MFS_BKASH, UniversalIconCategory.MOBILE_BANKING, "bKash", TechIconMotion.BOUNCE_POP,
            listOf("বিকাশ", "বিকাশে", "বিকাশ অ্যাপ", "bkash", "b-kash"),
            0xFFE2136E.toInt(), 0xFF880842.toInt(), 0xFFF9A8D4.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_NAGAD, UniversalIconCategory.MOBILE_BANKING, "Nagad", TechIconMotion.BOUNCE_POP,
            listOf("নগদ", "নগদে", "নগদ অ্যাপ", "nagad"),
            0xFFF6921E.toInt(), 0xFF9A3412.toInt(), 0xFFFDE047.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_ROCKET, UniversalIconCategory.MOBILE_BANKING, "Rocket", TechIconMotion.ROCKET_GLIDE,
            listOf("রকেট", "রকেটে", "রকেট অ্যাপ", "রকেট একাউন্ট", "ডাচ বাংলা রকেট", "rocket mfs", "dbbl rocket", "rocket"),
            0xFF8C3494.toInt(), 0xFF3B0E42.toInt(), 0xFFE879F9.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_UPAY, UniversalIconCategory.MOBILE_BANKING, "Upay", TechIconMotion.BOUNCE_POP,
            listOf("উপায়", "উপায়", "উপায় অ্যাপ", "upay"),
            0xFF0055A5.toInt(), 0xFF0B2E59.toInt(), 0xFFFACC15.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_MCASH, UniversalIconCategory.MOBILE_BANKING, "mCash", TechIconMotion.FLOAT_PULSE,
            listOf("এমক্যাশ", "এম-ক্যাশ", "mcash"),
            0xFF00843D.toInt(), 0xFF052E16.toInt(), 0xFF86EFAC.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_TAP, UniversalIconCategory.MOBILE_BANKING, "Tap", TechIconMotion.BOUNCE_POP,
            listOf("ট্যাপ অ্যাপ", "ট্যাপ ওয়ালেট", "tap app", "tap wallet", "ট্যাপ"),
            0xFF16A34A.toInt(), 0xFF14532D.toInt(), 0xFF86EFAC.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_MYCASH, UniversalIconCategory.MOBILE_BANKING, "MyCash", TechIconMotion.FLOAT_PULSE,
            listOf("মাইক্যাশ", "মাই ক্যাশ", "mycash"),
            0xFF0284C7.toInt(), 0xFF0C4A6E.toInt(), 0xFF7DD3FC.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_OKWALLET, UniversalIconCategory.MOBILE_BANKING, "OK", TechIconMotion.BOUNCE_POP,
            listOf("ওকে ওয়ালেট", "ওকে ওয়ালেট", "ok wallet", "okwallet"),
            0xFFDC2626.toInt(), 0xFF7F1D1D.toInt(), 0xFFFCA5A5.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_SURECASH, UniversalIconCategory.MOBILE_BANKING, "Sure", TechIconMotion.FLOAT_PULSE,
            listOf("শিওরক্যাশ", "শিওর ক্যাশ", "surecash"),
            0xFFEA580C.toInt(), 0xFF7C2D12.toInt(), 0xFFFDBA74.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_TELECASH, UniversalIconCategory.MOBILE_BANKING, "Tele", TechIconMotion.FLOAT_PULSE,
            listOf("টেলিক্যাশ", "টেলি ক্যাশ", "telecash"),
            0xFF2563EB.toInt(), 0xFF1E3A8A.toInt(), 0xFF93C5FD.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_ISLAMIC_WALLET, UniversalIconCategory.MOBILE_BANKING, "IW", TechIconMotion.SHIELD_GLOW,
            listOf("ইসলামিক ওয়ালেট", "ইসলামিক ওয়ালেট", "islamic wallet", "আল আরাফাহ ওয়ালেট"),
            0xFF047857.toInt(), 0xFF064E3B.toInt(), 0xFFFDE047.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_RUPALI_CASH, UniversalIconCategory.MOBILE_BANKING, "RC", TechIconMotion.FLOAT_PULSE,
            listOf("রূপালী ক্যাশ", "রুপালী ক্যাশ", "rupali cash"),
            0xFF1D4ED8.toInt(), 0xFF1E3A8A.toInt(), 0xFFFDE047.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_CELLFIN, UniversalIconCategory.MOBILE_BANKING, "CF", TechIconMotion.SHIELD_GLOW,
            listOf("সেলফিন", "cellfin", "ইসলামী ব্যাংক অ্যাপ"),
            0xFF007A33.toInt(), 0xFF052E16.toInt(), 0xFFFACC15.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_CITYTOUCH, UniversalIconCategory.MOBILE_BANKING, "CT", TechIconMotion.FLOAT_PULSE,
            listOf("সিটিটাচ", "citytouch", "সিটি ব্যাংক অ্যাপ"),
            0xFFDC2626.toInt(), 0xFF0F172A.toInt(), 0xFFFCA5A5.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_NEXUSPAY, UniversalIconCategory.MOBILE_BANKING, "NP", TechIconMotion.FLOAT_PULSE,
            listOf("নেক্সাসপে", "নেক্সাস পে", "nexuspay", "nexus pay"),
            0xFF005A32.toInt(), 0xFF022C22.toInt(), 0xFF34D399.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_BANGLA_QR, UniversalIconCategory.MOBILE_BANKING, "BQR", TechIconMotion.ROTATE_SCAN,
            listOf("বাংলা কিউআর", "bangla qr", "banglaqr"),
            0xFF006A4E.toInt(), 0xFF7F1D1D.toInt(), 0xFFFDE047.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.MFS_EKPAY, UniversalIconCategory.MOBILE_BANKING, "EP", TechIconMotion.SHIELD_GLOW,
            listOf("একপে", "ekpay", "এ-চালান", "ই-চালান", "echallan", "a-challan", "সরকারি ফি"),
            0xFF006A4E.toInt(), 0xFF064E3B.toInt(), 0xFFFDE047.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.FIN_BANK_BLDG, UniversalIconCategory.MOBILE_BANKING, "BANK", TechIconMotion.SHIELD_GLOW,
            listOf("ব্যাংক", "ব্যাংকিং", "সোনালী ব্যাংক", "ইসলামী ব্যাংক", "ডাচ বাংলা", "ব্র্যাক ব্যাংক", "জনতা ব্যাংক", "অগ্রণী ব্যাংক", "পূবালী ব্যাংক", "সিটি ব্যাংক", "রূপালী ব্যাংক", "ন্যাশনাল ব্যাংক", "ট্রাস্ট ব্যাংক", "bank", "sonali", "dbbl", "brac bank"),
            0xFF1E3A8A.toInt(), 0xFF0B1F4B.toInt(), 0xFFFACC15.toInt(), 0xFFFDE68A.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.FIN_ATM_CARD, UniversalIconCategory.MOBILE_BANKING, "CARD", TechIconMotion.FLIP_3D,
            listOf("এটিএম", "এটিএম কার্ড", "ডেবিট কার্ড", "ক্রেডিট কার্ড", "ভিসা কার্ড", "মাস্টারকার্ড", "ব্যাংক কার্ড", "atm", "debit card", "credit card", "visa", "mastercard"),
            0xFF0284C7.toInt(), 0xFF0F172A.toInt(), 0xFF38BDF8.toInt(), 0xFFBAE6FD.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.FIN_TAKA_CASH, UniversalIconCategory.MOBILE_BANKING, "৳", TechIconMotion.BOUNCE_POP,
            listOf("টাকা", "পয়সা", "পয়সা", "নোট", "অর্থ", "বেতন", "ঋণ", "লোন", "চাঁদা", "জরিমানা", "ফি", "দাম", "৳", "taka", "bdt", "cash", "salary", "loan", "money"),
            0xFF047857.toInt(), 0xFF052E16.toInt(), 0xFF4ADE80.toInt(), 0xFFBBF7D0.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.FIN_CASH_OUT, UniversalIconCategory.MOBILE_BANKING, "OUT", TechIconMotion.ROCKET_GLIDE,
            listOf("ক্যাশ আউট", "ক্যাশআউট", "উত্তোলন", "টাকা তোলা", "cash out", "cashout", "withdraw", "এজেন্ট"),
            0xFFD97706.toInt(), 0xFF451A03.toInt(), 0xFFFDE047.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.FIN_RECHARGE, UniversalIconCategory.MOBILE_BANKING, "TOP", TechIconMotion.WAVE_BEAT,
            listOf("রিচার্জ", "মোবাইল রিচার্জ", "ফ্লেক্সিলোড", "টপআপ", "recharge", "flexiload", "top up", "topup"),
            0xFF7C3AED.toInt(), 0xFF2E1065.toInt(), 0xFFC4B5FD.toInt(), 0xFFFFFFFF.toInt()
        ),

        // ==================== 5. PEOPLE, ROLES, EMOTIONS & ACTIONS (মানুষ) ====================
        UniversalIconSpec(
            UniversalIconId.PPL_PERSON, UniversalIconCategory.PEOPLE_ROLES, "মানুষ", TechIconMotion.FLOAT_PULSE,
            listOf("মানুষ", "ব্যক্তি", "নাগরিক", "জনগণ", "কেউ", "person", "human", "citizen", "people", "profile", "প্রোফাইল"),
            0xFF4F46E5.toInt(), 0xFF1E1B4B.toInt(), 0xFFA5B4FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_MAN, UniversalIconCategory.PEOPLE_ROLES, "পুরুষ", TechIconMotion.FLOAT_PULSE,
            listOf("পুরুষ", "ছেলে", "যুবক", "ভাই", "স্বামী", "বাবা", "পিতা", "man", "men", "male", "boy", "father"),
            0xFF0284C7.toInt(), 0xFF0C4A6E.toInt(), 0xFF7DD3FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_WOMAN, UniversalIconCategory.PEOPLE_ROLES, "নারী", TechIconMotion.FLOAT_PULSE,
            listOf("নারী", "মহিলা", "মেয়ে", "মেয়ে", "মা", "মাতা", "স্ত্রী", "বোন", "গৃহিণী", "woman", "women", "female", "girl", "mother"),
            0xFFDB2777.toInt(), 0xFF500724.toInt(), 0xFFF9A8D4.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_CHILD, UniversalIconCategory.PEOPLE_ROLES, "শিশু", TechIconMotion.BOUNCE_POP,
            listOf("শিশু", "বাচ্চা", "নবজাতক", "ছেলেমেয়ে", "কিশোর", "child", "baby", "kid", "children"),
            0xFFEA580C.toInt(), 0xFF431407.toInt(), 0xFFFDBA74.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_ELDER, UniversalIconCategory.PEOPLE_ROLES, "প্রবীণ", TechIconMotion.FLOAT_PULSE,
            listOf("বৃদ্ধ", "প্রবীণ", "বয়স্ক", "বয়স্ক", "দাদা", "নানা", "দাদি", "নানি", "মুরব্বি", "elder", "senior", "old man", "pension", "পেনশন"),
            0xFF64748B.toInt(), 0xFF0F172A.toInt(), 0xFFE2E8F0.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_FAMILY, UniversalIconCategory.PEOPLE_ROLES, "পরিবার", TechIconMotion.FLOAT_PULSE,
            listOf("পরিবার", "সংসার", "আত্মীয়", "স্বজন", "সন্তান", "দম্পতি", "family", "parents", "household"),
            0xFF059669.toInt(), 0xFF064E3B.toInt(), 0xFF6EE7B7.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_CROWD, UniversalIconCategory.PEOPLE_ROLES, "জনতা", TechIconMotion.WAVE_BEAT,
            listOf("জনতা", "ভিড়", "ভিড়", "মানুষজন", "সমাবেশ", "টিম", "দল", "গ্রুপ", "সমাজ", "crowd", "public", "team", "group", "community"),
            0xFF6D28D9.toInt(), 0xFF1E1B4B.toInt(), 0xFFC4B5FD.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_DOCTOR, UniversalIconCategory.PEOPLE_ROLES, "ডাক্তার", TechIconMotion.SHIELD_GLOW,
            listOf("ডাক্তার", "চিকিৎসক", "চিকিৎসা", "স্বাস্থ্য", "রোগী", "ওষুধ", "ঔষধ", "doctor", "physician", "medicine", "health"),
            0xFF0284C7.toInt(), 0xFF082F49.toInt(), 0xFF38BDF8.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_NURSE, UniversalIconCategory.PEOPLE_ROLES, "নার্স", TechIconMotion.FLOAT_PULSE,
            listOf("নার্স", "সেবিকা", "স্বাস্থ্যকর্মী", "টিকা", "nurse", "vaccine", "caregiver"),
            0xFFEC4899.toInt(), 0xFF500724.toInt(), 0xFFFBCFE8.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_TEACHER, UniversalIconCategory.PEOPLE_ROLES, "শিক্ষক", TechIconMotion.FLOAT_PULSE,
            listOf("শিক্ষক", "শিক্ষিকা", "স্যার", "ম্যাডাম", "অধ্যাপক", "ক্লাস", "পড়ানো", "teacher", "professor", "tutor"),
            0xFF0F766E.toInt(), 0xFF042F2E.toInt(), 0xFF5EEAD4.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_STUDENT, UniversalIconCategory.PEOPLE_ROLES, "শিক্ষার্থী", TechIconMotion.BOUNCE_POP,
            listOf("ছাত্র", "ছাত্রী", "শিক্ষার্থী", "পড়াশোনা", "পড়াশোনা", "পরীক্ষা", "কলেজ", "বিশ্ববিদ্যালয়", "বিশ্ববিদ্যালয়", "ভার্সিটি", "বৃত্তি", "student", "exam", "university", "graduate"),
            0xFF2563EB.toInt(), 0xFF0F172A.toInt(), 0xFF93C5FD.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_POLICE, UniversalIconCategory.PEOPLE_ROLES, "পুলিশ", TechIconMotion.SHIELD_GLOW,
            listOf("পুলিশ", "থানা", "আইনশৃঙ্খলা", "র‍্যাব", "র‌্যাব", "জিডি", "মামলা", "গ্রেপ্তার", "সেনাবাহিনী", "আর্মি", "police", "army", "officer", "gd"),
            0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), 0xFF60A5FA.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_LAWYER_JUDGE, UniversalIconCategory.PEOPLE_ROLES, "আইন", TechIconMotion.SHIELD_GLOW,
            listOf("আইনজীবী", "উকিল", "বিচারক", "বিচার", "আদালত", "কোর্ট", "ম্যাজিস্ট্রেট", "আইন", "রায়", "lawyer", "judge", "court", "law", "justice"),
            0xFF78350F.toInt(), 0xFF1C1917.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_FARMER, UniversalIconCategory.PEOPLE_ROLES, "কৃষক", TechIconMotion.FLOAT_PULSE,
            listOf("কৃষক", "কৃষি", "চাষী", "চাষি", "ফসল", "ধান", "খেত", "ক্ষেত", "জমি", "বাগান", "farmer", "agriculture", "crop", "harvest"),
            0xFF15803D.toInt(), 0xFF052E16.toInt(), 0xFF86EFAC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_WORKER, UniversalIconCategory.PEOPLE_ROLES, "শ্রমিক", TechIconMotion.SPIN_GEAR,
            listOf("শ্রমিক", "মজুর", "গার্মেন্টস", "কর্মী", "কারিগর", "নির্মাণ", "মিস্ত্রি", "রাজমিস্ত্রি", "worker", "labor", "factory", "construction"),
            0xFFD97706.toInt(), 0xFF451A03.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_ENGINEER, UniversalIconCategory.PEOPLE_ROLES, "ইঞ্জিনিয়ার", TechIconMotion.SPIN_GEAR,
            listOf("ইঞ্জিনিয়ার", "ইঞ্জিনিয়ার", "প্রকৌশলী", "মেকানিক", "টেকনিশিয়ান", "engineer", "technician", "mechanic"),
            0xFF0284C7.toInt(), 0xFF0C4A6E.toInt(), 0xFF7DD3FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_BUSINESS, UniversalIconCategory.PEOPLE_ROLES, "ব্যবসায়ী", TechIconMotion.FLOAT_PULSE,
            listOf("ব্যবসায়ী", "ব্যবসায়ী", "ব্যবসা", "উদ্যোক্তা", "মালিক", "দোকানদার", "চাকরি", "অফিস", "কর্মচারী", "businessman", "entrepreneur", "office", "job", "boss"),
            0xFF334155.toInt(), 0xFF0F172A.toInt(), 0xFFFBBF24.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_JOURNALIST, UniversalIconCategory.PEOPLE_ROLES, "সংবাদ", TechIconMotion.WAVE_BEAT,
            listOf("সাংবাদিক", "সংবাদকর্মী", "সংবাদ", "খবর", "মিডিয়া", "মিডিয়া", "পত্রিকা", "টিভি নিউজ", "রিপোর্টার", "journalist", "reporter", "news", "press"),
            0xFFBE123C.toInt(), 0xFF4C0519.toInt(), 0xFFFDA4AF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_DRIVER, UniversalIconCategory.PEOPLE_ROLES, "চালক", TechIconMotion.SPIN_GEAR,
            listOf("ড্রাইভার", "চালক", "হেলপার", "ড্রাইভিং", "driver", "chauffeur", "driving"),
            0xFF0369A1.toInt(), 0xFF0F172A.toInt(), 0xFF38BDF8.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_EXPAT, UniversalIconCategory.PEOPLE_ROLES, "প্রবাসী", TechIconMotion.ROCKET_GLIDE,
            listOf("প্রবাসী", "বিদেশ", "সৌদি", "দুবাই", "মালয়েশিয়া", "ভিসা", "পর্যটক", "ভ্রমণ", "সফর", "expat", "traveler", "abroad", "tourist", "visa"),
            0xFF0D9488.toInt(), 0xFF042F2E.toInt(), 0xFF5EEAD4.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.PPL_IMAM, UniversalIconCategory.PEOPLE_ROLES, "আলেম", TechIconMotion.FLOAT_PULSE,
            listOf("ইমাম", "আলেম", "হুজুর", "মুফতি", "মাওলানা", "হাফেজ", "ওয়াজ", "ওয়াজ", "দোয়া", "দোয়া", "imam", "scholar", "mufti"),
            0xFF047857.toInt(), 0xFF052E16.toInt(), 0xFFA7F3D0.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.EMO_HAPPY, UniversalIconCategory.PEOPLE_ROLES, "খুশি", TechIconMotion.BOUNCE_POP,
            listOf("খুশি", "আনন্দ", "হাসি", "মজা", "দারুণ", "অভিনন্দন", "সফল", "happy", "smile", "joy", "laugh", "congrats"),
            0xFFEAB308.toInt(), 0xFF713F12.toInt(), 0xFFFEF08A.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.EMO_SAD, UniversalIconCategory.PEOPLE_ROLES, "দুঃখ", TechIconMotion.FLOAT_PULSE,
            listOf("দুঃখ", "কান্না", "কষ্ট", "মৃত্যু", "শোক", "হতাশা", "খারাপ", "sad", "cry", "grief", "unhappy", "pain"),
            0xFF475569.toInt(), 0xFF0F172A.toInt(), 0xFF93C5FD.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.EMO_ANGRY, UniversalIconCategory.PEOPLE_ROLES, "রাগ", TechIconMotion.ALERT_SHAKE,
            listOf("রাগ", "ক্ষোভ", "বিরক্ত", "ঝগড়া", "ঝগড়া", "প্রতিবাদ", "angry", "mad", "furious", "protest"),
            0xFFDC2626.toInt(), 0xFF450A0A.toInt(), 0xFFFCA5A5.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.EMO_THINKING, UniversalIconCategory.PEOPLE_ROLES, "চিন্তা", TechIconMotion.FLOAT_PULSE,
            listOf("চিন্তা", "ভাবুন", "ভাবনা", "মনে করুন", "সিদ্ধান্ত", "সন্দেহ", "কনফিউজড", "thinking", "wonder", "doubt", "consider"),
            0xFF7C3AED.toInt(), 0xFF2E1065.toInt(), 0xFFD8B4FE.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ACT_HANDSHAKE, UniversalIconCategory.PEOPLE_ROLES, "চুক্তি", TechIconMotion.BOUNCE_POP,
            listOf("চুক্তি", "সমঝোতা", "বন্ধুত্ব", "সহযোগিতা", "হ্যান্ডশেক", "একসাথে", "সাহায্য", "handshake", "deal", "agreement", "partner", "help"),
            0xFF059669.toInt(), 0xFF064E3B.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ACT_WALK_RUN, UniversalIconCategory.PEOPLE_ROLES, "হাঁটা", TechIconMotion.ROCKET_GLIDE,
            listOf("হাঁটা", "দৌড়", "দৌড়", "ব্যায়াম", "ব্যায়াম", "খেলা", "খেলোয়াড়", "ফুটবল", "ক্রিকেট", "walk", "run", "running", "fitness", "sports", "cricket", "football"),
            0xFF0EA5E9.toInt(), 0xFF0C4A6E.toInt(), 0xFF7DD3FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ACT_CLAP_PRAY, UniversalIconCategory.PEOPLE_ROLES, "সালাম", TechIconMotion.BOUNCE_POP,
            listOf("সালাম", "আসসালামু", "নমস্কার", "ধন্যবাদ", "স্বাগতম", "প্রার্থনা", "মোনাজাত", "অভিবাদন", "হাততালি", "thanks", "thank you", "welcome", "prayer", "clap", "applause"),
            0xFFCA8A04.toInt(), 0xFF422006.toInt(), 0xFFFEF08A.toInt()
        ),

        // ==================== 6. ELECTION, VOTING & SYMBOLS (নির্বাচন) ====================
        UniversalIconSpec(
            UniversalIconId.ELC_BALLOT_BOX, UniversalIconCategory.ELECTION, "ব্যালট", TechIconMotion.BOUNCE_POP,
            listOf("ব্যালট বক্স", "ভোট বাক্স", "ভোটবাক্স", "বাক্স", "ব্যালট", "ballot box", "ballot", "নির্বাচন", "ইলেকশন", "election"),
            0xFF047857.toInt(), 0xFF062C22.toInt(), 0xFF4ADE80.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_BALLOT_PAPER, UniversalIconCategory.ELECTION, "ভোট", TechIconMotion.SHIELD_GLOW,
            listOf("ভোট", "ভোট দিন", "ভোটদান", "ভোটার", "ব্যালট পেপার", "সিল মারুন", "ভোটকেন্দ্র", "ভোটের", "vote", "voting", "voter", "cast vote"),
            0xFF059669.toInt(), 0xFF052E16.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_POLLING_CENTER, UniversalIconCategory.ELECTION, "কেন্দ্র", TechIconMotion.SHIELD_GLOW,
            listOf("ভোটকেন্দ্র", "ভোট কেন্দ্র", "পোলিং বুথ", "বুথ", "নির্বাচন কমিশন", "polling station", "polling booth", "election commission", "ইসি"),
            0xFF0F766E.toInt(), 0xFF042F2E.toInt(), 0xFF5EEAD4.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_INKED_FINGER, UniversalIconCategory.ELECTION, "কালি", TechIconMotion.BOUNCE_POP,
            listOf("আঙুলে কালি", "ভোটের কালি", "ভোটার কালি", "অমোচনীয় কালি", "inked finger", "election ink"),
            0xFF4F46E5.toInt(), 0xFF1E1B4B.toInt(), 0xFFA5B4FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_EVM, UniversalIconCategory.ELECTION, "EVM", TechIconMotion.ROTATE_SCAN,
            listOf("ইভিএম", "evm", "ইলেকট্রনিক ভোটিং"),
            0xFF1D4ED8.toInt(), 0xFF0F172A.toInt(), 0xFF60A5FA.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_BOAT_SYMBOL, UniversalIconCategory.ELECTION, "নৌকা", TechIconMotion.WAVE_BEAT,
            listOf("নৌকা প্রতীক", "নৌকা মার্কা", "নৌকায় ভোট", "আওয়ামী লীগ", "আওয়ামী লীগ", "awami league", "boat symbol"),
            0xFF006A4E.toInt(), 0xFF052E16.toInt(), 0xFFF42A41.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_PADDY_SYMBOL, UniversalIconCategory.ELECTION, "ধান", TechIconMotion.WAVE_BEAT,
            listOf("ধানের শীষ", "ধানের শীষে", "বিএনপি", "bnp", "sheaf of paddy", "paddy symbol"),
            0xFF15803D.toInt(), 0xFF052E16.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_PLOUGH_SYMBOL, UniversalIconCategory.ELECTION, "লাঙ্গল", TechIconMotion.FLOAT_PULSE,
            listOf("লাঙ্গল", "লাঙল", "জাতীয় পার্টি", "জাতীয় পার্টি", "plough", "jatiya party"),
            0xFFCA8A04.toInt(), 0xFF422006.toInt(), 0xFFFEF08A.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_SCALE_SYMBOL, UniversalIconCategory.ELECTION, "পাল্লা", TechIconMotion.WAVE_BEAT,
            listOf("দাঁড়িপাল্লা", "দাঁড়িপাল্লা", "দাঁড়ি পাল্লা", "জামায়াত", "জামায়াত", "ভারসাম্য", "ন্যায়বিচার", "ন্যায়বিচার", "scale symbol", "balance"),
            0xFF047857.toInt(), 0xFF064E3B.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_FAN_SYMBOL, UniversalIconCategory.ELECTION, "পাখা", TechIconMotion.WAVE_BEAT,
            listOf("হাতপাখা", "হাত পাখা", "ইসলামী আন্দোলন", "hand fan", "hatpakha"),
            0xFF0284C7.toInt(), 0xFF0C4A6E.toInt(), 0xFF7DD3FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_MEGAPHONE, UniversalIconCategory.ELECTION, "মাইক", TechIconMotion.ALERT_SHAKE,
            listOf("নির্বাচনী প্রচার", "প্রচারণা", "প্রচার", "মাইকিং", "মাইক প্রতীক", "জনসভা", "ভাষণ", "ঘোষণা", "megaphone", "campaign", "announcement"),
            0xFFEA580C.toInt(), 0xFF431407.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_RALLY, UniversalIconCategory.ELECTION, "মিছিল", TechIconMotion.ROCKET_GLIDE,
            listOf("মিছিল", "র‍্যালি", "র‌্যালি", "শোভাযাত্রা", "গণসংযোগ", "হরতাল", "অবরোধ", "রাজনীতি", "রাজনৈতিক", "rally", "procession", "politics"),
            0xFFDC2626.toInt(), 0xFF450A0A.toInt(), 0xFFFCA5A5.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_POSTER, UniversalIconCategory.ELECTION, "পোস্টার", TechIconMotion.FLOAT_PULSE,
            listOf("পোস্টার", "ব্যানার", "ফেস্টুন", "লিফলেট", "ইশতেহার", "তফসিল", "poster", "banner", "manifesto"),
            0xFF6D28D9.toInt(), 0xFF1E1B4B.toInt(), 0xFFC4B5FD.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_CANDIDATE, UniversalIconCategory.ELECTION, "প্রার্থী", TechIconMotion.SHIELD_GLOW,
            listOf("প্রার্থী", "নেতা", "নেত্রী", "এমপি", "মন্ত্রী", "চেয়ারম্যান", "চেয়ারম্যান", "মেয়র", "মেয়র", "কাউন্সিলর", "সদস্য", "মেম্বার", "মনোনয়ন", "মনোনয়ন", "প্রধানমন্ত্রী", "রাষ্ট্রপতি", "candidate", "leader", "mp", "mayor", "chairman", "nomination"),
            0xFF1D4ED8.toInt(), 0xFF0F172A.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_RESULT_COUNT, UniversalIconCategory.ELECTION, "ফল", TechIconMotion.WAVE_BEAT,
            listOf("ভোট গণনা", "নির্বাচনের ফলাফল", "ফলাফল", "বিজয়ী", "বিজয়ী", "হেরে", "জিতে", "আসন", "ভোটের ফল", "vote count", "election result", "winner"),
            0xFF059669.toInt(), 0xFF052E16.toInt(), 0xFF6EE7B7.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_PARLIAMENT, UniversalIconCategory.ELECTION, "সংসদ", TechIconMotion.SHIELD_GLOW,
            listOf("সংসদ", "জাতীয় সংসদ", "জাতীয় সংসদ", "সরকার", "মন্ত্রণালয়", "মন্ত্রণালয়", "সচিবালয়", "অধিদপ্তর", "parliament", "government", "ministry", "govt"),
            0xFF006A4E.toInt(), 0xFF062C22.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_CONSTITUTION, UniversalIconCategory.ELECTION, "আইন", TechIconMotion.FLOAT_PULSE,
            listOf("সংবিধান", "গণতন্ত্র", "অধিকার", "ভোটাধিকার", "নীতিমালা", "আচরণবিধি", "constitution", "democracy", "rights"),
            0xFF334155.toInt(), 0xFF0F172A.toInt(), 0xFFFBBF24.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_VICTORY, UniversalIconCategory.ELECTION, "জয়", TechIconMotion.BOUNCE_POP,
            listOf("বিজয়", "বিজয়", "জয়", "জয়", "জয়ী", "জয়ী", "জিতবে", "শপথ", "victory", "win", "oath"),
            0xFF16A34A.toInt(), 0xFF052E16.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_ROSE_SYMBOL, UniversalIconCategory.ELECTION, "গোলাপ", TechIconMotion.FLOAT_PULSE,
            listOf("গোলাপ", "গোলাপ ফুল", "ফুল", "শাপলা", "পদ্ম", "রজনীগন্ধা", "rose", "flower", "lotus"),
            0xFFE11D48.toInt(), 0xFF4C0519.toInt(), 0xFFFDA4AF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_CANDLE_SYMBOL, UniversalIconCategory.ELECTION, "বাতি", TechIconMotion.WAVE_BEAT,
            listOf("মোমবাতি", "প্রদীপ", "হারিকেন", "candle", "lamp"),
            0xFFD97706.toInt(), 0xFF451A03.toInt(), 0xFFFEF08A.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_STAR_SYMBOL, UniversalIconCategory.ELECTION, "তারা", TechIconMotion.FLIP_3D,
            listOf("তারা প্রতীক", "তারা মার্কা", "নক্ষত্র", "star symbol", "তারকা"),
            0xFFEAB308.toInt(), 0xFF422006.toInt(), 0xFFFEF08A.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_UMBRELLA_SYMBOL, UniversalIconCategory.ELECTION, "ছাতা", TechIconMotion.FLOAT_PULSE,
            listOf("ছাতা", "ছাতা প্রতীক", "umbrella"),
            0xFF0284C7.toInt(), 0xFF0C4A6E.toInt(), 0xFF7DD3FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_APPLE_SYMBOL, UniversalIconCategory.ELECTION, "আপেল", TechIconMotion.BOUNCE_POP,
            listOf("আপেল", "আপেল প্রতীক", "আম", "কাঁঠাল", "লিচু", "কলা", "ফলমূল", "apple", "mango", "fruit"),
            0xFFDC2626.toInt(), 0xFF450A0A.toInt(), 0xFFFCA5A5.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.ELC_CLOCK_SYMBOL, UniversalIconCategory.ELECTION, "ঘড়ি", TechIconMotion.SPIN_GEAR,
            listOf("দেয়াল ঘড়ি", "দেয়াল ঘড়ি", "ঘড়ি প্রতীক", "ঘড়ি প্রতীক", "ঘড়ি মার্কা", "wall clock symbol"),
            0xFF0F766E.toInt(), 0xFF042F2E.toInt(), 0xFF5EEAD4.toInt()
        ),

        // ==================== 7. DAILY LIFE, DOCS & NEUTRAL EDITORIAL ====================
        UniversalIconSpec(
            UniversalIconId.DAY_CHECK_RIGHT, UniversalIconCategory.DAILY_EDITORIAL, "সঠিক", TechIconMotion.BOUNCE_POP,
            listOf("সঠিক", "ঠিক আছে", "হ্যাঁ", "বৈধ", "অনুমোদিত", "সত্য", "উত্তীর্ণ", "পাস", "নিশ্চিত", "correct", "right", "approved", "yes", "valid"),
            0xFF059669.toInt(), 0xFF052E16.toInt(), 0xFF4ADE80.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_CROSS_WRONG, UniversalIconCategory.DAILY_EDITORIAL, "ভুল", TechIconMotion.ALERT_SHAKE,
            listOf("ভুল", "না", "অবৈধ", "বাতিল", "নিষিদ্ধ", "মিথ্যা", "ব্যর্থ", "ফেল", "করা যাবে না", "wrong", "false", "rejected", "invalid", "no"),
            0xFFDC2626.toInt(), 0xFF450A0A.toInt(), 0xFFFCA5A5.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_WARNING, UniversalIconCategory.DAILY_EDITORIAL, "সতর্ক", TechIconMotion.ALERT_SHAKE,
            listOf("সাবধান", "সতর্ক", "সতর্কতা", "সতর্কীকরণ", "বিপদ", "ঝুঁকি", "দুর্ঘটনা", "warning", "caution", "danger", "alert"),
            0xFFD97706.toInt(), 0xFF451A03.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_INFO, UniversalIconCategory.DAILY_EDITORIAL, "তথ্য", TechIconMotion.FLOAT_PULSE,
            listOf("তথ্য", "জেনে নিন", "জানুন", "নিয়ম", "নিয়ম", "শর্ত", "নির্দেশনা", "বিবরণ", "বিস্তারিত", "নোট", "info", "information", "details", "rules", "guide"),
            0xFF0284C7.toInt(), 0xFF0C4A6E.toInt(), 0xFF7DD3FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_IDEA_BULB, UniversalIconCategory.DAILY_EDITORIAL, "টিপস", TechIconMotion.FLOAT_PULSE,
            listOf("টিপস", "আইডিয়া", "আইডিয়া", "পরামর্শ", "উপায়", "কৌশল", "সমাধান", "গুরুত্বপূর্ণ", "মনে রাখুন", "tips", "idea", "advice", "important"),
            0xFFCA8A04.toInt(), 0xFF422006.toInt(), 0xFFFEF08A.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_QUESTION, UniversalIconCategory.DAILY_EDITORIAL, "প্রশ্ন", TechIconMotion.BOUNCE_POP,
            listOf("কেন", "কীভাবে", "কিভাবে", "কোথায়", "কোথায়", "কখন", "কারা", "প্রশ্ন", "জিজ্ঞাসা", "?", "how", "why", "what", "where", "when", "question"),
            0xFF7C3AED.toInt(), 0xFF2E1065.toInt(), 0xFFC4B5FD.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_CLOCK, UniversalIconCategory.DAILY_EDITORIAL, "সময়", TechIconMotion.SPIN_GEAR,
            listOf("সময়", "সময়", "ঘণ্টা", "ঘন্টা", "মিনিট", "দেরি", "দ্রুত", "তাড়াতাড়ি", "সকাল", "দুপুর", "বিকাল", "রাত", "সময়সীমা", "ঘড়ি", "ঘড়ি", "time", "clock", "hour", "minute", "deadline"),
            0xFF0891B2.toInt(), 0xFF083344.toInt(), 0xFF67E8F9.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_CALENDAR, UniversalIconCategory.DAILY_EDITORIAL, "তারিখ", TechIconMotion.FLOAT_PULSE,
            listOf("তারিখ", "দিন", "মাস", "বছর", "সপ্তাহ", "ক্যালেন্ডার", "ছুটি", "আগামীকাল", "আজ", "date", "calendar", "month", "year", "schedule"),
            0xFF2563EB.toInt(), 0xFF0F172A.toInt(), 0xFF93C5FD.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_HOME, UniversalIconCategory.DAILY_EDITORIAL, "বাড়ি", TechIconMotion.FLOAT_PULSE,
            listOf("বাড়ি", "বাড়ি", "বাসা", "ঘর", "ফ্ল্যাট", "ভাড়া", "ভাড়া", "জমি", "আবাসন", "গ্রাম", "শহর", "home", "house", "village", "rent"),
            0xFF0F766E.toInt(), 0xFF042F2E.toInt(), 0xFF5EEAD4.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_SHOP_MARKET, UniversalIconCategory.DAILY_EDITORIAL, "দোকান", TechIconMotion.BOUNCE_POP,
            listOf("দোকান", "বাজার", "মার্কেট", "শপ", "কেনাকাটা", "পণ্য", "বিক্রি", "ক্রয়", "ক্রয়", "মূল্যতালিকা", "shop", "store", "market", "shopping", "buy", "sell"),
            0xFFEA580C.toInt(), 0xFF431407.toInt(), 0xFFFDBA74.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_FOOD, UniversalIconCategory.DAILY_EDITORIAL, "খাবার", TechIconMotion.BOUNCE_POP,
            listOf("খাবার", "খাদ্য", "ভাত", "চাল", "ডাল", "তেল", "চিনি", "মাংস", "বিরিয়ানি", "রেস্টুরেন্ট", "হোটেল", "চা", "কফি", "নাস্তা", "food", "rice", "meal", "restaurant", "tea", "coffee"),
            0xFFD97706.toInt(), 0xFF451A03.toInt(), 0xFFFCD34D.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_WATER, UniversalIconCategory.DAILY_EDITORIAL, "পানি", TechIconMotion.WAVE_BEAT,
            listOf("পানি", "জল", "বিশুদ্ধ পানি", "বন্যা", "নদী", "নলকূপ", "টিউবওয়েল", "water", "flood", "drink"),
            0xFF0284C7.toInt(), 0xFF082F49.toInt(), 0xFF7DD3FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_FIRE, UniversalIconCategory.DAILY_EDITORIAL, "আগুন", TechIconMotion.ALERT_SHAKE,
            listOf("আগুন", "অগ্নিকাণ্ড", "অগ্নিকান্ড", "বিস্ফোরণ", "ধোঁয়া", "গ্যাস সিলিন্ডার", "সিলিন্ডার", "fire", "flame", "gas leak"),
            0xFFDC2626.toInt(), 0xFF450A0A.toInt(), 0xFFFBBF24.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_HOSPITAL, UniversalIconCategory.DAILY_EDITORIAL, "হাসপাতাল", TechIconMotion.SHIELD_GLOW,
            listOf("হাসপাতাল", "ক্লিনিক", "মেডিকেল", "জরুরি বিভাগ", "রক্ত", "অপারেশন", "hospital", "clinic", "medical", "emergency"),
            0xFFDC2626.toInt(), 0xFF0F172A.toInt(), 0xFFFFFFFF.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_SCHOOL_BOOK, UniversalIconCategory.DAILY_EDITORIAL, "শিক্ষা", TechIconMotion.FLOAT_PULSE,
            listOf("স্কুল", "বিদ্যালয়", "বিদ্যালয়", "মাদ্রাসা", "বই", "পাঠ্যবই", "শিক্ষা", "পড়া", "পড়া", "ক্লাস", "school", "book", "education", "study", "library"),
            0xFF1D4ED8.toInt(), 0xFF0F172A.toInt(), 0xFF93C5FD.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_NID_CARD, UniversalIconCategory.DAILY_EDITORIAL, "NID", TechIconMotion.FLIP_3D,
            listOf("এনআইডি", "ভোটার আইডি", "জাতীয় পরিচয়পত্র", "জাতীয় পরিচয়পত্র", "আইডি কার্ড", "স্মার্ট কার্ড", "nid", "national id", "voter id", "id card"),
            0xFF047857.toInt(), 0xFF062C22.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_PASSPORT, UniversalIconCategory.DAILY_EDITORIAL, "PASS", TechIconMotion.FLIP_3D,
            listOf("পাসপোর্ট", "ই-পাসপোর্ট", "এমআরপি", "passport", "e-passport", "epassport"),
            0xFF00553E.toInt(), 0xFF052E16.toInt(), 0xFFFACC15.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_DRIVING_LICENSE, UniversalIconCategory.DAILY_EDITORIAL, "DL", TechIconMotion.FLIP_3D,
            listOf("ড্রাইভিং লাইসেন্স", "লাইসেন্স", "বিআরটিএ", "লার্নার", "রেজিস্ট্রেশন", "ফিটনেস", "ট্যাক্স টোকেন", "driving license", "license", "brta"),
            0xFF0284C7.toInt(), 0xFF0C1F38.toInt(), 0xFF7DD3FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_BIRTH_CERT, UniversalIconCategory.DAILY_EDITORIAL, "জন্ম", TechIconMotion.FLOAT_PULSE,
            listOf("জন্ম নিবন্ধন", "জন্ম সনদ", "মৃত্যু নিবন্ধন", "সনদ", "সার্টিফিকেট", "কাগজপত্র", "আবেদনপত্র", "ফর্ম", "birth certificate", "certificate", "application"),
            0xFF0F766E.toInt(), 0xFF042F2E.toInt(), 0xFF99F6E4.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_SIM_CARD, UniversalIconCategory.DAILY_EDITORIAL, "SIM", TechIconMotion.FLIP_3D,
            listOf("সিম", "সিম কার্ড", "গ্রামীণফোন", "রবি", "বাংলালিংক", "টেলিটক", "এয়ারটেল", "নম্বর", "মোবাইল নম্বর", "sim", "gp", "robi", "banglalink", "teletalk", "airtel"),
            0xFF2563EB.toInt(), 0xFF0F172A.toInt(), 0xFF38BDF8.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_ELECTRICITY, UniversalIconCategory.DAILY_EDITORIAL, "বিদ্যুৎ", TechIconMotion.WAVE_BEAT,
            listOf("বিদ্যুৎ", "কারেন্ট", "লোডশেডিং", "পল্লী বিদ্যুৎ", "ডেসকো", "ডিপিডিসি", "মিটার", "বিদ্যুৎ বিল", "electricity", "power cut", "meter", "voltage"),
            0xFFEAB308.toInt(), 0xFF422006.toInt(), 0xFFFEF08A.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_WEATHER_RAIN, UniversalIconCategory.DAILY_EDITORIAL, "বৃষ্টি", TechIconMotion.WAVE_BEAT,
            listOf("বৃষ্টি", "ঝড়", "ঝড়", "ঘূর্ণিঝড়", "ঘূর্ণিঝড়", "কালবৈশাখী", "রোদ", "মেঘ", "কুয়াশা", "শীত", "গ্রীষ্ম", "আবহাওয়া", "আবহাওয়া", "rain", "storm", "cyclone", "weather"),
            0xFF0369A1.toInt(), 0xFF0F172A.toInt(), 0xFF7DD3FC.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_MOSQUE, UniversalIconCategory.DAILY_EDITORIAL, "মসজিদ", TechIconMotion.SHIELD_GLOW,
            listOf("মসজিদ", "নামাজ", "ইসলাম", "কুরআন", "রোজার", "রোজা", "রমজান", "ইফতার", "সেহরি", "ঈদ", "হজ", "হজ্জ", "যাকাত", "আল্লাহ", "mosque", "namaz", "islam", "ramadan", "eid", "hajj", "zakat"),
            0xFF047857.toInt(), 0xFF052E16.toInt(), 0xFFFDE047.toInt()
        ),
        UniversalIconSpec(
            UniversalIconId.DAY_TROPHY, UniversalIconCategory.DAILY_EDITORIAL, "সেরা", TechIconMotion.BOUNCE_POP,
            listOf("পুরস্কার", "ট্রফি", "চ্যাম্পিয়ন", "চ্যাম্পিয়ন", "সেরা", "প্রথম", "পদক", "স্বর্ণ", "সাফল্য", "অর্জন", "trophy", "award", "winner", "champion", "prize", "best"),
            0xFFD97706.toInt(), 0xFF451A03.toInt(), 0xFFFEF08A.toInt()
        )
    )

    private val byId: Map<UniversalIconId, UniversalIconSpec> = allSpecs.associateBy { it.id }

    fun get(id: UniversalIconId): UniversalIconSpec = byId.getValue(id)
}
