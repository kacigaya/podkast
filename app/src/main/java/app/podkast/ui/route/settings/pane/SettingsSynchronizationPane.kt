package app.podkast.ui.route.settings.pane

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.util.UnstableApi
import app.kit.theme.Space
import app.kit.ui.AboutMenu
import app.kit.ui.AboutMenuItem
import app.kit.ui.Banner
import app.kit.ui.Choice
import app.kit.ui.ChoiceButtons
import app.kit.ui.SettingsGroup
import app.kit.ui.SettingsRow
import app.kit.ui.SplitButton
import app.podkast.R
import app.podkast.background.worker.sync.FullSynchronizationWorker
import app.podkast.background.worker.sync.PartialSynchronizationWorker
import app.podkast.manager.SyncManager
import app.podkast.ui.component.common.ButtonLabelWithIconInset
import app.podkast.ui.component.common.ExperimentalBadge
import app.podkast.ui.component.layout.PodkastScreen
import app.podkast.ui.component.layout.painter
import app.podkast.ui.formatPubDate
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.route.settings.SettingsPaneKey
import app.podkast.ui.vm.LoginState
import app.podkast.ui.vm.SettingsSynchronizationViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@SuppressLint("ParcelCreator")
@Serializable
class SettingsSynchronizationKey : SettingsPaneKey()

private val syncTypes = listOf("gpodder", "nextcloud")

@UnstableApi
@Composable
fun SettingsSynchronizationPane(
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val db = LocalDatabase.current
    val settingsRepository = LocalSettingsRepository.current
    val sync = settingsRepository.sync

    val syncVm = viewModel { SettingsSynchronizationViewModel(db, settingsRepository) }

    val lastSynced by sync.timestampSubscriptions.collectAsState(0L)
    val enabled by sync.enable.collectAsState(false)
    val deviceId by sync.deviceId.collectAsState("-")
    val auth by sync.auth.collectAsState("")

    val savedType by sync.type.collectAsState("gpodder")
    var type by remember(savedType) { mutableStateOf(savedType) }

    val savedBaseUrl by sync.baseUrl.collectAsState("https://gpodder.net")
    var baseUrl by remember(savedBaseUrl) { mutableStateOf(savedBaseUrl) }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    PodkastScreen(
        title = stringResource(R.string.route_settings_synchronization),
        onBack = onBack,
        subtitle = if(lastSynced == 0L) null else stringResource(
            R.string.route_settings_synchronization_last_synced,
            formatPubDate(context, lastSynced)
        ),
        actions = { ExperimentalBadge(Modifier.padding(end = Space.S16)) }
    ) {
        item(key = "enable") {
            SettingsGroup {
                SettingsRow(
                    title = stringResource(R.string.route_settings_synchronization_enable),
                    icon = Icons.Rounded.Sync.painter(),
                    checked = enabled,
                    onCheckedChange = { enable ->
                        scope.launch {
                            sync.setEnable(enable)

                            if(deviceId.isEmpty()) {
                                val caption = SyncManager.generateDeviceCaption(context)
                                sync.setDeviceCaption(caption)
                                sync.setDeviceId(SyncManager.generateDeviceId(caption))
                            }
                        }
                    }
                )
            }
        }

        if(!enabled) return@PodkastScreen

        item(key = "synchronize") {
            SplitButton(
                modifier = Modifier.animateItem(),
                label = stringResource(R.string.route_settings_synchronization_synchronize_now),
                onClick = { PartialSynchronizationWorker.enqueue(context) },
                menu = AboutMenu(
                    label = stringResource(R.string.common_more_options),
                    icon = Icons.Rounded.KeyboardArrowDown.painter(),
                    items = listOf(
                        AboutMenuItem(
                            label = stringResource(R.string.route_settings_synchronization_full_synchronize),
                            icon = Icons.Rounded.CloudSync.painter(),
                            onClick = { FullSynchronizationWorker.enqueue(context) }
                        )
                    )
                ),
                icon = Icons.Rounded.Sync.painter()
            )
        }

        item(key = "type") {
            ChoiceButtons(
                modifier = Modifier.animateItem(),
                choices = listOf(Choice("gpodder.net"), Choice("Nextcloud")),
                selected = syncTypes.indexOf(type).coerceAtLeast(0),
                onSelect = { type = syncTypes[it] }
            )
        }

        if(auth.isNotEmpty()) {
            item(key = "logout") {
                SettingsRow(
                    modifier = Modifier.animateItem(),
                    title = stringResource(R.string.common_action_logout),
                    icon = Icons.AutoMirrored.Rounded.Logout.painter(),
                    onClick = { scope.launch { syncVm.resetAuth() } }
                )
            }

            return@PodkastScreen
        }

        item(key = "login") {
            Column(
                modifier = Modifier.animateItem(),
                verticalArrangement = Arrangement.spacedBy(Space.S16)
            ) {
                (syncVm.loginState.value as? LoginState.Failure)?.let { failure ->
                    Banner(
                        text = failure.message ?: stringResource(R.string.common_invalid_credentials),
                        icon = Icons.Rounded.Warning.painter(),
                        error = true
                    )
                }

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Rounded.Language, null) },
                    label = { Text(stringResource(R.string.route_settings_synchronization_base_url)) },
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done,
                        keyboardType = KeyboardType.Uri
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            scope.launch {
                                sync.setBaseUrl(baseUrl)
                                syncVm.resetAuth()
                            }
                        }
                    )
                )

                if(type == "gpodder") {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Rounded.AccountCircle, null) },
                        label = { Text(stringResource(R.string.common_username)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        value = username,
                        onValueChange = { username = it }
                    )

                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Rounded.Password, null) },
                        label = { Text(stringResource(R.string.common_password)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        value = password,
                        onValueChange = { password = it }
                    )
                }

                LoginButton(syncVm.loginState.value is LoginState.Loading) {
                    when(type) {
                        "nextcloud" -> syncVm.nextcloudLogin(context)
                        else -> syncVm.gpodderLogin(context, username, password)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LoginButton(loading: Boolean, onClick: () -> Unit) {
    Button(
        modifier = Modifier.fillMaxWidth(),
        shapes = ButtonDefaults.shapes(),
        enabled = !loading,
        onClick = onClick
    ) {
        if(loading) {
            LoadingIndicator(Modifier.size(24.dp))
        } else {
            ButtonLabelWithIconInset(
                icon = Icons.AutoMirrored.Rounded.Login,
                label = stringResource(R.string.common_action_login)
            )
        }
    }
}
