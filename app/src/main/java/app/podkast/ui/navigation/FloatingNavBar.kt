package app.podkast.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import app.podkast.R
import app.podkast.ui.player.DockedMiniWidth
import app.podkast.ui.player.barElevation
import app.podkast.ui.theme.isDark

private const val DOCK_SLOP_PX = 6f

internal val DockGap = 8.dp

/** Where the pair of the compact navigation bar and the docked mini player starts, so the pair is centered. */
internal fun Density.dockedEdge(width: Int, navWidth: Int): Float =
    ((width - navWidth - (DockGap + DockedMiniWidth).toPx()) / 2f).coerceAtLeast(8.dp.toPx())

internal fun dockAfterScroll(docked: Boolean, consumed: Float, available: Float): Boolean = when {
    consumed < -DOCK_SLOP_PX -> true
    consumed > DOCK_SLOP_PX || available > DOCK_SLOP_PX -> false
    else -> docked
}

@Composable
internal fun BarFade(height: () -> Dp, docked: () -> Float, modifier: Modifier) {
    val surface = MaterialTheme.colorScheme.surface

    Box(
        modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val side = height().roundToPx().coerceAtLeast(0)
                val placeable = measurable.measure(constraints.copy(minHeight = side, maxHeight = side))
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            }
            .drawBehind {
                val amount = docked()
                drawRect(
                    Brush.verticalGradient(
                        0f to surface.copy(alpha = 0f),
                        lerp(0.6f, 0.45f, amount) to surface.copy(alpha = lerp(0.45f, 0.8f, amount)),
                        lerp(1f, 0.8f, amount) to surface.copy(alpha = lerp(0.75f, 1f, amount))
                    )
                )
            }
    )
}

/** [compact] keeps only the selected tab, to make space for the docked mini player. */
@Composable
internal fun FloatingNavBar(
    items: kotlin.collections.List<NavBarItems>,
    selected: NavBarItems,
    compact: Boolean,
    dock: State<Float>,
    onSelect: (NavBarItems) -> Unit,
    modifier: Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.isDark()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val colorSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()

    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier
            .graphicsLayer {
                shape = CircleShape
                shadowElevation = barElevation(dock.value).toPx()
            }
            .then(if(dark) Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape) else Modifier)
            .selectableGroup(),
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
            toolbarContainerColor = if(dark) scheme.surfaceContainerHighest else scheme.surfaceContainerLowest
        ),
        expandedShadowElevation = 0.dp,
        collapsedShadowElevation = 0.dp
    ) {
        items.forEach { item ->
            val on = item == selected
            val label = stringResource(item.label)
            val description = if(on && compact) stringResource(R.string.navigation_show_all_tabs, label) else label

            AnimatedVisibility(
                on || !compact,
                enter = fadeIn(effects) + expandHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()),
                exit = fadeOut(effects) + shrinkHorizontally(MaterialTheme.motionScheme.fastSpatialSpec())
            ) {
                val padding by animateDpAsState(if(on && !compact) 20.dp else 12.dp, spatial, label = "tab padding")
                val container by animateColorAsState(
                    if(on) scheme.primaryContainer else Color.Transparent, colorSpec, label = "tab container"
                )
                val content by animateColorAsState(
                    if(on) scheme.onPrimaryContainer else scheme.onSurfaceVariant, colorSpec, label = "tab content"
                )

                Row(
                    Modifier
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(container)
                        .selectable(on, role = Role.Tab) { onSelect(item) }
                        .semantics { contentDescription = description }
                        .padding(horizontal = padding)
                        .animateContentSize(MaterialTheme.motionScheme.fastSpatialSpec()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(item.icon, null, tint = content)

                    AnimatedVisibility(
                        on && !compact,
                        enter = fadeIn(effects) + expandHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()),
                        exit = fadeOut(effects) + shrinkHorizontally(MaterialTheme.motionScheme.fastSpatialSpec())
                    ) {
                        Text(
                            label,
                            Modifier.padding(start = 8.dp).clearAndSetSemantics { },
                            color = content,
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
