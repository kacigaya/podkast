package app.podkast.ui.component.podcast

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import app.podkast.R
import app.podkast.api.db.model.podcast.PodcastSubscriptionBundle

@Composable
fun SubscriptionCard(
    modifier: Modifier = Modifier,
    bundle: PodcastSubscriptionBundle,
    onClick: () -> Unit
) {
    PodcastCard(
        modifier = modifier,
        podcast = bundle.podcast,
        supporting = bundle.subscription.newEpisodes.takeIf { it > 0 }
            ?.let { pluralStringResource(R.plurals.new_episode_count, it, it) },
        onClick = onClick
    )
}
