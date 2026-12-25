package com.example.graphics.scenes

/**
 * 9 Categories covering all 94 requested realistic vector landscape & place backdrops
 * for automatic slide-based audio script background switching.
 */
enum class SceneCategory(val titleBn: String) {
    VILLAGE_RURAL("গ্রাম ও গ্রামীণ প্রকৃতি"),
    CITY_URBAN("শহর ও আধুনিক স্থাপনা"),
    ROADS_BRIDGES("রাস্তাঘাট ও সেতু"),
    TERMINALS_PORTS("স্ট্যান্ড, টার্মিনাল ও বন্দর"),
    RIVERS_SEA_HAOR("নদী, সাগর ও হাওর"),
    MOUNTAINS_FORESTS("পাহাড় ও বনভূমি"),
    SHOPS_MARKETS("দোকানপাট ও বাজার"),
    LANDMARKS_WORLD("দেশ ও বিদেশের বিখ্যাত স্থান"),
    HOMES_INSTITUTIONS("বাড়িঘর ও প্রতিষ্ঠান")
}

enum class FallbackMood(val labelBn: String) {
    TECH("টেক স্টুডিও"),
    ISLAMIC("ইসলামিক থিম"),
    CAREER("ক্যারিয়ার থিম"),
    GENERAL("সাধারণ স্টুডিও")
}

enum class WorldSceneId(
    val category: SceneCategory,
    val titleBn: String,
    val titleEn: String,
    val keywords: List<String>
) {
    // 1. গ্রাম ও গ্রামীণ প্রকৃতি (12 scenes)
    MUDDY_VILLAGE_ROAD(
        SceneCategory.VILLAGE_RURAL,
        "মাটির কাঁচা রাস্তা",
        "Muddy Village Road",
        listOf("মাটির কাঁচা রাস্তা", "কাঁচা রাস্তা", "কাদা রাস্তা", "গ্রামের রাস্তা", "মাটির রাস্তা", "muddy village road", "dirt road")
    ),
    BAMBOO_BRIDGE(
        SceneCategory.VILLAGE_RURAL,
        "বাঁশের সাঁকো",
        "Bamboo Bridge",
        listOf("বাঁশের সাঁকো", "বাশের সাকো", "সাঁকো", "সাকো", "bamboo bridge")
    ),
    TIN_SHED_HOUSE(
        SceneCategory.VILLAGE_RURAL,
        "কুঁড়েঘর ও টিনের চালা ঘর",
        "Tin-shed Village House",
        listOf("কুঁড়েঘর", "কুড়েঘর", "টিনের ঘর", "টিনের চালা", "গ্রামের বাড়ি", "ছনের ঘর", "মাটির ঘর", "tin shed", "village hut")
    ),
    COURTYARD_GRANARY(
        SceneCategory.VILLAGE_RURAL,
        "উঠান ও ধানের গোলা",
        "Courtyard & Granary",
        listOf("উঠান", "ধানের গোলা", "গোলাঘর", "গোয়াল", "courtyard", "granary")
    ),
    BANYAN_TEA_STALL(
        SceneCategory.VILLAGE_RURAL,
        "গ্রামীণ বটতলা ও চায়ের দোকান",
        "Banyan Tree & Tea Stall",
        listOf("বটতলা", "বটগাছ", "চায়ের দোকান", "চায়ের দোকান", "টং দোকান", "চায়ের আড্ডা", "banyan tree", "tea stall", "tong")
    ),
    LUSH_PADDY_FIELD(
        SceneCategory.VILLAGE_RURAL,
        "সবুজ ধানক্ষেত ও সোনালি ফসল",
        "Lush Green Paddy Field",
        listOf("ধানক্ষেত", "সবুজ ধানক্ষেত", "সোনালি ফসল", "ফসলের মাঠ", "ধানের মাঠ", "কৃষি জমি", "নবান্ন", "paddy field", "rice field", "harvest")
    ),
    MUSTARD_FIELD(
        SceneCategory.VILLAGE_RURAL,
        "সরিষা ক্ষেত",
        "Mustard Field",
        listOf("সরিষা ক্ষেত", "সরিষার ক্ষেত", "সরিষা ফুল", "সরিষা", "mustard field")
    ),
    VEGETABLE_FARM(
        SceneCategory.VILLAGE_RURAL,
        "সবজি বাগান ও কৃষি খামার",
        "Vegetable Farm",
        listOf("সবজি বাগান", "কৃষি খামার", "সবজি ক্ষেত", "খামারবাড়ি", "সবজি চাষ", "বাগান", "vegetable farm", "agri farm")
    ),
    WINDING_VILLAGE_PATH(
        SceneCategory.VILLAGE_RURAL,
        "গ্রামীণ আঁকাবাঁকা মেঠোপথ",
        "Winding Village Path",
        listOf("মেঠোপথ", "আঁকাবাঁকা পথ", "গ্রামের মেঠোপথ", "আলপথ", "winding path", "village path")
    ),
    PALM_DATE_TREES(
        SceneCategory.VILLAGE_RURAL,
        "খেজুর ও তালগাছের সারি",
        "Palm & Date Trees",
        listOf("খেজুর গাছ", "তালগাছ", "তালের সারি", "খেজুরের রস", "palm tree", "date tree")
    ),
    MISTY_VILLAGE_MORNING(
        SceneCategory.VILLAGE_RURAL,
        "ভোরের কুয়াশাচ্ছন্ন গ্রাম",
        "Misty Village Morning",
        listOf("কুয়াশাচ্ছন্ন গ্রাম", "কুয়াশাচ্ছন্ন গ্রাম", "ভোরের গ্রাম", "শীতের সকাল", "কুয়াশা", "কুয়াশা", "misty morning", "foggy village")
    ),
    MOONLIT_VILLAGE_NIGHT(
        SceneCategory.VILLAGE_RURAL,
        "জ্যোৎস্না রাতের গ্রাম",
        "Moonlit Village Night",
        listOf("জ্যোৎস্না রাত", "চাঁদনী রাত", "রাতের গ্রাম", "জোনাকি", "জ্যোৎস্না", "moonlit", "village night", "firefly")
    ),

    // 2. শহর, নগর ও আধুনিক স্থাপনা (9 scenes)
    DHAKA_METRO_FLYOVER(
        SceneCategory.CITY_URBAN,
        "ঢাকা ফ্লাইওভার ও মেট্রোরেল",
        "Dhaka Metro Rail & Flyover",
        listOf("মেট্রোরেল", "ঢাকা মেট্রো", "ফ্লাইওভার", "উড়ালসড়ক", "উড়ালসড়ক", "ঢাকা শহর", "রাজধানী ঢাকা", "dhaka metro", "flyover")
    ),
    MODERN_SKYSCRAPERS(
        SceneCategory.CITY_URBAN,
        "গগনচুম্বী অট্টালিকা",
        "Modern Skyscrapers",
        listOf("গগনচুম্বী", "স্কাইস্ক্র্যাপার", "উঁচু ভবন", "অট্টালিকা", "বহুতল ভবন", "মডার্ন সিটি", "আধুনিক শহর", "skyscraper", "tower city")
    ),
    NEON_CITY_NIGHT(
        SceneCategory.CITY_URBAN,
        "রাতের আলোকোজ্জ্বল শহর",
        "Neon City Night",
        listOf("রাতের শহর", "আলোকোজ্জ্বল শহর", "নিয়ন শহর", "নিয়ন", "সিটি নাইট", "neon city", "city night")
    ),
    APARTMENT_COMPLEX(
        SceneCategory.CITY_URBAN,
        "আবাসিক এলাকা ও ফ্ল্যাট বাড়ি",
        "Modern Apartment Complex",
        listOf("আবাসিক এলাকা", "ফ্ল্যাট বাড়ি", "ফ্ল্যাট বাড়ি", "অ্যাপার্টমেন্ট", "হাউজিং", "ফ্ল্যাট", "apartment", "flat", "residential")
    ),
    CITY_PARK_LAKE(
        SceneCategory.CITY_URBAN,
        "পার্ক ও লেকভিউ ওয়াকওয়ে",
        "City Park & Lake",
        listOf("সিটি পার্ক", "লেকভিউ", "হাতিরঝিল", "ওয়াকওয়ে", "পার্ক", "লেক পার্ক", "city park", "lakeview", "walkway")
    ),
    CORPORATE_GLASS_BUILDING(
        SceneCategory.CITY_URBAN,
        "আধুনিক গ্লাস অফিস বিল্ডিং",
        "Corporate Glass Building",
        listOf("গ্লাস বিল্ডিং", "অফিস বিল্ডিং", "কর্পোরেট অফিস", "হেড অফিস", "কর্পোরেট", "glass building", "corporate office")
    ),
    CONFERENCE_ROOM(
        SceneCategory.CITY_URBAN,
        "কর্পোরেট মিটিং রুম",
        "Conference Room",
        listOf("মিটিং রুম", "কনফারেন্স রুম", "বোর্ডরুম", "বোর্ড মিটিং", "কনফারেন্স", "conference room", "meeting room")
    ),
    TECH_HUB_OFFICE(
        SceneCategory.CITY_URBAN,
        "আইটি পার্ক ও স্টার্টআপ অফিস",
        "Tech Hub Office",
        listOf("আইটি পার্ক", "স্টার্টআপ অফিস", "সফটওয়্যার অফিস", "টেক অফিস", "স্টার্টআপ", "হাই-টেক পার্ক", "tech hub", "startup office", "it park")
    ),
    BANK_BUILDING(
        SceneCategory.CITY_URBAN,
        "ব্যাংক ও আর্থিক প্রতিষ্ঠান",
        "Bank Building",
        listOf("ব্যাংক ভবন", "বাংলাদেশ ব্যাংক", "ব্যাংকের সামনে", "আর্থিক প্রতিষ্ঠান", "ব্যাংকিং ভবন", "ব্যাংক", "bank building", "central bank")
    ),

    // 3. রাস্তাঘাট, সেতু ও অবকাঠামো (10 scenes)
    FOUR_LANE_HIGHWAY(
        SceneCategory.ROADS_BRIDGES,
        "চার লেনের হাইওয়ে",
        "4-Lane Smooth Highway",
        listOf("চার লেন", "৪ লেন", "হাইওয়ে", "হাইওয়ে", "মহাসড়ক", "মহাসড়ক", "এক্সপ্রেসওয়ে", "এক্সপ্রেসওয়ে", "highway", "expressway", "4 lane")
    ),
    BROKEN_POTHOLE_ROAD(
        SceneCategory.ROADS_BRIDGES,
        "ভাঙাচোরা ও গর্তভরা রাস্তা",
        "Broken Pothole Road",
        listOf("ভাঙা রাস্তা", "ভাঙ্গা রাস্তা", "ভাঙাচোরা রাস্তা", "গর্তভরা রাস্তা", "খালখন্দ", "রাস্তার বেহাল দশা", "broken road", "pothole road")
    ),
    WATERLOGGED_MUDDY_ROAD(
        SceneCategory.ROADS_BRIDGES,
        "কাদামাটি ও পানিতে ডোবা রাস্তা",
        "Waterlogged Muddy Road",
        listOf("পানিতে ডোবা রাস্তা", "জলাবদ্ধতা", "জলাবদ্ধ রাস্তা", "ডুবে যাওয়া রাস্তা", "হাঁটু পানি", "কাদাপানি", "waterlogged", "flooded road")
    ),
    HILLY_ZIGZAG_ROAD(
        SceneCategory.ROADS_BRIDGES,
        "পাহাড়ি আঁকাবাঁকা সড়ক",
        "Hilly Zigzag Road",
        listOf("পাহাড়ি সড়ক", "পাহাড়ি সড়ক", "পাহাড়ি রাস্তা", "আঁকাবাঁকা সড়ক", "নীলগিরি রাস্তা", "hilly road", "zigzag road", "mountain road")
    ),
    BRICK_HERRINGBONE_ROAD(
        SceneCategory.ROADS_BRIDGES,
        "ইট বিছানো সলিং রাস্তা",
        "Brick Herringbone Road",
        listOf("সলিং রাস্তা", "ইট বিছানো", "ইটের রাস্তা", "এইচবিবি", "brick road", "herringbone")
    ),
    TRAFFIC_SIGNAL_INTERSECTION(
        SceneCategory.ROADS_BRIDGES,
        "জেব্রা ক্রসিং ও ট্রাফিক সিগন্যাল",
        "Traffic Signal Intersection",
        listOf("জেব্রা ক্রসিং", "ট্রাফিক সিগন্যাল", "সিগন্যাল মোড়", "ট্রাফিক মোড়", "জ্যাম", "যানজট", "traffic signal", "zebra crossing", "intersection")
    ),
    MEGA_RIVER_BRIDGE(
        SceneCategory.ROADS_BRIDGES,
        "পদ্মা সেতু ও বড় নদী সেতু",
        "Mega River Bridge",
        listOf("পদ্মা সেতু", "যমুনা সেতু", "বঙ্গবন্ধু সেতু", "বড় সেতু", "নদী সেতু", "সেতু", "ব্রিজ", "padma bridge", "mega bridge", "river bridge")
    ),
    UNDERPASS_TUNNEL(
        SceneCategory.ROADS_BRIDGES,
        "আন্ডারপাস ও টানেল",
        "Underpass Tunnel",
        listOf("আন্ডারপাস", "কর্ণফুলী টানেল", "টানেল", "সুড়ঙ্গ", "সুড়ঙ্গ", "underpass", "tunnel")
    ),
    FOOT_OVERBRIDGE(
        SceneCategory.ROADS_BRIDGES,
        "ওভারব্রিজ ও ফুটওভার ব্রিজ",
        "Foot Overbridge",
        listOf("ফুটওভার ব্রিজ", "ফুটওভার", "ওভারব্রিজ", "foot overbridge", "overbridge")
    ),
    RAILWAY_TRACK_CROSSING(
        SceneCategory.ROADS_BRIDGES,
        "রেললাইন ও লেভেল ক্রসিং",
        "Railway Track & Crossing",
        listOf("রেললাইন", "লেভেল ক্রসিং", "রেলগেট", "রেলক্রসিং", "railway track", "level crossing")
    ),

    // 4. যানবাহন স্ট্যান্ড, টার্মিনাল ও বন্দর (10 scenes)
    BUS_TERMINAL_COUNTER(
        SceneCategory.TERMINALS_PORTS,
        "বাস টার্মিনাল ও কাউন্টার",
        "Bus Terminal & Counter",
        listOf("বাস টার্মিনাল", "বাস স্ট্যান্ড", "বাস কাউন্টার", "টার্মিনাল", "বাসে", "গাবতলী", "সায়েদাবাদ", "bus terminal", "bus stand", "bus counter")
    ),
    CNG_AUTO_STAND(
        SceneCategory.TERMINALS_PORTS,
        "সিএনজি ও অটোরিকশা স্ট্যান্ড",
        "CNG & Auto Stand",
        listOf("সিএনজি স্ট্যান্ড", "অটোরিকশা স্ট্যান্ড", "অটো স্ট্যান্ড", "রিকশা স্ট্যান্ড", "সিএনজি", "অটোরিকশা", "cng stand", "auto stand")
    ),
    TRUCK_TERMINAL(
        SceneCategory.TERMINALS_PORTS,
        "ট্রাক স্ট্যান্ড ও কার্গো ইয়ার্ড",
        "Truck Terminal",
        listOf("ট্রাক স্ট্যান্ড", "ট্রাক টার্মিনাল", "কার্গো ইয়ার্ড", "কার্গো ইয়ার্ড", "ট্রাক", "পণ্য পরিবহন", "truck terminal", "cargo yard")
    ),
    RAILWAY_STATION_PLATFORM(
        SceneCategory.TERMINALS_PORTS,
        "রেলওয়ে স্টেশন ও প্ল্যাটফর্ম",
        "Railway Station Platform",
        listOf("রেলওয়ে স্টেশন", "রেলওয়ে স্টেশন", "রেলস্টেশন", "কমলাপুর", "ট্রেন স্টেশন", "প্ল্যাটফর্ম", "স্টেশন", "railway station", "train station", "platform")
    ),
    METRO_STATION(
        SceneCategory.TERMINALS_PORTS,
        "মেট্রোরেল স্টেশন",
        "Metro Station",
        listOf("মেট্রো স্টেশন", "মেট্রোরেল স্টেশন", "উত্তরা স্টেশন", "মিরপুর স্টেশন", "metro station")
    ),
    LAUNCH_TERMINAL(
        SceneCategory.TERMINALS_PORTS,
        "সদরঘাট লঞ্চ টার্মিনাল",
        "Launch Terminal",
        listOf("সদরঘাট", "লঞ্চ টার্মিনাল", "লঞ্চঘাট", "লঞ্চ ঘাট", "sadarghat", "launch terminal")
    ),
    FERRY_BOAT_GHAT(
        SceneCategory.TERMINALS_PORTS,
        "খেয়াঘাট ও নৌকা ঘাট",
        "Ferry & Boat Ghat",
        listOf("খেয়াঘাট", "খেয়াঘাট", "নৌকা ঘাট", "ফেরিঘাট", "ফেরি ঘাট", "ঘাটে", "ferry ghat", "boat ghat")
    ),
    SEAPORT_CONTAINERS(
        SceneCategory.TERMINALS_PORTS,
        "চট্টগ্রাম সমুদ্র বন্দর",
        "Seaport & Containers",
        listOf("সমুদ্র বন্দর", "চট্টগ্রাম বন্দর", "মোংলা বন্দর", "পায়রা বন্দর", "কন্টেইনার ইয়ার্ড", "কন্টেইনার", "বন্দর", "seaport", "container yard", "port")
    ),
    INTERNATIONAL_AIRPORT(
        SceneCategory.TERMINALS_PORTS,
        "আন্তর্জাতিক বিমানবন্দর ও রানওয়ে",
        "International Airport & Runway",
        listOf("আন্তর্জাতিক বিমানবন্দর", "বিমানবন্দর", "এয়ারপোর্ট", "এয়ারপোর্ট", "রানওয়ে", "রানওয়ে", "শাহজালাল", "airport", "runway", "flight")
    ),
    AIRPORT_LOUNGE(
        SceneCategory.TERMINALS_PORTS,
        "এয়ারপোর্ট লাউঞ্জ ও ইমিগ্রেশন",
        "Airport Lounge",
        listOf("এয়ারপোর্ট লাউঞ্জ", "এয়ারপোর্ট লাউঞ্জ", "ইমিগ্রেশন", "বোর্ডিং গেট", "লাউঞ্জ", "airport lounge", "immigration")
    ),

    // 5. নদী, সাগর, বিল-ঝিল ও জলরাশি (12 scenes)
    WIDE_FLOWING_RIVER(
        SceneCategory.RIVERS_SEA_HAOR,
        "উত্তাল পদ্মা-মেঘনা নদী",
        "Wide Flowing River",
        listOf("পদ্মা নদী", "মেঘনা নদী", "যমুনা নদী", "উত্তাল নদী", "বড় নদী", "নদীতে", "নদী", "river", "padma river", "meghna")
    ),
    SAILBOAT_TRAWLER_RIVER(
        SceneCategory.RIVERS_SEA_HAOR,
        "নদীতে পালতোলা নৌকা ও ট্রলার",
        "Sailboat & Trawler on River",
        listOf("পালতোলা নৌকা", "ট্রলার", "মাছ ধরার নৌকা", "নৌকা বাইচ", "নৌকা", "sailboat", "trawler")
    ),
    PASSENGER_LAUNCH_FERRY(
        SceneCategory.RIVERS_SEA_HAOR,
        "যাত্রীবাহী বড় লঞ্চ ও ফেরি",
        "Passenger Launch & Ferry",
        listOf("যাত্রীবাহী লঞ্চ", "বড় লঞ্চ", "লঞ্চ", "ফেরি", "passenger launch", "ferry")
    ),
    RIVER_EROSION_CHAR(
        SceneCategory.RIVERS_SEA_HAOR,
        "নদীর ভাঙন ও চর এলাকা",
        "River Erosion & Char",
        listOf("নদী ভাঙন", "নদীর ভাঙন", "ভাঙন এলাকা", "চর এলাকা", "নদীর চর", "river erosion", "char")
    ),
    SEA_BEACH_WAVES(
        SceneCategory.RIVERS_SEA_HAOR,
        "কক্সবাজার সমুদ্র সৈকত",
        "Sea Beach & Ocean Waves",
        listOf("কক্সবাজার", "সমুদ্র সৈকত", "সৈকত", "সাগর পাড়", "সাগরপাড়", "ঢেউ", "cox's bazar", "sea beach", "beach")
    ),
    DEEP_OCEAN_CARGO_SHIP(
        SceneCategory.RIVERS_SEA_HAOR,
        "গভীর সমুদ্র ও জাহাজ",
        "Deep Ocean & Cargo Ship",
        listOf("গভীর সমুদ্র", "কার্গো জাহাজ", "বড় জাহাজ", "সমুদ্রে", "সমুদ্র", "সাগর", "মহাসাগর", "ocean", "cargo ship", "deep sea")
    ),
    CORAL_ISLAND(
        SceneCategory.RIVERS_SEA_HAOR,
        "প্রবাল দ্বীপ ও নারকেল বাগান",
        "Coral Island",
        listOf("প্রবাল দ্বীপ", "সেন্টমার্টিন", "সেন্ট মার্টিন", "নারকেল জিঞ্জিরা", "দ্বীপ", "island", "saint martin", "coral island")
    ),
    SUNSET_BEACH(
        SceneCategory.RIVERS_SEA_HAOR,
        "সূর্যাস্তের সমুদ্র তীর",
        "Sunset Beach",
        listOf("সূর্যাস্তের সমুদ্র", "কুয়াকাটা", "কুয়াকাটা", "সূর্যাস্ত", "সন্ধ্যার সমুদ্র", "sunset beach", "kuakata", "sunset")
    ),
    HAOR_SWAMP_FOREST(
        SceneCategory.RIVERS_SEA_HAOR,
        "টাঙ্গুয়ার হাওর ও জলমগ্ন বন",
        "Haor & Swamp Forest",
        listOf("টাঙ্গুয়ার হাওর", "টাঙ্গুয়ার হাওর", "রাতারগুল", "জলমগ্ন বন", "হাওর", "হাওড়ে", "haor", "swamp forest", "ratargul")
    ),
    WATER_LILY_BEEL(
        SceneCategory.RIVERS_SEA_HAOR,
        "শাপলা ফোটা বিল",
        "Water Lily Wetland",
        listOf("শাপলা বিল", "শাপলা", "পদ্ম বিল", "বিল এলাকা", "জলাভূমি", "বিল", "water lily", "beel", "wetland")
    ),
    CALM_LAKE(
        SceneCategory.RIVERS_SEA_HAOR,
        "শান্ত লেক ও ঝিল",
        "Calm Lake",
        listOf("কাপ্তাই লেক", "শান্ত লেক", "লেক", "ঝিল", "দিঘি", "পুকুর", "calm lake", "lake", "pond")
    ),
    MOUNTAIN_WATERFALL(
        SceneCategory.RIVERS_SEA_HAOR,
        "পাহাড়ি ঝর্ণা ও ছড়া",
        "Mountain Waterfall & Stream",
        listOf("পাহাড়ি ঝর্ণা", "পাহাড়ি ঝরনা", "ঝর্ণা", "ঝরনা", "জলপ্রপাত", "ছড়া", "waterfall", "stream")
    ),

    // 6. পাহাড়, পর্বত ও বনভূমি (7 scenes)
    CLOUD_VALLEY_SAJEK(
        SceneCategory.MOUNTAINS_FORESTS,
        "মেঘে ঢাকা সাজেক উপত্যকা",
        "Cloud-covered Valley",
        listOf("সাজেক", "মেঘে ঢাকা", "মেঘের রাজ্য", "উপত্যকা", "নীলাচল", "বান্দরবান", "sajek", "cloud valley", "bandarban")
    ),
    GREEN_TEA_GARDEN(
        SceneCategory.MOUNTAINS_FORESTS,
        "সবুজ চা বাগান ও টিলা",
        "Green Tea Garden",
        listOf("চা বাগান", "সিলেট চা বাগান", "শ্রীমঙ্গল", "টিলা", "tea garden", "sreemangal", "sylhet")
    ),
    ROCKY_MOUNTAIN_PEAK(
        SceneCategory.MOUNTAINS_FORESTS,
        "পাথুরে পর্বতশৃঙ্গ",
        "Rocky Mountain Peak",
        listOf("পর্বতশৃঙ্গ", "পাথুরে পাহাড়", "পাহাড়ের চূড়া", "পাহাড়", "পাহাড়", "পর্বত", "mountain", "peak", "hill")
    ),
    SNOW_CAPPED_MOUNTAINS(
        SceneCategory.MOUNTAINS_FORESTS,
        "তুষারাবৃত হিমালয় পর্বত",
        "Snow-capped Mountains",
        listOf("হিমালয়", "হিমালয়", "এভারেস্ট", "তুষারাবৃত", "বরফ পাহাড়", "তুষার", "বরফ", "snow mountain", "himalaya", "everest")
    ),
    SUNDARBANS_MANGROVE(
        SceneCategory.MOUNTAINS_FORESTS,
        "সুন্দরবন ও ম্যানগ্রোভ বন",
        "Sundarbans Mangrove Forest",
        listOf("সুন্দরবন", "ম্যানগ্রোভ", "সুন্দরী গাছ", "বাঘের বন", "sundarbans", "mangrove")
    ),
    DEEP_RAINFOREST(
        SceneCategory.MOUNTAINS_FORESTS,
        "গহীন অরণ্য ও বন্যপ্রাণী",
        "Deep Rainforest",
        listOf("গহীন অরণ্য", "গভীর জঙ্গল", "বন্যপ্রাণী", "অরণ্য", "জঙ্গল", "বনভূমি", "বনের", "rainforest", "jungle", "forest")
    ),
    BAMBOO_SAL_FOREST(
        SceneCategory.MOUNTAINS_FORESTS,
        "বাঁশবাগান ও শালবন",
        "Bamboo & Sal Forest",
        listOf("বাঁশবাগান", "বাশবাগান", "শালবন", "গজারি বন", "bamboo forest", "sal forest")
    ),

    // 7. দোকানপাট, বাজার ও শপিং মল (12 scenes)
    RURAL_HAAT_BAZAAR(
        SceneCategory.SHOPS_MARKETS,
        "গ্রামীণ হাট-বাজার",
        "Rural Haat Bazaar",
        listOf("হাট-বাজার", "হাট বাজার", "গ্রামের বাজার", "সাপ্তাহিক হাট", "হাটে", "হাট", "haat", "rural market", "village bazaar")
    ),
    VEGETABLE_FISH_MARKET(
        SceneCategory.SHOPS_MARKETS,
        "কাঁচাবাজার ও মাছের বাজার",
        "Vegetable & Fish Market",
        listOf("কাঁচাবাজার", "কাচাবাজার", "মাছের বাজার", "সবজি বাজার", "মাংসের দোকান", "বাজারে", "বাজার", "fish market", "vegetable market", "bazaar")
    ),
    GROCERY_STORE(
        SceneCategory.SHOPS_MARKETS,
        "মুদি দোকান",
        "Grocery Store",
        listOf("মুদি দোকান", "মুদির দোকান", "মদি দোকান", "মুদি", "দোকানে", "দোকান", "grocery", "kirana", "shop")
    ),
    PHARMACY_STORE(
        SceneCategory.SHOPS_MARKETS,
        "ফার্মেসি ও ওষুধের দোকান",
        "Pharmacy",
        listOf("ফার্মেসি", "ফার্মেসী", "ওষুধের দোকান", "মেডিকেল স্টোর", "ওষুধ", "pharmacy", "medicine shop")
    ),
    MOBILE_GADGET_STORE(
        SceneCategory.SHOPS_MARKETS,
        "মোবাইল ও গ্যাজেট শপ",
        "Mobile & Gadget Store",
        listOf("মোবাইল শপ", "মোবাইলের দোকান", "গ্যাজেট শপ", "কম্পিউটার দোকান", "ইলেকট্রনিক্স দোকান", "mobile shop", "gadget store")
    ),
    SALON_PARLOR(
        SceneCategory.SHOPS_MARKETS,
        "সেলুন ও বিউটি পার্লার",
        "Salon & Parlor",
        listOf("সেলুন", "বিউটি পার্লার", "পার্লার", "চুল কাটা", "salon", "parlor", "barber")
    ),
    AUTO_REPAIR_GARAGE(
        SceneCategory.SHOPS_MARKETS,
        "মোটরসাইকেল ও গাড়ির গ্যারেজ",
        "Auto Repair Garage",
        listOf("গ্যারেজ", "ওয়ার্কশপ", "ওয়ার্কশপ", "মেকানিক", "সার্ভিসিং সেন্টার", "মোটরসাইকেল গ্যারেজ", "garage", "repair shop", "workshop")
    ),
    MODERN_SHOPPING_MALL(
        SceneCategory.SHOPS_MARKETS,
        "আধুনিক শপিং মল",
        "Modern Shopping Mall",
        listOf("শপিং মল", "যমুনা ফিউচার", "বসুন্ধরা সিটি", "মল", "এসকেলেটর", "shopping mall", "mall")
    ),
    SUPERMARKET_AISLES(
        SceneCategory.SHOPS_MARKETS,
        "সুপারশপ ও ডিপার্টমেন্টাল স্টোর",
        "Supermarket Aisles",
        listOf("সুপারশপ", "সুপারমার্কেট", "ডিপার্টমেন্টাল স্টোর", "স্বপ্ন", "আগোরা", "supermarket", "supershop")
    ),
    CLOTHING_FASHION_STORE(
        SceneCategory.SHOPS_MARKETS,
        "কাপড়ের মার্কেট ও বুটিক শপ",
        "Clothing & Fashion Store",
        listOf("কাপড়ের মার্কেট", "কাপড়ের দোকান", "বুটিক শপ", "ফ্যাশন হাউজ", "শোরুম", "গার্মেন্টস", "clothing store", "boutique", "fashion")
    ),
    RESTAURANT_CAFE(
        SceneCategory.SHOPS_MARKETS,
        "রেস্টুরেন্ট ও কফি শপ",
        "Restaurant & Cafe",
        listOf("রেস্টুরেন্ট", "রেস্তোরাঁ", "কফি শপ", "ক্যাফে", "হোটেল", "খাবারের দোকান", "restaurant", "cafe", "coffee shop")
    ),
    STREET_FOOD_CART(
        SceneCategory.SHOPS_MARKETS,
        "ফাস্টফুড ও স্ট্রিট ফুড কার্ট",
        "Street Food Cart",
        listOf("স্ট্রিট ফুড", "ফুড কার্ট", "ফাস্টফুড", "ফুচকা", "চটপটি", "ভ্যানগাড়ি খাবার", "street food", "food cart", "fast food")
    ),
    STARTUP_EMPTY_SHOP(
        SceneCategory.SHOPS_MARKETS,
        "শুরুর খালি দোকান ও স্টার্টআপ",
        "Empty Startup Shop",
        listOf("খালি দোকান", "ছোট দোকান", "শুরুর দোকান", "নতুন দোকান", "স্টার্টআপ দোকান", "মাকড়সার জাল", "সাইনবোর্ড লাগানো", "empty shop", "startup shop")
    ),
    CLOSED_SHUTTER_LOSS_SHOP(
        SceneCategory.SHOPS_MARKETS,
        "বন্ধ দোকান ও লোকসানের শাটার",
        "Closed Shutter Loss Shop",
        listOf("বন্ধ দোকান", "শাটার বন্ধ", "তালাবদ্ধ দোকান", "লোকসান", "ব্যবসায় লোকসান", "ব্যবসায় লোকসান", "দেউলিয়া", "দেউলিয়া", "closed shutter", "business loss")
    ),
    WHOLESALE_BAZAAR_WAREHOUSE(
        SceneCategory.SHOPS_MARKETS,
        "পাইকারি বাজার ও গোডাউন",
        "Wholesale Bazaar & Warehouse",
        listOf("পাইকারি বাজার", "গোডাউন", "গুদাম", "মালামাল", "হোলসেল", "wholesale market", "warehouse")
    ),
    CROWDED_SHOWROOM_FACTORY(
        SceneCategory.SHOPS_MARKETS,
        "জমজমাট শোরুম ও কারখানা",
        "Crowded Showroom & Factory",
        listOf("জমজমাট ব্যবসা", "জমজমাট দোকান", "আধুনিক শোরুম", "বড় শোরুম", "বড় শোরুম", "কারখানা", "ফ্যাক্টরি", "ক্রেতার লাইন", "crowded showroom", "factory")
    ),
    BUSINESS_FORMULA_EXPLAINER(
        SceneCategory.SHOPS_MARKETS,
        "সাফল্যের সূত্র ও গ্রোথ গাইড",
        "Business Formula Explainer",
        listOf("সাফল্যের সূত্র", "ব্যবসার টিপস", "গ্রোথ গাইড", "বিজনেস ফর্মুলা", "লাভ-ক্ষতি", "বিনিয়োগ সূত্র", "business formula", "growth guide")
    ),

    // 8. দেশ ও বিদেশের বিখ্যাত স্থান (12 scenes)
    NATIONAL_PARLIAMENT(
        SceneCategory.LANDMARKS_WORLD,
        "জাতীয় সংসদ ভবন",
        "National Parliament",
        listOf("জাতীয় সংসদ", "জাতীয় সংসদ", "সংসদ ভবন", "পার্লামেন্ট", "parliament", "songshod")
    ),
    SHAHEED_MINAR(
        SceneCategory.LANDMARKS_WORLD,
        "কেন্দ্রীয় শহীদ মিনার",
        "Shaheed Minar",
        listOf("শহীদ মিনার", "একুশে ফেব্রুয়ারি", "ভাষা আন্দোলন", "shaheed minar", "21 february")
    ),
    NATIONAL_MEMORIAL(
        SceneCategory.LANDMARKS_WORLD,
        "জাতীয় স্মৃতিসৌধ",
        "National Memorial",
        listOf("জাতীয় স্মৃতিসৌধ", "জাতীয় স্মৃতিসৌধ", "স্মৃতিসৌধ", "সাভার স্মৃতিসৌধ", "national memorial", "smriti soudho")
    ),
    LALBAGH_AHSAN_MANZIL(
        SceneCategory.LANDMARKS_WORLD,
        "লালবাগ কেল্লা ও আহসান মঞ্জিল",
        "Historical Forts & Palaces",
        listOf("লালবাগ কেল্লা", "লালবাগ", "আহসান মঞ্জিল", "রাজপ্রাসাদ", "জমিদার বাড়ি", "জমিদার বাড়ি", "lalbagh", "ahsan manzil", "palace")
    ),
    MAKKAH_MADINAH(
        SceneCategory.LANDMARKS_WORLD,
        "মক্কা ও মদিনা শরীফ",
        "Makkah & Madinah",
        listOf("মক্কা", "মদিনা", "কাবা শরীফ", "কাবা", "হজ", "ওমরাহ", "মসজিদুল হারাম", "নববী", "makkah", "madinah", "kaaba", "hajj", "umrah")
    ),
    DUBAI_SKYLINE_DESERT(
        SceneCategory.LANDMARKS_WORLD,
        "দুবাই বুর্জ খলিফা ও মরুভূমি",
        "Dubai Skyline & Desert",
        listOf("দুবাই", "বুর্জ খলিফা", "মরুভূমি", "আরব আমিরাত", "আবুধাবি", "dubai", "burj khalifa", "desert")
    ),
    LONDON_BIG_BEN(
        SceneCategory.LANDMARKS_WORLD,
        "লন্ডন বিগ বেন ও টেমস নদী",
        "London Cityscape",
        listOf("লন্ডন", "বিগ বেন", "টেমস", "যুক্তরাজ্য", "ইংল্যান্ড", "london", "big ben", "uk")
    ),
    NEW_YORK_TIMES_SQUARE(
        SceneCategory.LANDMARKS_WORLD,
        "নিউইয়র্ক টাইমস স্কয়ার",
        "New York Times Square",
        listOf("নিউইয়র্ক", "নিউইয়র্ক", "টাইমস স্কয়ার", "টাইমস স্কয়ার", "আমেরিকা", "যুক্তরাষ্ট্র", "new york", "times square", "usa")
    ),
    PARIS_EIFFEL_TOWER(
        SceneCategory.LANDMARKS_WORLD,
        "প্যারিস আইফেল টাওয়ার",
        "Paris Eiffel Tower",
        listOf("প্যারিস", "আইফেল টাওয়ার", "আইফেল টাওয়ার", "ফ্রান্স", "ইউরোপ", "paris", "eiffel tower", "france")
    ),
    KL_TWIN_TOWERS(
        SceneCategory.LANDMARKS_WORLD,
        "মালয়েশিয়া টুইন টাওয়ার",
        "Kuala Lumpur Twin Towers",
        listOf("মালয়েশিয়া", "মালয়েশিয়া", "টুইন টাওয়ার", "টুইন টাওয়ার", "কুয়ালালামপুর", "কুয়ালালামপুর", "malaysia", "twin towers", "petronas")
    ),
    SINGAPORE_MARINA_BAY(
        SceneCategory.LANDMARKS_WORLD,
        "সিঙ্গাপুর মেরিনা বে",
        "Singapore Marina Bay",
        listOf("সিঙ্গাপুর", "মেরিনা বে", "singapore", "marina bay")
    ),
    MIDDLE_EAST_CONSTRUCTION(
        SceneCategory.LANDMARKS_WORLD,
        "সৌদি ও মধ্যপ্রাচ্যের কর্মক্ষেত্র",
        "Middle East Workplace",
        listOf("সৌদি আরব", "সৌদি", "মধ্যপ্রাচ্য", "কাতার", "ওমান", "কুয়েত", "বাহরাইন", "প্রবাসী", "কনস্ট্রাকশন সাইট", "saudi", "middle east", "construction")
    ),

    // 9. বাড়িঘর, প্রতিষ্ঠান ও বিশেষ স্থান (10 scenes)
    LUXURY_DUPLEX_HOUSE(
        SceneCategory.HOMES_INSTITUTIONS,
        "বিলাসবহুল ডুপ্লেক্স বাড়ি",
        "Luxury Duplex House",
        listOf("ডুপ্লেক্স বাড়ি", "ডুপ্লেক্স বাড়ি", "ডুপ্লেক্স", "বিলাসবহুল বাড়ি", "বিলাসবহুল বাড়ি", "কোটিপতির বাড়ি", "কোটিপতির বাড়ি", "গুলশানের বাড়ি", "গুলশানের বাড়ি", "গুলশান", "বনানী", "বড় বাড়ি", "বড় বাড়ি", "ম্যাংশন", "ভিলা", "luxury house", "duplex", "villa", "mansion")
    ),
    MANSION_GATE_SECURITY(
        SceneCategory.HOMES_INSTITUTIONS,
        "বাড়ির গেট ও দারোয়ান",
        "Mansion Gate & Security",
        listOf("বাড়ির গেট", "বাড়ির গেট", "মেন গেট", "প্রধান গেট", "দারোয়ান", "দারোয়ান", "গেটকিপার", "দরজা বন্ধ", "মুখের ওপর দরজা", "গেট দিয়ে", "গেট দিয়ে", "সদর দরজা", "mansion gate", "security gate", "guard booth")
    ),
    LUXURY_DRAWING_ROOM_PARTY(
        SceneCategory.HOMES_INSTITUTIONS,
        "বিলাসবহুল ড্রয়িং রুম ও পার্টি",
        "Luxury Drawing Room Party",
        listOf("বিলাসবহুল ড্রয়িং", "বিলাসবহুল ড্রইং", "ড্রয়িং রুমে বসে", "ড্রইং রুমে বসে", "পার্টি করছেন", "বন্ধুর সাথে পার্টি", "ধনীর বাড়ি", "ধনীর বাড়ি", "কোটিপতি চাচা", "পার্টি রুম", "luxury drawing room", "mansion party", "rich party")
    ),
    MIDDLE_CLASS_LIVING_ROOM(
        SceneCategory.HOMES_INSTITUTIONS,
        "ড্রয়িং রুম ও বসার ঘর",
        "Middle-class Living Room",
        listOf("ড্রয়িং রুম", "ড্রইং রুম", "ড্রয়িংরুম", "ড্রইংরুম", "বসার ঘর", "লিভিং রুম", "পারিবারিক আড্ডা", "living room", "drawing room")
    ),
    DINING_TABLE_FLOOR_MAT(
        SceneCategory.HOMES_INSTITUTIONS,
        "খাবার টেবিল ও পাটি",
        "Dining Table & Floor Mat",
        listOf("খাবার টেবিল", "ডাইনিং টেবিল", "ভাতের থালা", "একসাথে খাওয়া", "একসাথে খাওয়া", "পাটি", "রাতের খাবার", "দুপুরের খাবার", "dining table", "floor mat", "eating together")
    ),
    BEDROOM_STUDY_DESK(
        SceneCategory.HOMES_INSTITUTIONS,
        "বেডরুম ও স্টাডি টেবিল",
        "Bedroom & Study Desk",
        listOf("বেডরুম", "শোয়ার ঘর", "পড়ার টেবিল", "স্টাডি টেবিল", "রুমের ভেতর", "ঘরে বসে", "bedroom", "study desk", "study table")
    ),
    SICKBED_BEDROOM(
        SceneCategory.HOMES_INSTITUTIONS,
        "অসুস্থের বিছানা ও মশারি",
        "Sickbed Bedroom & Mosquito Net",
        listOf("অসুস্থের বিছানা", "রোগীর বিছানা", "শয্যাশায়ী", "শয্যাশায়ী", "মশারি", "জ্বর", "অসুস্থ বাবা", "অসুস্থ মা", "sickbed", "mosquito net")
    ),
    MODERN_RURAL_KITCHEN(
        SceneCategory.HOMES_INSTITUTIONS,
        "রান্নাঘর ও মাটির চুলা",
        "Modern & Rural Kitchen",
        listOf("রান্নাঘর", "কিচেন", "মাটির চুলা", "গ্যাসের চুলা", "রান্না", "চুলা", "kitchen", "cooking", "clay stove")
    ),
    CITY_APARTMENT_BALCONY(
        SceneCategory.HOMES_INSTITUTIONS,
        "শহরের ফ্ল্যাট ও বারান্দা",
        "City Apartment & Balcony",
        listOf("ফ্ল্যাটের বারান্দা", "ব্যালকনি", "শহরের ফ্ল্যাট", "বারান্দা", "balcony", "apartment balcony")
    ),
    BROKEN_OLD_HOUSE(
        SceneCategory.HOMES_INSTITUTIONS,
        "ভাঙাচোরা জরাজীর্ণ ঘর",
        "Broken Old House",
        listOf("ভাঙা ঘর", "জরাজীর্ণ ঘর", "পুরাতন ঘর", "ভাঙা বাড়ি", "টিনের ভাঙা ঘর", "broken house", "old house", "ruined house")
    ),
    EDUCATIONAL_CAMPUS(
        SceneCategory.HOMES_INSTITUTIONS,
        "স্কুল, কলেজ ও বিশ্ববিদ্যালয়",
        "Educational Campus",
        listOf("বিশ্ববিদ্যালয়", "বিশ্ববিদ্যালয়", "ক্যাম্পাস", "কলেজ", "স্কুল", "বিদ্যালয়", "শিক্ষাপ্রতিষ্ঠান", "school", "college", "university", "campus")
    ),
    MOSQUE_MADRASA(
        SceneCategory.HOMES_INSTITUTIONS,
        "মসজিদ ও মাদ্রাসা প্রাঙ্গণ",
        "Mosque & Madrasa",
        listOf("মসজিদ", "মাদ্রাসা", "মাদরাসা", "নামাজ", "ইসলামিক", "mosque", "madrasa", "masjid")
    ),
    PRAYER_ROOM_JAYNAMAZ(
        SceneCategory.HOMES_INSTITUTIONS,
        "জায়নামাজ ও দোয়ার ঘর",
        "Prayer Room & Jaynamaz",
        listOf("জায়নামাজ", "জায়নামাজ", "মোনাজাত", "দোয়ার ঘর", "দোয়ার ঘর", "তসবিহ", "নামাজের ঘর", "jaynamaz", "prayer room", "dua")
    ),
    HOSPITAL_CLINIC(
        SceneCategory.HOMES_INSTITUTIONS,
        "হাসপাতাল ও আইসিইউ",
        "Hospital & ICU",
        listOf("হাসপাতালের বারান্দা", "পিজি হাসপাতাল", "কিডনি অপারেশন", "কিডনি", "হাসপাতাল", "আইসিইউ", "ডাক্তারের চেম্বার", "স্যালাইন", "জরুরি বিভাগ", "ক্লিনিক", "মেডিকেল কলেজ", "ডাক্তারখানা", "চিকিৎসা", "hospital", "clinic", "icu")
    ),
    SALISH_COURTYARD(
        SceneCategory.HOMES_INSTITUTIONS,
        "পারিবারিক ও গ্রাম্য সালিশ",
        "Family & Village Salish",
        listOf("পারিবারিক সালিশ", "গ্রাম্য সালিশ", "সালিশ", "বিচার", "মুরুব্বি", "পঞ্চায়েত", "পঞ্চায়েত", "salish", "arbitration")
    ),
    GRAVEYARD_REFLECTION(
        SceneCategory.HOMES_INSTITUTIONS,
        "কবরস্থান ও স্মৃতিচারণ",
        "Graveyard Reflection",
        listOf("কবরস্থান", "কবর", "জানাজা", "স্মৃতিচারণ", "graveyard", "cemetery", "memorial reflection")
    ),
    DARK_RAINY_ALLEY(
        SceneCategory.HOMES_INSTITUTIONS,
        "অন্ধকার গলি ও রহস্যময় রাত",
        "Dark Rainy Alley",
        listOf("অন্ধকার গলি", "রহস্যময় রাত", "রহস্যময় রাত", "অচেনা গলি", "রাতের রাস্তা", "নির্জন রাস্তা", "গলি থেকে", "গলি", "dark alley", "rainy alley", "mystery night")
    ),
    POLICE_COURT(
        SceneCategory.HOMES_INSTITUTIONS,
        "থানা ও আদালত প্রাঙ্গণ",
        "Police Station & Court",
        listOf("আদালত", "হাইকোর্ট", "সুপ্রিম কোর্ট", "জজকোর্ট", "থানা", "পুলিশ স্টেশন", "মামলা", "কোর্ট", "police station", "court")
    ),
    UNION_UPAZILA_OFFICE(
        SceneCategory.HOMES_INSTITUTIONS,
        "ইউনিয়ন পরিষদ ও উপজেলা কমপ্লেক্স",
        "Local Govt Office",
        listOf("ইউনিয়ন পরিষদ", "ইউনিয়ন পরিষদ", "উপজেলা কমপ্লেক্স", "উপজেলা অফিস", "সরকারি অফিস", "পৌরসভা", "union parishad", "upazila office")
    ),
    POND_GHAT(
        SceneCategory.VILLAGE_RURAL,
        "পুকুর ঘাট ও সিঁড়ি",
        "Village Pond Ghat",
        listOf("পুকুর ঘাট", "পুকুরপাড়", "পুকুরপাড়", "পুকুরের ঘাট", "পুকুরে", "পুকুর", "pond ghat", "village pond")
    ),
    SLUM_AREA(
        SceneCategory.CITY_URBAN,
        "বস্তি এলাকা ও সরু গলি",
        "Slum Area",
        listOf("বস্তি এলাকা", "বস্তি", "ঝুপড়ি", "ঝুপড়ি", "টিনের বস্তি", "slum area", "slum")
    ),
    ROOFTOP_TERRACE(
        SceneCategory.CITY_URBAN,
        "বাড়ির ছাদ ও পানির ট্যাংক",
        "Rooftop Terrace",
        listOf("বাড়ির ছাদ", "বাড়ির ছাদ", "ছাদের ওপর", "ছাদে", "rooftop terrace", "rooftop")
    ),
    INSIDE_BUS_TRAIN(
        SceneCategory.TERMINALS_PORTS,
        "চলন্ত বাস ও ট্রেনের ভেতর",
        "Inside Bus / Train",
        listOf("বাসের ভেতর", "বাসের ভিতর", "ট্রেনের ভেতর", "ট্রেনের ভিতর", "চলন্ত বাস", "চলন্ত ট্রেন", "inside bus", "inside train")
    ),
    JAIL_PRISON(
        SceneCategory.HOMES_INSTITUTIONS,
        "জেলখানা ও হাজতখানা",
        "Jail & Prison Cell",
        listOf("জেলখানা", "হাজতখানা", "কারাগার", "হাজত", "জেল", "লোহার শিক", "prison", "jail cell", "lockup")
    ),
    TV_NEWS_STUDIO(
        SceneCategory.CITY_URBAN,
        "টিভি নিউজ স্টুডিও",
        "TV News Studio",
        listOf("টিভি স্টুডিও", "নিউজ স্টুডিও", "লাইভ নিউজ", "সংবাদ স্টুডিও", "tv studio", "news studio", "newsroom")
    ),
    TEMPLE_CHURCH(
        SceneCategory.HOMES_INSTITUTIONS,
        "মন্দির ও গির্জা",
        "Temple & Church",
        listOf("মন্দির", "পূজা", "পুরোহিত", "গির্জা", "ফাদার", "চার্চ", "temple", "church")
    ),
    VILLAGE_FAIR_MELA(
        SceneCategory.VILLAGE_RURAL,
        "গ্রামীণ মেলা ও নাগরদোলা",
        "Village Fair (Mela)",
        listOf("গ্রামীণ মেলা", "বৈশাখী মেলা", "নাগরদোলা", "মেলায়", "মেলায়", "মেলা", "village fair", "mela", "carnival")
    ),
    WEDDING_COMMUNITY_HALL(
        SceneCategory.HOMES_INSTITUTIONS,
        "বিয়ের বাড়ি ও কমিউনিটি সেন্টার",
        "Wedding Community Hall",
        listOf("বিয়ের বাড়ি", "বিয়ের বাড়ি", "কমিউনিটি সেন্টার", "বিয়ের স্টেজ", "বিয়ের আসর", "বিয়ে", "বিয়ে", "wedding hall", "community center")
    ),
    POLLING_CENTER_SCENE(
        SceneCategory.HOMES_INSTITUTIONS,
        "ভোটকেন্দ্র ও ব্যালট বক্স",
        "Election Polling Center",
        listOf("ভোটকেন্দ্র", "পোলিং বুথ", "ব্যালট বক্স", "ভোটারদের লাইন", "ভোট দিতে", "polling center", "ballot box")
    ),
    DATA_ANALYTICS_ROOM(
        SceneCategory.CITY_URBAN,
        "ডেটা অ্যানালিটিক্স কন্ট্রোল রুম",
        "Data Analytics Room",
        listOf("ডেটা অ্যানালিটিক্স", "ড্যাশবোর্ড", "পরিসংখ্যান", "সার্ভার রুম", "analytics", "dashboard", "data room", "statistics")
    ),
    FINANCE_STOCK_EXCHANGE(
        SceneCategory.CITY_URBAN,
        "শেয়ারবাজার ও ফিন্যান্স হল",
        "Finance & Stock Exchange",
        listOf("শেয়ারবাজার", "শেয়ারবাজার", "স্টক মার্কেট", "ট্রেডিং", "মুদ্রাস্ফীতি", "stock exchange", "trading", "inflation")
    ),
    MODERN_LIBRARY(
        SceneCategory.HOMES_INSTITUTIONS,
        "আধুনিক লাইব্রেরি ও গবেষণা কেন্দ্র",
        "Modern Library",
        listOf("লাইব্রেরি", "পাঠাগার", "বইমেলা", "বই পড়া", "বই পড়া", "library", "bookstore", "study room")
    ),
    SCIENCE_LAB(
        SceneCategory.HOMES_INSTITUTIONS,
        "বিজ্ঞান ও প্রযুক্তি ল্যাবরেটরি",
        "Science Laboratory",
        listOf("ল্যাবরেটরি", "গবেষণাগার", "বিজ্ঞান ল্যাব", "টেস্টটিউব", "মাইক্রোস্কোপ", "পরীক্ষাগার", "science lab", "laboratory", "chemistry", "biotech")
    ),
    PODCAST_RECORDING_STUDIO(
        SceneCategory.CITY_URBAN,
        "পডকাস্ট ও ভয়েস স্টুডিও",
        "Podcast Studio",
        listOf("পডকাস্ট", "রেকর্ডিং স্টুডিও", "ভয়েসওভার", "ভয়েসওভার", "মাইক্রোফোন", "রেডিও স্টুডিও", "podcast", "recording studio", "voiceover", "radio")
    ),
    ECOMMERCE_DELIVERY_HUB(
        SceneCategory.SHOPS_MARKETS,
        "ই-কমার্স ও পার্সেল ডেলিভারি হাব",
        "E-Commerce Delivery Hub",
        listOf("ই-কমার্স", "অনলাইন দোকান", "অনলাইন স্টোর", "ই-কমার্স স্টোর", "পার্সেল", "ডেলিভারি হাব", "কুরিয়ার", "কুরিয়ার", "ওয়্যারহাউস", "অনলাইন অর্ডার", "ecommerce", "online store", "online shop", "parcel", "delivery hub", "warehouse", "courier")
    ),
    SPORTS_STADIUM_NIGHT(
        SceneCategory.CITY_URBAN,
        "রাতের ফ্লাডলাইট স্টেডিয়াম",
        "Floodlit Stadium Night",
        listOf("ফ্লাডলাইট স্টেডিয়াম", "ক্রিকেট ম্যাচ", "ফুটবল ম্যাচ", "খেলাধুলা", "গ্যালারি", "stadium night", "cricket match", "football match", "tournament")
    ),
    SOLAR_GREEN_ENERGY(
        SceneCategory.MOUNTAINS_FORESTS,
        "সৌরবিদ্যুৎ ও সবুজ জ্বালানি মাঠ",
        "Solar & Green Energy",
        listOf("সৌরবিদ্যুৎ", "সোলার প্যানেল", "সবুজ জ্বালানি", "বায়ু বিদ্যুৎ", "নবায়নযোগ্য", "solar panel", "green energy", "renewable", "wind turbine")
    ),
    // 10. CASHFLOW (ক্যাশফ্লো): Business, Online Income, AI Tools, Marketing & SEO (12 scenes)
    CASHFLOW_EMERALD_STUDIO(
        SceneCategory.CITY_URBAN,
        "ক্যাশফ্লো এমারাল্ড স্টুডিও",
        "Cashflow Emerald Studio",
        listOf("ক্যাশফ্লো স্টুডিও", "এমারাল্ড স্টুডিও", "বিজনেস স্টুডিও", "cashflow studio", "emerald studio")
    ),
    STARTUP_PITCH_STAGE(
        SceneCategory.CITY_URBAN,
        "স্টার্টআপ পিচ স্টেজ",
        "Startup Pitch Stage",
        listOf("পিচ স্টেজ", "স্টার্টআপ স্টেজ", "ডেমো ডে", "বিনিয়োগ পিচ", "pitch stage", "startup stage", "demo day", "investor pitch")
    ),
    AI_AUTOMATION_LAB(
        SceneCategory.CITY_URBAN,
        "এআই অটোমেশন ল্যাব",
        "AI Automation Lab",
        listOf("এআই ল্যাব", "অটোমেশন ল্যাব", "প্রম্পট ল্যাব", "এআই স্টুডিও", "ai lab", "automation lab", "prompt lab", "ai studio")
    ),
    SEO_WAR_ROOM(
        SceneCategory.CITY_URBAN,
        "এসইও ওয়ার রুম ও র‍্যাংকিং",
        "SEO War Room",
        listOf("এসইও রুম", "এসইও ওয়ার রুম", "এসইও ওয়ার রুম", "র‍্যাংকিং রুম", "কীওয়ার্ড রুম", "seo room", "seo war room", "ranking room")
    ),
    MARKETING_AD_AGENCY(
        SceneCategory.CITY_URBAN,
        "ডিজিটাল মার্কেটিং এজেন্সি",
        "Marketing Ad Agency",
        listOf("মার্কেটিং এজেন্সি", "অ্যাড এজেন্সি", "ডিজিটাল এজেন্সি", "ক্যাম্পেইন রুম", "marketing agency", "ad agency", "ads room")
    ),
    DROPSHIPPING_HUB(
        SceneCategory.SHOPS_MARKETS,
        "ড্রপশিপিং ও ফুলফিলমেন্ট হাব",
        "Dropshipping Hub",
        listOf("ড্রপশিপিং হাব", "ড্রপশিপিং", "প্যাকিং রুম", "ফুলফিলমেন্ট", "dropshipping hub", "fulfillment hub", "packing room")
    ),
    FREELANCING_HOME_STUDIO(
        SceneCategory.HOMES_INSTITUTIONS,
        "ফ্রিল্যান্সিং হোম ডেস্ক",
        "Freelancing Home Studio",
        listOf("ফ্রিল্যান্সিং ডেস্ক", "হোম অফিস", "ওয়ার্কস্টেশন", "ওয়ার্কস্টেশন", "রিমোট ডেস্ক", "freelance desk", "home studio", "workstation")
    ),
    YOUTUBE_CREATOR_DESK(
        SceneCategory.CITY_URBAN,
        "ইউটিউব ক্রিয়েটর স্টুডিও",
        "YouTube Creator Desk",
        listOf("ইউটিউব স্টুডিও", "ক্রিয়েটর ডেস্ক", "ক্রিয়েটর ডেস্ক", "ভিডিও স্টুডিও", "youtube studio", "creator desk", "creator studio")
    ),
    POD_PRINT_WORKSHOP(
        SceneCategory.SHOPS_MARKETS,
        "প্রিন্ট-অন-ডিমান্ড ওয়ার্কশপ",
        "POD Print Workshop",
        listOf("প্রিন্ট ওয়ার্কশপ", "টি-শার্ট প্রিন্টিং", "প্রিন্ট অন ডিমান্ড", "pod workshop", "print shop", "apparel print")
    ),
    MICRO_BUSINESS_CART(
        SceneCategory.SHOPS_MARKETS,
        "কম পুঁজির ক্ষুদ্র ব্যবসা / কার্ট",
        "Micro Business Cart",
        listOf("ফুড কার্ট", "ক্ষুদ্র ব্যবসা", "কম পুঁজির দোকান", "ছোট দোকান", "food cart", "micro shop", "small stall", "street cart")
    ),
    PROFIT_LOSS_ACCOUNTING(
        SceneCategory.CITY_URBAN,
        "লাভ-ক্ষতি ও ROI হিসাব রুম",
        "Profit & Loss Accounting",
        listOf("হিসাব রুম", "লাভ ক্ষতির হিসাব", "লাভ-ক্ষতির হিসাব", "ফিন্যান্স রুম", "আরওআই রুম", "accounting room", "roi room", "profit loss room")
    ),
    SAAS_REMOTE_TEAM(
        SceneCategory.CITY_URBAN,
        "রিমোট সাস ও ডেভ টিম রুম",
        "SaaS Remote Team",
        listOf("সাস অফিস", "রিমোট টিম", "ডেভ রুম", "টিম কল", "saas office", "remote team", "dev room", "startup team")
    );
}

object WorldSceneCatalog {

    val ALL_SCENES: List<WorldSceneId> = WorldSceneId.entries

    // Pre-sorted keyword entries (longest first) so specific phrases always win
    private val sortedKeywords: List<Pair<String, WorldSceneId>> by lazy {
        WorldSceneId.entries
            .flatMap { scene -> scene.keywords.map { kw -> kw.lowercase() to scene } }
            .sortedByDescending { it.first.length }
    }

    /**
     * Detects the most specific landscape/place scene from a slide's Bengali or English text.
     * Returns null when no explicit place is mentioned so the app can use its dynamic fallback.
     */
    fun detectScene(text: String): WorldSceneId? {
        if (text.isBlank()) return null
        val lower = text.lowercase()
        for ((kw, scene) in sortedKeywords) {
            if (com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, kw)) {
                return scene
            }
        }
        return null
    }

    /**
     * Auto-detects Day / Afternoon / Night lighting mood from Bengali/English script text.
     */
    fun detectLighting(text: String): com.example.data.SceneLighting {
        val lower = text.lowercase()
        return when {
            listOf("রাত", "রাত্রি", "গভীর রাত", "অন্ধকার", "চাঁদনী", "চাঁদের আলো", "জোনাকি", "মধ্যরাত", "night", "midnight", "dark", "moonlit").any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) } ->
                com.example.data.SceneLighting.NIGHT
            listOf("বিকেল", "সন্ধ্যা", "গোধূলি", "সূর্যাস্ত", "বিকাল", "afternoon", "evening", "sunset", "dusk", "golden hour").any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) } ->
                com.example.data.SceneLighting.AFTERNOON
            listOf("সকাল", "ভোর", "দুপুর", "দিনে", "দিনের", "রোদ", "morning", "noon", "daylight", "daytime", "sunny").any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) } ->
                com.example.data.SceneLighting.DAY
            else -> com.example.data.SceneLighting.AUTO
        }
    }

    /**
     * Detects fallback category mood when a slide has no explicit location keyword.
     */
    fun detectFallbackMood(text: String): FallbackMood {
        val lower = text.lowercase()
        return when {
            listOf("আল্লাহ", "ইসলাম", "কুরআন", "হাদিস", "রমজান", "ঈদ", "দোয়া", "দোয়া", "জান্নাত", "islam", "quran", "ramadan").any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) } ->
                FallbackMood.ISLAMIC
            listOf("ক্যারিয়ার", "ক্যারিয়ার", "স্কিল", "ফ্রিল্যান্সিং", "চাকরি", "আয়", "ইনকাম", "সফলতা", "বিজনেস", "মার্কেটিং", "এসইও", "ক্যাশফ্লো", "career", "skill", "income", "freelance", "seo", "marketing", "business", "cashflow").any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) } ->
                FallbackMood.CAREER
            listOf("এআই", "অ্যাপ", "কোড", "ওয়েবসাইট", "ওয়েবসাইট", "মোবাইল", "বিকাশ", "নগদ", "হ্যাক", "সফটওয়্যার", "tech", "ai", "cyber", "hack", "app").any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) } ->
                FallbackMood.TECH
            else -> FallbackMood.GENERAL
        }
    }
}
