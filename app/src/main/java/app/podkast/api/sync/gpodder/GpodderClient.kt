package app.podkast.api.sync.gpodder

import android.os.Build
import app.podkast.BuildConfig
import app.podkast.GITHUB_LINK
import app.podkast.api.sync.SyncClient
import app.podkast.api.sync.gpodder.route.Auth
import app.podkast.api.sync.gpodder.route.Device
import app.podkast.api.sync.gpodder.route.EpisodeActions
import app.podkast.api.sync.gpodder.route.Subscriptions
import app.podkast.api.sync.model.result.SyncResult
import app.podkast.utils.json
import com.google.common.net.HttpHeaders
import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.AcceptAllCookiesStorage
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json

class GpodderClient(
    val deviceCaption: String,
    val deviceId: String,

    val baseUrl: String = "https://gpodder.net",
    val username: String,
    val password: String,
    val cookie: String
) : SyncClient {

    val httpClient = HttpClient {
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
    val episodeActions = EpisodeActions(this)
    val subscriptions = Subscriptions(this)

    suspend fun <T> parseResponse(
        response: HttpResponse,
        parseResult: suspend () -> T = { Unit as T }
    ): SyncResult.Success<T> {
        if(response.status == HttpStatusCode.Unauthorized || response.status == HttpStatusCode.Forbidden)
            throw SyncResult.Unauthenticated(response)

        if(response.status != HttpStatusCode.OK)
            throw SyncResult.Failure(response)

        return SyncResult.Success(
            result = parseResult()
        )
    }

}