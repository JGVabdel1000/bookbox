package he2b.be.letterbox.ui.detail

import he2b.be.letterbox.model.Book
import he2b.be.letterbox.model.Passage

data class DetailUiState(
    val book: Book? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val passages: List<Passage> = emptyList()
)