package com.example.data

/**
 * 7 exact quick action + furniture scene tags requested for Home Interior/Exterior scenes.
 */
enum class HomeActionTag(
    val tag: String,
    val titleBn: String,
    val defaultRoomId: String,
    val summaryBn: String,
    val keywordsBn: List<String>,
    val keywordsEn: List<String>
) {
    DOOR_ACTION(
        tag = "DOOR_ACTION",
        titleBn = "দরজা ও গেট",
        defaultRoomId = "HOME_GATE_BALCONY_01",
        summaryBn = "দরজা খোলা, বন্ধ করা, নক করা, তালা লাগানো",
        keywordsBn = listOf("দরজা খোলা", "দরজা খুলে", "দরজা বন্ধ", "দরজায় নক", "ছিটকিনি", "তালা খোলা", "তালা লাগানো", "গেট খুলে", "গেট বন্ধ", "কলিং বেল"),
        keywordsEn = listOf("open door", "close door", "knock door", "lock gate", "unlock gate", "calling bell", "doorbell")
    ),
    WINDOW_ACTION(
        tag = "WINDOW_ACTION",
        titleBn = "জানালা ও পর্দা",
        defaultRoomId = "HOME_DRAWING_02",
        summaryBn = "জানালা খোলা, পর্দা সরানো, বৃষ্টির দিকে তাকিয়ে থাকা",
        keywordsBn = listOf("জানালা খোলা", "জানালা খুলে", "জানালা বন্ধ", "পর্দা সরিয়ে", "পর্দা সরিয়ে", "জানালা দিয়ে", "জানালার পাশে", "বৃষ্টির দিকে"),
        keywordsEn = listOf("open window", "close window", "curtain", "rain outside", "looking out window")
    ),
    SOFA_ACTION(
        tag = "SOFA_ACTION",
        titleBn = "সোফা ও টিভি",
        defaultRoomId = "HOME_DRAWING_02",
        summaryBn = "সোফায় বসা, আড্ডা দেওয়া, টিভি দেখা, চা খাওয়া",
        keywordsBn = listOf("সোফায় বসে", "সোফায় বসে", "সোফায়", "সোফায়", "টিভি দেখা", "টিভি দেখছে", "রিমোট হাতে", "বসার ঘরে", "অতিথি আপ্যায়ন", "চ্যানেল পাল্ট"),
        keywordsEn = listOf("sitting on sofa", "watch tv", "watching tv", "tv remote", "living room tea", "sofa")
    ),
    DINING_ACTION(
        tag = "DINING_ACTION",
        titleBn = "ডাইনিং ও খাবার",
        defaultRoomId = "HOME_DINING_03",
        summaryBn = "টেবিলে খাওয়া, খাবার পরিবেশন করা, পানি পান করা",
        keywordsBn = listOf("ডাইনিং টেবিল", "খাবার বেড়ে", "খাবার বেড়ে", "পরিবার মিলে খাওয়া", "একসাথে খাচ্ছে", "ভাত খাচ্ছে", "হাত ধোয়া", "ফ্রিজ খুলে", "পানি পান"),
        keywordsEn = listOf("dining table", "serving food", "eating together", "wash hands", "open fridge", "drinking water")
    ),
    BED_ACTION(
        tag = "BED_ACTION",
        titleBn = "খাট ও ঘুম",
        defaultRoomId = "HOME_BEDROOM_04",
        summaryBn = "খাটে ঘুমানো, ঘুম থেকে ওঠা, বসে ফোন দেখা",
        keywordsBn = listOf("খাটে শুয়ে", "খাটে শুয়ে", "ঘুমিয়ে", "ঘুমাচ্ছে", "ঘুম থেকে ওঠা", "ঘুম ভাঙল", "আড়মোড়া", "বিছানার চাদর", "খাটের কিনারে", "আলমারি খুলে", "ড্রেসিং টেবিল", "চুল আঁচড়া"),
        keywordsEn = listOf("sleeping on bed", "wake up", "waking up", "make bed", "sitting on bed", "phone on bed", "wardrobe", "dressing table")
    ),
    DESK_ACTION(
        tag = "DESK_ACTION",
        titleBn = "ডেস্ক ও কম্পিউটার",
        defaultRoomId = "HOME_STUDY_05",
        summaryBn = "কম্পিউটার চালানো, টাইপ করা, বই পড়া, খাতায় লেখা",
        keywordsBn = listOf("পড়ার টেবিল", "পড়ার টেবিল", "কম্পিউটার ডেস্ক", "ল্যাপটপ অন", "কিবোর্ডে টাইপ", "টাইপ করছে", "অনলাইন মিটিং", "ভিডিও এডিটিং", "বই-খাতা", "কলম দিয়ে লেখা", "বুকশেলফ", "হেডফোন লাগিয়ে"),
        keywordsEn = listOf("study desk", "computer desk", "typing", "laptop", "online meeting", "video editing", "reading book", "writing", "bookshelf")
    ),
    KITCHEN_ACTION(
        tag = "KITCHEN_ACTION",
        titleBn = "রান্নাঘর ও চুলা",
        defaultRoomId = "HOME_KITCHEN_06",
        summaryBn = "চুলায় রান্না করা, সবজি কাটা, থালা-বাসন মাজা",
        keywordsBn = listOf("গ্যাসের চুলা", "চুলার আগুন", "কড়াইয়ে", "খুন্তি দিয়ে", "রান্না করছে", "সবজি কাটা", "পেঁয়াজ কাটা", "বঁটি দিয়ে", "থালা-বাসন", "বাসন মাজা", "সিঙ্কের কল", "মসলার কৌটা"),
        keywordsEn = listOf("gas stove", "cooking", "stirring curry", "cutting vegetables", "washing dishes", "kitchen sink", "spice rack")
    );

    companion object {
        fun findByTag(raw: String?): HomeActionTag? {
            if (raw.isNullOrBlank()) return null
            val norm = raw.trim().uppercase()
            return entries.firstOrNull { it.tag == norm }
        }
    }
}

/**
 * Full declarative spec for one of the 7 complete Bangladeshi Home Rooms + Furniture + Actions.
 */
data class HomeRoomSpec(
    val number: Int,
    val roomId: String,
    val titleBn: String,
    val subtitleBn: String,
    val defaultAction: HomeActionTag,
    val supportedActions: List<HomeActionTag>,
    val furnitureBn: List<String>,
    val characterActionsBn: List<String>,
    val roleIds: List<String>,
    val strictKeywordsBn: List<String>,
    val strictKeywordsEn: List<String>
)

/**
 * Complete catalog of all 7 Home Interior/Exterior Rooms + 7 Quick Action Tags.
 *
 * STRICT DETERMINISTIC MATCHING:
 * - Never selects a random room!
 * - Shows a room ONLY when an explicit `[রুম:ID]` / `[home:ID]` / `[অ্যাকশন:TAG]` tag exists
 *   OR unambiguous Bengali/English room/furniture/action keywords match.
 * - Longest keyword wins; returns `null` when nothing strictly matches.
 */
object HomeScenesCatalog {

    const val STYLE_PREFIX = "home:"

    private val roomTagRegex = Regex(
        """\[\s*(?:রুম|বাড়ি|বাড়ি|home|room)\s*:\s*([a-zA-Z0-9_]+)(?:\s*[:|,]\s*([a-zA-Z0-9_]+))?\s*\]""",
        RegexOption.IGNORE_CASE
    )
    private val actionTagRegex = Regex(
        """\[\s*(?:অ্যাকশন|action)\s*:\s*([a-zA-Z0-9_]+)\s*\]""",
        RegexOption.IGNORE_CASE
    )

    val ALL_ROOMS: List<HomeRoomSpec> = listOf(
        HomeRoomSpec(
            number = 1,
            roomId = "HOME_GATE_BALCONY_01",
            titleBn = "মেইন গেট, সিঁড়ি ও বারান্দা",
            subtitleBn = "গেট, কলিং বেল, সিঁড়ি, জুতার র‍্যাক ও বারান্দা",
            defaultAction = HomeActionTag.DOOR_ACTION,
            supportedActions = listOf(HomeActionTag.DOOR_ACTION, HomeActionTag.WINDOW_ACTION),
            furnitureBn = listOf("লোহার মেইন গেট", "পকেট গেট", "কলিং বেল", "সিঁড়ি ও রেলিং", "জুতার র‍্যাক", "বারান্দার গ্রিল", "বেতের চেয়ার", "টি-টেবিল", "ফুলের টব"),
            characterActionsBn = listOf("গেটের তালা খোলা/বন্ধ", "কলিং বেল বাজানো", "জুতা পরা বা খোলা", "সিঁড়ি ওঠানামা", "গ্রিল ধরে চা খাওয়া/গাছে পানি"),
            roleIds = listOf("father", "guest"),
            strictKeywordsBn = listOf("মেইন গেট", "পকেট গেট", "কলিং বেল", "সিঁড়ি দিয়ে", "সিঁড়ি দিয়ে", "সিঁড়ির রেলিং", "জুতার র‍্যাক", "জুতার র্যাক", "বারান্দার গ্রিল", "বারান্দায় বসে", "বারান্দায় বসে", "ফুলের টবে পানি", "বারান্দা"),
            strictKeywordsEn = listOf("main gate", "calling bell", "doorbell", "shoe rack", "stairs", "balcony grill", "balcony")
        ),
        HomeRoomSpec(
            number = 2,
            roomId = "HOME_DRAWING_02",
            titleBn = "ড্রয়িং রুম / বসার ঘর",
            subtitleBn = "সোফা সেট, টিভি ক্যাবিনেট, ঘড়ি, পর্দা ও কার্পেট",
            defaultAction = HomeActionTag.SOFA_ACTION,
            supportedActions = listOf(HomeActionTag.SOFA_ACTION, HomeActionTag.WINDOW_ACTION, HomeActionTag.DOOR_ACTION),
            furnitureBn = listOf("সোফা সেট", "সেন্টার টেবিল", "টিভি ক্যাবিনেট ও LED টিভি", "দেয়াল ঘড়ি", "বইয়ের তাক", "পর্দা লাগানো জানালা", "কার্পেট", "ওয়াল পেইন্টিং"),
            characterActionsBn = listOf("সোফায় আরাম বা গল্প", "চায়ের কাপ/পত্রিকা রাখা", "রিমোটে টিভি দেখা", "অতিথি স্বাগত", "জানালার পর্দা সরানো"),
            roleIds = listOf("father", "mother", "guest"),
            strictKeywordsBn = listOf("ড্রয়িং রুম", "ড্রয়িং রুম", "বসার ঘর", "বসার ঘরে", "সোফা সেট", "সেন্টার টেবিল", "টিভি ক্যাবিনেট", "সোফায় বসে", "সোফায় বসে", "টিভি দেখা", "রিমোট হাতে", "জানালার পর্দা"),
            strictKeywordsEn = listOf("drawing room", "living room", "sofa set", "tv cabinet", "center table", "watching tv", "curtain window")
        ),
        HomeRoomSpec(
            number = 3,
            roomId = "HOME_DINING_03",
            titleBn = "ডাইনিং রুম / খাবার ঘর",
            subtitleBn = "ডাইনিং টেবিল, বেসিন, ফিল্টার, ফ্রিজ ও ক্রোকারিজ",
            defaultAction = HomeActionTag.DINING_ACTION,
            supportedActions = listOf(HomeActionTag.DINING_ACTION, HomeActionTag.DOOR_ACTION),
            furnitureBn = listOf("ডাইনিং টেবিল (৪–৮ চেয়ার)", "বেসিন ও আয়না", "ওয়াটার ফিল্টার", "রেফ্রিজারেটর (ফ্রিজ)", "ডিনার ওয়াগন/ক্রোকারিজ ক্যাবিনেট"),
            characterActionsBn = listOf("চেয়ার টেনে বসা", "খাবার বেড়ে দেওয়া", "পরিবার মিলে খাওয়া", "বেসিনে হাত ধোয়া ও মোছা", "ফ্রিজ থেকে পানি/খাবার বের"),
            roleIds = listOf("mother", "father", "elder_son", "sister"),
            strictKeywordsBn = listOf("ডাইনিং রুম", "ডাইনিং টেবিল", "খাবার ঘর", "খাবার ঘরে", "ডিনার ওয়াগন", "ডিনার ওয়াগন", "ক্রোকারিজ", "ওয়াটার ফিল্টার", "ওয়াটার ফিল্টার", "বেসিনে হাত ধোয়া", "ফ্রিজ খুলে"),
            strictKeywordsEn = listOf("dining room", "dining table", "water filter", "dinner wagon", "family dinner", "open fridge")
        ),
        HomeRoomSpec(
            number = 4,
            roomId = "HOME_BEDROOM_04",
            titleBn = "বেডরুম / শোবার ঘর",
            subtitleBn = "খাট, আলমারি, ড্রেসিং টেবিল, ল্যাম্প, ফ্যান ও এসি",
            defaultAction = HomeActionTag.BED_ACTION,
            supportedActions = listOf(HomeActionTag.BED_ACTION, HomeActionTag.DOOR_ACTION, HomeActionTag.WINDOW_ACTION),
            furnitureBn = listOf("খাট ও বিছানা", "বালিশ-চাদর-কম্বল", "আলমারি/ওয়ারড্রোব", "ড্রেসিং টেবিল ও আয়না", "বেডসাইড টেবিল ও ল্যাম্প", "ফ্যান ও এসি"),
            characterActionsBn = listOf("ঘুমানো ও আড়মোড়া ভেঙে ওঠা", "চাদর গোছানো", "খাটের কিনারে ফোন দেখা", "আলমারি থেকে জামা বের", "আয়নায় চুল আঁচড়ানো", "ছিটকিনি লাগানো"),
            roleIds = listOf("husband", "wife"),
            strictKeywordsBn = listOf("বেডরুম", "শোবার ঘর", "শোবার ঘরে", "খাটে শুয়ে", "খাটে শুয়ে", "খাটের কিনারে", "বিছানার চাদর", "ড্রেসিং টেবিল", "ওয়ারড্রোব", "ওয়ারড্রোব", "আলমারি খুলে", "টেবিল ল্যাম্প", "বেডসাইড"),
            strictKeywordsEn = listOf("bedroom", "sleeping on bed", "wardrobe", "almirah", "dressing table", "bedside table", "make bed")
        ),
        HomeRoomSpec(
            number = 5,
            roomId = "HOME_STUDY_05",
            titleBn = "স্টাডি রুম ও কম্পিউটার ডেস্ক",
            subtitleBn = "পড়ার টেবিল, পিসি/ল্যাপটপ, চেয়ার, রাউটার ও বুকশেলফ",
            defaultAction = HomeActionTag.DESK_ACTION,
            supportedActions = listOf(HomeActionTag.DESK_ACTION, HomeActionTag.WINDOW_ACTION),
            furnitureBn = listOf("পড়ার টেবিল ও কম্পিউটার ডেস্ক", "রিভলভিং অফিস চেয়ার", "ডেস্কটপ পিসি / ল্যাপটপ", "বুকশেলফ", "টেবিল ল্যাম্প ও কলমদানি", "রাউটার ও এক্সটেনশন বোর্ড"),
            characterActionsBn = listOf("ল্যাপটপ/কিবোর্ডে টাইপ", "হেডফোনে মিটিং বা এডিটিং", "বই-খাতা পড়া ও লেখা", "বুকশেলফ থেকে বই নেওয়া", "কফির মগে চুমুক"),
            roleIds = listOf("student", "developer"),
            strictKeywordsBn = listOf("স্টাডি রুম", "পড়ার ঘর", "পড়ার ঘর", "পড়ার টেবিল", "পড়ার টেবিল", "কম্পিউটার ডেস্ক", "রিভলভিং চেয়ার", "বুকশেলফ", "কলমদানি", "এক্সটেনশন বোর্ড", "অনলাইন মিটিং", "ভিডিও এডিটিং"),
            strictKeywordsEn = listOf("study room", "computer desk", "study table", "office chair", "bookshelf", "home office", "video editing desk")
        ),
        HomeRoomSpec(
            number = 6,
            roomId = "HOME_KITCHEN_06",
            titleBn = "রান্নাঘর / কিচেন",
            subtitleBn = "গ্যাসের চুলা, সিঙ্ক, মসলার র‍্যাক, ফ্রিজ ও কড়াই",
            defaultAction = HomeActionTag.KITCHEN_ACTION,
            supportedActions = listOf(HomeActionTag.KITCHEN_ACTION, HomeActionTag.WINDOW_ACTION),
            furnitureBn = listOf("গ্যাসের চুলা", "কিচেন ক্যাবিনেট", "সিঙ্ক ও পানির কল", "মসলার র‍্যাক", "ফ্রিজ", "বঁটি-ছুরি ও হাঁড়ি-পাতিল", "প্লেট-গ্লাস স্ট্যান্ড"),
            characterActionsBn = listOf("চুলায় খুন্তি দিয়ে রান্না", "বঁটি/ছুরিতে সবজি-পেঁয়াজ কাটা", "সিঙ্কে থালা-বাসন ধোয়া", "ক্যাবিনেট থেকে মসলা বের"),
            roleIds = listOf("mother", "wife"),
            strictKeywordsBn = listOf("রান্নাঘর", "রান্নাঘরে", "কিচেন", "গ্যাসের চুলা", "চুলার আগুন", "কিচেন ক্যাবিনেট", "মসলার র‍্যাক", "সিঙ্কের কল", "কড়াইয়ে", "খুন্তি দিয়ে", "থালা-বাসন ধো", "সবজি কাট"),
            strictKeywordsEn = listOf("kitchen", "gas stove", "kitchen sink", "kitchen cabinet", "spice rack", "cooking curry", "washing dishes")
        ),
        HomeRoomSpec(
            number = 7,
            roomId = "HOME_BATHROOM_07",
            titleBn = "বাথরুম / ওয়াশরুম",
            subtitleBn = "বেসিন, আয়না, তোয়ালে র‍্যাক, শাওয়ার ও বালতি-মগ",
            defaultAction = HomeActionTag.DOOR_ACTION,
            supportedActions = listOf(HomeActionTag.DOOR_ACTION),
            furnitureBn = listOf("বাথরুমের দরজা", "বেসিন ও আয়না", "তোয়ালে র‍্যাক", "শাওয়ার", "বালতি-মগ ও কমোড"),
            characterActionsBn = listOf("দরজা খুলে ঢোকা/বের হওয়া", "বেসিনে ব্রাশ ও মুখ ধোয়া", "তোয়ালে দিয়ে মুখ মোছা"),
            roleIds = listOf("youth"),
            strictKeywordsBn = listOf("বাথরুম", "বাথরুমে", "ওয়াশরুম", "ওয়াশরুম", "গোসলখানা", "তোয়ালে র‍্যাক", "তোয়ালে র‍্যাক", "শাওয়ার", "শাওয়ার", "বালতি-মগ", "দাঁত ব্রাশ", "হাত-মুখ ধো", "কমোড"),
            strictKeywordsEn = listOf("bathroom", "washroom", "shower", "brushing teeth", "washing face", "towel rack")
        )
    )

    private val byIdMap: Map<String, HomeRoomSpec> = ALL_ROOMS.associateBy { it.roomId.uppercase() }

    data class ExtractedHomeTag(
        val roomId: String,
        val actionTag: String,
        val cleanedText: String
    )

    fun isHomeSceneStyle(motionStyle: String?): Boolean =
        !motionStyle.isNullOrBlank() && motionStyle.trim().lowercase().startsWith(STYLE_PREFIX)

    fun styleValueFor(roomId: String, actionTag: String? = null): String {
        val normRoom = roomId.trim().uppercase()
        val normAction = HomeActionTag.findByTag(actionTag)?.tag
        return if (normAction != null) "$STYLE_PREFIX$normRoom:$normAction" else "$STYLE_PREFIX$normRoom"
    }

    fun parseStyleValue(motionStyle: String?): Pair<HomeRoomSpec?, HomeActionTag?> {
        if (!isHomeSceneStyle(motionStyle)) return null to null
        val payload = motionStyle!!.trim().substring(STYLE_PREFIX.length)
        val parts = payload.split(":")
        val room = byIdMap[parts.getOrNull(0)?.trim()?.uppercase().orEmpty()]
        val action = HomeActionTag.findByTag(parts.getOrNull(1))
        return room to (action ?: room?.defaultAction)
    }

    fun findById(raw: String?): HomeRoomSpec? {
        if (raw.isNullOrBlank()) return null
        val clean = raw.trim().removePrefix(STYLE_PREFIX).substringBefore(":").uppercase()
        return byIdMap[clean]
    }

    /**
     * Extracts explicit inline tags such as `[রুম:HOME_BEDROOM_04]`, `[home:HOME_STUDY_05:DESK_ACTION]`,
     * or standalone `[অ্যাকশন:DOOR_ACTION]`.
     */
    fun extractHomeTags(rawText: String): ExtractedHomeTag {
        var text = rawText
        var roomId = ""
        var actionTag = ""

        val rm = roomTagRegex.find(text)
        if (rm != null) {
            val candRoom = rm.groupValues[1].trim().uppercase()
            val candAct = rm.groupValues.getOrNull(2)?.trim()?.uppercase().orEmpty()
            if (byIdMap.containsKey(candRoom)) {
                roomId = candRoom
            } else {
                HomeActionTag.findByTag(candRoom)?.let {
                    roomId = it.defaultRoomId
                    actionTag = it.tag
                }
            }
            if (actionTag.isEmpty() && candAct.isNotEmpty()) {
                HomeActionTag.findByTag(candAct)?.let { actionTag = it.tag }
            }
            text = text.removeRange(rm.range).replace(Regex("\\s{2,}"), " ").trim()
        }

        val am = actionTagRegex.find(text)
        if (am != null) {
            HomeActionTag.findByTag(am.groupValues[1])?.let {
                actionTag = it.tag
                if (roomId.isEmpty()) roomId = it.defaultRoomId
            }
            text = text.removeRange(am.range).replace(Regex("\\s{2,}"), " ").trim()
        }

        return ExtractedHomeTag(roomId = roomId, actionTag = actionTag, cleanedText = text)
    }

    /**
     * STRICT deterministic matching — returns `null` when nothing strictly matches (NEVER random!).
     * Longest matched keyword wins. Also resolves the matching quick `HomeActionTag` when detected.
     */
    fun detectStrictMatch(text: String, hint: String = ""): Pair<HomeRoomSpec, HomeActionTag>? {
        val combined = "$text $hint".trim().lowercase()
        if (combined.isBlank()) return null

        var bestRoom: HomeRoomSpec? = null
        var bestRoomLen = 0
        for (room in ALL_ROOMS) {
            for (kw in room.strictKeywordsBn) {
                val n = kw.lowercase()
                if (combined.contains(n) && n.length > bestRoomLen) {
                    bestRoom = room
                    bestRoomLen = n.length
                }
            }
            for (kw in room.strictKeywordsEn) {
                val n = kw.lowercase()
                if (matchesPhrase(combined, n) && n.length > bestRoomLen) {
                    bestRoom = room
                    bestRoomLen = n.length
                }
            }
        }

        var bestAction: HomeActionTag? = null
        var bestActionLen = 0
        for (act in HomeActionTag.entries) {
            for (kw in act.keywordsBn) {
                val n = kw.lowercase()
                if (combined.contains(n) && n.length > bestActionLen) {
                    bestAction = act
                    bestActionLen = n.length
                }
            }
            for (kw in act.keywordsEn) {
                val n = kw.lowercase()
                if (matchesPhrase(combined, n) && n.length > bestActionLen) {
                    bestAction = act
                    bestActionLen = n.length
                }
            }
        }

        val resolvedRoom = bestRoom ?: bestAction?.let { byIdMap[it.defaultRoomId] } ?: return null
        val resolvedAction = bestAction ?: resolvedRoom.defaultAction
        return resolvedRoom to resolvedAction
    }

    private fun matchesPhrase(haystack: String, phrase: String): Boolean {
        val idx = haystack.indexOf(phrase)
        if (idx < 0) return false
        val beforeOk = idx == 0 || !haystack[idx - 1].isLetterOrDigit()
        val after = idx + phrase.length
        val afterOk = after >= haystack.length || !haystack[after].isLetterOrDigit()
        return beforeOk && afterOk
    }

    fun search(query: String): List<HomeRoomSpec> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return ALL_ROOMS
        return ALL_ROOMS.filter { r ->
            r.roomId.lowercase().contains(q) ||
                r.titleBn.lowercase().contains(q) ||
                r.subtitleBn.lowercase().contains(q) ||
                r.furnitureBn.any { it.lowercase().contains(q) } ||
                r.characterActionsBn.any { it.lowercase().contains(q) } ||
                r.strictKeywordsBn.any { it.lowercase().contains(q) } ||
                r.strictKeywordsEn.any { it.lowercase().contains(q) }
        }
    }
}
