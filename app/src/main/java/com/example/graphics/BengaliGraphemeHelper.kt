package com.example.graphics

import java.text.BreakIterator
import java.util.Locale

/**
 * Pure Kotlin (JVM & Android safe) helper for:
 * 1. Bengali grapheme-cluster splitting (যুক্তাক্ষর ও কার-চিহ্ন কখনো ভাঙবে না)
 * 2. Multi-brand detection in BOTH Bengali & English spellings (with logo-exists flag)
 * 3. Strict search/typing command detection & verbatim query extraction
 * 4. 12 distinct premium subtitle card designs with no-repeat consecutive slide rotation
 */
enum class SubtitleCardDesign(
    val id: String,
    val labelBn: String,
    val bgStartHex: Int,
    val bgEndHex: Int,
    val borderHex: Int,
    val accentHex: Int,
    val textColorHex: Int,
    val iconOnRight: Boolean,
    val isLightBg: Boolean,
    val borderKind: CardBorderKind,
    val enterKind: CardEnterKind,
    val cornerFactor: Float,
    val useSerifFont: Boolean,
    val alignCenter: Boolean
) {
    ROYAL_SAPPHIRE(
        "royal_sapphire", "রয়্যাল স্যাফায়ার",
        0xFF0F2C6B.toInt(), 0xFF1D4ED8.toInt(), 0xFF38BDF8.toInt(), 0xFF7DD3FC.toInt(),
        0xFFF8FAFC.toInt(), iconOnRight = false, isLightBg = false,
        CardBorderKind.LEFT_BAR_GLOW, CardEnterKind.SLIDE_LEFT, 0.24f, false, false
    ),
    EMERALD_LUXE(
        "emerald_luxe", "এমেরাল্ড লাক্স",
        0xFF064E3B.toInt(), 0xFF047857.toInt(), 0xFF34D399.toInt(), 0xFFA7F3D0.toInt(),
        0xFFECFDF5.toInt(), iconOnRight = true, isLightBg = false,
        CardBorderKind.DOUBLE_FRAME, CardEnterKind.SLIDE_RIGHT, 0.22f, false, false
    ),
    IMPERIAL_GOLD_INK(
        "imperial_gold", "ইম্পেরিয়াল গোল্ড",
        0xFF1C1917.toInt(), 0xFF292524.toInt(), 0xFFF59E0B.toInt(), 0xFFFDE047.toInt(),
        0xFFFFFBEB.toInt(), iconOnRight = false, isLightBg = false,
        CardBorderKind.TOP_RIBBON, CardEnterKind.DROP_BOUNCE, 0.16f, true, false
    ),
    CRIMSON_NEWS(
        "crimson_news", "ক্রিমসন নিউজ",
        0xFF7F1D1D.toInt(), 0xFFBE123C.toInt(), 0xFFFDA4AF.toInt(), 0xFFFFE4E6.toInt(),
        0xFFFFFFFF.toInt(), iconOnRight = false, isLightBg = false,
        CardBorderKind.SOLID_ACCENT_STRIP, CardEnterKind.SCALE_POP, 0.12f, false, false
    ),
    FROSTED_PEARL(
        "frosted_pearl", "ফ্রস্টেড পার্ল",
        0xFFFFFFFF.toInt(), 0xFFE2E8F0.toInt(), 0xFF0EA5E9.toInt(), 0xFF0284C7.toInt(),
        0xFF0F172A.toInt(), iconOnRight = true, isLightBg = true,
        CardBorderKind.GLASS_HIGHLIGHT, CardEnterKind.RISE_SPRING, 0.28f, false, false
    ),
    VIOLET_NEBULA(
        "violet_nebula", "ভায়োলেট নেবুলা",
        0xFF3B0764.toInt(), 0xFF6D28D9.toInt(), 0xFFC084FC.toInt(), 0xFFF0ABFC.toInt(),
        0xFFFAF5FF.toInt(), iconOnRight = false, isLightBg = false,
        CardBorderKind.NEON_GLOW, CardEnterKind.FLIP_TILT, 0.26f, false, true
    ),
    WARM_PAPER_EDITION(
        "warm_paper", "সংবাদপত্র এডিশন",
        0xFFFEF9E7.toInt(), 0xFFFDE68A.toInt(), 0xFFB45309.toInt(), 0xFFD97706.toInt(),
        0xFF1C1917.toInt(), iconOnRight = false, isLightBg = true,
        CardBorderKind.EDITORIAL_DASHED, CardEnterKind.CURTAIN_WIPE, 0.10f, true, false
    ),
    OCEAN_TEAL_GLASS(
        "ocean_teal", "ওশান টিল",
        0xFF134E4A.toInt(), 0xFF0E7490.toInt(), 0xFF22D3EE.toInt(), 0xFF67E8F9.toInt(),
        0xFFECFEFF.toInt(), iconOnRight = true, isLightBg = false,
        CardBorderKind.CORNER_BRACKETS, CardEnterKind.SHIMMER_SWEEP, 0.20f, false, false
    ),
    SUNSET_CORAL(
        "sunset_coral", "সানসেট কোরাল",
        0xFF9A3412.toInt(), 0xFFEA580C.toInt(), 0xFFFDBA74.toInt(), 0xFFFEF08A.toInt(),
        0xFFFFF7ED.toInt(), iconOnRight = false, isLightBg = false,
        CardBorderKind.BOTTOM_BAR_GLOW, CardEnterKind.STAMP_SETTLE, 0.24f, false, false
    ),
    OBSIDIAN_CYBER(
        "obsidian_cyber", "অবসিডিয়ান সাইবার",
        0xFF020617.toInt(), 0xFF0F172A.toInt(), 0xFF00E5FF.toInt(), 0xFF22D3EE.toInt(),
        0xFFF1F5F9.toInt(), iconOnRight = true, isLightBg = false,
        CardBorderKind.BRACKET_CYBER, CardEnterKind.ELASTIC_ZOOM, 0.16f, false, false
    ),
    MINT_EDITORIAL(
        "mint_editorial", "মিন্ট এডিটোরিয়াল",
        0xFFECFDF5.toInt(), 0xFFD1FAE5.toInt(), 0xFF059669.toInt(), 0xFF047857.toInt(),
        0xFF064E3B.toInt(), iconOnRight = false, isLightBg = true,
        CardBorderKind.PILL_BORDER, CardEnterKind.FADE_GLIDE, 0.34f, false, false
    ),
    INDIGO_MAGAZINE(
        "indigo_magazine", "ইন্ডিগো ম্যাগাজিন",
        0xFF1E1B4B.toInt(), 0xFF3730A3.toInt(), 0xFF818CF8.toInt(), 0xFFFACC15.toInt(),
        0xFFEEF2FF.toInt(), iconOnRight = true, isLightBg = false,
        CardBorderKind.DIAGONAL_STRIP, CardEnterKind.SLIDE_UP_BOUNCE, 0.20f, true, true
    )
}

enum class CardBorderKind {
    LEFT_BAR_GLOW,
    DOUBLE_FRAME,
    TOP_RIBBON,
    SOLID_ACCENT_STRIP,
    GLASS_HIGHLIGHT,
    NEON_GLOW,
    EDITORIAL_DASHED,
    CORNER_BRACKETS,
    BOTTOM_BAR_GLOW,
    BRACKET_CYBER,
    PILL_BORDER,
    DIAGONAL_STRIP
}

enum class CardEnterKind {
    SLIDE_LEFT,
    SLIDE_RIGHT,
    DROP_BOUNCE,
    SCALE_POP,
    RISE_SPRING,
    FLIP_TILT,
    CURTAIN_WIPE,
    SHIMMER_SWEEP,
    STAMP_SETTLE,
    ELASTIC_ZOOM,
    FADE_GLIDE,
    SLIDE_UP_BOUNCE
}

data class DetectedBrandMatch(
    val key: String,
    val displayName: String,
    val kind: ResolvedIconKind?,
    val hasLogo: Boolean,
    val matchStart: Int,
    val brandColorHex: Int
)

data class SearchTypingIntent(
    val platformKey: String,
    val platformLabel: String,
    val query: String,
    val hasPlatformLogo: Boolean,
    val platformKind: ResolvedIconKind?,
    val brandColorHex: Int
)

object BengaliGraphemeHelper {

    private val BENGALI_LOCALE = Locale("bn", "BD")

    private fun isBnJoinerOrMark(ch: Char): Boolean {
        val code = ch.code
        return code == 0x09CD || // Virama / Hasanta (্)
            code == 0x09BC ||    // Nukta (়)
            code == 0x200C ||    // ZWNJ
            code == 0x200D ||    // ZWJ
            code in 0x0981..0x0983 || // Chandrabindu, Anusvara, Visarga
            code in 0x09BE..0x09CC || // Dependent vowel signs (া ি ী ু ূ ৃ ে ৈ ো ৌ)
            code == 0x09D7 ||         // AU length mark
            code in 0x09E2..0x09E3    // Vocalic L/LL vowel signs
    }

    /**
     * Splits text into intact Unicode/Bengali grapheme clusters using BreakIterator
     * plus explicit Bengali conjunct merging so যুক্তাক্ষর (e.g., ক্ত, ব্য, ঞ্চ, স্ক, ক্ষ, স্ক্র)
     * and কার-চিহ্ন (ি, ী, ে, ৈ, ো, ৌ, ু, ূ, ৃ) never break mid-character on any ICU/JVM version.
     */
    fun splitGraphemes(text: String): List<String> {
        if (text.isEmpty()) return emptyList()
        val offsets = graphemeEndOffsets(text)
        val result = ArrayList<String>(offsets.size)
        var start = 0
        for (end in offsets) {
            result.add(text.substring(start, end))
            start = end
        }
        return result
    }

    /**
     * Returns the character end-offset list for every intact grapheme cluster in `text`.
     * Example: offsets[k] is the safe UTF-16 end index after revealing `k + 1` clusters.
     */
    fun graphemeEndOffsets(text: String): IntArray {
        if (text.isEmpty()) return IntArray(0)
        val rawEnds = ArrayList<Int>(text.length)
        val iterator = BreakIterator.getCharacterInstance(BENGALI_LOCALE)
        iterator.setText(text)
        var end = iterator.next()
        while (end != BreakIterator.DONE) {
            rawEnds.add(end)
            end = iterator.next()
        }
        if (rawEnds.isEmpty()) return intArrayOf(text.length)

        val merged = ArrayList<Int>(rawEnds.size)
        var i = 0
        while (i < rawEnds.size) {
            var curEnd = rawEnds[i]
            while (i + 1 < rawEnds.size) {
                val prevLast = text[curEnd - 1]
                val nextFirst = text[curEnd]
                val endsWithConjunctJoiner = prevLast == '\u09CD' || prevLast == '\u200D' || prevLast == '\u200C'
                val nextStartsWithMark = isBnJoinerOrMark(nextFirst)
                if (endsWithConjunctJoiner || nextStartsWithMark) {
                    i++
                    curEnd = rawEnds[i]
                } else {
                    break
                }
            }
            merged.add(curEnd)
            i++
        }
        return merged.toIntArray()
    }

    fun takeGraphemes(text: String, count: Int): String {
        if (count <= 0 || text.isEmpty()) return ""
        val offsets = graphemeEndOffsets(text)
        if (offsets.isEmpty()) return ""
        val safeIdx = (count - 1).coerceAtMost(offsets.lastIndex)
        return text.substring(0, offsets[safeIdx])
    }

    fun prefixForProgress(text: String, progress: Float): String {
        if (text.isEmpty()) return ""
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f) return ""
        if (p >= 1f) return text
        val offsets = graphemeEndOffsets(text)
        if (offsets.isEmpty()) return ""
        val count = (offsets.size * p).toInt().coerceIn(0, offsets.size)
        return if (count == 0) "" else text.substring(0, offsets[count - 1])
    }

    data class TypingFrame(
        val typedText: String,
        val typeProgress: Float,
        val showCursor: Boolean,
        val isComplete: Boolean
    )

    /**
     * Single shared deterministic typing engine used by BOTH the search bar AND all
     * subtitle cards / slide boxes. Synced strictly to slide progress (0..1) and `t`
     * so Pause, Seek, and MP4 export always render the exact same text & cursor state.
     * Finishes typing before the slide ends (default endFrac = 0.72f) so full text holds cleanly.
     */
    fun computeTypingFrame(
        fullText: String,
        slideProgress: Float,
        t: Float,
        startFrac: Float = 0.08f,
        endFrac: Float = 0.72f
    ): TypingFrame {
        if (fullText.isEmpty()) {
            return TypingFrame("", 1f, showCursor = false, isComplete = true)
        }
        val span = (endFrac - startFrac).coerceAtLeast(0.05f)
        val typeProgress = ((slideProgress - startFrac) / span).coerceIn(0f, 1f)
        val typedText = prefixForProgress(fullText, typeProgress)
        val isComplete = typeProgress >= 0.999f
        val blinkOn = ((t * 4.5f).toInt() % 2 == 0)
        // Blink cursor while typing and stay hidden once the full sentence is settled
        val showCursor = !isComplete && blinkOn
        return TypingFrame(
            typedText = typedText,
            typeProgress = typeProgress,
            showCursor = showCursor,
            isComplete = isComplete
        )
    }

    /**
     * Picks one of the 12 premium subtitle card designs deterministically.
     * Guarantees two consecutive slides NEVER share the same design!
     */
    fun resolveCardDesign(slideIndex: Int, previousDesignOrdinal: Int? = null): SubtitleCardDesign {
        val designs = SubtitleCardDesign.entries
        val n = designs.size
        // Stride of 5 is coprime with 12, giving rich visual variety across every slide sequence
        var ordinal = ((slideIndex.coerceAtLeast(0) * 5) % n)
        if (previousDesignOrdinal != null && ordinal == previousDesignOrdinal) {
            ordinal = (ordinal + 1) % n
        }
        return designs[ordinal]
    }

    private data class BrandSpec(
        val key: String,
        val displayName: String,
        val kind: ResolvedIconKind?,
        val hasLogo: Boolean,
        val colorHex: Int,
        val aliases: List<String>
    )

    // Complete bilingual (Bengali + English) brand registry mapping strictly to EXISTING app logos
    // when hasLogo == true, and clean name-badge fallbacks when hasLogo == false (no wrong logos!).
    private val BRAND_REGISTRY: List<BrandSpec> = listOf(
        // Social platforms (drawn via SocialBrandIcons)
        BrandSpec("facebook", "Facebook", ResolvedIconKind.SOCIAL_PLATFORM, true, 0xFF1877F2.toInt(),
            listOf("ফেসবুক", "ফেইসবুক", "ফেসবুকে", "ফেইসবুকে", "ফেজবুক", "পেজবুক", "facebook", "facebook.com", "fb.com")),
        BrandSpec("youtube", "YouTube", ResolvedIconKind.SOCIAL_PLATFORM, true, 0xFFFF0000.toInt(),
            listOf("ইউটিউব", "ইউটিউবে", "ইউটিউভ", "ইউটুব", "youtube", "youtube.com", "youtu.be")),
        BrandSpec("tiktok", "TikTok", ResolvedIconKind.SOCIAL_PLATFORM, true, 0xFFFE2C55.toInt(),
            listOf("টিকটক", "টিকটকে", "টিক টক", "টিক টকে", "tiktok", "tik tok", "tiktok.com")),
        BrandSpec("instagram", "Instagram", ResolvedIconKind.SOCIAL_PLATFORM, true, 0xFFE1306C.toInt(),
            listOf("ইনস্টাগ্রাম", "ইন্সটাগ্রাম", "ইনস্টাগ্রামে", "ইন্সটাগ্রামে", "ইনষ্টাগ্রাম", "instagram", "instagram.com")),
        BrandSpec("whatsapp", "WhatsApp", ResolvedIconKind.SOCIAL_PLATFORM, true, 0xFF25D366.toInt(),
            listOf("হোয়াটসঅ্যাপ", "হোয়াটসঅ্যাপ", "ওয়াটসঅ্যাপ", "হোয়াটসঅ্যাপে", "হোয়াটসঅ্যাপে", "হোয়াটসআপ", "whatsapp", "wa.me")),
        BrandSpec("messenger", "Messenger", ResolvedIconKind.SOCIAL_PLATFORM, true, 0xFF00B2FF.toInt(),
            listOf("মেসেঞ্জার", "মেসেঞ্জারে", "ম্যাসেঞ্জার", "ম্যাসেঞ্জারে", "messenger")),
        BrandSpec("telegram", "Telegram", ResolvedIconKind.SOCIAL_PLATFORM, true, 0xFF26A5E4.toInt(),
            listOf("টেলিগ্রাম", "টেলিগ্রামে", "telegram", "t.me")),
        BrandSpec("imo", "IMO", ResolvedIconKind.SOCIAL_PLATFORM, true, 0xFF00AEEF.toInt(),
            listOf("ইমো", "ইমোতে", "imo")),
        BrandSpec("x_twitter", "X (Twitter)", ResolvedIconKind.SOCIAL_PLATFORM, true, 0xFF0F172A.toInt(),
            listOf("টুইটার", "টুইটারে", "twitter", "x.com")),
        BrandSpec("linkedin", "LinkedIn", ResolvedIconKind.SOCIAL_PLATFORM, true, 0xFF0A66C2.toInt(),
            listOf("লিংকডইন", "লিঙ্কডইন", "লিংকডইনে", "লিঙ্কডইনে", "linkedin")),
        BrandSpec("google_maps", "Google Maps", ResolvedIconKind.EXTRA_BRAND, true, 0xFFEA4335.toInt(),
            listOf("গুগল ম্যাপ", "গুগল ম্যাপে", "গুগল ম্যাপস", "গুগোল ম্যাপ", "google maps", "google map", "gmaps")),
        BrandSpec("gmail", "Gmail", ResolvedIconKind.EXTRA_BRAND, true, 0xFFEA4335.toInt(),
            listOf("জিমেইল", "জিমেইলে", "জি মেইল", "জি-মেইল", "গুগল মেইল", "gmail", "gmail.com")),
        BrandSpec("google", "Google", ResolvedIconKind.SOCIAL_PLATFORM, true, 0xFF4285F4.toInt(),
            listOf("গুগল", "গুগলে", "গুগোল", "গুগোলে", "গুগুল", "গুগুলে", "ক্রোম", "ক্রোমে", "google", "google.com", "chrome")),

        // Tech / AI / Design / Marketplace brands (drawn via ExactLogoResolver EXTRA_BRAND & OBSIDIAN_TOOL)
        BrandSpec("chatgpt", "ChatGPT", ResolvedIconKind.EXTRA_BRAND, true, 0xFF10A37F.toInt(),
            listOf("চ্যাটজিপিটি", "চ্যাট জিপিটি", "চ্যাটজিপিটিতে", "চেটজিপিটি", "ওপেনএআই", "chatgpt", "chat gpt", "chatgpt.com", "openai")),
        BrandSpec("gemini", "Gemini", ResolvedIconKind.EXTRA_BRAND, true, 0xFF6366F1.toInt(),
            listOf("জেমিনাই", "জেমিনি", "জেমিনী", "জেমিনিতে", "জেমিনাইতে", "google gemini", "gemini")),
        BrandSpec("claude", "Claude", ResolvedIconKind.EXTRA_BRAND, true, 0xFFD97757.toInt(),
            listOf("ক্লড এআই", "ক্লড", "ক্লোড", "অ্যানথ্রপিক", "claude", "claude.ai", "anthropic")),
        BrandSpec("playstore", "Play Store", ResolvedIconKind.EXTRA_BRAND, true, 0xFF00C896.toInt(),
            listOf("প্লে স্টোর", "প্লেস্টোর", "প্লে স্টোরে", "অ্যাপ স্টোর", "এপ স্টোর", "play store", "playstore", "google play", "app store")),
        BrandSpec("capcut", "CapCut", ResolvedIconKind.EXTRA_BRAND, true, 0xFF111827.toInt(),
            listOf("ক্যাপকাট", "ক্যাপ কাট", "ক্যাপকাটে", "কেপকাট", "capcut", "cap cut")),
        BrandSpec("canva", "Canva", ResolvedIconKind.OBSIDIAN_TOOL, true, 0xFF00C4CC.toInt(),
            listOf("ক্যানভা", "কানভা", "ক্যানবা", "ক্যানভায়", "ক্যানভায়", "ক্যানভাতে", "canva", "canva.com")),
        BrandSpec("daraz", "Daraz", ResolvedIconKind.EXTRA_BRAND, true, 0xFFF85606.toInt(),
            listOf("দারাজ", "দারাজে", "daraz", "daraz.com.bd")),
        BrandSpec("fiverr", "Fiverr", ResolvedIconKind.EXTRA_BRAND, true, 0xFF1DBF73.toInt(),
            listOf("ফাইভার", "ফাইভারে", "ফাইবার", "fiverr", "fiverr.com")),
        BrandSpec("upwork", "Upwork", ResolvedIconKind.EXTRA_BRAND, true, 0xFF14A800.toInt(),
            listOf("আপওয়ার্ক", "আপওয়ার্ক", "আপওয়ার্কে", "আপওয়ার্কে", "upwork", "upwork.com")),
        BrandSpec("amazon", "Amazon", ResolvedIconKind.EXTRA_BRAND, true, 0xFFFF9900.toInt(),
            listOf("অ্যামাজন", "আমাজন", "এ্যামাজন", "অ্যামাজনে", "amazon", "amazon.com")),
        BrandSpec("shopify", "Shopify", ResolvedIconKind.EXTRA_BRAND, true, 0xFF95BF47.toInt(),
            listOf("শপিফাই", "সপিফাই", "শপিফাইতে", "shopify")),
        BrandSpec("wordpress", "WordPress", ResolvedIconKind.EXTRA_BRAND, true, 0xFF21759B.toInt(),
            listOf("ওয়ার্ডপ্রেস", "ওয়ার্ডপ্রেস", "ওয়ার্ডপ্রেসে", "wordpress")),
        BrandSpec("github", "GitHub", ResolvedIconKind.EXTRA_BRAND, true, 0xFF181717.toInt(),
            listOf("গিটহাব", "গিট হাব", "গিটহাবে", "github", "github.com")),
        BrandSpec("figma", "Figma", ResolvedIconKind.EXTRA_BRAND, true, 0xFFA259FF.toInt(),
            listOf("ফিগমা", "ফিগমায়", "ফিগমায়", "figma")),
        BrandSpec("notion", "Notion", ResolvedIconKind.EXTRA_BRAND, true, 0xFF111827.toInt(),
            listOf("নোশন", "নোশনে", "notion")),
        BrandSpec("lipighor", "লিপিঘর", ResolvedIconKind.OBSIDIAN_TOOL, true, 0xFF0EA5E9.toInt(),
            listOf("লিপিঘর", "লিপি ঘর", "লিপিঘরে", "lipighor")),
        BrandSpec("midjourney", "Midjourney", ResolvedIconKind.EXTRA_BRAND, true, 0xFF4338CA.toInt(),
            listOf("মিডজার্নি", "মিড জার্নি", "midjourney")),
        BrandSpec("excel", "Excel", ResolvedIconKind.EXTRA_BRAND, true, 0xFF1D6F42.toInt(),
            listOf("এক্সেল", "এক্সেলে", "গুগল শিট", "excel", "ms excel", "google sheets")),
        BrandSpec("perplexity", "Perplexity", ResolvedIconKind.OBSIDIAN_TOOL, true, 0xFF20808D.toInt(),
            listOf("পারপ্লেক্সিটি", "perplexity")),
        BrandSpec("elevenlabs", "ElevenLabs", ResolvedIconKind.OBSIDIAN_TOOL, true, 0xFF0F172A.toInt(),
            listOf("ইলেভেনল্যাবস", "ইলেভেন ল্যাবস", "elevenlabs")),
        BrandSpec("ilovepdf", "iLovePDF", ResolvedIconKind.OBSIDIAN_TOOL, true, 0xFFE5322D.toInt(),
            listOf("আইলাভপিডিএফ", "আই লাভ পিডিএফ", "ilovepdf")),
        BrandSpec("photopea", "Photopea", ResolvedIconKind.OBSIDIAN_TOOL, true, 0xFF18A497.toInt(),
            listOf("ফটোপিয়া", "ফটোপিয়া", "photopea")),

        // Bangladeshi MFS / Payment brands (drawn via BangladeshiPaymentBadges)
        BrandSpec("bkash", "bKash", ResolvedIconKind.PAYMENT_BRAND, true, 0xFFE2136E.toInt(),
            listOf("বিকাশ", "বিকাশে", "bkash", "b-kash")),
        BrandSpec("nagad", "Nagad", ResolvedIconKind.PAYMENT_BRAND, true, 0xFFF6921E.toInt(),
            listOf("নগদ", "নগদে", "nagad")),
        BrandSpec("rocket", "Rocket", ResolvedIconKind.PAYMENT_BRAND, true, 0xFF8C3494.toInt(),
            listOf("রকেট", "রকেটে", "rocket")),
        BrandSpec("upay", "Upay", ResolvedIconKind.PAYMENT_BRAND, true, 0xFF0055A5.toInt(),
            listOf("উপায়", "উপায়", "উপায়ে", "উপায়ে", "upay")),
        BrandSpec("paypal", "PayPal", ResolvedIconKind.PAYMENT_BRAND, true, 0xFF003087.toInt(),
            listOf("পেপাল", "পেপালে", "paypal")),
        BrandSpec("binance", "Binance", ResolvedIconKind.PAYMENT_BRAND, true, 0xFFF3BA2F.toInt(),
            listOf("বাইনান্স", "বাইনান্সে", "binance")),
        BrandSpec("visa", "VISA", ResolvedIconKind.PAYMENT_BRAND, true, 0xFF1A1F71.toInt(),
            listOf("ভিসা কার্ড", "ভিসা", "visa")),
        BrandSpec("mastercard", "Mastercard", ResolvedIconKind.PAYMENT_BRAND, true, 0xFFEB001B.toInt(),
            listOf("মাস্টারকার্ড", "mastercard")),

        // Known apps/sites with NO dedicated vector logo in the app -> clean NAME BADGE (never wrong logo!)
        BrandSpec("pathao", "Pathao", null, false, 0xFFEF4444.toInt(),
            listOf("পাঠাও", "pathao")),
        BrandSpec("chaldal", "Chaldal", null, false, 0xFFF59E0B.toInt(),
            listOf("চালডাল", "চালডালে", "chaldal")),
        BrandSpec("foodpanda", "Foodpanda", null, false, 0xFFD70F64.toInt(),
            listOf("ফুডপান্ডা", "ফুডপান্ডায়", "foodpanda")),
        BrandSpec("bikroy", "Bikroy", null, false, 0xFF149777.toInt(),
            listOf("বিক্রয় ডটকম", "বিক্রয় ডটকম", "বিক্রয়.কম", "বিক্রয়.কম", "bikroy.com", "bikroy")),
        BrandSpec("rokomari", "Rokomari", null, false, 0xFF0EA5E9.toInt(),
            listOf("রকমারি", "রকমারিতে", "rokomari")),
        BrandSpec("netflix", "Netflix", null, false, 0xFFE50914.toInt(),
            listOf("নেটফ্লিক্স", "নেটফ্লিক্সে", "netflix")),
        BrandSpec("spotify", "Spotify", null, false, 0xFF1DB954.toInt(),
            listOf("স্পটিফাই", "সপটিফাই", "spotify")),
        BrandSpec("discord", "Discord", null, false, 0xFF5865F2.toInt(),
            listOf("ডিসকর্ড", "ডিসকর্ডে", "discord")),
        BrandSpec("snapchat", "Snapchat", null, false, 0xFFFACC15.toInt(),
            listOf("স্ন্যাপচ্যাট", "snapchat")),
        BrandSpec("pinterest", "Pinterest", null, false, 0xFFE60023.toInt(),
            listOf("পিন্টারেস্ট", "pinterest")),
        BrandSpec("reddit", "Reddit", null, false, 0xFFFF4500.toInt(),
            listOf("রেডিট", "রেডিটে", "reddit")),
        BrandSpec("zoom", "Zoom", null, false, 0xFF2D8CFF.toInt(),
            listOf("জুম অ্যাপ", "জুম মিটিং", "zoom app", "zoom meeting")),
        BrandSpec("toffee", "Toffee", null, false, 0xFFEC4899.toInt(),
            listOf("টফি অ্যাপ", "টফিতে", "toffee")),
        BrandSpec("uber", "Uber", null, false, 0xFF0F172A.toInt(),
            listOf("উবার", "উবারে", "uber"))
    )

    private val DOMAIN_REGEX = Regex(
        """\b([a-z0-9][a-z0-9\-]{1,28}\.(?:com\.bd|com|org|net|ai|io|app|dev|edu|gov\.bd|bd))\b""",
        RegexOption.IGNORE_CASE
    )

    private fun normalizeForMatch(raw: String): String = raw.lowercase()
        .replace("\u200C", "").replace("\u200D", "")
        .replace("য়", "য়").replace("ড়", "ড়").replace("ঢ়", "ঢ়")

    /**
     * Finds ALL brands/apps/websites mentioned in `text`, ordered by their position
     * in the sentence, deduplicated, preferring longer aliases (e.g., Google Maps over Google).
     * Never returns unrelated brands!
     */
    fun detectAllBrands(text: String, maxCount: Int = 6): List<DetectedBrandMatch> {
        if (text.isBlank()) return emptyList()
        val norm = normalizeForMatch(text)
        data class RawHit(val spec: BrandSpec, val start: Int, val end: Int)

        val hits = ArrayList<RawHit>()
        for (spec in BRAND_REGISTRY) {
            for (aliasRaw in spec.aliases) {
                val alias = normalizeForMatch(aliasRaw.trim())
                if (alias.isEmpty()) continue
                // Guard against Bengali "নগদ টাকা / নগদে কেনা" matching Nagad MFS falsely
                if (spec.key == "nagad" && (alias == "নগদ" || alias == "নগদে")) {
                    if (norm.contains("নগদ টাকা") || norm.contains("নগদ ক্যাশ") || norm.contains("নগদ অর্থ") || norm.contains("নগদে কিন")) {
                        continue
                    }
                }
                val isAscii = alias.all { it.code < 128 }
                var searchFrom = 0
                while (searchFrom < norm.length) {
                    val idx = norm.indexOf(alias, searchFrom)
                    if (idx < 0) break
                    val end = idx + alias.length
                    val ok = if (isAscii) {
                        val beforeOk = idx == 0 || !norm[idx - 1].isLetterOrDigit()
                        val afterOk = end >= norm.length || !norm[end].isLetterOrDigit()
                        beforeOk && afterOk
                    } else {
                        val beforeOk = idx == 0 || isBnBoundary(norm[idx - 1])
                        val afterOk = end >= norm.length || isBnBoundary(norm[end]) || isValidBnSuffix(norm, end)
                        beforeOk && afterOk
                    }
                    if (ok) {
                        hits.add(RawHit(spec, idx, end))
                        break
                    }
                    searchFrom = idx + 1
                }
            }
        }

        // Longest span wins for overlapping matches (e.g., "google maps" beats "google")
        val sortedByLen = hits.sortedWith(compareByDescending<RawHit> { it.end - it.start }.thenBy { it.start })
        val accepted = mutableListOf<RawHit>()
        for (h in sortedByLen) {
            val overlaps = accepted.any { h.start < it.end && h.end > it.start }
            val duplicateKey = accepted.any { it.spec.key == h.spec.key }
            if (!overlaps && !duplicateKey) {
                accepted.add(h)
            }
        }

        val result = accepted.sortedBy { it.start }.map { h ->
            DetectedBrandMatch(
                key = h.spec.key,
                displayName = h.spec.displayName,
                kind = h.spec.kind,
                hasLogo = h.spec.hasLogo,
                matchStart = h.start,
                brandColorHex = h.spec.colorHex
            )
        }.toMutableList()

        // Also detect unknown explicit domain names (e.g. myshop.com) as clean NAME BADGE (no wrong logo!)
        DOMAIN_REGEX.findAll(norm).forEach { m ->
            val domain = m.groupValues[1].lowercase()
            val alreadyMatched = result.any {
                domain.startsWith(it.key) || m.range.first <= it.matchStart + 4 && m.range.last >= it.matchStart
            }
            if (!alreadyMatched && result.size < maxCount) {
                result.add(
                    DetectedBrandMatch(
                        key = "domain_$domain",
                        displayName = domain,
                        kind = null,
                        hasLogo = false,
                        matchStart = m.range.first,
                        brandColorHex = 0xFF334155.toInt()
                    )
                )
            }
        }

        return result.sortedBy { it.matchStart }.take(maxCount)
    }

    private fun isBnBoundary(ch: Char): Boolean =
        ch.isWhitespace() || ch in charArrayOf(',', '.', '।', '!', '?', '？', ':', ';', '-', '—', '–', '(', ')', '"', '\'', '/', '“', '”', '‘', '’')

    private fun isValidBnSuffix(norm: String, end: Int): Boolean {
        val rest = norm.substring(end)
        val suffixes = listOf("তে", "ে", "য়", "র", "এর", "কে", "ও", "ই", "টা", "টি")
        return suffixes.any { suf ->
            rest.startsWith(suf) && (suf.length >= rest.length || isBnBoundary(rest[suf.length]))
        }
    }

    // Strict search/type instruction regex — ONLY matches when the script tells the user to search/type!
    private val SEARCH_TRIGGER_REGEX = Regex(
        """(?:সার্চ\s*করুন|সার্চ\s*করো|সার্চ\s*দাও|সার্চ\s*করে|সার্চ\s*দিন|সার্চ\s*বক্সে\s*লিখুন|লিখে\s*সার্চ\s*করুন|লিখে\s*সার্চ\s*দিন|লিখে\s*খুঁজুন|গিয়ে\s*লিখুন|গিয়ে\s*লিখুন|গিয়ে\s*লিখো|গিয়ে\s*লিখো|গিয়ে\s*সার্চ\s*করুন|গিয়ে\s*সার্চ\s*করুন|টাইপ\s*করুন|টাইপ\s*করো|লিখুন|লিখো|লিখবেন|খুঁজুন|search\s+for|search\s+on\s+\w+|type\s+in|search|type)\s*[:\-–—]?\s*(.+)""",
        RegexOption.IGNORE_CASE
    )

    private val QUOTED_QUERY_REGEX = Regex("""["“'‘]([^"”'’]{1,56})["”'’]""")

    private val TRAILING_ACTION_CLEANUP = Regex(
        """\s*(?:লিখে\s*(?:সার্চ|খুঁজুন|এন্টার|দিন|করুন).*|সার্চ\s*(?:করুন|দিন|করো).*|এন্টার\s*(?:চাপুন|দিন).*|ক্লিক\s*(?:করুন|দিন).*|চাপুন|লিখুন|খুঁজুন)\s*$""",
        RegexOption.IGNORE_CASE
    )

    /**
     * Strictly detects if the script asks the user to search or type something in an app/site.
     * Returns null when NO search/typing command exists (never fabricates queries!).
     */
    fun extractSearchIntent(text: String, explicitQueryHint: String = ""): SearchTypingIntent? {
        val clean = text.replace(Regex("""\[[^\]]*]"""), " ").replace(Regex("""\s+"""), " ").trim()
        val brands = detectAllBrands(clean, maxCount = 3)
        val targetBrand = brands.firstOrNull()

        val rawQuery: String = when {
            explicitQueryHint.isNotBlank() -> explicitQueryHint.trim()
            else -> {
                val triggerMatch = SEARCH_TRIGGER_REGEX.find(clean) ?: return null
                // Ignore common non-search uses like "কমেন্টে লিখুন" only? Wait: comment box IS a typing box!
                val afterTrigger = triggerMatch.groupValues.getOrNull(1)?.trim().orEmpty()
                if (afterTrigger.isEmpty()) return null
                // Prefer quoted text if explicitly quoted right after the trigger
                val quoted = QUOTED_QUERY_REGEX.find(afterTrigger)?.groupValues?.getOrNull(1)?.trim()
                val extracted = if (!quoted.isNullOrBlank()) {
                    quoted
                } else {
                    afterTrigger
                        .split(Regex("""[।!?]+"""))
                        .firstOrNull()
                        ?.replace(TRAILING_ACTION_CLEANUP, "")
                        ?.trim()
                        ?.trim(':', '-', '–', '—', '"', '\'', '“', '”', '‘', '’')
                        .orEmpty()
                }
                if (extracted.isBlank()) return null
                extracted
            }
        }

        val platformKey = targetBrand?.key ?: if (clean.contains("কমেন্ট") || clean.contains("comment", true)) "comment_box" else "web_search"
        val platformLabel = targetBrand?.displayName ?: if (platformKey == "comment_box") "কমেন্ট বক্স" else "সার্চ"
        val hasLogo = targetBrand?.hasLogo == true
        val kind = targetBrand?.kind
        val colorHex = targetBrand?.brandColorHex ?: if (platformKey == "comment_box") 0xFF059669.toInt() else 0xFF4285F4.toInt()

        return SearchTypingIntent(
            platformKey = platformKey,
            platformLabel = platformLabel,
            query = rawQuery,
            hasPlatformLogo = hasLogo,
            platformKind = kind,
            brandColorHex = colorHex
        )
    }
}
