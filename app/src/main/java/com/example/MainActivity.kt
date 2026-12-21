package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Style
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import com.example.ads.AdaptiveBannerAd
import com.example.ads.AdMobManager
import com.example.data.ExportState
import com.example.data.StudioTab
import com.example.ui.StudioViewModel
import com.example.ui.components.AppInfoDialog
import com.example.ui.components.ExportScreen
import com.example.ui.components.GuidePageScreen
import com.example.ui.components.MotionVideoProLogo
import com.example.ui.components.PremiumVersionDialog
import com.example.ui.components.ScriptEditorScreen
import com.example.ui.components.SlideCustomizerSheet
import com.example.ui.components.SlidesGalleryScreen
import com.example.ui.components.StudioPreviewScreen
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.MotionVideoProTheme
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AdMobManager.initialize(this)
        setContent {
            MotionVideoProTheme {
                MotionVideoProApp()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        AdMobManager.maybeShowAppOpenAd(this)
    }
}

@Composable
private fun MotionVideoProApp(viewModel: StudioViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val copiedPromptMsg = stringResource(R.string.btn_copied_prompt)
    val activity = LocalContext.current as? ComponentActivity

    // Zero-permission SAF audio file picker (supports MP3, WAV, M4A)
    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.loadAudioUri(uri)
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

    // Keep AdMob aware of active video rendering so fullscreen ads never interrupt encoding
    LaunchedEffect(uiState.exportState) {
        val state = uiState.exportState
        AdMobManager.isExportingVideo = state is ExportState.Rendering
        if (state is ExportState.Success && activity != null) {
            AdMobManager.maybeShowInterstitial(activity)
        }
    }

    // Automatically show the Premium Order popup every 5 minutes while app is active
    // (never interrupts active video exporting or another open dialog/sheet)
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                delay(5L * 60L * 1000L)
                val current = viewModel.uiState.value
                val busyExporting = current.exportState is ExportState.Rendering
                val dialogOpen = current.showPremiumDialog ||
                    current.showAppInfo ||
                    current.showRestoreDialog ||
                    current.editingSlide != null
                if (!busyExporting && !dialogOpen) {
                    viewModel.setPremiumDialogVisible(true)
                }
            }
        }
    }

    // Back handler returns secondary tabs to Studio preview
    if (uiState.activeTab != StudioTab.STUDIO) {
        BackHandler { viewModel.selectTab(StudioTab.STUDIO) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = StudioBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                StudioTopHeader(
                    onPremiumClick = { viewModel.setPremiumDialogVisible(true) },
                    onInfoClick = { viewModel.setAppInfoVisible(true) },
                    onRestoreClick = { viewModel.setRestoreDialogVisible(true) }
                )
            },
            bottomBar = {
                if (!useRail) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Separate Banner 1 (main tabs) and Banner 2 (Export tab) above navigation bar
                        val bannerUnit = if (uiState.activeTab == StudioTab.EXPORT) {
                            AdMobManager.BANNER_EXPORT_ID
                        } else {
                            AdMobManager.BANNER_MAIN_ID
                        }
                        AdaptiveBannerAd(adUnitId = bannerUnit)
                        StudioBottomBar(
                            activeTab = uiState.activeTab,
                            slideCount = uiState.slides.size,
                            onSelectTab = viewModel::selectTab
                        )
                    }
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
                            onOpenScript = { viewModel.selectTab(StudioTab.SCRIPT) }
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
                            onLoadDemoScript = viewModel::loadDemoScript,
                            onGenerateSlides = {
                                val count = viewModel.generateSlidesFromScript()
                                if (count > 0 && activity != null) {
                                    AdMobManager.maybeShowInterstitial(activity)
                                }
                            }
                        )

                        StudioTab.SLIDES -> SlidesGalleryScreen(
                            slides = uiState.slides,
                            activeSlideIndex = uiState.activeSlideIndex,
                            totalDurationMs = uiState.totalDurationMs,
                            onEditSlide = viewModel::openSlideEditor,
                            onDeleteSlide = viewModel::deleteSlide,
                            onJumpToSlide = { slide ->
                                viewModel.seekTo(slide.startMs + 80L)
                                viewModel.selectTab(StudioTab.STUDIO)
                            },
                            onNudgeTiming = viewModel::nudgeSlideTiming,
                            onSetTiming = viewModel::setSlideTiming,
                            onAutoSyncAudio = viewModel::autoSyncSlidesToAudioPauses,
                            onQuickUpdateSlide = viewModel::updateSlideQuick,
                            onPreviewSfx = viewModel::previewSfx,
                            onLoadDemo = viewModel::loadDemoScript
                        )

                        StudioTab.EXPORT -> ExportScreen(
                            uiState = uiState,
                            onSelectAspect = viewModel::setAspectRatio,
                            onToggleCharacters = viewModel::setCharactersEnabled,
                            onToggleDualSocialCta = viewModel::setDualSocialCtaEnabled,
                            onToggleDesignGraphics = viewModel::setDesignGraphicsEnabled,
                            onToggleCreatorDeskHost = viewModel::setCreatorDeskHostEnabled,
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
                            onResetBrandIdentity = viewModel::resetBrandIdentity,
                            onToggleSfx = viewModel::setSfxEnabled,
                            onSfxVolumeChange = viewModel::setSfxVolume,
                            onPreviewSfx = viewModel::previewSfx,
                            onSelectExportFps = viewModel::setExportFps,
                            onSelectExportQuality = viewModel::setExportQuality,
                            onSelectExportCodec = viewModel::setExportCodec,
                            onToggleExportIncludeAudio = viewModel::setExportIncludeAudio,
                            onAutoSyncAudio = viewModel::autoSyncSlidesToAudioPauses,
                            onStartExport = viewModel::startExport,
                            onCancelExport = viewModel::cancelExport,
                            onResetExport = {
                                if (activity != null) {
                                    AdMobManager.maybeShowRewardedInterstitial(
                                        activity = activity,
                                        onFinished = viewModel::resetExportState
                                    )
                                } else {
                                    viewModel.resetExportState()
                                }
                            },
                            onWatchRewardedAd = {
                                if (activity != null) {
                                    AdMobManager.showRewardedAd(
                                        activity = activity,
                                        onRewardEarned = {
                                            viewModel.showMessage("ধন্যবাদ! আপনার সাপোর্ট সফলভাবে গ্রহণ হয়েছে ✓")
                                        },
                                        onUnavailableOrClosed = {
                                            viewModel.showMessage("এই মুহূর্তে ভিডিও বিজ্ঞাপন পাওয়া যায়নি।")
                                        }
                                    )
                                }
                            }
                        )

                        StudioTab.GUIDE -> GuidePageScreen(
                            onOpenScriptTab = { viewModel.selectTab(StudioTab.SCRIPT) },
                            onOpenPremiumDialog = { viewModel.setPremiumDialogVisible(true) },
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

    // App Info Modal Dialog (displays package ID com.digitalit24.motionvideopro)
    if (uiState.showAppInfo) {
        AppInfoDialog(onDismiss = { viewModel.setAppInfoVisible(false) })
    }

    // Premium Version Dialog (ad-free lifetime + WhatsApp 01601188166)
    if (uiState.showPremiumDialog) {
        PremiumVersionDialog(
            onDismiss = { viewModel.setPremiumDialogVisible(false) },
            onShowMessage = viewModel::showMessage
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

    // Reference unused string cleanly for clipboard feedback helper
    LaunchedEffect(copiedPromptMsg) { /* bound */ }
}

@Composable
private fun StudioTopHeader(
    onPremiumClick: () -> Unit,
    onInfoClick: () -> Unit,
    onRestoreClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(StudioSurface, StudioBg)
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MotionVideoProLogo(iconSize = 26.dp, compact = true)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                androidx.compose.material3.Surface(
                    onClick = onPremiumClick,
                    shape = RoundedCornerShape(10.dp),
                    color = GoldPrimary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("header_premium_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = "প্রিমিয়াম ভার্সন অর্ডার করুন",
                            tint = InkDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "প্রিমিয়াম",
                                fontSize = 9.5.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkDark,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "অর্ডার করুন",
                                fontSize = 8.sp,
                                lineHeight = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                androidx.compose.material3.Surface(
                    onClick = onRestoreClick,
                    shape = RoundedCornerShape(10.dp),
                    color = GoldPrimary.copy(alpha = 0.14f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .border(1.dp, GoldPrimary.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .testTag("restore_new_project_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Restore / New Project",
                            tint = GoldPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "New",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                IconButton(
                    onClick = onInfoClick,
                    modifier = Modifier.testTag("app_info_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = stringResource(R.string.cd_app_info),
                        tint = CyanPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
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
        StudioTab.entries.forEach { tab ->
            val selected = activeTab == tab
            val icon = tabIcon(tab, selected)
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                icon = {
                    if (tab == StudioTab.SLIDES && slideCount > 0) {
                        BadgedBox(badge = {
                            Badge(containerColor = GoldPrimary, contentColor = InkDark) {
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
                    selectedTextColor = CyanPrimary,
                    indicatorColor = CyanPrimary,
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
        StudioTab.entries.forEach { tab ->
            val selected = activeTab == tab
            val icon = tabIcon(tab, selected)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    if (tab == StudioTab.SLIDES && slideCount > 0) {
                        BadgedBox(badge = {
                            Badge(containerColor = GoldPrimary, contentColor = InkDark) {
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
                    selectedTextColor = CyanPrimary,
                    indicatorColor = CyanPrimary,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}

private fun tabIcon(tab: StudioTab, selected: Boolean) = when (tab) {
    StudioTab.STUDIO -> if (selected) Icons.Filled.MovieCreation else Icons.Outlined.MovieCreation
    StudioTab.SCRIPT -> if (selected) Icons.Filled.EditNote else Icons.Outlined.EditNote
    StudioTab.SLIDES -> if (selected) Icons.Filled.Style else Icons.Outlined.Style
    StudioTab.EXPORT -> if (selected) Icons.Filled.FileDownload else Icons.Outlined.FileDownload
    StudioTab.GUIDE -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
}
