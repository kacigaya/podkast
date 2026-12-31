package app.podkast.ui.component.common

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.podkast.R
import app.podkast.ui.theme.artworkSeed
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter

private val rim = Brush.verticalGradient(0f to Color.White.copy(alpha = 0.35f), 0.12f to Color.Transparent)

/** The app logo stands in for a cover that is not there. [seedColor] tints the shadow of a cover with [elevation]. */
@Composable
fun Cover(
    model: Any?,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    elevation: Dp = 0.dp,
    seedColor: Int? = null,
    onState: ((AsyncImagePainter.State) -> Unit)? = null
) {
    var loaded by remember(model) { mutableStateOf(false) }
    val raised = loaded && elevation > 0.dp
    val shadow = artworkSeed(seedColor)?.let { lerp(it, Color.Black, 0.6f) } ?: Color.Black

    Box(
        modifier
            .then(if(raised) Modifier.shadow(elevation, shape, ambientColor = shadow, spotColor = shadow) else Modifier)
            .clip(shape)
            .then(if(raised) Modifier.border(1.dp, rim, shape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if(!loaded) Icon(
            painterResource(R.drawable.ic_notification_icon),
            null,
            Modifier.fillMaxSize(0.62f),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        AsyncImage(
            model = model,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            onState = {
                loaded = it is AsyncImagePainter.State.Success
                onState?.invoke(it)
            },
            contentScale = ContentScale.Crop
        )
    }
}
