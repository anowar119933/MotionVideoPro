package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.AspectRatioMode
import com.example.data.AudioTrackInfo
import com.example.data.FbAdImageItem
import com.example.data.FbAdPricingResult
import com.example.data.FbAdStudioDraft
import com.example.data.OfflineFbAdDirectorEngine
import com.example.data.OnlinePromoCategory
import com.example.data.PromoAssetManager
import com.example.data.PromoTrustBadge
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

/**
 * Preview-only Facebook / Reels / Feed safe-zone guide overlay.
 * Never rendered into exported MP4 frames.
 */
@Composable
fun FbSafeZoneOverlay(
    aspectRatio: AspectRatioMode,
    modifier: Modifier = Modifier
) {
    val dash = remember { PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f) }
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (aspectRatio) {
                AspectRatioMode.PORTRAIT_9_16 -> {
                    // Reels / Stories unsafe top (14%), bottom (35%), right icons (14%)
                    val topUnsafe = h * 0.14f
                    val bottomUnsafe = h * 0.35f
                    val rightUnsafe = w * 0.14f
                    drawRect(Color(0x38EF4444), Offset.Zero, Size(w, topUnsafe))
                    drawRect(Color(0x45EF4444), Offset(0f, h - bottomUnsafe), Size(w, bottomUnsafe))
                    drawRect(Color(0x30EF4444), Offset(w - rightUnsafe, topUnsafe), Size(rightUnsafe, h - topUnsafe - bottomUnsafe))
                    drawRect(
                        color = Color(0xCC22D3EE),
                        topLeft = Offset(w * 0.04f, topUnsafe),
                        size = Size(w - rightUnsafe - w * 0.06f, h - topUnsafe - bottomUnsafe),
                        style = Stroke(width = 2.5f, pathEffect = dash)
                    )
                }
                AspectRatioMode.INSTAGRAM_4_5 -> {
                    val mx = w * 0.06f
                    val my = h * 0.06f
                    val bottomBar = h * 0.14f
                    drawRect(Color(0x32F5B942), Offset(0f, h - bottomBar), Size(w, bottomBar))
                    drawRect(
                        color = Color(0xCC22D3EE),
                        topLeft = Offset(mx, my),
                        size = Size(w - mx * 2f, h - my - bottomBar),
                        style = Stroke(width = 2.5f, pathEffect = dash)
                    )
                }
                else -> {
                    val mx = w * 0.06f
                    val my = h * 0.06f
                    drawRect(
                        color = Color(0xCC22D3EE),
                        topLeft = Offset(mx, my),
                        size = Size(w - mx * 2f, h - my * 2f),
                        style = Stroke(width = 2.5f, pathEffect = dash)
                    )
                }
            }
        }
        Surface(
            color = InkDark.copy(alpha = 0.78f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
        ) {
            val label = when (aspectRatio) {
                AspectRatioMode.PORTRAIT_9_16 -> "SAFE ZONE • 9:16 Reels/Stories"
                AspectRatioMode.INSTAGRAM_4_5 -> "SAFE ZONE • 4:5 Feed"
                AspectRatioMode.FACEBOOK_1_1 -> "SAFE ZONE • 1:1 Square"
                AspectRatioMode.LANDSCAPE_16_9 -> "SAFE ZONE • 16:9"
            }
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = CyanPrimary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
internal fun FbAdSectionCard(
    stepNumber: String,
    title: String,
    subtitle: String,
    accent: Color = CyanPrimary,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurface, RoundedCornerShape(18.dp))
            .border(1.dp, StudioBorder, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(accent.copy(alpha = 0.18f), CircleShape)
                    .border(1.dp, accent.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
internal fun FbAdImagesReorderSection(
    mappedImages: List<FbAdImageItem>,
    imageVersion: Int,
    onAddImagesClick: () -> Unit,
    onMoveImage: (fromIndex: Int, toIndex: Int) -> Unit,
    onRemoveImage: (String) -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val rowStepPx = with(density) { 84.dp.toPx() }

    FbAdSectionCard(
        stepNumber = "1",
        title = "Product Images (1–6)",
        subtitle = "Upload 1 to 6 photos • Long-press drag or use arrows to reorder",
        accent = CyanPrimary
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = onAddImagesClick,
                enabled = mappedImages.size < OfflineFbAdDirectorEngine.MAX_IMAGES,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanPrimary,
                    contentColor = InkDark
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("fb_ad_upload_images_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AddPhotoAlternate,
                    contentDescription = "Add product images",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (mappedImages.isEmpty()) "Add 1–6 Images"
                    else "Add More (${mappedImages.size}/6)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            Text(
                text = if (mappedImages.isEmpty()) "Min 1 required" else "${mappedImages.size} / 6 ready",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (mappedImages.isEmpty()) CrimsonAccent else EmeraldAccent
            )
        }

        if (mappedImages.isEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioBg, RoundedCornerShape(12.dp))
                    .border(1.dp, CrimsonAccent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "Please add at least 1 product image (up to 6). Each image maps automatically to: Hook, Feature, Proof, Demo, Trust, Offer.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        } else {
            Spacer(modifier = Modifier.height(12.dp))
            var draggingId by remember { mutableStateOf<String?>(null) }
            var dragOffsetY by remember { mutableFloatStateOf(0f) }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                mappedImages.forEachIndexed { idx, item ->
                    val bmp = remember(item.id, imageVersion) {
                        PromoAssetManager.getFbAdBitmap(context, item.id)
                    }
                    val isDragging = draggingId == item.id
                    val slotColor = Color(item.sceneSlot.badgeColorHex)
                    Row(
                        modifier = Modifier
                            .zIndex(if (isDragging) 1f else 0f)
                            .offset {
                                IntOffset(0, if (isDragging) dragOffsetY.roundToInt() else 0)
                            }
                            .fillMaxWidth()
                            .background(
                                if (isDragging) StudioSurfaceElevated else StudioBg,
                                RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = if (isDragging) 1.5.dp else 1.dp,
                                color = if (isDragging) CyanPrimary else StudioBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .pointerInput(item.id, mappedImages.size) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingId = item.id
                                        dragOffsetY = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffsetY += dragAmount.y
                                        val curIndex = mappedImages.indexOfFirst { it.id == item.id }
                                        if (curIndex >= 0 && dragOffsetY > rowStepPx * 0.65f && curIndex < mappedImages.lastIndex) {
                                            onMoveImage(curIndex, curIndex + 1)
                                            dragOffsetY -= rowStepPx
                                        } else if (curIndex > 0 && dragOffsetY < -rowStepPx * 0.65f) {
                                            onMoveImage(curIndex, curIndex - 1)
                                            dragOffsetY += rowStepPx
                                        }
                                    },
                                    onDragEnd = {
                                        draggingId = null
                                        dragOffsetY = 0f
                                    },
                                    onDragCancel = {
                                        draggingId = null
                                        dragOffsetY = 0f
                                    }
                                )
                            }
                            .padding(start = 6.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DragIndicator,
                            contentDescription = "Drag to reorder image ${idx + 1}",
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(StudioSurfaceElevated)
                                .border(1.dp, slotColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null && !bmp.isRecycled) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Product image ${idx + 1} for ${item.sceneSlot.label}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text("#${idx + 1}", color = TextMuted, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = slotColor.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "${idx + 1}. ${item.sceneSlot.label} (${item.sceneSlot.labelBn})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = slotColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Role: ${item.sceneSlot.roleLabel} • ${item.sceneSlot.cameraMode.labelBn}",
                                fontSize = 10.5.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { if (idx > 0) onMoveImage(idx, idx - 1) },
                            enabled = idx > 0
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Move image ${idx + 1} earlier",
                                tint = if (idx > 0) CyanPrimary else TextMuted.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { if (idx < mappedImages.lastIndex) onMoveImage(idx, idx + 1) },
                            enabled = idx < mappedImages.lastIndex
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Move image ${idx + 1} later",
                                tint = if (idx < mappedImages.lastIndex) CyanPrimary else TextMuted.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onRemoveImage(item.id) },
                            modifier = Modifier.testTag("fb_ad_remove_image_$idx")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove image ${idx + 1}",
                                tint = CrimsonAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun FbAdPricingDetailsSection(
    draft: FbAdStudioDraft,
    pricing: FbAdPricingResult,
    onUpdateDraft: ((FbAdStudioDraft) -> FbAdStudioDraft) -> Unit
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyanPrimary,
        unfocusedBorderColor = StudioBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = CyanPrimary,
        unfocusedLabelColor = TextSecondary,
        cursorColor = CyanPrimary
    )

    FbAdSectionCard(
        stepNumber = "2",
        title = "Pricing, Auto Discount % & Details",
        subtitle = "Auto-calculates XX% OFF and syncs to the Offer slide, CTA & ad copy",
        accent = GoldPrimary
    ) {
        OutlinedTextField(
            value = draft.productName,
            onValueChange = { v -> onUpdateDraft { it.copy(productName = v) } },
            label = { Text("Product Name") },
            placeholder = { Text("e.g., Smart Watch Pro X") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("fb_ad_product_name_input")
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Regular & Offer Price Row (BDT)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = draft.regularPriceText,
                onValueChange = { v -> onUpdateDraft { it.copy(regularPriceText = v) } },
                label = { Text("Regular Price (৳)") },
                placeholder = { Text("2500") },
                singleLine = true,
                isError = pricing.regularError != null && draft.regularPriceText.isNotEmpty(),
                supportingText = {
                    val err = pricing.regularError
                    if (err != null && draft.regularPriceText.isNotEmpty()) {
                        Text(err, color = CrimsonAccent, fontSize = 10.5.sp)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = fieldColors,
                modifier = Modifier
                    .weight(1f)
                    .testTag("fb_ad_regular_price_input")
            )
            OutlinedTextField(
                value = draft.offerPriceText,
                onValueChange = { v -> onUpdateDraft { it.copy(offerPriceText = v) } },
                label = { Text("Offer Price (৳)") },
                placeholder = { Text("1750") },
                singleLine = true,
                isError = pricing.offerError != null && draft.offerPriceText.isNotEmpty(),
                supportingText = {
                    val err = pricing.offerError
                    if (err != null && draft.offerPriceText.isNotEmpty()) {
                        Text(err, color = CrimsonAccent, fontSize = 10.5.sp)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = fieldColors,
                modifier = Modifier
                    .weight(1f)
                    .testTag("fb_ad_offer_price_input")
            )
        }

        // Live Auto Discount % Badge Preview
        if (pricing.isValid) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmeraldAccent.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                    .border(1.dp, EmeraldAccent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = pricing.regularDisplay,
                        fontSize = 13.sp,
                        color = CrimsonAccent,
                        textDecoration = TextDecoration.LineThrough,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = pricing.offerDisplay,
                        fontSize = 17.sp,
                        color = EmeraldAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save ${FbAdPricingResult.formatBdt(pricing.savingsAmount)}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
                Surface(
                    color = CrimsonAccent,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.testTag("fb_ad_discount_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalOffer,
                            contentDescription = "Auto calculated discount badge",
                            tint = GoldBright,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = pricing.discountBadge,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                    }
                }
            }
        } else {
            Surface(
                color = StudioBg,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = pricing.offerError ?: pricing.regularError ?: "Enter Regular & Offer price to auto-calculate XX% OFF.",
                    fontSize = 11.5.sp,
                    color = if (draft.regularPriceText.isNotEmpty() || draft.offerPriceText.isNotEmpty()) CrimsonAccent else TextSecondary,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text("Category", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OnlinePromoCategory.entries.forEach { cat ->
                val selected = draft.category == cat
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateDraft { it.copy(category = cat) } },
                    label = { Text(cat.labelBn, fontSize = 11.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                        selectedLabelColor = CyanPrimary
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = draft.featuresText,
            onValueChange = { v -> onUpdateDraft { it.copy(featuresText = v) } },
            label = { Text("Key Features (one per line)") },
            minLines = 2,
            maxLines = 4,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft.whatsapp,
                onValueChange = { v -> onUpdateDraft { it.copy(whatsapp = v) } },
                label = { Text("WhatsApp / Phone") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = draft.ctaText,
                onValueChange = { v -> onUpdateDraft { it.copy(ctaText = v) } },
                label = { Text("CTA Label") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = draft.website,
            onValueChange = { v -> onUpdateDraft { it.copy(website = v) } },
            label = { Text("Website / Page Link") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text("Trust Badges & Presenter", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !draft.femalePresenter,
                onClick = { onUpdateDraft { it.copy(femalePresenter = false) } },
                label = { Text("Male Cast", fontSize = 11.5.sp) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
            FilterChip(
                selected = draft.femalePresenter,
                onClick = { onUpdateDraft { it.copy(femalePresenter = true) } },
                label = { Text("Female Cast", fontSize = 11.5.sp) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
            PromoTrustBadge.entries.forEach { badge ->
                val active = draft.trustBadges.contains(badge)
                FilterChip(
                    selected = active,
                    onClick = {
                        onUpdateDraft { cur ->
                            val next = if (active) cur.trustBadges - badge else cur.trustBadges + badge
                            cur.copy(trustBadges = next)
                        }
                    },
                    label = { Text(badge.labelBn, fontSize = 11.sp) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
    }
}

@Composable
internal fun FbAdScriptAudioSection(
    draft: FbAdStudioDraft,
    audioTrack: AudioTrackInfo?,
    onUpdateDraft: ((FbAdStudioDraft) -> FbAdStudioDraft) -> Unit,
    onPickAudio: () -> Unit,
    onClearAudio: () -> Unit
) {
    val parsedLines = remember(draft.scriptText) {
        OfflineFbAdDirectorEngine.parseScriptDeterministically(draft.scriptText)
    }

    FbAdSectionCard(
        stepNumber = "3",
        title = "Manual Script + Optional Local Audio",
        subtitle = "No AI API • Paste your script (e.g. from Gemini) + optional MP3/WAV/M4A/OGG",
        accent = EmeraldAccent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Parsed: ${parsedLines.size} slide lines",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = CyanPrimary
            )
            TextButton(
                onClick = {
                    val sample = OfflineFbAdDirectorEngine.generateSampleScript(
                        productName = draft.productName,
                        regularRaw = draft.regularPriceText,
                        offerRaw = draft.offerPriceText,
                        featuresText = draft.featuresText,
                        ctaText = draft.ctaText
                    )
                    onUpdateDraft { it.copy(scriptText = sample) }
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("fb_ad_fill_sample_script_button")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Insert Template", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        OutlinedTextField(
            value = draft.scriptText,
            onValueChange = { v -> onUpdateDraft { it.copy(scriptText = v) } },
            label = { Text("Paste Full Audio Script (Offline)") },
            placeholder = { Text("Line breaks or sentences (। . ? !) auto-split into synced slides...") },
            minLines = 4,
            maxLines = 8,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldAccent,
                unfocusedBorderColor = StudioBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("fb_ad_script_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Local Audio Upload & Duration Sync Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onPickAudio,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("fb_ad_pick_audio_button")
            ) {
                Icon(Icons.Default.AudioFile, contentDescription = "Upload local audio", tint = GoldPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (audioTrack != null) {
                        "${audioTrack.fileName} (${formatSec(audioTrack.durationMs)})"
                    } else "Upload Audio (Optional)",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = TextPrimary,
                    fontSize = 12.sp
                )
            }
            if (audioTrack != null) {
                IconButton(onClick = onClearAudio) {
                    Icon(Icons.Default.Close, contentDescription = "Clear audio", tint = CrimsonAccent)
                }
            }
        }

        if (audioTrack == null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Default Slide Duration", fontSize = 12.sp, color = TextSecondary)
                Text("${draft.defaultSlideSeconds}s / slide", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
            }
            Slider(
                value = draft.defaultSlideSeconds.toFloat(),
                onValueChange = { v -> onUpdateDraft { it.copy(defaultSlideSeconds = v.roundToInt().coerceIn(2, 10)) } },
                valueRange = 2f..10f,
                steps = 7,
                colors = SliderDefaults.colors(
                    thumbColor = GoldPrimary,
                    activeTrackColor = GoldPrimary
                )
            )
        } else {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Timing synced proportionally to local audio duration (${formatSec(audioTrack.durationMs)}).",
                fontSize = 11.sp,
                color = EmeraldAccent
            )
        }
    }
}

private fun formatSec(ms: Long): String {
    val total = (ms / 1000L).coerceAtLeast(0L)
    val m = total / 60L
    val s = total % 60L
    return "%d:%02d".format(m, s)
}
