package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppSettings
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.DownloadStatus
import com.example.data.model.MediaComment
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationPrefs
import com.example.data.model.OfflineDownload
import com.example.data.model.UserProfile
import com.example.data.model.VipRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

data class BackupImportSummary(
    val watchlistCount: Int,
    val historyCount: Int,
    val continueCount: Int
)

private val Context.negmDataStore: DataStore<Preferences> by preferencesDataStore(name = "negm_movies_prefs")

data class PersistedState(
    val watchlist: List<MediaItem> = emptyList(),
    val continueWatching: List<ContinueWatchingItem> = emptyList(),
    val watchHistory: List<MediaItem> = emptyList(),
    val customCatalog: List<MediaItem> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val comments: List<MediaComment> = emptyList(),
    val vipRequests: List<VipRequest> = emptyList(),
    val notificationPrefs: NotificationPrefs = NotificationPrefs(),
    val hasShownNotifPrompt: Boolean = false,
    val hasRatedPlatform: Boolean = false,
    val userRating: Int = 0,
    val userFeedback: String = "",
    val profile: UserProfile = UserProfile(),
    val settings: AppSettings = AppSettings(),
    val offlineDownloads: List<OfflineDownload> = emptyList()
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val WATCHLIST_JSON = stringPreferencesKey("watchlist_json")
        val CONTINUE_JSON = stringPreferencesKey("continue_json")
        val HISTORY_JSON = stringPreferencesKey("history_json")
        val CUSTOM_CATALOG_JSON = stringPreferencesKey("custom_catalog_json")
        val NOTIFICATIONS_JSON = stringPreferencesKey("notifications_json")
        val COMMENTS_JSON = stringPreferencesKey("comments_json")
        val VIP_REQUESTS_JSON = stringPreferencesKey("vip_requests_json")
        val OFFLINE_DOWNLOADS_JSON = stringPreferencesKey("offline_downloads_json")

        val NOTIF_PROMPT_SHOWN = booleanPreferencesKey("notif_prompt_shown")
        val NOTIF_MASTER = booleanPreferencesKey("notif_master")
        val NOTIF_MOVIES = booleanPreferencesKey("notif_movies")
        val NOTIF_SERIES = booleanPreferencesKey("notif_series")
        val NOTIF_EPISODES = booleanPreferencesKey("notif_episodes")
        val NOTIF_HOURLY = booleanPreferencesKey("notif_hourly")
        val NOTIF_QUIET_ENABLED = booleanPreferencesKey("notif_quiet_enabled")
        val NOTIF_QUIET_START = intPreferencesKey("notif_quiet_start")
        val NOTIF_QUIET_END = intPreferencesKey("notif_quiet_end")
        val NOTIF_MAX_DAY = intPreferencesKey("notif_max_day")

        val HAS_RATED_PLATFORM = booleanPreferencesKey("has_rated_platform")
        val USER_RATING = intPreferencesKey("user_rating")
        val USER_FEEDBACK = stringPreferencesKey("user_feedback")

        val PROFILE_UID = stringPreferencesKey("profile_uid")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_EMAIL = stringPreferencesKey("profile_email")
        val PROFILE_AVATAR = intPreferencesKey("profile_avatar")
        val PROFILE_VIP = booleanPreferencesKey("profile_vip")
        val PROFILE_SIGNED_IN = booleanPreferencesKey("profile_signed_in")

        val SETTING_LANG = stringPreferencesKey("setting_lang")
        val SETTING_QUALITY = stringPreferencesKey("setting_quality")
        val SETTING_AUTOPLAY = booleanPreferencesKey("setting_autoplay")
        val SETTING_AD_GUARD = booleanPreferencesKey("setting_ad_guard")
        val SETTING_TMDB_KEY = stringPreferencesKey("setting_tmdb_key")
        val SETTING_SITE_URL = stringPreferencesKey("setting_site_url")
    }

    val stateFlow: Flow<PersistedState> = context.negmDataStore.data.map { prefs ->
        PersistedState(
            watchlist = decodeMediaList(prefs[Keys.WATCHLIST_JSON]),
            continueWatching = decodeContinueList(prefs[Keys.CONTINUE_JSON]),
            watchHistory = decodeMediaList(prefs[Keys.HISTORY_JSON]),
            customCatalog = decodeMediaList(prefs[Keys.CUSTOM_CATALOG_JSON]),
            notifications = decodeNotifications(prefs[Keys.NOTIFICATIONS_JSON]),
            comments = decodeComments(prefs[Keys.COMMENTS_JSON]),
            vipRequests = decodeVipRequests(prefs[Keys.VIP_REQUESTS_JSON]),
            notificationPrefs = NotificationPrefs(
                masterEnabled = prefs[Keys.NOTIF_MASTER] ?: true,
                movieAlerts = prefs[Keys.NOTIF_MOVIES] ?: true,
                seriesAlerts = prefs[Keys.NOTIF_SERIES] ?: true,
                episodeAlerts = prefs[Keys.NOTIF_EPISODES] ?: true,
                hourlyRecommendations = prefs[Keys.NOTIF_HOURLY] ?: false,
                quietHoursEnabled = prefs[Keys.NOTIF_QUIET_ENABLED] ?: true,
                quietStartHour = prefs[Keys.NOTIF_QUIET_START] ?: 23,
                quietEndHour = prefs[Keys.NOTIF_QUIET_END] ?: 8,
                maxPerDay = prefs[Keys.NOTIF_MAX_DAY] ?: 6
            ),
            hasShownNotifPrompt = prefs[Keys.NOTIF_PROMPT_SHOWN] ?: false,
            hasRatedPlatform = prefs[Keys.HAS_RATED_PLATFORM] ?: false,
            userRating = prefs[Keys.USER_RATING] ?: 0,
            userFeedback = prefs[Keys.USER_FEEDBACK] ?: "",
            profile = UserProfile(
                uid = prefs[Keys.PROFILE_UID] ?: "negm-guest-01",
                displayName = prefs[Keys.PROFILE_NAME] ?: "مشاهد NEGM",
                email = prefs[Keys.PROFILE_EMAIL] ?: "",
                avatarIndex = prefs[Keys.PROFILE_AVATAR] ?: 0,
                isVip = prefs[Keys.PROFILE_VIP] ?: false,
                isSignedIn = prefs[Keys.PROFILE_SIGNED_IN] ?: false
            ),
            settings = AppSettings(
                language = prefs[Keys.SETTING_LANG] ?: "ar",
                videoQuality = prefs[Keys.SETTING_QUALITY] ?: "Auto (HD)",
                autoplayNext = prefs[Keys.SETTING_AUTOPLAY] ?: true,
                adGuardEnabled = prefs[Keys.SETTING_AD_GUARD] ?: true,
                tmdbApiKeyOverride = prefs[Keys.SETTING_TMDB_KEY] ?: "",
                websiteBaseUrl = prefs[Keys.SETTING_SITE_URL] ?: ""
            ),
            offlineDownloads = decodeOfflineDownloads(prefs[Keys.OFFLINE_DOWNLOADS_JSON])
        )
    }

    suspend fun toggleWatchlist(item: MediaItem) {
        context.negmDataStore.edit { prefs ->
            val current = decodeMediaList(prefs[Keys.WATCHLIST_JSON]).toMutableList()
            val index = current.indexOfFirst { it.id == item.id && it.mediaType == item.mediaType }
            if (index >= 0) current.removeAt(index) else current.add(0, item)
            prefs[Keys.WATCHLIST_JSON] = encodeMediaList(current)
        }
    }

    suspend fun recordWatching(entry: ContinueWatchingItem) {
        context.negmDataStore.edit { prefs ->
            val current = decodeContinueList(prefs[Keys.CONTINUE_JSON]).toMutableList()
            current.removeAll { it.media.id == entry.media.id && it.media.mediaType == entry.media.mediaType }
            current.add(0, entry)
            prefs[Keys.CONTINUE_JSON] = encodeContinueList(current.take(20))

            val history = decodeMediaList(prefs[Keys.HISTORY_JSON]).toMutableList()
            history.removeAll { it.id == entry.media.id && it.mediaType == entry.media.mediaType }
            history.add(0, entry.media)
            prefs[Keys.HISTORY_JSON] = encodeMediaList(history.take(50))
        }
    }

    suspend fun clearWatchHistory() {
        context.negmDataStore.edit { prefs ->
            prefs[Keys.HISTORY_JSON] = "[]"
            prefs[Keys.CONTINUE_JSON] = "[]"
        }
    }

    suspend fun clearWatchlist() {
        context.negmDataStore.edit { prefs ->
            prefs[Keys.WATCHLIST_JSON] = "[]"
        }
    }

    suspend fun exportBackupJson(): String {
        val prefs = context.negmDataStore.data.first()
        val root = JSONObject().apply {
            put("app", "NEGM_MOVIES_VIP")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("watchlist", JSONArray(prefs[Keys.WATCHLIST_JSON] ?: "[]"))
            put("watchHistory", JSONArray(prefs[Keys.HISTORY_JSON] ?: "[]"))
            put("continueWatching", JSONArray(prefs[Keys.CONTINUE_JSON] ?: "[]"))
        }
        return root.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): Result<BackupImportSummary> = runCatching {
        val root = JSONObject(rawJson.trim())
        val importedWatchlist = root.optJSONArray("watchlist")?.let { decodeMediaList(it.toString()) } ?: emptyList()
        val importedHistory = root.optJSONArray("watchHistory")?.let { decodeMediaList(it.toString()) } ?: emptyList()
        val importedContinueRaw = root.optJSONArray("continueWatching")?.let { arr ->
            // Support both Android format ({ media, season, episode, ... }) and Web flat media objects
            val parsedAndroid = decodeContinueList(arr.toString())
            if (parsedAndroid.isNotEmpty() || arr.length() == 0) parsedAndroid
            else decodeMediaList(arr.toString()).map { media ->
                ContinueWatchingItem(media = media, season = 1, episode = 1, progress = 0.25f)
            }
        } ?: emptyList()

        if (importedWatchlist.isEmpty() && importedHistory.isEmpty() && importedContinueRaw.isEmpty()) {
            error("الملف لا يحتوي على بيانات صالحة للسجل أو المفضلات.")
        }

        context.negmDataStore.edit { prefs ->
            val mergedWatchlist = (importedWatchlist + decodeMediaList(prefs[Keys.WATCHLIST_JSON]))
                .distinctBy { "${it.mediaType.apiValue}-${it.id}" }
            val mergedHistory = (importedHistory + decodeMediaList(prefs[Keys.HISTORY_JSON]))
                .distinctBy { "${it.mediaType.apiValue}-${it.id}" }
                .take(100)
            val mergedContinue = (importedContinueRaw + decodeContinueList(prefs[Keys.CONTINUE_JSON]))
                .distinctBy { "${it.media.mediaType.apiValue}-${it.media.id}" }
                .take(40)

            prefs[Keys.WATCHLIST_JSON] = encodeMediaList(mergedWatchlist)
            prefs[Keys.HISTORY_JSON] = encodeMediaList(mergedHistory)
            prefs[Keys.CONTINUE_JSON] = encodeContinueList(mergedContinue)
        }

        BackupImportSummary(
            watchlistCount = importedWatchlist.size,
            historyCount = importedHistory.size,
            continueCount = importedContinueRaw.size
        )
    }

    suspend fun exportBackupJson(): String {
        val prefs = context.negmDataStore.data.first()
        val root = JSONObject().apply {
            put("app", "NEGM_MOVIES_VIP")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("watchlist", JSONArray(prefs[Keys.WATCHLIST_JSON] ?: "[]"))
            put("watchHistory", JSONArray(prefs[Keys.HISTORY_JSON] ?: "[]"))
            put("continueWatching", JSONArray(prefs[Keys.CONTINUE_JSON] ?: "[]"))
        }
        return root.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): Result<BackupImportSummary> = runCatching {
        val root = JSONObject(rawJson.trim())
        val importedWatchlist = root.optJSONArray("watchlist")?.let { decodeMediaList(it.toString()) } ?: emptyList()
        val importedHistory = root.optJSONArray("watchHistory")?.let { decodeMediaList(it.toString()) } ?: emptyList()
        val importedContinueRaw = root.optJSONArray("continueWatching")?.let { arr ->
            // Support both Android format ({ media, season, episode, ... }) and Web flat media objects
            val parsedAndroid = decodeContinueList(arr.toString())
            if (parsedAndroid.isNotEmpty() || arr.length() == 0) parsedAndroid
            else decodeMediaList(arr.toString()).map { media ->
                ContinueWatchingItem(media = media, season = 1, episode = 1, progress = 0.25f)
            }
        } ?: emptyList()

        if (importedWatchlist.isEmpty() && importedHistory.isEmpty() && importedContinueRaw.isEmpty()) {
            error("الملف لا يحتوي على بيانات صالحة للسجل أو المفضلات.")
        }

        context.negmDataStore.edit { prefs ->
            val mergedWatchlist = (importedWatchlist + decodeMediaList(prefs[Keys.WATCHLIST_JSON]))
                .distinctBy { "${it.mediaType.apiValue}-${it.id}" }
            val mergedHistory = (importedHistory + decodeMediaList(prefs[Keys.HISTORY_JSON]))
                .distinctBy { "${it.mediaType.apiValue}-${it.id}" }
                .take(100)
            val mergedContinue = (importedContinueRaw + decodeContinueList(prefs[Keys.CONTINUE_JSON]))
                .distinctBy { "${it.media.mediaType.apiValue}-${it.media.id}" }
                .take(40)

            prefs[Keys.WATCHLIST_JSON] = encodeMediaList(mergedWatchlist)
            prefs[Keys.HISTORY_JSON] = encodeMediaList(mergedHistory)
            prefs[Keys.CONTINUE_JSON] = encodeContinueList(mergedContinue)
        }

        BackupImportSummary(
            watchlistCount = importedWatchlist.size,
            historyCount = importedHistory.size,
            continueCount = importedContinueRaw.size
        )
    }

    suspend fun markNotificationPromptShown() {
        context.negmDataStore.edit { it[Keys.NOTIF_PROMPT_SHOWN] = true }
    }

    suspend fun saveNotificationPrefs(np: NotificationPrefs) {
        context.negmDataStore.edit { prefs ->
            prefs[Keys.NOTIF_MASTER] = np.masterEnabled
            prefs[Keys.NOTIF_MOVIES] = np.movieAlerts
            prefs[Keys.NOTIF_SERIES] = np.seriesAlerts
            prefs[Keys.NOTIF_EPISODES] = np.episodeAlerts
            prefs[Keys.NOTIF_HOURLY] = np.hourlyRecommendations
            prefs[Keys.NOTIF_QUIET_ENABLED] = np.quietHoursEnabled
            prefs[Keys.NOTIF_QUIET_START] = np.quietStartHour
            prefs[Keys.NOTIF_QUIET_END] = np.quietEndHour
            prefs[Keys.NOTIF_MAX_DAY] = np.maxPerDay
        }
    }

    suspend fun addNotification(item: NotificationItem) {
        context.negmDataStore.edit { prefs ->
            val list = decodeNotifications(prefs[Keys.NOTIFICATIONS_JSON]).toMutableList()
            list.add(0, item)
            prefs[Keys.NOTIFICATIONS_JSON] = encodeNotifications(list.take(40))
        }
    }

    suspend fun markAllNotificationsRead() {
        context.negmDataStore.edit { prefs ->
            val list = decodeNotifications(prefs[Keys.NOTIFICATIONS_JSON]).map { it.copy(isRead = true) }
            prefs[Keys.NOTIFICATIONS_JSON] = encodeNotifications(list)
        }
    }

    suspend fun deleteNotification(id: String) {
        context.negmDataStore.edit { prefs ->
            val list = decodeNotifications(prefs[Keys.NOTIFICATIONS_JSON]).filterNot { it.id == id }
            prefs[Keys.NOTIFICATIONS_JSON] = encodeNotifications(list)
        }
    }

    suspend fun addCustomMedia(item: MediaItem) {
        context.negmDataStore.edit { prefs ->
            val list = decodeMediaList(prefs[Keys.CUSTOM_CATALOG_JSON]).toMutableList()
            list.removeAll { it.id == item.id }
            list.add(0, item)
            prefs[Keys.CUSTOM_CATALOG_JSON] = encodeMediaList(list)
        }
    }

    suspend fun addComment(comment: MediaComment) {
        context.negmDataStore.edit { prefs ->
            val list = decodeComments(prefs[Keys.COMMENTS_JSON]).toMutableList()
            list.add(0, comment)
            prefs[Keys.COMMENTS_JSON] = encodeComments(list.take(150))
        }
    }

    suspend fun addVipRequest(req: VipRequest) {
        context.negmDataStore.edit { prefs ->
            val list = decodeVipRequests(prefs[Keys.VIP_REQUESTS_JSON]).toMutableList()
            list.add(0, req)
            prefs[Keys.VIP_REQUESTS_JSON] = encodeVipRequests(list)
        }
    }

    suspend fun approveVipRequest(requestId: String) {
        context.negmDataStore.edit { prefs ->
            val list = decodeVipRequests(prefs[Keys.VIP_REQUESTS_JSON]).map {
                if (it.id == requestId) it.copy(status = "approved") else it
            }
            prefs[Keys.VIP_REQUESTS_JSON] = encodeVipRequests(list)
        }
    }

    suspend fun savePlatformRating(stars: Int, feedback: String) {
        context.negmDataStore.edit { prefs ->
            prefs[Keys.HAS_RATED_PLATFORM] = true
            prefs[Keys.USER_RATING] = stars
            prefs[Keys.USER_FEEDBACK] = feedback
        }
    }

    suspend fun markRatingPromptCompleted() {
        context.negmDataStore.edit { prefs ->
            prefs[Keys.HAS_RATED_PLATFORM] = true
        }
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.negmDataStore.edit { prefs ->
            prefs[Keys.PROFILE_UID] = profile.uid
            prefs[Keys.PROFILE_NAME] = profile.displayName
            prefs[Keys.PROFILE_EMAIL] = profile.email
            prefs[Keys.PROFILE_AVATAR] = profile.avatarIndex
            prefs[Keys.PROFILE_VIP] = profile.isVip
            prefs[Keys.PROFILE_SIGNED_IN] = profile.isSignedIn
        }
    }

    suspend fun saveSettings(settings: AppSettings) {
        context.negmDataStore.edit { prefs ->
            prefs[Keys.SETTING_LANG] = settings.language
            prefs[Keys.SETTING_QUALITY] = settings.videoQuality
            prefs[Keys.SETTING_AUTOPLAY] = settings.autoplayNext
            prefs[Keys.SETTING_AD_GUARD] = settings.adGuardEnabled
            prefs[Keys.SETTING_TMDB_KEY] = settings.tmdbApiKeyOverride
            prefs[Keys.SETTING_SITE_URL] = settings.websiteBaseUrl
        }
    }

    suspend fun upsertOfflineDownload(download: OfflineDownload) {
        context.negmDataStore.edit { prefs ->
            val list = decodeOfflineDownloads(prefs[Keys.OFFLINE_DOWNLOADS_JSON]).toMutableList()
            list.removeAll { it.id == download.id }
            list.add(0, download)
            prefs[Keys.OFFLINE_DOWNLOADS_JSON] = encodeOfflineDownloads(list)
        }
    }

    suspend fun saveOfflineDownloads(list: List<OfflineDownload>) {
        context.negmDataStore.edit { prefs ->
            prefs[Keys.OFFLINE_DOWNLOADS_JSON] = encodeOfflineDownloads(list)
        }
    }

    suspend fun removeOfflineDownload(id: String) {
        context.negmDataStore.edit { prefs ->
            val list = decodeOfflineDownloads(prefs[Keys.OFFLINE_DOWNLOADS_JSON]).filterNot { it.id == id }
            prefs[Keys.OFFLINE_DOWNLOADS_JSON] = encodeOfflineDownloads(list)
        }
    }

    private fun encodeMediaList(list: List<MediaItem>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("originalTitle", item.originalTitle)
                put("overview", item.overview)
                put("posterPath", item.posterPath ?: "")
                put("backdropPath", item.backdropPath ?: "")
                put("rating", item.rating)
                put("releaseDate", item.releaseDate)
                put("mediaType", item.mediaType.apiValue)
                put("genres", JSONArray(item.genres))
                put("country", item.country)
                put("durationMinutes", item.durationMinutes ?: 0)
                put("director", item.director ?: "")
                put("tags", JSONArray(item.categoryTags.toList()))
                put("isCustom", item.isCustom)
                put("directVideoUrl", item.directVideoUrl ?: "")
            })
        }
        return arr.toString()
    }

    private fun decodeMediaList(json: String?): List<MediaItem> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                val genresArr = obj.optJSONArray("genres")
                val genres = if (genresArr != null) List(genresArr.length()) { genresArr.optString(it) } else emptyList()
                val tagsArr = obj.optJSONArray("tags")
                val tags = if (tagsArr != null) List(tagsArr.length()) { tagsArr.optString(it) }.toSet() else emptySet()
                MediaItem(
                    id = obj.optInt("id"),
                    title = obj.optString("title"),
                    originalTitle = obj.optString("originalTitle"),
                    overview = obj.optString("overview"),
                    posterPath = obj.optString("posterPath").takeIf { it.isNotBlank() },
                    backdropPath = obj.optString("backdropPath").takeIf { it.isNotBlank() },
                    rating = obj.optDouble("rating", 0.0),
                    releaseDate = obj.optString("releaseDate"),
                    mediaType = if (obj.optString("mediaType") == "tv") MediaType.TV else MediaType.MOVIE,
                    genres = genres,
                    country = obj.optString("country"),
                    durationMinutes = obj.optInt("durationMinutes").takeIf { it > 0 },
                    director = obj.optString("director").takeIf { it.isNotBlank() },
                    categoryTags = tags,
                    isCustom = obj.optBoolean("isCustom", false),
                    directVideoUrl = obj.optString("directVideoUrl").takeIf { it.isNotBlank() }
                )
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun encodeContinueList(list: List<ContinueWatchingItem>): String {
        val arr = JSONArray()
        list.forEach { entry ->
            arr.put(JSONObject().apply {
                put("media", JSONArray(encodeMediaList(listOf(entry.media))).getJSONObject(0))
                put("season", entry.season)
                put("episode", entry.episode)
                put("progress", entry.progress.toDouble())
                put("serverId", entry.serverId)
                put("updatedAt", entry.updatedAt)
            })
        }
        return arr.toString()
    }

    private fun decodeContinueList(json: String?): List<ContinueWatchingItem> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val mediaObj = obj.optJSONObject("media") ?: continue
                    val media = decodeMediaList(JSONArray().put(mediaObj).toString()).firstOrNull() ?: continue
                    add(
                        ContinueWatchingItem(
                            media = media,
                            season = obj.optInt("season", 1),
                            episode = obj.optInt("episode", 1),
                            progress = obj.optDouble("progress", 0.35).toFloat(),
                            serverId = obj.optString("serverId", "vidsrc"),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun encodeNotifications(list: List<NotificationItem>): String {
        val arr = JSONArray()
        list.forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("body", n.body)
                put("type", n.type)
                put("mediaId", n.mediaId ?: -1)
                put("mediaType", n.mediaType.apiValue)
                put("imageUrl", n.imageUrl ?: "")
                put("time", n.timestampMillis)
                put("isRead", n.isRead)
            })
        }
        return arr.toString()
    }

    private fun decodeNotifications(json: String?): List<NotificationItem> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                val mid = obj.optInt("mediaId", -1)
                NotificationItem(
                    id = obj.optString("id"),
                    title = obj.optString("title"),
                    body = obj.optString("body"),
                    type = obj.optString("type", "movie"),
                    mediaId = mid.takeIf { it > 0 },
                    mediaType = if (obj.optString("mediaType") == "tv") MediaType.TV else MediaType.MOVIE,
                    imageUrl = obj.optString("imageUrl").takeIf { it.isNotBlank() },
                    timestampMillis = obj.optLong("time", System.currentTimeMillis()),
                    isRead = obj.optBoolean("isRead", false)
                )
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun encodeComments(list: List<MediaComment>): String {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("mediaId", c.mediaId)
                put("userName", c.userName)
                put("text", c.text)
                put("time", c.timestampMillis)
            })
        }
        return arr.toString()
    }

    private fun decodeComments(json: String?): List<MediaComment> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                MediaComment(
                    id = obj.optString("id"),
                    mediaId = obj.optInt("mediaId"),
                    userName = obj.optString("userName"),
                    text = obj.optString("text"),
                    timestampMillis = obj.optLong("time", System.currentTimeMillis())
                )
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun encodeVipRequests(list: List<VipRequest>): String {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id)
                put("planKey", r.planKey)
                put("planPrice", r.planPrice)
                put("senderName", r.senderName)
                put("receiptNote", r.receiptNote)
                put("time", r.timestampMillis)
                put("status", r.status)
            })
        }
        return arr.toString()
    }

    private fun decodeVipRequests(json: String?): List<VipRequest> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                VipRequest(
                    id = obj.optString("id"),
                    planKey = obj.optString("planKey"),
                    planPrice = obj.optString("planPrice"),
                    senderName = obj.optString("senderName"),
                    receiptNote = obj.optString("receiptNote"),
                    timestampMillis = obj.optLong("time", System.currentTimeMillis()),
                    status = obj.optString("status", "pending")
                )
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun encodeOfflineDownloads(list: List<OfflineDownload>): String {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(JSONObject().apply {
                put("id", d.id)
                put("media", JSONArray(encodeMediaList(listOf(d.media))).getJSONObject(0))
                put("season", d.season)
                put("episode", d.episode)
                put("sourceUrl", d.sourceUrl)
                put("localPath", d.localPath)
                put("dmId", d.downloadManagerId)
                put("status", d.status.name)
                put("progress", d.progress)
                put("sizeBytes", d.sizeBytes)
                put("createdAt", d.createdAt)
            })
        }
        return arr.toString()
    }

    private fun decodeOfflineDownloads(json: String?): List<OfflineDownload> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val mediaObj = obj.optJSONObject("media") ?: continue
                    val media = decodeMediaList(JSONArray().put(mediaObj).toString()).firstOrNull() ?: continue
                    val statusName = obj.optString("status", DownloadStatus.DOWNLOADING.name)
                    val status = DownloadStatus.entries.firstOrNull { it.name == statusName } ?: DownloadStatus.DOWNLOADING
                    add(
                        OfflineDownload(
                            id = obj.optString("id"),
                            media = media,
                            season = obj.optInt("season", 1),
                            episode = obj.optInt("episode", 1),
                            sourceUrl = obj.optString("sourceUrl"),
                            localPath = obj.optString("localPath"),
                            downloadManagerId = obj.optLong("dmId", -1L),
                            status = status,
                            progress = obj.optInt("progress", 0),
                            sizeBytes = obj.optLong("sizeBytes", 0L),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }
}
