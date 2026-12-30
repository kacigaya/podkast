package app.podkast.api.db.model.list

import androidx.room.Embedded

data class ListWithContains(
    @Embedded val list: ListModel,
    val contains: Boolean
)
