package app.podkast.ui.component.episode

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.helper.formatEpisodePlayTime

@Composable
fun EpisodePlayIconButton(bundle: PodcastEpisodeBundle) {
    val context = LocalContext.current
    val vm = viewModel<MediaPlayerViewModel>()
    val isPlaying = vm.isPlaying(bundle.episode.id)

    FilledTonalIconToggleButton(
        checked = isPlaying,
        onCheckedChange = { vm.toggle(context, bundle) },
        shapes = IconButtonDefaults.toggleableShapes(),
        colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
            checkedContainerColor = MaterialTheme.colorScheme.primary,
            checkedContentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Icon(
            if(isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            stringResource(if(isPlaying) R.string.common_action_pause else R.string.common_action_play)
        )
    }
}

/** The main action of a page. [playLabel] is for an episode that the listener has not started. */
@Composable
fun EpisodeMainButton(
    bundle: PodcastEpisodeBundle,
    playLabel: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vm = viewModel<MediaPlayerViewModel>()

    val isPlaying = vm.isPlaying(bundle.episode.id)
    val state = bundle.playState?.takeUnless { it.played }?.state ?: 0
    val height = ButtonDefaults.MediumContainerHeight

    Button(
        onClick = { vm.toggle(context, bundle) },
        shapes = ButtonDefaults.shapesFor(height),
        modifier = modifier.heightIn(height),
        contentPadding = ButtonDefaults.contentPaddingFor(height, hasStartIcon = true)
    ) {
        Icon(
            if(isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            null,
            Modifier.size(ButtonDefaults.iconSizeFor(height))
        )

        Text(
            text = when {
                isPlaying -> stringResource(R.string.common_action_pause)
                state > 0 -> stringResource(
                    R.string.episode_resume,
                    formatEpisodePlayTime(context, bundle.episode.duration, state)
                )
                else -> playLabel
            },
            modifier = Modifier.padding(start = ButtonDefaults.iconSpacingFor(height)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = ButtonDefaults.textStyleFor(height)
        )
    }
}
