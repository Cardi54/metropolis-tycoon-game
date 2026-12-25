package com.example.game.monetization

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class RewardedPlacement {
    BOOST_2X_INCOME,
    DOUBLE_OFFLINE_EARNINGS,
    BONUS_GEM_CHEST,
    EVENT_BONUS
}

enum class InterstitialPlacement {
    DISTRICT_UNLOCK_RETURN,
    PRESTIGE_COMPLETE,
    LONG_SESSION_BREAK
}

/**
 * Clean abstraction for Rewarded & Interstitial ads.
 * v1 uses DisabledAdService (ad-free). Later swap in an AdMobAdService implementation
 * without modifying gameplay or UI screens.
 */
interface AdService {
    val isEnabled: Boolean
    val isRewardedReady: StateFlow<Boolean>
    val adsRemoved: StateFlow<Boolean>

    fun initialize()
    fun setAdsRemoved(removed: Boolean)

    fun showRewarded(
        placement: RewardedPlacement,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit = {}
    )

    fun maybeShowInterstitial(
        placement: InterstitialPlacement,
        companyLevel: Int,
        sessionSeconds: Long,
        onFinished: () -> Unit = {}
    )
}

class DisabledAdService : AdService {
    private val _ready = MutableStateFlow(false)
    private val _removed = MutableStateFlow(false)

    override val isEnabled: Boolean = false
    override val isRewardedReady: StateFlow<Boolean> = _ready.asStateFlow()
    override val adsRemoved: StateFlow<Boolean> = _removed.asStateFlow()

    override fun initialize() = Unit

    override fun setAdsRemoved(removed: Boolean) {
        _removed.value = removed
    }

    override fun showRewarded(
        placement: RewardedPlacement,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit
    ) {
        // Never simulate fake ads or grant unearned fake-ad rewards
        onUnavailable()
    }

    override fun maybeShowInterstitial(
        placement: InterstitialPlacement,
        companyLevel: Int,
        sessionSeconds: Long,
        onFinished: () -> Unit
    ) {
        onFinished()
    }
}
