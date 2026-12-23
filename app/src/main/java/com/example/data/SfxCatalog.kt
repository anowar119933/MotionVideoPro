package com.example.data

/**
 * Complete 11-Category Offline SFX Library for MotionVideo Pro.
 * Every cue is procedurally synthesized on-device in RAM (no network / no external assets).
 */
enum class SfxCategory(val label: String, val shortLabel: String) {
    TRANSITIONS("Transitions & Motion", "Transitions"),
    TYPOGRAPHY("Typography & Text", "Typography"),
    UI_NOTIFICATIONS("UI, Social & Payment", "UI & Pay"),
    CINEMATIC("Cinematic & Suspense", "Cinematic"),
    COMEDY("Comedy & Cartoon", "Comedy"),
    VOICES_CROWD("Human Voices & Crowd", "Voices/Crowd"),
    NATURE_WEATHER("Nature & Weather", "Nature"),
    ANIMALS_BIRDS("Animals & Birds", "Animals"),
    VEHICLES_CITY("Vehicles & City", "Vehicles"),
    ACTION_SPORTS("Action & Sports", "Action/Sports"),
    ISLAMIC_POLITICAL("Islamic & Political", "Islamic/Rally"),
    BACKGROUND_MUSIC("Background Music & Moods", "BGM/Mood")
}

enum class SfxCueType(
    val label: String,
    val category: SfxCategory,
    val isIslamicSafe: Boolean = false,
    val isBgm: Boolean = false
) {
    // 1. Transitions & Motion SFX
    WHOOSH("Whoosh", SfxCategory.TRANSITIONS, isIslamicSafe = true),
    SWOOSH("Swoosh", SfxCategory.TRANSITIONS, isIslamicSafe = true),
    FAST_WHOOSH("Fast Whoosh", SfxCategory.TRANSITIONS),
    AIR_SWISH("Air Swish", SfxCategory.TRANSITIONS, isIslamicSafe = true),
    WHIP_PAN("Whip Pan", SfxCategory.TRANSITIONS),
    SLIDE_IN("Slide In", SfxCategory.TRANSITIONS, isIslamicSafe = true),
    CARD_FLIP("Card Flip", SfxCategory.TRANSITIONS, isIslamicSafe = true),
    PAPER_SLIDE("Paper Slide", SfxCategory.TRANSITIONS, isIslamicSafe = true),
    SWIPE("Swipe Sound", SfxCategory.TRANSITIONS),
    ZOOM_IN("Zoom In", SfxCategory.TRANSITIONS),
    ZOOM_OUT("Zoom Out", SfxCategory.TRANSITIONS),
    SPEED_RAMP("Speed Ramp Riser", SfxCategory.TRANSITIONS),
    GLITCH_TRANSITION("Glitch Transition", SfxCategory.TRANSITIONS),
    POP("Pop", SfxCategory.TRANSITIONS),
    BUBBLE_POP("Bubble Pop", SfxCategory.TRANSITIONS),
    BLIP("Blip", SfxCategory.TRANSITIONS),
    PLOP("Plop", SfxCategory.TRANSITIONS),
    SOFT_POP("Soft Pop", SfxCategory.TRANSITIONS, isIslamicSafe = true),

    // 2. Typography & Text Animation SFX
    TYPEWRITER("Typewriter Key", SfxCategory.TYPOGRAPHY),
    KEYBOARD_TYPING("Keyboard Typing", SfxCategory.TYPOGRAPHY),
    PEN_WRITING("Pen on Paper", SfxCategory.TYPOGRAPHY),
    PENCIL_SCRIBBLE("Pencil Scribble", SfxCategory.TYPOGRAPHY),
    TEXT_POP("Text Pop", SfxCategory.TYPOGRAPHY, isIslamicSafe = true),
    MARKER_HIGHLIGHT("Marker Highlight", SfxCategory.TYPOGRAPHY),
    CHALK_WRITING("Chalk Writing", SfxCategory.TYPOGRAPHY),
    STAMP_IMPACT("Stamp Impact", SfxCategory.TYPOGRAPHY),
    DIGITAL_GLITCH("Digital Glitch", SfxCategory.TYPOGRAPHY),
    DATA_TELEMETRY("Data Telemetry", SfxCategory.TYPOGRAPHY),
    SCIFI_BEEP("Sci-Fi Beep", SfxCategory.TYPOGRAPHY),

    // 3. UI, Button & Notification SFX
    MOUSE_CLICK("Mouse Click", SfxCategory.UI_NOTIFICATIONS),
    SOFT_TAP("Soft Tap", SfxCategory.UI_NOTIFICATIONS),
    SWITCH_TOGGLE("Switch Toggle", SfxCategory.UI_NOTIFICATIONS),
    CAMERA_SHUTTER("Camera Shutter", SfxCategory.UI_NOTIFICATIONS),
    NOTIFICATION_DING("Notification Ding", SfxCategory.UI_NOTIFICATIONS),
    BELL_RING("Bell Ring", SfxCategory.UI_NOTIFICATIONS),
    CHIME("Chime", SfxCategory.UI_NOTIFICATIONS, isIslamicSafe = true),
    MESSAGE_SENT("Message Sent", SfxCategory.UI_NOTIFICATIONS),
    CHAT_TONE("Chat / WhatsApp", SfxCategory.UI_NOTIFICATIONS),
    LIKE_POP("Like Pop", SfxCategory.UI_NOTIFICATIONS),
    SUBSCRIBE_BELL("Subscribe Bell", SfxCategory.UI_NOTIFICATIONS),
    COIN_CHIME("Coins / Cash Register", SfxCategory.UI_NOTIFICATIONS),
    AGREE_RIGHT("Correct / Agree Ding", SfxCategory.UI_NOTIFICATIONS),
    WRONG_BUZZ("Wrong Buzzer", SfxCategory.UI_NOTIFICATIONS),
    ERROR_BEEP("Error Beep", SfxCategory.UI_NOTIFICATIONS),
    LEVEL_UP("Level Up", SfxCategory.UI_NOTIFICATIONS),

    // 4. Cinematic, Dramatic & Suspense SFX
    CINEMATIC_RISER("Cinematic Riser", SfxCategory.CINEMATIC),
    TENSION_BUILD("Tension Build-up", SfxCategory.CINEMATIC),
    REVERSE_CYMBAL("Reverse Cymbal", SfxCategory.CINEMATIC),
    HEARTBEAT("Heartbeat", SfxCategory.CINEMATIC),
    CINEMATIC_BOOM("Cinematic Boom", SfxCategory.CINEMATIC),
    BASS_DROP("Bass Drop", SfxCategory.CINEMATIC),
    WARNING_THUD("Deep Impact / Alert", SfxCategory.CINEMATIC),
    VINE_BOOM("Vine Boom", SfxCategory.CINEMATIC),
    ANGRY_BOOM("Angry Sub Hit", SfxCategory.CINEMATIC),
    SUSPENSE_DRONE("Suspense Drone", SfxCategory.CINEMATIC),
    HORROR_STINGER("Horror Stinger", SfxCategory.CINEMATIC),
    MYSTERY_WIND("Mystery Wind", SfxCategory.CINEMATIC, isIslamicSafe = true),
    DRAMATIC_REVEAL("Dramatic Reveal", SfxCategory.CINEMATIC),
    DUN_DUN_DUN("Dun Dun Dun", SfxCategory.CINEMATIC),

    // 5. Comedy, Cartoon & Funny SFX
    BOING("Boing (Spring)", SfxCategory.COMEDY),
    SLIP_PEEL("Slip / Banana Peel", SfxCategory.COMEDY),
    CARTOON_RUN("Cartoon Run", SfxCategory.COMEDY),
    ZIP_OUT("Zip Out", SfxCategory.COMEDY),
    CRICKET_CHIRP("Cricket Chirping", SfxCategory.COMEDY),
    SAD_TROMBONE("Sad Trombone", SfxCategory.COMEDY),
    WAH_WAH("Wah Wah Wah", SfxCategory.COMEDY),
    LAUGH("Laugh Track", SfxCategory.COMEDY),
    RIMSHOT("Rimshot", SfxCategory.COMEDY),
    BONK("Bonk", SfxCategory.COMEDY),
    PUNCH("Punch", SfxCategory.COMEDY),
    SLAP("Slap", SfxCategory.COMEDY),
    GLASS_SHATTER("Glass Shatter", SfxCategory.COMEDY),
    RECORD_SCRATCH("Record Scratch", SfxCategory.COMEDY),

    // 6. Human Voices & Crowd Reactions SFX
    CROWD_CHEER("Crowd Cheering", SfxCategory.VOICES_CROWD),
    APPLAUSE("Applause / Clapping", SfxCategory.VOICES_CROWD),
    CROWD_GASP("Crowd Gasp", SfxCategory.VOICES_CROWD),
    CROWD_BOO("Crowd Boo", SfxCategory.VOICES_CROWD),
    EVIL_LAUGH("Evil Laugh", SfxCategory.VOICES_CROWD),
    BABY_LAUGH("Baby Laugh", SfxCategory.VOICES_CROWD),
    CRY_SAD("Crying / Sobbing", SfxCategory.VOICES_CROWD),
    SIGH("Sigh", SfxCategory.VOICES_CROWD),
    SCREAM("Scream", SfxCategory.VOICES_CROWD),
    COUGH("Cough", SfxCategory.VOICES_CROWD),
    SNORING("Snoring", SfxCategory.VOICES_CROWD),
    FOOTSTEPS("Footsteps", SfxCategory.VOICES_CROWD),

    // 7. Nature & Weather SFX
    RAIN_FALLING("Rain Falling", SfxCategory.NATURE_WEATHER, isIslamicSafe = true),
    THUNDERSTORM("Heavy Thunderstorm", SfxCategory.NATURE_WEATHER),
    LIGHTNING_CRACK("Lightning Crack", SfxCategory.NATURE_WEATHER),
    WATER_DRIP("Water Drip", SfxCategory.NATURE_WEATHER, isIslamicSafe = true),
    OCEAN_WAVES("Ocean Waves", SfxCategory.NATURE_WEATHER, isIslamicSafe = true),
    RIVER_FLOW("River Flowing", SfxCategory.NATURE_WEATHER, isIslamicSafe = true),
    WIND_BLOW("Wind Blowing", SfxCategory.NATURE_WEATHER, isIslamicSafe = true),
    HOWLING_WIND("Howling Wind", SfxCategory.NATURE_WEATHER),
    FIRE_CRACKLE("Fire Crackling", SfxCategory.NATURE_WEATHER),
    EXPLOSION("Explosion", SfxCategory.NATURE_WEATHER),
    VILLAGE_MORNING("Village Morning", SfxCategory.NATURE_WEATHER, isIslamicSafe = true),
    NIGHT_CRICKETS("Night Crickets", SfxCategory.NATURE_WEATHER, isIslamicSafe = true),
    CLOCK_TICK("Clock Ticking", SfxCategory.NATURE_WEATHER),
    ALARM_CLOCK("Alarm Clock", SfxCategory.NATURE_WEATHER),

    // 8. Animals & Birds SFX
    BIRDS_CHIRP("Birds Chirping", SfxCategory.ANIMALS_BIRDS, isIslamicSafe = true),
    ROOSTER_CROW("Rooster Crow", SfxCategory.ANIMALS_BIRDS),
    CROW_CAW("Crow Cawing", SfxCategory.ANIMALS_BIRDS),
    OWL_HOOT("Owl Hoot", SfxCategory.ANIMALS_BIRDS),
    EAGLE_SCREECH("Eagle Screech", SfxCategory.ANIMALS_BIRDS),
    LION_ROAR("Lion Roar", SfxCategory.ANIMALS_BIRDS),
    TIGER_GROWL("Tiger Growl", SfxCategory.ANIMALS_BIRDS),
    DOG_BARK("Dog Barking", SfxCategory.ANIMALS_BIRDS),
    CAT_MEOW("Cat Meow", SfxCategory.ANIMALS_BIRDS),
    COW_MOO("Cow Moo", SfxCategory.ANIMALS_BIRDS),
    HORSE_NEIGH("Horse Neigh", SfxCategory.ANIMALS_BIRDS),
    WOLF_HOWL("Wolf Howl", SfxCategory.ANIMALS_BIRDS),
    FROG_CROAK("Frog Croak", SfxCategory.ANIMALS_BIRDS),

    // 9. Vehicles & City Ambience SFX
    CAR_HORN("Car Horn", SfxCategory.VEHICLES_CITY),
    TRAFFIC_JAM("Traffic Ambience", SfxCategory.VEHICLES_CITY),
    ENGINE_START("Car Engine Start", SfxCategory.VEHICLES_CITY),
    TIRE_SCREECH("Tire Screech", SfxCategory.VEHICLES_CITY),
    CAR_CRASH("Car Crash", SfxCategory.VEHICLES_CITY),
    POLICE_SIREN("Police Siren", SfxCategory.VEHICLES_CITY),
    AMBULANCE_SIREN("Ambulance Siren", SfxCategory.VEHICLES_CITY),
    TRAIN_HORN("Train Horn & Track", SfxCategory.VEHICLES_CITY),
    AIRPLANE_FLYBY("Airplane Flyby", SfxCategory.VEHICLES_CITY),
    HELICOPTER_BLADES("Helicopter Blades", SfxCategory.VEHICLES_CITY),
    BOAT_HORN("Boat / Launch Horn", SfxCategory.VEHICLES_CITY),
    BICYCLE_BELL("Bicycle Bell", SfxCategory.VEHICLES_CITY),

    // 10. Action, Weapons & Sports SFX
    SWORD_CLASH("Sword Clash", SfxCategory.ACTION_SPORTS),
    GUN_SHOT("Gun Shot", SfxCategory.ACTION_SPORTS),
    LASER_GUN("Laser Gun", SfxCategory.ACTION_SPORTS),
    ARROW_WHOOSH("Arrow Whoosh", SfxCategory.ACTION_SPORTS),
    VICTORY("Victory Fanfare", SfxCategory.ACTION_SPORTS),
    REFEREE_WHISTLE("Referee Whistle", SfxCategory.ACTION_SPORTS),
    FOOTBALL_KICK("Football Kick", SfxCategory.ACTION_SPORTS),
    CRICKET_HIT("Cricket Bat Hit", SfxCategory.ACTION_SPORTS),
    STADIUM_ROAR("Stadium Roar", SfxCategory.ACTION_SPORTS),
    BOXING_BELL("Boxing Bell", SfxCategory.ACTION_SPORTS),

    // 11. Islamic & Traditional / Political SFX
    NASHEED_HUM("Soft Nasheed Hum", SfxCategory.ISLAMIC_POLITICAL, isIslamicSafe = true),
    WIND_CHIME("Wind Chime", SfxCategory.ISLAMIC_POLITICAL, isIslamicSafe = true),
    PAGE_FLIP("Page Flip (Quran/Book)", SfxCategory.ISLAMIC_POLITICAL, isIslamicSafe = true),
    MOSQUE_AMBIENCE("Mosque Ambience", SfxCategory.ISLAMIC_POLITICAL, isIslamicSafe = true),
    SOFT_ECHO_CHIME("Echo / Reverb Tone", SfxCategory.ISLAMIC_POLITICAL, isIslamicSafe = true),
    MEGAPHONE_FEEDBACK("Megaphone / Mic", SfxCategory.ISLAMIC_POLITICAL),
    RALLY_CHANT("Rally Crowd Chant", SfxCategory.ISLAMIC_POLITICAL),
    DRUM_BEAT("Rally Drum Beat", SfxCategory.ISLAMIC_POLITICAL),

    // === Section 11 Expanded SFX (ক–জ) ===
    // ক) Transitions & UI
    CAMERA_FLASH("Camera Flash Pop", SfxCategory.UI_NOTIFICATIONS),

    // খ) Human Emotions & Vocal SFX
    LAUGH_LOUD("Loud Laugh (অট্টহাসি)", SfxCategory.VOICES_CROWD),
    CHUCKLE_SOFT("Soft Chuckle (মুচকি হাসি)", SfxCategory.VOICES_CROWD),
    SARCASTIC_LAUGH("Sarcastic Laugh (বিদ্রূপ হাসি)", SfxCategory.VOICES_CROWD),
    WAIL_CRY("Loud Wailing Cry (চিৎকার কান্না)", SfxCategory.VOICES_CROWD),
    PANTING("Panting / Out of Breath (হাঁপানো)", SfxCategory.VOICES_CROWD),
    THROAT_CLEAR("Throat Clear (গলা খাঁকারি)", SfxCategory.VOICES_CROWD),
    SNEEZE("Sneeze (হাঁচি)", SfxCategory.VOICES_CROWD),
    WHISPER_VOICE("Whispering (ফিসফিসানি)", SfxCategory.VOICES_CROWD),
    CROWD_MURMUR("Crowd Murmur (ভিড়ের গুঞ্জন)", SfxCategory.VOICES_CROWD),
    WHISTLE_CHEER("Cheer Whistle (শিস দেওয়া)", SfxCategory.VOICES_CROWD),

    // গ) Action, Fight & Movement
    FOOTSTEPS_DIRT("Footsteps on Dirt (মাটির রাস্তা)", SfxCategory.ACTION_SPORTS),
    RUNNING_STEPS("Running Footsteps (দৌড়ানো)", SfxCategory.ACTION_SPORTS),
    BODY_FALL_THUD("Body Fall / Thud (পড়ে যাওয়া)", SfxCategory.ACTION_SPORTS),
    DISH_BREAK("Dish / Plate Break (থালা ভাঙা)", SfxCategory.ACTION_SPORTS),
    CHAIR_FALL("Chair Tipping Over (চেয়ার উল্টানো)", SfxCategory.ACTION_SPORTS),
    DOOR_CREAK("Wooden Door Creak (দরজা ক্যাঁচক্যাঁচ)", SfxCategory.ACTION_SPORTS),
    DOOR_SLAM("Door Slam (সজোরে দরজা)", SfxCategory.ACTION_SPORTS),
    DOOR_KNOCK("Door Knock (কড়া নাড়া)", SfxCategory.ACTION_SPORTS),

    // ঘ) Village & Nature Ambience
    FOX_HOWL("Fox Howl (শেয়ালের হুক্কাহুয়া)", SfxCategory.NATURE_WEATHER),
    THUNDER_RUMBLE("Distant Thunder Rumble (মেঘের গর্জন)", SfxCategory.NATURE_WEATHER, isIslamicSafe = true),
    BOAT_PADDLE("Boat Oar Splash (বৈঠা বাওয়া)", SfxCategory.NATURE_WEATHER, isIslamicSafe = true),
    WATER_SPLASH("Water Jump Splash (পানিতে ঝাঁপ)", SfxCategory.NATURE_WEATHER, isIslamicSafe = true),
    TUBEWELL_PUMP("Tubewell Pumping (টিউবওয়েল)", SfxCategory.NATURE_WEATHER, isIslamicSafe = true),
    DHEKI_POUND("Dheki Rice Pound (ঢেঁকির শব্দ)", SfxCategory.NATURE_WEATHER, isIslamicSafe = true),

    // ঙ) City, Market & Vehicle SFX
    BUS_HORN("Bus Air Horn (বাসের হর্ন)", SfxCategory.VEHICLES_CITY),
    TRUCK_HORN("Truck Heavy Horn (ট্রাকের হর্ন)", SfxCategory.VEHICLES_CITY),
    MOTORCYCLE_REV("Motorcycle Rev (মোটরসাইকেল)", SfxCategory.VEHICLES_CITY),
    RICKSHAW_BELL("Rickshaw Bell (রিকশার বেল)", SfxCategory.VEHICLES_CITY),
    TRAIN_CHUG("Train Track Chug (রেলগাড়ি ঝকঝক)", SfxCategory.VEHICLES_CITY),
    BAZAAR_CROWD("Bazaar Ambience (হাটবাজার কোলাহল)", SfxCategory.VEHICLES_CITY),
    TEA_SPOON_STIR("Tea Cup Spoon Stir (চায়ের কাপ)", SfxCategory.VEHICLES_CITY),
    MONEY_COUNTING("Cash Counting (টাকা গোনা)", SfxCategory.VEHICLES_CITY),

    // চ) Political, Office & Official SFX
    MIC_TEST_ECHO("Mic Hello Test Echo (মাইক টেস্ট)", SfxCategory.ISLAMIC_POLITICAL),
    FIRE_TRUCK_BELL("Fire Service Bell (ফায়ার সার্ভিস)", SfxCategory.ISLAMIC_POLITICAL),
    HANDCUFF_CLICK("Handcuff Lock Click (হ্যান্ডকাপ)", SfxCategory.ISLAMIC_POLITICAL),
    COURT_GAVEL("Court Gavel (বিচারকের হাতুড়ি)", SfxCategory.ISLAMIC_POLITICAL),
    SCHOOL_BELL("School Closing Bell (স্কুলের ঘণ্টা)", SfxCategory.ISLAMIC_POLITICAL),
    PHONE_RINGTONE("Mobile Ringtone (রিংটোন)", SfxCategory.UI_NOTIFICATIONS),
    AZAN_AMBIENCE("Soft Azan Call Tone (আজানের ধ্বনি)", SfxCategory.ISLAMIC_POLITICAL, isIslamicSafe = true),
    TEMPLE_BELL("Sacred Bell (ঘণ্টার শব্দ)", SfxCategory.ISLAMIC_POLITICAL),

    // ছ) Animals, Birds & Insects
    GOAT_BLEAT("Goat Bleat (ছাগলের ম্যা-ম্যা)", SfxCategory.ANIMALS_BIRDS),
    SNAKE_HISS("Snake Hiss (সাপের ফোঁসফোঁস)", SfxCategory.ANIMALS_BIRDS),
    BAT_WINGS("Bat Wing Flaps (বাদুড়ের ডানা)", SfxCategory.ANIMALS_BIRDS),
    CUCKOO_KOOHU("Cuckoo Call (কোকিলের কুহু)", SfxCategory.ANIMALS_BIRDS, isIslamicSafe = true),
    DUCK_QUACK("Duck Quack (হাঁসের প্যাক-প্যাক)", SfxCategory.ANIMALS_BIRDS),
    MOSQUITO_BUZZ("Mosquito / Fly Buzz (মশার ভনভন)", SfxCategory.ANIMALS_BIRDS),

    // জ) Background Music / Moods (BGM)
    BGM_SAD_FLUTE_PIANO("Sad Flute & Piano (দুঃখ ও আবেগ)", SfxCategory.BACKGROUND_MUSIC, isBgm = true),
    BGM_SUSPENSE_THRILLER("Suspense & Thriller (রহস্য ও থ্রিলার)", SfxCategory.BACKGROUND_MUSIC, isBgm = true),
    BGM_HORROR_SCARY("Horror & Scary (ভৌতিক ও ভয়)", SfxCategory.BACKGROUND_MUSIC, isBgm = true),
    BGM_FUNNY_COMEDY("Funny Comedy Bounce (হাস্যরসাত্মক)", SfxCategory.BACKGROUND_MUSIC, isBgm = true),
    BGM_ACTION_CHASE("Action & Chase Pulse (অ্যাকশন ও ধাওয়া)", SfxCategory.BACKGROUND_MUSIC, isBgm = true)
}

object SfxCatalog {
    val ISLAMIC_POOL: List<SfxCueType> = listOf(
        SfxCueType.NASHEED_HUM,
        SfxCueType.PAGE_FLIP,
        SfxCueType.MOSQUE_AMBIENCE,
        SfxCueType.WIND_CHIME,
        SfxCueType.SOFT_ECHO_CHIME
    )

    val BGM_POOL: List<SfxCueType> = listOf(
        SfxCueType.BGM_SAD_FLUTE_PIANO,
        SfxCueType.BGM_SUSPENSE_THRILLER,
        SfxCueType.BGM_HORROR_SCARY,
        SfxCueType.BGM_FUNNY_COMEDY,
        SfxCueType.BGM_ACTION_CHASE
    )

    val byCategory: Map<SfxCategory, List<SfxCueType>> by lazy {
        SfxCueType.entries.groupBy { it.category }
    }

    fun cuesIn(category: SfxCategory): List<SfxCueType> = byCategory[category].orEmpty()

    fun resolveFromJson(raw: String): SfxCueType {
        if (raw == "PEN_STROKE") return SfxCueType.SOFT_POP
        return runCatching { SfxCueType.valueOf(raw) }.getOrDefault(SfxCueType.POP)
    }

    fun resolveBgmFromKey(raw: String): SfxCueType? {
        if (raw.isBlank()) return null
        return runCatching { SfxCueType.valueOf(raw) }.getOrNull()?.takeIf { it.isBgm }
    }

    /**
     * Smart Anti-Repeat Rule: picks the first candidate different from [previousCue].
     * If [isIslamicContext] is true, strictly filters out non-Islamic cues (never mixes
     * political, meme, or comedy sounds into Islamic/religious slides).
     */
    fun pickNonRepeating(
        candidates: List<SfxCueType>,
        previousCue: SfxCueType?,
        isIslamicContext: Boolean = false
    ): SfxCueType {
        val pool = if (isIslamicContext) {
            val safe = candidates.filter { it.isIslamicSafe }
            safe.ifEmpty { ISLAMIC_POOL }
        } else {
            candidates.ifEmpty { listOf(SfxCueType.WHOOSH, SfxCueType.POP, SfxCueType.SLIDE_IN) }
        }
        val firstFresh = pool.firstOrNull { it != previousCue }
        if (firstFresh != null) return firstFresh

        // Fallback to a fresh sibling in the same category (or Islamic pool)
        val fallbackPool = if (isIslamicContext) {
            ISLAMIC_POOL
        } else {
            cuesIn(pool.first().category)
        }
        return fallbackPool.firstOrNull { it != previousCue } ?: pool.first()
    }
}

/**
 * Section 11 (ক–জ): Bengali-organized SFX & BGM Library groups for the interactive Sound Studio UI.
 */
object SfxSection11Groups {
    data class Group(
        val id: String,
        val titleBn: String,
        val items: List<Pair<SfxCueType, String>>
    )

    val ALL_GROUPS: List<Group> = listOf(
        Group(
            "trans", "ক) ট্রানজিশন ও ইউআই", listOf(
                SfxCueType.SWOOSH to "সুইশ / হুশ",
                SfxCueType.WHOOSH to "হুশ (Whoosh)",
                SfxCueType.POP to "পপ (Pop)",
                SfxCueType.MOUSE_CLICK to "ক্লিক (Click)",
                SfxCueType.CINEMATIC_BOOM to "সিনেমাটিক বুম",
                SfxCueType.BASS_DROP to "ড্রপ (Bass Drop)",
                SfxCueType.CLOCK_TICK to "ঘড়ির টিকটিক",
                SfxCueType.ALARM_CLOCK to "অ্যালার্ম ঘণ্টা",
                SfxCueType.CAMERA_SHUTTER to "ক্যামেরার শাটার",
                SfxCueType.CAMERA_FLASH to "ক্যামেরা ফ্ল্যাশ",
                SfxCueType.PAGE_FLIP to "পেজ টার্ন (পাতা উল্টানো)"
            )
        ),
        Group(
            "human", "খ) মানুষের আবেগ ও শব্দ", listOf(
                SfxCueType.LAUGH_LOUD to "অট্টহাসি",
                SfxCueType.CHUCKLE_SOFT to "মুচকি হাসি",
                SfxCueType.BABY_LAUGH to "শিশুদের খিলখিল হাসি",
                SfxCueType.SARCASTIC_LAUGH to "বিদ্রূপাত্মক হাসি",
                SfxCueType.EVIL_LAUGH to "ভিলেনের হাসি",
                SfxCueType.CRY_SAD to "ফুঁপিয়ে কান্না",
                SfxCueType.WAIL_CRY to "চিৎকার করে কান্না",
                SfxCueType.SIGH to "দীর্ঘশ্বাস ফেলা",
                SfxCueType.PANTING to "হাঁপানো",
                SfxCueType.SCREAM to "ভয়ের চিৎকার",
                SfxCueType.THROAT_CLEAR to "গলা খাঁকারি",
                SfxCueType.COUGH to "কাশি",
                SfxCueType.SNEEZE to "হাঁচি",
                SfxCueType.WHISPER_VOICE to "ফিসফিসানি",
                SfxCueType.CROWD_MURMUR to "ভিড়ের গুঞ্জন",
                SfxCueType.APPLAUSE to "হাততালি / করতালি",
                SfxCueType.WHISTLE_CHEER to "শিস দেওয়া"
            )
        ),
        Group(
            "action", "গ) হাঁটাচলা ও অ্যাকশন", listOf(
                SfxCueType.FOOTSTEPS_DIRT to "মাটির রাস্তায় হাঁটা",
                SfxCueType.FOOTSTEPS to "পাকা মেঝেতে জুতা",
                SfxCueType.RUNNING_STEPS to "দৌড়ানোর শব্দ",
                SfxCueType.SLAP to "চড় (Slap)",
                SfxCueType.PUNCH to "ঘুষি (Punch)",
                SfxCueType.BODY_FALL_THUD to "ধাক্কা / পড়ে যাওয়া",
                SfxCueType.GLASS_SHATTER to "কাঁচ ভাঙা",
                SfxCueType.DISH_BREAK to "থালা-বাসন ভাঙা",
                SfxCueType.CHAIR_FALL to "চেয়ার উল্টে পড়া",
                SfxCueType.DOOR_CREAK to "দরজা ক্যাঁচক্যাঁচ",
                SfxCueType.DOOR_SLAM to "সজোরে দরজা লাগানো",
                SfxCueType.DOOR_KNOCK to "দরজায় কড়া নাড়া"
            )
        ),
        Group(
            "village", "ঘ) গ্রামীণ ও প্রকৃতি", listOf(
                SfxCueType.ROOSTER_CROW to "মোরগের ডাক",
                SfxCueType.BIRDS_CHIRP to "পাখির কিচিরমিচির",
                SfxCueType.WIND_BLOW to "বাতাসের শোঁ শোঁ",
                SfxCueType.NIGHT_CRICKETS to "ঝিঁঝিঁ পোকার ডাক",
                SfxCueType.FOX_HOWL to "শেয়ালের হুক্কাহুয়া",
                SfxCueType.OWL_HOOT to "পেঁচার ডাক",
                SfxCueType.DOG_BARK to "রাতের কুকুরের ডাক",
                SfxCueType.THUNDER_RUMBLE to "মেঘের গর্জন",
                SfxCueType.LIGHTNING_CRACK to "বজ্রপাত",
                SfxCueType.RAIN_FALLING to "ঝুম বৃষ্টি",
                SfxCueType.RIVER_FLOW to "নদীর ঢেউ",
                SfxCueType.BOAT_PADDLE to "নৌকার বৈঠা",
                SfxCueType.WATER_SPLASH to "পানিতে ঝাঁপ",
                SfxCueType.TUBEWELL_PUMP to "টিউবওয়েল চাপা",
                SfxCueType.FIRE_CRACKLE to "মাটির চুলার আগুন",
                SfxCueType.DHEKI_POUND to "ঢেঁকির শব্দ"
            )
        ),
        Group(
            "city", "ঙ) শহর ও যানবাহন", listOf(
                SfxCueType.BUS_HORN to "বাসের হর্ন",
                SfxCueType.TRUCK_HORN to "ট্রাকের হর্ন",
                SfxCueType.CAR_HORN to "কারের হর্ন",
                SfxCueType.MOTORCYCLE_REV to "মোটরসাইকেল স্টার্ট",
                SfxCueType.ENGINE_START to "ইঞ্জিন স্টার্ট",
                SfxCueType.RICKSHAW_BELL to "রিকশার বেল (টুনটুন)",
                SfxCueType.BICYCLE_BELL to "সাইকেলের বেল",
                SfxCueType.TRAIN_CHUG to "রেলগাড়ির ঝকঝক",
                SfxCueType.TRAIN_HORN to "ট্রেনের হুইসেল",
                SfxCueType.BOAT_HORN to "লঞ্চের ভেঁপু",
                SfxCueType.BAZAAR_CROWD to "হাটবাজারের কোলাহল",
                SfxCueType.TEA_SPOON_STIR to "চায়ের কাপে চামচ",
                SfxCueType.MONEY_COUNTING to "টাকা গোনার শব্দ"
            )
        ),
        Group(
            "official", "চ) রাজনৈতিক ও অফিস", listOf(
                SfxCueType.MIC_TEST_ECHO to "মাইক হ্যালো টেস্টিং",
                SfxCueType.MEGAPHONE_FEEDBACK to "মাইকের ইকো",
                SfxCueType.RALLY_CHANT to "স্লোগানের আওয়াজ",
                SfxCueType.POLICE_SIREN to "পুলিশের সাইরেন",
                SfxCueType.AMBULANCE_SIREN to "অ্যাম্বুলেন্স সাইরেন",
                SfxCueType.FIRE_TRUCK_BELL to "ফায়ার সার্ভিসের ঘণ্টা",
                SfxCueType.HANDCUFF_CLICK to "হ্যান্ডকাপ লাগানো",
                SfxCueType.COURT_GAVEL to "বিচারকের হাতুড়ি",
                SfxCueType.SCHOOL_BELL to "স্কুলের ছুটির ঘণ্টা",
                SfxCueType.PHONE_RINGTONE to "মোবাইলের রিংটোন",
                SfxCueType.CHAT_TONE to "মেসেজ নোটিফিকেশন",
                SfxCueType.KEYBOARD_TYPING to "কিবোর্ড টাইপিং",
                SfxCueType.AZAN_AMBIENCE to "আজানের ধ্বনি",
                SfxCueType.TEMPLE_BELL to "ঘণ্টার শব্দ"
            )
        ),
        Group(
            "animals", "ছ) পশু-পাখি ও পোকা", listOf(
                SfxCueType.COW_MOO to "গরুর হাম্বা ডাক",
                SfxCueType.GOAT_BLEAT to "ছাগলের ম্যা-ম্যা",
                SfxCueType.CAT_MEOW to "বিড়ালের ম্যাও",
                SfxCueType.DOG_BARK to "কুকুরের ঘেউ ঘেউ",
                SfxCueType.TIGER_GROWL to "বাঘের গর্জন",
                SfxCueType.SNAKE_HISS to "সাপের ফোঁসফোঁস",
                SfxCueType.BAT_WINGS to "বাদুড়ের ডানা ঝাপটা",
                SfxCueType.CROW_CAW to "কাকের কা-কা",
                SfxCueType.CUCKOO_KOOHU to "কোকিলের কুহু",
                SfxCueType.DUCK_QUACK to "হাঁসের প্যাক-প্যাক",
                SfxCueType.MOSQUITO_BUZZ to "মশা-মাছির ভনভন",
                SfxCueType.FROG_CROAK to "ব্যাঙের ঘ্যাঙর ঘ্যাঙ"
            )
        ),
        Group(
            "bgm", "জ) ব্যাকগ্রাউন্ড মিউজিক (BGM)", listOf(
                SfxCueType.BGM_SAD_FLUTE_PIANO to "আবেগঘন বাঁশি ও পিয়ানো",
                SfxCueType.BGM_SUSPENSE_THRILLER to "সাসপেন্স ও থ্রিলার",
                SfxCueType.BGM_HORROR_SCARY to "ভৌতিক ও ভয়ের মিউজিক",
                SfxCueType.BGM_FUNNY_COMEDY to "হাস্যরসাত্মক / কমেডি",
                SfxCueType.BGM_ACTION_CHASE to "অ্যাকশন ও ধাওয়া"
            )
        )
    )
}
