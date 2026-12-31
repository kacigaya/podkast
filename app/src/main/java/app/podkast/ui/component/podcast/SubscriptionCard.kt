package app.podkast.ui.component.podcast

import androidx.compose.material3.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
        badge = {
            if(bundle.subscription.newEpisodes > 0) Badge(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Text(
                    text = bundle.subscription.newEpisodes.toString()
                )
            }
        },
        onClick = onClick
    )
}
