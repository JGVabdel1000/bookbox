package he2b.be.letterbox.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

/**
 * Singleton pour gérer une seule instance de DataStore
 */
object DataStoreManager {
    private var dataStore: DataStore<Preferences>? = null

    fun getDataStore(context: Context): DataStore<Preferences> {
        if (dataStore == null) {
            dataStore = context.settingsDataStore
        }
        return dataStore!!
    }
}

// Extension pour créer le DataStore
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
