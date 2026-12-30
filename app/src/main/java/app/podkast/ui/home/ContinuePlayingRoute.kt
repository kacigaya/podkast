package app.podkast.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoneAll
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
fun ContinuePlayingRoute(
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    val db = LocalDatabase.current
    val vm = viewModel { ContinuePlayingViewModel(db) }

    val continuePlaying = vm.continuePlaying.collectAsLazyPagingItems()

    val snackbarHostState = remember { SnackbarHostState() }

    BackScaffold(
        title = { Text(stringResource(R.string.route_continue_playing)) },
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { inset ->
        PagedList(
            pager = continuePlaying,
            state = vm.lazyListState,
            inset = inset,
            emptyTitle = R.string.route_continue_playing_empty_title,
            emptyText = R.string.route_continue_playing_empty_text,
            emptyIcon = Icons.Rounded.DoneAll
        ) {
            items(
                continuePlaying.itemCount,
                key = continuePlaying.itemKey { it.episode.id }
            ) {
                val item = continuePlaying[it] ?: return@items

                val markedAsPlayed = stringResource(R.string.snackbar_marked_as_played)
                val resetProgress = stringResource(R.string.snackbar_reset_progress)

                fun change(message: String, action: () -> Unit): SwipeableItemActionResult {
                    val previousPlayed = item.playState.played
                    val previousState = item.playState.state

                    action()

                    return SwipeableItemActionResult(
                        isDismissed = true,
                        message = message,
                        onUndo = {
                            vm.setPlayState(
                                item = item,
                                played = previousPlayed,
                                state = previousState
                            )
                        }
                    )
                }

                SwipeableItem(
                    scope = scope,
                    modifier = Modifier.animateItem(),
                    snackbarHostState = snackbarHostState,
                    startAction = SwipeableItemActions.CheckAction(
                        onAction = { change(markedAsPlayed) { vm.markAsPlayed(item) } }
                    ),
                    endAction = SwipeableItemActions.ResetAction(
                        onAction = { change(resetProgress) { vm.resetPlayState(item) } }
                    )
                ) {
                    PodcastEpisodeListItem(
                        bundle = item.toPodcastEpisodeBundle(),

                        descriptionText = item.episode.podcastTitle,

                        index = it,
                        count = continuePlaying.itemCount,

                        colors = ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),

                        onClick = {
                            onClickEpisode(item.episode)
                        }
                    )
                }
            }
        }
    }
}
