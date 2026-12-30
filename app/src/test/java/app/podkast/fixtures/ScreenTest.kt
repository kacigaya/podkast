package app.podkast.fixtures

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onLast
import androidx.room.Room
import androidx.work.testing.WorkManagerTestInitHelper
import app.kit.theme.ThemeMode
import app.podkast.App
import app.podkast.SettingsRepository
import app.podkast.api.db.AppDatabase
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.api.db.model.podcast.PodcastModel
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.theme.PodkastTheme
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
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
abstract class ScreenTest {

    @get:Rule
    val rule = createComposeRule()

    protected val context = RuntimeEnvironment.getApplication()
    protected val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()

    protected val podcast = PodcastModel(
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

    protected fun episode(index: Int) = PodcastEpisodeModel(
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

    protected fun show(content: @Composable () -> Unit) = rule.setContent {
        CompositionLocalProvider(
            LocalDatabase provides db,
            LocalSettingsRepository provides SettingsRepository(context),
            content = content
        )
    }

    protected fun showPage(content: @Composable () -> Unit) = show {
        PodkastTheme(ThemeMode.Light) { Surface { content() } }
    }

    protected fun waitFor(text: String) = rule.waitUntilAtLeastOneExists(hasText(text), 10_000)

    protected fun capture(name: String) {
        rule.waitForIdle()
        rule.onAllNodes(isRoot()).onLast().captureRoboImage("build/outputs/screens/$name.png")
    }
}
