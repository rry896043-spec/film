package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TmdbPageResponse(
    @Json(name = "page") val page: Int = 1,
    @Json(name = "results") val results: List<TmdbMediaDto> = emptyList(),
    @Json(name = "total_pages") val totalPages: Int = 1
)

@JsonClass(generateAdapter = true)
data class TmdbMediaDto(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "title") val title: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "original_title") val originalTitle: String? = null,
    @Json(name = "original_name") val originalName: String? = null,
    @Json(name = "overview") val overview: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "backdrop_path") val backdropPath: String? = null,
    @Json(name = "profile_path") val profilePath: String? = null,
    @Json(name = "vote_average") val voteAverage: Double? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "first_air_date") val firstAirDate: String? = null,
    @Json(name = "media_type") val mediaType: String? = null,
    @Json(name = "popularity") val popularity: Double? = null,
    @Json(name = "original_language") val originalLanguage: String? = null,
    @Json(name = "genre_ids") val genreIds: List<Int> = emptyList(),
    @Json(name = "origin_country") val originCountry: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbVideosResponse(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "results") val results: List<TmdbVideoDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbVideoDto(
    @Json(name = "id") val id: String = "",
    @Json(name = "key") val key: String = "",
    @Json(name = "name") val name: String = "",
    @Json(name = "site") val site: String = "",
    @Json(name = "type") val type: String = "",
    @Json(name = "official") val official: Boolean = false
)

@JsonClass(generateAdapter = true)
data class TmdbTvDetailDto(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "name") val name: String? = null,
    @Json(name = "overview") val overview: String? = null,
    @Json(name = "seasons") val seasons: List<TmdbSeasonDto> = emptyList(),
    @Json(name = "origin_country") val originCountry: List<String> = emptyList(),
    @Json(name = "genres") val genres: List<TmdbGenreDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbMovieDetailDto(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "title") val title: String? = null,
    @Json(name = "overview") val overview: String? = null,
    @Json(name = "runtime") val runtime: Int? = null,
    @Json(name = "genres") val genres: List<TmdbGenreDto> = emptyList(),
    @Json(name = "production_countries") val countries: List<TmdbCountryDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbGenreDto(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "name") val name: String = ""
)

@JsonClass(generateAdapter = true)
data class TmdbCountryDto(
    @Json(name = "iso_3166_1") val iso: String = "",
    @Json(name = "name") val name: String = ""
)

@JsonClass(generateAdapter = true)
data class TmdbSeasonDto(
    @Json(name = "season_number") val seasonNumber: Int = 0,
    @Json(name = "name") val name: String = "",
    @Json(name = "episode_count") val episodeCount: Int = 0
)

@JsonClass(generateAdapter = true)
data class TmdbSeasonDetailDto(
    @Json(name = "episodes") val episodes: List<TmdbEpisodeDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbEpisodeDto(
    @Json(name = "episode_number") val episodeNumber: Int = 1,
    @Json(name = "name") val name: String? = null,
    @Json(name = "runtime") val runtime: Int? = null,
    @Json(name = "overview") val overview: String? = null
)

@JsonClass(generateAdapter = true)
data class TmdbCreditsDto(
    @Json(name = "cast") val cast: List<TmdbCastDto> = emptyList(),
    @Json(name = "crew") val crew: List<TmdbCrewDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbCastDto(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "name") val name: String = "",
    @Json(name = "character") val character: String? = null,
    @Json(name = "profile_path") val profilePath: String? = null,
    @Json(name = "popularity") val popularity: Double? = null
)

@JsonClass(generateAdapter = true)
data class TmdbCrewDto(
    @Json(name = "name") val name: String = "",
    @Json(name = "job") val job: String? = null
)

@JsonClass(generateAdapter = true)
data class TmdbPersonDetailDto(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "name") val name: String = "",
    @Json(name = "biography") val biography: String? = null,
    @Json(name = "profile_path") val profilePath: String? = null
)

@JsonClass(generateAdapter = true)
data class TmdbCombinedCreditsDto(
    @Json(name = "cast") val cast: List<TmdbMediaDto> = emptyList()
)
