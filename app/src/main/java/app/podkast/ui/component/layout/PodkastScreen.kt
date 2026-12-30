package app.podkast.ui.component.layout

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import app.kit.theme.Space
import app.kit.ui.KitScreen
import app.podkast.R
import app.podkast.ui.component.media.LocalFloatingMediaPlayerHeight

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
    val margin = Space.ScreenMargin
    return PaddingValues(
        start = margin,
        end = margin,
        top = Space.S8,
        bottom = Space.S8 + LocalFloatingMediaPlayerHeight.current
    )
}

@Composable
fun ImageVector.painter(): Painter = rememberVectorPainter(this)

val statusShape: Shape
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable get() = MaterialShapes.Cookie9Sided.toShape()
