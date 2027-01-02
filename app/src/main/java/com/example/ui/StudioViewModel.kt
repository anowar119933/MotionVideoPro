package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.analytics.AppAnalyticsTracker
import com.example.data.AspectRatioMode
import com.example.data.AudioTrackInfo
import com.example.data.BgmAutoMatcher
import com.example.data.BgmMood
import com.example.data.ExportCodec
import com.example.data.ExportQuality
import com.example.data.ExportState
import com.example.data.FactCheckEngine
import com.example.data.FbAdStudioDraft
import com.example.data.KeywordMatcher
import com.example.data.LocalDraftStore
import com.example.data.MotionSlide
import com.example.data.ProjectRepository
import com.example.data.PromoAssetManager
import com.example.data.SavedProjectSummary
import com.example.data.SemanticSfxMatcher
import com.example.data.SfxCatalog
import com.example.data.SfxCueType
import com.example.data.StudioTab
import com.example.data.TextRevealStyle
import com.example.data.AppScreenshotManager
import com.example.data.AppScreenshotMatcher
import com.example.data.SceneStripHelper
import com.example.data.SrtParser
import com.example.data.toBengaliDigits
import com.example.graphics.HostPhotoProcessor
import com.example.graphics.SmartIconMatcher
import com.example.graphics.SocialActionStep
import com.example.graphics.StudioBackgroundManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.media.AmbientPreviewPlayer
import com.example.media.AudioEngine
import com.example.media.BgmEngine
import com.example.media.SfxEngine
import com.example.media.VideoExportService
import com.example.media.VideoExporter
import com.example.phpstudio.BlueprintCustomSpec
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

data class StudioUiState(
    val activeTab: StudioTab = StudioTab.STUDIO,
    val scriptText: String = "",
    val slides: List<MotionSlide> = emptyList(),
    val aspectRatio: AspectRatioMode = AspectRatioMode.PORTRAIT_9_16,
    val showCharacters: Boolean = true,
    val showDualSocialCta: Boolean = true,
    val showDesignGraphics: Boolean = true,
    val showCreatorDeskHost: Boolean = true,
    val showLiveBdMap: Boolean = true,
    val showBdMapExplorer: Boolean = false,
    val showFbAdStudio: Boolean = false,
    val showFbSafeZone: Boolean = false,
    val fbAdImageVersion: Int = PromoAssetManager.currentVersion(),
    val fbAdDraft: FbAdStudioDraft = FbAdStudioDraft(),
    val hostPhotoVersion: Int = HostPhotoProcessor.currentVersion(),
    val hasCustomHostPhoto: Boolean = false,
    val isProcessingHostPhoto: Boolean = false,
    val studioBgVersion: Int = StudioBackgroundManager.currentVersion(),
    val hasCustomStudioBg: Boolean = false,
    val isProcessingStudioBg: Boolean = false,
    val brandName: String = LocalDraftStore.DEFAULT_BRAND_NAME,
    val brandPhone: String = LocalDraftStore.DEFAULT_BRAND_PHONE,
    val showStudioWallLogo: Boolean = false,
    val showCashflowCornerLogo: Boolean = false,
    val sfxEnabled: Boolean = true,
    val sfxVolume: Float = 0.80f,
    val voiceVolume: Float = 1.0f,
    val autoBoostVoice: Boolean = true,
    val bgmEnabled: Boolean = true,
    val bgmVolume: Float = 0.55f,
    val autoDuckingEnabled: Boolean = true,
    val duckDepth: Float = 0.24f,
    val exportFps: Int = 30,
    val exportQuality: ExportQuality = ExportQuality.FAST_HD,
    val exportCodec: ExportCodec = ExportCodec.H264_AVC,
    val exportIncludeAudio: Boolean = false,
    val audioTrack: AudioTrackInfo? = null,
    val isLoadingAudio: Boolean = false,
    val isGeneratingSlides: Boolean = false,
    val isPlaying: Boolean = false,
    val playbackPositionMs: Long = 0L,
    val beatLevel: Float = 0.45f,
    val editingSlide: MotionSlide? = null,
    val showAppInfo: Boolean = false,
    val showRestoreDialog: Boolean = false,
    val showProjectsDialog: Boolean = false,
    val savedProjects: List<SavedProjectSummary> = emptyList(),
    val activeProjectId: String = "",
    val activeProjectName: String = "",
    val isLowRamDevice: Boolean = false,
    val exportState: ExportState = ExportState.Idle,
    val statusBanner: String? = null,
    val promoteApp: Boolean = false,
    val appScreenshotIds: List<String> = emptyList(),
    val appScreenshotVersion: Int = 0,
    val showAppScreenshotsDialog: Boolean = false,
    val showPromoteAppWarningDialog: Boolean = false,
    val pendingAppPromoCount: Int = 0,
    val silenceSplitProposals: List<Long> = emptyList(),
    val showVisualPlanReview: Boolean = false,
    val phpStudioMode: Boolean = false,
    val phpStudioTheme: com.example.phpstudio.PhpStudioTheme = com.example.phpstudio.PhpStudioTheme.GOLD_DARK,
    val speechPausesMs: List<Long> = emptyList()
) {
    val scriptDurationMs: Long
        get() = (slides.maxOfOrNull { it.endMs } ?: 0L).coerceAtLeast(0L)

    val totalDurationMs: Long
        get() {
            val slidesEnd = slides.maxOfOrNull { it.endMs } ?: 4000L
            val audioDur = audioTrack?.durationMs ?: 0L
            return maxOf(slidesEnd, audioDur).coerceAtLeast(1000L)
        }

    val activeSlideIndex: Int
        get() {
            if (slides.isEmpty()) return 0
            val idx = slides.indexOfFirst { playbackPositionMs in it.startMs until it.endMs }
            return when {
                idx >= 0 -> idx
                playbackPositionMs >= slides.last().endMs -> slides.lastIndex
                else -> 0
            }
        }

    val activeSlide: MotionSlide
        get() = slides.getOrNull(activeSlideIndex) ?: MotionSlide(
            index = 0,
            startMs = 0L,
            endMs = 4000L,
            text = "কপি জিমিনি প্রমট ফরম কপি করে অডিওসহ Gemini-তে দিন, তারপর প্রাপ্ত পাইথন কোড পেস্ট করে Generate Slides চাপুন।"
        )
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val store = LocalDraftStore(application)
    private val projectRepo = ProjectRepository(application)
    private val audioEngine = AudioEngine(application)
    private val sfxEngine = SfxEngine()
    private val bgmEngine = BgmEngine()
    private val ambientPlayer = AmbientPreviewPlayer()

    private val _uiState = MutableStateFlow(
        StudioUiState(
            scriptText = store.loadScript(),
            slides = store.loadSlides(),
            aspectRatio = store.loadAspectRatio(),
            showCharacters = store.loadCharactersEnabled(),
            showDualSocialCta = store.loadDualSocialCtaEnabled(),
            showDesignGraphics = store.loadDesignGraphicsEnabled(),
            showCreatorDeskHost = store.loadCreatorDeskHostEnabled(),
            showLiveBdMap = store.loadLiveBdMapEnabled(),
            hostPhotoVersion = HostPhotoProcessor.currentVersion(),
            hasCustomHostPhoto = HostPhotoProcessor.hasCustomPhoto(application),
            studioBgVersion = StudioBackgroundManager.currentVersion(),
            hasCustomStudioBg = StudioBackgroundManager.hasCustomBackground(application),
            brandName = store.loadBrandName(),
            brandPhone = store.loadBrandPhone(),
            showStudioWallLogo = store.loadStudioWallLogoEnabled(),
            showCashflowCornerLogo = store.loadCashflowCornerLogoEnabled(),
            sfxEnabled = store.loadSfxEnabled(),
            sfxVolume = store.loadSfxVolume(),
            voiceVolume = store.loadVoiceVolume(),
            autoBoostVoice = store.loadAutoBoostVoice(),
            bgmEnabled = store.loadBgmEnabled(),
            bgmVolume = store.loadBgmVolume(),
            autoDuckingEnabled = store.loadAutoDuckingEnabled(),
            duckDepth = store.loadDuckDepth(),
            exportFps = store.loadExportFps(),
            exportQuality = store.loadExportQuality(),
            exportCodec = store.loadExportCodec(),
            exportIncludeAudio = store.loadExportIncludeAudio(),
            activeProjectId = store.loadActiveProjectId(),
            activeProjectName = store.loadActiveProjectName(),
            isLowRamDevice = VideoExporter.isLowRamDevice(application),
            exportState = VideoExportService.exportStateFlow.value,
            promoteApp = store.loadPromoteApp(),
            appScreenshotIds = AppScreenshotManager.listIds(application),
            appScreenshotVersion = AppScreenshotManager.currentVersion(),
            phpStudioMode = store.loadPhpStudioMode(),
            phpStudioTheme = com.example.phpstudio.PhpStudioTheme.fromKey(store.loadPhpStudioTheme())
        )
    )
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private var tickerJob: Job? = null
    private var scriptSaveJob: Job? = null
    private var lastSfxSlideIdx: Int = -1
    private var lastPlayedSfxCue: SfxCueType? = null
    private var lastPenTickMs: Long = 0L
    private val triggeredSlideVerdictKeys = mutableSetOf<String>()

    init {
        val init = _uiState.value
        sfxEngine.isEnabled = init.sfxEnabled
        sfxEngine.volume = init.sfxVolume
        bgmEngine.isEnabled = init.bgmEnabled
        bgmEngine.volume = init.bgmVolume
        bgmEngine.autoDucking = init.autoDuckingEnabled
        bgmEngine.duckFloor = init.duckDepth
        audioEngine.setVoiceGain(init.voiceVolume)

        // Observe background foreground-service video export state & notices
        viewModelScope.launch {
            VideoExportService.exportStateFlow.collect { expState ->
                _uiState.update { it.copy(exportState = expState) }
            }
        }
        viewModelScope.launch {
            VideoExportService.lastNoticeFlow.collect { notice ->
                if (!notice.isNullOrBlank()) {
                    _uiState.update { it.copy(statusBanner = notice) }
                    VideoExportService.consumeNotice()
                }
            }
        }
        viewModelScope.launch {
            VideoExportService.lastExportResultFlow.collect { res ->
                if (res != null) {
                    AppAnalyticsTracker.logExportCompleted(
                        aspectRatio = _uiState.value.aspectRatio.name,
                        codec = res.codecLabel,
                        includesAudio = res.includesAudio
                    )
                    previewSfx(SfxCueType.CASH_REGISTER_DING)
                }
            }
        }

        // Preload heavy 4K host cutout, custom studio wallpaper, matcher, saved projects, and persisted audio off the UI thread!
        viewModelScope.launch {
            withContext(Dispatchers.Default) {
                SmartIconMatcher.warmUp()
            }
            val hostVer = HostPhotoProcessor.preloadActiveHostBitmap(application)
            val bgVer = StudioBackgroundManager.preloadCustomBackground(application)
            val fbIds = withContext(Dispatchers.IO) { PromoAssetManager.getFbAdImageIds(application) }
            val projects = projectRepo.listProjects()
            _uiState.update {
                it.copy(
                    hostPhotoVersion = hostVer,
                    studioBgVersion = bgVer,
                    savedProjects = projects,
                    fbAdImageVersion = PromoAssetManager.currentVersion(),
                    fbAdDraft = it.fbAdDraft.copy(
                        imageIds = fbIds,
                        whatsapp = it.brandPhone.ifBlank { it.fbAdDraft.whatsapp }
                    )
                )
            }

            // Restore previously selected audio file seamlessly across app restarts
            val savedAudioPath = withContext(Dispatchers.IO) { store.loadPersistedAudioPath() }
            val savedAudioName = withContext(Dispatchers.IO) { store.loadPersistedAudioName() }
            val savedAudioUri = withContext(Dispatchers.IO) { store.loadPersistedAudioUri() }
            if (savedAudioPath.isNotBlank()) {
                val audioFile = java.io.File(savedAudioPath)
                if (audioFile.exists() && audioFile.length() > 0L) {
                    val uriObj = runCatching {
                        if (savedAudioUri.isNotBlank()) Uri.parse(savedAudioUri) else null
                    }.getOrNull()
                    audioEngine.loadAudioFromFile(
                        file = audioFile,
                        displayName = savedAudioName.ifBlank { audioFile.name },
                        originalUri = uriObj
                    ).onSuccess { restoredTrack ->
                        _uiState.update { cur ->
                            cur.copy(audioTrack = restoredTrack)
                        }
                        applyLiveVoiceGain(_uiState.value)
                    }
                } else {
                    withContext(Dispatchers.IO) { store.clearPersistedAudioMeta() }
                }
            }
        }
    }

    fun selectTab(tab: StudioTab) {
        _uiState.update { it.copy(activeTab = tab) }
        AppAnalyticsTracker.logScreenView(tab.name)
    }

    fun updateScriptText(newText: String) {
        _uiState.update { it.copy(scriptText = newText) }
        scriptSaveJob?.cancel()
        scriptSaveJob = viewModelScope.launch(Dispatchers.IO) {
            delay(250L)
            store.saveScript(newText)
        }
    }

    fun loadDemoScript() {
        viewModelScope.launch {
            val demo = KeywordMatcher.SAMPLE_DEMO_SCRIPT
            _uiState.update { it.copy(isGeneratingSlides = true) }
            val generated = withContext(Dispatchers.Default) {
                KeywordMatcher.parseScript(demo)
            }
            _uiState.update {
                it.copy(
                    scriptText = demo,
                    slides = generated,
                    isGeneratingSlides = false,
                    playbackPositionMs = 0L,
                    statusBanner = "Loaded ${generated.size} demo slides!"
                )
            }
            scriptSaveJob?.cancel()
            withContext(Dispatchers.IO) {
                store.saveScript(demo)
                store.saveSlides(generated)
            }
            previewSfx(SfxCueType.CASH_REGISTER_DING)
            startPlayback()
        }
    }

    fun loadCashflowPreset() {
        viewModelScope.launch {
            val preset = com.example.data.CashflowTagRegistry.CASHFLOW_SAMPLE_SCRIPT
            _uiState.update { it.copy(isGeneratingSlides = true) }
            val generated = withContext(Dispatchers.Default) {
                KeywordMatcher.parseScript(preset)
            }
            _uiState.update {
                it.copy(
                    scriptText = preset,
                    slides = generated,
                    isGeneratingSlides = false,
                    playbackPositionMs = 0L,
                    statusBanner = "প্রিসেট লোড হয়েছে (${generated.size}টি স্লাইড)!"
                )
            }
            scriptSaveJob?.cancel()
            withContext(Dispatchers.IO) {
                store.saveScript(preset)
                store.saveSlides(generated)
            }
            previewSfx(SfxCueType.CASH_REGISTER_DING)
            startPlayback()
        }
    }

    fun generateSlidesFromScript(): Int {
        val rawScript = _uiState.value.scriptText
        if (rawScript.isBlank()) {
            _uiState.update { it.copy(statusBanner = "আগে Gemini-র দেওয়া পাইথন কোড বা স্ক্রিপ্ট পেস্ট করুন।") }
            return 0
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingSlides = true) }
            val isBlueprint = com.example.phpstudio.GeminiCodeBlueprint.isCodeBlueprint(rawScript) ||
                com.example.phpstudio.PhpScriptParser.isPhpJsonScript(rawScript)
            val usePhp = isBlueprint || _uiState.value.phpStudioMode
            val theme = _uiState.value.phpStudioTheme
            val parsed = withContext(Dispatchers.Default) {
                if (usePhp) {
                    val bpSlides = com.example.phpstudio.GeminiCodeBlueprint.parseToMotionSlides(rawScript, theme)
                    if (bpSlides.isNotEmpty()) bpSlides else KeywordMatcher.parseScript(rawScript)
                } else {
                    KeywordMatcher.parseScript(rawScript)
                }
            }
            if (parsed.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isGeneratingSlides = false,
                        statusBanner = "সঠিক Python কোড (SLIDES = [...]) অথবা স্ক্রিপ্ট পাওয়া যায়নি।"
                    )
                }
                return@launch
            }
            val audioDur = _uiState.value.audioTrack?.durationMs ?: 0L
            val pauses = _uiState.value.speechPausesMs.ifEmpty { audioEngine.detectedSpeechPausesMs() }
            val alignedRaw = withContext(Dispatchers.Default) {
                autoAlignBlueprintIfNeeded(parsed, audioDur, pauses)
            }
            val aligned = applyAutoScreenshotMatchIfActive(alignedRaw)
            if (isBlueprint) store.savePhpStudioMode(true)
            val summary = summarizeBlueprintSlides(aligned)
            _uiState.update {
                it.copy(
                    slides = aligned,
                    isGeneratingSlides = false,
                    playbackPositionMs = 0L,
                    activeTab = StudioTab.STUDIO,
                    phpStudioMode = if (isBlueprint) true else it.phpStudioMode,
                    statusBanner = summary
                )
            }
            withContext(Dispatchers.IO) {
                store.saveScript(rawScript)
                store.saveSlides(aligned)
            }
            if (usePhp) previewPhpSfx(com.example.phpstudio.PhpStudioSfx.TITLE_IN)
            else previewSfx(SfxCueType.FAST_AIR_WHOOSH)
            AppAnalyticsTracker.logSlidesGenerated(aligned.size)
            startPlayback()
        }
        return _uiState.value.slides.size
    }

    fun generateSlidesFromScriptAsync(onResult: (Int) -> Unit = {}) {
        val rawScript = _uiState.value.scriptText
        if (rawScript.isBlank()) {
            _uiState.update { it.copy(statusBanner = "আগে Gemini-র দেওয়া পাইথন কোড বা স্ক্রিপ্ট পেস্ট করুন।") }
            onResult(0)
            return
        }
        if (_uiState.value.isGeneratingSlides) return
        _uiState.update { it.copy(isGeneratingSlides = true) }
        viewModelScope.launch {
            val isBlueprint = com.example.phpstudio.GeminiCodeBlueprint.isCodeBlueprint(rawScript) ||
                com.example.phpstudio.PhpScriptParser.isPhpJsonScript(rawScript)
            val usePhp = isBlueprint || _uiState.value.phpStudioMode
            val theme = _uiState.value.phpStudioTheme
            val parsed = withContext(Dispatchers.Default) {
                if (usePhp) {
                    val bpSlides = com.example.phpstudio.GeminiCodeBlueprint.parseToMotionSlides(rawScript, theme)
                    if (bpSlides.isNotEmpty()) bpSlides else KeywordMatcher.parseScript(rawScript)
                } else {
                    KeywordMatcher.parseScript(rawScript)
                }
            }
            if (parsed.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isGeneratingSlides = false,
                        statusBanner = "সঠিক Python কোড (SLIDES = [...]) অথবা স্ক্রিপ্ট পাওয়া যায়নি।"
                    )
                }
                onResult(0)
                return@launch
            }
            val audioDur = _uiState.value.audioTrack?.durationMs ?: 0L
            val pauses = _uiState.value.speechPausesMs.ifEmpty { audioEngine.detectedSpeechPausesMs() }
            val alignedRaw = autoAlignBlueprintIfNeeded(parsed, audioDur, pauses)
            val didAutoSync = alignedRaw !== parsed
            val aligned = applyAutoScreenshotMatchIfActive(alignedRaw)
            if (isBlueprint) store.savePhpStudioMode(true)
            val summary = summarizeBlueprintSlides(aligned)
            _uiState.update {
                it.copy(
                    isGeneratingSlides = false,
                    slides = aligned,
                    playbackPositionMs = 0L,
                    activeTab = StudioTab.STUDIO,
                    phpStudioMode = if (isBlueprint) true else it.phpStudioMode,
                    statusBanner = if (didAutoSync) {
                        "$summary • অডিও সিঙ্ক (${com.example.data.formatTimeMs(audioDur)}) ✓"
                    } else {
                        summary
                    }
                )
            }
            scriptSaveJob?.cancel()
            withContext(Dispatchers.IO) {
                store.saveScript(rawScript)
                store.saveSlides(aligned)
            }
            if (usePhp) previewPhpSfx(com.example.phpstudio.PhpStudioSfx.TITLE_IN)
            else previewSfx(SfxCueType.FAST_AIR_WHOOSH)
            AppAnalyticsTracker.logSlidesGenerated(aligned.size)
            startPlayback()
            onResult(aligned.size)
        }
    }

    private fun autoAlignBlueprintIfNeeded(
        slides: List<MotionSlide>,
        audioDurationMs: Long,
        pausesMs: List<Long>
    ): List<MotionSlide> {
        if (slides.isEmpty()) return slides
        if (audioDurationMs <= 500L) return slides
        val scriptEnd = slides.maxOfOrNull { it.endMs } ?: 0L
        val diff = kotlin.math.abs(audioDurationMs - scriptEnd)
        val hasOverlapOrBigGap = slides.zipWithNext().any { (a, b) -> b.startMs < a.endMs - 250L || b.startMs - a.endMs > 900L }
        return if (diff > 2000L || hasOverlapOrBigGap) {
            com.example.phpstudio.PhpStudioSyncHelper.smartSyncSlidesToAudio(slides, audioDurationMs, pausesMs)
        } else {
            slides
        }
    }

    private fun summarizeBlueprintSlides(slides: List<MotionSlide>): String {
        var cartoonCount = 0
        var logoCount = 0
        var shapeCount = 0
        slides.forEach { s ->
            val spec = com.example.phpstudio.BlueprintCustomSpec.fromJsonString(s.phpCustomSpecJson)
            if (spec != null) {
                if (spec.cartoon?.needed == true) cartoonCount++
                if (spec.logo != null && !spec.logo.isEmpty) logoCount++
                shapeCount += spec.drawOps.size
            }
        }
        val parts = mutableListOf("${slides.size}টি স্লাইড তৈরি হয়েছে")
        if (cartoonCount > 0) parts.add("${cartoonCount}টি কার্টুন রোল")
        if (logoCount > 0) parts.add("${logoCount}টি লোগো")
        if (shapeCount > 0) parts.add("${shapeCount}টি শেপ")
        return parts.joinToString(" • ") + " ✓"
    }

    fun setAspectRatio(mode: AspectRatioMode) {
        _uiState.update { it.copy(aspectRatio = mode) }
        store.saveAspectRatio(mode)
    }

    fun setCharactersEnabled(enabled: Boolean) {
        _uiState.update {
            it.copy(
                showCharacters = enabled,
                statusBanner = if (enabled) "কার্টুন ক্যারেক্টার চালু করা হয়েছে ✓" else "কার্টুন ক্যারেক্টার বন্ধ করা হয়েছে ✓"
            )
        }
        store.saveCharactersEnabled(enabled)
        previewSfx(SfxCueType.BUBBLE_POP)
    }

    fun setPhpStudioMode(enabled: Boolean) {
        _uiState.update {
            it.copy(
                phpStudioMode = enabled,
                statusBanner = if (enabled) "24 FPS Studio Motion mode enabled ✓" else "Cartoon Stage mode enabled ✓"
            )
        }
        store.savePhpStudioMode(enabled)
    }

    fun setPhpStudioTheme(theme: com.example.phpstudio.PhpStudioTheme) {
        _uiState.update {
            it.copy(
                phpStudioTheme = theme,
                phpStudioMode = true,
                statusBanner = "Theme applied: ${theme.label} (${theme.labelBn}) ✓"
            )
        }
        store.savePhpStudioTheme(theme.key)
        store.savePhpStudioMode(true)
    }

    fun loadPhpDemoScript() {
        val demo = com.example.phpstudio.PhpScriptParser.SAMPLE_DEMO_SCRIPT
        val theme = _uiState.value.phpStudioTheme
        val parsed = com.example.phpstudio.PhpStudioSyncHelper.phpSlidesToMotionSlides(
            com.example.phpstudio.PhpScriptParser.parseScript(demo, theme),
            theme
        )
        store.savePhpStudioMode(true)
        store.saveScript(demo)
        store.saveSlides(parsed)
        _uiState.update {
            it.copy(
                scriptText = demo,
                slides = parsed,
                phpStudioMode = true,
                playbackPositionMs = 0L,
                activeTab = StudioTab.STUDIO,
                statusBanner = "Loaded ${parsed.size} Motion Studio demo slides ✓"
            )
        }
        previewPhpSfx(com.example.phpstudio.PhpStudioSfx.SHIMMER)
        startPlayback()
    }

    fun clearScript() {
        scriptSaveJob?.cancel()
        store.saveScript("")
        _uiState.update {
            it.copy(scriptText = "", statusBanner = "Script cleared.")
        }
    }

    fun previewPhpSfx(sfx: com.example.phpstudio.PhpStudioSfx) {
        if (!_uiState.value.sfxEnabled) return
        viewModelScope.launch {
            com.example.phpstudio.PhpSfxEngine.play(sfx, volume = _uiState.value.sfxVolume)
        }
    }

    fun setDualSocialCtaEnabled(enabled: Boolean) {
        _uiState.update { it.copy(showDualSocialCta = enabled) }
        store.saveDualSocialCtaEnabled(enabled)
    }

    fun setDesignGraphicsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(showDesignGraphics = enabled) }
        store.saveDesignGraphicsEnabled(enabled)
    }

    fun setCreatorDeskHostEnabled(enabled: Boolean) {
        _uiState.update { it.copy(showCreatorDeskHost = enabled) }
        store.saveCreatorDeskHostEnabled(enabled)
    }

    fun setLiveBdMapEnabled(enabled: Boolean) {
        _uiState.update { it.copy(showLiveBdMap = enabled) }
        store.saveLiveBdMapEnabled(enabled)
    }

    fun setBdMapExplorerVisible(visible: Boolean) {
        _uiState.update { it.copy(showBdMapExplorer = visible) }
    }

    fun setFbAdStudioVisible(visible: Boolean) {
        _uiState.update { it.copy(showFbAdStudio = visible) }
    }

    fun setFbSafeZoneVisible(visible: Boolean) {
        _uiState.update { it.copy(showFbSafeZone = visible) }
    }

    fun updateFbAdDraft(transform: (FbAdStudioDraft) -> FbAdStudioDraft) {
        _uiState.update { it.copy(fbAdDraft = transform(it.fbAdDraft)) }
    }

    fun addFbAdImages(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val updatedIds = PromoAssetManager.addFbAdImages(getApplication(), uris)
            _uiState.update {
                it.copy(
                    fbAdImageVersion = PromoAssetManager.currentVersion(),
                    fbAdDraft = it.fbAdDraft.copy(imageIds = updatedIds),
                    statusBanner = "${updatedIds.size}/6 product image${if (updatedIds.size == 1) "" else "s"} ready ✓"
                )
            }
        }
    }

    fun moveFbAdImage(fromIndex: Int, toIndex: Int) {
        val current = _uiState.value.fbAdDraft.imageIds.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
        val moved = current.removeAt(fromIndex)
        current.add(toIndex, moved)
        PromoAssetManager.reorderFbAdImages(getApplication(), current)
        _uiState.update {
            it.copy(
                fbAdImageVersion = PromoAssetManager.currentVersion(),
                fbAdDraft = it.fbAdDraft.copy(imageIds = current)
            )
        }
    }

    fun removeFbAdImage(id: String) {
        val updated = PromoAssetManager.removeFbAdImage(getApplication(), id)
        _uiState.update {
            it.copy(
                fbAdImageVersion = PromoAssetManager.currentVersion(),
                fbAdDraft = it.fbAdDraft.copy(imageIds = updated)
            )
        }
    }

    fun applyFbAdSlidesAndOpenPreview(
        slides: List<MotionSlide>,
        aspectRatio: AspectRatioMode,
        showSafeZone: Boolean
    ) {
        if (slides.isEmpty()) return
        val combinedScript = slides.joinToString("\n") { it.text }
        _uiState.update {
            it.copy(
                slides = slides,
                scriptText = combinedScript,
                aspectRatio = aspectRatio,
                showFbSafeZone = showSafeZone,
                showFbAdStudio = false,
                activeTab = StudioTab.STUDIO,
                playbackPositionMs = 0L,
                fbAdImageVersion = PromoAssetManager.currentVersion(),
                statusBanner = "Generated ${slides.size} offline Facebook Ad slides ✓"
            )
        }
        store.saveAspectRatio(aspectRatio)
        viewModelScope.launch(Dispatchers.IO) {
            store.saveScript(combinedScript)
            store.saveSlides(slides)
        }
        previewSfx(SfxCueType.SUCCESS_CHIME)
        startPlayback()
    }

    fun applyFbAdSlidesAndExport(
        slides: List<MotionSlide>,
        aspectRatio: AspectRatioMode,
        showSafeZone: Boolean
    ) {
        if (slides.isEmpty()) return
        val combinedScript = slides.joinToString("\n") { it.text }
        _uiState.update {
            it.copy(
                slides = slides,
                scriptText = combinedScript,
                aspectRatio = aspectRatio,
                showFbSafeZone = showSafeZone,
                showFbAdStudio = false,
                activeTab = StudioTab.EXPORT,
                playbackPositionMs = 0L,
                fbAdImageVersion = PromoAssetManager.currentVersion(),
                statusBanner = "Ad slides ready for MP4 export (${aspectRatio.label}) ✓"
            )
        }
        store.saveAspectRatio(aspectRatio)
        viewModelScope.launch(Dispatchers.IO) {
            store.saveScript(combinedScript)
            store.saveSlides(slides)
        }
    }

    fun insertLocationIntoScript(locationTag: String) {
        val current = _uiState.value.scriptText.trimEnd()
        val nextStartSec = ((_uiState.value.slides.maxOfOrNull { it.endMs } ?: 0L) / 1000L).toInt()
        val nextEndSec = nextStartSec + 4
        val startStr = "%02d:%02d".format(nextStartSec / 60, nextStartSec % 60)
        val endStr = "%02d:%02d".format(nextEndSec / 60, nextEndSec % 60)
        val newLine = "[$startStr - $endStr] [Narrator]: এই মুহূর্তে $locationTag এলাকার লাইভ ম্যাপ আপডেট দেখুন।"
        val updated = if (current.isBlank()) newLine else "$current\n$newLine"
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingSlides = true) }
            val parsed = withContext(Dispatchers.Default) {
                KeywordMatcher.parseScript(updated)
            }
            _uiState.update {
                it.copy(
                    scriptText = updated,
                    slides = parsed,
                    isGeneratingSlides = false,
                    showLiveBdMap = true,
                    playbackPositionMs = parsed.lastOrNull()?.startMs ?: 0L,
                    activeTab = StudioTab.STUDIO,
                    statusBanner = "✓ লাইভ ম্যাপে যুক্ত হয়েছে: $locationTag"
                )
            }
            withContext(Dispatchers.IO) {
                store.saveScript(updated)
                store.saveSlides(parsed)
                store.saveLiveBdMapEnabled(true)
            }
            previewSfx(SfxCueType.FAST_AIR_WHOOSH)
        }
    }

    fun updateCustomHostPhoto(uri: Uri) {
        if (_uiState.value.isProcessingHostPhoto) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessingHostPhoto = true,
                    statusBanner = "ছবি ৪কে মান ও অটো ব্যাকগ্রাউন্ড রিমুভ হচ্ছে..."
                )
            }
            val result = HostPhotoProcessor.processAndSaveCustomPhoto(getApplication(), uri)
            result.onSuccess { newVer ->
                _uiState.update {
                    it.copy(
                        isProcessingHostPhoto = false,
                        hasCustomHostPhoto = true,
                        hostPhotoVersion = newVer,
                        showCreatorDeskHost = true,
                        statusBanner = "নতুন ছবি ৪কে মান ও ব্যাকগ্রাউন্ড রিমুভ করে সেট হয়েছে ✓"
                    )
                }
                store.saveCreatorDeskHostEnabled(true)
                previewSfx(SfxCueType.CASH_REGISTER_DING)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isProcessingHostPhoto = false,
                        statusBanner = err.message ?: "ছবি পরিবর্তন করা যায়নি। অন্য ছবি দিন।"
                    )
                }
            }
        }
    }

    fun resetDefaultHostPhoto() {
        val newVer = HostPhotoProcessor.clearCustomPhoto(getApplication())
        _uiState.update {
            it.copy(
                hasCustomHostPhoto = false,
                hostPhotoVersion = newVer,
                statusBanner = "ডিফল্ট ছবি ফিরিয়ে আনা হয়েছে ✓"
            )
        }
        viewModelScope.launch {
            val loadedVer = HostPhotoProcessor.preloadActiveHostBitmap(getApplication())
            _uiState.update { it.copy(hostPhotoVersion = loadedVer) }
        }
        previewSfx(SfxCueType.BUBBLE_POP)
    }

    fun updateCustomStudioBg(uri: Uri) {
        if (_uiState.value.isProcessingStudioBg) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessingStudioBg = true,
                    statusBanner = "স্টুডিও ব্যাকগ্রাউন্ড ইমেজ সেট হচ্ছে..."
                )
            }
            val result = StudioBackgroundManager.saveCustomBackground(getApplication(), uri)
            result.onSuccess { newVer ->
                _uiState.update {
                    it.copy(
                        isProcessingStudioBg = false,
                        hasCustomStudioBg = true,
                        studioBgVersion = newVer,
                        statusBanner = "নতুন স্টুডিও ব্যাকগ্রাউন্ড সেট হয়েছে (লাইট আগের মতোই চালু আছে) ✓"
                    )
                }
                previewSfx(SfxCueType.CASH_REGISTER_DING)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isProcessingStudioBg = false,
                        statusBanner = err.message ?: "ব্যাকগ্রাউন্ড ইমেজ সেট করা যায়নি।"
                    )
                }
            }
        }
    }

    fun resetDefaultStudioBg() {
        val newVer = StudioBackgroundManager.clearCustomBackground(getApplication())
        _uiState.update {
            it.copy(
                hasCustomStudioBg = false,
                studioBgVersion = newVer,
                statusBanner = "ডিফল্ট ৪কে স্টুডিও ব্যাকগ্রাউন্ড ফিরিয়ে আনা হয়েছে ✓"
            )
        }
        previewSfx(SfxCueType.BUBBLE_POP)
    }

    fun updateBrandName(newName: String) {
        _uiState.update { it.copy(brandName = newName) }
        store.saveBrandName(newName)
    }

    fun updateBrandPhone(newPhone: String) {
        _uiState.update { it.copy(brandPhone = newPhone) }
        store.saveBrandPhone(newPhone)
    }

    fun setStudioWallLogoEnabled(enabled: Boolean) {
        _uiState.update { it.copy(showStudioWallLogo = enabled) }
        store.saveStudioWallLogoEnabled(enabled)
        _uiState.update {
            it.copy(
                statusBanner = if (enabled) {
                    "স্টুডিও পেছনের লোগো চালু করা হয়েছে ✓"
                } else {
                    "স্টুডিও পেছনের লোগো বন্ধ করা হয়েছে ✓"
                }
            )
        }
    }

    fun setCashflowCornerLogoEnabled(enabled: Boolean) {
        _uiState.update { it.copy(showCashflowCornerLogo = false) }
        store.saveCashflowCornerLogoEnabled(false)
        _uiState.update {
            it.copy(
                statusBanner = "ওয়াটারমার্ক বন্ধ রাখা হয়েছে (রিসেল মোড) ✓"
            )
        }
        previewSfx(SfxCueType.BUBBLE_POP)
    }

    fun resetBrandIdentity() {
        val defaultName = LocalDraftStore.DEFAULT_BRAND_NAME
        val defaultPhone = LocalDraftStore.DEFAULT_BRAND_PHONE
        _uiState.update {
            it.copy(
                brandName = defaultName,
                brandPhone = defaultPhone,
                statusBanner = "ডিফল্ট নাম ও নাম্বার ফিরিয়ে আনা হয়েছে ✓"
            )
        }
        store.saveBrandName(defaultName)
        store.saveBrandPhone(defaultPhone)
        previewSfx(SfxCueType.BUBBLE_POP)
    }

    fun setSfxEnabled(enabled: Boolean) {
        sfxEngine.isEnabled = enabled
        _uiState.update { it.copy(sfxEnabled = enabled) }
        store.saveSfxEnabled(enabled)
        if (enabled) previewSfx(SfxCueType.BUBBLE_POP)
    }

    fun setSfxVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1.5f)
        sfxEngine.volume = clamped
        _uiState.update { it.copy(sfxVolume = clamped) }
        store.saveSfxVolume(clamped)
    }

    private fun applyLiveVoiceGain(state: StudioUiState) {
        val autoMul = if (state.autoBoostVoice && state.audioTrack?.isQuiet == true) {
            state.audioTrack.recommendedBoostGain
        } else 1.0f
        audioEngine.setVoiceGain((state.voiceVolume * autoMul).coerceIn(0f, 3.0f))
    }

    fun setVoiceVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 3.0f)
        _uiState.update { it.copy(voiceVolume = clamped) }
        store.saveVoiceVolume(clamped)
        applyLiveVoiceGain(_uiState.value)
    }

    fun setAutoBoostVoice(enabled: Boolean) {
        _uiState.update { it.copy(autoBoostVoice = enabled) }
        store.saveAutoBoostVoice(enabled)
        applyLiveVoiceGain(_uiState.value)
    }

    fun applyRecommendedVoiceBoost() {
        val rec = _uiState.value.audioTrack?.recommendedBoostGain ?: 1.0f
        val target = rec.coerceIn(1.0f, 3.0f)
        setVoiceVolume(target)
        _uiState.update {
            it.copy(statusBanner = "অডিও ভলিউম বুস্ট করা হয়েছে: ${(target * 100).toInt()}% ✓")
        }
    }

    fun setBgmEnabled(enabled: Boolean) {
        bgmEngine.isEnabled = enabled
        _uiState.update { it.copy(bgmEnabled = enabled) }
        store.saveBgmEnabled(enabled)
        if (!enabled) {
            bgmEngine.stopLoop()
        } else if (_uiState.value.isPlaying) {
            bgmEngine.startLoop()
        }
    }

    fun setBgmVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1.5f)
        bgmEngine.volume = clamped
        _uiState.update { it.copy(bgmVolume = clamped) }
        store.saveBgmVolume(clamped)
    }

    fun setAutoDuckingEnabled(enabled: Boolean) {
        bgmEngine.autoDucking = enabled
        _uiState.update { it.copy(autoDuckingEnabled = enabled) }
        store.saveAutoDuckingEnabled(enabled)
    }

    fun setDuckDepth(depth: Float) {
        val clamped = depth.coerceIn(0.08f, 0.60f)
        bgmEngine.duckFloor = clamped
        _uiState.update { it.copy(duckDepth = clamped) }
        store.saveDuckDepth(clamped)
    }

    fun previewBgmMood(mood: BgmMood) {
        bgmEngine.previewMood(mood)
    }

    fun autoRematchAllSlides() {
        val current = _uiState.value.slides
        if (current.isEmpty()) {
            _uiState.update { it.copy(statusBanner = "আগে স্ক্রিপ্ট থেকে স্লাইড তৈরি করুন।") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingSlides = true) }
            val rematched = withContext(Dispatchers.Default) {
                KeywordMatcher.autoRematchAll(current).mapIndexed { i, s ->
                    val orig = current.getOrNull(i)
                    when {
                        orig != null && orig.isUserLocked -> orig.copy(index = i)
                        orig != null && orig.isPoseManual -> s.copy(pose = orig.pose, isPoseManual = true)
                        else -> s
                    }
                }
            }
            val lockedCount = rematched.count { it.isUserLocked }
            val statusMsg = if (lockedCount > 0) {
                "আনলক ${rematched.size - lockedCount}টি সিন ম্যাচ হয়েছে • লকড ${lockedCount}টি অপরিবর্তিত ✓"
            } else {
                "সব ${rematched.size}টি সিন, সাউন্ড ইফেক্ট ও মিউজিক অটো ম্যাচ হয়েছে ✓"
            }
            _uiState.update {
                it.copy(
                    slides = rematched,
                    isGeneratingSlides = false,
                    statusBanner = statusMsg
                )
            }
            withContext(Dispatchers.IO) { store.saveSlides(rematched) }
            previewSfx(SfxCueType.SUCCESS_CHIME)
        }
    }

    fun setExportFps(fps: Int) {
        val clean = when {
            fps >= 60 -> 60
            fps <= 24 -> 24
            else -> 30
        }
        _uiState.update { it.copy(exportFps = clean) }
        store.saveExportFps(clean)
    }

    fun setExportQuality(quality: ExportQuality) {
        _uiState.update { it.copy(exportQuality = quality) }
        store.saveExportQuality(quality)
    }

    fun setExportCodec(codec: ExportCodec) {
        _uiState.update { it.copy(exportCodec = codec) }
        store.saveExportCodec(codec)
    }

    fun setExportIncludeAudio(include: Boolean) {
        _uiState.update { it.copy(exportIncludeAudio = include) }
        store.saveExportIncludeAudio(include)
    }

    fun previewSfx(type: SfxCueType) {
        viewModelScope.launch { sfxEngine.play(type) }
    }

    fun loadAudioUri(uri: Uri) {
        viewModelScope.launch {
            pausePlayback()
            _uiState.update { it.copy(isLoadingAudio = true, statusBanner = "Loading audio into device storage...") }
            val result = audioEngine.loadAudio(uri)
            result.onSuccess { track ->
                val savedPath = audioEngine.cachedFile?.absolutePath.orEmpty()
                if (savedPath.isNotBlank()) {
                    withContext(Dispatchers.IO) {
                        store.savePersistedAudioMeta(
                            filePath = savedPath,
                            displayName = track.fileName,
                            originalUri = uri.toString()
                        )
                    }
                }
                val currentSlides = _uiState.value.slides
                val pauses = audioEngine.detectedSpeechPausesMs()
                val alignedSlides = withContext(Dispatchers.Default) {
                    autoAlignSlidesIfNeeded(currentSlides, track.durationMs, pauses)
                }
                val didAutoSync = alignedSlides !== currentSlides
                val syncNote = if (didAutoSync) " • ${alignedSlides.size}টি স্লাইড অডিওর সাথে অটো সিঙ্ক ✓" else ""
                val quietNote = if (track.isQuiet) {
                    " • অডিও সাউন্ড কম (${track.loudnessDb.toInt()} dB) — অটো বুস্ট চালু ✓"
                } else ""
                _uiState.update {
                    it.copy(
                        audioTrack = track,
                        slides = alignedSlides,
                        isLoadingAudio = false,
                        playbackPositionMs = 0L,
                        speechPausesMs = pauses,
                        statusBanner = "Loaded ${track.fileName}$syncNote$quietNote"
                    )
                }
                if (didAutoSync) {
                    withContext(Dispatchers.IO) { store.saveSlides(alignedSlides) }
                }
                applyLiveVoiceGain(_uiState.value)
                previewSfx(SfxCueType.BUBBLE_POP)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingAudio = false,
                        statusBanner = err.message ?: "Could not decode selected audio."
                    )
                }
            }
        }
    }

    fun clearAudio() {
        pausePlayback()
        audioEngine.release()
        audioEngine.clearPersistedAudioFiles()
        viewModelScope.launch(Dispatchers.IO) { store.clearPersistedAudioMeta() }
        _uiState.update {
            it.copy(
                audioTrack = null,
                playbackPositionMs = 0L,
                statusBanner = "Audio cleared."
            )
        }
    }

    fun togglePlayback() {
        if (_uiState.value.isPlaying) pausePlayback() else startPlayback()
    }

    private fun startPlayback() {
        val state = _uiState.value
        if (state.playbackPositionMs >= state.totalDurationMs - 150L) seekTo(0L)
        if (state.audioTrack != null) {
            applyLiveVoiceGain(state)
            audioEngine.seekTo(_uiState.value.playbackPositionMs)
            audioEngine.play()
        }
        if (state.bgmEnabled && state.slides.isNotEmpty()) {
            bgmEngine.updateState(
                mood = BgmAutoMatcher.resolveForSlide(state.activeSlide),
                speechEnergy = if (state.audioTrack != null) audioEngine.speechActivityAt(state.playbackPositionMs) else 0f,
                hasVoice = state.audioTrack != null
            )
            bgmEngine.startLoop()
        }
        ambientPlayer.isEnabled = (state.sfxEnabled || state.bgmEnabled) && state.slides.isNotEmpty()
        if (ambientPlayer.isEnabled) {
            val s = state.activeSlide
            val dirAmb = BlueprintCustomSpec.fromJsonString(s.phpCustomSpecJson)?.director?.ambience
            val hasVoice = state.audioTrack != null
            val speechEnergy = if (hasVoice) audioEngine.speechActivityAt(state.playbackPositionMs) else 0f
            ambientPlayer.updateScene(
                text = "${s.headline} ${s.text} ${s.settingDetails} ${s.phpBackdropKey}",
                explicitAmbienceKey = dirAmb,
                hasVoice = hasVoice,
                voiceAmp = speechEnergy
            )
            ambientPlayer.startLoop()
        }
        lastSfxSlideIdx = -1
        lastPlayedSfxCue = null
        lastPenTickMs = 0L
        triggeredSlideVerdictKeys.clear()
        _uiState.update { it.copy(isPlaying = true) }

        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            var lastWallNanos = System.nanoTime()
            var smoothPosMs = _uiState.value.playbackPositionMs.toDouble()
            while (isActive && _uiState.value.isPlaying) {
                val nowNanos = System.nanoTime()
                val deltaMs = ((nowNanos - lastWallNanos) / 1_000_000.0).coerceIn(0.0, 60.0)
                lastWallNanos = nowNanos

                val curState = _uiState.value
                val duration = curState.totalDurationMs
                // Smooth monotonic clock gently phase-locked to MediaPlayer avoids coarse 150-250ms position stutter!
                smoothPosMs += deltaMs
                if (curState.audioTrack != null && audioEngine.isPlaying()) {
                    val audioPos = audioEngine.currentPositionMs().toDouble()
                    val drift = audioPos - smoothPosMs
                    if (kotlin.math.abs(drift) > 220.0) {
                        smoothPosMs = audioPos
                    } else {
                        smoothPosMs += drift * 0.14
                    }
                }
                val nextPos = smoothPosMs.toLong().coerceAtLeast(0L)

                if (nextPos >= duration) {
                    if (curState.audioTrack != null) audioEngine.pause()
                    bgmEngine.stopLoop()
                    ambientPlayer.stopLoop()
                    _uiState.update {
                        it.copy(isPlaying = false, playbackPositionMs = 0L, beatLevel = 0.35f)
                    }
                    audioEngine.seekTo(0L)
                    break
                }

                val amp = if (curState.audioTrack != null) {
                    audioEngine.amplitudeAt(nextPos)
                } else {
                    val sec = nextPos / 1000f
                    (0.38f + 0.48f * abs(sin(sec * 4.5f))).coerceIn(0.2f, 0.96f)
                }

                _uiState.update { it.copy(playbackPositionMs = nextPos, beatLevel = amp) }

                val updated = _uiState.value
                val hasVoice = updated.audioTrack != null
                if (updated.slides.isNotEmpty()) {
                    val activeIdx = updated.activeSlideIndex
                    val slide = updated.activeSlide
                    val slideProg = ((updated.playbackPositionMs - slide.startMs).toFloat() / slide.durationMs.toFloat())
                        .coerceIn(0f, 1f)

                    // Update live speech-aware BGM & realistic environment ambience auto-ducking on every tick
                    val speechEnergy = if (hasVoice) audioEngine.speechActivityAt(nextPos) else 0f
                    if (updated.bgmEnabled) {
                        bgmEngine.updateState(
                            mood = BgmAutoMatcher.resolveForSlide(slide),
                            speechEnergy = speechEnergy,
                            hasVoice = hasVoice
                        )
                    }
                    ambientPlayer.isEnabled = updated.sfxEnabled || updated.bgmEnabled
                    if (ambientPlayer.isEnabled) {
                        val dirAmb = BlueprintCustomSpec.fromJsonString(slide.phpCustomSpecJson)?.director?.ambience
                        ambientPlayer.updateScene(
                            text = "${slide.headline} ${slide.text} ${slide.settingDetails} ${slide.phpBackdropKey}",
                            explicitAmbienceKey = dirAmb,
                            hasVoice = hasVoice,
                            voiceAmp = speechEnergy
                        )
                    }

                    // Trigger contextual 11-category SFX + Secondary Ambience + Verdict SFX + Social Action SFX
                    if (updated.sfxEnabled) {
                        if (activeIdx != lastSfxSlideIdx) {
                            lastSfxSlideIdx = activeIdx
                            val phpSfxKey = slide.phpSfxKey.takeIf { it.isNotBlank() }
                            val phpSfx = if (updated.phpStudioMode || phpSfxKey != null) {
                                com.example.phpstudio.PhpStudioSfx.fromKey(phpSfxKey)
                                    ?: if (activeIdx == 0) com.example.phpstudio.PhpStudioSfx.TITLE_IN
                                    else com.example.phpstudio.PhpStudioSfx.TRANSITION_SWOOSH
                            } else null
                            if (phpSfx != null) {
                                launch {
                                    com.example.phpstudio.PhpSfxEngine.play(
                                        sfx = phpSfx,
                                        volume = updated.sfxVolume,
                                        duckForVoiceover = hasVoice
                                    )
                                }
                            } else {
                                val isIslamic = SemanticSfxMatcher.isIslamicText(slide.text.lowercase())
                                val cue = SfxCatalog.pickNonRepeating(
                                    candidates = listOf(slide.sfxCue),
                                    previousCue = lastPlayedSfxCue,
                                    isIslamicContext = isIslamic
                                )
                                lastPlayedSfxCue = cue
                                launch { sfxEngine.play(cue, duckForVoiceover = hasVoice) }
                            }
                        }

                        // Secondary mid-scene ambience / action SFX for longer slides (>= 3.2s)
                        val secKey = "${slide.id}_sec"
                        if (slide.durationMs >= 3200L && slideProg >= 0.45f && secKey !in triggeredSlideVerdictKeys) {
                            triggeredSlideVerdictKeys.add(secKey)
                            val secCue = slide.secondarySfxKey.takeIf { it.isNotBlank() }?.let { key ->
                                SfxCatalog.resolveFromJson(key)
                            }
                            if (secCue != null && !secCue.isBgm && secCue != slide.sfxCue) {
                                launch { sfxEngine.play(secCue, duckForVoiceover = hasVoice, gainScale = 0.52f) }
                            }
                        }

                        // Mandatory synced Wrong Buzzer / Correct Ding (only when a box actually has a verdict!)
                        val verdictSeq = FactCheckEngine.sfxSequenceForSlide(slide)
                        verdictSeq.forEachIndexed { vIdx, (cue, delayFrac) ->
                            val key = "${slide.id}_v_${vIdx}_${cue.name}"
                            if (slideProg >= delayFrac && key !in triggeredSlideVerdictKeys) {
                                triggeredSlideVerdictKeys.add(key)
                                launch { sfxEngine.play(cue, duckForVoiceover = hasVoice) }
                            }
                        }

                        // Sequential social action pop-up SFX (Like Pop / Ding / Whoosh / Subscribe Bell)
                        val socialKey = "${slide.id}_social"
                        if (slideProg >= 0.72f && socialKey !in triggeredSlideVerdictKeys) {
                            triggeredSlideVerdictKeys.add(socialKey)
                            val lower = slide.text.lowercase()
                            val hasSocialCue = listOf("ফলো", "কমেন্ট", "শেয়ার", "শেয়ার", "সাবস্ক্রাইব", "follow", "comment", "share", "subscribe")
                                .any { lower.contains(it) }
                            if (hasSocialCue) {
                                val step = SocialActionStep.detectOrRotate(lower, slide.index)
                                launch { sfxEngine.play(step.sfxCue, duckForVoiceover = hasVoice) }
                            }
                        }
                    }
                }
                delay(16L)
            }
        }
    }

    fun pausePlayback() {
        tickerJob?.cancel()
        tickerJob = null
        val curAudioPos = if (_uiState.value.audioTrack != null) audioEngine.currentPositionMs() else -1L
        audioEngine.pause()
        bgmEngine.stopLoop()
        ambientPlayer.stopLoop()
        _uiState.update { state ->
            state.copy(
                isPlaying = false,
                playbackPositionMs = if (curAudioPos >= 0L) curAudioPos.coerceIn(0L, state.totalDurationMs) else state.playbackPositionMs
            )
        }
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _uiState.value.totalDurationMs)
        if (_uiState.value.audioTrack != null) audioEngine.seekTo(clamped)
        lastSfxSlideIdx = -1
        lastPlayedSfxCue = null
        triggeredSlideVerdictKeys.clear()
        val amp = if (_uiState.value.audioTrack != null) audioEngine.amplitudeAt(clamped) else 0.42f
        _uiState.update { it.copy(playbackPositionMs = clamped, beatLevel = amp) }
    }

    fun stepSlide(delta: Int) {
        val slides = _uiState.value.slides
        if (slides.isEmpty()) return
        val nextIdx = (_uiState.value.activeSlideIndex + delta).coerceIn(0, slides.lastIndex)
        seekTo(slides[nextIdx].startMs)
        previewSfx(SfxCueType.FAST_AIR_WHOOSH)
    }

    fun openSlideEditor(slide: MotionSlide) {
        _uiState.update { it.copy(editingSlide = slide) }
    }

    fun closeSlideEditor() {
        _uiState.update { it.copy(editingSlide = null) }
    }

    fun openVisualPlanReview() {
        _uiState.update { it.copy(showVisualPlanReview = true) }
    }

    fun closeVisualPlanReview() {
        _uiState.update { it.copy(showVisualPlanReview = false) }
    }

    fun toggleSlideLock(slideId: String) {
        val list = _uiState.value.slides.mapIndexed { idx, s ->
            if (s.id == slideId) s.copy(isUserLocked = !s.isUserLocked, index = idx) else s.copy(index = idx)
        }
        val toggled = list.firstOrNull { it.id == slideId }
        val banner = when {
            toggled == null -> null
            toggled.isUserLocked -> "স্লাইড #${toggled.index + 1} লক করা হয়েছে 🔒"
            else -> "স্লাইড #${toggled.index + 1} আনলক করা হয়েছে 🔓"
        }
        _uiState.update { it.copy(slides = list, statusBanner = banner) }
        viewModelScope.launch(Dispatchers.IO) { store.saveSlides(list) }
    }

    fun updateSlide(updated: MotionSlide) {
        val list = _uiState.value.slides.mapIndexed { idx, s ->
            if (s.id == updated.id) updated.copy(index = idx, isUserLocked = true) else s.copy(index = idx)
        }
        _uiState.update {
            it.copy(slides = list, editingSlide = null, statusBanner = "Slide #${updated.index + 1} updated & locked 🔒")
        }
        viewModelScope.launch(Dispatchers.IO) { store.saveSlides(list) }
        previewSfx(SfxCueType.BUBBLE_POP)
    }

    fun updateSlideQuick(updated: MotionSlide) {
        val list = _uiState.value.slides.mapIndexed { idx, s ->
            if (s.id == updated.id) updated.copy(index = idx, isUserLocked = true) else s.copy(index = idx)
        }
        _uiState.update { it.copy(slides = list) }
        viewModelScope.launch(Dispatchers.IO) { store.saveSlides(list) }
    }

    fun deleteSlide(slideId: String) {
        val list = _uiState.value.slides
            .filterNot { it.id == slideId }
            .mapIndexed { idx, s -> s.copy(index = idx) }
        _uiState.update {
            it.copy(slides = list, playbackPositionMs = 0L, statusBanner = "Slide removed.")
        }
        viewModelScope.launch(Dispatchers.IO) { store.saveSlides(list) }
    }

    fun moveSlide(fromIndex: Int, toIndex: Int) {
        val current = _uiState.value.slides.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
        val moved = current.removeAt(fromIndex)
        current.add(toIndex, moved)
        var cursor = 0L
        val reindexed = current.mapIndexed { idx, s ->
            val dur = s.durationMs.coerceAtLeast(1000L)
            val updated = s.copy(index = idx, startMs = cursor, endMs = cursor + dur)
            cursor += dur
            updated
        }
        _uiState.update { it.copy(slides = reindexed, statusBanner = "Slide reordered (#${toIndex + 1})") }
        viewModelScope.launch(Dispatchers.IO) { store.saveSlides(reindexed) }
    }

    fun nudgeSlideTiming(slideId: String, startDeltaMs: Long, endDeltaMs: Long) {
        val current = _uiState.value.slides
        val idx = current.indexOfFirst { it.id == slideId }
        if (idx < 0) return
        val s = current[idx]
        val newStart = (s.startMs + startDeltaMs).coerceAtLeast(0L)
        val newEnd = (s.endMs + endDeltaMs).coerceAtLeast(newStart + 500L)
        val updatedList = current.mapIndexed { i, item ->
            if (i == idx) item.copy(startMs = newStart, endMs = newEnd, index = i, isUserLocked = true) else item.copy(index = i)
        }
        _uiState.update { it.copy(slides = updatedList) }
        viewModelScope.launch(Dispatchers.IO) { store.saveSlides(updatedList) }
    }

    fun setSlideTiming(slideId: String, startMs: Long, endMs: Long, rippleNeighbors: Boolean = false) {
        val current = _uiState.value.slides.toMutableList()
        val idx = current.indexOfFirst { it.id == slideId }
        if (idx < 0) return
        val safeStart = startMs.coerceAtLeast(0L)
        val safeEnd = endMs.coerceAtLeast(safeStart + 500L)
        val oldEnd = current[idx].endMs
        current[idx] = current[idx].copy(startMs = safeStart, endMs = safeEnd, index = idx, isUserLocked = true)
        if (rippleNeighbors) {
            if (idx > 0 && current[idx - 1].endMs != safeStart) {
                val prev = current[idx - 1]
                current[idx - 1] = prev.copy(endMs = safeStart.coerceAtLeast(prev.startMs + 500L))
            }
            val endShift = safeEnd - oldEnd
            if (idx < current.lastIndex && endShift != 0L) {
                var cursor = safeEnd
                for (j in (idx + 1) until current.size) {
                    val dur = current[j].durationMs.coerceAtLeast(500L)
                    current[j] = current[j].copy(startMs = cursor, endMs = cursor + dur, index = j)
                    cursor += dur
                }
            }
        }
        val finalized = current.mapIndexed { i, item -> item.copy(index = i) }
        _uiState.update { it.copy(slides = finalized) }
        viewModelScope.launch(Dispatchers.IO) { store.saveSlides(finalized) }
    }

    private fun computeWeightedSyncedSlides(
        slides: List<MotionSlide>,
        targetTotalMs: Long,
        pausesMs: List<Long> = emptyList()
    ): List<MotionSlide> {
        if (slides.isEmpty()) return slides
        return com.example.phpstudio.PhpStudioSyncHelper.smartSyncSlidesToAudio(slides, targetTotalMs, pausesMs)
    }

    /**
     * Automatically re-aligns slides to loaded audio duration using natural spoken-rate weighting
     * (~4–10s per sentence/slide) + 50ms voice-pause snapping. Preserves accurate explicit timestamps.
     */
    private fun autoAlignSlidesIfNeeded(
        slides: List<MotionSlide>,
        audioDurationMs: Long,
        pausesMs: List<Long> = emptyList()
    ): List<MotionSlide> {
        if (slides.isEmpty() || audioDurationMs <= 500L) return slides
        val scriptEnd = slides.maxOfOrNull { it.endMs } ?: 0L
        val diff = kotlin.math.abs(audioDurationMs - scriptEnd)
        val hasOverlapOrBigGap = slides.zipWithNext().any { (a, b) -> b.startMs < a.endMs - 250L || b.startMs - a.endMs > 900L }
        return if (diff > 2000L || hasOverlapOrBigGap) {
            com.example.phpstudio.PhpStudioSyncHelper.smartSyncSlidesToAudio(slides, audioDurationMs, pausesMs)
        } else {
            slides
        }
    }

    fun autoSyncSlidesToAudioPauses() {
        val state = _uiState.value
        val slides = state.slides
        if (slides.isEmpty()) {
            _uiState.update { it.copy(statusBanner = "আগে স্ক্রিপ্ট থেকে স্লাইড তৈরি করুন।") }
            return
        }
        val audioDur = state.audioTrack?.durationMs ?: 0L
        val targetTotalMs = if (audioDur > 500L) audioDur else 0L

        viewModelScope.launch {
            val pauses = if (audioDur > 500L) {
                state.speechPausesMs.ifEmpty { audioEngine.detectedSpeechPausesMs() }
            } else emptyList()
            val synced = withContext(Dispatchers.Default) {
                com.example.phpstudio.PhpStudioSyncHelper.smartSyncSlidesToAudio(slides, targetTotalMs, pauses)
            }

            val finalTotalMs = synced.maxOfOrNull { it.endMs } ?: targetTotalMs
            val avgSec = if (synced.isNotEmpty() && finalTotalMs > 0L) {
                String.format("%.1f", (finalTotalMs / 1000f) / synced.size)
            } else "0"
            val totalSecLabel = com.example.data.formatTimeMs(finalTotalMs)
            _uiState.update {
                it.copy(
                    slides = synced,
                    playbackPositionMs = 0L,
                    statusBanner = if (audioDur > 500L) {
                        "অডিওর ভয়েস পজের সাথে মিলিয়ে ${synced.size}টি স্লাইড (গড়ে ~${avgSec} সেকেন্ড) সিঙ্ক হয়েছে: $totalSecLabel ✓"
                    } else {
                        "কথার স্বাভাবিক গতি অনুযায়ী ${synced.size}টি স্লাইড সাজানো হয়েছে (গড়ে ~${avgSec} সেকেন্ড): $totalSecLabel"
                    }
                )
            }
            if (audioDur > 500L) audioEngine.seekTo(0L)
            withContext(Dispatchers.IO) { store.saveSlides(synced) }
            previewSfx(SfxCueType.CASH_REGISTER_DING)
        }
    }

    fun setAppInfoVisible(visible: Boolean) {
        _uiState.update { it.copy(showAppInfo = visible) }
    }

    fun setRestoreDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showRestoreDialog = visible) }
    }

    fun setProjectsDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showProjectsDialog = visible) }
        if (visible) {
            viewModelScope.launch {
                val list = projectRepo.listProjects()
                _uiState.update { it.copy(savedProjects = list) }
            }
        }
    }

    fun saveCurrentProject(projectName: String, overwriteActive: Boolean = false) {
        val state = _uiState.value
        val existingId = if (overwriteActive && state.activeProjectId.isNotBlank()) state.activeProjectId else null
        viewModelScope.launch {
            val res = projectRepo.saveProject(
                name = projectName,
                scriptText = state.scriptText,
                slides = state.slides,
                aspectRatio = state.aspectRatio,
                showCharacters = state.showCharacters,
                showDualSocialCta = state.showDualSocialCta,
                showDesignGraphics = state.showDesignGraphics,
                showCreatorDeskHost = state.showCreatorDeskHost,
                showLiveBdMap = state.showLiveBdMap,
                sourceAudioFile = audioEngine.cachedFile,
                audioFileName = state.audioTrack?.fileName.orEmpty(),
                existingId = existingId,
                promoteApp = state.promoteApp
            )
            res.onSuccess { summary ->
                withContext(Dispatchers.IO) { store.saveActiveProjectMeta(summary.id, summary.name) }
                val refreshed = projectRepo.listProjects()
                _uiState.update {
                    it.copy(
                        savedProjects = refreshed,
                        activeProjectId = summary.id,
                        activeProjectName = summary.name,
                        statusBanner = "✓ প্রজেক্ট সেভ হয়েছে: ${summary.name}"
                    )
                }
                previewSfx(SfxCueType.SUCCESS_CHIME)
            }.onFailure { err ->
                _uiState.update { it.copy(statusBanner = err.message ?: "প্রজেক্ট সেভ করা যায়নি।") }
            }
        }
    }

    fun openSavedProject(projectId: String) {
        pausePlayback()
        viewModelScope.launch {
            val res = projectRepo.loadProject(projectId)
            res.onSuccess { data ->
                withContext(Dispatchers.IO) {
                    store.saveScript(data.scriptText)
                    store.saveSlides(data.slides)
                    store.saveAspectRatio(data.aspectRatio)
                    store.saveCharactersEnabled(data.showCharacters)
                    store.saveDualSocialCtaEnabled(data.showDualSocialCta)
                    store.saveDesignGraphicsEnabled(data.showDesignGraphics)
                    store.saveCreatorDeskHostEnabled(data.showCreatorDeskHost)
                    store.saveLiveBdMapEnabled(data.showLiveBdMap)
                    store.savePromoteApp(data.promoteApp)
                    store.saveActiveProjectMeta(data.id, data.name)
                }

                // Restore project's isolated audio file (or clear if project had none)
                var loadedAudio: AudioTrackInfo? = null
                if (!data.audioPath.isNullOrBlank()) {
                    val f = java.io.File(data.audioPath)
                    if (f.exists()) {
                        audioEngine.loadAudioFromFile(f, data.audioFileName.ifBlank { f.name })
                            .onSuccess { track ->
                                loadedAudio = track
                                audioEngine.cachedFile?.absolutePath?.let { path ->
                                    withContext(Dispatchers.IO) {
                                        store.savePersistedAudioMeta(path, track.fileName, "")
                                    }
                                }
                            }
                    }
                } else {
                    audioEngine.release()
                    audioEngine.clearPersistedAudioFiles()
                    withContext(Dispatchers.IO) { store.clearPersistedAudioMeta() }
                }

                _uiState.update {
                    it.copy(
                        scriptText = data.scriptText,
                        slides = data.slides,
                        aspectRatio = data.aspectRatio,
                        showCharacters = data.showCharacters,
                        showDualSocialCta = data.showDualSocialCta,
                        showDesignGraphics = data.showDesignGraphics,
                        showCreatorDeskHost = data.showCreatorDeskHost,
                        showLiveBdMap = data.showLiveBdMap,
                        promoteApp = data.promoteApp,
                        audioTrack = loadedAudio,
                        playbackPositionMs = 0L,
                        activeProjectId = data.id,
                        activeProjectName = data.name,
                        showProjectsDialog = false,
                        activeTab = StudioTab.STUDIO,
                        statusBanner = "✓ প্রজেক্ট লোড হয়েছে: ${data.name}"
                    )
                }
                if (loadedAudio != null) applyLiveVoiceGain(_uiState.value)
                previewSfx(SfxCueType.FAST_AIR_WHOOSH)
            }.onFailure { err ->
                _uiState.update { it.copy(statusBanner = err.message ?: "প্রজেক্ট খোলা যায়নি।") }
            }
        }
    }

    fun deleteSavedProject(projectId: String) {
        viewModelScope.launch {
            projectRepo.deleteProject(projectId)
            val refreshed = projectRepo.listProjects()
            val clearedActive = _uiState.value.activeProjectId == projectId
            if (clearedActive) {
                withContext(Dispatchers.IO) { store.clearActiveProjectMeta() }
            }
            _uiState.update {
                it.copy(
                    savedProjects = refreshed,
                    activeProjectId = if (clearedActive) "" else it.activeProjectId,
                    activeProjectName = if (clearedActive) "" else it.activeProjectName,
                    statusBanner = "প্রজেক্ট ডিলিট করা হয়েছে।"
                )
            }
        }
    }

    fun restoreNewProject() {
        pausePlayback()
        VideoExportService.cancel(getApplication())
        audioEngine.release()
        audioEngine.clearPersistedAudioFiles()
        store.clearAll()
        sfxEngine.isEnabled = true
        sfxEngine.volume = 0.80f
        bgmEngine.isEnabled = true
        bgmEngine.volume = 0.55f
        bgmEngine.autoDucking = true
        bgmEngine.duckFloor = 0.24f
        audioEngine.setVoiceGain(1.0f)
        _uiState.value = StudioUiState(
            hostPhotoVersion = HostPhotoProcessor.currentVersion(),
            hasCustomHostPhoto = HostPhotoProcessor.hasCustomPhoto(getApplication()),
            studioBgVersion = StudioBackgroundManager.currentVersion(),
            hasCustomStudioBg = StudioBackgroundManager.hasCustomBackground(getApplication()),
            brandName = store.loadBrandName(),
            brandPhone = store.loadBrandPhone(),
            showStudioWallLogo = store.loadStudioWallLogoEnabled(),
            showCashflowCornerLogo = store.loadCashflowCornerLogoEnabled(),
            isLowRamDevice = VideoExporter.isLowRamDevice(getApplication()),
            statusBanner = "Project restored! Ready for a brand-new video."
        )
        viewModelScope.launch {
            val list = projectRepo.listProjects()
            _uiState.update { it.copy(savedProjects = list) }
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
    }

    fun setPromoteApp(enabled: Boolean) {
        store.savePromoteApp(enabled)
        _uiState.update {
            it.copy(
                promoteApp = enabled,
                statusBanner = if (enabled) {
                    "অ্যাপ প্রোমো চালু — ম্যাচ করা স্লাইড ও app_promo সিনে স্ক্রিনশট দেখাবে।"
                } else {
                    "অ্যাপ প্রোমো বন্ধ — কোনো স্ক্রিনশট, লোগো, নাম বা ডাউনলোড লেখা দেখাবে না।"
                }
            )
        }
    }

    fun setAppScreenshotsDialogVisible(visible: Boolean) {
        if (visible) {
            val ids = AppScreenshotManager.listIds(getApplication())
            _uiState.update {
                it.copy(
                    showAppScreenshotsDialog = true,
                    appScreenshotIds = ids,
                    appScreenshotVersion = AppScreenshotManager.currentVersion()
                )
            }
        } else {
            _uiState.update { it.copy(showAppScreenshotsDialog = false) }
        }
    }

    fun addAppScreenshots(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val app = getApplication<Application>()
            val added = AppScreenshotManager.addImages(app, uris)
            val entries = AppScreenshotManager.listEntries(app)
            val ids = entries.map { it.id }

            // Auto-enable promote_app when user explicitly imports screenshots so they are NOT silently hidden!
            val currentState = _uiState.value
            val enablePromo = if (added > 0 && ids.isNotEmpty()) {
                store.savePromoteApp(true)
                true
            } else {
                currentState.promoteApp
            }

            var updatedSlides = currentState.slides
            var matchInfo = ""
            if (added > 0 && entries.isNotEmpty() && updatedSlides.isNotEmpty()) {
                val res = AppScreenshotMatcher.assignToSlides(
                    slides = updatedSlides,
                    screenshots = entries,
                    mode = AppScreenshotMatcher.Mode.SMART_SCRIPT_MATCH
                )
                updatedSlides = res.slides
                withContext(Dispatchers.IO) { store.saveSlides(updatedSlides) }
                matchInfo = " • ${res.matchedSlideCount} টি অডিও স্লাইডে ম্যাচ হয়েছে"
            }

            _uiState.update {
                it.copy(
                    promoteApp = enablePromo,
                    slides = updatedSlides,
                    appScreenshotIds = ids,
                    appScreenshotVersion = AppScreenshotManager.currentVersion(),
                    statusBanner = if (added > 0) {
                        "✓ $added টি স্ক্রিনশট যোগ হয়েছে (মোট: ${ids.size}/${AppScreenshotManager.MAX_APP_SCREENSHOTS})$matchInfo"
                    } else {
                        "নতুন স্ক্রিনশট যোগ করা যায়নি (সর্বোচ্চ ${AppScreenshotManager.MAX_APP_SCREENSHOTS} টি)।"
                    }
                )
            }
        }
    }

    fun matchScreenshotsToSlides(sequentialAll: Boolean) {
        val app = getApplication<Application>()
        val entries = AppScreenshotManager.listEntries(app)
        val currentSlides = _uiState.value.slides
        if (entries.isEmpty()) {
            _uiState.update { it.copy(statusBanner = "প্রথমে অন্তত ১টি স্ক্রিনশট ইমপোর্ট করুন।") }
            return
        }
        if (currentSlides.isEmpty()) {
            _uiState.update { it.copy(statusBanner = "প্রথমে স্ক্রিপ্ট বা অডিও থেকে স্লাইড তৈরি করুন।") }
            return
        }
        val mode = if (sequentialAll) AppScreenshotMatcher.Mode.SEQUENTIAL_ALL else AppScreenshotMatcher.Mode.SMART_SCRIPT_MATCH
        val res = AppScreenshotMatcher.assignToSlides(currentSlides, entries, mode)
        store.savePromoteApp(true)
        viewModelScope.launch(Dispatchers.IO) { store.saveSlides(res.slides) }
        _uiState.update {
            it.copy(
                promoteApp = true,
                slides = res.slides,
                appScreenshotIds = entries.map { e -> e.id },
                appScreenshotVersion = AppScreenshotManager.currentVersion(),
                statusBanner = if (sequentialAll) {
                    "✓ ${res.assignedScreenshotCount} টি স্ক্রিনশট ক্রমানুসারে ${res.matchedSlideCount} টি অডিও স্লাইডে বসানো হয়েছে!"
                } else {
                    "✓ ${res.assignedScreenshotCount} টি স্ক্রিনশট ${res.matchedSlideCount} টি স্লাইডে ম্যাচ হয়েছে (স্ক্রিপ্ট নাম মিল: ${res.keywordMatchCount} টি)!"
                }
            )
        }
    }

    private fun applyAutoScreenshotMatchIfActive(slides: List<MotionSlide>): List<MotionSlide> {
        if (slides.isEmpty()) return slides
        val entries = AppScreenshotManager.listEntries(getApplication())
        if (entries.isEmpty()) return slides
        return AppScreenshotMatcher.assignToSlides(
            slides = slides,
            screenshots = entries,
            mode = AppScreenshotMatcher.Mode.SMART_SCRIPT_MATCH
        ).slides
    }

    fun moveAppScreenshot(id: String, delta: Int) {
        val ids = AppScreenshotManager.move(getApplication(), id, delta)
        _uiState.update {
            it.copy(
                appScreenshotIds = ids,
                appScreenshotVersion = AppScreenshotManager.currentVersion()
            )
        }
    }

    fun removeAppScreenshot(id: String) {
        val ids = AppScreenshotManager.remove(getApplication(), id)
        val pruned = AppScreenshotMatcher.pruneRemovedIds(_uiState.value.slides, ids.toSet())
        if (pruned !== _uiState.value.slides) {
            viewModelScope.launch(Dispatchers.IO) { store.saveSlides(pruned) }
        }
        _uiState.update {
            it.copy(
                slides = pruned,
                appScreenshotIds = ids,
                appScreenshotVersion = AppScreenshotManager.currentVersion(),
                statusBanner = "স্ক্রিনশট সরানো হয়েছে (বাকি: ${ids.size} টি)।"
            )
        }
    }

    fun clearAppScreenshots() {
        AppScreenshotManager.clearAll(getApplication())
        val pruned = AppScreenshotMatcher.pruneRemovedIds(_uiState.value.slides, emptySet())
        if (pruned !== _uiState.value.slides) {
            viewModelScope.launch(Dispatchers.IO) { store.saveSlides(pruned) }
        }
        _uiState.update {
            it.copy(
                slides = pruned,
                appScreenshotIds = emptyList(),
                appScreenshotVersion = AppScreenshotManager.currentVersion(),
                statusBanner = "সব অ্যাপ স্ক্রিনশট মুছে ফেলা হয়েছে।"
            )
        }
    }

    /**
     * Live playback sync button ("পরের সিন"): cuts the boundary between the currently active
     * slide and the next slide at the exact current playback position.
     */
    fun markNextSceneBoundary() {
        val state = _uiState.value
        val slides = state.slides
        if (slides.size < 2) return
        val curIdx = state.activeSlideIndex
        if (curIdx >= slides.lastIndex) {
            _uiState.update { it.copy(statusBanner = "শেষ সিনে আছেন — আর পরের সিন নেই।") }
            return
        }
        val minStep = 500L
        val rawPos = state.playbackPositionMs
        val curSlide = slides[curIdx]
        val nextSlide = slides[curIdx + 1]
        val clampedPos = rawPos.coerceIn(
            curSlide.startMs + minStep,
            (nextSlide.endMs - minStep).coerceAtLeast(curSlide.startMs + minStep)
        )
        val updated = slides.toMutableList()
        updated[curIdx] = curSlide.copy(endMs = clampedPos)
        updated[curIdx + 1] = nextSlide.copy(startMs = clampedPos)
        store.saveSlides(updated)
        _uiState.update {
            it.copy(
                slides = updated,
                statusBanner = "✓ সিন ${toBengaliDigits(curIdx + 1)} → ${toBengaliDigits(curIdx + 2)} কাটা হয়েছে (${String.format("%.1f", clampedPos / 1000f)}s)"
            )
        }
    }

    /**
     * Adjusts the shared timing boundary between slide[leftIndex] and slide[leftIndex + 1]
     * from a draggable handle on the waveform timeline.
     */
    fun adjustBoundaryMs(leftIndex: Int, newBoundaryMs: Long) {
        val slides = _uiState.value.slides
        if (leftIndex < 0 || leftIndex >= slides.lastIndex) return
        val minStep = 400L
        val left = slides[leftIndex]
        val right = slides[leftIndex + 1]
        val minAllowed = left.startMs + minStep
        val maxAllowed = (right.endMs - minStep).coerceAtLeast(minAllowed)
        val safeMs = newBoundaryMs.coerceIn(minAllowed, maxAllowed)
        val updated = slides.toMutableList()
        updated[leftIndex] = left.copy(endMs = safeMs)
        updated[leftIndex + 1] = right.copy(startMs = safeMs)
        store.saveSlides(updated)
        _uiState.update { it.copy(slides = updated) }
    }

    /**
     * Imports an offline `.srt` subtitle file via zero-permission SAF OpenDocument URI
     * and applies its timestamps (and text if counts differ) automatically.
     */
    fun importSrtFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val content = getApplication<Application>().contentResolver.openInputStream(uri)
                        ?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() }
                        ?: error("SRT ফাইল পড়া যায়নি।")
                    val cues = SrtParser.parse(content)
                    require(cues.isNotEmpty()) { "SRT ফাইলে কোনো বৈধ টাইমস্ট্যাম্প পাওয়া যায়নি।" }
                    cues
                }
            }
            result.onSuccess { cues ->
                val current = _uiState.value.slides
                val updatedRaw = SrtParser.applyToSlides(cues, current)
                val updated = applyAutoScreenshotMatchIfActive(updatedRaw)
                store.saveSlides(updated)
                val updatedScript = if (current.size != cues.size) {
                    cues.joinToString("\n") { it.text }
                } else {
                    _uiState.value.scriptText
                }
                if (current.size != cues.size) store.saveScript(updatedScript)
                _uiState.update {
                    it.copy(
                        slides = updated,
                        scriptText = updatedScript,
                        silenceSplitProposals = emptyList(),
                        statusBanner = "✓ SRT থেকে ${cues.size} টি সিনের সময় স্বয়ংক্রিয়ভাবে বসানো হয়েছে!"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(statusBanner = err.message ?: "SRT ইমপোর্ট ব্যর্থ হয়েছে।") }
            }
        }
    }

    /**
     * Analyzes the loaded audio's real 50ms PCM speech envelope to propose silence-based split points.
     */
    fun detectSilenceSplits() {
        val proposals = audioEngine.detectSilenceSplitsMs(
            minSilenceMs = 450L,
            energyThreshold = 0.14f,
            minSegmentMs = 1800L
        )
        _uiState.update {
            it.copy(
                silenceSplitProposals = proposals,
                statusBanner = if (proposals.isNotEmpty()) {
                    "বিরতি পাওয়া গেছে: ${proposals.size} টি সিন ভাগের প্রস্তাব তৈরি!"
                } else {
                    "এই অডিওতে বড় কোনো বিরতি পাওয়া যায়নি।"
                }
            )
        }
    }

    fun applySilenceSplits() {
        val state = _uiState.value
        val splits = state.silenceSplitProposals.sorted()
        val totalMs = state.audioTrack?.durationMs ?: state.totalDurationMs
        if (splits.isEmpty() || totalMs <= 0L) return

        val boundaries = buildList {
            add(0L)
            splits.filter { it in 500L until (totalMs - 500L) }.forEach { add(it) }
            add(totalMs)
        }
        if (boundaries.size < 2) return

        val existing = state.slides
        val targetSegs = boundaries.size - 1
        val updated = (0 until targetSegs).map { i ->
            val start = boundaries[i]
            val end = boundaries[i + 1].coerceAtLeast(start + 500L)
            val src = existing.getOrNull(i)
            if (src != null) {
                src.copy(index = i, startMs = start, endMs = end, stepNumberLabel = toBengaliDigits(i + 1))
            } else {
                MotionSlide(
                    index = i,
                    startMs = start,
                    endMs = end,
                    text = "সিন ${toBengaliDigits(i + 1)}",
                    stepNumberLabel = toBengaliDigits(i + 1),
                    sceneType = "content"
                )
            }
        }
        store.saveSlides(updated)
        _uiState.update {
            it.copy(
                slides = updated,
                silenceSplitProposals = emptyList(),
                statusBanner = "✓ বিরতি অনুযায়ী ${updated.size} টি সিন ভাগ করা হয়েছে!"
            )
        }
    }

    fun dismissSilenceSplits() {
        _uiState.update { it.copy(silenceSplitProposals = emptyList()) }
    }

    fun dismissPromoteAppWarning() {
        _uiState.update { it.copy(showPromoteAppWarningDialog = false, pendingAppPromoCount = 0) }
    }

    fun confirmExportStrippingAppPromo() {
        val state = _uiState.value
        _uiState.update { it.copy(showPromoteAppWarningDialog = false, pendingAppPromoCount = 0) }
        val plan = SceneStripHelper.stripAppPromoScenes(state.slides)
        if (plan.keptSlides.isEmpty()) {
            _uiState.update {
                it.copy(exportState = ExportState.Error("সব সিনই app_promo — export করার মতো content সিন নেই।"))
            }
            return
        }
        dispatchExportRequest(
            state = state,
            exportSlides = plan.keptSlides,
            excludedAudioRangesMs = plan.excludedAudioRangesMs
        )
    }

    fun startExport() {
        val state = _uiState.value
        if (state.slides.isEmpty()) {
            _uiState.update { it.copy(exportState = ExportState.Error("Generate at least one slide before exporting.")) }
            return
        }
        val promoCount = state.slides.count { it.isAppPromo }
        if (!state.promoteApp && promoCount > 0) {
            _uiState.update {
                it.copy(
                    showPromoteAppWarningDialog = true,
                    pendingAppPromoCount = promoCount
                )
            }
            return
        }
        dispatchExportRequest(
            state = state,
            exportSlides = state.slides,
            excludedAudioRangesMs = emptyList()
        )
    }

    private fun dispatchExportRequest(
        state: StudioUiState,
        exportSlides: List<MotionSlide>,
        excludedAudioRangesMs: List<Pair<Long, Long>>
    ) {
        pausePlayback()
        AppAnalyticsTracker.logExportStarted(
            aspectRatio = state.aspectRatio.name,
            quality = state.exportQuality.name,
            fps = state.exportFps,
            includesAudio = state.exportIncludeAudio
        )
        val slidesEndMs = exportSlides.maxOfOrNull { it.endMs } ?: 4000L
        val exportDurationMs = if (excludedAudioRangesMs.isNotEmpty()) {
            slidesEndMs.coerceAtLeast(1000L)
        } else if (state.exportIncludeAudio) {
            maxOf(slidesEndMs, state.audioTrack?.durationMs ?: 0L).coerceAtLeast(1000L)
        } else {
            slidesEndMs.coerceAtLeast(1000L)
        }
        val req = VideoExportService.ExportRequest(
            slides = exportSlides,
            aspectRatio = state.aspectRatio,
            audioFile = if (state.exportIncludeAudio) audioEngine.cachedFile else null,
            waveform = state.audioTrack?.waveform ?: FloatArray(0),
            totalDurationMs = exportDurationMs,
            showCharacters = state.showCharacters,
            showDualSocialCta = state.showDualSocialCta,
            showDesignGraphics = state.showDesignGraphics,
            showCreatorDeskHost = state.showCreatorDeskHost,
            showLiveBdMap = state.showLiveBdMap,
            brandName = state.brandName.trim().ifBlank { LocalDraftStore.DEFAULT_BRAND_NAME },
            brandPhone = state.brandPhone.trim().ifBlank { LocalDraftStore.DEFAULT_BRAND_PHONE },
            showStudioWallLogo = false,
            showCashflowCornerLogo = false,
            studioBgVersion = state.studioBgVersion,
            exportFps = state.exportFps,
            exportQuality = state.exportQuality,
            exportCodec = state.exportCodec,
            includeAudio = state.exportIncludeAudio,
            sfxEnabled = state.exportIncludeAudio && state.sfxEnabled,
            sfxVolume = state.sfxVolume,
            voiceVolume = state.voiceVolume,
            autoBoostVoice = state.autoBoostVoice,
            bgmEnabled = state.exportIncludeAudio && state.bgmEnabled,
            bgmVolume = state.bgmVolume,
            autoDuckingEnabled = state.autoDuckingEnabled,
            duckDepth = state.duckDepth,
            promoteApp = state.promoteApp,
            excludedAudioRangesMs = excludedAudioRangesMs,
            phpStudioMode = state.phpStudioMode,
            phpStudioThemeKey = state.phpStudioTheme.key
        )
        VideoExportService.start(getApplication(), req)
    }

    fun cancelExport() {
        VideoExportService.cancel(getApplication())
        _uiState.update { it.copy(exportState = ExportState.Idle) }
    }

    fun resetExportState() {
        VideoExportService.resetState()
        _uiState.update { it.copy(exportState = ExportState.Idle) }
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
        bgmEngine.release()
        ambientPlayer.release()
        audioEngine.release()
    }
}
