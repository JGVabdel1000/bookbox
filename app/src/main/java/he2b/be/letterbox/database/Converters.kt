package he2b.be.letterbox.database

import androidx.room.TypeConverter
import he2b.be.letterbox.model.ReadingStatus
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

/**
 * Type converters for Room database.
 * Converts complex types (List<String>, Enum) to database-compatible formats.
 * Uses Moshi library for JSON serialization/deserialization.
 */
class Converters {
    private val moshi = Moshi.Builder().build()
    private val listAdapter = moshi.adapter<List<String>>(Types.newParameterizedType(List::class.java, String::class.java))

    @TypeConverter
    fun fromStringList(value: String?): List<String>? {
        return value?.let { runCatching { listAdapter.fromJson(it) }.getOrNull() }
    }

    @TypeConverter
    fun toStringList(list: List<String>?): String? {
        return list?.let { runCatching { listAdapter.toJson(it) }.getOrNull() }
    }

    @TypeConverter
    fun fromReadingStatus(value: String?): ReadingStatus? {
        return value?.let { ReadingStatus.valueOf(it) }
    }

    @TypeConverter
    fun toReadingStatus(status: ReadingStatus?): String? {
        return status?.name
    }
}
