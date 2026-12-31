package app.podkast.ui.player

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

internal fun DrawScope.drawProgressLine(
    start: Float,
    end: Float,
    center: Float,
    fraction: Float,
    stroke: Float,
    gap: Float,
    wave: Float,
    phase: Float,
    dot: Float,
    color: Color,
    trackColor: Color,
    sweep: Float,
    sweepAlpha: Float
) {
    val x = start + (end - start) * fraction.coerceIn(0f, 1f)
    if(end > x + gap) drawLine(trackColor, Offset(x + gap, center), Offset(end, center), stroke, StrokeCap.Round)

    val band = 56.dp.toPx()
    val room = end - x - gap - band
    if(sweepAlpha > 0f && room > 0f) {
        val left = x + gap + sweep * room
        drawRoundRect(
            Brush.horizontalGradient(listOf(Color.Transparent, color, Color.Transparent), left, left + band),
            Offset(left, center - stroke / 2),
            Size(band, stroke),
            CornerRadius(stroke / 2),
            alpha = 0.9f * sweepAlpha
        )
    }

    if(dot > 0f) drawCircle(color, dot, Offset(end, center))
    if(x <= start) {
        drawCircle(color, stroke / 2, Offset(start, center))
        return
    }

    val wavelength = 36.dp.toPx()
    val path = Path()
    var px = start
    while(true) {
        val taper = minOf(1f, (px - start) / (wavelength / 2), (x - px) / (wavelength / 2))
        val py = center + wave * taper * sin(((px - start) / wavelength - phase) * 2f * PI.toFloat())
        if(px == start) path.moveTo(px, py) else path.lineTo(px, py)
        if(px >= x) break
        px = minOf(px + 2f, x)
    }

    drawPath(path, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** The last position that was on the screen, so the line can drain from it when the episode changes. */
internal class HeardPosition {
    var id = ""
    var position = 0L
    var fraction = 0f
}
