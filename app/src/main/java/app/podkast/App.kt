package app.podkast

import android.app.Application
import android.content.Context
import app.kit.update.UpdateController
import app.kit.update.UpdateSource
import app.podkast.BuildConfig
import app.podkast.background.worker.NightlyWorker
import app.podkast.background.worker.PeriodicPodcastUpdateWorker
import app.podkast.background.worker.sync.PartialSynchronizationWorker
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.request.crossfade
import coil3.util.DebugLogger
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

open class App : Application(), SingletonImageLoader.Factory {

    val updates by lazy {
        UpdateController(
            context = this,
            scope = MainScope(),
            source = UpdateSource(
                owner = "kacigaya",
                repo = "podkast",
                userAgent = "Podkast/${BuildConfig.VERSION_NAME}"
            ) { "podkast-$it.apk" },
            currentVersion = BuildConfig.VERSION_NAME
        )
    }
    override fun onCreate() {
        super.onCreate()

        val settingsRepository = SettingsRepository(this)

        MainScope().launch {
            if(settingsRepository.sync.enable.first()) {
                PartialSynchronizationWorker.schedule(
                    context = this@App
                )

                PartialSynchronizationWorker.enqueue(
                    context = this@App
                )
            }

            PeriodicPodcastUpdateWorker.enqueueWorker(
                context = this@App,
                settingsRepository = settingsRepository,
                replace = false
            )
        }

        NightlyWorker.scheduleNightlyWork(this)
    }

    override fun newImageLoader(context: Context): ImageLoader {
        return ImageLoader.Builder(context)
            .logger(DebugLogger())
            .crossfade(true)
            .build()
    }
}
