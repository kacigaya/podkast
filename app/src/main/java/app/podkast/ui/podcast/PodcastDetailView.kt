package app.podkast.ui.podcast

import androidx.activity.compose.LocalActivity
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileDownloadOff
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import app.kit.ui.ConfirmDialog
import app.kit.ui.RefreshBox
import app.kit.ui.RefreshButton
import app.podkast.AppActivity
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.api.db.model.podcast.PodcastModel
import app.podkast.ui.component.button.BackButton
import app.podkast.ui.component.button.BubbleButton
import app.podkast.ui.component.button.ButtonLabelWithIconInset
import app.podkast.ui.component.common.PodkastSnackbarHost
import app.podkast.ui.component.content.ContentFavoriteButton
import app.podkast.ui.component.content.ContentSaveToListButton
import app.podkast.ui.component.layout.FloatingMediaPlayerSpacer
import app.podkast.ui.component.layout.LocalFloatingMediaPlayerHeight
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.podcast.Backdrop
import app.podkast.ui.component.podcast.BackdropSize
import app.podkast.ui.component.podcast.podcastHeader
import app.podkast.ui.component.podcast.podcastInfo
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.player.FloatingMediaPlayerBreakpoint
import coil3.compose.AsyncImagePainter
import com.materialkolor.ktx.harmonizeWithPrimary
import kotlinx.coroutines.launch

enum class Destinations(
    val index: Int,
    @StringRes val label: Int,
    val icon: ImageVector
) {
    EPISODES(0, R.string.common_episodes, Icons.AutoMirrored.Filled.QueueMusic),
    INFO(1, R.string.common_info, Icons.Default.Info)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PodcastDetailView(
    podcast: PodcastModel,
    onBack: () -> Unit,
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit
) {
    val scope = rememberCoroutineScope()

    val db = LocalDatabase.current
    val activity = LocalActivity.current as AppActivity

    val vm = viewModel(key = podcast.origin) {
        PodcastDetailViewModel(db, podcast)
    }

    val subscription = vm.subscription.collectAsState(null)
    val episodePager = vm.episodePager.collectAsLazyPagingItems()

    val isSubscribed = subscription.value != null
    val enableNotifications = subscription.value?.enableNotifications == true
    val enableAutoDownload = subscription.value?.enableAutoDownload == true

    val isAtTop by remember {
        derivedStateOf { vm.lazyListState.firstVisibleItemIndex == 0 }
    }

    val showScrollUpButton by remember {
        derivedStateOf { vm.lazyListState.firstVisibleItemIndex > 7 && vm.selectedDestination == Destinations.EPISODES }
    }

    RefreshBox(
        refreshing = vm.isRefreshing,
        onRefresh = { vm.updatePodcast(activity, podcast) }
    ) {
        BoxWithConstraints {
            Scaffold(
                snackbarHost = {
                    PodkastSnackbarHost(vm.snackbarHostState)
                },
                topBar = {
                    TopAppBar(
                        navigationIcon = {
                            BackButton {
                                onBack()
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            scrolledContainerColor = Color.Transparent
                        ),
                        title = { },
                        actions = {
                            RefreshButton(
                                refreshing = vm.isRefreshing,
                                onRefresh = { vm.updatePodcast(activity, podcast) },
                                icon = Icons.Rounded.Refresh.painter(),
                                label = stringResource(R.string.common_action_refresh)
                            )

                            BubbleButton(
                                icon = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.route_podcast_settings),
                                onClick = {
                                    vm.showSettingsBottomSheet.value = true
                                }
                            )
                        }
                    )
                },
                floatingActionButton = {
                    AnimatedVisibility(
                        visible = showScrollUpButton,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        FloatingActionButton(
                            modifier = Modifier.padding(
                                bottom = if(maxWidth <= FloatingMediaPlayerBreakpoint)
                                    LocalFloatingMediaPlayerHeight.current
                                else
                                    0.dp
                            ),
                            onClick = {
                                scope.launch {
                                    vm.lazyListState.animateScrollToItem(0)
                                }
                            }
                        ) {
                            Icon(
                                Icons.Rounded.KeyboardArrowUp,
                                stringResource(R.string.common_action_scroll_to_top)
                            )
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) { inset ->
                Box {
                    if(isAtTop) {
                        Backdrop(
                            imageUrl = podcast.imageUrl,
                            height = inset.calculateTopPadding() + BackdropSize
                        )
                    }

                    LazyColumn(
                        state = if(episodePager.itemCount != 0)
                            vm.lazyListState
                        else
                            rememberLazyListState()
                    ) {
                        podcastHeader(
                            imageUrl = podcast.imageUrl,
                            title = podcast.fetchTitle(),
                            author = podcast.author,
                            backdropHeight = inset.calculateTopPadding() + BackdropSize,
                            onImageState = {
                                // attempt to recalculate image seed color when = 0
                                if(podcast.imageSeedColor == 0 && it is AsyncImagePainter.State.Success) {
                                    vm.updateImageSeedColor(activity, it.result.image)
                                }
                            }
                        )

                        item(
                            key = "BUTTON_ROW"
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Row(
                                    Modifier.horizontalScroll(rememberScrollState()),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Spacer(Modifier.width(16.dp))

                                    ToggleButton(
                                        checked = isSubscribed,
                                        onCheckedChange = {
                                            if(!isSubscribed) {
                                                vm.subscribe()
                                            } else {
                                                vm.unsubscribe()
                                            }
                                        },

                                        colors = ToggleButtonDefaults.colors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        AnimatedContent(isSubscribed) { isSubscribed ->
                                            ButtonLabelWithIconInset(
                                                icon = when(isSubscribed) {
                                                    true -> Icons.Rounded.Favorite
                                                    false -> Icons.Rounded.FavoriteBorder
                                                },
                                                label = when(isSubscribed) {
                                                    true -> stringResource(R.string.common_action_unsubscribe)
                                                    false -> stringResource(R.string.common_action_subscribe)
                                                }
                                            )
                                        }
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    AnimatedVisibility(
                                        visible = isSubscribed,
                                        enter = fadeIn() + expandHorizontally(),
                                        exit = fadeOut() + shrinkHorizontally()
                                    ) {
                                        Row {
                                            SubscriptionToggle(
                                                checked = enableNotifications,
                                                onToggle = { if(enableNotifications) vm.disableNotifications() else vm.enableNotifications() },
                                                checkedIcon = Icons.Rounded.NotificationsActive,
                                                uncheckedIcon = Icons.Rounded.NotificationsNone,
                                                checkedLabel = R.string.common_downloading,
                                                uncheckedLabel = R.string.common_action_download
                                            )

                                            SubscriptionToggle(
                                                checked = enableAutoDownload,
                                                onToggle = { if(enableAutoDownload) vm.disableAutoDownload() else vm.enableAutoDownload() },
                                                checkedIcon = Icons.Rounded.FileDownloadOff,
                                                uncheckedIcon = Icons.Rounded.FileDownload,
                                                checkedLabel = R.string.common_action_disable_auto_download,
                                                uncheckedLabel = R.string.common_action_enable_auto_download
                                            )
                                        }
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    VerticalDivider(
                                        Modifier.height(24.dp)
                                    )

                                    Spacer(Modifier.width(16.dp))

                                    ContentSaveToListButton(
                                        contentId = podcast.origin,
                                        isPodcast = true
                                    )

                                    Spacer(Modifier.width(8.dp))

                                    ContentFavoriteButton(
                                        contentId = podcast.origin,
                                        isPodcast = true
                                    )

                                    Spacer(Modifier.width(8.dp))

                                    FilledIconButton(
                                        onClick = {
                                            vm.showDeleteDialog.value = true
                                        },
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.harmonizeWithPrimary(
                                                MaterialTheme.colorScheme.errorContainer
                                            ),
                                            contentColor = MaterialTheme.colorScheme.harmonizeWithPrimary(
                                                MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = stringResource(R.string.common_action_delete)
                                        )
                                    }

                                    Spacer(Modifier.width(16.dp))
                                }
                            }
                        }

                        item(
                            key = "SPACER_TAB_ROW"
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Spacer(Modifier.height(16.dp))
                            }
                        }

                        item(
                            key = "TAB_ROW"
                        ) {
                            PrimaryTabRow(
                                selectedTabIndex = vm.selectedDestination.index,
                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Destinations.entries.forEach {
                                    Tab(
                                        selected = vm.selectedDestination == it,
                                        onClick = { vm.selectedDestination = it },
                                        text = {
                                            Text(
                                                text = stringResource(it.label),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = it.icon,
                                                contentDescription = stringResource(it.label)
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        if(vm.selectedDestination == Destinations.INFO) {
                            podcastInfo(
                                description = podcast.description,
                                link = podcast.link,
                                feedUrl = podcast.origin,
                                languageCode = podcast.languageCode,
                                fileSize = podcast.fileSize
                            )
                        } else if(vm.selectedDestination == Destinations.EPISODES) {
                            podcastDetailViewEpisodesDestination(
                                vm = vm,
                                scope = scope,
                                episodePager = episodePager,
                                onClickEpisode = onClickEpisode
                            )
                        }

                        item {
                            FloatingMediaPlayerSpacer()
                        }
                    }
                }
            }
        }
    }

    if(vm.showSettingsBottomSheet.value) PodcastSettingsBottomSheet(
        onDismiss = {
            vm.showSettingsBottomSheet.value = false
        },
        podcast = podcast
    )

    if(vm.showDeleteDialog.value) ConfirmDialog(
        title = stringResource(R.string.common_are_you_sure),
        text = "${stringResource(R.string.dialog_delete_confirmation_text, podcast.fetchTitle())} ${stringResource(R.string.dialog_delete_confirmation_podcast)}",
        confirmLabel = stringResource(R.string.common_action_delete),
        cancelLabel = stringResource(R.string.common_action_abort),
        icon = Icons.Rounded.Delete.painter(),
        onConfirm = {
            vm.showDeleteDialog.value = false
            vm.deletePodcast()
            onBack()
        },
        onDismiss = { vm.showDeleteDialog.value = false }
    )
}

@Composable
private fun SubscriptionToggle(
    checked: Boolean,
    onToggle: () -> Unit,
    checkedIcon: ImageVector,
    uncheckedIcon: ImageVector,
    @StringRes checkedLabel: Int,
    @StringRes uncheckedLabel: Int
) {
    FilledIconToggleButton(
        checked = checked,
        onCheckedChange = { onToggle() },

        colors = IconButtonDefaults.filledIconToggleButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            checkedContainerColor = MaterialTheme.colorScheme.primary,
            checkedContentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        AnimatedContent(checked) {
            Icon(
                imageVector = if(it) checkedIcon else uncheckedIcon,
                contentDescription = stringResource(if(it) checkedLabel else uncheckedLabel)
            )
        }
    }
}
