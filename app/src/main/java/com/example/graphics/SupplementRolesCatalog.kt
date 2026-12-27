package com.example.graphics

import com.example.data.CharacterScene
import com.example.graphics.FullBodyCharacterRig.Headgear
import com.example.graphics.FullBodyCharacterRig.OutfitType
import com.example.graphics.FullBodyCharacterRig.PropType
import com.example.graphics.FullBodyCharacterRig.RoleSpec

/**
 * Strictly additive missing character roles for the 37-scene Action/Roleplay update.
 * Every outfit, color, and prop is original — no real people, party logos, or brands.
 */
internal object SupplementRolesCatalog {

    val ROLES: List<RoleSpec> = listOf(
        // === গল্প (Story) ===
        RoleSpec(
            id = "heroine",
            displayLabel = "Heroine (নায়িকা)",
            keywords = listOf("নায়িকা", "নায়িকা", "প্রধান নারী", "heroine", "female lead"),
            topHex = 0xFFE11D48.toInt(),
            bottomHex = 0xFF881337.toInt(),
            accentHex = 0xFFFDE047.toInt(),
            outfit = OutfitType.SAREE,
            hasBindi = true,
            hasBangles = true,
            isFemale = true,
            fallbackScene = CharacterScene.BOY_GIRL
        ),
        RoleSpec(
            id = "supporting_character",
            displayLabel = "Supporting Character (পার্শ্ব-চরিত্র)",
            keywords = listOf("পার্শ্ব-চরিত্র", "পার্শ্ব চরিত্র", "সহায়ক চরিত্র", "supporting character", "sidekick"),
            topHex = 0xFF0D9488.toInt(),
            bottomHex = 0xFF1E293B.toInt(),
            accentHex = 0xFF99F6E4.toInt(),
            outfit = OutfitType.SHIRT_PANT,
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),
        RoleSpec(
            id = "comic_character",
            displayLabel = "Comic Character (কমিক চরিত্র)",
            keywords = listOf("কমিক চরিত্র", "মজার চরিত্র", "হাস্যরস", "ভাঁড়", "comic character", "funny guy"),
            topHex = 0xFFFACC15.toInt(),
            bottomHex = 0xFF1D4ED8.toInt(),
            accentHex = 0xFFEF4444.toInt(),
            outfit = OutfitType.SHIRT_PANT,
            glasses = true,
            hasMoustache = true,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),

        // === পরিবার (Family) ===
        RoleSpec(
            id = "stepfather",
            displayLabel = "Stepfather (সৎ-বাবা)",
            keywords = listOf("সৎ-বাবা", "সৎ বাবা", "stepfather", "step dad"),
            topHex = 0xFF334155.toInt(),
            bottomHex = 0xFF0F172A.toInt(),
            accentHex = 0xFF94A3B8.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA,
            hasMoustache = true,
            glasses = true,
            fallbackScene = CharacterScene.FATHER_MOTHER
        ),
        RoleSpec(
            id = "stepmother",
            displayLabel = "Stepmother (সৎ-মা)",
            keywords = listOf("সৎ-মা", "সৎ মা", "stepmother", "step mom"),
            topHex = 0xFF6B21A8.toInt(),
            bottomHex = 0xFF3B0764.toInt(),
            accentHex = 0xFFF59E0B.toInt(),
            outfit = OutfitType.SAREE,
            headgear = Headgear.SAREE_PALLU,
            hasBindi = true,
            hasBangles = true,
            isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),

        // === সমাজ (Society) ===
        RoleSpec(
            id = "curious_aunty",
            displayLabel = "Curious Aunty (কৌতূহলী আন্টি)",
            keywords = listOf("কৌতূহলী আন্টি", "পাশের বাসার আন্টি", "আন্টি", "পড়শি আন্টি", "curious aunty", "nosy neighbor"),
            topHex = 0xFFC026D3.toInt(),
            bottomHex = 0xFF701A75.toInt(),
            accentHex = 0xFFFDE047.toInt(),
            outfit = OutfitType.SAREE,
            headgear = Headgear.SAREE_PALLU,
            glasses = true,
            hasBindi = true,
            hasBangles = true,
            isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),
        RoleSpec(
            id = "helpful_neighbor",
            displayLabel = "Helpful Neighbor (সাহায্যকারী প্রতিবেশী)",
            keywords = listOf("সাহায্যকারী প্রতিবেশী", "ভালো প্রতিবেশী", "উপকারী প্রতিবেশী", "helpful neighbor"),
            topHex = 0xFF059669.toInt(),
            bottomHex = 0xFF1E293B.toInt(),
            accentHex = 0xFFBBF7D0.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA,
            prop = PropType.TEA_CUP,
            fallbackScene = CharacterScene.VILLAGE_PANJABI_MAN
        ),
        RoleSpec(
            id = "selfish_friend",
            displayLabel = "Selfish Friend (স্বার্থপর বন্ধু)",
            keywords = listOf("স্বার্থপর বন্ধু", "মিথ্যে বন্ধু", "সুবিধাবাদী বন্ধু", "selfish friend", "fake friend"),
            topHex = 0xFF991B1B.toInt(),
            bottomHex = 0xFF18181B.toInt(),
            accentHex = 0xFFFACC15.toInt(),
            outfit = OutfitType.SHIRT_PANT,
            hasSunglasses = true,
            prop = PropType.PHONE,
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),

        // === অফিস ও ব্যবসা (Office & Business) ===
        RoleSpec(
            id = "coworker",
            displayLabel = "Coworker (সহকর্মী)",
            keywords = listOf("সহকর্মী", "কলিগ", "অফিস সহকর্মী", "coworker", "colleague"),
            topHex = 0xFF0284C7.toInt(),
            bottomHex = 0xFF1E293B.toInt(),
            accentHex = 0xFFBAE6FD.toInt(),
            outfit = OutfitType.SHIRT_PANT,
            prop = PropType.CLIPBOARD_FILE,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            id = "intern",
            displayLabel = "Intern (ইন্টার্ন)",
            keywords = listOf("ইন্টার্ন", "শিক্ষানবিশ কর্মী", "ট্রেনি", "intern", "trainee"),
            topHex = 0xFF14B8A6.toInt(),
            bottomHex = 0xFF334155.toInt(),
            accentHex = 0xFFF8FAFC.toInt(),
            outfit = OutfitType.SHIRT_PANT,
            prop = PropType.LAPTOP,
            heightScale = 0.94f,
            badgeText = "INT",
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),
        RoleSpec(
            id = "hr_officer",
            displayLabel = "HR Officer (এইচআর)",
            keywords = listOf("এইচআর", "মানবসম্পদ", "নিয়োগ কর্মকর্তা", "hr", "hr officer", "recruiter"),
            topHex = 0xFF4F46E5.toInt(),
            bottomHex = 0xFF1E1B4B.toInt(),
            accentHex = 0xFFFDE047.toInt(),
            outfit = OutfitType.SUIT_TIE,
            prop = PropType.CLIPBOARD_FILE,
            glasses = true,
            badgeText = "HR",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // === সেবা, আইন, শিক্ষা (Service, Law, Education) ===
        RoleSpec(
            id = "ambulance_driver",
            displayLabel = "Ambulance Driver (অ্যাম্বুলেন্স চালক)",
            keywords = listOf("অ্যাম্বুলেন্স চালক", "অ্যাম্বুলেন্স ড্রাইভার", "ambulance driver"),
            topHex = 0xFFF8FAFC.toInt(),
            bottomHex = 0xFF1E293B.toInt(),
            accentHex = 0xFFEF4444.toInt(),
            outfit = OutfitType.UNIFORM,
            headgear = Headgear.WHITE_CAP,
            prop = PropType.FIRST_AID,
            badgeText = "AMB",
            fallbackScene = CharacterScene.DOCTOR
        ),
        RoleSpec(
            id = "female_student",
            displayLabel = "Female Student (ছাত্রী)",
            keywords = listOf("ছাত্রী", "স্কুল ছাত্রী", "কলেজ ছাত্রী", "মেয়ে শিক্ষার্থী", "female student", "schoolgirl"),
            topHex = 0xFF2563EB.toInt(),
            bottomHex = 0xFFF8FAFC.toInt(),
            accentHex = 0xFFFDE047.toInt(),
            outfit = OutfitType.SALWAR_KAMEEZ,
            headgear = Headgear.HIJAB,
            prop = PropType.BOOK_BAG,
            heightScale = 0.89f,
            isFemale = true,
            fallbackScene = CharacterScene.BOY_GIRL
        ),
        RoleSpec(
            id = "news_presenter",
            displayLabel = "News Presenter (নিউজ প্রেজেন্টার)",
            keywords = listOf("নিউজ প্রেজেন্টার", "সংবাদ পাঠিকা", "সংবাদ পাঠক", "নিউজ অ্যাঙ্কর", "news presenter", "news anchor"),
            topHex = 0xFF0F172A.toInt(),
            bottomHex = 0xFF020617.toInt(),
            accentHex = 0xFF38BDF8.toInt(),
            outfit = OutfitType.SUIT_TIE,
            prop = PropType.CLIPBOARD_FILE,
            badgeText = "NEWS",
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),

        // === পডকাস্ট (Podcast) ===
        RoleSpec(
            id = "podcast_host",
            displayLabel = "Podcast Host (পডকাস্ট হোস্ট)",
            keywords = listOf("পডকাস্ট হোস্ট", "পডকাস্ট উপস্থাপক", "podcast host"),
            topHex = 0xFF4F46E5.toInt(),
            bottomHex = 0xFF0F172A.toInt(),
            accentHex = 0xFFF5C451.toInt(),
            outfit = OutfitType.SHIRT_PANT,
            headgear = Headgear.HEADSET,
            prop = PropType.MIC,
            badgeText = "HOST",
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),
        RoleSpec(
            id = "podcast_cohost",
            displayLabel = "Podcast Co-host (কো-হোস্ট)",
            keywords = listOf("কো-হোস্ট", "কো হোস্ট", "সহ-উপস্থাপক", "co-host", "cohost"),
            topHex = 0xFF7C3AED.toInt(),
            bottomHex = 0xFF1E1B4B.toInt(),
            accentHex = 0xFF38BDF8.toInt(),
            outfit = OutfitType.SHIRT_PANT,
            headgear = Headgear.HEADSET,
            prop = PropType.MIC,
            badgeText = "CO",
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),
        RoleSpec(
            id = "podcast_guest",
            displayLabel = "Podcast Guest (অতিথি/বিশেষজ্ঞ)",
            keywords = listOf("পডকাস্ট অতিথি", "অতিথি", "আমন্ত্রিত অতিথি", "বিশেষজ্ঞ অতিথি", "podcast guest", "guest"),
            topHex = 0xFF0F766E.toInt(),
            bottomHex = 0xFF0F172A.toInt(),
            accentHex = 0xFFFDE047.toInt(),
            outfit = OutfitType.SUIT_TIE,
            glasses = true,
            prop = PropType.MIC,
            badgeText = "GUEST",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            id = "storyteller",
            displayLabel = "Storyteller (গল্পকথক)",
            keywords = listOf("গল্পকথক", "কথক", "গল্পকার", "storyteller", "narrator story"),
            topHex = 0xFF92400E.toInt(),
            bottomHex = 0xFF1E293B.toInt(),
            accentHex = 0xFFF5C451.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA,
            hasShawl = true,
            glasses = true,
            prop = PropType.LEDGER_BOOK,
            fallbackScene = CharacterScene.VILLAGE_PANJABI_MAN
        ),
        RoleSpec(
            id = "podcast_caller",
            displayLabel = "Caller / Listener (কলার/শ্রোতা)",
            keywords = listOf("কলার", "শ্রোতা", "দর্শক", "ফোন কলার", "caller", "listener"),
            topHex = 0xFF0EA5E9.toInt(),
            bottomHex = 0xFF1E293B.toInt(),
            accentHex = 0xFF34D399.toInt(),
            outfit = OutfitType.SHIRT_PANT,
            prop = PropType.PHONE,
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),

        // === দৈনন্দিন (Everyday) ===
        RoleSpec(
            id = "rideshare_driver",
            displayLabel = "Ride-share Driver (রাইড-শেয়ার চালক)",
            keywords = listOf("রাইড-শেয়ার চালক", "রাইড শেয়ার", "রাইডার চালক", "বাইক চালক", "rideshare driver", "bike rider"),
            topHex = 0xFF16A34A.toInt(),
            bottomHex = 0xFF0F172A.toInt(),
            accentHex = 0xFFFDE047.toInt(),
            outfit = OutfitType.WORKER_VEST,
            headgear = Headgear.HARD_HAT,
            prop = PropType.PHONE,
            badgeText = "RIDE",
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),
        RoleSpec(
            id = "pedestrian",
            displayLabel = "Pedestrian (পথচারী)",
            keywords = listOf("পথচারী", "রাস্তার মানুষ", "সাধারণ পথিক", "pedestrian", "passerby"),
            topHex = 0xFF64748B.toInt(),
            bottomHex = 0xFF1E293B.toInt(),
            accentHex = 0xFFCBD5E1.toInt(),
            outfit = OutfitType.SHIRT_PANT,
            prop = PropType.BASKET,
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),
        RoleSpec(
            id = "cashier",
            displayLabel = "Cashier (ক্যাশিয়ার)",
            keywords = listOf("ক্যাশিয়ার", "ক্যাশিয়ার", "বিল কাউন্টার", "ক্যাশ কাউন্টার", "cashier"),
            topHex = 0xFF0F766E.toInt(),
            bottomHex = 0xFF0F172A.toInt(),
            accentHex = 0xFFFACC15.toInt(),
            outfit = OutfitType.UNIFORM,
            prop = PropType.CASH_BUNDLE,
            badgeText = "PAY",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // === বিশেষ (Special) ===
        RoleSpec(
            id = "gangster",
            displayLabel = "Gangster (গ্যাংস্টার)",
            keywords = listOf("গ্যাংস্টার", "মাফিয়া", "আন্ডারওয়ার্ল্ড", "gangster", "mobster"),
            topHex = 0xFF18181B.toInt(),
            bottomHex = 0xFF09090B.toInt(),
            accentHex = 0xFFEF4444.toInt(),
            outfit = OutfitType.SUIT_TIE,
            hasSunglasses = true,
            hasMoustache = true,
            prop = PropType.BRIEFCASE,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),

        // === বিদ্যমান ২৯টি RoleplayCatalog প্রিসেটের সামঞ্জস্যপূর্ণ চরিত্র ===
        RoleSpec(
            id = "guest",
            displayLabel = "Guest / Visitor (মেহমান/অতিথি)",
            keywords = listOf("মেহমান", "আগন্তুক", "বাসার অতিথি", "home guest", "visitor"),
            topHex = 0xFF0284C7.toInt(),
            bottomHex = 0xFF1E293B.toInt(),
            accentHex = 0xFFFDE047.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA,
            prop = PropType.TEA_CUP,
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),
        RoleSpec(
            id = "elder_grandfather",
            displayLabel = "Elder Grandfather (দাদা/মুরব্বি)",
            keywords = listOf("বৃদ্ধ দাদা", "বয়স্ক দাদা", "elder grandfather"),
            topHex = 0xFFF8FAFC.toInt(),
            bottomHex = 0xFFCBD5E1.toInt(),
            accentHex = 0xFF065F46.toInt(),
            hairHex = 0xFF94A3B8.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA,
            headgear = Headgear.TUPI,
            prop = PropType.WALKING_STICK,
            glasses = true,
            beard = true,
            hasShawl = true,
            fallbackScene = CharacterScene.VILLAGE_PANJABI_MAN
        ),
        RoleSpec(
            id = "husband",
            displayLabel = "Husband (স্বামী)",
            keywords = listOf("স্বামী", "বর সাহেব", "husband"),
            topHex = 0xFF0369A1.toInt(),
            bottomHex = 0xFF0F172A.toInt(),
            accentHex = 0xFF38BDF8.toInt(),
            outfit = OutfitType.SHIRT_PANT,
            hasMoustache = true,
            fallbackScene = CharacterScene.FATHER_MOTHER
        ),
        RoleSpec(
            id = "wife",
            displayLabel = "Wife (স্ত্রী/গৃহিণী)",
            keywords = listOf("স্ত্রী", "বউ", "গৃহিণী", "wife", "homemaker"),
            topHex = 0xFFDB2777.toInt(),
            bottomHex = 0xFF831843.toInt(),
            accentHex = 0xFFFDE047.toInt(),
            outfit = OutfitType.SAREE,
            headgear = Headgear.SAREE_PALLU,
            hasBindi = true,
            hasBangles = true,
            isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),

        // === ২৫টি দোকান ও ভ্রাম্যমাণ ভ্যানের নতুন ৪টি বিশেষ চরিত্র ===
        RoleSpec(
            id = "baker",
            displayLabel = "Baker (বেকারি কর্মী/কেক কারিগর)",
            keywords = listOf("বেকারি কর্মী", "বেকার", "কেক কারিগর", "baker", "pastry chef"),
            topHex = 0xFFFFFFFF.toInt(),
            bottomHex = 0xFF334155.toInt(),
            accentHex = 0xFFF59E0B.toInt(),
            outfit = OutfitType.COAT_LAB,
            headgear = Headgear.CHEF_HAT,
            prop = PropType.SERVING_TRAY,
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),
        RoleSpec(
            id = "mobile_technician",
            displayLabel = "Mobile Technician (মোবাইল টেকনিশিয়ান)",
            keywords = listOf("মোবাইল টেকনিশিয়ান", "মোবাইল মেকার", "সার্ভিসিং টেকনিশিয়ান", "mobile technician", "phone repair"),
            topHex = 0xFF0284C7.toInt(),
            bottomHex = 0xFF0F172A.toInt(),
            accentHex = 0xFF38BDF8.toInt(),
            outfit = OutfitType.SHIRT_PANT,
            glasses = true,
            prop = PropType.MAGNIFYING_GLASS,
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),
        RoleSpec(
            id = "barista",
            displayLabel = "Barista (কফি শপ বারিস্তা)",
            keywords = listOf("বারিস্তা", "কফি মেকার", "কফি শপ কর্মী", "barista", "coffee maker"),
            topHex = 0xFF451A03.toInt(),
            bottomHex = 0xFF1C1917.toInt(),
            accentHex = 0xFFF59E0B.toInt(),
            outfit = OutfitType.WORKER_VEST,
            prop = PropType.TEA_CUP,
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),
        RoleSpec(
            id = "cobbler",
            displayLabel = "Cobbler (মুচি/জুতা সেলাইকারী)",
            keywords = listOf("মুচি", "জুতা সেলাইকারী", "জুতা পালিশ", "cobbler", "shoemaker"),
            topHex = 0xFF78350F.toInt(),
            bottomHex = 0xFF1E3A5F.toInt(),
            accentHex = 0xFFF59E0B.toInt(),
            outfit = OutfitType.LUNGI_GAMCHA,
            hasMoustache = true,
            prop = PropType.WRENCH,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        )
    )
}

