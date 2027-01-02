package com.example.phpstudio

import com.example.data.CameraFraming
import com.example.data.CastMode
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.CinemaCameraMode
import com.example.data.InteractionMode
import com.example.data.MotionSlide
import com.example.data.RoleplayCatalog
import com.example.data.ScenePositioning
import com.example.data.SfxCueType
import org.json.JSONArray
import org.json.JSONObject

/**
 * 100% offline, ZERO-eval safe typed representation of Gemini-generated Python/JSON slide blueprints.
 * The app contains NO built-in demo scenes, icons, logos, or characters on screen—every visual,
 * icon, logo, image shape, cartoon character/role, BGM, and SFX comes directly from the code
 * the user pastes from Gemini after giving Gemini their audio + Copy Gemini Prompt Form.
 */
sealed class BlueprintDrawOp {
    data class Circle(val cx: Float, val cy: Float, val r: Float, val colorHex: String, val fill: Boolean = true, val strokeWidth: Float = 2f) : BlueprintDrawOp()
    data class Rect(val x: Float, val y: Float, val w: Float, val h: Float, val colorHex: String, val radius: Float = 0.04f, val fill: Boolean = true, val strokeWidth: Float = 2f) : BlueprintDrawOp()
    data class Line(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val colorHex: String, val strokeWidth: Float = 3f) : BlueprintDrawOp()
    data class TextOp(val text: String, val x: Float, val y: Float, val size: Float = 0.09f, val colorHex: String = "#FFFFFF", val bold: Boolean = true) : BlueprintDrawOp()
    data class SvgPath(val d: String, val colorHex: String = "#FFFFFF", val fill: Boolean = false, val strokeWidth: Float = 3f) : BlueprintDrawOp()
    data class Badge(val label: String, val x: Float, val y: Float, val colorHex: String = "#F5BE4B", val textColorHex: String = "#0A0A0A") : BlueprintDrawOp()

    fun toJson(): JSONObject = JSONObject().apply {
        when (this@BlueprintDrawOp) {
            is Circle -> {
                put("type", "circle"); put("cx", cx); put("cy", cy); put("r", r)
                put("color", colorHex); put("fill", fill); put("stroke", strokeWidth)
            }
            is Rect -> {
                put("type", "rect"); put("x", x); put("y", y); put("w", w); put("h", h)
                put("color", colorHex); put("radius", radius); put("fill", fill); put("stroke", strokeWidth)
            }
            is Line -> {
                put("type", "line"); put("x1", x1); put("y1", y1); put("x2", x2); put("y2", y2)
                put("color", colorHex); put("stroke", strokeWidth)
            }
            is TextOp -> {
                put("type", "text"); put("text", text); put("x", x); put("y", y)
                put("size", size); put("color", colorHex); put("bold", bold)
            }
            is SvgPath -> {
                put("type", "path"); put("d", d); put("color", colorHex)
                put("fill", fill); put("stroke", strokeWidth)
            }
            is Badge -> {
                put("type", "badge"); put("label", label); put("x", x); put("y", y)
                put("color", colorHex); put("textColor", textColorHex)
            }
        }
    }

    companion object {
        fun fromJson(obj: JSONObject): BlueprintDrawOp? {
            val type = obj.optString("type", obj.optString("kind", "")).trim().lowercase()
            val color = obj.optString("color", obj.optString("strokeColor", obj.optString("fillColor", "#F5BE4B")))
            val stroke = obj.optDouble("stroke", obj.optDouble("strokeWidth", 3.0)).toFloat().coerceIn(0.5f, 16f)
            val fill = if (obj.has("fill")) obj.optBoolean("fill", true) else (type == "circle" || type == "rect")
            return when (type) {
                "circle" -> Circle(
                    cx = obj.optDouble("cx", 0.5).toFloat().coerceIn(0f, 1f),
                    cy = obj.optDouble("cy", 0.5).toFloat().coerceIn(0f, 1f),
                    r = obj.optDouble("r", 0.18).toFloat().coerceIn(0.02f, 0.6f),
                    colorHex = color,
                    fill = fill,
                    strokeWidth = stroke
                )
                "rect", "roundrect", "box" -> Rect(
                    x = obj.optDouble("x", 0.15).toFloat().coerceIn(0f, 1f),
                    y = obj.optDouble("y", 0.15).toFloat().coerceIn(0f, 1f),
                    w = obj.optDouble("w", 0.7).toFloat().coerceIn(0.02f, 1f),
                    h = obj.optDouble("h", 0.4).toFloat().coerceIn(0.02f, 1f),
                    colorHex = color,
                    radius = obj.optDouble("radius", 0.04).toFloat().coerceIn(0f, 0.3f),
                    fill = fill,
                    strokeWidth = stroke
                )
                "line", "arrow" -> Line(
                    x1 = obj.optDouble("x1", 0.1).toFloat().coerceIn(0f, 1f),
                    y1 = obj.optDouble("y1", 0.5).toFloat().coerceIn(0f, 1f),
                    x2 = obj.optDouble("x2", 0.9).toFloat().coerceIn(0f, 1f),
                    y2 = obj.optDouble("y2", 0.5).toFloat().coerceIn(0f, 1f),
                    colorHex = color,
                    strokeWidth = stroke
                )
                "text", "label" -> {
                    val txt = obj.optString("text", obj.optString("label", "")).trim()
                    if (txt.isEmpty()) null else TextOp(
                        text = txt.take(40),
                        x = obj.optDouble("x", 0.5).toFloat().coerceIn(0f, 1f),
                        y = obj.optDouble("y", 0.5).toFloat().coerceIn(0f, 1f),
                        size = obj.optDouble("size", 0.09).toFloat().coerceIn(0.03f, 0.35f),
                        colorHex = color.ifBlank { "#FFFFFF" },
                        bold = obj.optBoolean("bold", true)
                    )
                }
                "path", "svg", "svg_path" -> {
                    val d = obj.optString("d", obj.optString("path", "")).trim()
                    if (d.isEmpty()) null else SvgPath(
                        d = d.take(1800),
                        colorHex = color.ifBlank { "#FFFFFF" },
                        fill = obj.optBoolean("fill", false),
                        strokeWidth = stroke
                    )
                }
                "badge", "pill" -> {
                    val label = obj.optString("label", obj.optString("text", "")).trim()
                    if (label.isEmpty()) null else Badge(
                        label = label.take(28),
                        x = obj.optDouble("x", 0.5).toFloat().coerceIn(0f, 1f),
                        y = obj.optDouble("y", 0.5).toFloat().coerceIn(0f, 1f),
                        colorHex = color.ifBlank { "#F5BE4B" },
                        textColorHex = obj.optString("textColor", "#0A0A0A")
                    )
                }
                else -> null
            }
        }
    }
}

data class BlueprintLogoSpec(
    val name: String = "",
    val glyph: String = "",
    val primaryHex: String = "#F5BE4B",
    val secondaryHex: String = "#D9941E",
    val svgPath: String = ""
) {
    val isEmpty: Boolean get() = name.isBlank() && glyph.isBlank() && svgPath.isBlank()
    fun toJson(): JSONObject = JSONObject().apply {
        put("name", name)
        put("glyph", glyph)
        put("primary", primaryHex)
        put("secondary", secondaryHex)
        put("svg_path", svgPath)
    }
    companion object {
        fun fromJson(obj: JSONObject?): BlueprintLogoSpec? {
            if (obj == null) return null
            val cleanName = GeminiCodeBlueprint.cleanToken(obj.optString("name", obj.optString("brand", "")))
            val cleanGlyph = GeminiCodeBlueprint.cleanToken(obj.optString("glyph", obj.optString("short", "")))
            val cleanSvg = obj.optString("svg_path", obj.optString("svg", "")).trim()
            val spec = BlueprintLogoSpec(
                name = cleanName,
                glyph = cleanGlyph,
                primaryHex = obj.optString("primary", obj.optString("color", "#F5BE4B")).ifBlank { "#F5BE4B" },
                secondaryHex = obj.optString("secondary", obj.optString("bg", "#1E293B")).ifBlank { "#1E293B" },
                svgPath = cleanSvg
            )
            return if (spec.isEmpty) null else spec
        }
    }
}

data class BlueprintCartoonSpec(
    val needed: Boolean = false,
    val type: String = "", // e.g., "explainer", "shopkeeper", "farmer", "student", "doctor", "police", "family", "business"
    val role: String = "", // exact role played
    val pose: String = "standing", // standing, sitting, walking, pointing, talking, shocked, praying, crying
    val expression: String = "explaining", // happy, sad, angry, surprised, worried, serious, explaining
    val action: String = "", // what the character is doing physically
    val style: String = "2d_flat", // 2d_flat, minimal_vector, sticker, full_rig
    val partner: String = "",
    val partnerRole: String = "",
    val mode: String = "solo" // solo, dialogue, group, crowd
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("needed", needed)
        put("type", type)
        put("role", role)
        put("pose", pose)
        put("expression", expression)
        put("action", action)
        put("style", style)
        put("partner", partner)
        put("partner_role", partnerRole)
        put("mode", mode)
    }
    companion object {
        fun fromJson(obj: JSONObject?): BlueprintCartoonSpec? {
            if (obj == null) return null
            val role = obj.optString("role", obj.optString("character_role", "")).trim()
            val type = obj.optString("type", obj.optString("character", obj.optString("kind", ""))).trim()
            val needed = if (obj.has("needed")) obj.optBoolean("needed", false)
                else (role.isNotBlank() || type.isNotBlank() && !type.equals("none", ignoreCase = true))
            return BlueprintCartoonSpec(
                needed = needed,
                type = type,
                role = role,
                pose = obj.optString("pose", "standing").trim(),
                expression = obj.optString("expression", obj.optString("emotion", "explaining")).trim(),
                action = obj.optString("action", obj.optString("work", "")).trim(),
                style = obj.optString("style", obj.optString("cartoon_style", "2d_flat")).trim(),
                partner = obj.optString("partner", obj.optString("target_listener", "")).trim(),
                partnerRole = obj.optString("partner_role", "").trim(),
                mode = obj.optString("mode", obj.optString("interaction", "solo")).trim()
            )
        }
    }
}

/**
 * Represents a single visual element (logo, icon, emoji, product, gadget, or chart/graph)
 * inside a multi-item slide where the subtitle card stays steady and visuals cycle one-by-one.
 */
data class BlueprintVisualItem(
    val type: String = "logo", // "logo" | "icon" | "product" | "gadget" | "graph" | "emoji"
    val name: String = "",
    val emoji: String = "",
    val svgPath: String = "",
    val primaryHex: String = "#F5BE4B",
    val values: List<Float> = emptyList(),
    val labels: List<String> = emptyList()
) {
    val isEmpty: Boolean get() = name.isBlank() && emoji.isBlank() && svgPath.isBlank() && values.isEmpty()

    fun toJson(): JSONObject = JSONObject().apply {
        put("type", type)
        put("name", name)
        put("emoji", emoji)
        put("svg_path", svgPath)
        put("color", primaryHex)
        if (values.isNotEmpty()) put("values", JSONArray().apply { values.forEach { put(it.toDouble()) } })
        if (labels.isNotEmpty()) put("labels", JSONArray().apply { labels.forEach { put(it) } })
    }

    companion object {
        fun fromJson(obj: JSONObject?): BlueprintVisualItem? {
            if (obj == null) return null
            val rawType = obj.optString("type", obj.optString("kind", "logo")).trim().lowercase().ifBlank { "logo" }
            val cleanName = GeminiCodeBlueprint.cleanToken(
                obj.optString("name", obj.optString("label", obj.optString("title", obj.optString("brand", ""))))
            )
            val cleanEmoji = GeminiCodeBlueprint.cleanToken(obj.optString("emoji", ""))
            val cleanSvg = obj.optString("svg_path", obj.optString("svg", "")).trim()
            val color = obj.optString("color", obj.optString("primary", "#F5BE4B")).ifBlank { "#F5BE4B" }
            val valsArr = obj.optJSONArray("values") ?: obj.optJSONArray("data")
            val vals = buildList {
                if (valsArr != null) {
                    for (i in 0 until valsArr.length()) {
                        val v = valsArr.optDouble(i, Double.NaN)
                        if (!v.isNaN() && v.isFinite()) add(v.toFloat().coerceAtLeast(0f))
                    }
                }
            }
            val lblsArr = obj.optJSONArray("labels")
            val lbls = buildList {
                if (lblsArr != null) {
                    for (i in 0 until lblsArr.length()) {
                        val l = GeminiCodeBlueprint.cleanToken(lblsArr.optString(i, ""))
                        if (l.isNotBlank()) add(l.take(12))
                    }
                }
            }
            val item = BlueprintVisualItem(
                type = rawType,
                name = cleanName,
                emoji = cleanEmoji,
                svgPath = cleanSvg,
                primaryHex = color,
                values = vals,
                labels = lbls
            )
            return if (item.isEmpty) null else item
        }
    }
}

/**
 * Individual actor choreography spec from Gemini's Cinema & Drama Director blueprint.
 */
data class BlueprintActorSpec(
    val role: String = "youth",
    val name: String = "",
    val position: String = "center", // left | center_left | center | center_right | right | foreground | background
    val facing: String = "camera",   // left | right | camera
    val pose: String = "standing",
    val expression: String = "explaining",
    val action: String = "",
    val speaking: Boolean = false,
    val reaction: String = "",       // listening | shocked | nodding | laughing | sad | angry | thinking | agreeing | scared
    val prop: String = "",
    val entry: String = "static"     // static | walk_left | walk_right | pop_in
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("role", role)
        put("name", name)
        put("position", position)
        put("facing", facing)
        put("pose", pose)
        put("expression", expression)
        put("action", action)
        put("speaking", speaking)
        put("reaction", reaction)
        put("prop", prop)
        put("entry", entry)
    }

    companion object {
        fun fromJson(obj: JSONObject?): BlueprintActorSpec? {
            if (obj == null) return null
            val role = GeminiCodeBlueprint.cleanToken(
                obj.optString("role", obj.optString("character", obj.optString("type", "")))
            )
            if (role.isBlank()) return null
            return BlueprintActorSpec(
                role = role,
                name = GeminiCodeBlueprint.cleanToken(obj.optString("name", obj.optString("label", ""))),
                position = obj.optString("position", obj.optString("pos", obj.optString("spot", "center"))).trim().lowercase(),
                facing = obj.optString("facing", obj.optString("face", obj.optString("look", "camera"))).trim().lowercase(),
                pose = obj.optString("pose", "standing").trim().lowercase(),
                expression = obj.optString("expression", obj.optString("emotion", "explaining")).trim().lowercase(),
                action = GeminiCodeBlueprint.cleanToken(obj.optString("action", obj.optString("work", ""))),
                speaking = obj.optBoolean("speaking", obj.optBoolean("is_speaking", false)),
                reaction = obj.optString("reaction", obj.optString("listener_reaction", "")).trim().lowercase(),
                prop = GeminiCodeBlueprint.cleanToken(obj.optString("prop", "")),
                entry = obj.optString("entry", obj.optString("enter", "static")).trim().lowercase()
            )
        }
    }
}

/**
 * Cinema Camera shot, angle & movement spec from Gemini's Director blueprint.
 */
data class BlueprintCameraSpec(
    val mode: String = "auto",       // drone_aerial | wide_establishing | push_in | dolly_out | speaker_pan | dramatic_zoom | walk_track | handheld | low_angle | high_angle | orbit_reveal | whip_pan
    val angle: String = "eye_level", // eye_level | low | high | top_down | dutch
    val focus: String = "center",    // left | center | right | speaker | visual
    val letterbox: Boolean = false,
    val intensity: Float = 1.0f
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("mode", mode)
        put("angle", angle)
        put("focus", focus)
        put("letterbox", letterbox)
        put("intensity", intensity.toDouble())
    }

    companion object {
        fun fromJson(obj: JSONObject?): BlueprintCameraSpec? {
            if (obj == null) return null
            val rawMode = obj.optString("mode", obj.optString("shot", obj.optString("movement", "auto"))).trim().lowercase()
            val angle = obj.optString("angle", "eye_level").trim().lowercase()
            val focus = obj.optString("focus", obj.optString("target", "center")).trim().lowercase()
            val letterbox = obj.optBoolean("letterbox", obj.optBoolean("cinema_bars", false))
            val intensity = obj.optDouble("intensity", 1.0).toFloat().coerceIn(0.35f, 1.45f)
            return BlueprintCameraSpec(
                mode = rawMode.ifBlank { "auto" },
                angle = angle.ifBlank { "eye_level" },
                focus = focus.ifBlank { "center" },
                letterbox = letterbox,
                intensity = intensity
            )
        }
    }
}

/**
 * Full Drama & Cinema Director spec controlling cast count, exact actor staging,
 * interactions (35 Roleplay presets), camera angles/drone shots, and clean UI mode.
 */
data class BlueprintDirectorSpec(
    val sceneMode: String = "",      // "" | "clean_cinema" | "drama_stage" | "classic"
    val castCount: Int = 0,
    val positioning: String = "",    // desk_face_to_face | meeting_table | shop_counter | group_circle | stage_lineup | roleplay_duo
    val interaction: String = "",    // RoleplayPresetId key or Bengali hint
    val mood: String = "",
    val grade: String = "",          // golden_hour | teal_orange | warm_doc | moody_night | newsroom | village_natural | none
    val transition: String = "",     // cross_dissolve | light_leak | whip_pan | dip_black | zoom_cut | none
    val ambience: String = "",       // village | rain | market | city | newsroom | none
    val showDecor: Boolean? = null,  // null = follow user's global toggle; true/false = explicit override
    val camera: BlueprintCameraSpec? = null,
    val cast: List<BlueprintActorSpec> = emptyList()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("sceneMode", sceneMode)
        put("castCount", castCount)
        put("positioning", positioning)
        put("interaction", interaction)
        put("mood", mood)
        put("grade", grade)
        put("transition", transition)
        put("ambience", ambience)
        showDecor?.let { put("showDecor", it) }
        camera?.let { put("camera", it.toJson()) }
        if (cast.isNotEmpty()) {
            put("cast", JSONArray().apply { cast.forEach { put(it.toJson()) } })
        }
    }

    companion object {
        fun fromJson(obj: JSONObject?): BlueprintDirectorSpec? {
            if (obj == null) return null
            val castArr = obj.optJSONArray("cast") ?: obj.optJSONArray("actors") ?: obj.optJSONArray("characters")
            val castList = buildList {
                if (castArr != null) {
                    for (i in 0 until castArr.length()) {
                        val actorObj = castArr.optJSONObject(i)
                        if (actorObj != null) {
                            BlueprintActorSpec.fromJson(actorObj)?.let { add(it) }
                        } else {
                            val roleOnly = GeminiCodeBlueprint.cleanToken(castArr.optString(i, ""))
                            if (roleOnly.isNotBlank()) add(BlueprintActorSpec(role = roleOnly))
                        }
                    }
                }
            }
            val showDecor = if (obj.has("showDecor") || obj.has("show_decor")) {
                obj.optBoolean("showDecor", obj.optBoolean("show_decor", false))
            } else null
            return BlueprintDirectorSpec(
                sceneMode = obj.optString("sceneMode", obj.optString("scene_mode", obj.optString("style_mode", ""))).trim().lowercase(),
                castCount = obj.optInt("castCount", obj.optInt("cast_count", castList.size)).coerceIn(0, 12),
                positioning = obj.optString("positioning", obj.optString("stage_layout", obj.optString("blocking", ""))).trim().lowercase(),
                interaction = obj.optString("interaction", obj.optString("roleplay", obj.optString("drama_action", ""))).trim().lowercase(),
                mood = obj.optString("mood", "").trim().lowercase(),
                grade = obj.optString("grade", obj.optString("color_grade", obj.optString("lut", ""))).trim().lowercase(),
                transition = obj.optString("transition", obj.optString("cut", "")).trim().lowercase(),
                ambience = obj.optString("ambience", obj.optString("ambient", obj.optString("room_tone", ""))).trim().lowercase(),
                showDecor = showDecor,
                camera = BlueprintCameraSpec.fromJson(obj.optJSONObject("camera")),
                cast = castList
            )
        }
    }
}

data class BlueprintCustomSpec(
    val sceneDescription: String = "",
    val sceneTopHex: String = "",
    val sceneBottomHex: String = "",
    val sceneAccentHex: String = "",
    val imageLabel: String = "",
    val soundMood: String = "",
    val soundNote: String = "",
    val side: String = "", // "" (auto alternate) | "left" | "right"
    val uiMockup: String = "", // "" | "search" | "ai_chat" | "form" | "payment" | "website" | "app" | "social"
    val visualLabel: String = "",
    val uiQuery: String = "", // real search/prompt text typed live inside Google/YouTube/AI box
    val uiFields: List<String> = emptyList(), // real form fields auto-filled sequentially (e.g. "নাম: রহিম")
    val logo: BlueprintLogoSpec? = null,
    val cartoon: BlueprintCartoonSpec? = null,
    val drawOps: List<BlueprintDrawOp> = emptyList(),
    val visuals: List<BlueprintVisualItem> = emptyList(),
    val director: BlueprintDirectorSpec? = null
) {
    fun toJsonString(): String = JSONObject().apply {
        put("sceneDescription", sceneDescription)
        put("sceneTopHex", sceneTopHex)
        put("sceneBottomHex", sceneBottomHex)
        put("sceneAccentHex", sceneAccentHex)
        put("imageLabel", imageLabel)
        put("soundMood", soundMood)
        put("soundNote", soundNote)
        put("side", side)
        put("uiMockup", uiMockup)
        put("visualLabel", visualLabel)
        put("uiQuery", uiQuery)
        if (uiFields.isNotEmpty()) {
            put("uiFields", JSONArray().apply { uiFields.forEach { put(it) } })
        }
        logo?.let { put("logo", it.toJson()) }
        cartoon?.let { put("cartoon", it.toJson()) }
        if (drawOps.isNotEmpty()) {
            put("drawOps", JSONArray().apply { drawOps.forEach { put(it.toJson()) } })
        }
        if (visuals.isNotEmpty()) {
            put("visuals", JSONArray().apply { visuals.forEach { put(it.toJson()) } })
        }
        director?.let { put("director", it.toJson()) }
    }.toString()

    companion object {
        fun fromJsonString(raw: String?): BlueprintCustomSpec? {
            if (raw.isNullOrBlank()) return null
            return runCatching {
                val obj = JSONObject(raw)
                val opsArr = obj.optJSONArray("drawOps")
                val ops = buildList {
                    if (opsArr != null) {
                        for (i in 0 until opsArr.length()) {
                            opsArr.optJSONObject(i)?.let { BlueprintDrawOp.fromJson(it) }?.let { add(it) }
                        }
                    }
                }
                val fieldsArr = obj.optJSONArray("uiFields")
                val fields = buildList {
                    if (fieldsArr != null) {
                        for (i in 0 until fieldsArr.length()) {
                            val item = GeminiCodeBlueprint.cleanToken(fieldsArr.optString(i, ""))
                            if (item.isNotBlank()) add(item)
                        }
                    }
                }
                val visArr = obj.optJSONArray("visuals")
                val visItems = buildList {
                    if (visArr != null) {
                        for (i in 0 until visArr.length()) {
                            visArr.optJSONObject(i)?.let { BlueprintVisualItem.fromJson(it) }?.let { add(it) }
                        }
                    }
                }
                BlueprintCustomSpec(
                    sceneDescription = obj.optString("sceneDescription", ""),
                    sceneTopHex = obj.optString("sceneTopHex", ""),
                    sceneBottomHex = obj.optString("sceneBottomHex", ""),
                    sceneAccentHex = obj.optString("sceneAccentHex", ""),
                    imageLabel = GeminiCodeBlueprint.cleanToken(obj.optString("imageLabel", "")),
                    soundMood = obj.optString("soundMood", ""),
                    soundNote = obj.optString("soundNote", ""),
                    side = obj.optString("side", ""),
                    uiMockup = obj.optString("uiMockup", ""),
                    visualLabel = GeminiCodeBlueprint.cleanToken(obj.optString("visualLabel", "")),
                    uiQuery = GeminiCodeBlueprint.cleanToken(obj.optString("uiQuery", "")),
                    uiFields = fields,
                    logo = BlueprintLogoSpec.fromJson(obj.optJSONObject("logo")),
                    cartoon = BlueprintCartoonSpec.fromJson(obj.optJSONObject("cartoon")),
                    drawOps = ops,
                    visuals = visItems,
                    director = BlueprintDirectorSpec.fromJson(obj.optJSONObject("director"))
                )
            }.getOrNull()
        }
    }
}

object GeminiCodeBlueprint {

    /**
     * Exact copy-ready prompt form the user gives to Gemini along with their audio.
     * Gemini listens to the audio and returns Python code (`SLIDES = [...]`) describing
     * every scene, icon, logo, image draw shapes, cartoon character + role, BGM, and SFX.
     */
    val GEMINI_PYTHON_PROMPT: String = """
You are my Offline Motion Video Director & Python Blueprint Generator.
I am attaching my voiceover AUDIO file. Listen carefully to the entire audio in its ORIGINAL spoken language (Bengali or English).

IMPORTANT RULES:
- My Android app has NO built-in demo scenes. YOU must design every authentic visual element inside your Python code!
- Return ONLY clean, runnable-style Python code assigning a list called `SLIDES = [...]`. Do NOT add markdown explanations outside the Python code.
- Never use `eval`, imports, file I/O, or external URLs—only pure Python dicts, lists, strings, numbers, True/False/None.
- AUDIO-SYNCED NATURAL PACING: Listen to my audio waveform and keep timestamps (`start`, `end` in seconds) locked EXACTLY to complete spoken sentences — typically 4.0 to 10.0 seconds per slide (~6–8s ideal for Bengali ~120 wpm speech). NEVER cram choppy 2–3s splits that break sentences mid-thought!
- MANDATORY MATCHED EMOJI / BRAND LOGO / PRODUCT / AI TOOL / GADGET / POLITICAL SYMBOL ON EVERY SLIDE (CRITICAL):
  * For EVERY single slide matching the spoken words, ALWAYS provide a vivid, expressive `"icon": {"emoji": "..."}` (e.g. 🚀, 🤖, 📱, 💻, 🎧, 📷, 🎤, ⌚, 🛒, 📦, 💰, 📈, ⚠️, ✅, 🗳️, ⚖️, 🚤, 🌾, 📢, 🎓, 🏥, 🕌, 🏆, 💡, 🔒, 🔥, ⭐, etc.) AND whenever the sentence mentions ANY brand, app, AI tool, gadget, product, or election/political symbol, ALSO provide it inside `"logo"` and `"visuals": [...]`!
  * AI TOOLS & TECH BRANDS (`"type": "logo"`): ChatGPT, Gemini, Claude, Perplexity, Midjourney, Copilot, Meta AI, Grok, DeepSeek, Hugging Face, DeepL, ElevenLabs, Runway, NotebookLM, Gamma, Lovable, Canva, CapCut, Premiere Pro, DaVinci Resolve, Figma, Notion, Excel, GitHub, WordPress, Shopify, Google, Chrome, Gmail, Play Store, Google Maps, Android, Apple, Microsoft, Samsung, Tesla, Wi-Fi, YouTube, Facebook, Messenger, TikTok, Instagram, WhatsApp, Telegram, LinkedIn, X, Reddit, Discord, Zoom, Spotify, Netflix, Fiverr, Upwork, Daraz, Amazon, AliExpress, Pathao, foodpanda, Chaldal, bKash, Nagad, Rocket, Upay, Tap, CellFin, Visa, Mastercard, PayPal, Payoneer, Stripe, Binance.
  * GADGETS & PRODUCTS (`"type": "gadget"` or `"product"`): smartphone, laptop, computer, tablet, earbuds, headphones, camera, mic, speaker, smartwatch, keyboard, charger, powerbank, router, delivery, cart, product_box, shop, bank, wallet, cash_bundle, or grocery/homemade Bengali products (চাল, ডাল, তেল, লবণ, চিনি, মধু, ইত্যাদি).
  * ELECTION & POLITICAL SYMBOLS (`"type": "symbol"`): ধানের শীষ (paddy sheaf / BNP), নৌকা প্রতীক (boat / Awami League), দাঁড়িপাল্লা (scale / Jamaat), লাঙ্গল (plough / Jatiya Party), হাতপাখা (hand fan / Islami Andolan), শাপলা প্রতীক (shapla / NCP), ট্রাক প্রতীক (truck / Gono Odhikar), ছাতা প্রতীক (umbrella / LDP), কাস্তে (sickle / CPB), মশাল (torch / Jasod), ব্যালট বক্স (ballot box), জনসভা (rally), মিছিল, নির্বাচন.
  * NEVER output unrelated placeholder glyphs like `"CF"` unless the audio explicitly says Cellfin.
- ALL PRODUCTS, TOOLS & MULTI-ITEM SEQUENTIAL RULE (CRITICAL): Whenever the speaker mentions ANY product, tool, app, brand, device, emoji icon, political symbol, food/grocery item, or data/statistic—even **MULTIPLE names in ONE slide** (e.g. "ChatGPT, Gemini আর Claude", or "চাল, ডাল, তেল, লবণ", or "বিকাশ, নগদ, রকেট", or "ধানের শীষ, নৌকা, দাঁড়িপাল্লা")—include **ALL of them in spoken order** inside `"visuals": [...]`! For numbers/growth/profit/comparisons, include `"type": "graph"` with `"values"` & `"labels"`. Our Android app keeps the **subtitle text card box steady until the entire spoken sentence finishes**, while showing EVERY emoji, logo, icon, product, AI tool, gadget, political symbol, or graph **BIG, LIVE & ANIMATED one by one right beside the text slide box**!
- LIVE ANIMATION GUARANTEE: Our Android app automatically brings EVERY emoji icon, brand logo, product logo, AI tool, gadget, election/political symbol, SVG path, graph, and vector image you provide to **BIG LIVE floating/glowing/sparkling animated motion right beside the text slide box** in the video!

For EVERY slide segment in `SLIDES`, include ALL of these fields:
{
    "start": 0.0,                  # exact start time in seconds from audio
    "end": 6.5,                    # exact end time in seconds matching full spoken sentence (4–10s ideal)
    "title": "...",                # SHORT single-line punchy headline (displayed BIG at top with matching icon/emoji)
    "subtitle": "...",             # complete spoken sentence matching audio (stays steady inside card box until spoken sentence ends!)
    "spoken_text": "...",          # exact spoken line transcribed from audio
    "side": "auto",                # "auto" (alternates left/right per slide) | "left" | "right" (subtitle card side)
    "cardStyle": "spotlight",      # spotlight | split | vs | checklist | hero | flow | quote | stat
    "ui_mockup": "",               # "" | "search" | "ai_chat" | "form" | "payment" | "website" | "app" | "social"
    "ui_query": "",                # exact text to TYPE LIVE in Google/YouTube/ChatGPT/Gemini search or prompt box
    "ui_fields": [],               # e.g. ["নাম: আব্দুল্লাহ", "মোবাইল: 017XXXXXXXX", "ঠিকানা: ঢাকা"] for live form auto-fill
    "visual_label": "",            # clear name matching the subtitle & authentic logo / emoji / brand / AI tool / gadget / product / political symbol (NO curly braces!)
    "visuals": [                   # LIST EVERY product, AI tool, app, brand, gadget, election symbol, emoji, or graph mentioned in this slide IN ORDER!
        {"type": "logo", "name": "ChatGPT", "emoji": "🤖", "svg_path": "", "color": "#10A37F"},
        {"type": "gadget", "name": "smartphone", "emoji": "📱", "color": "#38BDF8"},
        {"type": "symbol", "name": "দাঁড়িপাল্লা", "emoji": "⚖️", "color": "#22C55E"},
        {"type": "emoji", "name": "ভোট", "emoji": "🗳️", "color": "#F5BE4B"},
        {"type": "graph", "name": "ব্যবসায়িক গ্রোথ", "values": [25, 55, 85], "labels": ["মাস ১", "মাস ২", "মাস ৩"], "color": "#F5BE4B"}
    ],
    "scene": {
        "backdrop": "studio_obsidian",   # color mood key (or custom colors below)
        "description": "...",            # exact background scenery mood (river, mountain, market, bus, launch, train, metro, bridge, village, world)
        "colors": {"top": "#0F172A", "bottom": "#020617", "accent": "#F5BE4B"}
    },
    "icon": {
        "emoji": "🚀",             # REQUIRED: vivid expressive emoji matching the SUBTITLE words (shown BIG & LIVE animated beside the text slide box!)
        "svg_path": ""             # optional clean 0..24 SVG path matching subtitle (leave "" if using brand logo/symbol/emoji!)
    },
    "logo": {                      # Primary brand/tool/AI/MFS/product/election-symbol when mentioned in subtitle!
        "name": "",                # exact real name e.g., bKash, Nagad, Rocket, ChatGPT, Gemini, Claude, YouTube, Facebook, Daraz, ধানের শীষ, নৌকা প্রতীক, দাঁড়িপাল্লা
        "glyph": "",               # short authentic mark (leave "" if no brand spoken — NEVER invent random letters like "CF"!)
        "primary": "#F5BE4B",
        "secondary": "#1E293B",
        "svg_path": ""
    },
    "image": {                     # optional colorful procedural vector illustration matching the subtitle (normalized 0.0..1.0 box — animated live!)
        "label": "...",            # short name/caption shown below the visual
        "shapes": []               # leave [] if using big live emoji/logo/product/gadget/symbol, or draw custom normalized shapes!
    },
    "cartoon": {                   # optional cartoon character & role
        "needed": False,
        "type": "none",
        "role": "",
        "pose": "talking",
        "expression": "explaining",
        "action": "",
        "style": "2d_flat",
        "partner": "",
        "partner_role": "",
        "mode": "solo"
    },
    "camera": {                    # CINEMA CAMERA DIRECTION — drone shots, angles, pans, zooms!
        "mode": "drone_aerial",    # drone_aerial | wide_establishing | push_in | dolly_out | speaker_pan | dramatic_zoom | walk_track | handheld | low_angle | high_angle | orbit_reveal | whip_pan
        "angle": "eye_level",      # eye_level | low | high | top_down | dutch
        "focus": "speaker",        # left | center | right | speaker | visual
        "letterbox": False,        # True for 2.39:1 cinema black bars on dramatic scenes
        "intensity": 1.0           # 0.5 (subtle) to 1.3 (dramatic)
    },
    "director": {                  # CINEMA & DRAMA DIRECTOR — use "drama_stage" for acting/story/dialogue scenes, "clean_cinema" for clean explainer slides!
        "scene_mode": "clean_cinema",  # clean_cinema | drama_stage | classic
        "positioning": "desk_face_to_face", # desk_face_to_face | meeting_table | shop_counter | group_circle | stage_lineup | roleplay_duo
        "interaction": "",         # optional 35 acting presets: bargaining, giving_money, handing_goods, serving_tea, handshake, salam, namaskar, whispering, kolakuli, emotional_hug, comforting_pat, blessing_head, hold_hand_stop, folded_apology, ear_hold_apology, kodombusi, kneeling_plea, pointing_scold, ear_pull, mocking_taunt, collar_grab, sulking_turn, help_elder_walk, help_fallen_up, give_medicine, offer_seat
        "cast_count": 2,
        "grade": "golden_hour",    # 2027 cinema color grade: golden_hour | teal_orange | warm_doc | moody_night | newsroom | village_natural
        "transition": "cross_dissolve", # cross_dissolve | light_leak | whip_pan | dip_black | zoom_cut
        "ambience": "village",     # subtle real-world ambient bed: village | rain | market | city | newsroom | none
        "show_decor": False,       # False = clean cinematic (no cluttered arrows/cursor/extra hands); True = classic arrows & cursor
        "cast": [                  # EXACT WHO IS WHERE, FACING, POSE, EMOTION, SPEAKING & REACTION!
            {
                "role": "youth",   # e.g., youth, businessman, farmer, doctor, teacher, student, mother, father, elder, police, shopkeeper, leader, journalist, delivery_rider, worker, housewife, girl, boy
                "name": "",        # short Bengali speaker label shown on active subtitle bar
                "position": "left", # left | center_left | center | center_right | right | foreground | background
                "facing": "right", # left | right | camera
                "pose": "talking", # standing | sitting | walking | running | praying | phone_call | talking | pointing | working
                "expression": "explaining", # happy | sad | angry | surprised | shocked | worried | serious | explaining | crying
                "action": "",
                "speaking": True,
                "reaction": "",    # for listeners: listening | nodding | shocked | laughing | sad | angry | thinking | agreeing | scared
                "prop": "",
                "entry": "static"  # static | walk_left | walk_right | pop_in
            }
        ]
    },
    "sound": {
        "sfx": "title_in",         # one of: title_in, card_in, badge_pop, correct, wrong, pop, ui_click, transition_swoosh, draw_sketch, arrow_whoosh, shimmer, mouse_click, tick
        "secondary_sfx": "mouse_click",
        "bgm": "corporate",        # corporate | suspense | uplifting | news | emotional | tech | village | action | islamic | none
        "note": ""
    },
    "verdict": "",                 # "" | correct | wrong | warning | offer | info
    "ui_hint": "",                 # "" | button | search | toggle | checkout | website | app
    "customCardColors": None       # optional {"bg":"#1B160E","border":"#F5BE4B","accent":"#FFE082","titleColor":"#FFFBF0","subtitleColor":"#D8CAA8"}
}

CINEMA DIRECTOR RULES:
- For any story, conversation, drama, village/family/office/shop/election/news scene: set `"director.scene_mode": "drama_stage"`, specify exact `"cast"` (how many actors, exact roles, positions, facing, who is speaking vs listener reaction, entry walk), pick matching `"interaction"` preset, and vary `"camera.mode"` across slides (`drone_aerial` for opening establishing shots, `speaker_pan` for dialogues, `dramatic_zoom` for emotional peaks, `low_angle` for powerful/hero moments, `orbit_reveal` for reveals, `walk_track` for walking scenes, `dolly_out` for endings)!
- For explainer/product/AI/tech/election-info slides: use `"director.scene_mode": "clean_cinema"`, keep `"show_decor": False` so the slide stays crisp, breathable, and never cluttered!
- Keep every vivid matching emoji icon AND every mentioned product, AI tool, gadget, brand logo, election/political symbol, and graph in `"visuals"` on every slide!

Output ONLY `SLIDES = [ ... ]` synced accurately to my attached audio from 0.0 seconds to the very end.
    """.trimIndent()

    /**
     * Strips stray JSON/Python braces, quotes, and extracts the clean readable value
     * if a malformed dict string like "{'name': 'bKash'}" was passed instead of a JSONObject.
     */
    fun cleanToken(raw: String): String {
        val t = raw.trim()
        if (t.isBlank()) return ""
        // If it looks like a stringified Python/JSON dict, try extracting name/brand/label/emoji value
        if (t.contains("{") || t.contains("}") || (t.contains(":") && (t.contains("'") || t.contains("\"")))) {
            val match = Regex("""["']?(?:name|brand|label|title|emoji|value|text|glyph)["']?\s*:\s*["']([^"'\{\}\[\]]+)["']""", RegexOption.IGNORE_CASE)
                .find(t)?.groupValues?.getOrNull(1)
            if (!match.isNullOrBlank()) {
                return match.trim()
            }
            val cleaned = t.map { ch ->
                if (ch == '{' || ch == '}' || ch == '[' || ch == ']' || ch == '"' || ch == '\'' || ch == '`' || ch == '\\') ' ' else ch
            }.joinToString("")
                .replace(Regex("""\s+"""), " ")
                .trim()
            return if (cleaned.contains(":") || cleaned.length <= 1 && !cleaned.any { it.isLetterOrDigit() }) "" else cleaned
        }
        return t.filterNot { it == '{' || it == '}' || it == '[' || it == ']' }.trim()
    }

    /**
     * Checks whether a Unicode codepoint is part of an emoji glyph, flag pair, or pictorial symbol.
     */
    private fun isEmojiCodePoint(cp: Int): Boolean {
        return cp in 0x1F000..0x1FAFF ||
            cp in 0x2600..0x27BF ||
            cp in 0x2300..0x23FF ||
            cp in 0x2B00..0x2BFF ||
            cp in 0x1F1E6..0x1F1FF ||
            cp == 0x203C || cp == 0x2049 || cp == 0x2139 ||
            cp in 0x2194..0x21AA ||
            cp == 0x25AA || cp == 0x25AB || cp == 0x25B6 || cp == 0x25C0 ||
            cp in 0x25FB..0x25FE ||
            cp == 0x2934 || cp == 0x2935 ||
            cp == 0x3030 || cp == 0x303D || cp == 0x3297 || cp == 0x3299 ||
            cp == 0x00A9 || cp == 0x00AE || cp == 0x2122
    }

    /**
     * Extracts all full Unicode emoji grapheme sequences (including ZWJ, VS-16, skin tones & flag pairs)
     * from any Bengali or English string in exact appearance order.
     */
    fun extractAllEmojis(text: String, limit: Int = 8): List<String> {
        if (text.isBlank()) return emptyList()
        val found = mutableListOf<String>()
        var i = 0
        while (i < text.length && found.size < limit) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            if (isEmojiCodePoint(cp)) {
                val sb = StringBuilder()
                sb.appendCodePoint(cp)
                var j = i + charCount
                // Consume regional indicator pair (e.g. 🇧🇩)
                if (cp in 0x1F1E6..0x1F1FF && j < text.length) {
                    val nextCp = text.codePointAt(j)
                    if (nextCp in 0x1F1E6..0x1F1FF) {
                        sb.appendCodePoint(nextCp)
                        j += Character.charCount(nextCp)
                    }
                }
                // Consume variation selectors, skin-tone modifiers, keycap & ZWJ emoji chains
                while (j < text.length) {
                    val nextCp = text.codePointAt(j)
                    val nextCount = Character.charCount(nextCp)
                    when {
                        nextCp == 0xFE0F || nextCp == 0xFE0E || nextCp == 0x20E3 || nextCp in 0x1F3FB..0x1F3FF -> {
                            sb.appendCodePoint(nextCp)
                            j += nextCount
                        }
                        nextCp == 0x200D && j + nextCount < text.length -> {
                            val afterZwj = text.codePointAt(j + nextCount)
                            if (isEmojiCodePoint(afterZwj)) {
                                sb.appendCodePoint(nextCp)
                                sb.appendCodePoint(afterZwj)
                                j += nextCount + Character.charCount(afterZwj)
                            } else break
                        }
                        else -> break
                    }
                }
                val token = sb.toString()
                if (token.isNotBlank() && token !in found) found.add(token)
                i = j
            } else {
                i += charCount
            }
        }
        return found
    }

    /** Returns the first complete Unicode emoji found in [text], or empty string if none. */
    fun extractFirstEmoji(text: String): String = extractAllEmojis(text, limit = 1).firstOrNull().orEmpty()

    /** Returns true when [raw] consists solely of emoji grapheme(s) / symbols (handles ZWJ & flag sequences). */
    fun isPureEmojiToken(raw: String): Boolean {
        val t = raw.trim()
        if (t.isEmpty() || t.length > 16) return false
        val extracted = extractFirstEmoji(t)
        return extracted.isNotEmpty() && t.replace(" ", "").length == extracted.length
    }

    /**
     * Detects whether pasted text looks like Gemini Python code or structured JSON blueprint.
     */
    fun isCodeBlueprint(raw: String): Boolean {
        val t = raw.trim()
        if (t.isEmpty()) return false
        return t.contains("SLIDES", ignoreCase = true) && t.contains("[") ||
            t.contains("SCENES", ignoreCase = true) && t.contains("[") ||
            t.contains("```python", ignoreCase = true) ||
            t.contains("```json", ignoreCase = true) ||
            (t.contains("{") && t.contains("}") && (
                t.contains("title") || t.contains("cartoon") || t.contains("scene") ||
                    t.contains("sound") || t.contains("drawOps") || t.contains("shapes")
                ))
    }

    /**
     * Safely parses Gemini Python code (`SLIDES = [...]`), JSON arrays, wrapper objects,
     * timestamped lines, or plain text into [MotionSlide] objects WITHOUT any eval/exec.
     */
    fun parseToMotionSlides(rawInput: String, theme: PhpStudioTheme = PhpStudioTheme.GOLD_DARK): List<MotionSlide> {
        val stripped = stripCodeFencesAndComments(rawInput)
        if (stripped.isBlank()) return emptyList()

        // 1. Try structured Python list / JSON array / {"slides": [...]}
        val jsonArr = extractJsonArray(stripped)
        if (jsonArr != null && jsonArr.length() > 0) {
            val out = mutableListOf<MotionSlide>()
            var cursorSec = 0f
            for (i in 0 until jsonArr.length()) {
                val obj = jsonArr.optJSONObject(i) ?: continue
                val slide = convertJsonObjectToSlide(obj, i, cursorSec, theme) ?: continue
                cursorSec = slide.endMs / 1000f
                out.add(slide.copy(index = out.size))
            }
            if (out.isNotEmpty()) return out
        }

        // 2. Fall back to PhpScriptParser (handles [MM:SS - MM:SS] Title | Subtitle and plain text)
        val fallback = PhpScriptParser.parseScript(rawInput, theme)
        return PhpStudioSyncHelper.phpSlidesToMotionSlides(fallback, theme)
    }

    private fun convertJsonObjectToSlide(
        obj: JSONObject,
        index: Int,
        fallbackStartSec: Float,
        theme: PhpStudioTheme
    ): MotionSlide? {
        val startRaw = obj.optDouble("start", obj.optDouble("startSec", obj.optDouble("from", Double.NaN)))
        val endRaw = obj.optDouble("end", obj.optDouble("endSec", obj.optDouble("to", Double.NaN)))
        val startSec = if (startRaw.isNaN()) fallbackStartSec else startRaw.toFloat().coerceAtLeast(0f)
        val endSec = if (endRaw.isNaN() || endRaw <= startSec) startSec + 4f else endRaw.toFloat()

        val title = obj.optString("title", obj.optString("headline", "")).trim()
        val subtitle = obj.optString("subtitle", obj.optString("description", obj.optString("sub", ""))).trim()
        val spoken = obj.optString("spoken_text", obj.optString("spokenText", obj.optString("dialogue", obj.optString("text", "")))).trim()
        val displayTitle = title.ifBlank { spoken.take(56) }.ifBlank { return null }

        // Scene object or string
        val sceneObj = obj.optJSONObject("scene")
        val sceneStr = if (sceneObj == null) obj.optString("scene", "") else ""
        val sceneColors = sceneObj?.optJSONObject("colors")
        val backdropKey = sceneObj?.optString("backdrop", "")?.takeIf { it.isNotBlank() }
            ?: obj.optString("backdrop", "").takeIf { it.isNotBlank() }
            ?: sceneStr.takeIf { it.isNotBlank() }
            ?: StudioBackdrops.detectBackdropKey("$displayTitle $subtitle $spoken", theme)
        val sceneDesc = sceneObj?.optString("description", "")?.ifBlank { sceneStr }.orEmpty()

        // Icon object or strings (sanitized so raw '{' never leaks) + auto-extract inline emojis!
        val iconObj = obj.optJSONObject("icon")
        val rawEmoji = iconObj?.optString("emoji", "")?.ifBlank { obj.optString("emoji", "") }
            ?: obj.optString("emoji", "")
        val directEmoji = cleanToken(rawEmoji)
        val iconEmoji = directEmoji.ifBlank {
            extractFirstEmoji(displayTitle)
                .ifBlank { extractFirstEmoji(subtitle) }
                .ifBlank { extractFirstEmoji(spoken) }
        }
        val svgIcon = iconObj?.optString("svg_path", iconObj.optString("svg", ""))
            ?.ifBlank { obj.optString("customSvgIcon", obj.optString("custom_svg_icon", "")) }
            ?: obj.optString("customSvgIcon", obj.optString("custom_svg_icon", ""))

        // Logo object OR string (even if Python single-quoted dict string like "{'name': 'bKash'}")
        val logoSpec = BlueprintLogoSpec.fromJson(obj.optJSONObject("logo"))
            ?: obj.optString("logo", "").trim().takeIf { it.isNotBlank() }?.let { rawLogo ->
                val cleaned = cleanToken(rawLogo)
                if (cleaned.isNotBlank()) {
                    val matched = PhpBrandCatalog.resolveBrands(cleaned, "", maxCount = 1).firstOrNull()
                    BlueprintLogoSpec(
                        name = matched?.displayName ?: cleaned,
                        glyph = matched?.shortGlyph ?: cleaned.split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
                    )
                } else null
            }

        // Image / procedural vector draw shapes
        val imageObj = obj.optJSONObject("image")
        val imageLabel = cleanToken(
            imageObj?.optString("label", imageObj.optString("description", ""))
                ?.ifBlank { obj.optString("imageLabel", "") }.orEmpty()
        )
        val shapesArr = imageObj?.optJSONArray("shapes")
            ?: obj.optJSONArray("shapes")
            ?: obj.optJSONArray("drawOps")
            ?: obj.optJSONArray("draw_ops")
        val drawOps = buildList {
            if (shapesArr != null) {
                for (k in 0 until shapesArr.length()) {
                    shapesArr.optJSONObject(k)?.let { BlueprintDrawOp.fromJson(it) }?.let { add(it) }
                }
            }
        }

        // Cartoon & roleplay spec
        val cartoonObj = obj.optJSONObject("cartoon") ?: obj.optJSONObject("character")
        val cartoonSpec = BlueprintCartoonSpec.fromJson(cartoonObj)
            ?: cleanToken(obj.optString("character_role", obj.optString("role", ""))).takeIf { it.isNotBlank() }?.let { r ->
                BlueprintCartoonSpec(
                    needed = true,
                    type = cleanToken(obj.optString("character_type", r)).ifBlank { r },
                    role = r,
                    pose = obj.optString("pose", "talking"),
                    expression = obj.optString("emotion", "explaining"),
                    action = cleanToken(obj.optString("character_action", ""))
                )
            }

        // Sound / SFX / BGM spec
        val soundObj = obj.optJSONObject("sound")
        val rawSfx = soundObj?.optString("sfx", "")?.ifBlank { obj.optString("sfx", "") }
            ?: obj.optString("sfx", if (index == 0) "title_in" else "transition_swoosh")
        val sfxEnum = PhpStudioSfx.fromKey(rawSfx) ?: PhpStudioSfx.TRANSITION_SWOOSH
        val secSfxKey = soundObj?.optString("secondary_sfx", "")?.ifBlank { obj.optString("secondarySfx", "") }.orEmpty()
        val bgmMood = soundObj?.optString("bgm", "")?.ifBlank { obj.optString("bgm", obj.optString("music", "")) }.orEmpty()
        val soundNote = soundObj?.optString("note", "").orEmpty()

        val cardStyle = obj.optString("cardStyle", obj.optString("card_style", obj.optString("layout", "spotlight")))
            .trim().ifBlank { if (cartoonSpec?.needed == true) "cartoon_stage" else "spotlight" }
        val verdictHint = obj.optString("verdict", obj.optString("verdictHint", "")).trim()
        val uiHint = obj.optString("ui_hint", obj.optString("uiHint", "")).trim()
        val customColors = CustomCardColors.fromJson(obj.optJSONObject("customCardColors") ?: obj.optJSONObject("custom_card_colors"))

        val sidePref = obj.optString("side", obj.optString("card_side", "")).trim().lowercase()
        val uiMockupPref = obj.optString("ui_mockup", obj.optString("uiMockup", "")).trim().lowercase()
        val uiQuery = cleanToken(obj.optString("ui_query", obj.optString("uiQuery", "")))
        val uiFieldsArr = obj.optJSONArray("ui_fields") ?: obj.optJSONArray("uiFields")
        val uiFields = buildList {
            if (uiFieldsArr != null) {
                for (k in 0 until uiFieldsArr.length()) {
                    val f = cleanToken(uiFieldsArr.optString(k, ""))
                    if (f.isNotBlank()) add(f)
                }
            }
        }
        val visualLabel = cleanToken(obj.optString("visual_label", obj.optString("visualLabel", "")))
            .ifBlank { logoSpec?.name.orEmpty() }
            .ifBlank { imageLabel }

        val parsedVisuals = buildList {
            val visArr = obj.optJSONArray("visuals") ?: obj.optJSONArray("items") ?: obj.optJSONArray("graphics")
            if (visArr != null) {
                for (k in 0 until visArr.length()) {
                    val vObj = visArr.optJSONObject(k)
                    if (vObj != null) {
                        BlueprintVisualItem.fromJson(vObj)?.let { add(it) }
                    } else {
                        val strVal = cleanToken(visArr.optString(k, ""))
                        if (strVal.isNotBlank()) {
                            add(BlueprintVisualItem(type = "logo", name = strVal))
                        }
                    }
                }
            }
            val logosArr = obj.optJSONArray("logos")
            if (logosArr != null) {
                for (k in 0 until logosArr.length()) {
                    val lObj = logosArr.optJSONObject(k)
                    if (lObj != null) {
                        BlueprintVisualItem.fromJson(lObj)?.let { add(it.copy(type = "logo")) }
                    } else {
                        val strVal = cleanToken(logosArr.optString(k, ""))
                        if (strVal.isNotBlank()) add(BlueprintVisualItem(type = "logo", name = strVal))
                    }
                }
            }
            val iconsArr = obj.optJSONArray("icons")
            if (iconsArr != null) {
                for (k in 0 until iconsArr.length()) {
                    val iObj = iconsArr.optJSONObject(k)
                    if (iObj != null) {
                        BlueprintVisualItem.fromJson(iObj)?.let { add(it) }
                    } else {
                        val strVal = cleanToken(iconsArr.optString(k, ""))
                        if (strVal.isNotBlank()) {
                            val isEmoji = isPureEmojiToken(strVal)
                            add(BlueprintVisualItem(type = if (isEmoji) "emoji" else "icon", name = if (isEmoji) "" else strVal, emoji = if (isEmoji) strVal else extractFirstEmoji(strVal)))
                        }
                    }
                }
            }
            val symbolsArr = obj.optJSONArray("symbols") ?: obj.optJSONArray("party_symbols")
            if (symbolsArr != null) {
                for (k in 0 until symbolsArr.length()) {
                    val sObj = symbolsArr.optJSONObject(k)
                    if (sObj != null) {
                        BlueprintVisualItem.fromJson(sObj)?.let { add(it.copy(type = "symbol")) }
                    } else {
                        val strVal = cleanToken(symbolsArr.optString(k, ""))
                        if (strVal.isNotBlank()) {
                            val em = extractFirstEmoji(strVal)
                            val nm = if (em.isNotBlank()) strVal.replace(em, "").trim() else strVal
                            add(BlueprintVisualItem(type = "symbol", name = nm, emoji = em))
                        }
                    }
                }
            }
            val singleSymbol = cleanToken(obj.optString("symbol", obj.optString("party_symbol", "")))
            if (singleSymbol.isNotBlank()) {
                val em = extractFirstEmoji(singleSymbol)
                val nm = if (em.isNotBlank()) singleSymbol.replace(em, "").trim() else singleSymbol
                add(BlueprintVisualItem(type = "symbol", name = nm, emoji = em))
            }
            val graphObj = obj.optJSONObject("graph") ?: obj.optJSONObject("chart")
            if (graphObj != null) {
                BlueprintVisualItem.fromJson(graphObj)?.let { add(it.copy(type = "graph")) }
            }
        }

        // Cinema & Drama Director parsing (supports nested "director"/"camera"/"cast" OR top-level shortcuts!)
        val topCameraSpec = BlueprintCameraSpec.fromJson(obj.optJSONObject("camera"))
        val rawDirectorObj = obj.optJSONObject("director") ?: obj.optJSONObject("cinema")
        val parsedDirectorBase = BlueprintDirectorSpec.fromJson(rawDirectorObj)
        val topCastArr = obj.optJSONArray("cast") ?: obj.optJSONArray("actors")
        val topCastList = buildList {
            if (topCastArr != null) {
                for (k in 0 until topCastArr.length()) {
                    val aObj = topCastArr.optJSONObject(k)
                    if (aObj != null) {
                        BlueprintActorSpec.fromJson(aObj)?.let { add(it) }
                    } else {
                        val roleStr = cleanToken(topCastArr.optString(k, ""))
                        if (roleStr.isNotBlank()) add(BlueprintActorSpec(role = roleStr))
                    }
                }
            }
        }
        val topSceneMode = obj.optString("scene_mode", obj.optString("style_mode", "")).trim().lowercase()
        val topInteraction = obj.optString("interaction", obj.optString("roleplay", obj.optString("drama_action", ""))).trim().lowercase()
        val topPositioning = obj.optString("positioning", obj.optString("stage_layout", obj.optString("blocking", ""))).trim().lowercase()
        val topShowDecor = if (obj.has("show_decor") || obj.has("showDecor")) {
            obj.optBoolean("show_decor", obj.optBoolean("showDecor", false))
        } else null
        val topLetterbox = obj.optBoolean("letterbox", obj.optBoolean("cinema_bars", false))
        val topGrade = obj.optString("grade", obj.optString("color_grade", obj.optString("lut", ""))).trim().lowercase()
        val topTransition = obj.optString("transition", obj.optString("cut", "")).trim().lowercase()
        val topAmbience = obj.optString("ambience", obj.optString("ambient", obj.optString("room_tone", ""))).trim().lowercase()

        val directorSpec = if (
            parsedDirectorBase != null || topCameraSpec != null || topCastList.isNotEmpty() ||
            topSceneMode.isNotBlank() || topInteraction.isNotBlank() || topPositioning.isNotBlank() ||
            topShowDecor != null || topLetterbox || topGrade.isNotBlank() || topTransition.isNotBlank() || topAmbience.isNotBlank()
        ) {
            val baseCam = parsedDirectorBase?.camera ?: topCameraSpec
            val mergedCam = if (topLetterbox && baseCam != null) baseCam.copy(letterbox = true)
                else baseCam ?: if (topLetterbox) BlueprintCameraSpec(letterbox = true) else null
            val mergedCast = parsedDirectorBase?.cast?.takeIf { it.isNotEmpty() } ?: topCastList
            BlueprintDirectorSpec(
                sceneMode = parsedDirectorBase?.sceneMode?.ifBlank { topSceneMode } ?: topSceneMode,
                castCount = (parsedDirectorBase?.castCount ?: 0).takeIf { it > 0 } ?: mergedCast.size,
                positioning = parsedDirectorBase?.positioning?.ifBlank { topPositioning } ?: topPositioning,
                interaction = parsedDirectorBase?.interaction?.ifBlank { topInteraction } ?: topInteraction,
                mood = parsedDirectorBase?.mood.orEmpty(),
                grade = parsedDirectorBase?.grade?.ifBlank { topGrade } ?: topGrade,
                transition = parsedDirectorBase?.transition?.ifBlank { topTransition } ?: topTransition,
                ambience = parsedDirectorBase?.ambience?.ifBlank { topAmbience } ?: topAmbience,
                showDecor = parsedDirectorBase?.showDecor ?: topShowDecor,
                camera = mergedCam,
                cast = mergedCast
            )
        } else null

        val customSpec = BlueprintCustomSpec(
            sceneDescription = sceneDesc,
            sceneTopHex = sceneColors?.optString("top", "").orEmpty(),
            sceneBottomHex = sceneColors?.optString("bottom", "").orEmpty(),
            sceneAccentHex = sceneColors?.optString("accent", "").orEmpty(),
            imageLabel = imageLabel,
            soundMood = bgmMood,
            soundNote = soundNote,
            side = if (sidePref == "left" || sidePref == "right") sidePref else "",
            uiMockup = uiMockupPref,
            visualLabel = visualLabel,
            uiQuery = uiQuery,
            uiFields = uiFields,
            logo = logoSpec,
            cartoon = cartoonSpec,
            drawOps = drawOps,
            visuals = parsedVisuals,
            director = directorSpec
        )

        val mappedSfxCue = when (sfxEnum) {
            PhpStudioSfx.TITLE_IN -> SfxCueType.FAST_AIR_WHOOSH
            PhpStudioSfx.CORRECT -> SfxCueType.SUCCESS_CHIME
            PhpStudioSfx.WRONG -> SfxCueType.ACCESS_DENIED
            PhpStudioSfx.MOUSE_CLICK, PhpStudioSfx.UI_CLICK -> SfxCueType.MOUSE_CLICK_CRISP
            PhpStudioSfx.POP, PhpStudioSfx.BADGE_POP -> SfxCueType.BUBBLE_POP
            PhpStudioSfx.SHIMMER -> SfxCueType.SPARKLE_DING
            PhpStudioSfx.TICK -> SfxCueType.SOFT_TICK
            else -> SfxCueType.SOFT_SILK_SWISH
        }

        val directorSpeaker = directorSpec?.cast?.firstOrNull { it.speaking } ?: directorSpec?.cast?.firstOrNull()
        val directorListeners = directorSpec?.cast?.filter { it !== directorSpeaker }.orEmpty()

        val mappedPose = mapPose(directorSpeaker?.pose?.ifBlank { cartoonSpec?.pose } ?: cartoonSpec?.pose)
        val mappedExpr = mapExpression(directorSpeaker?.expression?.ifBlank { cartoonSpec?.expression } ?: cartoonSpec?.expression)
        val totalActors = maxOf(directorSpec?.castCount ?: 0, directorSpec?.cast?.size ?: 0)
        val mappedCast = when {
            totalActors >= 6 || cartoonSpec?.mode?.equals("crowd", true) == true -> CastMode.CROWD_RALLY
            totalActors >= 3 || cartoonSpec?.mode?.lowercase() in setOf("group", "3") -> CastMode.GROUP_3
            totalActors == 2 || cartoonSpec?.mode?.lowercase() in setOf("dialogue", "two", "2") -> CastMode.DIALOGUE_2
            !cartoonSpec?.partner.isNullOrBlank() -> CastMode.DIALOGUE_2
            else -> CastMode.SOLO
        }
        val mappedInteraction = if (mappedCast == CastMode.GROUP_3 || mappedCast == CastMode.CROWD_RALLY) {
            InteractionMode.ONE_TO_MANY
        } else {
            InteractionMode.ONE_ON_ONE
        }

        val resolvedCinemaModeKey = directorSpec?.camera?.mode?.let { raw ->
            val mode = CinemaCameraMode.fromKey(raw)
            if (mode != CinemaCameraMode.AUTO) mode.key else ""
        }.orEmpty()
        val resolvedFraming = when (directorSpec?.camera?.angle) {
            "high", "top_down" -> CameraFraming.WIDE
            "low" -> CameraFraming.CLOSE_UP
            else -> when (CinemaCameraMode.fromKey(resolvedCinemaModeKey)) {
                CinemaCameraMode.WIDE_ESTABLISHING, CinemaCameraMode.DRONE_AERIAL, CinemaCameraMode.HIGH_ANGLE_OVERVIEW -> CameraFraming.WIDE
                CinemaCameraMode.DRAMATIC_CLOSEUP_ZOOM -> CameraFraming.CLOSE_UP
                else -> CameraFraming.MEDIUM
            }
        }
        val resolvedPositioning = when (directorSpec?.positioning) {
            "meeting_table", "seated_meeting", "meeting" -> ScenePositioning.SEATED_MEETING
            "shop_counter", "standing_front_of_shop", "shop", "bazaar", "market" -> ScenePositioning.STANDING_FRONT_OF_SHOP
            "group_circle", "circle", "group", "adda", "stage_lineup" -> ScenePositioning.GROUP_CIRCLE
            else -> ScenePositioning.FACE_TO_FACE_DESK
        }
        val resolvedRoleplayKey = directorSpec?.interaction?.takeIf { it.isNotBlank() }?.let { raw ->
            RoleplayCatalog.findByKey(raw)?.key ?: raw
        }.orEmpty()

        val startMs = (startSec * 1000f).toLong().coerceAtLeast(0L)
        val endMs = (endSec * 1000f).toLong().coerceAtLeast(startMs + 800L)

        val primaryRoleId = directorSpeaker?.role?.takeIf { it.isNotBlank() }
            ?: cartoonSpec?.type?.takeIf { it.isNotBlank() && !it.equals("none", true) }
            ?: cartoonSpec?.role?.takeIf { it.isNotBlank() }
            ?: "narrator"
        val secondaryRoleId = directorListeners.firstOrNull()?.role?.takeIf { it.isNotBlank() }
            ?: cartoonSpec?.partner.orEmpty()
        val tertiaryRoleId = directorListeners.getOrNull(1)?.role.orEmpty()
        val allCastRoles = directorSpec?.cast?.map { it.role }?.filter { it.isNotBlank() }.orEmpty()

        return MotionSlide(
            index = index,
            startMs = startMs,
            endMs = endMs,
            text = spoken.ifBlank { if (subtitle.isNotBlank()) "$displayTitle — $subtitle" else displayTitle },
            headline = displayTitle,
            emoji = iconEmoji.trim(),
            sfxCue = mappedSfxCue,
            secondarySfxKey = secSfxKey,
            bgmMoodKey = bgmMood,
            brandLogoKey = logoSpec?.name?.lowercase().orEmpty(),
            characterRoleId = primaryRoleId,
            secondaryCharacterRoleId = secondaryRoleId,
            tertiaryCharacterRoleId = tertiaryRoleId,
            charactersList = allCastRoles,
            speakerLabel = directorSpeaker?.name?.ifBlank { directorSpeaker.role } ?: cartoonSpec?.role.orEmpty(),
            activeSpeaker = directorSpeaker?.role ?: cartoonSpec?.role.orEmpty(),
            targetListener = directorListeners.firstOrNull()?.role ?: cartoonSpec?.partnerRole?.ifBlank { cartoonSpec.partner }.orEmpty(),
            pose = mappedPose,
            isPoseManual = cartoonSpec != null || directorSpeaker != null,
            characterExpression = mappedExpr,
            characterAction = directorSpeaker?.action?.ifBlank { cartoonSpec?.action.orEmpty() } ?: cartoonSpec?.action.orEmpty(),
            actionWork = directorSpeaker?.action?.ifBlank { cartoonSpec?.action.orEmpty() } ?: cartoonSpec?.action.orEmpty(),
            castMode = mappedCast,
            positioning = resolvedPositioning,
            interactionMode = mappedInteraction,
            cameraFraming = resolvedFraming,
            cinemaModeKey = resolvedCinemaModeKey,
            cinemaLetterbox = directorSpec?.camera?.letterbox ?: false,
            roleplayPresetKey = resolvedRoleplayKey,
            isDialogue = mappedCast != CastMode.SOLO || resolvedRoleplayKey.isNotBlank(),
            settingDetails = sceneDesc,
            emotion = directorSpeaker?.expression?.ifBlank { cartoonSpec?.expression.orEmpty() } ?: cartoonSpec?.expression.orEmpty(),
            motionStyle = cardStyle,
            phpSubtitle = subtitle,
            phpCardStyle = cardStyle,
            phpBackdropKey = backdropKey,
            phpSfxKey = sfxEnum.key,
            phpCustomCardColorsJson = customColors?.toJsonString().orEmpty(),
            phpCustomSvgIcon = svgIcon,
            phpVerdictHint = verdictHint,
            phpUiHint = uiHint,
            phpCustomSpecJson = customSpec.toJsonString()
        )
    }

    private fun mapPose(raw: String?): CharacterPose {
        val p = raw?.trim()?.lowercase().orEmpty()
        return when {
            p.contains("sit") || p.contains("বস") -> CharacterPose.SITTING
            p.contains("walk") || p.contains("হাঁট") -> CharacterPose.WALKING
            p.contains("run") || p.contains("দৌড়") || p.contains("দৌড়") -> CharacterPose.RUNNING
            p.contains("pray") || p.contains("দোয়া") || p.contains("দোয়া") -> CharacterPose.PRAYING
            p.contains("phone") || p.contains("কল") || p.contains("ফোন") -> CharacterPose.PHONE_CALL
            p.contains("work") || p.contains("কাজ") -> CharacterPose.WORKING_FARM
            else -> CharacterPose.STANDING
        }
    }

    private fun mapExpression(raw: String?): CharacterExpression {
        val e = raw?.trim()?.lowercase().orEmpty()
        return when {
            e.contains("happy") || e.contains("joy") || e.contains("smile") || e.contains("celebrat") || e.contains("খুশি") || e.contains("আনন্দ") -> CharacterExpression.HAPPY
            e.contains("sad") || e.contains("cry") || e.contains("দুঃখ") || e.contains("কান্না") -> CharacterExpression.SAD_CRYING
            e.contains("ang") || e.contains("mad") || e.contains("warn") || e.contains("রাগ") || e.contains("প্রতিবাদ") -> CharacterExpression.ANGRY_WARNING
            e.contains("shock") || e.contains("surpris") || e.contains("চমক") -> CharacterExpression.SHOCKED
            e.contains("worr") || e.contains("think") || e.contains("confus") || e.contains("চিন্তা") -> CharacterExpression.THINKING_CONFUSED
            e.contains("seriou") || e.contains("সিরিয়াস") || e.contains("সিরিয়াস") -> CharacterExpression.SERIOUS
            e.contains("confiden") || e.contains("আত্মবিশ্বাস") -> CharacterExpression.CONFIDENT
            else -> CharacterExpression.EXPLAINING
        }
    }

    /**
     * Strips markdown code fences and Python `#` line comments outside of string literals.
     */
    private fun stripCodeFencesAndComments(raw: String): String {
        val noFences = raw.lines().filterNot { line ->
            val t = line.trim()
            t.startsWith("```") || t.startsWith("import ") || t.startsWith("from ")
        }.joinToString("\n")

        val out = StringBuilder(noFences.length)
        var inSingle = false
        var inDouble = false
        var escaped = false
        for (i in noFences.indices) {
            val ch = noFences[i]
            if (escaped) {
                out.append(ch)
                escaped = false
                continue
            }
            if (ch == '\\' && (inSingle || inDouble)) {
                out.append(ch)
                escaped = true
                continue
            }
            if (ch == '"' && !inSingle) {
                inDouble = !inDouble
                out.append(ch)
                continue
            }
            if (ch == '\'' && !inDouble) {
                inSingle = !inSingle
                out.append(ch)
                continue
            }
            if (ch == '#' && !inSingle && !inDouble) {
                // Skip until end of line
                var j = i
                while (j < noFences.length && noFences[j] != '\n') j++
                if (j < noFences.length) {
                    // loop will advance past '#' only; mark comment removal line-by-line instead
                    return stripCommentsLineByLine(noFences)
                }
                break
            }
            out.append(ch)
        }
        return out.toString().trim()
    }

    private fun stripCommentsLineByLine(text: String): String {
        return text.lines().joinToString("\n") { line ->
            var inSingle = false
            var inDouble = false
            var escaped = false
            val sb = StringBuilder(line.length)
            for (ch in line) {
                if (escaped) {
                    sb.append(ch); escaped = false; continue
                }
                if (ch == '\\' && (inSingle || inDouble)) {
                    sb.append(ch); escaped = true; continue
                }
                if (ch == '"' && !inSingle) { inDouble = !inDouble; sb.append(ch); continue }
                if (ch == '\'' && !inDouble) { inSingle = !inSingle; sb.append(ch); continue }
                if (ch == '#' && !inSingle && !inDouble) break
                sb.append(ch)
            }
            sb.toString()
        }.trim()
    }

    private fun extractJsonArray(cleaned: String): JSONArray? {
        // Locate first '[' that starts an object list (after `SLIDES =` or wrapper `"slides":`)
        val assignIdx = Regex("""(?i)\b(SLIDES|SCENES|TIMELINE|DATA)\s*=\s*\[""").find(cleaned)?.range?.last
        val arrayText = if (assignIdx != null) {
            extractBalancedBrackets(cleaned, assignIdx)
        } else {
            val firstObjList = cleaned.indexOf('[')
            if (firstObjList >= 0) extractBalancedBrackets(cleaned, firstObjList) else null
        } ?: return null

        return runCatching { JSONArray(arrayText) }.getOrNull()
            ?: runCatching { JSONArray(normalizePythonToJson(arrayText)) }.getOrNull()
    }

    private fun extractBalancedBrackets(s: String, startBracketIdx: Int): String? {
        var depth = 0
        var inSingle = false
        var inDouble = false
        var escaped = false
        for (i in startBracketIdx until s.length) {
            val ch = s[i]
            if (escaped) { escaped = false; continue }
            if (ch == '\\' && (inSingle || inDouble)) { escaped = true; continue }
            if (ch == '"' && !inSingle) { inDouble = !inDouble; continue }
            if (ch == '\'' && !inDouble) { inSingle = !inSingle; continue }
            if (!inSingle && !inDouble) {
                if (ch == '[') depth++
                else if (ch == ']') {
                    depth--
                    if (depth == 0) return s.substring(startBracketIdx, i + 1)
                }
            }
        }
        val last = s.lastIndexOf(']')
        return if (last > startBracketIdx) s.substring(startBracketIdx, last + 1) else null
    }

    private fun normalizePythonToJson(input: String): String {
        val sb = StringBuilder(input.length + 32)
        var inSingle = false
        var inDouble = false
        var escaped = false
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            if (escaped) {
                sb.append(ch); escaped = false; i++; continue
            }
            if (ch == '\\' && (inSingle || inDouble)) {
                sb.append(ch); escaped = true; i++; continue
            }
            if (ch == '"' && !inSingle) {
                inDouble = !inDouble; sb.append(ch); i++; continue
            }
            if (ch == '\'' && !inDouble) {
                inSingle = !inSingle; sb.append('"'); i++; continue
            }
            if (ch == '"' && inSingle) {
                sb.append("\\\""); i++; continue
            }
            if (!inSingle && !inDouble && ch.isLetter()) {
                val start = i
                while (i < input.length && (input[i].isLetterOrDigit() || input[i] == '_')) i++
                val word = input.substring(start, i)
                when (word) {
                    "True" -> sb.append("true")
                    "False" -> sb.append("false")
                    "None" -> sb.append("null")
                    else -> sb.append(word)
                }
                continue
            }
            sb.append(ch)
            i++
        }
        // Remove trailing commas before } or ] and quote bare unquoted keys if any
        return sb.toString()
            .replace(Regex(""",\s*([\}\]])"""), "$1")
            .replace(Regex("""([\{\[,]\s*)([a-zA-Z_][a-zA-Z0-9_]*)\s*:"""), "$1\"$2\":")
    }
}
