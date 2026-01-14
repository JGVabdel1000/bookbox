package he2b.be.letterbox.model

import android.content.Context
import he2b.be.letterbox.database.BookDatabase
import he2b.be.letterbox.database.BookEntity
import he2b.be.letterbox.database.PassageEntity
import he2b.be.letterbox.model.ReadingStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Repository pattern implementation for local database access.
 * Handles all database operations with proper thread-safety and coroutine support.
 * Uses Room ORM for book and passage management.
 * 
 * Thread-safe initialization using double-checked locking pattern.
 */
object BookRepository {
    private lateinit var database: BookDatabase
    private val initLock = Any()

    /**
     * Initialize the database connection.
     * Must be called before any database operations.
     * Uses synchronized block to ensure thread-safe initialization.
     */
    fun initDatabase(context: Context) {
        if (!::database.isInitialized) {
            synchronized(initLock) {
                if (!::database.isInitialized) {
                    database = BookDatabase.getInstance(context.applicationContext)
                }
            }
        }
    }

    private fun db(): BookDatabase =
        if (::database.isInitialized) database else error("BookRepository.initDatabase must be called before use")

    suspend fun insertBook(book: Book) = withContext(Dispatchers.IO) {
        db().bookDao().insertBook(book.toEntity())
    }

    suspend fun deleteBook(book: Book) = withContext(Dispatchers.IO) {
        db().bookDao().deleteBook(book.toEntity())
    }

    fun getAllBooks(): Flow<List<Book>> =
        db().bookDao().getAllBooks().map { list -> list.map { it.toBook() } }

    suspend fun isBookInCollection(bookId: String): Boolean = withContext(Dispatchers.IO) {
        db().bookDao().getBookById(bookId) != null
    }

    suspend fun getBookById(bookId: String): Book? = withContext(Dispatchers.IO) {
        db().bookDao().getBookById(bookId)?.toBook()
    }

    suspend fun updateReadingProgress(bookId: String, currentPage: Int?, totalPages: Int?) =
        withContext(Dispatchers.IO) {
            db().bookDao().updateReadingProgress(bookId, currentPage, totalPages)
        }

    suspend fun updateReadingStatus(bookId: String, status: ReadingStatus) = withContext(Dispatchers.IO) {
        db().bookDao().updateReadingStatus(bookId, status)
    }

    suspend fun updatePersonalRating(bookId: String, rating: Int?) = withContext(Dispatchers.IO) {
        db().bookDao().updatePersonalRating(bookId, rating)
    }

    suspend fun insertPassage(passage: Passage) = withContext(Dispatchers.IO) {
        db().passageDao().insertPassage(passage.toEntity())
    }

    suspend fun deletePassage(passage: Passage) = withContext(Dispatchers.IO) {
        db().passageDao().deletePassage(passage.toEntity())
    }

    fun getPassagesForBook(bookId: String): Flow<List<Passage>> =
        db().passageDao().getPassagesForBook(bookId).map { list -> list.map { it.toPassage() } }

    // Mapping extension functions
    private fun BookEntity.toBook(): Book {
        return Book(
            id = this.id,
            title = this.title,
            authors = this.authors,
            isbn = this.isbn,
            coverUrl = this.coverUrl,
            description = this.description,
            publishedDate = this.publishedDate,
            isFavorite = this.isFavorite,
            status = this.status,
            coverEditionKey = this.coverEditionKey,
            currentPage = this.currentPage,
            totalPages = this.totalPages,
            editionCount = this.editionCount,
            languages = this.languages,
            numberOfPages = this.numberOfPages,
            publisher = this.publisher,
            subjects = this.subjects,
            hasFulltext = this.hasFulltext,
            ebookAccess = this.ebookAccess,
            averageRating = this.averageRating,
            ratingsCount = this.ratingsCount,
            characters = this.characters,
            places = this.places,
            authorBio = this.authorBio,
            authorPhotoUrl = this.authorPhotoUrl,
            firstSentence = this.firstSentence,
            personalRating = this.personalRating
        )
    }

    private fun Book.toEntity(): BookEntity {
        return BookEntity(
            id = this.id,
            title = this.title,
            authors = this.authors,
            isbn = this.isbn,
            coverUrl = this.coverUrl,
            description = this.description,
            publishedDate = this.publishedDate,
            isFavorite = this.isFavorite,
            status = this.status,
            coverEditionKey = this.coverEditionKey,
            currentPage = this.currentPage,
            totalPages = this.totalPages,
            editionCount = this.editionCount,
            languages = this.languages,
            numberOfPages = this.numberOfPages,
            publisher = this.publisher,
            subjects = this.subjects,
            hasFulltext = this.hasFulltext,
            ebookAccess = this.ebookAccess,
            averageRating = this.averageRating,
            ratingsCount = this.ratingsCount,
            characters = this.characters,
            places = this.places,
            authorBio = this.authorBio,
            authorPhotoUrl = this.authorPhotoUrl,
            firstSentence = this.firstSentence,
            personalRating = this.personalRating
        )
    }

    // Mapping pour les passages
    private fun Passage.toEntity(): PassageEntity {
        return PassageEntity(
            id = this.id,
            bookId = this.bookId,
            page = this.page,
            excerpt = this.excerpt,
            note = this.note,
            createdAt = this.createdAt
        )
    }

    private fun PassageEntity.toPassage(): Passage {
        return Passage(
            id = this.id,
            bookId = this.bookId,
            page = this.page,
            excerpt = this.excerpt,
            note = this.note,
            createdAt = this.createdAt
        )
    }
}