package app.podkast.api.sync

import app.podkast.api.sync.model.result.AuthResult
import app.podkast.api.sync.model.result.SyncResult
import app.podkast.api.sync.route.EpisodeActions
import app.podkast.api.sync.route.Subscriptions
import io.ktor.client.HttpClient
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode

interface SyncClient {
    val httpClient: HttpClient
    val baseUrl: String

    val episodeActions: EpisodeActions
    val subscriptions: Subscriptions

    /**
     * Relogin (only supported in gpodder)
     */
    suspend fun relogin(): SyncResult<AuthResult> = SyncResult.NotSupported()

    suspend fun <T> parseResponse(
        response: HttpResponse,
        parseResult: suspend () -> T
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
