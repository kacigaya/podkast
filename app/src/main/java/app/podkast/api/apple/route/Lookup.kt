package app.podkast.api.apple.route

import app.podkast.api.apple.ApplePodcastClient
import app.podkast.api.apple.model.top.LookupResponse
import app.podkast.utils.json
import io.ktor.client.call.body
import io.ktor.client.request.get

class Lookup(
    val client: ApplePodcastClient
) : ApiRoute(client) {

    suspend fun getRssFeedUrl(
        id: String
    ): String {
        val body = client.httpClient.get("https://itunes.apple.com/lookup?id=$id")
            .body<String>()

        val response = json.decodeFromString<LookupResponse>(body)
        return response.results.first().feedUrl
    }

}