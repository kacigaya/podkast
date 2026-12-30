package app.podkast.ui.component.content

import androidx.compose.animation.AnimatedContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import app.podkast.R
import app.podkast.manager.setFavorite
import app.podkast.ui.helper.LocalDatabase
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ContentFavoriteButton(
    contentId: String,
    isPodcast: Boolean,
    colors: IconToggleButtonColors = IconButtonDefaults.filledTonalIconToggleButtonColors()
) {
    val scope = rememberCoroutineScope()
    val db = LocalDatabase.current

    val isFavorite = db.listItems().isFavorite(contentId).collectAsState(false)

    FilledIconToggleButton(
        checked = isFavorite.value,
        onCheckedChange = {
            scope.launch { db.setFavorite(contentId, isPodcast, !isFavorite.value) }
        },

        colors = colors
    ) {
        AnimatedContent(
            targetState = isFavorite.value
        ) { isFavorite ->
            when(isFavorite) {
                true -> {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = stringResource(R.string.common_action_remove_from_favorites)
                    )
                }

                false -> {
                    Icon(
                        imageVector = Icons.Rounded.StarBorder,
                        contentDescription = stringResource(R.string.common_action_add_to_favorites)
                    )
                }
            }
        }
    }
}
