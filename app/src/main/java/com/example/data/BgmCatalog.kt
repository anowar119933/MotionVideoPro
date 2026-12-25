package com.example.data

/**
 * 100% Offline Musical Background Music (BGM) Mood Catalog.
 * Automatically matched per slide from Gemini script tags, scene backdrop,
 * character role, acting expression, and spoken dialogue context.
 */
enum class BgmMood(
    val key: String,
    val label: String,
    val labelBn: String,
    val emoji: String,
    val isIslamicSafe: Boolean = false
) {
    NONE("none", "No Music", "মিউজিক বন্ধ", "🔇", isIslamicSafe = true),
    EMOTIONAL_PIANO("emotional_piano", "Emotional Piano", "আবেগী পিয়ানো", "🎹", isIslamicSafe = false),
    SAD_STRINGS("sad_strings", "Sad Flute & Strings", "করুণ বাঁশি ও স্ট্রিং", "🎻", isIslamicSafe = false),
    SUSPENSE_THRILLER("suspense_thriller", "Suspense Thriller", "রহস্য ও থ্রিলার", "🕵️", isIslamicSafe = false),
    HORROR_DARK("horror_dark", "Horror Dark", "ভৌতিক ও অন্ধকার", "👻", isIslamicSafe = false),
    BUSINESS_INSPIRE("business_inspire", "Business Inspire", "ব্যবসায়িক অনুপ্রেরণা", "📈", isIslamicSafe = false),
    HAPPY_WARM("happy_warm", "Happy & Victory", "আনন্দ ও বিজয়", "🎉", isIslamicSafe = false),
    COMEDY_LIGHT("comedy_light", "Comedy Light", "হালকা কমেডি", "😄", isIslamicSafe = false),
    VILLAGE_FLUTE("village_flute", "Village Flute", "গ্রামীণ বাঁশি ও প্রকৃতি", "🌾", isIslamicSafe = false),
    DRAMATIC_ACTION("dramatic_action", "Dramatic Action", "নাটকীয় ও অ্যাকশন", "⚡", isIslamicSafe = false),
    NEWS_TECH("news_tech", "News & Info", "নিউজ ও তথ্য গাইড", "📰", isIslamicSafe = false),
    DEVOTIONAL_CALM("devotional_calm", "Devotional Calm", "দোয়া ও শান্ত হাম", "🕌", isIslamicSafe = true);

    companion object {
        fun fromKey(raw: String): BgmMood {
            val k = raw.trim().lowercase().replace("-", "_").replace(" ", "_")
            if (k.isBlank()) return NONE
            return entries.firstOrNull {
                it.key == k || it.name.equals(k, ignoreCase = true)
            } ?: when {
                k.contains("sad") || k.contains("করুণ") || k.contains("কান্না") || k.contains("দুঃখ") || k.contains("flute_piano") -> SAD_STRINGS
                k.contains("emotion") || k.contains("আবেগ") || k.contains("পরিবার") || k.contains("মা") || k.contains("বাবা") || k.contains("piano") -> EMOTIONAL_PIANO
                k.contains("horror") || k.contains("ভৌতিক") || k.contains("ভয়") || k.contains("ভয়") || k.contains("scary") -> HORROR_DARK
                k.contains("suspense") || k.contains("রহস্য") || k.contains("থ্রিলার") || k.contains("টেনশন") || k.contains("mystery") -> SUSPENSE_THRILLER
                k.contains("action") || k.contains("অ্যাকশন") || k.contains("নাটক") || k.contains("সংঘাত") || k.contains("প্রতিবাদ") || k.contains("chase") -> DRAMATIC_ACTION
                k.contains("comedy") || k.contains("কমেডি") || k.contains("মজার") || k.contains("হাস্য") || k.contains("funny") -> COMEDY_LIGHT
                k.contains("happy") || k.contains("আনন্দ") || k.contains("বিজয়") || k.contains("বিজয়") || k.contains("victory") || k.contains("সফল") -> HAPPY_WARM
                k.contains("business") || k.contains("ব্যবসা") || k.contains("অনুপ্রেরণা") || k.contains("inspire") || k.contains("startup") || k.contains("growth") -> BUSINESS_INSPIRE
                k.contains("village") || k.contains("গ্রাম") || k.contains("প্রকৃতি") || k.contains("বাঁশি") || k.contains("river") -> VILLAGE_FLUTE
                k.contains("news") || k.contains("নিউজ") || k.contains("তথ্য") || k.contains("টেক") || k.contains("tech") || k.contains("info") || k.contains("গাইড") -> NEWS_TECH
                k.contains("islam") || k.contains("দোয়া") || k.contains("দোয়া") || k.contains("মসজিদ") || k.contains("নামাজ") || k.contains("শান্ত") || k.contains("devotion") || k.contains("nasheed") -> DEVOTIONAL_CALM
                k.contains("none") || k.contains("বন্ধ") || k.contains("নিঃশব্দ") || k.contains("silent") || k.contains("off") -> NONE
                else -> NONE
            }
        }
    }
}

object BgmAutoMatcher {

    /**
     * Automatically selects the best matching musical BGM mood for a slide.
     * Priority: explicit [মিউজিক: ...] tag -> strict Islamic guard -> expression/mood ->
     * scene backdrop -> dialogue/action keywords -> balanced default.
     */
    fun detectMood(
        explicitHint: String = "",
        text: String = "",
        moodHint: String = "",
        actionWork: String = "",
        backdrop: SceneBackdrop = SceneBackdrop.MODERN_OFFICE,
        expression: CharacterExpression = CharacterExpression.EXPLAINING,
        roleId: String = "",
        existingBgmCueKey: String = ""
    ): BgmMood {
        // 1. Honor explicit user / Gemini music tag first
        val explicitLower = explicitHint.trim().lowercase()
        if (explicitLower.isNotBlank()) {
            val fromExplicit = BgmMood.fromKey(explicitLower)
            if (fromExplicit != BgmMood.NONE ||
                listOf("none", "বন্ধ", "নিঃশব্দ", "silent", "off").any { explicitLower.contains(it) }
            ) {
                return fromExplicit
            }
        }

        // Map legacy BGM_* keys stored in bgmCueKey
        if (existingBgmCueKey.isNotBlank()) {
            when (existingBgmCueKey) {
                "BGM_SAD_FLUTE_PIANO" -> return BgmMood.SAD_STRINGS
                "BGM_SUSPENSE_THRILLER" -> return BgmMood.SUSPENSE_THRILLER
                "BGM_HORROR_SCARY" -> return BgmMood.HORROR_DARK
                "BGM_FUNNY_COMEDY" -> return BgmMood.COMEDY_LIGHT
                "BGM_ACTION_CHASE" -> return BgmMood.DRAMATIC_ACTION
            }
        }

        val scan = "$moodHint $actionWork $text $roleId".lowercase()

        // 2. Strict Islamic Guard — peaceful devotional tone only!
        if (SemanticSfxMatcher.isIslamicText(scan) ||
            expression == CharacterExpression.DUA_PRAYER ||
            backdrop == SceneBackdrop.MOSQUE_GROUNDS ||
            backdrop == SceneBackdrop.MADRASA_CLASS
        ) {
            return BgmMood.DEVOTIONAL_CALM
        }

        // 3. Strong horror / suspense / crime keywords
        if (listOf("ভৌতিক", "ভূত", "জিন", "বাঁশবাগান", "কবরস্থান", "horror", "ghost", "haunted", "scary").any { scan.contains(it) }) {
            return BgmMood.HORROR_DARK
        }
        if (listOf("অন্ধকার গলি", "রহস্য", "অচেনা", "কালো ব্রিফকেস", "ষড়যন্ত্র", "ষড়যন্ত্র", "কানাকানি", "ফিসফিস", "প্রতারক", "স্ক্যাম", "হ্যাক", "ওটিপি", "suspense", "mystery", "scam", "fraud", "hack", "whisper", "briefcase", "alley").any { scan.contains(it) }) {
            return BgmMood.SUSPENSE_THRILLER
        }

        // 4. Sad / grief / crying / loss
        if (expression in setOf(
                CharacterExpression.SAD_CRYING,
                CharacterExpression.WIPING_TEARS,
                CharacterExpression.SILENT_SUFFERING,
                CharacterExpression.BUSINESS_LOSS_DESPAIR
            ) || listOf("কান্না", "কাঁদ", "অশ্রু", "করুণ", "অসুস্থ", "হাসপাতাল", "আইসিইউ", "লোকসান", "দেউলিয়া", "দেউলিয়া", "হতাশ", "কষ্ট", "দুঃখ", "বেদনা", "বিচ্ছেদ", "অনুতাপ", "crying", "tears", "hospital", "icu", "loss", "sad", "bankrupt", "regret").any { scan.contains(it) } ||
            backdrop == SceneBackdrop.HOSPITAL_WARD
        ) {
            return BgmMood.SAD_STRINGS
        }

        // 5. Dramatic conflict / fight / political rally
        if (expression in setOf(CharacterExpression.ANGRY_WARNING, CharacterExpression.SPEECH_RALLY) ||
            listOf("চড়", "চড়", "থাপ্পড়", "ঘুষি", "ধাক্কা", "লাঠি", "ধাওয়া", "ধাওয়া", "মারামারি", "সংঘাত", "প্রতিবাদ", "আন্দোলন", "মিছিল", "সমাবেশ", "জনসভা", "নির্বাচন", "মামলা", "থানা", "পুলিশ", "গ্রেপ্তার", "fight", "slap", "punch", "rally", "protest", "police", "court", "arrest").any { scan.contains(it) } ||
            backdrop in setOf(SceneBackdrop.POLITICAL_RALLY, SceneBackdrop.COURTROOM, SceneBackdrop.POLICE_STATION, SceneBackdrop.JAIL_PRISON)
        ) {
            return BgmMood.DRAMATIC_ACTION
        }

        // 6. Comedy / light funny moments
        if (listOf("কমেডি", "মজার", "হাসির", "জোকস", "ঠাট্টা", "টিটকারি", "comedy", "funny", "joke", "hilarious").any { scan.contains(it) }) {
            return BgmMood.COMEDY_LIGHT
        }

        // 7. Business comeback / startup / growth / success
        if (expression == CharacterExpression.BUSINESS_VICTORY_TRIUMPH ||
            (expression == CharacterExpression.HAPPY && listOf("বিজয়", "বিজয়", "জয়", "জয়", "সফলতা", "উদযাপন", "বিয়ে", "বিয়ে", "ঈদ", "পুরস্কার", "অভিনন্দন", "victory", "celebrate", "congrats", "trophy").any { scan.contains(it) }) ||
            backdrop in setOf(SceneBackdrop.WEDDING_HALL, SceneBackdrop.VILLAGE_FAIR_MELA)
        ) {
            return BgmMood.HAPPY_WARM
        }
        if (expression == CharacterExpression.BUSINESS_COMEBACK_IDEA ||
            listOf("ব্যবসা", "উদ্যোক্তা", "স্টার্টআপ", "শোরুম", "ঘুরে দাঁড়", "ঘুরে দাঁড়", "কামব্যাক", "নতুন আইডিয়া", "নতুন আইডিয়া", "লাভ", "প্রবৃদ্ধি", "ইনকাম", "ডেলিভারি", "মার্কেটিং", "সাফল্য", "business", "startup", "entrepreneur", "comeback", "growth", "profit", "success", "income").any { scan.contains(it) }
        ) {
            return BgmMood.BUSINESS_INSPIRE
        }

        // 8. Warm family / comforting / emotional storytelling
        if (expression == CharacterExpression.COMFORTING_CARE ||
            listOf("বাবা", "মা", "পরিবার", "সান্ত্বনা", "আদর", "ভালোবাসা", "স্মৃতি", "বউমা", "শাশুড়ি", "শাশুড়ি", "ভাই", "বোন", "প্রবাসী", "family", "mother", "father", "love", "care", "memory").any { scan.contains(it) }
        ) {
            return BgmMood.EMOTIONAL_PIANO
        }

        // 9. Rural / village / nature / river scenes
        if (backdrop in setOf(
                SceneBackdrop.BANGLA_VILLAGE,
                SceneBackdrop.LUSH_VILLAGE,
                SceneBackdrop.GOLDEN_PADDY_FIELD,
                SceneBackdrop.BANGLA_RIVER,
                SceneBackdrop.RIVER_SAILBOAT,
                SceneBackdrop.MISTY_HILLS_WATERFALL,
                SceneBackdrop.SUNSET_HORIZON,
                SceneBackdrop.POND_GHAT,
                SceneBackdrop.FLOWER_GARDEN,
                SceneBackdrop.SEA_BEACH,
                SceneBackdrop.MONSOON_RAIN
            ) || listOf("গ্রাম", "ধান", "নদী", "হাওর", "পাহাড়", "পাহাড়", "সকাল", "ভোর", "প্রকৃতি", "বাগান", "চা বাগান", "village", "nature", "river", "morning", "paddy").any { scan.contains(it) }
        ) {
            return BgmMood.VILLAGE_FLUTE
        }

        // 10. Info / Tech / News / Guide / Default
        return when {
            expression == CharacterExpression.HAPPY -> BgmMood.HAPPY_WARM
            backdrop in setOf(
                SceneBackdrop.TV_NEWS_STUDIO, SceneBackdrop.MODERN_OFFICE, SceneBackdrop.CITY_SKYLINE,
                SceneBackdrop.HIGHWAY_BRIDGE, SceneBackdrop.BANK_MFS_SHOP, SceneBackdrop.DATA_ANALYTICS_ROOM,
                SceneBackdrop.FINANCE_STOCK_EXCHANGE, SceneBackdrop.SCIENCE_LAB, SceneBackdrop.PODCAST_STUDIO,
                SceneBackdrop.ECOMMERCE_HUB, SceneBackdrop.AI_AUTOMATION_LAB, SceneBackdrop.SEO_WAR_ROOM,
                SceneBackdrop.SAAS_REMOTE_TEAM, SceneBackdrop.YOUTUBE_CREATOR_DESK
            ) -> BgmMood.NEWS_TECH
            backdrop in setOf(SceneBackdrop.STADIUM_NIGHT) -> BgmMood.DRAMATIC_ACTION
            backdrop in setOf(
                SceneBackdrop.MODERN_LIBRARY, SceneBackdrop.SOLAR_ENERGY,
                SceneBackdrop.CASHFLOW_EMERALD_STUDIO, SceneBackdrop.STARTUP_PITCH_STAGE,
                SceneBackdrop.MARKETING_AD_AGENCY, SceneBackdrop.DROPSHIPPING_HUB,
                SceneBackdrop.FREELANCING_HOME_STUDIO, SceneBackdrop.POD_PRINT_WORKSHOP,
                SceneBackdrop.MICRO_BUSINESS_CART, SceneBackdrop.PROFIT_LOSS_ACCOUNTING
            ) -> BgmMood.BUSINESS_INSPIRE
            listOf("২০২৭", "২০২৬", "টিপস", "গাইড", "নিয়ম", "নিয়ম", "ধাপ", "তথ্য", "অনলাইন", "ডিজিটাল", "অ্যাপ", "guide", "tips", "news", "tech", "info").any { scan.contains(it) } -> BgmMood.NEWS_TECH
            else -> BgmMood.EMOTIONAL_PIANO
        }
    }

    /**
     * Resolves a slide's effective BGM mood (using saved bgmMoodKey or auto-detecting on the fly).
     */
    fun resolveForSlide(slide: MotionSlide): BgmMood {
        if (slide.bgmMoodKey.isNotBlank()) {
            return BgmMood.fromKey(slide.bgmMoodKey)
        }
        return detectMood(
            text = slide.text,
            moodHint = "",
            actionWork = slide.actionWork,
            backdrop = slide.backdrop,
            expression = slide.characterExpression,
            roleId = "${slide.characterRoleId} ${slide.speakerLabel}",
            existingBgmCueKey = slide.bgmCueKey
        )
    }
}
