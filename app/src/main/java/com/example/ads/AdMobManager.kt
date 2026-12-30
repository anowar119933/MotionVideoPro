package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Manages initialization, preloading, cooldowns, and graceful fallbacks for all
 * AdMob full-screen formats (App Open, Interstitial, Rewarded, Rewarded Interstitial).
 */
object AdMobManager {
    private const val TAG = "AdMobManager"

    private val initialized = AtomicBoolean(false)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var appOpenAd: AppOpenAd? = null
    private var isLoadingAppOpen = false
    private var lastAppOpenShownMs = 0L
    private var appOpenShownThisSession = false

    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial = false
    private var lastInterstitialShownMs = 0L

    private var rewardedAd: RewardedAd? = null
    private var isLoadingRewarded = false

    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var isLoadingRewardedInterstitial = false

    private var isShowingFullScreenAd = false

    fun initialize(context: Context, activityForLaunchAd: Activity? = null) {
        if (!AdMobConfig.ADS_ENABLED) return
        val appContext = context.applicationContext
        if (initialized.compareAndSet(false, true)) {
            runCatching {
                MobileAds.initialize(appContext) {
                    mainHandler.post {
                        preloadAll(appContext, activityForLaunchAd)
                    }
                }
            }.onFailure {
                Log.w(TAG, "MobileAds init skipped: ${it.message}")
            }
        } else {
            preloadAll(appContext, null)
        }
    }

    private fun preloadAll(appContext: Context, launchActivity: Activity?) {
        loadAppOpen(appContext, showImmediatelyOnActivity = launchActivity)
        loadInterstitial(appContext)
        loadRewarded(appContext)
        loadRewardedInterstitial(appContext)
    }

    fun buildAdRequest(): AdRequest = AdRequest.Builder().build()

    fun loadAppOpen(context: Context, showImmediatelyOnActivity: Activity? = null) {
        if (!AdMobConfig.ADS_ENABLED || isLoadingAppOpen || appOpenAd != null) return
        isLoadingAppOpen = true
        val appContext = context.applicationContext
        AppOpenAd.load(
            appContext,
            AdMobConfig.APP_OPEN_ID,
            buildAdRequest(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    isLoadingAppOpen = false
                    if (showImmediatelyOnActivity != null && !appOpenShownThisSession && !showImmediatelyOnActivity.isFinishing) {
                        showAppOpenIfAvailable(showImmediatelyOnActivity)
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    appOpenAd = null
                    isLoadingAppOpen = false
                    Log.d(TAG, "AppOpen failed: ${error.message}")
                }
            }
        )
    }

    fun showAppOpenIfAvailable(activity: Activity) {
        if (!AdMobConfig.ADS_ENABLED || isShowingFullScreenAd || activity.isFinishing || activity.isDestroyed) return
        val now = System.currentTimeMillis()
        if (appOpenShownThisSession && now - lastAppOpenShownMs < AdMobConfig.APP_OPEN_COOLDOWN_MS) return
        val ad = appOpenAd ?: run {
            loadAppOpen(activity.applicationContext)
            return
        }
        isShowingFullScreenAd = true
        appOpenAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd = false
                appOpenShownThisSession = true
                lastAppOpenShownMs = System.currentTimeMillis()
                loadAppOpen(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowingFullScreenAd = false
                loadAppOpen(activity.applicationContext)
            }

            override fun onAdShowedFullScreenContent() {
                appOpenShownThisSession = true
                lastAppOpenShownMs = System.currentTimeMillis()
            }
        }
        runCatching { ad.show(activity) }.onFailure {
            isShowingFullScreenAd = false
            loadAppOpen(activity.applicationContext)
        }
    }

    fun loadInterstitial(context: Context) {
        if (!AdMobConfig.ADS_ENABLED || isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        val appContext = context.applicationContext
        InterstitialAd.load(
            appContext,
            AdMobConfig.INTERSTITIAL_ID,
            buildAdRequest(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isLoadingInterstitial = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    isLoadingInterstitial = false
                    Log.d(TAG, "Interstitial failed: ${error.message}")
                }
            }
        )
    }

    fun showInterstitialIfReady(
        activity: Activity?,
        forceIgnoreCooldown: Boolean = false,
        onComplete: () -> Unit = {}
    ) {
        if (!AdMobConfig.ADS_ENABLED || activity == null || activity.isFinishing || activity.isDestroyed || isShowingFullScreenAd) {
            onComplete()
            return
        }
        val now = System.currentTimeMillis()
        if (!forceIgnoreCooldown && now - lastInterstitialShownMs < AdMobConfig.INTERSTITIAL_COOLDOWN_MS) {
            onComplete()
            return
        }
        val ad = interstitialAd ?: run {
            loadInterstitial(activity.applicationContext)
            onComplete()
            return
        }
        isShowingFullScreenAd = true
        interstitialAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd = false
                lastInterstitialShownMs = System.currentTimeMillis()
                loadInterstitial(activity.applicationContext)
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowingFullScreenAd = false
                loadInterstitial(activity.applicationContext)
                onComplete()
            }

            override fun onAdShowedFullScreenContent() {
                lastInterstitialShownMs = System.currentTimeMillis()
            }
        }
        runCatching { ad.show(activity) }.onFailure {
            isShowingFullScreenAd = false
            loadInterstitial(activity.applicationContext)
            onComplete()
        }
    }

    fun loadRewarded(context: Context) {
        if (!AdMobConfig.ADS_ENABLED || isLoadingRewarded || rewardedAd != null) return
        isLoadingRewarded = true
        val appContext = context.applicationContext
        RewardedAd.load(
            appContext,
            AdMobConfig.REWARDED_ID,
            buildAdRequest(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isLoadingRewarded = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isLoadingRewarded = false
                    Log.d(TAG, "Rewarded failed: ${error.message}")
                }
            }
        )
    }

    fun loadRewardedInterstitial(context: Context) {
        if (!AdMobConfig.ADS_ENABLED || isLoadingRewardedInterstitial || rewardedInterstitialAd != null) return
        isLoadingRewardedInterstitial = true
        val appContext = context.applicationContext
        RewardedInterstitialAd.load(
            appContext,
            AdMobConfig.REWARDED_INTERSTITIAL_ID,
            buildAdRequest(),
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    rewardedInterstitialAd = ad
                    isLoadingRewardedInterstitial = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedInterstitialAd = null
                    isLoadingRewardedInterstitial = false
                    Log.d(TAG, "RewardedInterstitial failed: ${error.message}")
                }
            }
        )
    }

    /**
     * Shows Rewarded Interstitial first (fallback to Rewarded, then Interstitial, then proceeds immediately)
     * so users always complete video export reliably even if AdMob returns no-fill/offline.
     */
    fun showAdBeforeExport(activity: Activity?, onProceed: () -> Unit) {
        if (!AdMobConfig.ADS_ENABLED || activity == null || activity.isFinishing || activity.isDestroyed || isShowingFullScreenAd) {
            onProceed()
            return
        }
        val rInt = rewardedInterstitialAd
        if (rInt != null) {
            isShowingFullScreenAd = true
            rewardedInterstitialAd = null
            rInt.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    isShowingFullScreenAd = false
                    loadRewardedInterstitial(activity.applicationContext)
                    onProceed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    isShowingFullScreenAd = false
                    loadRewardedInterstitial(activity.applicationContext)
                    onProceed()
                }
            }
            runCatching {
                rInt.show(activity) { /* reward acknowledged */ }
            }.onFailure {
                isShowingFullScreenAd = false
                loadRewardedInterstitial(activity.applicationContext)
                onProceed()
            }
            return
        }

        val rwd = rewardedAd
        if (rwd != null) {
            isShowingFullScreenAd = true
            rewardedAd = null
            rwd.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    isShowingFullScreenAd = false
                    loadRewarded(activity.applicationContext)
                    onProceed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    isShowingFullScreenAd = false
                    loadRewarded(activity.applicationContext)
                    onProceed()
                }
            }
            runCatching {
                rwd.show(activity) { /* reward acknowledged */ }
            }.onFailure {
                isShowingFullScreenAd = false
                loadRewarded(activity.applicationContext)
                onProceed()
            }
            return
        }

        loadRewardedInterstitial(activity.applicationContext)
        loadRewarded(activity.applicationContext)
        showInterstitialIfReady(activity, forceIgnoreCooldown = true, onComplete = onProceed)
    }

    fun showRewardedAd(activity: Activity?, onFinished: (Boolean) -> Unit) {
        if (!AdMobConfig.ADS_ENABLED || activity == null || activity.isFinishing || activity.isDestroyed || isShowingFullScreenAd) {
            onFinished(false)
            return
        }
        val ad = rewardedAd ?: run {
            loadRewarded(activity.applicationContext)
            onFinished(false)
            return
        }
        var earned = false
        isShowingFullScreenAd = true
        rewardedAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd = false
                loadRewarded(activity.applicationContext)
                onFinished(earned)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowingFullScreenAd = false
                loadRewarded(activity.applicationContext)
                onFinished(false)
            }
        }
        runCatching {
            ad.show(activity) { earned = true }
        }.onFailure {
            isShowingFullScreenAd = false
            loadRewarded(activity.applicationContext)
            onFinished(false)
        }
    }
}
