package he2b.be.letterbox.model

import java.text.DecimalFormat

/**
 * Domain model representing a book.
 * Combines metadata from OpenLibrary API with user collection data.
 * 
 * Fields:
 * - API fields: id, title, authors, isbn, coverUrl, description, publishedDate
 * - Collection fields: isFavorite (bookmarked), status (reading progress), rating
 * - Progress tracking: currentPage, totalPages, readingDate, finishedDate
 * - Cover optimization: coverEditionKey for direct cover image lookup
 */
data class Book(
    val id: String,val title: String,
    val authors: List<String>?,
    val isbn: String?,
    val coverUrl: String?,
    val description: String?,
    val publishedDate: String?,
    var isFavorite: Boolean = false,
    var status: ReadingStatus = ReadingStatus.TO_READ,
    val coverEditionKey: String? = null, // Add this field
    
    // Reading progress
    var currentPage: Int? = null,
    var totalPages: Int? = null,

    // Existing fields preserved
    val editionCount: Int? = null,
    val languages: List<String>? = null,
    val numberOfPages: Int? = null,
    val publisher: String? = null,
    val subjects: List<String>? = null,
    val hasFulltext: Boolean? = false,
    val ebookAccess: String? = null,

    // --- NOUVEAUX CHAMPS POUR LES INFOS ENRICHIES ---
    val averageRating: Double? = null,
    val ratingsCount: Int? = null,
    val characters: List<String>? = null,
    val places: List<String>? = null,
    val authorBio: String? = null,
    val authorPhotoUrl: String? = null,
    val firstSentence: String? = null,
    var personalRating: Int? = null // Personal rating from 0 to 5 stars
) {
    /**
     * Surcharge de toString() pour un affichage détaillé dans les logs.
     * Chaque champ est sur sa propre ligne pour une meilleure lisibilité.
     */
    override fun toString(): String {
        return """
            ID:               $id
            Title:            $title
            Authors:          ${authors?.joinToString(", ")}
            ISBN:             $isbn
            Cover URL:        $coverUrl
            Published Date:   $publishedDate
            Publisher:        $publisher
            Number of Pages:  $numberOfPages
            Edition Count:    $editionCount
            Languages:        ${languages?.joinToString(", ")}
            Subjects:         ${subjects?.joinToString(", ")}
            Characters:       ${characters?.joinToString(", ")}
            Places:           ${places?.joinToString(", ")}
            Description:      ${description?.take(70)}...
            First Sentence:   ${firstSentence?.take(70)}...
            Average Rating:   ${averageRating?.let { DecimalFormat("#.##").format(it) }}
            Ratings Count:    $ratingsCount
            Author Bio:       ${authorBio?.take(70)}...
            Author Photo URL: $authorPhotoUrl
            Has Fulltext:     $hasFulltext
            Ebook Access:     $ebookAccess
            Is Favorite:      $isFavorite
            Status:           $status
        """.trimIndent()
    }
}