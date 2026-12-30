package app.podkast.ui.view.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kit.ui.NameDialog
import app.kit.ui.SettingsGroup
import app.kit.ui.SettingsRow
import app.podkast.R
import app.podkast.api.db.model.PodcastModel
import app.podkast.ui.component.SecondsField
import app.podkast.ui.component.layout.PodkastScreen
import app.podkast.ui.component.layout.painter
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.vm.PodcastSettingsViewModel

@Composable
fun PodcastSettingsView(
    podcast: PodcastModel,
    onBack: () -> Unit
) {
    val db = LocalDatabase.current
    val vm = viewModel<PodcastSettingsViewModel>()

    val savedSubscription by remember { db.podcastSubscriptions().get(podcast.origin) }
        .collectAsState(null)

    var showNameDialog by remember { mutableStateOf(false) }

    PodkastScreen(
        title = stringResource(R.string.route_podcast_settings),
        onBack = onBack
    ) {
        savedSubscription?.let { subscription ->
            item {
                SettingsGroup(title = stringResource(R.string.view_podcast_settings_details)) {
                    SettingsRow(
                        title = stringResource(R.string.view_podcast_settings_details_override_title),
                        summary = podcast.fetchTitle(),
                        icon = Icons.AutoMirrored.Rounded.Label.painter(),
                        trailing = if(podcast.overrideTitle.isBlank()) null else {
                            {
                                IconButton(onClick = { vm.setOverrideTitle(db, podcast, "") }) {
                                    Icon(
                                        Icons.Rounded.Restore,
                                        stringResource(R.string.view_podcast_settings_details_reset_title)
                                    )
                                }
                            }
                        },
                        onClick = { showNameDialog = true }
                    )
                }
            }

            item {
                SettingsGroup(title = stringResource(R.string.view_podcast_settings_subscription)) {
                    SettingsRow(
                        title = stringResource(R.string.view_podcast_settings_subscription_enable_automatic_downloads),
                        summary = stringResource(R.string.view_podcast_settings_subscription_enable_automatic_downloads_description),
                        icon = Icons.Rounded.FileDownload.painter(),
                        checked = subscription.enableAutoDownload,
                        onCheckedChange = { vm.toggleSubscriptionAutoDownload(db, subscription, it) },
                        index = 0,
                        count = 2
                    )

                    SettingsRow(
                        title = stringResource(R.string.view_podcast_settings_subscription_enable_notifications),
                        summary = stringResource(R.string.view_podcast_settings_subscription_enable_notifications_description),
                        icon = Icons.Rounded.Notifications.painter(),
                        checked = subscription.enableNotifications,
                        onCheckedChange = { vm.toggleSubscriptionNotifications(db, subscription, it) },
                        index = 1,
                        count = 2
                    )
                }
            }
        }

        item {
            SettingsGroup(title = stringResource(R.string.view_podcast_settings_playback)) {
                SecondsField(
                    label = stringResource(R.string.view_podcast_settings_playback_skip_begin_of_show),
                    value = podcast.skipBeginning,
                    onValueChange = { vm.setSkipBeginning(db, podcast, it) },
                    range = 0..180,
                    index = 0,
                    count = 2
                )

                SecondsField(
                    label = stringResource(R.string.view_podcast_settings_playback_skp_end_of_show),
                    value = podcast.skipEnding,
                    onValueChange = { vm.setSkipEnding(db, podcast, it) },
                    range = 0..180,
                    index = 1,
                    count = 2
                )
            }
        }
    }

    if(showNameDialog) NameDialog(
        title = stringResource(R.string.view_podcast_settings_details_override_title),
        label = stringResource(R.string.view_podcast_settings_details_override_title_description),
        confirmLabel = stringResource(R.string.common_action_save),
        cancelLabel = stringResource(R.string.common_action_abort),
        clearIcon = Icons.Rounded.Close.painter(),
        clearLabel = stringResource(R.string.common_action_clear),
        initial = podcast.fetchTitle(),
        onConfirm = {
            showNameDialog = false
            vm.setOverrideTitle(db, podcast, if(it == podcast.title) "" else it)
        },
        onDismiss = { showNameDialog = false }
    )
}
