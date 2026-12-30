package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.CropPortrait
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Rectangle
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AspectRatioMode
import com.example.data.BgmMood
import com.example.data.ExportCodec
import com.example.data.ExportQuality
import com.example.data.ExportState
import com.example.data.SfxCueType
import com.example.data.formatTimeMs
import com.example.ui.StudioUiState
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun ExportScreen(
    uiState: StudioUiState,
    onSelectAspect: (AspectRatioMode) -> Unit,
    onToggleCharacters: (Boolean) -> Unit = {},
    onToggleDualSocialCta: (Boolean) -> Unit = {},
    onToggleDesignGraphics: (Boolean) -> Unit = {},
    onToggleCreatorDeskHost: (Boolean) -> Unit = {},
    onToggleLiveBdMap: (Boolean) -> Unit = {},
    onOpenBdMapExplorer: () -> Unit = {},
    onPickHostPhoto: () -> Unit = {},
    onResetHostPhoto: () -> Unit = {},
    onPickStudioBg: () -> Unit = {},
    onResetStudioBg: () -> Unit = {},
    onBrandNameChange: (String) -> Unit = {},
    onBrandPhoneChange: (String) -> Unit = {},
    onToggleStudioWallLogo: (Boolean) -> Unit = {},
    onToggleCashflowCornerLogo: (Boolean) -> Unit = {},
    onTogglePromoteApp: (Boolean) -> Unit = {},
    onOpenAppScreenshots: () -> Unit = {},
    onResetBrandIdentity: () -> Unit = {},
    onToggleSfx: (Boolean) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onPreviewSfx: (SfxCueType) -> Unit = {},
    onVoiceVolumeChange: (Float) -> Unit = {},
    onToggleAutoBoostVoice: (Boolean) -> Unit = {},
    onApplyRecommendedBoost: () -> Unit = {},
    onToggleBgm: (Boolean) -> Unit = {},
    onBgmVolumeChange: (Float) -> Unit = {},
    onToggleAutoDucking: (Boolean) -> Unit = {},
    onDuckDepthChange: (Float) -> Unit = {},
    onPreviewBgmMood: (BgmMood) -> Unit = {},
    onSelectExportFps: (Int) -> Unit,
    onSelectExportQuality: (ExportQuality) -> Unit = {},
    onSelectExportCodec: (ExportCodec) -> Unit = {},
    onToggleExportIncludeAudio: (Boolean) -> Unit = {},
    onAutoSyncAudio: () -> Unit = {},
    onStartExport: () -> Unit,
    onCancelExport: () -> Unit,
    onResetExport: () -> Unit,
    onTogglePhpStudioMode: (Boolean) -> Unit = {},
    onSelectPhpTheme: (com.example.phpstudio.PhpStudioTheme) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val (resW, resH) = uiState.exportQuality.resolveDimensions(uiState.aspectRatio)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Video Format Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Video Settings",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )

                    // Audio / Video-only mode toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val withAudio = uiState.exportIncludeAudio
                        ModeCard(
                            title = "ভিডিও + অডিও",
                            subtitle = "ভয়েস, BGM ও SFX সহ",
                            selected = withAudio,
                            accent = CyanPrimary,
                            onClick = { onToggleExportIncludeAudio(true) },
                            tag = "export_mode_with_audio",
                            modifier = Modifier.weight(1f)
                        )
                        ModeCard(
                            title = "শুধু ভিডিও",
                            subtitle = "দ্রুত এক্সপোর্ট",
                            selected = !withAudio,
                            accent = EmeraldAccent,
                            onClick = { onToggleExportIncludeAudio(false) },
                            tag = "export_mode_video_only",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Aspect Ratio 2x2 Grid
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AspectRatioMode.entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { mode ->
                                    val selected = uiState.aspectRatio == mode
                                    val (mw, mh) = uiState.exportQuality.resolveDimensions(mode)
                                    val icon = when (mode) {
                                        AspectRatioMode.PORTRAIT_9_16 -> Icons.Outlined.Smartphone
                                        AspectRatioMode.INSTAGRAM_4_5 -> Icons.Outlined.CropPortrait
                                        AspectRatioMode.LANDSCAPE_16_9 -> Icons.Outlined.Rectangle
                                        AspectRatioMode.FACEBOOK_1_1 -> Icons.Outlined.CropSquare
                                    }
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) CyanPrimary.copy(alpha = 0.14f) else StudioSurfaceElevated)
                                            .border(
                                                if (selected) 1.5.dp else 1.dp,
                                                if (selected) CyanPrimary else StudioBorder,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { onSelectAspect(mode) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                            .testTag("export_aspect_${mode.name.lowercase()}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (selected) CyanPrimary else TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = mode.label,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) CyanPrimary else TextPrimary,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "${mw}×${mh}",
                                                fontSize = 10.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // FPS Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("FPS", style = MaterialTheme.typography.labelLarge, color = TextSecondary, modifier = Modifier.width(46.dp))
                        listOf(24, 30, 60).forEach { fps ->
                            val selected = uiState.exportFps == fps
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectExportFps(fps) },
                                label = { Text("$fps", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanPrimary,
                                    selectedLabelColor = InkDark
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("export_fps_$fps")
                            )
                        }
                    }

                    // Quality Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Size", style = MaterialTheme.typography.labelLarge, color = TextSecondary, modifier = Modifier.width(46.dp))
                        ExportQuality.entries.forEach { q ->
                            val selected = uiState.exportQuality == q
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectExportQuality(q) },
                                label = { Text(q.badge, fontWeight = FontWeight.Bold, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldPrimary,
                                    selectedLabelColor = InkDark
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("export_quality_${q.name.lowercase()}")
                            )
                        }
                    }

                    // Codec Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Codec", style = MaterialTheme.typography.labelLarge, color = TextSecondary, modifier = Modifier.width(46.dp))
                        ExportCodec.entries.forEach { c ->
                            val selected = uiState.exportCodec == c
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectExportCodec(c) },
                                label = { Text(c.label, fontWeight = FontWeight.Bold, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldAccent,
                                    selectedLabelColor = InkDark
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("export_codec_${c.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // 2. Simple Audio Card (Voice / BGM / SFX only)
            if (uiState.exportIncludeAudio) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = StudioSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Audio Mix",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )

                        SimpleVolumeRow(
                            icon = Icons.AutoMirrored.Outlined.VolumeUp,
                            label = "ভয়েস",
                            value = uiState.voiceVolume,
                            range = 0f..2f,
                            onValueChange = onVoiceVolumeChange,
                            accent = CyanPrimary,
                            tag = "voice_volume_slider"
                        )

                        SimpleSwitchVolumeRow(
                            icon = Icons.Outlined.MusicNote,
                            label = "BGM",
                            checked = uiState.bgmEnabled,
                            onCheckedChange = onToggleBgm,
                            value = uiState.bgmVolume,
                            range = 0f..1f,
                            onValueChange = onBgmVolumeChange,
                            accent = EmeraldAccent,
                            switchTag = "bgm_toggle_switch",
                            sliderTag = "bgm_volume_slider"
                        )

                        SimpleSwitchVolumeRow(
                            icon = Icons.Outlined.GraphicEq,
                            label = "SFX",
                            checked = uiState.sfxEnabled,
                            onCheckedChange = onToggleSfx,
                            value = uiState.sfxVolume,
                            range = 0f..1.5f,
                            onValueChange = onSfxVolumeChange,
                            accent = GoldPrimary,
                            switchTag = "sfx_toggle_switch",
                            sliderTag = "sfx_volume_slider"
                        )
                    }
                }
            }

            // 3. Project Summary Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SummaryLine("স্লাইড", "${uiState.slides.size} টি")
                    SummaryLine("দৈর্ঘ্য", formatTimeMs(uiState.totalDurationMs))
                    SummaryLine("আউটপুট", "${resW}×${resH} • ${uiState.exportFps} FPS • ${uiState.exportCodec.label}")
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.OfflineBolt,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "১০০% অফলাইন এক্সপোর্ট • ডিভাইসেই সেভ হবে",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent
                        )
                    }
                }
            }

            // 3b. Rewarded Video Ad — Voluntary 2-Hour Priority Pass
            val passUntilMs by com.example.ads.AdMobManager.priorityPassUntilMs.collectAsStateWithLifecycle()
            val isPassActive = System.currentTimeMillis() < passUntilMs
            val remainingMin = if (isPassActive) ((passUntilMs - System.currentTimeMillis() + 59_999L) / 60_000L).toInt() else 0
            com.example.ads.RewardedSupportCard(
                isPassActive = isPassActive,
                remainingMinutes = remainingMin,
                onWatchRewarded = {
                    val act = context as? android.app.Activity
                    if (act != null) {
                        com.example.ads.AdMobManager.showRewardedAd(
                            activity = act,
                            onRewardEarned = {
                                android.widget.Toast.makeText(
                                    context,
                                    "ধন্যবাদ! ২ ঘণ্টার ফ্রি প্রায়োরিটি পাস চালু হয়েছে।",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            },
                            onNotReady = {
                                android.widget.Toast.makeText(
                                    context,
                                    "বিজ্ঞাপন লোড হচ্ছে, কয়েক সেকেন্ড পরে আবার চেষ্টা করুন।",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }
            )

            // 4. Export Action / Progress / Result
            when (val state = uiState.exportState) {
                ExportState.Idle -> {
                    Button(
                        onClick = onStartExport,
                        enabled = uiState.slides.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("export_video_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanPrimary,
                            contentColor = InkDark,
                            disabledContainerColor = StudioSurfaceElevated,
                            disabledContentColor = TextMuted
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = stringResource(R.string.cd_export_video),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.exportIncludeAudio) {
                                "Export Video + Audio (${uiState.exportQuality.badge})"
                            } else {
                                "Export Video (${uiState.exportQuality.badge})"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                is ExportState.Rendering -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StudioSurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, CyanPrimary, RoundedCornerShape(20.dp))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Rendering MP4...", style = MaterialTheme.typography.titleMedium, color = CyanPrimary)
                                Text("${(state.progress * 100).toInt()}%", fontWeight = FontWeight.ExtraBold, color = GoldPrimary)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { state.progress.coerceIn(0f, 1f) },
                                color = CyanPrimary,
                                trackColor = StudioBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(state.statusMessage, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = onCancelExport,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("cancel_export_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CrimsonAccent.copy(alpha = 0.6f))
                            ) {
                                Text(stringResource(R.string.btn_cancel_export), color = CrimsonAccent)
                            }
                        }
                    }
                }

                is ExportState.Success -> {
                    val mb = state.sizeBytes / (1024.0 * 1024.0)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StudioSurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, EmeraldAccent, RoundedCornerShape(20.dp))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Video Saved!", style = MaterialTheme.typography.titleMedium, color = EmeraldAccent)
                                    Text(
                                        "${state.fileName} • ${String.format(Locale.US, "%.2f", mb)} MB",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(state.uri, "video/mp4")
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        runCatching { context.startActivity(viewIntent) }.onFailure {
                                            android.widget.Toast.makeText(context, "ভিডিও চালানোর অ্যাপ পাওয়া যায়নি।", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("open_exported_video_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = InkDark)
                                ) {
                                    Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Play", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "video/mp4"
                                            putExtra(Intent.EXTRA_STREAM, state.uri)
                                            clipData = android.content.ClipData.newRawUri("Exported Video", state.uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        runCatching { context.startActivity(Intent.createChooser(shareIntent, "Share Video")) }.onFailure {
                                            android.widget.Toast.makeText(context, "শেয়ার করা সম্ভব হয়নি।", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("share_exported_video_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.6f))
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Share", color = CyanPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onResetExport,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, StudioBorder)
                            ) {
                                Text("Export Another", color = TextPrimary)
                            }
                        }
                    }
                }

                is ExportState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StudioSurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, CrimsonAccent, RoundedCornerShape(20.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = CrimsonAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(state.message, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = onResetExport,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent, contentColor = TextPrimary)
                            ) {
                                Text("Try Again", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            com.example.ads.AdaptiveBannerAd(
                adUnitId = com.example.ads.AdMobConfig.BANNER_SECONDARY_ID,
                modifier = Modifier.fillMaxWidth()
            )
            com.example.ads.NativeAdvancedAdCard(
                adUnitId = com.example.ads.AdMobConfig.NATIVE_ADVANCED_ID,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else StudioSurfaceElevated)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) accent else StudioBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 10.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = if (selected) accent else TextPrimary)
        Text(subtitle, fontSize = 11.sp, color = TextSecondary)
    }
}

@Composable
private fun SimpleVolumeRow(
    icon: ImageVector,
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    accent: Color,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.width(44.dp))
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent),
            modifier = Modifier
                .weight(1f)
                .testTag(tag)
        )
        Text(
            "${(value * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(40.dp)
        )
    }
}

@Composable
private fun SimpleSwitchVolumeRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    accent: Color,
    switchTag: String,
    sliderTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = if (checked) accent else TextMuted, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.weight(1f))
            if (checked) {
                Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(switchTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = InkDark,
                    checkedTrackColor = accent,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = StudioBorder
                )
            )
        }
        if (checked) {
            Slider(
                value = value.coerceIn(range.start, range.endInclusive),
                onValueChange = onValueChange,
                valueRange = range,
                colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(sliderTag)
            )
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    }
}
