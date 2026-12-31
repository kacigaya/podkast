package app.podkast.ui.podcast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.kit.ui.openLink
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.api.db.model.podcast.PodcastModel
import app.podkast.ui.component.button.BackButton
import app.podkast.ui.component.button.TopBarButton
import app.podkast.ui.component.common.Cover
import app.podkast.ui.component.common.DetailsList
import app.podkast.ui.component.common.DetailsListItemModel
import app.podkast.ui.component.content.ContentFavoriteButton
import app.podkast.ui.component.episode.EpisodeMainButton
import app.podkast.ui.component.episode.PodcastEpisodeDownloadButton
import app.podkast.ui.component.episode.PodcastEpisodeQueueButton
import app.podkast.ui.component.episode.rememberEpisodeActions
import app.podkast.ui.component.layout.FloatingMediaPlayerSpacer
import app.podkast.ui.helper.formatEpisodePlayTime
import app.podkast.ui.helper.formatPubDate
import app.podkast.ui.helper.htmlText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PodcastEpisodeDetailView(
    bundle: PodcastEpisodeBundle,
    parent: PodcastModel?,
    onShowParent: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val episode = bundle.episode
    val duration = formatEpisodePlayTime(context, episode.duration)

    val openActions = rememberEpisodeActions(bundle)
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton { onBack() } },
                actions = {
                    TopBarButton(
                        icon = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.common_more_options),
                        onClick = openActions
                    )
                },
                title = { },
                scrollBehavior = scrollBehavior
            )
        }
    ) { insets ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(insets)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.largeIncreased)
                    .clickable(role = Role.Button, onClick = onShowParent),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Cover(
                    episode.imageUrl ?: parent?.imageUrl,
                    Modifier.size(88.dp),
                    MaterialTheme.shapes.largeIncreased,
                    elevation = 8.dp,
                    seedColor = episode.imageSeedColor
                )

                Column(Modifier.weight(1f)) {
                    Text(
                        parent?.fetchTitle() ?: episode.podcastTitle,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMediumEmphasized
                    )

                    Text(
                        listOfNotNull(
                            stringResource(R.string.filter_new).takeIf { episode.new },
                            formatPubDate(context, episode.pubDate),
                            duration
                        ).joinToString(" · "),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            SelectionContainer {
                Text(
                    episode.title,
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineLargeEmphasized
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    EpisodeMainButton(bundle, stringResource(R.string.episode_play, duration))
                }
                PodcastEpisodeQueueButton(bundle)
                PodcastEpisodeDownloadButton(bundle)
                ContentFavoriteButton(contentId = episode.id, isPodcast = false)
            }

            if(episode.description.isNotBlank()) SelectionContainer {
                Text(
                    remember(episode.description) { htmlText(episode.description) },
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            EpisodeDetails(episode, duration)

            FloatingMediaPlayerSpacer()
        }
    }
}

@Composable
private fun EpisodeDetails(episode: PodcastEpisodeModel, duration: String) {
    val context = LocalContext.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    val turn by animateFloatAsState(
        if(expanded) 180f else 0f,
        MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "details arrow"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            onClick = { expanded = !expanded },
            shape = MaterialTheme.shapes.largeIncreased,
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Info, null)
                Text(
                    stringResource(R.string.view_podcast_settings_details),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMediumEmphasized
                )
                Icon(Icons.Rounded.ExpandMore, null, Modifier.rotate(turn))
            }
        }

        AnimatedVisibility(expanded) {
            DetailsList(
                items = listOf(
                    DetailsListItemModel(
                        icon = Icons.Rounded.Person,
                        label = R.string.common_author,
                        value = episode.author
                    ),
                    DetailsListItemModel(
                        icon = Icons.Rounded.AccessTime,
                        label = R.string.common_duration,
                        value = duration
                    ),
                    DetailsListItemModel(
                        icon = Icons.Rounded.Link,
                        label = R.string.common_source,
                        value = episode.link,
                        onClick = {
                            openLink(context, episode.link)
                        }
                    ),
                    DetailsListItemModel(
                        icon = Icons.Rounded.RssFeed,
                        label = R.string.common_rss_feed,
                        value = episode.origin
                    ),
                    DetailsListItemModel(
                        icon = Icons.Rounded.AudioFile,
                        label = R.string.common_audio_file,
                        value = episode.audioUrl,
                        onClick = {
                            openLink(context, episode.audioUrl)
                        }
                    ),
                    DetailsListItemModel(
                        icon = Icons.AutoMirrored.Rounded.Label,
                        label = R.string.common_guid,
                        value = episode.guid
                    )
                )
            )
        }
    }
}
