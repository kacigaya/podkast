package app.podkast.ui.component.podcast

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.podkast.api.db.model.podcast.PodcastModel
import app.podkast.ui.component.common.Cover

@Composable
fun PodcastCard(
    modifier: Modifier = Modifier,
    podcast: PodcastModel,
    supporting: String? = null,
    onClick: () -> Unit
) {
    Box(modifier, contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .clip(MaterialTheme.shapes.largeIncreased)
                .clickable { onClick() }
                .padding(8.dp)
                .width(96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Cover(
                podcast.imageUrl,
                Modifier.size(96.dp),
                MaterialTheme.shapes.largeIncreased,
                elevation = 8.dp,
                seedColor = podcast.imageSeedColor
            )

            Column {
                Text(
                    text = podcast.fetchTitle(),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmallEmphasized
                )

                if(supporting != null) Text(
                    supporting,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
