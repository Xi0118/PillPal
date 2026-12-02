package com.pillpal.ui.screens.scan

import androidx.camera.core.ImageProxy
import androidx.lifecycle.ViewModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.pillpal.domain.MedicineLabelParser
import com.pillpal.domain.model.ParsedMedicineLabel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

enum class ScanStatus { READY, READING, ERROR, SUCCESS }

data class ScanUiState(
    val permissionGranted: Boolean? = null,
    val status: ScanStatus = ScanStatus.READY,
    val parsed: ParsedMedicineLabel? = null
)

@HiltViewModel
class ScanViewModel @Inject constructor() : ViewModel() {

    private val recognizer: TextRecognizer =
        TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())

    private val parser = MedicineLabelParser

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    fun onPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(permissionGranted = granted) }
    }

    fun recognize(imageProxy: ImageProxy) {
        _uiState.update { it.copy(status = ScanStatus.READING) }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            _uiState.update { it.copy(status = ScanStatus.ERROR) }
            return
        }

        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                imageProxy.close()
                val parsed = parser.parse(visionText.text)
                if (parsed.isEmpty) {
                    _uiState.update { it.copy(status = ScanStatus.ERROR) }
                } else {
                    _uiState.update { it.copy(status = ScanStatus.SUCCESS, parsed = parsed) }
                }
            }
            .addOnFailureListener {
                imageProxy.close()
                _uiState.update { it.copy(status = ScanStatus.ERROR) }
            }
    }

    fun onCaptureError() {
        _uiState.update { it.copy(status = ScanStatus.ERROR) }
    }

    fun reset() {
        _uiState.update { it.copy(status = ScanStatus.READY, parsed = null) }
    }
}
