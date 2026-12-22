package io.github.anshuly315.gunjan.ui.component

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.delay
import androidx.compose.runtime.withFrameMillis
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import io.github.anshuly315.gunjan.ui.icon.ArrowForwardIos
import io.github.anshuly315.gunjan.ui.icon.AutoAwesome
import io.github.anshuly315.gunjan.ui.icon.Bedtime
import io.github.anshuly315.gunjan.ui.icon.Contrast
import io.github.anshuly315.gunjan.ui.icon.Download
import io.github.anshuly315.gunjan.ui.icon.FiberManualRecord
import io.github.anshuly315.gunjan.ui.icon.Mic
import io.github.anshuly315.gunjan.ui.icon.Settings
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.icon.Speaker
import io.github.anshuly315.gunjan.ui.icon.Tune
import io.github.anshuly315.gunjan.ui.navigation.destination.home.SettingsDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.library.LocalDestination
import io.github.anshuly315.gunjan.ui.navigation.destination.search.SearchDestination
import io.github.anshuly315.gunjan.ui.screen.library.LibraryDynamicPlaylistType
import io.github.anshuly315.gunjan.ui.screen.player.content.applemusic.AudioOutputSheetHost
import io.github.anshuly315.gunjan.viewModel.SharedViewModel
import org.koin.compose.koinInject

/**
 * Khoj (खोज, "search"): one search for My Music, Radio, YouTube and Settings. The bar sits at the
 * top of every tab; what it opens is the Khoj page. [voice] asks that page to start listening.
 */
object KhojLaunch {
    var voice by mutableStateOf(false)
}

/** The Khoj bar and the Live bars button beside it, for the top of a tab. */
@Composable
fun KhojBar(
    navController: NavController,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    var showSheet by remember { mutableStateOf(false) }
    val ink = MaterialTheme.colorScheme.onSurface
    val pill = RoundedCornerShape(50)
    Row(modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(pill)
                .background(ink.copy(alpha = 0.07f))
                .border(1.dp, ink.copy(alpha = 0.12f), pill)
                .clickable { navController.navigate(SearchDestination) { launchSingleTop = true } }
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(SimpIcons.AutoAwesome, null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                "Search or describe a mood",
                color = ink.copy(alpha = 0.6f),
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable {
                        KhojLaunch.voice = true
                        navController.navigate(SearchDestination) { launchSingleTop = true }
                    },
                contentAlignment = Alignment.Center,
            ) { Icon(SimpIcons.Mic, "Search by voice", tint = ink.copy(alpha = 0.75f), modifier = Modifier.size(20.dp)) }
        }
        Spacer(Modifier.width(10.dp))
        LiveBarsButton(accent, size = 52.dp) { showSheet = true }
    }
    if (showSheet) QuickSettingsSheet(navController, accent) { showSheet = false }
}

/**
 * Four equaliser bars in a glass circle: they move gently while music plays and rest when it is
 * paused, so the settings button doubles as a playing indicator.
 */
@Composable
fun LiveBarsButton(
    accent: Color,
    size: Dp = 52.dp,
    onClick: () -> Unit,
) {
    val shared = koinInject<SharedViewModel>()
    val controls by shared.controllerState.collectAsStateWithLifecycle()
    val playing = controls.isPlaying
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.16f))
            .border(1.dp, accent.copy(alpha = 0.5f), CircleShape)
            .clickable(onClickLabel = "Open quick settings", role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .semantics { contentDescription = "Quick settings" },
        contentAlignment = Alignment.Center,
    ) {
        LiveBars(accent, playing, Modifier.size(size * 0.42f))
    }
}

/** Period of each bar's bounce, in ms, and how much later each one starts. */
private val LIVE_BAR_PERIODS = intArrayOf(520, 430, 610, 470)
private const val LIVE_BAR_STAGGER_MS = 60
private val LIVE_BAR_REST = floatArrayOf(0.45f, 0.8f, 1f, 0.6f)

/** The bars only need to look alive, so they step at ~30 fps instead of the display's 90-120. */
private const val LIVE_BAR_FRAME_MS = 33L

/**
 * How long the bars bounce once playback starts or the screen comes back. Every bounce repaints
 * the whole window, glass included (~25-30% of a core on a phone), so after this they hold
 * [LIVE_BAR_HELD], a still pose that still reads as "playing" against the paused [LIVE_BAR_REST].
 */
private const val LIVE_BAR_BOUNCE_MS = 8_000L
private val LIVE_BAR_HELD = floatArrayOf(0.55f, 1f, 0.7f, 0.9f)
private const val CLOCK_REST = -1L
private const val CLOCK_HELD = -2L

@Composable
private fun LiveBars(
    colour: Color,
    playing: Boolean,
    modifier: Modifier,
) {
    // The clock is read only inside the draw block below, so a tick redraws this small canvas and
    // nothing else: no recomposition and no layout, which is what the old per-frame Row cost.
    val clockMs = remember { mutableLongStateOf(CLOCK_REST) }
    if (playing) {
        LaunchedEffect(Unit) {
            val start = withFrameMillis { it }
            while (true) {
                val elapsed = withFrameMillis { it } - start
                if (elapsed >= LIVE_BAR_BOUNCE_MS) break
                clockMs.longValue = elapsed
                delay(LIVE_BAR_FRAME_MS)
            }
            clockMs.longValue = CLOCK_HELD
        }
    } else {
        clockMs.longValue = CLOCK_REST
    }
    Canvas(modifier) {
        val t = clockMs.longValue
        val barW = 3.5.dp.toPx()
        val gap = 3.dp.toPx()
        val total = barW * 4 + gap * 3
        var x = (size.width - total) / 2f
        for (i in 0 until 4) {
            val h =
                if (t == CLOCK_REST) {
                    LIVE_BAR_REST[i]
                } else if (t == CLOCK_HELD) {
                    LIVE_BAR_HELD[i]
                } else {
                    val period = LIVE_BAR_PERIODS[i]
                    val local = ((t - i * LIVE_BAR_STAGGER_MS).coerceAtLeast(0L) % (period * 2)).toFloat() / period
                    val pingPong = if (local <= 1f) local else 2f - local
                    0.3f + 0.7f * FastOutSlowInEasing.transform(pingPong)
                }
            val barH = size.height * h
            drawRoundRect(
                color = colour,
                topLeft = Offset(x, (size.height - barH) / 2f),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f),
            )
            x += barW + gap
        }
    }
}

/** The quick settings sheet behind the Live bars button. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickSettingsSheet(
    navController: NavController,
    accent: Color,
    onDismiss: () -> Unit,
) {
    val shared = koinInject<SharedViewModel>()
    val sleep by shared.sleepTimerState.collectAsStateWithLifecycle()
    val castState by shared.castState.collectAsStateWithLifecycle()
    var showSleep by remember { mutableStateOf(false) }
    var showOutput by remember { mutableStateOf(false) }
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    fun settings(query: String?) {
        SettingsSearch.query = query ?: ""
        onDismiss()
        navController.navigate(SettingsDestination) { launchSingleTop = true }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                    LiveBars(accent, false, Modifier.size(18.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Goonj", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Quick settings", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile(
                    SimpIcons.Bedtime,
                    "Sleep timer",
                    if (sleep.timeRemaining > 0) "On · tap to stop" else "Off",
                    lit = sleep.timeRemaining > 0,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                ) { if (sleep.timeRemaining > 0) shared.stopSleepTimer() else showSleep = true }
                QuickTile(SimpIcons.Tune, "Equalizer", "Bands and effects", lit = false, accent = accent, modifier = Modifier.weight(1f)) { SettingsSheets.open = SettingsSheet.SOUND }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile(SimpIcons.Contrast, "Theme", "Colours and player", lit = false, accent = accent, modifier = Modifier.weight(1f)) { SettingsSheets.open = SettingsSheet.THEME }
                QuickTile(SimpIcons.Speaker, "Output", "Where the sound goes", lit = false, accent = accent, modifier = Modifier.weight(1f)) { showOutput = true }
            }
            Spacer(Modifier.height(14.dp))
            QuickRow(SimpIcons.FiberManualRecord, "Recordings", "In My Music, folder Goonj Recordings", Color(0xFFFF4D4D)) {
                onDismiss()
                navController.navigate(LocalDestination) { launchSingleTop = true }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            QuickRow(SimpIcons.Download, "Downloads", null, MaterialTheme.colorScheme.onSurface) {
                onDismiss()
                navController.navigate(LibraryDynamicPlaylistDestination(LibraryDynamicPlaylistType.Downloaded.toStringParams()))
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            QuickRow(SimpIcons.Settings, "All settings", null, accent, bold = true) { settings(null) }
        }
    }
    if (showSleep) {
        SleepTimerBottomSheet(onDismiss = { showSleep = false }, onSetTimer = { shared.setSleepTimer(it); showSleep = false })
    }
    if (showOutput) {
        AudioOutputSheetHost(castState = castState, onDismiss = { showOutput = false })
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    lit: Boolean,
    accent: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val shape = io.github.anshuly315.gunjan.ui.theme.appRounded(20.dp)
    val onLit = if (accent.luminance() > 0.5f) Color(0xFF1A1206) else Color.White
    val fg = if (lit) onLit else MaterialTheme.colorScheme.onSurface
    Column(
        modifier
            .height(96.dp)
            .clip(shape)
            .background(if (lit) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = if (lit) 0f else 0.1f), shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(22.dp))
        Column {
            Text(title, color = fg, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(subtitle, color = fg.copy(alpha = 0.7f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    tint: Color,
    bold: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clip(io.github.anshuly315.gunjan.ui.theme.appRounded(12.dp)).clickable(onClick = onClick).padding(vertical = 14.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = if (bold) tint else MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal)
            if (subtitle != null) Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
        Icon(SimpIcons.ArrowForwardIos, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
    }
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue
