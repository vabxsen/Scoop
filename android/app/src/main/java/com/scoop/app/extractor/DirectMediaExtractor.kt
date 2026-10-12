package com.scoop.app.extractor

import com.scoop.app.core.media.DirectMediaPolicy
import com.scoop.app.core.model.MediaInfo
import com.scoop.app.core.model.PlaylistInfo
import com.scoop.app.core.network.SecureUrl
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Only probes direct media files; it does not extract media from websites. */
class DirectMediaExtractor(client: OkHttpClient) : MediaExtractor {
    private val http = client.newBuilder().callTimeout(20, TimeUnit.SECONDS).build()

    override suspend fun analyze(url: String): Result<MediaInfo> {
        try {
            val kind = DirectMediaPolicy.kindFor(url)
                ?: return Result.failure(IOException("Use a direct HTTPS video or audio file link (.mp4, .mp3, etc.)."))
            val safeUrl = SecureUrl.parse(url) ?: return Result.failure(IOException("Only public HTTPS links are allowed."))
            val inspect: (Response) -> String = { response ->
                if (!response.isSuccessful) throw IOException("Media link failed (HTTP ${response.code}).")
                if (!DirectMediaPolicy.accepts(url, response.header("Content-Type"), kind)) {
                    throw IOException("The link must return a direct video or audio file, not a webpage or stream.")
                }
                safeUrl.pathSegments.lastOrNull()?.take(120).orEmpty().ifBlank { "Media file" }
            }
            val title = http.readImageResponse(Request.Builder().url(safeUrl).head().build()) { response ->
                // Some static file hosts do not implement HEAD; inspect only the GET headers.
                if (response.code == 405 || response.code == 501) null else inspect(response)
            } ?: http.readImageResponse(
                Request.Builder().url(safeUrl).header("Range", "bytes=0-0").build(), inspect
            )
            return Result.success(MediaInfo(sourceUrl = url, title = title, thumbnailUrl = null))
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            return Result.failure(error)
        }
    }

    override suspend fun getPlaylist(url: String): Result<PlaylistInfo> =
        Result.failure(IOException("Play Store builds do not download streaming playlists."))
}
