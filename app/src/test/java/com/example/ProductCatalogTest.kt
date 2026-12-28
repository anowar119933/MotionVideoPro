package com.example

import com.example.data.ProductCatalog
import com.example.data.ProductCatalog.ProductGroup
import com.example.data.ProductCatalog.ProductSubCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductCatalogTest {

    @Test
    fun catalogHasNoDuplicateKeysAndValidMetadata() {
        val all = ProductCatalog.ALL_PRODUCTS
        assertTrue("Expected comprehensive catalog with 100+ items, got ${all.size}", all.size >= 100)
        val keys = all.map { it.key.lowercase() }
        assertEquals("Duplicate product keys found!", keys.size, keys.toSet().size)
        all.forEach { item ->
            assertTrue("Blank nameBn for ${item.key}", item.nameBn.isNotBlank())
            assertTrue("Blank logoTag for ${item.key}", item.logoTag.isNotBlank())
            assertTrue("Empty keywords for ${item.key}", item.keywords.isNotEmpty())
        }
        // Every subcategory must be populated
        ProductSubCategory.entries.forEach { sub ->
            assertTrue(
                "Subcategory ${sub.name} has no items",
                ProductCatalog.bySubCategory(sub).isNotEmpty()
            )
        }
    }

    @Test
    fun matchesEveryGroceryCategoryRepresentative() {
        val cases = listOf(
            "আজ বাজার থেকে নাজিরশাইল চাল কিনেছি" to ProductSubCategory.RICE_GRAINS,
            "খাঁটি সরিষার তেল আর ঘি দরকার" to ProductSubCategory.OIL_GHEE,
            "তরকারিতে হলুদ গুঁড়া ও দারুচিনি দিন" to ProductSubCategory.SPICES_BAKING,
            "সকালে হরলিক্স ও কোকাকোলা আনুন" to ProductSubCategory.DAIRY_BEVERAGE,
            "বিকেলে ম্যাগি নুডুলস আর ডেইরি মিল্ক" to ProductSubCategory.SNACKS_CONF,
            "স্যান্ডউইচে টমেটো সস ও মেয়োনিজ" to ProductSubCategory.SAUCE_PICKLE_CAN,
            "কাপড় ধোয়ার জন্য সার্ফ এক্সেল ও হারপিক" to ProductSubCategory.CLEANING_HOME,
            "শ্যাম্পু আর টুথপেস্ট শেষ হয়ে গেছে" to ProductSubCategory.PERSONAL_CARE,
            "ট্রেতে ফার্মের ডিম ও টাটকা আলু" to ProductSubCategory.FRESH_PRODUCE
        )
        cases.forEach { (sentence, expectedSub) ->
            val hits = ProductCatalog.matchProducts(sentence, maxResults = 3)
            assertTrue("Expected match for '$sentence'", hits.isNotEmpty())
            assertTrue(
                "Expected subcategory $expectedSub in '${hits.map { it.subCategory }}' for '$sentence'",
                hits.any { it.subCategory == expectedSub }
            )
        }
    }

    @Test
    fun matchesEveryHomemadeCategoryRepresentative() {
        val cases = listOf(
            "অর্ডার করা যাবে হোমমেড বার্থডে কেক ও নকশি পিঠা" to ProductSubCategory.HM_FOOD_BAKERY,
            "অর্গানিক হেয়ার অয়েল ও ব্রাইডাল মেহেদি কোন" to ProductSubCategory.HM_SKINCARE,
            "হ্যান্ডপেইন্টেড শাড়ি আর নকশিকাঁথা পাবেন" to ProductSubCategory.HM_CRAFTS,
            "সেন্টেড ক্যান্ডেল ও হোমমেড লন্ড্রি ডিটারজেন্ট" to ProductSubCategory.HM_HOUSEHOLD
        )
        cases.forEach { (sentence, expectedSub) ->
            val hits = ProductCatalog.matchProducts(sentence, maxResults = 3)
            assertTrue("Expected match for '$sentence'", hits.isNotEmpty())
            assertTrue(
                "Expected subcategory $expectedSub in '${hits.map { it.subCategory }}' for '$sentence'",
                hits.any { it.subCategory == expectedSub }
            )
            assertTrue(
                "Expected HOMEMADE item for '$sentence'",
                hits.any { it.group == ProductGroup.HOMEMADE }
            )
        }
    }

    @Test
    fun normalizesBengaliNuktaAndHandlesEnglish() {
        val hit1 = ProductCatalog.matchProducts("রাইস ব্র্যান অয়েল", maxResults = 1)
        val hit2 = ProductCatalog.matchProducts("রাইস ব্র্যান অয়েল", maxResults = 1)
        assertTrue(hit1.isNotEmpty() && hit2.isNotEmpty())
        assertEquals(hit1.first().key, hit2.first().key)

        val enHit = ProductCatalog.matchProducts("I bought Maggi noodles and Nutella today", maxResults = 3)
        assertTrue("Expected 2 English matches, got ${enHit.map { it.nameBn }}", enHit.size >= 2)
    }

    @Test
    fun avoidsFalsePositivesOnCommonBengaliSentences() {
        val safeSentences = listOf(
            "তারা বাজারে গেল",
            "ছেলেরা মাঠে খেলছে",
            "মা বাসায় রান্না করছে",
            "দোকানদার টাকা গুনছে",
            "আমরা চাকরি করছি",
            "আজকের দিনটি শান্ত ছিল"
        )
        safeSentences.forEach { sentence ->
            val hits = ProductCatalog.matchProducts(sentence, maxResults = 3)
            assertTrue(
                "Expected NO false-positive product match for '$sentence', but got ${hits.map { it.nameBn }}",
                hits.isEmpty()
            )
        }
    }

    @Test
    fun findsByKeyAndSearchWorks() {
        val first = ProductCatalog.ALL_PRODUCTS.first()
        assertNotNull(ProductCatalog.findByKey(first.key))
        val results = ProductCatalog.search("নকশিকাঁথা")
        assertTrue("Expected search hit for নকশিকাঁথা", results.isNotEmpty())
    }
}
