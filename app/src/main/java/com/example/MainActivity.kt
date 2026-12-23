package com.example

import android.Manifest
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DownloadStatus
import com.example.data.model.MediaType
import com.example.ui.MainTab
import com.example.ui.MainViewModel
import com.example.ui.components.ActorProfileDialog
import com.example.ui.components.CinematicIntroSplash
import com.example.ui.components.LocalActiveDownloadProgress
import com.example.ui.components.LocalActiveEpisodeProgress
import com.example.ui.components.LocalOfflineEpisodeKeys
import com.example.ui.components.LocalOfflineMediaIds
import com.example.ui.components.NotificationOnboardingDialog
import com.example.ui.components.OfflineBanner
import com.example.ui.components.OneTimePlatformRatingDialog
import com.example.ui.components.rememberIsOnline
import com.example.ui.screens.BrowseGridScreen
import com.example.ui.screens.DetailsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.AppThemeAccent
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.theme.NegmGold
import com.example.ui.theme.NegmMoviesTheme
import com.example.ui.theme.NegmRed
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private val isInPipModeState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleDeepLink(intent)

        setContent {
            val stateForTheme by viewModel.uiState.collectAsStateWithLifecycle()
            val accent = remember(stateForTheme.persisted.settings.themeAccent) {
                AppThemeAccent.fromId(stateForTheme.persisted.settings.themeAccent)
            }
            NegmMoviesTheme(accent = accent) {
                NegmMoviesApp(
                    viewModel = viewModel,
                    isInPipMode = isInPipModeState.value
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleDeepLink(intent)
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipModeState.value = isInPictureInPictureMode
    }
}

@Composable
fun NegmMoviesApp(
    viewModel: MainViewModel,
    isInPipMode: Boolean = false
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isOnline by rememberIsOnline()
    val snackbarHostState = remember { SnackbarHostState() }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.dismissNotificationOnboarding()
        if (granted) {
            viewModel.showToast("تم تفعيل الإشعارات بنجاح")
        }
    }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val navItems = listOf(
        Triple(MainTab.HOME, "الرئيسية", Icons.Rounded.Home to Icons.Outlined.Home),
        Triple(MainTab.MOVIES, "الأفلام", Icons.Rounded.Movie to Icons.Outlined.Movie),
        Triple(MainTab.SERIES, "المسلسلات", Icons.Rounded.Tv to Icons.Outlined.Tv),
        Triple(MainTab.SEARCH, "البحث", Icons.Rounded.Search to Icons.Outlined.Search),
        Triple(MainTab.PROFILE, "حسابي", Icons.Rounded.Person to Icons.Outlined.Person)
    )

    val offlineMediaIds = remember(state.persisted.offlineDownloads) {
        state.persisted.offlineDownloads
            .filter { it.status == DownloadStatus.COMPLETED }
            .map { it.media.id }
            .toSet()
    }
    val offlineEpisodeKeys = remember(state.persisted.offlineDownloads) {
        state.persisted.offlineDownloads
            .filter { it.status == DownloadStatus.COMPLETED && it.media.mediaType == MediaType.TV }
            .map { it.id }
            .toSet()
    }
    val activeDownloadProgress = remember(state.persisted.offlineDownloads) {
        state.persisted.offlineDownloads
            .filter { it.status == DownloadStatus.DOWNLOADING }
            .associate { it.media.id to it.progress }
    }
    val activeEpisodeProgress = remember(state.persisted.offlineDownloads) {
        state.persisted.offlineDownloads
            .filter { it.status == DownloadStatus.DOWNLOADING && it.media.mediaType == MediaType.TV }
            .associate { it.id to it.progress }
    }
    val catalogCount = remember(state.feed) {
        (state.feed.trendingAll + state.feed.popularMovies + state.feed.popularSeries + state.feed.arabicMovies + state.feed.arabicSeries)
            .distinctBy { "${it.mediaType.apiValue}_${it.id}" }
            .size
            .coerceAtLeast(14)
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    var profileInitialSubTab by remember { mutableIntStateOf(0) }
    val openDrawer: () -> Unit = {
        coroutineScope.launch { drawerState.open() }
    }
    val closeAndRun: (() -> Unit) -> Unit = { action ->
        coroutineScope.launch {
            drawerState.close()
            action()
        }
    }

    CompositionLocalProvider(
        LocalOfflineMediaIds provides offlineMediaIds,
        LocalOfflineEpisodeKeys provides offlineEpisodeKeys,
        LocalActiveDownloadProgress provides activeDownloadProgress,
        LocalActiveEpisodeProgress provides activeEpisodeProgress
    ) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack)
    ) {
        val canOpenDrawer = state.activePlayer == null && state.activeDetails == null && !state.showNotificationsScreen

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = canOpenDrawer,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = CinemaSurface,
                    drawerContentColor = Color.White,
                    modifier = Modifier
                        .width(292.dp)
                        .testTag("main_navigation_drawer")
                ) {
                    Spacer(modifier = Modifier.height(18.dp))
                    // Verified Brand Drawer Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.vn_logo_mark),
                            contentDescription = "NEGM MOVIES",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "نجم فيلم",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "موثق",
                                    tint = Color(0xFF1877F2),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "NEGM MOVIES VIP",
                                style = MaterialTheme.typography.labelSmall,
                                color = NegmGold
                            )
                        }
                    }

                    HorizontalDivider(
                        color = CinemaBorder,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    navItems.forEach { (tab, label, icons) ->
                        val selected = state.activeTab == tab
                        NavigationDrawerItem(
                            label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                            selected = selected,
                            onClick = {
                                closeAndRun {
                                    if (tab == MainTab.PROFILE) profileInitialSubTab = 0
                                    viewModel.selectTab(tab)
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) icons.first else icons.second,
                                    contentDescription = label
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = NegmRed.copy(alpha = 0.22f),
                                selectedIconColor = NegmRed,
                                selectedTextColor = Color.White,
                                unselectedIconColor = CinemaTextMuted,
                                unselectedTextColor = CinemaTextSecondary
                            ),
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("drawer_nav_${tab.name.lowercase()}")
                        )
                    }

                    HorizontalDivider(
                        color = CinemaBorder,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )

                    NavigationDrawerItem(
                        label = {
                            val count = state.persisted.offlineDownloads.size
                            Text(if (count > 0) "التنزيلات بدون نت ($count)" else "التنزيلات بدون نت")
                        },
                        selected = false,
                        onClick = {
                            closeAndRun {
                                profileInitialSubTab = 0
                                viewModel.selectTab(MainTab.PROFILE)
                            }
                        },
                        icon = { Icon(Icons.Rounded.Download, contentDescription = "التنزيلات") },
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedIconColor = NegmGold,
                            unselectedTextColor = CinemaTextSecondary
                        ),
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_nav_downloads")
                    )

                    NavigationDrawerItem(
                        label = {
                            val unread = state.persisted.notifications.count { !it.isRead }
                            Text(if (unread > 0) "الإشعارات ($unread)" else "الإشعارات")
                        },
                        selected = false,
                        onClick = {
                            closeAndRun { viewModel.openNotificationsScreen() }
                        },
                        icon = { Icon(Icons.Rounded.Notifications, contentDescription = "الإشعارات") },
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedIconColor = CinemaTextMuted,
                            unselectedTextColor = CinemaTextSecondary
                        ),
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_nav_notifications")
                    )

                    NavigationDrawerItem(
                        label = { Text("الإعدادات") },
                        selected = state.activeTab == MainTab.PROFILE && profileInitialSubTab == 2,
                        onClick = {
                            closeAndRun {
                                profileInitialSubTab = 2
                                viewModel.selectTab(MainTab.PROFILE)
                            }
                        },
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = "الإعدادات") },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = NegmRed.copy(alpha = 0.22f),
                            selectedIconColor = NegmRed,
                            selectedTextColor = Color.White,
                            unselectedIconColor = CinemaTextMuted,
                            unselectedTextColor = CinemaTextSecondary
                        ),
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_nav_settings")
                    )
                }
            }
        ) {
            Scaffold(
                containerColor = CinemaBlack,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (!isOnline) OfflineBanner()

                    Box(modifier = Modifier.weight(1f)) {
                        when (state.activeTab) {
                            MainTab.HOME -> HomeScreen(
                                feed = state.feed,
                                continueWatching = state.persisted.continueWatching,
                                watchlist = state.persisted.watchlist,
                                unreadNotifCount = state.persisted.notifications.count { !it.isRead },
                                onMediaClick = viewModel::openDetails,
                                onPlayClick = { viewModel.startPlayback(it) },
                                onContinueClick = { cw -> viewModel.startPlayback(cw.media, cw.season, cw.episode) },
                                onToggleWatchlist = viewModel::toggleWatchlist,
                                onOpenSearch = { viewModel.selectTab(MainTab.SEARCH) },
                                onOpenNotifications = viewModel::openNotificationsScreen,
                                onOpenMovies = { viewModel.selectTab(MainTab.MOVIES) },
                                onOpenSeries = { viewModel.selectTab(MainTab.SERIES) },
                                onOpenProfile = {
                                    profileInitialSubTab = 0
                                    viewModel.selectTab(MainTab.PROFILE)
                                },
                                onOpenMenu = openDrawer,
                                onActorClick = viewModel::openActor
                            )
                            MainTab.MOVIES -> BrowseGridScreen(
                                title = "جميع الأفلام",
                                items = (state.feed.arabicMovies + state.feed.popularMovies).distinctBy { it.id },
                                onMediaClick = viewModel::openDetails,
                                onOpenMenu = openDrawer
                            )
                            MainTab.SERIES -> BrowseGridScreen(
                                title = "جميع المسلسلات",
                                items = (state.feed.arabicSeries + state.feed.popularSeries).distinctBy { it.id },
                                onMediaClick = viewModel::openDetails,
                                onOpenMenu = openDrawer
                            )
                            MainTab.SEARCH -> SearchScreen(
                                filter = state.searchFilter,
                                results = state.searchResults,
                                isSearching = state.isSearching,
                                isUsingLiveApi = state.feed.usingLiveApi,
                                smartIntentLabel = state.smartIntentLabel,
                                onFilterChange = viewModel::updateSearchFilter,
                                onMediaClick = viewModel::openDetails,
                                onOpenSettings = {
                                    profileInitialSubTab = 2
                                    viewModel.selectTab(MainTab.PROFILE)
                                },
                                onOpenMenu = openDrawer
                            )
                            MainTab.PROFILE -> ProfileSettingsScreen(
                                persisted = state.persisted,
                                isFirebaseConnected = state.isFirebaseConnected,
                                isGoogleSignInReady = state.isGoogleSignInReady,
                                initialSubTab = profileInitialSubTab,
                                catalogCount = catalogCount,
                                onOpenMenu = openDrawer,
                                onOpenNotifications = viewModel::openNotificationsScreen,
                                onMediaClick = viewModel::openDetails,
                                onSaveProfile = viewModel::saveProfile,
                                onSaveSettings = viewModel::saveSettings,
                                onToggleFollowPublisher = viewModel::toggleFollowPublisher,
                                onClearHistory = viewModel::clearWatchHistory,
                                onClearWatchlist = viewModel::clearWatchlist,
                                onSubmitVip = viewModel::submitVipRequest,
                                onSignOut = viewModel::signOut,
                                onShowToast = viewModel::showToast,
                                onPlayOffline = viewModel::playOfflineDownload,
                                onDeleteOffline = viewModel::deleteOfflineDownload,
                                onExportBackupJson = viewModel::exportBackupJson,
                                onImportBackupJson = viewModel::importBackupJson
                            )
                        }
                    }
                }
            }
        }

        // Overlay Screens
        state.activeDetails?.let { details ->
            val isInList = state.persisted.watchlist.any {
                it.id == details.media.id && it.mediaType == details.media.mediaType
            }
            val existingDl = state.persisted.offlineDownloads.firstOrNull {
                it.media.id == details.media.id &&
                    it.media.mediaType == details.media.mediaType &&
                    (details.media.mediaType == MediaType.MOVIE ||
                        (it.season == details.selectedSeason && it.episode == details.selectedEpisode))
            }
            DetailsScreen(
                details = details,
                isInWatchlist = isInList,
                websiteBaseUrl = state.persisted.settings.websiteBaseUrl,
                activeActor = state.activeActor,
                onBack = viewModel::closeDetails,
                onWatch = { media, season, episode, server ->
                    viewModel.startPlayback(media, season, episode, server)
                },
                onToggleWatchlist = viewModel::toggleWatchlist,
                onSelectSeason = viewModel::selectSeason,
                onSelectEpisode = viewModel::selectEpisode,
                onActorClick = viewModel::openActor,
                onCloseActor = viewModel::closeActor,
                onRelatedClick = viewModel::openDetails,
                onAddComment = viewModel::addComment,
                onShowToast = viewModel::showToast,
                playbackOptions = state.playbackOptions,
                onUpdatePlaybackOptions = viewModel::updatePlaybackOptions,
                existingDownload = existingDl,
                onStartOfflineDownload = viewModel::startOfflineDownload,
                onPlayOfflineDownload = viewModel::playOfflineDownload,
                onDeleteOfflineDownload = viewModel::deleteOfflineDownload
            )
        }

        if (state.showNotificationsScreen) {
            NotificationsScreen(
                notifications = state.persisted.notifications,
                prefs = state.persisted.notificationPrefs,
                isFirebaseConnected = state.isFirebaseConnected,
                onBack = viewModel::closeNotificationsScreen,
                onSavePrefs = viewModel::saveNotificationPrefs,
                onDelete = viewModel::deleteNotification,
                onOpenMediaId = { mediaId ->
                    val found = (state.feed.trendingAll + state.feed.popularMovies + state.feed.popularSeries)
                        .firstOrNull { it.id == mediaId }
                    if (found != null) {
                        viewModel.closeNotificationsScreen()
                        viewModel.openDetails(found)
                    }
                }
            )
        }

        state.activePlayer?.let { session ->
            val existingDl = state.persisted.offlineDownloads.firstOrNull {
                it.media.id == session.media.id &&
                    it.media.mediaType == session.media.mediaType &&
                    (session.media.mediaType == MediaType.MOVIE ||
                        (it.season == session.season && it.episode == session.episode))
            }
            PlayerScreen(
                session = session,
                adGuardEnabled = state.persisted.settings.adGuardEnabled,
                sandboxEnabled = state.persisted.settings.sandboxEnabled,
                catalogCount = catalogCount,
                isFollowingPublisher = state.persisted.isFollowingPublisher,
                onToggleFollowPublisher = viewModel::toggleFollowPublisher,
                isInPipMode = isInPipMode,
                playbackOptions = state.playbackOptions,
                existingDownload = existingDl,
                onUpdatePlaybackOptions = viewModel::updatePlaybackOptions,
                onStartOfflineDownload = viewModel::startOfflineDownload,
                onPlayOfflineDownload = viewModel::playOfflineDownload,
                onDeleteOfflineDownload = viewModel::deleteOfflineDownload,
                onSwitchServer = viewModel::switchPlayerServer,
                onClose = viewModel::closePlayback
            )
        }

        // Global Actor Profile Dialog when opened from HomeScreen
        if (state.activeDetails == null && state.activeActor != null) {
            ActorProfileDialog(
                actor = state.activeActor!!,
                onDismiss = viewModel::closeActor,
                onCreditClick = { credit ->
                    viewModel.closeActor()
                    viewModel.openDetails(credit)
                }
            )
        }

        // First-launch Notification Permission Onboarding
        if (!state.isSplashVisible && state.showNotifOnboardingDialog) {
            NotificationOnboardingDialog(
                onEnable = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.dismissNotificationOnboarding()
                        viewModel.showToast("الإشعارات مفعلة")
                    }
                },
                onLater = viewModel::dismissNotificationOnboarding
            )
        }

        // One-time Post-Playback Rating Prompt
        if (state.showOneTimeRatingDialog) {
            OneTimePlatformRatingDialog(
                onSubmit = viewModel::submitPlatformRating,
                onSkip = viewModel::dismissPlatformRatingForever
            )
        }

        // Interactive Netflix-style Cinematic Intro Splash
        AnimatedVisibility(
            visible = state.isSplashVisible,
            enter = fadeIn(animationSpec = tween(250)),
            exit = fadeOut(animationSpec = tween(420)) + scaleOut(targetScale = 1.12f, animationSpec = tween(420))
        ) {
            CinematicIntroSplash(onDismiss = viewModel::dismissSplash)
        }
    }
    }
}
