package app.podkast.ui.component.podcast

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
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

/** Follows the cover of [podcastHeader], so that the top bar above it stays readable. */
class PodcastHeaderState(list: LazyListState) {
    var list by mutableStateOf(list)
    internal var loaded by mutableStateOf(false)
    internal var end by mutableFloatStateOf(Float.MAX_VALUE)

    internal val scrolled: Float
        get() = if(list.firstVisibleItemIndex == 0) list.firstVisibleItemScrollOffset.toFloat() else end

    private val passed by derivedStateOf { scrolled >= end }

    /** True while the top bar is above a loaded cover, which has a dark shade there. */
    val onCover: Boolean get() = loaded && !passed

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun topBarColors(): TopAppBarColors {
        val page = MaterialTheme.colorScheme.surface
        val container by animateColorAsState(if(passed) page else page.copy(alpha = 0f), label = "top bar")
        val content = if(onCover) Color.White else MaterialTheme.colorScheme.onSurface

        return TopAppBarDefaults.topAppBarColors(
            containerColor = container,
            scrolledContainerColor = container,
            navigationIconContentColor = content,
            actionIconContentColor = content
        )
    }
}

private val coverShade = Brush.verticalGradient(
    0f to Color.Black.copy(alpha = 0.7f),
    0.4f to Color.Black.copy(alpha = 0.52f),
    1f to Color.Transparent
)
private val sheetShade = Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f)))

/** The cover over the full width, with the title on a sheet that rises over it. The cover moves at half speed. */
fun LazyListScope.podcastHeader(
    state: PodcastHeaderState,
    imageUrl: String,
    title: String,
    author: String,
    onImageState: (AsyncImagePainter.State) -> Unit,
    content: @Composable ColumnScope.() -> Unit = { }
) {
    item(
        key = "HEADER"
    ) {
        val density = LocalDensity.current
        val window = with(density) { LocalWindowInfo.current.containerSize.height.toDp() }
        val coverHeight = (window * COVER_SHARE).coerceAtLeast(200.dp)
        val sheetTop = coverHeight - SheetCorner

        SideEffect { state.end = with(density) { (sheetTop - 56.dp).toPx() } }

        Box {
            Cover(
                imageUrl,
                Modifier.fillMaxWidth().height(coverHeight).graphicsLayer { translationY = state.scrolled / 2f },
                RectangleShape,
                onState = {
                    state.loaded = it is AsyncImagePainter.State.Success
                    onImageState(it)
                }
            )

            if(state.loaded) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .graphicsLayer { translationY = state.scrolled }
                        .background(coverShade)
                )
                Box(
                    Modifier
                        .padding(top = sheetTop - 24.dp)
                        .fillMaxWidth()
                        .height(24.dp + SheetCorner)
                        .background(sheetShade)
                )
            }

            Surface(
                Modifier.fillMaxWidth().padding(top = sheetTop),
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
