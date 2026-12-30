package app.podkast.ui.route.about

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Update
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleStartEffect
import app.kit.ui.SettingsGroup
import app.kit.ui.formatListDate
import app.kit.ui.rememberTimeFormatter
import app.kit.update.LastCheck
import app.kit.update.UpdateCheckRow
import app.kit.update.UpdateController
import app.kit.update.UpdateSheet
import app.kit.update.UpdateState
import app.kit.update.UpdateStrings
import app.podkast.App
import app.podkast.BuildConfig
import app.podkast.R
import app.podkast.ui.component.layout.painter
import java.time.Instant

@Composable
private fun updateController(): UpdateController =
    (LocalContext.current.applicationContext as App).updates

@Composable
private fun updateStrings(): UpdateStrings {
    val resources = LocalResources.current

    return UpdateStrings(
        title = { resources.getString(R.string.update_title, it) },
        message = stringResource(R.string.update_message, BuildConfig.VERSION_NAME),
        update = stringResource(R.string.update),
        install = stringResource(R.string.update_install),
        tryAgain = stringResource(R.string.common_action_try_again),
        later = stringResource(R.string.update_later),
        cancel = stringResource(R.string.update_cancel),
        downloading = { resources.getString(R.string.update_downloading, it) },
        failed = stringResource(R.string.update_failed),
        downloadingUnknown = stringResource(R.string.common_downloading),
        verifying = stringResource(R.string.update_verifying),
        hide = stringResource(R.string.update_hide)
    )
}

@Composable
private fun updateStatus(state: UpdateState, lastCheck: LastCheck): String = when(state) {
    is UpdateState.Available -> stringResource(R.string.update_available, state.update.version)

    is UpdateState.Downloading -> {
        val progress = state.progress

        when {
            state.verifying -> stringResource(R.string.update_verifying)
            progress == null -> stringResource(R.string.common_downloading)
            else -> stringResource(R.string.update_downloading, (progress * 100).toInt())
        }
    }

    is UpdateState.Ready -> stringResource(R.string.update_ready, state.update.version)
    is UpdateState.Failed -> stringResource(R.string.update_failed)

    UpdateState.None -> when(lastCheck) {
        LastCheck.Never -> stringResource(R.string.update_never)
        LastCheck.Checking -> stringResource(R.string.update_checking)
        LastCheck.Failed -> stringResource(R.string.update_check_failed)
        is LastCheck.Done -> stringResource(
            R.string.update_checked,
            formatListDate(Instant.ofEpochMilli(lastCheck.time), rememberTimeFormatter())
        )
    }
}

@Composable
fun UpdateOffer() {
    val updates = updateController()
    val state by updates.state.collectAsState()
    val visible by updates.visible.collectAsState()

    LifecycleStartEffect(updates) {
        updates.check()
        onStopOrDispose { }
    }

    UpdateSheet(
        state = state,
        visible = visible,
        strings = updateStrings(),
        icon = Icons.Rounded.Download.painter(),
        onUpdate = updates::install,
        onCancel = updates::cancel,
        onHide = updates::hide
    )
}

@Composable
fun UpdateSettings() {
    val updates = updateController()
    val state by updates.state.collectAsState()
    val lastCheck by updates.lastCheck.collectAsState()

    SettingsGroup(title = stringResource(R.string.updates)) {
        UpdateCheckRow(
            title = "${stringResource(R.string.app_name)} ${BuildConfig.VERSION_NAME}",
            status = updateStatus(state, lastCheck),
            checking = lastCheck == LastCheck.Checking,
            checkLabel = stringResource(R.string.update_check),
            checkDescription = stringResource(R.string.update_check_description),
            checkIcon = Icons.Rounded.Refresh.painter(),
            onCheck = { updates.check(force = true) },
            state = state,
            strings = updateStrings(),
            onShow = updates::show,
            icon = Icons.Rounded.Update.painter()
        )
    }
}
