package app.podkast.ui.component.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import app.kit.ui.StatusMessage
import app.podkast.ui.component.layout.FloatingMediaPlayerSpacer
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.layout.statusShape
import app.podkast.ui.helper.PagerScaffold

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PagedList(
    pager: LazyPagingItems<*>,
    state: LazyListState,
    inset: PaddingValues,
    emptyTitle: Int,
    emptyText: Int,
    emptyIcon: ImageVector,
    content: LazyListScope.() -> Unit
) {
    PagerScaffold(
        pager,
        isEmpty = {
            StatusMessage(
                modifier = Modifier.padding(inset).fillMaxSize(),
                title = stringResource(emptyTitle),
                body = stringResource(emptyText),
                icon = emptyIcon.painter(),
                iconShape = statusShape,
                animateIcon = true
            )
        }
    ) {
        LazyColumn(
            Modifier
                .padding(inset)
                .fillMaxSize(),
            state = when(pager.itemCount) {
                0 -> LazyListState()
                else -> state
            },
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            content()

            item {
                FloatingMediaPlayerSpacer()
            }
        }
    }
}
