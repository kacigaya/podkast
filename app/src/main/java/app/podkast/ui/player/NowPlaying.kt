@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package app.podkast.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.media3.common.MediaItem
import app.podkast.R
import app.podkast.manager.setFavorite
import app.podkast.ui.component.common.Cover
import app.podkast.ui.component.common.WithTooltip
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.component.motion.popScale
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.formatPlayerTime
import app.podkast.utils.getEpisodeId
import app.podkast.utils.getOrigin
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val ShortHeight = 420.dp

internal object PlayerCoverShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
        RoundedCornerShape(minOf(size.minDimension / 4, with(density) { 32.dp.toPx() }))
            .createOutline(size, layoutDirection, density)
}

/** The corners of the cover disappear while it grows from a card into the full width of the screen. */
private class BleedShape(private val card: Float, private val full: Float) : Shape {
    fun grown(size: Size): Float =
        if(full > card) ((size.width - card) / (full - card)).coerceIn(0f, 1f) else 0f

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
        RoundedCornerShape(minOf(size.minDimension / 4, with(density) { 32.dp.toPx() }) * (1f - grown(size)))
            .createOutline(size, layoutDirection, density)
}

@Composable
internal fun NowPlaying(
    vm: MediaPlayerViewModel,
    item: MediaItem,
    morph: SheetMorph,
    active: Boolean,
    cover: @Composable (MediaItem) -> Modifier,
    play: Modifier,
    onDialog: (PlayerDialog) -> Unit,
    onOpenEpisode: (origin: String, id: String) -> Unit,
    onOpenPodcast: (origin: String) -> Unit
) {
    DisposableEffect(morph) { onDispose { MORPH_PLAYING_KEYS.forEach(morph.full::remove) } }

    val details: @Composable ColumnScope.(short: Boolean) -> Unit = { short ->
        EpisodeTitle(vm, item, morph, active, onDialog, onOpenEpisode, onOpenPodcast)
        SeekBar(vm, item, morph, active)
        Transport(vm, morph, active, play, if(short) 64.dp else 96.dp)
        SleepStatus(vm)
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        if(maxHeight < ShortHeight) Row(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            PlayerCover(vm, item, morph, active, cover, Modifier.weight(0.4f))

            Column(
                Modifier.weight(0.6f).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) { details(true) }
        } else Column(
            Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            PlayerCover(vm, item, morph, active, cover, Modifier.weight(1f, fill = false))
            details(false)
        }
    }
}

/** While an episode plays, the cover fills the top of a phone screen. It is a smaller card while playback rests. */
@Composable
private fun PlayerCover(
    vm: MediaPlayerViewModel,
    item: MediaItem,
    morph: SheetMorph,
    active: Boolean,
    cover: @Composable (MediaItem) -> Modifier,
    modifier: Modifier
) {
    val runs = vm.isPlaying || vm.isBuffering
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val rest = animateFloatAsState(if(runs) 1f else 0.86f, spring, label = "cover rest")
    val bleed = animateFloatAsState(if(runs) 1f else 0f, spring, label = "cover bleed")

    val transition = episodeTransition(vm, cover = true)
    var origin by remember { mutableStateOf(Offset.Unspecified) }
    var screen by remember { mutableIntStateOf(0) }

    BoxWithConstraints(
        modifier.onGloballyPositioned { box ->
            val sheet = morph.sheet?.takeIf { it.isAttached } ?: return@onGloballyPositioned
            origin = sheet.localPositionOf(box, Offset.Zero)
            screen = box.findRootCoordinates().size.width
        }
    ) {
        val side = minOf(480.dp, maxWidth, maxHeight)
        val card = with(LocalDensity.current) { side.toPx() }
        val shape = remember(card, screen) { BleedShape(card, screen.toFloat()) }

        AnimatedContent(
            item,
            transitionSpec = transition,
            contentKey = { it.mediaId },
            label = "cover"
        ) { page ->
            val shown = active && page.mediaId == item.mediaId
            if(shown) SideEffect {
                morph.coverScale = { rest.value }
                morph.coverBleed = shape::grown
            }

            Cover(
                page.mediaMetadata.artworkUri,
                Modifier
                    .layout { measurable, _ ->
                        val cardPx = card.roundToInt()
                        val start = origin
                        val fits = start.isSpecified && screen > cardPx && start.x < 24.dp.toPx() &&
                                abs(screen - (2 * start.x + cardPx)) < 2f
                        val amount = if(fits) bleed.value.coerceAtLeast(0f) else 0f
                        val size = (cardPx + (screen - cardPx) * amount).roundToInt().coerceAtLeast(cardPx)
                        val placeable = measurable.measure(Constraints.fixed(size, size))

                        layout(cardPx, cardPx) {
                            if(fits) placeable.place(
                                (-start.x * amount).roundToInt(),
                                (-start.y * amount).roundToInt()
                            ) else placeable.place(0, 0)
                        }
                    }
                    .then(cover(page))
                    .morphSlot(morph, "cover", mini = false, active = shown)
                    .graphicsLayer {
                        scaleX = rest.value
                        scaleY = rest.value
                        compositingStrategy =
                            if(shape.grown(size) > 0f) CompositingStrategy.Offscreen else CompositingStrategy.Auto
                    }
                    .drawWithContent {
                        drawContent()
                        fadeLowerEdge(shape.grown(size))
                    },
                shape = shape
            )
        }
    }
}

@Composable
private fun episodeTransition(
    vm: MediaPlayerViewModel,
    cover: Boolean
): AnimatedContentTransitionScope<MediaItem>.() -> ContentTransform {
    val slide = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val grow = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val textShift = with(LocalDensity.current) { 48.dp.roundToPx() }

    return {
        val step = if(vm.upNext.firstOrNull()?.mediaId == initialState.mediaId) -1 else 1
        val enter = slideInHorizontally(slide) { step * if(cover) it else textShift } + fadeIn(fade)
        val exit = slideOutHorizontally(slide) { -step * if(cover) it else textShift } + fadeOut(fade)

        when(cover) {
            true -> enter + scaleIn(grow, 0.88f) togetherWith exit + scaleOut(grow, 0.88f)
            false -> enter togetherWith exit
        }.using(SizeTransform(clip = false))
    }
}

@Composable
private fun EpisodeTitle(
    vm: MediaPlayerViewModel,
    item: MediaItem,
    morph: SheetMorph,
    active: Boolean,
    onDialog: (PlayerDialog) -> Unit,
    onOpenEpisode: (origin: String, id: String) -> Unit,
    onOpenPodcast: (origin: String) -> Unit
) {
    val content = MaterialTheme.colorScheme.onPrimaryContainer

    Row(
        Modifier.padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedContent(
            item,
            Modifier.weight(1f),
            transitionSpec = episodeTransition(vm, cover = false),
            contentKey = { it.mediaId },
            label = "title"
        ) { page ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .morphSlot(morph, "title", mini = false, active = active && page.mediaId == item.mediaId)
            ) {
                Text(
                    page.mediaMetadata.title.toString(),
                    Modifier.clickable(interactionSource = null, indication = null, role = Role.Button) {
                        onOpenEpisode(page.getOrigin(), page.getEpisodeId())
                    },
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    page.mediaMetadata.subtitle.toString(),
                    Modifier.clickable(interactionSource = null, indication = null, role = Role.Button) {
                        onOpenPodcast(page.getOrigin())
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = content.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        FavoriteButton(item.getEpisodeId())

        val moreLabel = stringResource(R.string.common_more_options)
        WithTooltip(moreLabel) {
            FilledIconButton(
                onClick = { onDialog(PlayerDialog.MORE) },
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = content.copy(alpha = 0.16f),
                    contentColor = content
                )
            ) {
                Icon(Icons.Rounded.MoreVert, moreLabel)
            }
        }
    }
}

@Composable
private fun FavoriteButton(episodeId: String) {
    val scope = rememberCoroutineScope()
    val db = LocalDatabase.current
    val haptics = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme

    val isFavorite by remember(episodeId) { db.listItems().isFavorite(episodeId) }.collectAsState(false)
    val label = stringResource(
        if(isFavorite) R.string.common_action_remove_from_favorites else R.string.common_action_add_to_favorites
    )

    val corner by animateDpAsState(
        if(isFavorite) 16.dp else 24.dp,
        MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "favorite shape"
    )
    val burst = remember(episodeId) { Animatable(0f) }
    val ring = remember(episodeId) { Animatable(1f) }
    val burstSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val ringSpec = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    val cookie = remember { Morph(MaterialShapes.Circle, MaterialShapes.Cookie7Sided) }
    val cookiePath = remember { Path() }

    WithTooltip(label) {
        FilledIconButton(
            onClick = {
                haptics.performHapticFeedback(if(isFavorite) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)

                if(!isFavorite) {
                    scope.launch { burst.animateTo(0f, burstSpec, initialVelocity = 57f) }
                    scope.launch {
                        ring.snapTo(0f)
                        ring.animateTo(1f, ringSpec)
                    }
                }

                scope.launch { db.setFavorite(episodeId, isPodcast = false, favorite = !isFavorite) }
            },
            modifier = Modifier.size(48.dp).drawBehind {
                val amount = burst.value
                if(amount > 0f) {
                    cookiePath.rewind()
                    cookie.toPath(amount.coerceAtMost(1f), cookiePath)
                    val side = size.minDimension * (1f + 0.25f * amount)

                    withTransform({
                        rotate(30f * amount)
                        translate(center.x - side / 2f, center.y - side / 2f)
                        scale(side, side, Offset.Zero)
                    }) { drawPath(cookiePath, colors.primary) }
                }

                val spread = ring.value
                if(spread < 1f) drawCircle(
                    colors.primary.copy(alpha = 1f - spread),
                    size.minDimension / 2f * (0.9f + spread),
                    style = Stroke(3.dp.toPx() * (1f - spread))
                )
            },
            shape = RoundedCornerShape(corner),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = if(isFavorite) colors.primary else colors.onPrimaryContainer.copy(alpha = 0.16f),
                contentColor = if(isFavorite) colors.onPrimary else colors.onPrimaryContainer
            )
        ) {
            val pop by popScale(isFavorite)

            Icon(
                if(isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                label,
                Modifier.graphicsLayer { scaleX = pop; scaleY = pop }
            )
        }
    }
}

@Composable
private fun SeekBar(vm: MediaPlayerViewModel, item: MediaItem, morph: SheetMorph, active: Boolean) {
    val haptics = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val duration = vm.currentDuration
    val position by vm.rememberPosition()
    val slider = remember(duration) {
        SliderState(position.toFloat().coerceIn(0f, duration.toFloat()), 0, 0f..duration.toFloat())
    }
    LaunchedEffect(slider, position) { if(!slider.isDragging) slider.value = position.toFloat() }

    val id = item.getEpisodeId()
    val heard = remember { HeardPosition() }
    val drain = remember(id) { Animatable(if(heard.id.isNotEmpty() && heard.id != id) heard.fraction else 0f) }
    LaunchedEffect(drain) { drain.animateTo(0f, spring) }
    SideEffect {
        heard.id = id
        heard.fraction = (position.toFloat() / duration).coerceIn(0f, 1f)
    }

    val interaction = remember { MutableInteractionSource() }
    val shown = { maxOf(slider.coercedValueAsFraction, drain.value) }
    val wave = animateFloatAsState(
        if(vm.isPlaying) 1f else 0f,
        MaterialTheme.motionScheme.slowEffectsSpec(),
        label = "wave height"
    )
    var width by remember { mutableIntStateOf(0) }

    val elapsed = formatPlayerTime(slider.value.toLong(), duration)
    val total = formatPlayerTime(duration)
    val label = stringResource(R.string.player_position)

    Column(Modifier.padding(horizontal = 8.dp)) {
        Slider(
            state = slider,
            onValueChange = { slider.value = it },
            onValueChangeFinished = {
                haptics.performHapticFeedback(HapticFeedbackType.GestureEnd)
                vm.seek(slider.value.toLong())
            },
            enabled = duration > 1,
            colors = SliderDefaults.colors(thumbColor = colors.primary),
            interactionSource = interaction,
            thumb = {
                SliderDefaults.Thumb(
                    interactionSource = interaction,
                    colors = SliderDefaults.colors(thumbColor = colors.primary),
                    enabled = duration > 1,
                    thumbSize = DpSize(10.dp, 44.dp),
                    modifier = Modifier.graphicsLayer {
                        alpha = if(morph.hidden("seek")) 0f else 1f
                        translationX =
                            (shown() - slider.coercedValueAsFraction) * width * if(rtl) -1f else 1f
                    }
                )
            },
            track = {
                Canvas(
                    Modifier
                        .morphSlot(morph, "seek", mini = false, active = active)
                        .onSizeChanged { width = it.width }
                        .fillMaxWidth()
                        .height(28.dp)
                        .graphicsLayer { scaleX = if(rtl) -1f else 1f }
                ) {
                    val stroke = 10.dp.toPx()
                    drawProgressLine(
                        stroke / 2, size.width - stroke / 2, size.height / 2, shown(), stroke,
                        gap = 8.dp.toPx(),
                        wave = 3.5.dp.toPx() * wave.value,
                        phase = morph.phase.floatValue,
                        dot = 2.dp.toPx(),
                        color = colors.primary,
                        trackColor = colors.onPrimaryContainer.copy(alpha = 0.22f),
                        sweep = morph.sweep.floatValue,
                        sweepAlpha = morph.loading.value
                    )
                }
            },
            modifier = Modifier.semantics {
                contentDescription = label
                stateDescription = "$elapsed / $total"
            }
        )

        Row {
            Text(elapsed, Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
            Text(total, style = MaterialTheme.typography.labelMedium)
        }
    }
}

/** A pressed button grows and pushes its neighbors, as in a Material button group. */
@Composable
private fun Transport(vm: MediaPlayerViewModel, morph: SheetMorph, active: Boolean, play: Modifier, height: Dp) {
    val backTouch = remember { MutableInteractionSource() }
    val playTouch = remember { MutableInteractionSource() }
    val forwardTouch = remember { MutableInteractionSource() }
    val backPress = pressState(backTouch)
    val playPress = pressState(playTouch)
    val forwardPress = pressState(forwardTouch)

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SeekButton(
            vm, forward = false, backTouch, backPress,
            Modifier
                .morphSlot(morph, "back", mini = false, active = active)
                .pressWidth(height) { 72f + 12f * backPress.value - 8f * playPress.value }
        )
        PlayPause(
            vm,
            play.pressWidth(height) { 144f + 16f * playPress.value - 12f * (backPress.value + forwardPress.value) },
            playingCorner = 28.dp,
            interaction = playTouch,
            press = playPress
        )
        SeekButton(
            vm, forward = true, forwardTouch, forwardPress,
            Modifier
                .morphSlot(morph, "forward", mini = false, active = active)
                .pressWidth(height) { 72f + 12f * forwardPress.value - 8f * playPress.value }
        )
    }
}
