package com.example.graphics.career2027

import com.example.graphics.TechIconMotion

/**
 * Organized 5-folder "Online Career & 2027 Guide" asset catalog.
 * Mood-coded colors & motions:
 * - Success / Solutions / Skills: vibrant Emerald, Gold & Cyan with smooth Bounce/Float/Glow
 * - Failure / Laziness / Problems: bold Crimson & Amber with Alert Shake effects
 * Appended purely as non-destructive add-on modules preserving 100% of existing features.
 */
enum class Career2027Folder(
    val folderName: String,
    val titleBn: String,
    val topHex: Int,
    val bottomHex: Int,
    val glowHex: Int,
    val rimHex: Int
) {
    SKILLS_CAREER(
        folderName = "career_skills_2027/",
        titleBn = "২০২৭ হাই-ডিমান্ড স্কিল",
        topHex = 0xFF0EA5E9.toInt(),
        bottomHex = 0xFF0F172A.toInt(),
        glowHex = 0xFF38BDF8.toInt(),
        rimHex = 0xFFFDE047.toInt()
    ),
    TOOLS_MARKETPLACES(
        folderName = "tools_marketplaces_2027/",
        titleBn = "মার্কেটপ্লেস ও এআই টুলস",
        topHex = 0xFF1E3A8A.toInt(),
        bottomHex = 0xFF0F172A.toInt(),
        glowHex = 0xFF60A5FA.toInt(),
        rimHex = 0xFFE2E8F0.toInt()
    ),
    SUCCESS_STORIES(
        folderName = "success_stories_2027/",
        titleBn = "সফলতার গল্প ও দৃশ্য",
        topHex = 0xFF059669.toInt(),
        bottomHex = 0xFF022C22.toInt(),
        glowHex = 0xFF34D399.toInt(),
        rimHex = 0xFFFDE047.toInt()
    ),
    FAILURE_LAZINESS(
        folderName = "failure_laziness_2027/",
        titleBn = "অলসতা, ব্যর্থতা ও ক্ষতি",
        topHex = 0xFFB91C1C.toInt(),
        bottomHex = 0xFF2B0A0A.toInt(),
        glowHex = 0xFFF87171.toInt(),
        rimHex = 0xFFFCA5A5.toInt()
    ),
    PROBLEMS_SOLUTIONS(
        folderName = "problems_solutions_2027/",
        titleBn = "সমস্যা ও সমাধান",
        topHex = 0xFF0F766E.toInt(),
        bottomHex = 0xFF042F2E.toInt(),
        glowHex = 0xFF2DD4BF.toInt(),
        rimHex = 0xFFFDE047.toInt()
    )
}

enum class Career2027AssetId {
    // 1. skills_career/ (18)
    SKILL_AI_AGENT,
    SKILL_PROMPT_ENG,
    SKILL_WORKFLOW_NODES,
    SKILL_NO_CODE_BLOCKS,
    SKILL_AI_VOICE_VIDEO,
    SKILL_SEO_ROCKET,
    SKILL_MONETIZATION_DOLLAR,
    SKILL_ADS_TARGET,
    SKILL_AFFILIATE_LINK,
    SKILL_ECOMMERCE_CART,
    SKILL_VIDEO_EDITOR,
    SKILL_UI_UX_WIREFRAME,
    SKILL_WEB_DEV_CODE,
    SKILL_DATA_ANALYTICS,
    SKILL_CYBER_SECURITY,
    ROADMAP_GOAL_2027,
    ROADMAP_SKILL_LEVEL_UP,
    ROADMAP_GLOBAL_REMOTE,

    // 2. tools_marketplaces/ (16)
    TOOL_FIVERR,
    TOOL_UPWORK,
    TOOL_FREELANCER,
    TOOL_LINKEDIN,
    TOOL_TOPTAL,
    TOOL_CHATGPT,
    TOOL_GEMINI,
    TOOL_MIDJOURNEY,
    TOOL_CANVA,
    TOOL_CAPCUT_PREMIERE,
    TOOL_NOTION_TRELLO,
    PAY_PAYONEER,
    PAY_WISE,
    PAY_BD_MFS_TRIO,
    PAY_BANK_TRANSFER,
    PAY_DOLLAR_WALLET,

    // 3. success_stories/ (9)
    SUCC_FOCUSED_FREELANCER,
    SUCC_CLIENT_ZOOM_CALL,
    SUCC_FIVE_STAR_RATING,
    SUCC_ORDER_COMPLETE_DOLLAR,
    SUCC_UPWARD_GROWTH,
    SUCC_GOLDEN_TROPHY,
    SUCC_MONEY_TREE,
    SUCC_HOME_OFFICE,
    SUCC_HAPPY_FAMILY,

    // 4. failure_laziness/ (9)
    FAIL_ENDLESS_SCROLLING,
    FAIL_WASTING_TIME_CLOCK,
    FAIL_GAMING_GOSSIP,
    FAIL_EMPTY_WALLET,
    FAIL_DOWNWARD_LOSS,
    FAIL_ORDER_REJECTED,
    FAIL_REPLACED_BY_AI,
    FAIL_STRESSED_PERSON,
    FAIL_EMPTY_INBOX,

    // 5. problems_solutions/ (10)
    PROB_NO_CLIENT_REPLY,
    PROB_LANGUAGE_BARRIER,
    PROB_ACCOUNT_WARNING,
    PROB_SCAM_BUYER,
    PROB_TECH_ERROR,
    SOL_IDEA_LIGHTBULB,
    SOL_MENTORSHIP_LEARN,
    SOL_PORTFOLIO_BUILD,
    SOL_AI_TRANSLATOR,
    SOL_CONSISTENCY_STEPS
}

data class Career2027AssetSpec(
    val id: Career2027AssetId,
    val folder: Career2027Folder,
    val badgeText: String,
    val motion: TechIconMotion,
    val isFullHeroPreferred: Boolean,
    val keywords: List<String>,
    val customTopHex: Int? = null,
    val customBottomHex: Int? = null,
    val customGlowHex: Int? = null,
    val customRimHex: Int? = null
) {
    val topHex: Int get() = customTopHex ?: folder.topHex
    val bottomHex: Int get() = customBottomHex ?: folder.bottomHex
    val glowHex: Int get() = customGlowHex ?: folder.glowHex
    val rimHex: Int get() = customRimHex ?: folder.rimHex
}

object Career2027UnifiedAssetCatalog {

    val allSpecs: List<Career2027AssetSpec> = listOf(
        // ==================== 1. skills_career/ ====================
        Career2027AssetSpec(
            Career2027AssetId.SKILL_AI_AGENT, Career2027Folder.SKILLS_CAREER, "AI Agent", TechIconMotion.ROTATE_SCAN, false,
            listOf("এআই এজেন্ট", "ai agent", "স্বয়ংক্রিয় এজেন্ট", "স্বয়ংক্রিয় এজেন্ট")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_PROMPT_ENG, Career2027Folder.SKILLS_CAREER, "Prompt", TechIconMotion.FLOAT_PULSE, false,
            listOf("প্রম্পট ইঞ্জিনিয়ারিং", "প্রম্পট ইঞ্জিনিয়ারিং", "প্রম্পট", "prompt engineering", "prompt box")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_WORKFLOW_NODES, Career2027Folder.SKILLS_CAREER, "Workflow", TechIconMotion.SPIN_GEAR, false,
            listOf("অটোমেটেড ওয়ার্কফ্লো", "অটোমেটেড ওয়ার্কফ্লো", "ওয়ার্কফ্লো", "ওয়ার্কফ্লো", "workflow", "automation nodes")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_NO_CODE_BLOCKS, Career2027Folder.SKILLS_CAREER, "No-Code", TechIconMotion.BOUNCE_POP, false,
            listOf("নো-কোড", "নো কোড", "no-code", "no code", "অ্যাপ বিল্ডার")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_AI_VOICE_VIDEO, Career2027Folder.SKILLS_CAREER, "AI Video", TechIconMotion.WAVE_BEAT, false,
            listOf("এআই ভিডিও", "এআই ভয়েস", "এআই ভয়েস", "ai voice", "ai video", "ভিডিও জেনারেটর")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_SEO_ROCKET, Career2027Folder.SKILLS_CAREER, "SEO", TechIconMotion.ROCKET_GLIDE, false,
            listOf("এসইও", "seo", "র‍্যাঙ্কিং", "র্যাঙ্কিং", "seo rocket", "সার্চ ইঞ্জিন")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_MONETIZATION_DOLLAR, Career2027Folder.SKILLS_CAREER, "মনিটাইজ", TechIconMotion.BOUNCE_POP, false,
            listOf("মনিটাইজেশন", "monetization", "ডলার ইনকাম", "ইউটিউব মনিটাইজ", "ফেসবুক মনিটাইজ"),
            customTopHex = 0xFF059669.toInt(), customBottomHex = 0xFF022C22.toInt(), customGlowHex = 0xFFFDE047.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_ADS_TARGET, Career2027Folder.SKILLS_CAREER, "Ads", TechIconMotion.BOUNCE_POP, false,
            listOf("ডিজিটাল অ্যাড", "অ্যাড ক্যাম্পেইন", "ফেসবুক অ্যাড", "ads target", "ad campaign", "মার্কেটিং ক্যাম্পেইন")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_AFFILIATE_LINK, Career2027Folder.SKILLS_CAREER, "Affiliate", TechIconMotion.FLOAT_PULSE, false,
            listOf("অ্যাফিলিয়েট", "অ্যাফিলিয়েট", "affiliate marketing", "affiliate link", "অ্যাফিলিয়েট মার্কেটিং")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_ECOMMERCE_CART, Career2027Folder.SKILLS_CAREER, "E-Com", TechIconMotion.ROCKET_GLIDE, false,
            listOf("ড্রপশিপিং", "ই-কমার্স", "ই কমার্স", "ecommerce", "dropshipping", "অনলাইন ব্যবসা")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_VIDEO_EDITOR, Career2027Folder.SKILLS_CAREER, "Editing", TechIconMotion.WAVE_BEAT, false,
            listOf("ভিডিও এডিটিং", "ভিডিও এডিটর", "টাইমলাইন", "video editing", "video editor")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_UI_UX_WIREFRAME, Career2027Folder.SKILLS_CAREER, "UI/UX", TechIconMotion.FLOAT_PULSE, false,
            listOf("ইউআই/ইউএক্স", "ইউআই ইউএক্স", "ui/ux", "ux design", "wireframe", "ওয়্যারফ্রেম", "ওয়্যারফ্রেম")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_WEB_DEV_CODE, Career2027Folder.SKILLS_CAREER, "</>", TechIconMotion.ROTATE_SCAN, false,
            listOf("ওয়েব ডেভেলপমেন্ট", "ওয়েব ডেভেলপমেন্ট", "web development", "কোডিং স্কিল", "ওয়েব ডিজাইন", "ওয়েব ডিজাইন")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_DATA_ANALYTICS, Career2027Folder.SKILLS_CAREER, "Analytics", TechIconMotion.WAVE_BEAT, false,
            listOf("ডাটা অ্যানালিটিক্স", "ডাটা অ্যানালাইসিস", "data analytics", "ডেটা সায়েন্স", "ডেটা সায়েন্স")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SKILL_CYBER_SECURITY, Career2027Folder.SKILLS_CAREER, "Security", TechIconMotion.SHIELD_GLOW, false,
            listOf("সাইবার সিকিউরিটি", "cyber security", "নিরাপত্তা শিল্ড", "ইথিক্যাল হ্যাকিং")
        ),
        Career2027AssetSpec(
            Career2027AssetId.ROADMAP_GOAL_2027, Career2027Folder.SKILLS_CAREER, "২০২৭", TechIconMotion.BOUNCE_POP, true,
            listOf("২০২৭", "2027", "গোল টার্গেট", "ক্যারিয়ার রোডম্যাপ", "ক্যারিয়ার রোডম্যাপ", "2027 goal", "ভবিষ্যৎ পরিকল্পনা", "হাই-ডিমান্ড স্কিল"),
            customTopHex = 0xFF047857.toInt(), customBottomHex = 0xFF0F172A.toInt(), customGlowHex = 0xFFFDE047.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.ROADMAP_SKILL_LEVEL_UP, Career2027Folder.SKILLS_CAREER, "Level Up", TechIconMotion.BOUNCE_POP, true,
            listOf("স্কিল আপগ্রেড", "লেভেল আপ", "skill level up", "দক্ষতা বৃদ্ধি", "কাজ শেখা", "স্কিল ডেভেলপমেন্ট"),
            customTopHex = 0xFF059669.toInt(), customBottomHex = 0xFF064E3B.toInt(), customGlowHex = 0xFF4ADE80.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.ROADMAP_GLOBAL_REMOTE, Career2027Folder.SKILLS_CAREER, "Remote", TechIconMotion.FLOAT_PULSE, true,
            listOf("রিমোট জব", "গ্লোবাল ক্লায়েন্ট", "গ্লোবাল ক্লায়েন্ট", "remote job", "remote work", "আন্তর্জাতিক কাজ")
        ),

        // ==================== 2. tools_marketplaces/ ====================
        Career2027AssetSpec(
            Career2027AssetId.TOOL_FIVERR, Career2027Folder.TOOLS_MARKETPLACES, "Fiverr", TechIconMotion.BOUNCE_POP, false,
            listOf("fiverr", "ফাইভার", "ফাইবার মার্কেটপ্লেস"),
            customTopHex = 0xFF1DBF73.toInt(), customBottomHex = 0xFF064E3B.toInt(), customGlowHex = 0xFF86EFAC.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.TOOL_UPWORK, Career2027Folder.TOOLS_MARKETPLACES, "Upwork", TechIconMotion.BOUNCE_POP, false,
            listOf("upwork", "আপওয়ার্ক", "আপওয়ার্ক"),
            customTopHex = 0xFF14A800.toInt(), customBottomHex = 0xFF052E16.toInt(), customGlowHex = 0xFF4ADE80.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.TOOL_FREELANCER, Career2027Folder.TOOLS_MARKETPLACES, "Freelancer", TechIconMotion.ROCKET_GLIDE, false,
            listOf("freelancer.com", "ফ্রিল্যান্সার ডটকম", "মার্কেটপ্লেস", "ফ্রিল্যান্সিং মার্কেটপ্লেস", "ফ্রিল্যান্সিং"),
            customTopHex = 0xFF0EA5E9.toInt(), customBottomHex = 0xFF0C4A6E.toInt(), customGlowHex = 0xFF7DD3FC.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.TOOL_LINKEDIN, Career2027Folder.TOOLS_MARKETPLACES, "LinkedIn", TechIconMotion.SHIELD_GLOW, false,
            listOf("linkedin", "লিঙ্কডইন", "লিংকডইন"),
            customTopHex = 0xFF0A66C2.toInt(), customBottomHex = 0xFF0C2D57.toInt(), customGlowHex = 0xFF60A5FA.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.TOOL_TOPTAL, Career2027Folder.TOOLS_MARKETPLACES, "Toptal", TechIconMotion.SHIELD_GLOW, false,
            listOf("toptal", "টপটাল"),
            customTopHex = 0xFF204ECF.toInt(), customBottomHex = 0xFF0F172A.toInt(), customGlowHex = 0xFF93C5FD.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.TOOL_CHATGPT, Career2027Folder.TOOLS_MARKETPLACES, "ChatGPT", TechIconMotion.SPIN_GEAR, false,
            listOf("chatgpt", "চ্যাটজিপিটি", "openai", "ওপেনএআই"),
            customTopHex = 0xFF10A37F.toInt(), customBottomHex = 0xFF022C22.toInt(), customGlowHex = 0xFF6EE7B7.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.TOOL_GEMINI, Career2027Folder.TOOLS_MARKETPLACES, "Gemini", TechIconMotion.SHIELD_GLOW, false,
            listOf("gemini", "জেমিনি", "গুগল এআই"),
            customTopHex = 0xFF4285F4.toInt(), customBottomHex = 0xFF312E81.toInt(), customGlowHex = 0xFFC084FC.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.TOOL_MIDJOURNEY, Career2027Folder.TOOLS_MARKETPLACES, "AI Art", TechIconMotion.FLOAT_PULSE, false,
            listOf("midjourney", "মিডজার্নি", "এআই আর্ট", "ai art"),
            customTopHex = 0xFF7C3AED.toInt(), customBottomHex = 0xFF1E1B4B.toInt(), customGlowHex = 0xFFE879F9.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.TOOL_CANVA, Career2027Folder.TOOLS_MARKETPLACES, "Canva", TechIconMotion.BOUNCE_POP, false,
            listOf("canva", "ক্যানভা"),
            customTopHex = 0xFF00C4CC.toInt(), customBottomHex = 0xFF5B21B6.toInt(), customGlowHex = 0xFF67E8F9.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.TOOL_CAPCUT_PREMIERE, Career2027Folder.TOOLS_MARKETPLACES, "CapCut", TechIconMotion.WAVE_BEAT, false,
            listOf("capcut", "ক্যাপকাট", "premiere pro", "প্রিমিয়ার প্রো", "প্রিমিয়ার প্রো"),
            customTopHex = 0xFF312E81.toInt(), customBottomHex = 0xFF0F172A.toInt(), customGlowHex = 0xFFE879F9.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.TOOL_NOTION_TRELLO, Career2027Folder.TOOLS_MARKETPLACES, "Notion", TechIconMotion.FLOAT_PULSE, false,
            listOf("notion", "নোশন", "trello", "ট্রেলো", "ওয়ার্কস্পেস", "ওয়ার্কস্পেস"),
            customTopHex = 0xFF334155.toInt(), customBottomHex = 0xFF0F172A.toInt(), customGlowHex = 0xFFE2E8F0.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.PAY_PAYONEER, Career2027Folder.TOOLS_MARKETPLACES, "Payoneer", TechIconMotion.BOUNCE_POP, false,
            listOf("payoneer", "পেওনিয়ার", "পেওনিয়ার"),
            customTopHex = 0xFFFF4800.toInt(), customBottomHex = 0xFF7C2D12.toInt(), customGlowHex = 0xFFFDE047.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.PAY_WISE, Career2027Folder.TOOLS_MARKETPLACES, "Wise", TechIconMotion.FLIP_3D, false,
            listOf("wise", "ওয়াইজ", "ওয়াইজ", "wise card"),
            customTopHex = 0xFF9FE870.toInt(), customBottomHex = 0xFF163300.toInt(), customGlowHex = 0xFFD9F99D.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.PAY_BD_MFS_TRIO, Career2027Folder.TOOLS_MARKETPLACES, "MFS", TechIconMotion.BOUNCE_POP, false,
            listOf("বিকাশ নগদ রকেট", "bkash nagad rocket", "মোবাইল পেমেন্ট"),
            customTopHex = 0xFFE2136E.toInt(), customBottomHex = 0xFF3B0764.toInt(), customGlowHex = 0xFFFDE047.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.PAY_BANK_TRANSFER, Career2027Folder.TOOLS_MARKETPLACES, "উইথড্র", TechIconMotion.SHIELD_GLOW, false,
            listOf("ব্যাংক উইথড্রয়াল", "ব্যাংক উইথড্রয়াল", "bank transfer", "টাকা উত্তোলন", "রেমিট্যান্স"),
            customTopHex = 0xFF047857.toInt(), customBottomHex = 0xFF022C22.toInt(), customGlowHex = 0xFF6EE7B7.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.PAY_DOLLAR_WALLET, Career2027Folder.TOOLS_MARKETPLACES, "ডলার", TechIconMotion.BOUNCE_POP, true,
            listOf("ডলার ওয়ালেট", "ডলার ওয়ালেট", "dollar wallet", "ডলার ইনকাম", "ডলার", "usd", "$"),
            customTopHex = 0xFF059669.toInt(), customBottomHex = 0xFF064E3B.toInt(), customGlowHex = 0xFFFDE047.toInt()
        ),

        // ==================== 3. success_stories/ ====================
        Career2027AssetSpec(
            Career2027AssetId.SUCC_FOCUSED_FREELANCER, Career2027Folder.SUCCESS_STORIES, "পরিশ্রম", TechIconMotion.FLOAT_PULSE, true,
            listOf("রাত জেগে কাজ", "মনোযোগ দিয়ে কাজ", "মনোযোগ দিয়ে কাজ", "focused freelancer", "কঠোর পরিশ্রম", "সফল ফ্রিল্যান্সার")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SUCC_CLIENT_ZOOM_CALL, Career2027Folder.SUCCESS_STORIES, "Zoom", TechIconMotion.WAVE_BEAT, true,
            listOf("ক্লায়েন্ট মিটিং", "ক্লায়েন্ট মিটিং", "zoom call", "জুম কল", "ক্লায়েন্টের সাথে ভিডিও কল", "ক্লায়েন্টের সাথে ভিডিও কল")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SUCC_FIVE_STAR_RATING, Career2027Folder.SUCCESS_STORIES, "5-Star", TechIconMotion.BOUNCE_POP, true,
            listOf("ফাইভ-স্টার", "ফাইভ স্টার", "5-star", "5 star", "রিভিউ", "সর্বোচ্চ রেটিং")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SUCC_ORDER_COMPLETE_DOLLAR, Career2027Folder.SUCCESS_STORIES, "সফল!", TechIconMotion.BOUNCE_POP, true,
            listOf("অর্ডার কমপ্লিট", "ডলার রিসিভ", "celebrating success", "সফলতা", "সফল", "কাজ শেষ", "প্রথম ইনকাম")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SUCC_UPWARD_GROWTH, Career2027Folder.SUCCESS_STORIES, "গ্রোথ ↑", TechIconMotion.ROCKET_GLIDE, true,
            listOf("গ্রাফ উপরের দিকে", "upward growth", "আয় বৃদ্ধি", "আয় বৃদ্ধি", "উন্নতি")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SUCC_GOLDEN_TROPHY, Career2027Folder.SUCCESS_STORIES, "ট্রফি", TechIconMotion.BOUNCE_POP, true,
            listOf("গোল্ডেন ট্রফি", "ট্রফি", "মেডেল", "success trophy", "জয়ী", "জয়ী", "অর্জন")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SUCC_MONEY_TREE, Career2027Folder.SUCCESS_STORIES, "প্যাসিভ", TechIconMotion.FLOAT_PULSE, true,
            listOf("প্যাসিভ ইনকাম", "passive income", "মানি ট্রি", "ঘুমিয়ে আয়", "ঘুমিয়ে আয়")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SUCC_HOME_OFFICE, Career2027Folder.SUCCESS_STORIES, "অফিস", TechIconMotion.SHIELD_GLOW, true,
            listOf("স্মার্ট অফিস", "হোম অফিস", "home office", "নিজের ল্যাপটপ", "ডিজিটাল অফিস")
        ),
        Career2027AssetSpec(
            Career2027AssetId.SUCC_HAPPY_FAMILY, Career2027Folder.SUCCESS_STORIES, "পরিবার", TechIconMotion.FLOAT_PULSE, true,
            listOf("পরিবারকে সাপোর্ট", "হাসিমুখ", "happy family", "সুখী পরিবার", "পরিবারের মুখে হাসি")
        ),

        // ==================== 4. failure_laziness/ ====================
        Career2027AssetSpec(
            Career2027AssetId.FAIL_ENDLESS_SCROLLING, Career2027Folder.FAILURE_LAZINESS, "অলসতা", TechIconMotion.ALERT_SHAKE, true,
            listOf("অলসতা", "অলস", "রিলস স্ক্রল", "শর্টস স্ক্রল", "বিছানায় শুয়ে", "বিছানায় শুয়ে", "endless scrolling", "সময় নষ্ট", "সময় নষ্ট")
        ),
        Career2027AssetSpec(
            Career2027AssetId.FAIL_WASTING_TIME_CLOCK, Career2027Folder.FAILURE_LAZINESS, "দেরি!", TechIconMotion.ALERT_SHAKE, true,
            listOf("দেরি করে ঘুম", "ঘড়ির কাঁটা", "ঘড়ির কাঁটা", "wasting time", "অবহেলা", "দেরি")
        ),
        Career2027AssetSpec(
            Career2027AssetId.FAIL_GAMING_GOSSIP, Career2027Folder.FAILURE_LAZINESS, "আড্ডা", TechIconMotion.ALERT_SHAKE, true,
            listOf("গেম খেলা", "অহেতুক আড্ডা", "gaming", "gossiping", "কাজের বদলে আড্ডা")
        ),
        Career2027AssetSpec(
            Career2027AssetId.FAIL_EMPTY_WALLET, Career2027Folder.FAILURE_LAZINESS, "খালি!", TechIconMotion.ALERT_SHAKE, true,
            listOf("খালি মানিব্যাগ", "খালি পকেট", "empty wallet", "টাকা নেই", "অভাব", "দারিদ্র্য")
        ),
        Career2027AssetSpec(
            Career2027AssetId.FAIL_DOWNWARD_LOSS, Career2027Folder.FAILURE_LAZINESS, "লস ↓", TechIconMotion.ALERT_SHAKE, true,
            listOf("নিচে নামা গ্রাফ", "লস", "লোকসান", "ক্ষতি", "downward loss", "ব্যর্থতা", "ব্যর্থ")
        ),
        Career2027AssetSpec(
            Career2027AssetId.FAIL_ORDER_REJECTED, Career2027Folder.FAILURE_LAZINESS, "বাতিল", TechIconMotion.ALERT_SHAKE, true,
            listOf("রিজেক্টেড", "ক্যান্সেলড", "order rejected", "অর্ডার বাতিল", "কাজ বাতিল")
        ),
        Career2027AssetSpec(
            Career2027AssetId.FAIL_REPLACED_BY_AI, Career2027Folder.FAILURE_LAZINESS, "বেকার", TechIconMotion.ALERT_SHAKE, true,
            listOf("চাকরি হারানো", "replaced by ai", "এআই এর কারণে", "চাকরি চলে যাবে", "বেকারত্ব", "কাজ না শিখলে")
        ),
        Career2027AssetSpec(
            Career2027AssetId.FAIL_STRESSED_PERSON, Career2027Folder.FAILURE_LAZINESS, "হতাশা", TechIconMotion.ALERT_SHAKE, true,
            listOf("হতাশ", "মাথায় হাত", "মাথায় হাত", "stressed", "frustrated", "বিষণ্ণ", "কান্না করা")
        ),
        Career2027AssetSpec(
            Career2027AssetId.FAIL_EMPTY_INBOX, Career2027Folder.FAILURE_LAZINESS, "0 Msg", TechIconMotion.ALERT_SHAKE, true,
            listOf("শূন্য ইনবক্স", "empty inbox", "বায়ার না পাওয়া", "বায়ার না পাওয়া", "কোনো অর্ডার নেই")
        ),

        // ==================== 5. problems_solutions/ ====================
        Career2027AssetSpec(
            Career2027AssetId.PROB_NO_CLIENT_REPLY, Career2027Folder.PROBLEMS_SOLUTIONS, "সমস্যা", TechIconMotion.ALERT_SHAKE, true,
            listOf("রিপ্লাই না দেওয়া", "রিপ্লাই না দেওয়া", "no response", "ক্লায়েন্ট রিপ্লাই", "ক্লায়েন্ট রিপ্লাই", "সমস্যা"),
            customTopHex = 0xFFB45309.toInt(), customBottomHex = 0xFF451A03.toInt(), customGlowHex = 0xFFF87171.toInt(), customRimHex = 0xFFFCA5A5.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.PROB_LANGUAGE_BARRIER, Career2027Folder.PROBLEMS_SOLUTIONS, "ইংরেজি", TechIconMotion.ALERT_SHAKE, true,
            listOf("ইংরেজিতে ভয়", "ইংরেজিতে ভয়", "language barrier", "ইংরেজি দুর্বলতা", "ভাষার সমস্যা"),
            customTopHex = 0xFFB91C1C.toInt(), customBottomHex = 0xFF450A0A.toInt(), customGlowHex = 0xFFFBBF24.toInt(), customRimHex = 0xFFFCA5A5.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.PROB_ACCOUNT_WARNING, Career2027Folder.PROBLEMS_SOLUTIONS, "সাসপেন্ড", TechIconMotion.ALERT_SHAKE, true,
            listOf("অ্যাকাউন্ট সাসপেন্ড", "একাউন্ট সাসপেন্ড", "account warning", "সতর্কবার্তা", "ব্যান"),
            customTopHex = 0xFFDC2626.toInt(), customBottomHex = 0xFF450A0A.toInt(), customGlowHex = 0xFFFDE047.toInt(), customRimHex = 0xFFFCA5A5.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.PROB_SCAM_BUYER, Career2027Folder.PROBLEMS_SOLUTIONS, "স্ক্যাম!", TechIconMotion.ALERT_SHAKE, false,
            listOf("স্ক্যামার বায়ার", "স্ক্যামার বায়ার", "প্রতারক বায়ার", "scam alert", "ভুয়া ক্লায়েন্ট"),
            customTopHex = 0xFF991B1B.toInt(), customBottomHex = 0xFF2B0A0A.toInt(), customGlowHex = 0xFFF87171.toInt(), customRimHex = 0xFFFCA5A5.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.PROB_TECH_ERROR, Career2027Folder.PROBLEMS_SOLUTIONS, "এরর!", TechIconMotion.ALERT_SHAKE, false,
            listOf("পিসি হ্যাং", "ইন্টারনেট সমস্যা", "technical error", "নেটওয়ার্ক সমস্যা", "নেটওয়ার্ক সমস্যা"),
            customTopHex = 0xFF9A3412.toInt(), customBottomHex = 0xFF2B0A0A.toInt(), customGlowHex = 0xFFFB923C.toInt(), customRimHex = 0xFFFED7AA.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.SOL_IDEA_LIGHTBULB, Career2027Folder.PROBLEMS_SOLUTIONS, "সমাধান", TechIconMotion.BOUNCE_POP, true,
            listOf("সমাধান", "আইডিয়া", "আইডিয়া", "idea lightbulb", "বুদ্ধি", "উপায়", "উপায় বের করা"),
            customTopHex = 0xFF059669.toInt(), customBottomHex = 0xFF064E3B.toInt(), customGlowHex = 0xFFFDE047.toInt(), customRimHex = 0xFFFDE047.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.SOL_MENTORSHIP_LEARN, Career2027Folder.PROBLEMS_SOLUTIONS, "মেন্টর", TechIconMotion.FLOAT_PULSE, true,
            listOf("মেন্টর", "গাইড", "mentorship", "সঠিক দিকনির্দেশনা", "মেন্টরের কাছে শেখা"),
            customTopHex = 0xFF0F766E.toInt(), customBottomHex = 0xFF042F2E.toInt(), customGlowHex = 0xFF34D399.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.SOL_PORTFOLIO_BUILD, Career2027Folder.PROBLEMS_SOLUTIONS, "পোর্টফোলিও", TechIconMotion.FLIP_3D, true,
            listOf("পোর্টফোলিও", "portfolio", "প্র্যাকটিস", "স্যাম্পল কাজ"),
            customTopHex = 0xFF0284C7.toInt(), customBottomHex = 0xFF082F49.toInt(), customGlowHex = 0xFF38BDF8.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.SOL_AI_TRANSLATOR, Career2027Folder.PROBLEMS_SOLUTIONS, "Translate", TechIconMotion.BOUNCE_POP, true,
            listOf("এআই ট্রান্সলেটর", "ai translator", "ইংরেজি সমাধান", "অনুবাদ"),
            customTopHex = 0xFF047857.toInt(), customBottomHex = 0xFF022C22.toInt(), customGlowHex = 0xFF6EE7B7.toInt()
        ),
        Career2027AssetSpec(
            Career2027AssetId.SOL_CONSISTENCY_STEPS, Career2027Folder.PROBLEMS_SOLUTIONS, "ধৈর্য ↑", TechIconMotion.ROCKET_GLIDE, true,
            listOf("ধৈর্য", "কনসিস্টেন্সি", "consistency", "ধারাবাহিকতা", "সিঁড়ি বেয়ে", "সিঁড়ি বেয়ে"),
            customTopHex = 0xFF059669.toInt(), customBottomHex = 0xFF064E3B.toInt(), customGlowHex = 0xFFFDE047.toInt()
        )
    )

    private val byId: Map<Career2027AssetId, Career2027AssetSpec> = allSpecs.associateBy { it.id }

    fun get(id: Career2027AssetId): Career2027AssetSpec = byId.getValue(id)

    fun matchHero(rawText: String): Career2027AssetSpec? {
        val norm = rawText.lowercase().replace("\u200C", "").replace("\u200D", "")
        if (norm.isBlank()) return null
        var best: Career2027AssetSpec? = null
        var bestScore = 0
        for (spec in allSpecs) {
            if (!spec.isFullHeroPreferred) continue
            var score = 0
            for (kw in spec.keywords) {
                val k = kw.lowercase().replace("\u200C", "").replace("\u200D", "")
                if (norm.contains(k)) {
                    score += if (k.contains(' ')) 16 else if (k.length >= 6) 11 else 7
                }
            }
            if (score > bestScore) {
                bestScore = score
                best = spec
            }
        }
        return if (bestScore >= 7) best else null
    }
}
