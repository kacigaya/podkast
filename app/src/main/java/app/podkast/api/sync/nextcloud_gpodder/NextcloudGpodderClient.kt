package app.podkast.api.sync.nextcloud_gpodder

import android.os.Build
import app.podkast.BuildConfig
import app.podkast.GITHUB_LINK
import app.podkast.api.sync.SyncClient
import app.podkast.api.sync.nextcloud_gpodder.route.Auth
import app.podkast.api.sync.route.EpisodeActions
import app.podkast.api.sync.route.Subscriptions
import app.podkast.utils.json
import com.google.common.net.HttpHeaders
import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.basicAuth
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json

class NextcloudGpodderClient(
    override val baseUrl: String,
    val username: String = "",
    val password: String = ""
) : SyncClient {

    override val httpClient = HttpClient {
        followRedirects = true

        install(DefaultRequest) {
            val appVersion = BuildConfig.VERSION_CODE

            val os = "Android ${Build.VERSION.RELEASE}"
            val model = Build.MODEL

            header(HttpHeaders.USER_AGENT, "Podkast/$appVersion ($os; $model; +$GITHUB_LINK)")
            basicAuth(username, password)
        }

        install(ContentNegotiation) {
            json(json = json)
        }
    }

    val auth = Auth(this)

    override val episodeActions = EpisodeActions(
        client = this,
        uploadPath = arrayOf("index.php", "apps", "gpoddersync", "episode_action", "create"),
        getPath = arrayOf("index.php", "apps", "gpoddersync", "episode_action")
    )

    override val subscriptions = Subscriptions(
        client = this,
        uploadPath = arrayOf("index.php", "apps", "gpoddersync", "subscription_change", "create"),
        getPath = arrayOf("index.php", "apps", "gpoddersync", "subscriptions")
    )

}
