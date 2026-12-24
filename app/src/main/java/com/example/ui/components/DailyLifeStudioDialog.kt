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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.DailyLifeDetector
import com.example.data.DailyLifeScenePreset
import com.example.data.DailySceneCategory
import com.example.data.MotionSlide
import com.example.data.ScriptGenderGuard
import com.example.graphics.DailyHomeAndVillageRenderer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Interactive Dark Studio Builder for Section 17:
 * Household Chores, Gate/Doorbell/Entry, Sleeping/Resting, Dining Positions,
 * Backyard Poultry & Pet Care, and Village Road / Tea Stall Adda.
 */
@Composable
fun DailyLifeStudioDialog(
    activeSlide: MotionSlide?,
    onApplySlideUpdate: (MotionSlide) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val bengaliTypeface = remember(context) {
        runCatching { ResourcesCompat.getFont(context, R.font.hind_siliguri) }.getOrNull()
            ?: Typeface.DEFAULT_BOLD
    }

    var selectedCategory by remember { mutableStateOf(DailySceneCategory.GATE_DOOR_ENTRY) }
    var selectedPreset by remember {
        mutableStateOf(
            DailyLifeScenePreset.fromKey(activeSlide?.dailyLifeSceneKey.orEmpty())
                ?: DailyLifeScenePreset.DOORBELL_RING_WAIT
        )
    }

    val transition = rememberInfiniteTransition(label = "daily_life_preview")
    val animTime by transition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(animation = tween(60_000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "daily_t"
    )
    val previewProgress = (animTime % 4.0f) / 4.0f
    val genderHint = remember(activeSlide?.text, activeSlide?.speakerLabel, activeSlide?.settingDetails) {
        ScriptGenderGuard.detectGender("${activeSlide?.speakerLabel.orEmpty()} ${activeSlide?.settingDetails.orEmpty()} ${activeSlide?.text.orEmpty()}")
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StudioSurface,
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .heightIn(max = 780.dp)
                .border(1.5.dp, StudioBorder, RoundedCornerShape(24.dp))
                .testTag("daily_life_studio_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Home, contentDescription = "ঘরোয়া ও গ্রামীণ জীবন", tint = Color(0xFFF59E0B), modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("ঘরোয়া কাজ, ঘুম, খাওয়া ও আড্ডা স্টুডিও", color = TextPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                            Text("গেট-বেল, রান্না, ঘুম, ডাইনিং, হাঁস-মুরগি ও চায়ের দোকান", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("daily_life_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Horizontal scrollable category chips (>= 48dp touch height)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DailySceneCategory.entries.forEach { cat ->
                        val isSel = selectedCategory == cat
                        Surface(
                            onClick = { selectedCategory = cat },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) Color(0xFFF59E0B) else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (isSel) Color(0xFFFDE047) else StudioBorder),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("daily_cat_${cat.key}")
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    cat.labelBn,
                                    color = if (isSel) InkDark else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live animated preview canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0F172A))
                        .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(190.dp)) {
                        val zone = RectF(0f, 0f, size.width, size.height)
                        drawIntoCanvas { c ->
                            DailyHomeAndVillageRenderer.drawDailyScene(
                                canvas = c.nativeCanvas,
                                zone = zone,
                                preset = selectedPreset,
                                tf = bengaliTypeface,
                                progress = previewProgress,
                                t = animTime,
                                beat = 0.35f,
                                presenterRoleId = activeSlide?.characterRoleId.orEmpty(),
                                genderHint = genderHint
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 290.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (activeSlide != null) {
                                DailyLifeDetector.resolveActiveScene(activeSlide.copy(dailyLifeSceneKey = ""))?.let { det ->
                                    selectedPreset = det
                                    selectedCategory = det.category
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("daily_auto_match_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = InkDark)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "স্ক্রিপ্ট অটো-ম্যাচ", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("স্ক্রিপ্ট থেকে সিন অটো-ম্যাচ করুন", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }

                    val catScenes = DailyLifeScenePreset.entries.filter { it.category == selectedCategory }
                    catScenes.forEach { preset ->
                        val isSel = selectedPreset == preset
                        Surface(
                            onClick = { selectedPreset = preset },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) Color(preset.primaryHex).copy(alpha = 0.28f) else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (isSel) Color(preset.accentHex) else StudioBorder),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("daily_scene_${preset.key}")
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), contentAlignment = Alignment.CenterStart) {
                                Text(
                                    preset.labelBn,
                                    color = if (isSel) Color(preset.accentHex) else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (activeSlide != null) {
                                onApplySlideUpdate(activeSlide.copy(dailyLifeSceneKey = ""))
                            }
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("daily_life_reset_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StudioBorder)
                    ) { Text("অটো / বন্ধ", color = TextSecondary, fontWeight = FontWeight.Bold) }

                    Button(
                        onClick = {
                            if (activeSlide != null) {
                                onApplySlideUpdate(activeSlide.copy(dailyLifeSceneKey = selectedPreset.key))
                            }
                            onDismiss()
                        },
                        enabled = activeSlide != null,
                        modifier = Modifier.weight(1.4f).height(48.dp).testTag("daily_life_apply_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B), contentColor = InkDark)
                    ) { Text("এই স্লাইডে যোগ করুন", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
