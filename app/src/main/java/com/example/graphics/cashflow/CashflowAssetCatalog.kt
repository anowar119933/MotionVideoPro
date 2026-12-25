package com.example.graphics.cashflow

import com.example.data.BengaliKeywordMatcher
import com.example.graphics.TechIconMotion

enum class CashflowAssetFolder(
    val title: String,
    val topHex: Int,
    val bottomHex: Int,
    val glowHex: Int,
    val rimHex: Int
) {
    BUSINESS_INCOME(
        "ব্যবসা ও ইনকাম",
        0xFF047857.toInt(),
        0xFF022C22.toInt(),
        0xFF10B981.toInt(),
        0xFFFDE047.toInt()
    ),
    AI_TOOLS(
        "সকল AI টুলস",
        0xFF6D28D9.toInt(),
        0xFF1E1B4B.toInt(),
        0xFF22D3EE.toInt(),
        0xFFA78BFA.toInt()
    ),
    MARKETING_SEO(
        "মার্কেটিং ও SEO",
        0xFF1D4ED8.toInt(),
        0xFF0F172A.toInt(),
        0xFF34D399.toInt(),
        0xFF38BDF8.toInt()
    ),
    CREATOR_MONETIZATION(
        "ক্রিয়েটর ও মনিটাইজেশন",
        0xFFBE123C.toInt(),
        0xFF1F0A14.toInt(),
        0xFFF59E0B.toInt(),
        0xFFFDA4AF.toInt()
    )
}

enum class CashflowAssetId {
    // BUSINESS_INCOME (13)
    CF_BRAND_BADGE,
    CF_LOW_BUDGET_STARTUP,
    CF_ROI_CALCULATOR,
    CF_PROFIT_MARGIN,
    CF_PASSIVE_INCOME,
    CF_BREAK_EVEN,
    CF_UNIT_ECONOMICS,
    CF_SUBSCRIPTION_MRR,
    CF_WHOLESALE_RETAIL,
    CF_DROPSHIPPING,
    CF_PRINT_ON_DEMAND,
    CF_MICRO_SAAS,
    CF_FREELANCE_GIG,

    // AI_TOOLS (12)
    AI_CHATGPT,
    AI_CLAUDE,
    AI_GEMINI,
    AI_MIDJOURNEY,
    AI_VIDEO_RUNWAY_SORA,
    AI_ELEVENLABS_VOICE,
    AI_N8N_AUTOMATION,
    AI_CURSOR_CODE,
    AI_PERPLEXITY,
    AI_SUNO_MUSIC,
    AI_CANVA_AI,
    AI_CAPCUT_AI,

    // MARKETING_SEO (14)
    SEO_GOOGLE_RANK_ONE,
    SEO_KEYWORD_RESEARCH,
    SEO_ON_PAGE,
    SEO_BACKLINK_GRAPH,
    SEO_LOCAL_GMB,
    SEO_CTR_BOOST,
    MKT_META_ADS,
    MKT_GOOGLE_ADS,
    MKT_TIKTOK_ADS,
    MKT_SALES_FUNNEL,
    MKT_EMAIL_SEQUENCE,
    MKT_RETARGETING_PIXEL,
    MKT_CONVERSION_RATE,
    MKT_AB_TEST,

    // CREATOR_MONETIZATION (6)
    CR_YOUTUBE_ADSENSE,
    CR_FB_MONETIZATION,
    CR_AFFILIATE_FUNNEL,
    CR_DIGITAL_COURSE,
    CR_SPONSORSHIP,
    CR_VIRAL_HOOK
}

data class CashflowAssetSpec(
    val id: CashflowAssetId,
    val folder: CashflowAssetFolder,
    val badgeText: String,
    val heroTitle: String,
    val traits: List<String>,
    val keywords: List<String>,
    val motion: TechIconMotion = TechIconMotion.FLOAT_PULSE,
    val isHeroCard: Boolean = false
)

object CashflowAssetCatalog {

    val allSpecs: List<CashflowAssetSpec> = listOf(
        // BUSINESS_INCOME
        CashflowAssetSpec(
            CashflowAssetId.CF_BRAND_BADGE, CashflowAssetFolder.BUSINESS_INCOME, "CASHFLOW",
            "ক্যাশফ্লো — ব্যবসা ও অনলাইন ইনকাম",
            listOf("কম পুঁজি", "লাভ-ক্ষতি", "AI ও SEO"),
            listOf("cashflow badge", "ক্যাশফ্লো ব্যাজ", "ক্যাশফ্লো লোগো", "cashflow logo", "ক্যাশফ্লো গাইড", "cashflow brand"),
            TechIconMotion.FLIP_3D, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.CF_LOW_BUDGET_STARTUP, CashflowAssetFolder.BUSINESS_INCOME, "কম পুঁজি",
            "কম পুঁজিতে স্টার্টআপ আইডিয়া",
            listOf("১০ হাজার টাকা", "হোম স্টার্ট", "দ্রুত রিটার্ন"),
            listOf("low budget startup", "কম পুঁজিতে ব্যবসা", "কম পুঁজি স্টার্টআপ", "কম পুঁজি", "ছোট পুঁজি", "small startup"),
            TechIconMotion.ROCKET_GLIDE, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.CF_ROI_CALCULATOR, CashflowAssetFolder.BUSINESS_INCOME, "ROI",
            "ROI ও লাভ-ক্ষতির হিসাব",
            listOf("খরচ হিসাব", "নিট লাভ", "রিটার্ন %"),
            listOf("roi calculator", "আরওআই", "লাভ-ক্ষতি ক্যালকুলেটর", "লাভ ক্ষতির হিসাব", "লাভ-ক্ষতির হিসাব", "roi হিসাব", "roi"),
            TechIconMotion.FLOAT_PULSE, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.CF_PROFIT_MARGIN, CashflowAssetFolder.BUSINESS_INCOME, "PROFIT",
            "প্রফিট মার্জিন ও গ্রোথ",
            listOf("গ্রস মার্জিন", "নিট লাভ", "ক্যাশফ্লো"),
            listOf("profit margin", "প্রফিট মার্জিন", "মুনাফা", "লাভের হার", "net profit"),
            TechIconMotion.FLOAT_PULSE, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.CF_PASSIVE_INCOME, CashflowAssetFolder.BUSINESS_INCOME, "PASSIVE",
            "প্যাসিভ ইনকাম সিস্টেম",
            listOf("অটোমেটেড", "মাসিক আয়", "ডলার ইনকাম"),
            listOf("passive income", "প্যাসিভ ইনকাম", "ঘুমিয়ে আয়", "স্বয়ংক্রিয় আয়", "automated income"),
            TechIconMotion.BOUNCE_POP
        ),
        CashflowAssetSpec(
            CashflowAssetId.CF_BREAK_EVEN, CashflowAssetFolder.BUSINESS_INCOME, "BREAK-EVEN",
            "ব্রেক-ইভেন পয়েন্ট বিশ্লেষণ",
            listOf("খরচ = আয়", "জিরো লস", "সেফ জোন"),
            listOf("break even", "ব্রেক-ইভেন", "ব্রেক ইভেন", "আসল ওঠা", "breakeven"),
            TechIconMotion.FLOAT_PULSE
        ),
        CashflowAssetSpec(
            CashflowAssetId.CF_UNIT_ECONOMICS, CashflowAssetFolder.BUSINESS_INCOME, "UNIT",
            "ইউনিট ইকোনমিক্স ও প্রাইসিং",
            listOf("CAC", "LTV", "প্রতি ইউনিট লাভ"),
            listOf("unit economics", "ইউনিট ইকোনমিক্স", "প্রাইসিং স্ট্র্যাটেজি", "cac ltv"),
            TechIconMotion.BOUNCE_POP
        ),
        CashflowAssetSpec(
            CashflowAssetId.CF_SUBSCRIPTION_MRR, CashflowAssetFolder.BUSINESS_INCOME, "MRR",
            "সাবস্ক্রিপশন ও মাসিক MRR",
            listOf("রেকারিং আয়", "রিটেনশন", "স্কেলেবল"),
            listOf("subscription mrr", "mrr", "সাবস্ক্রিপশন বিজনেস", "রেকারিং ইনকাম", "recurring revenue"),
            TechIconMotion.FLIP_3D
        ),
        CashflowAssetSpec(
            CashflowAssetId.CF_WHOLESALE_RETAIL, CashflowAssetFolder.BUSINESS_INCOME, "WHOLESALE",
            "পাইকারি ও খুচরা ব্যবসা",
            listOf("সোর্সিং", "মার্জিন", "বাল্ক সেল"),
            listOf("wholesale retail", "পাইকারি ব্যবসা", "খুচরা ব্যবসা", "সোর্সিং", "পাইকারি"),
            TechIconMotion.BOUNCE_POP
        ),
        CashflowAssetSpec(
            CashflowAssetId.CF_DROPSHIPPING, CashflowAssetFolder.BUSINESS_INCOME, "DROP",
            "ড্রপশিপিং ই-কমার্স মডেল",
            listOf("নো স্টক", "ডিরেক্ট শিপ", "হাই মার্জিন"),
            listOf("dropshipping", "ড্রপশিপিং", "ড্রপশিপিং মডেল", "নো স্টক বিজনেস", "order fulfillment"),
            TechIconMotion.ROCKET_GLIDE, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.CF_PRINT_ON_DEMAND, CashflowAssetFolder.BUSINESS_INCOME, "POD",
            "প্রিন্ট-অন-ডিমান্ড (POD)",
            listOf("টি-শার্ট", "মগ ও ডিজাইন", "গ্লোবাল সেল"),
            listOf("print on demand", "প্রিন্ট অন ডিমান্ড", "টি-শার্ট ব্যবসা", "pod business"),
            TechIconMotion.BOUNCE_POP
        ),
        CashflowAssetSpec(
            CashflowAssetId.CF_MICRO_SAAS, CashflowAssetFolder.BUSINESS_INCOME, "SAAS",
            "মাইক্রো-সাস ও অ্যাপ বিজনেস",
            listOf("নো-কোড", "মাসিক প্ল্যান", "উচ্চ ভ্যালু"),
            listOf("micro saas", "মাইক্রো সাস", "সাস বিজনেস", "saas product", "saas"),
            TechIconMotion.ROCKET_GLIDE
        ),
        CashflowAssetSpec(
            CashflowAssetId.CF_FREELANCE_GIG, CashflowAssetFolder.BUSINESS_INCOME, "GIG $",
            "ফ্রিল্যান্সিং গিগ ও ডলার আয়",
            listOf("Fiverr/Upwork", "বিদেশি ক্লায়েন্ট", "পেওনিয়ার"),
            listOf("freelance gig", "ফ্রিল্যান্সিং গিগ", "ডলার ইনকাম", "ফ্রিল্যান্স", "fiverr gig", "upwork job"),
            TechIconMotion.FLIP_3D, isHeroCard = true
        ),

        // AI_TOOLS
        CashflowAssetSpec(
            CashflowAssetId.AI_CHATGPT, CashflowAssetFolder.AI_TOOLS, "ChatGPT",
            "ChatGPT — AI স্ক্রিপ্ট ও আইডিয়া",
            listOf("প্রম্পট", "কনটেন্ট", "১০x গতি"),
            listOf("chatgpt", "চ্যাটজিপিটি", "gpt-4", "gpt", "openai"),
            TechIconMotion.SPIN_GEAR, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.AI_CLAUDE, CashflowAssetFolder.AI_TOOLS, "Claude",
            "Claude AI — ডিপ রাইটিং ও কোড",
            listOf("দীর্ঘ স্ক্রিপ্ট", "কোডিং", "রিসার্চ"),
            listOf("claude ai", "claude", "ক্লড", "ক্লড এআই", "anthropic"),
            TechIconMotion.FLOAT_PULSE
        ),
        CashflowAssetSpec(
            CashflowAssetId.AI_GEMINI, CashflowAssetFolder.AI_TOOLS, "Gemini",
            "Gemini AI — মাল্টিমোডাল অ্যাসিস্ট্যান্ট",
            listOf("ভিডিও ও ছবি", "রিসার্চ", "গুগল ইন্টিগ্রেট"),
            listOf("gemini ai", "gemini", "জেমিনি", "জেমিনি এআই"),
            TechIconMotion.SPIN_GEAR, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.AI_MIDJOURNEY, CashflowAssetFolder.AI_TOOLS, "Midjourney",
            "Midjourney — AI ইমেজ ও থাম্বনেইল",
            listOf("প্রফেশনাল আর্ট", "থাম্বনেইল", "ব্র্যান্ডিং"),
            listOf("midjourney", "মিডজার্নি", "ai image", "এআই ছবি", "flux ai"),
            TechIconMotion.BOUNCE_POP
        ),
        CashflowAssetSpec(
            CashflowAssetId.AI_VIDEO_RUNWAY_SORA, CashflowAssetFolder.AI_TOOLS, "Video AI",
            "Runway / Sora — AI ভিডিও জেনারেটর",
            listOf("টেক্সট টু ভিডিও", "রিলস", "সিনেমাটিক"),
            listOf("runway sora video ai", "runway", "sora", "kling", "veo", "ভিডিও এআই", "ai video"),
            TechIconMotion.ROCKET_GLIDE
        ),
        CashflowAssetSpec(
            CashflowAssetId.AI_ELEVENLABS_VOICE, CashflowAssetFolder.AI_TOOLS, "Voice AI",
            "ElevenLabs — AI ভয়েসওভার",
            listOf("ন্যাচারাল ভয়েস", "মাল্টি ল্যাং", "অডিও বুক"),
            listOf("elevenlabs voice ai", "elevenlabs", "ইলেভেনল্যাবস", "ভয়েস এআই", "voice ai", "ai voice"),
            TechIconMotion.WAVE_BEAT
        ),
        CashflowAssetSpec(
            CashflowAssetId.AI_N8N_AUTOMATION, CashflowAssetFolder.AI_TOOLS, "n8n Auto",
            "n8n / Zapier — AI অটোমেশন",
            listOf("এআই এজেন্ট", "নো-কোড", "২৪/৭ কাজ"),
            listOf("n8n automation", "n8n", "এন৮এন", "জ্যাপিয়ার", "zapier", "make.com", "এআই অটোমেশন", "ai automation", "ai agent"),
            TechIconMotion.SPIN_GEAR, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.AI_CURSOR_CODE, CashflowAssetFolder.AI_TOOLS, "Cursor AI",
            "Cursor — AI কোডিং ও অ্যাপ বিল্ড",
            listOf("ফুল অ্যাপ", "দ্রুত ডেভ", "বাগ ফিক্স"),
            listOf("cursor ai code", "cursor ai", "cursor", "কার্সার", "এআই কোডিং", "ai coding"),
            TechIconMotion.FLOAT_PULSE
        ),
        CashflowAssetSpec(
            CashflowAssetId.AI_PERPLEXITY, CashflowAssetFolder.AI_TOOLS, "Research",
            "Perplexity — AI মার্কেট রিসার্চ",
            listOf("রিয়েলটাইম ডেটা", "সোর্স সহ", "ফ্যাক্ট চেক"),
            listOf("perplexity research", "perplexity", "পারপ্লেক্সিটি", "মার্কেট রিসার্চ"),
            TechIconMotion.FLOAT_PULSE
        ),
        CashflowAssetSpec(
            CashflowAssetId.AI_SUNO_MUSIC, CashflowAssetFolder.AI_TOOLS, "Suno AI",
            "Suno AI — কপিরাইট-ফ্রি মিউজিক",
            listOf("ব্যাকগ্রাউন্ড মিউজিক", "গান তৈরি", "ইউটিউব সেফ"),
            listOf("suno music ai", "suno", "সুনো", "এআই মিউজিক", "ai music"),
            TechIconMotion.WAVE_BEAT
        ),
        CashflowAssetSpec(
            CashflowAssetId.AI_CANVA_AI, CashflowAssetFolder.AI_TOOLS, "Canva AI",
            "Canva AI — দ্রুত ডিজাইন ও থাম্বনেইল",
            listOf("ম্যাজিক ডিজাইন", "পোস্টার", "ব্যানার"),
            listOf("canva ai", "ক্যানভা এআই", "canva", "ক্যানভা", "thumbnail design"),
            TechIconMotion.BOUNCE_POP
        ),
        CashflowAssetSpec(
            CashflowAssetId.AI_CAPCUT_AI, CashflowAssetFolder.AI_TOOLS, "CapCut AI",
            "CapCut AI — স্মার্ট ভিডিও এডিটিং",
            listOf("অটো ক্যাপশন", "ভাইরাল টেমপ্লেট", "রিলস এডিট"),
            listOf("capcut ai", "ক্যাপকাট এআই", "capcut", "ক্যাপকাট", "video editing ai"),
            TechIconMotion.FLOAT_PULSE
        ),

        // MARKETING_SEO
        CashflowAssetSpec(
            CashflowAssetId.SEO_GOOGLE_RANK_ONE, CashflowAssetFolder.MARKETING_SEO, "SEO #1",
            "গুগল #১ SEO র‍্যাংকিং কৌশল",
            listOf("ফ্রি ট্রাফিক", "অর্গানিক গ্রোথ", "টপ পজিশন"),
            listOf("google #1 seo rank", "google seo rank", "seo rank", "গুগলে এক নম্বর", "র‍্যাংকিং", "seo #1", "এসইও র‍্যাংক", "এসইও"),
            TechIconMotion.ROCKET_GLIDE, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.SEO_KEYWORD_RESEARCH, CashflowAssetFolder.MARKETING_SEO, "KEYWORD",
            "কীওয়ার্ড রিসার্চ ও সার্চ ইনটেন্ট",
            listOf("লো কম্পিটিশন", "হাই ভলিউম", "বাইং কিওয়ার্ড"),
            listOf("keyword research", "কীওয়ার্ড রিসার্চ", "কীওয়ার্ড রিসার্চ", "কিওয়ার্ড", "ahrefs", "semrush"),
            TechIconMotion.FLOAT_PULSE
        ),
        CashflowAssetSpec(
            CashflowAssetId.SEO_ON_PAGE, CashflowAssetFolder.MARKETING_SEO, "ON-PAGE",
            "অন-পেজ ও টেকনিক্যাল SEO",
            listOf("টাইটেল ও মেটা", "স্পিড স্কোর", "স্কিমা"),
            listOf("on page seo", "অন-পেজ এসইও", "অন পেজ এসইও", "technical seo", "টেকনিক্যাল এসইও"),
            TechIconMotion.BOUNCE_POP
        ),
        CashflowAssetSpec(
            CashflowAssetId.SEO_BACKLINK_GRAPH, CashflowAssetFolder.MARKETING_SEO, "BACKLINK",
            "হাই-অথরিটি ব্যাকলিংক নেটওয়ার্ক",
            listOf("DA / DR", "অথরিটি", "অর্গানিক বুস্ট"),
            listOf("backlink graph", "ব্যাকলিংক", "backlink", "off page seo", "domain authority"),
            TechIconMotion.SPIN_GEAR
        ),
        CashflowAssetSpec(
            CashflowAssetId.SEO_LOCAL_GMB, CashflowAssetFolder.MARKETING_SEO, "LOCAL SEO",
            "লোকাল SEO ও গুগল ম্যাপ বিজনেস",
            listOf("GMB প্রোফাইল", "লোকাল কাস্টমার", "রিভিউ গ্রোথ"),
            listOf("local seo gmb", "local seo", "লোকাল এসইও", "google my business", "gmb"),
            TechIconMotion.WAVE_BEAT
        ),
        CashflowAssetSpec(
            CashflowAssetId.SEO_CTR_BOOST, CashflowAssetFolder.MARKETING_SEO, "CTR+",
            "CTR ও ক্লিক বুস্ট অপ্টিমাইজেশন",
            listOf("আকর্ষণীয় টাইটেল", "থাম্বনেইল", "বেশি ভিউ"),
            listOf("ctr boost", "সিটিআর", "ctr", "click through rate"),
            TechIconMotion.ROCKET_GLIDE
        ),
        CashflowAssetSpec(
            CashflowAssetId.MKT_META_ADS, CashflowAssetFolder.MARKETING_SEO, "META ADS",
            "Facebook ও Meta Ads — টার্গেটেড সেল",
            listOf("পিক্সেল", "লুকআলাইক", "ROAS ৩x+"),
            listOf("meta fb ads", "meta ads", "fb ads", "ফেসবুক অ্যাডস", "ফেসবুক মার্কেটিং", "meta marketing", "বুটস্ট", "বুস্ট"),
            TechIconMotion.FLOAT_PULSE, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.MKT_GOOGLE_ADS, CashflowAssetFolder.MARKETING_SEO, "G-ADS",
            "Google Ads — হাই-ইনটেন্ট ক্রেতা",
            listOf("সার্চ অ্যাড", "ইউটিউব অ্যাড", "CPC কন্ট্রোল"),
            listOf("google ads", "গুগল অ্যাডস", "ppc", "search ads"),
            TechIconMotion.FLOAT_PULSE
        ),
        CashflowAssetSpec(
            CashflowAssetId.MKT_TIKTOK_ADS, CashflowAssetFolder.MARKETING_SEO, "TIKTOK",
            "TikTok Ads ও শর্ট ভিডিও গ্রোথ",
            listOf("ভাইরাল রিচ", "কম খরচে ভিউ", "ই-কম সেলস"),
            listOf("tiktok ads", "টিকটক অ্যাডস", "tiktok marketing", "টিকটক মার্কেটিং"),
            TechIconMotion.BOUNCE_POP
        ),
        CashflowAssetSpec(
            CashflowAssetId.MKT_SALES_FUNNEL, CashflowAssetFolder.MARKETING_SEO, "FUNNEL",
            "সেলস ফানেল ও লিড কনভার্সন",
            listOf("Awareness", "Interest", "Purchase"),
            listOf("sales funnel", "সেলস ফানেল", "ফানেল", "lead funnel", "marketing funnel"),
            TechIconMotion.FLOAT_PULSE, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.MKT_EMAIL_SEQUENCE, CashflowAssetFolder.MARKETING_SEO, "EMAIL",
            "ইমেইল মার্কেটিং ও অটো সিকোয়েন্স",
            listOf("নিউজলেটার", "অটো ফলোআপ", "হাই ROI"),
            listOf("email sequence", "email marketing", "ইমেইল মার্কেটিং", "নিউজলেটার", "newsletter"),
            TechIconMotion.BOUNCE_POP
        ),
        CashflowAssetSpec(
            CashflowAssetId.MKT_RETARGETING_PIXEL, CashflowAssetFolder.MARKETING_SEO, "PIXEL",
            "রিটার্গেটিং পিক্সেল ও অডিয়েন্স ট্র্যাকিং",
            listOf("ওয়ার্ম অডিয়েন্স", "কম অ্যাড খরচ", "বেশি সেলস"),
            listOf("retargeting pixel", "রিটার্গেটিং পিক্সেল", "পিক্সেল", "retargeting", "facebook pixel"),
            TechIconMotion.WAVE_BEAT
        ),
        CashflowAssetSpec(
            CashflowAssetId.MKT_CONVERSION_RATE, CashflowAssetFolder.MARKETING_SEO, "CRO %",
            "কনভার্সন রেট অপ্টিমাইজেশন (CRO)",
            listOf("ল্যান্ডিং পেজ", "স্পিড", "CTA বাটন"),
            listOf("conversion rate", "কনভার্সন রেট", "cro", "landing page"),
            TechIconMotion.ROCKET_GLIDE
        ),
        CashflowAssetSpec(
            CashflowAssetId.MKT_AB_TEST, CashflowAssetFolder.MARKETING_SEO, "A/B TEST",
            "A/B টেস্টিং ও ডেটা-ড্রিভেন মার্কেটিং",
            listOf("ভ্যারিয়েন্ট A", "ভ্যারিয়েন্ট B", "উইনার অ্যাড"),
            listOf("ab test", "a/b test", "এবি টেস্ট", "split test"),
            TechIconMotion.BOUNCE_POP
        ),

        // CREATOR_MONETIZATION
        CashflowAssetSpec(
            CashflowAssetId.CR_YOUTUBE_ADSENSE, CashflowAssetFolder.CREATOR_MONETIZATION, "ADSENSE",
            "YouTube AdSense মনিটাইজেশন",
            listOf("১k সাবস্ক্রাইবার", "৪k ওয়াচটাইম", "ডলার পেমেন্ট"),
            listOf("youtube adsense", "ইউটিউব অ্যাডসেন্স", "অ্যাডসেন্স", "adsense", "ইউটিউব ইনকাম"),
            TechIconMotion.FLIP_3D, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.CR_FB_MONETIZATION, CashflowAssetFolder.CREATOR_MONETIZATION, "FB MONET",
            "Facebook পেজ মনিটাইজেশন ও রিলস",
            listOf("ইন-স্ট্রিম অ্যাড", "স্টারস", "বোনাস আয়"),
            listOf("fb monetization", "ফেসবুক মনিটাইজেশন", "ফেসবুক থেকে আয়", "facebook monetization", "reels bonus"),
            TechIconMotion.FLIP_3D, isHeroCard = true
        ),
        CashflowAssetSpec(
            CashflowAssetId.CR_AFFILIATE_FUNNEL, CashflowAssetFolder.CREATOR_MONETIZATION, "AFFILIATE",
            "অ্যাফিলিয়েট কমিশন ও লিংক ফানেল",
            listOf("প্রোডাক্ট রিভিউ", "কুকি ট্র্যাক", "প্যাসিভ কমিশন"),
            listOf("affiliate funnel", "অ্যাফিলিয়েট মার্কেটিং", "অ্যাফিলিয়েট", "affiliate marketing", "commission link"),
            TechIconMotion.ROCKET_GLIDE
        ),
        CashflowAssetSpec(
            CashflowAssetId.CR_DIGITAL_COURSE, CashflowAssetFolder.CREATOR_MONETIZATION, "COURSE",
            "ডিজিটাল কোর্স ও ই-বুক সেল",
            listOf("১ বার তৈরি", "অসংখ্য সেল", "৯০%+ মার্জিন"),
            listOf("digital course", "ডিজিটাল কোর্স", "অনলাইন কোর্স", "ডিজিটাল প্রোডাক্ট", "ebook", "digital product"),
            TechIconMotion.BOUNCE_POP
        ),
        CashflowAssetSpec(
            CashflowAssetId.CR_SPONSORSHIP, CashflowAssetFolder.CREATOR_MONETIZATION, "SPONSOR",
            "ব্র্যান্ড ডিল ও স্পন্সরশিপ আয়",
            listOf("মিডিয়া কিট", "ব্র্যান্ড কোলাব", "প্রিমিয়াম রেট"),
            listOf("sponsorship", "স্পন্সরশিপ", "ব্র্যান্ড ডিল", "brand deal"),
            TechIconMotion.FLIP_3D
        ),
        CashflowAssetSpec(
            CashflowAssetId.CR_VIRAL_HOOK, CashflowAssetFolder.CREATOR_MONETIZATION, "HOOK",
            "ভাইরাল হুক ও রিটেনশন ফর্মুলা",
            listOf("প্রথম ৩ সেকেন্ড", "হাই রিটেনশন", "অ্যালগরিদম বুস্ট"),
            listOf("viral hook", "ভাইরাল হুক", "ভাইরাল", "হুক ফর্মুলা", "retention"),
            TechIconMotion.ROCKET_GLIDE
        )
    )

    fun matchHero(text: String): CashflowAssetSpec? {
        if (text.isBlank()) return null
        val lower = text.lowercase()
        var best: CashflowAssetSpec? = null
        var bestLen = 0
        for (spec in allSpecs) {
            if (!spec.isHeroCard) continue
            for (kw in spec.keywords) {
                val n = kw.lowercase()
                if (n.length > bestLen && BengaliKeywordMatcher.containsSmartWord(lower, n)) {
                    best = spec
                    bestLen = n.length
                }
            }
        }
        return best
    }
}
