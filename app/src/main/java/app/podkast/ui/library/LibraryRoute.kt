package app.podkast.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.ui.component.button.TopBarButton
import app.podkast.ui.component.layout.FloatingMediaPlayerSpacer
import app.podkast.ui.downloads.DownloadsViewModel
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.formatFileSize
import app.podkast.ui.history.HistoryViewModel
import app.podkast.ui.home.ContinuePlayingViewModel
import app.podkast.ui.home.NewEpisodesViewModel
import app.podkast.ui.list.ListCreateBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryRoute(
    onClickDownloads: () -> Unit,
    onClickHistory: () -> Unit,
    onClickContinuePlaying: () -> Unit,
    onClickNewEpisodes: () -> Unit,

    onClickPodcast: (origin: String) -> Unit,
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit,
    onClickList: (listId: Int) -> Unit
) {
    val db = LocalDatabase.current

    val vm = viewModel { LibraryViewModel(db) }

    val systemLists = vm.systemLists.collectAsLazyPagingItems()
    val nonSystemLists = vm.nonSystemLists.collectAsLazyPagingItems()

    val downloadsVm = viewModel { DownloadsViewModel(db) }
    val historyVm = viewModel { HistoryViewModel(db) }
    val continuePlayingVm = viewModel { ContinuePlayingViewModel(db) }
    val newEpisodesVm = viewModel { NewEpisodesViewModel(db) }

    val totalSize by downloadsVm.totalSize.collectAsState(0L)
    val durations by vm.durations.collectAsState(emptyMap())

    val downloadsPager = remember { downloadsVm.downloads }.collectAsLazyPagingItems()
    val historyPager = remember { historyVm.historyElements }.collectAsLazyPagingItems()
    val continuePlayingPager =
        remember { continuePlayingVm.continuePlaying }.collectAsLazyPagingItems()
    val newEpisodesPager = remember { newEpisodesVm.newEpisodes }.collectAsLazyPagingItems()

    val scrollBehavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()

    Scaffold(
        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LibrarySearch(
                scrollBehavior = scrollBehavior,

                onClickPodcast = onClickPodcast,
                onClickEpisode = onClickEpisode
            )
        }
    ) { inset ->
        LazyColumn(
            state = if(
                (systemLists.loadState.isIdle || systemLists.itemCount > 0)
                && (nonSystemLists.loadState.isIdle || nonSystemLists.itemCount > 0)
            ) {
                vm.lazyListState
            } else {
                rememberLazyListState()
            },
            modifier = Modifier.padding(inset),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            item(key = "TILES") {
                BoxWithConstraints(Modifier.padding(horizontal = 16.dp)) {
                    val tiles = listOf<@Composable (Modifier) -> Unit>(
                        {
                            LibraryTile(
                                title = stringResource(R.string.route_downloads),
                                summary = listOfNotNull(
                                    episodeCount(downloadsPager.itemCount),
                                    formatFileSize(totalSize).takeIf { totalSize > 0 }
                                ).joinToString(" · "),
                                covers = downloadsPager.itemSnapshotList.items.map { it.episode.imageUrl },
                                icon = Icons.Rounded.Download,
                                modifier = it,
                                onClick = onClickDownloads
                            )
                        },
                        {
                            LibraryTile(
                                title = stringResource(R.string.route_history),
                                summary = episodeCount(historyPager.itemCount),
                                covers = historyPager.itemSnapshotList.items.map { it.episode.imageUrl },
                                icon = Icons.Rounded.History,
                                modifier = it,
                                onClick = onClickHistory
                            )
                        },
                        {
                            LibraryTile(
                                title = stringResource(R.string.route_continue_playing),
                                summary = episodeCount(continuePlayingPager.itemCount),
                                covers = continuePlayingPager.itemSnapshotList.items.map { it.episode.imageUrl },
                                icon = Icons.Rounded.PlayArrow,
                                modifier = it,
                                onClick = onClickContinuePlaying
                            )
                        },
                        {
                            LibraryTile(
                                title = stringResource(R.string.route_new_episodes),
                                summary = episodeCount(newEpisodesPager.itemCount),
                                covers = newEpisodesPager.itemSnapshotList.items.map { it.episode.imageUrl },
                                icon = Icons.Rounded.NewReleases,
                                modifier = it,
                                onClick = onClickNewEpisodes
                            )
                        }
                    )

                    val columns = if(maxWidth < 600.dp) 2 else 4

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        tiles.chunked(columns).forEach { row ->
                            Row(
                                Modifier.height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { tile -> tile(Modifier.weight(1f).fillMaxHeight()) }
                            }
                        }
                    }
                }
            }

            item(key = "LISTS") {
                Row(
                    Modifier.padding(start = 16.dp, top = 16.dp, end = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.route_library_lists),
                        Modifier.weight(1f).semantics { heading() },
                        style = MaterialTheme.typography.titleLargeEmphasized
                    )

                    TopBarButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.dialog_create_new_list_title),
                        onClick = { vm.showListCreateBottomSheet.value = true }
                    )
                }
            }

            val listCount = systemLists.itemCount + nonSystemLists.itemCount

            items(listCount) { index ->
                val custom = index - systemLists.itemCount
                val list = (if(custom < 0) systemLists[index] else nonSystemLists[custom]) ?: return@items

                ListRow(
                    modifier = Modifier.animateItem(),
                    list = list,
                    duration = durations[list.id] ?: 0,
                    index = index,
                    count = listCount,
                    onClick = { onClickList(list.id) }
                )
            }

            item {
                FloatingMediaPlayerSpacer()
            }
        }
    }

    if(vm.showListCreateBottomSheet.value) ListCreateBottomSheet {
        vm.showListCreateBottomSheet.value = false
    }
}

@Composable
private fun episodeCount(count: Int) = pluralStringResource(R.plurals.episode_count, count, count)
