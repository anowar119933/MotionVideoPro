package com.example.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * User-selectable UI theme mode persisted locally in SharedPreferences.
 * CLASSIC preserves the exact existing vibrant white theme.
 * AURORA_DARK & AURORA_LIGHT introduce the Aurora Premium 2027 design system.
 */
enum class AppUiThemeMode(val prefValue: String, val labelBn: String) {
    CLASSIC("classic", "Royal Dark"),
    AURORA_DARK("aurora_dark", "Aurora Dark"),
    AURORA_LIGHT("aurora_light", "Aurora Light");

    companion object {
        fun fromPref(value: String?): AppUiThemeMode =
            entries.firstOrNull { it.prefValue == value } ?: CLASSIC
    }
}

/**
 * Single centralized design-tokens source for Aurora Premium 2027.
 */
object AuroraDesignTokens {
    // Dark variant
    val DarkBg = Color(0xFF0B0F19)
    val DarkCard = Color(0xFF151B2B)
    val DarkBorder = Color(0x1AFFFFFF) // white 10%
    val DarkText = Color(0xFFF8FAFC)
    val DarkMuted = Color(0xFFA7B0C0)

    // Light variant
    val LightBg = Color(0xFFF6F7FB)
    val LightCard = Color(0xFFFFFFFF)
    val LightBorder = Color(0x14111827)
    val LightText = Color(0xFF111827)
    val LightMuted = Color(0xFF4B5563)

    // Shared brand & semantic accents
    val IndigoStart = Color(0xFF4F46E5)
    val VioletEnd = Color(0xFF7C3AED)
    val GoldAccent = Color(0xFFF5C451)
    val GoldContent = Color(0xFF111827)
    val Success = Color(0xFF22C55E)
    val Warning = Color(0xFFF59E0B)
    val Error = Color(0xFFEF4444)

    // Spacing & Geometry (8.dp grid)
    val SpaceUnit = 8.dp
    val SpaceSm = 8.dp
    val SpaceMd = 16.dp
    val SpaceLg = 24.dp
    val CardCorner = 20.dp
    val ButtonHeight = 52.dp
    val ButtonCorner = 16.dp

    val PrimaryGradient = Brush.horizontalGradient(listOf(IndigoStart, VioletEnd))
}

/**
 * Primary Aurora gradient button: 52dp height, 16dp corner, subtle glow, 0.97 press scale + haptic.
 */
@Composable
fun AuroraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !isLoading) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "aurora_primary_scale"
    )

    Surface(
        onClick = {
            if (enabled && !isLoading) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        },
        enabled = enabled && !isLoading,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(AuroraDesignTokens.ButtonCorner),
        color = Color.Transparent,
        modifier = modifier
            .height(AuroraDesignTokens.ButtonHeight)
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = RoundedCornerShape(AuroraDesignTokens.ButtonCorner),
                ambientColor = AuroraDesignTokens.IndigoStart.copy(alpha = 0.45f),
                spotColor = AuroraDesignTokens.VioletEnd.copy(alpha = 0.50f)
            )
            .alpha(if (enabled) 1f else 0.48f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AuroraDesignTokens.PrimaryGradient)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = text,
                        fontFamily = AnekBanglaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Secondary translucent glass button with thin subtle border.
 */
@Composable
fun AuroraSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkSurface: Boolean = true,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val bg = if (darkSurface) Color(0x14FFFFFF) else Color(0x0D111827)
    val border = if (darkSurface) AuroraDesignTokens.DarkBorder else AuroraDesignTokens.LightBorder
    val fg = if (darkSurface) AuroraDesignTokens.DarkText else AuroraDesignTokens.LightText

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(AuroraDesignTokens.ButtonCorner),
        border = BorderStroke(1.dp, border),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = bg, contentColor = fg),
        contentPadding = PaddingValues(horizontal = 18.dp),
        modifier = modifier.height(AuroraDesignTokens.ButtonHeight)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = text, fontFamily = HindSiliguriFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

/**
 * Aurora danger red button for destructive actions.
 */
@Composable
fun AuroraDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(AuroraDesignTokens.ButtonCorner),
        colors = ButtonDefaults.buttonColors(
            containerColor = AuroraDesignTokens.Error,
            contentColor = Color.White
        ),
        modifier = modifier.height(AuroraDesignTokens.ButtonHeight)
    ) {
        Text(text = text, fontFamily = HindSiliguriFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

/**
 * Aurora Gold accent button with crisp dark text (#111827).
 */
@Composable
fun AuroraGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(AuroraDesignTokens.ButtonCorner),
        colors = ButtonDefaults.buttonColors(
            containerColor = AuroraDesignTokens.GoldAccent,
            contentColor = AuroraDesignTokens.GoldContent
        ),
        modifier = modifier.height(AuroraDesignTokens.ButtonHeight)
    ) {
        Text(text = text, fontFamily = AnekBanglaFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}
