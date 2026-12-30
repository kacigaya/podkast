package app.podkast.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Forward30
import androidx.compose.material.icons.rounded.Forward5
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Replay30
import androidx.compose.material.icons.rounded.Replay5
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonDefaults.IconButtonWidthOption
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.podkast.R
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.component.media.SourceTypeState
import app.podkast.ui.helper.LocalSettingsRepository
import app.podkast.ui.helper.formatPlayerTime
import app.podkast.ui.theme.SwitchableDynamicMaterialExpressiveTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MediaPlayerBottomSheet(
    onOpenEpisode: (
        origin: String,
        id: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass

    val compactLayout = !windowSizeClass.isHeightAtLeastBreakpoint(500)

    val settingsRepository = LocalSettingsRepository.current
    val vm = viewModel<MediaPlayerViewModel>()

    val enableArtworkColors = settingsRepository.appearance.enableArtworkColors.collectAsState(true)

    var blockSliderUpdate by remember { mutableStateOf(false) }

    var sliderState by remember { mutableFloatStateOf(0f) }

    val animateSliderState = remember { Animatable(0f) }
    LaunchedEffect(animateSliderState.value) {
        if(blockSliderUpdate) return@LaunchedEffect
        sliderState = animateSliderState.value
    }

    val progressState = vm.getProgressState()
    LaunchedEffect(progressState.value) {
        if(blockSliderUpdate) return@LaunchedEffect
        animateSliderState.snapTo(sliderState)
        animateSliderState.animateTo(progressState.value, tween(100))
    }

    LaunchedEffect(vm.isPlayerVisible) {
        if(vm.isPlayerVisible) return@LaunchedEffect
        onDismiss()
    }

    val sleepTimerState = vm.getSleepTimerState()

    var showSleepTimerBottomSheet by remember { mutableStateOf(false) }
    var showSpeedBottomSheet by remember { mutableStateOf(false) }
    var showQueueBottomSheet by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    fun dismissGracefully(
        after: () -> Unit
    ) = scope.launch {
        sheetState.hide()

        after()
        onDismiss()
    }

    SwitchableDynamicMaterialExpressiveTheme(
        enable = enableArtworkColors.value,
        seedColor = Color(vm.metadataImageSeedColor ?: 1)
    ) {
        ModalBottomSheet(
            sheetState = sheetState,
            onDismissRequest = onDismiss
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(
                        state = rememberScrollState(),
                        flingBehavior = null
                    )
            ) {
                Column(
                    Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedContent(
                        targetState = vm.mediaSourceType
                    ) {
                        when(it) {
                            is SourceTypeState.Downloaded -> SourceLabel(
                                icon = Icons.Rounded.Download,
                                iconLabel = R.string.common_downloaded,
                                label = R.string.common_downloaded
                            )

                            is SourceTypeState.Streaming -> SourceLabel(
                                icon = Icons.Rounded.Podcasts,
                                iconLabel = R.string.common_info,
                                label = R.string.common_streaming
                            )
                        }
                    }

                    Column(
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                dismissGracefully {
                                    onOpenEpisode(
                                        vm.metadataOrigin!!,
                                        vm.metadataEpisodeId!!
                                    )
                                }
                            }
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if(!compactLayout) {
                            Image(
                                mediaPlayerViewModel = vm,
                                compactLayout = false
                            )

                            Spacer(Modifier.height(32.dp))
                        }

                        AnimatedContent(vm.mediaMetadata) { mediaMetadata ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if(compactLayout) {
                                    Image(
                                        mediaPlayerViewModel = vm,
                                        compactLayout = true
                                    )

                                    Spacer(Modifier.width(32.dp))
                                }

                                Column(
                                    Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = mediaMetadata?.title.toString(),
                                        autoSize = TextAutoSize.StepBased(
                                            minFontSize = 24.sp,
                                            maxFontSize = 36.sp
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.displaySmallEmphasized.copy(
                                            lineHeight = TextUnit.Unspecified
                                        )
                                    )

                                    Text(
                                        text = mediaMetadata?.subtitle.toString(),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Slider(
                            modifier = Modifier.fillMaxWidth(),
                            value = sliderState,
                            onValueChange = {
                                sliderState = it
                                blockSliderUpdate = true
                            },
                            onValueChangeFinished = {
                                blockSliderUpdate = true
                                vm.seek((sliderState * vm.currentDuration).toLong())

                                // don't animate slider after seeking
                                scope.launch {
                                    delay(500)
                                    blockSliderUpdate = false
                                }
                            }
                        )

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatPlayerTime(
                                    time = (sliderState * vm.currentDuration).toLong(),
                                    duration = vm.currentDuration
                                ),
                                style = MaterialTheme.typography.labelMediumEmphasized
                            )

                            Text(
                                text = formatPlayerTime(
                                    time = vm.currentDuration
                                ),
                                style = MaterialTheme.typography.labelMediumEmphasized
                            )
                        }

                        Spacer(Modifier.height(32.dp))

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Row(
                                Modifier.padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SeekButton(
                                    icon = when(vm.seekBackIncrement) {
                                        5000L -> Icons.Rounded.Replay5
                                        10000L -> Icons.Rounded.Replay10
                                        30000L -> Icons.Rounded.Replay30
                                        else -> Icons.Rounded.Replay
                                    },
                                    label = R.string.common_action_seek_back,
                                    onClick = { vm.seekBack() }
                                )

                                val targetSizeWidth by animateDpAsState(
                                    targetValue = if(vm.isPlaying) {
                                        IconButtonDefaults.largeContainerSize(IconButtonWidthOption.Uniform).width
                                    } else {
                                        IconButtonDefaults.largeContainerSize(IconButtonWidthOption.Wide).width
                                    },
                                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                                )

                                FilledIconButton(
                                    modifier = Modifier
                                        .height(
                                            IconButtonDefaults
                                                .largeContainerSize(IconButtonWidthOption.Narrow)
                                                .height
                                        )
                                        .width(targetSizeWidth),
                                    shapes = IconButtonDefaults.shapes(
                                        shape = IconButtonDefaults.largeSquareShape,
                                        pressedShape = IconButtonDefaults.largePressedShape
                                    ),
                                    onClick = {
                                        if(vm.isPlaying) {
                                            vm.pause()
                                        } else {
                                            vm.play()
                                        }
                                    }
                                ) {
                                    AnimatedContent(vm.isPlaying) {
                                        Icon(
                                            imageVector = when(it) {
                                                true -> Icons.Rounded.Pause
                                                false -> Icons.Rounded.PlayArrow
                                            },
                                            contentDescription = when(it) {
                                                true -> stringResource(R.string.common_action_pause)
                                                false -> stringResource(R.string.common_action_play)
                                            },
                                            modifier = Modifier.size(IconButtonDefaults.largeIconSize),
                                        )
                                    }
                                }

                                SeekButton(
                                    icon = when(vm.seekForwardIncrement) {
                                        5000L -> Icons.Rounded.Forward5
                                        10000L -> Icons.Rounded.Forward10
                                        30000L -> Icons.Rounded.Forward30
                                        else -> Icons.Rounded.Forward
                                    },
                                    label = R.string.common_action_seek_forward,
                                    onClick = { vm.seekForward() }
                                )
                            }
                        }
                    }
                }

                FlowRow(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    AnimatedContent(sleepTimerState.value) { sleepTimerState ->
                        PlayerOption(
                            icon = Icons.Filled.Bedtime,
                            label = R.string.common_sleep_timer,
                            value = sleepTimerState?.let { stringResource(R.string.template_min, it) },
                            onClick = { showSleepTimerBottomSheet = true }
                        )
                    }

                    AnimatedContent(vm.speed) { speed ->
                        PlayerOption(
                            icon = Icons.Filled.Speed,
                            label = R.string.common_playback_speed,
                            value = when(speed) {
                                1f -> null
                                else -> String.format(Locale.getDefault(), "%.2f", speed) + "x"
                            },
                            onClick = { showSpeedBottomSheet = true }
                        )
                    }

                    if(vm.queue.isNotEmpty()) PlayerOption(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        label = R.string.common_queue,
                        onClick = { showQueueBottomSheet = true }
                    )
                }
            }
        }

        if(showSleepTimerBottomSheet) MediaPlayerSleepTimerBottomSheet {
            showSleepTimerBottomSheet = false
        }

        if(showSpeedBottomSheet) MediaPlayerSpeedBottomSheet {
            showSpeedBottomSheet = false
        }

        if(showQueueBottomSheet) MediaPlayerQueueBottomSheet(
            onOpenEpisode = { origin, id ->
                dismissGracefully {
                    onOpenEpisode(origin, id)
                }
            }
        ) {
            showQueueBottomSheet = false
        }
    }
}
