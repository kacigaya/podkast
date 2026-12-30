package app.podkast.ui.route.settings.pane

import android.annotation.SuppressLint
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Update
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kit.ui.SettingsGroup
import app.kit.ui.SettingsRow
import app.kit.ui.SliderRow
import app.podkast.R
import app.podkast.ui.component.layout.PodkastScreen
import app.podkast.ui.component.layout.painter
import app.podkast.ui.formatFileSize
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.route.settings.RoamingWarningDialog
import app.podkast.ui.route.settings.SettingsPaneKey
import app.podkast.ui.vm.RoamingWarningDialogState
import app.podkast.ui.vm.SettingsViewModel
import app.podkast.ui.vm.UPDATE_PODCASTS_INTERVAL_VALUES
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@SuppressLint("ParcelCreator")
@Serializable
class SettingsBackgroundActivityKey : SettingsPaneKey()

@Composable
fun SettingsBackgroundActivityPane(
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val db = LocalDatabase.current
    val settingsRepository = LocalSettingsRepository.current
    val vm = viewModel { SettingsViewModel(db, settingsRepository) }

    val updateInRoaming by vm.repository.behavior.updatePodcastsInRoaming.collectAsState(false)
    val savedInterval by vm.repository.behavior.updatePodcastsIntervalMinutes.collectAsState(60)
    var position by remember(savedInterval) {
        mutableFloatStateOf(UPDATE_PODCASTS_INTERVAL_VALUES.indexOfFirst { it >= savedInterval }.toFloat())
    }
    val minutes = UPDATE_PODCASTS_INTERVAL_VALUES[position.roundToInt()]

    PodkastScreen(
        title = stringResource(R.string.route_settings_background_activity),
        onBack = onBack
    ) {
        item {
            val dataUsage = vm.avgUpdateRunDataUsage.value
            val count = if(dataUsage == null) 2 else 3

            SettingsGroup {
                SettingsRow(
                    title = stringResource(R.string.route_settings_background_activity_allow_update_while_roaming),
                    summary = stringResource(R.string.route_settings_background_activity_allow_update_while_roaming_description),
                    icon = Icons.Rounded.Public.painter(),
                    checked = updateInRoaming,
                    onCheckedChange = {
                        if(it) {
                            vm.roamingWarningDialogState.value = RoamingWarningDialogState.ShowUpdate
                        } else {
                            scope.launch {
                                vm.repository.behavior.setUpdatePodcastsInRoaming(false)
                                vm.requeueUpdates(context)
                            }
                        }
                    },
                    index = 0,
                    count = count
                )

                SliderRow(
                    title = stringResource(R.string.route_settings_background_activity_update_frequency),
                    value = position,
                    onValueChange = { position = it },
                    valueText = formatInterval(minutes),
                    valueRange = 0f..UPDATE_PODCASTS_INTERVAL_VALUES.lastIndex.toFloat(),
                    steps = UPDATE_PODCASTS_INTERVAL_VALUES.size - 2,
                    icon = Icons.Rounded.Update.painter(),
                    onValueChangeFinished = {
                        scope.launch {
                            vm.repository.behavior.setUpdatePodcastsIntervalMinutes(
                                UPDATE_PODCASTS_INTERVAL_VALUES[position.roundToInt()]
                            )
                            vm.requeueUpdates(context)
                        }
                    },
                    index = 1,
                    count = count
                )

                if(dataUsage != null) SettingsRow(
                    title = stringResource(R.string.route_settings_background_activity_data_usage),
                    summary = stringResource(
                        R.string.route_settings_background_activity_update_frequency_usage,
                        formatFileSize((1440 * 30L / minutes) * dataUsage)
                    ),
                    icon = Icons.Rounded.DataUsage.painter(),
                    index = 2,
                    count = count
                )
            }
        }
    }

    RoamingWarningDialog(vm)
}

@Composable
private fun formatInterval(interval: Int): String {
    val hours = interval / 60
    val minutes = interval % 60

    return when {
        hours == 0 -> stringResource(
            R.string.route_settings_background_activity_update_frequency_every_min,
            minutes
        )

        minutes == 0 -> stringResource(
            R.string.route_settings_background_activity_update_frequency_every_hours,
            hours
        )

        else -> stringResource(
            R.string.route_settings_background_activity_update_frequency_every_hours_mins,
            hours,
            minutes
        )
    }
}
