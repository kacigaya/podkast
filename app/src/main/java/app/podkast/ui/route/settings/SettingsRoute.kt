package app.podkast.ui.route.settings

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Work
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.kit.ui.ConfirmDialog
import app.kit.ui.SettingsGroup
import app.kit.ui.SettingsRow
import app.podkast.BuildConfig
import app.podkast.R
import app.podkast.ui.component.layout.PodkastScreen
import app.podkast.ui.component.layout.painter
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.route.about.UpdateSettings
import app.podkast.ui.route.settings.pane.SettingsAppearanceKey
import app.podkast.ui.route.settings.pane.SettingsBackgroundActivityKey
import app.podkast.ui.route.settings.pane.SettingsDatabaseKey
import app.podkast.ui.route.settings.pane.SettingsDebugKey
import app.podkast.ui.route.settings.pane.SettingsDownloadsAndStorageKey
import app.podkast.ui.route.settings.pane.SettingsPlaybackKey
import app.podkast.ui.route.settings.pane.SettingsPrivacyKey
import app.podkast.ui.route.settings.pane.SettingsSynchronizationKey
import app.podkast.ui.vm.RoamingWarningDialogState
import app.podkast.ui.vm.SettingsViewModel
import kotlinx.coroutines.launch

private class SettingsCategory(
    @param:StringRes val label: Int,
    val icon: ImageVector,
    val key: () -> SettingsPaneKey
)

private val categories = listOf(
    SettingsCategory(R.string.route_settings_appearance, Icons.Rounded.ColorLens, ::SettingsAppearanceKey),
    SettingsCategory(R.string.route_settings_playback, Icons.Rounded.PlayArrow, ::SettingsPlaybackKey),
    SettingsCategory(R.string.route_settings_database_and_backup, Icons.Rounded.Storage, ::SettingsDatabaseKey),
    SettingsCategory(R.string.route_settings_background_activity, Icons.Rounded.Construction, ::SettingsBackgroundActivityKey),
    SettingsCategory(R.string.route_settings_downloads_and_storage, Icons.Rounded.Download, ::SettingsDownloadsAndStorageKey),
    SettingsCategory(R.string.route_settings_synchronization, Icons.Rounded.Sync, ::SettingsSynchronizationKey),
    SettingsCategory(R.string.route_settings_privacy, Icons.Rounded.Visibility, ::SettingsPrivacyKey)
)

@Composable
fun SettingsRoute(
    onAbout: () -> Unit,
    onPane: (key: SettingsPaneKey) -> Unit,
    onBack: () -> Unit
) {
    PodkastScreen(
        title = stringResource(R.string.route_settings),
        onBack = onBack
    ) {
        if(!BuildConfig.DEBUG) item { UpdateSettings() }

        item {
            SettingsGroup {
                categories.forEachIndexed { index, category ->
                    SettingsRow(
                        title = stringResource(category.label),
                        icon = category.icon.painter(),
                        index = index,
                        count = categories.size,
                        onClick = { onPane(category.key()) }
                    )
                }
            }
        }

        item {
            SettingsGroup {
                SettingsRow(
                    title = stringResource(R.string.route_settings_about),
                    summary = stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                    icon = Icons.Rounded.Info.painter(),
                    index = 0,
                    count = 2,
                    onClick = onAbout
                )

                SettingsRow(
                    title = "Debug",
                    icon = Icons.Rounded.Work.painter(),
                    index = 1,
                    count = 2,
                    onClick = { onPane(SettingsDebugKey()) }
                )
            }
        }
    }
}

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
