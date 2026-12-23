package com.example.data

/**
 * Section 10: Complete Character-to-Character Interaction & Roleplay Presets (ক–চ).
 * Drives realistic dual-character motion-graphics acting directly on the open scene.
 */
object RoleplayCatalog {

    enum class RoleplayCategory(val labelBn: String) {
        TRANSACTION("কেনাবেচা ও লেনদেন"),
        GREETING("কথোপকথন ও অভিবাদন"),
        AFFECTION("আবেগ ও ভালোবাসা"),
        RESPECT_APOLOGY("ক্ষমা ও শ্রদ্ধা"),
        CONFLICT("ঝগড়া ও শাসন"),
        HELPING("সাহায্য ও সেবা")
    }

    enum class RoleplayPresetId(
        val key: String,
        val labelBn: String,
        val category: RoleplayCategory,
        val defaultLeftRole: String,
        val defaultRightRole: String,
        val leftPropKey: String = "",
        val rightPropKey: String = "",
        val badgeText: String,
        val keywords: List<String>
    ) {
        // ক) কেনাবেচা ও লেনদেন
        BARGAINING("bargaining", "দরদাম করা", RoleplayCategory.TRANSACTION, "customer", "shopkeeper",
            leftPropKey = "bazaar_bag", rightPropKey = "weighing_scale", badgeText = "দরদাম",
            keywords = listOf("দরদাম", "দাম কমান", "কত টাকা", "দাম বেশি", "bargain", "price")),
        HANDING_GOODS("handing_goods", "পণ্য আদান-প্রদান", RoleplayCategory.TRANSACTION, "shopkeeper", "customer",
            leftPropKey = "bazaar_bag", badgeText = "পণ্য লেনদেন",
            keywords = listOf("পণ্য দি", "সবজি দি", "মাছ দি", "ওষুধ দি", "প্যাকেট দি", "handing goods")),
        GIVING_MONEY("giving_money", "টাকা দেওয়া ও নেওয়া", RoleplayCategory.TRANSACTION, "customer", "shopkeeper",
            leftPropKey = "money_bundle", rightPropKey = "wallet", badgeText = "৳ লেনদেন",
            keywords = listOf("টাকা দি", "টাকা নি", "টাকা গুন", "দাম পরিশোধ", "pay cash", "giving money")),
        WEIGHING_LEDGER("weighing_ledger", "ওজন ও বাকির খাতা", RoleplayCategory.TRANSACTION, "shopkeeper", "customer",
            leftPropKey = "weighing_scale", rightPropKey = "book_notebook", badgeText = "হিসাব-ওজন",
            keywords = listOf("ওজন মাপ", "বাকির খাতা", "খাতায় লিখ", "খাতায় লিখ", "weighing", "ledger")),
        SERVING_TEA("serving_tea", "চা-বিস্কুট পরিবেশন", RoleplayCategory.TRANSACTION, "mother", "guest",
            leftPropKey = "tea_cup", badgeText = "চা পরিবেশন",
            keywords = listOf("চা দে", "চা পরিবেশন", "নাস্তা দে", "বিস্কুট", "serving tea")),

        // খ) সামনাসামনি কথা বলা ও অভিবাদন
        NATURAL_TALK("natural_talk", "স্বাভাবিক কথোপকথন", RoleplayCategory.GREETING, "youth", "teacher",
            badgeText = "কথোপকথন",
            keywords = listOf("কথা বল", "আলাপ", "জিজ্ঞেস", "উত্তর দিল", "conversation")),
        HANDSHAKE("handshake", "হ্যান্ডশেক/করমর্দন", RoleplayCategory.GREETING, "businessman", "youth",
            badgeText = "করমর্দন",
            keywords = listOf("হ্যান্ডশেক", "করমর্দন", "হাত মিলা", "handshake")),
        SALAM("salam", "সালাম দেওয়া-নেওয়া", RoleplayCategory.GREETING, "youth", "father",
            badgeText = "আসসালামু আলাইকুম",
            keywords = listOf("সালাম দি", "সালাম নি", "আসসালামু", "ওয়ালাইকুম", "ওয়ালাইকুম", "salam")),
        NAMASKAR("namaskar", "নমস্কার/আদাব", RoleplayCategory.GREETING, "youth", "elder_grandfather",
            badgeText = "নমস্কার / আদাব",
            keywords = listOf("নমস্কার", "আদাব", "প্রণাম", "namaskar", "adab")),
        WHISPERING("whispering", "কানে কানে ফিসফিস", RoleplayCategory.GREETING, "brother_sister", "mother",
            badgeText = "ফিসফিস",
            keywords = listOf("কানে কানে", "ফিসফিস", "গোপন কথা", "কানাকানি", "whisper")),
        WINK_SIGNAL("wink_signal", "ইশারা ও সংকেত", RoleplayCategory.GREETING, "youth", "villain",
            badgeText = "ইশারা",
            keywords = listOf("ইশারা", "চোখ টিপ", "সংকেত", "wink", "signal")),

        // গ) আবেগ, ভালোবাসা ও আন্তরিকতা
        KOLAKULI("kolakuli", "ঈদের কোলাকুলি", RoleplayCategory.AFFECTION, "father", "youth",
            badgeText = "কোলাকুলি",
            keywords = listOf("কোলাকুলি", "ঈদ মোবারক", "বুক মিলা", "kolakuli")),
        EMOTIONAL_HUG("emotional_hug", "আবেগঘন জড়িয়ে ধরা", RoleplayCategory.AFFECTION, "mother", "youth",
            badgeText = "জড়িয়ে ধরা",
            keywords = listOf("জড়িয়ে ধর", "জড়িয়ে ধর", "আলিঙ্গন", "কাঁদতে কাঁদতে", "hug", "embrace")),
        COMFORTING_PAT("comforting_pat", "পিঠে হাত রেখে সান্ত্বনা", RoleplayCategory.AFFECTION, "father", "youth",
            badgeText = "সান্ত্বনা",
            keywords = listOf("সান্ত্বনা", "পিঠে হাত", "সাহস দাও", "ভয় পেও না", "ভয় পেও না", "comfort")),
        BLESSING_HEAD("blessing_head", "মাথায় হাত রেখে দোয়া", RoleplayCategory.AFFECTION, "elder_grandfather", "youth",
            badgeText = "দোয়া ও আশীর্বাদ",
            keywords = listOf("মাথায় হাত", "মাথায় হাত", "আশীর্বাদ", "দোয়া করে", "দোয়া করে", "bless")),
        HOLD_HAND_STOP("hold_hand_stop", "হাত ধরে হাঁটা/আটকানো", RoleplayCategory.AFFECTION, "wife", "husband",
            badgeText = "হাত ধরা",
            keywords = listOf("হাত ধরে", "আটকে রাখ", "যেও না", "হাত ধর", "hold hand")),

        // ঘ) ক্ষমা চাওয়া, অনুরোধ ও শ্রদ্ধা
        FOLDED_APOLOGY("folded_apology", "হাতজোড় করে ক্ষমা", RoleplayCategory.RESPECT_APOLOGY, "youth", "father",
            badgeText = "ক্ষমা চাই",
            keywords = listOf("হাত জোড়", "হাতজোড়", "ক্ষমা চা", "মাফ চা", "মাফ কর", "apolog")),
        KODOMBUSI("kodombusi", "পা ছুঁয়ে সালাম", RoleplayCategory.RESPECT_APOLOGY, "youth", "elder_grandfather",
            badgeText = "কদমবুসি",
            keywords = listOf("পা ছুঁয়ে", "পা ছুঁয়ে", "কদমবুসি", "পায়ে ধর", "পায়ে ধর", "touch feet")),
        EAR_HOLD_APOLOGY("ear_hold_apology", "কান ধরে মাফ চাওয়া", RoleplayCategory.RESPECT_APOLOGY, "student", "teacher",
            badgeText = "কান ধরে মাফ",
            keywords = listOf("কান ধরে", "ওঠবস", "কান ধর", "hold ears")),
        KNEELING_PLEA("kneeling_plea", "হাঁটু গেড়ে অনুরোধ", RoleplayCategory.RESPECT_APOLOGY, "youth", "politician",
            badgeText = "অনুরোধ",
            keywords = listOf("হাঁটু গেড়ে", "হাঁটু গেড়ে", "আকুতি", "অনুরোধ", "kneel", "plea")),

        // ঙ) ঝগড়া, শাসন ও বিরোধ
        POINTING_SCOLD("pointing_scold", "আঙুল উঁচিয়ে শাসন", RoleplayCategory.CONFLICT, "father", "youth",
            badgeText = "শাসন!",
            keywords = listOf("আঙুল উঁচ", "হুমকি", "শাসন", "সতর্ক কর", "চোখ রাঙ", "scold", "threat")),
        MOCKING_TAUNT("mocking_taunt", "মুখ ভেংচি/তিরস্কার", RoleplayCategory.CONFLICT, "villain", "youth",
            badgeText = "তিরস্কার",
            keywords = listOf("মুখ ভেংচি", "তিরস্কার", "টিটকারি", "ঠাট্টা", "তাচ্ছিল্য", "mock", "taunt")),
        COLLAR_GRAB("collar_grab", "কলার চেপে ধরা/ধাক্কা", RoleplayCategory.CONFLICT, "villain", "youth",
            badgeText = "সংঘাত!",
            keywords = listOf("কলার", "চেপে ধর", "ধাক্কা", "মারামারি", "collar", "shove")),
        EAR_PULL("ear_pull", "কান টেনে বকাঝকা", RoleplayCategory.CONFLICT, "teacher", "student",
            badgeText = "বকাঝকা!",
            keywords = listOf("কান টেনে", "বকাঝকা", "বকা দি", "ear pull")),
        SULKING_TURN("sulking_turn", "মুখ ফিরিয়ে অভিমান", RoleplayCategory.CONFLICT, "wife", "husband",
            badgeText = "অভিমান",
            keywords = listOf("মুখ ফিরিয়ে", "মুখ ফিরিয়ে", "অভিমান", "রাগ করে চলে", "sulk", "turn away")),

        // চ) সাহায্য ও সেবা করা
        HELP_ELDER_WALK("help_elder_walk", "হাত ধরে হাঁটতে সাহায্য", RoleplayCategory.HELPING, "youth", "elder_grandfather",
            rightPropKey = "walking_stick", badgeText = "সহায়তা",
            keywords = listOf("হাঁটতে সাহায্য", "বৃদ্ধকে ধর", "হাত ধরে নিয়ে", "help walk")),
        HELP_FALLEN_UP("help_fallen_up", "পড়ে যাওয়াকে তোলা", RoleplayCategory.HELPING, "youth", "farmer",
            badgeText = "টেনে তোলা",
            keywords = listOf("পড়ে যাওয়া", "পড়ে যাওয়া", "টেনে তোল", "সাহায্য কর", "lift up", "fallen")),
        GIVE_MEDICINE("give_medicine", "ওষুধ খাওয়ানো/সেবা", RoleplayCategory.HELPING, "mother", "patient",
            leftPropKey = "water_jug_glass", badgeText = "সেবা-যত্ন",
            keywords = listOf("ওষুধ খাওয়া", "ওষুধ খাওয়া", "মাথায় পানি", "মাথায় পানি", "পট্টি", "সেবা", "medicine", "nursing")),
        OFFER_SEAT("offer_seat", "বসতে অনুরোধ করা", RoleplayCategory.HELPING, "businessman", "guest",
            badgeText = "আসুন, বসুন",
            keywords = listOf("বসতে বল", "বসতে অনুরোধ", "আসুন বসুন", "চেয়ারে বস", "চেয়ারে বস", "offer seat"))
    }

    fun findByKey(key: String): RoleplayPresetId? =
        if (key.isBlank()) null else RoleplayPresetId.entries.firstOrNull {
            it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true)
        }

    fun detectPreset(text: String, hint: String = ""): RoleplayPresetId? {
        val scan = "$hint $text".lowercase()
        if (scan.isBlank()) return null
        return RoleplayPresetId.entries.mapNotNull { preset ->
            val bestLen = preset.keywords
                .filter { kw ->
                    if (kw.any { it in '\u0980'..'\u09FF' } || kw.contains(' ')) scan.contains(kw.lowercase())
                    else BengaliKeywordMatcher.containsSmartWord(scan, kw.lowercase())
                }
                .maxOfOrNull { it.length }
            if (bestLen != null && bestLen > 0) preset to bestLen else null
        }
            .maxByOrNull { it.second }
            ?.first
    }
}
