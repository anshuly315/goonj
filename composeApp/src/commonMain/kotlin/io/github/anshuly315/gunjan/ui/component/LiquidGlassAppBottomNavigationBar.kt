package io.github.anshuly315.gunjan.ui.component

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.size
import io.github.anshuly315.gunjan.ui.icon.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import io.github.anshuly315.gunjan.expect.ui.PlatformBackdrop
import io.github.anshuly315.gunjan.ui.icon.AutoGraph
import io.github.anshuly315.gunjan.ui.icon.Home
import io.github.anshuly315.gunjan.ui.icon.LibraryMusic
import io.github.anshuly315.gunjan.ui.icon.Search
import io.github.anshuly315.gunjan.ui.icon.Sensors
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.navigation.destination.home.AnalyticsDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.home.HomeDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LibraryDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.MixForYouDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.RadioDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LocalDestination
import io.github.anshuly315.gunjan.ui.icon.Album
import io.github.anshuly315.gunjan.ui.icon.MusicNote
import io.github.anshuly315.gunjan.ui.icon.Radio
import io.github.anshuly315.gunjan.ui.navigation.destination.search.SearchDestination
import io.github.anshuly315.gunjan.viewModel.SharedViewModel
import org.jetbrains.compose.resources.StringResource
import gunjan.composeapp.generated.resources.Res
import gunjan.composeapp.generated.resources.analytics
import gunjan.composeapp.generated.resources.youtube_music_tab
import gunjan.composeapp.generated.resources.library
import gunjan.composeapp.generated.resources.mix
import gunjan.composeapp.generated.resources.radio
import gunjan.composeapp.generated.resources.local_music
import gunjan.composeapp.generated.resources.search
import kotlin.reflect.KClass

@Composable
expect fun LiquidGlassAppBottomNavigationBar(
    startDestination: Any = LocalDestination,
    navController: NavController,
    backdrop: PlatformBackdrop,
    viewModel: SharedViewModel,
    isScrolledToTop: Boolean = false,
    showAnalyticsTab: Boolean = false,
    showMixForYouTab: Boolean = false,
    onOpenNowPlaying: () -> Unit = {},
    // False draws the same folding bar in the flat material (liquid glass turned off).
    liquidGlass: Boolean = true,
    reloadDestinationIfNeeded: (KClass<*>) -> Unit = { _ -> },
)

sealed class BottomNavScreen(
    val ordinal: Int,
    val destination: Any,
    val title: StringResource,
    val icon: @Composable () -> Unit,
) {
    data object Home : BottomNavScreen(
        ordinal = 0,
        destination = HomeDestination,
        // Gunjan: the YouTube Music page is the third tab (after Local and Radio), so it is
        // labelled for what it is rather than "Home".
        title = Res.string.youtube_music_tab,
        icon = {
            Icon(
                SimpIcons.SmartDisplay,
                contentDescription = null,
                modifier = Modifier.size(LocalTabIconSize.current),
            )
        },
    )

    data object Search : BottomNavScreen(
        ordinal = 1,
        destination = SearchDestination,
        title = Res.string.search,
        icon = {
            Icon(
                SimpIcons.Search,
                contentDescription = null,
            )
        },
    )

    data object Library : BottomNavScreen(
        ordinal = 2,
        destination = LibraryDestination,
        title = Res.string.library,
        icon = {
            Icon(
                imageVector = SimpIcons.LibraryMusic,
                contentDescription = null,
            )
        },
    )

    // Only shown when local tracking is enabled.
    data object Analytics : BottomNavScreen(
        ordinal = 3,
        destination = AnalyticsDestination,
        title = Res.string.analytics,
        icon = {
            Icon(
                imageVector = SimpIcons.AutoGraph,
                contentDescription = null,
            )
        },
    )

    // Only shown while signed in to YouTube — an anonymous session gets no mixes.
    // Labelled "Mix", not "Mix for you": the full title is the widest label in the bar and forces
    // every tab to be that wide. The screen itself still uses the full title.
    data object MixForYou : BottomNavScreen(
        ordinal = 4,
        destination = MixForYouDestination,
        title = Res.string.mix,
        icon = {
            Icon(
                imageVector = SimpIcons.Sensors,
                contentDescription = null,
            )
        },
    )

    data object Radio : BottomNavScreen(
        ordinal = 5,
        destination = RadioDestination,
        title = Res.string.radio,
        icon = {
            Icon(
                imageVector = SimpIcons.Radio,
                contentDescription = null,
                modifier = Modifier.size(LocalTabIconSize.current),
            )
        },
    )

    data object Local : BottomNavScreen(
        ordinal = 6,
        destination = LocalDestination,
        title = Res.string.local_music,
        icon = {
            Icon(
                imageVector = SimpIcons.Album,
                contentDescription = null,
                modifier = Modifier.size(LocalTabIconSize.current),
            )
        },
    )
}
