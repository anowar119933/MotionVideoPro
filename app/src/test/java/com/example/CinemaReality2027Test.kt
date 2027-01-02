package com.example

import com.example.graphics.CinemaFilmLookEngine
import com.example.graphics.KineticTypographyRenderer
import com.example.media.AmbientSoundEngine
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
class CinemaReality2027Test {

    @Test
    fun filmLookEngine_resolvesGradesAndTransitionsAccurately() {
        assertEquals(
            CinemaFilmLookEngine.FilmGradePreset.MOODY_NIGHT,
            CinemaFilmLookEngine.resolveGrade(null, "রাতের অন্ধকার রহস্যময় রাস্তা", isDark = true)
        )
        assertEquals(
            CinemaFilmLookEngine.FilmGradePreset.VILLAGE_NATURAL,
            CinemaFilmLookEngine.resolveGrade(null, "গ্রামের নদী ও সবুজ মাঠ", isDark = false)
        )
        assertEquals(
            CinemaFilmLookEngine.FilmGradePreset.GOLDEN_HOUR,
            CinemaFilmLookEngine.resolveGrade("golden_hour", "test", isDark = false)
        )
        assertEquals(
            CinemaFilmLookEngine.FilmGradePreset.NEWSROOM_CRISP,
            CinemaFilmLookEngine.resolveGrade(null, "নির্বাচন সংবাদ ব্রেকিং", isDark = true)
        )

        assertEquals(
            CinemaFilmLookEngine.SlideTransitionType.LIGHT_LEAK_FLASH,
            CinemaFilmLookEngine.resolveTransition("light_leak", 0, isDrama = true)
        )
        assertEquals(
            CinemaFilmLookEngine.SlideTransitionType.CROSS_DISSOLVE,
            CinemaFilmLookEngine.resolveTransition("dissolve", 1, isDrama = false)
        )
        assertEquals(
            CinemaFilmLookEngine.SlideTransitionType.WHIP_PAN_BLUR,
            CinemaFilmLookEngine.resolveTransition("whip_pan", 2, isDrama = false)
        )
    }

    @Test
    fun kineticTypography_countsUpNumbersAndPreservesCalendarYears() {
        val midText = KineticTypographyRenderer.animateNumbersInText("আয় ৳50000 এবং ২০২৭ সালে 50%", 0.10f)
        assertFalse("Expected currency number to count up smoothly at 10%", midText.contains("50000"))
        assertTrue("Expected calendar year 2027 to stay unchanged", midText.contains("২০২৭"))

        val finalText = KineticTypographyRenderer.animateNumbersInText("আয় ৳50000 এবং 50%", 1.0f)
        assertEquals("আয় ৳50000 এবং 50%", finalText)

        assertTrue(KineticTypographyRenderer.isNumericHighlightToken("৳৫০,০০০"))
        assertTrue(KineticTypographyRenderer.isNumericHighlightToken("75%"))
        assertFalse(KineticTypographyRenderer.isNumericHighlightToken("বাংলাদেশ"))
    }

    @Test
    fun ambientSoundEngine_detectsScenesAndSynthesizesSeamlessPcm() {
        assertEquals(
            AmbientSoundEngine.AmbientType.VILLAGE_NATURE,
            AmbientSoundEngine.AmbientType.detectForScene("গ্রামের সকালের দৃশ্য")
        )
        assertEquals(
            AmbientSoundEngine.AmbientType.SOFT_RAIN,
            AmbientSoundEngine.AmbientType.detectForScene("বর্ষার বৃষ্টি")
        )
        assertEquals(
            AmbientSoundEngine.AmbientType.MARKET_MURMUR,
            AmbientSoundEngine.AmbientType.detectForScene("বাজারের দোকান")
        )

        val villagePcm = AmbientSoundEngine.pcmFor(AmbientSoundEngine.AmbientType.VILLAGE_NATURE)
        assertTrue("Village ambient PCM should be non-empty", villagePcm.size >= AmbientSoundEngine.SAMPLE_RATE * 5)
        assertTrue("Village ambient PCM should contain non-silent audio", villagePcm.any { it != 0.toShort() })

        AmbientSoundEngine.AmbientType.entries
            .filter { it != AmbientSoundEngine.AmbientType.NONE }
            .forEach { type ->
                val pcm = AmbientSoundEngine.pcmFor(type)
                assertEquals("${type.name} should synthesize 8s seamless loop", AmbientSoundEngine.SAMPLE_RATE * 8, pcm.size)
                var maxAbs = 0
                var energy = 0.0
                for (s in pcm) {
                    val a = kotlin.math.abs(s.toInt())
                    if (a > maxAbs) maxAbs = a
                    energy += a.toDouble()
                }
                val avgAbs = energy / pcm.size
                assertTrue("${type.name} should have realistic audible peak (got $maxAbs)", maxAbs in 500..32767)
                assertTrue("${type.name} should have dynamic texture (avg $avgAbs < peak $maxAbs)", avgAbs > 5.0 && maxAbs > avgAbs * 2.0)
            }
    }

    @Test
    fun geminiDirectorBlueprint_parsesGradeTransitionAndAmbience() {
        val json = """
            [
              {
                "id": 1,
                "start": 0.0,
                "end": 5.0,
                "title": "গ্রামের সকাল",
                "subtitle": "পাখির ডাকে ঘুম ভাঙল",
                "director": {
                  "scene_mode": "drama_stage",
                  "grade": "golden_hour",
                  "transition": "light_leak",
                  "ambience": "village",
                  "cast": [
                    { "role": "farmer", "name": "কৃষক", "position": "left", "facing": "right", "speaking": true }
                  ]
                }
              }
            ]
        """.trimIndent()

        val slide = GeminiCodeBlueprint.parseToMotionSlides(json).single()
        val spec = BlueprintCustomSpec.fromJsonString(slide.phpCustomSpecJson)
        assertNotNull(spec)
        assertEquals("golden_hour", spec?.director?.grade)
        assertEquals("light_leak", spec?.director?.transition)
        assertEquals("village", spec?.director?.ambience)
        assertTrue(GeminiCodeBlueprint.GEMINI_PYTHON_PROMPT.contains("golden_hour"))
        assertTrue(GeminiCodeBlueprint.GEMINI_PYTHON_PROMPT.contains("ambience"))

        // Verify all remaining Gemini prompt forms stay synced
        val copyPrompt = com.example.phpstudio.PhpScriptParser.COPY_AI_PROMPT
        assertTrue(copyPrompt.contains("drone_aerial"))
        assertTrue(copyPrompt.contains("golden_hour"))
        assertTrue(copyPrompt.contains("light_leak"))
        assertTrue(copyPrompt.contains("ambience"))

        val masterPrompt = com.example.data.MasterGeminiPromptBuilder.buildFullPrompt()
        assertTrue(masterPrompt.contains("drone_aerial"))
        assertTrue(masterPrompt.contains("golden_hour"))
        assertTrue(masterPrompt.contains("light_leak"))
        assertTrue(masterPrompt.contains("ambience"))
    }
}
