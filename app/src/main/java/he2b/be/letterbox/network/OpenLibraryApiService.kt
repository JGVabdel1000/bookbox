package he2b.be.letterbox.network

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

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

    // Pour obtenir une édition via sa clé (ex: OL25662116M)
    @GET("books/{edition_key}.json")
    suspend fun getBookByEditionKey(
        @Path("edition_key") editionKey: String
    ): OpenLibraryEditionResponse


    // --- NOUVEAUX ENDPOINTS AJOUTÉS ---

    @GET("/works/{work_id}/ratings.json")
    suspend fun getWorkRatings(
        @Path("work_id") workId: String
    ): OpenLibraryRatingsResponse

    @GET("{author_key}.json") // Le chemin complet est dans la clé, ex: /authors/OL23919A
    suspend fun getAuthorDetails(
        @Path("author_key", encoded = true) authorKey: String
    ): OpenLibraryAuthorResponse

    // L'API "excerpts" est parfois utile, mais l'info est déjà dans "works"
    // On la garde ici au cas où, mais on privilégiera la donnée de l'API "Work"
    @GET("/works/{work_id}/excerpts.json")
    suspend fun getWorkExcerpts(
        @Path("work_id") workId: String
    ): OpenLibraryExcerptsResponse
}
