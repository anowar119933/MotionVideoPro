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
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.MotionSlide
import com.example.data.SceneBackdrop
import com.example.data.SfxCatalog
import com.example.data.SfxCategory
import com.example.data.SfxCueType
import com.example.data.UniversalAssetCatalog
import com.example.graphics.BangladeshiCharacters
import com.example.graphics.FullBodyCharacterRig
import com.example.graphics.scenes.SceneCategory
import com.example.graphics.scenes.WorldSceneCatalog
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.InkDark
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
    var selectedFilter by remember { mutableStateOf("all") }
    val familyIds = remember {
        setOf(
            "father", "father_retired", "mother", "mother_in_law",
            "elder_son", "young_son_struggling", "selfish_brother", "expat_son",
            "caring_bouma", "quarrelsome_bouma", "young_sister", "married_sister",
            "grandfather", "grandmother", "brother_sister", "baby_child", "boy", "girl",
            "neighbor_gossip", "arbitrator_salish"
        )
    }
    val businessIds = remember {
        setOf(
            "entrepreneur_startup", "business_mentor", "critic_mocker",
            "customer_buyer", "staff_worker", "delivery_rider", "bank_officer_lender",
            "businessman", "shopkeeper", "freelancer", "worker", "narrator"
        )
    }
    val visibleRoles = remember(selectedFilter) {
        when (selectedFilter) {
            "family" -> FullBodyCharacterRig.ROLES.filter { it.id in familyIds }
            "business" -> FullBodyCharacterRig.ROLES.filter { it.id in businessIds }
            else -> FullBodyCharacterRig.ROLES
        }
    }
    var showCartoonCreator by remember { mutableStateOf(false) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var customRoles by remember { mutableStateOf(com.example.data.CustomCharacterManager.listAllCustomRoleIds(ctx)) }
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Swap Character • Slide #${slide.index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                androidx.compose.material3.Button(
                    onClick = { showCartoonCreator = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = InkDark
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_cartoon_creator_from_picker")
                ) {
                    Text(
                        text = "ছবি থেকে কার্টুন",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == "all",
                    onClick = { selectedFilter = "all" },
                    label = { Text("All (${FullBodyCharacterRig.ROLES.size})", fontSize = 12.sp, maxLines = 1) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("role_filter_all"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                        selectedLabelColor = CyanPrimary
                    )
                )
                FilterChip(
                    selected = selectedFilter == "family",
                    onClick = { selectedFilter = "family" },
                    label = { Text("Family Drama (পারিবারিক)", fontSize = 12.sp, maxLines = 1) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("role_filter_family"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                        selectedLabelColor = CyanPrimary
                    )
                )
                FilterChip(
                    selected = selectedFilter == "business",
                    onClick = { selectedFilter = "business" },
                    label = { Text("Business (ব্যবসা)", fontSize = 12.sp, maxLines = 1) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("role_filter_business"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                        selectedLabelColor = CyanPrimary
                    )
                )
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visibleRoles, key = { it.id }) { role ->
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
                            text = if (role.id in customRoles) "★ ${role.displayLabel}" else role.displayLabel,
                            fontSize = 10.sp,
                            fontWeight = if (selected || role.id in customRoles) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                selected -> CyanPrimary
                                role.id in customRoles -> GoldPrimary
                                else -> TextSecondary
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
    if (showCartoonCreator) {
        CustomCartoonCreatorDialog(
            initialRoleId = slide.characterRoleId,
            onApplied = {
                customRoles = com.example.data.CustomCharacterManager.listAllCustomRoleIds(ctx)
            },
            onDismiss = { showCartoonCreator = false }
        )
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
                    text = "100 Studio SFX (0.5s/1.0s) • Slide #${slide.index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Tap any cue to audition & assign • Current: ${slide.sfxCue.label} (${slide.sfxCue.durationLabel})",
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickPosePickerSheet(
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
            Column {
                Text(
                    text = "Pose & Acting Expression • Slide #${slide.index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "One-click swap for body pose and acting mood",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanPrimary
                )
            }
            Text(
                text = "Body Pose",
                style = MaterialTheme.typography.labelMedium,
                color = GoldPrimary,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CharacterPose.entries.forEach { poseOption ->
                    val selected = slide.pose == poseOption
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) CyanPrimary.copy(alpha = 0.22f) else StudioSurfaceElevated)
                            .border(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) CyanPrimary else StudioBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                onSelect(
                                    slide.copy(
                                        pose = poseOption,
                                        isPoseManual = true,
                                        isWalking = poseOption == CharacterPose.WALKING
                                    )
                                )
                            }
                            .testTag("quick_pose_${poseOption.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = poseOption.label,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) CyanPrimary else TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
            Text(
                text = "Acting Expression",
                style = MaterialTheme.typography.labelMedium,
                color = GoldPrimary,
                fontWeight = FontWeight.Bold
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CharacterExpression.entries, key = { it.name }) { expr ->
                    val selected = slide.characterExpression == expr
                    Box(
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
                                onSelect(slide.copy(characterExpression = expr))
                                onDismiss()
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("quick_expr_${expr.name.lowercase()}"),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = expr.label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) GoldPrimary else TextPrimary,
                            maxLines = 1,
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
fun QuickBackdropPickerSheet(
    slide: MotionSlide,
    onDismiss: () -> Unit,
    onSelect: (MotionSlide) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember { mutableStateOf(SceneCategory.VILLAGE_RURAL) }
    val worldScenes = remember(selectedCategory) {
        WorldSceneCatalog.ALL_SCENES.filter { it.category == selectedCategory }
    }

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
                    text = "Background Scene Picker • Slide #${slide.index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Swap to Sunburst Explainer or any of 94 2D world scenes",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanPrimary
                )
            }
            // Instant Sunburst Explainer shortcut
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GoldPrimary.copy(alpha = 0.16f))
                        .border(1.dp, GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .clickable {
                            onSelect(
                                slide.copy(
                                    backdrop = SceneBackdrop.WARM_CREAM,
                                    settingDetails = "২০২৭ টিপস সানবার্স্ট"
                                )
                            )
                            onDismiss()
                        }
                        .padding(horizontal = 10.dp)
                        .testTag("quick_bg_sunburst"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📊 ২০২৭ সানবার্স্ট",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(StudioSurfaceElevated)
                        .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            onSelect(
                                slide.copy(
                                    backdrop = SceneBackdrop.STUDIO_DARK,
                                    settingDetails = ""
                                )
                            )
                            onDismiss()
                        }
                        .padding(horizontal = 10.dp)
                        .testTag("quick_bg_auto"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Auto (Studio)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SceneCategory.entries.forEach { cat ->
                    val selected = cat == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.titleBn, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(worldScenes, key = { it.name }) { ws ->
                    val selected = slide.settingDetails.contains(ws.titleBn)
                    val mappedBackdrop = when (ws.category) {
                        SceneCategory.VILLAGE_RURAL -> SceneBackdrop.LUSH_VILLAGE
                        SceneCategory.CITY_URBAN -> SceneBackdrop.CITY_SKYLINE
                        SceneCategory.ROADS_BRIDGES -> SceneBackdrop.HIGHWAY_BRIDGE
                        SceneCategory.TERMINALS_PORTS -> SceneBackdrop.LAUNCH_TERMINAL
                        SceneCategory.RIVERS_SEA_HAOR -> SceneBackdrop.RIVER_SAILBOAT
                        SceneCategory.MOUNTAINS_FORESTS -> SceneBackdrop.MISTY_HILLS_WATERFALL
                        SceneCategory.SHOPS_MARKETS -> SceneBackdrop.MARKET_SHOP
                        SceneCategory.LANDMARKS_WORLD -> SceneBackdrop.CITY_SKYLINE
                        SceneCategory.HOMES_INSTITUTIONS -> SceneBackdrop.MODERN_OFFICE
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) CyanPrimary.copy(alpha = 0.20f) else StudioSurfaceElevated)
                            .border(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) CyanPrimary else StudioBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                onSelect(
                                    slide.copy(
                                        backdrop = mappedBackdrop,
                                        settingDetails = ws.titleBn
                                    )
                                )
                                onDismiss()
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("quick_bg_${ws.name.lowercase()}"),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = ws.titleBn,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) CyanPrimary else TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
