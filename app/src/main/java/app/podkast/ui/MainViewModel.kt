package app.podkast.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import app.podkast.api.db.AppDatabase
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.podcast.PodcastModel
import kotlinx.coroutines.flow.Flow

class MainViewModel(
    val db: AppDatabase
) : ViewModel() {

    val showPlayer = mutableStateOf(false)

    fun fetchPodcast(origin: String): Flow<PodcastModel> = db.podcasts().get(origin)

    fun fetchEpisode(id: String): Flow<PodcastEpisodeBundle> = db.podcastEpisodes().get(id)

}
