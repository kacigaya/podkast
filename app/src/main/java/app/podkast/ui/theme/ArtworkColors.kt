package app.podkast.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance
import app.podkast.ui.helper.LocalSettingsRepository
import kotlin.math.hypot

private fun tone(seed: Color, lightness: Float, maxChroma: Float): Color {
    val lab = seed.convert(ColorSpaces.CieLab)
    val chroma = hypot(lab.green, lab.blue)
    val scale = if(chroma > maxChroma) maxChroma / chroma else 1f

    return Color(lightness, lab.green * scale, lab.blue * scale, 1f, ColorSpaces.CieLab)
        .convert(ColorSpaces.Srgb)
}

fun ColorScheme.isDark() = surface.luminance() < 0.5f

fun artworkScheme(seed: Color, base: ColorScheme): ColorScheme = when(base.isDark()) {
    true -> base.copy(
        primary = tone(seed, 82f, 48f),
        onPrimary = tone(seed, 18f, 40f),
        primaryContainer = tone(seed, 26f, 36f),
        onPrimaryContainer = tone(seed, 94f, 12f),
        secondaryContainer = tone(seed, 36f, 20f),
        onSecondaryContainer = tone(seed, 94f, 12f)
    )

    false -> base.copy(
        primary = tone(seed, 38f, 48f),
        onPrimary = Color.White,
        primaryContainer = tone(seed, 90f, 24f),
        onPrimaryContainer = tone(seed, 12f, 24f),
        secondaryContainer = tone(seed, 80f, 20f),
        onSecondaryContainer = tone(seed, 12f, 24f)
    )
}

/** A podcast has the seed 0 or -1 until its artwork is analyzed. */
fun artworkSeed(seedColor: Int?): Color? = seedColor?.takeUnless { it == 0 || it == -1 }?.let(::Color)

/** The app colors with the accents of an artwork. */
@Composable
fun rememberArtworkScheme(seedColor: Int?): ColorScheme {
    val enabled by LocalSettingsRepository.current.appearance.enableArtworkColors.collectAsState(true)
    val base = MaterialTheme.colorScheme

    return remember(enabled, seedColor, base) {
        artworkSeed(seedColor)?.takeIf { enabled }?.let { artworkScheme(it, base) } ?: base
    }
}

@Composable
fun ColorScheme.animated(): ColorScheme {
    val spec = MaterialTheme.motionScheme.slowEffectsSpec<Color>()

    @Composable
    fun animate(color: Color) = animateColorAsState(color, spec, label = "artwork color").value

    return copy(
        primary = animate(primary),
        onPrimary = animate(onPrimary),
        primaryContainer = animate(primaryContainer),
        onPrimaryContainer = animate(onPrimaryContainer),
        secondaryContainer = animate(secondaryContainer),
        onSecondaryContainer = animate(onSecondaryContainer)
    )
}
