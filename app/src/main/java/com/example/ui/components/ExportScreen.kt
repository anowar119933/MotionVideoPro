package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CropPortrait
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Rectangle
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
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
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.data.LocalDraftStore
import com.example.graphics.HostPhotoProcessor
import com.example.graphics.StudioBackgroundManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.data.AspectRatioMode
import com.example.data.BgmMood
import com.example.data.ExportCodec
import com.example.data.ExportQuality
import com.example.data.ExportState
import com.example.data.SfxCatalog
import com.example.data.SfxCategory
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
    onToggleCharacters: (Boolean) -> Unit,
    onToggleDualSocialCta: (Boolean) -> Unit,
    onToggleDesignGraphics: (Boolean) -> Unit,
    onToggleCreatorDeskHost: (Boolean) -> Unit,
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
    onPreviewSfx: (SfxCueType) -> Unit,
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
    var selectedSfxCat by remember { mutableStateOf(SfxCategory.PROMO_WHOOSH) }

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
            // Project-level promote_app Switch Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (uiState.promoteApp) EmeraldAccent else StudioBorder,
                        RoundedCornerShape(20.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(
                                text = "promote_app (অ্যাপ প্রোমো)",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                            text = if (uiState.promoteApp) {
                                "চালু — ম্যাচ করা স্লাইড ও app_promo সিনে স্ক্রিনশট দেখাবে।"
                            } else {
                                "বন্ধ — কোনো স্ক্রিনশট, লোগো, নাম বা 'ডাউনলোড করুন' দেখাবে না।"
                            },
                            color = if (uiState.promoteApp) EmeraldAccent else TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = uiState.promoteApp,
                        onCheckedChange = onTogglePromoteApp,
                        modifier = Modifier.testTag("export_promote_app_switch")
                    )
                }
                val promoSlideCount = uiState.slides.count { it.isAppPromo || it.promoImages.isNotEmpty() }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "স্ক্রিনশটযুক্ত স্লাইড: $promoSlideCount টি • স্ক্রিনশট: ${uiState.appScreenshotIds.size} টি",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                        OutlinedButton(
                            onClick = onOpenAppScreenshots,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("export_manage_screenshots_button")
                        ) {
                            Text("স্ক্রিনশট সাজান", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Aspect Ratio Picker Cards
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Export Mode",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val videoOnlySelected = !uiState.exportIncludeAudio
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (videoOnlySelected) EmeraldAccent.copy(alpha = 0.18f) else StudioSurfaceElevated)
                                .border(
                                    if (videoOnlySelected) 1.5.dp else 1.dp,
                                    if (videoOnlySelected) EmeraldAccent else StudioBorder,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onToggleExportIncludeAudio(false) }
                                .padding(vertical = 12.dp, horizontal = 10.dp)
                                .testTag("export_mode_video_only"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "⚡ শুধু ভিডিও",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = if (videoOnlySelected) EmeraldAccent else TextPrimary
                            )
                            Text(
                                text = "অডিও ছাড়া • আল্ট্রা ফাস্ট",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (!videoOnlySelected) CyanPrimary.copy(alpha = 0.16f) else StudioSurfaceElevated)
                                .border(
                                    if (!videoOnlySelected) 1.5.dp else 1.dp,
                                    if (!videoOnlySelected) CyanPrimary else StudioBorder,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onToggleExportIncludeAudio(true) }
                                .padding(vertical = 12.dp, horizontal = 10.dp)
                                .testTag("export_mode_with_audio"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🔊 ভিডিও + অডিও",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = if (!videoOnlySelected) CyanPrimary else TextPrimary
                            )
                            Text(
                                text = "প্যারালাল টার্বো • ভয়েস ও SFX",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Output Format",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AspectRatioMode.entries.chunked(2).forEach { rowModes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowModes.forEach { mode ->
                                    val selected = uiState.aspectRatio == mode
                                    val icon = when (mode) {
                                        AspectRatioMode.PORTRAIT_9_16 -> Icons.Outlined.Smartphone
                                        AspectRatioMode.INSTAGRAM_4_5 -> Icons.Outlined.CropPortrait
                                        AspectRatioMode.LANDSCAPE_16_9 -> Icons.Outlined.Rectangle
                                        AspectRatioMode.FACEBOOK_1_1 -> Icons.Outlined.CropSquare
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (selected) CyanPrimary.copy(alpha = 0.14f) else StudioSurfaceElevated)
                                            .border(
                                                if (selected) 1.5.dp else 1.dp,
                                                if (selected) CyanPrimary else StudioBorder,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .clickable { onSelectAspect(mode) }
                                            .padding(12.dp)
                                            .testTag("export_aspect_${mode.name.lowercase()}"),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = mode.label,
                                            tint = if (selected) CyanPrimary else TextSecondary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Spacer(modifier = Modifier.height(5.dp))
                                        Text(
                                            text = mode.label,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = if (selected) CyanPrimary else TextPrimary
                                        )
                                        val (resolvedW, resolvedH) = uiState.exportQuality.resolveDimensions(mode)
                                        Text(
                                            text = "${resolvedW}×${resolvedH}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = mode.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Frame Rate Selector (30 / 60 FPS)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Speed,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Frame Rate",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            24 to "Cinema • Studio",
                            30 to "Smooth • Balanced",
                            60 to "Ultra • Live"
                        ).forEach { (fps, desc) ->
                            val selected = uiState.exportFps == fps
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) GoldPrimary.copy(alpha = 0.16f) else StudioSurfaceElevated)
                                    .border(
                                        if (selected) 1.5.dp else 1.dp,
                                        if (selected) GoldPrimary else StudioBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectExportFps(fps) }
                                    .padding(vertical = 10.dp, horizontal = 12.dp)
                                    .testTag("export_fps_$fps"),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$fps FPS",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = if (selected) GoldPrimary else TextPrimary
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    com.example.phpstudio.PhpThemePickerBar(
                        activeTheme = uiState.phpStudioTheme,
                        phpStudioMode = uiState.phpStudioMode,
                        onSelectTheme = onSelectPhpTheme,
                        onTogglePhpMode = onTogglePhpStudioMode
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Resolution Quality Selector (HD Fast / Full HD 1080p / 4K Ultra)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HighQuality,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Resolution Quality",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExportQuality.entries.forEach { quality ->
                            val selected = uiState.exportQuality == quality
                            val accent = when (quality) {
                                ExportQuality.FAST_HD -> EmeraldAccent
                                ExportQuality.FULL_HD -> CyanPrimary
                                ExportQuality.ULTRA_4K -> GoldPrimary
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) accent.copy(alpha = 0.16f) else StudioSurfaceElevated)
                                    .border(
                                        if (selected) 1.5.dp else 1.dp,
                                        if (selected) accent else StudioBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectExportQuality(quality) }
                                    .padding(vertical = 8.dp, horizontal = 6.dp)
                                    .testTag("export_quality_${quality.name.lowercase()}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = quality.badge,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = if (selected) accent else TextPrimary
                                )
                                Text(
                                    text = quality.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    if (uiState.isLowRamDevice && uiState.exportQuality != ExportQuality.FAST_HD) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(GoldPrimary.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "কম RAM ফোনে ক্র্যাশ এড়াতে এক্সপোর্ট স্বয়ংক্রিয়ভাবে 720p HD-তে নামানো হবে।",
                                fontSize = 11.5.sp,
                                color = GoldPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Hardware Codec Selector (H.264 Universal / H.265 HEVC 4K)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Memory,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Video Codec (Hardware + FastStart)",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExportCodec.entries.forEach { codec ->
                            val selected = uiState.exportCodec == codec
                            val accent = if (codec == ExportCodec.H264_AVC) EmeraldAccent else GoldPrimary
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) accent.copy(alpha = 0.16f) else StudioSurfaceElevated)
                                    .border(
                                        if (selected) 1.5.dp else 1.dp,
                                        if (selected) accent else StudioBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectExportCodec(codec) }
                                    .padding(vertical = 8.dp, horizontal = 10.dp)
                                    .testTag("export_codec_${codec.name.lowercase()}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = codec.label,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = if (selected) accent else TextPrimary
                                )
                                Text(
                                    text = codec.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Visual & Clean Export Options
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Overlay Options",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmeraldAccent.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                            .border(1.dp, EmeraldAccent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Outlined.Verified, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Clean Top Stage • Characters Active", style = MaterialTheme.typography.titleMedium, color = EmeraldAccent)
                            Text(text = "Top floating promo buttons removed; all character designs remain active.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ToggleOptionRow(
                        icon = Icons.Outlined.Groups,
                        tint = CyanPrimary,
                        title = "Cartoon Human Characters",
                        subtitle = "On • Side-by-side text slide + animated character & scene card",
                        checked = uiState.showCharacters,
                        onCheckedChange = onToggleCharacters,
                        tag = "toggle_characters"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    ToggleOptionRow(
                        icon = Icons.Outlined.SmartDisplay,
                        tint = CrimsonAccent,
                        title = "YouTube & Facebook Bottom Buttons",
                        subtitle = "On • Official vector icons: সাবস্ক্রাইব করুন | ফলো করুন",
                        checked = uiState.showDualSocialCta,
                        onCheckedChange = onToggleDualSocialCta,
                        tag = "toggle_dual_social_cta"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    ToggleOptionRow(
                        icon = Icons.Outlined.Badge,
                        tint = EmeraldAccent,
                        title = "Cashflow কর্নার লোগো (উপরের বাম কোনা)",
                        subtitle = if (uiState.showCashflowCornerLogo) {
                            "চালু আছে • ছোট অ্যানিমেটেড Cashflow লোগো দেখাবে"
                        } else {
                            "বন্ধ আছে • ভিডিওর বাম কোনায় কোনো লোগো দেখাবে না"
                        },
                        checked = uiState.showCashflowCornerLogo,
                        onCheckedChange = onToggleCashflowCornerLogo,
                        tag = "toggle_cashflow_corner_logo"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    ToggleOptionRow(
                        icon = Icons.Outlined.AutoAwesome,
                        tint = GoldPrimary,
                        title = "3D Icons, Motion Badges & Brand Cards",
                        subtitle = "On • 3D physics icons, bKash/Bank badges & social cards",
                        checked = uiState.showDesignGraphics,
                        onCheckedChange = onToggleDesignGraphics,
                        tag = "toggle_design_graphics"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    ToggleOptionRow(
                        icon = Icons.Outlined.RecordVoiceOver,
                        tint = CyanPrimary,
                        title = "Creator Desk Host (My Photo)",
                        subtitle = "On • Bottom-left desk, laptop, nameplate & natural motion",
                        checked = uiState.showCreatorDeskHost,
                        onCheckedChange = onToggleCreatorDeskHost,
                        tag = "toggle_creator_desk_host"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    ToggleOptionRow(
                        icon = Icons.Outlined.Map,
                        tint = EmeraldAccent,
                        title = "Live BD Map (৮ বিভাগ • ৬৪ জেলা • থানা)",
                        subtitle = "On • স্ক্রিপ্টে নাম থাকলে লাইভ ম্যাপ ও আঁক টেনে পিন দেখাবে",
                        checked = uiState.showLiveBdMap,
                        onCheckedChange = onToggleLiveBdMap,
                        tag = "toggle_live_bd_map"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onOpenBdMapExplorer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("export_open_bd_map_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Map,
                            contentDescription = "বাংলাদেশ লাইভ ম্যাপ দেখুন",
                            tint = EmeraldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "সকল বিভাগ, জেলা, থানা ও লোগো ম্যাপ দেখুন",
                            color = EmeraldAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Manual "My Photo" customization card with live 4K cutout preview (non-blocking!)
                    val activeHostBmp = remember(uiState.hostPhotoVersion) {
                        HostPhotoProcessor.getReadyHostBitmap()?.bitmap
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioSurfaceElevated, RoundedCornerShape(14.dp))
                            .border(1.dp, CyanPrimary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0A1426))
                                    .border(2.dp, CyanPrimary.copy(alpha = 0.85f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (activeHostBmp != null) {
                                    Image(
                                        bitmap = activeHostBmp.asImageBitmap(),
                                        contentDescription = "ক্যারেক্টার ছবি প্রিভিউ",
                                        contentScale = ContentScale.Crop,
                                        alignment = Alignment.TopCenter,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.PhotoCamera,
                                        contentDescription = null,
                                        tint = CyanPrimary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                if (uiState.isProcessingHostPhoto) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0xAA060C1A)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = GoldPrimary,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (uiState.hasCustomHostPhoto) "কাস্টম ছবি সেট আছে (৪কে)" else "ক্যারেক্টার ছবি (My Photo)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.hasCustomHostPhoto) EmeraldAccent else TextPrimary
                                )
                                Text(
                                    text = "যে কোনো ছবি দিলে অটো ৪কে ও ব্যাকগ্রাউন্ড রিমুভ হবে (১০০% অফলাইন)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onPickHostPhoto,
                                enabled = !uiState.isProcessingHostPhoto,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyanPrimary,
                                    contentColor = InkDark,
                                    disabledContainerColor = CyanPrimary.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("change_host_photo_button")
                            ) {
                                if (uiState.isProcessingHostPhoto) {
                                    CircularProgressIndicator(
                                        color = InkDark,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("৪কে হচ্ছে...", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.PhotoCamera,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ছবি পরিবর্তন", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                }
                            }

                            if (uiState.hasCustomHostPhoto) {
                                OutlinedButton(
                                    onClick = onResetHostPhoto,
                                    enabled = !uiState.isProcessingHostPhoto,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("reset_host_photo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RestartAlt,
                                        contentDescription = "ডিফল্ট ছবি ফিরিয়ে আনুন",
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ডিফল্ট", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Studio Background Image & Editable Name/Number Card (updates wall plaque + desk nameplate!)
                    val customStudioBgBmp = remember(uiState.studioBgVersion) {
                        StudioBackgroundManager.getCachedCustomBackground()
                    }
                    val isCustomBrand = uiState.brandName != LocalDraftStore.DEFAULT_BRAND_NAME ||
                        uiState.brandPhone != LocalDraftStore.DEFAULT_BRAND_PHONE
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioSurfaceElevated, RoundedCornerShape(14.dp))
                            .border(1.dp, GoldPrimary.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 74.dp, height = 50.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF0A1426))
                                    .border(1.5.dp, GoldPrimary.copy(alpha = 0.75f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (customStudioBgBmp != null) {
                                    Image(
                                        bitmap = customStudioBgBmp.asImageBitmap(),
                                        contentDescription = "স্টুডিও ব্যাকগ্রাউন্ড প্রিভিউ",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Wallpaper,
                                        contentDescription = null,
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                if (uiState.isProcessingStudioBg) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0xAA060C1A)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = GoldPrimary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (uiState.hasCustomStudioBg) "কাস্টম স্টুডিও ব্যাকগ্রাউন্ড" else "স্টুডিও ব্যাকগ্রাউন্ড ইমেজ",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.hasCustomStudioBg) EmeraldAccent else TextPrimary
                                )
                                Text(
                                    text = "ছবি পরিবর্তন করলেও উপরের ৩টি লাইট আগের মতো জ্বলবে",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onPickStudioBg,
                                enabled = !uiState.isProcessingStudioBg,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldPrimary,
                                    contentColor = InkDark,
                                    disabledContainerColor = GoldPrimary.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("change_studio_bg_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Wallpaper,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ব্যাকগ্রাউন্ড পরিবর্তন", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }

                            if (uiState.hasCustomStudioBg) {
                                OutlinedButton(
                                    onClick = onResetStudioBg,
                                    enabled = !uiState.isProcessingStudioBg,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("reset_studio_bg_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RestartAlt,
                                        contentDescription = "ডিফল্ট ব্যাকগ্রাউন্ড",
                                        tint = CyanPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ডিফল্ট", color = CyanPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        ToggleOptionRow(
                            icon = Icons.Outlined.Badge,
                            tint = GoldPrimary,
                            title = "স্টুডিও পেছনের লোগো (নাম ও নাম্বার)",
                            subtitle = if (uiState.showStudioWallLogo) {
                                "চালু আছে • পেছনের দেয়ালে নাম ও নাম্বার দেখাবে"
                            } else {
                                "বন্ধ আছে • পেছনের দেয়ালে লোগো দেখাবে না"
                            },
                            checked = uiState.showStudioWallLogo,
                            onCheckedChange = onToggleStudioWallLogo,
                            tag = "toggle_studio_wall_logo"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "স্টুডিও ও টেবিলের নাম ও নাম্বার",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            if (isCustomBrand) {
                                androidx.compose.material3.TextButton(
                                    onClick = onResetBrandIdentity,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("reset_brand_identity_button")
                                ) {
                                    Text("ডিফল্ট নাম", color = GoldPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = uiState.brandName,
                            onValueChange = onBrandNameChange,
                            singleLine = true,
                            label = { Text("নাম (স্টুডিও ও টেবিল)", fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Badge,
                                    contentDescription = null,
                                    tint = CyanPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = StudioBorder,
                                focusedLabelColor = CyanPrimary,
                                unfocusedLabelColor = TextSecondary,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = CyanPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("brand_name_input")
                        )

                        OutlinedTextField(
                            value = uiState.brandPhone,
                            onValueChange = onBrandPhoneChange,
                            singleLine = true,
                            label = { Text("নাম্বার / WhatsApp", fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Phone,
                                    contentDescription = null,
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldAccent,
                                unfocusedBorderColor = StudioBorder,
                                focusedLabelColor = EmeraldAccent,
                                unfocusedLabelColor = TextSecondary,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = EmeraldAccent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("brand_phone_input")
                        )

                        Text(
                            text = if (uiState.showStudioWallLogo) {
                                "এখানে পরিবর্তন করলে স্টুডিওর পেছনের লোগো ও টেবিলের সামনে সাথে সাথে আপডেট হবে।"
                            } else {
                                "পেছনের লোগো বন্ধ করা আছে। চাইলে উপরের সুইচ চালু করে যেকোনো সময় নাম ও নাম্বার দেখাতে পারবেন।"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }

            // Offline Master Audio Mixer Card (Voice Boost + Auto BGM + Ducking + 11-Category SFX)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Audio Mixer • ভয়েস বুস্ট, অটো মিউজিক ও SFX",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "১০০% অফলাইন • প্রিভিউ ও MP4 এক্সপোর্টে একই সাউন্ড মিক্স",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // --- 1) VOICEOVER VOLUME & BOOSTER (0% - 300%) ---
                    val track = uiState.audioTrack
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "অডিও / ভয়েস সাউন্ড (Booster 0–300%)",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "${(uiState.voiceVolume * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.voiceVolume > 1.05f) GoldPrimary else CyanPrimary
                        )
                    }
                    Slider(
                        value = uiState.voiceVolume.coerceIn(0f, 3f),
                        onValueChange = onVoiceVolumeChange,
                        valueRange = 0f..3f,
                        colors = SliderDefaults.colors(
                            thumbColor = CyanPrimary,
                            activeTrackColor = CyanPrimary,
                            inactiveTrackColor = StudioBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_volume_slider")
                    )

                    if (track != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "Loudness: %.1f dB %s",
                                    track.loudnessDb,
                                    if (track.isQuiet) "• সাউন্ড কম" else "• ঠিক আছে"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (track.isQuiet) GoldPrimary else EmeraldAccent
                            )
                            if (track.isQuiet) {
                                OutlinedButton(
                                    onClick = onApplyRecommendedBoost,
                                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("apply_voice_boost_button")
                                ) {
                                    Text(
                                        text = "বুস্ট ${(track.recommendedBoostGain * 100).toInt()}%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldPrimary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    ToggleOptionRow(
                        icon = Icons.Outlined.RecordVoiceOver,
                        tint = CyanPrimary,
                        title = "Auto-Boost Quiet Voiceover",
                        subtitle = "কম সাউন্ডের অডিও অটো বাড়িয়ে ক্লিয়ার রাখবে (Soft-Limiter)",
                        checked = uiState.autoBoostVoice,
                        onCheckedChange = onToggleAutoBoostVoice,
                        tag = "toggle_auto_boost_voice"
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(StudioBorder)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // --- 2) AUTO BACKGROUND MUSIC (BGM) & SMART SPEECH DUCKING ---
                    ToggleOptionRow(
                        icon = Icons.Outlined.AutoAwesome,
                        tint = EmeraldAccent,
                        title = "Auto Background Music (১১টি মুড)",
                        subtitle = "স্ক্রিপ্ট ও সিন অনুযায়ী অটো মিউজিক ম্যাচ করবে (অফলাইন)",
                        checked = uiState.bgmEnabled,
                        onCheckedChange = onToggleBgm,
                        tag = "toggle_bgm"
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BGM / মিউজিক ভলিউম",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "${(uiState.bgmVolume * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.bgmEnabled) EmeraldAccent else TextMuted
                        )
                    }
                    Slider(
                        value = uiState.bgmVolume.coerceIn(0f, 1.5f),
                        onValueChange = onBgmVolumeChange,
                        valueRange = 0f..1.5f,
                        enabled = uiState.bgmEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = EmeraldAccent,
                            activeTrackColor = EmeraldAccent,
                            inactiveTrackColor = StudioBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bgm_volume_slider")
                    )

                    ToggleOptionRow(
                        icon = Icons.Outlined.Speed,
                        tint = GoldPrimary,
                        title = "Smart Speech Auto-Ducking",
                        subtitle = "কথা বন্ধে মিউজিক বেশি • কথা চলাকালীন মিউজিক কমে যাবে",
                        checked = uiState.autoDuckingEnabled,
                        onCheckedChange = onToggleAutoDucking,
                        tag = "toggle_auto_ducking"
                    )

                    if (uiState.bgmEnabled && uiState.autoDuckingEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "কথার নিচে মিউজিক লেভেল (Duck Level)",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "${(uiState.duckDepth * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldPrimary
                            )
                        }
                        Slider(
                            value = uiState.duckDepth.coerceIn(0.08f, 0.60f),
                            onValueChange = onDuckDepthChange,
                            valueRange = 0.08f..0.60f,
                            colors = SliderDefaults.colors(
                                thumbColor = GoldPrimary,
                                activeTrackColor = GoldPrimary,
                                inactiveTrackColor = StudioBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("duck_depth_slider")
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "অটো মিউজিক মুড প্রিভিউ (ট্যাপ করে শুনুন):",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BgmMood.entries.filter { it != BgmMood.NONE }.forEach { mood ->
                            FilterChip(
                                selected = false,
                                enabled = uiState.bgmEnabled,
                                onClick = { onPreviewBgmMood(mood) },
                                label = {
                                    Text(
                                        text = "${mood.emoji} ${mood.labelBn}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = StudioSurfaceElevated,
                                    labelColor = EmeraldAccent,
                                    disabledContainerColor = StudioSurfaceElevated.copy(alpha = 0.5f),
                                    disabledLabelColor = TextMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = uiState.bgmEnabled,
                                    selected = false,
                                    borderColor = EmeraldAccent.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("bgm_preview_${mood.key}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(StudioBorder)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // --- 3) PROCEDURAL 11-CATEGORY SFX (ALL EXISTING CONTROLS PRESERVED) ---
                    ToggleOptionRow(
                        icon = Icons.AutoMirrored.Outlined.VolumeUp,
                        tint = GoldPrimary,
                        title = "5-Category Studio SFX (100 Short Cues)",
                        subtitle = "সকল ০.৫s ও ১.০s আধুনিক সাউন্ড • Promo, UI, Sci-Fi ও Gaming • Smart Anti-Repeat",
                        checked = uiState.sfxEnabled,
                        onCheckedChange = onToggleSfx,
                        tag = "toggle_sfx"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SFX Volume (0–150%)",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "${(uiState.sfxVolume * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.sfxEnabled) GoldPrimary else TextMuted
                        )
                    }
                    Slider(
                        value = uiState.sfxVolume.coerceIn(0f, 1.5f),
                        onValueChange = onSfxVolumeChange,
                        valueRange = 0f..1.5f,
                        enabled = uiState.sfxEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = GoldPrimary,
                            activeTrackColor = GoldPrimary,
                            inactiveTrackColor = StudioBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sfx_volume_slider")
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Audition ${SfxCueType.entries.size} crisp offline SFX (0.5s / 1.0s) across ${SfxCategory.entries.size} categories:",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SfxCategory.entries.forEach { cat ->
                            val selected = cat == selectedSfxCat
                            FilterChip(
                                selected = selected,
                                onClick = { selectedSfxCat = cat },
                                label = {
                                    Text(
                                        text = cat.shortLabel,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldPrimary.copy(alpha = 0.22f),
                                    selectedLabelColor = GoldPrimary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("export_sfx_cat_${cat.name.lowercase()}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SfxCatalog.cuesIn(selectedSfxCat).forEach { cue ->
                            FilterChip(
                                selected = false,
                                enabled = uiState.sfxEnabled,
                                onClick = { onPreviewSfx(cue) },
                                label = {
                                    Text(
                                        text = "${cue.label} (${cue.durationLabel})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = StudioSurfaceElevated,
                                    labelColor = CyanPrimary,
                                    disabledContainerColor = StudioSurfaceElevated.copy(alpha = 0.5f),
                                    disabledLabelColor = TextMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = uiState.sfxEnabled,
                                    selected = false,
                                    borderColor = CyanPrimary.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sfx_preview_${cue.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Render Summary Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Project Summary",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    val exportDurMs = if (uiState.exportIncludeAudio) uiState.totalDurationMs else uiState.scriptDurationMs.takeIf { it > 500L } ?: uiState.totalDurationMs
                    val audioMs = uiState.audioTrack?.durationMs ?: 0L
                    val scriptMs = uiState.scriptDurationMs
                    val isMatched = audioMs > 500L && kotlin.math.abs(audioMs - scriptMs) <= 150L
                    SummaryLine("Slides", "${uiState.slides.size} animated 3D slides")
                    SummaryLine("Export Length", formatTimeMs(exportDurMs))
                    SummaryLine("Script Length", formatTimeMs(scriptMs))
                    val (resW, resH) = uiState.exportQuality.resolveDimensions(uiState.aspectRatio)
                    SummaryLine("Resolution", "${resW}×${resH} (${uiState.exportQuality.badge})")
                    SummaryLine(
                        "Codec",
                        if (uiState.exportIncludeAudio) {
                            "${uiState.exportCodec.label} • ${uiState.exportFps} FPS + Stereo AAC • FastStart"
                        } else {
                            "${uiState.exportCodec.label} • ${uiState.exportFps} FPS • FastStart"
                        }
                    )
                    SummaryLine(
                        "Audio Track",
                        if (!uiState.exportIncludeAudio) "Off • শুধু ভিডিও আল্ট্রা-ফাস্ট"
                        else uiState.audioTrack?.fileName ?: "Silent (no local audio loaded)"
                    )

                    if (audioMs > 500L) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isMatched) EmeraldAccent.copy(alpha = 0.14f) else GoldPrimary.copy(alpha = 0.14f),
                                    RoundedCornerShape(12.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isMatched) EmeraldAccent.copy(alpha = 0.45f) else GoldPrimary.copy(alpha = 0.45f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "অডিও: ${formatTimeMs(audioMs)} | স্ক্রিপ্ট: ${formatTimeMs(scriptMs)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMatched) EmeraldAccent else GoldPrimary
                                )
                                Text(
                                    text = if (isMatched) "✓ অডিও ও স্ক্রিপ্ট সমান আছে" else "সমান করতে অটো বাটনে ক্লিক করুন",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Button(
                                onClick = onAutoSyncAudio,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isMatched) EmeraldAccent else GoldPrimary,
                                    contentColor = InkDark
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("export_auto_match_duration_button")
                            ) {
                                Text(
                                    text = if (isMatched) "সমান ✓" else "অটো সমান",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmeraldAccent.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OfflineBolt,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Rendered 100% on-device. Zero internet or cloud uploads.",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldAccent
                        )
                    }
                }
            }

            // Action / Render State Card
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
                                "⚡+🔊 ভিডিও+অডিও ডাউনলোড (${uiState.exportQuality.badge})"
                            } else {
                                "⚡ শুধু ভিডিও ডাউনলোড (${uiState.exportQuality.badge})"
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
                                Text(
                                    text = "Rendering MP4...",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyanPrimary
                                )
                                Text(
                                    text = "${(state.progress * 100).toInt()}%",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldPrimary
                                )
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
                            Text(
                                text = state.statusMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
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
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Video Saved Offline!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = EmeraldAccent
                                    )
                                    Text(
                                        text = "${state.fileName} • ${String.format(Locale.US, "%.2f", mb)} MB",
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
                                            android.widget.Toast.makeText(
                                                context,
                                                "ভিডিও চালানোর মতো অ্যাপ পাওয়া যায়নি।",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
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
                                            android.widget.Toast.makeText(
                                                context,
                                                "শেয়ার করা সম্ভব হয়নি।",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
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
                                Text("Export Another Video", color = TextPrimary)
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
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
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

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ToggleOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurfaceElevated, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = InkDark,
                checkedTrackColor = CyanPrimary,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = StudioBorder
            )
        )
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}
