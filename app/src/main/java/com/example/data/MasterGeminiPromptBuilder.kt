package com.example.data

import com.example.graphics.BangladeshiPaymentBadges
import com.example.graphics.ExactLogoResolver
import com.example.graphics.FullBodyCharacterRig
import com.example.graphics.SocialPlatform
import com.example.graphics.TechIconId
import com.example.graphics.UniversalIconId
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
    val themes: Int
) {
    val totalBrandLogos: Int
        get() = obsidianToolIcons + extraBrandLogos + socialPlatforms + paymentBankBrands

    val totalVisualAssets: Int
        get() = auroraScenes + obsidianScenes + worldScenes + sceneBackdrops +
            vehicles + props + animals + icons3D + universalVectorIcons + techIcons +
            careerAssets + cyberMfsAssets + politicsAssets + cashflowAssets + totalBrandLogos

    val summaryBadgeBn: String
        get() = "${totalRoles} রোল • ${auroraScenes + obsidianScenes} মোশন কার্ড • ${totalBrandLogos} ব্র্যান্ড লোগো • ${worldScenes} সিন • ${props} প্রপ • ${animals} প্রাণী • ${sfxCues} SFX"
}

object MasterGeminiPromptBuilder {

    fun getTagSummaryStats(): MasterTagStats = MasterTagStats(
        totalRoles = FullBodyCharacterRig.ROLES.size,
        cashflowRoles = CashflowTagRegistry.ROLE_BUNDLES.size,
        auroraScenes = Aurora2027MotionCatalog.SCENES.size,
        obsidianScenes = ObsidianMotionCatalog.SCENES.size,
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
        themes = NewspaperTheme.entries.size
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
            "LIVE APP INVENTORY: ${stats.totalRoles} Character Roles | " +
                "${stats.auroraScenes} Aurora Neo 2027 Card Scenes | " +
                "${stats.obsidianScenes} Obsidian Motion Scenes | " +
                "${stats.totalBrandLogos} Exact Brand Logos | " +
                "${stats.worldScenes} World Scenes + ${stats.sceneBackdrops} Backdrops | " +
                "${stats.vehicles} Vehicles | ${stats.props} Props | ${stats.animals} Animals/Birds/Insects | " +
                "${stats.icons3D} 3D Icons | ${stats.universalVectorIcons} Vector Icons | ${stats.techIcons} Tech Icons | " +
                "${stats.careerAssets + stats.cyberMfsAssets + stats.politicsAssets + stats.cashflowAssets} Specialized Vector Assets | " +
                "${stats.sfxCues} SFX Cues | ${stats.bgmMoods} BGM Moods | " +
                "${stats.emojiCategories} Emoji Categories (${stats.totalEmojisInCatalog}+ curated emojis)"
        )
        sb.appendLine()

        // 1. Strict Rules for Gemini Output
        sb.appendLine("=== STRICT RULES (MUST FOLLOW 100%) ===")
        sb.appendLine("1. Output ONLY timestamped Bengali/English script lines in this format:")
        sb.appendLine("   [00:00 - 00:04] [Speaker Role]: Spoken dialogue sentence. [tags...]")
        sb.appendLine("   Keep each slide 3–6 seconds so motion graphics stay crisp and synced to audio.")
        sb.appendLine("2. EXACT BRAND LOGO RULE (CRITICAL):")
        sb.appendLine("   - A company/tool logo ONLY appears when you write its REAL name in the script OR add [icon:KEY] / [logo:KEY].")
        sb.appendLine("   - NEVER add an unrelated [icon:KEY] or [logo:KEY]! If no brand is spoken, OMIT [logo:...] so the app shows a matching topic icon.")
        sb.appendLine("3. Choose ONLY tags listed below. Every bracket tag is parsed by the app and stripped from visible subtitles.")
        sb.appendLine("4. Supported directive tags:")
        sb.appendLine("   [aurora:KEY]       -> Aurora Neo 2027 glassmorphism motion card + animated character")
        sb.appendLine("   [obsidian:KEY]     -> Obsidian Amber-Gold tool/explainer motion scene")
        sb.appendLine("   [icon:KEY] or [logo:KEY] -> Exact brand/tool/payment/social logo or visual cue")
        sb.appendLine("   [রোল:KEY] / [role:KEY]   -> Character role ID or Bengali alias")
        sb.appendLine("   [দৃশ্য:NAME] / [scene:NAME] -> Background world scene or location")
        sb.appendLine("   [পজিশন:KEY] / [position:KEY] -> Character staging position")
        sb.appendLine("   [কাজ:TEXT] / [action:TEXT] -> Character action/pose")
        sb.appendLine("   [ভাব:TEXT] / [mood:TEXT] -> Facial expression & mood")
        sb.appendLine("   [কাস্ট:TEXT] / [cast:TEXT] -> Solo / 2-person / 3-person / crowd")
        sb.appendLine("   [ডিরেকশন:TEXT] / [camera:TEXT] -> Camera framing & movement")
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
        sb.appendLine("   [ট্রানজিশন:KEY] / [transition:KEY] -> Slide transition (optional)")
        sb.appendLine("5. Keep Business / AI / SEO / Cashflow scripts on Aurora 2027 or Obsidian scenes — NEVER mix village/hospital/slum scenes unless the dialogue talks about them.")
        sb.appendLine("6. Keep Dramatic / Family / Social Story scripts with real speaking character roles (avoid generic narrator for character dialogue).")
        sb.appendLine()

        // 2. Aurora Neo 2027 Card Scenes (12)
        sb.appendLine("=== AURORA NEO 2027 MOTION CARD SCENES ([aurora:KEY]) — ${stats.auroraScenes} SCENES ===")
        sb.appendLine("Best for: Business ideas, Cashflow, Online income, Comparisons, Profit formulas, Charts, Maps, CTA.")
        Aurora2027MotionCatalog.SCENES.forEach { s ->
            sb.appendLine("- ${s.key}: ${s.title} — ${s.descriptionBn}")
        }
        sb.appendLine()

        // 3. Obsidian Motion Graphics Scenes (22)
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

        // 8. Staging, Poses, Expressions, Layouts, Animations, Transitions, Themes
        sb.appendLine("=== STAGING, CAMERA, POSES, EXPRESSIONS & ANIMATIONS ===")
        sb.appendLine("Positions ([পজিশন:KEY]): " + ScenePositioning.entries.joinToString(", ") { "${it.key}(${it.label})" })
        sb.appendLine("Interaction Modes: " + InteractionMode.entries.joinToString(", ") { it.key })
        sb.appendLine("Cast Modes ([কাস্ট:KEY]): " + CastMode.entries.joinToString(", ") { "${it.name}(${it.label})" })
        sb.appendLine("Camera Framing ([ডিরেকশন:KEY]): " + CameraFraming.entries.joinToString(", ") { "${it.key}(${it.label})" })
        sb.appendLine("Lighting ([লাইটিং:KEY]): " + SceneLighting.entries.joinToString(", ") { "${it.key}(${it.label})" })
        sb.appendLine("Place Types: " + PlaceType.entries.joinToString(", ") { it.key })
        sb.appendLine("Character Poses ([কাজ:KEY] — ${stats.poses}): " + CharacterPose.entries.joinToString(", ") { "${it.key}(${it.label})" })
        sb.appendLine("Expressions ([ভাব:KEY] — ${stats.expressions}): " + CharacterExpression.entries.joinToString(", ") { "${it.name}(${it.label})" })
        sb.appendLine("3D Animations ([এনিমেশন:KEY] — ${stats.animations3D}): " + Animation3DStyle.entries.joinToString(", ") { "${it.name}(${it.label})" })
        sb.appendLine("Layouts ([লেআউট:KEY] — ${stats.layouts}): " + SlideLayoutType.entries.joinToString(", ") { it.name })
        sb.appendLine("Card Entrances: " + CardEntranceStyle.entries.joinToString(", ") { it.name })
        sb.appendLine("Transitions ([ট্রানজিশন:KEY] — ${stats.transitions}): " + TransitionStyle.entries.joinToString(", ") { it.name })
        sb.appendLine("Themes ([থিম:KEY] — ${stats.themes}): " + NewspaperTheme.entries.joinToString(", ") { "${it.name}(${it.label})" })
        sb.appendLine("Card Box Styles: " + CardBoxStyle.entries.joinToString(", ") { it.name })
        sb.appendLine("Human Motion Icons: " + HumanMotionIcon.entries.joinToString(", ") { it.name })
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

        // 12. Ready Copy-Paste Examples (Aurora 2027 + Obsidian 27 + Dramatic Story)
        sb.appendLine("=== EXAMPLE 1 — AURORA NEO 2027 BUSINESS CARD SCRIPT ===")
        sb.appendLine(Aurora2027MotionCatalog.SAMPLE_AURORA_SCRIPT.lines().take(5).joinToString("\n"))
        sb.appendLine()
        sb.appendLine("=== EXAMPLE 2 — OBSIDIAN 27 AI TOOLS SCRIPT ===")
        sb.appendLine(ObsidianMotionCatalog.SAMPLE_OBSIDIAN_SCRIPT.lines().take(5).joinToString("\n"))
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
            • ${s.totalRoles} ক্যারেক্টার রোল (${s.cashflowRoles} ক্যাশফ্লোসহ)
            • ${s.auroraScenes} Aurora Neo 2027 কার্ড সিন + ${s.obsidianScenes} Obsidian মোশন সিন
            • ${s.totalBrandLogos} সঠিক ব্র্যান্ড/টুল/পেমেন্ট/সোশ্যাল লোগো (ভুল লোগো বন্ধ)
            • ${s.worldScenes} ওয়ার্ল্ড সিন + ${s.sceneBackdrops} ব্যাকড্রপ + ${s.vehicles} যানবাহন
            • ${s.props} প্রপ + ${s.animals} প্রাণী/পাখি/পোকা + ${s.icons3D + s.universalVectorIcons + s.techIcons} 3D/ভেক্টর আইকন
            • ${s.sfxCues} SFX সাউন্ড + ${s.bgmMoods} BGM মুড + ${s.emojiCategories} ইমোজি ক্যাটাগরি (${s.totalEmojisInCatalog}+)
        """.trimIndent()
    }
}
