package app.podkast.api.db

import app.podkast.fixtures.ScreenTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class QueriesTest : ScreenTest() {

    private suspend fun next() = db.podcastEpisodes().getNextToPlay(podcast.origin).first()?.episode?.id

    @Test
    fun nextToPlayPrefersTheStartedEpisodeThenTheNewest() = runBlocking {
        assertEquals("episode-0", next())

        db.podcastEpisodePlayStates().set("episode-1", 600, false, 100)
        db.podcastEpisodePlayStates().set("episode-2", 300, false, 200)
        assertEquals("episode-2", next())

        db.podcastEpisodePlayStates().savePlayed("episode-2", true)
        assertEquals("episode-1", next())

        db.podcastEpisodePlayStates().savePlayed("episode-1", true)
        assertEquals("episode-0", next())

        db.podcastEpisodePlayStates().savePlayed("episode-0", true)
        assertEquals("episode-0", next())
    }

    @Test
    fun listDurationsSumTheirEpisodes() = runBlocking {
        db.listItems().addListItemAndRefreshItemCount(-2, "episode-0", false, 0)
        db.listItems().addListItemAndRefreshItemCount(-2, "episode-1", false, 1)
        db.listItems().addListItemAndRefreshItemCount(-2, podcast.origin, true, 2)

        assertEquals(mapOf(-2 to 3600), db.lists().durations().first().associate { it.listId to it.duration })
    }

    @Test
    fun allPodcastsHasOnlySubscriptions() = runBlocking {
        assertEquals(emptyList<String>(), db.podcastSubscriptions().allPodcasts().first().map { it.origin })

        db.podcastSubscriptions().subscribe(podcast.origin)
        assertEquals(listOf(podcast.origin), db.podcastSubscriptions().allPodcasts().first().map { it.origin })
    }
}
