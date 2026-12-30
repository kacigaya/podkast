package app.podkast.api.sync.route

import app.podkast.api.sync.SyncClient
import app.podkast.api.sync.model.EpisodeAction
import app.podkast.api.sync.model.result.EpisodeActionsGetResult
import app.podkast.api.sync.model.result.SyncResult
import app.podkast.api.sync.model.result.UploadChangesResult
import app.podkast.utils.json
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.path
import io.ktor.http.takeFrom
import kotlinx.serialization.json.encodeToJsonElement

/**
 * @param aggregated Only return latest actions, null if the server has no such parameter
 */
class EpisodeActions(
    private val client: SyncClient,
    private val uploadPath: Array<String>,
    private val getPath: Array<String>,
    private val aggregated: Boolean? = null
) {

    /**
     * Upload episode actions
     *
     * @param actions List of episode actions
     * @return whether update was successful
     */
    suspend fun upload(
        actions: List<EpisodeAction>
    ): SyncResult.Success<UploadChangesResult> {
        val response = client.httpClient.post {
            url {
                takeFrom(client.baseUrl)
                path(*uploadPath)
            }

            contentType(ContentType.Application.Json)

            setBody(
                json.encodeToJsonElement(actions)
            )
        }

        return client.parseResponse(
            response = response
        ) {
            response.body<UploadChangesResult>()
        }
    }

    /**
     * Get episode actions
     *
     * @param since UNIX timestamp (seconds)
     */
    suspend fun get(
        since: Long
    ): SyncResult.Success<EpisodeActionsGetResult> {
        val response = client.httpClient.get {
            url {
                takeFrom(client.baseUrl)
                path(*getPath)
            }

            parameter("since", since)
            parameter("aggregated", aggregated)
        }

        return client.parseResponse(
            response = response
        ) {
            response.body<EpisodeActionsGetResult>()
        }
    }

}
