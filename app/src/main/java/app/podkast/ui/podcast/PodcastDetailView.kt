package app.podkast.ui.podcast

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileDownloadOff
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import app.kit.ui.ActionSheet
import app.kit.ui.ConfirmDialog
import app.kit.ui.RefreshBox
import app.kit.ui.SheetAction
import app.kit.ui.StatusMessage
import app.podkast.AppActivity
import app.podkast.R
import app.podkast.api.db.model.episode.PodcastEpisodeModel
import app.podkast.api.db.model.podcast.PodcastModel
import app.podkast.manager.setFavorite
import app.podkast.ui.component.button.BackButton
import app.podkast.ui.component.button.ButtonLabelWithIconInset
import app.podkast.ui.component.button.TopBarButton
import app.podkast.ui.component.common.ExpandableText
import app.podkast.ui.component.common.PodkastSnackbarHost
import app.podkast.ui.component.common.WithTooltip
import app.podkast.ui.component.common.swipeable.SwipeableItem
import app.podkast.ui.component.common.swipeable.SwipeableItemActionResult
import app.podkast.ui.component.common.swipeable.SwipeableItemActions
import app.podkast.ui.component.content.SaveToListBottomSheet
import app.podkast.ui.component.episode.EpisodeMainButton
import app.podkast.ui.component.layout.FloatingMediaPlayerSpacer
import app.podkast.ui.component.layout.LocalFloatingMediaPlayerHeight
import app.podkast.ui.component.layout.LocalPlayerCoversStatusBar
import app.podkast.ui.component.layout.OverPage
import app.podkast.ui.component.layout.isWideWindow
import app.podkast.ui.component.layout.painter
import app.podkast.ui.component.podcast.PodcastDetails
import app.podkast.ui.component.podcast.PodcastHeaderState
import app.podkast.ui.component.podcast.podcastHeader
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.htmlText
import coil3.compose.AsyncImagePainter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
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

    val subscription by vm.subscription.collectAsState(null)
    val nextEpisode by vm.nextEpisode.collectAsState(null)
    val episodePager = vm.episodePager.collectAsLazyPagingItems()

    val emptyListState = rememberLazyListState()
    val listState = if(episodePager.itemCount != 0) vm.lazyListState else emptyListState
    val header = remember { PodcastHeaderState(listState) }
    SideEffect { header.list = listState }
    val wide = isWideWindow()
    LightStatusIcons(header.onCover && !LocalPlayerCoversStatusBar.current && !wide)

    var showMenu by remember { mutableStateOf(false) }

    val showScrollUpButton by remember {
        derivedStateOf { vm.lazyListState.firstVisibleItemIndex > 7 }
    }

    RefreshBox(
        refreshing = vm.isRefreshing,
        onRefresh = { vm.updatePodcast(activity, podcast) }
    ) {
        Scaffold(
            modifier = if(wide) Modifier.background(MaterialTheme.colorScheme.surface).statusBarsPadding() else Modifier,
            snackbarHost = {
                PodkastSnackbarHost(vm.snackbarHostState)
            },
            topBar = {
                TopAppBar(
                    navigationIcon = { BackButton { onBack() } },
                    colors = header.topBarColors(),
                    title = { },
                    actions = {
                        SubscribeButton(subscription != null) {
                            if(it) vm.subscribe() else vm.unsubscribe()
                        }

                        TopBarButton(
                            icon = Icons.Rounded.MoreVert,
                            contentDescription = stringResource(R.string.common_more_options),
                            onClick = { showMenu = true }
                        )
                    }
                )
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = showScrollUpButton,
                    modifier = Modifier.padding(bottom = LocalFloatingMediaPlayerHeight.current),
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    FloatingActionButton(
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
            }
        ) { inset ->
            LazyColumn(
                Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(bottom = inset.calculateBottomPadding())
            ) {
                podcastHeader(
                    state = header,
                    imageUrl = podcast.imageUrl,
                    title = podcast.fetchTitle(),
                    author = podcast.author,
                    onImageState = {
                        // attempt to recalculate image seed color when = 0
                        if(podcast.imageSeedColor == 0 && it is AsyncImagePainter.State.Success) {
                            vm.updateImageSeedColor(activity, it.result.image)
                        }
                    }
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp, start = 16.dp, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                    ) {
                        subscription?.let {
                            SubscriptionToggle(
                                checked = it.enableNotifications,
                                onToggle = { enable -> if(enable) vm.enableNotifications() else vm.disableNotifications() },
                                icon = if(it.enableNotifications) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                label = stringResource(R.string.view_podcast_settings_subscription_enable_notifications)
                            )
                        }

                        nextEpisode?.let {
                            EpisodeMainButton(
                                it,
                                stringResource(R.string.podcast_play_latest),
                                Modifier.weight(1f, fill = false)
                            )
                        }

                        subscription?.let {
                            SubscriptionToggle(
                                checked = it.enableAutoDownload,
                                onToggle = { enable -> if(enable) vm.enableAutoDownload() else vm.disableAutoDownload() },
                                icon = if(it.enableAutoDownload) Icons.Rounded.FileDownloadOff else Icons.Rounded.FileDownload,
                                label = stringResource(
                                    if(it.enableAutoDownload) R.string.common_action_disable_auto_download
                                    else R.string.common_action_enable_auto_download
                                )
                            )
                        }
                    }

                    if(podcast.description.isNotBlank()) ExpandableText(
                        text = remember(podcast.description) { htmlText(podcast.description) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                item(
                    key = "BAR"
                ) {
                    PodcastSearchFilterOrderBar(
                        Modifier.padding(vertical = 8.dp).fillMaxWidth(),
                        state = vm.searchFilterOrderBarState
                    )
                }

                item(
                    key = "EMPTY"
                ) {
                    val isDefault by vm.searchFilterOrderBarState.isDefault()

                    if(episodePager.itemCount == 0 && episodePager.loadState.isIdle) StatusMessage(
                        modifier = Modifier.animateItem(),
                        title = stringResource(
                            if(isDefault) R.string.route_podcast_empty_title
                            else R.string.route_podcast_search_empty_title
                        ),
                        body = stringResource(
                            if(isDefault) R.string.route_podcast_empty_text
                            else R.string.route_podcast_search_empty_text
                        ),
                        icon = (if(isDefault) Icons.Rounded.Inbox else Icons.Rounded.SearchOff).painter()
                    )
                }

                items(
                    count = episodePager.itemCount,
                    key = episodePager.itemKey { "EPISODE:${it.episode.id}" }
                ) { index ->
                    val bundle = episodePager[index] ?: return@items
                    val markedAsPlayed = stringResource(R.string.snackbar_marked_as_played)

                    SwipeableItem(
                        modifier = Modifier
                            .animateItem()
                            .padding(bottom = 2.dp),
                        snackbarHostState = vm.snackbarHostState,
                        scope = scope,

                        startAction = SwipeableItemActions.HearLaterAction(
                            episodeId = bundle.episode.id
                        ),
                        endAction = SwipeableItemActions.CheckAction(
                            onAction = {
                                vm.setPlayed(bundle, true)

                                SwipeableItemActionResult(
                                    isDismissed = false,
                                    message = markedAsPlayed,
                                    onUndo = {
                                        vm.setPlayed(bundle, false)
                                    }
                                )
                            }
                        )
                    ) {
                        EpisodeCard(
                            bundle = bundle,
                            index = index,
                            count = episodePager.itemCount,
                            onClick = { onClickEpisode(bundle.episode) }
                        )
                    }
                }

                item {
                    FloatingMediaPlayerSpacer(16.dp)
                }
            }
        }
    }

    if(showMenu) PodcastMenu(
        vm = vm,
        podcast = podcast,
        scope = scope,
        onRefresh = { vm.updatePodcast(activity, podcast) },
        onDismiss = { showMenu = false }
    )

    if(vm.showSaveToList.value) SaveToListBottomSheet(
        contentId = podcast.origin,
        isPodcast = true
    ) {
        vm.showSaveToList.value = false
    }

    if(vm.showInfo.value) OverPage {
        ModalBottomSheet(
            onDismissRequest = { vm.showInfo.value = false }
        ) {
            LazyColumn(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                item {
                    PodcastDetails(
                        link = podcast.link,
                        feedUrl = podcast.origin,
                        languageCode = podcast.languageCode,
                        fileSize = podcast.fileSize
                    )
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
private fun PodcastMenu(
    vm: PodcastDetailViewModel,
    podcast: PodcastModel,
    scope: CoroutineScope,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    val isFavorite by remember { vm.db.listItems().isFavorite(podcast.origin) }.collectAsState(false)
    val isSaved by remember { vm.db.listItems().exists(podcast.origin) }.collectAsState(false)

    OverPage {
        ActionSheet(
            title = podcast.fetchTitle(),
            summary = podcast.author,
            icon = painterResource(R.drawable.ic_notification_icon),
            actions = listOf(
                SheetAction(
                    stringResource(R.string.common_action_refresh),
                    Icons.Rounded.Refresh.painter(),
                    onClick = onRefresh
                ),
                SheetAction(
                    stringResource(
                        if(isFavorite) R.string.common_action_remove_from_favorites
                        else R.string.common_action_add_to_favorites
                    ),
                    (if(isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder).painter()
                ) {
                    scope.launch { vm.db.setFavorite(podcast.origin, isPodcast = true, favorite = !isFavorite) }
                },
                SheetAction(
                    stringResource(R.string.common_action_save_to_list),
                    (if(isSaved) Icons.Rounded.Bookmarks else Icons.Rounded.BookmarkBorder).painter()
                ) { vm.showSaveToList.value = true },
                SheetAction(
                    stringResource(R.string.common_info),
                    Icons.Rounded.Info.painter()
                ) { vm.showInfo.value = true },
                SheetAction(
                    stringResource(R.string.route_podcast_settings),
                    Icons.Rounded.Settings.painter()
                ) { vm.showSettingsBottomSheet.value = true },
                SheetAction(
                    stringResource(R.string.common_action_delete),
                    Icons.Rounded.Delete.painter(),
                    destructive = true
                ) { vm.showDeleteDialog.value = true }
            ),
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun SubscribeButton(subscribed: Boolean, onCheckedChange: (Boolean) -> Unit) {
    TextButton(
        onClick = { onCheckedChange(!subscribed) },
        colors = ButtonDefaults.textButtonColors(contentColor = LocalContentColor.current)
    ) {
        ButtonLabelWithIconInset(
            icon = if(subscribed) Icons.Rounded.Check else Icons.Rounded.Add,
            label = stringResource(if(subscribed) R.string.podcast_subscribed else R.string.common_action_subscribe)
        )
    }
}

@Composable
private fun SubscriptionToggle(
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    icon: ImageVector,
    label: String
) = WithTooltip(label) {
    IconToggleButton(checked = checked, onCheckedChange = onToggle) {
        Icon(icon, label)
    }
}

@Composable
private fun LightStatusIcons(on: Boolean) {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current

    DisposableEffect(on, window) {
        val bars = WindowCompat.getInsetsController(window, view)
        val before = bars.isAppearanceLightStatusBars
        if(on) bars.isAppearanceLightStatusBars = false
        onDispose { bars.isAppearanceLightStatusBars = before }
    }
}
