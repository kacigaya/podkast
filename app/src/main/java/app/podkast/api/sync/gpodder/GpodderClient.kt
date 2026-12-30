package app.podkast.api.sync.gpodder

import android.os.Build
import app.podkast.BuildConfig
import app.podkast.GITHUB_LINK
import app.podkast.api.sync.SyncClient
import app.podkast.api.sync.gpodder.route.Auth
import app.podkast.api.sync.gpodder.route.Device
import app.podkast.api.sync.gpodder.route.GpodderSubscriptions
import app.podkast.api.sync.route.EpisodeActions
import app.podkast.utils.json
import com.google.common.net.HttpHeaders
import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.AcceptAllCookiesStorage
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json

class GpodderClient(
    val deviceCaption: String,
    val deviceId: String,

    override val baseUrl: String = "https://gpodder.net",
    val username: String,
    val password: String,
    val cookie: String
) : SyncClient {

    override val httpClient = HttpClient {
        followRedirects = true

        install(DefaultRequest) {
            val appVersion = BuildConfig.VERSION_CODE

            val os = "Android ${Build.VERSION.RELEASE}"
            val model = Build.MODEL

            header(HttpHeaders.USER_AGENT, "Podkast/$appVersion ($os; $model; +$GITHUB_LINK)")
            header(HttpHeaders.COOKIE, cookie)
        }

        install(HttpCookies) {
            storage = AcceptAllCookiesStorage()
        }

        install(ContentNegotiation) {
            json(json = json)
        }
    }

    val auth = Auth(this)
    val device = Device(this)

    private val episodesPath = arrayOf("api", "2", "episodes", "$username.json")

    override val episodeActions = EpisodeActions(
        client = this,
        uploadPath = episodesPath,
        getPath = episodesPath,
        aggregated = true
    )

    override val subscriptions = GpodderSubscriptions(
        client = this,
        path = arrayOf("api", "2", "subscriptions", username, "$deviceId.json")
    )

    override suspend fun relogin() = auth.login()

}
