package he2b.be.letterbox.ui.results

import he2b.be.letterbox.model.Book

/**
 * UI state for search results screen.
 * Holds paginated search results, loading state, error messages, and search query.
 */
data class ResultsUiState(
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = ""
)