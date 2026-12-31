package app.podkast.ui.navigation

import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.util.lerp
import app.podkast.ui.component.layout.LocalFloatingMediaPlayerHeight
import app.podkast.ui.component.layout.LocalOpenSheets
import app.podkast.ui.component.layout.LocalStatusBarOverPage
import app.podkast.ui.component.layout.isWideWindow
import app.podkast.ui.component.media.MediaPlayerViewModel
import app.podkast.ui.component.motion.stepBack
import app.podkast.ui.component.motion.stepBackScale
import app.podkast.ui.player.MiniPlayerHeight
import app.podkast.ui.player.PlayerSheet
import app.podkast.ui.theme.isDark
import kotlin.math.roundToInt

private val MiniPlayerMaxWidth = 560.dp
private val MiniPlayerMargin = 8.dp

internal fun isOverPage(y: Float, window: Float, miniPlayerTop: Float, player: Float, sheet: Float): Boolean {
    val pageTop = window * (1f - stepBackScale(player, sheet)) / 2f
    val playerTop = miniPlayerTop * (1f - player)
    return y >= pageTop && y < playerTop
}

/**
 * The navigation and the player around [content]. In a compact window, a scroll down docks the mini player beside
 * the selected tab. [page] identifies the page on the screen, so a new page starts undocked.
 */
@Composable
fun AppScaffold(
    player: MediaPlayerViewModel,
    tabs: kotlin.collections.List<NavBarItems>,
    selectedTab: NavBarItems,
    page: Any,
    showBars: Boolean,
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    onSelectTab: (NavBarItems) -> Unit,
    onOpenEpisode: (origin: String, id: String) -> Unit,
    onOpenPodcast: (origin: String) -> Unit,
    content: @Composable () -> Unit
) {
    val wide = isWideWindow()
    val visible = player.isPlayerVisible && player.currentItem != null

    val progress = remember { Animatable(0f) }
    LaunchedEffect(visible) {
        if(visible) return@LaunchedEffect
        onOpenChange(false)
        progress.snapTo(0f)
    }

    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val navAway by animateFloatAsState(if(showBars && !wide) 0f else 1f, spatial, label = "navigation away")
    val playerAway by animateFloatAsState(
        if((showBars || wide) && visible) 0f else 1f, spatial, label = "player away"
    )

    val context = LocalContext.current
    val touchExploring = remember(context) {
        context.getSystemService(AccessibilityManager::class.java)?.isTouchExplorationEnabled == true
    }
    var docked by remember { mutableStateOf(false) }
    LaunchedEffect(page) { docked = false }
    val dockOn = docked && !wide && visible && !touchExploring
    val dock = animateFloatAsState(if(dockOn) 1f else 0f, spatial, label = "dock")
    val dockScroll = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                docked = dockAfterScroll(docked, consumed.y, available.y)
                return Offset.Zero
            }
        }
    }

    val sheet = animateFloatAsState(if(LocalOpenSheets.current.intValue > 0) 1f else 0f, spatial, label = "sheet")
    val behindPlayer = { progress.value.coerceIn(0f, 1f) }
    val behindSheet = { sheet.value.coerceIn(0f, 1f) }
    val scheme = MaterialTheme.colorScheme

    val barHeight =
        if(wide) 0.dp else FloatingToolbarDefaults.ContainerSize + FloatingToolbarDefaults.ScreenOffset
    val barSpace = barHeight + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val playerSpace = MiniPlayerHeight + MiniPlayerMargin * 2

    var navWidth by remember { mutableIntStateOf(0) }
    var slot by remember { mutableStateOf<Rect?>(null) }
    val statusBar = WindowInsets.statusBars.getTop(LocalDensity.current)
    val window = LocalWindowInfo.current.containerSize.height.toFloat()
    val statusBarOverPage by remember(statusBar, window) {
        derivedStateOf { isOverPage(statusBar / 2f, window, slot?.top ?: window, behindPlayer(), behindSheet()) }
    }

    Surface(Modifier.fillMaxSize()) {
        Row(
            if(open) Modifier
                .clearAndSetSemantics { }
                .focusProperties { onEnter = { cancelFocusChange() } }
                .focusGroup()
            else Modifier
        ) {
            if(wide) WideNavigationRail {
                tabs.forEach { tab ->
                    WideNavigationRailItem(
                        selected = tab == selectedTab,
                        onClick = { onSelectTab(tab) },
                        icon = { Icon(tab.icon, null) },
                        label = { Text(stringResource(tab.label)) },
                        railExpanded = false
                    )
                }
            }

            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(
                        if(wide) Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Start))
                        else Modifier
                    )
                    .background(if(scheme.isDark()) scheme.surfaceContainerLowest else scheme.surfaceDim)
                    .nestedScroll(dockScroll)
            ) {
                Box(Modifier.fillMaxSize().stepBack(behindPlayer, behindSheet).background(scheme.surface)) {
                    CompositionLocalProvider(
                        LocalFloatingMediaPlayerHeight provides
                                (barHeight * (1f - navAway) + playerSpace * (1f - playerAway)).coerceAtLeast(0.dp),
                        LocalStatusBarOverPage provides statusBarOverPage,
                        content = content
                    )
                }

                if(navAway < 1f) BarFade(
                    height = {
                        lerp(barSpace + playerSpace * (1f - playerAway), barSpace + 40.dp, dock.value) * (1f - navAway)
                    },
                    docked = { dock.value.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .graphicsLayer { alpha = 1f - maxOf(behindPlayer(), behindSheet()) }
                )

                if(playerAway < 1f) Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .layout { measurable, constraints ->
                            val docking = dock.value.coerceAtMost(1f)
                            val margin = maxOf(
                                MiniPlayerMargin.toPx(),
                                (constraints.maxWidth - MiniPlayerMaxWidth.toPx()) / 2f
                            )
                            val edge = dockedEdge(constraints.maxWidth, navWidth)
                            val start = lerp(margin, edge + navWidth + DockGap.toPx(), docking).roundToInt()
                            val end = lerp(margin, edge, docking).roundToInt()
                            val bottom = lerp(
                                barSpace + MiniPlayerMargin,
                                barSpace - FloatingToolbarDefaults.ContainerSize,
                                dock.value
                            ).roundToPx()

                            val placeable = measurable.measure(
                                Constraints.fixed(
                                    (constraints.maxWidth - start - end).coerceAtLeast(0),
                                    MiniPlayerHeight.roundToPx()
                                )
                            )
                            val height = placeable.height + bottom.coerceAtLeast(0)
                            layout(constraints.maxWidth, height) {
                                placeable.place(start, ((height + 16.dp.toPx()) * playerAway).roundToInt())
                            }
                        }
                        .onGloballyPositioned { slot = Rect(it.positionInRoot(), it.size.toSize()) }
                )

                if(navAway < 1f) FloatingNavBar(
                    items = tabs,
                    selected = selectedTab,
                    compact = dockOn,
                    dock = dock,
                    onSelect = {
                        if(!dockOn) onSelectTab(it)
                        docked = false
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                            val height = placeable.height +
                                    (barSpace - FloatingToolbarDefaults.ContainerSize).roundToPx()

                            layout(constraints.maxWidth, height) {
                                val center = (constraints.maxWidth - placeable.width) / 2f
                                placeable.place(
                                    lerp(center, dockedEdge(constraints.maxWidth, placeable.width), dock.value)
                                        .roundToInt(),
                                    ((height + 16.dp.toPx()) * navAway).roundToInt()
                                )
                            }
                        }
                        .onSizeChanged { navWidth = it.width }
                )
            }
        }

        slot?.takeIf { playerAway < 1f }?.let {
            PlayerSheet(
                vm = player,
                slot = it,
                dock = dock,
                progress = progress,
                open = open,
                onOpenChange = onOpenChange,
                onOpenEpisode = onOpenEpisode,
                onOpenPodcast = onOpenPodcast
            )
        }
    }
}
