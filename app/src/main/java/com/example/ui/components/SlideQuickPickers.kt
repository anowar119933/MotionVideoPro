package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MotionSlide
import com.example.data.SfxCatalog
import com.example.data.SfxCategory
import com.example.data.SfxCueType
import com.example.data.UniversalAssetCatalog
import com.example.graphics.BangladeshiCharacters
import com.example.graphics.FullBodyCharacterRig
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickCharacterPickerSheet(
    slide: MotionSlide,
    onDismiss: () -> Unit,
    onSelect: (MotionSlide) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Swap Full-Body Character • Slide #${slide.index + 1}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FullBodyCharacterRig.ROLES, key = { it.id }) { role ->
                    val selected = slide.characterRoleId == role.id
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) CyanPrimary.copy(alpha = 0.2f) else StudioSurfaceElevated)
                            .border(
                                if (selected) 2.dp else 1.dp,
                                if (selected) CyanPrimary else StudioBorder,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                onSelect(
                                    slide.copy(
                                        characterRoleId = role.id,
                                        characterScene = role.fallbackScene,
                                        activeSpeaker = role.id
                                    )
                                )
                                onDismiss()
                            }
                            .padding(vertical = 8.dp, horizontal = 6.dp)
                            .testTag("quick_role_${role.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Canvas(modifier = Modifier.size(56.dp)) {
                            drawIntoCanvas { c ->
                                BangladeshiCharacters.drawCharacter(
                                    canvas = c.nativeCanvas,
                                    scene = role.fallbackScene,
                                    cx = size.width / 2f,
                                    cy = size.height * 0.56f,
                                    size = size.minDimension * 0.92f,
                                    t = 0.8f,
                                    beat = 0.35f,
                                    roleId = role.id
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = role.displayLabel,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) CyanPrimary else TextSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickEmojiPickerSheet(
    slide: MotionSlide,
    onDismiss: () -> Unit,
    onSelect: (MotionSlide) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCatId by remember { mutableStateOf(UniversalAssetCatalog.ALL_CATEGORIES.first().id) }
    val activeCat = UniversalAssetCatalog.ALL_CATEGORIES.firstOrNull { it.id == selectedCatId }
        ?: UniversalAssetCatalog.ALL_CATEGORIES.first()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Swap Emoji • Slide #${slide.index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(text = slide.emoji, fontSize = 26.sp)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                UniversalAssetCatalog.ALL_CATEGORIES.forEach { cat ->
                    val selected = cat.id == selectedCatId
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCatId = cat.id },
                        label = { Text(cat.title, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(activeCat.emojis, key = { "${activeCat.id}_$it" }) { em ->
                    val selected = slide.emoji == em
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) GoldPrimary.copy(alpha = 0.26f) else StudioSurfaceElevated)
                            .border(
                                if (selected) 2.dp else 1.dp,
                                if (selected) GoldPrimary else StudioBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                val updatedExtras = (listOf(slide.emoji) + slide.extraEmojis)
                                    .filter { it.isNotBlank() && it != em }
                                    .distinct()
                                    .take(5)
                                onSelect(slide.copy(emoji = em, extraEmojis = updatedExtras))
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = em, fontSize = 22.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickSfxPickerSheet(
    slide: MotionSlide,
    onPreviewSfx: (SfxCueType) -> Unit,
    onDismiss: () -> Unit,
    onSelect: (MotionSlide) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember { mutableStateOf(slide.sfxCue.category) }
    val cues = remember(selectedCategory) { SfxCatalog.cuesIn(selectedCategory) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "11-Category SFX Picker • Slide #${slide.index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Tap any cue to audition & assign • Current: ${slide.sfxCue.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldPrimary
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SfxCategory.entries.forEach { cat ->
                    val selected = cat == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.shortLabel, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cues, key = { it.name }) { cue ->
                    val selected = slide.sfxCue == cue
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) GoldPrimary.copy(alpha = 0.22f) else StudioSurfaceElevated)
                            .border(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) GoldPrimary else StudioBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                onPreviewSfx(cue)
                                onSelect(slide.copy(sfxCue = cue))
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("quick_sfx_${cue.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Preview ${cue.label}",
                            tint = if (selected) GoldPrimary else CyanPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = cue.label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) GoldPrimary else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Text(
                text = "Tap outside to close after choosing your preferred SFX.",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
