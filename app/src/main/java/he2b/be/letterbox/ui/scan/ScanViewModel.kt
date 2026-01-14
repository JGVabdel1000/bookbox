package he2b.be.letterbox.ui.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for barcode scanner screen.
 * Manages:
 * - Scan state (scanning, scanned ISBN, error messages)
 * - Barcode result from ML Kit scanning
 */
class ScanViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    fun onBarcodeScanned(barcode: String) {
        _uiState.value = _uiState.value.copy(
            scannedIsbn = barcode,
            isScanning = false,
            errorMessage = null
        )
    }

    fun resetScan() {
        _uiState.value = ScanUiState(isScanning = true)
    }

    fun onError(message: String) {
        _uiState.value = _uiState.value.copy(
            errorMessage = message,
            isScanning = false
        )
    }
}