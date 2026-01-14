package he2b.be.letterbox.ui.home

import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests unitaires pour HomeViewModel
 * 
 * Note: Utilisation de .value directement car MutableStateFlow est synchrone
 */
@RunWith(RobolectricTestRunner::class)
class HomeViewModelTest {

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        viewModel = HomeViewModel()
    }

    @Test
    fun `test initial search text is empty`() {
        val searchText = viewModel.searchText.value
        
        assertEquals("", searchText)
    }

    @Test
    fun `test onSearchTextChange updates search text`() {
        val testText = "Harry Potter"
        
        viewModel.onSearchTextChange(testText)
        val searchText = viewModel.searchText.value
        
        assertEquals(testText, searchText)
    }

    @Test
    fun `test onSearchTextChange with empty string`() {
        viewModel.onSearchTextChange("test")
        viewModel.onSearchTextChange("")
        val searchText = viewModel.searchText.value
        
        assertEquals("", searchText)
    }

    @Test
    fun `test onSearchTextChange with special characters`() {
        val testText = "L'Étranger & Co."
        
        viewModel.onSearchTextChange(testText)
        val searchText = viewModel.searchText.value
        
        assertEquals(testText, searchText)
    }

    @Test
    fun `test onSearchTextChange with numbers`() {
        val testText = "1984"
        
        viewModel.onSearchTextChange(testText)
        val searchText = viewModel.searchText.value
        
        assertEquals(testText, searchText)
    }

    @Test
    fun `test multiple search text changes`() {
        viewModel.onSearchTextChange("first")
        assertEquals("first", viewModel.searchText.value)
        
        viewModel.onSearchTextChange("second")
        assertEquals("second", viewModel.searchText.value)
        
        viewModel.onSearchTextChange("third")
        assertEquals("third", viewModel.searchText.value)
    }
}

