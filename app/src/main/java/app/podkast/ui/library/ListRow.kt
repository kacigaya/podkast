package app.podkast.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.podkast.R
import app.podkast.api.db.model.list.ListModel
import app.podkast.ui.component.common.Cover
import app.podkast.ui.helper.formatEpisodePlayTime

@Composable
fun ListRow(
    modifier: Modifier = Modifier,
    list: ListModel,
    duration: Int,
    index: Int,
    count: Int,
    onClick: () -> Unit
) {
    SegmentedListItem(
        modifier = if(count == 1) modifier.clip(RoundedCornerShape(16.dp)) else modifier,
        onClick = onClick,
        shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        leadingContent = { ListCover(list) },
        supportingContent = {
            Text(
                listOfNotNull(
                    stringResource(R.string.template_elements, list.itemCount),
                    formatEpisodePlayTime(LocalContext.current, duration).takeIf { duration > 0 }
                ).joinToString(" · ")
            )
        },
        trailingContent = {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
        }
    ) {
        Text(
            text = list.systemList()?.label?.let { stringResource(it) } ?: list.name,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMediumEmphasized
        )
    }
}

/** One cover, or four in a square when the list has that many. */
@Composable
private fun ListCover(list: ListModel) {
    val covers = list.getImageUrls().filter { it.isNotBlank() }
    val modifier = Modifier.size(56.dp).clip(MaterialTheme.shapes.medium)

    when {
        covers.isEmpty() -> Box(
            modifier.background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                list.systemList()?.icon ?: Icons.AutoMirrored.Rounded.List,
                null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        covers.size < 4 -> Cover(covers.first(), modifier)

        else -> Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            covers.take(4).chunked(2).forEach { pair ->
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    pair.forEach { Cover(it, Modifier.weight(1f).fillMaxHeight(), RectangleShape) }
                }
            }
        }
    }
}
