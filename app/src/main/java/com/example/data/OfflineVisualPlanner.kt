package com.example.data

import com.example.graphics.FullBodyCharacterRig

/**
 * 100% offline whole-sentence visual planner for MotionVideoPro.
 *
 * Scores every script line across 3 semantic dimensions instead of picking the
 * first matched keyword:
 *   1. Place (জায়গা)   -> weight 4
 *   2. Person (ব্যক্তি) -> weight 3
 *   3. Action (কাজ)    -> weight 2
 *
 * Guarantees:
 * - "তারা" (they) NEVER triggers starry night unless paired with night/sky context.
 * - "মাঠ" NEVER triggers stadium unless paired with explicit stadium/gallery terms.
 * - "বাসা/বাড়ি/ঘর" maps strictly to Home scenes, NEVER office.
 * - Lines with NO new location carry forward the previous slide's scene.
 * - Unmatched lines receive NO unrelated icons, brand logos, or cards.
 * - Video text stays 100% verbatim from the user's script.
 * - Slides marked `isUserLocked == true` are NEVER auto-overwritten.
 */
object OfflineVisualPlanner {

    enum class SceneIntent(val labelBn: String) {
        NONE("আগের দৃশ্য/সাধারণ"),
        HOME_KITCHEN("বাসা • রান্নাঘর"),
        HOME_GENERAL("বাসা / ঘর"),
        MARKET("বাজার"),
        SHOP("দোকান"),
        VILLAGE_FIELD("গ্রামের মাঠ"),
        ROAD("রাস্তা"),
        SCHOOL("স্কুল / কলেজ"),
        OFFICE("অফিস"),
        STADIUM("স্টেডিয়াম"),
        STARRY_NIGHT("রাতের আকাশ")
    }

    data class PreviousSceneContext(
        val backdrop: SceneBackdrop? = null,
        val placeType: PlaceType? = null,
        val motionStyle: String = "",
        val settingDetails: String = "",
        val intent: SceneIntent = SceneIntent.NONE
    )

    data class ScoredPlan(
        val intent: SceneIntent,
        val totalScore: Int,
        val backdrop: SceneBackdrop,
        val placeType: PlaceType,
        val motionStyle: String,
        val primaryRoleId: String,
        val secondaryRoleId: String,
        val tertiaryRoleId: String,
        val castMode: CastMode,
        val pose: CharacterPose,
        val expression: CharacterExpression,
        val actionWork: String,
        val settingDetails: String,
        val matchReasonBn: String,
        val carriedForward: Boolean,
        val hasDirectLocationMatch: Boolean,
        val hasDirectRuleOrIconMatch: Boolean
    )

    // Strict starry-night keywords — bare "তারা" (they/pronoun) is intentionally EXCLUDED!
    private val STARRY_NIGHT_PHRASES = listOf(
        "রাতের তারা", "আকাশের তারা", "আকাশে তারা", "তারার মেলা", "তারা ভরা", "তারা ঝলমল",
        "চাঁদ ও তারা", "চাঁদ-তারা", "নক্ষত্র", "জোনাকি", "তারকাখচিত", "রাতের আকাশ",
        "starry night", "night sky", "stars in the sky", "firefly", "fireflies", "constellation"
    )

    // Strict stadium keywords — bare "মাঠ" is intentionally EXCLUDED!
    private val STADIUM_PHRASES = listOf(
        "স্টেডিয়াম", "স্টেডিয়ামে", "স্টেডিয়াম", "স্টেডিয়ামে", "গ্যালারি", "গ্যালারিতে",
        "ক্রিকেট স্টেডিয়াম", "ফুটবল স্টেডিয়াম", "ফ্লাডলাইট", "আন্তর্জাতিক ম্যাচ",
        "stadium", "gallery crowd", "floodlight", "cricket stadium", "football stadium"
    )

    private val HOME_GENERAL_WORDS = listOf(
        "বাসা", "বাসায়", "বাসায়", "বাসার", "বাসাতে",
        "বাড়ি", "বাড়ি", "বাড়িতে", "বাড়িতে", "বাড়ির", "বাড়ির",
        "ঘর", "ঘরে", "ঘরের", "রুম", "রুমে", "ফ্ল্যাট", "হোম", "আঙিনা", "উঠান",
        "house", "home", "apartment", "flat", "at home"
    )

    private val KITCHEN_WORDS = listOf(
        "রান্নাঘর", "রান্নাঘরে", "কিচেন", "রান্না করছে", "রান্না", "তরকারি", "চুলা", "কড়াই", "কড়াই",
        "kitchen", "cooking", "cook", "stove"
    )

    private val MARKET_WORDS = listOf(
        "বাজার", "বাজারে", "বাজারের", "কাঁচাবাজার", "কাঁচা বাজার", "হাট", "হাটে",
        "সবজি বাজার", "মাছ বাজার", "মাছের বাজার", "বাজার সদাই",
        "market", "bazaar", "kacha bazar", "haat"
    )

    private val SHOP_WORDS = listOf(
        "দোকান", "দোকানে", "দোকানের", "মুদি", "মুদিখানা", "শোরুম", "ফার্মেসি", "বেকারি", "টং দোকান",
        "কনফেকশনারি", "স্টোর", "ক্যাশ কাউন্টার",
        "shop", "store", "grocery", "showroom", "pharmacy", "bakery"
    )

    private val SHOP_PERSON_WORDS = listOf(
        "দোকানদার", "দোকানি", "মুদি দোকানি", "বিক্রেতা", "সেলসম্যান", "ক্যাশিয়ার",
        "shopkeeper", "vendor", "seller", "salesman"
    )

    private val VILLAGE_FIELD_WORDS = listOf(
        "গ্রামের মাঠ", "খেলার মাঠ", "মাঠ", "মাঠে", "মাঠের", "খোলা মাঠ", "সবুজ মাঠ", "পুকুরপাড়",
        "playground", "village field", "open field", "play field"
    )

    private val ROAD_WORDS = listOf(
        "রাস্তা", "রাস্তায়", "রাস্তায়", "রাস্তার", "সড়ক", "সড়ক", "গলি", "গলিতে",
        "পথ", "পথে", "হাইওয়ে", "হাইওয়ে", "ফ্লাইওভার", "ব্রিজ",
        "road", "street", "highway", "lane", "bridge"
    )

    private val SCHOOL_WORDS = listOf(
        "স্কুল", "স্কুলে", "কলেজ", "কলেজে", "মাদ্রাসা", "মাদরাসা", "বিশ্ববিদ্যালয়", "বিশ্ববিদ্যালয়",
        "ক্লাস", "ক্লাসরুম", "পরীক্ষা", "পাঠশালা", "শিক্ষাপ্রতিষ্ঠান",
        "school", "college", "madrasa", "university", "classroom"
    )

    private val OFFICE_WORDS = listOf(
        "অফিস", "অফিসে", "অফিসের", "কর্পোরেট", "মিটিং", "বোর্ডরুম", "ডেস্ক", "বস",
        "কর্মক্ষেত্র", "কোম্পানি", "চাকরি", "স্টার্টআপ",
        "office", "corporate", "meeting room", "boardroom", "company", "workplace"
    )

    private val PLURAL_GROUP_WORDS = listOf(
        "তারা", "তাদের", "সবাই", "সকলে", "অনেকে", "আমরা", "আমাদের", "তোমরা", "আপনারা",
        "ছেলেরা", "মেয়েরা", "মেয়েরা", "বন্ধুরা", "ছাত্ররা", "শিশুরা", "বাচ্চারা",
        "ক্রেতারা", "মানুষজন", "লোকজন", "জনতা", "গ্রামবাসী", "দল", "একসাথে", "মিলে",
        "দুজন", "তিনজন", "চারজন", "everyone", "they", "them", "boys", "girls", "friends", "students", "people"
    )

    private val COOKING_ACTION_WORDS = listOf(
        "রান্না করছে", "রান্না", "রাঁধছে", "তরকারি", "ভাত রান্না", "খুন্তি", "চুলায়", "চুলায়",
        "cooking", "cook", "frying", "boiling"
    )

    private val COUNTING_MONEY_WORDS = listOf(
        "টাকা গুনছে", "টাকা গোন", "টাকা গুনে", "টাকা গুণছে", "গুনছে", "গুনছেন", "হিসাব করছে",
        "ক্যাশ গুনছে", "খুচরা টাকা", "counting money", "count money", "counting cash"
    )

    private val PLAYING_ACTION_WORDS = listOf(
        "খেলছে", "খেলা করছে", "খেলতে", "খেলাধুলা", "ফুটবল খেল", "ক্রিকেট খেল", "দৌড়াচ্ছে", "দৌড়াচ্ছে",
        "playing", "play", "football", "cricket"
    )

    private val GOING_WALKING_WORDS = listOf(
        "গেল", "গিয়েছে", "গিয়েছে", "যাচ্ছে", "হাঁটছে", "হেঁটে", "বের হলো", "চলে গেল", "এসেছে",
        "went", "going", "walking", "walk"
    )

    private val READING_WORDS = listOf(
        "পড়ছে", "পড়ছে", "পড়াশোনা", "পড়াশোনা", "বই পড়", "লিখছে", "ক্লাস করছে",
        "reading", "studying", "writing"
    )

    private val SELLING_WORDS = listOf(
        "বিক্রি", "বেচছে", "কেনাবেচা", "ক্রেতাকে", "মাল দিচ্ছে", "দাম বলছে", "সদাই",
        "selling", "sell", "serving customer"
    )

    private val WORKING_OFFICE_WORDS = listOf(
        "ল্যাপটপে", "কম্পিউটারে", "টাইপ করছে", "মিটিং করছে", "কাজ করছে", "ফাইল দেখছে", "প্রেজেন্টেশন",
        "typing", "laptop", "meeting", "presentation"
    )

    private val NAMED_SINGLE_MARKERS = listOf(
        "একজন", "একা", "একাই", "নাম ", "সাহেব", "আপা", "খালা", "মামা", "ফুফু",
        "রহিম", "করিম", "সালমা", "হাসান", "কামাল", "জামাল", "ফাতেমা", "আয়েশা", "রাজু", "মিতু", "সুমন"
    )

    private fun containsSmart(lowerText: String, kw: String): Boolean {
        if (kw.isBlank()) return false
        val kwLower = kw.lowercase()
        // For short Bengali tokens like "মা" or "তারা" or "ঘর", enforce boundary checks strictly!
        return BengaliKeywordMatcher.containsSmartWord(lowerText, kwLower)
    }

    private fun countHits(lowerText: String, words: List<String>): Int {
        var score = 0
        for (w in words) {
            if (containsSmart(lowerText, w)) {
                score += if (w.contains(" ")) 2 else 1
            }
        }
        return score
    }

    /**
     * Checks explicitly whether a sentence has real starry-night context (NOT bare pronoun "তারা").
     */
    fun hasRealStarryNightContext(text: String): Boolean {
        val lower = text.lowercase()
        if (STARRY_NIGHT_PHRASES.any { containsSmart(lower, it) }) return true
        // Bare "তারা" only counts if paired with explicit sky/night cue in the SAME sentence
        val hasBareStar = containsSmart(lower, "তারা")
        val hasSkyNightCue = listOf("আকাশ", "আকাশে", "রাত", "রাতে", "চাঁদ", "ঝলমল", "মিটমিট", "নক্ষত্র").any {
            containsSmart(lower, it)
        }
        return hasBareStar && hasSkyNightCue && !containsSmart(lower, "বাজার") && !containsSmart(lower, "মাঠ") && !containsSmart(lower, "বাসা")
    }

    /**
     * Checks explicitly whether a sentence asks for a formal Stadium (NOT bare village field "মাঠ").
     */
    fun hasRealStadiumContext(text: String): Boolean {
        val lower = text.lowercase()
        return STADIUM_PHRASES.any { containsSmart(lower, it) }
    }

    /**
     * Scores a full sentence across Place (×4), Person (×3), and Action (×2).
     * Carries forward `previous` scene when no new location is mentioned.
     */
    fun planSentence(
        text: String,
        existingMotionStyle: String = "",
        previous: PreviousSceneContext = PreviousSceneContext()
    ): ScoredPlan {
        val clean = text.trim()
        val lower = clean.lowercase()

        // Explicit tags already resolved (home:, shop:, action:, style:) stay respected
        val hasExplicitRoomStyle = HomeScenesCatalog.isHomeSceneStyle(existingMotionStyle)
        val hasExplicitShopStyle = ShopScenesCatalog.isShopSceneStyle(existingMotionStyle)
        val hasExplicitActionStyle = ActionSceneCatalog.isActionSceneStyle(existingMotionStyle)

        // Dimension 1: Place hits
        val kitchenPlace = countHits(lower, KITCHEN_WORDS)
        val homePlace = countHits(lower, HOME_GENERAL_WORDS)
        val marketPlace = countHits(lower, MARKET_WORDS)
        val shopPlace = countHits(lower, SHOP_WORDS)
        val fieldPlace = if (hasRealStadiumContext(clean)) 0 else countHits(lower, VILLAGE_FIELD_WORDS)
        val stadiumPlace = if (hasRealStadiumContext(clean)) 2 else 0
        val roadPlace = countHits(lower, ROAD_WORDS)
        val schoolPlace = countHits(lower, SCHOOL_WORDS)
        val officePlace = countHits(lower, OFFICE_WORDS)
        val nightPlace = if (hasRealStarryNightContext(clean)) 2 else 0

        // Dimension 2: Person / Role hits
        val hasMother = listOf("মা", "মায়ের", "মায়ের", "আম্মু", "আম্মা", "mother", "mom").any { containsSmart(lower, it) }
        val hasFather = listOf("বাবা", "আব্বু", "আব্বা", "পিতা", "father", "dad").any { containsSmart(lower, it) }
        val hasBoysPlural = listOf("ছেলেরা", "ছেলেগুলো", "বাচ্চারা", "শিশুরা", "boys", "kids", "children").any { containsSmart(lower, it) }
        val hasGirlsPlural = listOf("মেয়েরা", "মেয়েরা", "মেয়েগুলো", "girls").any { containsSmart(lower, it) }
        val hasShopkeeper = SHOP_PERSON_WORDS.any { containsSmart(lower, it) }
        val hasTeacherOrStudent = listOf("শিক্ষক", "স্যার", "ম্যাডাম", "ছাত্র", "ছাত্রী", "ছাত্ররা", "শিক্ষার্থী", "teacher", "student", "students").any { containsSmart(lower, it) }
        val hasOfficePerson = listOf("অফিসার", "ম্যানেজার", "বস", "কর্মচারী", "সহকর্মী", "manager", "officer", "boss", "employee").any { containsSmart(lower, it) }
        val hasPluralPronoun = PLURAL_GROUP_WORDS.any { containsSmart(lower, it) }
        val hasSingleNamedCue = !hasPluralPronoun && NAMED_SINGLE_MARKERS.any { containsSmart(lower, it.trim()) }

        // Dimension 3: Action hits
        val actCooking = countHits(lower, COOKING_ACTION_WORDS)
        val actCountingMoney = countHits(lower, COUNTING_MONEY_WORDS)
        val actPlaying = countHits(lower, PLAYING_ACTION_WORDS)
        val actWalking = countHits(lower, GOING_WALKING_WORDS)
        val actReading = countHits(lower, READING_WORDS)
        val actSelling = countHits(lower, SELLING_WORDS)
        val actOfficeWork = countHits(lower, WORKING_OFFICE_WORDS)

        // Weighted scoring per SceneIntent: place * 4 + person * 3 + action * 2
        val scores = linkedMapOf<SceneIntent, Int>(
            SceneIntent.HOME_KITCHEN to (
                (if (kitchenPlace > 0) kitchenPlace * 4 else 0) +
                    (if (homePlace > 0 && actCooking > 0) homePlace * 3 else 0) +
                    (if (hasMother && actCooking > 0) 3 else 0) +
                    (actCooking * 2)
                ),
            SceneIntent.HOME_GENERAL to (
                homePlace * 4 +
                    (if ((hasMother || hasFather) && marketPlace == 0 && shopPlace == 0 && officePlace == 0 && roadPlace == 0) 3 else 0)
                ),
            SceneIntent.MARKET to (
                marketPlace * 4 +
                    (if (marketPlace > 0 && actWalking > 0) 2 else 0) +
                    (if (marketPlace > 0 && actSelling > 0) 2 else 0)
                ),
            SceneIntent.SHOP to (
                shopPlace * 4 +
                    (if (hasShopkeeper) 4 else 0) +
                    (if (actSelling > 0) 3 else 0) +
                    (if (hasShopkeeper && actCountingMoney > 0) 3 else 0)
                ),
            SceneIntent.VILLAGE_FIELD to (
                fieldPlace * 4 +
                    (if (hasBoysPlural && actPlaying > 0) 3 else 0) +
                    (if (fieldPlace > 0 && actPlaying > 0) 3 else if (actPlaying > 0 && stadiumPlace == 0) 2 else 0)
                ),
            SceneIntent.STADIUM to (
                stadiumPlace * 4 +
                    (if (stadiumPlace > 0 && actPlaying > 0) 2 else 0)
                ),
            SceneIntent.ROAD to (
                roadPlace * 4 +
                    (if (roadPlace > 0 && actWalking > 0) 2 else 0)
                ),
            SceneIntent.SCHOOL to (
                schoolPlace * 4 +
                    (if (hasTeacherOrStudent) 3 else 0) +
                    (if (actReading > 0 && homePlace == 0) 2 else 0)
                ),
            SceneIntent.OFFICE to (
                officePlace * 4 +
                    (if (hasOfficePerson && shopPlace == 0 && !hasShopkeeper) 3 else 0) +
                    (if (actOfficeWork > 0 && homePlace == 0) 2 else 0)
                ),
            SceneIntent.STARRY_NIGHT to (nightPlace * 4)
        )

        val bestEntry = scores.maxByOrNull { it.value }
        val winningIntent = if (bestEntry != null && bestEntry.value >= 3) bestEntry.key else SceneIntent.NONE
        val winningScore = bestEntry?.value ?: 0

        // Detect character pose & expression cleanly from the whole sentence
        val pose = when {
            actCooking > 0 -> CharacterPose.COOKING
            actCountingMoney > 0 -> CharacterPose.COUNTING_MONEY
            actPlaying > 0 -> CharacterPose.RUNNING
            actReading > 0 -> CharacterPose.READING
            actSelling > 0 -> CharacterPose.SELLING_SHOP
            actOfficeWork > 0 -> CharacterPose.LAPTOP_USE
            actWalking > 0 -> CharacterPose.WALKING
            else -> CharacterActionDetector.detectPose(text = clean, hint = "", fallback = CharacterPose.STANDING)
        }

        val expression = when {
            actPlaying > 0 -> CharacterExpression.HAPPY
            actCountingMoney > 0 || actSelling > 0 || actCooking > 0 || actOfficeWork > 0 -> CharacterExpression.WORKING_ACTION
            listOf("কান্না", "দুঃখ", "কষ্ট", "হতাশ", "sad", "cry").any { containsSmart(lower, it) } -> CharacterExpression.SAD_CRYING
            listOf("রাগ", "সাবধান", "সতর্ক", "angry", "warn").any { containsSmart(lower, it) } -> CharacterExpression.ANGRY_WARNING
            listOf("খুশি", "আনন্দ", "সফল", "হাসি", "happy", "win").any { containsSmart(lower, it) } -> CharacterExpression.HAPPY
            listOf("ভাব", "চিন্তা", "কেন", "কীভাবে", "?", "think").any { containsSmart(lower, it) } -> CharacterExpression.THINKING_CONFUSED
            else -> CharacterExpression.EXPLAINING
        }

        val actionLabel = when (pose) {
            CharacterPose.COOKING -> "রান্না করা"
            CharacterPose.COUNTING_MONEY -> "টাকা গোনা"
            CharacterPose.RUNNING -> if (actPlaying > 0) "মাঠে খেলাধুলা" else "দৌড়ানো"
            CharacterPose.WALKING -> if (marketPlace > 0) "বাজারে যাওয়া" else "হেঁটে যাওয়া"
            CharacterPose.SELLING_SHOP -> "দোকানে বিক্রি"
            CharacterPose.READING -> "পড়াশোনা"
            CharacterPose.LAPTOP_USE -> "ল্যাপটপ/অফিসের কাজ"
            else -> KeywordMatcher.inferActionWork(pose, expression, MovingPropType.NONE, clean)
        }

        // Resolve cast roles cleanly (single person vs plural group: main LEFT, others RIGHT)
        val rawMatchedRoles = FullBodyCharacterRig.matchAllRolesFromText(lower).map { it.id }.distinct()
        val preferredMainRole = when {
            hasShopkeeper -> "shopkeeper"
            hasMother -> "mother"
            hasFather -> "father"
            hasBoysPlural -> "teen_boy"
            hasGirlsPlural -> "young_sister"
            winningIntent == SceneIntent.SCHOOL && containsSmart(lower, "শিক্ষক") -> "teacher"
            winningIntent == SceneIntent.SCHOOL -> "student"
            winningIntent == SceneIntent.MARKET && !hasShopkeeper -> {
                rawMatchedRoles.firstOrNull { it != "shopkeeper" } ?: "youth"
            }
            rawMatchedRoles.isNotEmpty() -> rawMatchedRoles.first()
            hasPluralPronoun -> "youth"
            else -> "youth"
        }

        val isPlural = hasPluralPronoun || hasBoysPlural || hasGirlsPlural
        val explicitCount = CastDirector.extractRequestedCount(clean, "")
        val detectedCrowdType = CastDirector.detectCrowdType(clean, "")
        val (castMode, secondaryRole, tertiaryRole) = when {
            explicitCount != null && explicitCount >= 4 -> {
                val crowdPool = CastDirector.buildExactCastList(
                    primaryRoleId = preferredMainRole,
                    matchedRoleIds = rawMatchedRoles,
                    targetCount = explicitCount,
                    crowdType = detectedCrowdType,
                    scriptGender = ScriptGenderGuard.detectGender(clean),
                    text = clean
                )
                Triple(CastMode.CROWD_RALLY, crowdPool.getOrElse(1) { "youth" }, crowdPool.getOrElse(2) { "customer" })
            }
            detectedCrowdType in listOf("protest", "gate_confrontation", "adda", "laughing_group", "salish", "procession", "meeting", "polling", "rally") -> {
                val crowdPool = CastDirector.buildExactCastList(
                    primaryRoleId = preferredMainRole,
                    matchedRoleIds = rawMatchedRoles,
                    targetCount = 4,
                    crowdType = detectedCrowdType,
                    scriptGender = ScriptGenderGuard.detectGender(clean),
                    text = clean
                )
                Triple(CastMode.CROWD_RALLY, crowdPool.getOrElse(1) { "youth" }, crowdPool.getOrElse(2) { "customer" })
            }
            isPlural && !hasSingleNamedCue -> {
                val othersPool = buildList {
                    rawMatchedRoles.filter { it != preferredMainRole }.forEach { add(it) }
                    when {
                        hasBoysPlural -> listOf("youth", "student", "baby_child").forEach { if (it != preferredMainRole) add(it) }
                        hasGirlsPlural -> listOf("sister", "student").forEach { if (it != preferredMainRole) add(it) }
                        winningIntent == SceneIntent.MARKET -> listOf("customer", "youth").forEach { if (it != preferredMainRole) add(it) }
                        else -> listOf("youth", "customer").forEach { if (it != preferredMainRole) add(it) }
                    }
                }.distinct()
                Triple(CastMode.GROUP_3, othersPool.getOrElse(0) { "youth" }, othersPool.getOrElse(1) { "customer" })
            }
            rawMatchedRoles.size >= 4 -> Triple(CastMode.CROWD_RALLY, rawMatchedRoles[1], rawMatchedRoles[2])
            rawMatchedRoles.size == 3 -> Triple(CastMode.GROUP_3, rawMatchedRoles[1], rawMatchedRoles[2])
            rawMatchedRoles.size == 2 -> Triple(CastMode.DIALOGUE_2, rawMatchedRoles[1], "")
            else -> Triple(CastMode.SOLO, "", "")
        }

        // Resolve backdrop, placeType, and room/shop motionStyle — or carry forward previous scene!
        if (winningIntent == SceneIntent.NONE && !hasExplicitRoomStyle && !hasExplicitShopStyle && !hasExplicitActionStyle) {
            val carriedBackdrop = previous.backdrop ?: SceneBackdrop.WARM_CREAM
            val carriedPlace = previous.placeType ?: PlaceType.VILLAGE_HOME
            val carried = previous.backdrop != null
            val reason = if (carried) {
                "নতুন জায়গা নেই • আগের দৃশ্য রাখা হয়েছে (${previous.settingDetails.ifBlank { carriedBackdrop.label }})"
            } else {
                "সাধারণ স্লাইড • কোনো সম্পর্কহীন আইকন/লোগো নেই"
            }
            return ScoredPlan(
                intent = previous.intent,
                totalScore = 0,
                backdrop = carriedBackdrop,
                placeType = carriedPlace,
                motionStyle = previous.motionStyle,
                primaryRoleId = preferredMainRole,
                secondaryRoleId = secondaryRole,
                tertiaryRoleId = tertiaryRole,
                castMode = castMode,
                pose = pose,
                expression = expression,
                actionWork = actionLabel,
                settingDetails = previous.settingDetails,
                matchReasonBn = reason,
                carriedForward = carried,
                hasDirectLocationMatch = false,
                hasDirectRuleOrIconMatch = actCountingMoney > 0 || actCooking > 0 || actPlaying > 0
            )
        }

        val (backdrop, placeType, resolvedMotionStyle, detailLabel) = when (winningIntent) {
            SceneIntent.HOME_KITCHEN -> Quad(
                SceneBackdrop.BANGLA_VILLAGE,
                PlaceType.VILLAGE_HOME,
                HomeScenesCatalog.styleValueFor("HOME_KITCHEN_06", HomeActionTag.KITCHEN_ACTION.tag),
                "বাসার রান্নাঘর"
            )
            SceneIntent.HOME_GENERAL -> {
                val roomMatch = HomeScenesCatalog.detectStrictMatch(clean, "")
                val roomStyle = if (roomMatch != null) {
                    HomeScenesCatalog.styleValueFor(roomMatch.first.roomId, roomMatch.second.tag)
                } else {
                    HomeScenesCatalog.styleValueFor("HOME_DRAWING_02", HomeActionTag.SOFA_ACTION.tag)
                }
                val label = roomMatch?.first?.titleBn ?: "বাসা / ঘর"
                Quad(SceneBackdrop.BANGLA_VILLAGE, PlaceType.VILLAGE_HOME, roomStyle, label)
            }
            SceneIntent.MARKET -> Quad(
                SceneBackdrop.FISH_VEG_MARKET,
                PlaceType.STREET_BAZAAR,
                "",
                "বাজার / কাঁচাবাজার"
            )
            SceneIntent.SHOP -> {
                val strictShop = ShopScenesCatalog.detectStrictMatch(clean, "")
                val shopStyle = strictShop?.let { ShopScenesCatalog.styleValueFor(it.sceneId) } ?: existingMotionStyle
                Quad(
                    SceneBackdrop.MARKET_SHOP,
                    PlaceType.SHOP_FRONT,
                    shopStyle,
                    strictShop?.titleBn ?: "দোকান"
                )
            }
            SceneIntent.VILLAGE_FIELD -> Quad(
                SceneBackdrop.LUSH_VILLAGE,
                PlaceType.VILLAGE_HOME,
                "",
                "গ্রামের মাঠ / খেলার মাঠ"
            )
            SceneIntent.ROAD -> Quad(
                SceneBackdrop.HIGHWAY_BRIDGE,
                PlaceType.STREET_BAZAAR,
                "",
                "রাস্তা / সড়ক"
            )
            SceneIntent.SCHOOL -> Quad(
                SceneBackdrop.SCHOOL_COLLEGE,
                PlaceType.SCHOOL_CLASS,
                "",
                "স্কুল / কলেজ"
            )
            SceneIntent.OFFICE -> Quad(
                SceneBackdrop.MODERN_OFFICE,
                PlaceType.OFFICE_INTERIOR,
                "",
                "অফিস"
            )
            SceneIntent.STADIUM -> Quad(
                SceneBackdrop.STADIUM,
                PlaceType.PUBLIC_RALLY,
                "",
                "স্টেডিয়াম"
            )
            SceneIntent.STARRY_NIGHT -> Quad(
                SceneBackdrop.STARRY_NIGHT_FIREFLIES,
                PlaceType.VILLAGE_HOME,
                "",
                "রাতের তারাভরা আকাশ"
            )
            SceneIntent.NONE -> Quad(
                previous.backdrop ?: SceneBackdrop.WARM_CREAM,
                previous.placeType ?: PlaceType.VILLAGE_HOME,
                existingMotionStyle,
                previous.settingDetails
            )
        }

        val roleLabel = FullBodyCharacterRig.findById(preferredMainRole).displayLabel.substringBefore(" (")
        val reason = "জায়গা: $detailLabel • ব্যক্তি: $roleLabel${if (castMode == CastMode.GROUP_3) " (দল)" else ""} • কাজ: $actionLabel (স্কোর $winningScore)"

        return ScoredPlan(
            intent = winningIntent,
            totalScore = winningScore,
            backdrop = backdrop,
            placeType = placeType,
            motionStyle = if (hasExplicitRoomStyle || hasExplicitShopStyle || hasExplicitActionStyle) existingMotionStyle else resolvedMotionStyle,
            primaryRoleId = preferredMainRole,
            secondaryRoleId = secondaryRole,
            tertiaryRoleId = tertiaryRole,
            castMode = castMode,
            pose = pose,
            expression = expression,
            actionWork = actionLabel,
            settingDetails = detailLabel,
            matchReasonBn = reason,
            carriedForward = false,
            hasDirectLocationMatch = true,
            hasDirectRuleOrIconMatch = actCountingMoney > 0 || actCooking > 0 || actPlaying > 0 || actReading > 0
        )
    }

    /**
     * Re-runs whole-sentence offline visual planning on a list of slides while:
     * 1) NEVER overwriting any slide marked `isUserLocked == true`.
     * 2) Keeping `slide.text` 100% verbatim.
     * 3) Carrying forward scene context seamlessly even across locked slides!
     */
    fun replanSlidesPreservingLocks(slides: List<MotionSlide>): List<MotionSlide> {
        var prev = PreviousSceneContext()
        return slides.mapIndexed { idx, slide ->
            if (slide.isUserLocked) {
                prev = PreviousSceneContext(
                    backdrop = slide.backdrop,
                    placeType = slide.placeType,
                    motionStyle = slide.motionStyle,
                    settingDetails = slide.settingDetails,
                    intent = SceneIntent.NONE
                )
                return@mapIndexed slide.copy(index = idx)
            }
            val plan = planSentence(slide.text, slide.motionStyle, prev)
            val roleSpec = FullBodyCharacterRig.findById(plan.primaryRoleId)
            val explicitCount = CastDirector.extractRequestedCount(slide.text, slide.settingDetails)
            val detectedCrowdType = CastDirector.detectCrowdType(slide.text, slide.settingDetails)
            val effectiveCrowdType = detectedCrowdType.ifBlank { slide.crowdType }
            val effectiveCastMode = when {
                explicitCount != null && explicitCount >= 4 -> CastMode.CROWD_RALLY
                detectedCrowdType.isNotBlank() && detectedCrowdType !in listOf("bazaar") -> CastMode.CROWD_RALLY
                plan.castMode == CastMode.CROWD_RALLY -> CastMode.CROWD_RALLY
                else -> plan.castMode
            }
            val targetCount = explicitCount ?: when {
                effectiveCastMode == CastMode.CROWD_RALLY -> maxOf(4, slide.charactersList.size)
                effectiveCastMode == CastMode.GROUP_3 -> 3
                effectiveCastMode == CastMode.DIALOGUE_2 -> 2
                else -> 1
            }
            val rawMatched = FullBodyCharacterRig.matchAllRolesFromText(slide.text.lowercase()).map { it.id }
            val charactersList = if (effectiveCastMode == CastMode.CROWD_RALLY || targetCount >= 4) {
                CastDirector.buildExactCastList(
                    primaryRoleId = plan.primaryRoleId,
                    matchedRoleIds = (rawMatched + slide.charactersList).distinct(),
                    targetCount = targetCount,
                    crowdType = effectiveCrowdType,
                    scriptGender = ScriptGenderGuard.detectGender(slide.text),
                    text = slide.text
                )
            } else {
                listOfNotNull(
                    plan.primaryRoleId,
                    plan.secondaryRoleId.takeIf { it.isNotBlank() },
                    plan.tertiaryRoleId.takeIf { it.isNotBlank() }
                ).distinct()
            }
            val listeners = charactersList.drop(1)
            val positioning = when {
                effectiveCrowdType == "adda" || effectiveCrowdType == "salish" || effectiveCastMode == CastMode.CROWD_RALLY -> ScenePositioning.GROUP_CIRCLE
                plan.placeType == PlaceType.SHOP_FRONT || plan.placeType == PlaceType.STREET_BAZAAR || plan.placeType == PlaceType.TEA_STALL -> ScenePositioning.STANDING_FRONT_OF_SHOP
                plan.placeType == PlaceType.SCHOOL_CLASS || plan.placeType == PlaceType.OFFICIAL_VENUE || plan.placeType == PlaceType.COURTROOM -> ScenePositioning.SEATED_MEETING
                plan.placeType == PlaceType.VILLAGE_HOME -> if (effectiveCastMode == CastMode.GROUP_3) ScenePositioning.GROUP_CIRCLE else ScenePositioning.FACE_TO_FACE_DESK
                else -> ScenePositioning.FACE_TO_FACE_DESK
            }
            val updated = slide.copy(
                index = idx,
                backdrop = plan.backdrop,
                placeType = plan.placeType,
                locationKey = plan.placeType.key,
                motionStyle = plan.motionStyle,
                characterRoleId = plan.primaryRoleId,
                characterScene = roleSpec.fallbackScene,
                secondaryCharacterRoleId = charactersList.getOrNull(1).orEmpty(),
                tertiaryCharacterRoleId = charactersList.getOrNull(2).orEmpty(),
                castMode = effectiveCastMode,
                crowdType = effectiveCrowdType,
                isDialogue = effectiveCastMode != CastMode.SOLO,
                charactersList = charactersList,
                targetListenersList = listeners,
                targetListener = listeners.firstOrNull().orEmpty(),
                pose = if (effectiveCrowdType == "adda") CharacterPose.SITTING_GROUND else plan.pose,
                isWalking = plan.pose == CharacterPose.WALKING && effectiveCrowdType != "adda",
                characterExpression = plan.expression,
                actionWork = plan.actionWork,
                positioning = positioning,
                interactionMode = if (effectiveCastMode == CastMode.GROUP_3 || effectiveCastMode == CastMode.CROWD_RALLY) InteractionMode.ONE_TO_MANY else InteractionMode.ONE_ON_ONE,
                settingDetails = plan.settingDetails,
                visualMatchReason = plan.matchReasonBn,
                // Strip unrelated fallback icons/logos/cards when no genuine match exists
                badgeLabel = if (slide.badgeLabel.startsWith("টাকা ও বিকাশ") && !plan.textHasPaymentBrand(slide.text)) "" else slide.badgeLabel
            )
            prev = PreviousSceneContext(
                backdrop = updated.backdrop,
                placeType = updated.placeType,
                motionStyle = updated.motionStyle,
                settingDetails = updated.settingDetails,
                intent = plan.intent
            )
            updated
        }
    }

    private fun ScoredPlan.textHasPaymentBrand(text: String): Boolean {
        val lower = text.lowercase()
        return listOf("বিকাশ", "নগদ", "রকেট", "উপায়", "bkash", "nagad", "rocket", "upay", "visa", "mastercard", "paypal").any { lower.contains(it) }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
