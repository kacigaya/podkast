package app.podkast.ui.list

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kit.ui.StatusMessage
import app.podkast.R
import app.podkast.ui.component.layout.OverPage
import app.podkast.ui.component.layout.painter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ListFormBottomSheet(
    form: ListFormViewModel,
    title: Int,
    confirmLabel: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    LaunchedEffect(form.done.value) {
        if(!form.done.value) return@LaunchedEffect
        sheetState.hide()
        onDismiss()
    }

    OverPage {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState
        ) {
            Box(
                Modifier.padding(24.dp)
            ) {
                AnimatedContent(
                    targetState = form.error.value
                ) { error ->
                    if(error == null) Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(title),
                            style = MaterialTheme.typography.headlineMediumEmphasized,
                            textAlign = TextAlign.Center
                        )

                        FormField(
                            value = form.name,
                            label = R.string.form_name,
                            icon = Icons.AutoMirrored.Rounded.Label,
                            singleLine = true
                        )

                        FormField(
                            value = form.description,
                            label = R.string.form_description,
                            icon = Icons.Rounded.Description
                        )

                        Button(
                            modifier = Modifier.align(Alignment.End),
                            onClick = onConfirm
                        ) {
                            Text(stringResource(confirmLabel))
                        }
                    } else StatusMessage(
                        title = stringResource(R.string.layout_error_title),
                        body = error,
                        icon = Icons.Rounded.NewReleases.painter()
                    )
                }
            }
        }
    }
}

@Composable
private fun FormField(
    value: MutableState<String>,
    label: Int,
    icon: ImageVector,
    singleLine: Boolean = false
) {
    TextField(
        modifier = Modifier.fillMaxWidth(),

        value = value.value,
        onValueChange = {
            value.value = it
        },

        leadingIcon = {
            Icon(
                icon,
                contentDescription = stringResource(label)
            )
        },

        label = {
            Text(stringResource(label))
        },

        singleLine = singleLine
    )
}
