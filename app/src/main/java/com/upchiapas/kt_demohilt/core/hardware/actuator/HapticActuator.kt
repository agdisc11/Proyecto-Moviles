package com.upchiapas.kt_demohilt.core.hardware.actuator

/**
 * Feedback táctil (Vibrator / VibratorManager). Vive en la capa de datos.
 */
interface HapticActuator {

    /** Vibración corta de confirmación (guardar lugar, meta alcanzada). */
    suspend fun confirm()

    /** Vibración doble al entrar en el radio de proximidad. */
    suspend fun proximityAlert()
}
