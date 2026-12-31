package app.podkast.ui.player

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import app.podkast.api.db.model.podcast.PodcastModel
import app.podkast.api.model.PodcastPreviewModel
import app.podkast.ui.discover.isSameAs
import app.podkast.ui.navigation.dockAfterScroll
import app.podkast.ui.navigation.isOverPage
import app.podkast.ui.theme.artworkScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerLogicTest {

    @Test
    fun sheetFollowsAFastDragAndElseTheNearestEnd() {
        assertEquals(1f, sheetTarget(progress = 0.1f, velocity = -1f))
        assertEquals(0f, sheetTarget(progress = 0.9f, velocity = 1f))
        assertEquals(1f, sheetTarget(progress = 0.6f, velocity = 0f))
        assertEquals(0f, sheetTarget(progress = 0.4f, velocity = 0f))
    }

    @Test
    fun scrollDownDocksAndScrollUpOrTheTopUndocks() {
        assertTrue(dockAfterScroll(docked = false, consumed = -20f, available = 0f))
        assertFalse(dockAfterScroll(docked = true, consumed = 20f, available = 0f))
        assertFalse(dockAfterScroll(docked = true, consumed = 0f, available = 20f))
        assertTrue(dockAfterScroll(docked = true, consumed = 2f, available = 0f))
    }

    @Test
    fun statusBarLeavesThePageWhenThePageStepsBackOrThePlayerCoversIt() {
        fun overPage(player: Float, sheet: Float = 0f, window: Float = 2400f) =
            isOverPage(y = 36f, window = window, miniPlayerTop = window - 400f, player = player, sheet = sheet)

        assertTrue(overPage(player = 0f))
        assertTrue(overPage(player = 0.3f))
        assertFalse(overPage(player = 0.4f))
        assertFalse(overPage(player = 0.9f))
        assertFalse(overPage(player = 0f, sheet = 1f))
        assertTrue(overPage(player = 0.9f, window = 800f))
        assertFalse(overPage(player = 0.95f, window = 800f))
    }

    @Test
    fun queueKeysStayUniqueForARepeatedEpisode() =
        assertEquals(listOf("a#1", "b#1", "a#2"), queueKeys(listOf("a", "b", "a")))

    @Test
    fun sleepMinutesRoundUp() {
        assertEquals(15, minutesUntil(trigger = 900_000, now = 0))
        assertEquals(15, minutesUntil(trigger = 900_000, now = 1_000))
        assertEquals(1, minutesUntil(trigger = 0, now = 5_000))
    }

    @Test
    fun speedSnapsToSteps() {
        assertEquals(1.2f, roundSpeed(1.21f), 0.001f)
        assertEquals(1.25f, roundSpeed(1.23f), 0.001f)
    }

    @Test
    fun artworkColorsKeepReadableContrast() {
        fun contrast(a: Color, b: Color): Float {
            val (light, dark) = listOf(a.luminance(), b.luminance()).sortedDescending()
            return (light + 0.05f) / (dark + 0.05f)
        }

        val seeds = listOf(Color.Red, Color.Yellow, Color.Blue, Color.White, Color.Black, Color(0xFF775A0B))
        for(base in listOf(lightColorScheme(), darkColorScheme())) for(seed in seeds) {
            val scheme = artworkScheme(seed, base)
            assertTrue(contrast(scheme.primary, scheme.onPrimary) >= 4.5f)
            assertTrue(contrast(scheme.primaryContainer, scheme.onPrimaryContainer) >= 4.5f)
            assertTrue(contrast(scheme.secondaryContainer, scheme.onSecondaryContainer) >= 4.5f)
        }
    }

    @Test
    fun chartEntryMatchesTheSubscribedPodcast() {
        val preview = PodcastPreviewModel("itunes-lookup:1", "", "Morning Radio", "", "Example Studio", "", "en")
        val podcast = PodcastModel(
            origin = "https://example.com/feed",
            link = "",
            title = "morning radio",
            description = "",
            author = "Example Studio",
            imageUrl = "",
            imageSeedColor = 0,
            languageCode = "en",
            fileSize = 0
        )

        assertTrue(preview.isSameAs(podcast))
        assertFalse(preview.copy(author = "Other Studio").isSameAs(podcast))
    }
}
