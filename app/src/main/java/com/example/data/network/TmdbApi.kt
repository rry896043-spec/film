package com.example.data.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface TmdbApiService {
    @GET("trending/movie/week")
    suspend fun getTrendingMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "ar-SA",
        @Query("page") page: Int = 1
    ): TmdbPageResponse

    @GET("trending/tv/week")
    suspend fun getTrendingSeries(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "ar-SA",
        @Query("page") page: Int = 1
    ): TmdbPageResponse

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "ar-SA",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("with_original_language") originalLanguage: String? = null,
        @Query("with_origin_country") originCountry: String? = null,
        @Query("with_genres") genres: String? = null,
        @Query("primary_release_year") year: String? = null,
        @Query("vote_count.gte") minVotes: Int? = null,
        @Query("page") page: Int = 1
    ): TmdbPageResponse

    @GET("discover/tv")
    suspend fun discoverSeries(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "ar-SA",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("with_original_language") originalLanguage: String? = null,
        @Query("with_origin_country") originCountry: String? = null,
        @Query("with_genres") genres: String? = null,
        @Query("first_air_date_year") year: String? = null,
        @Query("vote_count.gte") minVotes: Int? = null,
        @Query("page") page: Int = 1
    ): TmdbPageResponse

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("api_key") apiKey: String,
        @Query("query") query: String,
        @Query("language") language: String = "ar-SA",
        @Query("page") page: Int = 1
    ): TmdbPageResponse

    @GET("{type}/{id}/videos")
    suspend fun getVideos(
        @Path("type") type: String,
        @Path("id") id: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "ar-SA"
    ): TmdbVideosResponse

    @GET("movie/{id}")
    suspend fun getMovieDetails(
        @Path("id") id: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "ar-SA"
    ): TmdbMovieDetailDto

    @GET("tv/{id}")
    suspend fun getTvDetails(
        @Path("id") id: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "ar-SA"
    ): TmdbTvDetailDto

    @GET("tv/{id}/season/{season_number}")
    suspend fun getSeasonDetails(
        @Path("id") id: Int,
        @Path("season_number") seasonNumber: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "ar-SA"
    ): TmdbSeasonDetailDto

    @GET("{type}/{id}/credits")
    suspend fun getCredits(
        @Path("type") type: String,
        @Path("id") id: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "ar-SA"
    ): TmdbCreditsDto

    @GET("person/{id}")
    suspend fun getPersonDetails(
        @Path("id") id: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "ar-SA"
    ): TmdbPersonDetailDto

    @GET("person/{id}/combined_credits")
    suspend fun getPersonCombinedCredits(
        @Path("id") id: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "ar-SA"
    ): TmdbCombinedCreditsDto
}

object TmdbClient {
    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    val api: TmdbApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.themoviedb.org/3/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TmdbApiService::class.java)
    }
}
