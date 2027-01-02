package com.example

import com.example.data.CastMode
import com.example.data.CinemaCameraMode
import com.example.data.InteractionMode
import com.example.data.MotionSlide
import com.example.data.ScenePositioning
import com.example.graphics.CinematicCameraEngine
import com.example.phpstudio.BlueprintCustomSpec
import com.example.phpstudio.GeminiCodeBlueprint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CinemaDirectorBlueprintTest {

    @Test
    fun cinemaCameraModes_supportDroneAnglesOrbitDollyWhipAndAliases() {
        assertEquals(CinemaCameraMode.DRONE_AERIAL, CinemaCameraMode.fromKey("drone_aerial"))
        assertEquals(CinemaCameraMode.DRONE_AERIAL, CinemaCameraMode.fromKey("aerial"))
        assertEquals(CinemaCameraMode.LOW_ANGLE_HERO, CinemaCameraMode.fromKey("low"))
        assertEquals(CinemaCameraMode.HIGH_ANGLE_OVERVIEW, CinemaCameraMode.fromKey("top_down"))
        assertEquals(CinemaCameraMode.DOLLY_PULL_OUT, CinemaCameraMode.fromKey("zoom_out"))
        assertEquals(CinemaCameraMode.ORBIT_REVEAL, CinemaCameraMode.fromKey("orbit"))
        assertEquals(CinemaCameraMode.WHIP_PAN, CinemaCameraMode.fromKey("whip"))

        val droneSlide = MotionSlide(index = 0, text = "ড্রোন শটে গ্রাম দেখাও", cinemaModeKey = "drone_aerial")
        val startXf = CinematicCameraEngine.computeTransform(1920f, 1080f, droneSlide, 0f, 0f)
        val endXf = CinematicCameraEngine.computeTransform(1920f, 1080f, droneSlide, 1f, 3f)
        assertTrue("Drone shot should descend/zoom out smoothly", startXf.scale > endXf.scale)
        assertTrue("Drone shot should apply subtle cinematic tilt", startXf.tiltDeg != endXf.tiltDeg)

        val autoDrone = MotionSlide(index = 0, text = "test", directionHint = "ড্রোন শট দিয়ে শুরু")
        assertEquals(CinemaCameraMode.DRONE_AERIAL, CinematicCameraEngine.resolveEffectiveMode(autoDrone))
    }

    @Test
    fun parseToMotionSlides_parsesFullDirectorCameraCastInteractionAndPositioning() {
        val json = """
            [
              {
                "id": 1,
                "start": 0.0,
                "end": 5.5,
                "title": "বাজারের দরকষাকষি",
                "subtitle": "দাম একটু কমান ভাই!",
                "spoken": "দাম একটু কমান ভাই!",
                "icon": { "emoji": "🛒" },
                "camera": {
                  "mode": "drone_aerial",
                  "angle": "high",
                  "focus": "speaker",
                  "letterbox": true,
                  "intensity": 1.15
                },
                "director": {
                  "scene_mode": "drama_stage",
                  "positioning": "shop_counter",
                  "interaction": "bargaining",
                  "show_decor": false,
                  "cast": [
                    {
                      "role": "youth",
                      "name": "রহিম",
                      "position": "left",
                      "facing": "right",
                      "pose": "talking",
                      "expression": "explaining",
                      "speaking": true,
                      "entry": "walk_left"
                    },
                    {
                      "role": "shopkeeper",
                      "name": "দোকানদার",
                      "position": "right",
                      "facing": "left",
                      "pose": "standing",
                      "expression": "thinking",
                      "speaking": false,
                      "reaction": "listening"
                    },
                    {
                      "role": "mother",
                      "name": "মা",
                      "position": "background",
                      "facing": "camera",
                      "pose": "standing",
                      "expression": "happy",
                      "speaking": false,
                      "reaction": "nodding"
                    }
                  ]
                }
              }
            ]
        """.trimIndent()

        val slides = GeminiCodeBlueprint.parseToMotionSlides(json)
        assertEquals(1, slides.size)
        val slide = slides.first()

        assertEquals("drone_aerial", slide.cinemaModeKey)
        assertTrue(slide.cinemaLetterbox)
        assertEquals(ScenePositioning.STANDING_FRONT_OF_SHOP, slide.positioning)
        assertEquals("bargaining", slide.roleplayPresetKey)
        assertEquals(CastMode.GROUP_3, slide.castMode)
        assertEquals(InteractionMode.ONE_TO_MANY, slide.interactionMode)
        assertEquals("youth", slide.activeSpeaker)
        assertEquals("রহিম", slide.speakerLabel)
        assertEquals("shopkeeper", slide.targetListener)
        assertEquals(3, slide.charactersList.size)
        assertEquals("🛒", slide.emoji)

        val spec = BlueprintCustomSpec.fromJsonString(slide.phpCustomSpecJson)
        assertNotNull(spec)
        val dir = spec?.director
        assertNotNull(dir)
        assertEquals("drama_stage", dir?.sceneMode)
        assertEquals(false, dir?.showDecor)
        assertEquals(3, dir?.cast?.size)
        assertEquals("walk_left", dir?.cast?.get(0)?.entry)
        assertEquals("nodding", dir?.cast?.get(2)?.reaction)
        assertEquals(1.15f, dir?.camera?.intensity ?: 0f, 0.01f)
    }

    @Test
    fun geminiPythonPrompt_containsCinemaDirectorRules() {
        val prompt = GeminiCodeBlueprint.GEMINI_PYTHON_PROMPT
        assertTrue(prompt.contains("drone_aerial"))
        assertTrue(prompt.contains("low_angle"))
        assertTrue(prompt.contains("orbit_reveal"))
        assertTrue(prompt.contains("drama_stage"))
        assertTrue(prompt.contains("clean_cinema"))
        assertTrue(prompt.contains("bargaining"))
        assertTrue(prompt.contains("show_decor"))
        assertFalse(prompt.isBlank())
    }
}
