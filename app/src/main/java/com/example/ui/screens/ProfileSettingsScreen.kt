package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.BuildConfig
import com.example.R
import com.example.data.local.PersistedState
import com.example.data.model.AppSettings
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.DownloadStatus
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.OfflineDownload
import com.example.data.model.UserProfile
import com.example.ui.components.AnimatedDownloadProgressRing
import com.example.ui.components.MoviePosterCard
import com.example.ui.components.VerifiedPublisherCard
import com.example.ui.theme.AppThemeAccent
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.theme.LocalNegmAccent
import com.example.ui.theme.NegmGold
import com.example.ui.theme.NegmRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun ProfileSettingsScreen(
    persisted: PersistedState,
    isFirebaseConnected: Boolean,
    isGoogleSignInReady: Boolean,
    initialSubTab: Int = 0,
    catalogCount: Int = 40,
    onOpenMenu: (() -> Unit)? = null,
    onOpenNotifications: () -> Unit,
    onMediaClick: (MediaItem) -> Unit,
    onSaveProfile: (UserProfile) -> Unit,
    onSaveSettings: (AppSettings) -> Unit,
    onToggleFollowPublisher: () -> Unit = {},
    onClearHistory: () -> Unit,
    onClearWatchlist: () -> Unit,
    onSubmitVip: (String, String, String, String) -> Unit,
    onSignOut: () -> Unit,
    onShowToast: (String) -> Unit,
    onPlayOffline: (OfflineDownload) -> Unit = {},
    onDeleteOffline: (OfflineDownload) -> Unit = {},
    onExportBackupJson: suspend () -> String = { "{}" },
    onImportBackupJson: (String) -> Unit = {}
) {
    val accent = LocalNegmAccent.current
    val subTabs = remember { listOf("حسابي", "VIP", "الإعدادات") }
    var selectedSubTab by remember { mutableIntStateOf(initialSubTab.coerceIn(0, subTabs.lastIndex)) }

    LaunchedEffect(initialSubTab) {
        selectedSubTab = initialSubTab.coerceIn(0, subTabs.lastIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .padding(top = 6.dp)
    ) {
        if (onOpenMenu != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("profile_menu_button")
                ) {
                    Icon(Icons.Rounded.Menu, contentDescription = "القائمة الجانبية", tint = Color.White)
                }
                Text(
                    text = "الحساب والإعدادات",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }
        // Profile Header
        Surface(
            color = CinemaCard,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, CinemaBorder, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.vn_logo_mark),
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .border(2.dp, if (persisted.profile.isVip) NegmGold else NegmRed, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(persisted.profile.displayName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        text = when {
                            persisted.profile.isSignedIn -> "حساب سحابي متصل"
                            isFirebaseConnected -> "وضع الضيف (التسجيل اختياري من الإعدادات)"
                            else -> "الوضع المحلي — يعمل بدون تسجيل دخول"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isFirebaseConnected) SuccessGreen else NegmGold
                    )
                }
                Icon(
                    imageVector = if (isFirebaseConnected) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = if (isFirebaseConnected) SuccessGreen else NegmGold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        TabRow(
            selectedTabIndex = selectedSubTab.coerceIn(0, subTabs.lastIndex),
            containerColor = CinemaBlack,
            contentColor = accent.primary
        ) {
            subTabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedSubTab == idx,
                    onClick = { selectedSubTab = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("profile_tab_$idx")
                )
            }
        }

        when (selectedSubTab) {
            0 -> AccountTab(
                persisted = persisted,
                isGoogleSignInReady = isGoogleSignInReady,
                catalogCount = catalogCount,
                onSaveProfile = onSaveProfile,
                onToggleFollowPublisher = onToggleFollowPublisher,
                onOpenNotifications = onOpenNotifications,
                onMediaClick = onMediaClick,
                onSignOut = onSignOut,
                onShowToast = onShowToast,
                onPlayOffline = onPlayOffline,
                onDeleteOffline = onDeleteOffline
            )
            1 -> VipTab(
                onSubmitVip = onSubmitVip,
                onShowToast = onShowToast
            )
            2 -> SettingsTab(
                profile = persisted.profile,
                settings = persisted.settings,
                watchHistory = persisted.watchHistory,
                continueWatching = persisted.continueWatching,
                watchlistCount = persisted.watchlist.size,
                isGoogleSignInReady = isGoogleSignInReady,
                onSaveSettings = onSaveSettings,
                onClearHistory = onClearHistory,
                onClearWatchlist = onClearWatchlist,
                onSignOut = onSignOut,
                onShowToast = onShowToast,
                onExportBackupJson = onExportBackupJson,
                onImportBackupJson = onImportBackupJson
            )
        }
    }
}

@Composable
private fun AccountTab(
    persisted: PersistedState,
    isGoogleSignInReady: Boolean,
    catalogCount: Int,
    onSaveProfile: (UserProfile) -> Unit,
    onToggleFollowPublisher: () -> Unit,
    onOpenNotifications: () -> Unit,
    onMediaClick: (MediaItem) -> Unit,
    onSignOut: () -> Unit,
    onShowToast: (String) -> Unit,
    onPlayOffline: (OfflineDownload) -> Unit,
    onDeleteOffline: (OfflineDownload) -> Unit
) {
    var displayName by remember(persisted.profile.displayName) { mutableStateOf(persisted.profile.displayName) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            VerifiedPublisherCard(
                catalogCount = catalogCount,
                isFollowing = persisted.isFollowingPublisher,
                onToggleFollow = onToggleFollowPublisher
            )
        }

        item {
            Surface(color = CinemaCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("إدارة الملف الشخصي", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("الاسم المعروض") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onSaveProfile(persisted.profile.copy(displayName = displayName.trim().ifBlank { "مشاهد NEGM" })) },
                            colors = ButtonDefaults.buttonColors(containerColor = NegmRed),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("حفظ الاسم") }
                        OutlinedButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("الإشعارات", color = Color.White)
                        }
                    }
                    if (isGoogleSignInReady) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                if (persisted.profile.isSignedIn) onSignOut()
                                else onShowToast("تسجيل الدخول اختياري — يمكنك المتابعة كضيف بحرية")
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(
                                if (persisted.profile.isSignedIn) "تسجيل الخروج" else "تسجيل الدخول عبر Google (اختياري)",
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        if (persisted.offlineDownloads.isNotEmpty()) {
            item {
                Text("التنزيلات بدون إنترنت (${persisted.offlineDownloads.size})", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            items(persisted.offlineDownloads, key = { "dl_${it.id}" }) { dl ->
                Surface(
                    color = CinemaCard,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (dl.status == DownloadStatus.COMPLETED) SuccessGreen.copy(alpha = 0.4f) else CinemaBorder,
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (dl.status) {
                            DownloadStatus.DOWNLOADING -> AnimatedDownloadProgressRing(
                                progress = dl.progress,
                                size = 44.dp,
                                strokeWidth = 3.5.dp
                            )
                            DownloadStatus.COMPLETED -> AnimatedDownloadProgressRing(
                                progress = 100,
                                size = 44.dp,
                                strokeWidth = 3.5.dp,
                                isCompleted = true
                            )
                            DownloadStatus.FAILED -> Icon(
                                Icons.Rounded.OfflinePin,
                                contentDescription = null,
                                tint = NegmRed
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dl.media.title, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
                            Text(
                                text = "${dl.status.labelAr} • ${dl.progress}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (dl.status == DownloadStatus.COMPLETED) SuccessGreen else NegmGold
                            )
                        }
                        if (dl.status == DownloadStatus.COMPLETED) {
                            IconButton(onClick = { onPlayOffline(dl) }) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل بدون إنترنت", tint = SuccessGreen)
                            }
                        }
                        IconButton(onClick = { onDeleteOffline(dl) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "حذف التحميل", tint = NegmRed)
                        }
                    }
                }
            }
        }

        if (persisted.watchlist.isNotEmpty()) {
            item {
                Text("قائمتي المفضلة (${persisted.watchlist.size})", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(persisted.watchlist, key = { "wl_${it.id}" }) { item ->
                        MoviePosterCard(item = item, onClick = { onMediaClick(item) })
                    }
                }
            }
        }

        if (persisted.watchHistory.isNotEmpty()) {
            item {
                Text("سجل المشاهدة (${persisted.watchHistory.size})", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(persisted.watchHistory, key = { "wh_${it.id}" }) { item ->
                        MoviePosterCard(item = item, onClick = { onMediaClick(item) })
                    }
                }
            }
        }
    }
}

@Composable
private fun VipTab(
    onSubmitVip: (String, String, String, String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val plans = listOf(
        Triple("weekly", "أسبوعي", "50 ج.م"),
        Triple("monthly", "شهري", "150 ج.م"),
        Triple("yearly", "سنوي", "1200 ج.م")
    )
    var selectedPlan by remember { mutableStateOf(plans[1]) }
    var senderName by remember { mutableStateOf("") }
    var receiptNote by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = CinemaCard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NegmGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = NegmGold, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("عضوية NEGM MOVIES VIP", style = MaterialTheme.typography.headlineMedium, color = NegmGold)
                    Text("أولوية للمحتوى الحصري ودعم تطوير المنصة", style = MaterialTheme.typography.bodySmall, color = CinemaTextSecondary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        plans.forEach { plan ->
                            val isSel = selectedPlan.first == plan.first
                            Surface(
                                color = if (isSel) NegmGold.copy(alpha = 0.16f) else CinemaBlack,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, if (isSel) NegmGold else CinemaBorder, RoundedCornerShape(10.dp))
                                    .clickable { selectedPlan = plan }
                            ) {
                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(plan.second, style = MaterialTheme.typography.labelMedium, color = Color.White)
                                    Text(plan.third, style = MaterialTheme.typography.titleSmall, color = NegmGold, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = CinemaBlack,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("رقم التحويل:", style = MaterialTheme.typography.bodySmall, color = CinemaTextMuted)
                                Text("01206561893", style = MaterialTheme.typography.titleMedium, color = NegmRed, fontWeight = FontWeight.Black)
                            }
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString("01206561893"))
                                onShowToast("تم نسخ الرقم")
                            }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = Color.White)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = senderName,
                        onValueChange = { senderName = it },
                        label = { Text("الاسم الثلاثي أو رقم واتساب") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = receiptNote,
                        onValueChange = { receiptNote = it },
                        label = { Text("رقم الإيصال أو تفاصيل التحويل") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onSubmitVip(selectedPlan.first, selectedPlan.third, senderName, receiptNote)
                            senderName = ""
                            receiptNote = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NegmGold, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("إرسال طلب الاشتراك", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(
    profile: UserProfile,
    settings: AppSettings,
    watchHistory: List<MediaItem>,
    continueWatching: List<ContinueWatchingItem>,
    watchlistCount: Int,
    isGoogleSignInReady: Boolean,
    onSaveSettings: (AppSettings) -> Unit,
    onClearHistory: () -> Unit,
    onClearWatchlist: () -> Unit,
    onSignOut: () -> Unit,
    onShowToast: (String) -> Unit,
    onExportBackupJson: suspend () -> String,
    onImportBackupJson: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val json = onExportBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("تعذّر فتح الملف للحفظ")
                }
            }.onSuccess {
                onShowToast("تم تصدير النسخة الاحتياطية بنجاح (JSON)")
            }.onFailure {
                onShowToast("تعذّر حفظ ملف النسخة الاحتياطية")
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val raw = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: error("تعذّر قراءة الملف")
                }
            }
            raw.onSuccess { onImportBackupJson(it) }
                .onFailure { onShowToast("تعذّر قراءة ملف JSON المختار") }
        }
    }

    var tmdbKey by remember(settings.tmdbApiKeyOverride) { mutableStateOf(settings.tmdbApiKeyOverride) }
    var siteUrl by remember(settings.websiteBaseUrl) { mutableStateOf(settings.websiteBaseUrl) }
    val qualities = listOf("Auto (HD)", "1080p", "720p", "480p")

    val combinedWatched = remember(watchHistory, continueWatching) {
        if (watchHistory.isNotEmpty()) watchHistory
        else continueWatching.map { it.media }
    }
    val movieItems = remember(combinedWatched) { combinedWatched.filter { it.mediaType == MediaType.MOVIE } }
    val seriesItems = remember(combinedWatched) { combinedWatched.filter { it.mediaType == MediaType.TV } }
    val totalMinutes = remember(movieItems, seriesItems) {
        movieItems.sumOf { (it.durationMinutes ?: 110).coerceAtLeast(30) } +
            seriesItems.sumOf { (it.durationMinutes ?: 45).coerceAtLeast(20) }
    }
    val totalHoursText = remember(totalMinutes) {
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        when {
            totalMinutes == 0 -> "0 د"
            m == 0 -> "$h س"
            h == 0 -> "$m د"
            else -> "$h س $m د"
        }
    }
    val topGenre = remember(combinedWatched) {
        combinedWatched.flatMap { it.genres }
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: "—"
    }
    val movieShare = if (combinedWatched.isEmpty()) 0.5f else movieItems.size.toFloat() / combinedWatched.size.toFloat()

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = CinemaCard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CinemaBorder, RoundedCornerShape(16.dp))
                    .testTag("settings_viewing_stats_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BarChart, contentDescription = null, tint = NegmGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إحصائيات المشاهدة", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ViewingStatTile("ساعات المشاهدة", totalHoursText, NegmGold, Modifier.weight(1f))
                        ViewingStatTile("إجمالي المشاهدات", combinedWatched.size.toString(), Color.White, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ViewingStatTile("الأفلام", movieItems.size.toString(), NegmRed, Modifier.weight(1f))
                        ViewingStatTile("المسلسلات", seriesItems.size.toString(), NegmGold, Modifier.weight(1f))
                        ViewingStatTile("قائمتي", watchlistCount.toString(), SuccessGreen, Modifier.weight(1f))
                    }
                    if (combinedWatched.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("الأفلام ${(movieShare * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = NegmRed)
                                Text("المسلسلات ${100 - (movieShare * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = NegmGold)
                            }
                            LinearProgressIndicator(
                                progress = { movieShare },
                                color = NegmRed,
                                trackColor = NegmGold.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                        }
                    }
                    Text(
                        text = if (combinedWatched.isEmpty())
                            "ابدأ مشاهدة الأفلام والمسلسلات ليتم حساب إجمالي ساعاتك وإحصائياتك تلقائياً."
                        else
                            "التصنيف الأكثر مشاهدة: $topGenre • يُحسب التقدير بناءً على مدة كل فيلم أو حلقة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaTextMuted
                    )
                }
            }
        }
        item {
            Surface(
                color = CinemaCard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NegmGold.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                    .testTag("settings_json_backup_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "حفظ واسترجاع السجل والمفضلات (JSON)",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "صدّر قائمة مفضلاتك وسجل المشاهدة كملف JSON محلي على جهازك، واسترجعه في أي وقت أو انقله لموقع الويب بسهولة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaTextSecondary
                    )
                    Button(
                        onClick = {
                            val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                            exportLauncher.launch("negm-movies-backup-$stamp.json")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NegmGold, contentColor = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_export_json_button")
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تصدير النسخة الاحتياطية (JSON)", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_import_json_button")
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("استرجاع من ملف JSON", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            val accent = LocalNegmAccent.current
            Surface(
                color = CinemaCard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accent.primary.copy(alpha = 0.38f), RoundedCornerShape(16.dp))
                    .testTag("settings_theme_switcher_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = accent.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مظهر الألوان السينمائية", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "خصّص لون التوهّج السينمائي في التطبيق فوراً.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaTextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeAccent.entries.forEach { option ->
                            val isSelected = settings.themeAccent.equals(option.id, ignoreCase = true) ||
                                (settings.themeAccent.isBlank() && option == AppThemeAccent.RUBY)
                            Surface(
                                color = if (isSelected) option.primary.copy(alpha = 0.18f) else CinemaBlack,
                                shape = RoundedCornerShape(12.dp),
                                onClick = {
                                    onSaveSettings(settings.copy(themeAccent = option.id))
                                    onShowToast("تم تفعيل مظهر ${option.labelAr}")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) option.primary else CinemaBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .testTag("theme_swatch_${option.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(option.primary)
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.28f),
                                                shape = CircleShape
                                            )
                                    )
                                    Text(
                                        text = option.labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) Color.White else CinemaTextSecondary,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            val isSandbox = settings.sandboxEnabled
            Surface(
                color = CinemaCard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (isSandbox) SuccessGreen.copy(alpha = 0.45f) else WarningAmber.copy(alpha = 0.45f),
                        RoundedCornerShape(16.dp)
                    )
                    .testTag("settings_sandbox_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = if (isSandbox) SuccessGreen else WarningAmber,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "ساندبوكس مانع الإعلانات (وضع Brave)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isSandbox) "مفعّل • حظر صامت للإعلانات والنوافذ" else "متوقف • تحذير قبل فتح أي رابط خارجي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSandbox) SuccessGreen else WarningAmber
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = isSandbox,
                            onCheckedChange = { enabled ->
                                onSaveSettings(settings.copy(sandboxEnabled = enabled, adGuardEnabled = enabled))
                                onShowToast(
                                    if (enabled) "تم تفعيل Sandbox — حماية صامتة على طريقة Brave"
                                    else "تم إيقاف Sandbox — سيظهر تحذير قبل أي رابط خارجي"
                                )
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = SuccessGreen),
                            modifier = Modifier.testTag("settings_sandbox_switch")
                        )
                    }
                    Text(
                        text = "عند التفعيل: تُحظر الإعلانات والنوافذ المنبثقة والتحويلات تلقائياً داخل المشغّل بدون إزعاج. عند الإيقاف: يظهر سؤال تأكيد «هل تريد الانتقال إلى الرابط الخارجي؟» مع خيارَي لا / نعم.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaTextSecondary
                    )
                }
            }
        }
        item {
            Surface(color = CinemaCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الحساب وتسجيل الدخول (اختياري)", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        text = "تسجيل الدخول ليس إجبارياً — يمكنك تصفح ومشاهدة وتحميل الأفلام كضيف بحرية، أو ربط حساب Google اختيارياً للمزامنة السحابية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaTextSecondary
                    )
                    if (isGoogleSignInReady) {
                        OutlinedButton(
                            onClick = {
                                if (profile.isSignedIn) onSignOut()
                                else onShowToast("وضع الضيف مفعّل — يمكنك استخدام التطبيق بالكامل بدون تسجيل دخول")
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(
                                text = if (profile.isSignedIn) "تسجيل الخروج من Google" else "ربط حساب Google (اختياري)",
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(color = CinemaCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = NegmRed)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إعدادات التطبيق و TMDB", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    OutlinedTextField(
                        value = tmdbKey,
                        onValueChange = { tmdbKey = it },
                        label = { Text("TMDB API Key (اختياري لجلب أحدث البيانات الحية)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = siteUrl,
                        onValueChange = { siteUrl = it },
                        label = { Text("رابط الموقع للمشاركة (اتركه فارغاً حالياً)") },
                        placeholder = { Text("https://username.github.io/repo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("جودة الفيديو المفضلة", style = MaterialTheme.typography.labelLarge, color = CinemaTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(qualities) { q ->
                            FilterChip(
                                selected = settings.videoQuality == q,
                                onClick = { onSaveSettings(settings.copy(videoQuality = q)) },
                                label = { Text(q) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NegmRed, selectedLabelColor = Color.White)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("حماية التحويلات الخارجية والإعلانات", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = settings.sandboxEnabled,
                            onCheckedChange = { onSaveSettings(settings.copy(sandboxEnabled = it, adGuardEnabled = it)) },
                            colors = SwitchDefaults.colors(checkedTrackColor = SuccessGreen)
                        )
                    }
                    Button(
                        onClick = { onSaveSettings(settings.copy(tmdbApiKeyOverride = tmdbKey.trim(), websiteBaseUrl = siteUrl.trim())) },
                        colors = ButtonDefaults.buttonColors(containerColor = NegmRed),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("حفظ الإعدادات") }
                }
            }
        }

        item {
            Surface(color = CinemaCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("إدارة البيانات", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    OutlinedButton(onClick = onClearHistory, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("مسح سجل المشاهدة ومتابعة المشاهدة", color = Color.White)
                    }
                    OutlinedButton(onClick = onClearWatchlist, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("إفراغ قائمتي المفضلة", color = Color.White)
                    }
                }
            }
        }

        item {
            Surface(color = CinemaCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("عن المنصة", style = MaterialTheme.typography.titleMedium, color = NegmGold)
                    Text("NEGM MOVIES VIP — شركة النجم للأفلام (Al Najm Films)", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    Text("المدير التنفيذي: محمد أحمد نجم (Mohamed Ahmed Negm)", style = MaterialTheme.typography.bodySmall, color = CinemaTextSecondary)
                    Text("الإصدار: ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall, color = CinemaTextMuted)
                    Text("الخصوصية والشروط: جميع الحقوق محفوظة لأصحاب المحتوى المرخص.", style = MaterialTheme.typography.bodySmall, color = CinemaTextMuted)
                }
            }
        }
    }
}

@Composable
private fun ViewingStatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CinemaBlack,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, CinemaBorder, RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = valueColor, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = CinemaTextMuted)
        }
    }
}

