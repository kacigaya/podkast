package app.podkast.ui.home

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import app.podkast.R
import app.podkast.ui.component.podcast.SubscriptionCard
import app.podkast.ui.helper.LocalDatabase

@Composable
fun SubscriptionsRoute(
    onClickPodcast: (origin: String) -> Unit,
    onBack: () -> Unit
) {
    val db = LocalDatabase.current
    val vm = viewModel { SubscriptionsViewModel(db) }

    PodcastGridPage(
        title = R.string.route_subscriptions,
        pager = vm.subscriptions.collectAsLazyPagingItems(),
        state = vm.lazyGridState,
        onBack = onBack
    ) {
        SubscriptionCard(
            bundle = it,
            onClick = { onClickPodcast(it.podcast.origin) }
        )
    }
}
