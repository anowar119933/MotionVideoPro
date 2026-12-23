package com.example.graphics.vehicles

enum class TravelDomain { ROAD, RAIL, WATER, AIR }

enum class VehicleCategory(val titleBn: String) {
    TWO_WHEELERS("দ্বি-চক্র ও ক্ষুদ্র যান"),
    THREE_WHEELERS("ত্রি-চক্র ও লোকাল"),
    CARS_SMALL("প্রাইভেট কার ও জিপ"),
    BUSES("লোকাল ও দূরপাল্লার বাস"),
    TRUCKS_HEAVY("মালবাহী ও ভারী যান"),
    RAIL("রেল ও মেট্রো"),
    WATER("নৌ ও নদীপথ"),
    AIR("আকাশ পরিবহন"),
    EMERGENCY("জরুরি ও বিশেষ যান")
}

/**
 * 35 distinct, realistic animated Bangladeshi & Universal vehicles covering
 * all 9 requested categories with Bengali & English keyword auto-matching.
 */
enum class TrafficVehicleId(
    val category: VehicleCategory,
    val domain: TravelDomain,
    val emoji: String,
    val titleBn: String,
    val speedFactor: Float,
    val keywords: List<String>
) {
    // 1. দ্বি-চক্র ও ক্ষুদ্র যানবাহন
    BICYCLE(
        VehicleCategory.TWO_WHEELERS, TravelDomain.ROAD, "🚲", "সাইকেল", 0.72f,
        listOf("ফুড ডেলিভারি সাইকেল", "বাইসাইকেল", "সাইকেল চালিয়ে", "সাইকেল", "bicycle", "cyclist", "cycle")
    ),
    MOTORCYCLE(
        VehicleCategory.TWO_WHEELERS, TravelDomain.ROAD, "🏍️", "মোটরসাইকেল", 1.25f,
        listOf("পাঠাও বাইক", "উবার বাইক", "রাইড শেয়ারিং", "মোটরসাইকেল", "মোটরবাইক", "বাইকার", "বাইক", "motorcycle", "motorbike", "bike")
    ),
    SCOOTER(
        VehicleCategory.TWO_WHEELERS, TravelDomain.ROAD, "🛵", "স্কুটার", 1.08f,
        listOf("ই-বাইক", "ইলেকট্রিক বাইক", "স্কুটার", "স্কুটি", "ডেলিভারি বাইক", "scooter", "scooty", "moped")
    ),
    RICKSHAW(
        VehicleCategory.TWO_WHEELERS, TravelDomain.ROAD, "🛺", "বাংলাদেশি রিকশা", 0.56f,
        listOf("প্যাডেল রিকশা", "রিকশা জ্যাম", "রিকশা করে", "রিক্সা", "রিকশা", "rickshaw")
    ),
    PEDAL_VAN(
        VehicleCategory.TWO_WHEELERS, TravelDomain.ROAD, "🛒", "প্যাডেল ভ্যান", 0.54f,
        listOf("সবজি ভ্যান", "ফলের ভ্যান", "প্যাডেল ভ্যান", "ভ্যানগাড়ি", "ভ্যানগাড়ি", "ভ্যান", "pedal van", "cycle van")
    ),
    EASY_BIKE_TOMTOM(
        VehicleCategory.TWO_WHEELERS, TravelDomain.ROAD, "🛺", "ইজি বাইক / টমটম", 0.78f,
        listOf("ব্যাটারিচালিত রিকশা", "ব্যাটারি রিকশা", "ইজিবাইক", "ইজি বাইক", "টমটম", "মিশুক", "টোটো", "easy bike", "easybike", "tomtom", "toto")
    ),

    // 2. ত্রি-চক্র ও গণপরিবহন
    CNG_GREEN(
        VehicleCategory.THREE_WHEELERS, TravelDomain.ROAD, "🛺", "সবুজ সিএনজি অটোরিকশা", 0.94f,
        listOf("সবুজ সিএনজি", "সিএনজি অটোরিকশা", "অটোরিকশা", "অটোরিক্সা", "বেবি ট্যাক্সি", "সিএনজি", "cng", "auto rickshaw", "baby taxi")
    ),
    CNG_YELLOW(
        VehicleCategory.THREE_WHEELERS, TravelDomain.ROAD, "🛺", "প্রাইভেট হলুদ সিএনজি", 0.94f,
        listOf("হলুদ সিএনজি", "প্রাইভেট সিএনজি", "yellow cng", "private cng")
    ),
    LEGUNA(
        VehicleCategory.THREE_WHEELERS, TravelDomain.ROAD, "🚐", "লেগুনা / হিউম্যান হলার", 0.88f,
        listOf("হিউম্যান হলার", "লেগুনা স্ট্যান্ড", "লেগুনা", "টেম্পু", "টেম্পো", "leguna", "human hauler", "tempo")
    ),
    NOSIMON_BHOTBHOTI(
        VehicleCategory.THREE_WHEELERS, TravelDomain.ROAD, "🚜", "নসিমন / করিমন / ভটভটি", 0.66f,
        listOf("নসিমন", "করিমন", "ভটভটি", "আলমসাধু", "শ্যালো ইঞ্জিন", "nosimon", "korimon", "bhotbhoti")
    ),

    // 3. ব্যক্তিগত গাড়ি ও ছোট চার চাকা
    PRIVATE_CAR_SEDAN(
        VehicleCategory.CARS_SMALL, TravelDomain.ROAD, "🚗", "প্রাইভেট কার / সেডান", 1.18f,
        listOf("প্রাইভেট কার", "সেডান কার", "প্রিমিও", "অ্যালিয়ন", "সেডান", "গাড়ি", "গাড়ি", "private car", "sedan", "premio", "allion", "car")
    ),
    MICROBUS_HIACE(
        VehicleCategory.CARS_SMALL, TravelDomain.ROAD, "🚐", "মাইক্রোবাস / হাইয়েস", 1.04f,
        listOf("মাইক্রোবাস", "হাইয়েস", "নোয়াহ", "রেন্ট-এ-কার", "মিনিভ্যান", "স্টাফ বাস", "বিয়ের গাড়ি", "microbus", "hiace", "noah", "minivan")
    ),
    SUV_JEEP_CHANDER(
        VehicleCategory.CARS_SMALL, TravelDomain.ROAD, "🚙", "এসইউভি / জিপ / চাঁদের গাড়ি", 1.08f,
        listOf("চাঁদের গাড়ি", "চাঁদের গাড়ি", "প্রাডো", "পাজেরো", "অফ-রোড জিপ", "এসইউভি", "জিপ গাড়ি", "জিপ", "suv", "jeep", "pajero", "prado", "4x4")
    ),
    TAXI_CAB(
        VehicleCategory.CARS_SMALL, TravelDomain.ROAD, "🚕", "ট্যাক্সি ক্যাব", 1.14f,
        listOf("ট্যাক্সি ক্যাব", "ট্যাক্সি স্ট্যান্ড", "ট্যাক্সি", "ক্যাব", "taxi", "cab")
    ),

    // 4. মাঝারি ও বড় বাস
    LOCAL_BUS(
        VehicleCategory.BUSES, TravelDomain.ROAD, "🚌", "লোকাল সিটি বাস", 0.90f,
        listOf("লোকাল বাস", "সিটি বাস", "বাসে উঠলাম", "বাসে", "বাস", "local bus", "city bus", "bus")
    ),
    HIGHWAY_COACH_BUS(
        VehicleCategory.BUSES, TravelDomain.ROAD, "🚎", "দূরপাল্লার এসি কোচ বাস", 1.24f,
        listOf("স্লিপার বাস", "দূরপাল্লার বাস", "এসি বাস", "হানিফ", "গ্রিন লাইন", "এনা বাস", "কোচ", "coach", "highway bus", "sleeper bus", "ac bus")
    ),
    DOUBLE_DECKER_BUS(
        VehicleCategory.BUSES, TravelDomain.ROAD, "🚌", "বিআরটিসি ডাবল ডেকার বাস", 0.84f,
        listOf("ডাবল ডেকার", "দোতলা বাস", "বিআরটিসি বাস", "বিআরটিসি", "ট্যুরিস্ট বাস", "ওপেন-টপ বাস", "double decker", "brtc", "tourist bus")
    ),

    // 5. মালবাহী ও ভারী যানবাহন
    PICKUP_TRUCK(
        VehicleCategory.TRUCKS_HEAVY, TravelDomain.ROAD, "🛻", "পিকআপ ভ্যান", 0.98f,
        listOf("মিনি পিকআপ", "পিকআপ ভ্যান", "পিকআপ", "pickup truck", "pickup")
    ),
    CARGO_TRUCK(
        VehicleCategory.TRUCKS_HEAVY, TravelDomain.ROAD, "🚚", "মালবাহী বড় ট্রাক", 0.80f,
        listOf("মালবাহী ট্রাক", "বড় ট্রাক", "ডাম্প ট্রাক", "বালুর ট্রাক", "ট্রাক", "cargo truck", "delivery truck", "truck")
    ),
    COVERED_VAN(
        VehicleCategory.TRUCKS_HEAVY, TravelDomain.ROAD, "🚚", "কাভার্ড ভ্যান", 0.84f,
        listOf("কাভার্ড ভ্যান", "কুরিয়ার ভ্যান", "গার্মেন্টস কার্গো", "covered van", "box truck")
    ),
    OIL_TANKER_LORRY(
        VehicleCategory.TRUCKS_HEAVY, TravelDomain.ROAD, "🚛", "অয়েল ট্যাঙ্কার ও লরি", 0.74f,
        listOf("অয়েল ট্যাঙ্কার", "তেলবাহী লরি", "কন্টেইনার লরি", "ট্যাঙ্কার", "লরি", "oil tanker", "fuel tanker", "lorry", "container truck")
    ),
    TRACTOR_TILLER(
        VehicleCategory.TRUCKS_HEAVY, TravelDomain.ROAD, "🚜", "ট্রাক্টর ও পাওয়ার টিলার", 0.58f,
        listOf("পাওয়ার টিলার", "পাওয়ার টিলার", "ট্রাক্টর", "ট্র্যাক্টর", "tractor", "power tiller")
    ),

    // 6. রেল পরিবহন
    METRO_RAIL(
        VehicleCategory.RAIL, TravelDomain.RAIL, "🚇", "ঢাকা মেট্রোরেল", 1.32f,
        listOf("মেট্রোরেল", "ঢাকা মেট্রো", "উড়াল ট্র্যাক", "মেট্রো", "metro rail", "monorail", "mrt")
    ),
    INTERCITY_TRAIN(
        VehicleCategory.RAIL, TravelDomain.RAIL, "🚆", "আন্তঃনগর ও লোকাল ট্রেন", 1.15f,
        listOf("আন্তঃনগর ট্রেন", "লোকাল ট্রেন", "ট্রেন ছেড়ে", "রেলগাড়ি", "রেলগাড়ি", "ট্রেন", "intercity train", "train", "locomotive")
    ),

    // 7. নৌ পরিবহন ও নদীপথ
    ROWBOAT_DINGHY(
        VehicleCategory.WATER, TravelDomain.WATER, "🛶", "খেয়া ও ডিঙি নৌকা", 0.44f,
        listOf("ডিঙি নৌকা", "ডিঙ্গি নৌকা", "খেয়া নৌকা", "পালতোলা নৌকা", "মাঝি", "নৌকা", "rowboat", "dinghy", "canoe", "sailboat")
    ),
    ENGINE_TRAWLER_SPEEDBOAT(
        VehicleCategory.WATER, TravelDomain.WATER, "🚤", "ট্রলার ও স্পিডবোট", 1.12f,
        listOf("স্পিডবোট", "ইঞ্জিনচালিত ট্রলার", "মাছ ধরার ট্রলার", "শ্যালো নৌকা", "ট্রলার", "speedboat", "motorboat", "trawler")
    ),
    PASSENGER_LAUNCH(
        VehicleCategory.WATER, TravelDomain.WATER, "🚢", "যাত্রীবাহী বড় লঞ্চ", 0.62f,
        listOf("ডাবল-ডেকার লঞ্চ", "ত্রিতল লঞ্চ", "যাত্রীবাহী লঞ্চ", "বড় লঞ্চ", "লঞ্চ", "steamer", "launch")
    ),
    FERRY_BOAT(
        VehicleCategory.WATER, TravelDomain.WATER, "⛴️", "ফেরি (বাস-ট্রাক বহনকারী)", 0.50f,
        listOf("পাটুরিয়া ফেরি", "মাওয়া ফেরি", "রো-রো ফেরি", "ফেরি", "ferry")
    ),
    CARGO_SHIP_BULKHEAD(
        VehicleCategory.WATER, TravelDomain.WATER, "🚢", "কার্গো জাহাজ ও বাল্কহেড", 0.46f,
        listOf("বাল্কহেড", "বালু তোলার নৌকা", "কার্গো জাহাজ", "কন্টেইনার জাহাজ", "জাহাজ", "cargo ship", "bulkhead", "ship")
    ),

    // 8. আকাশ পরিবহন
    PASSENGER_AIRPLANE(
        VehicleCategory.AIR, TravelDomain.AIR, "✈️", "যাত্রীবাহী উড়োজাহাজ", 1.38f,
        listOf("বিমান বাংলাদেশ", "ইউএস-বাংলা", "উড়োজাহাজ", "বিমানে", "বিমান", "ফ্লাইট", "airplane", "flight", "plane", "takeoff", "landing")
    ),
    HELICOPTER(
        VehicleCategory.AIR, TravelDomain.AIR, "🚁", "হেলিকপ্টার", 1.05f,
        listOf("ভিআইপি হেলিকপ্টার", "হেলিকপ্টার", "চপার", "helicopter", "chopper")
    ),
    CAMERA_DRONE(
        VehicleCategory.AIR, TravelDomain.AIR, "🛸", "ক্যামেরা ড্রোন", 0.88f,
        listOf("ক্যামেরা ড্রোন", "কোয়াডকপ্টার", "ড্রোন", "drone", "quadcopter")
    ),

    // 9. বিশেষ ও জরুরি যানবাহন
    AMBULANCE(
        VehicleCategory.EMERGENCY, TravelDomain.ROAD, "🚑", "জরুরি অ্যাম্বুলেন্স", 1.26f,
        listOf("জরুরি অ্যাম্বুলেন্স", "অ্যাম্বুলেন্স", "এম্বুলেন্স", "ambulance")
    ),
    FIRE_TRUCK(
        VehicleCategory.EMERGENCY, TravelDomain.ROAD, "🚒", "ফায়ার সার্ভিসের গাড়ি", 1.18f,
        listOf("ফায়ার সার্ভিস", "ফায়ার সার্ভিস", "ফায়ার ট্রাক", "দমকল", "fire truck", "fire engine")
    ),
    POLICE_CAR_VAN(
        VehicleCategory.EMERGENCY, TravelDomain.ROAD, "🚓", "পুলিশের গাড়ি ও ভ্যান", 1.22f,
        listOf("পুলিশের ভ্যান", "পুলিশের গাড়ি", "পুলিশের গাড়ি", "পুলিশ ভ্যান", "পুলিশ গাড়ি", "পুলিশ কার", "police car", "police van", "patrol")
    ),
    GARBAGE_TRUCK(
        VehicleCategory.EMERGENCY, TravelDomain.ROAD, "🚛", "বর্জ্যবাহী / আবর্জনার গাড়ি", 0.68f,
        listOf("আবর্জনা ফেলার গাড়ি", "আবর্জনার গাড়ি", "বর্জ্যবাহী গাড়ি", "সিটি কর্পোরেশন গাড়ি", "ময়লার গাড়ি", "garbage truck", "waste truck")
    );
}

object VehicleTrafficCatalog {
    val ALL_VEHICLES: List<TrafficVehicleId> = TrafficVehicleId.entries

    private val sortedKeywords: List<Pair<String, TrafficVehicleId>> by lazy {
        TrafficVehicleId.entries
            .flatMap { v -> v.keywords.map { kw -> kw.lowercase() to v } }
            .sortedByDescending { it.first.length }
    }

    fun detectVehicle(text: String): TrafficVehicleId? {
        if (text.isBlank()) return null
        val lower = text.lowercase()
        for ((kw, v) in sortedKeywords) {
            if (com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, kw)) return v
        }
        return null
    }
}
