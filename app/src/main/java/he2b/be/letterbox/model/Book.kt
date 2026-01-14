package he2b.be.letterbox.model

import java.text.DecimalFormat

data class Book(
    val id: String,val title: String,
    val authors: List<String>?,
    val isbn: String?,
    val coverUrl: String?,
    val description: String?,
    val publishedDate: String?,
    var isFavorite: Boolean = false,
    var status: ReadingStatus = ReadingStatus.TO_READ,
    val coverEditionKey: String? = null, // Ajouter ce champ
    
    // Progrès de lecture
    var currentPage: Int? = null,
    var totalPages: Int? = null,

    // Champs existants conservés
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
    var personalRating: Int? = null // Note personnelle de 0 à 5 étoiles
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