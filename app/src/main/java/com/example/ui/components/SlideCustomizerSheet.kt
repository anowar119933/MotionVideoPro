package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Animation3DStyle
import com.example.data.AssetCategory
import com.example.data.BgmMood
import com.example.data.CameraFraming
import com.example.data.CardBoxStyle
import com.example.data.CardEntranceStyle
import com.example.data.CastMode
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.CharacterScene
import com.example.data.CustomCharacterManager
import com.example.data.EmojiIconDatabase
import com.example.data.HumanMotionIcon
import com.example.data.InteractionMode
import com.example.data.MotionSlide
import com.example.data.MovingPropType
import com.example.data.NewspaperTheme
import com.example.data.PlaceType
import com.example.data.SceneBackdrop
import com.example.data.ScenePositioning
import com.example.data.SceneSchemaMapper
import com.example.data.SfxCatalog
import com.example.data.SfxCategory
import com.example.data.SfxCueType
import com.example.data.SlideFontStyle
import com.example.data.SlideLayoutType
import com.example.data.TextRevealStyle
import com.example.data.TransitionStyle
import com.example.data.UniversalAssetCatalog
import com.example.graphics.BangladeshiCharacters
import com.example.graphics.BangladeshiPaymentBadges
import com.example.graphics.FullBodyCharacterRig
import com.example.graphics.MotionTemplateRenderer
import com.example.graphics.PremiumIcons3D
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HindSiliguriFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlideCustomizerSheet(
    slide: MotionSlide,
    onDismiss: () -> Unit,
    onSave: (MotionSlide) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember(slide.id) { mutableStateOf(slide) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(AssetCategory.ALL) }
    var selectedUniversalCatId by remember { mutableStateOf(UniversalAssetCatalog.ALL_CATEGORIES.first().id) }
    var selectedSfxCategory by remember { mutableStateOf(slide.sfxCue.category) }

    val filteredEmojis = remember(searchQuery, selectedCategory) {
        EmojiIconDatabase.searchEmojis(searchQuery, selectedCategory)
    }
    val filteredIcons = remember(searchQuery, selectedCategory) {
        EmojiIconDatabase.searchIcons(searchQuery, selectedCategory)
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Customize Slide #${slide.index + 1}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "${EmojiIconDatabase.totalEmojiCount}+ offline emojis, 600+ 3D icons & dynamic scenes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Text(text = draft.emoji, fontSize = 32.sp)
            }

            // Headline text input
            OutlinedTextField(
                value = draft.text,
                onValueChange = { draft = draft.copy(text = it) },
                label = { Text("Headline / Speech Text") },
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = HindSiliguriFamily),
                minLines = 2,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanPrimary,
                    unfocusedBorderColor = StudioBorder,
                    focusedContainerColor = StudioSurfaceElevated,
                    unfocusedContainerColor = StudioSurfaceElevated
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("customizer_text_field")
            )

            // Studio Motion Slide Fields (subtitle, cardStyle, exact 13 SFX)
            SectionLabel("24 FPS Studio Motion (Subtitle • Card Style • 13 SFX)")
            OutlinedTextField(
                value = draft.phpSubtitle,
                onValueChange = { draft = draft.copy(phpSubtitle = it) },
                label = { Text("Studio Subtitle (ঐচ্ছিক সাবটাইটেল)") },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindSiliguriFamily),
                minLines = 1,
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("customizer_php_subtitle")
            )
            Text(text = "Card Style", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("spotlight", "split", "vs", "checklist", "hero", "flow", "quote", "stat").forEach { cs ->
                    val selected = draft.phpCardStyle.equals(cs, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { draft = draft.copy(phpCardStyle = cs) },
                        label = { Text(cs, fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("php_card_style_$cs"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.24f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }
            Text(text = "Studio 44.1kHz SFX (13 Exact Effects)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                com.example.phpstudio.PhpStudioSfx.entries.forEach { sfx ->
                    val selected = draft.phpSfxKey.equals(sfx.key, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { draft = draft.copy(phpSfxKey = sfx.key) },
                        label = { Text(sfx.label, fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("php_sfx_${sfx.key}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }

            // Scene Type & Optional Override Controls
            SectionLabel("সিনের ধরন ও ঐচ্ছিক মান (অটো-ম্যাচের চেয়ে অগ্রাধিকার)")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("content" to "content (মূল কনটেন্ট)", "app_promo" to "app_promo (অ্যাপ প্রোমো)").forEach { (typeKey, label) ->
                    val selected = if (typeKey == "app_promo") draft.isAppPromo else !draft.isAppPromo
                    Surface(
                        onClick = { draft = draft.copy(sceneType = typeKey) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) (if (typeKey == "app_promo") GoldPrimary.copy(alpha = 0.25f) else CyanPrimary.copy(alpha = 0.22f)) else StudioSurfaceElevated,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .border(
                                1.dp,
                                if (selected) (if (typeKey == "app_promo") GoldPrimary else CyanPrimary) else StudioBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .testTag("scene_type_$typeKey")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) TextPrimary else TextSecondary
                            )
                        }
                    }
                }

            OutlinedTextField(
                value = draft.headline,
                onValueChange = { draft = draft.copy(headline = it) },
                label = { Text("headline (ঐচ্ছিক শিরোনাম)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("schema_headline")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft.highlightedKeywords.joinToString(", "),
                    onValueChange = { raw ->
                        draft = draft.copy(
                            highlightedKeywords = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        )
                    },
                    label = { Text("keywords (কমা দিয়ে)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("schema_keywords")
                )
                OutlinedTextField(
                    value = draft.icons.joinToString(", "),
                    onValueChange = { raw ->
                        val parsed = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        draft = draft.copy(
                            icons = parsed,
                            explicitIconHint = parsed.firstOrNull().orEmpty()
                        )
                    },
                    label = { Text("icons (কমা দিয়ে)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("schema_icons")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft.characterAction,
                    onValueChange = { draft = draft.copy(characterAction = it, isPoseManual = it.isNotBlank()) },
                    label = { Text("character_action") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("schema_character_action")
                )
                OutlinedTextField(
                    value = draft.emotion,
                    onValueChange = { draft = draft.copy(emotion = it) },
                    label = { Text("emotion") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("schema_emotion")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft.motionStyle,
                    onValueChange = { draft = draft.copy(motionStyle = it) },
                    label = { Text("motion_style") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("schema_motion_style")
                )
                OutlinedTextField(
                    value = draft.transition,
                    onValueChange = { draft = draft.copy(transition = it) },
                    label = { Text("transition") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("schema_transition")
                )
            }

            // 10 Motion Style Templates quick picker
            Text(
                text = "Motion Style টেমপ্লেট (১০টি)",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            val activeStyleKey = MotionTemplateRenderer.normalizeStyleKey(draft.motionStyle)
            val activeNewStyleKey = com.example.graphics.styles.NewStyleKit.normalizeStyleKey(draft.motionStyle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeStyleKey.isEmpty() && activeNewStyleKey.isEmpty(),
                    onClick = { draft = draft.copy(motionStyle = "") },
                    label = { Text("Auto / সাধারণ", fontSize = 12.sp) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("motion_style_auto"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary.copy(alpha = 0.22f),
                        selectedLabelColor = GoldPrimary
                    )
                )
                MotionTemplateRenderer.ALL_MOTION_STYLES.forEach { (key, label) ->
                    val isSelected = activeStyleKey == key
                    FilterChip(
                        selected = isSelected,
                        onClick = { draft = draft.copy(motionStyle = key) },
                        label = { Text(label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("motion_style_$key"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }

            // 4 New Dedicated Styles quick picker (village_toon, redblack_cine, light_tutorial, darkgreen_pro)
            Text(
                text = "নতুন ৪টি স্টাইল (Village / Red-Black / Light / Dark Green)",
                style = MaterialTheme.typography.labelMedium,
                color = GoldPrimary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                com.example.graphics.styles.NewStyleKit.ALL_NEW_STYLES.forEach { (key, label) ->
                    val isSelected = activeNewStyleKey == key
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            val (styleSfx, secSfx) = com.example.graphics.styles.NewStyleKit.pickStyleSfx(
                                styleKey = key,
                                text = draft.text,
                                slideIndex = draft.index
                            )
                            draft = draft.copy(
                                motionStyle = key,
                                sfxCue = styleSfx,
                                secondarySfxKey = secSfx?.name ?: draft.secondarySfxKey
                            )
                        },
                        label = { Text(label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("new_style_$key"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.24f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }

            // 6 Aurora Premium 2027 Animated Video Backdrops
            Text(
                text = "Aurora Premium 2027 ব্যাকড্রপ (৬টি অ্যানিমেটেড লুপ)",
                style = MaterialTheme.typography.labelMedium,
                color = CyanPrimary
            )
            val activeAuroraKey = com.example.graphics.AuroraVideoBackdropRenderer.normalizeKey(draft.motionStyle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                com.example.graphics.AuroraVideoBackdropRenderer.BACKDROPS.forEach { bg ->
                    val isSelected = activeAuroraKey == bg.key
                    FilterChip(
                        selected = isSelected,
                        onClick = { draft = draft.copy(motionStyle = bg.key) },
                        label = { Text(bg.labelBn, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("aurora_bg_${bg.key}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = com.example.ui.theme.AuroraDesignTokens.IndigoStart.copy(alpha = 0.20f),
                            selectedLabelColor = com.example.ui.theme.AuroraDesignTokens.IndigoStart
                        )
                    )
                }
            }

            val shotContext = LocalContext.current
            val availableShotIds = remember(draft.id, com.example.data.AppScreenshotManager.currentVersion()) {
                com.example.data.AppScreenshotManager.listIds(shotContext)
            }
            if (availableShotIds.isNotEmpty()) {
                Text(
                    text = "এই স্লাইডে দেখানোর স্ক্রিনশট নির্বাচন করুন (অর্ডার অনুযায়ী চলবে):",
                    fontSize = 12.sp,
                    color = GoldPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableShotIds.forEachIndexed { idx, shotId ->
                            val isPicked = draft.promoImages.contains(shotId)
                            Surface(
                                onClick = {
                                    val next = if (isPicked) {
                                        draft.promoImages - shotId
                                    } else {
                                        draft.promoImages + shotId
                                    }
                                    draft = draft.copy(promoImages = next)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isPicked) GoldPrimary.copy(alpha = 0.25f) else StudioSurfaceElevated,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .border(1.dp, if (isPicked) GoldPrimary else StudioBorder, RoundedCornerShape(10.dp))
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isPicked) "✓ #${idx + 1}" else "#${idx + 1}",
                                        fontSize = 12.sp,
                                        color = if (isPicked) GoldPrimary else TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Structured Scene & Form Schema Controls
            SectionLabel("Scene & Timeline Schema")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft.sceneId,
                    onValueChange = { draft = draft.copy(sceneId = it) },
                    label = { Text("scene_id") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("schema_scene_id")
                )
                OutlinedTextField(
                    value = draft.settingDetails,
                    onValueChange = { det ->
                        draft = draft.copy(
                            settingDetails = det,
                            backdrop = SceneSchemaMapper.resolveBackdrop(draft.placeType.key, det)
                        )
                    },
                    label = { Text("setting_details") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("schema_setting_details")
                )
            }
            Text(text = "place_type", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PlaceType.entries.forEach { place ->
                    FilterChip(
                        selected = draft.placeType == place,
                        onClick = {
                            draft = draft.copy(
                                placeType = place,
                                locationKey = place.key,
                                backdrop = SceneSchemaMapper.resolveBackdrop(place.key, draft.settingDetails),
                                positioning = SceneSchemaMapper.defaultPositioningForPlace(place.key)
                            )
                        },
                        label = { Text(place.label, fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("schema_place_${place.key}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }
            Text(text = "positioning", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ScenePositioning.entries.forEach { pos ->
                    FilterChip(
                        selected = draft.positioning == pos,
                        onClick = {
                            draft = draft.copy(
                                positioning = pos,
                                pose = if (pos == ScenePositioning.STANDING_FRONT_OF_SHOP) CharacterPose.STANDING else CharacterPose.SITTING
                            )
                        },
                        label = { Text(pos.label, fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("schema_positioning_${pos.key}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }
            Text(text = "interaction_mode", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InteractionMode.entries.forEach { mode ->
                    FilterChip(
                        selected = draft.interactionMode == mode,
                        onClick = {
                            draft = draft.copy(
                                interactionMode = mode,
                                castMode = if (mode == InteractionMode.ONE_TO_MANY) CastMode.GROUP_3 else CastMode.DIALOGUE_2
                            )
                        },
                        label = { Text(mode.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("schema_interaction_${mode.key}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft.activeSpeaker,
                    onValueChange = { sp ->
                        draft = draft.copy(activeSpeaker = sp, speakerLabel = sp)
                    },
                    label = { Text("active_speaker") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("schema_active_speaker")
                )
                OutlinedTextField(
                    value = draft.targetListenersList.joinToString(", "),
                    onValueChange = { raw ->
                        val parsed = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        draft = draft.copy(
                            targetListenersList = parsed,
                            targetListener = parsed.firstOrNull() ?: "",
                            castMode = if (parsed.size >= 2) CastMode.GROUP_3 else if (parsed.size == 1) CastMode.DIALOGUE_2 else draft.castMode
                        )
                    },
                    label = { Text("target_listeners") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("schema_target_listeners")
                )
            }
            OutlinedTextField(
                value = draft.charactersList.joinToString(", "),
                onValueChange = { raw ->
                    val parsed = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    draft = draft.copy(charactersList = parsed)
                },
                label = { Text("characters (comma-separated)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("schema_characters")
            )

            Text(text = "Pose", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CharacterPose.entries.forEach { poseOption ->
                    FilterChip(
                        selected = draft.pose == poseOption,
                        onClick = {
                            draft = draft.copy(
                                pose = poseOption,
                                isPoseManual = true,
                                isWalking = poseOption == CharacterPose.WALKING
                            )
                        },
                        label = { Text(poseOption.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("schema_pose_${poseOption.key}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }

            // Optional custom transparent PNG character cutout import (per role + pose)
            val charCtx = LocalContext.current
            var customCharVersion by remember { mutableIntStateOf(CustomCharacterManager.currentVersion()) }
            val hasCustomPose = remember(draft.characterRoleId, draft.pose.key, customCharVersion) {
                CustomCharacterManager.hasCustomPose(charCtx, draft.characterRoleId, draft.pose.key)
            }
            val customPoseCount = remember(draft.characterRoleId, customCharVersion) {
                CustomCharacterManager.listPosesForRole(charCtx, draft.characterRoleId).size
            }
            val customCharPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    val imported = CustomCharacterManager.importPosePng(
                        context = charCtx,
                        roleId = draft.characterRoleId,
                        poseKey = draft.pose.key,
                        uri = uri
                    )
                    customCharVersion = CustomCharacterManager.currentVersion()
                    val msg = if (imported) {
                        "কাস্টম PNG চরিত্র যুক্ত হয়েছে (${draft.pose.label})"
                    } else {
                        "PNG ইমপোর্ট করা যায়নি। স্বচ্ছ PNG নির্বাচন করুন।"
                    }
                    Toast.makeText(charCtx, msg, Toast.LENGTH_SHORT).show()
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StudioSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (hasCustomPose) {
                            "কাস্টম PNG চরিত্র সক্রিয় (${draft.pose.label}) • মোট ভঙ্গি: $customPoseCount"
                        } else {
                            "ঐচ্ছিক: নিজের স্বচ্ছ PNG চরিত্র ইমপোর্ট করুন (${draft.characterRoleId} / ${draft.pose.label})"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (hasCustomPose) CyanPrimary else TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { customCharPicker.launch(arrayOf("image/png", "image/*")) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("custom_char_import_btn")
                        ) {
                            Text(
                                text = if (hasCustomPose) "PNG পরিবর্তন" else "PNG চরিত্র যোগ",
                                fontSize = 12.sp
                            )
                        }
                        if (hasCustomPose) {
                            OutlinedButton(
                                onClick = {
                                    CustomCharacterManager.deletePose(
                                        charCtx,
                                        draft.characterRoleId,
                                        draft.pose.key
                                    )
                                    customCharVersion = CustomCharacterManager.currentVersion()
                                    Toast.makeText(charCtx, "ডিফল্ট ভেক্টর চরিত্র ফিরিয়ে আনা হয়েছে", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("custom_char_delete_btn")
                            ) {
                                Text("রিসেট", fontSize = 12.sp, color = GoldPrimary)
                            }
                        }
                    }
                }
            }

            Text(text = "Camera Framing", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CameraFraming.entries.forEach { frame ->
                    FilterChip(
                        selected = draft.cameraFraming == frame,
                        onClick = { draft = draft.copy(cameraFraming = frame) },
                        label = { Text(frame.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("schema_framing_${frame.key}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }

            Text(text = "Official Brand Logo (brand_logo_key)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SceneSchemaMapper.AVAILABLE_BRAND_KEYS.forEach { (key, label) ->
                    FilterChip(
                        selected = draft.brandLogoKey.equals(key, ignoreCase = true),
                        onClick = { draft = draft.copy(brandLogoKey = key) },
                        label = { Text(label, fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("schema_brand_${key.ifBlank { "none" }}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }

            // Instant Bilingual Search Bar for Emojis & 3D Icons
            SectionLabel("Search Emojis & 600+ 3D Icons (BN / EN)")
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search: টাকা, nid, sim, সিম, মসজিদ, bike, alert...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyanPrimary) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanPrimary,
                    unfocusedBorderColor = StudioBorder,
                    focusedContainerColor = StudioSurfaceElevated,
                    unfocusedContainerColor = StudioSurfaceElevated
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("asset_search_input")
            )

            // Category Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AssetCategory.entries.forEach { cat ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label, fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }

            // Searchable 3D Glossy Squircle Icons Grid
            Text(
                text = "3D Icons (${filteredIcons.size} shown)",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxWidth().height(168.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredIcons, key = { it.key }) { entry ->
                    val selected = draft.icon3DKey == entry.key
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) CyanPrimary.copy(alpha = 0.18f) else StudioSurfaceElevated)
                            .border(if (selected) 2.dp else 1.dp, if (selected) CyanPrimary else StudioBorder, RoundedCornerShape(12.dp))
                            .clickable { draft = draft.copy(icon3D = entry.baseIcon, icon3DKey = entry.key) }
                            .padding(vertical = 6.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Canvas(modifier = Modifier.size(42.dp)) {
                            drawIntoCanvas { c ->
                                PremiumIcons3D.drawIconTile(
                                    canvas = c.nativeCanvas,
                                    type = entry.baseIcon,
                                    badgeTopHex = entry.badgeTopHex,
                                    badgeBottomHex = entry.badgeBottomHex,
                                    rimHex = entry.rimHex,
                                    cx = size.width / 2f,
                                    cy = size.height / 2f,
                                    radius = size.minDimension * 0.42f,
                                    timeSec = 1.0f,
                                    beatLevel = 0.4f
                                )
                            }
                        }
                        Text(
                            text = entry.baseIcon.label.removePrefix("3D "),
                            fontSize = 9.sp,
                            color = if (selected) CyanPrimary else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Searchable Unicode Emojis Grid
            Text(
                text = "Emojis (${filteredEmojis.size} matches)",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                modifier = Modifier.fillMaxWidth().height(144.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredEmojis, key = { it.emoji }) { entry ->
                    val selected = draft.emoji == entry.emoji
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) GoldPrimary.copy(alpha = 0.22f) else StudioSurfaceElevated)
                            .border(if (selected) 2.dp else 1.dp, if (selected) GoldPrimary else StudioBorder, RoundedCornerShape(10.dp))
                            .clickable { draft = draft.copy(emoji = entry.emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = entry.emoji, fontSize = 22.sp)
                    }
                }
            }

            // Infographic Slide Layout Picker
            SectionLabel("Infographic Layout")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SlideLayoutType.entries.forEach { layout ->
                    val selected = draft.layoutType == layout
                    FilterChip(
                        selected = selected,
                        onClick = { draft = draft.copy(layoutType = layout) },
                        label = { Text(layout.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }

            // Bangladeshi 2D Vector Character Scene Picker
            SectionLabel("Bangladeshi Character Scene")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CharacterScene.entries.forEach { scene ->
                    val selected = draft.characterScene == scene
                    Column(
                        modifier = Modifier
                            .width(86.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) CyanPrimary.copy(alpha = 0.16f) else StudioSurfaceElevated)
                            .border(if (selected) 1.5.dp else 1.dp, if (selected) CyanPrimary else StudioBorder, RoundedCornerShape(14.dp))
                            .clickable { draft = draft.copy(characterScene = scene) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Canvas(modifier = Modifier.size(50.dp)) {
                            drawIntoCanvas { c ->
                                if (scene == CharacterScene.NONE) {
                                    PremiumIcons3D.drawIcon(
                                        c.nativeCanvas, draft.icon3D,
                                        size.width / 2f, size.height / 2f,
                                        size.minDimension * 0.40f, 1.0f, 0.4f
                                    )
                                } else {
                                    BangladeshiCharacters.drawCharacter(
                                        c.nativeCanvas, scene,
                                        size.width / 2f, size.height * 0.56f,
                                        size.minDimension * 0.90f, 1.0f, 0.35f,
                                        roleId = draft.characterRoleId
                                    )
                                }
                            }
                        }
                        Text(
                            text = scene.shortLabel,
                            fontSize = 10.sp,
                            color = if (selected) CyanPrimary else TextSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }

            // Full-Body Character Role Picker (All 50+ Bangladeshi & Universal Roles with live avatars)
            SectionLabel("Full-Body Character Role (${FullBodyCharacterRig.ROLES.size} Roles)")
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(248.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FullBodyCharacterRig.ROLES, key = { it.id }) { role ->
                    val selected = draft.characterRoleId == role.id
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
                                draft = draft.copy(
                                    characterRoleId = role.id,
                                    characterScene = role.fallbackScene,
                                    activeSpeaker = role.id
                                )
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("customizer_role_${role.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Canvas(modifier = Modifier.size(50.dp)) {
                            drawIntoCanvas { c ->
                                BangladeshiCharacters.drawCharacter(
                                    canvas = c.nativeCanvas,
                                    scene = role.fallbackScene,
                                    cx = size.width / 2f,
                                    cy = size.height * 0.56f,
                                    size = size.minDimension * 0.90f,
                                    t = 0.8f,
                                    beat = 0.35f,
                                    roleId = role.id
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = role.displayLabel,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) CyanPrimary else TextSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }

            // 7 Ready-Made Scene & Group Templates (Quick One-Tap Presets)
            SectionLabel("রেডিমেড সিন ও গ্রুপ টেমপ্লেট (৭টি)")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                data class SceneTpl(
                    val tag: String,
                    val label: String,
                    val mode: CastMode,
                    val framing: CameraFraming,
                    val crowd: String = "",
                    val pos: ScenePositioning = draft.positioning
                )
                val templates = listOf(
                    SceneTpl("tpl_solo_closeup", "১ জন ক্লোজ-আপ", CastMode.SOLO, CameraFraming.CLOSE_UP),
                    SceneTpl("tpl_duo_talk", "২ জন কথা", CastMode.DIALOGUE_2, CameraFraming.MEDIUM, pos = ScenePositioning.FACE_TO_FACE_DESK),
                    SceneTpl("tpl_group_34", "৩-৪ জন আলোচনা", CastMode.GROUP_3, CameraFraming.MEDIUM, pos = ScenePositioning.GROUP_CIRCLE),
                    SceneTpl("tpl_rally", "জনসভা/পথসভা", CastMode.CROWD_RALLY, CameraFraming.WIDE, crowd = "rally"),
                    SceneTpl("tpl_procession", "মিছিল", CastMode.CROWD_RALLY, CameraFraming.WIDE, crowd = "procession"),
                    SceneTpl("tpl_meeting", "অফিসিয়াল মিটিং", CastMode.CROWD_RALLY, CameraFraming.WIDE, crowd = "meeting", pos = ScenePositioning.SEATED_MEETING),
                    SceneTpl("tpl_salish", "পারিবারিক/সালিশ", CastMode.CROWD_RALLY, CameraFraming.WIDE, crowd = "salish", pos = ScenePositioning.GROUP_CIRCLE)
                )
                templates.forEach { tpl ->
                    val isSelected = draft.castMode == tpl.mode &&
                        (tpl.crowd.isEmpty() || draft.crowdType == tpl.crowd) &&
                        (tpl.mode != CastMode.SOLO || draft.cameraFraming == tpl.framing)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            val fallback2 = draft.secondaryCharacterRoleId.ifBlank {
                                FullBodyCharacterRig.ROLES.firstOrNull { it.id != draft.characterRoleId }?.id ?: "mother"
                            }
                            val fallback3 = draft.tertiaryCharacterRoleId.ifBlank {
                                FullBodyCharacterRig.ROLES.firstOrNull { it.id != draft.characterRoleId && it.id != fallback2 }?.id ?: "voter"
                            }
                            draft = draft.copy(
                                castMode = tpl.mode,
                                isDialogue = tpl.mode != CastMode.SOLO,
                                cameraFraming = tpl.framing,
                                positioning = tpl.pos,
                                crowdType = tpl.crowd.ifBlank { draft.crowdType },
                                secondaryCharacterRoleId = if (tpl.mode == CastMode.DIALOGUE_2 || tpl.mode == CastMode.GROUP_3) fallback2 else draft.secondaryCharacterRoleId,
                                tertiaryCharacterRoleId = if (tpl.mode == CastMode.GROUP_3) fallback3 else draft.tertiaryCharacterRoleId
                            )
                        },
                        label = { Text(tpl.label, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag(tpl.tag),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.25f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }

            // Dynamic Cast Mode (1 Person, 2 People, 3 People, Crowd / Rally)
            SectionLabel("Cast Mode (Solo / 2 / 3 / Crowd)")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CastMode.entries.forEach { mode ->
                    val selected = draft.castMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = {
                            val fallback2 = draft.secondaryCharacterRoleId.ifBlank {
                                FullBodyCharacterRig.ROLES.firstOrNull { it.id != draft.characterRoleId }?.id ?: "mother"
                            }
                            val fallback3 = draft.tertiaryCharacterRoleId.ifBlank {
                                FullBodyCharacterRig.ROLES.firstOrNull { it.id != draft.characterRoleId && it.id != fallback2 }?.id ?: "voter"
                            }
                            draft = draft.copy(
                                castMode = mode,
                                isDialogue = mode != CastMode.SOLO,
                                secondaryCharacterRoleId = if (mode == CastMode.DIALOGUE_2 || mode == CastMode.GROUP_3) fallback2 else draft.secondaryCharacterRoleId,
                                tertiaryCharacterRoleId = if (mode == CastMode.GROUP_3) fallback3 else draft.tertiaryCharacterRoleId,
                                crowdType = if (mode == CastMode.CROWD_RALLY && draft.crowdType.isBlank()) "rally" else draft.crowdType
                            )
                        },
                        label = { Text(mode.label, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("cast_mode_${mode.name.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }
            if (draft.castMode == CastMode.DIALOGUE_2 || draft.castMode == CastMode.GROUP_3) {
                SectionLabel("2nd Character Role")
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FullBodyCharacterRig.ROLES.forEach { role ->
                        val selected = draft.secondaryCharacterRoleId == role.id
                        FilterChip(
                            selected = selected,
                            onClick = { draft = draft.copy(secondaryCharacterRoleId = role.id) },
                            label = { Text(role.displayLabel, fontSize = 11.sp, maxLines = 1) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary.copy(alpha = 0.22f),
                                selectedLabelColor = GoldPrimary
                            )
                        )
                    }
                }
            }
            if (draft.castMode == CastMode.GROUP_3) {
                SectionLabel("3rd Character Role (Semi-Circle Center)")
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FullBodyCharacterRig.ROLES.forEach { role ->
                        val selected = draft.tertiaryCharacterRoleId == role.id
                        FilterChip(
                            selected = selected,
                            onClick = { draft = draft.copy(tertiaryCharacterRoleId = role.id) },
                            label = { Text(role.displayLabel, fontSize = 11.sp, maxLines = 1) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                                selectedLabelColor = CyanPrimary
                            )
                        )
                    }
                }
            }
            if (draft.castMode == CastMode.CROWD_RALLY) {
                SectionLabel("Crowd / Public Scene Type")
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "rally" to "জনসভা / Rally",
                        "procession" to "মিছিল / Procession",
                        "meeting" to "অফিসিয়াল মিটিং",
                        "salish" to "পারিবারিক / সালিশ",
                        "polling" to "ভোটকেন্দ্র লাইন",
                        "bazaar" to "বাজারের ভিড়",
                        "school" to "স্কুল গ্রুপ",
                        "mosque" to "মসজিদ / ঈদগাহ"
                    ).forEach { (key, label) ->
                        val selected = (draft.crowdType.ifBlank { "rally" }) == key
                        FilterChip(
                            selected = selected,
                            onClick = { draft = draft.copy(crowdType = key) },
                            label = { Text(label, fontSize = 11.sp, maxLines = 1) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                                selectedLabelColor = CyanPrimary
                            )
                        )
                    }
                }
            }

            // Bangladeshi MFS / Bank / Payment Gateway Badge Picker
            SectionLabel("Payment & Bank Brand Badge")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = draft.paymentBrandKey.isBlank(),
                    onClick = { draft = draft.copy(paymentBrandKey = "") },
                    label = { Text("None", fontSize = 12.sp) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                BangladeshiPaymentBadges.BRANDS.forEach { brand ->
                    val selected = draft.paymentBrandKey == brand.key
                    FilterChip(
                        selected = selected,
                        onClick = { draft = draft.copy(paymentBrandKey = brand.key) },
                        label = { Text("${brand.displayName} (${brand.category})", fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(brand.primaryHex).copy(alpha = 0.28f),
                            selectedLabelColor = TextPrimary
                        )
                    )
                }
            }

            // 5-Category 100 Short Studio SFX Picker
            SectionLabel("${SfxCategory.entries.size}-Category Studio SFX (${SfxCueType.entries.size} Short 0.5s/1.0s Sounds)")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SfxCategory.entries.forEach { sCat ->
                    val selected = selectedSfxCategory == sCat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedSfxCategory = sCat },
                        label = { Text(sCat.shortLabel, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SfxCatalog.cuesIn(selectedSfxCategory).forEach { sfx ->
                    val selected = draft.sfxCue == sfx
                    FilterChip(
                        selected = selected,
                        onClick = { draft = draft.copy(sfxCue = sfx) },
                        label = { Text("${sfx.label} (${sfx.durationLabel})", fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }

            // 13-Category Universal Emoji Browser
            SectionLabel("13-Category Universal Emoji Picker")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                UniversalAssetCatalog.ALL_CATEGORIES.forEach { uCat ->
                    val selected = selectedUniversalCatId == uCat.id
                    FilterChip(
                        selected = selected,
                        onClick = { selectedUniversalCatId = uCat.id },
                        label = { Text(uCat.title, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }
            val activeUniversalCat = UniversalAssetCatalog.ALL_CATEGORIES.firstOrNull { it.id == selectedUniversalCatId }
                ?: UniversalAssetCatalog.ALL_CATEGORIES.first()
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                activeUniversalCat.emojis.forEach { em ->
                    val isPrimary = draft.emoji == em
                    val isExtra = em in draft.extraEmojis
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    isPrimary -> GoldPrimary.copy(alpha = 0.26f)
                                    isExtra -> CyanPrimary.copy(alpha = 0.20f)
                                    else -> StudioSurfaceElevated
                                }
                            )
                            .border(
                                if (isPrimary || isExtra) 2.dp else 1.dp,
                                when {
                                    isPrimary -> GoldPrimary
                                    isExtra -> CyanPrimary
                                    else -> StudioBorder
                                },
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                val updatedExtras = (listOf(draft.emoji) + draft.extraEmojis)
                                    .filter { it.isNotBlank() && it != em }
                                    .distinct()
                                    .take(5)
                                draft = draft.copy(emoji = em, extraEmojis = updatedExtras)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = em, fontSize = 22.sp)
                    }
                }
            }

            // 3-Mode Lighting (দিন / বিকেল / রাত / অটো)
            SectionLabel("লাইটিং মোড (দিন / বিকেল / রাত)")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                com.example.data.SceneLighting.entries.forEach { light ->
                    val selected = draft.lighting == light
                    FilterChip(
                        selected = selected,
                        onClick = { draft = draft.copy(lighting = light) },
                        label = { Text("${light.emoji} ${light.label}", fontSize = 12.sp, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("lighting_${light.key}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.24f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }

            // Scene Backdrop
            SectionLabel("Scene Backdrop")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SceneBackdrop.entries.forEach { bg ->
                    val selected = draft.backdrop == bg
                    FilterChip(
                        selected = selected,
                        onClick = { draft = draft.copy(backdrop = bg) },
                        label = { Text(bg.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Theme Swatches
            SectionLabel("Card & Headline Theme")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NewspaperTheme.entries.forEach { theme ->
                    val selected = draft.theme == theme
                    Column(
                        modifier = Modifier
                            .width(96.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(theme.cardBgHex))
                            .border(if (selected) 2.5.dp else 1.dp, if (selected) CyanPrimary else StudioBorder, RoundedCornerShape(12.dp))
                            .clickable { draft = draft.copy(theme = theme) }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(Modifier.fillMaxWidth().height(6.dp).background(Color(theme.accentPrimaryHex), RoundedCornerShape(3.dp)))
                        Spacer(Modifier.height(6.dp))
                        Text(theme.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(theme.inkColorHex), maxLines = 1)
                    }
                }
            }

            // Contextual Live Motion Physics
            SectionLabel("Live Motion Physics")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Animation3DStyle.entries.forEach { style ->
                    val selected = draft.animation3D == style
                    FilterChip(
                        selected = selected,
                        onClick = { draft = draft.copy(animation3D = style) },
                        label = { Text(style.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }

            // Floating Taka Coins & Confetti toggles
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("৳ Taka Coins", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.width(6.dp))
                    Switch(
                        checked = draft.showFloatingCoins,
                        onCheckedChange = { draft = draft.copy(showFloatingCoins = it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = InkDark, checkedTrackColor = GoldPrimary)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Confetti", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.width(6.dp))
                    Switch(
                        checked = draft.showConfetti,
                        onCheckedChange = { draft = draft.copy(showConfetti = it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = InkDark, checkedTrackColor = CyanPrimary)
                    )
                }
            }

            // Designer Card Box Style
            SectionLabel("Card Box Design")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CardBoxStyle.entries.forEach { box ->
                    FilterChip(
                        selected = draft.cardBoxStyle == box,
                        onClick = { draft = draft.copy(cardBoxStyle = box) },
                        label = { Text(box.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }

            // Human Motion Icon Badge
            SectionLabel("Human Motion Icon")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HumanMotionIcon.entries.forEach { hm ->
                    FilterChip(
                        selected = draft.humanMotionIcon == hm,
                        onClick = { draft = draft.copy(humanMotionIcon = hm) },
                        label = { Text(hm.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Animated 3D CTA Button Label
            SectionLabel("CTA Action Button")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("বিস্তারিত দেখুন", "সাবস্ক্রাইব করুন", "লাইক ও শেয়ার করুন", "এখনই জানুন").forEach { lbl ->
                    FilterChip(
                        selected = draft.ctaLabel == lbl,
                        onClick = { draft = draft.copy(ctaLabel = lbl) },
                        label = { Text(lbl, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }

            // Multi-Directional Card Entrance
            SectionLabel("Card Entrance Direction")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CardEntranceStyle.entries.forEach { ent ->
                    FilterChip(
                        selected = draft.entranceStyle == ent,
                        onClick = { draft = draft.copy(entranceStyle = ent) },
                        label = { Text(ent.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Energetic Twist Transitions
            SectionLabel("Twist Scene Transition")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TransitionStyle.entries.forEach { tr ->
                    FilterChip(
                        selected = draft.transitionStyle == tr,
                        onClick = {
                            draft = draft.copy(
                                transitionStyle = tr,
                                transition = if (
                                    tr == TransitionStyle.FADE ||
                                    tr == TransitionStyle.SLIDE ||
                                    tr == TransitionStyle.ZOOM ||
                                    tr == TransitionStyle.WIPE
                                ) tr.name.lowercase() else draft.transition
                            )
                        },
                        label = { Text(tr.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("transition_${tr.name.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }

            // 6 Expression & Speaking Presets (Quick One-Tap)
            SectionLabel("এক্সপ্রেশন ও কথা বলার প্রিসেট (৬টি)")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("preset_expr_normal", "স্বাভাবিক কথা", CharacterExpression.EXPLAINING),
                    Triple("preset_expr_angry", "রাগান্বিত ও চিৎকার", CharacterExpression.ANGRY_WARNING),
                    Triple("preset_expr_cry", "কান্না ও দুঃখ", CharacterExpression.SAD_CRYING),
                    Triple("preset_expr_happy", "হাসি ও আনন্দ", CharacterExpression.HAPPY),
                    Triple("preset_expr_confident", "আত্মবিশ্বাসী", CharacterExpression.CONFIDENT),
                    Triple("preset_expr_speech", "রাজনৈতিক ভাষণ", CharacterExpression.SPEECH_RALLY)
                ).forEach { (tag, label, expr) ->
                    val selected = draft.characterExpression == expr
                    FilterChip(
                        selected = selected,
                        onClick = { draft = draft.copy(characterExpression = expr) },
                        label = { Text(label, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag(tag),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.25f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }

            // Character Expression & Walking Toggle
            SectionLabel("Expression & Motion")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CharacterExpression.entries.forEach { ex ->
                    FilterChip(
                        selected = draft.characterExpression == ex,
                        onClick = { draft = draft.copy(characterExpression = ex) },
                        label = { Text(ex.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 6.dp)) {
                    Text("Walk", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.width(4.dp))
                    Switch(
                        checked = draft.isWalking,
                        onCheckedChange = { draft = draft.copy(isWalking = it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = InkDark, checkedTrackColor = CyanPrimary)
                    )
                }
            }

            // Moving Vehicle Prop
            SectionLabel("Moving Vehicle / Prop")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MovingPropType.entries.forEach { prop ->
                    FilterChip(
                        selected = draft.movingProp == prop,
                        onClick = { draft = draft.copy(movingProp = prop) },
                        label = { Text(prop.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Box Highlight Mark
            SectionLabel("Card Mark / Highlight")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("" to "None", "CHECK" to "✅ Check", "CROSS" to "❌ Cross", "GLOW" to "✨ Glow", "HIGHLIGHT" to "🖍 Highlight").forEach { (key, lbl) ->
                    FilterChip(
                        selected = draft.highlightBoxMark == key,
                        onClick = { draft = draft.copy(highlightBoxMark = key) },
                        label = { Text(lbl, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Target Progress Percentage Slider (for DATA_PROGRESS_STATS)
            if (draft.layoutType == SlideLayoutType.DATA_PROGRESS_STATS || draft.targetPercent > 0) {
                val pctDisplay = if (draft.targetPercent in 1..100) draft.targetPercent else 78
                SectionLabel("Progress Bar Target: $pctDisplay%")
                Slider(
                    value = pctDisplay.toFloat(),
                    onValueChange = { draft = draft.copy(targetPercent = it.toInt()) },
                    valueRange = 5f..100f,
                    colors = SliderDefaults.colors(thumbColor = CyanPrimary, activeTrackColor = CyanPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Text Reveal & Font Chips
            SectionLabel("Text Reveal & Newspaper Font")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextRevealStyle.entries.forEach { reveal ->
                    FilterChip(
                        selected = draft.textReveal == reveal,
                        onClick = { draft = draft.copy(textReveal = reveal) },
                        label = { Text(reveal.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SlideFontStyle.entries.forEach { font ->
                    FilterChip(
                        selected = draft.fontStyle == font,
                        onClick = { draft = draft.copy(fontStyle = font) },
                        label = { Text(font.label, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Action / Work, Camera Direction, Motion Text & Auto BGM Mood
            SectionLabel("কাজের ধরন, ডিরেকশন, মোশন টেক্সট ও মিউজিক")
            OutlinedTextField(
                value = draft.actionWork,
                onValueChange = { draft = draft.copy(actionWork = it) },
                label = { Text("কাজ / কাজের ধরন (Action / Work)") },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindSiliguriFamily),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanPrimary,
                    unfocusedBorderColor = StudioBorder,
                    focusedContainerColor = StudioSurfaceElevated,
                    unfocusedContainerColor = StudioSurfaceElevated
                ),
                modifier = Modifier.fillMaxWidth().testTag("customizer_action_work_field")
            )
            OutlinedTextField(
                value = draft.directionHint,
                onValueChange = { draft = draft.copy(directionHint = it) },
                label = { Text("ডিরেকশন / ক্যামেরা নির্দেশনা (Direction)") },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindSiliguriFamily),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = StudioBorder,
                    focusedContainerColor = StudioSurfaceElevated,
                    unfocusedContainerColor = StudioSurfaceElevated
                ),
                modifier = Modifier.fillMaxWidth().testTag("customizer_direction_hint_field")
            )
            OutlinedTextField(
                value = draft.motionText,
                onValueChange = { draft = draft.copy(motionText = it) },
                label = { Text("মোশন টেক্সট / হাইলাইট ব্যাজ (Motion Text)") },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindSiliguriFamily),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanPrimary,
                    unfocusedBorderColor = StudioBorder,
                    focusedContainerColor = StudioSurfaceElevated,
                    unfocusedContainerColor = StudioSurfaceElevated
                ),
                modifier = Modifier.fillMaxWidth().testTag("customizer_motion_text_field")
            )
            Text(
                text = "ব্যাকগ্রাউন্ড মিউজিক মুড (BGM)",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BgmMood.entries.forEach { mood ->
                    val selected = if (draft.bgmMoodKey.isBlank()) {
                        mood == BgmMood.NONE
                    } else {
                        draft.bgmMoodKey.equals(mood.key, ignoreCase = true)
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { draft = draft.copy(bgmMoodKey = if (mood == BgmMood.NONE) "none" else mood.key) },
                        label = { Text("${mood.emoji} ${mood.labelBn}", fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("customizer_bgm_${mood.key}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.24f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = { onSave(draft) },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_slide_customization_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = InkDark)
            ) {
                Text(stringResource(R.string.btn_save_slide), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = GoldPrimary,
        letterSpacing = 0.9.sp
    )
}
