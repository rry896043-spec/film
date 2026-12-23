package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.SafeFirebaseManager
import com.example.data.local.CuratedCatalog
import com.example.data.local.OfflineDownloadManager
import com.example.data.local.PersistedState
import com.example.data.local.PreferencesStore
import com.example.data.model.ActorProfile
import com.example.data.model.AppSettings
import com.example.data.model.CastMember
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.DownloadStatus
import com.example.data.model.MediaComment
import com.example.data.model.MediaDetailsState
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationPrefs
import com.example.data.model.OfflineDownload
import com.example.data.model.PlaybackOptions
import com.example.data.model.SearchFilter
import com.example.data.model.StreamingServer
import com.example.data.model.MediaVideo
import com.example.data.model.UserProfile
import com.example.data.model.VipRequest
import com.example.data.repository.EgyptianSmartSearch
import com.example.data.repository.HomeFeed
import com.example.data.repository.MediaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class MainTab {
    HOME, MOVIES, SERIES, SEARCH, PROFILE
}

data class PlayerSession(
    val media: MediaItem,
    val season: Int = 1,
    val episode: Int = 1,
    val server: StreamingServer = StreamingServer.VIDSRC,
    val localFilePath: String? = null,
    val videos: List<MediaVideo> = emptyList(),
    val openedAtMillis: Long = System.currentTimeMillis()
)

data class MainUiState(
    val isSplashVisible: Boolean = true,
    val activeTab: MainTab = MainTab.HOME,
    val showNotificationsScreen: Boolean = false,
    val showNotifOnboardingDialog: Boolean = false,
    val showOneTimeRatingDialog: Boolean = false,
    val isFeedLoading: Boolean = true,
    val feed: HomeFeed = HomeFeed(
        featured = CuratedCatalog.items.take(5),
        trendingAll = CuratedCatalog.items.take(10),
        arabicMovies = CuratedCatalog.items.filter { "arabic_movies" in it.categoryTags },
        egyptianMovies = CuratedCatalog.items.filter { "egyptian_movies" in it.categoryTags },
        arabicSeries = CuratedCatalog.items.filter { "arabic_series" in it.categoryTags },
        popularMovies = CuratedCatalog.items.filter { it.mediaType == MediaType.MOVIE },
        popularSeries = CuratedCatalog.items.filter { it.mediaType == MediaType.TV },
        recentlyAdded = CuratedCatalog.items.take(10),
        recommended = CuratedCatalog.items.take(10),
        usingLiveApi = false
    ),
    val persisted: PersistedState = PersistedState(),
    val searchFilter: SearchFilter = SearchFilter(),
    val searchResults: List<MediaItem> = CuratedCatalog.items,
    val smartIntentLabel: String? = null,
    val isSearching: Boolean = false,
    val activeDetails: MediaDetailsState? = null,
    val activeActor: ActorProfile? = null,
    val isActorLoading: Boolean = false,
    val activePlayer: PlayerSession? = null,
    val playbackOptions: PlaybackOptions = PlaybackOptions(),
    val toastMessage: String? = null,
    val isFirebaseConnected: Boolean = false,
    val isGoogleSignInReady: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val store = PreferencesStore(application)
    private val downloadManager = OfflineDownloadManager(application)
    private val repository = MediaRepository()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var downloadSyncJob: Job? = null
    private var lastLoadedKey: String? = null

    init {
        EgyptianSmartSearch.init(application)
        val firebaseAvailable = SafeFirebaseManager.isFirebaseAvailable(application)
        val webClientIdAvailable = SafeFirebaseManager.getWebClientId(application) != null
        _uiState.update {
            it.copy(
                isFirebaseConnected = firebaseAvailable,
                isGoogleSignInReady = firebaseAvailable && webClientIdAvailable
            )
        }

        viewModelScope.launch {
            val initial = store.stateFlow.first()
            _uiState.update {
                it.copy(
                    persisted = initial,
                    showNotifOnboardingDialog = !initial.hasShownNotifPrompt
                )
            }
            refreshHomeFeed(initial.customCatalog, initial.settings.tmdbApiKeyOverride, initial.settings.language)
            delay(2350)
            _uiState.update { it.copy(isSplashVisible = false) }
        }

        viewModelScope.launch {
            store.stateFlow.collectLatest { persisted ->
                _uiState.update { state ->
                    val updatedDetails = state.activeDetails?.let { details ->
                        details.copy(
                            comments = persisted.comments.filter { it.mediaId == details.media.id }
                        )
                    }
                    state.copy(persisted = persisted, activeDetails = updatedDetails)
                }
                if (persisted.offlineDownloads.any { it.status == DownloadStatus.DOWNLOADING }) {
                    startDownloadStatusMonitor()
                }
            }
        }
    }

    fun dismissSplash() {
        _uiState.update { it.copy(isSplashVisible = false) }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                showNotificationsScreen = false,
                activeDetails = null,
                activeActor = null
            )
        }
        if (tab == MainTab.SEARCH) {
            runSearch(_uiState.value.searchFilter)
        }
    }

    fun openNotificationsScreen() {
        _uiState.update { it.copy(showNotificationsScreen = true, activeDetails = null) }
        viewModelScope.launch { store.markAllNotificationsRead() }
    }

    fun closeNotificationsScreen() {
        _uiState.update { it.copy(showNotificationsScreen = false) }
    }

    fun refreshHomeFeed(
        customItems: List<MediaItem> = _uiState.value.persisted.customCatalog,
        apiKeyOverride: String = _uiState.value.persisted.settings.tmdbApiKeyOverride,
        language: String = _uiState.value.persisted.settings.language
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isFeedLoading = true) }
            val feed = repository.loadHomeFeed(customItems, apiKeyOverride, language)
            lastLoadedKey = "$apiKeyOverride|$language"
            _uiState.update { it.copy(feed = feed, isFeedLoading = false) }
            updateSearchLocalPool()
        }
    }

    fun handleDeepLink(intent: Intent?) {
        val data = intent?.data
        val extraId = intent?.getIntExtra("media_id", -1) ?: -1
        val extraType = intent?.getStringExtra("media_type") ?: "movie"

        val resolvedId: Int? = when {
            extraId > 0 -> extraId
            data != null -> {
                val last = data.lastPathSegment.orEmpty()
                last.substringBefore('-').toIntOrNull()
                    ?: data.getQueryParameter("movie_id")?.toIntOrNull()
            }
            else -> null
        }
        if (resolvedId != null && resolvedId > 0) {
            val all = allKnownItems()
            val match = all.firstOrNull { it.id == resolvedId }
                ?: MediaItem(
                    id = resolvedId,
                    title = "عمل #$resolvedId",
                    originalTitle = "title-$resolvedId",
                    mediaType = if (extraType == "tv" || data?.host == "tv") MediaType.TV else MediaType.MOVIE
                )
            openDetails(match)
        }
    }

    private fun allKnownItems(): List<MediaItem> {
        val s = _uiState.value
        return (s.persisted.customCatalog +
            s.feed.featured +
            s.feed.trendingAll +
            s.feed.popularMovies +
            s.feed.popularSeries +
            s.feed.arabicMovies +
            s.feed.arabicSeries +
            s.persisted.watchlist +
            CuratedCatalog.items).distinctBy { "${it.mediaType.apiValue}-${it.id}" }
    }

    private fun updateSearchLocalPool() {
        val filter = _uiState.value.searchFilter
        if (filter.query.isBlank() && filter.typeFilter == null && filter.genreFilter == null && filter.yearFilter == null) {
            _uiState.update { it.copy(searchResults = allKnownItems()) }
        }
    }

    fun updateSearchFilter(newFilter: SearchFilter) {
        _uiState.update { it.copy(searchFilter = newFilter) }
        runSearch(newFilter)
    }

    private fun runSearch(filter: SearchFilter) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            if (filter.query.isNotBlank()) delay(220)
            val s = _uiState.value
            val intent = if (filter.query.isNotBlank()) EgyptianSmartSearch.parse(filter.query) else null
            val basePool = allKnownItems()
            var results = repository.search(
                query = filter.query,
                localPool = basePool,
                userApiKeyOverride = s.persisted.settings.tmdbApiKeyOverride,
                language = s.persisted.settings.language,
                smartIntent = intent
            )
            filter.typeFilter?.let { t -> results = results.filter { it.mediaType == t } }
            filter.genreFilter?.let { g -> results = results.filter { it.genres.contains(g) } }
            filter.yearFilter?.let { y -> results = results.filter { it.year == y } }
            _uiState.update {
                it.copy(
                    searchResults = results,
                    smartIntentLabel = intent?.takeIf { it.isSmartFilter }?.summaryAr,
                    isSearching = false
                )
            }
        }
    }

    fun openDetails(media: MediaItem) {
        val existingComments = _uiState.value.persisted.comments.filter { it.mediaId == media.id }
        val related = allKnownItems()
            .filter { it.id != media.id && it.mediaType == media.mediaType }
            .take(10)
        _uiState.update {
            it.copy(
                activeDetails = MediaDetailsState(
                    media = media,
                    cast = CuratedCatalog.castForMedia(media.id),
                    related = related,
                    comments = existingComments,
                    isLoading = true
                ),
                activeActor = null
            )
        }
        viewModelScope.launch {
            val s = _uiState.value.persisted.settings
            val (cast, director) = repository.loadCastAndDirector(media, s.tmdbApiKeyOverride, s.language)
            val videos = repository.loadVideos(media, s.tmdbApiKeyOverride, s.language)
            val seasons = if (media.mediaType == MediaType.TV) {
                repository.loadSeasons(media.id, s.tmdbApiKeyOverride, s.language)
            } else emptyList()
            val episodes = if (media.mediaType == MediaType.TV && seasons.isNotEmpty()) {
                repository.loadEpisodes(media.id, seasons.first().seasonNumber, s.tmdbApiKeyOverride, s.language)
            } else emptyList()

            _uiState.update { state ->
                val cur = state.activeDetails ?: return@update state
                if (cur.media.id != media.id) return@update state
                state.copy(
                    activeDetails = cur.copy(
                        media = cur.media.copy(director = director ?: cur.media.director),
                        cast = cast,
                        videos = videos,
                        seasons = seasons,
                        episodes = episodes,
                        selectedSeason = seasons.firstOrNull()?.seasonNumber ?: 1,
                        selectedEpisode = episodes.firstOrNull()?.episodeNumber ?: 1,
                        isLoading = false
                    )
                )
            }
        }
    }

    fun closeDetails() {
        _uiState.update { it.copy(activeDetails = null, activeActor = null) }
    }

    fun selectSeason(seasonNumber: Int) {
        val details = _uiState.value.activeDetails ?: return
        _uiState.update {
            it.copy(activeDetails = details.copy(selectedSeason = seasonNumber, selectedEpisode = 1))
        }
        viewModelScope.launch {
            val s = _uiState.value.persisted.settings
            val episodes = repository.loadEpisodes(details.media.id, seasonNumber, s.tmdbApiKeyOverride, s.language)
            _uiState.update { state ->
                val cur = state.activeDetails ?: return@update state
                state.copy(activeDetails = cur.copy(episodes = episodes))
            }
        }
    }

    fun selectEpisode(episodeNumber: Int) {
        _uiState.update { state ->
            val cur = state.activeDetails ?: return@update state
            state.copy(activeDetails = cur.copy(selectedEpisode = episodeNumber))
        }
    }

    fun openActor(actor: CastMember) {
        _uiState.update {
            it.copy(
                activeActor = ActorProfile(actor.id, actor.name, "جاري تحميل السيرة الذاتية...", actor.profilePath),
                isActorLoading = true
            )
        }
        viewModelScope.launch {
            val s = _uiState.value.persisted.settings
            val profile = repository.loadActorProfile(actor, s.tmdbApiKeyOverride, s.language)
            _uiState.update { it.copy(activeActor = profile, isActorLoading = false) }
        }
    }

    fun closeActor() {
        _uiState.update { it.copy(activeActor = null, isActorLoading = false) }
    }

    fun updatePlaybackOptions(options: PlaybackOptions) {
        _uiState.update { it.copy(playbackOptions = options) }
        showToast("الجودة: ${options.quality} • السرعة: ${options.speed} • ${options.audioDub}")
    }

    fun startOfflineDownload(media: MediaItem, season: Int, episode: Int, directUrl: String) {
        val result = downloadManager.createPendingEntry(media, directUrl, season, episode)
        result.onSuccess { pending ->
            viewModelScope.launch {
                store.upsertOfflineDownload(pending)
                showToast("جاري التحميل السريع داخل ذاكرة التطبيق...")
                val dlResult = downloadManager.downloadFastLocal(pending) { pct, _, total ->
                    viewModelScope.launch {
                        val updated = pending.copy(progress = pct, sizeBytes = total)
                        store.upsertOfflineDownload(updated)
                    }
                }
                dlResult.onSuccess { completed ->
                    store.upsertOfflineDownload(completed)
                    showToast("تم حفظ ${media.title} للمشاهدة بدون إنترنت")
                }.onFailure {
                    // Fall back to OS-managed DownloadManager for flaky connections/redirects
                    val fb = downloadManager.enqueueSystemDownloadFallback(pending)
                    fb.onSuccess { dmEntry ->
                        store.upsertOfflineDownload(dmEntry)
                        startDownloadStatusMonitor()
                        showToast("تم التحويل لمدير تنزيلات النظام")
                    }.onFailure { err ->
                        store.upsertOfflineDownload(pending.copy(status = DownloadStatus.FAILED))
                        showToast(err.message ?: "تعذر تحميل الفيديو — تأكد من أن الرابط مباشر (MP4)")
                    }
                }
            }
        }.onFailure { err ->
            showToast(err.message ?: "تعذر بدء التحميل")
        }
    }

    fun playOfflineDownload(download: OfflineDownload) {
        val session = PlayerSession(
            media = download.media,
            season = download.season,
            episode = download.episode,
            localFilePath = download.localPath
        )
        _uiState.update { it.copy(activePlayer = session) }
    }

    fun deleteOfflineDownload(download: OfflineDownload) {
        downloadManager.deleteDownload(download)
        viewModelScope.launch {
            store.removeOfflineDownload(download.id)
            showToast("تم حذف الملف المحفوظ")
        }
    }

    private fun startDownloadStatusMonitor() {
        if (downloadSyncJob?.isActive == true) return
        downloadSyncJob = viewModelScope.launch {
            while (true) {
                val current = _uiState.value.persisted.offlineDownloads
                if (current.none { it.status == DownloadStatus.DOWNLOADING }) break
                val synced = downloadManager.syncStatuses(current)
                if (synced != current) {
                    store.saveOfflineDownloads(synced)
                }
                delay(2000L)
            }
        }
    }

    fun startPlayback(
        media: MediaItem,
        season: Int = 1,
        episode: Int = 1,
        server: StreamingServer = StreamingServer.VIDSRC
    ) {
        val knownVideos = _uiState.value.activeDetails
            ?.takeIf { it.media.id == media.id }
            ?.videos
            .orEmpty()
        val session = PlayerSession(
            media = media,
            season = season,
            episode = episode,
            server = server,
            videos = knownVideos
        )
        _uiState.update { it.copy(activePlayer = session) }
        viewModelScope.launch {
            store.recordWatching(
                ContinueWatchingItem(
                    media = media,
                    season = season,
                    episode = episode,
                    progress = 0.25f,
                    serverId = server.id
                )
            )
        }
        if (knownVideos.isEmpty()) {
            viewModelScope.launch {
                val s = _uiState.value.persisted.settings
                val loaded = repository.loadVideos(media, s.tmdbApiKeyOverride, s.language)
                if (loaded.isNotEmpty()) {
                    _uiState.update { state ->
                        val cur = state.activePlayer ?: return@update state
                        if (cur.media.id != media.id) return@update state
                        state.copy(activePlayer = cur.copy(videos = loaded))
                    }
                }
            }
        }
    }

    fun switchPlayerServer(server: StreamingServer) {
        _uiState.update { state ->
            val p = state.activePlayer ?: return@update state
            state.copy(activePlayer = p.copy(server = server))
        }
    }

    fun switchPlayerEpisode(season: Int, episode: Int) {
        _uiState.update { state ->
            val p = state.activePlayer ?: return@update state
            state.copy(activePlayer = p.copy(season = season, episode = episode))
        }
    }

    /**
     * Closes the player and checks whether the user should see the one-time
     * platform rating prompt after watching a movie or series video.
     */
    fun closePlayback(watchedEnoughForPrompt: Boolean = true) {
        val state = _uiState.value
        val shouldAskRating = watchedEnoughForPrompt && !state.persisted.hasRatedPlatform
        _uiState.update {
            it.copy(
                activePlayer = null,
                showOneTimeRatingDialog = shouldAskRating
            )
        }
    }

    fun submitPlatformRating(stars: Int, feedback: String) {
        _uiState.update { it.copy(showOneTimeRatingDialog = false) }
        viewModelScope.launch {
            store.savePlatformRating(stars, feedback)
            showToast("شكراً لتقييمك! لن تظهر هذه النافذة مجدداً.")
        }
    }

    fun dismissPlatformRatingForever() {
        _uiState.update { it.copy(showOneTimeRatingDialog = false) }
        viewModelScope.launch {
            store.markRatingPromptCompleted()
        }
    }

    fun toggleWatchlist(media: MediaItem) {
        val exists = _uiState.value.persisted.watchlist.any { it.id == media.id && it.mediaType == media.mediaType }
        viewModelScope.launch {
            store.toggleWatchlist(media)
            showToast(if (exists) "تمت الإزالة من قائمتي" else "تمت الإضافة إلى قائمتي")
        }
    }

    fun addComment(mediaId: Int, userName: String, text: String) {
        if (text.isBlank()) {
            showToast("اكتب نص التعليق أولاً")
            return
        }
        val finalName = userName.trim().ifBlank { _uiState.value.persisted.profile.displayName }
        viewModelScope.launch {
            store.addComment(
                MediaComment(
                    id = UUID.randomUUID().toString(),
                    mediaId = mediaId,
                    userName = finalName,
                    text = text.trim(),
                    timestampMillis = System.currentTimeMillis()
                )
            )
            showToast("تم إضافة تعليقك بنجاح")
        }
    }

    fun dismissNotificationOnboarding() {
        _uiState.update { it.copy(showNotifOnboardingDialog = false) }
        viewModelScope.launch {
            store.markNotificationPromptShown()
        }
    }

    fun saveNotificationPrefs(prefs: NotificationPrefs) {
        viewModelScope.launch {
            store.saveNotificationPrefs(prefs)
            SafeFirebaseManager.syncNotificationTopics(
                context = getApplication(),
                masterEnabled = prefs.masterEnabled,
                movieAlerts = prefs.movieAlerts,
                seriesAlerts = prefs.seriesAlerts,
                episodeAlerts = prefs.episodeAlerts,
                hourlyRecommendations = prefs.hourlyRecommendations
            )
            showToast("تم حفظ إعدادات الإشعارات")
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch {
            store.deleteNotification(id)
        }
    }

    fun submitVipRequest(planKey: String, price: String, senderName: String, note: String) {
        if (senderName.isBlank()) {
            showToast("أدخل اسمك أو رقم التواصل")
            return
        }
        viewModelScope.launch {
            store.addVipRequest(
                VipRequest(
                    id = UUID.randomUUID().toString(),
                    planKey = planKey,
                    planPrice = price,
                    senderName = senderName.trim(),
                    receiptNote = note.trim(),
                    timestampMillis = System.currentTimeMillis()
                )
            )
            showToast("تم إرسال طلب VIP بنجاح!")
        }
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            store.saveProfile(profile)
            showToast("تم تحديث الملف الشخصي")
        }
    }

    fun saveSettings(settings: AppSettings) {
        viewModelScope.launch {
            store.saveSettings(settings)
            val newKey = "${settings.tmdbApiKeyOverride}|${settings.language}"
            if (newKey != lastLoadedKey) {
                refreshHomeFeed(_uiState.value.persisted.customCatalog, settings.tmdbApiKeyOverride, settings.language)
            }
            showToast("تم حفظ الإعدادات")
        }
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            store.clearWatchHistory()
            showToast("تم مسح سجل المشاهدة")
        }
    }

    fun clearWatchlist() {
        viewModelScope.launch {
            store.clearWatchlist()
            showToast("تم إفراغ قائمتي")
        }
    }

    fun toggleFollowPublisher() {
        val next = !_uiState.value.persisted.isFollowingPublisher
        viewModelScope.launch {
            store.setFollowingPublisher(next)
            showToast(if (next) "تمت متابعة نجم فيلم الرسمي ✓" else "تم إلغاء متابعة نجم فيلم")
        }
    }

    suspend fun exportBackupJson(): String = store.exportBackupJson()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            store.importBackupJson(rawJson)
                .onSuccess { summary ->
                    showToast(
                        "تم الاسترجاع: ${summary.watchlistCount} مفضلة • ${summary.historyCount} سجل"
                    )
                }
                .onFailure { err ->
                    showToast(err.message ?: "تعذّر قراءة ملف JSON — تأكد من صحة الملف")
                }
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun signOut() {
        SafeFirebaseManager.signOut(getApplication())
        viewModelScope.launch {
            val cur = _uiState.value.persisted.profile
            store.saveProfile(cur.copy(isSignedIn = false, email = ""))
            showToast("تم تسجيل الخروج")
        }
    }
}
