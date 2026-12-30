package app.podkast.ui.route.settings.pane

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Update
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import app.kit.ui.SettingsGroup
import app.kit.ui.SettingsRow
import app.podkast.background.work.DeletePlayedDownloadsWork
import app.podkast.background.work.FixSeedColorsWork
import app.podkast.background.worker.NightlyWorker
import app.podkast.background.worker.PeriodicPodcastUpdateWorker
import app.podkast.ui.component.layout.PodkastScreen
import app.podkast.ui.component.layout.painter
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.route.settings.SettingsPaneKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@SuppressLint("ParcelCreator")
@Serializable
class SettingsDebugKey : SettingsPaneKey()

@Composable
fun SettingsDebugPane(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val db = LocalDatabase.current
    val debug = LocalSettingsRepository.current.debug

    val enableUpdateNotification by debug.enableUpdateNotification.collectAsState(false)
    val enableNightlyNotification by debug.enableNightlyNotification.collectAsState(false)

    PodkastScreen(
        title = "Debug",
        onBack = onBack
    ) {
        item {
            SettingsGroup {
                SettingsRow(
                    title = "Enable update notifications",
                    summary = "Receive debug notifications when periodic podcast updates run",
                    icon = Icons.Rounded.Notifications.painter(),
                    checked = enableUpdateNotification,
                    onCheckedChange = { scope.launch { debug.setEnableUpdateNotification(it) } },
                    index = 0,
                    count = 2
                )

                SettingsRow(
                    title = "Enable nightly notifications",
                    summary = "Receive debug notifications when nightly tasks run",
                    icon = Icons.Rounded.Notifications.painter(),
                    checked = enableNightlyNotification,
                    onCheckedChange = { scope.launch { debug.setEnableNightlyNotification(it) } },
                    index = 1,
                    count = 2
                )
            }
        }

        item {
            SettingsGroup {
                SettingsRow(
                    title = "Run podcast update worker",
                    summary = "Fetch all podcast feeds for updates",
                    icon = Icons.Rounded.Update.painter(),
                    index = 0,
                    count = 6,
                    onClick = {
                        runNow<PeriodicPodcastUpdateWorker>(context, "PeriodicPodcastUpdateWorkerInstant")
                    }
                )

                SettingsRow(
                    title = "Run nightly worker",
                    summary = "Run all nightly tasks",
                    icon = Icons.Rounded.Bedtime.painter(),
                    index = 1,
                    count = 6,
                    onClick = { runNow<NightlyWorker>(context, "DailyWorker-Once") }
                )

                SettingsRow(
                    title = "Delete latest episodes",
                    summary = "Delete last episodes from each podcast",
                    icon = Icons.Rounded.CleaningServices.painter(),
                    index = 2,
                    count = 6,
                    onClick = {
                        scope.launch {
                            db.podcasts().allSync().forEach {
                                val episodes = db.podcastEpisodes().all(it.origin).first()
                                db.podcastEpisodes().delete(episodes.first().episode.id)
                                db.podcastSubscriptions()
                                    .storeCacheValues(it.origin, "", "", "")
                            }
                        }
                    }
                )

                SettingsRow(
                    title = "Fix seed colors",
                    summary = "Create seed colors for all podcasts",
                    icon = Icons.Rounded.Palette.painter(),
                    index = 3,
                    count = 6,
                    onClick = { scope.launch { FixSeedColorsWork(context, db).doWork() } }
                )

                SettingsRow(
                    title = "Delete all played downloads",
                    summary = "Run delete played downloads work",
                    icon = Icons.Rounded.DeleteSweep.painter(),
                    index = 4,
                    count = 6,
                    onClick = { scope.launch { DeletePlayedDownloadsWork(context, db).doWork() } }
                )

                SettingsRow(
                    title = "Delete update podcast statistics",
                    summary = "This will reset the update podcast data usage estimate",
                    icon = Icons.Rounded.AutoGraph.painter(),
                    index = 5,
                    count = 6,
                    onClick = { scope.launch { db.statisticsUpdatePodcastRun().clear() } }
                )
            }
        }
    }
}

private inline fun <reified W : ListenableWorker> runNow(context: Context, name: String) {
    WorkManager.getInstance(context).enqueueUniqueWork(
        uniqueWorkName = name,
        existingWorkPolicy = ExistingWorkPolicy.KEEP,
        request = OneTimeWorkRequestBuilder<W>()
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .build()
    )
}
