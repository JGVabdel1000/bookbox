package he2b.be.letterbox.model

import he2b.be.letterbox.network.*

/**
 * Extension functions to map API response objects to domain models.
 * Handles data transformations and null safety for OpenLibrary API responses.
 */

fun OpenLibraryBook.toBook(): Book {
    val coverUrl = cover_i?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }
    val isbnFinal = isbn?.firstOrNull()

    // The work key is essential for future API calls
    val workId = key?.removePrefix("/works/") ?: "unknown_id"

    return Book(
        id = workId,
        title = title ?: "Titre inconnu",
        authors = author_name,
        isbn = isbnFinal,
        coverUrl = coverUrl,
        description = null,
        publishedDate = first_publish_year?.toString(),
        isFavorite = false,
        status = ReadingStatus.TO_READ,
        editionCount = edition_count,
        languages = language,
        numberOfPages = null,
        publisher = publisher?.firstOrNull(),
        subjects = null,
        hasFulltext = has_fulltext,
        ebookAccess = ebook_access,
        coverEditionKey = cover_edition_key, // Map the new key
    )
}

fun combineBookDetails(
    basic: Book,
    work: OpenLibraryWorkResponse?,
    edition: OpenLibraryEditionResponse?,
    // --- NEW PARAMETERS ---
    ratings: OpenLibraryRatingsResponse?,
    author: OpenLibraryAuthorResponse?
): Book {
    // --- Descriptions ---
    val workDescription = when (val desc = work?.description) {
        is String -> desc
        is Map<*, *> -> desc["value"] as? String
        else -> null
    }
    val editionDescription = when (val desc = edition?.description) {
        is String -> desc
        is Map<*, *> -> desc["value"] as? String
        else -> null
    }

    // --- Author Bio & Photo ---
    val authorBio = when (val bio = author?.bio) {
        is String -> bio
        is Map<*, *> -> bio["value"] as? String
        else -> null
    }
    val authorPhotoUrl = author?.photos?.firstOrNull()?.let {
        "https://covers.openlibrary.org/a/id/$it-M.jpg"
    }

    // --- First sentence ---
    val firstSentence = work?.excerpts
        ?.firstOrNull { it.comment == "first sentence" }?.excerpt

    // --- Cover URL (priority to edition then work) ---
    val coverUrl = edition?.covers?.firstOrNull()?.let {
        "https://covers.openlibrary.org/b/id/$it-L.jpg"
    } ?: work?.covers?.firstOrNull()?.let {
        "https://covers.openlibrary.org/b/id/$it-L.jpg"
    } ?: basic.coverUrl

    // --- Combine everything ---
    return basic.copy(
        description = workDescription ?: editionDescription,
        isbn = edition?.isbn_13?.firstOrNull() ?: edition?.isbn_10?.firstOrNull() ?: basic.isbn,
        coverUrl = coverUrl,
        numberOfPages = edition?.number_of_pages,
        publisher = edition?.publishers?.firstOrNull() ?: basic.publisher,
        publishedDate = edition?.publish_date ?: work?.first_publish_date ?: basic.publishedDate,
        subjects = work?.subjects?.take(5),

        // --- Fill new fields ---
        averageRating = ratings?.summary?.average,
        ratingsCount = ratings?.summary?.count,
        characters = work?.subject_people?.take(10), // Limit to 10 for display
        places = work?.subject_places?.take(10),
        authorBio = authorBio,
        authorPhotoUrl = authorPhotoUrl,
        firstSentence = firstSentence
    )
}
