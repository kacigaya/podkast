package app.podkast.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import app.podkast.R
import app.podkast.ui.component.common.Cover
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.component.motion.fadeEdges
import app.podkast.utils.getEpisodeId
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/** Stable keys while a row moves. Another media app can add an episode twice, so its count is part of the key. */
internal fun queueKeys(ids: List<String>): List<String> {
    val seen = mutableMapOf<String, Int>()
    return ids.map { id ->
        val count = seen.merge(id, 1, Int::plus)
        "$id#$count"
    }
}

@Composable
internal fun QueueView(vm: MediaPlayerViewModel) {
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val upNext = vm.upNext
    val keys = remember(upNext) { queueKeys(upNext.map { it.getEpisodeId() }) }

    val listState = rememberLazyListState()
    val reorderState = rememberReorderableLazyListState(listState) { from, to ->
        haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
        vm.moveInQueue(from.index - 1, to.index - 1)
    }

    LazyColumn(
        Modifier.fillMaxSize().fadeEdges(),
        listState,
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item(key = "HEADER") {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 24.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    listOfNotNull(
                        stringResource(R.string.player_up_next),
                        upNext.size.takeIf { it > 0 }
                    ).joinToString(" · "),
                    Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.labelLargeEmphasized
                )

                if(upNext.isNotEmpty()) TextButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                        vm.clearQueue()
                    }
                ) { Text(stringResource(R.string.common_action_clear)) }
            }
        }

        if(upNext.isEmpty()) item(key = "EMPTY") {
            Text(
                stringResource(R.string.player_queue_empty),
                Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                color = LocalContentColor.current.copy(alpha = 0.75f),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        itemsIndexed(upNext, key = { index, _ -> keys[index] }) { index, item ->
            ReorderableItem(reorderState, key = keys[index]) { dragging ->
                val moveUp = stringResource(R.string.common_action_move_up)
                val moveDown = stringResource(R.string.common_action_move_down)
                val remove = stringResource(R.string.common_action_remove_from_queue)

                QueueRow(
                    item = item,
                    dragging = dragging,
                    onClick = { vm.skipBy(context, index + 1) },
                    onRemove = {
                        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                        vm.dequeue(item.getEpisodeId())
                    },
                    handle = Modifier
                        .draggableHandle(
                            onDragStarted = { haptics.performHapticFeedback(HapticFeedbackType.LongPress) },
                            onDragStopped = { haptics.performHapticFeedback(HapticFeedbackType.GestureEnd) }
                        )
                        .clearAndSetSemantics { },
                    modifier = Modifier.semantics {
                        customActions = listOfNotNull(
                            if(index > 0) CustomAccessibilityAction(moveUp) {
                                vm.moveInQueue(index, index - 1)
                                true
                            } else null,
                            if(index < upNext.lastIndex) CustomAccessibilityAction(moveDown) {
                                vm.moveInQueue(index, index + 1)
                                true
                            } else null,
                            CustomAccessibilityAction(remove) {
                                vm.dequeue(item.getEpisodeId())
                                true
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun QueueRow(
    item: MediaItem,
    dragging: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    handle: Modifier,
    modifier: Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val lift by animateFloatAsState(
        if(dragging) 1f else 0f,
        MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "row lift"
    )

    val swipe = rememberSwipeToDismissBoxState()
    val swiped = swipe.dismissDirection != SwipeToDismissBoxValue.Settled

    SwipeToDismissBox(
        state = swipe,
        backgroundContent = {
            if(swiped) Box(
                Modifier.fillMaxSize().clip(shape).background(colors.errorContainer).padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Rounded.Delete, null, tint = colors.onErrorContainer)
            }
        },
        modifier = Modifier.padding(horizontal = 8.dp),
        enableDismissFromStartToEnd = false,
        onDismiss = { onRemove() }
    ) {
        Row(
            modifier
                .fillMaxWidth()
                .graphicsLayer {
                    this.shape = shape
                    clip = true
                    shadowElevation = 6.dp.toPx() * lift.coerceAtLeast(0f)
                }
                .background(if(dragging || swiped) colors.surfaceContainerHighest else Color.Transparent)
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.common_action_play), onClick = onClick)
                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Cover(item.mediaMetadata.artworkUri, Modifier.size(48.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    item.mediaMetadata.title.toString(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMediumEmphasized
                )
                Text(
                    item.mediaMetadata.subtitle.toString(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalContentColor.current.copy(alpha = 0.8f)
                )
            }

            IconButton(onClick = { }, modifier = handle) {
                Icon(Icons.Rounded.DragHandle, null)
            }
        }
    }
}
