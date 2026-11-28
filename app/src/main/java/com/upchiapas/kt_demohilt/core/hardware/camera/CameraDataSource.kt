package com.upchiapas.kt_demohilt.core.hardware.camera

import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import java.io.File

/**
 * Acceso directo a la cámara (CameraX). Vive en la capa de datos; los
 * `RepositoryImpl` son los únicos consumidores.
 */
interface CameraDataSource {

    /**
     * Vincula la cámara trasera al [PreviewView] y devuelve el [ImageCapture]
     * listo para capturar. Debe invocarse en el hilo principal.
     */
    suspend fun prepareCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
    ): Result<ImageCapture>

    /** Captura una fotografía y la guarda en [outputFile]. */
    suspend fun takePicture(imageCapture: ImageCapture, outputFile: File): Result<Uri>
}
