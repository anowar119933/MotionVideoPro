package com.example.ads

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * Anchored adaptive AdMob Banner composable (supports both Banner 1 and Banner 2 unit IDs).
 */
@Composable
fun AdMobBannerBar(
    adUnitId: String = AdMobConfig.BANNER_PRIMARY_ID,
    modifier: Modifier = Modifier
) {
    if (!AdMobConfig.ADS_ENABLED) return
    val context = LocalContext.current
    var hasLoaded by remember(adUnitId) { mutableStateOf(false) }

    val adView = remember(context, adUnitId) {
        val dm = context.resources.displayMetrics
        val adWidthDp = (dm.widthPixels / dm.density).toInt().coerceAtLeast(320)
        AdView(context).apply {
            this.adUnitId = adUnitId
            setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidthDp))
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    hasLoaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    hasLoaded = false
                }
            }
            runCatching { loadAd(AdMobManager.buildAdRequest()) }
        }
    }

    DisposableEffect(adView) {
        onDispose {
            runCatching { adView.destroy() }
        }
    }

    if (hasLoaded) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(StudioSurface)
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

/**
 * Styled Native Advanced Ad card matching the studio's dark-emerald palette.
 * Collapses cleanly when offline or no-fill occurs.
 */
@Composable
fun AdMobNativeAdCard(
    adUnitId: String = AdMobConfig.NATIVE_ADVANCED_ID,
    modifier: Modifier = Modifier
) {
    if (!AdMobConfig.ADS_ENABLED) return
    val context = LocalContext.current
    var nativeAd by remember(adUnitId) { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(context, adUnitId) {
        var activeAd: NativeAd? = null
        val loader = AdLoader.Builder(context, adUnitId)
            .forNativeAd { ad ->
                activeAd?.destroy()
                activeAd = ad
                nativeAd = ad
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    // Collapse quietly on no-fill
                }
            })
            .withNativeAdOptions(
                NativeAdOptions.Builder()
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .build()
            )
            .build()
        runCatching { loader.loadAd(AdMobManager.buildAdRequest()) }
        onDispose {
            activeAd?.destroy()
            activeAd = null
        }
    }

    val loaded = nativeAd ?: return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(StudioSurface)
            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 96.dp),
            factory = { ctx ->
                val dp = ctx.resources.displayMetrics.density
                fun px(v: Int) = (v * dp).toInt()

                val root = NativeAdView(ctx)
                val container = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }

                val header = LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }

                val iconView = ImageView(ctx).apply {
                    layoutParams = LinearLayout.LayoutParams(px(44), px(44)).apply {
                        marginEnd = px(10)
                    }
                    scaleType = ImageView.ScaleType.CENTER_CROP
                }

                val titleCol = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }

                val adBadge = TextView(ctx).apply {
                    text = "Ad"
                    textSize = 10f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(0xFF0A1416.toInt())
                    setPadding(px(6), px(1), px(6), px(1))
                    background = GradientDrawable().apply {
                        setColor(0xFFFACC15.toInt())
                        cornerRadius = px(4).toFloat()
                    }
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = px(2) }
                }

                val headline = TextView(ctx).apply {
                    textSize = 14f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(0xFFF8FAFC.toInt())
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                }

                val body = TextView(ctx).apply {
                    textSize = 12f
                    setTextColor(0xFF94A3B8.toInt())
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                }

                titleCol.addView(adBadge)
                titleCol.addView(headline)
                titleCol.addView(body)
                header.addView(iconView)
                header.addView(titleCol)

                val mediaView = MediaView(ctx).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        px(120)
                    ).apply {
                        topMargin = px(8)
                    }
                }

                val ctaBtn = Button(ctx).apply {
                    isAllCaps = false
                    textSize = 13f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(0xFF081214.toInt())
                    background = GradientDrawable().apply {
                        setColor(0xFF10B981.toInt())
                        cornerRadius = px(10).toFloat()
                    }
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        px(42)
                    ).apply {
                        topMargin = px(8)
                    }
                }

                container.addView(header)
                container.addView(mediaView)
                container.addView(ctaBtn)
                root.addView(container)

                root.iconView = iconView
                root.headlineView = headline
                root.bodyView = body
                root.mediaView = mediaView
                root.callToActionView = ctaBtn
                root
            },
            update = { adView ->
                (adView.headlineView as? TextView)?.text = loaded.headline.orEmpty()
                val bodyView = adView.bodyView as? TextView
                if (loaded.body.isNullOrBlank()) {
                    bodyView?.visibility = android.view.View.GONE
                } else {
                    bodyView?.visibility = android.view.View.VISIBLE
                    bodyView?.text = loaded.body
                }
                val iconView = adView.iconView as? ImageView
                val iconDrawable = loaded.icon?.drawable
                if (iconDrawable != null) {
                    iconView?.visibility = android.view.View.VISIBLE
                    iconView?.setImageDrawable(iconDrawable)
                } else {
                    iconView?.visibility = android.view.View.GONE
                }
                val cta = adView.callToActionView as? Button
                if (loaded.callToAction.isNullOrBlank()) {
                    cta?.visibility = android.view.View.GONE
                } else {
                    cta?.visibility = android.view.View.VISIBLE
                    cta?.text = loaded.callToAction
                }
                adView.mediaView?.mediaContent = loaded.mediaContent
                adView.setNativeAd(loaded)
            }
        )
    }
}
