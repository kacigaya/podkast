package app.podkast.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.podkast.AppActivity
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.episode.PodcastEpisodePlayStateModel
import app.podkast.api.db.model.list.ListModel
import app.podkast.api.model.PodcastPreviewModel
import app.podkast.fixtures.ScreenTest
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.discover.PodcastPreviewRow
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
import app.podkast.ui.navigation.AppScaffold
import app.podkast.ui.navigation.NavBarItems
import app.podkast.ui.podcast.PodcastDetailView
import app.podkast.ui.podcast.PodcastEpisodeDetailView
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.Robolectric
import org.robolectric.annotation.Config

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

        waitFor("Play latest")
        rule.onNodeWithContentDescription("More options").performClick()
        waitFor("Podcast settings")
        capture("podcast-menu")

        rule.onNodeWithText("Info").performClick()
        waitFor("https://example.com/feed")
        capture("podcast-info")
    }

    @Test
    fun episodeDetail() {
        val bundle: PodcastEpisodeBundle = runBlocking { db.podcastEpisodes().getSync("episode-0") }
        check("episode", "Episode number 0") { PodcastEpisodeDetailView(bundle, podcast, onShowParent = { }, onBack = { }) }

        rule.onNodeWithText("Details").performScrollTo().performClick()
        waitFor("https://example.com/0.mp3")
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

    private fun showPlayer(playing: Boolean = false) = showPage {
        val vm = viewModel<MediaPlayerViewModel>()
        var open by remember { mutableStateOf(false) }

        remember {
            vm.apply {
                isPlayerVisible = true
                isPlaying = playing
                lastProgressUpdate = System.currentTimeMillis()
                currentDuration = 1_800_000
                currentPosition = 600_000
                speed = 1.5f
                currentItem = episode(0).createMediaItem(context)
                upNext = listOf(episode(1), episode(2)).map { it.createMediaItem(context) }
            }
        }

        AppScaffold(
            player = vm,
            tabs = NavBarItems.entries,
            selectedTab = NavBarItems.HOME,
            page = "page",
            showBars = true,
            open = open,
            onOpenChange = { open = it },
            onSelectTab = { },
            onOpenEpisode = { _, _ -> },
            onOpenPodcast = { }
        ) {
            LazyColumn(Modifier.fillMaxSize()) {
                items(60) { Text("Row $it", Modifier.fillMaxWidth().padding(16.dp)) }
            }
        }
    }

    @Test
    fun playerGrowsFromTheMiniPlayer() {
        showPlayer()
        waitFor("Episode number 0")
        capture("player-mini")

        rule.onNodeWithText("Episode number 0").performClick()
        waitFor("Queue")
        capture("player")

        rule.onNodeWithText("Queue").performClick()
        waitFor("Up next · 2")
        rule.onNodeWithText("Episode number 1").assertIsDisplayed()
        capture("player-queue")

        rule.onNodeWithText("Notes").performClick()
        waitFor("A talk about topic 0")
        capture("player-notes")

        rule.onNodeWithContentDescription("Close player").performClick()
        rule.waitUntilDoesNotExist(hasText("Queue"), 10_000)
    }

    @Test
    fun playerWhilePlaying() {
        showPlayer(playing = true)
        rule.onNodeWithText("Episode number 0").performClick()
        waitFor("Queue")
        rule.onNodeWithContentDescription("Pause").assertIsDisplayed()
        capture("player-playing")
    }

    @Test
    fun chartRowSubscribesOrOpensTheSubscribedPodcast() {
        val preview = PodcastPreviewModel("itunes-lookup:1", "", "Evening Radio", "", "Example Studio", "", "en")
        val calls = mutableListOf<String>()

        showPage {
            Column {
                PodcastPreviewRow(preview, 0, 3, false, null, { calls += "subscribe" }, { calls += "preview" }, true)
                PodcastPreviewRow(preview, 1, 3, false, { calls += "open" }, { }, { }, true)
                PodcastPreviewRow(preview, 2, 3, true, null, { }, { }, true)
            }
        }

        rule.onNodeWithContentDescription("Subscribe").performClick()
        rule.onNodeWithContentDescription("Subscribed").performClick()
        rule.onAllNodesWithText("Evening Radio").onFirst().performClick()
        capture("discover-rows")
        assertEquals(listOf("subscribe", "open", "preview"), calls)
    }

    @Test
    fun playerSheets() {
        showPlayer()
        waitFor("Episode number 0")
        rule.onNodeWithText("Episode number 0").performClick()
        waitFor("Queue")

        rule.onNodeWithText("1.5×").performClick()
        waitFor("1.25×")
        capture("player-speed")
        rule.onNodeWithText("Speed").performTouchInput { swipeDown() }
        rule.waitUntilDoesNotExist(hasText("1.25×"), 10_000)

        rule.onNodeWithContentDescription("Sleep Timer").performClick()
        waitFor("End of episode")
        capture("player-sleep")

        rule.onNodeWithText("Stop at a time").performClick()
        waitFor("Save")
    }

    @Test
    @Config(qualifiers = "en-rUS-w891dp-h411dp-land-xhdpi")
    fun playerInLandscape() {
        showPlayer()
        waitFor("Episode number 0")
        rule.onNodeWithText("Episode number 0").performClick()
        waitFor("Queue")
        rule.onNodeWithContentDescription("Play").assertIsDisplayed()
        capture("player-landscape")
    }

    @Test
    fun miniPlayerDocksOnScroll() {
        showPlayer()
        waitFor("Row 3")

        rule.onNodeWithText("Row 3").performTouchInput { swipeUp(startY = 0f, endY = -400f) }
        rule.waitUntilExactlyOneExists(hasContentDescription("Home. Show all tabs"), 10_000)
        capture("player-docked")

        rule.onNodeWithContentDescription("Home. Show all tabs").performClick()
        rule.waitUntilExactlyOneExists(hasContentDescription("Library"), 10_000)
    }
}
