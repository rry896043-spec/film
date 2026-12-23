package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.local.CuratedCatalog
import com.example.data.model.CastMember
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.MediaItem
import com.example.data.repository.HomeFeed
import com.example.ui.components.CinemaSectionHeader
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.MediaPosterVisual
import com.example.ui.components.MoviePosterCard
import com.example.ui.components.TopTenRankedCard
import com.example.ui.components.VnBrandLogo
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaElevated
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.theme.NegmGold
import com.example.ui.theme.NegmRed
import com.example.ui.theme.NegmVermilion
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun HomeScreen(
    feed: HomeFeed,
    continueWatching: List<ContinueWatchingItem>,
    watchlist: List<MediaItem>,
    unreadNotifCount: Int,
    onMediaClick: (MediaItem) -> Unit,
    onPlayClick: (MediaItem) -> Unit,
    onContinueClick: (ContinueWatchingItem) -> Unit,
    onToggleWatchlist: (MediaItem) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenMovies: () -> Unit,
    onOpenSeries: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenMenu: (() -> Unit)? = null,
    onActorClick: (CastMember) -> Unit = {}
) {
    val featuredList = feed.featured.ifEmpty { feed.popularMovies.take(5) }
    var heroIndex by remember(featuredList.size) { mutableIntStateOf(0) }

    LaunchedEffect(featuredList.size) {
        if (featuredList.size > 1) {
            while (true) {
                delay(4500)
                heroIndex = (heroIndex + 1) % featuredList.size
            }
        }
    }

    val currentHero = featuredList.getOrNull(heroIndex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Top cinematic header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onOpenMenu != null) {
                        IconButton(
                            onClick = onOpenMenu,
                            modifier = Modifier.testTag("header_menu_button")
                        ) {
                            Icon(Icons.Rounded.Menu, contentDescription = "القائمة الجانبية", tint = Color.White)
                        }
                    }
                    VnBrandLogo(sizeDp = 34, showText = true)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("header_search_button")
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "بحث", tint = Color.White)
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("header_notifications_button")
                    ) {
                        Box {
                            Icon(Icons.Rounded.Notifications, contentDescription = "الإشعارات", tint = Color.White)
                            if (unreadNotifCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(NegmRed)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.testTag("header_vip_button")
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = "VIP", tint = NegmGold)
                    }
                }
            }
        }

        // Featured Hero Banner
        if (currentHero != null) {
            item {
                val isInWatchlist = watchlist.any { it.id == currentHero.id && it.mediaType == currentHero.mediaType }
                HeroBanner(
                    item = currentHero,
                    totalSlides = featuredList.size,
                    activeIndex = heroIndex,
                    isInWatchlist = isInWatchlist,
                    onSelectSlide = { heroIndex = it },
                    onPlay = { onPlayClick(currentHero) },
                    onDetails = { onMediaClick(currentHero) },
                    onToggleList = { onToggleWatchlist(currentHero) }
                )
            }
        }

        // Stories / Quick Highlights Row
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(feed.trendingAll.take(10), key = { "story_${it.mediaType.apiValue}_${it.id}" }) { item ->
                    Column(
                        modifier = Modifier
                            .width(72.dp)
                            .clickable { onMediaClick(item) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NegmVermilion, NegmGold)))
                                .padding(2.5.dp)
                        ) {
                            MediaPosterVisual(
                                item = item,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .border(2.dp, CinemaBlack, CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = CinemaTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Continue Watching
        if (continueWatching.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                CinemaSectionHeader(title = "متابعة المشاهدة")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(continueWatching, key = { "cw_${it.media.id}_${it.season}_${it.episode}" }) { entry ->
                        ContinueWatchingCard(entry = entry, onClick = { onContinueClick(entry) })
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        // Top 10 Trending
        item {
            CinemaSectionHeader(title = "الأكثر مشاهدة اليوم (Top 10)")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(
                    feed.trendingAll.take(10),
                    key = { index, item -> "top10_${index}_${item.id}" }
                ) { index, item ->
                    TopTenRankedCard(rank = index + 1, item = item, onClick = { onMediaClick(item) })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Featured Artists & Actors Showcase
        item {
            CinemaSectionHeader(title = "أبرز النجوم والفنانين")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(CuratedCatalog.featuredActors, key = { "home_actor_${it.id}" }) { actor ->
                    Column(
                        modifier = Modifier
                            .width(86.dp)
                            .clickable { onActorClick(actor) }
                            .testTag("home_actor_${actor.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NegmVermilion, NegmGold)))
                                .padding(2.dp)
                        ) {
                            SubcomposeAsyncImage(
                                model = actor.fullProfileUrl,
                                contentDescription = actor.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .border(2.dp, CinemaBlack, CircleShape),
                                error = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(CinemaElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            actor.name.take(1),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = NegmGold,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = actor.name,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "★ ${String.format(Locale.US, "%.0f", actor.popularity)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = NegmGold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Latest Arabic Movies
        if (feed.arabicMovies.isNotEmpty()) {
            item {
                CinemaSectionHeader(
                    title = "أحدث الأفلام العربية",
                    actionText = "عرض الكل",
                    onActionClick = onOpenMovies
                )
                MediaHorizontalRow(items = feed.arabicMovies, onMediaClick = onMediaClick)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Egyptian Movies
        if (feed.egyptianMovies.isNotEmpty()) {
            item {
                CinemaSectionHeader(
                    title = "أفلام مصرية",
                    actionText = "عرض الكل",
                    onActionClick = onOpenMovies
                )
                MediaHorizontalRow(items = feed.egyptianMovies, onMediaClick = onMediaClick)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Latest Arabic Series
        if (feed.arabicSeries.isNotEmpty()) {
            item {
                CinemaSectionHeader(
                    title = "أحدث المسلسلات العربية",
                    actionText = "عرض الكل",
                    onActionClick = onOpenSeries
                )
                MediaHorizontalRow(items = feed.arabicSeries, onMediaClick = onMediaClick)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Popular Movies
        item {
            CinemaSectionHeader(
                title = "الأفلام الرائجة",
                actionText = "عرض الكل",
                onActionClick = onOpenMovies
            )
            MediaHorizontalRow(items = feed.popularMovies, onMediaClick = onMediaClick)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Popular Series
        item {
            CinemaSectionHeader(
                title = "المسلسلات الرائجة",
                actionText = "عرض الكل",
                onActionClick = onOpenSeries
            )
            MediaHorizontalRow(items = feed.popularSeries, onMediaClick = onMediaClick)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Recently Added
        item {
            CinemaSectionHeader(title = "مضاف حديثاً")
            MediaHorizontalRow(items = feed.recentlyAdded, onMediaClick = onMediaClick)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // My Watchlist
        if (watchlist.isNotEmpty()) {
            item {
                CinemaSectionHeader(title = "قائمتي المفضلة")
                MediaHorizontalRow(items = watchlist, onMediaClick = onMediaClick)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Recommended For You
        item {
            CinemaSectionHeader(title = "مقترح خصيصاً لك")
            MediaHorizontalRow(items = feed.recommended, onMediaClick = onMediaClick)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun HeroBanner(
    item: MediaItem,
    totalSlides: Int,
    activeIndex: Int,
    isInWatchlist: Boolean,
    onSelectSlide: (Int) -> Unit,
    onPlay: () -> Unit,
    onDetails: () -> Unit,
    onToggleList: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hero_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    val backdropScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "backdrop_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(420.dp)
            .clickable(onClick = onDetails)
    ) {
        // Animated ambient crimson/gold radial glow behind hero
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(glowAlpha)
                .background(
                    Brush.radialGradient(
                        colors = listOf(NegmVermilion.copy(alpha = 0.55f), NegmGold.copy(alpha = 0.14f), Color.Transparent),
                        radius = 900f
                    )
                )
        )
        Crossfade(
            targetState = item,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            label = "hero_crossfade"
        ) { hero ->
            SubcomposeAsyncImage(
                model = hero.fullBackdropUrl,
                contentDescription = hero.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(backdropScale),
                error = {
                    Image(
                        painter = painterResource(id = R.drawable.cinema_hero_fallback),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(backdropScale)
                    )
                },
                loading = {
                    Image(
                        painter = painterResource(id = R.drawable.cinema_hero_fallback),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(backdropScale)
                    )
                }
            )
        }

        // Extra pulsing crimson rim glow overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(glowAlpha * 0.45f)
                .background(
                    Brush.horizontalGradient(
                        listOf(NegmRed.copy(alpha = 0.35f), Color.Transparent, NegmGold.copy(alpha = 0.2f))
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.2f),
                        0.45f to Color.Black.copy(alpha = 0.45f),
                        0.82f to CinemaBlack.copy(alpha = 0.92f),
                        1f to CinemaBlack
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(NegmRed)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (item.rating >= 8.0) "حصري • ★ ${String.format(Locale.US, "%.1f", item.rating)}" else item.mediaType.labelAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (item.genres.isNotEmpty() || item.year != "—") {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = (listOf(item.year) + item.genres.take(2)).filter { it.isNotBlank() && it != "—" }.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = NegmGold
                )
            }
            if (item.overview.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.overview,
                    style = MaterialTheme.typography.bodySmall,
                    color = CinemaTextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ) {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_play_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("شاهد الآن", fontWeight = FontWeight.ExtraBold)
                }
                OutlinedButton(
                    onClick = onToggleList,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_watchlist_button")
                ) {
                    Icon(
                        if (isInWatchlist) Icons.Rounded.Check else Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isInWatchlist) "في قائمتي" else "قائمتي", color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            // Pagination bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (i in 0 until totalSlides.coerceAtMost(8)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (i == activeIndex) NegmRed else Color.White.copy(alpha = 0.28f))
                            .clickable { onSelectSlide(i) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaHorizontalRow(
    items: List<MediaItem>,
    onMediaClick: (MediaItem) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items, key = { "${it.mediaType.apiValue}_${it.id}_${it.title}" }) { item ->
            MoviePosterCard(item = item, onClick = { onMediaClick(item) })
        }
    }
}
