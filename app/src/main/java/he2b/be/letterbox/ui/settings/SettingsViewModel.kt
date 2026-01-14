package he2b.be.letterbox.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import he2b.be.letterbox.data.preferences.LanguageMode
import he2b.be.letterbox.data.preferences.LanguagePreferences
import he2b.be.letterbox.data.preferences.ThemeMode
import he2b.be.letterbox.data.preferences.ThemePreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for settings/preferences screen.
 * Manages user preferences through DataStore:
 * - Theme mode changes (Light, Dark, System)
 * - Language mode changes (English, Français)
 * - Reactive preference updates with StateFlow
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val themePreferences = ThemePreferences(application)
    private val languagePreferences = LanguagePreferences(application)

    // State to observe theme mode
    val themeMode: StateFlow<ThemeMode> = themePreferences.themeModeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ThemeMode.SYSTEM
        )

    // State to observe language mode
    val languageMode: StateFlow<LanguageMode> = languagePreferences.languageModeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LanguageMode.ENGLISH
        )

    // Function to change theme mode
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            themePreferences.setThemeMode(mode)
        }
    }

    // Function to change language mode
    fun setLanguageMode(mode: LanguageMode) {
        viewModelScope.launch {
            languagePreferences.setLanguageMode(mode)
        }
    }
}
