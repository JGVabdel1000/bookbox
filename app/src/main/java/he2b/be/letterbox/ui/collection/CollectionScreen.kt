package he2b.be.letterbox.ui.collection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import he2b.be.letterbox.R
import he2b.be.letterbox.model.Book
import he2b.be.letterbox.model.ReadingStatus
import he2b.be.letterbox.ui.SharedViewModel
import androidx.compose.ui.platform.testTag
import he2b.be.letterbox.util.TestTags

@OptIn(ExperimentalMaterial3Api::class)
/**
 * User's book collection screen.
 * Displays all books saved to the collection with advanced filtering capabilities.
 * Features:
 * - Search by title or author within collection
 * - Filter by reading status (To Read, Reading, Completed, Abandoned)
 * - Quick status chips for easy filtering
 * - Click to view book details and edit metadata
 */
@Composable
fun CollectionScreen(
	navController: NavHostController,
	sharedViewModel: SharedViewModel,
	viewModel: CollectionViewModel = viewModel()
) {
	val uiState by viewModel.uiState.collectAsState()
	val configuration = LocalConfiguration.current
	val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

	LaunchedEffect(Unit) {
		viewModel.loadCollection()
	}

	Column(modifier = Modifier.fillMaxSize()) {
		// Titre
		Text(
			text = stringResource(R.string.my_collection),
			style = MaterialTheme.typography.titleMedium,
			modifier = Modifier.padding(
				horizontal = 16.dp,
				vertical = if (isLandscape) 4.dp else 16.dp
			)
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
				Box(
					modifier = Modifier.fillMaxSize(),
					contentAlignment = Alignment.Center
				) {
					Text(stringResource(R.string.error_loading) + ": ${uiState.errorMessage}")
				}
			}
			else -> {
				if (isLandscape) {
					// Mode paysage : tout sur une ligne compacte
					Row(
						modifier = Modifier
							.fillMaxWidth()
							.padding(horizontal = 16.dp, vertical = 4.dp),
						horizontalArrangement = Arrangement.spacedBy(8.dp),
						verticalAlignment = Alignment.CenterVertically
					) {
						// Barre de recherche compacte
						OutlinedTextField(
							value = uiState.searchQuery,
							onValueChange = { viewModel.updateSearchQuery(it) },
							label = { Text(stringResource(R.string.search_collection)) },
							modifier = Modifier
								.weight(1f)
								.testTag(TestTags.COLLECTION_SEARCH_FIELD),
							singleLine = true,
							trailingIcon = {
								if (uiState.searchQuery.isNotEmpty()) {
									IconButton(onClick = { viewModel.updateSearchQuery("") }) {
										Icon(Icons.Default.Close, contentDescription = null)
									}
								}
							}
						)
						
						// Horizontal scrollable filters
						LazyRow(
							horizontalArrangement = Arrangement.spacedBy(8.dp),
							modifier = Modifier.testTag(TestTags.COLLECTION_FILTER_DROPDOWN)
						) {
							item {
								FilterChip(
									selected = uiState.selectedStatusFilter == null,
									onClick = { viewModel.setStatusFilter(null) },
									label = { Text(stringResource(R.string.filter_all)) },
									modifier = Modifier.testTag(TestTags.COLLECTION_CLEAR_FILTER)
								)
							}
							item {
								FilterChip(
									selected = uiState.selectedStatusFilter == ReadingStatus.TO_READ,
									onClick = { viewModel.setStatusFilter(ReadingStatus.TO_READ) },
									label = { Text(stringResource(R.string.status_to_read)) },
									modifier = Modifier.testTag(TestTags.COLLECTION_FILTER_TO_READ)
								)
							}
							item {
								FilterChip(
									selected = uiState.selectedStatusFilter == ReadingStatus.READING,
									onClick = { viewModel.setStatusFilter(ReadingStatus.READING) },
									label = { Text(stringResource(R.string.status_reading)) },
									modifier = Modifier.testTag(TestTags.COLLECTION_FILTER_READING)
								)
							}
							item {
								FilterChip(
									selected = uiState.selectedStatusFilter == ReadingStatus.FINISHED,
									onClick = { viewModel.setStatusFilter(ReadingStatus.FINISHED) },
									label = { Text(stringResource(R.string.status_finished)) },
									modifier = Modifier.testTag(TestTags.COLLECTION_FILTER_FINISHED)
								)
							}
						}
					}
				} else {
					// Mode portrait : disposition verticale
					// Barre de recherche
					OutlinedTextField(
						value = uiState.searchQuery,
						onValueChange = { viewModel.updateSearchQuery(it) },
						label = { Text(stringResource(R.string.search_collection)) },
						modifier = Modifier
							.fillMaxWidth()
							.padding(horizontal = 16.dp, vertical = 8.dp)
							.testTag(TestTags.COLLECTION_SEARCH_FIELD),
						singleLine = true,
						trailingIcon = {
							if (uiState.searchQuery.isNotEmpty()) {
								IconButton(onClick = { viewModel.updateSearchQuery("") }) {
									Icon(Icons.Default.Close, contentDescription = null)
								}
							}
						}
					)

					// Status filters
					Row(
						modifier = Modifier
							.fillMaxWidth()
							.padding(horizontal = 16.dp, vertical = 8.dp)
							.testTag(TestTags.COLLECTION_FILTER_DROPDOWN),
						horizontalArrangement = Arrangement.spacedBy(8.dp)
					) {
						FilterChip(
							selected = uiState.selectedStatusFilter == null,
							onClick = { viewModel.setStatusFilter(null) },
							label = { Text(stringResource(R.string.filter_all)) },
							modifier = Modifier.testTag(TestTags.COLLECTION_CLEAR_FILTER)
						)
						FilterChip(
							selected = uiState.selectedStatusFilter == ReadingStatus.TO_READ,
							onClick = { viewModel.setStatusFilter(ReadingStatus.TO_READ) },
							label = { Text(stringResource(R.string.status_to_read)) },
							modifier = Modifier.testTag(TestTags.COLLECTION_FILTER_TO_READ)
						)
						FilterChip(
							selected = uiState.selectedStatusFilter == ReadingStatus.READING,
							onClick = { viewModel.setStatusFilter(ReadingStatus.READING) },
							label = { Text(stringResource(R.string.status_reading)) },
							modifier = Modifier.testTag(TestTags.COLLECTION_FILTER_READING)
						)
						FilterChip(
							selected = uiState.selectedStatusFilter == ReadingStatus.FINISHED,
							onClick = { viewModel.setStatusFilter(ReadingStatus.FINISHED) },
							label = { Text(stringResource(R.string.status_finished)) },
							modifier = Modifier.testTag(TestTags.COLLECTION_FILTER_FINISHED)
						)
					}
				}

				// Liste des livres ou message vide
				if (uiState.books.isEmpty()) {
					Box(
						modifier = Modifier.fillMaxSize(),
						contentAlignment = Alignment.Center
					) {
						Text(
							text = if (uiState.allBooks.isEmpty()) {
								stringResource(R.string.no_books_in_collection)
							} else {
								stringResource(R.string.no_results_filter)
							}
						)
					}
				} else {
					CollectionList(
						books = uiState.books,
						onBookClick = { book ->
							sharedViewModel.selectBook(book)
							navController.navigate("detail/collection")
						}
					)
				}
			}
		}
	}
}

@Composable
fun CollectionList(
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
							.testTag(TestTags.COLLECTION_BOOK_ITEM + book.id)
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