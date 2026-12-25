package com.example.game.monetization

/**
 * Central configuration for future standard Google Play monetization.
 * v1 ships strictly ad-free (adsEnabled = false, billingEnabled = false).
 *
 * When ready to enable AdMob / Google Play Billing:
 * 1. Add the real SDK dependencies in app/build.gradle.kts.
 * 2. Supply production IDs securely via BuildConfig / CI Secrets (never commit real keys).
 * 3. Swap DisabledAdService / NotConnectedBillingService for the real SDK implementations.
 */
object MonetizationConfig {
    const val ADS_ENABLED: Boolean = false
    const val BILLING_ENABLED: Boolean = false

    // Pacing guardrails so future ads never ruin player experience
    const val INTERSTITIAL_COOLDOWN_SEC: Long = 180L
    const val INTERSTITIAL_MIN_COMPANY_LEVEL: Int = 3
    const val INTERSTITIAL_MIN_SESSION_SEC: Long = 120L

    // Official Google AdMob Android TEST IDs (safe reference placeholders for future integration)
    const val TEST_ADMOB_APP_ID: String = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_REWARDED_AD_UNIT_ID: String = "ca-app-pub-3940256099942544/5224354917"
    const val TEST_INTERSTITIAL_AD_UNIT_ID: String = "ca-app-pub-3940256099942544/1033173712"

    // Standard Google Play Billing product SKUs (non-pay-to-win)
    const val SKU_REMOVE_ADS: String = "metropolis_remove_ads"
    const val SKU_STARTER_PACK: String = "metropolis_starter_pack"
    const val SKU_SKYLINE_COSMETICS: String = "metropolis_skyline_bundle"
}
