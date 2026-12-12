package com.scoop.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.scoop.app.core.media.MediaEngineReadiness
import com.scoop.app.core.model.HistoryRetention
import com.scoop.app.core.update.AppUpdateChecker
import com.scoop.app.di.appModule
import com.scoop.app.downloader.DownloadManager
import com.scoop.app.downloader.DownloadService
import com.scoop.app.util.PrefKeys
import com.scoop.app.util.PreferenceUtil
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin

class ScoopApplication : Application(), KoinComponent {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mediaEngineReadiness: MediaEngineReadiness by inject()
    private val updateChecker: AppUpdateChecker by inject()
    private val downloadManager: DownloadManager by inject()

    override fun onCreate() {
        super.onCreate()

        MMKV.initialize(this)

        startKoin {
            androidLogger()
            androidContext(this@ScoopApplication)
            modules(appModule)
        }

        createNotificationChannel()

        mediaEngineReadiness.startInitializing(applicationScope)
        if (BuildConfig.APP_SELF_UPDATE_ENABLED) updateChecker.clearStaleDownload()
        sweepOldDownloadHistory()
    }

    private fun sweepOldDownloadHistory() {
        val retention =
            HistoryRetention.entries.firstOrNull { it.name == PreferenceUtil.getString(PrefKeys.HISTORY_RETENTION, HistoryRetention.OFF.name) }
                ?: HistoryRetention.OFF
        val days = retention.days ?: return
        applicationScope.launch { downloadManager.clearHistoryOlderThan(days) }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel =
            NotificationChannel(
                DownloadService.NOTIFICATION_CHANNEL_ID,
                getString(R.string.notification_channel_downloads),
                NotificationManager.IMPORTANCE_LOW,
            )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}
