package app.podkast.ui.route.licenses

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import app.kit.ui.LicenseDetails
import app.kit.ui.LicenseEntry
import app.kit.ui.LicenseGroup
import app.kit.ui.LicenseSearch
import app.kit.ui.LicenseTextScreen
import app.kit.ui.LicensesScreen
import app.kit.ui.openLink
import app.podkast.GITHUB_LINK
import app.podkast.R
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.layout.screenPadding
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.License
import com.mikepenz.aboutlibraries.util.withJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val paragraphBreak = Regex("\\n\\s*\\n")

private var cachedLibraries: Libs? = null

@Composable
private fun loadLibraries(): Libs? {
    val context = LocalContext.current

    val libraries by produceState(cachedLibraries) {
        value = value ?: withContext(Dispatchers.IO) {
            Libs.Builder().withJson(context, R.raw.aboutlibraries).build()
        }.also { cachedLibraries = it }
    }

    return libraries
}

private fun Libs.license(name: String): License? = licenses.firstOrNull { it.name == name }

@Composable
fun LicensesRoute(
    onLicense: (component: String, license: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val libraries = loadLibraries() ?: return

    val components = { count: Int ->
        resources.getQuantityString(R.plurals.licenses_components, count, count)
    }
    val groups = remember(libraries) {
        libraries.libraries
            .flatMap { library ->
                library.licenses.map {
                    it.name to LicenseEntry(library.name, library.artifactVersion.orEmpty())
                }
            }
            .groupBy({ it.first }, { it.second })
            .toSortedMap()
            .map { (license, entries) -> LicenseGroup(license, entries) } +
                LicenseGroup("SIL Open Font License 1.1", listOf(LicenseEntry("Allo", "1.2.4")))
    }

    LicensesScreen(
        title = stringResource(R.string.route_licenses),
        groups = groups,
        onOpen = { group, entry ->
            val license = libraries.license(group.license)

            when {
                entry.name == "Allo" -> openLink(context, "$GITHUB_LINK/blob/main/licenses/Allo-OFL.txt")
                license?.licenseContent.isNullOrBlank() -> license?.url?.let { openLink(context, it) }
                else -> onLicense(entry.name, group.license)
            }
        },
        openIcon = Icons.AutoMirrored.Rounded.OpenInNew.painter(),
        backIcon = Icons.AutoMirrored.Rounded.ArrowBack.painter(),
        backLabel = stringResource(R.string.common_action_back),
        onBack = onBack,
        subtitle = components(libraries.libraries.size + 1),
        contentPadding = screenPadding(),
        search = LicenseSearch(
            label = stringResource(R.string.common_search),
            icon = Icons.Rounded.Search.painter(),
            clearLabel = stringResource(R.string.common_action_clear),
            clearIcon = Icons.Rounded.Close.painter(),
            results = components,
            emptyTitle = stringResource(R.string.route_podcast_search_empty_title)
        ),
        details = LicenseDetails(
            icon = Icons.Rounded.KeyboardArrowDown.painter(),
            readLabel = stringResource(R.string.licenses_read)
        )
    )
}

@Composable
fun LicenseTextRoute(
    component: String,
    license: String,
    onBack: () -> Unit
) {
    val libraries = loadLibraries() ?: return

    LicenseTextScreen(
        title = component,
        paragraphs = remember(libraries, license) {
            libraries.license(license)?.licenseContent.orEmpty().trim().split(paragraphBreak)
        },
        backIcon = Icons.AutoMirrored.Rounded.ArrowBack.painter(),
        backLabel = stringResource(R.string.common_action_back),
        onBack = onBack,
        subtitle = license,
        contentPadding = screenPadding()
    )
}
