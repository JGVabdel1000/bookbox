package he2b.be.letterbox.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import he2b.be.letterbox.model.ReadingStatus

/**
 * Room entity representing a book in the local database.
 * Mirrors the Book domain model but as a database table entity.
 * Primary key: book ID (from OpenLibrary API)
 * Table name: books
 */
@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val authors: List<String>?,
    val isbn: String?,
    val coverUrl: String?,
    val description: String?,
    val publishedDate: String?,
    var isFavorite: Boolean = false,
    var status: ReadingStatus = ReadingStatus.TO_READ,
    val coverEditionKey: String? = null,
    var currentPage: Int? = null,
    var totalPages: Int? = null,
    val editionCount: Int? = null,
    val languages: List<String>? = null,
    val numberOfPages: Int? = null,
    val publisher: String? = null,
    val subjects: List<String>? = null,
    val hasFulltext: Boolean? = false,
    val ebookAccess: String? = null,
    val averageRating: Double? = null,
    val ratingsCount: Int? = null,
    val characters: List<String>? = null,
    val places: List<String>? = null,
    val authorBio: String? = null,
    val authorPhotoUrl: String? = null,
    val firstSentence: String? = null,
    var personalRating: Int? = null // Personal rating from 0 to 5 stars
)
