package he2b.be.letterbox.model

/**
 * Represents a user's saved passage/quote from a book.
 * Allows users to save favorite excerpts with notes and page references.
 */
data class Passage(
    val id: Int = 0,
    val bookId: String,
    val page: Int?,
    val excerpt: String,
    val note: String?,
    val createdAt: Long = System.currentTimeMillis()
)
