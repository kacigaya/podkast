@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package app.podkast.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Forward30
import androidx.compose.material.icons.rounded.Forward5
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Replay30
import androidx.compose.material.icons.rounded.Replay5
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrain
import androidx.compose.ui.unit.dp
import app.podkast.R
import app.podkast.ui.component.common.WithTooltip
import app.podkast.ui.component.media.MediaPlayerViewModel

internal fun seekIcon(increment: Long, forward: Boolean): ImageVector = when(increment) {
    5000L -> if(forward) Icons.Rounded.Forward5 else Icons.Rounded.Replay5
    10000L -> if(forward) Icons.Rounded.Forward10 else Icons.Rounded.Replay10
    30000L -> if(forward) Icons.Rounded.Forward30 else Icons.Rounded.Replay30
    else -> if(forward) Icons.Rounded.Forward else Icons.Rounded.Replay
}

internal fun MediaPlayerViewModel.seekIcon(forward: Boolean) =
    seekIcon(if(forward) seekForwardIncrement else seekBackIncrement, forward)

internal fun seekLabel(forward: Boolean) =
    if(forward) R.string.common_action_seek_forward else R.string.common_action_seek_back

@Composable
internal fun PlayPause(
    vm: MediaPlayerViewModel,
    modifier: Modifier,
    playingCorner: Dp,
    interaction: MutableInteractionSource? = null,
    press: State<Float>? = null
) {
    val corner by animateDpAsState(
        if(vm.isPlaying) playingCorner else 48.dp,
        MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "play shape"
    )
    val haptics = LocalHapticFeedback.current
    val label = stringResource(if(vm.isPlaying) R.string.common_action_pause else R.string.common_action_play)
    val loading = stringResource(R.string.common_loading)

    WithTooltip(label) {
        FilledIconButton(
            onClick = {
                haptics.performHapticFeedback(if(vm.isPlaying) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                if(vm.isPlaying) vm.pause() else vm.play()
            },
            modifier = modifier.semantics {
                contentDescription = label
                if(vm.isBuffering) stateDescription = loading
            },
            shape = RoundedCornerShape(corner - 10.dp * (press?.value ?: 0f)),
            interactionSource = interaction
        ) {
            val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
            val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()

            AnimatedContent(
                vm.isBuffering,
                transitionSpec = {
                    fadeIn(effects) + scaleIn(spatial, initialScale = 0.6f) togetherWith
                            fadeOut(effects) + scaleOut(spatial, targetScale = 0.6f)
                },
                contentAlignment = Alignment.Center,
                label = "play loading"
            ) { buffering ->
                if(buffering) LoadingIndicator(Modifier.playIconSize(1.6f), color = LocalContentColor.current)
                else PlayPauseGlyph(vm.isPlaying, Modifier.playIconSize())
            }
        }
    }
}

/** The two halves of the play triangle, which morph into the two pause bars. */
@Composable
internal fun PlayPauseGlyph(playing: Boolean, modifier: Modifier) {
    val morph = animateFloatAsState(
        if(playing) 1f else 0f,
        MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "play pause"
    )
    val color = LocalContentColor.current

    Canvas(modifier) {
        val unit = size.minDimension / 24f
        val t = morph.value.coerceIn(-0.1f, 1.1f)
        fun mix(play: Float, pause: Float) = (play + (pause - play) * t) * unit

        val left = Path().apply {
            moveTo(mix(8f, 6f), mix(5f, 5f))
            lineTo(mix(13.5f, 10f), mix(8.5f, 5f))
            lineTo(mix(13.5f, 10f), mix(15.5f, 19f))
            lineTo(mix(8f, 6f), mix(19f, 19f))
            close()
        }
        val right = Path().apply {
            moveTo(mix(13.5f, 14f), mix(8.5f, 5f))
            lineTo(mix(19f, 18f), mix(12f, 5f))
            lineTo(mix(19f, 18f), mix(12f, 19f))
            lineTo(mix(13.5f, 14f), mix(15.5f, 19f))
            close()
        }

        val round = Stroke(width = 2f * unit, join = StrokeJoin.Round)
        for(path in listOf(left, right)) {
            drawPath(path, color)
            drawPath(path, color, style = round)
        }
    }
}

@Composable
internal fun SeekButton(
    vm: MediaPlayerViewModel,
    forward: Boolean,
    interaction: MutableInteractionSource,
    press: State<Float>,
    modifier: Modifier
) {
    val haptics = LocalHapticFeedback.current
    val label = stringResource(seekLabel(forward))

    WithTooltip(label) {
        FilledIconButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                if(forward) vm.seekForward() else vm.seekBack()
            },
            modifier = modifier,
            shape = RoundedCornerShape(36.dp - 16.dp * press.value),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            interactionSource = interaction
        ) {
            Icon(
                vm.seekIcon(forward),
                label,
                Modifier
                    .size(32.dp)
                    .graphicsLayer {
                        translationX = (if(forward) 6.dp else (-6).dp).toPx() * press.value
                    }
            )
        }
    }
}

@Composable
internal fun pressState(interaction: MutableInteractionSource): State<Float> {
    val pressed by interaction.collectIsPressedAsState()
    return animateFloatAsState(
        if(pressed) 1f else 0f,
        MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "press"
    )
}

internal fun Modifier.pressWidth(height: Dp, width: () -> Float) = layout { measurable, constraints ->
    val size = Constraints.fixed(width().dp.roundToPx(), height.roundToPx())
    val placeable = measurable.measure(constraints.constrain(size))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

internal fun Modifier.squareLayout(side: MeasureScope.(Constraints) -> Int) = layout { measurable, constraints ->
    val px = side(constraints)
    val placeable = measurable.measure(Constraints.fixed(px, px))
    layout(px, px) { placeable.place(0, 0) }
}

private fun Modifier.playIconSize(scale: Float = 1f) =
    squareLayout { ((it.maxHeight.toDp() * 0.375f + 4.dp) * scale).roundToPx() }
