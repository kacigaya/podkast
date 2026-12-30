package app.podkast.ui.history

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import app.kit.ui.SectionTitle
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.api.db.model.episode.PodcastHistoryBundle
import app.podkast.ui.component.common.BackScaffold
import app.podkast.ui.component.common.PagedList
import app.podkast.ui.component.common.swipeable.SwipeableItem
import app.podkast.ui.component.common.swipeable.SwipeableItemActionResult
import app.podkast.ui.component.common.swipeable.SwipeableItemActions
import app.podkast.ui.component.episode.PodcastEpisodeListItem
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.formatPubDate
import kotlinx.coroutines.CoroutineScope

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HistoryRoute(
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    val db = LocalDatabase.current
    val vm = viewModel { HistoryViewModel(db) }

    val pager = remember { vm.historyElements }
        .collectAsLazyPagingItems()

    val todayPager = remember { vm.todayPager }
        .collectAsLazyPagingItems()

    val weekPager = remember { vm.weekPager }
        .collectAsLazyPagingItems()

    val monthPager = remember { vm.monthPager }
        .collectAsLazyPagingItems()

    val yearPager = remember { vm.yearPager }
        .collectAsLazyPagingItems()

    val olderPager = remember { vm.olderPager }
        .collectAsLazyPagingItems()

    BackScaffold(
        title = { Text(stringResource(R.string.route_history)) },
        onBack = onBack,
        snackbarHostState = vm.snackbarHostState
    ) { inset ->
        PagedList(
            pager = pager,
            state = vm.lazyListState,
            inset = inset,
            emptyTitle = R.string.route_history_empty_title,
            emptyText = R.string.route_history_empty_text,
            emptyIcon = Icons.Rounded.History
        ) {
            pagerSection(
                vm = vm,
                scope = scope,
                label = R.string.route_history_today,
                pager = todayPager,
                onClickEpisode = onClickEpisode
            )

            pagerSection(
                vm = vm,
                scope = scope,
                label = R.string.route_history_this_week,
                pager = weekPager,
                onClickEpisode = onClickEpisode
            )

            pagerSection(
                vm = vm,
                scope = scope,
                label = R.string.route_history_this_month,
                pager = monthPager,
                onClickEpisode = onClickEpisode
            )

            pagerSection(
                vm = vm,
                scope = scope,
                label = R.string.route_history_this_year,
                pager = yearPager,
                onClickEpisode = onClickEpisode
            )

            pagerSection(
                vm = vm,
                scope = scope,
                label = R.string.route_history_older,
                pager = olderPager,
                onClickEpisode = onClickEpisode
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun LazyListScope.pagerSection(
    vm: HistoryViewModel,
    scope: CoroutineScope,
    label: Int,
    pager: LazyPagingItems<PodcastHistoryBundle>,
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit
) {
    if(pager.itemCount > 0) {
        item(
            key = "HEADER:$label"
        ) {
            SectionTitle(
                text = stringResource(label),
                modifier = Modifier
                    .padding(12.dp)
                    .padding(top = 16.dp)
                    .animateItem()
            )
        }

        items(
            count = pager.itemCount,
            key = pager.itemKey { it.history.id }
        ) {
            val historyElement = pager[it] ?: return@items

            val elementDeleted = stringResource(R.string.snackbar_element_deleted)

            SwipeableItem(
                scope = scope,
                modifier = Modifier.animateItem(),
                snackbarHostState = vm.snackbarHostState,
                endAction = SwipeableItemActions.DeleteAction {
                    vm.delete(historyElement)

                    SwipeableItemActionResult(
                        isDismissed = true,
                        message = elementDeleted,
                        onUndo = {
                            vm.insert(historyElement)
                        }
                    )
                },
                content = {
                    PodcastEpisodeListItem(
                        bundle = PodcastEpisodeBundle(
                            episode = historyElement.episode,
                            playState = historyElement.playState,
                            download = historyElement.download
                        ),

                        overlineText = formatPubDate(
                            LocalContext.current,
                            historyElement.history.timestamp / 1000L
                        ),
                        descriptionText = historyElement.episode.podcastTitle,

                        index = it,
                        count = pager.itemCount,

                        colors = ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),

                        onClick = {
                            onClickEpisode(historyElement.episode)
                        }
                    )
                },
            )
        }
    }
}
