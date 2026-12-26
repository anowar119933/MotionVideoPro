package com.example.data

/**
 * Smart Semantic SFX Matcher mapped 100% to the 100 crisp 0.5s / 1.0s studio SFX:
 * 1. Promo & Ad: Whooshes & Transitions (01–20)
 * 2. Promo & Ad: Reveals, Impacts & Hits (21–40)
 * 3. Tech, UI & HUD Clicks (41–60)
 * 4. Sci-Fi, Glitch & Digital FX (61–80)
 * 5. Gaming Impacts, Power & Alerts (81–100)
 *
 * - Enforces Strict Islamic Guard (only gentle air/paper/chime transitions on Islamic slides).
 * - Enforces Smart Anti-Repeat Rule so consecutive slides always feel crisp & fresh.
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
        // STRICT ISLAMIC GUARD — serene, soft, instrument-free air/paper/chime transitions only
        if (isIslamicText(lower)) {
            val islamicCandidates = when {
                listOf("কোরআন", "কুরআন", "হাদিস", "বই", "পৃষ্ঠা", "quran", "hadith", "book").any { lower.contains(it) } ->
                    listOf(SfxCueType.PAPER_FLICK, SfxCueType.GLASS_CHIME, SfxCueType.SOFT_SILK_SWISH)
                listOf("মসজিদ", "নামাজ", "ঈদ", "mosque", "prayer", "eid").any { lower.contains(it) } ->
                    listOf(SfxCueType.LIGHT_LEAK_SWEEP, SfxCueType.GLASS_CHIME, SfxCueType.SOFT_SILK_SWISH)
                else -> SfxCatalog.ISLAMIC_POOL
            }
            return SfxCatalog.pickNonRepeating(islamicCandidates, previousCue, isIslamicContext = true)
        }

        val candidates = mutableListOf<SfxCueType>()

        fun addIf(kws: List<String>, vararg cues: SfxCueType) {
            if (kws.any { lower.contains(it) }) candidates.addAll(cues)
        }

        // Vehicles / Motion Props -> crisp transitions & alerts (never harsh engine noise!)
        when (movingProp) {
            MovingPropType.POLICE_CAR -> candidates.addAll(listOf(SfxCueType.WARNING_SIREN, SfxCueType.DRAMATIC_HIT_SHORT))
            MovingPropType.AMBULANCE -> candidates.addAll(listOf(SfxCueType.WARNING_SIREN, SfxCueType.ALERT_DOUBLE_BEEP))
            MovingPropType.FIRE_TRUCK -> candidates.addAll(listOf(SfxCueType.WARNING_SIREN, SfxCueType.ALERT_DOUBLE_BEEP))
            MovingPropType.AIRPLANE -> candidates.addAll(listOf(SfxCueType.VELOCITY_WHOOSH, SfxCueType.SHIMMER_WHOOSH))
            MovingPropType.HELICOPTER -> candidates.addAll(listOf(SfxCueType.SUB_WHOOSH, SfxCueType.AIR_BURST))
            MovingPropType.ROCKET -> candidates.addAll(listOf(SfxCueType.POWER_UP_SWEEP, SfxCueType.EXPLOSION_PUNCH))
            MovingPropType.TRAIN, MovingPropType.BUS_METRO -> candidates.addAll(listOf(SfxCueType.BASS_GLIDE, SfxCueType.FAST_AIR_WHOOSH))
            MovingPropType.CAR, MovingPropType.CNG -> candidates.addAll(listOf(SfxCueType.WHIP_PAN_SWOOSH, SfxCueType.VELOCITY_WHOOSH))
            MovingPropType.BOAT, MovingPropType.SHIP_LAUNCH -> candidates.addAll(listOf(SfxCueType.SOFT_SILK_SWISH, SfxCueType.SUB_WHOOSH))
            MovingPropType.BICYCLE -> candidates.addAll(listOf(SfxCueType.COIN_FLIP_PING, SfxCueType.SNAPPY_WIPE))
            else -> {}
        }

        // Money, Payments, Promo & Sales
        if (hasPaymentBrand || hasMoneyNumber) {
            candidates.addAll(listOf(SfxCueType.CASH_REGISTER_DING, SfxCueType.COIN_FLIP_PING, SfxCueType.COIN_COLLECT))
        }
        addIf(
            listOf("টাকা", "বোনাস", "বিকাশ", "নগদ", "রকেট", "উপায়", "ডিসকাউন্ট", "অফার", "ছাড়", "বিক্রি", "লাভ", "আয়", "আয়", "বেতন", "bkash", "nagad", "rocket", "money", "sale", "offer", "discount", "price", "cash", "bonus", "salary"),
            SfxCueType.CASH_REGISTER_DING, SfxCueType.COIN_COLLECT, SfxCueType.COIN_FLIP_PING
        )

        // Tech, AI, Sci-Fi, Glitch, Hacking, Cyber
        addIf(
            listOf("হ্যাক", "ভাইরাস", "গ্লিচ", "ক্র্যাশ", "সিস্টেম", "সাইবার", "hack", "glitch", "cyber", "virus", "bug", "crash"),
            SfxCueType.CYBER_GLITCH_TEAR, SfxCueType.BITCRUSH_ZAP, SfxCueType.BASS_GLITCH_DROP
        )
        addIf(
            listOf("এআই", "কম্পিউটার", "ডিজিটাল", "ডেটা", "রোবট", "লেজার", "স্ক্যান", "ai", "tech", "data", "robot", "laser", "scan", "matrix", "code"),
            SfxCueType.MATRIX_DECODE, SfxCueType.LASER_SCAN_SWEEP, SfxCueType.DATA_TICK_BURST, SfxCueType.SCANNER_BEEP
        )
        addIf(
            listOf("রাডার", "সিগন্যাল", "লোকেশন", "ম্যাপ", "জিপিএস", "radar", "signal", "gps", "map", "location"),
            SfxCueType.RADAR_PING, SfxCueType.SIGNAL_DROP, SfxCueType.MODEM_CHIRP_SHORT
        )
        addIf(
            listOf("পাওয়ার", "চার্জ", "ব্যাটারি", "বিদ্যুৎ", "power", "charge", "electric", "spark", "emp", "plasma"),
            SfxCueType.ELECTRIC_SPARK, SfxCueType.PLASMA_ZAP, SfxCueType.EMP_PULSE
        )
        addIf(
            listOf("অ্যাপ", "সফটওয়্যার", "লোডিং", "আপডেট", "ইনস্টল", "app", "update", "loading", "install", "login", "open"),
            SfxCueType.APP_OPEN_POP, SfxCueType.LOADING_COMPLETE, SfxCueType.ACCESS_GRANTED
        )
        addIf(
            listOf("মেসেজ", "চ্যাট", "হোয়াটসঅ্যাপ", "মেসেঞ্জার", "কল", "ফোন", "নোটিফিকেশন", "sms", "message", "chat", "whatsapp", "call", "ring", "notification"),
            SfxCueType.NOTIFICATION_PING, SfxCueType.DIAL_TONE_BLIP, SfxCueType.HUD_SELECT
        )
        if (hasPhoneOverlay) {
            candidates.addAll(listOf(SfxCueType.NOTIFICATION_PING, SfxCueType.UI_TAP_CLEAN, SfxCueType.HUD_SELECT))
        }

        // Forms, Typing, Official Docs & Stamp
        if (hasForm) {
            candidates.addAll(listOf(SfxCueType.KEYBOARD_TAP, SfxCueType.ENTER_KEY_THUMP, SfxCueType.DATA_TICK_BURST))
        }
        addIf(
            listOf("টাইপ", "কীবোর্ড", "লগইন", "পাসওয়ার্ড", "ফরম", "আবেদন", "type", "keyboard", "form", "submit", "enter"),
            SfxCueType.KEYBOARD_TAP, SfxCueType.ENTER_KEY_THUMP, SfxCueType.MOUSE_CLICK_CRISP
        )
        addIf(
            listOf("গেজেট", "স্ট্যাম্প", "নোটিশ", "আইন", "আদালত", "এনআইডি", "পাসপোর্ট", "দলিল", "stamp", "notice", "official", "nid", "passport", "court", "law"),
            SfxCueType.STAMP_SLAM, SfxCueType.PAPER_FLICK, SfxCueType.CLEAN_LOGO_BOOM
        )
        addIf(
            listOf("ক্যামেরা", "ছবি", "ফটো", "ফ্ল্যাশ", "স্ক্রিনশট", "camera", "photo", "flash", "screenshot"),
            SfxCueType.CAMERA_SHUTTER, SfxCueType.FLASH_CHARGE_POP, SfxCueType.LIGHT_LEAK_SWEEP
        )

        // Gaming, Action, Fight, Power & Victory
        addIf(
            listOf("তলোয়ার", "যুদ্ধ", "লড়াই", "লড়াই", "সোর্ড", "sword", "clash", "blade", "steel"),
            SfxCueType.SWORD_CLASH, SfxCueType.METAL_SWISH, SfxCueType.ARMOR_IMPACT
        )
        addIf(
            listOf("বিস্ফোরণ", "বোমা", "আগুন", "ব্লাস্ট", "explosion", "blast", "bomb", "boom"),
            SfxCueType.EXPLOSION_PUNCH, SfxCueType.CINEMATIC_SLAM, SfxCueType.SUB_BASS_DROP
        )
        addIf(
            listOf("গুলি", "বন্দুক", "রিলোড", "শুট", "হেডশট", "gun", "shoot", "reload", "headshot", "sniper"),
            SfxCueType.HEADSHOT_DING, SfxCueType.RELOAD_CLICK, SfxCueType.CRITICAL_HIT
        )
        addIf(
            listOf("মারপিট", "ঘুষি", "চড়", "চড়", "থাপ্পড়", "আঘাত", "ধাক্কা", "fight", "punch", "slap", "hit", "attack"),
            SfxCueType.PUNCH_THUD, SfxCueType.CRITICAL_HIT, SfxCueType.ARMOR_IMPACT
        )
        addIf(
            listOf("বিজয়", "বিজয়", "জয়", "জয়", "সফল", "চ্যাম্পিয়ন", "পুরস্কার", "লেভেল", "victory", "win", "level up", "success", "champion", "congrats"),
            SfxCueType.LEVEL_UP_CHIME, SfxCueType.SUCCESS_CHIME, SfxCueType.LOOT_DROP_SPARKLE, SfxCueType.GO_START_CHIME
        )
        addIf(
            listOf("শুরু", "কাউন্টডাউন", "রেস", "ম্যাচ", "খেলা", "স্টার্ট", "countdown", "start", "go", "match", "game"),
            SfxCueType.COUNTDOWN_BEEP, SfxCueType.GO_START_CHIME, SfxCueType.POWER_UP_SWEEP
        )
        addIf(
            listOf("সাবস্ক্রাইব", "ফলো", "লাইক", "শেয়ার", "শেয়ার", "কমেন্ট", "subscribe", "follow", "like", "share", "comment"),
            SfxCueType.SPARKLE_DING, SfxCueType.APP_OPEN_POP, SfxCueType.BUBBLE_POP
        )

        // Drama, Twist, Warning, Error, Loss & Comeback
        addIf(
            listOf("সাবধান", "সতর্ক", "ব্রেকিং", "বিপদ", "স্ক্যাম", "প্রতারণা", "জরুরি", "warning", "alert", "breaking", "scam", "fraud", "danger"),
            SfxCueType.DRAMATIC_HIT_SHORT, SfxCueType.ALERT_DOUBLE_BEEP, SfxCueType.WARNING_SIREN, SfxCueType.CINEMATIC_BRAAM_SHORT
        )
        addIf(
            listOf("ভুল", "নিষেধ", "বন্ধ", "বাতিল", "ফেইক", "ডিনাই", "wrong", "error", "denied", "ban", "fake", "cancel", "fail"),
            SfxCueType.ERROR_BUZZER, SfxCueType.ACCESS_DENIED, SfxCueType.HUD_BACK
        )
        addIf(
            listOf("সঠিক", "হ্যাঁ", "নিশ্চিত", "অনুমোদিত", "ভেরিফাইড", "correct", "right", "approved", "verified", "granted", "yes"),
            SfxCueType.SUCCESS_CHIME, SfxCueType.ACCESS_GRANTED, SfxCueType.GLASS_CHIME
        )
        addIf(
            listOf("রহস্য", "গোপন", "চমক", "টুইস্ট", "হঠাৎ", "অবাক", "mystery", "secret", "reveal", "twist", "shock"),
            SfxCueType.CINEMATIC_BRAAM_SHORT, SfxCueType.CLEAN_LOGO_BOOM, SfxCueType.REVERSE_CYMBAL_SHORT, SfxCueType.SUB_BASS_DROP
        )
        addIf(
            listOf("লোকসান", "ক্ষতি", "দুঃখ", "কান্না", "হতাশ", "ব্যর্থ", "শটডাউন", "loss", "sad", "cry", "shutdown", "down"),
            SfxCueType.POWER_DOWN_DROP, SfxCueType.TAPE_STOP, SfxCueType.CRT_POWER_OFF
        )
        addIf(
            listOf("ঘুরে দাঁড়ানো", "ঘুরে দাঁড়ানো", "নতুন আইডিয়া", "নতুন আইডিয়া", "আইডিয়া", "বুদ্ধি", "কামব্যাক", "idea", "comeback", "sparkle", "breakthrough"),
            SfxCueType.SPARKLE_DING, SfxCueType.SHIMMER_WHOOSH, SfxCueType.POWER_UP_SWEEP
        )
        addIf(
            listOf("রিওয়াইন্ড", "অতীত", "ফ্ল্যাশব্যাক", "স্মৃতি", "rewind", "flashback", "memory", "past"),
            SfxCueType.QUICK_REWIND, SfxCueType.REVERSE_WHOOSH, SfxCueType.LIGHT_LEAK_SWEEP
        )
        addIf(
            listOf("ঘড়ি", "ঘড়ি", "সময়", "সময়", "মিনিট", "সেকেন্ড", "clock", "time", "timer"),
            SfxCueType.SOFT_TICK, SfxCueType.COUNTDOWN_BEEP, SfxCueType.MENU_SCROLL_TICK
        )
        addIf(
            listOf("রেডিও", "ওয়াকি", "পুলিশ", "থানা", "গ্রেপ্তার", "radio", "police", "arrest"),
            SfxCueType.RADIO_SQUELCH, SfxCueType.WARNING_SIREN, SfxCueType.DRAMATIC_HIT_SHORT
        )

        // Video-Matched Kinetic Motion FX
        addIf(
            listOf("সার্চ", "খুঁজুন", "টাইপ করো", "search", "query", "typing", "prompt", "প্রম্পট"),
            SfxCueType.TYPING_BURST_MECH, SfxCueType.ENTER_KEY_THUMP, SfxCueType.CURSOR_CLICK_POP
        )
        addIf(
            listOf("ক্লিক", "বাটন", "সাবমিট", "সিলেক্ট", "click", "submit", "button", "select"),
            SfxCueType.CURSOR_CLICK_POP, SfxCueType.MOUSE_CLICK_CRISP
        )
        addIf(
            listOf("মাসে আয়", "মাসে আয়", "লাখ টাকা", "কাউন্টার", "আয়ের হিসাব", "আয়ের হিসাব", "counter", "revenue", "milestone"),
            SfxCueType.COIN_COUNTER_ROLL, SfxCueType.CASH_REGISTER_DING
        )
        addIf(
            listOf("চেক", "টিক", "ফর্মুলা", "সূত্র", "কমপ্লিট", "check", "tick", "done", "verified"),
            SfxCueType.CHECKMARK_SPARKLE, SfxCueType.SUCCESS_CHIME
        )
        addIf(
            listOf("হ্যাক", "হ্যাকার", "বিপজ্জনক", "সতর্কতা", "হ্যাজার্ড", "hazard", "breach", "dossier"),
            SfxCueType.HAZARD_PULSE_WARN, SfxCueType.DOSSIER_STAMP_HIT
        )
        addIf(
            listOf("স্টপওয়াচ", "স্টপওয়াচ", "৩ সেকেন্ড", "তিন সেকেন্ড", "৫ সেকেন্ড", "stopwatch", "countdown", "hook timer"),
            SfxCueType.STOPWATCH_TICK_FAST, SfxCueType.COUNTDOWN_BEEP
        )
        addIf(
            listOf("ফলো", "ফলো করুন", "সেভ করে রাখো", "follow", "subscribe"),
            SfxCueType.FOLLOW_BUTTON_CHIME, SfxCueType.SPARKLE_DING
        )
        addIf(
            listOf("ইনবক্স", "ইমেইল", "জিমেইল", "inbox", "gmail", "email", "temp mail"),
            SfxCueType.INBOX_POP_PING, SfxCueType.NOTIFICATION_PING
        )
        addIf(
            listOf("কার্ড", "গ্লাস", "স্লাইড", "সিন", "glass", "card"),
            SfxCueType.GLASS_CARD_SWOOSH, SfxCueType.SNAPPY_WIPE
        )

        if (isTwist) {
            candidates.addAll(0, listOf(SfxCueType.SUB_BASS_DROP, SfxCueType.CINEMATIC_BRAAM_SHORT, SfxCueType.WHIP_PAN_SWOOSH))
        }

        if (ruleDefault != null) candidates.add(ruleDefault)

        // Crisp rotating Promo/Transition pool so generic slides feel ultra-modern & cohesive
        if (candidates.isEmpty()) {
            val rotation = listOf(
                SfxCueType.FAST_AIR_WHOOSH,
                SfxCueType.SNAPPY_WIPE,
                SfxCueType.BUBBLE_POP,
                SfxCueType.SOFT_SILK_SWISH,
                SfxCueType.ZOOM_IN_SWEEP,
                SfxCueType.SOFT_THUD,
                SfxCueType.PAPER_FLICK,
                SfxCueType.SNAP_TRANSITION,
                SfxCueType.SHIMMER_WHOOSH,
                SfxCueType.UI_TAP_CLEAN,
                SfxCueType.DOUBLE_SWISH,
                SfxCueType.ZOOM_OUT_SWEEP
            )
            val start = slideIndex % rotation.size
            candidates.add(rotation[start])
            candidates.add(rotation[(start + 1) % rotation.size])
        }

        return SfxCatalog.pickNonRepeating(candidates.distinct(), previousCue, isIslamicContext = false)
    }

    /**
     * Parses explicit `[সাউন্ড: ...]` hints in Bengali or English directly into the 100 new SFX.
     */
    fun matchExplicitSfx(rawHint: String): SfxCueType? {
        val h = rawHint.trim().lowercase()
        if (h.isBlank()) return null

        val norm = h.replace(" ", "_").replace("-", "_")
        SfxCueType.entries.firstOrNull {
            it.name.equals(norm, ignoreCase = true) ||
                it.label.equals(h, ignoreCase = true) ||
                it.label.lowercase().contains(h)
        }?.let { return it }

        val aliasMap: List<Pair<List<String>, SfxCueType>> = listOf(
            listOf("ফাস্ট হুশ", "বাতাস হুশ", "fast air", "air whoosh") to SfxCueType.FAST_AIR_WHOOSH,
            listOf("হুইপ", "whip") to SfxCueType.WHIP_PAN_SWOOSH,
            listOf("সাব হুশ", "গভীর হুশ", "sub whoosh") to SfxCueType.SUB_WHOOSH,
            listOf("রিভার্স হুশ", "উল্টা হুশ", "reverse whoosh") to SfxCueType.REVERSE_WHOOSH,
            listOf("সিল্ক", "নরম সুইশ", "silk") to SfxCueType.SOFT_SILK_SWISH,
            listOf("জুম ইন", "zoom in") to SfxCueType.ZOOM_IN_SWEEP,
            listOf("জুম আউট", "zoom out") to SfxCueType.ZOOM_OUT_SWEEP,
            listOf("পেপার", "পাতা", "কার্ড", "paper", "page flip") to SfxCueType.PAPER_FLICK,
            listOf("এয়ার বার্স্ট", "air burst") to SfxCueType.AIR_BURST,
            listOf("ডাবল সুইশ", "double swish") to SfxCueType.DOUBLE_SWISH,
            listOf("শিমার", "shimmer") to SfxCueType.SHIMMER_WHOOSH,
            listOf("মেটাল সুইশ", "ব্লেড", "metal swish") to SfxCueType.METAL_SWISH,
            listOf("ওয়াইপ", "wipe") to SfxCueType.SNAPPY_WIPE,
            listOf("বেস গ্লাইড", "bass glide") to SfxCueType.BASS_GLIDE,
            listOf("স্ট্যাটিক হুশ", "static whoosh") to SfxCueType.STATIC_WHOOSH,
            listOf("লাইট লিক", "ফ্ল্যাশ সুইপ", "light leak") to SfxCueType.LIGHT_LEAK_SWEEP,
            listOf("রিওয়াইন্ড", "rewind") to SfxCueType.QUICK_REWIND,
            listOf("সিম্বল", "cymbal") to SfxCueType.REVERSE_CYMBAL_SHORT,
            listOf("স্ন্যাপ", "তুড়ি", "তুড়ি", "snap") to SfxCueType.SNAP_TRANSITION,
            listOf("ভেলোসিটি", "velocity") to SfxCueType.VELOCITY_WHOOSH,
            listOf("বেস ড্রপ", "ড্রপ", "bass drop") to SfxCueType.SUB_BASS_DROP,
            listOf("লোগো বুম", "বুম", "boom", "logo") to SfxCueType.CLEAN_LOGO_BOOM,
            listOf("থাম", "থপ", "soft thud", "thud") to SfxCueType.SOFT_THUD,
            listOf("কিক", "kick") to SfxCueType.PUNCHY_KICK_HIT,
            listOf("গ্লাস চাইম", "ক্রিস্টাল", "বেল", "chime", "bell") to SfxCueType.GLASS_CHIME,
            listOf("স্পার্কেল", "টুইঙ্কল", "sparkle", "ding") to SfxCueType.SPARKLE_DING,
            listOf("বাবল", "পপ", "bubble", "pop") to SfxCueType.BUBBLE_POP,
            listOf("কর্ক", "cork") to SfxCueType.CORK_POP,
            listOf("শাটার", "ক্যামেরা", "shutter", "camera") to SfxCueType.CAMERA_SHUTTER,
            listOf("ফ্ল্যাশ", "flash") to SfxCueType.FLASH_CHARGE_POP,
            listOf("ক্যাশ", "টাকা", "সেল", "cash", "register") to SfxCueType.CASH_REGISTER_DING,
            listOf("কয়েন ফ্লিপ", "coin flip") to SfxCueType.COIN_FLIP_PING,
            listOf("কয়েন", "coin") to SfxCueType.COIN_COLLECT,
            listOf("সাকসেস", "সঠিক", "success", "agree") to SfxCueType.SUCCESS_CHIME,
            listOf("ড্রামাটিক হিট", "নাটকীয় হিট", "dramatic hit") to SfxCueType.DRAMATIC_HIT_SHORT,
            listOf("নক", "কড়া", "কড়া", "woodblock", "knock") to SfxCueType.WOODBLOCK_KNOCK,
            listOf("গ্লাস ক্লিংক", "কাপ", "চা", "clink") to SfxCueType.GLASS_CLINK,
            listOf("বেলুন", "balloon") to SfxCueType.BALLOON_POP,
            listOf("স্ট্যাম্প", "সিল", "হাতুড়ি", "হাতুড়ি", "stamp", "gavel") to SfxCueType.STAMP_SLAM,
            listOf("ক্ল্যাপ", "করতালি", "হাততালি", "থাপ্পড়", "clap", "slap") to SfxCueType.CRISP_CLAP,
            listOf("স্ল্যাম", "দরজা", "slam") to SfxCueType.CINEMATIC_SLAM,
            listOf("ট্যাপ", "tap") to SfxCueType.UI_TAP_CLEAN,
            listOf("ডাবল ক্লিক", "double click") to SfxCueType.DOUBLE_CLICK,
            listOf("ক্লিক", "click", "mouse") to SfxCueType.MOUSE_CLICK_CRISP,
            listOf("টগল অন", "toggle on") to SfxCueType.TOGGLE_SWITCH_ON,
            listOf("টগল অফ", "toggle off") to SfxCueType.TOGGLE_SWITCH_OFF,
            listOf("টিক", "ঘড়ি", "ঘড়ি", "tick", "clock") to SfxCueType.SOFT_TICK,
            listOf("কীবোর্ড", "টাইপ", "key", "type") to SfxCueType.KEYBOARD_TAP,
            listOf("এন্টার", "enter") to SfxCueType.ENTER_KEY_THUMP,
            listOf("হোভার", "hover", "blip") to SfxCueType.HOVER_BLIP,
            listOf("সিলেক্ট", "select") to SfxCueType.HUD_SELECT,
            listOf("ব্যাক", "cancel", "back") to SfxCueType.HUD_BACK,
            listOf("নোটিফিকেশন", "মেসেজ", "notification", "ping") to SfxCueType.NOTIFICATION_PING,
            listOf("অ্যালার্ট বিপ", "ডাবল বিপ", "alert beep") to SfxCueType.ALERT_DOUBLE_BEEP,
            listOf("গ্রান্টেড", "অনুমোদন", "granted") to SfxCueType.ACCESS_GRANTED,
            listOf("ডিনাইড", "বাতিল", "denied") to SfxCueType.ACCESS_DENIED,
            listOf("ডেটা", "data tick") to SfxCueType.DATA_TICK_BURST,
            listOf("স্ক্যানার", "বারকোড", "scanner") to SfxCueType.SCANNER_BEEP,
            listOf("লোডিং", "কমপ্লিট", "loading") to SfxCueType.LOADING_COMPLETE,
            listOf("অ্যাপ ওপেন", "app open") to SfxCueType.APP_OPEN_POP,
            listOf("অ্যাপ ক্লোজ", "app close") to SfxCueType.APP_CLOSE_WHOOSH,
            listOf("গ্লিচ", "glitch") to SfxCueType.CYBER_GLITCH_TEAR,
            listOf("স্ট্যাটিক", "static") to SfxCueType.SHORT_STATIC_BURST,
            listOf("বিটক্রাশ", "bitcrush") to SfxCueType.BITCRUSH_ZAP,
            listOf("টেপ স্টপ", "ভিনাইল", "tape stop") to SfxCueType.TAPE_STOP,
            listOf("টিভি বন্ধ", "crt off") to SfxCueType.CRT_POWER_OFF,
            listOf("টিভি অন", "crt on") to SfxCueType.CRT_POWER_ON,
            listOf("লেজার", "laser") to SfxCueType.LASER_SCAN_SWEEP,
            listOf("হলোগ্রাম", "hologram") to SfxCueType.HOLOGRAM_FLICKER,
            listOf("স্পার্ক", "বিদ্যুৎ", "spark", "electric") to SfxCueType.ELECTRIC_SPARK,
            listOf("প্লাজমা", "জ্যাপ", "plasma", "zap") to SfxCueType.PLASMA_ZAP,
            listOf("ইএমপি", "emp") to SfxCueType.EMP_PULSE,
            listOf("সিগন্যাল", "signal drop") to SfxCueType.SIGNAL_DROP,
            listOf("বাইনারি", "binary") to SfxCueType.BINARY_BEEP,
            listOf("মডেম", "modem") to SfxCueType.MODEM_CHIRP_SHORT,
            listOf("রাডার", "সোনার", "radar") to SfxCueType.RADAR_PING,
            listOf("সার্ভো", "রোবট", "servo", "robot") to SfxCueType.SERVO_WHIR,
            listOf("হাইড্রোলিক", "হিস", "hydraulic") to SfxCueType.HYDRAULIC_HISS,
            listOf("ডায়াল", "dial") to SfxCueType.DIAL_TONE_BLIP,
            listOf("ম্যাট্রিক্স", "ডিকোড", "matrix") to SfxCueType.MATRIX_DECODE,
            listOf("আর্মার", "ঢাল", "armor", "shield hit") to SfxCueType.ARMOR_IMPACT,
            listOf("তলোয়ার", "তলোয়ার", "sword", "clash") to SfxCueType.SWORD_CLASH,
            listOf("ঘুষি", "punch") to SfxCueType.PUNCH_THUD,
            listOf("লেভেল আপ", "বিজয়", "বিজয়", "level up", "victory") to SfxCueType.LEVEL_UP_CHIME,
            listOf("পাওয়ার আপ", "power up") to SfxCueType.POWER_UP_SWEEP,
            listOf("পাওয়ার ডাউন", "লোকসান", "power down") to SfxCueType.POWER_DOWN_DROP,
            listOf("লুট", "loot") to SfxCueType.LOOT_DROP_SPARKLE,
            listOf("রিচার্জ", "recharge") to SfxCueType.SHIELD_RECHARGE,
            listOf("ক্রিটিক্যাল", "critical") to SfxCueType.CRITICAL_HIT,
            listOf("হেডশট", "headshot") to SfxCueType.HEADSHOT_DING,
            listOf("মেনু স্ক্রল", "scroll") to SfxCueType.MENU_SCROLL_TICK,
            listOf("এরর", "ভুল", "বাজ", "error", "buzzer", "wrong") to SfxCueType.ERROR_BUZZER,
            listOf("সাইরেন", "সতর্ক", "পুলিশ", "siren", "warning") to SfxCueType.WARNING_SIREN,
            listOf("কাউন্টডাউন", "countdown") to SfxCueType.COUNTDOWN_BEEP,
            listOf("গো", "স্টার্ট", "go start") to SfxCueType.GO_START_CHIME,
            listOf("রিলোড", "reload") to SfxCueType.RELOAD_CLICK,
            listOf("বিস্ফোরণ", "বোমা", "explosion", "blast") to SfxCueType.EXPLOSION_PUNCH,
            listOf("রেডিও", "radio", "squelch") to SfxCueType.RADIO_SQUELCH,
            listOf("ব্রাম", "রহস্য", "সাসপেন্স", "braam", "suspense", "dramatic") to SfxCueType.CINEMATIC_BRAAM_SHORT,
            listOf("টাইপিং বার্স্ট", "মেকানিক্যাল টাইপ", "typing burst", "mech key") to SfxCueType.TYPING_BURST_MECH,
            listOf("কার্সর ক্লিক", "cursor click", "click pop") to SfxCueType.CURSOR_CLICK_POP,
            listOf("কয়েন কাউন্টার", "কয়েন কাউন্টার", "টাকা গোনা", "counter roll") to SfxCueType.COIN_COUNTER_ROLL,
            listOf("চেকমার্ক", "টিক স্পার্কেল", "checkmark", "verified ding") to SfxCueType.CHECKMARK_SPARKLE,
            listOf("হ্যাজার্ড পালস", "বিপদ পালস", "hazard pulse") to SfxCueType.HAZARD_PULSE_WARN,
            listOf("স্টপওয়াচ", "স্টপওয়াচ", "stopwatch", "fast tick") to SfxCueType.STOPWATCH_TICK_FAST,
            listOf("ডসিয়ার স্ট্যাম্প", "কেস স্ট্যাম্প", "dossier stamp") to SfxCueType.DOSSIER_STAMP_HIT,
            listOf("ফলো চাইম", "ফলো বাটন", "follow chime") to SfxCueType.FOLLOW_BUTTON_CHIME,
            listOf("গ্লাস কার্ড সুশ", "glass swoosh", "glass card") to SfxCueType.GLASS_CARD_SWOOSH,
            listOf("ইনবক্স পিং", "ইমেইল পিং", "inbox ping", "inbox pop") to SfxCueType.INBOX_POP_PING,
            listOf("হুশ", "সুইশ", "whoosh", "swoosh") to SfxCueType.FAST_AIR_WHOOSH
        )
        for ((keys, cue) in aliasMap) {
            if (keys.any { h.contains(it) }) return cue
        }
        return null
    }

    /** Exact video-matched SFX pairing for each Nebula Prisma 2027 scene. */
    fun selectForPrismaScene(sceneKey: String, previousCue: SfxCueType? = null): SfxCueType {
        val pool = when (sceneKey) {
            "form_fill_live" -> listOf(SfxCueType.TYPING_BURST_MECH, SfxCueType.CURSOR_CLICK_POP)
            "search_command_live" -> listOf(SfxCueType.TYPING_BURST_MECH, SfxCueType.ENTER_KEY_THUMP)
            "app_store_install" -> listOf(SfxCueType.CHECKMARK_SPARKLE, SfxCueType.APP_OPEN_POP)
            "chat_prompt_builder" -> listOf(SfxCueType.INBOX_POP_PING, SfxCueType.TYPING_BURST_MECH)
            "website_mockup_live" -> listOf(SfxCueType.GLASS_CARD_SWOOSH, SfxCueType.CHECKMARK_SPARKLE)
            "step_number_showcase" -> listOf(SfxCueType.GLASS_CARD_SWOOSH, SfxCueType.CURSOR_CLICK_POP)
            "curve_milestone_coins" -> listOf(SfxCueType.COIN_COUNTER_ROLL, SfxCueType.CASH_REGISTER_DING)
            "calendar_month_cards" -> listOf(SfxCueType.CHECKMARK_SPARKLE, SfxCueType.GLASS_CARD_SWOOSH)
            "security_dossier_scan" -> listOf(SfxCueType.HAZARD_PULSE_WARN, SfxCueType.DOSSIER_STAMP_HIT)
            "stopwatch_hook_timer" -> listOf(SfxCueType.STOPWATCH_TICK_FAST, SfxCueType.COUNTDOWN_BEEP)
            "checklist_formula_cards" -> listOf(SfxCueType.CHECKMARK_SPARKLE, SfxCueType.UI_TAP_CLEAN)
            "comparison_race_bars" -> listOf(SfxCueType.COIN_COUNTER_ROLL, SfxCueType.GLASS_CARD_SWOOSH)
            "network_hub_cards" -> listOf(SfxCueType.INBOX_POP_PING, SfxCueType.GLASS_CARD_SWOOSH)
            "crowd_filter_spotlight" -> listOf(SfxCueType.GLASS_CARD_SWOOSH, SfxCueType.HAZARD_PULSE_WARN)
            "pinned_storyboard_fan" -> listOf(SfxCueType.DOSSIER_STAMP_HIT, SfxCueType.PAPER_FLICK)
            "follow_cta_cursor" -> listOf(SfxCueType.FOLLOW_BUTTON_CHIME, SfxCueType.CURSOR_CLICK_POP)
            else -> listOf(SfxCueType.GLASS_CARD_SWOOSH, SfxCueType.CURSOR_CLICK_POP)
        }
        return SfxCatalog.pickNonRepeating(pool, previousCue, isIslamicContext = false)
    }

    /**
     * Full-context Scene SFX Auto-Matcher prioritizing:
     * 1. Strict Islamic Guard
     * 2. Explicit `[সাউন্ড: ...]` tag
     * 3. Strong semantic keywords (promo/tech/money/action/twist/mood)
     * 4. Character Pose & Expression accents
     * 5. Scene Backdrop pairing
     * 6. Anti-repeat rotation across all 100 short 0.5s/1.0s studio SFX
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
            matchExplicitSfx(explicitHint)?.takeIf { it.isIslamicSafe }?.let { return it }
            val pool = when {
                listOf("কোরআন", "কুরআন", "হাদিস", "বই", "quran", "hadith").any { combined.contains(it) } ->
                    listOf(SfxCueType.PAPER_FLICK, SfxCueType.GLASS_CHIME, SfxCueType.SOFT_SILK_SWISH)
                else -> SfxCatalog.ISLAMIC_POOL
            }
            return SfxCatalog.pickNonRepeating(pool, previousCue, isIslamicContext = true)
        }

        // 2. Explicit [সাউন্ড: ...] hint
        matchExplicitSfx(explicitHint)?.let { exp ->
            if (exp != previousCue || explicitHint.isNotBlank()) return exp
        }

        val candidates = mutableListOf<SfxCueType>()

        // 3. Pose action accents (mapped to crisp modern cues!)
        when (pose) {
            CharacterPose.SLAPPING -> candidates.addAll(listOf(SfxCueType.CRISP_CLAP, SfxCueType.SOFT_THUD))
            CharacterPose.PUNCHING -> candidates.addAll(listOf(SfxCueType.PUNCH_THUD, SfxCueType.CRITICAL_HIT))
            CharacterPose.PUSHING -> candidates.addAll(listOf(SfxCueType.SOFT_THUD, SfxCueType.VELOCITY_WHOOSH))
            CharacterPose.CHASING_STICK -> candidates.addAll(listOf(SfxCueType.WHIP_PAN_SWOOSH, SfxCueType.DOUBLE_SWISH))
            CharacterPose.FALLEN_DOWN -> candidates.addAll(listOf(SfxCueType.SOFT_THUD, SfxCueType.POWER_DOWN_DROP))
            CharacterPose.RUNNING -> candidates.addAll(listOf(SfxCueType.DOUBLE_SWISH, SfxCueType.VELOCITY_WHOOSH))
            CharacterPose.WALKING -> candidates.addAll(listOf(SfxCueType.SOFT_SILK_SWISH, SfxCueType.MENU_SCROLL_TICK))
            CharacterPose.STORMING_OFF -> candidates.addAll(listOf(SfxCueType.CINEMATIC_SLAM, SfxCueType.WHIP_PAN_SWOOSH))
            CharacterPose.DRINKING_TEA, CharacterPose.EATING_RICE -> candidates.addAll(listOf(SfxCueType.GLASS_CLINK, SfxCueType.UI_TAP_CLEAN))
            CharacterPose.PHONE_CALL -> candidates.addAll(listOf(SfxCueType.DIAL_TONE_BLIP, SfxCueType.NOTIFICATION_PING))
            CharacterPose.READING -> candidates.addAll(listOf(SfxCueType.PAPER_FLICK, SfxCueType.SOFT_TICK))
            CharacterPose.PRAYING -> candidates.addAll(listOf(SfxCueType.GLASS_CHIME, SfxCueType.LIGHT_LEAK_SWEEP))
            CharacterPose.COUNTING_MONEY -> candidates.addAll(listOf(SfxCueType.CASH_REGISTER_DING, SfxCueType.COIN_FLIP_PING))
            CharacterPose.STANDING_ANGRY -> candidates.addAll(listOf(SfxCueType.DRAMATIC_HIT_SHORT, SfxCueType.SUB_BASS_DROP))
            else -> {}
        }

        // 4. Semantic keyword match
        val kwCue = selectSfx(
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
        val genericTransitions = setOf(
            SfxCueType.FAST_AIR_WHOOSH, SfxCueType.SNAPPY_WIPE, SfxCueType.BUBBLE_POP,
            SfxCueType.SOFT_SILK_SWISH, SfxCueType.ZOOM_IN_SWEEP, SfxCueType.SOFT_THUD,
            SfxCueType.PAPER_FLICK, SfxCueType.SNAP_TRANSITION, SfxCueType.SHIMMER_WHOOSH,
            SfxCueType.UI_TAP_CLEAN, SfxCueType.DOUBLE_SWISH, SfxCueType.ZOOM_OUT_SWEEP
        )
        if (kwCue !in genericTransitions) {
            candidates.add(0, kwCue)
        }

        // 5. Expression accents
        when (expression) {
            CharacterExpression.SAD_CRYING, CharacterExpression.WIPING_TEARS,
            CharacterExpression.SILENT_SUFFERING, CharacterExpression.BUSINESS_LOSS_DESPAIR ->
                candidates.addAll(listOf(SfxCueType.POWER_DOWN_DROP, SfxCueType.TAPE_STOP))
            CharacterExpression.ANGRY_WARNING ->
                candidates.addAll(listOf(SfxCueType.DRAMATIC_HIT_SHORT, SfxCueType.ALERT_DOUBLE_BEEP))
            CharacterExpression.SHOCKED ->
                candidates.addAll(listOf(SfxCueType.SUB_BASS_DROP, SfxCueType.CINEMATIC_BRAAM_SHORT))
            CharacterExpression.HAPPY, CharacterExpression.BUSINESS_VICTORY_TRIUMPH ->
                candidates.addAll(listOf(SfxCueType.LEVEL_UP_CHIME, SfxCueType.SUCCESS_CHIME, SfxCueType.SPARKLE_DING))
            CharacterExpression.BUSINESS_COMEBACK_IDEA ->
                candidates.addAll(listOf(SfxCueType.SPARKLE_DING, SfxCueType.POWER_UP_SWEEP))
            CharacterExpression.SPEECH_RALLY ->
                candidates.addAll(listOf(SfxCueType.CLEAN_LOGO_BOOM, SfxCueType.PUNCHY_KICK_HIT))
            CharacterExpression.WHISPERING_PLOT ->
                candidates.addAll(listOf(SfxCueType.REVERSE_WHOOSH, SfxCueType.EMP_PULSE))
            CharacterExpression.DUA_PRAYER ->
                candidates.addAll(listOf(SfxCueType.GLASS_CHIME, SfxCueType.LIGHT_LEAK_SWEEP))
            CharacterExpression.THINKING_CONFUSED ->
                candidates.addAll(listOf(SfxCueType.SOFT_TICK, SfxCueType.HOVER_BLIP))
            else -> {}
        }

        // 6. Backdrop transition signature
        candidates.addAll(backdropDefaultSfx(backdrop))

        if (ruleDefault != null) candidates.add(ruleDefault)

        return SfxCatalog.pickNonRepeating(candidates.distinct(), previousCue, isIslamicContext = false)
    }

    private fun backdropDefaultSfx(backdrop: SceneBackdrop): List<SfxCueType> = when (backdrop) {
        SceneBackdrop.BANGLA_VILLAGE, SceneBackdrop.LUSH_VILLAGE, SceneBackdrop.GOLDEN_PADDY_FIELD,
        SceneBackdrop.FLOWER_GARDEN ->
            listOf(SfxCueType.SOFT_SILK_SWISH, SfxCueType.LIGHT_LEAK_SWEEP, SfxCueType.GLASS_CHIME)
        SceneBackdrop.STREET_BAZAAR, SceneBackdrop.FISH_VEG_MARKET ->
            listOf(SfxCueType.SNAPPY_WIPE, SfxCueType.COIN_FLIP_PING, SfxCueType.DOUBLE_SWISH)
        SceneBackdrop.MARKET_SHOP, SceneBackdrop.SHOPPING_MALL, SceneBackdrop.BANK_MFS_SHOP ->
            listOf(SfxCueType.CASH_REGISTER_DING, SfxCueType.COIN_COLLECT, SfxCueType.NOTIFICATION_PING)
        SceneBackdrop.TEA_STALL ->
            listOf(SfxCueType.GLASS_CLINK, SfxCueType.SNAP_TRANSITION, SfxCueType.UI_TAP_CLEAN)
        SceneBackdrop.BANGLA_RIVER, SceneBackdrop.RIVER_SAILBOAT, SceneBackdrop.POND_GHAT,
        SceneBackdrop.SEA_BEACH, SceneBackdrop.MISTY_HILLS_WATERFALL ->
            listOf(SfxCueType.SUB_WHOOSH, SfxCueType.SOFT_SILK_SWISH, SfxCueType.SHIMMER_WHOOSH)
        SceneBackdrop.LAUNCH_TERMINAL, SceneBackdrop.HIGHWAY_BRIDGE, SceneBackdrop.CITY_SKYLINE ->
            listOf(SfxCueType.VELOCITY_WHOOSH, SfxCueType.BASS_GLIDE, SfxCueType.FAST_AIR_WHOOSH)
        SceneBackdrop.MONSOON_RAIN, SceneBackdrop.STARRY_NIGHT_FIREFLIES, SceneBackdrop.SUNSET_HORIZON ->
            listOf(SfxCueType.LIGHT_LEAK_SWEEP, SfxCueType.SUB_WHOOSH, SfxCueType.SHIMMER_WHOOSH)
        SceneBackdrop.POLITICAL_RALLY, SceneBackdrop.ELECTION_POLLING_CENTER, SceneBackdrop.STADIUM ->
            listOf(SfxCueType.CLEAN_LOGO_BOOM, SfxCueType.GO_START_CHIME, SfxCueType.PUNCHY_KICK_HIT)
        SceneBackdrop.COURTROOM, SceneBackdrop.UNION_PARISHAD ->
            listOf(SfxCueType.STAMP_SLAM, SfxCueType.PAPER_FLICK, SfxCueType.WOODBLOCK_KNOCK)
        SceneBackdrop.POLICE_STATION, SceneBackdrop.JAIL_PRISON ->
            listOf(SfxCueType.RADIO_SQUELCH, SfxCueType.WARNING_SIREN, SfxCueType.CINEMATIC_SLAM)
        SceneBackdrop.HOSPITAL_WARD ->
            listOf(SfxCueType.ALERT_DOUBLE_BEEP, SfxCueType.RADAR_PING, SfxCueType.UI_TAP_CLEAN)
        SceneBackdrop.SCHOOL_COLLEGE, SceneBackdrop.MODERN_OFFICE ->
            listOf(SfxCueType.KEYBOARD_TAP, SfxCueType.ENTER_KEY_THUMP, SfxCueType.MOUSE_CLICK_CRISP)
        SceneBackdrop.MADRASA_CLASS, SceneBackdrop.MOSQUE_GROUNDS ->
            listOf(SfxCueType.PAPER_FLICK, SfxCueType.GLASS_CHIME, SfxCueType.LIGHT_LEAK_SWEEP)
        SceneBackdrop.TEMPLE_CHURCH ->
            listOf(SfxCueType.GLASS_CHIME, SfxCueType.SHIMMER_WHOOSH)
        SceneBackdrop.RAILWAY_STATION, SceneBackdrop.INSIDE_BUS_TRAIN ->
            listOf(SfxCueType.BASS_GLIDE, SfxCueType.DOUBLE_SWISH, SfxCueType.HYDRAULIC_HISS)
        SceneBackdrop.AIRPORT ->
            listOf(SfxCueType.NOTIFICATION_PING, SfxCueType.VELOCITY_WHOOSH, SfxCueType.SHIMMER_WHOOSH)
        SceneBackdrop.FACTORY_GARMENTS ->
            listOf(SfxCueType.SERVO_WHIR, SfxCueType.DATA_TICK_BURST, SfxCueType.SOFT_TICK)
        SceneBackdrop.TV_NEWS_STUDIO ->
            listOf(SfxCueType.DRAMATIC_HIT_SHORT, SfxCueType.CLEAN_LOGO_BOOM, SfxCueType.CAMERA_SHUTTER)
        SceneBackdrop.VILLAGE_FAIR_MELA, SceneBackdrop.WEDDING_HALL ->
            listOf(SfxCueType.SPARKLE_DING, SfxCueType.CRISP_CLAP, SfxCueType.LEVEL_UP_CHIME)
        SceneBackdrop.ROYAL_PALACE ->
            listOf(SfxCueType.CINEMATIC_BRAAM_SHORT, SfxCueType.SPARKLE_DING, SfxCueType.GLASS_CHIME)
        SceneBackdrop.DATA_ANALYTICS_ROOM, SceneBackdrop.FINANCE_STOCK_EXCHANGE ->
            listOf(SfxCueType.DATA_TICK_BURST, SfxCueType.RADAR_PING, SfxCueType.UI_TAP_CLEAN)
        SceneBackdrop.MODERN_LIBRARY ->
            listOf(SfxCueType.PAPER_FLICK, SfxCueType.SOFT_SILK_SWISH, SfxCueType.GLASS_CHIME)
        SceneBackdrop.SCIENCE_LAB ->
            listOf(SfxCueType.RADAR_PING, SfxCueType.SHIMMER_WHOOSH, SfxCueType.GLASS_CLINK)
        SceneBackdrop.PODCAST_STUDIO ->
            listOf(SfxCueType.SNAP_TRANSITION, SfxCueType.SUB_WHOOSH, SfxCueType.SOFT_TICK)
        SceneBackdrop.ECOMMERCE_HUB ->
            listOf(SfxCueType.CASH_REGISTER_DING, SfxCueType.SNAPPY_WIPE, SfxCueType.NOTIFICATION_PING)
        SceneBackdrop.STADIUM_NIGHT ->
            listOf(SfxCueType.CLEAN_LOGO_BOOM, SfxCueType.PUNCHY_KICK_HIT, SfxCueType.GO_START_CHIME)
        SceneBackdrop.SOLAR_ENERGY ->
            listOf(SfxCueType.SHIMMER_WHOOSH, SfxCueType.LIGHT_LEAK_SWEEP, SfxCueType.GLASS_CHIME)
        SceneBackdrop.CASHFLOW_EMERALD_STUDIO, SceneBackdrop.STARTUP_PITCH_STAGE ->
            listOf(SfxCueType.CLEAN_LOGO_BOOM, SfxCueType.SPARKLE_DING, SfxCueType.SNAP_TRANSITION)
        SceneBackdrop.AI_AUTOMATION_LAB, SceneBackdrop.SEO_WAR_ROOM, SceneBackdrop.SAAS_REMOTE_TEAM ->
            listOf(SfxCueType.DATA_TICK_BURST, SfxCueType.RADAR_PING, SfxCueType.CYBER_GLITCH_TEAR)
        SceneBackdrop.MARKETING_AD_AGENCY, SceneBackdrop.PROFIT_LOSS_ACCOUNTING ->
            listOf(SfxCueType.CASH_REGISTER_DING, SfxCueType.DATA_TICK_BURST, SfxCueType.UI_TAP_CLEAN)
        SceneBackdrop.DROPSHIPPING_HUB, SceneBackdrop.MICRO_BUSINESS_CART, SceneBackdrop.POD_PRINT_WORKSHOP ->
            listOf(SfxCueType.CASH_REGISTER_DING, SfxCueType.SNAPPY_WIPE, SfxCueType.NOTIFICATION_PING)
        SceneBackdrop.FREELANCING_HOME_STUDIO, SceneBackdrop.YOUTUBE_CREATOR_DESK ->
            listOf(SfxCueType.SNAP_TRANSITION, SfxCueType.NOTIFICATION_PING, SfxCueType.SOFT_TICK)
        SceneBackdrop.STUDIO_DARK ->
            listOf(SfxCueType.SUB_WHOOSH, SfxCueType.ZOOM_IN_SWEEP, SfxCueType.CYBER_GLITCH_TEAR)
        else ->
            listOf(SfxCueType.FAST_AIR_WHOOSH, SfxCueType.SNAPPY_WIPE, SfxCueType.BUBBLE_POP)
    }

    /**
     * Optional subtle secondary micro-accent (e.g. crisp chime/tap/tick) mid-scene
     * on slides >= 3.2s so long slides stay crisp & engaging without clutter.
     */
    fun selectSecondarySfx(slide: MotionSlide, primaryCue: SfxCueType): SfxCueType? {
        if (slide.durationMs < 3200L) return null
        val combined = "${slide.text} ${slide.actionWork} ${slide.settingDetails}".lowercase()
        val isIslamic = isIslamicText(combined)
        val pool = if (isIslamic) {
            listOf(SfxCueType.SOFT_SILK_SWISH, SfxCueType.GLASS_CHIME, SfxCueType.PAPER_FLICK)
        } else {
            listOf(
                SfxCueType.UI_TAP_CLEAN,
                SfxCueType.SOFT_TICK,
                SfxCueType.HOVER_BLIP,
                SfxCueType.BUBBLE_POP,
                SfxCueType.SNAP_TRANSITION,
                SfxCueType.SPARKLE_DING
            )
        }
        return pool.firstOrNull { it != primaryCue }
    }

    /**
     * Auto BGM is handled cleanly by BgmAutoMatcher (11 looping studio music beds).
     */
    fun detectBgmMood(lower: String): SfxCueType? = null
}
