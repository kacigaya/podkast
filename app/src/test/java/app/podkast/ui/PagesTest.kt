package app.podkast.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaMetadata
import app.podkast.AppActivity
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.episode.PodcastEpisodePlayStateModel
import app.podkast.api.db.model.list.ListModel
import app.podkast.api.model.PodcastPreviewModel
import app.podkast.fixtures.ScreenTest
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.component.media.SourceTypeState
import app.podkast.ui.discover.PodcastPreviewView
import app.podkast.ui.history.HistoryRoute
import app.podkast.ui.home.ContinuePlayingRoute
import app.podkast.ui.home.LocallyAvailableRoute
import app.podkast.ui.home.NewEpisodesRoute
import app.podkast.ui.home.SubscriptionsRoute
import app.podkast.ui.list.ListCreateBottomSheet
import app.podkast.ui.list.ListEditBottomSheet
import app.podkast.ui.list.ListEditBottomSheetState
import app.podkast.ui.list.ListRoute
import app.podkast.ui.player.MediaPlayerBottomSheet
import app.podkast.ui.podcast.PodcastDetailView
import app.podkast.ui.podcast.PodcastEpisodeDetailView
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.robolectric.Robolectric

@OptIn(ExperimentalTestApi::class)
class PagesTest : ScreenTest() {

    private fun check(name: String, text: String, content: @Composable () -> Unit) {
        showPage(content)
        waitFor(text)
        capture(name)
    }

    private fun waitForState(id: String = "episode-0", condition: (PodcastEpisodePlayStateModel) -> Boolean) =
        rule.waitUntil(10_000) { runBlocking { condition(db.podcastEpisodePlayStates().get(id)) } }

    private fun createList() = runBlocking {
        db.lists().create(ListModel(name = "Commute", description = "For the train")).toInt()
    }

    @Test
    fun continuePlaying() {
        runBlocking { repeat(2) { db.podcastEpisodePlayStates().set("episode-$it", 600, false, 100L - it) } }
        check("continue-playing", "Episode number 0") { ContinuePlayingRoute(onClickEpisode = { }, onBack = { }) }

        rule.onNodeWithText("Episode number 0").performTouchInput { swipeRight() }
        waitForState { it.played && it.state == 600 }
        waitFor("Undo")
        rule.onNodeWithText("Undo").performClick()
        waitForState { !it.played && it.state == 600 }

        rule.onNodeWithText("Episode number 1").performTouchInput { swipeLeft() }
        waitForState("episode-1") { !it.played && it.state == 0 }
    }

    @Test
    fun continuePlayingEmpty() =
        check("continue-playing-empty", "All caught up") { ContinuePlayingRoute(onClickEpisode = { }, onBack = { }) }

    @Test
    fun newEpisodes() =
        check("new-episodes", "Episode number 0") { NewEpisodesRoute(onClickEpisode = { }, onBack = { }) }

    @Test
    fun history() {
        runBlocking { repeat(2) { db.podcastHistory().insert(podcast.origin, "episode-$it", 1_600_000_000_000L - it) } }
        check("history", "Older") { HistoryRoute(onClickEpisode = { }, onBack = { }) }
    }

    @Test
    fun list() {
        val id = createList()
        runBlocking {
            db.listItems().addListItemAndRefreshItemCount(id, "episode-0", false, 0)
            db.listItems().addListItemAndRefreshItemCount(id, podcast.origin, true, 1)
        }
        check("list", "Episode number 0") {
            ListRoute(id, onClickPodcast = { }, onClickEpisode = { }, onBack = { })
        }
    }

    @Test
    fun listCreate() {
        check("list-create", "Create new list") { ListCreateBottomSheet { } }

        rule.onNodeWithText("Name").performTextInput("Evening")
        rule.onNodeWithText("Description").performTextInput("Quiet")
        rule.onNodeWithText("Create").performClick()
        rule.waitUntil(10_000) {
            runBlocking { db.lists().get(1).first() }?.let { it.name to it.description } == "Evening" to "Quiet"
        }
    }

    @Test
    fun listEdit() {
        val id = createList()
        val state = ListEditBottomSheetState().apply { show(id) }
        check("list-edit", "Commute") { ListEditBottomSheet(state) }

        rule.onNodeWithText("Commute").performTextReplacement("Walk")
        rule.onNodeWithText("Edit").performClick()
        rule.waitUntil(10_000) { runBlocking { db.lists().get(id).first() }?.name == "Walk" }
    }

    @Test
    fun locallyAvailable() =
        check("locally-available", "Morning Radio") { LocallyAvailableRoute(onClickPodcast = { }, onBack = { }) }

    @Test
    fun subscriptions() {
        runBlocking { db.podcastSubscriptions().subscribe(podcast.origin) }
        check("subscriptions", "Morning Radio") { SubscriptionsRoute(onClickPodcast = { }, onBack = { }) }
    }

    @Test
    fun podcastDetail() {
        runBlocking { db.podcastSubscriptions().subscribe(podcast.origin) }
        val activity = Robolectric.buildActivity(AppActivity::class.java).get()

        check("podcast-episodes", "Episode number 0") {
            CompositionLocalProvider(LocalActivity provides activity) {
                PodcastDetailView(podcast, onBack = { }, onClickEpisode = { })
            }
        }

        rule.onNodeWithText("Info").performClick()
        waitFor("News and stories")
        capture("podcast-info")
    }

    @Test
    fun episodeDetail() {
        val bundle: PodcastEpisodeBundle = runBlocking { db.podcastEpisodes().getSync("episode-0") }
        check("episode", "Episode number 0") { PodcastEpisodeDetailView(bundle, podcast, onBack = { }) }
    }

    @Test
    fun podcastPreview() {
        val preview = PodcastPreviewModel(
            fetchUrl = "https://example.com/other",
            link = "https://example.com",
            title = "Evening Radio",
            description = "Quiet stories",
            author = "Example Studio",
            imageUrl = "",
            languageCode = "en"
        )
        check("podcast-preview", "Evening Radio") { PodcastPreviewView(preview, onOpenPodcast = { }, onBack = { }) }
    }

    @Test
    fun player() = check("player", "Downloaded") {
        val vm = viewModel<MediaPlayerViewModel>()
        remember {
            vm.apply {
                isPlayerVisible = true
                currentDuration = 1_800_000
                currentPosition = 600_000
                speed = 1.5f
                mediaSourceType = SourceTypeState.Downloaded
                mediaMetadata = MediaMetadata.Builder().setTitle("Episode number 0").setSubtitle("Morning Radio").build()
                queue.add("episode-1")
            }
        }
        MediaPlayerBottomSheet(onOpenEpisode = { _, _ -> }, onDismiss = { })
    }
}
