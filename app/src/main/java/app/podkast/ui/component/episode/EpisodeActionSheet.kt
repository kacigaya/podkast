package app.podkast.ui.component.episode

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistRemove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kit.ui.ActionSheet
import app.kit.ui.SheetAction
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.manager.DownloadManager
import app.podkast.manager.setFavorite
import app.podkast.manager.setPlayed
import app.podkast.ui.component.layout.OverPage
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.helper.LocalDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun EpisodeActionSheet(
    bundle: PodcastEpisodeBundle,
    scope: CoroutineScope,
    onSaveToList: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val db = LocalDatabase.current
    val player = viewModel<MediaPlayerViewModel>()

    val episode = bundle.episode
    val isPlayed = bundle.playState?.played == true
    val isPlaying = player.isPlaying(episode.id)
    val isQueued = player.isQueued(episode.id)
    val isFavorite by remember(episode.id) { db.listItems().isFavorite(episode.id) }.collectAsState(false)

    OverPage {
        ActionSheet(
            title = episode.title,
            summary = episode.podcastTitle,
            icon = painterResource(R.drawable.ic_notification_icon),
            primary = listOf(
                SheetAction(
                    label = stringResource(if(isPlaying) R.string.common_action_pause else R.string.common_action_play),
                    icon = (if(isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow).painter()
                ) {
                    player.toggle(context, bundle)
                },
                SheetAction(
                    label = stringResource(
                        if(isPlayed) R.string.common_action_mark_as_unplayed else R.string.common_action_mark_as_played
                    ),
                    icon = (if(isPlayed) Icons.Rounded.RestartAlt else Icons.Rounded.Check).painter()
                ) {
                    scope.launch { db.setPlayed(bundle, !isPlayed) }
                }
            ),
            actions = listOfNotNull(
                if(player.isPlayerVisible && player.metadataEpisodeId != episode.id) SheetAction(
                    label = stringResource(
                        if(isQueued) R.string.common_action_remove_from_queue else R.string.common_action_add_to_queue
                    ),
                    icon = (if(isQueued) Icons.Rounded.PlaylistRemove else Icons.AutoMirrored.Rounded.PlaylistAdd).painter()
                ) {
                    if(isQueued) player.dequeue(episode.id) else player.enqueue(context, bundle)
                } else null,
                SheetAction(
                    label = stringResource(
                        if(isFavorite) R.string.common_action_remove_from_favorites else R.string.common_action_add_to_favorites
                    ),
                    icon = (if(isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder).painter()
                ) {
                    scope.launch { db.setFavorite(episode.id, isPodcast = false, favorite = !isFavorite) }
                },
                SheetAction(
                    label = stringResource(R.string.common_action_save_to_list),
                    icon = Icons.Rounded.BookmarkBorder.painter(),
                    onClick = onSaveToList
                ),
                if(bundle.download == null) SheetAction(
                    label = stringResource(R.string.common_action_download),
                    icon = Icons.Rounded.Download.painter()
                ) {
                    scope.launch { DownloadManager.downloadEpisode(context, db, episode.id) }
                } else SheetAction(
                    label = stringResource(R.string.common_action_delete_download),
                    icon = Icons.Rounded.Delete.painter(),
                    destructive = true
                ) {
                    scope.launch { DownloadManager.deleteEpisodeDownload(context, db, episode) }
                }
            ),
            onDismiss = onDismiss
        )
    }
}
