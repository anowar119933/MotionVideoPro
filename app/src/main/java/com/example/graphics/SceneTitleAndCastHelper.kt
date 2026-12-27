package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.ForegroundColorSpan
import java.text.BreakIterator
import kotlin.math.min

/**
 * Shared visual & cast-direction rules across ActionSceneRenderer, ShopScenesRenderer,
 * and HomeScenesRenderer (100% offline, identical in live Preview & MP4 Export):
 *
 * 1. NO scene name / category / internal ID pill shown at the top of video frames.
 * 2. Every slide's OWN TITLE (`slide.headline`) is drawn BIG, BOLD, outlined, at the top
 *    safe zone with EVERY visible letter/grapheme cluster colored differently
 *    (using BreakIterator + SpannableString ForegroundColorSpan so Bengali conjuncts
 *    যুক্তাক্ষর and vowel signs কার never break!).
 * 3. Smart Single vs Group Cast Direction:
 *    - Named single person / singular language -> ONLY 1 hero character centered.
 *    - Plural / crowd / group language (or 2+ distinct roles) -> MAIN character on the LEFT,
 *      all other supporting characters neatly grouped on the RIGHT.
 */
object SceneTitleAndCastHelper {

    /** High-contrast vibrant multi-color palette for per-letter slide titles. */
    private val TITLE_COLORS = intArrayOf(
        0xFFFF4D6D.toInt(), // Vibrant Coral Rose
        0xFFFFD60A.toInt(), // Electric Gold
        0xFF38BDF8.toInt(), // Sky Cyan
        0xFF4ADE80.toInt(), // Mint Emerald
        0xFFC084FC.toInt(), // Neon Lavender
        0xFFFB923C.toInt(), // Bright Tangerine
        0xFF2DD4BF.toInt(), // Aqua Teal
        0xFFF472B6.toInt(), // Hot Pink
        0xFFA3E635.toInt(), // Lime Spark
        0xFFFACC15.toInt()  // Sun Yellow
    )

    private val PLURAL_KEYWORDS_BN = listOf(
        "সবাই", "সকলে", "সকল", "অনেক", "অনেকে", "তারা", "তাদের", "আমরা", "আমাদের",
        "তোমরা", "আপনারা", "বন্ধুরা", "বন্ধুদের", "পরিবারের সবাই", "পরিবার", "গ্রামবাসী",
        "মানুষজন", "জনতা", "লোকজন", "ভিড়", "ভিড়", "সদস্য", "সদস্যরা", "দল", "গ্রুপ",
        "টিম", "কয়েকজন", "কয়েকজন", "একাধিক", "সবগুলো", "ছাত্ররা", "মেয়েরা", "মেয়েরা",
        "ছেলেরা", "ক্রেতারা", "জনগণ", "প্রতিবেশীরা", "ভাইয়েরা", "ভাইয়েরা", "সহকর্মীরা",
        "বাচ্চারা", "শিশুরা", "দুজন", "তিনজন", "চারজন", "পাঁচজন", "মিলে", "একসাথে", "একসঙ্গে"
    )

    private val PLURAL_KEYWORDS_EN = listOf(
        "everyone", "everybody", "all of us", "all of them", "many", "people", "crowd",
        "group", "team", "friends", "family", "villagers", "together", "members",
        "students", "customers", "workers", "neighbors", "they", "them", "we", "us",
        "several", "multiple", "others", "rest of"
    )

    private val SINGULAR_ONLY_BN = listOf(
        "একজন", "একাই", "একা ", "নিজেই", "নিজেরাই না", "শুধু সে", "শুধু তিনি", "মাত্র একজন",
        "নাম ", "রহিম", "করিম", "সালমা", "হাসান", "কামাল", "জামাল", "ফাতেমা", "আয়েশা",
        "আয়েশা", "রফিক", "শফিক", "নাসরিন", "মীনা", "রাজু", "তানভীর", "সাদিয়া", "সাদিয়া",
        "সাকিব", "রিফাত", "নুসরাত", "মিতু", "শিমুল", "বকুল", "সুমন", "জনি", "রনি"
    )

    private val SINGULAR_ONLY_EN = listOf(
        "alone", "only one", "single person", "by himself", "by herself", "himself", "herself",
        "rahim", "karim", "salma", "hasan", "kamal", "fatema", "raju", "tanvir", "sadia"
    )

    /** Regex for Bengali/English explicit name patterns like "রহিম সাহেব", "নাম করিম", "মি. হাসান". */
    private val NAMED_PERSON_REGEX = Regex(
        """(?:নাম\s+[^\s,।!?]+|মি\.?\s*[^\s,।!?]+|মিসেস\.?\s*[^\s,।!?]+|[^\s,।!?]+\s+(?:সাহেব|ভাই|আপা|চাচা|খালা|মামা|ফুফু|স্যার|ম্যাডাম))"""
    )

    private val fillPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val outlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()

    enum class CastLayoutMode {
        SINGLE_HERO,
        MAIN_LEFT_GROUP_RIGHT,
        DUAL_SPLIT
    }

    data class SmartCastPlan(
        val mode: CastLayoutMode,
        val mainRoleId: String,
        val otherRoleIds: List<String>
    )

    /**
     * Resolves cast count and exact side placement from script language:
     * - Single named person / singular cue -> `SINGLE_HERO` (1 centered character)
     * - Group / plural cue (or 2+ distinct roles mentioned) -> `MAIN_LEFT_GROUP_RIGHT`
     *   (main character on LEFT, everyone else grouped on RIGHT)
     */
    fun resolveSmartCast(
        subtitle: String,
        headline: String = "",
        fallbackRoleIds: List<String>,
        maxOthers: Int = 3
    ): SmartCastPlan {
        val combined = "$headline $subtitle".trim()
        val lower = combined.lowercase()

        val matchedRoles = FullBodyCharacterRig.matchAllRolesFromText(lower)
            .map { it.id }
            .distinct()

        val hasPlural = PLURAL_KEYWORDS_BN.any { lower.contains(it) } ||
            PLURAL_KEYWORDS_EN.any { containsWord(lower, it) }

        val hasSingleNameCue = SINGULAR_ONLY_BN.any { lower.contains(it.trim()) && !hasPlural } ||
            SINGULAR_ONLY_EN.any { containsWord(lower, it) && !hasPlural } ||
            (!hasPlural && NAMED_PERSON_REGEX.containsMatchIn(combined))

        // Priority 1: Explicit single named person (without plural cues) -> ONLY 1 character!
        if (!hasPlural && (hasSingleNameCue && matchedRoles.size <= 1)) {
            val soloId = matchedRoles.firstOrNull() ?: fallbackRoleIds.firstOrNull() ?: "youth"
            return SmartCastPlan(
                mode = CastLayoutMode.SINGLE_HERO,
                mainRoleId = soloId,
                otherRoleIds = emptyList()
            )
        }

        // Priority 2: Script language speaks of MANY people / group -> Main on LEFT, others on RIGHT!
        if (hasPlural || matchedRoles.size >= 3) {
            val pool = (matchedRoles + fallbackRoleIds).distinct()
            val mainId = pool.firstOrNull() ?: "youth"
            val rawOthers = pool.drop(1).toMutableList()
            // Ensure visually plural group even if script only mentioned 1 named role + "সবাই/অনেকে"
            val fillerPool = listOf("youth", "customer", "pedestrian", "mother", "father", "student")
            for (filler in fillerPool) {
                if (rawOthers.size >= maxOthers.coerceAtLeast(2)) break
                if (filler != mainId && filler !in rawOthers) rawOthers.add(filler)
            }
            return SmartCastPlan(
                mode = CastLayoutMode.MAIN_LEFT_GROUP_RIGHT,
                mainRoleId = mainId,
                otherRoleIds = rawOthers.take(maxOthers.coerceAtLeast(2))
            )
        }

        // Priority 3: Exactly 2 distinct matched roles -> Main on LEFT, 2nd on RIGHT
        if (matchedRoles.size == 2) {
            return SmartCastPlan(
                mode = CastLayoutMode.DUAL_SPLIT,
                mainRoleId = matchedRoles[0],
                otherRoleIds = listOf(matchedRoles[1])
            )
        }

        // Priority 4: Default scene fallback (respect single-person fallback scenes vs multi)
        val safeFallback = fallbackRoleIds.distinct()
        return if (safeFallback.size <= 1 || (matchedRoles.size == 1 && !hasPlural)) {
            SmartCastPlan(
                mode = CastLayoutMode.SINGLE_HERO,
                mainRoleId = matchedRoles.firstOrNull() ?: safeFallback.firstOrNull() ?: "youth",
                otherRoleIds = emptyList()
            )
        } else {
            SmartCastPlan(
                mode = CastLayoutMode.MAIN_LEFT_GROUP_RIGHT,
                mainRoleId = matchedRoles.firstOrNull() ?: safeFallback[0],
                otherRoleIds = (matchedRoles.drop(1) + safeFallback.filter { it != (matchedRoles.firstOrNull() ?: safeFallback[0]) })
                    .distinct()
                    .take(maxOthers.coerceAtLeast(1))
            )
        }
    }

    /**
     * Computes horizontal center X positions:
     * - SINGLE_HERO: centered (`0.50f`)
     * - DUAL_SPLIT: main left (`0.30f`), other right (`0.70f`)
     * - MAIN_LEFT_GROUP_RIGHT: main isolated cleanly on LEFT (`0.23f`), all others grouped on RIGHT (`0.56f..0.88f`)
     */
    fun computeCastPositions(plan: SmartCastPlan, w: Float, portrait: Boolean): List<Pair<String, Float>> {
        return when (plan.mode) {
            CastLayoutMode.SINGLE_HERO -> listOf(plan.mainRoleId to w * 0.50f)
            CastLayoutMode.DUAL_SPLIT -> {
                val other = plan.otherRoleIds.firstOrNull() ?: plan.mainRoleId
                listOf(plan.mainRoleId to w * 0.30f, other to w * 0.70f)
            }
            CastLayoutMode.MAIN_LEFT_GROUP_RIGHT -> {
                val result = mutableListOf<Pair<String, Float>>()
                val mainX = if (portrait) w * 0.22f else w * 0.20f
                result.add(plan.mainRoleId to mainX)
                val others = plan.otherRoleIds
                if (others.size == 1) {
                    result.add(others[0] to w * 0.72f)
                } else {
                    val startFrac = if (portrait) 0.56f else 0.58f
                    val endFrac = if (portrait) 0.88f else 0.89f
                    for (i in others.indices) {
                        val frac = i.toFloat() / (others.size - 1).toFloat()
                        result.add(others[i] to w * (startFrac + frac * (endFrac - startFrac)))
                    }
                }
                result
            }
        }
    }

    /**
     * Resolves the true slide title text to display at the top.
     * NEVER displays the internal scene name or scene ID!
     */
    fun resolveCleanSlideTitle(
        slideHeadline: String,
        slideText: String,
        forbiddenSceneName: String
    ): String {
        val h = slideHeadline.trim()
        val forbidden = forbiddenSceneName.trim()
        if (h.isNotEmpty() && !h.equals(forbidden, ignoreCase = true) &&
            !h.startsWith("SHOP_", ignoreCase = true) &&
            !h.startsWith("CART_", ignoreCase = true) &&
            !h.startsWith("HOME_", ignoreCase = true)
        ) {
            return h
        }
        // Fallback cleanly to concise first words of the slide's own spoken text (never scene name)
        val clean = slideText.trim()
            .replace(Regex("""\[[^\]]*]"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (clean.isEmpty()) return ""
        val words = clean.split(" ").filter { it.isNotBlank() }
        return if (words.size <= 5) words.joinToString(" ") else words.take(5).joinToString(" ")
    }

    /**
     * Draws the slide's own title BIG, BOLD, thick-outlined at the top safe zone,
     * with EVERY visible letter/grapheme cluster colored differently (Bengali conjunct-safe!).
     * Zero scene name / ID pill is ever drawn.
     */
    fun drawMultiColorBoldTitle(
        canvas: Canvas,
        w: Float,
        h: Float,
        portrait: Boolean,
        title: String,
        progress: Float,
        tf: Typeface?
    ) {
        if (title.isBlank()) return
        val alpha = (progress * 4.0f).coerceIn(0f, 1f)
        val alphaInt = (alpha * 255f).toInt().coerceIn(0, 255)
        val safeX = w * 0.055f
        val safeW = (w - safeX * 2f).toInt().coerceAtLeast(100)
        val topY = if (portrait) h * 0.055f else h * 0.045f

        val boldTf = Typeface.create(tf ?: Typeface.DEFAULT, Typeface.BOLD)
        val textSizePx = if (portrait) w * 0.072f else h * 0.078f

        // 1. Thick dark outer stroke pass for super punchy bold readability on ANY backdrop
        outlinePaint.typeface = boldTf
        outlinePaint.textSize = textSizePx
        outlinePaint.style = Paint.Style.STROKE
        outlinePaint.strokeJoin = Paint.Join.ROUND
        outlinePaint.strokeWidth = (textSizePx * 0.16f).coerceAtLeast(6f)
        outlinePaint.color = Color.argb(alphaInt, 8, 12, 24)
        outlinePaint.isFakeBoldText = true
        outlinePaint.setShadowLayer(14f, 0f, 5f, Color.argb((alpha * 210f).toInt(), 0, 0, 0))

        val strokeLayout = StaticLayout.Builder
            .obtain(title, 0, title.length, outlinePaint, safeW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(2)
            .build()

        canvas.save()
        canvas.translate(safeX, topY)
        strokeLayout.draw(canvas)
        canvas.restore()
        outlinePaint.clearShadowLayer()

        // 2. Per-letter / per-grapheme multi-color fill pass (Bengali conjunct-safe!)
        val colored = buildMultiColorSpannable(title, alphaInt)
        fillPaint.typeface = boldTf
        fillPaint.textSize = textSizePx
        fillPaint.style = Paint.Style.FILL
        fillPaint.isFakeBoldText = true
        fillPaint.color = Color.argb(alphaInt, 255, 255, 255)

        val fillLayout = StaticLayout.Builder
            .obtain(colored, 0, colored.length, fillPaint, safeW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(2)
            .build()

        canvas.save()
        canvas.translate(safeX, topY)
        fillLayout.draw(canvas)
        canvas.restore()
    }

    /**
     * Draws clean frosted glass subtitle card at the bottom safe zone.
     */
    fun drawSubtitleCard(
        canvas: Canvas,
        w: Float,
        h: Float,
        portrait: Boolean,
        subtitle: String,
        progress: Float,
        tf: Typeface?
    ) {
        if (subtitle.isBlank()) return
        val alpha = (progress * 3.8f).coerceIn(0f, 1f)
        val safeX = w * 0.055f
        val safeW = (w - safeX * 2f).toInt().coerceAtLeast(100)
        val subSize = if (portrait) w * 0.036f else h * 0.041f
        fillPaint.typeface = tf ?: Typeface.DEFAULT
        fillPaint.isFakeBoldText = false
        fillPaint.style = Paint.Style.FILL
        fillPaint.textSize = subSize
        fillPaint.color = Color.argb((alpha * 255).toInt(), 248, 250, 252)
        val padH = 26f
        val padV = 18f
        val subLayout = StaticLayout.Builder
            .obtain(subtitle, 0, subtitle.length, fillPaint, (safeW - padH * 2).toInt().coerceAtLeast(80))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(3)
            .build()
        val cardH = subLayout.height + padV * 2
        val cardBottom = h * 0.945f
        rect.set(safeX, cardBottom - cardH, w - safeX, cardBottom)
        bgPaint.color = Color.argb((alpha * 212).toInt(), 11, 15, 29)
        canvas.drawRoundRect(rect, 22f, 22f, bgPaint)
        borderPaint.color = Color.argb((alpha * 70).toInt(), 255, 255, 255)
        borderPaint.strokeWidth = 2f
        canvas.drawRoundRect(rect, 22f, 22f, borderPaint)
        canvas.save()
        canvas.translate(rect.left + padH, rect.top + padV)
        subLayout.draw(canvas)
        canvas.restore()
    }

    /**
     * Colors every visible grapheme cluster differently using BreakIterator so Bengali
     * যুক্তাক্ষর (conjuncts) and কার-চিহ্ন (vowel signs) never split apart!
     */
    private fun buildMultiColorSpannable(text: String, alphaInt: Int): SpannableString {
        val span = SpannableString(text)
        val iterator = BreakIterator.getCharacterInstance()
        iterator.setText(text)
        var start = iterator.first()
        var end = iterator.next()
        var colorIdx = 0
        while (end != BreakIterator.DONE) {
            val cluster = text.substring(start, end)
            if (cluster.isNotBlank()) {
                val base = TITLE_COLORS[colorIdx % TITLE_COLORS.size]
                val c = Color.argb(alphaInt, Color.red(base), Color.green(base), Color.blue(base))
                span.setSpan(ForegroundColorSpan(c), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                colorIdx++
            }
            start = end
            end = iterator.next()
        }
        return span
    }

    private fun containsWord(haystack: String, word: String): Boolean {
        val idx = haystack.indexOf(word)
        if (idx < 0) return false
        val beforeOk = idx == 0 || !haystack[idx - 1].isLetterOrDigit()
        val after = idx + word.length
        val afterOk = after >= haystack.length || !haystack[after].isLetterOrDigit()
        return beforeOk && afterOk
    }
}
