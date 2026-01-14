package he2b.be.letterbox.ui.results

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import he2b.be.letterbox.R
import he2b.be.letterbox.model.Book
import he2b.be.letterbox.ui.SharedViewModel

/**
 * Search results screen.
 * Displays paginated list of books from OpenLibrary API search.
 * Users can:
 * - See book covers, titles, and authors
 * - Select a book to view details
 * - See pagination controls for additional results
 */
@Composable
fun ResultsScreen(
    searchQuery: String,
    navController: NavHostController,
    viewModel: ResultsViewModel = viewModel(),
    sharedViewModel: SharedViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(searchQuery) {
        viewModel.searchBooks(searchQuery)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.results_for, searchQuery),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.errorMessage != null -> {
                val errorText = if (uiState.errorMessage == "error_no_internet") {
                    stringResource(R.string.error_no_internet)
                } else {
                    uiState.errorMessage
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.error_loading) + ": $errorText")
                }
            }
            uiState.books.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.no_results))
                }
            }
            else -> {
                BookList(
                    books = uiState.books,
                    onBookClick = { book ->
                        sharedViewModel.selectBook(book)
                        navController.navigate("detail/results")
                    }
                )
            }
        }
    }
}

@Composable
fun BookList(
    books: List<Book>,
    onBookClick: (Book) -> Unit
) {
    LazyColumn {
        items(books, key = { it.id }) { book ->
            Card(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
                    .clickable { onBookClick(book) },
                shape = RoundedCornerShape(8.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(modifier = Modifier.padding(8.dp)) {
                    AsyncImage(
                        model = book.coverUrl,
                        contentDescription = stringResource(R.string.book_cover_desc, book.title),
                        modifier = Modifier
                            .size(80.dp)
                            .padding(end = 8.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp)
                    ) {
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        book.authors?.let { authors ->
                            Text(
                                text = authors.joinToString(", "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}