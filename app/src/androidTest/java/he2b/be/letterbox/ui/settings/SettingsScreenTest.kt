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

        // Verify that the "Settings" title is displayed
        composeTestRule.onNodeWithText("Settings", substring = true)
            .assertExists()
    }

    @Test
    fun settingsScreenDisplaysThemeOptions() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        
        composeTestRule.setContent {
            SettingsScreen(viewModel = SettingsViewModel(application))
        }

        // Verify that theme options are displayed
        composeTestRule.onNodeWithText("Theme", substring = true)
            .assertExists()
    }

    @Test
    fun settingsScreenDisplaysLanguageOptions() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        
        composeTestRule.setContent {
            SettingsScreen(viewModel = SettingsViewModel(application))
        }

        // Verify that language options are displayed
        composeTestRule.onNodeWithText("Language", substring = true)
            .assertExists()
    }

    @Test
    fun settingsScreenThemeCanBeClicked() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        
        composeTestRule.setContent {
            SettingsScreen(viewModel = SettingsViewModel(application))
        }

        // Click on theme option
        composeTestRule.onNodeWithText("Theme", substring = true)
            .performClick()

        // Theme options should be displayed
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
