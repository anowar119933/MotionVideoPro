package com.example

import com.example.data.MasterGeminiPromptBuilder
import com.example.phpstudio.GeminiCodeBlueprint
import com.example.phpstudio.PhpScriptParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GeminiEmojiAndSymbolTest {

    @Test
    fun unicodeEmojiHelpers_handleMultiCodepointAndFlags() {
        assertEquals("🗳️", GeminiCodeBlueprint.extractFirstEmoji("নির্বাচনের ভোট 🗳️ দিন"))
        assertEquals("🇧🇩", GeminiCodeBlueprint.extractFirstEmoji("বাংলাদেশ 🇧🇩 ডিজিটাল"))
        assertEquals("⚖️", GeminiCodeBlueprint.extractFirstEmoji("দাঁড়িপাল্লা ⚖️ প্রতীক"))
        assertEquals("🚀", GeminiCodeBlueprint.extractFirstEmoji("🚀 এআই টুলস এখন হাতে"))

        val extracted = GeminiCodeBlueprint.extractAllEmojis("📱 স্মার্টফোন + 👨‍💻 ডেভেলপার + 🇧🇩 বাংলাদেশ + 🤖 এআই")
        assertEquals(listOf("📱", "👨‍💻", "🇧🇩", "🤖"), extracted)

        assertTrue(GeminiCodeBlueprint.isPureEmojiToken("🗳️"))
        assertTrue(GeminiCodeBlueprint.isPureEmojiToken("🇧🇩"))
        assertTrue(GeminiCodeBlueprint.isPureEmojiToken("👨‍💻"))
        assertTrue(GeminiCodeBlueprint.isPureEmojiToken("⚖️"))
        assertTrue(GeminiCodeBlueprint.isPureEmojiToken("🚀"))
        assertFalse(GeminiCodeBlueprint.isPureEmojiToken("hello"))
        assertFalse(GeminiCodeBlueprint.isPureEmojiToken("নির্বাচন"))
        assertFalse(GeminiCodeBlueprint.isPureEmojiToken("🚀 fast"))
        assertFalse(GeminiCodeBlueprint.isPureEmojiToken(""))
    }

    @Test
    fun parseToMotionSlides_extractsExplicitAndInlineEmojisLogosGadgetsAndSymbols() {
        val sampleJson = """
            [
              {
                "id": 1,
                "start": 0.0,
                "end": 4.0,
                "title": "এআই টুলস বিপ্লব",
                "subtitle": "ChatGPT ও Gemini ব্যবহার করে কাজ সহজ করুন",
                "spoken": "এআই টুলস দিয়ে দ্রুত কাজ করুন",
                "icon": { "emoji": "🤖" },
                "visuals": [
                  { "type": "logo", "name": "ChatGPT" },
                  { "type": "gadget", "name": "Smart Phone" },
                  { "type": "product", "name": "Laptop Pro" }
                ]
              },
              {
                "id": 2,
                "start": 4.0,
                "end": 8.0,
                "title": "বাংলাদেশ নির্বাচন 🗳️",
                "subtitle": "ধানের শীষ ও নৌকা প্রতীক 🇧🇩",
                "spoken": "নির্বাচনে সঠিক প্রতীক বেছে নিন",
                "symbol": "ধানের শীষ",
                "symbols": ["নৌকা প্রতীক", "দাঁড়িপাল্লা"]
              }
            ]
        """.trimIndent()

        val slides = GeminiCodeBlueprint.parseToMotionSlides(sampleJson)
        assertEquals(2, slides.size)

        // Slide 1: explicit icon.emoji + logo/gadget/product visuals
        assertEquals("🤖", slides[0].emoji)
        val firstSpec = slides[0].phpCustomSpecJson
        assertTrue(firstSpec.contains("ChatGPT"))
        assertTrue(firstSpec.contains("gadget"))
        assertTrue(firstSpec.contains("product"))

        // Slide 2: inline emoji auto-extracted + symbol/symbols converted to type="symbol"
        assertEquals("🗳️", slides[1].emoji)
        val secondSpec = slides[1].phpCustomSpecJson
        assertTrue(secondSpec.contains("symbol"))
        assertTrue(secondSpec.contains("ধানের শীষ"))
        assertTrue(secondSpec.contains("নৌকা প্রতীক"))
        assertTrue(secondSpec.contains("দাঁড়িপাল্লা"))
    }

    @Test
    fun allGeminiPrompts_includeEmojiAndBangladeshElectionSymbolsGuidance() {
        val pythonPrompt = GeminiCodeBlueprint.GEMINI_PYTHON_PROMPT
        assertTrue(pythonPrompt.contains("emoji"))
        assertTrue(pythonPrompt.contains(" ধান") || pythonPrompt.contains("ধানের শীষ"))
        assertTrue(pythonPrompt.contains("নৌকা প্রতীক"))
        assertTrue(pythonPrompt.contains("দাঁড়িপাল্লা"))
        assertTrue(pythonPrompt.contains("gadget"))
        assertTrue(pythonPrompt.contains("product"))
        assertTrue(pythonPrompt.contains("logo"))

        val copyAiPrompt = PhpScriptParser.COPY_AI_PROMPT
        assertTrue(copyAiPrompt.contains("emoji"))
        assertTrue(copyAiPrompt.contains("symbol"))
        assertTrue(copyAiPrompt.contains("gadget"))
        assertTrue(copyAiPrompt.contains("product"))
        assertTrue(copyAiPrompt.contains("ধানের শীষ"))

        val masterPrompt = MasterGeminiPromptBuilder.buildFullPrompt("বেস প্রম্পট")
        assertTrue(masterPrompt.contains("[ইমোজি:"))
        assertTrue(masterPrompt.contains("ধানের শীষ"))
        assertTrue(masterPrompt.contains("নৌকা প্রতীক"))
        assertTrue(masterPrompt.contains("দাঁড়িপাল্লা"))
    }
}
