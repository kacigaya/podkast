package app.podkast.ui.discover

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.ExpandedFullScreenContainedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kit.theme.Space
import app.kit.ui.StatusMessage
import app.podkast.R
import app.podkast.ui.component.common.CommonSearchInputField
import app.podkast.ui.component.common.plainSearchColors
import app.podkast.ui.component.layout.painter
import app.podkast.ui.helper.LocalDatabase
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DiscoverSearch(
    countryCode: String,

    searchBarState: SearchBarState = rememberSearchBarState(),
    textFieldState: TextFieldState = rememberTextFieldState(),
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable (RowScope.() -> Unit)? = null,

    onClickPodcast: (origin: String) -> Unit
) {
    val scope = rememberCoroutineScope()

    val db = LocalDatabase.current

    val vm = viewModel(key = countryCode) { DiscoverSearchViewModel(countryCode, db) }

    val colors = plainSearchColors()

    AppBarWithSearch(
        state = searchBarState,
        shape = RectangleShape,
        colors = colors,
        contentPadding = PaddingValues(horizontal = 8.dp),
        inputField = {
            CommonSearchInputField(
                enabled = searchBarState.currentValue == SearchBarValue.Expanded,
                textFieldState = textFieldState,
                searchBarState = searchBarState,
                onSearch = { vm.search(it) }
            )
        },
        navigationIcon = navigationIcon,
        actions = actions
    )

    ExpandedFullScreenContainedSearchBar(
        state = searchBarState,
        inputField = {
            CommonSearchInputField(
                enabled = searchBarState.currentValue == SearchBarValue.Expanded,
                textFieldState = textFieldState,
                searchBarState = searchBarState,
                onSearch = { vm.search(it) }
            )
        },
        colors = colors.searchBarColors,
    ) {
        Box(
            Modifier.fillMaxSize()
        ) {
            SearchContent(
                vm = vm,
                onOpenSubscribed = {
                    scope.launch {
                        searchBarState.animateToCollapsed()
                        onClickPodcast(it)
                    }
                }
            )
        }
    }

    PodcastPreviewBottomSheet(
        state = vm.podcastPreviewBottomSheetState,
        onOpenPodcast = {
            scope.launch {
                searchBarState.animateToCollapsed()
                onClickPodcast(it.origin)
            }
        }
    )
}

@Composable
private fun BoxScope.SearchContent(
    vm: DiscoverSearchViewModel,
    onOpenSubscribed: (origin: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val subscribed by vm.subscriber.subscribed.collectAsState(emptyList())
    val snackbarHostState = remember { SnackbarHostState() }
    val failed = stringResource(R.string.layout_error_title)

    AnimatedContent(
        targetState = vm.state.value
    ) { state ->
        when(state) {
            is DiscoverSearchState.Idle -> {
                StatusMessage(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(R.string.route_discover_search_title),
                    body = stringResource(R.string.route_discover_search_text),
                    icon = Icons.Rounded.Explore.painter()
                )
            }

            is DiscoverSearchState.Loading -> {
                PodcastListSkeleton()
            }

            is DiscoverSearchState.Empty -> {
                StatusMessage(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(R.string.route_discover_search_empty_title),
                    body = stringResource(R.string.route_discover_search_empty_text),
                    icon = Icons.Rounded.SearchOff.painter()
                )
            }

            is DiscoverSearchState.Done -> {
                LazyColumn(
                    state = vm.listState,
                    contentPadding = PaddingValues(vertical = Space.S8),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                ) {
                    itemsIndexed(state.result) { index, item ->
                        PodcastPreviewRow(
                            preview = item,
                            index = index,
                            count = state.result.size,
                            pending = item in vm.subscriber.pending,
                            onOpenSubscribed = subscribed.find(item::isSameAs)?.let { podcast ->
                                { onOpenSubscribed(podcast.origin) }
                            },
                            onSubscribe = {
                                vm.subscriber.subscribe(context, item) {
                                    scope.launch { snackbarHostState.showSnackbar(failed) }
                                }
                            },
                            onClick = { vm.podcastPreviewBottomSheetState.show(item) }
                        )
                    }

                    item {
                        Box(
                            Modifier.fillMaxWidth().padding(vertical = Space.S16),
                            contentAlignment = Alignment.Center
                        ) {
                            PoweredByApplePodcastsBadge()
                        }
                    }
                }
            }

            is DiscoverSearchState.Error -> {
                StatusMessage(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(R.string.layout_error_title),
                    body = state.error,
                    icon = Icons.Rounded.NewReleases.painter()
                )
            }
        }
    }

    SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
}
