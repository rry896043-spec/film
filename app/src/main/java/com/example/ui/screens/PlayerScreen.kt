package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Rational
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import com.example.data.model.DownloadStatus
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.MediaVideo
import com.example.data.model.OfflineDownload
import com.example.data.model.PlaybackOptions
import com.example.data.model.StreamingServer
import com.example.ui.PlayerSession
import com.example.ui.components.AnimatedDownloadProgressRing
import com.example.ui.components.OfflineDownloadDialog
import com.example.ui.components.PlaybackOptionsDialog
import com.example.ui.components.TrailerViewerDialog
import com.example.ui.components.TrailersClipsStrip
import com.example.ui.components.VerifiedPublisherCard
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaElevated
import com.example.ui.theme.CinemaTextMuted
import com.example.ui.theme.CinemaTextSecondary
import com.example.ui.theme.LocalNegmAccent
import com.example.ui.theme.NegmGold
import com.example.ui.theme.NegmRed
import com.example.ui.theme.NegmVermilion
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.io.File
import java.util.Locale

private val TRUSTED_PLAYER_HOSTS = listOf(
    "vidsrc", "vidplay", "cloudnestra", "megacloud", "rabbitstream",
    "filemoon", "streamwish", "multiembed", "superembed", "streamingnow",
    "2embed", "autoembed", "vsrc", "rcp", "prorcp", "tmdb", "themoviedb",
    "vidlink", "videostr", "embed", "dokicloud", "vizcloud", "mcloud",
    "streamtape", "dood", "mixdrop", "jwplatform", "cloudflare", "gstatic",
    "googleapis", "negm-movies.local"
)

private fun isDirectVideoResource(url: String): Boolean {
    val clean = url.substringBefore('?').substringBefore('#').lowercase(Locale.ROOT)
    return clean.endsWith(".mp4") || clean.endsWith(".mkv") || clean.endsWith(".webm") || clean.endsWith(".m4v")
}

private fun parseSpeedFactor(speedLabel: String): Float {
    return speedLabel.trim().removeSuffix("x").toFloatOrNull()?.coerceIn(0.5f, 2.0f) ?: 1.0f
}

/**
 * Wraps the embed host inside a clean full-bleed HTML <iframe> bridge so Android WebView
 * mirrors real website embedding behavior (fixing hosts that require window.self !== window.top).
 */
private fun buildIframeBridgeHtml(embedUrl: String, title: String): String {
    val safeUrl = embedUrl
        .replace("&", "&amp;")
        .replace("\"", "&quot;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
    val safeTitle = title
        .replace("&", "&amp;")
        .replace("\"", "&quot;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
    return """
        <!DOCTYPE html>
        <html lang="ar">
        <head>
          <meta charset="UTF-8" />
          <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no" />
          <meta name="referrer" content="origin" />
          <title>$safeTitle</title>
          <style>
            * { box-sizing: border-box; margin: 0; padding: 0; }
            html, body { width: 100%; height: 100%; background: #000; overflow: hidden; }
            iframe {
              position: fixed;
              inset: 0;
              width: 100%;
              height: 100%;
              border: 0;
              background: #000;
            }
          </style>
        </head>
        <body>
          <iframe
            id="negmBridgeFrame"
            src="$safeUrl"
            title="$safeTitle"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
            allowfullscreen
            webkitallowfullscreen
            mozallowfullscreen
            referrerpolicy="origin">
          </iframe>
          <script>
            window.NegmBridge = {
              reload: function() {
                var f = document.getElementById('negmBridgeFrame');
                if (f) f.src = f.src;
              }
            };
          </script>
        </body>
        </html>
    """.trimIndent()
}

private val BRAVE_SANDBOX_SHIELD_JS = """
  (function() {
    try {
      if (window.__negmSandboxActive) return;
      window.__negmSandboxActive = true;
      window.open = function() { return null; };
      var adSelectors = [
        '[id*="popunder"]', '[class*="popunder"]',
        '[id*="ad-overlay"]', '[class*="ad-overlay"]',
        '[id*="popup-ad"]', '[class*="popup-ad"]',
        'a[target="_blank"][style*="fixed"]'
      ];
      var sweep = function() {
        try {
          adSelectors.forEach(function(sel) {
            document.querySelectorAll(sel).forEach(function(el) {
              if (!el.querySelector('video, iframe[src*="vidsrc"], iframe[src*="vidlink"], iframe[src*="multiembed"], iframe[src*="autoembed"], iframe[src*="2embed"]')) {
                el.remove();
              }
            });
          });
        } catch (e) {}
      };
      sweep();
      setInterval(sweep, 2200);
    } catch (e) {}
  })();
""".trimIndent()

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlayerScreen(
    session: PlayerSession,
    adGuardEnabled: Boolean,
    sandboxEnabled: Boolean = true,
    catalogCount: Int = 40,
    isFollowingPublisher: Boolean = false,
    onToggleFollowPublisher: () -> Unit = {},
    isInPipMode: Boolean = false,
    playbackOptions: PlaybackOptions = PlaybackOptions(),
    existingDownload: OfflineDownload? = null,
    onUpdatePlaybackOptions: (PlaybackOptions) -> Unit = {},
    onStartOfflineDownload: (MediaItem, Int, Int, String) -> Unit = { _, _, _, _ -> },
    onPlayOfflineDownload: (OfflineDownload) -> Unit = {},
    onDeleteOfflineDownload: (OfflineDownload) -> Unit = {},
    onSwitchServer: (StreamingServer) -> Unit,
    onClose: (watchedEnough: Boolean) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val accent = LocalNegmAccent.current

    val localFileExists = remember(session.localFilePath) {
        val p = session.localFilePath
        !p.isNullOrBlank() && File(p).exists() && File(p).length() > 0L
    }

    var isLoading by remember(session.server, session.season, session.episode, localFileExists) {
        mutableStateOf(!localFileExists)
    }
    var hasError by remember(session.server, session.season, session.episode, localFileExists) {
        mutableStateOf(false)
    }
    var diagnosticStatus by remember(session.server, session.season, session.episode, localFileExists) {
        mutableStateOf<String?>(null)
    }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var useIframeBridge by remember { mutableStateOf(true) }
    var isFullscreen by remember { mutableStateOf(false) }
    var showOverlayToolbar by remember { mutableStateOf(true) }
    var showCastDialog by remember { mutableStateOf(false) }
    var showPlaybackOptions by remember { mutableStateOf(false) }
    var showDownloadDialog by remember { mutableStateOf(false) }
    var activeVideo by remember { mutableStateOf<MediaVideo?>(null) }
    var detectedDirectUrl by remember(session.media.id, session.season, session.episode) {
        mutableStateOf(session.media.directVideoUrl)
    }
    var pendingExternalUrl by remember { mutableStateOf<String?>(null) }
    var blockedAdsCount by remember(session.server, session.media.id) { mutableIntStateOf(0) }
    var customView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    val triggerPictureInPicture: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && activity != null) {
            runCatching {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .build()
                activity.enterPictureInPictureMode(params)
            }.onFailure {
                Toast.makeText(context, "وضع صورة داخل صورة غير مدعوم على هذا الجهاز", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "يتطلب وضع صورة داخل صورة نظام Android 8 أو أحدث", Toast.LENGTH_SHORT).show()
        }
    }

    val embedUrl = remember(session.media.id, session.media.mediaType, session.season, session.episode, session.server) {
        session.server.buildEmbedUrl(
            tmdbId = session.media.id,
            mediaType = session.media.mediaType,
            season = session.season,
            episode = session.episode
        )
    }

    val exitWithOrientationReset: () -> Unit = {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        val watchedMs = System.currentTimeMillis() - session.openedAtMillis
        onClose(watchedMs >= 3000L)
    }

    BackHandler {
        when {
            customView != null -> {
                customViewCallback?.onCustomViewHidden()
                customView = null
                isFullscreen = false
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            activeVideo != null -> activeVideo = null
            showCastDialog -> showCastDialog = false
            showDownloadDialog -> showDownloadDialog = false
            showPlaybackOptions -> showPlaybackOptions = false
            pendingExternalUrl != null -> pendingExternalUrl = null
            isFullscreen -> {
                isFullscreen = false
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            else -> exitWithOrientationReset()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .then(if (isInPipMode) Modifier else Modifier.statusBarsPadding())
            .testTag("player_screen")
    ) {
        if (!isInPipMode && !isFullscreen && customView == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = exitWithOrientationReset,
                    modifier = Modifier.testTag("player_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.media.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val modePart = if (localFileExists) {
                        "تشغيل بدون إنترنت"
                    } else if (session.media.mediaType == MediaType.TV) {
                        "الموسم ${session.season} • الحلقة ${session.episode} • ${session.server.labelAr}"
                    } else {
                        "${session.media.year} • ${session.server.labelAr}"
                    }
                    // Isolate LTR quality badge so RTL text never scrambles
                    Text(
                        text = "$modePart • \u2066${playbackOptions.quality}\u2069",
                        style = MaterialTheme.typography.bodySmall,
                        color = NegmGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { showPlaybackOptions = true },
                    modifier = Modifier.testTag("player_more_options_button")
                ) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "الجودة والسرعة والدبلجة والتحميل", tint = Color.White)
                }
                if (!localFileExists) {
                    IconButton(onClick = { reloadNonce++ }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "إعادة تحميل", tint = Color.White)
                    }
                }
                IconButton(
                    onClick = {
                        isFullscreen = !isFullscreen
                        activity?.requestedOrientation = if (isFullscreen) {
                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        } else {
                            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        }
                    }
                ) {
                    Icon(
                        if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                        contentDescription = "ملء الشاشة",
                        tint = Color.White
                    )
                }
            }
        }

        // Video Player Surface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isInPipMode || isFullscreen || customView != null) Modifier.weight(1f)
                    else Modifier.aspectRatio(16f / 9f)
                )
                .background(Color.Black)
        ) {
            if (localFileExists && session.localFilePath != null) {
                val speedFactor = remember(playbackOptions.speed) { parseSpeedFactor(playbackOptions.speed) }
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            val controller = MediaController(ctx)
                            controller.setAnchorView(this)
                            setMediaController(controller)
                            setVideoURI(Uri.fromFile(File(session.localFilePath)))
                            setOnPreparedListener { mp ->
                                isLoading = false
                                hasError = false
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                    runCatching {
                                        mp.playbackParams = PlaybackParams().setSpeed(speedFactor)
                                    }
                                }
                                start()
                            }
                            setOnErrorListener { _, _, _ ->
                                isLoading = false
                                hasError = true
                                true
                            }
                        }
                    },
                    update = { videoView ->
                        videoView.tag = speedFactor
                    },
                    onRelease = { videoView ->
                        runCatching { videoView.stopPlayback() }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else if (customView != null) {
                AndroidView(
                    factory = { ctx ->
                        FrameLayout(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            (customView?.parent as? ViewGroup)?.removeView(customView)
                            addView(customView)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            setBackgroundColor(android.graphics.Color.BLACK)
                            setLayerType(View.LAYER_TYPE_HARDWARE, null)

                            val cookieManager = CookieManager.getInstance()
                            cookieManager.setAcceptCookie(true)
                            cookieManager.setAcceptThirdPartyCookies(this, true)

                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                allowContentAccess = true
                                allowFileAccess = false
                                mediaPlaybackRequiresUserGesture = false
                                loadWithOverviewMode = true
                                useWideViewPort = true
                                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                cacheMode = WebSettings.LOAD_DEFAULT
                                loadsImagesAutomatically = true
                                setSupportMultipleWindows(false)
                                javaScriptCanOpenWindowsAutomatically = false
                                // Use standard Chrome Mobile UA without "; wv" marker so embed players load cleanly
                                userAgentString = userAgentString
                                    .replace("; wv", "")
                                    .replace(Regex("Version/\\d+\\.\\d+\\s*"), "")
                            }

                            setDownloadListener { url, _, _, _, _ ->
                                if (url.startsWith("http://", true) || url.startsWith("https://", true)) {
                                    detectedDirectUrl = url
                                    showDownloadDialog = true
                                }
                            }

                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    isLoading = true
                                    hasError = false
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                    if (sandboxEnabled) {
                                        view?.evaluateJavascript(BRAVE_SANDBOX_SHIELD_JS, null)
                                    }
                                }

                                override fun onLoadResource(view: WebView?, url: String?) {
                                    if (url != null && isDirectVideoResource(url)) {
                                        detectedDirectUrl = url
                                    }
                                    super.onLoadResource(view, url)
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        isLoading = false
                                        hasError = true
                                        diagnosticStatus = error?.description?.toString()
                                    }
                                }

                                override fun onReceivedHttpError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    errorResponse: WebResourceResponse?
                                ) {
                                    val code = errorResponse?.statusCode ?: return
                                    if (code >= 400 && (request?.isForMainFrame == true || request?.url?.host?.contains(session.server.origin.removePrefix("https://")) == true)) {
                                        diagnosticStatus = "HTTP $code — قد يكون السيرفر محجوباً داخل WebView"
                                    }
                                }

                                override fun onRenderProcessGone(
                                    view: WebView?,
                                    detail: RenderProcessGoneDetail?
                                ): Boolean {
                                    isLoading = false
                                    hasError = true
                                    return true
                                }

                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val target = request?.url ?: return false
                                    if (target.scheme != "http" && target.scheme != "https") {
                                        return true
                                    }
                                    // Always allow embedded video iframes & CDN sub-frames inside the player
                                    if (!request.isForMainFrame) {
                                        return false
                                    }
                                    val host = target.host?.lowercase(Locale.ROOT).orEmpty()
                                    val isTrusted = session.server.allowedHosts.any {
                                        host == it || host.endsWith(".$it")
                                    } || TRUSTED_PLAYER_HOSTS.any { host.contains(it) }

                                    if (!isTrusted) {
                                        if (sandboxEnabled) {
                                            blockedAdsCount++
                                            return true
                                        } else {
                                            pendingExternalUrl = target.toString()
                                            return true
                                        }
                                    }
                                    return false
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onCreateWindow(
                                    view: WebView?,
                                    isDialog: Boolean,
                                    isUserGesture: Boolean,
                                    resultMsg: android.os.Message?
                                ): Boolean {
                                    if (sandboxEnabled) {
                                        blockedAdsCount++
                                        return false
                                    }
                                    val hitUrl = view?.hitTestResult?.extra
                                    if (!hitUrl.isNullOrBlank() && (hitUrl.startsWith("http://") || hitUrl.startsWith("https://"))) {
                                        pendingExternalUrl = hitUrl
                                    }
                                    return false
                                }

                                override fun onPermissionRequest(request: PermissionRequest?) {
                                    val allowed = request?.resources
                                        ?.filter { it == PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID }
                                        ?.toTypedArray()
                                    if (!allowed.isNullOrEmpty()) {
                                        request.grant(allowed)
                                    } else {
                                        request?.deny()
                                    }
                                }

                                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                    customView = view
                                    customViewCallback = callback
                                    isFullscreen = true
                                    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                }

                                override fun onHideCustomView() {
                                    customView = null
                                    customViewCallback?.onCustomViewHidden()
                                    customViewCallback = null
                                    isFullscreen = false
                                    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                }
                            }
                        }
                    },
                    update = { webView ->
                        val modeKey = if (useIframeBridge) "bridge" else "direct"
                        val newKey = "$embedUrl#$modeKey#$reloadNonce"
                        val currentTag = webView.tag as? String
                        if (currentTag != newKey) {
                            webView.tag = newKey
                            isLoading = true
                            hasError = false
                            diagnosticStatus = null
                            if (useIframeBridge) {
                                val html = buildIframeBridgeHtml(embedUrl, session.media.title)
                                webView.loadDataWithBaseURL(
                                    "${session.server.origin}/",
                                    html,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            } else {
                                val headers = mapOf(
                                    "Referer" to "${session.server.origin}/",
                                    "Origin" to session.server.origin
                                )
                                webView.loadUrl(embedUrl, headers)
                            }
                        }
                    },
                    onRelease = { webView ->
                        webView.stopLoading()
                        webView.destroy()
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (isLoading && !hasError) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = NegmRed)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (localFileExists) "جاري تشغيل الملف المحفوظ..." else "جاري الاتصال بـ ${session.server.labelAr}...",
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            if (hasError) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CinemaBlack)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (localFileExists) "تعذر تشغيل الملف المحلي" else "تعذر تحميل السيرفر الحالي",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (localFileExists) "يمكنك حذف الملف وإعادة تحميله" else "جرّب سيرفر آخر أو افتح الرابط في المتصفح",
                            style = MaterialTheme.typography.bodySmall,
                            color = CinemaTextMuted,
                            textAlign = TextAlign.Center
                        )
                        if (!localFileExists) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { reloadNonce++ },
                                    colors = ButtonDefaults.buttonColors(containerColor = NegmRed)
                                ) {
                                    Text("إعادة المحاولة")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val next = StreamingServer.entries[(session.server.ordinal + 1) % StreamingServer.entries.size]
                                        onSwitchServer(next)
                                    }
                                ) {
                                    Text("سيرفر بديل", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Custom Floating Video Player Overlay Toolbar (PiP + Cast + Chrome + Reload + Fullscreen)
            if (!isInPipMode) {
                if (showOverlayToolbar) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.68f),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                            .testTag("player_overlay_toolbar")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(0.dp),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            IconButton(
                                onClick = triggerPictureInPicture,
                                modifier = Modifier.testTag("player_overlay_pip_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureInPictureAlt,
                                    contentDescription = "وضع صورة داخل صورة",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { showCastDialog = true },
                                modifier = Modifier.testTag("player_overlay_cast_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cast,
                                    contentDescription = "البث إلى التلفاز",
                                    tint = NegmGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (!localFileExists) {
                                IconButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(embedUrl)))
                                        }
                                    },
                                    modifier = Modifier.testTag("player_overlay_chrome_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = "تشغيل في المتصفح",
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { reloadNonce++ },
                                    modifier = Modifier.testTag("player_overlay_reload_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "إعادة تحميل",
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    isFullscreen = !isFullscreen
                                    activity?.requestedOrientation = if (isFullscreen) {
                                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                    } else {
                                        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                    }
                                },
                                modifier = Modifier.testTag("player_overlay_fullscreen_button")
                            ) {
                                Icon(
                                    imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                    contentDescription = "ملء الشاشة",
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            IconButton(
                                onClick = { showOverlayToolbar = false },
                                modifier = Modifier.testTag("player_overlay_hide_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "إخفاء شريط الأدوات",
                                    tint = CinemaTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        color = Color.Black.copy(alpha = 0.62f),
                        shape = CircleShape,
                        onClick = { showOverlayToolbar = true },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(48.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                            .testTag("player_overlay_show_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "إظهار شريط أدوات المشغل",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Live HTTP diagnostic pill when an embed host returns 4xx/5xx inside WebView
                if (diagnosticStatus != null && !localFileExists && !hasError) {
                    Surface(
                        color = NegmRed.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .fillMaxWidth()
                            .testTag("player_diagnostic_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = diagnosticStatus.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "سيرفر تالي",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = NegmGold,
                                modifier = Modifier
                                    .clickable {
                                        val next = StreamingServer.entries[(session.server.ordinal + 1) % StreamingServer.entries.size]
                                        onSwitchServer(next)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Controls below player
        if (!isInPipMode && !isFullscreen && customView == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                if (localFileExists) {
                    Surface(
                        color = Color(0xFF102414),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF4CAF50).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = Color(0xFF4CAF50))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "يتم التشغيل الآن من ذاكرة الجهاز بدون إنترنت",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                } else {
                    // Bridge vs Direct Mode toggle row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = useIframeBridge,
                            onClick = { useIframeBridge = true },
                            leadingIcon = {
                                Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("جسر الويب (موصى به)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NegmGold,
                                selectedLabelColor = Color.Black,
                                selectedLeadingIconColor = Color.Black
                            ),
                            modifier = Modifier.testTag("player_mode_bridge")
                        )
                        FilterChip(
                            selected = !useIframeBridge,
                            onClick = { useIframeBridge = false },
                            leadingIcon = {
                                Icon(Icons.Rounded.Dns, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("مشغل مباشر") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NegmRed,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            modifier = Modifier.testTag("player_mode_direct")
                        )
                    }

                    // Brave-style Sandbox live status pill
                    Surface(
                        color = if (sandboxEnabled) Color(0xFF0E2618) else Color(0xFF2B1F0A),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (sandboxEnabled) SuccessGreen.copy(alpha = 0.5f) else WarningAmber.copy(alpha = 0.5f),
                                RoundedCornerShape(10.dp)
                            )
                            .testTag("player_sandbox_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = if (sandboxEnabled) SuccessGreen else WarningAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (sandboxEnabled) {
                                    "Sandbox مفعّل (وضع Brave) • حظر $blockedAdsCount إعلان/نافذة"
                                } else {
                                    "Sandbox متوقف • سيظهر تحذير قبل فتح أي رابط خارجي"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Trailers / Official Clips strip right above servers
                    if (session.videos.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        TrailersClipsStrip(
                            videos = session.videos,
                            onSelectVideo = { activeVideo = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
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
                            val isSelected = session.server == server
                            Surface(
                                color = if (isSelected) accent.primary.copy(alpha = 0.22f) else CinemaCard,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .width(152.dp)
                                    .border(
                                        width = if (isSelected) 1.6.dp else 1.dp,
                                        color = if (isSelected) accent.vermilion else CinemaBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onSwitchServer(server) }
                                    .testTag("player_server_${server.id}")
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

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(embedUrl)))
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("player_open_browser_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = NegmGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إذا ظهرت شاشة سوداء — جرّب سيرفر آخر أو افتح في المتصفح", color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    // Official Verified NEGM FILM Publisher Card below servers
                    VerifiedPublisherCard(
                        catalogCount = catalogCount,
                        isFollowing = isFollowingPublisher,
                        onToggleFollow = onToggleFollowPublisher
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Playback options & Download quick card
                Surface(
                    color = CinemaCard,
                    shape = RoundedCornerShape(12.dp),
                    onClick = { showPlaybackOptions = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CinemaBorder, RoundedCornerShape(12.dp))
                        .testTag("player_options_summary_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الجودة والسرعة والدبلجة والتحميل (⋮)",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            Text(
                                text = "\u2066${playbackOptions.quality}\u2069 • \u2066${playbackOptions.speed}\u2069 • ${playbackOptions.audioDub}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NegmGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            Icons.Rounded.MoreVert,
                            contentDescription = "تعديل إعدادات العرض",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showDownloadDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .border(1.dp, NegmGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .testTag("player_download_offline_button")
                ) {
                    if (existingDownload?.status == DownloadStatus.DOWNLOADING) {
                        AnimatedDownloadProgressRing(
                            progress = existingDownload.progress,
                            size = 32.dp,
                            strokeWidth = 3.dp
                        )
                    } else {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = NegmGold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (existingDownload?.status) {
                            DownloadStatus.COMPLETED -> "محفوظ بدون إنترنت — تشغيل / إدارة"
                            DownloadStatus.DOWNLOADING -> "جاري التحميل بدون نت (${existingDownload.progress}%)"
                            else -> "تحميل للمشاهدة بدون نت"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = CinemaCard,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CinemaBorder, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (sandboxEnabled) SuccessGreen else WarningAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (sandboxEnabled) {
                                "Sandbox (وضع Brave) مفعّل — يحظر الإعلانات والنوافذ المنبثقة والتحويلات تلقائياً."
                            } else {
                                "Sandbox متوقف — يظهر تحذير «هل تريد الانتقال إلى الرابط الخارجي؟» قبل مغادرة المشغّل."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CinemaTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        onClose(true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NegmRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("finish_watching_button")
                ) {
                    Text("إنهاء المشاهدة والعودة", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // External redirect confirmation dialog (shown when Sandbox is OFF)
    pendingExternalUrl?.let { externalUrl ->
        val hostLabel = remember(externalUrl) {
            runCatching { Uri.parse(externalUrl).host }.getOrNull().orEmpty().ifBlank { externalUrl.take(48) }
        }
        Dialog(onDismissRequest = { pendingExternalUrl = null }) {
            Surface(
                color = CinemaCard,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, WarningAmber.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .testTag("external_redirect_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("هل تريد الانتقال إلى الرابط الخارجي؟", style = MaterialTheme.typography.titleMedium, color = Color.White, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = CinemaBlack,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = hostLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = NegmGold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "حاول المشغّل تحويلك إلى موقع آخر خارج السيرفر. يمكنك البقاء هنا أو المتابعة إلى الموقع.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaTextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { pendingExternalUrl = null },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("external_redirect_no")
                        ) {
                            Text("لا", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                pendingExternalUrl = null
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(externalUrl)))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent.primary, contentColor = accent.onPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("external_redirect_yes")
                        ) {
                            Text("نعم", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showCastDialog) {
        Dialog(onDismissRequest = { showCastDialog = false }) {
            Surface(
                color = CinemaCard,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NegmGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .testTag("player_cast_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cast,
                        contentDescription = null,
                        tint = NegmGold,
                        modifier = Modifier.size(38.dp)
                    )
                    Text("البث إلى التلفاز / الشاشة", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        text = "يمكنك عكس شاشة الهاتف على التلفاز عبر إعدادات البث، أو فتح الرابط داخل Chrome لدعم البث المباشر (Cast) وتجاوز قيود المشغل الداخلي.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinemaTextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            showCastDialog = false
                            val openedCast = runCatching {
                                context.startActivity(Intent(Settings.ACTION_CAST_SETTINGS))
                                true
                            }.getOrElse {
                                runCatching {
                                    context.startActivity(Intent("android.settings.WIFI_DISPLAY_SETTINGS"))
                                    true
                                }.getOrDefault(false)
                            }
                            if (!openedCast) {
                                Toast.makeText(context, "إعدادات البث غير متوفرة على هذا الجهاز", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NegmRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("cast_system_settings_button")
                    ) {
                        Text("فتح إعدادات البث اللاسلكي", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            showCastDialog = false
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(embedUrl)))
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("cast_open_chrome_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = NegmGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تشغيل في Chrome (يدعم البث)", color = Color.White)
                    }
                    OutlinedButton(
                        onClick = { showCastDialog = false },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("إغلاق", color = CinemaTextSecondary)
                    }
                }
            }
        }
    }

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
            media = session.media,
            detectedDirectUrl = detectedDirectUrl,
            existingDownload = existingDownload,
            onStartDownload = { url ->
                onStartOfflineDownload(session.media, session.season, session.episode, url)
            },
            onPlayOffline = onPlayOfflineDownload,
            onDeleteDownload = onDeleteOfflineDownload,
            onDismiss = { showDownloadDialog = false }
        )
    }

    activeVideo?.let { video ->
        TrailerViewerDialog(
            video = video,
            onDismiss = { activeVideo = null }
        )
    }
}
