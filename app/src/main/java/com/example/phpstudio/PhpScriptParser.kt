package com.example.phpstudio

import org.json.JSONArray
import org.json.JSONObject

/**
 * Exact Gemini Prompt Builder & 3-Format Script Parser matching motion_video.php:
 * 1) Structured JSON array (with Python-dict-like single-quote fallback)
 * 2) Timestamped lines: [MM:SS - MM:SS] Title | Subtitle
 * 3) Plain Bengali/English script (auto-split into timed slides)
 */
object PhpScriptParser {

    val COPY_AI_PROMPT: String = """
You are a professional Bengali & English Motion Graphics Video Director.
Listen to my voiceover audio (or read my script) and return ONLY a valid JSON array of animated slides. Do NOT add markdown explanations or code fences outside the JSON.

Each object in the JSON array MUST contain these exact fields:
- "start": number (seconds, exact start matching spoken sentence in audio, e.g. 0.0)
- "end": number (seconds, exact end matching spoken sentence in audio, typically 4.0 to 10.0s — avg ~6-8s; NEVER cram choppy 2-3s splits)
- "title": string (short punchy 2-6 word headline in original Bengali or English matching the spoken subtitle)
- "subtitle": string (clear complete spoken sentence matching the audio, max 24 words)
- "cardStyle": string (one of: "spotlight", "split", "vs", "checklist", "hero", "flow", "quote", "stat")
- "sfx": string (one of exact 13 cues: "title_in", "card_in", "badge_pop", "correct", "wrong", "pop", "ui_click", "transition_swoosh", "draw_sketch", "arrow_whoosh", "shimmer", "mouse_click", "tick")
- "backdrop": string (optional, one of: "studio_obsidian", "studio_navy", "studio_emerald", "studio_crimson", "studio_cyber", "studio_amber", "studio_teal", "studio_indigo", "studio_slate", "studio_rose", "studio_sunset", "studio_ai_mosaic", "studio_bangladesh", "studio_finance", "studio_aurora", "studio_paper_light", "studio_cream_editorial", "studio_carbon")
- "customCardColors": object or null (optional: {"bg":"#1B160E","border":"#F5BE4B","accent":"#FFE082","titleColor":"#FFFBF0","subtitleColor":"#D8CAA8"})
- "customSvgIcon": string (optional: simple authentic SVG path "d" data on a 0..24 viewBox matching the subtitle meaning — the app animates it live with glow, breathing & draw-on motion!)
- "verdict": string (optional: "", "correct", "wrong", "warning", "offer", "info")
- "uiHint": string (optional: "", "button", "search", "toggle", "checkout")
- "camera": string (optional: "auto", "drone_aerial", "low_angle_hero", "high_angle_overview", "dolly_pull_out", "orbit_reveal", "whip_pan", "slow_push_in", "pan_left_right", "pan_right_left", "over_shoulder", "handheld_shake")
- "grade": string (optional film color look: "auto", "golden_hour", "teal_orange", "warm_doc", "moody_night", "newsroom", "village_natural", "none")
- "transition": string (optional cut style: "auto", "cross_dissolve", "light_leak", "whip_pan", "dip_black", "zoom_cut", "none")
- "ambience": string (optional realistic background sound bed: "none", "village", "rain", "market", "city", "newsroom")
- "director": object (optional cinema drama staging: {"scene_mode":"clean_cinema|drama_stage|classic","positioning":"seated_meeting|face_to_face_desk|standing_front_of_shop|group_circle","interaction":"handshake|hug|whisper|point_argue","grade":"...","transition":"...","ambience":"...","cast":[{"role":"host|father|mother|youth|farmer|doctor|teacher|shopkeeper|woman|elder|child|official","x":0.32,"y":0.78,"scale":1.0,"pose":"standing|sitting|walking|pointing|waving|praying","mood":"happy|sad|angry|shocked|thinking|serious","speaking":true,"facing":"right|left"}]})

CRITICAL ORIGINAL VISUALS RULE:
- Name the exact original brand/AI/MFS/product/tool/device/election-symbol mentioned in the audio/subtitle (e.g. bKash, Nagad, Rocket, ChatGPT, Gemini, Claude, YouTube, Facebook, Google, Daraz, ধানের শীষ, নৌকা প্রতীক, দাঁড়িপাল্লা, লাঙ্গল, হাতপাখা, শাপলা প্রতীক, ট্রাক প্রতীক, ছাতা প্রতীক, কাস্তে, মশাল, ব্যালট বক্স). NEVER output unrelated placeholder codes like "CF".
- For EVERY slide, include a matching expressive `"emoji": "..."` icon AND whenever ANY product, AI tool, gadget, app, brand, election/political symbol, or statistic/number is mentioned — especially MULTIPLE items in one slide — include ALL of them in order inside `"visuals": [{"type":"logo|icon|emoji|product|gadget|symbol|graph","name":"...","emoji":"...","values":[...],"labels":[...]}]`! The app keeps the subtitle card steady until the spoken sentence ends and reveals each emoji, logo, icon, product, AI tool, gadget, political symbol, or graph BIG, LIVE & ANIMATED right beside the text slide box!

Example JSON output:
[
  {
    "start": 0.0,
    "end": 6.5,
    "title": "ChatGPT নাকি Gemini?",
    "subtitle": "২০২৬ সালে কোন AI টুল আপনার অনলাইন ব্যবসা ও কাজ দ্রুত করবে?",
    "cardStyle": "vs",
    "sfx": "title_in",
    "backdrop": "studio_ai_mosaic",
    "customCardColors": null,
    "customSvgIcon": "",
    "verdict": "info",
    "uiHint": ""
  },
  {
    "start": 6.5,
    "end": 13.0,
    "title": "বিকাশ OTP কখনোই দেবেন না!",
    "subtitle": "ভুল করে পিন বা ওটিপি শেয়ার করলে আপনার অ্যাকাউন্ট ফাঁকা হতে পারে।",
    "cardStyle": "checklist",
    "sfx": "wrong",
    "backdrop": "studio_crimson",
    "customCardColors": null,
    "customSvgIcon": "",
    "verdict": "wrong",
    "uiHint": "toggle"
  }
]
    """.trimIndent()

    val SAMPLE_DEMO_SCRIPT: String = """
[
  {
    "start": 0.0,
    "end": 4.0,
    "title": "ChatGPT নাকি Gemini?",
    "subtitle": "২০২৬ সালে কোন AI টুল আপনার অনলাইন ব্যবসা দ্রুত বাড়াবে?",
    "cardStyle": "vs",
    "sfx": "title_in",
    "backdrop": "studio_ai_mosaic",
    "verdict": "info",
    "uiHint": ""
  },
  {
    "start": 4.0,
    "end": 8.0,
    "title": "বিকাশ ও নগদে নিরাপদ পেমেন্ট",
    "subtitle": "অনলাইনে অর্ডার পেলে সরাসরি bKash বা Nagad মার্চেন্ট ব্যবহার করুন।",
    "cardStyle": "flow",
    "sfx": "arrow_whoosh",
    "backdrop": "studio_rose",
    "verdict": "correct",
    "uiHint": "checkout"
  },
  {
    "start": 8.0,
    "end": 12.0,
    "title": "ভুলেও OTP শেয়ার করবেন না!",
    "subtitle": "প্রতারক চক্র ফোন করে ৳১০০০ টাকা বা পিন চাইলে সাথে সাথে ব্লক করুন।",
    "cardStyle": "checklist",
    "sfx": "wrong",
    "backdrop": "studio_crimson",
    "verdict": "wrong",
    "uiHint": "toggle"
  },
  {
    "start": 12.0,
    "end": 16.0,
    "title": "YouTube ও Facebook গ্রোথ সূত্র",
    "subtitle": "সঠিক কনটেন্ট + ধারাবাহিক পোস্টে মাসে আয় হবে ডাবল!",
    "cardStyle": "spotlight",
    "sfx": "shimmer",
    "backdrop": "studio_emerald",
    "customSvgIcon": "M12 2L15 8L22 9L17 14L18 21L12 18L6 21L7 14L2 9L9 8Z",
    "verdict": "correct",
    "uiHint": "button"
  }
]
    """.trimIndent()

    private val RANGE_REGEX = Regex(
        """^\[\s*(\d{1,2}):(\d{2}(?:\.\d+)?)\s*[-–—]\s*(\d{1,2}):(\d{2}(?:\.\d+)?)\s*]\s*(.+)$"""
    )

    /**
     * Parses any of the 3 supported script formats into typed [PhpStudioSlide] items.
     */
    fun parseScript(rawInput: String, theme: PhpStudioTheme = PhpStudioTheme.GOLD_DARK): List<PhpStudioSlide> {
        val cleaned = rawInput.trim()
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        if (cleaned.isEmpty()) return emptyList()

        // Format 1: Structured JSON array (or Python-dict-like single-quote fallback)
        if (cleaned.startsWith("[") || (cleaned.contains("{") && cleaned.contains("title"))) {
            val fromJson = tryParseJsonArray(cleaned, theme)
            if (fromJson.isNotEmpty()) return fromJson
        }

        // Format 2: Timestamped script lines [MM:SS - MM:SS] Title | Subtitle
        val lines = cleaned.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val timedSlides = mutableListOf<PhpStudioSlide>()
        for (line in lines) {
            val m = RANGE_REGEX.matchEntire(line) ?: continue
            val startSec = (m.groupValues[1].toFloatOrNull() ?: 0f) * 60f + (m.groupValues[2].toFloatOrNull() ?: 0f)
            val endSec = (m.groupValues[3].toFloatOrNull() ?: 0f) * 60f + (m.groupValues[4].toFloatOrNull() ?: startSec + 4f)
            val body = m.groupValues[5].trim()
            val (title, subtitle) = splitTitleSubtitle(body)
            val detectedBackdrop = StudioBackdrops.detectBackdropKey("$title $subtitle", theme)
            val verdict = PhpBrandCatalog.detectVerdictAndUi(title, subtitle)
            val sfx = when (verdict.verdict) {
                VerdictKind.CORRECT -> "correct"
                VerdictKind.WRONG -> "wrong"
                VerdictKind.WARNING -> "badge_pop"
                else -> if (timedSlides.isEmpty()) "title_in" else "transition_swoosh"
            }
            timedSlides.add(
                PhpStudioSlide(
                    startSec = startSec.coerceAtLeast(0f),
                    endSec = endSec.coerceAtLeast(startSec + 1.0f),
                    title = title,
                    subtitle = subtitle,
                    cardStyle = if (PhpBrandCatalog.resolveShowcase(title, subtitle).isComparison) "vs" else "spotlight",
                    sfx = sfx,
                    backdropKey = detectedBackdrop,
                    verdictHint = verdict.verdict.name.lowercase().takeIf { it != "none" }.orEmpty(),
                    uiHint = verdict.mockupType
                )
            )
        }
        if (timedSlides.isNotEmpty()) return timedSlides

        // Format 3: Plain Bengali/English script auto-split at natural sentence boundaries (~4–10s pacing)
        val rawChunks = cleaned.split(Regex("[\n।!?]+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val chunks = rawChunks.flatMap { ch ->
            val w = ch.split(Regex("\\s+")).filter { it.isNotBlank() }
            if (w.size <= 26) listOf(ch)
            else w.chunked(15).map { it.joinToString(" ") }
        }
        var cursor = 0f
        return chunks.mapIndexed { idx, chunk ->
            val wordCount = chunk.split(Regex("\\s+")).count { it.isNotBlank() }
            val dur = (2.4f + wordCount * 0.44f).coerceIn(3.0f, 11.0f)
            val (title, subtitle) = splitTitleSubtitle(chunk)
            val detectedBackdrop = StudioBackdrops.detectBackdropKey("$title $subtitle", theme)
            val verdict = PhpBrandCatalog.detectVerdictAndUi(title, subtitle)
            val sfx = when {
                verdict.verdict == VerdictKind.CORRECT -> "correct"
                verdict.verdict == VerdictKind.WRONG -> "wrong"
                idx == 0 -> "title_in"
                idx % 3 == 0 -> "card_in"
                else -> "transition_swoosh"
            }
            val slide = PhpStudioSlide(
                startSec = cursor,
                endSec = cursor + dur,
                title = title,
                subtitle = subtitle,
                cardStyle = when {
                    PhpBrandCatalog.resolveShowcase(title, subtitle).isComparison -> "vs"
                    PhpBrandCatalog.resolveShowcase(title, subtitle).isFlow -> "flow"
                    idx % 2 == 1 -> "checklist"
                    else -> "spotlight"
                },
                sfx = sfx,
                backdropKey = detectedBackdrop,
                verdictHint = verdict.verdict.name.lowercase().takeIf { it != "none" }.orEmpty(),
                uiHint = verdict.mockupType
            )
            cursor += dur
            slide
        }
    }

    private fun tryParseJsonArray(raw: String, theme: PhpStudioTheme): List<PhpStudioSlide> {
        val candidate = extractArraySubstring(raw)
        val arr = runCatching { JSONArray(candidate) }.getOrNull()
            ?: runCatching { JSONArray(normalizePythonDictToJson(candidate)) }.getOrNull()
            ?: return emptyList()

        val result = mutableListOf<PhpStudioSlide>()
        var fallbackCursor = 0f
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val rawStart = obj.optDouble("start", Double.NaN)
            val rawEnd = obj.optDouble("end", Double.NaN)
            val start = if (rawStart.isNaN()) fallbackCursor else rawStart.toFloat().coerceAtLeast(0f)
            val end = if (rawEnd.isNaN() || rawEnd <= start) start + 4f else rawEnd.toFloat()
            fallbackCursor = end

            val title = obj.optString("title", obj.optString("headline", obj.optString("text", ""))).trim()
            val subtitle = obj.optString("subtitle", obj.optString("subTitle", obj.optString("description", ""))).trim()
            if (title.isBlank() && subtitle.isBlank()) continue

            val cardStyle = obj.optString("cardStyle", obj.optString("card_style", "spotlight")).trim().ifBlank { "spotlight" }
            val sfx = obj.optString("sfx", if (i == 0) "title_in" else "transition_swoosh").trim()
                .let { PhpStudioSfx.fromKey(it)?.key ?: "transition_swoosh" }
            val backdrop = obj.optString("backdrop", obj.optString("scene", "")).trim()
                .ifBlank { StudioBackdrops.detectBackdropKey("$title $subtitle", theme) }
            val customColors = CustomCardColors.fromJson(obj.optJSONObject("customCardColors") ?: obj.optJSONObject("custom_card_colors"))
            val svgIcon = obj.optString("customSvgIcon", obj.optString("custom_svg_icon", "")).trim()
            val verdictHint = obj.optString("verdict", obj.optString("verdictHint", "")).trim()
            val uiHint = obj.optString("uiHint", obj.optString("ui_hint", "")).trim()

            result.add(
                PhpStudioSlide(
                    startSec = start,
                    endSec = end,
                    title = title,
                    subtitle = subtitle,
                    cardStyle = cardStyle,
                    sfx = sfx,
                    backdropKey = backdrop,
                    customCardColors = customColors,
                    customSvgIcon = svgIcon,
                    verdictHint = verdictHint,
                    uiHint = uiHint
                )
            )
        }
        return result
    }

    private fun extractArraySubstring(raw: String): String {
        val start = raw.indexOf('[')
        val end = raw.lastIndexOf(']')
        return if (start >= 0 && end > start) raw.substring(start, end + 1) else raw
    }

    /**
     * Converts Python-dict-like literals (single quotes, True/False/None, trailing commas)
     * into strict JSON safely without any eval().
     */
    private fun normalizePythonDictToJson(input: String): String {
        var s = input
            .replace(Regex("""\bTrue\b"""), "true")
            .replace(Regex("""\bFalse\b"""), "false")
            .replace(Regex("""\bNone\b"""), "null")
        // Replace single-quoted keys/values with double quotes safely
        val sb = StringBuilder(s.length)
        var inDouble = false
        var inSingle = false
        var escaped = false
        for (ch in s) {
            when {
                escaped -> {
                    sb.append(ch)
                    escaped = false
                }
                ch == '\\' -> {
                    sb.append(ch)
                    escaped = true
                }
                ch == '"' && !inSingle -> {
                    inDouble = !inDouble
                    sb.append(ch)
                }
                ch == '\'' && !inDouble -> {
                    inSingle = !inSingle
                    sb.append('"')
                }
                ch == '"' && inSingle -> {
                    sb.append("\\\"")
                }
                else -> sb.append(ch)
            }
        }
        // Remove trailing commas before } or ]
        return sb.toString().replace(Regex(""",\s*([}\]])"""), "$1")
    }

    private fun splitTitleSubtitle(raw: String): Pair<String, String> {
        val cleaned = raw.trim()
        if (cleaned.contains("|")) {
            val parts = cleaned.split("|", limit = 2)
            return parts[0].trim() to parts[1].trim()
        }
        // Strip leading [Speaker]: if present
        val withoutSpeaker = cleaned.replace(Regex("""^\[[^\]]+]\s*:\s*"""), "").trim()
        val words = withoutSpeaker.split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (words.size <= 5) {
            withoutSpeaker to ""
        } else {
            words.take(4).joinToString(" ") to words.drop(4).joinToString(" ")
        }
    }

    fun isPhpJsonScript(raw: String): Boolean {
        val trimmed = raw.trim()
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .trim()
        if (!trimmed.startsWith("[")) return false
        return trimmed.contains("\"title\"") || trimmed.contains("'title'") ||
            trimmed.contains("\"cardStyle\"") || trimmed.contains("\"customCardColors\"") ||
            trimmed.contains("\"customSvgIcon\"") || trimmed.contains("\"subtitle\"")
    }
}
