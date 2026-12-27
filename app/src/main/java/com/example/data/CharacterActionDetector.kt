package com.example.data

import java.util.concurrent.ConcurrentHashMap

/**
 * Shared Bengali + English script-to-action detector so characters automatically
 * perform whatever action the spoken text describes (eating, drinking tea/water,
 * walking, running, cooking, sleeping, reading/writing, praying, farming/working,
 * counting/giving Taka notes, phone calls, fighting/slapping/pushing, etc.).
 *
 * Uses strict word-boundary and word-prefix matching so unrelated words like
 * "তাড়াতাড়ি" (chase), "কিলো"/"কিলোমিটার" (punch), or "cashflow" (counting money)
 * never trigger wrong character actions.
 */
object CharacterActionDetector {

    private val strictRegexCache = ConcurrentHashMap<String, Regex>()
    private val prefixRegexCache = ConcurrentHashMap<String, Regex>()

    private fun containsStrict(text: String, token: String): Boolean {
        val kw = token.trim().lowercase()
        if (kw.isEmpty() || !text.contains(kw)) return false
        val isAscii = kw.all { it.code < 128 }
        val regex = strictRegexCache.getOrPut(kw) {
            if (isAscii) {
                Regex("""(?<![a-z0-9])${Regex.escape(kw)}(?![a-z0-9])""")
            } else {
                Regex("""(?<![\u0980-\u09FF\p{L}\p{N}])${Regex.escape(kw)}(?![\u0980-\u09FF\p{L}\p{N}])""")
            }
        }
        return regex.containsMatchIn(text)
    }

    private fun containsPrefix(text: String, token: String): Boolean {
        val kw = token.trim().lowercase()
        if (kw.isEmpty() || !text.contains(kw)) return false
        if (kw.all { it.code < 128 }) {
            return containsStrict(text, kw)
        }
        val regex = prefixRegexCache.getOrPut(kw) {
            Regex("""(?<![\u0980-\u09FF\p{L}\p{N}])${Regex.escape(kw)}""")
        }
        return regex.containsMatchIn(text)
    }

    /** Matches exact/verb-inflected chase phrases without matching "তাড়াতাড়ি" / "তাড়াতাড়ি". */
    private fun matchesChase(text: String): Boolean {
        if (containsStrict(text, "তাড়া") || containsStrict(text, "তাড়া")) return true
        val safePhrases = listOf(
            "লাঠি নিয়ে", "লাঠি নিয়ে", "লাঠি হাতে",
            "তাড়া কর", "তাড়া কর", "তাড়া দি", "তাড়া দি", "তাড়া খে", "তাড়া খে",
            "তাড়াল", "তাড়াল", "chase", "chasing", "stick fight", "with a stick", "holding a stick"
        )
        return safePhrases.any { matchesAnySmart(text, it) }
    }

    /**
     * Strict boundary matcher for ambiguous short roots and English tokens;
     * word-start prefix matcher for unambiguous Bengali verb roots/phrases.
     */
    private fun matchesAnySmart(text: String, token: String): Boolean {
        val kw = token.trim().lowercase()
        if (kw.isEmpty() || !text.contains(kw)) return false
        if (kw.contains(' ')) {
            val parts = kw.split(Regex("""\s+""")).joinToString("""\s+""") { Regex.escape(it) }
            val hasBengali = kw.any { it in '\u0980'..'\u09FF' }
            val regex = if (hasBengali) {
                prefixRegexCache.getOrPut("phr_bn::$kw") {
                    Regex("""(?<![\u0980-\u09FF\p{L}\p{N}])$parts""")
                }
            } else {
                strictRegexCache.getOrPut("phr_en::$kw") {
                    Regex("""(?<![a-z0-9])$parts(?![a-z0-9])""")
                }
            }
            return regex.containsMatchIn(text)
        }
        val isAscii = kw.all { it.code < 128 }
        if (isAscii) {
            return containsStrict(text, kw)
        }
        // Short Bengali words (<= 3 chars, e.g., "কিল", "রাগ", "বসে", "খাও", "মাফ") MUST match whole word
        if (kw.length <= 3) {
            return containsStrict(text, kw)
        }
        return containsPrefix(text, kw)
    }

    fun detectPose(text: String, hint: String = "", fallback: CharacterPose = CharacterPose.STANDING): CharacterPose {
        val scan = "$hint $text".lowercase()
        val hintLower = hint.lowercase()
        return when {
            // Emergency / Fight / Drama physical actions
            listOf("চড়", "চড়", "থাপ্পড়", "থাপ্পড়", "slap", "slapping")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.SLAPPING

            listOf("ঘুষি", "কিল", "কিল-ঘুষি", "মারামারি", "punch", "punching")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.PUNCHING

            listOf("ধাক্কা", "ঠেলে", "push", "pushing", "shove")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.PUSHING

            matchesChase(scan) -> CharacterPose.CHASING_STICK

            listOf("পড়ে গে", "পড়ে গে", "মাটিতে পড়ে", "মাটিতে পড়ে", "অজ্ঞান", "fallen", "fall down", "faint", "fainted")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.FALLEN_DOWN

            // Eating & Drinking (high priority when food/meals are spoken!)
            listOf(
                "চা খা", "চা পান", "চায়ের কাপ", "চায়ের কাপ", "এক কাপ চা", "কফি খা", "কফি পান",
                "পানি খা", "পানি পান", "জল পান", "শরবত", "জুস খা", "দুধ খা",
                "drink tea", "drinking tea", "drink water", "drinking coffee", "sipping"
            ).any { matchesAnySmart(scan, it) } -> CharacterPose.DRINKING_TEA

            listOf(
                "ভাত খা", "খাবার খা", "খাবার", "খাচ্ছি", "খাচ্ছে", "খেতে বসে", "খাই", "খাও",
                "খেয়ে", "খেয়ে", "বিরিয়ানি", "বিরিয়ানি", "খিচুড়ি", "খিচুড়ি", "রুটি খা", "নাস্তা",
                "দুপুরের খাবার", "রাতের খাবার", "সকালের নাস্তা", "মাছ ভাত", "পিঠা", "মিষ্টি খা",
                "eat rice", "eating", "eat food", "meal", "dinner", "lunch", "breakfast", "hungry", "eat"
            ).any { matchesAnySmart(scan, it) } -> CharacterPose.EATING_RICE

            // Cooking
            listOf("রান্না", "ভাজা", "ভাজি", "ভাজছে", "ভাজতে", "তরকারি", "চুলা", "হাঁড়ি", "হাড়ি", "পাতিল", "cook", "cooking", "kitchen")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.COOKING

            // Sleeping / Resting
            listOf("ঘুম", "শুয়ে", "শুয়ে", "বিছানায় শু", "বিছানায় শু", "বিশ্রাম", "sleep", "sleeping", "nap", "asleep")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.SLEEPING

            // Reading / Studying / Writing / AI Prompting / SEO & Dashboard Analytics
            listOf(
                "পড়ছে", "পড়ছে", "পড়াশোনা", "পড়াশোনা", "বই পড়", "বই পড়", "লিখছে", "লিখতে", "হোমওয়ার্ক", "হোমওয়ার্ক",
                "ক্লাসে পড়", "প্রম্পট লিখ", "কোড লিখ", "রিসার্চ কর", "বিশ্লেষণ কর", "এডিটিং কর", "এসইও কর",
                "ল্যাপটপে কাজ", "কম্পিউটারে কাজ", "ড্যাশবোর্ড দেখ", "অ্যাড সেটআপ", "স্ক্রিপ্ট লিখ",
                "reading", "study", "studying", "writing", "homework", "prompting", "coding", "analyzing", "editing", "researching", "dashboard"
            ).any { matchesAnySmart(scan, it) } -> CharacterPose.READING

            // Praying / Namaz / Dua
            listOf("নামাজ", "দোয়া", "দোয়া", "মোনাজাত", "জায়নামাজ", "জায়নামাজ", "সিজদা", "তসবিহ", "প্রার্থনা", "pray", "praying", "namaz", "dua")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.PRAYING

            // Counting / Giving / Holding Taka Money / Profit & ROI Calculation
            // Uses strict word boundary for "cash" so "cashflow" NEVER matches counting money!
            listOf(
                "টাকা গুন", "টাকা দি", "টাকা নি", "টাকার নোট", "বেতন", "ক্যাশ টাকা", "নগদ টাকা",
                "টাকা পেল", "টাকা হাতে", "লাভ-ক্ষতি", "লাভের হিসাব", "হিসাব কষ", "ক্যাশফ্লো হিসাব", "আরওআই হিসাব",
                "৳১০০০", "৳৫০০", "৳২০০", "৳১০০", "৳৫০", "৳২০", "৳১০",
                "counting money", "cash", "salary", "banknote", "taka note", "handing money", "pay cash", "roi calculation", "profit count"
            ).any { matchesAnySmart(scan, it) } -> CharacterPose.COUNTING_MONEY

            // Farming / Working / Sweeping
            listOf("চাষ", "লাঙল", "ফসল কাট", "ঝাড়ু", "ঝাড়ু", "হাতুড়ি", "হাতুড়ি", "মিস্ত্রি", "রাজমিস্ত্রি", "কাজ করছে", "farming", "harvest", "sweeping", "hammering")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.WORKING_FARM

            // Running / Storming Off / Limping / Walking
            listOf("দৌড়", "দৌড়", "ছুটে", "পালা", "running", "run away", "sprint", "jogging")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.RUNNING

            listOf("খুঁড়িয়ে", "খুঁড়িয়ে", "খোঁড়া", "খোঁড়া", "ল্যাংড়", "ল্যাংড়", "limp", "limping")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.LIMPING

            listOf("রেগে চলে", "ঝগড়া করে চলে", "ঝগড়া করে চলে", "মুখ ফিরিয়ে", "মুখ ফিরিয়ে", "storm off", "walk away angry")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.STORMING_OFF

            listOf("হাঁট", "হাটছ", "হাটতে", "হেঁটে", "হেটে", "চলে যা", "রাস্তায় হাঁ", "রাস্তায় হাঁ", "ঘুরতে", "পায়ে হেঁ", "পায়ে হেঁ", "walk", "walking", "stroll")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.WALKING

            // Phone call
            listOf("ফোনে কথা", "কল দি", "কল কর", "হ্যালো", "phone call", "calling")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.PHONE_CALL

            // Folded hands / apology / vote request
            listOf("হাতজোড়", "হাতজোড়", "ক্ষমা", "মাফ", "ভোট চা", "folded hands", "apologize", "apology", "beg", "begging")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.FOLDED_HANDS

            // Angry standing stance
            listOf("রাগে দাঁড়িয়ে", "রাগে দাঁড়িয়ে", "রেগে দাঁড়িয়ে", "রেগে দাঁড়িয়ে", "হাত নাড়িয়ে চিৎকার", "stand angry", "angry stance")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.STANDING_ANGRY

            // Sitting on ground / mat
            listOf("মাটিতে বসে", "পাটি", "মেঝেতে বসে", "sit on floor", "sit ground")
                .any { matchesAnySmart(scan, it) } -> CharacterPose.SITTING_GROUND

            // Sitting in chair / table / bed
            listOf("বসে", "চেয়ার", "চেয়ার", "বিছানা", "টেবিলে", "আড্ডা", "sit", "sitting", "seated", "chair")
                .any { matchesAnySmart(hintLower, it) || matchesAnySmart(scan, it) } -> CharacterPose.SITTING

            else -> fallback
        }
    }

    fun isWalkingOrMoving(pose: CharacterPose): Boolean = pose in listOf(
        CharacterPose.WALKING,
        CharacterPose.RUNNING,
        CharacterPose.LIMPING,
        CharacterPose.STORMING_OFF,
        CharacterPose.CHASING_STICK
    )

    fun isExplicitStoryAction(pose: CharacterPose): Boolean = pose in listOf(
        CharacterPose.EATING_RICE,
        CharacterPose.DRINKING_TEA,
        CharacterPose.WALKING,
        CharacterPose.RUNNING,
        CharacterPose.LIMPING,
        CharacterPose.STORMING_OFF,
        CharacterPose.SLAPPING,
        CharacterPose.PUNCHING,
        CharacterPose.PUSHING,
        CharacterPose.CHASING_STICK,
        CharacterPose.FALLEN_DOWN,
        CharacterPose.COOKING,
        CharacterPose.SLEEPING,
        CharacterPose.READING,
        CharacterPose.PRAYING,
        CharacterPose.WORKING_FARM,
        CharacterPose.COUNTING_MONEY,
        CharacterPose.FOLDED_HANDS,
        CharacterPose.PHONE_CALL
    )
}
