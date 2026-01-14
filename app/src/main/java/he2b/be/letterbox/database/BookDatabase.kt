package he2b.be.letterbox.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Room database for local persistence.
 * Manages two tables:
 * - BookEntity: Stores book information and collection metadata
 * - PassageEntity: Stores user's favorite passages and notes
 * 
 * Uses TypeConverters for complex types (List, Enum).
 * Implements singleton pattern with double-checked locking for thread safety.
 */
@Database(entities = [BookEntity::class, PassageEntity::class], version = 3, exportSchema = false)
@TypeConverters(Converters::class)
abstract class BookDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao
    abstract fun passageDao(): PassageDao

    companion object {
        @Volatile
        private var INSTANCE: BookDatabase? = null

        /**
         * Thread-safe singleton getter for database instance.
         * Uses double-checked locking pattern for optimal performance.
         * Falls back to destructive migration for schema changes during development.
         */
        fun getInstance(context: Context): BookDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BookDatabase::class.java,
                    "book_database"
                )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
