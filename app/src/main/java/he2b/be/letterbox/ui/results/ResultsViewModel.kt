package he2b.be.letterbox.ui.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import he2b.be.letterbox.model.toBook
import he2b.be.letterbox.network.OpenLibraryService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * ViewModel for search results screen.
 * Handles:
 * - OpenLibrary API calls for book search and pagination
 * - Automatic ISBN detection for direct ISBN lookup
 * - Result state management (loading, error, success)
 * - Page navigation through paginated results
 */
class ResultsViewModel(
    private val mainDispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val _uiState = MutableStateFlow(ResultsUiState())
    val uiState: StateFlow<ResultsUiState> = _uiState.asStateFlow()

    fun searchBooks(query: String) {
        val isIsbn = query.matches(Regex("^\\d{10}(\\d{3})?$"))
        if (isIsbn) {
            searchByIsbn(query)
        } else {
            searchByTitle(query)
        }
    }

    private fun searchByTitle(title: String) {
        viewModelScope.launch(mainDispatcher) {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                searchQuery = title
            )

            try {
                val books = withContext(ioDispatcher) {
                    val response = OpenLibraryService.api.searchBooks(title)
                    response.docs?.map { it.toBook() } ?: emptyList()
                }

                _uiState.value = _uiState.value.copy(
                    books = books,
                    isLoading = false
                )
            } catch (e: IOException) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "error_no_internet",
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Erreur inconnue",
                    isLoading = false
                )
            }
        }
    }

    private fun searchByIsbn(isbn: String) {
        viewModelScope.launch(mainDispatcher) {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                searchQuery = isbn
            )

            try {
                val books = withContext(ioDispatcher) {
                    val response = OpenLibraryService.api.searchBooksByIsbn(isbn)
                    response.docs?.map { it.toBook() } ?: emptyList()
                }

                _uiState.value = _uiState.value.copy(
                    books = books,
                    isLoading = false
                )
            } catch (e: IOException) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "error_no_internet",
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Erreur inconnue",
                    isLoading = false
                )
            }
        }
    }
}
