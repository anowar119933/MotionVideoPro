package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.formatTimeMs
import com.example.ui.StudioUiState
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HindSiliguriFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ScriptEditorScreen(
    uiState: StudioUiState,
    onScriptChange: (String) -> Unit,
    onPickAudio: () -> Unit,
    onClearAudio: () -> Unit,
    onTogglePlay: () -> Unit,
    onAutoSyncAudio: () -> Unit = {},
    onPromptCopied: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    onLoadDemoScript: () -> Unit,
    onLoadCashflowPreset: () -> Unit = {},
    onGenerateSlides: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showTagGuide by remember { mutableStateOf(false) }
    val geminiPrompt = stringResource(R.string.gemini_prompt_text)
    val clipboardEmptyMsg = stringResource(R.string.msg_clipboard_empty)
    val clipboardErrorMsg = stringResource(R.string.msg_clipboard_error)
    val scriptPastedTpl = stringResource(R.string.msg_script_pasted)
    val scriptAppendedTpl = stringResource(R.string.msg_script_appended)

    val (lineCount, charCount) = remember(uiState.scriptText) {
        if (uiState.scriptText.isEmpty()) {
            0 to 0
        } else {
            var nonEmptyLines = 0
            var lineHasContent = false
            val s = uiState.scriptText
            for (i in 0 until s.length) {
                val c = s[i]
                if (c == '\n' || c == '\r') {
                    if (lineHasContent) {
                        nonEmptyLines++
                        lineHasContent = false
                    }
                } else if (!c.isWhitespace()) {
                    lineHasContent = true
                }
            }
            if (lineHasContent) nonEmptyLines++
            nonEmptyLines to s.length
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Local Audio Loader & Waveform Player Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(CyanPrimary.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AudioFile,
                                    contentDescription = null,
                                    tint = CyanPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Local Audio Loader",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = stringResource(R.string.audio_formats_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        if (uiState.audioTrack != null) {
                            IconButton(
                                onClick = onClearAudio,
                                modifier = Modifier.testTag("clear_audio_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.cd_clear_audio),
                                    tint = TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (uiState.isLoadingAudio) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = CyanPrimary,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Decoding audio waveform in RAM...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else if (uiState.audioTrack != null) {
                        val track = uiState.audioTrack
                        val progress = (uiState.playbackPositionMs.toFloat() / track.durationMs.coerceAtLeast(1L).toFloat())
                            .coerceIn(0f, 1f)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(StudioSurfaceElevated, RoundedCornerShape(14.dp))
                                .border(1.dp, CyanPrimary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = onTogglePlay,
                                    modifier = Modifier
                                        .background(CyanPrimary, RoundedCornerShape(12.dp))
                                        .testTag("script_audio_play_button")
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = stringResource(R.string.cd_play_pause),
                                        tint = InkDark
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.fileName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatTimeMs(uiState.playbackPositionMs)} / ${formatTimeMs(track.durationMs)} • Loaded in RAM",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldAccent
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            WaveformStrip(
                                waveform = track.waveform,
                                progressFraction = progress,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        val audioMs = track.durationMs
                        val scriptMs = uiState.scriptDurationMs
                        val isSynced = kotlin.math.abs(audioMs - scriptMs) <= 150L && uiState.slides.isNotEmpty()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isSynced) EmeraldAccent.copy(alpha = 0.14f) else GoldPrimary.copy(alpha = 0.12f),
                                    RoundedCornerShape(12.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isSynced) EmeraldAccent.copy(alpha = 0.5f) else GoldPrimary.copy(alpha = 0.45f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "অডিও: ${formatTimeMs(audioMs)}  |  স্ক্রিপ্ট: ${formatTimeMs(scriptMs)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSynced) EmeraldAccent else GoldPrimary
                                )
                                Text(
                                    text = if (isSynced) "✓ অডিও ও স্ক্রিপ্টের দৈর্ঘ্য একদম সমান" else "অটো বাটনে ট্যাপ করলে দুটো সমান হবে",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Button(
                                onClick = onAutoSyncAudio,
                                enabled = uiState.slides.isNotEmpty(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSynced) EmeraldAccent else GoldPrimary,
                                    contentColor = InkDark
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("script_auto_match_duration_button")
                            ) {
                                Text(
                                    text = if (isSynced) "সমান ✓" else "অটো সমান",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onPickAudio,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("replace_audio_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StudioBorder)
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_replace_audio), color = TextPrimary)
                        }
                    } else {
                        Button(
                            onClick = onPickAudio,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("upload_audio_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanPrimary.copy(alpha = 0.16f),
                                contentColor = CyanPrimary
                            ),
                            border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.btn_upload_audio), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 2. Slide Design & Manual Script Box
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(GoldPrimary.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Slide Design & Script Box",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Format: [00:00 - 00:04] [Speaker]: Dialogue",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        TextButton(
                            onClick = onLoadDemoScript,
                            modifier = Modifier.testTag("load_demo_script_button")
                        ) {
                            Text(
                                text = "Demo",
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 1-Click Copy Master Gemini Prompt Button (100% Live App-Synced • Offline)
                    val masterStats = remember { com.example.data.MasterGeminiPromptBuilder.getTagSummaryStats() }
                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(ClipboardManager::class.java)
                            val fullPrompt = com.example.data.MasterGeminiPromptBuilder.buildFullPrompt(geminiPrompt)
                            clipboard?.setPrimaryClip(ClipData.newPlainText("MotionVideoPro Master Gemini Prompt", fullPrompt))
                            onPromptCopied()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("copy_gemini_prompt_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary.copy(alpha = 0.16f),
                            contentColor = GoldPrimary
                        ),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_prompt),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${stringResource(R.string.btn_copy_prompt)} (${masterStats.totalRoles} রোল • ${masterStats.totalBrandLogos} লোগো)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = masterStats.summaryBadgeBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { onScriptChange(com.example.data.SceneEntry.SAMPLE_JSON_SCHEMA) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("load_json_schema_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "Load Structured JSON Scene Schema",
                            color = CyanPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // CASHFLOW (ক্যাশফ্লো) Channel Preset & Multi-Tag Guide Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onLoadCashflowPreset,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("load_cashflow_preset_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldAccent.copy(alpha = 0.18f),
                                contentColor = EmeraldAccent
                            ),
                            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = "ক্যাশফ্লো প্রিসেট",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = { showTagGuide = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_tag_guide_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = "ট্যাগ গাইড",
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (showTagGuide) {
                        CashflowTagGuideDialog(
                            onDismiss = { showTagGuide = false },
                            onLoadPreset = onLoadCashflowPreset,
                            onCopyMessage = onShowMessage,
                            onLoadObsidianPreset = {
                                onScriptChange(com.example.data.ObsidianMotionCatalog.SAMPLE_OBSIDIAN_SCRIPT)
                                onShowMessage("✓ অবসিডিয়ান ২৭ মোশন ডেমো স্ক্রিপ্ট লোড হয়েছে!")
                            },
                            onLoadAuroraPreset = {
                                onScriptChange(com.example.data.Aurora2027MotionCatalog.SAMPLE_AURORA_SCRIPT)
                                onShowMessage("✓ অরোরা ২০২৭ প্রিমিয়াম কার্ড ডেমো লোড হয়েছে!")
                            },
                            onLoadPrismaPreset = {
                                onScriptChange(com.example.data.NebulaPrisma2027Catalog.SAMPLE_PRISMA_SCRIPT)
                                onShowMessage("✓ প্রিজমা ২০২৭ কাইনেটিক ডেমো স্ক্রিপ্ট লোড হয়েছে!")
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // One-Tap Unlimited Paste & Append Bar (also supports native manual long-press paste inside the box)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                val readResult = readFullClipboardText(context)
                                when {
                                    readResult.failed -> onShowMessage(clipboardErrorMsg)
                                    readResult.text.isBlank() -> onShowMessage(clipboardEmptyMsg)
                                    else -> {
                                        val pasted = readResult.text
                                        onScriptChange(pasted)
                                        val pastedLines = countNonEmptyLinesFast(pasted)
                                        onShowMessage(
                                            String.format(scriptPastedTpl, pastedLines, pasted.length)
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("paste_script_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldAccent.copy(alpha = 0.16f),
                                contentColor = EmeraldAccent
                            ),
                            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.7f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentPaste,
                                contentDescription = stringResource(R.string.cd_paste_script),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_paste_script),
                                fontFamily = HindSiliguriFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (uiState.scriptText.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    val readResult = readFullClipboardText(context)
                                    when {
                                        readResult.failed -> onShowMessage(clipboardErrorMsg)
                                        readResult.text.isBlank() -> onShowMessage(clipboardEmptyMsg)
                                        else -> {
                                            val existing = uiState.scriptText.trimEnd('\r', '\n')
                                            val combined = if (existing.isEmpty()) {
                                                readResult.text
                                            } else {
                                                "$existing\n${readResult.text}"
                                            }
                                            onScriptChange(combined)
                                            val totalLines = countNonEmptyLinesFast(combined)
                                            onShowMessage(
                                                String.format(scriptAppendedTpl, totalLines, combined.length)
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("append_script_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.6f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PostAdd,
                                    contentDescription = stringResource(R.string.cd_append_script),
                                    tint = CyanPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.btn_append_script),
                                    fontFamily = HindSiliguriFamily,
                                    color = CyanPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.script_paste_hint),
                        fontFamily = HindSiliguriFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAccent.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = uiState.scriptText,
                        onValueChange = onScriptChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.script_hint),
                                fontFamily = HindSiliguriFamily,
                                color = TextMuted,
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = HindSiliguriFamily,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = TextPrimary
                        ),
                        minLines = 8,
                        maxLines = 14,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = StudioBorder,
                            focusedContainerColor = StudioSurfaceElevated,
                            unfocusedContainerColor = StudioSurfaceElevated,
                            cursorColor = CyanPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("script_input_field")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$lineCount লাইন • $charCount অক্ষর • আনলিমিটেড সাপোর্ট",
                            fontFamily = HindSiliguriFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (uiState.scriptText.isNotEmpty()) {
                            TextButton(
                                onClick = { onScriptChange("") },
                                modifier = Modifier.testTag("clear_script_button")
                            ) {
                                Text("Clear", color = TextMuted, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = onGenerateSlides,
                        enabled = !uiState.isGeneratingSlides,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("slide_generate_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanPrimary,
                            contentColor = InkDark
                        )
                    ) {
                        if (uiState.isGeneratingSlides) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = InkDark,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "স্লাইড তৈরি হচ্ছে...",
                                fontFamily = HindSiliguriFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = stringResource(R.string.cd_generate_slides),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.btn_generate_slides),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

private data class ClipboardReadResult(
    val text: String = "",
    val failed: Boolean = false
)

/**
 * Reads the complete clipboard text without any length cap or truncation.
 * Uses coerceToText(context) so plain text, HTML-styled text from Gemini, and large text URIs work seamlessly.
 */
private fun readFullClipboardText(context: Context): ClipboardReadResult {
    return runCatching {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
            ?: return ClipboardReadResult(text = "")
        val clip = clipboard.primaryClip ?: return ClipboardReadResult(text = "")
        if (clip.itemCount <= 0) return ClipboardReadResult(text = "")

        val sb = StringBuilder()
        for (i in 0 until clip.itemCount) {
            val itemText = clip.getItemAt(i)?.coerceToText(context)?.toString()
            if (!itemText.isNullOrEmpty()) {
                if (sb.isNotEmpty()) sb.append('\n')
                sb.append(itemText)
            }
        }
        ClipboardReadResult(text = sb.toString())
    }.getOrElse {
        ClipboardReadResult(failed = true)
    }
}

private fun countNonEmptyLinesFast(text: String): Int {
    var count = 0
    var lineHasContent = false
    for (i in 0 until text.length) {
        val c = text[i]
        if (c == '\n' || c == '\r') {
            if (lineHasContent) {
                count++
                lineHasContent = false
            }
        } else if (!c.isWhitespace()) {
            lineHasContent = true
        }
    }
    if (lineHasContent) count++
    return count
}
