package app.podkast.ui.podcast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.ui.component.episode.PodcastEpisodeDownloadButton
import app.podkast.ui.component.episode.PodcastEpisodeMarkAsPlayedButton
import app.podkast.ui.component.episode.PodcastEpisodePlayButton
import app.podkast.ui.component.episode.PodcastEpisodeQueueButton
import app.podkast.ui.component.episode.rememberEpisodeActions
import app.podkast.ui.helper.formatPubDate
import app.podkast.ui.helper.htmlText

/** An episode on the page of its podcast. It has no cover, because the page shows it already. */
@Composable
fun EpisodeCard(
    bundle: PodcastEpisodeBundle,
    index: Int,
    count: Int,
    onClick: () -> Unit
) {
    val episode = bundle.episode

    SegmentedListItem(
        modifier = if(count == 1) Modifier.clip(RoundedCornerShape(16.dp)) else Modifier,
        onClick = onClick,
        onLongClick = rememberEpisodeActions(bundle),
        onLongClickLabel = stringResource(R.string.common_more_options),
        shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        overlineContent = {
            Text(
                listOfNotNull(
                    stringResource(R.string.filter_new).takeIf { episode.new },
                    formatPubDate(LocalContext.current, episode.pubDate)
                ).joinToString(" · ")
            )
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = episode.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMediumEmphasized
            )

            Text(
                text = htmlText(episode.description),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                PodcastEpisodePlayButton(bundle)
                Spacer(Modifier.weight(1f))
                PodcastEpisodeMarkAsPlayedButton(bundle)
                PodcastEpisodeQueueButton(bundle)
                PodcastEpisodeDownloadButton(bundle)
            }
        }
    }
}
