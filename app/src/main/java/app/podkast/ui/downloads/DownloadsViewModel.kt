package app.podkast.ui.downloads

import android.content.Context
import androidx.compose.foundation.lazy.LazyListState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import app.podkast.api.db.AppDatabase
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.manager.DownloadManager
import app.podkast.manager.setPlayed
import kotlinx.coroutines.launch

class DownloadsViewModel(
    val db: AppDatabase
) : ViewModel() {

    val lazyListState = LazyListState()

    val totalSize = db.podcastEpisodeDownloads().totalSize()

    val downloads = Pager(
        PagingConfig(
            pageSize = 30
        )
    ) {
        db.podcastEpisodeDownloads()
            .all()
    }.flow

    fun delete(context: Context, episodes: List<PodcastEpisodeModel>) {
        viewModelScope.launch {
            episodes.forEach { DownloadManager.deleteEpisodeDownload(context, db, it) }
        }
    }

    fun markAsPlayed(bundles: List<PodcastEpisodeBundle>) {
        viewModelScope.launch {
            bundles.forEach { db.setPlayed(it, true) }
        }
    }
}
