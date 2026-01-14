package he2b.be.letterbox.ui.scan

data class ScanUiState(
    val scannedIsbn: String? = null,
    val isScanning: Boolean = true,
    val errorMessage: String? = null
)