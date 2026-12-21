package io.github.anshuly315.gunjan.ui.component

import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import io.github.anshuly315.gunjan.extension.greyScale
import io.github.anshuly315.gunjan.ui.navigation.destination.home.AnalyticsDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.home.HomeDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LibraryDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.MixForYouDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.RadioDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LocalDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.search.SearchDestination
import io.github.anshuly315.gunjan.ui.theme.typo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import gunjan.composeapp.generated.resources.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import io.github.anshuly315.gunjan.ui.icon.Search
import io.github.anshuly315.gunjan.ui.icon.Settings
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.navigation.destination.home.SettingsDestination
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.reflect.KClass
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.luminance

/**
 * The phone bottom bar with liquid glass OFF: the same floating capsule-and-FAB form as the glass
 * bar, drawn flat. One capsule of tabs (Search stays out — it is the round button beside it, the
 * same split the glass bar makes), a sliding rounded indicator instead of the frosted blob, solid
 * theme surfaces instead of refraction. Geometry mirrors the glass bar so switching the setting
 * changes the material, not the layout: 96dp tab cap, 64dp bar, 56dp indicator and FAB.
 */
@Composable
fun AppBottomNavigationBar(
    startDestination: Any = LocalDestination,
    navController: NavController,
    showAnalyticsTab: Boolean = false,
    showMixForYouTab: Boolean = false,
    reloadDestinationIfNeeded: (KClass<*>) -> Unit = { _ -> },
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    // `ordinal` identifies a tab, it is NOT the position — Mix for you and Analytics sit before
    // Library here while keeping the ordinal they were declared with, so that the numbering stays
    // stable whether or not those tabs are present.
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
    // A tab can disappear from the list under the user: tracking gets turned off while Analytics is
    // selected, or the YouTube session ends while Mix for you is. Fall back to Home in both cases so
    // nothing is left highlighted.
    LaunchedEffect(showAnalyticsTab, showMixForYouTab) {
        if ((!showAnalyticsTab && selectedIndex == BottomNavScreen.Analytics.ordinal) ||
            (!showMixForYouTab && selectedIndex == BottomNavScreen.MixForYou.ordinal)
        ) {
            selectedIndex = BottomNavScreen.Local.ordinal
        }
    }
    val selectTab: (BottomNavScreen) -> Unit = { screen ->
        if (selectedIndex == screen.ordinal) {
            if (currentBackStackEntry?.destination?.hierarchy?.any {
                    it.hasRoute(screen.destination::class)
                } == true
            ) {
                reloadDestinationIfNeeded(screen.destination::class)
            } else {
                navController.navigate(screen.destination)
            }
        } else {
            selectedIndex = screen.ordinal
            navController.navigate(screen.destination) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    // Search rides in its own circular button, so the capsule holds everything else.
    val barTabs = bottomNavScreens.filter { it != BottomNavScreen.Search }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        // One centred cluster — capsule, gap, FAB — exactly like the glass bar: fill = false keeps
        // the capsule at its measured width, so the leftover goes around the cluster instead of
        // wedging itself between the capsule and the search button.
        horizontalArrangement = Arrangement.Center,
        modifier =
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                .padding(horizontal = 16.dp)
                .padding(top = 4.dp, bottom = 8.dp),
    ) {
        BoxWithConstraints(Modifier.weight(1f, fill = false)) {
            FlatTabBar(
                tabs = barTabs,
                selectedIndex = selectedIndex,
                availableWidth = maxWidth,
                onTabSelected = selectTab,
            )
        }
        Spacer(Modifier.size(12.dp))
        FlatSearchButton(
            selected = selectedIndex == BottomNavScreen.Search.ordinal,
            searchSettings = rememberSearchSettings(navController) { selectTab(BottomNavScreen.Search) },
        )
    }
}

/**
 * The flat capsule of tabs. Like the glass tab bar it can be handed any width from the folded
 * [CollapsedBarSize] circle up to its full width: the surface follows that width, the tabs keep
 * their full-width layout and are uncovered from the start edge, and folded it shows
 * [collapsedContent] instead.
 */
@Composable
internal fun FlatTabBar(
    tabs: List<BottomNavScreen>,
    selectedIndex: Int,
    availableWidth: Dp,
    onTabSelected: (BottomNavScreen) -> Unit,
    modifier: Modifier = Modifier,
    collapsedContent: (@Composable () -> Unit)? = null,
) {
    // AMOLED black (after Lede): a black bar that keeps its shadow and a hairline edge, so it still floats.
    val amoled = io.github.anshuly315.gunjan.ui.theme.LocalAmoled.current
    val capsuleColor = if (amoled) Color.Black else flatSurface()
    val tabWidth = flatTabWidth(tabs.size, availableWidth)
    val fullWidth = tabWidth * tabs.size + CapsuleInset * 2
    val selectedPosition = tabs.indexOfFirst { it.ordinal == selectedIndex }
    // Where a finger is holding the indicator, in tabs (0f = first); null when nobody is.
    var dragPosition by remember { mutableStateOf<Float?>(null) }
    val indicatorOffset by animateDpAsState(
        tabWidth * (dragPosition ?: selectedPosition.coerceAtLeast(0).toFloat()),
        // Under the finger while dragging; on release it springs to the tab it was let go on.
        animationSpec = if (dragPosition != null) snap() else spring(visibilityThreshold = Dp.VisibilityThreshold),
        label = "flatBarIndicator",
    )
    // The tab under the indicator lights up as it is dragged across.
    val activePosition = dragPosition?.roundToInt() ?: selectedPosition
    // The indicator takes a soft wash of the lit tab's own colour, as the glass bar's blob does.
    val indicatorColor by androidx.compose.animation.animateColorAsState(
        tabs.getOrNull(activePosition)?.let { tabAccent(it).copy(alpha = 0.2f) } ?: MaterialTheme.colorScheme.surfaceContainerHighest,
        label = "flatIndicatorColour",
    )
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    Box(
        modifier =
            modifier
                .height(FlatBarHeight)
                .width(fullWidth)
                .amoledFloat(amoled, RoundedCornerShape(FlatBarHeight / 2))
                // Also what cuts the full-width tabs down to the surface while the bar is folding.
                .clip(RoundedCornerShape(FlatBarHeight / 2))
                .background(capsuleColor)
                // A faint light along the top, so the flat capsule has some depth instead of reading as a cut-out.
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.White.copy(alpha = if (amoled) 0.03f else 0.06f), Color.Transparent)))
                .border(1.dp, flatRim(), RoundedCornerShape(FlatBarHeight / 2)),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.matchParentSize().unfoldingTabs(fullWidth, clipShape = null)) {
            Box(
                modifier =
                    Modifier
                        .wrapContentSize(Alignment.CenterStart, unbounded = true)
                        .size(fullWidth, FlatBarHeight)
                        .padding(horizontal = CapsuleInset)
                        // Press and drag along the tabs to slide the indicator; letting go selects the
                        // tab it rests on. Once the drag starts it cancels the tab's own click.
                        .pointerInput(tabs, tabWidth, isLtr) {
                            fun positionAt(x: Float): Float {
                                val fromStart = if (isLtr) x else size.width - x
                                return (fromStart / tabWidth.toPx() - 0.5f).coerceIn(0f, tabs.lastIndex.toFloat())
                            }
                            detectHorizontalDragGestures(
                                onDragStart = { dragPosition = positionAt(it.x) },
                                onDragEnd = {
                                    val target = dragPosition?.roundToInt()?.let(tabs::get)
                                    dragPosition = null
                                    if (target != null && target.ordinal != selectedIndex) onTabSelected(target)
                                },
                                onDragCancel = { dragPosition = null },
                            ) { change, _ ->
                                change.consume()
                                dragPosition = positionAt(change.position.x)
                            }
                        },
                contentAlignment = Alignment.CenterStart,
            ) {
                // The sliding indicator — the flat stand-in for the glass bar's frosted blob. Hidden
                // while Search (a non-capsule tab) is the selection, so nothing sits half-lit.
                if (activePosition >= 0) {
                    Box(
                        modifier =
                            Modifier
                                .offset(x = indicatorOffset)
                                .size(width = tabWidth, height = FlatIndicatorHeight)
                                .clip(RoundedCornerShape(FlatIndicatorHeight / 2))
                                .background(indicatorColor)
                                .border(1.dp, indicatorColor.copy(alpha = (indicatorColor.alpha * 1.8f).coerceAtMost(1f)), RoundedCornerShape(FlatIndicatorHeight / 2)),
                    )
                }
                Row {
                    tabs.forEachIndexed { position, screen ->
                        val selected = position == activePosition
                        val tabPress = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        val pressed by tabPress.collectIsPressedAsState()
                        val contentColor =
                            if (selected) {
                                tabAccent(screen)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        Column(
                            modifier =
                                Modifier
                                    .width(tabWidth)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(FlatIndicatorHeight / 2))
                                    .selectable(
                                        selected = selected,
                                        interactionSource = tabPress,
                                        indication = null,
                                        role = Role.Tab,
                                    ) { onTabSelected(screen) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            TabIconHighlight(
                                screen = screen,
                                selected = selected,
                                pressed = pressed,
                                restColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                // The sliding indicator is already the selection; a second pill inside it doubled up.
                                showPill = false,
                            )
                            Text(
                                stringResource(screen.title),
                                style = typo().bodySmall.copy(fontFamily = io.github.anshuly315.gunjan.ui.theme.tabLabelFontFamily()),
                                color = contentColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
        if (collapsedContent != null) {
            Box(Modifier.matchParentSize().foldedCircle(fullWidth), contentAlignment = Alignment.Center) {
                collapsedContent()
            }
        }
    }
}

/**
 * The flat round Search button beside [FlatTabBar], lit while Search is the selected tab. A long
 * press turns the magnifier into a gear and opens Settings ([rememberSearchSettings]).
 */
@Composable
internal fun FlatSearchButton(
    selected: Boolean,
    searchSettings: SearchSettings,
    modifier: Modifier = Modifier,
) {
    val lit = selected || searchSettings.showSettings
    val amoled = io.github.anshuly315.gunjan.ui.theme.LocalAmoled.current
    Box(
        modifier =
            modifier
                .size(FlatIndicatorHeight)
                .amoledFloat(amoled, CircleShape)
                .clip(CircleShape)
                .background(
                    if (lit) {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    } else if (amoled) {
                        Color.Black
                    } else {
                        flatSurface()
                    },
                ).combinedClickable(
                    onClick = searchSettings.onClick,
                    onLongClick = searchSettings.onLongClick,
                ).border(1.dp, flatRim(), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides
                if (lit) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
        ) {
            SearchSettingsIcon(searchSettings.showSettings)
        }
    }
}

/** What the Search button does: a tap searches, a long press opens Settings. */
@Stable
internal class SearchSettings(
    val showSettings: Boolean,
    val onClick: () -> Unit,
    val onLongClick: () -> Unit,
)

/**
 * Settings has no tab of its own, so the round Search button carries it: a long press turns the
 * magnifier into a gear and opens Settings, and the button stays a gear while Settings is on
 * screen. A tap there goes back to searching.
 */
@Composable
internal fun rememberSearchSettings(
    navController: NavController,
    onSearch: () -> Unit,
): SearchSettings {
    val entry by navController.currentBackStackEntryAsState()
    val onSettingsPage = entry?.destination?.hierarchy?.any { it.hasRoute(SettingsDestination::class) } == true
    var turning by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val currentOnSearch by rememberUpdatedState(onSearch)
    return SearchSettings(
        showSettings = turning || onSettingsPage,
        onClick = { currentOnSearch() },
        onLongClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            if (!onSettingsPage && !turning) {
                turning = true
                scope.launch {
                    // Long enough to see the gear arrive before the page slides in.
                    delay(SEARCH_TO_SETTINGS_MS.toLong())
                    navController.navigate(SettingsDestination) { launchSingleTop = true }
                    turning = false
                }
            }
        },
    )
}

/** The magnifier turning into the gear: a quarter turn with a crossfade. */
@Composable
internal fun SearchSettingsIcon(showSettings: Boolean) {
    val progress by animateFloatAsState(
        if (showSettings) 1f else 0f,
        animationSpec = tween(SEARCH_TO_SETTINGS_MS),
        label = "searchToSettings",
    )
    Box(contentAlignment = Alignment.Center) {
        Icon(
            SimpIcons.Search,
            contentDescription = stringResource(Res.string.search),
            modifier =
                Modifier.graphicsLayer {
                    alpha = 1f - progress
                    rotationZ = progress * 90f
                    scaleX = 1f - progress * 0.4f
                    scaleY = 1f - progress * 0.4f
                },
        )
        Icon(
            SimpIcons.Settings,
            contentDescription = if (showSettings) stringResource(Res.string.settings) else null,
            modifier =
                Modifier.graphicsLayer {
                    alpha = progress
                    rotationZ = (progress - 1f) * 90f
                    scaleX = 0.6f + progress * 0.4f
                    scaleY = 0.6f + progress * 0.4f
                },
        )
    }
}

private const val SEARCH_TO_SETTINGS_MS = 220

// Mirrors the glass tab bar's geometry (TabWidth/BarHeight/BlobHeight/BarInset in
// LiquidGlassTabBar.android.kt) so the two bars are one form in two materials.
private val FlatTabWidth = 96.dp
private val FlatBarHeight = 64.dp
private val FlatIndicatorHeight = 56.dp
private val CapsuleInset = 6.dp

// Every tab the same width, capped so two tabs on a wide screen do not stretch into slabs — the
// same budget rule as the glass tab bar.
private fun flatTabWidth(
    tabsCount: Int,
    availableWidth: Dp,
): Dp = ((availableWidth - CapsuleInset * 2) / tabsCount).coerceAtMost(FlatTabWidth)

/** Full width of [FlatTabBar] for [tabsCount] tabs given [availableWidth]. */
internal fun flatTabBarWidth(
    tabsCount: Int,
    availableWidth: Dp,
): Dp = flatTabWidth(tabsCount, availableWidth) * tabsCount + CapsuleInset * 2

// The phone bar folds into one circle at its start edge (LiquidGlassAppBottomNavigationBar). Both
// tab bars accept any width between this and their full width and fold by it.
internal val CollapsedBarSize = 48.dp

// 0 at the folded circle, 1 at [fullWidth], read off the width the bar was actually handed.
private fun Density.foldProgress(
    width: Int,
    fullWidth: Dp,
): Float {
    val folded = CollapsedBarSize.roundToPx()
    return ((width - folded).toFloat() / (fullWidth.roundToPx() - folded).coerceAtLeast(1)).coerceIn(0f, 1f)
}

/**
 * For a tab bar's tabs, laid out at the bar's [fullWidth] while the bar itself may be narrower.
 * They fade in once the folded circle's icon has gone, stay unplaced (so untappable) before that,
 * and while the bar folds they are clipped to [clipShape] — null when the surface clips already.
 */
internal fun Modifier.unfoldingTabs(
    fullWidth: Dp,
    clipShape: Shape?,
): Modifier =
    layout { measurable, constraints ->
        val progress = foldProgress(constraints.maxWidth, fullWidth)
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) {
            val tabsAlpha = ((progress - 0.3f) / 0.7f).coerceIn(0f, 1f)
            if (tabsAlpha > 0f) {
                placeable.placeRelativeWithLayer(0, 0) {
                    alpha = tabsAlpha
                    if (clipShape != null) {
                        // Only mid-fold, so whatever bulges out of the bar at rest still can.
                        clip = progress < 1f
                        shape = clipShape
                    }
                }
            }
        }
    }

/** For the folded circle's content: a [CollapsedBarSize] square at the bar's start, faded out as it unfolds. */
internal fun Modifier.foldedCircle(fullWidth: Dp): Modifier =
    layout { measurable, constraints ->
        val progress = foldProgress(constraints.maxWidth, fullWidth)
        val size = CollapsedBarSize.roundToPx()
        val placeable = measurable.measure(Constraints.fixed(size, size))
        layout(constraints.maxWidth, constraints.maxHeight) {
            val circleAlpha = (1f - progress / 0.4f).coerceIn(0f, 1f)
            // Unplaced once gone, so the open bar has nothing over its first tab.
            if (circleAlpha > 0f) {
                placeable.placeRelativeWithLayer(0, (constraints.maxHeight - size) / 2) {
                    alpha = circleAlpha
                }
            }
        }
    }

@Composable
fun AppNavigationRail(
    startDestination: Any = LocalDestination,
    navController: NavController,
    showAnalyticsTab: Boolean = false,
    showMixForYouTab: Boolean = false,
    reloadDestinationIfNeeded: (KClass<*>) -> Unit = { _ -> },
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    // See the note in AppBottomNavigationBar: `ordinal` is the tab's identity, not its position.
    // The same tabs as the phone's bar (LiquidGlassAppBottomNavigationBar's barTabs): the three
    // sources, plus Analytics while tracking is on. Mix and Library are pills on the YouTube page,
    // and every tab carries its own search bar, so neither gets a rail slot.
    val bottomNavScreens =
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
    // The highlight follows the page on screen, not only taps: a resize or rotation rebuilds the
    // rail with its first tab selected while the app stays where it was.
    LaunchedEffect(currentBackStackEntry) {
        val hierarchy = currentBackStackEntry?.destination?.hierarchy ?: return@LaunchedEffect
        bottomNavScreens
            .firstOrNull { screen -> hierarchy.any { it.hasRoute(screen.destination::class) } }
            ?.let { selectedIndex = it.ordinal }
    }
    // A tab can disappear from the list under the user: tracking gets turned off while Analytics is
    // selected, or the YouTube session ends while Mix for you is. Fall back to Home in both cases so
    // nothing is left highlighted.
    LaunchedEffect(showAnalyticsTab, showMixForYouTab) {
        if ((!showAnalyticsTab && selectedIndex == BottomNavScreen.Analytics.ordinal) ||
            (!showMixForYouTab && selectedIndex == BottomNavScreen.MixForYou.ordinal)
        ) {
            selectedIndex = BottomNavScreen.Local.ordinal
        }
    }
    // Transparent, not the default `surface`: the rail sits on the Desktop window (pure black/white)
    // and on the page background on tablets, and must read as part of whatever is behind it.
    NavigationRail(containerColor = Color.Transparent) {
        Spacer(Modifier.height(16.dp))
        Image(
            painter = painterResource(Res.drawable.circle_app_icon),
            contentDescription = null,
            modifier =
                Modifier
                    .padding(horizontal = 16.dp)
                    .size(48.dp),
        )
        // Tabs sit under the logo, where the eye starts, not at the far end of a tall rail.
        Spacer(Modifier.height(24.dp))
        bottomNavScreens.forEach { screen ->
            NavigationRailItem(
                icon = screen.icon,
                label = {
                    Text(
                        stringResource(screen.title),
                        style =
                            if (selectedIndex == screen.ordinal) {
                                typo().bodySmall
                            } else {
                                typo().bodySmall.greyScale()
                            }.copy(fontFamily = io.github.anshuly315.gunjan.ui.theme.tabLabelFontFamily()),
                    )
                },
                selected = selectedIndex == screen.ordinal,
                onClick = {
                    if (selectedIndex == screen.ordinal) {
                        if (currentBackStackEntry?.destination?.hierarchy?.any {
                                it.hasRoute(screen.destination::class)
                            } == true
                        ) {
                            reloadDestinationIfNeeded(
                                screen.destination::class,
                            )
                        } else {
                            navController.navigate(screen.destination)
                        }
                    } else {
                        selectedIndex = screen.ordinal
                        navController.navigate(screen.destination) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
            )
        }
        Spacer(Modifier.height(32.dp))
    }
}

/** AMOLED black: the black bar keeps a soft shadow and a hairline edge so it still floats over a black page. */
private fun Modifier.amoledFloat(
    amoled: Boolean,
    shape: androidx.compose.ui.graphics.Shape,
): Modifier =
    if (!amoled) {
        this
    } else {
        this
            .shadow(10.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .border(0.6.dp, Color.White.copy(alpha = 0.10f), shape)
    }


/** How big a tab's icon is drawn. The phone bar has only three tabs now, so it draws them larger. */
val LocalTabIconSize = androidx.compose.runtime.compositionLocalOf { 24.dp }

/** Each source tab's own colour: gold for Local, coral for Radio, rose for YouTube. */
@Composable
internal fun tabAccent(screen: BottomNavScreen): Color {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return when (screen) {
        BottomNavScreen.Local -> if (dark) Color(0xFFFFC53D) else Color(0xFFC27A00)
        BottomNavScreen.Radio -> if (dark) Color(0xFFFF7A4D) else Color(0xFFE0451A)
        BottomNavScreen.Home -> if (dark) Color(0xFFFF4F7E) else Color(0xFFD81B5A)
        else -> MaterialTheme.colorScheme.primary
    }
}

/**
 * A tab's icon on a small pill of its own colour. The pill shows while the tab is selected or
 * held, and the icon takes the tab's colour with it, so each source reads as its own place.
 */
@Composable
internal fun TabIconHighlight(
    screen: BottomNavScreen,
    selected: Boolean,
    pressed: Boolean,
    restColor: Color,
    // False where the bar already draws its own selection shape (the liquid glass bar's sliding capsule).
    showPill: Boolean = true,
) {
    val accent = tabAccent(screen)
    val lit by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 1f else if (selected) 0.8f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tabHighlight",
    )
    // Without its own pill the icon sits on a capsule already washed in the same colour, so it is drawn
    // a shade deeper (towards the text colour) to stay readable, gold on gold especially.
    val litColor = if (showPill) accent else androidx.compose.ui.graphics.lerp(accent, restColor, 0.35f)
    val iconColor = androidx.compose.ui.graphics.lerp(restColor, litColor, (lit / 0.8f).coerceAtMost(1f))
    // A held tab swells and springs back with a little overshoot; the selected one sits slightly raised.
    val pop by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 1.2f else if (selected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tabPop",
    )
    Box(contentAlignment = Alignment.Center) {
        if (showPill) {
        // Glow: a soft halo of the tab's colour behind the pill, strongest while held.
        Box(
            Modifier
                .size(width = 64.dp, height = 44.dp)
                .graphicsLayer { alpha = lit * (if (pressed) 0.85f else 0.45f) }
                .background(
                    androidx.compose.ui.graphics.Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.55f), Color.Transparent),
                    ),
                ),
        )
        Box(
            Modifier
                .size(width = 46.dp, height = 31.dp)
                .graphicsLayer {
                    alpha = lit.coerceIn(0f, 1f)
                    val grow = (0.7f + 0.3f * lit) * (if (pressed) 1.1f else 1f)
                    scaleX = grow
                    scaleY = grow
                }.clip(io.github.anshuly315.gunjan.ui.theme.appRounded(16.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.38f), accent.copy(alpha = 0.16f)),
                    ),
                ).border(0.8.dp, accent.copy(alpha = 0.40f), io.github.anshuly315.gunjan.ui.theme.appRounded(16.dp)),
        )
        }
        Box(Modifier.graphicsLayer { scaleX = pop; scaleY = pop }) {
            CompositionLocalProvider(LocalContentColor provides iconColor) {
                screen.icon()
            }
        }
    }
}

/** The hairline edge every flat floating surface shares (bar, Search, mini player), so they read as one set. */
@Composable
internal fun flatRim(): androidx.compose.ui.graphics.Brush {
    val dark = io.github.anshuly315.gunjan.ui.theme.LocalIsDarkTheme.current
    val edge = if (dark) Color.White else Color.Black
    return androidx.compose.ui.graphics.Brush.verticalGradient(listOf(edge.copy(alpha = if (dark) 0.16f else 0.08f), edge.copy(alpha = if (dark) 0.05f else 0.04f)))
}

/**
 * The flat floating surfaces' fill (bar, Search, mini player with glass off): see-through, so the
 * page shows behind them, with just enough tint to keep their labels readable over it.
 */
@Composable
internal fun flatSurface(): Color {
    val dark = io.github.anshuly315.gunjan.ui.theme.LocalIsDarkTheme.current
    // Fully opaque: at 90% the page's text read through under the tab labels and the song title.
    return if (dark) Color(0xFF0E0C0B) else Color.White
}
