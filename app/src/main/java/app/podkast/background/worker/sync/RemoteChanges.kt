package app.podkast.background.worker.sync

import android.util.Log
import androidx.work.ListenableWorker.Result
import app.podkast.SettingsRepository
import app.podkast.api.db.AppDatabase
import app.podkast.api.sync.SyncClient
import app.podkast.api.sync.model.EpisodeAction
import app.podkast.api.sync.model.result.SyncResult
import app.podkast.manager.AddPodcastResult
import app.podkast.manager.PodcastManager
import app.podkast.utils.normalizeOrigin

internal suspend fun subscribeToRemote(tag: String, db: AppDatabase, remoteOrigins: List<String>) {
    val podcastManager = PodcastManager(db)

    val localOrigins = db.podcastSubscriptions().allOrigins()
        .map { it.normalizeOrigin() }
        .toSet()

    remoteOrigins
        .filterNot { it.normalizeOrigin() in localOrigins }
        .forEach { origin ->
            // The podcast may already exist locally under a cosmetically
            // different origin (e.g. gpodder appending a trailing slash) -
            // always subscribe using the origin actually stored for it,
            // never the raw remote string, to avoid orphaning the FK.
            val resolvedOrigin = when(val result = podcastManager.addPodcast(origin, null)) {
                is AddPodcastResult.Created -> result.podcast.origin
                is AddPodcastResult.Duplicate -> result.duplicate.origin
                else -> origin
            }

            if(db.podcastSubscriptions().getSync(resolvedOrigin) == null) {
                db.podcastSubscriptions().subscribe(resolvedOrigin)
                Log.d(tag, "Subscribed $resolvedOrigin due to remote change.")
            }
        }
}

internal suspend fun applyRemoteProgress(tag: String, db: AppDatabase, actions: List<EpisodeAction>) {
    actions.filter { it.type == "play" }.forEach { action ->
        val episode = db.podcastEpisodes()
            .getSyncByOriginAndAudioUrl(action.podcastOrigin, action.episodeAudioUrl)
        if(episode == null) {
            Log.d(
                tag,
                "Episode action for episode ${action.podcastOrigin}:${action.episodeAudioUrl} could not be processed: not found."
            )
            return@forEach
        }

        if(action.timestampUnix <= (episode.playState?.lastUpdate ?: 0L)) {
            Log.d(
                tag,
                "Episode action for episode ${action.podcastOrigin}:${action.episodeAudioUrl} is outdated, skipping."
            )
            return@forEach
        }

        db.podcastEpisodePlayStates().set(
            episodeId = episode.episode.id,
            state = action.position ?: 0,
            played = action.total == action.position,
            lastUpdate = action.timestampUnix
        )

        Log.d(tag, "Synced progress for ${episode.episode.id}: ${action.position} / ${action.total} seconds")
    }
}

internal suspend fun runSync(
    tag: String,
    settingsRepository: SettingsRepository,
    client: SyncClient,
    sync: suspend () -> Unit
): Result {
    return try {
        sync()
        Result.success()
    } catch(e: SyncResult.Unauthenticated) {
        e.printStackTrace()

        try {
            val response = client.relogin()
            if(response is SyncResult.Success) {
                settingsRepository.sync.setAuth(response.result.cookie)
                Result.retry()
            } else {
                Result.failure()
            }
        } catch(e: Exception) {
            Log.e(tag, "Error while trying to reauthenticate:")

            e.printStackTrace()
            Result.failure()
        }
    } catch(e: Exception) {
        Log.e(tag, "Error while trying to sync:")

        e.printStackTrace()
        Result.failure()
    }
}
