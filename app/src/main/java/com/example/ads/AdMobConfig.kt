package com.example.ads

/**
 * Centralized Google AdMob configuration containing the publisher App ID and all 7 live ad units.
 *
 * IMPORTANT: Do NOT tap/click live ads on your own device during testing to avoid AdMob
 * invalid-traffic restrictions.
 */
object AdMobConfig {
    const val APP_ID = "ca-app-pub-7463297479533478~7812097591"

    // Banner Ad Units (Adaptive Banners)
    const val BANNER_PRIMARY_ID = "ca-app-pub-7463297479533478/2367644311"   // Ad unit "1" (persistent bottom)
    const val BANNER_SECONDARY_ID = "ca-app-pub-7463297479533478/6517081814" // Ad unit "4" (in-screen banner)

    // Full-Screen & Native Ad Units
    const val APP_OPEN_ID = "ca-app-pub-7463297479533478/9054695372"
    const val INTERSTITIAL_ID = "ca-app-pub-7463297479533478/1102045552"
    const val NATIVE_ADVANCED_ID = "ca-app-pub-7463297479533478/7366209182"
    const val REWARDED_ID = "ca-app-pub-7463297479533478/7475882219"
    const val REWARDED_INTERSTITIAL_ID = "ca-app-pub-7463297479533478/4951024754"

    // Policy-safe pacing & frequency caps (high fill + strong eCPM without hurting UX)
    const val APP_OPEN_CACHE_MAX_MS = 4L * 60L * 60L * 1000L   // 4 hours (AdMob recommended max)
    const val APP_OPEN_MIN_BACKGROUND_MS = 20_000L             // 20 seconds away before resume ad
    const val FULL_SCREEN_COOLDOWN_MS = 60_000L                // Min 60s between full-screen ads
    const val TAB_SWITCHES_PER_INTERSTITIAL = 3                // Show interstitial every 3 tab switches
    const val PRIORITY_PASS_DURATION_MS = 2L * 60L * 60L * 1000L // 2h priority pass per Rewarded Ad

    // SharedPreferences keys
    const val PREFS_NAME = "motion_video_ads_prefs"
    const val KEY_PRIORITY_PASS_UNTIL_MS = "priority_pass_until_ms"
    const val KEY_REWARDED_COUNT = "rewarded_watch_count"
}
