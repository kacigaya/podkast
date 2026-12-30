package app.podkast.ui.component.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.kit.ui.NumberField
import app.podkast.R
import app.podkast.ui.component.layout.painter

@Composable
fun SecondsField(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange,
    index: Int,
    count: Int
) {
    NumberField(
        label = stringResource(R.string.template_label_in_seconds, label),
        value = value,
        onValueChange = onValueChange,
        range = range,
        typeIcon = Icons.Rounded.Keyboard.painter(),
        typeLabel = stringResource(R.string.common_action_type_number),
        errorText = stringResource(R.string.common_number_out_of_range, range.first, range.last),
        index = index,
        count = count
    )
}
