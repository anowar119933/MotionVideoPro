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
    ISLAMIC_POLITICAL("Islamic & Political", "Islamic/Rally")
}

enum class SfxCueType(
    val label: String,
    val category: SfxCategory,
    val isIslamicSafe: Boolean = false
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
    DRUM_BEAT("Rally Drum Beat", SfxCategory.ISLAMIC_POLITICAL)
}

object SfxCatalog {
    val ISLAMIC_POOL: List<SfxCueType> = listOf(
        SfxCueType.NASHEED_HUM,
        SfxCueType.PAGE_FLIP,
        SfxCueType.MOSQUE_AMBIENCE,
        SfxCueType.WIND_CHIME,
        SfxCueType.SOFT_ECHO_CHIME
    )

    val byCategory: Map<SfxCategory, List<SfxCueType>> by lazy {
        SfxCueType.entries.groupBy { it.category }
    }

    fun cuesIn(category: SfxCategory): List<SfxCueType> = byCategory[category].orEmpty()

    fun resolveFromJson(raw: String): SfxCueType {
        if (raw == "PEN_STROKE") return SfxCueType.SOFT_POP
        return runCatching { SfxCueType.valueOf(raw) }.getOrDefault(SfxCueType.POP)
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
