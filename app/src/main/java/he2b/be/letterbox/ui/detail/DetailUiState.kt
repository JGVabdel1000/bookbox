package he2b.be.letterbox.ui.detail

import he2b.be.letterbox.model.Book
import he2b.be.letterbox.model.Passage

/**
 * UI state for book detail screen.
 * Holds book details, loading/error states, and associated passages/notes.
 */
data class DetailUiState(
    val book: Book? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val passages: List<Passage> = emptyList()
)