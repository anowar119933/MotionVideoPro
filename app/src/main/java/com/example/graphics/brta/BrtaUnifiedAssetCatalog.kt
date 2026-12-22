package com.example.graphics.brta

import com.example.graphics.TechIconMotion

/**
 * Organized 5-folder BRTA & Bangladesh Road Safety asset catalog:
 * - brta_portal/     (BSP website screens, forms, payment gateway, learner/e-DL card & official logos)
 * - brta_exams/      (written, viva, motorcycle zigzag/braking, car reverse/parking/safety, pass/fail)
 * - signs_mandatory/ (red/blue circular & octagon mandatory signs)
 * - signs_warning/   (red triangular cautionary signs)
 * - signs_info_laws/ (blue rectangular informatory signs, traffic signal lights, helmet/seatbelt, 4 docs, police hand signals)
 */
enum class BrtaFolder(
    val folderName: String,
    val titleBn: String,
    val topHex: Int,
    val bottomHex: Int,
    val glowHex: Int,
    val rimHex: Int
) {
    PORTAL(
        folderName = "brta_portal/",
        titleBn = "বিআরটিএ সার্ভিস পোর্টাল",
        topHex = 0xFF006A4E.toInt(),
        bottomHex = 0xFF052E1E.toInt(),
        glowHex = 0xFF34D399.toInt(),
        rimHex = 0xFFFDE047.toInt()
    ),
    EXAMS(
        folderName = "brta_exams/",
        titleBn = "ড্রাইভিং পরীক্ষা",
        topHex = 0xFF1D4ED8.toInt(),
        bottomHex = 0xFF0F172A.toInt(),
        glowHex = 0xFF38BDF8.toInt(),
        rimHex = 0xFFBAE6FD.toInt()
    ),
    SIGNS_MANDATORY(
        folderName = "signs_mandatory/",
        titleBn = "বাধ্যতামূলক সাইন",
        topHex = 0xFFB91C1C.toInt(),
        bottomHex = 0xFF450A0A.toInt(),
        glowHex = 0xFFFCA5A5.toInt(),
        rimHex = 0xFFFFFFFF.toInt()
    ),
    SIGNS_WARNING(
        folderName = "signs_warning/",
        titleBn = "সতর্কতামূলক সাইন",
        topHex = 0xFFD97706.toInt(),
        bottomHex = 0xFF451A03.toInt(),
        glowHex = 0xFFFDE047.toInt(),
        rimHex = 0xFFFEF08A.toInt()
    ),
    SIGNS_INFO_LAWS(
        folderName = "signs_info_laws/",
        titleBn = "তথ্যমূলক সাইন ও আইন",
        topHex = 0xFF0369A1.toInt(),
        bottomHex = 0xFF082F49.toInt(),
        glowHex = 0xFF7DD3FC.toInt(),
        rimHex = 0xFFFFFFFF.toInt()
    )
}

enum class BrtaAssetId {
    // 1. brta_portal/ — Official Branding Icons (5) + Portal UI Screens (7)
    PORTAL_BRTA_LOGO,
    PORTAL_GOVT_SEAL,
    PORTAL_SMART_DL_CARD,
    PORTAL_LEARNER_L_SIGN,
    PORTAL_BIOMETRIC_ATTENDANCE,
    PORTAL_HOME_LOGIN,
    PORTAL_DASHBOARD,
    PORTAL_FORM_STEP1_PERSONAL,
    PORTAL_FORM_STEP2_VEHICLE,
    PORTAL_FORM_STEP3_UPLOADS,
    PORTAL_PAYMENT_GATEWAY,
    PORTAL_LEARNER_E_LICENSE,

    // 2. brta_exams/ — Driving License Exam Scenes (9)
    EXAM_WRITTEN_TEST,
    EXAM_VIVA_BOARD,
    EXAM_BIKE_ZIGZAG,
    EXAM_BIKE_BRAKING,
    EXAM_CAR_FORWARD_REVERSE,
    EXAM_CAR_PARKING_BOX,
    EXAM_SAFETY_CHECK,
    EXAM_RESULT_PASS,
    EXAM_RESULT_FAIL_RETEST,

    // 3. signs_mandatory/ — Mandatory Traffic Signs (11)
    SIGN_STOP,
    SIGN_GIVE_WAY,
    SIGN_NO_ENTRY,
    SIGN_SPEED_LIMIT_40,
    SIGN_SPEED_LIMIT_60,
    SIGN_NO_HORN,
    SIGN_NO_PARKING,
    SIGN_NO_OVERTAKING,
    SIGN_NO_LEFT_TURN,
    SIGN_NO_RIGHT_TURN,
    SIGN_AHEAD_ONLY,

    // 4. signs_warning/ — Cautionary / Warning Traffic Signs (9)
    WARN_SHARP_BEND_RIGHT,
    WARN_SHARP_BEND_LEFT,
    WARN_SCHOOL_AHEAD,
    WARN_PEDESTRIAN_CROSSING,
    WARN_SPEED_BREAKER,
    WARN_ROAD_NARROWS,
    WARN_RAILWAY_CROSSING,
    WARN_SLIPPERY_ROAD,
    WARN_MEN_AT_WORK,

    // 5. signs_info_laws/ — Informatory Signs (6) + Signal Lights (4) + Safety & Docs & Police (4)
    INFO_HOSPITAL,
    INFO_PARKING_AREA,
    INFO_FUEL_STATION,
    INFO_FIRST_AID,
    INFO_BUS_STOP,
    INFO_ONE_WAY,
    LAW_SIGNAL_ALL,
    LAW_SIGNAL_RED,
    LAW_SIGNAL_YELLOW,
    LAW_SIGNAL_GREEN,
    LAW_HELMET_SEATBELT,
    LAW_FOUR_DOCS,
    LAW_POLICE_SIGNAL_STOP,
    LAW_POLICE_SIGNAL_TURN
}

data class BrtaAssetSpec(
    val id: BrtaAssetId,
    val folder: BrtaFolder,
    val badgeText: String,
    val motion: TechIconMotion,
    val isFullHeroPreferred: Boolean,
    val keywords: List<String>
)

object BrtaUnifiedAssetCatalog {

    val allSpecs: List<BrtaAssetSpec> = listOf(
        // ==================== brta_portal/ ====================
        BrtaAssetSpec(
            BrtaAssetId.PORTAL_HOME_LOGIN, BrtaFolder.PORTAL, "BSP", TechIconMotion.SHIELD_GLOW, true,
            listOf("bsp.brta.gov.bd", "হোম ও লগইন", "লগইন পেজ", "নিবন্ধন ফর্ম", "অনুসন্ধান বাটন", "brta login", "brta register", "পোর্টাল লগইন", "বিআরটিএ ওয়েবসাইট", "বিআরটিএ ওয়েবসাইট")
        ),
        BrtaAssetSpec(
            BrtaAssetId.PORTAL_DASHBOARD, BrtaFolder.PORTAL, "DASH", TechIconMotion.FLOAT_PULSE, true,
            listOf("ড্যাশবোর্ড", "মেনু প্যানেল", "সাইডবার মেনু", "user dashboard", "পেমেন্ট স্ট্যাটাস", "payment status", "প্রোফাইল ড্যাশবোর্ড")
        ),
        BrtaAssetSpec(
            BrtaAssetId.PORTAL_FORM_STEP1_PERSONAL, BrtaFolder.PORTAL, "ধাপ ১", TechIconMotion.FLOAT_PULSE, true,
            listOf("ব্যক্তিগত তথ্য", "রক্তের গ্রুপ", "blood group", "স্থায়ী ঠিকানা", "স্থায়ী ঠিকানা", "বর্তমান ঠিকানা", "পিতা-মাতার নাম", "আবেদনকারীর নাম", "ধাপ ১")
        ),
        BrtaAssetSpec(
            BrtaAssetId.PORTAL_FORM_STEP2_VEHICLE, BrtaFolder.PORTAL, "ধাপ ২", TechIconMotion.BOUNCE_POP, true,
            listOf("যানবাহনের শ্রেণি", "শ্রেণি নির্বাচন", "হালকা মোটরযান", "light motor vehicle", "মোটরসাইকেল নির্বাচন", "vehicle class", "ধাপ ২")
        ),
        BrtaAssetSpec(
            BrtaAssetId.PORTAL_FORM_STEP3_UPLOADS, BrtaFolder.PORTAL, "ধাপ ৩", TechIconMotion.BOUNCE_POP, true,
            listOf("ডকুমেন্ট আপলোড", "ফাইল নির্বাচন", "choose file", "মেডিকেল সার্টিফিকেট", "শিক্ষাগত সনদ", "ইউটিলিটি বিল", "৫টি আপলোড", "ধাপ ৩")
        ),
        BrtaAssetSpec(
            BrtaAssetId.PORTAL_PAYMENT_GATEWAY, BrtaFolder.PORTAL, "৳৫১৮", TechIconMotion.BOUNCE_POP, true,
            listOf("৫১৮ টাকা", "৭৪৮ টাকা", "518", "748", "পেমেন্ট গেটওয়ে", "পেমেন্ট গেটওয়ে", "অনলাইন পেমেন্ট", "পেমেন্ট কনফার্মেশন", "বিআরটিএ ফি")
        ),
        BrtaAssetSpec(
            BrtaAssetId.PORTAL_LEARNER_E_LICENSE, BrtaFolder.PORTAL, "E-DL", TechIconMotion.SHIELD_GLOW, true,
            listOf("learner driving license", "ই-লাইসেন্স", "লার্নার কার্ড", "প্রিন্ট ডাউনলোড", "download pdf", "পরীক্ষার তারিখ ও কেন্দ্র", "লার্নার প্রিভিউ")
        ),
        BrtaAssetSpec(
            BrtaAssetId.PORTAL_BRTA_LOGO, BrtaFolder.PORTAL, "BRTA", TechIconMotion.SHIELD_GLOW, false,
            listOf("বিআরটিএ", "brta", "কর্তৃপক্ষ", "সড়ক পরিবহন কর্তৃপক্ষ", "সড়ক পরিবহন কর্তৃপক্ষ", "bsp")
        ),
        BrtaAssetSpec(
            BrtaAssetId.PORTAL_GOVT_SEAL, BrtaFolder.PORTAL, "সরকার", TechIconMotion.SHIELD_GLOW, false,
            listOf("গণপ্রজাতন্ত্রী বাংলাদেশ সরকার", "বাংলাদেশ সরকার", "সরকারি লোগো", "অনুমোদিত", "govt seal", "govt logo")
        ),
        BrtaAssetSpec(
            BrtaAssetId.PORTAL_SMART_DL_CARD, BrtaFolder.PORTAL, "DL", TechIconMotion.FLIP_3D, true,
            listOf("স্মার্ট কার্ড ড্রাইভিং লাইসেন্স", "স্মার্ট ড্রাইভিং লাইসেন্স", "ড্রাইভিং লাইসেন্স কার্ড", "emv chip", "হোলোগ্রাম", "স্মার্ট লাইসেন্স", "লাইসেন্স কার্ড")
        ),
        BrtaAssetSpec(
            BrtaAssetId.PORTAL_LEARNER_L_SIGN, BrtaFolder.PORTAL, "L", TechIconMotion.ALERT_SHAKE, false,
            listOf("লার্নার", "শিক্ষানবিশ", "এল চিহ্ন", "l sticker", "l sign", "লাল l")
        ),
        BrtaAssetSpec(
            BrtaAssetId.PORTAL_BIOMETRIC_ATTENDANCE, BrtaFolder.PORTAL, "BIO", TechIconMotion.ROTATE_SCAN, true,
            listOf("বায়োমেট্রিক", "বায়োমেট্রিক", "ডিজিটাল হাজিরা", "আঙুলের ছাপ", "ফিঙ্গারপ্রিন্ট", "ছবি তোলা", "ওয়েবক্যাম", "biometric", "fingerprint")
        ),

        // ==================== brta_exams/ ====================
        BrtaAssetSpec(
            BrtaAssetId.EXAM_WRITTEN_TEST, BrtaFolder.EXAMS, "লিখিত", TechIconMotion.FLOAT_PULSE, true,
            listOf("লিখিত পরীক্ষা", "written test", "omr", "প্রশ্নপত্র", "২০ মিনিট", "১২ / ২০", "পাশ নম্বর", "হলরুম", "বলপয়েন্ট", "বলপয়েন্ট")
        ),
        BrtaAssetSpec(
            BrtaAssetId.EXAM_VIVA_BOARD, BrtaFolder.EXAMS, "ভাইভা", TechIconMotion.WAVE_BEAT, true,
            listOf("মৌখিক পরীক্ষা", "ভাইভা", "oral test", "viva", "পরীক্ষক বোর্ড", "ট্রাফিক সাইন চার্ট")
        ),
        BrtaAssetSpec(
            BrtaAssetId.EXAM_BIKE_ZIGZAG, BrtaFolder.EXAMS, "জিগজ্যাগ", TechIconMotion.ROCKET_GLIDE, true,
            listOf("জিগজ্যাগ", "zigzag", "আঁকাবাঁকা", "ট্রাফিক কোন", "traffic cone", "মোটরসাইকেল ফিল্ড টেস্ট", "বাইকার")
        ),
        BrtaAssetSpec(
            BrtaAssetId.EXAM_BIKE_BRAKING, BrtaFolder.EXAMS, "ব্রেক", TechIconMotion.ALERT_SHAKE, true,
            listOf("ব্রেকিং টেস্ট", "braking test", "stop line", "পা মাটিতে না ফেলে", "বাইক থামানো")
        ),
        BrtaAssetSpec(
            BrtaAssetId.EXAM_CAR_FORWARD_REVERSE, BrtaFolder.EXAMS, "রিভার্স", TechIconMotion.ROCKET_GLIDE, true,
            listOf("ফরওয়ার্ড", "ফরওয়ার্ড", "রিভার্স", "reverse gear", "পেছনে চালানো", "প্রাইভেট কার ফিল্ড টেস্ট", "কার প্র্যাকটিক্যাল")
        ),
        BrtaAssetSpec(
            BrtaAssetId.EXAM_CAR_PARKING_BOX, BrtaFolder.EXAMS, "পার্কিং", TechIconMotion.FLOAT_PULSE, true,
            listOf("পার্কিং বক্স", "parking box", "পার্কিং টেস্ট", "হলুদ দাগ", "নিখুঁতভাবে পার্কিং")
        ),
        BrtaAssetSpec(
            BrtaAssetId.EXAM_SAFETY_CHECK, BrtaFolder.EXAMS, "সেফটি", TechIconMotion.SHIELD_GLOW, true,
            listOf("সেফটি চেক", "লুকিং গ্লাস", "side mirror", "ইন্ডিকেটর", "indicator light", "সিটবেল্ট বাঁধা")
        ),
        BrtaAssetSpec(
            BrtaAssetId.EXAM_RESULT_PASS, BrtaFolder.EXAMS, "PASS", TechIconMotion.BOUNCE_POP, true,
            listOf("পরীক্ষায় পাশ", "পরীক্ষায় পাশ", "congratulations", "passed", "পাশ করেছেন", "এসএমএস পপ-আপ", "pass sms")
        ),
        BrtaAssetSpec(
            BrtaAssetId.EXAM_RESULT_FAIL_RETEST, BrtaFolder.EXAMS, "RETEST", TechIconMotion.ALERT_SHAKE, true,
            listOf("রি-টেস্ট", "রিটেস্ট", "re-test", "retest", "ফেল", "১০০ - ১৫০", "১৫০ টাকা", "পুনরায় পরীক্ষা", "পুনরায় পরীক্ষা")
        ),

        // ==================== signs_mandatory/ ====================
        BrtaAssetSpec(
            BrtaAssetId.SIGN_STOP, BrtaFolder.SIGNS_MANDATORY, "STOP", TechIconMotion.ALERT_SHAKE, true,
            listOf("থামুন", "স্টপ সাইন", "stop sign", "অষ্টভুজ", "stop")
        ),
        BrtaAssetSpec(
            BrtaAssetId.SIGN_GIVE_WAY, BrtaFolder.SIGNS_MANDATORY, "পথ দিন", TechIconMotion.SHIELD_GLOW, true,
            listOf("পথ দিন", "give way", "উল্টানো ত্রিভুজ", "জায়গা দিন", "জায়গা দিন")
        ),
        BrtaAssetSpec(
            BrtaAssetId.SIGN_NO_ENTRY, BrtaFolder.SIGNS_MANDATORY, "নিষেধ", TechIconMotion.ALERT_SHAKE, true,
            listOf("প্রবেশ নিষেধ", "no entry", "ঢোকা নিষেধ", "যানবাহন প্রবেশ নিষেধ")
        ),
        BrtaAssetSpec(
            BrtaAssetId.SIGN_SPEED_LIMIT_40, BrtaFolder.SIGNS_MANDATORY, "40", TechIconMotion.WAVE_BEAT, true,
            listOf("গতিসীমা ৪০", "গতিসীমা 40", "speed limit 40", "সর্বোচ্চ গতি ৪০", "সর্বোচ্চ গতিসীমা", "speed limit")
        ),
        BrtaAssetSpec(
            BrtaAssetId.SIGN_SPEED_LIMIT_60, BrtaFolder.SIGNS_MANDATORY, "60", TechIconMotion.WAVE_BEAT, true,
            listOf("গতিসীমা ৬০", "গতিসীমা 60", "speed limit 60", "সর্বোচ্চ গতি ৬০")
        ),
        BrtaAssetSpec(
            BrtaAssetId.SIGN_NO_HORN, BrtaFolder.SIGNS_MANDATORY, "NO HORN", TechIconMotion.ALERT_SHAKE, true,
            listOf("হর্ন নিষেধ", "হর্ন বাজানো নিষেধ", "no horn", "হর্ন দেবেন না", "শব্দ দূষণ")
        ),
        BrtaAssetSpec(
            BrtaAssetId.SIGN_NO_PARKING, BrtaFolder.SIGNS_MANDATORY, "NO P", TechIconMotion.ALERT_SHAKE, true,
            listOf("পার্কিং নিষেধ", "no parking", "গাড়ি রাখা নিষেধ", "গাড়ি রাখা নিষেধ")
        ),
        BrtaAssetSpec(
            BrtaAssetId.SIGN_NO_OVERTAKING, BrtaFolder.SIGNS_MANDATORY, "NO OVT", TechIconMotion.ALERT_SHAKE, true,
            listOf("ওভারটেকিং নিষেধ", "ওভারটেক নিষেধ", "no overtaking", "ওভারটেকিং")
        ),
        BrtaAssetSpec(
            BrtaAssetId.SIGN_NO_LEFT_TURN, BrtaFolder.SIGNS_MANDATORY, "বাম ✗", TechIconMotion.ALERT_SHAKE, true,
            listOf("বামে মোড় নিষেধ", "বামে মোড় নিষেধ", "বামে ঘোরানো নিষেধ", "no left turn")
        ),
        BrtaAssetSpec(
            BrtaAssetId.SIGN_NO_RIGHT_TURN, BrtaFolder.SIGNS_MANDATORY, "ডান ✗", TechIconMotion.ALERT_SHAKE, true,
            listOf("ডানে মোড় নিষেধ", "ডানে মোড় নিষেধ", "ডানে ঘোরানো নিষেধ", "মোড় নেওয়া নিষেধ", "no right turn")
        ),
        BrtaAssetSpec(
            BrtaAssetId.SIGN_AHEAD_ONLY, BrtaFolder.SIGNS_MANDATORY, "সামনে", TechIconMotion.ROCKET_GLIDE, true,
            listOf("শুধুমাত্র সামনে যান", "সামনে যান", "ahead only", "সোজা যান")
        ),

        // ==================== signs_warning/ ====================
        BrtaAssetSpec(
            BrtaAssetId.WARN_SHARP_BEND_RIGHT, BrtaFolder.SIGNS_WARNING, "ডান মোড়", TechIconMotion.ALERT_SHAKE, true,
            listOf("বিপজ্জনক মোড়", "বিপজ্জনক মোড়", "ডানে বাঁক", "sharp bend right", "sharp bend", "সামনে মোড়", "সামনে মোড়")
        ),
        BrtaAssetSpec(
            BrtaAssetId.WARN_SHARP_BEND_LEFT, BrtaFolder.SIGNS_WARNING, "বাম মোড়", TechIconMotion.ALERT_SHAKE, true,
            listOf("বামে বাঁক", "sharp bend left", "বাম মোড়", "বাম মোড়")
        ),
        BrtaAssetSpec(
            BrtaAssetId.WARN_SCHOOL_AHEAD, BrtaFolder.SIGNS_WARNING, "স্কুল", TechIconMotion.BOUNCE_POP, true,
            listOf("সামনে স্কুল", "শিশু পারাপার", "school ahead", "স্কুল এলাকা")
        ),
        BrtaAssetSpec(
            BrtaAssetId.WARN_PEDESTRIAN_CROSSING, BrtaFolder.SIGNS_WARNING, "জেব্রা", TechIconMotion.WAVE_BEAT, true,
            listOf("জেব্রা ক্রসিং", "পথচারী পারাপার", "pedestrian crossing", "zebra crossing", "পথচারী")
        ),
        BrtaAssetSpec(
            BrtaAssetId.WARN_SPEED_BREAKER, BrtaFolder.SIGNS_WARNING, "ব্রেকার", TechIconMotion.BOUNCE_POP, true,
            listOf("স্পিড ব্রেকার", "speed breaker", "hump", "উঁচু ঢিবি", "রাস্তায় ঢিবি")
        ),
        BrtaAssetSpec(
            BrtaAssetId.WARN_ROAD_NARROWS, BrtaFolder.SIGNS_WARNING, "সরু পথ", TechIconMotion.SHIELD_GLOW, true,
            listOf("রাস্তা সরু", "road narrows", "সামনে সরু রাস্তা", "চাপা রাস্তা")
        ),
        BrtaAssetSpec(
            BrtaAssetId.WARN_RAILWAY_CROSSING, BrtaFolder.SIGNS_WARNING, "রেল", TechIconMotion.ALERT_SHAKE, true,
            listOf("রেল ক্রসিং", "railway crossing", "রেলগেট", "রেল লাইন")
        ),
        BrtaAssetSpec(
            BrtaAssetId.WARN_SLIPPERY_ROAD, BrtaFolder.SIGNS_WARNING, "পিচ্ছিল", TechIconMotion.WAVE_BEAT, true,
            listOf("পিচ্ছিল রাস্তা", "slippery road", "পিচ্ছিল পথ", "বৃষ্টিতে পিচ্ছিল")
        ),
        BrtaAssetSpec(
            BrtaAssetId.WARN_MEN_AT_WORK, BrtaFolder.SIGNS_WARNING, "কাজ", TechIconMotion.BOUNCE_POP, true,
            listOf("কাজ চলছে", "men at work", "রাস্তা মেরামত", "road work")
        ),

        // ==================== signs_info_laws/ ====================
        BrtaAssetSpec(
            BrtaAssetId.INFO_HOSPITAL, BrtaFolder.SIGNS_INFO_LAWS, "H", TechIconMotion.SHIELD_GLOW, true,
            listOf("হাসপাতাল সাইন", "hospital sign", "সামনে হাসপাতাল", "হাসপাতাল")
        ),
        BrtaAssetSpec(
            BrtaAssetId.INFO_PARKING_AREA, BrtaFolder.SIGNS_INFO_LAWS, "P", TechIconMotion.FLOAT_PULSE, true,
            listOf("পার্কিং স্থান", "parking area", "পার্কিং জোন", "গাড়ি পার্কিং")
        ),
        BrtaAssetSpec(
            BrtaAssetId.INFO_FUEL_STATION, BrtaFolder.SIGNS_INFO_LAWS, "ফুয়েল", TechIconMotion.BOUNCE_POP, true,
            listOf("পেট্রোল পাম্প", "ফুয়েল স্টেশন", "ফুয়েল স্টেশন", "fuel station", "petrol pump", "গ্যাস স্টেশন", "সিএনজি স্টেশন")
        ),
        BrtaAssetSpec(
            BrtaAssetId.INFO_FIRST_AID, BrtaFolder.SIGNS_INFO_LAWS, "+", TechIconMotion.SHIELD_GLOW, true,
            listOf("প্রাথমিক চিকিৎসা", "first aid", "ফাস্ট এইড", "মেডিকেল বক্স")
        ),
        BrtaAssetSpec(
            BrtaAssetId.INFO_BUS_STOP, BrtaFolder.SIGNS_INFO_LAWS, "BUS", TechIconMotion.BOUNCE_POP, true,
            listOf("বাস স্টপ", "বাসস্টপ", "বাস স্টপেজ", "bus stop", "যাত্রী ছাউনি")
        ),
        BrtaAssetSpec(
            BrtaAssetId.INFO_ONE_WAY, BrtaFolder.SIGNS_INFO_LAWS, "1-WAY", TechIconMotion.ROCKET_GLIDE, true,
            listOf("একমুখী রাস্তা", "একমুখী", "one way", "ওয়ান ওয়ে", "ওয়ান ওয়ে")
        ),
        BrtaAssetSpec(
            BrtaAssetId.LAW_SIGNAL_ALL, BrtaFolder.SIGNS_INFO_LAWS, "সিগন্যাল", TechIconMotion.WAVE_BEAT, true,
            listOf("ট্রাফিক সিগন্যাল", "সিগন্যাল লাইট", "traffic signal", "traffic light", "তিন বাতি", "সড়ক বাতি", "সড়ক বাতি")
        ),
        BrtaAssetSpec(
            BrtaAssetId.LAW_SIGNAL_RED, BrtaFolder.SIGNS_INFO_LAWS, "লাল", TechIconMotion.ALERT_SHAKE, false,
            listOf("লাল বাতি", "red light", "লাল সিগন্যাল", "থামার সংকেত")
        ),
        BrtaAssetSpec(
            BrtaAssetId.LAW_SIGNAL_YELLOW, BrtaFolder.SIGNS_INFO_LAWS, "হলুদ", TechIconMotion.WAVE_BEAT, false,
            listOf("হলুদ বাতি", "yellow light", "amber light", "প্রস্তুত হোন", "get ready")
        ),
        BrtaAssetSpec(
            BrtaAssetId.LAW_SIGNAL_GREEN, BrtaFolder.SIGNS_INFO_LAWS, "সবুজ", TechIconMotion.BOUNCE_POP, false,
            listOf("সবুজ বাতি", "green light", "সবুজ সিগন্যাল", "চলুন")
        ),
        BrtaAssetSpec(
            BrtaAssetId.LAW_HELMET_SEATBELT, BrtaFolder.SIGNS_INFO_LAWS, "সুরক্ষা", TechIconMotion.SHIELD_GLOW, true,
            listOf("হেলমেট", "সিটবেল্ট", "সিট বেল্ট", "helmet", "seatbelt", "seat belt", "সড়ক নিরাপত্তা", "সড়ক নিরাপত্তা")
        ),
        BrtaAssetSpec(
            BrtaAssetId.LAW_FOUR_DOCS, BrtaFolder.SIGNS_INFO_LAWS, "৪ কাগজ", TechIconMotion.FLIP_3D, true,
            listOf("৪টি কাগজপত্র", "চারটি কাগজপত্র", "ব্লু বুক", "blue book", "ট্যাক্স টোকেন", "tax token", "ফিটনেস সার্টিফিকেট", "রুট পারমিট", "route permit", "রেজিস্ট্রেশন সার্টিফিকেট")
        ),
        BrtaAssetSpec(
            BrtaAssetId.LAW_POLICE_SIGNAL_STOP, BrtaFolder.SIGNS_INFO_LAWS, "সংকেত", TechIconMotion.ALERT_SHAKE, true,
            listOf("ট্রাফিক পুলিশ হাতের সংকেত", "হাতের সংকেত", "হাতের ইশারা", "সামনে থেকে থামানো", "পেছন থেকে থামানো", "police signal", "traffic police")
        ),
        BrtaAssetSpec(
            BrtaAssetId.LAW_POLICE_SIGNAL_TURN, BrtaFolder.SIGNS_INFO_LAWS, "ইশারা", TechIconMotion.WAVE_BEAT, true,
            listOf("ডানে-বামে যাওয়ার ইশারা", "ডানে বামে ইশারা", "ট্রাফিক পুলিশ ইশারা", "hand wave signal")
        )
    )

    private val byId: Map<BrtaAssetId, BrtaAssetSpec> = allSpecs.associateBy { it.id }

    fun get(id: BrtaAssetId): BrtaAssetSpec = byId.getValue(id)

    /**
     * Strict hero matcher used by SlideCanvasRenderer to show full-width rich
     * BSP portal UI screens, animated exam scenes, or official traffic signs.
     */
    fun matchHero(rawText: String): BrtaAssetSpec? {
        val norm = rawText.lowercase().replace("\u200C", "").replace("\u200D", "")
        if (norm.isBlank()) return null
        var best: BrtaAssetSpec? = null
        var bestScore = 0
        for (spec in allSpecs) {
            if (!spec.isFullHeroPreferred) continue
            var score = 0
            for (kw in spec.keywords) {
                val k = kw.lowercase().replace("\u200C", "").replace("\u200D", "")
                if (norm.contains(k)) {
                    score += if (k.contains(' ')) 14 else if (k.length >= 6) 10 else 6
                }
            }
            if (score > bestScore) {
                bestScore = score
                best = spec
            }
        }
        return if (bestScore >= 6) best else null
    }
}
