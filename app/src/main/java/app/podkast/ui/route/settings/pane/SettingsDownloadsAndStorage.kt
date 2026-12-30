package app.podkast.ui.route.settings.pane

import android.annotation.SuppressLint
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kit.ui.RadioRow
import app.kit.ui.SettingsGroup
import app.kit.ui.SettingsRow
import app.podkast.R
import app.podkast.ui.component.layout.PodkastScreen
import app.podkast.ui.component.layout.painter
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.route.settings.RoamingWarningDialog
import app.podkast.ui.route.settings.SettingsPaneKey
import app.podkast.ui.vm.DeleteDownloadsAfterValues
import app.podkast.ui.vm.RoamingWarningDialogState
import app.podkast.ui.vm.SettingsViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@SuppressLint("ParcelCreator")
@Serializable
class SettingsDownloadsAndStorageKey : SettingsPaneKey()

@Composable
fun SettingsDownloadsAndStoragePane(
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val db = LocalDatabase.current
    val settingsRepository = LocalSettingsRepository.current
    val vm = viewModel { SettingsViewModel(db, settingsRepository) }
    val behavior = settingsRepository.behavior

    val downloadMetered by behavior.downloadMetered.collectAsState(false)
    val downloadInRoaming by behavior.downloadInRoaming.collectAsState(false)
    val applySettingsForAutoDownloads by behavior.applySettingsForAutoDownloads.collectAsState(false)
    val deletePlayedDownloads by behavior.deletePlayedDownloads.collectAsState(false)
    val deleteAfterSeconds by behavior.deleteDownloadsAfterSeconds.collectAsState(-1)

    PodkastScreen(
        title = stringResource(R.string.route_settings_downloads_and_storage),
        onBack = onBack
    ) {
        item {
            SettingsGroup {
                SettingsRow(
                    title = stringResource(R.string.route_settings_downloads_and_storage_allow_mobile_downloads),
                    summary = stringResource(R.string.route_settings_downloads_and_storage_allow_mobile_downloads_description),
                    icon = Icons.Rounded.SignalCellularAlt.painter(),
                    checked = downloadMetered,
                    onCheckedChange = {
                        scope.launch {
                            behavior.setDownloadMetered(it)
                            vm.requeueDownloads(context, db)
                        }
                    },
                    index = 0,
                    count = 3
                )

                SettingsRow(
                    title = stringResource(R.string.route_settings_downloads_and_storage_allow_while_roaming),
                    summary = stringResource(R.string.route_settings_downloads_and_storage_allow_while_roaming_description),
                    icon = Icons.Rounded.Public.painter(),
                    enabled = downloadMetered,
                    checked = downloadInRoaming,
                    onCheckedChange = {
                        if(it) {
                            vm.roamingWarningDialogState.value = RoamingWarningDialogState.ShowDownload
                        } else {
                            scope.launch {
                                behavior.setDownloadInRoaming(false)
                                vm.requeueDownloads(context, db)
                            }
                        }
                    },
                    index = 1,
                    count = 3
                )

                SettingsRow(
                    title = stringResource(R.string.route_settings_downloads_and_storage_include_automatic_downloads),
                    summary = stringResource(R.string.route_settings_downloads_and_storage_include_automatic_downloads_description),
                    icon = Icons.Rounded.FileDownload.painter(),
                    enabled = downloadMetered,
                    checked = applySettingsForAutoDownloads,
                    onCheckedChange = { scope.launch { behavior.setApplySettingsForAutoDownloads(it) } },
                    index = 2,
                    count = 3
                )
            }
        }

        item {
            SettingsGroup {
                SettingsRow(
                    title = stringResource(R.string.route_settings_downloads_and_storage_delete_played_downloads),
                    summary = stringResource(R.string.route_settings_downloads_and_storage_delete_played_downloads_description),
                    icon = Icons.Rounded.CleaningServices.painter(),
                    checked = deletePlayedDownloads,
                    onCheckedChange = { scope.launch { behavior.setDeletePlayedDownloads(it) } }
                )
            }
        }

        item {
            SettingsGroup(
                modifier = Modifier.selectableGroup(),
                title = stringResource(R.string.route_settings_downloads_and_storage_delete_downloads_after)
            ) {
                DeleteDownloadsAfterValues.entries.forEach { value ->
                    RadioRow(
                        title = stringResource(value.label),
                        selected = value.seconds == deleteAfterSeconds,
                        onSelect = { scope.launch { behavior.setDeleteDownloadsAfterSeconds(value.seconds) } },
                        index = value.ordinal,
                        count = DeleteDownloadsAfterValues.entries.size
                    )
                }
            }
        }
    }

    RoamingWarningDialog(vm)
}
