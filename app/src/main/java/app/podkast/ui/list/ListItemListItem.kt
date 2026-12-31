package app.podkast.ui.list

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.api.db.model.list.ListItemModelBundle
import app.podkast.ui.component.episode.PodcastEpisodeListItem

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ListItemListItem(
    listItem: ListItemModelBundle,

    index: Int,
    count: Int,

    onClickPodcast: (origin: String) -> Unit,
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit
) {
    when(listItem.episode) {
        null -> if(listItem.podcast != null) PodcastListItem(
            podcast = listItem.podcast,

            index = index,
            count = count,

            onClick = { onClickPodcast(listItem.podcast.origin) }
        )

        else -> PodcastEpisodeListItem(
            bundle = listItem.toPodcastEpisodeBundle(),
            showActions = false,

            index = index,
            count = count,

            onClick = { onClickEpisode(listItem.episode) }
        )
    }
}
