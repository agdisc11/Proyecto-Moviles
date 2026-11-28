package com.upchiapas.kt_demohilt.core.hardware.sensor

/**
 * Lectura de podómetro.
 *
 * @param steps pasos acumulados (si el sensor es `TYPE_STEP_COUNTER`) o `1`
 *   por evento (si es `TYPE_STEP_DETECTOR`).
 */
data class StepSample(
    val steps: Int,
    val timestampMillis: Long,
)
