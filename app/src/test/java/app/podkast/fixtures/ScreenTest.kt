package app.podkast.fixtures

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onLast
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import androidx.work.testing.WorkManagerTestInitHelper
import app.kit.theme.ThemeMode
import app.podkast.App
import app.podkast.SettingsRepository
import app.podkast.api.db.AppDatabase
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.api.db.model.podcast.PodcastModel
import app.podkast.fixtures.ScreenTest
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.navigation.AppScaffold
import app.podkast.ui.navigation.NavBarItems
import app.podkast.ui.theme.PodkastTheme
import coil3.ImageLoader
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.coroutines.EmptyCoroutineContext

class TestApp : App() {
    override fun onCreate() {
        WorkManagerTestInitHelper.initializeTestWorkManager(this)
        super.onCreate()
    }

    /** Loads images on the thread of the interface, so a test can wait for them. */
    override fun newImageLoader(context: Context) = ImageLoader.Builder(context)
        .interceptorCoroutineContext(EmptyCoroutineContext)
        .fetcherCoroutineContext(EmptyCoroutineContext)
        .decoderCoroutineContext(EmptyCoroutineContext)
        .build()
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

    /** The cover of each sample episode. The podcast has the first one. */
    protected open val covers: List<String> get() = emptyList()

    protected val podcast = PodcastModel(
        origin = "https://example.com/feed",
        link = "https://example.com",
        title = "Morning Radio",
        description = "News and stories",
        author = "Example Studio",
        imageUrl = covers.firstOrNull().orEmpty(),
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
        imageUrl = covers.getOrNull(index),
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

    /** Three covers for a test that overrides [covers]. */
    protected fun sampleCovers() = listOf(0xFF0E3A53 to 0xFFF3E3B3, 0xFFD9482B to 0xFFFFF8EC, 0xFF1F5B41 to 0xFFE9B44C)
        .mapIndexed { index, (back, front) ->
            val bitmap = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
            Canvas(bitmap).apply {
                drawColor(back.toInt())
                drawCircle(240f, 160f, 100f, Paint().apply { color = front.toInt() })
            }

            File(context.cacheDir, "cover-$index.png")
                .apply { outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } }
                .toURI().toString()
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

    protected fun showPlayer(playing: Boolean = false) = showPage {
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

    protected fun waitFor(text: String) = rule.waitUntilAtLeastOneExists(hasText(text), 10_000)

    protected fun capture(name: String) {
        rule.waitForIdle()
        rule.onAllNodes(isRoot()).onLast().captureRoboImage("build/outputs/screens/$name.png")
    }
}
