package app.podkast.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ForkRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kit.theme.Space
import app.kit.ui.AboutDeveloperRow
import app.kit.ui.AboutLinkRow
import app.kit.ui.AboutMenu
import app.kit.ui.AboutMenuItem
import app.kit.ui.AboutWhatsNewButton
import app.kit.ui.ProjectLinks
import app.kit.ui.SettingsGroup
import app.kit.ui.SettingsRow
import app.kit.ui.openLink
import app.podkast.App
import app.podkast.BuildConfig
import app.podkast.DEVELOPER_LINK
import app.podkast.GITHUB_LINK
import app.podkast.PODIUM_LINK
import app.podkast.R
import app.podkast.ui.component.layout.PodkastScreen
import app.podkast.ui.component.layout.painter

private val links = ProjectLinks(GITHUB_LINK, BuildConfig.VERSION_NAME)

@Composable
fun AboutRoute(
    onLicenses: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val updates = (context.applicationContext as App).updates
    val open = Icons.AutoMirrored.Rounded.OpenInNew.painter()

    PodkastScreen(title = stringResource(R.string.route_settings_about), onBack = onBack) {
        item {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Space.S4)
            ) {
                Logo()
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMediumEmphasized)
                Text(
                    stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                    Modifier.padding(bottom = Space.S12),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                AboutWhatsNewButton(
                    label = stringResource(R.string.about_whats_new),
                    openIcon = open,
                    onClick = { openLink(context, links.release) },
                    menu = if(BuildConfig.DEBUG) null else AboutMenu(
                        label = stringResource(R.string.common_more_options),
                        icon = Icons.Rounded.KeyboardArrowDown.painter(),
                        items = listOf(
                            AboutMenuItem(
                                label = stringResource(R.string.update_check_description),
                                icon = Icons.Rounded.Update.painter(),
                                onClick = { updates.check(force = true) }
                            )
                        )
                    )
                )
            }
        }

        item {
            SettingsGroup(title = stringResource(R.string.about_developer)) {
                AboutDeveloperRow(
                    name = "Gaya KACI",
                    summary = "github.com/kacigaya",
                    avatar = painterResource(R.drawable.developer_avatar),
                    openIcon = open,
                    onClick = { openLink(context, DEVELOPER_LINK) }
                )
            }
        }

        item {
            SettingsGroup(title = stringResource(R.string.about_project)) {
                AboutLinkRow(
                    title = stringResource(R.string.about_source_code),
                    summary = "github.com/kacigaya/podkast",
                    openIcon = open,
                    onClick = { openLink(context, links.source) },
                    icon = Icons.Rounded.Code.painter(),
                    index = 0,
                    count = 5
                )

                AboutLinkRow(
                    title = stringResource(R.string.about_issues),
                    summary = stringResource(R.string.about_issues_description),
                    openIcon = open,
                    onClick = { openLink(context, links.issues) },
                    icon = Icons.Rounded.BugReport.painter(),
                    index = 1,
                    count = 5
                )

                AboutLinkRow(
                    title = stringResource(R.string.about_privacy),
                    summary = stringResource(R.string.about_privacy_description),
                    openIcon = open,
                    onClick = { openLink(context, links.privacy) },
                    icon = Icons.Rounded.PrivacyTip.painter(),
                    index = 2,
                    count = 5
                )

                AboutLinkRow(
                    title = "podium",
                    summary = stringResource(R.string.about_podium_description),
                    openIcon = open,
                    onClick = { openLink(context, PODIUM_LINK) },
                    icon = Icons.Rounded.ForkRight.painter(),
                    index = 3,
                    count = 5
                )

                SettingsRow(
                    title = stringResource(R.string.route_licenses),
                    summary = stringResource(R.string.route_licenses_description),
                    icon = Icons.Rounded.Balance.painter(),
                    index = 4,
                    count = 5,
                    onClick = onLicenses
                )
            }
        }
    }
}

/** The logo without a tile. Its own outline casts the shadow, which is not blurred before Android 12. */
@Composable
private fun Logo() = Box(Modifier.padding(vertical = Space.S16)) {
    val logo = painterResource(R.drawable.ic_notification_icon)

    Icon(
        logo,
        null,
        Modifier.size(144.dp).offset(y = 12.dp).blur(12.dp, BlurredEdgeTreatment.Unbounded),
        tint = MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f)
    )
    Icon(logo, null, Modifier.size(144.dp), tint = MaterialTheme.colorScheme.primary)
}
