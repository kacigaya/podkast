package app.podkast

import android.os.Looper
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.room.Room
import androidx.work.testing.WorkManagerTestInitHelper
import app.kit.theme.ThemeMode
import app.podkast.api.db.AppDatabase
import app.podkast.api.db.dao.PodcastEpisodesFilter
import app.podkast.api.db.model.PodcastEpisodeModel
import app.podkast.api.db.model.PodcastModel
import app.podkast.manager.setFavorite
import app.podkast.manager.setPlayed
import app.podkast.ui.component.model.podcast.PodcastSearchFilterOrderBar
import app.podkast.ui.component.model.podcast.PodcastSearchFilterOrderBarState
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.route.downloads.DownloadsRoute
import app.podkast.ui.theme.PodkastTheme
import app.podkast.ui.view.model.PodcastSettingsView
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

class TestApp : App() {
    override fun onCreate() {
        WorkManagerTestInitHelper.initializeTestWorkManager(this)
        super.onCreate()
    }
}

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = TestApp::class, sdk = [35], qualifiers = "en-rUS-w411dp-h891dp-xxhdpi")
class ScreensTest {

    @get:Rule
    val rule = createComposeRule()

    private val context = RuntimeEnvironment.getApplication()
    private val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()

    private val podcast = PodcastModel(
        origin = "https://example.com/feed",
        link = "https://example.com",
        title = "Morning Radio",
        description = "News and stories",
        author = "Example Studio",
        imageUrl = "",
        imageSeedColor = 0xFF775A0B.toInt(),
        languageCode = "en",
        fileSize = 1000
    )

    private fun episode(index: Int) = PodcastEpisodeModel(
        id = "episode-$index",
        guid = "guid-$index",
        origin = podcast.origin,
        link = "https://example.com/$index",
        title = "Episode number $index",
        description = "A talk about topic $index",
        imageUrl = null,
        author = podcast.author,
        pubDate = 1_798_000_000L - index * 86_400L,
        duration = 1800,
        audioUrl = "https://example.com/$index.mp3",
        podcastTitle = podcast.title,
        imageSeedColor = podcast.imageSeedColor,
        new = true
    )

    @Before
    fun fill() = runBlocking {
        SettingsRepository(context).appearance.setThemeMode(ThemeMode.Light)
        SettingsRepository(context).appearance.setEnableDynamicColors(false)
        db.lists().createFavorites()
        db.lists().createHearLater()
        db.podcasts().insertAll(podcast)
        repeat(3) {
            db.podcastEpisodes()._insertAll(episode(it))
            db.podcastEpisodePlayStates().initState("episode-$it")
        }
    }

    @After
    fun close() = db.close()

    private fun show(content: @Composable () -> Unit) = rule.setContent {
        CompositionLocalProvider(
            LocalDatabase provides db,
            LocalSettingsRepository provides SettingsRepository(context),
            content = content
        )
    }

    private fun showPage(content: @Composable () -> Unit) = show {
        PodkastTheme(ThemeMode.Light) { Surface { content() } }
    }

    private fun waitFor(text: String) = rule.waitUntilAtLeastOneExists(hasText(text), 10_000)

    private fun capture(name: String) {
        rule.waitForIdle()
        rule.onAllNodes(isRoot()).onLast().captureRoboImage("build/outputs/screens/$name.png")
    }

    private fun openSettings() {
        rule.onNodeWithContentDescription("Settings").performClick()
        waitFor("Appearance")
    }

    @Test
    fun homeAndAddMenu() {
        show { PodkastApp(null, ThemeMode.Light) }

        waitFor("Episode number 0")
        capture("home")

        rule.onNodeWithContentDescription("Add podcast").performClick()
        waitFor("RSS feed address")
        capture("add-menu")

        rule.onNodeWithText("RSS feed address").performClick()
        waitFor("URL")
    }

    @Test
    fun library() {
        runBlocking { SettingsRepository(context).appearance.setThemeMode(ThemeMode.Dark) }
        show { PodkastApp(null, ThemeMode.Dark) }

        rule.onNodeWithContentDescription("Library").performClick()
        waitFor("Favorites")
        capture("library")
    }

    @Test
    fun settingsPages() {
        show { PodkastApp(null, ThemeMode.Light) }

        openSettings()
        capture("settings")

        val pages = mapOf(
            "Appearance" to "Theme",
            "Playback" to "Seek back increment (seconds)",
            "Database and Backup" to "Storage used",
            "Background activity" to "Allow updating podcasts while roaming",
            "Downloads and storage" to "Allow mobile downloads",
            "Synchronization" to "Enable synchronization",
            "Privacy" to "Disable usage of Apple Podcasts API",
            "Debug" to "Run nightly worker"
        )

        pages.forEach { (page, content) ->
            rule.onNodeWithText(page).performScrollTo().performClick()
            waitFor(content)
            capture("settings-${page.lowercase().replace(' ', '-')}")
            rule.onNodeWithContentDescription("Back").performClick()
            waitFor("Appearance")
        }
    }

    @Test
    fun synchronizationShowsBothServers() {
        show { PodkastApp(null, ThemeMode.Light) }

        openSettings()
        rule.onNodeWithText("Synchronization").performClick()
        waitFor("Enable synchronization")
        rule.onNodeWithText("Enable synchronization").performClick()
        waitFor("Password")
        capture("synchronization-gpodder")

        rule.onNodeWithText("Nextcloud").performClick()
        rule.waitUntilDoesNotExist(hasText("Password"), 10_000)
    }

    @Test
    fun aboutAndLicenses() {
        show { PodkastApp(null, ThemeMode.Light) }

        openSettings()
        rule.onNodeWithText("About").performScrollTo().performClick()
        waitFor("Source code")
        capture("about")

        rule.onNodeWithText("Licenses").performScrollTo().performClick()
        waitFor("Search")
        capture("licenses")
    }

    @Test
    @Config(qualifiers = "en-rUS-w1000dp-h700dp-xhdpi")
    fun wideWindow() {
        show { PodkastApp(null, ThemeMode.Light) }

        waitFor("Episode number 0")
        openSettings()
        rule.onNodeWithText("Appearance").performClick()
        waitFor("Theme")
        capture("wide-settings")
    }

    @Test
    fun longPressOpensEpisodeActions() {
        show { PodkastApp(null, ThemeMode.Light) }

        waitFor("Episode number 0")
        rule.onAllNodesWithText("Episode number 0").onFirst().performTouchInput { longClick() }
        waitFor("Save to list")
        capture("episode-actions")

        rule.onAllNodesWithText("Mark as played").onLast().performClick()
        rule.waitUntil(10_000) { runBlocking { db.podcastEpisodePlayStates().get("episode-0").played } }
    }

    @Test
    fun selectedDownloadsAreDeletedTogether() {
        runBlocking {
            repeat(3) {
                db.podcastEpisodeDownloads().add("episode-$it")
                db.podcastEpisodeDownloads().setProgress("episode-$it", 40, 100)
                db.podcastEpisodeDownloads().setState("episode-$it", if(it == 2) 1 else 2)
            }
        }

        showPage { DownloadsRoute(onClickEpisode = { }, onBack = { }) }

        waitFor("Episode number 0")
        rule.onNodeWithText("Episode number 0").performTouchInput { longClick() }
        rule.onNodeWithText("Episode number 1").performClick()
        capture("downloads-selection")

        rule.onNodeWithContentDescription("Delete download").performClick()
        rule.waitUntil(10_000) {
            shadowOf(Looper.getMainLooper()).idle()
            runBlocking {
                (0..2).map { db.podcastEpisodeDownloads().getSync("episode-$it") != null }
            } == listOf(false, false, true)
        }
    }

    @Test
    fun oppositeFiltersReplaceEachOther() {
        val state = PodcastSearchFilterOrderBarState()
        showPage { PodcastSearchFilterOrderBar(state = state) }

        rule.onNodeWithContentDescription("Filter").performClick()
        rule.onNodeWithText("Played").performClick()
        capture("filters")
        assertEquals(setOf(PodcastEpisodesFilter.PLAYED), state.filter.toSet())

        rule.onNodeWithText("Not played").performClick()
        assertTrue(state.filter.isEmpty())
        assertEquals(setOf(PodcastEpisodesFilter.PLAYED), state.negativeFilter.toSet())
    }

    @Test
    fun podcastSettings() {
        showPage { PodcastSettingsView(podcast, onBack = { }) }

        waitFor("Skip begin of show (seconds)")
        capture("podcast-settings")
    }

    @Test
    fun playedAndFavoriteCanBeUndone() = runBlocking {
        val bundle = db.podcastEpisodes().getSync("episode-1")

        db.setPlayed(bundle, true)
        assertTrue(db.podcastEpisodePlayStates().get("episode-1").played)
        assertFalse(db.podcastEpisodes().getSync("episode-1").episode.new)

        db.setPlayed(bundle, false)
        assertFalse(db.podcastEpisodePlayStates().get("episode-1").played)

        db.setFavorite("episode-1", isPodcast = false, favorite = true)
        assertTrue(db.listItems().isFavorite("episode-1").first())

        db.setFavorite("episode-1", isPodcast = false, favorite = false)
        assertFalse(db.listItems().isFavorite("episode-1").first())
    }
}
