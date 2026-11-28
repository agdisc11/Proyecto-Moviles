package com.upchiapas.kt_demohilt.core.hardware.sensor

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.SensorEventBuilder
import org.robolectric.shadows.ShadowSensor
import org.robolectric.shadows.ShadowSensorManager

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class SensorDataSourceImplTest {

    @Test
    fun `emits step sample when a step counter event arrives`() = runBlocking {
        val context: Context = RuntimeEnvironment.getApplication()
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val shadow: ShadowSensorManager = Shadows.shadowOf(sensorManager)
        val sensor = ShadowSensor.newInstance(Sensor.TYPE_STEP_COUNTER)
        shadow.addSensor(sensor)

        val dataSource = SensorDataSourceImpl(context)

        val deferred = CompletableDeferred<StepSample>()
        val job = launch { dataSource.stepCount.collect { deferred.complete(it) } }

        withTimeout(5_000) {
            while (shadow.listeners.isEmpty()) delay(10)
        }
        val listener = shadow.listeners.first()

        val event = SensorEventBuilder.newBuilder()
            .setSensor(sensor)
            .setValues(floatArrayOf(42f))
            .setTimestamp(1_000L * 1_000_000L)
            .build()
        shadow.sendSensorEventToListeners(event)

        val sample = withTimeout(5_000) { deferred.await() }
        assertEquals(42, sample.steps)
        job.cancel()
    }
}
