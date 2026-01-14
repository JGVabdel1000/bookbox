package he2b.be.letterbox.ui.results

import android.util.Log
import he2b.be.letterbox.model.Book
import he2b.be.letterbox.network.OpenLibraryApiService
import he2b.be.letterbox.network.OpenLibraryBook
import he2b.be.letterbox.network.OpenLibraryResponse
import he2b.be.letterbox.network.OpenLibraryService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.Rule
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ResultsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: ResultsViewModel
    private lateinit var api: OpenLibraryApiService
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        
        mockkStatic(Log::class)
        every { Log.d(any<String>(), any<String>()) } returns 0
        every { Log.e(any<String>(), any<String>()) } returns 0
        every { Log.e(any<String>(), any<String>(), any<Throwable>()) } returns 0
        every { Log.w(any<String>(), any<String>()) } returns 0
        
        mockkObject(OpenLibraryService)
        api = mockk(relaxed = true)
        every { OpenLibraryService.api } returns api
        
        // On injecte le dispatcher de test pour les deux paramètres
        viewModel = ResultsViewModel(mainDispatcher = dispatcher, ioDispatcher = dispatcher)
    }

    @After
    fun tearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }
    
    @Test
    fun `initial uiState has correct defaults`() {
        val state = viewModel.uiState.value
        assertTrue(state.books.isEmpty())
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("", state.searchQuery)
    }

    @Test
    fun `searchBooks with title calls title search and updates books`() = runTest(dispatcher) {
        val doc = OpenLibraryBook(
            key = "/works/OL1W",
            title = "Sample",
            author_name = listOf("A"),
            cover_i = 10,
            first_publish_year = 2000,
            isbn = listOf("9781111111111"),
            cover_edition_key = "OL1M",
            edition_count = 1,
            language = listOf("en"),
            has_fulltext = true,
            ebook_access = "public",
            publisher = listOf("Pub"),
            publish_year = listOf(2000)
        )
        coEvery { api.searchBooks("Sample") } returns OpenLibraryResponse(listOf(doc))

        viewModel.searchBooks("Sample")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse("Should not be loading", state.isLoading)
        assertEquals("Sample", state.searchQuery)
        assertEquals(1, state.books.size)
        assertEquals("Sample", state.books.first().title)
        coVerify { api.searchBooks("Sample") }
    }

    @Test
    fun `searchBooks with ISBN routes to isbn search`() = runTest(dispatcher) {
        val isbn = "1234567890"
        coEvery { api.searchBooksByIsbn(isbn) } returns OpenLibraryResponse(emptyList())

        viewModel.searchBooks(isbn)
        advanceUntilIdle()

        coVerify { api.searchBooksByIsbn(isbn) }
        assertEquals(isbn, viewModel.uiState.value.searchQuery)
    }

    @Test
    fun `searchBooks sets no-internet error on IOException`() = runTest(dispatcher) {
        coEvery { api.searchBooks(any<String>()) } throws IOException("no internet")

        viewModel.searchBooks("fail")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("error_no_internet", state.errorMessage)
        assertFalse(state.isLoading)
    }

    @Test
    fun `searchBooks surfaces generic error message`() = runTest(dispatcher) {
        coEvery { api.searchBooks(any<String>()) } throws Exception("boom")

        viewModel.searchBooks("boom")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("boom", state.errorMessage)
        assertFalse(state.isLoading)
    }

    @Test
    fun `UiState default searchQuery is empty`() {
        val state = ResultsUiState()
        assertEquals("", state.searchQuery)
    }
}
