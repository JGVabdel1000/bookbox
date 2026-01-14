package he2b.be.letterbox.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import he2b.be.letterbox.model.ReadingStatus

/**
 * Data Access Object (DAO) for Book entity.
 * Provides database operations for books:
 * - Insert/Update/Delete books
 * - Query all books or specific books
 * - Subscribe to changes via Flow
 * Uses suspend functions for coroutine support.
 */
@Dao
interface BookDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity)

    @Delete
    suspend fun deleteBook(book: BookEntity)

    @Query("SELECT * FROM books ORDER BY title ASC")
    fun getAllBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :bookId")
    suspend fun getBookById(bookId: String): BookEntity?

    @Query("UPDATE books SET currentPage = :currentPage, totalPages = :totalPages WHERE id = :bookId")
    suspend fun updateReadingProgress(bookId: String, currentPage: Int?, totalPages: Int?)

    @Query("UPDATE books SET status = :status WHERE id = :bookId")
    suspend fun updateReadingStatus(bookId: String, status: ReadingStatus)

    @Query("UPDATE books SET personalRating = :rating WHERE id = :bookId")
    suspend fun updatePersonalRating(bookId: String, rating: Int?)
}
