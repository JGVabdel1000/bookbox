package he2b.be.letterbox.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

/**
 * Singleton providing Retrofit instance for OpenLibrary API.
 * Configures Moshi JSON parser with Kotlin reflection adapter.
 * Base URL: https://openlibrary.org/
 */
object OpenLibraryService {

    private const val BASE_URL = "https://openlibrary.org/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: OpenLibraryApiService = retrofit.create(OpenLibraryApiService::class.java)
}
