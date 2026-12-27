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
    val brand_logo_key: String = "",
    val scene_type: String = "content",
    val headline: String = "",
    val keywords: List<String> = emptyList(),
    val icons: List<String> = emptyList(),
    val character_action: String = "",
    val emotion: String = "",
    val motion_style: String = "",
    val transition: String = "",
    val promo_images: List<String> = emptyList()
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
        put("scene_type", scene_type)
        if (headline.isNotBlank()) put("headline", headline)
        if (keywords.isNotEmpty()) put("keywords", JSONArray(keywords))
        if (icons.isNotEmpty()) put("icons", JSONArray(icons))
        if (character_action.isNotBlank()) put("character_action", character_action)
        if (emotion.isNotBlank()) put("emotion", emotion)
        if (motion_style.isNotBlank()) put("motion_style", motion_style)
        if (transition.isNotBlank()) put("transition", transition)
        if (promo_images.isNotEmpty()) put("promo_images", JSONArray(promo_images))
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

        val normalizedSceneType = if (scene_type.trim().equals("app_promo", ignoreCase = true)) "app_promo" else "content"
        val userPoseOverride = character_action.trim().takeIf { it.isNotEmpty() }?.let { resolvePoseFromAction(it) }
        val effectivePose = userPoseOverride ?: resolvedPose
        val userEmotionOverride = emotion.trim().takeIf { it.isNotEmpty() }?.let { resolveExpressionFromEmotion(it) }
        val effectiveExpression = userEmotionOverride ?: CharacterExpression.EXPLAINING
        val userMotionOverride = motion_style.trim().takeIf { it.isNotEmpty() }?.let { resolveAnimationFromMotionStyle(it) }
        val userTransitionOverride = transition.trim().takeIf { it.isNotEmpty() }?.let { resolveTransitionFromName(it) }
        val cleanKeywords = keywords.map { it.trim() }.filter { it.isNotEmpty() }
        val cleanIcons = icons.map { it.trim() }.filter { it.isNotEmpty() }
        val cleanPromoImages = promo_images.map { it.trim() }.filter { it.isNotEmpty() }

        return MotionSlide(
            index = index,
            startMs = safeStartMs,
            endMs = safeEndMs,
            text = dialogue_text.trim(),
            highlightedKeywords = cleanKeywords,
            badgeLabel = "",
            statusPillLabel = "",
            stepNumberLabel = toBengaliDigits(index + 1),
            characterScene = speakerRole.fallbackScene,
            characterExpression = effectiveExpression,
            characterRoleId = speakerRole.id,
            secondaryCharacterRoleId = listenerRoles.getOrNull(0)?.id ?: "",
            tertiaryCharacterRoleId = listenerRoles.getOrNull(1)?.id ?: "",
            castMode = castMode,
            isDialogue = listenerRoles.isNotEmpty(),
            isWalking = effectivePose == CharacterPose.WALKING,
            backdrop = resolvedBackdrop,
            animation3D = userMotionOverride ?: Animation3DStyle.FLOATING_BOUNCE,
            transitionStyle = userTransitionOverride ?: TransitionStyle.NONE,
            speakerLabel = active_speaker.trim(),
            socialPlatformKey = matchedSocial?.key ?: "",
            paymentBrandKey = matchedPayment?.key ?: "",
            sceneId = scene_id.ifBlank { "scene_${index + 1}" },
            locationKey = place_type.ifBlank { resolvedBackdrop.name.lowercase() },
            pose = effectivePose,
            isPoseManual = userPoseOverride != null,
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
            actionWork = character_action.ifBlank {
                KeywordMatcher.inferActionWork(effectivePose, effectiveExpression, MovingPropType.NONE, dialogue_text)
            },
            directionHint = KeywordMatcher.inferDirectionHint(resolvedFraming, castMode, effectivePose),
            motionText = motion_style.ifBlank {
                KeywordMatcher.inferMotionText(dialogue_text, cleanKeywords, false, emptyList())
            },
            explicitIconHint = cleanIcons.firstOrNull().orEmpty(),
            bgmMoodKey = BgmAutoMatcher.detectMood(
                text = dialogue_text,
                backdrop = resolvedBackdrop
            ).key,
            sceneType = normalizedSceneType,
            headline = headline.trim(),
            icons = cleanIcons,
            characterAction = character_action.trim(),
            emotion = emotion.trim(),
            motionStyle = motion_style.trim(),
            transition = transition.trim(),
            promoImages = cleanPromoImages
        ).let { base ->
            val matchedSfx = SemanticSfxMatcher.selectSfxForScene(
                textLower = dialogue_text.lowercase(),
                backdrop = resolvedBackdrop,
                sceneTitleLower = setting_details.lowercase(),
                pose = effectivePose,
                roleId = speakerRole.id,
                hasPaymentBrand = matchedPayment != null,
                slideIndex = index
            )
            val secondary = SemanticSfxMatcher.selectSecondarySfx(base, matchedSfx)
            base.copy(sfxCue = matchedSfx, secondarySfxKey = secondary?.name.orEmpty())
        }
    }

    private fun resolvePoseFromAction(raw: String): CharacterPose? {
        val norm = raw.trim().lowercase()
        if (norm.isEmpty()) return null
        return CharacterPose.entries.firstOrNull {
            it.key.equals(norm, true) || it.name.equals(norm, true)
        } ?: when {
            listOf("laptop", "computer", "ল্যাপটপ", "কম্পিউটার", "কোডিং", "ফ্রিল্যান্স").any { norm.contains(it) } -> CharacterPose.LAPTOP_USE
            listOf("sell", "shop", "বিক্রি", "দোকান", "কাস্টমার", "ব্যবসা").any { norm.contains(it) } -> CharacterPose.SELLING_SHOP
            listOf("fish", "feed_fish", "মাছ", "জাল", "পুকুর").any { norm.contains(it) } -> CharacterPose.FISHING_FEEDING
            listOf("cow", "goat", "livestock", "cattle", "গরু", "ছাগল", "মুরগি", "হাঁস", "গবাদি", "খামার").any { norm.contains(it) } -> CharacterPose.LIVESTOCK_CARE
            listOf("pack", "box", "carton", "parcel", "প্যাকিং", "কার্টন", "পার্সেল").any { norm.contains(it) } -> CharacterPose.PACKING
            listOf("walk", "হাঁট").any { norm.contains(it) } -> CharacterPose.WALKING
            listOf("sit", "seat", "বস").any { norm.contains(it) } -> CharacterPose.SITTING
            listOf("stand", "talk", "speak", "দাঁড়", "দাঁড়", "কথা").any { norm.contains(it) } -> CharacterPose.STANDING
            listOf("run", "দৌড়", "দৌড়").any { norm.contains(it) } -> CharacterPose.RUNNING
            listOf("phone", "call", "ফোন", "কল").any { norm.contains(it) } -> CharacterPose.PHONE_CALL
            listOf("pray", "মোনাজাত", "দোয়া", "দোয়া").any { norm.contains(it) } -> CharacterPose.PRAYING
            listOf("fold", "greet", "সালাম", "হাতজোড়").any { norm.contains(it) } -> CharacterPose.FOLDED_HANDS
            listOf("read", "type", "পড়", "পড়", "লেখ", "টাইপ").any { norm.contains(it) } -> CharacterPose.READING
            listOf("money", "count", "টাকা", "গোন").any { norm.contains(it) } -> CharacterPose.COUNTING_MONEY
            listOf("work", "farm", "কাজ", "চাষ").any { norm.contains(it) } -> CharacterPose.WORKING_FARM
            listOf("tea", "চা").any { norm.contains(it) } -> CharacterPose.DRINKING_TEA
            listOf("eat", "ভাত", "খা").any { norm.contains(it) } -> CharacterPose.EATING_RICE
            listOf("cook", "রান্না").any { norm.contains(it) } -> CharacterPose.COOKING
            listOf("sleep", "rest", "ঘুম", "বিশ্রাম").any { norm.contains(it) } -> CharacterPose.SLEEPING
            else -> null
        }
    }

    private fun resolveExpressionFromEmotion(raw: String): CharacterExpression? {
        val norm = raw.trim().lowercase()
        if (norm.isEmpty()) return null
        return CharacterExpression.entries.firstOrNull {
            it.name.equals(norm, true)
        } ?: when {
            listOf("confident", "proud", "sure", "আত্মবিশ্বাস", "দৃঢ়", "দৃঢ়").any { norm.contains(it) } -> CharacterExpression.CONFIDENT
            listOf("happy", "joy", "smile", "খুশি", "আনন্দ").any { norm.contains(it) } -> CharacterExpression.HAPPY
            listOf("disappoint", "sad", "cry", "হতাশ", "দুঃখ", "কান্না").any { norm.contains(it) } -> CharacterExpression.SAD_CRYING
            listOf("angry", "mad", "warn", "alert", "রাগ", "সতর্ক").any { norm.contains(it) } -> CharacterExpression.ANGRY_WARNING
            listOf("shock", "surprise", "অবাক", "বিস্ময়").any { norm.contains(it) } -> CharacterExpression.SHOCKED
            listOf("worr", "think", "confus", "চিন্তিত", "চিন্তা", "ভাব").any { norm.contains(it) } -> CharacterExpression.THINKING_CONFUSED
            listOf("serious", "গুরুত্ব", "গম্ভীর").any { norm.contains(it) } -> CharacterExpression.SERIOUS
            listOf("pray", "dua", "দোয়া", "দোয়া").any { norm.contains(it) } -> CharacterExpression.DUA_PRAYER
            listOf("work", "action", "কাজ").any { norm.contains(it) } -> CharacterExpression.WORKING_ACTION
            listOf("victory", "triumph", "বিজয়", "বিজয়").any { norm.contains(it) } -> CharacterExpression.BUSINESS_VICTORY_TRIUMPH
            listOf("explain", "talk", "speak", "বোঝা", "কথা").any { norm.contains(it) } -> CharacterExpression.EXPLAINING
            else -> null
        }
    }

    private fun resolveAnimationFromMotionStyle(raw: String): Animation3DStyle? {
        val norm = raw.trim().lowercase().replace(" ", "_").replace("-", "_")
        if (norm.isEmpty()) return null
        return Animation3DStyle.entries.firstOrNull {
            it.name.lowercase() == norm
        } ?: when {
            norm.contains("spin") || norm.contains("coin") -> Animation3DStyle.SPIN_3D_SPARKLE
            norm.contains("bounce") || norm.contains("pop") -> Animation3DStyle.FLOATING_BOUNCE
            norm.contains("zoom") || norm.contains("pulse") -> Animation3DStyle.PULSE_THROB
            norm.contains("shake") || norm.contains("ring") -> Animation3DStyle.RING_SHAKE
            norm.contains("wobble") || norm.contains("tilt") || norm.contains("3d") -> Animation3DStyle.PERSPECTIVE_WOBBLE
            norm.contains("slide") || norm.contains("glide") -> Animation3DStyle.GLIDE_FORWARD
            else -> null
        }
    }

    private fun resolveTransitionFromName(raw: String): TransitionStyle? {
        val norm = raw.trim().lowercase().replace(" ", "_").replace("-", "_")
        if (norm.isEmpty()) return null
        return TransitionStyle.entries.firstOrNull {
            it.name.lowercase() == norm
        } ?: when {
            norm == "fade" || norm.contains("fade") -> TransitionStyle.FADE
            norm == "wipe" || norm.contains("wipe") -> TransitionStyle.WIPE
            norm == "slide" -> TransitionStyle.SLIDE
            norm == "zoom" -> TransitionStyle.ZOOM
            norm.contains("whip") || norm.contains("pan") -> TransitionStyle.WHIP_PAN
            norm.contains("flip") || norm.contains("3d") -> TransitionStyle.FLIP_3D
            norm.contains("zoom") -> TransitionStyle.ZOOM_BURST
            norm.contains("fly") || norm.contains("layer") -> TransitionStyle.FLYING_LAYERS
            norm.contains("none") || norm.contains("cut") || norm.contains("smooth") -> TransitionStyle.NONE
            else -> null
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

            val rawSceneType = obj.optString("scene_type", "content").trim().lowercase()
            val normSceneType = if (rawSceneType == "app_promo") "app_promo" else "content"
            val kwList = obj.optJSONArray("keywords")?.let { arr ->
                (0 until arr.length()).mapNotNull { i -> arr.optString(i).trim().takeIf { it.isNotEmpty() } }
            } ?: emptyList()
            val iconList = obj.optJSONArray("icons")?.let { arr ->
                (0 until arr.length()).mapNotNull { i -> arr.optString(i).trim().takeIf { it.isNotEmpty() } }
            } ?: emptyList()
            val promoImgList = obj.optJSONArray("promo_images")?.let { arr ->
                (0 until arr.length()).mapNotNull { i -> arr.optString(i).trim().takeIf { it.isNotEmpty() } }
            } ?: emptyList()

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
                brand_logo_key = obj.optString("brand_logo_key", ""),
                scene_type = normSceneType,
                headline = obj.optString("headline", ""),
                keywords = kwList,
                icons = iconList,
                character_action = obj.optString("character_action", ""),
                emotion = obj.optString("emotion", ""),
                motion_style = obj.optString("motion_style", ""),
                transition = obj.optString("transition", ""),
                promo_images = promoImgList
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
            },
            scene_type = if (slide.isAppPromo) "app_promo" else "content",
            headline = slide.headline,
            keywords = slide.highlightedKeywords,
            icons = slide.icons,
            character_action = slide.characterAction,
            emotion = slide.emotion,
            motion_style = slide.motionStyle,
            transition = slide.transition,
            promo_images = slide.promoImages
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
            listOf("school", "college", "class", "স্কুল", "কলেজ", "মাদ্রাসা").any { norm.contains(it) } -> SceneBackdrop.SCHOOL_COLLEGE
            listOf("police", "thana", "থানা", "পুলিশ").any { norm.contains(it) } -> SceneBackdrop.POLICE_STATION
            listOf("mosque", "মসজিদ").any { norm.contains(it) } -> SceneBackdrop.MOSQUE_GROUNDS
            listOf("rally", "public", "জনসভা", "মিছিল").any { norm.contains(it) } -> SceneBackdrop.POLITICAL_RALLY
            listOf("stadium", "স্টেডিয়াম", "গ্যালারি").any { norm.contains(it) } -> SceneBackdrop.STADIUM
            listOf("village_field", "playground", "open_field", "খেলার মাঠ", "গ্রামের মাঠ", "মাঠ").any { norm.contains(it) } -> SceneBackdrop.LUSH_VILLAGE
            listOf("road", "street", "highway", "রাস্তা", "সড়ক", "গলি").any { norm.contains(it) } -> SceneBackdrop.HIGHWAY_BRIDGE
            listOf("village", "home", "house", "kitchen", "bedroom", "living_room", "গ্রাম", "ঘর", "বাসা", "বাড়ি", "বাড়ি", "রান্নাঘর").any { norm.contains(it) } -> SceneBackdrop.BANGLA_VILLAGE
            else -> SceneBackdrop.WARM_CREAM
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
