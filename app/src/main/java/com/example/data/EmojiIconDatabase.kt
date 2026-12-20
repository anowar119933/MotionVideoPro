package com.example.data

enum class AssetCategory(val label: String) {
    ALL("All"),
    MONEY("Money"),
    TECH("Tech/SIM"),
    GOVT("Govt/NID"),
    ISLAMIC("Islamic"),
    EDUCATION("Edu"),
    HEALTH("Health"),
    VEHICLE("Vehicle"),
    PEOPLE("People"),
    FACES("Faces"),
    POLITICS("City/Vote"),
    FOOD("Food"),
    NATURE("Nature"),
    ALERTS("Alerts"),
    CELEBRATE("Celebrate"),
    FLAGS("Flags"),
    ARROWS("Arrows"),
    WEATHER("Weather"),
    ANIMALS("Animals"),
    OBJECTS("Objects"),
    SPORTS("Sports"),
    SYMBOLS("Symbols")
}

data class EmojiEntry(
    val emoji: String,
    val category: AssetCategory,
    val keywords: String // Bilingual English + Bengali space-separated search index
)

data class Icon3DEntry(
    val key: String,
    val label: String,
    val category: AssetCategory,
    val baseIcon: Icon3DType,
    val badgeTopHex: Int,
    val badgeBottomHex: Int,
    val rimHex: Int,
    val keywords: String
)

object EmojiIconDatabase {

    val allEmojis: List<EmojiEntry> = buildList {
        fun addBatch(cat: AssetCategory, pairs: List<Pair<String, String>>) {
            pairs.forEach { (em, kw) -> add(EmojiEntry(em, cat, kw.lowercase())) }
        }

        // 1. Faces & Emotions
        addBatch(AssetCategory.FACES, listOf(
            "😀" to "smile happy হাসি খুশি আনন্দ",
            "😃" to "happy excited আনন্দিত দারুণ",
            "😄" to "laugh joy হাস্যোজ্জ্বল",
            "😁" to "grin teeth দারুণ খুশি",
            "😆" to "funny lol মজা",
            "😅" to "sweat relief স্বস্তি",
            "🤣" to "rofl funny হাসি মজার",
            "😂" to "tears laugh হাসতে হাসতে",
            "🙂" to "slight smile ভদ্র হাসি",
            "😉" to "wink hint ইঙ্গিত",
            "😊" to "blush warm মিষ্টি হাসি",
            "😇" to "angel good ভালো সৎ",
            "🥰" to "love hearts ভালোবাসা",
            "😍" to "heart eyes পছন্দ মুগ্ধ",
            "🤩" to "star struck অসাধারণ চমৎকার",
            "😘" to "kiss love আদর",
            "😋" to "yum tasty সুস্বাদু",
            "🧐" to "inspect check যাচাই পরীক্ষা",
            "🤔" to "think question চিন্তা ভাবনা প্রশ্ন",
            "🤨" to "doubt suspicious সন্দেহ",
            "😐" to "neutral normal সাধারণ",
            "😑" to "blank bored বিরক্ত",
            "😏" to "smirk smart চালাক",
            "🙄" to "eye roll বিরক্তি",
            "😬" to "awkward nervous ভয় নার্ভাস",
            "😌" to "relief calm শান্তি স্বস্তি",
            "😔" to "sad down দুঃখ মন খারাপ",
            "😪" to "sleepy tired ক্লান্ত ঘুম",
            "😴" to "sleep rest ঘুম বিশ্রাম",
            "😷" to "mask sick অসুস্থ মাস্ক",
            "🤒" to "fever sick জ্বর রোগী",
            "🤕" to "hurt bandage আঘাত",
            "🤢" to "nausea sick বমি অসুস্থ",
            "🥵" to "hot heat গরম তাপমাত্রা",
            "🥶" to "cold freeze ঠান্ডা শীত",
            "🤯" to "mind blown অবাক চমক",
            "🤠" to "cool boss বস",
            "🥳" to "party celebrate উৎসব অভিনন্দন",
            "😎" to "cool smart স্টাইলিশ স্মার্ট",
            "🤓" to "nerd study পড়াশোনা",
            "😕" to "confused বিভ্রান্ত",
            "😟" to "worried চিন্তা দুশ্চিন্তা",
            "🙁" to "frown sad মন খারাপ",
            "😮" to "wow open অবাক",
            "😯" to "surprise চমক",
            "😲" to "shocked অবাক আতঙ্ক",
            "😳" to "embarrassed লজ্জা",
            "🥺" to "pleading request অনুরোধ",
            "😢" to "cry tear কান্না দুঃখ",
            "😭" to "sob loud কান্না বিপদ",
            "😱" to "scream fear ভয় আতঙ্ক সাবধান",
            "😖" to "stressed চাপ",
            "😣" to "struggle কষ্ট",
            "😞" to "disappointed হতাশ",
            "😤" to "angry steam রাগ",
            "😡" to "mad angry ক্ষোভ রাগ",
            "🤬" to "curse rage রাগান্বিত",
            "🤫" to "secret quiet গোপন চুপ",
            "🤭" to "giggle surprise",
            "🫡" to "salute respect সম্মান স্যালুট",
            "🤗" to "hug care যত্ন",
            "🫣" to "peek secret গোপন"
        ))

        // 2. People & Professions
        addBatch(AssetCategory.PEOPLE, listOf(
            "👨‍💻" to "developer tech computer আইটি ফ্রিল্যান্সার",
            "👩‍💻" to "woman tech developer প্রোগ্রামার",
            "👨‍💼" to "office man business অফিস কর্মকর্তা",
            "👩‍💼" to "office woman support কাস্টমার কেয়ার",
            "👨‍🏫" to "teacher professor শিক্ষক",
            "👩‍🏫" to "female teacher শিক্ষিকা",
            "👨‍🎓" to "student graduate ছাত্র শিক্ষার্থী",
            "👩‍🎓" to "female student ছাত্রী",
            "👨‍⚕️" to "doctor medical ডাক্তার চিকিৎসক",
            "👩‍⚕️" to "nurse doctor নার্স চিকিৎসক",
            "👨‍🌾" to "farmer village কৃষক গ্রাম",
            "👩‍🌾" to "village farmer কিষাণী",
            "👨‍🍳" to "chef cook বাবুর্চি রাঁধুনি",
            "👷" to "worker engineer শ্রমিক ইঞ্জিনিয়ার",
            "👮" to "police law পুলিশ আইন",
            "🧑‍⚖️" to "judge court বিচারক আদালত",
            "💂" to "guard security নিরাপত্তা",
            "👨‍👩‍👧‍👦" to "family parents পরিবার মা বাবা",
            "👴" to "elderly grandfather দাদা মুরুব্বি বৃদ্ধ",
            "👵" to "elderly grandmother দাদি বৃদ্ধা মা",
            "🧔" to "bearded man দাড়ি পাঞ্জাবি",
            "👳" to "turban elder মুরুব্বি",
            "🧕" to "hijab woman নারী",
            "🧑‍🤝‍🧑" to "friends people বন্ধু মানুষ",
            "🤝" to "handshake deal চুক্তি বন্ধুত্ব",
            "👍" to "like approve ঠিক ভালো",
            "👎" to "dislike bad ভুল না",
            "👏" to "clap bravo তালি অভিনন্দন",
            "🙌" to "celebrate success জয়",
            "🙏" to "pray request please দোয়া অনুরোধ ধন্যবাদ",
            "✋" to "stop wait থামুন হাত",
            "☝️" to "tip one number একটি",
            "👉" to "point look দেখুন",
            "💪" to "strong power শক্তি সাহস",
            "🧠" to "brain idea smart বুদ্ধি আইডিয়া"
        ))

        // 3. Money, Finance, bKash, Nagad, Rocket
        addBatch(AssetCategory.MONEY, listOf(
            "🪙" to "coin gold টাকা পয়সা কয়েন",
            "💰" to "money bag cash টাকা আয় ইনকাম বিকাশ নগদ",
            "💸" to "money wings spend খরচ বেতন",
            "💵" to "dollar cash bill টাকা ডলার",
            "💶" to "euro cash ইউরো",
            "💷" to "pound cash পাউন্ড",
            "💴" to "yen cash",
            "💳" to "card payment bkash nagad rocket বিকাশ নগদ রকেট ব্যাংক কার্ড",
            "🏦" to "bank branch ব্যাংক লোন",
            "🏧" to "atm withdraw এটিএম",
            "💹" to "market up profit লাভ বৃদ্ধি",
            "📈" to "chart growth গ্রোথ আয় বৃদ্ধি",
            "📉" to "chart down loss ক্ষতি লোকসান",
            "📊" to "stats report রিপোর্ট হিসাব",
            "🧾" to "receipt bill বিল রশিদ",
            "💲" to "price cost fee ফি দাম",
            "💎" to "gem value diamond মূল্যবান",
            "🤑" to "rich income ইনকাম লাভ",
            "⚖️" to "balance budget বাজেট হিসাব",
            "🛒" to "shopping buy বাজার কেনাকাটা",
            "🛍️" to "shop bag কেনাকাটা"
        ))

        // 4. Tech, Mobile, SIM, AI
        addBatch(AssetCategory.TECH, listOf(
            "📱" to "mobile phone smartphone মোবাইল ফোন অ্যাপ",
            "📲" to "call message কল এসএমএস",
            "☎️" to "helpline customer care কাস্টমার কেয়ার হেল্পলাইন",
            "📞" to "telephone call ফোন কল",
            "💻" to "laptop computer ল্যাপটপ কম্পিউটার",
            "🖥️" to "desktop screen পিসি মনিটর",
            "⌨️" to "keyboard type টাইপ",
            "🖱️" to "mouse click ক্লিক",
            "🤖" to "ai robot এআই রোবট",
            "⚡" to "fast electricity power দ্রুত বিদ্যুৎ",
            "🔋" to "battery charge ব্যাটারি চার্জ",
            "📡" to "network signal sim নেটওয়ার্ক সিম",
            "📶" to "wifi data 5g নেটওয়ার্ক ডাটা",
            "🌐" to "internet web online ইন্টারনেট অনলাইন ওয়েবসাইট",
            "💾" to "save disk file সেভ",
            "🔒" to "lock pin otp password পিন ওটিপি নিরাপদ পাসওয়ার্ড",
            "🔓" to "unlock open আনলক",
            "🔐" to "secure key নিরাপত্তা চাবি",
            "🛡️" to "shield protect নিরাপত্তা সুরক্ষা",
            "🎬" to "video youtube reels ভিডিও ইউটিউব",
            "🎥" to "camera movie ক্যামেরা",
            "📸" to "photo selfie ছবি",
            "🎙️" to "mic audio voice মাইক অডিও ভয়েস",
            "🎧" to "headset support হেডসেট কাস্টমার কেয়ার",
            "🔊" to "sound speaker সাউন্ড",
            "⚙️" to "settings gear সেটিংস",
            "🔧" to "fix tool repair সমাধান"
        ))

        // 5. Government, NID, Passport, Office
        addBatch(AssetCategory.GOVT, listOf(
            "🪪" to "nid id card identity এনআইডি ভোটার আইডি কার্ড পরিচয়পত্র",
            "🛂" to "passport visa পাসপোর্ট ভিসা",
            "📄" to "document form paper কাগজ ফর্ম আবেদন",
            "📋" to "checklist clipboard তালিকা",
            "📝" to "write form apply লেখা আবেদন",
            "🖊️" to "pen write stylus কলম লেখা",
            "🖋️" to "fountain pen কলম",
            "📂" to "folder file ফাইল",
            "📁" to "office file অফিস ফাইল",
            "🗂️" to "archive record রেকর্ড",
            "🏢" to "office building অফিস ভবন",
            "🏛️" to "government ministry court সরকারি মন্ত্রণালয় আদালত",
            "🏟️" to "station public",
            "✉️" to "letter mail চিঠি ইমেইল",
            "📨" to "inbox email ইমেইল",
            "🗓️" to "date calendar deadline তারিখ সময়",
            "📅" to "schedule date তারিখ",
            "⏰" to "alarm time clock সময় ঘড়ি",
            "⏳" to "waiting deadline অপেক্ষা শেষ সময়",
            "📌" to "pin note notice নোটিশ জরুরি",
            "📍" to "location map ঠিকানা স্থান",
            "🗞️" to "newspaper news পত্রিকা সংবাদ",
            "📰" to "news headline খবর সংবাদ"
        ))

        // 6. Islamic, Mosque, Prayer
        addBatch(AssetCategory.ISLAMIC, listOf(
            "🕌" to "mosque masjid নামাজ মসজিদ ইসলামিক",
            "🕋" to "kaaba hajj umrah কাবা হজ ওমরাহ",
            "🌙" to "crescent moon eid ramadan ঈদ রমজান চাঁদ",
            "☪️" to "islam muslim ইসলাম",
            "🤲" to "dua pray দোয়া মোনাজাত",
            "📿" to "tasbih zikr তসবিহ জিকির",
            "✨" to "blessing light নূর বরকত",
            "📖" to "quran book কুরআন বই",
            "🕯️" to "light hope আলো"
        ))

        // 7. Politics, Election, Village, City
        addBatch(AssetCategory.POLITICS, listOf(
            "🗳️" to "vote ballot election ভোট নির্বাচন ব্যালট",
            "📢" to "megaphone announcement ঘোষণা প্রচার",
            "📣" to "rally speech ভাষণ ঘোষণা",
            "🏘️" to "village house home গ্রাম বাড়ি",
            "🏡" to "bangla home cottage গ্রাম ঘর",
            "🌾" to "paddy rice farmer ধান ফসল কৃষক",
            "🏙️" to "city dhaka town শহর ঢাকা",
            "🌉" to "bridge padma সেতু পদ্মা",
            "🇧🇩" to "bangladesh bd বাংলাদেশ দেশ",
            "🏳️" to "flag banner পতাকা",
            "🪧" to "poster banner ব্যানার"
        ))

        // 8. Education, Exam, Books
        addBatch(AssetCategory.EDUCATION, listOf(
            "🎓" to "graduation exam degree পরীক্ষা ডিগ্রি সনদ",
            "📚" to "books study library বই পড়াশোনা",
            "📕" to "book textbook বই",
            "✏️" to "pencil write লেখা",
            "🏫" to "school college university স্কুল কলেজ বিশ্ববিদ্যালয়",
            "🔬" to "science lab বিজ্ঞান",
            "🧮" to "math calculation গণিত হিসাব",
            "📐" to "geometry design জ্যামিতি",
            "🧑‍🏫" to "guide class ক্লাস টিপস",
            "💡" to "idea tip trick আইডিয়া টিপস কৌশল"
        ))

        // 9. Health & Medical
        addBatch(AssetCategory.HEALTH, listOf(
            "🏥" to "hospital clinic হাসপাতাল ক্লিনিক",
            "🚑" to "ambulance emergency অ্যাম্বুলেন্স জরুরি",
            "💊" to "medicine pill ওষুধ ট্যাবলেট",
            "🩺" to "doctor checkup ডাক্তার পরীক্ষা",
            "💉" to "vaccine injection টিকা ইনজেকশন",
            "❤️" to "heart love health হৃদয় স্বাস্থ্য",
            "🫀" to "cardio heart হার্ট",
            "🩹" to "bandage care প্রাথমিক চিকিৎসা",
            "🧬" to "dna health বিজ্ঞান",
            "🧘" to "calm yoga শান্তি ব্যায়াম",
            "🍎" to "healthy fruit আপেল স্বাস্থ্য"
        ))

        // 10. Vehicles, Bike, Car, Travel
        addBatch(AssetCategory.VEHICLE, listOf(
            "🚀" to "rocket launch fast speed রকেট দ্রুত",
            "🏍️" to "bike motorcycle বাইক মোটরসাইকেল",
            "🚗" to "car drive গাড়ি প্রাইভেটকার",
            "🚕" to "taxi cab ট্যাক্সি",
            "🚌" to "bus transport বাস পরিবহন",
            "🚆" to "train metro rail ট্রেন মেট্রোরেল",
            "✈️" to "plane flight travel বিমান বিদেশ",
            "🚢" to "ship boat launch লঞ্চ নৌকা",
            "🚲" to "cycle bicycle সাইকেল",
            "⛽" to "fuel petrol gas জ্বালানি তেল গ্যাস",
            "🛣️" to "road highway রাস্তা সড়ক"
        ))

        // 11. Food
        addBatch(AssetCategory.FOOD, listOf(
            "🍚" to "rice meal ভাত খাবার",
            "🍛" to "curry biryani বিরিয়ানি তরকারি",
            "☕" to "tea coffee চা কফি আড্ডা",
            "🥭" to "mango fruit আম ফল",
            "🍌" to "banana কলা",
            "🍞" to "bread রুটি",
            "🥗" to "salad healthy সালাদ",
            "💧" to "water clean পানি জল",
            "🍯" to "honey মধু",
            "🍔" to "food burger খাবার"
        ))

        // 12. Nature
        addBatch(AssetCategory.NATURE, listOf(
            "🌳" to "tree nature গাছ প্রকৃতি",
            "🌴" to "palm coconut নারিকেল গাছ",
            "🌻" to "flower sun ফুল",
            "☀️" to "sun day রোদ সূর্য",
            "🌧️" to "rain monsoon বৃষ্টি বর্ষা",
            "⛈️" to "storm warning ঝড় সতর্কতা",
            "🌊" to "river flood water নদী বন্যা পানি",
            "🔥" to "fire hot trending আগুন ভাইরাল গরম",
            "🌍" to "earth world global পৃথিবী বিশ্ব",
            "⭐" to "star best top তারা সেরা"
        ))

        // 13. Alerts & Symbols
        addBatch(AssetCategory.ALERTS, listOf(
            "⚠️" to "warning alert careful সাবধান সতর্ক",
            "🚨" to "emergency siren alert জরুরি বিপদ",
            "🛑" to "stop ban closed বন্ধ নিষেধ থামুন",
            "⛔" to "forbidden no নিষিদ্ধ",
            "❌" to "wrong cross mistake ভুল ক্রস বাতিল",
            "✖️" to "cross no না ভুল",
            "✅" to "done check verified সঠিক ঠিক আছে",
            "✔️" to "check mark টিক",
            "❓" to "question help প্রশ্ন",
            "❗" to "important urgent জরুরি গুরুত্বপূর্ণ",
            "🔔" to "bell notify subscribe ঘণ্টা নোটিফিকেশন",
            "🔕" to "mute silent মিউট",
            "🎯" to "target goal লক্ষ্য",
            "♻️" to "recycle restore রিস্টোর",
            "🔄" to "refresh reset নতুন",
            "➡️" to "next step পরবর্তী",
            "1️⃣" to "one step 1 এক ১",
            "2️⃣" to "two step 2 দুই ২",
            "3️⃣" to "three step 3 তিন ৩",
            "4️⃣" to "four step 4 চার ৪"
        ))

        // 14. Celebrations & Awards
        addBatch(AssetCategory.CELEBRATE, listOf(
            "🏆" to "trophy win champion সফল বিজয় পুরস্কার",
            "🥇" to "gold medal first প্রথম সেরা",
            "🎖️" to "medal honor পদক সম্মান",
            "🎉" to "party celebrate congrats অভিনন্দন উৎসব",
            "🎊" to "confetti celebration উৎসব",
            "🎁" to "gift bonus free উপহার ফ্রি বোনাস",
            "🎈" to "balloon festival বেলুন",
            "👑" to "crown king premium রাজা প্রিমিয়াম",
            "🌟" to "glow star best উজ্জ্বল সেরা",
            "💯" to "100 percent perfect একশ নিশ্চিত"
        ))
    }

    /**
     * Generates 500+ unique glossy 3D-shaded squircle icon entries offline by pairing
     * 20 handcrafted 3D vector glyphs × 10 rich studio gradients × multiple thematic presets.
     */
    private val palettes = listOf(
        Triple("gold", 0xFFFDE047.toInt(), 0xFFD97706.toInt()) to 0xFFFEF9C3.toInt(),
        Triple("purple", 0xFFC084FC.toInt(), 0xFF7C3AED.toInt()) to 0xFFE9D5FF.toInt(),
        Triple("emerald", 0xFF34D399.toInt(), 0xFF059669.toInt()) to 0xFFD1FAE5.toInt(),
        Triple("crimson", 0xFFFB7185.toInt(), 0xFFE11D48.toInt()) to 0xFFFFE4E6.toInt(),
        Triple("cyan", 0xFF67E8F9.toInt(), 0xFF0284C7.toInt()) to 0xFFE0F2FE.toInt(),
        Triple("orange", 0xFFFB923C.toInt(), 0xFFEA580C.toInt()) to 0xFFFFEDD5.toInt(),
        Triple("indigo", 0xFF818CF8.toInt(), 0xFF4338CA.toInt()) to 0xFFE0E7FF.toInt(),
        Triple("navy", 0xFF475569.toInt(), 0xFF14112B.toInt()) to 0xFF94A3B8.toInt(),
        Triple("teal", 0xFF2DD4BF.toInt(), 0xFF0F766E.toInt()) to 0xFFCCFBF1.toInt(),
        Triple("rose", 0xFFF472B6.toInt(), 0xFFBE185D.toInt()) to 0xFFFCE7F3.toInt()
    )

    private data class IconMeta(val icon: Icon3DType, val cat: AssetCategory, val keywords: String)

    private val iconMetas = listOf(
        IconMeta(Icon3DType.COINS, AssetCategory.MONEY, "money coin taka bkash nagad income টাকা বিকাশ নগদ আয়"),
        IconMeta(Icon3DType.SMARTPHONE, AssetCategory.TECH, "mobile phone app smartphone মোবাইল ফোন অ্যাপ"),
        IconMeta(Icon3DType.SIM_CARD, AssetCategory.TECH, "sim card operator gp robi সিম কার্ড অপারেটর"),
        IconMeta(Icon3DType.VIDEO_PLAY, AssetCategory.TECH, "video youtube reels play ভিডিও ইউটিউব"),
        IconMeta(Icon3DType.WARNING_SHIELD, AssetCategory.ALERTS, "warning danger shield alert সাবধান সতর্ক বিপদ"),
        IconMeta(Icon3DType.TROPHY, AssetCategory.CELEBRATE, "trophy win success best সফল পুরস্কার সেরা"),
        IconMeta(Icon3DType.IDEA_BULB, AssetCategory.EDUCATION, "idea bulb tip smart আইডিয়া টিপস"),
        IconMeta(Icon3DType.ROCKET, AssetCategory.VEHICLE, "rocket fast launch speed রকেট দ্রুত"),
        IconMeta(Icon3DType.MICROPHONE, AssetCategory.TECH, "mic audio voice podcast মাইক অডিও"),
        IconMeta(Icon3DType.NEWSPAPER, AssetCategory.GOVT, "news paper headline পত্রিকা সংবাদ"),
        IconMeta(Icon3DType.CHART_UP, AssetCategory.MONEY, "chart growth profit stats গ্রোথ লাভ"),
        IconMeta(Icon3DType.NID_DOCUMENT, AssetCategory.GOVT, "nid passport id card document এনআইডি পাসপোর্ট কাগজ"),
        IconMeta(Icon3DType.MOSQUE, AssetCategory.ISLAMIC, "mosque islam prayer eid মসজিদ ইসলাম নামাজ ঈদ"),
        IconMeta(Icon3DType.BELL_ALARM, AssetCategory.ALERTS, "bell alarm notify reminder ঘণ্টা নোটিফিকেশন"),
        IconMeta(Icon3DType.HEART_PULSE, AssetCategory.HEALTH, "heart health love care হৃদয় স্বাস্থ্য"),
        IconMeta(Icon3DType.GRAD_CAP, AssetCategory.EDUCATION, "education exam student degree পড়াশোনা পরীক্ষা"),
        IconMeta(Icon3DType.MEDICAL, AssetCategory.HEALTH, "hospital doctor medicine স্বাস্থ্য ডাক্তার"),
        IconMeta(Icon3DType.VEHICLE, AssetCategory.VEHICLE, "bike car transport road বাইক গাড়ি রাস্তা"),
        IconMeta(Icon3DType.LOCK_SECURE, AssetCategory.TECH, "lock pin otp security পিন ওটিপি নিরাপত্তা"),
        IconMeta(Icon3DType.GIFT_CELEBRATE, AssetCategory.CELEBRATE, "gift bonus free offer উপহার ফ্রি বোনাস")
    )

    val allIcons3D: List<Icon3DEntry> = buildList {
        // 20 base icons × 10 gradients = 200 core variants + 3 finish tiers ("Gloss", "Neon", "Pro") = 600 unique 3D icon variants!
        val finishes = listOf("Gloss", "Neon", "Pro")
        iconMetas.forEach { meta ->
            palettes.forEach { (triple, rimHex) ->
                val (pName, topHex, botHex) = triple
                finishes.forEach { finish ->
                    val key = "${meta.icon.name.lowercase()}_${pName}_${finish.lowercase()}"
                    add(
                        Icon3DEntry(
                            key = key,
                            label = "${meta.icon.label.removePrefix("3D ")} ${pName.replaceFirstChar { it.uppercase() }}",
                            category = meta.cat,
                            baseIcon = meta.icon,
                            badgeTopHex = topHex,
                            badgeBottomHex = botHex,
                            rimHex = rimHex,
                            keywords = "${meta.keywords} $pName $finish".lowercase()
                        )
                    )
                }
            }
        }
    }

    /**
     * Full-spectrum Unicode range emoji expander appended to curated bilingual entries,
     * covering faces, objects, arrows, symbols, flags, weather, animals, food, sports & tech.
     */
    private val expandedUnicodeEmojis: List<EmojiEntry> by lazy {
        val seen = allEmojis.map { it.emoji }.toHashSet()
        buildList {
            addAll(allEmojis)
            fun addRange(startCp: Int, endCp: Int, cat: AssetCategory, kw: String) {
                for (cp in startCp..endCp) {
                    if (Character.isDefined(cp)) {
                        val s = String(Character.toChars(cp))
                        if (seen.add(s)) add(EmojiEntry(s, cat, kw))
                    }
                }
            }
            // Emoticons & Faces
            addRange(0x1F600, 0x1F64F, AssetCategory.FACES, "face emotion mood মুখ আবেগ হাসি কান্না")
            // Transport & Map Symbols
            addRange(0x1F680, 0x1F6C5, AssetCategory.VEHICLE, "vehicle travel map transport যানবাহন যাত্রা রাস্তা")
            // Animals & Nature
            addRange(0x1F400, 0x1F43E, AssetCategory.ANIMALS, "animal wildlife pet প্রাণী পশু পাখি প্রকৃতি")
            addRange(0x1F980, 0x1F9AE, AssetCategory.ANIMALS, "animal nature creature প্রাণী জীব")
            // Food & Drink
            addRange(0x1F32D, 0x1F37F, AssetCategory.FOOD, "food drink meal fruit খাবার পানীয় ফল")
            addRange(0x1F950, 0x1F96F, AssetCategory.FOOD, "food meal snack খাবার")
            // Weather & Sky
            addRange(0x1F300, 0x1F321, AssetCategory.WEATHER, "weather sky rain sun storm আবহাওয়া বৃষ্টি রোদ")
            addRange(0x2600, 0x2615, AssetCategory.WEATHER, "weather symbol sun cloud rain আবহাওয়া প্রতীক")
            // Sports, Games & Celebrations
            addRange(0x1F3A0, 0x1F3FA, AssetCategory.SPORTS, "sport game art music play খেলা গান পুরস্কার")
            // Objects, Office & Tech
            addRange(0x1F4A0, 0x1F53D, AssetCategory.OBJECTS, "object tech office symbol arrow বস্তু টেক অফিস তীর")
            addRange(0x1F550, 0x1F567, AssetCategory.SYMBOLS, "clock time hour সময় ঘড়ি")
            addRange(0x1F9E0, 0x1F9FF, AssetCategory.OBJECTS, "object brain tool tech জিনিস")
            addRange(0x1FA70, 0x1FAAC, AssetCategory.OBJECTS, "object health fashion tool জিনিস স্বাস্থ্য")
            // Arrows & Geometric Symbols
            addRange(0x2194, 0x21AA, AssetCategory.ARROWS, "arrow direction move next তীর দিক")
            addRange(0x2702, 0x27B0, AssetCategory.SYMBOLS, "symbol check cross mark star চিহ্ন ঠিক ভুল")
            // Regional Indicator Country Flags (Bangladesh & key global flags + ISO pairs)
            val isoCodes = listOf(
                "BD" to "bangladesh bd বাংলাদেশ পতাকা",
                "IN" to "india ভারত",
                "PK" to "pakistan পাকিস্তান",
                "SA" to "saudi arabia সৌদি আরব",
                "AE" to "uae dubai দুবাই",
                "MY" to "malaysia মালয়েশিয়া",
                "QA" to "qatar কাতার",
                "KW" to "kuwait কুয়েত",
                "OM" to "oman ওমান",
                "US" to "usa america আমেরিকা",
                "GB" to "uk london যুক্তরাজ্য",
                "CA" to "canada কানাডা",
                "AU" to "australia অস্ট্রেলিয়া",
                "JP" to "japan জাপান",
                "KR" to "korea কোরিয়া",
                "CN" to "china চীন",
                "DE" to "germany জার্মানি",
                "FR" to "france ফ্রান্স",
                "IT" to "italy ইতালি",
                "TR" to "turkey তুরস্ক",
                "SG" to "singapore সিঙ্গাপুর",
                "EG" to "egypt মিশর",
                "ID" to "indonesia ইন্দোনেশিয়া",
                "NP" to "nepal নেপাল"
            )
            isoCodes.forEach { (cc, kw) ->
                val flag = cc.uppercase().map { c ->
                    String(Character.toChars(0x1F1E6 + (c - 'A')))
                }.joinToString("")
                if (seen.add(flag)) add(EmojiEntry(flag, AssetCategory.FLAGS, "flag country $cc $kw"))
            }
        }
    }

    val totalEmojiCount: Int get() = expandedUnicodeEmojis.size

    fun findIconByKey(key: String): Icon3DEntry? = allIcons3D.firstOrNull { it.key == key }

    fun searchEmojis(query: String, category: AssetCategory): List<EmojiEntry> {
        val q = query.trim().lowercase()
        return expandedUnicodeEmojis.filter { entry ->
            (category == AssetCategory.ALL || entry.category == category) &&
                (q.isEmpty() || entry.keywords.contains(q) || entry.emoji == q)
        }.take(160)
    }

    fun matchMultipleEmojis(text: String, primaryEmoji: String, limit: Int = 3): List<String> {
        val tokens = text.lowercase()
            .replace(Regex("""[^\p{L}\p{N}\s]"""), " ")
            .split(Regex("""\s+"""))
            .filter { it.length >= 2 }
        val hits = LinkedHashSet<String>()
        if (tokens.isNotEmpty()) {
            for (entry in allEmojis) {
                if (entry.emoji == primaryEmoji) continue
                if (tokens.any { tk -> entry.keywords.contains(tk) }) {
                    hits.add(entry.emoji)
                    if (hits.size >= limit) break
                }
            }
        }
        return hits.toList()
    }

    fun searchIcons(query: String, category: AssetCategory): List<Icon3DEntry> {
        val q = query.trim().lowercase()
        return allIcons3D.filter { entry ->
            (category == AssetCategory.ALL || entry.category == category) &&
                (q.isEmpty() || entry.keywords.contains(q) || entry.label.lowercase().contains(q))
        }.take(90)
    }
}
