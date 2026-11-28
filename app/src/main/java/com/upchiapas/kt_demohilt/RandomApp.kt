package com.upchiapas.kt_demohilt

import android.app.Application
import android.content.Context
import com.upchiapas.kt_demohilt.core.notifications.NotificationHelper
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

        // Canal de notificaciones (FCM)
        NotificationHelper.createChannel(this)
    }
}
