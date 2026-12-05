package com.example.movierandomizer

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

const val TMDB_KEY = "JOUW_TMDB_API_KEY"   // https://www.themoviedb.org/settings/api
const val NASA_KEY = "DEMO_KEY"             // https://api.nasa.gov
const val IMG_BASE = "https://image.tmdb.org/t/p/w500"

data class Genre(val id: Int, val name: String)
data class GenreResponse(val genres: List<Genre>)
data class Movie(
    val id: Int,
    val title: String,
    val overview: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val voteAverage: Double?
)
data class MovieResponse(val results: List<Movie>)
data class Apod(
    val title: String,
    val explanation: String,
    val url: String,
    @SerializedName("media_type") val mediaType: String
)

interface TmdbApi {
    @GET("genre/movie/list")
    suspend fun genres(
        @Query("api_key") key: String = TMDB_KEY,
        @Query("language") lang: String = "en-US"
    ): GenreResponse

    @GET("discover/movie")
    suspend fun discover(
        @Query("with_genres") genres: String?,
        @Query("sort_by") sortBy: String,
        @Query("vote_count.gte") minVotes: Int,
        @Query("page") page: Int,
        @Query("api_key") key: String = TMDB_KEY,
        @Query("language") lang: String = "en-US"
    ): MovieResponse
}

interface NasaApi {
    @GET("planetary/apod")
    suspend fun apod(@Query("api_key") key: String = NASA_KEY): Apod
}

object Api {
    val tmdb: TmdbApi = Retrofit.Builder().baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create()).build().create(TmdbApi::class.java)
    val nasa: NasaApi = Retrofit.Builder().baseUrl("https://api.nasa.gov/")
        .addConverterFactory(GsonConverterFactory.create()).build().create(NasaApi::class.java)
}
