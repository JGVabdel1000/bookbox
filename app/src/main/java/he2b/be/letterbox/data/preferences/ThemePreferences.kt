package he2b.be.letterbox.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Manages theme preference persistence using DataStore.
 * Supports three theme modes: LIGHT, DARK, SYSTEM.
 * Exposes themeModeFlow for reactive UI updates.
 * Implements preference singleton pattern.
 */
class ThemePreferences(context: Context) {
    
    private val dataStore = DataStoreManager.getDataStore(context)
    
    companion object {
        private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
    }

    // Flow to observe theme mode changes
    val themeModeFlow: Flow<ThemeMode> = dataStore.data
        .map { preferences ->
            val modeString = preferences[THEME_MODE_KEY] ?: ThemeMode.SYSTEM.name
            try {
                ThemeMode.valueOf(modeString)
            } catch (e: IllegalArgumentException) {
                ThemeMode.SYSTEM
            }
        }

    // Function to save theme mode preference
    suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[THEME_MODE_KEY] = themeMode.name
        }
    }
}
