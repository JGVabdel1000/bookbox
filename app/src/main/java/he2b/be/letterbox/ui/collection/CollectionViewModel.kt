package he2b.be.letterbox.ui.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import he2b.be.letterbox.model.Book
import he2b.be.letterbox.model.BookRepository
import he2b.be.letterbox.model.ReadingStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectionUiState(
    val books: List<Book> = emptyList(),
    val allBooks: List<Book> = emptyList(), // Liste complète sans filtres
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedStatusFilter: ReadingStatus? = null // null = tous les statuts
)

class CollectionViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CollectionUiState())
    val uiState: StateFlow<CollectionUiState> = _uiState.asStateFlow()

    fun loadCollection() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            BookRepository.getAllBooks().collect { books ->
                _uiState.update { it.copy(allBooks = books, isLoading = false) }
                applyFilters(books)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        applyFilters()
    }

    fun setStatusFilter(status: ReadingStatus?) {
        _uiState.value = _uiState.value.copy(selectedStatusFilter = status)
        applyFilters()
    }

    private fun applyFilters(allBooks: List<Book> = _uiState.value.allBooks) {
        val currentState = _uiState.value
        var filteredBooks = allBooks

        // Filtrer par statut
        currentState.selectedStatusFilter?.let { status ->
            filteredBooks = filteredBooks.filter { it.status == status }
        }

        // Filtrer par recherche
        if (currentState.searchQuery.isNotBlank()) {
            val query = currentState.searchQuery.lowercase().trim()
            filteredBooks = filteredBooks.filter { book ->
                book.title.lowercase().contains(query) ||
                book.authors?.any { it.lowercase().contains(query) } == true ||
                book.isbn?.lowercase()?.contains(query) == true
            }
        }

        _uiState.value = currentState.copy(books = filteredBooks)
    }
}
