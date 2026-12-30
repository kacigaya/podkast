package app.podkast.ui

import android.annotation.SuppressLint
import android.os.Parcelable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarExitDirection
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.VerticalDragHandle
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldPaneScope
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldRole
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import app.kit.ui.AdaptiveNavigation
import app.podkast.ui.component.common.SwitchableDynamicMaterialExpressiveTheme
import app.podkast.ui.component.media.FloatingMediaPlayer
import app.podkast.ui.component.media.FloatingMediaPlayerHeight
import app.podkast.ui.component.media.LocalFloatingMediaPlayerHeight
import app.podkast.ui.dialog.bottomsheet.media.MediaPlayerBottomSheet
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.navigation.Home
import app.podkast.ui.navigation.NavBarItems
import app.podkast.ui.navigation.Navigation
import app.podkast.ui.navigation.PodkastNavKey
import app.podkast.ui.route.settings.SettingsPane
import app.podkast.ui.route.settings.SettingsPaneKey
import app.podkast.ui.view.model.PodcastDetailView
import app.podkast.ui.view.model.PodcastEpisodeDetailView
import app.podkast.ui.vm.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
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

val enterSpec = fadeIn(animationSpec = tween(220, delayMillis = 90)) +
        scaleIn(initialScale = 0.92f, animationSpec = tween(220, delayMillis = 90))

val exitSpec = fadeOut(animationSpec = tween(90))


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(
    ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalMaterial3Api::class
)
@Composable
fun Main(
    deepLink: DeepLink?
) {
    val scope = rememberCoroutineScope()

    val db = LocalDatabase.current
    val vm = viewModel(key = "MAIN") {
        MainViewModel(
            db = db,
            defaultShowMediaPlayerBottomSheet = false
        )
    }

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

    LaunchedEffect(Unit) {
        if(deepLink?.detailPaneKey != null)
            listDetailNavigator.navigateTo(ThreePaneScaffoldRole.Primary, deepLink.detailPaneKey)

        if(deepLink?.showMediaPlayerBottomSheet == true) {
            delay(500)
            vm.showMediaPlayerBottomSheet.value = true
        }
    }

    val navKey = backStack.last() as? PodkastNavKey
    val wide = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } >= 600.dp
    val showNavBar = wide || navKey?.showNavBar != false
            && listDetailNavigator.scaffoldValue.primary == PaneAdaptedValue.Hidden
    val navBarScroll = FloatingToolbarDefaults.exitAlwaysScrollBehavior(FloatingToolbarExitDirection.Bottom)

    LaunchedEffect(showNavBar) {
        val state = navBarScroll.state
        val hidden = snapshotFlow { state.offsetLimit }.first { it > -Float.MAX_VALUE }

        animate(state.offset, if(showNavBar) 0f else hidden) { value, _ -> state.offset = value }
    }

    val disableApplePodcastsApi by LocalSettingsRepository.current.privacy.disableApplePodcastsApi
        .collectAsState(false)

    val floatingMediaPlayerHeightAnimation = remember { Animatable(0f) }

    AdaptiveNavigation(
        tabs = NavBarItems.entries
            .filterNot { disableApplePodcastsApi && it == NavBarItems.DISCOVER }
            .map { item ->
                Triple(item, stringResource(item.label)) { Icon(item.icon, null) }
            },
        selected = NavBarItems.entries.find { it.navKey == navKey },
        onSelect = {
            backStack.add(it.navKey)
            listDetailBack()
        },
        scrollBehavior = navBarScroll
    ) { navBarPadding ->
        val navBarHeight by animateDpAsState(
            if(showNavBar) navBarPadding.calculateBottomPadding() else 0.dp,
            MaterialTheme.motionScheme.defaultSpatialSpec()
        )

        Scaffold(
            floatingActionButton = {
                FloatingMediaPlayer(
                    modifier = Modifier.padding(bottom = navBarHeight.coerceAtLeast(0.dp)),
                    hide = !wide && navKey?.showMediaPlayer == false,
                    showMediaPlayerBottomSheet = vm.showMediaPlayerBottomSheet.value,
                    onMediaPlayerShownChange = {

                        scope.launch {
                            floatingMediaPlayerHeightAnimation.animateTo(
                                if(it)
                                    1f
                                else
                                    0f
                            )
                        }
                    },
                    onClick = {
                        vm.showMediaPlayerBottomSheet.value = true
                    }
                )
            }
        ) {
            CompositionLocalProvider(
                LocalFloatingMediaPlayerHeight provides (FloatingMediaPlayerHeight + 16.dp)
                        * floatingMediaPlayerHeightAnimation.value + navBarHeight.coerceAtLeast(0.dp)
            ) {
                NavigableListDetailPaneScaffold(
                    defaultBackBehavior = BackNavigationBehavior.PopLatest,
                    navigator = listDetailNavigator,
                    listPane = {
                        AnimatedPane(
                            enterTransition = enterSpec,
                            exitTransition = exitSpec
                        ) {
                            Navigation(
                                backStack = backStack,

                                onOpenPane = {
                                    scope.launch {
                                        listDetailNavigator.navigateTo(
                                            pane = ThreePaneScaffoldRole.Primary,
                                            contentKey = it
                                        )
                                    }
                                },
                                onClosePane = {
                                    if(listDetailNavigator.canNavigateBack(BackNavigationBehavior.PopUntilScaffoldValueChange)) {
                                        scope.launch {
                                            listDetailNavigator.navigateBack(
                                                BackNavigationBehavior.PopUntilScaffoldValueChange
                                            )
                                        }
                                    }
                                },

                                onBack = {
                                    if(listDetailNavigator.canNavigateBack(BackNavigationBehavior.PopUntilScaffoldValueChange)) {
                                        listDetailBack()
                                    } else {
                                        backStack.removeLastOrNull()
                                    }
                                },

                                onClickPodcast = { origin ->
                                    scope.launch {
                                        listDetailNavigator.navigateTo(
                                            pane = ThreePaneScaffoldRole.Primary,
                                            contentKey = DetailPaneKey.PodcastKey(
                                                origin = origin
                                            )
                                        )
                                    }
                                },
                                onClickEpisode = { episode ->
                                    scope.launch {
                                        listDetailNavigator.navigateTo(
                                            pane = ThreePaneScaffoldRole.Primary,
                                            contentKey = DetailPaneKey.EpisodeKey(
                                                episodeOrigin = episode.origin,
                                                episodeId = episode.id
                                            )
                                        )
                                    }
                                }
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

        if(vm.showMediaPlayerBottomSheet.value) MediaPlayerBottomSheet(
            onOpenEpisode = { origin, id ->
                vm.showMediaPlayerBottomSheet.value = false

                scope.launch {
                    listDetailNavigator.navigateTo(
                        pane = ThreePaneScaffoldRole.Primary,
                        contentKey = DetailPaneKey.EpisodeKey(
                            episodeOrigin = origin,
                            episodeId = id
                        )
                    )
                }
            },
            onDismiss = { vm.showMediaPlayerBottomSheet.value = false }
        )
    }
}

@OptIn(
    ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalMaterial3Api::class
)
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
                    enterTransition = enterSpec,
                    exitTransition = exitSpec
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
                        enterTransition = enterSpec,
                        exitTransition = exitSpec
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
                        enterTransition = enterSpec,
                        exitTransition = exitSpec
                    ) {
                        SwitchableDynamicMaterialExpressiveTheme(
                            enable = enableArtworkColors.value,
                            seedColor = Color(bundle.episode.imageSeedColor)
                        ) {
                            PodcastEpisodeDetailView(
                                bundle = bundle,
                                parent = podcast.value,
                                showParentLink = true,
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
