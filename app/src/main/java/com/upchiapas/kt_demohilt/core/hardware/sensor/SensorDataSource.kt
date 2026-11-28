package com.upchiapas.kt_demohilt.core.hardware.sensor

import kotlinx.coroutines.flow.Flow

/**
 * Acceso directo al podómetro / sensores (SensorManager). Vive en la capa de
 * datos; los `RepositoryImpl` son los únicos consumidores.
 */
interface SensorDataSource {

    /** Flujo compartido de pasos. */
    val stepCount: Flow<StepSample>
}
