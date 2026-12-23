package com.example.data

/**
 * 4-Way Semantic SFX Matcher covering ALL 11 SFX categories.
 * - Enforces Strict Islamic Guard (never mixes political/meme/comedy sounds into Islamic slides).
 * - Enforces Smart Anti-Repeat Rule (never selects the same SFX consecutively).
 */
object SemanticSfxMatcher {

    private val islamicKeywords = listOf(
        "ইসলাম", "নামাজ", "কোরআন", "কুরআন", "হাদিস", "মসজিদ", "হুজুর", "ইমাম", "আলেম",
        "ওয়াজ", "ওয়াজ", "দোয়া", "দোয়া", "রমজান", "রোজা", "ঈদ", "আল্লাহ", "নবী", "যাকাত",
        "হজ", "সুবহানাল্লাহ", "আলহামদুলিল্লাহ", "মাদ্রাসা", "মুফতি", "মাওলানা",
        "islam", "quran", "mosque", "namaz", "prayer", "imam", "ramadan", "eid", "dua", "hadith", "waz"
    )

    fun isIslamicText(lower: String): Boolean = islamicKeywords.any { lower.contains(it) }

    fun selectSfx(
        lower: String,
        movingProp: MovingPropType,
        hasPaymentBrand: Boolean,
        hasMoneyNumber: Boolean,
        hasPhoneOverlay: Boolean,
        hasForm: Boolean,
        isTwist: Boolean,
        ruleDefault: SfxCueType?,
        previousCue: SfxCueType?,
        slideIndex: Int
    ): SfxCueType {
        // STRICT ISLAMIC GUARD — never mix political/meme/comedy sounds into Islamic slides!
        if (isIslamicText(lower)) {
            val islamicCandidates = when {
                listOf("কোরআন", "কুরআন", "হাদিস", "বই", "পৃষ্ঠা", "quran", "hadith", "book").any { lower.contains(it) } ->
                    listOf(SfxCueType.PAGE_FLIP, SfxCueType.SOFT_ECHO_CHIME, SfxCueType.NASHEED_HUM)
                listOf("মসজিদ", "নামাজ", "ঈদ", "mosque", "prayer", "eid").any { lower.contains(it) } ->
                    listOf(SfxCueType.MOSQUE_AMBIENCE, SfxCueType.NASHEED_HUM, SfxCueType.WIND_CHIME)
                else -> SfxCatalog.ISLAMIC_POOL
            }
            return SfxCatalog.pickNonRepeating(islamicCandidates, previousCue, isIslamicContext = true)
        }

        val candidates = mutableListOf<SfxCueType>()

        fun addIf(kws: List<String>, vararg cues: SfxCueType) {
            if (kws.any { lower.contains(it) }) candidates.addAll(cues)
        }

        // Cat 11: Political & Rally Scenes
        addIf(
            listOf("নির্বাচন", "চেয়ারম্যান", "চেয়ারম্যান", "জনসভা", "মিছিল", "সমাবেশ", "ভোট", "মন্ত্রী", "এমপি", "নেতা", "মেয়র", "election", "rally", "vote", "chairman", "minister", "politician"),
            SfxCueType.MEGAPHONE_FEEDBACK, SfxCueType.RALLY_CHANT, SfxCueType.DRUM_BEAT
        )

        // Cat 9: Vehicles & Sirens (context-matched to moving prop & keywords)
        when (movingProp) {
            MovingPropType.POLICE_CAR -> candidates.addAll(listOf(SfxCueType.POLICE_SIREN, SfxCueType.CAR_HORN))
            MovingPropType.AMBULANCE -> candidates.addAll(listOf(SfxCueType.AMBULANCE_SIREN, SfxCueType.WARNING_THUD))
            MovingPropType.AIRPLANE -> candidates.addAll(listOf(SfxCueType.AIRPLANE_FLYBY, SfxCueType.FAST_WHOOSH))
            MovingPropType.HELICOPTER -> candidates.add(SfxCueType.HELICOPTER_BLADES)
            MovingPropType.TRAIN -> candidates.add(SfxCueType.TRAIN_HORN)
            MovingPropType.BOAT, MovingPropType.SHIP_LAUNCH -> candidates.addAll(listOf(SfxCueType.BOAT_HORN, SfxCueType.RIVER_FLOW))
            MovingPropType.BICYCLE -> candidates.add(SfxCueType.BICYCLE_BELL)
            MovingPropType.CAR, MovingPropType.BUS_METRO, MovingPropType.CNG -> candidates.addAll(listOf(SfxCueType.CAR_HORN, SfxCueType.ENGINE_START))
            MovingPropType.FIRE_TRUCK -> candidates.addAll(listOf(SfxCueType.POLICE_SIREN, SfxCueType.ALARM_CLOCK))
            MovingPropType.ROCKET -> candidates.addAll(listOf(SfxCueType.SPEED_RAMP, SfxCueType.EXPLOSION))
            else -> {}
        }
        addIf(listOf("পুলিশ", "থানা", "র‍্যাব", "গ্রেপ্তার", "মামলা", "police", "arrest", "siren"), SfxCueType.POLICE_SIREN, SfxCueType.VINE_BOOM)
        addIf(listOf("অ্যাম্বুলেন্স", "জরুরি", "হাসপাতাল", "ambulance", "emergency"), SfxCueType.AMBULANCE_SIREN)
        addIf(listOf("দুর্ঘটনা", "এক্সিডেন্ট", "ধাক্কা", "crash", "accident"), SfxCueType.CAR_CRASH, SfxCueType.TIRE_SCREECH)
        addIf(listOf("জ্যাম", "ট্রাফিক", "traffic", "jam"), SfxCueType.TRAFFIC_JAM, SfxCueType.CAR_HORN)
        addIf(listOf("হর্ন", "স্টার্ট", "ব্রেক", "horn", "engine"), SfxCueType.CAR_HORN, SfxCueType.ENGINE_START)

        // Cat 3: Money / Payment / bKash / Nagad / Rocket
        if (hasPaymentBrand || hasMoneyNumber) {
            candidates.addAll(listOf(SfxCueType.COIN_CHIME, SfxCueType.NOTIFICATION_DING, SfxCueType.CHIME))
        }
        addIf(listOf("টাকা", "বোনাস", "বিকাশ", "নগদ", "রকেট", "উপায়", "ব্যাংক", "আয়", "আয়", "লাভ", "বেতন", "bkash", "nagad", "rocket", "money", "bonus", "salary", "bank", "cash", "income"),
            SfxCueType.COIN_CHIME, SfxCueType.LEVEL_UP, SfxCueType.CHIME)

        // Cat 8: Animals & Birds
        addIf(listOf("গরু", "গাভী", "ষাঁড়", "cow"), SfxCueType.COW_MOO)
        addIf(listOf("সিংহ", "lion"), SfxCueType.LION_ROAR)
        addIf(listOf("বাঘ", "tiger"), SfxCueType.TIGER_GROWL)
        addIf(listOf("কুকুর", "dog"), SfxCueType.DOG_BARK)
        addIf(listOf("বিড়াল", "বিড়াল", "cat"), SfxCueType.CAT_MEOW)
        addIf(listOf("ঘোড়া", "ঘোড়া", "horse"), SfxCueType.HORSE_NEIGH)
        addIf(listOf("নেকড়ে", "wolf"), SfxCueType.WOLF_HOWL)
        addIf(listOf("ব্যাঙ", "frog"), SfxCueType.FROG_CROAK)
        addIf(listOf("মোরগ", "মুরগি", "rooster", "morning"), SfxCueType.ROOSTER_CROW)
        addIf(listOf("কাক", "crow"), SfxCueType.CROW_CAW)
        addIf(listOf("পেঁচা", "owl"), SfxCueType.OWL_HOOT)
        addIf(listOf("ঈগল", "eagle"), SfxCueType.EAGLE_SCREECH)
        addIf(listOf("পাখি", "দোয়েল", "কোকিল", "bird", "birds"), SfxCueType.BIRDS_CHIRP)

        // Cat 7: Nature & Weather
        addIf(listOf("বৃষ্টি", "বর্ষা", "rain"), SfxCueType.RAIN_FALLING, SfxCueType.THUNDERSTORM)
        addIf(listOf("বজ্রপাত", "ঝড়", "ঝড়", "বিদ্যুৎ", "thunder", "storm", "lightning"), SfxCueType.THUNDERSTORM, SfxCueType.LIGHTNING_CRACK)
        addIf(listOf("নদী", "পদ্মা", "মেঘনা", "river"), SfxCueType.RIVER_FLOW, SfxCueType.OCEAN_WAVES)
        addIf(listOf("সমুদ্র", "সাগর", "সৈকত", "ocean", "sea", "wave"), SfxCueType.OCEAN_WAVES)
        addIf(listOf("আগুন", "দাবানল", "fire", "flame"), SfxCueType.FIRE_CRACKLE)
        addIf(listOf("বিস্ফোরণ", "বোমা", "blast", "explosion"), SfxCueType.EXPLOSION, SfxCueType.CINEMATIC_BOOM)
        addIf(listOf("গ্রাম", "কৃষক", "ধান", "ফসল", "ক্ষেত", "সকাল", "village", "farmer", "morning"), SfxCueType.VILLAGE_MORNING, SfxCueType.BIRDS_CHIRP, SfxCueType.COW_MOO)
        addIf(listOf("রাত", "অন্ধকার", "night"), SfxCueType.NIGHT_CRICKETS, SfxCueType.OWL_HOOT)
        addIf(listOf("ঘড়ি", "সময়", "সময়", "মিনিট", "clock", "time", "countdown"), SfxCueType.CLOCK_TICK, SfxCueType.ALARM_CLOCK)
        addIf(listOf("বাতাস", "wind"), SfxCueType.WIND_BLOW, SfxCueType.HOWLING_WIND)

        // Cat 10: Action & Sports
        addIf(listOf("ক্রিকেট", "ছক্কা", "চার", "ব্যাট", "cricket", "bat"), SfxCueType.CRICKET_HIT, SfxCueType.STADIUM_ROAR)
        addIf(listOf("ফুটবল", "গোল", "football", "soccer", "goal"), SfxCueType.FOOTBALL_KICK, SfxCueType.REFEREE_WHISTLE, SfxCueType.STADIUM_ROAR)
        addIf(listOf("রেফারি", "বাঁশি", "whistle", "match", "খেলা"), SfxCueType.REFEREE_WHISTLE, SfxCueType.STADIUM_ROAR)
        addIf(listOf("বক্সিং", "রাউন্ড", "boxing", "fight"), SfxCueType.BOXING_BELL, SfxCueType.PUNCH)
        addIf(listOf("যুদ্ধ", "তলোয়ার", "sword", "war", "battle"), SfxCueType.SWORD_CLASH, SfxCueType.ARROW_WHOOSH)
        addIf(listOf("গুলি", "বন্দুক", "gun", "shoot"), SfxCueType.GUN_SHOT)
        addIf(listOf("লেজার", "সাই-ফাই", "laser", "robot"), SfxCueType.LASER_GUN, SfxCueType.SCIFI_BEEP)
        addIf(listOf("বিজয়", "বিজয়", "জয়", "জয়", "চ্যাম্পিয়ন", "পুরস্কার", "জিতে", "victory", "win", "champion", "trophy"),
            SfxCueType.VICTORY, SfxCueType.CROWD_CHEER, SfxCueType.APPLAUSE)

        // Cat 6: Human Voices & Crowd Reactions
        addIf(listOf("করতালি", "হাততালি", "অভিনন্দন", "applause", "clap", "congrats"), SfxCueType.APPLAUSE, SfxCueType.CROWD_CHEER)
        addIf(listOf("উল্লাস", "চিয়ার", "cheer", "celebrate"), SfxCueType.CROWD_CHEER, SfxCueType.VICTORY)
        addIf(listOf("প্রতারক", "ভিলেন", "চোর", "ডাকাত", "villain", "scammer", "thief"), SfxCueType.EVIL_LAUGH, SfxCueType.VINE_BOOM, SfxCueType.ERROR_BEEP)
        addIf(listOf("শিশু", "বাচ্চা", "baby", "kid"), SfxCueType.BABY_LAUGH)
        addIf(listOf("কান্না", "দুঃখ", "কষ্ট", "মারা", "শোক", "cry", "sad", "tears", "loss"), SfxCueType.CRY_SAD, SfxCueType.SIGH)
        addIf(listOf("চিৎকার", "ভয়", "ভয়", "আতঙ্ক", "scream", "fear", "horror"), SfxCueType.SCREAM, SfxCueType.HORROR_STINGER)
        addIf(listOf("হাঁট", "চলা", "পথ", "walk", "step", "footstep"), SfxCueType.FOOTSTEPS)
        addIf(listOf("ঘুম", "নাক", "sleep", "snore"), SfxCueType.SNORING)

        // Cat 5: Comedy, Cartoon & Funny
        addIf(listOf("হাসি", "হাসির", "মজার", "কমেডি", "জোকস", "funny", "laugh", "comedy", "joke", "haha"),
            SfxCueType.LAUGH, SfxCueType.RIMSHOT, SfxCueType.BOING)
        addIf(listOf("ফেইল", "ব্যর্থ", "লজ্জা", "fail", "oops", "awkward"), SfxCueType.SAD_TROMBONE, SfxCueType.CRICKET_CHIRP, SfxCueType.WAH_WAH)
        addIf(listOf("থাম", "টুইস্ট", "হঠাৎ", "scratch", "wait"), SfxCueType.RECORD_SCRATCH, SfxCueType.BOING)
        addIf(listOf("ভাঙ", "কাঁচ", "shatter", "glass", "break"), SfxCueType.GLASS_SHATTER, SfxCueType.BONK)

        // Cat 4: Warnings, Breaking News, Suspense & Twists
        addIf(listOf("সাবধান", "সতর্ক", "ব্রেকিং", "বিপদ", "স্ক্যাম", "প্রতারণা", "warning", "alert", "breaking", "scam", "fraud", "danger"),
            SfxCueType.VINE_BOOM, SfxCueType.CINEMATIC_BOOM, SfxCueType.WARNING_THUD)
        addIf(listOf("রহস্য", "গোপন", "অজানা", "mystery", "secret", "reveal"),
            SfxCueType.DRAMATIC_REVEAL, SfxCueType.DUN_DUN_DUN, SfxCueType.SUSPENSE_DRONE)
        addIf(listOf("রাগ", "ক্ষোভ", "প্রতিবাদ", "angry", "rage", "protest"), SfxCueType.ANGRY_BOOM, SfxCueType.BASS_DROP)
        addIf(listOf("হৃদস্পন্দন", "উত্তেজনা", "heartbeat", "tension"), SfxCueType.HEARTBEAT, SfxCueType.TENSION_BUILD)

        // Business Story SFX (Loss sigh, Idea pop/ding, Comeback/Success cash & uplifting cue)
        addIf(listOf("লোকসান", "ব্যবসায় ক্ষতি", "ব্যবসায় ক্ষতি", "দেউলিয়া", "দেউলিয়া", "বন্ধ দোকান", "bankrupt", "business loss"),
            SfxCueType.SIGH, SfxCueType.SAD_TROMBONE, SfxCueType.CRY_SAD)
        addIf(listOf("নতুন আইডিয়া", "নতুন আইডিয়া", "আইডিয়া", "আইডিয়া", "বুদ্ধি", "idea", "lightbulb", "breakthrough"),
            SfxCueType.NOTIFICATION_DING, SfxCueType.POP, SfxCueType.CHIME)
        addIf(listOf("ঘুরে দাঁড়ানো", "ঘুরে দাঁড়ানো", "কামব্যাক", "জমজমাট ব্যবসা", "comeback", "showroom"),
            SfxCueType.COIN_CHIME, SfxCueType.LEVEL_UP, SfxCueType.VICTORY)

        // Cat 3: UI, Quiz / Fact Check, Phone / Chat & Social CTAs
        addIf(listOf("ভুল", "নিষেধ", "না", "বন্ধ", "wrong", "error", "ban", "fake", "no"), SfxCueType.WRONG_BUZZ, SfxCueType.ERROR_BEEP)
        addIf(listOf("সঠিক", "সম্মতি", "হ্যাঁ", "নিশ্চিত", "সফল", "agree", "correct", "right", "approved", "yes", "verified"),
            SfxCueType.AGREE_RIGHT, SfxCueType.LEVEL_UP, SfxCueType.NOTIFICATION_DING)
        addIf(listOf("সাবস্ক্রাইব", "বেল", "ফলো", "subscribe", "follow"), SfxCueType.SUBSCRIBE_BELL, SfxCueType.LIKE_POP)
        addIf(listOf("লাইক", "শেয়ার", "শেয়ার", "কমেন্ট", "like", "share", "comment"), SfxCueType.LIKE_POP, SfxCueType.POP)
        addIf(listOf("মেসেজ", "চ্যাট", "হোয়াটসঅ্যাপ", "মেসেঞ্জার", "sms", "message", "chat", "whatsapp", "call"),
            SfxCueType.CHAT_TONE, SfxCueType.MESSAGE_SENT, SfxCueType.NOTIFICATION_DING)
        if (hasPhoneOverlay) candidates.addAll(listOf(SfxCueType.CHAT_TONE, SfxCueType.NOTIFICATION_DING, SfxCueType.MESSAGE_SENT))

        // Cat 2: Typography, Forms & Headlines (prefer crisp keyboard/typewriter/stamp over pen scratch)
        if (hasForm) {
            candidates.addAll(listOf(SfxCueType.KEYBOARD_TYPING, SfxCueType.TYPEWRITER, SfxCueType.TEXT_POP))
        }
        addIf(listOf("গেজেট", "স্ট্যাম্প", "নোটিশ", "আইন", "এনআইডি", "পাসপোর্ট", "notice", "stamp", "official", "nid", "passport"),
            SfxCueType.STAMP_IMPACT, SfxCueType.MARKER_HIGHLIGHT, SfxCueType.PAPER_SLIDE)
        addIf(listOf("এআই", "কম্পিউটার", "ডিজিটাল", "গ্লিচ", "ডেটা", "tech", "data", "ai", "glitch", "cyber"),
            SfxCueType.DIGITAL_GLITCH, SfxCueType.DATA_TELEMETRY, SfxCueType.SCIFI_BEEP)

        if (isTwist) {
            candidates.addAll(listOf(SfxCueType.CINEMATIC_BOOM, SfxCueType.WHIP_PAN, SfxCueType.DUN_DUN_DUN))
        }

        // === Section 11 Extended Bengali/English Semantic Triggers ===
        addIf(listOf("ফ্ল্যাশব্যাক", "ফ্ল্যাশ", "স্মৃতি", "flashback", "camera flash"), SfxCueType.CAMERA_FLASH, SfxCueType.CAMERA_SHUTTER)
        addIf(listOf("অট্টহাসি", "হাহা", "জোরে হাস"), SfxCueType.LAUGH_LOUD)
        addIf(listOf("মুচকি হাসি", "মৃদু হাসি", "chuckle"), SfxCueType.CHUCKLE_SOFT)
        addIf(listOf("বিদ্রূপ", "টিটকারি", "ঠাট্টা", "sarcastic"), SfxCueType.SARCASTIC_LAUGH)
        addIf(listOf("চিৎকার করে কান্না", "হাউমাউ", "wail"), SfxCueType.WAIL_CRY)
        addIf(listOf("হাঁপাচ্ছে", "হাঁপানো", "শ্বাসকষ্ট", "panting"), SfxCueType.PANTING)
        addIf(listOf("গলা খাঁকারি", "throat clear"), SfxCueType.THROAT_CLEAR)
        addIf(listOf("হাঁচি", "sneeze"), SfxCueType.SNEEZE)
        addIf(listOf("ফিসফিস", "কানে কানে", "whisper"), SfxCueType.WHISPER_VOICE)
        addIf(listOf("গুঞ্জন", "murmur"), SfxCueType.CROWD_MURMUR)
        addIf(listOf("শিস দি", "শিস বাজ", "whistle cheer"), SfxCueType.WHISTLE_CHEER)
        addIf(listOf("মাটির রাস্তা", "মেঠোপথ"), SfxCueType.FOOTSTEPS_DIRT)
        addIf(listOf("দৌড়", "দৌড়", "পালা", "running", "chase"), SfxCueType.RUNNING_STEPS)
        addIf(listOf("চড়", "চড়", "থাপ্পড়", "থাপ্পড়", "slap"), SfxCueType.SLAP)
        addIf(listOf("ঘুষি", "কিল", "punch"), SfxCueType.PUNCH)
        addIf(listOf("পড়ে গেল", "পড়ে গেল", "ধপাস", "fall down"), SfxCueType.BODY_FALL_THUD)
        addIf(listOf("থালা ভাঙ", "বাসন ভাঙ", "প্লেট ভাঙ", "dish break"), SfxCueType.DISH_BREAK)
        addIf(listOf("চেয়ার উল্টে", "চেয়ার উল্টে", "chair fall"), SfxCueType.CHAIR_FALL)
        addIf(listOf("ক্যাঁচক্যাঁচ", "দরজা খুল", "door creak"), SfxCueType.DOOR_CREAK)
        addIf(listOf("সজোরে দরজা", "দরজা লাগা", "door slam"), SfxCueType.DOOR_SLAM)
        addIf(listOf("কড়া নাড়", "কড়া নাড়", "নক কর", "door knock", "knock"), SfxCueType.DOOR_KNOCK)
        addIf(listOf("শেয়াল", "শেয়াল", "হুক্কাহুয়া", "হুক্কাহুয়া", "fox"), SfxCueType.FOX_HOWL)
        addIf(listOf("মেঘের গর্জন", "গুড়গুড়", "গুড়গুড়", "thunder rumble"), SfxCueType.THUNDER_RUMBLE)
        addIf(listOf("বৈঠা", "নৌকা বাই", "paddle", "oar"), SfxCueType.BOAT_PADDLE)
        addIf(listOf("পানিতে ঝাঁপ", "ঝাঁপ দিল", "splash"), SfxCueType.WATER_SPLASH)
        addIf(listOf("টিউবওয়েল", "টিউবওয়েল", "নলকূপ", "tubewell"), SfxCueType.TUBEWELL_PUMP)
        addIf(listOf("ঢেঁকি", "dheki"), SfxCueType.DHEKI_POUND)
        addIf(listOf("বাসের হর্ন", "bus horn"), SfxCueType.BUS_HORN)
        addIf(listOf("ট্রাকের হর্ন", "ট্রাক", "truck horn"), SfxCueType.TRUCK_HORN)
        addIf(listOf("মোটরসাইকেল", "বাইক", "motorcycle", "bike"), SfxCueType.MOTORCYCLE_REV)
        addIf(listOf("রিকশা", "রিক্সা", "rickshaw"), SfxCueType.RICKSHAW_BELL)
        addIf(listOf("ঝকঝক", "রেলগাড়ি", "রেলগাড়ি", "train chug"), SfxCueType.TRAIN_CHUG)
        addIf(listOf("হাটবাজার", "হাট", "বাজার", "কোলাহল", "bazaar", "market"), SfxCueType.BAZAAR_CROWD)
        addIf(listOf("চায়ের কাপ", "চায়ের কাপ", "চা-বিস্কুট", "চা খা", "tea spoon"), SfxCueType.TEA_SPOON_STIR)
        addIf(listOf("টাকা গুন", "টাকা গোনা", "count money"), SfxCueType.MONEY_COUNTING)
        addIf(listOf("মাইক টেস্ট", "হ্যালো হ্যালো", "mic test"), SfxCueType.MIC_TEST_ECHO)
        addIf(listOf("ফায়ার সার্ভিস", "ফায়ার সার্ভিস", "আগুন নেভা", "fire truck"), SfxCueType.FIRE_TRUCK_BELL)
        addIf(listOf("হ্যান্ডকাপ", "হাতকড়া", "হাতকড়া", "handcuff"), SfxCueType.HANDCUFF_CLICK)
        addIf(listOf("আদালত", "বিচারক", "অর্ডার অর্ডার", "হাতুড়ি", "হাতুড়ি", "court", "gavel", "judge"), SfxCueType.COURT_GAVEL)
        addIf(listOf("স্কুলের ঘণ্টা", "ছুটির ঘণ্টা", "school bell"), SfxCueType.SCHOOL_BELL)
        addIf(listOf("রিংটোন", "ফোন বাজ", "ringtone"), SfxCueType.PHONE_RINGTONE)
        addIf(listOf("আজান", "আযান", "azan", "adhan"), SfxCueType.AZAN_AMBIENCE)
        addIf(listOf("মন্দির", "পূজা", "ঘণ্টা", "temple bell"), SfxCueType.TEMPLE_BELL)
        addIf(listOf("ছাগল", "ম্যা-ম্যা", "goat"), SfxCueType.GOAT_BLEAT)
        addIf(listOf("সাপ", "গোখরা", "ফোঁসফোঁস", "snake", "cobra"), SfxCueType.SNAKE_HISS)
        addIf(listOf("বাদুড়", "বাদুড়", "bat"), SfxCueType.BAT_WINGS)
        addIf(listOf("কোকিল", "কুহু", "cuckoo"), SfxCueType.CUCKOO_KOOHU)
        addIf(listOf("হাঁস", "প্যাক-প্যাক", "duck"), SfxCueType.DUCK_QUACK)
        addIf(listOf("মশা", "মাছি", "ভনভন", "mosquito", "fly"), SfxCueType.MOSQUITO_BUZZ)

        if (ruleDefault != null) candidates.add(ruleDefault)

        // Energetic rotating fallback pool so generic slides also feel varied & dynamic
        if (candidates.isEmpty()) {
            val rotation = listOf(
                SfxCueType.WHOOSH, SfxCueType.POP, SfxCueType.SLIDE_IN,
                SfxCueType.CARD_FLIP, SfxCueType.SWOOSH, SfxCueType.BUBBLE_POP,
                SfxCueType.TEXT_POP, SfxCueType.ZOOM_IN, SfxCueType.AIR_SWISH
            )
            val start = slideIndex % rotation.size
            candidates.add(rotation[start])
            candidates.add(rotation[(start + 1) % rotation.size])
        }

        return SfxCatalog.pickNonRepeating(candidates.distinct(), previousCue, isIslamicContext = false)
    }

    /**
     * Detects an appropriate mood BGM track from Section 11 (জ) when a scene matches a strong story mood.
     */
    fun detectBgmMood(lower: String): SfxCueType? {
        if (isIslamicText(lower)) return null
        return when {
            listOf("ভৌতিক", "ভূত", "বাঁশবাগান", "অন্ধকার রাত", "horror", "ghost", "scary").any { lower.contains(it) } ->
                SfxCueType.BGM_HORROR_SCARY
            listOf("রহস্য", "ষড়যন্ত্র", "ষড়যন্ত্র", "চুরি", "গোয়েন্দা", "গোয়েন্দা", "suspense", "thriller", "mystery").any { lower.contains(it) } ->
                SfxCueType.BGM_SUSPENSE_THRILLER
            listOf("মারপিট", "ধাওয়া", "ধাওয়া", "লড়াই", "লড়াই", "chase", "action", "fight").any { lower.contains(it) } ->
                SfxCueType.BGM_ACTION_CHASE
            listOf("কমেডি", "মজার", "হাসির গল্প", "comedy", "funny").any { lower.contains(it) } ->
                SfxCueType.BGM_FUNNY_COMEDY
            listOf("কষ্ট", "দুঃখ", "কান্না", "আবেগ", "বিরহ", "অভাব", "emotional", "sad story").any { lower.contains(it) } ->
                SfxCueType.BGM_SAD_FLUTE_PIANO
            else -> null
        }
    }
}
