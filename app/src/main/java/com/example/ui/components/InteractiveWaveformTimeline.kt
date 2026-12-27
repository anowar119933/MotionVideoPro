package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MotionSlide
import com.example.data.formatTimeMs
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlin.math.abs

/**
 * Interactive audio waveform timeline with:
 * - Color-coded scene blocks (`content` = cyan, `app_promo` = gold)
 * - Draggable interior boundary handles to adjust `start_sec` / `end_sec`
 * - Tap-to-seek playhead
 * - Dashed silence-split proposal markers
 * - "পরের সিন" live cutting button, "SRT ইমপোর্ট", and "বিরতি খুঁজুন"
 */
@Composable
fun InteractiveWaveformTimeline(
    waveform: FloatArray,
    slides: List<MotionSlide>,
    currentPositionMs: Long,
    totalDurationMs: Long,
    silenceSplitProposals: List<Long>,
    onSeek: (Long) -> Unit,
    onDragBoundaryMs: (leftIndex: Int, newBoundaryMs: Long) -> Unit,
    onMarkNextScene: () -> Unit,
    onImportSrt: () -> Unit,
    onDetectSilence: () -> Unit,
    onApplySilenceSplits: () -> Unit,
    onDismissSilenceSplits: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeTotalMs = totalDurationMs.coerceAtLeast(1000L)
    var draggingHandleIdx by remember { mutableIntStateOf(-1) }
    val latestSlides by rememberUpdatedState(slides)
    val latestTotalMs by rememberUpdatedState(safeTotalMs)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(StudioSurfaceElevated)
            .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "অডিও টাইমলাইন • ${slides.size} সিন",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${formatTimeMs(currentPositionMs)} / ${formatTimeMs(safeTotalMs)}",
                color = CyanPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Interactive Waveform + Draggable Scene Handles
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0A1120))
                .testTag("interactive_waveform_timeline")
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val ratio = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        onSeek((ratio * latestTotalMs).toLong())
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            val w = size.width.toFloat().coerceAtLeast(1f)
                            val s = latestSlides
                            val hitRadiusPx = 28f
                            var bestIdx = -1
                            var bestDist = hitRadiusPx
                            for (i in 0 until s.lastIndex) {
                                val hx = (s[i].endMs.toFloat() / latestTotalMs.toFloat()) * w
                                val d = abs(startOffset.x - hx)
                                if (d < bestDist) {
                                    bestDist = d
                                    bestIdx = i
                                }
                            }
                            draggingHandleIdx = bestIdx
                            if (bestIdx < 0) {
                                val ratio = (startOffset.x / w).coerceIn(0f, 1f)
                                onSeek((ratio * latestTotalMs).toLong())
                            }
                        },
                        onDragEnd = { draggingHandleIdx = -1 },
                        onDragCancel = { draggingHandleIdx = -1 },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val w = size.width.toFloat().coerceAtLeast(1f)
                            val ratio = (change.position.x / w).coerceIn(0f, 1f)
                            val ms = (ratio * latestTotalMs).toLong()
                            if (draggingHandleIdx >= 0) {
                                onDragBoundaryMs(draggingHandleIdx, ms)
                            } else {
                                onSeek(ms)
                            }
                        }
                    )
                }
        ) {
            val w = size.width
            val h = size.height

            // 1. Scene background bands (content = subtle cyan, app_promo = subtle gold)
            slides.forEachIndexed { idx, slide ->
                val x1 = (slide.startMs.toFloat() / safeTotalMs.toFloat()).coerceIn(0f, 1f) * w
                val x2 = (slide.endMs.toFloat() / safeTotalMs.toFloat()).coerceIn(0f, 1f) * w
                val bandColor = if (slide.isAppPromo) {
                    GoldPrimary.copy(alpha = if (idx % 2 == 0) 0.22f else 0.14f)
                } else {
                    CyanPrimary.copy(alpha = if (idx % 2 == 0) 0.16f else 0.09f)
                }
                drawRect(
                    color = bandColor,
                    topLeft = Offset(x1, 0f),
                    size = Size((x2 - x1).coerceAtLeast(1f), h)
                )
            }

            // 2. Waveform bars
            val bars = if (waveform.isNotEmpty()) waveform else FloatArray(96) { 0.25f }
            val step = w / bars.size.coerceAtLeast(1)
            val barW = (step * 0.58f).coerceAtLeast(1.5f)
            val progRatio = (currentPositionMs.toFloat() / safeTotalMs.toFloat()).coerceIn(0f, 1f)
            bars.forEachIndexed { i, amp ->
                val x = i * step + (step - barW) * 0.5f
                val barH = (amp * h * 0.70f).coerceAtLeast(4f)
                val barRatio = i.toFloat() / bars.size.coerceAtLeast(1)
                drawRoundRect(
                    color = if (barRatio <= progRatio) CyanPrimary.copy(alpha = 0.92f) else Color(0xFF3A4E70),
                    topLeft = Offset(x, (h - barH) * 0.5f),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(2f, 2f)
                )
            }

            // 3. Proposed silence split dashed markers
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
            silenceSplitProposals.forEach { splitMs ->
                val sx = (splitMs.toFloat() / safeTotalMs.toFloat()).coerceIn(0f, 1f) * w
                drawLine(
                    color = EmeraldAccent,
                    start = Offset(sx, 0f),
                    end = Offset(sx, h),
                    strokeWidth = 2.5f,
                    pathEffect = dashEffect
                )
            }

            // 4. Draggable scene boundary handles
            for (i in 0 until slides.lastIndex) {
                val hx = (slides[i].endMs.toFloat() / safeTotalMs.toFloat()).coerceIn(0f, 1f) * w
                val isActive = draggingHandleIdx == i
                drawLine(
                    color = if (isActive) GoldPrimary else Color.White.copy(alpha = 0.85f),
                    start = Offset(hx, 0f),
                    end = Offset(hx, h),
                    strokeWidth = if (isActive) 4f else 2.2f
                )
                drawCircle(
                    color = if (isActive) GoldPrimary else Color.White,
                    radius = if (isActive) 7f else 5f,
                    center = Offset(hx, 9f)
                )
                drawCircle(
                    color = if (isActive) GoldPrimary else Color.White,
                    radius = if (isActive) 7f else 5f,
                    center = Offset(hx, h - 9f)
                )
            }

            // 5. Playhead needle
            val px = progRatio * w
            drawLine(
                color = GoldPrimary,
                start = Offset(px, 0f),
                end = Offset(px, h),
                strokeWidth = 3f
            )
            drawCircle(
                color = GoldPrimary,
                radius = 5.5f,
                center = Offset(px, h * 0.5f)
            )
        }

        // Control buttons row: পরের সিন | SRT | বিরতি খুঁজুন
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onMarkNextScene,
                enabled = slides.size >= 2,
                modifier = Modifier
                    .weight(1.25f)
                    .height(48.dp)
                    .testTag("next_scene_sync_button"),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "পরের সিন",
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "পরের সিন",
                    color = Color.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onImportSrt,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("import_srt_button"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Subtitles,
                    contentDescription = "SRT ইমপোর্ট",
                    tint = CyanPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "SRT",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = onDetectSilence,
                modifier = Modifier
                    .weight(1.1f)
                    .height(48.dp)
                    .testTag("detect_silence_button"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoFixHigh,
                    contentDescription = "বিরতি খুঁজুন",
                    tint = EmeraldAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "বিরতি",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Proposed silence split confirmation strip
        if (silenceSplitProposals.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = EmeraldAccent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${silenceSplitProposals.size} টি বিরতি পাওয়া গেছে",
                        color = EmeraldAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = onApplySilenceSplits,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("apply_silence_splits_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = "প্রয়োগ করুন", tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("প্রয়োগ", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onDismissSilenceSplits,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dismiss_silence_splits_button"),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "বাদ দিন", tint = TextMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        Text(
            text = "টিপস: সাদা দাগ টেনে সিনের সময় ঠিক করুন • হলুদ = app_promo • নীল = content",
            color = TextMuted,
            fontSize = 10.sp
        )
    }
}
