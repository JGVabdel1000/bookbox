package he2b.be.letterbox.model

/**
 * User's reading status for a book in their collection.
 * - TO_READ: Book added to collection but not yet started
 * - READING: Currently reading this book
 * - FINISHED: Completed reading
 */
enum class ReadingStatus { TO_READ, READING, FINISHED }