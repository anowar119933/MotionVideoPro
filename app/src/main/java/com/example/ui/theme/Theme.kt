package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MotionStudioColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ColorMix.BlueContainer,
    onPrimaryContainer = BtnRoyalBlueDeep,
    secondary = GoldPrimary,
    onSecondary = Color.White,
    secondaryContainer = ColorMix.GoldContainer,
    onSecondaryContainer = GoldDeep,
    tertiary = BtnViolet,
    onTertiary = Color.White,
    background = StudioBg,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = StudioSurfaceElevated,
    surfaceContainer = StudioSurfaceVariant,
    surfaceContainerHigh = Color(0xFFE6ECF5),
    surfaceContainerHighest = StudioBorder,
    outline = Color(0xFFCBD5E1),
    outlineVariant = ColorMix.SoftBorder,
    error = CrimsonAccent,
    onError = Color.White
)

private object ColorMix {
    val BlueContainer = Color(0xFFDBEAFE)
    val GoldContainer = Color(0xFFFEF3C7)
    val SoftBorder = Color(0xFFE2E8F0)
}

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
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
