package com.upchiapas.kt_demohilt.features.explorer.presentation.viewmodels

import android.content.Context
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.GeoPoint
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.SavedPlace
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.CapturePhotoUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.GetCurrentLocationUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.PrepareCameraUseCase
import com.upchiapas.kt_demohilt.features.explorer.domain.usecases.SavePlaceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SavePlaceUiState(
    val name: String = "",
    val note: String = "",
    val photoUri: String? = null,
    val location: GeoPoint? = null,
    val isCapturing: Boolean = false,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class SavePlaceViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prepareCameraUseCase: PrepareCameraUseCase,
    private val capturePhotoUseCase: CapturePhotoUseCase,
    private val getCurrentLocationUseCase: GetCurrentLocationUseCase,
    private val savePlaceUseCase: SavePlaceUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavePlaceUiState())
    val uiState = _uiState.asStateFlow()

    private var imageCapture: ImageCapture? = null

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }

    fun onNoteChange(value: String) = _uiState.update { it.copy(note = value) }

    fun prepareCamera(lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
        viewModelScope.launch {
            prepareCameraUseCase(lifecycleOwner, previewView)
                .onSuccess { imageCapture = it }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    fun capturePhoto() {
        val imageCapture = imageCapture ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isCapturing = true) }
            val file = File(context.cacheDir, "place_${System.currentTimeMillis()}.jpg")
            capturePhotoUseCase(imageCapture, file)
                .onSuccess { uri ->
                    _uiState.update { it.copy(photoUri = uri.toString(), isCapturing = false) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(error = e.message, isCapturing = false) }
                }
        }
    }

    fun locateAndSave() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            getCurrentLocationUseCase()
                .onSuccess { geo ->
                    val place = SavedPlace(
                        name = _uiState.value.name.ifBlank { "Lugar sin nombre" },
                        note = _uiState.value.note,
                        latitude = geo.latitude,
                        longitude = geo.longitude,
                        photoUri = _uiState.value.photoUri,
                    )
                    savePlaceUseCase(place)
                        .onSuccess { _uiState.update { it.copy(isSaving = false, saved = true) } }
                        .onFailure { e -> _uiState.update { it.copy(isSaving = false, error = e.message) } }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isSaving = false, error = e.message) }
                }
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }
}
