package com.example.data

/**
 * Offline Universal Unicode Emoji Dictionary covering ALL 13 categories plus deep
 * Bengali & English keyword matching for Animals, Birds, Insects, Aquatic/Reptiles,
 * Fruits, Flowers, Transport, Politics, Finance & Emotions.
 */
object UniversalAssetCatalog {

    data class EmojiCategory(
        val id: String,
        val title: String,
        val emojis: List<String>
    )

    val ALL_CATEGORIES: List<EmojiCategory> = listOf(
        EmojiCategory("smileys", "Smileys & Emotions", listOf("😀","😂","🤣","😊","😍","🥰","😎","😢","😭","😡","🤬","😱","🤯","🤔","😴","🥳","😇","🥺","😤","🤗","🤫","🤮","🤧","🥴")),
        EmojiCategory("hands", "Hands & Gestures", listOf("👍","👎","👏","🙌","🙏","🤝","✌️","🤞","🤟","👌","🤌","💪","👉","👈","👆","👇","✊","👊","🤚","👋","🫶","✍️")),
        EmojiCategory("people", "People & Family", listOf("👨‍👩‍👧‍👦","👨","👩","👴","👵","👶","🧒","👦","👧","👰","🤵","👮","💂","🧑‍⚕️","🧑‍🏫","🧑‍🎓","🧑‍🌾","🧑‍💻","🧑‍🔧","🧑‍🍳","🧑‍🚒","🧑‍✈️","🧑‍⚖️","🧕","🧔","👷","🕵️","🤴","👸","🦸","🦹")),
        EmojiCategory("animals", "Animals, Birds & Insects", listOf("🐄","🐐","🐑","🐃","🐎","🫏","🐪","🐕","🐈","🐇","🐅","🦁","🐘","🐻","🐆","🐺","🦊","🦌","🐒","🦍","🦒","🦓","🦏","🦛","🦘","🐗","🐿️","🐀","🦇","🐟","🐠","🦐","🐋","🐬","🦈","🐊","🐢","🦀","🐸","🐍","🦎","🦋","🐝","🐜","🦟","🪰","🪳","🦗","🕷️","🐌","🐦","🦅","🦆","🦢","🐔","🐓","🦚","🦉","🕊️","🦜","🐧","🦩","🪶")),
        EmojiCategory("nature", "Nature, Plants & Flowers", listOf("🌺","🌹","🌷","🌸","💐","🌻","🌼","🪷","🌿","☘️","🍀","🌴","🌳","🌲","🌾","🌱","🍁","🍂","🍃","🌊","☀️","🌙","⭐","🌈","🔥","💧","⚡","❄️","🌧️")),
        EmojiCategory("food", "Fruits, Food & Drinks", listOf("🥭","🍌","🍉","🍈","🍇","🍓","🍍","🥥","🍋","🍊","🍎","🍏","🍐","🍑","🍒","🥝","🍅","🌶️","🍚","🍛","🍞","🥗","🍗","🍖","🐟","🥚","🥛","☕","🍵","🥤","🧃","🍯","🎂","🍰")),
        EmojiCategory("travel", "Vehicles & Places", listOf("🚲","🛵","🏍️","🛺","🚗","🚕","🚙","🚌","🚎","🚐","🚑","🚒","POLICE","🚓","🚚","🚛","🚜","🚂","🚆","🚇","✈️","🛩️","🚁","🚀","🛸","🪂","🎈","🛶","⛵","🚤","🛥️","🛳️","⛴️","🚢","SUB","🏠","🏡","🏢","🏫","🏥","🏦","🏪","🏬","🏭","🕌","⛪","🛕","🏟️","🌉","🛣️")),
        EmojiCategory("money", "Money & Business", listOf("💰","💸","💵","💶","💷","💳","🪙","🏦","📈","📉","📊","💼","🧾","📋","📝","📌","📍","✅","❌","💎","🏷️","🛒","🛍️")),
        EmojiCategory("tech", "Tech & Media", listOf("📱","📲","💻","🖥️","⌨️","🖱️","🖨️","📷","📹","🎥","🎬","🎙️","🎧","📻","📺","📡","🔋","🔌","💡","🔒","🔓","🔑","🤖","⚙️","🌐","📶","✉️","📧")),
        EmojiCategory("sports", "Sports & Awards", listOf("🏏","⚽","🏀","🏐","🎾","🏸","🏓","🏃","🏊","🚴","🏋️","🏆","🥇","🥈","🥉","🎖️","🏅","🎯","🎮","🎤","🎶","🎸","🥁","🎉","🎊","🎁")),
        EmojiCategory("hearts", "Hearts & Love", listOf("❤️","🧡","💛","💚","💙","💜","🖤","🤍","💖","💗","💓","💞","💕","💘","💝","💔","❤️‍🔥","❣️","💟")),
        EmojiCategory("symbols", "Alerts & Symbols", listOf("⚠️","🚨","⛔","🚫","❗","❓","‼️","⁉️","✅","☑️","✔️","❌","❎","➡️","⬅️","⬆️","⬇️","↗️","🔄","🔔","🔕","📢","📣","🛡️","⚖️","🗳️","📜","🆕","🔥","💯","⭐","✨")),
        EmojiCategory("flags", "World Flags", listOf("🇧🇩","🇮🇳","🇵🇰","🇸🇦","🇦🇪","🇶🇦","🇴🇲","🇰🇼","🇲🇾","🇸🇬","🇬🇧","🇺🇸","🇨🇦","🇦🇺","🇯🇵","🇨🇳","🇰🇷","🇩🇪","🇫🇷","🇮🇹","🇪🇸","🇹🇷","🇪🇬","🇧🇷","🇦🇷","🏳️","🏴"))
    ).map { cat ->
        // Remove accidental text placeholders if any
        cat.copy(emojis = cat.emojis.filter { it.length <= 12 && it.none { c -> c in 'A'..'Z' } })
    }

    private val keywordEmojiMap: List<Pair<List<String>, String>> = listOf(
        // Domestic Animals
        listOf("গরু", "cow", "গাভী") to "🐄",
        listOf("ছাগল", "goat") to "🐐",
        listOf("ভেড়া", "ভেড়া", "sheep") to "🐑",
        listOf("মহিষ", "buffalo") to "🐃",
        listOf("ঘোড়া", "ঘোড়া", "horse") to "🐎",
        listOf("গাধা", "donkey") to "🫏",
        listOf("উট", "camel") to "🐪",
        listOf("কুকুর", "dog") to "🐕",
        listOf("বিড়াল", "বিড়াল", "cat") to "🐈",
        listOf("খরগোশ", "rabbit") to "🐇",
        // Wild Animals
        listOf("বাঘ", "tiger", "রয়েল বেঙ্গল") to "🐅",
        listOf("সিংহ", "lion") to "🦁",
        listOf("হাতি", "elephant") to "🐘",
        listOf("ভাল্লুক", "bear") to "🐻",
        listOf("চিতাবাঘ", "leopard") to "🐆",
        listOf("নেকড়ে", "wolf") to "🐺",
        listOf("শিয়াল", "fox") to "🦊",
        listOf("হরিণ", "deer") to "🦌",
        listOf("বানর", "monkey", "gorilla") to "🐒",
        listOf("জিরাফ", "giraffe") to "🦒",
        listOf("জেব্রা", "zebra") to "🦓",
        listOf("গণ্ডার", "rhino") to "🦏",
        listOf("জলহস্তী", "hippo") to "🦛",
        listOf("ক্যাঙ্গারু", "kangaroo") to "🦘",
        listOf("ইঁদুর", "rat") to "🐀",
        listOf("বাদুড়", "bat") to "🦇",
        // Aquatic & Reptiles
        listOf("ইলিশ", "রুই", "কাতলা", "মাছ", "বোয়াল", "fish") to "🐟",
        listOf("চিংড়ি", "চিংড়ি", "shrimp") to "🦐",
        listOf("তিমি", "whale") to "🐋",
        listOf("ডলফিন", "dolphin") to "🐬",
        listOf("হাঙ্গর", "shark") to "🦈",
        listOf("কুমির", "crocodile") to "🐊",
        listOf("কচ্ছপ", "turtle") to "🐢",
        listOf("কাঁকড়া", "crab") to "🦀",
        listOf("ব্যাঙ", "frog") to "🐸",
        listOf("সাপ", "অজগর", "গোখরা", "snake", "cobra") to "🐍",
        listOf("টিকটিকি", "গিরগিটি", "lizard") to "🦎",
        // Insects
        listOf("প্রজাপতি", "butterfly") to "🦋",
        listOf("মৌমাছি", "bee") to "🐝",
        listOf("পিঁপড়া", "ant") to "🐜",
        listOf("মশা", "mosquito", "ডেঙ্গু") to "🦟",
        listOf("মাছি", "fly") to "🪰",
        listOf("তেলাপোকা", "cockroach") to "🪳",
        listOf("ফড়িং", "grasshopper") to "🦗",
        listOf("মাকড়সা", "spider") to "🕷️",
        listOf("শামুক", "snail") to "🐌",
        // Birds
        listOf("দোয়েল", "শালিক", "চড়ুই", "কাক", "কোকিল", "পাখি", "বাবুই", "টুনটুনি", "bird") to "🐦",
        listOf("মাছরাঙা", "বক", "টিয়া", "টিয়া", "parrot") to "🦜",
        listOf("কবুতর", "ঘুঘু", "pigeon", "dove") to "🕊️",
        listOf("পেঁচা", "owl") to "🦉",
        listOf("ঈগল", "চিল", "শকুন", "eagle", "hawk") to "🦅",
        listOf("হাঁস", "duck") to "🦆",
        listOf("রাজহাঁস", "swan") to "🦢",
        listOf("মুরগি", "মোরগ", "chicken", "rooster") to "🐓",
        listOf("ময়ূর", "ময়ূর", "peacock") to "🦚",
        listOf("পেঙ্গুইন", "penguin") to "🐧",
        // Fruits
        listOf("আম", "mango") to "🥭",
        listOf("কাঁঠাল", "jackfruit", "তরমুজ", "watermelon") to "🍉",
        listOf("কলা", "banana") to "🍌",
        listOf("আনারস", "pineapple") to "🍍",
        listOf("নারকেল", "ডাব", "coconut") to "🥥",
        listOf("লেবু", "lemon") to "🍋",
        listOf("কমলা", "orange") to "🍊",
        listOf("আপেল", "apple") to "🍎",
        listOf("আঙ্গুর", "grapes") to "🍇",
        listOf("স্ট্রবেরি", "strawberry") to "🍓",
        listOf("কিউই", "kiwi") to "🥝",
        listOf("চেরি", "cherry") to "🍒",
        // Flowers
        listOf("শাপলা", "পদ্ম", "water lily", "lotus") to "🪷",
        listOf("গোলাপ", "rose") to "🌹",
        listOf("জবা", "hibiscus") to "🌺",
        listOf("সূর্যমুখী", "গাঁদা", "sunflower", "marigold") to "🌻",
        listOf("টিউলিপ", "tulip") to "🌷",
        listOf("ফুল", "বকুল", "পলাশ", "শিমুল", "শিউলি", "কদম", "flower", "কাশফুল") to "🌸",
        // Politics & Events
        listOf("জনসভা", "সমাবেশ", "মিছিল", "মাইক", "ভাষণ", "rally", "meeting", "slogan") to "📢",
        listOf("ভোট", "নির্বাচন", "ভোটকেন্দ্র", "ব্যালট", "election", "vote", "ballot") to "🗳️",
        listOf("বিজয়", "জয়", "জিত", "চ্যাম্পিয়ন", "পুরস্কার", "victory", "win", "trophy") to "🏆",
        // Moods / Actions
        listOf("হাসি", "মজার", "কমেডি", "laugh", "funny", "smile") to "😂",
        listOf("কান্না", "দুঃখ", "কষ্ট", "cry", "sad", "tears") to "😭",
        listOf("রাগ", "ক্ষোভ", "প্রতিবাদ", "angry", "mad", "protest") to "😡",
        listOf("সঠিক", "সম্মতি", "agree", "correct", "right", "ok") to "✅",
        listOf("ভুল", "নিষেধ", "সতর্ক", "wrong", "error", "no", "ban") to "❌",
        // Flags
        listOf("বাংলাদেশ", "bangladesh", "ঢাকা", "bd") to "🇧🇩",
        listOf("ভারত", "india") to "🇮🇳",
        listOf("সৌদি", "মক্কা", "মদিনা", "saudi") to "🇸🇦",
        listOf("দুবাই", "uae") to "🇦🇪",
        listOf("আমেরিকা", "usa") to "🇺🇸"
    )

    fun extractMatchingEmojis(lowerText: String, limit: Int = 5): List<String> {
        val found = linkedSetOf<String>()
        for ((kws, emoji) in keywordEmojiMap) {
            if (kws.any { lowerText.contains(it.lowercase()) }) {
                found.add(emoji)
                if (found.size >= limit) break
            }
        }
        return found.toList()
    }
}
