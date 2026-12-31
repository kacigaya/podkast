package app.podkast.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.materialkolor.DynamicMaterialExpressiveTheme

@Composable
fun SwitchableDynamicMaterialExpressiveTheme(
    enable: Boolean,
    seedColor: Color,
    content: @Composable () -> Unit
) {
    when(enable) {
        true -> ArtworkTheme(seedColor, content = content)
        false -> content()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ArtworkTheme(
    seedColor: Color,
    animate: Boolean = false,
    content: @Composable () -> Unit
) = DynamicMaterialExpressiveTheme(seedColor = seedColor, animate = animate) { FlatTheme(content = content) }
