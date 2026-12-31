package app.podkast.ui.component.episode

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.ui.component.common.Cover
import app.podkast.ui.helper.formatPlayState

/** An episode in a list of several podcasts. A long press opens the other actions. */
@Composable
fun PodcastEpisodeListItem(
    modifier: Modifier = Modifier,
    bundle: PodcastEpisodeBundle,
    detailText: String = formatPlayState(LocalContext.current, bundle),
    trailingContent: @Composable () -> Unit = { EpisodePlayIconButton(bundle) },
    index: Int = 0,
    count: Int = 0,
    colors: ListItemColors = ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ),

    showActions: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val openActions = rememberEpisodeActions(bundle)

    SegmentedListItem(
        modifier = if(count == 1)
            modifier.clip(RoundedCornerShape(16.dp))
        else
            modifier,
        onClick = onClick,
        onLongClick = onLongClick ?: openActions.takeIf { showActions },
        onLongClickLabel = stringResource(R.string.common_more_options),
        shapes = ListItemDefaults.segmentedShapes(
            index = index,
            count = count
        ),
        colors = colors,
        leadingContent = {
            Cover(
                bundle.episode.imageUrl,
                Modifier.size(56.dp),
                elevation = 6.dp,
                seedColor = bundle.episode.imageSeedColor
            )
        },
        supportingContent = {
            Text(
                text = "${bundle.episode.podcastTitle} · $detailText",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        trailingContent = trailingContent
    ) {
        Text(
            text = bundle.episode.title,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMediumEmphasized
        )
    }
}
