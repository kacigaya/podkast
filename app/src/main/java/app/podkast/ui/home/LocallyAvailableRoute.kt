package app.podkast.ui.home

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import app.podkast.R
import app.podkast.ui.component.podcast.PodcastCard
import app.podkast.ui.helper.LocalDatabase

@Composable
fun LocallyAvailableRoute(
    onClickPodcast: (origin: String) -> Unit,
    onBack: () -> Unit
) {
    val db = LocalDatabase.current
    val vm = viewModel { LocallyAvailableViewModel(db) }

    PodcastGridPage(
        title = R.string.route_locally_available,
        pager = vm.locallyAvailable.collectAsLazyPagingItems(),
        state = vm.lazyGridState,
        onBack = onBack
    ) {
        PodcastCard(
            podcast = it,
            onClick = { onClickPodcast(it.origin) }
        )
    }
}
