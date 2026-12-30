package app.podkast.ui.settings

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.media3.common.util.UnstableApi
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import app.podkast.ui.DetailPaneKey
import app.podkast.ui.navigation.OpmlImporting
import app.podkast.ui.navigation.Restore
import app.podkast.ui.settings.pane.SettingsAppearanceKey
import app.podkast.ui.settings.pane.SettingsAppearancePane
import app.podkast.ui.settings.pane.SettingsBackgroundActivityKey
import app.podkast.ui.settings.pane.SettingsBackgroundActivityPane
import app.podkast.ui.settings.pane.SettingsDatabaseKey
import app.podkast.ui.settings.pane.SettingsDatabasePane
import app.podkast.ui.settings.pane.SettingsDebugKey
import app.podkast.ui.settings.pane.SettingsDebugPane
import app.podkast.ui.settings.pane.SettingsDownloadsAndStorageKey
import app.podkast.ui.settings.pane.SettingsDownloadsAndStoragePane
import app.podkast.ui.settings.pane.SettingsPlaybackKey
import app.podkast.ui.settings.pane.SettingsPlaybackPane
import app.podkast.ui.settings.pane.SettingsPrivacyKey
import app.podkast.ui.settings.pane.SettingsPrivacyPane
import app.podkast.ui.settings.pane.SettingsSynchronizationKey
import app.podkast.ui.settings.pane.SettingsSynchronizationPane
import kotlinx.serialization.Serializable

@SuppressLint("ParcelCreator")
@Serializable
open class SettingsPaneKey : DetailPaneKey()

@OptIn(UnstableApi::class)
@Composable
fun SettingsPane(
    contentKey: SettingsPaneKey,
    backStack: NavBackStack<NavKey>,

    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    when(contentKey) {
        is SettingsDatabaseKey -> SettingsDatabasePane(
            onBack = onClose,
            onRestore = {
                onClose()
                backStack.add(Restore)
            },
            onOpmlImport = {
                onClose()
                backStack.add(OpmlImporting)
            }
        )

        is SettingsAppearanceKey -> SettingsAppearancePane(onClose)
        is SettingsPlaybackKey -> SettingsPlaybackPane(onClose)
        is SettingsBackgroundActivityKey -> SettingsBackgroundActivityPane(onClose)
        is SettingsDownloadsAndStorageKey -> SettingsDownloadsAndStoragePane(onClose)
        is SettingsSynchronizationKey -> SettingsSynchronizationPane(onClose)
        is SettingsPrivacyKey -> SettingsPrivacyPane(onClose)
        is SettingsDebugKey -> SettingsDebugPane(onClose)

        else -> throw Exception("Unknown instance of SettingsPaneKey")
    }
}
