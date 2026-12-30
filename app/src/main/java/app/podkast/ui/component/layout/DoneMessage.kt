package app.podkast.ui.component.layout

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.kit.ui.StatusMessage
import app.podkast.R
import kotlinx.coroutines.delay

@Composable
fun DoneMessage(
    onTimeout: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(500)
        onTimeout()
    }

    StatusMessage(
        modifier = Modifier.fillMaxSize(),
        title = stringResource(R.string.common_done),
        icon = Icons.Rounded.Check.painter(),
        iconShape = statusShape,
        animateIcon = true
    )
}
