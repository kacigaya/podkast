package app.podkast.ui.component.layout

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import app.podkast.ui.theme.FlatTheme

val LocalOpenSheets = staticCompositionLocalOf { mutableIntStateOf(0) }

@Composable
fun OverPage(content: @Composable () -> Unit) {
    val open = LocalOpenSheets.current

    DisposableEffect(open) {
        open.intValue++
        onDispose { open.intValue-- }
    }

    FlatTheme(MaterialTheme.colorScheme.surfaceContainerLow, content)
}
