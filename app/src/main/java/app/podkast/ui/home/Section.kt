package app.podkast.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.ui.component.episode.PodcastEpisodeListItem

@Composable
fun Section(
    title: String,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val showAll = stringResource(R.string.common_action_show_all)

    Column(modifier.padding(top = 16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleLargeEmphasized
            )

            TextButton(
                onClick = onShowAll,
                modifier = Modifier.semantics { contentDescription = "$showAll: $title" }
            ) { Text(showAll) }
        }

        content()
    }
}

@Composable
fun CarouselSection(
    title: String,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit
) = Section(title, onShowAll, modifier) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 8.dp),
        content = content
    )
}

@Composable
fun EpisodeSection(
    title: String,
    episodes: List<PodcastEpisodeBundle>,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier,
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit
) = Section(title, onShowAll, modifier) {
    Column(
        Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
    ) {
        episodes.forEachIndexed { index, bundle ->
            PodcastEpisodeListItem(
                bundle = bundle,
                index = index,
                count = episodes.size,
                onClick = { onClickEpisode(bundle.episode) }
            )
        }
    }
}
