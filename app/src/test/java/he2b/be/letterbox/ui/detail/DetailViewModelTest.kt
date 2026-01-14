package he2b.be.letterbox.ui.detail

import android.util.Log
import he2b.be.letterbox.model.Book
import he2b.be.letterbox.model.BookRepository
import he2b.be.letterbox.model.Passage
import he2b.be.letterbox.model.ReadingStatus
import he2b.be.letterbox.network.OpenLibraryApiService
import he2b.be.letterbox.network.OpenLibraryAuthorResponse
import he2b.be.letterbox.network.OpenLibraryEditionResponse
import he2b.be.letterbox.network.OpenLibraryRatingsResponse
import he2b.be.letterbox.network.OpenLibraryService
import he2b.be.letterbox.network.OpenLibraryWorkResponse
import he2b.be.letterbox.network.AuthorRef
import he2b.be.letterbox.network.WorkAuthor
import he2b.be.letterbox.network.RatingSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: DetailViewModel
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
        
        mockkObject(BookRepository)
        mockkObject(OpenLibraryService)
        api = mockk(relaxed = true)
        every { OpenLibraryService.api } returns api
        
        every { BookRepository.getPassagesForBook(any()) } returns flowOf(emptyList<Passage>())
        
        // Injecter le dispatcher pour main et io
        viewModel = DetailViewModel(mainDispatcher = dispatcher, ioDispatcher = dispatcher)
    }

    @After
    fun tearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }

    private fun setState(state: DetailUiState) {
        val field = DetailViewModel::class.java.getDeclaredField("_uiState")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val flow = field.get(viewModel) as MutableStateFlow<DetailUiState>
        flow.value = state
    }

    private fun createBook(
        id: String = "/works/OL123W",
        title: String = "Title",
        isFavorite: Boolean = false,
        status: ReadingStatus = ReadingStatus.READING,
        currentPage: Int? = null,
        totalPages: Int? = null,
        personalRating: Int? = null,
        isbn: String? = "9780000000000",
        coverEditionKey: String? = null
    ) = Book(
        id = id,
        title = title,
        authors = listOf("Author"),
        isbn = isbn,
        coverUrl = "https://covers.openlibrary.org/b/id/1-M.jpg",
        description = "desc",
        publishedDate = "2020",
        isFavorite = isFavorite,
        status = status,
        coverEditionKey = coverEditionKey,
        currentPage = currentPage,
        totalPages = totalPages,
        personalRating = personalRating
    )

    @Test
    fun `loadBookDetails enriches data and keeps not favorite when absent from DB`() = runTest(dispatcher) {
        val basic = createBook(id = "/works/OL999W", isbn = "9781111111111")
        val work = OpenLibraryWorkResponse(
            description = "Work description",
            title = "Work title",
            covers = listOf(42),
            subjects = listOf("Fantasy"),
            subject_people = listOf("Hero"),
            subject_places = listOf("Place"),
            first_publish_date = "2000",
            authors = listOf(WorkAuthor(AuthorRef("/authors/OL1A"))),
            excerpts = emptyList()
        )
        val edition = OpenLibraryEditionResponse(
            title = "Edition title",
            authors = listOf(AuthorRef("/authors/OL1A")),
            publishers = listOf("Pub"),
            publish_date = "2001",
            isbn_13 = listOf("9782222222222"),
            isbn_10 = listOf("2222222222"),
            number_of_pages = 321,
            covers = listOf(7),
            description = "Edition description",
            languages = null
        )
        val ratings = OpenLibraryRatingsResponse(RatingSummary(4.5, 120))
        val author = OpenLibraryAuthorResponse(name = "Author", bio = "Bio", photos = listOf(99))

        coEvery { api.getWorkDetails(any()) } returns work
        coEvery { api.getWorkRatings(any()) } returns ratings
        coEvery { api.getBookByIsbn(any()) } returns edition
        coEvery { api.getBookByEditionKey(any()) } returns edition
        coEvery { api.getAuthorDetails(any()) } returns author
        coEvery { BookRepository.getBookById(any()) } returns null

        viewModel.loadBookDetails(basic)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        val enriched = state.book
        assertNotNull(enriched)
        assertEquals("9782222222222", enriched?.isbn)
        assertFalse(enriched!!.isFavorite)
        assertEquals(321, enriched.numberOfPages)
    }

    @Test
    fun `loadBookDetails prefers DB data when present`() = runTest(dispatcher) {
        val basic = createBook(id = "/works/OL1W", status = ReadingStatus.READING)
        val dbBook = basic.copy(status = ReadingStatus.FINISHED, currentPage = 10, totalPages = 10, personalRating = 5, isFavorite = true)
        
        // Simulate missing/empty remote data while still returning non-null objects for non-nullable APIs
        val emptyWork = OpenLibraryWorkResponse(
            description = null,
            title = null,
            covers = emptyList(),
            subjects = emptyList(),
            subject_people = emptyList(),
            subject_places = emptyList(),
            first_publish_date = null,
            authors = emptyList(),
            excerpts = emptyList()
        )
        val emptyEdition = OpenLibraryEditionResponse(
            title = null,
            authors = emptyList(),
            publishers = emptyList(),
            publish_date = null,
            isbn_13 = emptyList(),
            isbn_10 = emptyList(),
            number_of_pages = null,
            covers = emptyList(),
            description = null,
            languages = emptyList()
        )
        val emptyAuthor = OpenLibraryAuthorResponse(name = null, bio = null, photos = emptyList())

        coEvery { api.getWorkDetails(any()) } returns emptyWork
        coEvery { api.getWorkRatings(any()) } returns OpenLibraryRatingsResponse(null)
        coEvery { api.getBookByIsbn(any()) } returns emptyEdition
        coEvery { api.getBookByEditionKey(any()) } returns emptyEdition
        coEvery { api.getAuthorDetails(any()) } returns emptyAuthor
        
        coEvery { BookRepository.getBookById(any()) } returns dbBook

        viewModel.loadBookDetails(basic)
        advanceUntilIdle()

        val book = viewModel.uiState.value.book
        assertNotNull(book)
        assertTrue(book!!.isFavorite)
        assertEquals(ReadingStatus.FINISHED, book.status)
        assertEquals(5, book.personalRating)
    }

    @Test
    fun `toggleCollectionStatus inserts when not favorite and updates flag`() = runTest(dispatcher) {
        val book = createBook(isFavorite = false)
        setState(DetailUiState(book = book))
        coEvery { BookRepository.insertBook(any()) } returns Unit
        coEvery { BookRepository.deleteBook(any()) } returns Unit

        viewModel.toggleCollectionStatus()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.book!!.isFavorite)
        coVerify { BookRepository.insertBook(any()) }
    }

    @Test
    fun `updateReadingProgress marks finished at last page and updates repo`() = runTest(dispatcher) {
        val book = createBook(status = ReadingStatus.READING)
        setState(DetailUiState(book = book))
        coEvery { BookRepository.updateReadingProgress(book.id, any(), any()) } returns Unit
        coEvery { BookRepository.updateReadingStatus(book.id, ReadingStatus.FINISHED) } returns Unit

        viewModel.updateReadingProgress(50, 50)
        advanceUntilIdle()

        val updated = viewModel.uiState.value.book
        assertEquals(ReadingStatus.FINISHED, updated?.status)
        assertEquals(50, updated?.currentPage)
        assertEquals(50, updated?.totalPages)
    }

    @Test
    fun `addPassage inserts and refreshes passages`() = runTest(dispatcher) {
        val book = createBook()
        setState(DetailUiState(book = book))
        coEvery { BookRepository.insertPassage(any()) } returns Unit
        coEvery { BookRepository.getPassagesForBook(book.id) } returns flowOf(listOf(Passage(bookId = book.id, page = 1, excerpt = "quote", note = null)))

        viewModel.addPassage(1, "quote", null)
        advanceUntilIdle()

        val passages = viewModel.uiState.value.passages
        assertEquals(1, passages.size)
        assertEquals("quote", passages.first().excerpt)
    }

    @Test
    fun `deletePassage removes passage and refreshes list`() = runTest(dispatcher) {
        val book = createBook()
        val existing = Passage(bookId = book.id, page = 2, excerpt = "old", note = "n")
        setState(DetailUiState(book = book, passages = listOf(existing)))
        coEvery { BookRepository.deletePassage(existing) } returns Unit
        coEvery { BookRepository.getPassagesForBook(book.id) } returns flowOf(emptyList<Passage>())

        viewModel.deletePassage(existing)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.passages.isEmpty())
    }

    @Test
    fun `updateReadingStatus updates repository and state`() = runTest(dispatcher) {
        val book = createBook(status = ReadingStatus.READING)
        setState(DetailUiState(book = book))
        coEvery { BookRepository.updateReadingStatus(book.id, ReadingStatus.FINISHED) } returns Unit

        viewModel.updateReadingStatus(ReadingStatus.FINISHED)
        advanceUntilIdle()

        assertEquals(ReadingStatus.FINISHED, viewModel.uiState.value.book?.status)
    }

    @Test
    fun `updatePersonalRating writes repository and updates state`() = runTest(dispatcher) {
        val book = createBook(personalRating = null)
        setState(DetailUiState(book = book))
        coEvery { BookRepository.updatePersonalRating(book.id, 4) } returns Unit

        viewModel.updatePersonalRating(4)
        advanceUntilIdle()

        assertEquals(4, viewModel.uiState.value.book?.personalRating)
    }
}
