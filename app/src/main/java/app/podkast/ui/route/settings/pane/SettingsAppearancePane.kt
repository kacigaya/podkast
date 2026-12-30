package app.podkast.ui.route.settings.pane

import android.annotation.SuppressLint
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AppRegistration
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.kit.theme.ThemeMode
import app.kit.theme.setAppNightMode
import app.kit.ui.DynamicColorRow
import app.kit.ui.LanguageRow
import app.kit.ui.SettingsGroup
import app.kit.ui.SettingsRow
import app.kit.ui.ThemePicker
import app.kit.ui.appLanguageAvailable
import app.kit.ui.dynamicColorAvailable
import app.podkast.R
import app.podkast.ui.component.layout.PodkastScreen
import app.podkast.ui.component.layout.painter
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.route.settings.SettingsPaneKey
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@SuppressLint("ParcelCreator")
@Serializable
class SettingsAppearanceKey : SettingsPaneKey()

@Composable
fun SettingsAppearancePane(
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val appearance = LocalSettingsRepository.current.appearance

    val themeMode by appearance.themeMode.collectAsState(ThemeMode.System)
    val dynamicColors by appearance.enableDynamicColors.collectAsState(true)
    val artworkColors by appearance.enableArtworkColors.collectAsState(true)
    val alternativeBranding by appearance.useAlternativeBranding.collectAsState(false)

    PodkastScreen(
        title = stringResource(R.string.route_settings_appearance),
        onBack = onBack
    ) {
        item {
            val count = 2 + (if(dynamicColorAvailable) 1 else 0) + (if(appLanguageAvailable) 1 else 0)

            SettingsGroup {
                ThemePicker(
                    themeMode = themeMode,
                    onThemeModeChange = {
                        setAppNightMode(context, it)
                        scope.launch { appearance.setThemeMode(it) }
                    },
                    title = stringResource(R.string.route_settings_appearance_theme),
                    label = {
                        stringResource(
                            when(it) {
                                ThemeMode.System -> R.string.route_settings_appearance_theme_system
                                ThemeMode.Light -> R.string.route_settings_appearance_theme_light
                                ThemeMode.Dark -> R.string.route_settings_appearance_theme_dark
                            }
                        )
                    },
                    index = 0,
                    count = count
                )

                DynamicColorRow(
                    checked = dynamicColors,
                    onCheckedChange = { scope.launch { appearance.setEnableDynamicColors(it) } },
                    title = stringResource(R.string.route_settings_appearance_dynamic_colors),
                    summary = stringResource(R.string.route_settings_appearance_dynamic_colors_description),
                    icon = Icons.Rounded.Palette.painter(),
                    index = 1,
                    count = count
                )

                SettingsRow(
                    title = stringResource(R.string.route_settings_appearance_enable_artwork_colors),
                    summary = stringResource(R.string.route_settings_appearance_enable_artwork_colors_description),
                    icon = Icons.Rounded.Colorize.painter(),
                    checked = artworkColors,
                    onCheckedChange = { scope.launch { appearance.setEnableArtworkColors(it) } },
                    index = if(dynamicColorAvailable) 2 else 1,
                    count = count
                )

                LanguageRow(
                    title = stringResource(R.string.route_settings_appearance_language),
                    summary = { language, setForApp ->
                        if(setForApp) language
                        else stringResource(R.string.route_settings_appearance_language_system, language)
                    },
                    icon = Icons.Rounded.Translate.painter(),
                    openIcon = Icons.AutoMirrored.Rounded.OpenInNew.painter(),
                    index = count - 1,
                    count = count
                )
            }
        }

        item {
            SettingsGroup {
                SettingsRow(
                    title = stringResource(R.string.route_settings_appearance_use_alternative_branding),
                    summary = stringResource(R.string.route_settings_appearance_use_alternative_branding_description),
                    icon = Icons.Rounded.AppRegistration.painter(),
                    checked = alternativeBranding,
                    onCheckedChange = { scope.launch { appearance.setUseAlternativeBranding(context, it) } }
                )
            }
        }
    }
}
