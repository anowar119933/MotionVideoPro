package com.example.data

/**
 * High-level categories for the 37 new multi-cast Action/Roleplay scenes.
 * Lives cleanly alongside RoleplayCatalog.kt (all 29 existing dual presets stay untouched).
 */
enum class ActionSceneCategory(val titleBn: String) {
    TRANSPORT("যাতায়াত"),
    HOSPITAL("হাসপাতাল ও স্বাস্থ্য"),
    HOME("বাড়ি ও পরিবার"),
    RESTAURANT_MARKET("রেস্তোরাঁ ও বাজার"),
    POLITICS_SOCIETY("রাজনীতি ও সমাজ"),
    OFFICE_BUSINESS("অফিস ও ব্যবসা"),
    VILLAGE_AGRI("গ্রাম ও কৃষি"),
    EDUCATION_MEDIA("শিক্ষা ও মিডিয়া")
}

/**
 * Cast composition sizes supported by ActionSceneCatalog:
 * 1 person, 2 people, 3+ people, or crowd (ভিড়).
 */
enum class ActionCastMode(val labelBn: String) {
    SINGLE("১ জন"),
    DUAL("২ জন"),
    TRIO_PLUS("৩+ জন"),
    CROWD("ভিড়")
}

/**
 * Full declarative spec for one action/roleplay scene.
 */
data class ActionSceneSpec(
    val number: Int,
    val key: String,
    val titleBn: String,
    val category: ActionSceneCategory,
    val castMode: ActionCastMode,
    val roleIds: List<String>,
    val animationAction: String,
    val backgroundId: String,
    val props: List<String>,
    val keywordsBn: List<String>,
    val keywordsEn: List<String>,
    val variantsBn: List<String> = emptyList()
)

/**
 * 37 brand-new multi-cast Action/Roleplay scenes (1 person, 2 people, 3+ people, crowd).
 * Supports inline script tag `[রোলপ্লে:key]` and automatic Bengali/English keyword matching.
 * Existing 29 presets in RoleplayCatalog.kt are never touched.
 */
object ActionSceneCatalog {

    const val STYLE_PREFIX = "action:"

    private val tagRegex = Regex(
        """\[\s*(?:রোলপ্লে|roleplay)\s*:\s*([a-zA-Z0-9_]+)\s*\]""",
        RegexOption.IGNORE_CASE
    )

    val ALL_SCENES: List<ActionSceneSpec> = listOf(
        // === ১–৬: যাতায়াত (Transport) ===
        ActionSceneSpec(
            number = 1, key = "bus_driver",
            titleBn = "বাস চালানো ও কন্ডাক্টর",
            category = ActionSceneCategory.TRANSPORT,
            castMode = ActionCastMode.TRIO_PLUS,
            roleIds = listOf("driver", "bus_helper", "pedestrian"),
            animationAction = "driving_bus",
            backgroundId = "highway_bus",
            props = listOf("bus", "steering_wheel", "ticket"),
            keywordsBn = listOf("বাস চালক", "বাসে যাচ্ছি", "বাস স্ট্যান্ড", "কন্ডাক্টর", "বাসের ভাড়া", "বাস ভ্রমণ"),
            keywordsEn = listOf("bus driver", "bus ride", "bus conductor", "city bus")
        ),
        ActionSceneSpec(
            number = 2, key = "car_ride",
            titleBn = "প্রাইভেট কারে যাতায়াত",
            category = ActionSceneCategory.TRANSPORT,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("driver", "businessman"),
            animationAction = "riding_car",
            backgroundId = "city_avenue",
            props = listOf("car", "steering_wheel", "briefcase"),
            keywordsBn = listOf("প্রাইভেট কার", "গাড়িতে", "গাড়ি চালানো", "কার রাইড"),
            keywordsEn = listOf("car ride", "driving car", "private car")
        ),
        ActionSceneSpec(
            number = 3, key = "bike_ride",
            titleBn = "মোটরবাইক / রাইড-শেয়ার",
            category = ActionSceneCategory.TRANSPORT,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("rideshare_driver", "youth"),
            animationAction = "riding_bike",
            backgroundId = "city_avenue",
            props = listOf("motorcycle", "helmet", "phone"),
            keywordsBn = listOf("বাইক রাইড", "মোটরসাইকেল", "রাইড শেয়ার", "মোটরবাইক"),
            keywordsEn = listOf("bike ride", "motorcycle", "rideshare")
        ),
        ActionSceneSpec(
            number = 4, key = "rickshaw_auto",
            titleBn = "রিকশা / অটোরিকশা যাত্রা",
            category = ActionSceneCategory.TRANSPORT,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("rickshaw_puller", "customer"),
            animationAction = "pedaling_rickshaw",
            backgroundId = "dhaka_lane",
            props = listOf("rickshaw", "hood", "umbrella"),
            keywordsBn = listOf("রিকশা", "অটোরিকশা", "সিএনজি", "রিকশায়", "রিকশাচালক"),
            keywordsEn = listOf("rickshaw", "auto rickshaw", "cng")
        ),
        ActionSceneSpec(
            number = 5, key = "truck_pickup",
            titleBn = "ট্রাক / পিকআপে মাল পরিবহন",
            category = ActionSceneCategory.TRANSPORT,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("pickup_driver", "day_laborer"),
            animationAction = "loading_truck",
            backgroundId = "cargo_highway",
            props = listOf("truck", "boxes", "sack"),
            keywordsBn = listOf("ট্রাক", "পিকআপ", "মাল পরিবহন", "কাভার্ড ভ্যান", "মাল বোঝাই"),
            keywordsEn = listOf("truck", "pickup van", "cargo", "loading goods")
        ),
        ActionSceneSpec(
            number = 6, key = "traffic_crossing",
            titleBn = "ট্রাফিক সিগন্যাল ও রাস্তা পারাপার",
            category = ActionSceneCategory.TRANSPORT,
            castMode = ActionCastMode.CROWD,
            roleIds = listOf("traffic_police", "pedestrian", "student", "rickshaw_puller"),
            animationAction = "traffic_control",
            backgroundId = "traffic_junction",
            props = listOf("traffic_light", "zebra_crossing", "whistle"),
            keywordsBn = listOf("ট্রাফিক", "রাস্তা পারাপার", "সিগন্যাল", "জেব্রা ক্রসিং", "জ্যাম", "যানজট"),
            keywordsEn = listOf("traffic crossing", "signal", "zebra crossing", "traffic jam")
        ),

        // === ৭–১১: হাসপাতাল ও স্বাস্থ্য (Hospital) ===
        ActionSceneSpec(
            number = 7, key = "patient",
            titleBn = "হাসপাতালে রোগীর শয্যা",
            category = ActionSceneCategory.HOSPITAL,
            castMode = ActionCastMode.SINGLE,
            roleIds = listOf("patient"),
            animationAction = "resting_sick",
            backgroundId = "hospital_ward",
            props = listOf("hospital_bed", "iv_drip", "wheelchair", "monitor"),
            keywordsBn = listOf("অসুস্থ রোগী", "হাসপাতালের বেড", "রোগী ভর্তি", "স্যালাইন", "হুইলচেয়ার", "রোগীর সমস্যা"),
            keywordsEn = listOf("hospital patient", "sick bed", "iv drip", "wheelchair"),
            variantsBn = listOf("বেডে স্যালাইনসহ", "হুইলচেয়ারে", "চেম্বারে সমস্যা বলছে")
        ),
        ActionSceneSpec(
            number = 8, key = "doctor",
            titleBn = "ডাক্তারের চেম্বার ও পরামর্শ",
            category = ActionSceneCategory.HOSPITAL,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("doctor", "patient"),
            animationAction = "checkup_consult",
            backgroundId = "doctor_chamber",
            props = listOf("desk", "stethoscope", "prescription", "xray"),
            keywordsBn = listOf("ডাক্তার দেখানো", "ডাক্তারের চেম্বার", "প্রেসক্রিপশন", "চিকিৎসা পরামর্শ", "এক্স-রে", "স্টেথোস্কোপ"),
            keywordsEn = listOf("doctor checkup", "doctor chamber", "consultation", "xray")
        ),
        ActionSceneSpec(
            number = 9, key = "nurse",
            titleBn = "নার্সের সেবা ও যত্ন",
            category = ActionSceneCategory.HOSPITAL,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("nurse", "patient"),
            animationAction = "nurse_care",
            backgroundId = "hospital_ward",
            props = listOf("medicine_tray", "chart", "thermometer"),
            keywordsBn = listOf("নার্স সেবা", "সেবিকা", "ওষুধ খাওয়ানো", "নার্স"),
            keywordsEn = listOf("nurse care", "hospital nurse", "medicine tray")
        ),
        ActionSceneSpec(
            number = 10, key = "patient_relative",
            titleBn = "রোগীর স্বজনের দুশ্চিন্তা",
            category = ActionSceneCategory.HOSPITAL,
            castMode = ActionCastMode.TRIO_PLUS,
            roleIds = listOf("father", "mother", "doctor"),
            animationAction = "worried_waiting",
            backgroundId = "hospital_corridor",
            props = listOf("bench", "medical_file", "clock"),
            keywordsBn = listOf("রোগীর স্বজন", "হাসপাতাল বারান্দা", "অপারেশনের বাইরে", "দুশ্চিন্তা"),
            keywordsEn = listOf("patient relative", "hospital waiting", "worried family")
        ),
        ActionSceneSpec(
            number = 11, key = "pharmacy",
            titleBn = "ফার্মেসিতে ওষুধ কেনা",
            category = ActionSceneCategory.HOSPITAL,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("pharmacy_owner", "customer"),
            animationAction = "pharmacy_counter",
            backgroundId = "pharmacy_shop",
            props = listOf("medicine_shelf", "counter", "medicine_box"),
            keywordsBn = listOf("ফার্মেসি", "ওষুধের দোকান", "ওষুধ কেনা", "ফার্মাসিস্ট"),
            keywordsEn = listOf("pharmacy", "medicine shop", "chemist")
        ),

        // === ১২–১৬: বাড়ি ও পরিবার (Home) ===
        ActionSceneSpec(
            number = 12, key = "security_guard",
            titleBn = "গেটে সিকিউরিটি গার্ড",
            category = ActionSceneCategory.HOME,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("security_gatekeeper", "tenant_bachelor"),
            animationAction = "gate_check",
            backgroundId = "house_gate",
            props = listOf("iron_gate", "guard_box", "register_book"),
            keywordsBn = listOf("সিকিউরিটি গার্ড", "দারোয়ান", "দারোয়ান", "গেটকিপার", "বাসার গেট"),
            keywordsEn = listOf("security guard", "gatekeeper", "watchman")
        ),
        ActionSceneSpec(
            number = 13, key = "housewife_work",
            titleBn = "গৃহিণীর ৪ ধরনের কাজ",
            category = ActionSceneCategory.HOME,
            castMode = ActionCastMode.SINGLE,
            roleIds = listOf("mother"),
            animationAction = "housewife_chores",
            backgroundId = "home_kitchen",
            props = listOf("stove_pot", "cutting_board", "sink", "broom"),
            keywordsBn = listOf("রান্না", "সবজি কাটা", "তরকারি কাটা", "বাসন ধোয়া", "বাসন মাজা", "ঘর ঝাড়ু", "ঝাড়ু", "গৃহিণীর কাজ", "রান্নাঘর"),
            keywordsEn = listOf("cooking", "cutting veggies", "washing dishes", "sweeping", "housewife"),
            variantsBn = listOf("রান্না করা", "তরকারি কাটা", "বাসন মাজা", "ঘর ঝাড়ু দেওয়া")
        ),
        ActionSceneSpec(
            number = 14, key = "family_dining",
            titleBn = "পরিবারের সাথে খাবার টেবিলে",
            category = ActionSceneCategory.HOME,
            castMode = ActionCastMode.TRIO_PLUS,
            roleIds = listOf("father", "mother", "student", "teen_girl", "grandfather", "grandmother"),
            animationAction = "family_meal",
            backgroundId = "dining_room",
            props = listOf("dining_table", "plates", "rice_bowl"),
            keywordsBn = listOf("খাবার টেবিল", "পরিবারের খাবার", "রাতের খাবার", "একসাথে খাওয়া", "ডাইনিং", "একসাথে গল্প"),
            keywordsEn = listOf("family dining", "dinner table", "eating together")
        ),
        ActionSceneSpec(
            number = 15, key = "drawing_room",
            titleBn = "ড্রয়িং রুমে আড্ডা ও আলোচনা",
            category = ActionSceneCategory.HOME,
            castMode = ActionCastMode.TRIO_PLUS,
            roleIds = listOf("father", "curious_aunty", "helpful_neighbor"),
            animationAction = "sofa_talk",
            backgroundId = "drawing_room",
            props = listOf("sofa", "center_table", "tea_cups"),
            keywordsBn = listOf("ড্রয়িং রুম", "ড্রইং রুম", "বসার ঘর", "মেহমান", "সোফা"),
            keywordsEn = listOf("drawing room", "living room", "guests sofa")
        ),
        ActionSceneSpec(
            number = 16, key = "bedroom",
            titleBn = "শোবার ঘরে বিশ্রাম, ল্যাপটপ ও পড়া",
            category = ActionSceneCategory.HOME,
            castMode = ActionCastMode.SINGLE,
            roleIds = listOf("youth"),
            animationAction = "bedroom_rest",
            backgroundId = "home_bedroom",
            props = listOf("bed", "lamp", "window", "laptop", "book"),
            keywordsBn = listOf("শোবার ঘর", "বেডরুম", "বিছানা", "ঘুম", "রাতের ভাবনা", "বই পড়া"),
            keywordsEn = listOf("bedroom", "sleeping", "night rest", "reading book"),
            variantsBn = listOf("ঘুম", "ল্যাপটপে কাজ", "বই পড়া")
        ),

        // === ১৭–২৪: রেস্তোরাঁ ও বাজার (Restaurant & Market) ===
        ActionSceneSpec(
            number = 17, key = "chef",
            titleBn = "রেস্তোরাঁর রান্নাঘরে শেফ",
            category = ActionSceneCategory.RESTAURANT_MARKET,
            castMode = ActionCastMode.SINGLE,
            roleIds = listOf("head_chef"),
            animationAction = "chef_cooking",
            backgroundId = "restaurant_kitchen",
            props = listOf("wok_flame", "counter", "steam"),
            keywordsBn = listOf("শেফ", "বাবুর্চি", "রেস্তোরাঁর রান্না", "হোটেল কিচেন"),
            keywordsEn = listOf("chef", "cooking restaurant", "kitchen flame")
        ),
        ActionSceneSpec(
            number = 18, key = "waiter_mess",
            titleBn = "ওয়েটারের খাবার পরিবেশন",
            category = ActionSceneCategory.RESTAURANT_MARKET,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("restaurant_waiter", "customer"),
            animationAction = "serving_food",
            backgroundId = "restaurant_hall",
            props = listOf("serving_tray", "table", "plates"),
            keywordsBn = listOf("ওয়েটার", "ওয়েটার", "খাবার পরিবেশন", "মেস", "হোটেলে খাওয়া"),
            keywordsEn = listOf("waiter", "serving food", "mess dining")
        ),
        ActionSceneSpec(
            number = 19, key = "diner",
            titleBn = "রেস্তোরাঁয় খাবারের আসর",
            category = ActionSceneCategory.RESTAURANT_MARKET,
            castMode = ActionCastMode.TRIO_PLUS,
            roleIds = listOf("best_friend_male", "heroine", "restaurant_waiter"),
            animationAction = "dining_chat",
            backgroundId = "restaurant_hall",
            props = listOf("table", "menu_card", "juice_glass"),
            keywordsBn = listOf("রেস্তোরাঁ", "রেস্টুরেন্ট", "ক্যাফে", "খাবারের অর্ডার"),
            keywordsEn = listOf("diner", "restaurant", "cafe meal")
        ),
        ActionSceneSpec(
            number = 20, key = "cashier",
            titleBn = "ক্যাশ কাউন্টারে বিল পরিশোধ",
            category = ActionSceneCategory.RESTAURANT_MARKET,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("cashier", "customer"),
            animationAction = "cashier_checkout",
            backgroundId = "shop_counter",
            props = listOf("pos_machine", "receipt", "cash_drawer"),
            keywordsBn = listOf("ক্যাশিয়ার", "বিল কাউন্টার", "ক্যাশ কাউন্টার", "পেমেন্ট"),
            keywordsEn = listOf("cashier", "checkout counter", "billing")
        ),
        ActionSceneSpec(
            number = 21, key = "grocer",
            titleBn = "মুদি দোকানে বেচাকেনা ও ওজন",
            category = ActionSceneCategory.RESTAURANT_MARKET,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("grocery_seller", "mother"),
            animationAction = "grocery_trade",
            backgroundId = "grocery_store",
            props = listOf("shelves", "scale", "digital_meter", "rice_sack"),
            keywordsBn = listOf("মুদি দোকান", "চাল ডাল", "বাজার সদাই", "মুদি", "পাল্লা", "ডিজিটাল মিটার", "মাছ মাংস"),
            keywordsEn = listOf("grocer", "grocery shop", "kirana store", "weighing scale")
        ),
        ActionSceneSpec(
            number = 22, key = "cloth_cosmetics",
            titleBn = "কাপড় ও কসমেটিক্সের দোকান",
            category = ActionSceneCategory.RESTAURANT_MARKET,
            castMode = ActionCastMode.TRIO_PLUS,
            roleIds = listOf("shopkeeper", "heroine", "best_friend_female"),
            animationAction = "showroom_browse",
            backgroundId = "boutique_shop",
            props = listOf("cloth_rack", "mirror", "shopping_bag"),
            keywordsBn = listOf("কাপড়ের দোকান", "শাড়ি", "কসমেটিক্স", "শপিং মল", "বুটিক"),
            keywordsEn = listOf("cloth shop", "cosmetics", "boutique", "saree shop")
        ),
        ActionSceneSpec(
            number = 23, key = "shopper",
            titleBn = "কাঁচাবাজারে ভিড় ও কেনাকাটা",
            category = ActionSceneCategory.RESTAURANT_MARKET,
            castMode = ActionCastMode.CROWD,
            roleIds = listOf("fish_veg_seller", "customer", "mother", "pedestrian"),
            animationAction = "bazaar_crowd",
            backgroundId = "village_bazaar",
            props = listOf("veg_basket", "umbrella_stall", "scale"),
            keywordsBn = listOf("কাঁচাবাজার", "হাট বাজার", "বাজারের ভিড়", "সবজি বাজার", "মাছ বাজার"),
            keywordsEn = listOf("shopper", "bazaar crowd", "vegetable market")
        ),
        ActionSceneSpec(
            number = 24, key = "courier",
            titleBn = "কুরিয়ার ও পার্সেল ডেলিভারি",
            category = ActionSceneCategory.RESTAURANT_MARKET,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("delivery_rider", "customer_buyer"),
            animationAction = "parcel_handover",
            backgroundId = "house_gate",
            props = listOf("parcel_box", "signature_pad", "scooter"),
            keywordsBn = listOf("কুরিয়ার", "পার্সেল", "ডেলিভারি ম্যান", "হোম ডেলিভারি"),
            keywordsEn = listOf("courier", "parcel delivery", "delivery rider")
        ),

        // === ২৫–২৯: রাজনীতি ও সমাজ (Politics & Society) ===
        ActionSceneSpec(
            number = 25, key = "procession",
            titleBn = "শান্তিপূর্ণ মিছিল ও ব্যানার",
            category = ActionSceneCategory.POLITICS_SOCIETY,
            castMode = ActionCastMode.CROWD,
            roleIds = listOf("political_worker", "student_youth_leader", "youth", "pedestrian"),
            animationAction = "crowd_march",
            backgroundId = "city_avenue",
            props = listOf("blank_banner", "placard", "megaphone"),
            keywordsBn = listOf("মিছিল", "শোভাযাত্রা", "ব্যানার", "পদযাত্রা"),
            keywordsEn = listOf("procession", "march", "street rally")
        ),
        ActionSceneSpec(
            number = 26, key = "public_meeting",
            titleBn = "জনসভা ও মঞ্চে বক্তব্য",
            category = ActionSceneCategory.POLITICS_SOCIETY,
            castMode = ActionCastMode.CROWD,
            roleIds = listOf("politician", "supporting_character", "voter", "village_elder"),
            animationAction = "stage_speech",
            backgroundId = "rally_stage",
            props = listOf("stage", "podium_mic", "sound_box"),
            keywordsBn = listOf("জনসভা", "মঞ্চে বক্তব্য", "সমাবেশ", "ভাষণ"),
            keywordsEn = listOf("public meeting", "stage speech", "gathering")
        ),
        ActionSceneSpec(
            number = 27, key = "strategy_talk",
            titleBn = "বৈঠক ও কৌশলগত আলোচনা",
            category = ActionSceneCategory.POLITICS_SOCIETY,
            castMode = ActionCastMode.TRIO_PLUS,
            roleIds = listOf("politician", "business_strategist", "supporting_character"),
            animationAction = "roundtable_plan",
            backgroundId = "meeting_room",
            props = listOf("conference_table", "whiteboard", "tea_cups"),
            keywordsBn = listOf("কৌশল আলোচনা", "বৈঠক", "পরিকল্পনা সভা", "আলোচনা সভা"),
            keywordsEn = listOf("strategy talk", "planning meeting", "discussion")
        ),
        ActionSceneSpec(
            number = 28, key = "phone_talk",
            titleBn = "ফোনালাপ (বিভক্ত স্ক্রিন)",
            category = ActionSceneCategory.POLITICS_SOCIETY,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("podcast_caller", "politician"),
            animationAction = "split_phone_call",
            backgroundId = "split_call_backdrop",
            props = listOf("phone_wave", "signal_bars"),
            keywordsBn = listOf("ফোনালাপ", "ফোনে কথা", "কল করা", "মোবাইলে কথা"),
            keywordsEn = listOf("phone talk", "phone call", "split call")
        ),
        ActionSceneSpec(
            number = 29, key = "outreach",
            titleBn = "জনসংযোগ ও কুশল বিনিময়",
            category = ActionSceneCategory.POLITICS_SOCIETY,
            castMode = ActionCastMode.TRIO_PLUS,
            roleIds = listOf("politician", "village_elder", "farmer"),
            animationAction = "community_outreach",
            backgroundId = "village_road",
            props = listOf("leaflet", "tea_stall", "shade_tree"),
            keywordsBn = listOf("জনসংযোগ", "কুশল বিনিময়", "লিফলেট", "মাঠপর্যায়ে"),
            keywordsEn = listOf("outreach", "community visit", "handshake tour")
        ),

        // === ৩০–৩২: অফিস ও ব্যবসা (Office & Business) ===
        ActionSceneSpec(
            number = 30, key = "boss_meeting",
            titleBn = "অফিসে বসের সাথে মিটিং",
            category = ActionSceneCategory.OFFICE_BUSINESS,
            castMode = ActionCastMode.TRIO_PLUS,
            roleIds = listOf("ceo_md", "hr_officer", "coworker", "intern"),
            animationAction = "office_meeting",
            backgroundId = "modern_office",
            props = listOf("glass_board", "laptop", "chart_stand"),
            keywordsBn = listOf("বসের মিটিং", "অফিস মিটিং", "বস", "প্রেজেন্টেশন"),
            keywordsEn = listOf("boss meeting", "office meeting", "boardroom")
        ),
        ActionSceneSpec(
            number = 31, key = "freelancer",
            titleBn = "ফ্রিল্যান্সারের কাজের ডেস্ক",
            category = ActionSceneCategory.OFFICE_BUSINESS,
            castMode = ActionCastMode.SINGLE,
            roleIds = listOf("developer"),
            animationAction = "typing_freelance",
            backgroundId = "home_studio_desk",
            props = listOf("dual_monitor", "coffee_mug", "lamp"),
            keywordsBn = listOf("ফ্রিল্যান্সার", "ফ্রিল্যান্সিং", "অনলাইন কাজ", "ল্যাপটপে কাজ"),
            keywordsEn = listOf("freelancer", "remote work", "coding desk")
        ),
        ActionSceneSpec(
            number = 32, key = "bank_counter",
            titleBn = "ব্যাংক কাউন্টারে লেনদেন",
            category = ActionSceneCategory.OFFICE_BUSINESS,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("bank_officer_lender", "customer"),
            animationAction = "bank_service",
            backgroundId = "bank_interior",
            props = listOf("glass_counter", "cheque_book", "form"),
            keywordsBn = listOf("ব্যাংক কাউন্টার", "ব্যাংকে", "টাকা জমা", "লোন আবেদন", "ব্যাংকার"),
            keywordsEn = listOf("bank counter", "banking", "deposit", "loan")
        ),

        // === ৩৩–৩৫: গ্রাম ও কৃষি (Village & Agriculture) ===
        ActionSceneSpec(
            number = 33, key = "farmer_work",
            titleBn = "মাঠে কৃষকের চাষাবাদ",
            category = ActionSceneCategory.VILLAGE_AGRI,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("farmer", "farmer_woman"),
            animationAction = "farming_field",
            backgroundId = "paddy_field",
            props = listOf("rice_crop", "basket", "sun"),
            keywordsBn = listOf("কৃষকের কাজ", "ধান কাটা", "খেতে কাজ", "চাষাবাদ", "ফসল"),
            keywordsEn = listOf("farmer work", "paddy field", "harvesting")
        ),
        ActionSceneSpec(
            number = 34, key = "fisher_boatman",
            titleBn = "নদীতে জেলে ও নৌকার মাঝি",
            category = ActionSceneCategory.VILLAGE_AGRI,
            castMode = ActionCastMode.DUAL,
            roleIds = listOf("boatman", "fisherman"),
            animationAction = "rowing_boat",
            backgroundId = "river_ghat",
            props = listOf("wooden_boat", "oar", "fishing_net"),
            keywordsBn = listOf("নৌকা", "মাঝি", "জেলে", "মাছ ধরা", "নদী"),
            keywordsEn = listOf("boatman", "fisherman", "river boat")
        ),
        ActionSceneSpec(
            number = 35, key = "tea_adda",
            titleBn = "চায়ের দোকানে আড্ডা",
            category = ActionSceneCategory.VILLAGE_AGRI,
            castMode = ActionCastMode.TRIO_PLUS,
            roleIds = listOf("tea_seller", "tea_stall_adda", "helpful_neighbor", "comic_character"),
            animationAction = "tea_stall_chat",
            backgroundId = "village_tea_stall",
            props = listOf("kettle", "bench", "tea_cups"),
            keywordsBn = listOf("চায়ের দোকান", "চায়ের দোকান", "চা আড্ডা", "টং দোকান", "আড্ডা"),
            keywordsEn = listOf("tea adda", "tea stall", "village chat")
        ),

        // === ৩৬–৩৭: শিক্ষা ও মিডিয়া (Education & Media) ===
        ActionSceneSpec(
            number = 36, key = "classroom",
            titleBn = "ক্লাসরুমে পাঠদান",
            category = ActionSceneCategory.EDUCATION_MEDIA,
            castMode = ActionCastMode.CROWD,
            roleIds = listOf("teacher", "student", "female_student", "classmate"),
            animationAction = "classroom_teaching",
            backgroundId = "classroom_board",
            props = listOf("blackboard", "desks", "books"),
            keywordsBn = listOf("ক্লাসরুম", "শ্রেণিকক্ষ", "ক্লাস", "পড়াশোনা", "শিক্ষক পড়াচ্ছেন"),
            keywordsEn = listOf("classroom", "school class", "teacher lecture")
        ),
        ActionSceneSpec(
            number = 37, key = "podcast",
            titleBn = "পডকাস্ট স্টুডিও আলোচনা",
            category = ActionSceneCategory.EDUCATION_MEDIA,
            castMode = ActionCastMode.TRIO_PLUS,
            roleIds = listOf("podcast_host", "podcast_guest", "podcast_cohost"),
            animationAction = "podcast_session",
            backgroundId = "podcast_studio",
            props = listOf("boom_mic", "studio_table", "on_air_sign"),
            keywordsBn = listOf("পডকাস্ট", "স্টুডিও আড্ডা", "সাক্ষাৎকার", "টকশো"),
            keywordsEn = listOf("podcast", "studio interview", "talk show")
        )
    )

    private val byKey: Map<String, ActionSceneSpec> = ALL_SCENES.associateBy { it.key.lowercase() }

    fun normalizeKey(raw: String): String =
        raw.trim().lowercase().removePrefix(STYLE_PREFIX)

    fun isActionSceneStyle(motionStyle: String): Boolean {
        val clean = motionStyle.trim().lowercase()
        if (!clean.startsWith(STYLE_PREFIX)) return false
        return byKey.containsKey(clean.removePrefix(STYLE_PREFIX))
    }

    fun styleValueFor(key: String): String = "$STYLE_PREFIX${key.trim().lowercase()}"

    fun findByKey(key: String?): ActionSceneSpec? {
        if (key.isNullOrBlank()) return null
        return byKey[normalizeKey(key)]
    }

    /**
     * Extracts `[রোলপ্লে:key]` or `[roleplay:key]` inline tag and returns (tagKey, cleanedText).
     * Never collides with existing 29 RoleplayCatalog presets — only returns key if in ALL_SCENES.
     */
    fun extractActionSceneTag(rawText: String): Pair<String, String> {
        val match = tagRegex.find(rawText) ?: return "" to rawText
        val rawKey = match.groupValues[1].trim().lowercase()
        val spec = byKey[rawKey] ?: return "" to rawText
        val cleaned = rawText.replaceRange(match.range, " ").replace(Regex("""\s{2,}"""), " ").trim()
        return spec.key to cleaned
    }

    /**
     * Auto-detects one of the 37 scenes from Bengali or English text when explicitly mentioned.
     */
    fun detectFromText(text: String, hint: String = ""): ActionSceneSpec? {
        val combined = "$text $hint".lowercase()
        if (combined.isBlank()) return null
        var best: ActionSceneSpec? = null
        var bestScore = 0
        for (scene in ALL_SCENES) {
            val bnScore = scene.keywordsBn.filter { combined.contains(it.lowercase()) }.maxOfOrNull { it.length } ?: 0
            val enScore = scene.keywordsEn.filter {
                BengaliKeywordMatcher.containsSmartWord(combined, it.lowercase())
            }.maxOfOrNull { it.length } ?: 0
            val score = maxOf(bnScore, enScore)
            if (score > bestScore) {
                bestScore = score
                best = scene
            }
        }
        return best
    }

    fun groupedByCategory(): Map<ActionSceneCategory, List<ActionSceneSpec>> =
        ALL_SCENES.groupBy { it.category }

    fun search(category: ActionSceneCategory?, query: String): List<ActionSceneSpec> {
        val q = query.trim().lowercase()
        return ALL_SCENES.filter { scene ->
            (category == null || scene.category == category) &&
                (q.isEmpty() ||
                    scene.key.lowercase().contains(q) ||
                    scene.titleBn.lowercase().contains(q) ||
                    scene.category.titleBn.lowercase().contains(q) ||
                    scene.castMode.labelBn.lowercase().contains(q) ||
                    scene.keywordsBn.any { it.lowercase().contains(q) } ||
                    scene.keywordsEn.any { it.lowercase().contains(q) })
        }
    }
}
