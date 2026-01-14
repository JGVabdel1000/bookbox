package he2b.be.letterbox.network

import com.squareup.moshi.Json

data class OpenLibraryResponse(
    val docs: List<OpenLibraryBook>?
)

data class OpenLibraryBook(
    @Json(name = "key") val key: String?,
    @Json(name = "title") val title: String?,
    @Json(name = "author_name") val author_name: List<String>?,
    @Json(name = "cover_i") val cover_i: Int?,
    @Json(name = "first_publish_year") val first_publish_year: Int?,
    @Json(name = "isbn") val isbn: List<String>?,
    @Json(name = "cover_edition_key") val cover_edition_key: String?,
    @Json(name = "edition_count") val edition_count: Int?,
    @Json(name = "language") val language: List<String>?,
    @Json(name = "has_fulltext") val has_fulltext: Boolean?,
    @Json(name = "ebook_access") val ebook_access: String?,
    @Json(name = "publisher") val publisher: List<String>?,
    @Json(name = "publish_year") val publish_year: List<Int>?
)

// Modifié : Ajout de 'authors' et 'excerpts'
data class OpenLibraryWorkResponse(
    @Json(name = "description") val description: Any?,
    @Json(name = "title") val title: String?,
    @Json(name = "covers") val covers: List<Int>?,
    @Json(name = "subjects") val subjects: List<String>?,
    @Json(name = "subject_people") val subject_people: List<String>?,
    @Json(name = "subject_places") val subject_places: List<String>?,
    @Json(name = "first_publish_date") val first_publish_date: String?,
    @Json(name = "authors") val authors: List<WorkAuthor>?, // Pour obtenir la clé de l'auteur
    @Json(name = "excerpts") val excerpts: List<ExcerptInfo>? // Pour la première phrase
)

data class OpenLibraryEditionResponse(
    @Json(name = "title") val title: String?,
    @Json(name = "authors") val authors: List<AuthorRef>?,
    @Json(name = "publishers") val publishers: List<String>?,
    @Json(name = "publish_date") val publish_date: String?,
    @Json(name = "isbn_13") val isbn_13: List<String>?,
    @Json(name = "isbn_10") val isbn_10: List<String>?,
    @Json(name = "number_of_pages") val number_of_pages: Int?,
    @Json(name = "covers") val covers: List<Int>?,
    @Json(name = "description") val description: Any?,
    @Json(name = "languages") val languages: List<LanguageRef>?
)

data class AuthorRef(@Json(name = "key") val key: String?)
data class LanguageRef(@Json(name = "key") val key: String?)
data class WorkAuthor(@Json(name = "author") val author: AuthorRef)
data class ExcerptInfo(@Json(name = "excerpt") val excerpt: String?, @Json(name = "comment") val comment: String?)


// --- NOUVELLES CLASSES DE DONNÉES AJOUTÉES ---

// Pour l'API Ratings
data class OpenLibraryRatingsResponse(
    @Json(name = "summary") val summary: RatingSummary?
)
data class RatingSummary(
    @Json(name = "average") val average: Double?,
    @Json(name = "count") val count: Int?
)

// Pour l'API Author
data class OpenLibraryAuthorResponse(
    @Json(name = "name") val name: String?,
    @Json(name = "bio") val bio: Any?, // Peut être une String ou une Map
    @Json(name = "photos") val photos: List<Int>?
)

// Pour l'API Excerpts (alternative)
data class OpenLibraryExcerptsResponse(
    @Json(name = "excerpts") val excerpts: List<ExcerptInfo>?
)
