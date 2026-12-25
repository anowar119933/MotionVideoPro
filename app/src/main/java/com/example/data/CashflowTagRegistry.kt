package com.example.data

import com.example.graphics.scenes.WorldSceneId

/**
 * Single source of truth for the CASHFLOW (ক্যাশফ্লো) multi-tag system.
 * Every Role, Scene, Icon/Visual, Position, Animation, and Mood defines multiple
 * Bengali & English aliases so different scripts with varied tags resolve reliably.
 */
object CashflowTagRegistry {

    data class RoleTagBundle(
        val roleId: String,
        val displayTitle: String,
        val tags: List<String>,
        val defaultScene: WorldSceneId,
        val defaultPosition: ScenePositioning,
        val defaultPose: CharacterPose,
        val defaultIconHint: String,
        val category: String
    )

    data class SimpleTagBundle(
        val id: String,
        val label: String,
        val tags: List<String>,
        val hint: String = ""
    )

    val ROLE_BUNDLES: List<RoleTagBundle> = listOf(
        RoleTagBundle(
            "cashflow_host", "ক্যাশফ্লো হোস্ট / ফাউন্ডার",
            listOf("ক্যাশফ্লো", "ক্যাশফ্লো হোস্ট", "বিজনেস হোস্ট", "cashflow", "cf_host", "main host"),
            WorldSceneId.CASHFLOW_EMERALD_STUDIO, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.STANDING, "cashflow badge", "ব্র্যান্ড ও হোস্ট"
        ),
        RoleTagBundle(
            "business_strategist", "বিজনেস স্ট্র্যাটেজিস্ট / কনসালট্যান্ট",
            listOf("স্ট্র্যাটেজিস্ট", "বিজনেস কনসালট্যান্ট", "ব্যবসা উপদেষ্টা", "strategist", "consultant", "biz_advisor"),
            WorldSceneId.PROFIT_LOSS_ACCOUNTING, ScenePositioning.SEATED_MEETING,
            CharacterPose.SITTING, "roi calculator", "ব্যবসা"
        ),
        RoleTagBundle(
            "startup_founder", "স্টার্টআপ ফাউন্ডার / সিইও",
            listOf("স্টার্টআপ ফাউন্ডার", "ফাউন্ডার", "সিইও", "সোলোপ্রেনিউর", "founder", "ceo", "solopreneur"),
            WorldSceneId.STARTUP_PITCH_STAGE, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.STANDING, "low budget startup", "ব্যবসা"
        ),
        RoleTagBundle(
            "low_budget_entrepreneur", "কম পুঁজির উদ্যোক্তা",
            listOf("কম পুঁজির উদ্যোক্তা", "ক্ষুদ্র উদ্যোক্তা", "নতুন ব্যবসায়ী", "low_budget", "small business", "micro entrepreneur"),
            WorldSceneId.MICRO_BUSINESS_CART, ScenePositioning.STANDING_FRONT_OF_SHOP,
            CharacterPose.COUNTING_MONEY, "profit margin", "ব্যবসা"
        ),
        RoleTagBundle(
            "ecommerce_dropshipper", "ই-কমার্স ও ড্রপশিপিং সেলার",
            listOf("ড্রপশিপার", "ই-কমার্স সেলার", "অনলাইন সেলার", "এফ-কমার্স", "dropshipper", "ecom", "fcommerce"),
            WorldSceneId.DROPSHIPPING_HUB, ScenePositioning.STANDING_FRONT_OF_SHOP,
            CharacterPose.WORKING_FARM, "dropshipping", "অনলাইন ইনকাম"
        ),
        RoleTagBundle(
            "affiliate_marketer", "অ্যাফিলিয়েট মার্কেটার",
            listOf("অ্যাফিলিয়েট মার্কেটার", "অ্যাফিলিয়েট", "কমিশন মার্কেটার", "affiliate", "aff_marketer"),
            WorldSceneId.FREELANCING_HOME_STUDIO, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.READING, "affiliate funnel", "অনলাইন ইনকাম"
        ),
        RoleTagBundle(
            "freelancer_pro", "ফ্রিল্যান্সার / টপ রেটেড সেলার",
            listOf("ফ্রিল্যান্সার", "ফাইভার সেলার", "আপওয়ার্ক সেলার", "freelancer", "fiverr seller", "upwork seller"),
            WorldSceneId.FREELANCING_HOME_STUDIO, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.READING, "freelance gig", "অনলাইন ইনকাম"
        ),
        RoleTagBundle(
            "online_income_coach", "অনলাইন ইনকাম কোচ / মেন্টর",
            listOf("ইনকাম কোচ", "বিজনেস কোচ", "অনলাইন মেন্টর", "coach", "mentor", "income coach"),
            WorldSceneId.CASHFLOW_EMERALD_STUDIO, ScenePositioning.SEATED_MEETING,
            CharacterPose.STANDING, "digital course", "অনলাইন ইনকাম"
        ),
        RoleTagBundle(
            "ai_prompt_engineer", "এআই এক্সপার্ট / প্রম্পট ইঞ্জিনিয়ার",
            listOf("এআই এক্সপার্ট", "প্রম্পট ইঞ্জিনিয়ার", "চ্যাটজিপিটি এক্সপার্ট", "ai expert", "prompt engineer", "ai_eng"),
            WorldSceneId.AI_AUTOMATION_LAB, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.READING, "chatgpt", "AI টুলস"
        ),
        RoleTagBundle(
            "ai_automation_architect", "এআই অটোমেশন আর্কিটেক্ট",
            listOf("এআই অটোমেশন", "অটোমেশন এক্সপার্ট", "এজেন্ট বিল্ডার", "ai automation", "n8n expert", "nocode"),
            WorldSceneId.AI_AUTOMATION_LAB, ScenePositioning.GROUP_CIRCLE,
            CharacterPose.READING, "n8n automation", "AI টুলস"
        ),
        RoleTagBundle(
            "seo_specialist", "এসইও স্পেশালিস্ট",
            listOf("এসইও স্পেশালিস্ট", "এসইও এক্সপার্ট", "এসইও", "seo", "seo specialist", "seo_pro"),
            WorldSceneId.SEO_WAR_ROOM, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.READING, "google seo rank", "SEO ও মার্কেটিং"
        ),
        RoleTagBundle(
            "digital_marketer", "ডিজিটাল মার্কেটার / অ্যাডস ম্যানেজার",
            listOf("ডিজিটাল মার্কেটার", "অ্যাডস ম্যানেজার", "মিডিয়া বায়ার", "marketer", "ads manager", "media buyer"),
            WorldSceneId.MARKETING_AD_AGENCY, ScenePositioning.SEATED_MEETING,
            CharacterPose.STANDING, "meta ads", "SEO ও মার্কেটিং"
        ),
        RoleTagBundle(
            "social_media_manager", "সোশ্যাল মিডিয়া গ্রোথ ম্যানেজার",
            listOf("সোশ্যাল মিডিয়া ম্যানেজার", "গ্রোথ ম্যানেজার", "পেইজ ম্যানেজার", "smm", "social media manager"),
            WorldSceneId.MARKETING_AD_AGENCY, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.PHONE_CALL, "viral hook", "SEO ও মার্কেটিং"
        ),
        RoleTagBundle(
            "content_creator_youtuber", "কন্টেন্ট ক্রিয়েটর / ইউটিউবার",
            listOf("কন্টেন্ট ক্রিয়েটর", "ইউটিউবার", "ভ্লগার", "youtuber", "creator", "vlogger"),
            WorldSceneId.YOUTUBE_CREATOR_DESK, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.STANDING, "youtube adsense", "ক্রিয়েটর"
        ),
        RoleTagBundle(
            "video_editor_writer", "ভিডিও এডিটর / স্ক্রিপ্টরাইটার",
            listOf("ভিডিও এডিটর", "এডিটর", "স্ক্রিপ্টরাইটার", "copywriter", "video editor", "editor"),
            WorldSceneId.YOUTUBE_CREATOR_DESK, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.READING, "capcut ai", "ক্রিয়েটর"
        ),
        RoleTagBundle(
            "graphic_canva_designer", "গ্রাফিক ও ক্যানভা ডিজাইনার",
            listOf("গ্রাফিক ডিজাইনার", "ক্যানভা ডিজাইনার", "থাম্বনেইল ডিজাইনার", "designer", "canva designer"),
            WorldSceneId.POD_PRINT_WORKSHOP, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.READING, "canva ai", "ক্রিয়েটর"
        ),
        RoleTagBundle(
            "web_nocode_dev", "ওয়েব ও নো-কোড ডেভেলপার",
            listOf("ওয়েব ডেভেলপার", "অ্যাপ ডেভেলপার", "ওয়ার্ডপ্রেস ডেভেলপার", "web developer", "shopify dev", "dev"),
            WorldSceneId.SAAS_REMOTE_TEAM, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.READING, "cursor ai", "AI টুলস"
        ),
        RoleTagBundle(
            "saas_builder", "সাস বিল্ডার / প্রোডাক্ট ওনার",
            listOf("সাস বিল্ডার", "মাইক্রো সাস", "সফটওয়্যার ফাউন্ডার", "saas builder", "micro saas", "indie hacker"),
            WorldSceneId.SAAS_REMOTE_TEAM, ScenePositioning.GROUP_CIRCLE,
            CharacterPose.STANDING, "micro saas", "ব্যবসা"
        ),
        RoleTagBundle(
            "roi_accountant", "হিসাবরক্ষক / লাভ-ক্ষতি বিশ্লেষক",
            listOf("হিসাবরক্ষক", "অ্যাকাউন্ট্যান্ট", "লাভ-ক্ষতি বিশ্লেষক", "accountant", "roi analyst", "cfo"),
            WorldSceneId.PROFIT_LOSS_ACCOUNTING, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.COUNTING_MONEY, "break even", "ব্যবসা"
        ),
        RoleTagBundle(
            "investor_angel", "বিনিয়োগকারী / অ্যাঞ্জেল ইনভেস্টর",
            listOf("বিনিয়োগকারী", "ইনভেস্টর", "অ্যাঞ্জেল ইনভেস্টর", "investor", "vc", "angel investor"),
            WorldSceneId.STARTUP_PITCH_STAGE, ScenePositioning.SEATED_MEETING,
            CharacterPose.SITTING, "subscription mrr", "ব্যবসা"
        ),
        RoleTagBundle(
            "agency_owner", "ডিজিটাল এজেন্সি মালিক",
            listOf("এজেন্সি মালিক", "ডিজিটাল এজেন্সি", "টিম লিডার", "agency owner", "agency_head"),
            WorldSceneId.MARKETING_AD_AGENCY, ScenePositioning.SEATED_MEETING,
            CharacterPose.STANDING, "sales funnel", "SEO ও মার্কেটিং"
        ),
        RoleTagBundle(
            "skeptical_friend", "সন্দিহান বন্ধু / প্রশ্নকর্তা",
            listOf("সন্দিহান বন্ধু", "অবিশ্বাসী বন্ধু", "প্রশ্নকর্তা", "skeptical friend", "doubter", "curious viewer"),
            WorldSceneId.CASHFLOW_EMERALD_STUDIO, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.STANDING, "passive income", "গল্প ও সংলাপ"
        ),
        RoleTagBundle(
            "foreign_client", "বিদেশি ক্লায়েন্ট / বায়ার",
            listOf("বিদেশি ক্লায়েন্ট", "ক্লায়েন্ট", "বায়ার", "foreign client", "us client", "buyer"),
            WorldSceneId.FREELANCING_HOME_STUDIO, ScenePositioning.FACE_TO_FACE_DESK,
            CharacterPose.PHONE_CALL, "freelance gig", "গল্প ও সংলাপ"
        ),
        RoleTagBundle(
            "female_online_entrepreneur", "নারী অনলাইন উদ্যোক্তা (আপু)",
            listOf("উদ্যোক্তা আপু", "নারী উদ্যোক্তা", "বুটিক মালিক", "female entrepreneur", "woman founder", "apu_biz"),
            WorldSceneId.DROPSHIPPING_HUB, ScenePositioning.STANDING_FRONT_OF_SHOP,
            CharacterPose.COUNTING_MONEY, "fb monetization", "ব্যবসা"
        )
    )

    val SCENE_TAGS: List<SimpleTagBundle> = listOf(
        SimpleTagBundle("CASHFLOW_EMERALD_STUDIO", "ক্যাশফ্লো এমারাল্ড স্টুডিও", listOf("ক্যাশফ্লো স্টুডিও", "এমারাল্ড স্টুডিও", "cashflow studio", "emerald studio")),
        SimpleTagBundle("STARTUP_PITCH_STAGE", "স্টার্টআপ পিচ স্টেজ", listOf("পিচ স্টেজ", "স্টার্টআপ স্টেজ", "pitch stage", "demo day")),
        SimpleTagBundle("AI_AUTOMATION_LAB", "এআই অটোমেশন ল্যাব", listOf("এআই ল্যাব", "অটোমেশন ল্যাব", "ai lab", "ai studio", "prompt lab")),
        SimpleTagBundle("SEO_WAR_ROOM", "এসইও ওয়ার রুম", listOf("এসইও রুম", "এসইও ওয়ার রুম", "র‍্যাংকিং রুম", "seo room", "seo war room")),
        SimpleTagBundle("MARKETING_AD_AGENCY", "ডিজিটাল মার্কেটিং এজেন্সি", listOf("মার্কেটিং এজেন্সি", "অ্যাড এজেন্সি", "marketing agency", "ad agency")),
        SimpleTagBundle("DROPSHIPPING_HUB", "ড্রপশিপিং ও প্যাকিং হাব", listOf("ড্রপশিপিং হাব", "প্যাকিং রুম", "dropshipping hub", "fulfillment hub")),
        SimpleTagBundle("FREELANCING_HOME_STUDIO", "ফ্রিল্যান্সিং হোম ডেস্ক", listOf("ফ্রিল্যান্সিং ডেস্ক", "হোম অফিস", "ওয়ার্কস্টেশন", "freelance desk", "home studio")),
        SimpleTagBundle("YOUTUBE_CREATOR_DESK", "ইউটিউব ক্রিয়েটর স্টুডিও", listOf("ইউটিউব স্টুডিও", "ক্রিয়েটর ডেস্ক", "youtube studio", "creator desk")),
        SimpleTagBundle("POD_PRINT_WORKSHOP", "প্রিন্ট-অন-ডিমান্ড ওয়ার্কশপ", listOf("প্রিন্ট ওয়ার্কশপ", "টি-শার্ট প্রিন্টিং", "pod workshop", "print shop")),
        SimpleTagBundle("MICRO_BUSINESS_CART", "কম পুঁজির ক্ষুদ্র ব্যবসা / কার্ট", listOf("ফুড কার্ট", "ক্ষুদ্র ব্যবসা", "কম পুঁজির দোকান", "food cart", "micro shop")),
        SimpleTagBundle("PROFIT_LOSS_ACCOUNTING", "লাভ-ক্ষতি ও ROI হিসাব রুম", listOf("হিসাব রুম", "লাভ ক্ষতির হিসাব", "ফিন্যান্স রুম", "accounting room", "roi room")),
        SimpleTagBundle("SAAS_REMOTE_TEAM", "রিমোট সাস ও ডেভ টিম রুম", listOf("সাস অফিস", "রিমোট টিম", "ডেভ রুম", "saas office", "remote team"))
    )

    val POSITION_TAGS: List<SimpleTagBundle> = listOf(
        SimpleTagBundle("face_to_face_desk", "মুখোমুখি ডেস্ক / ১-অন-১", listOf("মুখোমুখি", "ডেস্ক", "টেবিলে মুখোমুখি", "face_to_face", "face to face", "desk", "facing")),
        SimpleTagBundle("seated_meeting", "মিটিংয়ে বসা", listOf("বসে মিটিং", "মিটিং", "বোর্ডরুম", "বসা", "seated_meeting", "meeting", "seated")),
        SimpleTagBundle("standing_front_of_shop", "দোকান / স্টেজের সামনে", listOf("দোকানের সামনে", "স্টেজের সামনে", "দাঁড়ানো সামনে", "দাঁড়ানো", "standing_front", "shop_front", "stage")),
        SimpleTagBundle("group_circle", "গ্রুপ আলোচনা / টিম", listOf("গ্রুপ", "টিম আলোচনা", "গোল টেবিল", "সার্কেল", "group_circle", "group", "circle", "team"))
    )

    val ANIMATION_TAGS: List<SimpleTagBundle> = listOf(
        SimpleTagBundle("SPIN_3D_SPARKLE", "৩ডি কয়েন স্পিন ও ঝলক", listOf("স্পিন", "ঘোরা", "ঝলক", "কয়েন স্পিন", "spin", "sparkle", "3d spin")),
        SimpleTagBundle("GLIDE_FORWARD", "সামনে ভেসে আসা", listOf("ভেসে আসা", "স্লাইড", "গ্লাইড", "glide", "forward", "zoom glide")),
        SimpleTagBundle("PULSE_THROB", "পালস / হার্টবিট জুম", listOf("পালস", "পাম্প", "জুম পালস", "pulse", "throb", "beat")),
        SimpleTagBundle("RING_SHAKE", "ভাইব্রেট / অ্যালার্ট শেক", listOf("শেক", "ভাইব্রেট", "কাঁপা", "অ্যালার্ট", "shake", "ring", "alert")),
        SimpleTagBundle("FLOATING_BOUNCE", "ফ্লোটিং বাউন্স", listOf("বাউন্স", "ভাসা", "লাফ", "bounce", "float", "floating")),
        SimpleTagBundle("PERSPECTIVE_WOBBLE", "৩ডি ওবল / টিল্ট", listOf("ওবল", "টিল্ট", "দোলা", "wobble", "tilt", "3d wobble"))
    )

    val ICON_TAG_GROUPS: List<Pair<String, List<String>>> = listOf(
        "ব্যবসা ও ইনকাম" to listOf(
            "cashflow badge", "কম পুঁজি স্টার্টআপ", "roi calculator", "profit margin", "passive income",
            "break even", "unit economics", "subscription mrr", "wholesale retail", "youtube adsense",
            "fb monetization", "affiliate funnel", "dropshipping", "print on demand", "digital course",
            "freelance gig", "micro saas", "sponsorship"
        ),
        "সকল AI টুলস" to listOf(
            "chatgpt", "claude ai", "gemini ai", "midjourney", "runway sora video ai",
            "elevenlabs voice ai", "n8n automation", "cursor ai code", "perplexity research",
            "suno music ai", "canva ai", "capcut ai"
        ),
        "SEO ও ডিজিটাল মার্কেটিং" to listOf(
            "google #1 seo rank", "keyword research", "on page seo", "backlink graph", "ctr boost",
            "meta fb ads", "google ads", "tiktok ads", "sales funnel", "email sequence",
            "retargeting pixel", "conversion rate", "ab test", "local seo gmb", "viral hook"
        )
    )

    /** Resolves a multi-tag role label/alias to a canonical role ID, or "" if not a Cashflow role. */
    fun resolveRoleId(raw: String): String {
        val lower = raw.trim().lowercase()
        if (lower.isEmpty()) return ""
        val exact = ROLE_BUNDLES.firstOrNull { bundle ->
            bundle.roleId.equals(lower, ignoreCase = true) ||
                bundle.tags.any { it.lowercase() == lower }
        }
        if (exact != null) return exact.roleId
        val partial = ROLE_BUNDLES.firstOrNull { bundle ->
            bundle.tags.any { tag ->
                val t = tag.lowercase()
                t.length >= 3 && BengaliKeywordMatcher.containsSmartWord(lower, t)
            }
        }
        return partial?.roleId ?: ""
    }

    /** Resolves a Bengali/English position directive into ScenePositioning. */
    fun resolvePosition(raw: String): ScenePositioning? {
        val lower = raw.trim().lowercase()
        if (lower.isEmpty()) return null
        val matched = POSITION_TAGS.firstOrNull { bundle ->
            bundle.id.equals(lower, ignoreCase = true) ||
                bundle.tags.any { tag -> lower.contains(tag.lowercase()) }
        } ?: return null
        return ScenePositioning.fromKey(matched.id)
    }

    /** Resolves a Bengali/English animation directive into Animation3DStyle. */
    fun resolveAnimation3D(raw: String): Animation3DStyle? {
        val lower = raw.trim().lowercase()
        if (lower.isEmpty()) return null
        val matched = ANIMATION_TAGS.firstOrNull { bundle ->
            bundle.id.equals(lower, ignoreCase = true) ||
                bundle.tags.any { tag -> lower.contains(tag.lowercase()) }
        } ?: return null
        return Animation3DStyle.entries.firstOrNull { it.name == matched.id }
    }

    /** Human-readable Bengali label for a role ID. */
    fun findBundleByRoleId(roleId: String): RoleTagBundle? =
        ROLE_BUNDLES.firstOrNull { it.roleId == roleId }

    /** Sample Cashflow script showcasing roles, scenes, AI tools, SEO, marketing, icons, positions & animations. */
    val CASHFLOW_SAMPLE_SCRIPT: String = """
ক্যাশফ্লো: আসসালামু আলাইকুম! কম পুঁজিতে ২০২৬ সালে সেরা অনলাইন ইনকাম, এআই টুলস আর এসইও দিয়ে কীভাবে ব্যবসা শুরু করবেন—আজ জানব বাস্তব হিসাবসহ। [দৃশ্য: ক্যাশফ্লো স্টুডিও] [পজিশন: মুখোমুখি] [আইকন: cashflow badge] [এনিমেশন: স্পিন] [হাইলাইট: ক্যাশফ্লো গাইড]
সন্দিহান বন্ধু: দোস্ত, আমার হাতে তো মাত্র ১০ হাজার টাকা! এই পুঁজিতে কি আসলেই ব্যবসা বা অনলাইন ইনকাম সম্ভব? [দৃশ্য: ফুড কার্ট] [পজিশন: দোকানের সামনে] [ভাব: চিন্তা] [আইকন: low budget startup] [এনিমেশন: পালস]
কম পুঁজির উদ্যোক্তা: অবশ্যই সম্ভব! সঠিক ইউনিট ইকোনমিক্স আর লাভ-ক্ষতির হিসাব জানলে ছোট শুরুই বড় ক্যাশফ্লো তৈরি করে। [দৃশ্য: হিসাব রুম] [পজিশন: মিটিং] [কাজ: টাকা গোনা] [আইকন: profit margin] [এনিমেশন: বাউন্স]
এআই এক্সপার্ট: এখন চ্যাটজিপিটি, ক্লড আর জেমিনি দিয়ে কনটেন্ট রিসার্চ ও স্ক্রিপ্ট—সবই হচ্ছে দশ গুণ দ্রুত! [দৃশ্য: এআই ল্যাব] [পজিশন: ডেস্ক] [আইকন: chatgpt] [এনিমেশন: ঝলক] [হাইলাইট: ১০x দ্রুত AI]
এআই অটোমেশন: সাথে এন৮এন অটোমেশন আর ইলেভেনল্যাবস ভয়েস এআই যুক্ত করলে একাই পুরো এজেন্সির কাজ চালানো যায়। [দৃশ্য: এআই ল্যাব] [পজিশন: গ্রুপ] [আইকন: n8n automation] [এনিমেশন: গ্লাইড]
এসইও স্পেশালিস্ট: গুগলে এক নম্বর র‍্যাংক করতে লাগবে সঠিক কীওয়ার্ড রিসার্চ, অন-পেজ এসইও আর হাই-কোয়ালিটি ব্যাকলিংক। [দৃশ্য: এসইও রুম] [পজিশন: ডেস্ক] [আইকন: google seo rank] [এনিমেশন: পালস] [হাইলাইট: SEO #1 র‍্যাংক]
ডিজিটাল মার্কেটার: আর ফেসবুক অ্যাডস, রিটার্গেটিং পিক্সেল ও সেলস ফানেল দিয়ে প্রতিটি কাস্টমার থেকে আরওআই (ROI) বাড়বে তিন গুণ! [দৃশ্য: মার্কেটিং এজেন্সি] [পজিশন: মিটিং] [আইকন: meta ads] [এনিমেশন: বাউন্স]
ড্রপশিপার: কোনো গুদাম ছাড়াই ড্রপশিপিং ও ই-কমার্স স্টোরে অর্ডার নিয়ে সরাসরি কাস্টমারের কাছে ডেলিভারি দিন। [দৃশ্য: ড্রপশিপিং হাব] [পজিশন: দোকানের সামনে] [আইকন: dropshipping] [এনিমেশন: গ্লাইড]
কন্টেন্ট ক্রিয়েটর: নিয়মিত ইউটিউব ভিডিও, ভাইরাল হুক আর ক্যাপকাট এআই এডিটিং দিয়ে তৈরি করুন অ্যাডসেন্স ও স্পন্সরশিপ আয়। [দৃশ্য: ইউটিউব স্টুডিও] [পজিশন: ডেস্ক] [আইকন: youtube adsense] [এনিমেশন: স্পিন]
ফ্রিল্যান্সার: বিদেশি ক্লায়েন্টের সাথে ফাইভার ও আপওয়ার্কে কাজ করে সরাসরি ডলারে ইনকাম করুন ঘরে বসেই! [দৃশ্য: ফ্রিল্যান্সিং ডেস্ক] [পজিশন: ডেস্ক] [আইকন: freelance gig] [এনিমেশন: ওবল]
হিসাবরক্ষক: প্রতি মাসে ব্রেক-ইভেন পয়েন্ট ও নিট লাভ-ক্ষতির হিসাব রাখুন—তবেই ব্যবসা টিকবে এবং বড় হবে। [দৃশ্য: হিসাব রুম] [পজিশন: মিটিং] [কাজ: টাকা গোনা] [আইকন: roi calculator] [এনিমেশন: পালস]
ক্যাশফ্লো: এরকম আরও বিজনেস আইডিয়া, এআই টুলস ও মার্কেটিং টিপস পেতে ক্যাশফ্লো চ্যানেল সাবস্ক্রাইব ও ফলো করে পাশে থাকুন! [দৃশ্য: ক্যাশফ্লো স্টুডিও] [পজিশন: মুখোমুখি] [আইকন: cashflow badge] [এনিমেশন: স্পিন] [হাইলাইট: সাবস্ক্রাইব করুন]
""".trimIndent()

    val GEMINI_PROMPT_EXTENSION: String = """
CASHFLOW (ক্যাশফ্লো) CHANNEL EXTENSION — BUSINESS, ONLINE INCOME, AI TOOLS, MARKETING & SEO:
NEW OPTIONAL BRACKET TAGS (supported on every line alongside all existing tags):
• [রোল: ...] (aliases: অভিনেতা, role) — explicitly selects role ID/multi-tag
• [পজিশন: ...] (aliases: স্টেজ, position, stage, staging) — options: মুখোমুখি/ডেস্ক (face_to_face_desk), মিটিং/বসা (seated_meeting), দোকানের সামনে/স্টেজ (standing_front_of_shop), গ্রুপ/সার্কেল (group_circle)
• [আইকন: ...] (aliases: ভিজ্যুয়াল, প্রপ, icon, visual, prop) — pins exact AI/SEO/Marketing/Income icon card
• [এনিমেশন: ...] (aliases: অ্যানিমেশন, animation, anim) — options: স্পিন (SPIN_3D_SPARKLE), গ্লাইড (GLIDE_FORWARD), পালস (PULSE_THROB), শেক (RING_SHAKE), বাউন্স (FLOATING_BOUNCE), ওবল (PERSPECTIVE_WOBBLE)
• [হাইলাইট: ...] (aliases: ব্যাজ, highlight, badge) — pins highlight pill/badge text

ALL 24 CASHFLOW ROLES WITH MULTIPLE TAGS (use any tag alias):
• ক্যাশফ্লো হোস্ট: ক্যাশফ্লো, ক্যাশফ্লো হোস্ট, বিজনেস হোস্ট, cashflow, cf_host
• বিজনেস স্ট্র্যাটেজিস্ট: স্ট্র্যাটেজিস্ট, বিজনেস কনসালট্যান্ট, ব্যবসা উপদেষ্টা, strategist, consultant
• স্টার্টআপ ফাউন্ডার: স্টার্টআপ ফাউন্ডার, ফাউন্ডার, সিইও, সোলোপ্রেনিউর, founder, ceo
• কম পুঁজির উদ্যোক্তা: কম পুঁজির উদ্যোক্তা, ক্ষুদ্র উদ্যোক্তা, নতুন ব্যবসায়ী, low_budget, micro entrepreneur
• ই-কমার্স ও ড্রপশিপার: ড্রপশিপার, ই-কমার্স সেলার, অনলাইন সেলার, এফ-কমার্স, dropshipper, ecom
• অ্যাফিলিয়েট মার্কেটার: অ্যাফিলিয়েট মার্কেটার, অ্যাফিলিয়েট, কমিশন মার্কেটার, affiliate
• ফ্রিল্যান্সার: ফ্রিল্যান্সার, ফাইভার সেলার, আপওয়ার্ক সেলার, freelancer, fiverr seller, upwork seller
• অনলাইন ইনকাম কোচ: ইনকাম কোচ, বিজনেস কোচ, অনলাইন মেন্টর, coach, mentor
• এআই এক্সপার্ট: এআই এক্সপার্ট, প্রম্পট ইঞ্জিনিয়ার, চ্যাটজিপিটি এক্সপার্ট, ai expert, prompt engineer
• এআই অটোমেশন: এআই অটোমেশন, অটোমেশন এক্সপার্ট, এজেন্ট বিল্ডার, ai automation, n8n expert, nocode
• এসইও স্পেশালিস্ট: এসইও স্পেশালিস্ট, এসইও এক্সপার্ট, এসইও, seo, seo specialist
• ডিজিটাল মার্কেটার: ডিজিটাল মার্কেটার, অ্যাডস ম্যানেজার, মিডিয়া বায়ার, marketer, ads manager
• সোশ্যাল মিডিয়া ম্যানেজার: সোশ্যাল মিডিয়া ম্যানেজার, গ্রোথ ম্যানেজার, পেইজ ম্যানেজার, smm
• কন্টেন্ট ক্রিয়েটর: কন্টেন্ট ক্রিয়েটর, ইউটিউবার, ভ্লগার, youtuber, creator
• ভিডিও এডিটর: ভিডিও এডিটর, এডিটর, স্ক্রিপ্টরাইটার, copywriter, video editor
• গ্রাফিক ডিজাইনার: গ্রাফিক ডিজাইনার, ক্যানভা ডিজাইনার, থাম্বনেইল ডিজাইনার, designer
• ওয়েব ডেভেলপার: ওয়েব ডেভেলপার, অ্যাপ ডেভেলপার, ওয়ার্ডপ্রেস ডেভেলপার, web developer, dev
• সাস বিল্ডার: সাস বিল্ডার, মাইক্রো সাস, সফটওয়্যার ফাউন্ডার, saas builder, micro saas
• হিসাবরক্ষক (ROI): হিসাবরক্ষক, অ্যাকাউন্ট্যান্ট, লাভ-ক্ষতি বিশ্লেষক, accountant, roi analyst
• বিনিয়োগকারী: বিনিয়োগকারী, ইনভেস্টর, অ্যাঞ্জেল ইনভেস্টর, investor, vc
• এজেন্সি মালিক: এজেন্সি মালিক, ডিজিটাল এজেন্সি, টিম লিডার, agency owner
• সন্দিহান বন্ধু: সন্দিহান বন্ধু, অবিশ্বাসী বন্ধু, প্রশ্নকর্তা, skeptical friend, doubter
• বিদেশি ক্লায়েন্ট: বিদেশি ক্লায়েন্ট, ক্লায়েন্ট, বায়ার, foreign client, buyer
• নারী উদ্যোক্তা: উদ্যোক্তা আপু, নারী উদ্যোক্তা, বুটিক মালিক, female entrepreneur

12 NEW CASHFLOW SCENES FOR [দৃশ্য: ...]:
ক্যাশফ্লো স্টুডিও, পিচ স্টেজ, এআই ল্যাব, এসইও ওয়ার রুম, মার্কেটিং এজেন্সি, ড্রপশিপিং হাব, ফ্রিল্যান্সিং ডেস্ক, ইউটিউব স্টুডিও, প্রিন্ট ওয়ার্কশপ, ফুড কার্ট, হিসাব রুম, সাস অফিস

45 AI, SEO, MARKETING & INCOME ICON TAGS FOR [আইকন: ...]:
cashflow badge, low budget startup, roi calculator, profit margin, passive income, break even, unit economics, subscription mrr, wholesale retail, dropshipping, print on demand, micro saas, freelance gig, chatgpt, claude ai, gemini ai, midjourney, runway sora video ai, elevenlabs voice ai, n8n automation, cursor ai code, perplexity research, suno music ai, canva ai, capcut ai, google seo rank, keyword research, on page seo, backlink graph, local seo gmb, ctr boost, meta ads, google ads, tiktok ads, sales funnel, email sequence, retargeting pixel, conversion rate, ab test, youtube adsense, fb monetization, affiliate funnel, digital course, sponsorship, viral hook

EXAMPLE OUTPUT — CASHFLOW VIDEO:
[00:00 - 00:04] [এআই এক্সপার্ট]: চ্যাটজিপিটি আর এন৮এন অটোমেশন দিয়ে একাই পুরো এজেন্সির কাজ চালান! [দৃশ্য: এআই ল্যাব] [পজিশন: ডেস্ক] [আইকন: n8n automation] [এনিমেশন: স্পিন] [হাইলাইট: ১০x দ্রুত AI] [সাউন্ড: Laser Scan Sweep] [মিউজিক: নিউজ ও টেক]
[00:04 - 00:08] [এসইও স্পেশালিস্ট]: সঠিক কীওয়ার্ড রিসার্চ ও ব্যাকলিংক থাকলেই গুগলে #১ র‍্যাংক নিশ্চিত। [দৃশ্য: এসইও ওয়ার রুম] [পজিশন: মুখোমুখি] [আইকন: google seo rank] [এনিমেশন: পালস] [হাইলাইট: SEO #1] [সাউন্ড: Success Chime] [মিউজিক: ব্যবসায়িক অনুপ্রেরণা]
""".trimIndent()
}
