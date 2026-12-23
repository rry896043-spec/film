package com.example.data.local

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.example.data.model.DownloadStatus
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.OfflineDownload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

/**
 * Fast, device-local offline video downloader storing files strictly inside the app's private
 * external movies directory (never uploaded to Firebase or external cloud storage).
 *
 * Uses 4-connection parallel HTTP Range downloads when supported by the host, with automatic
 * fallback to buffered streaming and system DownloadManager reliability.
 */
class OfflineDownloadManager(private val context: Context) {

    private val downloadManager: DownloadManager?
        get() = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager

    fun offlineDir(): File {
        return File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "negm_offline").apply {
            if (!exists()) mkdirs()
        }
    }

    fun isDirectVideoUrl(rawUrl: String): Boolean {
        val url = rawUrl.trim()
        if (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true)) {
            return false
        }
        val pathOnly = url.substringBefore('?').substringBefore('#').lowercase(Locale.ROOT)
        return pathOnly.endsWith(".mp4") ||
            pathOnly.endsWith(".mkv") ||
            pathOnly.endsWith(".webm") ||
            pathOnly.endsWith(".mov") ||
            pathOnly.endsWith(".m4v")
    }

    fun isDownloadableHttpUrl(rawUrl: String): Boolean {
        val url = rawUrl.trim()
        return url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)
    }

    fun buildDownloadId(media: MediaItem, season: Int, episode: Int): String {
        return if (media.mediaType == MediaType.TV) {
            "tv_${media.id}_s${season}_e${episode}"
        } else {
            "movie_${media.id}"
        }
    }

    fun createPendingEntry(
        media: MediaItem,
        sourceUrl: String,
        season: Int = 1,
        episode: Int = 1
    ): Result<OfflineDownload> {
        val cleanUrl = sourceUrl.trim()
        if (!isDownloadableHttpUrl(cleanUrl)) {
            return Result.failure(IllegalArgumentException("أدخل رابط فيديو مباشر صحيح يبدأ بـ https://"))
        }
        val ext = guessExtension(cleanUrl)
        val safeName = buildDownloadId(media, season, episode)
        val targetFile = File(offlineDir(), "$safeName.$ext")
        return Result.success(
            OfflineDownload(
                id = safeName,
                media = media,
                season = season,
                episode = episode,
                sourceUrl = cleanUrl,
                localPath = targetFile.absolutePath,
                downloadManagerId = -1L,
                status = DownloadStatus.DOWNLOADING,
                progress = 0,
                sizeBytes = 0L,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    /**
     * Downloads video directly to local app storage using 4 parallel Range connections
     * when supported by the server (fast turbo mode), falling back cleanly to 64 KB
     * buffered single-stream download.
     */
    suspend fun downloadFastLocal(
        entry: OfflineDownload,
        onProgress: (progressPct: Int, bytesDone: Long, totalBytes: Long) -> Unit
    ): Result<OfflineDownload> = withContext(Dispatchers.IO) {
        val targetFile = File(entry.localPath)
        val tempFile = File("${entry.localPath}.part")
        runCatching {
            if (tempFile.exists()) tempFile.delete()
            val probe = probeRemoteFile(entry.sourceUrl)
            val total = probe.contentLength

            if (probe.supportsRanges && total > 2L * 1024L * 1024L) {
                downloadParallelRanges(entry.sourceUrl, tempFile, total, threads = 4, onProgress = onProgress)
            } else {
                downloadSingleStream(entry.sourceUrl, tempFile, total, onProgress = onProgress)
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            entry.copy(
                status = DownloadStatus.COMPLETED,
                progress = 100,
                sizeBytes = targetFile.length()
            )
        }
    }

    private data class RemoteProbe(val contentLength: Long, val supportsRanges: Boolean)

    private fun probeRemoteFile(urlString: String): RemoteProbe {
        return try {
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
                connectTimeout = 10_000
                readTimeout = 10_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/124.0 Mobile Safari/537.36")
            }
            conn.connect()
            val len = conn.contentLengthLong
            val acceptRanges = conn.getHeaderField("Accept-Ranges").orEmpty()
            conn.disconnect()
            RemoteProbe(len, acceptRanges.contains("bytes", ignoreCase = true))
        } catch (_: Throwable) {
            RemoteProbe(-1L, false)
        }
    }

    private suspend fun downloadParallelRanges(
        urlString: String,
        target: File,
        totalBytes: Long,
        threads: Int,
        onProgress: (Int, Long, Long) -> Unit
    ) = coroutineScope {
        RandomAccessFile(target, "rw").use { it.setLength(totalBytes) }
        val downloaded = AtomicLong(0L)
        val lastReport = AtomicLong(0L)
        val chunkSize = totalBytes / threads

        val jobs = (0 until threads).map { idx ->
            val start = idx * chunkSize
            val end = if (idx == threads - 1) totalBytes - 1 else (start + chunkSize - 1)
            async(Dispatchers.IO) {
                var attempt = 0
                while (true) {
                    try {
                        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                            connectTimeout = 15_000
                            readTimeout = 20_000
                            instanceFollowRedirects = true
                            setRequestProperty("Range", "bytes=$start-$end")
                            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/124.0 Mobile Safari/537.36")
                        }
                        val buffer = ByteArray(64 * 1024)
                        conn.inputStream.use { input ->
                            RandomAccessFile(target, "rw").use { raf ->
                                raf.seek(start)
                                var read: Int
                                while (input.read(buffer).also { read = it } != -1) {
                                    raf.write(buffer, 0, read)
                                    val done = downloaded.addAndGet(read.toLong())
                                    val now = System.currentTimeMillis()
                                    if (now - lastReport.get() >= 350L || done >= totalBytes) {
                                        lastReport.set(now)
                                        val pct = ((done * 100L) / totalBytes).toInt().coerceIn(0, 99)
                                        onProgress(pct, done, totalBytes)
                                    }
                                }
                            }
                        }
                        conn.disconnect()
                        break
                    } catch (e: Throwable) {
                        attempt++
                        if (attempt >= 3) throw e
                    }
                }
            }
        }
        jobs.awaitAll()
        onProgress(100, totalBytes, totalBytes)
    }

    private fun downloadSingleStream(
        urlString: String,
        target: File,
        knownTotal: Long,
        onProgress: (Int, Long, Long) -> Unit
    ) {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 25_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/124.0 Mobile Safari/537.36")
        }
        val total = if (conn.contentLengthLong > 0L) conn.contentLengthLong else knownTotal
        var downloaded = 0L
        var lastReport = 0L
        val buffer = ByteArray(64 * 1024)
        BufferedInputStream(conn.inputStream, buffer.size).use { input ->
            FileOutputStream(target).use { output ->
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    output.write(buffer, 0, read)
                    downloaded += read
                    val now = System.currentTimeMillis()
                    if (now - lastReport >= 350L) {
                        lastReport = now
                        val pct = if (total > 0L) ((downloaded * 100L) / total).toInt().coerceIn(0, 99) else 0
                        onProgress(pct, downloaded, total.coerceAtLeast(downloaded))
                    }
                }
                output.flush()
            }
        }
        conn.disconnect()
        onProgress(100, downloaded, downloaded)
    }

    fun enqueueSystemDownloadFallback(entry: OfflineDownload): Result<OfflineDownload> {
        val dm = downloadManager
            ?: return Result.failure(IllegalStateException("خدمة التحميل غير متاحة على هذا الجهاز"))
        return runCatching {
            val targetFile = File(entry.localPath)
            if (targetFile.exists()) targetFile.delete()
            val displayTitle = if (entry.media.mediaType == MediaType.TV) {
                "${entry.media.title} - م${entry.season} ح${entry.episode}"
            } else {
                entry.media.title
            }
            val request = DownloadManager.Request(Uri.parse(entry.sourceUrl)).apply {
                setTitle(displayTitle)
                setDescription("جاري التحميل للمشاهدة بدون إنترنت — NEGM MOVIES")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
                setDestinationUri(Uri.fromFile(targetFile))
            }
            entry.copy(downloadManagerId = dm.enqueue(request), status = DownloadStatus.DOWNLOADING)
        }
    }

    fun syncStatuses(current: List<OfflineDownload>): List<OfflineDownload> {
        val dm = downloadManager ?: return current
        return current.map { entry ->
            val file = File(entry.localPath)
            if (entry.status == DownloadStatus.COMPLETED && file.exists() && file.length() > 0L) {
                return@map entry
            }
            if (entry.downloadManagerId <= 0L) {
                return@map if (file.exists() && file.length() > 0L) {
                    entry.copy(status = DownloadStatus.COMPLETED, progress = 100, sizeBytes = file.length())
                } else {
                    entry
                }
            }
            val query = DownloadManager.Query().setFilterById(entry.downloadManagerId)
            val cursor = runCatching { dm.query(query) }.getOrNull() ?: return@map entry
            cursor.use { c ->
                if (!c.moveToFirst()) {
                    return@map if (file.exists() && file.length() > 0L) {
                        entry.copy(status = DownloadStatus.COMPLETED, progress = 100, sizeBytes = file.length())
                    } else {
                        entry.copy(status = DownloadStatus.FAILED)
                    }
                }
                val statusCol = c.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val downloadedCol = c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val totalCol = c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val dmStatus = if (statusCol >= 0) c.getInt(statusCol) else DownloadManager.STATUS_FAILED
                val downloaded = if (downloadedCol >= 0) c.getLong(downloadedCol).coerceAtLeast(0L) else 0L
                val total = if (totalCol >= 0) c.getLong(totalCol).coerceAtLeast(0L) else 0L
                val pct = if (total > 0L) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else entry.progress
                when (dmStatus) {
                    DownloadManager.STATUS_SUCCESSFUL -> entry.copy(
                        status = DownloadStatus.COMPLETED,
                        progress = 100,
                        sizeBytes = if (file.exists()) file.length() else total.coerceAtLeast(downloaded)
                    )
                    DownloadManager.STATUS_FAILED -> entry.copy(status = DownloadStatus.FAILED, progress = pct)
                    else -> entry.copy(
                        status = DownloadStatus.DOWNLOADING,
                        progress = pct,
                        sizeBytes = if (total > 0L) total else downloaded
                    )
                }
            }
        }
    }

    fun deleteDownload(entry: OfflineDownload) {
        if (entry.downloadManagerId > 0L) {
            runCatching { downloadManager?.remove(entry.downloadManagerId) }
        }
        runCatching {
            val file = File(entry.localPath)
            if (file.exists()) file.delete()
            val part = File("${entry.localPath}.part")
            if (part.exists()) part.delete()
        }
    }

    private fun guessExtension(url: String): String {
        val clean = url.substringBefore('?').substringBefore('#').lowercase(Locale.ROOT)
        return when {
            clean.endsWith(".mkv") -> "mkv"
            clean.endsWith(".webm") -> "webm"
            clean.endsWith(".mov") -> "mov"
            clean.endsWith(".m4v") -> "m4v"
            else -> "mp4"
        }
    }
}
