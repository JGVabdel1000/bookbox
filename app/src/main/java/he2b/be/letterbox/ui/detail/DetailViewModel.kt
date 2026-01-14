package he2b.be.letterbox.ui.detail

import he2b.be.letterbox.util.AppLogger
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import he2b.be.letterbox.model.Book
import he2b.be.letterbox.model.BookRepository
import he2b.be.letterbox.model.Passage
import he2b.be.letterbox.model.combineBookDetails
import he2b.be.letterbox.network.OpenLibraryAuthorResponse
import he2b.be.letterbox.network.OpenLibraryEditionResponse
import he2b.be.letterbox.network.OpenLibraryRatingsResponse
import he2b.be.letterbox.network.OpenLibraryService
import he2b.be.letterbox.network.OpenLibraryWorkResponse
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * ViewModel for the book detail screen.
 * Responsibilities:
 * - Load complete book information from OpenLibrary API
 * - Fetch ratings, author details, and edition information
 * - Manage book collection operations (add/remove)
 * - Track reading progress and personal ratings
 * 
 * Uses parallel coroutine execution (async) for efficient API calls.
 */
class DetailViewModel(
    private val mainDispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadBookDetails(basicBook: Book) {
        viewModelScope.launch(mainDispatcher) {
            _uiState.value = _uiState.value.copy(
                book = basicBook,
                isLoading = true,
                errorMessage = null
            )

            try {
                val completeBook = withContext(ioDispatcher) {
                    coroutineScope {
                        val workId = basicBook.id.removePrefix("/works/")
                        
                        val workDetailsDeferred = async { OpenLibraryService.api.getWorkDetails(workId) }
                        val ratingsDetailsDeferred = async { OpenLibraryService.api.getWorkRatings(workId) }

                        val editionDetailsDeferred = async {
                            if (basicBook.isbn != null) {
                                OpenLibraryService.api.getBookByIsbn(basicBook.isbn)
                            } else if (basicBook.coverEditionKey != null) {
                                OpenLibraryService.api.getBookByEditionKey(basicBook.coverEditionKey)
                            } else {
                                null
                            }
                        }

                        val workDetails = tryOrNull { workDetailsDeferred.await() }
                        val ratingsDetails = tryOrNull { ratingsDetailsDeferred.await() }
                        val editionDetails = tryOrNull { editionDetailsDeferred.await() }

                        val authorKey = workDetails?.authors?.firstOrNull()?.author?.key
                        val authorDetails = if (authorKey != null) {
                            tryOrNull { OpenLibraryService.api.getAuthorDetails(authorKey.trim()) }
                        } else {
                            null
                        }

                        val enrichedBook = combineBookDetails(
                            basic = basicBook,
                            work = workDetails,
                            edition = editionDetails,
                            ratings = ratingsDetails,
                            author = authorDetails
                        )

                        // Check if book is in user's collection
                        val bookFromDb = BookRepository.getBookById(enrichedBook.id)
                        if (bookFromDb != null) {
                            enrichedBook.copy(
                                isFavorite = true,
                                status = bookFromDb.status,
                                currentPage = bookFromDb.currentPage,
                                totalPages = bookFromDb.totalPages,
                                personalRating = bookFromDb.personalRating
                            )
                        } else {
                            enrichedBook.copy(isFavorite = false)
                        }
                    }
                }

                _uiState.value = _uiState.value.copy(
                    book = completeBook,
                    isLoading = false
                )
            } catch (e: Exception) {
                AppLogger.e("DetailViewModel", "Erreur chargement", e)
                _uiState.value = _uiState.value.copy(
                    book = basicBook,
                    isLoading = false,
                    errorMessage = e.message
                )
            }
        }
    }

    private suspend fun <T> tryOrNull(block: suspend () -> T): T? {
        return try {
            block()
        } catch (e: Exception) {
            null
        }
    }

    fun toggleCollectionStatus() {
        viewModelScope.launch(mainDispatcher) {
            val currentBook = _uiState.value.book ?: return@launch
            val isInCollection = currentBook.isFavorite

            if (isInCollection) {
                BookRepository.deleteBook(currentBook)
            } else {
                BookRepository.insertBook(currentBook)
            }

            _uiState.value = _uiState.value.copy(
                book = currentBook.copy(isFavorite = !isInCollection)
            )
        }
    }

    fun updateReadingProgress(currentPage: Int?, totalPages: Int?) {
        viewModelScope.launch(mainDispatcher) {
            val currentBook = _uiState.value.book ?: return@launch
            val newStatus = if (currentPage != null && totalPages != null && currentPage >= totalPages) {
                he2b.be.letterbox.model.ReadingStatus.FINISHED
            } else {
                currentBook.status
            }
            
            BookRepository.updateReadingProgress(currentBook.id, currentPage, totalPages)
            if (newStatus != currentBook.status) {
                BookRepository.updateReadingStatus(currentBook.id, newStatus)
            }
            
            _uiState.value = _uiState.value.copy(
                book = currentBook.copy(
                    currentPage = currentPage,
                    totalPages = totalPages,
                    status = newStatus
                )
            )
        }
    }

    fun loadPassagesForBook() {
        viewModelScope.launch(mainDispatcher) {
            val currentBook = _uiState.value.book ?: return@launch
            val passages = BookRepository.getPassagesForBook(currentBook.id).first()
            _uiState.value = _uiState.value.copy(passages = passages)
        }
    }

    fun addPassage(page: Int?, excerpt: String, note: String?) {
        viewModelScope.launch(mainDispatcher) {
            val currentBook = _uiState.value.book ?: return@launch
            val passage = Passage(
                bookId = currentBook.id,
                page = page,
                excerpt = excerpt,
                note = note ?: ""
            )
            BookRepository.insertPassage(passage)
            loadPassagesForBook()
        }
    }

    fun deletePassage(passage: Passage) {
        viewModelScope.launch(mainDispatcher) {
            BookRepository.deletePassage(passage)
            loadPassagesForBook()
        }
    }

    fun updateReadingStatus(status: he2b.be.letterbox.model.ReadingStatus) {
        viewModelScope.launch(mainDispatcher) {
            val currentBook = _uiState.value.book ?: return@launch
            BookRepository.updateReadingStatus(currentBook.id, status)
            _uiState.value = _uiState.value.copy(
                book = currentBook.copy(status = status)
            )
        }
    }

    fun updatePersonalRating(rating: Int?) {
        viewModelScope.launch(mainDispatcher) {
            val currentBook = _uiState.value.book ?: return@launch
            BookRepository.updatePersonalRating(currentBook.id, rating)
            _uiState.value = _uiState.value.copy(
                book = currentBook.copy(personalRating = rating)
            )
        }
    }
}
