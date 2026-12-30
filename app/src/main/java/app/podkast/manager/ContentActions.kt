package app.podkast.manager

import app.podkast.api.db.AppDatabase
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.list.SystemLists

suspend fun AppDatabase.setPlayed(bundle: PodcastEpisodeBundle, played: Boolean) {
    val episode = bundle.episode

    if(played) {
        podcastEpisodes().unnewAndUpdateNewEpisodesCount(
            origin = episode.origin,
            episodeId = episode.id
        )
        podcastEpisodePlayStates().savePlayed(episode.id, true)
    } else {
        podcastEpisodePlayStates().set(episode.id, 0, false)
    }

    syncActions().addPlayState(
        origin = episode.origin,
        episodeId = episode.id,
        audioUrl = episode.audioUrl,
        duration = episode.duration,
        state = if(played) episode.duration else 0,
        played = played
    )
}

suspend fun AppDatabase.setFavorite(contentId: String, isPodcast: Boolean, favorite: Boolean) {
    if(favorite) {
        listItems().addListItemAndRefreshItemCount(
            listId = SystemLists.FAVORITES.id,
            contentId = contentId,
            isPodcast = isPodcast,
            position = listItems().getNextPosition(SystemLists.FAVORITES.id) ?: 0
        )
    } else {
        val item = listItems().get(
            listId = SystemLists.FAVORITES.id,
            contentId = contentId
        )

        listItems().deleteAndReindex(
            listId = item.listId,
            itemId = item.id,
            deletedPosition = item.position
        )
    }
}
