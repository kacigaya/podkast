package app.podkast.api.db.model.list

/** The total length of the episodes in a list, in seconds. */
data class ListDuration(
    val listId: Int,
    val duration: Int
)
