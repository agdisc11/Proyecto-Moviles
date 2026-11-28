package com.upchiapas.kt_demohilt.core.permissions

import android.Manifest

/**
 * Permisos en runtime requeridos por Andara, agrupados por flujo.
 *
 * Nota: [Manifest.permission.VIBRATE] es un permiso "normal" (se concede en la
 * instalación, no en runtime), por eso no aparece en las listas de runtime.
 */
object AppPermissions {

    /** Ubicación precisa + aproximada (recorrido GPS en tiempo real y proximidad). */
    val location: Array<String> = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )

    /** Cámara (fotografiar lugares / establecimientos). */
    val camera: Array<String> = arrayOf(Manifest.permission.CAMERA)

    /** Actividad física (podómetro). Solo se pide en API 29+. */
    val activityRecognition: Array<String> = arrayOf(Manifest.permission.ACTIVITY_RECOGNITION)

    /** Notificaciones push (Android 13+). */
    val notifications: Array<String> = arrayOf(Manifest.permission.POST_NOTIFICATIONS)

    /** Todos los permisos runtime que la app puede solicitar. */
    val all: List<String> =
        (location + camera + activityRecognition + notifications).distinct()

    /** Texto de rationale para la pantalla de permisos. */
    val rationale: Map<String, String> = mapOf(
        Manifest.permission.ACCESS_FINE_LOCATION to
            "Andara necesita tu ubicación precisa para registrar tu recorrido " +
                "y avisarte de lugares y ofertas cercanos.",
        Manifest.permission.ACCESS_COARSE_LOCATION to
            "Andara usa tu ubicación aproximada para mostrarte ofertas y lugares cercanos.",
        Manifest.permission.CAMERA to
            "Andara usa la cámara para fotografiar los lugares que guardas.",
        Manifest.permission.ACTIVITY_RECOGNITION to
            "Andara cuenta tus pasos para medir tu actividad durante el recorrido.",
        Manifest.permission.POST_NOTIFICATIONS to
            "Andara te avisa de ofertas y lugares cercanos con notificaciones.",
    )
}
