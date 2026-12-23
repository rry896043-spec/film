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
    var selectedGenre by remember(title) { mutableStateOf<String?>(null) }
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

    val filteredAndSorted = remember(items, selectedGenre, selectedSort) {
        val byGenre = if (selectedGenre == null) items else items.filter { it.genres.contains(selectedGenre) }
        when (selectedSort) {
            BrowseSort.RATING -> byGenre.sortedByDescending { it.rating }
            BrowseSort.NEWEST -> byGenre.sortedByDescending { it.releaseDate }
            BrowseSort.TITLE -> byGenre.sortedBy { it.title }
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

        // Sort Controls Row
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
        }

        Spacer(modifier = Modifier.height(8.dp))

        AnimatedContent(
            targetState = Triple(selectedGenre, selectedSort, filteredAndSorted),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "browse_grid_transition",
            modifier = Modifier.weight(1f)
        ) { (_, _, displayItems) ->
            if (displayItems.isEmpty()) {
                EmptyCinemaState(
                    title = "لا توجد أعمال ضمن هذا التصنيف",
                    subtitle = "اختر تصنيفاً آخر أو تصفح الكل",
                    actionLabel = "عرض الكل",
                    onAction = { selectedGenre = null }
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
    onFilterChange: (SearchFilter) -> Unit,
    onMediaClick: (MediaItem) -> Unit,
    onOpenMenu: (() -> Unit)? = null
) {
    val years = listOf("2026", "2024", "2023", "2022", "2021", "2019", "2016", "2014", "2010", "2008")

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

        // Suggestions
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CuratedCatalog.searchSuggestions) { suggestion ->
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
