package app.podkast.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.api.db.model.episode.PodcastPlayStateBundle
import app.podkast.ui.component.common.Cover
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.component.motion.haze
import app.podkast.ui.helper.formatPlayState
import app.podkast.ui.theme.rememberArtworkScheme
import kotlinx.coroutines.launch
import kotlin.math.pow

private val DeckCover = 216.dp
private val DeckGap = 20.dp
private const val DECK_SHRINK = 0.82f

/** The started episodes as a deck of covers. The next two stand behind the cover in front, and a swipe moves on. */
@Composable
fun ContinuePlayingDeck(
    episodes: LazyPagingItems<PodcastPlayStateBundle>,
    onClickEpisode: (PodcastEpisodeModel) -> Unit
) {
    if(episodes.itemCount == 0) return

    val scope = rememberCoroutineScope()
    val pager = rememberPagerState { episodes.itemCount }
    val page = MaterialTheme.colorScheme.surface
    val shape = MaterialTheme.shapes.extraLarge

    Column {
        BoxWithConstraints {
            val rest = (maxWidth - DeckCover - 16.dp).coerceAtLeast(0.dp)
            val step = ((rest - 16.dp) / 2).coerceIn(0.dp, 96.dp)

            HorizontalPager(
                state = pager,
                contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = rest, bottom = 24.dp),
                pageSize = PageSize.Fixed(DeckCover),
                beyondViewportPageCount = 2,
                pageSpacing = DeckGap,
                key = episodes.itemKey { it.episode.id }
            ) { index ->
                val episode = episodes[index]?.episode ?: return@HorizontalPager
                val behind = { (index - pager.currentPage - pager.currentPageOffsetFraction).coerceAtLeast(0f) }

                Cover(
                    episode.imageUrl,
                    Modifier
                        .zIndex(-index.toFloat())
                        .size(DeckCover)
                        .graphicsLayer {
                            val scale = DECK_SHRINK.pow(behind())
                            scaleX = scale
                            scaleY = scale
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            translationX = step.toPx() * behind() + size.width * (1f - scale) -
                                    (size.width + DeckGap.toPx()) * behind()
                            alpha = (3f - behind()).coerceIn(0f, 1f)
                        }
                        .haze(shape, page) { (0.24f * behind()).coerceAtMost(0.7f) }
                        .semantics { contentDescription = "${episode.title}, ${episode.podcastTitle}" }
                        .clickable(interactionSource = null, indication = null, role = Role.Button) {
                            if(index == pager.currentPage) onClickEpisode(episode)
                            else scope.launch { pager.animateScrollToPage(index) }
                        },
                    shape = shape,
                    elevation = 12.dp,
                    seedColor = episode.imageSeedColor
                )
            }
        }

        AnimatedContent(
            episodes[pager.currentPage.coerceAtMost(episodes.itemCount - 1)]?.toPodcastEpisodeBundle(),
            contentKey = { it?.episode?.id },
            label = "deck episode"
        ) { if(it != null) DeckEpisode(it) }
    }
}

@Composable
private fun DeckEpisode(
    bundle: PodcastEpisodeBundle
) = MaterialTheme(colorScheme = rememberArtworkScheme(bundle.episode.imageSeedColor)) {
    val context = LocalContext.current
    val vm = viewModel<MediaPlayerViewModel>()
    val colors = MaterialTheme.colorScheme

    val episode = bundle.episode
    val isPlaying = vm.isPlaying(episode.id)
    val wave by animateFloatAsState(
        if(isPlaying) 1f else 0f,
        MaterialTheme.motionScheme.slowEffectsSpec(),
        label = "wave height"
    )

    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Text(
            episode.title,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.headlineSmallEmphasized
        )
        Text(
            episode.podcastTitle,
            Modifier.padding(bottom = 16.dp),
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledIconToggleButton(
                checked = isPlaying,
                onCheckedChange = { vm.toggle(context, bundle) },
                shapes = IconButtonDefaults.toggleableShapes(),
                modifier = Modifier.size(88.dp, 56.dp),
                colors = IconButtonDefaults.filledIconToggleButtonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    checkedContainerColor = colors.primary,
                    checkedContentColor = colors.onPrimary
                )
            ) {
                Icon(
                    if(isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    stringResource(if(isPlaying) R.string.common_action_pause else R.string.common_action_play),
                    Modifier.size(28.dp)
                )
            }

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearWavyProgressIndicator(
                    progress = {
                        (bundle.playState?.state ?: 0) / episode.duration.coerceAtLeast(1).toFloat()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    trackColor = colors.onSurface.copy(alpha = 0.22f),
                    amplitude = { wave }
                )
                Text(
                    formatPlayState(context, bundle),
                    style = MaterialTheme.typography.labelLargeEmphasized
                )
            }
        }
    }
}
