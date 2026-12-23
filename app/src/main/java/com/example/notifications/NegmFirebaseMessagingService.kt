package com.example.notifications

import android.util.Log
import com.example.data.local.PreferencesStore
import com.example.data.model.MediaType
import com.example.data.model.NotificationItem
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

class NegmFirebaseMessagingService : FirebaseMessagingService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("NegmFCM", "FCM token refreshed")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val title = message.notification?.title ?: data["title"] ?: "NEGM MOVIES VIP"
        val body = message.notification?.body ?: data["body"] ?: "محتوى جديد متاح الآن للمشاهدة!"
        val type = data["type"] ?: "announcement"
        val mediaId = data["media_id"]?.toIntOrNull()
        val mediaType = if (data["media_type"] == "tv") MediaType.TV else MediaType.MOVIE
        val slug = data["slug"]
        val imageUrl = data["image_url"]

        scope.launch {
            val store = PreferencesStore(applicationContext)
            val state = store.stateFlow.first()
            val prefs = state.notificationPrefs

            store.addNotification(
                NotificationItem(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    body = body,
                    type = type,
                    mediaId = mediaId,
                    mediaType = mediaType,
                    imageUrl = imageUrl,
                    timestampMillis = System.currentTimeMillis(),
                    isRead = false
                )
            )

            val allowedByCategory = when (type) {
                "movie" -> prefs.movieAlerts
                "series" -> prefs.seriesAlerts
                "episode" -> prefs.episodeAlerts
                "recommendation" -> prefs.hourlyRecommendations
                else -> true
            }

            if (prefs.masterEnabled && allowedByCategory && !NotificationHelper.isInQuietHours(prefs)) {
                NotificationHelper.showNotification(
                    context = applicationContext,
                    title = title,
                    body = body,
                    mediaId = mediaId,
                    mediaType = mediaType.apiValue,
                    slug = slug
                )
            }
        }
    }
}
