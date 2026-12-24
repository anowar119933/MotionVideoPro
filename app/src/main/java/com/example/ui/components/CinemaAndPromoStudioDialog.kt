package com.example.ui.components

import android.graphics.Color as AndroidColor
import android.graphics.Paint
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalOffer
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.CinemaCameraMode
import com.example.data.MotionSlide
import com.example.data.PromoOfferType
import com.example.data.PromoProductType
import com.example.data.PromoShowcaseSpec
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

/**
 * Interactive Dark Studio dialog for:
 * 1) Cinema Camera Zoom & 2.39:1 Anamorphic Letterbox controls (with live preview)
 * 2) Commercial Product Promotion & Offer Showcase Builder (with live animated preview)
 */
@Composable
fun CinemaAndPromoStudioDialog(
    activeSlide: MotionSlide?,
    onApplySlideUpdate: (MotionSlide) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val bengaliTypeface = remember(context) {
        runCatching { ResourcesCompat.getFont(context, R.font.hind_siliguri) }.getOrNull()
            ?: Typeface.DEFAULT_BOLD
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCameraMode by remember {
        mutableStateOf(CinemaCameraMode.fromKey(activeSlide?.cinemaModeKey.orEmpty()))
    }
    var letterboxEnabled by remember { mutableStateOf(activeSlide?.cinemaLetterbox ?: false) }

    var promoEnabled by remember { mutableStateOf(activeSlide?.promoEnabled ?: false) }
    var selectedProduct by remember {
        mutableStateOf(PromoProductType.fromKey(activeSlide?.promoProductKey.orEmpty()))
    }
    var selectedOffer by remember {
        mutableStateOf(PromoOfferType.fromKey(activeSlide?.promoOfferKey.orEmpty()))
    }
    var promoTitle by remember { mutableStateOf(activeSlide?.promoTitle.orEmpty()) }
    var promoOldPrice by remember { mutableStateOf(activeSlide?.promoOldPrice.orEmpty().ifBlank { "৳১,৫০০" }) }
    var promoNewPrice by remember { mutableStateOf(activeSlide?.promoNewPrice.orEmpty().ifBlank { "৳৭৫০" }) }
    var promoDiscountLabel by remember { mutableStateOf(activeSlide?.promoDiscountLabel.orEmpty()) }

    val transition = rememberInfiniteTransition(label = "cinema_promo_preview")
    val animTime by transition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(60_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "anim_t"
    )
    val previewProgress = (animTime % 4.0f) / 4.0f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StudioSurface,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 760.dp)
                .border(1.5.dp, StudioBorder, RoundedCornerShape(24.dp))
                .testTag("cinema_promo_studio_dialog")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "সিনেমা ক্যামেরা ও প্রোডাক্ট অফার",
                            color = TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "জুম, প্যান, লেটারবক্স এবং প্রোডাক্ট প্রমোশন ও অফার",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cinema_promo_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2 Tab Pills (minimum 48dp touch height)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurfaceElevated, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Triple(0, "সিনেমা ক্যামেরা", Icons.Default.Videocam) to "tab_cinema_camera",
                        Triple(1, "প্রোডাক্ট ও অফার", Icons.Default.LocalOffer) to "tab_product_offer"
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
                                .padding(horizontal = 8.dp)
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (isSelected) InkDark else TextSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) InkDark else TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (selectedTab == 0) {
                        // Live Cinema Camera Preview Canvas
                        val previewSlide = (activeSlide ?: MotionSlide(index = 0, text = "সিনেমা দৃশ্য", startMs = 0, endMs = 4000))
                            .copy(cinemaModeKey = selectedCameraMode.key, cinemaLetterbox = letterboxEnabled)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF0F172A))
                                .border(1.dp, CyanPrimary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxWidth().height(190.dp)) {
                                drawIntoCanvas { c ->
                                    val nc = c.nativeCanvas
                                    val w = size.width
                                    val h = size.height
                                    nc.save()
                                    val clipPaint = Paint(Paint.ANTI_ALIAS_FLAG)
                                    CinematicCameraEngine.applyCameraTransform(nc, w, h, previewSlide, previewProgress, animTime)

                                    // Warm scenic background for preview
                                    clipPaint.color = AndroidColor.rgb(21, 39, 68)
                                    nc.drawRect(0f, 0f, w, h, clipPaint)
                                    clipPaint.color = AndroidColor.rgb(34, 87, 62)
                                    nc.drawRect(0f, h * 0.68f, w, h, clipPaint)

                                    // Two large articulated actors demonstrating natural turn-taking
                                    val actorH = h * 0.72f
                                    val floorY = h * 0.88f
                                    val leftTurn = ((animTime / 3.0f).toInt() % 2 == 0)
                                    FullBodyCharacterRig.drawFullBody(
                                        nc, FullBodyCharacterRig.findById("father"),
                                        w * 0.34f, floorY - actorH * 0.46f, actorH, animTime,
                                        if (leftTurn) 0.55f else 0.1f,
                                        CharacterExpression.EXPLAINING,
                                        isWalking = selectedCameraMode == CinemaCameraMode.WALK_TRACKING_SHOT,
                                        isSpeaking = leftTurn,
                                        pose = if (selectedCameraMode == CinemaCameraMode.WALK_TRACKING_SHOT) CharacterPose.WALKING else CharacterPose.STANDING
                                    )
                                    nc.save()
                                    nc.scale(-1f, 1f, w * 0.66f, floorY - actorH * 0.46f)
                                    FullBodyCharacterRig.drawFullBody(
                                        nc, FullBodyCharacterRig.findById("youth"),
                                        w * 0.66f, floorY - actorH * 0.46f, actorH, animTime + 0.7f,
                                        if (!leftTurn) 0.55f else 0.1f,
                                        CharacterExpression.HAPPY,
                                        isWalking = false,
                                        isSpeaking = !leftTurn,
                                        pose = CharacterPose.STANDING
                                    )
                                    nc.restore()
                                    nc.restore() // End camera transform

                                    CinematicCameraEngine.drawCinemaOverlay(nc, w, h, letterboxEnabled, dramaIntensity = 0.34f)
                                    nc.restore()
                                }
                            }
                        }

                        // Letterbox Toggle Row
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StudioSurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("2.39:1 লেটারবক্স (Cinema Bars)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("উপরে ও নিচে সিনেমাটিক কালো বার যোগ করুন", color = TextMuted, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = letterboxEnabled,
                                    onCheckedChange = { letterboxEnabled = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = InkDark, checkedTrackColor = GoldPrimary),
                                    modifier = Modifier.testTag("cinema_letterbox_switch")
                                )
                            }
                        }

                        Text("ক্যামেরা মুভমেন্ট ও জুম মোড", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        CinemaCameraMode.entries.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { mode ->
                                    val selected = selectedCameraMode == mode
                                    Surface(
                                        onClick = { selectedCameraMode = mode },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) CyanPrimary.copy(alpha = 0.18f) else StudioSurfaceElevated,
                                        border = BorderStroke(1.dp, if (selected) CyanPrimary else StudioBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("cinema_mode_${mode.key}")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = mode.labelBn,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) CyanPrimary else TextPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    } else {
                        // === TAB 2: PRODUCT PROMOTION & OFFER SYSTEM ===
                        val liveSpec = PromoShowcaseSpec(
                            productType = selectedProduct,
                            offerType = selectedOffer,
                            titleBn = promoTitle.ifBlank { selectedProduct.labelBn },
                            oldPriceBn = promoOldPrice.ifBlank { "৳১,৫০০" },
                            newPriceBn = promoNewPrice.ifBlank { "৳৭৫০" },
                            badgeTextBn = promoDiscountLabel.ifBlank { selectedOffer.defaultBadgeBn }
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(205.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF0F172A))
                                .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxWidth().height(205.dp)) {
                                drawIntoCanvas { c ->
                                    ProductPromoRenderer.drawPromoScene(
                                        canvas = c.nativeCanvas,
                                        zone = RectF(0f, 0f, size.width, size.height),
                                        spec = liveSpec,
                                        tf = bengaliTypeface,
                                        progress = previewProgress,
                                        t = animTime,
                                        beat = 0.45f,
                                        presenterRoleId = activeSlide?.characterRoleId?.ifBlank { "youth" } ?: "youth",
                                        showPresenter = true
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StudioSurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("প্রোডাক্ট প্রমোশন দৃশ্য চালু করুন", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("এই স্লাইডে স্পটলাইট প্রোডাক্ট ও অফার দেখাবে", color = TextMuted, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = promoEnabled,
                                    onCheckedChange = { promoEnabled = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = InkDark, checkedTrackColor = GoldPrimary),
                                    modifier = Modifier.testTag("promo_enable_switch")
                                )
                            }
                        }

                        Text("প্রোডাক্টের ধরন", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PromoProductType.entries.forEach { prod ->
                                val selected = selectedProduct == prod
                                Surface(
                                    onClick = {
                                        selectedProduct = prod
                                        promoEnabled = true
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) CyanPrimary.copy(alpha = 0.18f) else StudioSurfaceElevated,
                                    border = BorderStroke(1.dp, if (selected) CyanPrimary else StudioBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("promo_product_${prod.key}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = prod.labelBn,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) CyanPrimary else TextPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Text("অফারের ধরন", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PromoOfferType.entries.forEach { offer ->
                                val selected = selectedOffer == offer
                                Surface(
                                    onClick = {
                                        selectedOffer = offer
                                        promoEnabled = true
                                        if (promoDiscountLabel.isBlank()) {
                                            promoDiscountLabel = offer.defaultBadgeBn
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) GoldPrimary.copy(alpha = 0.2f) else StudioSurfaceElevated,
                                    border = BorderStroke(1.dp, if (selected) GoldPrimary else StudioBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("promo_offer_${offer.key}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = offer.labelBn,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) GoldPrimary else TextPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        val fieldColors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = StudioBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = CyanPrimary,
                            unfocusedLabelColor = TextSecondary
                        )

                        OutlinedTextField(
                            value = promoTitle,
                            onValueChange = { promoTitle = it },
                            label = { Text("প্রোডাক্টের নাম") },
                            placeholder = { Text(selectedProduct.labelBn, color = TextMuted) },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("promo_title_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = promoOldPrice,
                                onValueChange = { promoOldPrice = it },
                                label = { Text("পূর্বের দাম") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.weight(1f).testTag("promo_old_price_input")
                            )
                            OutlinedTextField(
                                value = promoNewPrice,
                                onValueChange = { promoNewPrice = it },
                                label = { Text("অফার দাম") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.weight(1f).testTag("promo_new_price_input")
                            )
                        }

                        OutlinedTextField(
                            value = promoDiscountLabel,
                            onValueChange = { promoDiscountLabel = it },
                            label = { Text("ডিসকাউন্ট ব্যাজ টেক্সট") },
                            placeholder = { Text(selectedOffer.defaultBadgeBn, color = TextMuted) },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("promo_discount_badge_input")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Footer action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (activeSlide != null) {
                                onApplySlideUpdate(
                                    activeSlide.copy(
                                        cinemaModeKey = CinemaCameraMode.AUTO.key,
                                        cinemaLetterbox = false,
                                        promoEnabled = false,
                                        promoProductKey = "",
                                        promoOfferKey = "",
                                        promoTitle = "",
                                        promoOldPrice = "",
                                        promoNewPrice = "",
                                        promoDiscountLabel = ""
                                    )
                                )
                            }
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cinema_promo_reset_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StudioBorder)
                    ) {
                        Text("অটো / বন্ধ", color = TextSecondary, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            if (activeSlide != null) {
                                onApplySlideUpdate(
                                    activeSlide.copy(
                                        cinemaModeKey = selectedCameraMode.key,
                                        cinemaLetterbox = letterboxEnabled,
                                        promoEnabled = promoEnabled,
                                        promoProductKey = if (promoEnabled) selectedProduct.key else "",
                                        promoOfferKey = if (promoEnabled) selectedOffer.key else "",
                                        promoTitle = promoTitle.trim(),
                                        promoOldPrice = promoOldPrice.trim(),
                                        promoNewPrice = promoNewPrice.trim(),
                                        promoDiscountLabel = promoDiscountLabel.trim()
                                    )
                                )
                            }
                            onDismiss()
                        },
                        enabled = activeSlide != null,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("cinema_promo_apply_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = InkDark)
                    ) {
                        Text("এই স্লাইডে যোগ করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
