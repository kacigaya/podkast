package app.podkast.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.media3.common.MediaItem
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import app.kit.theme.KitEasing
import app.podkast.R
import app.podkast.ui.component.common.Cover
import app.podkast.ui.component.common.WithTooltip
import app.podkast.ui.component.content.SaveToListBottomSheet
import app.podkast.ui.component.episode.EpisodeActionSheet
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.component.motion.fadeEdges
import app.podkast.ui.component.motion.popScale
import app.podkast.ui.helper.LocalDatabase
import app.podkast.ui.helper.formatSpeed
import app.podkast.ui.helper.htmlText
import app.podkast.utils.getEpisodeId
import kotlinx.coroutines.launch

private const val VIEW_BACK_PREVIEW = 0.35f

internal enum class PlayerDialog { SPEED, SLEEP, SLEEP_AT, MORE, SAVE }

@Composable
internal fun FullPlayer(
    vm: MediaPlayerViewModel,
    item: MediaItem,
    morph: SheetMorph,
    open: Boolean,
    onClose: () -> Unit,
    onOpenEpisode: (origin: String, id: String) -> Unit,
    onOpenPodcast: (origin: String) -> Unit,
    modifier: Modifier
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var dialog by rememberSaveable { mutableStateOf<PlayerDialog?>(null) }

    val views = remember { SeekableTransitionState(tab) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(tab) { views.animateTo(tab) }

    val back = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        back,
        isBackEnabled = open && tab != 0,
        onBackCancelled = { scope.launch { views.animateTo(tab) } },
        onBackCompleted = { tab = 0 }
    )
    LaunchedEffect(back) {
        snapshotFlow { (back.transitionState as? NavigationEventTransitionState.InProgress)?.latestEvent?.progress }
            .collect { swipe ->
                if(swipe != null && tab != 0)
                    views.seekTo(KitEasing.BackGesture.transform(swipe) * VIEW_BACK_PREVIEW, 0)
            }
    }

    val content = MaterialTheme.colorScheme.onPrimaryContainer
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { closeFocus.requestFocus() }

    CompositionLocalProvider(LocalContentColor provides content) {
        Box(
            modifier.windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout)),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(Modifier.widthIn(max = 840.dp).fillMaxSize()) {
                val closeLabel = stringResource(R.string.player_close)

                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .zIndex(1f)
                        .padding(vertical = 4.dp)
                        .size(64.dp, 48.dp)
                        .focusRequester(closeFocus)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onClose)
                        .semantics { contentDescription = closeLabel },
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(32.dp, 4.dp).background(content.copy(alpha = 0.4f), CircleShape))
                }

                val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                val slide = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()

                SharedTransitionLayout(Modifier.fillMaxWidth().weight(1f)) {
                    rememberTransition(views, label = "player view").AnimatedContent(
                        transitionSpec = {
                            val down = targetState == 0
                            fadeIn(effects) + slideInVertically(slide) { if(down) -it / 12 else it / 12 } togetherWith
                                    fadeOut(effects) + slideOutVertically(slide) { if(down) it / 12 else -it / 12 }
                        }
                    ) { shown ->
                        val active = shown == tab
                        val cover: @Composable (MediaItem) -> Modifier = {
                            Modifier.sharedElement(
                                rememberSharedContentState("cover-${it.mediaId}"),
                                this@AnimatedContent
                            )
                        }
                        val play = Modifier
                            .sharedElement(rememberSharedContentState("play"), this@AnimatedContent)
                            .morphSlot(morph, "play", mini = false, active = active)

                        if(shown == 0) NowPlaying(
                            vm = vm,
                            item = item,
                            morph = morph,
                            active = active,
                            cover = cover,
                            play = play,
                            onDialog = { dialog = it },
                            onOpenEpisode = onOpenEpisode,
                            onOpenPodcast = onOpenPodcast
                        ) else Column(Modifier.fillMaxSize()) {
                            PlayerHeader(
                                vm,
                                item,
                                cover(item).morphSlot(morph, "cover", mini = false, active = active),
                                play
                            )

                            if(shown == 1) SelectionContainer(Modifier.fadeEdges()) {
                                Text(
                                    remember(item) { htmlText(item.mediaMetadata.description?.toString().orEmpty()) },
                                    Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(24.dp),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            } else QueueView(vm)
                        }
                    }
                }

                PlayerOptions(vm, tab, onTab = { tab = it }, onDialog = { dialog = it })
            }
        }
    }

    PlayerDialogs(vm, item, dialog) { dialog = it }
}

@Composable
private fun PlayerDialogs(
    vm: MediaPlayerViewModel,
    item: MediaItem,
    dialog: PlayerDialog?,
    onDialog: (PlayerDialog?) -> Unit
) {
    val scope = rememberCoroutineScope()
    val db = LocalDatabase.current
    val id = item.getEpisodeId()
    val dismiss = { onDialog(null) }

    when(dialog) {
        PlayerDialog.SPEED -> SpeedSheet(vm, dismiss)

        PlayerDialog.SLEEP -> SleepTimerSheet(vm, onPickTime = { onDialog(PlayerDialog.SLEEP_AT) }, onDismiss = dismiss)

        PlayerDialog.SLEEP_AT -> SleepTimeDialog(vm, dismiss)

        PlayerDialog.MORE -> {
            val bundle by remember(id) { db.podcastEpisodes().get(id) }.collectAsState(null)

            bundle?.let {
                EpisodeActionSheet(
                    bundle = it,
                    scope = scope,
                    onSaveToList = { onDialog(PlayerDialog.SAVE) },
                    onDismiss = dismiss
                )
            }
        }

        PlayerDialog.SAVE -> SaveToListBottomSheet(contentId = id, isPodcast = false, onDismiss = dismiss)

        null -> Unit
    }
}

@Composable
private fun PlayerOptions(
    vm: MediaPlayerViewModel,
    tab: Int,
    onTab: (Int) -> Unit,
    onDialog: (PlayerDialog) -> Unit
) {
    val content = LocalContentColor.current
    val colors = MaterialTheme.colorScheme
    val speedLabel = stringResource(R.string.common_playback_speed)
    val sleepLabel = stringResource(R.string.common_sleep_timer)

    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        WithTooltip(speedLabel) {
            ToggleButton(
                checked = vm.speed != 1f,
                onCheckedChange = { onDialog(PlayerDialog.SPEED) },
                modifier = Modifier.semantics { contentDescription = "$speedLabel, ${formatSpeed(vm.speed)}" },
                colors = ToggleButtonDefaults.colors(
                    containerColor = Color.Transparent,
                    contentColor = content,
                    checkedContainerColor = colors.primary,
                    checkedContentColor = colors.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text(formatSpeed(vm.speed), maxLines = 1)
            }
        }

        Row(
            Modifier.weight(1f, fill = false),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
        ) {
            PlayerTab(
                stringResource(R.string.player_notes),
                Icons.Rounded.Description,
                tab == 1,
                ButtonGroupDefaults.connectedLeadingButtonShapes(),
                Modifier.weight(1f, fill = false)
            ) { onTab(if(it) 1 else 0) }

            PlayerTab(
                stringResource(R.string.common_queue),
                Icons.AutoMirrored.Rounded.QueueMusic,
                tab == 2,
                ButtonGroupDefaults.connectedTrailingButtonShapes(),
                Modifier.weight(1f, fill = false)
            ) { onTab(if(it) 2 else 0) }
        }

        WithTooltip(sleepLabel) {
            FilledIconToggleButton(
                checked = vm.sleepTimerTrigger != null,
                onCheckedChange = { onDialog(PlayerDialog.SLEEP) },
                shapes = IconButtonDefaults.toggleableShapes(),
                colors = IconButtonDefaults.filledIconToggleButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = content,
                    checkedContainerColor = colors.primary,
                    checkedContentColor = colors.onPrimary
                )
            ) {
                Icon(Icons.Rounded.Bedtime, sleepLabel)
            }
        }
    }
}

@Composable
private fun PlayerTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    shapes: ToggleButtonShapes,
    modifier: Modifier,
    onCheckedChange: (Boolean) -> Unit
) {
    val content = LocalContentColor.current
    val haptics = LocalHapticFeedback.current

    ToggleButton(
        checked = selected,
        onCheckedChange = {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onCheckedChange(it)
        },
        modifier = modifier,
        shapes = shapes,
        colors = ToggleButtonDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = content.copy(alpha = 0.78f),
            checkedContainerColor = content.copy(alpha = 0.12f),
            checkedContentColor = content
        )
    ) {
        val pop by popScale(selected)

        Icon(
            icon,
            null,
            Modifier.size(ToggleButtonDefaults.IconSize).graphicsLayer { scaleX = pop; scaleY = pop }
        )
        Text(
            label,
            Modifier.padding(start = ToggleButtonDefaults.IconSpacing),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PlayerHeader(vm: MediaPlayerViewModel, item: MediaItem, cover: Modifier, play: Modifier) {
    Row(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Cover(item.mediaMetadata.artworkUri, cover.size(48.dp), PlayerCoverShape)

        Column(Modifier.weight(1f)) {
            Text(
                item.mediaMetadata.title.toString(),
                style = MaterialTheme.typography.titleSmallEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                item.mediaMetadata.subtitle.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = LocalContentColor.current.copy(alpha = 0.75f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        PlayPause(vm, play.size(48.dp), playingCorner = 14.dp)
    }
}
