package com.example.ads

/**
 * Centralized AdMob configuration for the Free Version.
 * All IDs match the publisher's AdMob dashboard (ca-app-pub-7463297479533478).
 */
object AdMobConfig {
    const val ADS_ENABLED: Boolean = true

    // App ID (also configured in AndroidManifest.xml)
    const val APP_ID: String = "ca-app-pub-7463297479533478~7812097591"

    // Banner ad units
    const val BANNER_PRIMARY_ID: String = "ca-app-pub-7463297479533478/2367644311"
    const val BANNER_SECONDARY_ID: String = "ca-app-pub-7463297479533478/6517081814"

    // Full-screen & native ad units
    const val APP_OPEN_ID: String = "ca-app-pub-7463297479533478/9054695372"
    const val INTERSTITIAL_ID: String = "ca-app-pub-7463297479533478/1102045552"
    const val NATIVE_ADVANCED_ID: String = "ca-app-pub-7463297479533478/7366209182"
    const val REWARDED_ID: String = "ca-app-pub-7463297479533478/7475882219"
    const val REWARDED_INTERSTITIAL_ID: String = "ca-app-pub-7463297479533478/4951024754"

    // Frequency controls (balance high fill/revenue with smooth UX & AdMob policy compliance)
    const val INTERSTITIAL_COOLDOWN_MS: Long = 45_000L
    const val APP_OPEN_COOLDOWN_MS: Long = 60_000L
    const val PREMIUM_POPUP_INTERVAL_MS: Long = 180_000L // 3 minutes

    // Premium Lifetime upgrade contact details
    const val PREMIUM_PRICE_LABEL: String = "৯৯০ টাকা"
    const val WHATSAPP_DISPLAY_NUMBER: String = "01601188166"
    const val WHATSAPP_E164_NUMBER: String = "8801601188166"
}
