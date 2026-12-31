package app.podkast.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontWeight
import app.kit.theme.KitTheme
import app.kit.theme.SystemBarIcons
import app.kit.theme.ThemeMode
import app.podkast.ui.helper.LocalSettingsRepository

@Composable
fun PodkastTheme(
    savedThemeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val appearance = LocalSettingsRepository.current.appearance
    val themeMode by appearance.themeMode.collectAsState(savedThemeMode)
    val dynamicColor by appearance.enableDynamicColors.collectAsState(true)

    SystemBarIcons(themeMode)
    KitTheme(
        brand = PodkastBrand,
        themeMode = themeMode,
        dynamicColor = dynamicColor
    ) {
        val base = MaterialTheme.typography
        val typography = remember(base) {
            base.copy(
                titleLargeEmphasized = base.titleLargeEmphasized.copy(fontWeight = FontWeight.Bold),
                titleMediumEmphasized = base.titleMediumEmphasized.copy(fontWeight = FontWeight.SemiBold),
                titleSmallEmphasized = base.titleSmallEmphasized.copy(fontWeight = FontWeight.Bold)
            )
        }

        MaterialTheme(typography = typography, content = content)
    }
}
