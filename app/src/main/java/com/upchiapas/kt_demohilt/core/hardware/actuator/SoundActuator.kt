package com.upchiapas.kt_demohilt.core.hardware.actuator

/**
 * Feedback sonoro (ToneGenerator / MediaPlayer). Vive en la capa de datos.
 */
interface SoundActuator {

    /** Tono corto de confirmación. */
    suspend fun confirm()

    /** Tono de alerta de proximidad. */
    suspend fun proximityAlert()
}
