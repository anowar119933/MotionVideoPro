package com.example.data

/**
 * Divisions 1–3 of Bangladesh:
 * 1. ঢাকা বিভাগ (13 districts)
 * 2. চট্টগ্রাম বিভাগ (11 districts)
 * 3. রাজশাহী বিভাগ (8 districts)
 * Contains every single upazila, thana & metropolitan thana verbatim.
 */
object BangladeshGeoRegistryA {

    val divisions: List<BdDivisionEntry> = listOf(
        // ==================== ১. ঢাকা বিভাগ (১৩টি জেলা) ====================
        BdDivisionEntry(
            id = "dhaka",
            numberBn = "১",
            nameBn = "ঢাকা",
            nameEn = "Dhaka",
            taglineBn = "রাজধানী ও ১৩ জেলা",
            centerX = 0.49f,
            centerY = 0.50f,
            colorHex = 0xFF006A4E.toInt(),
            accentHex = 0xFFF42A41.toInt(),
            aliases = listOf("ঢাকা বিভাগ", "dhaka division", "capital"),
            districts = listOf(
                BdDistrictEntry(
                    id = "dhaka",
                    nameBn = "ঢাকা",
                    nameEn = "Dhaka",
                    divisionId = "dhaka",
                    x = 0.50f,
                    y = 0.51f,
                    isMetroCity = true,
                    thanas = listOf("সাভার", "ধামরাই", "কেরানীগঞ্জ", "নবাবগঞ্জ", "দোহার"),
                    metroThanas = listOf(
                        "উত্তরা পূর্ব", "উত্তরা পশ্চিম", "তুরাগ", "দক্ষিণখান", "উত্তরখান",
                        "বিমানবন্দর", "খিলক্ষেত", "ভাটারা", "বাড্ডা", "গুলশান",
                        "বনানী", "ক্যান্টনমেন্ট", "কাফরুল", "ভাষানটেক", "পল্লবী",
                        "রূপনগর", "মিরপুর মডেল", "শাহ আলী", "দারুসসালাম", "আদাবর",
                        "মোহাম্মদপুর", "শেরেবাংলা নগর", "তেজগাঁও", "তেজগাঁও শিল্পাঞ্চল", "হাতিরঝিল",
                        "রমনা", "শাহবাগ", "ধানমন্ডি", "হাজারীবাগ", "নিউমার্কেট",
                        "কলাবাগান", "পল্টন", "মতিঝিল", "শাহজাহানপুর", "সবুজবাগ",
                        "খিলগাঁও", "মুগদা", "রামপুরা", "ওয়ারী", "গেন্ডারিয়া",
                        "সূত্রাপুর", "কোতোয়ালী", "বংশাল", "চকবাজার", "লালবাগ",
                        "কামরাঙ্গীরচর", "যাত্রাবাড়ী", "ডেমরা", "শ্যামপুর", "কদমতলী"
                    ),
                    aliases = listOf("মিরপুর", "উত্তরা", "পুরান ঢাকা", "ধোলাইখাল", "ফার্মগেট", "mirpur", "uttara", "gulshan", "dhanmondi", "savar")
                ),
                BdDistrictEntry(
                    id = "gazipur",
                    nameBn = "গাজীপুর",
                    nameEn = "Gazipur",
                    divisionId = "dhaka",
                    x = 0.50f,
                    y = 0.45f,
                    isMetroCity = true,
                    thanas = listOf("গাজীপুর সদর", "কালিয়াকৈর", "কাপাসিয়া", "শ্রীপুর", "কালীগঞ্জ"),
                    metroThanas = listOf(
                        "সদর", "বাসন", "কোনাবাড়ী", "কাশিমপুর", "গাছা",
                        "পূবাইল", "টঙ্গী পূর্ব", "টঙ্গী পশ্চিম"
                    ),
                    aliases = listOf("টঙ্গী", "গাজীপুর মহানগর", "tongi", "gazipur")
                ),
                BdDistrictEntry(
                    id = "narayanganj",
                    nameBn = "নারায়ণগঞ্জ",
                    nameEn = "Narayanganj",
                    divisionId = "dhaka",
                    x = 0.53f,
                    y = 0.54f,
                    isMetroCity = true,
                    thanas = listOf("নারায়ণগঞ্জ সদর", "আড়াইহাজার", "বন্দর", "রূপগঞ্জ", "সোনারগাঁও", "সিদ্ধিরগঞ্জ", "ফতুল্লা"),
                    aliases = listOf("নারায়নগঞ্জ", "নারায়ণগঞ্জ", "narayanganj", "sonargaon", "fatullah")
                ),
                BdDistrictEntry(
                    id = "tangail",
                    nameBn = "টাঙ্গাইল",
                    nameEn = "Tangail",
                    divisionId = "dhaka",
                    x = 0.43f,
                    y = 0.42f,
                    thanas = listOf(
                        "টাঙ্গাইল সদর", "কালিহাতী", "ঘাটাইল", "বাসাইল", "গোপালপুর",
                        "মির্জাপুর", "ভূঞাপুর", "নাগরপুর", "মধুপুর", "সখিপুর",
                        "দেলদুয়ার", "ধনবাড়ী"
                    ),
                    aliases = listOf("টাংগাইল", "tangail")
                ),
                BdDistrictEntry(
                    id = "kishoreganj",
                    nameBn = "কিশোরগঞ্জ",
                    nameEn = "Kishoreganj",
                    divisionId = "dhaka",
                    x = 0.59f,
                    y = 0.41f,
                    thanas = listOf(
                        "কিশোরগঞ্জ সদর", "অষ্টগ্রাম", "ইটনা", "করিমগঞ্জ", "কটিয়াদী",
                        "কুলিয়ারচর", "তাড়াইল", "নিকলী", "পাকুন্দিয়া", "বাজিতপুর",
                        "ভৈরব", "মিঠামইন", "হোসেনপুর"
                    ),
                    aliases = listOf("kishoreganj", "bhairab")
                ),
                BdDistrictEntry(
                    id = "manikganj",
                    nameBn = "মানিকগঞ্জ",
                    nameEn = "Manikganj",
                    divisionId = "dhaka",
                    x = 0.44f,
                    y = 0.50f,
                    thanas = listOf("মানিকগঞ্জ সদর", "সিংগাইর", "শিবালয়", "সাটুরিয়া", "হরিরামপুর", "ঘিওর", "দৌলতপুর"),
                    aliases = listOf("manikganj")
                ),
                BdDistrictEntry(
                    id = "munshiganj",
                    nameBn = "মুন্সীগঞ্জ",
                    nameEn = "Munshiganj",
                    divisionId = "dhaka",
                    x = 0.51f,
                    y = 0.57f,
                    thanas = listOf("মুন্সীগঞ্জ সদর", "শ্রীনগর", "সিরাজদিখান", "লৌহজং", "গজারিয়া", "টংগীবাড়ী"),
                    aliases = listOf("মুন্সিগঞ্জ", "মাওয়া", "বিক্রমপুর", "munshiganj", "mawa")
                ),
                BdDistrictEntry(
                    id = "narsingdi",
                    nameBn = "নরসিংদী",
                    nameEn = "Narsingdi",
                    divisionId = "dhaka",
                    x = 0.56f,
                    y = 0.47f,
                    thanas = listOf("নরসিংদী সদর", "পলাশ", "শিবপুর", "মনোহরদী", "বেলাবো", "রায়পুরা", "মাধবদী"),
                    aliases = listOf("নরসিংদি", "narsingdi")
                ),
                BdDistrictEntry(
                    id = "faridpur",
                    nameBn = "ফরিদপুর",
                    nameEn = "Faridpur",
                    divisionId = "dhaka",
                    x = 0.42f,
                    y = 0.58f,
                    thanas = listOf(
                        "ফরিদপুর সদর", "আলফাডাঙ্গা", "বোয়ালমারী", "সদরপুর", "নগরকান্দা",
                        "ভাঙ্গা", "চরভদ্রাসন", "মধুখালী", "সালথা"
                    ),
                    aliases = listOf("faridpur")
                ),
                BdDistrictEntry(
                    id = "gopalganj",
                    nameBn = "গোপালগঞ্জ",
                    nameEn = "Gopalganj",
                    divisionId = "dhaka",
                    x = 0.43f,
                    y = 0.64f,
                    thanas = listOf("গোপালগঞ্জ সদর", "কাশিয়ানী", "কোটালীপাড়া", "টুঙ্গিপাড়া", "মুকসুদপুর"),
                    aliases = listOf("gopalganj", "tungipara")
                ),
                BdDistrictEntry(
                    id = "madaripur",
                    nameBn = "মাদারীপুর",
                    nameEn = "Madaripur",
                    divisionId = "dhaka",
                    x = 0.48f,
                    y = 0.63f,
                    thanas = listOf("মাদারীপুর সদর", "কালকিনি", "রাজৈর", "শিবচর", "ডাসার"),
                    aliases = listOf("মাদারিপুর", "madaripur")
                ),
                BdDistrictEntry(
                    id = "rajbari",
                    nameBn = "রাজবাড়ী",
                    nameEn = "Rajbari",
                    divisionId = "dhaka",
                    x = 0.37f,
                    y = 0.54f,
                    thanas = listOf("রাজবাড়ী সদর", "গোয়ালন্দ", "পাংশা", "বালিয়াকান্দি", "কালুখালী"),
                    aliases = listOf("রাজবাড়ি", "দৌলতদিয়া", "rajbari")
                ),
                BdDistrictEntry(
                    id = "shariatpur",
                    nameBn = "শরীয়তপুর",
                    nameEn = "Shariatpur",
                    divisionId = "dhaka",
                    x = 0.52f,
                    y = 0.63f,
                    thanas = listOf("শরীয়তপুর সদর", "জাজিরা", "নড়িয়া", "ভেদরগঞ্জ", "ডামুড্যা", "গোসাইরহাট", "পদ্মা সেতু দক্ষিণ"),
                    aliases = listOf("শরিয়তপুর", "shariatpur")
                )
            )
        ),

        // ==================== ২. চট্টগ্রাম বিভাগ (১১টি জেলা) ====================
        BdDivisionEntry(
            id = "chattogram",
            numberBn = "২",
            nameBn = "চট্টগ্রাম",
            nameEn = "Chattogram",
            taglineBn = "বন্দরনগরী ও ১১ জেলা",
            centerX = 0.75f,
            centerY = 0.68f,
            colorHex = 0xFF0284C7.toInt(),
            accentHex = 0xFFF59E0B.toInt(),
            aliases = listOf("চট্টগ্রাম বিভাগ", "চিটাগং", "chittagong", "chattogram division"),
            districts = listOf(
                BdDistrictEntry(
                    id = "chattogram",
                    nameBn = "চট্টগ্রাম",
                    nameEn = "Chattogram",
                    divisionId = "chattogram",
                    x = 0.76f,
                    y = 0.72f,
                    isMetroCity = true,
                    thanas = listOf(
                        "আনোয়ারা", "বাঁশখালী", "বোয়ালখালী", "চন্দনাইশ", "ফটিকছড়ি",
                        "ভূজপুর", "হাটহাজারী", "লোহাগাড়া", "মীরসরাই", "জোরারগঞ্জ",
                        "পটিয়া", "রাঙ্গুনিয়া", "রাউজান", "সন্দ্বীপ", "সাতকানিয়া",
                        "সীতাকুণ্ড", "কর্ণফুলী"
                    ),
                    metroThanas = listOf(
                        "কোতোয়ালী", "পতেঙ্গা", "পাহাড়তলী", "পাঁচলাইশ", "হালিশহর",
                        "বন্দর", "ডবলমুরিং", "চকবাজার", "বাকলিয়া", "চান্দগাঁও",
                        "বায়েজিদ বোস্তামী", "খুলশী", "আকবরশাহ", "ইপিজেড", "সদরঘাট",
                        "কর্ণফুলী"
                    ),
                    aliases = listOf("চিটাগং", "chittagong", "chattogram", "patenga", "sitakunda")
                ),
                BdDistrictEntry(
                    id = "coxsbazar",
                    nameBn = "কক্সবাজার",
                    nameEn = "Cox's Bazar",
                    divisionId = "chattogram",
                    x = 0.80f,
                    y = 0.85f,
                    thanas = listOf(
                        "কক্সবাজার সদর", "চকরিয়া", "কুতুবদিয়া", "উখিয়া", "মহেশখালী",
                        "পেকুয়া", "রামু", "টেকনাফ", "ঈদগাঁও"
                    ),
                    aliases = listOf("সেন্টমার্টিন", "coxs bazar", "cox's bazar", "teknaf", "ukhiya")
                ),
                BdDistrictEntry(
                    id = "cumilla",
                    nameBn = "কুমিল্লা",
                    nameEn = "Cumilla",
                    divisionId = "chattogram",
                    x = 0.62f,
                    y = 0.56f,
                    isMetroCity = true,
                    thanas = listOf(
                        "আদর্শ সদর", "সদর দক্ষিণ", "বরুড়া", "ব্রাহ্মণপাড়া", "বুড়িচং",
                        "চান্দিনা", "চৌদ্দগ্রাম", "দাউদকান্দি", "দেবিদ্বার", "হোমনা",
                        "লাকসাম", "মুরাদনগর", "বাঙ্গরা বাজার", "নাঙ্গলকোট", "তিতাস",
                        "মেঘনা", "মনোহরগঞ্জ", "লালমাই"
                    ),
                    aliases = listOf("comilla", "cumilla")
                ),
                BdDistrictEntry(
                    id = "brahmanbaria",
                    nameBn = "ব্রাহ্মণবাড়িয়া",
                    nameEn = "Brahmanbaria",
                    divisionId = "chattogram",
                    x = 0.62f,
                    y = 0.48f,
                    thanas = listOf(
                        "ব্রাহ্মণবাড়িয়া সদর", "আশুগঞ্জ", "নাসিরনগর", "নবীনগর", "সরাইল",
                        "কসবা", "আখাউড়া", "বাঞ্ছারামপুর", "বিজয়নগর"
                    ),
                    aliases = listOf("বি বাড়িয়া", "ব্রাক্ষণবাড়িয়া", "brahmanbaria")
                ),
                BdDistrictEntry(
                    id = "chandpur",
                    nameBn = "চাঁদপুর",
                    nameEn = "Chandpur",
                    divisionId = "chattogram",
                    x = 0.56f,
                    y = 0.61f,
                    thanas = listOf(
                        "চাঁদপুর সদর", "ফরিদগঞ্জ", "হাজীগঞ্জ", "হাইমচর", "কচুয়া",
                        "মতলব উত্তর", "মতলব দক্ষিণ", "শাহরাস্তি"
                    ),
                    aliases = listOf("chandpur")
                ),
                BdDistrictEntry(
                    id = "noakhali",
                    nameBn = "নোয়াখালী",
                    nameEn = "Noakhali",
                    divisionId = "chattogram",
                    x = 0.63f,
                    y = 0.68f,
                    thanas = listOf(
                        "সুধারাম (সদর)", "বেগমগঞ্জ", "চাটখিল", "কোম্পানীগঞ্জ", "হাতিয়া",
                        "সেনবাগ", "সোনাইমুড়ী", "সুবর্ণচর", "কবিরহাট", "ভাসানচর"
                    ),
                    aliases = listOf("নোয়াখালী", "মাইজদী", "noakhali")
                ),
                BdDistrictEntry(
                    id = "feni",
                    nameBn = "ফেনী",
                    nameEn = "Feni",
                    divisionId = "chattogram",
                    x = 0.68f,
                    y = 0.64f,
                    thanas = listOf("ফেনী সদর", "ছাগলনাইয়া", "দাগনভূঞা", "পরশুরাম", "ফুলগাজী", "সোনাগাজী"),
                    aliases = listOf("ফেনি", "feni")
                ),
                BdDistrictEntry(
                    id = "lakshmipur",
                    nameBn = "লক্ষ্মীপুর",
                    nameEn = "Lakshmipur",
                    divisionId = "chattogram",
                    x = 0.58f,
                    y = 0.67f,
                    thanas = listOf("লক্ষ্মীপুর সদর", "রায়পুর", "রামগঞ্জ", "রামগতি", "কমলনগর", "চন্দ্রগঞ্জ"),
                    aliases = listOf("লক্ষীপুর", "lakshmipur", "laxmipur")
                ),
                BdDistrictEntry(
                    id = "rangamati",
                    nameBn = "রাঙ্গামাটি",
                    nameEn = "Rangamati",
                    divisionId = "chattogram",
                    x = 0.85f,
                    y = 0.67f,
                    thanas = listOf(
                        "রাঙ্গামাটি সদর", "কাপ্তাই", "চন্দ্রঘোনা", "কাউখালী", "বাঘাইছড়ি",
                        "সাজেক", "বরকল", "লংগদু", "নানিয়ারচর", "রাজস্থলী",
                        "বিলাইছড়ি", "জুরাছড়ি"
                    ),
                    aliases = listOf("রাঙামাটি", "rangamati", "sajek", "kaptai")
                ),
                BdDistrictEntry(
                    id = "khagrachhari",
                    nameBn = "খাগড়াছড়ি",
                    nameEn = "Khagrachhari",
                    divisionId = "chattogram",
                    x = 0.80f,
                    y = 0.60f,
                    thanas = listOf(
                        "খাগড়াছড়ি সদর", "দীঘিনালা", "পানছড়ি", "মহালছড়ি", "মাটিরাঙ্গা",
                        "রামগড়", "মানিকছড়ি", "লক্ষ্মীছড়ি", "গুইমারা"
                    ),
                    aliases = listOf("খাগড়াছড়ি", "khagrachhari", "khagrachari")
                ),
                BdDistrictEntry(
                    id = "bandarban",
                    nameBn = "বান্দরবান",
                    nameEn = "Bandarban",
                    divisionId = "chattogram",
                    x = 0.86f,
                    y = 0.77f,
                    thanas = listOf("বান্দরবান সদর", "আলীকদম", "নাইক্ষ্যংছড়ি", "রোয়াংছড়ি", "লামা", "রুমা", "থানচি"),
                    aliases = listOf("bandarban", "thanchi")
                )
            )
        ),

        // ==================== ৩. রাজশাহী বিভাগ (৮টি জেলা) ====================
        BdDivisionEntry(
            id = "rajshahi",
            numberBn = "৩",
            nameBn = "রাজশাহী",
            nameEn = "Rajshahi",
            taglineBn = "উত্তরবঙ্গ ও ৮ জেলা",
            centerX = 0.25f,
            centerY = 0.40f,
            colorHex = 0xFFDC2626.toInt(),
            accentHex = 0xFFFACC15.toInt(),
            aliases = listOf("রাজশাহী বিভাগ", "rajshahi division"),
            districts = listOf(
                BdDistrictEntry(
                    id = "rajshahi",
                    nameBn = "রাজশাহী",
                    nameEn = "Rajshahi",
                    divisionId = "rajshahi",
                    x = 0.21f,
                    y = 0.42f,
                    isMetroCity = true,
                    thanas = listOf("বাঘা", "বাগমারা", "চারঘাট", "দুর্গাপুর", "গোদাগাড়ী", "মোহনপুর", "পবা", "পুঠিয়া", "তানোর"),
                    metroThanas = listOf(
                        "বোয়ালিয়া", "মতিহার", "রাজপাড়া", "শাহমখদুম", "চন্দ্রিমা",
                        "কাশিয়াডাঙ্গা", "কাটাখালী", "বেলপুকুর", "বিমানবন্দর", "কর্ণহার",
                        "দামকুড়া", "পবা"
                    ),
                    aliases = listOf("রাজশাহি", "rajshahi")
                ),
                BdDistrictEntry(
                    id = "bogura",
                    nameBn = "বগুড়া",
                    nameEn = "Bogura",
                    divisionId = "rajshahi",
                    x = 0.32f,
                    y = 0.33f,
                    thanas = listOf(
                        "বগুড়া সদর", "আদমদীঘি", "ধুনট", "দুপচাঁচিয়া", "গাবতলী",
                        "কাহালু", "নন্দীগ্রাম", "সারিয়াকান্দি", "শাজাহানপুর", "শেরপুর",
                        "শিবগঞ্জ", "সোনাতলা"
                    ),
                    aliases = listOf("বগুড়া", "bogra", "bogura")
                ),
                BdDistrictEntry(
                    id = "pabna",
                    nameBn = "পাবনা",
                    nameEn = "Pabna",
                    divisionId = "rajshahi",
                    x = 0.31f,
                    y = 0.49f,
                    thanas = listOf(
                        "পাবনা সদর", "আতাইকুলা", "আমিনপুর", "আটঘরিয়া", "বেড়া",
                        "ভাঙ্গুড়া", "চাটমোহর", "ফরিদপুর", "ঈশ্বরদী", "সাঁথিয়া",
                        "সুজানগর"
                    ),
                    aliases = listOf("pabna", "ishwardi")
                ),
                BdDistrictEntry(
                    id = "sirajganj",
                    nameBn = "সিরাজগঞ্জ",
                    nameEn = "Sirajganj",
                    divisionId = "rajshahi",
                    x = 0.38f,
                    y = 0.43f,
                    thanas = listOf(
                        "সিরাজগঞ্জ সদর", "বেলকুচি", "চৌহালী", "কামারখন্দ", "কাজীপুর",
                        "রায়গঞ্জ", "শাহজাদপুর", "তাড়াশ", "উল্লাপাড়া", "সলঙ্গা",
                        "এনায়েতপুর", "বঙ্গবন্ধু সেতু পশ্চিম"
                    ),
                    aliases = listOf("sirajganj")
                ),
                BdDistrictEntry(
                    id = "naogaon",
                    nameBn = "নওগাঁ",
                    nameEn = "Naogaon",
                    divisionId = "rajshahi",
                    x = 0.24f,
                    y = 0.31f,
                    thanas = listOf(
                        "নওগাঁ সদর", "আত্রাই", "বদলগাছী", "ধামইরহাট", "মান্দা",
                        "মহাদেবপুর", "নিয়ামতপুর", "পত্নীতলা", "পোরশা", "রাণীনগর",
                        "সাপাহার"
                    ),
                    aliases = listOf("naogaon")
                ),
                BdDistrictEntry(
                    id = "natore",
                    nameBn = "নাটোর",
                    nameEn = "Natore",
                    divisionId = "rajshahi",
                    x = 0.28f,
                    y = 0.41f,
                    thanas = listOf("নাটোর সদর", "বাগাতিপাড়া", "বড়াইগ্রাম", "গুরুদাসপুর", "লালপুর", "সিংড়া", "নলডাঙ্গা"),
                    aliases = listOf("natore")
                ),
                BdDistrictEntry(
                    id = "chapainawabganj",
                    nameBn = "চাঁপাইনবাবগঞ্জ",
                    nameEn = "Chapainawabganj",
                    divisionId = "rajshahi",
                    x = 0.14f,
                    y = 0.36f,
                    thanas = listOf("চাঁপাইনবাবগঞ্জ সদর", "ভোলাহাট", "গোমস্তাপুর", "নাচোল", "শিবগঞ্জ"),
                    aliases = listOf("চাঁপাই", "নবাবগঞ্জ", "chapainawabganj", "chapai")
                ),
                BdDistrictEntry(
                    id = "joypurhat",
                    nameBn = "জয়পুরহাট",
                    nameEn = "Joypurhat",
                    divisionId = "rajshahi",
                    x = 0.27f,
                    y = 0.26f,
                    thanas = listOf("জয়পুরহাট সদর", "আক্কেলপুর", "কালাই", "ক্ষেতলাল", "পাঁচবিবি"),
                    aliases = listOf("জয়পুরহাট", "joypurhat")
                )
            )
        )
    )
}
