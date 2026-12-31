package com.example.graphics

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.StyleSpan
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.Animation3DStyle
import com.example.data.AnimalsCatalog
import com.example.data.CardBoxStyle
import com.example.data.BangladeshGeoData
import com.example.data.BengaliKeywordMatcher
import com.example.data.PropsCatalog
import com.example.data.RoleplayCatalog
import com.example.data.CameraFraming
import com.example.data.CardEntranceStyle
import com.example.data.CastMode
import com.example.data.CharacterActionDetector
import com.example.data.CharacterPose
import com.example.data.CharacterScene
import com.example.data.EmojiIconDatabase
import com.example.data.FactCheckEngine
import com.example.data.InteractionMode
import com.example.data.MotionSlide
import com.example.data.PipeScriptParser
import com.example.data.ProductCatalog
import com.example.data.ProductPromoDetector
import com.example.data.ScenePositioning
import com.example.data.SlideFontStyle
import com.example.data.SlideLayoutType
import com.example.data.TextRevealStyle
import com.example.data.TransitionStyle
import com.example.data.VerdictType
import com.example.data.toBengaliDigits
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import com.example.graphics.brta.BrtaUnifiedAssetCatalog
import com.example.graphics.brta.portal.BrtaPortalScreens
import com.example.graphics.brta.exams.BrtaExamScenes
import com.example.graphics.brta.signs_mandatory.MandatorySignsRenderer
import com.example.graphics.brta.signs_warning.WarningSignsRenderer
import com.example.graphics.brta.signs_info_laws.InfoAndLawsRenderer
import com.example.graphics.politics.PoliticsUnifiedAssetCatalog
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import com.example.graphics.politics.politics_corrupt_chars.CorruptCharactersRenderer
import com.example.graphics.politics.leader_ethics.LeaderEthicsRenderer
import com.example.graphics.cashflow.CashflowAssetCatalog
import com.example.graphics.cashflow.CashflowAssetsRenderer
import com.example.graphics.politics.public_rally.PublicRallyRenderer
import com.example.graphics.politics.public_interaction.PublicInteractionRenderer
import com.example.graphics.politics.social_development.SocialDevelopmentRenderer
import com.example.graphics.politics.july_revolution.JulyRevolutionRenderer
import com.example.graphics.politics.political_clashes.PoliticalClashesRenderer
import com.example.graphics.politics.legal_cases.LegalCasesRenderer
import com.example.graphics.politics.political_reality_split.PoliticalRealitySplitRenderer
import com.example.graphics.cyber_mfs.CyberMfsUnifiedAssetCatalog
import com.example.graphics.cyber_mfs.bd_mfs_logos.BdMfsLogosRenderer
import com.example.graphics.cyber_mfs.banking_hacking_shutdown.BankingHackingShutdownRenderer
import com.example.graphics.cyber_mfs.phone_call_acting.PhoneCallActingRenderer
import com.example.graphics.cyber_mfs.mobile_expressions.MobileExpressionsRenderer
import com.example.graphics.career2027.Career2027UnifiedAssetCatalog
import com.example.graphics.career2027.skills_career.SkillsCareer2027Renderer
import com.example.graphics.career2027.tools_marketplaces.ToolsMarketplacesRenderer
import com.example.graphics.career2027.success_stories.SuccessStoriesRenderer
import com.example.graphics.career2027.failure_laziness.FailureLazinessRenderer
import com.example.graphics.career2027.problems_solutions.ProblemsSolutionsRenderer
import com.example.graphics.scenes.AutoSceneBackdropRenderer
import com.example.graphics.scenes.WorldSceneCatalog
import com.example.graphics.scenes.WorldSceneId
import com.example.graphics.vehicles.AnimatedVehicleTrafficLayer

/**
 * 100% WATERMARK-FREE Canvas Engine powering BOTH live Compose preview & offline MP4 export.
 * Features:
 * - Intact Bengali HarfBuzz conjunct shaping inside StaticLayout + clipRect Pen-Writing reveal
 * - 4 Infographic slide layouts: Character Speech, Numbered Step Cards, Checklist/ID, 3D Spotlight
 * - Live contextual motion physics (3D coin spin + sparkles, glide forward, pulse throb, ring shake)
 * - Floating 3D Taka (৳) coins & confetti particle drift
 */
class SlideCanvasRenderer(context: Context) {

    private val hindSiliguri: Typeface? = cachedFont(context, R.font.hind_siliguri)
    private val notoSansBn: Typeface? = cachedFont(context, R.font.noto_sans_bengali)
    private val tiroBangla: Typeface? = cachedFont(context, R.font.tiro_bangla)
    private val notoSerifBn: Typeface? = cachedFont(context, R.font.noto_serif_bengali)
    private val merriweather: Typeface? = cachedFont(context, R.font.merriweather)

    private companion object {
        private val fontCache = java.util.concurrent.ConcurrentHashMap<Int, Typeface>()

        fun cachedFont(context: Context, resId: Int): Typeface? {
            fontCache[resId]?.let { return it }
            return runCatching { ResourcesCompat.getFont(context.applicationContext, resId) }
                .getOrNull()
                ?.also { fontCache[resId] = it }
        }
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val headlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val emojiPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val rect = RectF()
    private val path = Path()
    private val appContext = context.applicationContext
    private val creatorDeskHost = CreatorDeskHostRenderer(context)
    private val phpCanvasRenderer by lazy { com.example.phpstudio.PhpCanvasRenderer(hindSiliguri) }

    private data class CachedTextLayout(
        val layout: StaticLayout,
        val paint: TextPaint
    )

    private val layoutCache = object : LinkedHashMap<String, CachedTextLayout>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CachedTextLayout>?): Boolean {
            return size > 48
        }
    }

    private fun typefaceFor(style: SlideFontStyle): Typeface = when (style) {
        SlideFontStyle.HIND_SILIGURI -> hindSiliguri ?: notoSansBn ?: Typeface.SANS_SERIF
        SlideFontStyle.NOTO_SANS_BENGALI -> notoSansBn ?: hindSiliguri ?: Typeface.SANS_SERIF
        SlideFontStyle.TIRO_BANGLA -> tiroBangla ?: notoSerifBn ?: Typeface.SERIF
        SlideFontStyle.NOTO_SERIF_BENGALI -> notoSerifBn ?: tiroBangla ?: Typeface.SERIF
        SlideFontStyle.MERRIWEATHER -> merriweather ?: Typeface.SERIF
    }

    fun renderFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        slide: MotionSlide,
        totalSlides: Int,
        slideProgress: Float,
        globalTimeSec: Float,
        beatLevel: Float,
        showCharacters: Boolean = true,
        showDualSocialCta: Boolean = true,
        showDesignGraphics: Boolean = true,
        showCreatorDeskHost: Boolean = true,
        showLiveBdMap: Boolean = true,
        brandName: String = "",
        brandPhone: String = "",
        showStudioWallLogo: Boolean = false,
        showCashflowCornerLogo: Boolean = false,
        studioBgVersion: Int = StudioBackgroundManager.currentVersion(),
        isPreview: Boolean = false,
        previousSlide: MotionSlide? = null,
        promoteApp: Boolean = false,
        phpStudioMode: Boolean = false,
        phpStudioTheme: com.example.phpstudio.PhpStudioTheme = com.example.phpstudio.PhpStudioTheme.GOLD_DARK,
        isEmptyState: Boolean = false
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val isPortrait = h > w * 1.05f
        val clampedProgress = slideProgress.coerceIn(0f, 1f)
        val tf = typefaceFor(slide.fontStyle)

        if (phpStudioMode) {
            val overallProgress = if (totalSlides > 0) {
                ((slide.index.coerceAtLeast(0) + clampedProgress) / totalSlides.toFloat()).coerceIn(0f, 1f)
            } else clampedProgress
            val isFinal = !isEmptyState && totalSlides > 0 && slide.index >= totalSlides - 1
            phpCanvasRenderer.renderFrame(
                canvas = canvas,
                width = width,
                height = height,
                slide = slide,
                slideProgress = clampedProgress,
                globalTimeSec = globalTimeSec,
                beatLevel = beatLevel,
                theme = phpStudioTheme,
                brandName = brandName,
                showCashflowCornerLogo = false,
                cornerLogoBitmap = null,
                isFinalSlide = isFinal,
                slideIndex = slide.index.coerceAtLeast(0),
                totalSlides = totalSlides.coerceAtLeast(1),
                overallProgress = overallProgress,
                context = appContext,
                isEmptyState = isEmptyState,
                showCharacters = showCharacters
            )
            CashflowCornerLogoOverlay.draw(canvas, appContext, w, h, globalTimeSec)
            return
        }

        // Ensure offline custom transparent PNG character cutouts are ready for both preview & MP4
        com.example.data.CustomCharacterManager.ensureInitialized(appContext)

        val isFinalSlide = totalSlides > 0 && slide.index >= totalSlides - 1
        // Apply strict promote_app gating for app branding, while ALWAYS allowing uploaded screenshots
        // and the dedicated end-of-video YouTube Subscribe + Bell + Facebook Follow outro buttons.
        val effectiveCornerLogo = false
        val effectiveWallLogo = false
        val effectiveBrandName = if (promoteApp) brandName else ""
        val effectiveBrandPhone = if (promoteApp) brandPhone else ""
        val effectiveDualSocialCta = promoteApp && showDualSocialCta && !isFinalSlide

        // Always initialize screenshot cache so uploaded screenshots display reliably even without promoteApp toggle
        com.example.data.AppScreenshotManager.ensureInitialized(appContext)
        val hasAssignedScreenshot = slide.promoImages.isNotEmpty() &&
            com.example.data.AppScreenshotManager.hasAnyId(slide.promoImages, appContext)
        if (hasAssignedScreenshot || (promoteApp && slide.isAppPromo)) {
            AppPromoSlideRenderer.renderAppPromoFrame(
                canvas = canvas,
                context = appContext,
                width = width,
                height = height,
                slide = slide,
                progress = clampedProgress,
                t = globalTimeSec,
                tf = tf,
                brandName = effectiveBrandName
            )
            drawSpotlightAndOutroOverlays(
                canvas = canvas, w = w, h = h, isPortrait = isPortrait, slide = slide,
                tf = hindSiliguri ?: tf, progress = clampedProgress, t = globalTimeSec,
                beat = beatLevel, isFinalSlide = isFinalSlide, showOutroBanner = isFinalSlide,
                allowSpotlightCard = false
            )
            CashflowCornerLogoOverlay.draw(canvas, appContext, w, h, globalTimeSec)
            return
        }

        // 7 Complete Home Interior/Exterior Rooms + 7 Action Tags — preview == MP4 parity
        if (com.example.data.HomeScenesCatalog.isHomeSceneStyle(slide.motionStyle)) {
            HomeScenesRenderer.renderFrame(
                canvas = canvas,
                width = width,
                height = height,
                slide = slide,
                progress = clampedProgress,
                t = globalTimeSec,
                tf = tf,
                beat = beatLevel,
                showCharacters = showCharacters
            )
            drawSpotlightAndOutroOverlays(
                canvas = canvas, w = w, h = h, isPortrait = isPortrait, slide = slide,
                tf = hindSiliguri ?: tf, progress = clampedProgress, t = globalTimeSec,
                beat = beatLevel, isFinalSlide = isFinalSlide, showOutroBanner = isFinalSlide,
                allowSpotlightCard = true
            )
            CashflowCornerLogoOverlay.draw(canvas, appContext, w, h, globalTimeSec)
            return
        }

        // 25 Bangladeshi Shop & Street Vendor Cart Scenes (strict script-based) — preview == MP4 parity
        if (com.example.data.ShopScenesCatalog.isShopSceneStyle(slide.motionStyle)) {
            ShopScenesRenderer.renderFrame(
                canvas = canvas,
                width = width,
                height = height,
                slide = slide,
                progress = clampedProgress,
                t = globalTimeSec,
                tf = tf,
                beat = beatLevel,
                showCharacters = showCharacters
            )
            drawSpotlightAndOutroOverlays(
                canvas = canvas, w = w, h = h, isPortrait = isPortrait, slide = slide,
                tf = hindSiliguri ?: tf, progress = clampedProgress, t = globalTimeSec,
                beat = beatLevel, isFinalSlide = isFinalSlide, showOutroBanner = isFinalSlide,
                allowSpotlightCard = true
            )
            CashflowCornerLogoOverlay.draw(canvas, appContext, w, h, globalTimeSec)
            return
        }

        // 37 Multi-Cast Action/Roleplay Scenes (1, 2, 3+, crowd) — preview == MP4 parity
        if (com.example.data.ActionSceneCatalog.isActionSceneStyle(slide.motionStyle)) {
            ActionSceneRenderer.renderFrame(
                canvas = canvas,
                width = width,
                height = height,
                slide = slide,
                progress = clampedProgress,
                t = globalTimeSec,
                tf = tf,
                beat = beatLevel,
                showCharacters = showCharacters
            )
            drawSpotlightAndOutroOverlays(
                canvas = canvas, w = w, h = h, isPortrait = isPortrait, slide = slide,
                tf = hindSiliguri ?: tf, progress = clampedProgress, t = globalTimeSec,
                beat = beatLevel, isFinalSlide = isFinalSlide, showOutroBanner = isFinalSlide,
                allowSpotlightCard = true
            )
            CashflowCornerLogoOverlay.draw(canvas, appContext, w, h, globalTimeSec)
            return
        }

        // 6 Aurora Premium 2027 Seamless Looping Video Backdrops
        if (AuroraVideoBackdropRenderer.isAuroraBackdrop(slide.motionStyle)) {
            AuroraVideoBackdropRenderer.renderFrame(
                canvas = canvas,
                width = width,
                height = height,
                slide = slide,
                progress = clampedProgress,
                t = globalTimeSec,
                titleTf = cachedFont(appContext, R.font.anek_bangla) ?: tf,
                bodyTf = hindSiliguri ?: tf
            )
            drawSpotlightAndOutroOverlays(
                canvas = canvas, w = w, h = h, isPortrait = isPortrait, slide = slide,
                tf = hindSiliguri ?: tf, progress = clampedProgress, t = globalTimeSec,
                beat = beatLevel, isFinalSlide = isFinalSlide, showOutroBanner = isFinalSlide,
                allowSpotlightCard = true
            )
            CashflowCornerLogoOverlay.draw(canvas, appContext, w, h, globalTimeSec)
            return
        }

        // 4 New Motion Styles (village_toon, redblack_cine, light_tutorial, darkgreen_pro)
        if (com.example.graphics.styles.NewStyleKit.isNewStyle(slide.motionStyle)) {
            com.example.graphics.styles.NewStyleKit.renderNewStyleFrame(
                canvas = canvas,
                context = appContext,
                width = width,
                height = height,
                slide = slide,
                totalSlides = totalSlides,
                progress = clampedProgress,
                t = globalTimeSec,
                tf = tf,
                beat = beatLevel,
                showCharacters = showCharacters,
                promoteApp = promoteApp
            )
            drawSpotlightAndOutroOverlays(
                canvas = canvas, w = w, h = h, isPortrait = isPortrait, slide = slide,
                tf = hindSiliguri ?: tf, progress = clampedProgress, t = globalTimeSec,
                beat = beatLevel, isFinalSlide = isFinalSlide, showOutroBanner = isFinalSlide,
                allowSpotlightCard = true
            )
            CashflowCornerLogoOverlay.draw(canvas, appContext, w, h, globalTimeSec)
            return
        }

        // Unified 10-template Motion Graphics Engine (shared identically between preview & MP4)
        if (MotionTemplateRenderer.isTemplateStyle(slide.motionStyle)) {
            MotionTemplateRenderer.renderTemplateFrame(
                canvas = canvas,
                context = appContext,
                width = width,
                height = height,
                slide = slide,
                progress = clampedProgress,
                t = globalTimeSec,
                tf = tf,
                beat = beatLevel,
                showCharacters = showCharacters,
                promoteApp = promoteApp
            )
            drawSpotlightAndOutroOverlays(
                canvas = canvas, w = w, h = h, isPortrait = isPortrait, slide = slide,
                tf = hindSiliguri ?: tf, progress = clampedProgress, t = globalTimeSec,
                beat = beatLevel, isFinalSlide = isFinalSlide, showOutroBanner = isFinalSlide,
                allowSpotlightCard = true
            )
            CashflowCornerLogoOverlay.draw(canvas, appContext, w, h, globalTimeSec)
            return
        }

        if (slide.prismaSceneKey.isNotBlank() ||
            slide.theme == com.example.data.NewspaperTheme.NEBULA_PRISMA_2027 ||
            slide.backdrop == com.example.data.SceneBackdrop.NEBULA_PRISMA_2027_STAGE
        ) {
            NebulaPrisma2027DeckRenderer.renderPrismaFrame(
                canvas = canvas,
                width = width,
                height = height,
                slide = slide,
                totalSlides = totalSlides,
                slideProgress = clampedProgress,
                globalTimeSec = globalTimeSec,
                tf = tf,
                brandName = effectiveBrandName,
                showCharacters = showCharacters,
                showCashflowCornerLogo = effectiveCornerLogo,
                promoteApp = promoteApp
            )
            drawSpotlightAndOutroOverlays(
                canvas = canvas, w = w, h = h, isPortrait = isPortrait, slide = slide,
                tf = hindSiliguri ?: tf, progress = clampedProgress, t = globalTimeSec,
                beat = beatLevel, isFinalSlide = isFinalSlide, showOutroBanner = isFinalSlide,
                allowSpotlightCard = true
            )
            CashflowCornerLogoOverlay.draw(canvas, appContext, w, h, globalTimeSec)
            return
        }

        if (slide.auroraSceneKey.isNotBlank() ||
            slide.theme == com.example.data.NewspaperTheme.AURORA_2027 ||
            slide.backdrop == com.example.data.SceneBackdrop.AURORA_2027_STAGE
        ) {
            Aurora2027MotionDeckRenderer.renderAuroraFrame(
                canvas = canvas,
                width = width,
                height = height,
                slide = slide,
                totalSlides = totalSlides,
                slideProgress = clampedProgress,
                globalTimeSec = globalTimeSec,
                tf = tf,
                brandName = effectiveBrandName,
                showCharacters = showCharacters,
                showCashflowCornerLogo = effectiveCornerLogo
            )
            drawSpotlightAndOutroOverlays(
                canvas = canvas, w = w, h = h, isPortrait = isPortrait, slide = slide,
                tf = hindSiliguri ?: tf, progress = clampedProgress, t = globalTimeSec,
                beat = beatLevel, isFinalSlide = isFinalSlide, showOutroBanner = isFinalSlide,
                allowSpotlightCard = true
            )
            CashflowCornerLogoOverlay.draw(canvas, appContext, w, h, globalTimeSec)
            return
        }

        if (slide.obsidianSceneKey.isNotBlank() ||
            slide.theme == com.example.data.NewspaperTheme.OBSIDIAN_GOLD ||
            slide.backdrop == com.example.data.SceneBackdrop.OBSIDIAN_GOLD_STAGE
        ) {
            ObsidianMotionDeckRenderer.renderObsidianFrame(
                canvas = canvas,
                width = width,
                height = height,
                slide = slide,
                totalSlides = totalSlides,
                slideProgress = clampedProgress,
                globalTimeSec = globalTimeSec,
                tf = tf,
                brandName = effectiveBrandName,
                showCashflowCornerLogo = effectiveCornerLogo
            )
            drawSpotlightAndOutroOverlays(
                canvas = canvas, w = w, h = h, isPortrait = isPortrait, slide = slide,
                tf = hindSiliguri ?: tf, progress = clampedProgress, t = globalTimeSec,
                beat = beatLevel, isFinalSlide = isFinalSlide, showOutroBanner = isFinalSlide,
                allowSpotlightCard = true
            )
            CashflowCornerLogoOverlay.draw(canvas, appContext, w, h, globalTimeSec)
            return
        }

        // LAYER 1: Smart Auto Scene Backdrop (94 Bengali/English places with Ken Burns + cross-fade)
        // Falls back cleanly to Tech Creator Studio (or user's custom uploaded wallpaper)
        val hasCustomBg = if (isPreview) {
            StudioBackgroundManager.getCachedCustomBackground() != null
        } else {
            StudioBackgroundManager.hasCustomBackground(appContext)
        }
        val sceneFromSetting = if (slide.settingDetails.isNotBlank()) WorldSceneCatalog.detectScene(slide.settingDetails) else null
        val matchedWorldScene = if (!hasCustomBg) {
            sceneFromSetting ?: WorldSceneCatalog.detectScene(slide.text)
        } else null
        val currentSceneMatchText = if (sceneFromSetting != null) {
            slide.settingDetails
        } else if (slide.settingDetails.isNotBlank()) {
            "${slide.settingDetails} ${slide.text}"
        } else {
            slide.text
        }
        val previousSceneMatchText = previousSlide?.let { prev ->
            val prevFromSetting = if (prev.settingDetails.isNotBlank()) WorldSceneCatalog.detectScene(prev.settingDetails) else null
            if (prevFromSetting != null) prev.settingDetails
            else if (prev.settingDetails.isNotBlank()) "${prev.settingDetails} ${prev.text}"
            else prev.text
        }
        val isSunburstExplainer = !hasCustomBg && (
            matchedWorldScene == WorldSceneId.BUSINESS_FORMULA_EXPLAINER ||
                (matchedWorldScene == null && PipeScriptParser.isSunburstExplainerSlide(slide.text, slide.settingDetails))
            )
        val manualWorldOverride = when (slide.backdrop) {
            com.example.data.SceneBackdrop.MODERN_OFFICE -> WorldSceneId.TECH_HUB_OFFICE
            com.example.data.SceneBackdrop.BANGLA_VILLAGE -> WorldSceneId.TIN_SHED_HOUSE
            com.example.data.SceneBackdrop.STREET_BAZAAR -> WorldSceneId.RURAL_HAAT_BAZAAR
            com.example.data.SceneBackdrop.BANGLA_RIVER -> WorldSceneId.WIDE_FLOWING_RIVER
            com.example.data.SceneBackdrop.UNION_PARISHAD -> WorldSceneId.UNION_UPAZILA_OFFICE
            com.example.data.SceneBackdrop.SCHOOL_COLLEGE -> WorldSceneId.EDUCATIONAL_CAMPUS
            com.example.data.SceneBackdrop.CITY_SKYLINE -> WorldSceneId.MODERN_SKYSCRAPERS
            com.example.data.SceneBackdrop.MOSQUE_GROUNDS -> WorldSceneId.MOSQUE_MADRASA
            com.example.data.SceneBackdrop.MARKET_SHOP -> WorldSceneId.GROCERY_STORE
            com.example.data.SceneBackdrop.HIGHWAY_BRIDGE -> WorldSceneId.MEGA_RIVER_BRIDGE
            com.example.data.SceneBackdrop.LUSH_VILLAGE -> WorldSceneId.WINDING_VILLAGE_PATH
            com.example.data.SceneBackdrop.GOLDEN_PADDY_FIELD -> WorldSceneId.LUSH_PADDY_FIELD
            com.example.data.SceneBackdrop.RIVER_SAILBOAT -> WorldSceneId.SAILBOAT_TRAWLER_RIVER
            com.example.data.SceneBackdrop.MISTY_HILLS_WATERFALL -> WorldSceneId.MOUNTAIN_WATERFALL
            com.example.data.SceneBackdrop.SUNSET_HORIZON -> WorldSceneId.SUNSET_BEACH
            com.example.data.SceneBackdrop.MONSOON_RAIN -> WorldSceneId.DARK_RAINY_ALLEY
            com.example.data.SceneBackdrop.STARRY_NIGHT_FIREFLIES -> WorldSceneId.MOONLIT_VILLAGE_NIGHT
            com.example.data.SceneBackdrop.SEA_BEACH -> WorldSceneId.SEA_BEACH_WAVES
            com.example.data.SceneBackdrop.FLOWER_GARDEN -> WorldSceneId.VEGETABLE_FARM
            com.example.data.SceneBackdrop.HOSPITAL_WARD -> WorldSceneId.HOSPITAL_CLINIC
            com.example.data.SceneBackdrop.COURTROOM -> WorldSceneId.POLICE_COURT
            com.example.data.SceneBackdrop.POLICE_STATION -> WorldSceneId.POLICE_COURT
            com.example.data.SceneBackdrop.BANK_MFS_SHOP -> WorldSceneId.BANK_BUILDING
            com.example.data.SceneBackdrop.FACTORY_GARMENTS -> WorldSceneId.CROWDED_SHOWROOM_FACTORY
            com.example.data.SceneBackdrop.STADIUM -> WorldSceneId.SPORTS_STADIUM_NIGHT
            com.example.data.SceneBackdrop.RAILWAY_STATION -> WorldSceneId.RAILWAY_STATION_PLATFORM
            com.example.data.SceneBackdrop.AIRPORT -> WorldSceneId.INTERNATIONAL_AIRPORT
            com.example.data.SceneBackdrop.LAUNCH_TERMINAL -> WorldSceneId.LAUNCH_TERMINAL
            com.example.data.SceneBackdrop.ROYAL_PALACE -> WorldSceneId.LALBAGH_AHSAN_MANZIL
            com.example.data.SceneBackdrop.TEA_STALL -> WorldSceneId.BANYAN_TEA_STALL
            com.example.data.SceneBackdrop.MADRASA_CLASS -> WorldSceneId.MOSQUE_MADRASA
            com.example.data.SceneBackdrop.SHOPPING_MALL -> WorldSceneId.MODERN_SHOPPING_MALL
            com.example.data.SceneBackdrop.FISH_VEG_MARKET -> WorldSceneId.VEGETABLE_FISH_MARKET
            com.example.data.SceneBackdrop.POND_GHAT -> WorldSceneId.POND_GHAT
            com.example.data.SceneBackdrop.SLUM_AREA -> WorldSceneId.SLUM_AREA
            com.example.data.SceneBackdrop.ROOFTOP_TERRACE -> WorldSceneId.ROOFTOP_TERRACE
            com.example.data.SceneBackdrop.INSIDE_BUS_TRAIN -> WorldSceneId.INSIDE_BUS_TRAIN
            com.example.data.SceneBackdrop.JAIL_PRISON -> WorldSceneId.JAIL_PRISON
            com.example.data.SceneBackdrop.TV_NEWS_STUDIO -> WorldSceneId.TV_NEWS_STUDIO
            com.example.data.SceneBackdrop.TEMPLE_CHURCH -> WorldSceneId.TEMPLE_CHURCH
            com.example.data.SceneBackdrop.VILLAGE_FAIR_MELA -> WorldSceneId.VILLAGE_FAIR_MELA
            com.example.data.SceneBackdrop.WEDDING_HALL -> WorldSceneId.WEDDING_COMMUNITY_HALL
            com.example.data.SceneBackdrop.ELECTION_POLLING_CENTER -> WorldSceneId.POLLING_CENTER_SCENE
            com.example.data.SceneBackdrop.DATA_ANALYTICS_ROOM -> WorldSceneId.DATA_ANALYTICS_ROOM
            com.example.data.SceneBackdrop.FINANCE_STOCK_EXCHANGE -> WorldSceneId.FINANCE_STOCK_EXCHANGE
            com.example.data.SceneBackdrop.MODERN_LIBRARY -> WorldSceneId.MODERN_LIBRARY
            com.example.data.SceneBackdrop.SCIENCE_LAB -> WorldSceneId.SCIENCE_LAB
            com.example.data.SceneBackdrop.PODCAST_STUDIO -> WorldSceneId.PODCAST_RECORDING_STUDIO
            com.example.data.SceneBackdrop.ECOMMERCE_HUB -> WorldSceneId.ECOMMERCE_DELIVERY_HUB
            com.example.data.SceneBackdrop.STADIUM_NIGHT -> WorldSceneId.SPORTS_STADIUM_NIGHT
            com.example.data.SceneBackdrop.SOLAR_ENERGY -> WorldSceneId.SOLAR_GREEN_ENERGY
            com.example.data.SceneBackdrop.CASHFLOW_EMERALD_STUDIO -> WorldSceneId.CASHFLOW_EMERALD_STUDIO
            com.example.data.SceneBackdrop.STARTUP_PITCH_STAGE -> WorldSceneId.STARTUP_PITCH_STAGE
            com.example.data.SceneBackdrop.AI_AUTOMATION_LAB -> WorldSceneId.AI_AUTOMATION_LAB
            com.example.data.SceneBackdrop.SEO_WAR_ROOM -> WorldSceneId.SEO_WAR_ROOM
            com.example.data.SceneBackdrop.MARKETING_AD_AGENCY -> WorldSceneId.MARKETING_AD_AGENCY
            com.example.data.SceneBackdrop.DROPSHIPPING_HUB -> WorldSceneId.DROPSHIPPING_HUB
            com.example.data.SceneBackdrop.FREELANCING_HOME_STUDIO -> WorldSceneId.FREELANCING_HOME_STUDIO
            com.example.data.SceneBackdrop.YOUTUBE_CREATOR_DESK -> WorldSceneId.YOUTUBE_CREATOR_DESK
            com.example.data.SceneBackdrop.POD_PRINT_WORKSHOP -> WorldSceneId.POD_PRINT_WORKSHOP
            com.example.data.SceneBackdrop.MICRO_BUSINESS_CART -> WorldSceneId.MICRO_BUSINESS_CART
            com.example.data.SceneBackdrop.PROFIT_LOSS_ACCOUNTING -> WorldSceneId.PROFIT_LOSS_ACCOUNTING
            com.example.data.SceneBackdrop.SAAS_REMOTE_TEAM -> WorldSceneId.SAAS_REMOTE_TEAM
            else -> null
        }
        val effectiveLighting = if (slide.lighting != com.example.data.SceneLighting.AUTO) {
            slide.lighting
        } else {
            WorldSceneCatalog.detectLighting(currentSceneMatchText)
        }
        // Apply Film-Grade Cinema Camera Zoom & Pan across world backdrop + vehicles + chickens
        CinematicCameraEngine.applyCameraTransform(canvas, w, h, slide, clampedProgress, globalTimeSec)
        val drewMatchedScene = if (!hasCustomBg) {
            if (isSunburstExplainer) {
                SceneActingEffectsRenderer.drawSunburstExplainerBackdrop(canvas, w, h, slide, globalTimeSec, beatLevel, tf)
                AutoSceneBackdropRenderer.drawLightingOverlay(canvas, w, h, effectiveLighting, globalTimeSec)
                true
            } else {
                AutoSceneBackdropRenderer.drawMatchedSceneIfPresent(
                    canvas = canvas,
                    w = w,
                    h = h,
                    currentSlideText = currentSceneMatchText,
                    previousSlideText = previousSceneMatchText,
                    slideIndex = slide.index,
                    slideProgress = clampedProgress,
                    globalTimeSec = globalTimeSec,
                    bengaliTypeface = tf,
                    isPreview = isPreview,
                    lighting = slide.lighting,
                    overrideScene = manualWorldOverride
                )
            }
        } else {
            false
        }
        if (!drewMatchedScene) {
            TechStudioBackdropRenderer.drawStudioBackdrop(
                canvas = canvas,
                w = w,
                h = h,
                t = globalTimeSec,
                beat = beatLevel,
                bengaliTypeface = tf,
                context = appContext,
                customBgVersion = studioBgVersion,
                brandName = effectiveBrandName,
                brandPhone = effectiveBrandPhone,
                showWallLogo = effectiveWallLogo,
                isPreview = isPreview
            )
            if (!hasCustomBg) {
                AutoSceneBackdropRenderer.drawFallbackMoodTint(canvas, w, h, currentSceneMatchText)
                AutoSceneBackdropRenderer.drawLightingOverlay(canvas, w, h, effectiveLighting, globalTimeSec)
            }
        }

        // LAYER 1.5: Animated Vehicles & Transport Traffic + Rural Yard Chickens
        val explicitTrafficVehicle = com.example.graphics.vehicles.VehicleTrafficCatalog.detectVehicle(slide.settingDetails)
        val allowTrafficOverlay = when {
            explicitTrafficVehicle != null -> true
            slide.movingProp != com.example.data.MovingPropType.NONE && (matchedWorldScene == null || matchedWorldScene.category !in setOf(
                com.example.graphics.scenes.SceneCategory.VILLAGE_RURAL,
                com.example.graphics.scenes.SceneCategory.HOMES_INSTITUTIONS,
                com.example.graphics.scenes.SceneCategory.SHOPS_MARKETS
            )) -> true
            matchedWorldScene?.category in setOf(
                com.example.graphics.scenes.SceneCategory.ROADS_BRIDGES,
                com.example.graphics.scenes.SceneCategory.TERMINALS_PORTS,
                com.example.graphics.scenes.SceneCategory.RIVERS_SEA_HAOR
            ) -> true
            else -> false
        }
        if (allowTrafficOverlay) {
            AnimatedVehicleTrafficLayer.drawMovingVehicleIfPresent(
                canvas = canvas,
                w = w,
                h = h,
                slideText = if (com.example.graphics.vehicles.VehicleTrafficCatalog.detectVehicle(slide.settingDetails) != null) slide.settingDetails else currentSceneMatchText,
                slideIndex = slide.index,
                slideProgress = clampedProgress,
                globalTimeSec = globalTimeSec,
                bengaliTypeface = tf
            )
        }
        if (!isSunburstExplainer) {
            SceneActingEffectsRenderer.drawRuralChickensOverlay(
                canvas = canvas,
                w = w,
                h = h,
                sceneText = slide.text,
                settingDetails = slide.settingDetails,
                t = globalTimeSec
            )
        }
        canvas.restore() // End cinema camera transform for world backdrop layer

        // Apply Energetic Twist Scene Transition on entry
        canvas.save()
        applyTwistTransition(canvas, w, h, slide.transitionStyle, clampedProgress)

        // Top floating promo buttons ('ঘরে বসে' & blue Facebook button) stay removed.
        // Reserve clean bottom zone for the Dual Social CTA buttons (YouTube Subscribe | Facebook Follow).
        val padX = w * 0.042f
        val stageTop = if (isPortrait) h * 0.165f else h * 0.20f
        val ctaBarH = if (isPortrait) h * 0.056f else h * 0.088f
        val ctaBottomMargin = if (isPortrait) h * 0.028f else h * 0.036f
        val ctaCenterY = h - ctaBottomMargin - ctaBarH * 0.5f
        val seqPromptH = if (effectiveDualSocialCta) (if (isPortrait) h * 0.036f else h * 0.058f).coerceIn(22f, 40f) else 0f
        val seqPromptCenterY = ctaCenterY - ctaBarH * 0.5f - seqPromptH * 0.5f - 8f
        val stageBottom = if (effectiveDualSocialCta) {
            seqPromptCenterY - seqPromptH * 0.5f - (if (isPortrait) 10f else 8f)
        } else {
            if (isPortrait) h * 0.935f else h * 0.915f
        }
        val stageRight = w - padX
        // Anchor the creator desk flush to the very bottom-left corner (right down to the dual CTA bar
        // or the bottom edge of the frame when CTA is turned off).
        val hostBottomY = if (effectiveDualSocialCta) ctaCenterY - ctaBarH * 0.5f - 2f else h
        val hostBounds = if (showCreatorDeskHost && promoteApp) {
            creatorDeskHost.getHostBounds(w, h, hostBottomY, isPortrait)
        } else {
            null
        }
        // On Landscape (16:9), reserve the entire left column for the Tech-Creator Host Desk so all
        // scripts, scenes, vehicles, docs, portals & icons stay 100% crisp on the right side.
        val stageLeft = if (!isPortrait && hostBounds != null) {
            (hostBounds.right + w * 0.012f).coerceAtMost(w * 0.36f)
        } else {
            padX
        }
        val portraitBottomLeft = if (isPortrait && hostBounds != null) {
            (hostBounds.right + w * 0.012f).coerceAtMost(w * 0.50f)
        } else {
            padX
        }
        val stageW = (stageRight - stageLeft).coerceAtLeast(200f)
        val stageH = (stageBottom - stageTop).coerceAtLeast(200f)

        val activeBrandLogoKey = slide.brandLogoKey.ifBlank {
            slide.socialPlatformKey.ifBlank { slide.paymentBrandKey }
        }

        val hasBrandOrSearch = BengaliGraphemeHelper.extractSearchIntent(slide.text, slide.searchQueryHint) != null ||
            BengaliGraphemeHelper.detectAllBrands(slide.text, maxCount = 6).isNotEmpty()
        var brandSearchBand: RectF? = null

        // Always use the clean alternating side-by-side layout (Text Slide + Animated Card Box)
        // whenever Characters OR Design Graphics are enabled.
        val useSideBySideCard = showCharacters || showDesignGraphics
        if (!useSideBySideCard) {
            val baseLeft = if (isPortrait && hostBounds != null) portraitBottomLeft else stageLeft
            val availW = (stageRight - baseLeft).coerceAtLeast(200f)
            val contentW = (availW * if (isPortrait) 0.98f else 0.88f).coerceAtLeast(200f)
            val contentLeft = baseLeft + (availW - contentW) * 0.5f
            val contentTop = if (hasBrandOrSearch) {
                val bandH = (stageH * (if (isPortrait) 0.20f else 0.24f)).coerceIn(72f, 165f)
                brandSearchBand = RectF(contentLeft, stageTop, contentLeft + contentW, stageTop + bandH)
                stageTop + bandH + 12f
            } else {
                stageTop
            }
            val contentZone = RectF(contentLeft, contentTop, contentLeft + contentW, stageBottom)
            renderTextWithOptionalBrandLogo(
                canvas = canvas,
                zone = contentZone,
                brandKey = if (hasBrandOrSearch) "" else activeBrandLogoKey,
                isPortrait = isPortrait,
                tailPointLeft = true,
                hasCharacter = false,
                slide = slide,
                progress = clampedProgress,
                t = globalTimeSec,
                beat = beatLevel
            )
        } else {
            // Detect contextual Scene / Shop / Govt / Visual Motion elements for this slide
            // (Default split card layout for non-character pure infographics/maps/docs)
            val charFirst = slide.index % 2 == 0
            val splitGap = if (isPortrait) 14f else 20f
            val splitCharRect: RectF
            val splitDialogueRect: RectF
            val activePromoForLayout = ProductPromoDetector.resolvePromoIfActive(slide)
            if (isPortrait) {
                val charH = when {
                    activePromoForLayout != null -> stageH * 0.56f
                    hostBounds != null && charFirst -> stageH * 0.51f
                    else -> stageH * 0.55f
                }
                if (charFirst) {
                    splitCharRect = RectF(stageLeft, stageTop, stageRight, stageTop + charH)
                    splitDialogueRect = RectF(portraitBottomLeft, splitCharRect.bottom + splitGap, stageRight, stageBottom)
                } else {
                    val txtH = stageH - charH - splitGap
                    splitDialogueRect = RectF(stageLeft, stageTop, stageRight, stageTop + txtH)
                    splitCharRect = RectF(portraitBottomLeft, splitDialogueRect.bottom + splitGap, stageRight, stageBottom)
                }
            } else {
                val charW = if (activePromoForLayout != null) stageW * 0.57f else stageW * 0.55f
                if (charFirst) {
                    splitCharRect = RectF(stageLeft, stageTop, stageLeft + charW, stageBottom)
                    splitDialogueRect = RectF(splitCharRect.right + splitGap, stageTop, stageRight, stageBottom)
                } else {
                    val txtW = stageW - charW - splitGap
                    splitDialogueRect = RectF(stageLeft, stageTop, stageLeft + txtW, stageBottom)
                    splitCharRect = RectF(splitDialogueRect.right + splitGap, stageTop, stageRight, stageBottom)
                }
            }

            // Detect contextual Scene / Shop / Govt / Visual Motion elements for this slide
            val fullContext = "${slide.settingDetails} ${slide.text}"
            val allowShopOverlay = matchedWorldScene == null ||
                matchedWorldScene.category == com.example.graphics.scenes.SceneCategory.SHOPS_MARKETS ||
                matchedWorldScene == WorldSceneId.BANYAN_TEA_STALL
            val allowGovtOverlay = matchedWorldScene == null ||
                matchedWorldScene.category == com.example.graphics.scenes.SceneCategory.HOMES_INSTITUTIONS
            val detectedShop = if (allowShopOverlay) {
                ShopMarketPainter.detectShopType(slide.settingDetails) ?: ShopMarketPainter.detectShopType(slide.text)
            } else null
            val detectedGovtScene = if (allowGovtOverlay) {
                BrtaOfficeAndTestFieldPainter.detectGovtScene(slide.settingDetails) ?: BrtaOfficeAndTestFieldPainter.detectGovtScene(slide.text)
            } else null
            val detectedFee = GovtFeeChartRenderer.detectFeeChartType(fullContext)
            val detectedPortal = GovtPortalUiRenderer.detectPortalMode(fullContext)
            val detectedTakaNote = BangladeshTakaNotesRenderer.matchNote(fullContext)
            val detectedVehicle = BangladeshVehiclesRenderer.matchVehicle(slide.settingDetails)
                ?: if (allowTrafficOverlay) BangladeshVehiclesRenderer.matchVehicle(slide.text) else null
            val detectedDocLib = BangladeshDocumentLibrary.matchDocument(fullContext)
            val detectedTemplate = BangladeshOriginalTemplateRenderer.matchTemplate(slide.settingDetails)
                ?: if (matchedWorldScene == null) BangladeshOriginalTemplateRenderer.matchTemplate(slide.text) else null
            val detectedVector = BrtaVectorIllustrationEngine.matchBestIllustration(fullContext)
            val detectedBrtaHero = BrtaUnifiedAssetCatalog.matchHero(fullContext)
            val detectedPoliticsHero = PoliticsUnifiedAssetCatalog.matchHero(fullContext)
            val detectedCyberMfsHero = CyberMfsUnifiedAssetCatalog.matchHero(fullContext)
            val detectedCareerHero = Career2027UnifiedAssetCatalog.matchHero(fullContext)
            val detectedCashflowHero = CashflowAssetCatalog.matchHero(fullContext)
            val matchedBdLocations = if (showLiveBdMap) {
                BangladeshGeoData.matchLocationsInText(fullContext, maxResults = 5)
            } else emptyList()
            val isDalalAlert = BrtaOfficeAndTestFieldPainter.detectDalalWarning(fullContext)
            val isPhoneCall = isPhoneCallSlide(slide)

            val hasNonHumanVisualHero = matchedBdLocations.isNotEmpty() ||
                detectedBrtaHero != null || detectedPoliticsHero != null ||
                detectedCyberMfsHero != null || detectedCareerHero != null ||
                detectedCashflowHero != null ||
                detectedTakaNote != null || detectedVehicle != null ||
                detectedDocLib != null || detectedFee != null ||
                detectedPortal != null || detectedTemplate != null ||
                (detectedVector != null && detectedVector.score >= 8)

            // Decide accurately: Character Acting Mode (ONLY matching human/family/story roles acting cleanly!)
            // vs Pure Scene / Motion Mode (full-bleed scene, map, vehicle, doc, icon, or motion graphic!).
            val speakerLower = slide.speakerLabel.lowercase()
            val isExplicitNarratorOnly = listOf("narrator", "উপস্থাপক", "বর্ণনাকারী").any { speakerLower.contains(it) }
            val hasExplicitMultiCast = slide.castMode == CastMode.CROWD_RALLY ||
                slide.castMode == CastMode.GROUP_3 ||
                slide.castMode == CastMode.DIALOGUE_2 ||
                slide.secondaryCharacterRoleId.isNotBlank() ||
                slide.tertiaryCharacterRoleId.isNotBlank() ||
                slide.charactersList.size >= 2 ||
                slide.targetListenersList.isNotEmpty()
            val hasExplicitSpeakerRole = slide.speakerLabel.isNotBlank() && !isExplicitNarratorOnly && (
                FactCheckEngine.resolveSpeakerRoleHint(slide.speakerLabel).isNotEmpty() ||
                    FullBodyCharacterRig.matchRoleFromText(slide.speakerLabel) != null
                )
            val hasDirectRoleInText = FullBodyCharacterRig.matchRoleFromText(fullContext) != null
            val hasFamilyOrHumanCue = listOf(
                "বাবা", "মা", "আব্বু", "আম্মু", "ছেলে", "মেয়ে", "মেয়ে", "স্বামী", "স্ত্রী", "বউ",
                "ভাই", "বোন", "দাদা", "দাদি", "নানা", "নানি", "শাশুড়ি", "শাশুড়ি", "ননদ", "চাচা", "মামা",
                "বন্ধু", "মানুষ", "লোক", "শিক্ষক", "ডাক্তার", "পুলিশ", "নেতা", "উদ্যোক্তা",
                "ব্যবসায়ী", "ব্যবসায়ী", "কৃষক", "ছাত্র", "ইমাম", "হুজুর", "গার্ড", "দারোয়ান", "দারোয়ান",
                "ম্যানেজার", "কাস্টমার", "দোকানদার", "অতিথি", "কন্যা", "পুত্র", "সন্তান", "পরিবার",
                "ক্যাশফ্লো", "ফ্রিল্যান্সার", "ড্রপশিপার", "মার্কেটার", "ক্রিয়েটর", "ইউটিউবার", "হিসাবরক্ষক",
                "ইনভেস্টর", "ফাউন্ডার", "ক্লায়েন্ট", "এসইও স্পেশালিস্ট", "এআই এক্সপার্ট", "এডিটর", "ডিজাইনার",
                "father", "mother", "son", "daughter", "wife", "husband", "brother", "sister",
                "family", "teacher", "doctor", "police", "leader", "student", "farmer", "guard", "guest",
                "cashflow", "freelancer", "founder", "marketer", "youtuber", "investor", "client", "creator"
            ).any { BengaliKeywordMatcher.containsSmartWord(fullContext, it) }
            val isDramaticLine = slide.isDialogue || PipeScriptParser.isDramaticStoryLine(slide.text, slide.speakerLabel)
            val isNarratorRoleOnly = slide.characterRoleId.isBlank() || slide.characterRoleId == "narrator"

            val activeRoleplay = RoleplayCatalog.findByKey(slide.roleplayPresetKey)
                ?: RoleplayCatalog.detectPreset(slide.text, slide.settingDetails)
            val activeAnimals = listOfNotNull(AnimalsCatalog.findByKey(slide.animalKey))
                .ifEmpty { AnimalsCatalog.matchAnimals(fullContext, maxResults = 2) }
            val hasExplicitProp = slide.propKey.isNotBlank() && PropsCatalog.findByKey(slide.propKey) != null
            val matchedProducts = ProductSlideOverlayRenderer.resolveProductsForSlide(slide, maxResults = 3)
            val hasExplicitProduct = slide.productKey.isNotBlank() && ProductCatalog.findByKey(slide.productKey) != null

            val activeAgriSupply = com.example.data.AgriSupplyDetector.resolveActiveScene(slide)
            val activeDailyLife = com.example.data.DailyLifeDetector.resolveActiveScene(slide)
            val scriptGender = com.example.data.ScriptGenderGuard.detectGender("${slide.speakerLabel} $fullContext")
            val shouldShowCharacterActors = showCharacters &&
                slide.characterScene != CharacterScene.NONE &&
                (
                    hasExplicitMultiCast ||
                        hasExplicitSpeakerRole ||
                        hasDirectRoleInText ||
                        hasFamilyOrHumanCue ||
                        scriptGender != com.example.data.ExplicitGender.NONE ||
                        isDramaticLine ||
                        slide.roleplayPresetKey.isNotBlank() ||
                        activeRoleplay != null ||
                        activeAgriSupply != null ||
                        activeDailyLife != null
                    )

            // Detect if a live Mobile Banking Phone Frame or Taka Banknotes hero should float cleanly WITHOUT a heavy box
            val detectedBankingAppHero = MobileBankingPhoneRenderer.detectApp(
                fullContext,
                slide.paymentBrandKey.ifBlank { slide.brandLogoKey }
            )
            val detectedTakaHeroCheck = BangladeshTakaNotesRenderer.matchNote(fullContext) != null ||
                BangladeshTakaNotesRenderer.hasGenericMoneyKeyword(fullContext)
            val activePromo = ProductPromoDetector.resolvePromoIfActive(slide)
            val isIconOnlyLogoMode = !showCharacters && showDesignGraphics
            val stageAnalysis = if (!shouldShowCharacterActors && isIconOnlyLogoMode) {
                com.example.data.SlideAnalyticsExtractor.analyzeSlide(slide)
            } else null
            val useFullBoxAnalyticsExplainer = isIconOnlyLogoMode &&
                stageAnalysis != null &&
                stageAnalysis.mode != com.example.data.StageVisualMode.ICON_FLOW_STORYBOARD &&
                activePromo == null &&
                detectedBankingAppHero == null &&
                slide.animalKey.isBlank() &&
                !hasExplicitProp &&
                matchedProducts.isEmpty()
            val willDrawFullBoxExplainer = isIconOnlyLogoMode && (
                useFullBoxAnalyticsExplainer || (
                    !hasNonHumanVisualHero &&
                        activePromo == null &&
                        detectedBankingAppHero == null &&
                        slide.animalKey.isBlank() &&
                        !hasExplicitProp &&
                        matchedProducts.isEmpty() &&
                        detectedGovtScene == null &&
                        detectedShop == null &&
                        !detectedTakaHeroCheck
                    )
                )
            val useOpenSceneBlending = !willDrawFullBoxExplainer && (
                shouldShowCharacterActors ||
                    activePromo != null ||
                    activeAgriSupply != null ||
                    activeDailyLife != null ||
                    detectedBankingAppHero != null ||
                    detectedTakaHeroCheck ||
                    slide.animalKey.isNotBlank() ||
                    hasExplicitProp ||
                    hasExplicitProduct
                )

            // FULL-BACKGROUND CHARACTER LAYERING:
            // When cartoon characters act, give them the ENTIRE background scene (FULL & BIG!)
            // strictly clipped behind the slide card box, brand logos, icons, and search overlay.
            // Pure infographic/doc/map slides keep the clean side-by-side split card layout.
            val isSeatedLowScene = slide.crowdType == "adda" || slide.pose == CharacterPose.SITTING_GROUND
            val charRect: RectF
            val dialogueRect: RectF
            if (shouldShowCharacterActors) {
                charRect = RectF(stageLeft, stageTop, stageRight, stageBottom)
                val overlayW = if (isPortrait) {
                    (stageRight - portraitBottomLeft).coerceAtLeast(220f)
                } else {
                    (stageW * 0.88f).coerceAtLeast(320f)
                }
                val overlayLeft = if (isPortrait) {
                    portraitBottomLeft
                } else {
                    stageLeft + (stageW - overlayW) * 0.5f
                }
                val overlayRight = (overlayLeft + overlayW).coerceAtMost(stageRight)
                val overlayH = when {
                    hasBrandOrSearch && isPortrait -> (stageH * 0.36f).coerceIn(180f, 340f)
                    hasBrandOrSearch -> (stageH * 0.40f).coerceIn(170f, 290f)
                    isPortrait -> (stageH * 0.25f).coerceIn(124f, 250f)
                    else -> (stageH * 0.27f).coerceIn(108f, 210f)
                }
                dialogueRect = if (isSeatedLowScene) {
                    RectF(overlayLeft, stageTop, overlayRight, stageTop + overlayH)
                } else {
                    RectF(overlayLeft, stageBottom - overlayH, overlayRight, stageBottom)
                }
            } else {
                charRect = splitCharRect
                dialogueRect = splitDialogueRect
            }

            // Smooth entrance animation without trapping characters in a boxed frame!
            val cardCorner = min(charRect.width(), charRect.height()).let { (it * 0.055f).coerceIn(18f, 30f) }
            val boxEnter = DynamicMotionWidgets.easeOutBack((clampedProgress / 0.28f).coerceIn(0f, 1f))
            val boxSlideOffsetX = when {
                isPortrait -> 0f
                charFirst -> -(1f - boxEnter) * (charRect.width() * 0.14f)
                else -> (1f - boxEnter) * (charRect.width() * 0.14f)
            }
            val boxSlideOffsetY = if (isPortrait) (if (charFirst) -1f else 1f) * (1f - boxEnter) * 24f else 0f
            val boxScale = 0.94f + 0.06f * boxEnter
            val cardPath = Path().apply {
                addRoundRect(charRect, cardCorner, cardCorner, Path.Direction.CW)
            }

            canvas.save() // #A: Scene entrance + subtle cinema camera breathing transform
            canvas.translate(boxSlideOffsetX, boxSlideOffsetY)
            canvas.scale(boxScale, boxScale, charRect.centerX(), charRect.centerY())
            if (useOpenSceneBlending) {
                val xf = CinematicCameraEngine.computeTransform(w, h, slide, clampedProgress, globalTimeSec)
                val actorZoom = 1f + (xf.scale - 1f) * 0.55f
                canvas.translate(xf.panX * 0.45f, xf.panY * 0.45f)
                canvas.scale(actorZoom, actorZoom, charRect.centerX(), charRect.bottom - 12f)
            }

            if (!useOpenSceneBlending) {
                // Keep subtle glass card styling ONLY for pure non-character infographics/cards (docs, maps, fee charts)
                paint.shader = null
                paint.color = Color.argb(115, 2, 6, 23)
                rect.set(charRect.left + 4f, charRect.top + 8f, charRect.right + 4f, charRect.bottom + 10f)
                canvas.drawRoundRect(rect, cardCorner, cardCorner, paint)

                paint.shader = LinearGradient(
                    charRect.left, charRect.top, charRect.right, charRect.bottom,
                    intArrayOf(
                        Color.argb(if (matchedWorldScene != null) 132 else 204, 10, 18, 36),
                        Color.argb(if (matchedWorldScene != null) 152 else 220, 17, 29, 54)
                    ),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(charRect, cardCorner, cardCorner, paint)
                paint.shader = null
            }

            canvas.save() // #B: Strictly clip actors & cards inside their layer bounds so nothing bleeds over logos/card UI!
            if (useOpenSceneBlending) {
                canvas.clipRect(charRect)
            } else {
                canvas.clipPath(cardPath)
            }

            // Characters blend directly onto the full open background scene (NO boxed top bar or bottom bar trapping them!)
            val bottomBarH = if (!useOpenSceneBlending && !willDrawFullBoxExplainer && charRect.height() >= 150f && !isDalalAlert) {
                (min(charRect.width(), charRect.height()) * 0.115f).coerceIn(28f, 38f)
            } else 0f
            val stageContentRect = RectF(
                charRect.left,
                charRect.top,
                charRect.right,
                charRect.bottom - bottomBarH
            )

            // Background rain mood stays behind characters (never covers faces with a box!)
            BusinessStoryScenesAndPropsRenderer.drawBusinessRainIfLoss(
                canvas = canvas,
                w = w,
                h = h,
                fullContext = fullContext,
                t = globalTimeSec
            )

            if (shouldShowCharacterActors) {
                // === MODE A: OPEN ENVIRONMENT CHARACTER ACTING (NO BOX! Characters stand/walk/act right on the scene floor!) ===
                when {
                    detectedGovtScene != null -> {
                        BrtaOfficeAndTestFieldPainter.drawGovtSceneLayer(canvas, stageContentRect, detectedGovtScene, fullContext, tf, globalTimeSec, beatLevel)
                    }
                    detectedShop != null -> {
                        ShopMarketPainter.drawShopBackdropLayer(canvas, stageContentRect, detectedShop, tf, globalTimeSec, beatLevel)
                    }
                    detectedTemplate != null && matchedWorldScene == null -> {
                        BangladeshOriginalTemplateRenderer.drawSceneAtmosphere(canvas, stageContentRect, detectedTemplate, globalTimeSec)
                    }
                }

                // Render matched character(s) blended directly into the background scene/environment
                // Draw sky/perch/ground animated animals behind characters when present
                if (activeAnimals.isNotEmpty()) {
                    AnimatedAnimalsRenderer.drawSceneAnimals(canvas, stageContentRect, activeAnimals, globalTimeSec)
                }

                val hasMultiList = slide.charactersList.size >= 2 || slide.targetListenersList.isNotEmpty()
                when {
                    activePromo != null && slide.castMode != CastMode.CROWD_RALLY -> {
                        ProductPromoRenderer.drawPromoScene(
                            canvas = canvas,
                            zone = stageContentRect,
                            spec = activePromo,
                            tf = tf,
                            progress = clampedProgress,
                            t = globalTimeSec,
                            beat = beatLevel,
                            presenterRoleId = slide.characterRoleId.ifBlank { "youth" },
                            showPresenter = true,
                            context = appContext,
                            genderHint = scriptGender
                        )
                    }
                    activeAgriSupply != null && slide.castMode != CastMode.CROWD_RALLY -> {
                        when (activeAgriSupply) {
                            is com.example.data.ActiveAgriOrSupplyScene.SupplyChain -> {
                                SupplyChainRenderer.drawSupplyChainScene(
                                    canvas = canvas,
                                    zone = stageContentRect,
                                    preset = activeAgriSupply.preset,
                                    tf = tf,
                                    progress = clampedProgress,
                                    t = globalTimeSec,
                                    beat = beatLevel,
                                    presenterRoleId = slide.characterRoleId,
                                    genderHint = scriptGender
                                )
                            }
                            is com.example.data.ActiveAgriOrSupplyScene.Agri -> {
                                AgriFishLivestockRenderer.drawAgriScene(
                                    canvas = canvas,
                                    zone = stageContentRect,
                                    preset = activeAgriSupply.preset,
                                    action = activeAgriSupply.action,
                                    tf = tf,
                                    progress = clampedProgress,
                                    t = globalTimeSec,
                                    beat = beatLevel,
                                    presenterRoleId = slide.characterRoleId,
                                    genderHint = scriptGender
                                )
                            }
                        }
                    }
                    activeDailyLife != null && slide.castMode != CastMode.CROWD_RALLY -> {
                        DailyHomeAndVillageRenderer.drawDailyScene(
                            canvas = canvas,
                            zone = stageContentRect,
                            preset = activeDailyLife,
                            tf = tf,
                            progress = clampedProgress,
                            t = globalTimeSec,
                            beat = beatLevel,
                            presenterRoleId = slide.characterRoleId,
                            genderHint = scriptGender
                        )
                    }
                    activeRoleplay != null && slide.castMode != CastMode.CROWD_RALLY && slide.charactersList.size <= 2 -> {
                        RoleplayInteractionRenderer.drawRoleplayScene(
                            canvas = canvas,
                            stageZone = stageContentRect,
                            preset = activeRoleplay,
                            slide = slide,
                            tf = tf,
                            t = globalTimeSec,
                            beat = beatLevel
                        )
                    }
                    slide.castMode == CastMode.CROWD_RALLY || slide.charactersList.size >= 4 -> {
                        CrowdStageRenderer.drawCrowdScene(canvas, stageContentRect, slide, globalTimeSec, beatLevel)
                    }
                    slide.castMode == CastMode.GROUP_3 -> {
                        when {
                            slide.crowdType.isNotBlank() && slide.crowdType != "rally" -> {
                                CrowdStageRenderer.drawCrowdScene(canvas, stageContentRect, slide, globalTimeSec, beatLevel)
                            }
                            slide.positioning == ScenePositioning.SEATED_MEETING ||
                                slide.positioning == ScenePositioning.GROUP_CIRCLE ||
                                slide.interactionMode == InteractionMode.ONE_TO_MANY -> {
                                ScenePositioningRenderer.drawPositionedScene(
                                    canvas, stageContentRect, slide, globalTimeSec, beatLevel, clampedProgress,
                                    onPhoneCall = isPhoneCall, drawAwning = detectedShop == null && detectedGovtScene == null
                                )
                            }
                            else -> {
                                CrowdStageRenderer.drawGroup3Scene(
                                    canvas, stageContentRect, slide, clampedProgress, globalTimeSec, beatLevel
                                )
                            }
                        }
                    }
                    slide.castMode == CastMode.SOLO && !hasMultiList -> {
                        if (slide.positioning == ScenePositioning.STANDING_FRONT_OF_SHOP) {
                            ScenePositioningRenderer.drawPositionedScene(
                                canvas, stageContentRect, slide, globalTimeSec, beatLevel, clampedProgress,
                                onPhoneCall = isPhoneCall, drawAwning = detectedShop == null && detectedGovtScene == null
                            )
                        } else {
                            drawSoloCharacterInZone(canvas, stageContentRect, slide, globalTimeSec, beatLevel, onPhoneCall = isPhoneCall)
                        }
                    }
                    else -> {
                        ScenePositioningRenderer.drawPositionedScene(
                            canvas = canvas,
                            stageZone = stageContentRect,
                            slide = slide,
                            t = globalTimeSec,
                            beat = beatLevel,
                            progress = clampedProgress,
                            onPhoneCall = isPhoneCall,
                            drawAwning = detectedShop == null && detectedGovtScene == null
                        )
                    }
                }

                if (detectedShop != null && detectedGovtScene == null) {
                    ShopMarketPainter.drawShopCounterOverlay(canvas, stageContentRect, detectedShop)
                }

                // If script mentions a specific mobile banking app alongside a human actor,
                // float a compact crisp Dynamic Island phone frame beside them on the open scene!
                if (detectedBankingAppHero != null && stageContentRect.width() >= 220f) {
                    val miniW = (stageContentRect.width() * 0.31f).coerceIn(72f, 118f)
                    val miniH = (stageContentRect.height() * 0.56f).coerceIn(138f, 224f)
                    val miniRect = RectF(
                        stageContentRect.right - miniW - 6f,
                        stageContentRect.top + 8f,
                        stageContentRect.right - 6f,
                        stageContentRect.top + 8f + miniH
                    )
                    MobileBankingPhoneRenderer.drawLivePhoneFrame(
                        canvas = canvas,
                        area = miniRect,
                        appType = detectedBankingAppHero,
                        tf = tf,
                        progress = clampedProgress,
                        t = globalTimeSec,
                        drawOuterGlow = false
                    )
                } else if (detectedTakaHeroCheck && !CharacterActionDetector.isWalkingOrMoving(
                        if (slide.isPoseManual) slide.pose
                        else CharacterActionDetector.detectPose(slide.text, slide.settingDetails, slide.pose)
                    ) && stageContentRect.width() >= 240f
                ) {
                    // Float crisp Taka banknotes neatly in upper-right corner without boxing the character!
                    val noteSpec = BangladeshTakaNotesRenderer.matchNote(fullContext)
                    val nw = (stageContentRect.width() * 0.34f).coerceIn(92f, 148f)
                    val nh = nw * 0.48f
                    val nRect = RectF(
                        stageContentRect.right - nw - 6f,
                        stageContentRect.top + 10f,
                        stageContentRect.right - 6f,
                        stageContentRect.top + 10f + nh
                    )
                    if (noteSpec != null) {
                        BangladeshTakaNotesRenderer.drawTakaCard(canvas, nRect, noteSpec, tf, clampedProgress, globalTimeSec)
                    }
                } else if (false && matchedProducts.isNotEmpty() && activePromo == null && stageContentRect.width() >= 200f) {
                    // Replaced by the large centered zoom spotlight card overlay rendered cleanly above the stage
                }
            } else {
                // === MODE B: PURE SCENE / FULL-BOX ANIMATED EXPLAINER / MOBILE BANKING / TAKA NOTES / ANIMALS / PROPS ===
                if (useFullBoxAnalyticsExplainer) {
                    StageMotionExplainerRenderer.drawFullBoxExplainer(
                        canvas = canvas,
                        zone = charRect,
                        slide = slide,
                        tf = hindSiliguri ?: tf,
                        progress = clampedProgress,
                        t = globalTimeSec,
                        beat = beatLevel
                    )
                } else {
                    val visualRect = RectF(
                        charRect.left,
                        if (willDrawFullBoxExplainer) charRect.top else charRect.top + 4f,
                        charRect.right,
                        charRect.bottom - bottomBarH
                    )
                    drawHeroGraphicsStrip(
                        canvas = canvas,
                        zone = visualRect,
                        slide = slide,
                        tf = hindSiliguri ?: tf,
                        progress = clampedProgress,
                        t = globalTimeSec,
                        beat = beatLevel,
                        showHumanIconBadge = false,
                        showLiveBdMap = showLiveBdMap,
                        matchedWorldScene = matchedWorldScene,
                        detectedShop = detectedShop,
                        detectedGovtScene = detectedGovtScene,
                        isIconOnlyLogoMode = isIconOnlyLogoMode
                    )
                    if (activeAnimals.isNotEmpty() && !willDrawFullBoxExplainer) {
                        AnimatedAnimalsRenderer.drawSceneAnimals(canvas, visualRect, activeAnimals, globalTimeSec)
                    }
                }
            }

            // Bold "❌ দালাল পরিহার করুন" stamp warning strictly along bottom edge when broker/dalal keywords appear
            if (isDalalAlert) {
                BrtaOfficeAndTestFieldPainter.drawDalalWarningStamp(
                    canvas, charRect.centerX(), charRect.bottom - 26f, charRect.width() * 0.62f, tf, globalTimeSec
                )
            }

            // Scene name labels are hidden by design so only the slide's own bold multi-color title appears at the top.

            canvas.restore() // #B: End clipPath

            // Card border ONLY for non-character pure infographic cards — NEVER box characters!
            if (!useOpenSceneBlending) {
                val rimAlpha = (180 + (beatLevel * 65f).toInt()).coerceIn(170, 248)
                strokePaint.color = withAlpha(slide.theme.accentPrimaryHex, rimAlpha)
                strokePaint.strokeWidth = 3.5f
                canvas.drawRoundRect(charRect, cardCorner, cardCorner, strokePaint)
            }

            canvas.restore() // #A: End scene entrance transform

            val finalDialogueRect = if (hasBrandOrSearch && dialogueRect.height() >= 165f) {
                val bandH = (dialogueRect.height() * (if (isPortrait) 0.34f else 0.38f)).coerceIn(66f, 152f)
                brandSearchBand = RectF(dialogueRect.left, dialogueRect.top, dialogueRect.right, dialogueRect.top + bandH)
                RectF(dialogueRect.left, dialogueRect.top + bandH + 10f, dialogueRect.right, dialogueRect.bottom)
            } else {
                dialogueRect
            }
            val usesBubbleCard = slide.layoutType !in setOf(
                SlideLayoutType.STEP_CARDS,
                SlideLayoutType.COMPARISON_CHECKLIST,
                SlideLayoutType.PHONE_CALL_OVERLAY
            )
            val showInlineBrand = !hasBrandOrSearch && activeBrandLogoKey.isNotBlank() &&
                slide.positioning != ScenePositioning.STANDING_FRONT_OF_SHOP &&
                (!usesBubbleCard || !showDesignGraphics)
            renderTextWithOptionalBrandLogo(
                canvas = canvas,
                zone = finalDialogueRect,
                brandKey = if (showInlineBrand) activeBrandLogoKey else "",
                isPortrait = isPortrait,
                tailPointLeft = !isPortrait && charFirst,
                hasCharacter = shouldShowCharacterActors,
                slide = slide,
                progress = clampedProgress,
                t = globalTimeSec,
                beat = beatLevel
            )
        }
        brandSearchBand?.let { band ->
            PremiumMotionEnhancements.drawBrandAndSearchOverlays(
                canvas = canvas,
                scriptText = slide.text,
                explicitSearchQuery = slide.searchQueryHint,
                safeBand = band,
                progress = clampedProgress,
                t = globalTimeSec,
                tf = hindSiliguri ?: tf,
                isPortrait = isPortrait
            )
        }
        canvas.restore()

        // Crisp non-wrapping Bengali Timeline & Flashback pill banner ("৫ বছর পর...", "অতীত স্মৃতি", "বাস্তব গল্প")
        // and 4-Stage Business Arc pill banner ("স্বপ্ন ও পরিকল্পনা", "ব্যর্থতা ও লোকসান", "ঘুরে দাঁড়ানো", "সফলতা ও বিজয়")
        val drewTimelineBadge = FamilyDramaScenesAndPropsRenderer.drawTimelineFlashbackBadge(
            canvas = canvas,
            w = w,
            h = h,
            text = slide.text,
            tf = tf,
            progress = clampedProgress
        )
        if (!drewTimelineBadge) {
            val drewBizBadge = BusinessStoryScenesAndPropsRenderer.drawBusinessStageBadge(
                canvas = canvas,
                w = w,
                h = h,
                text = slide.text,
                tf = tf,
                progress = clampedProgress
            )
            if (!drewBizBadge) {
                val topSlideTitle = SceneTitleAndCastHelper.resolveCleanSlideTitle(
                    slideHeadline = slide.headline.ifBlank { slide.motionText },
                    slideText = slide.text,
                    forbiddenSceneName = matchedWorldScene?.titleBn.orEmpty()
                )
                if (topSlideTitle.isNotBlank()) {
                    SceneTitleAndCastHelper.drawMultiColorBoldTitle(
                        canvas = canvas,
                        w = w,
                        h = h,
                        portrait = isPortrait,
                        title = topSlideTitle,
                        progress = clampedProgress,
                        tf = hindSiliguri ?: tf
                    )
                }
            }
        }

        // Mood Lighting & Alert Border synchronization (Success glow / Sad dim cool wash / Warning red border)
        SceneActingEffectsRenderer.drawMoodLightingAndFrame(
            canvas = canvas,
            w = w,
            h = h,
            slide = slide,
            tf = tf,
            t = globalTimeSec,
            progress = clampedProgress
        )

        // Film-Grade Cinema Vignette & Optional 2.39:1 Anamorphic Letterbox Bars
        CinematicCameraEngine.drawCinemaOverlay(
            canvas = canvas,
            w = w,
            h = h,
            letterboxEnabled = slide.cinemaLetterbox,
            dramaIntensity = if (slide.cinemaLetterbox) 0.36f else 0.22f
        )

        // Larger Tech-Creator Desk Host (user's real photo cutout, original mouth untouched!)
        // anchored flush at the very bottom-left corner with natural eye blinks, head/body sway,
        // laptop on desk, waving/pointing hands, and front nameplate.
        if (showCreatorDeskHost && promoteApp) {
            creatorDeskHost.drawHostAtDesk(
                canvas = canvas,
                width = w,
                height = h,
                bottomY = hostBottomY,
                isPortrait = isPortrait,
                bengaliTypeface = tf,
                globalTimeSec = globalTimeSec,
                beatLevel = beatLevel,
                brandName = effectiveBrandName,
                brandPhone = effectiveBrandPhone,
                isPreview = isPreview
            )
        }

        // Bottom One-at-a-Time Sequential Social Action Prompt (ফলো -> কমেন্ট -> শেয়ার -> সাবস্ক্রাইব)
        // anchored cleanly ABOVE the Dual Bottom CTA bar and shifted right of the desk host if shown.
        if (effectiveDualSocialCta) {
            val promptCenterX = if (hostBounds != null) {
                ((hostBounds.right + w) * 0.5f).coerceIn(w * 0.56f, w * 0.78f)
            } else {
                w * 0.5f
            }
            SocialMediaOverlays.drawFloatingSocialActionPopup(
                canvas = canvas,
                w = w,
                h = h,
                isPortrait = isPortrait,
                slide = slide,
                slideProgress = clampedProgress,
                t = globalTimeSec,
                hasPaymentBadgeTopRight = false,
                overrideCenterX = promptCenterX,
                overrideCenterY = seqPromptCenterY
            )
            SocialMediaOverlays.drawDualSocialCtaBar(
                canvas = canvas,
                centerX = w * 0.5f,
                centerY = ctaCenterY,
                maxWidth = w - padX * 2f,
                height = ctaBarH,
                typeface = tf,
                progress = clampedProgress,
                t = globalTimeSec
            )
        }

        // Trial watermark is drawn uniformly on top after spotlight & outro overlays below.

        // Render timed keyword pop-in pills on content slides when user specifies keywords/icons
        if (!slide.isAppPromo && (slide.highlightedKeywords.isNotEmpty() || slide.icons.isNotEmpty())) {
            val kwArea = RectF(padX, stageTop, w - padX, stageBottom)
            AppPromoSlideRenderer.drawTimedKeywordPopBadges(
                canvas = canvas,
                area = kwArea,
                slide = slide,
                progress = clampedProgress,
                t = globalTimeSec,
                tf = hindSiliguri ?: tf,
                maxVisible = 2
            )
        }

        // Centered zoom spotlight card (products / packaging zoom / AI tools & company logos)
        // plus guaranteed end-of-video YouTube Subscribe + Bell On + Facebook Follow outro buttons
        drawSpotlightAndOutroOverlays(
            canvas = canvas,
            w = w,
            h = h,
            isPortrait = isPortrait,
            slide = slide,
            tf = hindSiliguri ?: tf,
            progress = clampedProgress,
            t = globalTimeSec,
            beat = beatLevel,
            isFinalSlide = isFinalSlide,
            showOutroBanner = isFinalSlide,
            allowSpotlightCard = true
        )

        // Diagonal animated Cashflow trial watermark (top-left -> bottom-right)
        CashflowCornerLogoOverlay.draw(canvas, appContext, w, h, globalTimeSec)
    }

    /**
     * Unified overlay layer drawn identically across all slide templates and backdrops:
     * 1) Centered BIG zoomed Product Card Box (or extra-zoomed Packaging Card Box with brackets)
     * 2) Centered BIG zoomed AI Tool / Company / Brand Logo Card Box (strictly real matched logos)
     * 3) End-of-video YouTube Subscribe + Bell Button On + Facebook Page Follow button banner
     */
    private fun drawSpotlightAndOutroOverlays(
        canvas: Canvas,
        w: Float,
        h: Float,
        isPortrait: Boolean,
        slide: MotionSlide,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        isFinalSlide: Boolean,
        showOutroBanner: Boolean,
        allowSpotlightCard: Boolean
    ) {
        if (allowSpotlightCard) {
            val combinedText = "${slide.settingDetails} ${slide.text}"
            val matchedProducts = ProductSlideOverlayRenderer.resolveProductsForSlide(slide, maxResults = 3)
            val isPackagingZoom = HeroSpotlightCardRenderer.hasPackagingKeyword(combinedText)
            if (matchedProducts.isNotEmpty()) {
                HeroSpotlightCardRenderer.drawCenteredProductZoomCard(
                    canvas = canvas,
                    w = w,
                    h = h,
                    isPortrait = isPortrait,
                    products = matchedProducts,
                    isPackagingZoom = isPackagingZoom,
                    tf = tf,
                    progress = progress,
                    t = t,
                    beat = beat
                )
            } else {
                val heroLogos = HeroSpotlightCardRenderer.detectHeroLogos(
                    text = combinedText,
                    explicitIconHint = slide.explicitIconHint,
                    maxResults = 3
                )
                if (heroLogos.isNotEmpty()) {
                    HeroSpotlightCardRenderer.drawCenteredLogoZoomCard(
                        canvas = canvas,
                        w = w,
                        h = h,
                        isPortrait = isPortrait,
                        logos = heroLogos,
                        tf = tf,
                        progress = progress,
                        t = t,
                        beat = beat
                    )
                }
            }
        }

        if (isFinalSlide && showOutroBanner) {
            SocialMediaOverlays.drawEndOutroCtaBanner(
                canvas = canvas,
                w = w,
                h = h,
                isPortrait = isPortrait,
                typeface = tf,
                progress = progress,
                t = t
            )
        }
    }

    private fun isPhoneCallSlide(slide: MotionSlide): Boolean {
        if (slide.layoutType == SlideLayoutType.PHONE_CALL_OVERLAY) return true
        val t = "${slide.text} ${slide.phoneSubtitle}".lowercase()
        val kws = listOf(
            "ফোন কল", "কল দিন", "কল করছে", "কল এসেছে", "ফোনে কথা", "অজানা কল",
            "ইনকামিং কল", "ওটিপি", "হ্যালো", "phone call", "incoming call",
            "unknown call", "scam call", "otp"
        )
        return kws.any { com.example.data.BengaliKeywordMatcher.containsSmartWord(t, it) }
    }

    /**
     * Slim non-overlapping header strip anchored strictly ABOVE characters' heads so
     * script icons, emojis, payment/social logos, and motion cues NEVER cover any face.
     */
    private fun drawStageHeaderStrip(
        canvas: Canvas,
        barRect: RectF,
        slide: MotionSlide,
        tf: Typeface,
        t: Float,
        beat: Float
    ) {
        canvas.save()
        canvas.clipRect(barRect)

        // Subtle dark translucent bar backdrop
        paint.shader = null
        paint.color = Color.argb(172, 6, 12, 26)
        canvas.drawRect(barRect, paint)
        strokePaint.color = withAlpha(slide.theme.accentPrimaryHex, 115)
        strokePaint.strokeWidth = 1.2f
        canvas.drawLine(barRect.left, barRect.bottom, barRect.right, barRect.bottom, strokePaint)

        val h = barRect.height()
        val cy = barRect.centerY()
        val iconR = (h * 0.34f).coerceIn(10f, 16f)

        // Left: emoji or 3D icon badge ONLY when matched or user-chosen (no unrelated filler icons!)
        val leftCx = barRect.left + iconR + 10f
        if (slide.emoji.isNotBlank()) {
            paint.color = Color.argb(225, 15, 23, 42)
            canvas.drawCircle(leftCx, cy, iconR, paint)
            strokePaint.color = withAlpha(slide.theme.accentPrimaryHex, 200)
            strokePaint.strokeWidth = 1.4f
            canvas.drawCircle(leftCx, cy, iconR, strokePaint)
            emojiPaint.textSize = iconR * 1.18f
            canvas.drawText(slide.emoji, leftCx, cy + emojiPaint.textSize * 0.34f, emojiPaint)
        } else if (slide.icon3DKey.isNotBlank()) {
            drawLivePhysicsIcon(canvas, slide, leftCx, cy, iconR, t, beat)
        }

        // Right: tiny motion icon indicator
        val rightCx = barRect.right - iconR - 10f
        DynamicMotionWidgets.drawHumanMotionIconBadge(
            canvas = canvas,
            cx = rightCx,
            cy = cy,
            r = iconR,
            mode = slide.humanMotionIcon,
            accentHex = slide.theme.accentPrimaryHex,
            t = t,
            beat = beat
        )

        // Center: compact payment/social logo pill ONLY when genuinely matched or manually set
        val paymentBrand = if (slide.paymentBrandKey.isNotBlank()) {
            BangladeshiPaymentBadges.findByKey(slide.paymentBrandKey)
        } else null
        val socialPlatform = if (slide.socialPlatformKey.isNotBlank()) {
            SocialPlatform.fromKey(slide.socialPlatformKey)
        } else null

        val centerAvailW = (rightCx - leftCx - iconR * 2.8f).coerceAtLeast(0f)
        if (paymentBrand != null && centerAvailW >= 72f) {
            val bw = centerAvailW.coerceIn(72f, 148f)
            val bh = (h * 0.72f).coerceIn(22f, 32f)
            BangladeshiPaymentBadges.drawBadge(canvas, paymentBrand, barRect.centerX(), cy, bw, bh, t)
        } else if (socialPlatform != null && centerAvailW >= 42f) {
            val logoR = (h * 0.32f).coerceIn(10f, 15f)
            SocialBrandIcons.drawBrandLogoByKey(canvas, socialPlatform.key, barRect.centerX(), cy, logoR)
        } else if (slide.extraEmojis.isNotEmpty() && centerAvailW >= 48f) {
            val extra = slide.extraEmojis.take(3)
            val step = (logoSpacing(extra.size, centerAvailW)).coerceAtMost(iconR * 2.3f)
            val startX = barRect.centerX() - step * (extra.size - 1) * 0.5f
            emojiPaint.textSize = iconR * 1.1f
            extra.forEachIndexed { idx, em ->
                canvas.drawText(em, startX + idx * step, cy + emojiPaint.textSize * 0.34f, emojiPaint)
            }
        }

        canvas.restore()
    }

    private fun logoSpacing(count: Int, availW: Float): Float =
        if (count <= 1) 0f else (availW / count).coerceAtLeast(20f)

    /**
     * Full hero scene & motion animation card displayed inside the Card Box
     * when a slide has no human character acting (pure scene, place, motion, doc, vehicle, map, or icon).
     */
    private fun drawHeroGraphicsStrip(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        tf: Typeface,
        progress: Float,
        t: Float,
        beat: Float,
        showHumanIconBadge: Boolean = false,
        showLiveBdMap: Boolean = true,
        matchedWorldScene: WorldSceneId? = null,
        detectedShop: ShopMarketPainter.ShopType? = null,
        detectedGovtScene: BrtaOfficeAndTestFieldPainter.GovtSceneType? = null,
        isIconOnlyLogoMode: Boolean = false
    ) {
        canvas.save()
        canvas.clipRect(zone)
        val minDim = min(zone.width(), zone.height())
        val iconR = (minDim * 0.32f).coerceIn(36f, 92f)

        val paymentBrand = if (slide.isUserLocked && slide.paymentBrandKey.isBlank()) {
            null
        } else {
            BangladeshiPaymentBadges.findByKey(slide.paymentBrandKey)
                ?: BangladeshiPaymentBadges.matchBrand(slide.text.lowercase())
        }
        val socialPlatform = SocialPlatform.fromKey(slide.socialPlatformKey)
        val iconHint = slide.explicitIconHint.trim()
        val fullContext = "${slide.settingDetails} ${slide.text}"
        val matchedBdLocations = if (showLiveBdMap && iconHint.isBlank()) {
            BangladeshGeoData.matchLocationsInText(fullContext, maxResults = 5)
        } else emptyList()
        val detectedTakaNote = (if (iconHint.isNotBlank()) BangladeshTakaNotesRenderer.matchNote(iconHint) else null)
            ?: BangladeshTakaNotesRenderer.matchNote(fullContext)
        val detectedVehicle = (if (iconHint.isNotBlank()) BangladeshVehiclesRenderer.matchVehicle(iconHint) else null)
            ?: BangladeshVehiclesRenderer.matchVehicle(slide.settingDetails)
            ?: BangladeshVehiclesRenderer.matchVehicle(slide.text)
        val detectedTemplate = (if (iconHint.isNotBlank()) BangladeshOriginalTemplateRenderer.matchTemplate(iconHint) else null)
            ?: BangladeshOriginalTemplateRenderer.matchTemplate(slide.settingDetails)
            ?: BangladeshOriginalTemplateRenderer.matchTemplate(slide.text)
        val detectedDocLib = (if (iconHint.isNotBlank()) BangladeshDocumentLibrary.matchDocument(iconHint) else null)
            ?: BangladeshDocumentLibrary.matchDocument(fullContext)
        val hasExplicitFee = BangladeshDocumentLibrary.hasExplicitFeeIntent(fullContext)
        val hasExplicitDomain = fullContext.lowercase().let { it.contains(".gov.bd") || it.contains(".org.bd") || it.contains(".com.bd") || it.contains("mygov.bd") }
        val preferTemplateOverDoc = hasExplicitDomain || detectedDocLib == null
        val detectedFee = GovtFeeChartRenderer.detectFeeChartType(fullContext)
        val detectedPortal = GovtPortalUiRenderer.detectPortalMode(fullContext)
        val detectedVector = BrtaVectorIllustrationEngine.matchBestIllustration(fullContext)
        val detectedBrtaHero = (if (iconHint.isNotBlank()) BrtaUnifiedAssetCatalog.matchHero(iconHint) else null)
            ?: BrtaUnifiedAssetCatalog.matchHero(fullContext)
        val detectedPoliticsHero = (if (iconHint.isNotBlank()) PoliticsUnifiedAssetCatalog.matchHero(iconHint) else null)
            ?: PoliticsUnifiedAssetCatalog.matchHero(fullContext)
        val detectedCyberMfsHero = (if (iconHint.isNotBlank()) CyberMfsUnifiedAssetCatalog.matchHero(iconHint) else null)
            ?: CyberMfsUnifiedAssetCatalog.matchHero(fullContext)
        val detectedCareerHero = (if (iconHint.isNotBlank()) Career2027UnifiedAssetCatalog.matchHero(iconHint) else null)
            ?: Career2027UnifiedAssetCatalog.matchHero(fullContext)
        val detectedCashflowHero = (if (iconHint.isNotBlank()) CashflowAssetCatalog.matchHero(iconHint) else null)
            ?: CashflowAssetCatalog.matchHero(fullContext)

        val detectedBankingApp = MobileBankingPhoneRenderer.detectApp(
            if (iconHint.isNotBlank()) "$iconHint $fullContext" else fullContext,
            slide.paymentBrandKey.ifBlank { slide.brandLogoKey }
        )
        val hasGenericMoney = BangladeshTakaNotesRenderer.hasGenericMoneyKeyword(if (iconHint.isNotBlank()) "$iconHint $fullContext" else fullContext)

        val manualPropHero = PropsCatalog.findByKey(slide.propKey)
        val manualAnimalHero = AnimalsCatalog.findByKey(slide.animalKey)
        val activePromoHero = ProductPromoDetector.resolvePromoIfActive(slide)
        val explicitProductHero = ProductCatalog.findByKey(slide.productKey)
        val matchedProductsHero = ProductSlideOverlayRenderer.resolveProductsForSlide(slide, maxResults = 3)
        var drewSpecializedHero = true

        when {
            activePromoHero != null -> {
                ProductPromoRenderer.drawPromoScene(
                    canvas = canvas,
                    zone = zone,
                    spec = activePromoHero,
                    tf = tf,
                    progress = progress,
                    t = t,
                    beat = beat,
                    presenterRoleId = slide.characterRoleId.ifBlank { "youth" },
                    showPresenter = false,
                    context = appContext
                )
            }
            explicitProductHero != null -> {
                ProductSlideOverlayRenderer.drawHeroProductShowcase(
                    canvas = canvas,
                    zone = zone,
                    products = listOf(explicitProductHero),
                    tf = tf,
                    progress = progress,
                    t = t,
                    beat = beat
                )
            }
            detectedBankingApp != null -> {
                MobileBankingPhoneRenderer.drawLivePhoneFrame(
                    canvas = canvas,
                    area = zone,
                    appType = detectedBankingApp,
                    tf = tf,
                    progress = progress,
                    t = t,
                    drawOuterGlow = true
                )
            }
            matchedProductsHero.isNotEmpty() -> {
                ProductSlideOverlayRenderer.drawHeroProductShowcase(
                    canvas = canvas,
                    zone = zone,
                    products = matchedProductsHero,
                    tf = tf,
                    progress = progress,
                    t = t,
                    beat = beat
                )
            }
            manualAnimalHero != null && slide.roleplayPresetKey.isBlank() -> {
                val animalSize = min(zone.width(), zone.height()) * 0.56f
                AnimatedAnimalsRenderer.drawAnimal(
                    canvas = canvas,
                    animal = manualAnimalHero,
                    cx = zone.centerX(),
                    cy = zone.centerY() + animalSize * 0.08f,
                    size = animalSize,
                    t = t,
                    facingLeft = false
                )
            }
            manualPropHero != null && slide.roleplayPresetKey.isBlank() -> {
                val propSize = min(zone.width(), zone.height()) * 0.62f
                PropsRenderer.drawProp(
                    canvas = canvas,
                    prop = manualPropHero,
                    cx = zone.centerX(),
                    cy = zone.centerY(),
                    size = propSize,
                    t = t
                )
            }
            matchedBdLocations.isNotEmpty() && slide.layoutType != SlideLayoutType.MAP_LOCATION_PIN -> {
                val mw = (zone.width() * 0.90f).coerceIn(200f, 480f)
                val mh = (zone.height() * 0.94f).coerceIn(130f, 260f)
                val mr = RectF(zone.centerX() - mw * 0.5f, zone.centerY() - mh * 0.5f, zone.centerX() + mw * 0.5f, zone.centerY() + mh * 0.5f)
                BangladeshLiveMapRenderer.drawLiveMapPanel(
                    canvas = canvas,
                    area = mr,
                    slide = slide,
                    typeface = tf,
                    progress = progress,
                    t = t,
                    forcedLocations = matchedBdLocations,
                    showAllDivisionLabels = mw >= 190f
                )
            }
            detectedCashflowHero != null -> {
                val fw = (zone.width() * 0.86f).coerceIn(214f, 452f)
                val fh = (zone.height() * 0.90f).coerceIn(126f, 230f)
                val fr = RectF(zone.centerX() - fw * 0.5f, zone.centerY() - fh * 0.5f, zone.centerX() + fw * 0.5f, zone.centerY() + fh * 0.5f)
                val drawn = CashflowAssetsRenderer.drawHeroScene(canvas, fr, detectedCashflowHero, tf, t)
                if (!drawn) {
                    drawLivePhysicsIcon(canvas, slide, zone.centerX(), zone.centerY(), iconR, t, beat)
                }
            }
            detectedCareerHero != null -> {
                val kw = (zone.width() * 0.86f).coerceIn(214f, 452f)
                val kh = (zone.height() * 0.90f).coerceIn(126f, 230f)
                val kr = RectF(zone.centerX() - kw * 0.5f, zone.centerY() - kh * 0.5f, zone.centerX() + kw * 0.5f, zone.centerY() + kh * 0.5f)
                val kid = detectedCareerHero.id
                val drawn = SkillsCareer2027Renderer.drawHeroScene(canvas, kr, kid, tf, t) ||
                    ToolsMarketplacesRenderer.drawHeroScene(canvas, kr, kid, tf, t) ||
                    SuccessStoriesRenderer.drawHeroScene(canvas, kr, kid, tf, t) ||
                    FailureLazinessRenderer.drawHeroScene(canvas, kr, kid, tf, t) ||
                    ProblemsSolutionsRenderer.drawHeroScene(canvas, kr, kid, tf, t)
                if (!drawn) {
                    drawLivePhysicsIcon(canvas, slide, zone.centerX(), zone.centerY(), iconR, t, beat)
                }
            }
            detectedCyberMfsHero != null -> {
                val cw = (zone.width() * 0.86f).coerceIn(214f, 452f)
                val ch = (zone.height() * 0.90f).coerceIn(126f, 230f)
                val cr = RectF(zone.centerX() - cw * 0.5f, zone.centerY() - ch * 0.5f, zone.centerX() + cw * 0.5f, zone.centerY() + ch * 0.5f)
                val cid = detectedCyberMfsHero.id
                val drawn = BdMfsLogosRenderer.drawHeroScene(canvas, cr, cid, tf, t) ||
                    BankingHackingShutdownRenderer.drawHeroScene(canvas, cr, cid, tf, t) ||
                    PhoneCallActingRenderer.drawHeroScene(canvas, cr, cid, tf, t) ||
                    MobileExpressionsRenderer.drawHeroScene(canvas, cr, cid, tf, t)
                if (!drawn) {
                    drawLivePhysicsIcon(canvas, slide, zone.centerX(), zone.centerY(), iconR, t, beat)
                }
            }
            detectedPoliticsHero != null -> {
                val pw = (zone.width() * 0.86f).coerceIn(214f, 452f)
                val ph = (zone.height() * 0.90f).coerceIn(126f, 230f)
                val pr = RectF(zone.centerX() - pw * 0.5f, zone.centerY() - ph * 0.5f, zone.centerX() + pw * 0.5f, zone.centerY() + ph * 0.5f)
                val pid = detectedPoliticsHero.id
                val drawn = PoliticsCharactersRenderer.drawHeroScene(canvas, pr, pid, tf, t) ||
                    CorruptCharactersRenderer.drawHeroScene(canvas, pr, pid, tf, t) ||
                    LeaderEthicsRenderer.drawHeroScene(canvas, pr, pid, tf, t) ||
                    PublicRallyRenderer.drawHeroScene(canvas, pr, pid, tf, t) ||
                    PublicInteractionRenderer.drawHeroScene(canvas, pr, pid, tf, t) ||
                    SocialDevelopmentRenderer.drawHeroScene(canvas, pr, pid, tf, t) ||
                    JulyRevolutionRenderer.drawHeroScene(canvas, pr, pid, tf, t) ||
                    PoliticalClashesRenderer.drawHeroScene(canvas, pr, pid, tf, t) ||
                    LegalCasesRenderer.drawHeroScene(canvas, pr, pid, tf, t) ||
                    PoliticalRealitySplitRenderer.drawHeroScene(canvas, pr, pid, tf, t)
                if (!drawn) {
                    drawLivePhysicsIcon(canvas, slide, zone.centerX(), zone.centerY(), iconR, t, beat)
                }
            }
            detectedBrtaHero != null -> {
                val bw = (zone.width() * 0.84f).coerceIn(210f, 448f)
                val bh = (zone.height() * 0.90f).coerceIn(124f, 228f)
                val br = RectF(zone.centerX() - bw * 0.5f, zone.centerY() - bh * 0.5f, zone.centerX() + bw * 0.5f, zone.centerY() + bh * 0.5f)
                val bid = detectedBrtaHero.id
                val drawn = BrtaPortalScreens.drawHeroScreen(canvas, br, bid, tf, progress, t) ||
                    BrtaExamScenes.drawHeroScene(canvas, br, bid, tf, t) ||
                    MandatorySignsRenderer.drawHeroSign(canvas, br, bid, tf, t) ||
                    WarningSignsRenderer.drawHeroSign(canvas, br, bid, tf, t) ||
                    InfoAndLawsRenderer.drawHero(canvas, br, bid, tf, t)
                if (!drawn) {
                    drawLivePhysicsIcon(canvas, slide, zone.centerX(), zone.centerY(), iconR, t, beat)
                }
            }
            detectedFee != null && hasExplicitFee -> {
                val fw = (zone.width() * 0.78f).coerceIn(200f, 420f)
                val fh = (zone.height() * 0.88f).coerceIn(110f, 210f)
                GovtFeeChartRenderer.drawFeeCard(canvas, RectF(zone.centerX() - fw * 0.5f, zone.centerY() - fh * 0.5f, zone.centerX() + fw * 0.5f, zone.centerY() + fh * 0.5f), detectedFee, tf, progress, t)
            }
            detectedTakaNote != null -> {
                val nw = (zone.width() * 0.78f).coerceIn(200f, 430f)
                val nh = (zone.height() * 0.84f).coerceIn(110f, 198f)
                BangladeshTakaNotesRenderer.drawTakaCard(canvas, RectF(zone.centerX() - nw * 0.5f, zone.centerY() - nh * 0.5f, zone.centerX() + nw * 0.5f, zone.centerY() + nh * 0.5f), detectedTakaNote, tf, progress, t)
            }
            detectedVehicle != null -> {
                val vw = (zone.width() * 0.80f).coerceIn(205f, 446f)
                val vh = (zone.height() * 0.90f).coerceIn(120f, 226f)
                BangladeshVehiclesRenderer.drawVehicleCard(canvas, RectF(zone.centerX() - vw * 0.5f, zone.centerY() - vh * 0.5f, zone.centerX() + vw * 0.5f, zone.centerY() + vh * 0.5f), detectedVehicle, tf, progress, t)
            }
            detectedTemplate != null && preferTemplateOverDoc -> {
                val tw = (zone.width() * 0.78f).coerceIn(200f, 440f)
                val th = (zone.height() * 0.90f).coerceIn(120f, 224f)
                BangladeshOriginalTemplateRenderer.drawTemplateCard(canvas, RectF(zone.centerX() - tw * 0.5f, zone.centerY() - th * 0.5f, zone.centerX() + tw * 0.5f, zone.centerY() + th * 0.5f), detectedTemplate, tf, progress, t)
            }
            detectedDocLib != null -> {
                val dw = (zone.width() * 0.78f).coerceIn(200f, 430f)
                val dh = (zone.height() * 0.90f).coerceIn(118f, 220f)
                BangladeshDocumentLibrary.drawDocumentSlide(canvas, RectF(zone.centerX() - dw * 0.5f, zone.centerY() - dh * 0.5f, zone.centerX() + dw * 0.5f, zone.centerY() + dh * 0.5f), detectedDocLib, tf, progress, t)
            }
            detectedTemplate != null -> {
                val tw = (zone.width() * 0.78f).coerceIn(200f, 440f)
                val th = (zone.height() * 0.90f).coerceIn(120f, 224f)
                BangladeshOriginalTemplateRenderer.drawTemplateCard(canvas, RectF(zone.centerX() - tw * 0.5f, zone.centerY() - th * 0.5f, zone.centerX() + tw * 0.5f, zone.centerY() + th * 0.5f), detectedTemplate, tf, progress, t)
            }
            detectedFee != null -> {
                val fw = (zone.width() * 0.78f).coerceIn(200f, 420f)
                val fh = (zone.height() * 0.88f).coerceIn(110f, 210f)
                GovtFeeChartRenderer.drawFeeCard(canvas, RectF(zone.centerX() - fw * 0.5f, zone.centerY() - fh * 0.5f, zone.centerX() + fw * 0.5f, zone.centerY() + fh * 0.5f), detectedFee, tf, progress, t)
            }
            detectedVector != null && detectedVector.score >= 9 -> {
                val vw = (zone.width() * 0.76f).coerceIn(190f, 400f)
                val vh = (zone.height() * 0.86f).coerceIn(110f, 205f)
                BrtaVectorIllustrationEngine.drawIllustration(canvas, RectF(zone.centerX() - vw * 0.5f, zone.centerY() - vh * 0.5f, zone.centerX() + vw * 0.5f, zone.centerY() + vh * 0.5f), detectedVector, tf, progress, t, beat)
            }
            detectedPortal != null -> {
                val pw = (zone.width() * 0.78f).coerceIn(200f, 420f)
                val ph = (zone.height() * 0.88f).coerceIn(110f, 210f)
                GovtPortalUiRenderer.drawPortalSimulation(canvas, RectF(zone.centerX() - pw * 0.5f, zone.centerY() - ph * 0.5f, zone.centerX() + pw * 0.5f, zone.centerY() + ph * 0.5f), detectedPortal, fullContext, tf, progress, t)
            }
            socialPlatform != null -> {
                val cw = (zone.width() * 0.62f).coerceIn(180f, 360f)
                val ch = (zone.height() * 0.84f).coerceIn(92f, 200f)
                val rectCard = RectF(zone.centerX() - cw * 0.5f, zone.centerY() - ch * 0.5f, zone.centerX() + cw * 0.5f, zone.centerY() + ch * 0.5f)
                SocialMediaOverlays.drawSocialPlatformCard(canvas, rectCard, socialPlatform, slide, tf, progress, t)
            }
            paymentBrand != null -> {
                val bw = (zone.width() * 0.60f).coerceIn(180f, 320f)
                val bh = (zone.height() * 0.42f).coerceIn(48f, 88f)
                BangladeshiPaymentBadges.drawBadge(canvas, paymentBrand, zone.centerX(), zone.centerY(), bw, bh, t)
            }
            hasGenericMoney -> {
                BangladeshTakaNotesRenderer.drawTakaFanShowcase(canvas, zone, tf, progress, t)
            }
            detectedGovtScene != null -> {
                BrtaOfficeAndTestFieldPainter.drawGovtSceneLayer(canvas, zone, detectedGovtScene, fullContext, tf, t, beat)
            }
            detectedShop != null -> {
                ShopMarketPainter.drawShopBackdropLayer(canvas, zone, detectedShop, tf, t, beat)
            }
            matchedWorldScene != null && detectedTakaNote == null && detectedVehicle == null && detectedDocLib == null && detectedTemplate == null -> {
                if (isIconOnlyLogoMode) {
                    drewSpecializedHero = false
                    StageMotionExplainerRenderer.drawFullBoxExplainer(
                        canvas = canvas,
                        zone = zone,
                        slide = slide,
                        tf = tf,
                        progress = progress,
                        t = t,
                        beat = beat
                    )
                } else {
                    // Showcase the matched animated World Scene cleanly inside the Card Box with motion accent
                    val ringR = (minDim * 0.28f).coerceIn(38f, 84f)
                    val pulse = 0.94f + 0.08f * sin(t * 2.8f)
                    strokePaint.color = withAlpha(slide.theme.accentPrimaryHex, 95)
                    strokePaint.strokeWidth = 2.4f
                    canvas.drawCircle(zone.centerX(), zone.centerY(), ringR * pulse, strokePaint)
                    strokePaint.color = withAlpha(slide.theme.accentSecondaryHex, 65)
                    canvas.drawCircle(zone.centerX(), zone.centerY(), ringR * 1.24f, strokePaint)
                    if (slide.emoji.isNotBlank()) {
                        emojiPaint.textSize = ringR * 0.95f
                        canvas.drawText(slide.emoji, zone.centerX(), zone.centerY() + emojiPaint.textSize * 0.32f + sin(t * 3.1f) * 5f, emojiPaint)
                    } else if (slide.icon3DKey.isNotBlank()) {
                        drawLivePhysicsIcon(canvas, slide, zone.centerX(), zone.centerY(), ringR * 0.78f, t, beat)
                    }
                }
            }
            else -> {
                if (isIconOnlyLogoMode) {
                    drewSpecializedHero = false
                    StageMotionExplainerRenderer.drawFullBoxExplainer(
                        canvas = canvas,
                        zone = zone,
                        slide = slide,
                        tf = tf,
                        progress = progress,
                        t = t,
                        beat = beat
                    )
                } else {
                    val heroTech = (if (iconHint.isNotBlank()) SmartIconMatcher.matchStrict(iconHint) else null)
                        ?: SmartIconMatcher.matchStrict(fullContext)
                    if (heroTech != null) {
                        PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                            canvas = canvas,
                            icon = heroTech,
                            cx = zone.centerX(),
                            cy = zone.centerY(),
                            boxSize = (iconR * 2.15f).coerceIn(82f, 178f),
                            t = t,
                            beat = beat,
                            showBadgePill = true,
                            phaseOffset = slide.index * 0.3f,
                            badgeTypeface = hindSiliguri ?: tf
                        )
                    } else {
                        drawLivePhysicsIcon(canvas, slide, zone.centerX(), zone.centerY(), iconR, t, beat)
                    }
                }
            }
        }

        // Sync the text-slide's exact matched premium boxed icons across the top edge of specialized cards
        if (isIconOnlyLogoMode && drewSpecializedHero) {
            StageMotionExplainerRenderer.drawDockedIconSyncStrip(
                canvas = canvas,
                zone = zone,
                slide = slide,
                tf = tf,
                progress = progress,
                t = t,
                beat = beat
            )
        }

        // Flanking Force-Visible Motion Icons Cluster (no cartoon human stickman when characters are off!)
        val sideR = (minDim * 0.16f).coerceIn(22f, 44f)
        if (showHumanIconBadge) {
            DynamicMotionWidgets.drawHumanMotionIconBadge(
                canvas, zone.right - sideR - 18f, zone.centerY(), sideR,
                slide.humanMotionIcon, slide.theme.accentPrimaryHex, t, beat
            )
        }
        canvas.restore()
    }

    private fun drawLivePhysicsIcon(
        canvas: Canvas,
        slide: MotionSlide,
        cx: Float,
        cy: Float,
        radius: Float,
        t: Float,
        beat: Float
    ) {
        val entry = EmojiIconDatabase.findIconByKey(slide.icon3DKey)
        val topHex = entry?.badgeTopHex ?: slide.theme.accentPrimaryHex
        val botHex = entry?.badgeBottomHex ?: slide.theme.mastheadBgHex
        val rimHex = entry?.rimHex ?: slide.theme.accentSecondaryHex

        var ox = 0f
        var oy = 0f
        var sx = 1f
        var sy = 1f
        var rot = 0f
        when (slide.animation3D) {
            Animation3DStyle.SPIN_3D_SPARKLE -> {
                sx = 0.55f + 0.45f * abs(cos(t * 2.8f))
                oy = sin(t * 3.5f) * 5f
            }
            Animation3DStyle.GLIDE_FORWARD -> {
                ox = sin(t * 2.6f) * 8f
                val sc = 0.94f + 0.08f * sin(t * 2.6f)
                sx = sc; sy = sc
            }
            Animation3DStyle.PULSE_THROB -> {
                val sc = 0.92f + 0.14f * (abs(sin(t * 5.2f)) * 0.6f + beat * 0.4f)
                sx = sc; sy = sc
            }
            Animation3DStyle.RING_SHAKE -> {
                rot = sin(t * 14f) * 11f
            }
            Animation3DStyle.FLOATING_BOUNCE -> {
                oy = -abs(sin(t * 4.2f)) * 10f
            }
            Animation3DStyle.PERSPECTIVE_WOBBLE -> {
                rot = sin(t * 3.8f) * 8f
                sx = 0.94f + 0.08f * cos(t * 3.8f)
            }
        }
        canvas.save()
        canvas.translate(cx + ox, cy + oy)
        canvas.rotate(rot)
        canvas.scale(sx, sy)
        PremiumIcons3D.drawIconTile(
            canvas = canvas,
            type = entry?.baseIcon ?: slide.icon3D,
            badgeTopHex = topHex,
            badgeBottomHex = botHex,
            rimHex = rimHex,
            cx = 0f,
            cy = 0f,
            radius = radius,
            timeSec = t,
            beatLevel = beat
        )
        canvas.restore()
    }

    private fun renderTextWithOptionalBrandLogo(
        canvas: Canvas,
        zone: RectF,
        brandKey: String,
        isPortrait: Boolean,
        tailPointLeft: Boolean,
        hasCharacter: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        if (brandKey.isNotBlank()) {
            val logoR = (min(zone.width(), zone.height()) * if (hasCharacter) 0.068f else 0.055f).coerceIn(20f, 38f)
            SocialBrandIcons.drawBrandLogoByKey(
                canvas = canvas,
                key = brandKey,
                cx = zone.centerX(),
                cy = zone.top + logoR + 4f,
                radius = logoR
            )
            val cardZone = RectF(zone.left, zone.top + logoR * 2f + 16f, zone.right, zone.bottom)
            canvas.save()
            canvas.clipRect(cardZone)
            renderTextZone(
                canvas = canvas, zone = cardZone, isPortrait = isPortrait,
                tailPointLeft = tailPointLeft, slide = slide,
                progress = progress, t = t, beat = beat
            )
            canvas.restore()
        } else {
            canvas.save()
            canvas.clipRect(zone)
            renderTextZone(
                canvas = canvas, zone = zone, isPortrait = isPortrait,
                tailPointLeft = tailPointLeft, slide = slide,
                progress = progress, t = t, beat = beat
            )
            canvas.restore()
        }
    }

    private fun drawSoloCharacterInZone(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        globalTimeSec: Float,
        beatLevel: Float,
        onPhoneCall: Boolean = false
    ) {
        canvas.save()
        canvas.clipRect(zone)

        val framingScale = when (slide.cameraFraming) {
            CameraFraming.WIDE -> 0.86f
            CameraFraming.MEDIUM -> 1.0f
            CameraFraming.CLOSE_UP -> 1.18f
            CameraFraming.OVER_SHOULDER -> 1.04f
        }
        val livePose = if (slide.isPoseManual) slide.pose
            else CharacterActionDetector.detectPose(slide.text, slide.settingDetails, slide.pose)
        val isMoving = slide.isWalking || CharacterActionDetector.isWalkingOrMoving(livePose)
        val speed = if (livePose == CharacterPose.RUNNING) 3.2f else 1.65f
        val walkSpan = (zone.width() * 0.24f).coerceAtLeast(18f)
        val walkOffsetX = if (isMoving) sin(globalTimeSec * speed) * walkSpan else 0f

        val baseCx = if (onPhoneCall && slide.layoutType != SlideLayoutType.PHONE_CALL_OVERLAY) {
            zone.left + zone.width() * 0.34f
        } else {
            zone.centerX()
        }
        val charCx = baseCx + walkOffsetX
        val charHLimit = (zone.height() * 0.94f * framingScale).coerceAtMost(zone.height() * 0.98f)
        val charWLimit = zone.width() * 1.15f * framingScale
        val charSize = min(charWLimit, charHLimit).coerceAtLeast(116f)
        val floorY = zone.bottom - 8f
        val charCy = if (slide.cameraFraming == CameraFraming.CLOSE_UP) {
            floorY - charSize * 0.40f
        } else {
            floorY - charSize * 0.46f
        }

        // Ground shadow anchoring character directly to the scene/environment floor
        paint.color = Color.argb(72, 15, 23, 42)
        rect.set(charCx - charSize * 0.28f, floorY - 8f, charCx + charSize * 0.28f, floorY + 8f)
        canvas.drawOval(rect, paint)

        // Subtle Active Speaker spotlight halo beneath feet on the ground
        SceneActingEffectsRenderer.drawActiveSpeakerSpotlight(canvas, charCx, floorY, charSize, beatLevel, globalTimeSec)
        val speakerZoom = 1.04f + (beatLevel * 0.025f).coerceAtMost(0.03f)
        canvas.save()
        canvas.scale(speakerZoom, speakerZoom, charCx, floorY)

        // Walking/running characters turn naturally toward their direction of travel
        val facingLeft = if (isMoving) {
            cos(globalTimeSec * speed) < 0f
        } else {
            slide.index % 2 == 1
        }
        val resolvedPropKey = slide.propKey.ifBlank {
            PropsCatalog.matchProps("${slide.settingDetails} ${slide.text}", 1).firstOrNull()?.key.orEmpty()
        }
        BangladeshiCharacters.drawCharacter(
            canvas = canvas,
            scene = slide.characterScene,
            cx = charCx,
            cy = charCy,
            size = charSize,
            t = globalTimeSec,
            beat = beatLevel,
            expression = slide.characterExpression,
            isWalking = isMoving,
            roleId = slide.characterRoleId,
            facingLeft = facingLeft,
            pose = livePose,
            isSpeaking = true,
            onPhoneCall = onPhoneCall,
            heldPropKey = resolvedPropKey
        )
        canvas.restore()
        canvas.restore()
    }

    /**
     * Dispatches every slide layout strictly inside the dedicated non-overlapping textZone RectF.
     */
    private fun renderTextZone(
        canvas: Canvas,
        zone: RectF,
        isPortrait: Boolean,
        tailPointLeft: Boolean,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        beat: Float
    ) {
        val tf = typefaceFor(slide.fontStyle)
        val innerGap = (zone.height() * 0.03f).coerceIn(12f, 22f)

        when (slide.layoutType) {
            SlideLayoutType.STEP_CARDS -> drawStepCardsInZone(canvas, zone, isPortrait, tailPointLeft, slide, progress, t, beat)
            SlideLayoutType.COMPARISON_CHECKLIST -> drawComparisonInZone(canvas, zone, isPortrait, tailPointLeft, slide, progress)
            SlideLayoutType.DATA_PROGRESS_STATS -> {
                val headRect = RectF(zone.left, zone.top, zone.right, zone.top + zone.height() * 0.48f)
                val statRect = RectF(zone.left, headRect.bottom + innerGap, zone.right, zone.bottom)
                drawSpeechBubbleCard(canvas, headRect, isPortrait, true, slide, progress, t, tailPointLeft, beat)
                DynamicMotionWidgets.drawDataProgressPanel(canvas, statRect, slide, tf, progress, t)
            }
            SlideLayoutType.STAGGERED_GRID_INFO -> {
                val headRect = RectF(zone.left, zone.top, zone.right, zone.top + zone.height() * 0.46f)
                val gridRect = RectF(zone.left, headRect.bottom + innerGap, zone.right, zone.bottom)
                drawSpeechBubbleCard(canvas, headRect, isPortrait, true, slide, progress, t, tailPointLeft, beat)
                DynamicMotionWidgets.drawStaggeredGridPanel(canvas, gridRect, slide, tf, progress)
            }
            SlideLayoutType.PHONE_CALL_OVERLAY -> {
                val phoneH = zone.height() * 0.42f
                val phoneW = (phoneH * 0.56f).coerceAtMost(zone.width() * 0.72f)
                DynamicMotionWidgets.drawPhoneCallMockup(canvas, zone.centerX(), zone.top + phoneH * 0.5f, phoneW, phoneH, slide, tf, t, beat)
                val cardRect = RectF(zone.left, zone.top + phoneH + innerGap, zone.right, zone.bottom)
                drawSpeechBubbleCard(canvas, cardRect, isPortrait, true, slide, progress, t, tailPointLeft, beat)
            }
            SlideLayoutType.PHONE_FORM_TYPING -> {
                val phoneH = zone.height() * 0.46f
                val bankApp = MobileBankingPhoneRenderer.detectApp(
                    "${slide.settingDetails} ${slide.text}",
                    slide.paymentBrandKey.ifBlank { slide.brandLogoKey }
                )
                if (bankApp != null) {
                    val pr = RectF(zone.centerX() - phoneH * 0.34f, zone.top, zone.centerX() + phoneH * 0.34f, zone.top + phoneH)
                    MobileBankingPhoneRenderer.drawLivePhoneFrame(canvas, pr, bankApp, tf, progress, t, drawOuterGlow = false)
                } else {
                    val phoneW = (phoneH * 0.62f).coerceAtMost(zone.width() * 0.78f)
                    DynamicMotionWidgets.drawPhoneFormMockup(canvas, zone.centerX(), zone.top + phoneH * 0.5f, phoneW, phoneH, slide, tf, progress)
                }
                val cardRect = RectF(zone.left, zone.top + phoneH + innerGap, zone.right, zone.bottom)
                drawSpeechBubbleCard(canvas, cardRect, isPortrait, true, slide, progress, t, tailPointLeft, beat)
            }
            SlideLayoutType.MAP_LOCATION_PIN -> {
                val mapRect = RectF(zone.left, zone.top, zone.right, zone.top + zone.height() * 0.44f)
                val cardRect = RectF(zone.left, mapRect.bottom + innerGap, zone.right, zone.bottom)
                DynamicMotionWidgets.drawMapLocationPanel(canvas, mapRect, slide, tf, progress, t)
                drawSpeechBubbleCard(canvas, cardRect, isPortrait, true, slide, progress, t, tailPointLeft, beat)
            }
            SlideLayoutType.ABSTRACT_KINETIC -> {
                canvas.save()
                canvas.translate(zone.left, zone.top)
                DynamicMotionWidgets.drawAbstractKineticOrbits(
                    canvas, zone.width(), zone.height(),
                    slide.theme.accentPrimaryHex, slide.theme.accentSecondaryHex, t, beat
                )
                canvas.restore()
                drawSpeechBubbleCard(canvas, zone, isPortrait, true, slide, progress, t, tailPointLeft, beat)
            }
            SlideLayoutType.CHARACTER_SPEECH, SlideLayoutType.HERO_3D_SPOTLIGHT -> {
                drawSpeechBubbleCard(canvas, zone, isPortrait, true, slide, progress, t, tailPointLeft, beat)
            }
        }
    }

    private fun applyTwistTransition(canvas: Canvas, w: Float, h: Float, style: TransitionStyle, progress: Float) {
        val fadeKeep = MotionTemplateRenderer.applyTransition(canvas, w, h, style, progress)
        if (fadeKeep < 0.995f) {
            val veilAlpha = ((1f - fadeKeep).coerceIn(0f, 1f) * 235f).toInt()
            paint.color = Color.argb(veilAlpha, 6, 12, 22)
            canvas.drawRect(0f, 0f, w, h, paint)
        }
    }

    /**
     * Numbered Step Cards rendered strictly inside the dedicated textZone RectF.
     */
    private fun drawStepCardsInZone(
        canvas: Canvas, area: RectF, isPortrait: Boolean, tailPointLeft: Boolean,
        slide: MotionSlide, progress: Float, t: Float, beat: Float
    ) {
        val theme = slide.theme
        val headRect = RectF(area.left, area.top, area.right, area.top + area.height() * 0.44f)
        drawSpeechBubbleCard(canvas, headRect, isPortrait, true, slide, progress, t, tailPointLeft, beat)

        val stepsTop = headRect.bottom + 14f
        val stepsAvailH = (area.bottom - stepsTop).coerceAtLeast(100f)
        val gap = 10f
        val rowH = ((stepsAvailH - gap * 2f) / 3f).coerceAtLeast(28f)

        val stepLabels = listOf(
            Triple(slide.stepNumberLabel, slide.statusPillLabel, slide.statusPillColorHex),
            Triple(toBengaliDigits(slide.index + 2), "অফিসে", 0xFFF59E0B.toInt()),
            Triple(toBengaliDigits(slide.index + 3), "বাধ্যতামূলক", 0xFFE63946.toInt())
        )
        val stepTexts = listOf(
            "প্রয়োজনীয় তথ্য ও নম্বর যাচাই করুন",
            "নির্ধারিত ফর্ম সঠিকভাবে পূরণ করুন",
            "চূড়ান্ত নিশ্চিতকরণ মেসেজ সংরক্ষণ করুন"
        )
        val iconEntry = EmojiIconDatabase.findIconByKey(slide.icon3DKey)

        val stepPalettes = arrayOf(
            intArrayOf(0xFF0F3D8A.toInt(), 0xFF1E40AF.toInt(), 0xFF38BDF8.toInt()),
            intArrayOf(0xFF065F46.toInt(), 0xFF047857.toInt(), 0xFF34D399.toInt()),
            intArrayOf(0xFF5B21B6.toInt(), 0xFF7E22CE.toInt(), 0xFFC084FC.toInt())
        )
        for (i in 0..2) {
            val enterT = ((progress - i * 0.10f) / 0.25f).coerceIn(0f, 1f)
            val eased = 1f - (1f - enterT) * (1f - enterT)
            val shiftX = (1f - eased) * 42f
            val alpha = (eased * 255f).toInt().coerceIn(0, 255)
            val rowTop = stepsTop + i * (rowH + gap)
            val rowRect = RectF(area.left + shiftX, rowTop, area.right + shiftX, rowTop + rowH)
            val pal = stepPalettes[(i + slide.index) % stepPalettes.size]

            paint.color = Color.argb((alpha * 0.34f).toInt(), 0, 0, 0)
            rect.set(rowRect.left + 3f, rowRect.top + 5f, rowRect.right + 3f, rowRect.bottom + 5f)
            canvas.drawRoundRect(rect, 18f, 18f, paint)

            paint.shader = LinearGradient(
                rowRect.left, rowRect.top, rowRect.right, rowRect.bottom,
                intArrayOf(withAlpha(pal[0], alpha), withAlpha(pal[1], alpha)),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(rowRect, 18f, 18f, paint)
            paint.shader = null
            strokePaint.color = withAlpha(pal[2], alpha)
            strokePaint.strokeWidth = 3f
            canvas.drawRoundRect(rowRect, 18f, 18f, strokePaint)

            val badgeR = min(rowH * 0.30f, 26f)
            val badgeCx = rowRect.left + badgeR + 12f
            val badgeCy = rowRect.centerY()
            val (numStr, pillStr, pillColor) = stepLabels[i]
            paint.color = withAlpha(if (i == 0) 0xFF9B1FE8.toInt() else pillColor, alpha)
            canvas.drawCircle(badgeCx, badgeCy, badgeR, paint)
            paint.color = Color.argb(alpha, 255, 255, 255)
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = hindSiliguri ?: Typeface.SANS_SERIF
            paint.isFakeBoldText = true
            paint.textSize = badgeR * 1.05f
            canvas.drawText(numStr, badgeCx, badgeCy + badgeR * 0.35f, paint)

            val tileR = min(rowH * 0.25f, 22f)
            val tileCx = badgeCx + badgeR + tileR + 8f
            if (alpha > 40) {
                PremiumIcons3D.drawIconTile(
                    canvas = canvas,
                    type = if (i == 0) slide.icon3D else iconEntry?.baseIcon ?: slide.icon3D,
                    badgeTopHex = if (i == 0) (iconEntry?.badgeTopHex ?: 0xFFC084FC.toInt()) else pillColor,
                    badgeBottomHex = if (i == 0) (iconEntry?.badgeBottomHex ?: 0xFF7C3AED.toInt()) else 0xFF14112B.toInt(),
                    rimHex = 0xFFFFFFFF.toInt(),
                    cx = tileCx, cy = badgeCy, radius = tileR, timeSec = t + i, beatLevel = beat
                )
            }

            paint.textSize = min(rowH * 0.22f, 18f)
            val pw = (paint.measureText(pillStr) + 22f).coerceAtMost(rowRect.width() * 0.28f)
            val ph = min(rowH * 0.48f, 36f)
            rect.set(rowRect.right - pw - 10f, badgeCy - ph / 2f, rowRect.right - 10f, badgeCy + ph / 2f)
            paint.color = withAlpha(pillColor, alpha)
            canvas.drawRoundRect(rect, ph / 2f, ph / 2f, paint)
            paint.color = Color.argb(alpha, 255, 255, 255)
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(pillStr, rect.centerX(), rect.centerY() + paint.textSize * 0.35f, paint)

            paint.color = Color.argb(alpha, 255, 255, 255)
            paint.textAlign = Paint.Align.LEFT
            paint.typeface = typefaceFor(slide.fontStyle)
            paint.textSize = min(rowH * 0.25f, 22f)
            val textX = tileCx + tileR + 10f
            val maxTextW = (rect.left - textX - 8f).coerceAtLeast(48f)
            val labelText = android.text.TextUtils.ellipsize(
                stepTexts[i], TextPaint(paint), maxTextW, android.text.TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(labelText, textX, badgeCy + paint.textSize * 0.32f, paint)
        }
    }

    /**
     * Split Comparison & Checklist panels rendered strictly inside the dedicated textZone RectF.
     */
    private fun drawComparisonInZone(
        canvas: Canvas, area: RectF, isPortrait: Boolean, tailPointLeft: Boolean,
        slide: MotionSlide, progress: Float
    ) {
        val theme = slide.theme
        val headRect = RectF(area.left, area.top, area.right, area.top + area.height() * 0.46f)
        drawSpeechBubbleCard(canvas, headRect, isPortrait, true, slide, progress, 0f, tailPointLeft)

        val panelsTop = headRect.bottom + 14f
        val panelsH = (area.bottom - panelsTop).coerceAtLeast(80f)
        val colGap = 12f
        val halfW = (area.width() - colGap) / 2f

        val leftRect = RectF(area.left, panelsTop, area.left + halfW, panelsTop + panelsH)
        drawChecklistBox(
            canvas = canvas, box = leftRect, title = "সঠিক নিয়ম", isPositive = true,
            items = listOf("ক • আসল NID", "খ • সঠিক তথ্য"),
            alpha = (progress * 3f).coerceIn(0f, 1f), themeIsDark = theme.isDark,
            cardBg = theme.cardBgHex, ink = theme.inkColorHex
        )

        val rightRect = RectF(area.left + halfW + colGap, panelsTop, area.right, panelsTop + panelsH)
        drawChecklistBox(
            canvas = canvas, box = rightRect, title = "ভুল / নিষেধ", isPositive = false,
            items = listOf("গ • ভুয়া লিংক", "ঘ • OTP/PIN"),
            alpha = ((progress - 0.12f) * 3f).coerceIn(0f, 1f), themeIsDark = theme.isDark,
            cardBg = theme.cardBgHex, ink = theme.inkColorHex
        )
    }

    private fun drawChecklistBox(
        canvas: Canvas, box: RectF, title: String, isPositive: Boolean,
        items: List<String>, alpha: Float, themeIsDark: Boolean, cardBg: Int, ink: Int
    ) {
        val a = (alpha * 255f).toInt().coerceIn(0, 255)
        val accent = if (isPositive) 0xFF10B981.toInt() else 0xFFE63946.toInt()
        val symbol = if (isPositive) "✔" else "✖"

        paint.color = withAlpha(cardBg, a)
        canvas.drawRoundRect(box, 22f, 22f, paint)
        strokePaint.color = withAlpha(accent, a)
        strokePaint.strokeWidth = 4f
        canvas.drawRoundRect(box, 22f, 22f, strokePaint)

        // Top colored strip
        val hdrH = box.height() * 0.24f
        paint.color = withAlpha(accent, a)
        rect.set(box.left, box.top, box.right, box.top + hdrH)
        canvas.drawRoundRect(rect, 20f, 20f, paint)
        paint.color = Color.argb(a, 255, 255, 255)
        paint.typeface = hindSiliguri ?: Typeface.SANS_SERIF
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = min(hdrH * 0.44f, 26f)
        canvas.drawText("$symbol  $title", box.centerX(), rect.centerY() + paint.textSize * 0.34f, paint)

        // Items with Bengali circular option badges (ক, খ, গ, ঘ)
        items.forEachIndexed { idx, line ->
            val y = box.top + hdrH + (idx + 0.58f) * ((box.height() - hdrH) / items.size)
            paint.color = withAlpha(if (themeIsDark) 0xFF1E293B.toInt() else accent, (a * 0.16f).toInt())
            rect.set(box.left + 12f, y - 24f, box.right - 12f, y + 24f)
            canvas.drawRoundRect(rect, 12f, 12f, paint)
            paint.color = withAlpha(ink, a)
            paint.textAlign = Paint.Align.LEFT
            paint.textSize = min(box.width() * 0.095f, 22f)
            val txt = android.text.TextUtils.ellipsize(line, TextPaint(paint), rect.width() - 24f, android.text.TextUtils.TruncateAt.END).toString()
            canvas.drawText(txt, rect.left + 12f, y + paint.textSize * 0.32f, paint)
        }
    }

    private fun drawFloatingTakaCoins(canvas: Canvas, w: Float, h: Float, t: Float, seed: Int) {
        val count = 7
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        for (i in 0 until count) {
            val x = w * ((i * 0.16f + 0.08f + sin(t * 0.8f + i + seed) * 0.04f) % 1f)
            val y = (h * ((i * 0.19f + t * 0.06f) % 1.08f)) - 30f
            val r = min(w, h) * (0.025f + (i % 3) * 0.008f)
            val spinScaleX = 0.35f + 0.65f * abs(cos(t * 2.5f + i))

            canvas.save()
            canvas.translate(x, y)
            canvas.scale(spinScaleX, 1f)
            paint.color = 0xAAFAC415.toInt()
            canvas.drawCircle(0f, 0f, r, paint)
            strokePaint.color = 0xCCFFFBEB.toInt()
            strokePaint.strokeWidth = 2f
            canvas.drawCircle(0f, 0f, r * 0.85f, strokePaint)
            paint.color = 0xFF78350F.toInt()
            paint.textSize = r * 1.25f
            canvas.drawText("৳", 0f, r * 0.42f, paint)
            canvas.restore()
        }
    }

    private fun drawFloatingConfetti(canvas: Canvas, w: Float, h: Float, t: Float, seed: Int) {
        val colors = intArrayOf(0xFF9B1FE8.toInt(), 0xFF10B981.toInt(), 0xFFF97316.toInt(), 0xFFE63946.toInt(), 0xFFFDE047.toInt())
        for (i in 0 until 16) {
            val x = w * ((i * 0.093f + sin(t * 1.2f + i + seed) * 0.03f) % 1f)
            val y = (h * ((i * 0.13f + t * 0.08f) % 1.05f)) - 15f
            canvas.save()
            canvas.translate(x, y)
            canvas.rotate(t * 70f + i * 35f)
            paint.color = withAlpha(colors[i % colors.size], 190)
            rect.set(-7f, -4f, 7f, 4f)
            canvas.drawRoundRect(rect, 2f, 2f, paint)
            canvas.restore()
        }
    }

    /**
     * Splits slide text into 2–4 natural phrases/clauses WITHOUT ever breaking Bengali conjuncts!
     */
    private fun splitIntoPhraseBoxes(rawText: String): List<String> {
        val cleaned = rawText.trim().ifBlank { "স্ক্রিপ্ট বক্সে লেখা পেস্ট করে শুরু করুন।" }
        val clauseParts = cleaned
            .split(Regex("(?<=[।!?,;—\\n])|\\s+এবং\\s+|\\s+কিন্তু\\s+|\\s+অথবা\\s+"))
            .map { it.trim().trimEnd(',', ';') }
            .filter { it.isNotEmpty() }

        if (clauseParts.size in 2..4) return clauseParts
        if (clauseParts.size > 4) {
            val merged = mutableListOf<String>()
            val step = (clauseParts.size + 3) / 4
            var i = 0
            while (i < clauseParts.size) {
                merged.add(clauseParts.subList(i, (i + step).coerceAtMost(clauseParts.size)).joinToString(" "))
                i += step
            }
            return merged.take(4)
        }

        // Single sentence without punctuation: split cleanly by intact words into 2–3 vibrant boxes
        val words = cleaned.split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.size <= 3) return listOf(cleaned)
        val bucketCount = when {
            words.size >= 10 -> 3
            words.size >= 4 -> 2
            else -> 1
        }
        val perBucket = (words.size + bucketCount - 1) / bucketCount
        return words.chunked(perBucket).map { it.joinToString(" ") }.take(4)
    }

    private fun drawSpeechBubbleCard(
        canvas: Canvas, cardRect: RectF, isPortrait: Boolean,
        hasCharacter: Boolean, slide: MotionSlide, progress: Float, t: Float = 0f,
        tailPointLeft: Boolean = true, beat: Float = 0f
    ) {
        val phrases = FactCheckEngine.splitPhrasesForVerdict(slide.text)
        val phraseVerdicts = FactCheckEngine.detectPhraseVerdicts(phrases, slide.factCheckOverride)
        val count = phrases.size.coerceAtLeast(1)
        val gap = if (isPortrait) 16f else 12f
        val totalGap = gap * (count - 1)
        val boxH = ((cardRect.height() - totalGap) / count).coerceAtLeast(46f)


        val tf = typefaceFor(slide.fontStyle)
        val usedIconKeys = mutableSetOf<String>()
        var prevDesignOrd: Int? = null

        phrases.forEachIndexed { idx, phrase ->
            val topY = cardRect.top + idx * (boxH + gap)
            val bottomY = (topY + boxH).coerceAtMost(cardRect.bottom)
            val insetL = if (idx % 2 == 1 && count >= 2) cardRect.width() * 0.025f else 0f
            val insetR = if (idx % 2 == 0 && count >= 2) cardRect.width() * 0.025f else 0f
            val bRect = RectF(cardRect.left + insetL, topY, cardRect.right - insetR, bottomY)

            // 12 distinct rotating card designs (NEVER repeating on consecutive slides or boxes!)
            val design = BengaliGraphemeHelper.resolveCardDesign(slide.index + idx, prevDesignOrd)
            prevDesignOrd = design.ordinal

            // Sequential multi-directional entrance synced deterministically to progress (Pause/Seek safe)
            val staggerDelay = idx * 0.14f
            val rawEnter = ((progress - staggerDelay) / 0.30f).coerceIn(0f, 1f)
            val eased = DynamicMotionWidgets.easeOutCubic(rawEnter)
            val bounce = DynamicMotionWidgets.easeOutBack(rawEnter)
            val alpha = (218 + (eased * 37f).toInt()).coerceIn(218, 255)

            var tx = 0f
            var ty = 0f
            var sx = 1f
            var sy = 1f
            var rot = 0f
            when (design.enterKind) {
                com.example.graphics.CardEnterKind.SLIDE_LEFT -> {
                    tx = -(1f - bounce) * (bRect.width() * 0.48f); rot = -(1f - eased) * 3.5f
                }
                com.example.graphics.CardEnterKind.SLIDE_RIGHT -> {
                    tx = (1f - bounce) * (bRect.width() * 0.48f); rot = (1f - eased) * 3.5f
                }
                com.example.graphics.CardEnterKind.DROP_BOUNCE -> {
                    ty = -(1f - bounce) * (bRect.height() * 0.65f)
                }
                com.example.graphics.CardEnterKind.SCALE_POP -> {
                    val sc = 0.80f + 0.20f * bounce; sx = sc; sy = sc
                }
                com.example.graphics.CardEnterKind.RISE_SPRING -> {
                    ty = (1f - bounce) * (bRect.height() * 0.65f)
                }
                com.example.graphics.CardEnterKind.FLIP_TILT -> {
                    sy = 0.62f + 0.38f * bounce; rot = (1f - eased) * 4.5f
                }
                com.example.graphics.CardEnterKind.CURTAIN_WIPE -> {
                    sx = 0.35f + 0.65f * eased
                }
                com.example.graphics.CardEnterKind.SHIMMER_SWEEP -> {
                    ty = (1f - eased) * 26f
                }
                com.example.graphics.CardEnterKind.STAMP_SETTLE -> {
                    val sc = 1.14f - 0.14f * eased; sx = sc; sy = sc
                }
                com.example.graphics.CardEnterKind.ELASTIC_ZOOM -> {
                    val sc = 0.86f + 0.14f * bounce; sx = sc; sy = sc; rot = -(1f - eased) * 2.2f
                }
                com.example.graphics.CardEnterKind.FADE_GLIDE -> {
                    ty = (1f - eased) * 28f
                }
                com.example.graphics.CardEnterKind.SLIDE_UP_BOUNCE -> {
                    ty = (1f - bounce) * (bRect.height() * 0.72f); sx = 0.94f + 0.06f * eased
                }
            }

            canvas.save()
            canvas.translate(tx, ty)
            canvas.rotate(rot, bRect.centerX(), bRect.centerY())
            canvas.scale(sx, sy, bRect.centerX(), bRect.centerY())

            val corner = min(bRect.height() * design.cornerFactor, 28f)

            // Optional speech-bubble tail pointing toward the adjacent stage
            if (idx == 0 && hasCharacter && slide.theme.isSpeechBubble) {
                path.reset()
                val tipY = bRect.centerY()
                if (tailPointLeft) {
                    path.moveTo(bRect.left + 4f, tipY - 14f)
                    path.lineTo(bRect.left - 16f, tipY)
                    path.lineTo(bRect.left + 4f, tipY + 14f)
                } else {
                    path.moveTo(bRect.right - 4f, tipY - 14f)
                    path.lineTo(bRect.right + 16f, tipY)
                    path.lineTo(bRect.right - 4f, tipY + 14f)
                }
                path.close()
                paint.color = withAlpha(design.bgStartHex, alpha)
                canvas.drawPath(path, paint)
                strokePaint.color = withAlpha(design.borderHex, alpha)
                strokePaint.strokeWidth = 3f
                canvas.drawPath(path, strokePaint)
            }

            // Distinct premium card surface (gradient + unique border geometry + specular/glow)
            PremiumMotionEnhancements.drawStyledCardSurface(canvas, bRect, design, alpha, t)

            // Determine verdict BEFORE icon matching so Right/Wrong phrases align with their badge!
            val verdict = phraseVerdicts.getOrElse(idx) { VerdictType.NONE }
            val hasVerdictBorder = verdict != VerdictType.NONE

            // Active phrase index synced to audio/slide progress
            val activePhraseIdx = (progress * count).toInt().coerceIn(0, count - 1)
            val isActivePhrase = idx == activePhraseIdx
            val isAlreadySpoken = idx < activePhraseIdx
            val phraseStartProg = idx.toFloat() / count
            val phraseLocalProg = ((progress - phraseStartProg) * count).coerceIn(0f, 1f)

            // ORIGINAL BRAND LOGO FIRST -> STRICT SEMANTIC ICON SECOND:
            // When script text names a real company/app/AI/payment brand, ALWAYS show its exact original logo!
            val userIconHint = slide.icons.getOrNull(idx)?.trim().orEmpty()
            val explicitSlideBrandHint = if (idx == 0) {
                slide.brandLogoKey.ifBlank { slide.socialPlatformKey.ifBlank { slide.paymentBrandKey } }
            } else ""
            val matchedBrandLogo: ResolvedIcon? = ExactLogoResolver.matchStrictBrandOnly(phrase, userIconHint)
                ?: if (explicitSlideBrandHint.isNotBlank()) ExactLogoResolver.matchStrictBrandOnly("", explicitSlideBrandHint) else null
            val matchedProduct = if (matchedBrandLogo == null) {
                ProductCatalog.matchProductsForCard(phrase, maxResults = 1).firstOrNull()
                    ?: if (userIconHint.isNotEmpty()) ProductCatalog.matchProductsForCard(userIconHint, maxResults = 1).firstOrNull() else null
            } else null
            val matchedIcon: MatchedIcon? = if (matchedBrandLogo == null && matchedProduct == null) {
                when {
                    userIconHint.isNotEmpty() -> SmartIconMatcher.matchStrict(userIconHint)
                    verdict == VerdictType.RIGHT -> MatchedIcon.Universal(UniversalIconCatalog.get(UniversalIconId.DAY_CHECK_RIGHT))
                    verdict == VerdictType.WRONG -> MatchedIcon.Universal(UniversalIconCatalog.get(UniversalIconId.DAY_CROSS_WRONG))
                    else -> SmartIconMatcher.matchStrict(phrase)
                }
            } else null
            val showIconBox = matchedBrandLogo != null || matchedProduct != null || matchedIcon != null
            val iconBoxSize = if (showIconBox) min(bRect.height() * 0.78f, bRect.width() * 0.22f).coerceIn(40f, 110f) else 0f
            val iconTextGap = if (showIconBox) (bRect.width() * 0.028f).coerceIn(10f, 20f) else 0f
            val sidePad = (bRect.width() * 0.042f).coerceAtLeast(14f)

            val contentLeftPad: Float
            val contentRightPad: Float
            if (showIconBox) {
                val iconCx: Float
                if (design.iconOnRight && !hasVerdictBorder) {
                    iconCx = bRect.right - sidePad - iconBoxSize * 0.5f
                    contentLeftPad = sidePad
                    contentRightPad = sidePad + iconBoxSize + iconTextGap
                } else {
                    iconCx = bRect.left + sidePad + iconBoxSize * 0.5f
                    contentLeftPad = sidePad + iconBoxSize + iconTextGap
                    contentRightPad = sidePad
                }
                val iconCy = bRect.centerY()
                if (matchedBrandLogo != null) {
                    usedIconKeys.add(matchedBrandLogo.key)
                    ExactLogoResolver.drawResolvedIcon(
                        canvas = canvas,
                        icon = matchedBrandLogo,
                        cx = iconCx,
                        cy = iconCy,
                        size = iconBoxSize * 0.94f,
                        tf = hindSiliguri ?: tf,
                        drawTileBg = true,
                        t = t
                    )
                } else if (matchedProduct != null) {
                    usedIconKeys.add("product_${matchedProduct.key}")
                    val iconHalf = iconBoxSize * 0.5f
                    rect.set(iconCx - iconHalf, iconCy - iconHalf, iconCx + iconHalf, iconCy + iconHalf)
                    paint.shader = null
                    paint.color = Color.argb((alpha * 0.96f).toInt().coerceIn(0, 255), 255, 255, 255)
                    canvas.drawRoundRect(rect, iconBoxSize * 0.24f, iconBoxSize * 0.24f, paint)
                    strokePaint.color = withAlpha(matchedProduct.primaryHex, (alpha * 0.85f).toInt())
                    strokePaint.strokeWidth = 2.4f
                    canvas.drawRoundRect(rect, iconBoxSize * 0.24f, iconBoxSize * 0.24f, strokePaint)

                    ProductItemIllustrations.drawProduct(
                        canvas = canvas,
                        item = matchedProduct,
                        cx = iconCx,
                        cy = iconCy,
                        size = iconBoxSize * 0.84f,
                        tf = hindSiliguri ?: tf,
                        t = t
                    )
                } else if (matchedIcon != null) {
                    usedIconKeys.add(matchedIcon.key)
                    val iconHalf = iconBoxSize * 0.5f
                    rect.set(iconCx - iconHalf, iconCy - iconHalf, iconCx + iconHalf, iconCy + iconHalf)
                    paint.shader = null
                    paint.color = if (design.isLightBg) withAlpha(design.borderHex, (alpha * 0.14f).toInt()) else Color.argb((alpha * 0.55f).toInt(), 2, 6, 23)
                    canvas.drawRoundRect(rect, iconBoxSize * 0.24f, iconBoxSize * 0.24f, paint)
                    strokePaint.color = withAlpha(design.accentHex, (alpha * 0.9f).toInt())
                    strokePaint.strokeWidth = 2.4f
                    canvas.drawRoundRect(rect, iconBoxSize * 0.24f, iconBoxSize * 0.24f, strokePaint)

                    PremiumTechIconBoxRenderer.drawMatchedBoxedIcon(
                        canvas = canvas,
                        icon = matchedIcon,
                        cx = iconCx,
                        cy = iconCy,
                        boxSize = iconBoxSize * 0.86f,
                        t = t,
                        beat = if (isActivePhrase) maxOf(beat, 0.55f) else beat,
                        showBadgePill = false,
                        phaseOffset = idx * 0.65f + slide.index * 0.4f,
                        badgeTypeface = hindSiliguri ?: tf
                    )
                }
            } else {
                contentLeftPad = sidePad
                contentRightPad = sidePad
            }

            // Highlight rim glow on the currently spoken phrase box
            if (isActivePhrase && !hasVerdictBorder && count >= 2) {
                strokePaint.color = withAlpha(0xFFFDE047.toInt(), (195 + 55 * sin(t * 7f)).toInt())
                strokePaint.strokeWidth = 4.6f
                canvas.drawRoundRect(bRect, corner, corner, strokePaint)
            }

            // Automatic Right/Wrong Fact-Check Visual Styling (Green Tick / Red Cross per box!)
            if (hasVerdictBorder) {
                val isRight = verdict == VerdictType.RIGHT
                val vColor = if (isRight) 0xFF00E676.toInt() else 0xFFFF2A2A.toInt()
                val glowPulse = 0.65f + 0.35f * sin(t * (if (isRight) 5.5f else 9.0f) + idx)
                strokePaint.color = withAlpha(vColor, (185 + glowPulse * 70).toInt())
                strokePaint.strokeWidth = 5.5f + glowPulse * 2.0f
                canvas.drawRoundRect(bRect, corner, corner, strokePaint)

                val tagText = if (isRight) "✓ সঠিক" else "✕ ভুল"
                paint.typeface = hindSiliguri ?: Typeface.SANS_SERIF
                paint.isFakeBoldText = true
                paint.textSize = (bRect.height() * 0.145f).coerceIn(11f, 16f)
                val tw = paint.measureText(tagText) + 18f
                val th = paint.textSize * 1.55f
                val tagTop = if (idx == 0) bRect.top + 5f else bRect.top - th * 0.32f
                val pillLeft = bRect.left + contentLeftPad
                val tRect = RectF(pillLeft, tagTop, pillLeft + tw, tagTop + th)
                paint.color = if (isRight) 0xFF059669.toInt() else 0xFFDC2626.toInt()
                canvas.drawRoundRect(tRect, th * 0.5f, th * 0.5f, paint)
                paint.color = Color.WHITE
                paint.textAlign = Paint.Align.CENTER
                canvas.drawText(tagText, tRect.centerX(), tRect.centerY() + paint.textSize * 0.34f, paint)
            }

            // Verbatim phrase-by-phrase kinetic text with spoken word highlight (never overflows box!)
            val badgeReserve = if (hasVerdictBorder) min(bRect.height() * 0.44f, 48f) else 0f
            val availW = (bRect.width() - contentLeftPad - contentRightPad - badgeReserve).toInt().coerceAtLeast(80)
            val topTextReserve = if (hasVerdictBorder && idx == 0) (bRect.height() * 0.16f).coerceIn(16f, 26f) else 0f
            val availH = (bRect.height() - 18f - topTextReserve).coerceAtLeast(24f)
            val maxFontSize = min(availH * 0.44f, if (isPortrait) bRect.width() * 0.084f else bRect.width() * 0.068f)
            val words = phrase.split(Regex("\\s+")).filter { it.isNotEmpty() }
            val activeWordIdx = if (isActivePhrase && words.isNotEmpty()) {
                (phraseLocalProg * words.size).toInt().coerceIn(0, words.lastIndex)
            } else -1
            val baseInk = design.textColorHex
            val mutedInk = withAlpha(baseInk, if (design.isLightBg) 170 else 185)
            val activeWordColor = if (design.isLightBg) 0xFFB45309.toInt() else 0xFFFDE047.toInt()
            val activeWordBg = if (design.isLightBg) 0x44F59E0B else 0x55FBBF24
            val align = if (design.alignCenter && !showIconBox && !hasVerdictBorder) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL
            val cacheKey = "${design.id}|${slide.fontStyle.ordinal}|$availW|${availH.toInt()}|${maxFontSize.toInt()}|$activeWordIdx|$isAlreadySpoken|${align.ordinal}|$phrase"

            val cached = layoutCache[cacheKey] ?: run {
                val spannable = SpannableString(phrase)
                if (phrase.isNotEmpty()) {
                    spannable.setSpan(StyleSpan(Typeface.BOLD), 0, phrase.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    if (activeWordIdx >= 0 && words.isNotEmpty()) {
                        var cursor = 0
                        words.forEachIndexed { wIdx, word ->
                            val ws = phrase.indexOf(word, startIndex = cursor).coerceAtLeast(0)
                            val we = (ws + word.length).coerceAtMost(phrase.length)
                            cursor = we
                            if (we > ws) {
                                if (wIdx == activeWordIdx) {
                                    spannable.setSpan(
                                        android.text.style.ForegroundColorSpan(activeWordColor),
                                        ws, we, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                                    )
                                    spannable.setSpan(
                                        android.text.style.BackgroundColorSpan(activeWordBg),
                                        ws, we, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                                    )
                                } else if (wIdx < activeWordIdx) {
                                    spannable.setSpan(
                                        android.text.style.ForegroundColorSpan(baseInk),
                                        ws, we, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                                    )
                                } else {
                                    spannable.setSpan(
                                        android.text.style.ForegroundColorSpan(mutedInk),
                                        ws, we, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                                    )
                                }
                            }
                        }
                    } else if (!isAlreadySpoken && !isActivePhrase) {
                        spannable.setSpan(
                            android.text.style.ForegroundColorSpan(withAlpha(baseInk, 165)),
                            0, phrase.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    } else {
                        spannable.setSpan(
                            android.text.style.ForegroundColorSpan(baseInk),
                            0, phrase.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    }
                }
                val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = tf
                    isFakeBoldText = true
                    color = baseInk
                }
                var fontSize = maxFontSize
                val minFontSize = (fontSize * 0.45f).coerceAtLeast(13f)
                var built: StaticLayout
                while (true) {
                    tp.textSize = fontSize
                    built = StaticLayout.Builder.obtain(spannable, 0, spannable.length, tp, availW)
                        .setAlignment(align)
                        .setLineSpacing(fontSize * 0.14f, 1.0f)
                        .setIncludePad(false)
                        .build()
                    if (built.height <= availH || fontSize <= minFontSize) break
                    fontSize -= 1.5f
                }
                CachedTextLayout(built, tp).also { layoutCache[cacheKey] = it }
            }

            val layout = cached.layout
            val tp = cached.paint
            val ox = bRect.left + contentLeftPad
            val oy = bRect.top + topTextReserve + ((bRect.height() - topTextReserve - layout.height) * 0.5f).coerceAtLeast(6f)

            val textAlpha = when {
                isActivePhrase -> 255
                isAlreadySpoken -> (alpha * 0.96f).toInt().coerceIn(200, 255)
                else -> (alpha * 0.78f).toInt().coerceIn(145, 220)
            }
            // Clip strictly inside the rounded card so Bengali text NEVER escapes box edges
            path.reset()
            path.addRoundRect(bRect, corner, corner, Path.Direction.CW)
            canvas.save()
            canvas.clipPath(path)
            // Shared search-bar typing engine: completes before slide ends (0.08..0.76) so full text holds cleanly.
            // Full layout height & line wraps are pre-calculated above -> zero line jumping or overflow!
            val totalTypeWindow = 0.68f
            val perBoxSpan = totalTypeWindow / count
            val boxStart = 0.08f + idx * perBoxSpan
            val boxEnd = boxStart + perBoxSpan * (if (count == 1) 0.94f else 0.90f)
            val typing = BengaliGraphemeHelper.computeTypingFrame(
                fullText = phrase,
                slideProgress = progress,
                t = t,
                startFrac = boxStart,
                endFrac = boxEnd
            )
            // Keep alpha crisp & solid (zero shadow, zero glow, zero blur)
            val crispTextColor = withAlpha(baseInk, if (typing.typedText.isNotEmpty() || typing.showCursor) 255 else textAlpha)
            PremiumMotionEnhancements.drawSharedTypingLayout(
                canvas = canvas,
                fullText = phrase,
                fullLayout = layout,
                originX = ox,
                originY = oy,
                typing = typing,
                textColor = crispTextColor,
                cursorColor = baseInk
            )
            canvas.restore()

            // Crisp animated Right (✅) / Wrong (❌) badge on right edge of phrase box
            if (hasVerdictBorder) {
                val badgeR = min(bRect.height() * 0.24f, 25f) * DynamicMotionWidgets.easeOutBack(rawEnter.coerceAtLeast(0.25f))
                val bcx = bRect.right - badgeR - 14f
                val bcy = bRect.centerY()
                SocialBrandIcons.drawVerdictBadge(
                    canvas = canvas,
                    cx = bcx,
                    cy = bcy,
                    r = badgeR,
                    isRight = verdict == VerdictType.RIGHT,
                    progress = rawEnter,
                    t = t
                )
            }

            canvas.restore()
        }

        // Dynamic highlight mark only if per-phrase badges didn't already draw CHECK/CROSS
        if (phraseVerdicts.none { it != VerdictType.NONE }) {
            DynamicMotionWidgets.drawBoxHighlightMark(canvas, cardRect, slide.highlightBoxMark, progress, t)
        }
    }

    private fun drawPenWriteReveal(
        canvas: Canvas, layout: StaticLayout,
        originX: Float, originY: Float, availWidth: Float, progress: Float
    ) {
        val lineCount = layout.lineCount
        if (lineCount <= 0) return

        val writeT = (progress / 0.80f).coerceIn(0f, 1f)
        val totalScaled = writeT * lineCount
        val activeLineIdx = totalScaled.toInt().coerceIn(0, lineCount - 1)
        val activeLineFrac = (totalScaled - activeLineIdx).coerceIn(0f, 1f)

        var penTipX = originX
        var penTipY = originY
        val showPen = writeT < 0.995f

        for (i in 0 until lineCount) {
            val lineTop = layout.getLineTop(i).toFloat()
            val lineBottom = layout.getLineBottom(i).toFloat() + 10f
            val lineLeft = layout.getLineLeft(i).coerceAtLeast(0f)
            val lineRight = layout.getLineRight(i).coerceAtMost(availWidth)

            canvas.save()
            canvas.translate(originX, originY)
            when {
                i < activeLineIdx || !showPen -> {
                    canvas.clipRect(0f, lineTop - 8f, availWidth + 12f, lineBottom)
                    layout.draw(canvas)
                }
                i == activeLineIdx -> {
                    val clipRight = lineLeft + (lineRight - lineLeft) * activeLineFrac
                    canvas.clipRect(0f, lineTop - 8f, clipRight + 2f, lineBottom)
                    layout.draw(canvas)
                    penTipX = originX + clipRight
                    penTipY = originY + layout.getLineBaseline(i).toFloat() - 2f
                }
            }
            canvas.restore()
        }

        if (showPen) {
            val penScale = (availWidth / 490f).coerceIn(0.65f, 1.15f)
            PremiumIcons3D.drawStylusPen(canvas, penTipX, penTipY, penScale)
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
