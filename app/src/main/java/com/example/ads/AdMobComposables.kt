package com.example.ads

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * Anchored AdMob banner bar styled seamlessly inside the dark studio chrome.
 * Automatically collapses when SDK is not yet ready or rewarded ad-free boost is active.
 */
@Composable
fun AdMobBannerBar(
    adUnitId: String,
    modifier: Modifier = Modifier
) {
    val isSdkReady by AdMobManager.isSdkReady.collectAsStateWithLifecycle()
    val adFreeUntil by AdMobManager.adFreeUntilMs.collectAsStateWithLifecycle()
    val isAdFree = System.currentTimeMillis() < adFreeUntil

    if (!isSdkReady || isAdFree) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .border(width = 0.5.dp, color = StudioBorder)
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        // Recreate AdView whenever adUnitId changes because AdMob forbids calling setAdUnitId() twice
        key(adUnitId) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                factory = { ctx ->
                    AdView(ctx).apply {
                        this.adUnitId = adUnitId
                        setAdSize(AdSize.BANNER)
                        adListener = object : AdListener() {
                            override fun onAdFailedToLoad(error: LoadAdError) {
                                // Keep layout resilient if network is offline
                            }
                        }
                        runCatching {
                            loadAd(AdRequest.Builder().build())
                        }
                    }
                },
                onRelease = { view ->
                    runCatching { view.destroy() }
                }
            )
        }
    }
}

/**
 * Dark-theme Native Advanced Ad card with an explicit "Ad" badge per Google Play / AdMob policy.
 * Loads asynchronously and disposes native ad resources cleanly when scrolled away/removed.
 */
@Composable
fun AdMobNativeAdCard(
    modifier: Modifier = Modifier,
    adUnitId: String = AdMobManager.NATIVE_ID
) {
    val isSdkReady by AdMobManager.isSdkReady.collectAsStateWithLifecycle()
    val adFreeUntil by AdMobManager.adFreeUntilMs.collectAsStateWithLifecycle()
    val isAdFree = System.currentTimeMillis() < adFreeUntil

    if (!isSdkReady || isAdFree) return

    val context = LocalContext.current
    var loadedAd by remember(adUnitId) { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(adUnitId) {
        var isDisposed = false
        val loader = runCatching {
            AdLoader.Builder(context, adUnitId)
                .forNativeAd { nativeAd ->
                    if (isDisposed) {
                        runCatching { nativeAd.destroy() }
                        return@forNativeAd
                    }
                    runCatching { loadedAd?.destroy() }
                    loadedAd = nativeAd
                }
                .withAdListener(object : AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        // Fail silently without leaving a broken empty card
                    }
                })
                .withNativeAdOptions(
                    NativeAdOptions.Builder()
                        .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                        .build()
                )
                .build()
        }.getOrNull()

        runCatching {
            loader?.loadAd(AdRequest.Builder().build())
        }

        onDispose {
            isDisposed = true
            runCatching { loadedAd?.destroy() }
            loadedAd = null
        }
    }

    val nativeAd = loadedAd ?: return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(StudioSurface)
            .border(1.dp, StudioBorder, RoundedCornerShape(18.dp))
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { ctx -> buildDarkNativeAdView(ctx) },
            update = { adView -> bindDarkNativeAd(adView, nativeAd) }
        )
    }
}

private fun dpToPx(context: android.content.Context, dp: Float): Int {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        dp,
        context.resources.displayMetrics
    ).toInt()
}

private fun buildDarkNativeAdView(context: android.content.Context): NativeAdView {
    val pad = dpToPx(context, 14f)
    val nativeAdView = NativeAdView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val rootCol = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(pad, pad, pad, pad)
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    // Header row: Ad badge + icon + headline/advertiser
    val headerRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val iconView = ImageView(context).apply {
        id = View.generateViewId()
        val size = dpToPx(context, 44f)
        layoutParams = LinearLayout.LayoutParams(size, size).apply {
            marginEnd = dpToPx(context, 10f)
        }
        scaleType = ImageView.ScaleType.CENTER_CROP
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#172236"))
            cornerRadius = dpToPx(context, 10f).toFloat()
        }
        clipToOutline = true
    }

    val textCol = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }

    val badgeAndTitleRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val adBadge = TextView(context).apply {
        text = "Ad"
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(Color.parseColor("#0B1221"))
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#F5B942"))
            cornerRadius = dpToPx(context, 4f).toFloat()
        }
        setPadding(dpToPx(context, 5f), dpToPx(context, 1f), dpToPx(context, 5f), dpToPx(context, 1f))
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            marginEnd = dpToPx(context, 6f)
        }
    }

    val headlineView = TextView(context).apply {
        id = View.generateViewId()
        setTextColor(Color.parseColor("#F8FAFC"))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        setTypeface(typeface, Typeface.BOLD)
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }

    badgeAndTitleRow.addView(adBadge)
    badgeAndTitleRow.addView(headlineView)

    val advertiserView = TextView(context).apply {
        id = View.generateViewId()
        setTextColor(Color.parseColor("#94A3B8"))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }

    textCol.addView(badgeAndTitleRow)
    textCol.addView(advertiserView)

    headerRow.addView(iconView)
    headerRow.addView(textCol)

    val bodyView = TextView(context).apply {
        id = View.generateViewId()
        setTextColor(Color.parseColor("#CBD5E1"))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dpToPx(context, 8f)
            bottomMargin = dpToPx(context, 10f)
        }
    }

    val ctaButton = Button(context).apply {
        id = View.generateViewId()
        isAllCaps = false
        setTextColor(Color.parseColor("#0B1221"))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        setTypeface(typeface, Typeface.BOLD)
        minimumHeight = dpToPx(context, 48f)
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#22D3EE"))
            cornerRadius = dpToPx(context, 12f).toFloat()
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dpToPx(context, 48f)
        )
    }

    rootCol.addView(headerRow)
    rootCol.addView(bodyView)
    rootCol.addView(ctaButton)
    nativeAdView.addView(rootCol)

    nativeAdView.iconView = iconView
    nativeAdView.headlineView = headlineView
    nativeAdView.advertiserView = advertiserView
    nativeAdView.bodyView = bodyView
    nativeAdView.callToActionView = ctaButton

    return nativeAdView
}

private fun bindDarkNativeAd(adView: NativeAdView, nativeAd: NativeAd) {
    (adView.headlineView as? TextView)?.text = nativeAd.headline

    val iconView = adView.iconView as? ImageView
    if (nativeAd.icon?.drawable != null) {
        iconView?.setImageDrawable(nativeAd.icon?.drawable)
        iconView?.visibility = View.VISIBLE
    } else {
        iconView?.visibility = View.GONE
    }

    val advertiserView = adView.advertiserView as? TextView
    if (!nativeAd.advertiser.isNullOrBlank()) {
        advertiserView?.text = nativeAd.advertiser
        advertiserView?.visibility = View.VISIBLE
    } else {
        advertiserView?.visibility = View.GONE
    }

    val bodyView = adView.bodyView as? TextView
    if (!nativeAd.body.isNullOrBlank()) {
        bodyView?.text = nativeAd.body
        bodyView?.visibility = View.VISIBLE
    } else {
        bodyView?.visibility = View.GONE
    }

    val ctaButton = adView.callToActionView as? Button
    if (!nativeAd.callToAction.isNullOrBlank()) {
        ctaButton?.text = nativeAd.callToAction
        ctaButton?.visibility = View.VISIBLE
    } else {
        ctaButton?.visibility = View.GONE
    }

    adView.setNativeAd(nativeAd)
}
