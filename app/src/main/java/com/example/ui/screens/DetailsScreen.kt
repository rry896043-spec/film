package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.model.ActorProfile
import com.example.data.model.CastMember
import com.example.data.model.DownloadStatus
import com.example.data.model.MediaDetailsState
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.MediaVideo
import com.example.data.model.OfflineDownload
import com.example.data.model.PlaybackOptions
import com.example.data.model.StreamingServer
import com.example.ui.components.ActorProfileDialog
import com.example.ui.components.AnimatedDownloadProgressRing
import com.example.ui.components.CinemaSectionHeader
import com.example.ui.components.LocalActiveEpisodeProgress
import com.example.ui.components.LocalOfflineEpisodeKeys
import com.example.ui.components.MediaPosterVisual
import com.example.ui.components.MoviePosterCard
import com.example.ui.components.OfflineDownloadDialog
import com.example.ui.components.PlaybackOptionsDialog
import com.example.ui.components.TrailerViewerDialog
import com.example.ui.components.TrailersClipsStrip
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaElevated
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.theme.LocalNegmAccent
import com.example.ui.theme.NegmGold
import com.example.ui.theme.NegmRed
import com.example.ui.theme.SuccessGreen
import androidx.compose.ui.unit.sp
import com.example.ui.theme.OutfitFontFamily
import java.util.Locale

@Composable
fun DetailsScreen(
    details: MediaDetailsState,
    isInWatchlist: Boolean,
    websiteBaseUrl: String,
    playbackOptions: PlaybackOptions,
    onUpdatePlaybackOptions: (PlaybackOptions) -> Unit,
    activeActor: ActorProfile?,
    onBack: () -> Unit,
    onWatch: (MediaItem, Int, Int, StreamingServer) -> Unit,
    onToggleWatchlist: (MediaItem) -> Unit,
    onSelectSeason: (Int) -> Unit,
    onSelectEpisode: (Int) -> Unit,
    onActorClick: (CastMember) -> Unit,
    onCloseActor: () -> Unit,
    onRelatedClick: (MediaItem) -> Unit,
    onAddComment: (Int, String, String) -> Unit,
    onShowToast: (String) -> Unit,
    existingDownload: OfflineDownload? = null,
    onStartOfflineDownload: (MediaItem, Int, Int, String) -> Unit = { _, _, _, _ -> },
    onPlayOfflineDownload: (OfflineDownload) -> Unit = {},
    onDeleteOfflineDownload: (OfflineDownload) -> Unit = {}
) {
    var showPlaybackOptions by remember { mutableStateOf(false) }
    var showDownloadDialog by remember { mutableStateOf(false) }
    var activeVideo by remember { mutableStateOf<MediaVideo?>(null) }
    val accent = LocalNegmAccent.current

    BackHandler {
        when {
            activeVideo != null -> activeVideo = null
            showDownloadDialog -> showDownloadDialog = false
            showPlaybackOptions -> showPlaybackOptions = false
            activeActor != null -> onCloseActor()
            else -> onBack()
        }
    }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val item = details.media
    val shareUrl = item.buildShareUrl(websiteBaseUrl)
    var commentName by remember { mutableStateOf("") }
    var commentText by remember { mutableStateOf("") }
    var selectedServer by remember { mutableStateOf(StreamingServer.VIDSRC) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 48.dp)
        ) {
            // Backdrop header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    SubcomposeAsyncImage(
                        model = item.fullBackdropUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        error = {
                            Image(
                                painter = painterResource(id = R.drawable.cinema_hero_fallback),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Black.copy(alpha = 0.45f),
                                    0.6f to CinemaBlack.copy(alpha = 0.55f),
                                    1f to CinemaBlack
                                )
                            )
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(12.dp)
                            .align(Alignment.TopStart)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                            .testTag("details_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                }
            }

            // Poster + Title + Metadata
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .width(102.dp)
                            .height(152.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                    ) {
                        MediaPosterVisual(item = item, modifier = Modifier.fillMaxSize())
                        if (existingDownload?.status == DownloadStatus.DOWNLOADING) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.72f))
                                    .padding(4.dp)
                                    .testTag("details_downloading_poster_ring")
                            ) {
                                AnimatedDownloadProgressRing(
                                    progress = existingDownload.progress,
                                    size = 52.dp,
                                    strokeWidth = 4.dp
                                )
                            }
                        } else if (existingDownload?.status == DownloadStatus.COMPLETED) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xE61B5E20))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                                    .testTag("details_offline_poster_badge")
                            ) {
                                Icon(Icons.Rounded.OfflinePin, contentDescription = "متاح بدون إنترنت", tint = Color.White, modifier = Modifier.size(12.dp))
                                Text("بدون نت", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.originalTitle.isNotBlank() && item.originalTitle != item.title) {
                            Text(
                                text = item.originalTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = CinemaTextMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val metaParts = buildList {
                            add(item.year)
                            add(item.mediaType.labelAr)
                            if (item.rating > 0) add("★ ${String.format(Locale.US, "%.1f", item.rating)}")
                            item.durationMinutes?.let { add("$it دقيقة") }
                            if (item.country.isNotBlank()) add(item.country)
                        }
                        Text(
                            text = metaParts.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = NegmGold
                        )
                        if (item.genres.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.genres.joinToString(" / "),
                                style = MaterialTheme.typography.bodySmall,
                                color = CinemaTextSecondary
                            )
                        }
                        item.director?.let {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "المخرج: $it",
                                style = MaterialTheme.typography.bodySmall,
                                color = CinemaTextMuted
                            )
                        }
                    }
                }
            }

            // Trailers / Official Clips strip above servers
            if (details.videos.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    TrailersClipsStrip(
                        videos = details.videos,
                        onSelectVideo = { activeVideo = it }
                    )
                }
            }

            // Server selector + Action Buttons
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "سيرفرات نجم موفيز (${StreamingServer.entries.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "VIP • سريعة ومجانية",
                            style = MaterialTheme.typography.labelSmall,
                            color = NegmGold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(StreamingServer.entries) { server ->
                            val isSelected = selectedServer == server
                            Surface(
                                color = if (isSelected) accent.primary.copy(alpha = 0.20f) else CinemaCard,
                                shape = RoundedCornerShape(14.dp),
                                onClick = { selectedServer = server },
                                modifier = Modifier
                                    .width(152.dp)
                                    .border(
                                        width = if (isSelected) 1.6.dp else 1.dp,
                                        color = if (isSelected) accent.vermilion else CinemaBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .testTag("details_server_${server.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) SuccessGreen else CinemaTextMuted)
                                            )
                                            Text(
                                                text = server.labelAr,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (isSelected) accent.primary else CinemaElevated)
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = server.qualityTag,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 8.sp,
                                                    fontFamily = OutfitFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = if (isSelected) accent.onPrimary else NegmGold
                                            )
                                        }
                                    }
                                    Text(
                                        text = server.subtitleAr,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = if (isSelected) Color.White.copy(alpha = 0.9f) else CinemaTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onWatch(item, details.selectedSeason, details.selectedEpisode, selectedServer) },
                            colors = ButtonDefaults.buttonColors(containerColor = NegmRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("details_watch_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            val playLabel = if (item.mediaType == MediaType.TV) {
                                "شاهد الآن — م${details.selectedSeason} ح${details.selectedEpisode}"
                            } else {
                                "شاهد الفيلم الآن"
                            }
                            Text(playLabel, fontWeight = FontWeight.ExtraBold)
                        }
                        Surface(
                            color = CinemaCard,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .border(1.dp, NegmGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        ) {
                            IconButton(
                                onClick = { showPlaybackOptions = true },
                                modifier = Modifier
                                    .size(50.dp)
                                    .testTag("details_more_options_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "الجودة والسرعة والدبلجة",
                                    tint = NegmGold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "الجودة: ${playbackOptions.quality} • السرعة: ${playbackOptions.speed} • ${playbackOptions.audioDub}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NegmGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onToggleWatchlist(item) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(
                                if (isInWatchlist) Icons.Rounded.Check else Icons.Rounded.Add,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isInWatchlist) "في قائمتي" else "قائمتي", color = Color.White)
                        }
                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, "شاهد ${item.title} على NEGM MOVIES VIP:\n$shareUrl")
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة العمل"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("details_share_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("مشاركة", color = Color.White)
                        }
                    }

                    // Readable Slug Link box
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = CinemaCard,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CinemaBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                clipboard.setText(AnnotatedString(shareUrl))
                                onShowToast("تم نسخ رابط العمل المباشر")
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, tint = NegmGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = item.sharePath(),
                                style = MaterialTheme.typography.bodySmall,
                                color = CinemaTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text("نسخ", style = MaterialTheme.typography.labelSmall, color = NegmRed)
                        }
                    }

                    // Overview
                    if (item.overview.isNotBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("القصة", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.overview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinemaTextSecondary
                        )
                    }
                }
            }

            // Seasons & Episodes (for Series)
            if (item.mediaType == MediaType.TV && details.seasons.isNotEmpty()) {
                item {
                    CinemaSectionHeader(title = "المواسم والحلقات")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(details.seasons) { season ->
                            FilterChip(
                                selected = season.seasonNumber == details.selectedSeason,
                                onClick = { onSelectSeason(season.seasonNumber) },
                                label = { Text(season.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NegmRed,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val offlineEpKeys = LocalOfflineEpisodeKeys.current
                    val activeEpProgress = LocalActiveEpisodeProgress.current
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        details.episodes.forEach { ep ->
                            val isSelected = ep.episodeNumber == details.selectedEpisode
                            val epKey = "tv_${item.id}_s${details.selectedSeason}_e${ep.episodeNumber}"
                            val isEpOffline = epKey in offlineEpKeys
                            val epProgress = activeEpProgress[epKey]
                            Surface(
                                color = if (isSelected) NegmRed.copy(alpha = 0.22f) else CinemaCard,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (isSelected) NegmRed else if (isEpOffline) Color(0xFF4CAF50).copy(alpha = 0.55f) else CinemaBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        onSelectEpisode(ep.episodeNumber)
                                        onWatch(item, details.selectedSeason, ep.episodeNumber, selectedServer)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "الحلقة ${ep.episodeNumber}: ${ep.name}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            ep.runtimeMinutes?.let {
                                                Text("$it دقيقة", style = MaterialTheme.typography.bodySmall, color = CinemaTextMuted)
                                            }
                                            if (isEpOffline) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(Color(0xFF1B5E20))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                        .testTag("offline_badge_ep_$epKey")
                                                ) {
                                                    Icon(Icons.Rounded.OfflinePin, contentDescription = "متاحة بدون إنترنت", tint = Color.White, modifier = Modifier.size(12.dp))
                                                    Text("بدون نت", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                                }
                                            }
                                        }
                                    }
                                    if (epProgress != null) {
                                        AnimatedDownloadProgressRing(
                                            progress = epProgress,
                                            size = 36.dp,
                                            strokeWidth = 3.dp,
                                            modifier = Modifier.testTag("episode_downloading_ring_$epKey")
                                        )
                                    } else {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل", tint = NegmRed)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Cast Row
            if (details.cast.isNotEmpty()) {
                item {
                    CinemaSectionHeader(title = "أبطال العمل")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(details.cast, key = { it.id }) { actor ->
                            Column(
                                modifier = Modifier
                                    .width(80.dp)
                                    .clickable { onActorClick(actor) },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                SubcomposeAsyncImage(
                                    model = actor.fullProfileUrl,
                                    contentDescription = actor.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, CinemaBorder, CircleShape),
                                    error = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(CinemaElevated),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(actor.name.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = actor.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Related Content
            if (details.related.isNotEmpty()) {
                item {
                    CinemaSectionHeader(title = "أعمال مشابهة")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(details.related, key = { "rel_${it.id}" }) { rel ->
                            MoviePosterCard(item = rel, onClick = { onRelatedClick(rel) })
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Comments section
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("تعليقات المشاهدين", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = commentName,
                        onValueChange = { commentName = it },
                        placeholder = { Text("اسمك (اختياري)", color = CinemaTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("اكتب رأيك في العمل...", color = CinemaTextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onAddComment(item.id, commentName, commentText)
                            commentText = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NegmRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("إرسال التعليق")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (details.comments.isEmpty()) {
                        Text("كن أول من يشارك رأيه في هذا العمل!", style = MaterialTheme.typography.bodySmall, color = CinemaTextMuted)
                    } else {
                        details.comments.forEach { c ->
                            Surface(
                                color = CinemaCard,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(c.userName, style = MaterialTheme.typography.labelMedium, color = NegmGold)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(c.text, style = MaterialTheme.typography.bodySmall, color = CinemaTextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Playback options (Quality, Speed, Dubbing, Download)
        if (showPlaybackOptions) {
            PlaybackOptionsDialog(
                options = playbackOptions,
                onApply = onUpdatePlaybackOptions,
                onDismiss = { showPlaybackOptions = false },
                onDownloadClick = { showDownloadDialog = true },
                isAlreadyDownloaded = existingDownload?.status == DownloadStatus.COMPLETED
            )
        }

        if (showDownloadDialog) {
            OfflineDownloadDialog(
                media = item,
                detectedDirectUrl = item.directVideoUrl,
                existingDownload = existingDownload,
                onStartDownload = { url ->
                    onStartOfflineDownload(item, details.selectedSeason, details.selectedEpisode, url)
                },
                onPlayOffline = onPlayOfflineDownload,
                onDeleteDownload = onDeleteOfflineDownload,
                onDismiss = { showDownloadDialog = false }
            )
        }

        // Actor Profile Modal
        if (activeActor != null) {
            ActorProfileDialog(
                actor = activeActor,
                onDismiss = onCloseActor,
                onCreditClick = onRelatedClick
            )
        }

        // Inline Trailer / Clip Viewer Modal
        activeVideo?.let { video ->
            TrailerViewerDialog(
                video = video,
                onDismiss = { activeVideo = null }
            )
        }
    }
}
