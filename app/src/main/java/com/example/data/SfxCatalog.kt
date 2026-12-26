package com.example.data

/**
 * 5-Category Modern Studio SFX Library (100 crisp 0.5s / 1.0s effects).
 * Every cue is procedurally synthesized 100% offline in device RAM at 22,050 Hz.
 */
enum class SfxCategory(val label: String, val shortLabel: String, val labelBn: String) {
    PROMO_WHOOSH(
        label = "Promo & Ad: Whooshes & Transitions",
        shortLabel = "Whooshes (20)",
        labelBn = "১. প্রোমো হুশ ও ট্রানজিশন"
    ),
    PROMO_IMPACT(
        label = "Promo & Ad: Reveals, Impacts & Hits",
        shortLabel = "Impacts (20)",
        labelBn = "২. রিভিল, ইমপ্যাক্ট ও হিট"
    ),
    TECH_UI(
        label = "Tech, UI & HUD Clicks",
        shortLabel = "Tech/UI (20)",
        labelBn = "৩. টেক, ইউআই ও HUD ক্লিক"
    ),
    SCIFI_GLITCH(
        label = "Sci-Fi, Glitch & Digital FX",
        shortLabel = "Sci-Fi/FX (20)",
        labelBn = "৪. সাই-ফাই, গ্লিচ ও ডিজিটাল"
    ),
    GAMING_POWER(
        label = "Gaming Impacts, Power & Alerts",
        shortLabel = "Gaming (20)",
        labelBn = "৫. গেমিং ইমপ্যাক্ট ও অ্যালার্ট"
    )
}

enum class SfxCueType(
    val label: String,
    val category: SfxCategory,
    val durationSec: Float,
    val description: String,
    val isIslamicSafe: Boolean = false,
    val isBgm: Boolean = false
) {
    // === 1. Promo & Ad: Whooshes & Transitions (01–20) ===
    FAST_AIR_WHOOSH("Fast Air Whoosh", SfxCategory.PROMO_WHOOSH, 0.5f, "Crisp directional wind swipe left to right", isIslamicSafe = true),
    WHIP_PAN_SWOOSH("Whip Pan Swoosh", SfxCategory.PROMO_WHOOSH, 0.5f, "Sharp high-speed whip transition"),
    SUB_WHOOSH("Sub Whoosh", SfxCategory.PROMO_WHOOSH, 1.0f, "Deep low-end cinematic transition sweep", isIslamicSafe = true),
    REVERSE_WHOOSH("Reverse Whoosh", SfxCategory.PROMO_WHOOSH, 0.5f, "Fast backward suction build-up", isIslamicSafe = true),
    SOFT_SILK_SWISH("Soft Silk Swish", SfxCategory.PROMO_WHOOSH, 0.5f, "Gentle cloth-like smooth slide", isIslamicSafe = true),
    ZOOM_IN_SWEEP("Zoom In Sweep", SfxCategory.PROMO_WHOOSH, 0.5f, "Quick pitch-up camera zoom sound"),
    ZOOM_OUT_SWEEP("Zoom Out Sweep", SfxCategory.PROMO_WHOOSH, 0.5f, "Quick pitch-down camera zoom out"),
    PAPER_FLICK("Paper Flick", SfxCategory.PROMO_WHOOSH, 0.5f, "Crisp card or page flip transition", isIslamicSafe = true),
    AIR_BURST("Air Burst", SfxCategory.PROMO_WHOOSH, 0.5f, "Short pressurized air release", isIslamicSafe = true),
    DOUBLE_SWISH("Double Swish", SfxCategory.PROMO_WHOOSH, 1.0f, "Two rapid consecutive swoosh effects", isIslamicSafe = true),
    SHIMMER_WHOOSH("Shimmer Whoosh", SfxCategory.PROMO_WHOOSH, 1.0f, "Airy sweep with subtle high sparkle"),
    METAL_SWISH("Metal Swish", SfxCategory.PROMO_WHOOSH, 0.5f, "Thin blade-like fast zip sound"),
    SNAPPY_WIPE("Snappy Wipe", SfxCategory.PROMO_WHOOSH, 0.5f, "Tight commercial wipe transition", isIslamicSafe = true),
    BASS_GLIDE("Bass Glide", SfxCategory.PROMO_WHOOSH, 1.0f, "Smooth sliding low-frequency transition"),
    STATIC_WHOOSH("Static Whoosh", SfxCategory.PROMO_WHOOSH, 0.5f, "Brief white-noise sweep transition"),
    LIGHT_LEAK_SWEEP("Light Leak Sweep", SfxCategory.PROMO_WHOOSH, 1.0f, "Warm airy cinematic flash sweep", isIslamicSafe = true),
    QUICK_REWIND("Quick Rewind", SfxCategory.PROMO_WHOOSH, 0.5f, "Rapid tape rewind blip"),
    REVERSE_CYMBAL_SHORT("Reverse Cymbal Short", SfxCategory.PROMO_WHOOSH, 1.0f, "Tight metallic swell cut sharply"),
    SNAP_TRANSITION("Snap Transition", SfxCategory.PROMO_WHOOSH, 0.5f, "Crisp finger snap with slight echo"),
    VELOCITY_WHOOSH("Velocity Whoosh", SfxCategory.PROMO_WHOOSH, 0.5f, "Aggressive fast-motion pass-by"),

    // === 2. Promo & Ad: Reveals, Impacts & Hits (21–40) ===
    SUB_BASS_DROP("Sub Bass Drop", SfxCategory.PROMO_IMPACT, 1.0f, "Deep punchy low-frequency boom"),
    CLEAN_LOGO_BOOM("Clean Logo Boom", SfxCategory.PROMO_IMPACT, 1.0f, "Tight cinematic impact with clean decay"),
    SOFT_THUD("Soft Thud", SfxCategory.PROMO_IMPACT, 0.5f, "Muted modern bass hit for text pop-in", isIslamicSafe = true),
    PUNCHY_KICK_HIT("Punchy Kick Hit", SfxCategory.PROMO_IMPACT, 0.5f, "Dry energetic commercial beat hit"),
    GLASS_CHIME("Glass Chime", SfxCategory.PROMO_IMPACT, 1.0f, "Bright crystal bell ping for reveal", isIslamicSafe = true),
    SPARKLE_DING("Sparkle Ding", SfxCategory.PROMO_IMPACT, 1.0f, "Magical twinkling high-frequency reveal"),
    BUBBLE_POP("Bubble Pop", SfxCategory.PROMO_IMPACT, 0.5f, "Clean hollow pop for icon appearance", isIslamicSafe = true),
    CORK_POP("Cork Pop", SfxCategory.PROMO_IMPACT, 0.5f, "Sharp playful pop sound"),
    CAMERA_SHUTTER("Camera Shutter", SfxCategory.PROMO_IMPACT, 0.5f, "Classic crisp DSLR photo click", isIslamicSafe = true),
    FLASH_CHARGE_POP("Flash Charge Pop", SfxCategory.PROMO_IMPACT, 0.5f, "Camera flash ping and subtle hum"),
    CASH_REGISTER_DING("Cash Register Ding", SfxCategory.PROMO_IMPACT, 1.0f, "Bright metallic sale/discount bell"),
    COIN_FLIP_PING("Coin Flip Ping", SfxCategory.PROMO_IMPACT, 0.5f, "Crisp metallic flick and ring"),
    SUCCESS_CHIME("Success Chime", SfxCategory.PROMO_IMPACT, 1.0f, "Warm two-note major chord ping"),
    DRAMATIC_HIT_SHORT("Dramatic Hit Short", SfxCategory.PROMO_IMPACT, 1.0f, "Punchy brassy impact stab"),
    WOODBLOCK_KNOCK("Woodblock Knock", SfxCategory.PROMO_IMPACT, 0.5f, "Dry minimal accent hit", isIslamicSafe = true),
    GLASS_CLINK("Glass Clink", SfxCategory.PROMO_IMPACT, 0.5f, "Light delicate glass tap", isIslamicSafe = true),
    BALLOON_POP("Balloon Pop", SfxCategory.PROMO_IMPACT, 0.5f, "Sharp dry burst"),
    STAMP_SLAM("Stamp Slam", SfxCategory.PROMO_IMPACT, 0.5f, "Heavy crisp rubber stamp impact", isIslamicSafe = true),
    CRISP_CLAP("Crisp Clap", SfxCategory.PROMO_IMPACT, 0.5f, "Single tight hand clap accent"),
    CINEMATIC_SLAM("Cinematic Slam", SfxCategory.PROMO_IMPACT, 1.0f, "Deep metallic-layered impact hit"),

    // === 3. Tech, UI & HUD Clicks (41–60) ===
    UI_TAP_CLEAN("UI Tap Clean", SfxCategory.TECH_UI, 0.5f, "Minimal soft mobile screen tap", isIslamicSafe = true),
    MOUSE_CLICK_CRISP("Mouse Click Crisp", SfxCategory.TECH_UI, 0.5f, "Distinct tactile single click", isIslamicSafe = true),
    DOUBLE_CLICK("Double Click", SfxCategory.TECH_UI, 0.5f, "Quick two-tap mechanical mouse click", isIslamicSafe = true),
    TOGGLE_SWITCH_ON("Toggle Switch On", SfxCategory.TECH_UI, 0.5f, "Crisp upward digital snap"),
    TOGGLE_SWITCH_OFF("Toggle Switch Off", SfxCategory.TECH_UI, 0.5f, "Crisp downward muted snap"),
    SOFT_TICK("Soft Tick", SfxCategory.TECH_UI, 0.5f, "Subtle clockwork UI scroll tick", isIslamicSafe = true),
    KEYBOARD_TAP("Keyboard Tap", SfxCategory.TECH_UI, 0.5f, "Single mechanical key press", isIslamicSafe = true),
    ENTER_KEY_THUMP("Enter Key Thump", SfxCategory.TECH_UI, 0.5f, "Slightly deeper key confirmation hit", isIslamicSafe = true),
    HOVER_BLIP("Hover Blip", SfxCategory.TECH_UI, 0.5f, "Ultra-soft tiny sine wave beep"),
    HUD_SELECT("HUD Select", SfxCategory.TECH_UI, 0.5f, "Clean futuristic menu selection tone"),
    HUD_BACK("HUD Back", SfxCategory.TECH_UI, 0.5f, "Soft descending cancel beep"),
    NOTIFICATION_PING("Notification Ping", SfxCategory.TECH_UI, 1.0f, "Clear modern glass message tone"),
    ALERT_DOUBLE_BEEP("Alert Double Beep", SfxCategory.TECH_UI, 0.5f, "Two rapid sharp status beeps"),
    ACCESS_GRANTED("Access Granted", SfxCategory.TECH_UI, 1.0f, "Rising clean futuristic harmonic chime"),
    ACCESS_DENIED("Access Denied", SfxCategory.TECH_UI, 0.5f, "Low muted double error tone"),
    DATA_TICK_BURST("Data Tick Burst", SfxCategory.TECH_UI, 0.5f, "Rapid sequence of tiny digital ticks"),
    SCANNER_BEEP("Scanner Beep", SfxCategory.TECH_UI, 0.5f, "Crisp barcode or laser lock beep"),
    LOADING_COMPLETE("Loading Complete", SfxCategory.TECH_UI, 1.0f, "Bright soft synth resolution chime"),
    APP_OPEN_POP("App Open Pop", SfxCategory.TECH_UI, 0.5f, "Airy ascending bubble UI sound"),
    APP_CLOSE_WHOOSH("App Close Whoosh", SfxCategory.TECH_UI, 0.5f, "Subtle short downward fade", isIslamicSafe = true),

    // === 4. Sci-Fi, Glitch & Digital FX (61–80) ===
    CYBER_GLITCH_TEAR("Cyber Glitch Tear", SfxCategory.SCIFI_GLITCH, 0.5f, "Sharp digital stutter and static"),
    SHORT_STATIC_BURST("Short Static Burst", SfxCategory.SCIFI_GLITCH, 0.5f, "Brief crisp radio white noise"),
    BITCRUSH_ZAP("Bitcrush Zap", SfxCategory.SCIFI_GLITCH, 0.5f, "Crunchy retro digital distortion burst"),
    TAPE_STOP("Tape Stop", SfxCategory.SCIFI_GLITCH, 1.0f, "Sudden pitch-down vinyl/tape brake"),
    CRT_POWER_OFF("CRT Power Off", SfxCategory.SCIFI_GLITCH, 1.0f, "High whine collapsing into a click"),
    CRT_POWER_ON("CRT Power On", SfxCategory.SCIFI_GLITCH, 1.0f, "Low hum rising to sharp static snap"),
    LASER_SCAN_SWEEP("Laser Scan Sweep", SfxCategory.SCIFI_GLITCH, 1.0f, "High-tech frequency sweep up-down"),
    HOLOGRAM_FLICKER("Hologram Flicker", SfxCategory.SCIFI_GLITCH, 0.5f, "Subtle shimmering electrical buzz"),
    ELECTRIC_SPARK("Electric Spark", SfxCategory.SCIFI_GLITCH, 0.5f, "Sharp high-voltage snap crackle"),
    PLASMA_ZAP("Plasma Zap", SfxCategory.SCIFI_GLITCH, 0.5f, "Sleek sci-fi energy discharge"),
    EMP_PULSE("EMP Pulse", SfxCategory.SCIFI_GLITCH, 1.0f, "Tight electromagnetic bass drop sweep"),
    SIGNAL_DROP("Signal Drop", SfxCategory.SCIFI_GLITCH, 0.5f, "Descending pitch wobble glitch"),
    BINARY_BEEP("Binary Beep", SfxCategory.SCIFI_GLITCH, 0.5f, "Rapid micro computer chatter"),
    MODEM_CHIRP_SHORT("Modem Chirp Short", SfxCategory.SCIFI_GLITCH, 0.5f, "Quick synthesized data handshake"),
    RADAR_PING("Radar Ping", SfxCategory.SCIFI_GLITCH, 1.0f, "Resonant clean sonar pulse"),
    SERVO_WHIR("Servo Whir", SfxCategory.SCIFI_GLITCH, 0.5f, "Small robotic mechanical zoom/turn"),
    HYDRAULIC_HISS("Hydraulic Hiss", SfxCategory.SCIFI_GLITCH, 0.5f, "Tight pressurized air valve release"),
    BASS_GLITCH_DROP("Bass Glitch Drop", SfxCategory.SCIFI_GLITCH, 0.5f, "Chopped low-end digital crunch"),
    DIAL_TONE_BLIP("Dial Tone Blip", SfxCategory.SCIFI_GLITCH, 0.5f, "Brief clean telecom tone"),
    MATRIX_DECODE("Matrix Decode", SfxCategory.SCIFI_GLITCH, 1.0f, "Fast cascading metallic synth ticks"),

    // === 5. Gaming Impacts, Power & Alerts (81–100) ===
    ARMOR_IMPACT("Armor Impact", SfxCategory.GAMING_POWER, 0.5f, "Heavy metallic shield hit"),
    SWORD_CLASH("Sword Clash", SfxCategory.GAMING_POWER, 1.0f, "Sharp ringing steel-on-steel strike"),
    PUNCH_THUD("Punch Thud", SfxCategory.GAMING_POWER, 0.5f, "Meaty tight action hit"),
    LEVEL_UP_CHIME("Level Up Chime", SfxCategory.GAMING_POWER, 1.0f, "Bright ascending 4-note arpeggio"),
    POWER_UP_SWEEP("Power Up Sweep", SfxCategory.GAMING_POWER, 1.0f, "Energetic rising synth charge"),
    POWER_DOWN_DROP("Power Down Drop", SfxCategory.GAMING_POWER, 1.0f, "Falling low-energy synth shutdown"),
    COIN_COLLECT("Coin Collect", SfxCategory.GAMING_POWER, 0.5f, "Classic crisp dual-tone high ping"),
    LOOT_DROP_SPARKLE("Loot Drop Sparkle", SfxCategory.GAMING_POWER, 1.0f, "Warm metallic scatter and ring"),
    SHIELD_RECHARGE("Shield Recharge", SfxCategory.GAMING_POWER, 1.0f, "Rising airy energy hum"),
    CRITICAL_HIT("Critical Hit", SfxCategory.GAMING_POWER, 0.5f, "Sharp metallic punch with sub snap"),
    HEADSHOT_DING("Headshot Ding", SfxCategory.GAMING_POWER, 0.5f, "Crisp high-pitched metallic ping"),
    MENU_SCROLL_TICK("Menu Scroll Tick", SfxCategory.GAMING_POWER, 0.5f, "Soft wooden-digital tick"),
    ERROR_BUZZER("Error Buzzer", SfxCategory.GAMING_POWER, 0.5f, "Harsh low square-wave buzz"),
    WARNING_SIREN("Warning Siren", SfxCategory.GAMING_POWER, 1.0f, "Tight pulsing alert tone"),
    COUNTDOWN_BEEP("Countdown Beep", SfxCategory.GAMING_POWER, 0.5f, "Crisp short race/match start beep"),
    GO_START_CHIME("Go Start Chime", SfxCategory.GAMING_POWER, 1.0f, "High energetic start signal"),
    RELOAD_CLICK("Reload Click", SfxCategory.GAMING_POWER, 0.5f, "Tight mechanical snap-and-slide"),
    EXPLOSION_PUNCH("Explosion Punch", SfxCategory.GAMING_POWER, 1.0f, "Compact booming blast impact"),
    RADIO_SQUELCH("Radio Squelch", SfxCategory.GAMING_POWER, 0.5f, "Brief walkie-talkie end beep"),
    CINEMATIC_BRAAM_SHORT("Cinematic Braam Short", SfxCategory.GAMING_POWER, 1.0f, "Deep brassy horn impact stab"),

    // === 6. Video-Matched Kinetic Motion FX (101–110) ===
    TYPING_BURST_MECH("Typing Burst Mech", SfxCategory.TECH_UI, 0.5f, "Rapid mechanical keystroke burst"),
    CURSOR_CLICK_POP("Cursor Click Pop", SfxCategory.TECH_UI, 0.5f, "Crisp mouse cursor click with soft pop"),
    COIN_COUNTER_ROLL("Coin Counter Roll", SfxCategory.GAMING_POWER, 1.0f, "Fast ascending cash counter ticks + ding"),
    CHECKMARK_SPARKLE("Checkmark Sparkle", SfxCategory.PROMO_IMPACT, 0.5f, "Bright verified checkmark sparkle chime"),
    HAZARD_PULSE_WARN("Hazard Pulse Warn", SfxCategory.GAMING_POWER, 1.0f, "Tension double warning radar pulse"),
    STOPWATCH_TICK_FAST("Stopwatch Tick Fast", SfxCategory.TECH_UI, 0.5f, "Crisp rapid stopwatch ticking burst"),
    DOSSIER_STAMP_HIT("Dossier Stamp Hit", SfxCategory.PROMO_IMPACT, 0.5f, "Heavy case-file rubber stamp slam"),
    FOLLOW_BUTTON_CHIME("Follow Button Chime", SfxCategory.PROMO_IMPACT, 0.5f, "Warm click + ascending follow chime"),
    GLASS_CARD_SWOOSH("Glass Card Swoosh", SfxCategory.PROMO_WHOOSH, 0.5f, "Airy iridescent glass card slide", isIslamicSafe = true),
    INBOX_POP_PING("Inbox Pop Ping", SfxCategory.TECH_UI, 0.5f, "Clean dual-harmonic inbox/chat ping");

    val durationLabel: String
        get() = if (durationSec <= 0.6f) "0.5s" else "1.0s"
}

object SfxCatalog {
    val ISLAMIC_POOL: List<SfxCueType> = listOf(
        SfxCueType.SOFT_SILK_SWISH,
        SfxCueType.PAPER_FLICK,
        SfxCueType.GLASS_CHIME,
        SfxCueType.LIGHT_LEAK_SWEEP,
        SfxCueType.SUB_WHOOSH,
        SfxCueType.APP_CLOSE_WHOOSH
    )

    val BGM_POOL: List<SfxCueType> = emptyList()

    val byCategory: Map<SfxCategory, List<SfxCueType>> by lazy {
        SfxCueType.entries.groupBy { it.category }
    }

    fun cuesIn(category: SfxCategory): List<SfxCueType> = byCategory[category].orEmpty()

    /**
     * Loads current cue names and smoothly migrates any legacy saved draft cue names
     * to the cleanest matching new 0.5s / 1.0s studio SFX cue.
     */
    fun resolveFromJson(raw: String): SfxCueType {
        if (raw.isBlank()) return SfxCueType.FAST_AIR_WHOOSH
        runCatching { SfxCueType.valueOf(raw) }.getOrNull()?.let { return it }
        return LEGACY_MAP[raw] ?: SfxCueType.FAST_AIR_WHOOSH
    }

    fun resolveBgmFromKey(raw: String): SfxCueType? = null

    private val LEGACY_MAP: Map<String, SfxCueType> = mapOf(
        "WHOOSH" to SfxCueType.FAST_AIR_WHOOSH,
        "SWOOSH" to SfxCueType.SOFT_SILK_SWISH,
        "FAST_WHOOSH" to SfxCueType.VELOCITY_WHOOSH,
        "AIR_SWISH" to SfxCueType.FAST_AIR_WHOOSH,
        "WHIP_PAN" to SfxCueType.WHIP_PAN_SWOOSH,
        "SLIDE_IN" to SfxCueType.SNAPPY_WIPE,
        "CARD_FLIP" to SfxCueType.PAPER_FLICK,
        "PAPER_SLIDE" to SfxCueType.PAPER_FLICK,
        "SWIPE" to SfxCueType.SNAPPY_WIPE,
        "ZOOM_IN" to SfxCueType.ZOOM_IN_SWEEP,
        "ZOOM_OUT" to SfxCueType.ZOOM_OUT_SWEEP,
        "SPEED_RAMP" to SfxCueType.POWER_UP_SWEEP,
        "GLITCH_TRANSITION" to SfxCueType.CYBER_GLITCH_TEAR,
        "POP" to SfxCueType.BUBBLE_POP,
        "BLIP" to SfxCueType.HOVER_BLIP,
        "PLOP" to SfxCueType.CORK_POP,
        "SOFT_POP" to SfxCueType.UI_TAP_CLEAN,
        "TYPEWRITER" to SfxCueType.KEYBOARD_TAP,
        "KEYBOARD_TYPING" to SfxCueType.KEYBOARD_TAP,
        "PEN_WRITING" to SfxCueType.SOFT_TICK,
        "PEN_STROKE" to SfxCueType.SOFT_TICK,
        "PENCIL_SCRIBBLE" to SfxCueType.SOFT_TICK,
        "TEXT_POP" to SfxCueType.SOFT_THUD,
        "MARKER_HIGHLIGHT" to SfxCueType.SNAPPY_WIPE,
        "CHALK_WRITING" to SfxCueType.SOFT_TICK,
        "STAMP_IMPACT" to SfxCueType.STAMP_SLAM,
        "DIGITAL_GLITCH" to SfxCueType.CYBER_GLITCH_TEAR,
        "DATA_TELEMETRY" to SfxCueType.DATA_TICK_BURST,
        "SCIFI_BEEP" to SfxCueType.BINARY_BEEP,
        "MOUSE_CLICK" to SfxCueType.MOUSE_CLICK_CRISP,
        "SOFT_TAP" to SfxCueType.UI_TAP_CLEAN,
        "SWITCH_TOGGLE" to SfxCueType.TOGGLE_SWITCH_ON,
        "CAMERA_FLASH" to SfxCueType.FLASH_CHARGE_POP,
        "NOTIFICATION_DING" to SfxCueType.NOTIFICATION_PING,
        "BELL_RING" to SfxCueType.GLASS_CHIME,
        "CHIME" to SfxCueType.GLASS_CHIME,
        "MESSAGE_SENT" to SfxCueType.APP_OPEN_POP,
        "CHAT_TONE" to SfxCueType.NOTIFICATION_PING,
        "LIKE_POP" to SfxCueType.APP_OPEN_POP,
        "SUBSCRIBE_BELL" to SfxCueType.SPARKLE_DING,
        "COIN_CHIME" to SfxCueType.CASH_REGISTER_DING,
        "MONEY_COUNTING" to SfxCueType.COIN_FLIP_PING,
        "AGREE_RIGHT" to SfxCueType.SUCCESS_CHIME,
        "WRONG_BUZZ" to SfxCueType.ERROR_BUZZER,
        "ERROR_BEEP" to SfxCueType.ACCESS_DENIED,
        "LEVEL_UP" to SfxCueType.LEVEL_UP_CHIME,
        "CINEMATIC_RISER" to SfxCueType.REVERSE_CYMBAL_SHORT,
        "TENSION_BUILD" to SfxCueType.EMP_PULSE,
        "REVERSE_CYMBAL" to SfxCueType.REVERSE_CYMBAL_SHORT,
        "CINEMATIC_BOOM" to SfxCueType.CLEAN_LOGO_BOOM,
        "BASS_DROP" to SfxCueType.SUB_BASS_DROP,
        "WARNING_THUD" to SfxCueType.DRAMATIC_HIT_SHORT,
        "VINE_BOOM" to SfxCueType.SUB_BASS_DROP,
        "ANGRY_BOOM" to SfxCueType.CINEMATIC_SLAM,
        "SUSPENSE_DRONE" to SfxCueType.CINEMATIC_BRAAM_SHORT,
        "HORROR_STINGER" to SfxCueType.DRAMATIC_HIT_SHORT,
        "DRAMATIC_REVEAL" to SfxCueType.CINEMATIC_BRAAM_SHORT,
        "DUN_DUN_DUN" to SfxCueType.CINEMATIC_BRAAM_SHORT,
        "VICTORY" to SfxCueType.LEVEL_UP_CHIME,
        "APPLAUSE" to SfxCueType.CRISP_CLAP,
        "CROWD_CHEER" to SfxCueType.GO_START_CHIME,
        "PUNCH" to SfxCueType.PUNCH_THUD,
        "SLAP" to SfxCueType.CRISP_CLAP,
        "BODY_FALL_THUD" to SfxCueType.SOFT_THUD,
        "DOOR_SLAM" to SfxCueType.CINEMATIC_SLAM,
        "DOOR_KNOCK" to SfxCueType.WOODBLOCK_KNOCK,
        "GLASS_SHATTER" to SfxCueType.GLASS_CLINK,
        "EXPLOSION" to SfxCueType.EXPLOSION_PUNCH,
        "GUN_SHOT" to SfxCueType.CRITICAL_HIT,
        "LASER_GUN" to SfxCueType.PLASMA_ZAP,
        "POLICE_SIREN" to SfxCueType.WARNING_SIREN,
        "AMBULANCE_SIREN" to SfxCueType.WARNING_SIREN,
        "CLOCK_TICK" to SfxCueType.SOFT_TICK,
        "ALARM_CLOCK" to SfxCueType.ALERT_DOUBLE_BEEP,
        "COURT_GAVEL" to SfxCueType.STAMP_SLAM,
        "HANDCUFF_CLICK" to SfxCueType.RELOAD_CLICK,
        "PAGE_FLIP" to SfxCueType.PAPER_FLICK,
        "NASHEED_HUM" to SfxCueType.LIGHT_LEAK_SWEEP,
        "MOSQUE_AMBIENCE" to SfxCueType.SOFT_SILK_SWISH,
        "WIND_CHIME" to SfxCueType.GLASS_CHIME,
        "SOFT_ECHO_CHIME" to SfxCueType.GLASS_CHIME,
        "AZAN_AMBIENCE" to SfxCueType.LIGHT_LEAK_SWEEP,
        "SAD_TROMBONE" to SfxCueType.POWER_DOWN_DROP,
        "RECORD_SCRATCH" to SfxCueType.TAPE_STOP,
        "FOOTSTEPS" to SfxCueType.MENU_SCROLL_TICK,
        "FOOTSTEPS_DIRT" to SfxCueType.WOODBLOCK_KNOCK,
        "RUNNING_STEPS" to SfxCueType.DOUBLE_SWISH,
        "TEA_SPOON_STIR" to SfxCueType.GLASS_CLINK,
        "RICKSHAW_BELL" to SfxCueType.COIN_FLIP_PING,
        "BICYCLE_BELL" to SfxCueType.COIN_FLIP_PING,
        "PHONE_RINGTONE" to SfxCueType.DIAL_TONE_BLIP,
        "RADAR" to SfxCueType.RADAR_PING,
        "SHUTTER" to SfxCueType.CAMERA_SHUTTER
    )

    /**
     * Smart Anti-Repeat Rule: picks the first candidate different from [previousCue].
     * If [isIslamicContext] is true, strictly keeps only clean, soft, respectful sounds.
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
            candidates.ifEmpty {
                listOf(
                    SfxCueType.FAST_AIR_WHOOSH,
                    SfxCueType.SNAPPY_WIPE,
                    SfxCueType.SOFT_SILK_SWISH,
                    SfxCueType.BUBBLE_POP
                )
            }
        }
        val firstFresh = pool.firstOrNull { it != previousCue }
        if (firstFresh != null) return firstFresh

        val fallbackPool = if (isIslamicContext) {
            ISLAMIC_POOL
        } else {
            cuesIn(pool.first().category)
        }
        return fallbackPool.firstOrNull { it != previousCue } ?: pool.first()
    }
}

/**
 * 5-Group organized SFX Studio catalog for the interactive Sound Studio Dialog.
 */
object SfxSection11Groups {
    data class Group(
        val id: String,
        val titleBn: String,
        val items: List<Pair<SfxCueType, String>>
    )

    val ALL_GROUPS: List<Group> by lazy {
        SfxCategory.entries.map { cat ->
            Group(
                id = cat.name.lowercase(),
                titleBn = cat.labelBn,
                items = SfxCatalog.cuesIn(cat).map { cue ->
                    cue to "${cue.label} (${cue.durationLabel})"
                }
            )
        }
    }
}
