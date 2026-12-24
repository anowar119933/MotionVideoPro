package com.example.ui.components

import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.ActiveAgriOrSupplyScene
import com.example.data.AgriActionPreset
import com.example.data.AgriScenePreset
import com.example.data.AgriSector
import com.example.data.AgriSupplyDetector
import com.example.data.MotionSlide
import com.example.data.ScriptGenderGuard
import com.example.data.SupplyChainScenePreset
import com.example.graphics.AgriFishLivestockRenderer
import com.example.graphics.SupplyChainRenderer
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Interactive Dark Studio Builder for Sections 14 & 15:
 * Tab 0 — কৃষি, বাগান, ছাদ কৃষি ও মাছ ধরা (Crops, Orchards, Rooftop & Fisheries)
 * Tab 1 — পশুপালন, খামার ও উদ্যোক্তা যাত্রা (Livestock, Poultry, Bee & Entrepreneur Journey)
 * Tab 2 — উৎপাদন, প্যাকিং, কুরিয়ার, লঞ্চ ও রেস্তোরাঁ সাপ্লাই (Supply Chain 6 Scenes)
 */
@Composable
fun AgriAndSupplyStudioDialog(
    activeSlide: MotionSlide?,
    onApplySlideUpdate: (MotionSlide) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val bengaliTypeface = remember(context) {
        runCatching { ResourcesCompat.getFont(context, R.font.hind_siliguri) }.getOrNull()
            ?: Typeface.DEFAULT_BOLD
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedAgri by remember {
        mutableStateOf(AgriScenePreset.fromKey(activeSlide?.agriSceneKey.orEmpty()) ?: AgriScenePreset.GOLDEN_PADDY_HARVEST)
    }
    var selectedAction by remember {
        mutableStateOf(AgriActionPreset.fromKey(activeSlide?.agriActionKey.orEmpty()) ?: AgriActionPreset.HARVEST_PADDY)
    }
    var selectedSupply by remember {
        mutableStateOf(SupplyChainScenePreset.fromKey(activeSlide?.supplyChainSceneKey.orEmpty()))
    }
    var modeIsSupply by remember {
        mutableStateOf(SupplyChainScenePreset.fromKey(activeSlide?.supplyChainSceneKey.orEmpty()) != null)
    }

    val transition = rememberInfiniteTransition(label = "agri_supply_preview")
    val animTime by transition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(animation = tween(60_000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "agri_t"
    )
    val previewProgress = (animTime % 4.0f) / 4.0f
    val genderHint = remember(activeSlide?.text, activeSlide?.speakerLabel, activeSlide?.settingDetails) {
        ScriptGenderGuard.detectGender("${activeSlide?.speakerLabel.orEmpty()} ${activeSlide?.settingDetails.orEmpty()} ${activeSlide?.text.orEmpty()}")
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StudioSurface,
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .heightIn(max = 780.dp)
                .border(1.5.dp, StudioBorder, RoundedCornerShape(24.dp))
                .testTag("agri_supply_studio_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("কৃষি, খামার, উদ্যোক্তা ও সাপ্লাই চেইন স্টুডিও", color = TextPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                        Text("ফসল, মাছ, খামার, মাশরুম প্যাকিং, লঞ্চ-কুরিয়ার ও রেস্তোরাঁ", color = TextSecondary, fontSize = 11.sp)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("agri_supply_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3 Tabs (>= 48dp touch height)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurfaceElevated, RoundedCornerShape(14.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        Triple(0, "কৃষি/মাছ", Icons.Default.Agriculture) to "tab_agri_fish",
                        Triple(1, "খামার/যাত্রা", Icons.Default.Storefront) to "tab_farm_ent",
                        Triple(2, "সাপ্লাই চেইন", Icons.Default.LocalShipping) to "tab_supply_chain"
                    ).forEach { (item, tag) ->
                        val (idx, label, icon) = item
                        val isSelected = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (isSelected) Color(0xFF10B981) else Color.Transparent)
                                .clickable {
                                    selectedTab = idx
                                    modeIsSupply = idx == 2
                                }
                                .padding(horizontal = 4.dp)
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(icon, contentDescription = label, tint = if (isSelected) InkDark else TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (isSelected) InkDark else TextSecondary, maxLines = 1)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live animated preview canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0F172A))
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(190.dp)) {
                        val zone = RectF(0f, 0f, size.width, size.height)
                        drawIntoCanvas { c ->
                            val nc = c.nativeCanvas
                            if (modeIsSupply) {
                                val preset = selectedSupply ?: SupplyChainScenePreset.MUSHROOM_PRODUCTION_PACKING
                                SupplyChainRenderer.drawSupplyChainScene(
                                    nc, zone, preset, bengaliTypeface, previewProgress, animTime, 0.35f,
                                    activeSlide?.characterRoleId.orEmpty(), genderHint
                                )
                            } else {
                                AgriFishLivestockRenderer.drawAgriScene(
                                    nc, zone, selectedAgri, selectedAction, bengaliTypeface, previewProgress, animTime, 0.35f,
                                    activeSlide?.characterRoleId.orEmpty(), genderHint
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 310.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // One-Tap Script Auto-Match button
                    Button(
                        onClick = {
                            if (activeSlide != null) {
                                when (val detected = AgriSupplyDetector.resolveActiveScene(activeSlide.copy(agriSceneKey = "", supplyChainSceneKey = ""))) {
                                    is ActiveAgriOrSupplyScene.SupplyChain -> {
                                        selectedSupply = detected.preset
                                        modeIsSupply = true
                                        selectedTab = 2
                                    }
                                    is ActiveAgriOrSupplyScene.Agri -> {
                                        selectedAgri = detected.preset
                                        selectedAction = detected.action
                                        modeIsSupply = false
                                        selectedTab = if (detected.preset.sector == AgriSector.LIVESTOCK_POULTRY || detected.preset.sector == AgriSector.ENTREPRENEUR) 1 else 0
                                    }
                                    null -> Unit
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("agri_auto_match_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = InkDark)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "স্ক্রিপ্ট অটো-ম্যাচ", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("স্ক্রিপ্ট থেকে সিন অটো-ম্যাচ করুন", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }

                    when (selectedTab) {
                        0 -> {
                            Text("ফসল, পাট, আখ, মসলা, পানের বরজ, চা ও ফল বাগান", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            val crops = AgriScenePreset.entries.filter { it.sector == AgriSector.CROPS_ORCHARD }
                            AgriPresetRows(crops, selectedAgri, !modeIsSupply) {
                                selectedAgri = it
                                selectedAction = AgriActionPreset.fromKey(it.defaultActionKey) ?: selectedAction
                                modeIsSupply = false
                            }

                            Text("নদী-নালা, নৌকা, হাওর, খেয়া ও মাছ ধরা", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            val fish = AgriScenePreset.entries.filter { it.sector == AgriSector.FISHERIES_RIVER }
                            AgriPresetRows(fish, selectedAgri, !modeIsSupply) {
                                selectedAgri = it
                                selectedAction = AgriActionPreset.fromKey(it.defaultActionKey) ?: selectedAction
                                modeIsSupply = false
                            }

                            Text("কৃষি ও নদী অ্যাকশন (লাঙল, টিলার, সেচ, কুলা, বৈঠা, পলো, ছিপ)", color = CyanPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AgriActionPreset.entries.forEach { act ->
                                    AgriChip(act.labelBn, selectedAction == act && !modeIsSupply, CyanPrimary, Modifier, "agri_action_${act.key}") {
                                        selectedAction = act; modeIsSupply = false
                                    }
                                }
                            }
                        }
                        1 -> {
                            Text("খামারবাড়ি উঠান, গরু, ছাগল, পোল্ট্রি, হাঁস, মৌমাছি ও সার", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            val livestock = AgriScenePreset.entries.filter { it.sector == AgriSector.LIVESTOCK_POULTRY }
                            AgriPresetRows(livestock, selectedAgri, !modeIsSupply) {
                                selectedAgri = it
                                selectedAction = AgriActionPreset.fromKey(it.defaultActionKey) ?: selectedAction
                                modeIsSupply = false
                            }

                            Text("উদ্যোক্তা জীবন পরিবর্তনের ধাপ (Before → Success)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            val ent = AgriScenePreset.entries.filter { it.sector == AgriSector.ENTREPRENEUR }
                            AgriPresetRows(ent, selectedAgri, !modeIsSupply) {
                                selectedAgri = it
                                selectedAction = AgriActionPreset.fromKey(it.defaultActionKey) ?: selectedAction
                                modeIsSupply = false
                            }
                        }
                        2 -> {
                            Text("সাপ্লাই চেইন, আড়ত ও বাজার সিন (৭টি সম্পূর্ণ দৃশ্য)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            SupplyChainScenePreset.entries.forEach { sc ->
                                val isSel = modeIsSupply && selectedSupply == sc
                                Surface(
                                    onClick = { selectedSupply = sc; modeIsSupply = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSel) Color(sc.primaryHex).copy(alpha = 0.25f) else StudioSurfaceElevated,
                                    border = BorderStroke(1.dp, if (isSel) Color(sc.accentHex) else StudioBorder),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("supply_scene_${sc.key}")
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                        Text(sc.labelBn, color = if (isSel) Color(sc.accentHex) else TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text(sc.subtitleBn, color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (activeSlide != null) {
                                onApplySlideUpdate(
                                    activeSlide.copy(
                                        agriSceneKey = "",
                                        agriActionKey = "",
                                        supplyChainSceneKey = ""
                                    )
                                )
                            }
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("agri_supply_reset_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StudioBorder)
                    ) { Text("অটো / বন্ধ", color = TextSecondary, fontWeight = FontWeight.Bold) }

                    Button(
                        onClick = {
                            if (activeSlide != null) {
                                onApplySlideUpdate(
                                    if (modeIsSupply) {
                                        activeSlide.copy(
                                            supplyChainSceneKey = (selectedSupply ?: SupplyChainScenePreset.MUSHROOM_PRODUCTION_PACKING).key,
                                            agriSceneKey = "",
                                            agriActionKey = ""
                                        )
                                    } else {
                                        activeSlide.copy(
                                            agriSceneKey = selectedAgri.key,
                                            agriActionKey = selectedAction.key,
                                            supplyChainSceneKey = ""
                                        )
                                    }
                                )
                            }
                            onDismiss()
                        },
                        enabled = activeSlide != null,
                        modifier = Modifier.weight(1.4f).height(48.dp).testTag("agri_supply_apply_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = InkDark)
                    ) { Text("এই স্লাইডে যোগ করুন", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun AgriPresetRows(
    items: List<AgriScenePreset>,
    selected: AgriScenePreset,
    activeMode: Boolean,
    onSelect: (AgriScenePreset) -> Unit
) {
    items.chunked(2).forEach { pair ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { preset ->
                AgriChip(
                    label = preset.labelBn,
                    selected = activeMode && selected == preset,
                    accent = Color(preset.accentHex),
                    modifier = Modifier.weight(1f),
                    testTag = "agri_scene_${preset.key}"
                ) { onSelect(preset) }
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun AgriChip(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else StudioSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) accent else StudioBorder),
        modifier = modifier.heightIn(min = 48.dp).testTag(testTag)
    ) {
        Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) accent else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
