package app.podkast.api.sync.model.result

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UploadChangesResult(
    val timestamp: Long,
    @SerialName("update_urls")
    val updateUrls: List<List<String>> = listOf()
)
