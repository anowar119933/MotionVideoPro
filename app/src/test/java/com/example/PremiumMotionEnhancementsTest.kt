package com.example

import com.example.graphics.BengaliGraphemeHelper
import com.example.graphics.SmartIconMatcher
import com.example.graphics.SubtitleCardDesign
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PremiumMotionEnhancementsTest {

    @Test
    fun testLine1_facebookYoutubeTiktok_detectsAllThreeBrandsWithLogos() {
        val text = "ফেসবুক, ইউটিউব আর টিকটকে ভিডিও দিন"
        val brands = BengaliGraphemeHelper.detectAllBrands(text)

        assertEquals(listOf("facebook", "youtube", "tiktok"), brands.map { it.key })
        assertTrue(brands.all { it.hasLogo })
        assertNull(BengaliGraphemeHelper.extractSearchIntent(text))
    }

    @Test
    fun testLine2_googleSearchOnlineBusiness_extractsVerbatimQuery() {
        val text = "গুগলে গিয়ে লিখুন: অনলাইন ব্যবসা"
        val brands = BengaliGraphemeHelper.detectAllBrands(text)
        assertEquals(listOf("google"), brands.map { it.key })
        assertTrue(brands.single().hasLogo)

        val intent = BengaliGraphemeHelper.extractSearchIntent(text)
        assertNotNull(intent)
        assertEquals("google", intent!!.platformKey)
        assertEquals("অনলাইন ব্যবসা", intent.query)
        assertTrue(intent.hasPlatformLogo)

        // Progressive typing must never split Bengali conjuncts (e.g., ব্য in ব্যবসা)
        val steps = (0..10).map { BengaliGraphemeHelper.prefixForProgress(intent.query, it / 10f) }
        assertEquals("", steps.first())
        assertEquals("অনলাইন ব্যবসা", steps.last())
        steps.forEach { partial ->
            assertFalse("Partial prefix must not end with dangling virama/hasant: '$partial'", partial.endsWith('\u09CD'))
            assertTrue("Partial prefix must be intact prefix of full query", intent.query.startsWith(partial))
        }
    }

    @Test
    fun testLine3_moneySavings_noFalseBrandNoSearchAndStrictIconMatched() {
        val text = "আজকে আমরা টাকা সঞ্চয় করা শিখবো"
        assertTrue(BengaliGraphemeHelper.detectAllBrands(text).isEmpty())
        assertNull(BengaliGraphemeHelper.extractSearchIntent(text))

        val icon = SmartIconMatcher.matchStrict(text)
        println("TEST_LINE_3_ICON | key=${icon?.key} | badge=${icon?.badgeText}")
        assertNotNull("Expected money/savings icon for '$text'", icon)
    }

    @Test
    fun unmatchedGenericSentence_hidesIconBox() {
        val text = "কথাটা খুব শান্ত মনে হলো"
        val icon = SmartIconMatcher.matchStrict(text)
        println("UNMATCHED_ICON | key=${icon?.key}")
        assertNull("Unmatched sentence must return null so icon box stays hidden", icon)
    }

    @Test
    fun englishAndMixedBrands_andMissingLogoNameBadgeFallback() {
        val mixed = "Pathao, Netflix আর mybrand.com এ Facebook পেজ খুলুন"
        val brands = BengaliGraphemeHelper.detectAllBrands(mixed)
        val byKey = brands.associateBy { it.key }

        assertTrue(byKey.containsKey("pathao"))
        assertFalse("Pathao has no vector logo -> must use name badge", byKey["pathao"]!!.hasLogo)
        assertTrue(byKey.containsKey("netflix"))
        assertFalse("Netflix has no vector logo -> must use name badge", byKey["netflix"]!!.hasLogo)
        assertTrue(byKey.containsKey("domain_mybrand.com"))
        assertFalse("Unknown domain must use name badge", byKey["domain_mybrand.com"]!!.hasLogo)
        assertTrue(byKey.containsKey("facebook"))
        assertTrue("Facebook must reuse vector logo", byKey["facebook"]!!.hasLogo)
    }

    @Test
    fun nagadCashPhrase_doesNotTriggerNagadBrandLogo() {
        val text = "দোকানে নগদ টাকা দিয়ে কিনলাম"
        assertTrue(BengaliGraphemeHelper.detectAllBrands(text).isEmpty())
    }

    @Test
    fun bengaliGraphemeSplitting_preservesConjunctsAndVowelSigns() {
        val sample = "ব্যবসা ক্ত ঞ্চ স্ক ক্ষ কি কী কে কো"
        val clusters = BengaliGraphemeHelper.splitGraphemes(sample)
        assertTrue("Rejoined clusters must equal original", clusters.joinToString("") == sample)
        clusters.forEach { cluster ->
            assertFalse("Cluster must not end with virama alone: '$cluster'", cluster.endsWith('\u09CD'))
        }
        assertTrue("Expected 'ব্য' to remain intact in clusters: $clusters", clusters.contains("ব্য"))
        assertTrue("Expected 'ক্ত' to remain intact in clusters: $clusters", clusters.contains("ক্ত"))
        assertTrue("Expected 'ক্ষ' to remain intact in clusters: $clusters", clusters.contains("ক্ষ"))
    }

    @Test
    fun subtitleCardDesigns_atLeastTenAndNeverRepeatConsecutively() {
        assertTrue("Expected at least 10 designs", SubtitleCardDesign.entries.size >= 10)
        var prevOrd: Int? = null
        val seen = mutableSetOf<SubtitleCardDesign>()
        for (i in 0 until 30) {
            val design = BengaliGraphemeHelper.resolveCardDesign(i, prevOrd)
            if (prevOrd != null) {
                assertNotEquals("Consecutive slides $i and ${i - 1} must not share design", prevOrd, design.ordinal)
            }
            prevOrd = design.ordinal
            seen.add(design)
        }
        assertEquals("All 12 designs should appear across slides", SubtitleCardDesign.entries.size, seen.size)
    }

    @Test
    fun testRequestedSentence_studentsHealthAndScience_typingPreservesAllConjuncts() {
        val text = "শিক্ষার্থীরা স্বাস্থ্য ও বিজ্ঞান শিখছে"
        val clusters = BengaliGraphemeHelper.splitGraphemes(text)
        println("CLUSTERS_HEALTH_SCIENCE | count=${clusters.size} | ${clusters.joinToString(" | ")}")

        // Rejoined clusters must equal exact verbatim string
        assertEquals(text, clusters.joinToString(""))

        // Every critical Bengali conjunct + vowel sign cluster must stay 100% intact
        val expectedIntact = listOf("শি", "ক্ষা", "র্থী", "রা", "স্বা", "স্থ্য", "বি", "জ্ঞা", "ন", "ছে")
        expectedIntact.forEach { cluster ->
            assertTrue("Expected intact cluster '$cluster' in $clusters", clusters.contains(cluster))
        }

        // Sweep typing across entire slide timeline (0%..100%)
        val progressSamples = (0..100).map { it / 100f }
        var seenCursorOn = false
        var seenCursorOff = false
        progressSamples.forEach { p ->
            val tOn = 0.05f // (0.05 * 4.5).toInt() == 0 -> even -> cursor ON
            val frame = BengaliGraphemeHelper.computeTypingFrame(text, slideProgress = p, t = tOn)
            assertFalse("Typed prefix must never end with dangling virama/hasant: '${frame.typedText}'", frame.typedText.endsWith('\u09CD'))
            assertTrue("Typed prefix must be exact start of full text: '${frame.typedText}'", text.startsWith(frame.typedText))
            if (!frame.isComplete && frame.showCursor) seenCursorOn = true
            if (frame.isComplete && !frame.showCursor) seenCursorOff = true
        }
        assertTrue("Expected blinking cursor to appear while typing", seenCursorOn)
        assertTrue("Expected cursor to hide cleanly after completion", seenCursorOff)

        // Must finish typing before slide ends and hold full sentence for the remaining duration
        val holdFrame = BengaliGraphemeHelper.computeTypingFrame(text, slideProgress = 0.80f, t = 2.0f)
        assertTrue("Full text must finish before slide ends (at 80%)", holdFrame.isComplete)
        assertEquals(text, holdFrame.typedText)
        assertFalse(holdFrame.showCursor)

        // Deterministic Pause/Seek parity: same (progress, t) must always yield identical frame
        val seekA = BengaliGraphemeHelper.computeTypingFrame(text, slideProgress = 0.42f, t = 1.5f)
        val seekB = BengaliGraphemeHelper.computeTypingFrame(text, slideProgress = 0.42f, t = 1.5f)
        assertEquals(seekA, seekB)

        // Verify cursor actually blinks between frames at the same typing progress
        val blinkEven = BengaliGraphemeHelper.computeTypingFrame(text, slideProgress = 0.42f, t = 0.1f)
        val blinkOdd = BengaliGraphemeHelper.computeTypingFrame(text, slideProgress = 0.42f, t = 0.3f)
        assertNotEquals("Cursor should blink over time during typing", blinkEven.showCursor, blinkOdd.showCursor)
    }

    @Test
    fun allSubtitleCardDesigns_haveSolidOpaqueSingleColorBackground() {
        SubtitleCardDesign.entries.forEach { design ->
            val alpha = (design.bgStartHex ushr 24) and 0xFF
            assertEquals("Card ${design.id} background must be solid opaque (alpha=255)", 255, alpha)
        }
    }
}
