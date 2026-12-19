package io.github.anshuly315.gunjan.ui.navigation.graph

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import io.github.anshuly315.gunjan.ui.navigation.destination.home.AnalyticsDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.home.HomeDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.home.WrappedDestination
import io.github.anshuly315.gunjan.ui.theme.ForceDarkContent
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LibraryDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.MixForYouDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.RadioDestination
import io.github.anshuly315.gunjan.ui.screen.radio.RadioTabScreen
import io.github.anshuly315.gunjan.ui.screen.radio.LocalTabScreen
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LocalDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.player.FullscreenDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.search.SearchDestination
import io.github.anshuly315.gunjan.ui.screen.home.HomeScreen
import io.github.anshuly315.gunjan.ui.screen.home.analytics.AnalyticsScreen
import io.github.anshuly315.gunjan.ui.screen.home.wrapped.WrappedScreen
import io.github.anshuly315.gunjan.ui.screen.library.LibraryScreen
import io.github.anshuly315.gunjan.ui.screen.library.MixForYouScreen
import io.github.anshuly315.gunjan.ui.screen.other.SearchScreen
import io.github.anshuly315.gunjan.ui.screen.player.FullscreenPlayer

@Composable
@ExperimentalMaterial3Api
@ExperimentalFoundationApi
fun AppNavigationGraph(
    innerPadding: PaddingValues,
    navController: NavHostController,
    startDestination: Any = LocalDestination,
    hideNavBar: () -> Unit = { },
    showNavBar: (shouldShowNowPlayingSheet: Boolean) -> Unit = { },
    showNowPlayingSheet: () -> Unit = {},
    onScrolling: (onTop: Boolean) -> Unit = {},
) {
    NavHost(
        navController,
        startDestination = startDestination,
        // Between the bar's own tabs: a quick fade-through, nothing slides. A page opened on top
        // comes in from the trailing edge over the one it leaves, which drifts back and dims a
        // little; Back runs the same the other way. All of it rides Compose's animation clock, so
        // Settings › Animation speed scales it and "Off" makes it instant.
        enterTransition = {
            if (isTabSwitch(initialState.destination, targetState.destination)) {
                tabEnter()
            } else {
                slideInHorizontally(pushSpec) { it } + fadeIn(tween(PAGE_MS / 2))
            }
        },
        exitTransition = {
            if (isTabSwitch(initialState.destination, targetState.destination)) {
                tabExit()
            } else {
                slideOutHorizontally(pushSpec) { -it / 4 } + fadeOut(tween(PAGE_MS), targetAlpha = 0.35f)
            }
        },
        popEnterTransition = {
            if (isTabSwitch(initialState.destination, targetState.destination)) {
                tabEnter()
            } else {
                slideInHorizontally(pushSpec) { -it / 4 } + fadeIn(tween(PAGE_MS), initialAlpha = 0.35f)
            }
        },
        popExitTransition = {
            if (isTabSwitch(initialState.destination, targetState.destination)) {
                tabExit()
            } else {
                slideOutHorizontally(pushSpec) { it } + fadeOut(tween(PAGE_MS / 2, delayMillis = PAGE_MS / 2))
            }
        },
    ) {
        // Bottom bar destinations
        composable<HomeDestination> {
            HomeScreen(
                onScrolling = onScrolling,
                navController = navController,
            )
        }
        composable<SearchDestination> {
            // Khoj on Android (My Music, Radio, YouTube and Settings in one search); the desktop keeps YouTube's.
            io.github.anshuly315.gunjan.ui.screen.radio.KhojTabScreen(innerPadding, navController)
        }
        composable<io.github.anshuly315.gunjan.ui.navigation.destination.search.YouTubeSearchDestination> { entry ->
            val dest = entry.toRoute<io.github.anshuly315.gunjan.ui.navigation.destination.search.YouTubeSearchDestination>()
            SearchScreen(
                navController = navController,
                initialQuery = dest.query,
            )
        }
        composable<LibraryDestination> {
            LibraryScreen(
                innerPadding = innerPadding,
                navController = navController,
                onScrolling = onScrolling,
            )
        }
        composable<RadioDestination> {
            androidx.compose.runtime.CompositionLocalProvider(
                io.github.anshuly315.gunjan.ui.screen.radio.LocalOpenSettings provides {
                    navController.navigate(io.github.anshuly315.gunjan.ui.navigation.destination.home.SettingsDestination) { launchSingleTop = true }
                },
                io.github.anshuly315.gunjan.ui.screen.radio.LocalTabKhojBar provides {
                    io.github.anshuly315.gunjan.ui.component.KhojBar(
                        navController,
                        io.github.anshuly315.gunjan.ui.component.tabAccent(io.github.anshuly315.gunjan.ui.component.BottomNavScreen.Radio),
                    )
                },
            ) { RadioTabScreen(innerPadding = innerPadding) }
        }
        composable<LocalDestination> {
            androidx.compose.runtime.CompositionLocalProvider(
                io.github.anshuly315.gunjan.ui.screen.radio.LocalOpenSettings provides {
                    navController.navigate(io.github.anshuly315.gunjan.ui.navigation.destination.home.SettingsDestination) { launchSingleTop = true }
                },
                io.github.anshuly315.gunjan.ui.screen.radio.LocalTabKhojBar provides {
                    io.github.anshuly315.gunjan.ui.component.KhojBar(
                        navController,
                        io.github.anshuly315.gunjan.ui.component.tabAccent(io.github.anshuly315.gunjan.ui.component.BottomNavScreen.Local),
                    )
                },
            ) { LocalTabScreen(innerPadding = innerPadding) }
        }
        // Only reachable as a tab while signed in to YouTube
        composable<MixForYouDestination> {
            MixForYouScreen(
                innerPadding = innerPadding,
                navController = navController,
                onScrolling = onScrolling,
            )
        }
        // Only reachable as a tab while local tracking is enabled.
        // ForceDarkContent for the same reason as album/playlist/artist: the page background comes
        // from the artwork via toImmersiveBackground(), which always lands dark, so the light
        // theme's dark-on-light text and icons would be unreadable on it.
        composable<AnalyticsDestination> {
            ForceDarkContent {
                AnalyticsScreen(
                    navController = navController,
                    innerPadding = innerPadding,
                )
            }
        }
        // Reached only from the Analytics screen's entry banner, so it inherits that screen's
        // gate on local tracking. ForceDarkContent for a different reason than Analytics: the reel
        // is drawn on its own near-black ground whatever the user's theme is, because it is an
        // event and because every card is also a share image that has to survive leaving the app.
        composable<WrappedDestination> {
            ForceDarkContent {
                WrappedScreen(
                    navController = navController,
                    hideNavBar = hideNavBar,
                    // Deliberately not the fullscreen player's `showNavBar(true)` + open sheet:
                    // leaving the reel goes back to Analytics, and raising the Now Playing sheet
                    // over it would be a screen the user never asked for.
                    showNavBar = { showNavBar(false) },
                )
            }
        }
        composable<FullscreenDestination> {
            ForceDarkContent {
                FullscreenPlayer(
                    navController,
                    hideNavBar = hideNavBar,
                    showNavBar = {
                        showNavBar.invoke(true)
                        showNowPlayingSheet.invoke()
                    },
                )
            }
        }
        // Home screen graph
        homeScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // Library screen graph
        libraryScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // List screen graph
        listScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // Login screen graph
        loginScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
            hideBottomBar = hideNavBar,
            showBottomBar = {
                showNavBar(false)
            },
        )
    }
}
private const val PAGE_MS = 340
private const val TAB_MS = 220

private val pushSpec = tween<androidx.compose.ui.unit.IntOffset>(PAGE_MS, easing = FastOutSlowInEasing)

/** The destinations the bottom bar, rail and sidebar switch between. */
private fun NavDestination.isTab(): Boolean =
    hasRoute<LocalDestination>() ||
        hasRoute<RadioDestination>() ||
        hasRoute<HomeDestination>() ||
        hasRoute<SearchDestination>() ||
        hasRoute<AnalyticsDestination>()

private fun isTabSwitch(
    from: NavDestination,
    to: NavDestination,
): Boolean = from.isTab() && to.isTab()

private fun tabEnter(): EnterTransition =
    fadeIn(tween(TAB_MS, delayMillis = TAB_MS / 3)) +
        scaleIn(tween(TAB_MS, delayMillis = TAB_MS / 3, easing = FastOutSlowInEasing), initialScale = 0.97f)

private fun tabExit(): ExitTransition = fadeOut(tween(TAB_MS / 2))
