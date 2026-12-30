package app.podkast.ui.route.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import app.kit.ui.StatusMessage
import app.podkast.R
import app.podkast.api.db.model.PodcastEpisodeModel
import app.podkast.ui.component.PodkastSnackbarHost
import app.podkast.ui.component.common.BackButton
import app.podkast.ui.component.common.swipeable.SwipeableItem
import app.podkast.ui.component.common.swipeable.SwipeableItemActionResult
import app.podkast.ui.component.common.swipeable.SwipeableItemActions
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.layout.statusShape
import app.podkast.ui.component.media.FloatingMediaPlayerSpacer
import app.podkast.ui.component.model.episode.PodcastEpisodeListItem
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.PagerScaffold
import app.podkast.ui.vm.home.NewEpisodesViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NewEpisodesRoute(
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    val db = LocalDatabase.current
    val vm = viewModel { NewEpisodesViewModel(db) }

    val newEpisodes = vm.newEpisodes.collectAsLazyPagingItems()

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = {
            PodkastSnackbarHost(snackbarHostState)
        },
        topBar = {
            CenterAlignedTopAppBar(
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    BackButton { onBack() }
                },
                title = {
                    Text(stringResource(R.string.route_new_episodes))
                }
            )
        }
    ) { inset ->
        PagerScaffold(
            newEpisodes,
            isEmpty = {
                StatusMessage(
                    modifier = Modifier.padding(inset).fillMaxSize(),
                    title = stringResource(R.string.route_new_episodes_empty_title),
                    body = stringResource(R.string.route_new_episodes_empty_text),
                    icon = Icons.Rounded.Verified.painter(),
                    iconShape = statusShape,
                    animateIcon = true
                )
            }
        ) {
            LazyColumn(
                Modifier
                    .padding(inset)
                    .fillMaxSize(),
                state = when(newEpisodes.itemCount) {
                    0 -> LazyListState()
                    else -> vm.lazyListState
                },
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                items(
                    newEpisodes.itemCount,
                    key = newEpisodes.itemKey { it.episode.id }
                ) {
                    val item = newEpisodes[it] ?: return@items

                    val markedAsSeen = stringResource(R.string.snackbar_marked_as_seen)

                    SwipeableItem(
                        scope = scope,
                        modifier = Modifier.animateItem(),
                        snackbarHostState = snackbarHostState,
                        endAction = SwipeableItemActions.CheckAction(
                            onAction = {
                                vm.unnew(item)

                                SwipeableItemActionResult(
                                    isDismissed = true,
                                    message = markedAsSeen,
                                    onUndo = {
                                        vm.new(item)
                                    }
                                )
                            }
                        ),
                        content = {
                            PodcastEpisodeListItem(
                                bundle = item,

                                descriptionText = item.episode.podcastTitle,

                                index = it,
                                count = newEpisodes.itemCount,

                                colors = ListItemDefaults.segmentedColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                ),

                                onClick = {
                                    onClickEpisode(item.episode)
                                }
                            )
                        },
                    )
                }

                item {
                    FloatingMediaPlayerSpacer()
                }
            }
        }
    }
}
