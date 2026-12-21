package io.github.anshuly315.gunjan.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.constraintlayout.compose.ChainStyle
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintSet
import androidx.constraintlayout.compose.Dimension
import androidx.constraintlayout.compose.Visibility
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import com.maxrave.domain.data.player.GenericMediaItem
import com.maxrave.logger.Logger
import io.github.anshuly315.gunjan.expect.ui.PlatformBackdrop
import io.github.anshuly315.gunjan.ui.navigation.destination.home.AnalyticsDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.home.HomeDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LibraryDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.MixForYouDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.RadioDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LocalDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.search.SearchDestination
import io.github.anshuly315.gunjan.ui.screen.MiniPlayer
import io.github.anshuly315.gunjan.ui.theme.LocalIsDarkTheme
import io.github.anshuly315.gunjan.viewModel.SharedViewModel
import kotlin.reflect.KClass

private const val TAG = "LiquidGlassAppBottomNavigationBar"

// How long the bar takes to morph between the tab bar and the collapsed pill.
// Zenith's LiquidBounds spring for the fold/open morph.
private const val BAR_SPRING_DAMPING = 0.62f
private const val BAR_SPRING_STIFFNESS = 320f
private val BarEdgePadding = 16.dp
// Khoj replaced the Search circle: search now sits at the top of each tab, so the bar holds just
// the three tabs. The slot stays in the layout at zero size so both shapes keep their constraints.
private val SearchGap = 0.dp
private val SearchSize = 0.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
actual fun LiquidGlassAppBottomNavigationBar(
    startDestination: Any,
    navController: NavController,
    backdrop: PlatformBackdrop,
    viewModel: SharedViewModel,
    isScrolledToTop: Boolean,
    showAnalyticsTab: Boolean,
    showMixForYouTab: Boolean,
    onOpenNowPlaying: () -> Unit,
    liquidGlass: Boolean,
    reloadDestinationIfNeeded: (KClass<*>) -> Unit,
) = CompositionLocalProvider(LocalTabIconSize provides 27.dp) {
    val layer = rememberGraphicsLayer()
    val searchFabInteraction = rememberGlassInteraction()
    // Only the glass reads what is behind it.
    val luminance = rememberGlassLuminance(layer, enabled = liquidGlass)

    val nowPlayingData by viewModel.nowPlayingState.collectAsStateWithLifecycle()
    // MiniPlayer visibility: derived, never stored.
    //
    // This is a second copy of the rule App.kt applies to the plain bottom bar, and it carried the
    // same two faults. rememberSaveable(true) makes the first composition assert "a track is
    // playing" before anything knows — nowPlayingState starts null and only fills in once the
    // service has connected and the queue has been restored — and the LaunchedEffect that
    // corrected it could only run AFTER that frame had already been drawn. So the bar laid itself
    // out with the mini player, dropped it, then brought it back, animating each step through
    // decoupledConstraints.
    //
    // Fixing the copy in App.kt did nothing here, because with liquid glass on it is THIS file
    // that draws the mini player.
    val isShowMiniPlayer by remember {
        derivedStateOf {
            val item = nowPlayingData?.mediaItem
            item != null && item != GenericMediaItem.EMPTY
        }
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val bottomNavScreens =
        listOfNotNull(
            BottomNavScreen.Local,
            BottomNavScreen.Radio,
            BottomNavScreen.Home,
            BottomNavScreen.MixForYou.takeIf { showMixForYouTab },
            BottomNavScreen.Analytics.takeIf { showAnalyticsTab },
            BottomNavScreen.Library,
            BottomNavScreen.Search,
        )
    // Tabs shown in the sliding bar (Apple Music style); Search lives in its own FAB.
    // Gunjan: the bar holds the three sources. Mix and Library belong to YouTube Music, so they are
    // pills in the YouTube page's header instead (HomeScreen); they stay in [bottomNavScreens] so an
    // older saved selection still resolves.
    val barTabs =
        listOfNotNull(
            BottomNavScreen.Local,
            BottomNavScreen.Radio,
            BottomNavScreen.Home,
            BottomNavScreen.Analytics.takeIf { showAnalyticsTab },
        )
    var selectedIndex by rememberSaveable {
        mutableIntStateOf(
            when (startDestination) {
                is HomeDestination -> BottomNavScreen.Home.ordinal
                is SearchDestination -> BottomNavScreen.Search.ordinal
                is LibraryDestination -> BottomNavScreen.Library.ordinal
                is AnalyticsDestination -> BottomNavScreen.Analytics.ordinal
                is MixForYouDestination -> BottomNavScreen.MixForYou.ordinal
                is RadioDestination -> BottomNavScreen.Radio.ordinal
                is LocalDestination -> BottomNavScreen.Local.ordinal
                else -> BottomNavScreen.Local.ordinal // Default to Local (Gunjan's first tab)
            },
        )
    }
    // A tab can disappear from the bar under the user: tracking gets turned off while Analytics is
    // selected, or the YouTube session ends while Mix for you is. Fall back to Home in both cases so
    // nothing is left highlighted.
    LaunchedEffect(showAnalyticsTab, showMixForYouTab) {
        if (!showAnalyticsTab && selectedIndex == BottomNavScreen.Analytics.ordinal) {
            selectedIndex = BottomNavScreen.Local.ordinal
        }
        // Mix and Library are no longer in the bar; they open from the YouTube page, so that tab is lit.
        if (selectedIndex == BottomNavScreen.MixForYou.ordinal || selectedIndex == BottomNavScreen.Library.ordinal) {
            selectedIndex = BottomNavScreen.Home.ordinal
        }
    }
    var isExpanded by rememberSaveable {
        mutableStateOf(true)
    }

    var isInSearchDestination by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(currentBackStackEntry) {
        currentBackStackEntry?.destination?.let { current ->
            Logger.d(TAG, "LiquidGlassAppBottomNavigationBar: current route: ${current.route}")
            isInSearchDestination = current.hasRoute(SearchDestination::class)
            // Follow the page actually on screen. Back from Radio to My Music left the bar still
            // pointing at Radio, so neither tab looked selected.
            val shown =
                bottomNavScreens.firstOrNull { screen ->
                    current.hierarchy.any { it.hasRoute(screen.destination::class) }
                }?.let {
                    // Mix and Library open from the YouTube page, so that tab stays lit for them.
                    if (it == BottomNavScreen.MixForYou || it == BottomNavScreen.Library) BottomNavScreen.Home else it
                }
            // Khoj is not a tab: the one it was opened from stays lit, so the folded bar leads back there.
            if (shown != null && shown != BottomNavScreen.Search && shown.ordinal != selectedIndex) selectedIndex = shown.ordinal
        }
    }

    LaunchedEffect(isInSearchDestination) {
        isExpanded = !isInSearchDestination
    }

    // Flat: the bar's own 16dp side edges, so the two line up, and its 8dp gaps.
    val miniPlayerPadding = if (liquidGlass) 12.dp else 16.dp
    val miniPlayerGap = if (liquidGlass) 12.dp else 8.dp
    val constraintSet =
        remember(isShowMiniPlayer, isExpanded, liquidGlass) {
            decoupledConstraints(isShowMiniPlayer, isExpanded, miniPlayerPadding, miniPlayerGap)
        }

    // Zenith's rubber pull: as the bar folds, the mini player is tugged up and springs back down into
    // the gap between the circles; as it opens, it is tugged down a little first. Read only in
    // graphicsLayer, so the animation recomposes nothing.
    val pull = remember { Animatable(0f) }
    val pullPx = with(LocalDensity.current) { PULL_LIFT.toPx() }
    var pullPrimed by remember { mutableStateOf(false) }
    LaunchedEffect(isExpanded) {
        if (!pullPrimed) {
            pullPrimed = true
            return@LaunchedEffect
        }
        pull.animateTo(if (isExpanded) -0.7f else 1f, tween(PULL_IN_MS, easing = FastOutSlowInEasing))
        pull.animateTo(0f, spring(dampingRatio = 0.42f, stiffness = 210f))
    }

    LaunchedEffect(isScrolledToTop) {
        Logger.d(TAG, "isScrolledToTop: $isScrolledToTop")
        if (!isInSearchDestination) {
            isExpanded = isScrolledToTop
        }
    }

    fun selectTab(index: Int) {
        val screen = bottomNavScreens.find { it.ordinal == index } ?: return
        if (selectedIndex == index) {
            if (currentBackStackEntry?.destination?.hierarchy?.any {
                    it.hasRoute(screen.destination::class)
                } == true
            ) {
                reloadDestinationIfNeeded(screen.destination::class)
            } else {
                navController.navigate(screen.destination)
            }
        } else {
            selectedIndex = index
            navController.navigate(screen.destination) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    // A tap searches; a long press turns the magnifier into a gear and opens Settings.
    val searchSettings = rememberSearchSettings(navController) { selectTab(BottomNavScreen.Search.ordinal) }

    // The folded bar is one circle holding the selected tab; tapping it opens the bar again.
    val collapsedCircle: @Composable () -> Unit = {
        val selectedScreen = bottomNavScreens.find { it.ordinal == selectedIndex } ?: BottomNavScreen.Local
        val circleLabel = stringResource(selectedScreen.title) + ", show tabs"
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .clickable(enabled = !isExpanded, onClickLabel = "Show tabs", role = Role.Button) { isExpanded = true }
                    .clearAndSetSemantics {
                        contentDescription = circleLabel
                        role = Role.Button
                        if (!isExpanded) onClick(label = "Show tabs") { isExpanded = true; true }
                    },
            contentAlignment = Alignment.Center,
        ) {
            // The folded circle is the selected tab, so it wears that tab's own colour.
            CompositionLocalProvider(LocalContentColor provides tabAccent(selectedScreen)) {
                selectedScreen.icon()
            }
        }
    }

    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    WindowInsets.navigationBars.asPaddingValues(),
                ).padding(
                    bottom = 8.dp,
                )
                // The flat bar never rode above the keyboard, so it still does not.
                .then(if (liquidGlass) Modifier.imePadding() else Modifier),
    ) {
        // The capsule's budget: the row minus its edge padding, the gap and the search FAB. The
        // capsule caps its tabs at TabWidth, so with two or three tabs it ends up narrower and the
        // toolbar centres capsule + gap + FAB as one cluster (see decoupledConstraints).
        val capsuleBudget = maxWidth - BarEdgePadding * 2 - SearchGap - SearchSize
        val capsuleWidth =
            if (liquidGlass) {
                liquidGlassTabBarWidth(barTabs.size, capsuleBudget)
            } else {
                flatTabBarWidth(barTabs.size, capsuleBudget)
            }
        ConstraintLayout(
            constraintSet = constraintSet,
            modifier = Modifier.fillMaxWidth(),
            // Zenith's liquid spring: overshoots a little and settles, so the glass reads as liquid.
            animateChangesSpec = spring(dampingRatio = BAR_SPRING_DAMPING, stiffness = BAR_SPRING_STIFFNESS),
        ) {
            /**
             * LTR: HOME -> MIX FOR YOU -> LIBRARY | SEARCH
             *
             * ConstraintLayout plays the toolbar's frame from the folded circle out to the full bar
             * and measures it at every width in between. The capsule is handed that growth, so the
             * whole bar opens from the start edge in step with the mini player — never a circle
             * drifting across and then swapped for the bar.
             */
            Layout(
                modifier = Modifier.layoutId("toolbar").neighbourPull({ pull.value }, -1f),
                content = {
                    if (liquidGlass) {
                        LiquidGlassTabBar(
                            tabs = barTabs,
                            selectedTab = barTabs.indexOfFirst { it.ordinal == selectedIndex },
                            backdrop = backdrop,
                            layer = layer,
                            luminance = luminance,
                            availableWidth = capsuleBudget,
                            onTabSelected = { position -> selectTab(barTabs[position].ordinal) },
                            collapsedContent = collapsedCircle,
                        )
                    } else {
                        FlatTabBar(
                            tabs = barTabs,
                            selectedIndex = selectedIndex,
                            availableWidth = capsuleBudget,
                            onTabSelected = { screen -> selectTab(screen.ordinal) },
                            collapsedContent = collapsedCircle,
                        )
                    }
                },
            ) { measurables, constraints ->
                val folded = CollapsedBarSize.roundToPx()
                val capsule = capsuleWidth.roundToPx()
                val width =
                    if (constraints.hasFixedWidth) {
                        constraints.maxWidth
                    } else {
                        capsule.coerceIn(constraints.minWidth, constraints.maxWidth)
                    }
                val height =
                    if (constraints.hasFixedHeight) {
                        constraints.maxHeight
                    } else {
                        BarHeight.roundToPx().coerceIn(constraints.minHeight, constraints.maxHeight)
                    }
                val bar = measurables[0].measure(Constraints.fixed(width.coerceAtLeast(folded), height))
                layout(width, height) { bar.placeRelative(0, 0) }
            }
            // Search keeps its own circle in both shapes: beside the capsule when open, at the far end
            // with the mini player between it and the folded tab when folded (Zenith's inline bar).
            Box(
                modifier =
                    Modifier
                        .layoutId("search")
                        .neighbourPull({ pull.value }, 1f),
                contentAlignment = Alignment.Center,
            ) {
                if (ShowSearchCircle && liquidGlass) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .drawInteractiveGlass(
                                    LocalIsDarkTheme.current,
                                    backdrop,
                                    // Only the capsule records the shared sample; Search must not overwrite it.
                                    null,
                                    { luminance.value },
                                    CircleShape,
                                    searchFabInteraction,
                                ).combinedClickable(
                                    onClick = searchSettings.onClick,
                                    onLongClick = searchSettings.onLongClick,
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        SearchSettingsIcon(searchSettings.showSettings)
                    }
                } else if (ShowSearchCircle) {
                    FlatSearchButton(
                        selected = selectedIndex == BottomNavScreen.Search.ordinal,
                        searchSettings = searchSettings,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            MiniPlayer(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = miniPlayerPadding)
                    .height(56.dp)
                    .layoutId("miniPlayer")
                    .rubberStretch(pullPx) { pull.value },
                backdrop = backdrop,
                isVisible = isShowMiniPlayer,
                onClick = {
                    onOpenNowPlaying()
                },
                onClose = {
                    viewModel.stopPlayer()
                    viewModel.isServiceRunning = false
                },
            )
        }
    }
}

private fun decoupledConstraints(
    isMiniplayerShow: Boolean = true,
    isExpanded: Boolean,
    miniPlayerPadding: Dp,
    miniPlayerGap: Dp,
): ConstraintSet =
    ConstraintSet {
        val toolbar = createRefFor("toolbar")
        val search = createRefFor("search")
        val miniPlayer = createRefFor("miniPlayer")
        if (!isExpanded) {
            // Folded (Zenith's inline bar): the selected tab as a circle at the start, Search as a
            // circle at the end, the mini player between them. Fixed frames, never the content's
            // size: ConstraintLayout re-measures the content under BOTH constraint sets whenever it
            // recomposes, so a wrapped frame here would jump mid-animation.
            constrain(toolbar) {
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start, margin = BarEdgePadding)
                width = Dimension.value(CollapsedBarSize)
                height = Dimension.value(CollapsedBarSize)
            }
            constrain(search) {
                end.linkTo(parent.end, margin = BarEdgePadding)
                top.linkTo(toolbar.top)
                bottom.linkTo(toolbar.bottom)
                width = Dimension.value(if (ShowSearchCircle) CollapsedBarSize else 0.dp)
                height = Dimension.value(CollapsedBarSize)
            }
            constrain(miniPlayer) {
                // The card sits [miniPlayerGap] from each circle: its own side padding is pulled back
                // out of that gap, which a plain link to the circles' edges could not do.
                start.linkTo(toolbar.end, margin = miniPlayerGap - miniPlayerPadding)
                end.linkTo(search.start, margin = miniPlayerGap - miniPlayerPadding)
                top.linkTo(toolbar.top)
                bottom.linkTo(toolbar.bottom)
                width = if (isMiniplayerShow) Dimension.fillToConstraints else Dimension.wrapContent
                visibility = if (isMiniplayerShow) Visibility.Visible else Visibility.Gone
            }
        } else {
            // Open: capsule + gap + Search, centred as one cluster between the edge paddings. The
            // capsule is sized from the measured budget, so the cluster cannot outgrow the screen.
            createHorizontalChain(toolbar, search, chainStyle = ChainStyle.Packed)
            constrain(toolbar) {
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start, margin = BarEdgePadding)
                end.linkTo(search.start, margin = SearchGap)
                width = Dimension.wrapContent
                height = Dimension.value(BarHeight)
            }
            constrain(search) {
                end.linkTo(parent.end, margin = BarEdgePadding)
                top.linkTo(toolbar.top)
                bottom.linkTo(toolbar.bottom)
                width = Dimension.value(SearchSize)
                height = Dimension.value(SearchSize)
            }
            constrain(miniPlayer) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                bottom.linkTo(toolbar.top, margin = miniPlayerGap)
                width = if (isMiniplayerShow) Dimension.matchParent else Dimension.wrapContent
                visibility = if (isMiniplayerShow) Visibility.Visible else Visibility.Gone
            }
        }
    }

private const val ShowSearchCircle = false

private val PULL_LIFT = 28.dp
private const val PULL_IN_MS = 190
private val NEIGHBOUR_LIFT = 8.dp
private val NEIGHBOUR_TUG = 6.dp

/**
 * Zenith's rubber stretch (RubberStretch.kt, GPL-3.0): 0 = at rest, positive = tugged up and
 * lengthened, negative = let down and flattened. Layer transforms only, so nothing is clipped.
 */
private fun Modifier.rubberStretch(
    liftPx: Float,
    stretch: () -> Float,
): Modifier =
    graphicsLayer {
        val p = stretch()
        transformOrigin = TransformOrigin(0.5f, if (p >= 0f) 1f else 0f)
        translationY = -liftPx * p
        scaleY = 1f + 0.12f * kotlin.math.abs(p)
        scaleX = 1f - 0.05f * kotlin.math.abs(p)
        clip = false
    }

/** The circles either side follow the pull a little: lifted with it and drawn towards it. */
private fun Modifier.neighbourPull(
    pull: () -> Float,
    sign: Float,
): Modifier =
    graphicsLayer {
        val p = pull()
        translationY = -NEIGHBOUR_LIFT.toPx() * p
        translationX = -sign * NEIGHBOUR_TUG.toPx() * kotlin.math.abs(p)
    }
