package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

/**
 * Coordinates initialization, preloading, caching, retry backoff, and policy-safe display of
 * all Google AdMob formats: App Open, Interstitial, Rewarded, and Rewarded Interstitial.
 * (Adaptive Banners and Native Advanced cards are managed directly via Compose views.)
 */
object AdMobManager {
    private const val TAG = "AdMobManager"

    private val mainHandler = Handler(Looper.getMainLooper())
    private var initialized = false
    private var currentActivityRef: WeakReference<Activity>? = null

    private var appOpenAd: AppOpenAd? = null
    private var appOpenLoadTimeMs: Long = 0L
    private var isLoadingAppOpen = false
    private var coldStartAppOpenPending = true
    private var coldStartTimestampMs: Long = 0L
    private var lastBackgroundedAtMs: Long = 0L

    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial = false
    private var tabSwitchCounter = 0

    private var rewardedAd: RewardedAd? = null
    private var isLoadingRewarded = false

    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var isLoadingRewardedInterstitial = false

    private var isShowingFullScreen = false
    private var lastFullScreenShownMs: Long = 0L
    private var isExportInProgress = false

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _rewardedReady = MutableStateFlow(false)
    val rewardedReady: StateFlow<Boolean> = _rewardedReady.asStateFlow()

    private val _rewardedInterstitialReady = MutableStateFlow(false)
    val rewardedInterstitialReady: StateFlow<Boolean> = _rewardedInterstitialReady.asStateFlow()

    private val _priorityPassUntilMs = MutableStateFlow(0L)
    val priorityPassUntilMs: StateFlow<Long> = _priorityPassUntilMs.asStateFlow()

    fun init(activity: Activity) {
        currentActivityRef = WeakReference(activity)
        val appContext = activity.applicationContext
        _priorityPassUntilMs.value = readPriorityPassUntil(appContext)
        if (initialized) {
            preloadAll(appContext)
            return
        }
        initialized = true
        coldStartTimestampMs = SystemClock.elapsedRealtime()
        runCatching {
            MobileAds.initialize(appContext) {
                mainHandler.post {
                    _isInitialized.value = true
                    preloadAll(appContext)
                }
            }
        }.onFailure { err ->
            Log.w(TAG, "MobileAds initialization skipped: ${err.message}")
            initialized = false
        }
    }

    fun attachActivity(activity: Activity) {
        currentActivityRef = WeakReference(activity)
    }

    fun setExportInProgress(active: Boolean) {
        isExportInProgress = active
    }

    fun onAppBackgrounded() {
        lastBackgroundedAtMs = SystemClock.elapsedRealtime()
    }

    fun onAppForegrounded(activity: Activity) {
        currentActivityRef = WeakReference(activity)
        if (!initialized) return
        val now = SystemClock.elapsedRealtime()
        val awayMs = if (lastBackgroundedAtMs > 0L) now - lastBackgroundedAtMs else 0L
        if (awayMs >= AdMobConfig.APP_OPEN_MIN_BACKGROUND_MS && !isExportInProgress) {
            showAppOpenIfAvailable(activity)
        }
        preloadAll(activity.applicationContext)
    }

    fun preloadAll(context: Context) {
        if (!_isInitialized.value) return
        val appCtx = context.applicationContext
        loadAppOpen(appCtx)
        loadInterstitial(appCtx)
        loadRewarded(appCtx)
        loadRewardedInterstitial(appCtx)
    }

    fun isPriorityPassActive(): Boolean {
        return System.currentTimeMillis() < _priorityPassUntilMs.value
    }

    fun remainingPriorityPassMinutes(): Int {
        val rem = _priorityPassUntilMs.value - System.currentTimeMillis()
        return if (rem <= 0L) 0 else ((rem + 59_999L) / 60_000L).toInt()
    }

    fun hasRewardedInterstitialReady(): Boolean = rewardedInterstitialAd != null

    // ===== App Open Ad =====
    private fun isAppOpenFresh(): Boolean {
        return appOpenAd != null &&
            (SystemClock.elapsedRealtime() - appOpenLoadTimeMs) < AdMobConfig.APP_OPEN_CACHE_MAX_MS
    }

    private fun loadAppOpen(context: Context) {
        if (isLoadingAppOpen || isAppOpenFresh()) return
        isLoadingAppOpen = true
        runCatching {
            AppOpenAd.load(
                context,
                AdMobConfig.APP_OPEN_ID,
                AdRequest.Builder().build(),
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        isLoadingAppOpen = false
                        appOpenAd = ad
                        appOpenLoadTimeMs = SystemClock.elapsedRealtime()
                        // Show quickly on cold start if still inside the launch window (<= 14s)
                        if (coldStartAppOpenPending && !isExportInProgress) {
                            coldStartAppOpenPending = false
                            val elapsed = SystemClock.elapsedRealtime() - coldStartTimestampMs
                            val act = currentActivityRef?.get()
                            if (elapsed <= 14_000L && act != null && !act.isFinishing && !act.isDestroyed) {
                                showAppOpenIfAvailable(act)
                            }
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingAppOpen = false
                        appOpenAd = null
                        coldStartAppOpenPending = false
                        Log.d(TAG, "AppOpen failed: ${error.message}")
                    }
                }
            )
        }.onFailure {
            isLoadingAppOpen = false
        }
    }

    fun showAppOpenIfAvailable(activity: Activity, onFinished: () -> Unit = {}) {
        if (isShowingFullScreen || isExportInProgress || !isAppOpenFresh()) {
            onFinished()
            return
        }
        val ad = appOpenAd ?: run { onFinished(); return }
        if (!canShowFullScreenNow(ignoreCooldown = false)) {
            onFinished()
            return
        }
        isShowingFullScreen = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastFullScreenShownMs = SystemClock.elapsedRealtime()
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreen = false
                appOpenAd = null
                loadAppOpen(activity.applicationContext)
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowingFullScreen = false
                appOpenAd = null
                loadAppOpen(activity.applicationContext)
                onFinished()
            }
        }
        runCatching { ad.show(activity) }.onFailure {
            isShowingFullScreen = false
            appOpenAd = null
            onFinished()
        }
    }

    // ===== Interstitial Ad =====
    private fun loadInterstitial(context: Context) {
        if (isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        runCatching {
            InterstitialAd.load(
                context,
                AdMobConfig.INTERSTITIAL_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        isLoadingInterstitial = false
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingInterstitial = false
                        interstitialAd = null
                        Log.d(TAG, "Interstitial failed: ${error.message}")
                    }
                }
            )
        }.onFailure {
            isLoadingInterstitial = false
        }
    }

    fun maybeShowTabInterstitial(activity: Activity) {
        tabSwitchCounter++
        if (tabSwitchCounter >= AdMobConfig.TAB_SWITCHES_PER_INTERSTITIAL) {
            val shown = showInterstitialIfReady(activity, ignoreCooldown = false)
            if (shown) {
                tabSwitchCounter = 0
            }
        }
    }

    fun showInterstitialIfReady(
        activity: Activity,
        ignoreCooldown: Boolean = false,
        onFinished: () -> Unit = {}
    ): Boolean {
        if (isShowingFullScreen || isExportInProgress) {
            onFinished()
            return false
        }
        if (!canShowFullScreenNow(ignoreCooldown)) {
            onFinished()
            return false
        }
        val ad = interstitialAd ?: run {
            loadInterstitial(activity.applicationContext)
            onFinished()
            return false
        }
        isShowingFullScreen = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastFullScreenShownMs = SystemClock.elapsedRealtime()
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreen = false
                interstitialAd = null
                loadInterstitial(activity.applicationContext)
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowingFullScreen = false
                interstitialAd = null
                loadInterstitial(activity.applicationContext)
                onFinished()
            }
        }
        return runCatching {
            ad.show(activity)
            true
        }.getOrElse {
            isShowingFullScreen = false
            interstitialAd = null
            onFinished()
            false
        }
    }

    // ===== Rewarded Ad (Unlocks 2-hour Priority Pass) =====
    private fun loadRewarded(context: Context) {
        if (isLoadingRewarded || rewardedAd != null) return
        isLoadingRewarded = true
        runCatching {
            RewardedAd.load(
                context,
                AdMobConfig.REWARDED_ID,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        isLoadingRewarded = false
                        rewardedAd = ad
                        _rewardedReady.value = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingRewarded = false
                        rewardedAd = null
                        _rewardedReady.value = false
                        Log.d(TAG, "Rewarded failed: ${error.message}")
                    }
                }
            )
        }.onFailure {
            isLoadingRewarded = false
            _rewardedReady.value = false
        }
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onNotReady: () -> Unit = {},
        onClosed: () -> Unit = {}
    ) {
        if (isShowingFullScreen) {
            onClosed()
            return
        }
        val ad = rewardedAd ?: run {
            loadRewarded(activity.applicationContext)
            onNotReady()
            return
        }
        isShowingFullScreen = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastFullScreenShownMs = SystemClock.elapsedRealtime()
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreen = false
                rewardedAd = null
                _rewardedReady.value = false
                loadRewarded(activity.applicationContext)
                onClosed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowingFullScreen = false
                rewardedAd = null
                _rewardedReady.value = false
                loadRewarded(activity.applicationContext)
                onNotReady()
            }
        }
        runCatching {
            ad.show(activity) { _ ->
                grantPriorityPass(activity.applicationContext)
                onRewardEarned()
            }
        }.onFailure {
            isShowingFullScreen = false
            rewardedAd = null
            _rewardedReady.value = false
            onNotReady()
        }
    }

    // ===== Rewarded Interstitial Ad (Pre-Export Support) =====
    private fun loadRewardedInterstitial(context: Context) {
        if (isLoadingRewardedInterstitial || rewardedInterstitialAd != null) return
        isLoadingRewardedInterstitial = true
        runCatching {
            RewardedInterstitialAd.load(
                context,
                AdMobConfig.REWARDED_INTERSTITIAL_ID,
                AdRequest.Builder().build(),
                object : RewardedInterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedInterstitialAd) {
                        isLoadingRewardedInterstitial = false
                        rewardedInterstitialAd = ad
                        _rewardedInterstitialReady.value = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingRewardedInterstitial = false
                        rewardedInterstitialAd = null
                        _rewardedInterstitialReady.value = false
                        Log.d(TAG, "RewardedInterstitial failed: ${error.message}")
                    }
                }
            )
        }.onFailure {
            isLoadingRewardedInterstitial = false
            _rewardedInterstitialReady.value = false
        }
    }

    fun showRewardedInterstitial(
        activity: Activity,
        onProceed: () -> Unit
    ) {
        if (isShowingFullScreen) {
            onProceed()
            return
        }
        val ad = rewardedInterstitialAd ?: run {
            loadRewardedInterstitial(activity.applicationContext)
            onProceed()
            return
        }
        isShowingFullScreen = true
        var proceeded = false
        fun finishOnce() {
            if (!proceeded) {
                proceeded = true
                onProceed()
            }
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastFullScreenShownMs = SystemClock.elapsedRealtime()
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreen = false
                rewardedInterstitialAd = null
                _rewardedInterstitialReady.value = false
                loadRewardedInterstitial(activity.applicationContext)
                finishOnce()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowingFullScreen = false
                rewardedInterstitialAd = null
                _rewardedInterstitialReady.value = false
                loadRewardedInterstitial(activity.applicationContext)
                finishOnce()
            }
        }
        runCatching {
            ad.show(activity) { _ ->
                // Reward granted after completion; proceed immediately once closed
            }
        }.onFailure {
            isShowingFullScreen = false
            rewardedInterstitialAd = null
            _rewardedInterstitialReady.value = false
            finishOnce()
        }
    }

    private fun canShowFullScreenNow(ignoreCooldown: Boolean): Boolean {
        if (ignoreCooldown || lastFullScreenShownMs == 0L) return true
        return (SystemClock.elapsedRealtime() - lastFullScreenShownMs) >= AdMobConfig.FULL_SCREEN_COOLDOWN_MS
    }

    private fun grantPriorityPass(context: Context) {
        val now = System.currentTimeMillis()
        val base = maxOf(now, readPriorityPassUntil(context))
        val until = base + AdMobConfig.PRIORITY_PASS_DURATION_MS
        val prefs = context.getSharedPreferences(AdMobConfig.PREFS_NAME, Context.MODE_PRIVATE)
        val count = prefs.getInt(AdMobConfig.KEY_REWARDED_COUNT, 0) + 1
        prefs.edit()
            .putLong(AdMobConfig.KEY_PRIORITY_PASS_UNTIL_MS, until)
            .putInt(AdMobConfig.KEY_REWARDED_COUNT, count)
            .apply()
        _priorityPassUntilMs.value = until
    }

    private fun readPriorityPassUntil(context: Context): Long {
        val prefs = context.getSharedPreferences(AdMobConfig.PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(AdMobConfig.KEY_PRIORITY_PASS_UNTIL_MS, 0L)
    }
}
