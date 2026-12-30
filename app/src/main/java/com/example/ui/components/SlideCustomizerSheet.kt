package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MotionSlide
import com.example.phpstudio.BlueprintCustomSpec
import com.example.phpstudio.BlueprintLogoSpec
import com.example.phpstudio.PhpStudioSfx
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HindSiliguriFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Clean, minimal Slide Editor Sheet keeping strictly the essential fields matching the
 * single-line Title + alternating Subtitle card + opposite zoomed Logo/UI video design.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlideCustomizerSheet(
    slide: MotionSlide,
    onDismiss: () -> Unit,
    onSave: (MotionSlide) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initialSpec = remember(slide.id) {
        BlueprintCustomSpec.fromJsonString(slide.phpCustomSpecJson) ?: BlueprintCustomSpec()
    }

    var title by remember(slide.id) { mutableStateOf(slide.headline.ifBlank { slide.text }) }
    var subtitle by remember(slide.id) { mutableStateOf(slide.phpSubtitle) }
    var iconEmoji by remember(slide.id) { mutableStateOf(slide.emoji) }
    var visualName by remember(slide.id) {
        mutableStateOf(
            initialSpec.visualLabel.ifBlank { initialSpec.logo?.name.orEmpty() }
        )
    }
    var cardSide by remember(slide.id) { mutableStateOf(initialSpec.side) }
    var uiMockup by remember(slide.id) { mutableStateOf(initialSpec.uiMockup) }
    var sfxKey by remember(slide.id) { mutableStateOf(slide.phpSfxKey) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyanPrimary,
        unfocusedBorderColor = StudioBorder,
        focusedContainerColor = StudioSurfaceElevated,
        unfocusedContainerColor = StudioSurfaceElevated
    )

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Slide #${slide.index + 1} Edit",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            // 1. Single-line Top Title + Matching Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("উপরের টাইটেল (এক লাইন)") },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = HindSiliguriFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("customizer_text_field")
                )
                OutlinedTextField(
                    value = iconEmoji,
                    onValueChange = { iconEmoji = it.take(4) },
                    label = { Text("আইকন") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .padding(top = 0.dp)
                        .testTag("customizer_icon_field")
                        .fillMaxWidth(0.24f)
                )
            }

            // 2. Subtitle Card Box Text
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("সাবটাইটেল (পাশের কার্ড বক্সে অটো বড় হবে)") },
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = HindSiliguriFamily),
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customizer_php_subtitle")
            )

            // 3. Logo / Brand / AI / MFS / Product Name (displayed under zoomed visual)
            OutlinedTextField(
                value = visualName,
                onValueChange = { visualName = it },
                label = { Text("লোগো / ব্র্যান্ড / পণ্যের নাম") },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindSiliguriFamily),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customizer_visual_name_field")
            )

            // 4. Subtitle Card Side (Auto Alternate / Left / Right)
            SectionLabel("সাবটাইটেল কার্ডের পাশ")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("" to "Auto (বদল)", "left" to "বাম পাশে", "right" to "ডান পাশে").forEach { (key, label) ->
                    val selected = cardSide == key
                    Surface(
                        onClick = { cardSide = key },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) CyanPrimary.copy(alpha = 0.22f) else StudioSurfaceElevated,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) CyanPrimary else StudioBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .testTag("customizer_side_${key.ifBlank { "auto" }}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) CyanPrimary else TextSecondary
                            )
                        }
                    }
                }
            }

            // 5. Visual Showcase Mode
            SectionLabel("উল্টা পাশে কী দেখাবে")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("" to "Auto / Logo", "website" to "Website UI", "app" to "App UI", "payment" to "Payment UI").forEach { (key, label) ->
                    val selected = uiMockup == key
                    FilterChip(
                        selected = selected,
                        onClick = { uiMockup = key },
                        label = { Text(label, fontSize = 12.sp) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("customizer_mockup_${key.ifBlank { "auto" }}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary.copy(alpha = 0.24f),
                            selectedLabelColor = GoldPrimary
                        )
                    )
                }
            }

            // 6. Sound Effect (13 Offline Synthesized Effects)
            SectionLabel("SFX সাউন্ড ইফেক্ট")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PhpStudioSfx.entries.forEach { sfx ->
                    val selected = sfxKey.equals(sfx.key, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { sfxKey = sfx.key },
                        label = { Text(sfx.label, fontSize = 11.sp) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("php_sfx_${sfx.key}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    val trimmedTitle = title.trim().ifBlank { slide.headline.ifBlank { slide.text } }
                    val trimmedSub = subtitle.trim()
                    val trimmedName = visualName.trim()
                    val updatedLogo = if (trimmedName.isNotBlank()) {
                        (initialSpec.logo ?: BlueprintLogoSpec()).copy(name = trimmedName)
                    } else {
                        initialSpec.logo
                    }
                    val updatedSpec = initialSpec.copy(
                        side = cardSide,
                        uiMockup = uiMockup,
                        visualLabel = trimmedName,
                        logo = updatedLogo
                    )
                    onSave(
                        slide.copy(
                            headline = trimmedTitle,
                            text = if (trimmedSub.isNotBlank()) trimmedSub else trimmedTitle,
                            phpSubtitle = trimmedSub,
                            emoji = iconEmoji.trim(),
                            phpSfxKey = sfxKey,
                            phpCustomSpecJson = updatedSpec.toJsonString()
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_slide_customization_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = InkDark)
            ) {
                Text(
                    text = stringResource(R.string.btn_save_slide),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = GoldPrimary,
        fontWeight = FontWeight.Bold
    )
}
