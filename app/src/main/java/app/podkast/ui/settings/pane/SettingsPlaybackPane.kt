package app.podkast.ui.settings.pane

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kit.ui.SettingsGroup
import app.podkast.R
import app.podkast.ui.component.common.SecondsField
import app.podkast.ui.component.layout.PodkastScreen
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.settings.SettingsPaneKey
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@SuppressLint("ParcelCreator")
@Serializable
class SettingsPlaybackKey : SettingsPaneKey()

@Composable
fun SettingsPlaybackPane(
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val behavior = LocalSettingsRepository.current.behavior
    val mediaPlayerViewModel = viewModel<MediaPlayerViewModel>()

    val seekBack by behavior.playerSeekBackIncrement.collectAsState(null)
    val seekForward by behavior.playerSeekForwardIncrement.collectAsState(null)

    PodkastScreen(
        title = stringResource(R.string.route_settings_playback),
        onBack = onBack
    ) {
        item {
            SettingsGroup {
                seekBack?.let { increment ->
                    SecondsField(
                        label = stringResource(R.string.route_settings_player_seek_back_increment),
                        value = (increment / 1000).toInt(),
                        onValueChange = {
                            scope.launch {
                                behavior.setPlayerSeekBackIncrement(it * 1000L)
                                mediaPlayerViewModel.updateSeekBackIncrement(it * 1000L)
                            }
                        },
                        range = 1..120,
                        index = 0,
                        count = 2
                    )
                }

                seekForward?.let { increment ->
                    SecondsField(
                        label = stringResource(R.string.route_settings_player_seek_forward_increment),
                        value = (increment / 1000).toInt(),
                        onValueChange = {
                            scope.launch {
                                behavior.setPlayerSeekForwardIncrement(it * 1000L)
                                mediaPlayerViewModel.updateSeekForwardIncrement(it * 1000L)
                            }
                        },
                        range = 1..120,
                        index = 1,
                        count = 2
                    )
                }
            }
        }
    }
}
