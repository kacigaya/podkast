package app.podkast.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import app.kit.theme.Space
import app.kit.ui.Choice
import app.kit.ui.ChoiceButtons
import app.podkast.R
import app.podkast.ui.component.layout.OverPage
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.helper.formatSpeed
import kotlin.math.roundToInt

private val Presets = listOf(1f, 1.25f, 1.5f, 1.75f, 2f)

/** Snaps to steps of 0.05, without the tick marks that a slider with 75 steps would show. */
internal fun roundSpeed(speed: Float): Float = (speed * 20).roundToInt() / 20f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SpeedSheet(vm: MediaPlayerViewModel, onDismiss: () -> Unit) {
    val label = stringResource(R.string.common_playback_speed)
    val slider = remember { SliderState(vm.speed, 0, 0.25f..4f) }
    LaunchedEffect(vm.speed) { if(!slider.isDragging) slider.value = vm.speed }

    OverPage {
        ModalBottomSheet(onDismissRequest = onDismiss) {
            Column(
                Modifier.fillMaxWidth().padding(start = Space.S16, end = Space.S16, bottom = Space.S24),
                verticalArrangement = Arrangement.spacedBy(Space.S16),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(label, style = MaterialTheme.typography.titleLargeEmphasized)
                Text(formatSpeed(roundSpeed(slider.value)), style = MaterialTheme.typography.displayLargeEmphasized)

                Slider(
                    state = slider,
                    onValueChange = {
                        slider.value = it
                        vm.setPlaybackSpeed(roundSpeed(it))
                    },
                    modifier = Modifier.semantics {
                        contentDescription = label
                        stateDescription = formatSpeed(roundSpeed(slider.value))
                    }
                )

                ChoiceButtons(
                    choices = Presets.map { Choice(formatSpeed(it)) },
                    selected = Presets.indexOf(vm.speed),
                    onSelect = { vm.setPlaybackSpeed(Presets[it]) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
