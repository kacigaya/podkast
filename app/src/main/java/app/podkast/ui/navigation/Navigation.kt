package app.podkast.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import app.kit.ui.BackCardPage
import app.kit.ui.BackCardTransform
import app.kit.ui.rememberBackCard
import app.podkast.api.db.model.PodcastEpisodeModel
import app.podkast.ui.DetailPaneKey
import app.podkast.ui.route.about.AboutRoute
import app.podkast.ui.route.add.AddPodcastRoute
import app.podkast.ui.route.content.ContinuePlayingRoute
import app.podkast.ui.route.content.LocallyAvailableRoute
import app.podkast.ui.route.content.NewEpisodesRoute
import app.podkast.ui.route.content.SubscriptionsRoute
import app.podkast.ui.route.discover.DiscoverRoute
import app.podkast.ui.route.downloads.DownloadsRoute
import app.podkast.ui.route.history.HistoryRoute
import app.podkast.ui.route.home.HomeRoute
import app.podkast.ui.route.importing.OpmlImportingRoute
import app.podkast.ui.route.library.LibraryRoute
import app.podkast.ui.route.licenses.LicenseTextRoute
import app.podkast.ui.route.licenses.LicensesRoute
import app.podkast.ui.route.list.ListRoute
import app.podkast.ui.route.restore.RestoreRoute
import app.podkast.ui.route.settings.SettingsRoute
import kotlinx.serialization.Serializable

// Routes
@Serializable
open class PodkastNavKey(
    val showNavBar: Boolean = true,
    val showMediaPlayer: Boolean = true
) : NavKey

@Serializable
data object Home : PodkastNavKey()
@Serializable
data object Discover : PodkastNavKey()
@Serializable
data object Library : PodkastNavKey()

@Serializable
data object History : PodkastNavKey(showNavBar = false)
@Serializable
data object Downloads : PodkastNavKey(showNavBar = false)
@Serializable
data object Subscriptions : PodkastNavKey(showNavBar = false)
@Serializable
data object ContinuePlaying : PodkastNavKey(showNavBar = false)
@Serializable
data object NewEpisodes : PodkastNavKey(showNavBar = false)
@Serializable
data object LocallyAvailable : PodkastNavKey(showNavBar = false)

@Serializable
data class List(val listId: Int) : PodkastNavKey(showNavBar = false)

@Serializable
data object AddPodcast : PodkastNavKey(showNavBar = false, showMediaPlayer = false)
@Serializable
data object Settings : PodkastNavKey(showNavBar = false, showMediaPlayer = false)
@Serializable
data object About : PodkastNavKey(showNavBar = false, showMediaPlayer = false)

@Serializable
data class LicenseText(val component: String, val license: String) :
    PodkastNavKey(showNavBar = false, showMediaPlayer = false)

@Serializable
data object Licenses : PodkastNavKey(showNavBar = false, showMediaPlayer = false)
@Serializable
data object Restore : PodkastNavKey(showNavBar = false, showMediaPlayer = false)

@Serializable
data object OpmlImporting : PodkastNavKey(showNavBar = false, showMediaPlayer = false)
@Serializable
data object Unknown : PodkastNavKey()

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun Navigation(
    backStack: NavBackStack<NavKey>,

    onOpenPane: (key: DetailPaneKey) -> Unit,
    onClosePane: () -> Unit,

    onBack: () -> Unit = { },

    onClickPodcast: (origin: String) -> Unit,
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit
) {
    val backCard = rememberBackCard { backStack.size }
    val backCardPage = remember(backCard) {
        NavEntryDecorator<NavKey> { entry -> BackCardPage(backCard) { entry.Content() } }
    }

    NavDisplay(
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), backCardPage),
        backStack = backStack,
        onBack = onBack,
        transitionSpec = {
            (fadeIn(animationSpec = tween(220, delayMillis = 90)) +
                    scaleIn(initialScale = 0.92f, animationSpec = tween(220, delayMillis = 90)))
                .togetherWith(fadeOut(animationSpec = tween(90)))
        },
        popTransitionSpec = {
            (fadeIn(animationSpec = tween(220, delayMillis = 90)) +
                    scaleIn(initialScale = 0.92f, animationSpec = tween(220, delayMillis = 90)))
                .togetherWith(fadeOut(animationSpec = tween(90)))
        },
        predictivePopTransitionSpec = { _ -> BackCardTransform },
        entryProvider = { key ->
            when(key) {
                is Home -> NavEntry(key) {
                    HomeRoute(
                        onSettings = { backStack.add(Settings) },

                        onClickSubscriptions = { backStack.add(Subscriptions) },
                        onClickContinuePlaying = { backStack.add(ContinuePlaying) },
                        onClickNewEpisodes = { backStack.add(NewEpisodes) },
                        onClickLocallyAvailable = { backStack.add(LocallyAvailable) },

                        onClickAddPodcast = { backStack.add(AddPodcast) },
                        onClickImport = { backStack.add(OpmlImporting) },

                        onClickDiscover = { backStack.add(Discover) },

                        onClickPodcast = onClickPodcast,
                        onClickEpisode = onClickEpisode
                    )
                }

                is Discover -> NavEntry(key) {
                    DiscoverRoute(
                        onClickPodcast = { podcast -> onClickPodcast(podcast) }
                    )
                }

                is Library -> NavEntry(key) {
                    LibraryRoute(
                        onClickDownloads = { backStack.add(Downloads) },
                        onClickHistory = { backStack.add(History) },
                        onClickContinuePlaying = { backStack.add(ContinuePlaying) },
                        onClickNewEpisodes = { backStack.add(NewEpisodes) },

                        onClickPodcast = onClickPodcast,
                        onClickEpisode = onClickEpisode,

                        onClickList = {
                            backStack.add(List(it))
                        }
                    )
                }

                is History -> NavEntry(key) {
                    HistoryRoute(
                        onClickEpisode = onClickEpisode
                    ) {
                        backStack.removeLastOrNull()
                    }
                }

                is Downloads -> NavEntry(key) {
                    DownloadsRoute(
                        onClickEpisode = onClickEpisode
                    ) {
                        backStack.removeLastOrNull()
                    }
                }

                is Subscriptions -> NavEntry(key) {
                    SubscriptionsRoute(
                        onClickPodcast = onClickPodcast
                    ) {
                        backStack.removeLastOrNull()
                    }
                }

                is ContinuePlaying -> NavEntry(key) {
                    ContinuePlayingRoute(
                        onClickEpisode = onClickEpisode
                    ) {
                        backStack.removeLastOrNull()
                    }
                }

                is NewEpisodes -> NavEntry(key) {
                    NewEpisodesRoute(
                        onClickEpisode = onClickEpisode
                    ) {
                        backStack.removeLastOrNull()
                    }
                }

                is LocallyAvailable -> NavEntry(key) {
                    LocallyAvailableRoute(
                        onClickPodcast = onClickPodcast
                    ) {
                        backStack.removeLastOrNull()
                    }
                }


                is List -> NavEntry(key) {
                    ListRoute(
                        listId = key.listId,
                        onClickPodcast = onClickPodcast,
                        onClickEpisode = onClickEpisode
                    ) {
                        backStack.removeLastOrNull()
                    }
                }


                is AddPodcast -> NavEntry(key) {
                    AddPodcastRoute(
                        onOpenPodcast = onClickPodcast
                    ) {
                        backStack.removeLastOrNull()
                    }
                }

                is Settings -> NavEntry(key) {
                    SettingsRoute(
                        onAbout = { backStack.add(About) },
                        onPane = {
                            onOpenPane(
                                it
                            )
                        }
                    ) {
                        onClosePane()
                        backStack.removeLastOrNull()
                    }
                }

                is Licenses -> NavEntry(key) {
                    LicensesRoute(
                        onLicense = { component, license ->
                            backStack.add(LicenseText(component, license))
                        }
                    ) {
                        backStack.removeLastOrNull()
                    }
                }

                is LicenseText -> NavEntry(key) {
                    LicenseTextRoute(key.component, key.license) {
                        backStack.removeLastOrNull()
                    }
                }

                is About -> NavEntry(key) {
                    AboutRoute(
                        onLicenses = { backStack.add(Licenses) }
                    ) {
                        backStack.removeLastOrNull()
                    }
                }

                is Restore -> NavEntry(key) {
                    RestoreRoute()
                }

                is OpmlImporting -> NavEntry(key) {
                    OpmlImportingRoute {
                        backStack.removeLastOrNull()
                    }
                }


                else -> NavEntry(Unknown) {
                    Text("Unknown route")
                }
            }
        }
    )
}
