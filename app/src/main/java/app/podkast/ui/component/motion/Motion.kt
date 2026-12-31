package app.podkast.ui.component.motion

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.kit.theme.KitEasing
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first

private const val PAGE_MILLIS = 400
private val pageSlide = tween<IntOffset>(PAGE_MILLIS, easing = KitEasing.EmphasizedDecelerate)
private val pageStep = tween<Float>(PAGE_MILLIS, easing = KitEasing.EmphasizedDecelerate)

/** A new page slides over the old page, which steps back. */
internal val overEnter = slideInHorizontally(pageSlide) { it }
internal val overExit = slideOutHorizontally(pageSlide) { it }
internal val underEnter = slideInHorizontally(pageSlide) { -it / 8 } + scaleIn(pageStep, 0.94f) + fadeIn(pageStep, 0.6f)
internal val underExit = slideOutHorizontally(pageSlide) { -it / 8 } + scaleOut(pageStep, 0.94f) + fadeOut(pageStep, 0.6f)

/** Moves a page back while the [player] or a [sheet] opens above it. Both go from 0 to 1. */
internal fun Modifier.stepBack(player: () -> Float, sheet: () -> Float) = graphicsLayer {
    val behind = maxOf(player(), sheet())
    scaleX = 1f - 0.08f * player() - 0.05f * sheet()
    scaleY = scaleX
    shape = RoundedCornerShape(36.dp * behind)
    clip = behind > 0f
}.drawWithContent {
    drawContent()
    drawRect(Color.Black, alpha = 0.35f * player())
}

/** Fades a cover that stands behind another cover into the [color] of the page. */
internal fun Modifier.haze(shape: Shape, color: Color, amount: () -> Float) = drawWithContent {
    drawContent()
    drawOutline(shape.createOutline(size, layoutDirection, this), color, alpha = amount())
}

/** Waits while system animations are off. Returns true if it waited. */
internal suspend fun awaitMotion(): Boolean {
    val scale = currentCoroutineContext()[MotionDurationScale] ?: return false
    if(scale.scaleFactor > 0f) return false

    snapshotFlow { scale.scaleFactor }.first { it > 0f }
    return true
}

@Composable
internal fun popScale(key: Any?): State<Float> {
    val scale = remember { Animatable(1f) }
    var first by remember { mutableStateOf(true) }
    val spring = MaterialTheme.motionScheme.fastSpatialSpec<Float>()

    LaunchedEffect(key) {
        if(first) {
            first = false
        } else {
            scale.snapTo(0.72f)
            scale.animateTo(1f, spring)
        }
    }

    return scale.asState()
}

/** Gives a haptic tick when a drag crosses the point where a release commits it. */
@Composable
internal fun Modifier.thresholdHaptics(past: () -> Boolean): Modifier {
    val haptics = LocalHapticFeedback.current
    val view = LocalView.current
    val crossed by rememberUpdatedState(past)

    return pointerInput(haptics, view) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
            var last = crossed()

            while(true) {
                val event = awaitPointerEvent(PointerEventPass.Final)
                if(event.changes.none { it.pressed }) break

                val now = crossed()
                if(now && !last) haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                if(!now && last && Build.VERSION.SDK_INT >= 34)
                    view.performHapticFeedback(HapticFeedbackConstants.GESTURE_THRESHOLD_DEACTIVATE)
                last = now
            }
        }
    }
}

internal fun Modifier.fadeEdges(height: Dp = 24.dp) =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()

            val edge = (height.toPx() / size.height).coerceIn(0f, 0.5f)
            drawRect(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    edge to Color.Black,
                    1f - edge to Color.Black,
                    1f to Color.Transparent
                ),
                blendMode = BlendMode.DstIn
            )
        }
