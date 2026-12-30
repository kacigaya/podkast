package app.podkast.ui.component.model.podcast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.kit.theme.Space
import app.kit.ui.ChoiceMenu
import app.kit.ui.FilterChips
import app.kit.ui.MenuChoice
import app.kit.ui.SearchField
import app.podkast.R
import app.podkast.api.db.dao.PodcastEpisodesFilter
import app.podkast.api.db.dao.PodcastEpisodesOrder
import app.podkast.api.db.dao.PodcastEpisodesOrderBy
import app.podkast.ui.component.layout.painter
import kotlinx.coroutines.delay

class PodcastSearchFilterOrderBarState {
    val searchQuery = mutableStateOf("")

    val filter = mutableStateSetOf<PodcastEpisodesFilter>()
    val negativeFilter = mutableStateSetOf<PodcastEpisodesFilter>()

    val orderBy = mutableStateOf(PodcastEpisodesOrderBy.DATE)
    val order = mutableStateOf(PodcastEpisodesOrder.DESCENDING)

    @Composable
    fun isDefault(): State<Boolean> {
        return remember {
            derivedStateOf {
                searchQuery.value.isEmpty()
                        && filter.isEmpty()
                        && negativeFilter.isEmpty()
                        && orderBy.value == PodcastEpisodesOrderBy.DATE
                        && order.value == PodcastEpisodesOrder.DESCENDING
            }
        }
    }
}

private val filters = listOf(
    Triple(PodcastEpisodesFilter.PLAYED, R.string.filter_played, R.string.filter_played_inverted),
    Triple(PodcastEpisodesFilter.PAUSED, R.string.filter_paused, R.string.filter_paused_inverted),
    Triple(PodcastEpisodesFilter.NEW, R.string.filter_new, R.string.filter_new_inverted),
    Triple(PodcastEpisodesFilter.FAVORITE, R.string.filter_favorite, R.string.filter_favorite_inverted),
    Triple(PodcastEpisodesFilter.DOWNLOADED, R.string.filter_downloaded, R.string.filter_downloaded_inverted)
)

private val orderByLabels = listOf(
    PodcastEpisodesOrderBy.DATE to R.string.orderby_date,
    PodcastEpisodesOrderBy.TITLE to R.string.orderby_title,
    PodcastEpisodesOrderBy.DURATION to R.string.orderby_duration
)

private val orderLabels = listOf(
    PodcastEpisodesOrder.DESCENDING to R.string.common_descending,
    PodcastEpisodesOrder.ASCENDING to R.string.common_ascending
)

@Composable
fun PodcastSearchFilterOrderBar(
    modifier: Modifier = Modifier,
    state: PodcastSearchFilterOrderBarState
) {
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var showOrder by remember { mutableStateOf(false) }

    var query by remember { mutableStateOf(state.searchQuery.value) }

    LaunchedEffect(query) {
        delay(300)
        state.searchQuery.value = query
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Space.S8)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Space.S8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SearchField(
                modifier = Modifier.weight(1f),
                query = query,
                onQueryChange = { query = it },
                label = stringResource(R.string.common_search),
                icon = Icons.Rounded.Search.painter(),
                clearLabel = stringResource(R.string.common_action_clear),
                clearIcon = Icons.Rounded.Close.painter()
            )

            FilledIconToggleButton(
                checked = showFilters || state.filter.isNotEmpty() || state.negativeFilter.isNotEmpty(),
                onCheckedChange = { showFilters = !showFilters }
            ) {
                Icon(Icons.Rounded.FilterAlt, stringResource(R.string.common_filter))
            }

            Box {
                FilledIconToggleButton(
                    checked = state.order.value != PodcastEpisodesOrder.DESCENDING || state.orderBy.value != PodcastEpisodesOrderBy.DATE,
                    onCheckedChange = { showOrder = true }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Sort, stringResource(R.string.common_order_by))
                }

                ChoiceMenu(
                    expanded = showOrder,
                    onDismiss = { showOrder = false },
                    groups = listOf(
                        orderByLabels.map { (orderBy, label) ->
                            MenuChoice(stringResource(label), state.orderBy.value == orderBy) {
                                state.orderBy.value = orderBy
                            }
                        },
                        orderLabels.map { (order, label) ->
                            MenuChoice(stringResource(label), state.order.value == order) {
                                state.order.value = order
                            }
                        }
                    )
                )
            }
        }

        AnimatedVisibility(showFilters) {
            FilterChips(
                labels = filters.map { stringResource(it.second) } + filters.map { stringResource(it.third) },
                selected = filters.indices.filter { filters[it].first in state.filter }.toSet() +
                        filters.indices.filter { filters[it].first in state.negativeFilter }.map { it + filters.size },
                onToggle = { index ->
                    val filter = filters[index % filters.size].first
                    val (chosen, opposite) = when(index < filters.size) {
                        true -> state.filter to state.negativeFilter
                        false -> state.negativeFilter to state.filter
                    }

                    opposite.remove(filter)
                    if(!chosen.remove(filter)) chosen.add(filter)
                }
            )
        }
    }
}
