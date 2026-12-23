package com.example.graphics

import com.example.data.CharacterScene
import com.example.graphics.FullBodyCharacterRig.Headgear
import com.example.graphics.FullBodyCharacterRig.OutfitType
import com.example.graphics.FullBodyCharacterRig.PropType
import com.example.graphics.FullBodyCharacterRig.RoleSpec

/**
 * Extended 14-Category Bangladeshi Character Roster completing ALL 124 requested characters:
 * - Paternal & Maternal Family + In-laws
 * - Friends, Neighbors & Rural Social Roles
 * - Politicians, Govt Admin, Law Enforcement & Court
 * - Education, Religious, Medical & Health
 * - Corporate, Shopkeepers, Rural Labor, Transport & Tech
 * - Media, Arts, Sports & Story Negative Characters
 */
internal object ExtendedRolesCatalog {

    val EXTENDED_ROLES: List<RoleSpec> = listOf(
        // === ১. পারিবারিক সম্পর্ক (বাবার দিক ও নিজ পরিবার) ===
        RoleSpec(
            "modern_mother", "Modern Mother (আধুনিক মা)", listOf("আধুনিক মা", "চাকরিজীবী মা", "modern mother"),
            0xFF0EA5E9.toInt(), 0xFF0F766E.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SAREE, hasBindi = true, hasBangles = true, glasses = true, isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),
        RoleSpec(
            "bhabi", "Sister-in-law / Bhabi (ভাবি)", listOf("ভাবি", "ভাবী", "বড় ভাবি", "বড় ভাবি", "bhabi"),
            0xFFE11D48.toInt(), 0xFF881337.toInt(), 0xFFFBBF24.toInt(),
            outfit = OutfitType.SAREE, headgear = Headgear.SAREE_PALLU, hasBindi = true, hasBangles = true, isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),
        RoleSpec(
            "teen_boy", "Teen Boy (কিশোর ছেলে)", listOf("কিশোর ছেলে", "ছোট ভাই", "কিশোর", "teen boy", "younger brother"),
            0xFF2563EB.toInt(), 0xFF1E293B.toInt(), 0xFF38BDF8.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.BOOK_BAG, heightScale = 0.88f,
            fallbackScene = CharacterScene.BOY_GIRL
        ),
        RoleSpec(
            "teen_girl", "Teen Girl (কিশোরী মেয়ে)", listOf("কিশোরী মেয়ে", "কিশোরী মেয়ে", "ছোট বোন", "কিশোরী", "teen girl", "younger sister"),
            0xFFF472B6.toInt(), 0xFF831843.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SALWAR_KAMEEZ, prop = PropType.BOOK_BAG, heightScale = 0.86f, isFemale = true,
            fallbackScene = CharacterScene.BOY_GIRL
        ),
        RoleSpec(
            "uncle_paternal", "Paternal Uncle (চাচা/বড় চাচা/ছোট চাচা)", listOf("বড় চাচা", "বড় চাচা", "ছোট চাচা", "চাচা", "কাকা", "paternal uncle"),
            0xFF0F766E.toInt(), 0xFF334155.toInt(), 0xFFE2E8F0.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA, hasMoustache = true, glasses = true,
            fallbackScene = CharacterScene.FATHER_MOTHER
        ),
        RoleSpec(
            "aunt_paternal", "Paternal Aunt (চাচি)", listOf("চাচি", "চাচী", "কাকি", "কাকী", "বড় চাচি", "ছোট চাচি", "aunt"),
            0xFFD97706.toInt(), 0xFF92400E.toInt(), 0xFFFEF08A.toInt(),
            outfit = OutfitType.SAREE, headgear = Headgear.SAREE_PALLU, hasBindi = true, hasBangles = true, isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),
        RoleSpec(
            "fupa", "Fupa (ফুপা)", listOf("ফুপা", "ফুফা", "fupa", "fufa"),
            0xFF475569.toInt(), 0xFF1E293B.toInt(), 0xFFCBD5E1.toInt(),
            outfit = OutfitType.SHIRT_PANT, glasses = true, hasMoustache = true,
            fallbackScene = CharacterScene.FATHER_MOTHER
        ),
        RoleSpec(
            "fufu", "Fufu (ফুফু)", listOf("ফুফু", "ফুপু", "fufu"),
            0xFF9333EA.toInt(), 0xFF581C87.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SAREE, headgear = Headgear.SAREE_PALLU, hasBindi = true, isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),
        RoleSpec(
            "cousin_paternal", "Cousin (চাচাতো/ফুফাতো ভাই-বোন)", listOf("চাচাতো ভাই", "চাচাতো বোন", "ফুফাতো ভাই", "ফুফাতো বোন", "cousin"),
            0xFF06B6D4.toInt(), 0xFF1E293B.toInt(), 0xFFE0F2FE.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.PHONE,
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),
        RoleSpec(
            "nephew_niece", "Nephew / Niece (ভাতিজা/ভাতিজি)", listOf("ভাতিজা", "ভাতিজি", "ভাতিজী", "ভাগিনা", "ভাগিনি", "nephew", "niece"),
            0xFFFB923C.toInt(), 0xFF1E3A8A.toInt(), 0xFFFEF08A.toInt(),
            outfit = OutfitType.SHIRT_PANT, heightScale = 0.78f,
            fallbackScene = CharacterScene.BOY_GIRL
        ),

        // === ২. পারিবারিক সম্পর্ক (মায়ের দিক ও শ্বশুরবাড়ি) ===
        RoleSpec(
            "maternal_grandpa", "Maternal Grandpa (নানা)", listOf("নানা", "নানাজান", "maternal grandfather"),
            0xFFF1F5F9.toInt(), 0xFF94A3B8.toInt(), 0xFF047857.toInt(),
            hairHex = 0xFFCBD5E1.toInt(), outfit = OutfitType.PANJABI_PAJAMA, headgear = Headgear.TUPI,
            prop = PropType.WALKING_STICK, beard = true, glasses = true, hasShawl = true,
            fallbackScene = CharacterScene.VILLAGE_PANJABI_MAN
        ),
        RoleSpec(
            "maternal_grandma", "Maternal Grandma (নানি)", listOf("নানি", "নানী", "নানু", "maternal grandmother"),
            0xFFE2E8F0.toInt(), 0xFF94A3B8.toInt(), 0xFF0D9488.toInt(),
            hairHex = 0xFFCBD5E1.toInt(), outfit = OutfitType.SAREE, headgear = Headgear.SAREE_PALLU,
            glasses = true, isFemale = true, fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),
        RoleSpec(
            "mama", "Mama (মামা)", listOf("মামা", "মামু", "maternal uncle", "mama"),
            0xFF16A34A.toInt(), 0xFF1E293B.toInt(), 0xFFBBF7D0.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.PHONE, hasMoustache = true,
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),
        RoleSpec(
            "mami", "Mami (মামি)", listOf("মামি", "মামী", "mami"),
            0xFFEC4899.toInt(), 0xFF9D174D.toInt(), 0xFFFEF08A.toInt(),
            outfit = OutfitType.SAREE, hasBindi = true, hasBangles = true, isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),
        RoleSpec(
            "khala", "Khala (খালা)", listOf("খালা", "খালামনি", "khala"),
            0xFF0D9488.toInt(), 0xFF115E59.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SAREE, headgear = Headgear.SAREE_PALLU, hasBindi = true, isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),
        RoleSpec(
            "khalu", "Khalu (খালু)", listOf("খালু", "khalu"),
            0xFF334155.toInt(), 0xFF0F172A.toInt(), 0xFF93C5FD.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA, glasses = true, hasMoustache = true,
            fallbackScene = CharacterScene.FATHER_MOTHER
        ),
        RoleSpec(
            "cousin_maternal", "Maternal Cousin (মামাতো/খালাতো ভাই-বোন)", listOf("মামাতো ভাই", "মামাতো বোন", "খালাতো ভাই", "খালাতো বোন"),
            0xFF8B5CF6.toInt(), 0xFF1E293B.toInt(), 0xFFDDD6FE.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.PHONE,
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),
        RoleSpec(
            "father_in_law", "Father-in-law (শ্বশুর)", listOf("শ্বশুর", "শশুর", "father in law"),
            0xFFE2E8F0.toInt(), 0xFF334155.toInt(), 0xFF0284C7.toInt(),
            hairHex = 0xFF94A3B8.toInt(), outfit = OutfitType.PANJABI_PAJAMA, glasses = true, beard = true, hasShawl = true,
            fallbackScene = CharacterScene.VILLAGE_PANJABI_MAN
        ),
        RoleSpec(
            "brother_in_law", "Brother-in-law (শ্যালক/শালা)", listOf("শ্যালক", "শালা", "brother in law"),
            0xFF3B82F6.toInt(), 0xFF1E293B.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.PHONE,
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),
        RoleSpec(
            "sister_in_law", "Sister-in-law (শ্যালিকা/শালী)", listOf("শ্যালিকা", "শালী", "শালি", "sister in law"),
            0xFFF43F5E.toInt(), 0xFF881337.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SALWAR_KAMEEZ, hasBangles = true, isFemale = true,
            fallbackScene = CharacterScene.BOY_GIRL
        ),
        RoleSpec(
            "bhashur", "Bhashur (ভাসুর)", listOf("ভাসুর", "বড় ভাসুর", "বড় ভাসুর"),
            0xFF475569.toInt(), 0xFF0F172A.toInt(), 0xFFE2E8F0.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA, hasMoustache = true,
            fallbackScene = CharacterScene.FATHER_MOTHER
        ),
        RoleSpec(
            "jaa", "Jaa (জা)", listOf("মেজো জা", "বড় জা", "ছোট জা", "জা"),
            0xFF0891B2.toInt(), 0xFF164E63.toInt(), 0xFFFBBF24.toInt(),
            outfit = OutfitType.SAREE, headgear = Headgear.SAREE_PALLU, hasBindi = true, hasBangles = true, isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),
        RoleSpec(
            "debor", "Debor (দেবর)", listOf("দেবর", "ছোট দেবর"),
            0xFF6366F1.toInt(), 0xFF1E293B.toInt(), 0xFF38BDF8.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.PHONE,
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),
        RoleSpec(
            "nanad", "Nanad (ননদ)", listOf("ননদ", "ননদী", "nanad"),
            0xFFA855F7.toInt(), 0xFF581C87.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SALWAR_KAMEEZ, hasBangles = true, isFemale = true,
            fallbackScene = CharacterScene.BOY_GIRL
        ),
        RoleSpec(
            "son_in_law", "Son-in-law (মেয়ের জামাই/ভগ্নিপতি)", listOf("মেয়ের জামাই", "মেয়ের জামাই", "ভগ্নিপতি", "দুলাভাই", "son in law"),
            0xFF1D4ED8.toInt(), 0xFF0F172A.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.SUIT_TIE, prop = PropType.BRIEFCASE,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // === ৩. বন্ধু, পাড়া-প্রতিবেশী ও সামাজিক সম্পর্ক ===
        RoleSpec(
            "best_friend_male", "Best Friend (ঘনিষ্ঠ বন্ধু)", listOf("ঘনিষ্ঠ বন্ধু", "প্রিয় বন্ধু", "প্রিয় বন্ধু", "বন্ধু", "দোস্ত", "best friend", "friend"),
            0xFF0EA5E9.toInt(), 0xFF1E293B.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.PHONE,
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),
        RoleSpec(
            "best_friend_female", "Female Friend (বান্ধবী)", listOf("বান্ধবী", "সখী", "মেয়ে বন্ধু", "মেয়ে বন্ধু", "female friend"),
            0xFFEC4899.toInt(), 0xFF831843.toInt(), 0xFFBAE6FD.toInt(),
            outfit = OutfitType.SALWAR_KAMEEZ, prop = PropType.PHONE, isFemale = true,
            fallbackScene = CharacterScene.BOY_GIRL
        ),
        RoleSpec(
            "classmate", "Classmate (সহপাঠী)", listOf("সহপাঠী", "ক্লাসমেট", "classmate"),
            0xFF14B8A6.toInt(), 0xFF1E293B.toInt(), 0xFFF8FAFC.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.BOOK_BAG,
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),
        RoleSpec(
            "lover_boy", "Boyfriend / Lover (প্রেমিক)", listOf("প্রেমিক", "ভালোবাসার মানুষ", "boyfriend", "lover"),
            0xFFBE123C.toInt(), 0xFF0F172A.toInt(), 0xFFFDA4AF.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.GARLAND_FLOWER,
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),
        RoleSpec(
            "lover_girl", "Girlfriend (প্রেমিকা)", listOf("প্রেমিকা", "girlfriend"),
            0xFFF43F5E.toInt(), 0xFF881337.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SAREE, hasBindi = true, hasBangles = true, isFemale = true,
            fallbackScene = CharacterScene.BOY_GIRL
        ),
        RoleSpec(
            "para_boro_bhai", "Area Senior Brother (পাড়ার বড় ভাই)", listOf("পাড়ার বড় ভাই", "পাড়ার বড় ভাই", "এলাকার বড় ভাই", "বড় ভাই", "বড় ভাই"),
            0xFFEA580C.toInt(), 0xFF18181B.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.SHIRT_PANT, hasSunglasses = true, hasMoustache = true,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),
        RoleSpec(
            "landlord", "Landlord (বাড়িওয়ালা)", listOf("বাড়িওয়ালা", "বাড়িওয়ালা", "মালিক", "landlord"),
            0xFF7C2D12.toInt(), 0xFF1E293B.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA, prop = PropType.KEYS_BUNCH, glasses = true, hasMoustache = true,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            "landlady", "Landlady (বাড়িওয়ালি)", listOf("বাড়িওয়ালি", "বাড়িওয়ালি", "বাড়ির মালকিন", "landlady"),
            0xFF9F1239.toInt(), 0xFF4C0519.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SAREE, prop = PropType.KEYS_BUNCH, hasBindi = true, hasBangles = true, isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),
        RoleSpec(
            "tenant_bachelor", "Tenant (ভাড়াটিয়া/ব্যাচেলর)", listOf("ভাড়াটিয়া", "ভাড়াটিয়া", "ব্যাচেলর", "tenant", "bachelor"),
            0xFF64748B.toInt(), 0xFF1E293B.toInt(), 0xFF38BDF8.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.SUITCASE_LUGGAGE,
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),
        RoleSpec(
            "tea_stall_adda", "Tea Stall Regular (চায়ের দোকানের আড্ডাবাজ)", listOf("আড্ডাবাজ", "চায়ের দোকানে", "চায়ের দোকানে", "আড্ডা"),
            0xFF0284C7.toInt(), 0xFF0F766E.toInt(), 0xFFDC2626.toInt(),
            outfit = OutfitType.LUNGI_GAMCHA, prop = PropType.TEA_CUP, hasMoustache = true,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),
        RoleSpec(
            "ghotok", "Matchmaker (ঘটক)", listOf("ঘটক", "পাত্রপাত্রী", "matchmaker"),
            0xFF059669.toInt(), 0xFFF8FAFC.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA, prop = PropType.LEDGER_BOOK, glasses = true, hasShawl = true,
            fallbackScene = CharacterScene.VILLAGE_PANJABI_MAN
        ),
        RoleSpec(
            "village_matobbor", "Village Matobbor (গ্রামের মাতব্বর)", listOf("মাতব্বর", "গ্রামের মাতব্বর", "মুরুব্বি", "মুরব্বি", "matobbor"),
            0xFF15803D.toInt(), 0xFF7F1D1D.toInt(), 0xFFFACC15.toInt(),
            hairHex = 0xFF94A3B8.toInt(), outfit = OutfitType.PANJABI_PAJAMA, headgear = Headgear.TUPI,
            prop = PropType.WALKING_STICK, beard = true, hasShawl = true, hasMoustache = true,
            fallbackScene = CharacterScene.VILLAGE_PANJABI_MAN
        ),

        // === ৫. সরকারি চাকরিজীবী ও প্রশাসন ===
        RoleSpec(
            "land_tahsildar", "Land Officer (তহশিলদার/আমিন)", listOf("তহশিলদার", "আমিন", "ভূমি অফিস", "জমি মাপা", "tahsildar"),
            0xFF4B5563.toInt(), 0xFF111827.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.PROPERTY_DEED, glasses = true,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            "postman", "Postman (ডাকপিয়ন)", listOf("ডাকপিয়ন", "ডাকপিয়ন", "পোস্টম্যান", "চিঠি", "postman"),
            0xFF0369A1.toInt(), 0xFF1E293B.toInt(), 0xFFEF4444.toInt(),
            outfit = OutfitType.UNIFORM, headgear = Headgear.POLICE_CAP, prop = PropType.CLIPBOARD_FILE,
            fallbackScene = CharacterScene.POLICE_OFFICER
        ),

        // === ৬. আইনজীবী ও আদালত ===
        RoleSpec(
            "junior_lawyer", "Junior Lawyer (জুনিয়র আইনজীবী)", listOf("জুনিয়র আইনজীবী", "জুনিয়র আইনজীবী", "জুনিয়র উকিল"),
            0xFF18181B.toInt(), 0xFF09090B.toInt(), 0xFFFFFFFF.toInt(),
            outfit = OutfitType.ROBE_COURT, prop = PropType.CLIPBOARD_FILE,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            "muhuri", "Lawyer Clerk (উকিলের মুহুরি)", listOf("মুহুরি", "মুহুরী", "উকিলের মুহুরি", "court clerk"),
            0xFF64748B.toInt(), 0xFF1E293B.toInt(), 0xFFFFFFFF.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.LEDGER_BOOK, glasses = true,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            "court_peshkar", "Court Peshkar (পেশকার)", listOf("পেশকার", "আদালতের পুলিশ", "peshkar"),
            0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.UNIFORM, prop = PropType.CLIPBOARD_FILE,
            fallbackScene = CharacterScene.POLICE_OFFICER
        ),
        RoleSpec(
            "accused_handcuff", "Accused (আসামি - হাতকড়া পরা)", listOf("আসামি", "আসামী", "হাতকড়া", "হাতকড়া", "accused", "prisoner"),
            0xFF78350F.toInt(), 0xFF1F2937.toInt(), 0xFF94A3B8.toInt(),
            outfit = OutfitType.SHIRT_PANT, hasMoustache = true,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),
        RoleSpec(
            "court_witness", "Witness (সাক্ষী)", listOf("সাক্ষী", "সাক্ষ্য", "witness"),
            0xFF0F766E.toInt(), 0xFF1E293B.toInt(), 0xFFE2E8F0.toInt(),
            outfit = OutfitType.SHIRT_PANT, glasses = true,
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),

        // === ৭. শিক্ষা ও ধর্মীয় পেশা ===
        RoleSpec(
            "headmaster", "Headmaster / Principal (হেডমাস্টার/প্রিন্সিপাল)", listOf("হেডমাস্টার", "প্রিন্সিপাল", "অধ্যক্ষ", "প্রধান শিক্ষক", "headmaster", "principal"),
            0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), 0xFFFACC15.toInt(),
            hairHex = 0xFF94A3B8.toInt(), outfit = OutfitType.SUIT_TIE, prop = PropType.BOOK_BAG, glasses = true, hasMoustache = true,
            fallbackScene = CharacterScene.TEACHER
        ),
        RoleSpec(
            "private_tutor", "Private Tutor (প্রাইভেট টিউটর/গৃহশিক্ষক)", listOf("প্রাইভেট টিউটর", "গৃহশিক্ষক", "টিউটর", "private tutor"),
            0xFF059669.toInt(), 0xFF1E293B.toInt(), 0xFFE2E8F0.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.CLIPBOARD_FILE, glasses = true,
            fallbackScene = CharacterScene.TEACHER
        ),
        RoleSpec(
            "muazzin", "Muazzin (মুয়াজ্জিন)", listOf("মুয়াজ্জিন", "মুয়াজ্জিন", "আজান", "আযান", "muazzin"),
            0xFFECFDF5.toInt(), 0xFFCBD5E1.toInt(), 0xFF065F46.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA, headgear = Headgear.TUPI, prop = PropType.MIC, beard = true,
            fallbackScene = CharacterScene.VILLAGE_PANJABI_MAN
        ),

        // === ৮. চিকিৎসা ও স্বাস্থ্যসেবা ===
        RoleSpec(
            "pharmacy_owner", "Pharmacist (ফার্মেসি দোকানদার)", listOf("ফার্মেসি", "ফার্মেসী", "ওষুধ বিক্রেতা", "pharmacist", "pharmacy"),
            0xFFF8FAFC.toInt(), 0xFF1E293B.toInt(), 0xFF0EA5E9.toInt(),
            outfit = OutfitType.COAT_LAB, prop = PropType.MEDICINE_PRESCRIPTION, glasses = true,
            fallbackScene = CharacterScene.DOCTOR
        ),
        RoleSpec(
            "ward_boy", "Ward Boy / Aya (ওয়ার্ড বয়/আয়া)", listOf("ওয়ার্ড বয়", "ওয়ার্ড বয়", "আয়া", "আয়া", "ward boy"),
            0xFF38BDF8.toInt(), 0xFF1E3A8A.toInt(), 0xFFFFFFFF.toInt(),
            outfit = OutfitType.UNIFORM, headgear = Headgear.SURGICAL_MASK, prop = PropType.FIRST_AID,
            fallbackScene = CharacterScene.DOCTOR
        ),
        RoleSpec(
            "village_quack", "Village Quack Doctor (গ্রাম্য/হাতুড়ে ডাক্তার)", listOf("গ্রাম্য ডাক্তার", "হাতুড়ে ডাক্তার", "হাতুড়ে ডাক্তার", "পল্লী চিকিৎসক"),
            0xFF047857.toInt(), 0xFF1E293B.toInt(), 0xFFFEF08A.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.MEDICAL_KIT, glasses = true, hasMoustache = true,
            fallbackScene = CharacterScene.DOCTOR
        ),
        RoleSpec(
            "kabiraj", "Kabiraj / Ojha (কবিরাজ/ওঝা/ফকির)", listOf("কবিরাজ", "ওঝা", "ফকির", "তাবিজ", "kabiraj", "ojha"),
            0xFF92400E.toInt(), 0xFF451A03.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA, headgear = Headgear.TURBAN, prop = PropType.TASBIH_BEADS, beard = true,
            fallbackScene = CharacterScene.VILLAGE_PANJABI_MAN
        ),

        // === ৯. কর্পোরেট ও বেসরকারি চাকরিজীবী ===
        RoleSpec(
            "ceo_md", "CEO / MD (কোম্পানির এমডি/সিইও)", listOf("এমডি", "সিইও", "চেয়ারম্যান সাহেব", "বস", "ceo", "managing director", "boss"),
            0xFF0F172A.toInt(), 0xFF020617.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.SUIT_TIE, prop = PropType.LAPTOP, glasses = true,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            "office_manager", "Office Manager (অফিস ম্যানেজার)", listOf("অফিস ম্যানেজার", "ম্যানেজার", "office manager"),
            0xFF1E40AF.toInt(), 0xFF0F172A.toInt(), 0xFF93C5FD.toInt(),
            outfit = OutfitType.SUIT_TIE, prop = PropType.CLIPBOARD_FILE,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            "receptionist", "Receptionist (রিসিপশনিস্ট)", listOf("রিসিপশনিস্ট", "রিসিপশন", "receptionist"),
            0xFFDB2777.toInt(), 0xFF1E293B.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SUIT_TIE, headgear = Headgear.HEADSET, prop = PropType.PHONE, isFemale = true,
            fallbackScene = CharacterScene.CUSTOMER_CARE_AGENT
        ),
        RoleSpec(
            "ngo_worker", "NGO Worker (এনজিও কর্মী)", listOf("এনজিও", "মাঠকর্মী", "কিস্তি", "ngo"),
            0xFF0F766E.toInt(), 0xFF1E293B.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.CLIPBOARD_FILE, badgeText = "NGO",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            "tea_boy", "Office Tea Boy (অফিস পিয়ন/চা-ওয়ালা)", listOf("চা-ওয়ালা", "চা-ওয়ালা", "চাওয়ালা", "tea boy"),
            0xFF65A30D.toInt(), 0xFF365314.toInt(), 0xFFFFFFFF.toInt(),
            outfit = OutfitType.WORKER_VEST, prop = PropType.SERVING_TRAY,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),

        // === ১০. ব্যবসা ও দোকানদার ===
        RoleSpec(
            "tea_seller", "Tea Seller (চা-দোকানদার)", listOf("চা-দোকানদার", "চা দোকানদার", "টং দোকানদার", "tea seller"),
            0xFFEA580C.toInt(), 0xFF0F766E.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.LUNGI_GAMCHA, prop = PropType.TEA_CUP, hasMoustache = true,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),
        RoleSpec(
            "grocery_seller", "Grocery Shopkeeper (মুদি দোকানদার)", listOf("মুদি দোকানদার", "মুদি", "grocery"),
            0xFF0284C7.toInt(), 0xFF1E3A8A.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.LEDGER_BOOK, hasMoustache = true,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            "fish_veg_seller", "Fish / Veg Seller (সবজি ও মাছ বিক্রেতা)", listOf("মাছ বিক্রেতা", "সবজি বিক্রেতা", "মাছওয়ালা", "সবজিওয়ালা", "fish seller", "veg seller"),
            0xFF15803D.toInt(), 0xFF14532D.toInt(), 0xFFDC2626.toInt(),
            outfit = OutfitType.LUNGI_GAMCHA, headgear = Headgear.GAMCHA_HEAD, prop = PropType.BASKET,
            fallbackScene = CharacterScene.FARMER_VILLAGER
        ),
        RoleSpec(
            "butcher", "Butcher (কসাই)", listOf("কসাই", "মাংস বিক্রেতা", "butcher"),
            0xFFDC2626.toInt(), 0xFF7F1D1D.toInt(), 0xFFFFFFFF.toInt(),
            outfit = OutfitType.WORKER_VEST, headgear = Headgear.GAMCHA_HEAD, hasMoustache = true,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),
        RoleSpec(
            "goldsmith", "Goldsmith (স্বর্ণকার/জুয়েলারি)", listOf("স্বর্ণকার", "জুয়েলারি", "জুয়েলারি", "সোনা ব্যবসায়ী", "goldsmith"),
            0xFFB45309.toInt(), 0xFF1E293B.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA, glasses = true, prop = PropType.MAGNIFYING_GLASS,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            "hawker", "Hawker (হকার/ফেরিওয়ালা)", listOf("হকার", "ফেরিওয়ালা", "ফেরিওয়ালা", "hawker"),
            0xFFD97706.toInt(), 0xFF1E3A8A.toInt(), 0xFFDC2626.toInt(),
            outfit = OutfitType.LUNGI_GAMCHA, headgear = Headgear.GAMCHA_HEAD, prop = PropType.BASKET,
            fallbackScene = CharacterScene.FARMER_VILLAGER
        ),
        RoleSpec(
            "moneylender", "Moneylender (সুদখোর মহাজন/আড়তদার)", listOf("সুদখোর", "আড়তদার", "আড়তদার", "সুদের মহাজন", "moneylender"),
            0xFF7F1D1D.toInt(), 0xFF18181B.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA, prop = PropType.MONEY_BAG, hasMoustache = true, hasShawl = true,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // === ১১. কৃষি ও গ্রামীণ শ্রমজীবী ===
        RoleSpec(
            "farmer_woman", "Rural Farm Woman (কৃষাণী)", listOf("কৃষাণী", "গ্রামীণ বধূ", "farm woman"),
            0xFF16A34A.toInt(), 0xFF15803D.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SAREE, headgear = Headgear.SAREE_PALLU, prop = PropType.BASKET, isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),
        RoleSpec(
            "cowherd", "Cowherd (রাখাল)", listOf("রাখাল", "গরু চরানো", "cowherd"),
            0xFF854D0E.toInt(), 0xFF3F6212.toInt(), 0xFFDC2626.toInt(),
            outfit = OutfitType.LUNGI_GAMCHA, headgear = Headgear.GAMCHA_HEAD, prop = PropType.WALKING_STICK,
            fallbackScene = CharacterScene.FARMER_VILLAGER
        ),
        RoleSpec(
            "boatman", "Boatman (মাঝি)", listOf("মাঝি", "নৌকার মাঝি", "boatman"),
            0xFF0369A1.toInt(), 0xFF0C4A6E.toInt(), 0xFFDC2626.toInt(),
            outfit = OutfitType.LUNGI_GAMCHA, headgear = Headgear.GAMCHA_HEAD, prop = PropType.OAR,
            fallbackScene = CharacterScene.FARMER_VILLAGER
        ),
        RoleSpec(
            "blacksmith_potter", "Blacksmith / Potter (কামার/কুমার)", listOf("কামার", "কুমার", "blacksmith", "potter"),
            0xFF78350F.toInt(), 0xFF292524.toInt(), 0xFFF59E0B.toInt(),
            outfit = OutfitType.LUNGI_GAMCHA, prop = PropType.WRENCH,
            fallbackScene = CharacterScene.FARMER_VILLAGER
        ),
        RoleSpec(
            "weaver_carpenter", "Weaver / Carpenter (তাঁতি/কাঠমিস্ত্রি)", listOf("তাঁতি", "কাঠমিস্ত্রি", "মিস্ত্রি", "weaver", "carpenter"),
            0xFF6D28D9.toInt(), 0xFF1E293B.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.LUNGI_GAMCHA, prop = PropType.WRENCH,
            fallbackScene = CharacterScene.FARMER_VILLAGER
        ),
        RoleSpec(
            "day_laborer", "Day Laborer (দিনমজুর/খেতমজুর)", listOf("দিনমজুর", "খেতমজুর", "কামলা", "মজুর", "laborer"),
            0xFF4D7C0F.toInt(), 0xFF3F6212.toInt(), 0xFFEA580C.toInt(),
            outfit = OutfitType.LUNGI_GAMCHA, headgear = Headgear.GAMCHA_HEAD, prop = PropType.PLOUGH,
            fallbackScene = CharacterScene.FARMER_VILLAGER
        ),

        // === ১২. পরিবহন ও কারিগরি পেশা ===
        RoleSpec(
            "rickshaw_puller", "Rickshaw Puller (রিকশাচালক)", listOf("রিকশাচালক", "রিক্সাচালক", "রিকশাওয়ালা", "রিক্সাওয়ালা", "rickshaw puller"),
            0xFF0284C7.toInt(), 0xFF0F766E.toInt(), 0xFFDC2626.toInt(),
            outfit = OutfitType.LUNGI_GAMCHA, headgear = Headgear.GAMCHA_HEAD,
            fallbackScene = CharacterScene.FARMER_VILLAGER
        ),
        RoleSpec(
            "van_cng_driver", "Van / CNG Driver (ভ্যান/সিএনজি চালক)", listOf("ভ্যানচালক", "সিএনজি চালক", "অটোরিকশা চালক", "অটো চালক", "cng driver"),
            0xFF15803D.toInt(), 0xFF1E293B.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.STEERING_WHEEL,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),
        RoleSpec(
            "bus_helper", "Bus Helper / Conductor (বাসের হেলপার/কন্ডাক্টর)", listOf("হেলপার", "কন্ডাক্টর", "বাসের হেলপার", "bus helper"),
            0xFFEA580C.toInt(), 0xFF1E293B.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SHIRT_PANT, headgear = Headgear.GAMCHA_HEAD,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),
        RoleSpec(
            "mason", "Mason / Construction (রাজমিস্ত্রি/জোগালি)", listOf("রাজমিস্ত্রি", "জোগালি", "নির্মাণ শ্রমিক", "mason"),
            0xFFCA8A04.toInt(), 0xFF1F2937.toInt(), 0xFFFFFFFF.toInt(),
            outfit = OutfitType.WORKER_VEST, headgear = Headgear.HARD_HAT, prop = PropType.WRENCH,
            fallbackScene = CharacterScene.FARMER_VILLAGER
        ),
        RoleSpec(
            "electrician_plumber", "Electrician / Plumber (ইলেকট্রিশিয়ান/প্লাম্বার)", listOf("ইলেকট্রিশিয়ান", "ইলেকট্রিশিয়ান", "প্লাম্বার", "পানির মিস্ত্রি", "electrician", "plumber"),
            0xFF0284C7.toInt(), 0xFF0F172A.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.WORKER_VEST, headgear = Headgear.HARD_HAT, prop = PropType.WRENCH,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),
        RoleSpec(
            "garage_mechanic", "Garage Mechanic (গ্যারেজ মেকানিক)", listOf("মেকানিক", "গ্যারেজ মেকানিক", "গাড়ির মিস্ত্রি", "বাইক মিস্ত্রি", "mechanic"),
            0xFF334155.toInt(), 0xFF0F172A.toInt(), 0xFFF97316.toInt(),
            outfit = OutfitType.WORKER_VEST, prop = PropType.WRENCH,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),
        RoleSpec(
            "garment_worker_m", "Garment Worker Male (গার্মেন্টস শ্রমিক - ছেলে)", listOf("গার্মেন্টস শ্রমিক", "গার্মেন্টস কর্মী", "garment worker"),
            0xFF0891B2.toInt(), 0xFF1E293B.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.NID_CARD,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),
        RoleSpec(
            "garment_worker_f", "Garment Worker Female (গার্মেন্টস শ্রমিক - মেয়ে)", listOf("নারী গার্মেন্টস", "মেয়ে শ্রমিক", "মেয়ে শ্রমিক"),
            0xFFE11D48.toInt(), 0xFF4C0519.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SALWAR_KAMEEZ, headgear = Headgear.HIJAB, prop = PropType.NID_CARD, isFemale = true,
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),

        // === ১৩. মিডিয়া, শিল্প ও আধুনিক পেশা ===
        RoleSpec(
            "cameraman", "Cameraman / Photographer (ক্যামেরাম্যান/ফটোগ্রাফার)", listOf("ক্যামেরাম্যান", "ফটোগ্রাফার", "cameraman", "photographer"),
            0xFF1E293B.toInt(), 0xFF020617.toInt(), 0xFFEF4444.toInt(),
            outfit = OutfitType.WORKER_VEST, prop = PropType.CAMERA, badgeText = "REC",
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),
        RoleSpec(
            "youtuber_creator", "YouTuber / Blogger (ইউটিউবার/কন্টেন্ট ক্রিয়েটর)", listOf("ইউটিউবার", "ব্লগার", "কন্টেন্ট ক্রিয়েটর", "youtuber", "blogger", "vlogger"),
            0xFFDC2626.toInt(), 0xFF1E293B.toInt(), 0xFFFFFFFF.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.CAMERA,
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),
        RoleSpec(
            "baul_artist", "Baul Singer (বাউল শিল্পী)", listOf("বাউল", "বাউল শিল্পী", "একতারা", "baul"),
            0xFFEA580C.toInt(), 0xFF9A3412.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.PANJABI_PAJAMA, prop = PropType.GUITAR, beard = true, hasShawl = true,
            fallbackScene = CharacterScene.VILLAGE_PANJABI_MAN
        ),
        RoleSpec(
            "beautician", "Beautician (বিউটিশিয়ান)", listOf("বিউটিশিয়ান", "বিউটিশিয়ান", "পার্লার", "beautician"),
            0xFFEC4899.toInt(), 0xFF831843.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SALWAR_KAMEEZ, prop = PropType.SCISSORS_COMB, isFemale = true,
            fallbackScene = CharacterScene.BOY_GIRL
        ),
        RoleSpec(
            "chef_cook", "Chef / Cook (বাবুর্চি/শেফ)", listOf("বাবুর্চি", "শেফ", "রাঁধুনি", "chef", "cook"),
            0xFFF8FAFC.toInt(), 0xFF1E293B.toInt(), 0xFFEF4444.toInt(),
            outfit = OutfitType.UNIFORM, headgear = Headgear.CHEF_HAT, prop = PropType.SERVING_TRAY, hasMoustache = true,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // === ১৪. অপরাধী ও নেতিবাচক চরিত্র ===
        RoleSpec(
            "pickpocket", "Pickpocket (পকেটমার)", listOf("পকেটমার", "ছিঁচকে চোর", "pickpocket"),
            0xFF334155.toInt(), 0xFF0F172A.toInt(), 0xFFEF4444.toInt(),
            outfit = OutfitType.SHIRT_PANT, headgear = Headgear.BANDANA_BLACK,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),
        RoleSpec(
            "dacoit_goon", "Dacoit / Terrorist / Goon (ডাকাত/সন্ত্রাসী/গুণ্ডা)", listOf("ডাকাত", "সন্ত্রাসী", "গুণ্ডা", "গুন্ডা", "মাস্তান", "dacoit", "terrorist", "goon"),
            0xFF18181B.toInt(), 0xFF09090B.toInt(), 0xFFDC2626.toInt(),
            outfit = OutfitType.WORKER_VEST, headgear = Headgear.MASK_BLACK, prop = PropType.SWORD_STAFF, hasSunglasses = true,
            fallbackScene = CharacterScene.VILLAGE_CHECK_SHIRT_MEN
        ),
        RoleSpec(
            "addict_youth", "Addict / Rogue Youth (মাদকাসক্ত/বখাটে যুবক)", listOf("মাদকাসক্ত", "নেশাখোর", "বখাটে", "addict", "rogue"),
            0xFF475569.toInt(), 0xFF1E293B.toInt(), 0xFFEF4444.toInt(),
            outfit = OutfitType.SHIRT_PANT, hasMoustache = false,
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),
        RoleSpec(
            "fraud_conman", "Fraud / Conman (প্রতারক/বাটপার/জিনের বাদশা)", listOf("প্রতারক", "বাটপার", "জিনের বাদশা", "ঠগ", "scammer", "conman", "fraud"),
            0xFF581C87.toInt(), 0xFF1E1B4B.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.SUIT_TIE, prop = PropType.MONEY_BAG, hasSunglasses = true, hasMoustache = true,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            "corrupt_officer", "Corrupt Officer (ঘুষখোর কর্মকর্তা)", listOf("ঘুষখোর", "ঘুষখোর কর্মকর্তা", "দুর্নীতিবাজ", "corrupt"),
            0xFF450A0A.toInt(), 0xFF18181B.toInt(), 0xFFFACC15.toInt(),
            outfit = OutfitType.SUIT_TIE, prop = PropType.CASH_BUNDLE, glasses = true, hasMoustache = true,
            fallbackScene = CharacterScene.BUSINESSMAN
        ),
        RoleSpec(
            "beggar", "Beggar (ভিক্ষুক)", listOf("ভিক্ষুক", "ফকির", "ভিক্ষা", "beggar"),
            0xFF78350F.toInt(), 0xFF451A03.toInt(), 0xFFCBD5E1.toInt(),
            outfit = OutfitType.LUNGI_GAMCHA, prop = PropType.BEGGAR_BOWL, beard = true,
            fallbackScene = CharacterScene.FARMER_VILLAGER
        ),
        RoleSpec(
            "street_child", "Street Child (পথশিশু)", listOf("পথশিশু", "টোকাই", "street child"),
            0xFF9A3412.toInt(), 0xFF431407.toInt(), 0xFFFDE047.toInt(),
            outfit = OutfitType.SHIRT_PANT, heightScale = 0.68f, prop = PropType.CANVAS_SACK,
            fallbackScene = CharacterScene.BOY_GIRL
        )
    )
}
