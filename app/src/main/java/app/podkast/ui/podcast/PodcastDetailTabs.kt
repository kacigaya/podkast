package app.podkast.ui.podcast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import app.kit.ui.StatusMessage
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.ui.component.common.swipeable.SwipeableItem
import app.podkast.ui.component.common.swipeable.SwipeableItemActionResult
import app.podkast.ui.component.common.swipeable.SwipeableItemActions
import app.podkast.ui.component.episode.PodcastEpisodeListItem
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.layout.statusShape
import kotlinx.coroutines.CoroutineScope

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun LazyListScope.podcastDetailViewEpisodesDestination(
    vm: PodcastDetailViewModel,
    scope: CoroutineScope,
    episodePager: LazyPagingItems<PodcastEpisodeBundle>,
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit
) {
    item(
        key = "SPACER_EPISODES:1"
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Spacer(Modifier.height(8.dp))
        }
    }

    item(
        key = "BAR"
    ) {
        PodcastSearchFilterOrderBar(
            Modifier
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(16.dp)
                .fillMaxWidth()
                .animateItem(),
            state = vm.searchFilterOrderBarState
        )
    }

    item {
        val isSearchFilterOrderBarStateDefault by vm.searchFilterOrderBarState.isDefault()

        if(episodePager.itemCount == 0 && episodePager.loadState.isIdle) StatusMessage(
            modifier = Modifier.animateItem(),
            title = stringResource(
                if(isSearchFilterOrderBarStateDefault) R.string.route_podcast_empty_title
                else R.string.route_podcast_search_empty_title
            ),
            body = stringResource(
                if(isSearchFilterOrderBarStateDefault) R.string.route_podcast_empty_text
                else R.string.route_podcast_search_empty_text
            ),
            icon = (if(isSearchFilterOrderBarStateDefault) Icons.Rounded.Inbox else Icons.Rounded.SearchOff).painter(),
            iconShape = statusShape
        )
    }

    items(
        count = episodePager.itemCount,
        key = episodePager.itemKey { "EPISODE:${it.episode.id}" }
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .animateItem(),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            episodePager[it]?.let { episodeBundle ->
                Box(
                    Modifier.padding(
                        top = 2.dp,

                        start = 16.dp,
                        end = 16.dp
                    )
                ) {
                    val markedAsPlayed = stringResource(R.string.snackbar_marked_as_played)

                    SwipeableItem(
                        snackbarHostState = vm.snackbarHostState,
                        scope = scope,

                        startAction = SwipeableItemActions.HearLaterAction(
                            episodeId = episodeBundle.episode.id
                        ),
                        endAction = SwipeableItemActions.CheckAction(
                            onAction = {
                                vm.setPlayed(episodeBundle, true)

                                SwipeableItemActionResult(
                                    isDismissed = false,
                                    message = markedAsPlayed,
                                    onUndo = {
                                        vm.setPlayed(episodeBundle, false)
                                    }
                                )
                            }
                        ),
                        content = {
                            PodcastEpisodeListItem(
                                bundle = episodeBundle,
                                index = it,
                                count = episodePager.itemCount,
                                onClick = {
                                    onClickEpisode(episodeBundle.episode)
                                }
                            )
                        },
                    )
                }
            }
        }
    }

    item {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Spacer(Modifier.height(16.dp))
        }
    }
}
