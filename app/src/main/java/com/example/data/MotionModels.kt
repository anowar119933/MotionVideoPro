package com.example.data

import android.net.Uri
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class AspectRatioMode(
    val label: String,
    val subtitle: String,
    val widthPx: Int,
    val heightPx: Int,
    val ratioFloat: Float
) {
    PORTRAIT_9_16("TikTok", "9:16 • Shorts/Reels", 720, 1280, 9f / 16f),
    INSTAGRAM_4_5("Instagram", "4:5 • Feed Post", 864, 1080, 4f / 5f),
    LANDSCAPE_16_9("YouTube", "16:9 • Full Video", 1280, 720, 16f / 9f),
    FACEBOOK_1_1("Facebook", "1:1 • Square Video", 1080, 1080, 1f)
}

enum class ExportQuality(
    val label: String,
    val badge: String,
    val subtitle: String,
    val maxShortEdge: Int
) {
    FAST_HD("HD Fast", "HD", "চোখের পলকে দ্রুত", 720),
    FULL_HD("Full HD", "1080p", "শার্প ও স্মুথ", 1080),
    ULTRA_4K("4K Ultra", "4K", "আল্ট্রা ক্লিয়ার (H.265)", 2160);

    fun resolveDimensions(aspect: AspectRatioMode): Pair<Int, Int> {
        val w = aspect.widthPx
        val h = aspect.heightPx
        val baseShort = minOf(w, h).coerceAtLeast(1)
        val scale = maxShortEdge.toFloat() / baseShort.toFloat()
        if (this == FAST_HD && scale <= 1.01f) {
            return (w and 1.inv()) to (h and 1.inv())
        }
        val targetW = ((w * scale).toInt() + 1) and 1.inv()
        val targetH = ((h * scale).toInt() + 1) and 1.inv()
        return targetW.coerceAtLeast(256) to targetH.coerceAtLeast(256)
    }
}

enum class ExportCodec(
    val label: String,
    val subtitle: String,
    val mimeType: String
) {
    H264_AVC("H.264", "সব ফোনে ১০০% চলে", "video/avc"),
    H265_HEVC("H.265", "৪কে ও ছোট ফাইল", "video/hevc")
}

enum class SlideLayoutType(val label: String) {
    CHARACTER_SPEECH("Character Scene"),
    STEP_CARDS("Step Cards"),
    COMPARISON_CHECKLIST("Checklist / ID"),
    HERO_3D_SPOTLIGHT("3D Spotlight"),
    DATA_PROGRESS_STATS("Stats & Bars"),
    STAGGERED_GRID_INFO("Staggered Grid"),
    PHONE_CALL_OVERLAY("Phone Call UI"),
    PHONE_FORM_TYPING("Phone Form UI"),
    MAP_LOCATION_PIN("Map & Pin"),
    ABSTRACT_KINETIC("Kinetic Motion")
}

enum class CardEntranceStyle(val label: String) {
    POP_BOUNCE("Pop Bounce"),
    SLIDE_LEFT("Slide Left"),
    SLIDE_RIGHT("Slide Right"),
    SLIDE_UP("Slide Up"),
    DROP_DOWN("Drop Down"),
    STAGGERED_GRID("Stagger Grid")
}

enum class TransitionStyle(val label: String) {
    NONE("Smooth"),
    WHIP_PAN("Whip Pan"),
    FLIP_3D("3D Flip"),
    ZOOM_BURST("Zoom Burst"),
    FLYING_LAYERS("Flying Layers"),
    DIAGONAL_WIPE("Diagonal Wipe")
}

enum class CharacterExpression(val label: String) {
    EXPLAINING("Talking / Explain"),
    HAPPY("Happy / Victory"),
    SHOCKED("Shocked"),
    SERIOUS("Serious"),
    SPEECH_RALLY("Speech / Rally"),
    SAD_CRYING("Sad / Crying"),
    ANGRY_WARNING("Angry / Warning"),
    THINKING_CONFUSED("Thinking / ?"),
    WORKING_ACTION("Working / Action"),
    WIPING_TEARS("Wiping Tears / আঁচল"),
    COMFORTING_CARE("Caring / সান্ত্বনা"),
    WHISPERING_PLOT("Whispering / কানাকানি"),
    DUA_PRAYER("Dua / মোনাজাত"),
    SILENT_SUFFERING("Regret / নীরব কষ্ট"),
    BUSINESS_LOSS_DESPAIR("Business Loss / লোকসান"),
    BUSINESS_COMEBACK_IDEA("Comeback Idea / ঘুরে দাঁড়ানো"),
    BUSINESS_VICTORY_TRIUMPH("Victory / ব্যবসায়িক বিজয়")
}

enum class MovingPropType(val label: String) {
    NONE("None"),
    AIRPLANE("Airplane"),
    CAR("Car"),
    MOTORCYCLE("Motorcycle"),
    BOAT("Boat"),
    AMBULANCE("Ambulance"),
    RICKSHAW("Rickshaw"),
    CNG("CNG / Auto"),
    BUS_METRO("Bus / Metro"),
    TRAIN("Train"),
    HELICOPTER("Helicopter"),
    DRONE("Drone"),
    SHIP_LAUNCH("Launch / Ship"),
    TRACTOR("Tractor"),
    FIRE_TRUCK("Fire Truck"),
    POLICE_CAR("Police Car"),
    ROCKET("Rocket"),
    BICYCLE("Bicycle")
}

enum class Icon3DType(val label: String, val defaultEmoji: String) {
    COINS("3D Coins", "🪙"),
    SMARTPHONE("3D Phone", "📱"),
    SIM_CARD("3D SIM", "💳"),
    VIDEO_PLAY("3D Video", "🎬"),
    WARNING_SHIELD("3D Shield", "🛡️"),
    TROPHY("3D Trophy", "🏆"),
    IDEA_BULB("3D Bulb", "💡"),
    ROCKET("3D Rocket", "🚀"),
    MICROPHONE("3D Mic", "🎙️"),
    NEWSPAPER("3D Press", "📰"),
    CHART_UP("3D Chart", "📈"),
    NID_DOCUMENT("3D NID Card", "🪪"),
    MOSQUE("3D Mosque", "🕌"),
    BELL_ALARM("3D Bell", "🔔"),
    HEART_PULSE("3D Heart", "❤️"),
    GRAD_CAP("3D Education", "🎓"),
    MEDICAL("3D Health", "🏥"),
    VEHICLE("3D Vehicle", "🏍️"),
    LOCK_SECURE("3D Security", "🔒"),
    GIFT_CELEBRATE("3D Gift", "🎁")
}

enum class CharacterScene(val label: String, val shortLabel: String) {
    NONE("3D Icon Only", "Icon"),
    MODERN_EXPLAINER_MAN("Narrator / Presenter", "Presenter"),
    CUSTOMER_CARE_AGENT("Customer Care Agent", "Support"),
    VILLAGE_PANJABI_MAN("Imam / Scholar (Panjabi)", "Imam"),
    VILLAGE_CHECK_SHIRT_MEN("Village Duo (Shirts)", "Village Duo"),
    ELDERLY_SAREE_WOMAN("Elderly Mother (Saree)", "Mother"),
    POLITICIAN_LEADER("Leader / Chairman", "Leader"),
    DOCTOR("Doctor / Medical", "Doctor"),
    TEACHER("Teacher / Professor", "Teacher"),
    BUSINESSMAN("Businessman / Shop", "Business"),
    STUDENT_YOUTH("Student / Youth", "Student"),
    FARMER_VILLAGER("Farmer / Villager", "Farmer"),
    POLICE_OFFICER("Police / Officer", "Officer"),
    BOY_GIRL("Boy & Girl Youth", "Boy/Girl"),
    FATHER_MOTHER("Father & Mother", "Parents")
}

enum class HumanMotionIcon(val label: String) {
    WALKING("Walking"),
    RUNNING("Running"),
    THINKING("Thinking"),
    CELEBRATING("Clapping"),
    WORKING_LAPTOP("Working"),
    RIDING_VEHICLE("Riding")
}

enum class CardBoxStyle(val label: String) {
    GLASSMORPHISM("Glass Card"),
    NEWSPAPER_HEADLINE("News Box"),
    SPLIT_COMPARISON("Split Check"),
    PROGRESS_STAT("Progress Stat"),
    DARK_CODE_WINDOW("Dark Code Card"),
    PROMPT_TYPING_CARD("AI Prompt Box"),
    WHITEBOARD_SKETCH("Whiteboard Sketch")
}

enum class VisualPresetTheme(
    val key: String,
    val label: String,
    val shortLabel: String,
    val subtitle: String,
    val previewBgHex: Int,
    val previewAccentHex: Int,
    val previewInkHex: Int
) {
    LEGACY_AUTO(
        key = "auto",
        label = "Original Scene Auto",
        shortLabel = "Auto",
        subtitle = "আগের অটো সিন ও ব্যাকগ্রাউন্ড",
        previewBgHex = 0xFF0F172A.toInt(),
        previewAccentHex = 0xFF22D3EE.toInt(),
        previewInkHex = 0xFFF8FAFC.toInt()
    ),
    SAAS_GLASSMORPHISM(
        key = "saas_glass",
        label = "Modern SaaS Glassmorphism",
        shortLabel = "SaaS Glass",
        subtitle = "অফ-হোয়াইট ডট গ্রিড • পার্পল-পিংক গ্লো",
        previewBgHex = 0xFFF8F7FC.toInt(),
        previewAccentHex = 0xFF8B5CF6.toInt(),
        previewInkHex = 0xFF111827.toInt()
    ),
    CARTOON_EXPLAINER_2D(
        key = "cartoon_2d",
        label = "Clean 2D Cartoon Explainer",
        shortLabel = "2D Cream",
        subtitle = "ক্রিম বেজ • প্রম্পট বক্স • সবুজ রিং",
        previewBgHex = 0xFFEFE6D5.toInt(),
        previewAccentHex = 0xFF10B981.toInt(),
        previewInkHex = 0xFF1F2937.toInt()
    ),
    DARK_TECH_GOLD(
        key = "dark_gold",
        label = "Dark Tech Gold",
        shortLabel = "Tech Gold",
        subtitle = "ডার্ক চারকোল • সোনালি প্রোগ্রেস বার",
        previewBgHex = 0xFF0D0F14.toInt(),
        previewAccentHex = 0xFFF5B82E.toInt(),
        previewInkHex = 0xFFF8FAFC.toInt()
    ),
    WHITEBOARD_HAND_DRAW(
        key = "whiteboard",
        label = "Whiteboard Hand-Draw",
        shortLabel = "Whiteboard",
        subtitle = "সাদা ক্যানভাস • মার্কার হাত ড্রয়িং",
        previewBgHex = 0xFFFFFFFF.toInt(),
        previewAccentHex = 0xFFEC4899.toInt(),
        previewInkHex = 0xFF111827.toInt()
    ),
    EDITORIAL_TERRACOTTA_DARK(
        key = "editorial_dark",
        label = "Editorial Terracotta Dark",
        shortLabel = "Editorial Dark",
        subtitle = "ডিপ এসপ্রেসো • কোরাল-লাল • ৮ স্মার্ট কার্ড",
        previewBgHex = 0xFF140F0D.toInt(),
        previewAccentHex = 0xFFE25B45.toInt(),
        previewInkHex = 0xFFF2ECE1.toInt()
    );

    companion object {
        fun fromKey(raw: String): VisualPresetTheme {
            val k = raw.trim().lowercase()
            return entries.firstOrNull {
                it.key.equals(k, ignoreCase = true) || it.name.equals(k, ignoreCase = true)
            } ?: LEGACY_AUTO
        }
    }
}

enum class CardTextAnimMode(val key: String, val label: String) {
    WORD_POP_PILL("word_pop", "Word Pop & Pill"),
    TYPEWRITER_SYNC("typewriter", "Typewriter Sync"),
    SLOT_MACHINE_SWAP("slot_swap", "Slot-Machine Swap");

    companion object {
        fun fromKey(raw: String): CardTextAnimMode =
            entries.firstOrNull {
                it.key.equals(raw.trim(), ignoreCase = true) || it.name.equals(raw.trim(), ignoreCase = true)
            } ?: WORD_POP_PILL
    }
}

enum class ConnectorDiagramMode(val key: String, val label: String) {
    NONE("none", "None"),
    HORIZONTAL_TIMELINE("timeline", "Timeline Line"),
    CURVED_ARROWS("arrows", "Curved Arrows"),
    LOOP_BACK_GLOW("loop_glow", "Loop-Back Dots"),
    CALLOUT_MARKERS("callout", "Callout Circle");

    companion object {
        fun fromKey(raw: String): ConnectorDiagramMode =
            entries.firstOrNull {
                it.key.equals(raw.trim(), ignoreCase = true) || it.name.equals(raw.trim(), ignoreCase = true)
            } ?: NONE
    }
}

enum class CardMorphMode(val key: String, val label: String) {
    STAGGERED_REVEAL("stagger", "Stagger Reveal"),
    CARD_TO_PILL_MORPH("pill_morph", "Card→Pill Morph"),
    MERGE_SUMMARY("merge", "Merge Summary"),
    CAMERA_PAN_ZOOM("cam_pan", "Camera Pan/Zoom"),
    CIRCULAR_HOST_MORPH("host_circle", "Circular Host"),
    DIAGONAL_WIPE("diag_wipe", "Diagonal Wipe");

    companion object {
        fun fromKey(raw: String): CardMorphMode =
            entries.firstOrNull {
                it.key.equals(raw.trim(), ignoreCase = true) || it.name.equals(raw.trim(), ignoreCase = true)
            } ?: STAGGERED_REVEAL
    }
}

enum class EditorialWidgetType(val key: String, val label: String, val emoji: String) {
    AUTO("auto", "Auto Match", "✨"),
    VS_BALANCE_SCALE("vs_scale", "VS / Scale", "⚖️"),
    STAGGERED_STACK("stack", "Stack Glow", "🗂️"),
    STAIRCASE_ORBIT("orbit", "Stairs / Orbit", "🪜"),
    TIMELINE_CALENDAR_HABIT("timeline_habit", "Calendar / Habit", "📅"),
    MONEY_COUNT_UP("count_up", "Count-Up Stats", "📊"),
    AI_CHAT_TERMINAL("chat_terminal", "AI Chat Box", "💻"),
    TAPED_POLAROID_PHOTO("polaroid", "Taped Photo", "📸"),
    WARNING_STAMP_BAN("warning_stamp", "Stamp / Ban", "🚫"),
    EQUATION_CONNECTOR("equation", "A + B = Result", "➕");

    companion object {
        fun fromKey(raw: String): EditorialWidgetType {
            val k = raw.trim().lowercase()
            return entries.firstOrNull {
                it.key.equals(k, ignoreCase = true) || it.name.equals(k, ignoreCase = true)
            } ?: AUTO
        }
    }
}

enum class CastMode(val label: String) {
    SOLO("1 Person"),
    DIALOGUE_2("2 People"),
    GROUP_3("3 People"),
    CROWD_RALLY("Crowd / Rally")
}

enum class CharacterPose(val key: String, val label: String) {
    STANDING("standing", "দাঁড়ানো"),
    SITTING("sitting", "চেয়ারে বসা"),
    WALKING("walking", "হাঁটা"),
    RUNNING("running", "দৌড়ানো"),
    LIMPING("limping", "খুঁড়িয়ে হাঁটা"),
    STORMING_OFF("storming_off", "রেগে চলে যাওয়া"),
    SLAPPING("slapping", "চড় মারা"),
    PUNCHING("punching", "ঘুষি মারা"),
    PUSHING("pushing", "ধাক্কা দেওয়া"),
    CHASING_STICK("chasing_stick", "লাঠি নিয়ে তেড়ে আসা"),
    FALLEN_DOWN("fallen_down", "পড়ে যাওয়া"),
    SITTING_GROUND("sitting_ground", "মাটিতে/খাটে বসা"),
    STANDING_ANGRY("standing_angry", "রেগে দাঁড়ানো"),
    DRINKING_TEA("drinking_tea", "চা খাওয়া"),
    EATING_RICE("eating_rice", "ভাত খাওয়া"),
    PHONE_CALL("phone_call", "ফোনে কথা"),
    FOLDED_HANDS("folded_hands", "হাতজোড়/ভোট/ক্ষমা"),
    COOKING("cooking", "রান্না করা"),
    SLEEPING("sleeping", "ঘুমানো/বিশ্রাম"),
    READING("reading", "পড়া/লেখা"),
    PRAYING("praying", "নামাজ/দোয়া"),
    WORKING_FARM("working_farm", "কাজ/চাষাবাদ"),
    COUNTING_MONEY("counting_money", "টাকা গোনা/দেওয়া");

    companion object {
        fun fromKey(raw: String): CharacterPose {
            val k = raw.trim().replace("-", "_").replace(" ", "_")
            return entries.firstOrNull {
                it.key.equals(k, ignoreCase = true) || it.name.equals(k, ignoreCase = true)
            } ?: STANDING
        }
    }
}

enum class CameraFraming(val key: String, val label: String) {
    WIDE("wide", "Wide"),
    MEDIUM("medium", "Medium"),
    CLOSE_UP("close_up", "Close-Up"),
    OVER_SHOULDER("over_shoulder", "Over Shoulder");

    companion object {
        fun fromKey(raw: String): CameraFraming =
            entries.firstOrNull {
                it.key.equals(raw.trim().replace("-", "_").replace(" ", "_"), ignoreCase = true) ||
                    it.name.equals(raw.trim(), ignoreCase = true)
            } ?: MEDIUM
    }
}

enum class PlaceType(val key: String, val label: String) {
    OFFICIAL_VENUE("official_venue", "Official Venue"),
    OFFICE_INTERIOR("office_interior", "Office Interior"),
    SHOP_FRONT("shop_front", "Shop Front"),
    TEA_STALL("tea_stall", "Tea Stall"),
    STREET_BAZAAR("street_bazaar", "Street / Bazaar"),
    VILLAGE_HOME("village_home", "Village / Home"),
    MEDICAL_CLINIC("medical_clinic", "Hospital / Clinic"),
    COURTROOM("courtroom", "Courtroom"),
    SCHOOL_CLASS("school_class", "School / Class"),
    PUBLIC_RALLY("public_rally", "Public Venue");

    companion object {
        fun fromKey(raw: String): PlaceType =
            entries.firstOrNull {
                it.key.equals(raw.trim().replace("-", "_").replace(" ", "_"), ignoreCase = true) ||
                    it.name.equals(raw.trim(), ignoreCase = true)
            } ?: OFFICE_INTERIOR
    }
}

enum class ScenePositioning(val key: String, val label: String) {
    SEATED_MEETING("seated_meeting", "Seated Meeting"),
    FACE_TO_FACE_DESK("face_to_face_desk", "Desk Face-to-Face"),
    STANDING_FRONT_OF_SHOP("standing_front_of_shop", "Shop Front"),
    GROUP_CIRCLE("group_circle", "Group Circle");

    companion object {
        fun fromKey(raw: String): ScenePositioning =
            entries.firstOrNull {
                it.key.equals(raw.trim().replace("-", "_").replace(" ", "_"), ignoreCase = true) ||
                    it.name.equals(raw.trim(), ignoreCase = true)
            } ?: FACE_TO_FACE_DESK
    }
}

enum class InteractionMode(val key: String, val label: String) {
    ONE_ON_ONE("one_on_one", "1-on-1"),
    ONE_TO_MANY("one_to_many", "1-to-Many");

    companion object {
        fun fromKey(raw: String): InteractionMode =
            entries.firstOrNull {
                it.key.equals(raw.trim().replace("-", "_").replace(" ", "_"), ignoreCase = true) ||
                    it.name.equals(raw.trim(), ignoreCase = true)
            } ?: ONE_ON_ONE
    }
}

enum class SceneLighting(val key: String, val label: String, val emoji: String) {
    AUTO("auto", "অটো লাইট", "✨"),
    DAY("day", "দিন", "☀️"),
    AFTERNOON("afternoon", "বিকেল", "🌅"),
    NIGHT("night", "রাত", "🌙");

    companion object {
        fun fromKey(raw: String): SceneLighting =
            entries.firstOrNull {
                it.key.equals(raw.trim(), ignoreCase = true) || it.name.equals(raw.trim(), ignoreCase = true)
            } ?: AUTO
    }
}

enum class SceneBackdrop(val label: String) {
    STUDIO_DARK("Studio"),
    MODERN_OFFICE("Office"),
    BANGLA_VILLAGE("Village"),
    STREET_BAZAAR("Bazaar"),
    WARM_CREAM("Editorial"),
    BANGLA_RIVER("River"),
    UNION_PARISHAD("Union Parishad"),
    SCHOOL_COLLEGE("School"),
    CITY_SKYLINE("City Skyline"),
    MOSQUE_GROUNDS("Mosque"),
    SKY_CYAN_GRADIENT("Sky Cyan"),
    CALM_MINT_GRADIENT("Calm Mint"),
    POLITICAL_RALLY("Political Rally"),
    MARKET_SHOP("Market / Shop"),
    HIGHWAY_BRIDGE("Highway / Metro"),
    LUSH_VILLAGE("Lush Village"),
    GOLDEN_PADDY_FIELD("Golden Paddy"),
    RIVER_SAILBOAT("River & Sailboat"),
    MISTY_HILLS_WATERFALL("Misty Waterfall"),
    SUNSET_HORIZON("Sunset Horizon"),
    MONSOON_RAIN("Monsoon Rain"),
    STARRY_NIGHT_FIREFLIES("Starry Fireflies"),
    SEA_BEACH("Sea Beach"),
    FLOWER_GARDEN("Flower Garden"),
    ELECTION_POLLING_CENTER("Polling Center"),
    HOSPITAL_WARD("Hospital Ward"),
    COURTROOM("Courtroom"),
    POLICE_STATION("Police Station"),
    BANK_MFS_SHOP("Bank / MFS Shop"),
    FACTORY_GARMENTS("Factory / Garments"),
    STADIUM("Stadium"),
    RAILWAY_STATION("Railway Station"),
    AIRPORT("Airport"),
    LAUNCH_TERMINAL("Launch Terminal"),
    ROYAL_PALACE("Royal Palace"),
    TEA_STALL("Tea Stall"),
    MADRASA_CLASS("Madrasa Class"),
    SHOPPING_MALL("Shopping Mall"),
    FISH_VEG_MARKET("Kacha Bazaar"),
    POND_GHAT("পুকুর ঘাট"),
    SLUM_AREA("বস্তি এলাকা"),
    ROOFTOP_TERRACE("বাড়ির ছাদ"),
    INSIDE_BUS_TRAIN("বাস/ট্রেনের ভেতর"),
    JAIL_PRISON("জেলখানা"),
    TV_NEWS_STUDIO("টিভি নিউজ স্টুডিও"),
    TEMPLE_CHURCH("মন্দির / গির্জা"),
    VILLAGE_FAIR_MELA("গ্রামীণ মেলা"),
    WEDDING_HALL("বিয়ের বাড়ি")
}

enum class Animation3DStyle(val label: String) {
    SPIN_3D_SPARKLE("3D Coin Spin"),
    GLIDE_FORWARD("Glide Forward"),
    PULSE_THROB("Pulse Throb"),
    RING_SHAKE("Ring & Shake"),
    FLOATING_BOUNCE("Z-Bounce"),
    PERSPECTIVE_WOBBLE("3D Wobble")
}

enum class TextRevealStyle(val label: String) {
    PEN_WRITE("Pen Write"),
    SLIDE_UP("Slide Up"),
    ZOOM_IN("Zoom In"),
    TYPEWRITER_CURSOR("Typewriter |"),
    WORD_POP_PILL("Word Pop Pill"),
    SLOT_MACHINE_SWAP("Slot Swap")
}

enum class SlideFontStyle(val label: String) {
    HIND_SILIGURI("Hind Siliguri"),
    NOTO_SANS_BENGALI("Noto Sans BN"),
    TIRO_BANGLA("Tiro Bangla"),
    NOTO_SERIF_BENGALI("Noto Serif BN"),
    MERRIWEATHER("Merriweather")
}

// SfxCueType & SfxCategory live in com.example.data.SfxCatalog.kt

enum class NewspaperTheme(
    val label: String,
    val bgTopHex: Int,
    val bgBottomHex: Int,
    val cardBgHex: Int,
    val inkColorHex: Int,
    val subInkHex: Int,
    val accentPrimaryHex: Int,
    val accentSecondaryHex: Int,
    val highlightWordHex: Int,
    val mastheadBgHex: Int,
    val isDark: Boolean,
    val isSpeechBubble: Boolean
) {
    ROYAL_NAVY_HEADLINE(
        label = "Headline White",
        bgTopHex = 0xFFF3F0FF.toInt(),
        bgBottomHex = 0xFFE2E8F0.toInt(),
        cardBgHex = 0xFFFFFFFF.toInt(),
        inkColorHex = 0xFF14112B.toInt(),
        subInkHex = 0xFF475569.toInt(),
        accentPrimaryHex = 0xFF9B1FE8.toInt(),
        accentSecondaryHex = 0xFFF97316.toInt(),
        highlightWordHex = 0xFF9B1FE8.toInt(),
        mastheadBgHex = 0xFF14112B.toInt(),
        isDark = false,
        isSpeechBubble = true
    ),
    DARK_PURPLE_CARD(
        label = "Dark Purple",
        bgTopHex = 0xFF1E1138.toInt(),
        bgBottomHex = 0xFF0C071A.toInt(),
        cardBgHex = 0xFF1B1233.toInt(),
        inkColorHex = 0xFFF8FAFC.toInt(),
        subInkHex = 0xFFC4B5FD.toInt(),
        accentPrimaryHex = 0xFF9B1FE8.toInt(),
        accentSecondaryHex = 0xFF10B981.toInt(),
        highlightWordHex = 0xFFFDE047.toInt(),
        mastheadBgHex = 0xFF4C1D95.toInt(),
        isDark = true,
        isSpeechBubble = false
    ),
    SPEECH_WHITE(
        label = "Speech White",
        bgTopHex = 0xFF0F2942.toInt(),
        bgBottomHex = 0xFF081421.toInt(),
        cardBgHex = 0xFFFFFFFF.toInt(),
        inkColorHex = 0xFF14112B.toInt(),
        subInkHex = 0xFF475569.toInt(),
        accentPrimaryHex = 0xFFF97316.toInt(),
        accentSecondaryHex = 0xFF9B1FE8.toInt(),
        highlightWordHex = 0xFFE63946.toInt(),
        mastheadBgHex = 0xFF0E7490.toInt(),
        isDark = false,
        isSpeechBubble = true
    ),
    EDITORIAL_CREAM(
        label = "Daily Cream",
        bgTopHex = 0xFF1F2B1E.toInt(),
        bgBottomHex = 0xFF0C140C.toInt(),
        cardBgHex = 0xFFFBF7EC.toInt(),
        inkColorHex = 0xFF14112B.toInt(),
        subInkHex = 0xFF475569.toInt(),
        accentPrimaryHex = 0xFF10B981.toInt(),
        accentSecondaryHex = 0xFFF59E0B.toInt(),
        highlightWordHex = 0xFFF97316.toInt(),
        mastheadBgHex = 0xFF065F46.toInt(),
        isDark = false,
        isSpeechBubble = true
    ),
    BREAKING_CRIMSON(
        label = "Alert Banner",
        bgTopHex = 0xFF280D16.toInt(),
        bgBottomHex = 0xFF10060B.toInt(),
        cardBgHex = 0xFFFFF5F5.toInt(),
        inkColorHex = 0xFF14112B.toInt(),
        subInkHex = 0xFF57534E.toInt(),
        accentPrimaryHex = 0xFFE63946.toInt(),
        accentSecondaryHex = 0xFFF97316.toInt(),
        highlightWordHex = 0xFFE63946.toInt(),
        mastheadBgHex = 0xFFBE123C.toInt(),
        isDark = false,
        isSpeechBubble = true
    ),
    ROYAL_GOLD(
        label = "Gold Speech",
        bgTopHex = 0xFF241B0A.toInt(),
        bgBottomHex = 0xFF0D0A05.toInt(),
        cardBgHex = 0xFFFFFBEB.toInt(),
        inkColorHex = 0xFF14112B.toInt(),
        subInkHex = 0xFF78350F.toInt(),
        accentPrimaryHex = 0xFFF59E0B.toInt(),
        accentSecondaryHex = 0xFF9B1FE8.toInt(),
        highlightWordHex = 0xFF9B1FE8.toInt(),
        mastheadBgHex = 0xFF92400E.toInt(),
        isDark = false,
        isSpeechBubble = true
    ),
    SKY_CYAN_STUDIO(
        label = "Sky Cyan",
        bgTopHex = 0xFF0EA5E9.toInt(),
        bgBottomHex = 0xFF082F49.toInt(),
        cardBgHex = 0xFFFFFFFF.toInt(),
        inkColorHex = 0xFF0F172A.toInt(),
        subInkHex = 0xFF334155.toInt(),
        accentPrimaryHex = 0xFF06B6D4.toInt(),
        accentSecondaryHex = 0xFFFACC15.toInt(),
        highlightWordHex = 0xFF0284C7.toInt(),
        mastheadBgHex = 0xFF0369A1.toInt(),
        isDark = false,
        isSpeechBubble = true
    ),
    CALM_MINT_STUDIO(
        label = "Calm Mint",
        bgTopHex = 0xFFD1FAE5.toInt(),
        bgBottomHex = 0xFF064E3B.toInt(),
        cardBgHex = 0xFFFFFFFF.toInt(),
        inkColorHex = 0xFF064E3B.toInt(),
        subInkHex = 0xFF374151.toInt(),
        accentPrimaryHex = 0xFF10B981.toInt(),
        accentSecondaryHex = 0xFF0F172A.toInt(),
        highlightWordHex = 0xFF047857.toInt(),
        mastheadBgHex = 0xFF047857.toInt(),
        isDark = false,
        isSpeechBubble = true
    ),
    DEEP_NAVY_STUDIO(
        label = "Deep Navy",
        bgTopHex = 0xFF0F172A.toInt(),
        bgBottomHex = 0xFF020617.toInt(),
        cardBgHex = 0xFF1E293B.toInt(),
        inkColorHex = 0xFFF8FAFC.toInt(),
        subInkHex = 0xFF94A3B8.toInt(),
        accentPrimaryHex = 0xFF22D3EE.toInt(),
        accentSecondaryHex = 0xFFFACC15.toInt(),
        highlightWordHex = 0xFFFACC15.toInt(),
        mastheadBgHex = 0xFF0E7490.toInt(),
        isDark = true,
        isSpeechBubble = false
    ),
    WARM_GOLDEN_STUDIO(
        label = "Warm Gold",
        bgTopHex = 0xFFF59E0B.toInt(),
        bgBottomHex = 0xFF451A03.toInt(),
        cardBgHex = 0xFFFFFBEB.toInt(),
        inkColorHex = 0xFF1E1B18.toInt(),
        subInkHex = 0xFF78350F.toInt(),
        accentPrimaryHex = 0xFFEA580C.toInt(),
        accentSecondaryHex = 0xFF0F172A.toInt(),
        highlightWordHex = 0xFFDC2626.toInt(),
        mastheadBgHex = 0xFFB45309.toInt(),
        isDark = false,
        isSpeechBubble = true
    ),
    CLEAN_OFFWHITE_CANVAS(
        label = "Off-White",
        bgTopHex = 0xFFF8FAFC.toInt(),
        bgBottomHex = 0xFFE2E8F0.toInt(),
        cardBgHex = 0xFFFFFFFF.toInt(),
        inkColorHex = 0xFF0F172A.toInt(),
        subInkHex = 0xFF475569.toInt(),
        accentPrimaryHex = 0xFF2563EB.toInt(),
        accentSecondaryHex = 0xFFDC2626.toInt(),
        highlightWordHex = 0xFFDC2626.toInt(),
        mastheadBgHex = 0xFF0F172A.toInt(),
        isDark = false,
        isSpeechBubble = true
    ),
    SAAS_GLASSMORPHISM(
        label = "SaaS Glass",
        bgTopHex = 0xFFF8F7FC.toInt(),
        bgBottomHex = 0xFFEDE9FE.toInt(),
        cardBgHex = 0xE6FFFFFF.toInt(),
        inkColorHex = 0xFF111827.toInt(),
        subInkHex = 0xFF6B7280.toInt(),
        accentPrimaryHex = 0xFF8B5CF6.toInt(),
        accentSecondaryHex = 0xFFEC4899.toInt(),
        highlightWordHex = 0xFFEC4899.toInt(),
        mastheadBgHex = 0xFF1E1B4B.toInt(),
        isDark = false,
        isSpeechBubble = false
    ),
    CARTOON_EXPLAINER_CREAM(
        label = "2D Cream",
        bgTopHex = 0xFFEFE6D5.toInt(),
        bgBottomHex = 0xFFE4D6BC.toInt(),
        cardBgHex = 0xFF1F242D.toInt(),
        inkColorHex = 0xFFF9FAFB.toInt(),
        subInkHex = 0xFF9CA3AF.toInt(),
        accentPrimaryHex = 0xFF10B981.toInt(),
        accentSecondaryHex = 0xFFF59E0B.toInt(),
        highlightWordHex = 0xFF34D399.toInt(),
        mastheadBgHex = 0xFF111827.toInt(),
        isDark = true,
        isSpeechBubble = false
    ),
    DARK_TECH_GOLD(
        label = "Tech Gold",
        bgTopHex = 0xFF12151C.toInt(),
        bgBottomHex = 0xFF06070A.toInt(),
        cardBgHex = 0xCC111318.toInt(),
        inkColorHex = 0xFFF8FAFC.toInt(),
        subInkHex = 0xFF9CA3AF.toInt(),
        accentPrimaryHex = 0xFFF5B82E.toInt(),
        accentSecondaryHex = 0xFF38BDF8.toInt(),
        highlightWordHex = 0xFFF5B82E.toInt(),
        mastheadBgHex = 0xFF1E222A.toInt(),
        isDark = true,
        isSpeechBubble = false
    ),
    WHITEBOARD_PURE(
        label = "Whiteboard",
        bgTopHex = 0xFFFFFFFF.toInt(),
        bgBottomHex = 0xFFF8FAFC.toInt(),
        cardBgHex = 0xFFFFFFFF.toInt(),
        inkColorHex = 0xFF111827.toInt(),
        subInkHex = 0xFF6B7280.toInt(),
        accentPrimaryHex = 0xFF2563EB.toInt(),
        accentSecondaryHex = 0xFFEC4899.toInt(),
        highlightWordHex = 0xFFEC4899.toInt(),
        mastheadBgHex = 0xFF111827.toInt(),
        isDark = false,
        isSpeechBubble = true
    ),
    EDITORIAL_TERRACOTTA_DARK(
        label = "Editorial Dark",
        bgTopHex = 0xFF1C1411.toInt(),
        bgBottomHex = 0xFF140F0D.toInt(),
        cardBgHex = 0xFFF2ECE1.toInt(),
        inkColorHex = 0xFFF2ECE1.toInt(),
        subInkHex = 0xFFC5B8A8.toInt(),
        accentPrimaryHex = 0xFFE25B45.toInt(),
        accentSecondaryHex = 0xFFD95D39.toInt(),
        highlightWordHex = 0xFFE25B45.toInt(),
        mastheadBgHex = 0xFF221815.toInt(),
        isDark = true,
        isSpeechBubble = false
    );

    val previewColor: Color get() = Color(cardBgHex)
    val previewAccent: Color get() = Color(accentPrimaryHex)
}

data class MotionSlide(
    val id: String = UUID.randomUUID().toString(),
    val index: Int = 0,
    val startMs: Long = 0L,
    val endMs: Long = 4000L,
    val text: String = "",
    val highlightedKeywords: List<String> = emptyList(),
    val badgeLabel: String = "",
    val statusPillLabel: String = "",
    val statusPillColorHex: Int = 0xFF10B981.toInt(),
    val stepNumberLabel: String = "১",
    val emoji: String = "💡",
    val extraEmojis: List<String> = emptyList(),
    val icon3D: Icon3DType = Icon3DType.IDEA_BULB,
    val icon3DKey: String = "idea_bulb_gold",
    val layoutType: SlideLayoutType = SlideLayoutType.CHARACTER_SPEECH,
    val entranceStyle: CardEntranceStyle = CardEntranceStyle.POP_BOUNCE,
    val transitionStyle: TransitionStyle = TransitionStyle.NONE,
    val characterScene: CharacterScene = CharacterScene.MODERN_EXPLAINER_MAN,
    val characterExpression: CharacterExpression = CharacterExpression.EXPLAINING,
    val humanMotionIcon: HumanMotionIcon = HumanMotionIcon.WALKING,
    val cardBoxStyle: CardBoxStyle = CardBoxStyle.NEWSPAPER_HEADLINE,
    val ctaLabel: String = "বিস্তারিত দেখুন",
    val isWalking: Boolean = false,
    val backdrop: SceneBackdrop = SceneBackdrop.MODERN_OFFICE,
    val movingProp: MovingPropType = MovingPropType.NONE,
    val animation3D: Animation3DStyle = Animation3DStyle.FLOATING_BOUNCE,
    val textReveal: TextRevealStyle = TextRevealStyle.PEN_WRITE,
    val theme: NewspaperTheme = NewspaperTheme.ROYAL_NAVY_HEADLINE,
    val fontStyle: SlideFontStyle = SlideFontStyle.HIND_SILIGURI,
    val sfxCue: SfxCueType = SfxCueType.FAST_AIR_WHOOSH,
    val showFloatingCoins: Boolean = false,
    val showConfetti: Boolean = false,
    val targetPercent: Int = 0,
    val counterValue: Long = 0L,
    val counterPrefix: String = "",
    val counterSuffix: String = "",
    val highlightBoxMark: String = "", // "", "CHECK", "CROSS", "GLOW", "HIGHLIGHT"
    val phoneSubtitle: String = "",
    val characterRoleId: String = "narrator",
    val paymentBrandKey: String = "",
    val isDialogue: Boolean = false,
    val secondaryCharacterRoleId: String = "",
    val castMode: CastMode = CastMode.SOLO,
    val tertiaryCharacterRoleId: String = "",
    val crowdType: String = "",
    val factCheckOverride: FactCheckOverride = FactCheckOverride.AUTO,
    val speakerLabel: String = "",
    val socialPlatformKey: String = "",
    val sceneId: String = "",
    val locationKey: String = "",
    val pose: CharacterPose = CharacterPose.STANDING,
    val activeSpeaker: String = "",
    val targetListener: String = "",
    val cameraFraming: CameraFraming = CameraFraming.MEDIUM,
    val brandLogoKey: String = "",
    val placeType: PlaceType = PlaceType.OFFICE_INTERIOR,
    val settingDetails: String = "",
    val positioning: ScenePositioning = ScenePositioning.FACE_TO_FACE_DESK,
    val interactionMode: InteractionMode = InteractionMode.ONE_ON_ONE,
    val charactersList: List<String> = emptyList(),
    val targetListenersList: List<String> = emptyList(),
    val lighting: SceneLighting = SceneLighting.AUTO,
    val propKey: String = "",
    val animalKey: String = "",
    val roleplayPresetKey: String = "",
    val bgmCueKey: String = "",
    val cinemaModeKey: String = "",
    val cinemaLetterbox: Boolean = false,
    val promoEnabled: Boolean = false,
    val promoProductKey: String = "",
    val promoOfferKey: String = "",
    val promoTitle: String = "",
    val promoOldPrice: String = "",
    val promoNewPrice: String = "",
    val promoDiscountLabel: String = "",
    val promoScenePresetKey: String = "",
    val promoSlidePositionKey: String = "",
    val promoCharacterPresetKey: String = "",
    val promoTrustBadgesCsv: String = "",
    val promoFeaturesText: String = "",
    val promoWebsite: String = "",
    val promoWhatsapp: String = "",
    val promoShowHighlightFx: Boolean = true,
    val promoShowCountdown: Boolean = true,
    val promoShowPaymentLogos: Boolean = true,
    val promoLogoPositionKey: String = "top_left",
    val promoUseCustomImage: Boolean = true,
    val onlinePromoCategoryKey: String = "",
    val agriSceneKey: String = "",
    val agriActionKey: String = "",
    val supplyChainSceneKey: String = "",
    val dailyLifeSceneKey: String = "",
    val actionWork: String = "",
    val directionHint: String = "",
    val motionText: String = "",
    val sfxHint: String = "",
    val bgmMoodKey: String = "",
    val secondarySfxKey: String = "",
    val visualPreset: VisualPresetTheme = VisualPresetTheme.LEGACY_AUTO,
    val cardTextAnimMode: CardTextAnimMode = CardTextAnimMode.WORD_POP_PILL,
    val connectorMode: ConnectorDiagramMode = ConnectorDiagramMode.NONE,
    val cardMorphMode: CardMorphMode = CardMorphMode.STAGGERED_REVEAL,
    val enableStrikethroughEffect: Boolean = false,
    val enableCalloutCircle: Boolean = false,
    val slotSwapTargetText: String = "",
    val sectionCounterLabel: String = "",
    val pillBadgeText: String = "",
    val cartoonNameTag: String = "",
    val editorialWidgetType: EditorialWidgetType = EditorialWidgetType.AUTO,
    val editorialSubHeader: String = "",
    val editorialHighlightWord: String = "",
    val editorialStampLabel: String = ""
) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(1000L)

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("index", index)
        put("startMs", startMs)
        put("endMs", endMs)
        put("text", text)
        put("keywords", JSONArray(highlightedKeywords))
        put("badgeLabel", badgeLabel)
        put("statusPillLabel", statusPillLabel)
        put("statusPillColorHex", statusPillColorHex)
        put("stepNumberLabel", stepNumberLabel)
        put("emoji", emoji)
        put("extraEmojis", JSONArray(extraEmojis))
        put("icon3D", icon3D.name)
        put("icon3DKey", icon3DKey)
        put("layoutType", layoutType.name)
        put("entranceStyle", entranceStyle.name)
        put("transitionStyle", transitionStyle.name)
        put("characterScene", characterScene.name)
        put("characterExpression", characterExpression.name)
        put("humanMotionIcon", humanMotionIcon.name)
        put("cardBoxStyle", cardBoxStyle.name)
        put("ctaLabel", ctaLabel)
        put("isWalking", isWalking)
        put("backdrop", backdrop.name)
        put("movingProp", movingProp.name)
        put("animation3D", animation3D.name)
        put("textReveal", textReveal.name)
        put("theme", theme.name)
        put("fontStyle", fontStyle.name)
        put("sfxCue", sfxCue.name)
        put("showFloatingCoins", showFloatingCoins)
        put("showConfetti", showConfetti)
        put("targetPercent", targetPercent)
        put("counterValue", counterValue)
        put("counterPrefix", counterPrefix)
        put("counterSuffix", counterSuffix)
        put("highlightBoxMark", highlightBoxMark)
        put("phoneSubtitle", phoneSubtitle)
        put("characterRoleId", characterRoleId)
        put("paymentBrandKey", paymentBrandKey)
        put("isDialogue", isDialogue)
        put("secondaryCharacterRoleId", secondaryCharacterRoleId)
        put("castMode", castMode.name)
        put("tertiaryCharacterRoleId", tertiaryCharacterRoleId)
        put("crowdType", crowdType)
        put("factCheckOverride", factCheckOverride.name)
        put("speakerLabel", speakerLabel)
        put("socialPlatformKey", socialPlatformKey)
        put("scene_id", sceneId)
        put("location", locationKey)
        put("pose", pose.key)
        put("active_speaker", activeSpeaker)
        put("target_listener", targetListener)
        put("camera_framing", cameraFraming.key)
        put("brand_logo_key", brandLogoKey)
        put("place_type", placeType.key)
        put("setting_details", settingDetails)
        put("positioning", positioning.key)
        put("interaction_mode", interactionMode.key)
        put("characters", JSONArray(charactersList))
        put("target_listeners", JSONArray(targetListenersList))
        put("lighting", lighting.key)
        put("propKey", propKey)
        put("animalKey", animalKey)
        put("roleplayPresetKey", roleplayPresetKey)
        put("bgmCueKey", bgmCueKey)
        put("cinemaModeKey", cinemaModeKey)
        put("cinemaLetterbox", cinemaLetterbox)
        put("promoEnabled", promoEnabled)
        put("promoProductKey", promoProductKey)
        put("promoOfferKey", promoOfferKey)
        put("promoTitle", promoTitle)
        put("promoOldPrice", promoOldPrice)
        put("promoNewPrice", promoNewPrice)
        put("promoDiscountLabel", promoDiscountLabel)
        put("promoScenePresetKey", promoScenePresetKey)
        put("promoSlidePositionKey", promoSlidePositionKey)
        put("promoCharacterPresetKey", promoCharacterPresetKey)
        put("promoTrustBadgesCsv", promoTrustBadgesCsv)
        put("promoFeaturesText", promoFeaturesText)
        put("promoWebsite", promoWebsite)
        put("promoWhatsapp", promoWhatsapp)
        put("promoShowHighlightFx", promoShowHighlightFx)
        put("promoShowCountdown", promoShowCountdown)
        put("promoShowPaymentLogos", promoShowPaymentLogos)
        put("promoLogoPositionKey", promoLogoPositionKey)
        put("promoUseCustomImage", promoUseCustomImage)
        put("onlinePromoCategoryKey", onlinePromoCategoryKey)
        put("agriSceneKey", agriSceneKey)
        put("agriActionKey", agriActionKey)
        put("supplyChainSceneKey", supplyChainSceneKey)
        put("dailyLifeSceneKey", dailyLifeSceneKey)
        put("actionWork", actionWork)
        put("directionHint", directionHint)
        put("motionText", motionText)
        put("sfxHint", sfxHint)
        put("bgmMoodKey", bgmMoodKey)
        put("secondarySfxKey", secondarySfxKey)
        put("visualPreset", visualPreset.key)
        put("cardTextAnimMode", cardTextAnimMode.key)
        put("connectorMode", connectorMode.key)
        put("cardMorphMode", cardMorphMode.key)
        put("enableStrikethroughEffect", enableStrikethroughEffect)
        put("enableCalloutCircle", enableCalloutCircle)
        put("slotSwapTargetText", slotSwapTargetText)
        put("sectionCounterLabel", sectionCounterLabel)
        put("pillBadgeText", pillBadgeText)
        put("cartoonNameTag", cartoonNameTag)
        put("editorialWidgetType", editorialWidgetType.key)
        put("editorialSubHeader", editorialSubHeader)
        put("editorialHighlightWord", editorialHighlightWord)
        put("editorialStampLabel", editorialStampLabel)
    }

    companion object {
        fun fromJson(obj: JSONObject): MotionSlide {
            val kwArr = obj.optJSONArray("keywords")
            val keywords = mutableListOf<String>()
            if (kwArr != null) {
                for (i in 0 until kwArr.length()) {
                    keywords.add(kwArr.optString(i))
                }
            }
            val extraArr = obj.optJSONArray("extraEmojis")
            val extraEms = mutableListOf<String>()
            if (extraArr != null) {
                for (i in 0 until extraArr.length()) {
                    val v = extraArr.optString(i)
                    if (v.isNotBlank()) extraEms.add(v)
                }
            }
            return MotionSlide(
                id = obj.optString("id", UUID.randomUUID().toString()),
                index = obj.optInt("index", 0),
                startMs = obj.optLong("startMs", 0L),
                endMs = obj.optLong("endMs", 4000L),
                text = obj.optString("text", ""),
                highlightedKeywords = keywords,
                badgeLabel = obj.optString("badgeLabel", ""),
                statusPillLabel = obj.optString("statusPillLabel", ""),
                statusPillColorHex = obj.optInt("statusPillColorHex", 0xFF10B981.toInt()),
                stepNumberLabel = obj.optString("stepNumberLabel", "১"),
                emoji = obj.optString("emoji", "💡"),
                extraEmojis = extraEms,
                icon3D = runCatching { Icon3DType.valueOf(obj.optString("icon3D")) }
                    .getOrDefault(Icon3DType.IDEA_BULB),
                icon3DKey = obj.optString("icon3DKey", "idea_bulb_gold"),
                layoutType = runCatching { SlideLayoutType.valueOf(obj.optString("layoutType")) }
                    .getOrDefault(SlideLayoutType.CHARACTER_SPEECH),
                entranceStyle = runCatching { CardEntranceStyle.valueOf(obj.optString("entranceStyle")) }
                    .getOrDefault(CardEntranceStyle.POP_BOUNCE),
                transitionStyle = runCatching { TransitionStyle.valueOf(obj.optString("transitionStyle")) }
                    .getOrDefault(TransitionStyle.NONE),
                characterScene = runCatching { CharacterScene.valueOf(obj.optString("characterScene")) }
                    .getOrDefault(CharacterScene.MODERN_EXPLAINER_MAN),
                characterExpression = runCatching { CharacterExpression.valueOf(obj.optString("characterExpression")) }
                    .getOrDefault(CharacterExpression.EXPLAINING),
                humanMotionIcon = runCatching { HumanMotionIcon.valueOf(obj.optString("humanMotionIcon")) }
                    .getOrDefault(HumanMotionIcon.WALKING),
                cardBoxStyle = runCatching { CardBoxStyle.valueOf(obj.optString("cardBoxStyle")) }
                    .getOrDefault(CardBoxStyle.NEWSPAPER_HEADLINE),
                ctaLabel = obj.optString("ctaLabel", "বিস্তারিত দেখুন"),
                isWalking = obj.optBoolean("isWalking", false),
                backdrop = runCatching { SceneBackdrop.valueOf(obj.optString("backdrop")) }
                    .getOrDefault(SceneBackdrop.MODERN_OFFICE),
                movingProp = runCatching { MovingPropType.valueOf(obj.optString("movingProp")) }
                    .getOrDefault(MovingPropType.NONE),
                animation3D = runCatching { Animation3DStyle.valueOf(obj.optString("animation3D")) }
                    .getOrDefault(Animation3DStyle.FLOATING_BOUNCE),
                textReveal = runCatching { TextRevealStyle.valueOf(obj.optString("textReveal")) }
                    .getOrDefault(TextRevealStyle.PEN_WRITE),
                theme = runCatching { NewspaperTheme.valueOf(obj.optString("theme")) }
                    .getOrDefault(NewspaperTheme.ROYAL_NAVY_HEADLINE),
                fontStyle = runCatching { SlideFontStyle.valueOf(obj.optString("fontStyle")) }
                    .getOrDefault(SlideFontStyle.HIND_SILIGURI),
                sfxCue = SfxCatalog.resolveFromJson(obj.optString("sfxCue")),
                showFloatingCoins = obj.optBoolean("showFloatingCoins", false),
                showConfetti = obj.optBoolean("showConfetti", false),
                targetPercent = obj.optInt("targetPercent", 0),
                counterValue = obj.optLong("counterValue", 0L),
                counterPrefix = obj.optString("counterPrefix", ""),
                counterSuffix = obj.optString("counterSuffix", ""),
                highlightBoxMark = obj.optString("highlightBoxMark", ""),
                phoneSubtitle = obj.optString("phoneSubtitle", ""),
                characterRoleId = obj.optString("characterRoleId", "narrator"),
                paymentBrandKey = obj.optString("paymentBrandKey", ""),
                isDialogue = obj.optBoolean("isDialogue", false),
                secondaryCharacterRoleId = obj.optString("secondaryCharacterRoleId", ""),
                castMode = runCatching { CastMode.valueOf(obj.optString("castMode")) }
                    .getOrDefault(if (obj.optBoolean("isDialogue", false)) CastMode.DIALOGUE_2 else CastMode.SOLO),
                tertiaryCharacterRoleId = obj.optString("tertiaryCharacterRoleId", ""),
                crowdType = obj.optString("crowdType", ""),
                factCheckOverride = runCatching { FactCheckOverride.valueOf(obj.optString("factCheckOverride")) }
                    .getOrDefault(FactCheckOverride.AUTO),
                speakerLabel = obj.optString("speakerLabel", ""),
                socialPlatformKey = obj.optString("socialPlatformKey", ""),
                sceneId = obj.optString("scene_id", "scene_${obj.optInt("index", 0) + 1}"),
                locationKey = obj.optString("location", ""),
                pose = CharacterPose.fromKey(obj.optString("pose", if (obj.optBoolean("isWalking", false)) "walking" else "standing")),
                activeSpeaker = obj.optString("active_speaker", obj.optString("characterRoleId", "narrator")),
                targetListener = obj.optString("target_listener", obj.optString("secondaryCharacterRoleId", "")),
                cameraFraming = CameraFraming.fromKey(obj.optString("camera_framing", "medium")),
                brandLogoKey = obj.optString("brand_logo_key", obj.optString("socialPlatformKey", obj.optString("paymentBrandKey", ""))),
                placeType = PlaceType.fromKey(obj.optString("place_type", obj.optString("location", "office_interior"))),
                settingDetails = obj.optString("setting_details", ""),
                positioning = ScenePositioning.fromKey(obj.optString("positioning", "face_to_face_desk")),
                interactionMode = InteractionMode.fromKey(obj.optString("interaction_mode", "one_on_one")),
                charactersList = obj.optJSONArray("characters")?.let { arr ->
                    (0 until arr.length()).mapNotNull { i -> arr.optString(i).trim().takeIf { it.isNotEmpty() } }
                } ?: emptyList(),
                targetListenersList = obj.optJSONArray("target_listeners")?.let { arr ->
                    (0 until arr.length()).mapNotNull { i -> arr.optString(i).trim().takeIf { it.isNotEmpty() } }
                } ?: obj.optString("target_listener", "").takeIf { it.isNotBlank() }?.let { listOf(it) } ?: emptyList(),
                lighting = SceneLighting.fromKey(obj.optString("lighting", "auto")),
                propKey = obj.optString("propKey", ""),
                animalKey = obj.optString("animalKey", ""),
                roleplayPresetKey = obj.optString("roleplayPresetKey", ""),
                bgmCueKey = obj.optString("bgmCueKey", ""),
                cinemaModeKey = obj.optString("cinemaModeKey", ""),
                cinemaLetterbox = obj.optBoolean("cinemaLetterbox", false),
                promoEnabled = obj.optBoolean("promoEnabled", false),
                promoProductKey = obj.optString("promoProductKey", ""),
                promoOfferKey = obj.optString("promoOfferKey", ""),
                promoTitle = obj.optString("promoTitle", ""),
                promoOldPrice = obj.optString("promoOldPrice", ""),
                promoNewPrice = obj.optString("promoNewPrice", ""),
                promoDiscountLabel = obj.optString("promoDiscountLabel", ""),
                promoScenePresetKey = obj.optString("promoScenePresetKey", ""),
                promoSlidePositionKey = obj.optString("promoSlidePositionKey", ""),
                promoCharacterPresetKey = obj.optString("promoCharacterPresetKey", ""),
                promoTrustBadgesCsv = obj.optString("promoTrustBadgesCsv", ""),
                promoFeaturesText = obj.optString("promoFeaturesText", ""),
                promoWebsite = obj.optString("promoWebsite", ""),
                promoWhatsapp = obj.optString("promoWhatsapp", ""),
                promoShowHighlightFx = obj.optBoolean("promoShowHighlightFx", true),
                promoShowCountdown = obj.optBoolean("promoShowCountdown", true),
                promoShowPaymentLogos = obj.optBoolean("promoShowPaymentLogos", true),
                promoLogoPositionKey = obj.optString("promoLogoPositionKey", "top_left"),
                promoUseCustomImage = obj.optBoolean("promoUseCustomImage", true),
                onlinePromoCategoryKey = obj.optString("onlinePromoCategoryKey", ""),
                agriSceneKey = obj.optString("agriSceneKey", ""),
                agriActionKey = obj.optString("agriActionKey", ""),
                supplyChainSceneKey = obj.optString("supplyChainSceneKey", ""),
                dailyLifeSceneKey = obj.optString("dailyLifeSceneKey", ""),
                actionWork = obj.optString("actionWork", obj.optString("action_work", "")),
                directionHint = obj.optString("directionHint", obj.optString("direction", "")),
                motionText = obj.optString("motionText", obj.optString("motion_text", "")),
                sfxHint = obj.optString("sfxHint", obj.optString("sfx", "")),
                bgmMoodKey = obj.optString("bgmMoodKey", obj.optString("bgm_mood", "")),
                secondarySfxKey = obj.optString("secondarySfxKey", ""),
                visualPreset = VisualPresetTheme.fromKey(obj.optString("visualPreset", "auto")),
                cardTextAnimMode = CardTextAnimMode.fromKey(obj.optString("cardTextAnimMode", "word_pop")),
                connectorMode = ConnectorDiagramMode.fromKey(obj.optString("connectorMode", "none")),
                cardMorphMode = CardMorphMode.fromKey(obj.optString("cardMorphMode", "stagger")),
                enableStrikethroughEffect = obj.optBoolean("enableStrikethroughEffect", false),
                enableCalloutCircle = obj.optBoolean("enableCalloutCircle", false),
                slotSwapTargetText = obj.optString("slotSwapTargetText", ""),
                sectionCounterLabel = obj.optString("sectionCounterLabel", ""),
                pillBadgeText = obj.optString("pillBadgeText", ""),
                cartoonNameTag = obj.optString("cartoonNameTag", ""),
                editorialWidgetType = EditorialWidgetType.fromKey(obj.optString("editorialWidgetType", "auto")),
                editorialSubHeader = obj.optString("editorialSubHeader", ""),
                editorialHighlightWord = obj.optString("editorialHighlightWord", ""),
                editorialStampLabel = obj.optString("editorialStampLabel", "")
            )
        }
    }
}

data class AudioTrackInfo(
    val uri: Uri,
    val fileName: String,
    val durationMs: Long,
    val waveform: FloatArray,
    val loudnessDb: Float = -14.5f,
    val recommendedBoostGain: Float = 1.0f,
    val isQuiet: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AudioTrackInfo) return false
        return uri == other.uri && fileName == other.fileName && durationMs == other.durationMs
    }

    override fun hashCode(): Int {
        var result = uri.hashCode()
        result = 31 * result + fileName.hashCode()
        result = 31 * result + durationMs.hashCode()
        return result
    }
}

sealed interface ExportState {
    data object Idle : ExportState
    data class Rendering(val progress: Float, val statusMessage: String) : ExportState
    data class Success(val uri: Uri, val fileName: String, val sizeBytes: Long) : ExportState
    data class Error(val message: String) : ExportState
}

enum class StudioTab(val label: String) {
    STUDIO("Studio"),
    SCRIPT("Script"),
    SLIDES("Slides"),
    EXPORT("Export"),
    GUIDE("Guide")
}

fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%02d:%02d".format(min, sec)
}

fun formatSlideRange(startMs: Long, endMs: Long): String =
    "${formatTimeMs(startMs)} - ${formatTimeMs(endMs)}"

fun toBengaliDigits(num: Long): String = num.toString().map { ch ->
    when (ch) {
        '0' -> '০'; '1' -> '১'; '2' -> '২'; '3' -> '৩'; '4' -> '৪'
        '5' -> '৫'; '6' -> '৬'; '7' -> '৭'; '8' -> '৮'; '9' -> '৯'
        else -> ch
    }
}.joinToString("")

fun toBengaliDigits(num: Int): String = toBengaliDigits(num.toLong())
