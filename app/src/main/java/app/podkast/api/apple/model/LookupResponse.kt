package app.podkast.api.apple.model

import kotlinx.serialization.Serializable

@Serializable
data class LookupResponse(
    val resultCount: Long,
    val results: List<LookupResult>,
)

@Serializable
data class LookupResult(
    val feedUrl: String
)
