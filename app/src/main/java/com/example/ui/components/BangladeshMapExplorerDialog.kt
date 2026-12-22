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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.data.BangladeshGeoData
import com.example.data.BdDistrictEntry
import com.example.data.BdDivisionEntry
import com.example.data.BdLocationLevel
import com.example.data.ResolvedBdLocation
import com.example.data.toBengaliDigits
import com.example.graphics.BangladeshDivisionLogos
import com.example.graphics.BangladeshLiveMapRenderer
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Interactive Bangladesh Live Map & Administrative Directory Dialog:
 * - Shows ALL 8 Divisions with custom vector Logos
 * - ALL 64 Districts with division emblems & badges
 * - ALL Upazilas/Thanas & Metropolitan Thanas
 * - Tapping ANY item animates the live map line-drawing ("আঁক টেনে টেনে") immediately
 * - One-tap "স্ক্রিপ্টে যোগ করুন" button inserts a formatted script line synced for live map playback!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BangladeshMapExplorerDialog(
    onDismiss: () -> Unit,
    onInsertLocationIntoScript: (String) -> Unit
) {
    val context = LocalContext.current
    val bengaliTypeface = remember(context) {
        runCatching { ResourcesCompat.getFont(context, R.font.hind_siliguri) }.getOrNull()
            ?: Typeface.SANS_SERIF
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedDivisionId by remember { mutableStateOf<String?>(null) }
    var expandedDistrictId by remember { mutableStateOf<String?>("dhaka") }
    var replayTick by remember { mutableIntStateOf(0) }
    var previewLocation by remember {
        val dhakaDiv = BangladeshGeoData.getDivision("dhaka") ?: BangladeshGeoData.allDivisions.first()
        val dhakaDist = BangladeshGeoData.getDistrict("dhaka") ?: dhakaDiv.districts.first()
        val (tx, ty) = BangladeshGeoData.resolveThanaCoords(dhakaDist, "সাভার", false)
        mutableStateOf(
            ResolvedBdLocation(
                level = BdLocationLevel.THANA,
                division = dhakaDiv,
                district = dhakaDist,
                thanaNameBn = "সাভার",
                matchedToken = "সাভার",
                targetX = tx,
                targetY = ty
            )
        )
    }

    val filteredDivisions = remember(searchQuery, selectedDivisionId) {
        BangladeshGeoData.searchCatalog(searchQuery, selectedDivisionId)
    }

    val infinite = rememberInfiniteTransition(label = "bd_map_explorer_live")
    val animTime by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing), RepeatMode.Restart),
        label = "t"
    )
    // Loop drawing progress smoothly every 3.4s so user keeps seeing the live "আঁক টেনে টেনে" line draw!
    val drawCycleProgress = remember(animTime, replayTick) {
        val p = ((animTime + replayTick * 0.13f) % 3.4f) / 3.4f
        (p * 1.25f).coerceIn(0f, 1f)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.93f)
                .border(1.5.dp, CyanPrimary.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = StudioBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header with totals & close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "বাংলাদেশ লাইভ ম্যাপ ও লোগো",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${toBengaliDigits(BangladeshGeoData.allDivisions.size)} বিভাগ • ${toBengaliDigits(BangladeshGeoData.totalDistrictCount)} জেলা • ${toBengaliDigits(BangladeshGeoData.totalThanaCount)} থানা/উপজেলা",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("bd_map_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = TextSecondary
                        )
                    }
                }

                // Live Animated Bangladesh Map Preview Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(215.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { replayTick++ }
                        .testTag("bd_map_live_preview")
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawIntoCanvas { c ->
                            BangladeshLiveMapRenderer.drawLiveMapPanel(
                                canvas = c.nativeCanvas,
                                area = RectF(0f, 0f, size.width, size.height),
                                slide = null,
                                typeface = bengaliTypeface,
                                progress = drawCycleProgress,
                                t = animTime,
                                forcedLocations = listOf(previewLocation),
                                showAllDivisionLabels = true,
                                compactHeader = false
                            )
                        }
                    }
                }

                // Selected Location Summary + One-Tap "স্ক্রিপ্টে যোগ করুন"
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StudioSurface,
                    border = BorderStroke(1.dp, Color(previewLocation.division.accentHex).copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DivisionLogoCanvas(
                            division = previewLocation.division,
                            sizeDp = 38,
                            t = animTime
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = previewLocation.displayTitleBn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = previewLocation.breadcrumbBn,
                                fontSize = 11.sp,
                                color = GoldPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = {
                                onInsertLocationIntoScript(previewLocation.scriptTagText)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanPrimary,
                                contentColor = InkDark
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("bd_map_insert_script_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddCircleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("স্ক্রিপ্টে দিন", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                // Search Bar (supports Bengali & English)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("বিভাগ, জেলা বা থানার নাম লিখুন…", fontSize = 13.sp, color = TextMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "খুঁজুন", tint = CyanPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "পরিষ্কার করুন", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = StudioBorder,
                        focusedContainerColor = StudioSurface,
                        unfocusedContainerColor = StudioSurface,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bd_map_search_input")
                )

                // Division Filter Chips with Custom Vector Logos
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedDivisionId == null,
                        onClick = { selectedDivisionId = null },
                        label = { Text("সব (${toBengaliDigits(BangladeshGeoData.allDivisions.size)})", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary,
                            selectedLabelColor = InkDark,
                            containerColor = StudioSurface,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    BangladeshGeoData.allDivisions.forEach { div ->
                        val selected = selectedDivisionId == div.id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedDivisionId = if (selected) null else div.id
                                previewLocation = ResolvedBdLocation(
                                    level = BdLocationLevel.DIVISION,
                                    division = div,
                                    targetX = div.centerX,
                                    targetY = div.centerY
                                )
                                expandedDistrictId = div.districts.firstOrNull()?.id
                                replayTick++
                            },
                            leadingIcon = {
                                DivisionLogoCanvas(division = div, sizeDp = 22, t = animTime)
                            },
                            label = { Text(div.nameBn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(div.colorHex),
                                selectedLabelColor = Color.White,
                                containerColor = StudioSurface,
                                labelColor = TextPrimary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                // Expandable List of Divisions -> 64 Districts -> All Upazilas & Metro Thanas
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    filteredDivisions.forEach { division ->
                        item(key = "div_header_${division.id}") {
                            DivisionHeaderRow(
                                division = division,
                                t = animTime,
                                onSelectDivision = {
                                    previewLocation = ResolvedBdLocation(
                                        level = BdLocationLevel.DIVISION,
                                        division = division,
                                        targetX = division.centerX,
                                        targetY = division.centerY
                                    )
                                    replayTick++
                                }
                            )
                        }
                        items(
                            items = division.districts,
                            key = { "dist_${division.id}_${it.id}" }
                        ) { district ->
                            val isExpanded = expandedDistrictId == district.id || searchQuery.isNotBlank()
                            DistrictCardItem(
                                division = division,
                                district = district,
                                expanded = isExpanded,
                                onToggleExpand = {
                                    expandedDistrictId = if (expandedDistrictId == district.id) null else district.id
                                    previewLocation = ResolvedBdLocation(
                                        level = BdLocationLevel.DISTRICT,
                                        division = division,
                                        district = district,
                                        targetX = district.x,
                                        targetY = district.y
                                    )
                                    replayTick++
                                },
                                onSelectThana = { thanaName, isMetro ->
                                    val (tx, ty) = BangladeshGeoData.resolveThanaCoords(district, thanaName, isMetro)
                                    previewLocation = ResolvedBdLocation(
                                        level = if (isMetro) BdLocationLevel.METRO_THANA else BdLocationLevel.THANA,
                                        division = division,
                                        district = district,
                                        thanaNameBn = thanaName,
                                        matchedToken = thanaName,
                                        targetX = tx,
                                        targetY = ty
                                    )
                                    replayTick++
                                }
                            )
                        }
                    }
                    if (filteredDivisions.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "কোনো বিভাগ, জেলা বা থানা পাওয়া যায়নি।",
                                    color = TextMuted,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DivisionLogoCanvas(
    division: BdDivisionEntry,
    sizeDp: Int,
    t: Float
) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        drawIntoCanvas { c ->
            BangladeshDivisionLogos.drawDivisionLogo(
                canvas = c.nativeCanvas,
                division = division,
                cx = size.width * 0.5f,
                cy = size.height * 0.5f,
                radius = size.minDimension * 0.46f,
                t = t,
                showPulseRing = false
            )
        }
    }
}

@Composable
private fun DivisionHeaderRow(
    division: BdDivisionEntry,
    t: Float,
    onSelectDivision: () -> Unit
) {
    Surface(
        onClick = onSelectDivision,
        shape = RoundedCornerShape(14.dp),
        color = Color(division.colorHex).copy(alpha = 0.24f),
        border = BorderStroke(1.dp, Color(division.accentHex).copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DivisionLogoCanvas(division = division, sizeDp = 34, t = t)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${division.numberBn}. ${division.nameBn} বিভাগ (${toBengaliDigits(division.districts.size)}টি জেলা)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Text(
                    text = "${division.nameEn} • ${division.taglineBn}",
                    fontSize = 11.sp,
                    color = Color(division.accentHex)
                )
            }
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "${division.nameBn} ম্যাপে দেখুন",
                tint = Color(division.accentHex),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DistrictCardItem(
    division: BdDivisionEntry,
    district: BdDistrictEntry,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onSelectThana: (String, Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(1.dp, if (expanded) Color(division.accentHex).copy(alpha = 0.7f) else StudioBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Canvas(modifier = Modifier.size(26.dp)) {
                    drawIntoCanvas { c ->
                        BangladeshDivisionLogos.drawDistrictShield(
                            canvas = c.nativeCanvas,
                            cx = size.width * 0.5f,
                            cy = size.height * 0.5f,
                            size = size.minDimension * 0.90f,
                            colorHex = division.colorHex,
                            accentHex = division.accentHex,
                            isMetro = district.isMetroCity
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${district.nameBn} (${district.nameEn})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = TextPrimary
                    )
                    val totalLocal = district.thanas.size + district.metroThanas.size
                    val metroNote = if (district.metroThanas.isNotEmpty()) {
                        " • ${toBengaliDigits(district.metroThanas.size)} মহানগর থানা"
                    } else ""
                    Text(
                        text = "${toBengaliDigits(totalLocal)} টি থানা/উপজেলা$metroNote",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                    tint = TextSecondary
                )
            }

            if (expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (district.thanas.isNotEmpty()) {
                        Text(
                            text = "উপজেলা ও থানা (${toBengaliDigits(district.thanas.size)})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldAccent
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            district.thanas.forEach { thana ->
                                ThanaPillChip(
                                    label = thana,
                                    accentColor = EmeraldAccent,
                                    onClick = { onSelectThana(thana, false) }
                                )
                            }
                        }
                    }
                    if (district.metroThanas.isNotEmpty()) {
                        Text(
                            text = "মহানগর থানা (${toBengaliDigits(district.metroThanas.size)})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            district.metroThanas.forEach { mThana ->
                                ThanaPillChip(
                                    label = mThana,
                                    accentColor = GoldPrimary,
                                    onClick = { onSelectThana(mThana, true) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThanaPillChip(
    label: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 36.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(accentColor, RoundedCornerShape(3.dp))
            )
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}
