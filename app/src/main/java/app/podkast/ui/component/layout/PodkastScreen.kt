package app.podkast.ui.component.layout

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import app.kit.theme.Space
import app.kit.ui.KitScreen
import app.podkast.R

@Composable
fun PodkastScreen(
    title: String,
    onBack: () -> Unit,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = { },
    content: LazyListScope.() -> Unit
) {
    KitScreen(
        title = title,
        backIcon = Icons.AutoMirrored.Rounded.ArrowBack.painter(),
        backLabel = stringResource(R.string.common_action_back),
        onBack = onBack,
        subtitle = subtitle,
        contentPadding = screenPadding(),
        actions = actions,
        content = content
    )
}

@Composable
fun screenPadding(): PaddingValues {
    return PaddingValues(
        start = Space.S8,
        end = Space.S8,
        top = Space.S8,
        bottom = Space.S8 + LocalFloatingMediaPlayerHeight.current
    )
}

@Composable
fun ImageVector.painter(): Painter = rememberVectorPainter(this)
