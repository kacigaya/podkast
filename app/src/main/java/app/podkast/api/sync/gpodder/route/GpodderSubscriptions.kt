package app.podkast.api.sync.gpodder.route

import app.podkast.api.sync.gpodder.GpodderClient
import app.podkast.api.sync.model.result.SyncResult
import app.podkast.api.sync.route.Subscriptions
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.path
import io.ktor.http.takeFrom

class GpodderSubscriptions(
    private val client: GpodderClient,
    path: Array<String>
) : Subscriptions(client, uploadPath = path, getPath = path) {

    /**
     * Upload subscriptions
     *
     * @param origins List of subscription URLs
     * @return whether update was successful
     */
    override suspend fun upload(
        origins: List<String>
    ): SyncResult.Success<*> {
        val response = client.httpClient.put {
            url {
                takeFrom(client.baseUrl)
                path("subscriptions", client.username, "${client.deviceId}.json")
            }

            contentType(ContentType.Application.Json)

            setBody(
                origins
            )
        }

        return client.parseResponse(
            response = response
        ) { }
    }

}
