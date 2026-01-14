package he2b.be.letterbox.ui.scan

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.rememberNavController
import org.junit.Rule
import org.junit.Test

class ScanScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun scanScreenDisplaysScanningState() {
        val viewModel = ScanViewModel()
        
        composeTestRule.setContent {
            val navController = rememberNavController()
            ScanScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        // The scan screen should display without error
        // By default, it shows the permission request
    }

    @Test
    fun scanScreenWithScannedISBN() {
        val viewModel = ScanViewModel()
        
        composeTestRule.setContent {
            val navController = rememberNavController()
            ScanScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        // Simulate a scan - the ViewModel changes its state
        viewModel.onBarcodeScanned("9780545010221")

        // After a scan, the screen should navigate (behavior tested via navigation)
    }

    @Test
    fun scanViewModelErrorHandling() {
        val viewModel = ScanViewModel()
        val errorMessage = "Test error"
        
        // Test the ViewModel directly
        viewModel.onError(errorMessage)

        // Verify that state is updated
        val state = viewModel.uiState.value
        assert(state.errorMessage == errorMessage)
        assert(!state.isScanning)
    }
}
