package he2b.be.letterbox.ui

import androidx.lifecycle.ViewModel
import he2b.be.letterbox.model.Book
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Shared ViewModel for passing book selection between screens.
 * Holds the currently selected book when navigating from Results/Collection to Detail screen.
 */
class SharedViewModel : ViewModel() {
    // The selected book as a reactive state flow
    private val _selectedBook = MutableStateFlow<Book?>(null)
    val selectedBook: StateFlow<Book?> = _selectedBook.asStateFlow()

    /**
     * Update the selected book.
     * Called when user taps a book in Results or Collection screen.
     */
    fun selectBook(book: Book) {
        _selectedBook.value = book
    }

    fun clearSelectedBook() {
        _selectedBook.value = null
    }
}