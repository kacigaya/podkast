package app.podkast.background.work

import android.content.Context
import android.util.Log
import app.podkast.SettingsRepository
import app.podkast.api.db.AppDatabase
import app.podkast.api.db.model.PodcastEpisodeDownloadState
import app.podkast.manager.DownloadManager
import java.io.File

class ProcessOrphanDownloadsWork(
    val context: Context,
    val db: AppDatabase,
    val settingsRepository: SettingsRepository = SettingsRepository(context)
) {

    suspend fun doWork(): Boolean {
        val existingFilePaths = mutableSetOf<String>()

        val all = db.podcastEpisodeDownloads().allRandomSync()
        for(bundle in all) {
            val download = bundle.download

            val file = bundle.episode.craftDownloadFile(context)

            if(file.exists()) {
                existingFilePaths.add(file.canonicalPath)
            } else if(download.state == PodcastEpisodeDownloadState.DOWNLOADED.value) {
                Log.d(
                    "ProcessOrphanDownloadsWork",
                    "Resetting download state of " + download.episodeId + " because download file doesn't exist (anymore) ..."
                )

                // reset state if download file doesn't exist (anymore)
                db.podcastEpisodeDownloads()
                    .setState(download.episodeId, PodcastEpisodeDownloadState.NOT_DOWNLOADED.value)
            }
        }

        val downloadsDir = DownloadManager.getDownloadsDirectory(context)
        downloadsDir.walkTopDown()
            .filter { it.isFile && !it.name.startsWith(".") }
            .filter { it.canonicalPath !in existingFilePaths }
            .forEach { file ->
                try {
                    Log.d(
                        "ProcessOrphanDownloadsWork",
                        "Deleting orphaned file " + file.canonicalPath + "..."
                    )
                    file.delete()
                } catch(e: Exception) {
                    Log.e(
                        "ProcessOrphanDownloadsWork",
                        "Could not delete file " + file.canonicalPath + "."
                    )
                    e.printStackTrace()
                }
            }

        return true
    }

}