package com.example.graphics

/**
 * 8-Category Premium 3D Boxed Tech Icon Catalog (123 handcrafted icons).
 * Matches Bengali & English audio script phrases automatically so each phrase
 * text box displays a matching animated boxed icon on its side.
 */
enum class TechIconCategory(
    val titleBn: String,
    val titleEn: String,
    val topHex: Int,
    val bottomHex: Int,
    val glowHex: Int,
    val rimHex: Int
) {
    AI_FUTURE(
        titleBn = "এআই ও ফিউচার টেক",
        titleEn = "AI & Future Tech",
        topHex = 0xFF6D28D9.toInt(),
        bottomHex = 0xFF1E1B4B.toInt(),
        glowHex = 0xFFA78BFA.toInt(),
        rimHex = 0xFFD8B4FE.toInt()
    ),
    GADGETS_HARDWARE(
        titleBn = "গ্যাজেট ও হার্ডওয়্যার",
        titleEn = "Gadgets & Hardware",
        topHex = 0xFF0284C7.toInt(),
        bottomHex = 0xFF0F172A.toInt(),
        glowHex = 0xFF38BDF8.toInt(),
        rimHex = 0xFFBAE6FD.toInt()
    ),
    SOFTWARE_CODING(
        titleBn = "সফটওয়্যার ও কোডিং",
        titleEn = "Software & Coding",
        topHex = 0xFF0F766E.toInt(),
        bottomHex = 0xFF062C30.toInt(),
        glowHex = 0xFF2DD4BF.toInt(),
        rimHex = 0xFF99F6E4.toInt()
    ),
    CYBER_SECURITY(
        titleBn = "সাইবার সিকিউরিটি",
        titleEn = "Cyber Security",
        topHex = 0xFFBE123C.toInt(),
        bottomHex = 0xFF2A0918.toInt(),
        glowHex = 0xFFFB7185.toInt(),
        rimHex = 0xFFFECDD3.toInt()
    ),
    NETWORK_CLOUD(
        titleBn = "ইন্টারনেট ও ক্লাউড",
        titleEn = "Network & Cloud",
        topHex = 0xFF1D4ED8.toInt(),
        bottomHex = 0xFF0B1F4B.toInt(),
        glowHex = 0xFF60A5FA.toInt(),
        rimHex = 0xFFBFDBFE.toInt()
    ),
    FINTECH_CRYPTO(
        titleBn = "ফিনটেক ও ক্রিপ্টো",
        titleEn = "FinTech & Crypto",
        topHex = 0xFFD97706.toInt(),
        bottomHex = 0xFF3B1A06.toInt(),
        glowHex = 0xFFFBBF24.toInt(),
        rimHex = 0xFFFEF08A.toInt()
    ),
    CONTENT_SOCIAL(
        titleBn = "কনটেন্ট ও সোশ্যাল",
        titleEn = "Content & Social",
        topHex = 0xFFDB2777.toInt(),
        bottomHex = 0xFF3B0726.toInt(),
        glowHex = 0xFFF472B6.toInt(),
        rimHex = 0xFFFBCFE8.toInt()
    ),
    IOT_EV_GREEN(
        titleBn = "স্মার্ট হোম ও ইভি",
        titleEn = "Smart Home & EV",
        topHex = 0xFF059669.toInt(),
        bottomHex = 0xFF052E1E.toInt(),
        glowHex = 0xFF34D399.toInt(),
        rimHex = 0xFFA7F3D0.toInt()
    )
}

enum class TechIconMotion {
    FLOAT_PULSE,
    ROTATE_SCAN,
    BOUNCE_POP,
    WAVE_BEAT,
    SHIELD_GLOW,
    SPIN_GEAR,
    FLIP_3D,
    ROCKET_GLIDE,
    ALERT_SHAKE
}

enum class TechIconId {
    // 1. AI, Automation & Future Tech (13)
    AI_ROBOT, NEURAL_NETWORK, AI_BRAIN_CHIP, AI_CHATBOT, AUTOMATION_GEAR,
    AI_VOICE_WAVE, AI_MAGIC_WAND, DEEP_LEARNING_NODES,
    VR_HEADSET, HOLOGRAM_3D, METAVERSE_AVATAR, AR_SCANNER, SMART_GLASSES,

    // 2. Gadgets, Devices & Hardware (24)
    SMARTPHONE, FOLDABLE_PHONE, LAPTOP, DESKTOP_PC, TABLET, SMARTWATCH, TWS_EARBUDS, HEADPHONES,
    CPU_PROCESSOR, GPU_CARD, RAM_STICK, SSD_NVME, SD_CARD, USB_DRIVE, MOTHERBOARD, COOLING_FAN,
    CAMERA_DRONE, ACTION_CAM, GIMBAL, CONDENSER_MIC, WEBCAM, WIFI_ROUTER, POWER_BANK, TYPE_C_CHARGER,

    // 3. Software, App & Coding (16)
    CODE_BRACKETS, TERMINAL_CMD, BUG_FIX, API_INTEGRATION, GIT_BRANCH, DATABASE_STACK, CLOUD_SERVER, ALGORITHM_FLOW,
    APK_DOWNLOAD, INSTALL_GEAR, APP_UPDATE, NOTIFICATION_BELL, PUSH_MESSAGE, SETTINGS_GEAR, THEME_TOGGLE, LOADING_SPINNER,

    // 4. Cyber Security & Privacy (14)
    PADLOCK, CYBER_SHIELD, FINGERPRINT, FACE_ID, IRIS_SCANNER, TWO_FA_OTP, ENCRYPTION_KEY, VPN_SHIELD,
    HACKER_HOODIE, VIRUS_BUG, PHISHING_HOOK, WARNING_TRIANGLE, FIREWALL_BRICK, SPAM_BLOCK,

    // 5. Internet, Network & Cloud (16)
    SIGNAL_5G, WIFI_WAVES, BLUETOOTH, NFC_TAP, HOTSPOT, SATELLITE, FIBER_OPTIC, GLOBAL_WEB,
    CLOUD_UPLOAD, CLOUD_DOWNLOAD, CLOUD_SYNC, ZIP_FILE, PDF_DOC, HYPERLINK, QR_CODE, BARCODE_SCAN,

    // 6. FinTech, Digital Payment & Crypto (12)
    DIGITAL_WALLET, SMART_CARD, PAYMENT_VERIFIED, CASHBACK, SEND_MONEY, DIGITAL_RECEIPT, PAYMENT_GATEWAY,
    CRYPTO_COIN, BLOCKCHAIN_NODES, NFT_TOKEN, TRADING_GRAPH, CANDLESTICK_CHART,

    // 7. Content Creation, Social Media & Video Editing (16)
    VIDEO_PLAY_BTN, VIDEO_TIMELINE, CUT_TRIM, AUDIO_WAVEFORM, VOLUME_CONTROL, BADGE_4K_HD, CHROMA_KEY, EXPORT_MP4,
    SUBSCRIBE_BTN, LIKE_THUMB, LOVE_HEART, COMMENT_BOX, SHARE_ARROW, TRENDING_FIRE, ANALYTICS_GRAPH, MONETIZATION_DOLLAR,

    // 8. Smart Home, IoT & Electric Vehicles (12)
    SMART_TV, CCTV_CAM, SMART_LOCK, ROBOT_VACUUM, SMART_BULB, THERMOSTAT,
    EV_CAR, EV_CHARGER, SOLAR_PANEL, WIND_TURBINE, GPS_PIN, AUTOPILOT_WHEEL
}

data class TechIconSpec(
    val id: TechIconId,
    val category: TechIconCategory,
    val badgeText: String,
    val motion: TechIconMotion,
    val keywords: List<String>,
    val customTopHex: Int? = null,
    val customBottomHex: Int? = null,
    val customGlowHex: Int? = null
) {
    val topHex: Int get() = customTopHex ?: category.topHex
    val bottomHex: Int get() = customBottomHex ?: category.bottomHex
    val glowHex: Int get() = customGlowHex ?: category.glowHex
    val rimHex: Int get() = category.rimHex
}

object PremiumTechIconCatalog {

    val allSpecs: List<TechIconSpec> = listOf(
        // ==================== 1. AI, AUTOMATION & FUTURE TECH ====================
        TechIconSpec(
            TechIconId.AI_ROBOT, TechIconCategory.AI_FUTURE, "AI", TechIconMotion.BOUNCE_POP,
            listOf("রোবট", "এআই", "ai", "robot", "artificial intelligence", "কৃত্রিম বুদ্ধিমত্তা", "bot", "বট", "মেশিন লার্নিং", "machine learning")
        ),
        TechIconSpec(
            TechIconId.NEURAL_NETWORK, TechIconCategory.AI_FUTURE, "NN", TechIconMotion.FLOAT_PULSE,
            listOf("নিউরাল", "neural", "network model", "নেটওয়ার্ক মডেল", "ব্রেইন নেটওয়ার্ক", "ai model", "llm", "gpt", "gemini", "জেমিনি")
        ),
        TechIconSpec(
            TechIconId.AI_BRAIN_CHIP, TechIconCategory.AI_FUTURE, "AI", TechIconMotion.SHIELD_GLOW,
            listOf("ব্রেইন চিপ", "ডিজিটাল ব্রেইন", "brain chip", "ai chip", "স্মার্ট চিপ", "npu", "neural engine", "বুদ্ধিমত্তা")
        ),
        TechIconSpec(
            TechIconId.AI_CHATBOT, TechIconCategory.AI_FUTURE, "BOT", TechIconMotion.BOUNCE_POP,
            listOf("চ্যাটবট", "chatbot", "chatgpt", "চ্যাটজিপিটি", "এআই চ্যাট", "ai chat", "অ্যাসিস্ট্যান্ট", "assistant", "প্রম্পট", "prompt")
        ),
        TechIconSpec(
            TechIconId.AUTOMATION_GEAR, TechIconCategory.AI_FUTURE, "AUTO", TechIconMotion.SPIN_GEAR,
            listOf("অটোমেশন", "automation", "অটোমেটিক", "automatic", "অটো", "স্বয়ংক্রিয়", "workflow", "ওয়ার্কফ্লো", "অটোমেট")
        ),
        TechIconSpec(
            TechIconId.AI_VOICE_WAVE, TechIconCategory.AI_FUTURE, "VOICE", TechIconMotion.WAVE_BEAT,
            listOf("ভয়েস অ্যাসিস্ট্যান্ট", "ভয়েস ওয়েভ", "voice assistant", "voice ai", "এআই ভয়েস", "siri", "alexa", "tts", "স্পিচ")
        ),
        TechIconSpec(
            TechIconId.AI_MAGIC_WAND, TechIconCategory.AI_FUTURE, "GEN", TechIconMotion.FLOAT_PULSE,
            listOf("ম্যাজিক ওয়ান্ড", "জেনারেট", "generate", "magic", "ম্যাজিক", "sparkle", "generative", "ক্রিয়েট", "বানান", "তৈরি")
        ),
        TechIconSpec(
            TechIconId.DEEP_LEARNING_NODES, TechIconCategory.AI_FUTURE, "DL", TechIconMotion.FLOAT_PULSE,
            listOf("ডিপ লার্নিং", "deep learning", "নোড", "node", "ডেটা মডেল", "training", "ট্রেনিং", "algorithm ai")
        ),
        TechIconSpec(
            TechIconId.VR_HEADSET, TechIconCategory.AI_FUTURE, "VR", TechIconMotion.FLIP_3D,
            listOf("ভিআর", "vr", "virtual reality", "ভার্চুয়াল রিয়েলিটি", "হেডসেট", "oculus", "quest", "ভার্চুয়াল")
        ),
        TechIconSpec(
            TechIconId.HOLOGRAM_3D, TechIconCategory.AI_FUTURE, "3D", TechIconMotion.FLOAT_PULSE,
            listOf("হলোগ্রাম", "hologram", "৩ডি", "3d", "প্রজেকশন", "projection", "থ্রিডি")
        ),
        TechIconSpec(
            TechIconId.METAVERSE_AVATAR, TechIconCategory.AI_FUTURE, "META", TechIconMotion.BOUNCE_POP,
            listOf("মেটাভার্স", "metaverse", "অ্যাভাটার", "avatar", "ভার্চুয়াল বিশ্ব", "digital human", "৩ডি ক্যারেক্টার")
        ),
        TechIconSpec(
            TechIconId.AR_SCANNER, TechIconCategory.AI_FUTURE, "AR", TechIconMotion.ROTATE_SCAN,
            listOf("এআর", "ar", "augmented reality", "অগমেন্টেড", "স্ক্যানার", "3d scan", "ar scanner")
        ),
        TechIconSpec(
            TechIconId.SMART_GLASSES, TechIconCategory.AI_FUTURE, "AR", TechIconMotion.FLIP_3D,
            listOf("স্মার্ট গ্লাস", "smart glasses", "চশমা", "ar glass", "ray-ban", "vision pro", "ভিশন প্রো")
        ),

        // ==================== 2. GADGETS, DEVICES & HARDWARE ====================
        TechIconSpec(
            TechIconId.SMARTPHONE, TechIconCategory.GADGETS_HARDWARE, "PHONE", TechIconMotion.FLOAT_PULSE,
            listOf("স্মার্টফোন", "মোবাইল", "ফোন", "smartphone", "phone", "mobile", "iphone", "android", "অ্যান্ড্রয়েড", "আইফোন", "হ্যান্ডসেট")
        ),
        TechIconSpec(
            TechIconId.FOLDABLE_PHONE, TechIconCategory.GADGETS_HARDWARE, "FOLD", TechIconMotion.FLIP_3D,
            listOf("ফোল্ডেবল", "foldable", "ফোল্ড", "fold", "flip phone", "ফ্লিপ ফোন", "বাজেট ফোল্ড")
        ),
        TechIconSpec(
            TechIconId.LAPTOP, TechIconCategory.GADGETS_HARDWARE, "PC", TechIconMotion.FLOAT_PULSE,
            listOf("ল্যাপটপ", "laptop", "notebook", "macbook", "ম্যাকবুক", "নোটবুক", "কম্পিউটার", "computer")
        ),
        TechIconSpec(
            TechIconId.DESKTOP_PC, TechIconCategory.GADGETS_HARDWARE, "PC", TechIconMotion.SHIELD_GLOW,
            listOf("ডেস্কটপ", "desktop", "পিসি", "মনিটর", "monitor", "গেমিং পিসি", "gaming pc", "cpu tower")
        ),
        TechIconSpec(
            TechIconId.TABLET, TechIconCategory.GADGETS_HARDWARE, "TAB", TechIconMotion.FLOAT_PULSE,
            listOf("ট্যাবলেট", "ট্যাব", "tablet", "ipad", "আইপ্যাড", "tab")
        ),
        TechIconSpec(
            TechIconId.SMARTWATCH, TechIconCategory.GADGETS_HARDWARE, "WATCH", TechIconMotion.BOUNCE_POP,
            listOf("স্মার্টওয়াচ", "ঘড়ি", "smartwatch", "apple watch", "watch", "ফিটনেস ব্যান্ড", "band")
        ),
        TechIconSpec(
            TechIconId.TWS_EARBUDS, TechIconCategory.GADGETS_HARDWARE, "TWS", TechIconMotion.WAVE_BEAT,
            listOf("ইয়ারবাডস", "ইয়ারবাড", "tws", "earbuds", "airpods", "এয়ারপডস", "ওয়্যারলেস", "wireless earbud")
        ),
        TechIconSpec(
            TechIconId.HEADPHONES, TechIconCategory.GADGETS_HARDWARE, "AUDIO", TechIconMotion.WAVE_BEAT,
            listOf("হেডফোন", "headphone", "headphones", "ইয়ারফোন", "earphone", "হেডসেট", "headset")
        ),
        TechIconSpec(
            TechIconId.CPU_PROCESSOR, TechIconCategory.GADGETS_HARDWARE, "CPU", TechIconMotion.SHIELD_GLOW,
            listOf("প্রসেসর", "মাইক্রোচিপ", "cpu", "processor", "chipset", "চিপসেট", "snapdragon", "intel", "ryzen", "core", "চিপ")
        ),
        TechIconSpec(
            TechIconId.GPU_CARD, TechIconCategory.GADGETS_HARDWARE, "GPU", TechIconMotion.SPIN_GEAR,
            listOf("গ্রাফিক্স কার্ড", "gpu", "graphics card", "rtx", "nvidia", "ভিডিও কার্ড", "vga", "amd radeon")
        ),
        TechIconSpec(
            TechIconId.RAM_STICK, TechIconCategory.GADGETS_HARDWARE, "RAM", TechIconMotion.FLOAT_PULSE,
            listOf("র‍্যাম", "র্যাম", "ram", "ddr4", "ddr5", "মেমোরি স্টিক", "memory module")
        ),
        TechIconSpec(
            TechIconId.SSD_NVME, TechIconCategory.GADGETS_HARDWARE, "SSD", TechIconMotion.ROCKET_GLIDE,
            listOf("এসএসডি", "ssd", "nvme", "hard disk", "হার্ডডিস্ক", "স্টোরেজ", "storage", "m.2", "hdd")
        ),
        TechIconSpec(
            TechIconId.SD_CARD, TechIconCategory.GADGETS_HARDWARE, "SD", TechIconMotion.BOUNCE_POP,
            listOf("মেমোরি কার্ড", "sd card", "microsd", "মাইক্রোএসডি", "tf card", "মেমোরি")
        ),
        TechIconSpec(
            TechIconId.USB_DRIVE, TechIconCategory.GADGETS_HARDWARE, "USB", TechIconMotion.ROCKET_GLIDE,
            listOf("পেনড্রাইভ", "pendrive", "usb", "flash drive", "ফ্ল্যাশ ড্রাইভ", "otg")
        ),
        TechIconSpec(
            TechIconId.MOTHERBOARD, TechIconCategory.GADGETS_HARDWARE, "BOARD", TechIconMotion.SHIELD_GLOW,
            listOf("মাদারবোর্ড", "সার্কিট", "motherboard", "pcb", "circuit", "বোর্ড", "hardware", "হার্ডওয়্যার")
        ),
        TechIconSpec(
            TechIconId.COOLING_FAN, TechIconCategory.GADGETS_HARDWARE, "FAN", TechIconMotion.SPIN_GEAR,
            listOf("কুলিং ফ্যান", "কুলার", "ফ্যান", "cooling fan", "cooler", "rgb fan", "তাপমাত্রা কমাতে")
        ),
        TechIconSpec(
            TechIconId.CAMERA_DRONE, TechIconCategory.GADGETS_HARDWARE, "DRONE", TechIconMotion.ROCKET_GLIDE,
            listOf("ড্রোন", "drone", "dji", "quadcopter", "কোয়াডকপ্টার", "উড়ন্ত ক্যামেরা")
        ),
        TechIconSpec(
            TechIconId.ACTION_CAM, TechIconCategory.GADGETS_HARDWARE, "CAM", TechIconMotion.BOUNCE_POP,
            listOf("অ্যাকশন ক্যামেরা", "action cam", "gopro", "গোপ্রো", "ক্যামেরা", "camera", "dslr", "লেন্স")
        ),
        TechIconSpec(
            TechIconId.GIMBAL, TechIconCategory.GADGETS_HARDWARE, "STAB", TechIconMotion.FLIP_3D,
            listOf("গিম্বল", "gimbal", "স্ট্যাবিলাইজার", "stabilizer", "ট্রাইপড", "tripod")
        ),
        TechIconSpec(
            TechIconId.CONDENSER_MIC, TechIconCategory.GADGETS_HARDWARE, "MIC", TechIconMotion.WAVE_BEAT,
            listOf("মাইক্রোফোন", "মাইক", "microphone", "condenser", "mic", "পডকাস্ট", "podcast", "রেকর্ডিং", "বয়া")
        ),
        TechIconSpec(
            TechIconId.WEBCAM, TechIconCategory.GADGETS_HARDWARE, "LIVE", TechIconMotion.ROTATE_SCAN,
            listOf("ওয়েবক্যাম", "webcam", "লাইভ ক্যামেরা", "ভিডিও কল", "zoom", "meet")
        ),
        TechIconSpec(
            TechIconId.WIFI_ROUTER, TechIconCategory.GADGETS_HARDWARE, "RTR", TechIconMotion.WAVE_BEAT,
            listOf("রাউটার", "router", "মডেম", "modem", "ব্রডব্যান্ড", "broadband", "wi-fi router")
        ),
        TechIconSpec(
            TechIconId.POWER_BANK, TechIconCategory.GADGETS_HARDWARE, "PWR", TechIconMotion.FLOAT_PULSE,
            listOf("পাওয়ার ব্যাংক", "power bank", "ব্যাটারি", "battery", "mah", "ব্যাকআপ", "backup")
        ),
        TechIconSpec(
            TechIconId.TYPE_C_CHARGER, TechIconCategory.GADGETS_HARDWARE, "USB-C", TechIconMotion.WAVE_BEAT,
            listOf("চার্জার", "টাইপ-সি", "ক্যাবল", "type-c", "usb-c", "fast charger", "charger", "cable", "চার্জ", "charge", "pd")
        ),

        // ==================== 3. SOFTWARE, APP & CODING ====================
        TechIconSpec(
            TechIconId.CODE_BRACKETS, TechIconCategory.SOFTWARE_CODING, "CODE", TechIconMotion.FLOAT_PULSE,
            listOf("কোডিং", "কোড", "coding", "code", "programming", "প্রোগ্রামিং", "developer", "ডেভেলপার", "সফটওয়্যার", "software", "html", "kotlin", "python", "java")
        ),
        TechIconSpec(
            TechIconId.TERMINAL_CMD, TechIconCategory.SOFTWARE_CODING, "CMD", TechIconMotion.SHIELD_GLOW,
            listOf("টার্মিনাল", "terminal", "command", "cmd", "কমান্ড", "shell", "linux", "লিনাক্স", "ব্যাশ", "bash", "স্ক্রিপ্ট কোড")
        ),
        TechIconSpec(
            TechIconId.BUG_FIX, TechIconCategory.SOFTWARE_CODING, "BUG", TechIconMotion.ALERT_SHAKE,
            listOf("বাগ", "এরর", "bug", "error", "fix", "ক্র্যাশ", "crash", "সমস্যা সমাধান", "debug", "ডিব্যাগ", "গ্লিচ")
        ),
        TechIconSpec(
            TechIconId.API_INTEGRATION, TechIconCategory.SOFTWARE_CODING, "API", TechIconMotion.ROTATE_SCAN,
            listOf("এপিআই", "api", "integration", "endpoint", "json", "webhook", "ইন্টিগ্রেশন", "প্লাগইন", "sdk")
        ),
        TechIconSpec(
            TechIconId.GIT_BRANCH, TechIconCategory.SOFTWARE_CODING, "GIT", TechIconMotion.FLIP_3D,
            listOf("গিট", "git", "github", "গিটহাব", "ব্রাঞ্চ", "branch", "commit", "version control", "রিপোজিটরি")
        ),
        TechIconSpec(
            TechIconId.DATABASE_STACK, TechIconCategory.SOFTWARE_CODING, "DB", TechIconMotion.FLOAT_PULSE,
            listOf("ডেটাবেস", "ডাটাবেস", "database", "sql", "mysql", "firebase", "firestore", "mongodb", "তথ্য ভান্ডার", "ডেটা")
        ),
        TechIconSpec(
            TechIconId.CLOUD_SERVER, TechIconCategory.SOFTWARE_CODING, "HOST", TechIconMotion.FLOAT_PULSE,
            listOf("সার্ভার", "হোস্টিং", "server", "hosting", "vps", "aws", "cloud server", "ওয়েব সার্ভার", "ডোমেইন")
        ),
        TechIconSpec(
            TechIconId.ALGORITHM_FLOW, TechIconCategory.SOFTWARE_CODING, "ALGO", TechIconMotion.ROTATE_SCAN,
            listOf("অ্যালগরিদম", "ফ্লোচার্ট", "algorithm", "flowchart", "লজিক", "logic", "সিস্টেম", "প্রসেস", "ধাপে ধাপে")
        ),
        TechIconSpec(
            TechIconId.APK_DOWNLOAD, TechIconCategory.SOFTWARE_CODING, "APK", TechIconMotion.BOUNCE_POP,
            listOf("অ্যাপ ডাউনলোড", "ডাউনলোড", "apk", "download", "play store", "প্লে স্টোর", "অ্যাপ", "app")
        ),
        TechIconSpec(
            TechIconId.INSTALL_GEAR, TechIconCategory.SOFTWARE_CODING, "INST", TechIconMotion.SPIN_GEAR,
            listOf("ইনস্টল", "install", "সেটআপ", "setup", "কনফিগার", "install app")
        ),
        TechIconSpec(
            TechIconId.APP_UPDATE, TechIconCategory.SOFTWARE_CODING, "UPD", TechIconMotion.SPIN_GEAR,
            listOf("আপডেট", "update", "নতুন ভার্সন", "upgrade", "আপগ্রেড", "ভার্সন", "version", "রিলিজ")
        ),
        TechIconSpec(
            TechIconId.NOTIFICATION_BELL, TechIconCategory.SOFTWARE_CODING, "BELL", TechIconMotion.ALERT_SHAKE,
            listOf("নোটিফিকেশন", "notification", "বেল", "bell", "ঘণ্টা", "রিমাইন্ডার", "reminder", "অ্যালার্ট")
        ),
        TechIconSpec(
            TechIconId.PUSH_MESSAGE, TechIconCategory.SOFTWARE_CODING, "PUSH", TechIconMotion.BOUNCE_POP,
            listOf("পুশ মেসেজ", "push message", "মেসেজ", "এসএমএস", "sms", "বার্তা", "ইনবক্স", "inbox", "চ্যাট")
        ),
        TechIconSpec(
            TechIconId.SETTINGS_GEAR, TechIconCategory.SOFTWARE_CODING, "SET", TechIconMotion.SPIN_GEAR,
            listOf("সেটিংস", "সেটিং", "settings", "setting", "গিয়ার", "অপশন", "option", "কন্ট্রোল", "পছন্দ")
        ),
        TechIconSpec(
            TechIconId.THEME_TOGGLE, TechIconCategory.SOFTWARE_CODING, "MODE", TechIconMotion.FLIP_3D,
            listOf("ডার্ক মোড", "লাইট মোড", "dark mode", "light mode", "থিম", "theme", "সুইচ", "toggle", "ui", "ux")
        ),
        TechIconSpec(
            TechIconId.LOADING_SPINNER, TechIconCategory.SOFTWARE_CODING, "LOAD", TechIconMotion.SPIN_GEAR,
            listOf("লোডিং", "loading", "প্রসেসিং", "processing", "স্পিনার", "স্লো", "অপেক্ষা", "রেন্ডার")
        ),

        // ==================== 4. CYBER SECURITY & PRIVACY ====================
        TechIconSpec(
            TechIconId.PADLOCK, TechIconCategory.CYBER_SECURITY, "LOCK", TechIconMotion.SHIELD_GLOW,
            listOf("লক", "প্যাডলক", "তালা", "padlock", "lock", "পাসওয়ার্ড", "password", "পিন", "pin", "গোপনীয়")
        ),
        TechIconSpec(
            TechIconId.CYBER_SHIELD, TechIconCategory.CYBER_SECURITY, "SAFE", TechIconMotion.SHIELD_GLOW,
            listOf("সিকিউরিটি", "নিরাপত্তা", "শিল্ড", "সুরক্ষা", "security", "cyber", "shield", "সাইবার", "safe", "নিরাপদ", "প্রাইভেসি", "privacy")
        ),
        TechIconSpec(
            TechIconId.FINGERPRINT, TechIconCategory.CYBER_SECURITY, "BIO", TechIconMotion.ROTATE_SCAN,
            listOf("ফিঙ্গারপ্রিন্ট", "আঙুলের ছাপ", "fingerprint", "বায়োমেট্রিক", "biometric", "টাচ আইডি")
        ),
        TechIconSpec(
            TechIconId.FACE_ID, TechIconCategory.CYBER_SECURITY, "FACE", TechIconMotion.ROTATE_SCAN,
            listOf("ফেস আইডি", "face id", "face recognition", "মুখ স্ক্যান", "চেহারা", "ফেস আনলক")
        ),
        TechIconSpec(
            TechIconId.IRIS_SCANNER, TechIconCategory.CYBER_SECURITY, "IRIS", TechIconMotion.ROTATE_SCAN,
            listOf("আইরিস", "চোখ স্ক্যান", "iris", "eye scan", "রেটিনা", "retina")
        ),
        TechIconSpec(
            TechIconId.TWO_FA_OTP, TechIconCategory.CYBER_SECURITY, "2FA", TechIconMotion.BOUNCE_POP,
            listOf("ওটিপি", "otp", "2fa", "টু-ফ্যাক্টর", "two-factor", "কোড", "ভেরিফিকেশন কোড", "মাল্টি ফ্যাক্টর", "authenticator")
        ),
        TechIconSpec(
            TechIconId.ENCRYPTION_KEY, TechIconCategory.CYBER_SECURITY, "KEY", TechIconMotion.FLIP_3D,
            listOf("এনক্রিপশন", "চাবি", "key", "encrypt", "encryption", "ক্রিপ্টো কী", "টোকেন", "ssl", "https")
        ),
        TechIconSpec(
            TechIconId.VPN_SHIELD, TechIconCategory.CYBER_SECURITY, "VPN", TechIconMotion.SHIELD_GLOW,
            listOf("ভিপিএন", "vpn", "টানেল", "proxy", "প্রক্সি", "আইপি হাইড", "ip address", "আইপি")
        ),
        TechIconSpec(
            TechIconId.HACKER_HOODIE, TechIconCategory.CYBER_SECURITY, "HACK", TechIconMotion.ALERT_SHAKE,
            listOf("হ্যাকার", "হ্যাক", "হ্যাকিং", "hacker", "hack", "hacking", "সাইবার আক্রমণ", "attack", "ব্ল্যাক হ্যাট", "চুরি")
        ),
        TechIconSpec(
            TechIconId.VIRUS_BUG, TechIconCategory.CYBER_SECURITY, "VIRUS", TechIconMotion.ALERT_SHAKE,
            listOf("ভাইরাস", "ম্যালওয়্যার", "virus", "malware", "ট্রোজান", "ransomware", "অ্যান্টিভাইরাস", "antivirus", "স্পাইওয়্যার")
        ),
        TechIconSpec(
            TechIconId.PHISHING_HOOK, TechIconCategory.CYBER_SECURITY, "TRAP", TechIconMotion.ALERT_SHAKE,
            listOf("ফিশিং", "প্রতারণা", "স্ক্যাম", "ভুয়া লিংক", "ভুয়া লিংক", "phishing", "scam", "fraud", "ফাঁদ", "জালিয়াতি")
        ),
        TechIconSpec(
            TechIconId.WARNING_TRIANGLE, TechIconCategory.CYBER_SECURITY, "ALERT", TechIconMotion.ALERT_SHAKE,
            listOf("সাবধান", "সতর্ক", "সতর্কতা", "বিপদ", "ঝুঁকি", "warning", "danger", "alert", "ভুল", "নিষেধ")
        ),
        TechIconSpec(
            TechIconId.FIREWALL_BRICK, TechIconCategory.CYBER_SECURITY, "WALL", TechIconMotion.SHIELD_GLOW,
            listOf("ফায়ারওয়াল", "firewall", "নেটওয়ার্ক সুরক্ষা", "পোর্ট ব্লক", "ddos")
        ),
        TechIconSpec(
            TechIconId.SPAM_BLOCK, TechIconCategory.CYBER_SECURITY, "BLOCK", TechIconMotion.ALERT_SHAKE,
            listOf("স্প্যাম", "ব্লক", "বন্ধ", "নিষিদ্ধ", "spam", "block", "ban", "scam call", "ভুয়া কল")
        ),

        // ==================== 5. INTERNET, NETWORK & CLOUD ====================
        TechIconSpec(
            TechIconId.SIGNAL_5G, TechIconCategory.NETWORK_CLOUD, "5G", TechIconMotion.WAVE_BEAT,
            listOf("৫জি", "5g", "৪জি", "4g", "নেটওয়ার্ক", "সিগন্যাল", "signal", "স্পিড", "সিম", "টেলিকম", "data")
        ),
        TechIconSpec(
            TechIconId.WIFI_WAVES, TechIconCategory.NETWORK_CLOUD, "WIFI", TechIconMotion.WAVE_BEAT,
            listOf("ওয়াইফাই", "ওয়াইফাই", "ওয়াই-ফাই", "ওয়াই-ফাই", "wifi", "wi-fi", "ইন্টারনেট", "internet", "অনলাইন", "online")
        ),
        TechIconSpec(
            TechIconId.BLUETOOTH, TechIconCategory.NETWORK_CLOUD, "BT", TechIconMotion.FLOAT_PULSE,
            listOf("ব্লুটুথ", "bluetooth", "পেয়ার", "pair", "wireless connect")
        ),
        TechIconSpec(
            TechIconId.NFC_TAP, TechIconCategory.NETWORK_CLOUD, "NFC", TechIconMotion.WAVE_BEAT,
            listOf("এনএফসি", "nfc", "ট্যাপ", "contactless", "কন্টাক্টলেস")
        ),
        TechIconSpec(
            TechIconId.HOTSPOT, TechIconCategory.NETWORK_CLOUD, "HOT", TechIconMotion.WAVE_BEAT,
            listOf("হটস্পট", "hotspot", "টেদারিং", "tethering", "ডেটা শেয়ার")
        ),
        TechIconSpec(
            TechIconId.SATELLITE, TechIconCategory.NETWORK_CLOUD, "SAT", TechIconMotion.ROTATE_SCAN,
            listOf("স্যাটেলাইট", "satellite", "স্টারলিংক", "starlink", "মহাকাশ", "উপগ্রহ", "বঙ্গবন্ধু স্যাটেলাইট")
        ),
        TechIconSpec(
            TechIconId.FIBER_OPTIC, TechIconCategory.NETWORK_CLOUD, "FIBER", TechIconMotion.ROCKET_GLIDE,
            listOf("অপটিক্যাল ফাইবার", "ফাইবার", "fiber", "optic", "mbps", "gbps", "হাই স্পিড")
        ),
        TechIconSpec(
            TechIconId.GLOBAL_WEB, TechIconCategory.NETWORK_CLOUD, "WEB", TechIconMotion.SPIN_GEAR,
            listOf("ওয়েবসাইট", "ওয়েবসাইট", "গ্লোবাল", "বিশ্ব", "website", "web", "world", "www", "বৈশ্বিক", "ব্রাউজার")
        ),
        TechIconSpec(
            TechIconId.CLOUD_UPLOAD, TechIconCategory.NETWORK_CLOUD, "UP", TechIconMotion.BOUNCE_POP,
            listOf("আপলোড", "upload", "ক্লাউড আপলোড", "ব্যাকআপ নিন", "send cloud", "পোস্ট করুন")
        ),
        TechIconSpec(
            TechIconId.CLOUD_DOWNLOAD, TechIconCategory.NETWORK_CLOUD, "DOWN", TechIconMotion.BOUNCE_POP,
            listOf("ক্লাউড ডাউনলোড", "cloud download", "সেভ", "save", "নামান", "সংরক্ষণ")
        ),
        TechIconSpec(
            TechIconId.CLOUD_SYNC, TechIconCategory.NETWORK_CLOUD, "SYNC", TechIconMotion.SPIN_GEAR,
            listOf("সিঙ্ক", "sync", "ক্লাউড", "cloud", "গুগল ড্রাইভ", "drive", "রিস্টোর", "অটো সেভ")
        ),
        TechIconSpec(
            TechIconId.ZIP_FILE, TechIconCategory.NETWORK_CLOUD, "ZIP", TechIconMotion.BOUNCE_POP,
            listOf("জিপ", "zip", "rar", "কমপ্রেস", "compress", "আর্কাইভ", "বান্ডেল")
        ),
        TechIconSpec(
            TechIconId.PDF_DOC, TechIconCategory.NETWORK_CLOUD, "PDF", TechIconMotion.FLOAT_PULSE,
            listOf("পিডিএফ", "pdf", "ডকুমেন্ট", "document", "ডক", "doc", "ফাইল", "file", "ফর্ম", "কাগজ", "সনদ", "nid", "এনআইডি", "পাসপোর্ট")
        ),
        TechIconSpec(
            TechIconId.HYPERLINK, TechIconCategory.NETWORK_CLOUD, "LINK", TechIconMotion.FLIP_3D,
            listOf("লিংক", "link", "url", "ইউআরএল", "hyperlink", "কপি লিংক", "সাইট লিংক")
        ),
        TechIconSpec(
            TechIconId.QR_CODE, TechIconCategory.NETWORK_CLOUD, "QR", TechIconMotion.ROTATE_SCAN,
            listOf("কিউআর", "qr", "qr code", "কিউআর কোড", "স্ক্যান করে")
        ),
        TechIconSpec(
            TechIconId.BARCODE_SCAN, TechIconCategory.NETWORK_CLOUD, "SCAN", TechIconMotion.ROTATE_SCAN,
            listOf("বারকোড", "barcode", "কোড স্ক্যান", "scan", "পণ্য যাচাই")
        ),

        // ==================== 6. FINTECH, DIGITAL PAYMENT & CRYPTO ====================
        TechIconSpec(
            TechIconId.DIGITAL_WALLET, TechIconCategory.FINTECH_CRYPTO, "PAY", TechIconMotion.BOUNCE_POP,
            listOf("ওয়ালেট", "ওয়ালেট", "বিকাশ", "নগদ", "রকেট", "উপায়", "wallet", "bkash", "nagad", "rocket", "upay", "মোবাইল ব্যাংকিং", "mfs")
        ),
        TechIconSpec(
            TechIconId.SMART_CARD, TechIconCategory.FINTECH_CRYPTO, "CARD", TechIconMotion.FLIP_3D,
            listOf("ক্রেডিট কার্ড", "ডেবিট কার্ড", "কার্ড", "card", "visa", "mastercard", "এটিএম", "atm", "ব্যাংক কার্ড")
        ),
        TechIconSpec(
            TechIconId.PAYMENT_VERIFIED, TechIconCategory.FINTECH_CRYPTO, "PAID", TechIconMotion.BOUNCE_POP,
            listOf("পেমেন্ট সফল", "সঠিক", "ভেরিফাইড", "verified", "payment success", "paid", "কনফার্ম", "নিশ্চিত", "পাস", "জমা হয়েছে")
        ),
        TechIconSpec(
            TechIconId.CASHBACK, TechIconCategory.FINTECH_CRYPTO, "BACK", TechIconMotion.BOUNCE_POP,
            listOf("ক্যাশব্যাক", "cashback", "রিওয়ার্ড", "অফার", "ডিসকাউন্ট", "ছাড়", "বোনাস", "bonus", "উপহার")
        ),
        TechIconSpec(
            TechIconId.SEND_MONEY, TechIconCategory.FINTECH_CRYPTO, "SEND", TechIconMotion.ROCKET_GLIDE,
            listOf("সেন্ড মানি", "মানি ট্রান্সফার", "পাঠান", "ট্রান্সফার", "transfer", "send money", "রেমিট্যান্স", "remittance", "টাকা পাঠানো")
        ),
        TechIconSpec(
            TechIconId.DIGITAL_RECEIPT, TechIconCategory.FINTECH_CRYPTO, "BILL", TechIconMotion.FLOAT_PULSE,
            listOf("রিসিট", "রশিদ", "ইনভয়েস", "বিল", "চালান", "receipt", "invoice", "bill", "ফি", "fee", "মূল্য", "দাম", "৳", "টাকা")
        ),
        TechIconSpec(
            TechIconId.PAYMENT_GATEWAY, TechIconCategory.FINTECH_CRYPTO, "GATE", TechIconMotion.SHIELD_GLOW,
            listOf("পেমেন্ট গেটওয়ে", "gateway", "চেকআউট", "sslcommerz", "পেমেন্ট", "payment", "লেনদেন", "ব্যাংক", "bank")
        ),
        TechIconSpec(
            TechIconId.CRYPTO_COIN, TechIconCategory.FINTECH_CRYPTO, "BTC", TechIconMotion.FLIP_3D,
            listOf("বিটকয়েন", "ক্রিপ্টো", "কয়েন", "bitcoin", "btc", "crypto", "ethereum", "usdt", "coin", "ডলার", "dollar")
        ),
        TechIconSpec(
            TechIconId.BLOCKCHAIN_NODES, TechIconCategory.FINTECH_CRYPTO, "CHAIN", TechIconMotion.ROTATE_SCAN,
            listOf("ব্লকচেইন", "blockchain", "web3", "ওয়েব৩", "ডিসেন্ট্রালাইজড", "smart contract")
        ),
        TechIconSpec(
            TechIconId.NFT_TOKEN, TechIconCategory.FINTECH_CRYPTO, "NFT", TechIconMotion.FLIP_3D,
            listOf("এনএফটি", "nft", "টোকেন", "token", "ডিজিটাল আর্ট", "collectible")
        ),
        TechIconSpec(
            TechIconId.TRADING_GRAPH, TechIconCategory.FINTECH_CRYPTO, "TRADE", TechIconMotion.WAVE_BEAT,
            listOf("ট্রেডিং", "স্টক", "শেয়ার বাজার", "লাভ", "গ্রোথ", "trading", "stock", "profit", "growth", "আয়", "ইনকাম", "income", "বাজার")
        ),
        TechIconSpec(
            TechIconId.CANDLESTICK_CHART, TechIconCategory.FINTECH_CRYPTO, "CHART", TechIconMotion.WAVE_BEAT,
            listOf("ক্যান্ডেলস্টিক", "candlestick", "চার্ট", "chart", "ফরেক্স", "forex", "বিনিয়োগ", "invest", "investment", "রিটার্ন")
        ),

        // ==================== 7. CONTENT CREATION, SOCIAL MEDIA & VIDEO EDITING ====================
        TechIconSpec(
            TechIconId.VIDEO_PLAY_BTN, TechIconCategory.CONTENT_SOCIAL, "PLAY", TechIconMotion.BOUNCE_POP,
            listOf("ভিডিও", "video", "play", "ইউটিউব", "youtube", "রিলস", "reels", "শর্টস", "shorts", "টিকটক", "tiktok")
        ),
        TechIconSpec(
            TechIconId.VIDEO_TIMELINE, TechIconCategory.CONTENT_SOCIAL, "EDIT", TechIconMotion.WAVE_BEAT,
            listOf("টাইমলাইন", "এডিটিং", "এডিট", "timeline", "editing", "edit", "ক্যাপকাট", "capcut", "premiere", "স্লাইড")
        ),
        TechIconSpec(
            TechIconId.CUT_TRIM, TechIconCategory.CONTENT_SOCIAL, "CUT", TechIconMotion.ALERT_SHAKE,
            listOf("কাট", "ট্রিম", "কাঁচি", "cut", "trim", "split", "ক্রপ", "কেটে ফেলুন")
        ),
        TechIconSpec(
            TechIconId.AUDIO_WAVEFORM, TechIconCategory.CONTENT_SOCIAL, "WAV", TechIconMotion.WAVE_BEAT,
            listOf("ভয়েসওভার", "ওয়েবফর্ম", "ওয়েভফর্ম", "waveform", "অডিও", "audio", "voice", "sound", "সাউন্ড", "মিউজিক", "ভয়েস")
        ),
        TechIconSpec(
            TechIconId.VOLUME_CONTROL, TechIconCategory.CONTENT_SOCIAL, "VOL", TechIconMotion.WAVE_BEAT,
            listOf("ভলিউম", "মিউট", "আনমিউট", "volume", "mute", "speaker", "স্পিকার", "শব্দ", "কথা")
        ),
        TechIconSpec(
            TechIconId.BADGE_4K_HD, TechIconCategory.CONTENT_SOCIAL, "4K", TechIconMotion.SHIELD_GLOW,
            listOf("৪কে", "4k", "full hd", "1080p", "hd", "আল্ট্রা এইচডি", "কোয়ালিটি", "quality", "শার্প", "ক্লিয়ার")
        ),
        TechIconSpec(
            TechIconId.CHROMA_KEY, TechIconCategory.CONTENT_SOCIAL, "KEY", TechIconMotion.FLOAT_PULSE,
            listOf("গ্রিন স্ক্রিন", "ক্রোমা", "green screen", "chroma key", "ব্যাকগ্রাউন্ড রিমুভ", "bg remove")
        ),
        TechIconSpec(
            TechIconId.EXPORT_MP4, TechIconCategory.CONTENT_SOCIAL, "MP4", TechIconMotion.BOUNCE_POP,
            listOf("এক্সপোর্ট", "রেন্ডার", "export", "render", "mp4", "ভিডিও সেভ", "গ্যালারি", "gallery")
        ),
        TechIconSpec(
            TechIconId.SUBSCRIBE_BTN, TechIconCategory.CONTENT_SOCIAL, "SUB", TechIconMotion.BOUNCE_POP,
            listOf("সাবস্ক্রাইব", "subscribe", "চ্যানেল", "channel", "ফলো", "follow", "ফলোয়ার")
        ),
        TechIconSpec(
            TechIconId.LIKE_THUMB, TechIconCategory.CONTENT_SOCIAL, "LIKE", TechIconMotion.BOUNCE_POP,
            listOf("লাইক", "like", "ভালো লাগলে", "পছন্দ", "সাপোর্ট", "থাম্বস আপ", "thumb")
        ),
        TechIconSpec(
            TechIconId.LOVE_HEART, TechIconCategory.CONTENT_SOCIAL, "LOVE", TechIconMotion.BOUNCE_POP,
            listOf("লাভ", "ভালোবাসা", "হার্ট", "heart", "love", "রিঅ্যাক্ট", "পছন্দের", "ধন্যবাদ")
        ),
        TechIconSpec(
            TechIconId.COMMENT_BOX, TechIconCategory.CONTENT_SOCIAL, "CMT", TechIconMotion.BOUNCE_POP,
            listOf("কমেন্ট", "comment", "মতামত", "প্রশ্ন", "লিখুন", "রিভিউ", "review", "ফিডব্যাক")
        ),
        TechIconSpec(
            TechIconId.SHARE_ARROW, TechIconCategory.CONTENT_SOCIAL, "SHARE", TechIconMotion.ROCKET_GLIDE,
            listOf("শেয়ার", "share", "বন্ধুদের", "পাঠিয়ে দিন", "পোস্ট", "ভাইরাল করুন", "ছড়িয়ে দিন")
        ),
        TechIconSpec(
            TechIconId.TRENDING_FIRE, TechIconCategory.CONTENT_SOCIAL, "HOT", TechIconMotion.WAVE_BEAT,
            listOf("ভাইরাল", "ট্রেন্ডিং", "আগুন", "viral", "trending", "fire", "জনপ্রিয়", "ব্রেকিং", "সেরা", "হিট")
        ),
        TechIconSpec(
            TechIconId.ANALYTICS_GRAPH, TechIconCategory.CONTENT_SOCIAL, "VIEW", TechIconMotion.WAVE_BEAT,
            listOf("ভিউ", "ভিউজ", "রিচ", "অ্যানালিটিক্স", "analytics", "views", "reach", "স্ট্যাটস", "পরিসংখ্যান", "রিপোর্ট", "ফলাফল")
        ),
        TechIconSpec(
            TechIconId.MONETIZATION_DOLLAR, TechIconCategory.CONTENT_SOCIAL, "USD", TechIconMotion.FLIP_3D,
            listOf("মনিটাইজেশন", "monetization", "অ্যাডসেন্স", "adsense", "ইনকাম ডলার", "আয় করুন", "উপার্জন", "cpm", "rpm", "earn")
        ),

        // ==================== 8. SMART HOME, IoT & ELECTRIC VEHICLES ====================
        TechIconSpec(
            TechIconId.SMART_TV, TechIconCategory.IOT_EV_GREEN, "TV", TechIconMotion.FLOAT_PULSE,
            listOf("স্মার্ট টিভি", "টিভি", "smart tv", "television", "tv", "oled", "স্ক্রিন", "display", "ডিসপ্লে")
        ),
        TechIconSpec(
            TechIconId.CCTV_CAM, TechIconCategory.IOT_EV_GREEN, "CCTV", TechIconMotion.ROTATE_SCAN,
            listOf("সিসিটিভি", "cctv", "সিকিউরিটি ক্যামেরা", "নজরদারি", "surveillance", "ক্যামেরা মনিটর")
        ),
        TechIconSpec(
            TechIconId.SMART_LOCK, TechIconCategory.IOT_EV_GREEN, "DOOR", TechIconMotion.SHIELD_GLOW,
            listOf("স্মার্ট লক", "ডোর লক", "smart lock", "door lock", "স্মার্ট হোম", "smart home", "দরজা", "বাড়ি")
        ),
        TechIconSpec(
            TechIconId.ROBOT_VACUUM, TechIconCategory.IOT_EV_GREEN, "IOT", TechIconMotion.ROCKET_GLIDE,
            listOf("ভ্যাকুয়াম", "ক্লিনার", "robot vacuum", "পরিষ্কার", "আইওটি", "iot", "স্মার্ট ডিভাইস")
        ),
        TechIconSpec(
            TechIconId.SMART_BULB, TechIconCategory.IOT_EV_GREEN, "LED", TechIconMotion.FLOAT_PULSE,
            listOf("স্মার্ট বাল্ব", "বাল্ব", "লাইট", "আইডিয়া", "টিপস", "smart bulb", "light", "bulb", "idea", "tip", "led")
        ),
        TechIconSpec(
            TechIconId.THERMOSTAT, TechIconCategory.IOT_EV_GREEN, "TEMP", TechIconMotion.WAVE_BEAT,
            listOf("থার্মোস্ট্যাট", "তাপমাত্রা", "এসি", "গরম", "ঠান্ডা", "temperature", "thermostat", "ac", "আবহাওয়া", "weather")
        ),
        TechIconSpec(
            TechIconId.EV_CAR, TechIconCategory.IOT_EV_GREEN, "EV", TechIconMotion.ROCKET_GLIDE,
            listOf("ইলেকট্রিক কার", "ইভি", "গাড়ি", "টেসলা", "ev car", "electric car", "tesla", "car", "ev", "অটোমোবাইল")
        ),
        TechIconSpec(
            TechIconId.EV_CHARGER, TechIconCategory.IOT_EV_GREEN, "CHG", TechIconMotion.WAVE_BEAT,
            listOf("চার্জিং স্টেশন", "ইভি চার্জার", "ev charger", "charging station", "বিদ্যুৎ", "ইলেকট্রিক", "পাওয়ার")
        ),
        TechIconSpec(
            TechIconId.SOLAR_PANEL, TechIconCategory.IOT_EV_GREEN, "SUN", TechIconMotion.FLOAT_PULSE,
            listOf("সোলার", "সৌর", "solar", "solar panel", "সৌরবিদ্যুৎ", "নবায়নযোগ্য", "গ্রিন এনার্জি", "পরিবেশ", "সূর্য")
        ),
        TechIconSpec(
            TechIconId.WIND_TURBINE, TechIconCategory.IOT_EV_GREEN, "WIND", TechIconMotion.SPIN_GEAR,
            listOf("উইন্ড টারবাইন", "বায়ু বিদ্যুৎ", "বাতাস", "wind turbine", "wind power", "renewable")
        ),
        TechIconSpec(
            TechIconId.GPS_PIN, TechIconCategory.IOT_EV_GREEN, "GPS", TechIconMotion.BOUNCE_POP,
            listOf("জিপিএস", "ম্যাপ", "লোকেশন", "ঠিকানা", "রাস্তা", "gps", "map", "location", "navigation", "ঢাকা", "বাংলাদেশ")
        ),
        TechIconSpec(
            TechIconId.AUTOPILOT_WHEEL, TechIconCategory.IOT_EV_GREEN, "AUTO", TechIconMotion.SPIN_GEAR,
            listOf("অটোপাইলট", "সেল্ফ ড্রাইভিং", "স্টিয়ারিং", "autopilot", "self-driving", "ড্রাইভিং", "লাইসেন্স", "বিআরটিএ", "brta")
        )
    )

    private val byId: Map<TechIconId, TechIconSpec> = allSpecs.associateBy { it.id }

    fun get(id: TechIconId): TechIconSpec = byId.getValue(id)

    /**
     * Strong match for hero spotlight: returns null if no keyword truly hits the text,
     * preserving existing fallback visuals cleanly.
     */
    fun matchStrict(text: String): TechIconSpec? {
        val lower = text.lowercase()
        var best: TechIconSpec? = null
        var bestScore = 0
        for (spec in allSpecs) {
            val score = scoreText(lower, spec)
            if (score > bestScore) {
                bestScore = score
                best = spec
            }
        }
        return if (bestScore >= 2) best else null
    }

    /**
     * Always resolves a gorgeous premium boxed tech icon for each phrase box:
     * 1) Checks the exact phrase first (highest priority, prefers unused icon on same slide).
     * 2) Falls back to full slide context.
     * 3) If generic dialogue has no tech keyword, deterministically selects a sleek iconic badge.
     */
    fun matchBestForPhrase(
        phrase: String,
        slideContext: String,
        seed: Int,
        usedIds: Set<TechIconId> = emptySet()
    ): TechIconSpec {
        val phraseLower = phrase.lowercase()
        val ctxLower = slideContext.lowercase()

        // Pass 1: Direct phrase keyword match
        var bestPhrase: TechIconSpec? = null
        var bestPhraseScore = 0
        for (spec in allSpecs) {
            var score = scoreText(phraseLower, spec)
            if (score > 0 && spec.id !in usedIds) score += 2
            if (score > bestPhraseScore) {
                bestPhraseScore = score
                bestPhrase = spec
            }
        }
        if (bestPhrase != null && bestPhraseScore >= 2) return bestPhrase

        // Pass 2: Full slide context match (prefer unused icon so boxes show rich variety)
        var bestCtx: TechIconSpec? = null
        var bestCtxScore = 0
        for (spec in allSpecs) {
            var score = scoreText(ctxLower, spec)
            if (score > 0 && spec.id !in usedIds) score += 3
            if (score > bestCtxScore) {
                bestCtxScore = score
                bestCtx = spec
            }
        }
        if (bestCtx != null && bestCtxScore >= 2) return bestCtx

        // Pass 3: Curated premium universal fallback rotation for generic sentences
        val fallbacks = listOf(
            TechIconId.AI_MAGIC_WAND,
            TechIconId.CYBER_SHIELD,
            TechIconId.SMART_BULB,
            TechIconId.ANALYTICS_GRAPH,
            TechIconId.NOTIFICATION_BELL,
            TechIconId.AUTOMATION_GEAR,
            TechIconId.GLOBAL_WEB,
            TechIconId.TRENDING_FIRE
        )
        for (offset in fallbacks.indices) {
            val cand = fallbacks[(seed + offset).mod(fallbacks.size)]
            if (cand !in usedIds) return get(cand)
        }
        return get(fallbacks[seed.mod(fallbacks.size)])
    }

    private fun scoreText(lower: String, spec: TechIconSpec): Int {
        if (lower.isBlank()) return 0
        var score = 0
        for (kw in spec.keywords) {
            val k = kw.lowercase()
            if (k.length <= 2) {
                // Short ASCII tokens like "ai", "vr", "ar", "pc", "ev", "db", "qr" require word boundaries
                if (containsWordBoundary(lower, k)) {
                    score += 4
                }
            } else if (lower.contains(k)) {
                score += if (k.length >= 6 || k.contains(' ')) 5 else 3
            }
        }
        return score
    }

    private fun containsWordBoundary(text: String, token: String): Boolean {
        var idx = text.indexOf(token)
        while (idx >= 0) {
            val beforeOk = idx == 0 || !text[idx - 1].isLetterOrDigit()
            val end = idx + token.length
            val afterOk = end >= text.length || !text[end].isLetterOrDigit()
            if (beforeOk && afterOk) return true
            idx = text.indexOf(token, idx + 1)
        }
        return false
    }
}
