package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.TextPrimary
import kotlin.math.PI
import kotlin.math.sin

/**
 * Custom glowing 3D-style inline vector logo matching "MotionVideo Pro":
 * glossy gradient rounded play-icon with animated 3D audio equalizer bars inside,
 * paired with bold white/cyan typography and a crisp "প্রিমিয়াম ভার্সন" badge.
 */
@Composable
fun MotionVideoProLogo(
    modifier: Modifier = Modifier,
    iconSize: Dp = 36.dp,
    showText: Boolean = true,
    compact: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "logo_eq")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eq_phase"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(11.dp),
                    ambientColor = CyanPrimary,
                    spotColor = CyanPrimary
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val cr = CornerRadius(w * 0.28f, h * 0.28f)

                // Outer deep rim
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(CyanBright, ElectricBlue, Color(0xFF0E7490))
                    ),
                    cornerRadius = cr
                )

                // Inner glossy dark glass face
                val pad = w * 0.08f
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0D213A), Color(0xFF050B16)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    ),
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2f, h - pad * 2f),
                    cornerRadius = CornerRadius(w * 0.22f, h * 0.22f)
                )

                // Top specular glass highlight
                val gloss = Path().apply {
                    moveTo(pad, pad)
                    lineTo(w - pad, pad)
                    lineTo(w * 0.55f, h * 0.44f)
                    lineTo(pad, h * 0.48f)
                    close()
                }
                drawPath(path = gloss, color = Color.White.copy(alpha = 0.14f))

                // Play triangle outline glow
                val tri = Path().apply {
                    moveTo(w * 0.28f, h * 0.22f)
                    lineTo(w * 0.80f, h * 0.50f)
                    lineTo(w * 0.28f, h * 0.78f)
                    close()
                }
                drawPath(
                    path = tri,
                    brush = Brush.linearGradient(listOf(CyanPrimary.copy(alpha = 0.35f), ElectricBlue.copy(alpha = 0.2f)))
                )
                drawPath(
                    path = tri,
                    color = CyanBright,
                    style = Stroke(width = w * 0.055f)
                )

                // 3 animated 3D gold/cyan audio equalizer bars inside play icon
                val barW = w * 0.085f
                val baseH = listOf(0.42f, 0.30f, 0.18f)
                val barX = listOf(w * 0.34f, w * 0.46f, w * 0.58f)
                baseH.forEachIndexed { idx, ratio ->
                    val pulse = 0.85f + 0.22f * sin(phase + idx * 1.4f)
                    val bh = (h * ratio * pulse).coerceIn(h * 0.10f, h * 0.50f)
                    val topY = h * 0.5f - bh / 2f
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(GoldBright, GoldPrimary, CyanPrimary)
                        ),
                        topLeft = Offset(barX[idx], topY),
                        size = Size(barW, bh),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }
        }

        if (showText) {
            Spacer(modifier = Modifier.width(if (compact) 6.dp else 10.dp))
            if (compact) {
                Column(verticalArrangement = Arrangement.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Motion",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                lineHeight = 15.sp,
                                letterSpacing = (-0.3).sp
                            ),
                            color = TextPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "Video",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                lineHeight = 15.sp,
                                letterSpacing = (-0.3).sp
                            ),
                            color = CyanPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(modifier = Modifier.height(1.dp))
                    PremiumVersionBadge(compact = true)
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Motion",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "Video",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = CyanPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    PremiumVersionBadge(compact = false)
                }
            }
        }
    }
}

@Composable
private fun PremiumVersionBadge(compact: Boolean) {
    val shape = RoundedCornerShape(if (compact) 4.dp else 6.dp)
    Box(
        modifier = Modifier
            .background(
                brush = Brush.linearGradient(
                    listOf(
                        GoldPrimary.copy(alpha = 0.28f),
                        GoldDeep.copy(alpha = 0.24f)
                    )
                ),
                shape = shape
            )
            .border(0.8.dp, GoldPrimary.copy(alpha = 0.85f), shape)
            .padding(
                horizontal = if (compact) 5.dp else 7.dp,
                vertical = if (compact) 1.dp else 2.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "প্রিমিয়াম ভার্সন",
            color = GoldBright,
            fontSize = if (compact) 8.5.sp else 10.sp,
            lineHeight = if (compact) 10.sp else 12.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false
        )
    }
}
