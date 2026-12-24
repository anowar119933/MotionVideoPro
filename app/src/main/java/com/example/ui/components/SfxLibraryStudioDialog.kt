package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.MotionSlide
import com.example.data.SfxCatalog
import com.example.data.SfxCueType
import com.example.data.SfxSection11Groups
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Section 11 (ক–জ) Interactive Sound Effects & Background Music (BGM) Studio Dialog.
 * Allows instant offline auditioning of every SFX/BGM sound and one-tap assignment
 * to the active slide (SFX cue + optional looping BGM mood).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SfxLibraryStudioDialog(
    activeSlide: MotionSlide?,
    onPreviewSfx: (SfxCueType) -> Unit,
    onApplySlideUpdate: (MotionSlide) -> Unit,
    onDismiss: () -> Unit
) {
    val groups = remember { SfxSection11Groups.ALL_GROUPS }
    var selectedGroupIndex by remember { mutableIntStateOf(0) }
    val activeGroup = groups[selectedGroupIndex.coerceIn(0, groups.lastIndex)]

    var selectedCue by remember(selectedGroupIndex) {
        mutableStateOf(
            activeGroup.items.firstOrNull { (cue, _) ->
                cue == activeSlide?.sfxCue || cue.name == activeSlide?.bgmCueKey
            }?.first ?: activeGroup.items.first().first
        )
    }
    val selectedLabelBn = remember(activeGroup, selectedCue) {
        activeGroup.items.firstOrNull { it.first == selectedCue }?.second ?: selectedCue.label
    }
    val currentBgm = remember(activeSlide?.bgmCueKey) {
        SfxCatalog.resolveBgmFromKey(activeSlide?.bgmCueKey.orEmpty())
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 760.dp)
                .border(1.dp, StudioBorder, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = StudioSurface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "সাউন্ড ইফেক্টস ও BGM স্টুডিও",
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${SfxCueType.entries.size}টি শর্ট স্টুডিও SFX (0.5s / 1.0s) • স্লাইড #${(activeSlide?.index ?: 0) + 1}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_sfx_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Active Sound & Current Slide Summary Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF102A43), Color(0xFF1E1B4B))
                            )
                        )
                        .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (selectedCue.isBgm) Icons.Default.MusicNote else Icons.Default.GraphicEq,
                                    contentDescription = "নির্বাচিত সাউন্ড",
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = selectedLabelBn,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "বর্তমান SFX: ${activeSlide?.sfxCue?.label ?: "নেই"}",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "বর্তমান BGM: ${currentBgm?.label ?: "বন্ধ (নেই)"}",
                                color = CyanPrimary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = { onPreviewSfx(selectedCue) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("sfx_studio_play_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = InkDark
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "শুনুন",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("শুনুন", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Category Chips (ক–জ)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    groups.forEachIndexed { idx, group ->
                        val selected = idx == selectedGroupIndex
                        FilterChip(
                            selected = selected,
                            onClick = { selectedGroupIndex = idx },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sfx_group_${group.id}"),
                            label = {
                                Text(
                                    text = group.titleBn,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = StudioSurfaceElevated,
                                labelColor = TextSecondary,
                                selectedContainerColor = GoldPrimary.copy(alpha = 0.22f),
                                selectedLabelColor = GoldPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = StudioBorder,
                                selectedBorderColor = GoldPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "যেকোনো সাউন্ডে ট্যাপ করে সরাসরি শুনুন ও নির্বাচন করুন:",
                    color = TextMuted,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Sound Item Chips
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 260.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeGroup.items.forEach { (cue, labelBn) ->
                            val isSelected = cue == selectedCue
                            val isAssigned = cue == activeSlide?.sfxCue || cue == currentBgm
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedCue = cue
                                        onPreviewSfx(cue)
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isSelected -> CyanPrimary.copy(alpha = 0.22f)
                                    isAssigned -> GoldPrimary.copy(alpha = 0.14f)
                                    else -> StudioSurfaceElevated
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 1.6.dp else 1.dp,
                                    color = when {
                                        isSelected -> CyanPrimary
                                        isAssigned -> GoldPrimary.copy(alpha = 0.65f)
                                        else -> StudioBorder
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (cue.isBgm) Icons.Default.MusicNote else Icons.Default.VolumeUp,
                                        contentDescription = labelBn,
                                        tint = if (isSelected) CyanPrimary else if (cue.isBgm) GoldPrimary else TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = labelBn,
                                        color = if (isSelected) TextPrimary else TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (activeSlide != null) {
                                val updated = if (selectedCue.isBgm) {
                                    activeSlide.copy(bgmCueKey = "")
                                } else {
                                    activeSlide.copy(sfxCue = SfxCueType.FAST_AIR_WHOOSH)
                                }
                                onApplySlideUpdate(updated)
                            }
                            onDismiss()
                        },
                        enabled = activeSlide != null,
                        modifier = Modifier
                            .weight(0.40f)
                            .height(48.dp)
                            .testTag("sfx_studio_clear_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StudioBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "রিসেট",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedCue.isBgm) "BGM বন্ধ" else "রিসেট",
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = {
                            if (activeSlide != null) {
                                val updated = if (selectedCue.isBgm) {
                                    activeSlide.copy(bgmCueKey = selectedCue.name)
                                } else {
                                    activeSlide.copy(sfxCue = selectedCue)
                                }
                                onApplySlideUpdate(updated)
                            }
                            onDismiss()
                        },
                        enabled = activeSlide != null,
                        modifier = Modifier
                            .weight(0.60f)
                            .height(48.dp)
                            .testTag("sfx_studio_apply_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanPrimary,
                            contentColor = InkDark
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "যোগ করুন",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedCue.isBgm) "BGM স্লাইডে যোগ করুন" else "SFX স্লাইডে যোগ করুন",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
