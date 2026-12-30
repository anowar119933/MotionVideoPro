package com.example.phpstudio

import androidx.compose.ui.graphics.Color
import org.json.JSONObject

/**
 * 5 Exact Studio Themes from motion_video.php.
 * Applied dynamically across preview canvas, cards, typography, progress bar, and exported MP4.
 */
enum class PhpStudioTheme(
    val key: String,
    val label: String,
    val labelBn: String,
    val bgTop: Int,
    val bgBottom: Int,
    val surface: Int,
    val cardBg: Int,
    val cardBgAlt: Int,
    val cardBorder: Int,
    val primary: Int,
    val secondary: Int,
    val accent: Int,
    val textPrimary: Int,
    val textSecondary: Int,
    val textMuted: Int,
    val progressStart: Int,
    val progressEnd: Int,
    val badgeBg: Int,
    val badgeText: Int,
    val glowColor: Int,
    val isDark: Boolean
) {
    GOLD_DARK(
        key = "gold_dark",
        label = "Gold Dark",
        labelBn = "গোল্ড ডার্ক",
        bgTop = 0xFF14110A.toInt(),
        bgBottom = 0xFF070604.toInt(),
        surface = 0xFF17130C.toInt(),
        cardBg = 0xE61B160E.toInt(),
        cardBgAlt = 0xE6261E11.toInt(),
        cardBorder = 0x88F5BE4B.toInt(),
        primary = 0xFFF5BE4B.toInt(),
        secondary = 0xFFD9941E.toInt(),
        accent = 0xFFFFE082.toInt(),
        textPrimary = 0xFFFFFBF0.toInt(),
        textSecondary = 0xFFD8CAA8.toInt(),
        textMuted = 0xFF9E8E6E.toInt(),
        progressStart = 0xFFF5BE4B.toInt(),
        progressEnd = 0xFFFFE082.toInt(),
        badgeBg = 0x33F5BE4B.toInt(),
        badgeText = 0xFFFFDF8A.toInt(),
        glowColor = 0x55F5BE4B.toInt(),
        isDark = true
    ),
    RED_BLACK(
        key = "red_black",
        label = "Red Black",
        labelBn = "রেড ব্ল্যাক",
        bgTop = 0xFF1A070A.toInt(),
        bgBottom = 0xFF070304.toInt(),
        surface = 0xFF18090C.toInt(),
        cardBg = 0xE81C0B0F.toInt(),
        cardBgAlt = 0xE82A0E15.toInt(),
        cardBorder = 0x88EF233C.toInt(),
        primary = 0xFFEF233C.toInt(),
        secondary = 0xFFFF5A5F.toInt(),
        accent = 0xFFFFB703.toInt(),
        textPrimary = 0xFFFFF5F6.toInt(),
        textSecondary = 0xFFE5BDC2.toInt(),
        textMuted = 0xFFA3787E.toInt(),
        progressStart = 0xFFEF233C.toInt(),
        progressEnd = 0xFFFF758F.toInt(),
        badgeBg = 0x33EF233C.toInt(),
        badgeText = 0xFFFF9BAA.toInt(),
        glowColor = 0x55EF233C.toInt(),
        isDark = true
    ),
    YELLOW_DARK(
        key = "yellow_dark",
        label = "Yellow Dark",
        labelBn = "ইয়েলো ডার্ক",
        bgTop = 0xFF14140A.toInt(),
        bgBottom = 0xFF080805.toInt(),
        surface = 0xFF17170C.toInt(),
        cardBg = 0xE81A1A0E.toInt(),
        cardBgAlt = 0xE8252512.toInt(),
        cardBorder = 0x88FACC15.toInt(),
        primary = 0xFFFACC15.toInt(),
        secondary = 0xFFEAB308.toInt(),
        accent = 0xFF38BDF8.toInt(),
        textPrimary = 0xFFFFFEF0.toInt(),
        textSecondary = 0xFFDAD7B2.toInt(),
        textMuted = 0xFF9C9872.toInt(),
        progressStart = 0xFFFACC15.toInt(),
        progressEnd = 0xFFFEF08A.toInt(),
        badgeBg = 0x33FACC15.toInt(),
        badgeText = 0xFFFEF08A.toInt(),
        glowColor = 0x55FACC15.toInt(),
        isDark = true
    ),
    LIGHT_CLEAN(
        key = "light_clean",
        label = "Light Clean",
        labelBn = "লাইট ক্লিন",
        bgTop = 0xFFF8FAFC.toInt(),
        bgBottom = 0xFFE6EDF5.toInt(),
        surface = 0xFFFFFFFF.toInt(),
        cardBg = 0xF5FFFFFF.toInt(),
        cardBgAlt = 0xF5F1F5F9.toInt(),
        cardBorder = 0x552563EB.toInt(),
        primary = 0xFF2563EB.toInt(),
        secondary = 0xFF0F172A.toInt(),
        accent = 0xFF0EA5E9.toInt(),
        textPrimary = 0xFF0F172A.toInt(),
        textSecondary = 0xFF334155.toInt(),
        textMuted = 0xFF64748B.toInt(),
        progressStart = 0xFF2563EB.toInt(),
        progressEnd = 0xFF06B6D4.toInt(),
        badgeBg = 0x1F2563EB.toInt(),
        badgeText = 0xFF1D4ED8.toInt(),
        glowColor = 0x332563EB.toInt(),
        isDark = false
    ),
    EMERALD_SAAS(
        key = "emerald_saas",
        label = "Emerald SaaS",
        labelBn = "এমেরাল্ড SaaS",
        bgTop = 0xFF06211A.toInt(),
        bgBottom = 0xFF020B09.toInt(),
        surface = 0xFF082920.toInt(),
        cardBg = 0xE60A2E24.toInt(),
        cardBgAlt = 0xE60D3B2E.toInt(),
        cardBorder = 0x8810B981.toInt(),
        primary = 0xFF10B981.toInt(),
        secondary = 0xFF34D399.toInt(),
        accent = 0xFFFACC15.toInt(),
        textPrimary = 0xFFECFDF5.toInt(),
        textSecondary = 0xFFA7F3D0.toInt(),
        textMuted = 0xFF6EE7B7.toInt(),
        progressStart = 0xFF10B981.toInt(),
        progressEnd = 0xFF34D399.toInt(),
        badgeBg = 0x3310B981.toInt(),
        badgeText = 0xFF6EE7B7.toInt(),
        glowColor = 0x5510B981.toInt(),
        isDark = true
    );

    val primaryColor: Color get() = Color(primary)
    val surfaceColor: Color get() = Color(surface)
    val bgTopColor: Color get() = Color(bgTop)
    val bgBottomColor: Color get() = Color(bgBottom)
    val textPrimaryColor: Color get() = Color(textPrimary)
    val textSecondaryColor: Color get() = Color(textSecondary)
    val borderColor: Color get() = Color(cardBorder)

    companion object {
        fun fromKey(raw: String?): PhpStudioTheme {
            val k = raw?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.key == k || it.name.equals(k, ignoreCase = true) } ?: GOLD_DARK
        }
    }
}

/**
 * All 18 STUDIO_BACKDROPS palettes matching motion_video.php.
 */
data class StudioBackdropPalette(
    val key: String,
    val label: String,
    val topColor: Int,
    val midColor: Int,
    val bottomColor: Int,
    val glowPrimary: Int,
    val glowSecondary: Int,
    val gridColor: Int,
    val isDark: Boolean = true,
    val showMosaic: Boolean = false
)

object StudioBackdrops {

    val STUDIO_BACKDROPS: Map<String, StudioBackdropPalette> = linkedMapOf(
        "studio_obsidian" to StudioBackdropPalette("studio_obsidian", "Obsidian Gold", 0xFF14110B.toInt(), 0xFF0C0A06.toInt(), 0xFF050403.toInt(), 0x44F5BE4B, 0x26D97706, 0x16F5BE4B),
        "studio_navy" to StudioBackdropPalette("studio_navy", "Midnight Navy", 0xFF0B1733.toInt(), 0xFF071024.toInt(), 0xFF030712.toInt(), 0x4438BDF8, 0x2B6366F1, 0x1638BDF8),
        "studio_emerald" to StudioBackdropPalette("studio_emerald", "Emerald Fintech", 0xFF062920.toInt(), 0xFF041A15.toInt(), 0xFF020B09.toInt(), 0x4410B981, 0x28FACC15, 0x1610B981),
        "studio_crimson" to StudioBackdropPalette("studio_crimson", "Crimson Alert", 0xFF2B0A10.toInt(), 0xFF180609.toInt(), 0xFF090204.toInt(), 0x48EF233C, 0x2CF97316, 0x18EF233C),
        "studio_cyber" to StudioBackdropPalette("studio_cyber", "Cyber Purple", 0xFF1D0D3B.toInt(), 0xFF100722.toInt(), 0xFF06030E.toInt(), 0x48A855F7, 0x3300E5FF, 0x1A00E5FF),
        "studio_amber" to StudioBackdropPalette("studio_amber", "Warm Amber", 0xFF2B1805.toInt(), 0xFF1A0E03.toInt(), 0xFF0B0601.toInt(), 0x4CF59E0B, 0x2BEAB308, 0x16FBBF24),
        "studio_teal" to StudioBackdropPalette("studio_teal", "Ocean Teal", 0xFF05242B.toInt(), 0xFF03171C.toInt(), 0xFF010A0D.toInt(), 0x4414B8A6, 0x2E38BDF8, 0x162DD4BF),
        "studio_indigo" to StudioBackdropPalette("studio_indigo", "Deep Indigo", 0xFF13143B.toInt(), 0xFF0B0B24.toInt(), 0xFF050512.toInt(), 0x486366F1, 0x2EA855F7, 0x16818CF8),
        "studio_slate" to StudioBackdropPalette("studio_slate", "Graphite Slate", 0xFF1E293B.toInt(), 0xFF111827.toInt(), 0xFF080C14.toInt(), 0x3894A3B8, 0x2A38BDF8, 0x18CBD5E1),
        "studio_rose" to StudioBackdropPalette("studio_rose", "bKash Rose", 0xFF2D0A1F.toInt(), 0xFF1B0613.toInt(), 0xFF0B0208.toInt(), 0x4CE2136E, 0x2CF472B6, 0x18E2136E),
        "studio_sunset" to StudioBackdropPalette("studio_sunset", "Sunset Blaze", 0xFF2C1018.toInt(), 0xFF1B0A14.toInt(), 0xFF0C050C.toInt(), 0x4CF97316, 0x30EC4899, 0x16FB923C),
        "studio_ai_mosaic" to StudioBackdropPalette("studio_ai_mosaic", "AI Universe", 0xFF0E1633.toInt(), 0xFF080D20.toInt(), 0xFF030510.toInt(), 0x4400E5FF, 0x368B5CF6, 0x1A6366F1, showMosaic = true),
        "studio_bangladesh" to StudioBackdropPalette("studio_bangladesh", "Bangladesh Green", 0xFF042D20.toInt(), 0xFF031D15.toInt(), 0xFF010D09.toInt(), 0x44006A4E, 0x40F42A41, 0x1610B981),
        "studio_finance" to StudioBackdropPalette("studio_finance", "Wealth Vault", 0xFF081F1A.toInt(), 0xFF051410.toInt(), 0xFF020907.toInt(), 0x48F5BE4B, 0x3310B981, 0x16F5BE4B),
        "studio_aurora" to StudioBackdropPalette("studio_aurora", "Aurora Glass", 0xFF0A1B33.toInt(), 0xFF061124.toInt(), 0xFF030712.toInt(), 0x4400F0B8, 0x338B5CF6, 0x1600E5FF),
        "studio_paper_light" to StudioBackdropPalette("studio_paper_light", "Clean Paper", 0xFFF8FAFC.toInt(), 0xFFEEF2F7.toInt(), 0xFFE2E8F0.toInt(), 0x262563EB, 0x1C0EA5E9, 0x160F172A, isDark = false),
        "studio_cream_editorial" to StudioBackdropPalette("studio_cream_editorial", "Editorial Cream", 0xFFFFFBEB.toInt(), 0xFFF7F0DC.toInt(), 0xFFEFE4C8.toInt(), 0x28D97706, 0x1CB45309, 0x1478350F, isDark = false),
        "studio_carbon" to StudioBackdropPalette("studio_carbon", "Carbon Tech", 0xFF12151C.toInt(), 0xFF0B0D12.toInt(), 0xFF050608.toInt(), 0x3C38BDF8, 0x28FACC15, 0x1864748B)
    )

    val LEGACY_SCENE_MAP: Map<String, String> = mapOf(
        "dark" to "studio_obsidian",
        "gold" to "studio_obsidian",
        "navy" to "studio_navy",
        "blue" to "studio_navy",
        "tech" to "studio_cyber",
        "ai" to "studio_ai_mosaic",
        "green" to "studio_emerald",
        "money" to "studio_finance",
        "cashflow" to "studio_emerald",
        "red" to "studio_crimson",
        "warning" to "studio_crimson",
        "alert" to "studio_crimson",
        "scam" to "studio_crimson",
        "yellow" to "studio_amber",
        "orange" to "studio_sunset",
        "bkash" to "studio_rose",
        "nagad" to "studio_sunset",
        "rocket" to "studio_cyber",
        "bangladesh" to "studio_bangladesh",
        "bd" to "studio_bangladesh",
        "light" to "studio_paper_light",
        "white" to "studio_paper_light",
        "clean" to "studio_paper_light",
        "cream" to "studio_cream_editorial",
        "editorial" to "studio_cream_editorial",
        "aurora" to "studio_aurora",
        "teal" to "studio_teal",
        "indigo" to "studio_indigo",
        "slate" to "studio_slate",
        "carbon" to "studio_carbon"
    )

    fun resolve(key: String?, theme: PhpStudioTheme): StudioBackdropPalette {
        val k = key?.trim()?.lowercase().orEmpty()
        STUDIO_BACKDROPS[k]?.let { return it }
        LEGACY_SCENE_MAP[k]?.let { mapped -> STUDIO_BACKDROPS[mapped]?.let { return it } }
        return when (theme) {
            PhpStudioTheme.GOLD_DARK -> STUDIO_BACKDROPS.getValue("studio_obsidian")
            PhpStudioTheme.RED_BLACK -> STUDIO_BACKDROPS.getValue("studio_crimson")
            PhpStudioTheme.YELLOW_DARK -> STUDIO_BACKDROPS.getValue("studio_amber")
            PhpStudioTheme.LIGHT_CLEAN -> STUDIO_BACKDROPS.getValue("studio_paper_light")
            PhpStudioTheme.EMERALD_SAAS -> STUDIO_BACKDROPS.getValue("studio_emerald")
        }
    }

    /**
     * Auto-detects the best studio backdrop palette key from slide title & subtitle.
     */
    fun detectBackdropKey(text: String, theme: PhpStudioTheme = PhpStudioTheme.GOLD_DARK): String {
        val t = text.lowercase()
        return when {
            listOf("chatgpt", "gemini", "claude", "midjourney", "copilot", "ai ", "এআই", "prompt", "প্রম্পট", "automation", "অটোমেশন").any { t.contains(it) } -> "studio_ai_mosaic"
            listOf("bkash", "বিকাশ", "send money", "cash out").any { t.contains(it) } -> "studio_rose"
            listOf("nagad", "নগদ", "offer", "discount", "অফার", "ডিসকাউন্ট", "sale").any { t.contains(it) } -> "studio_sunset"
            listOf("rocket", "রকেট", "cyber", "hack", "হ্যাক", "ডিজিটাল", "crypto", "bitcoin", "বিটকয়েন").any { t.contains(it) } -> "studio_cyber"
            listOf("warning", "scam", "fraud", "fake", "ভুল", "সাবধান", "প্রতারণা", "বিপদ", "নিষেধ", "ক্ষতি", "wrong", "never", "alert", "error").any { t.contains(it) } -> "studio_crimson"
            listOf("bangladesh", "বাংলাদেশ", "ঢাকা", "dhaka", "nid", "পাসপোর্ট", "passport", "govt", "সরকারি", "brta").any { t.contains(it) } -> "studio_bangladesh"
            listOf("টাকা", "তাকা", "taka", "৳", "income", "ইনকাম", "আয়", "আয়", "profit", "লাভ", "ডলার", "dollar", "$", "roi", "earn", "salary", "বেতন", "ব্যবসা", "wealth").any { t.contains(it) } -> "studio_finance"
            listOf("saas", "startup", "growth", "ফ্রিল্যান্স", "freelanc", "success", "সফল", "correct", "সঠিক", "verified", "approved").any { t.contains(it) } -> "studio_emerald"
            listOf("youtube", "facebook", "tiktok", "instagram", "google", "meta", "android", "iphone", "app", "অ্যাপ").any { t.contains(it) } -> "studio_navy"
            listOf("tutorial", "step", "ধাপ", "guide", "গাইড", "tip", "টিপস", "learn", "শিখুন").any { t.contains(it) } -> "studio_teal"
            theme == PhpStudioTheme.LIGHT_CLEAN -> "studio_paper_light"
            theme == PhpStudioTheme.RED_BLACK -> "studio_crimson"
            theme == PhpStudioTheme.YELLOW_DARK -> "studio_amber"
            theme == PhpStudioTheme.EMERALD_SAAS -> "studio_emerald"
            else -> "studio_obsidian"
        }
    }
}

/**
 * Safe typed custom card colors parsed from JSON (zero eval/dynamic execution).
 */
data class CustomCardColors(
    val bg: Int? = null,
    val bgAlt: Int? = null,
    val border: Int? = null,
    val accent: Int? = null,
    val titleColor: Int? = null,
    val subtitleColor: Int? = null
) {
    fun toJsonString(): String {
        val obj = JSONObject()
        bg?.let { obj.put("bg", String.format("#%08X", it)) }
        bgAlt?.let { obj.put("bgAlt", String.format("#%08X", it)) }
        border?.let { obj.put("border", String.format("#%08X", it)) }
        accent?.let { obj.put("accent", String.format("#%08X", it)) }
        titleColor?.let { obj.put("titleColor", String.format("#%08X", it)) }
        subtitleColor?.let { obj.put("subtitleColor", String.format("#%08X", it)) }
        return obj.toString()
    }

    companion object {
        fun parseHexColor(raw: String?): Int? {
            if (raw.isNullOrBlank()) return null
            val clean = raw.trim().removePrefix("#").removePrefix("0x").removePrefix("0X")
            return runCatching {
                when (clean.length) {
                    3 -> {
                        val r = clean[0].toString().repeat(2)
                        val g = clean[1].toString().repeat(2)
                        val b = clean[2].toString().repeat(2)
                        android.graphics.Color.parseColor("#$r$g$b")
                    }
                    6, 8 -> android.graphics.Color.parseColor("#$clean")
                    else -> null
                }
            }.getOrNull()
        }

        fun fromJson(obj: JSONObject?): CustomCardColors? {
            if (obj == null) return null
            val parsed = CustomCardColors(
                bg = parseHexColor(obj.optString("bg").ifBlank { obj.optString("background") }),
                bgAlt = parseHexColor(obj.optString("bgAlt").ifBlank { obj.optString("gradientEnd") }),
                border = parseHexColor(obj.optString("border").ifBlank { obj.optString("borderColor") }),
                accent = parseHexColor(obj.optString("accent").ifBlank { obj.optString("accentColor") }),
                titleColor = parseHexColor(obj.optString("titleColor").ifBlank { obj.optString("title") }),
                subtitleColor = parseHexColor(obj.optString("subtitleColor").ifBlank { obj.optString("subtitle") })
            )
            return if (parsed == CustomCardColors()) null else parsed
        }

        fun fromJsonString(raw: String?): CustomCardColors? {
            if (raw.isNullOrBlank()) return null
            return runCatching { fromJson(JSONObject(raw)) }.getOrNull()
        }
    }
}

/**
 * 13 Exact Synthesized Offline SFX keys from motion_video.php.
 */
enum class PhpStudioSfx(val key: String, val label: String, val durationSec: Float) {
    TITLE_IN("title_in", "Title In", 0.36f),
    CARD_IN("card_in", "Card In", 0.32f),
    BADGE_POP("badge_pop", "Badge Pop", 0.22f),
    CORRECT("correct", "Correct Ding", 0.55f),
    WRONG("wrong", "Wrong Buzzer", 0.48f),
    POP("pop", "Pop", 0.16f),
    UI_CLICK("ui_click", "UI Click", 0.10f),
    TRANSITION_SWOOSH("transition_swoosh", "Transition Swoosh", 0.42f),
    DRAW_SKETCH("draw_sketch", "Draw Sketch", 0.45f),
    ARROW_WHOOSH("arrow_whoosh", "Arrow Whoosh", 0.34f),
    SHIMMER("shimmer", "Shimmer", 0.60f),
    MOUSE_CLICK("mouse_click", "Mouse Click", 0.14f),
    TICK("tick", "Tick", 0.08f);

    companion object {
        fun fromKey(raw: String?): PhpStudioSfx? {
            if (raw.isNullOrBlank()) return null
            val norm = raw.trim().lowercase().replace('-', '_').replace(' ', '_')
            return entries.firstOrNull { it.key == norm || it.name.equals(norm, ignoreCase = true) }
                ?: when {
                    norm.contains("correct") || norm.contains("right") || norm.contains("success") -> CORRECT
                    norm.contains("wrong") || norm.contains("error") || norm.contains("buzz") -> WRONG
                    norm.contains("arrow") -> ARROW_WHOOSH
                    norm.contains("sketch") || norm.contains("draw") -> DRAW_SKETCH
                    norm.contains("shimmer") || norm.contains("sparkle") -> SHIMMER
                    norm.contains("mouse") -> MOUSE_CLICK
                    norm.contains("click") || norm.contains("tap") -> UI_CLICK
                    norm.contains("badge") -> BADGE_POP
                    norm.contains("card") -> CARD_IN
                    norm.contains("title") -> TITLE_IN
                    norm.contains("swoosh") || norm.contains("whoosh") || norm.contains("transition") -> TRANSITION_SWOOSH
                    norm.contains("tick") -> TICK
                    norm.contains("pop") -> POP
                    else -> null
                }
        }
    }
}

enum class VerdictKind { NONE, CORRECT, WRONG, WARNING, INFO, OFFER }

data class VerdictUiResult(
    val verdict: VerdictKind = VerdictKind.NONE,
    val badgeText: String = "",
    val badgeColor: Int = 0xFF10B981.toInt(),
    val showUiMockup: Boolean = false,
    val mockupType: String = "", // "button", "search", "toggle", "card", "checkout"
    val buttonLabel: String = ""
)

data class PhpStudioSlide(
    val startSec: Float,
    val endSec: Float,
    val title: String,
    val subtitle: String = "",
    val cardStyle: String = "spotlight", // "spotlight", "split", "vs", "checklist", "hero", "flow", "quote", "stat"
    val sfx: String = "transition_swoosh",
    val backdropKey: String = "",
    val customCardColors: CustomCardColors? = null,
    val customSvgIcon: String = "",
    val verdictHint: String = "",
    val uiHint: String = ""
)
