package com.sarnoetics.matricmass

import android.app.Application
import com.sarnoetics.matricmass.data.db.AppContainer
import com.sarnoetics.matricmass.data.db.AppContainerImpl
import com.sarnoetics.matricmass.presentation.ads.AdMobManager

class MetricMassApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainerImpl(this)
        AdMobManager.initialize(this)
    }
}

