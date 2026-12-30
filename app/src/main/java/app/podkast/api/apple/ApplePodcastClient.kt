package app.podkast.api.apple

import app.podkast.api.apple.route.Lookup
import app.podkast.api.apple.route.Search
import app.podkast.api.apple.route.TopPodcasts
import app.podkast.utils.json
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json

class ApplePodcastClient {

    val httpClient = HttpClient {
        followRedirects = true

        install(ContentNegotiation) {
            json(json = json)
        }
    }

    val lookup = Lookup(this)
    val search = Search(this)
    val topPodcasts = TopPodcasts(this)

}