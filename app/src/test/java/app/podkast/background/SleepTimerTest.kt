package app.podkast.background

import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import app.podkast.fixtures.TestApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApp::class, sdk = [35])
class SleepTimerTest {

    @Test
    fun endOfEpisodePausesThePlayerThereUntilTheTimerChanges() {
        val controller = Robolectric.buildService(PlaybackService::class.java).create()
        val service = controller.get()
        val session = PlaybackService::class.java.getDeclaredField("mediaSession")
            .apply { isAccessible = true }
            .get(service) as MediaSession
        val player = session.player as ExoPlayer

        service.startSleepTimer(SLEEP_AT_END_OF_EPISODE)
        assertTrue(player.pauseAtEndOfMediaItems)
        assertEquals(SLEEP_AT_END_OF_EPISODE, service.sleepTimerTrigger)

        service.startSleepTimer(System.currentTimeMillis() + 60_000)
        assertFalse(player.pauseAtEndOfMediaItems)

        service.startSleepTimer(SLEEP_AT_END_OF_EPISODE)
        service.stopSleepTimer()
        assertFalse(player.pauseAtEndOfMediaItems)
        assertNull(service.sleepTimerTrigger)

        controller.destroy()
    }
}
