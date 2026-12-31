package com.example.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CartoonPhotoProcessor
import com.example.data.CartoonProcessOptions
import com.example.data.CartoonStyle
import com.example.data.CustomCharacterManager
import com.example.data.FamilyCartoonPresets
import com.example.graphics.FullBodyCharacterRig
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Offline Custom Photo-to-Cartoon Character Creator & Family Cartoon Preset Manager.
 * - Tab 0: Pick any gallery photo -> auto remove background -> apply 2D Cartoon / Comic filter -> save to any role.
 * - Tab 1: 7 ready-to-use transparent family cartoon presets created from the user's attached photos.
 */
@Composable
fun CustomCartoonCreatorDialog(
    initialRoleId: String = "father",
    onApplied: (message: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Upload Photo, 1 = Family 7 Presets
    var selectedRoleId by remember(initialRoleId) {
        mutableStateOf(
            if (FullBodyCharacterRig.ROLES.any { it.id == initialRoleId }) initialRoleId else "father"
        )
    }

    var rawBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedStyle by remember { mutableStateOf(CartoonStyle.CARTOON_2D) }
    var removeBg by remember { mutableStateOf(true) }
    var bgTolerance by remember { mutableFloatStateOf(34f) }
    var isProcessing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var customRoles by remember { mutableStateOf(CustomCharacterManager.listAllCustomRoleIds(context)) }

    val roles = remember {
        val priority = listOf(
            "grandfather", "father", "elder_son", "young_son_struggling",
            "boy", "baby_child", "businessman", "mother", "caring_bouma", "girl",
            "narrator", "shopkeeper", "entrepreneur_startup"
        )
        val byId = FullBodyCharacterRig.ROLES.associateBy { it.id }
        val head = priority.mapNotNull { byId[it] }
        val rest = FullBodyCharacterRig.ROLES.filterNot { it.id in priority }
        head + rest
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isProcessing = true
                val decoded = withContext(Dispatchers.IO) {
                    CartoonPhotoProcessor.decodeScaled(context, uri, maxDimPx = 768)
                }
                if (decoded != null) {
                    rawBitmap = decoded
                } else {
                    onApplied("ছবি লোড করা যায়নি, অন্য ছবি চেষ্টা করুন।")
                }
                isProcessing = false
            }
        }
    }

    // Re-process preview whenever photo or filter settings change
    LaunchedEffect(rawBitmap, selectedStyle, removeBg, bgTolerance.toInt()) {
        val src = rawBitmap ?: return@LaunchedEffect
        isProcessing = true
        val processed = withContext(Dispatchers.Default) {
            CartoonPhotoProcessor.process(
                src,
                CartoonProcessOptions(
                    style = selectedStyle,
                    removeBackground = removeBg,
                    bgTolerance = bgTolerance.toInt()
                )
            )
        }
        previewBitmap = processed
        isProcessing = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .border(1.dp, StudioBorder, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = StudioSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(GoldPrimary.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoFixHigh,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "ছবি থেকে কার্টুন ক্যারেক্টার",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "ভিডিও ও প্রিভিউ দুটোতেই সাথে সাথে দেখাবে",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_cartoon_creator_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = TextSecondary
                        )
                    }
                }

                // Tabs: Own Photo vs Family 7 Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        leadingIcon = {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("নিজের ছবি আপলোড", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cartoon_tab_upload"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = CyanPrimary,
                            selectedLeadingIconColor = CyanPrimary
                        )
                    )
                    FilterChip(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        leadingIcon = {
                            Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("পরিবার (৭টি)", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cartoon_tab_family"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = GoldPrimary,
                            selectedLeadingIconColor = GoldPrimary
                        )
                    )
                }

                // Shared Role Target Selector
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "কোন চরিত্রে বসবে:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                        if (selectedRoleId in customRoles) {
                            Text(
                                text = "কাস্টম চালু আছে ✓",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldAccent
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        roles.forEach { role ->
                            val isSel = selectedRoleId == role.id
                            val hasCustom = role.id in customRoles
                            val shortName = role.displayLabel.substringBefore(" (")
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedRoleId = role.id },
                                label = {
                                    Text(
                                        text = if (hasCustom) "✓ $shortName" else shortName,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldAccent.copy(alpha = 0.22f),
                                    selectedLabelColor = EmeraldAccent
                                )
                            )
                        }
                    }
                }

                if (activeTab == 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Preview box with checkerboard transparency pattern
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            CheckerboardBackground(modifier = Modifier.fillMaxSize())
                            val bmp = previewBitmap ?: rawBitmap
                            if (bmp != null && !bmp.isRecycled) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "কার্টুন প্রিভিউ",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp)
                                )
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = CyanPrimary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Text(
                                        text = "গ্যালারি থেকে ছবি সিলেক্ট করতে ট্যাপ করুন",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1F2937),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "সাদা বা এক রঙের ব্যাকগ্রাউন্ডের ফুল-বডি ছবি হলে সেরা কাটআউট হবে",
                                        fontSize = 11.sp,
                                        color = Color(0xFF4B5563),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            if (isProcessing) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.45f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = GoldPrimary)
                                }
                            }
                        }

                        // Cartoon style chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CartoonStyle.entries.forEach { st ->
                                val selected = selectedStyle == st
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedStyle = st },
                                    label = {
                                        Text(
                                            text = st.labelBn,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("cartoon_style_${st.key}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldPrimary.copy(alpha = 0.24f),
                                        selectedLabelColor = GoldPrimary
                                    )
                                )
                            }
                        }

                        // Background removal toggle + tolerance slider
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StudioSurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "ব্যাকগ্রাউন্ড অটো-রিমুভ",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Switch(
                                        checked = removeBg,
                                        onCheckedChange = { removeBg = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = InkDark,
                                            checkedTrackColor = EmeraldAccent
                                        )
                                    )
                                }
                                if (removeBg) {
                                    Text(
                                        text = "কাটআউট সেনসিটিভিটি: ${bgTolerance.toInt()}",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                    Slider(
                                        value = bgTolerance,
                                        onValueChange = { bgTolerance = it },
                                        valueRange = 14f..72f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = EmeraldAccent,
                                            activeTrackColor = EmeraldAccent
                                        )
                                    )
                                }
                            }
                        }

                        Text(
                            text = "নোট: এটি সম্পূর্ণ অফলাইন কার্টুন ইফেক্ট ও ব্যাকগ্রাউন্ড কাটআউট (কোনো ইন্টারনেট বা API লাগে না)।",
                            fontSize = 11.sp,
                            color = TextMuted
                        )

                        // Action buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pick_cartoon_photo_button")
                            ) {
                                Text("ছবি বদলান", fontSize = 12.sp, color = TextPrimary, maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    val bmp = previewBitmap ?: rawBitmap ?: return@Button
                                    isSaving = true
                                    scope.launch {
                                        val ok = withContext(Dispatchers.IO) {
                                            CustomCharacterManager.savePoseBitmap(
                                                context,
                                                selectedRoleId,
                                                CustomCharacterManager.POSE_DEFAULT,
                                                bmp
                                            )
                                        }
                                        isSaving = false
                                        if (ok) {
                                            customRoles = CustomCharacterManager.listAllCustomRoleIds(context)
                                            val label = FullBodyCharacterRig.findById(selectedRoleId)
                                                .displayLabel.substringBefore(" (")
                                            onApplied("$label চরিত্রে আপনার কাস্টম কার্টুন সেভ হয়েছে ✓")
                                            onDismiss()
                                        } else {
                                            onApplied("সেভ করতে সমস্যা হয়েছে, আবার চেষ্টা করুন।")
                                        }
                                    }
                                },
                                enabled = (previewBitmap != null || rawBitmap != null) && !isProcessing && !isSaving,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldAccent,
                                    contentColor = InkDark
                                ),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(48.dp)
                                    .testTag("save_cartoon_character_button")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isSaving) "সেভ হচ্ছে..." else "সেভ ও ব্যবহার করুন",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                } else {
                    // Tab 1: 7 Ready-to-use transparent Family Cartoon Presets
                    Text(
                        text = "যেকোনো পরিবারের কার্টুনে ট্যাপ করুন — সাথে সাথে উপরের নির্বাচিত চরিত্রে বসে যাবে:",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(FamilyCartoonPresets.ALL, key = { it.id }) { preset ->
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(StudioSurfaceElevated)
                                    .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                                    .clickable {
                                        scope.launch {
                                            val ok = withContext(Dispatchers.IO) {
                                                CustomCharacterManager.saveDrawablePreset(
                                                    context,
                                                    selectedRoleId,
                                                    CustomCharacterManager.POSE_DEFAULT,
                                                    preset.drawableRes
                                                )
                                            }
                                            if (ok) {
                                                customRoles = CustomCharacterManager.listAllCustomRoleIds(context)
                                                val roleName = FullBodyCharacterRig.findById(selectedRoleId)
                                                    .displayLabel.substringBefore(" (")
                                                onApplied("${preset.labelBn} → $roleName চরিত্রে বসানো হয়েছে ✓")
                                                onDismiss()
                                            }
                                        }
                                    }
                                    .padding(6.dp)
                                    .testTag("family_preset_${preset.id}"),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                ) {
                                    CheckerboardBackground(modifier = Modifier.fillMaxSize())
                                    Image(
                                        painter = painterResource(preset.drawableRes),
                                        contentDescription = preset.labelBn,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(4.dp)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = preset.labelBn,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // One-tap button to apply ALL 7 family cartoons to their matching default roles!
                    Button(
                        onClick = {
                            scope.launch {
                                withContext(Dispatchers.IO) {
                                    FamilyCartoonPresets.ALL.forEach { preset ->
                                        CustomCharacterManager.saveDrawablePreset(
                                            context,
                                            preset.suggestedRoleId,
                                            CustomCharacterManager.POSE_DEFAULT,
                                            preset.drawableRes
                                        )
                                    }
                                }
                                customRoles = CustomCharacterManager.listAllCustomRoleIds(context)
                                onApplied("সব ৭টি পরিবারের কার্টুন চরিত্র ভিডিওতে চালু হয়েছে ✓")
                                onDismiss()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = InkDark
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("apply_all_family_presets_button")
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "৭টি কার্টুন একসাথে সব চরিত্রে বসান",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Reset custom cutout button for selected role
                if (selectedRoleId in customRoles) {
                    OutlinedButton(
                        onClick = {
                            CustomCharacterManager.clearRole(context, selectedRoleId)
                            customRoles = CustomCharacterManager.listAllCustomRoleIds(context)
                            val roleName = FullBodyCharacterRig.findById(selectedRoleId)
                                .displayLabel.substringBefore(" (")
                            onApplied("$roleName আবার ডিফল্ট ভেক্টর কার্টুনে ফিরে গেছে")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reset_custom_character_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "এই চরিত্রের কাস্টম ছবি সরান (ডিফল্টে ফিরুন)",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckerboardBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cell = 14.dp.toPx()
        val cols = (size.width / cell).toInt() + 1
        val rows = (size.height / cell).toInt() + 1
        val light = Color(0xFFF3F4F6)
        val dark = Color(0xFFE5E7EB)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                drawRect(
                    color = if ((r + c) % 2 == 0) light else dark,
                    topLeft = Offset(c * cell, r * cell),
                    size = Size(cell, cell)
                )
            }
        }
    }
}
