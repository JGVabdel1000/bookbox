package he2b.be.letterbox.ui.settings

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import he2b.be.letterbox.data.preferences.LanguageMode
import he2b.be.letterbox.data.preferences.LanguagePreferences
import he2b.be.letterbox.data.preferences.ThemeMode
import he2b.be.letterbox.data.preferences.ThemePreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

/**
 * Instrumented tests for SettingsViewModel
 * 
 * These tests use DataStore to test interactions
 * between the ViewModel and theme and language preferences
 */
@RunWith(AndroidJUnit4::class)
class SettingsViewModelTest {

    private lateinit var viewModel: SettingsViewModel
    private lateinit var application: Application
    private lateinit var themePreferences: ThemePreferences
    private lateinit var languagePreferences: LanguagePreferences

    @Before
    fun setup() = runBlocking {
        application = ApplicationProvider.getApplicationContext()
        themePreferences = ThemePreferences(application)
        languagePreferences = LanguagePreferences(application)
        
        // Reset preferences before each test
        clearPreferences()
        
        viewModel = SettingsViewModel(application)
    }

    @After
    fun tearDown() = runBlocking {
        // Clean preferences after each test
        clearPreferences()
    }
    
    private suspend fun clearPreferences() {
        // Reset theme to SYSTEM
        themePreferences.setThemeMode(ThemeMode.SYSTEM)
        // Reset language to ENGLISH
        languagePreferences.setLanguageMode(LanguageMode.ENGLISH)
    }

    @Test
    fun testInitialThemeModeIsSystem() = runBlocking {
        val themeMode = viewModel.themeMode.first()
        assertEquals(ThemeMode.SYSTEM, themeMode)
    }

    @Test
    fun testInitialLanguageModeIsEnglish() = runBlocking {
        val languageMode = viewModel.languageMode.first()
        assertEquals(LanguageMode.ENGLISH, languageMode)
    }

    @Test
    fun testSetThemeModeUpdatesThemeToLight() = runBlocking {
        viewModel.setThemeMode(ThemeMode.LIGHT)
        
        // Wait for the change to propagate
        val themeMode = viewModel.themeMode.first { it == ThemeMode.LIGHT }
        assertEquals(ThemeMode.LIGHT, themeMode)
        
        // Verify in preferences
        val themeFromPreferences = themePreferences.themeModeFlow.first()
        assertEquals(ThemeMode.LIGHT, themeFromPreferences)
    }

    @Test
    fun testSetThemeModeUpdatesThemeToDark() = runBlocking {
        viewModel.setThemeMode(ThemeMode.DARK)
        
        val themeMode = viewModel.themeMode.first { it == ThemeMode.DARK }
        assertEquals(ThemeMode.DARK, themeMode)
        
        // Verify in preferences
        val themeFromPreferences = themePreferences.themeModeFlow.first()
        assertEquals(ThemeMode.DARK, themeFromPreferences)
    }

    @Test
    fun testSetThemeModeUpdatesThemeToSystem() = runBlocking {
        // First change to LIGHT
        viewModel.setThemeMode(ThemeMode.LIGHT)
        viewModel.themeMode.first { it == ThemeMode.LIGHT }
        
        // Then return to SYSTEM
        viewModel.setThemeMode(ThemeMode.SYSTEM)
        val themeMode = viewModel.themeMode.first { it == ThemeMode.SYSTEM }
        assertEquals(ThemeMode.SYSTEM, themeMode)
        
        // Verify in preferences
        val themeFromPreferences = themePreferences.themeModeFlow.first()
        assertEquals(ThemeMode.SYSTEM, themeFromPreferences)
    }

    @Test
    fun testSetLanguageModeUpdatesLanguageToFrench() = runBlocking {
        viewModel.setLanguageMode(LanguageMode.FRENCH)
        
        // Wait for the change to propagate
        val languageMode = viewModel.languageMode.first { it == LanguageMode.FRENCH }
        assertEquals(LanguageMode.FRENCH, languageMode)
        
        // Verify in preferences
        val languageFromPreferences = languagePreferences.languageModeFlow.first()
        assertEquals(LanguageMode.FRENCH, languageFromPreferences)
    }

    @Test
    fun testSetLanguageModeUpdatesLanguageToEnglish() = runBlocking {
        // First change to FRENCH
        viewModel.setLanguageMode(LanguageMode.FRENCH)
        viewModel.languageMode.first { it == LanguageMode.FRENCH }
        
        // Then return to ENGLISH
        viewModel.setLanguageMode(LanguageMode.ENGLISH)
        val languageMode = viewModel.languageMode.first { it == LanguageMode.ENGLISH }
        assertEquals(LanguageMode.ENGLISH, languageMode)
        
        // Verify in preferences
        val languageFromPreferences = languagePreferences.languageModeFlow.first()
        assertEquals(LanguageMode.ENGLISH, languageFromPreferences)
    }

    @Test
    fun testThemeModeChangesAreObserved() = runBlocking {
        val initialTheme = viewModel.themeMode.first()
        assertEquals(ThemeMode.SYSTEM, initialTheme)
        
        // Change theme
        viewModel.setThemeMode(ThemeMode.DARK)
        val updatedTheme = viewModel.themeMode.first { it == ThemeMode.DARK }
        assertEquals(ThemeMode.DARK, updatedTheme)
        
        // Changer encore
        viewModel.setThemeMode(ThemeMode.LIGHT)
        val finalTheme = viewModel.themeMode.first { it == ThemeMode.LIGHT }
        assertEquals(ThemeMode.LIGHT, finalTheme)
    }

    @Test
    fun testLanguageModeChangesAreObserved() = runBlocking {
        val initialLanguage = viewModel.languageMode.first()
        assertEquals(LanguageMode.ENGLISH, initialLanguage)
        
        // Changer la langue
        viewModel.setLanguageMode(LanguageMode.FRENCH)
        val updatedLanguage = viewModel.languageMode.first { it == LanguageMode.FRENCH }
        assertEquals(LanguageMode.FRENCH, updatedLanguage)
        
        // Changer encore
        viewModel.setLanguageMode(LanguageMode.ENGLISH)
        val finalLanguage = viewModel.languageMode.first { it == LanguageMode.ENGLISH }
        assertEquals(LanguageMode.ENGLISH, finalLanguage)
    }

    @Test
    fun testThemeAndLanguageCanBeChangedIndependently() = runBlocking {
        // Change theme
        viewModel.setThemeMode(ThemeMode.DARK)
        val theme = viewModel.themeMode.first { it == ThemeMode.DARK }
        assertEquals(ThemeMode.DARK, theme)
        
        // Change language (theme should remain DARK)
        viewModel.setLanguageMode(LanguageMode.FRENCH)
        val language = viewModel.languageMode.first { it == LanguageMode.FRENCH }
        assertEquals(LanguageMode.FRENCH, language)
        
        // Verify that theme is still DARK
        val themeAfter = viewModel.themeMode.first()
        assertEquals(ThemeMode.DARK, themeAfter)
    }
}
