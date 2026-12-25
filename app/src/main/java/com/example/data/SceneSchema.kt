package com.example.data

import com.example.graphics.BangladeshiPaymentBadges
import com.example.graphics.FullBodyCharacterRig
import com.example.graphics.SocialPlatform
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToLong

/**
 * Structured Scene & Form Schema entry for script/timeline input.
 * Uses exact snake_case keys in JSON serialization:
 * scene_id, start_sec, end_sec, place_type, setting_details, positioning,
 * interaction_mode, characters, active_speaker, target_listeners,
 * dialogue_text, camera_framing, and brand_logo_key.
 */
data class SceneEntry(
    val scene_id: String,
    val start_sec: Double,
    val end_sec: Double,
    val place_type: String = "office_interior",
    val setting_details: String = "",
    val positioning: String = "face_to_face_desk",
    val interaction_mode: String = "one_on_one",
    val characters: List<String> = emptyList(),
    val active_speaker: String = "narrator",
    val target_listeners: List<String> = emptyList(),
    val dialogue_text: String = "",
    val camera_framing: String = "medium",
    val brand_logo_key: String = ""
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("scene_id", scene_id)
        put("start_sec", start_sec)
        put("end_sec", end_sec)
        put("place_type", place_type)
        put("setting_details", setting_details)
        put("positioning", positioning)
        put("interaction_mode", interaction_mode)
        put("characters", JSONArray(characters))
        put("active_speaker", active_speaker)
        put("target_listeners", JSONArray(target_listeners))
        put("dialogue_text", dialogue_text)
        put("camera_framing", camera_framing)
        put("brand_logo_key", brand_logo_key)
    }

    fun toMotionSlide(index: Int): MotionSlide {
        val safeStartMs = (start_sec.coerceAtLeast(0.0) * 1000.0).roundToLong()
        val safeEndMs = (end_sec.coerceAtLeast(start_sec + 1.0) * 1000.0).roundToLong()
        val resolvedPlace = PlaceType.fromKey(place_type)
        val resolvedPositioning = ScenePositioning.fromKey(positioning)
        val resolvedInteraction = InteractionMode.fromKey(interaction_mode)
        val resolvedFraming = CameraFraming.fromKey(camera_framing)
        val resolvedBackdrop = SceneSchemaMapper.resolveBackdrop(place_type, setting_details)

        val resolvedPose = when (resolvedPositioning) {
            ScenePositioning.SEATED_MEETING, ScenePositioning.FACE_TO_FACE_DESK -> CharacterPose.SITTING
            ScenePositioning.STANDING_FRONT_OF_SHOP -> CharacterPose.STANDING
            ScenePositioning.GROUP_CIRCLE -> CharacterPose.SITTING
        }

        val speakerRole = resolveRole(active_speaker)
            ?: characters.firstOrNull()?.let { resolveRole(it) }
            ?: FullBodyCharacterRig.defaultRoleForScene(CharacterScene.MODERN_EXPLAINER_MAN)

        val listenerCandidates = (target_listeners + characters.filter {
            !it.equals(active_speaker, ignoreCase = true) && !it.equals(speakerRole.id, ignoreCase = true)
        }).distinct()
        val listenerRoles = listenerCandidates.mapNotNull { resolveRole(it) }.filter { it.id != speakerRole.id }.distinctBy { it.id }

        val castMode = when {
            resolvedInteraction == InteractionMode.ONE_TO_MANY || resolvedPositioning == ScenePositioning.GROUP_CIRCLE || listenerRoles.size >= 2 -> CastMode.GROUP_3
            listenerRoles.isNotEmpty() -> CastMode.DIALOGUE_2
            else -> CastMode.SOLO
        }

        val resolvedBrand = brand_logo_key.trim().lowercase()
        val matchedSocial = SocialPlatform.fromKey(resolvedBrand)
        val matchedPayment = BangladeshiPaymentBadges.findByKey(resolvedBrand)

        return MotionSlide(
            index = index,
            startMs = safeStartMs,
            endMs = safeEndMs,
            text = dialogue_text.trim(),
            badgeLabel = "",
            statusPillLabel = "",
            stepNumberLabel = toBengaliDigits(index + 1),
            characterScene = speakerRole.fallbackScene,
            characterRoleId = speakerRole.id,
            secondaryCharacterRoleId = listenerRoles.getOrNull(0)?.id ?: "",
            tertiaryCharacterRoleId = listenerRoles.getOrNull(1)?.id ?: "",
            castMode = castMode,
            isDialogue = listenerRoles.isNotEmpty(),
            isWalking = false,
            backdrop = resolvedBackdrop,
            speakerLabel = active_speaker.trim(),
            socialPlatformKey = matchedSocial?.key ?: "",
            paymentBrandKey = matchedPayment?.key ?: "",
            sceneId = scene_id.ifBlank { "scene_${index + 1}" },
            locationKey = place_type.ifBlank { resolvedBackdrop.name.lowercase() },
            pose = resolvedPose,
            activeSpeaker = active_speaker.ifBlank { speakerRole.id },
            targetListener = listenerRoles.firstOrNull()?.id ?: "",
            cameraFraming = resolvedFraming,
            brandLogoKey = resolvedBrand,
            placeType = resolvedPlace,
            settingDetails = setting_details.trim(),
            positioning = resolvedPositioning,
            interactionMode = resolvedInteraction,
            charactersList = characters.ifEmpty {
                buildList {
                    add(speakerRole.id)
                    listenerRoles.forEach { add(it.id) }
                }
            },
            targetListenersList = target_listeners.ifEmpty { listenerRoles.map { it.id } },
            actionWork = KeywordMatcher.inferActionWork(resolvedPose, CharacterExpression.EXPLAINING, MovingPropType.NONE, dialogue_text),
            directionHint = KeywordMatcher.inferDirectionHint(resolvedFraming, castMode, resolvedPose),
            motionText = KeywordMatcher.inferMotionText(dialogue_text, emptyList(), false, emptyList()),
            bgmMoodKey = BgmAutoMatcher.detectMood(
                text = dialogue_text,
                backdrop = resolvedBackdrop
            ).key
        ).let { base ->
            val matchedSfx = SemanticSfxMatcher.selectSfxForScene(
                textLower = dialogue_text.lowercase(),
                backdrop = resolvedBackdrop,
                sceneTitleLower = setting_details.lowercase(),
                pose = resolvedPose,
                roleId = speakerRole.id,
                hasPaymentBrand = matchedPayment != null,
                slideIndex = index
            )
            val secondary = SemanticSfxMatcher.selectSecondarySfx(base, matchedSfx)
            base.copy(sfxCue = matchedSfx, secondarySfxKey = secondary?.name.orEmpty())
        }
    }

    private fun resolveRole(raw: String): FullBodyCharacterRig.RoleSpec? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val exact = FullBodyCharacterRig.ROLES.firstOrNull {
            it.id.equals(trimmed, ignoreCase = true) || it.displayLabel.equals(trimmed, ignoreCase = true)
        }
        if (exact != null) return exact
        val hint = FactCheckEngine.resolveSpeakerRoleHint(trimmed)
        if (hint.isNotBlank()) return FullBodyCharacterRig.findById(hint)
        return FullBodyCharacterRig.matchRoleFromText(trimmed.lowercase())
    }

    companion object {
        fun fromJson(obj: JSONObject, fallbackIndex: Int = 0): SceneEntry {
            val start = obj.optDouble("start_sec", fallbackIndex * 4.0)
            val end = obj.optDouble("end_sec", start + 4.0)
            val place = obj.optString("place_type", obj.optString("location", "office_interior"))
            val charList = obj.optJSONArray("characters")?.let { arr ->
                (0 until arr.length()).mapNotNull { i -> arr.optString(i).trim().takeIf { it.isNotEmpty() } }
            } ?: emptyList()
            val listeners = obj.optJSONArray("target_listeners")?.let { arr ->
                (0 until arr.length()).mapNotNull { i -> arr.optString(i).trim().takeIf { it.isNotEmpty() } }
            } ?: obj.optString("target_listener", "").trim().takeIf { it.isNotEmpty() }?.let { listOf(it) } ?: emptyList()

            return SceneEntry(
                scene_id = obj.optString("scene_id", "scene_${fallbackIndex + 1}"),
                start_sec = if (start.isNaN()) fallbackIndex * 4.0 else start.coerceAtLeast(0.0),
                end_sec = if (end.isNaN() || end <= start) start + 4.0 else end,
                place_type = place,
                setting_details = obj.optString("setting_details", ""),
                positioning = obj.optString("positioning", SceneSchemaMapper.defaultPositioningForPlace(place).key),
                interaction_mode = obj.optString("interaction_mode", if (listeners.size >= 2) "one_to_many" else "one_on_one"),
                characters = charList,
                active_speaker = obj.optString("active_speaker", "narrator"),
                target_listeners = listeners,
                dialogue_text = obj.optString("dialogue_text", ""),
                camera_framing = obj.optString("camera_framing", "medium"),
                brand_logo_key = obj.optString("brand_logo_key", "")
            )
        }

        fun fromMotionSlide(slide: MotionSlide): SceneEntry = SceneEntry(
            scene_id = slide.sceneId.ifBlank { "scene_${slide.index + 1}" },
            start_sec = slide.startMs / 1000.0,
            end_sec = slide.endMs / 1000.0,
            place_type = slide.placeType.key,
            setting_details = slide.settingDetails,
            positioning = slide.positioning.key,
            interaction_mode = slide.interactionMode.key,
            characters = slide.charactersList.ifEmpty {
                listOfNotNull(
                    slide.activeSpeaker.ifBlank { slide.characterRoleId },
                    slide.secondaryCharacterRoleId.takeIf { it.isNotBlank() },
                    slide.tertiaryCharacterRoleId.takeIf { it.isNotBlank() }
                ).distinct()
            },
            active_speaker = slide.activeSpeaker.ifBlank { slide.characterRoleId },
            target_listeners = slide.targetListenersList.ifEmpty {
                listOfNotNull(slide.targetListener.takeIf { it.isNotBlank() })
            },
            dialogue_text = slide.text,
            camera_framing = slide.cameraFraming.key,
            brand_logo_key = slide.brandLogoKey.ifBlank {
                slide.socialPlatformKey.ifBlank { slide.paymentBrandKey }
            }
        )

        /**
         * Parses a JSON array (or object with "scenes": [...]) into structured SceneEntry items.
         * Returns null if input is not JSON.
         */
        fun tryParseJsonScript(raw: String): List<SceneEntry>? {
            val trimmed = raw.trim()
            if (!trimmed.startsWith("[") && !trimmed.startsWith("{")) return null
            return runCatching {
                val arr: JSONArray = if (trimmed.startsWith("[")) {
                    JSONArray(trimmed)
                } else {
                    JSONObject(trimmed).optJSONArray("scenes") ?: JSONArray()
                }
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val entry = fromJson(obj, i)
                        if (entry.dialogue_text.isNotBlank()) add(entry)
                    }
                }.takeIf { it.isNotEmpty() }
            }.getOrNull()
        }

        val SAMPLE_JSON_SCHEMA: String = JSONArray().apply {
            put(
                SceneEntry(
                    scene_id = "scene_1",
                    start_sec = 0.0,
                    end_sec = 4.0,
                    place_type = "office_interior",
                    setting_details = "Modern desk, laptop, glass window",
                    positioning = "face_to_face_desk",
                    interaction_mode = "one_on_one",
                    characters = listOf("businessman", "customer"),
                    active_speaker = "businessman",
                    target_listeners = listOf("customer"),
                    dialogue_text = "আপনার অ্যাকাউন্ট নিরাপদ রাখতে ওটিপি কখনো কাউকে দেবেন না।",
                    camera_framing = "medium",
                    brand_logo_key = "bkash"
                ).toJson()
            )
            put(
                SceneEntry(
                    scene_id = "scene_2",
                    start_sec = 4.0,
                    end_sec = 8.0,
                    place_type = "official_venue",
                    setting_details = "Formal conference table, microphone, banner",
                    positioning = "seated_meeting",
                    interaction_mode = "one_to_many",
                    characters = listOf("politician", "farmer", "teacher"),
                    active_speaker = "politician",
                    target_listeners = listOf("farmer", "teacher"),
                    dialogue_text = "সরকারি অফিসিয়াল তথ্য সবসময় যাচাই করে সিদ্ধান্ত নিন।",
                    camera_framing = "wide",
                    brand_logo_key = "facebook"
                ).toJson()
            )
            put(
                SceneEntry(
                    scene_id = "scene_3",
                    start_sec = 8.0,
                    end_sec = 12.0,
                    place_type = "shop_front",
                    setting_details = "Local storefront awning and counter",
                    positioning = "standing_front_of_shop",
                    interaction_mode = "one_on_one",
                    characters = listOf("shopkeeper", "youth"),
                    active_speaker = "shopkeeper",
                    target_listeners = listOf("youth"),
                    dialogue_text = "আমাদের চ্যানেল ও পেজে নিয়মিত নতুন আপডেট পাবেন।",
                    camera_framing = "over_shoulder",
                    brand_logo_key = "youtube"
                ).toJson()
            )
        }.toString(2)
    }
}

object SceneSchemaMapper {
    fun defaultPositioningForPlace(placeRaw: String): ScenePositioning = when (PlaceType.fromKey(placeRaw)) {
        PlaceType.OFFICIAL_VENUE, PlaceType.COURTROOM, PlaceType.SCHOOL_CLASS -> ScenePositioning.SEATED_MEETING
        PlaceType.OFFICE_INTERIOR, PlaceType.MEDICAL_CLINIC -> ScenePositioning.FACE_TO_FACE_DESK
        PlaceType.SHOP_FRONT, PlaceType.STREET_BAZAAR, PlaceType.TEA_STALL -> ScenePositioning.STANDING_FRONT_OF_SHOP
        PlaceType.PUBLIC_RALLY, PlaceType.VILLAGE_HOME -> ScenePositioning.GROUP_CIRCLE
    }

    fun resolveBackdrop(placeTypeRaw: String, settingDetails: String = ""): SceneBackdrop {
        val norm = "$placeTypeRaw $settingDetails".trim().lowercase().replace("-", "_")
        if (norm.isBlank()) return SceneBackdrop.MODERN_OFFICE

        SceneBackdrop.entries.firstOrNull {
            it.name.lowercase() == placeTypeRaw.trim().lowercase().replace(" ", "_").replace("-", "_")
        }?.let { return it }

        return when {
            listOf("ক্যাশফ্লো", "cashflow", "emerald studio").any { norm.contains(it) } -> SceneBackdrop.CASHFLOW_EMERALD_STUDIO
            listOf("পিচ স্টেজ", "pitch stage", "demo day").any { norm.contains(it) } -> SceneBackdrop.STARTUP_PITCH_STAGE
            listOf("এআই ল্যাব", "ai lab", "automation lab", "prompt lab").any { norm.contains(it) } -> SceneBackdrop.AI_AUTOMATION_LAB
            listOf("এসইও রুম", "seo room", "seo war room", "ranking room").any { norm.contains(it) } -> SceneBackdrop.SEO_WAR_ROOM
            listOf("মার্কেটিং এজেন্সি", "marketing agency", "ad agency").any { norm.contains(it) } -> SceneBackdrop.MARKETING_AD_AGENCY
            listOf("ড্রপশিপিং", "dropshipping", "fulfillment").any { norm.contains(it) } -> SceneBackdrop.DROPSHIPPING_HUB
            listOf("ফ্রিল্যান্সিং ডেস্ক", "freelance desk", "home studio").any { norm.contains(it) } -> SceneBackdrop.FREELANCING_HOME_STUDIO
            listOf("ইউটিউব স্টুডিও", "youtube studio", "creator desk").any { norm.contains(it) } -> SceneBackdrop.YOUTUBE_CREATOR_DESK
            listOf("প্রিন্ট ওয়ার্কশপ", "pod workshop", "print shop").any { norm.contains(it) } -> SceneBackdrop.POD_PRINT_WORKSHOP
            listOf("ফুড কার্ট", "ক্ষুদ্র ব্যবসা", "food cart", "micro shop").any { norm.contains(it) } -> SceneBackdrop.MICRO_BUSINESS_CART
            listOf("হিসাব রুম", "লাভ ক্ষতির", "accounting room", "roi room").any { norm.contains(it) } -> SceneBackdrop.PROFIT_LOSS_ACCOUNTING
            listOf("সাস অফিস", "রিমোট টিম", "saas office", "remote team").any { norm.contains(it) } -> SceneBackdrop.SAAS_REMOTE_TEAM
            listOf("official_venue", "union", "conference", "meeting", "সমাবেশ", "চেয়ারম্যান", "সমিতি").any { norm.contains(it) } -> SceneBackdrop.UNION_PARISHAD
            listOf("office_interior", "office", "desk", "laptop", "অফিস").any { norm.contains(it) } -> SceneBackdrop.MODERN_OFFICE
            listOf("bkash", "nagad", "bank", "mfs", "বিকাশ", "ব্যাংক").any { norm.contains(it) } -> SceneBackdrop.BANK_MFS_SHOP
            listOf("shop_front", "storefront", "shop", "market", "দোকান", "বাজার").any { norm.contains(it) } -> SceneBackdrop.MARKET_SHOP
            listOf("tea_stall", "tea", "চা").any { norm.contains(it) } -> SceneBackdrop.TEA_STALL
            listOf("street_bazaar", "bazaar", "হাট").any { norm.contains(it) } -> SceneBackdrop.STREET_BAZAAR
            listOf("medical", "hospital", "clinic", "হাসপাতাল", "ডাক্তার").any { norm.contains(it) } -> SceneBackdrop.HOSPITAL_WARD
            listOf("court", "judge", "আদালত", "বিচার").any { norm.contains(it) } -> SceneBackdrop.COURTROOM
            listOf("school", "college", "class", "স্কুল", "কলেজ").any { norm.contains(it) } -> SceneBackdrop.SCHOOL_COLLEGE
            listOf("police", "thana", "থানা", "পুলিশ").any { norm.contains(it) } -> SceneBackdrop.POLICE_STATION
            listOf("mosque", "মসজিদ").any { norm.contains(it) } -> SceneBackdrop.MOSQUE_GROUNDS
            listOf("rally", "public", "জনসভা", "মিছিল").any { norm.contains(it) } -> SceneBackdrop.POLITICAL_RALLY
            listOf("village", "home", "house", "গ্রাম", "ঘর").any { norm.contains(it) } -> SceneBackdrop.BANGLA_VILLAGE
            else -> SceneBackdrop.MODERN_OFFICE
        }
    }

    val AVAILABLE_BRAND_KEYS: List<Pair<String, String>> = listOf(
        "" to "None",
        "facebook" to "Facebook",
        "youtube" to "YouTube",
        "tiktok" to "TikTok",
        "instagram" to "Instagram",
        "whatsapp" to "WhatsApp",
        "messenger" to "Messenger",
        "telegram" to "Telegram",
        "x_twitter" to "X",
        "linkedin" to "LinkedIn",
        "google" to "Google",
        "bkash" to "bKash",
        "nagad" to "Nagad",
        "rocket" to "Rocket",
        "upay" to "Upay",
        "visa" to "VISA",
        "mastercard" to "Mastercard",
        "paypal" to "PayPal"
    )
}
