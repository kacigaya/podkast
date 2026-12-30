package app.podkast.ui.route.downloads

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import app.kit.theme.Space
import app.kit.ui.ProgressRow
import app.kit.ui.SelectionToolbar
import app.kit.ui.SheetAction
import app.kit.ui.StatusMessage
import app.podkast.R
import app.podkast.api.db.model.PodcastEpisodeBundle
import app.podkast.api.db.model.PodcastEpisodeDownloadState
import app.podkast.api.db.model.PodcastEpisodeModel
import app.podkast.ui.component.common.BackButton
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.layout.statusShape
import app.podkast.ui.component.media.FloatingMediaPlayerSpacer
import app.podkast.ui.component.media.LocalFloatingMediaPlayerHeight
import app.podkast.ui.component.model.episode.PodcastEpisodeListItem
import app.podkast.ui.formatFileSize
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.PagerScaffold
import app.podkast.ui.vm.DownloadsViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DownloadsRoute(
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit,
    onBack: () -> Unit
) {
    val db = LocalDatabase.current
    val vm = viewModel { DownloadsViewModel(db) }

    val totalSize = vm.totalSize.collectAsState(0L)
    val pager = remember { vm.downloads }.collectAsLazyPagingItems()

    val context = LocalContext.current
    val selected = remember { mutableStateSetOf<String>() }

    fun toggle(id: String) {
        if(!selected.remove(id)) selected.add(id)
    }

    BackHandler(selected.isNotEmpty()) { selected.clear() }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenterAlignedTopAppBar(
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    BackButton { onBack() }
                },
                title = {
                    Text(stringResource(R.string.route_downloads))
                },
                actions = {
                    if(totalSize.value > 0L) Surface(
                        Modifier.padding(8.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ) {
                        Text(
                            modifier = Modifier.padding(8.dp),
                            text = formatFileSize(totalSize.value),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            )
        }
    ) { inset ->
        Box(Modifier.fillMaxSize()) {
            PagerScaffold(
                pager,
                isEmpty = {
                    StatusMessage(
                        modifier = Modifier.padding(inset).fillMaxSize(),
                        title = stringResource(R.string.route_downloads_empty_title),
                        body = stringResource(R.string.route_downloads_empty_text),
                        icon = Icons.Rounded.Cloud.painter(),
                        iconShape = statusShape,
                        animateIcon = true
                    )
                }
            ) {
                LazyColumn(
                    Modifier
                        .padding(inset)
                        .fillMaxSize(),
                    state = when(pager.itemCount) {
                        0 -> LazyListState()
                        else -> vm.lazyListState
                    },
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                ) {
                    items(
                        count = pager.itemCount,
                        key = pager.itemKey { it.episode.id }
                    ) {
                        val bundle = pager[it] ?: return@items
                        val episode = bundle.episode
                        val isSelected = episode.id in selected

                        if(bundle.download.state == PodcastEpisodeDownloadState.DOWNLOADING.value) {
                            ProgressRow(
                                modifier = Modifier.animateItem(),
                                title = episode.title,
                                progress = { bundle.download.progress / bundle.download.size.coerceAtLeast(1).toFloat() },
                                progressLabel = stringResource(R.string.common_downloading),
                                icon = Icons.Rounded.Downloading.painter(),
                                index = it,
                                count = pager.itemCount,
                                onClick = { onClickEpisode(episode) }
                            )

                            return@items
                        }

                        PodcastEpisodeListItem(
                            modifier = Modifier
                                .animateItem()
                                .semantics { this.selected = isSelected },

                            bundle = PodcastEpisodeBundle(
                                episode = bundle.episode,
                                playState = bundle.playState,
                                download = bundle.download
                            ),

                            descriptionText = bundle.episode.podcastTitle,

                            trailingContent = {
                                if(isSelected) {
                                    Icon(Icons.Rounded.CheckCircle, null)
                                } else if(bundle.download.state == PodcastEpisodeDownloadState.DOWNLOADED.value) {
                                    Text(
                                        text = formatFileSize(bundle.download.size),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            },

                            index = it,
                            count = pager.itemCount,

                            colors = when(isSelected) {
                                true -> ListItemDefaults.segmentedColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    overlineContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )

                                false -> ListItemDefaults.segmentedColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                                )
                            },

                            onLongClick = { toggle(episode.id) },
                            onClick = {
                                if(selected.isEmpty()) onClickEpisode(episode) else toggle(episode.id)
                            }
                        )
                    }

                    item {
                        FloatingMediaPlayerSpacer()
                    }
                }
            }

            if(selected.isNotEmpty()) SelectionToolbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = Space.S16 + LocalFloatingMediaPlayerHeight.current),
                actions = listOf(
                    SheetAction(
                        label = stringResource(R.string.common_action_delete_download),
                        icon = Icons.Rounded.Delete.painter()
                    ) {
                        vm.delete(context, pager.itemSnapshotList.items.map { it.episode }.filter { it.id in selected })
                        selected.clear()
                    },
                    SheetAction(
                        label = stringResource(R.string.common_action_mark_as_played),
                        icon = Icons.Rounded.Check.painter()
                    ) {
                        vm.markAsPlayed(
                            pager.itemSnapshotList.items
                                .filter { it.episode.id in selected }
                                .map { PodcastEpisodeBundle(it.episode, it.playState, it.download) }
                        )
                        selected.clear()
                    },
                    SheetAction(
                        label = stringResource(R.string.common_action_clear_selection),
                        icon = Icons.Rounded.Close.painter(),
                        onClick = selected::clear
                    )
                )
            )
        }
    }
}
