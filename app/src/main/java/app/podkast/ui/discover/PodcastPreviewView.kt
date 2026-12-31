package app.podkast.ui.discover

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatColorReset
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import app.kit.ui.ConfirmDialog
import app.kit.ui.LoadingPane
import app.kit.ui.StatusMessage
import app.podkast.R
import app.podkast.api.db.model.podcast.PodcastModel
import app.podkast.api.model.PodcastPreviewModel
import app.podkast.ui.component.button.BackButton
import app.podkast.ui.component.layout.DoneMessage
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.layout.statusShape
import app.podkast.ui.component.podcast.podcastHeader
import app.podkast.ui.component.podcast.PodcastDetails
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.htmlText
import coil3.compose.AsyncImagePainter
import com.materialkolor.DynamicMaterialExpressiveTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PodcastPreviewView(
    podcast: PodcastPreviewModel,

    onOpenPodcast: (podcast: PodcastModel) -> Unit,
    onBack: () -> Unit
) {
    val db = LocalDatabase.current
    val vm = remember { PodcastPreviewViewModel(db, podcast) }

    val expandedFab by remember { derivedStateOf { vm.listState.firstVisibleItemScrollOffset < 100 } }

    LaunchedEffect(vm.duplicate) {
        if(vm.duplicate == null) return@LaunchedEffect

        onBack()
        onOpenPodcast(vm.duplicate!!)
    }

    DynamicMaterialExpressiveTheme(
        seedColor = vm.seedColor ?: MaterialTheme.colorScheme.primary,
        animate = true
    ) {
        Surface(
            Modifier.fillMaxSize()
        ) {
            AnimatedContent(
                targetState = vm.state
            ) { state ->
                when(state) {
                    is PodcastPreviewState.Idle -> {
                        Scaffold(
                            topBar = {
                                TopAppBar(
                                    navigationIcon = {
                                        BackButton(
                                            icon = Icons.Rounded.Close
                                        ) {
                                            onBack()
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = Color.Transparent,
                                        scrolledContainerColor = Color.Transparent
                                    ),
                                    title = { }
                                )
                            },
                            floatingActionButton = {
                                LargeExtendedFloatingActionButton(
                                    expanded = expandedFab,
                                    icon = {
                                        Icon(
                                            modifier = Modifier.size(FloatingActionButtonDefaults.LargeIconSize),
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.common_action_add)
                                        )
                                    },
                                    text = {
                                        Text(stringResource(R.string.common_action_add))
                                    },
                                    onClick = {
                                        vm.add()
                                    }
                                )
                            }
                        ) { inset ->
                            LazyColumn(
                                state = vm.listState,
                                overscrollEffect = null
                            ) {
                                podcastHeader(
                                    imageUrl = podcast.imageUrl,
                                    title = podcast.title,
                                    author = podcast.author,
                                    onImageState = { state ->
                                        if(state is AsyncImagePainter.State.Success) {
                                            vm.extractSeedColor(state)
                                        }
                                    }
                                )

                                item {
                                    Column(
                                        Modifier.padding(16.dp).padding(bottom = inset.calculateBottomPadding()),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        SelectionContainer { Text(htmlText(podcast.description)) }

                                        PodcastDetails(
                                            link = podcast.link,
                                            feedUrl = podcast.fetchUrl,
                                            languageCode = podcast.languageCode
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is PodcastPreviewState.Loading -> {
                        LoadingPane(stringResource(R.string.common_loading), Modifier.fillMaxSize())
                    }

                    is PodcastPreviewState.Done -> {
                        DoneMessage {
                            onBack()
                            onOpenPodcast(state.podcast)
                        }
                    }

                    is PodcastPreviewState.Error -> {
                        StatusMessage(
                            modifier = Modifier.fillMaxSize(),
                            title = stringResource(R.string.layout_error_title),
                            body = state.reason,
                            icon = Icons.Rounded.NewReleases.painter(),
                            iconShape = statusShape,
                            animateIcon = true
                        )
                    }
                }

            }
        }
    }

    if(vm.showIgnoreSeedColorDialog) ConfirmDialog(
        title = stringResource(R.string.dialog_artwork_not_analyzed_yet_title),
        text = stringResource(R.string.dialog_artwork_not_analyzed_yet_text),
        confirmLabel = stringResource(R.string.common_action_continue),
        cancelLabel = stringResource(R.string.common_action_wait),
        icon = Icons.Rounded.FormatColorReset.painter(),
        destructive = false,
        onConfirm = {
            vm.showIgnoreSeedColorDialog = false
            vm.add(true)
        },
        onDismiss = { vm.showIgnoreSeedColorDialog = false }
    )
}
