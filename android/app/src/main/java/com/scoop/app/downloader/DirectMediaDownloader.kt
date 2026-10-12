package com.scoop.app.downloader

import android.content.Context
import com.scoop.app.core.media.DirectMediaPolicy
import com.scoop.app.core.model.DownloadTask
import com.scoop.app.core.network.SecureUrl
import com.scoop.app.extractor.readImageResponse
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Saves verified direct files in the Play build without invoking yt-dlp. */
class DirectMediaDownloader(private val context: Context, client: OkHttpClient) {
    private val http = client.newBuilder().readTimeout(30, TimeUnit.SECONDS).build()

    suspend fun download(task: DownloadTask, onProgress: (Float) -> Unit): String {
        val safeUrl = SecureUrl.parse(task.request.url) ?: throw IOException("Only public HTTPS links are allowed.")
        if (DirectMediaPolicy.kindFor(task.request.url) != task.request.kind) {
            throw IOException("Use a direct HTTPS video or audio file link.")
        }
        val temporary = DownloadPaths.tempWorkspace(context, task.id)
        val jobContext = currentCoroutineContext()
        try {
            return http.readImageResponse(Request.Builder().url(safeUrl).build()) { response ->
                if (!response.isSuccessful) throw IOException("Media download failed (HTTP ${response.code}).")
                val mime = response.header("Content-Type")
                if (!DirectMediaPolicy.accepts(task.request.url, mime, task.request.kind)) {
                    throw IOException("The link returned a webpage or stream instead of a direct media file.")
                }
                val body = response.body
                val length = body.contentLength()
                if (length > MAX_BYTES) throw IOException("Media file exceeds the 2 GB download limit.")
                val filename = safeUrl.pathSegments.last().replace(Regex("[\\p{Cntrl}\\\\/:*?\"<>|]"), "_")
                    .trim().trim('.').take(120).ifBlank { "Media" }
                val file = File(temporary, filename)
                var downloaded = 0L
                var lastPercent = -2
                body.byteStream().use { source -> file.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        jobContext.ensureActive()
                        val count = source.read(buffer)
                        if (count == -1) break
                        downloaded += count
                        if (downloaded > MAX_BYTES) throw IOException("Media file exceeds the 2 GB download limit.")
                        output.write(buffer, 0, count)
                        val percent = if (length > 0) ((downloaded * 100 / length).coerceAtMost(99)).toInt() else -1
                        if (percent != lastPercent) {
                            lastPercent = percent
                            onProgress(if (percent < 0) -1f else percent / 100f)
                        }
                    }
                } }
                if (downloaded == 0L || (length >= 0 && downloaded != length)) {
                    throw IOException("The media download was interrupted. Please retry.")
                }
                jobContext.ensureActive()
                DownloadPaths.saveToCustomFolder(context, file, file.name, mime)
                    ?: DownloadPaths.publishToMediaStore(context, task.request.kind, file, file.name, mime)
                    ?: DownloadPaths.moveWithDedup(file, DownloadPaths.outputDir(context, task.request.kind), file.name).absolutePath
            }
        } finally {
            DownloadPaths.clearTempWorkspace(context, task.id)
        }
    }

    companion object { private const val MAX_BYTES = 2L * 1024 * 1024 * 1024 }
}
