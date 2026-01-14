package he2b.be.letterbox.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

class LanguagePreferences(context: Context) {
    
    private val dataStore = DataStoreManager.getDataStore(context)
    
    companion object {
        private val LANGUAGE_MODE_KEY = stringPreferencesKey("language_mode")
    }

    // Flow pour observer le mode de langue
    val languageModeFlow: Flow<LanguageMode> = dataStore.data
        .map { preferences ->
            val modeString = preferences[LANGUAGE_MODE_KEY] ?: LanguageMode.ENGLISH.name
            try {
                LanguageMode.valueOf(modeString)
            } catch (e: IllegalArgumentException) {
                LanguageMode.ENGLISH
            }
        }

    // Fonction pour sauvegarder le mode de langue
    suspend fun setLanguageMode(languageMode: LanguageMode) {
        dataStore.edit { preferences ->
            preferences[LANGUAGE_MODE_KEY] = languageMode.name
        }
    }

    // Fonction pour obtenir la locale à utiliser
    fun getLocaleForMode(languageMode: LanguageMode): Locale {
        return when (languageMode) {
            LanguageMode.ENGLISH -> Locale.Builder().setLanguage("en").build()
            LanguageMode.FRENCH -> Locale.Builder().setLanguage("fr").build()
        }
    }
}
