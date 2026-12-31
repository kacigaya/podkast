package app.podkast.ui.discover

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kit.theme.Space
import app.kit.ui.Banner
import app.kit.ui.StatusMessage
import app.podkast.R
import app.podkast.ui.component.common.PodkastSnackbarHost
import app.podkast.ui.component.layout.FloatingMediaPlayerSpacer
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.layout.statusShape
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.helper.rememberOnline
import app.podkast.utils.getCountryCode
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DiscoverRoute(
    onClickPodcast: (origin: String) -> Unit
) {
    val scope = rememberCoroutineScope()

    val context = LocalContext.current

    val settingsRepository = LocalSettingsRepository.current
    val disableApplePodcastsApi = settingsRepository.privacy.disableApplePodcastsApi
        .collectAsState(false)

    if(disableApplePodcastsApi.value) {
        Text("Discover isn't available")
        return
    }

    val defaultCountryCode = remember { getCountryCode(context) }
    val discoverCountryCode = settingsRepository.behavior.getDiscoverCountryCode(defaultCountryCode)
        .collectAsState(defaultCountryCode)

    val db = LocalDatabase.current
    val vm = viewModel { DiscoverViewModel(db) }

    val subscribed by vm.subscriber.subscribed.collectAsState(emptyList())
    val snackbarHostState = remember { SnackbarHostState() }
    val failed = stringResource(R.string.layout_error_title)

    val chipsState = rememberLazyListState()

    val textFieldState = rememberTextFieldState()
    val searchBarState = rememberSearchBarState()

    val pagerState = rememberPagerState { Topics.entries.size }

    LaunchedEffect(pagerState.currentPage) {
        chipsState.animateScrollToItem((pagerState.currentPage - 1).coerceAtLeast(0))
    }

    val online by rememberOnline()

    LaunchedEffect(online) {
        if(online && vm.states[pagerState.currentPage] is State.Error)
            vm.retry(discoverCountryCode.value, pagerState.currentPage)
    }

    val showCountryCodeSelector = remember { mutableStateOf(false) }

    LaunchedEffect(discoverCountryCode.value) {
        vm.updateCountryCode(
            countryCode = discoverCountryCode.value,
            currentPage = pagerState.currentPage
        )
    }

    Scaffold(
        snackbarHost = { PodkastSnackbarHost(snackbarHostState) },
        topBar = {
            DiscoverSearch(
                countryCode = discoverCountryCode.value,

                textFieldState = textFieldState,
                searchBarState = searchBarState,
                actions = {
                    IconButton(
                        onClick = {
                            showCountryCodeSelector.value = true
                        }
                    ) {
                        Icon(
                            Icons.Rounded.Language,
                            contentDescription = stringResource(R.string.common_action_select_country_code)
                        )
                    }
                },

                onClickPodcast = onClickPodcast
            )
        }
    ) { inset ->
        Column(
            Modifier
                .padding(inset)
                .fillMaxSize()
        ) {
            AnimatedVisibility(!online) {
                Banner(
                    modifier = Modifier.padding(Space.S16),
                    title = stringResource(R.string.common_offline),
                    text = stringResource(R.string.route_discover_offline_text),
                    icon = Icons.Rounded.CloudOff.painter()
                )
            }

            LazyRow(
                state = chipsState,
                contentPadding = PaddingValues(horizontal = Space.S16),
                horizontalArrangement = Arrangement.spacedBy(Space.S8)
            ) {
                itemsIndexed(Topics.entries) { index, topic ->
                    val selected = pagerState.currentPage == index

                    FilterChip(
                        selected = selected,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        label = { Text(stringResource(topic.label)) },
                        leadingIcon = if(selected) {
                            { Icon(Icons.Rounded.Check, null, Modifier.size(FilterChipDefaults.IconSize)) }
                        } else null
                    )
                }
            }

            HorizontalPager(
                modifier = Modifier.fillMaxSize(),
                state = pagerState
            ) { index ->
                LaunchedEffect(index) {
                    vm.updatePage(
                        countryCode = discoverCountryCode.value,
                        index = index
                    )
                }

                AnimatedContent(
                    targetState = vm.states[index],
                    modifier = Modifier.fillMaxSize()
                ) { state ->
                    when(state) {
                        is State.Loading -> PodcastListSkeleton()

                        is State.Done -> LazyColumn(
                            contentPadding = PaddingValues(Space.S16),
                            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                        ) {
                            item {
                                Text(
                                    stringResource(R.string.route_discover_top, countryName(state.countryCode)),
                                    Modifier.padding(bottom = Space.S12).semantics { heading() },
                                    style = MaterialTheme.typography.titleLargeEmphasized
                                )
                            }

                            itemsIndexed(state.result, key = { _, item -> item.fetchUrl }) { position, item ->
                                PodcastPreviewRow(
                                    preview = item,
                                    index = position,
                                    count = state.result.size,
                                    ranked = true,
                                    pending = item in vm.subscriber.pending,
                                    onOpenSubscribed = subscribed.find(item::isSameAs)?.let { podcast ->
                                        { onClickPodcast(podcast.origin) }
                                    },
                                    onSubscribe = {
                                        vm.subscriber.subscribe(context, item) {
                                            scope.launch { snackbarHostState.showSnackbar(failed) }
                                        }
                                    },
                                    onClick = { vm.clickPodcastPreview(item) }
                                )
                            }

                            item {
                                Box(
                                    Modifier.fillMaxWidth().padding(top = Space.S16),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PoweredByApplePodcastsBadge()
                                }
                            }

                            item {
                                FloatingMediaPlayerSpacer()
                            }
                        }

                        is State.Error -> StatusMessage(
                            modifier = Modifier.fillMaxSize(),
                            title = stringResource(R.string.layout_error_title),
                            body = state.error,
                            icon = Icons.Rounded.NewReleases.painter(),
                            iconShape = statusShape,
                            animateIcon = true,
                            actionLabel = stringResource(R.string.common_action_try_again),
                            onAction = { vm.retry(discoverCountryCode.value, index) }
                        )
                    }
                }
            }
        }
    }

    PodcastPreviewBottomSheet(
        state = vm.previewBottomSheetState,
        onOpenPodcast = {
            onClickPodcast(it.origin)
        }
    )

    if(showCountryCodeSelector.value) CountryCodeSelectorDialog(
        value = discoverCountryCode.value,
        onValueChange = {
            scope.launch {
                settingsRepository.behavior.setDiscoverCountryCode(it)
            }
        },
        onDismiss = {
            showCountryCodeSelector.value = false
        }
    )
}

private fun countryName(code: String): String = Locale.Builder().setRegion(code).build().displayCountry
