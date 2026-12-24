package com.example.data

/**
 * Smart Cartoon & Story Character Name/Callout Matcher.
 * Recognizes Bengali & English proper names, nicknames, family/social callouts,
 * and direct speech addressing ("রহিম ভাই", "মিনা আপু", "ডাক্তার সাহেব", "ওস্তাদ")
 * so each slide automatically highlights and activates the right character role!
 */
object CharacterKeywordMatcher {

    data class CharacterMatchResult(
        val roleId: String,
        val matchedCalloutTag: String
    )

    private val calloutRules: List<Pair<String, List<String>>> = listOf(
        // Family elders & parents
        "father" to listOf("আব্বু", "আব্বা", "বাবা", "পিতা", "বাবাজি", "হাজি সাহেব", "father", "dad", "papa"),
        "mother" to listOf("আম্মু", "আম্মা", "মাগো", "মাতা", "খালাম্মা", "mother", "mom", "mama"),
        "grandfather" to listOf("দাদু", "দাদাভাই", "নানু", "নানাভাই", "দাদা", "নানা", "grandfather", "grandpa"),
        "grandmother" to listOf("দাদিমা", "নানিমা", "দাদি", "নানি", "বুড়ি মা", "grandmother", "grandma"),

        // Popular Bengali cartoon & story names mapped to natural roles
        "youth" to listOf(
            "রহিম", "করিম", "রাজু", "রাফি", "হিমেল", "তানভীর", "রাকিব", "সাকিব", "নাঈম",
            "আরিফ", "হাসান", "কামাল", "জামাল", "মনির", "সুমন", "রিমন", "ফাহিম", "সাজিদ",
            "শফিক", "মিঠু", "বাবলু", "টুনটুনি", "মোটু", "পাতলু", "বল্টু", "পল্টু", "মন্টু",
            "গোপাল", "লালু", "ভুলু", "টম", "জেরি", "রাজকুমার", "মিনা কার্টুন", "শিবু", "ভীম",
            "ডোরেমন", "নবিতা", "অপু", "তপু", "রতন", "জয়", "নিলয়", "সাগর", "রবিউল",
            "polash", "rahim", "karim", "raju", "rafi", "motu", "patlu", "boltu", "gopal", "bheem", "tom", "jerry", "nobita"
        ),
        "young_woman" to listOf(
            "মিনা", "সালমা", "টিয়া", "মিলা", "সুমাইয়া", "নুসরাত", "তানজিনা", "রিনা", "সীমা",
            "মলি", "আয়েশা", "ফাতিমা", "সাদিয়া", "তমা", "রিয়া", "নীলা", "কবিতা", "পাখি",
            "পরী", "চম্পা", "লতা", "রূপা", "ঝুমুর", "বিনু", "পিংকি", "রেশমি", "নন্দিনী",
            "mina", "meena", "salma", "tiya", "riya", "nila", "chutki", "pori", "pinki"
        ),
        "baby_child" to listOf("বাচ্চা", "খোকা", "খুকু", "বাবু", "সোনামণি", "ছোট্ট", "ছোট ছেলে", "ছোট মেয়ে", "পুতুল", "ছোটু", "মুন্না", "চুটকি", "chotu", "kiddo", "munna"),
        "brother_sister" to listOf("ভাইয়া", "ভাইজান", "বড় ভাই", "ছোট ভাই", "মামা", "চাচা", "খালু", "ফুপা", "বন্ধু", "দোস্ত", "সঙ্গী", "bro", "friend"),
        "sister" to listOf("আপা", "আপু", "বোন", "ভাবী", "ভাবি", "চাচী", "মামী", "খালা", "ফুফু", "বউমা", "লক্ষ্মী বউমা", "ঝগড়াটে বউমা", "sister", "apu"),

        // Authority, service & workplace callouts
        "doctor" to listOf("ডাক্তার সাহেব", "ডাক্তার ভাই", "ডাক্তার আপা", "ডাক্তার", "চিকিৎসক", "কবিরাজ", "doctor", "dr."),
        "nurse" to listOf("নার্স আপা", "নার্স", "সিস্টার", "nurse"),
        "police" to listOf("পুলিশ ভাই", "দারোগা", "ওসি সাহেব", "ইন্সপেক্টর", "পুলিশ", "থানা", "দারোয়ান", "দারোয়ান", "গার্ড", "police", "inspector", "guard"),
        "teacher" to listOf("স্যার", "ম্যাডাম", "মাস্টারমশাই", "মাস্টার", "হুজুর স্যার", "টিচার", "শিক্ষক", "শিক্ষিকা", "গুরুজি", "teacher", "professor", "sir", "madam"),
        "imam" to listOf("ইমাম সাহেব", "হুজুর", "মাওলানা", "আলেম", "মুফতি", "মোল্লা সাহেব", "imam", "hujur"),
        "chairman" to listOf("চেয়ারম্যান সাব", "চেয়ারম্যান সাব", "চেয়ারম্যান", "মেম্বার সাব", "মেয়র", "নেতা", "মন্ত্রী", "chairman", "leader"),
        "businessman" to listOf("বসের", "বস", "ম্যানেজার", "মালিক", "মহাজন", "শেঠ", "উদ্যোক্তা", "ওস্তাদ", "boss", "manager", "ceo", "founder"),
        "shopkeeper" to listOf("দোকানদার ভাই", "দোকানদার", "দোকানি", "সেলসম্যান", "মুদি", "shopkeeper", "vendor"),
        "farmer" to listOf("কৃষক ভাই", "চাষী", "কৃষক", "খামারি", "farmer"),
        "driver" to listOf("ড্রাইভার ভাই", "মামা রিকশা", "রিকশাওয়ালা", "ড্রাইভার", "হেলপার", "মাঝি", "driver"),
        "scammer" to listOf("প্রতারক", "হ্যাকার", "দালাল", "চোর", "ডাকাত", "ঠগ", "দুষ্টু", "ভিলেন", "scammer", "hacker", "fraud", "villain"),
        "freelancer" to listOf("ফ্রিল্যান্সার", "প্রোগ্রামার", "ডেভেলপার", "ডিজাইনার", "ক্রিয়েটর", "ইউটিউবার", "এআই", "রোবট", "developer", "designer", "creator", "ai", "robot")
    )

    /** Matches explicit callout tag or cartoon character name inside [text] / [speakerHint]. */
    fun matchCharacterCallout(
        text: String,
        speakerHint: String = "",
        explicitNameTag: String = ""
    ): CharacterMatchResult? {
        if (explicitNameTag.isNotBlank()) {
            val lowerTag = explicitNameTag.lowercase()
            for ((roleId, kws) in calloutRules) {
                if (kws.any { lowerTag.contains(it.lowercase()) }) {
                    return CharacterMatchResult(roleId = roleId, matchedCalloutTag = explicitNameTag.trim())
                }
            }
            return CharacterMatchResult(roleId = "", matchedCalloutTag = explicitNameTag.trim())
        }

        val combined = "$speakerHint $text".lowercase()
        for ((roleId, kws) in calloutRules) {
            val hit = kws.firstOrNull { kw ->
                val lkw = kw.lowercase()
                if (lkw.length <= 2) {
                    Regex("(^|\\s|,|।|\\[)${Regex.escape(lkw)}(\\s|,|।|:|!|\\?|\\]|$)").containsMatchIn(combined)
                } else {
                    combined.contains(lkw)
                }
            }
            if (hit != null) {
                val pretty = speakerHint.trim().ifBlank { hit }
                return CharacterMatchResult(roleId = roleId, matchedCalloutTag = pretty)
            }
        }
        return null
    }
}
