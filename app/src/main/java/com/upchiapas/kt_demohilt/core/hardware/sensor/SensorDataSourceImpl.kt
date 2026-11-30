package com.upchiapas.kt_demohilt.core.hardware.sensor

import android.util.Log
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.shareIn

@Singleton
class SensorDataSourceImpl @Inject constructor(
    @ApplicationContext context: Context,
) : SensorDataSource {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    override val stepCount: Flow<StepSample> = callbackFlow {
        // Preferir STEP_COUNTER (acumulado) y usar STEP_DETECTOR como fallback.
        val counter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        val detector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        val sensor = counter ?: detector

        if (sensor == null) {
            close(Exception("No hay sensor de pasos disponible"))
            return@callbackFlow
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                // event.values se reutiliza entre eventos: clonar antes de publicar.
                val values = event.values.clone()
                val steps = if (event.sensor.type == Sensor.TYPE_STEP_COUNTER) {
                    values.firstOrNull()?.toInt() ?: 0
                } else {
                    1 // STEP_DETECTOR: cada evento = un paso
                }
                trySend(StepSample(steps = steps, timestampMillis = event.timestamp / 1_000_000L))
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
        }

        val registered = sensorManager.registerListener(
            listener,
            sensor,
            SensorManager.SENSOR_DELAY_NORMAL,
        )

        awaitClose {
            if (registered) sensorManager.unregisterListener(listener)
        }
    }
        // Sin esto, el error rompe el scope de shareIn y cierra la app entera.
        .catch { e -> Log.w("SensorDataSource", "Sensor de pasos no disponible: ${e.message}") }
        .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)
}
