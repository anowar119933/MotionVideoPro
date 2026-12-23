package com.example.ui.components

import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.graphics.BangladeshTakaNotesRenderer
import com.example.graphics.MobileBankingPhoneRenderer
import com.example.graphics.MobileBankingPhoneRenderer.BankingAppType
import com.example.graphics.MobileBankingPhoneRenderer.LivePhoneScreen
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Interactive Live Mobile Banking & Bangladesh Taka Notes showcase modal:
 * Lets creators test all 4 Dynamic Island mobile banking apps (bKash, নগদ, রকেট, ব্যাংক)
 * with live tap-to-reveal balance, Send Money, Bangla QR scan, and Success Receipt,
 * plus inspect all 7 authentic Bangladesh Taka banknotes (৳10..৳1000).
 */
@Composable
fun LiveBankingSimulatorDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val bengaliTf = remember(context) {
        runCatching { ResourcesCompat.getFont(context, R.font.hind_siliguri) }.getOrNull()
            ?: Typeface.DEFAULT_BOLD
    }

    var selectedApp by remember { mutableStateOf(BankingAppType.BKASH) }
    var selectedScreen by remember { mutableStateOf(LivePhoneScreen.HOME) }
    var balanceRevealed by remember { mutableStateOf(false) }
    var selectedNoteValue by remember { mutableStateOf(1000) }

    val transition = rememberInfiniteTransition(label = "live_banking_sim")
    val animTime by transition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 100_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "anim_t"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, StudioBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .testTag("live_banking_simulator_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "লাইভ মোবাইল ব্যাংকিং ও টাকার নোট",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "ফ্রেমে ট্যাপ করে ব্যালেন্স, সেন্ড মানি ও QR স্ক্যান দেখুন",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_banking_simulator_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 4 Banking App Chips (bKash / নগদ / রকেট / ব্যাংক)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BankingAppType.entries.forEach { app ->
                        val active = selectedApp == app
                        val accent = Color(app.primaryHex)
                        Surface(
                            onClick = {
                                selectedApp = app
                                balanceRevealed = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) accent else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (active) Color.White.copy(alpha = 0.7f) else StudioBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("bank_chip_${app.key}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = app.displayBn,
                                    color = if (active) Color.White else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Live Dynamic Island iPhone Canvas (tap phone to reveal balance!)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(370.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF0A1224))
                        .border(1.dp, StudioBorder, RoundedCornerShape(18.dp))
                        .clickable {
                            when (selectedScreen) {
                                LivePhoneScreen.HOME -> balanceRevealed = !balanceRevealed
                                LivePhoneScreen.SEND_MONEY -> selectedScreen = LivePhoneScreen.SUCCESS_RECEIPT
                                LivePhoneScreen.QR_SCAN -> selectedScreen = LivePhoneScreen.SUCCESS_RECEIPT
                                LivePhoneScreen.SUCCESS_RECEIPT -> selectedScreen = LivePhoneScreen.HOME
                            }
                        }
                        .testTag("live_banking_phone_canvas")
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(352.dp)) {
                        drawIntoCanvas { canvas ->
                            MobileBankingPhoneRenderer.drawLivePhoneFrame(
                                canvas = canvas.nativeCanvas,
                                area = RectF(0f, 0f, size.width, size.height),
                                appType = selectedApp,
                                tf = bengaliTf,
                                progress = 1f,
                                t = animTime,
                                forcedScreen = selectedScreen,
                                balanceRevealedOverride = balanceRevealed,
                                drawOuterGlow = true
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Interactive live action buttons (min 48dp height!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LivePhoneScreen.entries.forEach { screen ->
                        val active = selectedScreen == screen
                        Surface(
                            onClick = {
                                selectedScreen = screen
                                if (screen == LivePhoneScreen.HOME) {
                                    balanceRevealed = !balanceRevealed
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) CyanPrimary else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (active) CyanPrimary else StudioBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("bank_screen_${screen.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = if (screen == LivePhoneScreen.HOME && balanceRevealed) "ব্যালেন্স লুকান" else screen.labelBn,
                                    color = if (active) Color(0xFF0A1224) else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // All 7 Bangladesh Taka Banknotes Showcase (৳10..৳1000)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "বাংলাদেশি টাকার নোট (৳১০ – ৳১০০০)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BangladeshTakaNotesRenderer.PAPER_NOTES_7.asReversed().forEach { note ->
                        val active = selectedNoteValue == note.value
                        Surface(
                            onClick = { selectedNoteValue = note.value },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) Color(note.secondaryHex) else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (active) GoldPrimary else StudioBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("taka_chip_${note.value}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = "৳${note.numeralBn}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val activeNote = BangladeshTakaNotesRenderer.getByValue(selectedNoteValue)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(164.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0A1224))
                        .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(152.dp)) {
                        drawIntoCanvas { canvas ->
                            BangladeshTakaNotesRenderer.drawTakaCard(
                                canvas = canvas.nativeCanvas,
                                area = RectF(8f, 4f, size.width - 8f, size.height - 4f),
                                note = activeNote,
                                typeface = bengaliTf,
                                progress = 1f,
                                t = animTime
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${activeNote.titleBn} • সিরিয়াল: ${activeNote.serialText}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}
