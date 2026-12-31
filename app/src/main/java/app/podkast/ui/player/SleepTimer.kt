package app.podkast.ui.player

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AlarmOff
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.LastPage
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.res.stringResource
import app.kit.ui.ActionSheet
import app.kit.ui.SheetAction
import app.kit.ui.TimeDialog
import app.podkast.R
import app.podkast.background.SLEEP_AT_END_OF_EPISODE
import app.podkast.ui.component.layout.OverPage
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.media.MediaPlayerViewModel
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.ZonedDateTime

private val SleepMinutes = listOf(15, 30, 45, 60)

internal fun minutesUntil(trigger: Long, now: Long): Int =
    ((trigger - now + 59_999) / 60_000).coerceAtLeast(1).toInt()

@Composable
internal fun SleepTimerSheet(vm: MediaPlayerViewModel, onPickTime: () -> Unit, onDismiss: () -> Unit) {
    OverPage {
        ActionSheet(
            title = stringResource(R.string.common_sleep_timer),
            icon = Icons.Rounded.Bedtime.painter(),
            actions = SleepMinutes.map { minutes ->
                SheetAction(stringResource(R.string.template_min, minutes), Icons.Rounded.Timer.painter()) {
                    vm.setSleepTimer(System.currentTimeMillis() + minutes * 60_000L)
                }
            } + listOfNotNull(
                SheetAction(stringResource(R.string.sleep_timer_end_of_episode), Icons.Rounded.LastPage.painter()) {
                    vm.setSleepTimer(SLEEP_AT_END_OF_EPISODE)
                },
                SheetAction(
                    stringResource(R.string.common_sleep_timer_stop_at),
                    Icons.Rounded.Alarm.painter(),
                    onClick = onPickTime
                ),
                if(vm.sleepTimerTrigger != null) SheetAction(
                    stringResource(R.string.sleep_timer_turn_off),
                    Icons.Rounded.AlarmOff.painter()
                ) { vm.setSleepTimer(null) } else null
            ),
            onDismiss = onDismiss
        )
    }
}

@Composable
internal fun SleepTimeDialog(vm: MediaPlayerViewModel, onDismiss: () -> Unit) = TimeDialog(
    time = LocalTime.now().plusMinutes(30),
    onConfirm = {
        onDismiss()

        val now = ZonedDateTime.now()
        val today = now.with(it)
        val end = if(today.isAfter(now)) today else today.plusDays(1)
        vm.setSleepTimer(end.toInstant().toEpochMilli())
    },
    onDismiss = onDismiss,
    title = stringResource(R.string.common_sleep_timer_stop_at),
    confirmLabel = stringResource(R.string.common_action_save),
    cancelLabel = stringResource(R.string.common_action_abort)
)

@Composable
internal fun SleepStatus(vm: MediaPlayerViewModel) {
    val trigger = vm.sleepTimerTrigger
    val now by produceState(System.currentTimeMillis(), trigger) {
        while(trigger != null && trigger != SLEEP_AT_END_OF_EPISODE) {
            value = System.currentTimeMillis()
            delay(1_000)
        }
    }

    Text(
        when(trigger) {
            null -> ""
            SLEEP_AT_END_OF_EPISODE -> stringResource(R.string.sleep_timer_pauses_at_end)
            else -> stringResource(R.string.sleep_timer_pauses_in, minutesUntil(trigger, now))
        },
        style = MaterialTheme.typography.labelLargeEmphasized
    )
}
