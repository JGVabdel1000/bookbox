package he2b.be.letterbox.ui.results

import he2b.be.letterbox.model.Book

data class ResultsUiState(
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = ""
)