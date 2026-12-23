package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.model.ActorProfile
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.DownloadStatus
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.OfflineDownload
import com.example.data.model.PlaybackOptions
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaElevated
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextSecondary
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.MediaVideo
import com.example.ui.theme.LocalNegmAccent
import com.example.ui.theme.NegmGold
import com.example.ui.theme.NegmRed
import com.example.ui.theme.NegmVermilion
import com.example.ui.theme.OutfitFontFamily
import java.util.Locale

val LocalOfflineMediaIds = compositionLocalOf<Set<Int>> { emptySet() }
val LocalOfflineEpisodeKeys = compositionLocalOf<Set<String>> { emptySet() }
val LocalActiveDownloadProgress = compositionLocalOf<Map<Int, Int>> { emptyMap() }
val LocalActiveEpisodeProgress = compositionLocalOf<Map<String, Int>> { emptyMap() }

@Composable
fun AnimatedDownloadProgressRing(
    progress: Int,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 4.5.dp,
    showLabel: Boolean = true,
    isCompleted: Boolean = false
) {
    val targetFraction = (progress.coerceIn(0, 100)) / 100f
    val animatedFraction by animateFloatAsState(
        targetValue = if (isCompleted) 1f else targetFraction.coerceAtLeast(0.03f),
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "download_arc_progress"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "download_ring_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_glow_alpha"
    )

    val activeBrush = if (isCompleted) {
        Brush.sweepGradient(listOf(Color(0xFF2E7D32), Color(0xFF66BB6A), Color(0xFF2E7D32)))
    } else {
        Brush.sweepGradient(listOf(NegmRed, NegmVermilion, NegmGold, NegmRed))
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f + 2f
            val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            // Soft pulsing ambient glow behind active ring
            if (!isCompleted) {
                drawCircle(
                    color = NegmRed.copy(alpha = pulseAlpha * 0.24f),
                    radius = (this.size.minDimension / 2f)
                )
            }
            // Background track
            drawArc(
                color = Color.White.copy(alpha = 0.14f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            // Animated progress sweep
            drawArc(
                brush = activeBrush,
                startAngle = -90f,
                sweepAngle = animatedFraction * 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        if (showLabel) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "اكتمل التحميل",
                    tint = Color(0xFF66BB6A),
                    modifier = Modifier.size(size * 0.42f)
                )
            } else {
                Text(
                    text = "${progress.coerceIn(0, 100)}%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (size >= 48.dp) 11.sp else 8.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = OutfitFontFamily
                    ),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun VerifiedPublisherCard(
    catalogCount: Int,
    modifier: Modifier = Modifier,
    isFollowing: Boolean = false,
    onToggleFollow: (() -> Unit)? = null
) {
    var localFollowing by remember { mutableStateOf(false) }
    val following = if (onToggleFollow != null) isFollowing else localFollowing
    val verifiedBlue = Color(0xFF1877F2)
    val accent = LocalNegmAccent.current

    Surface(
        color = CinemaCard,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(verifiedBlue.copy(alpha = 0.65f), accent.primary.copy(alpha = 0.45f), NegmGold.copy(alpha = 0.35f))
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("verified_publisher_card")
    ) {
        Column {
            // Corporate VIP Gradient Cover Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                accent.dark.copy(alpha = 0.85f),
                                Color(0xFF101829),
                                verifiedBlue.copy(alpha = 0.55f)
                            )
                        )
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .border(1.dp, NegmGold.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "★ OFFICIAL GLOBAL STUDIO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = NegmGold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(60.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(
                                    Brush.sweepGradient(
                                        listOf(verifiedBlue, NegmGold, accent.primary, verifiedBlue)
                                    )
                                )
                                .padding(2.5.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.vn_logo_mark),
                                contentDescription = "شعار نجم فيلم",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(CinemaBlack)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(CinemaCard)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "حساب رسمي موثق",
                                tint = verifiedBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "نجم فيلم",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = Color.White,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "موثق",
                                tint = verifiedBlue,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Text(
                            text = "NEGM FILM • شركة النجم للأفلام العالمية",
                            style = MaterialTheme.typography.bodySmall,
                            color = CinemaTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = {
                            if (onToggleFollow != null) onToggleFollow()
                            else localFollowing = !localFollowing
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (following) CinemaElevated else verifiedBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .border(
                                width = if (following) 1.dp else 0.dp,
                                color = if (following) Color(0xFF4CAF50).copy(alpha = 0.7f) else Color.Transparent,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .testTag("publisher_follow_button")
                    ) {
                        Text(
                            text = if (following) "متابَع ✓" else "متابعة",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Corporate showcase stats row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CinemaBlack.copy(alpha = 0.65f))
                        .border(1.dp, CinemaBorder, RoundedCornerShape(14.dp))
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    PublisherStatItem(value = "$catalogCount+", label = "أعمال")
                    Box(modifier = Modifier.width(1.dp).height(28.dp).background(CinemaBorder))
                    PublisherStatItem(value = "1M+", label = "متابع")
                    Box(modifier = Modifier.width(1.dp).height(28.dp).background(CinemaBorder))
                    PublisherStatItem(value = "100M+", label = "إعجاب ومشاهدة")
                    Box(modifier = Modifier.width(1.dp).height(28.dp).background(CinemaBorder))
                    PublisherStatItem(value = "100%", label = "موثق")
                }

                Text(
                    text = "الموزع والناشر الرسمي لأحدث الأفلام والمسلسلات العربية والعالمية على منصة NEGM MOVIES VIP — تابعنا لتصلك أحدث الإصدارات أولاً بأول.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CinemaTextMuted
                )
            }
        }
    }
}

@Composable
private fun PublisherStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Black,
                fontFamily = OutfitFontFamily,
                fontSize = 13.sp
            ),
            color = NegmGold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = CinemaTextSecondary
        )
    }
}

@Composable
fun TrailersClipsStrip(
    videos: List<MediaVideo>,
    onSelectVideo: (MediaVideo) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "اللقطات والإعلان الرسمي"
) {
    if (videos.isEmpty()) return
    val accent = LocalNegmAccent.current
    Column(modifier = modifier.fillMaxWidth()) {
        CinemaSectionHeader(title = title)
        LazyRow(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(videos, key = { "vid_${it.key}" }) { video ->
                Surface(
                    color = CinemaCard,
                    shape = RoundedCornerShape(12.dp),
                    onClick = { onSelectVideo(video) },
                    modifier = Modifier
                        .width(196.dp)
                        .border(1.dp, accent.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .testTag("trailer_card_${video.key}")
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .background(CinemaBlack)
                        ) {
                            SubcomposeAsyncImage(
                                model = video.thumbnailUrl,
                                contentDescription = video.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.35f))
                            )
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .align(Alignment.Center)
                                    .clip(CircleShape)
                                    .background(accent.primary.copy(alpha = 0.92f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "تشغيل ${video.labelAr}",
                                    tint = accent.onPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.Black.copy(alpha = 0.78f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = video.labelAr,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = NegmGold
                                )
                            }
                        }
                        Text(
                            text = video.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TrailerViewerDialog(
    video: MediaVideo,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val accent = LocalNegmAccent.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = CinemaCard,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, accent.primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .testTag("trailer_viewer_dialog")
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = video.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.secondary
                        )
                        Text(
                            text = video.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                setBackgroundColor(android.graphics.Color.BLACK)
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                webChromeClient = WebChromeClient()
                                webViewClient = WebViewClient()
                                loadUrl(video.embedUrl)
                            }
                        },
                        onRelease = {
                            it.stopLoading()
                            it.destroy()
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(video.watchUrl)))
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("فتح في YouTube", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun VnBrandLogo(
    sizeDp: Int = 36,
    showText: Boolean = true
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Image(
            painter = painterResource(id = R.drawable.vn_logo_mark),
            contentDescription = "NEGM MOVIES VN Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, NegmVermilion.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
        )
        if (showText) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "NEGM ",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = "MOVIES",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    ),
                    color = NegmVermilion
                )
            }
        }
    }
}

@Composable
fun OfflineBanner() {
    Surface(
        color = NegmRed.copy(alpha = 0.92f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("offline_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.WifiOff,
                contentDescription = "Offline",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "لا يوجد اتصال بالإنترنت — يتم عرض الكتالوج المحفوظ",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
        }
    }
}

@Composable
fun CinemaSectionHeader(
    title: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.verticalGradient(listOf(NegmVermilion, NegmRed)))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionText != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelMedium,
                    color = NegmGold
                )
            }
        }
    }
}

@Composable
fun MediaPosterVisual(
    item: MediaItem,
    modifier: Modifier = Modifier
) {
    val fallbackBrush = remember(item.id) {
        val palettes = listOf(
            listOf(Color(0xFF2B0B10), Color(0xFF0A0A0D)),
            listOf(Color(0xFF1F160A), Color(0xFF0B0B0E)),
            listOf(Color(0xFF0E1B2A), Color(0xFF08080B)),
            listOf(Color(0xFF240F20), Color(0xFF08080A))
        )
        Brush.verticalGradient(palettes[kotlin.math.abs(item.id) % palettes.size])
    }

    SubcomposeAsyncImage(
        model = item.fullPosterUrl,
        contentDescription = item.title,
        contentScale = ContentScale.Crop,
        modifier = modifier,
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CinemaElevated)
            )
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(fallbackBrush)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.vn_logo_mark),
                        contentDescription = null,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.year,
                        style = MaterialTheme.typography.labelSmall,
                        color = NegmGold
                    )
                }
            }
        }
    )
}

@Composable
fun MoviePosterCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isOfflineAvailable: Boolean = item.id in LocalOfflineMediaIds.current
) {
    Column(
        modifier = modifier
            .width(128.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(CinemaCard)
            .border(1.dp, CinemaBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("media_card_${item.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
        ) {
            MediaPosterVisual(
                item = item,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                        )
                    )
            )
            // Type pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (item.mediaType == MediaType.TV) NegmGold else NegmRed)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = item.mediaType.labelAr,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (item.mediaType == MediaType.TV) Color.Black else Color.White
                )
            }
            // Rating badge
            if (item.rating > 0.0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.78f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "★ ${String.format(Locale.US, "%.1f", item.rating)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = NegmGold
                    )
                }
            }
            // Offline availability indicator badge OR live downloading circular progress ring
            val activeProgress = LocalActiveDownloadProgress.current[item.id]
            if (activeProgress != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.78f))
                        .padding(2.dp)
                        .testTag("downloading_ring_media_${item.id}")
                ) {
                    AnimatedDownloadProgressRing(
                        progress = activeProgress,
                        size = 34.dp,
                        strokeWidth = 3.dp
                    )
                }
            } else if (isOfflineAvailable) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xE61B5E20))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                        .testTag("offline_badge_media_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OfflinePin,
                        contentDescription = "متاح بدون إنترنت",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "بدون نت",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
            // Quick Watch pill badge on poster
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "مشاهدة ${item.title}",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 7.dp)
        )
    }
}

@Composable
fun TopTenRankedCard(
    rank: Int,
    item: MediaItem,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(152.dp)
            .height(186.dp)
            .clickable(onClick = onClick)
            .testTag("top10_card_$rank")
    ) {
        Text(
            text = rank.toString(),
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 86.sp,
                lineHeight = 86.sp,
                fontWeight = FontWeight.Black,
                fontFamily = OutfitFontFamily
            ),
            color = NegmVermilion.copy(alpha = 0.9f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 0.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .width(114.dp)
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, CinemaBorder, RoundedCornerShape(10.dp))
        ) {
            MediaPosterVisual(item = item, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                        )
                    )
                    .padding(6.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ContinueWatchingCard(
    entry: ContinueWatchingItem,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(196.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(CinemaCard)
            .border(1.dp, CinemaBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            SubcomposeAsyncImage(
                model = entry.media.fullBackdropUrl,
                contentDescription = entry.media.title,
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
                    .background(Color.Black.copy(alpha = 0.35f))
            )
            LinearProgressIndicator(
                progress = { entry.progress.coerceIn(0.05f, 0.98f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.BottomCenter),
                color = NegmRed,
                trackColor = Color.White.copy(alpha = 0.25f)
            )
        }
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = entry.media.title,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = if (entry.media.mediaType == MediaType.TV) {
                "متابعة • موسم ${entry.season} حلقة ${entry.episode}"
            } else {
                "متابعة المشاهدة • ${entry.media.year}"
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = CinemaTextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NotificationOnboardingDialog(
    onEnable: () -> Unit,
    onLater: () -> Unit
) {
    Dialog(onDismissRequest = onLater) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CinemaCard,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NegmRed.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                .testTag("notification_onboarding_dialog")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(NegmRed.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = NegmVermilion,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "لا تفوّت أحدث الأعمال",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "فعّل الإشعارات لتصلك أحدث الأفلام العربية والمصرية، الحلقات الجديدة، والترشيحات الذكية مع التحكم الكامل في ساعات الهدوء.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinemaTextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onEnable,
                    colors = ButtonDefaults.buttonColors(containerColor = NegmRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("enable_notifications_button")
                ) {
                    Text("تفعيل الإشعارات الآن", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onLater,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("ليس الآن", color = CinemaTextMuted)
                }
            }
        }
    }
}

@Composable
fun OneTimePlatformRatingDialog(
    onSubmit: (stars: Int, feedback: String) -> Unit,
    onSkip: () -> Unit
) {
    var selectedStars by remember { mutableIntStateOf(5) }
    var feedback by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onSkip) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CinemaCard,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NegmGold.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .testTag("one_time_rating_dialog")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.vn_logo_mark),
                    contentDescription = "NEGM MOVIES",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "قيّم تجربتك مع NEGM MOVIES",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "تظهر هذه الرسالة مرة واحدة فقط بعد المشاهدة لمساعدتنا على تقديم الأفضل.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CinemaTextMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.Center) {
                    for (star in 1..5) {
                        IconButton(
                            onClick = { selectedStars = star },
                            modifier = Modifier.testTag("rating_star_$star")
                        ) {
                            Icon(
                                imageVector = if (star <= selectedStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "$star stars",
                                tint = if (star <= selectedStars) NegmGold else CinemaTextMuted,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    placeholder = { Text("اكتب رأيك أو اقتراحك (اختياري)...", color = CinemaTextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSkip,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("تخطي", color = CinemaTextSecondary)
                    }
                    Button(
                        onClick = { onSubmit(selectedStars, feedback) },
                        colors = ButtonDefaults.buttonColors(containerColor = NegmRed),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("submit_rating_button")
                    ) {
                        Text("إرسال التقييم")
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyCinemaState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(CinemaCard)
                .border(1.dp, CinemaBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.vn_logo_mark),
                contentDescription = null,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = CinemaTextMuted, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = NegmRed),
                modifier = Modifier.height(48.dp)
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun PlaybackOptionsDialog(
    options: PlaybackOptions,
    onApply: (PlaybackOptions) -> Unit,
    onDismiss: () -> Unit,
    onDownloadClick: (() -> Unit)? = null,
    isAlreadyDownloaded: Boolean = false
) {
    var quality by remember(options.quality) { mutableStateOf(options.quality) }
    var speed by remember(options.speed) { mutableStateOf(options.speed) }
    var audioDub by remember(options.audioDub) { mutableStateOf(options.audioDub) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = CinemaCard,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NegmRed.copy(alpha = 0.38f), RoundedCornerShape(20.dp))
                .testTag("playback_options_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "إعدادات العرض (⋮)",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }

                Text("الجودة", style = MaterialTheme.typography.labelLarge, color = NegmGold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PlaybackOptions.qualities) { q ->
                        FilterChip(
                            selected = quality == q,
                            onClick = { quality = q },
                            label = { Text(q) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NegmRed,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Text("السرعة", style = MaterialTheme.typography.labelLarge, color = NegmGold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PlaybackOptions.speeds) { s ->
                        FilterChip(
                            selected = speed == s,
                            onClick = { speed = s },
                            label = { Text(s) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NegmRed,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Text("الدبلجة / الترجمة", style = MaterialTheme.typography.labelLarge, color = NegmGold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PlaybackOptions.audioTracks) { a ->
                        FilterChip(
                            selected = audioDub == a,
                            onClick = { audioDub = a },
                            label = { Text(a) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NegmRed,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                if (onDownloadClick != null) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onDownloadClick()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .border(
                                1.dp,
                                if (isAlreadyDownloaded) Color(0xFF4CAF50) else NegmGold.copy(alpha = 0.65f),
                                RoundedCornerShape(12.dp)
                            )
                            .testTag("menu_download_offline_button")
                    ) {
                        Icon(
                            imageVector = if (isAlreadyDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                            contentDescription = null,
                            tint = if (isAlreadyDownloaded) Color(0xFF4CAF50) else NegmGold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAlreadyDownloaded) "محفوظ بدون إنترنت — عرض / تشغيل" else "تحميل للمشاهدة بدون نت",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        onApply(PlaybackOptions(quality = quality, speed = speed, audioDub = audioDub))
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NegmRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("apply_playback_options_button")
                ) {
                    Text("تطبيق الإعدادات", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun OfflineDownloadDialog(
    media: MediaItem,
    detectedDirectUrl: String?,
    existingDownload: OfflineDownload?,
    onStartDownload: (String) -> Unit,
    onPlayOffline: (OfflineDownload) -> Unit,
    onDeleteDownload: (OfflineDownload) -> Unit,
    onDismiss: () -> Unit
) {
    val initialUrl = remember(detectedDirectUrl, media.directVideoUrl, existingDownload?.sourceUrl) {
        detectedDirectUrl?.takeIf { it.isNotBlank() }
            ?: media.directVideoUrl?.takeIf { it.isNotBlank() }
            ?: existingDownload?.sourceUrl.orEmpty()
    }
    var urlInput by remember(initialUrl) { mutableStateOf(initialUrl) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = CinemaCard,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NegmGold.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .testTag("offline_download_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "التحميل بدون إنترنت",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(84.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, CinemaBorder, RoundedCornerShape(8.dp))
                    ) {
                        MediaPosterVisual(item = media, modifier = Modifier.fillMaxSize())
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(media.title, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = if (existingDownload != null) {
                                "${existingDownload.status.labelAr} (${existingDownload.progress}%)"
                            } else {
                                "حفظ داخل ذاكرة التطبيق للمشاهدة بدون نت"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = NegmGold
                        )
                    }
                }

                if (existingDownload != null && existingDownload.status == DownloadStatus.DOWNLOADING) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CinemaBlack.copy(alpha = 0.6f))
                            .border(1.dp, NegmRed.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AnimatedDownloadProgressRing(
                            progress = existingDownload.progress,
                            size = 64.dp,
                            strokeWidth = 5.dp,
                            modifier = Modifier.testTag("dialog_download_ring")
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "جاري التحميل إلى ذاكرة التطبيق...",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            Text(
                                text = "سيتم حفظ الفيلم محلياً للمشاهدة بدون إنترنت",
                                style = MaterialTheme.typography.bodySmall,
                                color = CinemaTextMuted
                            )
                        }
                    }
                }

                if (existingDownload != null && existingDownload.status == DownloadStatus.COMPLETED) {
                    Button(
                        onClick = {
                            onDismiss()
                            onPlayOffline(existingDownload)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("play_offline_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تشغيل الآن بدون إنترنت", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            onDeleteDownload(existingDownload)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = NegmRed)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("حذف الملف المحفوظ", color = NegmRed)
                    }
                } else {
                    Text(
                        text = if (!detectedDirectUrl.isNullOrBlank()) {
                            "تم التقاط رابط فيديو مباشر من المشغل! اضغط بدء التحميل لحفظه في التطبيق."
                        } else {
                            "السيرفرات الخارجية المضمنة (vidsrc / multiembed) تخفي رابط ملف الفيديو ولا تسمح بالتحميل التلقائي مباشرة. إذا كان لديك رابط فيديو مباشر (MP4 / MKV / WebM) الصقه هنا لتحميله عبر مدير التنزيلات وتشغيله بدون إنترنت داخل التطبيق."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaTextSecondary
                    )

                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = {
                            urlInput = it
                            validationError = null
                        },
                        label = { Text("رابط فيديو مباشر (https://...mp4)") },
                        singleLine = true,
                        isError = validationError != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offline_url_input")
                    )
                    validationError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = NegmRed)
                    }

                    Button(
                        onClick = {
                            val trimmed = urlInput.trim()
                            if (!trimmed.startsWith("http://", true) && !trimmed.startsWith("https://", true)) {
                                validationError = "يرجى إدخال رابط يبدأ بـ https:// أو http://"
                            } else {
                                onStartDownload(trimmed)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NegmRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_offline_download_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("بدء التحميل المباشر", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ActorProfileDialog(
    actor: ActorProfile,
    onDismiss: () -> Unit,
    onCreditClick: (MediaItem) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = CinemaCard,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NegmGold.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                .testTag("actor_profile_dialog")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SubcomposeAsyncImage(
                            model = actor.fullProfileUrl,
                            contentDescription = actor.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.5.dp, NegmRed, RoundedCornerShape(12.dp)),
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
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(actor.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text("أفلام ومسلسلات الفنان", style = MaterialTheme.typography.bodySmall, color = NegmGold)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = actor.biography,
                    style = MaterialTheme.typography.bodySmall,
                    color = CinemaTextSecondary,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
                if (actor.credits.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("أبرز الأعمال (${actor.credits.size})", style = MaterialTheme.typography.labelLarge, color = NegmGold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(actor.credits, key = { "act_cr_${it.mediaType.apiValue}_${it.id}" }) { credit ->
                            MoviePosterCard(
                                item = credit,
                                onClick = {
                                    onDismiss()
                                    onCreditClick(credit)
                                },
                                modifier = Modifier.width(114.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
