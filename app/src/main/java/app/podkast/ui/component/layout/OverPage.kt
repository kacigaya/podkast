package app.podkast.ui.component.layout

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import app.podkast.ui.theme.FlatTheme

/** The number of open sheets, one count for the whole app. The page steps back while it is not 0. */
val LocalOpenSheets = staticCompositionLocalOf { mutableIntStateOf(0) }

/** Put each sheet in this, so the page behind it steps back and the rows of the sheet have no cards. */
@Composable
fun OverPage(content: @Composable () -> Unit) {
    val open = LocalOpenSheets.current

    DisposableEffect(open) {
        open.intValue++
        onDispose { open.intValue-- }
    }

    FlatTheme(MaterialTheme.colorScheme.surfaceContainerLow, content)
}
