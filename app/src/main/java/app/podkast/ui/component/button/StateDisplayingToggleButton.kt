package app.podkast.ui.component.button

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.podkast.ui.component.common.StateDisplayingComponent

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StateDisplayingToggleButton(
    state: Float,
    minimumState: Float = 0f,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ToggleButtonColors = ToggleButtonDefaults.colors(),
    content: @Composable RowScope.() -> Unit
) {
    val leftColor = ToggleButtonDefaults.colors(
        containerColor = colors.checkedContainerColor,
        contentColor = colors.checkedContentColor,
        checkedContainerColor = colors.checkedContainerColor,
        checkedContentColor = colors.checkedContentColor
    )

    val rightColor = ToggleButtonDefaults.colors(
        containerColor = colors.containerColor,
        contentColor = colors.contentColor,
        checkedContainerColor = colors.containerColor,
        checkedContentColor = colors.contentColor
    )

    StateDisplayingComponent(
        state = state,
        minimumState = minimumState
    ) { left ->
        ToggleButton(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
            colors = if(left) leftColor else rightColor,
            content = content
        )
    }
}
