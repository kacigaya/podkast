package app.podkast.background.worker.sync

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.podkast.SettingsRepository
import app.podkast.manager.DatabaseManager
import app.podkast.manager.SyncManager
import kotlinx.coroutines.flow.first

class FullSynchronizationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(
    context, params
) {
    val db by lazy { DatabaseManager.build(context) }
    val settingsRepository: SettingsRepository = SettingsRepository(context)

    override suspend fun doWork(): Result {
        val isEnabled = settingsRepository.sync.enable.first()
        if(!isEnabled) {
            Log.d("FullSynchronizationWorker", "Sync is disabled. Returning.")
            return Result.success()
        }

        val client = SyncManager.createClient(settingsRepository)

        return runSync("FullSynchronizationWorker", settingsRepository, client) {
            val deviceId = settingsRepository.sync.deviceId.first()

            val subscriptionsResult = client.subscriptions.getChanges(0L)

            subscribeToRemote("FullSynchronizationWorker", db, subscriptionsResult.result.add)

            val episodeActionsResult = client.episodeActions.get(0L)
            applyRemoteProgress("FullSynchronizationWorker", db, episodeActionsResult.result.actions)

            settingsRepository.sync.setTimestampSubscriptions(subscriptionsResult.result.timestamp)
            settingsRepository.sync.setTimestampEpisodeActions(episodeActionsResult.result.timestamp)

            client.subscriptions.upload(db.podcastSubscriptions().allOrigins())
            client.episodeActions.upload(
                db.podcastEpisodePlayStates().allSync().map {
                    it.toEpisodeAction(
                        deviceId = deviceId
                    )
                }
            )
        }
    }

    companion object {
        fun enqueue(
            context: Context
        ) {
            WorkManager.getInstance(context)
                .enqueueUniqueWork(
                    uniqueWorkName = "FullSynchronizationWorker",
                    existingWorkPolicy = ExistingWorkPolicy.KEEP,
                    request = OneTimeWorkRequestBuilder<FullSynchronizationWorker>()
                        .setConstraints(
                            Constraints(
                                requiredNetworkType = NetworkType.NOT_ROAMING
                            )
                        ).build()
                )
        }
    }
}