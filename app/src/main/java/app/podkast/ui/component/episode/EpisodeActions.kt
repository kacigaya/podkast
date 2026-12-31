package app.podkast.ui.component.episode

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.ui.component.content.SaveToListBottomSheet

/** Returns a function that opens the sheet with every action for the episode. */
@Composable
fun rememberEpisodeActions(bundle: PodcastEpisodeBundle): () -> Unit {
    val scope = rememberCoroutineScope()
    var showActions by remember { mutableStateOf(false) }
    var showSaveToList by remember { mutableStateOf(false) }

    if(showActions) EpisodeActionSheet(
        bundle = bundle,
        scope = scope,
        onSaveToList = { showSaveToList = true },
        onDismiss = { showActions = false }
    )

    if(showSaveToList) SaveToListBottomSheet(
        contentId = bundle.episode.id,
        isPodcast = false
    ) {
        showSaveToList = false
    }

    return { showActions = true }
}
