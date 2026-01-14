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
 * Tests instrumentés pour SettingsViewModel
 * 
 * Ces tests utilisent DataStore pour tester les interactions
 * entre le ViewModel et les préférences de thème et langue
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
        
        // Réinitialiser les préférences avant chaque test
        clearPreferences()
        
        viewModel = SettingsViewModel(application)
    }

    @After
    fun tearDown() = runBlocking {
        // Nettoyer les préférences après chaque test
        clearPreferences()
    }
    
    private suspend fun clearPreferences() {
        // Réinitialiser le thème à SYSTEM
        themePreferences.setThemeMode(ThemeMode.SYSTEM)
        // Réinitialiser la langue à ENGLISH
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
        
        // Attendre que le changement soit propagé
        val themeMode = viewModel.themeMode.first { it == ThemeMode.LIGHT }
        assertEquals(ThemeMode.LIGHT, themeMode)
        
        // Vérifier dans les préférences
        val themeFromPreferences = themePreferences.themeModeFlow.first()
        assertEquals(ThemeMode.LIGHT, themeFromPreferences)
    }

    @Test
    fun testSetThemeModeUpdatesThemeToDark() = runBlocking {
        viewModel.setThemeMode(ThemeMode.DARK)
        
        val themeMode = viewModel.themeMode.first { it == ThemeMode.DARK }
        assertEquals(ThemeMode.DARK, themeMode)
        
        // Vérifier dans les préférences
        val themeFromPreferences = themePreferences.themeModeFlow.first()
        assertEquals(ThemeMode.DARK, themeFromPreferences)
    }

    @Test
    fun testSetThemeModeUpdatesThemeToSystem() = runBlocking {
        // D'abord changer à LIGHT
        viewModel.setThemeMode(ThemeMode.LIGHT)
        viewModel.themeMode.first { it == ThemeMode.LIGHT }
        
        // Puis revenir à SYSTEM
        viewModel.setThemeMode(ThemeMode.SYSTEM)
        val themeMode = viewModel.themeMode.first { it == ThemeMode.SYSTEM }
        assertEquals(ThemeMode.SYSTEM, themeMode)
        
        // Vérifier dans les préférences
        val themeFromPreferences = themePreferences.themeModeFlow.first()
        assertEquals(ThemeMode.SYSTEM, themeFromPreferences)
    }

    @Test
    fun testSetLanguageModeUpdatesLanguageToFrench() = runBlocking {
        viewModel.setLanguageMode(LanguageMode.FRENCH)
        
        // Attendre que le changement soit propagé
        val languageMode = viewModel.languageMode.first { it == LanguageMode.FRENCH }
        assertEquals(LanguageMode.FRENCH, languageMode)
        
        // Vérifier dans les préférences
        val languageFromPreferences = languagePreferences.languageModeFlow.first()
        assertEquals(LanguageMode.FRENCH, languageFromPreferences)
    }

    @Test
    fun testSetLanguageModeUpdatesLanguageToEnglish() = runBlocking {
        // D'abord changer à FRENCH
        viewModel.setLanguageMode(LanguageMode.FRENCH)
        viewModel.languageMode.first { it == LanguageMode.FRENCH }
        
        // Puis revenir à ENGLISH
        viewModel.setLanguageMode(LanguageMode.ENGLISH)
        val languageMode = viewModel.languageMode.first { it == LanguageMode.ENGLISH }
        assertEquals(LanguageMode.ENGLISH, languageMode)
        
        // Vérifier dans les préférences
        val languageFromPreferences = languagePreferences.languageModeFlow.first()
        assertEquals(LanguageMode.ENGLISH, languageFromPreferences)
    }

    @Test
    fun testThemeModeChangesAreObserved() = runBlocking {
        val initialTheme = viewModel.themeMode.first()
        assertEquals(ThemeMode.SYSTEM, initialTheme)
        
        // Changer le thème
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
        // Changer le thème
        viewModel.setThemeMode(ThemeMode.DARK)
        val theme = viewModel.themeMode.first { it == ThemeMode.DARK }
        assertEquals(ThemeMode.DARK, theme)
        
        // Changer la langue (le thème devrait rester DARK)
        viewModel.setLanguageMode(LanguageMode.FRENCH)
        val language = viewModel.languageMode.first { it == LanguageMode.FRENCH }
        assertEquals(LanguageMode.FRENCH, language)
        
        // Vérifier que le thème est toujours DARK
        val themeAfter = viewModel.themeMode.first()
        assertEquals(ThemeMode.DARK, themeAfter)
    }
}
