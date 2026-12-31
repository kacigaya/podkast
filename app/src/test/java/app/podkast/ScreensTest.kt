package app.podkast

import android.os.Looper
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import app.kit.theme.ThemeMode
import app.podkast.api.db.dao.PodcastEpisodesFilter
import app.podkast.fixtures.ScreenTest
import app.podkast.manager.setFavorite
import app.podkast.manager.setPlayed
import app.podkast.ui.downloads.DownloadsRoute
import app.podkast.ui.podcast.PodcastSearchFilterOrderBar
import app.podkast.ui.podcast.PodcastSearchFilterOrderBarState
import app.podkast.ui.podcast.PodcastSettingsView
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
class ScreensTest : ScreenTest() {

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
    fun homeWithStartedAndDownloadedEpisodes() {
        runBlocking {
            db.podcastEpisodePlayStates().set("episode-1", 600, false, 200)
            db.podcastEpisodePlayStates().set("episode-2", 1500, false, 100)
            db.podcastSubscriptions().subscribe(podcast.origin)
            db.podcastEpisodes().newAndUpdateNewEpisodesCount(podcast.origin, "episode-0")
            db.podcastEpisodeDownloads().add("episode-0")
            db.podcastEpisodeDownloads().setState("episode-0", 2)
        }
        show { PodkastApp(null, ThemeMode.Light) }

        waitFor("Continue playing")
        waitFor("20min left")
        capture("home-started")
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
    fun filterGoesFromOnlyToNotToOff() {
        val state = PodcastSearchFilterOrderBarState()
        showPage { PodcastSearchFilterOrderBar(state = state) }

        rule.onNodeWithText("Played").performClick()
        assertEquals(setOf(PodcastEpisodesFilter.PLAYED), state.filter.toSet())

        rule.onNodeWithText("Played").performClick()
        capture("filters")
        assertTrue(state.filter.isEmpty())
        assertEquals(setOf(PodcastEpisodesFilter.PLAYED), state.negativeFilter.toSet())

        rule.onNodeWithText("Not played").performClick()
        assertTrue(state.filter.isEmpty() && state.negativeFilter.isEmpty())
    }

    @Test
    fun closingTheSearchClearsIt() {
        val state = PodcastSearchFilterOrderBarState()
        showPage { PodcastSearchFilterOrderBar(state = state) }

        rule.onAllNodesWithContentDescription("Search").onFirst().performClick()
        rule.onNode(hasSetTextAction()).performTextInput("topic 1")
        rule.waitUntil(10_000) { state.searchQuery.value == "topic 1" }

        rule.onAllNodesWithContentDescription("Search").onFirst().performClick()
        rule.waitUntil(10_000) { state.searchQuery.value.isEmpty() }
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
