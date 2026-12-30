package app.podkast.ui.dialog.bottomsheet.media

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kit.theme.Space
import app.kit.ui.SettingsGroup
import app.kit.ui.SettingsRow
import app.kit.ui.SliderRow
import app.kit.ui.TimeDialog
import app.kit.ui.rememberTimeFormatter
import app.podkast.R
import app.podkast.ui.component.layout.painter
import app.podkast.ui.vm.MediaPlayerViewModel
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaPlayerSleepTimerBottomSheet(
    onDismiss: () -> Unit
) {
    val vm = viewModel<MediaPlayerViewModel>()

    val remaining by vm.getSleepTimerState()
    var minutes by remember { mutableFloatStateOf(0f) }
    var showTimeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(remaining) { minutes = (remaining ?: 0).coerceIn(0, 90).toFloat() }

    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        SettingsGroup(Modifier.padding(Space.S16)) {
            SliderRow(
                title = stringResource(R.string.common_sleep_timer),
                value = minutes,
                onValueChange = { minutes = it },
                valueText = when(minutes) {
                    0f -> stringResource(R.string.common_sleep_timer_off)
                    else -> stringResource(R.string.template_min, minutes.roundToInt())
                },
                valueRange = 0f..90f,
                steps = 17,
                icon = Icons.Rounded.Bedtime.painter(),
                onValueChangeFinished = {
                    vm.setSleepTimer(
                        if(minutes == 0f) null
                        else System.currentTimeMillis() + minutes.roundToInt() * 60_000L
                    )
                },
                index = 0,
                count = 2
            )

            SettingsRow(
                title = stringResource(R.string.common_sleep_timer_stop_at),
                summary = vm.sleepTimerTrigger?.let {
                    rememberTimeFormatter().format(Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()))
                },
                icon = Icons.Rounded.Alarm.painter(),
                index = 1,
                count = 2,
                onClick = { showTimeDialog = true }
            )
        }
    }

    if(showTimeDialog) TimeDialog(
        time = LocalTime.now().plusMinutes(30),
        onConfirm = {
            showTimeDialog = false

            val now = ZonedDateTime.now()
            val today = now.with(it)
            val end = if(today.isAfter(now)) today else today.plusDays(1)
            vm.setSleepTimer(end.toInstant().toEpochMilli())
        },
        onDismiss = { showTimeDialog = false },
        title = stringResource(R.string.common_sleep_timer_stop_at),
        confirmLabel = stringResource(R.string.common_action_save),
        cancelLabel = stringResource(R.string.common_action_abort)
    )
}
