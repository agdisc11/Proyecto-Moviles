package com.upchiapas.kt_demohilt.core.hardware.actuator

import android.media.AudioManager
import android.media.ToneGenerator
import jakarta.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay

@Singleton
class SoundActuatorImpl @Inject constructor() : SoundActuator {

    override suspend fun confirm() = play(ToneGenerator.TONE_PROP_BEEP, 120)

    override suspend fun proximityAlert() = play(ToneGenerator.TONE_PROP_ACK, 220)

    private suspend fun play(tone: Int, durationMillis: Int) {
        var generator: ToneGenerator? = null
        try {
            generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, VOLUME_PERCENT)
            generator.startTone(tone, durationMillis)
            delay(durationMillis.toLong())
        } finally {
            // Liberar el recurso nativo garantizado, incluso si se cancela la coroutine.
            generator?.release()
        }
    }

    private companion object {
        const val VOLUME_PERCENT = 80
    }
}
