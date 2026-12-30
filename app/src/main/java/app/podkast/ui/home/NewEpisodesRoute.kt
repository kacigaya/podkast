package app.podkast.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.ui.component.common.BackScaffold
import app.podkast.ui.component.common.PagedList
import app.podkast.ui.component.common.swipeable.SwipeableItem
import app.podkast.ui.component.common.swipeable.SwipeableItemActionResult
import app.podkast.ui.component.common.swipeable.SwipeableItemActions
import app.podkast.ui.component.episode.PodcastEpisodeListItem
import app.podkast.ui.helper.LocalDatabase

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NewEpisodesRoute(
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    val db = LocalDatabase.current
    val vm = viewModel { NewEpisodesViewModel(db) }

    val newEpisodes = vm.newEpisodes.collectAsLazyPagingItems()

    val snackbarHostState = remember { SnackbarHostState() }

    BackScaffold(
        title = { Text(stringResource(R.string.route_new_episodes)) },
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { inset ->
        PagedList(
            pager = newEpisodes,
            state = vm.lazyListState,
            inset = inset,
            emptyTitle = R.string.route_new_episodes_empty_title,
            emptyText = R.string.route_new_episodes_empty_text,
            emptyIcon = Icons.Rounded.Verified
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
        }
    }
}
