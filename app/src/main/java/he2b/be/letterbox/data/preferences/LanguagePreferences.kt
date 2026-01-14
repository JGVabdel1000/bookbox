package he2b.be.letterbox.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

/**
 * Manages language preference persistence using DataStore.
 * Provides a reactive Flow to observe language changes throughout the app.
 */
class LanguagePreferences(context: Context) {
    
    private val dataStore = DataStoreManager.getDataStore(context)
    
    companion object {
        private val LANGUAGE_MODE_KEY = stringPreferencesKey("language_mode")
    }

    /**
     * Reactive stream of language preferences.
     * Emits LanguageMode.ENGLISH if preference not found or invalid.
     */
    val languageModeFlow: Flow<LanguageMode> = dataStore.data
        .map { preferences ->
            val modeString = preferences[LANGUAGE_MODE_KEY] ?: LanguageMode.ENGLISH.name
            try {
                LanguageMode.valueOf(modeString)
            } catch (e: IllegalArgumentException) {
                LanguageMode.ENGLISH
            }
        }

    /**
     * Save language preference to DataStore.
     * Changes are emitted through languageModeFlow.
     */
    suspend fun setLanguageMode(languageMode: LanguageMode) {
        dataStore.edit { preferences ->
            preferences[LANGUAGE_MODE_KEY] = languageMode.name
        }
    }

    /**
     * Convert LanguageMode to Locale for system configuration.
     * Returns proper Locale object for language switching.
     */
    fun getLocaleForMode(languageMode: LanguageMode): Locale {
        return when (languageMode) {
            LanguageMode.ENGLISH -> Locale.Builder().setLanguage("en").build()
            LanguageMode.FRENCH -> Locale.Builder().setLanguage("fr").build()
        }
    }
}
