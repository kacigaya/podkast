package app.podkast.ui.settings.pane

import android.annotation.SuppressLint
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kit.ui.SettingsGroup
import app.kit.ui.SettingsRow
import app.podkast.R
import app.podkast.ui.component.layout.PodkastScreen
import app.podkast.ui.component.layout.painter
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.settings.ExportDatabaseState
import app.podkast.ui.settings.SettingsPaneKey
import app.podkast.ui.settings.SettingsViewModel
import kotlinx.serialization.Serializable

@SuppressLint("ParcelCreator")
@Serializable
class SettingsDatabaseKey : SettingsPaneKey()

@Composable
fun SettingsDatabasePane(
    onBack: () -> Unit,

    onRestore: () -> Unit,
    onOpmlImport: () -> Unit
) {
    val context = LocalContext.current

    val db = LocalDatabase.current
    val settingsRepository = LocalSettingsRepository.current
    val vm = viewModel { SettingsViewModel(db, settingsRepository) }

    PodkastScreen(
        title = stringResource(R.string.route_settings_database_and_backup),
        onBack = onBack
    ) {
        item {
            val size = remember { vm.calculateDatabaseSize(context) }
            val state = vm.exportDatabaseState.value
            val shareTitle = stringResource(R.string.route_settings_database_export_share_title)

            SettingsGroup {
                SettingsRow(
                    title = stringResource(R.string.route_settings_database_storage_used),
                    summary = size,
                    icon = Icons.Rounded.DataUsage.painter(),
                    index = 0,
                    count = 3
                )

                SettingsRow(
                    title = stringResource(R.string.route_settings_database_export),
                    summary = when(state) {
                        is ExportDatabaseState.Writing -> "${state.fileName} ..."
                        else -> stringResource(R.string.route_settings_database_export_description)
                    },
                    icon = Icons.Rounded.Save.painter(),
                    index = 1,
                    count = 3,
                    onClick = { vm.exportAndShareDatabase(context, shareTitle) }
                )

                SettingsRow(
                    title = stringResource(R.string.route_settings_database_restore),
                    summary = stringResource(
                        R.string.route_settings_database_restore_description,
                        stringResource(R.string.app_name)
                    ),
                    icon = Icons.Rounded.Restore.painter(),
                    index = 2,
                    count = 3,
                    onClick = onRestore
                )
            }
        }

        item {
            val shareTitle = stringResource(R.string.route_settings_import_export_export_as_opml_share_title)

            SettingsGroup(title = stringResource(R.string.route_settings_import_export)) {
                SettingsRow(
                    title = stringResource(R.string.route_settings_import_export_export_as_opml),
                    summary = stringResource(R.string.route_settings_import_export_export_as_opml_description),
                    icon = Icons.Rounded.Publish.painter(),
                    index = 0,
                    count = 2,
                    onClick = { vm.exportAndShareOpml(context, shareTitle) }
                )

                SettingsRow(
                    title = stringResource(R.string.route_settings_import_export_import_from_opml),
                    summary = stringResource(R.string.route_settings_import_export_import_from_opml_description),
                    icon = Icons.Rounded.Download.painter(),
                    index = 1,
                    count = 2,
                    onClick = onOpmlImport
                )
            }
        }
    }
}
