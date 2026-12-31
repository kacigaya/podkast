package app.podkast.ui.component.episode

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.episode.PodcastEpisodeDownloadState
import app.podkast.manager.DownloadManager
import app.podkast.ui.component.button.StateDisplayingIconToggleButton
import app.podkast.ui.helper.LocalDatabase
import kotlinx.coroutines.launch

private val stateMap = mapOf(
    (-1)
            to (Pair(Icons.Rounded.Download, R.string.common_action_download)),

    PodcastEpisodeDownloadState.NOT_DOWNLOADED.value
            to (Pair(Icons.Rounded.DownloadForOffline, R.string.common_waiting)),

    PodcastEpisodeDownloadState.DOWNLOADING.value
            to (Pair(Icons.Rounded.Downloading, R.string.common_downloading)),

    PodcastEpisodeDownloadState.DOWNLOADED.value
            to (Pair(Icons.Rounded.DownloadDone, R.string.common_downloaded))
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PodcastEpisodeDownloadButton(
    bundle: PodcastEpisodeBundle
) {
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    val db = LocalDatabase.current

    val showDownloadManagementBottomSheet = remember { mutableStateOf(false) }

    val animateState = remember { Animatable(0f) }
    val firstAnim = remember { mutableStateOf(true) }

    LaunchedEffect(bundle) {
        val targetValue = when(bundle.download?.state) {
            null -> 0f
            PodcastEpisodeDownloadState.DOWNLOADING.value -> (
                    bundle.download.progress.toFloat() /
                            bundle.download.size.coerceAtLeast(1)
                    )

            else -> 1f
        }

        if(firstAnim.value) {
            animateState.snapTo(targetValue)
            firstAnim.value = false
        } else {
            animateState.animateTo(
                targetValue = targetValue,
                animationSpec = tween(250)
            )
        }
    }

    fun onCheckedChange() {
        scope.launch {
            if(bundle.download == null) {
                DownloadManager.downloadEpisode(context, db, bundle.episode.id)
            } else {
                showDownloadManagementBottomSheet.value = true
            }
        }
    }

    StateDisplayingIconToggleButton(
        state = animateState.value,
        minimumState = 0f,
        checked = bundle.download != null,
        colors = IconButtonDefaults.iconToggleButtonColors(
            checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        onCheckedChange = { onCheckedChange() }
    ) {
        AnimatedContent(bundle.download?.state) { state ->
            val (icon, label) = stateMap.getValue(state ?: -1)
            Icon(icon, stringResource(label))
        }
    }

    if(showDownloadManagementBottomSheet.value) DownloadManagementBottomSheet(
        bundle = bundle,
        scope = scope,
        onDismiss = {
            showDownloadManagementBottomSheet.value = false
        }
    )
}
