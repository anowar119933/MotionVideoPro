package com.example.data

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

/**
 * 100% Offline / No-API Facebook Ad Studio models and rule-based Auto-Director Engine.
 * Zero cloud AI, zero API keys, zero network calls.
 */
enum class FbAdSceneSlot(
    val key: String,
    val label: String,
    val labelBn: String,
    val roleLabel: String,
    val roleIdMale: String,
    val roleIdFemale: String,
    val charPresetMale: PromoCharacterPreset,
    val charPresetFemale: PromoCharacterPreset,
    val adScenePreset: AdScenePreset,
    val slidePosition: AdSlidePosition,
    val cameraMode: CinemaCameraMode,
    val transition: TransitionStyle,
    val textReveal: TextRevealStyle,
    val animation3D: Animation3DStyle,
    val cardBoxStyle: CardBoxStyle,
    val entranceStyle: CardEntranceStyle,
    val expression: CharacterExpression,
    val sfxCue: SfxCueType,
    val bgmMood: BgmMood,
    val badgeColorHex: Int,
    val defaultCaptionBn: String
) {
    HOOK(
        key = "hook",
        label = "Hook",
        labelBn = "হুক",
        roleLabel = "Host",
        roleIdMale = "brand_ambassador_male",
        roleIdFemale = "brand_ambassador_female",
        charPresetMale = PromoCharacterPreset.AMBASSADOR_MALE,
        charPresetFemale = PromoCharacterPreset.AMBASSADOR_FEMALE,
        adScenePreset = AdScenePreset.PRODUCT_SHOWCASE,
        slidePosition = AdSlidePosition.CENTER_HERO_FOCUS,
        cameraMode = CinemaCameraMode.DRAMATIC_CLOSEUP_ZOOM,
        transition = TransitionStyle.ZOOM_BURST,
        textReveal = TextRevealStyle.ZOOM_IN,
        animation3D = Animation3DStyle.PULSE_THROB,
        cardBoxStyle = CardBoxStyle.NEWSPAPER_HEADLINE,
        entranceStyle = CardEntranceStyle.POP_BOUNCE,
        expression = CharacterExpression.SHOCKED,
        sfxCue = SfxCueType.FAST_AIR_WHOOSH,
        bgmMood = BgmMood.DRAMATIC_ACTION,
        badgeColorHex = 0xFFEF4444.toInt(),
        defaultCaptionBn = "থামুন! এই সেরা অফারটি মিস করবেন না!"
    ),
    FEATURE(
        key = "feature",
        label = "Feature",
        labelBn = "ফিচার",
        roleLabel = "Demo Narrator",
        roleIdMale = "tech_expert",
        roleIdFemale = "brand_ambassador_female",
        charPresetMale = PromoCharacterPreset.AMBASSADOR_MALE,
        charPresetFemale = PromoCharacterPreset.AMBASSADOR_FEMALE,
        adScenePreset = AdScenePreset.PRODUCT_SHOWCASE,
        slidePosition = AdSlidePosition.SLIDE_IN_FEATURES,
        cameraMode = CinemaCameraMode.KEN_BURNS_PUSH_IN,
        transition = TransitionStyle.WHIP_PAN,
        textReveal = TextRevealStyle.SLIDE_UP,
        animation3D = Animation3DStyle.GLIDE_FORWARD,
        cardBoxStyle = CardBoxStyle.GLASSMORPHISM,
        entranceStyle = CardEntranceStyle.SLIDE_LEFT,
        expression = CharacterExpression.EXPLAINING,
        sfxCue = SfxCueType.WHIP_PAN_SWOOSH,
        bgmMood = BgmMood.BUSINESS_INSPIRE,
        badgeColorHex = 0xFF0284C7.toInt(),
        defaultCaptionBn = "প্রিমিয়াম কোয়ালিটি ও দারুণ সব ফিচার একসাথে।"
    ),
    PROOF(
        key = "proof",
        label = "Proof",
        labelBn = "প্রুফ",
        roleLabel = "Reviewer",
        roleIdMale = "after_customer",
        roleIdFemale = "brand_ambassador_female",
        charPresetMale = PromoCharacterPreset.AFTER_HAPPY,
        charPresetFemale = PromoCharacterPreset.AMBASSADOR_FEMALE,
        adScenePreset = AdScenePreset.BEFORE_VS_AFTER,
        slidePosition = AdSlidePosition.LEFT_CHAR_RIGHT_PROD,
        cameraMode = CinemaCameraMode.SPEAKER_FOCUS_PAN,
        transition = TransitionStyle.FLIP_3D,
        textReveal = TextRevealStyle.PEN_WRITE,
        animation3D = Animation3DStyle.PERSPECTIVE_WOBBLE,
        cardBoxStyle = CardBoxStyle.SPLIT_COMPARISON,
        entranceStyle = CardEntranceStyle.SLIDE_RIGHT,
        expression = CharacterExpression.HAPPY,
        sfxCue = SfxCueType.SUCCESS_CHIME,
        bgmMood = BgmMood.BUSINESS_INSPIRE,
        badgeColorHex = 0xFF7C3AED.toInt(),
        defaultCaptionBn = "সাধারণ পণ্যের চেয়ে কয়েকগুণ ভালো পারফরম্যান্স।"
    ),
    DEMO(
        key = "demo",
        label = "Demo",
        labelBn = "ডেমো",
        roleLabel = "Demo Narrator",
        roleIdMale = "doctor",
        roleIdFemale = "brand_ambassador_female",
        charPresetMale = PromoCharacterPreset.EXPERT_DOCTOR,
        charPresetFemale = PromoCharacterPreset.AMBASSADOR_FEMALE,
        adScenePreset = AdScenePreset.PRODUCT_IN_ACTION,
        slidePosition = AdSlidePosition.RIGHT_CHAR_LEFT_PROD,
        cameraMode = CinemaCameraMode.WALK_TRACKING_SHOT,
        transition = TransitionStyle.FLYING_LAYERS,
        textReveal = TextRevealStyle.SLIDE_UP,
        animation3D = Animation3DStyle.FLOATING_BOUNCE,
        cardBoxStyle = CardBoxStyle.GLASSMORPHISM,
        entranceStyle = CardEntranceStyle.SLIDE_UP,
        expression = CharacterExpression.WORKING_ACTION,
        sfxCue = SfxCueType.FAST_AIR_WHOOSH,
        bgmMood = BgmMood.BUSINESS_INSPIRE,
        badgeColorHex = 0xFF059669.toInt(),
        defaultCaptionBn = "সহজ ব্যবহার ও দ্রুত ফলাফল—হাতে-কলমে প্রমাণ।"
    ),
    TRUST(
        key = "trust",
        label = "Trust",
        labelBn = "ট্রাস্ট",
        roleLabel = "Reviewer",
        roleIdMale = "after_customer",
        roleIdFemale = "brand_ambassador_female",
        charPresetMale = PromoCharacterPreset.AFTER_HAPPY,
        charPresetFemale = PromoCharacterPreset.AMBASSADOR_FEMALE,
        adScenePreset = AdScenePreset.CUSTOMER_REVIEW,
        slidePosition = AdSlidePosition.PIP_PRESENTER,
        cameraMode = CinemaCameraMode.HANDHELD_CINEMA,
        transition = TransitionStyle.WHIP_PAN,
        textReveal = TextRevealStyle.PEN_WRITE,
        animation3D = Animation3DStyle.SPIN_3D_SPARKLE,
        cardBoxStyle = CardBoxStyle.GLASSMORPHISM,
        entranceStyle = CardEntranceStyle.POP_BOUNCE,
        expression = CharacterExpression.BUSINESS_VICTORY_TRIUMPH,
        sfxCue = SfxCueType.CASH_REGISTER_DING,
        bgmMood = BgmMood.HAPPY_WARM,
        badgeColorHex = 0xFFD97706.toInt(),
        defaultCaptionBn = "হাজারো সন্তুষ্ট গ্রাহকের ৫★ রিভিউ ও ক্যাশ অন ডেলিভারি।"
    ),
    OFFER(
        key = "offer",
        label = "Offer",
        labelBn = "অফার",
        roleLabel = "Deal Closer",
        roleIdMale = "delivery_rider",
        roleIdFemale = "brand_ambassador_female",
        charPresetMale = PromoCharacterPreset.DELIVERY_SALESMAN,
        charPresetFemale = PromoCharacterPreset.AMBASSADOR_FEMALE,
        adScenePreset = AdScenePreset.ORDER_DELIVERY,
        slidePosition = AdSlidePosition.CTA_ENDING,
        cameraMode = CinemaCameraMode.DRAMATIC_CLOSEUP_ZOOM,
        transition = TransitionStyle.ZOOM_BURST,
        textReveal = TextRevealStyle.ZOOM_IN,
        animation3D = Animation3DStyle.RING_SHAKE,
        cardBoxStyle = CardBoxStyle.PROGRESS_STAT,
        entranceStyle = CardEntranceStyle.POP_BOUNCE,
        expression = CharacterExpression.BUSINESS_VICTORY_TRIUMPH,
        sfxCue = SfxCueType.CASH_REGISTER_DING,
        bgmMood = BgmMood.HAPPY_WARM,
        badgeColorHex = 0xFFDC2626.toInt(),
        defaultCaptionBn = "সীমিত সময়ের ধামাকা অফার! আজই অর্ডার করুন।"
    );

    companion object {
        val sequence: List<FbAdSceneSlot> = listOf(HOOK, FEATURE, PROOF, DEMO, TRUST, OFFER)
    }
}

data class FbAdImageItem(
    val id: String,
    val orderIndex: Int,
    val sceneSlot: FbAdSceneSlot
)

data class FbAdPricingResult(
    val regularPrice: Double?,
    val offerPrice: Double?,
    val discountPercent: Int,
    val savingsAmount: Double,
    val regularError: String?,
    val offerError: String?,
    val isValid: Boolean
) {
    val regularDisplay: String
        get() = regularPrice?.let { formatBdt(it) } ?: ""

    val offerDisplay: String
        get() = offerPrice?.let { formatBdt(it) } ?: ""

    val discountBadge: String
        get() = if (isValid && discountPercent > 0) "$discountPercent% OFF" else ""

    companion object {
        fun normalizeDigits(raw: String): String {
            val bn = "০১২৩৪৫৬৭৮৯"
            val sb = StringBuilder(raw.length)
            raw.forEach { ch ->
                val idx = bn.indexOf(ch)
                if (idx >= 0) sb.append(('0' + idx)) else sb.append(ch)
            }
            return sb.toString()
        }

        fun formatBdt(value: Double): String {
            val rounded = value.roundToInt()
            return if (kotlin.math.abs(value - rounded) < 0.01) {
                "৳$rounded"
            } else {
                "৳${"%.2f".format(value)}"
            }
        }

        fun parseNumeric(raw: String): Double? {
            val cleaned = normalizeDigits(raw)
                .replace("৳", "")
                .replace("BDT", "", ignoreCase = true)
                .replace("Tk", "", ignoreCase = true)
                .replace(",", "")
                .trim()
            if (cleaned.isEmpty()) return null
            return cleaned.toDoubleOrNull()
        }

        fun calculate(regularRaw: String, offerRaw: String): FbAdPricingResult {
            val reg = parseNumeric(regularRaw)
            val off = parseNumeric(offerRaw)

            val regError = when {
                regularRaw.isBlank() -> "Regular price is required."
                reg == null -> "Enter a valid number for regular price."
                reg <= 0.0 -> "Regular price must be greater than 0."
                else -> null
            }

            val offError = when {
                offerRaw.isBlank() -> "Offer price is required."
                off == null -> "Enter a valid number for offer price."
                off <= 0.0 -> "Offer price must be greater than 0."
                reg != null && reg > 0.0 && off >= reg ->
                    "Offer price must be lower than regular price."
                else -> null
            }

            val valid = regError == null && offError == null && reg != null && off != null && off < reg
            val discount = if (valid) {
                // Exact formula required by spec: Math.round(((regularPrice - offerPrice) / regularPrice) * 100)
                Math.round(((reg!! - off!!) / reg) * 100.0).toInt().coerceIn(0, 99)
            } else {
                0
            }
            val savings = if (valid) (reg!! - off!!).coerceAtLeast(0.0) else 0.0

            return FbAdPricingResult(
                regularPrice = reg,
                offerPrice = off,
                discountPercent = discount,
                savingsAmount = savings,
                regularError = regError,
                offerError = offError,
                isValid = valid
            )
        }
    }
}

data class FbAdCopy(
    val primaryText: String,
    val headline: String,
    val description: String,
    val ctaLabel: String
)

data class FbAdStudioDraft(
    val productName: String = "",
    val category: OnlinePromoCategory = OnlinePromoCategory.GADGETS_ELECTRONICS,
    val imageIds: List<String> = emptyList(),
    val regularPriceText: String = "",
    val offerPriceText: String = "",
    val featuresText: String = "১০০% অরিজিনাল কোয়ালিটি\nসারা দেশে দ্রুত ডেলিভারি\nক্যাশ অন ডেলিভারি সুবিধা",
    val ctaText: String = "Order Now",
    val whatsapp: String = "017XX-XXXXXX",
    val website: String = "www.yourshop.com",
    val trustBadges: Set<PromoTrustBadge> = setOf(
        PromoTrustBadge.ORIGINAL_100,
        PromoTrustBadge.COD_AVAILABLE,
        PromoTrustBadge.FIVE_STAR
    ),
    val scriptText: String = "",
    val defaultSlideSeconds: Int = 4,
    val aspectRatio: AspectRatioMode = AspectRatioMode.PORTRAIT_9_16,
    val showSafeZone: Boolean = true,
    val femalePresenter: Boolean = false
) {
    val mappedImages: List<FbAdImageItem>
        get() = OfflineFbAdDirectorEngine.mapImagesToSlots(imageIds)

    val pricing: FbAdPricingResult
        get() = FbAdPricingResult.calculate(regularPriceText, offerPriceText)
}

object OfflineFbAdDirectorEngine {

    const val MAX_IMAGES = 6
    const val MIN_IMAGES = 1

    private val leadingTimestampRegex = Regex("^\\[\\s*\\d{1,2}:\\d{2}(?:\\s*-\\s*\\d{1,2}:\\d{2})?\\s*]\\s*")
    private val sentenceSplitRegex = Regex("(?<=[।.?!])\\s+")

    /**
     * Maps 1 to 6 uploaded product image IDs to the canonical scene slots:
     * Hook, Feature, Proof, Demo, Trust, Offer.
     */
    fun mapImagesToSlots(imageIds: List<String>): List<FbAdImageItem> {
        val limited = imageIds.take(MAX_IMAGES)
        return limited.mapIndexed { idx, id ->
            val slot = when (limited.size) {
                1 -> FbAdSceneSlot.HOOK
                2 -> if (idx == 0) FbAdSceneSlot.HOOK else FbAdSceneSlot.OFFER
                3 -> when (idx) {
                    0 -> FbAdSceneSlot.HOOK
                    1 -> FbAdSceneSlot.FEATURE
                    else -> FbAdSceneSlot.OFFER
                }
                4 -> when (idx) {
                    0 -> FbAdSceneSlot.HOOK
                    1 -> FbAdSceneSlot.FEATURE
                    2 -> FbAdSceneSlot.PROOF
                    else -> FbAdSceneSlot.OFFER
                }
                5 -> when (idx) {
                    0 -> FbAdSceneSlot.HOOK
                    1 -> FbAdSceneSlot.FEATURE
                    2 -> FbAdSceneSlot.PROOF
                    3 -> FbAdSceneSlot.TRUST
                    else -> FbAdSceneSlot.OFFER
                }
                else -> FbAdSceneSlot.sequence[idx.coerceIn(0, FbAdSceneSlot.sequence.lastIndex)]
            }
            FbAdImageItem(id = id, orderIndex = idx, sceneSlot = slot)
        }
    }

    /**
     * Pure local deterministic script parser (no API):
     * Splits by paragraphs, line breaks, and Bengali/English sentence terminators (। . ? !).
     */
    fun parseScriptDeterministically(script: String): List<String> {
        if (script.isBlank()) return emptyList()
        val lines = mutableListOf<String>()
        script.replace("\r\n", "\n")
            .split(Regex("\\n+"))
            .forEach { rawLine ->
                val cleaned = rawLine.replace(leadingTimestampRegex, "").trim()
                if (cleaned.isEmpty()) return@forEach
                val sentences = cleaned.split(sentenceSplitRegex)
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                if (sentences.isEmpty()) {
                    lines.add(cleaned)
                } else {
                    lines.addAll(sentences)
                }
            }
        return lines
    }

    fun generateSampleScript(
        productName: String,
        regularRaw: String,
        offerRaw: String,
        featuresText: String,
        ctaText: String
    ): String {
        val name = productName.ifBlank { "এই প্রিমিয়াম প্রোডাক্ট" }
        val pricing = FbAdPricingResult.calculate(regularRaw, offerRaw)
        val firstFeature = featuresText.lines().map { it.trim() }.firstOrNull { it.isNotEmpty() }
            ?: "১০০% অরিজিনাল কোয়ালিটি"
        val priceLine = if (pricing.isValid) {
            "নিয়মিত মূল্য ${pricing.regularDisplay}, কিন্তু আজকের অফারে মাত্র ${pricing.offerDisplay}! সরাসরি ${pricing.discountPercent}% ছাড়!"
        } else {
            "আজই পাচ্ছেন সীমিত সময়ের বিশেষ ডিসকাউন্ট অফার!"
        }
        return listOf(
            "থামুন! আপনি কি সেরা $name খুঁজছেন?",
            "$name দিচ্ছে $firstFeature এবং দারুণ পারফরম্যান্স।",
            "সাধারণ পণ্যের চেয়ে এটি অনেক বেশি টেকসই ও নির্ভরযোগ্য।",
            "ব্যবহার করা একদম সহজ—প্রথম দিন থেকেই পার্থক্য বুঝবেন।",
            "হাজারো সন্তুষ্ট কাস্টমার ৫ স্টার রিভিউ দিয়েছেন, থাকছে ক্যাশ অন ডেলিভারি।",
            "$priceLine এখনই $ctaText বাটনে ক্লিক করে অর্ডার কনফার্ম করুন!"
        ).joinToString("\n")
    }

    /**
     * Local template-based Facebook Ad Copy generator (no AI API).
     */
    fun generateLocalAdCopy(draft: FbAdStudioDraft): FbAdCopy {
        val pricing = draft.pricing
        val name = draft.productName.ifBlank { draft.category.labelBn }
        val features = draft.featuresText
            .split('\n', ',', '|')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(5)
        val featureBullets = features.joinToString("\n") { "✅ $it" }
        val trustLine = draft.trustBadges.joinToString(" • ") { it.labelBn }

        val priceBlock = if (pricing.isValid) {
            buildString {
                appendLine("🔥 ধামাকা ${pricing.discountPercent}% ছাড়!")
                appendLine("✖️ নিয়মিত মূল্য: ${pricing.regularDisplay}")
                appendLine("✔️ অফার মূল্য: মাত্র ${pricing.offerDisplay} (সাশ্রয় ${FbAdPricingResult.formatBdt(pricing.savingsAmount)})")
            }.trimEnd()
        } else {
            "🔥 সীমিত সময়ের স্পেশাল অফার চলছে!"
        }

        val contactParts = buildList {
            if (draft.whatsapp.isNotBlank()) add("📱 WhatsApp: ${draft.whatsapp.trim()}")
            if (draft.website.isNotBlank()) add("🌐 ${draft.website.trim()}")
        }.joinToString("\n")

        val primaryText = buildString {
            appendLine("✨ $name — এখন সেরা অফারে!")
            appendLine()
            if (featureBullets.isNotEmpty()) {
                appendLine(featureBullets)
                appendLine()
            }
            appendLine(priceBlock)
            if (trustLine.isNotBlank()) {
                appendLine()
                appendLine("🛡️ $trustLine")
            }
            if (contactParts.isNotBlank()) {
                appendLine()
                appendLine(contactParts)
            }
            appendLine()
            append("👇 দেরি না করে এখনই '${draft.ctaText.ifBlank { "Order Now" }}' বাটনে ক্লিক করুন!")
        }

        val headline = if (pricing.isValid) {
            "$name — ${pricing.discountPercent}% OFF | মাত্র ${pricing.offerDisplay}"
        } else {
            "$name — স্পেশাল অফার!"
        }

        val description = buildList<String> {
            if (pricing.isValid) add("নিয়মিত ${pricing.regularDisplay} → আজ মাত্র ${pricing.offerDisplay}")
            if (draft.trustBadges.contains(PromoTrustBadge.COD_AVAILABLE)) add("ক্যাশ অন ডেলিভারি")
            if (draft.trustBadges.contains(PromoTrustBadge.ORIGINAL_100)) add("১০০% অরিজিনাল")
        }.joinToString(" • ").ifBlank { "${draft.category.labelBn} • দ্রুত ডেলিভারি" }

        return FbAdCopy(
            primaryText = primaryText,
            headline = headline,
            description = description,
            ctaLabel = draft.ctaText.ifBlank { "Order Now" }
        )
    }

    /**
     * Local Rule-Based Auto-Director Engine:
     * Generates complete MotionSlides mapped to the 1–6 product images, parsed script lines,
     * assigned roles, camera motion, kinetic motion-text, transitions, and ALWAYS includes
     * a dedicated Regular Price vs Offer Price + XX% OFF slide!
     */
    fun buildSlides(
        draft: FbAdStudioDraft,
        audioDurationMs: Long = 0L,
        brandName: String = "",
        brandPhone: String = ""
    ): List<MotionSlide> {
        val pricing = draft.pricing
        val mappedImages = draft.mappedImages
        val productName = draft.productName.ifBlank { draft.category.labelBn }
        val scriptLines = parseScriptDeterministically(draft.scriptText)
        val features = draft.featuresText
            .split('\n', ',', '|')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("১০০% অরিজিনাল কোয়ালিটি", "দ্রুত হোম ডেলিভারি", "ক্যাশ অন ডেলিভারি") }

        val targetOfferSlideText = if (pricing.isValid) {
            "$productName — নিয়মিত ${pricing.regularDisplay}, অফার মূল্য মাত্র ${pricing.offerDisplay}! সরাসরি ${pricing.discountPercent}% OFF!"
        } else {
            "$productName — আজকের স্পেশাল অফার! এখনই ${draft.ctaText.ifBlank { "Order Now" }} করুন।"
        }

        // Build scene slots plan: always preserve non-offer slots from uploaded images/script,
        // and ALWAYS finish with a dedicated OFFER (Price & Discount) slide!
        data class SlidePlan(
            val slot: FbAdSceneSlot,
            val imageIndex: Int,
            val text: String
        )

        val baseSlots = if (mappedImages.isEmpty()) {
            listOf(
                FbAdSceneSlot.HOOK to -1,
                FbAdSceneSlot.FEATURE to -1,
                FbAdSceneSlot.TRUST to -1
            )
        } else {
            val nonOffer = mappedImages.filter { it.sceneSlot != FbAdSceneSlot.OFFER }
                .map { it.sceneSlot to it.orderIndex }
            nonOffer.ifEmpty { listOf(FbAdSceneSlot.HOOK to mappedImages.first().orderIndex) }
        }

        val offerImageIdx = mappedImages.lastOrNull { it.sceneSlot == FbAdSceneSlot.OFFER }?.orderIndex
            ?: mappedImages.lastOrNull()?.orderIndex
            ?: -1

        val plans = mutableListOf<SlidePlan>()
        if (scriptLines.isEmpty()) {
            baseSlots.forEach { (slot, imgIdx) ->
                val line = when (slot) {
                    FbAdSceneSlot.HOOK -> "🔥 $productName — ${slot.defaultCaptionBn}"
                    FbAdSceneSlot.FEATURE -> features.firstOrNull() ?: slot.defaultCaptionBn
                    else -> slot.defaultCaptionBn
                }
                plans.add(SlidePlan(slot, imgIdx, line))
            }
            plans.add(SlidePlan(FbAdSceneSlot.OFFER, offerImageIdx, targetOfferSlideText))
        } else {
            // If script has 1+ lines: reserve last line (or append dedicated offer slide) for OFFER.
            val nonOfferLines = if (scriptLines.size >= 2) scriptLines.dropLast(1) else scriptLines
            nonOfferLines.forEachIndexed { i, line ->
                val slotPair = baseSlots.getOrNull(i) ?: run {
                    val cycle = listOf(
                        FbAdSceneSlot.FEATURE,
                        FbAdSceneSlot.PROOF,
                        FbAdSceneSlot.DEMO,
                        FbAdSceneSlot.TRUST
                    )
                    val s = cycle[i % cycle.size]
                    val img = if (mappedImages.isNotEmpty()) i % mappedImages.size else -1
                    s to img
                }
                plans.add(SlidePlan(slotPair.first, slotPair.second, line))
            }
            val offerText = if (scriptLines.size >= 2) {
                val last = scriptLines.last()
                if (pricing.isValid && !last.contains("%")) {
                    "$last (${pricing.regularDisplay} → ${pricing.offerDisplay}, ${pricing.discountBadge})"
                } else last
            } else {
                targetOfferSlideText
            }
            plans.add(SlidePlan(FbAdSceneSlot.OFFER, offerImageIdx, offerText))
        }

        // Distribute timing deterministically
        val durationsMs = distributeDurations(
            texts = plans.map { it.text },
            audioDurationMs = audioDurationMs,
            defaultSlideSeconds = draft.defaultSlideSeconds.coerceIn(2, 10)
        )

        val trustCsv = PromoTrustBadge.toCsv(draft.trustBadges)
        val featuresPipe = features.take(4).joinToString("|")
        val discountLabel = if (pricing.isValid) pricing.discountBadge else "SPECIAL OFFER"
        val oldPriceStr = if (pricing.isValid) pricing.regularDisplay else ""
        val newPriceStr = if (pricing.isValid) pricing.offerDisplay else ""
        val websiteStr = draft.website.ifBlank { brandName.ifBlank { "www.yourshop.com" } }
        val whatsappStr = draft.whatsapp.ifBlank { brandPhone.ifBlank { "017XX-XXXXXX" } }
        val ctaLabel = draft.ctaText.ifBlank { "Order Now" }
        val productType = resolvePromoProductType(draft.category)
        val offerType = if (pricing.isValid) PromoOfferType.DISCOUNT_PERCENT else PromoOfferType.SPECIAL_OFFER

        var cursorMs = 0L
        return plans.mapIndexed { idx, plan ->
            val dur = durationsMs[idx]
            val start = cursorMs
            val end = cursorMs + dur
            cursorMs = end

            val slot = plan.slot
            val roleId = if (draft.femalePresenter) slot.roleIdFemale else slot.roleIdMale
            val charPreset = if (draft.femalePresenter) slot.charPresetFemale else slot.charPresetMale
            val isOfferSlide = slot == FbAdSceneSlot.OFFER

            val badgeText = when {
                isOfferSlide && pricing.isValid -> pricing.discountBadge
                pricing.isValid && slot == FbAdSceneSlot.HOOK -> "${pricing.discountBadge} • ${slot.labelBn}"
                else -> "${slot.label} • ${slot.roleLabel}"
            }

            MotionSlide(
                index = idx,
                startMs = start,
                endMs = end,
                text = plan.text,
                highlightedKeywords = buildList {
                    if (productName.isNotBlank()) add(productName)
                    if (pricing.isValid) {
                        add(pricing.discountBadge)
                        add(pricing.offerDisplay)
                    }
                    if (isOfferSlide) add(ctaLabel)
                },
                badgeLabel = badgeText,
                statusPillLabel = if (isOfferSlide && pricing.isValid) pricing.discountBadge else slot.labelBn,
                statusPillColorHex = slot.badgeColorHex,
                stepNumberLabel = "${idx + 1}",
                emoji = when (slot) {
                    FbAdSceneSlot.HOOK -> "🔥"
                    FbAdSceneSlot.FEATURE -> "✨"
                    FbAdSceneSlot.PROOF -> "📊"
                    FbAdSceneSlot.DEMO -> "🛠️"
                    FbAdSceneSlot.TRUST -> "⭐"
                    FbAdSceneSlot.OFFER -> "🏷️"
                },
                layoutType = if (isOfferSlide) SlideLayoutType.HERO_3D_SPOTLIGHT else SlideLayoutType.CHARACTER_SPEECH,
                entranceStyle = slot.entranceStyle,
                transitionStyle = slot.transition,
                characterExpression = slot.expression,
                cardBoxStyle = slot.cardBoxStyle,
                ctaLabel = ctaLabel,
                backdrop = SceneBackdrop.STUDIO_DARK,
                animation3D = slot.animation3D,
                textReveal = slot.textReveal,
                theme = if (isOfferSlide) NewspaperTheme.ROYAL_GOLD else NewspaperTheme.ROYAL_NAVY_HEADLINE,
                sfxCue = slot.sfxCue,
                showFloatingCoins = isOfferSlide,
                showConfetti = isOfferSlide,
                characterRoleId = roleId,
                speakerLabel = slot.roleLabel,
                activeSpeaker = roleId,
                cameraFraming = if (isOfferSlide) CameraFraming.CLOSE_UP else CameraFraming.MEDIUM,
                cinemaModeKey = slot.cameraMode.key,
                cinemaLetterbox = false,
                promoEnabled = true,
                promoProductKey = productType.key,
                promoOfferKey = offerType.key,
                promoTitle = productName,
                promoOldPrice = oldPriceStr,
                promoNewPrice = newPriceStr,
                promoDiscountLabel = discountLabel,
                promoScenePresetKey = slot.adScenePreset.key,
                promoSlidePositionKey = slot.slidePosition.key,
                promoCharacterPresetKey = charPreset.key,
                promoTrustBadgesCsv = trustCsv,
                promoFeaturesText = featuresPipe,
                promoWebsite = websiteStr,
                promoWhatsapp = whatsappStr,
                promoShowHighlightFx = true,
                promoShowCountdown = isOfferSlide || slot == FbAdSceneSlot.HOOK,
                promoShowPaymentLogos = isOfferSlide || slot == FbAdSceneSlot.TRUST,
                promoLogoPositionKey = OverlayAnchorPosition.TOP_LEFT.key,
                promoUseCustomImage = plan.imageIndex >= 0,
                promoImageIndex = plan.imageIndex,
                onlinePromoCategoryKey = draft.category.key,
                motionText = if (isOfferSlide && pricing.isValid) {
                    "${pricing.regularDisplay} → ${pricing.offerDisplay} • ${pricing.discountBadge}"
                } else {
                    "${slot.label.uppercase()} • ${slot.roleLabel}"
                },
                directionHint = "Scene: ${slot.label} | Role: ${slot.roleLabel} | Camera: ${slot.cameraMode.labelBn}",
                bgmMoodKey = slot.bgmMood.key
            )
        }
    }

    private fun distributeDurations(
        texts: List<String>,
        audioDurationMs: Long,
        defaultSlideSeconds: Int
    ): List<Long> {
        if (texts.isEmpty()) return emptyList()
        val defaultEach = (defaultSlideSeconds * 1000L).coerceAtLeast(2000L)
        if (audioDurationMs <= 1000L) {
            return List(texts.size) { defaultEach }
        }
        val minSlice = 1500L
        val weights = texts.map { it.length.coerceAtLeast(12).toDouble() }
        val totalWeight = weights.sum().coerceAtLeast(1.0)
        var assigned = 0L
        return weights.mapIndexed { idx, w ->
            if (idx == weights.lastIndex) {
                (audioDurationMs - assigned).coerceAtLeast(minSlice)
            } else {
                val slice = ((w / totalWeight) * audioDurationMs).toLong().coerceAtLeast(minSlice)
                assigned += slice
                slice
            }
        }
    }

    private fun resolvePromoProductType(category: OnlinePromoCategory): PromoProductType = when (category) {
        OnlinePromoCategory.COSMETICS_BEAUTY -> PromoProductType.SKINCARE_COSMETIC
        OnlinePromoCategory.CLOTHING_FASHION -> PromoProductType.FASHION_APPAREL
        OnlinePromoCategory.GADGETS_ELECTRONICS -> PromoProductType.TECH_GADGET
        OnlinePromoCategory.ORGANIC_FOOD, OnlinePromoCategory.RESTAURANT_FASTFOOD -> PromoProductType.FOOD_GROCERY
        OnlinePromoCategory.HERBAL_HEALTH -> PromoProductType.HEALTH_CARE
        else -> PromoProductType.PREMIUM_BOX
    }

    fun exportJsonManifest(
        draft: FbAdStudioDraft,
        pricing: FbAdPricingResult,
        adCopy: FbAdCopy,
        slides: List<MotionSlide>,
        audioFileName: String? = null,
        audioDurationMs: Long = 0L
    ): String {
        val root = JSONObject().apply {
            put("mode", "offline_no_api")
            put("generator", "MotionVideoPro Offline Facebook Ad Studio")
            put("productName", draft.productName.ifBlank { draft.category.labelBn })
            put("category", draft.category.key)
            put("categoryLabelBn", draft.category.labelBn)
            put("aspectRatio", when (draft.aspectRatio) {
                AspectRatioMode.PORTRAIT_9_16 -> "9:16"
                AspectRatioMode.INSTAGRAM_4_5 -> "4:5"
                AspectRatioMode.FACEBOOK_1_1 -> "1:1"
                AspectRatioMode.LANDSCAPE_16_9 -> "16:9"
            })
            put("dimensionsPx", "${draft.aspectRatio.widthPx}x${draft.aspectRatio.heightPx}")
            put("pricing", JSONObject().apply {
                put("currency", "BDT")
                put("regularPrice", pricing.regularPrice ?: 0)
                put("offerPrice", pricing.offerPrice ?: 0)
                put("discountPercent", pricing.discountPercent)
                put("discountBadge", pricing.discountBadge)
                put("savingsAmount", pricing.savingsAmount)
                put("isValid", pricing.isValid)
            })
            put("audio", JSONObject().apply {
                put("fileName", audioFileName ?: "")
                put("durationMs", audioDurationMs)
                put("syncMode", if (audioDurationMs > 0L) "audio_duration" else "default_per_slide")
                put("defaultSlideSeconds", draft.defaultSlideSeconds)
            })
            put("images", JSONArray().apply {
                draft.mappedImages.forEach { item ->
                    put(JSONObject().apply {
                        put("order", item.orderIndex + 1)
                        put("id", item.id)
                        put("sceneSlot", item.sceneSlot.key)
                        put("sceneLabel", item.sceneSlot.label)
                        put("role", item.sceneSlot.roleLabel)
                    })
                }
            })
            put("facebookAdCopy", JSONObject().apply {
                put("primaryText", adCopy.primaryText)
                put("headline", adCopy.headline)
                put("description", adCopy.description)
                put("cta", adCopy.ctaLabel)
            })
            put("slides", JSONArray().apply {
                slides.forEach { s ->
                    put(JSONObject().apply {
                        put("index", s.index + 1)
                        put("startMs", s.startMs)
                        put("endMs", s.endMs)
                        put("durationMs", s.durationMs)
                        put("text", s.text)
                        put("role", s.speakerLabel)
                        put("characterRoleId", s.characterRoleId)
                        put("scenePreset", s.promoScenePresetKey)
                        put("slidePosition", s.promoSlidePositionKey)
                        put("cameraMode", s.cinemaModeKey)
                        put("transition", s.transitionStyle.name)
                        put("textReveal", s.textReveal.name)
                        put("animation3D", s.animation3D.name)
                        put("motionText", s.motionText)
                        put("imageIndex", s.promoImageIndex)
                        put("regularPrice", s.promoOldPrice)
                        put("offerPrice", s.promoNewPrice)
                        put("discountLabel", s.promoDiscountLabel)
                        put("ctaLabel", s.ctaLabel)
                    })
                }
            })
        }
        return root.toString(2)
    }
}
