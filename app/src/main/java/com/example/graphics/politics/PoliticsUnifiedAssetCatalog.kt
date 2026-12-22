package com.example.graphics.politics

import com.example.graphics.TechIconMotion

/**
 * Organized 11-folder Bangladesh Politics, Leadership, Civic Engagement & History asset catalog.
 * Neutral editorial/educational vector graphics designed as pure add-on modules without modifying
 * any existing app files or features.
 */
enum class PoliticsFolder(
    val folderName: String,
    val titleBn: String,
    val topHex: Int,
    val bottomHex: Int,
    val glowHex: Int,
    val rimHex: Int
) {
    CHARACTERS(
        folderName = "politics_characters/",
        titleBn = "সৎ ও আদর্শ চরিত্র",
        topHex = 0xFF047857.toInt(),
        bottomHex = 0xFF022C22.toInt(),
        glowHex = 0xFF34D399.toInt(),
        rimHex = 0xFFA7F3D0.toInt()
    ),
    CORRUPT_CHARS(
        folderName = "politics_corrupt_chars/",
        titleBn = "অসৎ ও সুবিধাবাদী চরিত্র",
        topHex = 0xFF991B1B.toInt(),
        bottomHex = 0xFF2B0A0A.toInt(),
        glowHex = 0xFFF87171.toInt(),
        rimHex = 0xFFFCA5A5.toInt()
    ),
    LEADER_ETHICS(
        folderName = "leader_ethics/",
        titleBn = "সৎ নেতার গুণাবলি",
        topHex = 0xFF0F766E.toInt(),
        bottomHex = 0xFF042F2E.toInt(),
        glowHex = 0xFF2DD4BF.toInt(),
        rimHex = 0xFFFDE047.toInt()
    ),
    BD_PARTY_SYMBOLS(
        folderName = "bd_party_symbols/",
        titleBn = "রাজনৈতিক দলের প্রতীক",
        topHex = 0xFF1E3A8A.toInt(),
        bottomHex = 0xFF0F172A.toInt(),
        glowHex = 0xFF60A5FA.toInt(),
        rimHex = 0xFFE2E8F0.toInt()
    ),
    PUBLIC_RALLY(
        folderName = "public_rally/",
        titleBn = "জনসভা ও ভাষণ",
        topHex = 0xFF1D4ED8.toInt(),
        bottomHex = 0xFF172554.toInt(),
        glowHex = 0xFF38BDF8.toInt(),
        rimHex = 0xFFBAE6FD.toInt()
    ),
    PUBLIC_INTERACTION(
        folderName = "public_interaction/",
        titleBn = "গণসংযোগ ও জনমত",
        topHex = 0xFFB45309.toInt(),
        bottomHex = 0xFF451A03.toInt(),
        glowHex = 0xFFFBBF24.toInt(),
        rimHex = 0xFFFEF08A.toInt()
    ),
    SOCIAL_DEVELOPMENT(
        folderName = "social_development/",
        titleBn = "উন্নয়ন ও সমাজসেবা",
        topHex = 0xFF15803D.toInt(),
        bottomHex = 0xFF052E16.toInt(),
        glowHex = 0xFF4ADE80.toInt(),
        rimHex = 0xFFDCFCE7.toInt()
    ),
    JULY_REVOLUTION(
        folderName = "july_revolution/",
        titleBn = "জুলাই গণঅভ্যুত্থান",
        topHex = 0xFFB91C1C.toInt(),
        bottomHex = 0xFF064E3B.toInt(),
        glowHex = 0xFFEF4444.toInt(),
        rimHex = 0xFFFEF08A.toInt()
    ),
    POLITICAL_CLASHES(
        folderName = "political_clashes/",
        titleBn = "অবরোধ ও সংঘর্ষ",
        topHex = 0xFFC2410C.toInt(),
        bottomHex = 0xFF431407.toInt(),
        glowHex = 0xFFFB923C.toInt(),
        rimHex = 0xFFFED7AA.toInt()
    ),
    LEGAL_CASES(
        folderName = "legal_cases/",
        titleBn = "মামলা ও কারাগার",
        topHex = 0xFF334155.toInt(),
        bottomHex = 0xFF0F172A.toInt(),
        glowHex = 0xFF94A3B8.toInt(),
        rimHex = 0xFFF8FAFC.toInt()
    ),
    REALITY_SPLIT(
        folderName = "political_reality_split/",
        titleBn = "দ্বিমুখী বাস্তবতা",
        topHex = 0xFF6D28D9.toInt(),
        bottomHex = 0xFF1E1B4B.toInt(),
        glowHex = 0xFFC084FC.toInt(),
        rimHex = 0xFFFDE047.toInt()
    )
}

enum class PoliticsAssetId {
    // 1. politics_characters/ (4)
    CHAR_HONEST_LEADER,
    CHAR_FEMALE_LEADER,
    CHAR_YOUTH_LEADER,
    CHAR_GRASSROOTS_WORKER,

    // 2. politics_corrupt_chars/ (4)
    CHAR_CORRUPT_LEADER,
    CHAR_EXTORTIONIST,
    CHAR_OPPORTUNIST,
    CHAR_VICTIM_CITIZEN,

    // 3. leader_ethics/ (7)
    ETHIC_HONESTY,
    ETHIC_ANTI_CORRUPTION,
    ETHIC_JUSTICE_EQUALITY,
    ETHIC_PATRIOTISM,
    ETHIC_SACRIFICE_SERVICE,
    ETHIC_KEEPING_PROMISE,
    ETHIC_HUMILITY,

    // 4. bd_party_symbols/ (10)
    SYM_BNP_PADDY,
    SYM_AL_BOAT,
    SYM_JAMAAT_SCALE,
    SYM_JP_PLOUGH,
    SYM_IAB_HANDFAN,
    SYM_NCP_SHAPLA,
    SYM_GOP_TRUCK,
    SYM_LDP_UMBRELLA,
    SYM_CPB_SICKLE,
    SYM_JASOD_TORCH,

    // 5. public_rally/ (5)
    RALLY_STAGE_PODIUM,
    RALLY_CROWD_AUDIENCE,
    RALLY_PEACEFUL_PROCESSION,
    RALLY_MEGAPHONE_CAMPAIGN,
    RALLY_BALLOT_BOX_VOTE,

    // 6. public_interaction/ (6)
    INTERACT_COURTYARD_MEETING,
    INTERACT_TEA_STALL,
    INTERACT_FARMERS_WORKERS,
    INTERACT_CARING_ELDERLY,
    INTERACT_DOOR_TO_DOOR,
    INTERACT_COMPLAINT_LISTENING,

    // 7. social_development/ (5)
    DEV_EDUCATION_SCHOOL,
    DEV_HEALTHCARE_CAMP,
    DEV_ROAD_INFRASTRUCTURE,
    DEV_DISASTER_RELIEF,
    DEV_DRUG_TERROR_FREE,

    // 8. july_revolution/ (5)
    JULY_RED_CLOTH_PROTEST,
    JULY_RAISED_FIST,
    JULY_ABU_SAYEED_TRIBUTE,
    JULY_GRAFFITI_WALL,
    JULY_MEMORIAL_CANDLES,

    // 9. political_clashes/ (4)
    CLASH_ROAD_BLOCKADE,
    CLASH_VEHICLE_ARSON,
    CLASH_TWO_PARTY,
    CLASH_POLICE_VS_PUBLIC,

    // 10. legal_cases/ (4)
    LEGAL_HANDCUFFS_ARREST,
    LEGAL_PRISON_BARS,
    LEGAL_COURT_GAVEL,
    LEGAL_FIR_CASE_FILE,

    // 11. political_reality_split/ (3)
    SPLIT_LIVE_VS_STREET,
    SPLIT_CHILD_ABROAD_VS_STREET,
    SPLIT_BEFORE_VS_AFTER_ELECTION
}

data class PoliticsAssetSpec(
    val id: PoliticsAssetId,
    val folder: PoliticsFolder,
    val badgeText: String,
    val motion: TechIconMotion,
    val isFullHeroPreferred: Boolean,
    val keywords: List<String>
)

object PoliticsUnifiedAssetCatalog {

    val allSpecs: List<PoliticsAssetSpec> = listOf(
        // ==================== 1. politics_characters/ ====================
        PoliticsAssetSpec(
            PoliticsAssetId.CHAR_HONEST_LEADER, PoliticsFolder.CHARACTERS, "সৎ নেতা", TechIconMotion.SHIELD_GLOW, true,
            listOf("সৎ নেতা", "আদর্শ নেতা", "জননেতা", "জনপ্রতিনিধি", "নেতৃত্ব", "মুজিব কোট", "সাদা পাঞ্জাবি", "honest leader", "ideal leader")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.CHAR_FEMALE_LEADER, PoliticsFolder.CHARACTERS, "নেত্রী", TechIconMotion.FLOAT_PULSE, true,
            listOf("নারী নেত্রী", "মহিলা নেত্রী", "নারী নেতৃত্ব", "female leader", "সুতি শাড়ি", "সুতি শাড়ি")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.CHAR_YOUTH_LEADER, PoliticsFolder.CHARACTERS, "যুব নেতা", TechIconMotion.BOUNCE_POP, true,
            listOf("তরুণ নেতা", "যুব সমাজ", "ছাত্র রাজনীতি", "নতুন প্রজন্ম", "যুব নেতা", "student leader", "youth leader")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.CHAR_GRASSROOTS_WORKER, PoliticsFolder.CHARACTERS, "কর্মী", TechIconMotion.WAVE_BEAT, true,
            listOf("তৃণমূল কর্মী", "রাজপথের কর্মী", "স্বেচ্ছাসেবক", "সমর্থক", "দলের কর্মী", "grassroots worker", "volunteer")
        ),

        // ==================== 2. politics_corrupt_chars/ ====================
        PoliticsAssetSpec(
            PoliticsAssetId.CHAR_CORRUPT_LEADER, PoliticsFolder.CORRUPT_CHARS, "দুর্নীতি", TechIconMotion.ALERT_SHAKE, true,
            listOf("অসৎ নেতা", "দুর্নীতিবাজ", "স্বার্থপর রাজনীতি", "লুটেরা নেতা", "টাকার ব্যাগ", "বিদেশি পাসপোর্ট", "corrupt leader")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.CHAR_EXTORTIONIST, PoliticsFolder.CORRUPT_CHARS, "চাঁদাবাজ", TechIconMotion.ALERT_SHAKE, true,
            listOf("চাঁদাবাজি", "চাঁদাবাজ", "চাঁদা", "দখলবাজ", "গডফাদার", "পাতি নেতা", "টেন্ডারবাজি", "extortionist", "mafia")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.CHAR_OPPORTUNIST, PoliticsFolder.CORRUPT_CHARS, "দলবদল", TechIconMotion.FLIP_3D, true,
            listOf("সুবিধাবাদী", "দলবদলকারী", "দলবদল", "ভণ্ড নেতা", "ভন্ড নেতা", "গিরগিটি চরিত্র", "দুই মুখো", "opportunist", "hypocrite")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.CHAR_VICTIM_CITIZEN, PoliticsFolder.CORRUPT_CHARS, "ভুক্তভোগী", TechIconMotion.FLOAT_PULSE, true,
            listOf("ভুক্তভোগী", "অসহায় জনগণ", "অসহায় জনগণ", "সাধারণ মানুষ", "দোকানদার", "ব্যবসায়ী", "ব্যবসায়ী", "victim citizen")
        ),

        // ==================== 3. leader_ethics/ ====================
        PoliticsAssetSpec(
            PoliticsAssetId.ETHIC_HONESTY, PoliticsFolder.LEADER_ETHICS, "সততা", TechIconMotion.SHIELD_GLOW, false,
            listOf("সততা", "স্বচ্ছতা", "পরিচ্ছন্ন রাজনীতি", "সৎ", "honesty", "transparency")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.ETHIC_ANTI_CORRUPTION, PoliticsFolder.LEADER_ETHICS, "ঘুষ ✗", TechIconMotion.ALERT_SHAKE, true,
            listOf("দুর্নীতিমুক্ত", "ঘুষকে না", "ঘুষ", "অন্যায়", "অন্যায়", "লুটপাট", "anti corruption", "no bribe")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.ETHIC_JUSTICE_EQUALITY, PoliticsFolder.LEADER_ETHICS, "ইনসাফ", TechIconMotion.SHIELD_GLOW, false,
            listOf("ন্যায়বিচার", "ন্যায়বিচার", "ইনসাফ", "সমতা", "অধিকার", "justice", "equality")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.ETHIC_PATRIOTISM, PoliticsFolder.LEADER_ETHICS, "দেশপ্রেম", TechIconMotion.SHIELD_GLOW, true,
            listOf("দেশপ্রেম", "দেশের স্বার্থ", "মাতৃভূমি", "স্বদেশ", "patriotism")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.ETHIC_SACRIFICE_SERVICE, PoliticsFolder.LEADER_ETHICS, "জনসেবা", TechIconMotion.WAVE_BEAT, false,
            listOf("জনসেবা", "ত্যাগ", "মানুষের কল্যাণ", "মানবতা", "সেবা", "sacrifice", "service")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.ETHIC_KEEPING_PROMISE, PoliticsFolder.LEADER_ETHICS, "ওয়াদা", TechIconMotion.BOUNCE_POP, false,
            listOf("ওয়াদা", "ওয়াদা", "প্রতিশ্রুতি", "সত্যবাদিতা", "সত্য", "বিশ্বাস", "শপথ", "promise")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.ETHIC_HUMILITY, PoliticsFolder.LEADER_ETHICS, "বিনয়", TechIconMotion.FLOAT_PULSE, true,
            listOf("নিরহংকার", "বিনয়", "বিনয়", "সাধারণ জীবনযাপন", "অহংকারহীন", "humility")
        ),

        // ==================== 4. bd_party_symbols/ ====================
        PoliticsAssetSpec(
            PoliticsAssetId.SYM_BNP_PADDY, PoliticsFolder.BD_PARTY_SYMBOLS, "ধান", TechIconMotion.WAVE_BEAT, false,
            listOf("বিএনপি", "bnp", "ধানের শীষ", "জাতীয়তাবাদী দল", "জাতীয়তাবাদী দল", "sheaf of paddy")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.SYM_AL_BOAT, PoliticsFolder.BD_PARTY_SYMBOLS, "নৌকা", TechIconMotion.FLOAT_PULSE, false,
            listOf("আওয়ামী লীগ", "আওয়ামী লীগ", "awami league", "নৌকা প্রতীক", "নৌকা মার্কা")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.SYM_JAMAAT_SCALE, PoliticsFolder.BD_PARTY_SYMBOLS, "পাল্লা", TechIconMotion.SHIELD_GLOW, false,
            listOf("জামায়াত", "জামায়াত", "জামায়াতে ইসলামী", "জামায়াতে ইসলামী", "jamaat", "দাঁড়িপাল্লা", "দাঁড়িপাল্লা")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.SYM_JP_PLOUGH, PoliticsFolder.BD_PARTY_SYMBOLS, "লাঙ্গল", TechIconMotion.ROCKET_GLIDE, false,
            listOf("জাতীয় পার্টি", "জাতীয় পার্টি", "জাপা", "লাঙ্গল", "jatiya party", "plough")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.SYM_IAB_HANDFAN, PoliticsFolder.BD_PARTY_SYMBOLS, "পাখা", TechIconMotion.WAVE_BEAT, false,
            listOf("ইসলামী আন্দোলন", "চরমোনাই", "হাতপাখা", "hand fan")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.SYM_NCP_SHAPLA, PoliticsFolder.BD_PARTY_SYMBOLS, "শাপলা", TechIconMotion.BOUNCE_POP, false,
            listOf("নাগরিক পার্টি", "জাতীয় নাগরিক পার্টি", "জাতীয় নাগরিক পার্টি", "নতুন দল", "ছাত্র-জনতা", "শাপলা প্রতীক", "ncp")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.SYM_GOP_TRUCK, PoliticsFolder.BD_PARTY_SYMBOLS, "ট্রাক", TechIconMotion.ROCKET_GLIDE, false,
            listOf("গণঅধিকার পরিষদ", "গণঅধিকার", "ট্রাক প্রতীক", "ট্রাক মার্কা")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.SYM_LDP_UMBRELLA, PoliticsFolder.BD_PARTY_SYMBOLS, "ছাতা", TechIconMotion.SHIELD_GLOW, false,
            listOf("এলডিপি", "ldp", "লিবারেল ডেমোক্রেটিক", "ছাতা প্রতীক", "ছাতা মার্কা")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.SYM_CPB_SICKLE, PoliticsFolder.BD_PARTY_SYMBOLS, "কাস্তে", TechIconMotion.SPIN_GEAR, false,
            listOf("সিপিবি", "cpb", "কমিউনিস্ট পার্টি", "বাম দল", "কাস্তে")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.SYM_JASOD_TORCH, PoliticsFolder.BD_PARTY_SYMBOLS, "মশাল", TechIconMotion.WAVE_BEAT, false,
            listOf("জাসদ", "মশাল", "সমাজতান্ত্রিক দল", "torch symbol")
        ),

        // ==================== 5. public_rally/ ====================
        PoliticsAssetSpec(
            PoliticsAssetId.RALLY_STAGE_PODIUM, PoliticsFolder.PUBLIC_RALLY, "জনসভা", TechIconMotion.WAVE_BEAT, true,
            listOf("জনসভার মঞ্চ", "জনসভা", "ডায়াস", "ডায়াস", "মঞ্চে ভাষণ", "ভাষণ", "পোডিয়াম", "পোডিয়াম", "rally stage", "podium")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.RALLY_CROWD_AUDIENCE, PoliticsFolder.PUBLIC_RALLY, "জনসমুদ্র", TechIconMotion.BOUNCE_POP, true,
            listOf("জনসমুদ্র", "বিশাল জনসভা", "হাজারো মানুষ", "শ্রোতা", "crowd", "audience")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.RALLY_PEACEFUL_PROCESSION, PoliticsFolder.PUBLIC_RALLY, "মিছিল", TechIconMotion.ROCKET_GLIDE, true,
            listOf("শান্তিপূর্ণ মিছিল", "মিছিল", "র‍্যালি", "র্যালি", "ফেস্টুন", "শোভাযাত্রা", "procession")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.RALLY_MEGAPHONE_CAMPAIGN, PoliticsFolder.PUBLIC_RALLY, "প্রচারণা", TechIconMotion.WAVE_BEAT, false,
            listOf("মাইকিং", "প্রচারণা", "হ্যান্ড মাইক", "নির্বাচনী প্রচারণা", "megaphone", "campaign")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.RALLY_BALLOT_BOX_VOTE, PoliticsFolder.PUBLIC_RALLY, "ভোট", TechIconMotion.BOUNCE_POP, true,
            listOf("ব্যালট বক্স", "ব্যালট বাক্স", "ব্যালট পেপার", "অমোচনীয় কালি", "অমোচনীয় কালি", "ভোট দেওয়া", "ভোট দেওয়া", "ভোটকেন্দ্র", "ballot box")
        ),

        // ==================== 6. public_interaction/ ====================
        PoliticsAssetSpec(
            PoliticsAssetId.INTERACT_COURTYARD_MEETING, PoliticsFolder.PUBLIC_INTERACTION, "বৈঠক", TechIconMotion.FLOAT_PULSE, true,
            listOf("উঠান বৈঠক", "উঠোন বৈঠক", "গ্রাম্য বৈঠক", "আলোচনা সভা", "courtyard meeting")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.INTERACT_TEA_STALL, PoliticsFolder.PUBLIC_INTERACTION, "আড্ডা", TechIconMotion.WAVE_BEAT, true,
            listOf("চায়ের দোকান", "চায়ের দোকান", "চায়ের দোকানে আড্ডা", "চায়ের দোকানে আড্ডা", "টং দোকান", "tea stall")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.INTERACT_FARMERS_WORKERS, PoliticsFolder.PUBLIC_INTERACTION, "শ্রমিক", TechIconMotion.SHIELD_GLOW, true,
            listOf("কৃষক ও শ্রমিক", "কৃষকের সাথে", "শ্রমিকের সাথে", "ফসলের মাঠ", "দিনমজুর", "কলকারখানা", "farmers workers")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.INTERACT_CARING_ELDERLY, PoliticsFolder.PUBLIC_INTERACTION, "প্রবীণ", TechIconMotion.FLOAT_PULSE, true,
            listOf("বয়স্ক", "বয়স্ক", "প্রবীণ", "মুরুব্বি", "অসুস্থ মানুষের খোঁজ", "খোঁজখবর", "কুশল বিনিময়", "কুশল বিনিময়")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.INTERACT_DOOR_TO_DOOR, PoliticsFolder.PUBLIC_INTERACTION, "গণসংযোগ", TechIconMotion.BOUNCE_POP, true,
            listOf("বাড়ি বাড়ি গিয়ে", "বাড়ি বাড়ি গিয়ে", "গণসংযোগ", "লিফলেট বিতরণ", "ডোর টু ডোর", "door to door")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.INTERACT_COMPLAINT_LISTENING, PoliticsFolder.PUBLIC_INTERACTION, "অভিযোগ", TechIconMotion.FLOAT_PULSE, false,
            listOf("অভিযোগ বক্স", "পরামর্শ বক্স", "অভিযোগ শোনা", "নোটপ্যাড", "complaint box", "listening ear")
        ),

        // ==================== 7. social_development/ ====================
        PoliticsAssetSpec(
            PoliticsAssetId.DEV_EDUCATION_SCHOOL, PoliticsFolder.SOCIAL_DEVELOPMENT, "শিক্ষা", TechIconMotion.SHIELD_GLOW, true,
            listOf("শিক্ষা ও স্কুল", "স্কুল উন্নয়ন", "স্কুল উন্নয়ন", "শিক্ষা প্রতিষ্ঠান", "বই কলম", "স্কুল ভবন", "education school")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.DEV_HEALTHCARE_CAMP, PoliticsFolder.SOCIAL_DEVELOPMENT, "স্বাস্থ্য", TechIconMotion.WAVE_BEAT, true,
            listOf("চিকিৎসা ও স্বাস্থ্যসেবা", "ফ্রি মেডিকেল ক্যাম্প", "মেডিকেল ক্যাম্প", "অ্যাম্বুলেন্স", "স্বাস্থ্যসেবা", "healthcare")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.DEV_ROAD_INFRASTRUCTURE, PoliticsFolder.SOCIAL_DEVELOPMENT, "অবকাঠামো", TechIconMotion.ROCKET_GLIDE, true,
            listOf("রাস্তাঘাট", "অবকাঠামো", "পাকা রাস্তা", "ব্রিজ", "সোলার স্ট্রিট লাইট", "উন্নয়নমূলক কাজ", "উন্নয়নমূলক কাজ", "infrastructure")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.DEV_DISASTER_RELIEF, PoliticsFolder.SOCIAL_DEVELOPMENT, "ত্রাণ", TechIconMotion.BOUNCE_POP, true,
            listOf("ত্রাণ বিতরণ", "ত্রাণ", "কম্বল বিতরণ", "বন্যার্ত", "শীতার্ত", "দুর্যোগে পাশে", "relief")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.DEV_DRUG_TERROR_FREE, PoliticsFolder.SOCIAL_DEVELOPMENT, "মাদক ✗", TechIconMotion.ALERT_SHAKE, false,
            listOf("মাদকমুক্ত", "সন্ত্রাসমুক্ত", "মাদক ও সন্ত্রাস", "মাদক", "সন্ত্রাস", "অস্ত্র নিষিদ্ধ")
        ),

        // ==================== 8. july_revolution/ ====================
        PoliticsAssetSpec(
            PoliticsAssetId.JULY_RED_CLOTH_PROTEST, PoliticsFolder.JULY_REVOLUTION, "জুলাই", TechIconMotion.WAVE_BEAT, true,
            listOf("লাল কাপড়", "লাল কাপড়", "প্রতিবাদী ছাত্র", "জুলাই আন্দোলন", "ছাত্র আন্দোলন", "গণঅভ্যুত্থান", "july movement")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.JULY_RAISED_FIST, PoliticsFolder.JULY_REVOLUTION, "প্রতিবাদ", TechIconMotion.BOUNCE_POP, true,
            listOf("মুষ্টিবদ্ধ হাত", "কোটা না মেধা", "বৈষম্যবিরোধী", "বৈষম্য বিরোধী", "স্লোগান", "raised fist")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.JULY_ABU_SAYEED_TRIBUTE, PoliticsFolder.JULY_REVOLUTION, "বীরত্ব", TechIconMotion.SHIELD_GLOW, true,
            listOf("আবু সাঈদ", "শহীদ আবু সাঈদ", "বীরত্বের প্রতীক", "বুক পেতে", "দুই হাত প্রসারিত", "abu sayeed")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.JULY_GRAFFITI_WALL, PoliticsFolder.JULY_REVOLUTION, "৩৬ জুলাই", TechIconMotion.FLIP_3D, true,
            listOf("দেয়াল লিখন", "দেয়াল লিখন", "গ্রাফিতি", "৩৬ জুলাই", "বিকল্প কে", "স্বাধীনতা দেয়াল", "graffiti", "36 july")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.JULY_MEMORIAL_CANDLES, PoliticsFolder.JULY_REVOLUTION, "শ্রদ্ধা", TechIconMotion.FLOAT_PULSE, true,
            listOf("শহীদ মিনার", "শ্রদ্ধাঞ্জলি", "মোমবাতি প্রজ্বলন", "রক্তাক্ত রাজপথ", "রাজপথের সংগ্রাম", "স্মৃতিস্তম্ভ", "শহীদদের শ্রদ্ধা")
        ),

        // ==================== 9. political_clashes/ ====================
        PoliticsAssetSpec(
            PoliticsAssetId.CLASH_ROAD_BLOCKADE, PoliticsFolder.POLITICAL_CLASHES, "অবরোধ", TechIconMotion.ALERT_SHAKE, true,
            listOf("অবরোধ", "হরতাল", "টায়ার জ্বালানো", "টায়ার জ্বালানো", "রাস্তা বন্ধ", "গাছের গুঁড়ি", "blockade", "hartal")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.CLASH_VEHICLE_ARSON, PoliticsFolder.POLITICAL_CLASHES, "ভাঙচুর", TechIconMotion.ALERT_SHAKE, true,
            listOf("অগ্নিসংযোগ", "ভাঙচুর", "বাসে আগুন", "আগুন", "গাড়ি ভাঙচুর", "গাড়ি ভাঙচুর", "vandalism", "arson")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.CLASH_TWO_PARTY, PoliticsFolder.POLITICAL_CLASHES, "সংঘর্ষ", TechIconMotion.ALERT_SHAKE, true,
            listOf("দুই দলের সংঘর্ষ", "মারামারি", "ধাওয়া পাল্টা ধাওয়া", "ধাওয়া পাল্টা ধাওয়া", "ধাওয়া-পাল্টা ধাওয়া", "লাঠিসোঁটা", "ইটপাটকেল", "party clash")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.CLASH_POLICE_VS_PUBLIC, PoliticsFolder.POLITICAL_CLASHES, "টিয়ারশেল", TechIconMotion.ALERT_SHAKE, true,
            listOf("পুলিশ ও জনগণের সংঘর্ষ", "পুলিশ জনগণ সংঘর্ষ", "টিয়ারশেল", "টিয়ারশেল", "জলকামান", "সাউন্ড গ্রেনেড", "water cannon", "police clash")
        ),

        // ==================== 10. legal_cases/ ====================
        PoliticsAssetSpec(
            PoliticsAssetId.LEGAL_HANDCUFFS_ARREST, PoliticsFolder.LEGAL_CASES, "গ্রেফতার", TechIconMotion.ALERT_SHAKE, false,
            listOf("হাতকড়া", "হাতকড়া", "গ্রেফতার", "আটক", "handcuffs", "arrest")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.LEGAL_PRISON_BARS, PoliticsFolder.LEGAL_CASES, "জেল", TechIconMotion.SHIELD_GLOW, true,
            listOf("জেল", "কারাগার", "জেলখানা", "লোহার শিক", "prison", "jail")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.LEGAL_COURT_GAVEL, PoliticsFolder.LEGAL_CASES, "আদালত", TechIconMotion.BOUNCE_POP, false,
            listOf("আদালত", "আদালতের হাতুড়ি", "আদালতের হাতুড়ি", "বিচারক", "রায়", "রায়", "court", "gavel")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.LEGAL_FIR_CASE_FILE, PoliticsFolder.LEGAL_CASES, "মামলা", TechIconMotion.FLIP_3D, true,
            listOf("মামলা", "মিথ্যা মামলা", "কেস", "fir", "এজাহার", "আইনি লড়াই", "আইনি লড়াই", "lawsuit")
        ),

        // ==================== 11. political_reality_split/ ====================
        PoliticsAssetSpec(
            PoliticsAssetId.SPLIT_LIVE_VS_STREET, PoliticsFolder.REALITY_SPLIT, "লাইভ vs", TechIconMotion.FLIP_3D, true,
            listOf("ফেসবুক লাইভ", "ঘরে বসে রাজনীতি", "কর্মী মরে", "নেতার ভাষণ", "এসি রুমে", "ac রুমে", "facebook live")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.SPLIT_CHILD_ABROAD_VS_STREET, PoliticsFolder.REALITY_SPLIT, "বৈষম্য", TechIconMotion.FLIP_3D, true,
            listOf("নেতার ছেলে বিদেশে", "কর্মীর ছেলে রাস্তায়", "কর্মীর ছেলে রাস্তায়", "রাজনীতির বলি", "লন্ডন", "কানাডা", "আমেরিকা", "বিদেশে সন্তান")
        ),
        PoliticsAssetSpec(
            PoliticsAssetId.SPLIT_BEFORE_VS_AFTER_ELECTION, PoliticsFolder.REALITY_SPLIT, "আগে/পরে", TechIconMotion.FLIP_3D, true,
            listOf("নির্বাচনের আগে", "নির্বাচনের পরে", "ভুলে যাওয়া", "ভুলে যাওয়া", "স্বার্থপরতা", "কালো গ্লাসের গাড়ি", "before after election")
        )
    )

    private val byId: Map<PoliticsAssetId, PoliticsAssetSpec> = allSpecs.associateBy { it.id }

    fun get(id: PoliticsAssetId): PoliticsAssetSpec = byId.getValue(id)

    /**
     * Strict hero matcher used by SlideCanvasRenderer to display rich full-width
     * vector scenes for characters, rallies, public engagement, July uprising, clashes,
     * legal scenarios, and split-screen reality commentary.
     */
    fun matchHero(rawText: String): PoliticsAssetSpec? {
        val norm = rawText.lowercase().replace("\u200C", "").replace("\u200D", "")
        if (norm.isBlank()) return null
        var best: PoliticsAssetSpec? = null
        var bestScore = 0
        for (spec in allSpecs) {
            if (!spec.isFullHeroPreferred) continue
            var score = 0
            for (kw in spec.keywords) {
                val k = kw.lowercase().replace("\u200C", "").replace("\u200D", "")
                if (norm.contains(k)) {
                    score += if (k.contains(' ')) 15 else if (k.length >= 6) 11 else 7
                }
            }
            if (score > bestScore) {
                bestScore = score
                best = spec
            }
        }
        return if (bestScore >= 7) best else null
    }
}
