package app.podkast.ui.dialog.bottomsheet.media

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kit.theme.Space
import app.kit.ui.SliderRow
import app.podkast.R
import app.podkast.ui.component.layout.painter
import app.podkast.ui.vm.MediaPlayerViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaPlayerSpeedBottomSheet(
    onDismiss: () -> Unit
) {
    val vm = viewModel<MediaPlayerViewModel>()

    var speed by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(vm.speed) { speed = vm.speed }

    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        SliderRow(
            modifier = Modifier.padding(Space.S16),
            title = stringResource(R.string.common_playback_speed),
            value = speed,
            onValueChange = {
                speed = it
                vm.setPlaybackSpeed(speed)
            },
            valueText = String.format(Locale.getDefault(), "%.2f", speed) + "x",
            valueRange = 0.25f..4f,
            steps = 14,
            icon = Icons.Rounded.Speed.painter()
        )
    }
}
