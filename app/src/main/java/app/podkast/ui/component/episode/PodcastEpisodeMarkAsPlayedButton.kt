package app.podkast.ui.component.episode

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.manager.setPlayed
import app.podkast.ui.helper.LocalDatabase
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PodcastEpisodeMarkAsPlayedButton(
    bundle: PodcastEpisodeBundle,
    colors: IconToggleButtonColors = IconButtonDefaults.filledIconToggleButtonColors()
) {
    val scope = rememberCoroutineScope()
    val db = LocalDatabase.current

    val playState = bundle.playState

    FilledIconToggleButton(
        checked = playState?.played == true,
        onCheckedChange = {
            if(playState != null) scope.launch { db.setPlayed(bundle, !playState.played) }
        },

        colors = colors
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = stringResource(R.string.common_action_mark_as_played)
        )
    }
}
