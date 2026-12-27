package com.example

import com.example.data.CastMode
import com.example.data.CharacterPose
import com.example.data.HomeScenesCatalog
import com.example.data.KeywordMatcher
import com.example.data.OfflineVisualPlanner
import com.example.data.PlaceType
import com.example.data.SceneBackdrop
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OfflineVisualPlannerTest {

    private fun parseSingle(text: String) =
        KeywordMatcher.parseScript(text).single()

    @Test
    fun sentence1_taraBajareGelo_usesMarketNotStarryNight() {
        val text = "তারা বাজারে গেল"
        val slide = parseSingle(text)

        println("TEST_1 | text='${slide.text}' | backdrop=${slide.backdrop} | place=${slide.placeType} | motionStyle=${slide.motionStyle} | role=${slide.characterRoleId} | cast=${slide.castMode} | pose=${slide.pose} | emoji='${slide.emoji}' | icon3D='${slide.icon3DKey}' | pay='${slide.paymentBrandKey}' | brand='${slide.brandLogoKey}' | reason='${slide.visualMatchReason}'")

        assertEquals(text, slide.text)
        assertEquals(SceneBackdrop.FISH_VEG_MARKET, slide.backdrop)
        assertEquals(PlaceType.STREET_BAZAAR, slide.placeType)
        assertNotEquals(SceneBackdrop.STARRY_NIGHT_FIREFLIES, slide.backdrop)
        assertEquals(CastMode.GROUP_3, slide.castMode)
        assertEquals("youth", slide.characterRoleId)
        assertEquals("", slide.icon3DKey)
        assertEquals("", slide.emoji)
        assertEquals("", slide.paymentBrandKey)
        assertEquals("", slide.brandLogoKey)
    }

    @Test
    fun sentence2_cheleraMatheKhelche_usesVillageFieldNotStadium() {
        val text = "ছেলেরা মাঠে খেলছে"
        val slide = parseSingle(text)

        println("TEST_2 | text='${slide.text}' | backdrop=${slide.backdrop} | place=${slide.placeType} | motionStyle=${slide.motionStyle} | role=${slide.characterRoleId} | cast=${slide.castMode} | pose=${slide.pose} | emoji='${slide.emoji}' | icon3D='${slide.icon3DKey}' | pay='${slide.paymentBrandKey}' | brand='${slide.brandLogoKey}' | reason='${slide.visualMatchReason}'")

        assertEquals(text, slide.text)
        assertEquals(SceneBackdrop.LUSH_VILLAGE, slide.backdrop)
        assertNotEquals(SceneBackdrop.STADIUM, slide.backdrop)
        assertEquals(CastMode.GROUP_3, slide.castMode)
        assertEquals("teen_boy", slide.characterRoleId)
        assertEquals(CharacterPose.RUNNING, slide.pose)
        assertEquals("", slide.paymentBrandKey)
        assertEquals("", slide.brandLogoKey)
    }

    @Test
    fun sentence3_maBasayRannaKorche_usesHomeKitchenNotOffice() {
        val text = "মা বাসায় রান্না করছে"
        val slide = parseSingle(text)

        println("TEST_3 | text='${slide.text}' | backdrop=${slide.backdrop} | place=${slide.placeType} | motionStyle=${slide.motionStyle} | role=${slide.characterRoleId} | cast=${slide.castMode} | pose=${slide.pose} | emoji='${slide.emoji}' | icon3D='${slide.icon3DKey}' | pay='${slide.paymentBrandKey}' | brand='${slide.brandLogoKey}' | reason='${slide.visualMatchReason}'")

        assertEquals(text, slide.text)
        assertEquals(SceneBackdrop.BANGLA_VILLAGE, slide.backdrop)
        assertNotEquals(SceneBackdrop.MODERN_OFFICE, slide.backdrop)
        assertTrue(
            "Expected kitchen home room style, got ${slide.motionStyle}",
            slide.motionStyle.contains("HOME_KITCHEN_06")
        )
        assertEquals("mother", slide.characterRoleId)
        assertEquals(CastMode.SOLO, slide.castMode)
        assertEquals(CharacterPose.COOKING, slide.pose)
        assertFalse(slide.icon3DKey.startsWith("heart_"))
        assertNotEquals("❤️", slide.emoji)
        assertEquals("", slide.paymentBrandKey)
        assertEquals("", slide.brandLogoKey)
    }

    @Test
    fun sentence4_dokandarTakaGunche_usesShopCounterWithoutFakeBrand() {
        val text = "দোকানদার টাকা গুনছে"
        val slide = parseSingle(text)

        println("TEST_4 | text='${slide.text}' | backdrop=${slide.backdrop} | place=${slide.placeType} | motionStyle=${slide.motionStyle} | role=${slide.characterRoleId} | cast=${slide.castMode} | pose=${slide.pose} | emoji='${slide.emoji}' | icon3D='${slide.icon3DKey}' | pay='${slide.paymentBrandKey}' | brand='${slide.brandLogoKey}' | reason='${slide.visualMatchReason}'")

        assertEquals(text, slide.text)
        assertEquals(SceneBackdrop.MARKET_SHOP, slide.backdrop)
        assertEquals(PlaceType.SHOP_FRONT, slide.placeType)
        assertNotEquals(SceneBackdrop.MODERN_OFFICE, slide.backdrop)
        assertEquals("shopkeeper", slide.characterRoleId)
        assertEquals(CastMode.SOLO, slide.castMode)
        assertEquals(CharacterPose.COUNTING_MONEY, slide.pose)
        assertEquals("", slide.paymentBrandKey)
        assertEquals("", slide.brandLogoKey)
    }

    @Test
    fun carryForward_preservesPreviousSceneWhenNoNewPlaceMentioned() {
        val script = "তারা বাজারে গেল।\nসেখানে অনেক ভিড় ছিল।"
        val slides = KeywordMatcher.parseScript(script)
        assertEquals(2, slides.size)
        println("TEST_CARRY | s1=${slides[0].backdrop} | s2=${slides[1].backdrop} | s2Reason='${slides[1].visualMatchReason}'")
        assertEquals(SceneBackdrop.FISH_VEG_MARKET, slides[0].backdrop)
        assertEquals(SceneBackdrop.FISH_VEG_MARKET, slides[1].backdrop)
        assertEquals(PlaceType.STREET_BAZAAR, slides[1].placeType)
    }

    @Test
    fun unmatchedSentence_showsNoUnrelatedIconOrBrandLogo() {
        val text = "আজকের দিনটি শান্ত ছিল"
        val slide = parseSingle(text)
        println("TEST_UNMATCHED | text='${slide.text}' | backdrop=${slide.backdrop} | emoji='${slide.emoji}' | icon3D='${slide.icon3DKey}' | pay='${slide.paymentBrandKey}' | brand='${slide.brandLogoKey}'")
        assertEquals(text, slide.text)
        assertEquals("", slide.emoji)
        assertEquals("", slide.icon3DKey)
        assertEquals("", slide.paymentBrandKey)
        assertEquals("", slide.brandLogoKey)
        assertEquals("", slide.socialPlatformKey)
    }

    @Test
    fun userLockedSlide_isNeverOverwrittenByAutoRematch() {
        val base = parseSingle("মা বাসায় রান্না করছে")
        val locked = base.copy(
            backdrop = SceneBackdrop.SCHOOL_COLLEGE,
            characterRoleId = "teacher",
            pose = CharacterPose.READING,
            emoji = "",
            icon3DKey = "",
            paymentBrandKey = "",
            brandLogoKey = "",
            isUserLocked = true
        )
        val rematched = KeywordMatcher.autoRematchAll(listOf(locked)).single()
        assertTrue(rematched.isUserLocked)
        assertEquals(SceneBackdrop.SCHOOL_COLLEGE, rematched.backdrop)
        assertEquals("teacher", rematched.characterRoleId)
        assertEquals(CharacterPose.READING, rematched.pose)
        assertEquals("", rematched.emoji)
        assertEquals("", rematched.icon3DKey)
        assertFalse(rematched.motionStyle.contains("OFFICE"))
    }
}
