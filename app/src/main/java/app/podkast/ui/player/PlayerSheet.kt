package app.podkast.ui.player

import android.graphics.Bitmap
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationEndReason
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.core.graphics.scale
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.component.motion.awaitMotion
import app.podkast.ui.component.motion.thresholdHaptics
import app.podkast.ui.theme.animated
import app.podkast.ui.theme.isDark
import app.podkast.ui.theme.rememberArtworkScheme
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.transformations
import coil3.size.Size
import coil3.transform.Transformation
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val FRAME_MS = 25L

internal fun barElevation(dock: Float): Dp = lerp(6.dp, 3.dp, dock.coerceIn(0f, 1f))

internal fun sheetTarget(progress: Float, velocity: Float): Float = when {
    velocity < -0.4f -> 1f
    velocity > 0.4f -> 0f
    progress > 0.5f -> 1f
    else -> 0f
}

/**
 * The mini player, which grows from [slot] into the full player. [progress] is 0 for the mini player and 1 for the
 * full player. [dock] is 1 when the mini player stands beside the navigation bar.
 */
@Composable
fun PlayerSheet(
    vm: MediaPlayerViewModel,
    slot: Rect,
    dock: State<Float>,
    progress: Animatable<Float, AnimationVector1D>,
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    onOpenEpisode: (origin: String, id: String) -> Unit,
    onOpenPodcast: (origin: String) -> Unit
) {
    val item = vm.currentItem ?: return
    val scope = rememberCoroutineScope()
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val range = slot.top.coerceAtLeast(1f)
    val haptics = LocalHapticFeedback.current

    fun moveBy(delta: Float) {
        val next = (progress.value - delta / range).coerceIn(0f, 1f)
        if((next == 0f || next == 1f) && next != progress.value)
            haptics.performHapticFeedback(HapticFeedbackType.GestureEnd)

        scope.launch(start = CoroutineStart.UNDISPATCHED) { progress.snapTo(next) }
        if(next == 0f || next == 1f) onOpenChange(next == 1f)
    }

    fun settle(velocity: Float) {
        val target = sheetTarget(progress.value, velocity / range)
        val lands = progress.value != target

        scope.launch {
            val end = progress.animateTo(target, spring, initialVelocity = -velocity / range)
            if(lands && end.endReason == AnimationEndReason.Finished)
                haptics.performHapticFeedback(HapticFeedbackType.GestureEnd)
        }
        onOpenChange(target == 1f)
    }

    LaunchedEffect(open) {
        val target = if(open) 1f else 0f
        if(progress.targetValue != target) progress.animateTo(target, spring)
    }

    val back = rememberNavigationEventState(NavigationEventInfo.None)
    val showFull by remember { derivedStateOf { progress.value > 0f } }
    if(open || showFull) NavigationBackHandler(
        back,
        isBackEnabled = open,
        onBackCancelled = { scope.launch { progress.animateTo(1f, spring) } },
        onBackCompleted = { onOpenChange(false) }
    )
    LaunchedEffect(back) {
        snapshotFlow { (back.transitionState as? NavigationEventTransitionState.InProgress)?.latestEvent?.progress }
            .collect { swipe -> if(swipe != null) progress.snapTo(1f - swipe * 0.15f) }
    }

    val scroll = remember(range) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if(available.y >= 0f || progress.value >= 1f) return Offset.Zero
                moveBy(available.y)
                return Offset(0f, available.y)
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if(available.y <= 0f || source != NestedScrollSource.UserInput) return Offset.Zero
                moveBy(available.y)
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if(progress.value <= 0f || progress.value >= 1f) return Velocity.Zero
                settle(available.y)
                return available
            }
        }
    }

    val dark = MaterialTheme.colorScheme.isDark()
    val tinted = rememberArtworkScheme(vm.metadataImageSeedColor).animated()
    val scheme = when(dark) {
        true -> tinted.copy(onPrimaryContainer = Color.White)
        false -> tinted.copy(primaryContainer = tinted.secondaryContainer, onPrimaryContainer = Color(0xFF1D1B20))
    }

    val showMini by remember { derivedStateOf { progress.value < 0.25f } }
    val moving by remember { derivedStateOf { progress.value > 0f && progress.value < 1f } }

    val lineHeight = animateDpAsState(
        if(vm.isPlaying) 4.dp else 2.dp,
        MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "line height"
    )
    val lineAlpha = animateFloatAsState(
        if(vm.isPlaying) 1f else 0.55f,
        MaterialTheme.motionScheme.slowEffectsSpec(),
        label = "line alpha"
    )
    val loading = animateFloatAsState(
        if(vm.isBuffering) 1f else 0f,
        MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "line loading"
    )
    val morph = remember {
        SheetMorph({ progress.value.coerceIn(0f, 1f) }, lineHeight, lineAlpha, loading, dock)
    }

    val sweeping by remember { derivedStateOf { loading.value > 0f } }
    val waving = vm.isPlaying && showFull
    LaunchedEffect(waving, sweeping) {
        if(!waving && !sweeping) return@LaunchedEffect

        var last = -1L
        while(true) {
            if(awaitMotion()) last = -1L

            withInfiniteAnimationFrameMillis { now ->
                if(last >= 0) {
                    if(waving) morph.phase.floatValue += (now - last) / 1800f
                    if(sweeping) morph.sweep.floatValue = (morph.sweep.floatValue + (now - last) / 1100f) % 1f
                }
                last = now
            }
            delay(FRAME_MS)
        }
    }

    LaunchedEffect(slot) { morph.mini["seek"] = Rect(0f, 0f, slot.width, slot.height) }

    MaterialTheme(colorScheme = scheme) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val full = Rect(0f, 0f, constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())

            Box(
                Modifier
                    .layout { measurable, _ ->
                        val bounds = lerp(slot, full, progress.value.coerceIn(0f, 1f))
                        val width = bounds.width.roundToInt()
                        val height = bounds.height.roundToInt()
                        val placeable = measurable.measure(Constraints.fixed(width, height))
                        layout(width, height) { placeable.place(bounds.left.roundToInt(), bounds.top.roundToInt()) }
                    }
                    .graphicsLayer {
                        val p = progress.value.coerceIn(0f, 1f)
                        shape = RoundedCornerShape(lerp(lerp(20.dp, 32.dp, morph.docked), 0.dp, p))
                        clip = true
                        shadowElevation = (1f - p) * barElevation(dock.value).toPx()
                    }
                    .drawBehind { drawRect(scheme.primaryContainer) }
                    .thresholdHaptics { sheetTarget(progress.value, 0f) == 1f }
                    .nestedScroll(scroll)
                    .draggable(
                        rememberDraggableState(::moveBy),
                        Orientation.Vertical,
                        onDragStopped = { settle(it) }
                    )
                    .onPlaced { morph.sheet = it }
            ) {
                CoverBackdrop(
                    item.mediaMetadata.artworkUri?.toString(),
                    scrim = when(dark) {
                        true -> Color.Black.copy(alpha = 0.55f)
                        false -> lerp(Color.White, scheme.primaryContainer, 0.5f).copy(alpha = 0.85f)
                    },
                    Modifier.matchParentSize().graphicsLayer { alpha = coverFade(progress.value) }
                )

                if(moving) SeekMorphLine(vm, morph)
                if(moving) CoverMorph(vm, morph, item)

                if(showFull) FullPlayer(
                    vm = vm,
                    item = item,
                    morph = morph,
                    open = open,
                    onClose = { onOpenChange(false) },
                    onOpenEpisode = onOpenEpisode,
                    onOpenPodcast = onOpenPodcast,
                    modifier = Modifier
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(
                                Constraints.fixed(full.width.roundToInt(), full.height.roundToInt())
                            )
                            layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(0, 0) }
                        }
                        .graphicsLayer { alpha = ((progress.value - 0.15f) / 0.6f).coerceIn(0f, 1f) }
                )

                if(showMini) MiniPlayer(
                    vm = vm,
                    item = item,
                    morph = morph,
                    onOpen = { onOpenChange(true) },
                    modifier = Modifier.graphicsLayer { alpha = (1f - progress.value * 4f).coerceIn(0f, 1f) }
                )

                if(moving) SheetMorphOverlay(vm, morph, item)
            }
        }
    }
}

@Composable
private fun CoverBackdrop(url: String?, scrim: Color, modifier: Modifier) {
    val context = LocalContext.current

    Box(modifier) {
        Crossfade(
            url,
            Modifier.fillMaxSize(),
            MaterialTheme.motionScheme.slowEffectsSpec(),
            label = "backdrop"
        ) { cover ->
            AsyncImage(
                model = remember(cover) {
                    ImageRequest.Builder(context).data(cover).size(64).transformations(BlurCover).build()
                },
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Box(Modifier.fillMaxSize().background(scrim))
    }
}

/** Blurs a cover with bitmap scaling, because `Modifier.blur` needs Android 12. */
private object BlurCover : Transformation() {
    override val cacheKey = "blur-5"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap =
        listOf(32, 16, 8, 5, 10, 20, 40, 80, 160, 320).fold(input) { bitmap, side -> bitmap.scale(side, side) }
}
