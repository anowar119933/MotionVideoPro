package com.example.phpstudio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HindSiliguriFamily
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Shared compact 5-Theme picker bar matching motion_video.php themes:
 * gold_dark, red_black, yellow_dark, light_clean, emerald_saas.
 */
@Composable
fun PhpThemePickerBar(
    activeTheme: PhpStudioTheme,
    phpStudioMode: Boolean,
    onSelectTheme: (PhpStudioTheme) -> Unit,
    onTogglePhpMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    showModeToggle: Boolean = true
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showModeToggle) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = phpStudioMode,
                    onClick = { onTogglePhpMode(true) },
                    label = {
                        Text(
                            text = "24 FPS Studio Motion",
                            fontFamily = HindSiliguriFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("mode_php_studio_btn"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeTheme.primaryColor.copy(alpha = 0.24f),
                        selectedLabelColor = if (activeTheme.isDark) activeTheme.primaryColor else TextPrimary
                    )
                )
                FilterChip(
                    selected = !phpStudioMode,
                    onClick = { onTogglePhpMode(false) },
                    label = {
                        Text(
                            text = "Cartoon Stage",
                            fontFamily = HindSiliguriFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("mode_cartoon_stage_btn"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f),
                        selectedLabelColor = TextPrimary
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PhpStudioTheme.entries.forEach { theme ->
                val selected = phpStudioMode && theme == activeTheme
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) theme.primaryColor.copy(alpha = 0.20f) else StudioSurfaceElevated,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) theme.primaryColor else StudioBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTheme(theme) }
                        .semantics { contentDescription = "Select theme ${theme.label}" }
                        .testTag("php_theme_${theme.key}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(theme.primaryColor)
                                .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                        )
                        Text(
                            text = theme.label,
                            fontFamily = HindSiliguriFamily,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) TextPrimary else TextSecondary
                        )
                    }
                }
            }
        }
    }
}
