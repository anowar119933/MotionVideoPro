package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AspectRatioMode
import com.example.data.AudioTrackInfo
import com.example.data.FbAdStudioDraft
import com.example.data.OfflineFbAdDirectorEngine
import com.example.graphics.SlideCanvasRenderer
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Full-screen all-in-one Offline Facebook Ad Studio (100% local, NO AI API).
 */
@Composable
fun FacebookAdStudioScreen(
    draft: FbAdStudioDraft,
    imageVersion: Int,
    audioTrack: AudioTrackInfo?,
    brandName: String,
    brandPhone: String,
    showCharacters: Boolean,
    showDualSocialCta: Boolean,
    showDesignGraphics: Boolean,
    showCreatorDeskHost: Boolean,
    showLiveBdMap: Boolean,
    showStudioWallLogo: Boolean,
    showCashflowCornerLogo: Boolean = true,
    studioBgVersion: Int,
    onUpdateDraft: ((FbAdStudioDraft) -> FbAdStudioDraft) -> Unit,
    onAddImages: (List<android.net.Uri>) -> Unit,
    onMoveImage: (Int, Int) -> Unit,
    onRemoveImage: (String) -> Unit,
    onPickAudio: () -> Unit,
    onClearAudio: () -> Unit,
    onGenerateAndOpenPreview: (List<com.example.data.MotionSlide>, AspectRatioMode, Boolean) -> Unit,
    onExportVideo: (List<com.example.data.MotionSlide>, AspectRatioMode, Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val renderer = remember(context) { SlideCanvasRenderer(context) }

    val pricing = remember(draft.regularPriceText, draft.offerPriceText) { draft.pricing }
    val mappedImages = remember(draft.imageIds) { draft.mappedImages }
    val generatedSlides = remember(draft, audioTrack?.durationMs, brandName, brandPhone, imageVersion) {
        OfflineFbAdDirectorEngine.buildSlides(
            draft = draft,
            audioDurationMs = audioTrack?.durationMs ?: 0L,
            brandName = brandName,
            brandPhone = brandPhone
        )
    }
    val adCopy = remember(draft) { OfflineFbAdDirectorEngine.generateLocalAdCopy(draft) }
    val jsonManifest = remember(draft, pricing, adCopy, generatedSlides, audioTrack?.fileName, audioTrack?.durationMs) {
        OfflineFbAdDirectorEngine.exportJsonManifest(
            draft = draft,
            pricing = pricing,
            adCopy = adCopy,
            slides = generatedSlides,
            audioFileName = audioTrack?.fileName,
            audioDurationMs = audioTrack?.durationMs ?: 0L
        )
    }

    var previewSlideIdx by remember(generatedSlides.size) { mutableIntStateOf(0) }
    val activePreviewSlide = generatedSlides.getOrNull(previewSlideIdx.coerceIn(0, generatedSlides.lastIndex.coerceAtLeast(0)))

    // Zero-permission Android Photo Picker (1–6 images)
    val multiImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = OfflineFbAdDirectorEngine.MAX_IMAGES)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onAddImages(uris)
        }
    }

    // Zero-permission SAF JSON save
    val jsonSaver = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(jsonManifest.toByteArray(Charsets.UTF_8))
                        }
                        true
                    }.getOrDefault(false)
                }
                onShowMessage(
                    if (saved) "JSON slide manifest saved ✓" else "Could not save JSON manifest."
                )
            }
        }
    }

    val canGenerate = mappedImages.isNotEmpty() && pricing.isValid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface)
                .border(width = 1.dp, color = StudioBorder)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(GoldPrimary.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                        .border(1.dp, GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MovieCreation,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Offline Facebook Ad Studio",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.OfflineBolt,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "100% Offline • No API • Auto-Director",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldAccent
                        )
                    }
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("fb_ad_close_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close Facebook Ad Studio",
                    tint = TextPrimary
                )
            }
        }

        // Scrollable All-in-One Form Body
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier.widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Section 1: Product Images (1–6)
                FbAdImagesReorderSection(
                    mappedImages = mappedImages,
                    imageVersion = imageVersion,
                    onAddImagesClick = {
                        multiImagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onMoveImage = onMoveImage,
                    onRemoveImage = onRemoveImage
                )

                // Section 2: Pricing & Auto Discount %
                FbAdPricingDetailsSection(
                    draft = draft,
                    pricing = pricing,
                    onUpdateDraft = onUpdateDraft
                )

                // Section 3: Manual Script + Optional Local Audio
                FbAdScriptAudioSection(
                    draft = draft,
                    audioTrack = audioTrack,
                    onUpdateDraft = onUpdateDraft,
                    onPickAudio = onPickAudio,
                    onClearAudio = onClearAudio
                )

                // Section 4: Local Auto-Director Plan + Live FB Ad Preview (9:16, 4:5, 1:1 + Safe Zone)
                FbAdSectionCard(
                    stepNumber = "4",
                    title = "Auto-Director Preview & Safe Zones",
                    subtitle = "${generatedSlides.size} slides planned • Dedicated Price & Discount Offer slide included",
                    accent = CyanPrimary
                ) {
                    val fbAspects = listOf(
                        AspectRatioMode.PORTRAIT_9_16 to "9:16 Reels",
                        AspectRatioMode.INSTAGRAM_4_5 to "4:5 Feed",
                        AspectRatioMode.FACEBOOK_1_1 to "1:1 Square"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        fbAspects.forEach { (mode, label) ->
                            val selected = draft.aspectRatio == mode
                            Surface(
                                onClick = { onUpdateDraft { it.copy(aspectRatio = mode) } },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) CyanPrimary else StudioBg,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .border(1.dp, if (selected) CyanPrimary else StudioBorder, RoundedCornerShape(10.dp))
                                    .testTag("fb_ad_aspect_${mode.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) InkDark else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            onClick = { onUpdateDraft { it.copy(showSafeZone = !it.showSafeZone) } },
                            shape = RoundedCornerShape(10.dp),
                            color = if (draft.showSafeZone) GoldPrimary.copy(alpha = 0.20f) else StudioBg,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .border(1.dp, if (draft.showSafeZone) GoldPrimary else StudioBorder, RoundedCornerShape(10.dp))
                                .testTag("fb_ad_safe_zone_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Toggle Facebook safe zone guide",
                                    tint = if (draft.showSafeZone) GoldPrimary else TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (draft.showSafeZone) "Safe Zone: ON" else "Safe Zone: OFF",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (draft.showSafeZone) GoldBright else TextSecondary
                                )
                            }
                        }

                        if (generatedSlides.size > 1) {
                            Text(
                                text = "Slide ${previewSlideIdx.coerceIn(0, generatedSlides.lastIndex) + 1} / ${generatedSlides.size}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyanPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Live Canvas Frame Preview
                    if (activePreviewSlide != null) {
                        val maxW = when (draft.aspectRatio) {
                            AspectRatioMode.PORTRAIT_9_16 -> 220.dp
                            AspectRatioMode.INSTAGRAM_4_5 -> 250.dp
                            else -> 280.dp
                        }
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = maxW)
                                    .fillMaxWidth()
                                    .aspectRatio(draft.aspectRatio.ratioFloat)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.5.dp, StudioBorder, RoundedCornerShape(16.dp))
                                    .testTag("fb_ad_live_preview_canvas")
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val imgVer = imageVersion
                                    drawIntoCanvas { composeCanvas ->
                                        if (imgVer >= 0) {
                                            val native = composeCanvas.nativeCanvas
                                            val tw = draft.aspectRatio.widthPx
                                            val th = draft.aspectRatio.heightPx
                                            native.save()
                                            native.scale(size.width / tw.toFloat(), size.height / th.toFloat())
                                            renderer.renderFrame(
                                                canvas = native,
                                                width = tw,
                                                height = th,
                                                slide = activePreviewSlide,
                                                totalSlides = generatedSlides.size.coerceAtLeast(1),
                                                slideProgress = 0.45f,
                                                globalTimeSec = 1.6f + previewSlideIdx * 0.8f,
                                                beatLevel = 0.45f,
                                                showCharacters = showCharacters,
                                                showDualSocialCta = showDualSocialCta,
                                                showDesignGraphics = showDesignGraphics,
                                                showCreatorDeskHost = showCreatorDeskHost,
                                                showLiveBdMap = showLiveBdMap,
                                                brandName = brandName,
                                                brandPhone = brandPhone,
                                                showStudioWallLogo = showStudioWallLogo,
                                                showCashflowCornerLogo = showCashflowCornerLogo,
                                                studioBgVersion = studioBgVersion,
                                                isPreview = true
                                            )
                                            native.restore()
                                        }
                                    }
                                }
                                if (draft.showSafeZone) {
                                    FbSafeZoneOverlay(
                                        aspectRatio = draft.aspectRatio,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Auto-Director Mapped Slide Plan List (tap any slide to preview)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        generatedSlides.forEachIndexed { idx, s ->
                            val isSelected = idx == previewSlideIdx
                            val isOffer = s.promoSlidePositionKey == com.example.data.AdSlidePosition.CTA_ENDING.key
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) CyanPrimary.copy(alpha = 0.14f) else StudioBg)
                                    .border(
                                        1.dp,
                                        when {
                                            isSelected -> CyanPrimary
                                            isOffer -> CrimsonAccent.copy(alpha = 0.65f)
                                            else -> StudioBorder
                                        },
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { previewSlideIdx = idx }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (isOffer) CrimsonAccent else Color(s.statusPillColorHex),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (isOffer && pricing.isValid) pricing.discountBadge else "#${idx + 1}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.text,
                                        fontSize = 11.5.sp,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${s.speakerLabel} • ${s.transitionStyle.label} • ${"%.1f".format(s.durationMs / 1000f)}s",
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 5: Local Facebook Ad Copy Generator + JSON Manifest + Export
                FbAdSectionCard(
                    stepNumber = "5",
                    title = "Facebook Ad Copy & Export",
                    subtitle = "Template-based local copy (no API) + downloadable JSON manifest + MP4 export",
                    accent = GoldPrimary
                ) {
                    FbAdCopyBlock(
                        label = "Primary Text",
                        value = adCopy.primaryText,
                        onCopy = {
                            clipboard.setText(AnnotatedString(adCopy.primaryText))
                            onShowMessage("Primary Text copied ✓")
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FbAdCopyBlock(
                        label = "Headline",
                        value = adCopy.headline,
                        onCopy = {
                            clipboard.setText(AnnotatedString(adCopy.headline))
                            onShowMessage("Headline copied ✓")
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FbAdCopyBlock(
                        label = "Description • CTA: ${adCopy.ctaLabel}",
                        value = adCopy.description,
                        onCopy = {
                            clipboard.setText(AnnotatedString("${adCopy.description}\nCTA: ${adCopy.ctaLabel}"))
                            onShowMessage("Description & CTA copied ✓")
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val slug = draft.productName.ifBlank { "fb_ad" }
                                    .lowercase()
                                    .replace(Regex("[^a-z0-9]+"), "_")
                                    .trim('_')
                                    .ifBlank { "fb_ad" }
                                jsonSaver.launch("${slug}_manifest.json")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("fb_ad_download_json_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save JSON", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        TextButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(jsonManifest))
                                onShowMessage("JSON manifest copied ✓")
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("fb_ad_copy_json_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy JSON", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (!canGenerate) {
                        Text(
                            text = "Add at least 1 product image and valid Regular/Offer prices to generate your ad video.",
                            fontSize = 11.5.sp,
                            color = CrimsonAccent,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    Button(
                        onClick = {
                            onGenerateAndOpenPreview(generatedSlides, draft.aspectRatio, draft.showSafeZone)
                        },
                        enabled = canGenerate,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanPrimary,
                            contentColor = InkDark
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("fb_ad_generate_preview_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Generate Ad Slides & Open Preview",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            onExportVideo(generatedSlides, draft.aspectRatio, draft.showSafeZone)
                        },
                        enabled = canGenerate,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("fb_ad_export_mp4_button")
                    ) {
                        Icon(Icons.Default.VideoFile, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Send to Export (MP4)",
                            fontWeight = FontWeight.Bold,
                            color = GoldBright,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun FbAdCopyBlock(
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioBg, RoundedCornerShape(12.dp))
            .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = GoldPrimary
            )
            TextButton(
                onClick = onCopy,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy $label", modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Copy", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(
            text = value,
            fontSize = 12.sp,
            color = TextPrimary,
            lineHeight = 17.sp
        )
    }
}
