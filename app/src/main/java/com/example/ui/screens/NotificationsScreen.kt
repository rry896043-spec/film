package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationPrefs
import com.example.ui.components.EmptyCinemaState
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.theme.NegmGold
import com.example.ui.theme.NegmRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    prefs: NotificationPrefs,
    isFirebaseConnected: Boolean,
    onBack: () -> Unit,
    onSavePrefs: (NotificationPrefs) -> Unit,
    onDelete: (String) -> Unit,
    onOpenMediaId: (Int) -> Unit
) {
    BackHandler(onBack = onBack)
    val fmt = SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
            }
            Text("مركز الإشعارات والجدولة", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    color = CinemaCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CinemaBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isFirebaseConnected) "FCM متصل • إشعارات الخلفية مفعلة" else "الوضع المحلي • أضف google-services.json لتفعيل FCM بالخلفية",
                            style = MaterialTheme.typography.labelMedium,
                            color = NegmGold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        PrefSwitchRow("تفعيل الإشعارات", prefs.masterEnabled) {
                            onSavePrefs(prefs.copy(masterEnabled = it))
                        }
                        PrefSwitchRow("أفلام عربية جديدة", prefs.movieAlerts) {
                            onSavePrefs(prefs.copy(movieAlerts = it))
                        }
                        PrefSwitchRow("مسلسلات جديدة", prefs.seriesAlerts) {
                            onSavePrefs(prefs.copy(seriesAlerts = it))
                        }
                        PrefSwitchRow("حلقات جديدة", prefs.episodeAlerts) {
                            onSavePrefs(prefs.copy(episodeAlerts = it))
                        }
                        PrefSwitchRow("ترشيحات كل ساعة (عند توفر جديد)", prefs.hourlyRecommendations) {
                            onSavePrefs(prefs.copy(hourlyRecommendations = it))
                        }
                        PrefSwitchRow(
                            "ساعات الهدوء (${prefs.quietStartHour}:00 - ${prefs.quietEndHour}:00)",
                            prefs.quietHoursEnabled
                        ) {
                            onSavePrefs(prefs.copy(quietHoursEnabled = it))
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text("سجل الإشعارات", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }

            if (notifications.isEmpty()) {
                item {
                    EmptyCinemaState(
                        title = "لا توجد إشعارات بعد",
                        subtitle = "ستظهر هنا تنبيهات الأفلام والمسلسلات الجديدة والترشيحات فور وصولها."
                    )
                }
            } else {
                items(notifications, key = { it.id }) { item ->
                    Surface(
                        color = CinemaCard,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CinemaBorder, RoundedCornerShape(12.dp))
                            .clickable(enabled = item.mediaId != null) {
                                item.mediaId?.let(onOpenMediaId)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, color = NegmGold)
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(item.body, style = MaterialTheme.typography.bodySmall, color = CinemaTextSecondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(fmt.format(Date(item.timestampMillis)), style = MaterialTheme.typography.labelSmall, color = CinemaTextMuted)
                            }
                            IconButton(onClick = { onDelete(item.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = NegmRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrefSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color.White, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = NegmRed)
        )
    }
}
