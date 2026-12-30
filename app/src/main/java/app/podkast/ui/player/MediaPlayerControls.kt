package app.podkast.ui.player

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
internal fun SourceLabel(
    icon: ImageVector,
    iconLabel: Int,
    label: Int
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Row(
            Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.size(12.dp),
                imageVector = icon,
                contentDescription = stringResource(iconLabel)
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = stringResource(label),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SeekButton(
    icon: ImageVector,
    label: Int,
    onClick: () -> Unit
) {
    FilledTonalIconButton(
        modifier = Modifier
            .size(IconButtonDefaults.largeContainerSize()),
        shapes = IconButtonDefaults.shapes(
            shape = IconButtonDefaults.largeSquareShape,
            pressedShape = IconButtonDefaults.largePressedShape
        ),
        onClick = onClick
    ) {
        Icon(
            imageVector = icon,
            contentDescription = stringResource(label),
            modifier = Modifier.size(IconButtonDefaults.largeIconSize),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PlayerOption(
    icon: ImageVector,
    label: Int,
    value: String? = null,
    onClick: () -> Unit
) {
    val size = ButtonDefaults.ExtraSmallContainerHeight

    Button(
        modifier = Modifier
            .heightIn(size)
            .padding(4.dp),
        contentPadding = ButtonDefaults.contentPaddingFor(size),
        shapes = ButtonDefaults.shapesFor(size),
        colors = when(value) {
            null -> ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceDim,
                contentColor = MaterialTheme.colorScheme.onSurface
            )

            else -> ButtonDefaults.buttonColors()
        },
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = stringResource(label),
                modifier = Modifier.size(ButtonDefaults.iconSizeFor(size)),
            )

            Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(size)))

            Text(
                text = value ?: stringResource(label),
                style = ButtonDefaults.textStyleFor(size)
            )
        }
    }
}
