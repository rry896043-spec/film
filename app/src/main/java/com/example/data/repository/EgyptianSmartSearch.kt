package com.example.data.repository

import android.content.Context
import com.example.data.model.ArabicSearchNormalizer
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import org.json.JSONObject

data class SmartSearchIntent(
    val rawQuery: String,
    val isSmartFilter: Boolean = false,
    val mediaType: MediaType? = null,
    val movieGenreIds: List<Int> = emptyList(),
    val tvGenreIds: List<Int> = emptyList(),
    val genreLabelsAr: List<String> = emptyList(),
    val regionLabelAr: String? = null,
    val originCountry: String? = null,
    val originalLanguage: String? = null,
    val localRegionKeywords: List<String> = emptyList(),
    val sortBy: String = "popularity.desc",
    val sortLabelAr: String? = null,
    val year: String? = null,
    val cleanTitleQuery: String = ""
) {
    val summaryAr: String
        get() {
            if (!isSmartFilter) return ""
            val parts = buildList {
                when (mediaType) {
                    MediaType.MOVIE -> add("أفلام")
                    MediaType.TV -> add("مسلسلات")
                    null -> add("أفلام ومسلسلات")
                }
                if (!regionLabelAr.isNullOrBlank()) add(regionLabelAr)
                if (genreLabelsAr.isNotEmpty()) add(genreLabelsAr.joinToString(" • "))
                if (!year.isNullOrBlank()) add("سنة $year")
                if (!sortLabelAr.isNullOrBlank()) add(sortLabelAr)
            }
            return "بحث ذكي مصري: ${parts.joinToString(" • ")}"
        }
}

private data class RegionRule(
    val id: String,
    val labelAr: String,
    val originCountry: String?,
    val originalLanguage: String?,
    val localKeywords: List<String>,
    val keywords: List<String>
)

private data class GenreRule(
    val id: String,
    val labelAr: String,
    val movieGenreId: Int,
    val tvGenreId: Int,
    val keywords: List<String>
)

/**
 * Egyptian Arabic & English smart search parser backed by local JSON knowledge base
 * (`assets/egyptian_search_intents.json`) so queries like "ابحث لي عن فيلم عربي مصري"
 * or "فيلم اكشن جامد" resolve to structured genre/country/sort filters instead of
 * literal title matching.
 */
object EgyptianSmartSearch {

    private val defaultRegions = listOf(
        RegionRule("eg", "مصري", "EG", "ar", listOf("مصر", "مصري", "مصريه", "مصرية"), listOf("مصري", "مصريه", "مصر", "مصرين", "مصريين", "صعيدي", "egypt", "egyptian")),
        RegionRule("ar", "عربي", null, "ar", listOf("عربي", "مصر", "سوري", "خليجي", "لبناني", "مغربي"), listOf("عربي", "عربيه", "سوري", "خليجي", "سعودي", "لبناني", "مغربي", "arabic", "arab")),
        RegionRule("en", "أجنبي", null, "en", listOf("اجنبي", "امريكي", "بريطاني"), listOf("اجنبي", "امريكي", "هوليود", "انجليزي", "بريطاني", "hollywood", "american", "english")),
        RegionRule("ko", "كوري", "KR", "ko", listOf("كوري", "كوريا"), listOf("كوري", "كوريه", "كوريا", "كيدراما", "korean", "kdrama")),
        RegionRule("tr", "تركي", "TR", "tr", listOf("تركي", "تركيا"), listOf("تركي", "تركيه", "تركيا", "turkish")),
        RegionRule("hi", "هندي", "IN", "hi", listOf("هندي", "بوليود"), listOf("هندي", "هنديه", "بوليود", "indian", "hindi", "bollywood")),
        RegionRule("ja", "ياباني", "JP", "ja", listOf("ياباني", "انمي"), listOf("ياباني", "يابانيه", "اليابان", "japanese", "japan"))
    )

    private val defaultGenres = listOf(
        GenreRule("action", "أكشن", 28, 10759, listOf("اكشن", "اكشين", "ضرب", "قتال", "خناقات", "مطاردات", "حرب", "action", "fight")),
        GenreRule("horror", "رعب", 27, 9648, listOf("رعب", "مرعب", "مخيف", "جن", "عفاريت", "اشباح", "زومبي", "horror", "scary", "ghost")),
        GenreRule("comedy", "كوميدي", 35, 35, listOf("كوميدي", "كوميديا", "ضحك", "يضحك", "مضحك", "هزار", "فكاهي", "comedy", "funny")),
        GenreRule("drama", "دراما", 18, 18, listOf("دراما", "درامي", "مؤثر", "حزين", "اجتماعي", "عياط", "واقعي", "drama", "sad")),
        GenreRule("romance", "رومانسي", 10749, 10749, listOf("رومانسي", "رومانسيه", "حب", "غرام", "عاطفي", "romance", "romantic", "love")),
        GenreRule("scifi", "خيال علمي", 878, 10765, listOf("خيال علمي", "خيال", "فضاء", "مستقبل", "روبوت", "scifi", "sci fi", "space")),
        GenreRule("crime", "جريمة", 80, 80, listOf("جريمه", "مافيا", "عصابات", "سرقه", "تحقيق", "بوليسي", "مخابرات", "crime", "mafia", "heist")),
        GenreRule("thriller", "إثارة", 53, 9648, listOf("اثاره", "تشويق", "مثير", "نفسي", "توتر", "thriller", "suspense")),
        GenreRule("mystery", "غموض", 9648, 9648, listOf("غموض", "غامض", "الغاز", "لغز", "اسرار", "mystery")),
        GenreRule("history", "تاريخي", 36, 36, listOf("تاريخي", "تاريخ", "فراعنه", "ملحمه", "history", "historical")),
        GenreRule("animation", "أنمي", 16, 16, listOf("انمي", "كرتون", "انيميشن", "اطفال", "anime", "cartoon", "animation")),
        GenreRule("adventure", "مغامرة", 12, 10759, listOf("مغامره", "مغامرات", "رحله", "استكشاف", "adventure")),
        GenreRule("family", "عائلي", 10751, 10751, listOf("عائلي", "عائله", "اسره", "family", "kids"))
    )

    private var loadedFromAssets = false
    private var movieTypeWords: Set<String> = setOf("فيلم", "فلم", "افلام", "movie", "movies", "film", "films", "سينما")
    private var tvTypeWords: Set<String> = setOf("مسلسل", "مسلسلات", "سلسله", "حلقات", "موسم", "رمضان", "series", "show", "tv")
    private var regions: List<RegionRule> = defaultRegions
    private var genres: List<GenreRule> = defaultGenres
    private var topRatedWords: Set<String> = setOf("افضل", "احسن", "اقوي", "اسطوري", "حلو", "جامد", "تحفه", "ممتاز", "best", "top", "rated")
    private var newestWords: Set<String> = setOf("جديد", "جديده", "احدث", "اخير", "latest", "new", "recent")
    private var fillerWords: Set<String> = setOf(
        "ابحث", "ابحثلي", "دور", "دورلي", "هات", "هاتلي", "عايز", "عاوزه", "اريد",
        "شوف", "اقترح", "رشح", "رشحلي", "لي", "ليا", "عن", "من", "في", "علي", "يا",
        "لو", "سمحت", "ممكن", "نجم", "موفيز", "موقع", "تطبيق", "مشاهده", "شاهد",
        "اونلاين", "مترجم", "مدبلج", "كامل", "تحميل", "search", "find", "me", "for", "watch"
    )

    @Volatile
    private var genreIdToNameAr: Map<Int, String> = mapOf(
        28 to "أكشن", 12 to "مغامرة", 16 to "أنمي", 35 to "كوميدي",
        80 to "جريمة", 99 to "وثائقي", 18 to "دراما", 10751 to "عائلي",
        14 to "فانتازيا", 36 to "تاريخي", 27 to "رعب", 10402 to "موسيقي",
        9648 to "غموض", 10749 to "رومانسي", 878 to "خيال علمي",
        53 to "إثارة", 10752 to "حرب", 37 to "غربي",
        10759 to "أكشن ومغامرة", 10765 to "خيال علمي"
    )

    fun genreNameAr(id: Int): String? = genreIdToNameAr[id]

    fun init(context: Context) {
        if (loadedFromAssets) return
        runCatching {
            val raw = context.assets.open("egyptian_search_intents.json").bufferedReader().use { it.readText() }
            loadFromJsonString(raw)
            loadedFromAssets = true
        }
    }

    fun loadFromJsonString(raw: String) {
        val root = JSONObject(raw)
        root.optJSONObject("typeKeywords")?.let { obj ->
            movieTypeWords = obj.optJSONArray("movie")?.toNormalizedSet().orEmpty().ifEmpty { movieTypeWords }
            tvTypeWords = obj.optJSONArray("tv")?.toNormalizedSet().orEmpty().ifEmpty { tvTypeWords }
        }
        root.optJSONArray("regionMappings")?.let { arr ->
            val parsed = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        RegionRule(
                            id = o.optString("id"),
                            labelAr = o.optString("labelAr"),
                            originCountry = o.optString("originCountry").takeIf { it.isNotBlank() && it != "null" },
                            originalLanguage = o.optString("originalLanguage").takeIf { it.isNotBlank() && it != "null" },
                            localKeywords = o.optJSONArray("localKeywords")?.toNormalizedList().orEmpty(),
                            keywords = o.optJSONArray("keywords")?.toNormalizedList().orEmpty()
                        )
                    )
                }
            }
            if (parsed.isNotEmpty()) regions = parsed
        }
        root.optJSONArray("genreMappings")?.let { arr ->
            val parsed = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        GenreRule(
                            id = o.optString("id"),
                            labelAr = o.optString("labelAr"),
                            movieGenreId = o.optInt("movieGenreId"),
                            tvGenreId = o.optInt("tvGenreId"),
                            keywords = o.optJSONArray("keywords")?.toNormalizedList().orEmpty()
                        )
                    )
                }
            }
            if (parsed.isNotEmpty()) genres = parsed
        }
        root.optJSONObject("sortMappings")?.let { obj ->
            topRatedWords = obj.optJSONArray("topRated")?.toNormalizedSet().orEmpty().ifEmpty { topRatedWords }
            newestWords = obj.optJSONArray("newest")?.toNormalizedSet().orEmpty().ifEmpty { newestWords }
        }
        root.optJSONArray("fillerWords")?.let { arr ->
            val parsed = arr.toNormalizedSet()
            if (parsed.isNotEmpty()) fillerWords = parsed
        }
    }

    private fun stripDefinite(token: String): String =
        if (token.startsWith("ال") && token.length >= 4) token.substring(2) else token

    private fun tokenMatchesSet(token: String, candidates: Set<String>): Boolean {
        if (token in candidates) return true
        val stem = stripDefinite(token)
        return stem in candidates
    }

    fun parse(rawQuery: String): SmartSearchIntent {
        val norm = ArabicSearchNormalizer.normalize(rawQuery)
        if (norm.isBlank()) return SmartSearchIntent(rawQuery = rawQuery)

        val tokens = norm.split(" ").filter { it.isNotBlank() }
        val consumedTokens = mutableSetOf<String>()

        var detectedType: MediaType? = null
        for (t in tokens) {
            if (tokenMatchesSet(t, tvTypeWords)) {
                detectedType = MediaType.TV
                consumedTokens.add(t)
            } else if (tokenMatchesSet(t, movieTypeWords)) {
                detectedType = MediaType.MOVIE
                consumedTokens.add(t)
            }
        }

        // Prefer most specific region (e.g., EG overrides general AR when user writes "فيلم عربي مصري")
        val matchedRegions = regions.filter { rule ->
            rule.keywords.any { kw ->
                val kwNorm = ArabicSearchNormalizer.normalize(kw)
                val match = tokens.any { t ->
                    t == kwNorm || stripDefinite(t) == stripDefinite(kwNorm)
                } || (kwNorm.contains(" ") && norm.contains(kwNorm))
                if (match) {
                    kwNorm.split(" ").forEach { part ->
                        tokens.filter { it == part || stripDefinite(it) == stripDefinite(part) }.forEach(consumedTokens::add)
                    }
                }
                match
            }
        }
        val primaryRegion = matchedRegions.firstOrNull { it.originCountry != null } ?: matchedRegions.firstOrNull()

        val matchedGenres = genres.filter { rule ->
            rule.keywords.any { kw ->
                val kwNorm = ArabicSearchNormalizer.normalize(kw)
                val match = if (kwNorm.contains(" ")) {
                    norm.contains(kwNorm)
                } else {
                    tokens.any { t -> t == kwNorm || stripDefinite(t) == stripDefinite(kwNorm) }
                }
                if (match) {
                    kwNorm.split(" ").forEach { part ->
                        tokens.filter { it == part || stripDefinite(it) == stripDefinite(part) }.forEach(consumedTokens::add)
                    }
                }
                match
            }
        }

        var sortBy = "popularity.desc"
        var sortLabelAr: String? = null
        if (tokens.any { tokenMatchesSet(it, topRatedWords) }) {
            sortBy = "vote_average.desc"
            sortLabelAr = "الأعلى تقييماً"
            tokens.filter { tokenMatchesSet(it, topRatedWords) }.forEach(consumedTokens::add)
        } else if (tokens.any { tokenMatchesSet(it, newestWords) }) {
            sortBy = "primary_release_date.desc"
            sortLabelAr = "الأحدث"
            tokens.filter { tokenMatchesSet(it, newestWords) }.forEach(consumedTokens::add)
        }

        val yearMatch = Regex("\\b(19\\d{2}|20\\d{2})\\b").find(norm)?.value
        if (yearMatch != null) consumedTokens.add(yearMatch)

        val remainingTitleTokens = tokens.filter { t ->
            t !in consumedTokens && !tokenMatchesSet(t, fillerWords)
        }
        val cleanTitleQuery = remainingTitleTokens.joinToString(" ").trim()

        val hasDiscoverySignal = primaryRegion != null || matchedGenres.isNotEmpty() ||
            (detectedType != null && (sortLabelAr != null || yearMatch != null))

        // Treat as smart discover filter whenever the user expressed region/genre/sort intent
        // and didn't specify a separate movie title.
        val isSmartFilter = hasDiscoverySignal && cleanTitleQuery.isBlank()

        return SmartSearchIntent(
            rawQuery = rawQuery,
            isSmartFilter = isSmartFilter,
            mediaType = detectedType,
            movieGenreIds = matchedGenres.map { it.movieGenreId }.distinct(),
            tvGenreIds = matchedGenres.map { it.tvGenreId }.distinct(),
            genreLabelsAr = matchedGenres.map { it.labelAr }.distinct(),
            regionLabelAr = primaryRegion?.labelAr,
            originCountry = primaryRegion?.originCountry,
            originalLanguage = primaryRegion?.originalLanguage,
            localRegionKeywords = primaryRegion?.localKeywords.orEmpty(),
            sortBy = sortBy,
            sortLabelAr = sortLabelAr,
            year = yearMatch,
            cleanTitleQuery = cleanTitleQuery
        )
    }

    fun matchesLocal(item: MediaItem, intent: SmartSearchIntent): Boolean {
        if (intent.mediaType != null && item.mediaType != intent.mediaType) return false

        if (intent.year != null && item.year != intent.year) return false

        if (intent.genreLabelsAr.isNotEmpty()) {
            val itemGenresNorm = item.genres.map { ArabicSearchNormalizer.normalize(it) }
            val hasAnyGenre = intent.genreLabelsAr.any { label ->
                val target = ArabicSearchNormalizer.normalize(label)
                itemGenresNorm.any { it.contains(target) || target.contains(it) }
            }
            if (!hasAnyGenre) return false
        }

        if (intent.originCountry == "EG" || intent.originalLanguage == "ar") {
            val haystack = ArabicSearchNormalizer.normalize(
                listOf(item.country, item.categoryTags.joinToString(" "), item.title, item.overview).joinToString(" ")
            )
            val isEgOrAr = if (intent.originCountry == "EG") {
                "egyptian" in item.categoryTags || haystack.contains("مصر")
            } else {
                "arabic_movies" in item.categoryTags || "arabic_series" in item.categoryTags ||
                    "egyptian" in item.categoryTags || haystack.contains("عرب") || haystack.contains("مصر")
            }
            if (!isEgOrAr) return false
        } else if (intent.originalLanguage == "en") {
            val isArabic = "arabic_movies" in item.categoryTags || "arabic_series" in item.categoryTags || "egyptian" in item.categoryTags
            if (isArabic) return false
        } else if (intent.localRegionKeywords.isNotEmpty()) {
            val hay = ArabicSearchNormalizer.normalize(item.country + " " + item.categoryTags.joinToString(" ") + " " + item.overview)
            if (intent.localRegionKeywords.none { hay.contains(ArabicSearchNormalizer.normalize(it)) }) return false
        }

        return true
    }

    private fun org.json.JSONArray.toNormalizedList(): List<String> =
        List(length()) { i -> ArabicSearchNormalizer.normalize(optString(i)) }.filter { it.isNotBlank() }

    private fun org.json.JSONArray.toNormalizedSet(): Set<String> = toNormalizedList().toSet()
}
