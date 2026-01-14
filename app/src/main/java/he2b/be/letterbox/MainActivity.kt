package he2b.be.letterbox

import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.rememberNavController
import he2b.be.letterbox.data.preferences.LanguageMode
import he2b.be.letterbox.data.preferences.LanguagePreferences
import he2b.be.letterbox.data.preferences.ThemeMode
import he2b.be.letterbox.data.preferences.ThemePreferences
import he2b.be.letterbox.ui.navigation.AppScaffold
import he2b.be.letterbox.ui.theme.LetterBoxTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Locale

/**
 * Main activity for the LetterBox application.
 * Handles:
 * - Language configuration and persistence
 * - Theme application (light/dark/system)
 * - Compose UI setup
 * - Activity lifecycle with language change detection
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Apply saved language before rendering UI to avoid flickering
        applyLanguageFromPreferences()

        setContent {
            val context = LocalContext.current
            val themePreferences = remember { ThemePreferences(context) }
            val languagePreferences = remember { LanguagePreferences(context) }
            
            // Observe theme and language changes from DataStore
            val themeMode by themePreferences.themeModeFlow.collectAsState(initial = ThemeMode.SYSTEM)
            val languageMode by languagePreferences.languageModeFlow.collectAsState(initial = LanguageMode.ENGLISH)
            
            // Track first composition to avoid unnecessary recreate() on initial render
            var isFirstComposition by remember { mutableStateOf(true) }
            
            // Detect language changes and recreate activity to apply new locale system-wide
            // Skip on first composition to prevent unnecessary recreate
            LaunchedEffect(languageMode) {
                if (!isFirstComposition) {
                    val currentLocale = getCurrentLocale()
                    val newLocale = languagePreferences.getLocaleForMode(languageMode)
                    
                    // If language changed, recreate activity to apply changes
                    if (currentLocale.language != newLocale.language) {
                        recreate()
                    }
                } else {
                    isFirstComposition = false
                }
            }
            
            // Determine dark mode based on user preference and system settings
            val systemInDarkTheme = isSystemInDarkTheme()
            val isDarkMode = when (themeMode) {
                ThemeMode.SYSTEM -> systemInDarkTheme
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            
            LetterBoxTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()
                AppScaffold(navController)
            }
        }
    }

    /**
     * Load saved language preference from DataStore and apply it.
     * Uses runBlocking because this must complete before UI is shown.
     */
    private fun applyLanguageFromPreferences() {
        val languagePreferences = LanguagePreferences(this)
        val languageMode = runBlocking {
            languagePreferences.languageModeFlow.first()
        }
        val locale = languagePreferences.getLocaleForMode(languageMode)
        updateLocale(locale)
    }

    /**
     * Update system locale to the specified language.
     * This affects all subsequent text resource loading in the entire app.
     */
    private fun updateLocale(locale: Locale) {
        Locale.setDefault(locale)
        val config = Configuration(resources.configuration)
        config.setLocale(locale)
        createConfigurationContext(config)
        
        @Suppress("DEPRECATION")
        resources.updateConfiguration(config, resources.displayMetrics)
    }

    /**
     * Get the current system locale.
     * Handles API level differences for locale retrieval (API 24+).
     */
    private fun getCurrentLocale(): Locale {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            resources.configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            resources.configuration.locale
        }
    }
}
