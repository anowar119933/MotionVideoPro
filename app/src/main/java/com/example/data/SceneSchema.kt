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
 * scene_id, start_sec, end_sec, location, pose, active_speaker,
 * dialogue_text, target_listener, camera_framing, brand_logo_key.
 */
data class SceneEntry(
    val scene_id: String,
    val start_sec: Double,
    val end_sec: Double,
    val location: String = "modern_office",
    val pose: String = "standing",
    val active_speaker: String = "narrator",
    val dialogue_text: String = "",
    val target_listener: String = "",
    val camera_framing: String = "medium",
    val brand_logo_key: String = ""
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("scene_id", scene_id)
        put("start_sec", start_sec)
        put("end_sec", end_sec)
        put("location", location)
        put("pose", pose)
        put("active_speaker", active_speaker)
        put("dialogue_text", dialogue_text)
        put("target_listener", target_listener)
        put("camera_framing", camera_framing)
        put("brand_logo_key", brand_logo_key)
    }

    fun toMotionSlide(index: Int): MotionSlide {
        val safeStartMs = (start_sec.coerceAtLeast(0.0) * 1000.0).roundToLong()
        val safeEndMs = (end_sec.coerceAtLeast(start_sec + 1.0) * 1000.0).roundToLong()
        val resolvedPose = CharacterPose.fromKey(pose)
        val resolvedFraming = CameraFraming.fromKey(camera_framing)
        val resolvedBackdrop = SceneSchemaMapper.resolveBackdrop(location)

        val speakerHint = FactCheckEngine.resolveSpeakerRoleHint(active_speaker)
        val speakerRole = FullBodyCharacterRig.findById(active_speaker).takeIf {
            it.id.equals(active_speaker, ignoreCase = true)
        } ?: speakerHint.takeIf { it.isNotBlank() }?.let { FullBodyCharacterRig.findById(it) }
            ?: FullBodyCharacterRig.matchRoleFromText(active_speaker.lowercase())
            ?: FullBodyCharacterRig.defaultRoleForScene(CharacterScene.MODERN_EXPLAINER_MAN)

        val listenerRole = if (target_listener.isNotBlank()) {
            val listenerHint = FactCheckEngine.resolveSpeakerRoleHint(target_listener)
            FullBodyCharacterRig.findById(target_listener).takeIf {
                it.id.equals(target_listener, ignoreCase = true)
            } ?: listenerHint.takeIf { it.isNotBlank() }?.let { FullBodyCharacterRig.findById(it) }
                ?: FullBodyCharacterRig.matchRoleFromText(target_listener.lowercase())
        } else null

        val castMode = if (listenerRole != null && listenerRole.id != speakerRole.id) {
            CastMode.DIALOGUE_2
        } else {
            CastMode.SOLO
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
            secondaryCharacterRoleId = listenerRole?.id ?: "",
            castMode = castMode,
            isDialogue = listenerRole != null,
            isWalking = resolvedPose == CharacterPose.WALKING,
            backdrop = resolvedBackdrop,
            speakerLabel = active_speaker.trim(),
            socialPlatformKey = matchedSocial?.key ?: "",
            paymentBrandKey = matchedPayment?.key ?: "",
            sceneId = scene_id.ifBlank { "scene_${index + 1}" },
            locationKey = location.ifBlank { resolvedBackdrop.name.lowercase() },
            pose = resolvedPose,
            activeSpeaker = active_speaker.ifBlank { speakerRole.id },
            targetListener = target_listener.trim(),
            cameraFraming = resolvedFraming,
            brandLogoKey = resolvedBrand
        )
    }

    companion object {
        fun fromJson(obj: JSONObject, fallbackIndex: Int = 0): SceneEntry {
            val start = obj.optDouble("start_sec", fallbackIndex * 4.0)
            val end = obj.optDouble("end_sec", start + 4.0)
            return SceneEntry(
                scene_id = obj.optString("scene_id", "scene_${fallbackIndex + 1}"),
                start_sec = if (start.isNaN()) fallbackIndex * 4.0 else start.coerceAtLeast(0.0),
                end_sec = if (end.isNaN() || end <= start) start + 4.0 else end,
                location = obj.optString("location", "modern_office"),
                pose = obj.optString("pose", "standing"),
                active_speaker = obj.optString("active_speaker", "narrator"),
                dialogue_text = obj.optString("dialogue_text", ""),
                target_listener = obj.optString("target_listener", ""),
                camera_framing = obj.optString("camera_framing", "medium"),
                brand_logo_key = obj.optString("brand_logo_key", "")
            )
        }

        fun fromMotionSlide(slide: MotionSlide): SceneEntry = SceneEntry(
            scene_id = slide.sceneId.ifBlank { "scene_${slide.index + 1}" },
            start_sec = slide.startMs / 1000.0,
            end_sec = slide.endMs / 1000.0,
            location = slide.locationKey.ifBlank { slide.backdrop.name.lowercase() },
            pose = slide.pose.key,
            active_speaker = slide.activeSpeaker.ifBlank { slide.characterRoleId },
            dialogue_text = slide.text,
            target_listener = slide.targetListener.ifBlank { slide.secondaryCharacterRoleId },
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
                    location = "tea_stall",
                    pose = "sitting",
                    active_speaker = "farmer",
                    dialogue_text = "অজানা কলে ওটিপি বা বিকাশ পিন কখনোই দেবেন না!",
                    target_listener = "customer",
                    camera_framing = "medium",
                    brand_logo_key = "bkash"
                ).toJson()
            )
            put(
                SceneEntry(
                    scene_id = "scene_2",
                    start_sec = 4.0,
                    end_sec = 8.0,
                    location = "modern_office",
                    pose = "standing",
                    active_speaker = "police",
                    dialogue_text = "সঠিক ও যাচাইকৃত তথ্য জানতে অফিসিয়াল পেজে যুক্ত থাকুন।",
                    target_listener = "farmer",
                    camera_framing = "over_shoulder",
                    brand_logo_key = "facebook"
                ).toJson()
            )
            put(
                SceneEntry(
                    scene_id = "scene_3",
                    start_sec = 8.0,
                    end_sec = 12.0,
                    location = "street_bazaar",
                    pose = "walking",
                    active_speaker = "youth",
                    dialogue_text = "ভিডিওটি শেয়ার করে অন্যদেরও সচেতন করুন।",
                    target_listener = "narrator",
                    camera_framing = "wide",
                    brand_logo_key = "youtube"
                ).toJson()
            )
        }.toString(2)
    }
}

object SceneSchemaMapper {
    fun resolveBackdrop(locationRaw: String): SceneBackdrop {
        val norm = locationRaw.trim().lowercase().replace(" ", "_").replace("-", "_")
        if (norm.isBlank()) return SceneBackdrop.MODERN_OFFICE

        SceneBackdrop.entries.firstOrNull {
            it.name.lowercase() == norm || it.label.lowercase().replace(" ", "_") == norm
        }?.let { return it }

        return when {
            listOf("office", "desk", "অফিস").any { norm.contains(it) } -> SceneBackdrop.MODERN_OFFICE
            listOf("tea", "stall", "চা").any { norm.contains(it) } -> SceneBackdrop.TEA_STALL
            listOf("village", "home", "house", "ঘর", "গ্রাম").any { norm.contains(it) } -> SceneBackdrop.BANGLA_VILLAGE
            listOf("bazaar", "market", "shop", "বাজার", "দোকান").any { norm.contains(it) } -> SceneBackdrop.STREET_BAZAAR
            listOf("bank", "bkash", "nagad", "ব্যাংক").any { norm.contains(it) } -> SceneBackdrop.BANK_MFS_SHOP
            listOf("police", "thana", "থানা", "পুলিশ").any { norm.contains(it) } -> SceneBackdrop.POLICE_STATION
            listOf("hospital", "clinic", "হাসপাতাল").any { norm.contains(it) } -> SceneBackdrop.HOSPITAL_WARD
            listOf("school", "college", "স্কুল").any { norm.contains(it) } -> SceneBackdrop.SCHOOL_COLLEGE
            listOf("mosque", "মসজিদ").any { norm.contains(it) } -> SceneBackdrop.MOSQUE_GROUNDS
            listOf("court", "আদালত").any { norm.contains(it) } -> SceneBackdrop.COURTROOM
            listOf("river", "নদী").any { norm.contains(it) } -> SceneBackdrop.BANGLA_RIVER
            listOf("city", "dhaka", "শহর").any { norm.contains(it) } -> SceneBackdrop.CITY_SKYLINE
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
