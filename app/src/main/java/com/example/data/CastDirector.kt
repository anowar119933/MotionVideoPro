package com.example.data

import com.example.graphics.FullBodyCharacterRig

/**
 * 100% offline Script-to-Cast & Acting Director.
 *
 * Ensures every audio script line gets:
 * 1. Exact character roles mentioned in the script (never dropping 4th/5th/6th+ roles).
 * 2. Exact headcount (1, 2, 3, 4, 5, 6, ... 14+) matching Bengali/English numbers & plural cues.
 * 3. Exact crowd/group staging type ("protest", "gate_confrontation", "adda", "laughing_group",
 *    "salish", "procession", "meeting", "polling", "bazaar", "school", "mosque", "rally").
 * 4. Context-driven expressive acting flags (pointing accuse, outstretched mediator arms,
 *    proud introduction arm, laughing eyes + hand on chest, shocked sweat drop).
 */
object CastDirector {

    data class CastPlan(
        val castMode: CastMode,
        val targetCount: Int,
        val charactersList: List<String>,
        val crowdType: String,
        val hasExplicitCount: Boolean,
        val hasPluralOrCrowdCue: Boolean
    )

    private val BENGALI_TO_ASCII = mapOf(
        '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4',
        '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9'
    )

    private val PERSON_COUNT_REGEX = Regex(
        """(?<![\d০-৯])([0-9০-৯]{1,2})\s*(?:জন|মানুষ|লোক|জনতা|গ্রামবাসী|বন্ধু|ছেলে|মেয়ে|মেয়ে|ভাই|বোন|নারী|পুরুষ|ছাত্র|ছাত্রী|শিক্ষার্থী|কর্মী|সদস্য|people|person|persons|men|women|boys|girls|friends|villagers|members|workers)""",
        RegexOption.IGNORE_CASE
    )

    private val WORD_COUNTS: List<Pair<List<String>, Int>> = listOf(
        listOf("পনেরজন", "পনের জন", "পনেরোজন", "fifteen people") to 15,
        listOf("বারোজন", "বারো জন", "twelve people") to 12,
        listOf("দশজন", "দশ জন", "ten people") to 10,
        listOf("নয়জন", "নয়জন", "নয় জন", "নয় জন", "nine people") to 9,
        listOf("আটজন", "আট জন", "eight people") to 8,
        listOf("সাতজন", "সাত জন", "seven people") to 7,
        listOf("ছয়জন", "ছয়জন", "ছয় জন", "ছয় জন", "six people") to 6,
        listOf("পাঁচজন", "পাঁচ জন", "five people") to 5,
        listOf("চারজন", "চার জন", "four people", "four friends") to 4,
        listOf("তিনজন", "তিন জন", "three people", "trio") to 3,
        listOf("দুজন", "দুইজন", "দুই জন", "দু জন", "উভয়ে", "উভয়ে", "two people", "duo", "both of them") to 2,
        listOf("একজন", "এক জন", "একা", "একাই", "solo", "alone", "one person", "1 person") to 1
    )

    private val MONEY_OR_TIME_REJECT = listOf(
        "টাকা", "৳", "হাজার", "লাখ", "কোটি", "বছর", "মাস", "সপ্তাহ", "দিন", "ঘণ্টা", "ঘন্টা",
        "মিনিট", "কেজি", "লিটার", "মিটার", "শতাংশ", "%", "ডলার", "$"
    )

    private val GROUP_EVERYONE_CUES = listOf(
        "পরিবারের সবাই", "গ্রামের সবাই", "গ্রামের মানুষ", "এলাকার মানুষ", "সবাই মিলে",
        "সকলে মিলে", "সকল মানুষ", "পাড়ার লোক", "পাড়ার লোক", "প্রতিবেশীরা", "আত্মীয়রা", "আত্মীয়রা",
        "everyone", "whole family", "all villagers", "neighbors gathered"
    )

    private fun toAsciiDigits(raw: String): String = buildString(raw.length) {
        for (ch in raw) append(BENGALI_TO_ASCII[ch] ?: ch)
    }

    /**
     * Extracts an explicit headcount from script text or cast directive (1..15).
     * Carefully rejects money/time numbers like "১০ টাকা", "৫ বছর", "৩ দিন".
     */
    fun extractRequestedCount(text: String, castDirective: String = ""): Int? {
        val sources = listOf(castDirective, text).filter { it.isNotBlank() }
        for (src in sources) {
            val lower = src.lowercase()
            val match = PERSON_COUNT_REGEX.find(lower)
            if (match != null) {
                val tail = lower.substring(match.range.last + 1).take(10)
                if (MONEY_OR_TIME_REJECT.none { tail.startsWith(" $it") }) {
                    val value = toAsciiDigits(match.groupValues[1]).toIntOrNull()
                    if (value != null && value in 1..15) return value
                }
            }
            for ((phrases, count) in WORD_COUNTS) {
                if (phrases.any { BengaliKeywordMatcher.containsSmartWord(lower, it) }) {
                    return count
                }
            }
        }
        return null
    }

    /**
     * Detects rich crowd & group staging types matching real Bangladeshi story tropes.
     */
    fun detectCrowdType(text: String, castDirective: String = ""): String {
        val scan = "$castDirective $text".lowercase().trim()
        if (scan.isEmpty()) return ""
        return when {
            listOf(
                "বিক্ষোভ", "ঝাড়ু", "ঝাড়ু", "লাঠি হাতে", "লাঠিসোঁটা", "লাঠিসোটা", "ঘেরাও",
                "প্রতিবাদ", "ধাওয়া", "ধাওয়া", "ক্ষুব্ধ জনতা", "ক্ষিপ্ত জনতা", "তাড়া", "তাড়া",
                "protest", "mob", "angry crowd", "broom", "bamboo stick"
            ).any { BengaliKeywordMatcher.containsSmartWord(scan, it) } -> "protest"

            listOf(
                "গেটের সামনে", "বাড়ি থেকে বের", "বাড়ি থেকে বের", "বাসা থেকে বের", "তাড়িয়ে", "তাড়িয়ে",
                "সুটকেস", "ব্যাগ গুছিয়ে", "ব্যাগ গুছিয়ে", "বাড়িছাড়া", "বাড়িছাড়া", "দরজায়", "দরজায়",
                "kicked out", "thrown out", "suitcase", "house gate", "at the gate"
            ).any { BengaliKeywordMatcher.containsSmartWord(scan, it) } -> "gate_confrontation"

            listOf(
                "আড্ডা", "গল্প করছে", "খোশগল্প", "চা-আড্ডা", "চায়ের আড্ডা", "চায়ের আড্ডা",
                "বসে গল্প", "মাটিতে বসে", "ঘাসের উপর", "পাটিতে বসে", "উঠানে বসে",
                "adda", "gossip", "sitting on grass", "hanging out", "tea gossip"
            ).any { BengaliKeywordMatcher.containsSmartWord(scan, it) } -> "adda"

            listOf(
                "হাসাহাসি", "সবাই হাসছে", "হেসে উঠল", "হেসে উঠলো", "খিলখিল", "টিটকারি",
                "উপহাস", "ঠাট্টা", "মশকরা", "তামাশা", "বিদ্রূপ", "নিন্দুক",
                "laughing at", "everyone laughed", "mocking", "burst out laughing"
            ).any { BengaliKeywordMatcher.containsSmartWord(scan, it) } -> "laughing_group"

            listOf(
                "মিছিল", "ব্যানার", "ফেস্টুন", "হাত উঁচু", "প্রসেশন", "procession", "march"
            ).any { BengaliKeywordMatcher.containsSmartWord(scan, it) } -> "procession"

            listOf(
                "অফিসিয়াল মিটিং", "অফিসিয়াল মিটিং", "মিটিং", "বৈঠক", "আলোচনা সভা",
                "কনফারেন্স", "board meeting", "conference"
            ).any { BengaliKeywordMatcher.containsSmartWord(scan, it) } -> "meeting"

            listOf(
                "সালিশ", "বিচার সালিশ", "গ্রাম্য বিচার", "মাতব্বর", "পারিবারিক বৈঠক",
                "পারিবারিক সভা", "পঞ্চায়েত", "salish", "arbitration"
            ).any { BengaliKeywordMatcher.containsSmartWord(scan, it) } -> "salish"

            listOf(
                "জনসভা", "সমাবেশ", "র‍্যালি", "র‍্যলি", "জনতা", "স্লোগান", "ভিড়", "ভিড়",
                "অনেক মানুষ", "মানুষ জড়ো", "মানুষ জড়ো", "rally", "crowd", "gathering"
            ).any { BengaliKeywordMatcher.containsSmartWord(scan, it) } -> "rally"

            listOf(
                "ভোটকেন্দ্র", "ভোটারদের লাইন", "পোলিং", "ব্যালট", "polling", "voter queue"
            ).any { BengaliKeywordMatcher.containsSmartWord(scan, it) } -> "polling"

            listOf(
                "কাঁচাবাজার", "মাছের বাজার", "সবজি বাজার", "হাট-বাজার", "হাটে", "bazaar", "market crowd"
            ).any { BengaliKeywordMatcher.containsSmartWord(scan, it) } -> "bazaar"

            listOf(
                "স্কুল সমাবেশ", "ক্লাসরুম", "মাদ্রাসা ক্লাস", "classroom", "school assembly"
            ).any { BengaliKeywordMatcher.containsSmartWord(scan, it) } -> "school"

            listOf(
                "জুম্মা", "ঈদগাহ", "জামাত", "eidgah"
            ).any { BengaliKeywordMatcher.containsSmartWord(scan, it) } -> "mosque"

            else -> ""
        }
    }

    /**
     * Should this character point accusingly/emphatically toward the listener?
     */
    fun shouldPointAccuse(text: String, expression: CharacterExpression = CharacterExpression.EXPLAINING): Boolean {
        if (expression == CharacterExpression.ANGRY_WARNING || expression == CharacterExpression.SPEECH_RALLY) {
            return true
        }
        val lower = text.lowercase()
        return listOf(
            "আঙুল", "আঙ্গুল", "তুই", "তোর", "দোষ", "বের হ", "বেরিয়ে যা", "বেরিয়ে যা", "চলে যা",
            "তাড়িয়ে", "তাড়িয়ে", "বকা", "ধমক", "অপমান", "অভিযোগ", "মিথ্যা", "চোর", "প্রতারক",
            "দেখ তো", "ওই যে", "উনি", "সাবধান", "point", "blame", "accuse", "scold", "get out"
        ).any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
    }

    /**
     * Should a father/elder stretch both arms outward between two people/sons?
     */
    fun shouldStretchArmsMediator(text: String, actorCount: Int = 3): Boolean {
        if (actorCount < 3) return false
        val lower = text.lowercase()
        return listOf(
            "মাঝখানে", "দুই ছেলে", "দুই ভাই", "দুই পক্ষ", "দুইজনকেই", "দুজনকেই",
            "থামো", "থাম", "থামা", "শান্ত হ", "বিচার", "ভাগ করে", "জমি বেচে", "জমি বিক্রি",
            "উভয়", "উভয়", "mediator", "between", "stop fighting", "split"
        ).any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
    }

    /**
     * Should a villager/father extend one proud arm toward a suited son/businessman?
     */
    fun shouldIntroduceProudly(text: String): Boolean {
        val lower = text.lowercase()
        return listOf(
            "পরিচয়", "পরিচয়", "আমার ছেলে", "আমার সন্তান", "গর্ব", "চাকরি পেয়ে", "চাকরি পেয়ে",
            "বড় অফিসার", "বড় অফিসার", "বড় ব্যবসায়ী", "বড় ব্যবসায়ী", "শহরে কাজ", "সফল হয়েছে",
            "সফল হয়েছে", "introduce", "my son", "proud"
        ).any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
    }

    /**
     * Is this a laughing/mocking group scene (closed-arc happy eyes + hand on chest)?
     */
    fun isLaughingScene(text: String): Boolean {
        val lower = text.lowercase()
        return listOf(
            "হাসছে", "হাসাহাসি", "হেসে উঠল", "হেসে উঠলো", "খিলখিল", "টিটকারি", "উপহাস",
            "ঠাট্টা", "মজা কর", "তামাশা", "বিদ্রূপ", "laugh", "laughing", "mock", "mocking"
        ).any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
    }

    /**
     * Should startled/nervous listener show a crisp cartoon sweat drop?
     */
    fun isShockedCue(text: String): Boolean {
        val lower = text.lowercase()
        return listOf(
            "অবাক", "চমকে", "হতবাক", "স্তম্ভিত", "ভয়", "ভয়", "ঘাম", "শক", "সত্যি",
            "কী বলছ", "কি বলছ", "তাকিয়ে", "তাকিয়ে", "হঠাৎ", "shocked", "surprised", "scared", "sweat"
        ).any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
    }

    /**
     * Should the protagonist hold a suitcase (leaving/returning/expat/gate confrontation)?
     */
    fun hasSuitcaseCue(text: String): Boolean {
        val lower = text.lowercase()
        return listOf(
            "সুটকেস", "ব্যাগ গুছিয়ে", "ব্যাগ গুছিয়ে", "প্রবাস", "বিদেশ", "বাড়ি থেকে বের",
            "বাড়ি থেকে বের", "তাড়িয়ে", "তাড়িয়ে", "চলে যা", "রওনা", "suitcase", "luggage"
        ).any { BengaliKeywordMatcher.containsSmartWord(lower, it) }
    }

    /**
     * Builds a context-appropriate filler role pool when the script requests more
     * people than explicitly named roles (e.g., "৮ জন গ্রামবাসী", "৪ জন বন্ধু").
     */
    fun resolveContextualFillPool(crowdType: String, text: String = ""): List<String> {
        val lower = text.lowercase()
        return when (crowdType.lowercase()) {
            "protest" -> listOf(
                "middle_aged_man", "worker", "youth", "farmer", "sister",
                "mother", "shopkeeper", "student", "voter", "neighbor_gossip",
                "father", "political_worker"
            )
            "gate_confrontation" -> listOf(
                "village_elder", "young_son_struggling", "huzur_imam", "mother", "sister",
                "neighbor_gossip", "middle_aged_man", "grandmother", "youth", "father_retired"
            )
            "adda" -> listOf(
                "youth", "farmer", "critic_mocker", "neighbor_gossip", "brother_sister",
                "shopkeeper", "middle_aged_man", "worker"
            )
            "laughing_group" -> listOf(
                "village_elder", "youth", "neighbor_gossip", "critic_mocker", "brother_sister",
                "shopkeeper", "farmer", "middle_aged_man"
            )
            "salish" -> listOf(
                "arbitrator_salish", "father", "mother", "elder_son", "village_elder",
                "neighbor_gossip", "huzur_imam", "farmer", "sister", "middle_aged_man"
            )
            "procession" -> listOf(
                "student_youth_leader", "political_worker", "youth", "voter", "worker",
                "brother_sister", "farmer", "student", "shopkeeper", "middle_aged_man"
            )
            "meeting" -> listOf(
                "businessman", "govt_officer", "bank_officer_lender", "magistrate", "lawyer",
                "teacher", "female_teacher", "staff_worker", "tech_expert", "middle_aged_man"
            )
            "polling" -> listOf(
                "polling_officer", "voter", "mother", "grandfather", "youth",
                "sister", "farmer", "shopkeeper", "grandmother", "student"
            )
            "bazaar" -> listOf(
                "shopkeeper", "customer", "farmer", "mother", "sister",
                "worker", "peon", "youth", "voter", "father"
            )
            "school" -> listOf(
                "teacher", "student", "youth", "sister", "baby_child",
                "female_teacher", "middle_aged_man"
            )
            "mosque" -> listOf(
                "huzur_imam", "grandfather", "village_elder", "haji_pilgrim", "father",
                "youth", "student", "brother_sister", "middle_aged_man"
            )
            "rally" -> listOf(
                "politician", "voter", "political_worker", "farmer", "mother",
                "grandfather", "youth", "sister", "village_elder", "shopkeeper",
                "student", "worker"
            )
            else -> when {
                listOf("পরিবার", "বাড়ি", "বাড়ি", "বাসা", "বাবা", "মা", "ছেলে", "মেয়ে", "বউ", "ভাই", "বোন")
                    .any { BengaliKeywordMatcher.containsSmartWord(lower, it) } ->
                    listOf("father", "mother", "elder_son", "young_son_struggling", "sister", "grandfather", "grandmother", "caring_bouma", "neighbor_gossip")
                listOf("বন্ধু", "আড্ডা", "ছেলেরা", "তরুণ", "যুবক")
                    .any { BengaliKeywordMatcher.containsSmartWord(lower, it) } ->
                    listOf("youth", "brother_sister", "student", "neighbor_gossip", "critic_mocker", "social_worker")
                listOf("অফিস", "কোম্পানি", "বস", "চাকরি", "ব্যবসা")
                    .any { BengaliKeywordMatcher.containsSmartWord(lower, it) } ->
                    listOf("businessman", "govt_officer", "staff_worker", "customer", "bank_officer_lender", "tech_expert")
                else -> listOf(
                    "youth", "middle_aged_man", "farmer", "mother", "sister",
                    "shopkeeper", "village_elder", "student", "worker", "neighbor_gossip"
                )
            }
        }
    }

    /**
     * Resolves an exact-length ordered cast list:
     * primaryRoleId first -> every matched script role -> context-appropriate filler roles.
     */
    fun buildExactCastList(
        primaryRoleId: String,
        matchedRoleIds: List<String>,
        targetCount: Int,
        crowdType: String,
        scriptGender: ExplicitGender,
        text: String = ""
    ): List<String> {
        val clampedCount = targetCount.coerceIn(1, 14)
        val result = ArrayList<String>(clampedCount)
        val safePrimary = primaryRoleId.ifBlank { matchedRoleIds.firstOrNull() ?: "youth" }
        result.add(safePrimary)

        val genderFilteredMatches = when (scriptGender) {
            ExplicitGender.FEMALE_ONLY -> matchedRoleIds.filter { ScriptGenderGuard.isFemaleRoleId(it) }
            ExplicitGender.MALE_ONLY -> matchedRoleIds.filter { !ScriptGenderGuard.isFemaleRoleId(it) }
            else -> matchedRoleIds
        }
        for (id in genderFilteredMatches) {
            if (result.size >= clampedCount) break
            if (id.isNotBlank() && result.none { it.equals(id, ignoreCase = true) }) {
                result.add(id)
            }
        }

        if (result.size < clampedCount) {
            val fillPool = ScriptGenderGuard.filterRolePool(
                resolveContextualFillPool(crowdType, text),
                scriptGender
            )
            var idx = 0
            while (result.size < clampedCount && fillPool.isNotEmpty() && idx < fillPool.size * 3) {
                val candidate = fillPool[idx % fillPool.size]
                idx++
                if (idx <= fillPool.size && result.any { it.equals(candidate, ignoreCase = true) }) continue
                result.add(candidate)
            }
        }
        return result.take(clampedCount)
    }

    /**
     * Computes full cast plan for a single script line.
     */
    fun planCastForLine(
        text: String,
        speakerRoleId: String,
        matchedRoleIds: List<String>,
        castDirective: String = "",
        scriptGender: ExplicitGender = ScriptGenderGuard.detectGender(text),
        hasDialogueCue: Boolean = false,
        hasExplicitRoleplayPreset: Boolean = false,
        isDialogueLabeled: Boolean = false,
        speakerLabel: String = ""
    ): CastPlan {
        val lower = text.lowercase()
        val directiveLower = castDirective.lowercase()
        val explicitCount = extractRequestedCount(text, castDirective)
        val detectedCrowdType = if (explicitCount in 1..3 && directiveLower.isNotBlank()) {
            ""
        } else {
            detectCrowdType(text, castDirective)
        }
        val everyoneCue = GROUP_EVERYONE_CUES.any { BengaliKeywordMatcher.containsSmartWord("$directiveLower $lower", it) }
        val explicitCrowdWord = listOf("জনতা", "ভিড়", "ভিড়", "মিছিল", "সমাবেশ", "বিক্ষোভ", "crowd", "rally", "mob")
            .any { BengaliKeywordMatcher.containsSmartWord("$directiveLower $lower", it) }

        val targetCount = when {
            explicitCount != null -> explicitCount
            detectedCrowdType == "adda" -> 4
            detectedCrowdType == "laughing_group" -> maxOf(4, matchedRoleIds.size)
            detectedCrowdType == "gate_confrontation" -> maxOf(8, matchedRoleIds.size)
            detectedCrowdType == "protest" -> maxOf(10, matchedRoleIds.size)
            detectedCrowdType == "salish" -> maxOf(6, matchedRoleIds.size)
            detectedCrowdType == "meeting" -> maxOf(6, matchedRoleIds.size)
            detectedCrowdType == "procession" || detectedCrowdType == "rally" || detectedCrowdType == "bazaar" ||
                detectedCrowdType == "school" || detectedCrowdType == "mosque" || detectedCrowdType == "polling" ->
                maxOf(8, matchedRoleIds.size)
            everyoneCue -> maxOf(6, matchedRoleIds.size)
            matchedRoleIds.size >= 4 -> matchedRoleIds.size.coerceAtMost(14)
            matchedRoleIds.size == 3 -> 3
            hasExplicitRoleplayPreset -> 2
            isDialogueLabeled && speakerLabel.isNotBlank() &&
                listOf("narrator", "উপস্থাপক", "বর্ণনাকারী").none { speakerLabel.lowercase().contains(it) } -> 2
            matchedRoleIds.size == 2 || hasDialogueCue -> 2
            else -> 1
        }

        val hasCrowdOrPlural = explicitCrowdWord || everyoneCue || detectedCrowdType.isNotEmpty() || targetCount >= 3
        val castMode = when {
            targetCount <= 1 -> CastMode.SOLO
            targetCount == 2 -> CastMode.DIALOGUE_2
            targetCount == 3 -> CastMode.GROUP_3
            else -> CastMode.CROWD_RALLY
        }
        val finalCrowdType = when {
            detectedCrowdType.isNotEmpty() -> detectedCrowdType
            castMode == CastMode.CROWD_RALLY && isLaughingScene(text) -> "laughing_group"
            castMode == CastMode.CROWD_RALLY -> "rally"
            else -> ""
        }
        val charactersList = buildExactCastList(
            primaryRoleId = speakerRoleId,
            matchedRoleIds = matchedRoleIds,
            targetCount = targetCount,
            crowdType = finalCrowdType,
            scriptGender = scriptGender,
            text = text
        )
        return CastPlan(
            castMode = castMode,
            targetCount = targetCount,
            charactersList = charactersList,
            crowdType = finalCrowdType,
            hasExplicitCount = explicitCount != null,
            hasPluralOrCrowdCue = hasCrowdOrPlural
        )
    }

    /**
     * Exact headcount helper for renderers (preview + MP4 export share identical output).
     */
    fun resolveExactCastCount(slide: MotionSlide, defaultCrowdCount: Int = 8): Int {
        val explicitFromText = extractRequestedCount(slide.text, slide.settingDetails)
        if (explicitFromText != null) return explicitFromText.coerceIn(1, 14)
        if (slide.charactersList.size >= 4) return slide.charactersList.size.coerceIn(1, 14)
        return when (slide.castMode) {
            CastMode.SOLO -> 1
            CastMode.DIALOGUE_2 -> maxOf(2, slide.charactersList.size).coerceAtMost(2)
            CastMode.GROUP_3 -> maxOf(3, slide.charactersList.size).coerceAtMost(6)
            CastMode.CROWD_RALLY -> maxOf(defaultCrowdCount, slide.charactersList.size).coerceIn(4, 14)
        }
    }

    /**
     * Builds the exact-count ordered role ID list used by CrowdStageRenderer & ScenePositioningRenderer.
     * Always honors the slide's primary, secondary, tertiary, and full charactersList FIRST,
     * then fills remaining requested slots with context-matched distinct characters.
     */
    fun resolveRenderRolePool(
        slide: MotionSlide,
        targetCount: Int,
        fallbackPool: List<String> = emptyList()
    ): List<String> {
        val gender = ScriptGenderGuard.detectGender("${slide.speakerLabel} ${slide.settingDetails} ${slide.text}")
        val requested = buildList {
            if (slide.activeSpeaker.isNotBlank()) add(slide.activeSpeaker)
            if (slide.characterRoleId.isNotBlank()) add(slide.characterRoleId)
            slide.charactersList.forEach { if (it.isNotBlank()) add(it) }
            if (slide.secondaryCharacterRoleId.isNotBlank()) add(slide.secondaryCharacterRoleId)
            if (slide.tertiaryCharacterRoleId.isNotBlank()) add(slide.tertiaryCharacterRoleId)
            slide.targetListenersList.forEach { if (it.isNotBlank()) add(it) }
        }.map { FullBodyCharacterRig.findById(it).id }.distinct()

        val result = ArrayList<String>(targetCount)
        requested.forEach { if (result.size < targetCount) result.add(it) }

        val contextual = ScriptGenderGuard.filterRolePool(
            fallbackPool.ifEmpty { resolveContextualFillPool(slide.crowdType, slide.text) },
            gender
        )
        var i = 0
        while (result.size < targetCount && contextual.isNotEmpty() && i < contextual.size * 3) {
            val cand = contextual[i % contextual.size]
            i++
            if (i <= contextual.size && result.contains(cand)) continue
            result.add(cand)
        }
        return result.take(targetCount.coerceAtLeast(1))
    }
}
