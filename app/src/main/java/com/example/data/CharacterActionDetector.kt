package com.example.data

/**
 * Shared Bengali + English script-to-action detector so characters automatically
 * perform whatever action the spoken text describes (eating, drinking tea/water,
 * walking, running, cooking, sleeping, reading/writing, praying, farming/working,
 * counting/giving Taka notes, phone calls, fighting/slapping/pushing, etc.).
 */
object CharacterActionDetector {

    fun detectPose(text: String, hint: String = "", fallback: CharacterPose = CharacterPose.STANDING): CharacterPose {
        val scan = "$hint $text".lowercase()
        val hintLower = hint.lowercase()
        return when {
            // Emergency / Fight / Drama physical actions
            listOf("চড়", "চড়", "থাপ্পড়", "থাপ্পড়", "slap", "slapping").any { scan.contains(it) } -> CharacterPose.SLAPPING
            listOf("ঘুষি", "কিল", "মারামারি", "punch", "punching").any { scan.contains(it) } -> CharacterPose.PUNCHING
            listOf("ধাক্কা", "ঠেলে", "push", "pushing", "shove").any { scan.contains(it) } -> CharacterPose.PUSHING
            listOf("লাঠি নিয়ে", "লাঠি নিয়ে", "লাঠি হাতে", "তাড়া", "তাড়া", "chase", "stick").any { scan.contains(it) } -> CharacterPose.CHASING_STICK
            listOf("পড়ে গে", "পড়ে গে", "মাটিতে পড়ে", "মাটিতে পড়ে", "অজ্ঞান", "fallen", "fall down", "faint").any { scan.contains(it) } -> CharacterPose.FALLEN_DOWN

            // Eating & Drinking (high priority when food/meals are spoken!)
            listOf(
                "চা খা", "চা পান", "চায়ের কাপ", "চায়ের কাপ", "এক কাপ চা", "কফি খা", "কফি পান",
                "পানি খা", "পানি পান", "জল পান", "শরবত", "জুস খা", "দুধ খা",
                "drink tea", "drinking tea", "drink water", "drinking coffee", "sipping"
            ).any { scan.contains(it) } -> CharacterPose.DRINKING_TEA

            listOf(
                "ভাত খা", "খাবার খা", "খাবার", "খাচ্ছি", "খাচ্ছে", "খেতে বসে", "খাই", "খাও",
                "খেয়ে", "খেয়ে", "বিরিয়ানি", "বিরিয়ানি", "খিচুড়ি", "খিচুড়ি", "রুটি খা", "নাস্তা",
                "দুপুরের খাবার", "রাতের খাবার", "সকালের নাস্তা", "মাছ ভাত", "পিঠা", "মিষ্টি খা",
                "eat rice", "eating", "eat food", "meal", "dinner", "lunch", "breakfast", "hungry", "eat"
            ).any { containsWordOrPhrase(scan, it) } -> CharacterPose.EATING_RICE

            // Cooking
            listOf("রান্না", "ভাজ", "তরকারি", "চুলা", "হাঁড়ি", "হাড়ি", "পাতিল", "cook", "cooking", "kitchen").any { scan.contains(it) } ->
                CharacterPose.COOKING

            // Sleeping / Resting
            listOf("ঘুম", "শুয়ে", "শুয়ে", "বিছানায় শু", "বিছানায় শু", "বিশ্রাম", "sleep", "sleeping", "nap", "asleep").any { scan.contains(it) } ->
                CharacterPose.SLEEPING

            // Reading / Studying / Writing / AI Prompting / SEO & Dashboard Analytics
            listOf(
                "পড়ছে", "পড়ছে", "পড়াশোনা", "পড়াশোনা", "বই পড়", "বই পড়", "লিখছে", "লিখতে", "হোমওয়ার্ক", "হোমওয়ার্ক",
                "ক্লাসে পড়", "প্রম্পট লিখ", "কোড লিখ", "রিসার্চ কর", "বিশ্লেষণ কর", "এডিটিং কর", "এসইও কর",
                "ল্যাপটপে কাজ", "কম্পিউটারে কাজ", "ড্যাশবোর্ড দেখ", "অ্যাড সেটআপ", "স্ক্রিপ্ট লিখ",
                "reading", "study", "studying", "writing", "homework", "prompting", "coding", "analyzing", "editing", "researching", "dashboard"
            ).any { scan.contains(it) } ->
                CharacterPose.READING

            // Praying / Namaz / Dua
            listOf("নামাজ", "দোয়া", "দোয়া", "মোনাজাত", "জায়নামাজ", "জায়নামাজ", "সিজদা", "তসবিহ", "প্রার্থনা", "pray", "praying", "namaz", "dua").any { scan.contains(it) } ->
                CharacterPose.PRAYING

            // Counting / Giving / Holding Taka Money / Profit & ROI Calculation
            listOf(
                "টাকা গুন", "টাকা দি", "টাকা নি", "টাকার নোট", "বেতন", "ক্যাশ টাকা", "নগদ টাকা",
                "টাকা পেল", "টাকা হাতে", "লাভ-ক্ষতি", "লাভের হিসাব", "হিসাব কষ", "ক্যাশফ্লো হিসাব", "আরওআই হিসাব",
                "৳১০০০", "৳৫০০", "৳২০০", "৳১০০", "৳৫০", "৳২০", "৳১০",
                "counting money", "cash", "salary", "banknote", "taka note", "handing money", "pay cash", "roi calculation", "profit count"
            ).any { scan.contains(it) } -> CharacterPose.COUNTING_MONEY

            // Farming / Working / Sweeping
            listOf("চাষ", "লাঙল", "ফসল কাট", "ঝাড়ু", "ঝাড়ু", "হাতুড়ি", "হাতুড়ি", "মিস্ত্রি", "রাজমিস্ত্রি", "কাজ করছে", "farming", "harvest", "sweeping", "hammering").any { scan.contains(it) } ->
                CharacterPose.WORKING_FARM

            // Running / Storming Off / Limping / Walking
            listOf("দৌড়", "দৌড়", "ছুটে", "পালা", "running", "run away", "sprint", "jogging").any { scan.contains(it) } ->
                CharacterPose.RUNNING
            listOf("খুঁড়িয়ে", "খুঁড়িয়ে", "খোঁড়া", "খোঁড়া", "ল্যাংড়", "ল্যাংড়", "limp", "limping").any { scan.contains(it) } ->
                CharacterPose.LIMPING
            listOf("রেগে চলে", "ঝগড়া করে চলে", "ঝগড়া করে চলে", "মুখ ফিরিয়ে", "মুখ ফিরিয়ে", "storm off", "walk away angry").any { scan.contains(it) } ->
                CharacterPose.STORMING_OFF
            listOf("হাঁট", "হাটছ", "হাটতে", "হেঁটে", "হেটে", "চলে যা", "রাস্তায় হাঁ", "রাস্তায় হাঁ", "ঘুরতে", "পায়ে হেঁ", "পায়ে হেঁ", "walk", "walking", "stroll").any { scan.contains(it) } ->
                CharacterPose.WALKING

            // Phone call
            listOf("ফোনে কথা", "কল দি", "কল কর", "হ্যালো", "phone call", "calling").any { scan.contains(it) } ->
                CharacterPose.PHONE_CALL

            // Folded hands / apology / vote request
            listOf("হাতজোড়", "হাতজোড়", "ক্ষমা", "মাফ", "ভোট চা", "folded hands", "apolog", "beg").any { scan.contains(it) } ->
                CharacterPose.FOLDED_HANDS

            // Angry standing stance
            listOf("রাগে দাঁড়িয়ে", "রাগে দাঁড়িয়ে", "রেগে দাঁড়িয়ে", "রেগে দাঁড়িয়ে", "হাত নাড়িয়ে চিৎকার", "stand angry", "angry stance").any { scan.contains(it) } ->
                CharacterPose.STANDING_ANGRY

            // Sitting on ground / mat
            listOf("মাটিতে বসে", "পাটি", "মেঝেতে বসে", "sit on floor", "sit ground").any { scan.contains(it) } ->
                CharacterPose.SITTING_GROUND

            // Sitting in chair / table / bed
            listOf("বসে", "চেয়ার", "চেয়ার", "বিছানা", "টেবিলে", "আড্ডা", "sit", "sitting", "seated", "chair").any { hintLower.contains(it) || scan.contains(it) } ->
                CharacterPose.SITTING

            else -> fallback
        }
    }

    /**
     * Checks whether a Bengali or English word/phrase is present without matching inside unrelated words
     * for short English tokens like "eat" (avoiding "great", "seat", "weather", etc.).
     */
    private fun containsWordOrPhrase(text: String, token: String): Boolean {
        if (token.any { it in '\u0980'..'\u09FF' } || token.contains(' ') || token.length >= 5) {
            return text.contains(token)
        }
        return BengaliKeywordMatcher.containsSmartWord(text, token)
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
