package app.podkast.ui.component.podcast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kit.ui.openLink
import app.podkast.R
import app.podkast.ui.component.common.Cover
import app.podkast.ui.component.common.DetailsList
import app.podkast.ui.component.common.DetailsListItemModel
import app.podkast.ui.helper.formatFileSize
import coil3.compose.AsyncImagePainter

private const val COVER_SHARE = 0.38f
private val SheetCorner = 32.dp

/** The cover over the full width, with the title on a sheet that covers its lower edge. */
fun LazyListScope.podcastHeader(
    imageUrl: String,
    title: String,
    author: String,
    onImageState: (AsyncImagePainter.State) -> Unit,
    content: @Composable ColumnScope.() -> Unit = { }
) {
    item(
        key = "HEADER"
    ) {
        val window = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
        val coverHeight = (window * COVER_SHARE).coerceAtLeast(200.dp)

        Box {
            Cover(
                imageUrl,
                Modifier.fillMaxWidth().height(coverHeight),
                RectangleShape,
                onImageState
            )

            Surface(
                Modifier.fillMaxWidth().padding(top = coverHeight - SheetCorner),
                shape = RoundedCornerShape(topStart = SheetCorner, topEnd = SheetCorner)
            ) {
                Column(
                    Modifier.padding(top = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SelectionContainer {
                        Text(
                            title,
                            Modifier.padding(horizontal = 24.dp).semantics { heading() },
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.headlineLargeEmphasized
                        )
                    }

                    Text(
                        author,
                        Modifier.padding(horizontal = 24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    content()
                }
            }
        }
    }
}

@Composable
fun PodcastDetails(
    link: String,
    feedUrl: String,
    languageCode: String,
    fileSize: Long? = null
) {
    val context = LocalContext.current

    DetailsList(
        items = listOfNotNull(
            DetailsListItemModel(
                icon = Icons.Rounded.Link,
                label = R.string.common_source,
                value = link,
                onClick = {
                    openLink(context, link)
                }
            ),
            DetailsListItemModel(
                icon = Icons.Rounded.RssFeed,
                label = R.string.common_rss_feed,
                value = feedUrl
            ),
            DetailsListItemModel(
                icon = Icons.Rounded.Language,
                label = R.string.common_language_code,
                value = languageCode
            ),
            fileSize?.let {
                DetailsListItemModel(
                    icon = Icons.Rounded.DataUsage,
                    label = R.string.common_data_usage_per_update,
                    value = formatFileSize(it)
                )
            }
        )
    )
}
