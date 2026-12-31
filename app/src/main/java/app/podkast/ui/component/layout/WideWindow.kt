package app.podkast.ui.component.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

@Composable
fun isWideWindow() =
    with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } >= 600.dp
