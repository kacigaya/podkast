package app.podkast.ui.route.restore

import android.net.Uri
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kit.ui.LoadingPane
import app.kit.ui.StatusMessage
import app.podkast.R
import app.podkast.ui.component.common.BackButton
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.layout.statusShape
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.vm.RestoreViewModel
import app.podkast.ui.vm.State
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RestoreRoute() {
    val activity = LocalActivity.current

    val context = LocalContext.current
    val db = LocalDatabase.current

    val vm = viewModel<RestoreViewModel>()

    val pickBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { vm.selectFile(context, uri) }
    }

    LaunchedEffect(Unit) { db.close() }

    fun pickFile() = pickBackupLauncher.launch(
        arrayOf("application/octet-stream", "application/zip", "*/*")
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    BackButton(
                        icon = Icons.Rounded.Close
                    ) {
                        vm.restartApp(activity)
                    }
                },
                title = {
                    Text(stringResource(R.string.route_restore))
                }
            )
        }
    ) { inset ->
        Box(
            Modifier
                .padding(inset)
                .fillMaxSize()
        ) {
            AnimatedContent(
                targetState = vm.state.value
            ) { state ->
                when(state) {
                    is State.SelectFile -> StatusMessage(
                        modifier = Modifier.fillMaxSize(),
                        title = stringResource(R.string.route_restore_select_backup_file),
                        body = stringResource(R.string.route_restore_select_backup_file_text, stringResource(R.string.app_name)),
                        icon = Icons.Rounded.UploadFile.painter(),
                        iconShape = statusShape,
                        animateIcon = true,
                        actionLabel = stringResource(R.string.route_restore_select_backup_file),
                        onAction = ::pickFile
                    )

                    is State.InvalidFile -> StatusMessage(
                        modifier = Modifier.fillMaxSize(),
                        title = stringResource(R.string.route_restore_invalid_backup_file),
                        body = stringResource(R.string.route_restore_invalid_backup_file_text, stringResource(R.string.app_name)),
                        icon = Icons.Rounded.NewReleases.painter(),
                        iconShape = statusShape,
                        actionLabel = stringResource(R.string.route_restore_select_backup_file),
                        onAction = ::pickFile
                    )

                    is State.OverwriteWarning -> StatusMessage(
                        modifier = Modifier.fillMaxSize(),
                        title = stringResource(R.string.common_are_you_sure),
                        body = stringResource(R.string.route_restore_confirmation),
                        icon = Icons.Rounded.Warning.painter(),
                        iconShape = statusShape,
                        actionLabel = stringResource(R.string.common_action_continue),
                        onAction = { vm.restore(context, state.uri) },
                        secondaryLabel = stringResource(R.string.common_action_abort),
                        onSecondary = { vm.restartApp(activity) }
                    )

                    is State.Unpacking -> LoadingPane(
                        label = stringResource(R.string.route_restore_unpacking),
                        modifier = Modifier.fillMaxSize()
                    )

                    is State.Restart -> StatusMessage(
                        modifier = Modifier.fillMaxSize(),
                        title = stringResource(R.string.route_restore_restart_needed),
                        body = stringResource(R.string.route_restore_restart_needed_text),
                        icon = Icons.Rounded.RestartAlt.painter(),
                        iconShape = statusShape,
                        animateIcon = true,
                        actionLabel = stringResource(R.string.route_restore_action_restart_app),
                        onAction = { vm.restartApp(activity) }
                    )
                }
            }
        }
    }
}
