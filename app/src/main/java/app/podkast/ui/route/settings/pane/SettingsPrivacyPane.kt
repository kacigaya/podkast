package app.podkast.ui.route.settings.pane

import android.annotation.SuppressLint
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExploreOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import app.kit.ui.SettingsGroup
import app.kit.ui.SettingsRow
import app.podkast.R
import app.podkast.ui.component.layout.PodkastScreen
import app.podkast.ui.component.layout.painter
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.route.settings.SettingsPaneKey
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@SuppressLint("ParcelCreator")
@Serializable
class SettingsPrivacyKey : SettingsPaneKey()

@Composable
fun SettingsPrivacyPane(
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val privacy = LocalSettingsRepository.current.privacy
    val disableApplePodcastsApi by privacy.disableApplePodcastsApi.collectAsState(false)

    PodkastScreen(
        title = stringResource(R.string.route_settings_privacy),
        onBack = onBack
    ) {
        item {
            SettingsGroup {
                SettingsRow(
                    title = stringResource(R.string.route_settings_privacy_disable_apple_podcasts_api),
                    summary = stringResource(R.string.route_settings_privacy_disable_apple_podcasts_api_description),
                    icon = Icons.Rounded.ExploreOff.painter(),
                    checked = disableApplePodcastsApi,
                    onCheckedChange = { scope.launch { privacy.setDisableApplePodcastsApi(it) } }
                )
            }
        }
    }
}
