package app.podkast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.kit.theme.ThemeMode
import app.podkast.BuildConfig
import app.podkast.ui.DeepLink
import app.podkast.ui.Main
import app.podkast.ui.route.about.UpdateOffer
import app.podkast.ui.theme.PodkastTheme

@Composable
fun PodkastApp(
    deepLink: DeepLink?,
    savedThemeMode: ThemeMode
) {
    PodkastTheme(savedThemeMode) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Main(deepLink)
        }

        if(!BuildConfig.DEBUG) UpdateOffer()
    }
}
