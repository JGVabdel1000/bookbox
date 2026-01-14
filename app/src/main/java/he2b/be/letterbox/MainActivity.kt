package he2b.be.letterbox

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
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val context = LocalContext.current
            val themePreferences = remember { ThemePreferences(context) }
            val languagePreferences = remember { LanguagePreferences(context) }
            
            val themeMode by themePreferences.themeModeFlow.collectAsState(initial = ThemeMode.SYSTEM)
            val languageMode by languagePreferences.languageModeFlow.collectAsState(initial = LanguageMode.ENGLISH)
            
            // Appliquer la langue au contexte
            val locale = languagePreferences.getLocaleForMode(languageMode)
            LaunchedEffect(languageMode) {
                setLocale(locale)
            }
            
            // Détermine si on doit utiliser le dark mode
            val systemInDarkTheme = isSystemInDarkTheme()
            val isDarkMode = when (themeMode) {
                ThemeMode.SYSTEM -> systemInDarkTheme
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            
            LetterBoxTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()
                // Use languageMode as key to force recomposition when language changes
                key(languageMode) {
                    AppScaffold(navController)
                }
            }
        }
    }

    private fun setLocale(locale: Locale) {
        Locale.setDefault(locale)
        val config = resources.configuration
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            config.setLocale(locale)
        } else {
            @Suppress("DEPRECATION")
            config.locale = locale
        }
        @Suppress("DEPRECATION")
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
