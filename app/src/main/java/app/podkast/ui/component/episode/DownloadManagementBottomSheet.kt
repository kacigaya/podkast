package app.podkast.ui.component.episode

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.kit.ui.ActionSheet
import app.kit.ui.SheetAction
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.episode.PodcastEpisodeDownloadState
import app.podkast.manager.DownloadManager
import app.podkast.ui.component.layout.OverPage
import app.podkast.ui.component.layout.painter
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.formatFileSize
import app.podkast.ui.helper.formatPubDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun DownloadManagementBottomSheet(
    bundle: PodcastEpisodeBundle,
    scope: CoroutineScope,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val db = LocalDatabase.current
    val download = bundle.download ?: return

    OverPage {
        ActionSheet(
            title = bundle.episode.title,
            summary = listOf(
                stringResource(download.parseState().label),
                formatFileSize(
                    when(download.state) {
                        PodcastEpisodeDownloadState.DOWNLOADED.value -> download.size
                        else -> download.progress
                    }
                ),
                formatPubDate(context, download.timestamp / 1000)
            ).joinToString(" · "),
            icon = Icons.Rounded.Download.painter(),
            actions = listOf(
                SheetAction(
                    label = stringResource(R.string.common_action_delete_download),
                    icon = Icons.Rounded.Delete.painter(),
                    destructive = true
                ) {
                    scope.launch { DownloadManager.deleteEpisodeDownload(context, db, bundle.episode) }
                }
            ),
            onDismiss = onDismiss
        )
    }
}
