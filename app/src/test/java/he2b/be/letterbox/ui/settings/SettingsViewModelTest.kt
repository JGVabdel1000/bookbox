package he2b.be.letterbox.ui.settings

import android.app.Application
import he2b.be.letterbox.data.preferences.LanguageMode
import he2b.be.letterbox.data.preferences.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * Tests unitaires pour SettingsViewModel
 * 
 * Note: Ces tests vérifient la structure et l'initialisation du ViewModel.
 * Les tests d'intégration complets avec DataStore sont dans androidTest.
 */
@RunWith(RobolectricTestRunner::class)
class SettingsViewModelTest {

    private lateinit var viewModel: SettingsViewModel
    private lateinit var application: Application

    @Before
    fun setup() {
        application = RuntimeEnvironment.getApplication()
        viewModel = SettingsViewModel(application)
    }

    @Test
    fun viewModelIsInitialized() {
        assertNotNull(viewModel)
    }

    @Test
    fun themeModeFlowExists() = runTest {
        // Vérifier que le Flow existe et peut être collecté
        assertNotNull(viewModel.themeMode)
        val themeMode = viewModel.themeMode.first()
        assertNotNull(themeMode)
    }

    @Test
    fun languageModeFlowExists() = runTest {
        // Vérifier que le Flow existe et peut être collecté
        assertNotNull(viewModel.languageMode)
        val languageMode = viewModel.languageMode.first()
        assertNotNull(languageMode)
    }

    @Test
    fun setThemeModeMethodExists() {
        // Vérifier que la méthode existe et peut être appelée sans erreur
        viewModel.setThemeMode(ThemeMode.DARK)
        viewModel.setThemeMode(ThemeMode.LIGHT)
        viewModel.setThemeMode(ThemeMode.SYSTEM)
    }

    @Test
    fun setLanguageModeMethodExists() {
        // Vérifier que la méthode existe et peut être appelée sans erreur
        viewModel.setLanguageMode(LanguageMode.FRENCH)
        viewModel.setLanguageMode(LanguageMode.ENGLISH)
    }

    @Test
    fun allThemeModesAreValid() {
        val modes = listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM)
        modes.forEach { mode ->
            assertNotNull(mode)
        }
    }

    @Test
    fun allLanguageModesAreValid() {
        val modes = listOf(LanguageMode.ENGLISH, LanguageMode.FRENCH)
        modes.forEach { mode ->
            assertNotNull(mode)
        }
    }
}
