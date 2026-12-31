package app.podkast.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import app.kit.theme.ThemeMode
import app.podkast.AppActivity
import app.podkast.PodkastApp
import app.podkast.api.model.PodcastPreviewModel
import app.podkast.SettingsRepository
import app.podkast.fixtures.ScreenTest
import app.podkast.ui.component.layout.LocalOpenSheets
import app.podkast.ui.component.layout.LocalPlayerCoversStatusBar
import app.podkast.ui.component.layout.OverPage
import app.podkast.ui.discover.PodcastTopRow
import app.podkast.ui.podcast.PodcastDetailView
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.robolectric.Robolectric

@OptIn(ExperimentalTestApi::class)
class DepthTest : ScreenTest() {

    override val covers get() = sampleCovers()

    @Before
    fun start(): Unit = runBlocking {
        repeat(3) { db.podcastEpisodePlayStates().set("episode-$it", 600, false, 300L - it) }
        db.podcastSubscriptions().subscribe(podcast.origin)
        db.podcastEpisodes().newAndUpdateNewEpisodesCount(podcast.origin, "episode-0")
        db.listItems().addListItemAndRefreshItemCount(-1, "episode-1", false, 0)
        db.listItems().addListItemAndRefreshItemCount(-1, "episode-2", false, 1)
        Unit
    }

    private fun showApp(mode: ThemeMode = ThemeMode.Light) {
        runBlocking { SettingsRepository(context).appearance.setThemeMode(mode) }
        show { PodkastApp(null, mode) }
        waitFor("Continue playing")
    }

    @Test
    fun aTapMovesTheDeckAndTheNextTapOpensTheEpisode() {
        showApp()
        capture("depth-home")

        val next = rule.onNodeWithContentDescription("Episode number 1, Morning Radio")
        next.performTouchInput { click(centerRight - Offset(10f, 0f)) }
        rule.waitForIdle()
        rule.onNodeWithText("Details").assertDoesNotExist()
        capture("depth-deck")

        next.performClick()
        waitFor("Details")
    }

    @Test
    fun aNewPageSlidesOverTheOldPage() {
        showApp()
        rule.mainClock.autoAdvance = false
        rule.onNodeWithContentDescription("Settings").performClick()
        rule.mainClock.advanceTimeBy(100)
        capture("depth-transition")
    }

    @Test
    fun homeScrolledInTheDark() {
        showApp(ThemeMode.Dark)
        rule.onRoot().performTouchInput { swipeUp(startY = centerY, endY = centerY - 700f) }
        capture("depth-home-dark")
    }

    @Test
    fun libraryStacksItsCovers() {
        showApp()
        rule.onNodeWithContentDescription("Library").performClick()
        waitFor("Hear later")
        capture("depth-library")
    }

    @Test
    fun podcastSheetRisesOverTheCover() {
        val activity = Robolectric.buildActivity(AppActivity::class.java).get()
        showPage {
            CompositionLocalProvider(LocalActivity provides activity) {
                PodcastDetailView(podcast, onBack = { }, onClickEpisode = { })
            }
        }
        waitFor("Episode number 0")
        capture("depth-podcast")

        rule.onRoot().performTouchInput { swipeUp(startY = centerY, endY = centerY - 500f) }
        capture("depth-podcast-scrolled")
    }

    @Test
    fun statusIconsAreWhiteOnlyWhileTheCoverIsBehindAllOfThem() {
        val activity = Robolectric.buildActivity(AppActivity::class.java).get()
        val bars = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        bars.isAppearanceLightStatusBars = true
        var covered by mutableStateOf(false)
        var density by mutableStateOf(Density(3f))
        showPage {
            CompositionLocalProvider(
                LocalActivity provides activity,
                LocalDensity provides density,
                LocalPlayerCoversStatusBar provides covered
            ) {
                PodcastDetailView(podcast, onBack = { }, onClickEpisode = { })
            }
        }

        rule.waitUntil(10_000) { !bars.isAppearanceLightStatusBars }
        covered = true
        rule.runOnIdle { assertEquals(true, bars.isAppearanceLightStatusBars) }
        covered = false
        rule.runOnIdle { assertEquals(false, bars.isAppearanceLightStatusBars) }
        density = Density(1f)
        rule.runOnIdle { assertEquals(true, bars.isAppearanceLightStatusBars) }
    }

    @Test
    fun playerCoversTheStatusBarOnlyAtTheTopOfADrag() {
        var covered = false
        showPlayer { covered = LocalPlayerCoversStatusBar.current }
        waitFor("Episode number 0")

        fun drag(steps: Int, y: Float, expected: Boolean) {
            rule.onNodeWithText("Episode number 0").performTouchInput { repeat(steps) { moveBy(Offset(0f, y)) } }
            rule.runOnIdle { assertEquals(expected, covered) }
        }

        rule.onNodeWithText("Episode number 0").performTouchInput { down(center) }
        drag(10, -110f, false)
        drag(13, -110f, true)
        drag(3, 110f, false)
    }

    @Test
    fun playerShowsTheNextCoversBehindTheCover() {
        showPlayer(playing = true)
        waitFor("Episode number 0")
        capture("depth-mini")

        rule.onNodeWithText("Episode number 0").performTouchInput {
            down(center)
            repeat(10) { moveBy(Offset(0f, -110f)) }
        }
        capture("depth-player-half")

        rule.onNodeWithText("Episode number 0").performTouchInput { up() }
        waitFor("Queue")
        capture("depth-player")
    }

    @Test
    fun chartStartsWithTheThreeFirstPodcasts() {
        val podcasts = covers.mapIndexed { index, cover ->
            PodcastPreviewModel("itunes-lookup:$index", "", "Radio $index", "", "Example Studio", cover, "en")
        }
        val opened = mutableListOf<PodcastPreviewModel>()
        showPage { PodcastTopRow(podcasts) { opened += it } }

        rule.onNodeWithText("Radio 1").performClick()
        capture("depth-chart")
        assertEquals(listOf(podcasts[1]), opened)
    }

    @Test
    fun pageStepsBackOnlyWhileASheetIsOpen() {
        var open by mutableStateOf(true)
        var sheets = 0
        showPage {
            sheets = LocalOpenSheets.current.intValue
            if(open) OverPage { Text("Sheet") }
        }

        waitFor("Sheet")
        rule.runOnIdle { assertEquals(1, sheets) }
        open = false
        rule.runOnIdle { assertEquals(0, sheets) }
    }
}
