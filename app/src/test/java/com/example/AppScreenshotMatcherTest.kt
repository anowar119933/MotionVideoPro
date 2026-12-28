package com.example

import com.example.data.AppScreenshotEntry
import com.example.data.AppScreenshotMatcher
import com.example.data.MotionSlide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppScreenshotMatcherTest {

    private fun slide(idx: Int, text: String, startMs: Long = idx * 3000L, promoImages: List<String> = emptyList()) =
        MotionSlide(
            index = idx,
            startMs = startMs,
            endMs = startMs + 3000L,
            text = text,
            promoImages = promoImages
        )

    @Test
    fun smartScriptMatch_matchesBengaliAudioWithEnglishScreenshotFilenames() {
        val slides = listOf(
            slide(0, "প্রথমে অ্যাপে লগইন করুন"),
            slide(1, "এরপর হোম স্ক্রিন দেখতে পাবেন"),
            slide(2, "শেষে বিকাশে পেমেন্ট সম্পন্ন করুন")
        )
        val shots = listOf(
            AppScreenshotEntry("shot_home", "home_page", 0),
            AppScreenshotEntry("shot_pay", "bkash_payment", 1),
            AppScreenshotEntry("shot_login", "login_screen", 2)
        )

        val result = AppScreenshotMatcher.assignToSlides(slides, shots, AppScreenshotMatcher.Mode.SMART_SCRIPT_MATCH)

        assertEquals(3, result.matchedSlideCount)
        assertEquals(3, result.assignedScreenshotCount)
        assertEquals(3, result.keywordMatchCount)
        assertEquals(listOf("shot_login"), result.slides[0].promoImages)
        assertEquals(listOf("shot_home"), result.slides[1].promoImages)
        assertEquals(listOf("shot_pay"), result.slides[2].promoImages)
        // Audio timestamps must stay untouched
        assertEquals(0L, result.slides[0].startMs)
        assertEquals(3000L, result.slides[1].startMs)
        assertEquals(6000L, result.slides[2].startMs)
    }

    @Test
    fun sequentialAll_groupsMultipleScreenshotsWhenMoreShotsThanSlides() {
        val slides = listOf(
            slide(0, "ধাপ ১"),
            slide(1, "ধাপ ২")
        )
        val shots = (0 until 5).map { AppScreenshotEntry("s$it", "IMG_00$it", it) }

        val result = AppScreenshotMatcher.assignToSlides(slides, shots, AppScreenshotMatcher.Mode.SEQUENTIAL_ALL)
        val allAssigned = result.slides.flatMap { it.promoImages }

        assertEquals(2, result.matchedSlideCount)
        assertEquals(5, result.assignedScreenshotCount)
        assertEquals(listOf("s0", "s1", "s2", "s3", "s4"), allAssigned)
    }

    @Test
    fun smartScriptMatch_preservesManualAssignmentsAndSpreadsRemaining() {
        val slides = listOf(
            slide(0, "প্রথম কথা", promoImages = listOf("shot_a")),
            slide(1, "দ্বিতীয় কথা"),
            slide(2, "তৃতীয় কথা")
        )
        val shots = listOf(
            AppScreenshotEntry("shot_a", "IMG_1", 0),
            AppScreenshotEntry("shot_b", "IMG_2", 1),
            AppScreenshotEntry("shot_c", "IMG_3", 2)
        )

        val result = AppScreenshotMatcher.assignToSlides(slides, shots, AppScreenshotMatcher.Mode.SMART_SCRIPT_MATCH)
        assertEquals(listOf("shot_a"), result.slides[0].promoImages)
        assertEquals(listOf("shot_b"), result.slides[1].promoImages)
        assertEquals(listOf("shot_c"), result.slides[2].promoImages)
    }

    @Test
    fun pruneRemovedIds_stripsDeletedScreenshotReferences() {
        val slides = listOf(
            slide(0, "লাইন ১", promoImages = listOf("shot_1", "shot_2")),
            slide(1, "লাইন ২", promoImages = listOf("shot_2"))
        )
        val pruned = AppScreenshotMatcher.pruneRemovedIds(slides, setOf("shot_1"))
        assertEquals(listOf("shot_1"), pruned[0].promoImages)
        assertTrue(pruned[1].promoImages.isEmpty())
    }
}
