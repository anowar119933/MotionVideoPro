package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AspectRatioMode
import com.example.data.AudioTrackInfo
import com.example.data.ExportState
import com.example.data.FactCheckEngine
import com.example.data.KeywordMatcher
import com.example.data.LocalDraftStore
import com.example.data.MotionSlide
import com.example.data.SemanticSfxMatcher
import com.example.data.SfxCatalog
import com.example.data.SfxCueType
import com.example.data.StudioTab
import com.example.data.TextRevealStyle
import com.example.graphics.SocialActionStep
import com.example.media.AudioEngine
import com.example.media.SfxEngine
import com.example.media.VideoExporter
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
    val showCharacters: Boolean = false,
    val showDualSocialCta: Boolean = true,
    val showDesignGraphics: Boolean = true,
    val showCreatorDeskHost: Boolean = true,
    val sfxEnabled: Boolean = true,
    val sfxVolume: Float = 0.75f,
    val exportFps: Int = 30,
    val audioTrack: AudioTrackInfo? = null,
    val isLoadingAudio: Boolean = false,
    val isPlaying: Boolean = false,
    val playbackPositionMs: Long = 0L,
    val beatLevel: Float = 0.45f,
    val editingSlide: MotionSlide? = null,
    val showAppInfo: Boolean = false,
    val showRestoreDialog: Boolean = false,
    val exportState: ExportState = ExportState.Idle,
    val statusBanner: String? = null
) {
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
            text = "নতুন স্ক্রিপ্ট পেস্ট করুন অথবা Demo বাটনে ট্যাপ করে প্রিভিউ দেখুন।"
        )
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val store = LocalDraftStore(application)
    private val audioEngine = AudioEngine(application)
    private val sfxEngine = SfxEngine()
    private val videoExporter = VideoExporter(application)

    private val _uiState = MutableStateFlow(
        StudioUiState(
            scriptText = store.loadScript(),
            slides = store.loadSlides(),
            aspectRatio = store.loadAspectRatio(),
            showCharacters = store.loadCharactersEnabled(),
            showDualSocialCta = store.loadDualSocialCtaEnabled(),
            showDesignGraphics = store.loadDesignGraphicsEnabled(),
            showCreatorDeskHost = store.loadCreatorDeskHostEnabled(),
            sfxEnabled = store.loadSfxEnabled(),
            sfxVolume = store.loadSfxVolume(),
            exportFps = store.loadExportFps()
        )
    )
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private var tickerJob: Job? = null
    private var exportJob: Job? = null
    private var lastSfxSlideIdx: Int = -1
    private var lastPlayedSfxCue: SfxCueType? = null
    private var lastPenTickMs: Long = 0L
    private val triggeredSlideVerdictKeys = mutableSetOf<String>()

    init {
        sfxEngine.isEnabled = _uiState.value.sfxEnabled
        sfxEngine.volume = _uiState.value.sfxVolume
    }

    fun selectTab(tab: StudioTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun updateScriptText(newText: String) {
        _uiState.update { it.copy(scriptText = newText) }
        store.saveScript(newText)
    }

    fun loadDemoScript() {
        val demo = KeywordMatcher.SAMPLE_DEMO_SCRIPT
        val generated = KeywordMatcher.parseScript(demo)
        _uiState.update {
            it.copy(
                scriptText = demo,
                slides = generated,
                playbackPositionMs = 0L,
                statusBanner = "Loaded ${generated.size} demo slides!"
            )
        }
        store.saveScript(demo)
        store.saveSlides(generated)
        previewSfx(SfxCueType.COIN_CHIME)
    }

    fun generateSlidesFromScript(): Int {
        val parsed = KeywordMatcher.parseScript(_uiState.value.scriptText)
        if (parsed.isEmpty()) {
            _uiState.update { it.copy(statusBanner = "Add at least one script line first.") }
            return 0
        }
        _uiState.update {
            it.copy(
                slides = parsed,
                playbackPositionMs = 0L,
                activeTab = StudioTab.STUDIO,
                statusBanner = "Generated ${parsed.size} live-motion 3D slides!"
            )
        }
        store.saveSlides(parsed)
        previewSfx(SfxCueType.WHOOSH)
        return parsed.size
    }

    fun setAspectRatio(mode: AspectRatioMode) {
        _uiState.update { it.copy(aspectRatio = mode) }
        store.saveAspectRatio(mode)
    }

    fun setCharactersEnabled(enabled: Boolean) {
        _uiState.update { it.copy(showCharacters = enabled) }
        store.saveCharactersEnabled(enabled)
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

    fun setSfxEnabled(enabled: Boolean) {
        sfxEngine.isEnabled = enabled
        _uiState.update { it.copy(sfxEnabled = enabled) }
        store.saveSfxEnabled(enabled)
        if (enabled) previewSfx(SfxCueType.POP)
    }

    fun setSfxVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        sfxEngine.volume = clamped
        _uiState.update { it.copy(sfxVolume = clamped) }
        store.saveSfxVolume(clamped)
    }

    fun setExportFps(fps: Int) {
        val clean = if (fps >= 60) 60 else 30
        _uiState.update { it.copy(exportFps = clean) }
        store.saveExportFps(clean)
    }

    fun previewSfx(type: SfxCueType) {
        viewModelScope.launch { sfxEngine.play(type) }
    }

    fun loadAudioUri(uri: Uri) {
        viewModelScope.launch {
            pausePlayback()
            _uiState.update { it.copy(isLoadingAudio = true, statusBanner = "Loading audio into device RAM...") }
            val result = audioEngine.loadAudio(uri)
            result.onSuccess { track ->
                _uiState.update {
                    it.copy(
                        audioTrack = track,
                        isLoadingAudio = false,
                        playbackPositionMs = 0L,
                        statusBanner = "Loaded ${track.fileName}"
                    )
                }
                previewSfx(SfxCueType.POP)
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
        _uiState.update {
            it.copy(
                audioTrack = null,
                playbackPositionMs = 0L,
                statusBanner = "Audio cleared from RAM."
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
            audioEngine.seekTo(_uiState.value.playbackPositionMs)
            audioEngine.play()
        }
        lastSfxSlideIdx = -1
        lastPlayedSfxCue = null
        lastPenTickMs = 0L
        triggeredSlideVerdictKeys.clear()
        _uiState.update { it.copy(isPlaying = true) }

        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            var lastWallMs = System.currentTimeMillis()
            while (isActive && _uiState.value.isPlaying) {
                val nowWall = System.currentTimeMillis()
                val delta = (nowWall - lastWallMs).coerceIn(0L, 120L)
                lastWallMs = nowWall

                val curState = _uiState.value
                val duration = curState.totalDurationMs
                val nextPos = if (curState.audioTrack != null && audioEngine.isPlaying()) {
                    audioEngine.currentPositionMs()
                } else {
                    curState.playbackPositionMs + delta
                }

                if (nextPos >= duration) {
                    if (curState.audioTrack != null) audioEngine.pause()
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

                // Trigger contextual 11-category SFX + Mandatory Fact-Check Right/Wrong SFX + Social Action SFX
                val updated = _uiState.value
                if (updated.sfxEnabled && updated.slides.isNotEmpty()) {
                    val activeIdx = updated.activeSlideIndex
                    val slide = updated.activeSlide
                    val hasVoice = updated.audioTrack != null
                    val slideProg = ((updated.playbackPositionMs - slide.startMs).toFloat() / slide.durationMs.toFloat())
                        .coerceIn(0f, 1f)

                    if (activeIdx != lastSfxSlideIdx) {
                        lastSfxSlideIdx = activeIdx
                        val isIslamic = SemanticSfxMatcher.isIslamicText(slide.text.lowercase())
                        val cue = SfxCatalog.pickNonRepeating(
                            candidates = listOf(slide.sfxCue),
                            previousCue = lastPlayedSfxCue,
                            isIslamicContext = isIslamic
                        )
                        lastPlayedSfxCue = cue
                        launch { sfxEngine.play(cue, duckForVoiceover = hasVoice) }
                    }

                    // Synced text-box entrance / writing sound effects (TEXT_POP / TYPEWRITER / PEN_WRITING)
                    val phraseCount = FactCheckEngine.splitPhrasesForVerdict(slide.text).size.coerceAtLeast(1)
                    for (pIdx in 0 until phraseCount) {
                        val enterAt = pIdx * 0.14f
                        val boxKey = "${slide.id}_txtbox_$pIdx"
                        if (slideProg >= enterAt && boxKey !in triggeredSlideVerdictKeys) {
                            triggeredSlideVerdictKeys.add(boxKey)
                            val txtCue = when {
                                pIdx == 0 && slide.textReveal == TextRevealStyle.PEN_WRITE -> SfxCueType.PEN_WRITING
                                pIdx % 2 == 1 -> SfxCueType.TEXT_POP
                                else -> SfxCueType.SOFT_TAP
                            }
                            launch { sfxEngine.play(txtCue, duckForVoiceover = hasVoice) }
                        }
                    }
                    if (slide.textReveal == TextRevealStyle.PEN_WRITE && slideProg in 0.08f..0.72f) {
                        val nowMs = updated.playbackPositionMs
                        if (nowMs - lastPenTickMs >= 520L) {
                            lastPenTickMs = nowMs
                            launch { sfxEngine.play(SfxCueType.TYPEWRITER, duckForVoiceover = hasVoice) }
                        }
                    }

                    // Mandatory synced Wrong Buzzer / Correct Ding (supports comparison slides sequentially!)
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
                delay(32L)
            }
        }
    }

    fun pausePlayback() {
        tickerJob?.cancel()
        tickerJob = null
        audioEngine.pause()
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _uiState.value.totalDurationMs)
        if (_uiState.value.audioTrack != null) audioEngine.seekTo(clamped)
        _uiState.update { it.copy(playbackPositionMs = clamped, beatLevel = audioEngine.amplitudeAt(clamped)) }
    }

    fun stepSlide(delta: Int) {
        val slides = _uiState.value.slides
        if (slides.isEmpty()) return
        val nextIdx = (_uiState.value.activeSlideIndex + delta).coerceIn(0, slides.lastIndex)
        seekTo(slides[nextIdx].startMs + 80L)
        previewSfx(SfxCueType.WHOOSH)
    }

    fun openSlideEditor(slide: MotionSlide) {
        _uiState.update { it.copy(editingSlide = slide) }
    }

    fun closeSlideEditor() {
        _uiState.update { it.copy(editingSlide = null) }
    }

    fun updateSlide(updated: MotionSlide) {
        val list = _uiState.value.slides.mapIndexed { idx, s ->
            if (s.id == updated.id) updated.copy(index = idx) else s.copy(index = idx)
        }
        _uiState.update {
            it.copy(slides = list, editingSlide = null, statusBanner = "Slide #${updated.index + 1} updated!")
        }
        store.saveSlides(list)
        previewSfx(SfxCueType.POP)
    }

    fun updateSlideQuick(updated: MotionSlide) {
        val list = _uiState.value.slides.mapIndexed { idx, s ->
            if (s.id == updated.id) updated.copy(index = idx) else s.copy(index = idx)
        }
        _uiState.update { it.copy(slides = list) }
        store.saveSlides(list)
    }

    fun deleteSlide(slideId: String) {
        val list = _uiState.value.slides
            .filterNot { it.id == slideId }
            .mapIndexed { idx, s -> s.copy(index = idx) }
        _uiState.update {
            it.copy(slides = list, playbackPositionMs = 0L, statusBanner = "Slide removed.")
        }
        store.saveSlides(list)
    }

    fun nudgeSlideTiming(slideId: String, startDeltaMs: Long, endDeltaMs: Long) {
        val current = _uiState.value.slides
        val idx = current.indexOfFirst { it.id == slideId }
        if (idx < 0) return
        val s = current[idx]
        val newStart = (s.startMs + startDeltaMs).coerceAtLeast(0L)
        val newEnd = (s.endMs + endDeltaMs).coerceAtLeast(newStart + 500L)
        val updatedList = current.mapIndexed { i, item ->
            if (i == idx) item.copy(startMs = newStart, endMs = newEnd, index = i) else item.copy(index = i)
        }
        _uiState.update { it.copy(slides = updatedList) }
        store.saveSlides(updatedList)
    }

    fun setSlideTiming(slideId: String, startMs: Long, endMs: Long) {
        val current = _uiState.value.slides
        val idx = current.indexOfFirst { it.id == slideId }
        if (idx < 0) return
        val safeStart = startMs.coerceAtLeast(0L)
        val safeEnd = endMs.coerceAtLeast(safeStart + 500L)
        val updatedList = current.mapIndexed { i, item ->
            if (i == idx) item.copy(startMs = safeStart, endMs = safeEnd, index = i) else item.copy(index = i)
        }
        _uiState.update { it.copy(slides = updatedList) }
        store.saveSlides(updatedList)
    }

    fun autoSyncSlidesToAudioPauses() {
        val state = _uiState.value
        val slides = state.slides
        if (slides.isEmpty()) {
            _uiState.update { it.copy(statusBanner = "Generate slides first before auto-syncing.") }
            return
        }
        val boundaries = audioEngine.detectSlideBoundariesMs(slides.size, state.totalDurationMs)
        val synced = slides.mapIndexed { i, s ->
            val st = boundaries.getOrElse(i) { s.startMs }
            val en = boundaries.getOrElse(i + 1) { st + 3000L }.coerceAtLeast(st + 500L)
            s.copy(startMs = st, endMs = en, index = i)
        }
        _uiState.update {
            it.copy(
                slides = synced,
                playbackPositionMs = 0L,
                statusBanner = if (state.audioTrack != null) {
                    "Auto-synced ${synced.size} slides to voiceover pauses!"
                } else {
                    "Evenly spaced ${synced.size} slides (load audio for pause detection)."
                }
            )
        }
        store.saveSlides(synced)
        previewSfx(SfxCueType.COIN_CHIME)
    }

    fun setAppInfoVisible(visible: Boolean) {
        _uiState.update { it.copy(showAppInfo = visible) }
    }

    fun setRestoreDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showRestoreDialog = visible) }
    }

    fun restoreNewProject() {
        pausePlayback()
        exportJob?.cancel()
        exportJob = null
        audioEngine.release()
        store.clearAll()
        sfxEngine.isEnabled = true
        sfxEngine.volume = 0.75f
        _uiState.value = StudioUiState(
            statusBanner = "Project restored! Ready for a brand-new video."
        )
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
    }

    fun startExport() {
        val state = _uiState.value
        if (state.slides.isEmpty()) {
            _uiState.update { it.copy(exportState = ExportState.Error("Generate at least one slide before exporting.")) }
            return
        }
        pausePlayback()
        exportJob?.cancel()
        exportJob = viewModelScope.launch {
            _uiState.update { it.copy(exportState = ExportState.Rendering(0.01f, "Starting ${state.exportFps} FPS video render...")) }
            val result = videoExporter.exportToMp4(
                slides = state.slides,
                aspectRatio = state.aspectRatio,
                audioFile = audioEngine.cachedFile,
                waveform = state.audioTrack?.waveform ?: FloatArray(0),
                totalDurationMs = state.totalDurationMs,
                showCharacters = state.showCharacters,
                showDualSocialCta = state.showDualSocialCta,
                showDesignGraphics = state.showDesignGraphics,
                showCreatorDeskHost = state.showCreatorDeskHost,
                exportFps = state.exportFps,
                sfxEnabled = state.sfxEnabled,
                sfxVolume = state.sfxVolume,
                onProgress = { prog, msg ->
                    _uiState.update { it.copy(exportState = ExportState.Rendering(prog, msg)) }
                }
            )
            result.onSuccess { res ->
                val note = if (res.includesAudio) {
                    "Synced video + audio MP4 saved to Movies/MotionVideoPro!"
                } else {
                    "Clean watermark-free video saved to Movies/MotionVideoPro!"
                }
                _uiState.update {
                    it.copy(
                        exportState = ExportState.Success(res.uri, res.fileName, res.sizeBytes),
                        statusBanner = note
                    )
                }
                previewSfx(SfxCueType.COIN_CHIME)
            }.onFailure { err ->
                if (err is kotlinx.coroutines.CancellationException) {
                    _uiState.update { it.copy(exportState = ExportState.Idle, statusBanner = "Export cancelled.") }
                } else {
                    _uiState.update { it.copy(exportState = ExportState.Error(err.message ?: "Export failed.")) }
                }
            }
        }
    }

    fun cancelExport() {
        exportJob?.cancel()
        exportJob = null
        _uiState.update { it.copy(exportState = ExportState.Idle) }
    }

    fun resetExportState() {
        _uiState.update { it.copy(exportState = ExportState.Idle) }
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
        exportJob?.cancel()
        audioEngine.release()
    }
}
