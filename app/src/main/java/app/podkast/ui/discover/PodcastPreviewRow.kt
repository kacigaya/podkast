package app.podkast.ui.discover

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.kit.theme.Space
import app.kit.ui.Bone
import app.kit.ui.Skeleton
import app.kit.ui.TextBone
import app.podkast.R
import app.podkast.api.model.PodcastPreviewModel
import app.podkast.ui.component.button.TopBarButton
import app.podkast.ui.component.common.Cover

/** [onOpenSubscribed] opens the page of a podcast that has a subscription. It is null for the other podcasts. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PodcastPreviewRow(
    preview: PodcastPreviewModel,
    index: Int,
    count: Int,
    pending: Boolean,
    onOpenSubscribed: (() -> Unit)?,
    onSubscribe: () -> Unit,
    onClick: () -> Unit,
    rank: Int? = null
) {
    SegmentedListItem(
        onClick = onOpenSubscribed ?: onClick,
        shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        leadingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.S12)
            ) {
                if(rank != null) Text(
                    rank.toString(),
                    Modifier.widthIn(min = 28.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMediumEmphasized
                )

                Cover(preview.imageUrl, Modifier.size(56.dp), elevation = 6.dp)
            }
        },
        supportingContent = {
            Text(preview.author, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        trailingContent = {
            when {
                pending -> LoadingIndicator(Modifier.size(48.dp))

                onOpenSubscribed != null -> IconButton(onClick = onOpenSubscribed) {
                    Icon(
                        Icons.Rounded.Check,
                        stringResource(R.string.podcast_subscribed),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                else -> TopBarButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.common_action_subscribe),
                    onClick = onSubscribe
                )
            }
        }
    ) {
        Text(
            preview.title,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMediumEmphasized
        )
    }
}

/** The first podcasts of a chart. Each cover stands in front of its rank. */
@Composable
fun PodcastTopRow(podcasts: List<PodcastPreviewModel>, onClick: (PodcastPreviewModel) -> Unit) = LazyRow(
    contentPadding = PaddingValues(start = Space.S8, end = Space.S8, bottom = Space.S16)
) {
    itemsIndexed(podcasts) { index, podcast ->
        Box(
            Modifier
                .clip(MaterialTheme.shapes.largeIncreased)
                .clickable(role = Role.Button) { onClick(podcast) }
                .padding(Space.S8)
        ) {
            val digit = with(LocalDensity.current) { 128.dp.toSp() }

            Text(
                (index + 1).toString(),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.displayLargeEmphasized.copy(fontSize = digit, lineHeight = digit)
            )

            Column(Modifier.padding(start = Space.S48).width(124.dp)) {
                Cover(
                    podcast.imageUrl,
                    Modifier.size(124.dp),
                    MaterialTheme.shapes.largeIncreased,
                    elevation = 8.dp
                )
                Text(
                    podcast.title,
                    Modifier.padding(top = Space.S12),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMediumEmphasized
                )
                Text(
                    podcast.author,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun PodcastListSkeleton() {
    Skeleton(
        label = stringResource(R.string.common_loading),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            Modifier.padding(Space.S16),
            verticalArrangement = Arrangement.spacedBy(Space.S24)
        ) {
            repeat(9) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Space.S16)
                ) {
                    Bone(Modifier.size(56.dp), MaterialTheme.shapes.medium)

                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(Space.S8)
                    ) {
                        TextBone(MaterialTheme.typography.titleMediumEmphasized, Modifier.fillMaxWidth(0.7f))
                        TextBone(MaterialTheme.typography.bodyMedium, Modifier.fillMaxWidth(0.4f))
                    }
                }
            }
        }
    }
}
