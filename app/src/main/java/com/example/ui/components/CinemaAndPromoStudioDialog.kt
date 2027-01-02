package com.example.ui.components

import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.data.AdScenePreset
import com.example.data.AdSlidePosition
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.CinemaCameraMode
import com.example.data.MotionSlide
import com.example.data.OnlinePromoCategory
import com.example.data.OnlinePromoScriptMatcher
import com.example.data.OverlayAnchorPosition
import com.example.data.PromoAssetManager
import com.example.data.PromoCharacterPreset
import com.example.data.PromoOfferType
import com.example.data.PromoProductType
import com.example.data.PromoShowcaseSpec
import com.example.data.PromoTrustBadge
import com.example.graphics.CinematicCameraEngine
import com.example.graphics.FullBodyCharacterRig
import com.example.graphics.ProductPromoRenderer
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.data.AppScreenshotManager
import com.example.graphics.CinemaFilmLookEngine
import com.example.media.AmbientSoundEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Interactive Dark Studio Builder for:
 * Tab 0 — Cinema Camera Zoom & 2.39:1 Letterbox
 * Tab 1 — Commercial Ad Scenes, Characters, Slide Positions & Photo Picker Uploads (Section 12 ক–গ)
 * Tab 2 — Offer Badges, Trust Seals, Countdown Timer, Sliding Features & CTA Contact (Section 12 ঘ)
 */
@Composable
fun CinemaAndPromoStudioDialog(
    activeSlide: MotionSlide?,
    onApplySlideUpdate: (MotionSlide) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bengaliTypeface = remember(context) {
        runCatching { ResourcesCompat.getFont(context, R.font.hind_siliguri) }.getOrNull()
            ?: Typeface.DEFAULT_BOLD
    }

    val initialCustomSpec = remember(activeSlide?.phpCustomSpecJson) {
        com.example.phpstudio.BlueprintCustomSpec.fromJsonString(activeSlide?.phpCustomSpecJson)
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCameraMode by remember { mutableStateOf(CinemaCameraMode.fromKey(activeSlide?.cinemaModeKey.orEmpty())) }
    var letterboxEnabled by remember { mutableStateOf(activeSlide?.cinemaLetterbox ?: false) }
    var selectedSceneMode by remember { mutableStateOf(initialCustomSpec?.director?.sceneMode.orEmpty()) }
    var showClassicDecor by remember { mutableStateOf(initialCustomSpec?.director?.showDecor ?: false) }
    var selectedGradeKey by remember { mutableStateOf(initialCustomSpec?.director?.grade.orEmpty()) }
    var selectedTransitionKey by remember { mutableStateOf(initialCustomSpec?.director?.transition.orEmpty()) }
    var selectedAmbienceKey by remember { mutableStateOf(initialCustomSpec?.director?.ambience.orEmpty()) }
    var selectedBgSceneId by remember { mutableStateOf(activeSlide?.sceneId.orEmpty()) }
    var previewJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        onDispose { previewJob?.cancel() }
    }

    fun playAmbienceSnippet(type: AmbientSoundEngine.AmbientType) {
        previewJob?.cancel()
        if (type == AmbientSoundEngine.AmbientType.NONE) return
        previewJob = scope.launch(Dispatchers.IO) {
            val pcm = AmbientSoundEngine.pcmFor(type)
            if (pcm.isEmpty()) return@launch
            val totalSamples = minOf(pcm.size, AmbientSoundEngine.SAMPLE_RATE * 2 + AmbientSoundEngine.SAMPLE_RATE / 2)
            val chunkSize = 1024
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    AmbientSoundEngine.SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(chunkSize * 4)
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(AmbientSoundEngine.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track.play()
                val buf = ShortArray(chunkSize)
                var pos = 0
                while (isActive && pos < totalSamples) {
                    val count = minOf(chunkSize, totalSamples - pos)
                    for (i in 0 until count) {
                        val fadeIn = ((pos + i).toFloat() / 2200f).coerceIn(0f, 1f)
                        val fadeOut = ((totalSamples - (pos + i)).toFloat() / 4400f).coerceIn(0f, 1f)
                        buf[i] = (pcm[pos + i] * 0.65f * fadeIn * fadeOut).toInt().coerceIn(-32767, 32767).toShort()
                    }
                    track.write(buf, 0, count)
                    pos += count
                }
            } catch (_: Throwable) {
            } finally {
                runCatching {
                    track?.pause()
                    track?.flush()
                    track?.release()
                }
            }
        }
    }

    val hybridBgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val added = AppScreenshotManager.addImages(context, listOf(uri))
                if (added > 0) {
                    AppScreenshotManager.listIds(context).lastOrNull()?.let { newId ->
                        selectedBgSceneId = "photo_$newId"
                    }
                }
            }
        }
    }

    var promoEnabled by remember { mutableStateOf(activeSlide?.promoEnabled ?: false) }
    var selectedProduct by remember { mutableStateOf(PromoProductType.fromKey(activeSlide?.promoProductKey.orEmpty())) }
    var selectedOffer by remember { mutableStateOf(PromoOfferType.fromKey(activeSlide?.promoOfferKey.orEmpty())) }
    var selectedScene by remember { mutableStateOf(AdScenePreset.fromKey(activeSlide?.promoScenePresetKey.orEmpty())) }
    var selectedPosition by remember { mutableStateOf(AdSlidePosition.fromKey(activeSlide?.promoSlidePositionKey.orEmpty())) }
    var selectedChar by remember { mutableStateOf(PromoCharacterPreset.fromKey(activeSlide?.promoCharacterPresetKey.orEmpty())) }
    var selectedOnlineCategory by remember { mutableStateOf(OnlinePromoCategory.fromKey(activeSlide?.onlinePromoCategoryKey.orEmpty())) }
    var selectedLogoAnchor by remember { mutableStateOf(OverlayAnchorPosition.fromKey(activeSlide?.promoLogoPositionKey.orEmpty())) }
    var selectedTrustBadges by remember { mutableStateOf(PromoTrustBadge.parseCsv(activeSlide?.promoTrustBadgesCsv.orEmpty())) }

    var promoTitle by remember { mutableStateOf(activeSlide?.promoTitle.orEmpty()) }
    var promoOldPrice by remember { mutableStateOf(activeSlide?.promoOldPrice.orEmpty()) }
    var promoNewPrice by remember { mutableStateOf(activeSlide?.promoNewPrice.orEmpty()) }
    var promoDiscountLabel by remember { mutableStateOf(activeSlide?.promoDiscountLabel.orEmpty()) }
    var promoFeatures by remember { mutableStateOf(activeSlide?.promoFeaturesText.orEmpty()) }
    var promoWebsite by remember { mutableStateOf(activeSlide?.promoWebsite.orEmpty().ifBlank { "www.yourshop.com" }) }
    var promoWhatsapp by remember { mutableStateOf(activeSlide?.promoWhatsapp.orEmpty().ifBlank { "০১৭XX-XXXXXX" }) }

    var showHighlightFx by remember { mutableStateOf(activeSlide?.promoShowHighlightFx ?: true) }
    var showCountdown by remember { mutableStateOf(activeSlide?.promoShowCountdown ?: true) }
    var showPaymentLogos by remember { mutableStateOf(activeSlide?.promoShowPaymentLogos ?: true) }
    var assetVersion by remember { mutableIntStateOf(PromoAssetManager.currentVersion()) }
    var hasProductImg by remember { mutableStateOf(PromoAssetManager.hasProductImage(context)) }
    var hasBrandLogo by remember { mutableStateOf(PromoAssetManager.hasBrandLogo(context)) }

    // Zero-permission Android Photo Pickers (Google Play compliant!)
    val productPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                if (PromoAssetManager.saveProductImage(context, uri)) {
                    hasProductImg = true
                    promoEnabled = true
                    assetVersion = PromoAssetManager.currentVersion()
                }
            }
        }
    }
    val logoPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                if (PromoAssetManager.saveBrandLogo(context, uri)) {
                    hasBrandLogo = true
                    assetVersion = PromoAssetManager.currentVersion()
                }
            }
        }
    }

    val transition = rememberInfiniteTransition(label = "cinema_promo_preview")
    val animTime by transition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(animation = tween(60_000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "anim_t"
    )
    val previewProgress = (animTime % 4.0f) / 4.0f

    val liveSpec = PromoShowcaseSpec(
        productType = selectedProduct,
        offerType = selectedOffer,
        titleBn = promoTitle.ifBlank { selectedProduct.labelBn },
        oldPriceBn = promoOldPrice.trim(),
        newPriceBn = promoNewPrice.trim(),
        badgeTextBn = promoDiscountLabel.ifBlank { selectedOffer.defaultBadgeBn },
        scenePreset = selectedScene,
        slidePosition = selectedPosition,
        characterPreset = selectedChar,
        trustBadges = selectedTrustBadges,
        features = promoFeatures.split('|', '\n', ',').map { it.trim() }.filter { it.isNotEmpty() }.take(4)
            .ifEmpty { listOf("১০০% অরিজিনাল ও খাঁটি", "সারা দেশে দ্রুত ডেলিভারি", "হাতে পেয়ে মূল্য পরিশোধ") },
        website = promoWebsite.ifBlank { "www.yourshop.com" },
        whatsapp = promoWhatsapp.ifBlank { "০১৭XX-XXXXXX" },
        showHighlightFx = showHighlightFx,
        showCountdown = showCountdown,
        showPaymentLogos = showPaymentLogos,
        logoPosition = selectedLogoAnchor,
        useCustomImage = true,
        onlineCategory = selectedOnlineCategory
    )

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyanPrimary,
        unfocusedBorderColor = StudioBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = CyanPrimary,
        unfocusedLabelColor = TextSecondary
    )

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StudioSurface,
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .heightIn(max = 780.dp)
                .border(1.5.dp, StudioBorder, RoundedCornerShape(24.dp))
                .testTag("cinema_promo_studio_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("সিনেমা ও প্রোডাক্ট বিজ্ঞাপন স্টুডিও", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("জুম, ৬টি অ্যাড সিন, লেআউট, ব্যাজ ও কাস্টম ছবি", color = TextSecondary, fontSize = 11.5.sp)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("cinema_promo_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3 Tabs (>= 48dp touch height)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurfaceElevated, RoundedCornerShape(14.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        Triple(0, "ক্যামেরা", Icons.Default.Videocam) to "tab_cinema_camera",
                        Triple(1, "অ্যাড সিন", Icons.Default.MovieCreation) to "tab_ad_scene",
                        Triple(2, "অফার/ব্যাজ", Icons.Default.LocalOffer) to "tab_product_offer"
                    ).forEach { (item, tag) ->
                        val (idx, label, icon) = item
                        val isSelected = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (isSelected) CyanPrimary else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .padding(horizontal = 4.dp)
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(icon, contentDescription = label, tint = if (isSelected) InkDark else TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isSelected) InkDark else TextSecondary, maxLines = 1)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live Preview Box shown cleanly across all tabs!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(185.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0F172A))
                        .border(1.dp, if (selectedTab == 0) CyanPrimary.copy(alpha = 0.5f) else GoldPrimary.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(185.dp)) {
                        val ver = assetVersion
                        drawIntoCanvas { c ->
                            val nc = c.nativeCanvas
                            if (selectedTab == 0 && ver >= 0) {
                                val previewSlide = (activeSlide ?: MotionSlide(index = 0, text = "সিনেমা", startMs = 0, endMs = 4000))
                                    .copy(cinemaModeKey = selectedCameraMode.key, cinemaLetterbox = letterboxEnabled)
                                nc.save()
                                CinematicCameraEngine.applyCameraTransform(nc, size.width, size.height, previewSlide, previewProgress, animTime)
                                val bgP = Paint(Paint.ANTI_ALIAS_FLAG)
                                bgP.color = AndroidColor.rgb(21, 39, 68); nc.drawRect(0f, 0f, size.width, size.height, bgP)
                                bgP.color = AndroidColor.rgb(34, 87, 62); nc.drawRect(0f, size.height * 0.68f, size.width, size.height, bgP)
                                val actorH = size.height * 0.72f
                                val floorY = size.height * 0.88f
                                val leftTurn = ((animTime / 3.0f).toInt() % 2 == 0)
                                FullBodyCharacterRig.drawFullBody(
                                    nc, FullBodyCharacterRig.findById(selectedChar.roleId),
                                    size.width * 0.34f, floorY - actorH * 0.46f, actorH, animTime,
                                    if (leftTurn) 0.55f else 0.1f, CharacterExpression.EXPLAINING,
                                    isWalking = selectedCameraMode == CinemaCameraMode.WALK_TRACKING_SHOT,
                                    isSpeaking = leftTurn,
                                    pose = if (selectedCameraMode == CinemaCameraMode.WALK_TRACKING_SHOT) CharacterPose.WALKING else CharacterPose.STANDING
                                )
                                nc.save(); nc.scale(-1f, 1f, size.width * 0.66f, floorY - actorH * 0.46f)
                                FullBodyCharacterRig.drawFullBody(
                                    nc, FullBodyCharacterRig.findById("after_customer"),
                                    size.width * 0.66f, floorY - actorH * 0.46f, actorH, animTime + 0.7f,
                                    if (!leftTurn) 0.55f else 0.1f, CharacterExpression.HAPPY,
                                    isWalking = false, isSpeaking = !leftTurn
                                )
                                nc.restore(); nc.restore()
                                CinematicCameraEngine.drawCinemaOverlay(nc, size.width, size.height, letterboxEnabled, 0.34f)
                                nc.restore()
                            } else if (ver >= 0) {
                                ProductPromoRenderer.drawPromoScene(
                                    canvas = nc, zone = RectF(0f, 0f, size.width, size.height), spec = liveSpec,
                                    tf = bengaliTypeface, progress = previewProgress, t = animTime, beat = 0.45f,
                                    presenterRoleId = selectedChar.roleId, showPresenter = true, context = context
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            ToggleCardRow("2.39:1 লেটারবক্স (Cinema Bars)", "উপরে ও নিচে সিনেমাটিক কালো বার", letterboxEnabled, { letterboxEnabled = it }, "cinema_letterbox_switch")
                            ToggleCardRow("ক্লাসিক তীর ও কার্সর (Classic Decor)", "বন্ধ থাকলে স্লাইড পরিষ্কার ও সিনেমাটিক দেখাবে", showClassicDecor, { showClassicDecor = it }, "cinema_classic_decor_switch")
                            Text("ডিরেক্টর সিন মোড (Scene Mode)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            val sceneModes = listOf(
                                "" to "অটো ডিরেক্টর",
                                "clean_cinema" to "ক্লিন সিনেমা",
                                "drama_stage" to "নাটক স্টেজ",
                                "classic" to "ক্লাসিক স্লাইড"
                            )
                            sceneModes.chunked(2).forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEach { (key, label) ->
                                        ChipChoice(label, selectedSceneMode == key, CyanPrimary, Modifier.weight(1f), "scene_mode_${key.ifBlank { "auto" }}") {
                                            selectedSceneMode = key
                                        }
                                    }
                                }
                            }
                            Text("ক্যামেরা মুভমেন্ট ও জুম মোড", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            CinemaCameraMode.entries.chunked(2).forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEach { mode ->
                                        ChipChoice(mode.labelBn, selectedCameraMode == mode, CyanPrimary, Modifier.weight(1f), "cinema_mode_${mode.key}") {
                                            selectedCameraMode = mode
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }

                            Text("ফিল্ম কালার গ্রেড (LUT লুক)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            val activeGradeKey = selectedGradeKey.ifBlank { CinemaFilmLookEngine.FilmGradePreset.AUTO.key }
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CinemaFilmLookEngine.FilmGradePreset.entries.forEach { grade ->
                                    ChipChoice(grade.labelBn, activeGradeKey == grade.key, GoldPrimary, Modifier, "film_grade_${grade.key}") {
                                        selectedGradeKey = if (grade == CinemaFilmLookEngine.FilmGradePreset.AUTO) "" else grade.key
                                    }
                                }
                            }

                            Text("স্লাইড ট্রানজিশন (Optical Cut)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            val activeTransKey = selectedTransitionKey.ifBlank { CinemaFilmLookEngine.SlideTransitionType.AUTO.key }
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CinemaFilmLookEngine.SlideTransitionType.entries.forEach { trans ->
                                    ChipChoice(trans.labelBn, activeTransKey == trans.key, CyanPrimary, Modifier, "slide_transition_${trans.key}") {
                                        selectedTransitionKey = if (trans == CinemaFilmLookEngine.SlideTransitionType.AUTO) "" else trans.key
                                    }
                                }
                            }

                            Text("বাস্তব অ্যাম্বিয়েন্ট সাউন্ড (ট্যাপ করে শুনুন)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            val activeAmbKey = selectedAmbienceKey.ifBlank { AmbientSoundEngine.AmbientType.NONE.key }
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AmbientSoundEngine.AmbientType.entries.forEach { amb ->
                                    ChipChoice(amb.labelBn, activeAmbKey == amb.key, Color(0xFF34D399), Modifier, "ambient_sound_${amb.key}") {
                                        selectedAmbienceKey = if (amb == AmbientSoundEngine.AmbientType.NONE) "" else amb.key
                                        playAmbienceSnippet(amb)
                                    }
                                }
                            }

                            Text("হাইব্রিড ব্যাকগ্রাউন্ড ছবি (Ken Burns জুম)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            val hasHybridPhoto = selectedBgSceneId.startsWith("photo_")
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = {
                                        hybridBgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("pick_hybrid_bg_photo_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (hasHybridPhoto) GoldPrimary else StudioBorder)
                                ) {
                                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (hasHybridPhoto) "ছবি যুক্ত হয়েছে (বদলান)" else "গ্যালারি থেকে ব্যাকগ্রাউন্ড ছবি",
                                        color = if (hasHybridPhoto) GoldPrimary else TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (hasHybridPhoto) {
                                    IconButton(
                                        onClick = { selectedBgSceneId = "" },
                                        modifier = Modifier.size(48.dp).testTag("clear_hybrid_bg_photo_button")
                                    ) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "ব্যাকগ্রাউন্ড ছবি মুছুন", tint = Color(0xFFF87171))
                                    }
                                }
                            }
                        }
                        1 -> {
                            ToggleCardRow("বিজ্ঞাপন প্রমোশন দৃশ্য চালু করুন", "এই স্লাইডে অ্যাড সিন ও অফার দেখাবে", promoEnabled, { promoEnabled = it }, "promo_enable_switch")

                            // Section 13 (খ): One-Tap Audio Script-to-Scene & Product Auto-Match
                            Button(
                                onClick = {
                                    val srcText = activeSlide?.text.orEmpty()
                                    val srcSetting = activeSlide?.settingDetails.orEmpty()
                                    val matched = OnlinePromoScriptMatcher.analyzeAudioScriptSlide(srcText, srcSetting)
                                    val exactPct = com.example.data.ProductPromoDetector.extractExactDiscountPercent("$srcSetting $srcText")
                                    if (matched.category != null) selectedOnlineCategory = matched.category
                                    selectedScene = matched.suggestedScenePreset
                                    selectedChar = matched.suggestedCharPreset
                                    selectedCameraMode = matched.suggestedCameraMode
                                    selectedPosition = matched.suggestedSlidePosition
                                    if (exactPct != null) promoDiscountLabel = "$exactPct% ছাড়!"
                                    promoEnabled = true
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("auto_match_script_btn"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = InkDark)
                            ) {
                                Text("✨ অডিও / স্ক্রিপ্ট অটো-ম্যাচ করুন", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }

                            Text("অনলাইন প্রোডাক্ট ক্যাটাগরি (১৪টি ৩ডি প্যাকেট)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OnlinePromoCategory.entries.forEach { cat ->
                                    ChipChoice(cat.labelBn, selectedOnlineCategory == cat, Color(cat.primaryHex), Modifier, "online_cat_${cat.key}") {
                                        selectedOnlineCategory = cat
                                        selectedScene = cat.defaultAdScene
                                        promoEnabled = true
                                    }
                                }
                            }

                            Text("প্রমোশনাল ক্যারেক্টার", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PromoCharacterPreset.entries.forEach { cp ->
                                    ChipChoice(cp.labelBn, selectedChar == cp, CyanPrimary, Modifier, "promo_char_${cp.key}") {
                                        selectedChar = cp; promoEnabled = true
                                    }
                                }
                            }

                            Text("অ্যাড সিন টেমপ্লেট (৬টি)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AdScenePreset.entries.forEach { sc ->
                                    ChipChoice(sc.labelBn, selectedScene == sc, GoldPrimary, Modifier, "promo_scene_${sc.key}") {
                                        selectedScene = sc; promoEnabled = true
                                    }
                                }
                            }

                            Text("স্লাইড পজিশন ও লেআউট", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AdSlidePosition.entries.forEach { pos ->
                                    ChipChoice(pos.labelBn, selectedPosition == pos, CyanPrimary, Modifier, "promo_pos_${pos.key}") {
                                        selectedPosition = pos; promoEnabled = true
                                    }
                                }
                            }

                            Text("কাস্টম প্রোডাক্ট ছবি ও লোগো আপলোড", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { productPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("upload_promo_product_image_btn"),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CyanPrimary)
                                ) {
                                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = "প্রোডাক্ট ছবি আপলোড", tint = CyanPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(if (hasProductImg) "ছবি বদলান" else "প্রোডাক্ট ছবি", fontSize = 12.sp, color = CyanPrimary, maxLines = 1)
                                }
                                if (hasProductImg) {
                                    IconButton(
                                        onClick = {
                                            PromoAssetManager.clearProductImage(context)
                                            hasProductImg = false
                                            assetVersion = PromoAssetManager.currentVersion()
                                        },
                                        modifier = Modifier.testTag("clear_promo_product_image_btn")
                                    ) { Icon(Icons.Default.DeleteOutline, contentDescription = "ছবি মুছুন", tint = Color(0xFFF87171)) }
                                }
                                OutlinedButton(
                                    onClick = { logoPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("upload_promo_logo_btn"),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, GoldPrimary)
                                ) {
                                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = "লোগো আপলোড", tint = GoldPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(if (hasBrandLogo) "লোগো বদলান" else "লোগো আপলোড", fontSize = 12.sp, color = GoldPrimary, maxLines = 1)
                                }
                                if (hasBrandLogo) {
                                    IconButton(
                                        onClick = {
                                            PromoAssetManager.clearBrandLogo(context)
                                            hasBrandLogo = false
                                            assetVersion = PromoAssetManager.currentVersion()
                                        },
                                        modifier = Modifier.testTag("clear_promo_logo_btn")
                                    ) { Icon(Icons.Default.DeleteOutline, contentDescription = "লোগো মুছুন", tint = Color(0xFFF87171)) }
                                }
                            }

                            if (hasBrandLogo) {
                                Text("লোগোর অবস্থান", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OverlayAnchorPosition.entries.forEach { anchor ->
                                        ChipChoice(anchor.labelBn, selectedLogoAnchor == anchor, GoldPrimary, Modifier, "logo_pos_${anchor.key}") {
                                            selectedLogoAnchor = anchor
                                        }
                                    }
                                }
                            }
                        }
                        2 -> {
                            Text("প্রোডাক্টের ধরন", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PromoProductType.entries.forEach { prod ->
                                    ChipChoice(prod.labelBn, selectedProduct == prod, CyanPrimary, Modifier, "promo_product_${prod.key}") {
                                        selectedProduct = prod; promoEnabled = true
                                    }
                                }
                            }

                            Text("অফারের ধরন", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PromoOfferType.entries.forEach { offer ->
                                    ChipChoice(offer.labelBn, selectedOffer == offer, GoldPrimary, Modifier, "promo_offer_${offer.key}") {
                                        selectedOffer = offer; promoEnabled = true
                                        if (promoDiscountLabel.isBlank()) promoDiscountLabel = offer.defaultBadgeBn
                                    }
                                }
                            }

                            Text("গ্যারান্টি ও ট্রাস্ট ব্যাজ (একাধিক বাছুন)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PromoTrustBadge.entries.forEach { tb ->
                                    val on = tb in selectedTrustBadges
                                    ChipChoice(tb.labelBn, on, Color(tb.badgeHex), Modifier, "trust_badge_${tb.key}") {
                                        selectedTrustBadges = if (on) selectedTrustBadges - tb else selectedTrustBadges + tb
                                    }
                                }
                            }

                            OutlinedTextField(promoTitle, { promoTitle = it }, label = { Text("প্রোডাক্টের নাম") }, placeholder = { Text(selectedProduct.labelBn, color = TextMuted) }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth().testTag("promo_title_input"))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(promoOldPrice, { promoOldPrice = it }, label = { Text("পূর্বের দাম (ঐচ্ছিক)") }, placeholder = { Text("যেমন: ৳১২০০", color = TextMuted) }, singleLine = true, colors = fieldColors, modifier = Modifier.weight(1f).testTag("promo_old_price_input"))
                                OutlinedTextField(promoNewPrice, { promoNewPrice = it }, label = { Text("অফার দাম (ঐচ্ছিক)") }, placeholder = { Text("যেমন: ৳৮৯৯", color = TextMuted) }, singleLine = true, colors = fieldColors, modifier = Modifier.weight(1f).testTag("promo_new_price_input"))
                            }
                            OutlinedTextField(promoDiscountLabel, { promoDiscountLabel = it }, label = { Text("ডিসকাউন্ট ব্যাজ (যেমন: ২০% ছাড়!)") }, placeholder = { Text(selectedOffer.defaultBadgeBn, color = TextMuted) }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth().testTag("promo_discount_badge_input"))
                            OutlinedTextField(promoFeatures, { promoFeatures = it }, label = { Text("সুবিধা/ফিচার (কমা বা | দিয়ে আলাদা করুন)") }, placeholder = { Text("১০০% অরিজিনাল, দ্রুত ডেলিভারি", color = TextMuted) }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth().testTag("promo_features_input"))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(promoWebsite, { promoWebsite = it }, label = { Text("ওয়েবসাইট") }, singleLine = true, colors = fieldColors, modifier = Modifier.weight(1f).testTag("promo_website_input"))
                                OutlinedTextField(promoWhatsapp, { promoWhatsapp = it }, label = { Text("WhatsApp নম্বর") }, singleLine = true, colors = fieldColors, modifier = Modifier.weight(1f).testTag("promo_whatsapp_input"))
                            }

                            ToggleCardRow("হাইলাইট অ্যারো, সার্কেল ও স্পার্কল", "প্রোডাক্টের দিকে অ্যানিমেটেড চিহ্ন", showHighlightFx, { showHighlightFx = it }, "promo_fx_switch")
                            ToggleCardRow("লাইভ কাউন্টডাউন টাইমার", "অফার শেষ হওয়ার সময় দেখাবে", showCountdown, { showCountdown = it }, "promo_countdown_switch")
                            ToggleCardRow("পেমেন্ট লোগো (bKash/Nagad/Rocket)", "বিকাশ, নগদ, রকেট ও COD ব্যাজ", showPaymentLogos, { showPaymentLogos = it }, "promo_payment_logos_switch")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (activeSlide != null) {
                                onApplySlideUpdate(
                                    activeSlide.copy(
                                        cinemaModeKey = CinemaCameraMode.AUTO.key,
                                        cinemaLetterbox = false,
                                        sceneId = if (activeSlide.sceneId.startsWith("photo_")) "" else activeSlide.sceneId,
                                        phpCustomSpecJson = com.example.phpstudio.BlueprintCustomSpec.fromJsonString(activeSlide.phpCustomSpecJson)?.let { sp ->
                                            sp.copy(
                                                director = sp.director?.copy(
                                                    sceneMode = "",
                                                    grade = "",
                                                    transition = "",
                                                    ambience = "",
                                                    showDecor = null
                                                )
                                            ).toJsonString()
                                        } ?: activeSlide.phpCustomSpecJson,
                                        promoEnabled = false,
                                        promoProductKey = "", promoOfferKey = "",
                                        promoTitle = "", promoOldPrice = "", promoNewPrice = "", promoDiscountLabel = "",
                                        promoScenePresetKey = "", promoSlidePositionKey = "", promoCharacterPresetKey = "",
                                        promoTrustBadgesCsv = "", promoFeaturesText = "", promoWebsite = "", promoWhatsapp = "",
                                        onlinePromoCategoryKey = ""
                                    )
                                )
                            }
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("cinema_promo_reset_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StudioBorder)
                    ) { Text("অটো / বন্ধ", color = TextSecondary, fontWeight = FontWeight.Bold) }

                    Button(
                        onClick = {
                            if (activeSlide != null) {
                                val existingSpec = com.example.phpstudio.BlueprintCustomSpec.fromJsonString(activeSlide.phpCustomSpecJson)
                                    ?: com.example.phpstudio.BlueprintCustomSpec()
                                val existingDir = existingSpec.director ?: com.example.phpstudio.BlueprintDirectorSpec()
                                val updatedDir = existingDir.copy(
                                    sceneMode = selectedSceneMode,
                                    grade = selectedGradeKey,
                                    transition = selectedTransitionKey,
                                    ambience = selectedAmbienceKey,
                                    showDecor = if (selectedSceneMode == "classic") true else showClassicDecor,
                                    camera = (existingDir.camera ?: com.example.phpstudio.BlueprintCameraSpec()).copy(
                                        mode = selectedCameraMode.key,
                                        letterbox = letterboxEnabled
                                    )
                                )
                                val updatedSpecJson = existingSpec.copy(director = updatedDir).toJsonString()
                                onApplySlideUpdate(
                                    activeSlide.copy(
                                        cinemaModeKey = selectedCameraMode.key,
                                        cinemaLetterbox = letterboxEnabled,
                                        sceneId = selectedBgSceneId,
                                        phpCustomSpecJson = updatedSpecJson,
                                        promoEnabled = promoEnabled,
                                        promoProductKey = if (promoEnabled) selectedProduct.key else "",
                                        promoOfferKey = if (promoEnabled) selectedOffer.key else "",
                                        promoTitle = promoTitle.trim(),
                                        promoOldPrice = promoOldPrice.trim(),
                                        promoNewPrice = promoNewPrice.trim(),
                                        promoDiscountLabel = promoDiscountLabel.trim(),
                                        promoScenePresetKey = if (promoEnabled) selectedScene.key else "",
                                        promoSlidePositionKey = if (promoEnabled) selectedPosition.key else "",
                                        promoCharacterPresetKey = if (promoEnabled) selectedChar.key else "",
                                        promoTrustBadgesCsv = PromoTrustBadge.toCsv(selectedTrustBadges),
                                        promoFeaturesText = promoFeatures.trim(),
                                        promoWebsite = promoWebsite.trim(),
                                        promoWhatsapp = promoWhatsapp.trim(),
                                        promoShowHighlightFx = showHighlightFx,
                                        promoShowCountdown = showCountdown,
                                        promoShowPaymentLogos = showPaymentLogos,
                                        promoLogoPositionKey = selectedLogoAnchor.key,
                                        promoUseCustomImage = true,
                                        onlinePromoCategoryKey = if (promoEnabled) selectedOnlineCategory?.key.orEmpty() else ""
                                    )
                                )
                            }
                            onDismiss()
                        },
                        enabled = activeSlide != null,
                        modifier = Modifier.weight(1.4f).height(48.dp).testTag("cinema_promo_apply_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = InkDark)
                    ) { Text("এই স্লাইডে যোগ করুন", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun ToggleCardRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier.fillMaxWidth().border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Text(subtitle, color = TextMuted, fontSize = 11.sp)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = InkDark, checkedTrackColor = GoldPrimary),
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}

@Composable
private fun ChipChoice(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else StudioSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) accent else StudioBorder),
        modifier = modifier.heightIn(min = 48.dp).testTag(testTag)
    ) {
        Box(modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) accent else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
