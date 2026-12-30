package app.podkast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.podkast.ui.DeepLink
import app.podkast.ui.Main
import app.podkast.ui.navigation.Home
import app.podkast.ui.theme.PodkastTheme

@Composable
fun PodkastApp(
    deepLink: DeepLink?
) {
    PodkastTheme {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Main(deepLink)
        }
    }
}