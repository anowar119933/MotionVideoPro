package com.example.graphics.styles

import android.content.Context
import android.graphics.BlurMaskFilter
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
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import com.example.data.EmojiIconDatabase
import com.example.data.MotionSlide
import com.example.data.SfxCueType
import com.example.data.UniversalAssetCatalog
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Shared hub for the 4 new offline motion styles:
 *   - village_toon   (flat 2D Bangladeshi village cartoon)
 *   - redblack_cine  (bold red/black/off-white cinematic motion deck)
 *   - light_tutorial (clean white pastel gradient tutorial deck)
 *   - darkgreen_pro  (deep forest green dashboard/pro deck)
 *
 * Strictly zero hardcoded story/sample copy: every displayed title, keyword, number,
 * and subtitle comes dynamically from the user's audio script / MotionSlide.
 */
object NewStyleKit {

    const val STYLE_VILLAGE_TOON = "village_toon"
    const val STYLE_REDBLACK_CINE = "redblack_cine"
    const val STYLE_LIGHT_TUTORIAL = "light_tutorial"
    const val STYLE_DARKGREEN_PRO = "darkgreen_pro"

    val ALL_NEW_STYLES: List<Pair<String, String>> = listOf(
        STYLE_VILLAGE_TOON to "Village Toon (গ্রাম কার্টুন)",
        STYLE_REDBLACK_CINE to "Red-Black Cine (লাল-কালো সিনেমাটিক)",
        STYLE_LIGHT_TUTORIAL to "Light Tutorial (হালকা টিউটোরিয়াল)",
        STYLE_DARKGREEN_PRO to "Dark Green Pro (গাঢ় সবুজ প্রো)"
    )

    private val titleTagRegex = Regex(
        """\[\s*(?:টাইটেল|শিরোনাম|title)\s*[:：]\s*([^\]]+?)\s*\]""",
        RegexOption.IGNORE_CASE
    )
    private val styleTagRegex = Regex(
        """\[\s*(?:স্টাইল|style)\s*[:：]\s*([^\]]+?)\s*\]""",
        RegexOption.IGNORE_CASE
    )

    private val fillerWords = setOf(
        "এবং", "কিন্তু", "তবে", "যদি", "তাহলে", "হয়", "হয়ে", "হবে", "ছিল", "আছে", "নেই", "নাই",
        "করা", "করে", "করুন", "করি", "এই", "ওই", "সেই", "তা", "যে", "যা", "কে", "ও", "বা", "আর",
        "তো", "একটা", "একটি", "আমাদের", "আপনার", "তাদের", "আমি", "আমরা", "তুমি", "আপনি", "তার",
        "the", "and", "but", "for", "with", "that", "this", "from", "are", "was", "were", "will"
    )

    private val negationKeywords = listOf(
        "না", "নয়", "নয়", "নই", "ভুল", "ব্যর্থ", "বাদ", "মিথ্যা", "বন্ধ", "ক্ষতি", "হয়নি", "হয়নি",
        "নাই", "খালি", "নেই", "খারাপ", "সমস্যা", "সতর্ক", "কখনো", "নকল", "হারিয়ে", "হারাবে",
        "no", "not", "never", "fail", "failure", "wrong", "cancel", "scam", "loss", "stop", "bad"
    )

    private val moneyKeywords = listOf(
        "টাকা", "টেকা", "৳", "লাভ", "আয়", "আয়", "ইনকাম", "খরচ", "ধার", "বেতন", "কোটি", "হাজার",
        "সঞ্চয়", "সঞ্চয়", "জমা", "দাম", "বিল", "বাজেট", "পুঁজি", "money", "taka", "profit", "income",
        "cost", "price", "save", "saving", "cash", "earn", "salary"
    )

    private val checkKeywords = listOf(
        "টিক", "সফল", "হয়েছে", "হয়েছে", "শেষ", "সম্পন্ন", "নিশ্চিত", "ঠিক", "সঠিক", "প্রস্তুত",
        "done", "check", "success", "complete", "finish", "ready", "verified", "win", "ok"
    )

    private val typingKeywords = listOf(
        "টাইপ", "লিখ", "পেস্ট", "কপি", "কোড", "স্ক্রিপ্ট", "সার্চ", "লগইন", "লিঙ্ক", "লিংক",
        "type", "write", "paste", "copy", "code", "script", "search", "prompt", "click", "login"
    )

    data class ScriptTagResult(
        val cleanedText: String,
        val titleTag: String,
        val styleKey: String
    )

    /**
     * Extracts optional inline [টাইটেল:...] and [স্টাইল:KEY] tags from any script line.
     * Leaves the spoken dialogue completely clean for subtitle rendering.
     */
    fun extractScriptTags(rawText: String): ScriptTagResult {
        if (!rawText.contains("[")) {
            return ScriptTagResult(rawText.trim(), "", "")
        }
        val titleMatch = titleTagRegex.find(rawText)
        val styleMatch = styleTagRegex.find(rawText)
        val titleVal = titleMatch?.groupValues?.getOrNull(1)?.trim().orEmpty()
        val rawStyleVal = styleMatch?.groupValues?.getOrNull(1)?.trim().orEmpty()
        val styleKey = normalizeStyleKey(rawStyleVal)
        val cleaned = rawText
            .let { titleTagRegex.replace(it, " ") }
            .let { styleTagRegex.replace(it, " ") }
            .replace(Regex("""\s+"""), " ")
            .trim()
        return ScriptTagResult(
            cleanedText = cleaned.ifBlank { rawText.trim() },
            titleTag = titleVal,
            styleKey = styleKey
        )
    }

    /**
     * Normalizes Bengali or English style keys/aliases to one of the 4 canonical keys.
     * Returns "" for any legacy or non-matching style so existing behavior is untouched.
     */
    fun normalizeStyleKey(raw: String): String {
        val k = raw.trim().lowercase().replace('-', '_').replace(' ', '_')
        if (k.isEmpty()) return ""
        return when {
            k == STYLE_VILLAGE_TOON || k.contains("village_toon") || k.contains("গ্রাম_কার্টুন") || k.contains("villagetoon") ->
                STYLE_VILLAGE_TOON
            k == STYLE_REDBLACK_CINE || k.contains("redblack") || k.contains("red_black") || k.contains("লাল_কালো") ->
                STYLE_REDBLACK_CINE
            k == STYLE_LIGHT_TUTORIAL || k.contains("light_tutorial") || k.contains("হালকা_টিউটোরিয়াল") || k.contains("lighttutorial") ->
                STYLE_LIGHT_TUTORIAL
            k == STYLE_DARKGREEN_PRO || k.contains("darkgreen") || k.contains("dark_green") || k.contains("গাঢ়_সবুজ") ->
                STYLE_DARKGREEN_PRO
            else -> ""
        }
    }

    fun isNewStyle(raw: String): Boolean = normalizeStyleKey(raw).isNotEmpty()

    /**
     * Picks the best existing offline SfxCueType pair for a slide in one of the 4 new styles.
     */
    fun pickStyleSfx(styleKey: String, text: String, slideIndex: Int): Pair<SfxCueType, SfxCueType?> {
        val lower = text.lowercase()
        val hasMoney = containsAny(lower, moneyKeywords)
        val hasNeg = hasNegation(text)
        val hasCheck = containsAny(lower, checkKeywords)
        val hasTyping = containsAny(lower, typingKeywords)

        val secondary: SfxCueType? = when {
            hasMoney -> SfxCueType.COIN_FLIP_PING
            hasNeg -> SfxCueType.ERROR_BUZZER
            hasCheck -> SfxCueType.SPARKLE_DING
            hasTyping -> SfxCueType.KEYBOARD_TAP
            else -> null
        }

        val primary: SfxCueType = when (styleKey) {
            STYLE_REDBLACK_CINE -> if (slideIndex % 2 == 0) SfxCueType.SNAPPY_WIPE else SfxCueType.FAST_AIR_WHOOSH
            STYLE_VILLAGE_TOON -> when {
                hasMoney -> SfxCueType.COIN_FLIP_PING
                hasNeg -> SfxCueType.ERROR_BUZZER
                else -> SfxCueType.BUBBLE_POP
            }
            STYLE_LIGHT_TUTORIAL -> when {
                hasTyping -> SfxCueType.KEYBOARD_TAP
                hasCheck -> SfxCueType.SPARKLE_DING
                else -> SfxCueType.APP_OPEN_POP
            }
            STYLE_DARKGREEN_PRO -> when {
                hasNeg -> SfxCueType.ERROR_BUZZER
                hasCheck -> SfxCueType.SPARKLE_DING
                hasMoney -> SfxCueType.COIN_FLIP_PING
                else -> SfxCueType.BUBBLE_POP
            }
            else -> SfxCueType.BUBBLE_POP
        }
        return primary to secondary
    }

    fun renderNewStyleFrame(
        canvas: Canvas,
        context: Context,
        width: Int,
        height: Int,
        slide: MotionSlide,
        totalSlides: Int,
        progress: Float,
        t: Float,
        tf: Typeface,
        beat: Float,
        showCharacters: Boolean,
        promoteApp: Boolean
    ) {
        val styleKey = normalizeStyleKey(slide.motionStyle)
        when (styleKey) {
            STYLE_VILLAGE_TOON -> VillageToonRenderer.render(
                canvas = canvas,
                width = width.toFloat(),
                height = height.toFloat(),
                slide = slide,
                totalSlides = totalSlides,
                progress = progress.coerceIn(0f, 1f),
                t = t,
                tf = tf,
                beat = beat.coerceIn(0f, 1f),
                showCharacters = showCharacters
            )
            STYLE_REDBLACK_CINE -> RedBlackCineRenderer.render(
                canvas = canvas,
                context = context,
                width = width.toFloat(),
                height = height.toFloat(),
                slide = slide,
                totalSlides = totalSlides,
                progress = progress.coerceIn(0f, 1f),
                t = t,
                tf = tf,
                promoteApp = promoteApp
            )
            STYLE_LIGHT_TUTORIAL -> LightTutorialRenderer.render(
                canvas = canvas,
                context = context,
                width = width.toFloat(),
                height = height.toFloat(),
                slide = slide,
                totalSlides = totalSlides,
                progress = progress.coerceIn(0f, 1f),
                t = t,
                tf = tf,
                promoteApp = promoteApp
            )
            STYLE_DARKGREEN_PRO -> DarkGreenProRenderer.render(
                canvas = canvas,
                context = context,
                width = width.toFloat(),
                height = height.toFloat(),
                slide = slide,
                totalSlides = totalSlides,
                progress = progress.coerceIn(0f, 1f),
                t = t,
                tf = tf,
                beat = beat.coerceIn(0f, 1f),
                promoteApp = promoteApp
            )
        }
    }

    /**
     * Uses explicit [টাইটেল:...] / slide.headline when available; otherwise extracts 2-5
     * meaningful core words from the spoken dialogue so titles never show hardcoded text.
     */
    fun resolveSmartTitle(slide: MotionSlide): String {
        val explicit = slide.headline.trim()
        if (explicit.isNotEmpty()) return explicit
        val cleaned = slide.text
            .replace(Regex("""[।!?.,;:'"()\[\]{}]+"""), " ")
            .trim()
        val words = cleaned.split(Regex("""\s+""")).filter { it.isNotBlank() }
        if (words.isEmpty()) return ""
        if (words.size <= 4) return words.joinToString(" ")
        val core = words.filter { it.lowercase() !in fillerWords }
        val picked = if (core.size >= 2) core.take(4) else words.take(4)
        return picked.joinToString(" ")
    }

    /**
     * Splits text into displayable spoken words without ever breaking Bengali conjuncts.
     */
    fun splitWords(text: String): List<String> =
        text.trim().split(Regex("""\s+""")).filter { it.isNotBlank() }

    /**
     * Picks the single most impactful word index for accent/marker highlighting.
     */
    fun resolveKeyWordIndex(words: List<String>, slide: MotionSlide): Int {
        if (words.isEmpty()) return -1
        val kwSet = slide.highlightedKeywords.map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        if (kwSet.isNotEmpty()) {
            val match = words.indexOfFirst { w ->
                val lw = w.lowercase().trim('।', '?', '!', ',', '.')
                kwSet.any { lw.contains(it) || it.contains(lw) }
            }
            if (match >= 0) return match
        }
        val numIdx = words.indexOfFirst { w -> w.any { it.isDigit() || it in '০'..'৯' || it == '৳' || it == '%' } }
        if (numIdx >= 0) return numIdx
        val moneyIdx = words.indexOfFirst { w -> containsAny(w.lowercase(), moneyKeywords) }
        if (moneyIdx >= 0) return moneyIdx
        val negIdx = words.indexOfFirst { w -> containsAny(w.lowercase(), negationKeywords) }
        if (negIdx >= 0) return negIdx
        return (words.size - 1).coerceAtLeast(0)
    }

    fun hasNegation(text: String): Boolean = containsAny(text.lowercase(), negationKeywords)
    fun hasMoney(text: String): Boolean = containsAny(text.lowercase(), moneyKeywords)
    fun hasCheck(text: String): Boolean = containsAny(text.lowercase(), checkKeywords)
    fun hasTyping(text: String): Boolean = containsAny(text.lowercase(), typingKeywords)

    fun hasAnger(text: String): Boolean = containsAny(
        text.lowercase(),
        listOf("রাগ", "বিরক্ত", "চিৎকার", "ঝগড়া", "লাগলি", "কেন", "বক", "থাম", "angry", "mad", "shout")
    )

    fun hasEmptyPocket(text: String): Boolean = containsAny(
        text.lowercase(),
        listOf("পকেট", "খালি", "অভাব", "শূন্য", "ফাঁকা", "টাকা নেই", "টাকা নাই", "empty", "pocket", "broke")
    )

    fun hasCalendar(text: String): Boolean = containsAny(
        text.lowercase(),
        listOf("তারিখ", "দিন", "মাস", "সপ্তাহ", "বছর", "কাল", "আজ", "date", "day", "month", "calendar")
    )

    fun containsAny(lowerText: String, terms: List<String>): Boolean =
        terms.any { term -> lowerText.contains(term) }

    /**
     * Extracts first number (Bengali or ASCII digits) from dialogue, returning original string.
     */
    fun extractNumberToken(text: String): String? {
        val m = Regex("""([0-9০-৯]{1,6})""").find(text)
        return m?.groupValues?.getOrNull(1)
    }

    /**
     * Converts an ASCII/Bengali numeric token into an Int, or null if absent.
     */
    fun extractIntValue(text: String): Int? {
        val raw = extractNumberToken(text) ?: return null
        val ascii = raw.map { ch ->
            when (ch) {
                in '০'..'৯' -> ('0' + (ch - '০'))
                else -> ch
            }
        }.joinToString("")
        return ascii.toIntOrNull()
    }

    fun toBengaliDigits(value: Int): String = value.toString().map { ch ->
        if (ch in '0'..'9') ('০' + (ch - '0')) else ch
    }.joinToString("")

    fun toBengaliTwoDigit(value: Int): String {
        val clamped = value.coerceIn(0, 99)
        return toBengaliDigits(clamped).padStart(2, '০')
    }

    /**
     * Extracts up to [maxCount] context-matching emojis strictly from the existing catalogs.
     */
    fun extractMatchingEmojis(text: String, maxCount: Int = 2): List<String> {
        val fromUniversal = runCatching {
            UniversalAssetCatalog.extractMatchingEmojis(text, limit = maxCount)
        }.getOrDefault(emptyList())
        if (fromUniversal.isNotEmpty()) return fromUniversal.take(maxCount)
        return runCatching {
            EmojiIconDatabase.searchEmojis(text.take(24), com.example.data.AssetCategory.ALL).take(maxCount).map { it.emoji }
        }.getOrDefault(emptyList())
    }

    /**
     * Draws an ExtraBold headline (~2x normal body size, strictly max 2 lines) that animates
     * WHOLE WORDS from soft blur to sharp clarity — NEVER breaking Bengali conjuncts.
     */
    fun drawBlurRevealTitle(
        canvas: Canvas,
        title: String,
        slide: MotionSlide,
        x: Float,
        y: Float,
        maxWidth: Float,
        textSize: Float,
        baseColor: Int,
        accentColor: Int,
        tf: Typeface,
        progress: Float,
        align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
        highlightAsMarkerBg: Boolean = false,
        markerBgColor: Int = Color.parseColor("#E6FA3C"),
        outlineColor: Int? = null,
        drawStrikethrough: Boolean = false,
        strikeColor: Int = Color.parseColor("#E00000")
    ): Float {
        if (title.isBlank()) return 0f
        val words = splitWords(title)
        if (words.isEmpty()) return 0f
        val keyIdx = resolveKeyWordIndex(words, slide)

        val revealSpan = 0.36f
        val perWordDelay = (0.18f / max(1, words.size)).coerceAtMost(0.06f)

        val sb = StringBuilder()
        val spans = mutableListOf<Triple<Int, Int, Int>>() // start, end, wordIdx
        words.forEachIndexed { idx, w ->
            if (idx > 0) sb.append(' ')
            val start = sb.length
            sb.append(w)
            spans.add(Triple(start, sb.length, idx))
        }
        val spannable = SpannableString(sb.toString())
        val effectiveBase = Color.rgb(Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor))
        val effectiveAccent = Color.rgb(Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))

        var maxBlur = 0f
        var avgAlpha = 0f
        spans.forEach { (start, end, idx) ->
            val wordStart = idx * perWordDelay
            val localP = ((progress - wordStart) / (revealSpan - wordStart).coerceAtLeast(0.14f)).coerceIn(0f, 1f)
            val eased = easeOutCubic(localP)
            val alpha = (255f * eased).toInt().coerceIn(0, 255)
            avgAlpha += eased
            val blurAmt = (1f - eased) * 9f
            if (blurAmt > maxBlur) maxBlur = blurAmt

            val isKey = idx == keyIdx
            val wordColor = if (isKey && !highlightAsMarkerBg) {
                withAlpha(effectiveAccent, alpha)
            } else {
                withAlpha(effectiveBase, alpha)
            }
            spannable.setSpan(ForegroundColorSpan(wordColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            if (isKey && highlightAsMarkerBg && alpha > 40) {
                val bgA = (alpha * 0.92f).toInt().coerceIn(0, 255)
                spannable.setSpan(BackgroundColorSpan(withAlpha(markerBgColor, bgA)), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        avgAlpha /= spans.size.coerceAtLeast(1)

        val boldTf = Typeface.create(tf, Typeface.BOLD)
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            this.textSize = textSize
            isFakeBoldText = true
            color = baseColor
            if (maxBlur > 0.6f) {
                maskFilter = BlurMaskFilter(maxBlur.coerceAtMost(8f), BlurMaskFilter.Blur.NORMAL)
            }
        }

        val layoutWidth = maxWidth.toInt().coerceAtLeast(80)
        val layout = StaticLayout.Builder.obtain(spannable, 0, spannable.length, tp, layoutWidth)
            .setAlignment(align)
            .setMaxLines(2)
            .setLineSpacing(0f, 1.08f)
            .setIncludePad(false)
            .build()

        val riseOffset = (1f - easeOutCubic((progress / 0.28f).coerceIn(0f, 1f))) * textSize * 0.28f
        canvas.save()
        canvas.translate(x, y + riseOffset)

        if (outlineColor != null && avgAlpha > 0.15f) {
            val op = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = boldTf
                this.textSize = textSize
                isFakeBoldText = true
                style = Paint.Style.STROKE
                strokeWidth = (textSize * 0.10f).coerceIn(2f, 8f)
                strokeJoin = Paint.Join.ROUND
                color = withAlpha(outlineColor, (255f * avgAlpha).toInt())
            }
            val outlineLayout = StaticLayout.Builder.obtain(sb.toString(), 0, sb.length, op, layoutWidth)
                .setAlignment(align)
                .setMaxLines(2)
                .setLineSpacing(0f, 1.08f)
                .setIncludePad(false)
                .build()
            outlineLayout.draw(canvas)
        }

        layout.draw(canvas)

        if (drawStrikethrough && progress > 0.28f) {
            val strikeP = easeOutCubic(((progress - 0.28f) / 0.22f).coerceIn(0f, 1f))
            val strikePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = strikeColor
                strokeWidth = (textSize * 0.09f).coerceIn(3f, 9f)
                strokeCap = Paint.Cap.ROUND
            }
            val lineCount = min(layout.lineCount, 2)
            for (li in 0 until lineCount) {
                val lx = layout.getLineLeft(li)
                val rx = layout.getLineRight(li)
                val cy = (layout.getLineTop(li) + layout.getLineBottom(li)) * 0.52f
                canvas.drawLine(lx - 4f, cy, lx + (rx - lx + 8f) * strikeP, cy, strikePaint)
            }
        }

        canvas.restore()
        return layout.height.toFloat()
    }

    /**
     * Draws bottom spoken subtitle inside a rounded capsule, chunking long sentences
     * cleanly and highlighting the currently spoken word (Bengali conjunct-safe).
     */
    fun drawActiveWordSubtitle(
        canvas: Canvas,
        text: String,
        w: Float,
        h: Float,
        progress: Float,
        tf: Typeface,
        pillColor: Int,
        baseTextColor: Int,
        activeWordColor: Int,
        borderColor: Int? = null,
        markerHighlight: Boolean = false,
        bottomMarginRatio: Float = 0.055f
    ) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        val words = splitWords(cleaned)
        if (words.isEmpty()) return

        val isPortrait = h > w * 1.05f
        val chunkSize = if (isPortrait) 6 else 9
        val totalChunks = ((words.size + chunkSize - 1) / chunkSize).coerceAtLeast(1)
        val clampedP = progress.coerceIn(0f, 0.9999f)
        val globalWordIdx = (clampedP * words.size).toInt().coerceIn(0, words.lastIndex)
        val chunkIdx = (globalWordIdx / chunkSize).coerceIn(0, totalChunks - 1)
        val startIdx = chunkIdx * chunkSize
        val endIdx = min(words.size, startIdx + chunkSize)
        val chunkWords = words.subList(startIdx, endIdx)
        val localActive = (globalWordIdx - startIdx).coerceIn(0, chunkWords.lastIndex)

        val sb = StringBuilder()
        var activeSpanStart = 0
        var activeSpanEnd = 0
        chunkWords.forEachIndexed { i, word ->
            if (i > 0) sb.append(' ')
            val st = sb.length
            sb.append(word)
            if (i == localActive) {
                activeSpanStart = st
                activeSpanEnd = sb.length
            }
        }

        val span = SpannableString(sb.toString())
        if (markerHighlight) {
            span.setSpan(BackgroundColorSpan(activeWordColor), activeSpanStart, activeSpanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            span.setSpan(ForegroundColorSpan(baseTextColor), activeSpanStart, activeSpanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        } else {
            span.setSpan(ForegroundColorSpan(activeWordColor), activeSpanStart, activeSpanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val baseSize = (min(w, h) * if (isPortrait) 0.041f else 0.036f).coerceIn(16f, 40f)
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = baseSize
            color = baseTextColor
        }
        val maxContentW = (w * if (isPortrait) 0.84f else 0.72f).toInt().coerceAtLeast(120)
        val layout = StaticLayout.Builder.obtain(span, 0, span.length, tp, maxContentW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(2)
            .setLineSpacing(0f, 1.12f)
            .setIncludePad(false)
            .build()

        var maxLineW = 0f
        for (i in 0 until layout.lineCount) {
            maxLineW = max(maxLineW, layout.getLineWidth(i))
        }
        val padX = baseSize * 0.85f
        val padY = baseSize * 0.44f
        val pillW = (maxLineW + padX * 2f).coerceAtMost(w * 0.92f)
        val pillH = layout.height + padY * 2f
        val cx = w * 0.5f
        val pillBottom = h - h * bottomMarginRatio
        val pillRect = RectF(cx - pillW * 0.5f, pillBottom - pillH, cx + pillW * 0.5f, pillBottom)
        val corner = (pillH * 0.42f).coerceAtMost(28f)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pillColor }
        canvas.drawRoundRect(pillRect, corner, corner, bgPaint)
        if (borderColor != null) {
            val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = borderColor
                style = Paint.Style.STROKE
                strokeWidth = 2.2f
            }
            canvas.drawRoundRect(pillRect, corner, corner, bp)
        }

        canvas.save()
        canvas.translate(cx - layout.width * 0.5f, pillRect.top + padY)
        layout.draw(canvas)
        canvas.restore()
    }

    fun easeOutCubic(x: Float): Float {
        val c = x.coerceIn(0f, 1f)
        return 1f - (1f - c).pow(3)
    }

    fun easeInOutCubic(x: Float): Float {
        val c = x.coerceIn(0f, 1f)
        return if (c < 0.5f) 4f * c * c * c else 1f - (-2f * c + 2f).pow(3) / 2f
    }

    fun easeOutBack(x: Float): Float {
        val c = x.coerceIn(0f, 1f)
        val c1 = 1.70158f
        val c3 = c1 + 1f
        return 1f + c3 * (c - 1f).pow(3) + c1 * (c - 1f).pow(2)
    }

    fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

    fun safeTextWidth(text: String, paint: Paint): Float = abs(paint.measureText(text))
}
