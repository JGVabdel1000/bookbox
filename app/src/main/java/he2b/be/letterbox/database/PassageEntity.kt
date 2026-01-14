package he2b.be.letterbox.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a saved passage/quote from a book.
 * Auto-incremented primary key for unique identification.
 * Table name: passages
 */
@Entity(tableName = "passages")
data class PassageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val bookId: String,
    val page: Int?,
    val excerpt: String,
    val note: String?,
    val createdAt: Long
)
