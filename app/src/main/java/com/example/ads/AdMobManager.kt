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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * High-eCPM, policy-compliant Google AdMob manager preloading and managing all 7 real ad units.
 *
 * Includes smart cooldowns so ads generate steady revenue without overlapping, crashing,
 * blocking exports, or triggering AdMob invalid-traffic policies.
 */
object AdMobManager {

    private const val TAG = "AdMobManager"

    // Real AdMob App ID & Ad Unit IDs provided by the publisher
    const val APP_ID = "ca-app-pub-7463297479533478~7812097591"
    const val BANNER_MAIN_ID = "ca-app-pub-7463297479533478/2367644311"        // Unit "1"
    const val BANNER_EXPORT_ID = "ca-app-pub-7463297479533478/6517081814"      // Unit "4"
    const val APP_OPEN_ID = "ca-app-pub-7463297479533478/9054695372"           // App open
    const val INTERSTITIAL_ID = "ca-app-pub-7463297479533478/1102045552"       // Interstitial
    const val NATIVE_ADVANCED_ID = "ca-app-pub-7463297479533478/7366209182"    // Native advanced
    const val REWARDED_ID = "ca-app-pub-7463297479533478/7475882219"           // Rewarded
    const val REWARDED_INTERSTITIAL_ID = "ca-app-pub-7463297479533478/4951024754" // Rewarded interstitial

    // Balanced revenue-first cooldowns (protects UX & keeps AdMob account safe!)
    private const val APP_OPEN_CACHE_MS = 4L * 60L * 60L * 1000L // 4 hours max cache validity
    private const val APP_OPEN_COOLDOWN_MS = 3L * 60L * 1000L    // 3 min between app opens
    private const val INTERSTITIAL_COOLDOWN_MS = 60L * 1000L     // 60 sec between interstitials
    private const val REWARDED_INT_COOLDOWN_MS = 90L * 1000L     // 90 sec between rewarded interstitials
    private const val MIN_FULLSCREEN_GAP_MS = 35L * 1000L        // Never stack two fullscreen ads back-to-back

    private val mainHandler = Handler(Looper.getMainLooper())
    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initialized = AtomicBoolean(false)
    private val isShowingFullscreen = AtomicBoolean(false)

    private var appOpenAd: AppOpenAd? = null
    private var appOpenLoadTimeMs = 0L
    private var loadingAppOpen = false
    private var lastAppOpenShownMs = 0L

    private var interstitialAd: InterstitialAd? = null
    private var loadingInterstitial = false
    private var lastInterstitialShownMs = 0L
    private var interstitialRetryDelayMs = 8_000L

    private var rewardedAd: RewardedAd? = null
    private var loadingRewarded = false
    private var rewardedRetryDelayMs = 8_000L

    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var loadingRewardedInt = false
    private var lastRewardedIntShownMs = 0L
    private var rewardedIntRetryDelayMs = 10_000L

    private var lastAnyFullscreenShownMs = 0L
    private var hasSeenFirstStart = false

    private val _isSdkReady = MutableStateFlow(false)
    val isSdkReady: StateFlow<Boolean> = _isSdkReady.asStateFlow()

    private val _rewardedReady = MutableStateFlow(false)
    val rewardedReady: StateFlow<Boolean> = _rewardedReady.asStateFlow()

    @Volatile
    var isExportingVideo: Boolean = false

    fun initialize(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        val appCtx = context.applicationContext
        initScope.launch {
            runCatching {
                MobileAds.initialize(appCtx) {
                    _isSdkReady.value = true
                    mainHandler.post {
                        preloadAll(appCtx)
                    }
                }
            }.onFailure { err ->
                initialized.set(false)
                Log.w(TAG, "MobileAds init error: ${err.message}")
            }
        }
    }

    private fun preloadAll(appCtx: Context) {
        loadAppOpenAd(appCtx)
        loadInterstitialAd(appCtx)
        loadRewardedAd(appCtx)
        loadRewardedInterstitialAd(appCtx)
    }

    private fun loadAppOpenAd(context: Context) {
        if (loadingAppOpen || isAppOpenFresh()) return
        loadingAppOpen = true
        val appCtx = context.applicationContext
        AppOpenAd.load(
            appCtx,
            APP_OPEN_ID,
            AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    appOpenLoadTimeMs = System.currentTimeMillis()
                    loadingAppOpen = false
                    Log.d(TAG, "AppOpen loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    appOpenAd = null
                    loadingAppOpen = false
                    Log.d(TAG, "AppOpen load failed: ${error.message}")
                }
            }
        )
    }

    private fun isAppOpenFresh(): Boolean {
        val ad = appOpenAd ?: return false
        return (System.currentTimeMillis() - appOpenLoadTimeMs) < APP_OPEN_CACHE_MS && ad != null
    }

    fun maybeShowAppOpenAd(activity: Activity) {
        val now = System.currentTimeMillis()
        // Skip very first cold frame so startup renders smoothly with zero stall
        if (!hasSeenFirstStart) {
            hasSeenFirstStart = true
            mainHandler.postDelayed({ loadAppOpenAd(activity.applicationContext) }, 2500L)
            return
        }
        if (isExportingVideo || isShowingFullscreen.get()) return
        if (now - lastAppOpenShownMs < APP_OPEN_COOLDOWN_MS) return
        if (now - lastAnyFullscreenShownMs < MIN_FULLSCREEN_GAP_MS) return

        val ad = appOpenAd
        if (ad == null || !isAppOpenFresh()) {
            loadAppOpenAd(activity.applicationContext)
            return
        }
        if (activity.isFinishing || activity.isDestroyed) return

        isShowingFullscreen.set(true)
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                isShowingFullscreen.set(false)
                lastAppOpenShownMs = System.currentTimeMillis()
                lastAnyFullscreenShownMs = lastAppOpenShownMs
                loadAppOpenAd(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                appOpenAd = null
                isShowingFullscreen.set(false)
                loadAppOpenAd(activity.applicationContext)
            }

            override fun onAdShowedFullScreenContent() {
                lastAppOpenShownMs = System.currentTimeMillis()
                lastAnyFullscreenShownMs = lastAppOpenShownMs
            }
        }
        ad.show(activity)
    }

    private fun loadInterstitialAd(context: Context) {
        if (loadingInterstitial || interstitialAd != null) return
        loadingInterstitial = true
        val appCtx = context.applicationContext
        InterstitialAd.load(
            appCtx,
            INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    loadingInterstitial = false
                    interstitialRetryDelayMs = 8_000L
                    Log.d(TAG, "Interstitial loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    loadingInterstitial = false
                    val delay = interstitialRetryDelayMs
                    interstitialRetryDelayMs = (interstitialRetryDelayMs * 2L).coerceAtMost(120_000L)
                    mainHandler.postDelayed({ loadInterstitialAd(appCtx) }, delay)
                    Log.d(TAG, "Interstitial load failed: ${error.message}")
                }
            }
        )
    }

    fun maybeShowInterstitial(activity: Activity, forceIgnoreGap: Boolean = false, onClosed: () -> Unit = {}) {
        val now = System.currentTimeMillis()
        if (isExportingVideo || isShowingFullscreen.get()) {
            onClosed()
            return
        }
        if (!forceIgnoreGap && (now - lastInterstitialShownMs < INTERSTITIAL_COOLDOWN_MS || now - lastAnyFullscreenShownMs < MIN_FULLSCREEN_GAP_MS)) {
            onClosed()
            return
        }
        val ad = interstitialAd
        if (ad == null) {
            loadInterstitialAd(activity.applicationContext)
            onClosed()
            return
        }
        if (activity.isFinishing || activity.isDestroyed) {
            onClosed()
            return
        }

        isShowingFullscreen.set(true)
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                isShowingFullscreen.set(false)
                lastInterstitialShownMs = System.currentTimeMillis()
                lastAnyFullscreenShownMs = lastInterstitialShownMs
                loadInterstitialAd(activity.applicationContext)
                onClosed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                isShowingFullscreen.set(false)
                loadInterstitialAd(activity.applicationContext)
                onClosed()
            }

            override fun onAdShowedFullScreenContent() {
                lastInterstitialShownMs = System.currentTimeMillis()
                lastAnyFullscreenShownMs = lastInterstitialShownMs
            }
        }
        ad.show(activity)
    }

    private fun loadRewardedAd(context: Context) {
        if (loadingRewarded || rewardedAd != null) return
        loadingRewarded = true
        val appCtx = context.applicationContext
        RewardedAd.load(
            appCtx,
            REWARDED_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    loadingRewarded = false
                    rewardedRetryDelayMs = 8_000L
                    _rewardedReady.value = true
                    Log.d(TAG, "Rewarded loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    loadingRewarded = false
                    _rewardedReady.value = false
                    val delay = rewardedRetryDelayMs
                    rewardedRetryDelayMs = (rewardedRetryDelayMs * 2L).coerceAtMost(120_000L)
                    mainHandler.postDelayed({ loadRewardedAd(appCtx) }, delay)
                    Log.d(TAG, "Rewarded load failed: ${error.message}")
                }
            }
        )
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onUnavailableOrClosed: () -> Unit = {}
    ) {
        if (isShowingFullscreen.get() || activity.isFinishing || activity.isDestroyed) {
            onUnavailableOrClosed()
            return
        }
        val ad = rewardedAd
        if (ad == null) {
            loadRewardedAd(activity.applicationContext)
            onUnavailableOrClosed()
            return
        }
        isShowingFullscreen.set(true)
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _rewardedReady.value = false
                isShowingFullscreen.set(false)
                lastAnyFullscreenShownMs = System.currentTimeMillis()
                loadRewardedAd(activity.applicationContext)
                if (!earned) onUnavailableOrClosed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                _rewardedReady.value = false
                isShowingFullscreen.set(false)
                loadRewardedAd(activity.applicationContext)
                onUnavailableOrClosed()
            }

            override fun onAdShowedFullScreenContent() {
                lastAnyFullscreenShownMs = System.currentTimeMillis()
            }
        }
        ad.show(activity) {
            earned = true
            onRewardEarned()
        }
    }

    private fun loadRewardedInterstitialAd(context: Context) {
        if (loadingRewardedInt || rewardedInterstitialAd != null) return
        loadingRewardedInt = true
        val appCtx = context.applicationContext
        RewardedInterstitialAd.load(
            appCtx,
            REWARDED_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    rewardedInterstitialAd = ad
                    loadingRewardedInt = false
                    rewardedIntRetryDelayMs = 10_000L
                    Log.d(TAG, "RewardedInterstitial loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedInterstitialAd = null
                    loadingRewardedInt = false
                    val delay = rewardedIntRetryDelayMs
                    rewardedIntRetryDelayMs = (rewardedIntRetryDelayMs * 2L).coerceAtMost(120_000L)
                    mainHandler.postDelayed({ loadRewardedInterstitialAd(appCtx) }, delay)
                    Log.d(TAG, "RewardedInterstitial load failed: ${error.message}")
                }
            }
        )
    }

    fun maybeShowRewardedInterstitial(
        activity: Activity,
        onRewardEarned: () -> Unit = {},
        onFinished: () -> Unit = {}
    ) {
        val now = System.currentTimeMillis()
        if (isExportingVideo || isShowingFullscreen.get()) {
            onFinished()
            return
        }
        if (now - lastRewardedIntShownMs < REWARDED_INT_COOLDOWN_MS || now - lastAnyFullscreenShownMs < MIN_FULLSCREEN_GAP_MS) {
            // Fall back cleanly to Interstitial if eligible so impression revenue isn't missed!
            maybeShowInterstitial(activity, forceIgnoreGap = false, onClosed = onFinished)
            return
        }
        val ad = rewardedInterstitialAd
        if (ad == null) {
            loadRewardedInterstitialAd(activity.applicationContext)
            maybeShowInterstitial(activity, forceIgnoreGap = false, onClosed = onFinished)
            return
        }
        if (activity.isFinishing || activity.isDestroyed) {
            onFinished()
            return
        }

        isShowingFullscreen.set(true)
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedInterstitialAd = null
                isShowingFullscreen.set(false)
                lastRewardedIntShownMs = System.currentTimeMillis()
                lastAnyFullscreenShownMs = lastRewardedIntShownMs
                loadRewardedInterstitialAd(activity.applicationContext)
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedInterstitialAd = null
                isShowingFullscreen.set(false)
                loadRewardedInterstitialAd(activity.applicationContext)
                onFinished()
            }

            override fun onAdShowedFullScreenContent() {
                lastRewardedIntShownMs = System.currentTimeMillis()
                lastAnyFullscreenShownMs = lastRewardedIntShownMs
            }
        }
        ad.show(activity) {
            onRewardEarned()
        }
    }
}
