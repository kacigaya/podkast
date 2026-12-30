package app.podkast.api.sync

import app.podkast.api.sync.gpodder.GpodderClient
import app.podkast.api.sync.model.result.SyncResult
import app.podkast.api.sync.nextcloud_gpodder.NextcloudGpodderClient
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.ServerSocket
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class, sdk = [35])
class SyncClientTest {

    private val requests = CopyOnWriteArrayList<String>()
    private var status = "200 OK"
    private val server = ServerSocket(0)
    private val baseUrl = "http://127.0.0.1:${server.localPort}"

    init {
        thread(isDaemon = true) {
            while(!server.isClosed) runCatching {
                server.accept().use { socket ->
                    val input = socket.getInputStream().bufferedReader()
                    val head = generateSequence { input.readLine()?.ifEmpty { null } }.toList()
                    val length = head.firstOrNull { it.startsWith("Content-Length:", true) }
                        ?.substringAfter(":")?.trim()?.toInt() ?: 0
                    val body = String(CharArray(length).also { input.read(it) })

                    requests += "${head.first().substringBeforeLast(" ")} $body".trim()

                    val answer = """{"add":["a"],"remove":[],"actions":[],"timestamp":7}"""
                    socket.getOutputStream().write(
                        "HTTP/1.1 $status\r\nContent-Type: application/json\r\nContent-Length: ${answer.length}\r\nConnection: close\r\n\r\n$answer"
                            .toByteArray()
                    )
                }
            }
        }
    }

    private val gpodder = GpodderClient("Phone", "phone-1", baseUrl, "ann", "secret", "sessionid=1")
    private val nextcloud = NextcloudGpodderClient(baseUrl, "ann", "secret")

    @After
    fun close() = server.close()

    @Test
    fun gpodderRequests() = runBlocking {
        gpodder.subscriptions.upload(listOf("a"))
        gpodder.subscriptions.uploadChanges(add = listOf("a"), remove = listOf("b"))
        assertEquals(7L, gpodder.subscriptions.getChanges(5L).result.timestamp)
        gpodder.episodeActions.upload(listOf())
        assertEquals(7L, gpodder.episodeActions.get(5L).result.timestamp)

        assertEquals(
            listOf(
                """PUT /subscriptions/ann/phone-1.json ["a"]""",
                """POST /api/2/subscriptions/ann/phone-1.json {"add":["a"],"remove":["b"]}""",
                "GET /api/2/subscriptions/ann/phone-1.json?since=5",
                "POST /api/2/episodes/ann.json []",
                "GET /api/2/episodes/ann.json?since=5&aggregated=true"
            ),
            requests
        )
    }

    @Test
    fun nextcloudRequests() = runBlocking {
        nextcloud.subscriptions.upload(listOf("a"))
        nextcloud.subscriptions.uploadChanges(add = listOf("a"), remove = listOf("b"))
        assertEquals(listOf("a"), nextcloud.subscriptions.getChanges(5L).result.add)
        nextcloud.episodeActions.upload(listOf())
        assertEquals(7L, nextcloud.episodeActions.get(5L).result.timestamp)

        assertEquals(
            listOf(
                """POST /index.php/apps/gpoddersync/subscription_change/create {"add":["a"],"remove":[]}""",
                """POST /index.php/apps/gpoddersync/subscription_change/create {"add":["a"],"remove":["b"]}""",
                "GET /index.php/apps/gpoddersync/subscriptions?since=5",
                "POST /index.php/apps/gpoddersync/episode_action/create []",
                "GET /index.php/apps/gpoddersync/episode_action?since=5"
            ),
            requests
        )
    }

    @Test
    fun onlyGpodderLogsInAgain() = runBlocking {
        assertTrue(gpodder.relogin() is SyncResult.Success)
        assertTrue(nextcloud.relogin() is SyncResult.NotSupported)
        assertEquals(listOf("POST /api/2/auth/ann/login.json"), requests)
    }

    @Test
    fun refusedLoginIsUnauthenticated() {
        status = "401 Unauthorized"
        assertThrows(SyncResult.Unauthenticated::class.java) { runBlocking { gpodder.subscriptions.getChanges(0L) } }
        assertThrows(SyncResult.Unauthenticated::class.java) { runBlocking { nextcloud.episodeActions.get(0L) } }
    }
}
