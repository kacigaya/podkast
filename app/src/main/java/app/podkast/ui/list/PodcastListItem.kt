package app.podkast.ui.list

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.podkast.api.db.model.podcast.PodcastModel
import app.podkast.ui.component.common.Cover
import app.podkast.ui.helper.htmlText

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PodcastListItem(
    modifier: Modifier = Modifier,
    podcast: PodcastModel,
    index: Int = 0,
    count: Int = 0,
    onClick: () -> Unit
) {
    SegmentedListItem(
        modifier = if(count == 1)
            modifier.clip(RoundedCornerShape(16.dp))
        else
            modifier,
        onClick = onClick,
        shapes = ListItemDefaults.segmentedShapes(
            index = index,
            count = count
        ),

        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),

        leadingContent = {
            Cover(podcast.imageUrl, Modifier.size(56.dp), elevation = 6.dp, seedColor = podcast.imageSeedColor)
        },
        supportingContent = {
            Text(
                text = htmlText(podcast.description),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    ) {
        Text(
            text = podcast.fetchTitle(),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMediumEmphasized
        )
    }
}
