package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MotionStudioColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = InkDark,
    primaryContainer = ColorMix.CyanContainer,
    onPrimaryContainer = CyanBright,
    secondary = GoldPrimary,
    onSecondary = InkDark,
    secondaryContainer = ColorMix.GoldContainer,
    onSecondaryContainer = GoldBright,
    tertiary = CrimsonAccent,
    onTertiary = TextPrimary,
    background = StudioBg,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = StudioBg,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceElevated,
    surfaceContainerHigh = StudioSurfaceVariant,
    surfaceContainerHighest = StudioBorder,
    outline = StudioBorder,
    outlineVariant = ColorMix.SoftBorder,
    error = CrimsonAccent,
    onError = TextPrimary
)

private object ColorMix {
    val CyanContainer = androidx.compose.ui.graphics.Color(0xFF0C2D3D)
    val GoldContainer = androidx.compose.ui.graphics.Color(0xFF362609)
    val SoftBorder = androidx.compose.ui.graphics.Color(0xFF1B2740)
}

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun MotionVideoProTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MotionStudioColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
