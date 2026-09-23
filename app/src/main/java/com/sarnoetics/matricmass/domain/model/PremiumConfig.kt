package com.sarnoetics.matricmass.domain.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Global Premium Feature Configuration for MetricMass.
 * 
 * Master Feature Flag:
 * - isPremiumFeatureRolledOut: Master kill-switch for all premium gating/icons.
 *   When FALSE: All features are 100% FREE for all users, no gating, no pro badges, no paywalls.
 *   When TRUE: Premium system activates based on user subscription (isPremiumUnlocked) and individual gating flags.
 */
object PremiumConfig {
    // MASTER SWITCH: Set to false while in launch/free beta. Toggle to true when ready to monetize.
    private val _isPremiumFeatureRolledOut = MutableStateFlow(false)
    val isPremiumFeatureRolledOut: StateFlow<Boolean> = _isPremiumFeatureRolledOut.asStateFlow()

    // Current user premium status (false = Free Tier, true = Pro Tier)
    private val _isPremiumUnlocked = MutableStateFlow(false)
    val isPremiumUnlocked: StateFlow<Boolean> = _isPremiumUnlocked.asStateFlow()

    // Flag to manage visibility of the Premium Pricing & Feature section
    private val _isPremiumSectionVisible = MutableStateFlow(false)
    val isPremiumSectionVisible: StateFlow<Boolean> = _isPremiumSectionVisible.asStateFlow()

    // Configurable visibility flags for individual feature gating (active only when rollout is TRUE)
    var showNutritionGating: Boolean = true
    var showProgressGating: Boolean = true
    var showExportGating: Boolean = false // Always accessible
    var showOneRmGating: Boolean = true

    /**
     * Helper functions to determine whether a specific feature is currently gated.
     * If rollout is false, nothing is ever gated.
     */
    fun isNutritionGated(unlocked: Boolean): Boolean {
        return _isPremiumFeatureRolledOut.value && !unlocked && showNutritionGating
    }

    fun isProgressGated(unlocked: Boolean): Boolean {
        return _isPremiumFeatureRolledOut.value && !unlocked && showProgressGating
    }

    fun isOneRmGated(unlocked: Boolean): Boolean {
        return _isPremiumFeatureRolledOut.value && !unlocked && showOneRmGating
    }

    fun setPremiumFeatureRolledOut(rolledOut: Boolean) {
        _isPremiumFeatureRolledOut.value = rolledOut
    }

    fun setPremiumUnlocked(unlocked: Boolean) {
        _isPremiumUnlocked.value = unlocked
    }

    fun setPremiumSectionVisible(visible: Boolean) {
        _isPremiumSectionVisible.value = visible
    }
}
