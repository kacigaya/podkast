package app.podkast.ui.component.podcast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kit.ui.openLink
import app.podkast.R
import app.podkast.ui.component.common.DetailsList
import app.podkast.ui.component.common.DetailsListItemModel
import app.podkast.ui.component.common.ExpandableText
import app.podkast.ui.component.common.ShimmerAsyncImage
import app.podkast.ui.helper.formatFileSize
import coil3.compose.AsyncImagePainter
import dev.chrisbanes.haze.hazeEffect

val BackdropSize = 200.dp

@Composable
fun Backdrop(
    imageUrl: String?,
    height: Dp
) {
    ShimmerAsyncImage(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .hazeEffect(),

        model = imageUrl,
        contentDescription = null,

        contentScale = ContentScale.Crop
    )
}

@Composable
fun BackdropArtwork(
    imageUrl: String?,
    height: Dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    onState: ((AsyncImagePainter.State) -> Unit)? = null
) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        backgroundColor
                    )
                )
            )
    ) {
        ShimmerAsyncImage(
            modifier = Modifier
                .align(Alignment.Center)
                .size(128.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(16.dp),
                    clip = true
                ),

            model = imageUrl,
            contentDescription = null,

            onState = onState,

            contentScale = ContentScale.Crop
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun LazyListScope.podcastHeader(
    imageUrl: String,
    title: String,
    author: String,
    backdropHeight: Dp,
    onImageState: (AsyncImagePainter.State) -> Unit
) {
    item(
        key = "BACKDROP"
    ) {
        BackdropArtwork(
            imageUrl = imageUrl,
            height = backdropHeight,
            onState = onImageState
        )
    }

    item(
        key = "HEADING"
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column {
                Spacer(Modifier.height(16.dp))

                SelectionContainer(
                    Modifier
                        .padding(start = 16.dp, end = 16.dp)
                ) {
                    Column {
                        ExpandableText(
                            text = title,
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = 24.sp,
                                maxFontSize = 40.sp
                            ),
                            minAutoSize = 24.sp,
                            maxLines = 3,
                            style = MaterialTheme.typography.displayMediumEmphasized.copy(
                                lineHeight = TextUnit.Unspecified
                            )
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = author,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

fun LazyListScope.podcastInfo(
    description: String,
    link: String,
    feedUrl: String,
    languageCode: String,
    fileSize: Long? = null
) {
    item(
        key = "INFO"
    ) {
        val context = LocalContext.current

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .animateItem(),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(
                Modifier.padding(16.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp)),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    SelectionContainer {
                        Text(
                            modifier = Modifier
                                .padding(16.dp),
                            text = AnnotatedString.fromHtml(
                                htmlString = description
                                    .replace("\n", "<br>")
                            )
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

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
        }
    }
}
