package app.podkast.ui.component.episode

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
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
    bundle: PodcastEpisodeBundle
) {
    val scope = rememberCoroutineScope()
    val db = LocalDatabase.current

    val playState = bundle.playState

    IconToggleButton(
        checked = playState?.played == true,
        onCheckedChange = {
            if(playState != null) scope.launch { db.setPlayed(bundle, !playState.played) }
        }
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = stringResource(
                if(playState?.played == true) R.string.common_action_mark_as_unplayed
                else R.string.common_action_mark_as_played
            )
        )
    }
}
