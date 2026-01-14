package he2b.be.letterbox.ui.settings

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun settingsScreenDisplaysTitle() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        
        composeTestRule.setContent {
            SettingsScreen(viewModel = SettingsViewModel(application))
        }

        // Vérifier que le titre "Settings" est affiché
        composeTestRule.onNodeWithText("Settings", substring = true)
            .assertExists()
    }

    @Test
    fun settingsScreenDisplaysThemeOptions() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        
        composeTestRule.setContent {
            SettingsScreen(viewModel = SettingsViewModel(application))
        }

        // Vérifier que les options de thème sont affichées
        composeTestRule.onNodeWithText("Theme", substring = true)
            .assertExists()
    }

    @Test
    fun settingsScreenDisplaysLanguageOptions() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        
        composeTestRule.setContent {
            SettingsScreen(viewModel = SettingsViewModel(application))
        }

        // Vérifier que les options de langue sont affichées
        composeTestRule.onNodeWithText("Language", substring = true)
            .assertExists()
    }

    @Test
    fun settingsScreenThemeCanBeClicked() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        
        composeTestRule.setContent {
            SettingsScreen(viewModel = SettingsViewModel(application))
        }

        // Cliquer sur l'option de thème
        composeTestRule.onNodeWithText("Theme", substring = true)
            .performClick()

        // Les options de thème devraient s'afficher
    }

    @Test
    fun settingsScreenLanguageCanBeClicked() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        
        composeTestRule.setContent {
            SettingsScreen(viewModel = SettingsViewModel(application))
        }

        // Cliquer sur l'option de langue
        composeTestRule.onNodeWithText("Language", substring = true)
            .performClick()

        // Les options de langue devraient s'afficher
    }
}
