package com.example.graphics.cyber_mfs

import com.example.graphics.TechIconMotion

/**
 * Organized 4-folder Cyber Awareness, Bangladesh MFS UI & Phone Acting asset catalog.
 * Designed as pure non-destructive add-on modules preserving 100% of existing app features.
 */
enum class CyberMfsFolder(
    val folderName: String,
    val titleBn: String,
    val topHex: Int,
    val bottomHex: Int,
    val glowHex: Int,
    val rimHex: Int
) {
    BD_MFS_LOGOS(
        folderName = "bd_mfs_logos/",
        titleBn = "মোবাইল ব্যাংকিং লোগো ও ইউআই",
        topHex = 0xFFE2136E.toInt(),
        bottomHex = 0xFF4C0519.toInt(),
        glowHex = 0xFFF472B6.toInt(),
        rimHex = 0xFFFFFFFF.toInt()
    ),
    BANKING_HACKING_SHUTDOWN(
        folderName = "banking_hacking_shutdown/",
        titleBn = "হ্যাকিং ও সেবা বন্ধ",
        topHex = 0xFF0F172A.toInt(),
        bottomHex = 0xFF020617.toInt(),
        glowHex = 0xFF22C55E.toInt(),
        rimHex = 0xFFEF4444.toInt()
    ),
    PHONE_CALL_ACTING(
        folderName = "phone_call_acting/",
        titleBn = "ফোনালাপ ও অভিনয়",
        topHex = 0xFF1D4ED8.toInt(),
        bottomHex = 0xFF0F172A.toInt(),
        glowHex = 0xFF38BDF8.toInt(),
        rimHex = 0xFFFEF08A.toInt()
    ),
    MOBILE_EXPRESSIONS(
        folderName = "mobile_expressions/",
        titleBn = "মোবাইল অভিব্যক্তি ও ওটিপি",
        topHex = 0xFFB45309.toInt(),
        bottomHex = 0xFF451A03.toInt(),
        glowHex = 0xFFFBBF24.toInt(),
        rimHex = 0xFFFDE047.toInt()
    )
}

enum class CyberMfsAssetId {
    // 1. bd_mfs_logos/ (8)
    MFS_BKASH_LOGO,
    MFS_NAGAD_LOGO,
    MFS_ROCKET_LOGO,
    MFS_UPAY_LOGO,
    MFS_BANGLADESH_BANK,
    MFS_UI_HOME_SCREEN,
    MFS_UI_OTP_PIN_SCREEN,
    MFS_UI_BALANCE_ZERO,

    // 2. banking_hacking_shutdown/ (4)
    HACK_HACKER_CHARACTER,
    HACK_SERVICE_SUSPENDED,
    HACK_PHISHING_LINK_SMS,
    HACK_LOCKED_ATM_BANK,

    // 3. phone_call_acting/ (3)
    CALL_SCAMMER_CALLER,
    CALL_PANICKED_USER,
    CALL_SPLIT_CONVERSATION,

    // 4. mobile_expressions/ (4)
    EXPR_SHOCKED_SMS,
    EXPR_ANGRY_CUSTOMER_CARE,
    EXPR_SECRET_WHISPER,
    EXPR_VIDEO_CALL_SCREEN_SHARE
}

data class CyberMfsAssetSpec(
    val id: CyberMfsAssetId,
    val folder: CyberMfsFolder,
    val badgeText: String,
    val motion: TechIconMotion,
    val isFullHeroPreferred: Boolean,
    val keywords: List<String>,
    val customTopHex: Int? = null,
    val customBottomHex: Int? = null,
    val customGlowHex: Int? = null
) {
    val topHex: Int get() = customTopHex ?: folder.topHex
    val bottomHex: Int get() = customBottomHex ?: folder.bottomHex
    val glowHex: Int get() = customGlowHex ?: folder.glowHex
}

object CyberMfsUnifiedAssetCatalog {

    val allSpecs: List<CyberMfsAssetSpec> = listOf(
        // ==================== 1. bd_mfs_logos/ ====================
        CyberMfsAssetSpec(
            CyberMfsAssetId.MFS_BKASH_LOGO, CyberMfsFolder.BD_MFS_LOGOS, "bKash", TechIconMotion.BOUNCE_POP, false,
            listOf("বিকাশ", "bkash", "বিকাশ একাউন্ট", "বিকাশ অ্যাকাউন্ট", "সেন্ড মানি"),
            customTopHex = 0xFFE2136E.toInt(), customBottomHex = 0xFF831843.toInt(), customGlowHex = 0xFFF9A8D4.toInt()
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.MFS_NAGAD_LOGO, CyberMfsFolder.BD_MFS_LOGOS, "নগদ", TechIconMotion.BOUNCE_POP, false,
            listOf("নগদ", "nagad", "নগদ একাউন্ট", "নগদ অ্যাকাউন্ট"),
            customTopHex = 0xFFF7941D.toInt(), customBottomHex = 0xFFED1C24.toInt(), customGlowHex = 0xFFFDE047.toInt()
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.MFS_ROCKET_LOGO, CyberMfsFolder.BD_MFS_LOGOS, "Rocket", TechIconMotion.ROCKET_GLIDE, false,
            listOf("রকেট একাউন্ট", "রকেট অ্যাকাউন্ট", "ডাচ-বাংলা", "ডাচ বাংলা", "dbbl", "rocket account"),
            customTopHex = 0xFF8C3494.toInt(), customBottomHex = 0xFF3B0764.toInt(), customGlowHex = 0xFFE879F9.toInt()
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.MFS_UPAY_LOGO, CyberMfsFolder.BD_MFS_LOGOS, "upay", TechIconMotion.BOUNCE_POP, false,
            listOf("উপায়", "উপায়", "upay"),
            customTopHex = 0xFF0054A6.toInt(), customBottomHex = 0xFF002855.toInt(), customGlowHex = 0xFFFFD100.toInt()
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.MFS_BANGLADESH_BANK, CyberMfsFolder.BD_MFS_LOGOS, "ব্যাংক", TechIconMotion.SHIELD_GLOW, false,
            listOf("বাংলাদেশ ব্যাংক", "সোনালী ব্যাংক", "ইসলামী ব্যাংক", "ব্র্যাক ব্যাংক", "সিটি ব্যাংক", "ব্যাংকিং সেবা", "bangladesh bank"),
            customTopHex = 0xFF006A4E.toInt(), customBottomHex = 0xFF022C22.toInt(), customGlowHex = 0xFFFDE047.toInt()
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.MFS_UI_HOME_SCREEN, CyberMfsFolder.BD_MFS_LOGOS, "অ্যাপ", TechIconMotion.FLOAT_PULSE, true,
            listOf("tap for balance", "বিকাশ হোম", "নগদ হোম", "মোবাইল ব্যাংকিং অ্যাপ", "cash out", "send money", "ব্যালেন্স চেক", "হোম স্ক্রিন"),
            customTopHex = 0xFFE2136E.toInt(), customBottomHex = 0xFF3B0764.toInt(), customGlowHex = 0xFFF472B6.toInt()
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.MFS_UI_OTP_PIN_SCREEN, CyberMfsFolder.BD_MFS_LOGOS, "OTP", TechIconMotion.ALERT_SHAKE, true,
            listOf("ওটিপি", "otp", "one-time password", "পিন কোড", "পিন নম্বর", "pin screen", "ওটিপি মেসেজ", "৪ সংখ্যার পিন", "৬ সংখ্যার"),
            customTopHex = 0xFF0F766E.toInt(), customBottomHex = 0xFF0F172A.toInt(), customGlowHex = 0xFFFDE047.toInt()
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.MFS_UI_BALANCE_ZERO, CyberMfsFolder.BD_MFS_LOGOS, "৳ 0.00", TechIconMotion.ALERT_SHAKE, true,
            listOf("ব্যালেন্স শূন্য", "0.00", "টাকা উধাও", "অ্যাকাউন্ট খালি", "সব টাকা কেটে", "জিরো ব্যালেন্স", "balance zero"),
            customTopHex = 0xFF991B1B.toInt(), customBottomHex = 0xFF2B0A0A.toInt(), customGlowHex = 0xFFF87171.toInt()
        ),

        // ==================== 2. banking_hacking_shutdown/ ====================
        CyberMfsAssetSpec(
            CyberMfsAssetId.HACK_HACKER_CHARACTER, CyberMfsFolder.BANKING_HACKING_SHUTDOWN, "হ্যাকার", TechIconMotion.ROTATE_SCAN, true,
            listOf("হ্যাকার", "হ্যাকিং", "হ্যাক", "সাইবার হামলা", "অ্যাকাউন্ট হ্যাক", "একাউন্ট হ্যাক", "hacker", "hacking", "cyber attack")
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.HACK_SERVICE_SUSPENDED, CyberMfsFolder.BANKING_HACKING_SHUTDOWN, "বন্ধ", TechIconMotion.ALERT_SHAKE, true,
            listOf("সেবা বন্ধ", "ব্যাংক বন্ধ", "সার্ভার ডাউন", "লেনদেন বন্ধ", "অচল", "service unavailable", "server down", "সার্ভার বন্ধ")
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.HACK_PHISHING_LINK_SMS, CyberMfsFolder.BANKING_HACKING_SHUTDOWN, "ফিশিং", TechIconMotion.ALERT_SHAKE, true,
            listOf("ভুয়া লিংক", "ভুয়া লিংক", "ফিশিং", "প্রতারণার মেসেজ", "পিন কোড চুরি", "ম্যালওয়্যার", "ম্যালওয়্যার", "phishing", "scam sms", "লটারি মেসেজ")
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.HACK_LOCKED_ATM_BANK, CyberMfsFolder.BANKING_HACKING_SHUTDOWN, "ATM ✗", TechIconMotion.ALERT_SHAKE, true,
            listOf("এটিএম বন্ধ", "বুথে টাকা নেই", "ব্যাংক শাখা বন্ধ", "out of service", "এটিএম বুথ", "atm বন্ধ", "শাটার নামানো")
        ),

        // ==================== 3. phone_call_acting/ ====================
        CyberMfsAssetSpec(
            CyberMfsAssetId.CALL_SCAMMER_CALLER, CyberMfsFolder.PHONE_CALL_ACTING, "প্রতারক", TechIconMotion.WAVE_BEAT, true,
            listOf("প্রতারক", "হ্যালো পার্টি", "ভুয়া কাস্টমার কেয়ার", "ভুয়া কাস্টমার কেয়ার", "প্রতারণার ফোন", "স্ক্যামার", "scammer", "fraud caller")
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.CALL_PANICKED_USER, CyberMfsFolder.PHONE_CALL_ACTING, "আতঙ্ক", TechIconMotion.ALERT_SHAKE, true,
            listOf("টাকা হারানো", "কান্না", "বিপদে পড়া", "বিপদে পড়া", "আতঙ্কিত গ্রাহক", "ভুক্তভোগী গ্রাহক", "panicked user")
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.CALL_SPLIT_CONVERSATION, CyberMfsFolder.PHONE_CALL_ACTING, "ফোনালাপ", TechIconMotion.WAVE_BEAT, true,
            listOf("ফোনালাপ", "ফোনে কথা বলা", "কল রেকর্ড", "দুই জনের কথা", "দুইজনের কথা", "ফোনে আলাপ", "phone conversation")
        ),

        // ==================== 4. mobile_expressions/ ====================
        CyberMfsAssetSpec(
            CyberMfsAssetId.EXPR_SHOCKED_SMS, CyberMfsFolder.MOBILE_EXPRESSIONS, "অবাক!", TechIconMotion.BOUNCE_POP, true,
            listOf("এসএমএস দেখা", "টাকা কাটার এসএমএস", "চোখ বড়", "চোখ বড়", "অবাক ও আতঙ্কিত", "মোবাইল দেখা", "shocked sms")
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.EXPR_ANGRY_CUSTOMER_CARE, CyberMfsFolder.MOBILE_EXPRESSIONS, "বিরক্ত", TechIconMotion.ALERT_SHAKE, true,
            listOf("কাস্টমার কেয়ার", "কাস্টমার কেয়ার", "রাগান্বিত", "হতাশ", "সেবা না পেয়ে", "সেবা না পেয়ে", "বিরক্ত")
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.EXPR_SECRET_WHISPER, CyberMfsFolder.MOBILE_EXPRESSIONS, "গোপনে", TechIconMotion.FLOAT_PULSE, false,
            listOf("গোপনে কথা", "লুকিয়ে কথা", "লুকিয়ে কথা", "ফিসফিস", "আড়ালে গিয়ে", "আড়ালে গিয়ে", "whisper call")
        ),
        CyberMfsAssetSpec(
            CyberMfsAssetId.EXPR_VIDEO_CALL_SCREEN_SHARE, CyberMfsFolder.MOBILE_EXPRESSIONS, "স্ক্রিন", TechIconMotion.ROTATE_SCAN, true,
            listOf("ভিডিও কল", "স্ক্রিন শেয়ার", "স্ক্রিন শেয়ার", "screen share", "video call", "ফোন কল", "অভিনয়", "অভিনয়")
        )
    )

    private val byId: Map<CyberMfsAssetId, CyberMfsAssetSpec> = allSpecs.associateBy { it.id }

    fun get(id: CyberMfsAssetId): CyberMfsAssetSpec = byId.getValue(id)

    fun matchHero(rawText: String): CyberMfsAssetSpec? {
        val norm = rawText.lowercase().replace("\u200C", "").replace("\u200D", "")
        if (norm.isBlank()) return null
        var best: CyberMfsAssetSpec? = null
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
