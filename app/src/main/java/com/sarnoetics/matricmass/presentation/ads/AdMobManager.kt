package com.sarnoetics.matricmass.presentation.ads

import android.app.Activity
import android.content.Context
import com.sarnoetics.matricmass.domain.model.AppConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

object AdMobManager {
    // Official Google sample test interstitial ad unit ID
    private const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    private var interstitialAd: InterstitialAd? = null
    private var isLoading = false

    fun initialize(context: Context) {
        try {
            MobileAds.initialize(context) {
                loadInterstitial(context)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadInterstitial(context: Context) {
        if (isLoading || interstitialAd != null) return
        if (!AppConfig.isAdsEnabled.value) return

        isLoading = true
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            TEST_INTERSTITIAL_AD_UNIT_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isLoading = false
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    interstitialAd = null
                    isLoading = false
                }
            }
        )
    }

    /**
     * Displays the full-screen interstitial ad if available and enabled.
     * Executes onAdClosed callback when the user finishes viewing the ad or if the ad is not ready.
     */
    fun showInterstitial(
        activity: Activity,
        onAdClosed: (completed: Boolean) -> Unit
    ) {
        if (!AppConfig.isAdsEnabled.value || interstitialAd == null) {
            // If ads are disabled or ad is not yet ready, proceed immediately
            loadInterstitial(activity)
            onAdClosed(true)
            return
        }

        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                loadInterstitial(activity)
                onAdClosed(true)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                loadInterstitial(activity)
                onAdClosed(true)
            }
        }

        interstitialAd?.show(activity)
    }
}
