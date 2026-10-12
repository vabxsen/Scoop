package com.scoop.app.core.media

import com.scoop.app.core.model.DownloadKind
import com.scoop.app.core.network.SecureUrl

/** The Play build accepts a direct media file URL, never a streaming page or playlist. */
object DirectMediaPolicy {
    private val videoExtensions = setOf("mp4", "m4v", "mov", "webm")
    private val audioExtensions = setOf("mp3", "m4a", "aac", "ogg", "opus", "wav", "flac")

    fun kindFor(url: String): DownloadKind? {
        val safe = SecureUrl.parse(url) ?: return null
        val extension = safe.pathSegments.lastOrNull()?.substringAfterLast('.', "")?.lowercase() ?: return null
        return when (extension) {
            in videoExtensions -> DownloadKind.VIDEO
            in audioExtensions -> DownloadKind.AUDIO_ONLY
            else -> null
        }
    }

    fun accepts(url: String, contentType: String?, requestedKind: DownloadKind): Boolean {
        if (kindFor(url) != requestedKind) return false
        val mime = contentType?.substringBefore(';')?.trim()?.lowercase() ?: return false
        return when (requestedKind) {
            DownloadKind.VIDEO -> mime.startsWith("video/")
            DownloadKind.AUDIO_ONLY -> mime.startsWith("audio/")
            DownloadKind.IMAGE -> false
        }
    }
}
