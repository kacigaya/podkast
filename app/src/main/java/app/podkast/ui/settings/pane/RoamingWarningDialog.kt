package app.podkast.ui.settings.pane

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.kit.ui.ConfirmDialog
import app.podkast.R
import app.podkast.ui.component.layout.painter
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.settings.RoamingWarningDialogState
import app.podkast.ui.settings.SettingsViewModel
import kotlinx.coroutines.launch

@Composable
fun RoamingWarningDialog(vm: SettingsViewModel) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val db = LocalDatabase.current

    if(vm.roamingWarningDialogState.value == RoamingWarningDialogState.Hide) return

    fun dismiss() {
        vm.roamingWarningDialogState.value = RoamingWarningDialogState.Hide
    }

    ConfirmDialog(
        title = stringResource(R.string.route_settings_roaming_warning_title),
        text = stringResource(R.string.route_settings_roaming_warning_description),
        confirmLabel = stringResource(R.string.common_action_continue),
        cancelLabel = stringResource(R.string.common_action_abort),
        icon = Icons.Rounded.Warning.painter(),
        onConfirm = {
            scope.launch {
                when(vm.roamingWarningDialogState.value) {
                    is RoamingWarningDialogState.ShowUpdate -> {
                        vm.repository.behavior.setUpdatePodcastsInRoaming(true)
                        vm.requeueUpdates(context)
                    }

                    is RoamingWarningDialogState.ShowDownload -> {
                        vm.repository.behavior.setDownloadInRoaming(true)
                        vm.requeueDownloads(context, db)
                    }
                }

                dismiss()
            }
        },
        onDismiss = ::dismiss
    )
}
