package he2b.be.letterbox.ui.scan

/**
 * UI state for barcode scanner screen.
 * Tracks scanned ISBN, scanning status, and error messages.
 */
data class ScanUiState(
    val scannedIsbn: String? = null,
    val isScanning: Boolean = true,
    val errorMessage: String? = null
)