package app.podkast.ui.library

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.podkast.R
import app.podkast.api.db.model.list.ListModel
import app.podkast.ui.component.common.CoverStack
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
        leadingContent = {
            CoverStack(list.getImageUrls(), list.systemList()?.icon ?: Icons.AutoMirrored.Rounded.List, 56.dp)
        },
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
