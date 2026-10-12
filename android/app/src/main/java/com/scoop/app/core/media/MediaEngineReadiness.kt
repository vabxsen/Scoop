package com.scoop.app.core.media

import android.content.Context
import com.scoop.app.BuildConfig
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * YoutubeDL/FFmpeg init extracts bundled native binaries to disk and must complete before
 * any YoutubeDL.getInstance() call, or the library throws "instance not initialized". Startup
 * kicks this off on a background coroutine so it doesn't block the UI - extractor/download code
 * must await [awaitReady] rather than assume init already finished by the time it runs, or a
 * download started right after app launch can race it.
 */
class MediaEngineReadiness(private val context: Context) {
    private val ready = CompletableDeferred<Unit>()

    fun startInitializing(scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            try {
                BundledYtDlp.install(context)
                YoutubeDL.init(context)
                if (!BuildConfig.IS_PLAY_BUILD) FFmpeg.init(context)
                ready.complete(Unit)
            } catch (t: Throwable) {
                // Extraction/download calls will surface a clear error once they await readiness.
                ready.completeExceptionally(t)
                return@launch
            }
        }
    }

    suspend fun awaitReady() = ready.await()
}
