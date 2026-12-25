package com.example.graphics

import com.example.data.CharacterScene
import com.example.graphics.FullBodyCharacterRig.Headgear
import com.example.graphics.FullBodyCharacterRig.OutfitType
import com.example.graphics.FullBodyCharacterRig.PropType
import com.example.graphics.FullBodyCharacterRig.RoleSpec

/**
 * Dedicated character roles for the CASHFLOW (ক্যাশফ্লো) channel:
 * Business Ideas, Online Income, AI Tools, Digital Marketing, SEO, Creator Economy & Startups.
 *
 * Strictly additive — appended to CharacterRolesCatalog.ALL_ROLES so every existing
 * role, prop, outfit, and fallbackScene stays 100% intact.
 * Each role carries multiple Bengali + English script tags so varied scripts
 * automatically resolve to the right role, look, prop, and fallback acting scene.
 */
object CashflowRolesCatalog {

    // Cashflow signature emerald & gold palette
    private val EMERALD_DARK = 0xFF064E3B.toInt()
    private val EMERALD_CORE = 0xFF047857.toInt()
    private val EMERALD_BRIGHT = 0xFF10B981.toInt()
    private val GOLD = 0xFFF59E0B.toInt()
    private val GOLD_BRIGHT = 0xFFFDE047.toInt()
    private val SLATE_DARK = 0xFF0F172A.toInt()
    private val SLATE_MID = 0xFF1E293B.toInt()
    private val INDIGO = 0xFF4338CA.toInt()
    private val VIOLET = 0xFF7C3AED.toInt()
    private val CYAN = 0xFF0891B2.toInt()
    private val BLUE = 0xFF1D4ED8.toInt()
    private val ROSE = 0xFFBE123C.toInt()
    private val ORANGE = 0xFFEA580C.toInt()
    private val TEAL = 0xFF0F766E.toInt()
    private val WHITE = 0xFFF8FAFC.toInt()

    val CASHFLOW_ROLES: List<RoleSpec> = listOf(
        // 1. Channel Brand Host / Cashflow Founder
        RoleSpec(
            id = "cashflow_host",
            displayLabel = "ক্যাশফ্লো হোস্ট / ফাউন্ডার (Cashflow Host)",
            keywords = listOf(
                "ক্যাশফ্লো হোস্ট", "ক্যাশফ্লো ফাউন্ডার", "ক্যাশফ্লো", "ক্যাশ ফ্লো", "বিজনেস হোস্ট",
                "বিজনেস উপস্থাপক", "অনলাইন ইনকাম হোস্ট", "চ্যানেল হোস্ট", "মাস্টার হোস্ট",
                "cashflow host", "cashflow founder", "cashflow", "cf_host", "business host", "main host"
            ),
            topHex = EMERALD_CORE, bottomHex = SLATE_DARK, accentHex = GOLD_BRIGHT,
            outfit = OutfitType.SHIRT_PANT, prop = PropType.PROFIT_ROCKET,
            beard = true, hasMoustache = true, badgeText = "CASHFLOW",
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),

        // 2. Business Strategist / Consultant
        RoleSpec(
            id = "business_strategist",
            displayLabel = "বিজনেস স্ট্র্যাটেজিস্ট / কনসালট্যান্ট",
            keywords = listOf(
                "বিজনেস স্ট্র্যাটেজিস্ট", "বিজনেস কনসালট্যান্ট", "ব্যবসা উপদেষ্টা", "স্ট্র্যাটেজিস্ট",
                "মার্কেট বিশ্লেষক", "কনসালট্যান্ট", "প্ল্যানার", "বিজনেস এক্সপার্ট",
                "business strategist", "business consultant", "strategist", "consultant", "biz_advisor"
            ),
            topHex = SLATE_MID, bottomHex = SLATE_DARK, accentHex = GOLD,
            outfit = OutfitType.SUIT_TIE, prop = PropType.LEDGER_BOOK,
            glasses = true, beard = true, badgeText = "STRATEGY",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // 3. Startup Founder / Solopreneur
        RoleSpec(
            id = "startup_founder",
            displayLabel = "স্টার্টআপ ফাউন্ডার / সোলোপ্রেনিউর",
            keywords = listOf(
                "স্টার্টআপ ফাউন্ডার", "সোলোপ্রেনিউর", "স্টার্টআপ মালিক", "ফাউন্ডার", "সিইও",
                "তরুণ উদ্যোক্তা", "নতুন ফাউন্ডার", "টেক উদ্যোক্তা",
                "startup founder", "solopreneur", "ceo", "founder", "startup_owner", "young founder"
            ),
            topHex = EMERALD_DARK, bottomHex = SLATE_MID, accentHex = EMERALD_BRIGHT,
            outfit = OutfitType.SHIRT_PANT, prop = PropType.LAPTOP,
            glasses = false, badgeText = "FOUNDER",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // 4. Low-Budget Entrepreneur (কম পুঁজির উদ্যোক্তা)
        RoleSpec(
            id = "low_budget_entrepreneur",
            displayLabel = "কম পুঁজির উদ্যোক্তা (Low-Budget Biz)",
            keywords = listOf(
                "কম পুঁজির উদ্যোক্তা", "কম পুঁজি", "ক্ষুদ্র উদ্যোক্তা", "নতুন ব্যবসায়ী", "নতুন ব্যবসায়ী",
                "হোম বিজনেস", "মাইক্রো উদ্যোক্তা", "স্বপ্নবাজ উদ্যোক্তা", "১০ হাজার", "পুঁজি ছাড়া",
                "low budget entrepreneur", "small business owner", "micro entrepreneur", "low_budget", "hustler"
            ),
            topHex = TEAL, bottomHex = SLATE_MID, accentHex = GOLD_BRIGHT,
            outfit = OutfitType.SHIRT_PANT, prop = PropType.CASH_BUNDLE,
            badgeText = "LOW-CAP",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // 5. E-Commerce & Dropshipping Seller
        RoleSpec(
            id = "ecommerce_dropshipper",
            displayLabel = "ই-কমার্স ও ড্রপশিপিং সেলার",
            keywords = listOf(
                "ড্রপশিপিং সেলার", "ড্রপশিপার", "ই-কমার্স সেলার", "ইকমার্স সেলার", "অনলাইন সেলার",
                "এফ-কমার্স উদ্যোক্তা", "ফেসবুক পেজ মালিক", "অনলাইন শপ", "পণ্য বিক্রেতা",
                "dropshipper", "dropshipping seller", "ecommerce seller", "fcommerce owner", "online seller", "ecom"
            ),
            topHex = ORANGE, bottomHex = SLATE_DARK, accentHex = GOLD_BRIGHT,
            outfit = OutfitType.SHIRT_PANT, prop = PropType.DELIVERY_PARCEL,
            badgeText = "ECOM",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // 6. Affiliate Marketer
        RoleSpec(
            id = "affiliate_marketer",
            displayLabel = "অ্যাফিলিয়েট মার্কেটার (Affiliate)",
            keywords = listOf(
                "অ্যাফিলিয়েট মার্কেটার", "অ্যাফিলিয়েট মার্কেটার", "অ্যাফিলিয়েট", "কমিশন মার্কেটার",
                "প্যাসিভ ইনকাম এক্সপার্ট", "প্রোডাক্ট রিভিউয়ার", "লিংক মার্কেটার",
                "affiliate marketer", "affiliate", "commission marketer", "passive income", "aff_marketer"
            ),
            topHex = CYAN, bottomHex = SLATE_DARK, accentHex = EMERALD_BRIGHT,
            outfit = OutfitType.SHIRT_PANT, prop = PropType.PHONE,
            badgeText = "AFFILIATE",
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),

        // 7. Freelancer / Fiverr-Upwork Top Seller
        RoleSpec(
            id = "freelancer_pro",
            displayLabel = "ফ্রিল্যান্সার / টপ রেটেড সেলার",
            keywords = listOf(
                "ফ্রিল্যান্সার", "ফাইভার সেলার", "আপওয়ার্ক সেলার", "আপওয়ার্ক সেলার", "টপ রেটেড",
                "রিমোট ওয়ার্কার", "অনলাইন কর্মী", "ডলার ইনকামকারী",
                "freelancer", "fiverr seller", "upwork seller", "top rated", "remote worker", "freelance_pro"
            ),
            topHex = EMERALD_BRIGHT, bottomHex = SLATE_DARK, accentHex = WHITE,
            outfit = OutfitType.SHIRT_PANT, headgear = Headgear.HEADSET, prop = PropType.LAPTOP,
            badgeText = "PRO",
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),

        // 8. Online Income Coach / Mentor
        RoleSpec(
            id = "online_income_coach",
            displayLabel = "অনলাইন ইনকাম কোচ / মেন্টর",
            keywords = listOf(
                "ইনকাম কোচ", "অনলাইন মেন্টর", "বিজনেস কোচ", "মেন্টর", "গুরু", "প্রশিক্ষক",
                "কোর্স ইন্সট্রাক্টর", "ইনকাম গাইড", "টিউটর",
                "income coach", "online coach", "business mentor", "course creator", "mentor", "coach"
            ),
            topHex = EMERALD_DARK, bottomHex = SLATE_DARK, accentHex = GOLD_BRIGHT,
            outfit = OutfitType.SUIT_TIE, prop = PropType.MIC,
            glasses = true, beard = true, badgeText = "COACH",
            fallbackScene = CharacterScene.TEACHER
        ),

        // 9. AI Expert / Prompt Engineer
        RoleSpec(
            id = "ai_prompt_engineer",
            displayLabel = "এআই এক্সপার্ট / প্রম্পট ইঞ্জিনিয়ার",
            keywords = listOf(
                "এআই এক্সপার্ট", "এআই বিশেষজ্ঞ", "প্রম্পট ইঞ্জিনিয়ার", "প্রম্পট ইঞ্জিনিয়ার", "এআই গুরু",
                "চ্যাটজিপিটি এক্সপার্ট", "জেমিনি এক্সপার্ট", "এআই ইঞ্জিনিয়ার", "এআই ট্রেইনার",
                "ai expert", "prompt engineer", "ai specialist", "chatgpt expert", "ai_eng", "llm engineer"
            ),
            topHex = VIOLET, bottomHex = SLATE_DARK, accentHex = 0xFF22D3EE.toInt(),
            outfit = OutfitType.SHIRT_PANT, headgear = Headgear.HEADSET, prop = PropType.LAPTOP,
            glasses = true, badgeText = "AI PRO",
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),

        // 10. AI Automation Architect (n8n / Zapier / Agent)
        RoleSpec(
            id = "ai_automation_architect",
            displayLabel = "এআই অটোমেশন আর্কিটেক্ট (No-Code AI)",
            keywords = listOf(
                "এআই অটোমেশন", "অটোমেশন এক্সপার্ট", "ওয়ার্কফ্লো আর্কিটেক্ট", "ওয়ার্কফ্লো আর্কিটেক্ট",
                "এজেন্ট বিল্ডার", "নো-কোড এক্সপার্ট", "এন৮এন", "জ্যাপিয়ার",
                "ai automation", "automation architect", "workflow builder", "n8n expert", "ai agent", "nocode"
            ),
            topHex = INDIGO, bottomHex = SLATE_DARK, accentHex = 0xFF38BDF8.toInt(),
            outfit = OutfitType.COAT_LAB, prop = PropType.LAPTOP,
            glasses = true, badgeText = "AUTO-AI",
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),

        // 11. SEO Specialist / Search Strategist
        RoleSpec(
            id = "seo_specialist",
            displayLabel = "এসইও স্পেশালিস্ট (SEO Expert)",
            keywords = listOf(
                "এসইও স্পেশালিস্ট", "এসইও এক্সপার্ট", "এসইও বিশেষজ্ঞ", "এসইও", "সার্চ এক্সপার্ট",
                "র‍্যাংকিং এক্সপার্ট", "কীওয়ার্ড বিশ্লেষক", "কীওয়ার্ড এক্সপার্ট", "গুগল র‍্যাংক",
                "seo specialist", "seo expert", "seo", "search strategist", "keyword analyst", "seo_pro"
            ),
            topHex = BLUE, bottomHex = SLATE_DARK, accentHex = EMERALD_BRIGHT,
            outfit = OutfitType.SHIRT_PANT, prop = PropType.MAGNIFYING_GLASS,
            glasses = true, badgeText = "SEO #1",
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),

        // 12. Digital Marketer / Paid Ads Manager
        RoleSpec(
            id = "digital_marketer",
            displayLabel = "ডিজিটাল মার্কেটার / অ্যাডস ম্যানেজার",
            keywords = listOf(
                "ডিজিটাল মার্কেটার", "অ্যাডস ম্যানেজার", "ফেসবুক অ্যাডস", "গুগল অ্যাডস", "মার্কেটার",
                "মিডিয়া বায়ার", "মিডিয়া বায়ার", "মার্কেটিং এক্সপার্ট", "ক্যাম্পেইন ম্যানেজার", "মার্কেটিং",
                "digital marketer", "ads manager", "media buyer", "fb ads expert", "marketing expert", "marketer"
            ),
            topHex = ROSE, bottomHex = SLATE_DARK, accentHex = GOLD_BRIGHT,
            outfit = OutfitType.SUIT_TIE, prop = PropType.PROFIT_ROCKET,
            badgeText = "ADS",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // 13. Social Media Growth Manager (Female)
        RoleSpec(
            id = "social_media_manager",
            displayLabel = "সোশ্যাল মিডিয়া গ্রোথ ম্যানেজার",
            keywords = listOf(
                "সোশ্যাল মিডিয়া ম্যানেজার", "সোশ্যাল মিডিয়া ম্যানেজার", "গ্রোথ ম্যানেজার", "কমিউনিটি ম্যানেজার",
                "পেইজ ম্যানেজার", "ব্র্যান্ড ম্যানেজার", "ইন্সটাগ্রাম মার্কেটার", "টিকটক মার্কেটার",
                "social media manager", "smm", "growth manager", "brand manager", "community manager"
            ),
            topHex = 0xFFDB2777.toInt(), bottomHex = SLATE_DARK, accentHex = GOLD_BRIGHT,
            outfit = OutfitType.SALWAR_KAMEEZ, headgear = Headgear.HIJAB, prop = PropType.PHONE,
            hasBangles = true, isFemale = true, badgeText = "SMM",
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),

        // 14. Content Creator / YouTuber
        RoleSpec(
            id = "content_creator_youtuber",
            displayLabel = "কন্টেন্ট ক্রিয়েটর / ইউটিউবার",
            keywords = listOf(
                "কন্টেন্ট ক্রিয়েটর", "কন্টেন্ট ক্রিয়েটর", "ইউটিউবার", "ভ্লগার", "ভিডিও ক্রিয়েটর",
                "ইনফ্লুয়েন্সার", "ক্রিয়েটর", "ক্রিয়েটর", "ফেসবুক ক্রিয়েটর",
                "content creator", "youtuber", "vlogger", "video creator", "influencer", "creator"
            ),
            topHex = 0xFFDC2626.toInt(), bottomHex = SLATE_DARK, accentHex = WHITE,
            outfit = OutfitType.SHIRT_PANT, prop = PropType.CAMERA,
            badgeText = "CREATOR",
            fallbackScene = CharacterScene.MODERN_EXPLAINER_MAN
        ),

        // 15. Video Editor / Scriptwriter
        RoleSpec(
            id = "video_editor_writer",
            displayLabel = "ভিডিও এডিটর / স্ক্রিপ্টরাইটার",
            keywords = listOf(
                "ভিডিও এডিটর", "এডিটর", "মোশন ডিজাইনার", "স্ক্রিপ্টরাইটার", "কপিরাইটার",
                "রাইটার", "কন্টেন্ট রাইটার", "ক্যাপকাট এডিটর", "প্রিমিয়ার এডিটর",
                "video editor", "motion designer", "scriptwriter", "copywriter", "content writer", "editor"
            ),
            topHex = 0xFF6D28D9.toInt(), bottomHex = SLATE_DARK, accentHex = 0xFFF472B6.toInt(),
            outfit = OutfitType.SHIRT_PANT, headgear = Headgear.HEADSET, prop = PropType.LAPTOP,
            badgeText = "EDITOR",
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),

        // 16. Graphic & Canva Designer (Female)
        RoleSpec(
            id = "graphic_canva_designer",
            displayLabel = "গ্রাফিক ও ক্যানভা ডিজাইনার",
            keywords = listOf(
                "গ্রাফিক ডিজাইনার", "ক্যানভা ডিজাইনার", "লোগো ডিজাইনার", "থাম্বনেইল ডিজাইনার",
                "ইউআই ডিজাইনার", "ডিজাইনার", "ব্র্যান্ড ডিজাইনার",
                "graphic designer", "canva designer", "ui designer", "thumbnail designer", "designer"
            ),
            topHex = 0xFF0284C7.toInt(), bottomHex = SLATE_DARK, accentHex = 0xFFFDE047.toInt(),
            outfit = OutfitType.SALWAR_KAMEEZ, prop = PropType.LAPTOP,
            hasBangles = true, isFemale = true, badgeText = "DESIGN",
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        ),

        // 17. Web & No-Code Developer
        RoleSpec(
            id = "web_nocode_dev",
            displayLabel = "ওয়েব ও নো-কোড ডেভেলপার",
            keywords = listOf(
                "ওয়েব ডেভেলপার", "ওয়েব ডেভেলপার", "অ্যাপ ডেভেলপার", "ডেভেলপার", "কোডার",
                "প্রোগ্রামার", "সফটওয়্যার ইঞ্জিনিয়ার", "ওয়ার্ডপ্রেস ডেভেলপার", "শপিফাই ডেভেলপার",
                "web developer", "app developer", "developer", "coder", "wordpress dev", "shopify dev"
            ),
            topHex = 0xFF0E7490.toInt(), bottomHex = SLATE_DARK, accentHex = 0xFF67E8F9.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.LAPTOP,
            glasses = true, badgeText = "DEV",
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),

        // 18. SaaS Builder / Tech Entrepreneur
        RoleSpec(
            id = "saas_builder",
            displayLabel = "সাস বিল্ডার / প্রোডাক্ট ওনার",
            keywords = listOf(
                "সাস বিল্ডার", "প্রোডাক্ট ওনার", "মাইক্রো সাস", "অ্যাপ মালিক", "প্ল্যাটফর্ম মালিক",
                "সফটওয়্যার ফাউন্ডার", "সাবস্ক্রিপশন বিজনেস",
                "saas builder", "micro saas", "product owner", "saas founder", "indie hacker"
            ),
            topHex = 0xFF1E3A8A.toInt(), bottomHex = SLATE_DARK, accentHex = EMERALD_BRIGHT,
            outfit = OutfitType.SUIT_TIE, prop = PropType.PROFIT_ROCKET,
            glasses = false, badgeText = "SAAS",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // 19. Accountant / ROI & Profit-Loss Analyst
        RoleSpec(
            id = "roi_accountant",
            displayLabel = "হিসাবরক্ষক / লাভ-ক্ষতি বিশ্লেষক (ROI)",
            keywords = listOf(
                "হিসাবরক্ষক", "অ্যাকাউন্ট্যান্ট", "লাভ-ক্ষতি বিশ্লেষক", "ফিন্যান্স এক্সপার্ট", "আরওআই বিশ্লেষক",
                "বাজেট বিশ্লেষক", "ট্যাক্স উপদেষ্টা", "অডিটর", "হিসাববিদ",
                "accountant", "roi analyst", "finance analyst", "cfo", "bookkeeper", "profit loss analyst"
            ),
            topHex = 0xFF14532D.toInt(), bottomHex = SLATE_DARK, accentHex = GOLD_BRIGHT,
            outfit = OutfitType.SUIT_TIE, prop = PropType.LEDGER_BOOK,
            glasses = true, badgeText = "ROI",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // 20. Investor / Angel Mentor
        RoleSpec(
            id = "investor_angel",
            displayLabel = "বিনিয়োগকারী / অ্যাঞ্জেল ইনভেস্টর",
            keywords = listOf(
                "বিনিয়োগকারী", "বিনিয়োগকারী", "ইনভেস্টর", "অ্যাঞ্জেল ইনভেস্টর", "ভেঞ্চার ক্যাপিটাল",
                "ফান্ডার", "শেয়ারহোল্ডার", "পার্টনার", "স্পন্সর",
                "investor", "angel investor", "vc", "venture capitalist", "sponsor", "partner"
            ),
            topHex = 0xFF1C1917.toInt(), bottomHex = 0xFF0C0A09.toInt(), accentHex = GOLD,
            outfit = OutfitType.SUIT_TIE, prop = PropType.BRIEFCASE,
            glasses = true, beard = true, badgeText = "INVESTOR",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // 21. Digital Agency Owner
        RoleSpec(
            id = "agency_owner",
            displayLabel = "ডিজিটাল এজেন্সি মালিক (Agency Owner)",
            keywords = listOf(
                "এজেন্সি মালিক", "ডিজিটাল এজেন্সি", "মার্কেটিং এজেন্সি", "টিম লিডার", "বিজনেস মালিক",
                "এজেন্সি ওনার", "আইটি এজেন্সি", "এজেন্সি হেড",
                "agency owner", "digital agency", "marketing agency", "team lead", "agency_head"
            ),
            topHex = EMERALD_CORE, bottomHex = SLATE_MID, accentHex = GOLD,
            outfit = OutfitType.SUIT_TIE, prop = PropType.BRIEFCASE,
            hasMoustache = true, badgeText = "AGENCY",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // 22. Skeptical Friend / Doubter (Common story foil)
        RoleSpec(
            id = "skeptical_friend",
            displayLabel = "সন্দিহান বন্ধু / অবিশ্বাসী দর্শক",
            keywords = listOf(
                "সন্দিহান বন্ধু", "অবিশ্বাসী বন্ধু", "সন্দেহবাদী", "হতাশ বন্ধু", "সাধারণ বন্ধু",
                "নতুন দর্শক", "প্রশ্নকর্তা", "বন্ধুর কথা",
                "skeptical friend", "doubter", "beginner friend", "questioner", "curious viewer"
            ),
            topHex = 0xFF475569.toInt(), bottomHex = SLATE_DARK, accentHex = 0xFFFCA5A5.toInt(),
            outfit = OutfitType.SHIRT_PANT, prop = PropType.EMPTY_WALLET,
            badgeText = "ASKER",
            fallbackScene = CharacterScene.STUDENT_YOUTH
        ),

        // 23. Foreign Remote Client (International buyer)
        RoleSpec(
            id = "foreign_client",
            displayLabel = "বিদেশি ক্লায়েন্ট (International Client)",
            keywords = listOf(
                "বিদেশি ক্লায়েন্ট", "বিদেশী ক্লায়েন্ট", "ফরেন ক্লায়েন্ট", "ইউএস ক্লায়েন্ট", "ক্লায়েন্ট",
                "ক্লায়েন্ট", "বায়ার", "বায়ার", "ইন্টারন্যাশনাল বায়ার",
                "foreign client", "us client", "uk client", "international buyer", "remote client", "buyer"
            ),
            topHex = 0xFF2563EB.toInt(), bottomHex = 0xFF1E293B.toInt(), accentHex = 0xFF93C5FD.toInt(),
            skinHex = 0xFFF1C27D.toInt(), hairHex = 0xFF78350F.toInt(),
            outfit = OutfitType.SUIT_TIE, prop = PropType.VIDEO_CALL_PHONE,
            badgeText = "CLIENT",
            fallbackScene = CharacterScene.BUSINESSMAN
        ),

        // 24. Female Online Entrepreneur (উদ্যোক্তা আপু)
        RoleSpec(
            id = "female_online_entrepreneur",
            displayLabel = "নারী অনলাইন উদ্যোক্তা (উদ্যোক্তা আপু)",
            keywords = listOf(
                "উদ্যোক্তা আপু", "নারী উদ্যোক্তা", "মহিলা উদ্যোক্তা", "অনলাইন উদ্যোক্তা আপু",
                "হোমমেড বিজনেস", "বুটিক মালিক", "গৃহিণী উদ্যোক্তা", "মহিলা ব্যবসায়ী",
                "female entrepreneur", "woman founder", "boutique owner", "home business woman", "apu_biz"
            ),
            topHex = EMERALD_CORE, bottomHex = SLATE_DARK, accentHex = GOLD_BRIGHT,
            outfit = OutfitType.SALWAR_KAMEEZ, headgear = Headgear.HIJAB, prop = PropType.DELIVERY_PARCEL,
            hasBangles = true, isFemale = true, badgeText = "FOUNDER",
            fallbackScene = CharacterScene.ELDERLY_SAREE_WOMAN
        )
    )
}
