package app.podkast.api.sync.model.result

import kotlinx.serialization.Serializable

@Serializable
data class UploadChangesResult(
    val timestamp: Long
)
