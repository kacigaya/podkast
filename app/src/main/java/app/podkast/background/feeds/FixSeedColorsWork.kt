package app.podkast.background.feeds

import android.content.Context
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import app.podkast.api.db.AppDatabase
import com.materialkolor.ktx.themeColorOrNull

class FixSeedColorsWork(
    val context: Context,
    val db: AppDatabase
) {

    suspend fun doWork() {
        val podcasts = db.podcasts().allSync()

        for(podcast in podcasts) {
            val image = loadBitmap(context, podcast.imageUrl)

            val color = image?.asImageBitmap()?.themeColorOrNull()
            podcast.imageSeedColor = color?.toArgb() ?: 0

            db.podcasts().update(podcast)
            val episodes = db.podcastEpisodes().allSync(podcast.origin)
            episodes.forEach {
                it.episode.imageSeedColor = podcast.imageSeedColor
                if(it.episode.imageUrl == null) it.episode.imageUrl = podcast.imageUrl

                db.podcastEpisodes().update(it.episode)
            }
        }
    }

}
