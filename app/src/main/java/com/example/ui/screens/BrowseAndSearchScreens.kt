package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CuratedCatalog
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.SearchFilter
import com.example.ui.components.EmptyCinemaState
import com.example.ui.components.MoviePosterCard
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.theme.NegmGold
import com.example.ui.theme.NegmRed

private enum class BrowseSort(val label: String) {
    RATING("الأعلى تقييماً"),
    NEWEST("الأحدث"),
    TITLE("الأبجدي")
}

private fun genreIcon(genre: String?): ImageVector = when (genre) {
    null -> Icons.Rounded.Apps
    "أكشن" -> Icons.Rounded.LocalFireDepartment
    "دراما" -> Icons.Rounded.Movie
    "كوميدي" -> Icons.Rounded.Mood
    "رعب" -> Icons.Rounded.Warning
    else -> Icons.Rounded.Movie
}

private fun genreTestTag(genre: String?): String = when (genre) {
    null -> "genre_tab_all"
    "أكشن" -> "genre_tab_action"
    "دراما" -> "genre_tab_drama"
    "كوميدي" -> "genre_tab_comedy"
    "رعب" -> "genre_tab_horror"
    else -> "genre_tab_${genre.hashCode()}"
}

@Composable
fun BrowseGridScreen(
    title: String,
    items: List<MediaItem>,
    onMediaClick: (MediaItem) -> Unit,
    onOpenMenu: (() -> Unit)? = null
) {
    var searchQuery by remember(title) { mutableStateOf("") }
    var selectedGenre by remember(title) { mutableStateOf<String?>(null) }
    var selectedYear by remember(title) { mutableStateOf<String?>(null) }
    var minRating by remember(title) { mutableStateOf(0.0) }
    var selectedSort by remember(title) { mutableStateOf(BrowseSort.RATING) }

    val primaryGenres = remember { listOf("أكشن", "دراما", "كوميدي", "رعب") }
    val secondaryGenres = remember(items) {
        CuratedCatalog.allGenres.filter { it !in primaryGenres && items.any { m -> m.genres.contains(it) } }
    }
    val orderedGenres = remember(primaryGenres, secondaryGenres) { primaryGenres + secondaryGenres }

    val genreCounts = remember(items) {
        val map = mutableMapOf<String, Int>()
        items.forEach { item ->
            item.genres.forEach { g -> map[g] = (map[g] ?: 0) + 1 }
        }
        map
    }

    val yearCounts = remember(items) {
        val map = sortedMapOf<String, Int>(compareByDescending { it })
        items.forEach { item ->
            val y = item.year
            if (y.length == 4 && y.all { it.isDigit() }) {
                map[y] = (map[y] ?: 0) + 1
            }
        }
        map
    }
    val availableYears = remember(yearCounts) { yearCounts.keys.toList() }
    val hasActiveFilters = searchQuery.isNotBlank() || selectedGenre != null || selectedYear != null || minRating > 0.0

    val filteredAndSorted = remember(items, searchQuery, selectedGenre, selectedYear, minRating, selectedSort) {
        val q = searchQuery.trim().lowercase()
        val matched = items.filter { item ->
            val matchGenre = selectedGenre == null || item.genres.contains(selectedGenre)
            val matchYear = selectedYear == null || item.year == selectedYear
            val matchRating = item.rating >= minRating
            val matchQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.originalTitle.lowercase().contains(q) ||
                item.overview.lowercase().contains(q) ||
                item.year.contains(q) ||
                item.country.lowercase().contains(q) ||
                (item.director?.lowercase()?.contains(q) == true) ||
                item.genres.any { it.lowercase().contains(q) }
            matchGenre && matchYear && matchRating && matchQuery
        }
        when (selectedSort) {
            BrowseSort.RATING -> matched.sortedByDescending { it.rating }
            BrowseSort.NEWEST -> matched.sortedByDescending { it.releaseDate }
            BrowseSort.TITLE -> matched.sortedBy { it.title }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onOpenMenu != null) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("browse_menu_button")
                ) {
                    Icon(Icons.Rounded.Menu, contentDescription = "القائمة الجانبية", tint = Color.White)
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = if (onOpenMenu == null) 8.dp else 2.dp)
            )
            Surface(
                color = CinemaCard,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .padding(end = 8.dp)
                    .border(1.dp, CinemaBorder, RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = "${filteredAndSorted.size} عمل",
                    style = MaterialTheme.typography.labelMedium,
                    color = NegmGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Advanced Search Input inside Movies / Series section
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    "بحث متقدم: اسم العمل، النوع، الدولة أو السنة...",
                    color = CinemaTextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NegmRed) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.testTag("browse_search_clear")
                    ) {
                        Icon(Icons.Rounded.Clear, contentDescription = "مسح البحث", tint = Color.White)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinemaCard,
                unfocusedContainerColor = CinemaCard,
                focusedBorderColor = NegmRed,
                unfocusedBorderColor = CinemaBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("browse_search_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Interactive Genre Filter Tabs (All, Action, Drama, Comedy, Horror + active extras)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("genre_filter_tabs_row")
        ) {
            item {
                val active = selectedGenre == null
                FilterChip(
                    selected = active,
                    onClick = { selectedGenre = null },
                    leadingIcon = {
                        Icon(
                            imageVector = genreIcon(null),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("الكل (${items.size})", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CinemaCard,
                        labelColor = Color.White,
                        iconColor = CinemaTextSecondary,
                        selectedContainerColor = NegmRed,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    ),
                    modifier = Modifier.testTag(genreTestTag(null))
                )
            }
            items(orderedGenres) { genre ->
                val active = selectedGenre == genre
                val count = genreCounts[genre] ?: 0
                val isCore = genre in primaryGenres
                FilterChip(
                    selected = active,
                    onClick = { selectedGenre = if (active) null else genre },
                    leadingIcon = if (isCore) {
                        {
                            Icon(
                                imageVector = genreIcon(genre),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    label = { Text("$genre ($count)", fontWeight = if (isCore) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CinemaCard,
                        labelColor = Color.White,
                        iconColor = if (genre == "رعب") NegmRed else NegmGold,
                        selectedContainerColor = NegmRed,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    ),
                    modifier = Modifier.testTag(genreTestTag(genre))
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Release Year Filter Chips (Dynamic from available catalog years)
        if (availableYears.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.testTag("browse_year_filter_row")
            ) {
                item {
                    Text(
                        text = "السنة:",
                        style = MaterialTheme.typography.labelMedium,
                        color = CinemaTextMuted,
                        modifier = Modifier.padding(end = 2.dp)
                    )
                }
                item {
                    FilterChip(
                        selected = selectedYear == null,
                        onClick = { selectedYear = null },
                        label = { Text("كل السنوات", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CinemaCard,
                            labelColor = CinemaTextSecondary,
                            selectedContainerColor = NegmRed,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("browse_year_all")
                    )
                }
                items(availableYears) { year ->
                    val count = yearCounts[year] ?: 0
                    val active = selectedYear == year
                    FilterChip(
                        selected = active,
                        onClick = { selectedYear = if (active) null else year },
                        label = { Text("$year ($count)", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CinemaCard,
                            labelColor = Color.White,
                            selectedContainerColor = NegmRed,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("browse_year_$year")
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Sort, Minimum Rating & Reset Controls Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                    contentDescription = "ترتيب",
                    tint = CinemaTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
            items(BrowseSort.entries) { sort ->
                FilterChip(
                    selected = selectedSort == sort,
                    onClick = { selectedSort = sort },
                    label = { Text(sort.label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CinemaBlack,
                        labelColor = CinemaTextSecondary,
                        selectedContainerColor = NegmGold,
                        selectedLabelColor = Color.Black
                    ),
                    modifier = Modifier.testTag("browse_sort_${sort.name.lowercase()}")
                )
            }
            items(listOf(7.0 to "7+ ★", 8.0 to "8+ ★")) { (threshold, label) ->
                val active = minRating == threshold
                FilterChip(
                    selected = active,
                    onClick = { minRating = if (active) 0.0 else threshold },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CinemaCard,
                        labelColor = NegmGold,
                        selectedContainerColor = NegmGold,
                        selectedLabelColor = Color.Black
                    ),
                    modifier = Modifier.testTag("browse_rating_${threshold.toInt()}")
                )
            }
            if (hasActiveFilters) {
                item {
                    FilterChip(
                        selected = false,
                        onClick = {
                            searchQuery = ""
                            selectedGenre = null
                            selectedYear = null
                            minRating = 0.0
                        },
                        label = { Text("مسح الفلاتر", style = MaterialTheme.typography.labelMedium, color = NegmRed) },
                        modifier = Modifier.testTag("browse_reset_filters")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        AnimatedContent(
            targetState = Triple(selectedGenre, selectedYear, filteredAndSorted),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "browse_grid_transition",
            modifier = Modifier.weight(1f)
        ) { (_, _, displayItems) ->
            if (displayItems.isEmpty()) {
                EmptyCinemaState(
                    title = "لا توجد أعمال مطابقة لخيارات البحث",
                    subtitle = "جرّب تعديل كلمة البحث أو السنة أو التصنيف",
                    actionLabel = "مسح الفلاتر وعرض الكل",
                    onAction = {
                        searchQuery = ""
                        selectedGenre = null
                        selectedYear = null
                        minRating = 0.0
                    }
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 114.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp, top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(displayItems, key = { "${it.mediaType.apiValue}_${it.id}_${it.title}" }) { item ->
                        MoviePosterCard(
                            item = item,
                            onClick = { onMediaClick(item) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    filter: SearchFilter,
    results: List<MediaItem>,
    isSearching: Boolean,
    isUsingLiveApi: Boolean = false,
    smartIntentLabel: String? = null,
    onFilterChange: (SearchFilter) -> Unit,
    onMediaClick: (MediaItem) -> Unit,
    onOpenSettings: (() -> Unit)? = null,
    onOpenMenu: (() -> Unit)? = null
) {
    val years = remember {
        (listOf("2026") + CuratedCatalog.items.map { it.year }.filter { it.length == 4 })
            .distinct()
            .sortedDescending()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onOpenMenu != null) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("search_menu_button")
                ) {
                    Icon(Icons.Rounded.Menu, contentDescription = "القائمة الجانبية", tint = Color.White)
                }
            }
            Text(
                text = "البحث والاكتشاف الذكي",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = if (onOpenMenu == null) 8.dp else 2.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = filter.query,
            onValueChange = { onFilterChange(filter.copy(query = it)) },
            placeholder = {
                Text(
                    "ابحث بالعربية أو الإنجليزية... (مثال: فيلم كثيب أو Dune)",
                    color = CinemaTextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NegmRed) },
            trailingIcon = {
                if (filter.query.isNotEmpty()) {
                    IconButton(onClick = { onFilterChange(filter.copy(query = "")) }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "مسح", tint = Color.White)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinemaCard,
                unfocusedContainerColor = CinemaCard,
                focusedBorderColor = NegmRed,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("search_input_field")
        )

        if (isSearching) {
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                color = NegmRed,
                trackColor = CinemaCard
            )
        }

        if (!isUsingLiveApi) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = CinemaCard,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, NegmGold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = NegmGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = "البحث الحالي يغطي الكتالوج المدمج. أضف مفتاح TMDB المجاني لفتح ملايين الأعمال الحية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaTextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    if (onOpenSettings != null) {
                        TextButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("search_open_tmdb_settings_button")
                        ) {
                            Text("الإعدادات", color = NegmGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (!smartIntentLabel.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .testTag("smart_search_intent_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = NegmGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = "$smartIntentLabel (${results.size} نتيجة)",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }

        // Suggestions (including Egyptian smart discovery prompts)
        Spacer(modifier = Modifier.height(8.dp))
        val smartSuggestions = remember {
            listOf(
                "فيلم عربي مصري",
                "فيلم اكشن",
                "مسلسل رعب",
                "كوميدي مصري",
                "أفضل أفلام 2024",
                "مسلسل كوري"
            ) + CuratedCatalog.searchSuggestions
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(smartSuggestions.distinct()) { suggestion ->
                FilterChip(
                    selected = filter.query == suggestion,
                    onClick = { onFilterChange(filter.copy(query = suggestion)) },
                    label = { Text(suggestion) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NegmGold,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }

        // Type & Year filters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = filter.typeFilter == null,
                onClick = { onFilterChange(filter.copy(typeFilter = null)) },
                label = { Text("الكل") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NegmRed, selectedLabelColor = Color.White)
            )
            FilterChip(
                selected = filter.typeFilter == MediaType.MOVIE,
                onClick = { onFilterChange(filter.copy(typeFilter = if (filter.typeFilter == MediaType.MOVIE) null else MediaType.MOVIE)) },
                label = { Text("أفلام") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NegmRed, selectedLabelColor = Color.White)
            )
            FilterChip(
                selected = filter.typeFilter == MediaType.TV,
                onClick = { onFilterChange(filter.copy(typeFilter = if (filter.typeFilter == MediaType.TV) null else MediaType.TV)) },
                label = { Text("مسلسلات") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NegmRed, selectedLabelColor = Color.White)
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(years) { y ->
                FilterChip(
                    selected = filter.yearFilter == y,
                    onClick = { onFilterChange(filter.copy(yearFilter = if (filter.yearFilter == y) null else y)) },
                    label = { Text(y) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NegmRed, selectedLabelColor = Color.White)
                )
            }
            items(CuratedCatalog.allGenres) { genre ->
                FilterChip(
                    selected = filter.genreFilter == genre,
                    onClick = { onFilterChange(filter.copy(genreFilter = if (filter.genreFilter == genre) null else genre)) },
                    label = { Text(genre) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NegmRed, selectedLabelColor = Color.White)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        if (results.isEmpty()) {
            EmptyCinemaState(
                title = "لم نجد نتائج مطابقة",
                subtitle = "جرّب البحث باسم الفيلم بالعربية أو الإنجليزية أو امسح الفلاتر",
                actionLabel = "إعادة ضبط البحث",
                onAction = { onFilterChange(SearchFilter()) }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 114.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp, top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(results, key = { "${it.mediaType.apiValue}_${it.id}_${it.title}" }) { item ->
                    MoviePosterCard(
                        item = item,
                        onClick = { onMediaClick(item) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
