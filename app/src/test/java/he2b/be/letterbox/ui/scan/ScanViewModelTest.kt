package he2b.be.letterbox.ui.scan

import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests unitaires pour ScanViewModel
 * 
 * Note: Utilisation de .value directement car MutableStateFlow est synchrone
 */
@RunWith(RobolectricTestRunner::class)
class ScanViewModelTest {

    private lateinit var viewModel: ScanViewModel

    @Before
    fun setup() {
        viewModel = ScanViewModel()
    }

    @Test
    fun `test initial state is scanning`() {
        val state = viewModel.uiState.value
        
        assertTrue(state.isScanning)
        assertNull(state.scannedIsbn)
        assertNull(state.errorMessage)
    }

    @Test
    fun `test onBarcodeScanned updates state`() {
        val barcode = "1234567890"
        
        viewModel.onBarcodeScanned(barcode)
        val state = viewModel.uiState.value
        
        assertEquals(barcode, state.scannedIsbn)
        assertFalse(state.isScanning)
        assertNull(state.errorMessage)
    }

    @Test
    fun `test onBarcodeScanned with 13 digit ISBN`() {
        val barcode = "9781234567890"
        
        viewModel.onBarcodeScanned(barcode)
        val state = viewModel.uiState.value
        
        assertEquals(barcode, state.scannedIsbn)
        assertFalse(state.isScanning)
    }

    @Test
    fun `test resetScan resets to scanning state`() {
        viewModel.onBarcodeScanned("1234567890")
        viewModel.resetScan()
        val state = viewModel.uiState.value
        
        assertTrue(state.isScanning)
        assertNull(state.scannedIsbn)
        assertNull(state.errorMessage)
    }

    @Test
    fun `test onError sets error message and stops scanning`() {
        val errorMessage = "Camera error"
        
        viewModel.onError(errorMessage)
        val state = viewModel.uiState.value
        
        assertEquals(errorMessage, state.errorMessage)
        assertFalse(state.isScanning)
    }

    @Test
    fun `test multiple scans`() {
        viewModel.onBarcodeScanned("1111111111")
        assertEquals("1111111111", viewModel.uiState.value.scannedIsbn)
        
        viewModel.resetScan()
        assertTrue(viewModel.uiState.value.isScanning)
        
        viewModel.onBarcodeScanned("2222222222")
        assertEquals("2222222222", viewModel.uiState.value.scannedIsbn)
    }

    @Test
    fun `test error then scan`() {
        viewModel.onError("Error occurred")
        assertEquals("Error occurred", viewModel.uiState.value.errorMessage)
        
        viewModel.onBarcodeScanned("1234567890")
        val state = viewModel.uiState.value
        
        assertEquals("1234567890", state.scannedIsbn)
        assertNull(state.errorMessage)
    }

    @Test
    fun `test ScanUiState initial values`() {
        val state = ScanUiState()
        
        assertNull(state.scannedIsbn)
        assertTrue(state.isScanning)
        assertNull(state.errorMessage)
    }

    @Test
    fun `test ScanUiState with scanned ISBN`() {
        val state = ScanUiState(
            scannedIsbn = "1234567890",
            isScanning = false
        )
        
        assertEquals("1234567890", state.scannedIsbn)
        assertFalse(state.isScanning)
    }
}
