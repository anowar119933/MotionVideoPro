package com.example.data

/**
 * Divisions 4–8 of Bangladesh:
 * 4. খুলনা বিভাগ (10 districts)
 * 5. বরিশাল বিভাগ (6 districts)
 * 6. সিলেট বিভাগ (4 districts)
 * 7. রংপুর বিভাগ (8 districts)
 * 8. ময়মনসিংহ বিভাগ (4 districts)
 * Contains every single upazila, thana & metropolitan thana verbatim.
 */
object BangladeshGeoRegistryB {

    val divisions: List<BdDivisionEntry> = listOf(
        // ==================== ৪. খুলনা বিভাগ (১০টি জেলা) ====================
        BdDivisionEntry(
            id = "khulna",
            numberBn = "৪",
            nameBn = "খুলনা",
            nameEn = "Khulna",
            taglineBn = "সুন্দরবন ও ১০ জেলা",
            centerX = 0.31f,
            centerY = 0.72f,
            colorHex = 0xFF047857.toInt(),
            accentHex = 0xFFFDE047.toInt(),
            aliases = listOf("খুলনা বিভাগ", "khulna division", "sundarbans"),
            districts = listOf(
                BdDistrictEntry(
                    id = "khulna",
                    nameBn = "খুলনা",
                    nameEn = "Khulna",
                    divisionId = "khulna",
                    x = 0.34f,
                    y = 0.74f,
                    isMetroCity = true,
                    thanas = listOf("বটিয়াঘাটা", "দাকোপ", "ডুমুরিয়া", "দিঘলিয়া", "কয়রা", "পাইকগাছা", "ফুলতলা", "রূপসা", "তেরখাদা"),
                    metroThanas = listOf(
                        "খুলনা সদর", "সোনাডাঙ্গা", "খালিশপুর", "দৌলতপুর",
                        "খানজাহান আলী", "লবণচরা", "হরিণটানা", "আড়ংঘাটা"
                    ),
                    aliases = listOf("khulna")
                ),
                BdDistrictEntry(
                    id = "jashore",
                    nameBn = "যশোর",
                    nameEn = "Jashore",
                    divisionId = "khulna",
                    x = 0.28f,
                    y = 0.64f,
                    thanas = listOf(
                        "যশোর সদর", "অভয়নগর", "বাঘারপাড়া", "চৌগাছা", "ঝিকরগাছা",
                        "কেশবপুর", "মণিরামপুর", "শার্শা", "বেনাপোল পোর্ট"
                    ),
                    aliases = listOf("বেনাপোল", "jessore", "jashore", "benapole")
                ),
                BdDistrictEntry(
                    id = "satkhira",
                    nameBn = "সাতক্ষীরা",
                    nameEn = "Satkhira",
                    divisionId = "khulna",
                    x = 0.25f,
                    y = 0.75f,
                    thanas = listOf(
                        "সাতক্ষীরা সদর", "আশাশুনি", "দেবহাটা", "কলারোয়া", "কালীগঞ্জ",
                        "শ্যামনগর", "তালা", "পাটকেলঘাটা"
                    ),
                    aliases = listOf("সাতক্ষিরা", "satkhira")
                ),
                BdDistrictEntry(
                    id = "bagerhat",
                    nameBn = "বাগেরহাট",
                    nameEn = "Bagerhat",
                    divisionId = "khulna",
                    x = 0.40f,
                    y = 0.77f,
                    thanas = listOf(
                        "বাগেরহাট সদর", "চিতলমারী", "ফকিরহাট", "কচুয়া", "মোল্লাহাট",
                        "মোংলা", "মোড়েলগঞ্জ", "রামপাল", "শরণখোলা"
                    ),
                    aliases = listOf("bagerhat", "mongla")
                ),
                BdDistrictEntry(
                    id = "kushtia",
                    nameBn = "কুষ্টিয়া",
                    nameEn = "Kushtia",
                    divisionId = "khulna",
                    x = 0.27f,
                    y = 0.54f,
                    thanas = listOf(
                        "কুষ্টিয়া সদর", "ভেড়ামারা", "দৌলতপুর", "খোকসা", "কুমারখালী",
                        "মিরপুর", "ইসলামী বিশ্ববিদ্যালয় (ইবি)"
                    ),
                    aliases = listOf("কুষ্টিয়া", "kushtia")
                ),
                BdDistrictEntry(
                    id = "jhenaidah",
                    nameBn = "ঝিনাইদহ",
                    nameEn = "Jhenaidah",
                    divisionId = "khulna",
                    x = 0.28f,
                    y = 0.59f,
                    thanas = listOf("ঝিনাইদহ সদর", "হরিণাকুণ্ডু", "কালীগঞ্জ", "কোটচাঁদপুর", "মহেশপুর", "শৈলকুপা"),
                    aliases = listOf("jhenaidah", "jhinaidah")
                ),
                BdDistrictEntry(
                    id = "chuadanga",
                    nameBn = "চুয়াডাঙ্গা",
                    nameEn = "Chuadanga",
                    divisionId = "khulna",
                    x = 0.21f,
                    y = 0.57f,
                    thanas = listOf("চুয়াডাঙ্গা সদর", "আলমডাঙ্গা", "দামুড়হুদা", "জীবননগর", "দর্শনা"),
                    aliases = listOf("চুয়াডাঙ্গা", "chuadanga")
                ),
                BdDistrictEntry(
                    id = "meherpur",
                    nameBn = "মেহেরপুর",
                    nameEn = "Meherpur",
                    divisionId = "khulna",
                    x = 0.18f,
                    y = 0.53f,
                    thanas = listOf("মেহেরপুর সদর", "গাংনী", "মুজিবনগর"),
                    aliases = listOf("meherpur")
                ),
                BdDistrictEntry(
                    id = "magura",
                    nameBn = "মাগুরা",
                    nameEn = "Magura",
                    divisionId = "khulna",
                    x = 0.34f,
                    y = 0.59f,
                    thanas = listOf("মাগুরা সদর", "মহম্মদপুর", "শালিখা", "শ্রীপুর"),
                    aliases = listOf("magura")
                ),
                BdDistrictEntry(
                    id = "narail",
                    nameBn = "নড়াইল",
                    nameEn = "Narail",
                    divisionId = "khulna",
                    x = 0.36f,
                    y = 0.65f,
                    thanas = listOf("নড়াইল সদর", "কালিয়া", "লোহাগড়া", "নড়াগাতী"),
                    aliases = listOf("নড়াইল", "narail")
                )
            )
        ),

        // ==================== ৫. বরিশাল বিভাগ (৬টি জেলা) ====================
        BdDivisionEntry(
            id = "barishal",
            numberBn = "৫",
            nameBn = "বরিশাল",
            nameEn = "Barishal",
            taglineBn = "নদীমাতৃক ৬ জেলা",
            centerX = 0.50f,
            centerY = 0.75f,
            colorHex = 0xFF0369A1.toInt(),
            accentHex = 0xFF34D399.toInt(),
            aliases = listOf("বরিশাল বিভাগ", "barisal", "barishal division"),
            districts = listOf(
                BdDistrictEntry(
                    id = "barishal",
                    nameBn = "বরিশাল",
                    nameEn = "Barishal",
                    divisionId = "barishal",
                    x = 0.49f,
                    y = 0.72f,
                    isMetroCity = true,
                    thanas = listOf(
                        "আগৈলঝাড়া", "বাবুগঞ্জ", "বাকেরগঞ্জ", "বানারীপাড়া", "গৌরনদী",
                        "হিজলা", "মেহেন্দিগঞ্জ", "কাজীরহাট", "মুলাদী", "উজিরপুর"
                    ),
                    metroThanas = listOf("কোতোয়ালী মডেল", "এয়ারপোর্ট", "কাউনিয়া", "বন্দর"),
                    aliases = listOf("barisal", "barishal")
                ),
                BdDistrictEntry(
                    id = "patuakhali",
                    nameBn = "পটুয়াখালী",
                    nameEn = "Patuakhali",
                    divisionId = "barishal",
                    x = 0.49f,
                    y = 0.81f,
                    thanas = listOf(
                        "পটুয়াখালী সদর", "বাউফল", "দশমিনা", "গলাচিপা", "কলাপাড়া",
                        "মহিপুর", "মির্জাগঞ্জ", "রাঙ্গাবালী", "দুমকি"
                    ),
                    aliases = listOf("পটুয়াখালী", "কুয়াকাটা", "patuakhali", "kuakata")
                ),
                BdDistrictEntry(
                    id = "bhola",
                    nameBn = "ভোলা",
                    nameEn = "Bhola",
                    divisionId = "barishal",
                    x = 0.56f,
                    y = 0.77f,
                    thanas = listOf(
                        "ভোলা সদর", "বোরহানউদ্দিন", "চরফ্যাশন", "দুলারহাট", "শশীভূষণ",
                        "দক্ষিণ আইচা", "দৌলতখান", "লালমোহন", "মনপুরা", "তজুমদ্দিন"
                    ),
                    aliases = listOf("bhola")
                ),
                BdDistrictEntry(
                    id = "pirojpur",
                    nameBn = "পিরোজপুর",
                    nameEn = "Pirojpur",
                    divisionId = "barishal",
                    x = 0.43f,
                    y = 0.74f,
                    thanas = listOf(
                        "পিরোজপুর সদর", "ভান্ডারিয়া", "কাউখালী", "মঠবাড়িয়া", "নাজিরপুর",
                        "নেছারাবাদ (স্বরূপকাঠি)", "ইন্দুরকানী"
                    ),
                    aliases = listOf("pirojpur")
                ),
                BdDistrictEntry(
                    id = "barguna",
                    nameBn = "বরগুনা",
                    nameEn = "Barguna",
                    divisionId = "barishal",
                    x = 0.44f,
                    y = 0.82f,
                    thanas = listOf("বরগুনা সদর", "আমতলী", "বামনা", "বেতাগী", "পাথরঘাটা", "তালতলী"),
                    aliases = listOf("barguna")
                ),
                BdDistrictEntry(
                    id = "jhalokathi",
                    nameBn = "ঝালকাঠি",
                    nameEn = "Jhalokathi",
                    divisionId = "barishal",
                    x = 0.46f,
                    y = 0.76f,
                    thanas = listOf("ঝালকাঠি সদর", "কাঁঠালিয়া", "নলছিটি", "রাজাপুর"),
                    aliases = listOf("ঝালকাঠী", "jhalokati", "jhalokathi")
                )
            )
        ),

        // ==================== ৬. সিলেট বিভাগ (৪টি জেলা) ====================
        BdDivisionEntry(
            id = "sylhet",
            numberBn = "৬",
            nameBn = "সিলেট",
            nameEn = "Sylhet",
            taglineBn = "চায়ের দেশ ও ৪ জেলা",
            centerX = 0.74f,
            centerY = 0.34f,
            colorHex = 0xFF15803D.toInt(),
            accentHex = 0xFFA3E635.toInt(),
            aliases = listOf("সিলেট বিভাগ", "sylhet division"),
            districts = listOf(
                BdDistrictEntry(
                    id = "sylhet",
                    nameBn = "সিলেট",
                    nameEn = "Sylhet",
                    divisionId = "sylhet",
                    x = 0.78f,
                    y = 0.31f,
                    isMetroCity = true,
                    thanas = listOf(
                        "বালাগঞ্জ", "বিয়ানীবাজার", "বিশ্বনাথ", "কোম্পানীগঞ্জ", "ফেঞ্চুগঞ্জ",
                        "গোলাপগঞ্জ", "গোয়াইনঘাট", "জৈন্তাপুর", "কানাইঘাট", "জকিগঞ্জ",
                        "ওসমানীনগর"
                    ),
                    metroThanas = listOf("কোতোয়ালী", "জালালাবাদ", "বিমানবন্দর", "দক্ষিণ সুরমা", "শাহপরান", "মোগলাবাজার"),
                    aliases = listOf("জাফলং", "sylhet")
                ),
                BdDistrictEntry(
                    id = "sunamganj",
                    nameBn = "সুনামগঞ্জ",
                    nameEn = "Sunamganj",
                    divisionId = "sylhet",
                    x = 0.67f,
                    y = 0.30f,
                    thanas = listOf(
                        "সুনামগঞ্জ সদর", "বিশ্বম্ভরপুর", "ছাতক", "শান্তিগঞ্জ", "দিরাই",
                        "ধর্মপাশা", "দোয়ারাবাজার", "জগন্নাথপুর", "জামালগঞ্জ", "তাহিরপুর",
                        "শাল্লা", "মধ্যনগর"
                    ),
                    aliases = listOf("sunamganj")
                ),
                BdDistrictEntry(
                    id = "moulvibazar",
                    nameBn = "মৌলভীবাজার",
                    nameEn = "Moulvibazar",
                    divisionId = "sylhet",
                    x = 0.76f,
                    y = 0.40f,
                    thanas = listOf("মৌলভীবাজার সদর", "বড়লেখা", "জুড়ী", "কমলগঞ্জ", "কুলাউড়া", "রাজনগর", "শ্রীমঙ্গল"),
                    aliases = listOf("moulvibazar", "sreemangal")
                ),
                BdDistrictEntry(
                    id = "habiganj",
                    nameBn = "হবিগঞ্জ",
                    nameEn = "Habiganj",
                    divisionId = "sylhet",
                    x = 0.67f,
                    y = 0.41f,
                    thanas = listOf(
                        "হবিগঞ্জ সদর", "আজমিরীগঞ্জ", "বাহুবল", "বানিয়াচং", "চুনারুঘাট",
                        "লাখাই", "মাধবপুর", "নবীগঞ্জ", "শায়েস্তাগঞ্জ"
                    ),
                    aliases = listOf("habiganj")
                )
            )
        ),

        // ==================== ৭. রংপুর বিভাগ (৮টি জেলা) ====================
        BdDivisionEntry(
            id = "rangpur",
            numberBn = "৭",
            nameBn = "রংপুর",
            nameEn = "Rangpur",
            taglineBn = "উত্তরাঞ্চল ও ৮ জেলা",
            centerX = 0.30f,
            centerY = 0.16f,
            colorHex = 0xFF4F46E5.toInt(),
            accentHex = 0xFFFBBF24.toInt(),
            aliases = listOf("রংপুর বিভাগ", "rangpur division"),
            districts = listOf(
                BdDistrictEntry(
                    id = "rangpur",
                    nameBn = "রংপুর",
                    nameEn = "Rangpur",
                    divisionId = "rangpur",
                    x = 0.33f,
                    y = 0.19f,
                    isMetroCity = true,
                    thanas = listOf("বদরগঞ্জ", "গংগাচড়া", "কাউনিয়া", "মিঠাপুকুর", "পীরগাছা", "পীরগঞ্জ", "তারাগঞ্জ"),
                    metroThanas = listOf("কোতোয়ালী", "তাজহাট", "মাহিগঞ্জ", "হারাগাছ", "পরশুরাম", "হাজীরহাট"),
                    aliases = listOf("rangpur")
                ),
                BdDistrictEntry(
                    id = "dinajpur",
                    nameBn = "দিনাজপুর",
                    nameEn = "Dinajpur",
                    divisionId = "rangpur",
                    x = 0.24f,
                    y = 0.20f,
                    thanas = listOf(
                        "দিনাজপুর সদর", "বিরামপুর", "বীরগঞ্জ", "বিরল", "বোচাগঞ্জ",
                        "চিরিরবন্দর", "ফুলবাড়ী", "ঘোড়াঘাট", "হাকিমপুর", "কাহারোল",
                        "খানসামা", "নবাবগঞ্জ", "পার্বতীপুর"
                    ),
                    aliases = listOf("dinajpur")
                ),
                BdDistrictEntry(
                    id = "kurigram",
                    nameBn = "কুড়িগ্রাম",
                    nameEn = "Kurigram",
                    divisionId = "rangpur",
                    x = 0.41f,
                    y = 0.18f,
                    thanas = listOf(
                        "কুড়িগ্রাম সদর", "উলিপুর", "চিলমারী", "নাগেশ্বরী", "ভুরুঙ্গামারী",
                        "ফুলবাড়ী", "রাজারহাট", "রৌমারী", "চর রাজিবপুর", "ঢুষমারা",
                        "কচাকাটা"
                    ),
                    aliases = listOf("কুড়িগ্রাম", "kurigram")
                ),
                BdDistrictEntry(
                    id = "gaibandha",
                    nameBn = "গাইবান্ধা",
                    nameEn = "Gaibandha",
                    divisionId = "rangpur",
                    x = 0.37f,
                    y = 0.26f,
                    thanas = listOf("গাইবান্ধা সদর", "ফুলছড়ি", "গোবিন্দগঞ্জ", "পলাশবাড়ী", "সাদুল্লাপুর", "সাঘাটা", "সুন্দরগঞ্জ"),
                    aliases = listOf("gaibandha")
                ),
                BdDistrictEntry(
                    id = "nilphamari",
                    nameBn = "নীলফামারী",
                    nameEn = "Nilphamari",
                    divisionId = "rangpur",
                    x = 0.27f,
                    y = 0.12f,
                    thanas = listOf("নীলফামারী সদর", "ডিমলা", "ডোমার", "জলঢাকা", "কিশোরগঞ্জ", "সৈয়দপুর"),
                    aliases = listOf("নীলফামারি", "nilphamari", "saidpur")
                ),
                BdDistrictEntry(
                    id = "lalmonirhat",
                    nameBn = "লালমনিরহাট",
                    nameEn = "Lalmonirhat",
                    divisionId = "rangpur",
                    x = 0.35f,
                    y = 0.13f,
                    thanas = listOf("লালমনিরহাট সদর", "আদিতমারী", "হাতীবান্ধা", "কালীগঞ্জ", "পাটগ্রাম"),
                    aliases = listOf("lalmonirhat")
                ),
                BdDistrictEntry(
                    id = "thakurgaon",
                    nameBn = "ঠাকুরগাঁও",
                    nameEn = "Thakurgaon",
                    divisionId = "rangpur",
                    x = 0.18f,
                    y = 0.14f,
                    thanas = listOf("ঠাকুরগাঁও সদর", "বালিয়াডাঙ্গী", "হরিপুর", "পীরগঞ্জ", "রাণীশংকৈল", "রুহিয়া", "ভুল্লী"),
                    aliases = listOf("ঠাকুরগাও", "thakurgaon")
                ),
                BdDistrictEntry(
                    id = "panchagarh",
                    nameBn = "পঞ্চগড়",
                    nameEn = "Panchagarh",
                    divisionId = "rangpur",
                    x = 0.20f,
                    y = 0.08f,
                    thanas = listOf("পঞ্চগড় সদর", "আটোয়ারী", "বোদা", "দেবীগঞ্জ", "তেঁতুলিয়া"),
                    aliases = listOf("পঞ্চগড়", "panchagarh", "tetulia")
                )
            )
        ),

        // ==================== ৮. ময়মনসিংহ বিভাগ (৪টি জেলা) ====================
        BdDivisionEntry(
            id = "mymensingh",
            numberBn = "৮",
            nameBn = "ময়মনসিংহ",
            nameEn = "Mymensingh",
            taglineBn = "ব্রহ্মপুত্র ও ৪ জেলা",
            centerX = 0.50f,
            centerY = 0.33f,
            colorHex = 0xFF9333EA.toInt(),
            accentHex = 0xFF22D3EE.toInt(),
            aliases = listOf("ময়মনসিংহ", "ময়মনসিংহ বিভাগ", "mymensingh"),
            districts = listOf(
                BdDistrictEntry(
                    id = "mymensingh",
                    nameBn = "ময়মনসিংহ",
                    nameEn = "Mymensingh",
                    divisionId = "mymensingh",
                    x = 0.51f,
                    y = 0.36f,
                    isMetroCity = true,
                    thanas = listOf(
                        "ময়মনসিংহ সদর (কোতোয়ালী)", "ভালুকা", "ত্রিশাল", "হালুয়াঘাট", "মুক্তাগাছা",
                        "ধোবাউড়া", "ফুলবাড়িয়া", "গফরগাঁও", "পাগলা", "গৌরীপুর",
                        "ঈশ্বরগঞ্জ", "নান্দাইল", "ফুলপুর", "তারাকান্দা"
                    ),
                    aliases = listOf("ময়মনসিংহ", "mymensingh")
                ),
                BdDistrictEntry(
                    id = "jamalpur",
                    nameBn = "জামালপুর",
                    nameEn = "Jamalpur",
                    divisionId = "mymensingh",
                    x = 0.43f,
                    y = 0.32f,
                    thanas = listOf("জামালপুর সদর", "বকশীগঞ্জ", "দেওয়ানগঞ্জ", "ইসলামপুর", "মাদারগঞ্জ", "মেলান্দহ", "সরিষাবাড়ী"),
                    aliases = listOf("jamalpur")
                ),
                BdDistrictEntry(
                    id = "netrokona",
                    nameBn = "নেত্রকোণা",
                    nameEn = "Netrokona",
                    divisionId = "mymensingh",
                    x = 0.58f,
                    y = 0.32f,
                    thanas = listOf(
                        "নেত্রকোণা সদর", "আটপাড়া", "বারহাট্টা", "দুর্গাপুর", "খালিয়াজুরী",
                        "কলমাকান্দা", "কেন্দুয়া", "মদন", "মোহনগঞ্জ", "পূর্বধলা"
                    ),
                    aliases = listOf("নেত্রকোনা", "netrokona")
                ),
                BdDistrictEntry(
                    id = "sherpur",
                    nameBn = "শেরপুর",
                    nameEn = "Sherpur",
                    divisionId = "mymensingh",
                    x = 0.47f,
                    y = 0.27f,
                    thanas = listOf("শেরপুর সদর", "ঝিনাইগাতী", "নকলা", "নালিতাবাড়ী", "শ্রীবরদী"),
                    aliases = listOf("sherpur")
                )
            )
        )
    )
}
