package com.example.data.repository

import com.example.BuildConfig
import com.example.data.local.CuratedCatalog
import com.example.data.model.ActorProfile
import com.example.data.model.ArabicSearchNormalizer
import com.example.data.model.CastMember
import com.example.data.model.EpisodeInfo
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.MediaVideo
import com.example.data.model.SeasonInfo
import com.example.data.network.TmdbClient
import com.example.data.network.TmdbMediaDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

data class HomeFeed(
    val featured: List<MediaItem>,
    val trendingAll: List<MediaItem>,
    val arabicMovies: List<MediaItem>,
    val egyptianMovies: List<MediaItem>,
    val arabicSeries: List<MediaItem>,
    val popularMovies: List<MediaItem>,
    val popularSeries: List<MediaItem>,
    val recentlyAdded: List<MediaItem>,
    val recommended: List<MediaItem>,
    val usingLiveApi: Boolean
)

class MediaRepository {

    fun resolveTmdbApiKey(userOverride: String): String {
        val overrideTrim = userOverride.trim()
        if (overrideTrim.isNotBlank() && overrideTrim != "MY_TMDB_API_KEY") return overrideTrim
        val buildKey = try {
            BuildConfig.TMDB_API_KEY.trim()
        } catch (_: Throwable) {
            ""
        }
        return if (buildKey.isNotBlank() && buildKey != "MY_TMDB_API_KEY") buildKey else ""
    }

    suspend fun loadHomeFeed(
        customItems: List<MediaItem>,
        userApiKeyOverride: String,
        language: String
    ): HomeFeed = withContext(Dispatchers.IO) {
        val apiKey = resolveTmdbApiKey(userApiKeyOverride)
        val langCode = if (language == "en") "en-US" else "ar-SA"

        if (apiKey.isBlank()) {
            return@withContext buildCuratedFeed(customItems)
        }

        try {
            coroutineScope {
                val moviesDef = async { runCatching { TmdbClient.api.getTrendingMovies(apiKey, langCode).results }.getOrDefault(emptyList()) }
                val seriesDef = async { runCatching { TmdbClient.api.getTrendingSeries(apiKey, langCode).results }.getOrDefault(emptyList()) }
                val arabicMoviesDef = async {
                    runCatching {
                        TmdbClient.api.discoverMovies(apiKey, langCode, originalLanguage = "ar", minVotes = 5).results
                    }.getOrDefault(emptyList())
                }
                val egyptianDef = async {
                    runCatching {
                        TmdbClient.api.discoverMovies(apiKey, langCode, originCountry = "EG", minVotes = 5).results
                    }.getOrDefault(emptyList())
                }
                val arabicSeriesDef = async {
                    runCatching {
                        TmdbClient.api.discoverSeries(apiKey, langCode, originalLanguage = "ar", minVotes = 3).results
                    }.getOrDefault(emptyList())
                }

                val liveMovies = moviesDef.await().mapNotNull { it.toMediaItem(MediaType.MOVIE) }
                val liveSeries = seriesDef.await().mapNotNull { it.toMediaItem(MediaType.TV) }
                val liveArabicMovies = arabicMoviesDef.await().mapNotNull { it.toMediaItem(MediaType.MOVIE) }
                val liveEgyptian = egyptianDef.await().mapNotNull { it.toMediaItem(MediaType.MOVIE) }
                val liveArabicSeries = arabicSeriesDef.await().mapNotNull { it.toMediaItem(MediaType.TV) }

                if (liveMovies.isEmpty() && liveSeries.isEmpty()) {
                    return@coroutineScope buildCuratedFeed(customItems)
                }

                val curated = CuratedCatalog.items
                val featured = (customItems.take(2) + liveMovies.take(6)).ifEmpty { curated.take(6) }
                HomeFeed(
                    featured = featured,
                    trendingAll = (liveMovies.take(5) + liveSeries.take(5)).sortedByDescending { it.rating }.take(10),
                    arabicMovies = (customItems.filter { it.mediaType == MediaType.MOVIE } + liveArabicMovies + curated.filter { "arabic_movies" in it.categoryTags }).distinctBy { it.id },
                    egyptianMovies = (liveEgyptian + curated.filter { "egyptian_movies" in it.categoryTags }).distinctBy { it.id },
                    arabicSeries = (customItems.filter { it.mediaType == MediaType.TV } + liveArabicSeries + curated.filter { "arabic_series" in it.categoryTags }).distinctBy { it.id },
                    popularMovies = (liveMovies + curated.filter { it.mediaType == MediaType.MOVIE }).distinctBy { it.id },
                    popularSeries = (liveSeries + curated.filter { it.mediaType == MediaType.TV }).distinctBy { it.id },
                    recentlyAdded = (customItems + liveMovies.take(6) + liveSeries.take(6)).distinctBy { it.id },
                    recommended = (liveMovies.shuffled().take(6) + liveSeries.shuffled().take(6)).distinctBy { it.id },
                    usingLiveApi = true
                )
            }
        } catch (_: Throwable) {
            buildCuratedFeed(customItems)
        }
    }

    private fun buildCuratedFeed(customItems: List<MediaItem>): HomeFeed {
        val all = (customItems + CuratedCatalog.items).distinctBy { "${it.mediaType.apiValue}-${it.id}" }
        return HomeFeed(
            featured = all.filter { it.isCustom || "featured" in it.categoryTags }.ifEmpty { all.take(5) },
            trendingAll = all.filter { "trending" in it.categoryTags }.ifEmpty { all }.sortedByDescending { it.rating }.take(10),
            arabicMovies = all.filter { it.mediaType == MediaType.MOVIE && ("arabic_movies" in it.categoryTags || it.country == "مصر") },
            egyptianMovies = all.filter { it.mediaType == MediaType.MOVIE && (it.country == "مصر" || "egyptian_movies" in it.categoryTags) },
            arabicSeries = all.filter { it.mediaType == MediaType.TV && ("arabic_series" in it.categoryTags || it.country == "مصر") },
            popularMovies = all.filter { it.mediaType == MediaType.MOVIE }.sortedByDescending { it.rating },
            popularSeries = all.filter { it.mediaType == MediaType.TV }.sortedByDescending { it.rating },
            recentlyAdded = (customItems + all.sortedByDescending { it.releaseDate }).distinctBy { it.id }.take(12),
            recommended = all.sortedByDescending { it.rating }.take(12),
            usingLiveApi = false
        )
    }

    suspend fun search(
        query: String,
        localPool: List<MediaItem>,
        userApiKeyOverride: String,
        language: String,
        smartIntent: SmartSearchIntent? = null
    ): List<MediaItem> = withContext(Dispatchers.IO) {
        val intent = smartIntent ?: EgyptianSmartSearch.parse(query)
        val apiKey = resolveTmdbApiKey(userApiKeyOverride)
        val langCode = if (language == "en") "en-US" else "ar-SA"

        // 1. Smart Egyptian intent discovery mode (e.g., "ابحث لي عن فيلم عربي مصري" or "فيلم اكشن")
        if (intent.isSmartFilter) {
            val localMatches = localPool.filter { EgyptianSmartSearch.matchesLocal(it, intent) }.let { list ->
                when (intent.sortBy) {
                    "vote_average.desc" -> list.sortedByDescending { it.rating }
                    "primary_release_date.desc" -> list.sortedByDescending { it.releaseDate }
                    else -> list
                }
            }
            if (apiKey.isBlank()) return@withContext localMatches

            val movieGenresParam = intent.movieGenreIds.takeIf { it.isNotEmpty() }?.joinToString(",")
            val tvGenresParam = intent.tvGenreIds.takeIf { it.isNotEmpty() }?.joinToString(",")
            val minVotes = if (intent.sortBy == "vote_average.desc") {
                if (intent.originCountry == "EG" || intent.originalLanguage == "ar") 10 else 150
            } else {
                if (intent.originCountry == "EG" || intent.originalLanguage == "ar") 3 else 20
            }

            val remote = coroutineScope {
                val wantMovies = intent.mediaType == null || intent.mediaType == MediaType.MOVIE
                val wantTv = intent.mediaType == null || intent.mediaType == MediaType.TV

                val moviesJob = if (wantMovies) async {
                    runCatching {
                        TmdbClient.api.discoverMovies(
                            apiKey = apiKey,
                            language = langCode,
                            sortBy = intent.sortBy,
                            originalLanguage = intent.originalLanguage,
                            originCountry = intent.originCountry,
                            genres = movieGenresParam,
                            year = intent.year,
                            minVotes = minVotes
                        ).results.mapNotNull { it.toMediaItem(MediaType.MOVIE) }
                    }.getOrDefault(emptyList())
                } else null

                val tvJob = if (wantTv) async {
                    val tvSort = if (intent.sortBy == "primary_release_date.desc") "first_air_date.desc" else intent.sortBy
                    runCatching {
                        TmdbClient.api.discoverSeries(
                            apiKey = apiKey,
                            language = langCode,
                            sortBy = tvSort,
                            originalLanguage = intent.originalLanguage,
                            originCountry = intent.originCountry,
                            genres = tvGenresParam,
                            year = intent.year,
                            minVotes = if (intent.originCountry == "EG" || intent.originalLanguage == "ar") 2 else 20
                        ).results.mapNotNull { it.toMediaItem(MediaType.TV) }
                    }.getOrDefault(emptyList())
                } else null

                val m = moviesJob?.await().orEmpty()
                val t = tvJob?.await().orEmpty()
                (m + t)
            }

            // Combine remote (fresh posters from TMDB Discover) + local verified hits
            val merged = (remote + localMatches).distinctBy { "${it.mediaType.apiValue}-${it.id}" }
            return@withContext when (intent.sortBy) {
                "vote_average.desc" -> merged.sortedByDescending { it.rating }
                "primary_release_date.desc" -> merged.sortedByDescending { it.releaseDate }
                else -> merged
            }
        }

        // 2. Classic title/actor search mode (Arabic + English normalized)
        val localMatches = localPool.filter { ArabicSearchNormalizer.matches(it, query) }
        if (apiKey.isBlank() || query.isBlank()) return@withContext localMatches

        val coreQuery = ArabicSearchNormalizer.extractCoreQuery(query)
        val remote = runCatching {
            TmdbClient.api.searchMulti(apiKey, coreQuery.ifBlank { query }, langCode).results
                .filter { it.mediaType == "movie" || it.mediaType == "tv" }
                .mapNotNull { it.toMediaItem(if (it.mediaType == "tv") MediaType.TV else MediaType.MOVIE) }
        }.getOrDefault(emptyList())

        (localMatches + remote).distinctBy { "${it.mediaType.apiValue}-${it.id}" }
    }

    suspend fun loadVideos(
        media: MediaItem,
        userApiKeyOverride: String,
        language: String
    ): List<MediaVideo> = withContext(Dispatchers.IO) {
        val apiKey = resolveTmdbApiKey(userApiKeyOverride)
        if (apiKey.isBlank()) return@withContext emptyList()
        val primaryLang = if (language == "en") "en-US" else "ar-SA"
        val primary = runCatching {
            TmdbClient.api.getVideos(media.mediaType.apiValue, media.id, apiKey, primaryLang).results
        }.getOrDefault(emptyList())

        val fallback = if (primary.size < 3 && primaryLang != "en-US") {
            runCatching {
                TmdbClient.api.getVideos(media.mediaType.apiValue, media.id, apiKey, "en-US").results
            }.getOrDefault(emptyList())
        } else emptyList()

        (primary + fallback)
            .filter { it.site.equals("YouTube", ignoreCase = true) && it.key.isNotBlank() }
            .distinctBy { it.key }
            .sortedWith(
                compareByDescending<com.example.data.network.TmdbVideoDto> { it.type.equals("Trailer", true) }
                    .thenByDescending { it.official }
                    .thenByDescending { it.type.equals("Teaser", true) }
            )
            .take(10)
            .map {
                MediaVideo(
                    id = it.id.ifBlank { it.key },
                    key = it.key,
                    name = it.name.ifBlank { media.title },
                    site = it.site,
                    type = it.type,
                    official = it.official
                )
            }
    }

    suspend fun loadCastAndDirector(
        media: MediaItem,
        userApiKeyOverride: String,
        language: String
    ): Pair<List<CastMember>, String?> = withContext(Dispatchers.IO) {
        val fallbackCast = CuratedCatalog.castForMedia(media.id)
        val apiKey = resolveTmdbApiKey(userApiKeyOverride)
        if (apiKey.isBlank()) return@withContext fallbackCast to media.director
        val langCode = if (language == "en") "en-US" else "ar-SA"
        runCatching {
            val dto = TmdbClient.api.getCredits(media.mediaType.apiValue, media.id, apiKey, langCode)
            val cast = dto.cast.take(15).map {
                CastMember(
                    id = it.id,
                    name = it.name,
                    character = it.character.orEmpty(),
                    profilePath = it.profilePath,
                    popularity = it.popularity ?: 0.0
                )
            }
            val director = dto.crew.firstOrNull { it.job == "Director" }?.name ?: media.director
            (if (cast.isNotEmpty()) cast else fallbackCast) to director
        }.getOrDefault(fallbackCast to media.director)
    }

    suspend fun loadSeasons(
        tvId: Int,
        userApiKeyOverride: String,
        language: String
    ): List<SeasonInfo> = withContext(Dispatchers.IO) {
        val apiKey = resolveTmdbApiKey(userApiKeyOverride)
        if (apiKey.isBlank()) {
            return@withContext listOf(
                SeasonInfo(1, "الموسم 1", 10),
                SeasonInfo(2, "الموسم 2", 10)
            )
        }
        val langCode = if (language == "en") "en-US" else "ar-SA"
        runCatching {
            TmdbClient.api.getTvDetails(tvId, apiKey, langCode).seasons
                .filter { it.seasonNumber > 0 }
                .map { SeasonInfo(it.seasonNumber, it.name.ifBlank { "الموسم ${it.seasonNumber}" }, it.episodeCount) }
        }.getOrDefault(listOf(SeasonInfo(1, "الموسم 1", 10)))
    }

    suspend fun loadEpisodes(
        tvId: Int,
        seasonNumber: Int,
        userApiKeyOverride: String,
        language: String
    ): List<EpisodeInfo> = withContext(Dispatchers.IO) {
        val apiKey = resolveTmdbApiKey(userApiKeyOverride)
        if (apiKey.isBlank()) {
            return@withContext (1..10).map {
                EpisodeInfo(it, "الحلقة $it", 45, "مشاهدة الحلقة $it من الموسم $seasonNumber عبر سيرفرات NEGM MOVIES.")
            }
        }
        val langCode = if (language == "en") "en-US" else "ar-SA"
        runCatching {
            TmdbClient.api.getSeasonDetails(tvId, seasonNumber, apiKey, langCode).episodes.map {
                EpisodeInfo(it.episodeNumber, it.name.orEmpty().ifBlank { "الحلقة ${it.episodeNumber}" }, it.runtime, it.overview.orEmpty())
            }
        }.getOrDefault(
            (1..10).map { EpisodeInfo(it, "الحلقة $it", 45) }
        )
    }

    suspend fun loadActorProfile(
        actor: CastMember,
        userApiKeyOverride: String,
        language: String
    ): ActorProfile = withContext(Dispatchers.IO) {
        val fallbackProfile = ActorProfile(
            id = actor.id,
            name = actor.name,
            biography = CuratedCatalog.bioForActor(actor.id),
            profilePath = actor.profilePath,
            credits = CuratedCatalog.creditsForActor(actor.id)
        )
        val apiKey = resolveTmdbApiKey(userApiKeyOverride)
        if (apiKey.isBlank() || actor.id in 10000..10999) {
            return@withContext fallbackProfile
        }
        val langCode = if (language == "en") "en-US" else "ar-SA"
        runCatching {
            val detail = TmdbClient.api.getPersonDetails(actor.id, apiKey, langCode)
            val credits = TmdbClient.api.getPersonCombinedCredits(actor.id, apiKey, langCode).cast
                .sortedByDescending { it.popularity ?: 0.0 }
                .take(15)
                .mapNotNull { it.toMediaItem(if (it.mediaType == "tv") MediaType.TV else MediaType.MOVIE) }
            ActorProfile(
                id = detail.id,
                name = detail.name.ifBlank { actor.name },
                biography = detail.biography.orEmpty().ifBlank { fallbackProfile.biography },
                profilePath = detail.profilePath ?: actor.profilePath,
                credits = if (credits.isNotEmpty()) credits else fallbackProfile.credits
            )
        }.getOrDefault(fallbackProfile)
    }

    private fun TmdbMediaDto.toMediaItem(defaultType: MediaType): MediaItem? {
        if (id <= 0) return null
        val resolvedType = when (mediaType) {
            "tv" -> MediaType.TV
            "movie" -> MediaType.MOVIE
            else -> if (!firstAirDate.isNullOrBlank() && releaseDate.isNullOrBlank()) MediaType.TV else defaultType
        }
        val resolvedTitle = title ?: name ?: originalTitle ?: originalName ?: return null
        val resolvedGenres = genreIds.mapNotNull { EgyptianSmartSearch.genreNameAr(it) }.distinct()
        val resolvedCountry = when {
            originCountry.contains("EG") -> "مصر"
            originalLanguage == "ar" -> "العالم العربي"
            originCountry.isNotEmpty() -> originCountry.first()
            else -> ""
        }
        return MediaItem(
            id = id,
            title = resolvedTitle,
            originalTitle = originalTitle ?: originalName ?: resolvedTitle,
            overview = overview.orEmpty(),
            posterPath = posterPath,
            backdropPath = backdropPath,
            rating = voteAverage ?: 0.0,
            releaseDate = releaseDate ?: firstAirDate.orEmpty(),
            mediaType = resolvedType,
            genres = resolvedGenres,
            country = resolvedCountry
        )
    }
}
