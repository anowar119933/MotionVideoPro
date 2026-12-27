package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.MotionSlide
import com.example.data.formatTimeMs
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

private fun formatSecInput(ms: Long): String =
    String.format(Locale.US, "%.1f", (ms / 1000.0).coerceAtLeast(0.0))

@Composable
fun SlideTimingDialog(
    slide: MotionSlide,
    prevSlideEndMs: Long?,
    onApply: (startMs: Long, endMs: Long, rippleNeighbors: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var startText by remember(slide.id) { mutableStateOf(formatSecInput(slide.startMs)) }
    var endText by remember(slide.id) { mutableStateOf(formatSecInput(slide.endMs)) }
    var rippleNeighbors by remember { mutableStateOf(true) }

    val parsedStartMs = startText.trim().replace(',', '.').toDoubleOrNull()
        ?.takeIf { it >= 0.0 }?.let { Math.round(it * 1000.0) }
    val parsedEndMs = endText.trim().replace(',', '.').toDoubleOrNull()
        ?.takeIf { it >= 0.0 }?.let { Math.round(it * 1000.0) }

    val validationError = when {
        parsedStartMs == null -> "শুরুর সময় সেকেন্ডে লিখুন (যেমন: 0.0)"
        parsedEndMs == null -> "শেষের সময় সেকেন্ডে লিখুন (যেমন: 4.5)"
        parsedEndMs < parsedStartMs + 500L -> "শেষের সময় শুরু থেকে অন্তত ০.৫ সেকেন্ড বেশি হতে হবে"
        else -> null
    }

    fun nudgeStart(deltaMs: Long) {
        val base = parsedStartMs ?: slide.startMs
        val next = (base + deltaMs).coerceAtLeast(0L)
        startText = formatSecInput(next)
        if ((parsedEndMs ?: slide.endMs) < next + 500L) {
            endText = formatSecInput(next + 500L)
        }
    }

    fun nudgeEnd(deltaMs: Long) {
        val minEnd = (parsedStartMs ?: slide.startMs) + 500L
        val base = parsedEndMs ?: slide.endMs
        val next = (base + deltaMs).coerceAtLeast(minEnd)
        endText = formatSecInput(next)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = StudioSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, StudioBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "স্লাইড #${slide.index + 1} এর সময় ঠিক করুন",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GoldPrimary
                )
                if (parsedStartMs != null && parsedEndMs != null && validationError == null) {
                    Text(
                        text = "${formatTimeMs(parsedStartMs)} → ${formatTimeMs(parsedEndMs)}  (দৈর্ঘ্য: ${formatSecInput(parsedEndMs - parsedStartMs)} সে.)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CyanPrimary
                    )
                }

                // Start time row
                OutlinedTextField(
                    value = startText,
                    onValueChange = { startText = it },
                    label = { Text("শুরু (সেকেন্ড)", fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("timing_start_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(-500L to "-0.5s", -100L to "-0.1s", 100L to "+0.1s", 500L to "+0.5s").forEach { (d, lbl) ->
                        OutlinedButton(
                            onClick = { nudgeStart(d) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 42.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            Text(lbl, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = CyanPrimary, maxLines = 1)
                        }
                    }
                }
                if (prevSlideEndMs != null) {
                    TextButton(
                        onClick = {
                            startText = formatSecInput(prevSlideEndMs)
                            if ((parsedEndMs ?: slide.endMs) < prevSlideEndMs + 500L) {
                                endText = formatSecInput(prevSlideEndMs + slide.durationMs.coerceAtLeast(1000L))
                            }
                        }
                    ) {
                        Text(
                            text = "আগের স্লাইডের শেষ (${formatSecInput(prevSlideEndMs)}s) থেকে শুরু করুন",
                            fontSize = 12.sp,
                            color = EmeraldAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // End time row
                OutlinedTextField(
                    value = endText,
                    onValueChange = { endText = it },
                    label = { Text("শেষ (সেকেন্ড)", fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("timing_end_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(-500L to "-0.5s", -100L to "-0.1s", 100L to "+0.1s", 500L to "+0.5s").forEach { (d, lbl) ->
                        OutlinedButton(
                            onClick = { nudgeEnd(d) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 42.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            Text(lbl, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = GoldPrimary, maxLines = 1)
                        }
                    }
                }

                // Ripple toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurfaceElevated, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "পাশের স্লাইডও অটো মিলাও (Ripple)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "গ্যাপ বা ওভারল্যাপ ছাড়া পরের স্লাইড সরে যাবে",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = rippleNeighbors,
                        onCheckedChange = { rippleNeighbors = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = InkDark,
                            checkedTrackColor = CyanPrimary
                        )
                    )
                }

                if (validationError != null) {
                    Text(
                        text = validationError,
                        fontSize = 12.sp,
                        color = CrimsonAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("বাতিল", color = TextSecondary, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        enabled = validationError == null && parsedStartMs != null && parsedEndMs != null,
                        onClick = {
                            if (parsedStartMs != null && parsedEndMs != null) {
                                onApply(parsedStartMs, parsedEndMs, rippleNeighbors)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanPrimary,
                            contentColor = InkDark
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("timing_apply_button")
                    ) {
                        Text("সময় সেভ", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
