package app.podkast.ui.route.about

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ForkRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Update
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import app.kit.ui.AboutDeveloperRow
import app.kit.ui.AboutLinkRow
import app.kit.ui.AboutMenu
import app.kit.ui.AboutMenuItem
import app.kit.ui.AboutScreen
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
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.layout.screenPadding

private val links = ProjectLinks(GITHUB_LINK, BuildConfig.VERSION_NAME)

@Composable
fun AboutRoute(
    onLicenses: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val updates = (context.applicationContext as App).updates
    val open = Icons.AutoMirrored.Rounded.OpenInNew.painter()

    AboutScreen(
        title = stringResource(R.string.route_settings_about),
        appName = stringResource(R.string.app_name),
        version = stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
        backIcon = Icons.AutoMirrored.Rounded.ArrowBack.painter(),
        backLabel = stringResource(R.string.common_action_back),
        onBack = onBack,
        action = {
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
        },
        contentPadding = screenPadding(),
        appIcon = painterResource(R.drawable.ic_notification_icon)
    ) {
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
