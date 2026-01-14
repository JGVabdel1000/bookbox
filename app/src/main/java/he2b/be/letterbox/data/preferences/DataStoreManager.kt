package he2b.be.letterbox.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

/**
 * Singleton pour gérer une seule instance de DataStore
 */
/**
 * Singleton for managing a single DataStore instance.
 * Provides lazy initialization to avoid multiple DataStore instances.
 * Thread-safe singleton pattern with null coalescing.
 */
object DataStoreManager {
    private var dataStore: DataStore<Preferences>? = null

    fun getDataStore(context: Context): DataStore<Preferences> {
        return dataStore ?: context.settingsDataStore.also { dataStore = it }
    }
}

// Extension to create DataStore
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
