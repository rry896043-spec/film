package com.example.data.model

import java.util.Locale

enum class MediaType(val apiValue: String, val labelAr: String, val labelEn: String) {
    MOVIE("movie", "فيلم", "Movie"),
    TV("tv", "مسلسل", "Series")
}

enum class StreamingServer(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val subtitleAr: String,
    val qualityTag: String,
    val allowedHosts: Set<String>
) {
    VIDSRC(
        id = "vidsrc",
        labelAr = "نجم موفيز 1",
        labelEn = "NEGM MOVIES 1",
        subtitleAr = "VIP • أساسي فائق",
        qualityTag = "1080p",
        allowedHosts = setOf("vidsrc.me", "vidsrc.xyz", "vidsrc.in", "vidsrc.pm", "vidsrc.net", "cloudnestra.com")
    ),
    VIDSRC_TO(
        id = "vidsrc_me",
        labelAr = "نجم موفيز 2",
        labelEn = "NEGM MOVIES 2",
        subtitleAr = "Ultra • سريع جداً",
        qualityTag = "1080p",
        allowedHosts = setOf("vidsrc.to", "vidsrc.cc", "vidplay.online", "megacloud.tv", "vidplay.site")
    ),
    SUPEREMBED(
        id = "superembed",
        labelAr = "نجم موفيز 3",
        labelEn = "NEGM MOVIES 3",
        subtitleAr = "Fast • متعدد المصادر",
        qualityTag = "HD",
        allowedHosts = setOf("multiembed.mov", "streamingnow.mov", "superembed.stream")
    ),
    VIDLINK(
        id = "vidlink",
        labelAr = "نجم موفيز 4",
        labelEn = "NEGM MOVIES 4",
        subtitleAr = "Pro • أحدث سيرفر",
        qualityTag = "4K",
        allowedHosts = setOf("vidlink.pro", "videostr.net")
    ),
    AUTOEMBED(
        id = "autoembed",
        labelAr = "نجم موفيز 5",
        labelEn = "NEGM MOVIES 5",
        subtitleAr = "Plus • ثبات عالي",
        qualityTag = "1080p",
        allowedHosts = setOf("autoembed.co", "player.autoembed.cc", "autoembed.cc")
    ),
    TWOEMBED(
        id = "twoembed",
        labelAr = "نجم موفيز 6",
        labelEn = "NEGM MOVIES 6",
        subtitleAr = "Backup • احتياطي",
        qualityTag = "HD",
        allowedHosts = setOf("2embed.cc", "www.2embed.cc", "2embed.skin")
    );

    fun buildEmbedUrl(
        tmdbId: Int,
        mediaType: MediaType,
        season: Int = 1,
        episode: Int = 1
    ): String {
        return when (this) {
            VIDSRC -> if (mediaType == MediaType.TV) {
                "https://vidsrc.me/embed/tv?tmdb=$tmdbId&season=$season&episode=$episode"
            } else {
                "https://vidsrc.me/embed/movie?tmdb=$tmdbId"
            }
            VIDSRC_TO -> if (mediaType == MediaType.TV) {
                "https://vidsrc.to/embed/tv/$tmdbId/$season/$episode"
            } else {
                "https://vidsrc.to/embed/movie/$tmdbId"
            }
            SUPEREMBED -> if (mediaType == MediaType.TV) {
                "https://multiembed.mov/?video_id=$tmdbId&tmdb=1&s=$season&e=$episode"
            } else {
                "https://multiembed.mov/?video_id=$tmdbId&tmdb=1"
            }
            VIDLINK -> if (mediaType == MediaType.TV) {
                "https://vidlink.pro/tv/$tmdbId/$season/$episode"
            } else {
                "https://vidlink.pro/movie/$tmdbId"
            }
            AUTOEMBED -> if (mediaType == MediaType.TV) {
                "https://autoembed.co/tv/tmdb/$tmdbId/$season/$episode"
            } else {
                "https://autoembed.co/movie/tmdb/$tmdbId"
            }
            TWOEMBED -> if (mediaType == MediaType.TV) {
                "https://www.2embed.cc/embedtv/$tmdbId&s=$season&e=$episode"
            } else {
                "https://www.2embed.cc/embed/$tmdbId"
            }
        }
    }

    val origin: String
        get() = when (this) {
            VIDSRC -> "https://vidsrc.me"
            VIDSRC_TO -> "https://vidsrc.to"
            SUPEREMBED -> "https://multiembed.mov"
            VIDLINK -> "https://vidlink.pro"
            AUTOEMBED -> "https://autoembed.co"
            TWOEMBED -> "https://www.2embed.cc"
        }
}

data class MediaItem(
    val id: Int,
    val title: String,
    val originalTitle: String = "",
    val overview: String = "",
    val posterPath: String? = null,
    val backdropPath: String? = null,
    val rating: Double = 0.0,
    val releaseDate: String = "",
    val mediaType: MediaType = MediaType.MOVIE,
    val genres: List<String> = emptyList(),
    val country: String = "",
    val durationMinutes: Int? = null,
    val director: String? = null,
    val categoryTags: Set<String> = emptySet(),
    val isCustom: Boolean = false,
    val directVideoUrl: String? = null
) {
    val year: String
        get() = releaseDate.take(4).ifBlank { "—" }

    val fullPosterUrl: String?
        get() = resolveTmdbImage(posterPath, "w500")

    val fullBackdropUrl: String?
        get() = resolveTmdbImage(backdropPath ?: posterPath, "w1280")

    /**
     * Generates a clean, SEO-friendly slug URL containing the movie or series name.
     * Example: movie/693134-dune-part-two or tv/1396-breaking-bad
     */
    val slug: String
        get() {
            val base = originalTitle.ifBlank { title }
                .lowercase(Locale.ROOT)
                .replace(Regex("[^a-z0-9\\u0600-\\u06FF\\s-]"), "")
                .trim()
                .replace(Regex("\\s+"), "-")
                .trim('-')
            return if (base.isNotBlank()) "$id-$base" else "$id"
        }

    fun sharePath(): String = "${mediaType.apiValue}/$slug"

    fun buildShareUrl(baseUrl: String): String {
        val cleanBase = baseUrl.trim().trimEnd('/')
        return if (cleanBase.isNotBlank()) {
            "$cleanBase/#/${sharePath()}"
        } else {
            "negmmovies://${sharePath()}"
        }
    }

    private fun resolveTmdbImage(path: String?, size: String): String? {
        if (path.isNullOrBlank()) return null
        return if (path.startsWith("http://") || path.startsWith("https://")) {
            path
        } else {
            "https://image.tmdb.org/t/p/$size$path"
        }
    }
}

data class CastMember(
    val id: Int,
    val name: String,
    val character: String = "",
    val profilePath: String? = null,
    val popularity: Double = 0.0
) {
    val fullProfileUrl: String?
        get() = profilePath?.let {
            if (it.startsWith("http")) it else "https://image.tmdb.org/t/p/w300$it"
        }
}

data class ActorProfile(
    val id: Int,
    val name: String,
    val biography: String = "",
    val profilePath: String? = null,
    val credits: List<MediaItem> = emptyList()
) {
    val fullProfileUrl: String?
        get() = profilePath?.let {
            if (it.startsWith("http")) it else "https://image.tmdb.org/t/p/w500$it"
        }
}

data class SeasonInfo(
    val seasonNumber: Int,
    val name: String,
    val episodeCount: Int
)

data class EpisodeInfo(
    val episodeNumber: Int,
    val name: String,
    val runtimeMinutes: Int? = null,
    val overview: String = ""
)

data class MediaComment(
    val id: String,
    val mediaId: Int,
    val userName: String,
    val text: String,
    val timestampMillis: Long
)

data class ContinueWatchingItem(
    val media: MediaItem,
    val season: Int = 1,
    val episode: Int = 1,
    val progress: Float = 0.35f,
    val serverId: String = StreamingServer.VIDSRC.id,
    val updatedAt: Long = System.currentTimeMillis()
)

data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val type: String = "movie",
    val mediaId: Int? = null,
    val mediaType: MediaType = MediaType.MOVIE,
    val imageUrl: String? = null,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

data class NotificationPrefs(
    val masterEnabled: Boolean = true,
    val movieAlerts: Boolean = true,
    val seriesAlerts: Boolean = true,
    val episodeAlerts: Boolean = true,
    val hourlyRecommendations: Boolean = false,
    val quietHoursEnabled: Boolean = true,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 8,
    val maxPerDay: Int = 6
)

data class UserProfile(
    val uid: String = "local-guest",
    val displayName: String = "مشاهد NEGM",
    val email: String = "",
    val avatarIndex: Int = 0,
    val isVip: Boolean = false,
    val isSignedIn: Boolean = false
)

data class VipRequest(
    val id: String,
    val planKey: String,
    val planPrice: String,
    val senderName: String,
    val receiptNote: String,
    val timestampMillis: Long,
    val status: String = "pending"
)

data class PlaybackOptions(
    val quality: String = "1080p HD",
    val speed: String = "1x",
    val audioDub: String = "أصلي + ترجمة عربية"
) {
    companion object {
        val qualities = listOf("Auto", "4K UHD", "1080p HD", "720p HD", "480p SD")
        val speeds = listOf("0.5x", "0.75x", "1x", "1.25x", "1.5x", "2x")
        val audioTracks = listOf("أصلي + ترجمة عربية", "مدبلج عربي", "مدبلج مصري", "إنجليزي أصلي")
    }
}

enum class DownloadStatus(val labelAr: String) {
    DOWNLOADING("جاري التحميل"),
    COMPLETED("محفوظ بدون نت"),
    FAILED("فشل التحميل")
}

data class OfflineDownload(
    val id: String,
    val media: MediaItem,
    val season: Int = 1,
    val episode: Int = 1,
    val sourceUrl: String,
    val localPath: String,
    val downloadManagerId: Long = -1L,
    val status: DownloadStatus = DownloadStatus.DOWNLOADING,
    val progress: Int = 0,
    val sizeBytes: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

data class MediaVideo(
    val id: String,
    val key: String,
    val name: String,
    val site: String = "YouTube",
    val type: String = "Trailer",
    val official: Boolean = false
) {
    val labelAr: String
        get() = when (type.lowercase(Locale.ROOT)) {
            "trailer" -> "إعلان رسمي"
            "teaser" -> "تشويقية"
            "clip" -> "لقطة"
            "featurette" -> "كواليس"
            else -> "فيديو"
        }

    val thumbnailUrl: String
        get() = "https://img.youtube.com/vi/$key/hqdefault.jpg"

    val watchUrl: String
        get() = "https://www.youtube.com/watch?v=$key"

    val embedUrl: String
        get() = "https://www.youtube-nocookie.com/embed/$key?autoplay=1&rel=0&modestbranding=1"
}

data class AppSettings(
    val language: String = "ar",
    val videoQuality: String = "Auto (HD)",
    val autoplayNext: Boolean = true,
    val adGuardEnabled: Boolean = true,
    val sandboxEnabled: Boolean = true,
    val themeAccent: String = "ruby",
    val tmdbApiKeyOverride: String = "",
    val websiteBaseUrl: String = ""
)

data class MediaDetailsState(
    val media: MediaItem,
    val cast: List<CastMember> = emptyList(),
    val videos: List<MediaVideo> = emptyList(),
    val seasons: List<SeasonInfo> = emptyList(),
    val episodes: List<EpisodeInfo> = emptyList(),
    val selectedSeason: Int = 1,
    val selectedEpisode: Int = 1,
    val related: List<MediaItem> = emptyList(),
    val comments: List<MediaComment> = emptyList(),
    val isLoading: Boolean = false
)

data class SearchFilter(
    val query: String = "",
    val typeFilter: MediaType? = null,
    val genreFilter: String? = null,
    val yearFilter: String? = null
)

object ArabicSearchNormalizer {
    private val diacritics = Regex("[\\u064B-\\u065F\\u0670\\u0640]")
    private val searchNoise = setOf(
        "فيلم", "فلم", "مسلسل", "مشاهده", "مشاهدة", "شاهد", "اونلاين", "مترجم", "مدبلج",
        "تحميل", "كامل", "حلقات", "موسم", "عايز", "ابحث", "هات", "شوف", "عن", "من", "في",
        "على", "علي", "موقع", "تطبيق", "نيجم", "نجم", "موفيز",
        "movie", "movies", "film", "series", "show", "watch", "online", "on", "the", "negm"
    )

    fun normalize(input: String): String {
        return input
            .lowercase(Locale.ROOT)
            .replace(diacritics, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .replace(Regex("[^a-z0-9\\u0600-\\u06FF\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun stripDefiniteArticle(token: String): String {
        return if (token.startsWith("ال") && token.length >= 4) token.substring(2) else token
    }

    /**
     * Strips conversational filler words like "فيلم ... على موقع NEGM" so natural search
     * queries immediately match the intended movie or series title.
     */
    fun extractCoreQuery(raw: String): String {
        val normalized = normalize(raw)
        val tokens = normalized.split(" ").filter { it.isNotBlank() && it !in searchNoise }
        return if (tokens.isNotEmpty()) tokens.joinToString(" ") else normalized
    }

    fun matches(item: MediaItem, rawQuery: String): Boolean {
        if (rawQuery.isBlank()) return true
        val core = extractCoreQuery(rawQuery)
        if (core.isBlank()) return true
        val haystack = normalize(
            listOf(
                item.title,
                item.originalTitle,
                item.overview,
                item.slug.replace('-', ' '),
                item.genres.joinToString(" "),
                item.country,
                item.year,
                item.director.orEmpty()
            ).joinToString(" ")
        )
        if (haystack.contains(core)) return true
        val hayTokens = haystack.split(" ").filter { it.isNotBlank() }
        val hayStemmed = hayTokens.joinToString(" ") { stripDefiniteArticle(it) }
        val queryTokens = core.split(" ").filter { it.length >= 2 }
        if (queryTokens.isEmpty()) return haystack.contains(core)
        return queryTokens.all { token ->
            val stemmed = stripDefiniteArticle(token)
            haystack.contains(token) || (stemmed.length >= 2 && (haystack.contains(stemmed) || hayStemmed.contains(stemmed)))
        }
    }
}
