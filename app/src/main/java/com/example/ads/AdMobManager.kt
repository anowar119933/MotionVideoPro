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
 * Centralized Google AdMob manager for Motion Video ফ্রি ভার্সন.
 * Uses all 7 real AdMob units with asynchronous initialization so cold-start
 * UI rendering never stalls, plus frequency cooldowns for strong eCPM and retention.
 */
object AdMobManager {
    private const val TAG = "AdMobManager"

    // Real AdMob App ID & 7 Ad Unit IDs
    const val APP_ID = "ca-app-pub-7463297479533478~7812097591"
    const val BANNER_1_ID = "ca-app-pub-7463297479533478/2367644311"
    const val BANNER_4_ID = "ca-app-pub-7463297479533478/6517081814"
    const val APP_OPEN_ID = "ca-app-pub-7463297479533478/9054695372"
    const val INTERSTITIAL_ID = "ca-app-pub-7463297479533478/1102045552"
    const val NATIVE_ID = "ca-app-pub-7463297479533478/7366209182"
    const val REWARDED_ID = "ca-app-pub-7463297479533478/7475882219"
    const val REWARDED_INTERSTITIAL_ID = "ca-app-pub-7463297479533478/4951024754"

    // Policy-safe cooldowns for high revenue without hurting UX
    private const val APP_OPEN_COOLDOWN_MS = 60_000L
    private const val APP_OPEN_EXPIRY_MS = 4 * 60 * 60 * 1000L
    private const val INTERSTITIAL_COOLDOWN_MS = 75_000L
    private const val REWARDED_INTERSTITIAL_COOLDOWN_MS = 90_000L
    private const val REWARDED_BOOST_MS = 30 * 60 * 1000L

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val initialized = AtomicBoolean(false)
    private val initializing = AtomicBoolean(false)

    private var appContext: Context? = null

    private var appOpenAd: AppOpenAd? = null
    private var appOpenLoadTimeMs: Long = 0L
    private var isLoadingAppOpen = false
    private var lastAppOpenShownMs: Long = 0L

    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial = false
    private var lastInterstitialShownMs: Long = 0L

    private var rewardedAd: RewardedAd? = null
    private var isLoadingRewarded = false

    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var isLoadingRewardedInterstitial = false
    private var lastRewardedInterstitialShownMs: Long = 0L

    private var isShowingFullScreenAd = false

    private val _isSdkReady = MutableStateFlow(false)
    val isSdkReady: StateFlow<Boolean> = _isSdkReady.asStateFlow()

    private val _adFreeUntilMs = MutableStateFlow(0L)
    val adFreeUntilMs: StateFlow<Long> = _adFreeUntilMs.asStateFlow()

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    fun isTemporarilyAdFree(): Boolean = System.currentTimeMillis() < _adFreeUntilMs.value

    fun remainingAdFreeMinutes(): Int {
        val diff = _adFreeUntilMs.value - System.currentTimeMillis()
        return if (diff <= 0L) 0 else ((diff + 59_999L) / 60_000L).toInt()
    }

    /**
     * Initializes Google Mobile Ads SDK off the main thread, then preloads
     * all full-screen formats on the main looper without blocking cold start.
     */
    fun init(context: Context) {
        val ctx = context.applicationContext
        appContext = ctx
        if (initialized.get() || !initializing.compareAndSet(false, true)) return

        ioScope.launch {
            runCatching {
                MobileAds.initialize(ctx) {
                    initialized.set(true)
                    _isSdkReady.value = true
                    mainHandler.post {
                        preloadAll(ctx)
                    }
                }
            }.onFailure { err ->
                initializing.set(false)
                Log.w(TAG, "AdMob init skipped: ${err.message}")
            }
        }
    }

    private fun preloadAll(context: Context) {
        loadAppOpen(context)
        loadInterstitial(context)
        loadRewarded(context)
        loadRewardedInterstitial(context)
    }

    fun loadAppOpen(context: Context? = appContext) {
        val ctx = context ?: return
        if (!initialized.get() || isLoadingAppOpen || isAppOpenAvailable()) return
        isLoadingAppOpen = true
        runCatching {
            AppOpenAd.load(
                ctx,
                APP_OPEN_ID,
                AdRequest.Builder().build(),
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        appOpenAd = ad
                        appOpenLoadTimeMs = System.currentTimeMillis()
                        isLoadingAppOpen = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        appOpenAd = null
                        isLoadingAppOpen = false
                        Log.d(TAG, "AppOpen failed: ${error.message}")
                    }
                }
            )
        }.onFailure {
            isLoadingAppOpen = false
        }
    }

    private fun isAppOpenAvailable(): Boolean {
        if (appOpenAd == null) return false
        return (System.currentTimeMillis() - appOpenLoadTimeMs) < APP_OPEN_EXPIRY_MS
    }

    fun showAppOpenIfAvailable(activity: Activity) {
        val now = System.currentTimeMillis()
        if (isTemporarilyAdFree() || isShowingFullScreenAd) return
        if (now - lastAppOpenShownMs < APP_OPEN_COOLDOWN_MS) return
        if (activity.isFinishing || activity.isDestroyed) return

        val ad = appOpenAd
        if (ad == null || !isAppOpenAvailable()) {
            loadAppOpen(activity.applicationContext)
            return
        }

        isShowingFullScreenAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastAppOpenShownMs = System.currentTimeMillis()
            }

            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                isShowingFullScreenAd = false
                loadAppOpen(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                appOpenAd = null
                isShowingFullScreenAd = false
                loadAppOpen(activity.applicationContext)
            }
        }
        runCatching {
            ad.show(activity)
        }.onFailure {
            appOpenAd = null
            isShowingFullScreenAd = false
            loadAppOpen(activity.applicationContext)
        }
    }

    fun loadInterstitial(context: Context? = appContext) {
        val ctx = context ?: return
        if (!initialized.get() || isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        runCatching {
            InterstitialAd.load(
                ctx,
                INTERSTITIAL_ID,
                AdRequest.Builder().build(),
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
        }.onFailure {
            isLoadingInterstitial = false
        }
    }

    fun showInterstitial(activity: Activity?, forceIgnoreCooldown: Boolean = false, onDone: () -> Unit = {}) {
        val now = System.currentTimeMillis()
        if (activity == null || activity.isFinishing || activity.isDestroyed ||
            isTemporarilyAdFree() || isShowingFullScreenAd ||
            (!forceIgnoreCooldown && now - lastInterstitialShownMs < INTERSTITIAL_COOLDOWN_MS)
        ) {
            onDone()
            return
        }

        val ad = interstitialAd
        if (ad == null) {
            loadInterstitial(activity.applicationContext)
            onDone()
            return
        }

        isShowingFullScreenAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastInterstitialShownMs = System.currentTimeMillis()
            }

            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                isShowingFullScreenAd = false
                loadInterstitial(activity.applicationContext)
                onDone()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                isShowingFullScreenAd = false
                loadInterstitial(activity.applicationContext)
                onDone()
            }
        }
        runCatching {
            ad.show(activity)
        }.onFailure {
            interstitialAd = null
            isShowingFullScreenAd = false
            loadInterstitial(activity.applicationContext)
            onDone()
        }
    }

    fun loadRewarded(context: Context? = appContext) {
        val ctx = context ?: return
        if (!initialized.get() || isLoadingRewarded || rewardedAd != null) return
        isLoadingRewarded = true
        runCatching {
            RewardedAd.load(
                ctx,
                REWARDED_ID,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        _isRewardedReady.value = true
                        isLoadingRewarded = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        _isRewardedReady.value = false
                        isLoadingRewarded = false
                        Log.d(TAG, "Rewarded failed: ${error.message}")
                    }
                }
            )
        }.onFailure {
            _isRewardedReady.value = false
            isLoadingRewarded = false
        }
    }

    /**
     * Grants 30 minutes of ad-free boost when user completes a Rewarded ad.
     */
    fun showRewardedForAdFreeBoost(
        activity: Activity?,
        onRewardGranted: (minutes: Int) -> Unit,
        onUnavailable: () -> Unit = {}
    ) {
        if (activity == null || activity.isFinishing || activity.isDestroyed || isShowingFullScreenAd) {
            onUnavailable()
            return
        }
        val ad = rewardedAd
        if (ad == null) {
            loadRewarded(activity.applicationContext)
            onUnavailable()
            return
        }

        var earned = false
        isShowingFullScreenAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isRewardedReady.value = false
                isShowingFullScreenAd = false
                loadRewarded(activity.applicationContext)
                if (earned) {
                    _adFreeUntilMs.value = System.currentTimeMillis() + REWARDED_BOOST_MS
                    onRewardGranted(30)
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedAd = null
                _isRewardedReady.value = false
                isShowingFullScreenAd = false
                loadRewarded(activity.applicationContext)
                onUnavailable()
            }
        }
        runCatching {
            ad.show(activity) {
                earned = true
            }
        }.onFailure {
            rewardedAd = null
            _isRewardedReady.value = false
            isShowingFullScreenAd = false
            loadRewarded(activity.applicationContext)
            onUnavailable()
        }
    }

    fun loadRewardedInterstitial(context: Context? = appContext) {
        val ctx = context ?: return
        if (!initialized.get() || isLoadingRewardedInterstitial || rewardedInterstitialAd != null) return
        isLoadingRewardedInterstitial = true
        runCatching {
            RewardedInterstitialAd.load(
                ctx,
                REWARDED_INTERSTITIAL_ID,
                AdRequest.Builder().build(),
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
        }.onFailure {
            isLoadingRewardedInterstitial = false
        }
    }

    /**
     * Shows Rewarded Interstitial gently before heavy actions like video export.
     * Always calls [onProceed] even if unavailable, offline, or dismissed.
     */
    fun showRewardedInterstitialThenProceed(activity: Activity?, onProceed: () -> Unit) {
        val now = System.currentTimeMillis()
        if (activity == null || activity.isFinishing || activity.isDestroyed ||
            isTemporarilyAdFree() || isShowingFullScreenAd ||
            (now - lastRewardedInterstitialShownMs < REWARDED_INTERSTITIAL_COOLDOWN_MS)
        ) {
            onProceed()
            return
        }

        val ad = rewardedInterstitialAd
        if (ad == null) {
            loadRewardedInterstitial(activity.applicationContext)
            onProceed()
            return
        }

        var proceeded = false
        val proceedOnce = {
            if (!proceeded) {
                proceeded = true
                onProceed()
            }
        }

        isShowingFullScreenAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastRewardedInterstitialShownMs = System.currentTimeMillis()
            }

            override fun onAdDismissedFullScreenContent() {
                rewardedInterstitialAd = null
                isShowingFullScreenAd = false
                loadRewardedInterstitial(activity.applicationContext)
                proceedOnce()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedInterstitialAd = null
                isShowingFullScreenAd = false
                loadRewardedInterstitial(activity.applicationContext)
                proceedOnce()
            }
        }
        runCatching {
            ad.show(activity) { /* reward acknowledged automatically */ }
        }.onFailure {
            rewardedInterstitialAd = null
            isShowingFullScreenAd = false
            loadRewardedInterstitial(activity.applicationContext)
            proceedOnce()
        }
    }
}
