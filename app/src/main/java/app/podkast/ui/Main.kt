package app.podkast.ui

import android.os.Parcelable
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.VerticalDragHandle
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldPaneScope
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldRole
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.component.motion.overEnter
import app.podkast.ui.component.motion.overExit
import app.podkast.ui.component.motion.underEnter
import app.podkast.ui.component.motion.underExit
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.navigation.AppScaffold
import app.podkast.ui.navigation.Home
import app.podkast.ui.navigation.NavBarItems
import app.podkast.ui.navigation.Navigation
import app.podkast.ui.navigation.PodkastNavKey
import app.podkast.ui.podcast.PodcastDetailView
import app.podkast.ui.podcast.PodcastEpisodeDetailView
import app.podkast.ui.settings.SettingsPane
import app.podkast.ui.settings.SettingsPaneKey
import app.podkast.ui.theme.SwitchableDynamicMaterialExpressiveTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
open class DetailPaneKey : Parcelable {
    @Serializable
    open class PodcastKey(
        val origin: String
    ) : DetailPaneKey()

    @Serializable
    class PodcastEpisodeKey(
        val episodeOrigin: String,
        val episodeId: String
    ) : PodcastKey(episodeOrigin)

    @Serializable
    class EpisodeKey(
        val episodeOrigin: String,
        val episodeId: String
    ) : DetailPaneKey()
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun Main(
    deepLink: DeepLink?
) {
    val scope = rememberCoroutineScope()

    val db = LocalDatabase.current
    val vm = viewModel(key = "MAIN") { MainViewModel(db) }
    val player = viewModel<MediaPlayerViewModel>()

    val disableApplePodcastsApi by LocalSettingsRepository.current.privacy.disableApplePodcastsApi
        .collectAsState(false)

    val backStack = rememberNavBackStack(deepLink?.route ?: Home)

    val listDetailNavigator = rememberListDetailPaneScaffoldNavigator<DetailPaneKey>()

    fun listDetailBack() {
        scope.launch {
            if(!listDetailNavigator.canNavigateBack(BackNavigationBehavior.PopUntilScaffoldValueChange)) return@launch
            listDetailNavigator.navigateBack(
                BackNavigationBehavior.PopUntilScaffoldValueChange
            )
        }
    }

    fun openDetail(key: DetailPaneKey) {
        scope.launch { listDetailNavigator.navigateTo(ThreePaneScaffoldRole.Primary, key) }
    }

    LaunchedEffect(Unit) {
        if(deepLink?.detailPaneKey != null)
            listDetailNavigator.navigateTo(ThreePaneScaffoldRole.Primary, deepLink.detailPaneKey)

        if(deepLink?.showMediaPlayerBottomSheet == true) {
            delay(500)
            vm.showPlayer.value = true
        }
    }

    val navKey = backStack.lastOrNull() as? PodkastNavKey
    val tabs = NavBarItems.entries.filterNot { disableApplePodcastsApi && it == NavBarItems.DISCOVER }
    val selectedTab = tabs.find { tab -> tab.navKey == backStack.lastOrNull { key -> tabs.any { it.navKey == key } } }
        ?: NavBarItems.HOME

    AppScaffold(
        player = player,
        tabs = tabs,
        selectedTab = selectedTab,
        page = navKey to listDetailNavigator.currentDestination?.contentKey,
        showBars = navKey?.showBars != false,
        open = vm.showPlayer.value,
        onOpenChange = { vm.showPlayer.value = it },
        onSelectTab = {
            backStack.clear()
            backStack.add(Home)
            if(it != NavBarItems.HOME) backStack.add(it.navKey)
            listDetailBack()
        },
        onOpenEpisode = { origin, id ->
            vm.showPlayer.value = false
            openDetail(DetailPaneKey.EpisodeKey(origin, id))
        },
        onOpenPodcast = { origin ->
            vm.showPlayer.value = false
            openDetail(DetailPaneKey.PodcastKey(origin))
        }
    ) {
        NavigableListDetailPaneScaffold(
            defaultBackBehavior = BackNavigationBehavior.PopLatest,
            navigator = listDetailNavigator,
            listPane = {
                AnimatedPane(
                    enterTransition = underEnter,
                    exitTransition = underExit
                ) {
                    Navigation(
                        backStack = backStack,

                        onOpenPane = { openDetail(it) },
                        onClosePane = { listDetailBack() },

                        onBack = {
                            if(listDetailNavigator.canNavigateBack(BackNavigationBehavior.PopUntilScaffoldValueChange)) {
                                listDetailBack()
                            } else {
                                backStack.removeLastOrNull()
                            }
                        },

                        onClickPodcast = { openDetail(DetailPaneKey.PodcastKey(it)) },
                        onClickEpisode = { openDetail(DetailPaneKey.EpisodeKey(it.origin, it.id)) }
                    )
                }
            },
            detailPane = {
                DetailPane(
                    vm = vm,
                    scaffoldNavigator = listDetailNavigator,
                    backStack = backStack
                )
            },
            paneExpansionState = rememberPaneExpansionState(
                keyProvider = listDetailNavigator.scaffoldValue,
                anchors = listOf(
                    PaneExpansionAnchor.Proportion(0f),
                    PaneExpansionAnchor.Proportion(0.3f),
                    PaneExpansionAnchor.Proportion(0.5f),
                    PaneExpansionAnchor.Proportion(0.7f),
                )
            ),
            paneExpansionDragHandle = { state ->
                val interactionSource = remember { MutableInteractionSource() }
                VerticalDragHandle(
                    modifier = Modifier.paneExpansionDraggable(
                        state,
                        LocalMinimumInteractiveComponentSize.current,
                        interactionSource
                    ),
                    interactionSource = interactionSource
                )
            }
        )
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun ThreePaneScaffoldPaneScope.DetailPane(
    vm: MainViewModel,
    scaffoldNavigator: ThreePaneScaffoldNavigator<DetailPaneKey>,
    backStack: NavBackStack<NavKey>
) {
    val settingsRepository = LocalSettingsRepository.current

    val enableArtworkColors = settingsRepository.appearance.enableArtworkColors
        .collectAsState(true)

    val scope = rememberCoroutineScope()

    scaffoldNavigator.currentDestination?.contentKey?.let { contentKey ->
        when(contentKey) {
            is SettingsPaneKey -> {
                AnimatedPane(
                    modifier = Modifier.zIndex(1f),
                    enterTransition = overEnter,
                    exitTransition = overExit
                ) {
                    SettingsPane(

                        contentKey = contentKey,
                        backStack = backStack,
                        onClose = {
                            scope.launch {
                                scaffoldNavigator.navigateBack(BackNavigationBehavior.PopUntilScaffoldValueChange)
                            }
                        }
                    )
                }
            }

            is DetailPaneKey.PodcastKey -> {
                val podcast = vm.fetchPodcast(contentKey.origin)
                    .collectAsState(null)

                podcast.value?.let { podcast ->
                    AnimatedPane(
                        modifier = Modifier.zIndex(1f),
                        enterTransition = overEnter,
                        exitTransition = overExit
                    ) {
                        SwitchableDynamicMaterialExpressiveTheme(
                            enable = enableArtworkColors.value,
                            seedColor = Color(podcast.imageSeedColor)
                        ) {
                            val displayBundle = remember { mutableStateOf(false) }
                            val episodeId = remember { mutableStateOf<String?>(null) }

                            val bundle = episodeId.value?.let {
                                vm.fetchEpisode(it)
                                    .collectAsState(null)
                            }

                            LaunchedEffect(contentKey, bundle?.value) {
                                if(contentKey is DetailPaneKey.PodcastEpisodeKey)
                                    episodeId.value = contentKey.episodeId

                                displayBundle.value = bundle?.value != null
                                        && contentKey is DetailPaneKey.PodcastEpisodeKey
                            }

                            AnimatedContent(
                                targetState = displayBundle.value
                            ) { isBundle ->
                                when(isBundle) {
                                    false -> PodcastDetailView(
                                        podcast = podcast,
                                        playerOpen = vm.showPlayer.value,
                                        onBack = {
                                            scope.launch {
                                                scaffoldNavigator.navigateBack(
                                                    backNavigationBehavior = BackNavigationBehavior.PopLatest
                                                )
                                            }
                                        },
                                        onClickEpisode = { episode ->
                                            scope.launch {
                                                scaffoldNavigator.navigateTo(
                                                    pane = ThreePaneScaffoldRole.Primary,
                                                    contentKey = DetailPaneKey.PodcastEpisodeKey(
                                                        episodeOrigin = podcast.origin,
                                                        episodeId = episode.id
                                                    )
                                                )
                                            }
                                        }
                                    )

                                    true -> PodcastEpisodeDetailView(
                                        bundle = bundle!!.value!!,
                                        parent = podcast,
                                        onShowParent = {
                                            scope.launch {
                                                scaffoldNavigator.navigateBack(
                                                    backNavigationBehavior = BackNavigationBehavior.PopLatest
                                                )
                                            }
                                        },
                                        onBack = {
                                            scope.launch {
                                                scaffoldNavigator.navigateBack(
                                                    backNavigationBehavior = BackNavigationBehavior.PopLatest
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            is DetailPaneKey.EpisodeKey -> {
                val bundle = vm.fetchEpisode(contentKey.episodeId)
                    .collectAsState(null)

                val podcast = vm.fetchPodcast(contentKey.episodeOrigin)
                    .collectAsState(null)

                bundle.value?.let { bundle ->
                    AnimatedPane(
                        modifier = Modifier.zIndex(1f),
                        enterTransition = overEnter,
                        exitTransition = overExit
                    ) {
                        SwitchableDynamicMaterialExpressiveTheme(
                            enable = enableArtworkColors.value,
                            seedColor = Color(bundle.episode.imageSeedColor)
                        ) {
                            PodcastEpisodeDetailView(
                                bundle = bundle,
                                parent = podcast.value,
                                onShowParent = {
                                    scope.launch {
                                        scaffoldNavigator.navigateTo(
                                            pane = ThreePaneScaffoldRole.Primary,
                                            contentKey = DetailPaneKey.PodcastKey(
                                                origin = contentKey.episodeOrigin
                                            )
                                        )
                                    }
                                },
                                onBack = {
                                    scope.launch {
                                        scaffoldNavigator.navigateBack(
                                            backNavigationBehavior = BackNavigationBehavior.PopLatest
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
