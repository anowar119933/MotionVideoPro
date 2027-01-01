package com.example

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.analytics.AppAnalyticsTracker
import com.example.data.ExportState
import com.example.data.StudioTab
import com.example.licensing.LicenseManager
import com.example.licensing.LicenseState
import com.example.ui.StudioViewModel
import com.example.ui.components.AppInfoDialog
import com.example.ui.components.AppScreenshotsDialog
import com.example.ui.components.BangladeshMapExplorerDialog
import com.example.ui.components.ExportScreen
import com.example.ui.components.FacebookAdStudioScreen
import com.example.ui.components.GuidePageScreen
import com.example.ui.components.LicenseActivationScreen
import com.example.ui.components.MotionVideoProLogo
import com.example.ui.components.ProjectsDialog
import com.example.ui.components.ScriptEditorScreen
import com.example.ui.components.SlideCustomizerSheet
import com.example.ui.components.SlidesGalleryScreen
import com.example.ui.components.StudioPreviewScreen
import com.example.ui.components.VisualPlanReviewDialog
import com.example.ui.components.PremiumCompactBoxButton
import com.example.ui.theme.BtnAmberGold
import com.example.ui.theme.BtnAmberGoldDeep
import com.example.ui.theme.BtnEmerald
import com.example.ui.theme.BtnEmeraldDeep
import com.example.ui.theme.BtnIndigo
import com.example.ui.theme.BtnOceanCyan
import com.example.ui.theme.BtnRoseCrimson
import com.example.ui.theme.BtnRoyalBlue
import com.example.ui.theme.BtnRoyalBlueDeep
import com.example.ui.theme.BtnSunsetOrange
import com.example.ui.theme.BtnSunsetOrangeDeep
import com.example.ui.theme.BtnViolet
import com.example.ui.theme.BtnVioletDeep
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.MotionVideoProTheme
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBgAccent
import com.example.ui.theme.StudioBgMid
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            val prefs = remember { getSharedPreferences("motion_ui_prefs", MODE_PRIVATE) }
            val uiThemeModeState = remember {
                mutableStateOf(
                    com.example.ui.theme.AppUiThemeMode.fromPref(prefs.getString("ui_theme_mode", null))
                )
            }
            MotionVideoProTheme(themeMode = uiThemeModeState.value) {
                val scope = rememberCoroutineScope()
                val context = LocalContext.current
                var licenseState by remember {
                    mutableStateOf<LicenseState>(
                        if (LicenseManager.isLicenseGateEnabled()) LicenseState.Checking
                        else LicenseState.Unlocked
                    )
                }

                LaunchedEffect(Unit) {
                    if (LicenseManager.isLicenseGateEnabled()) {
                        licenseState = LicenseManager.verifySavedLicense(context)
                    }
                }

                when (val ls = licenseState) {
                    LicenseState.Unlocked -> {
                        MotionVideoProApp(
                            uiThemeMode = uiThemeModeState.value,
                            onSelectUiThemeMode = { mode ->
                                uiThemeModeState.value = mode
                                prefs.edit().putString("ui_theme_mode", mode.prefValue).apply()
                            }
                        )
                    }
                    LicenseState.Checking -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(listOf(StudioBg, StudioBgAccent, StudioBg))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                MotionVideoProLogo(iconSize = 46.dp)
                                CircularProgressIndicator(color = GoldPrimary)
                                Text(
                                    text = "লাইসেন্স যাচাই করা হচ্ছে...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    is LicenseState.NeedsActivation -> {
                        LicenseActivationScreen(
                            state = ls,
                            onActivate = { rawPhone ->
                                licenseState = ls.copy(isSubmitting = true, message = "")
                                scope.launch {
                                    val res = LicenseManager.requestActivation(context, rawPhone)
                                    licenseState = if (res.ok && res.status == "approved") {
                                        LicenseState.Unlocked
                                    } else {
                                        LicenseState.NeedsActivation(
                                            savedPhone = LicenseManager.normalizePhone(rawPhone),
                                            status = res.status,
                                            message = res.message,
                                            remainingAttempts = res.remainingAttempts,
                                            isSubmitting = false
                                        )
                                    }
                                }
                            },
                            onRefreshStatus = { rawPhone ->
                                licenseState = ls.copy(isSubmitting = true, message = "")
                                scope.launch {
                                    val normalized = LicenseManager.normalizePhone(rawPhone)
                                    val res = if (normalized.isNotBlank()) {
                                        LicenseManager.requestActivation(context, normalized)
                                    } else null
                                    licenseState = if (res != null && res.ok && res.status == "approved") {
                                        LicenseState.Unlocked
                                    } else if (res != null) {
                                        LicenseState.NeedsActivation(
                                            savedPhone = normalized,
                                            status = res.status,
                                            message = res.message,
                                            remainingAttempts = res.remainingAttempts,
                                            isSubmitting = false
                                        )
                                    } else {
                                        LicenseManager.verifySavedLicense(context)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
        window.decorView.post {
            AppAnalyticsTracker.init(this)
            AppAnalyticsTracker.logAppOpen()
            AppAnalyticsTracker.logScreenView("STUDIO")
        }
    }
}

@Composable
private fun MotionVideoProApp(
    viewModel: StudioViewModel = viewModel(),
    uiThemeMode: com.example.ui.theme.AppUiThemeMode = com.example.ui.theme.AppUiThemeMode.CLASSIC,
    onSelectUiThemeMode: (com.example.ui.theme.AppUiThemeMode) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val copiedPromptMsg = stringResource(R.string.btn_copied_prompt)
    val context = LocalContext.current
    val activity = context as? Activity
    val isExporting = uiState.exportState is ExportState.Rendering

    // Keep screen awake while video export is actively rendering
    DisposableEffect(isExporting, context) {
        val window = activity?.window
        if (isExporting) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Runtime notification permission on Android 13+ for foreground export progress
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        // Proceed with export whether granted or declined (service still runs gracefully)
        viewModel.startExport()
    }

    // Runtime storage permission on Android 9 & below for saving MP4 into Movies/MotionVideoPro
    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startExport()
        } else {
            viewModel.showMessage("ভিডিও সেভ করতে Storage permission প্রয়োজন (Android 9 বা তার নিচে)।")
        }
    }

    val proceedWithExport: () -> Unit = {
        when {
            Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED -> {
                storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED -> {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            else -> {
                viewModel.startExport()
            }
        }
    }

    val requestPermissionsAndExport: () -> Unit = {
        proceedWithExport()
    }

    // Zero-permission SAF audio file picker (supports MP3, WAV, M4A)
    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.loadAudioUri(uri)
        }
    }

    // Zero-permission SAF SRT subtitle file picker
    val srtPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importSrtFromUri(uri)
        }
    }

    // Zero-permission Android Photo Picker multi-select for 10+ app workflow screenshots
    val appScreenshotsPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 30)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addAppScreenshots(uris)
        }
    }

    // Zero-permission Android Photo Picker for manual Creator Desk Host photo replacement
    val hostPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateCustomHostPhoto(uri)
        }
    }

    // Zero-permission Android Photo Picker for custom Studio Background image (keeps all 3 lights!)
    val studioBgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateCustomStudioBg(uri)
        }
    }

    // Show transient status snackbars
    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    // Back handler returns secondary tabs to Studio preview
    if (uiState.activeTab != StudioTab.STUDIO) {
        BackHandler { viewModel.selectTab(StudioTab.STUDIO) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(StudioBg, StudioBgMid, StudioBgAccent, StudioBg)
                )
            )
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                StudioTopHeader(
                    onProjectsClick = { viewModel.setProjectsDialogVisible(true) },
                    onFbAdClick = { viewModel.setFbAdStudioVisible(true) },
                    onMapClick = { viewModel.setBdMapExplorerVisible(true) },
                    onInfoClick = { viewModel.setAppInfoVisible(true) },
                    onRestoreClick = { viewModel.setRestoreDialogVisible(true) }
                )
            },
            bottomBar = {
                if (!useRail) {
                    StudioBottomBar(
                        activeTab = uiState.activeTab,
                        slideCount = uiState.slides.size,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    StudioSideRail(
                        activeTab = uiState.activeTab,
                        slideCount = uiState.slides.size,
                        onSelectTab = viewModel::selectTab
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    when (uiState.activeTab) {
                        StudioTab.STUDIO -> StudioPreviewScreen(
                            uiState = uiState,
                            onSelectAspect = viewModel::setAspectRatio,
                            onTogglePlay = viewModel::togglePlayback,
                            onSeek = viewModel::seekTo,
                            onPrevSlide = { viewModel.stepSlide(-1) },
                            onNextSlide = { viewModel.stepSlide(1) },
                            onPickAudio = { audioPicker.launch(arrayOf("audio/*")) },
                            onEditActiveSlide = {
                                if (uiState.slides.isNotEmpty()) {
                                    viewModel.openSlideEditor(uiState.activeSlide)
                                }
                            },
                            onNudgeActiveSlide = { ds, de ->
                                if (uiState.slides.isNotEmpty()) {
                                    viewModel.nudgeSlideTiming(uiState.activeSlide.id, ds, de)
                                }
                            },
                            onAutoSyncAudio = viewModel::autoSyncSlidesToAudioPauses,
                            onLoadDemo = viewModel::loadDemoScript,
                            onOpenScript = { viewModel.selectTab(StudioTab.SCRIPT) },
                            onToggleCharacters = viewModel::setCharactersEnabled,
                            onToggleDesignGraphics = viewModel::setDesignGraphicsEnabled,
                            onToggleCreatorDeskHost = viewModel::setCreatorDeskHostEnabled,
                            onToggleCashflowCornerLogo = viewModel::setCashflowCornerLogoEnabled,
                            onTogglePromoteApp = viewModel::setPromoteApp,
                            onOpenAppScreenshots = { viewModel.setAppScreenshotsDialogVisible(true) },
                            onMarkNextScene = viewModel::markNextSceneBoundary,
                            onDragBoundaryMs = viewModel::adjustBoundaryMs,
                            onImportSrt = { srtPicker.launch(arrayOf("application/x-subrip", "text/plain", "*/*")) },
                            onDetectSilence = viewModel::detectSilenceSplits,
                            onApplySilenceSplits = viewModel::applySilenceSplits,
                            onDismissSilenceSplits = viewModel::dismissSilenceSplits,
                            onToggleSafeZone = viewModel::setFbSafeZoneVisible,
                            onUpdateActiveSlide = viewModel::updateSlideQuick,
                            onPreviewSfx = viewModel::previewSfx,
                            onAutoRematchAll = viewModel::autoRematchAllSlides,
                            onOpenVisualPlanReview = viewModel::openVisualPlanReview,
                            onTogglePhpStudioMode = viewModel::setPhpStudioMode,
                            onSelectPhpTheme = viewModel::setPhpStudioTheme
                        )

                        StudioTab.SCRIPT -> ScriptEditorScreen(
                            uiState = uiState,
                            onScriptChange = viewModel::updateScriptText,
                            onPickAudio = { audioPicker.launch(arrayOf("audio/*")) },
                            onClearAudio = viewModel::clearAudio,
                            onTogglePlay = viewModel::togglePlayback,
                            onAutoSyncAudio = viewModel::autoSyncSlidesToAudioPauses,
                            onPromptCopied = {
                                viewModel.showMessage(copiedPromptMsg)
                            },
                            onShowMessage = viewModel::showMessage,
                            onLoadDemoScript = viewModel::loadDemoScript,
                            onLoadCashflowPreset = viewModel::loadCashflowPreset,
                            onLoadPhpDemoScript = viewModel::loadPhpDemoScript,
                            onClearScript = viewModel::clearScript,
                            onTogglePhpStudioMode = viewModel::setPhpStudioMode,
                            onSelectPhpTheme = viewModel::setPhpStudioTheme,
                            onGenerateSlides = {
                                viewModel.generateSlidesFromScriptAsync()
                            }
                        )

                        StudioTab.SLIDES -> SlidesGalleryScreen(
                            slides = uiState.slides,
                            activeSlideIndex = uiState.activeSlideIndex,
                            totalDurationMs = uiState.totalDurationMs,
                            onEditSlide = viewModel::openSlideEditor,
                            onDeleteSlide = viewModel::deleteSlide,
                            onJumpToSlide = { slide ->
                                viewModel.seekTo(slide.startMs)
                                viewModel.selectTab(StudioTab.STUDIO)
                            },
                            onNudgeTiming = viewModel::nudgeSlideTiming,
                            onSetTiming = viewModel::setSlideTiming,
                            onAutoSyncAudio = viewModel::autoSyncSlidesToAudioPauses,
                            onQuickUpdateSlide = viewModel::updateSlideQuick,
                            onPreviewSfx = viewModel::previewSfx,
                            onLoadDemo = viewModel::loadDemoScript,
                            onOpenVisualPlanReview = viewModel::openVisualPlanReview,
                            onMoveSlide = viewModel::moveSlide
                        )

                        StudioTab.EXPORT -> ExportScreen(
                            uiState = uiState,
                            onSelectAspect = viewModel::setAspectRatio,
                            onToggleCharacters = viewModel::setCharactersEnabled,
                            onToggleDualSocialCta = viewModel::setDualSocialCtaEnabled,
                            onToggleDesignGraphics = viewModel::setDesignGraphicsEnabled,
                            onToggleCreatorDeskHost = viewModel::setCreatorDeskHostEnabled,
                            onToggleLiveBdMap = viewModel::setLiveBdMapEnabled,
                            onOpenBdMapExplorer = { viewModel.setBdMapExplorerVisible(true) },
                            onPickHostPhoto = {
                                hostPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onResetHostPhoto = viewModel::resetDefaultHostPhoto,
                            onPickStudioBg = {
                                studioBgPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onResetStudioBg = viewModel::resetDefaultStudioBg,
                            onBrandNameChange = viewModel::updateBrandName,
                            onBrandPhoneChange = viewModel::updateBrandPhone,
                            onToggleStudioWallLogo = viewModel::setStudioWallLogoEnabled,
                            onToggleCashflowCornerLogo = viewModel::setCashflowCornerLogoEnabled,
                            onTogglePromoteApp = viewModel::setPromoteApp,
                            onOpenAppScreenshots = { viewModel.setAppScreenshotsDialogVisible(true) },
                            onResetBrandIdentity = viewModel::resetBrandIdentity,
                            onToggleSfx = viewModel::setSfxEnabled,
                            onSfxVolumeChange = viewModel::setSfxVolume,
                            onPreviewSfx = viewModel::previewSfx,
                            onVoiceVolumeChange = viewModel::setVoiceVolume,
                            onToggleAutoBoostVoice = viewModel::setAutoBoostVoice,
                            onApplyRecommendedBoost = viewModel::applyRecommendedVoiceBoost,
                            onToggleBgm = viewModel::setBgmEnabled,
                            onBgmVolumeChange = viewModel::setBgmVolume,
                            onToggleAutoDucking = viewModel::setAutoDuckingEnabled,
                            onDuckDepthChange = viewModel::setDuckDepth,
                            onPreviewBgmMood = viewModel::previewBgmMood,
                            onSelectExportFps = viewModel::setExportFps,
                            onSelectExportQuality = viewModel::setExportQuality,
                            onSelectExportCodec = viewModel::setExportCodec,
                            onToggleExportIncludeAudio = viewModel::setExportIncludeAudio,
                            onAutoSyncAudio = viewModel::autoSyncSlidesToAudioPauses,
                            onStartExport = requestPermissionsAndExport,
                            onCancelExport = viewModel::cancelExport,
                            onResetExport = viewModel::resetExportState,
                            onTogglePhpStudioMode = viewModel::setPhpStudioMode,
                            onSelectPhpTheme = viewModel::setPhpStudioTheme
                        )

                        StudioTab.GUIDE -> GuidePageScreen(
                            onOpenScriptTab = { viewModel.selectTab(StudioTab.SCRIPT) },
                            onPromptCopied = {
                                viewModel.showMessage(copiedPromptMsg)
                            }
                        )
                    }
                }
            }
        }
    }

    // Slide Customizer Bottom Sheet
    val editing = uiState.editingSlide
    if (editing != null) {
        SlideCustomizerSheet(
            slide = editing,
            onDismiss = viewModel::closeSlideEditor,
            onSave = viewModel::updateSlide
        )
    }

    // Offline Visual Plan Review & Edit Screen
    if (uiState.showVisualPlanReview) {
        VisualPlanReviewDialog(
            slides = uiState.slides,
            totalDurationMs = uiState.totalDurationMs,
            onDismiss = viewModel::closeVisualPlanReview,
            onUpdateSlideLocked = viewModel::updateSlideQuick,
            onToggleLock = viewModel::toggleSlideLock,
            onSetTiming = viewModel::setSlideTiming,
            onNudgeTiming = viewModel::nudgeSlideTiming,
            onAutoSyncAudio = viewModel::autoSyncSlidesToAudioPauses,
            onRematchUnlocked = viewModel::autoRematchAllSlides,
            onOpenFullEditor = { slide ->
                viewModel.closeVisualPlanReview()
                viewModel.openSlideEditor(slide)
            },
            onPreviewSlide = { slide ->
                viewModel.closeVisualPlanReview()
                viewModel.seekTo(slide.startMs)
                viewModel.selectTab(StudioTab.STUDIO)
            }
        )
    }

    // App Info Modal Dialog (displays package ID com.digitalit24.motionvideopro)
    if (uiState.showAppInfo) {
        AppInfoDialog(
            currentThemeMode = uiThemeMode,
            onSelectThemeMode = onSelectUiThemeMode,
            onDismiss = { viewModel.setAppInfoVisible(false) }
        )
    }

    // Complete Bangladesh Live Map & Division/District/Thana Directory Dialog
    if (uiState.showBdMapExplorer) {
        BangladeshMapExplorerDialog(
            onDismiss = { viewModel.setBdMapExplorerVisible(false) },
            onInsertLocationIntoScript = viewModel::insertLocationIntoScript
        )
    }

    // Multi-Project Save / Open / Update / Delete Manager Dialog
    if (uiState.showProjectsDialog) {
        ProjectsDialog(
            savedProjects = uiState.savedProjects,
            activeProjectId = uiState.activeProjectId,
            activeProjectName = uiState.activeProjectName,
            onSaveNew = { name -> viewModel.saveCurrentProject(name, overwriteActive = false) },
            onOverwriteActive = { name -> viewModel.saveCurrentProject(name, overwriteActive = true) },
            onOpenProject = viewModel::openSavedProject,
            onDeleteProject = viewModel::deleteSavedProject,
            onDismiss = { viewModel.setProjectsDialogVisible(false) }
        )
    }

    // 100% Offline Facebook Ad Studio (no AI API, no external keys)
    if (uiState.showFbAdStudio) {
        FacebookAdStudioScreen(
            draft = uiState.fbAdDraft,
            imageVersion = uiState.fbAdImageVersion,
            audioTrack = uiState.audioTrack,
            brandName = uiState.brandName,
            brandPhone = uiState.brandPhone,
            showCharacters = uiState.showCharacters,
            showDualSocialCta = uiState.showDualSocialCta,
            showDesignGraphics = uiState.showDesignGraphics,
            showCreatorDeskHost = uiState.showCreatorDeskHost,
            showLiveBdMap = uiState.showLiveBdMap,
            showStudioWallLogo = uiState.showStudioWallLogo,
            showCashflowCornerLogo = uiState.showCashflowCornerLogo,
            studioBgVersion = uiState.studioBgVersion,
            onUpdateDraft = viewModel::updateFbAdDraft,
            onAddImages = viewModel::addFbAdImages,
            onMoveImage = viewModel::moveFbAdImage,
            onRemoveImage = viewModel::removeFbAdImage,
            onPickAudio = { audioPicker.launch(arrayOf("audio/*")) },
            onClearAudio = viewModel::clearAudio,
            onGenerateAndOpenPreview = viewModel::applyFbAdSlidesAndOpenPreview,
            onExportVideo = viewModel::applyFbAdSlidesAndExport,
            onShowMessage = viewModel::showMessage,
            onDismiss = { viewModel.setFbAdStudioVisible(false) }
        )
    }

    // Restore / New Project Confirmation Dialog
    if (uiState.showRestoreDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { viewModel.setRestoreDialogVisible(false) },
            containerColor = StudioSurface,
            title = {
                Text(
                    text = "Restore / New Project?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This clears the loaded audio from RAM, empties the script box, removes all slides, and resets local drafts so you can start a fresh video immediately.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                androidx.compose.material3.Button(
                    onClick = viewModel::restoreNewProject,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = CyanPrimary,
                        contentColor = InkDark
                    ),
                    modifier = Modifier.testTag("confirm_restore_button")
                ) {
                    Text("Restore Now", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { viewModel.setRestoreDialogVisible(false) }
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Dedicated App Workflow Screenshots Manager Dialog (10–30 screenshots)
    if (uiState.showAppScreenshotsDialog) {
        AppScreenshotsDialog(
            screenshotIds = uiState.appScreenshotIds,
            screenshotVersion = uiState.appScreenshotVersion,
            promoteApp = uiState.promoteApp,
            onTogglePromoteApp = viewModel::setPromoteApp,
            onPickImages = {
                appScreenshotsPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onMoveUp = { id -> viewModel.moveAppScreenshot(id, -1) },
            onMoveDown = { id -> viewModel.moveAppScreenshot(id, 1) },
            onRemove = viewModel::removeAppScreenshot,
            onClearAll = viewModel::clearAppScreenshots,
            onDismiss = { viewModel.setAppScreenshotsDialogVisible(false) },
            matchedSlideCount = uiState.slides.count { it.promoImages.isNotEmpty() },
            totalSlideCount = uiState.slides.size,
            onAutoMatchSlides = { viewModel.matchScreenshotsToSlides(sequentialAll = false) },
            onSequentialAllSlides = { viewModel.matchScreenshotsToSlides(sequentialAll = true) }
        )
    }

    // Pre-export warning when promote_app == false but app_promo scenes exist
    if (uiState.showPromoteAppWarningDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = viewModel::dismissPromoteAppWarning,
            containerColor = StudioSurface,
            title = {
                Text(
                    text = "সতর্কবার্তা: app_promo সিন পাওয়া গেছে",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "বর্তমানে promote_app বন্ধ আছে, কিন্তু প্রজেক্টে ${uiState.pendingAppPromoCount} টি app_promo সিন রয়েছে।\n\nঅনুমতি দিলে এক্সপোর্টের সময় ওই সিন এবং সংশ্লিষ্ট অডিওর অংশ দুটোই বাদ দিয়ে বাকি content ভিডিও এক্সপোর্ট করা হবে।",
                    color = TextSecondary
                )
            },
            confirmButton = {
                androidx.compose.material3.Button(
                    onClick = viewModel::confirmExportStrippingAppPromo,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = InkDark
                    ),
                    modifier = Modifier.testTag("confirm_strip_promo_export_button")
                ) {
                    Text("বাদ দিয়ে এক্সপোর্ট করুন", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = viewModel::dismissPromoteAppWarning,
                    modifier = Modifier.testTag("cancel_strip_promo_export_button")
                ) {
                    Text("বাতিল", color = TextSecondary)
                }
            }
        )
    }

    // Reference unused string cleanly for clipboard feedback helper
    LaunchedEffect(copiedPromptMsg) { /* bound */ }
}

private const val VOICE_CRAFT_URL = "https://voicecraft.com.bd/sign-up?ref=S3YHWXFO"
private const val GOOGLE_CHROME_PACKAGE = "com.android.chrome"

private fun openUrlInChrome(context: Context, url: String) {
    val uri = Uri.parse(url)
    val chromeIntent = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage(GOOGLE_CHROME_PACKAGE)
        if (context !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    try {
        context.startActivity(chromeIntent)
    } catch (_: ActivityNotFoundException) {
        try {
            val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(fallbackIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                context.getString(R.string.msg_browser_not_found),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

@Composable
private fun StudioTopHeader(
    onProjectsClick: () -> Unit,
    onFbAdClick: () -> Unit,
    onMapClick: () -> Unit,
    onInfoClick: () -> Unit,
    onRestoreClick: () -> Unit
) {
    val context = LocalContext.current
    val textToAudioLabel = stringResource(R.string.btn_text_to_audio_generate)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(StudioSurface, StudioBgMid.copy(alpha = 0.92f))
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MotionVideoProLogo(iconSize = 26.dp, compact = true)

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                PremiumCompactBoxButton(
                    text = "Projects",
                    icon = Icons.Default.FolderOpen,
                    accentStart = BtnAmberGold,
                    accentEnd = BtnAmberGoldDeep,
                    onClick = onProjectsClick,
                    modifier = Modifier.testTag("open_projects_button")
                )
                PremiumCompactBoxButton(
                    text = "New",
                    icon = Icons.Default.Refresh,
                    accentStart = BtnSunsetOrange,
                    accentEnd = BtnSunsetOrangeDeep,
                    onClick = onRestoreClick,
                    modifier = Modifier.testTag("restore_new_project_button")
                )
            }
        }

        Surface(
            onClick = { openUrlInChrome(context, VOICE_CRAFT_URL) },
            shape = RoundedCornerShape(12.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(12.dp),
                    ambientColor = BtnEmerald.copy(alpha = 0.35f),
                    spotColor = BtnOceanCyan.copy(alpha = 0.40f)
                )
                .testTag("text_to_audio_generate_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(BtnEmerald, BtnOceanCyan, BtnRoyalBlue)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .background(Color.White, RoundedCornerShape(7.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.RecordVoiceOver,
                        contentDescription = null,
                        tint = BtnEmeraldDeep,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = textToAudioLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = textToAudioLabel,
                    tint = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun StudioBottomBar(
    activeTab: StudioTab,
    slideCount: Int,
    onSelectTab: (StudioTab) -> Unit
) {
    NavigationBar(
        containerColor = StudioSurface,
        windowInsets = WindowInsets.navigationBars,
        modifier = Modifier.border(width = 1.dp, color = StudioBorder, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
    ) {
        val essentialTabs = listOf(StudioTab.STUDIO, StudioTab.SCRIPT, StudioTab.SLIDES, StudioTab.EXPORT, StudioTab.GUIDE)
        essentialTabs.forEach { tab ->
            val selected = activeTab == tab
            val icon = tabIcon(tab, selected)
            val tabColor = tabAccentColor(tab)
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                icon = {
                    if (tab == StudioTab.SLIDES && slideCount > 0) {
                        BadgedBox(badge = {
                            Badge(containerColor = BtnRoseCrimson, contentColor = InkDark) {
                                Text("$slideCount", fontWeight = FontWeight.Bold)
                            }
                        }) {
                            Icon(imageVector = icon, contentDescription = tab.label)
                        }
                    } else {
                        Icon(imageVector = icon, contentDescription = tab.label)
                    }
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = InkDark,
                    selectedTextColor = TextPrimary,
                    indicatorColor = tabColor,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}

@Composable
private fun StudioSideRail(
    activeTab: StudioTab,
    slideCount: Int,
    onSelectTab: (StudioTab) -> Unit
) {
    NavigationRail(
        containerColor = StudioSurface,
        modifier = Modifier
            .fillMaxHeight()
            .border(width = 1.dp, color = StudioBorder)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Spacer(modifier = Modifier.size(12.dp))
        val essentialTabs = listOf(StudioTab.STUDIO, StudioTab.SCRIPT, StudioTab.SLIDES, StudioTab.EXPORT, StudioTab.GUIDE)
        essentialTabs.forEach { tab ->
            val selected = activeTab == tab
            val icon = tabIcon(tab, selected)
            val tabColor = tabAccentColor(tab)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    if (tab == StudioTab.SLIDES && slideCount > 0) {
                        BadgedBox(badge = {
                            Badge(containerColor = BtnRoseCrimson, contentColor = InkDark) {
                                Text("$slideCount", fontWeight = FontWeight.Bold)
                            }
                        }) {
                            Icon(imageVector = icon, contentDescription = tab.label)
                        }
                    } else {
                        Icon(imageVector = icon, contentDescription = tab.label)
                    }
                },
                label = { Text(tab.label) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = InkDark,
                    selectedTextColor = TextPrimary,
                    indicatorColor = tabColor,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}

private fun tabAccentColor(tab: StudioTab) = when (tab) {
    StudioTab.STUDIO -> BtnRoyalBlue
    StudioTab.SCRIPT -> BtnIndigo
    StudioTab.SLIDES -> BtnViolet
    StudioTab.EXPORT -> BtnEmerald
    StudioTab.GUIDE -> BtnSunsetOrange
}

private fun tabIcon(tab: StudioTab, selected: Boolean) = when (tab) {
    StudioTab.STUDIO -> if (selected) Icons.Filled.MovieCreation else Icons.Outlined.MovieCreation
    StudioTab.SCRIPT -> if (selected) Icons.Filled.EditNote else Icons.Outlined.EditNote
    StudioTab.SLIDES -> if (selected) Icons.Filled.Style else Icons.Outlined.Style
    StudioTab.EXPORT -> if (selected) Icons.Filled.FileDownload else Icons.Outlined.FileDownload
    StudioTab.GUIDE -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
}
