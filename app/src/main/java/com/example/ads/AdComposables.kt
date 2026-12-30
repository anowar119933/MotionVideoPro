package com.example.ads

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button as ComposeButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * Policy-safe Anchored Adaptive Banner Ad. Gracefully collapses when offline or failed to load.
 */
@Composable
fun AdaptiveBannerAd(
    adUnitId: String,
    modifier: Modifier = Modifier,
    isBottomDocked: Boolean = false
) {
    val context = LocalContext.current
    var adLoaded by remember(adUnitId) { mutableStateOf(false) }

    val adView = remember(context, adUnitId) {
        AdView(context).apply {
            this.adUnitId = adUnitId
            val displayMetrics = context.resources.displayMetrics
            val adWidthDp = (displayMetrics.widthPixels / displayMetrics.density).toInt().coerceAtLeast(320)
            setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidthDp))
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    adLoaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    adLoaded = false
                }
            }
            runCatching { loadAd(AdRequest.Builder().build()) }
        }
    }

    DisposableEffect(adView) {
        onDispose {
            runCatching { adView.destroy() }
        }
    }

    if (adLoaded) {
        Surface(
            color = StudioSurface,
            modifier = modifier
                .fillMaxWidth()
                .then(
                    if (isBottomDocked) {
                        Modifier.border(width = 0.5.dp, color = StudioBorder)
                    } else {
                        Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                    }
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { adView },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Dark-studio Native Advanced Ad Card with mandatory AdMob "Ad" attribution badge,
 * icon, headline, body text, optional MediaView, and distinct CTA button.
 */
@Composable
fun NativeAdvancedAdCard(
    adUnitId: String = AdMobConfig.NATIVE_ADVANCED_ID,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var loadedNativeAd by remember(adUnitId) { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(context, adUnitId) {
        var active = true
        val loader = AdLoader.Builder(context, adUnitId)
            .forNativeAd { nativeAd ->
                if (!active) {
                    nativeAd.destroy()
                    return@forNativeAd
                }
                loadedNativeAd?.destroy()
                loadedNativeAd = nativeAd
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    // Hide silently when offline or unfilled
                }
            })
            .withNativeAdOptions(
                NativeAdOptions.Builder()
                    .setRequestMultipleImages(false)
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .build()
            )
            .build()

        runCatching { loader.loadAd(AdRequest.Builder().build()) }

        onDispose {
            active = false
            loadedNativeAd?.destroy()
            loadedNativeAd = null
        }
    }

    val nativeAd = loadedNativeAd ?: return

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurfaceElevated,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, StudioBorder, RoundedCornerShape(18.dp))
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            factory = { ctx -> buildNativeAdView(ctx) },
            update = { view -> populateNativeAdView(view, nativeAd) }
        )
    }
}

private fun dp(context: Context, value: Int): Int {
    return (value * context.resources.displayMetrics.density).toInt()
}

private fun buildNativeAdView(context: Context): NativeAdView {
    val root = NativeAdView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val container = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    // Header Row: Icon + [Ad badge + Headline + Advertiser]
    val header = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val iconView = ImageView(context).apply {
        id = View.generateViewId()
        scaleType = ImageView.ScaleType.CENTER_CROP
        layoutParams = LinearLayout.LayoutParams(dp(context, 44), dp(context, 44)).apply {
            marginEnd = dp(context, 10)
        }
        background = GradientDrawable().apply {
            cornerRadius = dp(context, 10).toFloat()
            setColor(AndroidColor.parseColor("#1E293B"))
        }
        clipToOutline = true
    }

    val textCol = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }

    val badgeAndHeadline = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val adBadge = TextView(context).apply {
        text = "Ad"
        textSize = 10f
        setTypeface(null, Typeface.BOLD)
        setTextColor(AndroidColor.parseColor("#0A0F1A"))
        background = GradientDrawable().apply {
            cornerRadius = dp(context, 5).toFloat()
            setColor(AndroidColor.parseColor("#F5BE4B"))
        }
        setPadding(dp(context, 5), dp(context, 1), dp(context, 5), dp(context, 1))
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { marginEnd = dp(context, 6) }
    }

    val headlineView = TextView(context).apply {
        id = View.generateViewId()
        textSize = 14f
        setTypeface(null, Typeface.BOLD)
        setTextColor(AndroidColor.WHITE)
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }

    badgeAndHeadline.addView(adBadge)
    badgeAndHeadline.addView(headlineView)

    val advertiserView = TextView(context).apply {
        id = View.generateViewId()
        textSize = 11f
        setTextColor(AndroidColor.parseColor("#94A3B8"))
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }

    textCol.addView(badgeAndHeadline)
    textCol.addView(advertiserView)

    header.addView(iconView)
    header.addView(textCol)
    container.addView(header)

    val bodyView = TextView(context).apply {
        id = View.generateViewId()
        textSize = 12f
        setTextColor(AndroidColor.parseColor("#CBD5E1"))
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(context, 6) }
    }
    container.addView(bodyView)

    val mediaView = MediaView(context).apply {
        id = View.generateViewId()
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(context, 128)
        ).apply { topMargin = dp(context, 8) }
    }
    container.addView(mediaView)

    val ctaButton = Button(context).apply {
        id = View.generateViewId()
        textSize = 13f
        isAllCaps = false
        setTypeface(null, Typeface.BOLD)
        setTextColor(AndroidColor.parseColor("#081018"))
        background = GradientDrawable().apply {
            cornerRadius = dp(context, 12).toFloat()
            setColor(AndroidColor.parseColor("#22D3EE"))
        }
        minimumHeight = dp(context, 44)
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(context, 44)
        ).apply { topMargin = dp(context, 8) }
    }
    container.addView(ctaButton)

    root.addView(container)
    root.iconView = iconView
    root.headlineView = headlineView
    root.advertiserView = advertiserView
    root.bodyView = bodyView
    root.mediaView = mediaView
    root.callToActionView = ctaButton
    return root
}

private fun populateNativeAdView(adView: NativeAdView, nativeAd: NativeAd) {
    val headlineView = adView.headlineView as? TextView
    headlineView?.text = nativeAd.headline.orEmpty()

    val bodyView = adView.bodyView as? TextView
    if (nativeAd.body.isNullOrBlank()) {
        bodyView?.visibility = View.GONE
    } else {
        bodyView?.visibility = View.VISIBLE
        bodyView?.text = nativeAd.body
    }

    val advertiserView = adView.advertiserView as? TextView
    if (nativeAd.advertiser.isNullOrBlank()) {
        advertiserView?.visibility = View.GONE
    } else {
        advertiserView?.visibility = View.VISIBLE
        advertiserView?.text = nativeAd.advertiser
    }

    val iconView = adView.iconView as? ImageView
    val iconDrawable = nativeAd.icon?.drawable
    if (iconDrawable != null) {
        iconView?.setImageDrawable(iconDrawable)
        iconView?.visibility = View.VISIBLE
    } else {
        iconView?.visibility = View.GONE
    }

    val ctaView = adView.callToActionView as? Button
    if (nativeAd.callToAction.isNullOrBlank()) {
        ctaView?.visibility = View.GONE
    } else {
        ctaView?.visibility = View.VISIBLE
        ctaView?.text = nativeAd.callToAction
    }

    val mediaView = adView.mediaView
    val mediaContent = nativeAd.mediaContent
    if (mediaView != null && mediaContent != null && (mediaContent.hasVideoContent() || nativeAd.images.isNotEmpty())) {
        mediaView.visibility = View.VISIBLE
        mediaView.mediaContent = mediaContent
    } else {
        mediaView?.visibility = View.GONE
    }

    adView.setNativeAd(nativeAd)
}

/**
 * Optional Rewarded Video Ad card allowing users to unlock a 2-hour Priority Pass (ad-free exports).
 */
@Composable
fun RewardedSupportCard(
    isPassActive: Boolean,
    remainingMinutes: Int,
    onWatchRewarded: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurfaceElevated,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    if (isPassActive) listOf(EmeraldAccent, CyanPrimary)
                    else listOf(GoldPrimary, CyanPrimary)
                ),
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        (if (isPassActive) EmeraldAccent else GoldPrimary).copy(alpha = 0.16f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPassActive) Icons.Default.CheckCircle else Icons.Default.CardGiftcard,
                    contentDescription = null,
                    tint = if (isPassActive) EmeraldAccent else GoldPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isPassActive) {
                        "প্রায়োরিটি পাস চালু ($remainingMinutes মি. বাকি)"
                    } else {
                        "ফ্রি প্রায়োরিটি এক্সপোর্ট পাস"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = if (isPassActive) {
                        "২ ঘণ্টার মধ্যে এক্সপোর্টে কোনো ফুল-স্ক্রিন বিজ্ঞাপন দেখাবে না।"
                    } else {
                        "ছোট একটি ভিডিও বিজ্ঞাপন দেখে ২ ঘণ্টার ফ্রি পাস নিন ও অ্যাপটি সাপোর্ট করুন।"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )
            }
            ComposeButton(
                onClick = onWatchRewarded,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPassActive) EmeraldAccent else GoldPrimary,
                    contentColor = InkDark
                ),
                modifier = Modifier.testTag("watch_rewarded_ad_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircle,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isPassActive) "+২ ঘণ্টা" else "দেখুন",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

/**
 * Policy-compliant intro prompt shown BEFORE displaying a Rewarded Interstitial Ad prior to export.
 */
@Composable
fun RewardedInterstitialPromptDialog(
    onWatchAndExport: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ফ্রি ভিডিও এক্সপোর্ট",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        },
        text = {
            Text(
                text = "এই অ্যাপটি সবার জন্য সম্পূর্ণ ফ্রি। ভিডিওটি এক্সপোর্ট শুরু করতে একটি ছোট বিজ্ঞাপন দেখুন।",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        },
        confirmButton = {
            ComposeButton(
                onClick = onWatchAndExport,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanPrimary,
                    contentColor = InkDark
                ),
                modifier = Modifier.testTag("confirm_rewarded_interstitial_export")
            ) {
                Text("বিজ্ঞাপন দেখে এক্সপোর্ট", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_rewarded_interstitial_export")
            ) {
                Text("বাতিল", color = TextMuted)
            }
        }
    )
}
