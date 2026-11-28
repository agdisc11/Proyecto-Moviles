package com.upchiapas.kt_demohilt.features.explorer.domain.usecases

import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import com.upchiapas.kt_demohilt.core.hardware.camera.CameraDataSource
import jakarta.inject.Inject

/**
 * Vincula la cámara trasera al [PreviewView].
 *
 * Nota: el caso de uso de cámara depende directamente del `CameraDataSource`
 * (capa de datos) por ser intrínsecamente ligado al framework CameraX.
 */
class PrepareCameraUseCase @Inject constructor(
    private val cameraDataSource: CameraDataSource,
) {
    suspend operator fun invoke(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
    ): Result<ImageCapture> =
        cameraDataSource.prepareCamera(lifecycleOwner, previewView)
}
