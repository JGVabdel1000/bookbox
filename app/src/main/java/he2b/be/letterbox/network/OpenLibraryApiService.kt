package he2b.be.letterbox.network

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service interface for OpenLibrary API communication.
 * Provides endpoints for:
 * - Searching books by title
 * - Searching books by ISBN
 * - Fetching detailed work information
 * - Fetching edition-specific information
 * - Retrieving author and ratings data
 */
interface OpenLibraryApiService {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("title") title: String
    ): OpenLibraryResponse

    @GET("search.json")
    suspend fun searchBooksByIsbn(
        @Query("isbn") isbn: String
    ): OpenLibraryResponse

    @GET("works/{work_id}.json")
    suspend fun getWorkDetails(
        @Path("work_id") workId: String
    ): OpenLibraryWorkResponse

    @GET("isbn/{isbn}.json")
    suspend fun getBookByIsbn(
        @Path("isbn") isbn: String
    ): OpenLibraryEditionResponse

    // To get an edition via its key (e.g., OL25662116M)
    @GET("books/{edition_key}.json")
    suspend fun getBookByEditionKey(
        @Path("edition_key") editionKey: String
    ): OpenLibraryEditionResponse


    // --- NEW ENDPOINTS ADDED ---

    @GET("/works/{work_id}/ratings.json")
    suspend fun getWorkRatings(
        @Path("work_id") workId: String
    ): OpenLibraryRatingsResponse

    @GET("{author_key}.json") // The full path is in the key, e.g.: /authors/OL23919A
    suspend fun getAuthorDetails(
        @Path("author_key", encoded = true) authorKey: String
    ): OpenLibraryAuthorResponse

    // The excerpts API is sometimes useful, but the info is already in "works"
    // Keeping it here just in case, but will prefer the data from the "Work" API
    @GET("/works/{work_id}/excerpts.json")
    suspend fun getWorkExcerpts(
        @Path("work_id") workId: String
    ): OpenLibraryExcerptsResponse
}
