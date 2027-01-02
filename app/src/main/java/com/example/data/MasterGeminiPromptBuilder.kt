package com.example.data

import com.example.graphics.BangladeshiPaymentBadges
import com.example.graphics.ExactLogoResolver
import com.example.graphics.FullBodyCharacterRig
import com.example.graphics.SocialPlatform
import com.example.graphics.TechIconId
import com.example.graphics.UniversalIconId
import com.example.graphics.brta.BrtaAssetId
import com.example.graphics.career2027.Career2027AssetId
import com.example.graphics.cashflow.CashflowAssetId
import com.example.graphics.cyber_mfs.CyberMfsAssetId
import com.example.graphics.politics.PoliticsAssetId
import com.example.graphics.scenes.WorldSceneCatalog
import com.example.graphics.vehicles.VehicleTrafficCatalog

/**
 * Single authoritative, 100% offline Master Gemini Prompt generator.
 *
 * Reads EVERY live catalog directly from Kotlin source enums/lists so the Copy Gemini Prompt
 * ALWAYS matches the exact tags, character roles, motion cards, logos, props, animals, vehicles,
 * scenes, SFX cues, BGM moods, and emoji dictionaries that the app actually parses and renders.
 *
 * Zero hardcoded stale lists. Zero external API calls.
 */
data class MasterTagStats(
    val totalRoles: Int,
    val cashflowRoles: Int,
    val auroraScenes: Int,
    val obsidianScenes: Int,
    val prismaScenes: Int,
    val obsidianToolIcons: Int,
    val extraBrandLogos: Int,
    val socialPlatforms: Int,
    val paymentBankBrands: Int,
    val semanticTopicIcons: Int,
    val worldScenes: Int,
    val sceneBackdrops: Int,
    val vehicles: Int,
    val props: Int,
    val animals: Int,
    val icons3D: Int,
    val universalVectorIcons: Int,
    val techIcons: Int,
    val careerAssets: Int,
    val cyberMfsAssets: Int,
    val politicsAssets: Int,
    val cashflowAssets: Int,
    val sfxCues: Int,
    val bgmMoods: Int,
    val emojiCategories: Int,
    val totalEmojisInCatalog: Int,
    val layouts: Int,
    val poses: Int,
    val expressions: Int,
    val animations3D: Int,
    val transitions: Int,
    val themes: Int,
    val roleplayPresets: Int,
    val cinemaModes: Int,
    val graphModes: Int,
    val humanMotionIcons: Int,
    val brtaAssets: Int,
    val dailyLifeScenes: Int,
    val agriScenes: Int,
    val agriActions: Int,
    val supplyChainScenes: Int,
    val onlinePromoCategories: Int,
    val adScenePresets: Int
) {
    val totalBrandLogos: Int
        get() = obsidianToolIcons + extraBrandLogos + socialPlatforms + paymentBankBrands

    val totalVisualAssets: Int
        get() = prismaScenes + auroraScenes + obsidianScenes + worldScenes + sceneBackdrops +
            vehicles + props + animals + icons3D + universalVectorIcons + techIcons +
            careerAssets + cyberMfsAssets + politicsAssets + cashflowAssets + brtaAssets +
            dailyLifeScenes + agriScenes + supplyChainScenes + totalBrandLogos

    val summaryBadgeBn: String
        get() = "${totalRoles} রোল • ${roleplayPresets} রোলপ্লে • ${prismaScenes + auroraScenes + obsidianScenes} মোশন সিন • ${totalBrandLogos} ব্র্যান্ড লোগো • ${worldScenes + dailyLifeScenes + agriScenes + supplyChainScenes} সিন • ${props} প্রপ • ${sfxCues} SFX"
}

object MasterGeminiPromptBuilder {

    fun getTagSummaryStats(): MasterTagStats = MasterTagStats(
        totalRoles = FullBodyCharacterRig.ROLES.size,
        cashflowRoles = CashflowTagRegistry.ROLE_BUNDLES.size,
        auroraScenes = Aurora2027MotionCatalog.SCENES.size,
        obsidianScenes = ObsidianMotionCatalog.SCENES.size,
        prismaScenes = NebulaPrisma2027Catalog.SCENES.size,
        obsidianToolIcons = ObsidianMotionCatalog.ICONS.size,
        extraBrandLogos = ExactLogoResolver.ALL_EXTRA_BRAND_KEYS.size,
        socialPlatforms = SocialPlatform.entries.size,
        paymentBankBrands = BangladeshiPaymentBadges.BRANDS.size,
        semanticTopicIcons = ExactLogoResolver.ALL_TOPIC_ICON_KEYS.size,
        worldScenes = WorldSceneCatalog.ALL_SCENES.size,
        sceneBackdrops = SceneBackdrop.entries.size,
        vehicles = VehicleTrafficCatalog.ALL_VEHICLES.size,
        props = PropsCatalog.ALL_PROPS.size,
        animals = AnimalsCatalog.ALL_ANIMALS.size,
        icons3D = Icon3DType.entries.size,
        universalVectorIcons = UniversalIconId.entries.size,
        techIcons = TechIconId.entries.size,
        careerAssets = Career2027AssetId.entries.size,
        cyberMfsAssets = CyberMfsAssetId.entries.size,
        politicsAssets = PoliticsAssetId.entries.size,
        cashflowAssets = CashflowAssetId.entries.size,
        sfxCues = SfxCueType.entries.size,
        bgmMoods = BgmMood.entries.size,
        emojiCategories = UniversalAssetCatalog.ALL_CATEGORIES.size,
        totalEmojisInCatalog = UniversalAssetCatalog.ALL_CATEGORIES.sumOf { it.emojis.size },
        layouts = SlideLayoutType.entries.size,
        poses = CharacterPose.entries.size,
        expressions = CharacterExpression.entries.size,
        animations3D = Animation3DStyle.entries.size,
        transitions = TransitionStyle.entries.size,
        themes = NewspaperTheme.entries.size,
        roleplayPresets = RoleplayCatalog.RoleplayPresetId.entries.size,
        cinemaModes = CinemaCameraMode.entries.size,
        graphModes = StageVisualMode.entries.size,
        humanMotionIcons = HumanMotionIcon.entries.size,
        brtaAssets = BrtaAssetId.entries.size,
        dailyLifeScenes = DailyLifeScenePreset.entries.size,
        agriScenes = AgriScenePreset.entries.size,
        agriActions = AgriActionPreset.entries.size,
        supplyChainScenes = SupplyChainScenePreset.entries.size,
        onlinePromoCategories = OnlinePromoCategory.entries.size,
        adScenePresets = AdScenePreset.entries.size
    )

    /**
     * Generates the complete, 100%-synced offline Gemini Master Prompt containing
     * base formatting instructions plus every real live catalog tag in the app.
     */
    fun buildFullPrompt(basePrompt: String = ""): String {
        val stats = getTagSummaryStats()
        val sb = StringBuilder(24000)

        sb.appendLine("==================================================================")
        sb.appendLine("MOTIONVIDEOPRO — MASTER SCRIPT & TAG DIRECTORY (100% SYNCED)")
        sb.appendLine("Offline Exact Tag Engine | Zero Wrong Logos | Exact Scene Matching")
        sb.appendLine("==================================================================")
        sb.appendLine(
            "LIVE APP INVENTORY: ${stats.totalRoles} Character Roles | ${stats.roleplayPresets} Dual-Character Roleplay Presets | " +
                "${stats.poses} Poses | ${stats.expressions} Expressions | ${stats.humanMotionIcons} Motion Icons | ${stats.cinemaModes} Cinema Camera Modes | " +
                "${stats.prismaScenes} Nebula Prisma 2027 Kinetic Scenes | " +
                "${stats.auroraScenes} Aurora Neo 2027 Card Scenes | " +
                "${stats.obsidianScenes} Obsidian Motion Scenes | " +
                "${stats.totalBrandLogos} Exact Brand Logos | " +
                "${stats.worldScenes} World Scenes + ${stats.dailyLifeScenes} Daily Life + ${stats.agriScenes} Agri + ${stats.supplyChainScenes} Supply Chain + ${stats.sceneBackdrops} Backdrops | " +
                "${stats.vehicles} Vehicles | ${stats.props} Props | ${stats.animals} Animals/Birds/Insects | " +
                "${stats.graphModes} Chart/Graph Modes | ${stats.icons3D} 3D Icons | ${stats.universalVectorIcons} Vector Icons | ${stats.techIcons} Tech Icons | " +
                "${stats.careerAssets + stats.cyberMfsAssets + stats.politicsAssets + stats.cashflowAssets + stats.brtaAssets} Specialized Vector Assets (incl. BRTA) | " +
                "${stats.onlinePromoCategories} Online Promo Categories + ${stats.adScenePresets} Ad Scenes | " +
                "${stats.sfxCues} SFX Cues | ${stats.bgmMoods} BGM Moods | " +
                "${stats.emojiCategories} Emoji Categories (${stats.totalEmojisInCatalog}+ curated emojis)"
        )
        sb.appendLine()

        // 1. Strict Rules for Gemini Output
        sb.appendLine("=== STRICT RULES (MUST FOLLOW 100%) ===")
        sb.appendLine("1. Output ONLY timestamped Bengali/English script lines in this format:")
        sb.appendLine("   [00:00 - 00:04] [Speaker Role]: Spoken dialogue sentence. [tags...]")
        sb.appendLine("   Combine multiple matching tags on each line (scene + role + roleplay + acting/pose/movement + camera/cinema + graph/icon + slide underline/mark + sfx + bgm).")
        sb.appendLine("2. LONG-SCRIPT AUDIO-VISUAL SYNC RULES (CRITICAL FOR 10–30+ MIN VIDEOS):")
        sb.appendLine("   - Keep EVERY slide synced to natural spoken sentences: 4–10 seconds (~6–8s ideal for Bengali ~120 wpm speech). NEVER cram choppy 2–3s splits or huge multi-paragraph walls.")
        sb.appendLine("   - Keep timestamps sequential & gapless ([00:00 - 00:06], [00:06 - 00:13], [00:13 - 00:20] ...). NEVER overlap or skip time windows.")
        sb.appendLine("   - Do NOT drop or summarize spoken dialogue — every spoken sentence must map to its own timed slide so the audio track stays 100% locked to the visual scenes.")
        sb.appendLine("   - Use natural Bengali/English punctuation (।, ?, !, ,) so the app's weighted pause-snap engine aligns boundaries cleanly with the voiceover waveform.")
        sb.appendLine("3. EXACT ORIGINAL EMOJI, LOGO, ICON, PRODUCT, AI TOOL, GADGET, ELECTION SYMBOL & GRAPH SYNC RULE (CRITICAL — BIG LIVE SHOWCASE):")
        sb.appendLine("   - On EVERY line, include a vivid matching emoji ([ইমোজি:🚀] / [emoji:🤖]) AND whenever ANY product, AI tool, gadget, app, brand, food item, election/political symbol, or statistic/data is spoken, include its matching real name OR [icon:KEY] / [logo:KEY] / [গ্রাফ:KEY].")
        sb.appendLine("   - Bangladesh Election & Political Symbols auto-matched & animated BIG beside the text box: ধানের শীষ (BNP), নৌকা প্রতীক (AL), দাঁড়িপাল্লা (Jamaat), লাঙ্গল (JP), হাতপাখা (IAB), শাপলা প্রতীক (NCP), ট্রাক প্রতীক (GOP), ছাতা প্রতীক (LDP), কাস্তে (CPB), মশাল (Jasod), ব্যালট বক্স, জনসভা, মিছিল।")
        sb.appendLine("   - If ONE slide mentions MULTIPLE names (e.g. ChatGPT, Gemini আর Claude অথবা চাল, ডাল, তেল, লবণ অথবা ধানের শীষ, নৌকা, দাঁড়িপাল্লা), keep ALL of them in that spoken line in order — the app keeps the Subtitle Card steady until the sentence finishes while revealing EVERY emoji, logo, icon, product, AI tool, gadget, political symbol, or graph BIG & LIVE ONE BY ONE sequentially!")
        sb.appendLine("   - Phonetic Bengali/English aliases are auto-matched (e.g. ফেসবুক/পেজবুক/ফেজবুক->facebook, ইউটিউব/ইউটিউভ->youtube, গুগল/গুগোল->google, ক্লড/ক্লোড/claude.ai->claude, চ্যাটজিপিটি/চ্যাট জিপিটি->chatgpt, জেমিনি/জেমিনাই->gemini, কানভা->canva, হোয়াটসঅ্যাপ/হোয়াটসআপ->whatsapp, জিমেইল->gmail, প্লে স্টোর->playstore, প্রিমিয়ার প্রো->premiere, দাভিঞ্চি->davinci, গিটহাব->github, টেম্পোরারি জিমেইল->temp_mail).")
        sb.appendLine("   - NEVER add an unrelated [icon:KEY] or [logo:KEY]! If no brand is spoken, include a matching [ইমোজি:...] so the app brings that emoji icon to LIVE floating/glowing/sparkling animation BIG beside the text slide box.")
        sb.appendLine("4. EXACT SPOKEN NUMBER SYNC RULE (CRITICAL):")
        sb.appendLine("   - Whenever a line mentions a step/list number (১, ২, ৩, ৪, ৫, ০১, এক নম্বর, দ্বিতীয়, ধাপ ২, মাস ৩, Step 3), the app renders THAT EXACT number beside the logo/icon.")
        sb.appendLine("   - Keep spoken numbers consistent and accurate. Do NOT jump/mismatch step numbers in your script.")
        sb.appendLine("5. Choose ONLY tags listed below. Every bracket tag is parsed by the app and stripped from visible subtitles.")
        sb.appendLine("6. Supported directive tags:")
        sb.appendLine("   [prisma:KEY]       -> Nebula Prisma 2027 iridescent glass kinetic scene (${stats.prismaScenes} live systems)")
        sb.appendLine("   [search:QUERY]     -> Text auto-typed letter-by-letter into the live search bar + keyboard")
        sb.appendLine("   [form:Field=Val;Field2=Val2] -> Live form-fill UI fields auto-filled + cursor Submit")
        sb.appendLine("   [aurora:KEY]       -> Aurora Neo 2027 glassmorphism motion card + animated character")
        sb.appendLine("   [obsidian:KEY]     -> Obsidian Amber-Gold tool/explainer motion scene")
        sb.appendLine("   [icon:KEY] or [logo:KEY] -> Exact brand/tool/payment/social logo or visual cue")
        sb.appendLine("   [রোল:KEY] / [role:KEY]   -> Primary character role ID or Bengali alias")
        sb.appendLine("   [রোলপ্লে:KEY] / [roleplay:KEY] -> Dual-character acting interaction preset (${stats.roleplayPresets} presets)")
        sb.appendLine("   [দৃশ্য:NAME] / [scene:NAME] -> Background world/daily/agri/supply scene")
        sb.appendLine("   [পজিশন:KEY] / [position:KEY] -> Character staging position")
        sb.appendLine("   [কাজ:TEXT] / [action:TEXT] -> Character pose/activity (${stats.poses} poses)")
        sb.appendLine("   [অঙ্গভঙ্গি:TEXT] / [gesture:TEXT] / [চলাফেরা:TEXT] / [movement:TEXT] -> Body movement & speaking gesture")
        sb.appendLine("   [ভাব:TEXT] / [mood:TEXT] -> Facial expression & emotional mood (${stats.expressions} expressions)")
        sb.appendLine("   [কাস্ট:TEXT] / [cast:TEXT] -> Solo / 2-person / 3-person / crowd")
        sb.appendLine("   [সিনেমা:KEY] / [cinema:KEY] -> Cinema camera zoom/pan/tracking mode (${stats.cinemaModes} modes)")
        sb.appendLine("   [ডিরেকশন:TEXT] / [camera:TEXT] -> Camera framing & blocking hint")
        sb.appendLine("   [গ্রাফ:KEY] / [graph:KEY] / [chart:KEY] -> Graph/chart/gauge/comparison visual mode")
        sb.appendLine("   [দাগ:KEY] / [mark:KEY] / [আন্ডারলাইন:KEY] / [পয়েন্টার:KEY] -> Slide draw-line / underline / highlight mark (CHECK/CROSS/GLOW/HIGHLIGHT)")
        sb.appendLine("   [রিভিল:KEY] / [reveal:KEY] -> Slide text reveal motion (PEN_WRITE / SLIDE_UP / ZOOM_IN)")
        sb.appendLine("   [ভার্ডিক্ট:RIGHT|WRONG|AUTO] / [verdict:KEY] -> Fact-check right/wrong stamp override")
        sb.appendLine("   [প্রমো:KEY] / [promo:KEY] -> Commercial ad scene preset (${stats.adScenePresets} presets)")
        sb.appendLine("   [যানবাহন:NAME] / [vehicle:NAME] -> Animated moving vehicle")
        sb.appendLine("   [প্রপ:NAME] / [prop:NAME] -> Carryable prop item")
        sb.appendLine("   [প্রাণী:NAME] / [animal:NAME] -> Animated animal, bird, aquatic or insect")
        sb.appendLine("   [এনিমেশন:KEY] / [anim:KEY] -> 3D icon/card motion style")
        sb.appendLine("   [হাইলাইট:TEXT] / [badge:TEXT] -> Short highlight badge (2–4 words max)")
        sb.appendLine("   [টেক্সট:TEXT] / [caption:TEXT] -> Short kinetic motion callout")
        sb.appendLine("   [ইমোজি:EMOJI] / [emoji:EMOJI] -> Optional exact emoji override")
        sb.appendLine("   [সাউন্ড:NAME] / [sfx:NAME] -> Sound effect cue")
        sb.appendLine("   [মিউজিক:KEY] / [bgm:KEY] -> Background music mood")
        sb.appendLine("   [থিম:KEY] / [theme:KEY] -> Card visual theme (optional)")
        sb.appendLine("   [লেআউট:KEY] / [layout:KEY] -> Slide layout type (optional)")
        sb.appendLine("   [ট্রানজিশন:KEY] / [transition:KEY] -> Optical cut style (auto | cross_dissolve | light_leak | whip_pan | dip_black | zoom_cut | none)")
        sb.appendLine("   [ক্যামেরা:KEY] / [camera_mode:KEY] -> Cinema camera movement (auto | drone_aerial | low_angle_hero | high_angle_overview | dolly_pull_out | orbit_reveal | whip_pan | slow_push_in | pan_left_right | pan_right_left | over_shoulder | handheld_shake)")
        sb.appendLine("   [ডিরেক্টর:KEY] / [director:KEY] -> Scene look (clean_cinema | drama_stage | classic)")
        sb.appendLine("   [গ্রেড:KEY] / [grade:KEY] -> Cinema color grading LUT (auto | golden_hour | teal_orange | warm_doc | moody_night | newsroom | village_natural | none)")
        sb.appendLine("   [অ্যাম্বিয়েন্স:KEY] / [ambience:KEY] -> Realistic ambient sound bed (none | village | rain | market | city | newsroom)")
        sb.appendLine("7. Keep Business / AI / Tutorial / SEO / Cashflow scripts on Nebula Prisma 2027, Aurora 2027, or Obsidian scenes — NEVER mix village/hospital/slum scenes unless the dialogue talks about them.")
        sb.appendLine("8. Keep Dramatic / Family / Social Story scripts with real speaking character roles (avoid generic narrator for character dialogue).")
        sb.appendLine()

        // 2. Nebula Prisma 2027 Kinetic Motion Scenes (16)
        sb.appendLine("=== NEBULA PRISMA 2027 KINETIC SCENES ([prisma:KEY]) — ${stats.prismaScenes} SCENES ===")
        sb.appendLine("Best for: Form fills, live search typing, Play/App Store installs, AI chat prompts, exact step numbers, rolling money counters, 3-month calendars, security dossiers, stopwatch hooks, checklists, race bars, hub networks, crowd filters, storyboards, animated follow CTAs.")
        NebulaPrisma2027Catalog.SCENES.forEach { s ->
            sb.appendLine("- ${s.key}: ${s.title} — ${s.descriptionBn} (mood=${s.defaultMood.name})")
        }
        sb.appendLine()

        // 3. Aurora Neo 2027 Card Scenes (12)
        sb.appendLine("=== AURORA NEO 2027 MOTION CARD SCENES ([aurora:KEY]) — ${stats.auroraScenes} SCENES ===")
        sb.appendLine("Best for: Business ideas, Cashflow, Online income, Comparisons, Profit formulas, Charts, Maps, CTA.")
        Aurora2027MotionCatalog.SCENES.forEach { s ->
            sb.appendLine("- ${s.key}: ${s.title} — ${s.descriptionBn}")
        }
        sb.appendLine()

        // 4. Obsidian Motion Graphics Scenes (22)
        sb.appendLine("=== OBSIDIAN AMBER-GOLD MOTION SCENES ([obsidian:KEY]) — ${stats.obsidianScenes} SCENES ===")
        sb.appendLine("Best for: AI tool lists, Website showcases, Software tutorials, Freelancing platforms, Security alerts.")
        ObsidianMotionCatalog.SCENES.forEach { s ->
            sb.appendLine("- ${s.key}: ${s.title} — ${s.descriptionBn}")
        }
        sb.appendLine()

        // 4. All Exact Brand / Tool / Social / Payment Logos
        sb.appendLine("=== EXACT BRAND & TOOL LOGOS ([icon:KEY] or [logo:KEY]) — ${stats.totalBrandLogos} BRANDS ===")
        sb.appendLine("1) AI & Productivity Tool Logos (${stats.obsidianToolIcons}):")
        sb.appendLine("   " + ObsidianMotionCatalog.ICONS.joinToString(", ") { it.key })
        sb.appendLine("2) Extra AI, E-commerce & Freelance Brands (${stats.extraBrandLogos}):")
        sb.appendLine("   " + ExactLogoResolver.ALL_EXTRA_BRAND_DISPLAY.joinToString(", "))
        sb.appendLine("3) Social Platforms (${stats.socialPlatforms}):")
        sb.appendLine("   " + SocialPlatform.entries.joinToString(", ") { "${it.key} (${it.displayName})" })
        sb.appendLine("4) Bangladesh MFS, Banks, Gateways & Cards (${stats.paymentBankBrands}):")
        BangladeshiPaymentBadges.BRANDS.groupBy { it.category }.forEach { (cat, list) ->
            sb.appendLine("   [$cat]: " + list.joinToString(", ") { it.key })
        }
        sb.appendLine("5) Semantic Topic Fallback Icons (no brand logo, ${stats.semanticTopicIcons}):")
        sb.appendLine("   " + ExactLogoResolver.ALL_TOPIC_ICON_KEYS.joinToString(", "))
        sb.appendLine()

        // 5. Cashflow Multi-Tag System
        sb.appendLine("=== CASHFLOW CHANNEL ROLE & VISUAL TAGS (${stats.cashflowRoles} ROLES) ===")
        CashflowTagRegistry.ROLE_BUNDLES.forEach { b ->
            val aliases = b.tags.take(4).joinToString("/")
            sb.appendLine("- ${b.roleId} (${b.displayTitle}): aliases=[$aliases] | scene=${b.defaultScene.name} | pos=${b.defaultPosition.key}")
        }
        sb.appendLine("Cashflow Scene Groups:")
        CashflowTagRegistry.SCENE_TAGS.forEach { s ->
            sb.appendLine("- ${s.id}: ${s.label} (${s.tags.take(3).joinToString("/")})")
        }
        sb.appendLine("Cashflow Visual Icon Hints:")
        CashflowTagRegistry.ICON_TAG_GROUPS.forEach { (group, items) ->
            sb.appendLine("- $group: ${items.joinToString(", ")}")
        }
        sb.appendLine()

        // 6. ALL Character Roles (dynamic read from FullBodyCharacterRig.ROLES)
        val cashflowIds = CashflowTagRegistry.ROLE_BUNDLES.map { it.roleId }.toSet()
        val otherRoles = FullBodyCharacterRig.ROLES.filterNot { it.id in cashflowIds }
        sb.appendLine("=== ALL OTHER CHARACTER ROLES ([রোল:ID] / [Speaker Role]:) — ${otherRoles.size} ROLES ===")
        sb.appendLine(otherRoles.joinToString(", ") { "${it.id}(${it.displayLabel.substringBefore(" (")})" })
        sb.appendLine()

        // 7. World Scenes & Backdrops
        sb.appendLine("=== ALL WORLD SCENES ([দৃশ্য:NAME]) — ${stats.worldScenes} SCENES ===")
        WorldSceneCatalog.ALL_SCENES.groupBy { it.category }.forEach { (cat, scenes) ->
            sb.appendLine("[${cat.titleBn}]: " + scenes.joinToString(", ") { it.titleBn })
        }
        sb.appendLine()
        sb.appendLine("=== ALL SCENE BACKDROP KEYS (${stats.sceneBackdrops}) ===")
        sb.appendLine(SceneBackdrop.entries.joinToString(", ") { it.name })
        sb.appendLine()

        // 8. Staging, Poses, Expressions, Acting, Roleplay, Camera, Graphs, Marks & Animations
        sb.appendLine("=== ROLEPLAY ACTING PRESETS ([রোলপ্লে:KEY]) — ${stats.roleplayPresets} DUAL-CHARACTER INTERACTIONS ===")
        RoleplayCatalog.RoleplayPresetId.entries.groupBy { it.category }.forEach { (cat, list) ->
            sb.appendLine("[${cat.labelBn}]: " + list.joinToString(", ") {
                "${it.key}(${it.labelBn}: ${it.defaultLeftRole}+${it.defaultRightRole})"
            })
        }
        sb.appendLine()

        sb.appendLine("=== CINEMA CAMERA, GRAPHS, SLIDE UNDERLINE/POINTER MARKS & VERDICTS ===")
        sb.appendLine("Cinema Camera ([সিনেমা:KEY] — ${stats.cinemaModes}): " + CinemaCameraMode.entries.joinToString(", ") { "${it.key}(${it.labelBn})" })
        sb.appendLine("Graph/Chart Modes ([গ্রাফ:KEY] — ${stats.graphModes}): " + StageVisualMode.entries.joinToString(", ") { it.name })
        sb.appendLine("Trend Directions: " + ScriptTrendDirection.entries.joinToString(", ") { "${it.name}(${it.labelBn} ${it.arrow})" })
        sb.appendLine("Slide Pointer/Underline/Highlight Marks ([দাগ:KEY] / [আন্ডারলাইন:KEY] / [পয়েন্টার:KEY]): CHECK(সবুজ টিক), CROSS(লাল ক্রস), GLOW(গ্লো হাইলাইট), HIGHLIGHT(দাগ/আন্ডারলাইন)")
        sb.appendLine("Text Reveal Motions ([রিভিল:KEY]): " + TextRevealStyle.entries.joinToString(", ") { "${it.name}(${it.label})" })
        sb.appendLine("Fact-Check Stamp ([ভার্ডিক্ট:KEY]): " + FactCheckOverride.entries.joinToString(", ") { "${it.name}(${it.shortLabel})" })
        sb.appendLine()

        sb.appendLine("=== STAGING, CAMERA, POSES, EXPRESSIONS & ANIMATIONS ===")
        sb.appendLine("Positions ([পজিশন:KEY]): " + ScenePositioning.entries.joinToString(", ") { "${it.key}(${it.label})" })
        sb.appendLine("Interaction Modes: " + InteractionMode.entries.joinToString(", ") { it.key })
        sb.appendLine("Cast Modes ([কাস্ট:KEY]): " + CastMode.entries.joinToString(", ") { "${it.name}(${it.label})" })
        sb.appendLine("Camera Framing ([ডিরেকশন:KEY]): " + CameraFraming.entries.joinToString(", ") { "${it.key}(${it.label})" })
        sb.appendLine("Lighting ([লাইটিং:KEY]): " + SceneLighting.entries.joinToString(", ") { "${it.key}(${it.label})" })
        sb.appendLine("Place Types: " + PlaceType.entries.joinToString(", ") { it.key })
        sb.appendLine("Character Poses ([কাজ:KEY] — ${stats.poses}): " + CharacterPose.entries.joinToString(", ") { "${it.key}(${it.label})" })
        sb.appendLine("Expressions ([ভাব:KEY] — ${stats.expressions}): " + CharacterExpression.entries.joinToString(", ") { "${it.name}(${it.label})" })
        sb.appendLine("Human Motion Icons ([অঙ্গভঙ্গি:KEY] — ${stats.humanMotionIcons}): " + HumanMotionIcon.entries.joinToString(", ") { "${it.name}(${it.label})" })
        sb.appendLine("3D Animations ([এনিমেশন:KEY] — ${stats.animations3D}): " + Animation3DStyle.entries.joinToString(", ") { "${it.name}(${it.label})" })
        sb.appendLine("Layouts ([লেআউট:KEY] — ${stats.layouts}): " + SlideLayoutType.entries.joinToString(", ") { it.name })
        sb.appendLine("Card Entrances: " + CardEntranceStyle.entries.joinToString(", ") { it.name })
        sb.appendLine("Transitions ([ট্রানজিশন:KEY] — ${stats.transitions}): " + TransitionStyle.entries.joinToString(", ") { it.name })
        sb.appendLine("Themes ([থিম:KEY] — ${stats.themes}): " + NewspaperTheme.entries.joinToString(", ") { "${it.name}(${it.label})" })
        sb.appendLine("Card Box Styles: " + CardBoxStyle.entries.joinToString(", ") { it.name })
        sb.appendLine("Text Reveals: " + TextRevealStyle.entries.joinToString(", ") { it.name })
        sb.appendLine("Font Styles: " + SlideFontStyle.entries.joinToString(", ") { it.name })
        sb.appendLine()

        // 9. Vehicles, Props, Animals
        sb.appendLine("=== ALL ANIMATED VEHICLES ([যানবাহন:NAME]) — ${stats.vehicles} VEHICLES ===")
        sb.appendLine(VehicleTrafficCatalog.ALL_VEHICLES.joinToString(", ") { it.titleBn })
        sb.appendLine("MovingPropType Keys: " + MovingPropType.entries.joinToString(", ") { it.name })
        sb.appendLine()

        sb.appendLine("=== ALL CARRYABLE PROPS ([প্রপ:NAME]) — ${stats.props} PROPS ===")
        PropsCatalog.ALL_PROPS.groupBy { it.category }.forEach { (cat, items) ->
            sb.appendLine("[${cat.labelBn}]: " + items.joinToString(", ") { it.labelBn })
        }
        sb.appendLine()

        sb.appendLine("=== ALL ANIMALS, BIRDS, AQUATIC & INSECTS ([প্রাণী:NAME]) — ${stats.animals} CREATURES ===")
        AnimalsCatalog.ALL_ANIMALS.groupBy { it.category }.forEach { (cat, items) ->
            sb.appendLine("[${cat.labelBn}]: " + items.joinToString(", ") { it.labelBn })
        }
        sb.appendLine()

        // 10. 3D Icons, Vector Icons, Specialized Assets & Emoji Categories
        sb.appendLine("=== 3D ICONS, VECTOR ICONS & EMOJI CATEGORIES ===")
        sb.appendLine("Icon3DType (${stats.icons3D}): " + Icon3DType.entries.joinToString(", ") { "${it.name}${it.defaultEmoji}" })
        sb.appendLine("Universal Vector Icons (${stats.universalVectorIcons}): " + UniversalIconId.entries.joinToString(", ") { it.name })
        sb.appendLine("Premium Tech Icons (${stats.techIcons}): " + TechIconId.entries.joinToString(", ") { it.name })
        sb.appendLine("Cashflow Vector Assets (${stats.cashflowAssets}): " + CashflowAssetId.entries.joinToString(", ") { it.name })
        sb.appendLine("Career 2027 Assets (${stats.careerAssets}): " + Career2027AssetId.entries.joinToString(", ") { it.name })
        sb.appendLine("Cyber & MFS Assets (${stats.cyberMfsAssets}): " + CyberMfsAssetId.entries.joinToString(", ") { it.name })
        sb.appendLine("Politics Assets (${stats.politicsAssets}): " + PoliticsAssetId.entries.joinToString(", ") { it.name })
        sb.appendLine("BRTA & License Assets (${stats.brtaAssets}): " + BrtaAssetId.entries.joinToString(", ") { it.name })
        sb.appendLine()

        // 10B. Daily Life, Agri, Supply Chain & Commercial Promo Catalogs
        sb.appendLine("=== DAILY LIFE, AGRICULTURE, SUPPLY CHAIN & COMMERCIAL PROMO SCENES ===")
        sb.appendLine("Daily Life Scenes (${stats.dailyLifeScenes} — [দৃশ্য:LABEL]): " + DailyLifeScenePreset.entries.joinToString(", ") { "${it.key}(${it.labelBn})" })
        sb.appendLine("Agri Scenes (${stats.agriScenes} — [দৃশ্য:LABEL]): " + AgriScenePreset.entries.joinToString(", ") { "${it.key}(${it.labelBn})" })
        sb.appendLine("Agri Actions (${stats.agriActions} — [কাজ:LABEL]): " + AgriActionPreset.entries.joinToString(", ") { "${it.key}(${it.labelBn})" })
        sb.appendLine("Supply Chain Scenes (${stats.supplyChainScenes} — [দৃশ্য:LABEL]): " + SupplyChainScenePreset.entries.joinToString(", ") { "${it.key}(${it.labelBn})" })
        sb.appendLine("Online Promo Categories (${stats.onlinePromoCategories}): " + OnlinePromoCategory.entries.joinToString(", ") { "${it.key}(${it.labelBn})" })
        sb.appendLine("Ad Scene Presets ([প্রমো:KEY] — ${stats.adScenePresets}): " + AdScenePreset.entries.joinToString(", ") { "${it.key}(${it.labelBn})" })
        sb.appendLine("Ad Slide Positions: " + AdSlidePosition.entries.joinToString(", ") { "${it.key}(${it.labelBn})" })
        sb.appendLine("Promo Character Presets: " + PromoCharacterPreset.entries.joinToString(", ") { "${it.key}(${it.labelBn})" })
        sb.appendLine("Promo Trust Badges: " + PromoTrustBadge.entries.joinToString(", ") { "${it.key}(${it.labelBn})" })
        sb.appendLine()

        sb.appendLine("Emoji Categories (${stats.emojiCategories} categories, ${stats.totalEmojisInCatalog}+ curated emojis — [ইমোজি:EMOJI]):")
        UniversalAssetCatalog.ALL_CATEGORIES.forEach { cat ->
            sb.appendLine("- ${cat.title}: ${cat.emojis.take(14).joinToString(" ")}")
        }
        sb.appendLine()

        // 11. SFX & BGM
        sb.appendLine("=== ALL SOUND EFFECTS ([সাউন্ড:NAME]) — ${stats.sfxCues} SFX CUES ===")
        SfxCueType.entries.groupBy { it.category }.forEach { (cat, cues) ->
            sb.appendLine("[${cat.labelBn}]: " + cues.joinToString(", ") { it.label })
        }
        sb.appendLine()
        sb.appendLine("=== ALL BACKGROUND MUSIC MOODS ([মিউজিক:KEY]) — ${stats.bgmMoods} MOODS ===")
        sb.appendLine(BgmMood.entries.joinToString(", ") { "${it.key}(${it.labelBn})" })
        sb.appendLine()

        // 12. Ready Copy-Paste Examples (Nebula Prisma 2027 + Aurora 2027 + Obsidian 27)
        sb.appendLine("=== EXAMPLE 1 — NEBULA PRISMA 2027 KINETIC SCRIPT (FORMS/SEARCH/EXACT NUMBERS/CTA) ===")
        sb.appendLine(NebulaPrisma2027Catalog.SAMPLE_PRISMA_SCRIPT.lines().take(6).joinToString("\n"))
        sb.appendLine()
        sb.appendLine("=== EXAMPLE 2 — AURORA NEO 2027 BUSINESS CARD SCRIPT ===")
        sb.appendLine(Aurora2027MotionCatalog.SAMPLE_AURORA_SCRIPT.lines().take(5).joinToString("\n"))
        sb.appendLine()
        sb.appendLine("=== EXAMPLE 3 — OBSIDIAN 27 AI TOOLS SCRIPT ===")
        sb.appendLine(ObsidianMotionCatalog.SAMPLE_OBSIDIAN_SCRIPT.lines().take(5).joinToString("\n"))
        sb.appendLine()
        sb.appendLine("=== EXAMPLE 4 — FULL COMBINED MULTI-TAG ACTING, CAMERA, GRAPH & SLIDE UNDERLINE ===")
        sb.appendLine("[00:00 - 00:04] [উপস্থাপক]: ২০২৭ সালে আপনার আয় ৭৫% বাড়াতে ৩টি সহজ ধাপ দেখুন। [aurora:growth_chart] [গ্রাফ:BAR_CHART_COMPARISON] [সিনেমা:push_in] [দাগ:আন্ডারলাইন] [রিভিল:PEN_WRITE] [ভাব:HAPPY] [অঙ্গভঙ্গি:CELEBRATING] [সাউন্ড:Cash Register] [মিউজিক:corporate]")
        sb.appendLine("[00:04 - 00:08] [কাস্টমার]: ভাই, দাম একটু কমান না? আমরা নিয়মিত কিনি! [রোল:customer] [রোলপ্লে:bargaining] [দৃশ্য:সবজি ও মাছের বাজার] [পজিশন:shop_front] [কাজ:pointing] [ভাব:EXPLAINING] [সিনেমা:speaker_pan] [চলাফেরা:সামনে এগিয়ে কথা বলা] [সাউন্ড:Market Crowd]")
        sb.appendLine("[00:08 - 00:12] [পুলিশ]: অজানা কলে কখনো ওটিপি বা বিকাশ পিন দেবেন না! [রোল:police] [লোগো:bkash] [দৃশ্য:থানা / পুলিশ স্টেশন] [ভাব:ANGRY_WARNING] [সিনেমা:dramatic_zoom] [দাগ:CROSS] [ভার্ডিক্ট:WRONG] [হাইলাইট:সাবধান!] [সাউন্ড:Error Buzzer]")
        sb.appendLine("[00:12 - 00:16] [উদ্যোক্তা]: সরকারি পোর্টালে সঠিক নিয়মে যাচাই করে নিরাপদে এগিয়ে যান। [রোল:entrepreneur_startup] [দাগ:CHECK] [ভার্ডিক্ট:RIGHT] [রিভিল:PEN_WRITE] [গ্রাফ:PERCENT_GAUGE_AND_TREND] [সিনেমা:wide_establishing] [সাউন্ড:Level Up Chime]")
        sb.appendLine()

        // 13. Preserve legacy dramatic/base prompt guidance without losing a single existing instruction
        if (basePrompt.isNotBlank()) {
            sb.appendLine("=== ADDITIONAL STORY, DIALOGUE & TIMING GUIDELINES (LEGACY BASE) ===")
            sb.appendLine(basePrompt.trim())
        }

        return sb.toString().trim()
    }

    /**
     * Compact preview summary shown inside the Guide / Script Editor UI box.
     */
    fun buildPreviewText(): String {
        val s = getTagSummaryStats()
        return """
            ✅ Master Gemini Prompt (100% Live App-Synced • Offline)
            • ${s.totalRoles} ক্যারেক্টার রোল (${s.cashflowRoles} ক্যাশফ্লোসহ) + ${s.roleplayPresets} রোলপ্লে অ্যাক্টিং প্রিসেট
            • ${s.poses} পোজ ও চলাফেরা + ${s.expressions} অভিব্যক্তি + ${s.cinemaModes} সিনেমা ক্যামেরা শট
            • ${s.prismaScenes} Nebula Prisma 2027 + ${s.auroraScenes} Aurora 2027 + ${s.obsidianScenes} Obsidian মোশন সিন
            • ${s.graphModes} গ্রাফ/চার্ট মোড + স্লাইড দাগ/আন্ডারলাইন/ভার্ডিক্ট ([দাগ:], [রিভিল:], [ভার্ডিক্ট:])
            • ${s.totalBrandLogos} সঠিক ব্র্যান্ড/টুল/পেমেন্ট/সোশ্যাল লোগো (বাংলা/ইংরেজি বানান অ্যালিয়াসসহ)
            • ${s.worldScenes} ওয়ার্ল্ড + ${s.dailyLifeScenes} দৈনন্দিন + ${s.agriScenes} কৃষি + ${s.supplyChainScenes} সাপ্লাই সিন + ${s.vehicles} যানবাহন
            • ${s.props} প্রপ + ${s.animals} প্রাণী/পাখি/পোকা + ${s.icons3D + s.universalVectorIcons + s.techIcons + s.brtaAssets} 3D/ভেক্টর/BRTA আইকন
            • ${s.sfxCues} SFX সাউন্ড + ${s.bgmMoods} BGM মুড + ${s.emojiCategories} ইমোজি ক্যাটাগরি + লম্বা স্ক্রিপ্ট অডিও সিঙ্ক গাইড
        """.trimIndent()
    }
}
