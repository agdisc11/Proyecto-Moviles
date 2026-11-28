package com.upchiapas.kt_demohilt.features.explorer.domain.usecases

import android.net.Uri
import androidx.camera.core.ImageCapture
import com.upchiapas.kt_demohilt.core.hardware.camera.CameraDataSource
import jakarta.inject.Inject
import java.io.File

/**
 * Captura una fotografía y la guarda en [outputFile].
 *
 * Nota: depende del `CameraDataSource` (capa de datos) por ser intrínsecamente
 * ligado al framework CameraX.
 */
class CapturePhotoUseCase @Inject constructor(
    private val cameraDataSource: CameraDataSource,
) {
    suspend operator fun invoke(
        imageCapture: ImageCapture,
        outputFile: File,
    ): Result<Uri> = cameraDataSource.takePicture(imageCapture, outputFile)
}
