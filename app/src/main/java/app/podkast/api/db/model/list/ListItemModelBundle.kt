package app.podkast.api.db.model.list

import androidx.room.Embedded
import androidx.room.Relation
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.episode.PodcastEpisodeDownloadModel
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.api.db.model.episode.PodcastEpisodePlayStateModel
import app.podkast.api.db.model.podcast.PodcastModel

data class ListItemModelBundle(
    @Embedded val listItem: ListItemModel,
    @Relation(
        parentColumn = "contentId",
        entityColumn = "origin"
    )
    val podcast: PodcastModel?,
    @Relation(
        parentColumn = "contentId",
        entityColumn = "id"
    )
    val episode: PodcastEpisodeModel?,
    @Relation(
        parentColumn = "contentId",
        entityColumn = "episodeId"
    )
    val episodePlayState: PodcastEpisodePlayStateModel?,
    @Relation(
        parentColumn = "contentId",
        entityColumn = "episodeId"
    )
    val episodeDownload: PodcastEpisodeDownloadModel? = null
) {
    fun toPodcastEpisodeBundle(): PodcastEpisodeBundle {
        return PodcastEpisodeBundle(
            episode = episode!!,
            playState = episodePlayState,
            download = episodeDownload
        )
    }
}
