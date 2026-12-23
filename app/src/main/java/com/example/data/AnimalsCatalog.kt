package com.example.data

/**
 * Section 9: Complete Animated 3D/Illustrated Animals, Birds, Aquatic & Insects Catalog (ক–চ).
 * Every creature includes habitat placement (GROUND, WATER, SKY, PERCH, WALL_WEB) and
 * Bengali/English auto-detection keywords.
 */
object AnimalsCatalog {

    enum class AnimalCategory(val labelBn: String) {
        DOMESTIC("গৃহপালিত পশু"),
        WILD("বন্য পশু"),
        COMMON_BIRDS("সাধারণ পাখি"),
        LARGE_NOCTURNAL_BIRDS("বড় ও রাতের পাখি"),
        AQUATIC("জলজ প্রাণী"),
        INSECTS("পোকামাকড়")
    }

    enum class AnimalHabitat {
        GROUND,
        WATER,
        SKY,
        PERCH,
        WALL_WEB
    }

    data class AnimalItem(
        val key: String,
        val labelBn: String,
        val category: AnimalCategory,
        val habitat: AnimalHabitat,
        val primaryHex: Int,
        val accentHex: Int,
        val keywords: List<String>
    )

    val ALL_ANIMALS: List<AnimalItem> = listOf(
        // ক) গৃহপালিত ও খামারের পশু
        AnimalItem("cow", "গরু/ষাঁড়/গাভী", AnimalCategory.DOMESTIC, AnimalHabitat.GROUND, 0xFF92400E.toInt(), 0xFFFEF3C7.toInt(),
            listOf("গরু", "গাভী", "ষাঁড়", "ষাঁড়", "বাছুর", "গবাদি", "cow", "bull", "calf", "ox")),
        AnimalItem("buffalo", "মহিষ", AnimalCategory.DOMESTIC, AnimalHabitat.GROUND, 0xFF334155.toInt(), 0xFF94A3B8.toInt(),
            listOf("মহিষ", "buffalo")),
        AnimalItem("goat", "ছাগল", AnimalCategory.DOMESTIC, AnimalHabitat.GROUND, 0xFFE5E7EB.toInt(), 0xFF78350F.toInt(),
            listOf("ছাগল", "পাঠা", "ছাগী", "ছাগলছানা", "goat")),
        AnimalItem("sheep", "ভেড়া", AnimalCategory.DOMESTIC, AnimalHabitat.GROUND, 0xFFF8FAFC.toInt(), 0xFF64748B.toInt(),
            listOf("ভেড়া", "ভেড়া", "sheep")),
        AnimalItem("horse", "ঘোড়া", AnimalCategory.DOMESTIC, AnimalHabitat.GROUND, 0xFF78350F.toInt(), 0xFFFEF3C7.toInt(),
            listOf("ঘোড়া", "ঘোড়া", "টাট্টু", "horse")),
        AnimalItem("dog", "কুকুর", AnimalCategory.DOMESTIC, AnimalHabitat.GROUND, 0xFFB45309.toInt(), 0xFF451A03.toInt(),
            listOf("কুকুর", "ঘেউ", "পাহারাদার কুকুর", "কুকুরছানা", "dog", "puppy")),
        AnimalItem("cat", "বিড়াল", AnimalCategory.DOMESTIC, AnimalHabitat.GROUND, 0xFFF59E0B.toInt(), 0xFFFFFFFF.toInt(),
            listOf("বিড়াল", "বিড়াল", "ম্যাও", "cat", "kitten")),
        AnimalItem("rabbit", "খরগোশ", AnimalCategory.DOMESTIC, AnimalHabitat.GROUND, 0xFFF8FAFC.toInt(), 0xFFFDA4AF.toInt(),
            listOf("খরগোশ", "rabbit", "bunny")),
        AnimalItem("donkey", "গাধা", AnimalCategory.DOMESTIC, AnimalHabitat.GROUND, 0xFF64748B.toInt(), 0xFFCBD5E1.toInt(),
            listOf("গাধা", "donkey")),

        // খ) বন্য পশু
        AnimalItem("tiger", "রয়েল বেঙ্গল টাইগার", AnimalCategory.WILD, AnimalHabitat.GROUND, 0xFFF97316.toInt(), 0xFF0F172A.toInt(),
            listOf("বাঘ", "টাইগার", "রয়েল বেঙ্গল", "রয়েল বেঙ্গল", "সুন্দরবন", "tiger")),
        AnimalItem("lion", "সিংহ", AnimalCategory.WILD, AnimalHabitat.GROUND, 0xFFD97706.toInt(), 0xFF78350F.toInt(),
            listOf("সিংহ", "lion")),
        AnimalItem("elephant", "হাতি", AnimalCategory.WILD, AnimalHabitat.GROUND, 0xFF64748B.toInt(), 0xFFF8FAFC.toInt(),
            listOf("হাতি", "elephant")),
        AnimalItem("giraffe", "জিরাফ", AnimalCategory.WILD, AnimalHabitat.GROUND, 0xFFFACC15.toInt(), 0xFF92400E.toInt(),
            listOf("জিরাফ", "giraffe")),
        AnimalItem("monkey", "বানর/হনুমান", AnimalCategory.WILD, AnimalHabitat.PERCH, 0xFF92400E.toInt(), 0xFFFCD34D.toInt(),
            listOf("বানর", "হনুমান", "monkey", "langur")),
        AnimalItem("fox", "শিয়াল", AnimalCategory.WILD, AnimalHabitat.GROUND, 0xFFEA580C.toInt(), 0xFFFFFFFF.toInt(),
            listOf("শিয়াল", "শিয়াল", "খেঁকশিয়াল", "খেঁকশিয়াল", "fox")),
        AnimalItem("deer", "চিত্রা হরিণ", AnimalCategory.WILD, AnimalHabitat.GROUND, 0xFFC2410C.toInt(), 0xFFFFFFFF.toInt(),
            listOf("হরিণ", "চিত্রা হরিণ", "deer")),
        AnimalItem("bear", "ভালুক", AnimalCategory.WILD, AnimalHabitat.GROUND, 0xFF451A03.toInt(), 0xFF78350F.toInt(),
            listOf("ভালুক", "ভাল্লুক", "bear")),
        AnimalItem("wolf", "নেকড়ে", AnimalCategory.WILD, AnimalHabitat.GROUND, 0xFF475569.toInt(), 0xFFE2E8F0.toInt(),
            listOf("নেকড়ে", "নেকড়ে", "wolf")),
        AnimalItem("boar", "বন্য শূকর", AnimalCategory.WILD, AnimalHabitat.GROUND, 0xFF57534E.toInt(), 0xFFFDE68A.toInt(),
            listOf("শূকর", "বন্য শূকর", "boar")),
        AnimalItem("snake", "সাপ/গোখরা/অজগর", AnimalCategory.WILD, AnimalHabitat.GROUND, 0xFF15803D.toInt(), 0xFFFACC15.toInt(),
            listOf("সাপ", "গোখরা", "কোবরা", "অজগর", "snake", "cobra", "python")),
        AnimalItem("mongoose", "বেজি", AnimalCategory.WILD, AnimalHabitat.GROUND, 0xFF78350F.toInt(), 0xFFD97706.toInt(),
            listOf("বেজি", "mongoose")),
        AnimalItem("squirrel", "কাঠবিড়ালি", AnimalCategory.WILD, AnimalHabitat.PERCH, 0xFFB45309.toInt(), 0xFFFEF3C7.toInt(),
            listOf("কাঠবিড়ালি", "কাঠবিড়ালি", "squirrel")),
        AnimalItem("rat", "ইঁদুর", AnimalCategory.WILD, AnimalHabitat.GROUND, 0xFF64748B.toInt(), 0xFFF43F5E.toInt(),
            listOf("ইঁদুর", "ইদুর", "rat", "mouse")),
        AnimalItem("bat", "বাদুড়", AnimalCategory.WILD, AnimalHabitat.SKY, 0xFF1E293B.toInt(), 0xFF94A3B8.toInt(),
            listOf("বাদুড়", "বাদুড়", "ভৌতিক", "bat")),

        // গ) গৃহপালিত ও সাধারণ পাখি
        AnimalItem("chicken", "মোরগ ও মুরগি", AnimalCategory.COMMON_BIRDS, AnimalHabitat.GROUND, 0xFFEA580C.toInt(), 0xFFDC2626.toInt(),
            listOf("মুরগি", "মোরগ", "মুরগির বাচ্চা", "chicken", "rooster", "hen")),
        AnimalItem("duck", "হাঁস/রাজহাঁস", AnimalCategory.COMMON_BIRDS, AnimalHabitat.WATER, 0xFFFFFFFF.toInt(), 0xFFF97316.toInt(),
            listOf("হাঁস", "পাতিহাঁস", "রাজহাঁস", "duck", "swan")),
        AnimalItem("pigeon", "কবুতর", AnimalCategory.COMMON_BIRDS, AnimalHabitat.SKY, 0xFFCBD5E1.toInt(), 0xFF0284C7.toInt(),
            listOf("কবুতর", "পায়রা", "পায়রা", "pigeon", "dove")),
        AnimalItem("crow", "কাক", AnimalCategory.COMMON_BIRDS, AnimalHabitat.SKY, 0xFF0F172A.toInt(), 0xFF475569.toInt(),
            listOf("কাক", "দাঁড়কাক", "পাতিকাক", "কা-কা", "crow")),
        AnimalItem("sparrow", "চড়ুই/শালিক/টুনটুনি", AnimalCategory.COMMON_BIRDS, AnimalHabitat.SKY, 0xFFB45309.toInt(), 0xFFFEF3C7.toInt(),
            listOf("চড়ুই", "চড়ুই", "শালিক", "টুনটুনি", "বুলবুলি", "পাখি", "sparrow", "bird")),
        AnimalItem("doel", "দোয়েল পাখি", AnimalCategory.COMMON_BIRDS, AnimalHabitat.PERCH, 0xFF0F172A.toInt(), 0xFFFFFFFF.toInt(),
            listOf("দোয়েল", "দোয়েল", "জাতীয় পাখি", "doel")),
        AnimalItem("parrot", "টিয়া/ময়না/ঘুঘু", AnimalCategory.COMMON_BIRDS, AnimalHabitat.PERCH, 0xFF16A34A.toInt(), 0xFFEF4444.toInt(),
            listOf("টিয়া", "টিয়া", "ময়না", "ময়না", "ঘুঘু", "parrot")),
        AnimalItem("egret", "সাদা বক", AnimalCategory.COMMON_BIRDS, AnimalHabitat.WATER, 0xFFF8FAFC.toInt(), 0xFFFACC15.toInt(),
            listOf("বক", "সাদা বক", "egret", "heron")),
        AnimalItem("kingfisher", "মাছরাঙা", AnimalCategory.COMMON_BIRDS, AnimalHabitat.PERCH, 0xFF0EA5E9.toInt(), 0xFFF97316.toInt(),
            listOf("মাছরাঙা", "কাঠঠোকরা", "কোকিল", "kingfisher", "cuckoo")),

        // ঘ) বড় ও শিকারি/রাতের পাখি
        AnimalItem("eagle", "ঈগল/চিল/বাজপাখি", AnimalCategory.LARGE_NOCTURNAL_BIRDS, AnimalHabitat.SKY, 0xFF78350F.toInt(), 0xFFFDE047.toInt(),
            listOf("ঈগল", "চিল", "বাজপাখি", "eagle", "hawk", "kite")),
        AnimalItem("vulture", "শকুন", AnimalCategory.LARGE_NOCTURNAL_BIRDS, AnimalHabitat.SKY, 0xFF334155.toInt(), 0xFFFDA4AF.toInt(),
            listOf("শকুন", "vulture")),
        AnimalItem("owl", "পেঁচা", AnimalCategory.LARGE_NOCTURNAL_BIRDS, AnimalHabitat.PERCH, 0xFF78350F.toInt(), 0xFFFACC15.toInt(),
            listOf("পেঁচা", "প্যাঁচা", "owl")),
        AnimalItem("peacock", "ময়ূর", AnimalCategory.LARGE_NOCTURNAL_BIRDS, AnimalHabitat.GROUND, 0xFF0284C7.toInt(), 0xFF10B981.toInt(),
            listOf("ময়ূর", "ময়ূর", "পেখম", "সারস", "peacock", "crane")),

        // ঙ) জলজ প্রাণী ও সরীসৃপ
        AnimalItem("fish", "মাছ (রুই/ইলিশ/চিংড়ি)", AnimalCategory.AQUATIC, AnimalHabitat.WATER, 0xFF38BDF8.toInt(), 0xFFF43F5E.toInt(),
            listOf("মাছ", "রুই", "কাতলা", "ইলিশ", "চিংড়ি", "চিংড়ি", "অ্যাকুরিয়াম", "fish", "hilsa", "shrimp")),
        AnimalItem("crocodile", "কুমির", AnimalCategory.AQUATIC, AnimalHabitat.WATER, 0xFF166534.toInt(), 0xFF4ADE80.toInt(),
            listOf("কুমির", "crocodile", "alligator")),
        AnimalItem("turtle", "কচ্ছপ", AnimalCategory.AQUATIC, AnimalHabitat.WATER, 0xFF15803D.toInt(), 0xFFD97706.toInt(),
            listOf("কচ্ছপ", "turtle", "tortoise")),
        AnimalItem("frog", "ব্যাঙ", AnimalCategory.AQUATIC, AnimalHabitat.GROUND, 0xFF22C55E.toInt(), 0xFFFEF08A.toInt(),
            listOf("ব্যাঙ", "কুনোব্যাঙ", "বৃষ্টিতে ব্যাঙ", "frog", "toad")),
        AnimalItem("crab", "কাঁকড়া", AnimalCategory.AQUATIC, AnimalHabitat.GROUND, 0xFFDC2626.toInt(), 0xFFFB923C.toInt(),
            listOf("কাঁকড়া", "কাঁকড়া", "crab")),
        AnimalItem("snail", "শামুক", AnimalCategory.AQUATIC, AnimalHabitat.GROUND, 0xFF92400E.toInt(), 0xFFFDE68A.toInt(),
            listOf("শামুক", "snail")),

        // চ) পোকামাকড় ও কীটপতঙ্গ
        AnimalItem("butterfly", "প্রজাপতি", AnimalCategory.INSECTS, AnimalHabitat.SKY, 0xFFEC4899.toInt(), 0xFFFDE047.toInt(),
            listOf("প্রজাপতি", "butterfly")),
        AnimalItem("bee", "মৌমাছি/ভিমরুল", AnimalCategory.INSECTS, AnimalHabitat.SKY, 0xFFFACC15.toInt(), 0xFF0F172A.toInt(),
            listOf("মৌমাছি", "ভিমরুল", "মৌচাক", "bee", "honeybee", "wasp")),
        AnimalItem("mosquito_fly", "মশা ও মাছি", AnimalCategory.INSECTS, AnimalHabitat.SKY, 0xFF1E293B.toInt(), 0xFF94A3B8.toInt(),
            listOf("মশা", "মাছি", "ভনভন", "ডেঙ্গু", "mosquito", "housefly", "fly")),
        AnimalItem("cockroach", "তেলাপোকা/আরশোলা", AnimalCategory.INSECTS, AnimalHabitat.WALL_WEB, 0xFF78350F.toInt(), 0xFF451A03.toInt(),
            listOf("তেলাপোকা", "আরশোলা", "cockroach")),
        AnimalItem("lizard", "টিকটিকি", AnimalCategory.INSECTS, AnimalHabitat.WALL_WEB, 0xFFD6D3D1.toInt(), 0xFF78716C.toInt(),
            listOf("টিকটিকি", "lizard", "gecko")),
        AnimalItem("ants", "পিঁপড়ার সারি", AnimalCategory.INSECTS, AnimalHabitat.GROUND, 0xFFDC2626.toInt(), 0xFF0F172A.toInt(),
            listOf("পিঁপড়া", "পিঁপড়া", "পিপড়া", "ant", "ants")),
        AnimalItem("grasshopper", "ঘাসফড়িং/ঝিঁঝিঁ পোকা", AnimalCategory.INSECTS, AnimalHabitat.GROUND, 0xFF65A30D.toInt(), 0xFFD9F99D.toInt(),
            listOf("ফড়িং", "ফড়িং", "ঘাসফড়িং", "ঝিঁঝিঁ", "grasshopper", "cricket")),
        AnimalItem("firefly", "জোনাকি পোকা", AnimalCategory.INSECTS, AnimalHabitat.SKY, 0xFFFDE047.toInt(), 0xFF16A34A.toInt(),
            listOf("জোনাকি", "firefly")),
        AnimalItem("spider", "মাকড়সা ও জাল", AnimalCategory.INSECTS, AnimalHabitat.WALL_WEB, 0xFF0F172A.toInt(), 0xFFCBD5E1.toInt(),
            listOf("মাকড়সা", "মাকড়সা", "জাল", "পরিত্যক্ত", "spider", "web")),
        AnimalItem("worm_leech", "কেঁচো ও জোঁক", AnimalCategory.INSECTS, AnimalHabitat.GROUND, 0xFF9F1239.toInt(), 0xFFFDA4AF.toInt(),
            listOf("কেঁচো", "জোঁক", "worm", "leech"))
    )

    fun findByKey(key: String): AnimalItem? =
        if (key.isBlank()) null else ALL_ANIMALS.firstOrNull { it.key.equals(key, ignoreCase = true) }

    fun matchAnimals(text: String, maxResults: Int = 2): List<AnimalItem> {
        if (text.isBlank()) return emptyList()
        val lower = text.lowercase()
        return ALL_ANIMALS.mapNotNull { item ->
            val bestLen = item.keywords
                .filter { kw ->
                    if (kw.any { it in '\u0980'..'\u09FF' } || kw.contains(' ')) lower.contains(kw.lowercase())
                    else BengaliKeywordMatcher.containsSmartWord(lower, kw.lowercase())
                }
                .maxOfOrNull { it.length }
            if (bestLen != null && bestLen > 0) item to bestLen else null
        }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(maxResults)
    }
}
