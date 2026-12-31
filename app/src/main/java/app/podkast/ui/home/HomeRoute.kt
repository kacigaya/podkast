package app.podkast.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import app.kit.ui.ActionSheet
import app.kit.ui.SheetAction
import app.kit.ui.StatusMessage
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.ui.component.button.TopBarButton
import app.podkast.ui.component.layout.FloatingMediaPlayerSpacer
import app.podkast.ui.component.layout.OverPage
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.podcast.PodcastCard
import app.podkast.ui.component.podcast.SubscriptionCard
import app.podkast.ui.downloads.DownloadsViewModel
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.helper.PagerScaffold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRoute(
    onSettings: () -> Unit,

    onClickSubscriptions: () -> Unit,
    onClickContinuePlaying: () -> Unit,
    onClickNewEpisodes: () -> Unit,
    onClickDownloads: () -> Unit,
    onClickLocallyAvailable: () -> Unit,

    onClickAddPodcast: () -> Unit,
    onClickImport: () -> Unit,

    onClickDiscover: () -> Unit,

    onClickPodcast: (origin: String) -> Unit,
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit
) {
    val db = LocalDatabase.current

    val settingsRepository = LocalSettingsRepository.current

    val useAlternativeBranding = settingsRepository.appearance.useAlternativeBranding
        .collectAsState(false)

    val subscriptionsVm = viewModel { SubscriptionsViewModel(db) }
    val continuePlayingVm = viewModel { ContinuePlayingViewModel(db) }
    val newEpisodesVm = viewModel { NewEpisodesViewModel(db) }
    val downloadsVm = viewModel { DownloadsViewModel(db) }
    val locallyAvailableVm = viewModel { LocallyAvailableViewModel(db) }

    val subscriptionsPager = subscriptionsVm.subscriptions.collectAsLazyPagingItems()
    val continuePlayingPager = continuePlayingVm.continuePlaying.collectAsLazyPagingItems()
    val newEpisodesPager = newEpisodesVm.newEpisodes.collectAsLazyPagingItems()
    val downloadsPager = downloadsVm.downloads.collectAsLazyPagingItems()
    val locallyAvailablePager = locallyAvailableVm.locallyAvailable.collectAsLazyPagingItems()

    val loaded = remember { mutableStateOf(false) }
    LaunchedEffect(
        subscriptionsPager.loadState.isIdle,
        continuePlayingPager.loadState.isIdle,
        newEpisodesPager.loadState.isIdle,
        downloadsPager.loadState.isIdle,
        locallyAvailablePager.loadState.isIdle
    ) {
        if(!subscriptionsPager.loadState.isIdle) return@LaunchedEffect
        if(!continuePlayingPager.loadState.isIdle) return@LaunchedEffect
        if(!newEpisodesPager.loadState.isIdle) return@LaunchedEffect
        if(!downloadsPager.loadState.isIdle) return@LaunchedEffect
        if(!locallyAvailablePager.loadState.isIdle) return@LaunchedEffect
        loaded.value = true
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val listState = rememberLazyListState()

    var showAddMenu by remember { mutableStateOf(false) }
    val disableApplePodcastsApi by settingsRepository.privacy.disableApplePodcastsApi
        .collectAsState(false)

    Scaffold(
        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                scrollBehavior = scrollBehavior,
                title = {
                    Icon(
                        painterResource(R.drawable.ic_notification_icon),
                        stringResource(
                            if(useAlternativeBranding.value) R.string.app_name_alternative else R.string.app_name
                        ),
                        Modifier.offset(x = (-6).dp).size(40.dp).graphicsLayer {
                            scaleX = 1f - 0.18f * scrollBehavior.state.overlappedFraction
                            scaleY = scaleX
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        },
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    TopBarButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.route_add_podcast),
                        onClick = { showAddMenu = true }
                    )

                    TopBarButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.route_settings),
                        onClick = onSettings
                    )
                }
            )
        }
    ) { inset ->
        Box(
            Modifier
                .padding(inset)
                .fillMaxSize()
        ) {
            PagerScaffold(
                subscriptionsPager,
                continuePlayingPager,
                newEpisodesPager,
                locallyAvailablePager,
                isEmpty = {
                    StatusMessage(
                        modifier = Modifier.fillMaxSize(),
                        title = stringResource(R.string.route_home_empty_title),
                        body = stringResource(R.string.route_home_empty_text),
                        icon = painterResource(R.drawable.ic_notification_icon),
                        actionLabel = stringResource(R.string.route_discover),
                        onAction = onClickDiscover
                    )
                }
            ) {
                if(loaded.value) LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = listState
                ) {
                    if(continuePlayingPager.itemCount > 0) item(
                        key = "CONTINUE_PLAYING"
                    ) {
                        Section(
                            modifier = Modifier.animateItem(),
                            title = stringResource(R.string.route_continue_playing),
                            onShowAll = onClickContinuePlaying
                        ) { ContinuePlayingDeck(continuePlayingPager, onClickEpisode) }
                    }

                    if(newEpisodesPager.itemCount > 0) item(
                        key = "NEW_EPISODES"
                    ) {
                        EpisodeSection(
                            modifier = Modifier.animateItem(),
                            title = stringResource(R.string.route_new_episodes),
                            episodes = newEpisodesPager.first(4),
                            onShowAll = onClickNewEpisodes,
                            onClickEpisode = onClickEpisode
                        )
                    }

                    if(subscriptionsPager.itemCount > 0) item(
                        key = "SUBSCRIPTIONS"
                    ) {
                        CarouselSection(
                            modifier = Modifier.animateItem(),
                            title = stringResource(R.string.route_subscriptions),
                            onShowAll = onClickSubscriptions
                        ) {
                            items(subscriptionsPager.itemCount) {
                                val bundle = subscriptionsPager[it] ?: return@items

                                SubscriptionCard(
                                    modifier = Modifier.animateItem(),
                                    bundle = bundle,
                                    onClick = { onClickPodcast(bundle.podcast.origin) }
                                )
                            }
                        }
                    }

                    if(downloadsPager.itemCount > 0) item(
                        key = "DOWNLOADS"
                    ) {
                        EpisodeSection(
                            modifier = Modifier.animateItem(),
                            title = stringResource(R.string.route_downloads),
                            episodes = downloadsPager.first(3)
                                .map { PodcastEpisodeBundle(it.episode, it.playState, it.download) },
                            onShowAll = onClickDownloads,
                            onClickEpisode = onClickEpisode
                        )
                    }

                    if(locallyAvailablePager.itemCount > 0) item(
                        key = "LOCALLY_AVAILABLE"
                    ) {
                        CarouselSection(
                            modifier = Modifier.animateItem(),
                            title = stringResource(R.string.route_locally_available),
                            onShowAll = onClickLocallyAvailable
                        ) {
                            items(locallyAvailablePager.itemCount) {
                                val podcast = locallyAvailablePager[it] ?: return@items

                                PodcastCard(
                                    modifier = Modifier.animateItem(),
                                    podcast = podcast,
                                    onClick = { onClickPodcast(podcast.origin) }
                                )
                            }
                        }
                    }

                    item {
                        FloatingMediaPlayerSpacer(16.dp)
                    }
                }
            }
        }
    }

    if(showAddMenu) OverPage {
        ActionSheet(
            title = stringResource(R.string.route_add_podcast),
            actions = listOfNotNull(
                SheetAction(
                    stringResource(R.string.route_discover),
                    Icons.Rounded.Explore.painter(),
                    onClick = onClickDiscover
                ).takeUnless { disableApplePodcastsApi },
                SheetAction(
                    stringResource(R.string.common_rss_feed_address),
                    Icons.Rounded.RssFeed.painter(),
                    onClick = onClickAddPodcast
                ),
                SheetAction(
                    stringResource(R.string.route_import_ompl),
                    Icons.Rounded.UploadFile.painter(),
                    onClick = onClickImport
                )
            ),
            onDismiss = { showAddMenu = false }
        )
    }
}

@Composable
private fun <T : Any> LazyPagingItems<T>.first(count: Int): List<T> =
    (0 until itemCount.coerceAtMost(count)).mapNotNull { this[it] }
