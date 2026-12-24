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
     * Explicit `[সাউন্ড: ...]` tag parser supporting Bengali & English cues.
     */
    fun matchExplicitSfx(rawHint: String): SfxCueType? {
        val h = rawHint.trim().lowercase()
        if (h.isBlank()) return null
        // Direct enum name match
        SfxCueType.entries.firstOrNull {
            it.name.equals(h.replace(" ", "_").replace("-", "_"), ignoreCase = true)
        }?.let { return it }
        // Fuzzy Bengali / English alias match
        val map: List<Pair<List<String>, SfxCueType>> = listOf(
            listOf("থাপ্পড়", "থাপ্পড়", "চড়", "চড়", "slap") to SfxCueType.SLAP,
            listOf("ঘুষি", "কিল", "punch") to SfxCueType.PUNCH,
            listOf("পড়ে", "পড়ে", "ধপাস", "body fall", "thud") to SfxCueType.BODY_FALL_THUD,
            listOf("দৌড়", "দৌড়", "running", "chase step") to SfxCueType.RUNNING_STEPS,
            listOf("মাটির রাস্তা", "মেঠোপথ", "dirt step") to SfxCueType.FOOTSTEPS_DIRT,
            listOf("হাঁট", "পা ফেলা", "footstep") to SfxCueType.FOOTSTEPS,
            listOf("থালা", "বাসন", "প্লেট", "dish") to SfxCueType.DISH_BREAK,
            listOf("চেয়ার", "চেয়ার", "chair") to SfxCueType.CHAIR_FALL,
            listOf("দরজা ক্যাঁচ", "door creak") to SfxCueType.DOOR_CREAK,
            listOf("দরজা লাগ", "door slam", "ধাম করে দরজা") to SfxCueType.DOOR_SLAM,
            listOf("কড়া", "কড়া", "নক", "knock") to SfxCueType.DOOR_KNOCK,
            listOf("কাঁচ", "গ্লাস", "glass", "shatter") to SfxCueType.GLASS_SHATTER,
            listOf("কান্না চিৎকার", "হাউমাউ", "wail") to SfxCueType.WAIL_CRY,
            listOf("কান্না", "ফুঁপি", "cry", "sob") to SfxCueType.CRY_SAD,
            listOf("দীর্ঘশ্বাস", "sigh") to SfxCueType.SIGH,
            listOf("অট্টহাসি", "জোরে হাসি", "loud laugh") to SfxCueType.LAUGH_LOUD,
            listOf("মুচকি", "মৃদু হাসি", "chuckle") to SfxCueType.CHUCKLE_SOFT,
            listOf("বিদ্রূপ", "টিটকারি", "sarcastic") to SfxCueType.SARCASTIC_LAUGH,
            listOf("ভিলেন", "evil laugh") to SfxCueType.EVIL_LAUGH,
            listOf("হাসি", "laugh", "comedy", "মজার") to SfxCueType.LAUGH,
            listOf("শিশু", "বাচ্চা", "baby") to SfxCueType.BABY_LAUGH,
            listOf("ফিসফিস", "কানে কানে", "whisper") to SfxCueType.WHISPER_VOICE,
            listOf("হাঁপা", "panting", "শ্বাস") to SfxCueType.PANTING,
            listOf("হাঁচি", "sneeze") to SfxCueType.SNEEZE,
            listOf("গলা খাঁক", "cough", "throat") to SfxCueType.COUGH,
            listOf("চিৎকার", "ভয়", "ভয়", "scream") to SfxCueType.SCREAM,
            listOf("নাক ডাকা", "ঘুম", "snore") to SfxCueType.SNORING,
            listOf("করতালি", "হাততালি", "applause", "clap") to SfxCueType.APPLAUSE,
            listOf("উল্লাস", "চিয়ার", "cheer") to SfxCueType.CROWD_CHEER,
            listOf("গুঞ্জন", "ভিড়", "ভিড়", "murmur") to SfxCueType.CROWD_MURMUR,
            listOf("শিস", "whistle") to SfxCueType.REFEREE_WHISTLE,
            listOf("বজ্র", "মেঘের গর্জন", "thunder") to SfxCueType.THUNDERSTORM,
            listOf("বিদ্যুৎ", "lightning") to SfxCueType.LIGHTNING_CRACK,
            listOf("বৃষ্টি", "বর্ষা", "rain") to SfxCueType.RAIN_FALLING,
            listOf("নদী", "river") to SfxCueType.RIVER_FLOW,
            listOf("সমুদ্র", "সাগর", "সৈকত", "ocean", "sea") to SfxCueType.OCEAN_WAVES,
            listOf("বৈঠা", "paddle", "oar") to SfxCueType.BOAT_PADDLE,
            listOf("ঝাঁপ", "splash") to SfxCueType.WATER_SPLASH,
            listOf("টিউবওয়েল", "টিউবওয়েল", "নলকূপ", "tubewell") to SfxCueType.TUBEWELL_PUMP,
            listOf("ঢেঁকি", "dheki") to SfxCueType.DHEKI_POUND,
            listOf("বাতাস", "wind") to SfxCueType.WIND_BLOW,
            listOf("আগুন", "fire") to SfxCueType.FIRE_CRACKLE,
            listOf("বিস্ফোরণ", "বোমা", "explosion", "blast") to SfxCueType.EXPLOSION,
            listOf("গ্রামের সকাল", "সকাল", "morning", "village") to SfxCueType.VILLAGE_MORNING,
            listOf("রাত", "ঝিঁঝিঁ", "cricket", "night") to SfxCueType.NIGHT_CRICKETS,
            listOf("শেয়াল", "শেয়াল", "fox") to SfxCueType.FOX_HOWL,
            listOf("গরু", "গাভী", "cow") to SfxCueType.COW_MOO,
            listOf("ছাগল", "goat") to SfxCueType.GOAT_BLEAT,
            listOf("মোরগ", "মুরগি", "rooster") to SfxCueType.ROOSTER_CROW,
            listOf("কাক", "crow") to SfxCueType.CROW_CAW,
            listOf("পেঁচা", "owl") to SfxCueType.OWL_HOOT,
            listOf("কোকিল", "cuckoo") to SfxCueType.CUCKOO_KOOHU,
            listOf("হাঁস", "duck") to SfxCueType.DUCK_QUACK,
            listOf("কুকুর", "dog") to SfxCueType.DOG_BARK,
            listOf("বিড়াল", "বিড়াল", "cat") to SfxCueType.CAT_MEOW,
            listOf("পাখি", "bird") to SfxCueType.BIRDS_CHIRP,
            listOf("সাপ", "snake") to SfxCueType.SNAKE_HISS,
            listOf("বাদুড়", "বাদুড়", "bat") to SfxCueType.BAT_WINGS,
            listOf("মশা", "mosquito") to SfxCueType.MOSQUITO_BUZZ,
            listOf("পুলিশ", "সাইরেন", "police siren", "siren") to SfxCueType.POLICE_SIREN,
            listOf("অ্যাম্বুলেন্স", "ambulance") to SfxCueType.AMBULANCE_SIREN,
            listOf("ফায়ার সার্ভিস", "ফায়ার সার্ভিস", "fire truck") to SfxCueType.FIRE_TRUCK_BELL,
            listOf("হ্যান্ডকাপ", "হাতকড়া", "হাতকড়া", "handcuff") to SfxCueType.HANDCUFF_CLICK,
            listOf("হাতুড়ি", "হাতুড়ি", "আদালত", "gavel", "court") to SfxCueType.COURT_GAVEL,
            listOf("রিকশা", "রিক্সা", "rickshaw") to SfxCueType.RICKSHAW_BELL,
            listOf("মোটরসাইকেল", "বাইক", "motorcycle", "bike") to SfxCueType.MOTORCYCLE_REV,
            listOf("বাস", "bus horn") to SfxCueType.BUS_HORN,
            listOf("ট্রাক", "truck horn") to SfxCueType.TRUCK_HORN,
            listOf("হর্ন", "horn") to SfxCueType.CAR_HORN,
            listOf("ট্রাফিক", "জ্যাম", "traffic") to SfxCueType.TRAFFIC_JAM,
            listOf("ট্রেন", "রেল", "train") to SfxCueType.TRAIN_HORN,
            listOf("বিমান", "প্লেন", "airplane") to SfxCueType.AIRPLANE_FLYBY,
            listOf("হেলিকপ্টার", "helicopter") to SfxCueType.HELICOPTER_BLADES,
            listOf("লঞ্চ", "নৌকা", "boat", "launch") to SfxCueType.BOAT_HORN,
            listOf("সাইকেল", "bicycle") to SfxCueType.BICYCLE_BELL,
            listOf("দুর্ঘটনা", "এক্সিডেন্ট", "crash") to SfxCueType.CAR_CRASH,
            listOf("ব্রেক", "screech") to SfxCueType.TIRE_SCREECH,
            listOf("হাট", "বাজার", "bazaar", "market") to SfxCueType.BAZAAR_CROWD,
            listOf("চায়ের কাপ", "চায়ের কাপ", "চা", "tea") to SfxCueType.TEA_SPOON_STIR,
            listOf("টাকা গুন", "টাকা গোনা", "cash count", "money count") to SfxCueType.MONEY_COUNTING,
            listOf("টাকা", "কয়েন", "কয়েন", "coin", "cash", "বিকাশ", "নগদ") to SfxCueType.COIN_CHIME,
            listOf("মাইক টেস্ট", "mic test") to SfxCueType.MIC_TEST_ECHO,
            listOf("মাইক", "মেগাফোন", "megaphone") to SfxCueType.MEGAPHONE_FEEDBACK,
            listOf("মিছিল", "স্লোগান", "rally", "chant") to SfxCueType.RALLY_CHANT,
            listOf("ঢোল", "ড্রাম", "drum") to SfxCueType.DRUM_BEAT,
            listOf("আজান", "আযান", "azan", "adhan") to SfxCueType.AZAN_AMBIENCE,
            listOf("মসজিদ", "mosque") to SfxCueType.MOSQUE_AMBIENCE,
            listOf("নাশিদ", "nasheed") to SfxCueType.NASHEED_HUM,
            listOf("মন্দির", "ঘণ্টা", "temple bell") to SfxCueType.TEMPLE_BELL,
            listOf("স্কুলের ঘণ্টা", "school bell") to SfxCueType.SCHOOL_BELL,
            listOf("রিংটোন", "phone ring", "ফোন বাজ") to SfxCueType.PHONE_RINGTONE,
            listOf("নোটিফিকেশন", "মেসেজ", "notification", "ding") to SfxCueType.NOTIFICATION_DING,
            listOf("চ্যাট", "হোয়াটসঅ্যাপ", "chat", "whatsapp") to SfxCueType.CHAT_TONE,
            listOf("সাবস্ক্রাইব", "বেল", "subscribe", "bell") to SfxCueType.SUBSCRIBE_BELL,
            listOf("লাইক", "like") to SfxCueType.LIKE_POP,
            listOf("ক্যামেরা", "ফ্ল্যাশ", "flash", "shutter") to SfxCueType.CAMERA_FLASH,
            listOf("স্ট্যাম্প", "সিল", "stamp") to SfxCueType.STAMP_IMPACT,
            listOf("টাইপ", "কীবোর্ড", "typewriter", "keyboard") to SfxCueType.KEYBOARD_TYPING,
            listOf("পাতা উল্ট", "বই", "page flip") to SfxCueType.PAGE_FLIP,
            listOf("ঘড়ি", "ঘড়ি", "টিকটিক", "clock") to SfxCueType.CLOCK_TICK,
            listOf("অ্যালার্ম", "alarm") to SfxCueType.ALARM_CLOCK,
            listOf("হৃদস্পন্দন", "হার্টবিট", "heartbeat") to SfxCueType.HEARTBEAT,
            listOf("ভৌতিক", "হরর", "horror", "scary") to SfxCueType.HORROR_STINGER,
            listOf("সাসপেন্স", "রহস্য", "suspense", "tension") to SfxCueType.TENSION_BUILD,
            listOf("বুম", "boom", "ধামাকা", "vine boom") to SfxCueType.CINEMATIC_BOOM,
            listOf("ড্রপ", "bass drop") to SfxCueType.BASS_DROP,
            listOf("রাইজার", "riser") to SfxCueType.CINEMATIC_RISER,
            listOf("সঠিক", "agree", "correct") to SfxCueType.AGREE_RIGHT,
            listOf("ভুল", "বাজ", "wrong", "error") to SfxCueType.WRONG_BUZZ,
            listOf("বিজয়", "বিজয়", "victory", "win") to SfxCueType.VICTORY,
            listOf("হুশ", "whoosh", "swoosh") to SfxCueType.WHOOSH,
            listOf("পপ", "pop") to SfxCueType.POP,
            listOf("হুইপ", "whip") to SfxCueType.WHIP_PAN,
            listOf("ক্রিকেট", "cricket") to SfxCueType.CRICKET_HIT,
            listOf("ফুটবল", "গোল", "football") to SfxCueType.FOOTBALL_KICK,
            listOf("গুলি", "বন্দুক", "gun") to SfxCueType.GUN_SHOT,
            listOf("তলোয়ার", "sword") to SfxCueType.SWORD_CLASH,
            listOf("লেজার", "সাই-ফাই", "laser") to SfxCueType.LASER_GUN,
            listOf("গ্লিচ", "glitch") to SfxCueType.DIGITAL_GLITCH,
            listOf("ক্লিক", "click") to SfxCueType.MOUSE_CLICK,
            listOf("কমিডি", "রিমশট", "boing", "rimshot") to SfxCueType.RIMSHOT,
            listOf("ফেইল", "sad trombone", "ব্যর্থ") to SfxCueType.SAD_TROMBONE
        )
        for ((keys, cue) in map) {
            if (keys.any { h.contains(it) }) return cue
        }
        return null
    }

    /**
     * Full-context Scene SFX Auto-Matcher:
     * Priority order:
     * 1. Strict Islamic Guard (never mixes loud/comedy/political sounds into religious scenes)
     * 2. Explicit `[সাউন্ড: ...]` cue from Gemini script
     * 3. Dialogue + Action/Work + Mood + Scene Title semantic triggers
     * 4. Character Pose & Expression action sounds (slapping, tea, money count, crying, prayer, etc.)
     * 5. Moving Vehicle / Prop sounds
     * 6. Backdrop Ambience (ALL 48 backdrops mapped cleanly!)
     * 7. Role-aware default + anti-repeat rotation
     */
    fun selectSfxForScene(
        explicitHint: String = "",
        textLower: String,
        moodLower: String = "",
        actionWorkLower: String = "",
        backdrop: SceneBackdrop,
        sceneTitleLower: String = "",
        pose: CharacterPose = CharacterPose.STANDING,
        expression: CharacterExpression = CharacterExpression.EXPLAINING,
        movingProp: MovingPropType = MovingPropType.NONE,
        roleId: String = "",
        hasPaymentBrand: Boolean = false,
        hasMoneyNumber: Boolean = false,
        hasPhoneOverlay: Boolean = false,
        hasForm: Boolean = false,
        isTwist: Boolean = false,
        ruleDefault: SfxCueType? = null,
        previousCue: SfxCueType? = null,
        slideIndex: Int = 0
    ): SfxCueType {
        val combined = "$textLower $moodLower $actionWorkLower $sceneTitleLower".lowercase()

        // 1. Strict Islamic Guard
        if (isIslamicText(combined)) {
            val explicit = matchExplicitSfx(explicitHint)?.takeIf { it.isIslamicSafe }
            if (explicit != null) return explicit
            val islamicCandidates = when {
                listOf("আজান", "আযান", "azan", "adhan").any { combined.contains(it) } ->
                    listOf(SfxCueType.AZAN_AMBIENCE, SfxCueType.MOSQUE_AMBIENCE, SfxCueType.NASHEED_HUM)
                listOf("কোরআন", "কুরআন", "হাদিস", "বই", "পৃষ্ঠা", "quran", "hadith", "book").any { combined.contains(it) } ->
                    listOf(SfxCueType.PAGE_FLIP, SfxCueType.SOFT_ECHO_CHIME, SfxCueType.NASHEED_HUM)
                listOf("মসজিদ", "নামাজ", "ঈদ", "mosque", "prayer", "eid").any { combined.contains(it) } ->
                    listOf(SfxCueType.MOSQUE_AMBIENCE, SfxCueType.NASHEED_HUM, SfxCueType.WIND_CHIME)
                else -> SfxCatalog.ISLAMIC_POOL
            }
            return SfxCatalog.pickNonRepeating(islamicCandidates, previousCue, isIslamicContext = true)
        }

        // 2. Explicit [সাউন্ড: ...] hint from Gemini script gets top priority
        matchExplicitSfx(explicitHint)?.let { exp ->
            if (exp != previousCue || explicitHint.isNotBlank()) return exp
        }

        val candidates = mutableListOf<SfxCueType>()

        // 3. Action / Pose exact sound matches
        when (pose) {
            CharacterPose.SLAPPING -> candidates.addAll(listOf(SfxCueType.SLAP, SfxCueType.BODY_FALL_THUD))
            CharacterPose.PUNCHING -> candidates.addAll(listOf(SfxCueType.PUNCH, SfxCueType.ANGRY_BOOM))
            CharacterPose.PUSHING -> candidates.addAll(listOf(SfxCueType.BODY_FALL_THUD, SfxCueType.DOOR_SLAM))
            CharacterPose.CHASING_STICK -> candidates.addAll(listOf(SfxCueType.RUNNING_STEPS, SfxCueType.WHIP_PAN))
            CharacterPose.FALLEN_DOWN -> candidates.addAll(listOf(SfxCueType.BODY_FALL_THUD, SfxCueType.SIGH))
            CharacterPose.RUNNING -> candidates.addAll(listOf(SfxCueType.RUNNING_STEPS, SfxCueType.PANTING))
            CharacterPose.WALKING -> candidates.add(
                if (backdrop == SceneBackdrop.BANGLA_VILLAGE || backdrop == SceneBackdrop.GOLDEN_PADDY_FIELD || backdrop == SceneBackdrop.LUSH_VILLAGE)
                    SfxCueType.FOOTSTEPS_DIRT else SfxCueType.FOOTSTEPS
            )
            CharacterPose.LIMPING -> candidates.addAll(listOf(SfxCueType.FOOTSTEPS_DIRT, SfxCueType.SIGH))
            CharacterPose.STORMING_OFF -> candidates.addAll(listOf(SfxCueType.DOOR_SLAM, SfxCueType.RUNNING_STEPS))
            CharacterPose.DRINKING_TEA -> candidates.addAll(listOf(SfxCueType.TEA_SPOON_STIR, SfxCueType.CROWD_MURMUR))
            CharacterPose.EATING_RICE -> candidates.addAll(listOf(SfxCueType.TEA_SPOON_STIR, SfxCueType.SOFT_POP))
            CharacterPose.PHONE_CALL -> candidates.addAll(listOf(SfxCueType.PHONE_RINGTONE, SfxCueType.CHAT_TONE, SfxCueType.NOTIFICATION_DING))
            CharacterPose.COOKING -> candidates.addAll(listOf(SfxCueType.FIRE_CRACKLE, SfxCueType.TUBEWELL_PUMP))
            CharacterPose.SLEEPING -> candidates.addAll(listOf(SfxCueType.NIGHT_CRICKETS, SfxCueType.SNORING))
            CharacterPose.READING -> candidates.addAll(listOf(SfxCueType.PAGE_FLIP, SfxCueType.KEYBOARD_TYPING))
            CharacterPose.PRAYING -> candidates.addAll(listOf(SfxCueType.SOFT_ECHO_CHIME, SfxCueType.WIND_CHIME))
            CharacterPose.WORKING_FARM -> candidates.addAll(listOf(SfxCueType.VILLAGE_MORNING, SfxCueType.BIRDS_CHIRP, SfxCueType.COW_MOO))
            CharacterPose.COUNTING_MONEY -> candidates.addAll(listOf(SfxCueType.MONEY_COUNTING, SfxCueType.COIN_CHIME))
            CharacterPose.STANDING_ANGRY -> candidates.addAll(listOf(SfxCueType.ANGRY_BOOM, SfxCueType.VINE_BOOM))
            else -> {}
        }

        // 4. Semantic text + actionWork + mood matching (uses full existing keyword rules!)
        val keywordCue = selectSfx(
            lower = combined,
            movingProp = movingProp,
            hasPaymentBrand = hasPaymentBrand,
            hasMoneyNumber = hasMoneyNumber,
            hasPhoneOverlay = hasPhoneOverlay,
            hasForm = hasForm,
            isTwist = isTwist,
            ruleDefault = null,
            previousCue = previousCue,
            slideIndex = slideIndex
        )
        // Keep keyword cue if it's more specific than generic transition rotation
        val isGenericRotation = keywordCue in listOf(
            SfxCueType.WHOOSH, SfxCueType.POP, SfxCueType.SLIDE_IN, SfxCueType.CARD_FLIP,
            SfxCueType.SWOOSH, SfxCueType.BUBBLE_POP, SfxCueType.TEXT_POP,
            SfxCueType.ZOOM_IN, SfxCueType.AIR_SWISH
        )
        if (!isGenericRotation) {
            candidates.add(0, keywordCue) // prioritize strong semantic text match
        }

        // 5. Expression reaction accents
        when (expression) {
            CharacterExpression.SAD_CRYING, CharacterExpression.WIPING_TEARS ->
                candidates.addAll(listOf(SfxCueType.CRY_SAD, SfxCueType.SIGH))
            CharacterExpression.SILENT_SUFFERING, CharacterExpression.BUSINESS_LOSS_DESPAIR ->
                candidates.addAll(listOf(SfxCueType.SIGH, SfxCueType.SAD_TROMBONE))
            CharacterExpression.ANGRY_WARNING ->
                candidates.addAll(listOf(SfxCueType.ANGRY_BOOM, SfxCueType.WARNING_THUD))
            CharacterExpression.SHOCKED ->
                candidates.addAll(listOf(SfxCueType.VINE_BOOM, SfxCueType.CROWD_GASP, SfxCueType.CINEMATIC_BOOM))
            CharacterExpression.HAPPY, CharacterExpression.BUSINESS_VICTORY_TRIUMPH ->
                candidates.addAll(listOf(SfxCueType.VICTORY, SfxCueType.APPLAUSE, SfxCueType.COIN_CHIME))
            CharacterExpression.BUSINESS_COMEBACK_IDEA ->
                candidates.addAll(listOf(SfxCueType.NOTIFICATION_DING, SfxCueType.LEVEL_UP, SfxCueType.CHIME))
            CharacterExpression.SPEECH_RALLY ->
                candidates.addAll(listOf(SfxCueType.MEGAPHONE_FEEDBACK, SfxCueType.RALLY_CHANT, SfxCueType.CROWD_CHEER))
            CharacterExpression.WHISPERING_PLOT ->
                candidates.addAll(listOf(SfxCueType.WHISPER_VOICE, SfxCueType.SUSPENSE_DRONE))
            CharacterExpression.DUA_PRAYER ->
                candidates.addAll(listOf(SfxCueType.WIND_CHIME, SfxCueType.SOFT_ECHO_CHIME))
            CharacterExpression.THINKING_CONFUSED ->
                candidates.addAll(listOf(SfxCueType.CLOCK_TICK, SfxCueType.BUBBLE_POP))
            else -> {}
        }

        // 6. Backdrop ambience mapping for ALL 48 scenes!
        candidates.addAll(backdropDefaultSfx(backdrop))

        if (ruleDefault != null) candidates.add(ruleDefault)

        // Ensure fresh non-repeating pick
        return SfxCatalog.pickNonRepeating(candidates.distinct(), previousCue, isIslamicContext = false)
    }

    private fun backdropDefaultSfx(backdrop: SceneBackdrop): List<SfxCueType> = when (backdrop) {
        SceneBackdrop.BANGLA_VILLAGE, SceneBackdrop.LUSH_VILLAGE, SceneBackdrop.GOLDEN_PADDY_FIELD ->
            listOf(SfxCueType.VILLAGE_MORNING, SfxCueType.BIRDS_CHIRP, SfxCueType.CUCKOO_KOOHU)
        SceneBackdrop.STREET_BAZAAR, SceneBackdrop.FISH_VEG_MARKET ->
            listOf(SfxCueType.BAZAAR_CROWD, SfxCueType.RICKSHAW_BELL, SfxCueType.CROWD_MURMUR)
        SceneBackdrop.MARKET_SHOP, SceneBackdrop.SHOPPING_MALL ->
            listOf(SfxCueType.COIN_CHIME, SfxCueType.BAZAAR_CROWD, SfxCueType.SOFT_TAP)
        SceneBackdrop.TEA_STALL ->
            listOf(SfxCueType.TEA_SPOON_STIR, SfxCueType.CROWD_MURMUR, SfxCueType.RICKSHAW_BELL)
        SceneBackdrop.BANGLA_RIVER, SceneBackdrop.RIVER_SAILBOAT, SceneBackdrop.POND_GHAT ->
            listOf(SfxCueType.RIVER_FLOW, SfxCueType.BOAT_PADDLE, SfxCueType.WATER_SPLASH)
        SceneBackdrop.LAUNCH_TERMINAL ->
            listOf(SfxCueType.BOAT_HORN, SfxCueType.RIVER_FLOW, SfxCueType.CROWD_MURMUR)
        SceneBackdrop.SEA_BEACH ->
            listOf(SfxCueType.OCEAN_WAVES, SfxCueType.WIND_BLOW)
        SceneBackdrop.MONSOON_RAIN ->
            listOf(SfxCueType.RAIN_FALLING, SfxCueType.THUNDER_RUMBLE, SfxCueType.FROG_CROAK)
        SceneBackdrop.STARRY_NIGHT_FIREFLIES ->
            listOf(SfxCueType.NIGHT_CRICKETS, SfxCueType.OWL_HOOT, SfxCueType.FOX_HOWL)
        SceneBackdrop.MISTY_HILLS_WATERFALL ->
            listOf(SfxCueType.RIVER_FLOW, SfxCueType.BIRDS_CHIRP, SfxCueType.WIND_CHIME)
        SceneBackdrop.FLOWER_GARDEN ->
            listOf(SfxCueType.BIRDS_CHIRP, SfxCueType.CUCKOO_KOOHU, SfxCueType.WIND_CHIME)
        SceneBackdrop.SUNSET_HORIZON ->
            listOf(SfxCueType.WIND_BLOW, SfxCueType.BIRDS_CHIRP, SfxCueType.SOFT_ECHO_CHIME)
        SceneBackdrop.POLITICAL_RALLY, SceneBackdrop.ELECTION_POLLING_CENTER ->
            listOf(SfxCueType.RALLY_CHANT, SfxCueType.MEGAPHONE_FEEDBACK, SfxCueType.DRUM_BEAT)
        SceneBackdrop.COURTROOM ->
            listOf(SfxCueType.COURT_GAVEL, SfxCueType.STAMP_IMPACT, SfxCueType.CROWD_MURMUR)
        SceneBackdrop.POLICE_STATION ->
            listOf(SfxCueType.POLICE_SIREN, SfxCueType.HANDCUFF_CLICK, SfxCueType.WARNING_THUD)
        SceneBackdrop.JAIL_PRISON ->
            listOf(SfxCueType.DOOR_SLAM, SfxCueType.HANDCUFF_CLICK, SfxCueType.SUSPENSE_DRONE)
        SceneBackdrop.HOSPITAL_WARD ->
            listOf(SfxCueType.AMBULANCE_SIREN, SfxCueType.HEARTBEAT, SfxCueType.NOTIFICATION_DING)
        SceneBackdrop.BANK_MFS_SHOP ->
            listOf(SfxCueType.MONEY_COUNTING, SfxCueType.COIN_CHIME, SfxCueType.NOTIFICATION_DING)
        SceneBackdrop.SCHOOL_COLLEGE ->
            listOf(SfxCueType.SCHOOL_BELL, SfxCueType.PAGE_FLIP, SfxCueType.CHALK_WRITING)
        SceneBackdrop.MADRASA_CLASS ->
            listOf(SfxCueType.PAGE_FLIP, SfxCueType.SOFT_ECHO_CHIME, SfxCueType.MOSQUE_AMBIENCE)
        SceneBackdrop.MOSQUE_GROUNDS ->
            listOf(SfxCueType.MOSQUE_AMBIENCE, SfxCueType.AZAN_AMBIENCE, SfxCueType.NASHEED_HUM)
        SceneBackdrop.TEMPLE_CHURCH ->
            listOf(SfxCueType.TEMPLE_BELL, SfxCueType.WIND_CHIME, SfxCueType.SOFT_ECHO_CHIME)
        SceneBackdrop.HIGHWAY_BRIDGE, SceneBackdrop.CITY_SKYLINE ->
            listOf(SfxCueType.TRAFFIC_JAM, SfxCueType.BUS_HORN, SfxCueType.CAR_HORN)
        SceneBackdrop.RAILWAY_STATION ->
            listOf(SfxCueType.TRAIN_HORN, SfxCueType.TRAIN_CHUG, SfxCueType.CROWD_MURMUR)
        SceneBackdrop.AIRPORT ->
            listOf(SfxCueType.AIRPLANE_FLYBY, SfxCueType.NOTIFICATION_DING, SfxCueType.WHOOSH)
        SceneBackdrop.INSIDE_BUS_TRAIN ->
            listOf(SfxCueType.TRAIN_CHUG, SfxCueType.BUS_HORN, SfxCueType.ENGINE_START)
        SceneBackdrop.STADIUM ->
            listOf(SfxCueType.STADIUM_ROAR, SfxCueType.REFEREE_WHISTLE, SfxCueType.CROWD_CHEER)
        SceneBackdrop.FACTORY_GARMENTS ->
            listOf(SfxCueType.CLOCK_TICK, SfxCueType.DATA_TELEMETRY, SfxCueType.BELL_RING)
        SceneBackdrop.TV_NEWS_STUDIO ->
            listOf(SfxCueType.CINEMATIC_BOOM, SfxCueType.CAMERA_SHUTTER, SfxCueType.NOTIFICATION_DING)
        SceneBackdrop.UNION_PARISHAD ->
            listOf(SfxCueType.STAMP_IMPACT, SfxCueType.CROWD_MURMUR, SfxCueType.PAPER_SLIDE)
        SceneBackdrop.MODERN_OFFICE ->
            listOf(SfxCueType.KEYBOARD_TYPING, SfxCueType.NOTIFICATION_DING, SfxCueType.CARD_FLIP)
        SceneBackdrop.VILLAGE_FAIR_MELA ->
            listOf(SfxCueType.DRUM_BEAT, SfxCueType.CROWD_CHEER, SfxCueType.BAZAAR_CROWD)
        SceneBackdrop.WEDDING_HALL ->
            listOf(SfxCueType.APPLAUSE, SfxCueType.DRUM_BEAT, SfxCueType.CROWD_CHEER)
        SceneBackdrop.ROYAL_PALACE ->
            listOf(SfxCueType.DRAMATIC_REVEAL, SfxCueType.CHIME, SfxCueType.WIND_CHIME)
        SceneBackdrop.ROOFTOP_TERRACE ->
            listOf(SfxCueType.WIND_BLOW, SfxCueType.BIRDS_CHIRP, SfxCueType.TRAFFIC_JAM)
        SceneBackdrop.SLUM_AREA ->
            listOf(SfxCueType.CROWD_MURMUR, SfxCueType.DOG_BARK, SfxCueType.RICKSHAW_BELL)
        SceneBackdrop.STUDIO_DARK ->
            listOf(SfxCueType.CINEMATIC_RISER, SfxCueType.WHOOSH, SfxCueType.ZOOM_IN)
        SceneBackdrop.WARM_CREAM, SceneBackdrop.SKY_CYAN_GRADIENT, SceneBackdrop.CALM_MINT_GRADIENT ->
            listOf(SfxCueType.SOFT_POP, SfxCueType.SLIDE_IN, SfxCueType.CHIME)
    }

    /**
     * Picks an optional subtle secondary ambience/reaction SFX to trigger mid-scene
     * on longer slides (>= 3.2s) so scenes feel richly alive & cinematic!
     */
    fun selectSecondarySfx(slide: MotionSlide, primaryCue: SfxCueType): SfxCueType? {
        if (slide.durationMs < 3200L) return null
        val combined = "${slide.text} ${slide.actionWork} ${slide.settingDetails}".lowercase()
        val isIslamic = isIslamicText(combined)
        val pool = backdropDefaultSfx(slide.backdrop).filter {
            it != primaryCue && !it.isBgm && (!isIslamic || it.isIslamicSafe)
        }
        return pool.firstOrNull()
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
