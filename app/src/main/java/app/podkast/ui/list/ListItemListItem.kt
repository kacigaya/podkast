package app.podkast.ui.list

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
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

    colors: ListItemColors = ListItemDefaults.segmentedColors(),

    onClickPodcast: (origin: String) -> Unit,
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit
) {
    when(listItem.episode) {
        null -> if(listItem.podcast != null) PodcastListItem(
            podcast = listItem.podcast,

            colors = colors,

            index = index,
            count = count,

            onClick = { onClickPodcast(listItem.podcast.origin) }
        )

        else -> PodcastEpisodeListItem(
            bundle = listItem.toPodcastEpisodeBundle(),
            showActions = false,

            colors = colors,

            index = index,
            count = count,

            onClick = { onClickEpisode(listItem.episode) }
        )
    }
}
