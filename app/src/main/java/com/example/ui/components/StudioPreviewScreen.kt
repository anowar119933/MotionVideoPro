package com.example.ui.components

import android.graphics.RectF
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AspectRatioMode
import com.example.data.BgmAutoMatcher
import com.example.data.MotionSlide
import com.example.data.SfxCueType
import com.example.data.formatSlideRange
import com.example.data.formatTimeMs
import com.example.graphics.SlideCanvasRenderer
import com.example.ui.StudioUiState
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StudioPreviewScreen(
    uiState: StudioUiState,
    onSelectAspect: (AspectRatioMode) -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    onPrevSlide: () -> Unit,
    onNextSlide: () -> Unit,
    onPickAudio: () -> Unit,
    onEditActiveSlide: () -> Unit,
    onNudgeActiveSlide: (Long, Long) -> Unit = { _, _ -> },
    onAutoSyncAudio: () -> Unit = {},
    onLoadDemo: () -> Unit,
    onOpenScript: () -> Unit,
    onToggleCharacters: (Boolean) -> Unit = {},
    onToggleDesignGraphics: (Boolean) -> Unit = {},
    onToggleCreatorDeskHost: (Boolean) -> Unit = {},
    onUpdateActiveSlide: (MotionSlide) -> Unit = {},
    onPreviewSfx: (SfxCueType) -> Unit = {},
    onAutoRematchAll: () -> Unit = {},
    onLoadMotionDemo: () -> Unit = onLoadDemo,
    onLoadEditorialDemo: () -> Unit = onLoadDemo,
    onApplyVisualPresetAll: (com.example.data.VisualPresetTheme) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember(context) { SlideCanvasRenderer(context) }

    // Continuous smooth idle animation phase so 3D icons breathe & wobble even while paused
    val idleTransition = rememberInfiniteTransition(label = "preview_idle_3d")
    val idlePhase by idleTransition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 60_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "idle_time"
    )

    val activeSlide = uiState.activeSlide
    val slideProgress = if (uiState.slides.isEmpty()) {
        (idlePhase % 4.5f) / 4.5f
    } else if (!uiState.isPlaying && uiState.playbackPositionMs == 0L) {
        (idlePhase % 4.0f) / 4.0f
    } else {
        ((uiState.playbackPositionMs - activeSlide.startMs).toFloat() / activeSlide.durationMs.toFloat())
            .coerceIn(0f, 1f)
    }
    val renderTimeSec = if (uiState.isPlaying) {
        uiState.playbackPositionMs / 1000f
    } else {
        idlePhase
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Compact Aspect Ratio Switcher + Audio Status Chip Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .background(StudioSurface, RoundedCornerShape(14.dp))
                    .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AspectRatioMode.entries.forEach { mode ->
                    val selected = uiState.aspectRatio == mode
                    Box(
                        modifier = Modifier
                            .height(42.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (selected) CyanPrimary else Color.Transparent)
                            .clickable { onSelectAspect(mode) }
                            .padding(horizontal = 12.dp)
                            .testTag("aspect_${mode.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.AspectRatio,
                                contentDescription = null,
                                tint = if (selected) InkDark else TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = mode.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) InkDark else TextSecondary
                            )
                        }
                    }
                }
            }

            Surface(
                onClick = onPickAudio,
                shape = RoundedCornerShape(14.dp),
                color = if (uiState.audioTrack != null) CyanPrimary.copy(alpha = 0.14f) else StudioSurface,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .border(
                        1.dp,
                        if (uiState.audioTrack != null) CyanPrimary.copy(alpha = 0.6f) else StudioBorder,
                        RoundedCornerShape(14.dp)
                    )
                    .testTag("preview_pick_audio_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AudioFile,
                        contentDescription = stringResource(R.string.cd_pick_audio),
                        tint = if (uiState.audioTrack != null) CyanPrimary else GoldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = uiState.audioTrack?.fileName ?: "Load Audio",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (uiState.audioTrack != null) TextPrimary else GoldPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 120.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick live toggle pills right on the Studio screen (Characters, Logos/Icons, Host)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                Triple("চরিত্র", uiState.showCharacters, onToggleCharacters) to "quick_toggle_characters",
                Triple("লোগো/আইকন", uiState.showDesignGraphics, onToggleDesignGraphics) to "quick_toggle_graphics",
                Triple("হোস্ট", uiState.showCreatorDeskHost, onToggleCreatorDeskHost) to "quick_toggle_host"
            ).forEach { (item, tag) ->
                val (label, enabled, callback) = item
                Surface(
                    onClick = { callback(!enabled) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (enabled) CyanPrimary.copy(alpha = 0.18f) else StudioSurface,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .border(
                            1.dp,
                            if (enabled) CyanPrimary else StudioBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .testTag(tag)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (enabled) "✓ $label" else label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (enabled) CyanPrimary else TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 4 Premium Motion Theme Presets Quick Switcher (1-tap apply to active slide or all slides)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            com.example.data.VisualPresetTheme.entries.forEach { preset ->
                val isSelected = activeSlide.visualPreset == preset
                val accentColor = Color(preset.previewAccentHex)
                Surface(
                    onClick = {
                        if (uiState.slides.isNotEmpty()) {
                            onApplyVisualPresetAll(preset)
                        } else {
                            onLoadMotionDemo()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) accentColor.copy(alpha = 0.22f) else StudioSurface,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .border(
                            width = if (isSelected) 1.8.dp else 1.dp,
                            color = if (isSelected) accentColor else StudioBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .testTag("preset_theme_${preset.key}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(preset.previewBgHex))
                                .border(2.dp, accentColor, CircleShape)
                        )
                        Text(
                            text = preset.shortLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) accentColor else TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live 3D Canvas Preview Frame (100% watermark-free across all 4 social sizes!)
        val maxPreviewWidth = when (uiState.aspectRatio) {
            AspectRatioMode.PORTRAIT_9_16 -> 300.dp
            AspectRatioMode.INSTAGRAM_4_5 -> 340.dp
            AspectRatioMode.FACEBOOK_1_1 -> 380.dp
            AspectRatioMode.LANDSCAPE_16_9 -> 560.dp
        }
        Box(
            modifier = Modifier
                .widthIn(max = maxPreviewWidth)
                .fillMaxWidth()
                .aspectRatio(uiState.aspectRatio.ratioFloat)
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = CyanPrimary.copy(alpha = 0.45f),
                    spotColor = CyanPrimary.copy(alpha = 0.45f)
                )
                .clip(RoundedCornerShape(22.dp))
                .border(1.5.dp, StudioBorder, RoundedCornerShape(22.dp))
                .clickable { if (uiState.slides.isNotEmpty()) onEditActiveSlide() }
                .testTag("video_preview_canvas")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Observe hostPhotoVersion & studioBgVersion so live preview refreshes immediately
                val photoVer = uiState.hostPhotoVersion
                val bgVer = uiState.studioBgVersion
                drawIntoCanvas { composeCanvas ->
                    val native = composeCanvas.nativeCanvas
                    val targetW = uiState.aspectRatio.widthPx
                    val targetH = uiState.aspectRatio.heightPx
                    val scaleX = size.width / targetW.toFloat()
                    val scaleY = size.height / targetH.toFloat()
                    if (photoVer >= 0) {
                        native.save()
                        native.scale(scaleX, scaleY)
                        val prevSlide = if (uiState.activeSlideIndex > 0) {
                            uiState.slides.getOrNull(uiState.activeSlideIndex - 1)
                        } else null
                        renderer.renderFrame(
                            canvas = native,
                            width = targetW,
                            height = targetH,
                            slide = activeSlide,
                            totalSlides = uiState.slides.size.coerceAtLeast(1),
                            slideProgress = slideProgress,
                            globalTimeSec = renderTimeSec,
                            beatLevel = if (uiState.isPlaying) uiState.beatLevel else 0.42f,
                            showCharacters = uiState.showCharacters,
                            showDualSocialCta = uiState.showDualSocialCta,
                            showDesignGraphics = uiState.showDesignGraphics,
                            showCreatorDeskHost = uiState.showCreatorDeskHost,
                            showLiveBdMap = uiState.showLiveBdMap,
                            brandName = uiState.brandName,
                            brandPhone = uiState.brandPhone,
                            showStudioWallLogo = uiState.showStudioWallLogo,
                            studioBgVersion = bgVer,
                            isPreview = true,
                            previousSlide = prevSlide
                        )
                        native.restore()
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Active slide quick info / edit pill
        if (uiState.slides.isNotEmpty()) {
            Surface(
                onClick = onEditActiveSlide,
                shape = RoundedCornerShape(14.dp),
                color = StudioSurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                    .testTag("edit_active_slide_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SLIDE #${activeSlide.index + 1} • ${formatSlideRange(activeSlide.startMs, activeSlide.endMs)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldPrimary
                        )
                        Text(
                            text = "${activeSlide.emoji} ${activeSlide.characterScene.shortLabel} • ${activeSlide.castMode.label} • ${activeSlide.positioning.label} • ${activeSlide.theme.label}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.cd_edit_slide),
                            tint = CyanPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Style",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyanPrimary
                        )
                    }
                }
            }
            // Auto-matched work, direction, motion text, SFX & BGM badges
            val resolvedBgm = remember(activeSlide.id, activeSlide.bgmMoodKey, activeSlide.backdrop, activeSlide.characterExpression, activeSlide.text) {
                BgmAutoMatcher.resolveForSlide(activeSlide)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (activeSlide.actionWork.isNotBlank()) {
                    StudioMetaPill(label = "কাজ: ${activeSlide.actionWork}", tint = CyanPrimary)
                }
                if (activeSlide.directionHint.isNotBlank()) {
                    StudioMetaPill(label = "ডিরেকশন: ${activeSlide.directionHint}", tint = GoldPrimary)
                }
                if (activeSlide.motionText.isNotBlank()) {
                    StudioMetaPill(label = "টেক্সট: ${activeSlide.motionText}", tint = CyanPrimary)
                }
                StudioMetaPill(label = "SFX: ${activeSlide.sfxCue.label}", tint = GoldPrimary)
                StudioMetaPill(label = "${resolvedBgm.emoji} ${resolvedBgm.labelBn}", tint = CyanPrimary)
                if (uiState.audioTrack?.isQuiet == true) {
                    StudioMetaPill(label = "ভয়েস কম • Auto-Boost চালু", tint = GoldPrimary)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onNudgeActiveSlide(-500L, -500L) },
                    modifier = Modifier.height(48.dp).testTag("studio_shift_early_btn"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.55f))
                ) {
                    Text("-0.5s", color = CyanPrimary, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onNudgeActiveSlide(500L, 500L) },
                    modifier = Modifier.height(48.dp).testTag("studio_shift_late_btn"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.55f))
                ) {
                    Text("+0.5s", color = CyanPrimary, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onAutoRematchAll,
                    modifier = Modifier.height(48.dp).testTag("studio_auto_rematch_btn"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f))
                ) {
                    Text("অটো ম্যাচ", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                }
                Button(
                    onClick = onAutoSyncAudio,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("studio_auto_sync_btn"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = InkDark)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Auto-Sync", fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                }
            }
        } else {
            // Empty state actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenScript,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("empty_open_script_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = InkDark)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Write Script", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onLoadDemo,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("empty_load_demo_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldPrimary),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f))
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Demo Script", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onLoadMotionDemo,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .height(48.dp)
                    .testTag("empty_load_motion_demo_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6), contentColor = Color.White)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("✨ 4-Theme Motion Demo (Arrows & Typing)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onLoadEditorialDemo,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .height(48.dp)
                    .testTag("empty_load_editorial_demo_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE25B45), contentColor = Color(0xFFF2ECE1))
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("🎬 Editorial Terracotta Dark (8 Smart Cards)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Playback Deck & Waveform Timeline
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = StudioSurface,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                val waveform = uiState.audioTrack?.waveform
                val progressFraction = (uiState.playbackPositionMs.toFloat() / uiState.totalDurationMs.toFloat())
                    .coerceIn(0f, 1f)

                if (waveform != null && waveform.isNotEmpty()) {
                    WaveformStrip(
                        waveform = waveform,
                        progressFraction = progressFraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                    )
                }

                Slider(
                    value = progressFraction,
                    onValueChange = { frac -> onSeek((frac * uiState.totalDurationMs).toLong()) },
                    colors = SliderDefaults.colors(
                        thumbColor = CyanPrimary,
                        activeTrackColor = CyanPrimary,
                        inactiveTrackColor = StudioBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("playback_seek_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTimeMs(uiState.playbackPositionMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanPrimary
                    )
                    Text(
                        text = if (uiState.audioTrack != null) "Synced Audio" else "Silent Preview",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = formatTimeMs(uiState.totalDurationMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPrevSlide,
                        enabled = uiState.slides.isNotEmpty(),
                        modifier = Modifier.testTag("prev_slide_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = stringResource(R.string.cd_prev_slide),
                            tint = if (uiState.slides.isNotEmpty()) TextPrimary else TextMuted,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(18.dp))
                    FilledIconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier
                            .size(58.dp)
                            .testTag("play_pause_button"),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = CyanPrimary,
                            contentColor = InkDark
                        )
                    ) {
                        Icon(
                            imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(18.dp))
                    IconButton(
                        onClick = onNextSlide,
                        enabled = uiState.slides.isNotEmpty(),
                        modifier = Modifier.testTag("next_slide_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = stringResource(R.string.cd_next_slide),
                            tint = if (uiState.slides.isNotEmpty()) TextPrimary else TextMuted,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        var showBankingSimulator by remember { mutableStateOf(false) }
        OutlinedButton(
            onClick = { showBankingSimulator = true },
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .height(48.dp)
                .testTag("open_live_banking_simulator_button"),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f))
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalanceWallet,
                contentDescription = "লাইভ ব্যাংকিং ও টাকার নোট",
                tint = GoldPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "লাইভ ব্যাংকিং ও টাকার নোট প্রিভিউ",
                color = GoldPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        if (showBankingSimulator) {
            LiveBankingSimulatorDialog(onDismiss = { showBankingSimulator = false })
        }

        Spacer(modifier = Modifier.height(8.dp))

        var showExtrasStudio by remember { mutableStateOf(false) }
        OutlinedButton(
            onClick = { showExtrasStudio = true },
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .height(48.dp)
                .testTag("open_props_animals_roleplay_button"),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.65f))
        ) {
            Icon(
                imageVector = Icons.Default.Pets,
                contentDescription = "প্রপস, প্রাণী ও রোলপ্লে স্টুডিও",
                tint = CyanPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "প্রপস, প্রাণী ও রোলপ্লে স্টুডিও",
                color = CyanPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        if (showExtrasStudio) {
            PropsAnimalsRoleplayDialog(
                activeSlide = uiState.slides.getOrNull(uiState.activeSlideIndex),
                onApplySlideUpdate = onUpdateActiveSlide,
                onDismiss = { showExtrasStudio = false }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        var showSfxStudio by remember { mutableStateOf(false) }
        OutlinedButton(
            onClick = { showSfxStudio = true },
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .height(48.dp)
                .testTag("open_sfx_bgm_studio_button"),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f))
        ) {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = "সাউন্ড ইফেক্টস ও BGM স্টুডিও",
                tint = GoldPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "সাউন্ড ইফেক্টস ও BGM স্টুডিও",
                color = GoldPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        if (showSfxStudio) {
            SfxLibraryStudioDialog(
                activeSlide = uiState.slides.getOrNull(uiState.activeSlideIndex),
                onPreviewSfx = onPreviewSfx,
                onApplySlideUpdate = onUpdateActiveSlide,
                onDismiss = { showSfxStudio = false }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        var showCinemaPromoStudio by remember { mutableStateOf(false) }
        OutlinedButton(
            onClick = { showCinemaPromoStudio = true },
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .height(48.dp)
                .testTag("open_cinema_promo_studio_button"),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.7f))
        ) {
            Icon(
                imageVector = Icons.Default.Videocam,
                contentDescription = "সিনেমা ক্যামেরা ও প্রোডাক্ট অফার স্টুডিও",
                tint = CyanPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "সিনেমা ক্যামেরা ও প্রোডাক্ট অফার স্টুডিও",
                color = CyanPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        if (showCinemaPromoStudio) {
            CinemaAndPromoStudioDialog(
                activeSlide = uiState.slides.getOrNull(uiState.activeSlideIndex),
                onApplySlideUpdate = onUpdateActiveSlide,
                onDismiss = { showCinemaPromoStudio = false }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        var showAgriSupplyStudio by remember { mutableStateOf(false) }
        OutlinedButton(
            onClick = { showAgriSupplyStudio = true },
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .height(48.dp)
                .testTag("open_agri_supply_studio_button"),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFF10B981).copy(alpha = 0.72f))
        ) {
            Icon(
                imageVector = Icons.Default.Agriculture,
                contentDescription = "কৃষি, খামার, উদ্যোক্তা ও সাপ্লাই চেইন স্টুডিও",
                tint = androidx.compose.ui.graphics.Color(0xFF10B981),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "কৃষি, খামার, উদ্যোক্তা ও সাপ্লাই স্টুডিও",
                color = androidx.compose.ui.graphics.Color(0xFF10B981),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        if (showAgriSupplyStudio) {
            AgriAndSupplyStudioDialog(
                activeSlide = uiState.slides.getOrNull(uiState.activeSlideIndex),
                onApplySlideUpdate = onUpdateActiveSlide,
                onDismiss = { showAgriSupplyStudio = false }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        var showDailyLifeStudio by remember { mutableStateOf(false) }
        OutlinedButton(
            onClick = { showDailyLifeStudio = true },
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .height(48.dp)
                .testTag("open_daily_life_studio_button"),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFF59E0B).copy(alpha = 0.72f))
        ) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "ঘরোয়া কাজ, ঘুম, খাওয়া ও আড্ডা স্টুডিও",
                tint = androidx.compose.ui.graphics.Color(0xFFF59E0B),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "ঘরোয়া কাজ, ঘুম, খাওয়া ও আড্ডা স্টুডিও",
                color = androidx.compose.ui.graphics.Color(0xFFF59E0B),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        if (showDailyLifeStudio) {
            DailyLifeStudioDialog(
                activeSlide = uiState.slides.getOrNull(uiState.activeSlideIndex),
                onApplySlideUpdate = onUpdateActiveSlide,
                onDismiss = { showDailyLifeStudio = false }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun WaveformStrip(
    waveform: FloatArray,
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val count = waveform.size.coerceAtLeast(1)
        val step = size.width / count
        val barW = (step * 0.62f).coerceAtLeast(2f)
        val activeBrush = Brush.verticalGradient(listOf(GoldPrimary, CyanPrimary))
        val inactiveColor = Color(0xFF2B3B59)
        waveform.forEachIndexed { idx, amp ->
            val bh = (size.height * amp).coerceAtLeast(4f)
            val left = idx * step + (step - barW) / 2f
            val top = (size.height - bh) / 2f
            val isPlayed = idx.toFloat() / count <= progressFraction
            if (isPlayed) {
                drawRoundRect(
                    brush = activeBrush,
                    topLeft = Offset(left, top),
                    size = Size(barW, bh),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
            } else {
                drawRoundRect(
                    color = inactiveColor,
                    topLeft = Offset(left, top),
                    size = Size(barW, bh),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
            }
        }
    }
}

@Composable
private fun StudioMetaPill(
    label: String,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = tint.copy(alpha = 0.14f),
        modifier = Modifier.border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .widthIn(max = 220.dp)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

