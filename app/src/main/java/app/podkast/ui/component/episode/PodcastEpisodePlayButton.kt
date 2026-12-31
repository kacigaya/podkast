package app.podkast.ui.component.episode

import androidx.compose.animation.AnimatedContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.ui.component.button.ButtonLabelWithIconInset
import app.podkast.ui.component.button.StateDisplayingToggleButton
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.helper.formatPlayState

private enum class ButtonState {
    PLAYING,
    PLAYED,
    NOT_PLAYING
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PodcastEpisodePlayButton(
    bundle: PodcastEpisodeBundle
) {
    val context = LocalContext.current
    val vm = viewModel<MediaPlayerViewModel>()

    val episode = bundle.episode
    val playState = bundle.playState

    val isCurrentlyEpisode = vm.metadataEpisodeId == episode.id

    val buttonState = when {
        vm.isPlaying(episode.id) -> ButtonState.PLAYING
        playState?.played == true -> ButtonState.PLAYED
        else -> ButtonState.NOT_PLAYING
    }

    StateDisplayingToggleButton(
        state = when(buttonState) {
            ButtonState.PLAYED -> 1f
            else -> (playState?.state ?: 0) / episode.duration.toFloat()
        },
        minimumState = 0.03f,
        checked = isCurrentlyEpisode,
        onCheckedChange = { vm.toggle(context, bundle) },
        colors = ToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        AnimatedContent(buttonState) { state ->
            ButtonLabelWithIconInset(
                icon = when(state) {
                    ButtonState.PLAYING -> Icons.Rounded.Pause
                    ButtonState.PLAYED -> Icons.Rounded.PlayCircleOutline
                    ButtonState.NOT_PLAYING -> Icons.Rounded.PlayArrow
                },
                label = formatPlayState(context, bundle)
            )
        }
    }
}
