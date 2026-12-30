package app.podkast.ui.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import app.kit.ui.ConfirmDialog
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.ui.component.button.BubbleButton
import app.podkast.ui.component.common.BackScaffold
import app.podkast.ui.component.common.PagedList
import app.podkast.ui.component.common.swipeable.SwipeableItem
import app.podkast.ui.component.common.swipeable.SwipeableItemActionResult
import app.podkast.ui.component.common.swipeable.SwipeableItemActions
import app.podkast.ui.component.layout.painter
import app.podkast.ui.helper.LocalDatabase
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ListRoute(
    listId: Int,

    onClickPodcast: (origin: String) -> Unit,
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit,

    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    val db = LocalDatabase.current
    val vm = viewModel(key = listId.toString()) { ListViewModel(db, listId) }

    val list = db.lists().get(listId).collectAsState(null)
    val items = vm.items.collectAsLazyPagingItems()

    val systemList = list.value?.systemList()

    val reorderableLazyGridState = rememberReorderableLazyListState(
        vm.lazyListState
    ) { from, to ->
        vm.move(from.index - 1, to.index - 1)
    }

    val snackbarHostState = remember { SnackbarHostState() }

    BackScaffold(
        title = {
            Text(
                text = systemList?.label?.let { stringResource(it) }
                    ?: list.value?.name ?: "",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        onBack = onBack,
        snackbarHostState = snackbarHostState,
        actions = {
            if(list.value?.isSystemList == false) {
                BubbleButton(
                    icon = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.common_action_edit)
                ) {
                    vm.listEditBottomSheetState.show(listId)
                }

                BubbleButton(
                    icon = Icons.Rounded.Delete,
                    contentDescription = stringResource(R.string.common_action_delete)
                ) {
                    vm.showDeleteDialog.value = true
                }
            }
        }
    ) { inset ->
        PagedList(
            pager = items,
            state = vm.lazyListState,
            inset = inset,
            emptyTitle = R.string.route_list_empty_title,
            emptyText = R.string.route_list_empty_text,
            emptyIcon = Icons.AutoMirrored.Rounded.PlaylistAdd
        ) {
            item {
                if(systemList == null) {
                    if((list.value?.description ?: "").isNotBlank()) Column {
                        Text(
                            text = list.value?.description ?: ""
                        )

                        Spacer(Modifier.height(16.dp))
                    }
                }
            }

            items(
                count = items.itemCount,
                key = items.itemKey { it.listItem.id }
            ) { index ->
                val item = items[index] ?: return@items

                ReorderableItem(
                    state = reorderableLazyGridState,
                    key = item.listItem.id
                ) {
                    val elementDeleted = stringResource(R.string.snackbar_element_deleted)

                    SwipeableItem(
                        scope = scope,
                        snackbarHostState = snackbarHostState,

                        modifier = Modifier
                            .animateItem()
                            .longPressDraggableHandle(),
                        endAction = SwipeableItemActions.DeleteAction {
                            vm.delete(item)

                            SwipeableItemActionResult(
                                isDismissed = true,
                                message = elementDeleted,
                                onUndo = {
                                    vm.restore(item)
                                }
                            )
                        },
                        content = {
                            ListItemListItem(
                                listItem = item,

                                index = index,
                                count = items.itemCount,

                                colors = ListItemDefaults.segmentedColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                ),

                                onClickPodcast = onClickPodcast,
                                onClickEpisode = onClickEpisode
                            )
                        },
                    )
                }
            }
        }
    }

    ListEditBottomSheet(
        state = vm.listEditBottomSheetState
    )

    if(vm.showDeleteDialog.value) ConfirmDialog(
        title = stringResource(R.string.common_are_you_sure),
        text = "${stringResource(R.string.dialog_delete_confirmation_text, list.value?.name ?: "")} ${stringResource(R.string.dialog_delete_confirmation_all_data_will_be_lost)}",
        confirmLabel = stringResource(R.string.common_action_delete),
        cancelLabel = stringResource(R.string.common_action_abort),
        icon = Icons.Rounded.Delete.painter(),
        onConfirm = {
            vm.showDeleteDialog.value = false
            vm.deleteList()
            onBack()
        },
        onDismiss = { vm.showDeleteDialog.value = false }
    )
}
