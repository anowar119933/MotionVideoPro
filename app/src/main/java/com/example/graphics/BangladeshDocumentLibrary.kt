package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Premium Original-Design Bangladesh Document Slide Library.
 * Covers 42 authentic official documents across 8 categories with 12 bespoke vector layouts,
 * holographic sheen sweeps, QR/barcode/MICR matrices, official seals, non-judicial stamp headers,
 * and automatic Bengali/English keyword matching.
 */
object BangladeshDocumentLibrary {

    enum class DocCategory(val labelBn: String) {
        IDENTITY_CITIZENSHIP("পরিচয় ও নাগরিকত্ব"),
        EDUCATION_QUALIFICATION("শিক্ষা ও যোগ্যতা"),
        ADDRESS_UTILITY("ঠিকানা ও ইউটিলিটি"),
        BANKING_FINANCE_TAX("ব্যাংকিং, আর্থিক ও কর"),
        EMPLOYMENT_BUSINESS("কর্মসংস্থান ও ব্যবসা"),
        VEHICLE_TRAVEL("যানবাহন ও ভ্রমণ"),
        HEALTH_MEDICAL("স্বাস্থ্য ও চিকিৎসা"),
        FAMILY_LEGAL_MISC("পারিবারিক ও আইনগত")
    }

    enum class VisualStyle {
        SMART_CARD,
        OFFICIAL_CERT,
        BOOKLET_PASSPORT,
        CHECK_MICR,
        NON_JUDICIAL_STAMP,
        BOARDING_PASS,
        UTILITY_INVOICE,
        LAB_REPORT,
        QR_CARD,
        NIKAHNAMA,
        PHOTO_SHEET,
        BANK_CARD
    }

    data class DocumentSpec(
        val key: String,
        val titleBn: String,
        val subtitleEn: String,
        val authorityBn: String,
        val category: DocCategory,
        val style: VisualStyle,
        val primaryHex: Int,
        val secondaryHex: Int,
        val accentHex: Int,
        val badgeText: String,
        val fields: List<Pair<String, String>>,
        val keywords: List<String>
    )

    val ALL_DOCUMENTS: List<DocumentSpec> = listOf(
        // === 1. পরিচয় ও নাগরিকত্ব ===
        DocumentSpec(
            key = "nid_card",
            titleBn = "জাতীয় পরিচয়পত্র",
            subtitleEn = "NATIONAL ID CARD • SMART NID",
            authorityBn = "বাংলাদেশ নির্বাচন কমিশন",
            category = DocCategory.IDENTITY_CITIZENSHIP,
            style = VisualStyle.SMART_CARD,
            primaryHex = 0xFF065F46.toInt(),
            secondaryHex = 0xFF0F172A.toInt(),
            accentHex = 0xFFF59E0B.toInt(),
            badgeText = "SMART NID",
            fields = listOf("নাম" to "মোঃ নাগরিক", "NID" to "৫০৫-৮৯২-১৪০২", "জন্ম" to "১৫ মে ১৯৯৫"),
            keywords = listOf("জাতীয় পরিচয়পত্র", "জাতীয় পরিচয়পত্র", "স্মার্ট কার্ড", "স্মার্ট এনআইডি", "ভোটার আইডি", "পরিচয়পত্র", "পরিচয়পত্র", "smart nid", "national id", "nid card", "nid", "এনআইডি", "আইডি কার্ড", "ভোটার কার্ড")
        ),
        DocumentSpec(
            key = "birth_cert",
            titleBn = "জন্ম নিবন্ধন সনদ",
            subtitleEn = "BIRTH REGISTRATION CERTIFICATE",
            authorityBn = "রেজিস্ট্রার জেনারেল, জন্ম ও মৃত্যু নিবন্ধন",
            category = DocCategory.IDENTITY_CITIZENSHIP,
            style = VisualStyle.OFFICIAL_CERT,
            primaryHex = 0xFF047857.toInt(),
            secondaryHex = 0xFFECFDF5.toInt(),
            accentHex = 0xFFD97706.toInt(),
            badgeText = "BDRIS",
            fields = listOf("নিবন্ধন" to "১৯৯৫২৬৯৫৮০১০১", "ধরন" to "ডিজিটাল ১৭ ডিজিট"),
            keywords = listOf("জন্ম নিবন্ধন সনদ", "জন্ম নিবন্ধন", "জন্ম সনদ", "জন্মসনদ", "১৭ ডিজিট", "birth certificate", "birth registration", "bdris")
        ),
        DocumentSpec(
            key = "passport",
            titleBn = "ই-পাসপোর্ট",
            subtitleEn = "PASSPORT • গণপ্রজাতন্ত্রী বাংলাদেশ",
            authorityBn = "ইমিগ্রেশন ও পাসপোর্ট অধিদপ্তর",
            category = DocCategory.IDENTITY_CITIZENSHIP,
            style = VisualStyle.BOOKLET_PASSPORT,
            primaryHex = 0xFF064E3B.toInt(),
            secondaryHex = 0xFF022C22.toInt(),
            accentHex = 0xFFFCD34D.toInt(),
            badgeText = "e-PASSPORT",
            fields = listOf("পাসপোর্ট নং" to "A09845210", "মেয়াদ" to "১০ বছর"),
            keywords = listOf("ই-পাসপোর্ট", "পাসপোর্ট", "মেশিন রিডেবল পাসপোর্ট", "e-passport", "epassport", "passport", "mrp")
        ),
        DocumentSpec(
            key = "citizenship_cert",
            titleBn = "নাগরিকত্ব সনদ",
            subtitleEn = "CITIZENSHIP CERTIFICATE",
            authorityBn = "ইউনিয়ন পরিষদ / পৌরসভা / সিটি কর্পোরেশন",
            category = DocCategory.IDENTITY_CITIZENSHIP,
            style = VisualStyle.OFFICIAL_CERT,
            primaryHex = 0xFF0F766E.toInt(),
            secondaryHex = 0xFFF0FDFA.toInt(),
            accentHex = 0xFF0284C7.toInt(),
            badgeText = "নাগরিক",
            fields = listOf("স্ট্যাটাস" to "স্থায়ী নাগরিক", "ইস্যু" to "সত্যায়িত সিল"),
            keywords = listOf("নাগরিকত্ব সনদ", "নাগরিকত্ব", "নাগরিক সনদ", "citizenship certificate", "citizenship")
        ),
        DocumentSpec(
            key = "heirship_cert",
            titleBn = "পারিবারিক ও ওয়ারিশ সনদ",
            subtitleEn = "FAMILY / HEIRSHIP CERTIFICATE",
            authorityBn = "চেয়ারম্যান / মেয়র কার্যালয়",
            category = DocCategory.IDENTITY_CITIZENSHIP,
            style = VisualStyle.OFFICIAL_CERT,
            primaryHex = 0xFF1D4ED8.toInt(),
            secondaryHex = 0xFFEFF6FF.toInt(),
            accentHex = 0xFFF59E0B.toInt(),
            badgeText = "ওয়ারিশনামা",
            fields = listOf("নথি" to "উত্তরাধিকার তালিকা", "স্বাক্ষর" to "সত্যায়িত"),
            keywords = listOf("পারিবারিক সনদ", "ওয়ারিশ সনদ", "ওয়ারিশ সনদ", "ওয়ারিশনামা", "ওয়ারিশনামা", "উত্তরাধিকার সনদ", "heirship certificate", "family certificate", "warish")
        ),
        DocumentSpec(
            key = "death_cert",
            titleBn = "মৃত্যু সনদ",
            subtitleEn = "DEATH REGISTRATION CERTIFICATE",
            authorityBn = "রেজিস্ট্রার জেনারেল, জন্ম ও মৃত্যু নিবন্ধন",
            category = DocCategory.IDENTITY_CITIZENSHIP,
            style = VisualStyle.OFFICIAL_CERT,
            primaryHex = 0xFF334155.toInt(),
            secondaryHex = 0xFFF8FAFC.toInt(),
            accentHex = 0xFF64748B.toInt(),
            badgeText = "মৃত্যু সনদ",
            fields = listOf("নিবন্ধন" to "BDRIS অনলাইন", "ধরন" to "অফিসিয়াল কপি"),
            keywords = listOf("মৃত্যু সনদ", "মৃত্যু নিবন্ধন", "মৃত্যুসনদ", "death certificate", "death registration")
        ),

        // === 2. শিক্ষা ও যোগ্যতা ===
        DocumentSpec(
            key = "ssc_hsc_cert",
            titleBn = "এসএসসি / এইচএসসি সনদ ও মার্কশিট",
            subtitleEn = "PEC / JSC / SSC / HSC CERTIFICATE & TRANSCRIPT",
            authorityBn = "মাধ্যমিক ও উচ্চ মাধ্যমিক শিক্ষা বোর্ড",
            category = DocCategory.EDUCATION_QUALIFICATION,
            style = VisualStyle.OFFICIAL_CERT,
            primaryHex = 0xFF1E3A8A.toInt(),
            secondaryHex = 0xFFFFFBEB.toInt(),
            accentHex = 0xFFD97706.toInt(),
            badgeText = "শিক্ষা বোর্ড",
            fields = listOf("জিপিএ" to "GPA 5.00", "বোর্ড" to "সত্যায়িত ট্রান্সক্রিপ্ট"),
            keywords = listOf("এসএসসি সনদ", "এইচএসসি সনদ", "মার্কশিট", "পিইসি", "জেএসসি", "এসএসসি", "এইচএসসি", "অষ্টম শ্রেণি", "সমমান", "ssc certificate", "hsc certificate", "marksheet", "ssc", "hsc", "jsc", "pec")
        ),
        DocumentSpec(
            key = "university_degree",
            titleBn = "স্নাতক ও স্নাতকোত্তর সনদ",
            subtitleEn = "UNIVERSITY DEGREE & TRANSCRIPT",
            authorityBn = "বিশ্ববিদ্যালয় মঞ্জুরি কমিশন অনুমোদিত",
            category = DocCategory.EDUCATION_QUALIFICATION,
            style = VisualStyle.OFFICIAL_CERT,
            primaryHex = 0xFF581C87.toInt(),
            secondaryHex = 0xFFFAF5FF.toInt(),
            accentHex = 0xFFEAB308.toInt(),
            badgeText = "DEGREE",
            fields = listOf("ডিগ্রি" to "স্নাতক / স্নাতকোত্তর", "সিজিপিএ" to "3.85 / 4.00"),
            keywords = listOf("স্নাতক", "স্নাতকোত্তর", "ডিগ্রি সনদ", "অনার্স", "মাস্টার্স", "ট্রান্সক্রিপ্ট", "সার্টিফিকেট", "university degree", "bachelor", "masters", "transcript", "degree certificate", "diploma")
        ),
        DocumentSpec(
            key = "testimonial_admit",
            titleBn = "প্রশংসাপত্র ও প্রবেশপত্র",
            subtitleEn = "TESTIMONIAL & ADMIT CARD",
            authorityBn = "শিক্ষা প্রতিষ্ঠান প্রধান / পরীক্ষা নিয়ন্ত্রক",
            category = DocCategory.EDUCATION_QUALIFICATION,
            style = VisualStyle.OFFICIAL_CERT,
            primaryHex = 0xFF0369A1.toInt(),
            secondaryHex = 0xFFF0F9FF.toInt(),
            accentHex = 0xFFF97316.toInt(),
            badgeText = "ADMIT",
            fields = listOf("রোল" to "১২৫৪৮৯", "রেজিঃ" to "২০২২৩৮৪৯১০"),
            keywords = listOf("প্রশংসাপত্র", "প্রবেশপত্র", "এডমিট কার্ড", "টেস্টিমোনিয়াল", "testimonial", "admit card")
        ),
        DocumentSpec(
            key = "vocational_cert",
            titleBn = "কারিগরি ও ভোকেশনাল সনদ",
            subtitleEn = "TECHNICAL & VOCATIONAL CERTIFICATE",
            authorityBn = "বাংলাদেশ কারিগরি শিক্ষা বোর্ড (BTEB)",
            category = DocCategory.EDUCATION_QUALIFICATION,
            style = VisualStyle.QR_CARD,
            primaryHex = 0xFF0E7490.toInt(),
            secondaryHex = 0xFFECFEFF.toInt(),
            accentHex = 0xFF10B981.toInt(),
            badgeText = "BTEB",
            fields = listOf("ট্রেড" to "স্কিল ট্রেনিং", "গ্রেড" to "উত্তীর্ণ"),
            keywords = listOf("কারিগরি সনদ", "ভোকেশনাল", "ট্রেনিং সার্টিফিকেট", "প্রশিক্ষণ সনদ", "দক্ষতা সনদ", "bteb", "vocational", "training certificate", "technical certificate")
        ),
        DocumentSpec(
            key = "language_cert",
            titleBn = "ভাষা দক্ষতার সনদ",
            subtitleEn = "IELTS / TOEFL / JLPT SCORE REPORT",
            authorityBn = "আন্তর্জাতিক ভাষা মূল্যায়ন কেন্দ্র",
            category = DocCategory.EDUCATION_QUALIFICATION,
            style = VisualStyle.QR_CARD,
            primaryHex = 0xFF991B1B.toInt(),
            secondaryHex = 0xFFFEF2F2.toInt(),
            accentHex = 0xFF1E3A8A.toInt(),
            badgeText = "IELTS",
            fields = listOf("ব্যান্ড" to "Overall 7.5", "মেয়াদ" to "২ বছর"),
            keywords = listOf("ভাষা দক্ষতা", "আইইএলটিএস", "টোয়েফল", "ielts", "toefl", "jlpt", "language certificate", "score report")
        ),
        DocumentSpec(
            key = "professional_license",
            titleBn = "পেশাগত লাইসেন্স ও নিবন্ধন",
            subtitleEn = "BMDC / BAR COUNCIL / BTEB LICENSE",
            authorityBn = "বাংলাদেশ পেশাগত রেজিস্ট্রেশন কাউন্সিল",
            category = DocCategory.EDUCATION_QUALIFICATION,
            style = VisualStyle.SMART_CARD,
            primaryHex = 0xFF1E40AF.toInt(),
            secondaryHex = 0xFF0F172A.toInt(),
            accentHex = 0xFF38BDF8.toInt(),
            badgeText = "LICENSE",
            fields = listOf("রেজিঃ" to "A-84512", "ক্যাটাগরি" to "সক্রিয় সদস্য"),
            keywords = listOf("পেশাগত লাইসেন্স", "বার কাউন্সিল", "বিএমডিসি", "bmdc", "bar council", "professional license", "registration card")
        ),

        // === 3. ঠিকানা ও ইউটিলিটি ===
        DocumentSpec(
            key = "utility_bill",
            titleBn = "বিদ্যুৎ / গ্যাস / পানির বিল",
            subtitleEn = "UTILITY BILL COPY (DESCO / TITAS / WASA)",
            authorityBn = "ইউটিলিটি সেবা প্রদানকারী কর্তৃপক্ষ",
            category = DocCategory.ADDRESS_UTILITY,
            style = VisualStyle.UTILITY_INVOICE,
            primaryHex = 0xFF0284C7.toInt(),
            secondaryHex = 0xFFFFFFFF.toInt(),
            accentHex = 0xFF10B981.toInt(),
            badgeText = "PAID BILL",
            fields = listOf("হিসাব" to "৪৮২০১৯-বকেয়া নেই", "মাস" to "সর্বশেষ বিল"),
            keywords = listOf("বিদ্যুৎ বিল", "গ্যাস বিল", "পানির বিল", "কারেন্ট বিল", "ইউটিলিটি বিল", "ডেসকো", "ডিপিডিসি", "পল্লী বিদ্যুৎ", "তিতাস", "ওয়াসা", "utility bill", "electricity bill", "gas bill", "water bill", "desco", "dpdc", "wasa")
        ),
        DocumentSpec(
            key = "holding_tax",
            titleBn = "হোল্ডিং ট্যাক্স ও পৌরকর রসিদ",
            subtitleEn = "HOLDING TAX / MUNICIPAL RECEIPT",
            authorityBn = "সিটি কর্পোরেশন / পৌরসভা রাজস্ব বিভাগ",
            category = DocCategory.ADDRESS_UTILITY,
            style = VisualStyle.UTILITY_INVOICE,
            primaryHex = 0xFF0F766E.toInt(),
            secondaryHex = 0xFFFFFFFF.toInt(),
            accentHex = 0xFFF59E0B.toInt(),
            badgeText = "পৌরকর",
            fields = listOf("হোল্ডিং" to "১২/খ, ওয়ার্ড ০৫", "অর্থবছর" to "পরিশোধিত"),
            keywords = listOf("হোল্ডিং ট্যাক্স", "পৌরকর", "পৌর কর", "হোল্ডিং রসিদ", "holding tax", "municipal tax")
        ),
        DocumentSpec(
            key = "rental_agreement",
            titleBn = "বাড়ি ভাড়ার চুক্তিপত্র",
            subtitleEn = "RENTAL / TENANCY AGREEMENT (৳300 STAMP)",
            authorityBn = "নন-জুডিশিয়াল স্ট্যাম্প চুক্তি",
            category = DocCategory.ADDRESS_UTILITY,
            style = VisualStyle.NON_JUDICIAL_STAMP,
            primaryHex = 0xFF047857.toInt(),
            secondaryHex = 0xFFFFFBEB.toInt(),
            accentHex = 0xFFB45309.toInt(),
            badgeText = "৳ ৩০০ স্ট্যাম্প",
            fields = listOf("পক্ষ" to "মালিক ও ভাড়াটিয়া", "মেয়াদ" to "চুক্তিবদ্ধ"),
            keywords = listOf("বাড়ি ভাড়ার চুক্তিপত্র", "ভাড়ার চুক্তিপত্র", "ভাড়া চুক্তি", "বাড়ি ভাড়া", "rental agreement", "tenancy agreement", "house rent")
        ),
        DocumentSpec(
            key = "land_deed_khatian",
            titleBn = "জমির দলিল, খতিয়ান ও নামজারি",
            subtitleEn = "LAND DEED / KHATIAN / MUTATION / DCR",
            authorityBn = "ভূমি মন্ত্রণালয় • সাব-রেজিস্ট্রি অফিস",
            category = DocCategory.ADDRESS_UTILITY,
            style = VisualStyle.NON_JUDICIAL_STAMP,
            primaryHex = 0xFF14532D.toInt(),
            secondaryHex = 0xFFFEFCE8.toInt(),
            accentHex = 0xFFCA8A04.toInt(),
            badgeText = "ভূমি নথি",
            fields = listOf("খতিয়ান" to "সিএস / এসএ / আরএস", "কর" to "ই-নামজারি ও DCR"),
            keywords = listOf("জমির দলিল", "খতিয়ান", "খতিয়ান", "পর্চা", "নামজারি", "ভূমি উন্নয়ন কর", "ভূমি উন্নয়ন কর", "খাজনা রসিদ", "দলিল", "মিউটেশন", "land deed", "khatian", "porcha", "mutation", "dcr")
        ),

        // === 4. ব্যাংকিং, আর্থিক ও কর ===
        DocumentSpec(
            key = "bank_cheque",
            titleBn = "ব্যাংক পাসবুক ও চেকবই",
            subtitleEn = "BANK PASSBOOK & MICR CHEQUE LEAF",
            authorityBn = "বাংলাদেশ ব্যাংক অনুমোদিত তফসিলি ব্যাংক",
            category = DocCategory.BANKING_FINANCE_TAX,
            style = VisualStyle.CHECK_MICR,
            primaryHex = 0xFF0C4A6E.toInt(),
            secondaryHex = 0xFFF0F9FF.toInt(),
            accentHex = 0xFF0284C7.toInt(),
            badgeText = "MICR",
            fields = listOf("রাউটিং" to "090261234", "হিসাব" to "A/C ****4821"),
            keywords = listOf("পাসবুক", "চেকবই", "চেক পাতা", "ব্যাংক চেক", "চেক", "passbook", "cheque", "checkbook", "check leaf")
        ),
        DocumentSpec(
            key = "bank_statement",
            titleBn = "ব্যাংক স্টেটমেন্ট ও সলভেন্সি",
            subtitleEn = "BANK STATEMENT & SOLVENCY CERTIFICATE",
            authorityBn = "অফিসিয়াল ব্যাংক শাখা সত্যায়িত",
            category = DocCategory.BANKING_FINANCE_TAX,
            style = VisualStyle.UTILITY_INVOICE,
            primaryHex = 0xFF1E3A8A.toInt(),
            secondaryHex = 0xFFFFFFFF.toInt(),
            accentHex = 0xFF0EA5E9.toInt(),
            badgeText = "SOLVENCY",
            fields = listOf("সময়কাল" to "বিগত ৬ মাস", "স্থিতি" to "সত্যায়িত ব্যালেন্স"),
            keywords = listOf("ব্যাংক স্টেটমেন্ট", "সলভেন্সি সার্টিফিকেট", "সলভেন্সি", "হিসাব বিবরণী", "bank statement", "solvency certificate", "solvency")
        ),
        DocumentSpec(
            key = "tin_cert",
            titleBn = "টিআইএন (e-TIN) সার্টিফিকেট",
            subtitleEn = "TAXPAYER IDENTIFICATION NUMBER",
            authorityBn = "জাতীয় রাজস্ব বোর্ড (NBR)",
            category = DocCategory.BANKING_FINANCE_TAX,
            style = VisualStyle.QR_CARD,
            primaryHex = 0xFF065F46.toInt(),
            secondaryHex = 0xFFECFDF5.toInt(),
            accentHex = 0xFF059669.toInt(),
            badgeText = "NBR e-TIN",
            fields = listOf("TIN" to "1234-5678-9012", "সার্কেল" to "কর অঞ্চল-ঢাকা"),
            keywords = listOf("টিআইএন সার্টিফিকেট", "ই-টিআইএন", "টিআইএন", "টিন সার্টিফিকেট", "টিন সনদ", "tin certificate", "e-tin", "etin", "tin")
        ),
        DocumentSpec(
            key = "tax_clearance",
            titleBn = "আয়কর রিটার্ন ও ট্যাক্স ক্লিয়ারেন্স",
            subtitleEn = "INCOME TAX RETURN SLIP / CLEARANCE",
            authorityBn = "জাতীয় রাজস্ব বোর্ড (NBR)",
            category = DocCategory.BANKING_FINANCE_TAX,
            style = VisualStyle.OFFICIAL_CERT,
            primaryHex = 0xFF14532D.toInt(),
            secondaryHex = 0xFFF0FDF4.toInt(),
            accentHex = 0xFF16A34A.toInt(),
            badgeText = "PSR SLIP",
            fields = listOf("রিটার্ন" to "দাখিল প্রমাণপত্র", "অর্থবছর" to "সর্বশেষ"),
            keywords = listOf("আয়কর রিটার্ন", "আয়কর রিটার্ন", "ট্যাক্স ক্লিয়ারেন্স", "ট্যাক্স ক্লিয়ারেন্স", "আয়কর", "ট্যাক্স রিটার্ন", "tax return", "tax clearance", "psr")
        ),
        DocumentSpec(
            key = "vat_cert",
            titleBn = "ভ্যাট (BIN) রেজিস্ট্রেশন সনদ",
            subtitleEn = "VAT / BIN REGISTRATION CERTIFICATE",
            authorityBn = "মূসক ও শুল্ক বিভাগ • NBR",
            category = DocCategory.BANKING_FINANCE_TAX,
            style = VisualStyle.QR_CARD,
            primaryHex = 0xFF7C2D12.toInt(),
            secondaryHex = 0xFFFFF7ED.toInt(),
            accentHex = 0xFFEA580C.toInt(),
            badgeText = "BIN / VAT",
            fields = listOf("BIN" to "001234567-0102", "ধরন" to "মূসক নিবন্ধিত"),
            keywords = listOf("ভ্যাট রেজিস্ট্রেশন", "ভ্যাট সনদ", "বিন সনদ", "মূসক", "vat certificate", "vat registration", "bin certificate")
        ),
        DocumentSpec(
            key = "card_insurance",
            titleBn = "ক্রেডিট / ডেবিট কার্ড ও বিমা পলিসি",
            subtitleEn = "EMV BANK CARD & INSURANCE POLICY",
            authorityBn = "ব্যাংক ও বিমা উন্নয়ন কর্তৃপক্ষ (IDRA)",
            category = DocCategory.BANKING_FINANCE_TAX,
            style = VisualStyle.BANK_CARD,
            primaryHex = 0xFF0F172A.toInt(),
            secondaryHex = 0xFF1E3A8A.toInt(),
            accentHex = 0xFFFACC15.toInt(),
            badgeText = "VISA / MC",
            fields = listOf("নম্বর" to "4532 •••• •••• 8891", "পলিসি" to "সক্রিয় কভার"),
            keywords = listOf("ক্রেডিট কার্ড", "ডেবিট কার্ড", "এটিএম কার্ড", "বিমা পলিসি", "বীমা পলিসি", "লাইফ ইন্সুরেন্স", "credit card", "debit card", "insurance policy", "atm card")
        ),

        // === 5. কর্মসংস্থান ও ব্যবসা ===
        DocumentSpec(
            key = "cv_resume",
            titleBn = "সিভি / রিজিউমি ও কভার লেটার",
            subtitleEn = "CURRICULUM VITAE & COVER LETTER",
            authorityBn = "প্রফেশনাল ক্যারিয়ার প্রোফাইল",
            category = DocCategory.EMPLOYMENT_BUSINESS,
            style = VisualStyle.OFFICIAL_CERT,
            primaryHex = 0xFF1E293B.toInt(),
            secondaryHex = 0xFFFFFFFF.toInt(),
            accentHex = 0xFF2563EB.toInt(),
            badgeText = "CV / BIO",
            fields = listOf("অভিজ্ঞতা" to "স্কিল ও শিক্ষা", "ফরম্যাট" to "PDF প্রফেশনাল"),
            keywords = listOf("সিভি", "রিজিউমি", "জীবনবৃত্তান্ত", "কভার লেটার", "বায়োডাটা", "cv", "resume", "cover letter", "biodata")
        ),
        DocumentSpec(
            key = "employment_letter",
            titleBn = "অ্যাপয়েন্টমেন্ট ও অভিজ্ঞতার সনদ",
            subtitleEn = "APPOINTMENT / JOINING & EXPERIENCE LETTER",
            authorityBn = "মানবসম্পদ বিভাগ (HR)",
            category = DocCategory.EMPLOYMENT_BUSINESS,
            style = VisualStyle.OFFICIAL_CERT,
            primaryHex = 0xFF312E81.toInt(),
            secondaryHex = 0xFFEEF2FF.toInt(),
            accentHex = 0xFF6366F1.toInt(),
            badgeText = "HR LETTER",
            fields = listOf("পত্র" to "নিয়োগ ও যোগদান", "সিল" to "অনুমোদিত"),
            keywords = listOf("অ্যাপয়েন্টমেন্ট লেটার", "জয়েনিং লেটার", "এক্সপেরিয়েন্স সার্টিফিকেট", "অভিজ্ঞতার সনদ", "নিয়োগপত্র", "appointment letter", "joining letter", "experience certificate", "noc")
        ),
        DocumentSpec(
            key = "pay_slip",
            titleBn = "পে-স্লিপ ও স্যালারি সার্টিফিকেট",
            subtitleEn = "MONTHLY PAY SLIP / SALARY CERTIFICATE",
            authorityBn = "হিসাব ও বেতন বিভাগ",
            category = DocCategory.EMPLOYMENT_BUSINESS,
            style = VisualStyle.UTILITY_INVOICE,
            primaryHex = 0xFF047857.toInt(),
            secondaryHex = 0xFFFFFFFF.toInt(),
            accentHex = 0xFF0D9488.toInt(),
            badgeText = "SALARY",
            fields = listOf("বেতন" to "মাসিক বিবরণী", "ব্যাংক" to "ইএফটি প্রদত্ত"),
            keywords = listOf("পে-স্লিপ", "পে স্লিপ", "স্যালারি সার্টিফিকেট", "বেতন বিবরণী", "বেতন সনদ", "pay slip", "payslip", "salary certificate")
        ),
        DocumentSpec(
            key = "trade_license",
            titleBn = "ট্রেড লাইসেন্স",
            subtitleEn = "TRADE LICENSE • ব্যবসা অনুমোদনপত্র",
            authorityBn = "সিটি কর্পোরেশন / পৌরসভা / ইউনিয়ন",
            category = DocCategory.EMPLOYMENT_BUSINESS,
            style = VisualStyle.QR_CARD,
            primaryHex = 0xFF0F766E.toInt(),
            secondaryHex = 0xFFFFFBEB.toInt(),
            accentHex = 0xFFD97706.toInt(),
            badgeText = "TRADE",
            fields = listOf("নং" to "TRAD/DSCC/04512", "মেয়াদ" to "নবায়নকৃত"),
            keywords = listOf("ট্রেড লাইসেন্স", "ব্যবসা লাইসেন্স", "trade license", "business license")
        ),
        DocumentSpec(
            key = "rjsc_incorporation",
            titleBn = "কোম্পানি নিবন্ধন (RJSC / MoA / AoA)",
            subtitleEn = "CERTIFICATE OF INCORPORATION • MoA & AoA",
            authorityBn = "যৌথ মূলধন কোম্পানি ও ফার্মসমূহের পরিদপ্তর",
            category = DocCategory.EMPLOYMENT_BUSINESS,
            style = VisualStyle.OFFICIAL_CERT,
            primaryHex = 0xFF1E3A8A.toInt(),
            secondaryHex = 0xFFF8FAFC.toInt(),
            accentHex = 0xFFB45309.toInt(),
            badgeText = "RJSC",
            fields = listOf("নথি" to "Incorporation", "সংযুক্তি" to "MoA ও AoA"),
            keywords = listOf("যৌথ মূলধনী", "ইনকর্পোরেশন", "মেমোরেন্ডাম", "rjsc", "incorporation", "moa", "aoa")
        ),
        DocumentSpec(
            key = "ecommerce_agreement",
            titleBn = "ই-কমার্স ও মার্চেন্ট অ্যাগ্রিমেন্ট",
            subtitleEn = "E-COMMERCE / DIGITAL PAYMENT AGREEMENT",
            authorityBn = "ডিজিটাল পেমেন্ট গেটওয়ে চুক্তি",
            category = DocCategory.EMPLOYMENT_BUSINESS,
            style = VisualStyle.NON_JUDICIAL_STAMP,
            primaryHex = 0xFF4338CA.toInt(),
            secondaryHex = 0xFFEEF2FF.toInt(),
            accentHex = 0xFFEC4899.toInt(),
            badgeText = "MERCHANT",
            fields = listOf("চুক্তি" to "ই-কমার্স ও MFS", "DBID" to "অনুমোদিত"),
            keywords = listOf("মার্চেন্ট অ্যাগ্রিমেন্ট", "ই-কমার্স চুক্তি", "ডিজিটাল পেমেন্ট চুক্তি", "merchant agreement", "e-commerce agreement", "dbid")
        ),

        // === 6. যানবাহন ও ভ্রমণ ===
        DocumentSpec(
            key = "driving_license",
            titleBn = "ড্রাইভিং লাইসেন্স",
            subtitleEn = "BRTA SMART CARD DRIVING LICENSE",
            authorityBn = "বাংলাদেশ সড়ক পরিবহন কর্তৃপক্ষ (BRTA)",
            category = DocCategory.VEHICLE_TRAVEL,
            style = VisualStyle.SMART_CARD,
            primaryHex = 0xFF1E3A8A.toInt(),
            secondaryHex = 0xFF0F172A.toInt(),
            accentHex = 0xFF38BDF8.toInt(),
            badgeText = "BRTA DL",
            fields = listOf("লাইসেন্স" to "DK-0124589-CL", "শ্রেণি" to "মোটরসাইকেল / লাইট"),
            keywords = listOf("ড্রাইভিং লাইসেন্স", "স্মার্ট কার্ড লাইসেন্স", "লার্নার লাইসেন্স", "শিক্ষানবিশ লাইসেন্স", "ই-লাইসেন্স", "লাইসেন্স", "driving license", "learner license", "e-license", "dl")
        ),
        DocumentSpec(
            key = "vehicle_reg",
            titleBn = "গাড়ির রেজিস্ট্রেশন ও ফিটনেস",
            subtitleEn = "BLUE BOOK • FITNESS • TAX TOKEN",
            authorityBn = "বাংলাদেশ সড়ক পরিবহন কর্তৃপক্ষ (BRTA)",
            category = DocCategory.VEHICLE_TRAVEL,
            style = VisualStyle.SMART_CARD,
            primaryHex = 0xFF0369A1.toInt(),
            secondaryHex = 0xFF082F49.toInt(),
            accentHex = 0xFFFACC15.toInt(),
            badgeText = "BLUE BOOK",
            fields = listOf("রেজিঃ" to "ঢাকা মেট্রো-গ ১২-৪৫০১", "নথি" to "ফিটনেস ও ট্যাক্স টোকেন"),
            keywords = listOf("ব্লু বুক", "ব্লুবুক", "গাড়ির রেজিস্ট্রেশন", "ফিটনেস সার্টিফিকেট", "ফিটনেস", "ট্যাক্স টোকেন", "রেজিস্ট্রেশন সার্টিফিকেট", "blue book", "fitness certificate", "tax token", "vehicle registration")
        ),
        DocumentSpec(
            key = "visa_ticket_hotel",
            titleBn = "ভিসা, এয়ার টিকিট ও হোটেল বুকিং",
            subtitleEn = "VISA • FLIGHT TICKET • HOTEL VOUCHER",
            authorityBn = "দূতাবাস ও ইন্টারন্যাশনাল এয়ারলাইন",
            category = DocCategory.VEHICLE_TRAVEL,
            style = VisualStyle.BOARDING_PASS,
            primaryHex = 0xFF0284C7.toInt(),
            secondaryHex = 0xFFF0F9FF.toInt(),
            accentHex = 0xFFF97316.toInt(),
            badgeText = "BOARDING",
            fields = listOf("রুট" to "DAC ✈ INTL", "বুকিং" to "CONFIRMED"),
            keywords = listOf("ভিসা", "এয়ার টিকিট", "বিমান টিকিট", "হোটেল বুকিং", "বোর্ডিং পাস", "ভিসা কপি", "visa", "air ticket", "flight ticket", "hotel booking", "boarding pass")
        ),
        DocumentSpec(
            key = "idp_license",
            titleBn = "আন্তর্জাতিক ড্রাইভিং পারমিট (IDP)",
            subtitleEn = "INTERNATIONAL DRIVING PERMIT",
            authorityBn = "AAAB / BRTA অনুমোদিত বুকলেট",
            category = DocCategory.VEHICLE_TRAVEL,
            style = VisualStyle.BOOKLET_PASSPORT,
            primaryHex = 0xFF334155.toInt(),
            secondaryHex = 0xFF1E293B.toInt(),
            accentHex = 0xFF38BDF8.toInt(),
            badgeText = "IDP 1968",
            fields = listOf("বৈধতা" to "১৫০+ দেশে গ্রহণযোগ্য", "মেয়াদ" to "১ বছর"),
            keywords = listOf("আন্তর্জাতিক ড্রাইভিং পারমিট", "ইন্টারন্যাশনাল ড্রাইভিং", "আইডিপি", "international driving permit", "idp")
        ),
        DocumentSpec(
            key = "travel_insurance",
            titleBn = "ভ্রমণ বিমা (Travel Insurance)",
            subtitleEn = "INTERNATIONAL TRAVEL INSURANCE POLICY",
            authorityBn = "বিমা উন্নয়ন ও নিয়ন্ত্রণ কর্তৃপক্ষ",
            category = DocCategory.VEHICLE_TRAVEL,
            style = VisualStyle.QR_CARD,
            primaryHex = 0xFF0D9488.toInt(),
            secondaryHex = 0xFFF0FDFA.toInt(),
            accentHex = 0xFF2563EB.toInt(),
            badgeText = "INSURED",
            fields = listOf("কভারেজ" to "USD 50,000", "স্ট্যাটাস" to "ইস্যু সম্পন্ন"),
            keywords = listOf("ভ্রমণ বিমা", "ভ্রমণ বীমা", "ট্রাভেল ইন্সুরেন্স", "travel insurance")
        ),

        // === 7. স্বাস্থ্য ও চিকিৎসা ===
        DocumentSpec(
            key = "vaccine_cert",
            titleBn = "ভ্যাকসিনেশন কার্ড / সনদ",
            subtitleEn = "EPI / COVID-19 VACCINATION CERTIFICATE",
            authorityBn = "স্বাস্থ্য অধিদপ্তর (DGHS • সুরক্ষা)",
            category = DocCategory.HEALTH_MEDICAL,
            style = VisualStyle.QR_CARD,
            primaryHex = 0xFF059669.toInt(),
            secondaryHex = 0xFFECFDF5.toInt(),
            accentHex = 0xFF0284C7.toInt(),
            badgeText = "DGHS QR",
            fields = listOf("টিকা" to "ডোজ সম্পন্ন", "যাচাই" to "QR ভেরিফায়েড"),
            keywords = listOf("ভ্যাকসিনেশন কার্ড", "ভ্যাকসিন সনদ", "টিকা কার্ড", "সুরক্ষা কার্ড", "কোভিড সনদ", "epi card", "vaccine certificate", "vaccination card", "surokkha")
        ),
        DocumentSpec(
            key = "blood_group_report",
            titleBn = "রক্তের গ্রুপ পরীক্ষার রিপোর্ট",
            subtitleEn = "BLOOD GROUP & Rh FACTOR REPORT",
            authorityBn = "অনুমোদিত ডায়াগনস্টিক ল্যাব",
            category = DocCategory.HEALTH_MEDICAL,
            style = VisualStyle.LAB_REPORT,
            primaryHex = 0xFFDC2626.toInt(),
            secondaryHex = 0xFFFEF2F2.toInt(),
            accentHex = 0xFF991B1B.toInt(),
            badgeText = "O+ / A+",
            fields = listOf("গ্রুপ" to "ব্লাড গ্রুপ রিপোর্ট", "সিল" to "ল্যাব ভেরিফায়েড"),
            keywords = listOf("রক্তের গ্রুপ", "ব্লাড গ্রুপ", "রক্ত পরীক্ষা", "blood group", "blood test", "rh factor")
        ),
        DocumentSpec(
            key = "medical_prescription",
            titleBn = "মেডিকেল রিপোর্ট ও প্রেসক্রিপশন",
            subtitleEn = "MEDICAL REPORT • PRESCRIPTION • DISCHARGE",
            authorityBn = "রেজিস্টার্ড চিকিৎসক / হাসপাতাল",
            category = DocCategory.HEALTH_MEDICAL,
            style = VisualStyle.LAB_REPORT,
            primaryHex = 0xFF0284C7.toInt(),
            secondaryHex = 0xFFFFFFFF.toInt(),
            accentHex = 0xFF10B981.toInt(),
            badgeText = "Rx MED",
            fields = listOf("চিকিৎসক" to "MBBS / BMDC সিল", "ধরন" to "ফিটনেস / রিপোর্ট"),
            keywords = listOf("মেডিকেল রিপোর্ট", "মেডিকেল সার্টিফিকেট", "প্রেসক্রিপশন", "ডিসচার্জ সামারি", "মেডিকেল হিস্ট্রি", "ডাক্তারের সনদ", "medical certificate", "medical report", "prescription", "discharge summary", "মেডিকেল")
        ),
        DocumentSpec(
            key = "health_disability_card",
            titleBn = "স্বাস্থ্য বিমা / প্রতিবন্ধী পরিচয়পত্র",
            subtitleEn = "HEALTH INSURANCE / DISABILITY ID CARD",
            authorityBn = "সমাজসেবা অধিদপ্তর / স্বাস্থ্য বিমা",
            category = DocCategory.HEALTH_MEDICAL,
            style = VisualStyle.SMART_CARD,
            primaryHex = 0xFF0F766E.toInt(),
            secondaryHex = 0xFF042F2E.toInt(),
            accentHex = 0xFF2DD4BF.toInt(),
            badgeText = "HEALTH ID",
            fields = listOf("কার্ড" to "স্বাস্থ্য / সুবর্ণ নাগরিক", "অবস্থা" to "সক্রিয়"),
            keywords = listOf("স্বাস্থ্য বিমা", "স্বাস্থ্য বীমা", "প্রতিবন্ধী পরিচয়পত্র", "সুবর্ণ নাগরিক", "health insurance", "disability id", "disability card")
        ),

        // === 8. পারিবারিক, আইনগত ও বিবিধ ===
        DocumentSpec(
            key = "nikahnama",
            titleBn = "কাবিননামা ও বিবাহ নিবন্ধন সনদ",
            subtitleEn = "NIKAHNAMA / MARRIAGE & DIVORCE CERT",
            authorityBn = "কাজী অফিস • আইন ও বিচার বিভাগ",
            category = DocCategory.FAMILY_LEGAL_MISC,
            style = VisualStyle.NIKAHNAMA,
            primaryHex = 0xFF065F46.toInt(),
            secondaryHex = 0xFFFFFBEB.toInt(),
            accentHex = 0xFFD97706.toInt(),
            badgeText = "কাবিননামা",
            fields = listOf("নিবন্ধন" to "বিবাহ / তালাকনামা", "সত্যায়ন" to "নোটারি ও কাজী সিল"),
            keywords = listOf("কাবিননামা", "বিবাহ নিবন্ধন", "বিবাহ সনদ", "ম্যারেজ সার্টিফিকেট", "তালাকনামা", "নিকাহনামা", "nikahnama", "marriage certificate", "divorce certificate")
        ),
        DocumentSpec(
            key = "affidavit_poa",
            titleBn = "অ্যাফিডেভিট ও পাওয়ার অব অ্যাটর্নি",
            subtitleEn = "AFFIDAVIT / POWER OF ATTORNEY",
            authorityBn = "নোটারি পাবলিক / ফার্স্ট ক্লাস ম্যাজিস্ট্রেট",
            category = DocCategory.FAMILY_LEGAL_MISC,
            style = VisualStyle.NON_JUDICIAL_STAMP,
            primaryHex = 0xFF7C2D12.toInt(),
            secondaryHex = 0xFFFEFCE8.toInt(),
            accentHex = 0xFFB45309.toInt(),
            badgeText = "NOTARY",
            fields = listOf("স্ট্যাম্প" to "৳ ৩০০ নন-জুডিশিয়াল", "সিল" to "হলফনামা"),
            keywords = listOf("অ্যাফিডেভিট", "এফিডেভিট", "হলফনামা", "পাওয়ার অব অ্যাটর্নি", "পাওয়ার অব অ্যাটর্নি", "নোটারি", "affidavit", "power of attorney", "notary")
        ),
        DocumentSpec(
            key = "police_clearance",
            titleBn = "পুলিশ ক্লিয়ারেন্স সার্টিফিকেট",
            subtitleEn = "POLICE CLEARANCE CERTIFICATE (PCC)",
            authorityBn = "বাংলাদেশ পুলিশ • স্বরাষ্ট্র মন্ত্রণালয়",
            category = DocCategory.FAMILY_LEGAL_MISC,
            style = VisualStyle.QR_CARD,
            primaryHex = 0xFF1E3A8A.toInt(),
            secondaryHex = 0xFFEFF6FF.toInt(),
            accentHex = 0xFFDC2626.toInt(),
            badgeText = "BD POLICE",
            fields = listOf("রেফঃ" to "PCC-BD-2025", "ভেরিফিকেশন" to "থানা ও QR যাচাই"),
            keywords = listOf("পুলিশ ক্লিয়ারেন্স", "পুলিশ ক্লিয়ারেন্স", "পিসিসি", "police clearance", "pcc")
        ),
        DocumentSpec(
            key = "character_cert",
            titleBn = "চারিত্রিক সনদ",
            subtitleEn = "CHARACTER CERTIFICATE",
            authorityBn = "প্রথম শ্রেণির কর্মকর্তা / চেয়ারম্যান",
            category = DocCategory.FAMILY_LEGAL_MISC,
            style = VisualStyle.OFFICIAL_CERT,
            primaryHex = 0xFF047857.toInt(),
            secondaryHex = 0xFFF0FDF4.toInt(),
            accentHex = 0xFFD97706.toInt(),
            badgeText = "VERIFIED",
            fields = listOf("প্রত্যয়ন" to "উত্তম চরিত্রের অধিকারী", "সিল" to "স্বাক্ষরিত"),
            keywords = listOf("চারিত্রিক সনদ", "প্রত্যয়নপত্র", "প্রত্যয়নপত্র", "character certificate")
        ),
        DocumentSpec(
            key = "passport_photos",
            titleBn = "পাসপোর্ট ও স্ট্যাম্প সাইজ ছবি",
            subtitleEn = "DIGITAL & PRINTED PHOTO SHEET (300×300)",
            authorityBn = "স্টুডিও প্রিন্ট ও অনলাইন স্ক্যান",
            category = DocCategory.FAMILY_LEGAL_MISC,
            style = VisualStyle.PHOTO_SHEET,
            primaryHex = 0xFF0284C7.toInt(),
            secondaryHex = 0xFFF8FAFC.toInt(),
            accentHex = 0xFF0EA5E9.toInt(),
            badgeText = "300×300",
            fields = listOf("সাইজ" to "পাসপোর্ট + স্ট্যাম্প", "ব্যাকগ্রাউন্ড" to "সাদা / নীল"),
            keywords = listOf("পাসপোর্ট সাইজ ছবি", "পাসপোর্ট সাইজের ছবি", "স্ট্যাম্প সাইজ ছবি", "স্ট্যাম্প সাইজের ছবি", "রঙিন ছবি", "সদ্য তোলা ছবি", "সদ্যতোলা ছবি", "ডিজিটাল ছবি", "passport photo", "stamp photo", "ছবি")
        )
    )

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val rect = RectF()

    /**
     * Returns the best matching document spec using longest-keyword-first priority
     * so specific phrases like "মৃত্যু সনদ" or "ওয়ারিশ সনদ" always win over shorter words.
     */
    fun matchDocument(text: String): DocumentSpec? {
        val lower = text.lowercase()
        var bestSpec: DocumentSpec? = null
        var bestScore = 0
        for (doc in ALL_DOCUMENTS) {
            for (kw in doc.keywords) {
                val lk = kw.lowercase()
                if (lower.contains(lk)) {
                    // Prefer longer, more specific keyword matches
                    val score = lk.length * 10 + (if (lk.contains(' ')) 15 else 0)
                    if (score > bestScore) {
                        bestScore = score
                        bestSpec = doc
                    }
                }
            }
        }
        return bestSpec
    }

    /**
     * Detects whether the script explicitly asks about fee/price/cost breakdown charts.
     */
    fun hasExplicitFeeIntent(text: String): Boolean {
        val lower = text.lowercase()
        return listOf("কত টাকা", "খরচ কত", "সরকারি ফি", "ফি চার্ট", "ফি কত", "fee chart", "fees", "cost").any { lower.contains(it) }
    }

    /**
     * Draws an authentic, original-design animated official document slide inside [area].
     */
    fun drawDocumentSlide(
        canvas: Canvas,
        area: RectF,
        doc: DocumentSpec,
        typeface: Typeface,
        progress: Float,
        t: Float
    ) {
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.28f).coerceIn(0f, 1f))
        val bobY = sin(t * 2.8f) * 3.5f
        val tilt = sin(t * 1.9f) * 1.1f

        val pad = min(area.width(), area.height()) * 0.04f
        val cardW = (area.width() - pad * 2f).coerceAtLeast(130f)
        val cardH = (area.height() - pad * 2f).coerceAtLeast(92f)
        val cx = area.centerX()
        val cy = area.centerY() + bobY
        val card = RectF(cx - cardW * 0.5f, cy - cardH * 0.5f, cx + cardW * 0.5f, cy + cardH * 0.5f)
        val corner = min(card.height() * 0.10f, 16f)

        canvas.save()
        canvas.translate(0f, (1f - enter.coerceAtMost(1f)) * 18f)
        canvas.scale(0.86f + 0.14f * enter, 0.86f + 0.14f * enter, cx, cy)
        canvas.rotate(tilt, cx, cy)

        // Elevated drop shadow
        paint.shader = null
        paint.color = Color.argb(115, 2, 6, 23)
        rect.set(card.left + 4f, card.top + 8f, card.right + 4f, card.bottom + 10f)
        canvas.drawRoundRect(rect, corner, corner, paint)

        when (doc.style) {
            VisualStyle.SMART_CARD -> drawSmartCardStyle(canvas, card, corner, doc, typeface, t)
            VisualStyle.BOOKLET_PASSPORT -> drawPassportBookletStyle(canvas, card, corner, doc, typeface, t)
            VisualStyle.CHECK_MICR -> drawMicrChequeStyle(canvas, card, corner, doc, typeface)
            VisualStyle.NON_JUDICIAL_STAMP -> drawNonJudicialStampStyle(canvas, card, corner, doc, typeface)
            VisualStyle.BOARDING_PASS -> drawBoardingPassStyle(canvas, card, corner, doc, typeface, t)
            VisualStyle.UTILITY_INVOICE -> drawUtilityInvoiceStyle(canvas, card, corner, doc, typeface)
            VisualStyle.LAB_REPORT -> drawLabReportStyle(canvas, card, corner, doc, typeface, t)
            VisualStyle.QR_CARD -> drawQrCardStyle(canvas, card, corner, doc, typeface)
            VisualStyle.NIKAHNAMA -> drawNikahnamaStyle(canvas, card, corner, doc, typeface)
            VisualStyle.PHOTO_SHEET -> drawPhotoSheetStyle(canvas, card, corner, doc, typeface)
            VisualStyle.BANK_CARD -> drawBankCardStyle(canvas, card, corner, doc, typeface, t)
            VisualStyle.OFFICIAL_CERT -> drawOfficialCertStyle(canvas, card, corner, doc, typeface)
        }

        // Animated holographic diagonal sheen sweep clipped to card bounds
        canvas.save()
        path.reset()
        path.addRoundRect(card, corner, corner, Path.Direction.CW)
        canvas.clipPath(path)
        val sheenFrac = ((t * 0.45f) % 1.8f) - 0.4f
        val sx = card.left + card.width() * sheenFrac
        paint.shader = LinearGradient(
            sx - 32f, card.top, sx + 32f, card.bottom,
            intArrayOf(Color.TRANSPARENT, Color.argb(60, 255, 255, 255), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(card, paint)
        paint.shader = null
        canvas.restore()

        // Crisp category ribbon chip on bottom-left inside edge
        val pillText = doc.category.labelBn
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textSize = (card.height() * 0.088f).coerceIn(8.5f, 12.5f)
        val pw = paint.measureText(pillText) + 14f
        val ph = paint.textSize * 1.65f
        val pRect = RectF(card.left + 8f, card.bottom - ph - 7f, card.left + 8f + pw, card.bottom - 7f)
        paint.color = Color.argb(225, 15, 23, 42)
        canvas.drawRoundRect(pRect, ph * 0.5f, ph * 0.5f, paint)
        paint.color = 0xFFFFE600.toInt()
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(pillText, pRect.centerX(), pRect.centerY() + paint.textSize * 0.34f, paint)

        // Pulsing verified checkmark seal at bottom-right
        val sealR = (min(card.width(), card.height()) * 0.115f).coerceIn(11f, 20f)
        val sealCx = card.right - sealR - 8f
        val sealCy = card.bottom - sealR - 8f
        val pulse = 1f + 0.08f * sin(t * 5.2f)
        canvas.save()
        canvas.scale(pulse, pulse, sealCx, sealCy)
        paint.color = 0xFF00C853.toInt()
        canvas.drawCircle(sealCx, sealCy, sealR, paint)
        stroke.color = Color.WHITE
        stroke.strokeWidth = 2f
        canvas.drawCircle(sealCx, sealCy, sealR, stroke)
        path.reset()
        path.moveTo(sealCx - sealR * 0.42f, sealCy + sealR * 0.02f)
        path.lineTo(sealCx - sealR * 0.08f, sealCy + sealR * 0.38f)
        path.lineTo(sealCx + sealR * 0.46f, sealCy - sealR * 0.30f)
        stroke.strokeCap = Paint.Cap.ROUND
        stroke.strokeJoin = Paint.Join.ROUND
        stroke.strokeWidth = (sealR * 0.22f).coerceAtLeast(2.2f)
        canvas.drawPath(path, stroke)
        canvas.restore()

        canvas.restore()
    }

    private fun drawSmartCardStyle(
        canvas: Canvas, card: RectF, corner: Float, doc: DocumentSpec, tf: Typeface, t: Float
    ) {
        paint.shader = LinearGradient(
            card.left, card.top, card.right, card.bottom,
            intArrayOf(doc.primaryHex, doc.secondaryHex), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(card, corner, corner, paint)
        paint.shader = null
        stroke.color = doc.accentHex
        stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(card, corner, corner, stroke)

        // Subtle BD map-style radial aura
        paint.color = Color.argb(36, Color.red(doc.accentHex), Color.green(doc.accentHex), Color.blue(doc.accentHex))
        canvas.drawCircle(card.right - card.width() * 0.22f, card.centerY(), card.height() * 0.38f, paint)

        // Header band
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.color = doc.accentHex
        paint.textSize = (card.height() * 0.095f).coerceIn(8.5f, 13f)
        canvas.drawText(doc.authorityBn, card.left + 12f, card.top + card.height() * 0.16f, paint)

        // Main Title
        paint.color = Color.WHITE
        paint.textSize = (card.height() * 0.138f).coerceIn(11f, 18.5f)
        canvas.drawText(doc.titleBn, card.left + 12f, card.top + card.height() * 0.31f, paint)

        // Mini holder portrait slot (left)
        val photoW = card.width() * 0.21f
        val photoH = card.height() * 0.42f
        val photoRect = RectF(card.left + 12f, card.top + card.height() * 0.39f, card.left + 12f + photoW, card.top + card.height() * 0.39f + photoH)
        paint.color = 0xFFE2E8F0.toInt()
        canvas.drawRoundRect(photoRect, 6f, 6f, paint)
        drawMiniAvatar(canvas, photoRect.centerX(), photoRect.centerY(), min(photoW, photoH) * 0.40f, doc.primaryHex)

        // Gold EMV Smart Chip beside photo
        val chipX = photoRect.right + 10f
        val chipY = photoRect.top + 3f
        val chipW = (card.width() * 0.12f).coerceIn(16f, 28f)
        val chipH = chipW * 0.72f
        rect.set(chipX, chipY, chipX + chipW, chipY + chipH)
        paint.shader = LinearGradient(chipX, chipY, chipX + chipW, chipY + chipH, intArrayOf(0xFFFDE68A.toInt(), 0xFFD97706.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, 4f, 4f, paint)
        paint.shader = null
        stroke.color = 0xFF78350F.toInt()
        stroke.strokeWidth = 1f
        canvas.drawRoundRect(rect, 4f, 4f, stroke)
        canvas.drawLine(chipX, rect.centerY(), rect.right, rect.centerY(), stroke)

        // Badge pill top-right
        drawCornerTag(canvas, card.right - 8f, card.top + 8f, doc.badgeText, doc.accentHex, 0xFF0F172A.toInt(), tf, card.height())

        // Card Fields
        var fy = chipY + chipH + card.height() * 0.12f
        paint.textAlign = Paint.Align.LEFT
        doc.fields.take(2).forEach { (k, v) ->
            paint.color = Color.argb(200, 226, 232, 240)
            paint.textSize = (card.height() * 0.088f).coerceIn(8f, 11.5f)
            canvas.drawText("$k: $v", chipX, fy, paint)
            fy += card.height() * 0.12f
        }
    }

    private fun drawPassportBookletStyle(
        canvas: Canvas, card: RectF, corner: Float, doc: DocumentSpec, tf: Typeface, t: Float
    ) {
        paint.shader = LinearGradient(
            card.left, card.top, card.right, card.bottom,
            intArrayOf(doc.primaryHex, doc.secondaryHex), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(card, corner, corner, paint)
        paint.shader = null

        // Gold foil inner frame
        stroke.color = doc.accentHex
        stroke.strokeWidth = 2.4f
        canvas.drawRoundRect(card, corner, corner, stroke)
        stroke.strokeWidth = 1f
        rect.set(card.left + 8f, card.top + 8f, card.right - 8f, card.bottom - 8f)
        canvas.drawRoundRect(rect, corner * 0.6f, corner * 0.6f, stroke)

        // Gold crest emblem in center-top
        val cx = card.centerX()
        val embR = min(card.width(), card.height()) * 0.17f
        val embY = card.top + card.height() * 0.36f
        paint.color = Color.argb(42, 252, 211, 77)
        canvas.drawCircle(cx, embY, embR * 1.18f, paint)
        stroke.color = doc.accentHex
        stroke.strokeWidth = 2.2f
        canvas.drawCircle(cx, embY, embR, stroke)
        paint.color = doc.accentHex
        canvas.drawCircle(cx, embY, embR * 0.42f, paint)

        // Title lines in gold foil
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        paint.color = doc.accentHex
        paint.textSize = (card.height() * 0.145f).coerceIn(11f, 20f)
        canvas.drawText(doc.titleBn, cx, card.top + card.height() * 0.67f, paint)

        paint.textSize = (card.height() * 0.088f).coerceIn(8f, 12f)
        paint.color = Color.argb(230, 254, 243, 199)
        canvas.drawText(doc.subtitleEn, cx, card.top + card.height() * 0.80f, paint)

        // Biometric e-Passport chip mark bottom center
        val cw = 22f
        val ch = 12f
        val cyChip = card.bottom - 16f
        stroke.strokeWidth = 1.6f
        stroke.color = doc.accentHex
        canvas.drawRect(cx - cw * 0.5f, cyChip - ch * 0.5f, cx + cw * 0.5f, cyChip + ch * 0.5f, stroke)
        canvas.drawCircle(cx, cyChip, 3.5f, paint)
    }

    private fun drawOfficialCertStyle(
        canvas: Canvas, card: RectF, corner: Float, doc: DocumentSpec, tf: Typeface
    ) {
        paint.shader = null
        paint.color = doc.secondaryHex
        canvas.drawRoundRect(card, corner, corner, paint)

        // Ornate double official border
        stroke.color = doc.primaryHex
        stroke.strokeWidth = 3.2f
        canvas.drawRoundRect(card, corner, corner, stroke)
        stroke.color = doc.accentHex
        stroke.strokeWidth = 1.5f
        rect.set(card.left + 6f, card.top + 6f, card.right - 6f, card.bottom - 6f)
        canvas.drawRoundRect(rect, corner * 0.6f, corner * 0.6f, stroke)

        // Top official header ribbon
        val barH = card.height() * 0.24f
        rect.set(card.left + 8f, card.top + 8f, card.right - 8f, card.top + 8f + barH)
        paint.color = doc.primaryHex
        canvas.drawRoundRect(rect, 8f, 8f, paint)

        // Authority text
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        paint.color = Color.WHITE
        paint.textSize = (card.height() * 0.095f).coerceIn(8.5f, 13f)
        canvas.drawText(doc.authorityBn, card.centerX(), rect.centerY() + paint.textSize * 0.34f, paint)

        // Subtle circular watermark seal
        paint.color = Color.argb(26, Color.red(doc.primaryHex), Color.green(doc.primaryHex), Color.blue(doc.primaryHex))
        canvas.drawCircle(card.centerX(), card.centerY() + card.height() * 0.08f, card.height() * 0.28f, paint)

        // Document title
        paint.color = doc.primaryHex
        paint.textSize = (card.height() * 0.14f).coerceIn(11f, 18.5f)
        canvas.drawText(doc.titleBn, card.centerX(), card.top + barH + card.height() * 0.24f, paint)

        // Subtitle
        paint.color = 0xFF475569.toInt()
        paint.textSize = (card.height() * 0.075f).coerceIn(7.5f, 10.5f)
        canvas.drawText(doc.subtitleEn, card.centerX(), card.top + barH + card.height() * 0.35f, paint)

        // Simulated crisp official document field lines
        var fy = card.top + barH + card.height() * 0.49f
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = (card.height() * 0.088f).coerceIn(8.5f, 11.5f)
        doc.fields.take(2).forEach { (k, v) ->
            paint.color = 0xFF0F172A.toInt()
            canvas.drawText("• $k: $v", card.left + 16f, fy, paint)
            fy += card.height() * 0.11f
        }

        // Mini badge top-right of inner body
        drawCornerTag(canvas, card.right - 12f, rect.bottom + 6f, doc.badgeText, doc.accentHex, Color.WHITE, tf, card.height() * 0.9f)
    }

    private fun drawQrCardStyle(
        canvas: Canvas, card: RectF, corner: Float, doc: DocumentSpec, tf: Typeface
    ) {
        drawOfficialCertStyle(canvas, card, corner, doc, tf)
        // Add crisp vector QR code matrix on right side
        val qrSize = (min(card.width(), card.height()) * 0.36f).coerceIn(30f, 60f)
        val qrLeft = card.right - qrSize - 16f
        val qrTop = card.centerY() - qrSize * 0.30f
        drawVectorQrBlock(canvas, qrLeft, qrTop, qrSize, 0xFF0F172A.toInt())
    }

    private fun drawNonJudicialStampStyle(
        canvas: Canvas, card: RectF, corner: Float, doc: DocumentSpec, tf: Typeface
    ) {
        paint.color = doc.secondaryHex
        canvas.drawRoundRect(card, corner, corner, paint)
        stroke.color = doc.primaryHex
        stroke.strokeWidth = 3f
        canvas.drawRoundRect(card, corner, corner, stroke)

        // Classic BD Revenue Stamp Ornate Top Band
        val bandH = card.height() * 0.30f
        paint.shader = LinearGradient(
            card.left + 6f, card.top + 6f, card.right - 6f, card.top + bandH,
            intArrayOf(doc.primaryHex, doc.accentHex), null, Shader.TileMode.CLAMP
        )
        rect.set(card.left + 6f, card.top + 6f, card.right - 6f, card.top + bandH)
        canvas.drawRoundRect(rect, 8f, 8f, paint)
        paint.shader = null

        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        paint.color = Color.WHITE
        paint.textSize = (card.height() * 0.115f).coerceIn(9.5f, 15f)
        canvas.drawText("গণপ্রজাতন্ত্রী বাংলাদেশ • স্ট্যাম্প দলিল", card.centerX(), rect.centerY() + paint.textSize * 0.34f, paint)

        // Title
        paint.color = 0xFF0F172A.toInt()
        paint.textSize = (card.height() * 0.138f).coerceIn(11f, 18f)
        canvas.drawText(doc.titleBn, card.centerX(), card.top + bandH + card.height() * 0.19f, paint)

        // Ruled deed text lines + fields
        var ly = card.top + bandH + card.height() * 0.33f
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = (card.height() * 0.088f).coerceIn(8.5f, 11.5f)
        doc.fields.take(2).forEach { (k, v) ->
            paint.color = doc.primaryHex
            canvas.drawText("▪ $k: $v", card.left + 16f, ly, paint)
            ly += card.height() * 0.12f
        }
        drawCornerTag(canvas, card.right - 12f, card.top + bandH + 6f, doc.badgeText, doc.accentHex, Color.WHITE, tf, card.height() * 0.9f)
    }

    private fun drawMicrChequeStyle(
        canvas: Canvas, card: RectF, corner: Float, doc: DocumentSpec, tf: Typeface
    ) {
        paint.shader = LinearGradient(
            card.left, card.top, card.right, card.bottom,
            intArrayOf(0xFFF0F9FF.toInt(), 0xFFE0F2FE.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(card, corner, corner, paint)
        paint.shader = null
        stroke.color = doc.primaryHex
        stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(card, corner, corner, stroke)

        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.color = doc.primaryHex
        paint.textSize = (card.height() * 0.135f).coerceIn(10.5f, 17f)
        canvas.drawText(doc.titleBn, card.left + 14f, card.top + card.height() * 0.24f, paint)

        paint.color = 0xFF334155.toInt()
        paint.textSize = (card.height() * 0.088f).coerceIn(8f, 11.5f)
        canvas.drawText("Pay to: _______________________", card.left + 14f, card.top + card.height() * 0.44f, paint)
        canvas.drawText("৳ ________________", card.left + 14f, card.top + card.height() * 0.59f, paint)

        // MICR bottom routing strip
        rect.set(card.left + 8f, card.bottom - card.height() * 0.24f, card.right - 8f, card.bottom - 8f)
        paint.color = Color.WHITE
        canvas.drawRect(rect, paint)
        paint.color = 0xFF0F172A.toInt()
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = (card.height() * 0.092f).coerceIn(8f, 12f)
        canvas.drawText("⑆090261234⑆  ⑈48219033⑈", rect.centerX(), rect.centerY() + paint.textSize * 0.34f, paint)

        drawCornerTag(canvas, card.right - 10f, card.top + 8f, doc.badgeText, doc.accentHex, Color.WHITE, tf, card.height() * 0.9f)
    }

    private fun drawUtilityInvoiceStyle(
        canvas: Canvas, card: RectF, corner: Float, doc: DocumentSpec, tf: Typeface
    ) {
        paint.color = Color.WHITE
        canvas.drawRoundRect(card, corner, corner, paint)
        stroke.color = doc.primaryHex
        stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(card, corner, corner, stroke)

        val hH = card.height() * 0.26f
        rect.set(card.left, card.top, card.right, card.top + hH)
        paint.color = doc.primaryHex
        canvas.drawRoundRect(rect, corner, corner, paint)
        canvas.drawRect(card.left, card.top + hH * 0.5f, card.right, card.top + hH, paint)

        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.WHITE
        paint.textSize = (card.height() * 0.125f).coerceIn(10f, 16f)
        canvas.drawText(doc.titleBn, card.left + 12f, card.top + hH * 0.68f, paint)

        // Simple invoice table rows
        var ry = card.top + hH + card.height() * 0.14f
        paint.textSize = (card.height() * 0.092f).coerceIn(8.5f, 11.5f)
        doc.fields.take(2).forEach { (k, v) ->
            paint.color = 0xFF0F172A.toInt()
            canvas.drawText(k, card.left + 14f, ry, paint)
            paint.color = doc.primaryHex
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(v, card.right - 14f, ry, paint)
            paint.textAlign = Paint.Align.LEFT
            stroke.color = 0xFFE2E8F0.toInt()
            stroke.strokeWidth = 1.2f
            canvas.drawLine(card.left + 12f, ry + 5f, card.right - 12f, ry + 5f, stroke)
            ry += card.height() * 0.17f
        }

        // Vector barcode strip bottom center
        drawBarcodeStrip(canvas, card.centerX() - 42f, card.bottom - card.height() * 0.21f, 84f, card.height() * 0.12f)
        drawCornerTag(canvas, card.right - 8f, card.top + 8f, doc.badgeText, doc.accentHex, Color.WHITE, tf, card.height() * 0.85f)
    }

    private fun drawBoardingPassStyle(
        canvas: Canvas, card: RectF, corner: Float, doc: DocumentSpec, tf: Typeface, t: Float
    ) {
        paint.color = Color.WHITE
        canvas.drawRoundRect(card, corner, corner, paint)
        stroke.color = doc.primaryHex
        stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(card, corner, corner, stroke)

        val splitX = card.left + card.width() * 0.68f
        val barH = card.height() * 0.26f
        paint.color = doc.primaryHex
        rect.set(card.left, card.top, card.right, card.top + barH)
        canvas.drawRoundRect(rect, corner, corner, paint)
        canvas.drawRect(card.left, card.top + barH * 0.5f, card.right, card.top + barH, paint)

        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.WHITE
        paint.textSize = (card.height() * 0.12f).coerceIn(9.5f, 15f)
        canvas.drawText(doc.titleBn, card.left + 12f, card.top + barH * 0.66f, paint)

        // Dashed tear perforation line
        stroke.color = 0xFF94A3B8.toInt()
        stroke.strokeWidth = 2f
        stroke.pathEffect = DashPathEffect(floatArrayOf(6f, 5f), 0f)
        canvas.drawLine(splitX, card.top + barH + 4f, splitX, card.bottom - 6f, stroke)
        stroke.pathEffect = null

        // Route headline with animated airplane icon
        paint.color = doc.primaryHex
        paint.textSize = (card.height() * 0.16f).coerceIn(12f, 20f)
        canvas.drawText("DAC  ✈  INTL", card.left + 14f, card.top + barH + card.height() * 0.24f, paint)

        paint.color = 0xFF475569.toInt()
        paint.textSize = (card.height() * 0.088f).coerceIn(8f, 11f)
        doc.fields.take(2).forEachIndexed { idx, (k, v) ->
            canvas.drawText("$k: $v", card.left + 14f, card.top + barH + card.height() * (0.40f + idx * 0.13f), paint)
        }

        // Right stub barcode
        drawBarcodeStrip(canvas, splitX + 10f, card.top + barH + 14f, (card.right - splitX - 20f).coerceAtLeast(24f), card.height() * 0.36f)
    }

    private fun drawLabReportStyle(
        canvas: Canvas, card: RectF, corner: Float, doc: DocumentSpec, tf: Typeface, t: Float
    ) {
        paint.color = Color.WHITE
        canvas.drawRoundRect(card, corner, corner, paint)
        stroke.color = doc.primaryHex
        stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(card, corner, corner, stroke)

        val hH = card.height() * 0.27f
        paint.color = doc.primaryHex
        rect.set(card.left, card.top, card.right, card.top + hH)
        canvas.drawRoundRect(rect, corner, corner, paint)
        canvas.drawRect(card.left, card.top + hH * 0.5f, card.right, card.top + hH, paint)

        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.WHITE
        paint.textSize = (card.height() * 0.125f).coerceIn(10f, 16f)
        canvas.drawText("✚ ${doc.titleBn}", card.left + 12f, card.top + hH * 0.68f, paint)

        // Live animated ECG pulse line across middle
        val pulseY = card.top + hH + card.height() * 0.25f
        val startX = card.left + 14f
        val endX = card.right - 14f
        val phase = (t * 2f) % 1f
        path.reset()
        path.moveTo(startX, pulseY)
        val steps = 28
        for (i in 1..steps) {
            val f = i.toFloat() / steps
            val x = startX + (endX - startX) * f
            val wave = if (abs(f - phase) < 0.08f) sin((f - phase) / 0.08f * Math.PI.toFloat()) * card.height() * 0.16f else 0f
            path.lineTo(x, pulseY - wave)
        }
        stroke.color = doc.accentHex
        stroke.strokeWidth = 2.5f
        canvas.drawPath(path, stroke)

        paint.color = 0xFF0F172A.toInt()
        paint.textSize = (card.height() * 0.09f).coerceIn(8.5f, 11.5f)
        doc.fields.take(2).forEachIndexed { i, (k, v) ->
            canvas.drawText("$k: $v", card.left + 14f, pulseY + card.height() * (0.19f + i * 0.12f), paint)
        }
    }

    private fun drawNikahnamaStyle(
        canvas: Canvas, card: RectF, corner: Float, doc: DocumentSpec, tf: Typeface
    ) {
        paint.color = doc.secondaryHex
        canvas.drawRoundRect(card, corner, corner, paint)

        // Ornate emerald & gold traditional double border
        stroke.color = doc.primaryHex
        stroke.strokeWidth = 4f
        canvas.drawRoundRect(card, corner, corner, stroke)
        stroke.color = doc.accentHex
        stroke.strokeWidth = 2f
        rect.set(card.left + 7f, card.top + 7f, card.right - 7f, card.bottom - 7f)
        canvas.drawRoundRect(rect, corner * 0.5f, corner * 0.5f, stroke)

        // Decorative corner rosettes
        paint.color = doc.accentHex
        val cr = 5f
        canvas.drawCircle(card.left + 13f, card.top + 13f, cr, paint)
        canvas.drawCircle(card.right - 13f, card.top + 13f, cr, paint)
        canvas.drawCircle(card.left + 13f, card.bottom - 13f, cr, paint)
        canvas.drawCircle(card.right - 13f, card.bottom - 13f, cr, paint)

        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        paint.color = doc.primaryHex
        paint.textSize = (card.height() * 0.145f).coerceIn(11f, 19f)
        canvas.drawText("✦ ${doc.titleBn} ✦", card.centerX(), card.top + card.height() * 0.34f, paint)

        paint.color = doc.accentHex
        paint.textSize = (card.height() * 0.085f).coerceIn(8f, 11.5f)
        canvas.drawText(doc.authorityBn, card.centerX(), card.top + card.height() * 0.49f, paint)

        paint.color = 0xFF1E293B.toInt()
        paint.textSize = (card.height() * 0.09f).coerceIn(8.5f, 11.5f)
        doc.fields.take(2).forEachIndexed { idx, (k, v) ->
            canvas.drawText("$k: $v", card.centerX(), card.top + card.height() * (0.65f + idx * 0.12f), paint)
        }
    }

    private fun drawPhotoSheetStyle(
        canvas: Canvas, card: RectF, corner: Float, doc: DocumentSpec, tf: Typeface
    ) {
        paint.color = doc.secondaryHex
        canvas.drawRoundRect(card, corner, corner, paint)
        stroke.color = doc.primaryHex
        stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(card, corner, corner, stroke)

        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        paint.color = doc.primaryHex
        paint.textSize = (card.height() * 0.125f).coerceIn(10f, 15.5f)
        canvas.drawText(doc.titleBn, card.centerX(), card.top + card.height() * 0.20f, paint)

        // 4 Passport-size crisp portraits on studio photo sheet
        val cols = 4
        val gap = 8f
        val pW = ((card.width() - 28f - gap * (cols - 1)) / cols).coerceAtLeast(22f)
        val pH = (card.height() * 0.48f).coerceAtLeast(34f)
        val pTop = card.top + card.height() * 0.28f
        val bgColors = intArrayOf(0xFFDBEAFE.toInt(), 0xFFFFFFFF.toInt(), 0xFFDBEAFE.toInt(), 0xFFFFFFFF.toInt())
        for (i in 0 until cols) {
            val left = card.left + 14f + i * (pW + gap)
            rect.set(left, pTop, left + pW, pTop + pH)
            paint.color = bgColors[i]
            canvas.drawRoundRect(rect, 4f, 4f, paint)
            stroke.color = 0xFF64748B.toInt()
            stroke.strokeWidth = 1.2f
            canvas.drawRoundRect(rect, 4f, 4f, stroke)
            drawMiniAvatar(canvas, rect.centerX(), rect.centerY() + 2f, min(pW, pH) * 0.42f, doc.primaryHex)
        }
    }

    private fun drawBankCardStyle(
        canvas: Canvas, card: RectF, corner: Float, doc: DocumentSpec, tf: Typeface, t: Float
    ) {
        paint.shader = LinearGradient(
            card.left, card.top, card.right, card.bottom,
            intArrayOf(doc.primaryHex, doc.secondaryHex, 0xFF312E81.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(card, corner, corner, paint)
        paint.shader = null
        stroke.color = doc.accentHex
        stroke.strokeWidth = 2.4f
        canvas.drawRoundRect(card, corner, corner, stroke)

        // Gold EMV chip
        val cx = card.left + 16f
        val cy = card.top + card.height() * 0.36f
        rect.set(cx, cy, cx + 28f, cy + 20f)
        paint.shader = LinearGradient(cx, cy, cx + 28f, cy + 20f, intArrayOf(0xFFFDE68A.toInt(), 0xFFD97706.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, 5f, 5f, paint)
        paint.shader = null

        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.WHITE
        paint.textSize = (card.height() * 0.12f).coerceIn(10f, 15.5f)
        canvas.drawText(doc.titleBn, card.left + 16f, card.top + card.height() * 0.22f, paint)

        paint.color = doc.accentHex
        paint.textSize = (card.height() * 0.125f).coerceIn(10f, 16f)
        canvas.drawText("4532  ••••  ••••  8891", card.left + 16f, card.top + card.height() * 0.67f, paint)

        // Dual Visa/Mastercard circles top-right
        val cr = (card.height() * 0.095f).coerceIn(8f, 14f)
        paint.color = Color.argb(220, 239, 68, 68)
        canvas.drawCircle(card.right - 28f, card.top + 22f, cr, paint)
        paint.color = Color.argb(220, 245, 158, 11)
        canvas.drawCircle(card.right - 18f, card.top + 22f, cr, paint)
    }

    private fun drawMiniAvatar(canvas: Canvas, cx: Float, cy: Float, r: Float, coatColor: Int) {
        paint.color = 0xFFD99B6C.toInt()
        canvas.drawCircle(cx, cy - r * 0.28f, r * 0.42f, paint)
        paint.color = 0xFF1F2937.toInt()
        rect.set(cx - r * 0.44f, cy - r * 0.72f, cx + r * 0.44f, cy - r * 0.28f)
        canvas.drawArc(rect, 180f, 180f, true, paint)
        paint.color = coatColor
        rect.set(cx - r * 0.72f, cy + r * 0.16f, cx + r * 0.72f, cy + r * 1.15f)
        canvas.drawRoundRect(rect, r * 0.35f, r * 0.35f, paint)
    }

    private fun drawVectorQrBlock(canvas: Canvas, x: Float, y: Float, size: Float, color: Int) {
        paint.color = Color.WHITE
        canvas.drawRoundRect(RectF(x - 3f, y - 3f, x + size + 3f, y + size + 3f), 4f, 4f, paint)
        paint.color = color
        val cells = 7
        val cw = size / cells
        for (r in 0 until cells) {
            for (c in 0 until cells) {
                val isCorner = (r < 2 && c < 2) || (r < 2 && c >= cells - 2) || (r >= cells - 2 && c < 2)
                val isData = ((r * 7 + c * 13) % 3 == 0)
                if (isCorner || isData) {
                    canvas.drawRect(x + c * cw + 0.5f, y + r * cw + 0.5f, x + (c + 1) * cw - 0.5f, y + (r + 1) * cw - 0.5f, paint)
                }
            }
        }
    }

    private fun drawBarcodeStrip(canvas: Canvas, x: Float, y: Float, w: Float, h: Float) {
        paint.color = 0xFF0F172A.toInt()
        val bars = 18
        val step = w / bars
        for (i in 0 until bars) {
            val bw = if (i % 3 == 0) step * 0.65f else step * 0.32f
            canvas.drawRect(x + i * step, y, x + i * step + bw, y + h, paint)
        }
    }

    private fun drawCornerTag(
        canvas: Canvas, right: Float, top: Float, label: String, bg: Int, fg: Int, tf: Typeface, refH: Float
    ) {
        paint.typeface = tf
        paint.isFakeBoldText = true
        paint.textSize = (refH * 0.082f).coerceIn(7.5f, 10.5f)
        val tw = paint.measureText(label) + 12f
        val th = paint.textSize * 1.6f
        rect.set(right - tw, top, right, top + th)
        paint.color = bg
        canvas.drawRoundRect(rect, th * 0.45f, th * 0.45f, paint)
        paint.color = fg
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(label, rect.centerX(), rect.centerY() + paint.textSize * 0.34f, paint)
    }
}
