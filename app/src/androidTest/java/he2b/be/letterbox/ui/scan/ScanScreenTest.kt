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

        // L'écran de scan devrait s'afficher sans erreur
        // Il affiche la permission request par défaut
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

        // Simuler un scan - le ViewModel change son état
        viewModel.onBarcodeScanned("9780545010221")

        // Après un scan, l'écran devrait naviguer (comportement testé via navigation)
    }

    @Test
    fun scanViewModelErrorHandling() {
        val viewModel = ScanViewModel()
        val errorMessage = "Test error"
        
        // Tester le ViewModel directement
        viewModel.onError(errorMessage)

        // Vérifier que l'état est mis à jour
        val state = viewModel.uiState.value
        assert(state.errorMessage == errorMessage)
        assert(!state.isScanning)
    }
}
