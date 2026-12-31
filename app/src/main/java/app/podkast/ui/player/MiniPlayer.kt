package app.podkast.ui.player

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import app.podkast.R
import app.podkast.ui.component.common.Cover
import app.podkast.ui.component.common.WithTooltip
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.component.motion.thresholdHaptics
import app.podkast.utils.getEpisodeId
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

val MiniPlayerHeight = 64.dp
val DockedMiniWidth = 216.dp

private val SwipeFade = 24.dp
private val SwipeReach = 120.dp
private const val SWIPE_COMMIT = 0.3f

/** A horizontal swipe plays the next or the previous episode of the queue. */
@Composable
internal fun MiniPlayer(
    vm: MediaPlayerViewModel,
    item: MediaItem,
    morph: SheetMorph,
    onOpen: () -> Unit,
    modifier: Modifier
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()

    val id = item.getEpisodeId()
    var shown by remember { mutableStateOf(item) }
    var incoming by remember { mutableStateOf<MediaItem?>(null) }
    var direction by remember { mutableIntStateOf(1) }

    val page = remember { Animatable(0f) }
    val pull = remember { Animatable(0f) }
    var width by remember { mutableIntStateOf(1) }
    var dragged by remember { mutableFloatStateOf(0f) }
    var swiping by remember { mutableStateOf(false) }
    val fling = with(LocalDensity.current) { 500.dp.toPx() }
    val reach = with(LocalDensity.current) { SwipeReach.toPx() }

    val position by vm.rememberPosition()
    val fraction = (position.toFloat() / vm.currentDuration).coerceIn(0f, 1f)
    val rewind = remember { Animatable(0f) }
    val heard = remember { HeardPosition() }
    SideEffect {
        if(shown.getEpisodeId() != id) return@SideEffect

        if(heard.id == id && incoming == null && position < heard.position - 500) {
            val from = maxOf(heard.fraction, rewind.value)
            scope.launch {
                rewind.snapTo(from)
                rewind.animateTo(0f, spring)
            }
        }

        heard.id = id
        heard.position = position
        heard.fraction = fraction
    }

    LaunchedEffect(id) {
        if(id == shown.getEpisodeId()) {
            shown = item
            incoming = null
            page.snapTo(0f)
            return@LaunchedEffect
        }

        try {
            val pending = incoming
            if(pending?.getEpisodeId() != id) {
                if(pending != null) shown = pending
                direction = if(vm.upNext.firstOrNull()?.getEpisodeId() == shown.getEpisodeId()) -1 else 1
                incoming = item
                page.snapTo(0f)
            }

            page.animateTo(1f, spring)
        } finally {
            shown = item
        }

        incoming = null
        page.snapTo(0f)
    }

    val drag = rememberDraggableState { delta ->
        dragged += delta

        val step = if(dragged < 0f) 1 else -1
        val target = if(step == 1) vm.upNext.firstOrNull() else vm.previousItem

        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            incoming = target

            if(target == null) {
                page.snapTo(0f)
                pull.snapTo(dragged * 0.25f)
            } else {
                direction = step
                pull.snapTo(0f)
                page.snapTo((abs(dragged) / maxOf(width.toFloat(), reach)).coerceAtMost(1f))
            }
        }
    }

    val content = colors.onPrimaryContainer
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    CompositionLocalProvider(LocalContentColor provides content) {
        Row(
            modifier
                .fillMaxWidth()
                .height(MiniPlayerHeight)
                .thresholdHaptics { swiping && incoming != null && page.value > SWIPE_COMMIT }
                .draggable(
                    drag,
                    Orientation.Horizontal,
                    onDragStarted = {
                        dragged = 0f
                        shown = vm.currentItem ?: shown
                        incoming = null
                        page.snapTo(0f)
                        swiping = true
                    },
                    onDragStopped = { velocity ->
                        swiping = false
                        launch { pull.animateTo(0f, spring) }

                        val target = incoming ?: return@draggable
                        if(page.value > SWIPE_COMMIT || -velocity * direction > fling) {
                            haptics.performHapticFeedback(HapticFeedbackType.GestureEnd)
                            vm.skipBy(context, direction)

                            delay(1_000)
                            if(incoming != target || vm.metadataEpisodeId == target.getEpisodeId()) return@draggable
                        }

                        page.animateTo(0f, spring)
                        incoming = null
                    }
                )
                .clickable(
                    role = Role.Button,
                    onClickLabel = stringResource(R.string.player_open),
                    onClick = onOpen
                )
                .drawWithContent {
                    drawContent()
                    if(morph.hidden("seek")) return@drawWithContent

                    val stroke = morph.lineHeight.value.toPx().coerceAtLeast(0f)
                    val center = size.height - stroke / 2
                    val leaving = incoming != null || shown.getEpisodeId() != id
                    val shownFraction =
                        if(leaving) heard.fraction * (1f - page.value) else maxOf(fraction, rewind.value)

                    scale(if(rtl) -1f else 1f, 1f, Offset(size.width / 2, center)) {
                        drawProgressLine(
                            0f, size.width, center, shownFraction, stroke,
                            gap = 0f, wave = 0f, phase = 0f, dot = 0f,
                            color = colors.primary.copy(alpha = morph.lineAlpha.value),
                            trackColor = content.copy(alpha = 0.16f),
                            sweep = morph.sweep.floatValue,
                            sweepAlpha = morph.loading.value
                        )
                    }
                }
                .padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clipToBounds()
                    .swipeFade {
                        maxOf(
                            minOf(page.value, 1f - page.value) / 0.12f,
                            abs(pull.value) / SwipeFade.toPx()
                        ).coerceIn(0f, 1f)
                    }
                    .onSizeChanged { width = it.width.coerceAtLeast(1) }
            ) {
                val next = incoming

                MiniInfo(
                    shown,
                    morph,
                    Modifier.graphicsLayer {
                        translationX = -direction * page.value * width + pull.value
                        alpha = if(next == null) 1f else 1f - 0.7f * page.value.coerceIn(0f, 1f)
                    },
                    Modifier.morphSlot(morph, "cover", mini = true, active = next == null),
                    Modifier.morphSlot(morph, "title", mini = true, active = next == null)
                )

                if(next != null) MiniInfo(
                    next,
                    morph,
                    Modifier.graphicsLayer {
                        translationX = direction * (1f - page.value) * width
                        alpha = 0.3f + 0.7f * page.value.coerceIn(0f, 1f)
                    }
                )
            }

            MiniSeekButton(vm, forward = false, Modifier.morphSlot(morph, "back", mini = true))

            PlayPause(
                vm,
                Modifier.size(48.dp).morphSlot(morph, "play", mini = true),
                playingCorner = 14.dp
            )

            MiniSeekButton(vm, forward = true, Modifier.morphSlot(morph, "forward", mini = true))
        }
    }
}

@Composable
private fun MiniSeekButton(vm: MediaPlayerViewModel, forward: Boolean, modifier: Modifier) {
    val haptics = LocalHapticFeedback.current
    val label = stringResource(seekLabel(forward))

    WithTooltip(label) {
        IconButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                if(forward) vm.seekForward() else vm.seekBack()
            },
            modifier = modifier
        ) {
            Icon(vm.seekIcon(forward), label)
        }
    }
}

private fun Modifier.swipeFade(amount: Density.() -> Float) =
    graphicsLayer {
        compositingStrategy = if(amount() > 0f) CompositingStrategy.Offscreen else CompositingStrategy.Auto
    }.drawWithContent {
        drawContent()

        val edge = minOf(SwipeFade.toPx() / size.width, 0.25f) * amount()
        if(edge > 0f) drawRect(
            Brush.horizontalGradient(
                0f to Color.Transparent,
                edge to Color.Black,
                1f - edge to Color.Black,
                1f to Color.Transparent
            ),
            blendMode = BlendMode.DstIn
        )
    }

@Composable
private fun MiniInfo(
    item: MediaItem,
    morph: SheetMorph,
    modifier: Modifier,
    cover: Modifier = Modifier,
    titles: Modifier = Modifier
) {
    val type = MaterialTheme.typography
    val twoLines = with(LocalDensity.current) {
        type.titleSmallEmphasized.lineHeight.toDp() + type.bodyMedium.lineHeight.toDp() <= MiniPlayerHeight
    }

    Row(
        modifier.fillMaxSize().padding(start = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Cover(
            item.mediaMetadata.artworkUri,
            cover
                .size(48.dp)
                .graphicsLayer {
                    shape = RoundedCornerShape(morph.coverCorner)
                    clip = true
                },
            shape = RectangleShape
        )

        Column(
            Modifier
                .weight(1f)
                .padding(start = 12.dp)
                .then(titles)
                .graphicsLayer { alpha = (1f - 2f * morph.docked).coerceAtLeast(0f) }
        ) {
            Text(
                item.mediaMetadata.title.toString(),
                style = type.titleSmallEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if(twoLines) Text(
                item.mediaMetadata.subtitle.toString(),
                style = type.bodyMedium,
                color = LocalContentColor.current.copy(alpha = 0.75f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
