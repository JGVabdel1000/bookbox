package he2b.be.letterbox.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import he2b.be.letterbox.R
import he2b.be.letterbox.model.Book
import he2b.be.letterbox.model.ReadingStatus
import he2b.be.letterbox.ui.SharedViewModel
import java.text.DecimalFormat

enum class DetailMode { Results, Collection }

/**
 * Book detail screen.
 * Displays comprehensive book information from both OpenLibrary API and local database.
 * Allows users to:
 * - View full book details (cover, description, ratings, publisher)
 * - Add/remove book from collection (favorite)
 * - Set reading status (To Read, Reading, Completed, Abandoned)
 * - Rate the book (1-5 stars)
 * - Track reading progress (current page)
 * - Delete book from collection
 * - Share book information
 */
@Composable
fun DetailScreen(
    sharedViewModel: SharedViewModel,
    mode: DetailMode = DetailMode.Results,
    viewModel: DetailViewModel = viewModel()
) {
    val selectedBook by sharedViewModel.selectedBook.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    // Load details when a book is selected
    LaunchedEffect(selectedBook) {
        selectedBook?.let { book ->
            // Only reload if displayed book is not already correct
            if (uiState.book?.id != book.id) {
                viewModel.loadBookDetails(book)
                viewModel.loadPassagesForBook()
            }
        }
    }

    val bookToDisplay = uiState.book ?: selectedBook

    if (bookToDisplay == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.no_book_selected))
        }
    } else {
        // Display book content and overlay loading indicator if necessary
        BookDetailContent(
            book = bookToDisplay,
            mode = mode,
            passages = uiState.passages,
            onCollectionClick = { viewModel.toggleCollectionStatus() },
            onUpdateProgress = { currentPage, totalPages ->
                viewModel.updateReadingProgress(currentPage, totalPages)
            },
            onAddPassage = { page, excerpt, note ->
                viewModel.addPassage(page, excerpt, note)
            },
            onDeletePassage = { passage ->
                viewModel.deletePassage(passage)
            },
            onUpdateStatus = { status ->
                viewModel.updateReadingStatus(status)
            },
            onUpdatePersonalRating = { rating ->
                viewModel.updatePersonalRating(rating)
            }
        )

        if (uiState.isLoading) {
            LoadingOverlay()
        }
    }
}

@Composable
fun LoadingOverlay() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                Text(stringResource(R.string.loading_details))
            }
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookDetailContent(
    book: Book,
    mode: DetailMode,
    passages: List<he2b.be.letterbox.model.Passage>,
    onCollectionClick: () -> Unit,
    onUpdateProgress: (Int?, Int?) -> Unit,
    onAddPassage: (Int?, String, String?) -> Unit,
    onDeletePassage: (he2b.be.letterbox.model.Passage) -> Unit,
    onUpdateStatus: (ReadingStatus) -> Unit,
    onUpdatePersonalRating: (Int?) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var isInCollection by remember(book.isFavorite) { mutableStateOf(book.isFavorite) }
    var showProgressDialog by remember { mutableStateOf(false) }
    var showPassageDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // --- SECTION HAUT : COUVERTURE, TITRE, AUTEUR, NOTE ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Image de couverture
            Card(
                modifier = Modifier
                    .width(150.dp)
                    .height(220.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                AsyncImage(
                    model = book.coverUrl,
                    contentDescription = stringResource(R.string.book_cover_desc, book.title),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                book.authors?.let { authors ->
                    Text(
                        text = stringResource(R.string.by_author, authors.joinToString(", ")),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Note moyenne
                book.averageRating?.let { rating ->
                    if (rating > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = stringResource(R.string.star_icon_desc), tint = Color(0xFFFFC107))
                            Spacer(modifier = Modifier.width(4.dp))
                            val formattedRating = DecimalFormat("#.#").format(rating)
                            Text(
                                text = stringResource(R.string.rating_format, formattedRating),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            book.ratingsCount?.let { count ->
                                Text(
                                    text = " " + stringResource(R.string.votes_count, count),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- BOUTON COLLECTION ---
        OutlinedButton(
            onClick = {
                isInCollection = !isInCollection
                onCollectionClick()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = if (isInCollection) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isInCollection) stringResource(R.string.in_collection) else stringResource(R.string.add_to_collection_button))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (mode == DetailMode.Collection) {
            // --- READING PROGRESS ---
            ReadingProgressCard(
                book = book,
                onUpdateProgress = { showProgressDialog = true },
                onShareProgress = {
                    val shareText = if (book.currentPage != null) {
                        "Je suis à la page ${book.currentPage}" +
                                (book.totalPages?.let { " sur $it" } ?: "") +
                                " de \"${book.title}\"" +
                                (book.authors?.let { " par ${it.joinToString(", ")}" } ?: "")
                    } else {
                        "Je lis \"${book.title}\"" +
                                (book.authors?.let { " par ${it.joinToString(", ")}" } ?: "")
                    }
                    val sendIntent = android.content.Intent().apply {
                        action = android.content.Intent.ACTION_SEND
                        putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                        type = "text/plain"
                    }
                    val shareIntent = android.content.Intent.createChooser(sendIntent, "Partager ma progression")
                    context.startActivity(shareIntent)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- READING STATUS ---
            ReadingStatusCard(
                status = book.status,
                onUpdateStatus = onUpdateStatus
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- PERSONAL NOTE (displayed only if book is finished) ---
            val currentPageValue = book.currentPage
            val totalPagesValue = book.totalPages
            val isBookFinished = book.status == ReadingStatus.FINISHED || 
                                (currentPageValue != null && totalPagesValue != null && currentPageValue >= totalPagesValue)
            
            if (isBookFinished) {
                PersonalRatingCard(
                    rating = book.personalRating,
                    onRatingChange = onUpdatePersonalRating
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // --- PASSAGES FAVORIS ---
            PassagesCard(
                passages = passages,
                onAddPassage = { showPassageDialog = true },
                onDeletePassage = onDeletePassage,
                onSharePassage = { passage ->
                    val shareText = "\"${passage.excerpt}\"" +
                            (passage.page?.let { "\n\nPage $it" } ?: "") +
                            (passage.note?.let { "\n\nNote: $it" } ?: "") +
                            "\n\nExtrait de \"${book.title}\"" +
                            (book.authors?.let { " par ${it.joinToString(", ")}" } ?: "")
                    val sendIntent = android.content.Intent().apply {
                        action = android.content.Intent.ACTION_SEND
                        putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                        type = "text/plain"
                    }
                    val shareIntent = android.content.Intent.createChooser(sendIntent, "Partager ce passage")
                    context.startActivity(shareIntent)
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- FIRST SENTENCE ---
        book.firstSentence?.let { sentence ->
            InfoCard(title = stringResource(R.string.first_sentence_title)) {
                Text(
                    text = "\"$sentence\"",
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }

        // --- DESCRIPTION ---
        book.description?.let { description ->
            InfoCard(title = stringResource(R.string.description_title)) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // --- PERSONNAGES ---
        book.characters?.takeIf { it.isNotEmpty() }?.let { characters ->
            InfoCard(title = stringResource(R.string.characters_title)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    characters.forEach { character ->
                        AssistChip(onClick = { }, label = { Text(character) })
                    }
                }
            }
        }

        // --- BIO AUTEUR ---
        book.authorBio?.let { bio ->
            InfoCard(title = stringResource(R.string.author_bio_title)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    book.authorPhotoUrl?.let {
                        AsyncImage(
                            model = it,
                            contentDescription = stringResource(R.string.author_photo_desc),
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Text(text = bio, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // --- SUJETS/GENRES ---
        book.subjects?.takeIf { it.isNotEmpty() }?.let { subjects ->
            InfoCard(title = stringResource(R.string.genres_title)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    subjects.forEach { subject ->
                        AssistChip(onClick = { }, label = { Text(subject) })
                    }
                }
            }
        }

        // --- DETAILED INFORMATION ---
        InfoCard(title = stringResource(R.string.info_title)) {
            Column {
                book.isbn?.let { InfoRow(label = stringResource(R.string.isbn_label), value = it) }
                book.publishedDate?.let { InfoRow(label = stringResource(R.string.published_date_label), value = it) }
                book.publisher?.let { InfoRow(label = stringResource(R.string.publisher_label), value = it) }
                book.numberOfPages?.let { InfoRow(label = stringResource(R.string.pages_count_label), value = stringResource(R.string.pages_format, it)) }
                book.editionCount?.let { InfoRow(label = stringResource(R.string.editions_label), value = stringResource(R.string.editions_format, it)) }
                book.languages?.takeIf { it.isNotEmpty() }?.let {
                    InfoRow(label = stringResource(R.string.languages_label), value = it.take(3).joinToString(", "))
                }
            }
        }
    }
    
    // Dialogs
    if (showProgressDialog) {
        UpdateProgressDialog(
            currentPage = book.currentPage,
            totalPages = book.totalPages ?: book.numberOfPages,
            onDismiss = { showProgressDialog = false },
            onConfirm = { currentPage, totalPages ->
                onUpdateProgress(currentPage, totalPages)
                showProgressDialog = false
            }
        )
    }
    
    if (showPassageDialog) {
        AddPassageDialog(
            onDismiss = { showPassageDialog = false },
            onConfirm = { page, excerpt, note ->
                onAddPassage(page, excerpt, note)
                showPassageDialog = false
            }
        )
    }
}

@Composable
fun InfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}


@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 16.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}

@Composable
fun ReadingProgressCard(
    book: Book,
    onUpdateProgress: () -> Unit,
    onShareProgress: () -> Unit
) {
    InfoCard(title = stringResource(R.string.reading_progress)) {
        if (book.currentPage != null || book.totalPages != null) {
            Text(
                text = stringResource(R.string.page_current, book.currentPage?.toString() ?: "?") + 
                      (book.totalPages?.let { " " + stringResource(R.string.page_on, it) } ?: ""),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            book.totalPages?.let { total ->
                book.currentPage?.let { current ->
                    val progress = (current.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    )
                    Text(
                        text = stringResource(R.string.progress_percent, (progress * 100).toInt()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        } else {
            Text(
                text = stringResource(R.string.no_progress),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onUpdateProgress,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.update))
            }
            if (book.currentPage != null) {
                FilledTonalButton(
                    onClick = onShareProgress,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.share))
                }
            }
        }
    }
}

@Composable
fun ReadingStatusCard(
    status: ReadingStatus,
    onUpdateStatus: (ReadingStatus) -> Unit
) {
    InfoCard(title = stringResource(R.string.reading_status_title)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusChip(label = stringResource(R.string.status_to_read), selected = status == ReadingStatus.TO_READ) {
                onUpdateStatus(ReadingStatus.TO_READ)
            }
            StatusChip(label = stringResource(R.string.status_reading), selected = status == ReadingStatus.READING) {
                onUpdateStatus(ReadingStatus.READING)
            }
            StatusChip(label = stringResource(R.string.status_finished), selected = status == ReadingStatus.FINISHED) {
                onUpdateStatus(ReadingStatus.FINISHED)
            }
        }
    }
}

@Composable
private fun StatusChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) {
            { Icon(imageVector = Icons.Filled.Bookmark, contentDescription = null) }
        } else null
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassagesCard(
    passages: List<he2b.be.letterbox.model.Passage>,
    onAddPassage: () -> Unit,
    onDeletePassage: (he2b.be.letterbox.model.Passage) -> Unit,
    onSharePassage: (he2b.be.letterbox.model.Passage) -> Unit
) {
    InfoCard(title = stringResource(R.string.passages_title)) {
        if (passages.isEmpty()) {
            Text(
                text = stringResource(R.string.no_passages),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                passages.forEach { passage ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            passage.page?.let { page ->
                                Text(
                                    text = stringResource(R.string.page_number, page),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Text(
                                text = "\"${passage.excerpt}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                            passage.note?.let { note ->
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onSharePassage(passage) }) {
                                    Icon(
                                        imageVector = androidx.compose.material.icons.Icons.Default.Share,
                                        contentDescription = stringResource(R.string.share_button)
                                    )
                                }
                                IconButton(onClick = { onDeletePassage(passage) }) {
                                    Icon(
                                        imageVector = androidx.compose.material.icons.Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.delete_button)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onAddPassage,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.add_passage_button))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateProgressDialog(
    currentPage: Int?,
    totalPages: Int?,
    onDismiss: () -> Unit,
    onConfirm: (Int?, Int?) -> Unit
) {
    var pageText by remember { mutableStateOf(currentPage?.toString() ?: "") }
    var totalText by remember { mutableStateOf(totalPages?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_update_progress_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pageText,
                    onValueChange = { pageText = it.filter { c -> c.isDigit() } },
                    label = { Text(stringResource(R.string.dialog_current_page)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    )
                )
                OutlinedTextField(
                    value = totalText,
                    onValueChange = { totalText = it.filter { c -> c.isDigit() } },
                    label = { Text(stringResource(R.string.dialog_total_pages)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val page = pageText.toIntOrNull()
                    val total = totalText.toIntOrNull()
                    onConfirm(page, total)
                }
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        }
    )
}

@Composable
fun PersonalRatingCard(
    rating: Int?,
    onRatingChange: (Int?) -> Unit
) {
    InfoCard(title = stringResource(R.string.personal_rating_title)) {
        Text(
            text = stringResource(R.string.personal_rating_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 1..5) {
                IconButton(
                    onClick = { onRatingChange(if (rating == i) null else i) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (rating != null && i <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "$i étoiles",
                        tint = if (rating != null && i <= rating) Color(0xFFFFC107) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            if (rating != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$rating/5",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPassageDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int?, String, String?) -> Unit
) {
    var pageText by remember { mutableStateOf("") }
    var excerptText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_add_passage_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pageText,
                    onValueChange = { pageText = it.filter { c -> c.isDigit() } },
                    label = { Text(stringResource(R.string.dialog_page_optional)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    )
                )
                OutlinedTextField(
                    value = excerptText,
                    onValueChange = { excerptText = it },
                    label = { Text(stringResource(R.string.dialog_excerpt)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(stringResource(R.string.dialog_note_optional)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (excerptText.isNotBlank()) {
                        val page = pageText.toIntOrNull()
                        val note = noteText.takeIf { it.isNotBlank() }
                        onConfirm(page, excerptText, note)
                    }
                },
                enabled = excerptText.isNotBlank()
            ) {
                Text(stringResource(R.string.dialog_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        }
    )
}
