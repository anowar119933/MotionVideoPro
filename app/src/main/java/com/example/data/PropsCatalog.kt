package com.example.data

/**
 * Section 8: Complete 3D/Illustrated Carryable Props Catalog across all 7 categories (ক–ছ).
 * Supports both manual selection per slide and automatic Bengali/English script detection.
 */
object PropsCatalog {

    enum class PropCategory(val labelBn: String) {
        DAILY("দৈনন্দিন"),
        MARKET_HOME("বাজার ও সংসার"),
        STUDY_OFFICE("পড়াশোনা ও অফিস"),
        PROFESSIONAL("পেশাগত"),
        POLITICAL_EVENT("রাজনৈতিক ও ইভেন্ট"),
        RELIGIOUS("ধর্মীয়"),
        ACTION_POLICE("অ্যাকশন ও পুলিশ")
    }

    enum class PropAnchor {
        HAND_FRONT,
        HEAD,
        SHOULDER,
        BACK,
        WAIST,
        NECK_CHEST,
        FACE_EYES,
        GROUND_FRONT
    }

    data class PropItem(
        val key: String,
        val labelBn: String,
        val category: PropCategory,
        val anchor: PropAnchor,
        val primaryHex: Int,
        val accentHex: Int,
        val keywords: List<String>
    )

    val ALL_PROPS: List<PropItem> = listOf(
        // ক) দৈনন্দিন ও ব্যক্তিগত জিনিসপত্র
        PropItem("smartphone", "স্মার্টফোন", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFF1E293B.toInt(), 0xFF38BDF8.toInt(),
            listOf("স্মার্টফোন", "মোবাইল", "ফোন", "smartphone", "mobile")),
        PropItem("button_phone", "বাটন মোবাইল", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFF334155.toInt(), 0xFF86EFAC.toInt(),
            listOf("বাটন মোবাইল", "বাটন ফোন", "button phone", "keypad phone")),
        PropItem("headphones", "হেডফোন", PropCategory.DAILY, PropAnchor.HEAD, 0xFF0F172A.toInt(), 0xFFF43F5E.toInt(),
            listOf("হেডফোন", "ইয়ারফোন", "ইয়ারফোন", "headphone", "earphone")),
        PropItem("wallet", "মানিব্যাগ", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFF78350F.toInt(), 0xFFF59E0B.toInt(),
            listOf("মানিব্যাগ", "ওয়ালেট", "ওয়ালেট", "wallet", "money bag")),
        PropItem("vanity_bag", "ভ্যানিটি ব্যাগ", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFFDB2777.toInt(), 0xFFFCE7F3.toInt(),
            listOf("ভ্যানিটি ব্যাগ", "vanity bag", "handbag")),
        PropItem("side_bag", "সাইড ব্যাগ", PropCategory.DAILY, PropAnchor.SHOULDER, 0xFF475569.toInt(), 0xFF94A3B8.toInt(),
            listOf("সাইড ব্যাগ", "side bag", "sling bag")),
        PropItem("ladies_purse", "লেডিস পার্স", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFFBE185D.toInt(), 0xFFFDE047.toInt(),
            listOf("লেডিস পার্স", "পার্স", "purse", "clutch")),
        PropItem("umbrella_open", "খোলা ছাতা", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(),
            listOf("ছাতা", "বৃষ্টি", "রোদ", "umbrella")),
        PropItem("umbrella_closed", "বন্ধ ছাতা", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFF1D4ED8.toInt(), 0xFFFBBF24.toInt(),
            listOf("বন্ধ ছাতা", "closed umbrella")),
        PropItem("hand_fan", "হাতপাখা", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFFF59E0B.toInt(), 0xFFDC2626.toInt(),
            listOf("হাতপাখা", "পাখা", "hand fan")),
        PropItem("glasses", "চশমা", PropCategory.DAILY, PropAnchor.FACE_EYES, 0xFF0F172A.toInt(), 0xFFBAE6FD.toInt(),
            listOf("চশমা", "glasses", "spectacles")),
        PropItem("sunglasses", "সানগ্লাস", PropCategory.DAILY, PropAnchor.FACE_EYES, 0xFF020617.toInt(), 0xFF64748B.toInt(),
            listOf("সানগ্লাস", "কালো চশমা", "sunglasses")),
        PropItem("wristwatch", "হাতঘড়ি", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFF475569.toInt(), 0xFFFACC15.toInt(),
            listOf("হাতঘড়ি", "হাতঘড়ি", "ঘড়ি", "ঘড়ি", "watch", "wristwatch")),
        PropItem("water_bottle", "পানির বোতল", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFF0EA5E9.toInt(), 0xFFE0F2FE.toInt(),
            listOf("পানির বোতল", "বোতল", "water bottle")),
        PropItem("tea_cup", "চায়ের কাপ", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFFF8FAFC.toInt(), 0xFF92400E.toInt(),
            listOf("চায়ের কাপ", "চায়ের কাপ", "চা", "tea cup", "cup")),
        PropItem("tea_flask", "চায়ের ফ্লাস্ক", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFFDC2626.toInt(), 0xFFFDE047.toInt(),
            listOf("ফ্লাস্ক", "চায়ের ফ্লাস্ক", "চায়ের ফ্লাস্ক", "flask", "thermos")),
        PropItem("tiffin_box", "টিফিন বক্স", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFF94A3B8.toInt(), 0xFF10B981.toInt(),
            listOf("টিফিন বক্স", "টিফিন", "tiffin", "lunch box")),
        PropItem("cigarette", "সিগারেট", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFFF8FAFC.toInt(), 0xFFEA580C.toInt(),
            listOf("সিগারেট", "ধূমপান", "বিড়ি", "বিড়ি", "cigarette", "smoking")),
        PropItem("matchbox", "দেশলাই", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFFDC2626.toInt(), 0xFFFDE047.toInt(),
            listOf("দেশলাই", "ম্যাচ", "matchbox")),
        PropItem("pan_bata", "পানের বাটা", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFFB45309.toInt(), 0xFF16A34A.toInt(),
            listOf("পানের বাটা", "পান", "betel")),
        PropItem("walking_stick", "হাঁটার লাঠি", PropCategory.DAILY, PropAnchor.HAND_FRONT, 0xFF78350F.toInt(), 0xFFB45309.toInt(),
            listOf("হাঁটার লাঠি", "বয়স্ক", "খুঁড়িয়ে", "খুঁড়িয়ে", "walking stick", "cane")),

        // খ) বাজার ও সংসারের জিনিসপত্র
        PropItem("bazaar_bag", "বাজারের ব্যাগ", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFF16A34A.toInt(), 0xFFEA580C.toInt(),
            listOf("বাজারের ব্যাগ", "বাজার", "সবজি", "মুদি", "bazaar bag", "grocery")),
        PropItem("bamboo_basket", "বাঁশের ঝুড়ি/ডালি", PropCategory.MARKET_HOME, PropAnchor.HEAD, 0xFFD97706.toInt(), 0xFF92400E.toInt(),
            listOf("বাঁশের ঝুড়ি", "বাঁশের ঝুড়ি", "ঝুড়ি", "ঝুড়ি", "ডালি", "basket")),
        PropItem("clay_pitcher", "মাটির কলসি", PropCategory.MARKET_HOME, PropAnchor.WAIST, 0xFFC2410C.toInt(), 0xFFFDBA74.toInt(),
            listOf("মাটির কলসি", "কলসি", "কলস", "pitcher", "pot")),
        PropItem("food_plate", "খাবারের থালা", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFFF8FAFC.toInt(), 0xFFEA580C.toInt(),
            listOf("খাবারের থালা", "থালা", "ভাত", "বাটি", "plate", "dish")),
        PropItem("water_jug_glass", "জগ ও গ্লাস", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFF38BDF8.toInt(), 0xFFE0F2FE.toInt(),
            listOf("জগ", "গ্লাস", "পানি", "jug", "glass")),
        PropItem("cooking_pot", "হাঁড়ি-পাতিল/কড়াই", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFF475569.toInt(), 0xFFF97316.toInt(),
            listOf("হাঁড়ি", "হাঁড়ি", "পাতিল", "কড়াই", "কড়াই", "খুন্তি", "রান্না", "cooking pot", "pan")),
        PropItem("broom", "ঝাড়ু", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFFB45309.toInt(), 0xFFFDE68A.toInt(),
            listOf("ঝাড়ু", "ঝাড়ু", "পরিষ্কার", "broom", "sweep")),
        PropItem("bucket_mug", "বালতি ও মগ", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFF0284C7.toInt(), 0xFFEC4899.toInt(),
            listOf("বালতি", "মগ", "গামলা", "গোসল", "bucket", "mug")),
        PropItem("bedding_bundle", "কাঁথা-বালিশ/পুঁটলি", PropCategory.MARKET_HOME, PropAnchor.HEAD, 0xFFEC4899.toInt(), 0xFFFDE047.toInt(),
            listOf("কাঁথা", "বালিশ", "চাদর", "পুঁটলি", "পুটলি", "bundle", "pillow")),
        PropItem("gift_box", "গিফট বক্স", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFFEF4444.toInt(), 0xFFFACC15.toInt(),
            listOf("গিফট", "উপহার", "gift", "present")),
        PropItem("sweet_packet", "মিষ্টির প্যাকেট", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFFF59E0B.toInt(), 0xFF991B1B.toInt(),
            listOf("মিষ্টির প্যাকেট", "মিষ্টি", "সন্দেশ", "sweets")),
        PropItem("flower_bouquet", "ফুলের তোড়া", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFFF43F5E.toInt(), 0xFF16A34A.toInt(),
            listOf("ফুলের তোড়া", "ফুলের তোড়া", "ফুল", "গোলাপ", "bouquet", "flower")),

        // গ) পড়াশোনা ও অফিসের জিনিসপত্র
        PropItem("school_bag", "স্কুল ব্যাগ", PropCategory.STUDY_OFFICE, PropAnchor.BACK, 0xFF2563EB.toInt(), 0xFFF59E0B.toInt(),
            listOf("স্কুল ব্যাগ", "ব্যাকপ্যাক", "ব্যাগ", "backpack", "school bag")),
        PropItem("book_notebook", "বই-খাতা ও কলম", PropCategory.STUDY_OFFICE, PropAnchor.HAND_FRONT, 0xFF0284C7.toInt(), 0xFFFDE047.toInt(),
            listOf("বই", "খাতা", "ডায়েরি", "ডায়েরি", "কলম", "পড়া", "পড়া", "book", "diary", "pen")),
        PropItem("office_files", "ফাইলপত্র", PropCategory.STUDY_OFFICE, PropAnchor.HAND_FRONT, 0xFFD97706.toInt(), 0xFFFEF3C7.toInt(),
            listOf("ফাইল", "নথি", "কাগজপত্র", "file", "folder")),
        PropItem("laptop", "ল্যাপটপ", PropCategory.STUDY_OFFICE, PropAnchor.HAND_FRONT, 0xFF334155.toInt(), 0xFF38BDF8.toInt(),
            listOf("ল্যাপটপ", "কম্পিউটার", "laptop", "computer")),
        PropItem("tablet", "ট্যাবলেট", PropCategory.STUDY_OFFICE, PropAnchor.HAND_FRONT, 0xFF1E293B.toInt(), 0xFFA78BFA.toInt(),
            listOf("ট্যাবলেট", "ট্যাব", "tablet", "ipad")),
        PropItem("briefcase", "অফিস ব্রিফকেস", PropCategory.STUDY_OFFICE, PropAnchor.HAND_FRONT, 0xFF451A03.toInt(), 0xFFD97706.toInt(),
            listOf("ব্রিফকেস", "অফিস ব্যাগ", "briefcase")),
        PropItem("newspaper", "খবরের কাগজ", PropCategory.STUDY_OFFICE, PropAnchor.HAND_FRONT, 0xFFE2E8F0.toInt(), 0xFF0F172A.toInt(),
            listOf("খবরের কাগজ", "পত্রিকা", "সংবাদপত্র", "newspaper")),
        PropItem("letter_envelope", "চিঠির খাম", PropCategory.STUDY_OFFICE, PropAnchor.HAND_FRONT, 0xFFFEF3C7.toInt(), 0xFFDC2626.toInt(),
            listOf("চিঠি", "খাম", "letter", "envelope")),
        PropItem("money_bundle", "টাকার বান্ডিল", PropCategory.STUDY_OFFICE, PropAnchor.HAND_FRONT, 0xFF15803D.toInt(), 0xFFFDE047.toInt(),
            listOf("টাকার বান্ডিল", "বান্ডিল", "নগদ টাকা", "ঘুষ", "money bundle", "cash bundle")),
        PropItem("cheque_deed", "চেক বই/দলিলপত্র", PropCategory.STUDY_OFFICE, PropAnchor.HAND_FRONT, 0xFFFEF9C3.toInt(), 0xFF1E3A8A.toInt(),
            listOf("চেক বই", "চেক", "দলিল", "জমির দলিল", "cheque", "deed")),

        // ঘ) পেশাগত যন্ত্রপাতি ও অনুষঙ্গ
        PropItem("stethoscope", "স্টেথোস্কোপ", PropCategory.PROFESSIONAL, PropAnchor.NECK_CHEST, 0xFF0F172A.toInt(), 0xFFCBD5E1.toInt(),
            listOf("স্টেথোস্কোপ", "ডাক্তার", "চিকিৎসা", "stethoscope", "doctor")),
        PropItem("prescription_pad", "প্রেসক্রিপশন প্যাড", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFFFFFFFF.toInt(), 0xFF0284C7.toInt(),
            listOf("প্রেসক্রিপশন", "ওষুধের তালিকা", "prescription")),
        PropItem("syringe", "সিরিঞ্জ", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFFE0F2FE.toInt(), 0xFFEF4444.toInt(),
            listOf("সিরিঞ্জ", "ইনজেকশন", "টিকা", "syringe", "injection")),
        PropItem("first_aid", "ফার্স্ট এইড বক্স", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFFFFFFFF.toInt(), 0xFFDC2626.toInt(),
            listOf("ফার্স্ট এইড", "ওষুধের বক্স", "চিকিৎসা বক্স", "first aid")),
        PropItem("tv_mic", "টিভি মাইক্রোফোন", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFF1E293B.toInt(), 0xFFEF4444.toInt(),
            listOf("সাংবাদিক", "রিপোর্টার", "মাইক্রোফোন", "টিভি", "সাক্ষাৎকার", "journalist", "reporter", "mic")),
        PropItem("video_camera", "ভিডিও ক্যামেরা", PropCategory.PROFESSIONAL, PropAnchor.SHOULDER, 0xFF0F172A.toInt(), 0xFFEF4444.toInt(),
            listOf("ভিডিও ক্যামেরা", "ক্যামেরা", "শুটিং", "camera")),
        PropItem("spade", "কোদাল", PropCategory.PROFESSIONAL, PropAnchor.SHOULDER, 0xFF92400E.toInt(), 0xFF64748B.toInt(),
            listOf("কোদাল", "মাটি কাটা", "spade", "hoe")),
        PropItem("sickle", "কাস্তে", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFF78350F.toInt(), 0xFF94A3B8.toInt(),
            listOf("কাস্তে", "ধান কাটা", "ফসল কাটা", "sickle")),
        PropItem("plough", "লাঙল", PropCategory.PROFESSIONAL, PropAnchor.SHOULDER, 0xFF78350F.toInt(), 0xFFCBD5E1.toInt(),
            listOf("লাঙল", "লাঙ্গল", "চাষ", "plough")),
        PropItem("paddy_bundle", "ধানের আঁটি", PropCategory.PROFESSIONAL, PropAnchor.HEAD, 0xFFEAB308.toInt(), 0xFF15803D.toInt(),
            listOf("ধানের আঁটি", "ধান", "ফসল", "paddy", "harvest")),
        PropItem("mathal_hat", "মাথাল টুপি", PropCategory.PROFESSIONAL, PropAnchor.HEAD, 0xFFD97706.toInt(), 0xFFFEF3C7.toInt(),
            listOf("মাথাল", "কৃষকের টুপি", "mathal")),
        PropItem("gamcha", "কাঁধে গামছা", PropCategory.PROFESSIONAL, PropAnchor.SHOULDER, 0xFFDC2626.toInt(), 0xFFFDE047.toInt(),
            listOf("গামছা", "gamcha")),
        PropItem("hammer", "হাতুড়ি", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFF92400E.toInt(), 0xFF475569.toInt(),
            listOf("হাতুড়ি", "হাতুড়ি", "রাজমিস্ত্রি", "কার্পেন্টার", "hammer")),
        PropItem("saw_wrench", "করাত/রেঞ্জ/প্লাস", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFF64748B.toInt(), 0xFFEA580C.toInt(),
            listOf("করাত", "রেঞ্জ", "প্লাস", "মিস্ত্রি", "মেকানিক", "wrench", "saw", "pliers")),
        PropItem("brick_cement", "ইট/সিমেন্টের বস্তা", PropCategory.PROFESSIONAL, PropAnchor.SHOULDER, 0xFFB91C1C.toInt(), 0xFF94A3B8.toInt(),
            listOf("ইট", "সিমেন্ট", "বস্তা", "নির্মাণ", "brick", "cement")),
        PropItem("fishing_net", "মাছ ধরার জাল", PropCategory.PROFESSIONAL, PropAnchor.SHOULDER, 0xFF0E7490.toInt(), 0xFF67E8F9.toInt(),
            listOf("মাছ ধরার জাল", "জাল", "জেলে", "fishing net")),
        PropItem("boat_oar", "নৌকার বৈঠা", PropCategory.PROFESSIONAL, PropAnchor.SHOULDER, 0xFF78350F.toInt(), 0xFFB45309.toInt(),
            listOf("বৈঠা", "মাঝি", "নৌকা", "oar", "paddle")),
        PropItem("weighing_scale", "দাঁড়িপাল্লা", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFFB45309.toInt(), 0xFFFACC15.toInt(),
            listOf("দাঁড়িপাল্লা", "দাঁড়িপাল্লা", "পাল্লা", "ওজন", "scale", "balance")),
        PropItem("van_cart", "ভ্যানগাড়ি", PropCategory.PROFESSIONAL, PropAnchor.GROUND_FRONT, 0xFF0F766E.toInt(), 0xFF78350F.toInt(),
            listOf("ভ্যানগাড়ি", "ভ্যানগাড়ি", "ভ্যান", "ফেরিওয়ালা", "ফেরিওয়ালা", "হকার", "van cart")),
        PropItem("delivery_bag", "ফুড ডেলিভারি ব্যাগ", PropCategory.PROFESSIONAL, PropAnchor.BACK, 0xFFEA580C.toInt(), 0xFFFFFFFF.toInt(),
            listOf("ডেলিভারি", "ফুড ডেলিভারি", "পার্সেল", "delivery", "parcel")),

        // ঙ) রাজনৈতিক ও সামাজিক ইভেন্ট
        PropItem("megaphone", "হ্যান্ড মাইক", PropCategory.POLITICAL_EVENT, PropAnchor.HAND_FRONT, 0xFFEF4444.toInt(), 0xFFFFFFFF.toInt(),
            listOf("হ্যান্ড মাইক", "মেগাফোন", "মাইকিং", "স্লোগান", "megaphone")),
        PropItem("stand_mic", "স্ট্যান্ড মাইক", PropCategory.POLITICAL_EVENT, PropAnchor.GROUND_FRONT, 0xFF1E293B.toInt(), 0xFFFACC15.toInt(),
            listOf("স্ট্যান্ড মাইক", "বক্তৃতা", "ভাষণ", "stand mic")),
        PropItem("banner_placard", "ব্যানার/ফেস্টুন", PropCategory.POLITICAL_EVENT, PropAnchor.HAND_FRONT, 0xFFDC2626.toInt(), 0xFFFDE047.toInt(),
            listOf("ব্যানার", "ফেস্টুন", "প্ল্যাকার্ড", "মিছিল", "banner", "placard")),
        PropItem("party_flag", "দলীয়/জাতীয় পতাকা", PropCategory.POLITICAL_EVENT, PropAnchor.HAND_FRONT, 0xFF006A4E.toInt(), 0xFFF42A41.toInt(),
            listOf("পতাকা", "দলীয় পতাকা", "flag")),
        PropItem("flower_garland", "ফুলের মালা", PropCategory.POLITICAL_EVENT, PropAnchor.NECK_CHEST, 0xFFF97316.toInt(), 0xFFFACC15.toInt(),
            listOf("ফুলের মালা", "মালা", "বরণ", "garland")),
        PropItem("dhol_tabla", "ঢোল/তবলা", PropCategory.POLITICAL_EVENT, PropAnchor.WAIST, 0xFF92400E.toInt(), 0xFFFDE68A.toInt(),
            listOf("ঢোল", "তবলা", "বাদ্য", "dhol", "tabla")),
        PropItem("ektara_guitar", "একতারা/গিটার", PropCategory.POLITICAL_EVENT, PropAnchor.HAND_FRONT, 0xFFB45309.toInt(), 0xFFFDE047.toInt(),
            listOf("একতারা", "গিটার", "বাউল", "গান", "ektara", "guitar")),
        PropItem("cricket_bat", "ক্রিকেট ব্যাট-বল", PropCategory.POLITICAL_EVENT, PropAnchor.HAND_FRONT, 0xFFD97706.toInt(), 0xFFDC2626.toInt(),
            listOf("ক্রিকেট", "ব্যাট", "খেলা", "cricket", "bat")),
        PropItem("football", "ফুটবল", PropCategory.POLITICAL_EVENT, PropAnchor.GROUND_FRONT, 0xFFFFFFFF.toInt(), 0xFF0F172A.toInt(),
            listOf("ফুটবল", "বল", "football", "soccer")),

        // চ) ধর্মীয় ও বিশেষ জিনিসপত্র
        PropItem("tasbih", "তসবিহ", PropCategory.RELIGIOUS, PropAnchor.HAND_FRONT, 0xFF15803D.toInt(), 0xFFFDE047.toInt(),
            listOf("তসবিহ", "তসবীহ", "জিকির", "tasbih")),
        PropItem("prayer_mat", "জায়নামাজ", PropCategory.RELIGIOUS, PropAnchor.GROUND_FRONT, 0xFF047857.toInt(), 0xFFFACC15.toInt(),
            listOf("জায়নামাজ", "জায়নামাজ", "নামাজ", "prayer mat")),
        PropItem("quran_kitab", "কোরআন শরীফ/কিতাব", PropCategory.RELIGIOUS, PropAnchor.HAND_FRONT, 0xFF065F46.toInt(), 0xFFFACC15.toInt(),
            listOf("কোরআন", "কুরআন", "কিতাব", "হাদিস", "quran", "kitab")),
        PropItem("attar_miswak", "আতর/মেসওয়াক", PropCategory.RELIGIOUS, PropAnchor.HAND_FRONT, 0xFFF59E0B.toInt(), 0xFFFEF3C7.toInt(),
            listOf("আতর", "মেসওয়াক", "মেসওয়াক", "attar", "miswak")),
        PropItem("puja_plate", "পূজার থালা ও প্রদীপ", PropCategory.RELIGIOUS, PropAnchor.HAND_FRONT, 0xFFF59E0B.toInt(), 0xFFEF4444.toInt(),
            listOf("পূজা", "প্রদীপ", "আরতি", "puja", "lamp")),

        // ছ) মারপিট, পুলিশ ও অপরাধের প্রপস
        PropItem("police_lathi", "পুলিশের লাঠি", PropCategory.ACTION_POLICE, PropAnchor.HAND_FRONT, 0xFF1E293B.toInt(), 0xFF475569.toInt(),
            listOf("পুলিশের লাঠি", "লাঠিচার্জ", "police baton", "lathi")),
        PropItem("rifle", "রাইফেল", PropCategory.ACTION_POLICE, PropAnchor.SHOULDER, 0xFF1E293B.toInt(), 0xFF78350F.toInt(),
            listOf("রাইফেল", "বন্দুক", "আর্মি", "rifle", "gun")),
        PropItem("pistol", "পিস্তল", PropCategory.ACTION_POLICE, PropAnchor.HAND_FRONT, 0xFF0F172A.toInt(), 0xFF94A3B8.toInt(),
            listOf("পিস্তল", "গুলি", "ডাকাত", "pistol")),
        PropItem("walkie_talkie", "ওয়াকিটকি", PropCategory.ACTION_POLICE, PropAnchor.HAND_FRONT, 0xFF0F172A.toInt(), 0xFF22C55E.toInt(),
            listOf("ওয়াকিটকি", "ওয়াকিটকি", "walkie")),
        PropItem("handcuffs", "হাতকড়া", PropCategory.ACTION_POLICE, PropAnchor.HAND_FRONT, 0xFF94A3B8.toInt(), 0xFFE2E8F0.toInt(),
            listOf("হাতকড়া", "হাতকড়া", "হ্যান্ডকাফ", "গ্রেপ্তার", "handcuff", "arrest")),
        PropItem("bamboo_stick", "বাঁশের লাঠি", PropCategory.ACTION_POLICE, PropAnchor.HAND_FRONT, 0xFFB45309.toInt(), 0xFFFDE047.toInt(),
            listOf("বাঁশের লাঠি", "তাড়া", "তাড়া", "মারামারি", "ঝগড়া", "bamboo stick")),
        PropItem("wooden_chair_prop", "কাঠের চেয়ার (প্রপ)", PropCategory.ACTION_POLICE, PropAnchor.HAND_FRONT, 0xFF78350F.toInt(), 0xFFD97706.toInt(),
            listOf("চেয়ার ছুড়ে", "চেয়ার ছুড়ে", "ভাঙচুর", "chair")),
        PropItem("iron_rod", "লোহার রড", PropCategory.ACTION_POLICE, PropAnchor.HAND_FRONT, 0xFF475569.toInt(), 0xFFCBD5E1.toInt(),
            listOf("লোহার রড", "রড", "iron rod")),
        PropItem("da_boti", "দা-বঁটি", PropCategory.ACTION_POLICE, PropAnchor.HAND_FRONT, 0xFF334155.toInt(), 0xFFE2E8F0.toInt(),
            listOf("দা-বঁটি", "বঁটি", "দা", "কাটা", "boti")),
        PropItem("thief_sack", "চোরের কালো বস্তা", PropCategory.ACTION_POLICE, PropAnchor.BACK, 0xFF1E293B.toInt(), 0xFF94A3B8.toInt(),
            listOf("চোর", "চুরি", "ডাকাত", "কালো বস্তা", "thief", "robber", "loot")),
        PropItem("flashlight", "টর্চলাইট", PropCategory.ACTION_POLICE, PropAnchor.HAND_FRONT, 0xFF0F172A.toInt(), 0xFFFEF08A.toInt(),
            listOf("টর্চলাইট", "টর্চ", "রাতের", "অন্ধকার", "flashlight", "torch")),

        // জ) কৃষি, মাছ ধরা, মাশরুম, প্যাকিং ও সাপ্লাই চেইন প্রপস (Section 14 & 15)
        PropItem("mushroom_spawn_bag", "মাশরুম স্পন ব্যাগ", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFFF8FAFC.toInt(), 0xFFCBD5E1.toInt(),
            listOf("স্পন ব্যাগ", "মাশরুম স্পন", "spawn bag")),
        PropItem("mushroom_basket", "তাজা মাশরুমের ঝুড়ি", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFFD97706.toInt(), 0xFFF8FAFC.toInt(),
            listOf("মাশরুমের ঝুড়ি", "মাশরুমের ঝুড়ি", "তাজা মাশরুম", "mushroom basket")),
        PropItem("food_grade_packet", "ফুড-গ্রেড প্যাকেট", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFF0F766E.toInt(), 0xFFFDE047.toInt(),
            listOf("ফুড-গ্রেড", "প্যাকেট", "food packet")),
        PropItem("sealed_carton_box", "সিল করা কার্টন বক্স", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFFB45309.toInt(), 0xFFFACC15.toInt(),
            listOf("কার্টন বক্স", "কার্টন", "সিল করা কার্টন", "carton box")),
        PropItem("digital_scale", "ডিজিটাল ওজন মেশিন", PropCategory.PROFESSIONAL, PropAnchor.GROUND_FRONT, 0xFF334155.toInt(), 0xFF22C55E.toInt(),
            listOf("ওজন মেশিন", "ডিজিটাল স্কেল", "digital scale")),
        PropItem("tape_dispenser", "কস্টেপ ডিসপেনসার", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFFEF4444.toInt(), 0xFFFDE047.toInt(),
            listOf("কস্টেপ", "টেপ ডিসপেনসার", "tape dispenser")),
        PropItem("invoice_ledger", "বুকিং স্লিপ ও ইনভয়েস", PropCategory.STUDY_OFFICE, PropAnchor.HAND_FRONT, 0xFFF8FAFC.toInt(), 0xFF0284C7.toInt(),
            listOf("বুকিং স্লিপ", "ইনভয়েস", "ইনভয়েস", "রশিদ", "invoice", "receipt")),
        PropItem("fishing_net", "মাছ ধরার জাল", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFF0284C7.toInt(), 0xFFBAE6FD.toInt(),
            listOf("খেপলা জাল", "ধর্ম জাল", "মাছ ধরার জাল", "fishing net")),
        PropItem("paddy_sheaf", "সোনালী ধানের আঁটি", PropCategory.PROFESSIONAL, PropAnchor.HEAD, 0xFFEAB308.toInt(), 0xFF92400E.toInt(),
            listOf("ধানের আঁটি", "পাকা ধান", "paddy sheaf")),
        PropItem("spray_machine", "স্প্রে মেশিন", PropCategory.PROFESSIONAL, PropAnchor.BACK, 0xFF059669.toInt(), 0xFF38BDF8.toInt(),
            listOf("স্প্রে মেশিন", "স্প্রেয়ার", "spray machine")),
        // ঝ) গ্রামীণ কৃষি, নৌকা ও মাছ ধরার প্রপস (Section 16)
        PropItem("wooden_oar", "কাঠের বৈঠা", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFF78350F.toInt(), 0xFFD97706.toInt(),
            listOf("কাঠের বৈঠা", "বৈঠা", "wooden oar")),
        PropItem("bamboo_pole_logi", "লগি বাঁশ", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFFCA8A04.toInt(), 0xFFFDE047.toInt(),
            listOf("লগি বাঁশ", "লগি ঠেলে", "bamboo pole")),
        PropItem("bamboo_polo", "মাছ ধরার বাঁশের পলো", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFFB45309.toInt(), 0xFFFCD34D.toInt(),
            listOf("বাঁশের পলো", "পলো দিয়ে", "পলো দিয়ে", "bamboo polo")),
        PropItem("fishing_rod", "ছিপ ও বড়শি", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFF92400E.toInt(), 0xFFE0F2FE.toInt(),
            listOf("ছিপ দিয়ে", "ছিপ দিয়ে", "বড়শি", "বড়শি", "fishing rod")),
        PropItem("sickle_kaste", "ধান কাটার কাস্তে", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFF64748B.toInt(), 0xFF78350F.toInt(),
            listOf("কাস্তে", "sickle")),
        PropItem("bamboo_kula", "ধান ঝাড়ার কুলা", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFFD97706.toInt(), 0xFFFDE047.toInt(),
            listOf("কুলা দিয়ে", "কুলা দিয়ে", "কুলা", "winnowing tray")),
        PropItem("betel_basket", "পানের বিড়া ও ঝুড়ি", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFF15803D.toInt(), 0xFF86EFAC.toInt(),
            listOf("পানের বিড়া", "পানের বিড়া", "পান পাতা", "betel leaf")),
        PropItem("tea_leaf_basket", "চা পাতার ঝুড়ি (পিঠে)", PropCategory.PROFESSIONAL, PropAnchor.BACK, 0xFF166534.toInt(), 0xFFD97706.toInt(),
            listOf("চা পাতার ঝুড়ি", "চা পাতার ঝুড়ি", "চা পাতা তোলা", "tea basket")),
        PropItem("plastic_crate", "প্লাস্টিক ক্যারেট", PropCategory.PROFESSIONAL, PropAnchor.HAND_FRONT, 0xFF0284C7.toInt(), 0xFFFACC15.toInt(),
            listOf("প্লাস্টিক ক্যারেট", "ক্যারেট", "plastic crate")),
        PropItem("date_juice_pot", "খেজুর রসের হাঁড়ি", PropCategory.MARKET_HOME, PropAnchor.HAND_FRONT, 0xFFC2410C.toInt(), 0xFFFEF3C7.toInt(),
            listOf("রসের হাঁড়ি", "রসের হাঁড়ি", "খেজুরের রস", "date juice pot"))
    )

    fun findByKey(key: String): PropItem? =
        if (key.isBlank()) null else ALL_PROPS.firstOrNull { it.key.equals(key, ignoreCase = true) }

    fun matchProps(text: String, maxResults: Int = 2): List<PropItem> {
        if (text.isBlank()) return emptyList()
        val lower = text.lowercase()
        return ALL_PROPS.mapNotNull { item ->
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
            .distinctBy { it.anchor }
            .take(maxResults)
    }
}
