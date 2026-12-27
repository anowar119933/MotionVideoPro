package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.HideImage
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.HomeScenesCatalog
import com.example.data.MotionSlide
import com.example.data.ShopScenesCatalog
import com.example.data.formatSlideRange
import com.example.data.formatTimeMs
import com.example.graphics.FullBodyCharacterRig
import com.example.ui.theme.BtnAmberGold
import com.example.ui.theme.BtnAmberGoldDeep
import com.example.ui.theme.BtnEmerald
import com.example.ui.theme.BtnEmeraldDeep
import com.example.ui.theme.BtnIndigo
import com.example.ui.theme.BtnIndigoDeep
import com.example.ui.theme.BtnOceanCyan
import com.example.ui.theme.BtnOceanCyanDeep
import com.example.ui.theme.BtnRoseCrimson
import com.example.ui.theme.BtnRoseCrimsonDeep
import com.example.ui.theme.BtnSunsetOrange
import com.example.ui.theme.BtnSunsetOrangeDeep
import com.example.ui.theme.BtnTeal
import com.example.ui.theme.BtnTealDeep
import com.example.ui.theme.BtnViolet
import com.example.ui.theme.BtnVioletDeep
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Full-screen offline Visual Plan Review & Edit Screen.
 * Lets users inspect and manually override EVERY slide's:
 * - Scene / Backdrop / Room / Shop
 * - Character(s)
 * - Action / Pose
 * - Icon / Emoji / Brand Logo (or Clear -> None!)
 * - Start / End Timing (synced with audio + manual adjust controls)
 *
 * Every manual change automatically sets `isUserLocked = true` so offline
 * auto-rematching will NEVER overwrite user choices!
 */
@Composable
fun VisualPlanReviewDialog(
    slides: List<MotionSlide>,
    totalDurationMs: Long,
    onDismiss: () -> Unit,
    onUpdateSlideLocked: (MotionSlide) -> Unit,
    onToggleLock: (String) -> Unit,
    onSetTiming: (String, Long, Long, Boolean) -> Unit,
    onNudgeTiming: (String, Long, Long) -> Unit,
    onAutoSyncAudio: () -> Unit,
    onRematchUnlocked: () -> Unit,
    onOpenFullEditor: (MotionSlide) -> Unit,
    onPreviewSlide: (MotionSlide) -> Unit
) {
    var rolePickerSlide by remember { mutableStateOf<MotionSlide?>(null) }
    var posePickerSlide by remember { mutableStateOf<MotionSlide?>(null) }
    var bgPickerSlide by remember { mutableStateOf<MotionSlide?>(null) }
    var emojiPickerSlide by remember { mutableStateOf<MotionSlide?>(null) }
    var timingSlide by remember { mutableStateOf<MotionSlide?>(null) }

    val lockedCount = remember(slides) { slides.count { it.isUserLocked } }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("visual_plan_review_dialog"),
            color = StudioBg
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header bar
                Surface(
                    color = StudioSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StudioBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(BtnViolet, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Visibility,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "ভিজ্যুয়াল প্ল্যান রিভিউ",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${slides.size}টি স্লাইড • 🔒 $lockedCount লকড • ${formatTimeMs(totalDurationMs)} (অফলাইন)",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("review_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "বন্ধ করুন",
                                    tint = TextPrimary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PremiumCompactBoxButton(
                                text = "অডিও সিঙ্ক",
                                icon = Icons.Default.AutoAwesome,
                                accentStart = BtnSunsetOrange,
                                accentEnd = BtnSunsetOrangeDeep,
                                onClick = onAutoSyncAudio,
                                modifier = Modifier.testTag("review_audio_sync_btn")
                            )
                            PremiumCompactBoxButton(
                                text = "আনলক রিম্যাচ",
                                icon = Icons.Default.Refresh,
                                accentStart = BtnIndigo,
                                accentEnd = BtnIndigoDeep,
                                onClick = onRematchUnlocked,
                                modifier = Modifier.testTag("review_rematch_unlocked_btn")
                            )
                        }
                    }
                }

                // Scrollable slide plan cards
                if (slides.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "আগে স্ক্রিপ্ট লিখে স্লাইড তৈরি করুন।",
                            color = TextSecondary,
                            fontSize = 15.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(slides, key = { _, s -> s.id }) { idx, slide ->
                            VisualPlanSlideCard(
                                index = idx,
                                slide = slide,
                                onToggleLock = { onToggleLock(slide.id) },
                                onPickScene = { bgPickerSlide = slide },
                                onPickCharacter = { rolePickerSlide = slide },
                                onPickPose = { posePickerSlide = slide },
                                onPickIcon = { emojiPickerSlide = slide },
                                onClearIcon = {
                                    onUpdateSlideLocked(
                                        slide.copy(
                                            emoji = "",
                                            extraEmojis = emptyList(),
                                            icon3DKey = "",
                                            paymentBrandKey = "",
                                            socialPlatformKey = "",
                                            brandLogoKey = "",
                                            explicitIconHint = "",
                                            isUserLocked = true
                                        )
                                    )
                                },
                                onOpenTiming = { timingSlide = slide },
                                onNudgeStart = { delta -> onNudgeTiming(slide.id, delta, 0L) },
                                onNudgeEnd = { delta -> onNudgeTiming(slide.id, 0L, delta) },
                                onOpenFullEditor = { onOpenFullEditor(slide) },
                                onPreview = {
                                    onPreviewSlide(slide)
                                    onDismiss()
                                }
                            )
                        }
                    }
                }

                // Bottom footer button
                Surface(
                    color = StudioSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StudioBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        PremiumFilledBoxButton(
                            text = "প্ল্যান ঠিক আছে • স্টুডিওতে ফিরুন",
                            icon = Icons.Default.PlayArrow,
                            accentStart = BtnEmerald,
                            accentEnd = BtnEmeraldDeep,
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("review_done_btn")
                        )
                    }
                }
            }
        }
    }

    rolePickerSlide?.let { target ->
        QuickCharacterPickerSheet(
            slide = target,
            onDismiss = { rolePickerSlide = null },
            onSelect = { updated ->
                onUpdateSlideLocked(updated.copy(isUserLocked = true))
                rolePickerSlide = null
            }
        )
    }
    posePickerSlide?.let { target ->
        QuickPosePickerSheet(
            slide = target,
            onDismiss = { posePickerSlide = null },
            onSelect = { updated ->
                onUpdateSlideLocked(updated.copy(isPoseManual = true, isUserLocked = true))
                posePickerSlide = null
            }
        )
    }
    bgPickerSlide?.let { target ->
        QuickBackdropPickerSheet(
            slide = target,
            onDismiss = { bgPickerSlide = null },
            onSelect = { updated ->
                onUpdateSlideLocked(updated.copy(isUserLocked = true))
                bgPickerSlide = null
            }
        )
    }
    emojiPickerSlide?.let { target ->
        QuickEmojiPickerSheet(
            slide = target,
            onDismiss = { emojiPickerSlide = null },
            onSelect = { updated ->
                onUpdateSlideLocked(updated.copy(isUserLocked = true))
                emojiPickerSlide = null
            }
        )
    }
    timingSlide?.let { target ->
        val idx = slides.indexOfFirst { it.id == target.id }
        val prevEnd = if (idx > 0) slides[idx - 1].endMs else null
        SlideTimingDialog(
            slide = target,
            prevSlideEndMs = prevEnd,
            onApply = { st, en, ripple ->
                onSetTiming(target.id, st, en, ripple)
                timingSlide = null
            },
            onDismiss = { timingSlide = null }
        )
    }
}

@Composable
private fun VisualPlanSlideCard(
    index: Int,
    slide: MotionSlide,
    onToggleLock: () -> Unit,
    onPickScene: () -> Unit,
    onPickCharacter: () -> Unit,
    onPickPose: () -> Unit,
    onPickIcon: () -> Unit,
    onClearIcon: () -> Unit,
    onOpenTiming: () -> Unit,
    onNudgeStart: (Long) -> Unit,
    onNudgeEnd: (Long) -> Unit,
    onOpenFullEditor: () -> Unit,
    onPreview: () -> Unit
) {
    val sceneLabel = remember(slide.motionStyle, slide.backdrop, slide.settingDetails) {
        when {
            HomeScenesCatalog.isHomeSceneStyle(slide.motionStyle) ->
                HomeScenesCatalog.parseStyleValue(slide.motionStyle).first?.titleBn ?: slide.backdrop.label
            ShopScenesCatalog.isShopSceneStyle(slide.motionStyle) ->
                ShopScenesCatalog.findById(slide.motionStyle)?.titleBn ?: slide.backdrop.label
            slide.settingDetails.isNotBlank() -> slide.settingDetails
            else -> slide.backdrop.label
        }
    }
    val roleLabel = remember(slide.characterRoleId, slide.castMode) {
        val base = FullBodyCharacterRig.findById(slide.characterRoleId).displayLabel.substringBefore(" (")
        val countTag = when (slide.castMode) {
            com.example.data.CastMode.SOLO -> "১ জন"
            com.example.data.CastMode.DIALOGUE_2 -> "২ জন"
            com.example.data.CastMode.GROUP_3 -> "দল"
            com.example.data.CastMode.CROWD_RALLY -> "ভিড়"
        }
        "$base ($countTag)"
    }
    val iconLabel = remember(slide.emoji, slide.brandLogoKey, slide.paymentBrandKey, slide.socialPlatformKey) {
        when {
            slide.emoji.isNotBlank() -> slide.emoji
            slide.paymentBrandKey.isNotBlank() -> slide.paymentBrandKey
            slide.socialPlatformKey.isNotBlank() -> slide.socialPlatformKey
            slide.brandLogoKey.isNotBlank() -> slide.brandLogoKey
            else -> "কিছু না"
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (slide.isUserLocked) 1.5.dp else 1.dp,
                color = if (slide.isUserLocked) GoldPrimary.copy(alpha = 0.85f) else StudioBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("review_slide_card_$index")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top row: Slide number + Lock toggle + Preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(CyanPrimary.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "স্লাইড #${index + 1}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanPrimary
                        )
                    }
                    Surface(
                        onClick = onToggleLock,
                        shape = RoundedCornerShape(10.dp),
                        color = if (slide.isUserLocked) GoldPrimary.copy(alpha = 0.2f) else StudioSurfaceElevated,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .border(
                                1.dp,
                                if (slide.isUserLocked) GoldPrimary else StudioBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .testTag("review_lock_btn_$index")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (slide.isUserLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = null,
                                tint = if (slide.isUserLocked) GoldPrimary else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (slide.isUserLocked) "লকড" else "অটো",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (slide.isUserLocked) GoldPrimary else TextSecondary
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = onPreview,
                        shape = RoundedCornerShape(10.dp),
                        color = BtnTeal.copy(alpha = 0.22f),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .border(1.dp, BtnTeal.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "প্রিভিউ", tint = EmeraldAccent, modifier = Modifier.size(18.dp))
                            Text("দেখুন", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldAccent)
                        }
                    }
                }
            }

            // Exact verbatim script text
            Text(
                text = slide.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                lineHeight = 20.sp
            )

            // Match explanation badge
            if (slide.visualMatchReason.isNotBlank()) {
                Text(
                    text = slide.visualMatchReason,
                    fontSize = 11.sp,
                    color = CyanPrimary.copy(alpha = 0.9f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Timing row with manual +/- buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = onOpenTiming,
                    shape = RoundedCornerShape(10.dp),
                    color = StudioSurfaceElevated,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = "সময়", tint = GoldPrimary, modifier = Modifier.size(16.dp))
                        Text(
                            text = formatSlideRange(slide.startMs, slide.endMs),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }
                TimingNudgeChip("-0.5s শুরু") { onNudgeStart(-500L) }
                TimingNudgeChip("+0.5s শুরু") { onNudgeStart(500L) }
                TimingNudgeChip("-0.5s শেষ") { onNudgeEnd(-500L) }
                TimingNudgeChip("+0.5s শেষ") { onNudgeEnd(500L) }
            }

            // Editable visual plan attributes (scene, character, action, icon, clear icon, full edit)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReviewOptionButton(
                    label = sceneLabel,
                    prefix = "দৃশ্য",
                    icon = Icons.Default.Landscape,
                    color = BtnOceanCyan,
                    deepColor = BtnOceanCyanDeep,
                    onClick = onPickScene
                )
                ReviewOptionButton(
                    label = roleLabel,
                    prefix = "চরিত্র",
                    icon = Icons.Default.Person,
                    color = BtnViolet,
                    deepColor = BtnVioletDeep,
                    onClick = onPickCharacter
                )
                ReviewOptionButton(
                    label = slide.pose.label,
                    prefix = "কাজ",
                    icon = Icons.Default.DirectionsRun,
                    color = BtnAmberGold,
                    deepColor = BtnAmberGoldDeep,
                    onClick = onPickPose
                )
                ReviewOptionButton(
                    label = iconLabel,
                    prefix = "আইকন",
                    icon = Icons.Default.EmojiEmotions,
                    color = BtnTeal,
                    deepColor = BtnTealDeep,
                    onClick = onPickIcon
                )
                ReviewOptionButton(
                    label = "আইকন মুছুন",
                    prefix = "পরিষ্কার",
                    icon = Icons.Default.HideImage,
                    color = BtnRoseCrimson,
                    deepColor = BtnRoseCrimsonDeep,
                    onClick = onClearIcon
                )
                ReviewOptionButton(
                    label = "সম্পূর্ণ এডিট",
                    prefix = "বিস্তারিত",
                    icon = Icons.Default.Edit,
                    color = BtnIndigo,
                    deepColor = BtnIndigoDeep,
                    onClick = onOpenFullEditor
                )
            }
        }
    }
}

@Composable
private fun TimingNudgeChip(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
        }
    }
}

@Composable
private fun ReviewOptionButton(
    prefix: String,
    label: String,
    icon: ImageVector,
    color: Color,
    deepColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = deepColor.copy(alpha = 0.85f),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .border(1.dp, color.copy(alpha = 0.9f), RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(color, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
            Column {
                Text(
                    text = prefix,
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
