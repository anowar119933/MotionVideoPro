package com.example.ads

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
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
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button as ComposeButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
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
 * Anchored Adaptive Google AdMob Banner cleanly separated from navigation controls
 * to avoid accidental clicks and comply with AdMob placement policies.
 */
@Composable
fun AdaptiveBannerAd(
    adUnitId: String,
    modifier: Modifier = Modifier
) {
    val sdkReady by AdMobManager.isSdkReady.collectAsState()
    if (!sdkReady) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var adLoaded by remember(adUnitId) { mutableStateOf(false) }

    val adView = remember(adUnitId) {
        val displayMetrics = context.resources.displayMetrics
        val widthDp = (displayMetrics.widthPixels / displayMetrics.density).toInt().coerceAtLeast(320)
        val size = runCatching {
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
        }.getOrDefault(AdSize.BANNER)

        AdView(context).apply {
            this.adUnitId = adUnitId
            setAdSize(size)
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    adLoaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    adLoaded = false
                }
            }
            loadAd(AdRequest.Builder().build())
        }
    }

    DisposableEffect(lifecycleOwner, adView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> runCatching { adView.resume() }
                Lifecycle.Event.ON_PAUSE -> runCatching { adView.pause() }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { adView.destroy() }
        }
    }

    if (adLoaded) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(StudioSurface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(StudioBorder)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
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
 * Policy-compliant dark-themed Google AdMob Native Advanced Ad Card with clear "Ad" badge.
 */
@Composable
fun NativeStudioAdCard(
    adUnitId: String = AdMobManager.NATIVE_ADVANCED_ID,
    modifier: Modifier = Modifier
) {
    val sdkReady by AdMobManager.isSdkReady.collectAsState()
    if (!sdkReady) return

    val context = LocalContext.current
    var loadedAd by remember(adUnitId) { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(adUnitId) {
        var disposed = false
        val adLoader = AdLoader.Builder(context, adUnitId)
            .forNativeAd { nativeAd ->
                if (disposed) {
                    nativeAd.destroy()
                } else {
                    loadedAd?.destroy()
                    loadedAd = nativeAd
                }
            }
            .withNativeAdOptions(
                NativeAdOptions.Builder()
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .build()
            )
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    if (!disposed) loadedAd = null
                }
            })
            .build()

        runCatching { adLoader.loadAd(AdRequest.Builder().build()) }

        onDispose {
            disposed = true
            loadedAd?.destroy()
            loadedAd = null
        }
    }

    val nativeAd = loadedAd ?: return
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("native_ad_card")
    ) {
        AndroidView(
            factory = { ctx -> createNativeAdView(ctx) },
            update = { adView -> bindNativeAdView(adView, nativeAd) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        )
    }
}

private fun dp(context: Context, value: Int): Int =
    (value * context.resources.displayMetrics.density).toInt()

private fun createNativeAdView(context: Context): NativeAdView {
    val adView = NativeAdView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val root = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    // Header Row: Icon + Title/Ad badge + Body
    val headerRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val iconView = ImageView(context).apply {
        id = android.R.id.icon
        layoutParams = LinearLayout.LayoutParams(dp(context, 46), dp(context, 46)).apply {
            rightMargin = dp(context, 10)
        }
        scaleType = ImageView.ScaleType.CENTER_CROP
    }
    headerRow.addView(iconView)

    val textCol = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }

    val badgeAndTitle = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val adBadge = TextView(context).apply {
        text = "Ad"
        textSize = 10f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(AndroidColor.parseColor("#08111F"))
        setPadding(dp(context, 6), dp(context, 2), dp(context, 6), dp(context, 2))
        background = GradientDrawable().apply {
            setColor(AndroidColor.parseColor("#FBBF24"))
            cornerRadius = dp(context, 6).toFloat()
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            rightMargin = dp(context, 6)
        }
    }
    badgeAndTitle.addView(adBadge)

    val headlineView = TextView(context).apply {
        id = android.R.id.title
        textSize = 14f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(AndroidColor.parseColor("#F8FAFC"))
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }
    badgeAndTitle.addView(headlineView)
    textCol.addView(badgeAndTitle)

    val bodyView = TextView(context).apply {
        id = android.R.id.text1
        textSize = 12f
        setTextColor(AndroidColor.parseColor("#94A3B8"))
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(context, 2)
        }
    }
    textCol.addView(bodyView)
    headerRow.addView(textCol)
    root.addView(headerRow)

    // MediaView for high-eCPM video/image native creatives
    val mediaView = MediaView(context).apply {
        id = android.R.id.primary
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(context, 148)
        ).apply {
            topMargin = dp(context, 8)
            bottomMargin = dp(context, 8)
        }
    }
    root.addView(mediaView)

    // CTA Button (48dp touch height for accessibility & compliance)
    val ctaButton = Button(context).apply {
        id = android.R.id.button1
        textSize = 13f
        typeface = Typeface.DEFAULT_BOLD
        isAllCaps = false
        setTextColor(AndroidColor.parseColor("#08111F"))
        background = GradientDrawable().apply {
            setColor(AndroidColor.parseColor("#22D3EE"))
            cornerRadius = dp(context, 12).toFloat()
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(context, 48)
        )
    }
    root.addView(ctaButton)

    adView.addView(root)
    adView.iconView = iconView
    adView.headlineView = headlineView
    adView.bodyView = bodyView
    adView.mediaView = mediaView
    adView.callToActionView = ctaButton
    return adView
}

private fun bindNativeAdView(adView: NativeAdView, nativeAd: NativeAd) {
    (adView.headlineView as? TextView)?.text = nativeAd.headline ?: ""
    val bodyText = nativeAd.body
    (adView.bodyView as? TextView)?.apply {
        text = bodyText ?: ""
        visibility = if (bodyText.isNullOrBlank()) android.view.View.GONE else android.view.View.VISIBLE
    }
    val iconDrawable = nativeAd.icon?.drawable
    (adView.iconView as? ImageView)?.apply {
        setImageDrawable(iconDrawable)
        visibility = if (iconDrawable == null) android.view.View.GONE else android.view.View.VISIBLE
    }
    val ctaText = nativeAd.callToAction
    (adView.callToActionView as? Button)?.apply {
        text = ctaText ?: "বিস্তারিত দেখুন"
        visibility = if (ctaText.isNullOrBlank()) android.view.View.GONE else android.view.View.VISIBLE
    }
    adView.mediaView?.setMediaContent(nativeAd.mediaContent)
    adView.setNativeAd(nativeAd)
}

/**
 * Optional, high-eCPM Rewarded Video Boost card encouraging voluntary ad views.
 */
@Composable
fun RewardedBoostCard(
    onWatchRewarded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rewardedReady by AdMobManager.rewardedReady.collectAsState()
    if (!rewardedReady) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GoldPrimary.copy(alpha = 0.12f))
            .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.WorkspacePremium,
            contentDescription = null,
            tint = GoldPrimary,
            modifier = Modifier.size(26.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "বোনাস টার্বো বুস্ট (ঐচ্ছিক)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = GoldPrimary
            )
            Text(
                text = "ছোট ভিডিও বিজ্ঞাপন দেখে অ্যাপটিকে সাপোর্ট করুন",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        ComposeButton(
            onClick = onWatchRewarded,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldPrimary,
                contentColor = InkDark
            ),
            modifier = Modifier
                .height(48.dp)
                .testTag("watch_rewarded_ad_button")
        ) {
            Icon(
                imageVector = Icons.Default.PlayCircle,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("দেখুন", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
        }
    }
}
