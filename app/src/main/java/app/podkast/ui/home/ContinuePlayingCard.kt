package app.podkast.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.ui.component.common.Cover
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.helper.formatPlayState
import app.podkast.ui.theme.rememberArtworkScheme

@Composable
fun ContinuePlayingCard(
    bundle: PodcastEpisodeBundle,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) = MaterialTheme(colorScheme = rememberArtworkScheme(bundle.episode.imageSeedColor)) {
    val context = LocalContext.current
    val vm = viewModel<MediaPlayerViewModel>()
    val colors = MaterialTheme.colorScheme

    val episode = bundle.episode
    val isPlaying = vm.isPlaying(episode.id)
    val wave by animateFloatAsState(
        if(isPlaying) 1f else 0f,
        MaterialTheme.motionScheme.slowEffectsSpec(),
        label = "wave height"
    )

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.primaryContainer
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Cover(episode.imageUrl, Modifier.size(96.dp), MaterialTheme.shapes.largeIncreased)

                Column(Modifier.weight(1f)) {
                    Text(
                        episode.title,
                        minLines = 2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleLargeEmphasized
                    )
                    Text(
                        episode.podcastTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledIconToggleButton(
                    checked = isPlaying,
                    onCheckedChange = { vm.toggle(context, bundle) },
                    shapes = IconButtonDefaults.toggleableShapes(),
                    modifier = Modifier.size(88.dp, 56.dp),
                    colors = IconButtonDefaults.filledIconToggleButtonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                        checkedContainerColor = colors.primary,
                        checkedContentColor = colors.onPrimary
                    )
                ) {
                    Icon(
                        if(isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        stringResource(if(isPlaying) R.string.common_action_pause else R.string.common_action_play),
                        Modifier.size(28.dp)
                    )
                }

                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearWavyProgressIndicator(
                        progress = {
                            (bundle.playState?.state ?: 0) / episode.duration.coerceAtLeast(1).toFloat()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        trackColor = colors.onPrimaryContainer.copy(alpha = 0.22f),
                        amplitude = { wave }
                    )
                    Text(
                        formatPlayState(context, bundle),
                        style = MaterialTheme.typography.labelLargeEmphasized
                    )
                }
            }
        }
    }
}
