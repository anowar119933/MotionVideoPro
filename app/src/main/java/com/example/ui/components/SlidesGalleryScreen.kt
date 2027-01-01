package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CharacterScene
import com.example.data.EmojiIconDatabase
import com.example.data.FactCheckEngine
import com.example.data.FactCheckOverride
import com.example.data.MotionSlide
import com.example.data.VerdictType
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.data.SfxCueType
import com.example.data.SlideLayoutType
import com.example.data.formatSlideRange
import com.example.graphics.BangladeshiCharacters
import com.example.graphics.FullBodyCharacterRig
import com.example.graphics.PremiumIcons3D
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.NotoSerifBengaliFamily
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.BtnEmerald
import com.example.ui.theme.BtnEmeraldDeep
import com.example.ui.theme.BtnSunsetOrange
import com.example.ui.theme.BtnSunsetOrangeDeep
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SlidesGalleryScreen(
    slides: List<MotionSlide>,
    activeSlideIndex: Int,
    totalDurationMs: Long,
    onEditSlide: (MotionSlide) -> Unit,
    onDeleteSlide: (String) -> Unit,
    onJumpToSlide: (MotionSlide) -> Unit,
    onNudgeTiming: (String, Long, Long) -> Unit,
    onSetTiming: (String, Long, Long, Boolean) -> Unit,
    onAutoSyncAudio: () -> Unit,
    onQuickUpdateSlide: (MotionSlide) -> Unit,
    onPreviewSfx: (SfxCueType) -> Unit,
    onLoadDemo: () -> Unit,
    onOpenVisualPlanReview: () -> Unit = {},
    onMoveSlide: (Int, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var rolePickerSlide by remember { mutableStateOf<MotionSlide?>(null) }
    var posePickerSlide by remember { mutableStateOf<MotionSlide?>(null) }
    var bgPickerSlide by remember { mutableStateOf<MotionSlide?>(null) }
    var emojiPickerSlide by remember { mutableStateOf<MotionSlide?>(null) }
    var sfxPickerSlide by remember { mutableStateOf<MotionSlide?>(null) }
    var timingDialogSlide by remember { mutableStateOf<MotionSlide?>(null) }
    if (slides.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 360.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(StudioSurfaceElevated, RoundedCornerShape(20.dp))
                        .border(1.dp, StudioBorder, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Style,
                        contentDescription = null,
                        tint = CyanPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.empty_slides_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.empty_slides_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Script ট্যাব থেকে 'Copy Gemini Prompt Form' কপি করে অডিওসহ Gemini-তে দিন, তারপর প্রাপ্ত পাইথন কোড পেস্ট করে Generate Slides চাপুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(bottom = 2.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${slides.size} Slides",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    PremiumFilledBoxButton(
                        text = "Auto-Sync",
                        icon = Icons.Default.AutoAwesome,
                        accentStart = BtnSunsetOrange,
                        accentEnd = BtnSunsetOrangeDeep,
                        onClick = onAutoSyncAudio,
                        modifier = Modifier
                            .widthIn(min = 132.dp)
                            .testTag("auto_sync_audio_button")
                    )
                }
            }
        }

        itemsIndexed(slides, key = { idx, slide -> "${slide.id}_$idx" }) { _, slide ->
            val isActive = slide.index == activeSlideIndex
            SlideItemCard(
                slide = slide,
                isActive = isActive,
                maxDurationMs = totalDurationMs.coerceAtLeast(slide.endMs + 2000L),
                onTapCustomize = { onEditSlide(slide) },
                onTapPreview = { onJumpToSlide(slide) },
                onNudgeStart = { delta -> onNudgeTiming(slide.id, delta, 0L) },
                onNudgeEnd = { delta -> onNudgeTiming(slide.id, 0L, delta) },
                onSliderTiming = { st, en -> onSetTiming(slide.id, st, en, false) },
                onTapTimingBadge = { timingDialogSlide = slide },
                onTapCharacterBadge = { rolePickerSlide = slide },
                onTapPoseBadge = { posePickerSlide = slide },
                onTapBackdropBadge = { bgPickerSlide = slide },
                onTapEmojiBadge = { emojiPickerSlide = slide },
                onTapSfxBadge = { sfxPickerSlide = slide },
                onSelectFactCheck = { mode ->
                    onQuickUpdateSlide(slide.copy(factCheckOverride = mode))
                    when (mode) {
                        FactCheckOverride.RIGHT -> onPreviewSfx(SfxCueType.SUCCESS_CHIME)
                        FactCheckOverride.WRONG -> onPreviewSfx(SfxCueType.ERROR_BUZZER)
                        FactCheckOverride.AUTO -> onPreviewSfx(SfxCueType.BUBBLE_POP)
                    }
                },
                onDelete = { onDeleteSlide(slide.id) },
                canMoveUp = slide.index > 0,
                canMoveDown = slide.index < slides.lastIndex,
                onMoveUp = { onMoveSlide(slide.index, slide.index - 1) },
                onMoveDown = { onMoveSlide(slide.index, slide.index + 1) }
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    rolePickerSlide?.let { s ->
        QuickCharacterPickerSheet(
            slide = s,
            onDismiss = { rolePickerSlide = null },
            onSelect = { onQuickUpdateSlide(it) }
        )
    }
    posePickerSlide?.let { s ->
        QuickPosePickerSheet(
            slide = s,
            onDismiss = { posePickerSlide = null },
            onSelect = { onQuickUpdateSlide(it) }
        )
    }
    bgPickerSlide?.let { s ->
        QuickBackdropPickerSheet(
            slide = s,
            onDismiss = { bgPickerSlide = null },
            onSelect = { onQuickUpdateSlide(it) }
        )
    }
    emojiPickerSlide?.let { s ->
        QuickEmojiPickerSheet(
            slide = s,
            onDismiss = { emojiPickerSlide = null },
            onSelect = { onQuickUpdateSlide(it) }
        )
    }
    sfxPickerSlide?.let { s ->
        QuickSfxPickerSheet(
            slide = s,
            onPreviewSfx = onPreviewSfx,
            onDismiss = { sfxPickerSlide = null },
            onSelect = { onQuickUpdateSlide(it) }
        )
    }
    timingDialogSlide?.let { s ->
        val prevEnd = slides.getOrNull(s.index - 1)?.endMs
        SlideTimingDialog(
            slide = s,
            prevSlideEndMs = prevEnd,
            onApply = { st, en, ripple ->
                onSetTiming(s.id, st, en, ripple)
                timingDialogSlide = null
            },
            onDismiss = { timingDialogSlide = null }
        )
    }
}

@Composable
private fun SlideItemCard(
    slide: MotionSlide,
    isActive: Boolean,
    maxDurationMs: Long,
    onTapCustomize: () -> Unit,
    onTapPreview: () -> Unit,
    onNudgeStart: (Long) -> Unit,
    onNudgeEnd: (Long) -> Unit,
    onSliderTiming: (Long, Long) -> Unit,
    onTapTimingBadge: () -> Unit,
    onTapCharacterBadge: () -> Unit,
    onTapPoseBadge: () -> Unit,
    onTapBackdropBadge: () -> Unit,
    onTapEmojiBadge: () -> Unit,
    onTapSfxBadge: () -> Unit,
    onSelectFactCheck: (FactCheckOverride) -> Unit,
    onDelete: () -> Unit,
    canMoveUp: Boolean = false,
    canMoveDown: Boolean = false,
    onMoveUp: () -> Unit = {},
    onMoveDown: () -> Unit = {}
) {
    val borderColor = if (isActive) CyanPrimary else StudioBorder
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurface,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .border(if (isActive) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable { onTapCustomize() }
            .testTag("slide_item_card_${slide.index}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mini 3D Icon + Newspaper theme thumbnail
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(Color(slide.theme.bgTopHex), RoundedCornerShape(14.dp))
                        .border(1.5.dp, slide.theme.previewAccent, RoundedCornerShape(14.dp))
                        .clickable { onTapPreview() },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawIntoCanvas { c ->
                            if (slide.layoutType == SlideLayoutType.CHARACTER_SPEECH &&
                                slide.characterScene != CharacterScene.NONE
                            ) {
                                BangladeshiCharacters.drawCharacter(
                                    canvas = c.nativeCanvas,
                                    scene = slide.characterScene,
                                    cx = size.width / 2f,
                                    cy = size.height * 0.57f,
                                    size = size.minDimension * 0.88f,
                                    t = slide.index * 0.7f,
                                    beat = 0.4f,
                                    roleId = slide.characterRoleId
                                )
                            } else {
                                val iconEntry = EmojiIconDatabase.findIconByKey(slide.icon3DKey)
                                PremiumIcons3D.drawIconTile(
                                    canvas = c.nativeCanvas,
                                    type = iconEntry?.baseIcon ?: slide.icon3D,
                                    badgeTopHex = iconEntry?.badgeTopHex ?: slide.theme.accentPrimaryHex,
                                    badgeBottomHex = iconEntry?.badgeBottomHex ?: slide.theme.mastheadBgHex,
                                    rimHex = iconEntry?.rimHex ?: slide.theme.accentSecondaryHex,
                                    cx = size.width / 2f,
                                    cy = size.height / 2f,
                                    radius = size.minDimension * 0.36f,
                                    timeSec = slide.index * 0.7f,
                                    beatLevel = 0.4f
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(3.dp)
                            .background(StudioSurface.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 3.dp, vertical = 1.dp)
                    ) {
                        Text(text = slide.emoji, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onTapTimingBadge,
                        shape = RoundedCornerShape(8.dp),
                        color = slide.theme.previewAccent.copy(alpha = 0.2f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(1.dp, slide.theme.previewAccent.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .testTag("timing_badge_${slide.index}")
                    ) {
                        Text(
                            text = "#${slide.index + 1} • ${formatSlideRange(slide.startMs, slide.endMs)} ✎",
                            fontSize = 11.sp,
                            color = slide.theme.previewAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = slide.text,
                        fontFamily = NotoSerifBengaliFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Full-width horizontal scrollable badge strip (zero vertical character wrapping!)
            val bpSpec = remember(slide.phpCustomSpecJson) {
                com.example.phpstudio.BlueprintCustomSpec.fromJsonString(slide.phpCustomSpecJson)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (slide.phpCardStyle.isNotBlank()) {
                    MiniTag(text = slide.phpCardStyle.uppercase(), tint = CyanPrimary)
                } else {
                    MiniTag(text = slide.layoutType.label, tint = CyanPrimary)
                }
                if (bpSpec?.cartoon?.needed == true) {
                    MiniTag(
                        text = "কার্টুন: ${bpSpec.cartoon.role.ifBlank { bpSpec.cartoon.type }}",
                        tint = GoldPrimary
                    )
                } else if (slide.speakerLabel.isNotBlank()) {
                    MiniTag(text = slide.speakerLabel, tint = GoldPrimary)
                } else if (slide.statusPillLabel.isNotBlank()) {
                    MiniTag(
                        text = slide.statusPillLabel,
                        tint = Color(slide.statusPillColorHex)
                    )
                }
                if (bpSpec?.logo != null && !bpSpec.logo.isEmpty) {
                    MiniTag(text = "লোগো", tint = GoldPrimary)
                }
                if (bpSpec?.drawOps?.isNotEmpty() == true) {
                    MiniTag(text = "${bpSpec.drawOps.size} শেপ", tint = CyanPrimary)
                }
                if (slide.phpSfxKey.isNotBlank()) {
                    MiniTag(text = "SFX: ${slide.phpSfxKey}", tint = GoldPrimary)
                }
                when (FactCheckEngine.effectiveSlideVerdict(slide)) {
                    VerdictType.RIGHT -> MiniTag(text = "✅ সঠিক", tint = Color(0xFF00E676))
                    VerdictType.WRONG -> MiniTag(text = "❌ ভুল", tint = Color(0xFFFF2A2A))
                    VerdictType.NONE -> {}
                }
            }

            // Clean spacious action bar (full 48.dp touch targets, zero crowding!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = canMoveUp,
                        modifier = Modifier.testTag("move_slide_up_${slide.index}")
                    ) {
                        Text(
                            text = "↑",
                            color = if (canMoveUp) GoldPrimary else TextMuted.copy(alpha = 0.35f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        enabled = canMoveDown,
                        modifier = Modifier.testTag("move_slide_down_${slide.index}")
                    ) {
                        Text(
                            text = "↓",
                            color = if (canMoveDown) GoldPrimary else TextMuted.copy(alpha = 0.35f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onTapCustomize,
                        modifier = Modifier.testTag("edit_slide_btn_${slide.index}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.cd_edit_slide),
                            tint = CyanPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_slide_btn_${slide.index}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_slide),
                            tint = TextMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NudgeChip(label: String, testTag: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = CyanPrimary.copy(alpha = 0.14f),
        modifier = Modifier
            .border(1.dp, CyanPrimary.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .testTag(testTag)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = CyanPrimary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun OverrideBadgeChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    text: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = tint.copy(alpha = 0.14f),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MiniTag(text: String, tint: Color) {
    Box(
        modifier = Modifier
            .background(tint.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
            .border(1.dp, tint.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            maxLines = 1,
            softWrap = false
        )
    }
}
