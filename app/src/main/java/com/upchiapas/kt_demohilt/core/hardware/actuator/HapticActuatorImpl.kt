package com.upchiapas.kt_demohilt.core.hardware.actuator

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay

@Singleton
class HapticActuatorImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : HapticActuator {

    override suspend fun confirm() = vibrate(longArrayOf(0, 60, 40, 60))

    override suspend fun proximityAlert() = vibrate(longArrayOf(0, 80, 60, 80, 60, 80))

    private suspend fun vibrate(pattern: LongArray) {
        val vibrator = getVibrator() ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
            // Pausa para que el patrón táctil sea perceptible; si la coroutine se
            // cancela a mitad, el finally detiene la vibración de inmediato.
            delay(pattern.sum())
        } finally {
            vibrator.cancel()
        }
    }

    private fun getVibrator(): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
}
