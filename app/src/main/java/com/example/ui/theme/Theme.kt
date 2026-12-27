package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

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

private val AuroraDarkColorScheme = darkColorScheme(
    primary = AuroraDesignTokens.IndigoStart,
    onPrimary = Color.White,
    secondary = AuroraDesignTokens.GoldAccent,
    onSecondary = AuroraDesignTokens.GoldContent,
    tertiary = AuroraDesignTokens.VioletEnd,
    onTertiary = Color.White,
    background = AuroraDesignTokens.DarkBg,
    onBackground = AuroraDesignTokens.DarkText,
    surface = AuroraDesignTokens.DarkCard,
    onSurface = AuroraDesignTokens.DarkText,
    surfaceVariant = Color(0xFF1D253A),
    onSurfaceVariant = AuroraDesignTokens.DarkMuted,
    outline = AuroraDesignTokens.DarkBorder,
    outlineVariant = AuroraDesignTokens.DarkBorder,
    error = AuroraDesignTokens.Error,
    onError = Color.White
)

private val AuroraLightColorScheme = lightColorScheme(
    primary = AuroraDesignTokens.IndigoStart,
    onPrimary = Color.White,
    secondary = AuroraDesignTokens.GoldAccent,
    onSecondary = AuroraDesignTokens.GoldContent,
    tertiary = AuroraDesignTokens.VioletEnd,
    onTertiary = Color.White,
    background = AuroraDesignTokens.LightBg,
    onBackground = AuroraDesignTokens.LightText,
    surface = AuroraDesignTokens.LightCard,
    onSurface = AuroraDesignTokens.LightText,
    surfaceVariant = Color(0xFFEDF0F7),
    onSurfaceVariant = AuroraDesignTokens.LightMuted,
    outline = AuroraDesignTokens.LightBorder,
    outlineVariant = AuroraDesignTokens.LightBorder,
    error = AuroraDesignTokens.Error,
    onError = Color.White
)

private val AuroraTypography = AppTypography.copy(
    displaySmall = TextStyle(
        fontFamily = AnekBanglaFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = AnekBanglaFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = AnekBanglaFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = AnekBanglaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )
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
    themeMode: AppUiThemeMode = AppUiThemeMode.CLASSIC,
    content: @Composable () -> Unit
) {
    val isDark = themeMode == AppUiThemeMode.AURORA_DARK
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    val colorScheme = when (themeMode) {
        AppUiThemeMode.CLASSIC -> MotionStudioColorScheme
        AppUiThemeMode.AURORA_DARK -> AuroraDarkColorScheme
        AppUiThemeMode.AURORA_LIGHT -> AuroraLightColorScheme
    }
    val typography = when (themeMode) {
        AppUiThemeMode.CLASSIC -> AppTypography
        AppUiThemeMode.AURORA_DARK, AppUiThemeMode.AURORA_LIGHT -> AuroraTypography
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = AppShapes,
        content = content
    )
}
