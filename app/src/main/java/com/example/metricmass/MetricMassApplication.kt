package com.example.metricmass

import android.app.Application
import com.example.metricmass.data.db.AppContainer
import com.example.metricmass.data.db.AppContainerImpl

class MetricMassApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainerImpl(this)
    }
}
