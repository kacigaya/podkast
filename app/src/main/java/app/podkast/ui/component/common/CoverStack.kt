package app.podkast.ui.component.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Up to three covers of [side] behind each other, or [icon] if there is none. */
@Composable
fun CoverStack(
    urls: List<String?>,
    icon: ImageVector,
    side: Dp,
    shape: Shape = MaterialTheme.shapes.medium
) {
    val covers = urls.filterNot { it.isNullOrBlank() }.distinct().take(3)

    Box(Modifier.size(side * 1.6f, side)) {
        if(covers.isEmpty()) Box(Modifier.size(side), contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(28.dp))
        }

        for(index in covers.indices.reversed()) Cover(
            covers[index],
            Modifier.size(side).graphicsLayer {
                scaleX = 1f - 0.15f * index
                scaleY = scaleX
                transformOrigin = TransformOrigin(0f, 1f)
                translationX = size.width * 0.45f * index
            },
            shape,
            elevation = 6.dp
        )
    }
}
