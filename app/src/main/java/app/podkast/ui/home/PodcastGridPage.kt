package app.podkast.ui.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import app.podkast.ui.component.common.BackScaffold
import app.podkast.ui.component.layout.FloatingMediaPlayerSpacer

@Composable
fun <T : Any> PodcastGridPage(
    title: Int,
    pager: LazyPagingItems<T>,
    state: LazyGridState,
    onBack: () -> Unit,
    card: @Composable (item: T) -> Unit
) {
    BackScaffold(
        title = { Text(stringResource(title)) },
        onBack = onBack
    ) { inset ->
        LazyVerticalGrid(
            state = when(pager.itemCount) {
                0 -> LazyGridState()
                else -> state
            },
            columns = GridCells.Adaptive(100.dp),
            modifier = Modifier.padding(inset),
            contentPadding = PaddingValues(16.dp),
        ) {
            items(pager.itemCount) {
                card(pager[it] ?: return@items)
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                FloatingMediaPlayerSpacer()
            }
        }
    }
}
