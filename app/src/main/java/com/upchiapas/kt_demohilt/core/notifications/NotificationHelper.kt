package com.upchiapas.kt_demohilt.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationHelper {

    const val CHANNEL_ID = "andara_general"

    /** Datos que manda la API en el push de una oferta nueva. */
    const val EXTRA_TYPE = "type"
    const val EXTRA_OFFER_ID = "offerId"
    const val CHANNEL_NAME = "Notificaciones de Andara"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Alertas de proximidad, ofertas y actividad"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
