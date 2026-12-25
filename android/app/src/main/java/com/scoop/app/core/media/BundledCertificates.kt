package com.scoop.app.core.media

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.io.InputStream
import java.util.zip.ZipInputStream

/**
 * Replaces the certificate authorities shipped inside youtubedl-android's Python package, which
 * can lag behind security removals, with the pinned certifi list from the gallery runtime. Both
 * yt-dlp and gallery-dl are pointed at this file through SSL_CERT_FILE.
 */
internal object BundledCertificates {
    private const val ENTRY = "certifi/cacert.pem"

    /** Must run after YoutubeDL.init(), which unpacks (and on upgrades re-unpacks) the old file. */
    fun install(context: Context) {
        install(File(context.noBackupFilesDir, "youtubedl-android/packages/python/usr/etc/tls/cert.pem")) {
            context.assets.open("gallery/runtime.zip")
        }
    }

    internal fun install(destination: File, runtime: () -> InputStream) {
        val certificates = readCertificates(runtime())
        val target = AtomicFile(destination)
        val installed = runCatching { target.readFully() }.getOrNull()
        if (installed != null && installed.contentEquals(certificates)) return
        val output = target.startWrite()
        try {
            output.write(certificates)
            target.finishWrite(output)
        } catch (error: Throwable) {
            target.failWrite(output)
            throw error
        }
    }

    internal fun readCertificates(runtime: InputStream): ByteArray =
        ZipInputStream(runtime).use { zip ->
            generateSequence { zip.nextEntry }.firstOrNull { it.name == ENTRY }
                ?: error("Bundled certificates are missing")
            zip.readBytes()
        }
}
