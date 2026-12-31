package app.podkast.ui.component.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AppBarWithSearchColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import app.podkast.R
import kotlinx.coroutines.launch

/** A search bar with the color of the page. [CommonSearchInputField] draws a line below its text. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun plainSearchColors(): AppBarWithSearchColors {
    val page = MaterialTheme.colorScheme.surface

    return SearchBarDefaults.appBarWithSearchColors(
        searchBarColors = SearchBarDefaults.colors(containerColor = page),
        scrolledSearchBarContainerColor = page,
        appBarContainerColor = page,
        scrolledAppBarContainerColor = page
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommonSearchInputField(
    enabled: Boolean,
    textFieldState: TextFieldState,
    searchBarState: SearchBarState,
    onSearch: (text: String) -> Unit
) {
    val scope = rememberCoroutineScope()

    val line = MaterialTheme.colorScheme.outline

    SearchBarDefaults.InputField(
        enabled = enabled,
        textFieldState = textFieldState,
        searchBarState = searchBarState,
        modifier = Modifier.drawBehind {
            drawLine(line, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
        },
        shape = RectangleShape,
        colors = SearchBarDefaults.inputFieldColors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        ),
        onSearch = { onSearch(it) },
        placeholder = {
            Text(
                modifier = Modifier.clearAndSetSemantics {},
                text = stringResource(R.string.common_search)
            )
        },
        leadingIcon = {
            AnimatedContent(
                targetState = searchBarState.currentValue
            ) {
                when(it) {
                    SearchBarValue.Expanded -> {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    searchBarState.animateToCollapsed()
                                }
                            }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                stringResource(R.string.common_action_back)
                            )
                        }
                    }

                    else -> {
                        Icon(Icons.Rounded.Search, stringResource(R.string.common_search))
                    }
                }
            }
        }
    )
}
