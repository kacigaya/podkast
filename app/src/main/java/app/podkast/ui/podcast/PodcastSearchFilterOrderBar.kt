package app.podkast.ui.podcast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import app.kit.theme.Space
import app.kit.ui.ChoiceMenu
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

    /** Goes from no filter to "only these", then to "not these", then back to no filter. */
    fun cycle(item: PodcastEpisodesFilter) {
        when {
            filter.remove(item) -> negativeFilter.add(item)
            !negativeFilter.remove(item) -> filter.add(item)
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
    var showSearch by rememberSaveable { mutableStateOf(state.searchQuery.value.isNotEmpty()) }
    var showOrder by remember { mutableStateOf(false) }

    var query by remember { mutableStateOf(state.searchQuery.value) }

    LaunchedEffect(query) {
        delay(300)
        state.searchQuery.value = query
    }

    Column(modifier) {
        Row(
            Modifier.padding(end = Space.S8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = Space.S16),
                horizontalArrangement = Arrangement.spacedBy(Space.S8)
            ) {
                items(filters) { (filter, only, not) ->
                    val excluded = filter in state.negativeFilter
                    val selected = excluded || filter in state.filter

                    FilterChip(
                        selected = selected,
                        onClick = { state.cycle(filter) },
                        label = { Text(stringResource(if(excluded) not else only)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color.Transparent,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                        ),
                        border = null,
                        leadingIcon = if(selected) {
                            {
                                Icon(
                                    if(excluded) Icons.Rounded.Remove else Icons.Rounded.Check,
                                    null,
                                    Modifier.size(FilterChipDefaults.IconSize)
                                )
                            }
                        } else null
                    )
                }
            }

            IconToggleButton(
                checked = showSearch,
                onCheckedChange = {
                    showSearch = it
                    if(!it) query = ""
                }
            ) {
                Icon(Icons.Rounded.Search, stringResource(R.string.common_search))
            }

            Box {
                IconToggleButton(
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

        AnimatedVisibility(showSearch) {
            SearchField(
                modifier = Modifier.fillMaxWidth().padding(horizontal = Space.S16, vertical = Space.S8),
                query = query,
                onQueryChange = { query = it },
                label = stringResource(R.string.common_search),
                icon = Icons.Rounded.Search.painter(),
                clearLabel = stringResource(R.string.common_action_clear),
                clearIcon = Icons.Rounded.Close.painter()
            )
        }
    }
}
