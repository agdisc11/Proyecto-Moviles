package com.upchiapas.kt_demohilt

import android.app.Application
import android.content.Context
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration

@HiltAndroidApp
class RandomApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Configuración global de osmdroid: debe ejecutarse antes de inflar
        // cualquier MapView.
        Configuration.getInstance()
            .load(this, getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = packageName
    }
}
