package com.sarnoetics.matricmass.domain.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Global App & Advertising Configuration for MetricMass.
 * 
 * Controls:
 * - isAdsEnabled: Master switch for AdMob ads across the app.
 * - isRateUsVisible: Visibility of the "Rate Us on Play Store" button.
 * - privacyPolicyUrl: Fallback URL for web privacy policy.
 * - exerciseLogsCount: Counter tracking completed exercises for ad frequency.
 */
object AppConfig {
    // Master AdMob Kill-Switch (true = Ads show as per frequency/triggers, false = Ads completely disabled)
    private val _isAdsEnabled = MutableStateFlow(true)
    val isAdsEnabled: StateFlow<Boolean> = _isAdsEnabled.asStateFlow()

    // Rate Us visibility flag
    private val _isRateUsVisible = MutableStateFlow(true)
    val isRateUsVisible: StateFlow<Boolean> = _isRateUsVisible.asStateFlow()

    // Achievements & PR Records visibility flag
    private val _isAchievementsVisible = MutableStateFlow(true)
    val isAchievementsVisible: StateFlow<Boolean> = _isAchievementsVisible.asStateFlow()

    // Exercise logging counter to show ad after every 2 completed exercise logs
    private val _exerciseLogsSinceLastAd = MutableStateFlow(0)
    val exerciseLogsSinceLastAd: StateFlow<Int> = _exerciseLogsSinceLastAd.asStateFlow()

    // Privacy Policy URL (can be customized for your website or github doc)
    var privacyPolicyUrl: String = "https://metricmass.app/privacy-policy"

    fun setAdsEnabled(enabled: Boolean) {
        _isAdsEnabled.value = enabled
    }

    fun setRateUsVisible(visible: Boolean) {
        _isRateUsVisible.value = visible
    }

    fun setAchievementsVisible(visible: Boolean) {
        _isAchievementsVisible.value = visible
    }

    /**
     * Increments exercise counter and returns true if an interstitial ad should be triggered (every 2 exercises).
     */
    fun onExerciseLogged(): Boolean {
        if (!_isAdsEnabled.value) return false
        val newCount = _exerciseLogsSinceLastAd.value + 1
        _exerciseLogsSinceLastAd.value = newCount
        return if (newCount >= 2) {
            _exerciseLogsSinceLastAd.value = 0
            true
        } else {
            false
        }
    }
}
